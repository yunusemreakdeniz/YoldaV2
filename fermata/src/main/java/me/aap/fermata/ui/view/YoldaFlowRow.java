package me.aap.fermata.ui.view;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

/** Çipleri satıra sığdığı kadar dizer, sığmayanı alt satıra geçirir. */
public final class YoldaFlowRow extends ViewGroup {
	private final int gap;

	public YoldaFlowRow(Context ctx, int gap) {
		super(ctx);
		this.gap = gap;
	}

	@Override
	protected void onMeasure(int ws, int hs) {
		int max = (MeasureSpec.getMode(ws) == MeasureSpec.UNSPECIFIED) ? Integer.MAX_VALUE : MeasureSpec.getSize(ws);
		int x = 0, y = 0, lh = 0, used = 0;
		for (int i = 0; i < getChildCount(); i++) {
			View c = getChildAt(i);
			if (c.getVisibility() == GONE) continue;
			ViewGroup.LayoutParams p = c.getLayoutParams();
			int cws = (p.width > 0) ? MeasureSpec.makeMeasureSpec(Math.min(p.width, max), MeasureSpec.EXACTLY)
					: MeasureSpec.makeMeasureSpec(max, MeasureSpec.AT_MOST);
			int chs = (p.height > 0) ? MeasureSpec.makeMeasureSpec(p.height, MeasureSpec.EXACTLY)
					: MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED);
			c.measure(cws, chs);
			int cw = c.getMeasuredWidth(), ch = c.getMeasuredHeight();
			if ((x > 0) && (x + cw > max)) {
				y += lh + gap;
				x = lh = 0;
			}
			used = Math.max(used, x + cw);
			x += cw + gap;
			lh = Math.max(lh, ch);
		}
		setMeasuredDimension(resolveSize(used, ws), resolveSize(y + lh, hs));
	}

	@Override
	protected void onLayout(boolean changed, int l, int t, int r, int b) {
		int max = r - l, x = 0, y = 0, lh = 0;
		for (int i = 0; i < getChildCount(); i++) {
			View c = getChildAt(i);
			if (c.getVisibility() == GONE) continue;
			int cw = c.getMeasuredWidth(), ch = c.getMeasuredHeight();
			if ((x > 0) && (x + cw > max)) {
				y += lh + gap;
				x = lh = 0;
			}
			c.layout(x, y, x + cw, y + ch);
			x += cw + gap;
			lh = Math.max(lh, ch);
		}
	}
}
