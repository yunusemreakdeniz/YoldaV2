package me.aap.fermata.addon.web.yt;

import static me.aap.fermata.media.pref.MediaPrefs.MEDIA_ENG_YT;
import static me.aap.fermata.util.Utils.dynCtx;
import static me.aap.utils.async.Completed.completed;

import android.content.Context;
import android.content.res.Resources;
import android.media.AudioManager;
import android.media.MediaMetadata;
import android.support.v4.media.MediaMetadataCompat;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.res.ResourcesCompat;
import androidx.media.AudioFocusRequestCompat;

import com.google.android.play.core.splitcompat.SplitCompat;

import me.aap.fermata.BuildConfig;
import me.aap.fermata.addon.web.R;
import me.aap.fermata.addon.web.yt.YoutubeAddon.VideoScale;
import me.aap.fermata.media.engine.MediaEngine;
import me.aap.fermata.media.lib.ExtPlayable;
import me.aap.fermata.media.lib.ExtRoot;
import me.aap.fermata.media.lib.MediaLib;
import me.aap.fermata.media.lib.MediaLib.BrowsableItem;
import me.aap.fermata.media.lib.MediaLib.PlayableItem;
import me.aap.fermata.media.service.MediaSessionCallback;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.view.VideoView;
import me.aap.utils.async.FutureSupplier;
import me.aap.utils.log.Log;
import me.aap.utils.text.SharedTextBuilder;
import me.aap.utils.ui.UiUtils;
import me.aap.utils.ui.menu.OverlayMenu;
import me.aap.utils.ui.menu.OverlayMenuItem;
import me.aap.utils.vfs.VirtualResource;
import me.aap.utils.vfs.generic.GenericFileSystem;

/**
 * @author Andrey Pavlenko
 */
class YoutubeMediaEngine implements MediaEngine, OverlayMenu.SelectionHandler {
	private static final int VIDEO_QUALITY_MASK = 1 << 31;
	private static final String ID = "youtube";
	private static final String CURRENT_ID = ID + ":current";
	private static final String NEXT_ID = ID + ":next";
	private static final String PREV_ID = ID + ":prev";
	private static final String END_ID = ID + ":end";
	private final YoutubeWebView web;
	private final MediaSessionCallback cb;
	private final ExtRoot mediaRoot;
	private final YoutubeItem next;
	private final YoutubeItem prev;
	private final YoutubeItem end;
	private YoutubeItem current;
	private String qualityUrl;
	private String checkedUrl;
	private boolean ignorePause;
	/** Sayfada video şu an oynuyor mu, en son ne zaman durdu, uygulama durdurmayı ne zaman istedi. */
	private boolean rolling;
	private long pausedAt, askedAt;
	/** Bu ana dek sayfanın kendiliğinden durması duraklatma sayılmaz: video sürdürülür (0: yok). */
	private long holdUntil;
	private int tries;
	/** Sürdürülemeyen video için sayfa en son ne zaman yeniden açıldı: art arda açılmasın. */
	private long reloadAt;

	/**
	 * Sayfa ekran değiştiriyor (ana sayfaya geçiş, küçük ekrana taşınma, geri dönüş). Görünüm pencereden ayrılınca
	 * Android videoyu durduruyor, küçük ekranda video duruk kalıyordu (araç fotoğrafı 28 Ara 19:00). Oynuyorsa sürer;
	 * kullanıcının durdurduğu ({@code touchedAt}: sayfaya son dokunuş) ve aramada duran video ellenmez.
	 */
	void moving(long touchedAt) {
		long now = android.os.SystemClock.elapsedRealtime();
		if (replaced() || (current == null) || (current == end)) return;
		if (now - askedAt < 1500) return; // az önce durduruldu: sayfanın "durdu" haberi henüz gelmemiş olabilir, sürdürülmez
		boolean byUser = (pausedAt - askedAt < 1500) || (pausedAt - touchedAt < 1200);
		if (!rolling && !((pausedAt > 0) && (now - pausedAt < 2500) && !byUser)) return;
		if (inCall()) return;
		hold();
	}

	/** Video sürsün: durursa yeniden oynatılır. */
	private void hold() {
		holdUntil = android.os.SystemClock.elapsedRealtime() + 12000;
		tries = 0;
		if (!rolling) again();
	}

	private boolean inCall() {
		AudioManager am = (AudioManager) web.getContext().getSystemService(Context.AUDIO_SERVICE);
		return (am != null) && (am.getMode() != AudioManager.MODE_NORMAL);
	}

	/** Taşınırken duran videoyu yeniden oynat; olmazsa birkaç kez dener, sonra gerçekten durmuş sayar. */
	private void again() {
		int n = ++tries;
		me.aap.utils.app.App.get().getHandler().postDelayed(() -> {
			if (rolling || (n != tries) || (holdUntil == 0) || replaced() || web.yoldaIsDestroyed()) return;
			if ((n > 9) || inCall()) {
				holdUntil = 0;
				AudioManager am = (AudioManager) web.getContext().getSystemService(Context.AUDIO_SERVICE);
				String sound = ((am != null) && am.isMusicActive()) ? ", başka ses çalıyor" : "";
				web.yoldaWhy(s -> me.aap.fermata.ui.fragment.YoldaLog.add("YouTube: duran video sürdürülemedi (" + s + sound + ")"));
				long now = android.os.SystemClock.elapsedRealtime();
				if (!inCall() && sound.isEmpty() && (now - reloadAt > 60000)) reload(now);
				else paused();
				return;
			}
			if (n == 1) me.aap.fermata.ui.fragment.YoldaLog.add("YouTube: video durdu, sürdürülüyor");
			if ((n == 3) || (n == 6)) web.yoldaNudge();
			web.yoldaResume();
			again();
		}, (n == 1) ? 150 : (n < 5) ? 700 : 1100);
	}

	/** Son çare: video sayfası kaldığı saniyeden yeniden açılır; bu arada durdurulduysa açılmaz. */
	private void reload(long now) {
		reloadAt = now;
		web.getPosition().main().onCompletion((pos, err) -> {
			if (rolling || replaced() || web.yoldaIsDestroyed() || (askedAt > now)) return;
			if (!web.yoldaReload((pos == null) ? 0 : pos)) {
				paused();
				return;
			}
			me.aap.fermata.ui.fragment.YoldaLog.add("YouTube: video kaldığı yerden yeniden açılıyor");
			me.aap.utils.app.App.get().getHandler().postDelayed(() -> { // açılmadıysa oynuyor görünmesin
				if (!rolling && (reloadAt == now) && (askedAt <= now) && !web.yoldaIsDestroyed()) paused();
			}, 20000);
		});
	}

	@Override
	public void yoldaVideoQualityChanged() {
		String vq = me.aap.fermata.ui.view.YoldaStyle.videoQuality(web.getContext());
		qualityUrl = null;
		if (!"auto".equals(vq)) web.setPreferredVideoQuality(vq); // çalan videoda hemen
		web.checkVideoQuality(vq, 0);
	}

	public YoutubeMediaEngine(YoutubeWebView web, MainActivityDelegate a) {
		this.web = web;
		cb = a.getMediaSessionCallback();
		mediaRoot = new ExtRoot("youtube", a.getLib());
		next = new YoutubeItem(NEXT_ID, mediaRoot, GenericFileSystem.getInstance().create("http://youtube.com/next"));
		prev = new YoutubeItem(PREV_ID, mediaRoot, GenericFileSystem.getInstance().create("http://youtube.com/prev"));
		end = new YoutubeItem(END_ID, mediaRoot, GenericFileSystem.getInstance().create("http://youtube.com/end")) {
			@NonNull
			@Override
			public FutureSupplier<PlayableItem> getNextPlayable() {
				return completed(next);
			}
		};
	}

	void playing(String url) {
		rolling = true;
		if (BuildConfig.AUTO && web.getAddon().skipAd()) {
			web.loadUrl("javascript:\n" +
					"if (document.querySelectorAll('.ad-showing').length > 0) {\n" +
					"  var video = document.querySelector('video');\n" +
					"  if (video != null) video.currentTime = video.duration;\n" +
					"}");
		}

		if (url.startsWith("blob:")) url = url.substring(5);
		current = new Current(url);
		String vq = me.aap.fermata.ui.view.YoldaStyle.videoQuality(web.getContext());
		if (!"auto".equals(vq)) { // Yolda: seçili kalite (varsayılan 480p, veri tasarrufu)
			if (!url.isEmpty() && !url.equals(qualityUrl)) {
				qualityUrl = url;
				web.setPreferredVideoQuality(vq);
				web.checkVideoQuality(vq, 0);
			}
		} else if (!web.getAddon().autoHighestQuality()) {
			qualityUrl = null;
		} else if (!url.isEmpty() && !url.equals(qualityUrl)) {
			qualityUrl = url;
			web.setHighestVideoQuality();
		}
		if ("auto".equals(vq) && !url.isEmpty() && !url.equals(checkedUrl)) web.checkVideoQuality(vq, 0);
		checkedUrl = url;
		cb.setEngine(this);
		cb.onEngineStarted(this);
		web.videoPlaying();
	}

	/**
	 * Oynatıcıda artık başka bir şey var mı. Eski sayfa susturulunca gönderdiği "durdu" haberi, yerine açılan inmiş
	 * şarkıyı duraklatıyordu (araç günlüğü 27 Ara 18:50).
	 */
	private boolean replaced() {
		MediaEngine now = cb.getEngine();
		return (now != null) && (now != this) && !((now instanceof YoutubeMediaEngine ye) && (ye.web == web));
	}

	void ended() {
		rolling = false;
		holdUntil = 0;
		if (replaced()) return;
		current = end;
		qualityUrl = null;
		cb.onEngineEnded(this);
	}

	YoutubeWebView getWebView() {
		return web;
	}

	void pageRemoved() {
		if (cb.getEngine() == this) cb.onStop();
	}

	void paused() {
		boolean was = rolling;
		rolling = false;
		if (was) pausedAt = android.os.SystemClock.elapsedRealtime();
		if (replaced()) return;
		if ((holdUntil > 0) && (pausedAt < holdUntil) && !inCall()) { // ekran değişirken kendiliğinden durdu
			if (was) again();
			return;
		}
		holdUntil = 0;
		ignorePause = true;
		cb.onPause();
		ignorePause = false;
	}

	@Override
	public int getId() {
		return MEDIA_ENG_YT;
	}

	@Override
	public void prepare(PlayableItem source) {
		if (source == next) {
			web.next();
		} else if (source == prev) {
			web.prev();
		} else {
			cb.onEnginePrepared(this);
		}
	}

	@Override
	public void start() {
		askedAt = 0;
		web.play();
		// "oynat" dendi ama video başlamadı: ekranda oynuyor görünüp duruk kalmasın, sürdürme yolları denensin
		if ((current == null) || (current == end) || rolling) return;
		YoutubeItem was = current;
		me.aap.utils.app.App.get().getHandler().postDelayed(() -> {
			if (!rolling && (askedAt == 0) && (holdUntil == 0) && (current == was) && !replaced() && !web.yoldaIsDestroyed()) hold();
		}, 1500);
	}

	@Override
	public void stop() {
		asked();
		// Yolda: oynatıcı kaydı olmasa da sayfadaki video her zaman dursun (✕ ile kapatınca çalmaya devam ediyordu)
		current = null;
		qualityUrl = null;
		web.stop();
	}

	@Override
	public void pause() {
		if (ignorePause) return;
		asked();
		web.pause();
	}

	private void asked() {
		askedAt = android.os.SystemClock.elapsedRealtime();
		holdUntil = 0;
	}

	@Override
	public PlayableItem getSource() {
		return current;
	}

	@Override
	public FutureSupplier<Long> getDuration() {
		return web.getDuration();
	}

	@Override
	public FutureSupplier<Long> getPosition() {
		return web.getPosition();
	}

	@Override
	public void setPosition(long position) {
		web.setPosition(position);
	}

	@Override
	public FutureSupplier<Float> getSpeed() {
		return web.getSpeed();
	}

	@Override
	public void setSpeed(float speed) {
		web.setSpeed(speed);
	}

	@Override
	public void setVideoView(VideoView view) {
	}

	@Override
	public float getVideoWidth() {
		return 0;
	}

	@Override
	public float getVideoHeight() {
		return 0;
	}

	@Override
	public void close() {
		// motor değişti: sayfası çalarken kapanmıştı (o an bırakılmamıştı), artık çalmıyor → yok edilir. Küçük ekranda
		// hâlâ görünüyor olsa da sahibi yok; önceden ekrandaysa bırakılmıyor, sonra da kimse bırakmıyordu. post değil:
		// pencereye bağlı olmayan görünümün post'u hiç çalışmayabilir.
		if (!web.yoldaOrphan) return;
		me.aap.utils.app.App.get().getHandler().post(() -> {
			MediaEngine now = cb.getEngine();
			if ((now == this) || ((now instanceof YoutubeMediaEngine ye) && (ye.web == web))) return; // hâlâ çalıyor
			web.yoldaDestroy("motor değişti");
		});
	}

	@Override
	public boolean requestAudioFocus(@Nullable AudioManager audioManager, @Nullable AudioFocusRequestCompat audioFocusReq) {
		return true;
	}

	@Override
	public void releaseAudioFocus(@Nullable AudioManager audioManager, @Nullable AudioFocusRequestCompat audioFocusReq) {
	}

	@Override
	public boolean hasVideoMenu() {
		return true;
	}

	@Override
	public void contributeToMenu(OverlayMenu.Builder b) {
		Context ctx = dynCtx(web.getContext());
		Resources r = ctx.getResources();
		SplitCompat.install(ctx);
		b.addItem(R.id.video_quality,
				ResourcesCompat.getDrawable(r, R.drawable.video_quality, ctx.getTheme()),
				r.getString(R.string.video_quality)).setFutureSubmenu(this::videoQualityMenu);
		b.addItem(me.aap.fermata.R.id.video_scaling,
				ResourcesCompat.getDrawable(r, R.drawable.video_scaling, ctx.getTheme()),
				r.getString(me.aap.fermata.R.string.video_scaling)).setSubmenu(this::videoScalingMenu);
	}

	private FutureSupplier<Void> videoQualityMenu(OverlayMenu.Builder b) {
		b.setSelectionHandler(this);
		return web.getVideoQualities().timeout(1100).main()
				.onFailure(err -> Log.e(err, "Failed to load video qualities"))
				.map(qualities -> {
					if ((qualities == null) || (qualities.isEmpty())) {
						b.addItem(me.aap.fermata.R.id.auto, null, me.aap.fermata.R.string.auto)
								.setChecked(true, true);
						return null;
					}

					String[] all = qualities.split(";");
					for (int i = 0; i < all.length; i++) {
						String q = all[i];
						if (q.startsWith("*")) q = q.substring(1);
						//noinspection StringEquality
						b.addItem(UiUtils.getArrayItemId(i), null, q).setChecked(q != all[i], true)
								.setData(i | VIDEO_QUALITY_MASK);
					}
					return null;
				});
	}

	private void videoScalingMenu(OverlayMenu.Builder b) {
		VideoScale scale = web.getAddon().getScale();
		b.addItem(me.aap.fermata.R.id.video_scaling_best, null, me.aap.fermata.R.string.video_scaling_best)
				.setChecked(scale == VideoScale.CONTAIN, true);
		b.addItem(me.aap.fermata.R.id.video_scaling_fill, null, me.aap.fermata.R.string.video_scaling_fill)
				.setChecked(scale == VideoScale.FILL, true);
		b.addItem(R.id.video_scaling_fill_proportional, null, R.string.video_scaling_fill_proportional)
				.setChecked(scale == VideoScale.COVER, true);
		b.addItem(me.aap.fermata.R.id.video_scaling_orig, null, me.aap.fermata.R.string.video_scaling_orig)
				.setChecked(scale == VideoScale.NONE, true);
		b.setSelectionHandler(this);
	}

	@Override
	public boolean menuItemSelected(OverlayMenuItem item) {
		int itemId = item.getItemId();
		if (itemId == me.aap.fermata.R.id.video_scaling_best) {
			web.setScale(VideoScale.CONTAIN);
			return true;
		} else if (itemId == me.aap.fermata.R.id.video_scaling_fill) {
			web.setScale(VideoScale.FILL);
			return true;
		} else if (itemId == R.id.video_scaling_fill_proportional) {
			web.setScale(VideoScale.COVER);
			return true;
		} else if (itemId == me.aap.fermata.R.id.video_scaling_orig) {
			web.setScale(VideoScale.NONE);
			return true;
		} else if (item.getData() instanceof Integer) {
			int d = item.getData();
			if ((d & VIDEO_QUALITY_MASK) != 0) web.setVideoQuality(d & ~VIDEO_QUALITY_MASK);
		}
		return false;
	}

	@Override
	public boolean isSplitModeSupported() {
		return false;
	}

	static boolean isYoutubeItem(MediaLib.Item i) {
		return (i instanceof YoutubeItem);
	}

	private static class YoutubeItem extends ExtPlayable {
		public YoutubeItem(String id, @NonNull BrowsableItem parent, @NonNull VirtualResource resource) {
			super(id, parent, resource);
		}

		@Override
		public boolean isSeekable() {
			return true;
		}

		@Override
		public boolean isVideo() {
			return true;
		}

		@Override
		public int getVideoEnginePref() {
			return MEDIA_ENG_YT;
		}

		@Override
		public boolean equals(@Nullable Object obj) {
			return obj == this;
		}

		@Override
		protected String buildSubtitle(MediaMetadataCompat md, SharedTextBuilder tb) {
			return null;
		}
	}

	private final class Current extends YoutubeItem {

		public Current(String url) {
			super(CURRENT_ID, mediaRoot, GenericFileSystem.getInstance().create(url));
		}

		@NonNull
		@Override
		protected FutureSupplier<MediaMetadataCompat> loadMeta() {
			FutureSupplier<YoutubeWebView.VideoInfo> info = web.getVideoInfo();
			return web.getDuration().then(dur -> info.map(v -> {
				MediaMetadataCompat.Builder b = new MediaMetadataCompat.Builder();
				b.putString(MediaMetadataCompat.METADATA_KEY_TITLE, (v.title() != null) ? v.title() : "YouTube");
				// resmi verilmezse her yerde (sol sütun, bildirim, araç çubuğu) uygulamanın simgesi çıkıyordu
				if (v.thumb() != null) b.putString(MediaMetadataCompat.METADATA_KEY_ALBUM_ART_URI, v.thumb());
				b.putLong(MediaMetadata.METADATA_KEY_DURATION, dur);
				return b.build();
			}));
		}

		@NonNull
		@Override
		public FutureSupplier<PlayableItem> getPrevPlayable() {
			return completed(prev);
		}

		@NonNull
		@Override
		public FutureSupplier<PlayableItem> getNextPlayable() {
			return completed(next);
		}
	}
}
