package me.aap.fermata.ui.fragment;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Outline;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.webkit.GeolocationPermissions;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.util.Locale;

import me.aap.fermata.ui.view.YoldaKit;
import me.aap.fermata.ui.view.YoldaMap;

/**
 * Navigasyon sayfasında Google Haritalar (seçiliyse; kullanıcı isteği 27 Ara): canlı trafikli harita ve yol, sayfanın
 * içinde. Sayfadan gelen uygulama açma istekleri çalıştırılmaz; "Başlat" Yolda'nın kendi düğmesidir.
 */
@SuppressLint("ViewConstructor")
final class YoldaGoogleMap extends FrameLayout {
	private final TextView note;
	private final Runnable start;
	@Nullable
	private WebView web;
	private String url = "";
	private boolean failed;

	/** {@code start}: sayfadaki "Başlat"a dokunuldu (tarifi uygulama verir). */
	YoldaGoogleMap(Context ctx, float radiusPx, Runnable start) {
		super(ctx);
		this.start = start;
		setBackgroundColor(YoldaMap.glass(ctx) | 0xFF000000);
		setClipToOutline(true);
		setOutlineProvider(new ViewOutlineProvider() {
			@Override
			public void getOutline(View v, Outline o) {
				o.setRoundRect(0, 0, v.getWidth(), v.getHeight(), radiusPx);
			}
		});
		note = YoldaKit.text(ctx, "Google Haritalar açılıyor…", 16, false, 0xE6FFFFFF);
		note.setGravity(Gravity.CENTER);
		note.setOnClickListener(v -> {
			if (failed) load(url);
		});
		addView(note, new LayoutParams(-1, -1));
	}

	/** Bulunulan yerin canlı trafikli haritası (yer bilinmiyorsa Türkiye). */
	static String trafficUrl(@Nullable double[] me, boolean waze) {
		if (waze) return (me == null) ? "https://embed.waze.com/iframe?zoom=6&lat=39&lon=35"
				: String.format(Locale.ROOT, "https://embed.waze.com/iframe?zoom=14&lat=%.5f&lon=%.5f&pin=1", me[0], me[1]);
		return (me == null) ? "https://www.google.com/maps/@39,35,6z/data=!5m1!1e1"
				: String.format(Locale.ROOT, "https://www.google.com/maps/@%.5f,%.5f,14z/data=!5m1!1e1", me[0], me[1]);
	}

	/** Bu adres haritanın içinde açılsın mı (yalnız güvenli bağlantı ve haritanın kendi siteleri). */
	static boolean allowed(@Nullable String scheme, @Nullable String host) {
		if (!"https".equals(scheme) || (host == null)) return false;
		String h = host.toLowerCase(Locale.ROOT);
		return h.equals("google.com") || h.endsWith(".google.com") || h.equals("google.com.tr") || h.endsWith(".google.com.tr") || h.endsWith(".waze.com");
	}

	void load(String u) {
		url = u;
		failed = false;
		note.setText("Harita açılıyor…");
		note.setVisibility(VISIBLE);
		try {
			if (web == null) web = create();
			web.setVisibility(VISIBLE);
			web.loadUrl(u);
		} catch (Throwable ex) { // telefonda WebView yok / güncelleniyor
			YoldaLog.add("Google haritası açılamadı: " + ex.getClass().getSimpleName());
			fail();
		}
	}

	String url() {
		return url;
	}

	boolean back() {
		if ((web == null) || failed || !web.canGoBack()) return false;
		web.goBack();
		return true;
	}

	void destroy() {
		WebView w = web;
		web = null;
		if (w == null) return;
		removeView(w);
		w.stopLoading();
		w.destroy();
	}

	private void fail() {
		failed = true;
		if (web != null) web.setVisibility(INVISIBLE);
		note.setText("Harita açılamadı\nYeniden denemek için dokun");
		note.setVisibility(VISIBLE);
	}

	@SuppressLint("SetJavaScriptEnabled")
	private WebView create() {
		WebView w = new WebView(getContext());
		WebSettings s = w.getSettings();
		s.setJavaScriptEnabled(true);
		s.setDomStorageEnabled(true);
		s.setGeolocationEnabled(true);
		s.setAllowFileAccess(false);
		s.setAllowContentAccess(false);
		s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
		w.setBackgroundColor(0);
		w.setWebChromeClient(new WebChromeClient() {
			@Override
			public void onGeolocationPermissionsShowPrompt(String origin, GeolocationPermissions.Callback cb) {
				Uri o = Uri.parse(origin);
				cb.invoke(origin, allowed(o.getScheme(), o.getHost()) && YoldaRadar.hasPermission(getContext()), false);
			}
		});
		w.setWebViewClient(new WebViewClient() {
			@Override
			public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
				Uri u = r.getUrl();
				if (allowed(u.getScheme(), u.getHost())) return false;
				String sc = String.valueOf(u.getScheme());
				boolean go = sc.equals("intent") || sc.equals("google.navigation") || sc.equals("geo") || sc.equals("waze");
				if (go && r.isForMainFrame() && r.hasGesture()) start.run(); // istek çalıştırılmaz: kendi hedefimizle açılır
				return true;
			}

			@Override
			public void onPageCommitVisible(WebView v, String u) {
				if (!failed) note.setVisibility(GONE);
			}

			@Override
			public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
				if (r.isForMainFrame()) fail();
			}

			@Override
			public boolean onRenderProcessGone(WebView v, RenderProcessGoneDetail d) {
				// harita bellekten düştü: uygulama kapanmasın, dokununca yeniden açılır
				YoldaLog.add("Google haritası bellekten düştü" + (d.didCrash() ? " (çöktü)" : ""));
				if (v.getParent() instanceof ViewGroup g) g.removeView(v);
				v.destroy();
				if (web == v) web = null;
				fail();
				return true;
			}
		});
		addView(w, 0, new LayoutParams(-1, -1));
		return w;
	}
}
