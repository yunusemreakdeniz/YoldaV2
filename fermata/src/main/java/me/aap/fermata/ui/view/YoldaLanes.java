package me.aap.fermata.ui.view;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.List;

import me.aap.fermata.ui.fragment.YoldaRoute;

/** Kavşaktaki şeritler, soldan sağa: gidilecek olanlar parlak, ötekiler soluk. */
@SuppressLint("ViewConstructor")
public final class YoldaLanes extends View {
	private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG), fill = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Path path = new Path();
	private final RectF rf = new RectF();
	private final int accent;
	private final float d = getResources().getDisplayMetrics().density;
	private List<Integer> lanes = new ArrayList<>();

	public YoldaLanes(Context ctx, int accent) {
		super(ctx);
		this.accent = accent;
		line.setStyle(Paint.Style.STROKE);
		line.setStrokeCap(Paint.Cap.ROUND);
		line.setStrokeJoin(Paint.Join.ROUND);
	}

	public void set(List<Integer> l) {
		if (l.equals(lanes)) return;
		lanes = l;
		StringBuilder b = new StringBuilder();
		for (int i = 0; i < l.size(); i++) if ((l.get(i) & YoldaRoute.LANE_GO) != 0) b.append((b.length() > 0) ? " ve " : "").append(i + 1).append('.');
		setContentDescription(l.size() + " şeritten soldan " + b + " şerit");
		invalidate();
	}

	@Override
	protected void onDraw(@NonNull Canvas c) {
		int n = lanes.size();
		if (n == 0) return;
		float h = getHeight(), gap = 4 * d, w = Math.min(38 * d, (getWidth() - gap * (n - 1)) / n), u = Math.min(w, h) / 24f;
		for (int i = 0; i < n; i++) {
			int v = lanes.get(i);
			boolean go = (v & YoldaRoute.LANE_GO) != 0;
			float x = i * (w + gap);
			rf.set(x, 0, x + w, h);
			fill.setColor(go ? YoldaStyle.alpha(accent, .30f) : 0x14FFFFFF);
			c.drawRoundRect(rf, 9 * d, 9 * d, fill);
			c.save();
			c.translate(x + w / 2 - 12 * u, h / 2 - 12 * u);
			c.scale(u, u);
			line.setColor(go ? 0xFFFFFFFF : 0x73FFFFFF);
			line.setStrokeWidth(go ? 2.6f : 2.2f);
			if ((v & YoldaRoute.LANE_THROUGH) != 0) arrow(c, 0);
			if ((v & YoldaRoute.LANE_SLIGHT_LEFT) != 0) arrow(c, -40);
			if ((v & YoldaRoute.LANE_SLIGHT_RIGHT) != 0) arrow(c, 40);
			if ((v & YoldaRoute.LANE_LEFT) != 0) arrow(c, -90);
			if ((v & YoldaRoute.LANE_RIGHT) != 0) arrow(c, 90);
			if ((v & YoldaRoute.LANE_UTURN) != 0) arrow(c, -180);
			c.restore();
		}
	}

	/** Alttan gelip {@code angle} yönüne ayrılan ok (24 birimlik kutuda). */
	private void arrow(Canvas c, int angle) {
		path.rewind();
		path.moveTo(12, 20.5f);
		float ex, ey;
		if (angle == 0) {
			ex = 12;
			ey = 4;
			path.lineTo(ex, ey);
		} else if (angle == -180) {
			ex = 5;
			ey = 15;
			path.lineTo(12, 9);
			path.cubicTo(12, 3.5f, 5, 3.5f, 5, 9);
			path.lineTo(ex, ey);
		} else {
			boolean sharp = Math.abs(angle) >= 90;
			int s = (angle < 0) ? -1 : 1;
			ex = 12 + s * (sharp ? 8 : 6.5f);
			ey = sharp ? 9 : 5.5f;
			path.lineTo(12, sharp ? 13 : 14.5f);
			path.quadTo(12, sharp ? 9 : 11, sharp ? (12 + s * 4) : (12 + s * 2.6f), sharp ? 9 : 9.4f);
			path.lineTo(ex, ey);
		}
		double a = Math.toRadians(angle), l = 4.2;
		for (int k = -1; k <= 1; k += 2) {
			double t = a + Math.PI + k * .72;
			path.moveTo(ex, ey);
			path.lineTo((float) (ex + Math.sin(t) * l), (float) (ey - Math.cos(t) * l));
		}
		c.drawPath(path, line);
	}
}
