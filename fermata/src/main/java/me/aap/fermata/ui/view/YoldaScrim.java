package me.aap.fermata.ui.view;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.ComposeShader;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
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
		int none = color & 0xFFFFFF;
		Shader x = new LinearGradient(b.left, 0, b.right, 0, new int[]{none, color, color, none},
				new float[]{0f, .07f, .7f, 1f}, Shader.TileMode.CLAMP);
		Shader y = new LinearGradient(0, b.top, 0, b.bottom, new int[]{0, 0xFF000000, 0xFF000000, 0},
				new float[]{0f, .35f, .75f, 1f}, Shader.TileMode.CLAMP);
		p.setShader(new ComposeShader(x, y, PorterDuff.Mode.DST_IN));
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
