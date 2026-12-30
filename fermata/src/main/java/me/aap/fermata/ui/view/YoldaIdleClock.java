package me.aap.fermata.ui.view;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.text.TextPaint;
import android.text.TextUtils;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import me.aap.fermata.R;
import me.aap.fermata.media.service.MediaSessionCallback;
import me.aap.fermata.media.lib.MediaLib;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.fragment.YoldaSpeak;
import me.aap.fermata.ui.fragment.YoldaWake;
import me.aap.fermata.ui.fragment.YoldaWeather;

/**
 * Bekleme saati: ana ekranda bir süre (1 / 2 / 5 / 10 dk) dokunulmazsa çalışma alanında analog saat. Sol sütun
 * (v5) yerinde kalır. Görünüm: cam kadran (varsayılan) ya da canlı yol. Sağ üstteki düğme gece modunu gösterir ve değiştirir.
 * Yüzler: Klasik (rakamlı, saniye ibreli) ve Sade (rakamsız, çalan bilgisiyle); gece kısık
 * (hava kararınca loş). Araç hareket ederken de açılır. Dokununca, bir sayfa / video / sesli komut açılınca kapanır.
 * Müzik çalarken (ya da duraklatılmışken) saatte önceki / oynat-duraklat / sonraki düğmeleri; düzen ayarda seçilir:
 * Şerit (kadranın altında kapak, ad, ilerleme ve düğmeler), Halka (ilerleme kadranın çevresinde), Yan yana (solda
 * saat, sağda büyük kapak) ya da Yalnız ad (eski davranış). Düğmeler saati kapatmaz; başka yere dokunmak kapatır.
 * Ayar: Menü → Bekleme saati (varsayılan kapalı).
 */
@SuppressLint("ViewConstructor")
public final class YoldaIdleClock extends View {
	static final String PREF = "idle_clock_min", FACE = "idle_clock_face", NIGHT = "idle_clock_night", MEDIA = "idle_clock_media",
			SCENE = "idle_clock_scene", NIGHT_MODE = "idle_clock_night_mode";
	/** Müzik düzenleri: ayar değeri ve görünen ad (sırası ayar penceresindeki sıradır). */
	public static final String[] MEDIA_MODES = {"off", "strip", "ring", "side"};
	public static final String[] MEDIA_NAMES = {"Yalnız ad", "Şerit", "Halka", "Yan yana"};
	static final int[] MINUTES = {0, 1, 2, 5, 10};
	private final MainActivityDelegate a;
	private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final RectF r = new RectF();
	private static long lastTouch = SystemClock.elapsedRealtime();
	/** "Canlı yol" seçiliyse sahne; cam görünümde null (arkada uygulamanın kendi zemini). */
	@Nullable
	private YoldaRoad road;
	/** Açıldığı an: "uyandırmak için dokunun" yalnız ilk saniyelerde yazar. */
	private long shownAt;
	private static final long HINT_MS = 7000;
	@Nullable
	private RadialGradient dialShade;
	private float shadeX, shadeY, shadeR;

	private YoldaIdleClock(MainActivityDelegate a) {
		super(a.getContext());
		this.a = a;
		setClickable(true);
		setContentDescription("Bekleme saati: uyandırmak için dokunun");
		setOnClickListener(v -> {
			touched();
			hide();
		});
		setVisibility(GONE);
		setElevation(dp(12)); // sol sütun ve sayfa çubuğu (13) üstte kalır
		setOutlineProvider(null); // zemin dolu: gölge kenarda siyah çizgi bırakmasın
	}

	// ---- ayarlar ----

	private static SharedPreferences prefs(Context ctx) {
		return YoldaStyle.prefs(ctx);
	}

	/** Kaç dakika sonra (0: kapalı). */
	public static int minutes(Context ctx) {
		return prefs(ctx).getInt(PREF, 0);
	}

	/** Menü: Kapalı → 1 → 2 → 5 → 10 dk → Kapalı. */
	public static int nextMinutes(Context ctx) {
		int cur = minutes(ctx), i = 0;
		while ((i < MINUTES.length) && (MINUTES[i] != cur)) i++;
		int n = MINUTES[(i + 1) % MINUTES.length];
		prefs(ctx).edit().putInt(PREF, n).apply();
		touched();
		return n;
	}

	public static boolean simpleFace(Context ctx) {
		return "simple".equals(prefs(ctx).getString(FACE, "classic"));
	}

	/** Ayar penceresi: süreyi doğrudan seç (0: kapalı). */
	public static void setMinutes(Context ctx, int min) {
		prefs(ctx).edit().putInt(PREF, min).apply();
		touched();
	}

	public static int[] minuteOptions() {
		return MINUTES.clone();
	}

	public static void setSimpleFace(Context ctx, boolean simple) {
		prefs(ctx).edit().putString(FACE, simple ? "simple" : "classic").apply();
	}

	/** Müzik çalarken düzen: off / strip (varsayılan) / ring / side. */
	public static String mediaMode(Context ctx) {
		String m = prefs(ctx).getString(MEDIA, "strip");
		for (String s : MEDIA_MODES) if (s.equals(m)) return m;
		return "strip";
	}

	public static void setMediaMode(Context ctx, String mode) {
		prefs(ctx).edit().putString(MEDIA, mode).apply();
	}

	/** Gece modu: auto (hava kararınca) / on / off. Eski "Gece karart" anahtarı kapalıysa off. */
	public static final String[] NIGHT_MODES = {"auto", "on", "off"};
	public static final String[] NIGHT_NAMES = {"Otomatik", "Hep açık", "Kapalı"};

	public static String nightMode(Context ctx) {
		String m = prefs(ctx).getString(NIGHT_MODE, null);
		for (String s : NIGHT_MODES) if (s.equals(m)) return m;
		return prefs(ctx).getBoolean(NIGHT, true) ? "auto" : "off";
	}

	public static void setNightMode(Context ctx, String mode) {
		flipped = null;
		prefs(ctx).edit().putString(NIGHT_MODE, mode).apply();
	}

	/** Saatteki düğmeyle verilen geçici karar; hava kararınca / aydınlanınca ayara döner. */
	@Nullable
	private static Boolean flipped;
	private static boolean flippedAt;

	/** Saat şu an gece modunda mı. */
	public static boolean night(Context ctx) {
		boolean dark = YoldaStyle.isNight(ctx);
		if ((flipped != null) && (flippedAt == dark)) return flipped;
		flipped = null;
		String m = nightMode(ctx);
		return "on".equals(m) || ("auto".equals(m) && dark);
	}

	private void flipNight() {
		Context ctx = getContext();
		boolean to = !night(ctx);
		flipped = to;
		flippedAt = YoldaStyle.isNight(ctx);
		me.aap.fermata.ui.fragment.YoldaLog.add("Bekleme saati: " + (to ? "gece modu" : "gündüz modu") + " (düğmeyle)");
		touched();
		slowAt = 0;
		applyNight(to);
		invalidate();
	}

	/** Gece modunda bütün ekran kararır: zemin siyaha yaklaşır, sol sütun loşlaşır. */
	private void applyNight(boolean on) {
		YoldaGlow gl = YoldaGlow.of(a.findViewById(R.id.main_activity));
		if (gl != null) gl.setNight(on);
		View rail = a.getYoldaRail();
		float to = on ? 0.62f : 1f;
		if ((rail != null) && (rail.getAlpha() != to)) rail.setAlpha(to);
	}

	/** Görünüm: cam kadran (varsayılan) ya da canlı yol sahnesi. */
	public static boolean roadScene(Context ctx) {
		return "road".equals(prefs(ctx).getString(SCENE, "glass"));
	}

	public static void setRoadScene(Context ctx, boolean on) {
		prefs(ctx).edit().putString(SCENE, on ? "road" : "glass").apply();
	}

	/** Ayar penceresi için kadran önizlemesi. */
	public static View preview(Context ctx, boolean simple, boolean night) {
		return new YoldaGlassDial.Preview(ctx, simple, night);
	}

	/** Testler için: süre dolmuş say (bir dakika beklemeden). */
	public static void expireForTest() {
		lastTouch = SystemClock.elapsedRealtime() - 3_600_000L;
	}

	/** Ayar panelindeki "Şimdi göster": süre dolmuş sayılır, ana sayfaya dönülünce saat hemen açılır. */
	public static void showSoon() {
		lastTouch = SystemClock.elapsedRealtime() - 3_600_000L;
		showSoonUntil = SystemClock.elapsedRealtime() + 10_000L;
	}

	/** "Şimdi göster"den sonraki birkaç saniyede dokunuş süreyi baştan almaz (paneli kapatan dokunuş). */
	private static long showSoonUntil;

	/** Kullanıcı ekrana dokundu: süre baştan. */
	public static void touched() {
		if (SystemClock.elapsedRealtime() < showSoonUntil) return;
		lastTouch = SystemClock.elapsedRealtime();
	}

	/** Telefonda açık ekran sayısı ve hepsinin kapandığı an (0: bu süreçte daha hiç kapanmadı). */
	private static int screens;
	private static long goneAt;

	/**
	 * Telefonda ekran açıldı / kapandı. Uygulamaya dönülünce süre baştan başlar: arka planda geçen dakikalar da sayılıyor,
	 * uygulama açılır açılmaz saat geliyordu (günlük 28 Ara 09:53). Ekran dönmesi (1,5 sn'den kısa) sayılmaz. Pencerenin
	 * kendi görünürlük bildirimi ekran durunca gelmediği için etkinlikten haber alınır.
	 */
	public static void screen(boolean on) {
		long now = SystemClock.elapsedRealtime();
		if (on) {
			if ((screens++ == 0) && ((goneAt == 0) || (now - goneAt > 1500))) touched();
		} else {
			screens = Math.max(0, screens - 1);
			if (screens == 0) goneAt = now;
		}
	}

	// ---- kurulum ----

	/**
	 * Etkinliğe kurar: saat (çalışma alanının üstünde) ve dokunuşları tüketmeden gören görünmez katman.
	 */
	public static void install(MainActivityDelegate a, ConstraintLayout host) {
		Context ctx = host.getContext();
		YoldaIdleClock c = new YoldaIdleClock(a);
		ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(0, 0);
		lp.startToStart = lp.endToEnd = lp.topToTop = lp.bottomToBottom = R.id.body_layout;
		lp.leftToLeft = lp.rightToRight = R.id.body_layout;
		host.addView(c, lp);
		// dokunuş gözcüsü: en üstte, her dokunuşu görür ama tüketmez (alttaki görünümler normal çalışır)
		View w = new View(ctx) {
			@SuppressLint("ClickableViewAccessibility")
			@Override
			public boolean dispatchTouchEvent(MotionEvent e) {
				if (e.getActionMasked() == MotionEvent.ACTION_DOWN) touched();
				return false;
			}
		};
		w.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
		w.setElevation(dp(ctx, 200));
		ConstraintLayout.LayoutParams wl = new ConstraintLayout.LayoutParams(0, 0);
		wl.startToStart = wl.endToEnd = wl.topToTop = wl.bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID;
		wl.leftToLeft = wl.rightToRight = ConstraintLayout.LayoutParams.PARENT_ID;
		host.addView(w, wl);
		c.post(c.tick);
	}

	/** Saat şu an ekranda mı. */
	static boolean isOpen(@Nullable View host) {
		return find(host) != null;
	}

	/** Üstteki görüşme şeridinin yeri (px): kadran ve düğmeler onun altında kalır (araç fotoğrafı 28 Ara). */
	static void setTopSpace(@Nullable View host, int px) {
		YoldaIdleClock c = null; // kapalıyken de: şerit çoğu kez saatten önce geliyor
		if (host instanceof android.view.ViewGroup g)
			for (int i = 0; i < g.getChildCount(); i++) if (g.getChildAt(i) instanceof YoldaIdleClock k) c = k;
		if ((c == null) || !(c.getLayoutParams() instanceof ConstraintLayout.LayoutParams lp) || (lp.topMargin == px)) return;
		lp.topMargin = px;
		c.setLayoutParams(lp);
	}

	private final Runnable tick = new Runnable() {
		@Override
		public void run() {
			if (!isAttachedToWindow()) return;
			check();
			postDelayed(this, (getVisibility() == VISIBLE) ? 1000 : 2000);
		}
	};

	/** Açılma / kapanma koşulları. */
	private void check() {
		Context ctx = getContext();
		int min = minutes(ctx);
		long now = SystemClock.elapsedRealtime();
		// Kapanış sürüyor (0,2 sn): bu arada saat hâlâ "görünür" sayılıyor, denetim az önce geri açılan ana ekranı yeniden
		// gizliyordu; saat gidince ekran boş kalıyordu (telefon günlüğü 27 Ara 00:55:23, v2-415)
		if (closingAt != 0) {
			if (now - closingAt > 700) closed(); // kapanış animasyonu yarıda kaldıysa saat ekranda asılı kalmasın
			return;
		}
		// araç hareket ederken de açılır (kullanıcı isteği: sürüşte de saat; dokunarak uyandırır)
		String why = (min <= 0) ? "kapalı" : blockReason();
		if (getVisibility() == VISIBLE) {
			if (why != null) {
				me.aap.fermata.ui.fragment.YoldaLog.add("Bekleme saati kapandı: " + why);
				hide();
			} else {
				keepPageShown();
				keepBodyHidden();
				YoldaArt.refresh(a);
				YoldaGlow gl = YoldaGlow.of(a.findViewById(R.id.main_activity)); // zemin çalan kapağın renginde
				if (gl != null) gl.setClock(YoldaArt.current());
				applyNight(night(ctx));
				slowAt = 0;
				invalidate();
			}
			return;
		}
		// açılırken: konuşma sürüyorsa bekle (kapatmaz; yalnız açılmayı erteler)
		if (!a.isCarActivity() && (screens == 0)) return; // telefonda arka planda açılmaz
		if ((why == null) && !YoldaSpeak.isSpeaking() && (now - lastTouch >= min * 60_000L)) show();
	}

	/** Saati engelleyen ekran durumu (null: yok): ana ekran dışı, kart içi, video, sesli komut. */
	@Nullable
	private String blockReason() {
		try {
			if (a.getActiveFragmentId() != R.id.home_fragment) return "başka sayfa";
			if (a.yoldaHomeInner()) return "kart içi";
			if (YoldaWake.assistantBusy) return "sesli komut";
			BodyLayout b = a.getBody();
			if ((b == null) || !b.isFrameMode()) return "video / tam ekran";
			return null;
		} catch (Throwable ex) {
			return "hata " + ex.getClass().getSimpleName();
		}
	}

	private void show() {
		closingAt = 0;
		me.aap.fermata.ui.fragment.YoldaLog.add("Bekleme saati açıldı");
		showSoonUntil = 0;
		shownAt = SystemClock.elapsedRealtime();
		dial = null; // görünüm (Klasik / Liquid / Metal) değişmiş olabilir
		java.util.Arrays.fill(edges, null);
		slowAt = 0;
		if (roadScene(getContext())) road = YoldaRoad.on(this, a.isYoldaRailVisible() ? (YoldaGlass.liquid(getContext()) ? 32 : 26) : 0,
				YoldaRoad.CLOCK, 0, 0, a.isCarActivity());
		else {
			road = null;
			setBackground(null);
		}
		applyNight(night(getContext()));
		spill(true);
		setAlpha(0f);
		setVisibility(VISIBLE);
		animate().alpha(1f).setDuration(600).start();
		BodyLayout b = a.getBody();
		// kartlar saatin arkasında görünmesin; solunca gizle: video yüzeyi (duraklatılmış TV) saydamlıktan
		// etkilenmiyor, saatin altında siyah şerit kalıyordu (araç fotoğrafı, 10 Ara)
		// Pano'daki küçük ekranda YouTube (Music) sayfası varsa gövde yalnız saydamlaşır, gizlenmez: gizli web
		// görünümünde Android videoyu duraklatıyor, saat her açılışında müzik duruyor, sıradakine de geçmiyordu
		// (araç günlüğü 20 Ara, v2-351)
		if ((b != null) && holdsPage(b)) me.aap.fermata.ui.fragment.YoldaLog.add("Bekleme saati: YouTube sayfası Pano'da, gövde gizlenmedi (müzik sürsün)");
		if (b != null) b.animate().alpha(0f).setDuration(600).withEndAction(() -> {
			if ((getVisibility() == VISIBLE) && !holdsPage(b)) b.setVisibility(INVISIBLE);
		}).start();
		post(this::logCovering);
		post(this::hideUnder);
		YoldaNavStrip.sync(a); // yol tarifi varsa şerit alta, yazıların yerine
	}

	/**
	 * Saat açıkken YouTube sayfası Pano'daki küçük ekrana sonradan taşınırsa (araç bağlanınca saat önce açılıyor,
	 * sayfa birkaç saniye sonra geliyor) gizli gövdenin içinde kalıyordu: Android videoyu duraklatıyor, müzik her
	 * şarkıda duruyordu (araç günlüğü 20 Ara, v2-352). Saat açıkken her turda bakılır; sayfayı içeren görünüm
	 * yeniden görünür yapılır (gövde saydam kalır, saat yine üstte).
	 */
	void keepPageShown() {
		try {
			BodyLayout b = a.getBody();
			boolean fixed = false;
			if ((b != null) && (b.getVisibility() != VISIBLE) && holdsPage(b)) {
				b.setVisibility(VISIBLE);
				fixed = true;
			}
			for (View c : hiddenUnder) {
				if ((c.getVisibility() == INVISIBLE) && holdsPage(c)) {
					c.setVisibility(VISIBLE);
					fixed = true;
				}
			}
			if (fixed) me.aap.fermata.ui.fragment.YoldaLog.add(
					"Bekleme saati: YouTube sayfası sonradan Pano'ya geldi, görünür yapıldı (müzik sürsün)");
		} catch (Throwable ignore) {
		}
	}

	/** {@code v} YouTube'un web görünümünü (Pano'ya taşınmış olsa da) içeriyor mu (ya da kendisi mi). */
	static boolean holdsPage(@Nullable View v) {
		if (v == null) return false;
		View p = YoldaTubeInline.page();
		while (p != null) {
			if (p == v) return true;
			p = (p.getParent() instanceof View pv) ? pv : null;
		}
		return false;
	}

	/**
	 * Saat açıkken gövdeyi başkası görünür yaptıysa yeniden gizler: büyük oynatıcı kapanırken gövdeyi görünür yapıyor,
	 * içindeki video yüzeyi saydamlıktan etkilenmediği için saatin altında siyah şerit kalıyordu (araç fotoğrafı,
	 * 21 Ara). YouTube sayfası gövdedeyse dokunulmaz (müzik sürsün).
	 */
	void keepBodyHidden() {
		try {
			BodyLayout b = a.getBody();
			if ((getVisibility() != VISIBLE) || (closingAt != 0) || (b == null) || (b.getVisibility() != VISIBLE) || holdsPage(b)) return;
			if (b.getAlpha() > 0.05f) return; // saat açılırken solma sürüyor / gövde gerçekten görünüyor
			b.setVisibility(INVISIBLE);
			me.aap.fermata.ui.fragment.YoldaLog.add("Bekleme saati: gövde yeniden görünür olmuştu, gizlendi (siyah şerit kalmasın)");
		} catch (Throwable ignore) {
		}
	}

	/** Büyük oynatıcı gibi üstteki bir katman kapandı: saat açıksa altını yeniden toparlar. */
	public static void overlayClosed(MainActivityDelegate a) {
		try {
			YoldaIdleClock c = find(a.findViewById(R.id.main_activity));
			if (c != null) c.keepBodyHidden();
		} catch (Throwable ignore) {
		}
	}

	/** Saat açılırken gizlenen, saatin altında kalan görünümler (kapanınca geri açılır). */
	private final java.util.List<View> hiddenUnder = new java.util.ArrayList<>();

	/**
	 * Saatin altında kalan, gövde dışındaki görünümleri gizler: saat yarı saydam, müzikten ana sayfaya geçince
	 * altından siyah bir şerit ve yuvarlak "←" düğmesi görünüyordu (araç fotoğrafı, 11 Ara). Gizlenenler adlarıyla
	 * günlüğe yazılır.
	 */
	private void hideUnder() {
		try {
			if ((getVisibility() != VISIBLE) || !(getParent() instanceof android.view.ViewGroup g)) return;
			android.graphics.Rect mine = new android.graphics.Rect(), o = new android.graphics.Rect();
			if (!getGlobalVisibleRect(mine)) return;
			BodyLayout b = a.getBody();
			int myIdx = g.indexOfChild(this);
			StringBuilder sb = new StringBuilder();
			for (int i = 0; i < myIdx; i++) {
				View c = g.getChildAt(i);
				if ((c == b) || (c.getVisibility() != VISIBLE) || (c.getZ() > getZ()) || (c.getWidth() == 0)) continue;
				if (c.getWidth() >= g.getWidth()) continue; // tam ekran katmanlar (dokunuş gözcüsü vb.)
				if (holdsPage(c)) continue; // YouTube sayfası gizlenirse müzik durur
				if (!c.getGlobalVisibleRect(o) || !android.graphics.Rect.intersects(mine, o)) continue;
				c.setVisibility(INVISIBLE);
				hiddenUnder.add(c);
				String n = c.getClass().getSimpleName();
				try {
					if (c.getId() != NO_ID) n += " " + getResources().getResourceEntryName(c.getId());
				} catch (Throwable ignore) {
				}
				sb.append(sb.length() > 0 ? ", " : "").append(n).append(' ').append(o.toShortString());
			}
			if (sb.length() > 0) me.aap.fermata.ui.fragment.YoldaLog.add("Bekleme saati altında gizlendi: " + sb);
		} catch (Throwable ignore) {
		}
	}

	private void showUnder() {
		for (View c : hiddenUnder) {
			// başkası bu arada kapattıysa (GONE) dokunma
			if (c.getVisibility() == INVISIBLE) c.setVisibility(VISIBLE);
		}
		hiddenUnder.clear();
	}

	/** Tanı: saatin üstünde kalan görünümler (saatle aynı alanda, ondan yüksekte). */
	private void logCovering() {
		try {
			if (!(getParent() instanceof android.view.ViewGroup g)) return;
			android.graphics.Rect mine = new android.graphics.Rect(), o = new android.graphics.Rect();
			getGlobalVisibleRect(mine);
			StringBuilder sb = new StringBuilder();
			for (int i = 0; i < g.getChildCount(); i++) {
				View c = g.getChildAt(i);
				if ((c == this) || !c.isShown() || (c.getAlpha() < 0.05f) || (c.getWidth() == 0)) continue;
				if ((c.getZ() < getZ()) && (g.indexOfChild(c) < g.indexOfChild(this))) continue;
				if (!c.getGlobalVisibleRect(o) || !android.graphics.Rect.intersects(mine, o)) continue;
				if (c.getWidth() >= g.getWidth()) continue; // dokunuş gözcüsü gibi tam ekran saydam katmanlar
				CharSequence cd = c.getContentDescription();
				sb.append(sb.length() > 0 ? ", " : "").append(c.getClass().getSimpleName())
						.append((cd != null) ? (" \"" + cd + "\"") : "").append(' ').append(o.toShortString());
			}
			if (sb.length() > 0) me.aap.fermata.ui.fragment.YoldaLog.add("Bekleme saati üstünde: " + sb);
		} catch (Throwable ignore) {
		}
	}

	private void restoreBody() {
		showUnder();
		BodyLayout b = a.getBody();
		if (b != null) {
			b.animate().cancel();
			b.setVisibility(VISIBLE);
			// sesli asistan açıldığı için kapanıyorsa sayfa çekik kalır, asistan bitince o geri getirir
			if (VoiceGlowView.held(getParent(), null)) b.setAlpha(0f);
			else b.animate().alpha(1f).setDuration(200).start();
		}
	}

	/** Kapanışın başladığı an (0: kapanmıyor). */
	private long closingAt;

	private void closed() {
		if (closingAt == 0) return;
		closingAt = 0;
		animate().cancel();
		setVisibility(GONE);
		spill(false);
		BodyLayout b = a.getBody();
		if ((b != null) && (b.getVisibility() == INVISIBLE) && !YoldaNowPlaying.isShown(a)) b.setVisibility(VISIBLE);
		YoldaNavStrip.sync(a); // şerit yeniden başlığa / üste
	}

	/** Testler için: ekrana dokunup saati kapat; aynı anda saniyelik denetim de çalışsın. */
	public static boolean wakeForTest(@Nullable View host) {
		YoldaIdleClock c = find(host);
		if (c == null) return false;
		c.performClick();
		c.check();
		c.keepBodyHidden();
		return true;
	}

	@Override
	protected void onDetachedFromWindow() {
		if (getVisibility() == VISIBLE) applyNight(false);
		showUnder();
		BodyLayout b = a.getBody();
		if (b != null) {
			b.setAlpha(1f);
			b.setVisibility(VISIBLE);
		}
		super.onDetachedFromWindow();
	}

	/** Kadranın ışığı çalışma alanının kenarında kesilmesin: saat açıkken sol sütunun altına da taşar. */
	private void spill(boolean on) {
		clipHost(a, on);
	}

	/** Ekranın kökü taşanı keser mi: saat, arama şeridi ya da tam sayfa harita varken kesmez (harita sütunun kenarında kesiliyordu). */
	static void clipHost(MainActivityDelegate a, boolean clock) {
		if (a.findViewById(R.id.main_activity) instanceof android.view.ViewGroup g)
			g.setClipChildren(!clock && !YoldaCallScreen.stripShown(a) && !me.aap.fermata.ui.fragment.NavFragment.spreads(a));
	}

	/** Harita kendi sayfasına çekildi. */
	public static void clipHost(MainActivityDelegate a) {
		clipHost(a, isOpen(a.findViewById(R.id.main_activity)));
	}

	/** Solarken de ışık taşabilsin (ayrı katmana çizilince görünümün kenarında kesilir). */
	@Override
	public boolean hasOverlappingRendering() {
		return false;
	}

	private void hide() {
		if ((getVisibility() != VISIBLE) || (closingAt != 0)) return;
		closingAt = SystemClock.elapsedRealtime();
		YoldaGlow gl = YoldaGlow.of(a.findViewById(R.id.main_activity));
		if (gl != null) gl.setClock(null);
		applyNight(false);
		restoreBody();
		animate().alpha(0f).setDuration(200).withEndAction(this::closed).start();
	}

	/** YouTube sayfası Pano'daki küçük ekrana taşındı: saat açıksa sayfa gizli kalmasın (bkz. {@link #keepPageShown}). */
	public static void pageMoved(@Nullable View host) {
		if (!(host instanceof android.view.ViewGroup g)) return;
		for (int i = 0; i < g.getChildCount(); i++)
			if ((g.getChildAt(i) instanceof YoldaIdleClock c) && (c.getVisibility() == VISIBLE)) c.keepPageShown();
	}

	// ---- test kancaları (emülatörde müzik çalmadan düzenleri denemek için) ----

	@Nullable
	private static volatile String[] testMedia;
	private static volatile boolean testPlaying;
	private static final java.util.List<Integer> testActs = new java.util.concurrent.CopyOnWriteArrayList<>();

	/** Testler için: çalan varmış gibi göster (null: gerçek oturum). Düğmeler çalana değil test listesine yazar. */
	public static void mediaForTest(@Nullable String title, @Nullable String sub) {
		testMedia = (title == null) ? null : new String[]{title, (sub == null) ? "" : sub};
		testPlaying = true;
		testActs.clear();
	}

	/** Testler için: basılan düğmeler (0 önceki, 1 oynat/duraklat, 2 sonraki). */
	public static java.util.List<Integer> actionsForTest() {
		return new java.util.ArrayList<>(testActs);
	}

	@Nullable
	private static YoldaIdleClock find(@Nullable View host) {
		if (!(host instanceof android.view.ViewGroup g)) return null;
		for (int i = 0; i < g.getChildCount(); i++)
			if ((g.getChildAt(i) instanceof YoldaIdleClock c) && (c.getVisibility() == VISIBLE)) return c;
		return null;
	}

	/** Testler için: üç düğmenin yerleri (sol, üst, sağ, alt ×3; px), sonra saatin genişliği ve yüksekliği; düğme yoksa null. */
	@Nullable
	public static float[] buttonsForTest(@Nullable View host) {
		YoldaIdleClock c = find(host);
		if ((c == null) || c.btn[1].isEmpty()) return null;
		float[] r = new float[14];
		for (int i = 0; i < 3; i++) {
			r[i * 4] = c.btn[i].left;
			r[i * 4 + 1] = c.btn[i].top;
			r[i * 4 + 2] = c.btn[i].right;
			r[i * 4 + 3] = c.btn[i].bottom;
		}
		r[12] = c.getWidth();
		r[13] = c.getHeight();
		return r;
	}

	/** Testler için: son çizilen müzik düzeni (dar alanda yan yana yerine şerit). */
	@Nullable
	public static String drawnModeForTest(@Nullable View host) {
		YoldaIdleClock c = find(host);
		return (c == null) ? null : c.drawnMode;
	}

	/** Testler için: düğmeye gerçek dokunuş olayıyla bas (aşağı + yukarı). */
	public static boolean tapForTest(@Nullable View host, int i) {
		YoldaIdleClock c = find(host);
		if ((c == null) || c.btn[i].isEmpty()) return false;
		long t = SystemClock.uptimeMillis();
		float x = c.btn[i].centerX(), y = c.btn[i].centerY();
		MotionEvent d = MotionEvent.obtain(t, t, MotionEvent.ACTION_DOWN, x, y, 0);
		MotionEvent u = MotionEvent.obtain(t, t + 60, MotionEvent.ACTION_UP, x, y, 0);
		c.dispatchTouchEvent(d);
		c.dispatchTouchEvent(u);
		d.recycle();
		u.recycle();
		return true;
	}

	/** Testler için: saat görünüyor mu. */
	public static boolean isShowing(@Nullable View host) {
		if (!(host instanceof android.view.ViewGroup g)) return false;
		for (int i = 0; i < g.getChildCount(); i++)
			if ((g.getChildAt(i) instanceof YoldaIdleClock c) && (c.getVisibility() == VISIBLE)) return true;
		return false;
	}

	// ---- müzik düğmeleri ----

	/** Önceki, oynat/duraklat, sonraki: son çizimdeki yerleri (boş: gösterilmiyor). */
	private final RectF[] btn = {new RectF(), new RectF(), new RectF()};
	/** Son çizilen düzen (off / strip / ring / side). */
	private String drawnMode = "off";
	private int pressed = -1;

	/** Testler için: gece modu düğmesine bas; düğme çizilmediyse false. */
	public static boolean tapNightForTest(@Nullable View host) {
		YoldaIdleClock c = find(host);
		if ((c == null) || c.chip.isEmpty()) return false;
		long t = SystemClock.uptimeMillis();
		MotionEvent d = MotionEvent.obtain(t, t, MotionEvent.ACTION_DOWN, c.chip.centerX(), c.chip.centerY(), 0);
		MotionEvent u = MotionEvent.obtain(t, t + 60, MotionEvent.ACTION_UP, c.chip.centerX(), c.chip.centerY(), 0);
		c.dispatchTouchEvent(d);
		c.dispatchTouchEvent(u);
		d.recycle();
		u.recycle();
		return true;
	}

	private static final int CHIP = 3;

	private int hit(float x, float y) {
		if (onChip(x, y)) return CHIP;
		float pad = dp(6);
		for (int i = 0; i < 3; i++) {
			RectF b = btn[i];
			if (!b.isEmpty() && (x >= b.left - pad) && (x <= b.right + pad) && (y >= b.top - pad) && (y <= b.bottom + pad))
				return i;
		}
		return -1;
	}

	@SuppressLint("ClickableViewAccessibility")
	@Override
	public boolean onTouchEvent(MotionEvent e) {
		switch (e.getActionMasked()) {
			case MotionEvent.ACTION_DOWN -> {
				pressed = hit(e.getX(), e.getY());
				if (pressed >= 0) {
					invalidate();
					return true;
				}
			}
			case MotionEvent.ACTION_MOVE -> {
				if (pressed >= 0) return true;
			}
			case MotionEvent.ACTION_UP -> {
				if (pressed >= 0) {
					int was = pressed;
					pressed = -1;
					invalidate();
					if (hit(e.getX(), e.getY()) == was) act(was);
					return true;
				}
			}
			case MotionEvent.ACTION_CANCEL -> {
				if (pressed >= 0) {
					pressed = -1;
					invalidate();
					return true;
				}
			}
			default -> {
			}
		}
		return super.onTouchEvent(e); // düğme dışı: dokununca saat kapanır
	}

	private void act(int i) {
		if (i == CHIP) {
			flipNight();
			return;
		}
		touched();
		slowAt = 0; // düğmenin sonucu hemen görünsün
		String[] n = {"önceki", "oynat / duraklat", "sonraki"};
		me.aap.fermata.ui.fragment.YoldaLog.add("Bekleme saati düğmesi: " + n[i]);
		if (testMedia != null) {
			testActs.add(i);
			if (i == 1) testPlaying = !testPlaying;
			invalidate();
			return;
		}
		try {
			MediaSessionCallback cb = a.getMediaSessionCallback();
			if (i == 0) cb.onSkipToPrevious();
			else if (i == 1) YoldaNowPlaying.togglePlay(a);
			else cb.onSkipToNext();
		} catch (Throwable ex) {
			me.aap.fermata.ui.fragment.YoldaLog.add("Bekleme saati düğmesi çalışmadı: " + ex);
		}
		Runnable again = () -> {
			slowAt = 0;
			invalidate();
		};
		postDelayed(again, 300);
		postDelayed(again, 1200);
	}

	/** Saatte gösterilecek çalan: ad, alt bilgi, çalıyor mu, ilerleme (0–1, bilinmiyorsa -1), kapak. */
	private record Media(String title, String sub, boolean playing, float progress, @Nullable String art,
											 @Nullable Bitmap bmp) {
	}

	/** Çalan ya da duraklatılmış bir şey yoksa null. */
	@Nullable
	private Media media() {
		String[] tm = testMedia;
		if (tm != null) return new Media(tm[0], tm[1], testPlaying, 0.38f, null, null);
		try {
			MediaSessionCallback cb = a.getMediaSessionCallback();
			MediaLib.PlayableItem pi = a.getCurrentPlayable();
			YoldaNowPlaying.External ext = YoldaNowPlaying.external(cb);
			boolean web = me.aap.fermata.ui.fragment.YoldaMusicPlayer.playingViaYoutube();
			boolean playing = cb.isPlaying() || me.aap.fermata.ui.fragment.YoldaMusicPlayer.webPlaying();
			if (!playing && !web && ((pi == null) || YoldaNowPlaying.isStopped(cb))) return null;
			if ((pi == null) && (ext == null)) return null;
			var md = cb.getYoldaMetadata();
			String t = YoldaNowPlaying.titleOf(cb);
			if (TextUtils.isEmpty(t) && (pi != null)) t = pi.getName();
			String sub = (ext != null) ? ext.track().artist() : YoldaNowPlaying.metaSub(md);
			float pr = -1;
			double[] wp = me.aap.fermata.ui.fragment.YoldaMusicPlayer.webProgress();
			if (wp != null) pr = (float) (wp[0] / wp[1]);
			else {
				long dur = YoldaNowPlaying.durationOf(pi);
				if (dur > 0) pr = Math.min(1f, YoldaNowPlaying.positionOf(cb) / (float) dur);
			}
			String art = (ext != null) ? ext.track().thumb() : YoldaNowPlaying.metaArtUri(md);
			return new Media((t == null) ? "" : t, (sub == null) ? "" : sub, playing, pr, art, YoldaNowPlaying.metaBitmap(md));
		} catch (Throwable ex) {
			return null;
		}
	}

	@Nullable
	private Bitmap cover;
	@Nullable
	private String coverKey;

	/** Kapak: oturumdaki resim, yoksa adresten bir kez yüklenir. */
	@Nullable
	private Bitmap coverOf(Media m) {
		YoldaArt.Art art = YoldaArt.current(); // bütün görünümlerin ortak kapağı
		if (art != null) return art.bmp();
		if (m.bmp() != null) return m.bmp();
		String u = m.art();
		if (u == null) return null;
		if (!u.equals(coverKey)) {
			coverKey = u;
			cover = null;
			try {
				a.getLib().getBitmap(u, true, true).main().onCompletion((b, err) -> {
					if (u.equals(coverKey)) {
						cover = b;
						invalidate();
					}
				});
			} catch (Throwable ignore) {
			}
		}
		return cover;
	}

	private final android.util.SparseArray<Drawable> icons = new android.util.SparseArray<>();

	private void icon(Canvas cv, int res, float cx, float cy, float size, int color) {
		Drawable d = icons.get(res);
		if (d == null) {
			d = androidx.core.content.ContextCompat.getDrawable(getContext(), res);
			if (d == null) return;
			d = d.mutate();
			icons.put(res, d);
		}
		d.setTint(color);
		int h = Math.round(size / 2);
		d.setBounds(Math.round(cx) - h, Math.round(cy) - h, Math.round(cx) + h, Math.round(cy) + h);
		d.draw(cv);
	}

	/** Liquid görünümde düğme ve şeridin ışıklı kenarı (boyut değişmedikçe yeniden kurulmaz). */
	private final YoldaGlass.Edge[] edges = new YoldaGlass.Edge[6];

	private void glassEdge(Canvas cv, int slot, RectF b, float rad, float k) {
		if (!YoldaGlass.liquid(getContext())) return;
		if (edges[slot] == null) edges[slot] = new YoldaGlass.Edge(getContext());
		edges[slot].draw(cv, b, rad, k);
	}

	/** Üç yuvarlak düğme yan yana, ortası {@code cx, cy}. */
	private void buttons(Canvas cv, float cx, float cy, float small, float big, float gap, boolean playing, int ink,
											 int accent, float k) {
		float x0 = cx - big / 2 - gap - small, x2 = cx + big / 2 + gap;
		btn[0].set(x0, cy - small / 2, x0 + small, cy + small / 2);
		btn[1].set(cx - big / 2, cy - big / 2, cx + big / 2, cy + big / 2);
		btn[2].set(x2, cy - small / 2, x2 + small, cy + small / 2);
		p.setShader(null);
		p.setStyle(Paint.Style.FILL);
		accent = YoldaGlass.primary(getContext(), accent);
		for (int i = 0; i < 3; i++) {
			RectF b = btn[i];
			int bg = (i == 1) ? alpha(accent, (pressed == 1 ? 0.75f : 1f) * k) : alpha(0xFFFFFFFF, pressed == i ? 0.22f : 0.11f);
			p.setColor(bg);
			cv.drawCircle(b.centerX(), b.centerY(), b.width() / 2, p);
			glassEdge(cv, i, b, b.width() / 2, k);
		}
		int res1 = playing ? R.drawable.yi_pause : R.drawable.yi_play;
		// açık vurguda (beyaz tema) beyaz simge görünmüyordu: zemin açıksa koyu simge
		int onAccent = (androidx.core.graphics.ColorUtils.calculateLuminance(accent | 0xFF000000) > 0.5) ? 0xFF2A1F28 : 0xFFFFFFFF;
		icon(cv, R.drawable.yi_prev, btn[0].centerX(), btn[0].centerY(), small * 0.42f, alpha(ink, k));
		icon(cv, res1, btn[1].centerX(), btn[1].centerY(), big * 0.42f, alpha(onAccent, k));
		icon(cv, R.drawable.yi_next, btn[2].centerX(), btn[2].centerY(), small * 0.42f, alpha(ink, k));
	}

	/** Kapak kutusu: resim yoksa renk geçişli zemin ve nota simgesi. */
	private void coverBox(Canvas cv, RectF box, float rad, @Nullable Bitmap b, float k) {
		p.setStyle(Paint.Style.FILL);
		p.setColor(alpha(0xFFFFFFFF, k));
		if ((b != null) && !b.isRecycled() && (b.getWidth() > 0) && (b.getHeight() > 0)) {
			if ((shaderOf != b) || (coverShader == null)) { // her karede yeniden kurulmaz
				shaderOf = b;
				coverShader = new BitmapShader(b, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
			}
			BitmapShader sh = coverShader;
			float sc = Math.max(box.width() / b.getWidth(), box.height() / b.getHeight());
			Matrix m = new Matrix();
			m.setScale(sc, sc);
			m.postTranslate(box.centerX() - b.getWidth() * sc / 2, box.centerY() - b.getHeight() * sc / 2);
			sh.setLocalMatrix(m);
			p.setShader(sh);
			cv.drawRoundRect(box, rad, rad, p);
			p.setShader(null);
			return;
		}
		p.setShader(new LinearGradient(box.left, box.top, box.right, box.bottom,
				YoldaMetal.on(getContext()) ? YoldaMetal.tone(getContext()).lo() : 0xFF7A5566,
				YoldaMetal.on(getContext()) ? YoldaMetal.tone(getContext()).deep() : 0xFF3D2F3A, Shader.TileMode.CLAMP));
		cv.drawRoundRect(box, rad, rad, p);
		p.setShader(null);
		icon(cv, R.drawable.yi_music, box.centerX(), box.centerY(), box.width() * 0.42f, alpha(0xFFFFFFFF, 0.85f * k));
	}

	private final TextPaint tp = new TextPaint(Paint.ANTI_ALIAS_FLAG);

	/** Tek satır: sığmazsa önce harfler küçülür (en çok beşte bir), yine sığmazsa "…" ile kısalır. */
	private void line(Canvas cv, String s, float x, float y, float maxW, float sizeSp, boolean bold, int color,
										Paint.Align al) {
		tp.setTextSize(sp(sizeSp));
		tp.setTypeface(bold ? Typeface.create(Typeface.DEFAULT, Typeface.BOLD) : Typeface.DEFAULT);
		tp.setColor(color);
		tp.setTextAlign(al);
		float need = tp.measureText(s);
		if ((need > maxW) && (maxW > 0)) tp.setTextSize(sp(sizeSp) * Math.max(0.8f, (maxW - 2) / need));
		CharSequence t = TextUtils.ellipsize(s, tp, Math.max(0, maxW), TextUtils.TruncateAt.END);
		tp.setShadowLayer(dp(3), 0, dp(1), 0x99000000); // ışık izlerinin üstünde de okunsun
		cv.drawText(t, 0, t.length(), x, y, tp);
		tp.clearShadowLayer();
	}

	private void progressBar(Canvas cv, float l, float t, float r, float pr, int accent, float k) {
		p.setShader(null);
		p.setStyle(Paint.Style.FILL);
		RectF b = new RectF(l, t, r, t + dp(4));
		p.setColor(alpha(0xFFFFFFFF, 0.16f * k));
		cv.drawRoundRect(b, dp(2), dp(2), p);
		if (pr <= 0) return;
		wavePen(dp(4), alpha(accent, k));
		wave.draw(cv, p, l + dp(2), l + (r - l) * Math.min(1f, pr), t + dp(2), dp(3.5f), dp(24));
		p.setStyle(Paint.Style.FILL);
	}

	// ---- çizim ----

	/** Dalga saniyede 15 kez çizer: ağır bilgiler (çalan, tema, gece) saniyede bir okunur. */
	private long slowAt;
	private boolean slowNight;
	private int slowSignal;
	@Nullable
	private Media slowMedia;
	private String slowDate = "", slowDay = "", slowDate2 = "";
	@Nullable
	private String slowPark;
	private long parkReadAt;
	private final YoldaWave.Line wave = new YoldaWave.Line();
	@Nullable
	private Bitmap shaderOf;
	@Nullable
	private BitmapShader coverShader;

	private void readSlow(Context ctx) {
		long now = SystemClock.elapsedRealtime();
		if ((slowAt != 0) && (now - slowAt < 1000)) return;
		slowAt = now;
		slowNight = night(ctx);
		slowSignal = YoldaStyle.signal(ctx);
		slowMedia = "off".equals(mediaMode(ctx)) ? null : media();
		slowDate = dateLine();
		Locale tr = new Locale("tr");
		Date today = new Date();
		String dn = new SimpleDateFormat("EEEE", tr).format(today);
		slowDay = dn.isEmpty() ? dn : dn.substring(0, 1).toUpperCase(tr) + dn.substring(1);
		slowDate2 = new SimpleDateFormat("d MMMM", tr).format(today);
		if ((parkReadAt == 0) || (now - parkReadAt > 30_000)) { // "Park edildi · 2 sa 10 dk önce"; yolculuk sürerken yazmaz
			parkReadAt = now;
			double[] pk = (YoldaCarArt.isOn(ctx, YoldaCarArt.CARDS) && !me.aap.fermata.ui.fragment.YoldaRadar.tripActive()) ? me.aap.fermata.ui.fragment.YoldaRadar.park(ctx) : null;
			slowPark = (pk == null) ? null : ("Park edildi · " + me.aap.fermata.ui.fragment.YoldaCardStats.elapsed(System.currentTimeMillis() - (long) pk[2]) + " önce");
		}
	}

	/** Düzeltilmiş dalga çizgisinin kalemi. */
	private void wavePen(float width, int color) {
		p.setShader(null);
		p.setStyle(Paint.Style.STROKE);
		p.setStrokeCap(Paint.Cap.ROUND);
		p.setStrokeJoin(Paint.Join.ROUND);
		p.setStrokeWidth(width);
		p.setColor(color);
	}

	@Override
	protected void onDraw(@NonNull Canvas cv) {
		Context ctx = getContext();
		int w = getWidth(), h = getHeight();
		if ((w <= 0) || (h <= 0)) return;
		readSlow(ctx);
		if (road == null) {
			drawGlass(cv, w, h);
			return;
		}
		boolean night = slowNight;
		boolean simple = simpleFace(ctx);
		float k = night ? 0.84f : 1f; // gece: göz almayacak kadar loş, ama okunur (0.62 soluk çizgilere dönüyordu)
		int ink = night ? 0xFFE6DDD6 : 0xFFF5F2F6;
		// temanın vurgusu; gece loş kipte de tema rengi (önceden sabit kırmızı #C0463F), göz almasın diye biraz koyu
		int accent = night ? androidx.core.graphics.ColorUtils.blendARGB(slowSignal, 0xFF000000, 0.25f)
				: slowSignal;

		p.setShader(null);
		p.setStyle(Paint.Style.FILL);
		for (RectF bb : btn) bb.setEmpty();
		String mode = mediaMode(ctx);
		Media m = "off".equals(mode) ? null : slowMedia;
		boolean waving = (m != null) && (m.progress() > 0) && wave.step(m.playing() && (YoldaMotion.music() || ((testMedia != null) && YoldaMotion.calm())));
		if (waving) postInvalidateDelayed(YoldaMotion.pause(66));
		if (m == null) mode = "off";
		// yan yana için geniş alan gerekir (dikey telefonda şerit); araçtaki çalışma alanı ~560 dp
		if ("side".equals(mode) && (w < dp(480))) mode = "strip";
		drawnMode = mode;
		boolean playing = (m == null) && simple && isPlaying();
		// yol tarifi şeridi altta: "Uyandırmak için dokunun" yerine o durur, kadran şeridin üstünde kalır
		boolean nav = YoldaNavStrip.atBottom(a);
		float navH = nav ? dp(YoldaNavStrip.H_DP + 2 * YoldaNavStrip.GAP_DP) : 0;
		float hintH = nav ? (navH + dp(4)) : dp(2);
		boolean narrow = w < dp(520);
		// dar ve uzun alan (dikey telefon): şerit iki katlı, üstte ad, altta düğmeler (tek satırda ad "Gesi Bağla…" kalıyordu)
		boolean tall = narrow && (h > dp(600));
		float small = dp(narrow ? 52 : 60), big = dp(narrow ? 60 : 68), stripH = tall ? dp(156) : dp(84);
		// kadranın altındaki her şeyin yüksekliği (tarih satırı dahil)
		float below = switch (mode) {
			case "strip" -> dp(44) + stripH + hintH + dp(10);
			case "ring" -> dp(70) + big + hintH + dp(10);
			case "side" -> 0;
			default -> Math.max(dp(36) + hintH + (playing ? dp(30) : 0), navH + h * 0.30f); // altta yol ve araba görünsün
		};
		float sideGap = dp(28), colW = Math.max(dp(220), Math.min(dp(300), w * 0.42f));
		float areaW = "side".equals(mode) ? (w - colW - sideGap * 3) : w;
		float areaH = "side".equals(mode) ? (h - navH) : h;
		float region = "side".equals(mode) ? (areaH - dp(44)) : (h - below);
		float d = Math.min(areaW * 0.8f, region - dp(28));
		d = Math.max(dp(m != null ? 80 : 120), Math.min(d, dp(420)));
		float cx = "side".equals(mode) ? (sideGap + areaW / 2f) : (w / 2f);
		float cy = region / 2f + dp(6), R = d / 2f;

		// kadran
		float bottom = switch (mode) {
			case "strip" -> below;
			case "ring" -> below + dp(10);
			case "side" -> navH + dp(44);
			default -> navH + dp(44);
		};
		road.dial(cx, cy, R, bottom, "off".equals(mode));
		if (Math.abs(cx - shadeX) + Math.abs(cy - shadeY) + Math.abs(R - shadeR) > 0.5f || (dialShade == null)) {
			shadeX = cx;
			shadeY = cy;
			shadeR = R;
			dialShade = new RadialGradient(cx, cy - R * 0.25f, R * 1.25f, new int[]{0x8C1A1622, 0xB30D0A13, 0xD9070509},
					new float[]{0f, 0.65f, 1f}, Shader.TileMode.CLAMP);
		}
		p.setColor(0xFFFFFFFF);
		p.setShader(dialShade); // koyu cam: ibreler her gökyüzünde okunur
		cv.drawCircle(cx, cy, R, p);
		p.setShader(null);
		YoldaArt.Art lit = YoldaArt.current();
		int ring = YoldaMetal.on(ctx) ? YoldaMetal.tone(ctx).hi() : androidx.core.graphics.ColorUtils.blendARGB((lit != null) ? (lit.c1() | 0xFF000000) : accent, 0xFFFFFFFF, 0.35f);
		p.setStyle(Paint.Style.STROKE);
		p.setStrokeWidth(dp(9));
		p.setColor(alpha(ring, 0.16f * k));
		cv.drawCircle(cx, cy, R + dp(3), p);
		p.setStrokeWidth(dp(2.5f));
		p.setColor(alpha(ring, ("ring".equals(mode) ? 0.35f : 0.9f) * k));
		cv.drawCircle(cx, cy, R, p);
		if ("ring".equals(mode)) { // şarkının ilerlemesi kadranın çevresinde
			RectF ar = new RectF(cx - R + dp(3), cy - R + dp(3), cx + R - dp(3), cy + R - dp(3));
			p.setStrokeWidth(dp(5));
			p.setStrokeCap(Paint.Cap.ROUND);
			p.setColor(alpha(0xFFFFFFFF, 0.12f * k));
			cv.drawArc(ar, 0, 360, false, p);
			if (m.progress() > 0) {
				p.setColor(alpha(accent, k));
				wavePen(dp(5), alpha(accent, k));
				wave.arc(cv, p, cx, cy, R - dp(3), -90, 360 * Math.min(1f, m.progress()), dp(4), dp(30));
			}
		}

		// çizgiler
		p.setStrokeCap(Paint.Cap.ROUND);
		int n = simple || night ? 12 : 60;
		for (int i = 0; i < n; i++) {
			boolean major = simple || night ? (i % 3 == 0) : (i % 5 == 0);
			float len = (simple || night) ? (major ? R * 0.15f : R * 0.08f) : (major ? R * 0.11f : R * 0.055f);
			float sw = (simple || night) ? (major ? dp(5) : dp(3)) : (major ? dp(3.5f) : dp(1.6f));
			int col = simple && major && !night ? accent : major ? alpha(ink, 0.95f * k) : alpha(ink, 0.42f * k);
			double ang = Math.toRadians(i * 360.0 / n);
			float o = R - dp(9), in = o - len;
			p.setColor(col);
			p.setStrokeWidth(sw);
			cv.drawLine(cx + (float) Math.sin(ang) * in, cy - (float) Math.cos(ang) * in,
					cx + (float) Math.sin(ang) * o, cy - (float) Math.cos(ang) * o, p);
		}
		// rakamlar (klasik)
		if (!simple && !night) {
			p.setStyle(Paint.Style.FILL);
			p.setColor(alpha(ink, 0.85f));
			p.setTextSize(R * 0.17f);
			p.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
			p.setTextAlign(Paint.Align.CENTER);
			float nr = R * 0.66f, off = p.getTextSize() * 0.36f;
			cv.drawText("12", cx, cy - nr + off, p);
			cv.drawText("6", cx, cy + nr + off, p);
			cv.drawText("3", cx + nr, cy + off, p);
			cv.drawText("9", cx - nr, cy + off, p);
		}

		// ibreler
		Calendar c = Calendar.getInstance();
		int hh = c.get(Calendar.HOUR), mm = c.get(Calendar.MINUTE), ss = c.get(Calendar.SECOND);
		p.setStyle(Paint.Style.STROKE);
		p.setStrokeCap(Paint.Cap.ROUND);
		p.setShadowLayer(dp(4), 0, dp(2), night ? 0 : 0x66000000);
		hand(cv, cx, cy, (hh + mm / 60f) * 30f, R * 0.52f, R * 0.08f, night ? dp(7) : dp(8), ink);
		hand(cv, cx, cy, (mm + ss / 60f) * 6f, R * 0.76f, R * 0.09f, night ? dp(4.5f) : dp(5.5f), ink);
		p.clearShadowLayer();
		if (!simple && !night) hand(cv, cx, cy, ss * 6f, R * 0.84f, R * 0.17f, dp(2), accent);
		p.setStyle(Paint.Style.FILL);
		p.setColor(accent);
		cv.drawCircle(cx, cy, (simple || night) ? dp(7) : dp(8), p);

		// alt yazılar
		p.setTypeface(Typeface.DEFAULT);
		p.setTextAlign(Paint.Align.CENTER);
		float ty = cy + R + dp(32);
		float textW = ("side".equals(mode) ? areaW : w) - dp(32);
		if ("ring".equals(mode)) { // ad · sanatçı kadranın altında, sonra tarih
			String tl = m.sub().isEmpty() ? m.title() : (m.title() + " · " + m.sub());
			line(cv, tl, cx, ty, textW, 18, true, alpha(ink, (m.playing() ? 0.95f : 0.6f) * k), Paint.Align.CENTER);
			ty += dp(24);
			line(cv, slowDate, cx, ty, textW, 14, false, alpha(ink, 0.88f * k), Paint.Align.CENTER);
			float by = ty + dp(14) + big / 2;
			buttons(cv, cx, by, small, big, dp(28), m.playing(), ink, accent, k);
			ty = by + big / 2; // ipucu düğmelerin altında
		} else {
			if ("off".equals(mode)) ty = h - navH - dp(20) - (playing ? dp(28) : 0); // tarih en altta: kadranla arasında yol akar
			line(cv, slowDate, cx, ty, textW, 16, true, alpha(ink, 0.92f * k), Paint.Align.CENTER);
		}
		if ("strip".equals(mode)) {
			float sw = Math.min(dp(600), w - dp(32)), sl = cx - sw / 2, st = ty + dp(12), sr = sl + sw, sb = st + stripH;
			r.set(sl, st, sr, sb);
			p.setShader(null);
			p.setStyle(Paint.Style.FILL);
			p.setColor(0x73100C16); // yolun üstünde koyu cam
			cv.drawRoundRect(r, tall ? dp(28) : stripH / 2, tall ? dp(28) : stripH / 2, p);
			p.setColor(alpha(0xFFFFFFFF, 0.09f * k));
			float srad = tall ? dp(28) : stripH / 2;
			cv.drawRoundRect(r, srad, srad, p);
			p.setStyle(Paint.Style.STROKE);
			p.setStrokeWidth(Math.max(1, dp(1)));
			p.setColor(alpha(0xFFFFFFFF, 0.12f * k));
			cv.drawRoundRect(r, srad, srad, p);
			glassEdge(cv, 3, r, srad, k);
			if (tall) {
				float tl = sl + dp(22), tr = sr - dp(22);
				line(cv, m.title(), tl, st + dp(30), tr - tl, 18, true, alpha(ink, (m.playing() ? 1f : 0.6f) * k), Paint.Align.LEFT);
				line(cv, m.sub(), tl, st + dp(52), tr - tl, 13, false, alpha(ink, 0.78f * k), Paint.Align.LEFT);
				if (m.progress() >= 0) progressBar(cv, tl, st + dp(62), tr, m.progress(), accent, k);
				buttons(cv, cx, sb - dp(12) - big / 2, small, big, dp(24), m.playing(), ink, accent, k);
				ty = sb;
			}
		}
		if ("strip".equals(mode) && !tall) {
			float sw = Math.min(dp(600), w - dp(32)), sl = cx - sw / 2, st = ty + dp(12), sr = sl + sw, sb = st + stripH;
			float my = (st + sb) / 2, gap = dp(10);
			float bc = sr - dp(12) - small - gap - big / 2; // oynat düğmesinin ortası
			buttons(cv, bc, my, small, big, gap, m.playing(), ink, accent, k);
			float tl = sl + dp(20);
			if (!narrow) {
				float cs = dp(60);
				RectF cb = new RectF(sl + dp(14), my - cs / 2, sl + dp(14) + cs, my + cs / 2);
				coverBox(cv, cb, dp(14), coverOf(m), k);
				tl = cb.right + dp(14);
			}
			float tr = btn[0].left - dp(14);
			line(cv, m.title(), tl, my - dp(8), tr - tl, 18, true, alpha(ink, (m.playing() ? 1f : 0.6f) * k), Paint.Align.LEFT);
			line(cv, m.sub(), tl, my + dp(14), tr - tl, 13, false, alpha(ink, 0.78f * k), Paint.Align.LEFT);
			if (m.progress() >= 0) progressBar(cv, tl, my + dp(24), tr, m.progress(), accent, k);
			ty = sb;
		}
		if ("side".equals(mode)) {
			float colL = w - sideGap - colW, colR = colL + colW;
			// sütunun koyu camı: yazılar yolun üstünde okunur
			p.setShader(null);
			p.setStyle(Paint.Style.FILL);
			p.setColor(0x73100C16);
			r.set(colL - dp(18), dp(12), colR + dp(16), areaH - dp(12));
			cv.drawRoundRect(r, dp(24), dp(24), p);
			glassEdge(cv, 3, r, dp(24), k);
			// kapak + ad + sanatçı + ilerleme + düğmeler, sağ sütunda dikeyde ortalı
			float rest = dp(12) + dp(26) + dp(22) + dp(14) + dp(4) + dp(18) + big;
			float cs = Math.min(dp(220), areaH - rest - dp(40));
			boolean showCover = cs >= dp(72);
			float total = (showCover ? cs : 0) + rest;
			float top = Math.max(dp(16), (areaH - total) / 2);
			float y = top;
			if (showCover) {
				float ccx = (colL + colR) / 2;
				coverBox(cv, new RectF(ccx - cs / 2, y, ccx + cs / 2, y + cs), dp(22), coverOf(m), k);
				y += cs;
			}
			y += dp(12) + dp(22);
			line(cv, m.title(), colL, y, colW, 20, true, alpha(ink, (m.playing() ? 1f : 0.6f) * k), Paint.Align.LEFT);
			y += dp(22);
			line(cv, m.sub(), colL, y, colW, 14, false, alpha(ink, 0.78f * k), Paint.Align.LEFT);
			y += dp(14);
			if (m.progress() >= 0) progressBar(cv, colL, y, colR, m.progress(), accent, k);
			y += dp(4) + dp(18) + big / 2;
			buttons(cv, (colL + colR) / 2, y, small, big, Math.min(dp(40), (colW - 2 * small - big) / 2), m.playing(), ink, accent, k);
		}
		if (playing) {
			ty += dp(26);
			p.setTextSize(sp(15));
			p.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
			p.setColor(alpha(ink, 0.9f * k));
			cv.drawText(nowLine(), cx, ty, p);
			p.setTypeface(Typeface.DEFAULT);
		}
		nightChip(cv, w, night, ink);
		// uyandırma ipucu yalnız ilk saniyelerde, sol üstte: manzarayı kapatmaz
		long left = shownAt + HINT_MS - SystemClock.elapsedRealtime();
		if (left <= 0) return;
		k *= Math.min(1f, left / 1000f);
		p.setStyle(Paint.Style.FILL);
		p.setTextAlign(Paint.Align.CENTER);
		p.setTextSize(sp(13));
		String hint = (m != null) ? "Uyandırmak için saate dokunun" : "Uyandırmak için dokunun";
		float tw = p.measureText(hint);
		cx = dp(30) + tw / 2;
		ty = dp(36);
		r.set(cx - tw / 2 - dp(16), ty - dp(22), cx + tw / 2 + dp(16), ty + dp(10));
		p.setColor(alpha(0xFF100C16, 0.55f * k));
		cv.drawRoundRect(r, dp(17), dp(17), p);
		glassEdge(cv, 4, r, dp(16), 0.7f * k);
		p.setColor(alpha(ink, 0.78f * k));
		cv.drawText(hint, cx, ty, p);
	}

	// ---- cam görünüm ----

	private final Paint fp = new Paint(Paint.ANTI_ALIAS_FLAG);
	@Nullable
	private YoldaGlassDial dial;
	/** Gece modu düğmesinin son çizimdeki yeri (dokunma alanı). */
	private final RectF chip = new RectF();
	@Nullable
	private Bitmap wxArt;
	private String wxKey = "";

	/** Kadranın ışığı: çalan kapağın, yoksa temanın rengi. */
	static int tint(Context ctx, boolean night) {
		YoldaArt.Art lit = YoldaMetal.on(ctx) ? null : YoldaArt.current();
		int c = (lit != null) ? (lit.c1() | 0xFF000000) : YoldaGlass.primary(ctx, YoldaStyle.signal(ctx));
		return night ? androidx.core.graphics.ColorUtils.blendARGB(c, 0xFF000000, 0.45f) : c;
	}

	/** Cam yüzey: Liquid'de açık ve ışıklı kenarlı, Klasik'te koyu; gece neredeyse siyah. */
	private void glass(Canvas cv, int slot, RectF b, float rad, boolean night) {
		boolean liquid = YoldaGlass.liquid(getContext());
		fp.setShader(null);
		fp.setStyle(Paint.Style.FILL);
		fp.setColor(night ? 0x8C0A080C : liquid ? 0x52140F1E : 0xA6100C16);
		cv.drawRoundRect(b, rad, rad, fp);
		if (!night && liquid) {
			fp.setColor(0x1FFFFFFF);
			cv.drawRoundRect(b, rad, rad, fp);
		}
		if (liquid) glassEdge(cv, slot, b, rad, night ? 0.35f : 1f);
		else {
			fp.setStyle(Paint.Style.STROKE);
			fp.setStrokeWidth(Math.max(1, dp(1)));
			fp.setColor(night ? 0x14FFFFFF : 0x24FFFFFF);
			cv.drawRoundRect(b, rad, rad, fp);
			fp.setStyle(Paint.Style.FILL);
		}
	}

	/** Sağ üstte: hangi kipte olduğu hep yazar; dokununca gece / gündüz değişir. */
	private void nightChip(Canvas cv, float w, boolean night, int ink) {
		String s = night ? "Gece modu" : "Gündüz modu";
		tp.setTextSize(sp(14));
		tp.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
		float tw = tp.measureText(s);
		chip.set(w - dp(14) - tw - dp(54), dp(12), w - dp(14), dp(52));
		glass(cv, 4, chip, dp(20), night);
		YoldaGlassDial.sign(cv, fp, chip.left + dp(24), chip.centerY(), dp(9), night ? ink : 0xFFFFD166, night);
		line(cv, s, chip.left + dp(40), chip.centerY() + sp(5), tw + dp(4), 14, true, alpha(ink, night ? 0.85f : 0.95f), Paint.Align.LEFT);
	}

	private boolean onChip(float x, float y) {
		return !chip.isEmpty() && (x >= chip.left - dp(8)) && (x <= chip.right + dp(14)) && (y >= 0) && (y <= chip.bottom + dp(8));
	}

	/** Hava kutusu: resim, sıcaklık, durum. */
	private void weather(Canvas cv, YoldaWeather.Now n, float l, float t, float w, float h, boolean night, int ink) {
		r.set(l, t, l + w, t + h);
		glass(cv, 3, r, Math.min(dp(26), h / 2), night);
		boolean dark = YoldaWeather.nightNow();
		int aw = Math.round(dp(62)), ah = Math.round(dp(48));
		String key = n.code() + "/" + dark + "/" + YoldaGlass.look(getContext());
		if ((wxArt == null) || !key.equals(wxKey)) {
			wxKey = key;
			YoldaHeroArt.Weather v = new YoldaHeroArt.Weather(getContext(), n.code(), dark);
			v.layout(0, 0, aw, ah);
			wxArt = Bitmap.createBitmap(aw, ah, Bitmap.Config.ARGB_8888);
			v.draw(new Canvas(wxArt));
		}
		fp.setColor(alpha(0xFFFFFFFF, night ? 0.45f : 1f));
		cv.drawBitmap(wxArt, l + dp(14), t + (h - ah) / 2, fp);
		float tl = l + dp(14) + aw + dp(12), tw = l + w - dp(14) - tl;
		line(cv, n.temp() + "°", tl, t + h / 2 + dp(1), tw, 26, true, alpha(ink, night ? 0.85f : 1f), Paint.Align.LEFT);
		line(cv, YoldaWeather.text(n.code()), tl, t + h / 2 + dp(21), tw, 14, false, alpha(ink, night ? 0.6f : 0.8f), Paint.Align.LEFT);
	}

	private void drawGlass(Canvas cv, int w, int h) {
		Context ctx = getContext();
		boolean night = slowNight, simple = simpleFace(ctx);
		if (dial == null) dial = new YoldaGlassDial(ctx);
		for (RectF b : btn) b.setEmpty();
		int ink = night ? YoldaGlassDial.NIGHT_INK : 0xFFFFFFFF, tint = tint(ctx, night);
		int bar = night ? tint : androidx.core.graphics.ColorUtils.blendARGB(tint, 0xFFFFFFFF, 0.35f); // ilerleme çizgisi
		float k = night ? 0.8f : 1f;
		String mode = mediaMode(ctx);
		Media m = "off".equals(mode) ? null : slowMedia;
		if ((m != null) && (m.progress() > 0) && wave.step(!night && m.playing()
				&& (YoldaMotion.music() || ((testMedia != null) && YoldaMotion.calm())))) postInvalidateDelayed(YoldaMotion.pause(66));
		if (m == null) mode = "off";
		if ("side".equals(mode) && (w < dp(480))) mode = "strip";
		drawnMode = mode;
		boolean strip = "strip".equals(mode), ringed = "ring".equals(mode), side = "side".equals(mode);
		String now = ((m == null) && simple && isPlaying()) ? nowLine() : null;
		boolean hint = SystemClock.elapsedRealtime() < shownAt + HINT_MS && !YoldaCallScreen.stripShown(a); // aramada saat alçalır, yazı kadrana biniyordu
		String hintText = "Kapatmak için dokunun";
		float navH = YoldaNavStrip.atBottom(a) ? dp(YoldaNavStrip.H_DP + 2 * YoldaNavStrip.GAP_DP) : 0;
		float areaH = h - navH;
		boolean wide = (w >= dp(440)) && (w > areaH * 1.1f);
		boolean narrow = w < dp(520), tall = !wide && (areaH > dp(560));
		float small = dp(narrow ? 52 : 60), big = dp(narrow ? 60 : 68), stripH = tall ? dp(156) : dp(84);
		float contentH = strip ? (areaH - dp(12) - stripH) : areaH;
		String day = slowDay, date = slowDate2;
		YoldaWeather.Now wx = YoldaWeather.cachedNow();

		if (wide) {
			float pad = dp(22), gap = dp(28);
			float size = Math.min(Math.min(contentH - dp(32), w * 0.46f), dp(430));
			float colW = Math.min(dp((side || ringed) ? 300 : 260), w - 2 * pad - size - gap);
			float x0 = (w - size - gap - colW) / 2, cx = x0 + size / 2, cy = contentH / 2, l = x0 + size + gap;
			face(cv, cx, cy, size / 2, tint, bar, night, simple, m, ringed, k);
			float top = dp(62);
			if (side) {
				RectF card = new RectF(l, top, l + colW, areaH - dp(14));
				glass(cv, 3, card, dp(28), night);
				float in = dp(16), il = l + in, iw = colW - 2 * in;
				boolean tight = iw < dp(230);
				float s = dp(tight ? 52 : 60), g = dp(tight ? 60 : 68);
				float rest = dp(24 + 22 + 16 + 14) + g;
				float cs = Math.min(Math.min(dp(220), iw), card.height() - 2 * in - rest);
				float y = card.top + in;
				if (cs >= dp(48)) {
					y = card.top + (card.height() - rest - cs) / 2;
					coverBox(cv, new RectF(card.centerX() - cs / 2, y, card.centerX() + cs / 2, y + cs), dp(18), coverOf(m), k);
					y += cs;
				}
				y += dp(24);
				line(cv, m.title(), il, y, iw, 18, true, alpha(ink, (m.playing() ? 1f : 0.65f) * k), Paint.Align.LEFT);
				y += dp(20);
				line(cv, m.sub(), il, y, iw, 14, false, alpha(ink, 0.78f * k), Paint.Align.LEFT);
				y += dp(10);
				if (m.progress() >= 0) progressBar(cv, il, y, il + iw, m.progress(), bar, k);
				y += dp(18) + g / 2;
				buttons(cv, card.centerX(), y, s, g, Math.max(dp(4), Math.min(dp(34), (iw - 2 * s - g) / 2)), m.playing(), ink, tint, k);
			} else if (ringed) {
				float g = Math.max(dp(4), Math.min(dp(28), (colW - 2 * small - big) / 2));
				float block = dp(20 + 34 + 24 + 22) + big, y = Math.max(top, (contentH - block) / 2) + dp(14);
				line(cv, day + ", " + date, l, y, colW, 15, false, alpha(ink, 0.78f * k), Paint.Align.LEFT);
				y += dp(36);
				line(cv, m.title(), l, y, colW, 22, true, alpha(ink, (m.playing() ? 1f : 0.65f) * k), Paint.Align.LEFT);
				y += dp(24);
				line(cv, m.sub(), l, y, colW, 15, false, alpha(ink, 0.78f * k), Paint.Align.LEFT);
				y += dp(24) + big / 2;
				buttons(cv, l + small + g + big / 2, y, small, big, g, m.playing(), ink, tint, k);
			} else if (YoldaCarArt.isOn(ctx, YoldaCarArt.CARDS) && (w - l >= dp(200))) { // araba: gece yalnız farları seçilir
				float cw = Math.min(Math.min(w - l - dp(4), dp(380)), (contentH - top - dp(70)) / YoldaCarArt.ratio(ctx, YoldaCarArt.HERO)), x = l + (w - l) / 2 - dp(2);
				float ch = cw * YoldaCarArt.ratio(ctx, YoldaCarArt.HERO), block = dp(30) + ch + dp(34);
				float y = Math.max(top, (contentH - block) / 2) + dp(18);
				line(cv, day + ", " + date, x, y, w - l - dp(12), 17, !night, alpha(ink, 0.88f * k), Paint.Align.CENTER);
				float foot = y + dp(12) + ch;
				YoldaCarArt.draw(ctx, cv, night ? YoldaCarArt.NIGHT : YoldaCarArt.HERO, x, foot, cw, 1);
				YoldaCarArt.headlights(cv, x, foot, cw, YoldaCarArt.ratio(ctx, YoldaCarArt.HERO), night ? .34f : .7f);
				if (now != null) line(cv, now, x, foot + dp(24), w - l - dp(12), 15, true, alpha(ink, 0.9f * k), Paint.Align.CENTER);
				else if (slowPark != null) line(cv, slowPark, x, foot + dp(24), w - l - dp(12), 14, false, alpha(ink, 0.72f * k), Paint.Align.CENTER);
			} else {
				float cardH = dp(76), block = dp(34 + 26) + ((now != null) ? dp(26) : 0) + ((wx != null) ? (dp(18) + cardH) : 0);
				float y = Math.max(top, (contentH - block) / 2) + dp(28);
				line(cv, day, l, y, colW, 32, true, alpha(ink, k), Paint.Align.LEFT);
				y += dp(26);
				line(cv, date, l, y, colW, 18, false, alpha(ink, 0.80f * k), Paint.Align.LEFT);
				if (now != null) {
					y += dp(26);
					line(cv, now, l, y, colW, 15, true, alpha(ink, 0.9f * k), Paint.Align.LEFT);
				}
				if (wx != null) weather(cv, wx, l, y + dp(18), Math.min(colW, dp(230)), cardH, night, ink);
			}
			if (hint && !strip) line(cv, hintText, cx, areaH - dp(10), size, 13, false, alpha(ink, 0.88f * k), Paint.Align.CENTER);
			if (strip) stripCard(cv, w / 2f, areaH - dp(12) - stripH, stripH, w, m, small, big, false, ink, tint, bar, night, k);
		} else {
			boolean box = (wx != null) && !ringed;
			float gap = dp(26), top = dp(62);
			float below = ringed ? (dp(30 + 24 + 34 + 24) + big) : (dp(40 + 26) + ((now != null) ? dp(26) : 0) + (box ? dp(18 + 76) : 0));
			float size = Math.min(w - dp(48), contentH - top - gap - below - dp(8));
			if ((size < dp(150)) && box) { // alçak alan: hava kutusu yerine kadran büyür
				box = false;
				below -= dp(18 + 76);
				size = Math.min(w - dp(48), contentH - top - gap - below - dp(8));
			}
			size = Math.max(dp(80), Math.min(size, dp(430)));
			float cx = w / 2f, y = Math.max(top, (contentH - size - gap - below) / 2), textW = w - dp(40);
			face(cv, cx, y + size / 2, size / 2, tint, bar, night, simple, m, ringed, k);
			y += size + gap;
			if (ringed) {
				y += dp(16);
				line(cv, day + ", " + date, cx, y, textW, 15, false, alpha(ink, 0.78f * k), Paint.Align.CENTER);
				y += dp(32);
				line(cv, m.title(), cx, y, textW, 20, true, alpha(ink, (m.playing() ? 1f : 0.65f) * k), Paint.Align.CENTER);
				y += dp(22);
				line(cv, m.sub(), cx, y, textW, 14, false, alpha(ink, 0.78f * k), Paint.Align.CENTER);
				y += dp(22) + big / 2;
				buttons(cv, cx, y, small, big, dp(24), m.playing(), ink, tint, k);
			} else {
				y += dp(24);
				line(cv, day, cx, y, textW, 30, true, alpha(ink, k), Paint.Align.CENTER);
				y += dp(26);
				line(cv, date, cx, y, textW, 17, false, alpha(ink, 0.80f * k), Paint.Align.CENTER);
				if (now != null) {
					y += dp(26);
					line(cv, now, cx, y, textW, 15, true, alpha(ink, 0.9f * k), Paint.Align.CENTER);
				}
				float cw = Math.min(textW, dp(210));
				if (box) weather(cv, wx, cx - cw / 2, y + dp(18), cw, dp(76), night, ink);
			}
			if (hint) line(cv, hintText, dp(18), dp(37), w - dp(200), 13, false, alpha(ink, 0.88f * k), Paint.Align.LEFT);
			if (strip) stripCard(cv, cx, areaH - dp(12) - stripH, stripH, w, m, small, big, tall, ink, tint, bar, night, k);
		}
		nightChip(cv, w, night, ink);
	}

	/** Kadran; Halka düzeninde şarkının ilerlemesi kenarında akar. */
	private void face(Canvas cv, float cx, float cy, float rad, int tint, int bar, boolean night, boolean simple, @Nullable Media m,
										boolean ringed, float k) {
		dial.draw(cv, cx, cy, rad, tint, night, simple, ringed, !night);
		if (!ringed || (m == null)) return;
		p.setShader(null);
		p.setStyle(Paint.Style.STROKE);
		p.setStrokeCap(Paint.Cap.ROUND);
		p.setStrokeWidth(dp(5));
		p.setColor(alpha(0xFFFFFFFF, 0.14f * k));
		cv.drawCircle(cx, cy, rad - dp(8), p);
		if (m.progress() > 0) {
			wavePen(dp(5), alpha(bar, k));
			wave.arc(cv, p, cx, cy, rad - dp(8), -90, 360 * Math.min(1f, m.progress()), dp(3), dp(30));
		}
		p.setStyle(Paint.Style.FILL);
	}

	/** Altta oynatıcı şeridi: kapak, ad, ilerleme, düğmeler; dikeyde iki katlı. */
	private void stripCard(Canvas cv, float cx, float st, float stripH, int w, Media m, float small, float big, boolean tall,
												 int ink, int tint, int bar, boolean night, float k) {
		float sw = Math.min(dp(640), w - dp(28)), sl = cx - sw / 2, sr = sl + sw, sb = st + stripH, rad = tall ? dp(28) : stripH / 2;
		glass(cv, 5, new RectF(sl, st, sr, sb), rad, night);
		if (tall) {
			float tl = sl + dp(22), tr = sr - dp(22);
			line(cv, m.title(), tl, st + dp(30), tr - tl, 18, true, alpha(ink, (m.playing() ? 1f : 0.65f) * k), Paint.Align.LEFT);
			line(cv, m.sub(), tl, st + dp(52), tr - tl, 14, false, alpha(ink, 0.78f * k), Paint.Align.LEFT);
			if (m.progress() >= 0) progressBar(cv, tl, st + dp(62), tr, m.progress(), bar, k);
			buttons(cv, cx, sb - dp(12) - big / 2, small, big, dp(24), m.playing(), ink, tint, k);
			return;
		}
		float my = (st + sb) / 2, gap = dp(10);
		buttons(cv, sr - dp(12) - small - gap - big / 2, my, small, big, gap, m.playing(), ink, tint, k);
		float tl = sl + dp(22);
		if (w >= dp(440)) {
			float cs = dp(60);
			RectF cb = new RectF(sl + dp(12), my - cs / 2, sl + dp(12) + cs, my + cs / 2);
			coverBox(cv, cb, cs / 2, coverOf(m), k); // kapsülün ucunda yuvarlak kapak
			tl = cb.right + dp(14);
		}
		float tr = btn[0].left - dp(14);
		line(cv, m.title(), tl, my - dp(8), tr - tl, 18, true, alpha(ink, (m.playing() ? 1f : 0.65f) * k), Paint.Align.LEFT);
		line(cv, m.sub(), tl, my + dp(14), tr - tl, 14, false, alpha(ink, 0.78f * k), Paint.Align.LEFT);
		if (m.progress() >= 0) progressBar(cv, tl, my + dp(24), tr, m.progress(), bar, k);
	}

	private void hand(Canvas cv, float cx, float cy, float deg, float len, float tail, float width, int color) {
		double a = Math.toRadians(deg);
		float sx = (float) Math.sin(a), sy = (float) -Math.cos(a);
		p.setColor(color);
		p.setStrokeWidth(width);
		cv.drawLine(cx - sx * tail, cy - sy * tail, cx + sx * len, cy + sy * len, p);
	}

	private String dateLine() {
		String d = new SimpleDateFormat("EEEE, d MMMM", new Locale("tr")).format(new Date());
		d = d.isEmpty() ? d : Character.toUpperCase(d.charAt(0)) + d.substring(1);
		YoldaWeather.Now w = YoldaWeather.cachedNow();
		return (w == null) ? d : (d + " · " + w.temp() + "° " + YoldaWeather.text(w.code()));
	}

	private boolean isPlaying() {
		try {
			return a.getMediaSessionCallback().isPlaying() && (a.getCurrentPlayable() != null);
		} catch (Throwable ex) {
			return false;
		}
	}

	private String nowLine() {
		MediaLib.PlayableItem pi = a.getCurrentPlayable();
		String t = YoldaNowPlaying.titleOf(a.getMediaSessionCallback());
		if ((t == null) && (pi != null)) t = pi.getName();
		return ((t != null) ? t : "") + " · çalıyor";
	}

	private static int alpha(int c, float f) {
		return (Math.round(Math.max(0, Math.min(1, f)) * 255) << 24) | (c & 0xFFFFFF);
	}

	private float dp(float v) {
		return v * getResources().getDisplayMetrics().density;
	}

	private static float dp(Context ctx, float v) {
		return v * ctx.getResources().getDisplayMetrics().density;
	}

	private float sp(float v) {
		return v * getResources().getDisplayMetrics().scaledDensity;
	}
}
