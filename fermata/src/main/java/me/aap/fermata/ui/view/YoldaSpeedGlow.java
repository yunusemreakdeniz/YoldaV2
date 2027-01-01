package me.aap.fermata.ui.view;

import android.graphics.Bitmap;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Hız göstergesinden cama yayılan ışık (kullanıcı onayı 1 Oca): kutu boyanmaz, cam koyu kalır; aşımda kırmızı, önde
 * radar varken turuncu ışık göstergenin çevresinden çıkıp söner, camın üst kenarı da hafif kızarır. Hale bir kez küçük
 * bir resme çizilir, sonra yalnız gücü değişir.
 */
final class YoldaSpeedGlow extends Drawable {
	static final int RED = 0xFFFF2E28, AMBER = 0xFFFF8A24;
	private static final int SHRINK = 4;
	private static final long BREATH = 3200;

	/** Işığın çıktığı biçim. */
	interface Source {
		/** Halenin gövdesini çizer; {@code width} çizgiyle taşan pay (göstergenin kendi biriminde). */
		void halo(Canvas c, Paint q, float width);

		/** Biçim değişince değişir. */
		int shape();
	}

	private final Source source;
	private final float d, radius;
	private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG), rim = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Path clip = new Path(), edge = new Path();
	private final Rect dst = new Rect();
	private final Runnable tick = this::invalidateSelf;
	@Nullable
	private Bitmap halo;
	private int shape, color = RED, rimColor;
	private float power, level;
	private long last;

	YoldaSpeedGlow(Source source, float density, float radiusDp) {
		this.source = source;
		d = density;
		radius = radiusDp * density;
		rim.setStyle(Paint.Style.STROKE);
		rim.setStrokeWidth(1.8f * d);
	}

	/** Aşımın gücü: sınırı biraz geçince hafif, yarısı kadar aşınca tam. */
	static float over(int speed, int limit) {
		if (limit <= 0) return 0;
		float e = (speed - limit) / (float) limit;
		return .5f + .5f * Math.max(0, Math.min(1, (e - .1f) / .4f));
	}

	/** Öndeki radarın ışığı yaklaştıkça güçlenir. */
	static float radar(int meters) {
		return .5f + .35f * Math.max(0, Math.min(1, (1500 - meters) / 1300f));
	}

	/** {@code power} 0: ışık yok. */
	void set(int color, float power) {
		if ((this.power == power) && ((power == 0) || (this.color == color))) return;
		if (power > 0) this.color = color; // sönerken rengi değişmesin
		this.power = power;
		last = SystemClock.uptimeMillis();
		invalidateSelf();
	}

	/** Testler için. */
	float power() {
		return power;
	}

	@Override
	protected void onBoundsChange(@NonNull Rect b) {
		halo = null;
		clip.rewind();
		edge.rewind();
		rimColor = 0;
		float r = Math.min(radius, b.height()), in = .8f * d;
		clip.addRoundRect(b.left, b.top, b.right, b.bottom, new float[]{r, r, r, r, 0, 0, 0, 0}, Path.Direction.CW);
		edge.moveTo(b.left + in, b.bottom);
		edge.lineTo(b.left + in, b.top + r);
		edge.arcTo(b.left + in, b.top + in, b.left + 2 * r - in, b.top + 2 * r - in, 180, 90, false);
		edge.lineTo(b.right - r, b.top + in);
		edge.arcTo(b.right - 2 * r + in, b.top + in, b.right - in, b.top + 2 * r - in, 270, 90, false);
		edge.lineTo(b.right - in, b.bottom);
	}

	private void build(Rect b) {
		halo = null;
		int w = b.width() / SHRINK, h = b.height() / SHRINK;
		if ((w < 4) || (h < 4)) return;
		Bitmap m = Bitmap.createBitmap(w, h, Bitmap.Config.ALPHA_8);
		Canvas c = new Canvas(m);
		c.scale(1f / SHRINK, 1f / SHRINK);
		Paint q = new Paint(Paint.ANTI_ALIAS_FLAG);
		q.setColor(0xFF000000);
		for (float[] k : new float[][]{{20, 30, .62f}, {8, 13, .55f}}) { // geniş ve sönük, üstünde dar ve parlak
			q.setMaskFilter(new BlurMaskFilter(k[1], BlurMaskFilter.Blur.NORMAL));
			q.setAlpha(Math.round(255 * k[2]));
			source.halo(c, q, k[0]);
		}
		q.setMaskFilter(null); // alttaki çizgide birden kesilmesin
		q.setStyle(Paint.Style.FILL);
		q.setAlpha(255);
		q.setShader(new LinearGradient(0, b.height() - 14 * d, 0, b.height(), 0xFF000000, 0x59000000, Shader.TileMode.CLAMP));
		q.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));
		c.drawRect(0, 0, b.width(), b.height(), q);
		halo = m;
	}

	@Override
	public void draw(@NonNull Canvas c) {
		unscheduleSelf(tick);
		Rect b = getBounds();
		if (b.isEmpty() || ((power == 0) && (level == 0))) return;
		long now = SystemClock.uptimeMillis();
		float step = Math.min(.1f, (now - last) / 1000f) * 2.2f;
		last = now;
		if (YoldaMotion.still()) level = power;
		else level = (level < power) ? Math.min(power, level + step) : Math.max(power, level - step);
		if (level > 0) {
			int k = source.shape();
			if ((halo == null) || (k != shape)) {
				shape = k;
				build(b);
			}
			boolean breath = (level == power) && (power > .75f) && (color == RED) && YoldaMotion.calm();
			float a = level * (breath ? (.84f + .16f * (float) Math.cos(2 * Math.PI * (now % BREATH) / BREATH)) : 1f);
			if (halo != null) {
				c.save();
				c.clipPath(clip);
				p.setColor(YoldaStyle.alpha(color, a));
				dst.set(b);
				c.drawBitmap(halo, null, dst, p);
				c.restore();
			}
			if (rimColor != color) {
				rimColor = color;
				rim.setShader(new RadialGradient(b.exactCenterX(), b.exactCenterY(), Math.max(1, b.width() * .56f),
						new int[]{color, YoldaStyle.alpha(color, .85f), YoldaStyle.alpha(color, 0f)}, new float[]{0, .62f, 1}, Shader.TileMode.CLAMP));
			}
			rim.setAlpha(Math.round(255 * .75f * a));
			c.drawPath(edge, rim);
			if (breath) scheduleSelf(tick, YoldaMotion.next(now, 80));
		}
		if (level != power) scheduleSelf(tick, YoldaMotion.next(now, 33));
	}

	@Override
	public boolean setVisible(boolean visible, boolean restart) {
		boolean x = super.setVisible(visible, restart);
		if (visible) invalidateSelf();
		else unscheduleSelf(tick);
		return x;
	}

	@Override
	public void setAlpha(int a) {
	}

	@Override
	public void setColorFilter(@Nullable ColorFilter cf) {
	}

	@Override
	public int getOpacity() {
		return PixelFormat.TRANSLUCENT;
	}
}
