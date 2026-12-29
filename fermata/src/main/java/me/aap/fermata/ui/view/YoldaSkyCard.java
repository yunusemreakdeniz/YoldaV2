package me.aap.fermata.ui.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import me.aap.fermata.ui.fragment.YoldaKokpitPalette;

/** Hava kartının zemini gökyüzünün kendisi: havaya ve gece / gündüze göre renk, üstünde yumuşak güneş, bulut, ince yağmur. */
public final class YoldaSkyCard extends Drawable {
	private final int scene, top, bottom;
	private final float rad;
	private final boolean moves;
	private final Drawable rim;
	private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG), sp = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Path clip = new Path();
	private final RectF r = new RectF();
	private final long start = SystemClock.uptimeMillis();
	private float s = 4f;
	private long last = start;
	private final Runnable tick = this::invalidateSelf;

	private YoldaSkyCard(Context ctx, int code, boolean night, float rad, boolean moves, float calm) {
		scene = YoldaSky.scene(code, night);
		int[] c = colors(scene, night);
		top = YoldaKokpitPalette.blend(c[0], 0xFF13151C, calm);
		bottom = YoldaKokpitPalette.blend(c[1], 0xFF13151C, calm);
		this.rad = rad;
		this.moves = moves;
		rim = YoldaGlass.rimOnly(ctx, rad);
	}

	/** Kartın zeminini gökyüzü yapar; {@code moves}: yağmur / bulut kımıldar (yalnız büyük kart), {@code calm} 0–1 sadeleştirir. */
	public static void on(View v, int code, boolean night, float radiusDp, boolean moves, float calm) {
		int l = v.getPaddingLeft(), t = v.getPaddingTop(), r = v.getPaddingRight(), b = v.getPaddingBottom();
		v.setBackground(new YoldaSkyCard(v.getContext(), code, night, radiusDp * v.getResources().getDisplayMetrics().density, moves, calm));
		v.setPadding(l, t, r, b);
	}

	/** Gökyüzünün üst ve alt rengi; beyaz yazı her ikisinde de okunur (en az 4:1). */
	static int[] colors(int scene, boolean night) {
		int[] c = switch (scene) {
			case YoldaSky.SUN -> new int[]{0xFF1C5A9E, 0xFF3A79B4};
			case YoldaSky.STARS -> new int[]{0xFF0A1330, 0xFF263160};
			case YoldaSky.CLOUDS -> new int[]{0xFF3C5068, 0xFF5B7086};
			case YoldaSky.FOG -> new int[]{0xFF46535F, 0xFF62707B};
			case YoldaSky.RAIN -> new int[]{0xFF22344A, 0xFF41566C};
			case YoldaSky.SNOW -> new int[]{0xFF41597A, 0xFF5C7590};
			case YoldaSky.STORM -> new int[]{0xFF1A1F30, 0xFF383F56};
			default -> new int[]{0xFF2A4767, 0xFF46647F};
		};
		if (night && (scene != YoldaSky.STARS))
			for (int i = 0; i < 2; i++) c[i] = YoldaKokpitPalette.blend(c[i], 0xFF070B1C, 0.52f);
		return c;
	}

	@Override
	protected void onBoundsChange(@NonNull Rect b) {
		r.set(b);
		clip.reset();
		clip.addRoundRect(r, rad, rad, Path.Direction.CW);
		p.setShader(new LinearGradient(0, b.top, 0, b.bottom, top, bottom, Shader.TileMode.CLAMP));
		rim.setBounds(b);
	}

	@Override
	public void draw(@NonNull Canvas c) {
		Rect b = getBounds();
		if (b.isEmpty()) return;
		long now = SystemClock.uptimeMillis();
		boolean live = moves && YoldaMotion.calm();
		if (live) s += Math.min(0.2f, (now - last) / 1000f);
		last = now;
		int sv = c.save();
		c.clipPath(clip);
		c.drawRoundRect(r, rad, rad, p);
		YoldaSky.draw(c, sp, b, scene, s);
		c.restoreToCount(sv);
		rim.draw(c);
		unscheduleSelf(tick);
		if (live) scheduleSelf(tick, YoldaMotion.next(now, Math.max(50, YoldaSky.frameMs(scene))));
	}

	@Override
	public void getOutline(@NonNull Outline o) {
		o.setRoundRect(getBounds(), rad);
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
