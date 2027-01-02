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
	/** Görünen alanın altında başka satır var / okunacak kadarı görünen bir satır kenarda kesiliyor (solma onun için kalır). */
	private boolean more, soft;
	/** Tam görünen en alttaki satırın alt kenarı. */
	private int last;
	private boolean side = true;
	private float enough = 48;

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
	public void setWhole(boolean on) {
		whole = on;
	}

	/** Altta boşluk yokken ok sağ kenara konsun mu; sağında düğme ya da resim olan sayfalarda konmaz, solma kalır. */
	public void setSide(boolean on) {
		side = on;
	}

	/** Satırın bu kadarı (dp) görünüyorsa yarım sayılmaz; iki, üç satır yazılı listelerde daha büyük. */
	public void setEnough(float dp) {
		enough = dp;
	}

	/** {@code top}..{@code bottom} satırı {@code height} yüksekliğinde yarım mı: {@code enough}'tan azı görünüyor, {@code slack}'ten çoğu kesik. */
	static boolean sliver(int top, int bottom, int height, int enough, int slack) {
		int seen = height - top;
		return (bottom - height > slack) && (seen > 0) && (seen < enough);
	}

	/** Alt kenarda kalan uçlar; uzun kutuların ve yan yana sütunların içine de bakılır. */
	private void find(ViewGroup g, int x, int y, boolean first) {
		boolean down = (g instanceof LinearLayout l) && (l.getOrientation() == LinearLayout.VERTICAL);
		for (int i = 0; i < g.getChildCount(); i++) {
			View v = g.getChildAt(i);
			if (v.getVisibility() != VISIBLE) continue;
			int top = y + v.getTop(), bottom = y + v.getBottom();
			int slack = Math.round(2 * d);
			if (top >= getHeight()) more = true;
			else if (sliver(top, bottom, getHeight(), Math.round(enough * d), slack)) {
				if (first) soft = true;
				else ends.add(new int[]{x + v.getLeft(), top, x + v.getRight()});
			} else if (bottom - getHeight() > slack) {
				if ((v instanceof LinearLayout b) && (v.getHeight() > 120 * d)) find(b, x + v.getLeft(), top, first);
				else soft = true;
			} else last = Math.max(last, bottom);
			if (down) first = false; // sayfanın ilk satırı hep görünür
		}
	}

	@Override
	protected void onLayout(boolean changed, int l, int t, int r, int b) {
		super.onLayout(changed, l, t, r, b);
		ends.clear();
		more = soft = false;
		last = 0;
		if (whole && (getHeight() > 0) && (getChildAt(0) instanceof ViewGroup g)) find(g, g.getLeft(), g.getTop(), true);
	}

	/** Son tam satırın altında oka yetecek boşluk var mı. */
	private boolean room() {
		return getHeight() - last >= 11 * d;
	}

	/** En üstteyken solma yerine ok: alt kenar tam satırda bitiyor ve okun yazıya, düğmeye binmeyeceği yer var. */
	private boolean clean() {
		return !soft && (more || !ends.isEmpty()) && (side || room());
	}

	private float moved() {
		return Math.min(1, Math.max(0, getScrollY()) / (24 * d));
	}

	@Override
	protected float getBottomFadingEdgeStrength() {
		float s = super.getBottomFadingEdgeStrength();
		return clean() ? (s * moved()) : s; // son tam satırın altı solmasın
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
		float a = clean() ? (1 - moved()) : 0;
		if (a <= 0) return;
		int gap = getHeight() - last;
		boolean mid = room(); // boşluk darsa ok yazının üstüne değil sağ kenara
		float x = mid ? (getWidth() / 2f) : (getWidth() - 11 * d), y = getScrollY() + getHeight() - (mid ? Math.min(gap / 2f, 14 * d) : (8 * d));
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
}
