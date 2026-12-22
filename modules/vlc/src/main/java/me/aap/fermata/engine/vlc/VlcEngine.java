package me.aap.fermata.engine.vlc;

import static android.view.ViewGroup.LayoutParams.MATCH_PARENT;
import static java.util.Collections.emptyList;
import static me.aap.fermata.media.pref.MediaPrefs.HW_ACCEL_DECODING;
import static me.aap.fermata.media.pref.MediaPrefs.HW_ACCEL_DISABLED;
import static me.aap.fermata.media.pref.MediaPrefs.HW_ACCEL_FULL;
import static me.aap.fermata.media.pref.MediaPrefs.SCALE_16_9;
import static me.aap.fermata.media.pref.MediaPrefs.SCALE_4_3;
import static me.aap.fermata.media.pref.MediaPrefs.SCALE_BEST;
import static me.aap.fermata.media.pref.MediaPrefs.SCALE_FILL;
import static me.aap.fermata.media.pref.MediaPrefs.SCALE_ORIGINAL;
import static me.aap.utils.async.Completed.completed;
import static me.aap.utils.async.Completed.completedEmptyList;

import android.content.ContentResolver;
import android.content.Context;
import android.media.AudioManager;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.view.SurfaceView;
import android.view.ViewGroup;

import androidx.annotation.CallSuper;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.videolan.libvlc.LibVLC;
import org.videolan.libvlc.Media;
import org.videolan.libvlc.MediaPlayer;
import org.videolan.libvlc.MediaPlayer.TrackDescription;
import org.videolan.libvlc.interfaces.IMedia;
import org.videolan.libvlc.interfaces.IMedia.AudioTrack;
import org.videolan.libvlc.interfaces.IMedia.SubtitleTrack;
import org.videolan.libvlc.interfaces.IMedia.VideoTrack;
import org.videolan.libvlc.interfaces.IVLCVout;

import java.io.Closeable;
import java.util.ArrayList;
import java.util.List;

import me.aap.fermata.BuildConfig;
import me.aap.fermata.media.engine.AudioEffects;
import me.aap.fermata.media.engine.AudioStreamInfo;
import me.aap.fermata.media.engine.MediaEngine;
import me.aap.fermata.media.engine.MediaEngineBase;
import me.aap.fermata.media.engine.MediaEngineException;
import me.aap.fermata.media.engine.SubtitleStreamInfo;
import me.aap.fermata.media.lib.MediaLib.PlayableItem;
import me.aap.fermata.media.pref.MediaPrefs;
import me.aap.fermata.media.pref.PlayableItemPrefs;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.view.VideoView;
import me.aap.utils.async.FutureSupplier;
import me.aap.utils.collection.CollectionUtils;
import me.aap.utils.io.IoUtils;
import me.aap.utils.log.Log;

/**
 * @author Andrey Pavlenko
 */
public class VlcEngine extends MediaEngineBase
		implements MediaPlayer.EventListener, IVLCVout.OnNewVideoLayoutListener {
	@SuppressWarnings({"FieldCanBeLocal", "unused"}) // Hold reference to prevent garbage collection
	private final VlcEngineProvider provider;
	private final LibVLC vlc;
	private MediaPlayer player;
	/** Oynatıcıda bir yayın var mı (varsa yeni yayından önce eski oynatıcı arka planda kapatılır). */
	private boolean hasMedia;
	/**
	 * Yolda: oynatıcının açık görüntü çıkışı sayısı (VLC "Vout" olayı). Kanal değişince yeni oynatıcı, eskisi
	 * yüzeyi henüz bırakmadan aynı yüzeye bağlanıyordu; görüntü çıkışı kurulamıyor, yalnız ses geliyordu.
	 * Bekçi buna bakar (0 ise yüzeyi yeniden bağlar / kurar).
	 */
	private volatile int vouts;
	/** Aynı oynatıcıda hızlı yeniden bağlama sayısı (sonsuz döngü olmasın; sonrası bekçinin işi). */
	private int quickRebinds;
	private boolean muted;
	/**
	 * Yolda: VLC'nin stop() ve setMedia() çağrıları önceki yayının okuma iş parçacığını bekler; ağda takılı bir
	 * yayında bu saniyeler sürüyor ve ana iş parçacığında uygulama donuyordu (kanal değiştirirken). Eski
	 * oynatıcı bu tek iş parçacığında kapatılır, yeni yayın temiz bir oynatıcıyla hemen başlar.
	 */
	// Her eski oynatıcı kendi iş parçacığında kapanır: takılı bir yayının kapanması sıradakileri bekletmesin
	// (tek kuyrukta eski kanallar çalmaya devam ediyor, sesler üst üste biniyordu)
	private static final java.util.concurrent.ExecutorService RETIRE =
			java.util.concurrent.Executors.newCachedThreadPool(r -> {
				Thread t = new Thread(r, "VlcRetire");
				t.setDaemon(true);
				return t;
			});
	private final AudioEffects effects;
	@NonNull
	private Source source = Source.NULL;
	private long pendingPosition = -1;

	public VlcEngine(VlcEngineProvider provider, Listener listener) {
		super(listener);
		LibVLC vlc = provider.getVlc();
		int sessionId = provider.getAudioSessionId();
		effects = (sessionId != AudioManager.ERROR) ? AudioEffects.create(0, sessionId) : null;
		this.provider = provider;
		this.vlc = vlc;
		player = new MediaPlayer(vlc);
		player.setEventListener(this);
	}

	@Override
	public int getId() {
		return MediaPrefs.MEDIA_ENG_VLC;
	}

	@Override
	public void prepare(PlayableItem source) {
		stopped(false);
		this.source.close();
		this.source = Source.NULL;
		Media media = null;
		ParcelFileDescriptor fd = null;

		try {
			Uri uri = source.getLocation();
			String scheme = uri.getScheme();

			if ("content".equals(scheme)) {
				ContentResolver cr = vlc.getAppContext().getContentResolver();
				fd = cr.openFileDescriptor(uri, "r");
				media = (fd != null) ? new Media(vlc, fd.getFileDescriptor()) : new Media(vlc, uri);
			} else {
				media = new Media(vlc, uri);

				if ((scheme != null) && scheme.startsWith("http")) {
					String agent = source.getUserAgent();
					if (agent != null) media.addOption(":http-user-agent='" + agent + "'");
				}
			}

			media.addOption(":input-fast-seek");
			switch (source.getPrefs().getHwAccelPref()) {
				case HW_ACCEL_DECODING -> {
					media.setHWDecoderEnabled(true, true);
					media.addOption(":no-mediacodec-dr");
					media.addOption(":no-omxil-dr");
				}
				case HW_ACCEL_FULL -> media.setHWDecoderEnabled(true, true);
				case HW_ACCEL_DISABLED -> media.setHWDecoderEnabled(false, false);
			}

			PendingSource pending = new PendingSource(source, media, fd);
			this.source = pending;

			if (media.isParsed()) {
				prepared(pending);
			} else {
				Media m = media;
				m.setEventListener(e -> {
					if (m.isParsed()) {
						m.setEventListener(null);
						prepared(pending);
					}
				});
				m.parseAsync();
			}
		} catch (Throwable ex) {
			IoUtils.close(fd);
			if (media != null) media.release();
			if (this.source == Source.NULL) this.source = new Source(source, null);
			else this.source.close();
			listener.onEngineError(this, ex);
		}
	}

	private void prepared(PendingSource source) {
		if (source != this.source) {
			source.close();
			return;
		}

		IMedia media = source.getMedia();
		long off = source.getItem().getOffset();
		this.source = source.prepare();
		pendingPosition = -1;
		if (hasMedia) retirePlayer(true); // önceki yayın arka planda kapanır, burada beklenmez
		player.setMedia(media);
		hasMedia = true;
		source.release();
		if (off > 0) player.setTime(off);
		listener.onEnginePrepared(this);
	}

	@Override
	public void start() {
		player.play();
		if ((source instanceof VideoSource) && (videoView == null))
			me.aap.fermata.ui.fragment.YoldaLog.add("VLC video yüzeysiz başladı");
		// "Playing" olayı kanal geçişinde gelmiyor (CI günlüğü): görüntü çıkışı denetimi buradan kurulur
		if ((source instanceof VideoSource) && (videoView != null)) {
			quickVoutCheck(player, 900);
			quickVoutCheck(player, 1800);
		}
	}

	@Override
	public void stop() {
		stopped(false);
		pendingPosition = -1;
		vouts = 0;
		if (hasMedia) retirePlayer(false); // durdurma arka planda (takılı yayın arayüzü dondurmasın)
		else player.detachViews();
		source.close();
		source = Source.NULL;
	}

	@Override
	public void pause() {
		stopped(true);
		player.pause();
	}

	@Override
	public PlayableItem getSource() {
		return source.getItem();
	}

	@Override
	public FutureSupplier<Long> getDuration() {
		if (!source.isSeekable()) return completed(0L);

		long dur = source.getDuration();

		if (dur <= 0) {
			if ((dur = player.getLength()) > 0) {
				source.setDuration(dur);
				return completed(dur);
			} else {
				return completed(0L);
			}
		}

		return completed(dur);
	}

	@Override
	public FutureSupplier<Long> getPosition() {
		long pos = pos();
		syncSub(pos, player.getRate(), false);
		return completed(pos);
	}

	@Override
	protected FutureSupplier<Long> getSubtitlePosition() {
		return completed(pos());
	}

	private long pos() {
		Source src = source;
		if ((src == Source.NULL) || !src.isSeekable()) return 0L;
		return ((pendingPosition == -1) ? player.getTime() : pendingPosition) -
				src.getItem().getOffset();
	}

	@Override
	public void setPosition(long position) {
		Source src = source;
		if (src == Source.NULL) return;

		long pos = src.getItem().getOffset() + position;
		if (isPlaying() || isPaused()) {
			player.setTime(pos);
			syncSub(position, player.getRate(), true);
		} else {
			pendingPosition = pos;
		}
	}

	@Override
	public FutureSupplier<Float> getSpeed() {
		return completed(player.getRate());
	}

	@Override
	public void setSpeed(float speed) {
		player.setRate(speed);
		syncSub(pos(), speed, true);
	}

	@Override
	public void setVideoView(VideoView view) {
		super.setVideoView(view);
		IVLCVout out = player.getVLCVout();
		out.detachViews();

		if (view != null) {
			out.setVideoView(view.getVideoSurface());
			out.setSubtitlesView(view.getSubtitleSurface());
			out.attachViews(this);
			setSurfaceSize(view);
		}
	}

	/**
	 * Kanal geçişinde yeni oynatıcı, eskisi yüzeyi bırakmadan bağlandığı için görüntü çıkışı kurulmuyordu
	 * (emülatörde her geçişte). Çalmaya başladıktan kısa süre sonra çıkış yoksa yüzeye hemen yeniden bağlanır;
	 * bekçinin 3,5 sn beklemesine gerek kalmaz.
	 */
	private void quickVoutCheck(MediaPlayer p, long delay) {
		new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
			if ((player != p) || (vouts > 0) || (videoView == null) || !(source instanceof VideoSource)) {
				me.aap.fermata.ui.fragment.YoldaLog.add("VLC hızlı denetim (" + delay + " ms): gerek yok · "
						+ ((player != p) ? "oynatıcı değişti" : (vouts > 0) ? "çıkış var" : "yüzey/kaynak yok"));
				return;
			}
			if (++quickRebinds > 2) return;
			me.aap.fermata.ui.fragment.YoldaLog.add("Görüntü çıkışı kurulmadı, yüzeye hemen yeniden bağlanıyor (VLC)");
			setVideoView(videoView);
		}, delay);
	}

	@Override
	public boolean isVideoRendering() {
		return vouts > 0;
	}

	@Override
	public float getVideoWidth() {
		float w = source.getVideoWidth();
		if ((int) w == 0) {
			VideoTrack t = player.getCurrentVideoTrack();
			if (t != null) return t.width;
		}
		return w;
	}

	@Override
	public float getVideoHeight() {
		float h = source.getVideoHeight();
		if ((int) h == 0) {
			VideoTrack t = player.getCurrentVideoTrack();
			if (t != null) return t.height;
		}
		return h;
	}

	@Override
	public AudioEffects getAudioEffects() {
		return effects;
	}

	@Override
	public List<AudioStreamInfo> getAudioStreamInfo() {
		if (source == Source.NULL) return emptyList();
		TrackDescription[] tracks = player.getAudioTracks();
		if ((tracks == null) || (tracks.length == 0)) return emptyList();
		IMedia m = player.getMedia();
		if (m == null) return emptyList();
		try {
			List<AudioStreamInfo> streams = new ArrayList<>(tracks.length);
			for (TrackDescription td : tracks) {
				if (td.id == -1) continue;
				IMedia.Track t = m.getTrack(td.id);
				if (!(t instanceof AudioTrack a)) continue;
				streams.add(new AudioStreamInfo(a.id, a.language, td.name));
			}
			return streams;
		} finally {
			m.release();
		}
	}

	@Nullable
	@Override
	public AudioStreamInfo getCurrentAudioStreamInfo() {
		int id = player.getAudioTrack();
		return CollectionUtils.find(getAudioStreamInfo(), s -> s.getId() == id);
	}

	@Override
	public void setCurrentAudioStream(@Nullable AudioStreamInfo i) {
		player.setAudioTrack((i != null) ? (int) i.getId() : -1);
	}

	@Override
	public boolean isAudioDelaySupported() {
		return true;
	}

	@Override
	public int getAudioDelay() {
		return (int) (player.getAudioDelay() / 1000);
	}

	@Override
	public void setAudioDelay(int milliseconds) {
		player.setAudioDelay(milliseconds * 1000L);
	}

	@Override
	public boolean isSubtitlesSupported() {
		if (super.isSubtitlesSupported()) return true;
		TrackDescription[] tracks = player.getSpuTracks();
		return (tracks != null) && (tracks.length != 0);
	}

	@Override
	public FutureSupplier<List<SubtitleStreamInfo>> getSubtitleStreamInfo() {
		if (source == Source.NULL) return completedEmptyList();

		return super.getSubtitleStreamInfo().map(subFiles -> {
			TrackDescription[] tracks = player.getSpuTracks();
			if ((tracks == null) || (tracks.length == 0)) return subFiles;
			IMedia m = player.getMedia();
			if (m == null) return subFiles;
			try {
				List<SubtitleStreamInfo> streams = new ArrayList<>(subFiles.size() + tracks.length);
				streams.addAll(subFiles);
				for (TrackDescription td : tracks) {
					if (td.id == -1) continue;
					IMedia.Track t = m.getTrack(td.id);
					if (!(t instanceof SubtitleTrack s)) continue;
					streams.add(new SubtitleStreamInfo(s.id, s.language, td.name));
				}
				return streams;
			} finally {
				m.release();
			}
		});
	}

	@Nullable
	@Override
	public SubtitleStreamInfo getCurrentSubtitleStreamInfo() {
		var i = super.getCurrentSubtitleStreamInfo();
		if (i != null) return i;

		IMedia m = player.getMedia();
		if (m == null) return null;
		int id = player.getSpuTrack();
		if (id == -1) return null;
		TrackDescription[] tracks = player.getSpuTracks();
		if ((tracks == null) || (tracks.length == 0)) return null;

		for (TrackDescription td : tracks) {
			if (td.id != id) continue;
			IMedia.Track t = m.getTrack(id);
			if (!(t instanceof SubtitleTrack s)) return null;
			return new SubtitleStreamInfo(id, s.language, td.name);
		}

		return null;
	}

	@Override
	public void setCurrentSubtitleStream(@Nullable SubtitleStreamInfo i) {
		if (i == null) {
			player.setSpuTrack(-1);
			super.setCurrentSubtitleStream(null);
		} else if (i.getFiles().isEmpty()) {
			player.setSpuTrack((int) i.getId());
			super.setCurrentSubtitleStream(null);
		} else {
			player.setSpuTrack(-1);
			super.setCurrentSubtitleStream(i);
		}
	}

	@Override
	public void setSubtitleDelay(int milliseconds) {
		super.setSubtitleDelay(milliseconds);
		player.setSpuDelay(milliseconds * 1000L);
	}

	/** Eski oynatıcıyı bırakıp yenisini kurar; eskisi arka planda durdurulup serbest bırakılır. */
	private void retirePlayer(boolean keepViews) {
		MediaPlayer old = player;
		hasMedia = false;
		old.setEventListener(null);
		// Önce hemen sustur ve duraklat (beklemeyen çağrılar): kapanması sürse de sesi duyulmasın
		try {
			old.setVolume(0);
		} catch (Throwable ignore) {
		}
		try {
			old.pause(); // canlı yayında yok sayılabilir (duraklatılamayan akış)
		} catch (Throwable ignore) {
		}
		try {
			old.setAudioTrack(-1); // ses kanalı kapanır: ses çıkışı hemen bırakılır (canlıda da)
		} catch (Throwable ignore) {
		}
		try {
			old.getVLCVout().detachViews();
		} catch (Throwable ignore) {
		}
		MediaPlayer p = new MediaPlayer(vlc);
		vouts = 0;
		quickRebinds = 0;
		p.setEventListener(this);
		if (muted) p.setVolume(0);
		player = p;
		if (keepViews && (videoView != null)) {
			IVLCVout out = p.getVLCVout();
			out.setVideoView(videoView.getVideoSurface());
			out.setSubtitlesView(videoView.getSubtitleSurface());
			out.attachViews(this);
			setSurfaceSize(videoView);
			// asıl sorunlu an: eski oynatıcı yüzeyi bırakmadan yenisi bağlandı; çıkış kurulmazsa hemen yeniden bağla
			quickVoutCheck(p, 1200);
			quickVoutCheck(p, 2200);
		}
		RETIRE.execute(() -> {
			try {
				old.stop();
			} catch (Throwable ignore) {
			}
			try {
				old.release();
			} catch (Throwable ignore) {
			}
		});
	}

	@Override
	public void close() {
		try {
			stop();
			super.close();
			player.release();
		} finally { // oynatıcı bırakılırken hata olsa da efektler bırakılsın (bırakılmayan efekt yerelde çöküyordu)
			if (effects != null) effects.release();
		}
	}

	@Override
	public void onEvent(MediaPlayer.Event event) {
		switch (event.type) {
			case MediaPlayer.Event.Vout -> {
				int was = vouts;
				vouts = event.getVoutCount();
				if (vouts == was) break; // VLC aynı sayıyı saniyede onlarca kez bildiriyor: yalnız değişim
				me.aap.fermata.ui.fragment.YoldaLog.add("VLC görüntü çıkışı: " + was + " → " + vouts);
				// çıkış kapandı ama video sürüyor (yüzey eski oynatıcıdayken bağlanmış): hemen yeniden bağla
				if ((vouts == 0) && (videoView != null) && (source instanceof VideoSource) && player.isPlaying())
					quickVoutCheck(player, 300);
				else if (vouts == 0) // neden yeniden bağlanmadı: yüzey yok / video değil / duraklatıldı
					me.aap.fermata.ui.fragment.YoldaLog.add("Görüntü çıkışı kapandı: " + ((videoView == null) ? "yüzey yok" : "yüzey var")
							+ ((source instanceof VideoSource) ? "" : ", kaynak video değil") + (player.isPlaying() ? "" : ", oynatma durmuş"));
			}
			case MediaPlayer.Event.Buffering -> {
				float percent = event.getBuffering();
				if (percent == 100F) listener.onEngineBufferingCompleted(this);
				else listener.onEngineBuffering(this, (int) percent);
			}
			case MediaPlayer.Event.Playing -> {
				if (this.source instanceof VideoSource vs) {
					PlayableItemPrefs prefs = vs.getItem().getPrefs();
					MediaEngine.selectMediaStream(prefs::getAudioIdPref, prefs::getAudioLangPref,
							prefs::getAudioKeyPref, () -> completed(getAudioStreamInfo()),
							ai -> player.setAudioTrack((int) ai.getId()));

					if (BuildConfig.AUTO && (videoView != null)) {
						MainActivityDelegate.getActivityDelegate(videoView.getContext()).onSuccess(a -> {
							int delay = prefs.getAudioDelayPref(a.isCarActivity());
							if (delay != 0) player.setAudioDelay(delay * 1000L);
						});
					} else {
						int delay = prefs.getAudioDelayPref(false);
						if (delay != 0) player.setAudioDelay(delay * 1000L);
					}
				} else {
					player.setAudioDelay(0);
				}

				if (pendingPosition != -1) {
					player.setTime(pendingPosition);
					pendingPosition = -1;
				}

				if (!isPaused()) player.setSpuTrack(-1);
				started();
				listener.onEngineStarted(this);
			}
			case MediaPlayer.Event.EndReached -> {
				stopped(false);
				PlayableItem s = getSource();
				boolean stream = false;
				if (s != null) {
					if (s.isStream()) {
						stream = true;
					} else {
						String scheme = s.getLocation().getScheme();
						if ((scheme != null) && scheme.startsWith("http")) stream = true;
					}
				}
				if (stream) {
					float pos = player.getTime();
					float dur = player.getLength() * 0.9F;
					if ((dur > 0) && (pos < dur)) {
						// Failed to read the stream?
						Log.d("Position=", pos, " < duration=", dur);
						listener.onEngineError(this, new MediaEngineException("Failed to read stream " + s));
						break;
					}
				}
				listener.onEngineEnded(this);
			}
			case MediaPlayer.Event.EncounteredError ->
					listener.onEngineError(this, new MediaEngineException(""));
		}
	}

	@Override
	public void onNewVideoLayout(IVLCVout vlcVout, int width, int height, int visibleWidth,
															 int visibleHeight, int sarNum, int sarDen) {
		if ((videoView == null) || !(source instanceof VideoSource src)) return;
		src.videoWidth = width;
		src.videoHeight = height;
		src.visibleVideoWidth = visibleWidth;
		src.visibleVideoHeight = visibleHeight;
		src.videoSarNum = sarNum;
		src.videoSarDen = sarDen;
		setSurfaceSize(videoView, src);
	}

	@Override
	public boolean setSurfaceSize(VideoView view) {
		if (source instanceof VideoSource) setSurfaceSize(view, (VideoSource) source);
		return true;
	}

	private void setSurfaceSize(VideoView view, VideoSource src) {
		int sw = view.getWidth();
		int sh = view.getHeight();
		if ((sw == 0) || (sh == 0)) return;

		int scaleType = src.getItem().getPrefs().getVideoScalePref();
		player.getVLCVout().setWindowSize(sw, sh);

		if ((src.videoWidth == 0) || (src.videoHeight == 0)) {
			setPlayerLayout(sw, sh, scaleType);
			setSurfaceLayout(view, MATCH_PARENT, MATCH_PARENT);
			return;
		}

		ViewGroup.LayoutParams lp = view.getVideoSurface().getLayoutParams();

		if ((lp.width == MATCH_PARENT) && (lp.height == MATCH_PARENT)) {
			player.setScale(0);
			player.setAspectRatio(null);
		}

		double dw = sw;
		double dh = sh;
		double ar;
		double vw;

		if (src.videoSarDen == src.videoSarNum) {
			vw = src.visibleVideoWidth;
			ar = (double) src.visibleVideoWidth / (double) src.visibleVideoHeight;
		} else {
			vw = src.visibleVideoWidth * ((double) src.videoSarNum / (double) src.videoSarDen);
			ar = vw / src.visibleVideoHeight;
		}

		double dar = dw / dh;

		switch (scaleType) {
			default:
			case SCALE_BEST:
				if (dar < ar) dh = dw / ar;
				else dw = dh * ar;
				break;
			case SCALE_FILL:
				if (dar >= ar) dh = dw / ar;
				else dw = dh * ar;
				break;
			case SCALE_ORIGINAL:
				dh = src.videoHeight;
				dw = vw;
				break;
			case SCALE_4_3:
				ar = 4.0 / 3.0;
				if (dar < ar) dh = dw / ar;
				else dw = dh * ar;
				break;
			case SCALE_16_9:
				ar = 16.0 / 9.0;
				if (dar < ar) dh = dw / ar;
				else dw = dh * ar;
				break;
		}

		sw = (int) Math.ceil(dw * src.videoWidth / src.visibleVideoWidth);
		sh = (int) Math.ceil(dh * src.videoHeight / src.visibleVideoHeight);
		setSurfaceLayout(view, sw, sh);
	}

	private void setPlayerLayout(int surfaceW, int surfaceH, int scaleType) {
		switch (scaleType) {
			case SCALE_BEST -> {
				player.setScale(0);
				player.setAspectRatio(null);
			}
			case SCALE_FILL -> {
				VideoTrack t = player.getCurrentVideoTrack();
				if (t == null) {
					player.setScale(0);
					player.setAspectRatio(null);
					break;
				}
				float videoW = t.width;
				float videoH = t.height;
				boolean swap = t.orientation == VideoTrack.Orientation.LeftBottom ||
						t.orientation == VideoTrack.Orientation.RightTop;
				if (swap) {
					float w = videoW;
					videoW = videoH;
					videoH = w;
				}
				if (t.sarNum != t.sarDen) videoW = videoW * t.sarNum / t.sarDen;
				float ar = videoW / videoH;
				float dar = (float) surfaceW / surfaceH;
				float scale;
				if (dar >= ar) scale = surfaceW / videoW;
				else scale = surfaceH / videoH;
				player.setScale(scale);
				player.setAspectRatio(null);
			}
			case SCALE_ORIGINAL -> {
				player.setScale(1);
				player.setAspectRatio(null);
			}
			case SCALE_4_3 -> {
				player.setScale(0);
				player.setAspectRatio("4:3");
			}
			case SCALE_16_9 -> {
				player.setScale(0);
				player.setAspectRatio("16:9");
			}
		}
	}

	private void setSurfaceLayout(VideoView view, int width, int height) {
		SurfaceView surface = view.getVideoSurface();
		ViewGroup.LayoutParams lp = surface.getLayoutParams();

		if ((lp.width != width) || (lp.height != height)) {
			lp.width = width;
			lp.height = height;
			surface.setLayoutParams(lp);
		}

		if ((surface = view.getSubtitleSurface()) != null) {
			lp = surface.getLayoutParams();

			if ((lp.width != width) || (lp.height != height)) {
				lp.width = width;
				lp.height = height;
				surface.setLayoutParams(lp);
			}
		}
	}

	@Override
	public void mute(Context ctx) {
		muted = true;
		player.setVolume(0);
	}

	@Override
	public void unmute(Context ctx) {
		muted = false;
		player.setVolume(100);
	}

	private static class Source implements Closeable {
		private static final Source NULL = new Source(null, null);
		private final PlayableItem item;
		ParcelFileDescriptor fd;

		Source(PlayableItem item, ParcelFileDescriptor fd) {
			this.item = item;
			this.fd = fd;
		}

		PlayableItem getItem() {
			return item;
		}

		long getDuration() {
			return 0;
		}

		boolean isSeekable() {
			return false;
		}

		void setDuration(long duration) {
		}

		int getVideoWidth() {
			return 0;
		}

		int getVideoHeight() {
			return 0;
		}

		@Override
		@CallSuper
		public void close() {
			if (fd != null) {
				IoUtils.close(fd);
				fd = null;
			}
		}

		@NonNull
		@Override
		public String toString() {
			return String.valueOf(getItem());
		}
	}

	private static class PendingSource extends Source {
		IMedia media;

		public PendingSource(PlayableItem item, IMedia media, ParcelFileDescriptor fd) {
			super(item, fd);
			this.media = media;
		}

		IMedia getMedia() {
			return media;
		}

		PreparedSource prepare() {
			PlayableItem pi = getItem();
			boolean seekable = pi.isSeekable();
			long dur = media.getDuration();

			if (dur == -1) {
				Long itemDur = getItem().getDuration().peek();
				if (itemDur != null) dur = itemDur;
			}

			if (pi.isVideo()) {
				return new VideoSource(pi, fd, dur, seekable);
			} else {
				return new PreparedSource(pi, fd, dur, seekable);
			}
		}

		public void close() {
			super.close();
			release();
		}

		void release() {
			if (media != null) {
				media.release();
				media = null;
			}
		}
	}

	private static class PreparedSource extends Source {
		private long duration;
		private final boolean seekable;

		PreparedSource(PlayableItem item, ParcelFileDescriptor fd, long duration, boolean seekable) {
			super(item, fd);
			this.duration = duration;
			this.seekable = seekable;
		}

		@Override
		long getDuration() {
			return duration;
		}

		@Override
		public boolean isSeekable() {
			return seekable;
		}

		@Override
		void setDuration(long duration) {
			this.duration = duration;
		}
	}

	private static final class VideoSource extends PreparedSource {
		int videoWidth;
		int videoHeight;
		int visibleVideoWidth;
		int visibleVideoHeight;
		int videoSarNum;
		int videoSarDen;

		VideoSource(PlayableItem item, ParcelFileDescriptor fd, long duration, boolean seekable) {
			super(item, fd, duration, seekable);
		}

		@Override
		int getVideoWidth() {
			return videoWidth;
		}

		@Override
		int getVideoHeight() {
			return videoHeight;
		}
	}
}
