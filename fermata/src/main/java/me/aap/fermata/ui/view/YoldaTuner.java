package me.aap.fermata.ui.view;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.SystemClock;
import android.view.View;

import androidx.annotation.NonNull;

/** İnce radyo ayar çizgisi: ibre, istasyonun listedeki yerine yumuşakça kayar. */
@SuppressLint("ViewConstructor")
public final class YoldaTuner extends View {
	private static float lastAt = 0.5f;
	private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final float d, to, from;
	private final int accent, mark;
	private long start;

	public YoldaTuner(Context ctx, float at, int accent) {
		super(ctx);
		d = getResources().getDisplayMetrics().density;
		to = Math.max(0f, Math.min(1f, at));
		from = lastAt;
		lastAt = to;
		this.accent = accent | 0xFF000000;
		mark = YoldaMetal.on(ctx) ? YoldaMetal.tone(ctx).hi() : 0xFFFFFFFF;
		p.setStrokeCap(Paint.Cap.ROUND);
		setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
	}

	@Override
	protected void onDraw(@NonNull Canvas c) {
		float w = getWidth(), h = getHeight(), pad = 6 * d;
		if (w <= 2 * pad) return;
		if (start == 0) start = SystemClock.uptimeMillis();
		float k = YoldaMotion.still() ? 1f : Math.min(1f, (SystemClock.uptimeMillis() - start) / 900f);
		float e = 1f - (1f - k) * (1f - k) * (1f - k), at = from + (to - from) * e;
		int n = Math.max(20, Math.round((w - 2 * pad) / (9 * d)));
		float x = pad + (w - 2 * pad) * at;
		for (int i = 0; i <= n; i++) {
			float tx = pad + (w - 2 * pad) * i / n;
			float near = Math.max(0f, 1f - Math.abs(tx - x) / (46 * d)); // ibrenin çevresi parlar
			p.setStrokeWidth(1.4f * d);
			p.setColor(YoldaStyle.alpha(mark, 0.24f + 0.5f * near));
			c.drawLine(tx, h, tx, h - h * ((i % 5 == 0) ? 0.55f : 0.32f), p);
		}
		p.setStrokeWidth(2.6f * d);
		p.setColor(accent);
		c.drawLine(x, h, x, 2 * d, p);
		if (k < 1f) postInvalidateDelayed(33);
	}
}
