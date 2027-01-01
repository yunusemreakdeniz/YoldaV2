package me.aap.fermata.ui.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ScrollView;

/**
 * Satırları yarım göstermeyen kaydırma: en üstteyken alta sığmayan satır hiç çizilmez, devamı olduğunu küçük bir ok söyler;
 * kaydırmaya başlayınca satır yumuşakça belirir ve alttaki solma geri gelir.
 */
public class YoldaRowScroll extends ScrollView {
	private final float d = getResources().getDisplayMetrics().density;
	private final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
	private View cut;
	private float gap;

	public YoldaRowScroll(Context ctx) {
		super(ctx);
		setVerticalFadingEdgeEnabled(true);
		setFadingEdgeLength(Math.round(18 * d));
		setVerticalScrollBarEnabled(false);
		ink.setStyle(Paint.Style.STROKE);
		ink.setStrokeCap(Paint.Cap.ROUND);
		ink.setStrokeJoin(Paint.Join.ROUND);
		ink.setStrokeWidth(2 * d);
	}

	/** {@code height} boyundaki alanın sonunda yarım kalan satırın sırası; yoksa ya da okunacak kadarı ({@code enough}) görünüyorsa -1. */
	static int cutRow(int[] top, int[] bottom, int height, int enough) {
		for (int i = 0; i < top.length; i++) {
			if (bottom[i] <= height) continue;
			return ((top[i] < height) && (height - top[i] < enough)) ? i : -1;
		}
		return -1;
	}

	private float moved() {
		return Math.min(1, Math.max(0, getScrollY()) / (24 * d));
	}

	@Override
	protected void onLayout(boolean changed, int l, int t, int r, int b) {
		super.onLayout(changed, l, t, r, b);
		if (cut != null) {
			cut.setAlpha(1);
			cut.setVisibility(VISIBLE);
			cut = null;
		}
		if (!(getChildAt(0) instanceof ViewGroup g)) return;
		int n = 0, h = getHeight() - getPaddingTop() - getPaddingBottom();
		View[] rows = new View[g.getChildCount()];
		for (int i = 0; i < rows.length; i++) if (g.getChildAt(i).getVisibility() == VISIBLE) rows[n++] = g.getChildAt(i);
		int[] top = new int[n], bottom = new int[n];
		for (int i = 0; i < n; i++) {
			top[i] = rows[i].getTop();
			bottom[i] = rows[i].getBottom();
		}
		int i = cutRow(top, bottom, h, Math.round(48 * d));
		if (i > 0) { // ilk satır her zaman görünür
			cut = rows[i];
			gap = h - bottom[i - 1];
		}
		reveal();
	}

	@Override
	protected void onScrollChanged(int l, int t, int ol, int ot) {
		super.onScrollChanged(l, t, ol, ot);
		reveal();
	}

	private void reveal() {
		if (cut == null) return;
		float m = moved();
		cut.setAlpha(m);
		cut.setVisibility((m > 0) ? VISIBLE : INVISIBLE); // görünmeyen satıra yanlışlıkla dokunulmasın
	}

	@Override
	protected float getBottomFadingEdgeStrength() {
		float s = super.getBottomFadingEdgeStrength();
		return (cut == null) ? s : (s * moved()); // son tam satırın altı solmasın
	}

	@Override
	public void draw(Canvas c) {
		super.draw(c);
		float a = (cut == null) ? 0 : (1 - moved());
		if (a <= 0) return;
		boolean mid = gap >= 13 * d;
		float x = mid ? (getWidth() / 2f) : (getWidth() - 11 * d), y = getScrollY() + getHeight() - (mid ? (gap / 2) : (8 * d));
		ink.setColor(0xFFFFFFFF);
		ink.setAlpha(Math.round(0xB3 * a));
		c.drawLine(x - 6 * d, y - 3 * d, x, y + 3 * d, ink);
		c.drawLine(x, y + 3 * d, x + 6 * d, y - 3 * d, ink);
	}

	/** Alt kenarda yarım çizilen satırın ne kadarının göründüğü (px); yoksa 0 (testler). */
	public int slicedForTest() {
		if ((getScrollY() > 0) || !(getChildAt(0) instanceof ViewGroup g)) return 0;
		for (int i = 1; i < g.getChildCount(); i++) {
			View v = g.getChildAt(i);
			int seen = getHeight() - v.getTop();
			if ((v.getVisibility() == VISIBLE) && (v.getBottom() > getHeight()) && (seen > 0) && (seen < 48 * d)) return seen;
		}
		return 0;
	}
}
