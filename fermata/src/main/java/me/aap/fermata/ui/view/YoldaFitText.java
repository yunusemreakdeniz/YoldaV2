package me.aap.fermata.ui.view;

import android.content.Context;
import android.text.TextPaint;
import android.text.TextUtils;
import android.util.TypedValue;
import android.widget.TextView;

/**
 * Yerine sığan yazı: verilen seçeneklerden (uzundan kısaya) alana tam sığan ilki yazılır; "Videolar, canlı y…" gibi
 * yarım yazı kalmaz. En kısası da sığmıyorsa harfler alt sınıra kadar küçülür. Seçim ölçülürken yapılır, ekranda
 * yazı değişimi görünmez. Son seçenek boşsa, küçülünce de sığmayan yazı hiç yazılmaz.
 */
public final class YoldaFitText extends TextView {
	private final CharSequence[] opts;
	private final float base, min;
	private final int lines;
	private int at = -1;
	/** Yerine göre bulunan boy ve listedeki eşlerine uymak için üst sınırı. */
	private float fit, cap = Float.MAX_VALUE;

	/** {@code min}: harflerin inebileceği en küçük boy (px); {@code lines}: en küçük boyda da sığmazsa satır sayısı. */
	public YoldaFitText(Context ctx, float base, float min, int lines, CharSequence... opts) {
		super(ctx);
		this.opts = opts;
		this.base = base;
		this.min = Math.min(base, min);
		this.lines = lines;
		setTextSize(TypedValue.COMPLEX_UNIT_PX, base);
		setMaxLines(1);
		setEllipsize(TextUtils.TruncateAt.END);
		setText(opts[opts.length - 1]);
	}

	/** Sığan ilk seçenek; hiçbiri sığmıyorsa sonuncusu. */
	static int pick(float[] widths, float room) {
		for (int i = 0; i < widths.length; i++) if ((widths[i] > 0) && (widths[i] <= room)) return i;
		return widths.length - 1;
	}

	private static float width(TextPaint p, CharSequence s, float size) {
		p.setTextSize(size);
		return (float) Math.ceil(p.measureText(s, 0, s.length()));
	}

	/** Aynı listedeki yazılar aynı boyda: hepsi en küçüğünün boyuna iner, özgün boylarının {@code floor} katından aşağı değil. */
	static void even(java.util.List<YoldaFitText> l, float floor) {
		float min = Float.MAX_VALUE;
		for (YoldaFitText t : l) if (t.fit > 0) min = Math.min(min, t.fit);
		if (min == Float.MAX_VALUE) return;
		min = Math.max(min, l.get(0).base * floor);
		for (YoldaFitText t : l) {
			if (t.cap == min) continue;
			t.cap = min; // satır iki ayrı genişlikte ölçülüyor: boy dışarıdan verilince geri dönüyordu, ölçerken uygulanır
			t.at = -1;
			t.requestLayout();
		}
	}

	/** {@code root} altında etiketi {@code tag} olan yazıların boyunu eşitler. */
	public static void even(android.view.View root, Object tag, float floor) {
		java.util.List<YoldaFitText> l = new java.util.ArrayList<>();
		collect(root, tag, l);
		if (l.size() > 1) even(l, floor);
	}

	private static void collect(android.view.View v, Object tag, java.util.List<YoldaFitText> l) {
		if ((v instanceof YoldaFitText t) && tag.equals(t.getTag())) l.add(t);
		else if (v instanceof android.view.ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) collect(g.getChildAt(i), tag, l);
	}

	@Override
	protected void onMeasure(int ws, int hs) {
		int room = MeasureSpec.getSize(ws) - getTotalPaddingLeft() - getTotalPaddingRight();
		if ((MeasureSpec.getMode(ws) != MeasureSpec.UNSPECIFIED) && (room > 0) && (room != at)) {
			at = room;
			TextPaint p = new TextPaint(getPaint());
			p.setTextSize(base);
			float[] w = new float[opts.length];
			for (int i = 0; i < w.length; i++) w[i] = p.measureText(opts[i], 0, opts[i].length());
			int n = pick(w, room - 1);
			if ((n == w.length - 1) && (w[n] == 0)) for (int i = 0; i < n; i++) // boş yazmadan önce küçülterek dene
				if ((w[i] > 0) && (width(p, opts[i], min) <= room - 1)) {
					n = i;
					break;
				}
			float size = (w[n] <= room - 1) ? base : Math.max(min, base * (room - 2) / w[n]);
			// düşük yoğunluklu ekranda harf genişliği tam piksele yuvarlanır: küçülen yazı hesaptan geniş çıkıp yarım kalıyordu
			while ((size < base) && (size > min) && (width(p, opts[n], size) > room - 1)) size = Math.max(min, size - 0.25f);
			boolean fits = (w[n] == 0) || (width(p, opts[n], size) <= room);
			if (!TextUtils.equals(getText(), opts[n])) setText(opts[n]);
			fit = size;
			size = Math.min(size, cap);
			if (getTextSize() != size) setTextSize(TypedValue.COMPLEX_UNIT_PX, size);
			int l = fits ? 1 : lines;
			if (getMaxLines() != l) setMaxLines(l);
		}
		super.onMeasure(ws, hs);
	}
}
