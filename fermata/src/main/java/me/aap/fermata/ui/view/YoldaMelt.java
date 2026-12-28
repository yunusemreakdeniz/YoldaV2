package me.aap.fermata.ui.view;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Tek Cam oynatıcısının kutusuz kapağı (kullanıcı onayı 28 Ara): solda net durur, sağa doğru manzarada erir; altı ilerleme
 * çizgisi okunsun diye koyulaşır. Resim ve ölçü değişince bir kez hazırlanır, her karede yalnız hazır resim çizilir.
 */
public final class YoldaMelt extends Drawable {
	/** Kapağın eni: oynatıcı eninin payı ve boyunun katı (küçük olanı). */
	private static final float WIDE = .70f, TALL = 1.3f;
	private final Paint p = new Paint(Paint.FILTER_BITMAP_FLAG);
	private final float radius;
	@Nullable
	private Bitmap art, baked;
	private int bw, bh;

	public YoldaMelt(Context ctx) {
		radius = YoldaOne.RADIUS * ctx.getResources().getDisplayMetrics().density;
	}

	/** Çalanın kapağı; null: hiçbir şey çizilmez. */
	public void set(@Nullable Bitmap b) {
		if (art == b) return;
		art = b;
		baked = null;
		invalidateSelf();
	}

	public boolean shown() {
		return art != null;
	}

	@Override
	public void draw(@NonNull Canvas c) {
		Rect b = getBounds();
		if ((art == null) || art.isRecycled() || b.isEmpty()) return;
		int w = Math.round(Math.min(b.width() * WIDE, b.height() * TALL)), h = b.height();
		if ((w < 8) || (h < 8)) return;
		if ((baked == null) || (bw != w) || (bh != h)) {
			bw = w;
			bh = h;
			baked = bake(art, w, h, radius);
		}
		c.drawBitmap(baked, b.left, b.top, p);
	}

	/** Kapağı {@code w×h} alana doldurur, köşesini yuvarlar, alttan karartır ve sağa doğru eritir. */
	static Bitmap bake(Bitmap art, int w, int h, float r) {
		Bitmap src = (art.getConfig() == Bitmap.Config.HARDWARE) ? art.copy(Bitmap.Config.ARGB_8888, false) : art;
		Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
		Canvas c = new Canvas(out);
		Path clip = new Path();
		clip.addRoundRect(0, 0, w + r, h, r, r, Path.Direction.CW); // yalnız sol köşeler
		Paint q = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
		float k = Math.max(w / (float) src.getWidth(), h / (float) src.getHeight());
		Matrix m = new Matrix();
		m.setScale(k, k);
		m.postTranslate((w - src.getWidth() * k) / 2, (h - src.getHeight() * k) * .3f); // yüzler ve başlık çoğunlukla üstte
		android.graphics.BitmapShader sh = new android.graphics.BitmapShader(src, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
		sh.setLocalMatrix(m);
		q.setShader(sh);
		c.drawPath(clip, q);
		Paint g = new Paint();
		g.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_ATOP));
		g.setShader(new LinearGradient(0, h * .40f, 0, h, new int[]{0x000A0608, 0xB00A0608, 0xD90A0608}, new float[]{0, .6f, 1}, Shader.TileMode.CLAMP));
		c.drawRect(0, 0, w, h, g);
		// yazının başladığı yerde kapak artık koyu ve soluk: beyaz kapakta da ad okunur
		g.setShader(new LinearGradient(w * .30f, 0, w, 0, new int[]{0x000A0608, 0x4D0A0608, 0x990A0608, 0xB30A0608}, new float[]{0, .28f, .56f, 1}, Shader.TileMode.CLAMP));
		c.drawRect(0, 0, w, h, g);
		g.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));
		g.setShader(new LinearGradient(0, 0, w, 0, new int[]{0xFF000000, 0xFF000000, 0xE0000000, 0x8C000000, 0x33000000, 0}, new float[]{0, .28f, .42f, .62f, .82f, .98f}, Shader.TileMode.CLAMP));
		c.drawRect(0, 0, w, h, g);
		g.setShader(new LinearGradient(0, h * .84f, 0, h, 0xFF000000, 0, Shader.TileMode.CLAMP)); // altta da kutu kenarı kalmaz
		c.drawRect(0, 0, w, h, g);
		return out;
	}

	@Override
	public void setAlpha(int a) {
		if (p.getAlpha() == a) return;
		p.setAlpha(a);
		invalidateSelf();
	}

	@Override
	public void setColorFilter(@Nullable ColorFilter f) {
		p.setColorFilter(f);
	}

	@Override
	public int getOpacity() {
		return PixelFormat.TRANSLUCENT;
	}
}
