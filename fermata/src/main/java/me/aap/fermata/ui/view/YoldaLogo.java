package me.aap.fermata.ui.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Cam Y logosu seçili temanın renkleriyle (kullanıcı isteği 27 Ara): açılış ekranı ve Hakkında aynı renkleri buradan
 * alır. "Gece" asıl mavi logodur. Çizim, simgedeki (yolda_fg / yolda_bg) 108 birimlik çizimin aynısı.
 */
public final class YoldaLogo extends Drawable {
	/**
	 * @param right öndeki (açık) kolun camı, yukarıdan aşağı 3 renk
	 * @param left  arkadaki (renkli) kolun camı
	 * @param glow  açılışta logonun arkasındaki ışık, {@code base}: açılışın zemini
	 */
	public record Colors(int[] right, int[] left, int[] waves, int glow, int base, int name, int light) {
	}

	private static final Colors BRAND = new Colors(new int[]{0xFAFFFFFF, 0xE6E6EFFF, 0xD8A9C2FF},
			new int[]{0xF07FE3FF, 0xE04FA8FF, 0xD03F6FF5}, new int[]{0x1C58C7FF, 0x264D7CFF, 0x1E7FE3FF},
			0xFF23366B, 0xFF0A0D1C, 0xFFFFFFFF, 0xFF4FC0FF);

	private final Colors k;
	private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG), arm = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Path left = new Path(), right = new Path(), leftEdge = new Path(), rightEdge = new Path();

	public YoldaLogo(Colors k) {
		this.k = k;
		arm.setStyle(Paint.Style.STROKE);
		arm.setStrokeCap(Paint.Cap.ROUND);
		arm.setStrokeJoin(Paint.Join.ROUND);
		left.moveTo(36.4f, 35f);
		left.cubicTo(36.4f, 48.6f, 54f, 48.6f, 54f, 62.4f);
		left.lineTo(54f, 74.4f);
		right.moveTo(71.6f, 35f);
		right.cubicTo(71.6f, 48.6f, 54f, 48.6f, 54f, 62.4f);
		right.lineTo(54f, 74.4f);
		leftEdge.moveTo(33f, 35.4f);
		leftEdge.cubicTo(33f, 49f, 50.4f, 51f, 50.4f, 62.6f);
		leftEdge.lineTo(50.4f, 73.6f);
		rightEdge.moveTo(68.2f, 35f);
		rightEdge.cubicTo(68.2f, 45.6f, 55.6f, 48.6f, 51.6f, 56f);
	}

	/** Seçili temanın renkleri. */
	public static Colors colors(Context ctx) {
		if (YoldaMetal.on(ctx)) {
			YoldaMetal.Tone t = YoldaMetal.tone(ctx);
			return metal(t.hi() | 0xFF000000, t.m() | 0xFF000000, t.lo() | 0xFF000000);
		}
		YoldaStyle.Theme t = YoldaStyle.current(ctx);
		return "Gece".equals(t.name) ? BRAND : theme(t.accent, t.blobs[0], t.blobs[1], t.base);
	}

	/** Android'in kendi açılış simgesinin renkleri (theme.xml: Metal'de gümüş, değilse mavi). */
	static Colors system(Context ctx) {
		if (!YoldaMetal.on(ctx)) return BRAND;
		YoldaMetal.Tone t = YoldaMetal.TONES[1];
		return metal(t.hi(), t.m(), t.lo());
	}

	static Colors metal(int hi, int m, int lo) {
		int base = 0xFF120E12;
		return new Colors(new int[]{alpha(Color.WHITE, 0xFA), alpha(mix(hi, Color.WHITE, 0.4f), 0xE6), alpha(mix(hi, m, 0.6f), 0xD8)},
				new int[]{alpha(mix(hi, m, 0.6f), 0xF0), alpha(m, 0xE0), alpha(lo, 0xD0)},
				new int[]{alpha(hi, 0x12), alpha(m, 0x22), alpha(m, 0x2A)}, mix(base, m, 0.24f), base, mix(hi, Color.WHITE, 0.6f), m);
	}

	/** {@code a}: vurgu; {@code b1}, {@code b2}: temanın ışıkları (sakin temalarda koyu: aydınlatılır). */
	static Colors theme(int a, int b1, int b2, int base) {
		a |= 0xFF000000;
		base |= 0xFF000000;
		int m = lift(b1, a), lo = lift(b2, a);
		return new Colors(new int[]{alpha(Color.WHITE, 0xFA), alpha(mix(a, Color.WHITE, 0.72f), 0xE6), alpha(mix(a, Color.WHITE, 0.28f), 0xD8)},
				new int[]{alpha(mix(m, a, 0.55f), 0xF0), alpha(m, 0xE0), alpha(mix(lo, m, 0.35f), 0xD0)},
				new int[]{alpha(a, 0x16), alpha(m, 0x22), alpha(lo, 0x22)}, mix(base, m, 0.26f), mix(base, 0xFF000000, 0.15f), mix(a, Color.WHITE, 0.75f), m);
	}

	/** Koyu ışık, camda görünsün diye vurguya yaklaştırılır. */
	static int lift(int c, int accent) {
		c |= 0xFF000000;
		int max = Math.max(c >> 16 & 0xFF, Math.max(c >> 8 & 0xFF, c & 0xFF));
		return (max >= 0x90) ? c : mix(c, mix(accent, 0xFF000000, 0.25f), Math.min(.75f, (0xC0 - max) / 190f));
	}

	private static int alpha(int c, int a) {
		return (c & 0xFFFFFF) | (a << 24);
	}

	private static int mix(int a, int b, float f) {
		int r = 0;
		for (int s = 0; s <= 24; s += 8) r |= Math.round((a >>> s & 0xFF) * (1 - f) + (b >>> s & 0xFF) * f) << s;
		return r;
	}

	@Override
	public void draw(@NonNull Canvas c) {
		android.graphics.Rect r = getBounds();
		if (r.isEmpty()) return;
		c.save();
		// simgenin görünen orta bölümü (108'in 72'si) bütün alanı doldurur
		float s = Math.min(r.width(), r.height()) / 72f;
		c.translate(r.exactCenterX() - 54 * s, r.exactCenterY() - 54 * s);
		c.scale(s, s);
		c.clipRect(18, 18, 90, 90);
		fill.setShader(new LinearGradient(10, 0, 98, 108, mix(k.glow(), 0xFFFFFFFF, .06f), k.base(), Shader.TileMode.CLAMP));
		c.drawRect(0, 0, 108, 108, fill);
		fill.setShader(new RadialGradient(54, 104, 80, alpha(k.light(), 0x8C), alpha(k.light(), 0), Shader.TileMode.CLAMP));
		c.drawRect(0, 0, 108, 108, fill);
		float[] at = {0, .5f, 1};
		LinearGradient edge = new LinearGradient(54, 30, 54, 76, new int[]{0xD0FFFFFF, 0x50FFFFFF, 0x10FFFFFF}, at, Shader.TileMode.CLAMP);
		line(c, left, 12.2f, new LinearGradient(36, 30, 54, 80, k.left(), at, Shader.TileMode.CLAMP));
		line(c, leftEdge, 1, edge);
		line(c, right, 12.2f, new LinearGradient(72, 30, 54, 80, k.right(), at, Shader.TileMode.CLAMP));
		line(c, rightEdge, 1, edge);
		c.restore();
	}

	private void line(Canvas c, Path p, float w, Shader s) {
		arm.setStrokeWidth(w);
		arm.setShader(s);
		c.drawPath(p, arm);
	}

	@Override
	public void setAlpha(int alpha) {
	}

	@Override
	public void setColorFilter(@Nullable ColorFilter f) {
	}

	@Override
	public int getOpacity() {
		return PixelFormat.TRANSLUCENT;
	}
}
