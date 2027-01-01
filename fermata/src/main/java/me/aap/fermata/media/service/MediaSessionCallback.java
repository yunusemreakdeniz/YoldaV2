package me.aap.fermata.media.service;

import static android.media.AudioManager.ACTION_AUDIO_BECOMING_NOISY;
import static android.media.AudioManager.AUDIOFOCUS_GAIN;
import static android.media.AudioManager.AUDIOFOCUS_LOSS_TRANSIENT;
import static android.media.AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK;
import static android.support.v4.media.MediaMetadataCompat.METADATA_KEY_ALBUM_ART;
import static android.support.v4.media.MediaMetadataCompat.METADATA_KEY_ALBUM_ART_URI;
import static android.support.v4.media.MediaMetadataCompat.METADATA_KEY_DISPLAY_SUBTITLE;
import static android.support.v4.media.MediaMetadataCompat.METADATA_KEY_DISPLAY_TITLE;
import static android.support.v4.media.session.PlaybackStateCompat.ACTION_FAST_FORWARD;
import static android.support.v4.media.session.PlaybackStateCompat.ACTION_PAUSE;
import static android.support.v4.media.session.PlaybackStateCompat.ACTION_PLAY;
import static android.support.v4.media.session.PlaybackStateCompat.ACTION_PLAY_FROM_MEDIA_ID;
import static android.support.v4.media.session.PlaybackStateCompat.ACTION_PLAY_FROM_SEARCH;
import static android.support.v4.media.session.PlaybackStateCompat.ACTION_PLAY_FROM_URI;
import static android.support.v4.media.session.PlaybackStateCompat.ACTION_PLAY_PAUSE;
import static android.support.v4.media.session.PlaybackStateCompat.ACTION_REWIND;
import static android.support.v4.media.session.PlaybackStateCompat.ACTION_SEEK_TO;
import static android.support.v4.media.session.PlaybackStateCompat.ACTION_SET_REPEAT_MODE;
import static android.support.v4.media.session.PlaybackStateCompat.ACTION_SET_SHUFFLE_MODE;
import static android.support.v4.media.session.PlaybackStateCompat.ACTION_SKIP_TO_NEXT;
import static android.support.v4.media.session.PlaybackStateCompat.ACTION_SKIP_TO_PREVIOUS;
import static android.support.v4.media.session.PlaybackStateCompat.ACTION_SKIP_TO_QUEUE_ITEM;
import static android.support.v4.media.session.PlaybackStateCompat.ACTION_STOP;
import static android.support.v4.media.session.PlaybackStateCompat.REPEAT_MODE_ALL;
import static android.support.v4.media.session.PlaybackStateCompat.REPEAT_MODE_GROUP;
import static android.support.v4.media.session.PlaybackStateCompat.REPEAT_MODE_NONE;
import static android.support.v4.media.session.PlaybackStateCompat.REPEAT_MODE_ONE;
import static android.support.v4.media.session.PlaybackStateCompat.SHUFFLE_MODE_ALL;
import static android.support.v4.media.session.PlaybackStateCompat.SHUFFLE_MODE_NONE;
import static android.support.v4.media.session.PlaybackStateCompat.STATE_BUFFERING;
import static android.support.v4.media.session.PlaybackStateCompat.STATE_CONNECTING;
import static android.support.v4.media.session.PlaybackStateCompat.STATE_ERROR;
import static android.support.v4.media.session.PlaybackStateCompat.STATE_FAST_FORWARDING;
import static android.support.v4.media.session.PlaybackStateCompat.STATE_NONE;
import static android.support.v4.media.session.PlaybackStateCompat.STATE_PAUSED;
import static android.support.v4.media.session.PlaybackStateCompat.STATE_PLAYING;
import static android.support.v4.media.session.PlaybackStateCompat.STATE_REWINDING;
import static android.support.v4.media.session.PlaybackStateCompat.STATE_SKIPPING_TO_NEXT;
import static android.support.v4.media.session.PlaybackStateCompat.STATE_SKIPPING_TO_PREVIOUS;
import static android.support.v4.media.session.PlaybackStateCompat.STATE_STOPPED;
import static me.aap.fermata.action.KeyEventHandler.handleKeyEvent;
import static me.aap.fermata.media.engine.MediaEngine.NO_SUBTITLES;
import static me.aap.fermata.media.pref.MediaPrefs.AE_ENABLED;
import static me.aap.fermata.media.pref.MediaPrefs.BASS_ENABLED;
import static me.aap.fermata.media.pref.MediaPrefs.BASS_STRENGTH;
import static me.aap.fermata.media.pref.MediaPrefs.EQ_BANDS;
import static me.aap.fermata.media.pref.MediaPrefs.EQ_ENABLED;
import static me.aap.fermata.media.pref.MediaPrefs.EQ_PRESET;
import static me.aap.fermata.media.pref.MediaPrefs.EQ_USER_PRESETS;
import static me.aap.fermata.media.pref.MediaPrefs.VIRT_ENABLED;
import static me.aap.fermata.media.pref.MediaPrefs.VIRT_MODE;
import static me.aap.fermata.media.pref.MediaPrefs.VIRT_STRENGTH;
import static me.aap.fermata.media.pref.MediaPrefs.VOL_BOOST_ENABLED;
import static me.aap.fermata.media.pref.MediaPrefs.VOL_BOOST_STRENGTH;
import static me.aap.fermata.media.pref.MediaPrefs.getUserPresetBands;
import static me.aap.fermata.media.pref.PlaybackControlPrefs.getTimeMillis;
import static me.aap.utils.async.Completed.completed;
import static me.aap.utils.async.Completed.completedNull;
import static me.aap.utils.async.Completed.completedVoid;
import static me.aap.utils.function.CheckedRunnable.runWithRetry;
import static me.aap.utils.misc.Assert.assertNotNull;
import static me.aap.utils.misc.MiscUtils.ifNotNull;

import android.annotation.SuppressLint;
import android.content.AsyncQueryHandler;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.media.AudioManager;
import android.media.audiofx.BassBoost;
import android.media.audiofx.Equalizer;
import android.media.audiofx.LoudnessEnhancer;
import android.media.audiofx.Virtualizer;
import android.media.session.PlaybackState;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.support.v4.media.MediaDescriptionCompat;
import android.support.v4.media.MediaMetadataCompat;
import android.support.v4.media.session.MediaSessionCompat;
import android.support.v4.media.session.MediaSessionCompat.QueueItem;
import android.support.v4.media.session.PlaybackStateCompat;
import android.text.TextUtils;
import android.view.KeyEvent;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.media.AudioAttributesCompat;
import androidx.media.AudioFocusRequestCompat;
import androidx.media.AudioManagerCompat;

import java.io.Closeable;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Queue;

import me.aap.fermata.BuildConfig;
import me.aap.fermata.FermataApplication;
import me.aap.fermata.R;
import me.aap.fermata.media.engine.AudioEffects;
import me.aap.fermata.media.engine.MediaEngine;
import me.aap.fermata.media.engine.MediaEngineManager;
import me.aap.fermata.media.engine.MediaEngineProvider;
import me.aap.fermata.media.engine.SubtitleStreamInfo;
import me.aap.fermata.media.lib.MediaLib;
import me.aap.fermata.media.lib.MediaLib.BrowsableItem;
import me.aap.fermata.media.lib.MediaLib.Favorites;
import me.aap.fermata.media.lib.MediaLib.Item;
import me.aap.fermata.media.lib.MediaLib.PlayableItem;
import me.aap.fermata.media.lib.MediaLib.StreamItem;
import me.aap.fermata.media.pref.BrowsableItemPrefs;
import me.aap.fermata.media.pref.MediaLibPrefs;
import me.aap.fermata.media.pref.MediaPrefs;
import me.aap.fermata.media.pref.PlayableItemPrefs;
import me.aap.fermata.media.pref.PlaybackControlPrefs;
import me.aap.fermata.media.sub.SubGrid;
import me.aap.fermata.media.sub.Subtitles;
import me.aap.fermata.ui.view.VideoView;
import me.aap.fermata.ui.fragment.YoldaLoop;
import me.aap.utils.async.FutureSupplier;
import me.aap.utils.collection.CollectionUtils;
import me.aap.utils.event.EventBroadcaster;
import me.aap.utils.function.BiConsumer;
import me.aap.utils.function.Consumer;
import me.aap.utils.holder.Holder;
import me.aap.utils.log.Log;
import me.aap.utils.net.NetServer;
import me.aap.utils.pref.PreferenceStore;
import me.aap.utils.ui.UiUtils;
import me.aap.utils.ui.activity.ActivityDelegate;

/**
 * @author Andrey Pavlenko
 */
public class MediaSessionCallback extends MediaSessionCompat.Callback
		implements MediaSessionCallbackAssistant, MediaEngine.Listener,
		AudioManager.OnAudioFocusChangeListener, EventBroadcaster<MediaSessionCallback.Listener>,
		BiConsumer<SubGrid.Position, Subtitles.Text>, Closeable {
	public static final String EXTRA_POS = "me.aap.fermata.extra.pos";
	private static final String CUSTOM_ACTION_RW = "me.aap.fermata.action.rewind";
	private static final String CUSTOM_ACTION_FF = "me.aap.fermata.action.fastForward";
	private static final String CUSTOM_ACTION_REPEAT_ENABLE = "me.aap.fermata.action.repeat.enable";
	private static final String CUSTOM_ACTION_REPEAT_DISABLE =
			"me.aap.fermata.action.repeat" + ".disable";
	private static final String CUSTOM_ACTION_SHUFFLE_ENABLE =
			"me.aap.fermata.action.shuffle" + ".enable";
	private static final String CUSTOM_ACTION_SHUFFLE_DISABLE =
			"me.aap.fermata.action.shuffle.disable";
	private static final String CUSTOM_ACTION_FAVORITES_ADD = "me.aap.fermata.action.favorites.add";
	private static final String CUSTOM_ACTION_FAVORITES_REMOVE =
			"me.aap.fermata.action.favorites.remove";
	private static final long SUPPORTED_ACTIONS =
			ACTION_PLAY | ACTION_STOP | ACTION_PAUSE | ACTION_PLAY_PAUSE | ACTION_PLAY_FROM_MEDIA_ID |
					ACTION_PLAY_FROM_SEARCH | ACTION_PLAY_FROM_URI | ACTION_SKIP_TO_PREVIOUS |
					ACTION_SKIP_TO_NEXT | ACTION_SKIP_TO_QUEUE_ITEM | ACTION_REWIND | ACTION_FAST_FORWARD |
					ACTION_SEEK_TO | ACTION_SET_REPEAT_MODE | ACTION_SET_SHUFFLE_MODE;
	private final Collection<ListenerRef<MediaSessionCallback.Listener>> listeners =
			new LinkedList<>();
	private final MediaLib lib;
	private final FermataMediaService service;
	private final MediaSessionCompat session;
	private final PlaybackControlPrefs playbackControlPrefs;
	private final Handler handler;
	private final AudioManager audioManager;
	private final AudioFocusRequestCompat audioFocusReq;
	private final PlaybackStateCompat.CustomAction customRewind;
	private final PlaybackStateCompat.CustomAction customFastForward;
	private final PlaybackStateCompat.CustomAction customRepeatEnable;
	private final PlaybackStateCompat.CustomAction customRepeatDisable;
	private final PlaybackStateCompat.CustomAction customShuffleEnable;
	private final PlaybackStateCompat.CustomAction customShuffleDisable;
	private final PlaybackStateCompat.CustomAction customFavoritesAdd;
	private final PlaybackStateCompat.CustomAction customFavoritesRemove;
	private final BroadcastReceiver onNoisy;
	@Nullable
	private final BroadcastReceiver onCarConnection;
	@Nullable
	private final AsyncQueryHandler carConnectionQuery;
	private boolean carConnected;
	private MediaEngine engine;
	private boolean playOnPrepared;
	private boolean playOnAudioFocus;
	private boolean isMuted;
	private boolean tryAnotherEngine;
	@NonNull
	private PlaybackStateCompat currentState;
	private Queue<Prioritized<VideoView>> videoView;
	private Queue<Prioritized<MediaSessionCallbackAssistant>> assistants;
	private FutureSupplier<?> playerTask = completedVoid();
	private MediaMetadataCompat metadata;

	public MediaSessionCallback(FermataMediaService service, MediaSessionCompat session,
															MediaLib lib,
															PlaybackControlPrefs playbackControlPrefs, Handler handler) {
		this.lib = lib;
		this.service = service;
		this.session = session;
		this.playbackControlPrefs = playbackControlPrefs;
		this.handler = handler;
		Context ctx = lib.getContext();

		customRewind = new PlaybackStateCompat.CustomAction.Builder(CUSTOM_ACTION_RW,
				ctx.getString(R.string.rewind), R.drawable.rw).build();
		customFastForward = new PlaybackStateCompat.CustomAction.Builder(CUSTOM_ACTION_FF,
				ctx.getString(R.string.fast_forward), R.drawable.ff).build();
		customRepeatEnable = new PlaybackStateCompat.CustomAction.Builder(CUSTOM_ACTION_REPEAT_ENABLE,
				ctx.getString(R.string.repeat), R.drawable.repeat).build();
		customRepeatDisable =
				new PlaybackStateCompat.CustomAction.Builder(CUSTOM_ACTION_REPEAT_DISABLE,
						ctx.getString(R.string.repeat_disable), R.drawable.repeat_filled).build();
		customShuffleEnable =
				new PlaybackStateCompat.CustomAction.Builder(CUSTOM_ACTION_SHUFFLE_ENABLE,
						ctx.getString(R.string.shuffle), R.drawable.shuffle).build();
		customShuffleDisable =
				new PlaybackStateCompat.CustomAction.Builder(CUSTOM_ACTION_SHUFFLE_DISABLE,
						ctx.getString(R.string.shuffle_disable), R.drawable.shuffle_filled).build();
		customFavoritesAdd = new PlaybackStateCompat.CustomAction.Builder(CUSTOM_ACTION_FAVORITES_ADD,
				ctx.getString(R.string.favorites_add), R.drawable.favorite).build();
		customFavoritesRemove =
				new PlaybackStateCompat.CustomAction.Builder(CUSTOM_ACTION_FAVORITES_REMOVE,
						ctx.getString(R.string.favorites_remove), R.drawable.favorite_filled).build();

		currentState = new PlaybackStateCompat.Builder().setActions(SUPPORTED_ACTIONS).build();
		setPlaybackState(currentState);
		session.setActive(true);

		audioManager = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);

		if (audioManager != null) {
			AudioAttributesCompat focusAttrs =
					new AudioAttributesCompat.Builder().setUsage(AudioAttributesCompat.USAGE_MEDIA)
							.setContentType(AudioAttributesCompat.CONTENT_TYPE_MUSIC).build();
			audioFocusReq = new AudioFocusRequestCompat.Builder(
					AudioManagerCompat.AUDIOFOCUS_GAIN).setAudioAttributes(focusAttrs)
					.setWillPauseWhenDucked(false).setOnAudioFocusChangeListener(this).build();
		} else {
			audioFocusReq = null;
		}

		onNoisy = new BroadcastReceiver() {
			@Override
			public void onReceive(Context context, Intent intent) {
				if (ACTION_AUDIO_BECOMING_NOISY.equals(intent.getAction())) {
					Log.i("Received ACTION_AUDIO_BECOMING_NOISY event");
					onPause();
				}
			}
		};
		ctx.registerReceiver(onNoisy, new IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY));

		if (BuildConfig.AUTO) {
			// Switching the car off doesn't always end the car screen or send a pause, and the playback
			// would carry on from the phone. Android Auto broadcasts the connection changes to car apps.
			// Like the Car App Library's CarConnection, query the state off the main thread on each one.
			carConnectionQuery = new AsyncQueryHandler(ctx.getContentResolver()) {
				@Override
				protected void onQueryComplete(int token, Object cookie, Cursor c) {
					boolean connected = isCarConnected(c);
					if (carConnected && !connected) onPause();
					if (!carConnected && connected) yoldaCarAt = android.os.SystemClock.elapsedRealtime();
					// Yolda: araç bağlanınca son dinleneni çal (Ayarlar kartından kapatılabilir)
					if (!carConnected && connected && !isPlaying() && ctx.getSharedPreferences(
							me.aap.fermata.ui.view.YoldaStyle.PREFS, Context.MODE_PRIVATE).getBoolean("car_autoplay", true)) {
						// TV'de kaldıysa açılışta kendiliğinden oynatma (kullanıcı isteği); müzik / radyo sürer
						lib.getLastPlayedItem().main().onSuccess(last -> {
							if (yoldaIsTv(last)) {
								me.aap.fermata.ui.fragment.YoldaLog.add("Araç bağlandı: son çalan TV, kendiliğinden açılmadı");
							} else if (!isPlaying()) {
								me.aap.fermata.ui.fragment.YoldaLog.add("Araç bağlandı: son dinlenen çalınıyor");
								onPlay();
							}
						});
					}
					carConnected = connected;
				}
			};
			onCarConnection = new BroadcastReceiver() {
				@Override
				public void onReceive(Context context, Intent intent) {
					queryCarConnection();
				}
			};
			ContextCompat.registerReceiver(ctx, onCarConnection,
					new IntentFilter("androidx.car.app.connection.action.CAR_CONNECTION_UPDATED"),
					ContextCompat.RECEIVER_EXPORTED);
			queryCarConnection();
		} else {
			carConnectionQuery = null;
			onCarConnection = null;
		}
	}

	private void queryCarConnection() {
		if (carConnectionQuery == null) return;
		carConnectionQuery.startQuery(0, null, Uri.parse("content://androidx.car.app.connection"),
				new String[]{"CarConnectionState"}, null, null, null);
	}

	private static boolean isCarConnected(@Nullable Cursor c) {
		if (c == null) return false;
		try (c) {
			return c.moveToNext() && (c.getInt(0) != 0); // 0: CONNECTION_TYPE_NOT_CONNECTED
		} catch (Exception ex) {
			Log.d(ex, "Failed to read the car connection");
			return false;
		}
	}

	public Context getContext() {
		var ctx = getMediaLib().getContext();
		if (BuildConfig.AUTO) {
			var f = ActivityDelegate.getContextToDelegate();
			if (f != null) {
				var d = f.apply(ctx);
				if (d != null) ctx = d.getContext();
			}
		}
		return ctx;
	}

	public MediaLib getMediaLib() {
		return lib;
	}

	public MediaEngineManager getEngineManager() {
		return lib.getMediaEngineManager();
	}

	@Nullable
	public MediaEngine getEngine() {
		return engine;
	}

	public void setEngine(MediaEngine engine) {
		if (this.engine == engine) return;
		playerTask.cancel();
		onStop();
		this.engine = engine;
	}

	@Nullable
	public PlayableItem getCurrentItem() {
		MediaEngine eng = getEngine();
		return (eng == null) ? null : eng.getSource();
	}

	public MediaSessionCompat getSession() {
		return session;
	}

	@NonNull
	public PlaybackControlPrefs getPlaybackControlPrefs() {
		return playbackControlPrefs;
	}

	@Override
	public Collection<ListenerRef<Listener>> getBroadcastEventListeners() {
		return listeners;
	}

	public void addVideoView(VideoView view, int priority) {
		if (this.videoView == null) {
			videoView = new PriorityQueue<>(2);
		} else {
			for (Prioritized<VideoView> s : videoView) {
				if (s.obj == view) return;
			}
		}

		videoView.add(new Prioritized<>(view, priority));
		MediaEngine eng = getEngine();

		if (eng != null) {
			PlayableItem i = eng.getSource();
			if (i.isVideo()) eng.setVideoView(getVideoView());
		}
	}

	public void removeVideoView(VideoView view) {
		MediaEngine eng = getEngine();

		if (removeFromQueue(videoView, view)) {
			if (videoView.isEmpty()) {
				videoView = null;
				if (eng != null) eng.setVideoView(null);
			} else if (eng != null) {
				eng.setVideoView(getVideoView());
			}
		}
	}

	@Nullable
	public VideoView getVideoView() {
		if (videoView == null) return null;
		Prioritized<VideoView> w = videoView.peek();
		return (w == null) ? null : w.obj;
	}

	public void addAssistant(MediaSessionCallbackAssistant a, int priority) {
		if (assistants == null) assistants = new PriorityQueue<>(2);
		assistants.add(new Prioritized<>(a, priority));
	}

	public void removeAssistant(MediaSessionCallbackAssistant a) {
		removeFromQueue(assistants, a);
	}

	@NonNull
	public Handler getHandler() {
		return handler;
	}

	@NonNull
	public MediaSessionCallbackAssistant getAssistant() {
		if (assistants == null) return this;
		Prioritized<MediaSessionCallbackAssistant> w = assistants.peek();
		return (w == null) ? this : w.obj;
	}

	public boolean hasCustomEngineProvider() {
		return getEngineManager().hasCustomEngineProvider();
	}

	public void setCustomEngineProvider(@NonNull MediaEngineProvider engineProvider) {
		getEngineManager().setCustomEngineProvider(engineProvider);
		if (getEngine() != null) {
			if (isPlaying()) onStop(true).onSuccess(v -> handler.post(this::play));
			else onStop();
		}
	}

	public void removeCustomEngineProvider(MediaEngineProvider engineProvider) {
		if (getEngineManager().removeCustomEngineProvider(engineProvider)) {
			if (isPlaying()) onStop(true).onSuccess(v -> handler.post(this::play));
			else onStop();
		}
	}

	@NonNull
	@Override
	public FutureSupplier<PlayableItem> getPrevPlayable(Item i) {
		MediaSessionCallbackAssistant a = getAssistant();
		return (a == this) ? MediaSessionCallbackAssistant.super.getPrevPlayable(i) :
				a.getPrevPlayable(i);
	}

	@NonNull
	@Override
	public FutureSupplier<PlayableItem> getNextPlayable(Item i) {
		MediaSessionCallbackAssistant a = getAssistant();
		return (a == this) ? MediaSessionCallbackAssistant.super.getNextPlayable(i) :
				a.getNextPlayable(i);
	}

	private static <T> boolean removeFromQueue(Queue<Prioritized<T>> q, T t) {
		if (q == null) return false;
		for (Iterator<Prioritized<T>> it = q.iterator(); it.hasNext(); ) {
			if (it.next().obj == t) {
				it.remove();
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean onMediaButtonEvent(Intent mediaButtonEvent) {
		KeyEvent e = mediaButtonEvent.getParcelableExtra(Intent.EXTRA_KEY_EVENT);
		if (e == null) return super.onMediaButtonEvent(mediaButtonEvent);
		return handleKeyEvent(this, e, (i, ke) -> super.onMediaButtonEvent(mediaButtonEvent));
	}

	public void close() {
		onStop();
		session.setActive(false);
		lib.getContext().unregisterReceiver(onNoisy);
		if (onCarConnection != null) lib.getContext().unregisterReceiver(onCarConnection);
		if (carConnectionQuery != null) carConnectionQuery.cancelOperation(0);
		removeBroadcastListeners();
		metadata = null;
	}

	@Override
	public void onPrepare() {
		playerTask.cancel();
		playerTask = prepare();
	}

	private FutureSupplier<Void> prepare() {
		int st = getPlaybackState().getState();

		if ((st != PlaybackState.STATE_NONE) && (st != PlaybackState.STATE_ERROR)) {
			return completedVoid();
		}

		return lib.getLastPlayedItem().then(this::prepareItem).then(i -> {
			if (i == null) return completedVoid();
			if (i.isVideo() || !i.isSeekable()) {
				setPlaybackState(createPlayingState(i, STATE_STOPPED, 0, 0, 1f));
				return i.getMediaData().onSuccess(this::setMetadata).cast();
			}

			engine = getEngineManager().createEngine(engine, i, this);
			Log.d("MediaEngine ", engine + " created for ", i);
			if (engine == null) return completedVoid();

			playOnPrepared = false;
			if (i.isVideo() && (videoView != null)) engine.setVideoView(getVideoView());
			tryAnotherEngine = true;
			engine.prepare(i);
			return completedVoid();
		});
	}

	/** Yolda: ses kısa süreli odak kaybıyla sessize alınmış mı. */
	public boolean isYoldaMuted() {
		return isMuted;
	}

	/** Yolda: sessize alınmışsa sesi aç (kullanıcı ▶ ya da "sesi aç" dedi, ya da odak uzun süre gelmedi). */
	public boolean yoldaUnmute(String why) {
		if (!isMuted) return false;
		isMuted = false;
		var eng = getEngine();
		if (eng != null) eng.unmute(getContext());
		me.aap.fermata.ui.fragment.YoldaLog.add("Ses yeniden açıldı: " + why);
		return true;
	}

	/** Canlı TV kanalı mı (görüntülü yayın). */
	public static boolean yoldaIsTv(@Nullable PlayableItem i) {
		return (i != null) && i.isStream() && i.isVideo();
	}

	/** Oturum (servis) açıldığı an: açılışta dışarıdan gelen "oynat" isteğini ayırmak için. */
	private final long yoldaCreated = android.os.SystemClock.elapsedRealtime();

	/**
	 * Açılışta dışarıdan (Android Auto, kulaklık, araç) gelen "oynat": son çalan TV ise kendiliğinden açılmaz
	 * (kullanıcı isteği). Uygulamanın kendi düğmeleri her zaman oynatır.
	 */
	private boolean yoldaBlockStartTv(boolean stopped) {
		long now = android.os.SystemClock.elapsedRealtime();
		// oynatıcı kapalıyken (✕) dışarıdan gelen oynat her zaman engellenir: araç günlüğü 10 Ara, Android Auto'nun
		// oynat isteği bağlantı yayınından önce geldi, servis de 2 dakikadan eski olduğu için TRT Haber açıldı
		if (!stopped && (now - yoldaCreated > 120_000) && !yoldaJustConnected()) return false;
		return yoldaExternal();
	}

	/** İstek uygulamanın kendisinden değil (Android Auto, kulaklık, araç düğmesi). */
	private boolean yoldaExternal() {
		try {
			var ci = session.getCurrentControllerInfo();
			return (ci != null) && !lib.getContext().getPackageName().equals(ci.getPackageName());
		} catch (Throwable ex) {
			return false;
		}
	}

	/** Oynatıcı kapalı ya da hiç açılmamış (duraklatılmış değil). */
	static boolean yoldaStoppedState(int st) {
		return (st == PlaybackStateCompat.STATE_NONE) || (st == PlaybackStateCompat.STATE_STOPPED)
				|| (st == PlaybackStateCompat.STATE_ERROR);
	}

	/** Araç bağlantısının kurulduğu an (0: hiç). */
	private static volatile long yoldaCarAt;

	/** Araç 20 sn içinde bağlandı mı (Android Auto bağlanınca son çalanı kendiliğinden sürdürmek ister). */
	private static boolean yoldaJustConnected() {
		long at = yoldaCarAt;
		return (at != 0) && (android.os.SystemClock.elapsedRealtime() - at < 20_000);
	}

	@Override
	public void onPlay() {
		if (yoldaNetItem != null) { // internet beklenirken "oynat": hemen dene
			yoldaNetReplay();
			return;
		}
		// müzik YouTube Music sitesinde çalıyor: "oynat" onu sürdürür, son yayını (TRT 1) açmaz
		if (!isPlaying() && me.aap.fermata.ui.fragment.YoldaMusicPlayer.playingViaYoutube()) {
			me.aap.fermata.ui.fragment.YoldaLog.add("Oynat isteği: müzik YouTube Music'te, son yayın açılmadı");
			me.aap.fermata.ui.fragment.YoldaMusicPlayer.toggleWeb(true);
			return;
		}
		// araç yeniden bağlanınca Android Auto duraklatılmış TV'yi "oynat" ile sürdürüyordu: görüntüsüz video çözülürken
		// bağlantı 15-30 sn'de bir kopuyordu (araç günlüğü). Bağlantıdan hemen sonra dışarıdan gelen oynat TV'yi açmaz.
		int st = getPlaybackState().getState();
		if (yoldaExternal()) {
			try {
				me.aap.fermata.ui.fragment.YoldaLog.add("Dışarıdan oynat isteği: "
						+ session.getCurrentControllerInfo().getPackageName() + " · durum " + st);
			} catch (Throwable ignore) {
			}
		}
		if (((st != PlaybackStateCompat.STATE_PAUSED) || yoldaJustConnected())
				&& yoldaBlockStartTv(yoldaStoppedState(st))) {
			lib.getLastPlayedItem().main().onSuccess(last -> {
				if (yoldaIsTv(last)) {
					me.aap.fermata.ui.fragment.YoldaLog.add("Açılışta dışarıdan oynat isteği: son çalan TV, kendiliğinden açılmadı");
				} else {
					yoldaUnmute("oynat");
					playerTask.cancel();
					playerTask = play();
				}
			});
			return;
		}
		yoldaUnmute("oynat");
		playerTask.cancel();
		playerTask = play();
	}

	@SuppressLint("SwitchIntDef")
	public FutureSupplier<Void> play() {
		PlaybackStateCompat state = getPlaybackState();

		switch (state.getState()) {
			case STATE_NONE, STATE_STOPPED, STATE_ERROR -> {
				return lib.getLastPlayedItem().then(this::prepareItem).then(i -> {
					if (i != null) {
						playPreparedItem(i, lib.getLastPlayedPosition(i));
					} else {
						// Report it right away, rather than leaving the caller (e.g. Android Auto's autoplay) waiting
						setMetadata(null);
						setPlaybackState(new PlaybackStateCompat.Builder().setActions(SUPPORTED_ACTIONS)
								.setState(STATE_ERROR, 0, 1.0f)
								.setErrorMessage(PlaybackStateCompat.ERROR_CODE_NOT_SUPPORTED,
										lib.getContext().getString(R.string.nothing_to_resume)).build());
					}
					return completedVoid();
				});
			}
			case STATE_PAUSED -> {
				if (yoldaHolding()) { // canlı yayın: eski tampondan değil, canlı yerinden
					PlayableItem i = yoldaHeld;
					yoldaHeld = null;
					playItem(i, 0);
					return completedVoid();
				}
				MediaEngine eng = getEngine();
				assert (eng != null);
				assert (eng.getSource() != null);
				if (!eng.requestAudioFocus(audioManager, audioFocusReq)) {
					Log.i("Audio focus request failed");
					return completedVoid();
				}
				long pos = state.getPosition();
				float speed = getSpeed(engine.getSource());
				state =
						new PlaybackStateCompat.Builder(state).setState(PlaybackStateCompat.STATE_PLAYING, pos,
								speed).build();
				setPlaybackState(state);
				eng.setPosition(pos);
				start(eng, speed);
			}
			default -> {
			}
		}

		return completedVoid();
	}

	@Override
	public void onPlayFromMediaId(String mediaId, Bundle extras) {
		playerTask.cancel();
		playerTask = playFromMediaId(mediaId, extras);
	}

	private FutureSupplier<Void> playFromMediaId(String mediaId, Bundle extras) {
		return lib.getItem(mediaId).then(i -> {
			if (i instanceof PlayableItem) {
				return completed((PlayableItem) i);
			} else if (i instanceof BrowsableItem) {
				return ((BrowsableItem) i).getFirstPlayable();
			} else {
				return completedNull();
			}
		}).then(this::prepareItem).then(pi -> {
			if (pi != null) {
				long pos = (extras == null) ? 0 : extras.getLong(EXTRA_POS, 0);
				playPreparedItem(pi, pos);
			} else {
				String msg =
						lib.getContext().getResources().getString(R.string.err_failed_to_play, mediaId);
				Log.w(msg);
				PlaybackStateCompat state = new PlaybackStateCompat.Builder().setActions(SUPPORTED_ACTIONS)
						.setState(STATE_ERROR, 0, 1.0f)
						.setErrorMessage(PlaybackStateCompat.ERROR_CODE_UNKNOWN_ERROR, msg).build();
				setPlaybackState(state);
			}

			return completedVoid();
		});
	}

	@Override
	public void onPlayFromSearch(String query, Bundle extras) {
		Log.i("Search query received: " + query);
		getMediaLib().getMetadataRetriever().queryId(query).onSuccess(id -> {
			if (id != null) {
				Log.i("Playing media from search: " + id);
				onPlayFromMediaId(id, null);
			} else {
				Log.i("No media found for query: " + query + ". Playing last item");
			}
		});
	}

	@Override
	public void onPause() {
		// Yolda: sesli okuma sürüyorsa (haberler, uzun yanıt) duraklat tuşu önce okumayı keser, müzik sürer
		if (me.aap.fermata.ui.fragment.YoldaSpeak.isSpeaking()) {
			me.aap.fermata.ui.fragment.YoldaSpeak.stop();
			return;
		}
		if (yoldaNetItem != null) { // internet beklenirken duraklatıldı: bağlantı gelince çalmaya başlamasın
			onStop();
			return;
		}
		PlayableItem i;
		MediaEngine eng = getEngine();
		if ((eng == null) || ((i = eng.getSource()) == null)) return;

		if (!eng.canPause()) {
			onStop();
			return;
		}

		// tanı: "video bir anda duraklıyor" — kim duraklattı (Menü → Tanı günlüğü)
		if (isPlaying()) me.aap.fermata.ui.fragment.YoldaLog.add("Oynatma duraklatıldı: " + pauseCaller()
				+ " · " + eng.getClass().getSimpleName());
		me.aap.fermata.ui.fragment.YoldaMusicPlayer.notePause(); // sitede çalan şarkı: sayfa ölürse kendiliğinden çalmasın
		eng.pause();
		eng.getPosition().and(eng.getSpeed()).main().onSuccess(h -> {
			if (eng != getEngine()) return;
			long qid = currentState.getActiveQueueItemId();
			setLastPlayed(i, h.value1);
			PlaybackStateCompat state = createPlayingState(i, true, qid, h.value1, h.value2);
			setPlaybackState(state);
		});
	}

	@Nullable
	private PlayableItem yoldaHeld;

	/**
	 * Ekrandaki canlı TV'yi duraklatır: görüntü son karede kalır, sürdürünce yayın canlı yerinden açılır. Canlı yayın
	 * {@link #onPause()} ile tamamen kapanıyor, video ekranı gidiyordu.
	 */
	public boolean yoldaHoldLive() {
		MediaEngine eng = getEngine();
		PlayableItem i = (eng == null) ? null : eng.getSource();
		if ((i == null) || !isPlaying() || !i.isVideo() || eng.canPause()) return false;
		yoldaHeld = i;
		long qid = currentState.getActiveQueueItemId();
		eng.yoldaHold();
		setPlaybackState(createPlayingState(i, true, qid, 0, 1f));
		me.aap.fermata.ui.fragment.YoldaLog.add("Canlı yayın duraklatıldı: " + i.getName());
		return true;
	}

	private boolean yoldaHolding() {
		MediaEngine eng = getEngine();
		return (yoldaHeld != null) && (eng != null) && (eng.getSource() == yoldaHeld) && (currentState.getState() == STATE_PAUSED);
	}

	@Override
	public void onStop() {
		onStop(true);
	}

	private FutureSupplier<?> onStop(boolean setPosition) {
		MediaEngine eng = getEngine();

		if (setPosition && (eng != null)) {
			PlayableItem i = eng.getSource();
			// Without a source there is no position to save, and an engine whose page is gone may
			// never answer
			if ((i == null) || i.isExternal()) return onStop(eng, -1);
			else return eng.getPosition().main().then(pos -> onStop(eng, pos));
		} else {
			return onStop(eng, -1);
		}
	}

	private FutureSupplier<?> onStop(MediaEngine eng, long pos) {
		yoldaNetCancel();
		boolean external = false;

		if (eng != null) {
			PlayableItem i = eng.getSource();
			external = (i != null) && i.isExternal();
			if ((pos != -1) && (i != null)) setLastPlayed(i, pos);

			eng.stop();
			eng.releaseAudioFocus(audioManager, audioFocusReq);
			eng.close();
			if (eng == engine) engine = null;
		}

		stopped();
		// An external item (e.g. a web video) can't be resumed from here, don't keep showing it
		if (external) setMetadata(null);
		return completedVoid();
	}

	private void stopped() {
		if (getPlaybackState().getState() != STATE_STOPPED) {
			PlaybackStateCompat state = new PlaybackStateCompat.Builder().setActions(SUPPORTED_ACTIONS)
					.setState(STATE_STOPPED, 0, 1.0f).build();
			setPlaybackState(state);
		}

		session.setQueue(null);
		session.setActive(false);
	}

	@Override
	public void onSeekTo(long position) {
		MediaEngine eng = getEngine();
		if ((eng == null) || (eng.getSource() == null)) return;

		eng.getSpeed().onSuccess(speed -> {
			PlaybackStateCompat state = getPlaybackState();
			eng.setPosition(position);
			PlaybackStateCompat.Builder b = new PlaybackStateCompat.Builder(state);
			b.setState(state.getState(), position, speed);
			setPlaybackState(b.build());
		});
	}

	/**
	 * Yolda Müzik listesi çalıyorken direksiyon / araç ekranı ‹ › tuşları: true dönerse Yolda kendi sırasında
	 * önceki/sonraki şarkıya geçmiştir (YouTube oynatıcısının kendi önerisine gidilmez).
	 */
	public static volatile java.util.function.IntPredicate yoldaSkip;
	/**
	 * Yolda: hiçbir şey çalmıyorken aracın önceki / sonraki tuşları (TRACK, direksiyon) kart destesinde gezinir.
	 * true dönerse tuş orada işlendi.
	 */
	public static volatile java.util.function.IntPredicate yoldaIdleNav;

	private boolean yoldaIdle(int dir) {
		java.util.function.IntPredicate n = yoldaIdleNav;
		// yalnız hiçbir şey yüklü değilken (arabellek dolarken ya da duraklatılmışken tuşlar şarkı / kanal değiştirir)
		if ((n == null) || (getEngine() != null) || isPlaying() || (yoldaOpeningItem() != null)) return false;
		try {
			return n.test(dir);
		} catch (Throwable ex) {
			return false;
		}
	}

	// ---- Yolda: açılış süresi (tanı günlüğü ve oynatıcı çubuğundaki "Bağlanıyor…") ----
	private static volatile long yoldaOpenStart;
	private static volatile String yoldaOpenName;
	@Nullable
	private static volatile PlayableItem yoldaOpenItem;

	/** Açılmakta olan (dokunulmuş ama henüz çalmayan) öğe; yoksa null. */
	@Nullable
	public static PlayableItem yoldaOpeningItem() {
		PlayableItem w = yoldaNetItem;
		if (w != null) return w; // tünel: internet bekleniyor, adı ekranda kalsın
		PlayableItem i = yoldaOpenItem;
		if ((i != null) && (android.os.SystemClock.elapsedRealtime() - yoldaOpenStart > 30_000)) return null;
		return i;
	}

	@Nullable
	private volatile MediaMetadataCompat yoldaShown;

	/** Oturuma yazar ve aynısını elde tutar ({@link #getYoldaMetadata}). */
	private void publish(@Nullable MediaMetadataCompat md) {
		yoldaShown = md;
		session.setMetadata(md);
	}

	/**
	 * Oturumun güncel bilgisi (bildirimde ve araç ekranında görünen ad / resim). Oturumdan geri okunmaz: her okuma
	 * kapağın yeni bir kopyasını veriyordu (saniyede birkaç resim), ana sayfa da kapak değişti sanıp donuyordu.
	 */
	@Nullable
	public MediaMetadataCompat getYoldaMetadata() {
		return yoldaShown;
	}

	/** "Kaldığın yerden" geçmişi: ne çalındı, ne zaman, ne kadarı (akışlarda adresiyle). */
	private void yoldaHistory(PlayableItem i, long position) {
		try {
			String kind = i.isStream() ? (i.isVideo() ? "TV" : "Radyo") : (i.isVideo() ? "Video" : "Müzik");
			String url = (i instanceof me.aap.fermata.media.radio.YoldaStreamItem s) ? s.getStreamUrl() : null;
			android.content.Context ctx = lib.getContext();
			String id = i.getId(), name = i.getName();
			me.aap.fermata.ui.view.YoldaNowPlaying.External song = i.getClass().getName().contains("Youtube")
					? me.aap.fermata.ui.view.YoldaNowPlaying.external(this) : null;
			if (song != null) { // sitede çalan şarkı "video" diye yazılıyor, kapatınca ortada video olarak kalıyordu
				me.aap.fermata.ui.fragment.YoldaPlayHistory.add(ctx, "ytm://" + song.track().id(), song.track().title(), "Müzik", null,
						position, Math.max(0, song.track().durationSec()) * 1000L);
				return;
			}
			if (i.isStream()) {
				me.aap.fermata.ui.fragment.YoldaPlayHistory.add(ctx, id, name, kind, url, 0, 0);
				return;
			}
			i.getDuration().main().onCompletion((dur, err) -> me.aap.fermata.ui.fragment.YoldaPlayHistory.add(ctx, id, name,
					kind, url, position, (dur != null) ? dur : 0));
		} catch (Throwable ignore) {
		}
	}

	// ---- Yolda: tünel (yayın sürerken internet kesildi) ----
	/** En çok bu kadar beklenir; sonra "Açılamadı" yazılır. */
	private static final long NET_WAIT_MS = 10 * 60_000L;
	/** İnternetin dönmesi beklenen yayın / şarkı; beklenmiyorsa null. */
	@Nullable
	private static volatile PlayableItem yoldaNetItem;
	@Nullable
	private String yoldaNetId, yoldaStartedId;
	private long yoldaNetSince, yoldaStartedAt, yoldaNetPos;
	private int yoldaNetTries, yoldaNetUp;
	/** Oynatmayı kullanıcı değil bekleme başlattı: deneme sayısı sıfırlanmasın. */
	private boolean yoldaNetReplay;
	private final Runnable yoldaNetTick = this::yoldaNetCheck;

	/** Yayın internetin dönmesini mi bekliyor ("İnternet bekleniyor…"). */
	public static boolean yoldaNetWaiting() {
		return yoldaNetItem != null;
	}

	private boolean yoldaOnline() {
		try {
			android.net.ConnectivityManager cm =
					(android.net.ConnectivityManager) lib.getContext().getSystemService(Context.CONNECTIVITY_SERVICE);
			android.net.Network n = cm.getActiveNetwork();
			android.net.NetworkCapabilities c = (n == null) ? null : cm.getNetworkCapabilities(n);
			return (c != null) && c.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET);
		} catch (Throwable ex) {
			return true; // bilinmiyor: eski davranış
		}
	}

	/** Beklemeyi bırak (kullanıcı durdurdu, başka bir şey açıldı, ses başka uygulamaya geçti). */
	private void yoldaNetCancel() {
		yoldaNetItem = null;
		handler.removeCallbacks(yoldaNetTick);
	}

	/**
	 * Tünelde canlı yayın ya da şarkı kesilince oynatma tamamen duruyordu. İnternet yoksa (ya da az önce çalan yayın
	 * şebeke dönerken hata verdiyse) öğe bekletilir, bağlantı gelince kendiliğinden sürer.
	 * @param stalled oynatıcı hata vermedi ama internet kesilince sustu (Android'in kendi oynatıcısı)
	 * @return true: bekleniyor, hata gösterme
	 */
	private boolean yoldaWaitNet(MediaEngine eng, @Nullable PlayableItem i, boolean stalled) {
		boolean music = (i instanceof me.aap.fermata.media.yt.YtMusicItem) || yoldaNetFile(i); // yeri olan içerik
		if ((i == null) || !(i.isStream() || music)) return false;
		long now = android.os.SystemClock.elapsedRealtime();
		String id = i.getId();
		boolean played = id.equals(yoldaStartedId) && (now - yoldaStartedAt > 20_000);
		yoldaStartedId = null;
		if (played || !id.equals(yoldaNetId) || (yoldaNetSince == 0)) { // yeni kesinti
			yoldaNetId = id;
			yoldaNetSince = now;
			yoldaNetTries = 0;
		}
		if (now - yoldaNetSince > NET_WAIT_MS) {
			yoldaNetSince = 0;
			return false;
		}
		if (!stalled && yoldaOnline()) {
			// internet var: beklerken yeniden denenen yayına ve az önce çalan radyoya birkaç şans daha; diğerleri eski yolda
			boolean again = (yoldaNetTries > 0) || (played && !i.isVideo() && !music);
			if (!again || (yoldaNetTries >= 4)) {
				yoldaNetSince = 0;
				return false;
			}
		}
		PlaybackStateCompat st = getPlaybackState();
		if (music && (yoldaNetTries == 0)) yoldaNetPos = (st != null) ? Math.max(0, st.getPosition()) : 0;
		me.aap.fermata.ui.fragment.YoldaLog.add("Yayın kesildi, internet bekleniyor: " + i.getName());
		eng.stop();
		eng.close();
		if (engine == eng) engine = null;
		yoldaNetItem = i;
		yoldaNetUp = 0;
		yoldaNetTold = 0;
		yoldaNetTell(i);
		setPlaybackState(new PlaybackStateCompat.Builder().setActions(SUPPORTED_ACTIONS)
				.setState(STATE_CONNECTING, 0, 1.0f).build());
		handler.removeCallbacks(yoldaNetTick);
		handler.postDelayed(yoldaNetTick, 2000);
		return true;
	}

	/** İnternetten çalan podcast bölümü: yayın değil ama tünelde o da kesilir. */
	private static boolean yoldaNetFile(@Nullable PlayableItem i) {
		return (i instanceof me.aap.fermata.media.radio.YoldaStreamItem s) && s.isFile()
				&& !me.aap.fermata.media.radio.YoldaStreamItem.isLocal(s.getStreamUrl());
	}

	@Nullable
	private MediaEngine yoldaStallEng;
	private long yoldaStallPos, yoldaStallSince;
	private boolean yoldaStallMoved, yoldaStallOffline;
	private final Runnable yoldaStallTick = this::yoldaStallCheck;

	/**
	 * Radyoyu çalan Android oynatıcısı internet kesilince hata bildirmiyor, dakikalarca sessiz kalıyordu (tünel testi).
	 * Çalma yeri ilerlemiyorsa ve bu sırada internet kesildiyse yayın kesilmiş sayılır. İnternet hiç kesilmediyse
	 * dokunulmaz: bazı canlı yayınlar yerini hiç bildirmez.
	 */
	private void yoldaStallWatch(MediaEngine eng) {
		PlayableItem i = eng.getSource();
		handler.removeCallbacks(yoldaStallTick);
		yoldaStallEng = null;
		if ((i == null) || !(i.isStream() || yoldaNetFile(i) || (i instanceof me.aap.fermata.media.yt.YtMusicItem))) return;
		yoldaStallEng = eng;
		yoldaStallPos = -1;
		yoldaStallSince = android.os.SystemClock.elapsedRealtime();
		yoldaStallMoved = yoldaStallOffline = false;
		handler.postDelayed(yoldaStallTick, 3000);
	}

	private void yoldaStallCheck() {
		MediaEngine eng = yoldaStallEng;
		if ((eng == null) || (eng != engine) || (eng.getSource() == null)) {
			yoldaStallEng = null;
			return;
		}
		handler.postDelayed(yoldaStallTick, 3000);
		eng.getPosition().main().onSuccess(pos -> {
			if ((eng != engine) || (eng != yoldaStallEng)) return;
			long now = android.os.SystemClock.elapsedRealtime();
			boolean offline = !yoldaOnline();
			if (!isPlaying() || (pos != yoldaStallPos)) {
				if (isPlaying() && (yoldaStallPos >= 0)) yoldaStallMoved = true;
				yoldaStallPos = pos;
				yoldaStallSince = now;
				yoldaStallOffline = offline;
				return;
			}
			yoldaStallOffline |= offline;
			// yeri hiç ilerlemeyen yayında arabellekteki ses hemen kesilmesin
			if (!yoldaStallOffline || (now - yoldaStallSince < (yoldaStallMoved ? 6000 : 30_000))) return;
			PlayableItem i = eng.getSource();
			yoldaStallEng = null;
			if (i != null) yoldaWaitNet(eng, i, true);
		});
	}

	private long yoldaNetTold;

	/** TV beklerken ekran simsiyah: nedeni ara ara yazılsın (radyo ve müzikte oynatıcı çubuğunda yazıyor). */
	private void yoldaNetTell(PlayableItem i) {
		long now = android.os.SystemClock.elapsedRealtime();
		if (!i.isVideo() || ((yoldaNetTold != 0) && (now - yoldaNetTold < 6000))) return;
		yoldaNetTold = now;
		me.aap.fermata.ui.view.YoldaStyle.toast(me.aap.utils.app.App.get(), i.getName() + " · İnternet bekleniyor…", 4000);
	}

	private void yoldaNetCheck() {
		PlayableItem i = yoldaNetItem;
		if (i == null) return;
		yoldaNetTell(i);
		if (android.os.SystemClock.elapsedRealtime() - yoldaNetSince > NET_WAIT_MS) {
			yoldaNetCancel();
			yoldaNetSince = 0;
			me.aap.fermata.ui.fragment.YoldaLog.add("İnternet 10 dakikada gelmedi: " + i.getName());
			setPlaybackState(new PlaybackStateCompat.Builder().setActions(SUPPORTED_ACTIONS).setState(STATE_ERROR, 0, 1.0f)
					.setErrorMessage(PlaybackStateCompat.ERROR_CODE_UNKNOWN_ERROR, i.getName() + " açılamadı").build());
			onStop();
			return;
		}
		// bağlantı oturunca dene; başarısız her denemeden sonra biraz daha bekle (2, 4, 6, 8 sn)
		yoldaNetUp = yoldaOnline() ? (yoldaNetUp + 1) : 0;
		if (yoldaNetUp <= yoldaNetTries) {
			handler.postDelayed(yoldaNetTick, 2000);
			return;
		}
		yoldaNetReplay();
	}

	private void yoldaNetReplay() {
		PlayableItem i = yoldaNetItem;
		if (i == null) return;
		yoldaNetTries++;
		me.aap.fermata.ui.fragment.YoldaLog.add("İnternet geldi, sürdürülüyor: " + i.getName());
		if (i instanceof me.aap.fermata.media.yt.YtMusicItem m) { // akış adresi yeniden alınır
			long pos = yoldaNetPos;
			java.util.List<me.aap.fermata.media.yt.YtMusic.Track> q = new java.util.ArrayList<>(m.getQueue());
			me.aap.fermata.media.yt.YtMusic.forget(m.getTrack());
			me.aap.fermata.media.yt.YtMusicItem.create(lib, q, m.getIndex()).main().onCompletion((n, err) -> {
				if (yoldaNetItem != i) return; // bu arada durduruldu
				yoldaNetCancel();
				if (n != null) yoldaNetPlay(n, pos);
				else if (!me.aap.fermata.ui.fragment.YoldaMusicPlayer.directFailed(q, m.getIndex(), "yeniden açılamadı"))
					onStop();
			});
			return;
		}
		long at = yoldaNetFile(i) ? yoldaNetPos : 0;
		yoldaNetCancel();
		yoldaNetPlay(i, at);
	}

	private void yoldaNetPlay(PlayableItem i, long pos) {
		yoldaNetReplay = true;
		try {
			playItem(i, pos);
		} finally {
			yoldaNetReplay = false;
		}
	}

	// ---- Yolda: TV kanalı yedek adresleri ----
	/** Denenen yedek adresin kanal adı ve adresi (açılırsa hatırlanır). */
	@Nullable
	private static volatile String yoldaAltName, yoldaAltUrl;

	/** Açılamayan TV kanalı için yedek adres ara; bulunursa arka planda hazırlayıp oynat. */
	private boolean yoldaTryAlt(PlayableItem i) {
		String name = (yoldaAltName != null) && (i instanceof me.aap.fermata.media.radio.YoldaStreamItem)
				? yoldaAltName : i.getName();
		String url;
		try {
			url = i.getResource().getRid().toString();
		} catch (Throwable ex) {
			return false;
		}
		android.content.Context ctx = lib.getContext();
		setPlaybackState(new PlaybackStateCompat.Builder().setActions(SUPPORTED_ACTIONS)
				.setState(STATE_CONNECTING, 0, 1.0f).build());
		me.aap.utils.function.CheckedSupplier<String, Throwable> find =
				() -> me.aap.fermata.ui.fragment.YoldaChannelAlt.next(ctx, name, url);
		me.aap.utils.app.App.get().execute(find).onCompletion((alt, err) ->
				me.aap.utils.app.App.get().getHandler().post(() -> {
					if ((alt == null) || (err != null)) {
						yoldaAltName = yoldaAltUrl = null;
						me.aap.fermata.ui.fragment.YoldaLog.add("Yedek adres yok: " + name);
						setPlaybackState(new PlaybackStateCompat.Builder().setActions(SUPPORTED_ACTIONS)
								.setState(STATE_ERROR, 0, 1.0f)
								.setErrorMessage(PlaybackStateCompat.ERROR_CODE_UNKNOWN_ERROR, name + " açılamadı").build());
						onStop();
						return;
					}
					yoldaAltName = name;
					yoldaAltUrl = alt;
					me.aap.fermata.ui.fragment.YoldaLog.add("Yedek adres deneniyor: " + name);
					tryAnotherEngine = true;
					playItem(me.aap.fermata.media.radio.YoldaStreamItem.createVideo(lib, alt, name), 0);
				}));
		return true;
	}

	/** Şu an açılmakta olan yayının başlama zamanı (elapsedRealtime), açılmıyorsa 0. */
	public static long yoldaOpeningSince() {
		return yoldaOpenStart;
	}

	@Override
	public void onSkipToPrevious() {
		yoldaSkipRequests++;
		java.util.function.IntPredicate y = yoldaSkip;
		if ((y != null) && y.test(-1)) return;
		if (yoldaIdle(-1)) return;
		playerTask.cancel();
		playerTask = skipTo(false, false);
	}

	public void onSkipToPreviousFolder() {
		playerTask.cancel();
		playerTask = skipTo(false, true);
	}

	/** Testler ve tanı için: gelen sonraki / önceki isteklerinin sayısı. */
	public static volatile int yoldaSkipRequests;

	@Override
	public void onSkipToNext() {
		yoldaSkipRequests++;
		java.util.function.IntPredicate y = yoldaSkip;
		if ((y != null) && y.test(1)) return;
		if (yoldaIdle(1)) return;
		playerTask.cancel();
		playerTask = skipTo(true, false);
	}

	public void onSkipToNextFolder() {
		playerTask.cancel();
		playerTask = skipTo(true, true);
	}

	private FutureSupplier<Void> skipTo(boolean next, boolean folder) {
		PlayableItem i;
		MediaEngine eng = getEngine();
		if ((eng == null) || ((i = eng.getSource()) == null)) {
			// Yolda: kanal henüz açılıyorken ("Bağlanıyor…") de önceki / sonraki çalışsın
			i = yoldaOpeningItem();
			if (i == null) return completedVoid();
		}
		PlayableItem cur = i;

		FutureSupplier<PlayableItem> getItem;
		if (folder) {
			var parent = i.getParent();
			getItem = parent.getPlayableChildren(false, true).main().map(children -> {
				if (children == null || children.isEmpty()) return cur;
				return next ? children.get(children.size() - 1) : children.get(0);
			});
		} else {
			getItem = completed(cur);
		}

		// Yolda: radyoda favoriler önde bütün istasyonlar (internetten bulunanlarda düğme hiçbir şey yapmıyordu); telefondaki
		// videoda galerideki komşusu
		if (!folder && me.aap.fermata.ui.fragment.YoldaStations.isRadio(cur)) {
			PlayableItem n = me.aap.fermata.ui.fragment.YoldaStations.next(lib.getContext(), lib, cur, next ? 1 : -1);
			if (n != null) return prepareItem(n).then(pi -> {
				if (pi != null) skipTo(next, pi);
				return completedVoid();
			});
		}
		if (!folder && (cur instanceof me.aap.fermata.media.radio.YoldaStreamItem s) && s.isLocalVideo()) {
			return me.aap.fermata.ui.fragment.YoldaStations.nextVideo(lib.getContext(), lib, s, next ? 1 : -1).then(this::prepareItem).then(pi -> {
				if (pi != null) skipTo(next, pi);
				return completedVoid();
			});
		}

		// Yolda: canlı kanallar (TV / radyo) kullanıcının sırasıyla geçer ve sondan başa döner
		if (!folder && cur.isStream() && !(cur instanceof me.aap.fermata.media.radio.YoldaStreamItem)
				&& (cur.getParent() != null)) {
			return cur.getParent().getPlayableChildren(false, true).main().then(children -> {
				List<PlayableItem> l = (children == null) ? new java.util.ArrayList<>() : new java.util.ArrayList<>(children);
				me.aap.fermata.ui.fragment.YoldaChannelOrder.sort(l,
						me.aap.fermata.ui.fragment.YoldaChannelOrder.order(lib.getContext()), PlayableItem::getId);
				// gizlenen kanallar atlanır (çalan kanal gizli olsa da yerini bulmak için listede kalır)
				l.removeIf(p -> !p.getId().equals(cur.getId())
						&& me.aap.fermata.ui.fragment.YoldaChannelOrder.isHidden(lib.getContext(), p.getName()));
				int idx = -1;
				for (int k = 0; k < l.size(); k++) {
					if (l.get(k).getId().equals(cur.getId())) {
						idx = k;
						break;
					}
				}
				FutureSupplier<PlayableItem> target = ((idx < 0) || (l.size() < 2))
						? (next ? getNextPlayable(cur) : getPrevPlayable(cur))
						: completed(l.get(Math.floorMod(idx + (next ? 1 : -1), l.size())));
				return target.then(this::prepareItem).then(pi -> {
					if (pi != null) skipTo(next, pi);
					return completedVoid();
				});
			});
		}

		return getItem.then(
				item -> (next ? getNextPlayable(item) : getPrevPlayable(item)).then(this::prepareItem)
						.then(pi -> {
							if (pi != null) skipTo(next, pi);
							return completedVoid();
						}));
	}

	private void skipTo(boolean next, PlayableItem i) {
		PlaybackStateCompat state = getPlaybackState();
		long pos = i.getPrefs().getPositionPref();
		PlaybackStateCompat.Builder b = new PlaybackStateCompat.Builder(state);
		b.setState(next ? STATE_SKIPPING_TO_NEXT : STATE_SKIPPING_TO_PREVIOUS, pos,
				state.getPlaybackSpeed());
		setPlaybackState(b.build());
		playPreparedItem(i, pos);
	}

	@Override
	public void onRewind() {
		rewindFastForward(false, 1);
	}

	@Override
	public void onFastForward() {
		rewindFastForward(true, 1);
	}

	public void rewindFastForward(boolean ff, int multiply) {
		PlaybackControlPrefs pp = getPlaybackControlPrefs();
		rewindFastForward(ff, pp.getRwFfTimePref(), pp.getRwFfTimeUnitPref(), multiply);
	}

	public boolean rewindFastForward(boolean ff, int time, int timeUnit, int multiply) {
		playerTask.cancel();
		PlayableItem i;
		MediaEngine eng = getEngine();
		if ((eng == null) || ((i = eng.getSource()) == null)) return false;

		playerTask = eng.getDuration().and(eng.getPosition()).main().onSuccess(
				h -> rewindFastForward(eng, i, h.value2, h.value1, ff, time, timeUnit, multiply));
		return true;
	}

	private void rewindFastForward(MediaEngine eng, PlayableItem i, long pos, long dur, boolean ff,
																 int time, int timeUnit, int multiply) {
		if (getCurrentItem() != i) return;

		PlaybackStateCompat state = getPlaybackState();
		PlaybackStateCompat.Builder b = new PlaybackStateCompat.Builder(state);
		b.setState(ff ? STATE_FAST_FORWARDING : STATE_REWINDING, state.getPosition(),
				state.getPlaybackSpeed());
		setPlaybackState(b.build());
		long timeShift = getTimeMillis(dur, time, timeUnit) * Math.max(1, multiply);

		if (ff) {
			dur -= 1000;
			if (dur <= 0) return;
			pos = Math.min(pos + timeShift, dur);
		} else {
			pos -= timeShift;
			if (pos < 0) pos = 0;
		}

		eng.setPosition(pos);
		setPlaybackState(b.setState(state.getState(), pos, state.getPlaybackSpeed()).build());
	}

	@Override
	public void onCustomAction(String action, Bundle extras) {
		switch (action) {
			case CUSTOM_ACTION_RW -> onRewind();
			case CUSTOM_ACTION_FF -> onFastForward();
			case CUSTOM_ACTION_REPEAT_ENABLE -> repeatEnableDisable(true);
			case CUSTOM_ACTION_REPEAT_DISABLE -> repeatEnableDisable(false);
			case CUSTOM_ACTION_SHUFFLE_ENABLE -> shuffleEnableDisable(true);
			case CUSTOM_ACTION_SHUFFLE_DISABLE -> shuffleEnableDisable(false);
			case CUSTOM_ACTION_FAVORITES_ADD -> favoriteAddRemove(true);
			case CUSTOM_ACTION_FAVORITES_REMOVE -> favoriteAddRemove(false);
		}
	}

	private void repeatEnableDisable(boolean enable) {
		PlayableItem i = getCurrentItem();
		if (i == null) return;

		// Yolda Müzik'te liste oynatıcının klasörü değil: araç ekranındaki tekrar düğmesi hiçbir şey yapmıyordu
		if (!YoldaLoop.set(i, enable ? YoldaLoop.Mode.ALL : YoldaLoop.Mode.OFF)) i.getParent().getPrefs().setRepeatPref(enable);
		publishRepeat(enable);
	}

	/** Döngü Yolda ekranından / kumandadan / sesle değişti: araç ekranındaki tekrar düğmesi de uysun. */
	public void yoldaLoopChanged() {
		PlayableItem i = getCurrentItem();
		if (i != null) publishRepeat(YoldaLoop.mode(i) != YoldaLoop.Mode.OFF);
	}

	private void publishRepeat(boolean enable) {
		PlaybackStateCompat state = getPlaybackState();
		if (state == null) return;
		List<PlaybackStateCompat.CustomAction> actions = state.getCustomActions();
		if (actions == null) return;

		if (enable) {
			CollectionUtils.replace(actions, customRepeatEnable, customRepeatDisable);
		} else {
			CollectionUtils.replace(actions, customRepeatDisable, customRepeatEnable);
		}

		setPlaybackState(new PlaybackStateCompat.Builder(state).build());
	}

	private void shuffleEnableDisable(boolean enable) {
		PlayableItem i = getCurrentItem();
		if (i == null) return;
		if ((i instanceof me.aap.fermata.media.yt.YtMusicItem) || me.aap.fermata.ui.fragment.YoldaMusicPlayer.playingViaYoutube()) {
			me.aap.fermata.ui.fragment.YoldaMusicPlayer.shuffleNext(); // Yolda Müzik: sıradakiler bir kez karışır
			return;
		}

		PlaybackStateCompat state = getPlaybackState();
		List<PlaybackStateCompat.CustomAction> actions = state.getCustomActions();
		i.getParent().getPrefs().setShufflePref(enable);

		if (enable) {
			CollectionUtils.replace(actions, customShuffleEnable, customShuffleDisable);
		} else {
			CollectionUtils.replace(actions, customShuffleDisable, customShuffleEnable);
		}

		setPlaybackState(new PlaybackStateCompat.Builder(state).build());
	}

	void favoriteAddRemove(boolean add) {
		PlayableItem i = getCurrentItem();
		if (i == null) return;

		Favorites favorites = lib.getFavorites();
		PlaybackStateCompat state = getPlaybackState();
		List<PlaybackStateCompat.CustomAction> actions = state.getCustomActions();

		if (add) CollectionUtils.replace(actions, customFavoritesAdd, customFavoritesRemove);
		else CollectionUtils.replace(actions, customFavoritesRemove, customFavoritesAdd);

		if (add) favorites.addItem(i);
		else favorites.removeItem(i);

		if (i.getParent() == favorites) {
			favorites.getQueue().main().onSuccess(q -> {
				if (i != getCurrentItem()) return;
				session.setQueue(q);
				String id = i.getId();

				for (QueueItem qi : q) {
					if (id.equals(qi.getDescription().getMediaId())) {
						PlaybackStateCompat.Builder b = new PlaybackStateCompat.Builder(state);
						b.setActiveQueueItemId(qi.getQueueId()).build();
						setPlaybackState(b.build());
					}
				}
			});
		} else {
			setPlaybackState(new PlaybackStateCompat.Builder(state).build());
		}
	}

	@Override
	public void onSkipToQueueItem(long queueId) {
		PlayableItem pi = getCurrentItem();
		if (pi == null) return;

		playerTask.cancel();
		playerTask = skipToQueueItem(pi, queueId);
	}

	private FutureSupplier<Void> skipToQueueItem(PlayableItem pi, long queueId) {
		return pi.getParent().getChildren().then(children -> {
			if ((queueId < 0) || (queueId >= children.size())) return completedNull();

			Item i = children.get((int) queueId);
			if (i instanceof PlayableItem) return completed((PlayableItem) i);
			else if (i instanceof BrowsableItem) return ((BrowsableItem) i).getFirstPlayable();
			else return completedNull();
		}).then(this::prepareItem).then(i -> {
			if (i == null) return completedVoid();

			PlaybackStateCompat state = getPlaybackState();
			PlaybackStateCompat.Builder b = new PlaybackStateCompat.Builder(state);
			b.setState(PlaybackStateCompat.STATE_SKIPPING_TO_QUEUE_ITEM, state.getPosition(),
					state.getPlaybackSpeed());
			setPlaybackState(b.build());
			playPreparedItem(i, 0);
			return completedVoid();
		});
	}

	@Override
	public void onSetShuffleMode(int shuffleMode) {
		shuffleEnableDisable(shuffleMode != SHUFFLE_MODE_NONE);
	}

	@Override
	public void onSetRepeatMode(int repeatMode) {
		PlayableItem i = getCurrentItem();
		if (i == null) return;

		if (YoldaLoop.set(i, switch (repeatMode) {
			case REPEAT_MODE_ONE -> YoldaLoop.Mode.ONE;
			case REPEAT_MODE_ALL, REPEAT_MODE_GROUP -> YoldaLoop.Mode.ALL;
			default -> YoldaLoop.Mode.OFF;
		})) {
			yoldaLoopChanged();
			return;
		}

		BrowsableItemPrefs p = i.getParent().getPrefs();

		switch (repeatMode) {
			case PlaybackStateCompat.REPEAT_MODE_INVALID, REPEAT_MODE_NONE -> {
				p.setRepeatItemPref(null);
				p.setRepeatPref(false);
			}
			case REPEAT_MODE_ONE -> {
				p.setRepeatItemPref(i.getId());
				p.setRepeatPref(false);
			}
			case REPEAT_MODE_ALL, REPEAT_MODE_GROUP -> {
				p.setRepeatItemPref(null);
				p.setRepeatPref(true);
			}
		}
	}

	@Override
	public void onSetPlaybackSpeed(float speed) {
		MediaEngine eng = getEngine();
		if (eng != null) eng.setSpeed(speed);
	}

	@Override
	public void onEngineBuffering(MediaEngine engine, int percent) {
		if (isPlaying() || yoldaHolding()) return;
		PlaybackStateCompat state = new PlaybackStateCompat.Builder().setActions(SUPPORTED_ACTIONS)
				.setState(STATE_BUFFERING, 0, 1.0f).build();
		setPlaybackState(state);
	}

	@Override
	public void onEnginePrepared(MediaEngine engine) {
		playerTask.cancel();
		PlayableItem i = engine.getSource();
		if (i != null) onEnginePrepared(engine, i);
	}

	private void onEnginePrepared(MediaEngine engine, PlayableItem i) {
		long pos = lib.getLastPlayedPosition(i);

		if (pos > 0) {
			FutureSupplier<Long> dur = i.getDuration();

			if (dur.isDone()) {
				if (pos <= dur.get(() -> 0L)) engine.setPosition(pos);
			} else {
				dur.main().onSuccess(d -> {
					if ((this.engine != engine) || (engine.getSource() != i)) return;
					engine.setPosition((pos > d) ? 0 : pos);
				});
			}
		}

		float speed = getSpeed(i);
		PlayableItemPrefs prefs = i.getPrefs();
		BrowsableItemPrefs parentPrefs = i.getParent().getPrefs();
		PlaybackControlPrefs playbackPrefs = getPlaybackControlPrefs();
		runWithRetry(() -> setAudiEffects(engine, prefs, parentPrefs, playbackPrefs));

		if (playOnPrepared) {
			setLastPlayed(i, pos);
			start(engine, speed);
		} else {
			setPlayingState(engine, false, pos, speed);
		}
	}

	@Override
	public void onEngineStarted(MediaEngine engine) {
		PlayableItem started = engine.getSource();
		if ((started != null) && !started.getId().equals(yoldaStartedId)) {
			yoldaStartedId = started.getId();
			yoldaStartedAt = android.os.SystemClock.elapsedRealtime();
			if ((started instanceof me.aap.fermata.media.radio.YoldaStreamItem s) && s.isFile()) s.getDuration().main().onSuccess(d -> {
				if ((d == null) || (d <= 0)) engine.getDuration().main().onSuccess(n -> { // süresi yazmayan bölüm: oynatıcının bildirdiği
					if ((n != null) && (n > 0)) s.setDuration(n);
				});
			});
		}
		yoldaStallWatch(engine);
		long t0 = yoldaOpenStart;
		yoldaOpenItem = null;
		String altUrl = yoldaAltUrl, altName = yoldaAltName;
		if ((altUrl != null) && (altName != null)) {
			PlayableItem src = engine.getSource();
			if ((src != null) && altUrl.equals(src.getResource().getRid().toString())) {
				me.aap.fermata.ui.fragment.YoldaChannelAlt.worked(lib.getContext(), altName, altUrl);
				me.aap.fermata.ui.fragment.YoldaLog.add("Yedek adres çalıştı, hatırlandı: " + altName);
			}
			yoldaAltName = yoldaAltUrl = null;
		}
		if (t0 > 0) {
			yoldaOpenStart = 0;
			long ms = android.os.SystemClock.elapsedRealtime() - t0;
			me.aap.fermata.ui.fragment.YoldaLog.add("Açıldı: " + yoldaOpenName + " · " + (ms / 100) / 10f + " sn · "
					+ engine.getClass().getSimpleName());
		}
		engine.getPosition().and(engine.getSpeed()).main()
				.onSuccess(h -> setPlayingState(engine, true, h.value1, h.value2));
		yoldaVideoWatchdog(engine);
	}

	/** Art arda görüntü yeniden bağlama sayısı (aynı yayında sonsuz denemesin). */
	private int yoldaReattach;

	/**
	 * Yolda (madde 10): çok kanal değiştirince ses gelip görüntü gelmiyordu (video yüzeyi yeni motora / yayına
	 * bağlanmadan kalıyordu). Açıldıktan 3,5 sn sonra video hâlâ boyutsuzsa (görüntü yok) yüzey yeniden bağlanır;
	 * aynı yayında en çok iki kez. Tanı günlüğüne yazılır.
	 */
	private void yoldaVideoWatchdog(MediaEngine eng) {
		PlayableItem i = eng.getSource();
		if ((i == null) || !i.isVideo()) return;
		String id = i.getId();
		if (!id.equals(yoldaReattachId)) { // yeni yayın: sayaç sıfırdan (önceki kanalın denemeleri taşınmasın)
			yoldaReattachId = id;
			yoldaReattach = 0;
			yoldaRestarted = false;
		}
		yoldaVideoCheck(eng, id, 3500);
	}

	private String yoldaReattachId;
	private boolean yoldaRestarted;

	private void yoldaVideoCheck(MediaEngine eng, String id, long delay) {
		me.aap.utils.app.App.get().getHandler().postDelayed(() -> {
			if ((engine != eng) || (eng.getSource() == null) || !id.equals(eng.getSource().getId()) || !isPlaying()) return;
			if (eng.isVideoRendering()) { // boyut değil, çizilen kare: ExoPlayer boyutu görüntüsüz de bildirir
				yoldaReattach = 0;
				return;
			}
			VideoView v = getVideoView();
			PlayableItem i = eng.getSource();
			if (v == null) { // görüntü yüzeyi yok: ekran video göstermiyorsa (bilerek yalnız ses) dokunma
				// YouTube Music şarkısı zaten görüntüsüz: her şarkıda günlüğe yazılmasın
				if (!String.valueOf(i.getName()).contains("music.youtube.com"))
					me.aap.fermata.ui.fragment.YoldaLog.add("Görüntü yüzeyi yok (" + i.getName() + "): ekran videoyu göstermiyor");
				return;
			}
			if (yoldaReattach == 0) {
				yoldaReattach++;
				me.aap.fermata.ui.fragment.YoldaLog.add("Görüntü yok (" + i.getName() + "), video yüzeyi yeniden bağlanıyor · "
						+ eng.getClass().getSimpleName());
				eng.setVideoView(null);
				eng.setVideoView(v);
				eng.setVideoHidden(false);
				yoldaVideoCheck(eng, id, 3000);
			} else if (yoldaReattach == 1) {
				// aynı yüzeye yeniden bağlamak yetmedi: yüzeyi baştan kur (kapatıp açınca görüntü geliyordu)
				yoldaReattach++;
				me.aap.fermata.ui.fragment.YoldaLog.add("Görüntü yok (" + i.getName() + "), video yüzeyi yeniden kuruluyor");
				v.recreateVideoSurface();
				yoldaVideoCheck(eng, id, 3000);
			} else if (!yoldaRestarted && i.isStream()) {
				// yüzey bağlı ama görüntü hâlâ yok (kod çözücü takıldı): yayını bir kez baştan aç
				yoldaRestarted = true;
				me.aap.fermata.ui.fragment.YoldaLog.add("Görüntü gelmedi (" + i.getName() + "), yayın yeniden açılıyor");
				playPreparedItem(i, -1);
			}
		}, delay);
	}

	private void setPlayingState(MediaEngine engine, boolean playing, long pos, float speed) {
		PlayableItem i = engine.getSource();
		BrowsableItemPrefs prefs = i.getParent().getPrefs();
		int shuffle = prefs.getShufflePref() ? SHUFFLE_MODE_ALL : SHUFFLE_MODE_NONE;
		int repeat;

		if (prefs.getRepeatPref()) {
			repeat = REPEAT_MODE_ALL;
		} else if (i.getId().equals(prefs.getRepeatItemPref())) {
			repeat = REPEAT_MODE_ONE;
		} else {
			repeat = REPEAT_MODE_NONE;
		}

		session.setRepeatMode(repeat);
		session.setShuffleMode(shuffle);

		FutureSupplier<Long> getQid = i.getQueueId();
		Holder<MediaMetadataCompat> mdHolder = new Holder<>();
		Holder<Consumer<MediaMetadataCompat>> update = new Holder<>(mdHolder::set);

		FutureSupplier<Void> load = i.getMediaData().main().then(md1 -> {
			update.get().accept(md1);

			return getQid.then(qid -> i.getMediaDescription().main().then(dsc -> {
				if (getCurrentItem() != i) return completedVoid();
				MediaMetadataCompat.Builder b = new MediaMetadataCompat.Builder(md1);
				FutureSupplier<MediaMetadataCompat> md2 = buildMetadata(b, md1, dsc);

				if (md2.isDone()) {
					update.get().accept(md2.get(b::build));
					return completedVoid();
				} else {
					update.get().accept(b.build());
					return md2.main().then(md3 -> {
						update.get().accept(md3);
						return completedVoid();
					});
				}
			}));
		});

		MediaMetadataCompat md;

		if (load.isDone() && !load.isFailed()) {
			md = mdHolder.get();
			assertNotNull(md);
		} else {
			MediaMetadataCompat.Builder b = new MediaMetadataCompat.Builder();
			b.putString(METADATA_KEY_DISPLAY_TITLE, i.getResource().getName());
			md = b.build();
			update.set(m -> engine.getPosition().main().onSuccess(position -> {
				if (getCurrentItem() != i) return;
				PlaybackStateCompat s =
						createPlayingState(i, !isPlaying(), getQid.peek(0L), position, speed);
				publish(m);
				setPlaybackState(s);
			}));
		}

		PlaybackStateCompat s = createPlayingState(i, !playing, getQid.peek(0L), pos, speed);
		publish(md);
		setPlaybackState(s);
	}

	private FutureSupplier<MediaMetadataCompat> buildMetadata(MediaMetadataCompat.Builder b,
																														MediaMetadataCompat meta,
																														MediaDescriptionCompat dsc) {
		ifNotNull(dsc.getTitle(), t -> b.putString(METADATA_KEY_DISPLAY_TITLE, t.toString()));
		ifNotNull(dsc.getSubtitle(), t -> b.putString(METADATA_KEY_DISPLAY_SUBTITLE, t.toString()));
		if (meta.getBitmap(METADATA_KEY_ALBUM_ART) != null) return completed(b.build());

		String art = meta.getString(METADATA_KEY_ALBUM_ART_URI);

		if (art != null) {
			b.putString(METADATA_KEY_ALBUM_ART_URI, null);
			return lib.getBitmap(art).then(bm -> {
				b.putBitmap(METADATA_KEY_ALBUM_ART, (bm != null) ? bm : getDefaultImage());
				return completed(b.build());
			});
		}

		Uri uri = dsc.getIconUri();

		if (uri != null) {
			return lib.getBitmap(uri.toString()).then(bm -> {
				b.putBitmap(METADATA_KEY_ALBUM_ART, (bm != null) ? bm : getDefaultImage());
				return completed(b.build());
			});
		}

		b.putBitmap(METADATA_KEY_ALBUM_ART, getDefaultImage());
		return completed(b.build());
	}

	@Override
	public void onEngineEnded(MediaEngine engine) {
		playerTask.cancel();
		playerTask = engineEnded(engine);
	}

	private FutureSupplier<?> engineEnded(MediaEngine engine) {
		PlayableItem i = engine.getSource();

		if (i != null) {
			if (i instanceof StreamItem) {
				Log.w("Failed to play stream? Retrying ", i);
				playItem(i, 0);
				return playerTask;
			}

			if (i.isVideo()) i.getPrefs().setWatchedPref(true);

			if (YoldaLoop.again(i)) { // "bu şarkı" döngüsü: baştan (kayıtlı konumdan değil)
				FutureSupplier<PlayableItem> f = (i instanceof me.aap.fermata.media.yt.YtMusicItem m)
						? me.aap.fermata.media.yt.YtMusicItem.create(lib, m.getQueue(), m.getIndex()).main().ifFail(err -> null) // akış adresi eskimiş olabilir
						: completed(i);
				ytRetryId = null;
				return f.then(n -> prepareItem((n != null) ? n : i)).onSuccess(n -> playPreparedItem(getEngine(), n, 0, null, -1));
			}

			if (!i.getParent().getPrefs().getPlayNextPref()) {
				onStop(true);
				return completedVoid();
			}

			if (i instanceof me.aap.fermata.media.yt.YtMusicItem m) {
				// Yolda Müzik: sıradaki açılamadıysa müzik susmasın, YouTube Music sitesinde sürsün
				java.util.List<me.aap.fermata.media.yt.YtMusic.Track> q = new java.util.ArrayList<>(m.getQueue());
				int ni = YoldaLoop.nextIndex(q, m.getIndex());
				return getNextPlayable(i).then(this::prepareItem).onCompletion((next, err) -> {
					if (next != null) skipTo(true, next);
					else if ((ni >= q.size()) || !me.aap.fermata.ui.fragment.YoldaMusicPlayer.directFailed(q, ni,
							"sıradaki şarkı açılamadı")) {
						onStop(false);
						setLastPlayed(i, 0);
					}
				});
			}

			return getNextPlayable(i).then(this::prepareItem).then(next -> {
				if (next != null) {
					skipTo(true, next);
				} else {
					onStop(false);
					setLastPlayed(i, 0);
				}

				return completedVoid();
			});
		} else {
			onStop(false);
			return completedVoid();
		}
	}

	@Override
	public void onVideoSizeChanged(MediaEngine engine, int width, int height) {
		VideoView v = getVideoView();
		if (v != null) v.setSurfaceSize(engine);
	}

	@Override
	public void onSubtitleStreamChanged(MediaEngine engine, @Nullable SubtitleStreamInfo info) {
		fireBroadcastEvent(l -> l.onSubtitleStreamChanged(this, info));
	}

	private String ytRetryId;
	private int ytRetries;

	/**
	 * Doğrudan çalan şarkı hata verdi: akış adresini unutup en çok 2 kez kaldığı yerden yeniden açar; yine olmazsa
	 * şarkıyı YouTube Music sitesinde sürdürür. Önceden ilk hatada müzik tamamen duruyordu.
	 */
	private boolean yoldaMusicRetry(me.aap.fermata.media.yt.YtMusicItem m) {
		me.aap.fermata.media.yt.YtMusic.Track t = m.getTrack();
		if (!t.id().equals(ytRetryId)) {
			ytRetryId = t.id();
			ytRetries = 0;
		}
		me.aap.fermata.media.yt.YtMusic.forget(t);
		PlaybackStateCompat st = getPlaybackState();
		long pos = (st != null) ? Math.max(0, st.getPosition()) : 0;
		java.util.List<me.aap.fermata.media.yt.YtMusic.Track> q = new java.util.ArrayList<>(m.getQueue());
		if (ytRetries++ < 2) {
			me.aap.fermata.ui.fragment.YoldaLog.add("Müzik: akış koptu, " + ytRetries + ". kez yeniden açılıyor ("
					+ (pos / 1000) + ". sn)");
			me.aap.fermata.media.yt.YtMusicItem.create(lib, q, m.getIndex()).main().onCompletion((n, err) -> {
				if (n != null) playItem(n, pos);
				else if (!me.aap.fermata.ui.fragment.YoldaMusicPlayer.directFailed(q, m.getIndex(), "yeniden açılamadı"))
					onStop();
			});
			return true;
		}
		return me.aap.fermata.ui.fragment.YoldaMusicPlayer.directFailed(q, m.getIndex(), "akış 3 kez koptu");
	}

	/**
	 * Açılamayan yayının adresi kısaca yoklanır, sonucu günlüğe yazılır: VLC hatanın nedenini vermiyor ("Kanal D ·
	 * VlcEngine · MediaEngineException: " — araç günlüğü 18 Ara). İnternet yok / engel (403) / adres değişmiş (404)
	 * ayırt edilsin. Adresin tamamı yazılmaz (anahtar içerebilir), yalnız sunucu adı.
	 */
	private static void probeStream(@Nullable PlayableItem i) {
		try {
			if (i == null) return;
			android.net.Uri u = i.getLocation();
			String sch = (u != null) ? u.getScheme() : null;
			if ((sch == null) || !sch.startsWith("http")) return;
			String url = u.toString(), host = u.getHost(), name = i.getName();
			me.aap.utils.app.App.get().getExecutor().submit(() -> {
				String r;
				java.net.HttpURLConnection c = null;
				try {
					c = (java.net.HttpURLConnection) new java.net.URL(url).openConnection();
					c.setConnectTimeout(5000);
					c.setReadTimeout(5000);
					c.setInstanceFollowRedirects(true);
					c.setRequestProperty("Range", "bytes=0-0");
					r = "HTTP " + c.getResponseCode();
				} catch (java.net.UnknownHostException ex) {
					r = "sunucu adı çözülemedi (internet yok ya da adres kapandı)";
				} catch (java.net.SocketTimeoutException ex) {
					r = "zaman aşımı (5 sn)";
				} catch (Throwable ex) {
					r = ex.getClass().getSimpleName();
				} finally {
					if (c != null) c.disconnect();
				}
				me.aap.fermata.ui.fragment.YoldaLog.add("Yayın denetimi: " + name + " · " + host + " → " + r);
			});
		} catch (Throwable ignore) {
		}
	}

	@Override
	public void onEngineError(MediaEngine engine, Throwable ex) {
		String msg;
		PlayableItem i = engine.getSource();
		yoldaOpenStart = 0;
		yoldaOpenItem = null;
		me.aap.fermata.ui.fragment.YoldaLog.add("Oynatma hatası: " + ((i != null) ? i.getName() : "?") + " · "
				+ engine.getClass().getSimpleName() + " · " + ex);
		if (yoldaWaitNet(engine, i, false)) return;
		probeStream(i);

		if (TextUtils.isEmpty(ex.getLocalizedMessage())) {
			msg = lib.getContext().getResources().getString(R.string.err_failed_to_play, i);
		} else {
			msg = lib.getContext().getResources()
					.getString(R.string.err_failed_to_play_cause, i, ex.getLocalizedMessage());
		}

		Log.w(ex, msg);

		if (tryAnotherEngine && (engine.getSource() != null)) {
			this.engine = getEngineManager().createAnotherEngine(engine, this);

			if (this.engine != null) {
				Log.i("Trying another engine: ", this.engine);
				tryAnotherEngine = false;
				if (i.isVideo() && (videoView != null)) this.engine.setVideoView(getVideoView());
				this.engine.prepare(i);
				return;
			}
		}

		// Yolda: TV kanalı açılmadıysa aynı kanalın yedek yayın adresini dene (iptv-org listesi, telefonda)
		if ((i != null) && i.isStream() && i.isVideo() && yoldaTryAlt(i)) return;
		// Yolda Müzik: akış koptu (adres süresi doldu, ağ değişti): aynı şarkıyı kaldığı yerden yeniden aç
		if ((i instanceof me.aap.fermata.media.yt.YtMusicItem m) && yoldaMusicRetry(m)) return;

		PlaybackStateCompat state = new PlaybackStateCompat.Builder().setActions(SUPPORTED_ACTIONS)
				.setState(STATE_ERROR, 0, 1.0f)
				.setErrorMessage(PlaybackStateCompat.ERROR_CODE_UNKNOWN_ERROR, msg).build();
		setPlaybackState(state);
		onStop();
	}

	@Override
	public void accept(SubGrid.Position position, Subtitles.Text text) {
		if (metadata == null ||
				(position != SubGrid.Position.BOTTOM_CENTER && position != SubGrid.Position.BOTTOM_LEFT))
			return;

		if (text == null) {
			publish(metadata);
			return;
		}

		String t1;
		String t2;
		if (text.getTranslation() != null) {
			t1 = text.getText();
			t2 = text.getTranslation();
		} else {
			var txt = text.getText().trim();
			int idx = txt.lastIndexOf(' ', txt.length() / 2);
			if (idx == -1) {
				t1 = txt;
				t2 = "";
			} else {
				t1 = txt.substring(0, idx);
				t2 = txt.substring(idx + 1);
			}
		}

		var t = metadata.getText(METADATA_KEY_DISPLAY_TITLE);
		var s = metadata.getText(METADATA_KEY_DISPLAY_SUBTITLE);
		if (t1.equals(t == null ? "" : t.toString()) && t2.equals(s == null ? "" : s.toString()))
			return;
		var b = new MediaMetadataCompat.Builder(metadata);
		b.putString(MediaMetadataCompat.METADATA_KEY_DISPLAY_TITLE, t1);
		b.putString(MediaMetadataCompat.METADATA_KEY_DISPLAY_SUBTITLE, t2);
		setMetadata(b.build());
	}

	private void setMetadata(MediaMetadataCompat metadata) {
		this.metadata = metadata;
		publish(metadata);
	}

	/** Duraklatmayı çağıran ilk iki yer (bu sınıf ve Android çerçevesi dışında), kısa adla. */
	private static String pauseCaller() {
		StringBuilder b = new StringBuilder();
		for (StackTraceElement e : new Throwable().getStackTrace()) {
			String c = e.getClassName();
			if (c.startsWith("android.") || c.startsWith("java.") || c.startsWith("com.android.")
					|| c.equals(MediaSessionCallback.class.getName()) || c.startsWith("me.aap.utils.async")) continue;
			if (b.length() > 0) b.append(" ← ");
			String n = c.substring(c.lastIndexOf('.') + 1);
			int d = n.indexOf('$');
			b.append((d > 0) ? n.substring(0, d) : n).append('.').append(e.getMethodName()).append(':').append(e.getLineNumber());
			if (b.length() > 160 || b.toString().split(" ← ").length >= 3) break;
		}
		return (b.length() == 0) ? "sistem (medya düğmesi / araç)" : b.toString();
	}

	@Override
	public void onAudioFocusChange(int focusChange) {
		Log.i("Audio focus event received: ", focusChange);
		me.aap.fermata.ui.fragment.YoldaLog.add("Ses odağı: " + switch (focusChange) {
			case AUDIOFOCUS_GAIN -> "geri geldi";
			case AUDIOFOCUS_LOSS_TRANSIENT -> "kısa süre başkasında";
			case AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> "kısık";
			default -> "kaybedildi (" + focusChange + ")";
		});

		if ((focusChange == AudioManager.AUDIOFOCUS_LOSS) && (yoldaNetItem != null)) {
			onStop(); // beklerken başka uygulama çalmaya başladı: bağlantı gelince onu kesme
			return;
		}

		switch (focusChange) {
			case AUDIOFOCUS_GAIN:
				if (playOnAudioFocus) {
					playOnAudioFocus = false;
					onPlay();
				} else if (isMuted) {
					isMuted = false;
					var eng = getEngine();
					if (eng != null) eng.unmute(getContext());
				}
				break;
			case AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK:
				break;
			case AUDIOFOCUS_LOSS_TRANSIENT:
				if (!isPlaying()) return;
				var eng = getEngine();
				if ((eng != null) && eng.muteOnTransientFocusLoss()) {
					isMuted = true;
					eng.mute(getContext());
					// Yolda: odak geri gelmezse ses sonsuza dek kapalı kalıyordu; 8 sn sonra kendiliğinden aç
					handler.postDelayed(() -> {
						if (isMuted && isPlaying()) yoldaUnmute("odak 8 sn içinde geri gelmedi");
					}, 8000);
					return;
				}
			default:
				if (isPlaying()) {
					playOnAudioFocus = true;
					onPause();
				}

				break;
		}
	}

	public void playItem(PlayableItem i, long pos) {
		playerTask.cancel();
		yoldaNetCancel();
		if (!yoldaNetReplay) yoldaNetSince = 0;
		if (!(i instanceof me.aap.fermata.media.radio.YoldaStreamItem) || (yoldaAltUrl == null)
				|| !yoldaAltUrl.equals(((me.aap.fermata.media.radio.YoldaStreamItem) i).getStreamUrl()))
			yoldaAltName = yoldaAltUrl = null; // başka bir şey açıldı: yedek deneme zinciri biter
		// TV / radyo / dosya: sitedeki şarkı dursun. Yalnız internet radyosunda yapılıyordu; TV kanalı açıkken aracın
		// önceki / sonraki tuşları kanal yerine arkadaki şarkıyı değiştiriyordu (araç, 27 Ara)
		if (!(i instanceof me.aap.fermata.media.yt.YtMusicItem) && !(i instanceof me.aap.fermata.media.lib.ExtPlayable)) {
			try {
				me.aap.fermata.ui.fragment.YoldaMusicPlayer.stopForOther("yayın");
			} catch (Throwable ignore) {
			}
		}
		yoldaOpenItem = i; // oynatıcı çubuğu yeni kanalın adını hemen göstersin (çalmaya başlamayı beklemeden)
		me.aap.fermata.ui.view.YoldaNowPlaying.clearExpected(); // başka bir şeye dokunulduysa eski bekleyen ad gitsin
		yoldaOpenStart = android.os.SystemClock.elapsedRealtime();
		setLastPlayed(i, pos);
		PlaybackStateCompat state = new PlaybackStateCompat.Builder().setActions(SUPPORTED_ACTIONS)
				.setState(STATE_CONNECTING, 0, 1.0f).build();
		setPlaybackState(state);
		playerTask = prepareItem(i).onSuccess(pi -> playPreparedItem(i, pos));
	}

	private void playPreparedItem(PlayableItem i, long pos) {
		MediaEngine eng = getEngine();

		if (eng != null) {
			PlayableItem current = eng.getSource();

			if ((current != null) && !current.isExternal()) {
				if (current instanceof StreamItem) {
					playPreparedItem(eng, i, pos, current, 0);
				} else {
					eng.getPosition().main()
							.onSuccess(currentPos -> playPreparedItem(eng, i, pos, current, currentPos));
				}
				return;
			}
		}

		playPreparedItem(eng, i, pos, null, -1);
	}

	private void playPreparedItem(MediaEngine eng, PlayableItem i, long pos, PlayableItem current,
																long currentPos) {
		yoldaNetCancel();
		YoldaLoop.starting(i);
		yoldaStartedId = null;
		engine = eng = getEngineManager().createEngine(eng, i, this);
		yoldaOpenStart = android.os.SystemClock.elapsedRealtime();
		yoldaOpenName = i.getName();
		if (yoldaOpenItem != null) yoldaOpenItem = i; // kanal açılırken tuşla geçildi: yayın geç gelirse ekranda eski kanalın adı kalıyordu

		if (eng == null) {
			yoldaOpenStart = 0;
			yoldaOpenItem = null;
			if (current != null) setLastPlayed(current, currentPos);
			String msg =
					lib.getContext().getResources().getString(R.string.err_unsupported_source_type, i);
			PlaybackStateCompat state = new PlaybackStateCompat.Builder().setActions(SUPPORTED_ACTIONS)
					.setState(STATE_ERROR, 0, 1.0f)
					.setErrorMessage(PlaybackStateCompat.ERROR_CODE_UNKNOWN_ERROR, msg).build();
			setPlaybackState(state);
			return;
		}

		BrowsableItem p = i.getParent();
		boolean updateQueue = false;

		if (current != null) {
			setLastPlayed(current, currentPos);
			if (current.equals(i)) {
				if (pos != -1) eng.setPosition(pos);
			} else {
				setLastPlayed(i, pos);
				if (!p.equals(current.getParent())) updateQueue = true;
			}
		} else {
			updateQueue = true;
			setLastPlayed(i, pos);
		}

		if (i.isVideo() && (videoView != null)) engine.setVideoView(getVideoView());

		playOnPrepared = true;
		tryAnotherEngine = true;

		if (!eng.requestAudioFocus(audioManager, audioFocusReq)) {
			Log.i("Audio focus request failed");
			return;
		}

		eng.prepare(i);

		if (updateQueue) {
			p.getQueue().main().onSuccess(q -> {
				if ((engine != null) && (engine.getSource() == i)) session.setQueue(q);
			});
		}
	}

	private PlaybackStateCompat createPlayingState(PlayableItem i, boolean pause, long qid,
																								 long position, float speed) {
		return createPlayingState(i, pause ? STATE_PAUSED : PlaybackStateCompat.STATE_PLAYING, qid,
				position, speed);
	}

	private PlaybackStateCompat createPlayingState(PlayableItem i, int state, long qid,
																								 long position, float speed) {
		BrowsableItemPrefs p = i.getParent().getPrefs();
		boolean repeat = (YoldaLoop.key(i) != null) ? (YoldaLoop.mode(i) != YoldaLoop.Mode.OFF) : p.getRepeatPref();
		boolean shuffle = p.getShufflePref();
		return new PlaybackStateCompat.Builder().setActions(SUPPORTED_ACTIONS)
				.setState(state, position, speed).setActiveQueueItemId(qid).addCustomAction(customRewind)
				.addCustomAction(customFastForward)
				.addCustomAction(repeat ? customRepeatDisable : customRepeatEnable)
				.addCustomAction(shuffle ? customShuffleDisable : customShuffleEnable)
				.addCustomAction(i.isFavoriteItem() ? customFavoritesRemove : customFavoritesAdd).build();
	}

	private void setPlaybackState(PlaybackStateCompat state) {
		currentState = state;
		// A stop or engine switch deactivates the session. Publish resumed playback
		// through an active session so system media controls can discover it again.
		if ((state.getState() == STATE_PLAYING) && !session.isActive()) {
			session.setActive(true);
		}
		session.setPlaybackState(state);
		service.updateNotification(state.getState(), getCurrentItem());
		fireBroadcastEvent(l -> l.onPlaybackStateChanged(this, state));

		if (state.getState() == STATE_PLAYING) {
			MediaEngine engine = getEngine();
			if (engine == null) {
				stopTimer();
				return;
			}
			PlayableItem i = engine.getSource();
			if (i.isTimerRequired()) startTimer(i, state.getPosition(), state.getPlaybackSpeed());
		} else {
			stopTimer();
		}
	}

	@NonNull
	public PlaybackStateCompat getPlaybackState() {
		return currentState;
	}

	public boolean isPlaying() {
		return currentState.getState() == PlaybackStateCompat.STATE_PLAYING;
	}

	private float getSpeed(PlayableItem i) {
		PreferenceStore prefs = i.getPrefs();

		if (prefs.hasPref(MediaPrefs.SPEED)) {
			return prefs.getFloatPref(MediaPrefs.SPEED);
		} else {
			prefs = i.getParent().getPrefs();
			return prefs.hasPref(MediaPrefs.SPEED) ? prefs.getFloatPref(MediaPrefs.SPEED) :
					getPlaybackControlPrefs().getFloatPref(MediaPrefs.SPEED);
		}
	}

	private void start(MediaEngine engine, float speed) {
		Log.i("Start playing ", engine.getSource().getLocation(), " with ",
				engine.getClass().getSimpleName());
		engine.setSpeed(speed);
		// Yolda: kanal geçişinde motor yüzeysiz başlıyordu (günlük: "VLC başlat: yüzey yok"); görüntü ancak bekçi
		// 3,5 sn sonra yüzeyi verince geliyordu. Ekranda video yüzeyi varsa başlamadan bağlanır.
		PlayableItem src = engine.getSource();
		VideoView v = getVideoView();
		if ((src != null) && src.isVideo() && (v != null)) engine.setVideoView(v);
		engine.start();
	}

	private void setAudiEffects(MediaEngine engine, PreferenceStore... stores) {
		setAudiEffects0(engine, stores);
		// Yolda: Ekolayzer kartında seçilen hazır ayar (Kapalı değilse) Fermata ayarının üstüne uygulanır
		me.aap.fermata.media.engine.YoldaEq.apply(lib.getContext(), engine.getAudioEffects());
	}

	/** Ekolayzer kartında ayar değişti: çalan yayına hemen uygula (Kapalı: Fermata'nın kendi ayarına dön). */
	public void yoldaEqChanged() {
		MediaEngine eng = engine;
		PlayableItem i = (eng != null) ? eng.getSource() : null;
		if (i == null) return;
		me.aap.fermata.media.engine.YoldaEq.off(eng.getAudioEffects());
		try {
			setAudiEffects(eng, i.getPrefs(), i.getParent().getPrefs(), getPlaybackControlPrefs());
		} catch (Throwable ex) {
			Log.e(ex, "Ekolayzer uygulanamadı");
		}
	}

	private void setAudiEffects0(MediaEngine engine, PreferenceStore... stores) {
		AudioEffects ae = engine.getAudioEffects();
		if (ae == null) return;

		Equalizer eq = ae.getEqualizer();
		Virtualizer virt = ae.getVirtualizer();
		BassBoost bass = ae.getBassBoost();
		LoudnessEnhancer le = ae.getLoudnessEnhancer();

		for (PreferenceStore s : stores) {
			if (!s.getBooleanPref(AE_ENABLED)) continue;

			if (eq != null) {
				if (s.getBooleanPref(EQ_ENABLED)) {
					try {
						short num = eq.getNumberOfPresets();
						int p = s.getIntPref(EQ_PRESET);

						if ((p > 0) && (p <= num)) {
							eq.setEnabled(true);
							eq.usePreset((short) (p - 1));
						} else {
							int[] bands = null;

							if (p < 0) {
								String[] u = getPlaybackControlPrefs().getStringArrayPref(EQ_USER_PRESETS);
								if ((u.length > 0) && ((p = -p - 1) < u.length)) bands = getUserPresetBands(u[p]);
							} else {
								bands = s.getIntArrayPref(EQ_BANDS);
							}

							if (bands != null) {
								eq.setEnabled(true);

								for (short i = 0; (i < bands.length) && (i < num); i++) {
									eq.setBandLevel(i, (short) bands[i]);
								}
							} else {
								eq.setEnabled(false);
							}
						}
					} catch (Exception ex) {
						Log.e(ex, "Failed to configure Equalizer");
					}
				} else {
					eq.setEnabled(false);
				}
			}

			if (virt != null) {
				if (s.getBooleanPref(VIRT_ENABLED)) {
					try {
						virt.setEnabled(true);
						virt.setStrength((short) s.getIntPref(VIRT_STRENGTH));
						virt.forceVirtualizationMode(s.getIntPref(VIRT_MODE));
					} catch (Exception ex) {
						Log.e(ex, "Failed to configure Virtualizer");
					}
				} else {
					virt.setEnabled(false);
				}
			}

			if (bass != null) {
				if (bass.getStrengthSupported() && s.getBooleanPref(BASS_ENABLED)) {
					try {
						bass.setEnabled(true);
						bass.setStrength((short) s.getIntPref(BASS_STRENGTH));
					} catch (Exception ex) {
						Log.e(ex, "Failed to configure BassBoost");
					}
				} else {
					bass.setEnabled(false);
				}
			}

			if (le != null) {
				if (s.getBooleanPref(VOL_BOOST_ENABLED)) {
					try {
						le.setEnabled(true);
						le.setTargetGain(s.getIntPref(VOL_BOOST_STRENGTH) * 10);
					} catch (Exception ex) {
						Log.e(ex, "Failed to configure LoudnessEnhancer");
					}
				} else {
					le.setEnabled(false);
				}
			}

			return;
		}

		if (eq != null) eq.setEnabled(false);
		if (virt != null) virt.setEnabled(false);
		if (bass != null) bass.setEnabled(false);
		if (le != null) le.setEnabled(false);
	}

	private FutureSupplier<PlayableItem> prepareItem(PlayableItem i) {
		if (i == null) return completedNull();

		// Make sure metadata is loaded
		FutureSupplier<Long> getDur = i.getDuration();

		// Make sure HTTP server is started
		if (i.isNetResource()) {
			FutureSupplier<NetServer> start = lib.getVfsManager().getNetServer();
			if (!start.isDone()) return start.and(getDur, (s, d) -> {
			}).map(v -> i).main();
		}

		if (!getDur.isDone()) return getDur.map(d -> i).timeout(5000, () -> i).main();
		return completed(i).main();
	}

	private void setLastPlayed(PlayableItem i, long position) {
		yoldaHistory(i, position);
		if (i.isExternal()) return;

		if (position < 0) {
			var id = i.getId();
			lib.getPrefs().setLastPlayedPosPref(0);
			lib.getPrefs().setLastPlayedItemPref(id);
			i.getParent().getPrefs().setLastPlayedPosPref(0);
			i.getParent().getPrefs().setLastPlayedItemPref(id);
			return;
		}

		i.getDuration().main().onSuccess(dur -> {
			String id;
			MediaLibPrefs libPrefs = lib.getPrefs();
			BrowsableItemPrefs p;

			if (i.isStream() || (dur <= 0)) {
				id = i.getId();
				p = i.getParent().getPrefs();
				libPrefs.setLastPlayedItemPref(id);
				libPrefs.setLastPlayedPosPref(0);
				p.setLastPlayedItemPref(id);
				p.setLastPlayedPosPref(0);
				return;
			}

			if ((dur - position) <= 1000) {
				i.getNextPlayable().onCompletion((next, fail) -> {
					if (next == null) next = i;

					String nextId = next.getId();
					BrowsableItemPrefs nextPrefs = next.getParent().getPrefs();
					libPrefs.setLastPlayedItemPref(nextId);
					libPrefs.setLastPlayedPosPref(0);
					nextPrefs.setLastPlayedItemPref(nextId);
					nextPrefs.setLastPlayedPosPref(0);
					i.getPrefs().setPositionPref(0);
				});

				return;
			} else {
				id = i.getId();
				p = i.getParent().getPrefs();
			}

			if (i.isVideo()) {
				PlayableItemPrefs prefs = i.getPrefs();
				float th = prefs.getWatchedThresholdPref() / 100F;
				if (th > 0) {
					if (position > (dur * th)) prefs.setWatchedPref(true);
					else prefs.setPositionPref(position);
				}
			} else if (position == 0) {
				i.getPrefs().setPositionPref(0);
			} else {
				MediaEngine eng = getEngine();

				if ((eng != null) && (eng.getSource() == i) &&
						(eng.getCurrentSubtitles() != NO_SUBTITLES)) {
					i.getPrefs().setPositionPref(position);
				}
			}

			libPrefs.setLastPlayedItemPref(id);
			libPrefs.setLastPlayedPosPref(position);
			p.setLastPlayedItemPref(id);
			p.setLastPlayedPosPref(position);
		});
	}

	private Runnable timer;

	private void startTimer(PlayableItem i, long pos, float speed) {
		i.getDuration().main().onSuccess(dur -> {
			timer = new Runnable() {
				@Override
				public void run() {
					if (timer == this) onSkipToNext();
				}
			};

			long delay = (long) ((dur - pos) / speed);
			handler.postDelayed(timer, delay);
		});
	}

	private void stopTimer() {
		timer = null;
	}

	private Bitmap defaultImage;

	private Bitmap getDefaultImage() {
		if (defaultImage == null) {
			try {
				var app = FermataApplication.get();
				var d = app.getPackageManager().getApplicationIcon(app.getPackageName());
				var res = app.getResources();
				int nw = res.getDimensionPixelSize(android.R.dimen.notification_large_icon_width);
				int nh = res.getDimensionPixelSize(android.R.dimen.notification_large_icon_height);
				int iw = d.getIntrinsicWidth();
				int ih = d.getIntrinsicHeight();
				float squeeze = Math.min(nw / Math.max(1f, iw), nh / Math.max(1f, ih)) * 0.8f;
				defaultImage = UiUtils.drawBitmap(d, Color.TRANSPARENT, Color.TRANSPARENT,
						0, 0, squeeze);
			} catch (Exception ex) {
				Log.e(ex, "Failed to get application icon");
			}
		}
		return defaultImage;
	}

	boolean isDefaultImage(Bitmap icon) {
		return (icon != null) && (defaultImage != null) && (icon.sameAs(defaultImage));
	}

	public interface Listener {
		default void onPlaybackStateChanged(MediaSessionCallback cb, PlaybackStateCompat state) {}

		default void onSubtitleStreamChanged(MediaSessionCallback cb,
																				 @Nullable SubtitleStreamInfo info) {}
	}

	private static final class Prioritized<T> implements Comparable<Prioritized<T>> {
		final T obj;
		final int priority;

		Prioritized(T obj, int priority) {
			this.obj = obj;
			this.priority = priority;
		}

		@Override
		public int compareTo(Prioritized<T> o) {
			return Integer.compare(priority, o.priority);
		}

		@SuppressWarnings("EqualsWhichDoesntCheckParameterClass")
		@Override
		public boolean equals(Object obj) {
			return this.obj == ((Prioritized<?>) obj).obj;
		}

		@Override
		public int hashCode() {
			return obj.hashCode();
		}
	}

	private PlaybackTimer playbackTimer;

	public int getPlaybackTimer() {
		return (playbackTimer == null) ? 0 :
				Math.max((int) (playbackTimer.time - System.currentTimeMillis()) / 1000, 0);
	}

	public void setPlaybackTimer(int time) {
		if (time == 0) {
			playbackTimer = null;
		} else {
			int delay = time * 1000;
			PlaybackTimer timer =
					this.playbackTimer = new PlaybackTimer(delay + System.currentTimeMillis());
			handler.postDelayed(timer, delay);
		}
	}

	private final class PlaybackTimer implements Runnable {
		final long time;

		public PlaybackTimer(long time) {
			this.time = time;
		}

		@Override
		public void run() {
			if (playbackTimer == this) onStop();
		}
	}
}