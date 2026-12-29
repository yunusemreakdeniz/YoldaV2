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
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.os.SystemClock;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import me.aap.fermata.ui.fragment.YoldaKokpitPalette;

/**
 * Kartın bütün zeminini dolduran albüm kapağı: çok yavaş süzülür, altında yazıların okunması için kapağın koyu tonunda
 * örtü vardır. Kapak yokken kartın bugünkü zemini görünür; şarkı değişince eskisi yenisine karışır.
 */
public final class YoldaCover extends LayerDrawable {
	/** Örtü: büyük kart (yazılar altta), geniş oynatıcı (Pano), alçak satır / kutu (yazılar her yerde). */
	public static final int HERO = 0, PANO = 1, ROW = 2;
	private final Face face;

	private YoldaCover(Drawable base, Face face) {
		super(new Drawable[]{base, face});
		this.face = face;
	}

	/** Görünümün bugünkü zeminini alıp üstüne kapak katmanı koyar. */
	public static YoldaCover on(View v, float radiusDp, int kind) {
		Drawable base = v.getBackground();
		if (base == null) base = new android.graphics.drawable.ColorDrawable(0);
		else v.setBackground(null); // eski zemin görünümden ayrılsın (çağrı zinciri yeni katmana bağlanır)
		Context ctx = v.getContext();
		float d = v.getResources().getDisplayMetrics().density;
		YoldaCover c = new YoldaCover(base, new Face(kind, radiusDp * d, d, YoldaGlass.rimOnly(ctx, radiusDp * d)));
		int l = v.getPaddingLeft(), t = v.getPaddingTop(), r = v.getPaddingRight(), b = v.getPaddingBottom();
		v.setBackground(c);
		v.setPadding(l, t, r, b);
		return c;
	}

	/** Yazıların başladığı yer (0 üst – 1 alt): örtü orada koyulaşmış olur. */
	public YoldaCover textFrom(float f) {
		face.textFrom = f;
		return this;
	}

	/** Kapak kımıldasın mı (küçük kutularda gerek yok). */
	public YoldaCover still() {
		face.still = true;
		return this;
	}

	public void set(@Nullable YoldaArt.Art a) {
		face.set(a);
		invalidateSelf();
	}

	public boolean shown() {
		return face.cur != null;
	}

	@Override
	public void draw(@NonNull Canvas c) {
		if (!face.solid()) getDrawable(0).draw(c);
		face.draw(c);
	}

	@Override
	public void getOutline(@NonNull Outline o) {
		getDrawable(0).getOutline(o);
	}

	/** Yazının altına konacak koyu ton: beyaz kapakta bile yazı okunur. */
	static int shade(int c) {
		return YoldaGlass.deep(YoldaKokpitPalette.blend(c | 0xFF000000, 0xFF0B0A10, 0.55f));
	}

	/** Kapağın kendisi. */
	private static final class Face extends Drawable {
		private static final int FADE = 700;
		private final int kind;
		private final float rad, d;
		private final Drawable rim;
		private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG), sp = new Paint(Paint.ANTI_ALIAS_FLAG);
		private final RectF r = new RectF();
		private final Matrix m = new Matrix();
		private YoldaArt.Art cur, old;
		private Shader curSh, oldSh, curScrim, oldScrim;
		private long swapAt, last;
		private float s, textFrom = 0.5f;
		private boolean still;
		private final Runnable tick = this::invalidateSelf;

		Face(int kind, float rad, float d, Drawable rim) {
			this.kind = kind;
			this.rad = rad;
			this.d = d;
			this.rim = rim;
		}

		void set(@Nullable YoldaArt.Art a) {
			if (java.util.Objects.equals(a, cur)) return;
			old = cur;
			oldSh = curSh;
			oldScrim = curScrim;
			cur = a;
			curSh = (a == null) ? null : new BitmapShader(a.bmp(), Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
			curScrim = null;
			swapAt = SystemClock.uptimeMillis();
		}

		private float fade(long now) {
			return YoldaMotion.motionOn() ? Math.min(1f, (now - swapAt) / (float) FADE) : 1f;
		}

		boolean solid() {
			return (cur != null) && ((old != null) || (fade(SystemClock.uptimeMillis()) >= 1f));
		}

		@Override
		protected void onBoundsChange(@NonNull Rect b) {
			curScrim = oldScrim = null;
			rim.setBounds(b);
		}

		private Shader scrim(YoldaArt.Art a) {
			Rect b = getBounds();
			int k = shade(a.c2());
			if (kind == ROW) // yazı ve düğmeler bütün satırda: baştan sona koyu, sağda kapak biraz daha açık
				return new LinearGradient(b.left, 0, b.right, 0, YoldaStyle.alpha(k, 0.80f), YoldaStyle.alpha(k, 0.72f), Shader.TileMode.CLAMP);
			float f = Math.max(0.12f, Math.min(0.85f, textFrom));
			return new LinearGradient(0, b.top, 0, b.bottom, new int[]{YoldaStyle.alpha(k, 0.42f), YoldaStyle.alpha(k, 0.16f),
					YoldaStyle.alpha(k, 0.80f), YoldaStyle.alpha(k, 0.94f)}, new float[]{0f, f * 0.55f, f, 1f}, Shader.TileMode.CLAMP);
		}

		private void art(Canvas c, YoldaArt.Art a, Shader sh, Shader scr, float alpha) {
			Rect b = getBounds();
			Bitmap bm = a.bmp();
			float w = b.width(), h = b.height();
			// taşma payı içinde süzülür: kenarı hiç görünmez
			float k = Math.max(w / bm.getWidth(), h / bm.getHeight()) * (1.10f + 0.03f * (float) Math.sin(s * 0.13));
			float ox = (bm.getWidth() * k - w) / 2f, oy = (bm.getHeight() * k - h) / 2f;
			float dx = Math.min(ox, w * 0.035f) * (float) Math.sin(s * 0.10), dy = Math.min(oy, h * 0.035f) * (float) Math.cos(s * 0.08);
			m.setScale(k, k);
			m.postTranslate(b.left - ox + dx, b.top - oy + dy);
			sh.setLocalMatrix(m);
			p.setShader(sh);
			p.setAlpha(Math.round(255 * alpha));
			c.drawRoundRect(r, rad, rad, p);
			sp.setShader(scr);
			sp.setAlpha(Math.round(255 * alpha));
			c.drawRoundRect(r, rad, rad, sp);
		}

		@Override
		public void draw(@NonNull Canvas c) {
			if ((cur == null) && (old == null)) return;
			Rect b = getBounds();
			if (b.isEmpty()) return;
			long now = SystemClock.uptimeMillis();
			float f = fade(now);
			if (f >= 1f) {
				old = null;
				oldSh = oldScrim = null;
				if (cur == null) return;
			}
			boolean live = !still && YoldaMotion.music();
			if (live) s += Math.min(0.2f, (now - last) / 1000f);
			last = now;
			r.set(b);
			if (old != null) {
				if (oldScrim == null) oldScrim = scrim(old);
				art(c, old, oldSh, oldScrim, (cur == null) ? (1f - f) : 1f);
			}
			if (cur != null) {
				if (curScrim == null) curScrim = scrim(cur);
				art(c, cur, curSh, curScrim, f);
				rim.draw(c);
			}
			unscheduleSelf(tick);
			if (f < 1f) scheduleSelf(tick, YoldaMotion.next(now, 33));
			else if (live) scheduleSelf(tick, YoldaMotion.next(now, 66)); // çok yavaş süzülme: ~15 kare yeter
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
}
