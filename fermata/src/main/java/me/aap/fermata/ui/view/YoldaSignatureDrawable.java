package me.aap.fermata.ui.view;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import me.aap.fermata.R;

/** Kartın sağ alt köşesine çizilen imza (kartın önünde; yerleşimi ve dokunuşu etkilemez). */
public final class YoldaSignatureDrawable extends android.graphics.drawable.Drawable {
	private final android.text.TextPaint p = new android.text.TextPaint(android.graphics.Paint.ANTI_ALIAS_FLAG);
	private final int pad;

	public YoldaSignatureDrawable(Context ctx, int pad) {
		this.pad = pad;
		try {
			p.setTypeface(androidx.core.content.res.ResourcesCompat.getFont(ctx, R.font.yolda_signature));
		} catch (Throwable ignore) {
		}
		p.setColor(YoldaStyle.TEXT_2);
		float d = ctx.getResources().getDisplayMetrics().density;
		p.setShadowLayer(3 * d, 0, d, 0x40000000);
		p.setTextAlign(android.graphics.Paint.Align.RIGHT);
	}

	/** Verilen ölçüdeki kartta imzanın sağ kenardan kapladığı en (boşluğu dahil). */
	public int widthFor(int width, int height) {
		p.setTextSize(size(width, height));
		return Math.round(p.measureText("Akdeniz")) + pad;
	}

	private static float size(int width, int height) {
		return Math.max(Math.min(height * 0.24f, width * 0.16f), 14f * 2); // kart ölçüsüne göre, okunur; dar kartta yazıya yer kalsın
	}

	@Override
	public void draw(@NonNull android.graphics.Canvas c) {
		android.graphics.Rect b = getBounds();
		if (b.isEmpty()) return;
		p.setTextSize(size(b.width(), b.height()));
		float w = p.measureText("Akdeniz");
		float x = b.right - pad, y = b.bottom - pad - p.descent();
		int save = c.save();
		c.rotate(-6f, x - w / 2f, y);
		c.drawText("Akdeniz", x, y, p);
		c.restoreToCount(save);
	}

	@Override
	public void setAlpha(int a) {
		p.setAlpha(a);
	}

	@Override
	public void setColorFilter(@Nullable android.graphics.ColorFilter cf) {
		p.setColorFilter(cf);
	}

	@Override
	public int getOpacity() {
		return android.graphics.PixelFormat.TRANSLUCENT;
	}
}
