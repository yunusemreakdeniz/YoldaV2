package me.aap.fermata.ui.view;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.HashMap;
import java.util.Map;

import me.aap.fermata.ui.fragment.YoldaMapsNav;
import me.aap.fermata.ui.fragment.YoldaRadar;
import me.aap.fermata.ui.fragment.YoldaRadarCore;

/**
 * Canlı Yol: kartın zemini, içinde bulunulan yolculuğun kendisi. Yol gerçek hızla akar, gökyüzü gerçek saatin ve
 * konumun ışığındadır, yağmur ve kar havadan gelir; çalan şarkının kapağı ufukta güneş gibi durur ve şehrin binaları
 * sesle yükselir; Maps yol tarifi asfaltta ışıklı şerit olur ve dönüş yaklaşınca kıvrılır; öndeki radar levhasıyla
 * yaklaşır; yavaşlayınca stop lambaları yanar. Bütün renkler temanın tonuna çekilir.
 * <p>
 * Çizimde nesne üretilmez: geçişler ışık değişince yeniden kurulur, parıltılar tek geçişin matrisle taşınmasıdır.
 */
public final class YoldaRoad extends Drawable {
	/** Oynatıcı kartı (yazılar altta), yol kartı (yazılar üstte ve solda), küçük kutu (durağan). */
	public static final int PLAYER = 0, GUIDE = 1, TILE = 2;
	/** Bekleme saatinin zemini: ufukta güneş yerine kadran durur ({@link #dial}). */
	public static final int CLOCK = 3;
	private static final int BARS = 48, FLOORS = 9, STEPS = 24, STARS = 60, HILL = 40;
	private static final float MIN_Q = 0.012f;
	private static final int ROUTE = 0xFF46AAFF;
	/** Testler güneşin yüksekliğini sabitler (NaN: gerçek). */
	public static volatile float sunForTest = Float.NaN;

	private final int kind, accent, base;
	private final float rad, d, calm;
	private final boolean car;
	@Nullable
	private final YoldaMetal.Tone metal;
	private final Drawable rim;
	private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG), g = new Paint(Paint.ANTI_ALIAS_FLAG),
			art = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
	private final Path clip = new Path(), path = new Path(), side = new Path();
	private final RectF rf = new RectF();
	private final Matrix m = new Matrix();
	private final Map<Integer, RadialGradient> glows = new HashMap<>();
	private final YoldaWaves ear = new YoldaWaves(null, 1f);
	private final float[] lev = new float[BARS], stars = new float[STARS * 2], caps = new float[BARS * 4];
	private final float[] win = new float[BARS * FLOORS * 3 * 4], ribX = new float[2 * STEPS], ribY = new float[2 * STEPS];
	private final Runnable tick = this::invalidateSelf;

	private float foot; // alttaki yazı ve düğmelerin payı (px)
	private float w, h, u, hy, gh, rw, cx, floor;
	private Shader sky, city, ground, tar, haze, scrim, scrim2, disc, artSh, routeSh;
	private float routeAt;
	private int s1, s2, g0, glow;
	private float night;
	private long litKey = -1;
	@Nullable
	private YoldaArt.Art cover;
	@Nullable
	private Bitmap body;
	private float carW, carH;

	private long last;
	private float t = 40f, dist, curve, speed, brake, bass, turnM;
	private int guideM = -1;
	private String seen = "";

	private YoldaRoad(Context ctx, int kind, float rad, float calm, boolean car) {
		this.kind = kind;
		this.rad = rad;
		this.calm = calm;
		this.car = car;
		d = ctx.getResources().getDisplayMetrics().density;
		metal = YoldaMetal.on(ctx) ? YoldaMetal.tone(ctx) : null;
		YoldaStyle.Theme th = YoldaStyle.current(ctx);
		accent = (metal != null) ? metal.m() : (th.accent | 0xFF000000);
		base = th.base | 0xFF000000;
		rim = YoldaGlass.rimOnly(ctx, rad);
		p.setStrokeCap(Paint.Cap.ROUND);
		p.setStrokeJoin(Paint.Join.ROUND);
		p.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
		g.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.ADD));
	}

	/** Kartın zeminini canlı yol yapar; {@code footDp}: alttaki yazı ve düğmelerin yüksekliği. */
	public static YoldaRoad on(View v, float radiusDp, int kind, float footDp, float calm, boolean car) {
		int l = v.getPaddingLeft(), t = v.getPaddingTop(), r = v.getPaddingRight(), b = v.getPaddingBottom();
		float d = v.getResources().getDisplayMetrics().density;
		YoldaRoad y = new YoldaRoad(v.getContext(), kind, radiusDp * d, calm, car);
		y.foot = footDp * d;
		v.setBackground(y);
		v.setPadding(l, t, r, b);
		return y;
	}

	/** Canlı sahnede oynatıcı kartı sahneye açılan penceredir: kendi yolunu çizmez, ufuktaki güneşin yerine kapağı koyar. */
	private boolean window;

	/** {@link #on} gibi; arkada canlı sahne varsa pencere olur. */
	public static YoldaRoad player(View v, float radiusDp, float footDp, float calm, boolean car) {
		YoldaRoad y = on(v, radiusDp, PLAYER, footDp, calm, car);
		y.window = YoldaWorld.on(v.getContext());
		return y;
	}

	/** Tek Cam: oynatıcının kutusu yoktur, sahnenin üstünde durur; yazının arkasında yalnız kenarları eriyen bir gölge vardır. */
	private boolean bare;

	public YoldaRoad bare() {
		bare = window;
		return this;
	}

	private RadialGradient shadow;

	private void open(Canvas c, boolean play) {
		if (shadow == null) shadow = new RadialGradient(0, 0, 1, new int[]{0x99000000, 0x80000000, 0x38000000, 0x00000000},
				new float[]{0f, .45f, .75f, 1f}, Shader.TileMode.CLAMP);
		float half = Math.max(foot, 60 * d) * .5f;
		m.setScale(w * .5f, half * 1.3f);
		m.postTranslate(w * .5f, h - half);
		shadow.setLocalMatrix(m);
		p.setStyle(Paint.Style.FILL);
		p.setColor(0xFF000000);
		p.setShader(shadow);
		c.drawRect(0, Math.max(0, h - half * 2.4f), w, h, p);
		p.setShader(null);
		if (play) equalizer(c, h * (1 - floor));
	}

	private final int[] at = new int[2], from = new int[2];
	private Shader veil;
	private float veilH, veilFoot;

	private void pane(Canvas c, boolean play) {
		if ((veil == null) || (veilH != h) || (veilFoot != floor)) {
			veilH = h;
			veilFoot = floor;
			int k = mix(base, 0xFF000000, .55f);
			veil = down(h * (1 - floor - .20f), h, new int[]{al(k, 0f), al(k, .46f), al(k, .66f)}, new float[]{0f, .45f, 1f});
		}
		fill(0x0AFFFFFF);
		c.drawRect(0, 0, w, h, p);
		View v = (getCallback() instanceof View cv) ? cv : null, root = (v == null) ? null : YoldaStyle.backdropFor(v);
		YoldaGlow glowRoot = YoldaGlow.of(root);
		YoldaWorldArt.Cam cam = ((glowRoot == null) || (glowRoot.world() == null)) ? null : glowRoot.world().cam();
		float room = h * (1 - floor);
		if ((cam != null) && (cover != null)) {
			v.getLocationInWindow(at);
			root.getLocationInWindow(from);
			float r = Math.min(cam.sunR(false) * 1.45f, room * .34f), top = r * 1.15f;
			float x = clamp(cam.sunX(false) + from[0] - at[0], r * 1.3f, Math.max(r * 1.3f, w - r * 1.3f));
			float y = clamp(cam.hy + from[1] - at[1] - r * .86f, top, Math.max(top, room - r * 1.25f));
			glow(c, x, y, r * (2.5f + 1.1f * bass), r * (2.5f + 1.1f * bass), glow, .45f + .3f * bass);
			if (play) for (int i = 0; i < 3; i++) { // sesle açılan halkalar
				float k = (t * .45f + i / 3f) % 1f;
				line(al(glow, (1 - k) * .42f), 1.4f * d);
				c.drawCircle(x, y, r * (1.06f + k * 1.1f), p);
			}
			picture(c, x, y, r, 0f);
			line((metal != null) ? metal.hi() : 0xB3FFFFFF, 1.6f * d);
			c.drawCircle(x, y, r, p);
		}
		shade(c, veil, 0, h);
		if (play) equalizer(c, room);
	}

	/** Yazının üstünde ince ses çubukları. */
	private void equalizer(Canvas c, float bottom) {
		float side = 18 * d, step = (w - 2 * side) / BARS, tall = Math.min(h * .13f, 40 * d), bw = Math.min(step * .56f, 4 * d);
		line((metal != null) ? metal.hi() : mix(glow, 0xFFFFFFFF, .45f), bw);
		p.setAlpha(225);
		int n = 0;
		for (int i = 0; i < BARS; i++) {
			float x = side + (i + .5f) * step, y = Math.max(bw * .1f, lev[i] * tall);
			caps[n++] = x;
			caps[n++] = bottom - 6 * d;
			caps[n++] = x;
			caps[n++] = bottom - 6 * d - y;
		}
		c.drawLines(caps, p);
	}

	/** Alttaki yazı ve düğmelerin yüksekliği değişti (çalan varken iki satır). */
	public void foot(float dp) {
		if (foot == dp * d) return;
		foot = dp * d;
		onBoundsChange(getBounds());
		invalidateSelf();
	}

	private float dialX, dialY, dialR;
	private boolean ride = true;

	/** Saat: kadranın yeri (px); ufuk kadranın alt yarısından geçer. {@code foot}: alttaki yazı ve düğmeler, {@code ride}: araba görünsün mü. */
	void dial(float x, float y, float r, float foot, boolean ride) {
		if ((x == dialX) && (y == dialY) && (r == dialR) && (foot == this.foot) && (ride == this.ride)) return;
		dialX = x;
		dialY = y;
		dialR = r;
		this.foot = foot;
		this.ride = ride;
		onBoundsChange(getBounds());
		invalidateSelf();
	}

	/** Oynatıcı ve saat: çalan şarkıya eşlik eder. */
	private boolean sings() {
		return (kind == PLAYER) || (kind == CLOCK);
	}

	/** Çalan, yol tarifi ya da radar değiştiyse durağan görüntü de yenilensin (saniyelik turdan çağrılır). */
	public void refresh() {
		YoldaMapsNav.Guide gd = YoldaMapsNav.guide();
		YoldaArt.Art a = YoldaArt.current();
		String k = ((a == null) ? "" : a.key()) + YoldaArt.playing() + ((gd == null) ? "" : (gd.meters() + gd.street()))
				+ YoldaRadar.aheadMeters();
		if (k.equals(seen)) return;
		seen = k;
		invalidateSelf();
	}

	/** Testler için: ufukta kapak görünüyor mu. */
	public boolean coverShown() {
		return (kind == PLAYER) && !bare && (YoldaArt.current() != null);
	}

	// ---- hesaplar (saf) ----

	static float clamp(float v, float a, float b) {
		return Math.max(a, Math.min(b, v));
	}

	static float ease(float v) {
		v = clamp(v, 0f, 1f);
		return v * v * (3 - 2 * v);
	}

	static int mix(int a, int b, float k) {
		k = clamp(k, 0f, 1f);
		int r = Math.round(((a >> 16) & 255) + (((b >> 16) & 255) - ((a >> 16) & 255)) * k);
		int gr = Math.round(((a >> 8) & 255) + (((b >> 8) & 255) - ((a >> 8) & 255)) * k);
		int bl = Math.round((a & 255) + ((b & 255) - (a & 255)) * k);
		return 0xFF000000 | (r << 16) | (gr << 8) | bl;
	}

	private static int al(int c, float a) {
		return (c & 0x00FFFFFF) | (Math.round(255 * clamp(a, 0f, 1f)) << 24);
	}

	/** Güneşin ufuktan yüksekliği (derece). */
	static float sunAltitude(long utcMs, double lat, double lon) {
		double days = utcMs / 86_400_000.0 + 2440587.5 - 2451545.0;
		double an = Math.toRadians((357.529 + 0.98560028 * days) % 360), q = 280.459 + 0.98564736 * days;
		double lam = Math.toRadians((q + 1.915 * Math.sin(an) + 0.020 * Math.sin(2 * an)) % 360), e = Math.toRadians(23.439);
		double ra = Math.atan2(Math.cos(e) * Math.sin(lam), Math.cos(lam)), dec = Math.asin(Math.sin(e) * Math.sin(lam));
		double sid = Math.toRadians((280.46061837 + 360.98564736629 * days + lon) % 360), la = Math.toRadians(lat);
		return (float) Math.toDegrees(Math.asin(Math.sin(la) * Math.sin(dec) + Math.cos(la) * Math.cos(dec) * Math.cos(sid - ra)));
	}

	/** Gece, alaca, gündüz: tepe, orta, ufuk, yer. */
	private static final int[][] SKIES = {{0xFF050714, 0xFF0F1535, 0xFF2B2A5C, 0xFF07080F},
			{0xFF1A1440, 0xFF7A2F6B, 0xFFFF8A4C, 0xFF120D18}, {0xFF1B5FA8, 0xFF4C93CC, 0xFFB9D6E8, 0xFF1D2A2C}};

	static int[] skyColors(float alt) {
		int[] c = new int[4];
		float dusk = ease((alt + 10) / 9f), day = ease((alt - 2) / 11f);
		for (int i = 0; i < 4; i++) c[i] = mix(mix(SKIES[0][i], SKIES[1][i], dusk), SKIES[2][i], day);
		return c;
	}

	/** 0 gündüz – 1 gece. */
	static float darkness(float alt) {
		return clamp((6 - alt) / 11f, 0f, 1f);
	}

	/** Dönüşe kalan yolun ekrandaki derinliği: uzakta ufka yakın, yaklaştıkça bize doğru iner. */
	static float turnDepth(float meters) {
		return clamp(1f / (1f + Math.max(0f, meters) / 55f), .13f, .50f);
	}

	// ---- yerleşim ve ışık ----

	@Override
	protected void onBoundsChange(@NonNull Rect b) {
		w = b.width();
		h = b.height();
		if ((w <= 0) || (h <= 0)) return;
		u = h / 200f;
		rf.set(0, 0, w, h);
		clip.reset();
		clip.addRoundRect(rf, rad, rad, Path.Direction.CW);
		rim.setBounds(0, 0, b.width(), b.height());
		floor = clamp(foot / h, 0f, .55f);
		float room = h * (1 - floor);
		hy = (kind == PLAYER) ? room * .55f : (kind == GUIDE) ? Math.min(h * .52f, room * .62f) : h * .46f;
		gh = h - hy;
		if (kind == CLOCK) {
			hy = (dialR > 0) ? clamp(dialY + dialR * .72f, h * .2f, h * .8f) : h * .55f;
			gh = h - hy;
		}
		rw = Math.min(w * .44f, gh * 1.45f);
		cx = ((kind == CLOCK) && (dialR > 0)) ? dialX : w * (((kind == GUIDE) && (w > h * 1.5f)) ? .58f : (kind == TILE) ? .66f : .5f);
		carH = (kind == TILE) ? h * .24f : clamp(room * .32f, 26 * d, (room - hy) * .95f);
		carW = carH * 1.7f;
		body = null;
		routeSh = null;
		litKey = -1;
	}

	private static LinearGradient down(float y0, float y1, int[] c, @Nullable float[] at) {
		return new LinearGradient(0, y0, 0, y1, c, at, Shader.TileMode.CLAMP);
	}

	/** Saatin, havanın, temanın ve kapağın ışığı; değişmedikçe yeniden kurulmaz. */
	private void light(int weather) {
		YoldaArt.Art a = sings() ? YoldaArt.current() : null;
		if (!java.util.Objects.equals(a, cover)) {
			cover = a;
			artSh = (a == null) ? null : new BitmapShader(a.bmp(), Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
			litKey = -1;
		}
		float forced = sunForTest;
		long key = (Float.isNaN(forced) ? (System.currentTimeMillis() / 60_000) : (1000 + Math.round(forced))) * 16 + weather;
		if (key == litKey) return;
		litKey = key;
		double la = YoldaRadar.lat, lo = YoldaRadar.lon;
		if (Double.isNaN(la) || Double.isNaN(lo)) { // konum bilinmiyorsa Ankara
			la = 39.9;
			lo = 32.85;
		}
		float alt = Float.isNaN(forced) ? sunAltitude(System.currentTimeMillis(), la, lo) : forced;
		night = darkness(alt);
		int[] c = skyColors(alt);
		boolean grey = (weather == YoldaSky.RAIN) || (weather == YoldaSky.STORM) || (weather == YoldaSky.SNOW)
				|| (weather == YoldaSky.WINTER) || (weather == YoldaSky.FOG);
		int[] cloud = {0xFF3A4254, 0xFF465063, 0xFF525D72};
		int tint = mix(accent, 0xFFFFFFFF, .15f), dark = mix(base, accent, .12f);
		for (int i = 0; i < 3; i++) {
			if (grey) c[i] = mix(c[i], cloud[i], .5f * (1 - night * .6f));
			c[i] = mix(mix(c[i], (i == 2) ? tint : dark, (metal != null) ? .5f : (i == 2) ? .32f : .30f), 0xFF13151C, calm);
		}
		s1 = c[1];
		s2 = c[2];
		g0 = mix(c[3], dark, .30f);
		glow = (cover != null) ? mix(cover.c1(), 0xFFFFFFFF, .12f) : (metal != null) ? metal.hi() : (night > .6f) ? 0xFFD6E0FF : 0xFFFFBE6E;
		sky = down(0, hy, new int[]{c[0], s1, s2}, new float[]{0f, .55f, 1f});
		haze = down(hy - h * .10f, hy, new int[]{al(s2, 0f), al(s2, .38f)}, null);
		ground = down(hy, h, new int[]{mix(g0, s2, .40f), mix(g0, base, .3f), mix(g0, 0xFF000000, .45f)}, new float[]{0f, .25f, 1f});
		tar = down(hy, h, new int[]{mix(mix(base, 0xFF1E1E26, .5f), s2, .45f), mix(base, 0xFF1A1A21, .75f), 0xFF0F0F14},
				new float[]{0f, .35f, 1f});
		int lit = sings() ? mix(accent, glow, (cover != null) ? .5f : .25f) : mix(base, s1, .45f);
		city = down(hy - h * .30f, hy, new int[]{mix(lit, 0xFFFFFFFF, .10f), mix(lit, base, .15f), mix(base, 0xFF000000, .40f)},
				new float[]{0f, .55f, 1f});
		int k = mix(base, 0xFF08070B, .72f);
		scrim2 = null;
		if (sings()) {
			scrim = down(h * (1 - floor - .16f), h, new int[]{al(k, 0f), al(k, .80f), al(k, .96f)}, new float[]{0f, .42f, 1f});
		} else if (kind == GUIDE) {
			scrim = (w > h * 1.5f) ? new LinearGradient(0, 0, w * .62f, 0, new int[]{al(k, .74f), al(k, .50f), al(k, 0f)},
					new float[]{0f, .5f, 1f}, Shader.TileMode.CLAMP)
					: down(0, hy, new int[]{al(k, .72f), al(k, .55f), al(k, 0f)}, new float[]{0f, .6f, 1f});
			scrim2 = down(h * Math.min(.74f, 1 - floor - .12f), h, new int[]{al(k, 0f), al(k, .88f)}, null);
		} else {
			scrim = down(0, h, new int[]{al(k, .30f), al(k, .18f), al(k, .86f)}, new float[]{0f, .4f, 1f});
		}
		disc = down(-1, 1, (metal != null) ? new int[]{metal.hi(), metal.lo()} : (night > .6f)
				? new int[]{0xFFFFFFFF, 0xFFB9C6EE} : new int[]{0xFFFFF3C9, 0xFFFF9D55}, null);
	}

	// ---- zaman ----

	private void step(float dt, @Nullable YoldaMapsNav.Guide gd, boolean play) {
		t += dt;
		// konum yokken (ev, uydu bekleniyor) sakin bir yolculuk; konum varken gerçek hız: duruyorsak yol da durur
		float want = (!YoldaRadar.hasFix() || (YoldaRadar.speed < 0)) ? 45f : Math.min(180f, YoldaRadar.speed), dv = want - speed;
		speed += dv * Math.min(1f, dt * 1.6f);
		float stop = (dv < -4) ? 1f : (want < 2) ? .35f : 0f;
		brake += (stop - brake) * Math.min(1f, dt * 8f);
		dist += dt * speed / 3.6f * .55f;
		boolean straight = (gd != null) && (turnM < 400);
		float c = straight ? 0f : (float) (Math.sin(dist * .011) * .7 + Math.sin(dist * .0047 + 1) * .5);
		curve += (c - curve) * Math.min(1f, dt * 1.5f);
		turnM = Math.max(8f, turnM - dt * speed / 3.6f); // Maps bildirimleri arasında da yaklaşır
		ear.step(SystemClock.uptimeMillis(), play, false);
		bass = ear.swell();
		bars(dt, play);
	}

	/** Binaların boyu: ortada bas, yanlara doğru orta ve tiz; {@code dt} eksi: doğrudan son hâline. */
	private void bars(float dt, boolean play) {
		float mid = (dt < 0) ? .6f : ear.middle(), hi = (dt < 0) ? .5f : ear.shine();
		for (int i = 0; i < BARS; i++) {
			float o = Math.abs(i - (BARS - 1) / 2f) / (BARS / 2f), v = 0;
			if (play) {
				float b = (o < .33f) ? bass : (o < .7f) ? mid : Math.max(hi, mid * .7f);
				float own = (float) Math.abs(Math.sin(t * (2.1f + YoldaSky.rnd(i, 0) * 3) + i * .9f) * Math.cos(t * 1.3f + i * .37f));
				v = (.22f + .78f * own) * (.38f + .62f * b) * (1.05f - .35f * o);
			}
			lev[i] = (dt < 0) ? v : (lev[i] + (v - lev[i]) * Math.min(1f, dt * ((v > lev[i]) ? 14f : 4f)));
		}
	}

	// ---- çizim ----

	private float px(float k, float q) {
		float o = 1 - q;
		return cx + k * rw * q + curve * w * .20f * o * o * o;
	}

	private float py(float q) {
		return hy + gh * q;
	}

	private void glow(Canvas c, float x, float y, float rx, float ry, int color, float a) {
		if ((a <= .01f) || (rx < .5f) || (ry < .1f)) return;
		int k = color | 0xFF000000;
		RadialGradient s = glows.get(k);
		if (s == null) {
			if (glows.size() > 24) glows.clear();
			s = new RadialGradient(0, 0, 1, new int[]{k, al(k, .34f), al(k, 0f)}, new float[]{0f, .33f, 1f}, Shader.TileMode.CLAMP);
			glows.put(k, s);
		}
		m.setScale(rx, ry);
		m.postTranslate(x, y);
		s.setLocalMatrix(m);
		g.setShader(s);
		g.setColor(0xFFFFFFFF);
		g.setAlpha(Math.round(255 * Math.min(1f, a)));
		c.drawRect(x - rx, y - ry, x + rx, y + ry, g);
	}

	private void fill(int color) {
		p.setShader(null);
		p.setStyle(Paint.Style.FILL);
		p.setColor(color);
	}

	private void line(int color, float width) {
		p.setShader(null);
		p.setStyle(Paint.Style.STROKE);
		p.setStrokeWidth(width);
		p.setColor(color);
	}

	private void shade(Canvas c, Shader s, float top, float bottom) {
		fill(0xFFFFFFFF);
		p.setShader(s);
		c.drawRect(0, top, w, bottom, p);
		p.setShader(null);
	}

	/** Yol boyunca uzanan şerit (kenar çizgisi, asfalt). */
	private void band(Path to, float k0, float k1) {
		to.rewind();
		for (int i = 0; i <= STEPS; i++) {
			float k = i / (float) STEPS, q = MIN_Q + (1 - MIN_Q) * k * k;
			if (i == 0) to.moveTo(px(k0, q), py(q));
			else to.lineTo(px(k0, q), py(q));
		}
		for (int i = STEPS; i >= 0; i--) {
			float k = i / (float) STEPS, q = MIN_Q + (1 - MIN_Q) * k * k;
			to.lineTo(px(k1, q), py(q));
		}
		to.close();
	}

	@Override
	public void draw(@NonNull Canvas c) {
		Rect b = getBounds();
		if ((w <= 0) || (h <= 0)) return;
		long now = SystemClock.uptimeMillis();
		float dt = clamp((now - last) / 1000f, 0f, .12f);
		last = now;
		boolean moves = (kind != TILE) && YoldaMotion.calm(), play = YoldaArt.playing() && sings();
		YoldaMapsNav.Guide gd = YoldaMapsNav.guide();
		if (gd == null) guideM = -1;
		else if (gd.meters() != guideM) turnM = guideM = gd.meters();
		int weather = YoldaSky.current();
		light(weather);
		if (moves) step(dt, gd, play);
		else {
			brake = 0;
			if (gd != null) {
				turnM = guideM;
				curve = 0;
			} else if (dist == 0) curve = .55f;
			bass = play ? .5f : 0f;
			bars(-1, play);
		}
		int sv = c.save();
		c.translate(b.left, b.top);
		c.clipPath(clip);
		if (window) {
			if (bare) open(c, play);
			else {
				pane(c, play);
				rim.draw(c);
			}
			c.restoreToCount(sv);
			unscheduleSelf(tick);
			if (moves && play) scheduleSelf(tick, now + (YoldaGlow.holding(now) ? 100 : car ? 66 : 33));
			else if (!YoldaMotion.still()) scheduleSelf(tick, now + 1000);
			return;
		}
		heaven(c, play);
		town(c, play);
		road(c);
		if (gd != null) route(c, YoldaMapsNav.turnOf(gd.street()));
		if (kind != TILE) {
			lamps(c);
			radar(c);
			if (moves) traffic(c);
		}
		if (ride) car(c, gd);
		if (kind != TILE) fall(c, weather);
		shade(c, scrim, 0, h);
		if (scrim2 != null) shade(c, scrim2, 0, h);
		rim.draw(c);
		c.restoreToCount(sv);
		unscheduleSelf(tick);
		if (kind == TILE) return;
		if (moves) scheduleSelf(tick, now + (YoldaGlow.holding(now) ? 100 : car ? 66 : 33));
		else if (!YoldaMotion.still()) scheduleSelf(tick, now + 1000); // radar yakın: sahne durur, levha saniyede bir yaklaşır
	}

	/** Gök, yıldızlar, ufuktaki güneş / ay ya da çalan şarkının kapağı, dağlar. */
	private void heaven(Canvas c, boolean play) {
		shade(c, sky, 0, hy + 1);
		if (night > .2f) {
			for (int k = 0; k < 3; k++) { // üç küme ayrı ayrı parıldar
				int n = 0;
				for (int i = k; i < STARS; i += 3) {
					stars[n++] = YoldaSky.rnd(i, 1) * w;
					stars[n++] = YoldaSky.rnd(i, 2) * hy * .72f;
				}
				line(al(0xFFFFFFFF, night * (.38f + .32f * (float) Math.sin(t * (.7f + k * .4f) + k * 2))), (1f + k * .45f) * Math.max(u, d * .7f));
				c.drawPoints(stars, 0, n, p);
			}
		}
		boolean song = cover != null;
		boolean low = kind == GUIDE; // yol tarifinde güneş ufukta alçak: sokak adının arkasına gelmesin
		float r = hy * (song ? .42f : low ? .17f : .25f) * (1 + .05f * bass), x = px(0, 0) - curve * w * .06f, y = hy - r * (song ? .84f : low ? .35f : .70f);
		boolean dial = (kind == CLOCK) && (dialR > 0);
		if (dial) {
			x = dialX;
			y = dialY;
			r = dialR;
		}
		float wide = dial ? 1.9f : 3.4f;
		glow(c, x, y, r * (wide + 1.1f * bass), r * (wide + 1.1f * bass), glow, .50f + .3f * bass);
		if (play) for (int i = 0; i < 3; i++) { // sesle açılan halkalar
			float k = (t * .45f + i / 3f) % 1f;
			line(al(glow, (1 - k) * .38f), 1.2f * u);
			c.drawCircle(x, y, r * (1.08f + k * 1.4f), p);
		}
		if (dial) { // kadranı saat çizer
		} else if (song && (metal != null)) { // metalde plak doğar: oluklar, ortasında dönen kapak
			fill(0xFF0C0A0E);
			c.drawCircle(x, y, r, p);
			for (int i = 0; i < 4; i++) {
				line(0x24FFFFFF, Math.max(1f, r * .01f));
				c.drawCircle(x, y, r * (.68f + i * .08f), p);
			}
			line(metal.m(), r * .035f);
			c.drawCircle(x, y, r * .98f, p);
			picture(c, x, y, r * .60f, (t * 90f) % 360f);
		} else if (song) {
			picture(c, x, y, r, 0f);
			line(0x8CFFFFFF, 1.1f * u);
			c.drawCircle(x, y, r, p);
		} else {
			fill(0xFFFFFFFF);
			m.setScale(r, r);
			m.postTranslate(x, y);
			disc.setLocalMatrix(m);
			p.setShader(disc);
			c.drawCircle(x, y, r, p);
			p.setShader(null);
		}
		for (int l = 0; l < 2; l++) {
			float sh = curve * w * (.05f + .05f * l) + dist * .05f * (l + 1) * u;
			path.rewind();
			path.moveTo(0, hy + 1);
			for (int i = 0; i <= HILL; i++) {
				float hx = w * i / HILL, k = (hx + sh + 900 * l) / w;
				path.lineTo(hx, hy - h * ((l == 0) ? .13f : .075f)
						* (float) (.5 + .28 * Math.sin(k * 5.1 + l) + .16 * Math.sin(k * 11.3 + 2 * l) + .06 * Math.sin(k * 27)));
			}
			path.lineTo(w, hy + 1);
			path.close();
			fill(mix(s2, mix(base, 0xFF000000, .3f), (l == 0) ? .42f : .72f));
			c.drawPath(path, p);
		}
	}

	private void picture(Canvas c, float x, float y, float r, float turn) {
		Bitmap bm = cover.bmp();
		float k = 2 * r / Math.min(bm.getWidth(), bm.getHeight());
		m.setScale(k, k);
		m.postTranslate(x - bm.getWidth() * k / 2, y - bm.getHeight() * k / 2);
		if (turn != 0) m.postRotate(turn, x, y);
		artSh.setLocalMatrix(m);
		art.setShader(artSh);
		c.drawCircle(x, y, r, art);
	}

	/** Şehir: her bina bir ses çubuğu; ışıklı pencereler. */
	private void town(Canvas c, boolean play) {
		float bw = w / BARS, wide = bw * .84f, row = Math.max(4.2f * u, 3f * d);
		int n = 0, k = 0;
		fill(0xFFFFFFFF);
		p.setShader(city);
		for (int i = 0; i < BARS; i++) {
			float o = Math.abs(i - (BARS - 1) / 2f) / (BARS / 2f), x = i * bw + bw * .08f;
			float bh = Math.min(hy * .72f, h * (.032f + .05f * YoldaSky.rnd(i, 7) + .20f * lev[i]) * (.62f + .5f * o));
			c.drawRect(x, hy - bh, x + wide, hy + 1, p);
			caps[k++] = x;
			caps[k++] = hy - bh;
			caps[k++] = x + wide;
			caps[k++] = hy - bh;
			for (int r = 0; (r < FLOORS) && ((4 * u + r * row) < bh - row * .5f); r++)
				for (int s = 0; s < 3; s++) {
					if (YoldaSky.rnd(i * 31 + r * 7 + s, 5) < .55f - .25f * night) continue;
					float wx = i * bw + bw * (.20f + .24f * s), wy = hy - bh + 4 * u + r * row;
					win[n++] = wx;
					win[n++] = wy;
					win[n++] = wx + bw * .13f;
					win[n++] = wy;
				}
		}
		p.setShader(null);
		p.setStrokeCap(Paint.Cap.BUTT);
		if (play) {
			line(al(0xFFFFFFFF, .62f), Math.max(1f, 1.1f * u));
			c.drawLines(caps, p);
		}
		line(al((metal != null) ? metal.hi() : 0xFFFFD68C, .28f + .55f * night), Math.max(1f, 1.7f * u));
		c.drawLines(win, 0, n, p);
		p.setStrokeCap(Paint.Cap.ROUND);
		shade(c, haze, hy - h * .10f, hy);
	}

	private void road(Canvas c) {
		shade(c, ground, hy, h);
		float gap = 4f, z0 = dist % gap;
		int field = mix(accent, 0xFFFFFFFF, .1f);
		for (int i = 18; i >= 0; i--) { // yerdeki ışık şeritleri: hız hissi
			float z = 1 + i * gap / 3 - z0 / 3;
			if (z < .8f) continue;
			float q = 1 / z, q2 = 1 / (z + .10f + .25f * q);
			fill(al(field, .045f * (1 - q * .6f)));
			c.drawRect(0, py(q2), w, Math.max(py(q2) + 1, py(q)), p);
		}
		band(path, -1.10f, 1.10f);
		fill(mix(g0, 0xFF000000, .55f));
		c.drawPath(path, p);
		band(path, -1f, 1f);
		fill(0xFFFFFFFF);
		p.setShader(tar);
		c.drawPath(path, p);
		p.setShader(null);
		int sv = c.save(); // ufuktaki ışığın asfalttaki yansıması
		c.clipPath(path);
		glow(c, px(0, 0) - curve * w * .06f, hy, hy * .56f, gh * .95f, glow, .42f + .35f * bass);
		c.restoreToCount(sv);
		for (int e = -1; e <= 1; e += 2) {
			band(side, e * .955f - .055f, e * .955f + .055f);
			g.setShader(null);
			g.setColor(al(accent, .20f));
			c.drawPath(side, g);
			band(side, e * .955f - .018f, e * .955f + .018f);
			fill(al(mix(accent, 0xFFFFFFFF, .55f), .95f));
			c.drawPath(side, p);
		}
		float per = 3.2f, from = dist % per;
		for (int i = 20; i >= 0; i--) { // şerit çizgileri
			float z0i = .55f + i * per / 3 - from / 3, z = Math.max(.95f, z0i), z2 = z0i + .42f;
			if (z2 <= z) continue;
			float a = 1 / z, q = 1 / z2;
			fill(al(0xFFFFFFFF, .85f * Math.min(1f, .25f + a * .8f)));
			for (int e = -1; e <= 1; e += 2) {
				path.rewind();
				path.moveTo(px(e * .32f - .013f, q), py(q));
				path.lineTo(px(e * .32f + .013f, q), py(q));
				path.lineTo(px(e * .32f + .013f, a), py(a));
				path.lineTo(px(e * .32f - .013f, a), py(a));
				path.close();
				c.drawPath(path, p);
			}
		}
	}

	/** Rota: asfaltta akan ışık şeridi; dönüş yerinde yan yol açılır, şerit oraya kıvrılır. {@code dir} 0: düz devam. */
	private void route(Canvas c, int dir) {
		float st = (dir == 0) ? .10f : turnDepth(turnM), yt = py(st), rh = gh * st * st * .30f + 3 * u, ym = yt - rh * .32f;
		float xc = px(0, st), wt = rw * st * .15f, tk = Math.max(2.4f * u, rh * .62f);
		float end = clamp(xc + dir * Math.max(w * .20f, rw * st * 1.75f), 14 * u, w - 14 * u);
		if (dir != 0) {
			float xe = (dir > 0) ? (w + 4) : -4, x0 = px(dir * .30f, st), y2 = yt - rh * 1.35f, y1 = yt + rh * .45f;
			fill(mix(base, 0xFF191A22, .75f));
			c.drawRect(Math.min(x0, xe), y2, Math.max(x0, xe), y1, p);
			line(al(mix(accent, 0xFFFFFFFF, .5f), .75f), Math.max(1f, 3 * u * st));
			float xs = px(dir * .98f, st);
			c.drawLine(xs, y1, xe, y1, p);
			c.drawLine(xs, y2, xe, y2, p);
		}
		ribbon(dir, st, xc, wt, ym, tk, end, 5 * u);
		g.setShader(null);
		g.setColor(al(ROUTE, .14f));
		c.drawPath(path, g);
		ribbon(dir, st, xc, wt, ym, tk, end, 2.2f * u);
		g.setColor(al(ROUTE, .25f + .05f * (float) Math.sin(t * 4)));
		c.drawPath(path, g);
		ribbon(dir, st, xc, wt, ym, tk, end, 0);
		if ((routeSh == null) || (Math.abs(routeAt - yt) > 1)) {
			routeAt = yt;
			routeSh = down(yt - rh, h, new int[]{0xFFE6FBFF, 0xFF7FDCFF, 0xFF2F9DFF, 0xFF1360FF}, new float[]{0f, .18f, .55f, 1f});
		}
		fill(0xFFFFFFFF);
		p.setShader(routeSh);
		c.drawPath(path, p);
		p.setShader(null);
		if (dir != 0) { // ok başı
			float ah = tk * 1.15f + 3 * u;
			path.rewind();
			path.moveTo(end - dir, ym - ah);
			path.lineTo(clamp(end + dir * ah * 1.35f, 2 * u, w - 2 * u), ym);
			path.lineTo(end - dir, ym + ah);
			path.close();
			fill(0xFFE6FBFF);
			c.drawPath(path, p);
		}
		float flow = (dist * .33f + t * .9f) % .8f;
		for (int i = 0; i < 10; i++) { // akan ok izleri
			float q = 1 / Math.max(.7f, .9f + i * .8f - flow);
			if ((q < st * 1.35f) || (q > 1.2f)) continue;
			float x = px(0, q), y = py(q), ww = rw * q * .08f, hh = gh * q * q * .05f + 1;
			path.rewind();
			path.moveTo(x - ww, y + hh);
			path.lineTo(x, y - hh);
			path.lineTo(x + ww, y + hh);
			line(0xE6FFFFFF, Math.max(1f, 2.6f * u * q));
			c.drawPath(path, p);
		}
		if (dir != 0) for (int i = 0; i < 3; i++) {
			float k = (t * .8f + i / 3f) % 1f, from = xc + dir * wt * 2, x = from + (end - from) * k, hh = tk * .30f;
			path.rewind();
			path.moveTo(x - dir * hh, ym - hh);
			path.lineTo(x, ym);
			path.lineTo(x - dir * hh, ym + hh);
			line(al(0xFF1360FF, .9f * (float) Math.sin(k * Math.PI)), Math.max(1.4f * u, tk * .14f));
			c.drawPath(path, p);
		}
	}

	/** Şeridin dış çizgisi; {@code o}: çevresindeki parıltı payı. */
	private void ribbon(int dir, float st, float xc, float wt, float ym, float tk, float end, float o) {
		int out = (dir == 0) ? 1 : dir, n = 0;
		float from = (dir == 0) ? st : (st * 1.12f);
		for (int i = 0; i < 14; i++) { // alttan yukarı daralır
			float k = i / 13f, q = 1.15f + (from - 1.15f) * (1 - (1 - k) * (1 - k));
			ribX[n] = px(0, q);
			ribX[STEPS + n] = rw * q * .15f + o;
			ribY[n++] = py(q);
		}
		path.rewind();
		for (int i = 0; i < n; i++) {
			float x = ribX[i] - out * ribX[STEPS + i];
			if (i == 0) path.moveTo(x, ribY[i]);
			else path.lineTo(x, ribY[i]);
		}
		if (dir != 0) {
			float r = Math.max(wt * 1.6f, tk * 1.4f), top = ym - tk / 2 - o, bot = ym + tk / 2 + o;
			path.quadTo(xc - dir * (wt + o), top, xc - dir * wt + dir * r, top);
			path.lineTo(end, top);
			path.lineTo(end, bot);
			path.lineTo(xc + dir * (wt + r * .5f), bot);
			path.quadTo(xc + dir * (wt + o), bot, ribX[n - 1] + dir * ribX[STEPS + n - 1], Math.max(ribY[n - 1], bot + tk * .4f));
		}
		for (int i = n - 1; i >= 0; i--) path.lineTo(ribX[i] + out * ribX[STEPS + i], ribY[i]);
		path.close();
	}

	private void lamps(Canvas c) {
		float pp = 9f, from = dist % pp;
		int post = mix(base, 0xFF5A5E6E, .6f);
		for (int i = 6; i >= 0; i--) {
			float z = .8f + i * pp / 3 - from / 3;
			if (z < .67f) continue;
			float q = 1 / z, f = clamp((1.5f - q) * 3, 0, 1) * clamp(q * 9, 0, 1), y = py(q), lh = h * .56f * q;
			for (int e = -1; e <= 1; e += 2) {
				float x = px(e * 1.22f, q), lx = x - e * rw * .24f * q, ly = y - lh * 1.05f, r = Math.max(2 * u, h * .17f * q);
				path.rewind();
				path.moveTo(x, y);
				path.lineTo(x, y - lh);
				path.quadTo(x, y - lh * 1.06f, lx, y - lh * 1.06f);
				line(al(post, f), Math.max(1f, 3.2f * u * q));
				c.drawPath(path, p);
				float k = (.25f + .75f * night) * f;
				glow(c, lx, ly, r, r, 0xFFFFC478, .85f * k);
				glow(c, px(e * .72f, q), y, rw * .5f * q, rw * .08f * q, 0xFFFFC98C, .30f * k);
			}
		}
	}

	/** Öndeki radar: sınır levhası gerçek uzaklığıyla yaklaşır. */
	private void radar(Canvas c) {
		YoldaRadarCore.Ahead ah = YoldaRadar.ahead;
		if ((ah == null) || (ah.meters() > 1500)) return;
		float q = 1f / (1f + ah.meters() / 70f), x = px(1.36f, q), y = py(q), ph = h * .50f * Math.max(q, .20f), r = Math.max(9 * d, h * .11f * q);
		x = clamp(x, r * 1.3f, w - r * 1.3f);
		line(0xFF9AA0AD, Math.max(d, 3 * u * q));
		c.drawLine(x, y, x, y - ph, p);
		y -= ph;
		glow(c, x, y, r * 2.4f, r * 2.4f, 0xFFFF463C, .40f + .30f * (float) Math.sin(t * 5));
		fill(0xFFE5322D);
		c.drawCircle(x, y, r, p);
		fill(0xFFFFFFFF);
		c.drawCircle(x, y, r * .76f, p);
		int lim = (ah.cam().limit() > 0) ? ah.cam().limit() : YoldaRadar.limit;
		fill(0xFF15131A);
		p.setTextAlign(Paint.Align.CENTER);
		p.setTextSize(r * ((lim >= 100) ? .72f : .92f));
		c.drawText((lim > 0) ? String.valueOf(lim) : "!", x, y - (p.ascent() + p.descent()) / 2, p);
	}

	/** Karşıdan gelen araçların farları. */
	private void traffic(Canvas c) {
		for (int i = 0; i < 3; i++) {
			float z = 18 - ((t * (3 + speed * .06f) + i * 7.3f) % 18);
			if (z < 1.3f) continue;
			float q = 1 / z, x = px(-.66f, q), y = py(q) - gh * .10f * q, r = Math.max(2 * u, h * .085f * q), a = clamp((.75f - q) * 4, 0, 1);
			for (int e = -1; e <= 1; e += 2) glow(c, x + e * rw * .075f * q, y, r, r, 0xFFFFF6E0, .95f * a);
		}
	}

	// ---- bizim araba ----

	/** Gövde bir kez çizilir; ışıkları her karede üstüne gelir. */
	private void car(Canvas c, @Nullable YoldaMapsNav.Guide gd) {
		if (carH < 8) return;
		if (body == null) body = carBody();
		float k = carH / 100f, x = cx + (float) Math.sin(t * .7) * .6f * u + curve * 2 * u;
		float y = h * (1 - floor) - ((kind == PLAYER) ? 1 : 7) * u + (float) Math.sin(t * 9) * speed * .002f * u;
		if (kind == TILE) y = h * .80f;
		art.setShader(null);
		c.drawBitmap(body, x - body.getWidth() / 2f, y - carH * 1.02f, art);
		float on = .45f + .55f * brake;
		for (int e = -1; e <= 1; e += 2)
			glow(c, x + e * 62 * k, y - 44 * k, (26 + 34 * brake) * k, (26 + 34 * brake) * k, 0xFFFF2834, .75f * on);
		path.rewind();
		path.moveTo(x - 73 * k, y - 49 * k);
		path.lineTo(x - 60 * k, y - 47 * k);
		path.lineTo(x + 60 * k, y - 47 * k);
		path.lineTo(x + 73 * k, y - 49 * k);
		path.lineTo(x + 72 * k, y - 40 * k);
		path.lineTo(x + 56 * k, y - 43 * k);
		path.lineTo(x - 56 * k, y - 43 * k);
		path.lineTo(x - 72 * k, y - 40 * k);
		path.close();
		fill(mix(0xFF960A16, 0xFFFF464E, on));
		c.drawPath(path, p);
		fill(al(0xFFFFC8C8, .35f + .6f * brake));
		c.drawRect(x - 58 * k, y - 45.8f * k, x + 58 * k, y - 44.6f * k, p);
		if ((gd != null) && (turnM < 250) && ((((int) (t * 2.6f)) & 1) == 0)) { // sinyal
			int dir = YoldaMapsNav.turnOf(gd.street());
			if (dir != 0) glow(c, x + dir * 66 * k, y - 44 * k, 34 * k, 34 * k, 0xFFFFA02A, 1f);
		}
	}

	private Bitmap carBody() {
		Bitmap b = Bitmap.createBitmap(Math.max(1, Math.round(carW * 1.3f)), Math.max(1, Math.round(carH * 1.14f)), Bitmap.Config.ARGB_8888);
		Canvas c = new Canvas(b);
		float k = carH / 100f;
		c.translate(b.getWidth() / 2f, carH * 1.02f);
		c.scale(k, k); // 160×100 birim, yerden yukarı eksi
		Paint q = new Paint(Paint.ANTI_ALIAS_FLAG);
		q.setShader(new RadialGradient(0, 0, 100, new int[]{0xD9000000, 0x99000000, 0}, new float[]{0f, .65f, 1f}, Shader.TileMode.CLAMP));
		c.save();
		c.scale(1, .11f);
		c.drawCircle(0, 0, 100, q);
		c.restore();
		q.setShader(null);
		q.setColor(0xFF050507);
		c.drawRoundRect(-72, -26, -52, 1, 5, 5, q);
		c.drawRoundRect(52, -26, 72, 1, 5, 5, q);
		int b1 = mix(base, 0xFF464A58, .55f), b2 = mix(base, 0xFF0A0A0E, .75f);
		if (metal != null) b1 = mix(b1, metal.lo(), .45f);
		Path s = new Path(); // tavan
		s.moveTo(-52, -56);
		s.cubicTo(-46, -80, -38, -93, -28, -95);
		s.cubicTo(-10, -98, 10, -98, 28, -95);
		s.cubicTo(38, -93, 46, -80, 52, -56);
		s.close();
		q.setColor(0xFFFFFFFF);
		q.setShader(down(-97, -54, new int[]{mix(b1, 0xFFFFFFFF, .22f), b2}, null));
		c.drawPath(s, q);
		s.rewind(); // arka cam
		s.moveTo(-43, -57);
		s.cubicTo(-38, -76, -33, -87, -25, -89);
		s.cubicTo(-9, -91, 9, -91, 25, -89);
		s.cubicTo(33, -87, 38, -76, 43, -57);
		s.close();
		q.setShader(new LinearGradient(-40, -90, 40, -56, new int[]{0xFF2B3242, 0xFF0C0E15, 0xFF1B2130, 0xFF07080C},
				new float[]{0f, .45f, .55f, 1f}, Shader.TileMode.CLAMP));
		c.drawPath(s, q);
		s.rewind(); // gövde
		s.moveTo(-78, -20);
		s.cubicTo(-82, -36, -80, -50, -70, -55);
		s.cubicTo(-56, -61, -40, -62, 0, -62);
		s.cubicTo(40, -62, 56, -61, 70, -55);
		s.cubicTo(80, -50, 82, -36, 78, -20);
		s.cubicTo(77, -11, 73, -8, 64, -8);
		s.lineTo(-64, -8);
		s.cubicTo(-73, -8, -77, -11, -78, -20);
		s.close();
		q.setShader(down(-62, -8, new int[]{mix(b1, 0xFFFFFFFF, .34f), b1, mix(b1, b2, .7f), 0xFF08080B}, new float[]{0f, .16f, .55f, 1f}));
		c.drawPath(s, q);
		q.setShader(null);
		q.setStyle(Paint.Style.STROKE);
		q.setStrokeWidth(.9f);
		q.setColor(0x4DFFFFFF);
		s.rewind();
		s.moveTo(-68, -55);
		s.cubicTo(-50, -61, 50, -61, 68, -55);
		c.drawPath(s, q);
		q.setStyle(Paint.Style.FILL);
		q.setColor(0xFF060609);
		s.rewind(); // tampon
		s.moveTo(-58, -20);
		s.lineTo(58, -20);
		s.lineTo(52, -9);
		s.lineTo(-52, -9);
		s.close();
		c.drawPath(s, q);
		q.setColor(0xFFE9ECF2); // plaka
		c.drawRoundRect(-17, -33, 17, -24, 1.6f, 1.6f, q);
		q.setColor(0xFF2450B8);
		c.drawRect(-17, -33, -13, -24, q);
		q.setColor(0xFF15131A);
		q.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
		q.setTextAlign(Paint.Align.CENTER);
		q.setTextSize(6.6f);
		c.drawText("YOLDA", 2.4f, -26, q);
		return b;
	}

	/** Yağmur ve kar; hızlandıkça üstümüze gelir. */
	private void fall(Canvas c, int weather) {
		float v = speed / 100f;
		if ((weather == YoldaSky.RAIN) || (weather == YoldaSky.STORM)) {
			for (int i = 0; i < 54; i++) {
				float z = .3f + YoldaSky.rnd(i, 11) * .9f, k = (YoldaSky.rnd(i, 12) + t * (1.1f + z)) % 1.1f;
				float x = YoldaSky.rnd(i, 13) * w * 1.2f - w * .1f, dx = (x - cx) * .5f * v;
				line(al(0xFFCDE4FF, .16f + .3f * z), Math.max(1f, .9f * u * z));
				c.drawLine(x + dx * k, k * h, x + dx * (k + .09f), (k + .07f * z + .02f) * h, p);
			}
		} else if ((weather == YoldaSky.SNOW) || (weather == YoldaSky.WINTER)) {
			for (int i = 0; i < 64; i++) {
				float z = .35f + YoldaSky.rnd(i, 11), k = (YoldaSky.rnd(i, 12) + t * (.16f + .18f * z)) % 1.05f, x0 = YoldaSky.rnd(i, 13);
				fill(al(0xFFFFFFFF, .30f + .32f * z));
				c.drawCircle(x0 * w + (float) Math.sin(t * .8 + i) * 7 * u + (x0 - .5f) * w * .3f * k * v, k * h, (.6f + 1.1f * z) * u, p);
			}
		}
	}

	@Override
	public void getOutline(@NonNull Outline o) {
		o.setRoundRect(getBounds(), rad);
	}

	@Override
	public void setAlpha(int alpha) {
	}

	@Override
	public void setColorFilter(@Nullable ColorFilter cf) {
	}

	@Override
	public int getOpacity() {
		return PixelFormat.TRANSLUCENT;
	}
}
