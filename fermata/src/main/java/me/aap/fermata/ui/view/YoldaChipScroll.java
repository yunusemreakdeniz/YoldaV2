package me.aap.fermata.ui.view;

import android.content.Context;
import android.view.MotionEvent;
import android.widget.HorizontalScrollView;

/**
 * Kart içindeki yatay kısayol şeridi: kaydırılabildiği sürece desteye (dış yatay liste) dokunuşu
 * kaptırmaz; şeridin sonuna gelince deste kaymaya devam eder.
 */
public final class YoldaChipScroll extends HorizontalScrollView {
	private float downX;

	public YoldaChipScroll(Context ctx) {
		super(ctx);
	}

	@Override
	public boolean dispatchTouchEvent(MotionEvent e) {
		switch (e.getActionMasked()) {
			case MotionEvent.ACTION_DOWN -> {
				downX = e.getX();
				if (canScrollHorizontally(1) || canScrollHorizontally(-1))
					getParent().requestDisallowInterceptTouchEvent(true);
			}
			case MotionEvent.ACTION_MOVE -> {
				float dx = e.getX() - downX;
				boolean can = (dx < 0) ? canScrollHorizontally(1) : canScrollHorizontally(-1);
				getParent().requestDisallowInterceptTouchEvent(can);
			}
			default -> {
			}
		}
		return super.dispatchTouchEvent(e);
	}
}
