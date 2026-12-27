package me.aap.fermata.addon.web;

import static android.content.res.Configuration.UI_MODE_NIGHT_MASK;
import static android.content.res.Configuration.UI_MODE_NIGHT_YES;
import static android.os.Build.VERSION;
import static android.os.Build.VERSION_CODES;
import static android.view.MotionEvent.ACTION_UP;
import static androidx.webkit.WebViewFeature.ALGORITHMIC_DARKENING;
import static androidx.webkit.WebViewFeature.FORCE_DARK;
import static androidx.webkit.WebViewFeature.FORCE_DARK_STRATEGY;
import static java.util.Objects.requireNonNull;
import static me.aap.fermata.addon.web.FermataJsInterface.JS_EDIT;
import static me.aap.fermata.addon.web.FermataJsInterface.JS_EVENT;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.Configuration;
import android.text.Editable;
import android.util.AttributeSet;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.webkit.CookieManager;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.webkit.WebSettingsCompat;
import androidx.webkit.WebViewFeature;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import me.aap.fermata.BuildConfig;
import me.aap.fermata.ui.activity.FermataActivity;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.activity.MainActivityListener;
import me.aap.utils.async.FutureSupplier;
import me.aap.utils.log.Log;
import me.aap.utils.pref.PreferenceStore;
import me.aap.utils.text.SharedTextBuilder;
import me.aap.utils.ui.UiUtils;
import me.aap.utils.ui.fragment.ActivityFragment;
import me.aap.utils.ui.view.TextChangedListener;
import me.aap.utils.ui.view.ToolBarView;

/**
 * @author Andrey Pavlenko
 */
public class FermataWebView extends WebView
		implements TextChangedListener, TextView.OnEditorActionListener, PreferenceStore.Listener,
		MainActivityListener {
	private final boolean isCar;
	private WebBrowserAddon addon;
	private FermataWebClient webClient;
	private FermataChromeClient chrome;
	private boolean keyNavigation;
	/** Başlangıç sayfasına dönüldü: sıradaki sayfanın geçmişi boş başlar. */
	boolean yoldaFresh;
	private float tapX, tapY;
	private boolean tap;

	public FermataWebView(Context context) {
		this(context, null);
	}

	public FermataWebView(Context context, AttributeSet attrs) {
		super(context, attrs);
		isCar = BuildConfig.AUTO && MainActivityDelegate.get(context).isCarActivityNotMirror();
		setWebViewClient(SAFE_CLIENT);
	}

	public FermataWebView(Context context, AttributeSet attrs, int defStyleAttr) {
		super(context, attrs, defStyleAttr);
		isCar = BuildConfig.AUTO && MainActivityDelegate.get(context).isCarActivityNotMirror();
		setWebViewClient(SAFE_CLIENT);
	}

	/**
	 * Yolda: istemcisi henüz bağlanmamış sayfa da (ör. kurtarma sırasında yeni kurulan) web işlemi çökünce bunu
	 * karşılar. Karşılamayan tek bir sayfa bile olsa Android tüm uygulamayı kapatıyordu.
	 */
	private static final android.webkit.WebViewClient SAFE_CLIENT = new android.webkit.WebViewClient() {
		@Override
		public boolean onRenderProcessGone(WebView view, android.webkit.RenderProcessGoneDetail detail) {
			me.aap.fermata.ui.fragment.YoldaLog.add("Web: hazırlanan sayfa da işlem kapanışını karşıladı");
			return true;
		}
	};

	@SuppressLint("SetJavaScriptEnabled")
	public void init(WebBrowserAddon addon, FermataWebClient webClient,
									 FermataChromeClient chromeClient) {
		this.addon = addon;
		this.webClient = webClient;
		setWebViewClient(webClient);
		setWebChromeClient(chromeClient);
		WebSettings s = getSettings();
		s.setSupportZoom(true);
		s.setBuiltInZoomControls(true);
		s.setDisplayZoomControls(false);
		s.setDatabaseEnabled(true);
		s.setDomStorageEnabled(true);
		s.setAllowFileAccess(true);
		s.setLoadWithOverviewMode(true);
		s.setJavaScriptEnabled(true);
		s.setMediaPlaybackRequiresUserGesture(false);
		s.setJavaScriptCanOpenWindowsAutomatically(true);
		try { // Yolda: araç ekranında sayfa yazıları büyük (uzaktan okunur, bağlantılara dokunmak kolay)
			if (MainActivityDelegate.get(getContext()).isCarActivity()) s.setTextZoom(125);
		} catch (Throwable ignore) {
		}

		addJavascriptInterface(createJsInterface(), FermataJsInterface.NAME);
		CookieManager.getInstance().setAcceptThirdPartyCookies(this, true);

		addon.getPreferenceStore().addBroadcastListener(this);
		getActivity().onSuccess(a -> a.addBroadcastListener(this));

		setDesktopMode(addon, false);
		setForceDark(addon, false);
		if (VERSION.SDK_INT >= VERSION_CODES.O)
			setRendererPriorityPolicy(RENDERER_PRIORITY_IMPORTANT, false);
		getSettings().setMediaPlaybackRequiresUserGesture(false);
		// Yolda reklam engelleyici (Menü → Reklam engelleyici; varsayılan açık)
		FermataWebClient.enabled = getContext().getApplicationContext()
				.getSharedPreferences(me.aap.fermata.ui.view.YoldaStyle.PREFS, Context.MODE_PRIVATE)
				.getBoolean("adblock", true);
		if (FermataWebClient.enabled) AdBlock.load(getContext()); // geniş liste arka planda (haftada bir tazelenir)
		// Engelleyici açıkken sayfa dokunulmadan pencere açamaz (kendiliğinden açılan reklam sekmeleri / yönlendirme)
		s.setJavaScriptCanOpenWindowsAutomatically(!FermataWebClient.enabled);
		// YouTube sayfaları açılmadan önce reklam ayıklayıcı betik
		// YouTube sayfası gizlendiğini anlayınca videoyu durdurur (ana ekrana / arka plana geçince): sayfa hep görünür sayılsın
		if (WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
			try {
				androidx.webkit.WebViewCompat.addDocumentStartJavaScript(this, KEEP_VISIBLE_JS,
						java.util.Set.of("https://*.youtube.com", "https://youtube.com"));
			} catch (Throwable ex) {
				me.aap.utils.log.Log.e(ex, "Görünürlük betiği eklenemedi");
			}
		}
		if (FermataWebClient.enabled && WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
			try {
				androidx.webkit.WebViewCompat.addDocumentStartJavaScript(this, FermataWebClient.PRUNE_JS,
						java.util.Set.of("https://*.youtube.com", "https://youtube.com"));
			} catch (Throwable ex) {
				me.aap.utils.log.Log.e(ex, "Reklam ayıklayıcı eklenemedi");
			}
		}
	}

	/** Sayfa gizli olsa da (arka plan, başka ekran) görünür sayılır; YouTube bu yüzden videoyu kendiliğinden durdurmaz. */
	public static final String KEEP_VISIBLE_JS = """
			(function() {
			  if (window.__yoldaVis) return; window.__yoldaVis = 1;
			  try {
			    Object.defineProperty(Document.prototype, 'hidden', {configurable: true, get: function() { return false; }});
			    Object.defineProperty(Document.prototype, 'visibilityState', {configurable: true, get: function() { return 'visible'; }});
			    Object.defineProperty(Document.prototype, 'webkitHidden', {configurable: true, get: function() { return false; }});
			    Object.defineProperty(Document.prototype, 'webkitVisibilityState', {configurable: true, get: function() { return 'visible'; }});
			    Document.prototype.hasFocus = function() { return true; };
			  } catch (e) {}
			  var stop = function(e) { e.stopImmediatePropagation(); };
			  ['visibilitychange', 'webkitvisibilitychange', 'pagehide', 'freeze'].forEach(function(t) {
			    document.addEventListener(t, stop, true); window.addEventListener(t, stop, true);
			  });
			  window.addEventListener('blur', stop, true);
			})();
			""";

	@Override
	protected void onWindowVisibilityChanged(int visibility) {
		if (!BuildConfig.AUTO) super.onWindowVisibilityChanged(visibility);
		else if (visibility != View.GONE) super.onWindowVisibilityChanged(View.VISIBLE);
	}

	@Override
	public void onPreferenceChanged(PreferenceStore store, List<PreferenceStore.Pref<?>> prefs) {
		WebBrowserAddon a = getAddon();
		if (a == null) return;

		if (prefs.contains(a.getDesktopVersionPref())) {
			setDesktopMode(a, true);
		} else if (prefs.contains(a.getUserAgentPref())) {
			UserAgent.ua = null;
			setDesktopMode(a, true);
		} else if (prefs.contains(a.getUserAgentDesktopPref())) {
			UserAgent.uaDesktop = null;
			setDesktopMode(a, true);
		} else if (prefs.contains(a.getForceDarkPref())) {
			setForceDark(addon, true);
		}
	}

	@Override
	public void onActivityEvent(MainActivityDelegate a, long e) {
		if (handleActivityDestroyEvent(a, e)) {
			getAddon().getPreferenceStore().removeBroadcastListener(this);
			retire(a);
		}
	}

	@Override
	protected void onConfigurationChanged(Configuration newConfig) {
		super.onConfigurationChanged(newConfig);
		FermataChromeClient c = getWebChromeClient();
		if ((c != null) && c.isFullScreen()) getActivity().onSuccess(a -> c.setFullScreen(a, true));
	}

	private void setDesktopMode(WebBrowserAddon a, boolean reload) {
		if (getClass() != FermataWebView.class) return;

		WebSettings s = getSettings();
		boolean v = a.getPreferenceStore().getBooleanPref(a.getDesktopVersionPref());
		String ua = v ? UserAgent.getUaDesktop(s, a) : UserAgent.getUa(s, a);
		s.setUseWideViewPort(v);

		try {
			Log.d("Setting User-Agent to " + ua);
			s.setUserAgentString(ua);
		} catch (Exception ex) {
			Log.e(ex, "Invalid User-Agent: ", ua);
			String msg = ex.getLocalizedMessage();
			if (msg == null) msg = "Invalid User-Agent: " + ua;
			UiUtils.showAlert(getContext(), msg);
		}

		if (reload) reload();
	}

	@SuppressWarnings("deprecation")
	private void setForceDark(WebBrowserAddon a, boolean reload) {
		if ((VERSION.SDK_INT >= VERSION_CODES.TIRAMISU) &&
				(WebViewFeature.isFeatureSupported(ALGORITHMIC_DARKENING))) {
			boolean dark = a.isForceDark() || (isDarkPhoneTheme() && a.isAutoDark());
			WebSettingsCompat.setAlgorithmicDarkeningAllowed(getSettings(), dark);
			if (reload) reload();
		} else if (WebViewFeature.isFeatureSupported(FORCE_DARK)) {
			int force;
			int strategy;
			if (a.isForceDark() || (isDarkPhoneTheme() && a.isAutoDark())) {
				force = WebSettingsCompat.FORCE_DARK_ON;
				strategy = WebSettingsCompat.DARK_STRATEGY_PREFER_WEB_THEME_OVER_USER_AGENT_DARKENING;
			} else {
				force = WebSettingsCompat.FORCE_DARK_OFF;
				strategy = WebSettingsCompat.DARK_STRATEGY_WEB_THEME_DARKENING_ONLY;
			}
			WebSettingsCompat.setForceDark(getSettings(), force);
			if (WebViewFeature.isFeatureSupported(FORCE_DARK_STRATEGY))
				WebSettingsCompat.setForceDarkStrategy(getSettings(), strategy);
			if (reload) reload();
		}
	}

	private boolean isDarkPhoneTheme() {
		int mode = getResources().getConfiguration().uiMode;
		return (mode & UI_MODE_NIGHT_MASK) == UI_MODE_NIGHT_YES;
	}

	protected FermataJsInterface createJsInterface() {
		return new FermataJsInterface(this);
	}

	protected boolean isCar() {
		return BuildConfig.AUTO && isCar;
	}

	public WebBrowserAddon getAddon() {
		return addon;
	}

	@NonNull
	@Override
	public FermataWebClient getWebViewClient() {
		return webClient;
	}

	public void setWebChromeClient(FermataChromeClient chrome) {
		this.chrome = chrome;
		super.setWebChromeClient(chrome);
	}

	@Nullable
	@Override
	public FermataChromeClient getWebChromeClient() {
		return chrome;
	}

	/**
	 * Yolda: ekranı (etkinliği) kapanan sayfa emekliye ayrılır. WebView kapandıktan sonra da adres / sayfa
	 * bildirimi göndermeye devam ediyordu; bunlar kapanmış ekrana ulaşınca uygulama çöküyordu ("Yolda
	 * durduruldu", araç bağlantısı kesilince ya da ekran dönünce). Artık bildirimler boş işleyicilere gider.
	 */
	private void retire(MainActivityDelegate a) {
		try {
			onRetire(a);
		} catch (Throwable ex) {
			Log.e(ex, "Sayfa kapatılırken");
		}
		try {
			// İşlem kapanışını karşılayan istemci: emekli sayfa karşılamazsa Android tüm uygulamayı kapatıyordu
			setWebViewClient(SAFE_CLIENT);
			setWebChromeClient(new android.webkit.WebChromeClient());
			removeJavascriptInterface(FermataJsInterface.NAME);
			stopLoading();
		} catch (Throwable ex) {
			Log.e(ex, "Sayfa kapatılamadı");
		}
		// Emekli sayfa tamamen bırakılır (web işlemine bağlı kalmasın, bellek boşalsın)
		post(() -> {
			try {
				if (getParent() instanceof android.view.ViewGroup g) g.removeView(this);
				destroy();
			} catch (Throwable ex) {
				Log.e(ex, "Sayfa bırakılamadı");
			}
		});
	}

	/** Alt sınıflar için: sayfa kapanmadan önce (ör. bu sayfada çalan YouTube'u durdur). */
	protected void onRetire(MainActivityDelegate a) {
	}

	protected void urlChanged(String url) {
	}

	protected void pageLoaded(String uri) {
		addFocusHighlight();
		if (uri.startsWith("about:")) return; // başlangıç sayfası: boş belge
		if (yoldaFresh) { // başlangıç sayfasından yeni site: geri tuşu eski siteye değil başlangıca dönsün
			yoldaFresh = false;
			clearHistory();
		}
		getAddon().setLastUrl(uri);
		getActivity().onSuccess(a -> {
			ActivityFragment f = a.getActiveFragment();
			if (f == null) return;

			ToolBarView.Mediator m = f.getToolBarMediator();

			if (m instanceof WebToolBarMediator wm) {
				ToolBarView tb = a.getToolBar();
				wm.setAddress(tb, uri);
				wm.setButtonsVisibility(tb, canGoBack(), canGoForward());
			}

			CookieManager.getInstance().flush();
		});
	}

	@Override
	public boolean dispatchKeyEvent(KeyEvent event) {
		if ((event.getAction() == KeyEvent.ACTION_DOWN) && isNavigationKey(event.getKeyCode())) {
			onKeyNavigation();
		}
		return super.dispatchKeyEvent(event);
	}

	@Override
	public boolean dispatchGenericMotionEvent(MotionEvent event) {
		// Some rotary controllers turn as scroll events rather than keys
		if ((event.getAction() == MotionEvent.ACTION_SCROLL) &&
				event.isFromSource(InputDevice.SOURCE_ROTARY_ENCODER)) {
			onKeyNavigation();
		}
		return super.dispatchGenericMotionEvent(event);
	}

	private static boolean isNavigationKey(int code) {
		return switch (code) {
			case KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_DPAD_DOWN, KeyEvent.KEYCODE_DPAD_LEFT,
					KeyEvent.KEYCODE_DPAD_RIGHT, KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_TAB,
					KeyEvent.KEYCODE_NAVIGATE_NEXT, KeyEvent.KEYCODE_NAVIGATE_PREVIOUS -> true;
			default -> false;
		};
	}

	// The highlight is for key navigation (D-pad, rotary controller): add it on the first such input.
	// It then stays for this view's lifetime, as the same controller keeps being used.
	private void onKeyNavigation() {
		if (keyNavigation) return;
		keyNavigation = true;
		addFocusHighlight();
	}

	protected void addFocusHighlight() {
		if (!keyNavigation) return;
		evaluateJavascript("""
				(function() {
				  if (document.getElementById('fermata-focus')) return;
				  var style = document.createElement('style');
				  style.id = 'fermata-focus';
				  style.textContent = ':focus-visible {outline: 2px solid blue !important; border-radius: 5px;}';
				  (document.head || document.documentElement).appendChild(style);
				})()""", null);
	}

	protected boolean requestFullScreen() {
		return false;
	}

	@SuppressLint("ClickableViewAccessibility")
	@Override
	public boolean onTouchEvent(MotionEvent event) {
		if (isCar()) {
			switch (event.getActionMasked()) {
				case MotionEvent.ACTION_DOWN -> {
					tap = true;
					tapX = event.getX();
					tapY = event.getY();
					if (!isKeyboardActive()) evaluateJavascript("window.__yoldaAct=document.activeElement;", null);
				}
				case MotionEvent.ACTION_MOVE -> tap &= Math.hypot(event.getX() - tapX, event.getY() - tapY)
						< android.view.ViewConfiguration.get(getContext()).getScaledTouchSlop() * 2f;
				case ACTION_UP -> {
					if (tap) checkTextInput(); // kaydırınca klavye açılmasın
				}
			}
		}
		return super.onTouchEvent(event);
	}

	private void checkTextInput() {
		if (!BuildConfig.AUTO || isKeyboardActive()) return;

		// Araç klavyesi yalnız dokunulan yazı kutusu için açılır: kutu bu dokunuşla seçildiyse ya da dokunuş kutunun
		// üstündeyse. Önceden kendiliğinden odaklanan kutu (Google) varken sayfanın her yerine dokunuş klavye açıyordu.
		// loadUrl("javascript:") kullanılmaz: dokunulan bağlantının açılmasını iptal edebiliyordu.
		float fx = tapX / Math.max(1, getWidth()), fy = tapY / Math.max(1, getHeight());
		evaluateJavascript("setTimeout(function(){var e=document.activeElement;if(!e)return;" +
				"var t=(e instanceof HTMLInputElement)||(e instanceof HTMLTextAreaElement);if(!t&&!e.isContentEditable)return;" +
				"if(t&&/^(button|submit|checkbox|radio|range|color|file|image|reset)$/.test(e.type))return;" +
				"var vv=window.visualViewport,w=vv?vv.width:innerWidth,h=vv?vv.height:innerHeight," +
				"x=" + fx + "*w+(vv?vv.offsetLeft:0),y=" + fy + "*h+(vv?vv.offsetTop:0),r=e.getBoundingClientRect();" +
				"if(e===window.__yoldaAct&&(x<r.left-12||x>r.right+12||y<r.top-12||y>r.bottom+12))return;" +
				JS_EVENT + '(' + JS_EDIT + ",t?e.value:e.innerText);},350);", null);
	}

	private void setTextInput(CharSequence text) {
		if (!BuildConfig.AUTO) return;

		Log.d(text);
		// Metin JSON olarak aktarılır (kesme işareti, yeni satır sayfayı bozmasın). Modern sitelerde (React,
		// ChatGPT'nin yazı alanı) doğrudan değer atamak "yazıldı" sayılmıyor: tarayıcının kendi yazma komutu ve
		// değer ayarlayıcısı kullanılır.
		String q = org.json.JSONObject.quote(String.valueOf(text));
		evaluateJavascript("(function(){var e=document.activeElement;if(!e)return;var text=" + q + ";\n" +
				"if(e.isContentEditable){e.focus();document.execCommand('selectAll',false,null);\n" +
				" if(!document.execCommand('insertText',false,text)){e.innerText=text;}\n" +
				" e.dispatchEvent(new InputEvent('input',{bubbles:true,data:text,inputType:'insertText'}));return;}\n" +
				"var proto=(e instanceof HTMLTextAreaElement)?HTMLTextAreaElement.prototype:HTMLInputElement.prototype;\n" +
				"var d=Object.getOwnPropertyDescriptor(proto,'value');if(d&&d.set)d.set.call(e,text);else e.value=text;\n" +
				"e.dispatchEvent(new InputEvent('input',{bubbles:true,data:text,inputType:'insertText'}));\n" +
				"e.dispatchEvent(new Event('change',{bubbles:true}));})()", null);
	}


	protected void submitForm() {
		if (!BuildConfig.AUTO) return;
		evaluateJavascript("""
				var ae = document.activeElement;
				if (ae.form != null) {
				  if (ae.form.requestSubmit) ae.form.requestSubmit(); else ae.form.submit();
				} else {
				  var e = new KeyboardEvent('keydown',
				  { code: 'Enter', key: 'Enter', keyCode: 13, view: window, bubbles: true });
				  ae.dispatchEvent(e);
				  e = new KeyboardEvent('keyup',
				  { code: 'Enter', key: 'Enter', keyCode: 13, view: window, bubbles: true });
				  ae.dispatchEvent(e);
				}""", null);
	}

	public void showKeyboard(String text) {
		if (!BuildConfig.AUTO) return;

		getActivity().onSuccess(a -> {
			EditText et = a.getAppActivity().startInput(this);
			if (et == null) return;

			if (text != null) {
				et.setText(text);
				et.setSelection(et.getText().length());
			}

			et.setOnEditorActionListener(this);
		});
	}

	public void hideKeyboard() {
		if (!BuildConfig.AUTO) return;
		getActivity().onSuccess(a -> a.getAppActivity().stopInput());
	}

	private boolean isKeyboardActive() {
		if (!BuildConfig.AUTO) return false;

		FermataActivity a = getActivity().map(MainActivityDelegate::getAppActivity).peek();
		return (a != null) && a.isInputActive();
	}

	@Override
	public void afterTextChanged(Editable s) {
		if (BuildConfig.AUTO) setTextInput(s);
	}

	@Override
	public boolean onEditorAction(TextView v, int actionId, @Nullable KeyEvent event) {
		if (!BuildConfig.AUTO) return false;

		switch (actionId) {
			case EditorInfo.IME_ACTION_GO, EditorInfo.IME_ACTION_SEARCH, EditorInfo.IME_ACTION_SEND,
					EditorInfo.IME_ACTION_NEXT, EditorInfo.IME_ACTION_DONE -> {
				submitForm();
				hideKeyboard();
			}
		}

		return false;
	}

	@Override
	public boolean onInterceptTouchEvent(MotionEvent ev) {
		FermataChromeClient chrome = getWebChromeClient();

		if ((chrome != null) && chrome.isFullScreen()) {
			chrome.onTouchEvent(this, ev);
		} else if (BuildConfig.AUTO) {
			FermataActivity a = getActivity().map(MainActivityDelegate::getAppActivity).peek();

			if ((a != null) && a.isInputActive()) {
				a.stopInput();
				return true;
			}
		}

		return super.onInterceptTouchEvent(ev);
	}

	private FutureSupplier<MainActivityDelegate> getActivity() {
		return MainActivityDelegate.getActivityDelegate(getContext());
	}

	static final class UserAgent {
		private static final Pattern pattern =
				Pattern.compile(".+ AppleWebKit/(\\S+) .+ Chrome/(\\S+) .+");
		static String ua;
		static String uaDesktop;

		static String getUa(WebSettings s, WebBrowserAddon a) {
			if (ua != null) return ua;

			String ua = s.getUserAgentString();
			Matcher m = pattern.matcher(ua);

			if (m.matches()) {
				String av;
				if (VERSION.SDK_INT >= VERSION_CODES.R) av = VERSION.RELEASE_OR_CODENAME;
				else av = VERSION.RELEASE;
				String wv = m.group(1);
				String cv = m.group(2);
				UserAgent.ua = a.getUserAgent().replace("{ANDROID_VERSION}", av)
						.replace("{WEBKIT_VERSION}", requireNonNull(wv))
						.replace("{CHROME_VERSION}", requireNonNull(cv));
				UserAgent.ua = normalize(UserAgent.ua);
				if (UserAgent.ua.isEmpty()) UserAgent.ua = ua;
			} else {
				Log.w("User-Agent does not match the pattern ", pattern, ": " + ua);
				UserAgent.ua = ua;
			}

			return UserAgent.ua;
		}

		static String getUaDesktop(WebSettings s, WebBrowserAddon a) {
			if (uaDesktop != null) return uaDesktop;

			String ua = s.getUserAgentString();
			Matcher m = pattern.matcher(ua);

			if (m.matches()) {
				String wv = m.group(1);
				String cv = m.group(2);
				uaDesktop = a.getUserAgentDesktop().replace("{WEBKIT_VERSION}", requireNonNull(wv))
						.replace("{CHROME_VERSION}", requireNonNull(cv));
			} else {
				Log.w("User-Agent does not match the pattern ", pattern, ": " + ua);
				int i1 = ua.indexOf('(') + 1;
				int i2 = ua.indexOf(')', i1);
				uaDesktop = ua.substring(0, i1) + "X11; Linux x86_64" +
						ua.substring(i2).replace(" Mobile ", " ").replaceFirst(" Version/\\d+\\.\\d+ ", " ");
			}

			return uaDesktop = normalize(uaDesktop);
		}

		private static String normalize(String ua) {
			try (SharedTextBuilder b = SharedTextBuilder.get()) {
				int cut = 0;
				boolean changed = false;

				for (int i = 0, n = ua.length(); i < n; i++) {
					char c = ua.charAt(i);

					if (c <= ' ') {
						if ((b.length() == 0) || (ua.charAt(i - 1) == ' ')) {
							changed = true;
							continue;
						} else if (c != ' ') {
							b.append(' ');
							changed = true;
							continue;
						}
					}

					b.append(c);
				}

				for (int i = b.length() - 1; i >= 0; i--) {
					if (b.charAt(i) == ' ') cut++;
					else break;
				}

				if (cut != 0) {
					changed = true;
					b.setLength(b.length() - cut);
				}

				return changed ? b.toString() : ua;
			}
		}
	}
}
