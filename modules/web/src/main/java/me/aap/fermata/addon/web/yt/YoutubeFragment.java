package me.aap.fermata.addon.web.yt;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.Keep;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import me.aap.fermata.addon.AddonManager;
import me.aap.fermata.addon.web.FermataChromeClient;
import me.aap.fermata.addon.web.FermataWebView;
import me.aap.fermata.addon.web.R;
import me.aap.fermata.addon.web.WebBrowserAddon;
import me.aap.fermata.addon.web.WebBrowserFragment;
import me.aap.fermata.media.engine.MediaEngine;
import me.aap.fermata.media.lib.MediaLib;
import me.aap.fermata.media.service.FermataServiceUiBinder;
import me.aap.fermata.media.service.MediaSessionCallback;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.view.VideoView;
import me.aap.utils.function.LongSupplier;
import me.aap.utils.pref.PreferenceStore;
import me.aap.utils.pref.PreferenceStore.Pref;
import me.aap.utils.pref.SharedPreferenceStore;
import me.aap.utils.ui.view.ToolBarView;

/**
 * @author Andrey Pavlenko
 */
@Keep
@SuppressWarnings("unused")
public class YoutubeFragment extends WebBrowserFragment implements FermataServiceUiBinder.Listener {
	private static final String DEFAULT_URL = "https://m.youtube.com";
	private static final Set<String> DEFAULT_URLS = new HashSet<>(Arrays.asList(DEFAULT_URL, DEFAULT_URL + '/'));
	private static final Pref<LongSupplier> RESUME_POS = Pref.l("YT_RESUME_POS", 0L);
	private boolean playOnResume;

	@Override
	public int getFragmentId() {
		return me.aap.fermata.R.id.youtube_fragment;
	}

	@Nullable
	@Override
	public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
		return inflater.inflate(R.layout.youtube, container, false);
	}

	@Override
	public void onViewCreated(@NonNull View view, @Nullable Bundle state) {
		YoutubeAddon addon = AddonManager.get().getAddon(YoutubeAddon.class);
		if (addon == null) return;
		me.aap.fermata.ui.view.YoldaSafe.cover(view);

		String url;
		boolean pause;

		if (state != null) {
			url = state.getString("url", DEFAULT_URL);
			pause = state.getBoolean("pause", false);
		} else {
			url = DEFAULT_URL;
			pause = false;
		}

		MainActivityDelegate.getActivityDelegate(view.getContext()).onSuccess(a -> {
			// Önce bu sayfanın kendi görünümü: etkinlikte aransa Pano'ya taşınıp kalmış eski (ölü) sayfa bulunabiliyordu,
			// yeni sayfa hiç kurulmadan kalıyor, müzik komutları boş dönüyordu (emülatör testi, 18 Ara)
			YoutubeWebView ownWeb = view.findViewById(R.id.ytWebView);
			VideoView ownVideo = view.findViewById(R.id.ytVideoView);
			YoutubeWebView webView = (ownWeb != null) ? ownWeb : a.findViewById(R.id.ytWebView);
			VideoView videoView = (ownVideo != null) ? ownVideo : a.findViewById(R.id.ytVideoView);
			YoutubeWebClient webClient = new YoutubeWebClient();
			YoutubeChromeClient chromeClient = new YoutubeChromeClient(webView, videoView);
			webView.init(addon, webClient, chromeClient);
			tubeHost = new TubeHost(webView, videoView, chromeClient);
			me.aap.fermata.ui.view.YoldaTubeInline.host = tubeHost;
			registerListeners(a);
			PreferenceStore ps = addon.getPreferenceStore();
			long pos = ps.getLongPref(RESUME_POS);
			ps.removePref(RESUME_POS);
			YoutubeWebView.Video video = (state != null) ? new YoutubeWebView.Video(url, pos, !pause) :
					a.isCarActivity() ? YoutubeWebView.takeOverVideo(a.getMediaSessionCallback(), webView) :
							null;
			webView.loadUrl(DEFAULT_URL);
			if ((video != null) && !DEFAULT_URL.equals(video.url())) a.post(() -> webView.reopen(video));
		});
	}

	@Override
	public void onSaveInstanceState(@NonNull Bundle state) {
		super.onSaveInstanceState(state);
		String url = getUrl();
		if (url != null) state.putString("url", url);
		WebBrowserAddon addon = getAddon();
		if (addon == null) return;
		MainActivityDelegate a = MainActivityDelegate.getActivityDelegate(getContext()).peek();
		if (a == null) return;

		SharedPreferenceStore ps = addon.getPreferenceStore();
		MediaSessionCallback cb = a.getMediaSessionCallback();
		MediaEngine eng = cb.getEngine();

		if (eng instanceof YoutubeMediaEngine) {
			state.putBoolean("pause", !cb.isPlaying());
			eng.getPosition().onSuccess(pos -> ps.applyLongPref(RESUME_POS, pos));
		} else {
			ps.removePref(RESUME_POS);
		}
	}

	/**
	 * Bu sayfanın kendi web görünümü (küçük ekrana taşınmış olsa da), çalan motor onu kullanmıyorsa yok edilir. Çalan
	 * görünüm bırakılmaz: müzik sürsün; motor değişince o da bırakılır.
	 */
	private void releaseOwnWeb(MainActivityDelegate a, @Nullable TubeHost host) {
		try {
			View root = getView();
			YoutubeWebView w = (root != null) ? root.findViewById(R.id.ytWebView) : null;
			// küçük ekrana (Pano / bekleme saati) taşınmışsa sayfanın ağacında yok: önceden bulunamayıp hiç bırakılmıyordu
			if ((w == null) && (host != null) && (host.web instanceof YoutubeWebView yw)) w = yw;
			if (w == null) return;
			MediaEngine eng = a.getMediaSessionCallback().getEngine();
			if ((eng instanceof YoutubeMediaEngine ye) && (ye.getWebView() == w)) {
				w.yoldaOrphan = true;
				return;
			}
			if (host != null) host.restore();
			w.yoldaDestroy("sayfa kapandı");
		} catch (Throwable ex) {
			me.aap.utils.log.Log.e(ex, "YouTube sayfa görünümü bırakılamadı");
		}
	}

	@Override
	protected boolean releaseWebOnDestroy() {
		return false;
	}

	@Override
	public void onDestroyView() {
		// bu sayfanın görüntü köprüsü artık geçersiz: eski (ölü) web görünümü kullanılmasın
		if (me.aap.fermata.ui.view.YoldaTubeInline.host == tubeHost) me.aap.fermata.ui.view.YoldaTubeInline.host = null;
		TubeHost host = tubeHost;
		tubeHost = null;
		MainActivityDelegate a = MainActivityDelegate.get(requireContext());
		unregisterListeners(a);
		releaseOwnWeb(a, host);
		super.onDestroyView();
	}

	@Override
	protected void registerListeners(MainActivityDelegate a) {
		super.registerListeners(a);
		a.getMediaServiceBinder().addBroadcastListener(this);
	}

	protected void unregisterListeners(MainActivityDelegate a) {
		super.unregisterListeners(a);
		a.getMediaServiceBinder().removeBroadcastListener(this);
	}

	@Override
	public void onPause() {
		if ((getAddon() instanceof YoutubeAddon addon) && addon.pauseOnLeave()) {
			MainActivityDelegate.getActivityDelegate(getContext()).onSuccess(a -> {
				FermataServiceUiBinder b = a.getMediaServiceBinder();
				if (YoutubeMediaEngine.isYoutubeItem(b.getCurrentItem()) && b.isPlaying()) {
					b.getMediaSessionCallback().onPause();
					playOnResume = true;
				} else {
					playOnResume = false;
				}
			});
		}
		super.onPause();
	}

	@Override
	public void onHiddenChanged(boolean hidden) {
		YoutubeWebView yw = getWebView();
		if (yw != null) yw.yoldaMoving();
		if (!hidden) me.aap.fermata.ui.view.YoldaTubeInline.restore(); // Pano'ya taşınan görüntü geri gelsin
		super.onHiddenChanged(hidden);
		if (!hidden) settle();
	}

	/**
	 * Sayfa ekrana gelince video ile uygulamanın tam ekran kipi aynı durumda olsun. Ana sayfa küçük ekranı açarken
	 * uygulamanın kipini kapatıyor, sayfa kendini hâlâ tam ekranda sanıyordu: küçük ekrana dokunup dönünce ‹, ✕ ve
	 * kalite düğmeleri yok, dokunma boşa, "tam ekran" bir şey yapmıyordu (kullanıcı 28 Ara).
	 */
	private void settle() {
		TubeHost h = tubeHost;
		View v = getView();
		if ((h == null) || (v == null)) return;
		v.post(() -> {
			if ((tubeHost != h) || !isAdded() || isHidden() || (h.moved != null)) return;
			MainActivityDelegate a = MainActivityDelegate.getActivityDelegate(getContext()).peek();
			if (a == null) return;
			if (h.chrome.isFullScreen() && !a.isVideoMode()) {
				if (h.chrome.canEnterFullScreen()) {
					me.aap.fermata.ui.fragment.YoldaLog.add("YouTube: video tam ekranda sürüyor, düğmeleri geri geldi");
					h.chrome.setFullScreen(a, true);
				} else { // bu arada başka bir şey çalmaya başladı: sayfa görünümü
					me.aap.fermata.ui.fragment.YoldaLog.add("YouTube: yarım kalan tam ekran kapatıldı");
					h.chrome.exitFullScreen();
				}
			}
			if (h.chrome.isFullScreen()) me.aap.fermata.ui.view.YoldaAmbient.poke(a); // küçük ekrandan döndü: kenar ışığı yine yansın
			if (h.layers()) me.aap.fermata.ui.fragment.YoldaLog.add("YouTube: sayfanın üstünde kalan boş görüntü katmanı kaldırıldı");
		});
	}

	/**
	 * Pano'daki video alanı: görüntünün çizildiği görünüm (tam ekranda video yüzeyi, yoksa sayfa) geçici olarak
	 * oraya taşınır; YouTube ekranı açılınca yerine döner. Ses ve oynatma kesilmez.
	 */
	private static final class TubeHost implements me.aap.fermata.ui.view.YoldaTubeInline.Host {
		private final View web, video;
		private final YoutubeChromeClient chrome;
		@Nullable
		private View moved;
		@Nullable
		private ViewGroup origParent;
		private int origIndex;
		@Nullable
		private ViewGroup.LayoutParams origLp;

		TubeHost(View web, View video, YoutubeChromeClient chrome) {
			this.web = web;
			this.video = video;
			this.chrome = chrome;
		}

		@Override
		public boolean moveTo(ViewGroup target) {
			View v = chrome.isFullScreen() ? video : web;
			if ((moved == v) && (v.getParent() == target)) return true;
			restore();
			if (!(v.getParent() instanceof ViewGroup p)) return false;
			if (web instanceof YoutubeWebView yw) yw.yoldaMoving();
			origParent = p;
			origIndex = p.indexOfChild(v);
			origLp = v.getLayoutParams();
			if (!me.aap.fermata.ui.view.YoldaPerch.move(v, target, 0, new android.widget.FrameLayout.LayoutParams(-1, -1)))
				me.aap.fermata.ui.fragment.YoldaLog.add("YouTube: görüntü küçük ekrana pencereden ayrılarak geçti");
			v.setVisibility(View.VISIBLE);
			moved = v;
			if ((v == web) && (web instanceof YoutubeWebView yw)) yw.yoldaSmall(true);
			// Pano / deste yeniden kurulunca küçük ekran kaldırılıyor: taşınan sayfa onunla birlikte ekrandan
			// düşüyor, müzik sayfayı bulamayıp "sayfa kapanmış" sanıyor ve şarkı kesiliyordu (emülatör testi, 13 Ara).
			// Küçük ekran kalkınca sayfa kendi yerine döner.
			target.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
				@Override
				public void onViewAttachedToWindow(@NonNull View t) {
				}

				@Override
				public void onViewDetachedFromWindow(@NonNull View t) {
					t.removeOnAttachStateChangeListener(this);
					new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
						if ((moved == v) && (v.getParent() == t) && !t.isAttachedToWindow()) restore();
					});
				}
			});
			// pencereden ayrılıp yeniden bağlanan sayfa duraklatılmış olabilir: çizim ve zamanlayıcılar sürsün
			if (web instanceof android.webkit.WebView wv) {
				wv.onResume();
				wv.resumeTimers();
			}
			return true;
		}

		@Nullable
		@Override
		public View page() {
			return web;
		}

		/** Oynayan videonun küçük bir karesi: "en x boy:RRGGBB…"; okunamıyorsa boş. YouTube'un kendi kenar ışığı da böyle alır. */
		private static final String GRAB_JS = """
				(function(w, h) {
				  try {
				    var l = [].slice.call(document.querySelectorAll('video')).filter(function(v) { return v.videoWidth; });
				    var v = l.filter(function(x) { return !x.paused && !x.ended; })[0] || l[0];
				    if (!v) return '';
				    if (!window.__ykX) {
				      var c = document.createElement('canvas'); c.width = w; c.height = h;
				      window.__ykX = c.getContext('2d', {willReadFrequently: true});
				    }
				    window.__ykX.drawImage(v, 0, 0, w, h);
				    var d = window.__ykX.getImageData(0, 0, w, h).data, s = v.videoWidth + 'x' + v.videoHeight + ':';
				    for (var i = 0; i < d.length; i += 4) s += (16777216 + (d[i] << 16) + (d[i + 1] << 8) + d[i + 2]).toString(16).slice(1);
				    return s;
				  } catch (e) { return ''; }
				})""";

		@Override
		public boolean grab(int w, int h, java.util.function.Consumer<String> to) {
			if (!(web instanceof YoutubeWebView yw) || yw.yoldaIsDestroyed()) return false;
			yw.evaluateJavascript(GRAB_JS + '(' + w + ',' + h + ')', s -> to.accept((s == null) ? "" : s.replace("\"", "")));
			return true;
		}

		@Override
		public void restore() {
			View v = moved;
			ViewGroup p = origParent;
			moved = null;
			origParent = null;
			if ((v == null) || (p == null)) return;
			if (web instanceof YoutubeWebView yw) {
				yw.yoldaMoving();
				yw.yoldaSmall(false);
			}
			me.aap.fermata.ui.view.YoldaPerch.move(v, p, origIndex, origLp);
			layers();
		}

		/**
		 * Sayfada hangi katman görünür: tam ekranda video yüzeyi, değilse sayfa. Görüntü küçük ekrandayken tam ekran
		 * bitebiliyor; yüzey eski hâliyle görünür dönünce boş ve saydam kalıyor, sayfanın üstünde bütün dokunuşları
		 * yutuyordu (kullanıcı 28 Ara: YouTube'da hiçbir yere tıklanmıyor).
		 *
		 * @return düzeltme gerektiyse true
		 */
		boolean layers() {
			boolean full = chrome.isFullScreen();
			int vv = full ? View.VISIBLE : View.GONE, wv = full ? View.GONE : View.VISIBLE;
			boolean fixed = false;
			if ((moved != video) && (video.getVisibility() != vv)) {
				video.setVisibility(vv);
				fixed = true;
			}
			if ((moved != web) && (web.getVisibility() != wv)) {
				web.setVisibility(wv);
				fixed = true;
			}
			return fixed;
		}
	}

	@Override
	public void onResume() {
		super.onResume();
		if (!isHidden()) settle();
		if (!playOnResume) return;
		playOnResume = false;
		MainActivityDelegate.getActivityDelegate(getContext()).onSuccess(a -> {
			FermataServiceUiBinder b = a.getMediaServiceBinder();
			if (YoutubeMediaEngine.isYoutubeItem(b.getCurrentItem())) {
				b.getMediaSessionCallback().onPlay();
			}
		});
	}

	public void loadUrl(String url) {
		FermataWebView v = getWebView();
		if (v == null) return;
		v.onResume(); // arkadaki (gizli) sayfa duraklatılmış olabilir: yüklenip çalabilsin
		v.loadUrl(url);
	}

	/** Bu sayfanın videosu / şarkısı çalıyorken ekran gizlense de sayfa duraklatılmaz (ses sürer). */
	@Override
	protected boolean keepRunningWhenHidden() {
		try {
			MainActivityDelegate a = MainActivityDelegate.get(requireContext());
			var cb = a.getMediaSessionCallback();
			// Yolda Müzik bu sayfada çalıyor / çalmak üzere (sayfa arkada kurulurken de duraklatılmasın)
			if (me.aap.fermata.ui.fragment.MusicFragment.playingViaYoutube()) return true;
			return (cb.getEngine() instanceof YoutubeMediaEngine eng) && (eng.getWebView() == getWebView()) && cb.isPlaying();
		} catch (Throwable ex) {
			return false;
		}
	}

	/** Yolda: videoyu açar ve oynamaya başlayınca doğrudan tam ekrana geçer (sayfa görünümü değil). */
	public void loadVideo(String url) {
		YoutubeWebView v = getWebView();
		if (v == null) return;
		me.aap.fermata.ui.fragment.MusicFragment.releaseYoutube(); // video açıldı: Yolda Müzik bu sayfayı bırakır
		v.fullOnPlay = true;
		v.loadUrl(url);
	}

	/** Testler için: video tam ekranda mı. */
	public boolean isVideoFullScreen() {
		YoutubeWebView v = getWebView();
		FermataChromeClient c = (v != null) ? v.getWebChromeClient() : null;
		return (c != null) && c.isFullScreen();
	}

	@Override
	public void onPlayableChanged(MediaLib.PlayableItem oldItem, MediaLib.PlayableItem newItem) {
		if (isHidden()) return;

		if (YoutubeMediaEngine.isYoutubeItem(newItem)) {
			FermataWebView v = getWebView();
			MainActivityDelegate a = MainActivityDelegate.get(getContext());
			if (v == null) return;

			FermataChromeClient chrome = v.getWebChromeClient();
			if (chrome == null) return;

			// Only while on screen: off screen, full screen would hide the page and pause the video
			if (isResumed() && !DEFAULT_URLS.contains(getUrl())) chrome.enterFullScreen();
			if (chrome.isFullScreen()) settle(); // zaten tam ekran: uygulamanın kipi de öyle kalsın
		} else if (YoutubeMediaEngine.isYoutubeItem(oldItem)) {
			FermataWebView v = getWebView();
			if (v == null) return;
			FermataChromeClient chrome = v.getWebChromeClient();
			if (chrome != null) chrome.exitFullScreen();
		}
	}

	@Override
	public ToolBarView.Mediator getToolBarMediator() {
		return ToolBarView.Mediator.Invisible.instance;
	}

	@Override
	public boolean canScrollUp() {
		FermataWebView v = getWebView();
		if (v == null) return false;
		FermataChromeClient chrome = v.getWebChromeClient();
		return (chrome != null) && (chrome.isFullScreen() || (v.getScrollY() > 0));
	}

	@Nullable
	protected WebBrowserAddon getAddon() {
		return AddonManager.get().getAddon(YoutubeAddon.class);
	}

	/** Pano'ya taşınabilen görüntünün sahibi (bu sayfanın web görünümünü tutar). */
	@Nullable
	private TubeHost tubeHost;

	@Nullable
	protected YoutubeWebView getWebView() {
		View v = getView();
		YoutubeWebView w = (v != null) ? v.findViewById(R.id.ytWebView) : null;
		// görüntü Pano'daki küçük ekrana taşındıysa sayfanın görünüm ağacında değil: yine de aynı web görünümü
		if ((w == null) && (v != null) && (tubeHost != null) && (tubeHost.web instanceof YoutubeWebView yw)
				&& yw.isAttachedToWindow()) return yw;
		return w;
	}

	protected boolean isDesktopVersionSupported() {
		return false;
	}

	@Override
	protected String getSearchUrl() {
		return "https://www.youtube.com/results?search_query=";
	}
}
