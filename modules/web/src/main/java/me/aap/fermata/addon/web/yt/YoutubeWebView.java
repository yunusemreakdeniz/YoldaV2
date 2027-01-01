package me.aap.fermata.addon.web.yt;

import static me.aap.fermata.addon.web.yt.YoutubeJsInterface.JS_ERR;
import static me.aap.fermata.addon.web.yt.YoutubeJsInterface.JS_EVENT;
import static me.aap.fermata.addon.web.yt.YoutubeJsInterface.JS_FULL_SCREEN;
import static me.aap.fermata.addon.web.yt.YoutubeJsInterface.JS_VIDEO_ENDED;
import static me.aap.fermata.addon.web.yt.YoutubeJsInterface.JS_VIDEO_FOUND;
import static me.aap.fermata.addon.web.yt.YoutubeJsInterface.JS_VIDEO_PAUSED;
import static me.aap.fermata.addon.web.yt.YoutubeJsInterface.JS_VIDEO_PLAYING;
import static me.aap.fermata.addon.web.yt.YoutubeJsInterface.JS_VIDEO_QUALITIES;

import android.content.Context;
import android.net.Uri;
import android.os.SystemClock;
import android.support.v4.media.session.PlaybackStateCompat;
import android.util.AttributeSet;
import android.webkit.CookieManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.json.JSONException;
import org.json.JSONTokener;

import java.util.List;

import me.aap.fermata.BuildConfig;
import me.aap.fermata.addon.web.FermataChromeClient;
import me.aap.fermata.addon.web.FermataJsInterface;
import me.aap.fermata.addon.web.FermataWebView;
import me.aap.fermata.media.service.MediaSessionCallback;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.utils.async.FutureSupplier;
import me.aap.utils.async.Promise;
import me.aap.utils.log.Log;
import me.aap.utils.pref.PreferenceStore;

/**
 * @author Andrey Pavlenko
 */
public class YoutubeWebView extends FermataWebView {
	private boolean yoldaDestroyed;
	/** Sayfası kapandı ama o an çalıyordu: motor değişince bırakılacak. */
	boolean yoldaOrphan;

	/**
	 * Sayfası kapanan web görünümünü yok eder (bir kez). Hiç destroy() edilmiyordu: müzik kurtarma / araç bağlanması /
	 * ekran yeniden kurulumu her seferinde yeni görünüm açıyor, eskileri yerel bellekte kalıyordu; telefonda uygulama
	 * 560 MB'ta "bellek yetmedi" ile kapatıldı (araç günlüğü 22 Ara 23:38).
	 */
	public void yoldaDestroy(String why) {
		if (yoldaDestroyed) return;
		yoldaDestroyed = true;
		try {
			stopLoading();
			loadUrl("about:blank");
			if (getParent() instanceof android.view.ViewGroup g) g.removeView(this);
			destroy();
			me.aap.fermata.ui.fragment.YoldaLog.add("YouTube: eski sayfa görünümü bırakıldı (" + why + ")");
		} catch (Throwable ex) {
			Log.e(ex, "Web görünümü bırakılamadı");
		}
	}

	/** Sayfaya son dokunuş: hemen ardından gelen duraklatma kullanıcınındır. */
	long touchedAt;

	/** Sayfa ekran değiştirmek üzere: oynayan video sürsün. */
	void yoldaMoving() {
		if (js == null) return;
		evaluateJavascript("window.__ykHold = Date.now() + 8000;", null);
		js.engine().moving(touchedAt);
	}

	/** Oynatılacak video: en son oynayan, yoksa kaynağı olan ilk video (sayfada birden çok video olabiliyor). */
	private static final String PICK_JS = "(function() {" +
			"var l = [].slice.call(document.querySelectorAll('video')), w = window.__ykV;" +
			"return (w && (l.indexOf(w) >= 0)) ? w : (l.filter(function(x) { return x.currentSrc; })[0] || l[0]); })()";

	/** Kendiliğinden duran videoyu sürdürür; oynatıcının kendi komutu da verilir. Reddedilirse nedeni {@link #yoldaWhy}'de. */
	void yoldaResume() {
		evaluateJavascript("(function() { var v = " + PICK_JS + "; if (!v) return;" +
				"window.__ykErr = '';" +
				"try { var p = document.querySelector('#movie_player'); if (p && p.contains(v) && p.playVideo) p.playVideo(); } catch (e) {}" +
				"var r = v.play(); if (r && r.catch) r.catch(function(e) { window.__ykErr = e.name + ' ' + e.message; }); })();", null);
	}

	/** Tarayıcı motoru sayfayı gizli sanıyorsa yeniden değerlendirsin: gizli sayfada video oynatılmaz. */
	void yoldaNudge() {
		onPause();
		onResume();
		resumeTimers();
	}

	/** Video hiçbir yolla sürmüyorsa sayfası kaldığı saniyeden yeniden açılır. Video sayfası değilse false. */
	boolean yoldaReload(long pos) {
		String u = getUrl();
		if (!isVideoUrl(u) || u.contains("music.youtube.com")) return false;
		onResume();
		reopen(new Video(u, pos, true));
		return true;
	}

	/** Video neden sürmedi: sayfa gizli mi, video hazır mı, tarayıcının ret nedeni (tanı günlüğüne; adres yazılmaz). */
	void yoldaWhy(java.util.function.Consumer<String> to) {
		evaluateJavascript("(function() { var v = " + PICK_JS + ";" +
				"return (document.hidden ? 'sayfa gizli' : 'sayfa görünür') + (document.fullscreenElement ? ', tam ekran' : '') +" +
				"', video ' + document.querySelectorAll('video').length + (v ? (', hazır ' + v.readyState + ', ağ ' + v.networkState) : '') +" +
				"(window.__ykErr ? (', ' + String(window.__ykErr).replace(/https?:\\S+/g, '').slice(0, 160)) : ''); })()",
				s -> to.accept(String.valueOf(s).replace("\"", "")));
	}

	private boolean small;

	/**
	 * Ana sayfadaki küçük ekranda sayfanın başlığı ve "Uygulamayı Aç" düğmesi değil yalnız video görünür (araç fotoğrafı
	 * 28 Ara). Sayfanın düzenine dokunulmaz: öteki her şey görünmez, video görünen alanı doldurur; geri dönünce kalkar.
	 */
	void yoldaSmall(boolean on) {
		if (!on && !small) return;
		small = on;
		String u = getUrl();
		if (on && (!isVideoUrl(u) || u.contains("music.youtube.com"))) return;
		evaluateJavascript("(" + SMALL_JS + ")(" + on + ");", null);
	}

	private static final String SMALL_JS = """
			function(on) {
			  var d = document.documentElement;
			  function clear() {
			    document.querySelectorAll('[data-yk]').forEach(function(e) { e.removeAttribute('data-yk'); });
			  }
			  function mark() {
			    var l = [].slice.call(document.querySelectorAll('video')).filter(function(v) { return v.currentSrc; });
			    var v = l.filter(function(x) { return !x.paused && !x.ended; })[0] || l[0];
			    if (!v) clear();
			    else if (v.getAttribute('data-yk') !== 'v') {
			      clear();
			      v.setAttribute('data-yk', 'v');
			      for (var p = v.parentElement; p && (p !== d); p = p.parentElement) p.setAttribute('data-yk', 'p');
			    }
			    d.classList.toggle('yk', !!v);
			  }
			  clearInterval(window.__ykT);
			  if (!on) {
			    clear();
			    d.classList.remove('yk');
			    return;
			  }
			  if (!document.getElementById('yk-css')) {
			    var s = document.createElement('style');
			    s.id = 'yk-css';
			    s.textContent = 'html.yk,html.yk body{background:#000!important;overflow:hidden!important}' +
			      'html.yk body *{visibility:hidden!important}' +
			      'html.yk [data-yk=p]{transform:none!important;filter:none!important;contain:none!important;perspective:none!important;' +
			      'will-change:auto!important;clip-path:none!important;opacity:1!important;backdrop-filter:none!important}' +
			      'html.yk video[data-yk=v]{visibility:visible!important;position:fixed!important;left:0!important;top:0!important;' +
			      'width:100vw!important;height:100vh!important;max-width:none!important;max-height:none!important;margin:0!important;' +
			      'transform:none!important;object-fit:contain!important;opacity:1!important;z-index:2147483647!important}';
			    (document.head || d).appendChild(s);
			  }
			  mark();
			  window.__ykT = setInterval(mark, 1000);
			}""";

	public boolean yoldaIsDestroyed() {
		return yoldaDestroyed;
	}

	private static final String CLEAR_HIGHEST_VIDEO_QUALITY_JS =
			"function clearFermataQ() {\n" +
					"  if (!window.__fermataQ) return;\n" +
					"  if (window.__fermataQ.timeout) clearTimeout(window.__fermataQ.timeout);\n" +
					"  if (window.__fermataQ.player && window.__fermataQ.handler) {\n" +
					"    try { window.__fermataQ.player.removeEventListener('onStateChange', window.__fermataQ.handler); } catch(e) {}\n" +
					"  }\n" +
					"  window.__fermataQ = null;\n" +
					"}\n";
	private YoutubeJsInterface js;
	// Reported by the page: the bare video, which has no YouTube controls, is what's in full screen
	boolean videoFullScreen;
	/** Yolda: bu sayfadaki video oynamaya başlayınca tam ekrana geçilsin (Yolda'nın YouTube ekranından açıldı). */
	boolean fullOnPlay;

	/** Video oynamaya başladı: istendiyse bir kez tam ekrana geç. */
	void maybeFullScreen() {
		if (!fullOnPlay || !isVideoUrl(getUrl())) return;
		fullOnPlay = false;
		FermataChromeClient c = getWebChromeClient();
		if ((c == null) || c.isFullScreen()) return;
		me.aap.fermata.ui.fragment.YoldaLog.add("YouTube: video tam ekran açılıyor");
		c.enterFullScreen();
	}
	// The video of a page that went with its screen, for the next car screen to open again
	private static Video closedVideo;
	// The video this page is reopening, set as it was once it starts playing
	@Nullable
	private Video reopening;

	// left: when it stopped playing, as SystemClock.elapsedRealtime(), or now if it's playing
	record Video(String url, long position, boolean playing, long left) {
		Video(String url, long position, boolean playing) {
			this(url, position, playing, SystemClock.elapsedRealtime());
		}
	}

	public YoutubeWebView(Context context) {
		super(context);
	}

	public YoutubeWebView(Context context, AttributeSet attrs) {
		super(context, attrs);
	}

	public YoutubeWebView(Context context, AttributeSet attrs, int defStyle) {
		super(context, attrs, defStyle);
	}

	@Override
	protected FermataJsInterface createJsInterface() {
		MainActivityDelegate a = MainActivityDelegate.get(getContext());
		return js = new YoutubeJsInterface(this, new YoutubeMediaEngine(this, a));
	}

	@Override
	public YoutubeAddon getAddon() {
		return (YoutubeAddon) super.getAddon();
	}

	@Override
	public void onPreferenceChanged(PreferenceStore store, List<PreferenceStore.Pref<?>> prefs) {
		super.onPreferenceChanged(store, prefs);

		if (getAddon().autoHighestQualityChanged(prefs)) {
			if (getAddon().autoHighestQuality()) setHighestVideoQuality();
			else clearHighestVideoQuality();
		}

		if (YoutubeSponsorBlock.isPreferenceChanged(prefs)) injectSponsorBlock();
	}

	@Override
	public void loadUrl(@NonNull String url) {
		Log.d("Loading URL: " + url);
		super.loadUrl(url);
	}

	/**
	 * YouTube sayfası ekran dışındayken de (ana ekran, arka plan, başka bölüm) görünür sayılır: aksi halde WebView
	 * sayfayı gizli bildirir ve video durur. Oynatmayı yalnız kullanıcı (ya da ayar) durdurur.
	 */
	@Override
	protected void onWindowVisibilityChanged(int visibility) {
		super.onWindowVisibilityChanged(android.view.View.VISIBLE);
	}

	@Override
	protected void onVisibilityChanged(@NonNull android.view.View changedView, int visibility) {
		super.onVisibilityChanged(changedView, android.view.View.VISIBLE);
	}

	@Override
	public void goBack() {
		MediaSessionCallback cb = MainActivityDelegate.get(getContext()).getMediaSessionCallback();
		if (cb.getEngine() instanceof YoutubeMediaEngine) cb.onStop();
		super.goBack();
	}

	@Override
	public void onActivityEvent(MainActivityDelegate a, long e) {
		// The page is gone with its activity (e.g. Fermata Auto exited from Android Auto), and nothing
		// can continue its playback. Switching to another section only detaches it until it's shown again.
		if ((e == ACTIVITY_DESTROY) && (js != null)) {
			// Only a car screen's video: a phone screen restores its own from its saved state.
			// Its playback stops here, so it reopens paused rather than start playing out of the blue.
			Video v = a.isCarActivity() ? getVideo(a.getMediaSessionCallback()) : null;
			if (v != null) closedVideo = new Video(v.url(), v.position(), false, v.left());
			js.pageRemoved();
		}
		super.onActivityEvent(a, e);
	}

	/**
	 * A car screen has no saved state to restore its page from, as a phone screen does. When a new one
	 * opens, take over the video of the previous one: its page may still be there, as a car that's
	 * switched off doesn't always close it, or it may be gone with its video, which then reopens paused.
	 * Only if it was left within the minutes set in the settings.
	 */
	@Nullable
	static Video takeOverVideo(MediaSessionCallback cb, YoutubeWebView page) {
		Video v;

		if ((cb.getEngine() instanceof YoutubeMediaEngine eng) && (eng.getWebView() != page)) {
			v = eng.getWebView().getVideo(cb);
			if (v == null) return null;
			closedVideo = null;
			cb.onStop();
		} else {
			v = closedVideo;
			closedVideo = null;
			if (v == null) return null;
		}

		// Only a video left recently: an older one would be unexpected, and the car screen opens on
		// YouTube's home instead
		long limit = page.getAddon().reopenVideoMinutes() * 60000L;
		return ((limit > 0) && (SystemClock.elapsedRealtime() - v.left() <= limit)) ? v : null;
	}

	// The video playing or paused on this page
	@Nullable
	private Video getVideo(MediaSessionCallback cb) {
		if (!(cb.getEngine() instanceof YoutubeMediaEngine eng) || (eng.getWebView() != this)) return null;
		String url = getUrl();
		if (!isVideoUrl(url)) return null;
		PlaybackStateCompat st = cb.getPlaybackState();
		int state = st.getState();
		boolean playing = (state == PlaybackStateCompat.STATE_PLAYING);
		if (!playing && (state != PlaybackStateCompat.STATE_PAUSED)) return null;
		long now = SystemClock.elapsedRealtime();
		long pos = st.getPosition();
		if (!playing) return new Video(url, pos, false, st.getLastPositionUpdateTime());
		pos += (long) ((now - st.getLastPositionUpdateTime()) * st.getPlaybackSpeed());
		return new Video(url, pos, true, now);
	}

	/**
	 * Open a video at its position, playing or paused. It's set as it was when it starts playing rather
	 * than after a delay, as the page may take a while to load, e.g. in a car that's just been started.
	 */
	void reopen(Video v) {
		String url = v.url();
		if (isVideoUrl(url)) {
			reopening = v;
			url = withStartTime(url, v.position());
		}
		loadUrl(url);
	}

	// Called when this page's video starts playing
	void videoPlaying() {
		Video v = reopening;
		if (v == null) return;
		reopening = null;
		// Pausing from the page, its pause event then updates the session as any other pause does.
		// YouTube may also start a video that the page opens by itself muted: unmute it, or it would
		// play muted, without taking the audio focus, as soon as it's resumed.
		loadUrl("javascript:var v = document.querySelector('video');\n" +
				(v.playing() ? "" : "if (v != null) v.pause();\n") +
				"var p = document.getElementById('movie_player');\n" +
				"if ((p != null) && p.unMute) p.unMute();\n" +
				"if (v != null) v.muted = false;");
	}

	// YouTube's start time parameter, rather than seeking once it plays, which could hit an ad
	private static String withStartTime(String url, long pos) {
		Uri u = Uri.parse(url);
		if ((pos < 1000L) || !"/watch".equals(u.getPath())) return url;
		Uri.Builder b = u.buildUpon().clearQuery();
		for (String name : u.getQueryParameterNames()) {
			if (name.equals("t")) continue;
			for (String value : u.getQueryParameters(name)) b.appendQueryParameter(name, value);
		}
		return b.appendQueryParameter("t", (pos / 1000L) + "s").build().toString();
	}

	private static String videoId(String url) {
		Uri u = Uri.parse(url);
		String id = "/watch".equals(u.getPath()) ? u.getQueryParameter("v") : u.getPath();
		return (id == null) ? "" : id;
	}

	// The same pages as isPreview() in attachListeners(): keep the two in sync
	private me.aap.fermata.ui.view.YoldaSwipe swipe;

	/**
	 * Yolda: video sayfasında oynatıcının üzerinde sola / sağa kaydır → sonraki / önceki video (sayfanın geri
	 * kalanındaki kaydırmalar sayfaya kalır).
	 */
	@Override
	public boolean dispatchTouchEvent(android.view.MotionEvent e) {
		touchedAt = SystemClock.elapsedRealtime();
		FermataChromeClient c = getWebChromeClient();
		if (((c == null) || !c.isFullScreen()) && isVideoUrl(getUrl())) {
			if (swipe == null) swipe = new me.aap.fermata.ui.view.YoldaSwipe(getContext());
			float player = getWidth() * 9f / 16f + 24 * getResources().getDisplayMetrics().density;
			if ((e.getActionMasked() == android.view.MotionEvent.ACTION_DOWN) && (e.getY() > player)) {
				swipe.feed(e);
				swipe.cancel();
			} else {
				int dir = swipe.feed(e);
				if (dir != 0) yoldaSwipe(dir, (getParent() instanceof android.view.ViewGroup g) ? g : null);
			}
		}
		return super.dispatchTouchEvent(e);
	}

	/** Kaydırmayla önceki / sonraki: yalnız bu sayfanın videosu çalıyorsa (yoksa başka bir şeye geçilmesin). */
	void yoldaSwipe(int dir, @Nullable android.view.ViewGroup host) {
		MainActivityDelegate a = MainActivityDelegate.get(getContext());
		MediaSessionCallback cb = a.getMediaSessionCallback();
		boolean ours = (cb.getEngine() instanceof YoutubeMediaEngine eng) && (eng.getWebView() == this);
		if (!ours && (MediaSessionCallback.yoldaSkip == null)) return;
		me.aap.fermata.ui.view.YoldaSwipe.skip(a, dir, host);
	}

	private static boolean isVideoUrl(@Nullable String url) {
		if (url == null) return false;
		String path = Uri.parse(url).getPath();
		return (path != null) && (path.startsWith("/watch") || path.startsWith("/shorts") ||
				path.startsWith("/live") || path.startsWith("/embed"));
	}

	@Override
	protected void onRetire(MainActivityDelegate a) {
		MediaSessionCallback cb = a.getMediaSessionCallback();
		if ((cb.getEngine() instanceof YoutubeMediaEngine eng) && (eng.getWebView() == this)) cb.onStop();
	}

	@Override
	protected void urlChanged(String url) {
		// kullanıcı YouTube'da müzik dışı bir video açtı: Yolda Müzik bu sayfayı bırakır
		if ((url != null) && !url.contains("music.youtube.com") && isVideoUrl(url))
			me.aap.fermata.ui.fragment.MusicFragment.releaseYoutube(false);
		if (isVideoUrl(url)) {
			// Another video opened before the reopened one started
			if ((reopening != null) && !videoId(url).equals(videoId(reopening.url()))) reopening = null;
			return;
		}
		// Leaving the video within the page (e.g. YouTube's own back button) leaves it like goBack(),
		// even though YouTube keeps playing it as a muted preview
		MediaSessionCallback cb = MainActivityDelegate.get(getContext()).getMediaSessionCallback();
		if ((cb.getEngine() instanceof YoutubeMediaEngine eng) && (eng.getWebView() == this)) cb.onStop();
	}

	@Override
	protected void pageLoaded(String uri) {
		attachListeners();
		if (small) yoldaSmall(true);
		injectSponsorBlock();
		addFocusHighlight();
		CookieManager.getInstance().flush();
	}

	protected void submitForm() {
		if (!me.aap.fermata.BuildConfig.AUTO) return;
		loadUrl("javascript:\n" +
				"var e = new KeyboardEvent('keydown',\n" +
				"{ code: 'Enter', key: 'Enter', keyCode: 13, view: window, bubbles: true });\n" +
				"document.activeElement.dispatchEvent(e);\n" +
				"e = new KeyboardEvent('keyup',\n" +
				"{ code: 'Enter', key: 'Enter', keyCode: 13, view: window, bubbles: true });\n" +
				"document.activeElement.dispatchEvent(e);");
	}

	private void attachListeners() {
		String debug = BuildConfig.D ? JS_EVENT + "(" + JS_VIDEO_FOUND + ", null);\n" : "";
		String scale = getAddon().getScale().prefName();
		loadUrl("javascript:\n" +
				// Muted autoplay previews in the feeds reuse the player, they are not user playback.
				// The video pages are the same as in isVideoUrl(): keep the two in sync.
				"function isPreview(v) {\n" +
				"  return v.muted && !/^\\/(watch|shorts|live|embed)/.test(location.pathname);\n" +
				"}\n" +
				"function videoEvent(v, e) {\n" +
				"  if (isPreview(v)) {\n" +
				"    if (!v.fermataPlaying) return;\n" +
				"    e = " + JS_VIDEO_PAUSED + ";\n" +
				"  }\n" +
				"  v.fermataPlaying = (e === " + JS_VIDEO_PLAYING + ");\n" +
				"  if (v.fermataPlaying) window.__ykV = v;\n" +
				"  " + JS_EVENT + "(e, (e === " + JS_VIDEO_ENDED + ") ? null : v.currentSrc);\n" +
				"}\n" +
				"function attachVideoListeners(v) {\n" +
				"  if (v.getAttribute('FermataAttached') === 'true') return;\n" +
				"  v.setAttribute('FermataAttached', 'true');\n" +
				"  v.style.objectFit = '" + scale + "';\n" + debug +
				"  if ((v.currentTime > 0) && !v.paused && !v.ended) videoEvent(v, " + JS_VIDEO_PLAYING + ");\n" +
				"  v.addEventListener('playing', function(e) {videoEvent(v, " + JS_VIDEO_PLAYING + ");});\n" +
				"  v.addEventListener('pause', function(e) {videoEvent(v, " + JS_VIDEO_PAUSED + ");});\n" +
				"  v.addEventListener('ended', function(e) {videoEvent(v, " + JS_VIDEO_ENDED + ");});\n" +
				"  v.addEventListener('volumechange', function(e) {\n" +
				"    if (!v.paused && !v.fermataPlaying && !isPreview(v)) videoEvent(v, " + JS_VIDEO_PLAYING + ");\n" +
				"  });\n" +
				"}\n" +
				"function findVideo() {\n" +
				"  var video = document.querySelectorAll('video');" +
				"  video.forEach(attachVideoListeners);\n" +
				"   setTimeout(findVideo, 1000);\n" +
				"}\n" +
				"if (!window.__fermataFullScreen) {\n" +
				"  window.__fermataFullScreen = true;\n" +
				"  document.addEventListener('fullscreenchange', function() {\n" +
				"    var e = document.fullscreenElement;\n" +
				"    " + JS_EVENT + "(" + JS_FULL_SCREEN + ", e ? e.tagName : null);\n" +
				"  });\n" +
				"}\n" +
				// ekran değiştirirken (yoldaMoving) sayfa bir an gizlenmiş sayılabiliyor: o birkaç saniyede YouTube'a söylenmez
				"if (!window.__ykHoldOn) {\n" +
				"  window.__ykHoldOn = true;\n" +
				"  ['visibilitychange', 'webkitvisibilitychange', 'blur'].forEach(function(n) {\n" +
				"    window.addEventListener(n, function(e) {\n" +
				"      if (Date.now() < (window.__ykHold || 0)) e.stopImmediatePropagation();\n" +
				"    }, true);\n" +
				"  });\n" +
				"}\n" +
				"findVideo();");
	}

	private void injectSponsorBlock() {
		String script = YoutubeSponsorBlock.getScript(getContext(), getAddon().getPreferenceStore());
		if (!script.isEmpty()) evaluateJavascript(script, result -> configureSponsorBlock());
		else configureSponsorBlock();
	}

	private void configureSponsorBlock() {
		evaluateJavascript("if (window.FermataSponsorBlock) window.FermataSponsorBlock.configure(" +
				YoutubeSponsorBlock.getConfigJson(getAddon().getPreferenceStore()) + ");", null);
	}

	protected boolean requestFullScreen() {
		// With YouTube's controls, its own button lets YouTube switch to its full screen layout. Without the
		// button (e.g. Shorts) the player goes full screen, and without the player the bare video, as without
		// the option. A refused request falls back to the next one. Only the click can't tell, so whether
		// full screen started is checked after a while.
		loadUrl("javascript:(function() {\n" +
				"  var v = document.querySelector('video');\n" +
				"  if (!v) return;\n" +
				"  var p = " + getAddon().youtubePlayerControls() + " && v.closest('#player-container-id');\n" +
				"  var b = p && p.querySelector('button.fullscreen-icon');\n" +
				"  function fs(e) {\n" +
				"    if ('requestFullscreen' in e) return e.requestFullscreen();\n" +
				"    if ('webkitRequestFullscreen' in e) return Promise.resolve(e.webkitRequestFullscreen());\n" +
				"    return Promise.reject('Method requestFullscreen not found in ' + e);\n" +
				"  }\n" +
				"  function video() {\n" +
				"    fs(v).catch(function(err) { " + JS_EVENT + "(" + JS_ERR + ", '' + err); });\n" +
				"  }\n" +
				"  function player() { fs(p).catch(video); }\n" +
				"  if (!p) video();\n" +
				"  else if (!b) player();\n" +
				"  else {\n" +
				"    b.click();\n" +
				"    setTimeout(function() { if (!document.fullscreenElement) player(); }, 1500);\n" +
				"  }\n" +
				"})();");
		return true;
	}

	void play() {
		yoldaResume();
	}

	void pause() {
		// hepsi: YouTube reklamı ayrı videoda oynatıyor, yalnız ilki durunca reklam çalmaya devam ediyordu
		loadUrl("javascript:document.querySelectorAll('video').forEach(function(v) {if (!v.paused) v.pause();});");
	}

	void stop() {
		loadUrl("javascript:var v = document.querySelector('video');\n" +
				"if (v != null) { v.currentTime = 0; v.pause(); }");
	}

	void prev() {
		prevNext(false);
	}

	void next() {
		prevNext(true);
	}

	private void prevNext(boolean next) {
		evaluateJavascript("""
				(function() {
				  const p = document.querySelector('#movie_player') || document.querySelector('.html5-video-player');
				  const fn = '%s';
				  if (!p || (typeof p[fn] !== 'function')) return false;
				  p[fn]();
				  return true;
				})();
				""".formatted(next ? "nextVideo" : "previousVideo"), r -> {
			if ("true".equals(r)) return;
			// Player API not available, fall back to the page's prev/next buttons
			FermataChromeClient chrome = getWebChromeClient();
			if (chrome == null) return;
			chrome.exitFullScreen().thenRun(() -> evaluateJavascript("""
					setTimeout(() => {
					  const buttons = document.querySelectorAll('button.player-middle-controls-prev-next-button');
					  if (buttons.length > %1$d) buttons[%1$d].click();
					}, 600);
					""".formatted(next ? 1 : 0), null));
		});
	}

	FutureSupplier<Long> getDuration() {
		return getMilliseconds("duration");
	}

	FutureSupplier<Long> getPosition() {
		return getMilliseconds("currentTime");
	}

	FutureSupplier<String> getVideoQualities() {
		Promise<String> p = js.getResultPromise();
		loadUrl("javascript:\n" +
				"function retryGetVideoQualities(attempt, openMenu) {\n" +
				"  if (attempt < 10) setTimeout(getVideoQualities, 100, attempt + 1, openMenu);\n" +
				"  else " + JS_EVENT + '(' + JS_VIDEO_QUALITIES + ", null);\n" +
				"  return null;\n" +
				"}\n" +
				"function getVideoQualities(attempt, openMenu) {\n" +
				"  if (openMenu) {\n" +
				"    var b = document.querySelector('.player-settings-icon');\n" +
				"    if (b == null) return retryGetVideoQualities(attempt, true);\n" +
				"    b.click();\n" +
				"  }\n" +
				"  var settings = document.querySelector('.player-quality-settings');\n" +
				"  if (settings == null) return retryGetVideoQualities(attempt, false);\n" +
				"  var select = settings.querySelector('.select');\n" +
				"  if (select == null) return retryGetVideoQualities(attempt, false);\n" +
				"  var options = select.querySelectorAll('.option');\n" +
				"  var result = '';\n" +
				"  for (let i = 0; i < options.length; i++) {\n" +
				"    if (i != 0) result += ';';\n" +
				"    if (i == select.selectedIndex) result += '*';\n" +
				"    result += options[i].innerText;\n" +
				"  }\n" +
				"  " + JS_EVENT + '(' + JS_VIDEO_QUALITIES + ", result);\n" +
				"  setTimeout(()=> {settings.parentNode.parentNode.querySelector('" +
				".c3-material-button-button').click();}, 100);\n" +
				"  return result;\n" +
				"}\n" +
				"getVideoQualities(0, true);");
		return p;
	}

	void setVideoQuality(int idx) {
		loadUrl("javascript:\n" +
				"function retrySetVideoQuality(idx, attempt, openMenu) {\n" +
				"  if (attempt < 10) setTimeout(setVideoQuality, 100, idx, attempt + 1, openMenu);\n" +
				"  return false;\n" +
				"}\n" +
				"function setVideoQuality(idx, attempt, openMenu) {\n" +
				"  if (openMenu) {\n" +
				"    var b = document.querySelector('.player-settings-icon');\n" +
				"    if (b == null) return retrySetVideoQuality(idx, attempt, true);\n" +
				"    b.click();\n" +
				"  }\n" +
				"  var settings = document.querySelector('.player-quality-settings');\n" +
				"  if (settings == null) return retrySetVideoQuality(idx, attempt, false);\n" +
				"  var select = settings.querySelector('.select');\n" +
				"  if (select == null) return retrySetVideoQuality(idx, attempt, false);\n" +
				"  var options = select.querySelectorAll('.option');\n" +
				"  var evt = document.createEvent(\"HTMLEvents\");\n" +
				"  evt.initEvent(\"change\", true, true);\n" +
				"  select.selectedIndex = idx;\n" +
				"  options[idx].selected = true;\n" +
				"  select.dispatchEvent(evt);\n" +
				"  setTimeout(()=> {settings.parentNode.parentNode.querySelector('" +
				".c3-material-button-button').click();}, 100);\n" +
				"  return true;\n" +
				"}\n" +
				"setVideoQuality(" + idx + ", 0, true);");
	}

	private int qualityCheckId;

	/**
	 * Yolda: kalite düğmesi yalnız tercihi gösterir; YouTube onu uygulamayabilir. Video başladıktan sonra oynayan
	 * gerçek çözünürlüğü ölç, günlüğe yaz ("Video kalitesi: istenen 720p · oynayan 360p …"); istenen seviye
	 * sunulduğu hâlde oynamıyorsa bir kez yeniden iste ve yeniden ölç. Reklam sırasında ölçmez, bekler.
	 */
	void checkVideoQuality(String want, int attempt) {
		int id = (attempt == 0) ? ++qualityCheckId : qualityCheckId;
		postDelayed(() -> {
			if (id != qualityCheckId) return; // yeni video / yeni seçim
			evaluateJavascript("(function(){var v=document.querySelector('video');" +
					"var p=document.querySelector('#movie_player')||document.querySelector('.html5-video-player');" +
					"var l=(p&&p.getAvailableQualityLevels)?p.getAvailableQualityLevels():[];" +
					"return JSON.stringify({w:v?v.videoWidth:0,h:v?v.videoHeight:0," +
					"q:(p&&p.getPlaybackQuality)?p.getPlaybackQuality():'',l:l||[]," +
					"ad:!!(p&&p.classList&&(p.classList.contains('ad-showing')||p.classList.contains('ad-interrupting')))});})()",
					res -> qualityMeasured(id, want, attempt, res));
		}, (attempt == 0) ? 6000 : 5000);
	}

	private void qualityMeasured(int id, String want, int attempt, String res) {
		if (id != qualityCheckId) return;
		try {
			Object o = new JSONTokener(res).nextValue();
			org.json.JSONObject j = new org.json.JSONObject((o instanceof String) ? (String) o : String.valueOf(o));
			int w = j.optInt("w"), h = j.optInt("h");
			String q = j.optString("q");
			org.json.JSONArray la = j.optJSONArray("l");
			String[] levels = new String[(la != null) ? la.length() : 0];
			for (int i = 0; i < levels.length; i++) levels[i] = la.optString(i);
			if ((j.optBoolean("ad") || (h == 0)) && (attempt < 12)) { // reklam ya da görüntü henüz yok
				checkVideoQuality(want, attempt + 1);
				return;
			}
			// görüntüsüz (YouTube Music'te yalnız ses): ölçülecek kalite yok, günlüğe "oynayan ? (0×0)" yazılmasın
			if ((h == 0) && (levels.length == 0)) return;
			int lines = me.aap.fermata.ui.view.YoldaStyle.levelLines(q);
			if (lines == 0) lines = Math.min(w, h);
			String exp = me.aap.fermata.ui.view.YoldaStyle.expectedLevel(levels, want);
			int top = 0;
			for (String l : levels) top = Math.max(top, me.aap.fermata.ui.view.YoldaStyle.levelLines(l));
			boolean low = (exp != null) && (me.aap.fermata.ui.view.YoldaStyle.levelLines(exp) > lines);
			String note = "Video kalitesi: istenen " + me.aap.fermata.ui.view.YoldaStyle.videoQualityLabel(want) +
					" · oynayan " + ((lines > 0) ? (lines + "p") : "?") + " (" + w + "×" + h + ")" +
					((top > 0) ? (" · sunulan en yüksek " + top + "p") : " · seviye listesi yok") +
					(low ? ((attempt < 20) ? " · uygulanmadı, yeniden istendi" : " · uygulanamadı") : "");
			me.aap.fermata.ui.view.YoldaStyle.lastPlayingLines = lines;
			me.aap.fermata.ui.view.YoldaStyle.lastQualityNote = note;
			me.aap.fermata.ui.fragment.YoldaLog.add(note);
			if (low && (attempt < 20)) {
				setPreferredVideoQuality(want);
				checkVideoQuality(want, 20); // son bir ölçüm
			}
		} catch (Throwable ex) {
			Log.d(ex, "Video quality check failed: ", res);
		}
	}

	/**
	 * Yolda: seçili kaliteyi (360 / 480 / 720 / 1080) ya da altındaki en yüksek seviyeyi seç (veri tasarrufu).
	 * YouTube seviye adları: hd1080, hd720, large (480), medium (360), small, tiny.
	 */
	void setPreferredVideoQuality(String q) {
		String max = switch (q) {
			case "360" -> "medium";
			case "480" -> "large";
			case "720" -> "hd720";
			default -> "hd1080";
		};
		loadUrl("javascript:\n" +
				"(function() {\n" +
				CLEAR_HIGHEST_VIDEO_QUALITY_JS +
				"  clearFermataQ();\n" +
				"  var order = ['tiny','small','medium','large','hd720','hd1080','hd1440','hd2160','highres'];\n" +
				"  var maxIdx = order.indexOf('" + max + "');\n" +
				"  var state = window.__fermataQ = { player: null, handler: null, timeout: null, attempts: 0 };\n" +
				"  function getPlayer() {\n" +
				"    return document.querySelector('#movie_player') || document.querySelector('.html5-video-player');\n" +
				"  }\n" +
				"  function apply(p) {\n" +
				"    if (!p || typeof p.getAvailableQualityLevels !== 'function') return false;\n" +
				"    var levels = p.getAvailableQualityLevels();\n" +
				"    if (!levels || levels.length === 0) return false;\n" +
				"    var pick = null, pickIdx = -1;\n" +
				"    for (var i = 0; i < levels.length; i++) {\n" +
				"      var k = order.indexOf(levels[i]);\n" +
				"      if ((k >= 0) && (k <= maxIdx) && (k > pickIdx)) { pick = levels[i]; pickIdx = k; }\n" +
				"    }\n" +
				"    if (!pick) return false;\n" +
				"    if (p.getPlaybackQuality && p.getPlaybackQuality() === pick) return true;\n" +
				"    if (typeof p.setPlaybackQualityRange === 'function') p.setPlaybackQualityRange(pick, pick);\n" +
				"    else if (typeof p.setPlaybackQuality === 'function') p.setPlaybackQuality(pick);\n" +
				"    else return false;\n" +
				"    return true;\n" +
				"  }\n" +
				"  function install() {\n" +
				"    var p = getPlayer();\n" +
				"    if (!p || typeof p.addEventListener !== 'function') {\n" +
				"      if (++state.attempts < 50) state.timeout = setTimeout(install, 200);\n" +
				"      return;\n" +
				"    }\n" +
				"    state.player = p;\n" +
				"    state.handler = function(s) {\n" +
				"      if ((s === 1) || (s === 3)) apply(getPlayer() || p);\n" +
				"    };\n" +
				"    p.addEventListener('onStateChange', state.handler);\n" +
				"    apply(p);\n" +
				"  }\n" +
				"  install();\n" +
				"})();");
	}

	void setHighestVideoQuality() {
		loadUrl("javascript:\n" +
				"(function() {\n" +
				CLEAR_HIGHEST_VIDEO_QUALITY_JS +
				"  clearFermataQ();\n" +
				"  var state = window.__fermataQ = { player: null, handler: null, timeout: null, attempts: 0 };\n" +
				"  function getPlayer() {\n" +
				"    return document.querySelector('#movie_player') || document.querySelector('.html5-video-player');\n" +
				"  }\n" +
				"  function applyHighest(p) {\n" +
				"    if (!p || typeof p.getAvailableQualityLevels !== 'function') return false;\n" +
				"    var levels = p.getAvailableQualityLevels();\n" +
				"    if (!levels || levels.length === 0) return false;\n" +
				"    var best = null;\n" +
				"    for (var i = 0; i < levels.length; i++) {\n" +
				"      if (levels[i] !== 'auto') { best = levels[i]; break; }\n" +
				"    }\n" +
				"    if (!best) return false;\n" +
				"    if (p.getPlaybackQuality && p.getPlaybackQuality() === best) return true;\n" +
				"    if (typeof p.setPlaybackQualityRange === 'function') p.setPlaybackQualityRange(best, best);\n" +
				"    else if (typeof p.setPlaybackQuality === 'function') p.setPlaybackQuality(best);\n" +
				"    else return false;\n" +
				"    return true;\n" +
				"  }\n" +
				"  function install() {\n" +
				"    var p = getPlayer();\n" +
				"    if (!p || typeof p.addEventListener !== 'function') {\n" +
				"      if (++state.attempts < 50) state.timeout = setTimeout(install, 200);\n" +
				"      return;\n" +
				"    }\n" +
				"    state.player = p;\n" +
				"    state.handler = function(s) {\n" +
				"      if ((s === 1) || (s === 3)) applyHighest(getPlayer() || p);\n" +
				"    };\n" +
				"    p.addEventListener('onStateChange', state.handler);\n" +
				"    applyHighest(p);\n" +
				"  }\n" +
				"  install();\n" +
				"})();");
	}

	void clearHighestVideoQuality() {
		loadUrl("javascript:\n" +
				"(function() {\n" +
				CLEAR_HIGHEST_VIDEO_QUALITY_JS +
				"  clearFermataQ();\n" +
				"})();");
	}

	private FutureSupplier<Long> getMilliseconds(String value) {
		Promise<Long> p = new Promise<>();
		evaluateJavascript(
				"(function(){var v = document.querySelector('video'); return (v != null) ? v." + value +
						" : 0})();",
				v -> {
					try {
						p.complete((long) (Double.parseDouble(v) * 1000));
					} catch (NumberFormatException ex) {
						Log.d(ex);
						p.complete(0L);
					}
				});
		return p;
	}

	void setPosition(long position) {
		double pos = position / 1000f;
		loadUrl("javascript:var v = document.querySelector('video'); if (v != null) v.currentTime = " +
				pos + ";");
	}

	FutureSupplier<Float> getSpeed() {
		Promise<Float> p = new Promise<>();
		evaluateJavascript(
				"(function(){var v = document.querySelector('video'); return (v != null) ? v" +
						".playbackRate" +
						" " +
						": 0})();",
				v -> {
					try {
						p.complete(Float.parseFloat(v));
					} catch (NumberFormatException ex) {
						Log.d(ex);
						p.complete(1f);
					}
				});
		return p;
	}

	void setSpeed(float speed) {
		loadUrl("javascript:var v = document.querySelector('video'); if (v != null) v.playbackRate =" +
				" " +
				speed + ";");
	}

	/** Oynayan videonun kimliği ve adı; bilinmeyen null. */
	record VideoInfo(@Nullable String id, @Nullable String title) {
		/** Videonun resmi; kimlik YouTube'un biçiminde değilse null. */
		@Nullable
		String thumb() {
			return ((id != null) && id.matches("[\\w-]{11}")) ? ("https://i.ytimg.com/vi/" + id + "/hqdefault.jpg") : null;
		}
	}

	FutureSupplier<VideoInfo> getVideoInfo() {
		Promise<VideoInfo> p = new Promise<>();
		// The page title is updated only some time after a video is opened, the player knows it already
		evaluateJavascript("""
				(function() {
				  var v = document.querySelector('video');
				  var p = v && v.closest('#movie_player');
				  var d = p && p.getVideoData && p.getVideoData();
				  var m = location.href.match(/(?:[?&]v=|\\/shorts\\/)([\\w-]{11})/);
				  return [(d && d.video_id) || (m && m[1]) || '',
				    (d && d.title) || document.title.replace(/ - YouTube$/, '')];
				})()""", json -> {
			try {
				org.json.JSONArray v = new org.json.JSONArray(json);
				String id = v.optString(0), title = v.optString(1);
				p.complete(new VideoInfo(id.isEmpty() ? null : id, title.isEmpty() ? null : title));
			} catch (JSONException | NullPointerException ex) {
				p.complete(new VideoInfo(null, null));
			}
		});
		return p;
	}

	void setScale(YoutubeAddon.VideoScale scale) {
		getAddon().setScale(scale);
		String p = scale.prefName();
		loadUrl("javascript:" +
				"document.querySelectorAll('video')" +
				".forEach(v=> v.style.objectFit = '" + p + "');");
	}
}
