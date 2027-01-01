package me.aap.fermata.ui.view;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.View;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * "Şimdi çalıyor"un zemini (kullanıcı isteği 27 Ara): çalan kapağın renkleri ekranı çentiğin altına kadar doldurur, altta
 * sesle kabaran dalgalar akar, kapağın arkası basla ışır. Zemin durağandır; yalnız dalgaların katmanı, yalnız ses
 * çıkarken yeniden çizilir.
 */
@SuppressLint("ViewConstructor")
final class YoldaAura extends FrameLayout {
	private final Ground ground;
	private final Sea sea;
	private final boolean car;
	private int c1, c2;
	private final int base1, base2;

	YoldaAura(Context ctx, YoldaStyle.Theme t, boolean car) {
		super(ctx);
		this.car = car;
		setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
		YoldaMetal.Tone mt = YoldaMetal.on(ctx) ? YoldaMetal.tone(ctx) : null;
		c1 = base1 = (mt != null) ? mt.m() : (t.blobs[0] | 0xFF000000);
		c2 = base2 = (mt != null) ? mt.lo() : (t.blobs[2] | 0xFF000000);
		addView(ground = new Ground(ctx), new LayoutParams(-1, -1));
		addView(sea = new Sea(ctx), new LayoutParams(-1, -1));
	}

	/** Çalanın kapağı; null: logolu yayın ya da kapaksız (temanın renkleri). */
	void set(@Nullable Bitmap b) {
		Bitmap blur = null;
		int a1 = base1, a2 = base2;
		if (b != null) try {
			Bitmap s = (b.getConfig() == Bitmap.Config.ARGB_8888) ? b : b.copy(Bitmap.Config.ARGB_8888, false);
			s = Bitmap.createScaledBitmap(Bitmap.createScaledBitmap(s, 48, 48, true), 12, 12, true);
			int[] px = new int[144];
			s.getPixels(px, 0, 12, 0, 0, 12, 12);
			int[] tn = YoldaArt.tints(px);
			a1 = tn[0];
			a2 = tn[1];
			blur = Bitmap.createScaledBitmap(s, 72, 72, true); // iki kez yumuşar: ucuz bulanıklık
		} catch (Throwable ignore) { // renk okunamazsa tema
		}
		c1 = a1;
		c2 = a2;
		ground.show(blur);
		sea.tone();
	}

	int tint() {
		return c1;
	}

	/** Kapağın yeri (bu görünümün içinde): ışık oradan yayılır. */
	void cover(float cx, float cy, float size) {
		if ((sea.cx == cx) && (sea.cy == cy) && (sea.size == size)) return;
		sea.cx = cx;
		sea.cy = cy;
		sea.size = size;
		sea.halo = null;
		sea.invalidate();
	}

	/** Ses başladı: dalgalar akmaya başlar. */
	void poke() {
		if (!sea.going) sea.invalidate();
	}

	private static int mix(int a, int b, float k) {
		return androidx.core.graphics.ColorUtils.blendARGB(a | 0xFF000000, b | 0xFF000000, k);
	}

	private final class Ground extends View {
		private final Paint p = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.DITHER_FLAG), v = new Paint(Paint.DITHER_FLAG);
		private final Matrix m = new Matrix();
		@Nullable
		private Bitmap now, old;
		private int n1 = c1, n2 = c2, o1 = c1, o2 = c2;
		private long at;
		private Shader veil;
		private int vw, vh;

		Ground(Context c) {
			super(c);
		}

		void show(@Nullable Bitmap b) {
			old = now;
			o1 = n1;
			o2 = n2;
			now = b;
			n1 = c1;
			n2 = c2;
			at = YoldaMotion.motionOn() ? SystemClock.uptimeMillis() : 0;
			invalidate();
		}

		@Override
		protected void onDraw(@NonNull Canvas c) {
			int w = getWidth(), h = getHeight();
			if ((w <= 0) || (h <= 0)) return;
			float k = (at == 0) ? 1 : Math.min(1f, (SystemClock.uptimeMillis() - at) / 450f);
			if (k < 1) paint(c, old, o1, o2, 1, w, h);
			else old = null;
			paint(c, now, n1, n2, k, w, h);
			if ((vw != w) || (vh != h)) {
				vw = w;
				vh = h;
				veil = new LinearGradient(0, 0, 0, h, new int[]{0x8C05060A, 0x7305060A, 0xB805060A, 0xEB05060A}, new float[]{0, .35f, .7f, 1}, Shader.TileMode.CLAMP);
			}
			v.setShader(veil);
			c.drawRect(0, 0, w, h, v);
			if (k < 1) postInvalidateOnAnimation();
		}

		private void paint(Canvas c, @Nullable Bitmap b, int a1, int a2, float al, int w, int h) {
			p.setAlpha(Math.round(255 * al));
			if (b != null) {
				float s = Math.max(w * 1.2f / b.getWidth(), h * 1.2f / b.getHeight());
				m.setScale(s, s);
				m.postTranslate((w - b.getWidth() * s) / 2, (h - b.getHeight() * s) / 2);
				p.setShader(null);
				c.drawBitmap(b, m, p);
				return;
			}
			p.setShader(new LinearGradient(0, 0, w * .7f, h, mix(a1, 0xFF0A0B12, .45f), mix(a2, 0xFF07080D, .65f), Shader.TileMode.CLAMP));
			c.drawRect(0, 0, w, h, p);
		}
	}

	private final class Sea extends View {
		private YoldaWaves waves;
		private final Paint p = new Paint(Paint.DITHER_FLAG);
		private float cx, cy, size;
		@Nullable
		private Shader halo;
		private boolean going;

		Sea(Context c) {
			super(c);
			waves = YoldaWaves.over(new YoldaMetal.Tone("", 0xFFFFFFFF, c1, c2, c2, 0), 1.15f, .80f);
			tone();
		}

		@Override
		public boolean hasOverlappingRendering() {
			return false;
		}

		void tone() {
			waves.tint(new YoldaMetal.Tone("", mix(c1, 0xFFFFFFFF, .65f), mix(c1, 0xFFFFFFFF, .18f), c2, mix(c2, 0xFF000000, .6f), 0xFF000000));
			halo = null;
			invalidate();
		}

		@Override
		protected void onDraw(@NonNull Canvas c) {
			int w = getWidth(), h = getHeight();
			if ((w <= 0) || (h <= 0)) return;
			boolean live = YoldaArt.playing() && YoldaMotion.motionOn();
			going = waves.step(SystemClock.uptimeMillis(), live, false) && YoldaMotion.motionOn();
			if (size > 0) {
				float s = 1 + .10f * waves.swell(), r = size * .98f;
				if (halo == null) halo = new RadialGradient(0, 0, r, new int[]{mix(c1, 0xFFFFFFFF, .12f), c1 & 0xFFFFFF}, new float[]{.35f, 1}, Shader.TileMode.CLAMP);
				p.setShader(halo);
				p.setAlpha(Math.round(255 * (.34f + .30f * waves.swell())));
				c.save();
				c.translate(cx, cy);
				c.scale(s, s);
				c.drawRect(-r, -r, r, r, p); // daire değil: ekran kartı büyük daireyi iki yarımdan kuruyor, ortasında ince dikey çizgi kalıyordu
				c.restore();
			}
			waves.draw(c, w, h, getResources().getDisplayMetrics().density, false);
			if (going && isShown()) postInvalidateDelayed(YoldaMotion.pause(car ? 45 : 28));
		}
	}

	/** Kapağın arkasından çıkan plak: çalarken kayar, durunca içeri girer. Kendi başına kare harcamaz. */
	static final class Vinyl extends View {
		private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
		private int tint = 0xFF888888;

		Vinyl(Context c) {
			super(c);
			setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
		}

		void tint(int c) {
			if (tint == c) return;
			tint = c;
			invalidate();
		}

		@Override
		protected void onDraw(@NonNull Canvas c) {
			float r = Math.min(getWidth(), getHeight()) / 2f, x = getWidth() / 2f, y = getHeight() / 2f;
			if (r <= 0) return;
			p.setStyle(Paint.Style.FILL);
			p.setShader(null);
			p.setColor(0xFF0B0B0E);
			c.drawCircle(x, y, r, p);
			p.setStyle(Paint.Style.STROKE);
			float d = getResources().getDisplayMetrics().density;
			p.setStrokeWidth(Math.max(1, .8f * d));
			for (int i = 0; i < 12; i++) {
				p.setColor((i % 4 == 0) ? 0x33FFFFFF : 0x16FFFFFF);
				c.drawCircle(x, y, r * (.97f - i * .045f), p);
			}
			p.setStyle(Paint.Style.FILL); // oluklardaki ışık: iki dilim
			p.setShader(new android.graphics.SweepGradient(x, y, new int[]{0x00FFFFFF, 0x3DFFFFFF, 0x00FFFFFF, 0x00FFFFFF, 0x24FFFFFF, 0x00FFFFFF, 0x00FFFFFF},
					new float[]{.0f, .07f, .16f, .45f, .56f, .66f, 1f}));
			c.drawCircle(x, y, r * .98f, p);
			p.setShader(null);
			p.setColor(mix(tint, 0xFF000000, .15f));
			c.drawCircle(x, y, r * .36f, p);
			p.setColor(0xFF0B0B0E);
			c.drawCircle(x, y, r * .045f, p);
		}
	}
}
