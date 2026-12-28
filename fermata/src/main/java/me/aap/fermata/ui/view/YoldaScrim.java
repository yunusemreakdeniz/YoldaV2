package me.aap.fermata.ui.view;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Kutusuz yazının arkasında kenarı görünmeyen yumuşak karartı: resmin parlak yerlerinde (yolun ışıkları, güneş)
 * ince yazı da okunur, ayrı bir kutu gibi durmaz.
 */
public final class YoldaScrim extends Drawable {
	private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final int color;

	public YoldaScrim(int color) {
		this.color = color;
	}

	@Override
	protected void onBoundsChange(@NonNull Rect b) {
		if (b.isEmpty()) {
			p.setShader(null);
			return;
		}
		// ortası koyu, her yana eriyen elips: köşesi ve kenarı yoktur (dikdörtgen karartı yazının arkasında kutu gibi duruyordu)
		android.graphics.RadialGradient g = new android.graphics.RadialGradient(0, 0, 1, new int[]{color, YoldaStyle.alpha(color, (color >>> 24) / 255f * .6f), color & 0xFFFFFF},
				new float[]{0f, .55f, 1f}, Shader.TileMode.CLAMP);
		android.graphics.Matrix m = new android.graphics.Matrix();
		m.setScale(b.width() * .42f, // solda da kenarı görünmeden biter
				 b.height() * .5f);
		m.postTranslate(b.left + b.width() * .42f, b.exactCenterY());
		g.setLocalMatrix(m);
		p.setShader(g);
	}

	@Override
	public void draw(@NonNull Canvas c) {
		if (p.getShader() != null) c.drawRect(getBounds(), p);
	}

	@Override
	public void setAlpha(int alpha) {
		p.setAlpha(alpha);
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
