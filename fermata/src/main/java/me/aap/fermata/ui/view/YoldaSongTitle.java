package me.aap.fermata.ui.view;

import android.content.Context;
import android.graphics.Typeface;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.text.TextUtils;
import android.util.TypedValue;
import android.widget.TextView;

/**
 * Çalanın adı: tek satıra sığacak kadar küçülür (en çok %30); izin verilmişse o da yetmeyince {@link #fit} satırına
 * iner. Hiçbiri yetmezse sonuna "…" gelir; ad sözcük arasında sessizce bitmez ("Never Gonna").
 */
public final class YoldaSongTitle extends TextView {
	private float base;
	private int lines = 1, at = -1;

	public YoldaSongTitle(Context ctx, CharSequence s, float px, int color) {
		super(ctx);
		setTypeface(Typeface.DEFAULT_BOLD);
		setTextColor(color);
		setTextSize(TypedValue.COMPLEX_UNIT_PX, px);
		base = px;
		setMaxLines(1);
		setEllipsize(TextUtils.TruncateAt.END);
		setText(s);
	}

	/** Özgün boy ve en küçük boyda tek satıra sığmayınca inebileceği satır sayısı. */
	public void fit(float sp, int lines) {
		float px = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sp, getResources().getDisplayMetrics());
		if ((px == base) && (lines == this.lines)) return;
		base = px;
		this.lines = lines;
		at = -1;
		requestLayout();
	}

	/** Boyu değiştirmeden satır sınırı. */
	public void wrap(int lines) {
		this.lines = lines;
		at = -1;
		requestLayout();
	}

	@Override
	protected void onTextChanged(CharSequence s, int start, int before, int after) {
		super.onTextChanged(s, start, before, after);
		at = -1;
		requestLayout(); // boyu aynı kalan yazıda Android yeniden ölçmüyor
	}

	/** {@code s} bu boyda {@code n} satıra, sözcük bölünmeden sığıyor mu. */
	private static boolean fits(TextPaint p, CharSequence s, int room, int n) {
		if (n == 1) return p.measureText(s, 0, s.length()) <= room;
		for (String w : s.toString().split("\\s+")) if (p.measureText(w) > room) return false;
		return StaticLayout.Builder.obtain(s, 0, s.length(), p, room).setAlignment(Layout.Alignment.ALIGN_NORMAL).build().getLineCount() <= n;
	}

	@Override
	protected void onMeasure(int ws, int hs) {
		int room = MeasureSpec.getSize(ws) - getTotalPaddingLeft() - getTotalPaddingRight();
		CharSequence s = getText();
		if ((MeasureSpec.getMode(ws) != MeasureSpec.UNSPECIFIED) && (room > 0) && (room != at) && (s.length() > 0)) {
			at = room;
			TextPaint p = new TextPaint(getPaint());
			float step = Math.max(.5f, base / 40), size = base;
			int n = 1;
			p.setTextSize(size);
			while (!fits(p, s, room - 1, 1) && (size > base * .7f)) p.setTextSize(size -= step);
			if ((lines > 1) && !fits(p, s, room - 1, 1)) {
				n = lines;
				p.setTextSize(size = base * .8f);
				while (!fits(p, s, room - 1, n) && (size > base * .56f)) p.setTextSize(size -= step);
			}
			if (Math.abs(getTextSize() - size) > .01f) setTextSize(TypedValue.COMPLEX_UNIT_PX, size);
			if (getMaxLines() != n) setMaxLines(n);
		}
		super.onMeasure(ws, hs);
	}
}
