package me.aap.fermata.ui.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import me.aap.fermata.ui.fragment.YoldaKokpitPalette;

/**
 * Uyarıların ve kısa bildirimlerin camı (kullanıcı onayı 28 Ara): koyu buzlu cam. Uyarının rengi camı boyamaz; soldan
 * vuran ışıkta, kenarda ve çevresine düşen parıltıda kalır. Koyuluk temadan gelir, yazı her zeminde okunur.
 */
final class YoldaFrost extends Drawable {
	private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG), glow = new Paint(Paint.ANTI_ALIAS_FLAG), rim = new Paint(Paint.ANTI_ALIAS_FLAG),
			halo = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final RectF r = new RectF();
	private final int base, shine;
	private final float d, radius, light;
	private int tone;
	private boolean fresh;
	private static final float STEP = 1.4f;

	/** @param radiusDp en büyük köşe (alçak camda yarı boy) @param light renkli ışığın gücü (0: yalnız cam) */
	YoldaFrost(Context ctx, int tone, float radiusDp, float light) {
		d = ctx.getResources().getDisplayMetrics().density;
		radius = radiusDp * d;
		this.light = light;
		this.tone = tone;
		base = YoldaGlass.deep(YoldaKokpitPalette.blend(YoldaStyle.current(ctx).base, 0xFF17151A, .35f));
		shine = YoldaGlass.liquid(ctx) ? YoldaGlass.rim(ctx) : 0xFFFFFFFF;
		rim.setStyle(Paint.Style.STROKE);
		rim.setStrokeWidth(1.4f * d);
		halo.setStyle(Paint.Style.STROKE);
		halo.setStrokeWidth(STEP * d * 1.05f); // halkalar üst üste binmez: çizgi görünmesin
	}

	void setTone(int c) {
		if (c == tone) return;
		tone = c;
		fresh = false;
		invalidateSelf();
	}

	@Override
	protected void onBoundsChange(@NonNull Rect b) {
		fresh = false;
	}

	private float round() {
		return Math.min(radius, getBounds().height() / 2f);
	}

	private void shade(Rect b) {
		fresh = true;
		if (light <= 0) // düz cam (arama şeridi): saat kapsülü gibi üstten aydınlık, geniş kutuda siyah levha gibi durmasın
			fill.setShader(new LinearGradient(0, b.top, 0, b.bottom, new int[]{YoldaStyle.alpha(YoldaKokpitPalette.blend(base, 0xFFFFFFFF, .22f), .96f),
					YoldaStyle.alpha(YoldaKokpitPalette.blend(base, 0xFFFFFFFF, .09f), .97f), YoldaStyle.alpha(base, .98f)}, new float[]{0f, .5f, 1f}, Shader.TileMode.CLAMP));
		else fill.setShader(new LinearGradient(b.left, b.top, b.left + b.width() * .35f, b.bottom, new int[]{YoldaStyle.alpha(YoldaKokpitPalette.blend(base, 0xFFFFFFFF, .11f), .975f),
				YoldaStyle.alpha(base, .985f), YoldaStyle.alpha(YoldaKokpitPalette.blend(base, 0xFF000000, .40f), .99f)}, new float[]{0f, .55f, 1f}, Shader.TileMode.CLAMP));
		glow.setShader((light <= 0) ? null : new RadialGradient(b.left, b.exactCenterY(), Math.max(1, b.width() * .62f), new int[]{YoldaStyle.alpha(tone, .34f * light),
				YoldaStyle.alpha(tone, .11f * light), YoldaStyle.alpha(tone, 0f)}, new float[]{0f, .5f, 1f}, Shader.TileMode.CLAMP));
		int side = YoldaKokpitPalette.blend(shine, tone, (light <= 0) ? .15f : .8f);
		rim.setShader(new LinearGradient(0, b.top, 0, b.bottom, new int[]{YoldaStyle.alpha(YoldaKokpitPalette.blend(shine, tone, (light <= 0) ? .12f : .35f), .80f),
				YoldaStyle.alpha(side, .55f), YoldaStyle.alpha(side, .36f)}, new float[]{0f, .3f, 1f}, Shader.TileMode.CLAMP));
	}

	@Override
	public void draw(@NonNull Canvas c) {
		Rect b = getBounds();
		if (b.isEmpty()) return;
		if (!fresh) shade(b);
		float q = round(), in = .7f * d;
		if (light > 0) for (int i = 0; i < 12; i++) { // bulanıklık hesaplamadan, dışa doğru sönen ışık
			float o = (i + .5f) * STEP * d, k = 1 - i / 12f;
			halo.setColor(YoldaStyle.alpha(tone, .24f * light * k * k));
			c.drawRoundRect(b.left - o, b.top - o, b.right + o, b.bottom + o, q + o, q + o, halo);
		}
		r.set(b);
		c.drawRoundRect(r, q, q, fill);
		if (light > 0) c.drawRoundRect(r, q, q, glow);
		r.inset(in, in);
		c.drawRoundRect(r, q - in, q - in, rim);
	}

	@Override
	public void getOutline(@NonNull Outline o) {
		if (!getBounds().isEmpty()) o.setRoundRect(getBounds(), round());
	}

	@Override
	public void setAlpha(int a) {
	}

	@Override
	public void setColorFilter(@Nullable ColorFilter f) {
	}

	@Override
	public int getOpacity() {
		return PixelFormat.TRANSLUCENT;
	}
}
