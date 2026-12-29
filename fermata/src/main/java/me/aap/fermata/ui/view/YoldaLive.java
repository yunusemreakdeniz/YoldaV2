package me.aap.fermata.ui.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * Kartın canlı göstergesi: süs değil, kartın gerçek verisi (günün sıcaklık eğrisi, haftanın yolları, namaza kalan
 * yay, park yerinin yönü…). Satırda küçük, kutuda ve geniş kartta büyük çizilir; ilk görünüşte bir kez açılır, sonra
 * yalnız ucundaki ışık nefes alır.
 */
public final class YoldaLive {
	/** Eğri, sütunlar, halka, günün yayı, yön, radar ekranı, sarsıntı, yol şeritleri, ses, saat çizgisi, maç dizisi. */
	public static final int LINE = 1, BARS = 2, RING = 3, ARC = 4, COMPASS = 5, RADAR = 6, SEISMO = 7, LANES = 8, SOUND = 9,
			HOURS = 10, FORM = 11, PICS = 12, DIAL = 13;

	/** Resimleri getirir (bulunamazsa null verir); anahtar adres ya da "i:öğe". */
	@Nullable
	public static java.util.function.BiConsumer<String, java.util.function.Consumer<android.graphics.Bitmap>> loader;
	private static final android.util.LruCache<String, android.graphics.Bitmap> thumbs = new android.util.LruCache<>(18);
	private static final java.util.Set<String> asked = new java.util.HashSet<>(), none = new java.util.HashSet<>();

	/**
	 * Göstergenin verisi. {@code mark}: vurgulanan değer (yoksa -1); {@code color}: anlamı olan renk (0: kartın rengi);
	 * {@code label}: halkada ortadaki yazı, sütun ve şeritlerde "|" ile ayrılmış adlar.
	 */
	public record Data(int kind, float[] v, int mark, int color, String label) {
		public Data(int kind, float[] v) {
			this(kind, v, -1, 0, "");
		}

		/** Halka, yön ve radar kare durur; ötekiler bütün eni kullanır. */
		public boolean round() {
			return (kind == RING) || (kind == COMPASS) || (kind == RADAR);
		}

		/** Kartın kendi resimleri (kapaklar, logolar). */
		public boolean pictures() {
			return kind == PICS;
		}

		/** Veri değişti mi diye karşılaştırmak için (dizi içeriğiyle). */
		public int hash() {
			return 31 * (31 * kind + Arrays.hashCode(v)) + label.hashCode();
		}
	}

	private static final long REVEAL_MS = 1100, AGAIN_MS = 10 * 60_000L;
	private static final int W = 0xFFFFFFFF, RED = 0xFFF87171, GREEN = 0xFF4ADE80, AMBER = 0xFFFBBF24;
	private static final Map<Integer, Long> seen = new HashMap<>();

	/** Yerinde tazelenen gösterge baştan açılmaz (radar her tazelenişte yeniden süzülmesin). */
	public static boolean quiet;
	private final boolean plain = quiet;

	private final Data d;
	private final int a, h;
	private final float den;
	private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Path path = new Path();
	private final RectF o = new RectF();
	private final YoldaWaves ear;
	private long start, last;
	private double t;
	private float x, y, w, hh;
	private Shader fill;
	private float fillAt = -1;

	private YoldaLive(Context ctx, Data d, int accent) {
		this.d = d;
		YoldaMetal.Tone mt = YoldaMetal.on(ctx) ? YoldaMetal.tone(ctx) : null;
		int base = (d.color != 0) ? d.color : (mt != null) ? mt.m() : (accent | 0xFF000000);
		a = YoldaRoad.mix(base, W, (d.color != 0) ? .10f : .22f);
		h = (d.color != 0) ? YoldaRoad.mix(base, W, .55f) : (mt != null) ? mt.hi() : YoldaRoad.mix(base, W, .62f);
		den = ctx.getResources().getDisplayMetrics().density;
		ear = (d.kind == SOUND) ? new YoldaWaves(null, 1f) : null;
		p.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
		p.setTextAlign(Paint.Align.CENTER);
		p.setStrokeJoin(Paint.Join.ROUND);
	}

	static YoldaLive of(Context ctx, Data d, int accent) {
		return new YoldaLive(ctx, d, accent);
	}

	/** Satır ve boş alan için kendi başına duran gösterge. */
	public static Drawable drawable(Context ctx, Data d, int accent, boolean car) {
		return new Own(new YoldaLive(ctx, d, accent), car);
	}

	Data data() {
		return d;
	}

	/** Açılış payı (0…1): aynı veri az önce gösterildiyse yeniden açılmaz. */
	private float reveal(long now) {
		if (YoldaMotion.still()) return 1;
		if (start == 0) {
			Long s = seen.get(d.hash());
			boolean again = plain || ((s != null) && (now - s < AGAIN_MS));
			start = again ? (now - REVEAL_MS) : now;
			if (!again) {
				if (seen.size() > 80) seen.clear();
				seen.put(d.hash(), now);
			}
		}
		float q = Math.min(1f, (now - start) / (float) REVEAL_MS);
		return 1f - (1f - q) * (1f - q) * (1f - q);
	}

	/** Açılıyor ya da sesle oynuyor: kareler sık gelsin. */
	boolean busy(long now) {
		return waiting || ((start > 0) && (now - start < REVEAL_MS)) || ((d.kind == SOUND) && YoldaArt.playing());
	}

	/** @param idle ucundaki ışık şu an nefes alıyor mu (kutunun sırası) */
	void draw(Canvas c, RectF r, long now, double idle) {
		float dt = (last == 0) ? 0 : Math.min(.12f, (now - last) / 1000f);
		last = now;
		t += dt * idle;
		x = r.left;
		y = r.top;
		w = r.width();
		hh = r.height();
		if ((w < 8 * den) || (hh < 8 * den)) return;
		float q = reveal(now);
		switch (d.kind) {
			case LINE -> line(c, q);
			case BARS -> bars(c, q);
			case RING -> ring(c, q);
			case ARC -> arc(c, q);
			case COMPASS -> compass(c, q);
			case RADAR -> radar(c, q);
			case SEISMO -> seismo(c, q);
			case LANES -> lanes(c, q);
			case SOUND -> sound(c, now);
			case HOURS -> hours(c, q);
			case FORM -> form(c, q);
			case PICS -> pics(c, now, q);
			case DIAL -> dial(c, q);
			default -> {
			}
		}
	}

	// ---- çizim yardımcıları ----

	private boolean big() {
		return hh >= 62 * den;
	}

	private void ink(int col, float al) {
		p.setShader(null);
		p.setStyle(Paint.Style.FILL);
		p.setColor(YoldaStyle.alpha(col, Math.max(0, Math.min(1, al))));
	}

	private void pen(float wid, int col, float al) {
		ink(col, al);
		p.setStyle(Paint.Style.STROKE);
		p.setStrokeCap(Paint.Cap.ROUND);
		p.setStrokeWidth(wid);
	}

	private void dot(Canvas c, float cx, float cy, float r, int col, float al) {
		ink(col, al);
		c.drawCircle(cx, cy, r, p);
	}

	/** Ucu gösteren ışık: dışındaki hale nefes alır. */
	private void spark(Canvas c, float cx, float cy, float r, int col) {
		float z = .5f + .5f * (float) Math.sin(t * 2.6);
		dot(c, cx, cy, r * (2.2f + .7f * z), col, .20f - .06f * z);
		dot(c, cx, cy, r * 1.5f, col, .34f);
		dot(c, cx, cy, r * .86f, W, 1f);
	}

	private void word(Canvas c, String s, float cx, float cy, float size, int col, float al) {
		ink(col, al);
		p.setTextSize(size);
		c.drawText(s, cx, cy - (p.ascent() + p.descent()) / 2f, p);
	}

	private String[] names() {
		return d.label.isEmpty() ? new String[0] : d.label.split("\\|", -1);
	}

	// ---- göstergeler ----

	/** Değerleri 0…1'e yayar; hepsi aynıysa ortada düz durur. */
	static float[] scale(float[] v) {
		float lo = Float.MAX_VALUE, hi = -Float.MAX_VALUE;
		for (float f : v) {
			lo = Math.min(lo, f);
			hi = Math.max(hi, f);
		}
		float[] o = new float[v.length];
		for (int i = 0; i < v.length; i++) o[i] = (hi - lo < 1e-4f) ? .5f : (v[i] - lo) / (hi - lo);
		return o;
	}

	private void line(Canvas c, float q) {
		int n = d.v.length;
		if (n < 2) return;
		String[] nm = names();
		boolean txt = big() && (nm.length == n);
		float r = Math.max(2.4f, big() ? 3.6f : 2.8f) * den, m = r * 2.4f, top = y + m + (txt ? 13 * den : 0), bot = y + hh - m;
		float[] s = scale(d.v);
		float step = (w - 2 * m) / (n - 1), x0 = x + m;
		path.rewind();
		for (int i = 0; i < n; i++) {
			float px = x0 + i * step, py = bot - s[i] * (bot - top);
			if (i == 0) path.moveTo(px, py);
			else {
				float qx = px - step, qy = bot - s[i - 1] * (bot - top);
				path.cubicTo(qx + step * .45f, qy, px - step * .45f, py, px, py);
			}
		}
		int sv = c.save();
		c.clipRect(x, y - 4 * den, x0 + (w - 2 * m) * q + ((q >= 1) ? m : 0), y + hh + 4 * den);
		pen(6.5f * den, a, .20f);
		c.drawPath(path, p);
		pen((big() ? 3f : 2.3f) * den, h, 1f);
		c.drawPath(path, p);
		path.lineTo(x0 + (n - 1) * step, y + hh);
		path.lineTo(x0, y + hh);
		path.close();
		if ((fill == null) || (fillAt != y)) {
			fill = new LinearGradient(0, y, 0, y + hh, YoldaStyle.alpha(a, .42f), YoldaStyle.alpha(a, 0f), Shader.TileMode.CLAMP);
			fillAt = y;
		}
		ink(W, 1);
		p.setShader(fill);
		c.drawPath(path, p);
		p.setShader(null);
		c.restoreToCount(sv);
		if (d.mark >= 0) {
			int k = Math.min(d.mark, n - 1);
			if (q * (n - 1) >= k - .01f) spark(c, x0 + k * step, bot - s[k] * (bot - top), r, a);
		}
		if (!txt) return;
		int hi = 0, lo = 0; // yalnız en yüksek ve en düşük yazılır: yazılar birbirine girmesin
		for (int i = 1; i < n; i++) {
			if (d.v[i] > d.v[hi]) hi = i;
			if (d.v[i] < d.v[lo]) lo = i;
		}
		for (int i : (hi == lo) ? new int[]{hi} : new int[]{hi, lo}) {
			p.setTextSize(12 * den);
			float half = p.measureText(nm[i]) / 2f + 2 * den, px = Math.max(x + half, Math.min(x + w - half, x0 + i * step));
			word(c, nm[i], px, bot - s[i] * (bot - top) - r * 2.2f - 6 * den, 12 * den, W, .92f * Math.max(0, q * 2 - 1));
		}
	}

	private void bars(Canvas c, float q) {
		int n = d.v.length;
		if (n == 0) return;
		String[] nm = names();
		boolean txt = (nm.length == n) && (hh >= 54 * den); // ancak yer varken: adlar kartın yazısına değmesin
		float foot = txt ? 15 * den : 0, gap = Math.min(7 * den, w / n * .34f), bw = Math.min(20 * den, (w - gap * (n - 1)) / n);
		float all = bw * n + gap * (n - 1), x0 = x + w - all, max = 1e-4f, bh = hh - foot;
		for (float f : d.v) max = Math.max(max, f);
		for (int i = 0; i < n; i++) {
			float in = Math.max(0, Math.min(1, q * 1.6f - i * .6f / n)), px = x0 + i * (bw + gap);
			float len = Math.max(Math.min(bw, 4 * den), bh * d.v[i] / max * in);
			boolean on = i == d.mark;
			o.set(px, y, px + bw, y + bh);
			ink(W, .07f);
			c.drawRoundRect(o, bw * .42f, bw * .42f, p);
			o.top = y + bh - len;
			if (on) { // seçili sütunun ışığı
				ink(a, .24f);
				o.inset(-2.5f * den, -2.5f * den);
				c.drawRoundRect(o, bw * .6f, bw * .6f, p);
				o.inset(2.5f * den, 2.5f * den);
			}
			ink(on ? h : a, on ? 1f : (d.v[i] > 0) ? .55f : .25f);
			c.drawRoundRect(o, bw * .42f, bw * .42f, p);
			if (txt) word(c, nm[i], px + bw / 2, y + hh - 5 * den, 11 * den, W, on ? 1f : .7f);
		}
	}

	private void ring(Canvas c, float q) {
		float s = Math.min(w, hh), wid = Math.max(3 * den, s * .095f), r = s / 2 - wid * 1.1f, cx = x + w - s / 2, cy = y + hh / 2;
		float f = Math.max(0, Math.min(1, d.v[0])) * q;
		pen(wid, W, .13f);
		c.drawCircle(cx, cy, r, p);
		o.set(cx - r, cy - r, cx + r, cy + r);
		pen(wid * 1.9f, a, .18f);
		c.drawArc(o, -90, 360 * f, false, p);
		pen(wid, a, 1f);
		c.drawArc(o, -90, 360 * f, false, p);
		double e = Math.toRadians(-90 + 360 * f);
		spark(c, cx + r * (float) Math.cos(e), cy + r * (float) Math.sin(e), wid * .52f, h);
		if (d.label.isEmpty() || (s < 34 * den)) return;
		float room = (r - wid) * 1.7f, size = s * .34f;
		p.setTextSize(size);
		float tw = p.measureText(d.label);
		if (tw > room) size *= room / tw;
		if (size >= 9 * den) word(c, d.label, cx, cy, size, W, 1f);
	}

	/** v[0]: günün şimdisi (0…1), sonrası vakitler; mark: sıradaki vakit (vakitlerin içindeki sırası). */
	private void arc(Canvas c, float q) {
		float r = 3.2f * den, m = r * 2.6f, x0 = x + m, ww = w - 2 * m, bot = y + hh - m, top = y + m;
		path.rewind();
		for (int i = 0; i <= 32; i++) {
			float u = i / 32f;
			if (i == 0) path.moveTo(x0, sky(u, top, bot));
			else path.lineTo(x0 + u * ww, sky(u, top, bot));
		}
		pen(2.4f * den, W, .20f);
		c.drawPath(path, p);
		float now = Math.max(0, Math.min(1, d.v[0])) * q;
		int sv = c.save();
		c.clipRect(x, y - m, x0 + now * ww, y + hh + m);
		pen(6 * den, a, .20f);
		c.drawPath(path, p);
		pen(2.8f * den, h, 1f);
		c.drawPath(path, p);
		c.restoreToCount(sv);
		for (int i = 1; i < d.v.length; i++) {
			float u = d.v[i], px = x0 + u * ww, py = sky(u, top, bot);
			boolean next = i - 1 == d.mark;
			if (next) dot(c, px, py, r * 1.9f, a, .30f);
			dot(c, px, py, next ? r * 1.15f : r * .72f, next ? W : h, (u <= now) || next ? 1f : .55f);
		}
		spark(c, x0 + now * ww, sky(now, top, bot), r, AMBER);
	}

	private static float sky(float u, float top, float bot) {
		return bot - (bot - top) * (float) Math.sin(Math.PI * u);
	}

	/** v: gidiş yönüne (duruyorsa kuzeye) göre açı ve yakınlık (0 uzak … 1 yanında). */
	private void compass(Canvas c, float q) {
		float s = Math.min(w, hh), r = s / 2 - 4 * den, cx = x + w - s / 2, cy = y + hh / 2;
		pen(1.6f * den, W, .24f);
		c.drawCircle(cx, cy, r, p);
		for (int i = 0; i < 24; i++) {
			double e = Math.toRadians(i * 15);
			float in = r - ((i % 6 == 0) ? 5 : 2.6f) * den;
			pen(((i % 6 == 0) ? 1.8f : 1f) * den, W, (i % 6 == 0) ? .6f : .26f);
			c.drawLine(cx + in * (float) Math.sin(e), cy - in * (float) Math.cos(e), cx + (r - 1.2f * den) * (float) Math.sin(e), cy - (r - 1.2f * den) * (float) Math.cos(e), p);
		}
		float ang = d.v[0] * q + 2.2f * (float) Math.sin(t * 1.4) + (1 - q) * -120f;
		double e = Math.toRadians(ang);
		spark(c, cx + r * (float) Math.sin(e), cy - r * (float) Math.cos(e), Math.max(2.4f * den, s * .055f), a);
		int sv = c.save();
		c.rotate(ang, cx, cy);
		float k = r * .60f;
		path.rewind();
		path.moveTo(cx, cy - k);
		path.lineTo(cx + k * .62f, cy + k * .72f);
		path.lineTo(cx, cy + k * .36f);
		path.lineTo(cx - k * .62f, cy + k * .72f);
		path.close();
		pen(k * .32f, a, .22f);
		c.drawPath(path, p);
		ink(h, 1f);
		c.drawPath(path, p);
		path.rewind(); // okun gölgede kalan yarısı
		path.moveTo(cx, cy - k);
		path.lineTo(cx + k * .62f, cy + k * .72f);
		path.lineTo(cx, cy + k * .36f);
		path.close();
		ink(a, .85f);
		c.drawPath(path, p);
		c.restoreToCount(sv);
	}

	/** v: çevredeki radarlar, ikişer ikişer açı ve uzaklık (0…1). */
	private void radar(Canvas c, float q) {
		float s = Math.min(w, hh), r = s / 2 - 2.5f * den, cx = x + w - s / 2, cy = y + hh / 2;
		ink(0xFF05070B, .42f);
		c.drawCircle(cx, cy, r, p);
		for (int i = 1; i <= 3; i++) {
			pen((i == 3 ? 1.8f : 1f) * den, (i == 3) ? h : W, (i == 3) ? .8f : .20f);
			c.drawCircle(cx, cy, r * i / 3f, p);
		}
		float sweep = (float) (t * 74 % 360) - 90 + 360 * q;
		o.set(cx - r, cy - r, cx + r, cy + r);
		for (int i = 0; i < 12; i++) {
			ink(h, .32f * (1 - i / 12f));
			c.drawArc(o, sweep - 6 * (i + 1), 6.4f, true, p);
		}
		for (int i = 0; i + 1 < d.v.length; i += 2) {
			double e = Math.toRadians(d.v[i]);
			float rr = r * Math.max(.16f, Math.min(.92f, d.v[i + 1])) * q, px = cx + rr * (float) Math.sin(e), py = cy - rr * (float) Math.cos(e);
			dot(c, px, py, Math.max(3.4f * den, r * .15f), RED, .28f);
			dot(c, px, py, Math.max(1.8f * den, r * .075f), 0xFFFF8A80, 1f);
		}
		path.rewind(); // araç: ortada, burnu yukarıda
		float k = Math.max(3.4f * den, r * .17f);
		path.moveTo(cx, cy - k);
		path.lineTo(cx + k * .72f, cy + k * .8f);
		path.lineTo(cx, cy + k * .4f);
		path.lineTo(cx - k * .72f, cy + k * .8f);
		path.close();
		ink(W, 1f);
		c.drawPath(path, p);
	}

	/** v: depremlerin büyüklükleri, eskiden yeniye; en sağdaki sonuncusu. */
	private void seismo(Canvas c, float q) {
		int n = d.v.length;
		float mid = y + hh / 2, half = hh / 2 - 2 * den, cell = w / n;
		pen(1 * den, W, .16f);
		c.drawLine(x, mid, x + w, mid, p);
		int steps = Math.max(40, Math.min(180, Math.round(w / (1.6f * den))));
		path.rewind();
		for (int i = 0; i <= steps; i++) {
			float u = i / (float) steps * n;
			int k = Math.min(n - 1, (int) u);
			float f = u - k, env = (float) (Math.exp(-5.2 * f) * Math.min(1, f * 14));
			float live = (k == n - 1) ? (.86f + .14f * (float) Math.sin(t * 9)) : 1f;
			float py = mid - half * Math.min(1f, d.v[k] / 6.5f) * env * live * (float) Math.sin(f * 44);
			if (i == 0) path.moveTo(x, py);
			else path.lineTo(x + i / (float) steps * w, py);
		}
		int sv = c.save();
		c.clipRect(x, y, x + w * q, y + hh);
		pen(5 * den, a, .18f);
		c.drawPath(path, p);
		pen(1.8f * den, h, .75f);
		c.drawPath(path, p);
		c.clipRect(x + cell * (n - 1), y, x + w, y + hh);
		pen(2.4f * den, a, 1f);
		c.drawPath(path, p);
		c.restoreToCount(sv);
	}

	/** v: yollar, ikişer ikişer süre ve gecikme (dk). Şeritte ışıklar akar, gecikme renkli uçtur. */
	private void lanes(Canvas c, float q) {
		int n = d.v.length / 2;
		if (n == 0) return;
		String[] nm = names();
		boolean txt = (nm.length == n) && (hh / n >= 17 * den) && (w >= 92 * den);
		float max = 1, row = hh / n, wid = Math.min(10 * den, row * .5f), left = 0;
		if (txt) {
			p.setTextSize(12 * den);
			for (String s : nm) left = Math.max(left, p.measureText(s) + 9 * den);
		}
		for (int i = 0; i < n; i++) max = Math.max(max, d.v[2 * i]);
		float x0 = x + left + wid / 2, room = w - left - wid;
		for (int i = 0; i < n; i++) {
			float min = d.v[2 * i], late = Math.min(min, d.v[2 * i + 1]), cy = y + row * (i + .5f), len = room * min / max * q, ok = len * (1 - late / Math.max(1, min));
			if (txt) {
				p.setTextAlign(Paint.Align.LEFT);
				word(c, nm[i], x, cy, 12 * den, W, .85f);
				p.setTextAlign(Paint.Align.CENTER);
			}
			pen(wid, W, .10f);
			c.drawLine(x0, cy, x0 + room, cy, p);
			if (len < 1) continue;
			pen(wid, (late >= min * .3f) ? RED : AMBER, 1f);
			if (late > 0) c.drawLine(x0 + ok, cy, x0 + len, cy, p);
			pen(wid, GREEN, .92f);
			c.drawLine(x0, cy, x0 + Math.max(1, ok), cy, p);
			for (int k = 0; k < 3; k++) {
				float u = (float) ((t * .22 + k / 3.0 + i * .17) % 1.0);
				dot(c, x0 + len * u, cy, wid * .26f, W, .9f * Math.min(1, Math.min(u, 1 - u) * 6));
			}
		}
	}

	private void sound(Canvas c, long now) {
		ear.step(now, YoldaArt.playing(), false);
		int n = Math.max(5, Math.min(18, Math.round(w / (9 * den))));
		float gap = w / n * .42f, bw = w / n - gap;
		float[] z = {ear.swell(), ear.middle(), ear.shine()};
		for (int i = 0; i < n; i++) {
			float u = i / (float) (n - 1), v = (u < .4f) ? z[0] * (1 - u) + z[1] * u : z[1] * (1 - u) + z[2] * u;
			v = .12f + .88f * Math.min(1, v * (.55f + .75f * (float) Math.abs(Math.sin(i * 2.1 + now / 210.0))));
			float px = x + i * (bw + gap) + gap / 2, len = Math.max(bw, hh * v);
			o.set(px, y + (hh - len) / 2, px + bw, y + (hh + len) / 2);
			ink((i % 3 == 1) ? h : a, .95f);
			c.drawRoundRect(o, bw / 2, bw / 2, p);
		}
	}

	/** v: önümüzdeki saatlerdeki işler, ikişer ikişer başlangıç ve bitiş (0 şimdi … 1 pencerenin sonu). */
	private void hours(Canvas c, float q) {
		float r = 3 * den, x0 = x + r * 2, ww = w - 3 * r, cy = y + hh / 2, bh = Math.min(22 * den, hh * .56f);
		pen(2 * den, W, .22f);
		c.drawLine(x0, cy, x0 + ww * q, cy, p);
		for (int i = 0; i <= 12; i += 3) {
			pen(1.4f * den, W, .3f);
			c.drawLine(x0 + ww * i / 12f, cy - 3 * den, x0 + ww * i / 12f, cy + 3 * den, p);
		}
		for (int i = d.v.length - 2; i >= 0; i -= 2) {
			float from = x0 + ww * Math.max(0, d.v[i]) * q, to = Math.max(from + 9 * den, x0 + ww * Math.min(1, d.v[i + 1]) * q);
			to = Math.min(to, x + w);
			from = Math.min(from, to - 9 * den);
			boolean first = i == 0;
			o.set(from, cy - bh / 2, to, cy + bh / 2);
			if (first) {
				ink(a, .22f);
				o.inset(-3 * den, -3 * den);
				c.drawRoundRect(o, 9 * den, 9 * den, p);
				o.inset(3 * den, 3 * den);
			}
			ink(first ? h : a, first ? 1f : .5f);
			c.drawRoundRect(o, 6 * den, 6 * den, p);
		}
		spark(c, x0, cy, r, a);
	}

	/** v: son maçlar, eskiden yeniye: 1 galibiyet, 0 beraberlik, -1 yenilgi. */
	private void form(Canvas c, float q) {
		int n = d.v.length;
		if (n == 0) return;
		float cell = Math.min(w / n, 26 * den), x0 = x + w - cell * n, r = Math.min(cell * .34f, hh * .17f), mid = y + hh / 2, amp = hh / 2 - r * 1.7f;
		path.rewind();
		for (int i = 0; i < n; i++) {
			float px = x0 + cell * (i + .5f), py = mid - amp * d.v[i] * q;
			if (i == 0) path.moveTo(px, py);
			else path.lineTo(px, py);
		}
		pen(1.8f * den, W, .30f);
		c.drawPath(path, p);
		for (int i = 0; i < n; i++) {
			float px = x0 + cell * (i + .5f), py = mid - amp * d.v[i] * q;
			int col = (d.v[i] > 0) ? GREEN : (d.v[i] < 0) ? RED : 0xFFCBD5E1;
			if (i == n - 1) spark(c, px, py, r * 1.05f, col);
			dot(c, px, py, r, col, 1f);
		}
	}

	private boolean waiting;
	private Shader[] skins;
	private float skinW;
	private final android.graphics.Matrix mx = new android.graphics.Matrix();

	@Nullable
	private static android.graphics.Bitmap thumb(String key) {
		android.graphics.Bitmap b = thumbs.get(key);
		if ((b != null) || (loader == null) || asked.contains(key) || none.contains(key)) return b;
		asked.add(key);
		try {
			loader.accept(key, got -> {
				asked.remove(key);
				if ((got == null) || got.isRecycled()) {
					if (none.size() > 60) none.clear();
					none.add(key);
					return;
				}
				float k = Math.min(1f, 200f / Math.max(got.getWidth(), got.getHeight())); // bellek: en çok 160 KB
				android.graphics.Bitmap src = (got.getConfig() == android.graphics.Bitmap.Config.ARGB_8888) ? got : got.copy(android.graphics.Bitmap.Config.ARGB_8888, false);
				thumbs.put(key, (k < 1f) ? android.graphics.Bitmap.createScaledBitmap(src, Math.max(1, Math.round(src.getWidth() * k)), Math.max(1, Math.round(src.getHeight() * k)), true) : src);
			});
		} catch (Throwable ex) { // resim gelmezse baş harfler kalır
			asked.remove(key);
			none.add(key);
		}
		return thumbs.get(key);
	}

	/** Son çalınanların kendi resimleri: önde sonuncusu, iki yanda öncekiler geride. */
	private void pics(Canvas c, long now, float q) {
		String[] it = d.label.split("\n");
		int n = Math.min(3, it.length);
		float ar = d.v[0], ch = Math.min(hh * .9f, w * ((n > 1) ? .52f : .9f) / ar), cw = ch * ar;
		if ((skins == null) || (skinW != cw)) {
			skins = new Shader[n];
			skinW = cw;
		}
		waiting = false;
		float lean = (float) Math.sin(t * .9) * 1.2f, rad = Math.max(3 * den, ch * .13f);
		for (int i = n - 1; i >= 0; i--) {
			String[] s = it[i].split("\t", -1);
			android.graphics.Bitmap b = s[0].isEmpty() ? null : thumb(s[0]);
			waiting |= asked.contains(s[0]);
			float side = (i == 0) ? 0 : (i == 1) ? 1 : -1, sc = (i == 0) ? 1f : .8f;
			c.save();
			c.translate(x + w / 2 + side * Math.min(cw * .52f, (w - cw * .8f) / 2) * q, y + hh / 2);
			c.rotate(side * (9 + lean) * q);
			c.scale(sc, sc);
			o.set(-cw / 2, -ch / 2, cw / 2, ch / 2);
			ink(0xFF000000, .28f);
			c.drawRoundRect(o.left - den, o.top + den, o.right + den, o.bottom + 2.5f * den, rad, rad, p);
			if (b == null) {
				ink(YoldaRoad.mix(a, 0xFF14101C, .45f), 1);
				c.drawRoundRect(o, rad, rad, p);
				if ((s.length > 1) && !s[1].isEmpty()) word(c, YoldaStage.initials(s[1]), 0, 0, ch * .30f, W, .92f);
			} else {
				boolean logo = ar > 1.2f; // kanal logosu beyaz ekranda, kırpılmadan
				if (logo) {
					ink(0xFFF7F8FA, 1);
					c.drawRoundRect(o, rad, rad, p);
				}
				if (skins[i] == null) {
					float in = logo ? .16f : 0, sx = cw * (1 - 2 * in) / b.getWidth(), sy = ch * (1 - 2 * in) / b.getHeight(), k = logo ? Math.min(sx, sy) : Math.max(sx, sy);
					mx.setScale(k, k);
					mx.postTranslate(-b.getWidth() * k / 2, -b.getHeight() * k / 2);
					skins[i] = new android.graphics.BitmapShader(b, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
					skins[i].setLocalMatrix(mx);
				}
				ink(W, 1);
				p.setFilterBitmap(true);
				p.setShader(skins[i]);
				if (logo) { // yalnız resmin alanı: kenar rengi uzamasın
					float k = Math.min(cw * .68f / b.getWidth(), ch * .68f / b.getHeight()), lw = b.getWidth() * k / 2, lh = b.getHeight() * k / 2;
					c.drawRect(-lw, -lh, lw, lh, p);
				} else c.drawRoundRect(o, rad, rad, p);
				p.setShader(null);
			}
			if (i > 0) {
				ink(0xFF000000, .38f);
				c.drawRoundRect(o, rad, rad, p);
			}
			pen(Math.max(1, den * .8f), W, (i == 0) ? .42f : .22f);
			c.drawRoundRect(o, rad, rad, p);
			c.restore();
		}
	}

	/** Küçük radyo kadranı: çentikler büyük bir tekerleğin kenarında, ibre son dinlenen istasyonda. */
	private void dial(Canvas c, float q) {
		float cx0 = x + w / 2, top = y + hh * .26f, tall = Math.min(hh * .42f, 26 * den), rad = Math.max(w, hh) * 1.3f;
		int n = 9;
		float st = w / (2 * n + 1), sway = (float) Math.sin(t * .8) * st * .35f + (1 - q) * st * 6;
		String[] nm = names();
		for (int i = -n - 1; i <= n + 1; i++) {
			float dx = i * st + sway % st, ad = Math.abs(dx);
			if (ad > w / 2) continue;
			float drop = rad - (float) Math.sqrt(rad * rad - dx * dx), f = 1 - (float) Math.pow(2 * ad / w, 2);
			boolean big = Math.floorMod(i, 3) == 0;
			pen((big ? 2.2f : 1.3f) * den, YoldaRoad.mix(W, h, Math.max(0, 1 - ad / (st * 2))), (big ? .9f : .45f) * f);
			c.drawLine(cx0 + dx, top + drop, cx0 + dx, top + drop + tall * (big ? 1 : .55f), p);
		}
		dot(c, cx0, top + tall / 2, tall * (.75f + .08f * (float) Math.sin(t * 2.6)), a, .22f);
		pen(3 * den, h, 1);
		c.drawLine(cx0, top - 5 * den, cx0, top + tall + 2 * den, p);
		float ts = 11.5f * den;
		if ((hh < tall + 34 * den) || (nm.length == 0) || (w < 90 * den)) return;
		p.setTextSize(ts);
		for (int i = 0; i < Math.min(3, nm.length); i++) { // ortada sonuncusu, yanlarda öncekiler
			float px = cx0 + ((i == 0) ? 0 : (i == 1) ? 1 : -1) * w * .34f;
			String s = nm[i];
			float max = w * .32f;
			if (p.measureText(s) > max) s = YoldaStage.initials(s);
			word(c, s, px, top + tall + 14 * den, ts, W, ((i == 0) ? .95f : .55f) * q);
		}
	}

	/** Kendi başına duran gösterge (satırın sağı, gökyüzü kartının boşluğu). */
	private static final class Own extends Drawable {
		private static int born;
		private final int turn = born++;
		private final YoldaLive live;
		private final boolean car;
		private final RectF r = new RectF();
		private final Runnable tick = this::invalidateSelf;

		Own(YoldaLive live, boolean car) {
			this.live = live;
			this.car = car;
		}

		@Override
		public void draw(@NonNull Canvas c) {
			r.set(getBounds());
			if (r.isEmpty()) return;
			long now = SystemClock.uptimeMillis(), nap = YoldaScene.nap(now, turn);
			boolean calm = YoldaMotion.calm();
			live.draw(c, r, now, (calm && (nap == 0)) ? 1.4 * YoldaScene.wake(now, turn) : 0);
			unscheduleSelf(tick);
			if (live.busy(now) && !YoldaMotion.still()) scheduleSelf(tick, YoldaMotion.next(now, (live.d.kind == SOUND) ? 60 : car ? 40 : 24));
			else if (calm) scheduleSelf(tick, YoldaMotion.next(now, Math.max(nap, car ? 100 : 60)));
		}

		@Override
		public void setAlpha(int alpha) {
		}

		@Override
		public void setColorFilter(@Nullable ColorFilter f) {
		}

		@Override
		public int getOpacity() {
			return PixelFormat.TRANSLUCENT;
		}
	}
}
