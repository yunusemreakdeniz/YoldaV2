package me.aap.fermata.ui.view;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.SystemClock;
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
import me.aap.fermata.media.lib.MediaLib;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.fragment.YoldaSpeak;
import me.aap.fermata.ui.fragment.YoldaWake;
import me.aap.fermata.ui.fragment.YoldaWeather;

/**
 * Bekleme saati: ana ekranda bir süre (1 / 2 / 5 / 10 dk) dokunulmazsa çalışma alanında analog saat. Sol sütun
 * (v5) yerinde kalır. Yüzler: Klasik (rakamlı, saniye ibreli) ve Sade (rakamsız, çalan bilgisiyle); gece kısık
 * (hava kararınca loş). Araç hareket ederken de açılır. Dokununca, bir sayfa / video / sesli komut açılınca kapanır.
 * Ayar: Menü → Bekleme saati (varsayılan kapalı).
 */
@SuppressLint("ViewConstructor")
public final class YoldaIdleClock extends View {
	static final String PREF = "idle_clock_min", FACE = "idle_clock_face", NIGHT = "idle_clock_night";
	static final int[] MINUTES = {0, 1, 2, 5, 10};
	private final MainActivityDelegate a;
	private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final RectF r = new RectF();
	private static long lastTouch = SystemClock.elapsedRealtime();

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

	public static boolean nightDim(Context ctx) {
		return prefs(ctx).getBoolean(NIGHT, true);
	}

	public static void setNightDim(Context ctx, boolean on) {
		prefs(ctx).edit().putBoolean(NIGHT, on).apply();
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
		// araç hareket ederken de açılır (kullanıcı isteği: sürüşte de saat; dokunarak uyandırır)
		String why = (min <= 0) ? "kapalı" : blockReason();
		if (getVisibility() == VISIBLE) {
			if (why != null) {
				me.aap.fermata.ui.fragment.YoldaLog.add("Bekleme saati kapandı: " + why);
				hide();
			} else {
				keepPageShown();
				invalidate();
			}
			return;
		}
		// açılırken: konuşma sürüyorsa bekle (kapatmaz; yalnız açılmayı erteler)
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
		me.aap.fermata.ui.fragment.YoldaLog.add("Bekleme saati açıldı");
		showSoonUntil = 0;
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
			b.animate().alpha(1f).setDuration(200).start();
		}
	}

	@Override
	protected void onDetachedFromWindow() {
		showUnder();
		BodyLayout b = a.getBody();
		if (b != null) {
			b.setAlpha(1f);
			b.setVisibility(VISIBLE);
		}
		super.onDetachedFromWindow();
	}

	private void hide() {
		if (getVisibility() != VISIBLE) return;
		restoreBody();
		animate().alpha(0f).setDuration(200).withEndAction(() -> {
			setVisibility(GONE);
			YoldaNavStrip.sync(a); // şerit yeniden başlığa / üste
		}).start();
	}

	/** YouTube sayfası Pano'daki küçük ekrana taşındı: saat açıksa sayfa gizli kalmasın (bkz. {@link #keepPageShown}). */
	public static void pageMoved(@Nullable View host) {
		if (!(host instanceof android.view.ViewGroup g)) return;
		for (int i = 0; i < g.getChildCount(); i++)
			if ((g.getChildAt(i) instanceof YoldaIdleClock c) && (c.getVisibility() == VISIBLE)) c.keepPageShown();
	}

	/** Testler için: saat görünüyor mu. */
	public static boolean isShowing(@Nullable View host) {
		if (!(host instanceof android.view.ViewGroup g)) return false;
		for (int i = 0; i < g.getChildCount(); i++)
			if ((g.getChildAt(i) instanceof YoldaIdleClock c) && (c.getVisibility() == VISIBLE)) return true;
		return false;
	}

	// ---- çizim ----

	@Override
	protected void onDraw(@NonNull Canvas cv) {
		Context ctx = getContext();
		int w = getWidth(), h = getHeight();
		if ((w <= 0) || (h <= 0)) return;
		boolean night = nightDim(ctx) && YoldaStyle.isNight(ctx);
		boolean simple = simpleFace(ctx);
		float k = night ? 0.62f : 1f; // gece: her şey loş
		int ink = night ? 0xFFB8A9A0 : 0xFFF5F2F6;
		int accent = night ? 0xFFC0463F : YoldaStyle.signal(ctx); // temanın vurgusu (önceden sabit altın / mavi)

		// zemin: koyu kutu yok; arkadaki kartlar gizlenir, temanın zemini görünür. v5'te çalışma alanının ince cam
		// çerçevesi. Gece de karartma yok (araçta sağ alan simsiyah görünüyordu); loşluğu yalnız saatin kendisi verir
		p.setShader(null);
		p.setStyle(Paint.Style.FILL);
		float rad = YoldaStyle.v5 ? dp(24) : 0;
		r.set(0, 0, w, h);
		p.setColor(night ? 0x08FFFFFF : 0x0CFFFFFF);
		cv.drawRoundRect(r, rad, rad, p);
		if (YoldaStyle.v5) {
			p.setStyle(Paint.Style.STROKE);
			p.setStrokeWidth(Math.max(1, dp(1)));
			p.setColor(0x16FFFFFF);
			r.inset(dp(0.5f), dp(0.5f));
			cv.drawRoundRect(r, rad, rad, p);
			p.setStyle(Paint.Style.FILL);
		}

		boolean playing = simple && isPlaying();
		// yol tarifi şeridi altta: "Uyandırmak için dokunun" yerine o durur, kadran şeridin üstünde kalır
		boolean nav = YoldaNavStrip.atBottom(a);
		float textBlock = dp(playing ? 118 : 70) + (nav ? dp(YoldaNavStrip.H_DP + 2 * YoldaNavStrip.GAP_DP - 22) : 0);
		float d = Math.min(w * 0.8f, h - textBlock - dp(28));
		d = Math.max(dp(120), Math.min(d, dp(420)));
		float cx = w / 2f, cy = (h - textBlock) / 2f + dp(6), R = d / 2f;

		// kadran
		if (!night) {
			p.setShader(new RadialGradient(cx, cy - R * 0.3f, R * 1.3f, new int[]{0x1AFFFFFF, 0x06FFFFFF, 0x2E000000},
					new float[]{0f, 0.62f, 1f}, Shader.TileMode.CLAMP));
			cv.drawCircle(cx, cy, R, p);
			p.setShader(null);
		}
		p.setStyle(Paint.Style.STROKE);
		p.setStrokeWidth(dp(1));
		p.setColor(night ? 0x24B8A9A0 : 0x24FFFFFF);
		cv.drawCircle(cx, cy, R, p);

		// çizgiler
		p.setStrokeCap(Paint.Cap.ROUND);
		int n = simple || night ? 12 : 60;
		for (int i = 0; i < n; i++) {
			boolean major = simple || night ? (i % 3 == 0) : (i % 5 == 0);
			float len = (simple || night) ? (major ? R * 0.15f : R * 0.08f) : (major ? R * 0.11f : R * 0.055f);
			float sw = (simple || night) ? (major ? dp(5) : dp(3)) : (major ? dp(3.5f) : dp(1.6f));
			int col = simple && major && !night ? accent : major ? alpha(ink, 0.85f * k) : alpha(ink, 0.30f * k);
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
		p.setTextSize(sp(15));
		p.setColor(alpha(ink, 0.72f * k));
		cv.drawText(dateLine(), cx, ty, p);
		if (playing) {
			ty += dp(30);
			p.setTextSize(sp(15));
			p.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
			p.setColor(alpha(ink, 0.9f * k));
			cv.drawText(nowLine(), cx, ty, p);
			p.setTypeface(Typeface.DEFAULT);
		}
		if (nav) return;
		ty += dp(30);
		p.setTextSize(sp(13));
		String hint = "Uyandırmak için dokunun";
		float tw = p.measureText(hint);
		r.set(cx - tw / 2 - dp(16), ty - dp(22), cx + tw / 2 + dp(16), ty + dp(10));
		p.setColor(night ? 0x14B8A9A0 : 0x10FFFFFF);
		cv.drawRoundRect(r, dp(17), dp(17), p);
		p.setColor(alpha(ink, 0.78f * k));
		cv.drawText(hint, cx, ty, p);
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
