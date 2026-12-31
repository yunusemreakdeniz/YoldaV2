package me.aap.fermata.ui.fragment;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.JavascriptInterface;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.Keep;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;
import androidx.constraintlayout.widget.ConstraintLayout;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.util.Locale;
import java.util.Map;

import me.aap.fermata.R;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.view.YoldaKit;
import me.aap.fermata.ui.view.YoldaNowPlaying;
import me.aap.utils.app.App;

/**
 * Oyun: bütün ekranı kaplayan katman. Oyunun kendisi assets/oyun içinde (kaynağı deponun oyun klasöründe); ağa hiç
 * çıkmaz, dosyalar uygulamanın içinden verilir.
 * <p>
 * Araç ekranında: araba gidiyorsa oyun arabanın gerçek hızını, frenini ve dönüşlerini izler, dokunma istemez; duruyorsa
 * oyunun kendisi. Telefonda: oyunun kendisi. Araç ekranı bağlıysa telefon joystick olur; yolcu araç ekranında istediği
 * gibi oynar (araba giderken de), bırakınca ekran yine arabayı izler.
 */
@SuppressLint("ViewConstructor")
public final class YoldaGame extends FrameLayout {
	static final String HOST = "appassets.androidplatform.net", ROOT = "/oyun/";
	/** Bu hızın üstünde araç ekranında dokunarak oynanmaz; oyun arabayı izler, yolcu telefondan oynar. */
	static final int MOVING_KMH = 8;
	private static final long SPEED_KEEP_MS = 3 * 60_000L;

	private static WeakReference<YoldaGame> carRef = new WeakReference<>(null), phoneRef = new WeakReference<>(null);
	/** Araç ekranı için bekleyen "başla" (katman açılıp sayfa yüklenince verilir). */
	@Nullable
	private String pending;

	/** Testler için: emülatörde ayrı araç ekranı ve hız yok. */
	@Nullable
	@VisibleForTesting
	static volatile String rolForTest;
	@VisibleForTesting
	static volatile int speedForTest = -1;
	@VisibleForTesting
	static volatile float turnForTest;

	private final MainActivityDelegate a;
	private final boolean car, passenger;
	private final TextView note;
	private int oldOrientation = Integer.MIN_VALUE;
	@Nullable
	private WebView web;
	private boolean ready, failed, carWasOpen;
	/** İki telefonla yarışta ikinci telefonun bağlandığı yerel sunucu; haberleri yarışı süren ekran alır. */
	@Nullable
	private static volatile YoldaLan lan;
	private static volatile WeakReference<YoldaGame> lanOwner = new WeakReference<>(null);
	private static int lastSpeed = -1;
	private static long lastSpeedAt;
	private final Runnable second = new Runnable() {
		@Override
		public void run() {
			if (!isAttachedToWindow()) return;
			if (ready) js("yolda.arac(" + speed() + ",'" + sky(YoldaWeather.cachedNow()) + "','" + time() + "')");
			postDelayed(this, 1000);
		}
	};
	private double lastHeading = -1;
	private long lastFix;
	/** Araç ekranında: her yeni konumda gerçek hız ve dönüş, oyundaki araba aynı hareketi yapsın. */
	private final Runnable move = new Runnable() {
		@Override
		public void run() {
			if (!isAttachedToWindow()) return;
			long fix = (speedForTest >= 0) ? SystemClock.elapsedRealtime() : YoldaRadar.fixAt;
			if (ready && (fix != 0) && (fix != lastFix)) {
				double h = YoldaRadar.heading;
				float t = (speedForTest >= 0) ? turnForTest : turn(lastHeading, h, fix - lastFix);
				lastHeading = h;
				lastFix = fix;
				js(String.format(Locale.ROOT, "yolda.hareket(%d,%.1f)", speed(), t));
			}
			postDelayed(this, 250);
		}
	};
	/** Telefon direksiyonken araç ekranındaki yarışın durumu telefona yansır. */
	private final Runnable mirror = new Runnable() {
		@Override
		public void run() {
			if (!isAttachedToWindow()) return;
			YoldaGame c = carRef.get();
			boolean on = (c != null) && c.isAttachedToWindow();
			if (ready && carWasOpen && !on) js("yolda.durumYaz({e:'yok'})"); // araç ekranında kapatıldı
			carWasOpen = on;
			WebView cw = (c == null) ? null : c.web;
			if (ready && (cw != null) && c.ready && c.isAttachedToWindow())
				cw.evaluateJavascript("yolda.durum()", s -> {
					if ((s != null) && s.startsWith("\"")) js("yolda.durumYaz(" + s + ")");
				});
			postDelayed(this, 350);
		}
	};

	/** Oyunu bu ekranda aç (açıksa bir şey yapma). */
	public static void open(MainActivityDelegate a) {
		show(a);
	}

	@Nullable
	static YoldaGame show(MainActivityDelegate a) {
		YoldaGame g = find(a);
		if (g != null) return g;
		View host = a.findViewById(R.id.main_activity);
		if (!(host instanceof ConstraintLayout cl)) return null;
		YoldaNowPlaying.close(a);
		g = new YoldaGame(a);
		ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(0, 0);
		lp.startToStart = lp.endToEnd = lp.topToTop = lp.bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID;
		// arama (30) ve radar uyarısı (50) oyunun üstünde; telefonda kumanda (40) oyunun altında kalır
		g.setElevation(YoldaKit.dp(a.getContext(), g.passenger ? 42 : 28));
		cl.addView(g, lp);
		YoldaLog.add("Oyun açıldı (" + (g.car ? "araç ekranı" : g.passenger ? "telefon, araç bağlı" : "telefon") + ")");
		return g;
	}

	@Nullable
	static YoldaGame find(MainActivityDelegate a) {
		View host = a.findViewById(R.id.main_activity);
		if (!(host instanceof ViewGroup g)) return null;
		for (int i = 0; i < g.getChildCount(); i++) if (g.getChildAt(i) instanceof YoldaGame y) return y;
		return null;
	}

	/** Geri tuşu: önce oyunun kendi ekranları (duraklat, garaj), sonra oyun kapanır. */
	public static boolean onBack(MainActivityDelegate a) {
		YoldaGame g = find(a);
		if (g == null) return false;
		WebView w = g.web;
		if ((w == null) || !g.ready) g.close();
		else w.evaluateJavascript("yolda.geri()", s -> {
			if (!"true".equals(s)) g.close();
		});
		return true;
	}

	private YoldaGame(MainActivityDelegate a) {
		super(a.getContext());
		this.a = a;
		String rt = rolForTest;
		car = (rt != null) ? rt.equals("arac") : a.isCarActivity();
		passenger = (rt != null) ? rt.equals("yolcu") : (!car && (YoldaRemote.car() != null));
		if (car) carRef = new WeakReference<>(this);
		else phoneRef = new WeakReference<>(this);
		Context c = getContext();
		setBackgroundColor(0xFF07090D);
		setClickable(true); // alttaki sayfaya dokunuş geçmesin
		setKeepScreenOn(true);
		note = YoldaKit.text(c, "Oyun açılıyor…", 16, false, 0xCCFFFFFF);
		note.setGravity(Gravity.CENTER);
		note.setOnClickListener(v -> {
			if (failed) close();
		});
		addView(note, new LayoutParams(-1, -1));
	}

	@Override
	protected void onAttachedToWindow() {
		super.onAttachedToWindow();
		if (!car && (a.getContext() instanceof Activity act) && (oldOrientation == Integer.MIN_VALUE)) {
			oldOrientation = act.getRequestedOrientation();
			act.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE); // oyun yatay oynanır
		}
		if ((web == null) && !failed) load();
		post(second);
		if (car) post(move);
		if (passenger) post(mirror);
	}

	@Override
	protected void onDetachedFromWindow() {
		super.onDetachedFromWindow();
		removeCallbacks(second);
		removeCallbacks(move);
		removeCallbacks(mirror);
		YoldaGame other = car ? phoneRef.get() : carRef.get();
		if ((other == null) || (other == this) || !other.isAttachedToWindow()) lanClose();
		else if (lanOwner.get() == this) lanOwner = new WeakReference<>(other);
		WebView w = web;
		web = null;
		ready = false;
		if (w != null) {
			removeView(w);
			w.removeJavascriptInterface("Yolda");
			w.stopLoading();
			w.destroy();
		}
		if ((oldOrientation != Integer.MIN_VALUE) && (a.getContext() instanceof Activity act)) act.setRequestedOrientation(oldOrientation);
		oldOrientation = Integer.MIN_VALUE;
	}

	@Override
	protected void onWindowVisibilityChanged(int v) {
		super.onWindowVisibilityChanged(v);
		WebView w = web;
		if (w == null) return;
		if (v == VISIBLE) {
			w.onResume();
			js("window.yolda&&yolda.gizle(0)");
		} else {
			js("window.yolda&&yolda.gizle(1)");
			w.onPause();
		}
	}

	void close() {
		if (getParent() instanceof ViewGroup g) {
			g.removeView(this);
			YoldaLog.add("Oyun kapandı");
		}
	}

	private void fail(String why) {
		if (failed) return;
		failed = true;
		YoldaLog.add("Oyun açılamadı: " + why);
		WebView w = web;
		web = null;
		ready = false;
		if (w != null) {
			removeView(w);
			w.destroy();
		}
		note.setText("Oyun bu ekranda açılamadı\nKapatmak için dokun");
		note.setVisibility(VISIBLE);
	}

	private void js(String s) {
		WebView w = web;
		if (w != null) w.evaluateJavascript(s, null);
	}

	private static synchronized void lanClose() {
		YoldaLan l = lan;
		lan = null;
		if (l == null) return;
		l.close();
		YoldaLog.add("Oyun: iki telefon bağlantısı kapandı");
	}

	private static synchronized void lanOpen(Context app) {
		if (lan != null) return;
		try {
			lan = new YoldaLan(p -> app.getAssets().open("oyun/" + p), new YoldaLan.Events() {
				@Override
				public void message(String s) {
					toOwner(s);
				}

				@Override
				public void link(boolean on) {
					YoldaLog.add("Oyun: ikinci telefon " + (on ? "bağlandı" : "ayrıldı"));
					if (!on) toOwner("{\"t\":\"koptu\"}");
				}
			});
		} catch (java.io.IOException ex) {
			YoldaLog.add("Oyun: iki telefon bağlantısı açılamadı: " + ex.getMessage());
		}
	}

	private static void toOwner(String s) {
		String q = org.json.JSONObject.quote(s);
		App.get().getHandler().post(() -> {
			YoldaGame g = lanOwner.get();
			if ((g != null) && g.ready) g.js("yolda.agGel(" + q + ")");
		});
	}

	@Nullable
	@VisibleForTesting
	static YoldaLan lanForTest() {
		return lan;
	}

	/** Araç ekranındaki oyuna telefondan gelen komut. */
	private void command(String k, String v) {
		if (!k.matches("[a-z]{2,8}")) return;
		if (ready) js("yolda.komut('" + k + "'," + (v.isEmpty() ? "''" : org.json.JSONObject.quote(v)) + ")");
		else if (k.equals("basla")) pending = v;
	}

	@SuppressLint("SetJavaScriptEnabled")
	private void load() {
		try {
			WebView w = web = new WebView(getContext());
			WebSettings s = w.getSettings();
			s.setJavaScriptEnabled(true);
			s.setDomStorageEnabled(true); // plaka, renk ve rekorlar yalnız bu cihazda
			s.setAllowFileAccess(false);
			s.setAllowContentAccess(false);
			s.setMediaPlaybackRequiresUserGesture(false);
			s.setTextZoom(100);
			w.setBackgroundColor(0xFF07090D);
			w.setOverScrollMode(OVER_SCROLL_NEVER);
			w.setVerticalScrollBarEnabled(false);
			w.setHorizontalScrollBarEnabled(false);
			w.setOnLongClickListener(v -> true); // basılı tutunca metin seçimi açılmasın
			w.setHapticFeedbackEnabled(false);
			w.addJavascriptInterface(new Bridge(), "Yolda");
			w.setWebViewClient(new Client());
			addView(w, 0, new LayoutParams(-1, -1));
			w.loadUrl("https://" + HOST + ROOT + "index.html?rol=" + (car ? "arac" : passenger ? "yolcu" : "") + ownCar(getContext()));
		} catch (Throwable ex) { // telefonda WebView yok / güncelleniyor
			fail(ex.getClass().getSimpleName());
		}
	}

	private final class Client extends WebViewClient {
		@Nullable
		@Override
		public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
			return serve(getContext(), r, null);
		}

		@Override
		public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
			return true; // oyun hiçbir yere gitmez
		}

		@Override
		public void onPageFinished(WebView v, String url) {
			if (v != web) return;
			ready = true;
			v.postVisualStateCallback(1, new WebView.VisualStateCallback() { // sayfa çizilene dek "açılıyor" yazısı durur, boş ekran görünmez
				@Override
				public void onComplete(long id) {
					if (v == web) note.setVisibility(GONE);
				}
			});
			postDelayed(() -> { // haber gelmezse de yazı oyunun üstünde kalmasın
				if (v == web) note.setVisibility(GONE);
			}, 15_000);
			js("yolda.arac(" + speed() + ",'" + sky(YoldaWeather.cachedNow()) + "','" + time() + "')");
			String p = pending;
			pending = null;
			if (p != null) postDelayed(() -> command("basla", p), 900); // garaj çizilsin
		}

		@Override
		public boolean onRenderProcessGone(WebView v, RenderProcessGoneDetail d) {
			fail("görüntü işlemi kapandı");
			return true;
		}
	}

	/** Oyun kullanıcının kendi arabasıyla mı açılsın: adı ve seçtiyse rengi. */
	private static String ownCar(Context ctx) {
		if (!me.aap.fermata.ui.view.YoldaOwnCar.active(ctx)) return "";
		int c = me.aap.fermata.ui.view.YoldaOwnCar.color(ctx);
		return "&benim=1&ad=" + android.net.Uri.encode(me.aap.fermata.ui.view.YoldaOwnCar.name(ctx))
				+ ((c < 0) ? "" : ("&boya=" + me.aap.fermata.ui.view.YoldaCarArt.hex(c)));
	}

	/** Sayfanın istediği dosya: oyunun klasöründen, "benim/" ise kullanıcının arabası. {@code model}: atölyenin açtığı dosya. */
	static WebResourceResponse serve(Context ctx, WebResourceRequest r, @Nullable java.io.File model) {
		InputStream in = null;
		String p = String.valueOf(r.getUrl().getPath());
		String path = assetOf(r.getUrl().getScheme(), r.getUrl().getHost(), p);
		if (path != null) {
			try {
				if (path.equals("oyun/benim/araba.bin")) in = new java.io.FileInputStream(me.aap.fermata.ui.view.YoldaOwnCar.game(ctx));
				else if (path.equals("oyun/benim/yeni.glb") && (model != null)) in = new java.io.FileInputStream(model);
				else in = ctx.getAssets().open(path);
			} catch (Exception ignored) { // aşağıda "yok" yanıtı
			}
		}
		if (in == null) return new WebResourceResponse("text/plain", "utf-8", 404, "Yok", Map.of(), new ByteArrayInputStream(new byte[0]));
		return new WebResourceResponse(mime(p), p.endsWith(".webp") || p.endsWith(".bin") || p.endsWith(".glb") ? null : "utf-8", 200, "OK", Map.of("Cache-Control", "no-cache"), in);
	}

	/** İstenen adresin uygulama içindeki dosyası; oyunun klasörü dışındaki her şey yok sayılır. */
	@Nullable
	static String assetOf(@Nullable String scheme, @Nullable String host, String path) {
		if (!"https".equals(scheme) || !HOST.equals(host) || !path.startsWith(ROOT) || path.contains("..")) return null;
		return path.substring(1);
	}

	static String mime(String p) {
		return p.endsWith(".html") ? "text/html" : p.endsWith(".js") ? "text/javascript" : p.endsWith(".css") ? "text/css"
				: p.endsWith(".webp") ? "image/webp" : "application/octet-stream";
	}

	/** Gerçek hız; tünelde konum kesilince kısa süre son bilinen (oyun o sırada araç ekranında açılmasın). */
	private static int speed() {
		if (speedForTest >= 0) return speedForTest;
		long now = SystemClock.elapsedRealtime();
		if (YoldaRadar.hasFix() && (YoldaRadar.speed >= 0)) {
			lastSpeed = YoldaRadar.speed;
			lastSpeedAt = now;
			return lastSpeed;
		}
		return keepSpeed(lastSpeed, now - lastSpeedAt);
	}

	/** İki konum arasındaki dönüş: derece/sn, sağa artı. Yön bilinmiyorsa ya da ara uzunsa 0. */
	static float turn(double from, double to, long ms) {
		if ((from < 0) || (to < 0) || (ms < 200) || (ms > 4000)) return 0;
		double d = (to - from + 540) % 360 - 180;
		return (float) Math.max(-45, Math.min(45, d * 1000 / ms));
	}

	static int keepSpeed(int last, long ageMs) {
		return ((last >= MOVING_KMH) && (ageMs < SPEED_KEEP_MS)) ? last : -1;
	}

	/** Dışarıdaki hava → oyunun havası. */
	static String sky(@Nullable YoldaWeather.Now n) {
		int c = (n == null) ? 0 : n.code();
		if (c <= 1) return "acik";
		if (c <= 3) return "bulut";
		if (c <= 48) return "sis";
		if (((c >= 71) && (c <= 77)) || (c == 85) || (c == 86)) return "kar";
		return "yagmur";
	}

	private static String time() {
		if (YoldaWeather.nightNow()) return "gece";
		int h = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY);
		return (h >= 17) ? "aksam" : "gunduz";
	}

	/** Oyun sayfasının çağırdıkları (yalnız uygulamanın içindeki sayfa açılır). */
	private final class Bridge {
		@Keep
		@JavascriptInterface
		public void arac(String k, String v) {
			App.get().getHandler().post(() -> {
				MainActivityDelegate c = YoldaRemote.car();
				if (c == null) return;
				YoldaGame open = find(c);
				if (!k.equals("basla") && (open == null)) return;
				if (k.equals("kapat")) { // telefondan uygulamaya dönülünce araç ekranı da döner
					open.close();
					return;
				}
				YoldaGame g = show(c);
				if ((g != null) && g.car) g.command(k, (v == null) ? "" : v); // komutu yalnız araç ekranı dinler
			});
		}

		@Keep
		@JavascriptInterface
		public void gir(double s, int f, int gas, int u) {
			App.get().getHandler().post(() -> {
				YoldaGame g = carRef.get();
				if ((g != null) && g.ready && g.isAttachedToWindow())
					g.js(String.format(Locale.ROOT, "yolda.gir(%.2f,%d,%d,%d)", Math.max(-1, Math.min(1, s)), f, gas, u));
			});
		}

		/** İki telefonla yarış: ac, sahip, gonder, kapat, durum. Dönen: {adres, bagli}. */
		@Keep
		@JavascriptInterface
		public String ag(String k, String v) {
			YoldaLan l;
			switch (String.valueOf(k)) {
				case "ac" -> lanOpen(App.get());
				case "sahip" -> lanOwner = new WeakReference<>(YoldaGame.this);
				case "kapat" -> lanClose();
				case "gonder" -> {
					if (((l = lan) != null) && (v != null)) l.send(v);
					return "";
				}
			}
			l = lan;
			String u = (l == null) ? null : l.url();
			return "{\"adres\":" + ((u == null) ? "null" : org.json.JSONObject.quote(u)) + ",\"bagli\":" + ((l != null) && l.linked()) + "}";
		}

		@Keep
		@JavascriptInterface
		public void plaka(String s) {
			me.aap.fermata.ui.view.YoldaCarArt.setPlate(App.get(), s); // Arabam çizimlerinde de aynı plaka; hemen yazılır, garaj ardından okuyor
		}

		/** Yazılmış plaka; hiç yazılmadıysa boş. */
		@Keep
		@JavascriptInterface
		public String plakaAl() {
			return me.aap.fermata.ui.view.YoldaCarArt.savedPlate(App.get());
		}

		@Keep
		@JavascriptInterface
		public void kapat() {
			App.get().getHandler().post(YoldaGame.this::close);
		}

		@Keep
		@JavascriptInterface
		public void hata(String s) {
			String m = String.valueOf(s);
			App.get().getHandler().post(() -> YoldaLog.add("Oyun: " + m.substring(0, Math.min(200, m.length()))));
		}
	}

	@VisibleForTesting
	@NonNull
	static String stateForTest() {
		YoldaGame c = carRef.get(), p = phoneRef.get();
		YoldaGame g = ((c != null) && c.isAttachedToWindow()) ? c : p;
		return (g == null) ? "yok" : g.failed ? "olmadı" : g.ready ? "hazır" : "yükleniyor";
	}

	@VisibleForTesting
	boolean drawnForTest() {
		return note.getVisibility() == GONE;
	}

	@Nullable
	@VisibleForTesting
	WebView webForTest() {
		return web;
	}
}
