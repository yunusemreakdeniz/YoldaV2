package me.aap.fermata.ui.view;

import android.content.Context;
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
import android.graphics.drawable.LayerDrawable;
import android.os.SystemClock;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.HashMap;
import java.util.Map;

/**
 * Her kartın kendi canlı sahnesi: camın üstünde, kartın renginde ışıkla çizilir (dönen radar, dalgalanan yakıt, ışık
 * izli trafik…). Kartın cam zemini, kenarı ve merceği olduğu gibi kalır; sahne yazılara doğru söner. Küçük kutular
 * sırayla canlanır (hepsi birden çizilmez).
 */
public final class YoldaScene extends Drawable {
	private final String kind;
	private final Context ctx;
	private final boolean tile, car;
	private boolean behind; // dar kart: çizim yazının arkasında kalır
	private final float rad;
	private float foot;
	private final int A, B, H, D;
	private static final int W = 0xFFFFFFFF;
	private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG), g = new Paint(Paint.ANTI_ALIAS_FLAG), veil = new Paint();
	private final RectF area = new RectF();
	private static int born;
	private final int turn = born++;
	/** Kutuların canlanma sırası: her birine bu kadar süre, tur bu kadar kutuluk. */
	private static final int TURN_MS = 2800, TURNS = 4;
	private float power = 1f, headH, headR, roof, endR;
	private boolean tall, corner;
	private boolean wide;
	/** Süs çiziminin yerine kartın gerçek verisi. */
	@Nullable
	private YoldaLive live;
	private final RectF liveAt = new RectF();
	private final float text; // kutunun altındaki iki satır yazı (px)
	private final int t0, t1, t2;
	private Shader side, down, tint;
	private final Paint wash = new Paint();
	private final Path path = new Path(), clip = new Path();
	private final RectF r = new RectF();
	private final Matrix m = new Matrix();
	private final Map<Integer, Shader> cache = new HashMap<>();
	private final YoldaWaves ear = new YoldaWaves(null, 1f);
	private final Runnable tick = this::invalidateSelf;
	private Canvas c;
	private double t = 3.2;
	private long last;
	private float cx, cy, k;

	private YoldaScene(Context ctx, String kind, int c1, int c2, float rad, float foot, boolean tile, boolean car) {
		this.ctx = ctx;
		this.kind = kind;
		this.tile = tile;
		this.car = car;
		this.rad = rad;
		this.foot = foot;
		text = 54 * ctx.getResources().getDisplayMetrics().density;
		YoldaMetal.Tone mt = YoldaMetal.on(ctx) ? YoldaMetal.tone(ctx) : null;
		A = (mt != null) ? mt.m() : (c1 | 0xFF000000);
		B = (mt != null) ? mt.lo() : (c2 | 0xFF000000);
		H = (mt != null) ? mt.hi() : YoldaRoad.mix(A, W, .55f);
		D = YoldaRoad.mix(B, 0xFF08070B, .78f);
		t0 = YoldaStyle.alpha(YoldaGlass.deep(A), (mt != null) ? .12f : tile ? .50f : .42f); // camın kendi rengi: yazı okunacak kadar koyu
		t1 = YoldaStyle.alpha(YoldaGlass.deep(YoldaRoad.mix(A, B, .5f)), (mt != null) ? .04f : .20f);
		t2 = YoldaStyle.alpha(YoldaGlass.deep(B), (mt != null) ? .18f : tile ? .62f : .55f);
		p.setStrokeJoin(Paint.Join.ROUND);
		p.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
		p.setTextAlign(Paint.Align.CENTER);
		g.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.ADD));
		veil.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));
	}

	/** Sahnenin gücü: yazıların arkasında kalıyorsa kısılır. */
	public YoldaScene power(float v) {
		power = v;
		invalidateSelf();
		return this;
	}

	/** Kartın verisi varsa süs çizimi yerine o gösterilir (null: yine süs çizimi). */
	public YoldaScene live(Context ctx, @Nullable YoldaLive.Data d, int accent) {
		live = (d == null) ? null : YoldaLive.of(ctx, d, accent);
		onBoundsChange(getBounds());
		invalidateSelf();
		return this;
	}

	/** Göstergenin yeri: kutuda yazının üstünde bütün en, geniş kartta sağ yarı, büyük kartta sahnenin alanı. */
	private void liveBox(Rect b, float floor) {
		float u = text / 54, w = b.width(), h = b.height();
		if (tile && !wide) liveAt.set(b.left + 16 * u, b.top + Math.min(14 * u, h * .11f), b.right - 14 * u, b.top + floor - 3 * u);
		else if (wide) liveAt.set(b.left + w * .58f, b.top + h * .16f, b.right - 18 * u, b.bottom - h * .16f);
		else {
			liveAt.set(area);
			liveAt.inset(area.width() * .06f, area.height() * .10f);
		}
		float cap = (tile && !wide) ? 64 * u : 128 * u; // yüksek kutuda eğri dikine uzamasın
		if (liveAt.height() > cap) {
			if (tile && !wide) liveAt.bottom = liveAt.top + cap;
			else liveAt.inset(0, (liveAt.height() - cap) / 2);
		}
		if (live.data().round() && (!tile || wide)) { // kare gösterge alanın ortasında
			float s = Math.min(liveAt.width(), liveAt.height()), mx = liveAt.centerX(), my = liveAt.centerY();
			liveAt.set(mx - s / 2, my - s / 2, mx + s / 2, my + s / 2);
		}
	}

	/** Pano'nun geniş kartı: sahne sağ yarıda, kartın boyunca. */
	public YoldaScene wide() {
		wide = true;
		onBoundsChange(getBounds());
		invalidateSelf();
		return this;
	}

	/** Üst köşedeki ve alttaki düğmelerin payı: sahne ikisinin arasında durur. */
	public YoldaScene between(float topPx, float footPx) {
		roof = topPx;
		foot = footPx;
		onBoundsChange(getBounds());
		invalidateSelf();
		return this;
	}

	/** Kareye yakın kart: yazılar burada biter, sahne altından başlar (640x480'de çizim yazının arkasında kalıyordu). */
	public YoldaScene under(float topPx) {
		below = topPx;
		onBoundsChange(getBounds());
		invalidateSelf();
		return this;
	}

	private float below;

	/** Alçak kart: en sağdaki düğmenin payı; çizim onun soluna çekilir (› çizimin üstüne biniyordu). */
	public YoldaScene end(float rightPx) {
		endR = rightPx;
		onBoundsChange(getBounds());
		invalidateSelf();
		return this;
	}

	/** Alt düğmesi yazının altında biten kart: sahne sağda, başlıktan kartın altına dek bütün boyu kullanır. */
	public YoldaScene tall(float topPx) {
		tall = true;
		return between(topPx, 0);
	}

	/** İç sayfanın öne çıkan kutusu: sahne en boy oranına bakmadan sağ üstte, alttaki düğmenin üzerinde durur. */
	public YoldaScene corner(float footPx) {
		corner = true;
		return between(0, footPx);
	}

	/** Gövdesi bütün eni kullanan kart: sahne başlığın sağında, düğmelerin solunda durur. */
	public YoldaScene head(float heightPx, float rightPx) {
		headH = heightPx;
		headR = rightPx;
		onBoundsChange(getBounds());
		invalidateSelf();
		return this;
	}

	/** Geniş kartta sahneye ayrılan pay: yazılar kalan genişlikte durur. */
	public static final float SIDE = .40f;
	/** İç sayfa kutusunda sahnenin payı. */
	public static final float CORNER = .42f;

	/** Sahneyi görünümün bugünkü zemininin üstüne koyar; türün sahnesi yoksa dokunmaz. */
	@Nullable
	public static YoldaScene on(View v, String kind, int c1, int c2, float radiusDp, boolean tile, boolean car) {
		Drawable bg = v.getBackground();
		if ((bg == null) || !has(kind)) return null;
		float d = v.getResources().getDisplayMetrics().density;
		int l = v.getPaddingLeft(), t = v.getPaddingTop(), r = v.getPaddingRight(), b = v.getPaddingBottom();
		v.setBackground(null);
		YoldaScene s = new YoldaScene(v.getContext(), kind, c1, c2, radiusDp * d, 0, tile, car);
		v.setBackground(new Glass(bg, s));
		v.setPadding(l, t, r, b);
		return s;
	}

	/** Camın gölgesi ve köşesi camdan alınır. */
	private static final class Glass extends LayerDrawable {
		Glass(Drawable glass, Drawable scene) {
			super(new Drawable[]{glass, scene});
		}

		@Override
		public void getOutline(@NonNull Outline o) {
			getDrawable(0).getOutline(o);
		}
	}

	private static final String KINDS = " resume youtube ytch podcast media tv tvch radio radioch stream favs radar park trips "
			+ "pharmacy fuel fx prayer news status charger notes quickmsg calendar carcare traffic sports quake game phone calls mirror web url eq settings add music weather ";

	/** Türün sahnesi var mı (testler: hiçbir kart eksik kalmasın). */
	public static boolean has(String kind) {
		return KINDS.contains(" " + kind + " ");
	}

	@Override
	protected void onBoundsChange(@NonNull Rect b) {
		cache.clear();
		clip.reset();
		r.set(b);
		clip.addRoundRect(r, rad, rad, Path.Direction.CW);
		float w = b.width(), h = b.height();
		if ((w <= 0) || (h <= 0)) return;
		boolean flat = w > h * 1.35f, head = headH > 0;
		behind = !(corner || wide || tile || head || flat || (below > 0));
		tint = new LinearGradient(b.left, b.top, b.left + w, b.top + h, new int[]{t0, t1, t2}, new float[]{0f, .45f, 1f}, Shader.TileMode.CLAMP);
		float floor = Math.max(h * .42f, Math.min(h * .62f, h - text)); // kutuda yazı burada başlar
		if (corner) area.set(b.right - w * CORNER, b.top + h * .05f, b.right - w * .02f, Math.min(b.bottom - Math.max(foot, h * .05f), b.top + w * .5f));
		else if (wide) area.set(b.left + w * .56f, b.top + h * .06f, b.right - w * .02f, b.top + h * .94f);
		else if (tile) area.set(b.left + w * .30f, b.top + h * .05f, b.right - w * .03f, b.top + floor);
		else if (head) area.set(b.left + w * .52f, b.top + headH * .06f, b.right - headR, b.top + headH);
		else if (flat && tall) area.set(b.right - w * (SIDE + .05f), b.top + Math.max(roof, h * .05f), b.right - w * .015f, b.bottom - h * .04f);
		else if (flat && (endR > 0)) area.set(b.right - endR - w * .30f, b.top + h * .05f, b.right - endR, b.bottom - h * .05f);
		else if (flat) area.set(b.right - w * SIDE, b.top + Math.max(roof, h * .05f), b.right - w * .02f, b.bottom - Math.max(foot, h * .05f));
		else area.set(b.left + w * .08f, b.top + ((below > 0) ? below : (h * .24f)), b.right - w * .08f, b.bottom - Math.max(foot, h * .05f));
		if (live != null) liveBox(b, floor);
		if ((area.width() <= 0) || (area.height() <= 0)) {
			k = 0;
			return;
		}
		k = Math.min(area.width() / 205f, area.height() / (tile ? 130f : 142f));
		if (flat && !tile && !head && !tall && !corner && (roof > 0)) k *= .88f; // geniş çizim sağ üstteki düğmeye değmesin
		cx = (tile && !wide) ? (area.right - 102 * k) : (head && !wide) ? Math.max(area.centerX(), area.right - ("eq".equals(kind) ? 116 : 104) * k) : area.centerX(); // başlıktaki küçük çizim düğmenin yanında
		cy = area.centerY();
		if (corner) {
			side = fade(b.right - w * (CORNER + .02f), b.right - w * (CORNER - .08f), 0, false);
			down = null;
			return;
		}
		// yazılara doğru erime: yatay kartta sola, kutuda ve düğmelerin üstünde aşağıya
		if (wide) {
			side = fade(b.left + w * .44f, b.left + w * .62f, 0, false);
			down = null;
			return;
		}
		side = !(flat || head) ? null : head ? fade(b.left + w * .44f, b.left + w * .56f, 0, false) : tile ? fade(b.left + w * .04f, b.left + w * .5f, .15f, false)
				: tall ? fade(b.right - w * SIDE, b.right - w * (SIDE - .10f), 0, false) // yazının altına hiç girmez (Park'ta araba son harflere değiyordu)
				: fade(b.right - w * (SIDE + .14f), b.right - w * (SIDE - .06f), 0, false);
		down = tile ? fade(b.top + floor + h * .08f, b.top + floor - h * .06f, .04f, true)
				: head ? fade(b.top + headH * 1.2f, b.top + headH * .92f, .10f, true) : (foot > 0) ? fade(b.bottom - foot * .7f, b.bottom - foot * 1.25f, .12f, true) : null;
	}

	/** from: sönük uç (low), to: tam görünen uç. */
	private static Shader fade(float from, float to, float low, boolean vertical) {
		int a = al(W, low);
		return new LinearGradient(vertical ? 0 : from, vertical ? from : 0, vertical ? 0 : to, vertical ? to : 0, a, W, Shader.TileMode.CLAMP);
	}

	private static float w0(Rect b) {
		return b.width();
	}

	/** Kutunun sırası geldiyse canlanma payı (0…1, yumuşak başlar ve durur); değilse 0. */
	static double wake(long now, int turn) {
		if (Math.floorMod(now / TURN_MS, TURNS) != Math.floorMod(turn, TURNS)) return 0;
		return Math.sin(Math.PI * (now % TURN_MS) / TURN_MS);
	}

	/** Kutunun sırasına kalan süre (ms). */
	static long nap(long now, int turn) {
		long slots = Math.floorMod(Math.floorMod(turn, TURNS) - now / TURN_MS, (long) TURNS);
		return (slots == 0) ? 0 : (slots * TURN_MS - now % TURN_MS);
	}

	@Override
	public void draw(@NonNull Canvas canvas) {
		Rect b = getBounds();
		if (b.isEmpty() || (k <= 0)) return;
		long now = SystemClock.uptimeMillis();
		float dt = Math.min(.12f, (now - last) / 1000f);
		boolean go = YoldaMotion.calm();
		long nap = tile ? nap(now, turn) : 0;
		if (go && (nap == 0)) {
			t += tile ? dt * 1.5 * wake(now, turn) : dt;
			if ("eq".equals(kind)) ear.step(now, YoldaArt.playing(), true);
		}
		last = now;
		c = canvas;
		int sv = c.save();
		c.clipPath(clip);
		wash.setShader(tint);
		c.drawRect(b, wash);
		if (power <= 0) { // çizime yer yok: yalnız renk geçişi, canlandırma da dönmez
			c.restoreToCount(sv);
			c = null;
			unscheduleSelf(tick);
			return;
		}
		if ((live != null) && !("carcare".equals(kind) && YoldaCarArt.isOn(ctx, YoldaCarArt.CARDS))) { // bakımda kalan gün zaten yazıyor: Arabam açıksa halkanın yerinde araba durur
			boolean trip = "trips".equals(kind) && !tile && YoldaCarArt.isOn(ctx, YoldaCarArt.CARDS);
			float foot = liveAt.bottom;
			if (trip) liveAt.bottom -= liveAt.height() * .36f; // çubuklar yukarı çekilir, araba altlarında kalır
			glow(liveAt.centerX(), liveAt.centerY(), Math.max(liveAt.width(), liveAt.height()) * .62f, A, .20 * power);
			live.draw(c, liveAt, now, !go ? 0 : tile ? ((nap == 0) ? 1.5 * wake(now, turn) : 0) : 1);
			if ("radar".equals(kind) && !tile && YoldaCarArt.isOn(ctx, YoldaCarArt.CARDS)) { // yakındaki radarların önünde araba; öndeki radarlar üst yarıda kalır
				float aw = Math.min(liveAt.width() * 1.5f, Math.min(b.right - w0(b) * .02f - liveAt.centerX(), liveAt.centerX() - b.left) * 2);
				YoldaCarArt.draw(ctx, c, YoldaCarArt.FRONT, liveAt.centerX(), liveAt.bottom + aw * .06f, aw, power);
			}
			if (trip) {
				liveAt.bottom = foot;
				float q = YoldaCarArt.ratio(ctx, YoldaCarArt.SIDE), aw = Math.min(liveAt.width(), liveAt.height() * .46f / q);
				YoldaCarArt.draw(ctx, c, YoldaCarArt.SIDE, liveAt.centerX(), foot + aw * q * .10f, aw, power);
			}
			c.restoreToCount(sv);
			c = null;
			unscheduleSelf(tick);
			if (live.busy(now) && !YoldaMotion.still()) scheduleSelf(tick, YoldaMotion.next(now, car ? 50 : 24));
			else if (go) scheduleSelf(tick, YoldaMotion.next(now, Math.max(nap, (tile && car) ? 100 : (car || YoldaGlow.holding(now)) ? 66 : 40)));
			return;
		}
		int lay = c.saveLayerAlpha(b.left, b.top, b.right, b.bottom, Math.round(255 * power)); // sahne yazılara doğru camın içinde erir
		c.translate(cx, cy);
		c.scale(k, k);
		glow(0, 0, 130, A, .34);
		int in = c.save();
		paint(kind);
		c.restoreToCount(in);
		c.scale(1 / k, 1 / k);
		c.translate(-cx, -cy);
		for (Shader q : new Shader[]{side, down}) {
			if (q == null) continue;
			veil.setShader(q);
			c.drawRect(b, veil);
		}
		c.restoreToCount(lay);
		c.restoreToCount(sv);
		c = null;
		unscheduleSelf(tick);
		if (go) scheduleSelf(tick, YoldaMotion.next(now, Math.max(nap, (tile && car) ? 100 : (car || YoldaGlow.holding(now)) ? 66 : 40)));
	}

	// ---- küçük çizim dili: birimler sahnenin ortasından, x -100…100, y -70…70 ----

	private static double sin(double v) {
		return Math.sin(v);
	}

	private static double cos(double v) {
		return Math.cos(v);
	}

	private static double abs(double v) {
		return Math.abs(v);
	}

	private static double max(double a, double b) {
		return Math.max(a, b);
	}

	private static double min(double a, double b) {
		return Math.min(a, b);
	}

	private static double floor(double v) {
		return Math.floor(v);
	}

	private static double rnd(int i, int s) {
		return YoldaSky.rnd(i, s);
	}

	private static double frac(double v) {
		return v - Math.floor(v);
	}

	private static int al(int col, double a) {
		return (col & 0xFFFFFF) | ((int) Math.round(255 * Math.max(0, Math.min(1, a))) << 24);
	}

	private static int mix(int a, int b, double q) {
		return YoldaRoad.mix(a, b, (float) q);
	}

	private void glow(double x, double y, double rr, int col, double a) {
		if ((a <= .01) || (rr <= 0)) return;
		Shader s = cache.get(col);
		if (s == null) cache.put(col, s = new RadialGradient(0, 0, 1, new int[]{col, al(col, .34), al(col, 0)}, new float[]{0f, .33f, 1f}, Shader.TileMode.CLAMP));
		m.setScale((float) rr, (float) rr);
		m.postTranslate((float) x, (float) y);
		s.setLocalMatrix(m);
		g.setColor(W);
		g.setShader(s);
		g.setAlpha((int) Math.round(255 * Math.min(1, a)));
		c.drawRect((float) (x - rr), (float) (y - rr), (float) (x + rr), (float) (y + rr), g);
	}

	private void ink(int col, double a) {
		p.setShader(null);
		p.setStyle(Paint.Style.FILL);
		p.setColor(al(col, a));
	}

	private void pen(double wid, int col, double a) {
		p.setShader(null);
		p.setStyle(Paint.Style.STROKE);
		p.setStrokeCap(Paint.Cap.ROUND);
		p.setStrokeWidth((float) wid);
		p.setColor(al(col, a));
	}

	private void circ(double x, double y, double rr, int col, double a) {
		ink(col, a);
		c.drawCircle((float) x, (float) y, (float) max(0, rr), p);
	}

	private void ring(double x, double y, double rr, double wid, int col, double a) {
		pen(wid, col, a);
		c.drawCircle((float) x, (float) y, (float) max(0, rr), p);
	}

	private void arc(double x, double y, double rr, double from, double sweep, double wid, int col, double a) {
		pen(wid, col, a);
		c.drawArc((float) (x - rr), (float) (y - rr), (float) (x + rr), (float) (y + rr), (float) from, (float) sweep, false, p);
	}

	private void seg(double x0, double y0, double x1, double y1, double wid, int col, double a) {
		pen(wid, col, a);
		c.drawLine((float) x0, (float) y0, (float) x1, (float) y1, p);
	}

	private void box(double x, double y, double w, double h, double rr, int col, double a) {
		ink(col, a);
		c.drawRoundRect((float) x, (float) y, (float) (x + w), (float) (y + h), (float) rr, (float) rr, p);
	}

	private void frame(double x, double y, double w, double h, double rr, double wid, int col, double a) {
		pen(wid, col, a);
		c.drawRoundRect((float) x, (float) y, (float) (x + w), (float) (y + h), (float) rr, (float) rr, p);
	}

	private void mv(double x, double y) {
		path.rewind();
		path.moveTo((float) x, (float) y);
	}

	private void ln(double x, double y) {
		path.lineTo((float) x, (float) y);
	}

	private void qd(double x0, double y0, double x, double y) {
		path.quadTo((float) x0, (float) y0, (float) x, (float) y);
	}

	private void cb(double x0, double y0, double x1, double y1, double x, double y) {
		path.cubicTo((float) x0, (float) y0, (float) x1, (float) y1, (float) x, (float) y);
	}

	private void cl() {
		path.close();
	}

	private void fillP(int col, double a) {
		ink(col, a);
		c.drawPath(path, p);
	}

	/** Yolu yukarıdan aşağı geçişle doldurur. */
	private void gradP(int c0, double a0, double y0, int c1, double a1, double y1) {
		int key = java.util.Objects.hash(c0, a0, y0, c1, a1, y1);
		Shader s = cache.get(key);
		if (s == null) cache.put(key, s = new LinearGradient(0, (float) y0, 0, (float) y1, al(c0, a0), al(c1, a1), Shader.TileMode.CLAMP));
		ink(W, 1);
		p.setShader(s);
		c.drawPath(path, p);
		p.setShader(null);
	}

	private void penP(double wid, int col, double a) {
		pen(wid, col, a);
		c.drawPath(path, p);
	}

	private void word(String s, double x, double y, double size, int col, double a) {
		ink(col, a);
		p.setTextSize((float) size);
		c.drawText(s, (float) x, (float) y, p);
	}

	private void push(double x, double y, double deg, double s) {
		c.save();
		c.translate((float) x, (float) y);
		c.rotate((float) deg);
		c.scale((float) s, (float) s);
	}

	private void pop() {
		c.restore();
	}

	private static String day() {
		return String.valueOf(java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_MONTH));
	}

	private double beat() {
		return ear.swell();
	}

	// SAHNELER (tasarım denemesi bu bölümü olduğu gibi okur: v6/yol/kart.py)

	private void gear(double x, double y, double rr, int teeth, double deg, int col, double a) {
		push(x, y, deg, 1);
		for (int i = 0; i < teeth; i++) {
			push(0, 0, 360.0 * i / teeth, 1);
			box(-rr * .13, -rr * 1.18, rr * .26, rr * .4, rr * .06, col, a);
			pop();
		}
		ring(0, 0, rr * .78, rr * .38, col, a);
		ring(0, 0, rr * .98, 1.2, W, a * .5);
		ring(0, 0, rr * .40, 1.2, W, a * .3);
		pop();
	}

	private void globe(double x, double y, double rr, double spin) {
		glow(x, y, rr * 1.7, A, .7);
		circ(x, y, rr, D, .92);
		glow(x - rr * .3, y - rr * .35, rr * .9, A, .8);
		for (int i = 0; i < 6; i++) { // boylamlar döner
			double q = cos(frac(spin + i / 6.0) * 3.14159);
			pen(1.1, H, .25 + .45 * (1 - abs(q)));
			c.drawOval((float) (x - rr * abs(q)), (float) (y - rr), (float) (x + rr * abs(q)), (float) (y + rr), p);
		}
		for (int i = -2; i <= 2; i++) {
			double yy = i * rr * .33, ww = Math.sqrt(rr * rr - yy * yy);
			seg(x - ww, y + yy, x + ww, y + yy, 1, H, .32);
		}
		ring(x, y, rr, 1.8, H, .9);
	}

	private void screen(double x, double y, double w, double h, double a) {
		box(x, y, w, h, 9, D, .92 * a);
		frame(x, y, w, h, 9, 1.8, H, .8 * a);
	}

	private void waves(double x, double y, double from, double gap, int n, double deg, double sweep) {
		for (int i = 0; i < n; i++) {
			double q = frac(t * .35 + i / (n * 1.0));
			arc(x, y, from + q * gap * n, deg - sweep / 2, sweep, 2.6 * (1 - q) + .8, H, .95 * (1 - q) * min(1, q * 6));
		}
	}

	private void hills(double y, double h, double seed, int col, double a) {
		mv(-240, 90);
		for (int i = -24; i <= 16; i++) ln(i * 10, y - h * (.5 + .3 * sin(i * .5 + seed) + .2 * sin(i * 1.1 + seed * 2)));
		ln(160, 90);
		cl();
		fillP(col, a);
	}

	private void star(double x, double y, double rr, double deg, int col, double a) {
		for (int i = 0; i < 10; i++) {
			double an = (deg - 90 + i * 36) / 57.2958, q = (i % 2 == 0) ? rr : rr * .45;
			if (i == 0) mv(x + cos(an) * q, y + sin(an) * q);
			else ln(x + cos(an) * q, y + sin(an) * q);
		}
		cl();
		fillP(col, a);
	}

	private void paint(String s) {
		if (s.equals("radar")) { // dönen radar ekranı; "Arabam" açıksa önünde araba
			boolean my = YoldaCarArt.isOn(ctx, YoldaCarArt.CARDS);
			glow(0, 0, 100, A, .6);
			push(0, my ? -10 : 0, 0, 1);
			circ(0, 0, 60, D, .85);
			for (int i = 1; i <= 4; i++) ring(0, 0, i * 15, 1.1, H, .22 + .08 * i);
			seg(-60, 0, 60, 0, 1, H, .25);
			seg(0, -60, 0, 60, 1, H, .25);
			double a = t * 1.7;
			for (int i = 0; i < 24; i++) { // taramanın arkasında uzun, sönen iz
				ink(H, .42 * Math.pow(1 - i / 24.0, 1.6));
				c.drawArc(-59, -59, 59, 59, (float) Math.toDegrees(a) - 5 * (i + 1), 5.3f, true, p);
			}
			seg(0, 0, cos(a) * 60, sin(a) * 60, 2.2, W, .95);
			for (int i = 0; i < 5; i++) {
				double q = rnd(i, 3) * 6.28, d = 18 + rnd(i, 4) * 36, f = 1 - frac((a - q) / 6.2832);
				glow(cos(q) * d, sin(q) * d, 13, (i == 1) ? 0xFFFF5548 : H, 1 - .85 * (1 - f));
				circ(cos(q) * d, sin(q) * d, 2.6, W, .35 + .65 * f);
			}
			ring(0, 0, 60, 2.4, H, .95);
			pop();
			if (!my) return;
			YoldaCarArt.draw(ctx, c, YoldaCarArt.FRONT, 0, 68, 168, behind ? .5f : 1);
			double fr = .55 + .2 * sin(t * 1.3); // farların nefesi
			if (YoldaCarArt.own(ctx)) {
				YoldaCarArt.headlights(ctx, c, YoldaCarArt.FRONT, 0, 68, 168, (float) fr * (behind ? .5f : 1));
				return;
			}
			glow(-26, 26, 15, 0xFFE8F2FF, fr);
			glow(-73, 24, 9, 0xFFE8F2FF, fr * .7);
			return;
		}
		if (s.equals("traffic")) { // uzun pozlama: kırmızı ve beyaz ışık izleri; "Arabam" açıksa kırmızı şeritte araba
			for (int i = 0; i < 9; i++) {
				boolean red = i >= 4;
				double o = (red ? (i - 3.4) : (i - 4.2)) * 13, bend = 34 * sin(i * .4 + 1);
				int col = red ? 0xFFFF3B46 : 0xFFFFE9C2;
				mv(o * .18 + 34, -40);
				cb(o * .35 + 10, -16, o * 1.2 - 30, 14, o * 2.3 - 8, 84);
				penP(6.5, col, .16);
				penP(2.2, col, .55 + .4 * sin(t * 2 + i * 1.9));
				double q = red ? 1 - frac(t * .34 + i * .27) : frac(t * .34 + i * .27), n = 1 - q;
				double x = n * n * n * (o * .18 + 34) + 3 * n * n * q * (o * .35 + 10) + 3 * n * q * q * (o * 1.2 - 30) + q * q * q * (o * 2.3 - 8);
				double y = n * n * n * -40 + 3 * n * n * q * -16 + 3 * n * q * q * 14 + q * q * q * 84;
				glow(x, y, 5 + 19 * q, col, 1);
			}
			for (int i = 0; i < 15; i++) {
				double h = 9 + 25 * rnd(i, 1);
				box(-86 + i * 13, -40 - h, 10, h, 1.5, mix(B, 0xFF0A0A10, .45), .95);
				for (int j = 0; j < 4; j++) if (rnd(i * 5 + j, 2) > .45) box(-84 + i * 13 + (j % 2) * 4, -37 - h + floor(j / 2.0) * 7, 2, 2.4, 0, 0xFFFFD68C, .9);
			}
			if (YoldaCarArt.isOn(ctx, YoldaCarArt.CARDS)) {
				float a = behind ? .5f : 1;
				float x = behind ? 31 : 40, y = behind ? 26 : 64, w = behind ? 42 : 62; // dar kartta alttaki düğmenin arkasında kalmasın
				YoldaCarArt.draw(ctx, c, YoldaCarArt.BACK, x, y, w, a);
				YoldaCarArt.taillights(ctx, c, x, y, w, (float) (.5 + .2 * sin(t * 1.4)) * a);
			}
			return;
		}
		if (s.equals("fuel")) { // depoda dalgalanan yakıt
			glow(0, 0, 95, A, .55);
			box(-42, -58, 84, 116, 20, D, .85);
			c.save();
			path.rewind();
			r.set(-40, -56, 40, 56);
			path.addRoundRect(r, 18, 18, Path.Direction.CW);
			c.clipPath(path);
			for (int l = 0; l < 2; l++) {
				mv(-44, 60);
				for (int i = -11; i <= 11; i++) ln(i * 4, -6 + l * 5 + 5 * sin(i * .42 + t * (1.9 - l * .7) + l * 2) + 2 * sin(i * .9 - t * 1.4));
				ln(44, 60);
				cl();
				if (l == 0) fillP(B, .8);
				else gradP(H, .95, -6, A, .9, 40);
			}
			for (int i = 0; i < 9; i++) {
				double q = frac(t * (.16 + .1 * rnd(i, 2)) + rnd(i, 1));
				ring(-32 + 64 * rnd(i, 3), 54 - q * 52, 1.5 + 3 * rnd(i, 4), 1, W, .7 * (1 - q));
			}
			c.restore();
			box(-34, -48, 7, 82, 3.5, W, .16);
			frame(-42, -58, 84, 116, 20, 2.2, H, .9);
			mv(0, -46);
			cb(12, -32, 15, -27, 15, -21);
			cb(15, -11, -15, -11, -15, -21);
			cb(-15, -27, -12, -32, 0, -46);
			cl();
			gradP(W, 1, -46, H, .9, -12);
			return;
		}
		if (s.equals("charger")) { // akım dolan pil
			glow(0, 0, 100, A, .6);
			for (int i = 0; i < 6; i++) {
				double y = -34 + i * 14, q = frac(t * .7 + i * .37);
				mv(-150, y);
				cb(-110, y, -90, y * .3, -48, y * .3);
				penP(1.6, A, .45);
				glow(-150 + q * 102, y + (y * .3 - y) * q * q, 10, H, 1 - q * .4);
			}
			box(-48, -32, 92, 64, 15, D, .9);
			for (int i = 0; i < 4; i++) {
				double f = max(0, min(1, frac(t * .22) * 5.4 - i));
				box(-40 + i * 20, -24, 16, 48, 5, A, .16 + .84 * f);
			}
			frame(-48, -32, 92, 64, 15, 2.4, H, .95);
			box(47, -12, 8, 24, 4, H, .95);
			mv(4, -30);
			ln(-15, 5);
			ln(-3, 5);
			ln(-8, 31);
			ln(14, -7);
			ln(1, -7);
			cl();
			fillP(W, 1);
			glow(0, 0, 42, W, .3 + .15 * sin(t * 4));
			return;
		}
		if (s.equals("pharmacy")) { // yanıp sönen neon haç
			double q = .72 + .28 * sin(t * 2.4);
			glow(0, 0, 110, A, .8 * q);
			for (int i = 0; i < 3; i++) {
				double z = 1 + i * .36 + .36 * frac(t * .5), a = (i == 0) ? 1 : .55 - i * .17;
				push(0, 0, 0, (i == 0) ? 1 : z);
				mv(-17, -52);
				ln(17, -52);
				ln(17, -17);
				ln(52, -17);
				ln(52, 17);
				ln(17, 17);
				ln(17, 52);
				ln(-17, 52);
				ln(-17, 17);
				ln(-52, 17);
				ln(-52, -17);
				ln(-17, -17);
				cl();
				if (i == 0) {
					gradP(A, .95, -52, B, .95, 52);
					penP(9, H, .22 * q);
					penP(3, W, .95 * q);
				} else penP(1.4, H, a * (1 - frac(t * .5) * .6));
				pop();
			}
			mv(-34, 0);
			ln(-14, 0);
			ln(-7, -13);
			ln(3, 15);
			ln(10, 0);
			ln(34, 0);
			penP(3.4, W, .95);
			return;
		}
		if (s.equals("fx")) { // yükselen grafik ve paralar
			for (int i = 0; i < 4; i++) seg(-96, -36 + i * 26, 100, -36 + i * 26, .8, H, .14);
			mv(-96, 34);
			for (int i = 0; i <= 28; i++) ln(-96 + i * 6.6, 34 - i * 2.4 - 9 * sin(i * .55 + t * .5) - 5 * sin(i * 1.3 - t * .3));
			ln(89, 66);
			ln(-96, 66);
			cl();
			gradP(A, .60, -45, A, 0, 62);
			mv(-96, 34 - 9 * sin(t * .5) - 5 * sin(-t * .3));
			for (int i = 1; i <= 28; i++) ln(-96 + i * 6.6, 34 - i * 2.4 - 9 * sin(i * .55 + t * .5) - 5 * sin(i * 1.3 - t * .3));
			penP(8, A, .22);
			penP(3, W, .95);
			double y = 34 - 67.2 - 9 * sin(15.4 + t * .5) - 5 * sin(36.4 - t * .3);
			glow(88.8, y, 26, H, 1);
			circ(88.8, y, 4.6, W, 1);
			for (int i = 0; i < 3; i++) {
				double x = -58 + i * 44, yy = -26 + 8 * i * (1 - i) + 4 * sin(t * 1.2 + i * 2), w = 17 * (.35 + .65 * abs(cos(t * .7 + i)));
				ink(mix(0xFFFFC94A, B, .25), 1);
				c.drawOval((float) (x - w), (float) (yy - 17), (float) (x + w), (float) (yy + 17), p);
				pen(2, 0xFFFFE9A8, .95);
				c.drawOval((float) (x - w), (float) (yy - 17), (float) (x + w), (float) (yy + 17), p);
				if (w > 11) word((i == 0) ? "$" : (i == 1) ? "€" : "₺", x, yy + 6.5, 18, 0xFF6B4300, (w - 11) / 6);
			}
			return;
		}
		if (s.equals("prayer")) { // cami silueti, hilal, yıldızlar
			for (int i = 0; i < 26; i++) circ(-130 + 240 * rnd(i, 1), -68 + 66 * rnd(i, 2), .7 + rnd(i, 3), W, .35 + .5 * abs(sin(t * .8 + i)));
			glow(84, -42, 50, 0xFFFFE8B0, .75);
			mv(92, -62);
			cb(64, -66, 60, -24, 90, -24);
			cb(76, -32, 76, -54, 92, -62);
			cl();
			fillP(0xFFFFF1CF, 1);
			hills(66, 16, 2, mix(B, 0xFF05060A, .55), .9);
			int k0 = mix(B, 0xFF06070C, .58);
			mv(-44, 60);
			ln(-44, 22);
			cb(-44, -14, -14, -16, -6, -34);
			cb(2, -16, 32, -14, 32, 22);
			ln(32, 60);
			cl();
			gradP(mix(k0, A, .45), 1, -30, k0, 1, 40);
			penP(1.4, H, .7);
			seg(-6, -34, -6, -44, 1.6, H, 1);
			for (int e = -1; e <= 1; e += 2) {
				double x = -6 + e * 62;
				box(x - 4.5, -30, 9, 92, 2, k0, 1);
				box(x - 7.5, -12, 15, 4, 2, mix(k0, A, .5), 1);
				mv(x - 5.5, -30);
				ln(x, -54);
				ln(x + 5.5, -30);
				cl();
				fillP(mix(k0, A, .5), 1);
				glow(x, -10, 13, 0xFFFFD48A, .75);
			}
			for (int i = 0; i < 5; i++) {
				double x = -34 + i * 14;
				glow(x, 40, 13, 0xFFFFC36B, .55 + .25 * sin(t * 1.4 + i));
				box(x - 3.4, 32, 6.8, 18, 3.4, 0xFFFFD48A, .95);
			}
			return;
		}
		if (s.equals("news") || s.equals("web") || s.equals("url")) { // dönen dünya, haberler yay çizer
			globe(4, 0, 56, t * .09);
			for (int i = 0; i < 6; i++) {
				double a = rnd(i, 1) * 6.28, b = a + 1.6 + rnd(i, 2), q = frac(t * .3 + rnd(i, 3));
				double x0 = 4 + cos(a) * 44, y0 = sin(a) * 44, x1 = 4 + cos(b) * 40, y1 = sin(b) * 40, mx = 4 + cos((a + b) / 2) * 82, my = sin((a + b) / 2) * 82, n = 1 - q;
				mv(x0, y0);
				qd(mx, my, x1, y1);
				penP(1.5, H, .5);
				glow(n * n * x0 + 2 * n * q * mx + q * q * x1, n * n * y0 + 2 * n * q * my + q * q * y1, 11, W, 1);
				circ(x0, y0, 2.4, W, .95);
				ring(x0, y0, 2.4 + 9 * frac(t * .8 + i * .3), 1, W, .7 * (1 - frac(t * .8 + i * .3)));
			}
			return;
		}
		if (s.equals("quake")) { // merkez üssü ve sismograf
			for (int i = 0; i < 5; i++) {
				double q = frac(t * .26 + i / 5.0);
				pen(2.8 * (1 - q) + .6, H, .95 * (1 - q));
				c.drawOval((float) (-10 - 92 * q), (float) (28 - 34 * q), (float) (10 + 92 * q), (float) (28 + 34 * q), p);
			}
			glow(0, 28, 46, A, 1);
			circ(0, 28, 4.4, W, 1);
			mv(-120, -24);
			for (int i = 0; i <= 110; i++) {
				double x = -120 + i * 2.1, e = Math.exp(-(x - 6) * (x - 6) / 620);
				ln(x, -24 + sin(i * 1.25 - t * 7) * (1.6 + 32 * e) * (.6 + .4 * sin(i * .37 + t)));
			}
			penP(7, A, .20);
			penP(2.2, W, .95);
			return;
		}
		if (s.equals("game")) { // ufka giden yol ve önümüzdeki araba
			glow(0, -18, 70, 0xFFFFC98A, .95);
			circ(0, -18, 11, 0xFFFFF1D6, 1);
			hills(4, 14, 3, mix(B, 0xFF08070B, .35), .9);
			mv(-9, -6);
			ln(9, -6);
			ln(104, 74);
			ln(-104, 74);
			cl();
			fillP(0xFF12161C, .96);
			seg(-9, -6, -104, 74, 1.8, W, .75);
			seg(9, -6, 104, 74, 1.8, W, .75);
			for (int i = 0; i < 7; i++) { // akan şerit çizgileri
				double q = frac(i / 7.0 + t * .5), y0 = -6 + 80 * q * q, y1 = -6 + 80 * (q + .06) * (q + .06);
				seg(0, y0, 0, Math.min(74, y1), .5 + 4 * q, W, .85);
			}
			if (YoldaCarArt.isOn(ctx, YoldaCarArt.CARDS)) {
				double x = 37 + 3 * sin(t * .7);
				YoldaCarArt.draw(ctx, c, YoldaCarArt.BACK, (float) x, (float) (62 + .5 * sin(t * 5)), 56, 1); // öteki kartlardaki araba
				if (YoldaCarArt.own(ctx)) YoldaCarArt.taillights(ctx, c, (float) x, (float) (62 + .5 * sin(t * 5)), 56, .7f);
				else for (int e = -1; e <= 1; e += 2) glow(x + e * 21, 42, 11, 0xFFFF3B3B, .55);
				return;
			}
			double x = 24 + 5 * sin(t * .7), y = 40 + .8 * sin(t * 5);
			ink(0xFF000000, .5);
			c.drawOval((float) (x - 27), (float) (y + 11), (float) (x + 27), (float) (y + 20), p);
			mv(x - 15, y - 17);
			ln(x + 15, y - 17);
			ln(x + 21, y - 3);
			ln(x - 21, y - 3);
			cl();
			fillP(0xFF0C1118, 1);
			penP(1.8, 0xFFF2F5F8, 1);
			box(x - 24, y - 4, 48, 17, 5, 0xFFF2F5F8, 1);
			box(x - 23, y + 9, 46, 6, 3, 0xFF14181E, 1);
			box(x - 8, y + 3, 16, 5, 1.4, 0xFFFFFFFF, 1);
			for (int e = -1; e <= 1; e += 2) {
				box(x + e * 16 - 6.5, y - 1, 13, 4, 2, 0xFFFF3B3B, 1);
				glow(x + e * 17, y + 1, 13, 0xFFFF3B3B, .8);
			}
			return;
		}
		if (s.equals("sports")) { // projektörler ve top
			for (int e = -1; e <= 1; e += 2) for (int i = 0; i < 3; i++) {
				double x = e * 98, y = -66 + i * 7, a = sin(t * .6 + i + e) * 8;
				mv(x, y);
				ln(-e * 46 + a + i * 14, 70);
				ln(-e * 4 + a + i * 14, 70);
				cl();
				gradP(W, .26, -60, A, .02, 66);
				glow(x, y, 20, W, .95);
			}
			pen(1.4, H, .5);
			c.drawOval(-100, 38, 100, 92, p);
			double y = 14 - abs(sin(t * 1.5)) * 24;
			ink(0xFF000000, .45);
			c.drawOval((float) (-26 - y * .2), 51, (float) (26 + y * .2), 59, p);
			glow(0, y, 58, H, .55);
			push(0, y, t * 40, 1);
			circ(0, 0, 30, 0xFFF3F5FA, 1);
			for (int i = 0; i < 6; i++) {
				double a = i * 72 / 57.2958, x = (i == 5) ? 0 : cos(a) * 25, yy = (i == 5) ? 0 : sin(a) * 25, q = (i == 5) ? 10 : 7.5;
				if (i < 5) seg(cos(a) * 9, sin(a) * 9, x, yy, 1.3, 0xFF1A1E2A, .8);
				for (int j = 0; j < 5; j++) {
					double b = a + j * 72 / 57.2958;
					if (j == 0) mv(x + cos(b) * q, yy + sin(b) * q);
					else ln(x + cos(b) * q, yy + sin(b) * q);
				}
				cl();
				fillP(0xFF1A1E2A, 1);
			}
			pop();
			circ(-9, y - 11, 9, W, .35);
			ring(0, y, 30, 1.4, W, .8);
			return;
		}
		if (s.equals("radio") || s.equals("radioch") || s.equals("stream")) { // tepede verici kulesi
			for (int i = 0; i < 18; i++) circ(-120 + 220 * rnd(i, 5), -66 + 60 * rnd(i, 6), .7 + rnd(i, 7), W, .3 + .4 * abs(sin(t * .7 + i)));
			for (int e = 0; e < 2; e++) waves(0, -34, 9, 17, 4, e * 180, 96);
			hills(58, 26, 1, mix(B, 0xFF08070B, .45), .8);
			mv(-20, 62);
			ln(0, -34);
			ln(20, 62);
			penP(3, H, 1);
			for (int i = 0; i < 5; i++) {
				double y = -16 + i * 17, w = (y + 34) * .208, n = y + 17, z = (n + 34) * .208;
				seg(-w, y, w, y, 1.6, H, .9);
				if (i < 4) {
					seg(-w, y, z, n, 1.2, A, .9);
					seg(w, y, -z, n, 1.2, A, .9);
				}
			}
			glow(0, -36, 30 + 8 * sin(t * 5), 0xFFFF5548, 1);
			circ(0, -36, 4.6, W, 1);
			hills(68, 18, 4, mix(B, 0xFF050508, .72), .95);
			return;
		}
		if (s.equals("tv") || s.equals("tvch")) { // ekranda akan yayın, çevresine ışık verir
			for (int i = 0; i < 3; i++) glow(-34 + i * 36, 4, 74, (i == 0) ? A : (i == 1) ? 0xFFFF4D8D : 0xFF35E0C2, .42 + .2 * sin(t * .9 + i * 2));
			screen(-66, -46, 132, 82, 1);
			c.save();
			path.rewind();
			r.set(-62, -42, 62, 32);
			path.addRoundRect(r, 6, 6, Path.Direction.CW);
			c.clipPath(path);
			box(-62, -42, 124, 74, 0, mix(A, 0xFF1A1440, .5), 1);
			glow(26, -8, 46, 0xFFFFB45A, 1);
			circ(26, -4, 15, 0xFFFFF0C8, 1);
			for (int l = 0; l < 3; l++) {
				mv(-70, 40);
				for (int i = -7; i <= 7; i++) ln(i * 10, 4 + l * 10 + 7 * sin(i * .8 + t * (.4 + l * .3) + l * 2));
				ln(70, 40);
				cl();
				fillP(mix(mix(A, 0xFFFF4D8D, .5 - l * .2), 0xFF0A0A18, .25 + .25 * l), 1);
			}
			c.restore();
			mv(-62, -42);
			ln(-14, -42);
			ln(-46, 32);
			ln(-62, 32);
			cl();
			fillP(W, .08);
			seg(0, 38, 0, 50, 5, H, .9);
			seg(-28, 53, 28, 53, 5, H, .95);
			box(-55, -36, 28, 11, 5.5, 0xFFE5322D, 1);
			circ(-49, -30.5, 2, W, .4 + .6 * abs(sin(t * 2)));
			seg(-43, -30.5, -33, -30.5, 2, W, .95);
			return;
		}
		if (s.equals("youtube") || s.equals("ytch")) { // üst üste duran ekranlar
			for (int i = 0; i < 3; i++) {
				double q = 1 - i, x = q * 26 + 4 * sin(t * .5 + i), y = -q * 17 + 3 * sin(t * .8 + i * 2);
				push(x, y, 6 - i * 6 + 1.5 * sin(t * .4 + i), .82 + i * .11);
				if (i == 2) glow(0, 0, 105, A, .85);
				screen(-60, -36, 120, 72, .55 + .22 * i);
				mv(-58, 20);
				for (int j = -6; j <= 6; j++) ln(j * 9.6, 14 + 9 * sin(j * .8 + i * 2));
				ln(58, 34);
				ln(-58, 34);
				cl();
				fillP(mix(A, B, i * .3), .55);
				if (i == 2) {
					box(-22, -16, 44, 32, 11, 0xFFFF2B36, 1);
					mv(-6, -9);
					ln(10, 0);
					ln(-6, 9);
					cl();
					fillP(W, 1);
					seg(-50, 28, 50, 28, 2.6, W, .3);
					double z = frac(t * .06);
					seg(-50, 28, -50 + 100 * z, 28, 2.6, 0xFFFF4A54, 1);
					circ(-50 + 100 * z, 28, 3.6, W, 1);
				}
				pop();
			}
			return;
		}
		if (s.equals("podcast")) { // mikrofon ve konuşma dalgası
			for (int i = -17; i <= 17; i++) {
				double h = 5 + 42 * abs(sin(t * 2.2 + i * .7) * cos(t * 1.1 + i * .31)) * Math.exp(-i * i / 130.0) + 3;
				if (abs(i) > 3) seg(i * 6.6, -h / 2, i * 6.6, h / 2, 3, (i % 2 == 0) ? A : H, .85 - abs(i) * .035);
			}
			glow(0, -10, 74, A, .8);
			box(-18, -56, 36, 66, 18, A, 1);
			box(-18, -56, 18, 66, 18, W, .22);
			for (int i = 0; i < 4; i++) seg(-9, -42 + i * 10, 9, -42 + i * 10, 2.2, D, .7);
			arc(0, -10, 29, 0, 180, 4, H, 1);
			seg(0, 19, 0, 40, 4, H, 1);
			seg(-18, 42, 18, 42, 4.4, H, 1);
			circ(12, -47, 3, 0xFFFF5548, .5 + .5 * sin(t * 3));
			return;
		}
		if (s.equals("media")) { // akan film şeridi
			glow(10, 0, 100, A, .5);
			for (int i = -4; i <= 4; i++) {
				double x = (i + frac(t * .14)) * 46, y = 16 * sin(x * .022 + .6), a = 21 * cos(x * .022 + .6);
				push(x, y, a, 1);
				box(-24, -37, 48.6, 74, 0, D, .95);
				box(-19, -23, 38, 46, 5, mix(A, B, .5 + .5 * sin((i + 8 - floor(t * .14)) * 2.1)), .95);
				glow(8, -10, 17, 0xFFFFE0A8, .7);
				mv(-19, 20);
				qd(-8, -6, 2, 8);
				qd(10, -2, 19, 12);
				ln(19, 23);
				ln(-19, 23);
				cl();
				fillP(D, .65);
				for (int j = 0; j < 4; j++) for (int e = -1; e <= 1; e += 2) box(-20 + j * 12, e * 30 - 3, 6, 6, 1.6, H, .75);
				pop();
			}
			circ(0, 0, 21, 0xFF000000, .5);
			ring(0, 0, 21, 2, W, .95);
			mv(-6, -10);
			ln(11, 0);
			ln(-6, 10);
			cl();
			fillP(W, 1);
			return;
		}
		if (s.equals("resume")) { // geri saran zaman halkaları
			for (int i = 0; i < 4; i++) {
				double q = 26 + i * 13;
				ring(0, 0, q, 1, H, .16);
				arc(0, 0, q, -t * (34 - i * 6) + i * 80, 120 + 40 * sin(t * .4 + i), 5 - i, (i % 2 == 0) ? A : H, .95 - i * .17);
				double a = (-t * (34 - i * 6) + i * 80) / 57.2958;
				glow(cos(a) * q, sin(a) * q, 15, H, .95);
			}
			for (int i = 0; i < 12; i++) {
				double a = i * 30 / 57.2958;
				seg(cos(a) * 72, sin(a) * 72, cos(a) * 77, sin(a) * 77, 1.8, W, .45);
			}
			circ(0, 0, 19, W, 1);
			mv(-5, -9);
			ln(10, 0);
			ln(-5, 9);
			cl();
			fillP(mix(B, 0xFF000000, .3), 1);
			return;
		}
		if (s.equals("favs")) { // takımyıldız
			for (int i = 0; i < 30; i++) circ(-140 + 240 * rnd(i, 1), -72 + 136 * rnd(i, 2), .6 + 1.2 * rnd(i, 3), W, .25 + .55 * abs(sin(t * .9 + i * 1.7)));
			double ox = 0, oy = 0;
			for (int i = 0; i < 6; i++) {
				double x = -92 + i * 37 + 9 * rnd(i, 8), y = 30 * sin(i * 1.9 + .5);
				if (i > 0) seg(ox, oy, x, y, 1.1, H, .5);
				ox = x;
				oy = y;
			}
			for (int i = 0; i < 6; i++) {
				double x = -92 + i * 37 + 9 * rnd(i, 8), y = 30 * sin(i * 1.9 + .5);
				glow(x, y, 15, H, .95);
				star(x, y, 5.5, t * 8, W, 1);
			}
			glow(4, 0, 86, A, .95);
			star(4, 0, 46 + 1.5 * sin(t * 1.8), 6 * sin(t * .5), A, 1);
			star(4, 0, 38 + 1.5 * sin(t * 1.8), 6 * sin(t * .5), H, .55);
			return;
		}
		if (s.equals("park")) { // yukarıdan otopark, boş yer yanar
			push(0, 0, -11, 1);
			for (int i = 0; i < 6; i++) seg(-102 + i * 38, -60, -102 + i * 38, 6, 2.4, W, .55);
			seg(-102, -60, 88, -60, 2.4, W, .55);
			box(-23, -56, 32, 58, 5, A, .30 + .2 * sin(t * 2.6));
			glow(-7, -27, 56, A, .8 + .2 * sin(t * 2.6));
			word("P", -7, -14, 38, W, 1);
			for (int i = 0; i < 4; i++) {
				double x = (i < 2) ? -83 + i * 38 : -7 + (i - 1) * 38;
				int col = mix((i % 2 == 0) ? A : 0xFFAEB6C8, 0xFF14161E, .45);
				box(x - 11, -52, 22, 48, 8, col, 1);
				box(x - 8.5, -41, 17, 11, 4, 0xFF0A0C12, .95);
				box(x - 8.5, -17, 17, 7, 3, 0xFF0A0C12, .95);
				frame(x - 11, -52, 22, 48, 8, 1, W, .35);
			}
			double q = min(1, frac(t * .16) * 1.35), x = -140 + 133 * min(1, q * 1.4), y = 38 - 65 * max(0, (q - .714) / .286), a = 90 * (1 - max(0, min(1, (q - .6) / .3)));
			push(x, y, a, 1);
			for (int e = -1; e <= 1; e += 2) glow(e * 7, -34, 26, 0xFFFFF0C0, .7);
			if (YoldaCarArt.isOn(ctx, YoldaCarArt.CARDS)) { // boş yere giren araba Arabam
				YoldaCarArt.draw(ctx, c, YoldaCarArt.TOP, 0, 30, 32, 1);
				pop();
				pop();
				return;
			}
			box(-11, -24, 22, 48, 8, H, 1);
			box(-8.5, -13, 17, 11, 4, 0xFF0A0C12, .95);
			box(-8.5, 11, 17, 7, 3, 0xFF0A0C12, .95);
			pop();
			pop();
			return;
		}
		if (s.equals("trips")) { // haritada çizilen yolculuk; "Arabam" açıksa önünde araba
			boolean my = YoldaCarArt.isOn(ctx, YoldaCarArt.CARDS);
			if (my && (headH > 0)) { // başlıktaki küçük yer: harita sığmıyor, iğnesi kartın üst kenarında kesiliyordu
				YoldaCarArt.draw(ctx, c, YoldaCarArt.SIDE, 0, 46, 200, 1);
				if (YoldaCarArt.own(ctx)) YoldaCarArt.headlights(ctx, c, YoldaCarArt.SIDE, 0, 46, 200, (float) (.7 + .2 * sin(t * 1.3)));
				else glow(72, 6, 15, 0xFFE8F2FF, .5 + .2 * sin(t * 1.3));
				return;
			}
			push(0, my ? -22 : 0, 0, my ? .94 : 1);
			for (int i = 0; i < 5; i++) for (int l = 0; l < 2; l++) {
				mv(-150, -52 + i * 28 + l * 7);
				for (int j = -14; j <= 11; j++) ln(j * 10, -52 + i * 28 + l * 7 + 11 * sin(j * .42 + i * 1.3));
				penP(.9, H, .17);
			}
			double q = min(1, frac(t * .10) * 1.25);
			double ox = -92, oy = 36;
			for (int l = 0; l < 2; l++) {
				ox = -92;
				oy = 36;
				for (int i = 1; i <= 60; i++) {
					double z = i / 60.0, x = -92 + 172 * z, y = 36 - 62 * z + 24 * sin(z * 9);
					if (l == 0) seg(ox, oy, x, y, 9, D, .8);
					else seg(ox, oy, x, y, (z <= q) ? 4.4 : 2, (z <= q) ? H : W, (z <= q) ? 1 : .28);
					ox = x;
					oy = y;
				}
			}
			circ(-92, 36, 7, W, 1);
			circ(-92, 36, 3.4, B, 1);
			double x = -92 + 172 * q, y = 36 - 62 * q + 24 * sin(q * 9);
			glow(x, y, 32, H, 1);
			circ(x, y, 6.6, W, 1);
			mv(80, -16);
			cb(60, -40, 62, -64, 80, -64);
			cb(98, -64, 100, -40, 80, -16);
			cl();
			gradP(H, 1, -64, A, 1, -18);
			circ(80, -46, 7, D, 1);
			pop();
			if (!my) return;
			YoldaCarArt.draw(ctx, c, YoldaCarArt.SIDE, -8, 66, 160, behind ? .5f : 1);
			if (YoldaCarArt.own(ctx)) YoldaCarArt.headlights(ctx, c, YoldaCarArt.SIDE, -8, 66, 160, (float) (.7 + .2 * sin(t * 1.3)) * (behind ? .5f : 1));
			else glow(50, 34, 13, 0xFFE8F2FF, .5 + .2 * sin(t * 1.3));
			return;
		}
		if (s.equals("status")) { // telefon ve çevresinde pil halkası
			glow(0, 0, 96, A, .6);
			ring(0, 0, 64, 7, W, .10);
			arc(0, 0, 64, -90, 288, 7, A, 1);
			arc(0, 0, 64, -90, 288, 2, W, .8);
			glow(cos(3.4558) * 64, sin(3.4558) * 64, 20, H, 1);
			screen(-24, -44, 48, 88, 1);
			box(-7, -40, 14, 3.4, 1.7, H, .8);
			for (int i = 0; i < 4; i++) box(-15 + i * 8, 3 - i * 7, 5, 9 + i * 7, 2, (i <= floor(frac(t * .5) * 5)) ? H : W, (i <= floor(frac(t * .5) * 5)) ? 1 : .22);
			seg(-14, 24, 14, 24, 3, W, .5);
			seg(-14, 32, 5, 32, 3, W, .3);
			return;
		}
		if (s.equals("notes")) { // yazılan not
			for (int i = 0; i < 2; i++) {
				push(-6 + i * 8, i * 3, -9 + i * 6, 1);
				box(-44, -54, 88, 108, 7, mix(A, W, .25 + .25 * i), .45);
				pop();
			}
			push(6, 0, 3, 1);
			glow(0, 0, 92, A, .4);
			box(-44, -54, 88, 108, 7, 0xFFFFF8E8, 1);
			for (int i = 0; i < 5; i++) seg(-34, -34 + i * 19, 34, -34 + i * 19, .8, 0xFFB9A98A, .6);
			double q = frac(t * .09) * 4.99, px = 0, py = 0;
			for (int l = 0; l < 4; l++) {
				double f = max(0, min(1, q - l));
				if (f <= 0) continue;
				mv(-34, -37 + l * 19);
				double len = (l == 3) ? 40 : 66 - 9 * l;
				for (int i = 1; i <= 48 * f; i++) { // sözcükler: aralarında boşluk, yumuşak el yazısı
						double x = -34 + i * len / 48, y = -38 + l * 19 - (2.4 + 1.6 * rnd(i / 4, l)) * sin(i * .95);
						if ((i + 5 * l) % 17 < 2) path.moveTo((float) x, (float) y);
						else ln(x, y);
					}
				penP(1.8, mix(B, 0xFF1A1020, .35), .9);
				px = -34 + f * len;
				py = -38 + l * 19;
			}
			push(px, py, 38, 1);
			box(-4, -58, 8, 47, 2, A, 1);
			box(-4, -58, 3, 47, 2, W, .4);
			mv(-4, -11);
			ln(0, 0);
			ln(4, -11);
			cl();
			fillP(0xFFF3D9A8, 1);
			box(-4, -64, 8, 8, 3, 0xFFFF8FA0, 1);
			pop();
			pop();
			return;
		}
		if (s.equals("quickmsg")) { // uçuşan balonlar
			glow(0, 0, 96, A, .55);
			for (int i = 0; i < 4; i++) {
				double q = frac(t * .11 + i * .25), y = 62 - 124 * q, x = (i % 2 == 0) ? -26 : 24, a = min(1, min(q, 1 - q) * 6), w = 50 + 26 * rnd(i, 4);
				int col = (i % 2 == 0) ? A : 0xFFF2F6FA;
				box(x - w / 2, y - 15, w, 30, 14, col, .96 * a);
				mv(x + ((i % 2 == 0) ? -w / 2 + 6 : w / 2 - 6), y + 6);
				ln(x + ((i % 2 == 0) ? -w / 2 - 5 : w / 2 + 5), y + 18);
				ln(x + ((i % 2 == 0) ? -w / 2 + 20 : w / 2 - 20), y + 13);
				cl();
				fillP(col, .96 * a);
				if (i % 2 == 0) {
					seg(x - w / 2 + 14, y - 4, x + w / 2 - 14, y - 4, 3, W, .9 * a);
					seg(x - w / 2 + 14, y + 5, x + 4, y + 5, 3, W, .6 * a);
				} else for (int j = 0; j < 3; j++) circ(x - 12 + j * 12, y + 3 * sin(t * 6 - j), 3.6, mix(B, 0xFF000000, .1), a);
			}
			return;
		}
		if (s.equals("calendar")) { // bugünün yaprağı
			glow(0, 0, 96, A, .55);
			for (int i = 0; i < 2; i++) {
				push(0, 4, 9 - i * 5, 1);
				box(-46, -48, 92, 98, 12, mix(A, W, .2), .30 + .1 * i);
				pop();
			}
			push(0, 0, -2 + 1.2 * sin(t * .7), 1);
			box(-46, -50, 92, 102, 12, 0xFFF7F8FC, 1);
			mv(-46, -22);
			ln(-46, -38);
			qd(-46, -50, -34, -50);
			ln(34, -50);
			qd(46, -50, 46, -38);
			ln(46, -22);
			cl();
			gradP(A, 1, -50, B, 1, -10);
			for (int e = -1; e <= 1; e += 2) seg(e * 24, -58, e * 24, -42, 5, H, 1);
			word(day(), 0, 34, 58, mix(B, 0xFF101018, .55), 1);
			pop();
			return;
		}
		if (s.equals("carcare")) { // dönen jant; "Arabam" açıksa servis liftindeki araba
			glow(0, 0, 100, A, .6);
			if (!behind && YoldaCarArt.isOn(ctx, YoldaCarArt.CARDS)) { // dar kartta tarih satırlarının arkasında seçilmiyor: jant kalır
				float a = 1;
				if (tile || (headH > 0)) { // küçük yerde yalnız araba
					YoldaCarArt.draw(ctx, c, YoldaCarArt.HERO, 0, 50, 176, a);
					YoldaCarArt.headlights(ctx, c, YoldaCarArt.HERO, 0, 50, 176, (float) (.55 + .2 * sin(t * 1.3)) * a);
					return;
				}
				double up = 30 + 7 * sin(t * .5), top = 58 - up;
				for (int m = -1; m <= 1; m += 2) { // makaslı lift
					double x = m * 34, w = 28 - (up - 30) * .22;
					seg(x - w, 58, x + w, top + 5, 4, mix(B, 0xFF9AA3B2, .55), a);
					seg(x + w, 58, x - w, top + 5, 4, mix(B, 0xFF9AA3B2, .8), a);
					circ(x, (top + 63) / 2, 2.6, W, .9 * a);
				}
				box(-78, 57, 156, 5, 2.5, D, .9 * a);
				box(-78, top, 156, 5.5, 2.5, mix(H, 0xFFFFFFFF, .3), a);
				YoldaCarArt.draw(ctx, c, YoldaCarArt.PROFILE, 0, (float) top + 3, 196, a);
				return;
			}
			circ(0, 0, 62, 0xFF0B0B0F, 1);
			ring(0, 0, 58, 2, W, .14);
			for (int i = 0; i < 28; i++) {
				double a = (i * 360 / 28.0 + t * 32) / 57.2958;
				seg(cos(a) * 55, sin(a) * 55, cos(a + .07) * 61, sin(a + .07) * 61, 2.2, W, .18);
			}
			circ(0, 0, 47, mix(B, 0xFF17171F, .6), 1);
			push(0, 0, t * 32, 1);
			for (int i = 0; i < 5; i++) {
				push(0, 0, i * 72, 1);
				mv(-10, -8);
				ln(-7, -43);
				ln(7, -43);
				ln(10, -8);
				cl();
				gradP(W, .95, -44, A, 1, -6);
				pop();
			}
			pop();
			ring(0, 0, 46, 3, H, 1);
			circ(0, 0, 12, D, 1);
			ring(0, 0, 12, 2, H, 1);
			arc(0, 0, 51, 205, 50, 3, W, .7);
			return;
		}
		if (s.equals("phone")) { // havada duran uygulamalar
			glow(0, 0, 96, A, .45);
			int[] cs = {0xFFFF5F6D, 0xFFFFB13B, 0xFF3DDC97, 0xFF4DA3FF, 0xFFB57BFF, 0xFFFF7AC0, 0xFF35D6E8, 0xFFFFE066, 0xFF8BE36B};
			for (int i = 0; i < 9; i++) {
				double x = -46 + (i % 3) * 46, y = -44 + floor(i / 3.0) * 44, q = 3 * sin(t * 1.1 + i * 1.3);
				int col = mix(cs[i], A, .28);
				glow(x, y + 9, 32, col, .55);
				push(x, y + q, 0, 1 + .02 * q);
				mv(-7, -18);
				ln(7, -18);
				qd(18, -18, 18, -7);
				ln(18, 7);
				qd(18, 18, 7, 18);
				ln(-7, 18);
				qd(-18, 18, -18, 7);
				ln(-18, -7);
				qd(-18, -18, -7, -18);
				cl();
				gradP(mix(col, W, .35), 1, -18, mix(col, 0xFF000000, .18), 1, 18);
				penP(1.1, W, .55);
				if (i % 3 == 0) circ(0, 0, 7, W, .95);
				else if (i % 3 == 1) box(-7, -7, 14, 14, 4, W, .95);
				else star(0, 0, 9, 0, W, .95);
				pop();
			}
			return;
		}
		if (s.equals("calls")) { // çalan telefon, çevresinde kişiler
			for (int i = 0; i < 4; i++) ring(0, 0, 28 + 52 * frac(t * .3 + i * .25), 2, H, .8 * (1 - frac(t * .3 + i * .25)));
			ring(0, 0, 60, 1, H, .3);
			for (int i = 0; i < 5; i++) {
				double a = t * .22 + i * 1.2566, x = cos(a) * 74, y = sin(a) * 54;
				int col = mix((i == 0) ? 0xFFFF8A5C : (i == 1) ? 0xFF7AA7FF : (i == 2) ? 0xFFFFD166 : (i == 3) ? 0xFFFF7AC0 : 0xFF7BE0C3, A, .2);
				glow(x, y, 27, col, .7);
				circ(x, y, 14, col, 1);
				circ(x, y - 3.4, 4.6, W, .95);
				mv(x - 8.6, y + 9);
				qd(x, y - 3, x + 8.6, y + 9);
				cl();
				fillP(W, .95);
				ring(x, y, 14, 1.4, W, .7);
			}
			glow(0, 0, 56, A, .95);
			circ(0, 0, 26, A, 1);
			push(0, 0, 9 * sin(t * 16) * max(0, sin(t * 1.6)), 1);
			mv(-11, -13);
			cb(-15, 2, -2, 15, 13, 11);
			penP(6.4, W, 1);
			seg(-11, -13, -8.5, -7, 8.6, W, 1);
			seg(13, 11, 7, 8.5, 8.6, W, 1);
			pop();
			return;
		}
		if (s.equals("mirror")) { // telefondan ekrana akan görüntü
			glow(20, -4, 100, A, .5);
			for (int i = 0; i < 9; i++) {
				double q = frac(t * .4 + i / 9.0), y = -26 + i * 6.2;
				seg(-62, y * .7 + 8, -14, y - 4, 1.2, A, .3);
				glow(-62 + 48 * q, (y * .7 + 8) * (1 - q) + (y - 4) * q, 8, H, sin(q * 3.14));
			}
			screen(-14, -48, 112, 72, 1);
			screen(-92, -30, 36, 68, 1);
			for (int i = 0; i < 2; i++) {
				push((i == 0) ? 42 : -74, (i == 0) ? -12 : 4, 0, (i == 0) ? 1 : .42);
				glow(0, 0, 40, H, .5);
				for (int l = 0; l < 3; l++) {
					double a = t * .8 + l * 2.09;
					circ(cos(a) * 13, sin(a) * 13, 17, (l == 0) ? A : (l == 1) ? H : B, .75);
				}
				pop();
			}
			seg(42, 26, 42, 40, 5, H, .9);
			seg(18, 43, 66, 43, 5, H, .95);
			return;
		}
		if (s.equals("music")) { // notalar saçan plak
			glow(0, 0, 105, A, .6);
			circ(0, 0, 58, 0xFF120B14, .96);
			for (int i = 0; i < 6; i++) ring(0, 0, 27 + i * 5.4, .9, W, .10 + .05 * (i % 2));
			for (int e = 0; e < 2; e++) { // plağın parlaması yerinde durur
				for (int i = 0; i < 9; i++) arc(0, 0, 28 + i * 3.4, -60 + e * 180, 34, 1.6, H, .30);
				for (int i = 0; i < 9; i++) arc(0, 0, 28 + i * 3.4, -51 + e * 180, 14, 1.6, W, .34);
			}
			ring(0, 0, 58, 1.8, H, .85);
			push(0, 0, t * 70, 1);
			circ(0, 0, 22, A, 1);
			arc(0, 0, 14, 20, 110, 5, W, .55);
			arc(0, 0, 14, 200, 70, 5, B, .8);
			pop();
			circ(0, 0, 3.4, 0xFF120B14, 1);
			for (int i = 0; i < 4; i++) {
				double q = frac(t * .16 + i / 4.0), x = -46 - 40 * q + 10 * sin(t * 1.3 + i * 2), y = 30 - 92 * q, a = sin(q * 3.14);
				push(x, y, 12 * sin(t + i), .8 + .3 * q);
				glow(0, 0, 18, H, .6 * a);
				circ(-4, 8, 5, W, a);
				seg(.4, 8, .4, -12, 2.2, W, a);
				seg(.4, -12, 9, -7, 3.2, W, a);
				pop();
			}
			return;
		}
		if (s.equals("weather")) { // bulutun ardında güneş, ince yağmur
			glow(22, -22, 95, 0xFFFFD36B, .75);
			for (int i = 0; i < 12; i++) {
				double a = i * .5236 + t * .18;
				seg(22 + cos(a) * 36, -22 + sin(a) * 36, 22 + cos(a) * (44 + 3 * sin(t * 2 + i)), -22 + sin(a) * (44 + 3 * sin(t * 2 + i)), 3, 0xFFFFE29A, .8);
			}
			circ(22, -22, 28, 0xFFFFD25E, 1);
			for (int i = 0; i < 9; i++) {
				double q = frac(t * .8 + rnd(i, 1)), x = -56 + i * 11;
				seg(x - 4 * q, 34 + 26 * q, x - 2 - 4 * q, 41 + 26 * q, 2.2, H, .9 * sin(q * 3.14));
			}
			double x = 3 * sin(t * .5);
			circ(-44 + x, 12, 20, 0xFFE4EDF9, 1);
			circ(-16 + x, -2, 27, 0xFFE4EDF9, 1);
			circ(-20 + x, -6, 20, W, .55);
			circ(14 + x, 10, 21, 0xFFE4EDF9, 1);
			box(-62 + x, 10, 96, 22, 11, 0xFFE4EDF9, 1);
			return;
		}
		if (s.equals("eq")) { // sese bağlı çubuklar
			for (int i = 0; i < 17; i++) {
				double x = -96 + i * 12, n = floor(2 + 9 * abs(sin(t * (1.1 + rnd(i, 1)) + i * .8)) * (.55 + .45 * beat()) + 1.5 * sin(i * .5));
				for (int j = 0; j < 12; j++) {
					boolean on = j < n;
					int col = mix(A, (j > 8) ? 0xFFFF5F8F : H, j / 11.0);
					box(x, 46 - j * 9, 9, 6.4, 2.4, on ? col : W, on ? 1 : .07);
				}
				glow(x + 4.5, 50 - n * 9, 17, H, .55);
			}
			return;
		}
		if (s.equals("settings")) { // birbirini çeviren dişliler
			glow(0, 0, 96, A, .55);
			gear(-20, 12, 42, 10, t * 14, mix(A, 0xFF20222C, .35), 1);
			gear(44, -28, 26, 8, -t * 17.5 + 12, H, .95);
			gear(48, 38, 18, 7, -t * 20 + 5, mix(A, W, .2), .9);
			circ(-20, 12, 8, H, 1);
			return;
		}
		// ekle: artının çevresinde dönen parçacıklar
		glow(0, 0, 100, A, .7);
		for (int i = 0; i < 26; i++) {
			double a = t * (.3 + .3 * rnd(i, 1)) + rnd(i, 2) * 6.28, d = 38 + 40 * rnd(i, 3);
			circ(cos(a) * d, sin(a) * d * .8, 1 + 2 * rnd(i, 4), (i % 3 == 0) ? W : H, .35 + .6 * rnd(i, 5));
		}
		circ(0, 0, 30, A, .95);
		ring(0, 0, 30, 2, W, .9);
		seg(-13, 0, 13, 0, 6, W, 1);
		seg(0, -13, 0, 13, 6, W, 1);
	}

	// SAHNELER SONU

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
