package me.aap.fermata.ui.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.view.View;

import androidx.annotation.NonNull;

/**
 * Ana ekrandaki küçük video penceresinin yuvarlak köşeleri. Video ayrı bir yüzeyde (SurfaceView) çizildiği için
 * kırpılamıyor, köşeleri keskin kalıyordu: bu katman videonun üstünde yalnız dört köşeyi, arkadaki uygulama
 * zeminiyle (aynı konumdan) boyar; video yuvarlak köşeli görünür. İsteğe bağlı ince çerçeve çizer.
 */
public final class YoldaVideoCorners extends View {
	private final float radius;
	private final Paint stroke;
	private final Path path = new Path();
	private final RectF rect = new RectF();
	private final int[] self = new int[2], host = new int[2];

	public YoldaVideoCorners(Context ctx, float radiusPx, int strokeColor) {
		super(ctx);
		radius = radiusPx;
		setWillNotDraw(false);
		setClickable(false);
		setFocusable(false);
		setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
		if ((strokeColor >>> 24) != 0) {
			stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
			stroke.setStyle(Paint.Style.STROKE);
			stroke.setStrokeWidth(Math.max(1f, ctx.getResources().getDisplayMetrics().density));
			stroke.setColor(strokeColor);
		} else {
			stroke = null;
		}
	}

	@Override
	protected void onDraw(@NonNull Canvas c) {
		int w = getWidth(), h = getHeight();
		if ((w == 0) || (h == 0)) return;
		View main = getRootView().findViewById(me.aap.fermata.R.id.main_activity);
		Drawable bg = (main != null) ? main.getBackground() : null;
		rect.set(0, 0, w, h);
		if (bg != null) {
			path.reset();
			path.setFillType(Path.FillType.EVEN_ODD);
			path.addRect(rect, Path.Direction.CW);
			path.addRoundRect(rect, radius, radius, Path.Direction.CCW);
			getLocationInWindow(self);
			main.getLocationInWindow(host);
			int save = c.save();
			c.clipPath(path);
			c.translate(host[0] - self[0], host[1] - self[1]);
			bg.draw(c); // köşelerde tam arkadaki zemin (hava / mevsim sahnesi dahil)
			c.restoreToCount(save);
		}
		if (stroke != null) {
			float in = stroke.getStrokeWidth() / 2f;
			rect.inset(in, in);
			c.drawRoundRect(rect, radius, radius, stroke);
		}
		if (isShown()) postInvalidateDelayed(YoldaMotion.pause(66)); // zemin yavaşça süzülür: köşeler onunla birlikte
	}
}
