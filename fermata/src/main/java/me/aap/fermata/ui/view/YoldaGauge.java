package me.aap.fermata.ui.view;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.view.View;

import androidx.annotation.NonNull;

/**
 * Hız ile hız sınırı tek gövdede (tasarım 26 Ara): ışık hızla ilerler ve tam sınırda tabelaya değer; sınır aşılınca
 * tabelanın çevresini de sarar ve kızarır. Dört biçim: Çerçeve (kutunun kenarı), Damla (iki daire kaynaşır), Tüp,
 * Rozet. Sınır bilinmiyorsa tabela yoktur, hız ortada durur. Yalnız değer değişince çizilir.
 */
@SuppressLint("ViewConstructor")
public final class YoldaGauge extends View {
	/** Damla, Tüp ve Rozet bu ölçülerde çizilir ve kutuya sığdırılır (dp). */
	private static final float W = 182, H = 96;
	private static final int RED = 0xFFFF3B32, AMBER = 0xFFFF9A33;
	private final String style;
	private final float d, radius;
	private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG), tx = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
	private final Path body = new Path(), up = new Path(), sign = new Path(), part = new Path();
	private final PathMeasure pm = new PathMeasure();
	private final RectF oval = new RectF();
	private int speed = -1, limit, light;
	private boolean over, radar, estimated;
	private String sub = "km/s";
	private float shown;
	private long last;
	private boolean preview;

	/** {@code radiusDp}: Çerçeve'nin izleyeceği kutu köşesi. */
	public YoldaGauge(Context ctx, String style, float radiusDp) {
		super(ctx);
		this.style = style;
		d = getResources().getDisplayMetrics().density;
		radius = radiusDp;
		tx.setTextAlign(Paint.Align.CENTER);
		tx.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
		p.setStrokeCap(Paint.Cap.ROUND);
		p.setStrokeJoin(Paint.Join.ROUND);
		light = color(ctx);
		setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO); // kutunun kendi açıklaması var
	}

	private static int color(Context ctx) {
		return YoldaMetal.on(ctx) ? YoldaMetal.tone(ctx).m() : YoldaStyle.nobleAccent(YoldaStyle.signal(ctx));
	}

	/** Temalar ekranındaki örnek: hareketsiz. */
	YoldaGauge preview(int spd, int lim) {
		preview = true;
		set(spd, lim, false, false, false, "km/s");
		return this;
	}

	/** Işığı seçili temanın rengindeyse true (tema değişince yeniden kurulur). */
	boolean lit(Context ctx) {
		return light == color(ctx);
	}

	public String style() {
		return style;
	}

	/** {@code spd} &lt; 0: konum yok; {@code lim} ≤ 0: sınır bilinmiyor. */
	public void set(int spd, int lim, boolean estimated, boolean over, boolean radar, String sub) {
		if ((spd == speed) && (lim == limit) && (this.estimated == estimated) && (this.over == over) && (this.radar == radar)
				&& sub.equals(this.sub)) return;
		boolean shape = (lim > 0) != (limit > 0);
		speed = spd;
		limit = lim;
		this.estimated = estimated;
		this.over = over;
		this.radar = radar;
		this.sub = sub;
		if (shape) build();
		if (preview || YoldaMotion.still() || !isAttachedToWindow()) shown = target();
		last = SystemClock.uptimeMillis();
		invalidate();
	}

	/** Cama yayılan ışığın gövdesi: koyu zeminli biçimlerde bütün gövde, yalnız çizgi olanlarda çizginin kendisi. */
	void halo(Canvas c, Paint q, float width) {
		if (body.isEmpty()) return;
		boolean line = YoldaMetal.FRAME.equals(style) || YoldaMetal.ARC.equals(style) || (YoldaMetal.TUBE.equals(style) && (limit > 0));
		c.save();
		c.translate(ox, oy);
		c.scale(s, s);
		q.setStyle(line ? Paint.Style.STROKE : Paint.Style.FILL_AND_STROKE);
		q.setStrokeWidth(line ? (width * .6f) : width);
		q.setStrokeCap(Paint.Cap.ROUND);
		c.drawPath(body, q);
		if (limit > 0) {
			q.setStyle(Paint.Style.FILL);
			c.drawCircle(sx, sy, sr + 3 + width / 2, q);
		}
		c.restore();
	}

	/** Halenin biçimi: gösterge, ölçü ya da levhanın varlığı değişince değişir. */
	int shape() {
		return (((getWidth() * 31) + getHeight()) * 31 + style.hashCode()) * 31 + ((limit > 0) ? 1 : 0);
	}

	/** Testler: levhanın hemen dışında (sağ yarısında) kırmızı nokta sayısı; aşımda ikinci halka çizilmemeli. */
	public int redAroundSign() {
		if ((limit <= 0) || (getWidth() == 0) || YoldaMetal.FRAME.equals(style)) return 0;
		android.graphics.Bitmap b = android.graphics.Bitmap.createBitmap(getWidth(), getHeight(), android.graphics.Bitmap.Config.ARGB_8888);
		onDraw(new Canvas(b));
		int n = 0;
		for (float r = sr + 4; r <= sr + 7; r++) for (int g = -75; g <= 75; g += 5) {
			int x = Math.round(ox + s * (sx + r * (float) Math.cos(Math.toRadians(g)))), y = Math.round(oy + s * (sy + r * (float) Math.sin(Math.toRadians(g))));
			if ((x < 0) || (y < 0) || (x >= b.getWidth()) || (y >= b.getHeight())) continue;
			int q = b.getPixel(x, y);
			if (((q >>> 24) > 120) && (((q >> 16) & 255) > 180) && (((q >> 8) & 255) < 110)) n++;
		}
		b.recycle();
		return n;
	}

	/** Yazısı kesilen var mı (testler): en uzun alt yazı ve hız kutuya sığıyor mu. */
	public boolean fits() {
		return minScale >= 0.7f;
	}

	private float minScale = 1f;

	private float target() {
		if (speed < 0) return 0f;
		return Math.min(1f, speed / ((limit > 0) ? (float) limit : 160f));
	}

	private float s = 1, ox, oy; // dp → px ve kaydırma
	private float nx, ny, nw, nh; // hız yazısının ortası, yeri ve boyu (dp)
	private float sx, sy, sr; // tabela
	private float stroke = 5.5f;

	@Override
	protected void onSizeChanged(int w, int h, int ow, int oh) {
		build();
	}

	private void build() {
		float w = getWidth() / d, h = getHeight() / d;
		body.rewind();
		up.rewind();
		sign.rewind();
		if ((w <= 0) || (h <= 0)) return;
		stroke = 5.5f;
		boolean frame = YoldaMetal.FRAME.equals(style);
		if (frame) {
			s = d;
			ox = oy = 0;
			frame(w, h);
			return;
		}
		float k = Math.min(w / W, h / H);
		s = k * d;
		ox = (getWidth() - W * s) / 2;
		oy = (getHeight() - H * s) / 2;
		if (limit <= 0) {
			ring(91, 48, 39);
			return;
		}
		switch (style) {
			case YoldaMetal.TUBE -> tube();
			case YoldaMetal.BADGE -> badge();
			case YoldaMetal.ARC -> arc();
			default -> drop();
		}
	}

	private void text(float cx, float cy, float width, float size) {
		nx = cx;
		ny = cy;
		nw = width;
		nh = size;
	}

	private void at(float x, float y, float r) {
		sx = x;
		sy = y;
		sr = r;
	}

	private void arc(Path q, float cx, float cy, float r, float from, float sweep, boolean move) {
		oval.set(cx - r, cy - r, cx + r, cy + r);
		q.arcTo(oval, from, sweep, move);
	}

	/** Sınır bilinmiyor: tek halka, hız ortada. */
	private void ring(float x, float y, float r) {
		body.addCircle(x, y, r, Path.Direction.CW);
		arc(up, x, y, r, 135, 270, true);
		text(x, y - 5, 62, 33);
		at(0, 0, 0);
	}

	private void frame(float w, float h) {
		float in = 4.5f, r = Math.max(8, Math.min(radius - in, (h - 2 * in) / 2)), l = in, t = in, rr = w - in, b = h - in, m = h / 2;
		body.addRoundRect(l, t, rr, b, r, r, Path.Direction.CW);
		float start = l + r + (rr - l - 2 * r) * 0.28f;
		up.moveTo(start, b);
		up.lineTo(l + r, b);
		arc(up, l + r, b - r, r, 90, 90, false);
		arc(up, l + r, t + r, r, 180, 90, false);
		arc(up, rr - r, t + r, r, 270, 90, false);
		if (limit > 0) up.lineTo(rr, m);
		else {
			arc(up, rr - r, b - r, r, 0, 90, false);
			up.lineTo(start, b);
		}
		sign.moveTo(rr, m);
		arc(sign, rr - r, b - r, r, 0, 90, false);
		sign.lineTo(start, b);
		float sgn = Math.min(29, h / 2 - ((h < 74) ? 9.5f : 13));
		if (limit > 0) {
			float gap = (h < 74) ? 6 : 11;
			at(rr - gap - sgn, m, sgn);
			float left = l + gap - 2, right = sx - sgn - gap * .6f;
			text((left + right) / 2, m - 7, right - left, Math.min(46, h * 0.45f));
		} else {
			at(0, 0, 0);
			text(w / 2, m - 7, w - 40, Math.min(46, h * 0.45f));
		}
	}

	private void drop() {
		float bigR = 39, r = 30, f = 22, x1 = 52, x2 = 139, y = 48, dist = x2 - x1;
		float a = ((bigR + f) * (bigR + f) - (r + f) * (r + f) + dist * dist) / (2 * dist);
		float b = (float) Math.sqrt((bigR + f) * (bigR + f) - a * a);
		float th = (float) Math.toDegrees(Math.atan2(b, a)), ph = (float) Math.toDegrees(Math.atan2(b, dist - a));
		float fx = x1 + a; // iki daireyi üstten ve alttan birleştiren iç bükey yayların ortası
		// büyük dairenin sol altından üst boyuna, oradan tabelanın başına
		arc(up, x1, y, bigR, 135, 360 - th - 135, true);
		arc(up, fx, y - b, f, 180 - th, -(180 - th - ph), false);
		arc(sign, fx, y + b, f, -ph, -(180 - th - ph), true); // aşımda ışık levhanın çevresini değil, boynu ve büyük çemberin altını tamamlar
		arc(sign, x1, y, bigR, th, 135 - th, false);
		arc(body, x1, y, bigR, th, 360 - 2 * th, true);
		arc(body, fx, y - b, f, 180 - th, -(180 - th - ph), false);
		arc(body, x2, y, r, 180 + ph, 360 - 2 * ph, false);
		arc(body, fx, y + b, f, -ph, -(180 - th - ph), false);
		body.close();
		text(x1, y - 5, 60, 33);
		at(x2, y, 25);
	}

	private void tube() {
		stroke = 7;
		up.moveTo(20, 78);
		up.lineTo(126, 78); // levhaya değmeden biter
		body.moveTo(20, 78);
		body.lineTo(126, 78);
		text(57, 30, 86, 38);
		at(142, 48, 27);
	}

	/** Yay: birleşik camın içinde kendi zemini olmayan ince gösterge, yanında tabela. */
	private void arc() {
		stroke = 6;
		arc(body, 55, 51, 40, 140, 260, true);
		arc(up, 55, 51, 40, 140, 260, true);
		text(55, 46, 60, 36);
		at(142, 48, 28);
	}

	private void badge() {
		stroke = 5;
		body.addCircle(70, 48, 41, Path.Direction.CW);
		arc(up, 70, 48, 41, 135, 207, true); // levhanın yuvasına değmeden biter
		arc(sign, 70, 48, 41, 45, 90, true); // aşımda çember alttan da tamamlanır
		text(68, 42, 58, 34);
		at(128, 62, 23);
	}

	@Override
	protected void onDraw(@NonNull Canvas c) {
		if (body.isEmpty()) return;
		long now = SystemClock.uptimeMillis();
		float to = target(), dt = Math.min(0.1f, (now - last) / 1000f);
		last = now;
		shown += (to - shown) * Math.min(1f, dt * 7f);
		boolean more = Math.abs(to - shown) > 0.004f;
		if (!more) shown = to;
		int lamp = over ? RED : radar ? AMBER : light;
		c.save();
		c.translate(ox, oy);
		c.scale(s, s);
		p.setShader(null);
		boolean frame = YoldaMetal.FRAME.equals(style), tube = YoldaMetal.TUBE.equals(style) && (limit > 0);
		boolean badge = YoldaMetal.BADGE.equals(style) && (limit > 0);
		if (badge) { // hız ile levha tek koyu gövde: aşımın ışığı içine sızmaz, levha kendi yuvasında durur
			p.setStyle(Paint.Style.FILL);
			p.setColor(0xFF120F15);
			c.drawPath(body, p);
			c.drawCircle(sx, sy, sr + 5, p);
		} else if (tube) {
			p.setStyle(Paint.Style.STROKE);
			p.setStrokeWidth(13);
			p.setColor(0xFF120F15);
			c.drawPath(body, p);
			p.setStyle(Paint.Style.FILL);
			c.drawCircle(sx, sy, sr + 5, p);
		} else if (!YoldaMetal.ARC.equals(style)) {
			p.setStyle(Paint.Style.FILL);
			p.setColor(frame ? 0x590B090E : 0xFF120F15);
			c.drawPath(body, p);
		}
		p.setStyle(Paint.Style.STROKE);
		p.setStrokeWidth(tube ? stroke : 5);
		p.setColor(0x26FFFFFF);
		if (badge) {
			c.drawPath(up, p);
			c.drawPath(sign, p);
		} else c.drawPath(body, p);
		if (shown > 0.01f) {
			pm.setPath(up, false);
			part.rewind();
			pm.getSegment(0, pm.getLength() * (over ? 1f : shown), part, true);
			lamp(c, part, lamp);
			if (over && (limit > 0)) lamp(c, sign, lamp); // levhanın çevresine ikinci kırmızı halka çizilmez: birbirine giriyordu
		}
		if (limit > 0) sign(c);
		words(c);
		c.restore();
		if (more) postInvalidateDelayed(YoldaMotion.pause(33));
	}

	/** Işığın çizgisi: tek ve net. Çevresindeki basamaklı solma kenarı bulandırıyordu (1 Oca); uyarının ışığı camda (YoldaSpeedGlow). */
	private void lamp(Canvas c, Path q, int col) {
		if (q.isEmpty()) return;
		p.setStyle(Paint.Style.STROKE);
		p.setColor(col);
		p.setStrokeWidth(stroke);
		c.drawPath(q, p);
	}

	private void sign(Canvas c) {
		int a = Math.round(255 * (estimated ? .72f : 1f));
		p.setStyle(Paint.Style.FILL);
		p.setColor(0xFFFFFFFF);
		p.setAlpha(a);
		c.drawCircle(sx, sy, sr, p);
		p.setStyle(Paint.Style.STROKE);
		p.setStrokeWidth(sr * 2 * YoldaSign.EDGE);
		p.setColor(YoldaSign.RED);
		p.setAlpha(a);
		c.drawCircle(sx, sy, sr * (1 - YoldaSign.EDGE), p);
		String t = String.valueOf(limit);
		tx.setColor(0xFF15131A);
		tx.setTextSize(sr * 2 * YoldaSign.digits(t.length()));
		c.drawText(t, sx, sy + tx.getTextSize() * .355f, tx);
	}

	/** Üst satırdaki küçük gösterge: "km/s" okunmayacak kadar küçülür, sayı ortalanıp büyür. */
	private boolean small() {
		return getHeight() < 74 * d;
	}

	private void words(Canvas c) {
		if (small()) {
			boolean frame = YoldaMetal.FRAME.equals(style), tube = YoldaMetal.TUBE.equals(style) && (limit > 0);
			String t = (speed < 0) ? "—" : String.valueOf(speed);
			float size = frame ? Math.min(30, getHeight() / d * .5f) : 42;
			tx.setColor(0xFFFFFFFF);
			tx.setTextSize(size);
			float k = Math.min(1f, nw / Math.max(1f, tx.measureText(t)));
			tx.setTextSize(size * k);
			minScale = k;
			c.drawText(t, nx, (tube ? ny + 6 : frame ? getHeight() / d / 2 : 48) + size * k * .355f, tx);
			return;
		}
		String t = (speed < 0) ? "—" : String.valueOf(speed);
		tx.setColor(0xFFFFFFFF);
		tx.setTextSize(nh);
		float k = Math.min(1f, nw / Math.max(1f, tx.measureText(t)));
		tx.setTextSize(nh * k);
		c.drawText(t, nx, ny + nh * k * .355f, tx);
		String sub = this.sub;
		if (nw <= 62) { // yuvarlak gösterge: altı dar, kısa yazılır ("Radar 1,3 km" çemberin dışına taşıyordu)
			sub = over ? "Aşım" : radar ? sub.replace("Radar ", "") : sub.endsWith("tahmin") ? "tahmin" : "km/s";
		}
		float ss = YoldaMetal.FRAME.equals(style) ? 13.5f : 13f, max = (nw <= 62) ? 50 : (nw + (YoldaMetal.FRAME.equals(style) ? 6 : 8));
		tx.setTextSize(ss);
		float k2 = Math.min(1f, max / Math.max(1f, tx.measureText(sub)));
		tx.setTextSize(ss * k2);
		minScale = Math.min(k, k2);
		tx.setColor((over || radar) ? 0xFFFFFFFF : 0xFFD6D1D8);
		c.drawText(sub, nx, ny + nh * .5f + 12.5f, tx);
	}
}
