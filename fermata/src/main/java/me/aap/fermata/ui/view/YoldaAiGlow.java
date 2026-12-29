package me.aap.fermata.ui.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.SweepGradient;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

/**
 * Merhaba Yolda düğmelerinin kenarında dönen ışıltı (yapay zekâ arama çubuklarındaki gibi): temanın iki rengi,
 * aralarında boşluk, kenarda yavaşça döner; içe doğru belli belirsiz bir ışık nefes alır. Sesli asistan
 * dinlerken bütün düğmelerde hızlanır ve belirginleşir. Görünümün ön planı (foreground) olarak takılır;
 * düğmenin kendi zemini ve yazıları değişmez.
 */
public final class YoldaAiGlow extends Drawable {
	private static final List<WeakReference<YoldaAiGlow>> all = new ArrayList<>();
	private static final List<WeakReference<Runnable>> listeners = new ArrayList<>();
	private static boolean listening;
	private static long listeningSince;

	private final Paint crisp = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Paint soft = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Matrix m = new Matrix();
	private final RectF r = new RectF();
	private final float density;
	private final float insetPx;
	private int c1, c2;
	private SweepGradient shader;
	private float cx = -1, cy = -1;
	private final Runnable tick = this::invalidateSelf;
	private int alert;

	/** @param insetDp halkanın görünümün kenarından içeri uzaklığı (ör. yuvarlak düğmenin hale payı). */
	public YoldaAiGlow(Context ctx, float insetDp) {
		density = ctx.getResources().getDisplayMetrics().density;
		insetPx = insetDp * density;
		crisp.setStyle(Paint.Style.STROKE);
		soft.setStyle(Paint.Style.STROKE);
		setTheme(ctx);
		synchronized (all) {
			for (int i = all.size() - 1; i >= 0; i--) if (all.get(i).get() == null) all.remove(i);
			all.add(new WeakReference<>(this));
		}
	}

	/** Görünüme takar (ön plan); aynı görünüme ikinci kez takılmaz, yalnız renkleri tazelenir. */
	public static YoldaAiGlow attach(View v, float insetDp) {
		if (v.getForeground() instanceof YoldaAiGlow g) {
			g.setTheme(v.getContext());
			return g;
		}
		YoldaAiGlow g = new YoldaAiGlow(v.getContext(), insetDp);
		v.setForeground(g);
		return g;
	}

	/**
	 * Radar yakın / hız aşımı: halka dönmeyi bırakır, uyarı renginde düz çizgi olur (0: uyarı yok).
	 * Dinlerken ışıltı yine görünür.
	 */
	public void setAlert(int color) {
		if (alert == color) return;
		alert = color;
		invalidateSelf();
	}

	/** Temanın renkleri (tema değişince çağrılır). */
	public void setTheme(Context ctx) {
		int[] p = YoldaMetal.on(ctx) ? new int[]{YoldaMetal.tone(ctx).hi(), YoldaMetal.tone(ctx).lo()} : colors(YoldaStyle.current(ctx));
		if ((p[0] == c1) && (p[1] == c2) && (shader != null)) return;
		c1 = p[0];
		c2 = p[1];
		shader = null;
		invalidateSelf();
	}

	/**
	 * Işıltının iki rengi: temanın ışıklarından ve vurgusundan en canlı ikisi, koyu zeminde görünsün diye
	 * açılmış. Gri temalarda (Asil, Grafit…) vurgu rengi ve onun açığı.
	 */
	public static int[] colors(YoldaStyle.Theme t) {
		int[] src = {t.blobs[0], t.blobs[1], t.blobs[2], t.accent};
		int best = -1, second = -1;
		float bs = -1, ss = -1;
		float[] hsv = new float[3];
		for (int i = 0; i < src.length; i++) {
			Color.colorToHSV(src[i] | 0xFF000000, hsv);
			float s = hsv[1] * hsv[2];
			if (s > bs) {
				second = best;
				ss = bs;
				best = i;
				bs = s;
			} else if (s > ss) {
				second = i;
				ss = s;
			}
		}
		int a = src[best], b = (second >= 0) ? src[second] : src[best];
		if (bs < 0.12f) { // renksiz tema: vurgu ve beyaza yakın tonu
			a = t.accent;
			b = 0xFFFFFFFF;
		} else if (ss < 0.12f) {
			b = t.accent;
		}
		return new int[]{lift(a), lift(b)};
	}

	private static int lift(int c) {
		float[] h = new float[3];
		Color.colorToHSV(c | 0xFF000000, h);
		h[2] = Math.max(h[2], 0.85f);
		h[1] = Math.min(h[1], 0.85f);
		return Color.HSVToColor(h);
	}

	/** Sesli asistan dinliyor mu: bütün ışıltılar hızlanır, düğmeler "Dinliyorum…" der. */
	public static void setListening(boolean on) {
		if (on) listeningSince = SystemClock.uptimeMillis();
		if (listening == on) return;
		listening = on;
		synchronized (all) {
			for (int i = all.size() - 1; i >= 0; i--) {
				YoldaAiGlow g = all.get(i).get();
				if (g == null) all.remove(i);
				else g.invalidateSelf();
			}
		}
		List<Runnable> ls = new ArrayList<>();
		synchronized (listeners) {
			for (int i = listeners.size() - 1; i >= 0; i--) {
				Runnable r = listeners.get(i).get();
				if (r == null) listeners.remove(i);
				else ls.add(r);
			}
		}
		for (Runnable r : ls) {
			try {
				r.run();
			} catch (Throwable ignore) {
			}
		}
	}

	public static boolean isListening() {
		// güvenlik: kapanış kaçırılırsa düğmeler "Dinliyorum…"da takılı kalmasın (en uzun dinleme ~1 dk)
		if (listening && (SystemClock.uptimeMillis() - listeningSince > 90_000)) setListening(false);
		return listening;
	}

	/**
	 * Dinleme durumu değişince çağrılır. Zayıf tutulur: çağıran nesne Runnable'ı kendi alanında saklamalı.
	 */
	public static void addListener(Runnable r) {
		synchronized (listeners) {
			listeners.add(new WeakReference<>(r));
		}
	}

	private static boolean motionOn() {
		return android.animation.ValueAnimator.areAnimatorsEnabled();
	}

	@Override
	public void draw(@NonNull Canvas c) {
		android.graphics.Rect b = getBounds();
		float w = b.width(), h = b.height();
		if ((w <= 0) || (h <= 0)) return;
		boolean on = isListening();
		if ((alert != 0) && !on) { // uyarı: dönen ışık yok, kenar uyarı renginde (zeminin kendi çizgisi de aynı renkte)
			unscheduleSelf(tick);
			return;
		}
		float x0 = b.left + insetPx, y0 = b.top + insetPx, x1 = b.right - insetPx, y1 = b.bottom - insetPx;
		float mx = (x0 + x1) / 2f, my = (y0 + y1) / 2f;
		if ((shader == null) || (mx != cx) || (my != cy)) {
			cx = mx;
			cy = my;
			int t1 = c1 & 0x00FFFFFF, t2 = c2 & 0x00FFFFFF;
			shader = new SweepGradient(mx, my, new int[]{c1, t1, c2, t2, c1}, new float[]{0f, 0.28f, 0.5f, 0.72f, 1f});
			crisp.setShader(shader);
			soft.setShader(shader);
		}
		long now = SystemClock.uptimeMillis();
		float period = on ? 2400f : 8000f;
		boolean moving = motionOn();
		float angle = moving ? ((now % (long) period) / period) * 360f : 30f;
		m.setRotate(angle, mx, my);
		shader.setLocalMatrix(m);
		float rad = Math.min(x1 - x0, y1 - y0) / 2f;
		// içe doğru yumuşak ışık: iki geniş, soluk çizgi; beklerken yavaşça nefes alır
		float breath = moving ? (0.5f + 0.5f * (float) Math.sin(now / (on ? 190.0 : 640.0))) : 0.5f;
		float base = on ? 0.42f : 0.22f;
		float amp = on ? 0.16f : 0.12f;
		float sa = base + amp * breath;
		float[] widths = {(on ? 10f : 8f) * density, (on ? 5f : 4f) * density};
		float[] alphas = {sa * 0.45f, sa};
		for (int i = 0; i < 2; i++) {
			soft.setStrokeWidth(widths[i]);
			soft.setAlpha(Math.round(255 * Math.min(1f, alphas[i])));
			float in = widths[i] / 2f;
			r.set(x0 + in, y0 + in, x1 - in, y1 - in);
			float rr = Math.max(0f, rad - in);
			c.drawRoundRect(r, rr, rr, soft);
		}
		// kenar: ince, net halka
		float sw = (on ? 2f : 1.5f) * density;
		crisp.setStrokeWidth(sw);
		crisp.setAlpha(on ? 255 : 217);
		r.set(x0 + sw / 2f, y0 + sw / 2f, x1 - sw / 2f, y1 - sw / 2f);
		float cr = Math.max(0f, rad - sw / 2f);
		c.drawRoundRect(r, cr, cr, crisp);
		if (moving && isVisible()) {
			unscheduleSelf(tick);
			scheduleSelf(tick, YoldaMotion.next(now, on ? 28 : 60)); // beklerken seyrek ve manzarayla aynı karede: pil dostu
		}
	}

	@Override
	public boolean setVisible(boolean visible, boolean restart) {
		boolean changed = super.setVisible(visible, restart);
		if (!visible) unscheduleSelf(tick);
		else invalidateSelf();
		return changed;
	}

	@Override
	public void setAlpha(int alpha) {
	}

	@Override
	public void setColorFilter(@Nullable ColorFilter colorFilter) {
	}

	@Override
	public int getOpacity() {
		return PixelFormat.TRANSLUCENT;
	}

	/** Dinlerken düğmenin sağındaki küçük ses çubukları (beyaz, 4 çubuk). */
	public static final class Bars extends View {
		private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
		private final long start = SystemClock.uptimeMillis();

		public Bars(Context ctx) {
			super(ctx);
			p.setColor(0xF2FFFFFF);
			p.setStrokeCap(Paint.Cap.ROUND);
		}

		@Override
		protected void onDraw(@NonNull Canvas c) {
			float w = getWidth(), h = getHeight();
			if (w <= 0) return;
			int n = 4;
			float step = w / n;
			p.setStrokeWidth(Math.min(step * 0.45f, 3f * getResources().getDisplayMetrics().density));
			float t = (SystemClock.uptimeMillis() - start) / 1000f;
			for (int i = 0; i < n; i++) {
				float f = motionOn() ? (0.35f + 0.65f * (float) Math.abs(Math.sin(t * 3.5 + i * 0.9))) : 0.6f;
				float half = Math.max(step * 0.2f, h * f / 2f);
				float x = step * (i + 0.5f);
				c.drawLine(x, h / 2f - half, x, h / 2f + half, p);
			}
			if (motionOn() && (getVisibility() == VISIBLE)) postInvalidateDelayed(40);
		}
	}
}
