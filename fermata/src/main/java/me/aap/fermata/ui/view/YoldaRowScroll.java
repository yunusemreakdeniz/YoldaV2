package me.aap.fermata.ui.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import java.util.ArrayList;
import java.util.List;

/**
 * Satırları yarım göstermeyen kaydırma: en üstteyken alta sığmayan satırın ucu çizilmez, devamı olduğunu küçük bir ok söyler;
 * kaydırmaya başlayınca satır yumuşakça belirir ve alttaki solma geri gelir. Satırların kendisine dokunulmaz, yalnız çizim kırpılır.
 */
public class YoldaRowScroll extends ScrollView {
	private final float d = getResources().getDisplayMetrics().density;
	private final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
	/** Gizlenen uçlar: {sol, üst, sağ}; alt kenar görünen alanın sonu. */
	private final List<int[]> ends = new ArrayList<>();
	private boolean whole = true;

	public YoldaRowScroll(Context ctx) {
		super(ctx);
		setVerticalFadingEdgeEnabled(true);
		setFadingEdgeLength(Math.round(18 * d));
		setVerticalScrollBarEnabled(false);
		ink.setStyle(Paint.Style.STROKE);
		ink.setStrokeCap(Paint.Cap.ROUND);
		ink.setStrokeWidth(2 * d);
	}

	/** Yarım satır gizlensin mi; altı ekranın kenarına dek inen telefon sayfalarında gerekmez. */
	protected void setWhole(boolean on) {
		whole = on;
	}

	/** {@code top}..{@code bottom} satırı {@code height} yüksekliğinde okunmayacak kadar mı görünüyor: {@code enough}'tan az ve beşte dördünden az. */
	static boolean sliver(int top, int bottom, int height, int enough) {
		int seen = height - top;
		return (bottom > height) && (seen > 0) && (seen < enough) && (seen * 5 < (bottom - top) * 4);
	}

	/** Alt kenarda kalan uçlar; uzun kutuların ve yan yana sütunların içine de bakılır. */
	private void find(ViewGroup g, int x, int y, boolean first) {
		boolean down = (g instanceof LinearLayout l) && (l.getOrientation() == LinearLayout.VERTICAL);
		for (int i = 0; i < g.getChildCount(); i++) {
			View v = g.getChildAt(i);
			if (v.getVisibility() != VISIBLE) continue;
			int top = y + v.getTop(), bottom = y + v.getBottom();
			if (bottom > getHeight()) {
				if (top >= getHeight()) continue;
				if (sliver(top, bottom, getHeight(), Math.round(48 * d))) {
					if (!first) ends.add(new int[]{x + v.getLeft(), top, x + v.getRight()});
				} else if ((v instanceof LinearLayout b) && (v.getHeight() > 120 * d)) find(b, x + v.getLeft(), top, first);
			}
			if (down) first = false; // sayfanın ilk satırı hep görünür
		}
	}

	@Override
	protected void onLayout(boolean changed, int l, int t, int r, int b) {
		super.onLayout(changed, l, t, r, b);
		ends.clear();
		if (whole && (getHeight() > 0) && (getChildAt(0) instanceof ViewGroup g)) find(g, g.getLeft(), g.getTop(), true);
	}

	private float moved() {
		return Math.min(1, Math.max(0, getScrollY()) / (24 * d));
	}

	@Override
	protected float getBottomFadingEdgeStrength() {
		float s = super.getBottomFadingEdgeStrength();
		return ends.isEmpty() ? s : (s * moved()); // son tam satırın altı solmasın
	}

	@Override
	protected void dispatchDraw(Canvas c) {
		float m = ends.isEmpty() ? 1 : moved();
		if (m >= 1) {
			super.dispatchDraw(c);
			return;
		}
		int low = getScrollY() + getHeight();
		int s = c.save();
		for (int[] e : ends) c.clipOutRect(e[0], e[1], e[2], low);
		super.dispatchDraw(c);
		c.restoreToCount(s);
		if (m > 0) for (int[] e : ends) {
			s = c.saveLayerAlpha(e[0], e[1], e[2], low, Math.round(255 * m));
			c.clipRect(e[0], e[1], e[2], low);
			super.dispatchDraw(c);
			c.restoreToCount(s);
		}
	}

	@Override
	public void draw(Canvas c) {
		super.draw(c);
		float a = ends.isEmpty() ? 0 : (1 - moved());
		if (a <= 0) return;
		int gap = getHeight();
		for (int[] e : ends) gap = Math.min(gap, getHeight() - e[1]);
		boolean mid = gap >= 11 * d; // boşluk darsa ok yazının üstüne değil sağ kenara
		float x = mid ? (getWidth() / 2f) : (getWidth() - 11 * d), y = getScrollY() + getHeight() - (mid ? (gap / 2f) : (8 * d));
		ink.setColor(0xFFFFFFFF);
		ink.setAlpha(Math.round(0xB3 * a));
		c.drawLine(x - 6 * d, y - 3 * d, x, y + 3 * d, ink);
		c.drawLine(x, y + 3 * d, x + 6 * d, y - 3 * d, ink);
	}

	@Override
	public boolean onInterceptTouchEvent(MotionEvent e) {
		boolean own = super.onInterceptTouchEvent(e);
		if ((e.getActionMasked() != MotionEvent.ACTION_DOWN) || (getScrollY() > 0)) return own;
		for (int[] q : ends) if ((e.getX() >= q[0]) && (e.getX() < q[2]) && (e.getY() >= q[1])) return true; // görünmeyen satıra basılmasın; kaydırma çalışır
		return own;
	}

	/** Gizlenen satır ucu sayısı (testler). */
	public int hiddenForTest() {
		return (getScrollY() > 0) ? 0 : ends.size();
	}
}
