package me.aap.fermata.ui.fragment;

import android.annotation.SuppressLint;
import android.content.Context;
import android.util.Base64;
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
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Keep;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;

import org.json.JSONObject;

import java.util.Locale;

import me.aap.fermata.ui.view.YoldaCarArt;
import me.aap.fermata.ui.view.YoldaKit;
import me.aap.fermata.ui.view.YoldaOwnCar;
import me.aap.fermata.ui.view.YoldaPane;
import me.aap.fermata.ui.view.YoldaStyle;

/**
 * "Arabanı hazırla" (kullanıcı onayı 31 Ara): seçilen modelin önü, boyu ve ışıkları üç adımda düzeltilir; sonra bütün
 * resimleri ve oyunun kopyası çıkarılır. Modeli çizen sayfa assets/oyun/atolye.html; ağa çıkmaz.
 */
@SuppressLint("ViewConstructor")
final class YoldaCarWorkshop extends LinearLayout {
	static final int TURN = 1, HEAD = 2, TAIL = 3, MAKE = 4;
	private static final long OPEN_MS = 90_000;
	/** Ekran dönünce ya da sayfa yeniden kurulunca yapılanlar kaybolmasın. */
	@Nullable
	private static String kept;
	private static int keptStep = TURN;

	/** Yeni bir model seçildi: önceki işaretler onun değil. */
	static void forget() {
		kept = null;
		keptStep = TURN;
	}

	private final Runnable done;
	private final boolean edit, tall;
	private final FrameLayout stage;
	private final TextView title, sub, note;
	private final LinearLayout steps, buttons;
	@Nullable
	private WebView web;
	private int step = TURN, far, stop, percent;
	private float length = 4.4f;
	private boolean ready, wheels, paint;
	@Nullable
	private String error;

	/** @param edit eklenmiş arabanın modeli yeniden düzenleniyor */
	YoldaCarWorkshop(Context ctx, boolean edit, Runnable done) {
		super(ctx);
		this.done = done;
		this.edit = edit;
		setOrientation(VERTICAL);
		android.content.res.Configuration g = ctx.getResources().getConfiguration();
		tall = g.screenWidthDp < 600;
		setPadding(dp(YoldaStyle.side(ctx)), dp(YoldaStyle.top(ctx)), dp(YoldaStyle.side(ctx)), dp(YoldaPane.wanted(ctx) ? 14 : YoldaStyle.edge(ctx, tall ? 160 : 24)));
		LinearLayout head = YoldaKit.vbox(ctx);
		title = YoldaKit.one(ctx, "", YoldaStyle.titleSp(ctx), true, YoldaKit.theme(ctx).ink);
		sub = YoldaKit.text(ctx, "", 15, false, YoldaKit.theme(ctx).muted);
		sub.setMaxLines(2);
		head.addView(title);
		head.addView(sub);
		addView(head, new LayoutParams(-1, -2));
		LinearLayout row = tall ? YoldaKit.vbox(ctx) : YoldaKit.hbox(ctx);
		stage = new FrameLayout(ctx);
		note = YoldaKit.text(ctx, "Model açılıyor…", 16, false, YoldaKit.theme(ctx).muted);
		note.setGravity(Gravity.CENTER);
		stage.addView(note, new FrameLayout.LayoutParams(-1, -1));
		steps = YoldaKit.vbox(ctx);
		steps.setGravity(Gravity.CENTER_VERTICAL);
		if (tall) {
			row.addView(stage, new LayoutParams(-1, 0, 1f));
			row.addView(steps, new LayoutParams(-1, -2));
		} else {
			row.addView(stage, new LayoutParams(0, -1, 1f));
			LayoutParams sp = new LayoutParams(dp((g.screenWidthDp < 760) ? 172 : 210), -1);
			sp.leftMargin = dp(12);
			row.addView(steps, sp);
		}
		addView(row, new LayoutParams(-1, 0, 1f));
		buttons = YoldaKit.hbox(ctx);
		LayoutParams bp = new LayoutParams(-1, -2);
		bp.topMargin = dp(8);
		addView(buttons, bp);
		show();
	}

	private int dp(float v) {
		return YoldaKit.dp(getContext(), v);
	}

	@Override
	protected void onAttachedToWindow() {
		super.onAttachedToWindow();
		if ((web == null) && (error == null)) load();
	}

	@Override
	protected void onDetachedFromWindow() {
		super.onDetachedFromWindow();
		removeCallbacks(late);
		drop();
	}

	private void drop() {
		WebView w = web;
		web = null;
		ready = false;
		if (w == null) return;
		stage.removeView(w);
		w.removeJavascriptInterface("Atolye");
		w.stopLoading();
		w.destroy();
	}

	private final Runnable late = () -> {
		if (!ready) fail("sure");
	};

	@SuppressLint({"SetJavaScriptEnabled", "ClickableViewAccessibility"})
	private void load() {
		Context ctx = getContext();
		java.io.File model = YoldaOwnCar.source(ctx, edit);
		if (!model.isFile()) {
			fail("dosya");
			return;
		}
		try {
			WebView w = web = new WebView(ctx);
			WebSettings s = w.getSettings();
			s.setJavaScriptEnabled(true);
			s.setAllowFileAccess(false);
			s.setAllowContentAccess(false);
			s.setTextZoom(100);
			w.setBackgroundColor(0);
			w.setOverScrollMode(OVER_SCROLL_NEVER);
			w.setVerticalScrollBarEnabled(false);
			w.setHorizontalScrollBarEnabled(false);
			w.setOnLongClickListener(v -> true);
			w.setHapticFeedbackEnabled(false);
			w.setContentDescription("Arabanın üç boyutlu görünümü, parmakla döner");
			w.setOnTouchListener((v, e) -> { // parmakla döndürürken sayfa kaymasın
				if (v.getParent() != null) v.getParent().requestDisallowInterceptTouchEvent(true);
				return false;
			});
			w.addJavascriptInterface(new Bridge(ctx.getApplicationContext(), w), "Atolye");
			w.setWebViewClient(new WebViewClient() {
				@Override
				public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
					return YoldaGame.serve(ctx, r, model);
				}

				@Override
				public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
					return true;
				}

				@Override
				public boolean onRenderProcessGone(WebView v, RenderProcessGoneDetail d) {
					if (v == web) fail("bellek");
					return true;
				}
			});
			stage.addView(w, 0, new FrameLayout.LayoutParams(-1, -1));
			StringBuilder c = new StringBuilder();
			for (int i = 0; i < YoldaCarArt.COLORS.length; i++) c.append((i == 0) ? "" : ",").append(YoldaCarArt.hex(i));
			w.loadUrl("https://" + YoldaGame.HOST + YoldaGame.ROOT + "atolye.html?renk=" + String.format(Locale.ROOT, "%06x", YoldaKit.accent(ctx) & 0xFFFFFF) + "&renkler=" + c);
			postDelayed(late, OPEN_MS);
		} catch (Throwable ex) { // telefonda WebView yok ya da güncelleniyor
			fail("webview");
		}
	}

	private void js(String s) {
		if (web != null) web.evaluateJavascript(s, null);
	}

	/** Neden olmadığını ve ne yapılacağını söyler. */
	static String why(String m) {
		return switch (m) {
			case "bellek", "sure" -> "Bu model telefona ağır geldi. Daha küçük ya da daha az ayrıntılı bir GLB dene.";
			case "draco" -> "Bu model Draco ile sıkıştırılmış, Yolda açamıyor. Sıkıştırılmamış GLB indir.";
			case "ktx" -> "Bu modelin kaplamaları KTX2 biçiminde, Yolda açamıyor. Sıradan GLB indir.";
			case "bos" -> "Bu dosyada araba modeli bulunamadı.";
			case "yer" -> "Telefonda yer kalmadı. Biraz yer açıp yeniden dene.";
			case "webview" -> "Telefonun web görüntüleyicisi açılmadı. Android System WebView'u güncelleyip yeniden dene.";
			default -> "Model açılamadı. Başka bir GLB dosyasıyla dene.";
		};
	}

	private void fail(String m) {
		if (error != null) return;
		error = why(m);
		YoldaLog.add("Kendi araban: olmadı (" + m + ")");
		removeCallbacks(late);
		drop();
		show();
	}

	// ---- sayfanın görünen parçaları ----

	private void show() {
		String[] t = switch (step) {
			case HEAD -> new String[]{"Farlara dokun", "Birine dokun, öbürü kendiliğinden gelir. Yanlış olursa sürükle"};
			case TAIL -> new String[]{"Stoplara dokun", "Arkası sana döndü. Birine dokun, öbürü kendiliğinden gelir"};
			case MAKE -> new String[]{"Arabanı hazırla", "Resimleri çekiliyor, ekranı açık bırak"};
			default -> new String[]{"Arabanı hazırla", "Önü sana bakıyor mu? Parmağınla çevirebilirsin"};
		};
		title.setText((error != null) ? "Olmadı" : t[0]);
		sub.setText((error != null) ? "Bu modelle devam edilemiyor" : t[1]);
		note.setText((error != null) ? error : (step == MAKE) ? ("Hazırlanıyor · %" + percent) : ready ? "" : "Model açılıyor…");
		note.setTextSize((step == MAKE) ? 22 : 16);
		steps.removeAllViews();
		if (error == null) {
			String len = String.format(new Locale("tr"), "%.1f metre", length);
			String[] name = {"Yön ve boy", "Farlar", "Stoplar", "Tekerlekler"};
			String[] say = {len, (far == 0) ? "Dokunarak göster" : (far + " işaretlendi"), (stop == 0) ? "Dokunarak göster" : (stop + " işaretlendi"),
					!ready ? "Bakılıyor" : wheels ? "Modelde bulundu" : "Ayrı değil, oyunda dönmez"};
			boolean[] ok = {step > TURN, far > 0, stop > 0, ready && wheels};
			LinearLayout two = null;
			for (int i = 0; i < 4; i++) {
				View v = stepRow(i, name[i], say[i], ok[i], (i + 1 == step));
				if (!tall) {
					steps.addView(v, new LayoutParams(-1, -2));
					continue;
				}
				if ((i % 2) == 0) steps.addView(two = YoldaKit.hbox(getContext()), new LayoutParams(-1, -2));
				two.addView(v, new LayoutParams(0, -2, 1f));
			}
		}
		buttons.removeAllViews();
		if (error != null) {
			add("Tamam", YoldaKit.Kind.PRIMARY, 1, v -> done.run());
			return;
		}
		if (step == MAKE) {
			add("Vazgeç", YoldaKit.Kind.GHOST, 1, v -> done.run());
			return;
		}
		if (step == TURN) {
			add(tall ? "Çevir" : "Önünü çevir", YoldaKit.Kind.GHOST, 1, v -> js("atolye.cevir()"));
			LinearLayout b = YoldaKit.hbox(getContext());
			b.setGravity(Gravity.CENTER_VERTICAL);
			b.setBackground(YoldaStyle.glass(getContext(), YoldaKit.theme(getContext()), 26));
			b.addView(small("−", "Boyunu kısalt", -.1f), new LayoutParams(dp(48), dp(52)));
			b.setContentDescription("Boyu");
			TextView n = YoldaKit.one(getContext(), String.format(new Locale("tr"), (tall || (getResources().getConfiguration().screenWidthDp < 720)) ? "%.1f m" : "Boy %.1f m", length), 15, true, YoldaKit.theme(getContext()).ink);
			n.setGravity(Gravity.CENTER);
			b.addView(n, new LayoutParams(0, -2, 1f));
			b.addView(small("+", "Boyunu uzat", .1f), new LayoutParams(dp(48), dp(52)));
			place(b, tall ? 1.8f : 1.25f); // dar ekranda da iki düğme arasında boy okunsun
			add("Devam", YoldaKit.Kind.PRIMARY, 1, v -> go(HEAD));
		} else {
			add("Geri", YoldaKit.Kind.GHOST, .8f, v -> go(step - 1));
			if (step == HEAD) {
				add("Işıksız geç", YoldaKit.Kind.GHOST, 1, v -> {
					js("atolye.sil(2);atolye.sil(3)");
					go(MAKE);
				});
				add("Devam", YoldaKit.Kind.PRIMARY, 1, v -> go(TAIL));
			} else add("Hazırla", YoldaKit.Kind.PRIMARY, 1.4f, v -> go(MAKE));
		}
		for (int i = 0; i < buttons.getChildCount(); i++) buttons.getChildAt(i).setAlpha(ready ? 1 : .5f);
	}

	private View stepRow(int i, String name, String say, boolean ok, boolean now) {
		Context ctx = getContext();
		YoldaStyle.Theme t = YoldaKit.theme(ctx);
		LinearLayout r = YoldaKit.hbox(ctx);
		r.setGravity(Gravity.CENTER_VERTICAL);
		r.setPadding(0, dp(5), dp(4), dp(5));
		TextView n = YoldaKit.one(ctx, ok ? "✓" : (i == 3) ? "–" : String.valueOf(i + 1), 14, true, (ok || now) ? YoldaStyle.onAccent(ctx) : t.muted); // açık renkli vurguda beyaz işaret kayboluyordu
		n.setGravity(Gravity.CENTER);
		n.setBackground(YoldaKit.fill(ctx, (ok || now) ? (me.aap.fermata.ui.view.YoldaGlass.primary(ctx, YoldaKit.accent(ctx)) | 0xFF000000) : 0x24FFFFFF, 999));
		r.addView(n, new LayoutParams(dp(28), dp(28)));
		LinearLayout l = YoldaKit.vbox(ctx);
		l.addView(YoldaKit.one(ctx, name, 15, true, (ok || now) ? t.ink : t.muted));
		TextView s = YoldaKit.text(ctx, say, 12.5f, false, t.muted);
		s.setMaxLines(2);
		l.addView(s);
		LayoutParams lp = new LayoutParams(0, -2, 1f);
		lp.leftMargin = dp(10);
		r.addView(l, lp);
		return r;
	}

	private View small(String s, String say, float by) {
		TextView v = YoldaKit.one(getContext(), s, 22, true, YoldaKit.theme(getContext()).ink);
		v.setGravity(Gravity.CENTER);
		v.setFocusable(true);
		v.setContentDescription(say);
		v.setOnClickListener(x -> {
			if (!ready) return;
			YoldaStyle.haptic(x);
			length = Math.max(2.6f, Math.min(7f, Math.round((length + by) * 10) / 10f));
			js(String.format(Locale.ROOT, "atolye.boy(%.1f)", length));
			show();
		});
		return v;
	}

	private void add(String s, YoldaKit.Kind k, float weight, OnClickListener click) {
		TextView b = YoldaKit.pill(getContext(), s, k, 0, v -> {
			if (!ready && (error == null) && (step != MAKE)) return;
			YoldaStyle.haptic(v);
			click.onClick(v);
		});
		b.setPadding(dp(8), 0, dp(8), 0);
		place(b, weight);
	}

	private void place(View v, float weight) {
		LayoutParams p = new LayoutParams(0, dp(52), weight);
		if (buttons.getChildCount() > 0) p.leftMargin = dp(10);
		buttons.addView(v, p);
	}

	private void go(int to) {
		step = to;
		if (to == MAKE) {
			percent = 0;
			YoldaOwnCar.begin(getContext());
			setKeepScreenOn(true);
			js("atolye.hazirla()");
		} else {
			keptStep = to;
			js("atolye.adim(" + to + ")");
		}
		show();
	}

	/** Geri tuşu: önce önceki adım. */
	boolean back() {
		if ((error != null) || !ready || (step == TURN) || (step == MAKE)) return false;
		go(step - 1);
		return true;
	}

	private void event(JSONObject o) {
		if (error != null) return;
		switch (o.optString("e")) {
			case "hazir" -> {
				removeCallbacks(late);
				ready = true;
				length = (float) o.optDouble("boy", 4.4);
				wheels = o.optBoolean("teker");
				paint = o.optBoolean("boya");
				far = o.optInt("far");
				stop = o.optInt("stop");
				YoldaLog.add("Kendi araban: model açıldı, " + o.optInt("ucgen") + " üçgen, tekerlek " + (wheels ? "var" : "yok") + ", boya " + (paint ? "var" : "yok"));
				if (kept != null) js("atolye.kur(" + kept + ")");
				if (keptStep != TURN) go(keptStep);
				show();
			}
			case "nokta" -> {
				far = o.optInt("far");
				stop = o.optInt("stop");
				length = (float) o.optDouble("boy", length);
				wheels = o.optBoolean("teker", wheels);
				if (o.has("d")) kept = String.valueOf(o.optJSONObject("d"));
				show();
			}
			case "ilerleme" -> {
				percent = o.optInt("p");
				if (step == MAKE) note.setText("Hazırlanıyor · %" + percent);
			}
			case "bitti" -> {
				try {
					Context ctx = getContext();
					YoldaOwnCar.finish(ctx, String.valueOf(o.optJSONObject("bilgi")), edit ? YoldaOwnCar.name(ctx) : YoldaOwnCar.draftName(ctx), edit);
					YoldaCarArt.set(ctx, true); // arabasını ekleyen onu görmek istiyor
					YoldaLog.add("Kendi araban: hazır");
					forget();
					YoldaStyle.toast(ctx, "Araban hazır");
					done.run();
				} catch (java.io.IOException ex) {
					fail(String.valueOf(ex.getMessage()));
				}
			}
			default -> fail(o.optString("m"));
		}
	}

	/** Atölye sayfasının çağırdıkları (yalnız uygulamanın içindeki sayfa açılır). */
	private final class Bridge {
		private final Context app;
		private final WebView from;

		Bridge(Context app, WebView from) {
			this.app = app;
			this.from = from;
		}

		@Keep
		@JavascriptInterface
		public void olay(String s) {
			post(() -> {
				if (web != from) return;
				try {
					event(new JSONObject(s));
				} catch (org.json.JSONException ignored) { // bozuk haber: yok sayılır
				}
			});
		}

		/** Çıkan dosyanın bir parçası; diske hemen yazılır, bellekte birikmez. */
		@Keep
		@JavascriptInterface
		public void yaz(String name, String part, boolean last) {
			if (web != from) return;
			try {
				YoldaOwnCar.write(app, name, Base64.decode(part, Base64.DEFAULT));
			} catch (java.io.IOException | RuntimeException ex) {
				post(() -> fail("yer"));
			}
		}
	}

	@VisibleForTesting
	@NonNull
	String stateForTest() {
		return (error != null) ? error : ((ready ? "hazır" : "açılıyor") + " " + step + " " + far + "/" + stop + " %" + percent);
	}

	@VisibleForTesting
	void runForTest(String s) {
		js(s);
	}

	@Nullable
	static YoldaCarWorkshop find(@Nullable View v) {
		if (v instanceof YoldaCarWorkshop w) return w;
		if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) {
			YoldaCarWorkshop w = find(g.getChildAt(i));
			if (w != null) return w;
		}
		return null;
	}
}
