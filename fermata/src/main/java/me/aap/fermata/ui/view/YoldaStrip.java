package me.aap.fermata.ui.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.view.Gravity;
import android.view.View;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import me.aap.fermata.ui.fragment.YoldaKokpitPalette;

/**
 * Sayfa sekmeleri: her sekme ayrı kutu değildir; seçilenin altında tek bir ışık vardır ve yeni seçilene uzayıp
 * toplanarak kayar. Sekmeler yeniden kurulsa da ({@link #removeAllViews}) ışık eski yerinden yola çıkar.
 */
public final class YoldaStrip extends LinearLayout {
	private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG), line = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final YoldaOne.Slide at = new YoldaOne.Slide();
	private final float d;
	@Nullable
	private View chosen;
	private int color, shadeH;

	public YoldaStrip(Context ctx) {
		super(ctx);
		d = getResources().getDisplayMetrics().density;
		setOrientation(HORIZONTAL);
		setWillNotDraw(false);
		line.setStyle(Paint.Style.STROKE);
		line.setStrokeWidth(d);
	}

	/** Kaydırılan sekmeler kenarda kesilmesin, solsun; seçilen görünür alana gelsin. */
	public static void soften(HorizontalScrollView hs) {
		hs.setHorizontalFadingEdgeEnabled(true);
		hs.setFadingEdgeLength(YoldaKit.dp(hs.getContext(), 28));
	}

	/** Sekmenin kendisi: ortak camda kutusu yoktur, dikey düzende seçilmeyenler ince camdır. */
	public void tab(TextView v, boolean on, int widthDp) {
		Context c = getContext();
		boolean pane = YoldaPane.wanted(c);
		if (pane) YoldaOne.flat(v, 26);
		else v.setBackground(on ? null : YoldaStyle.glass(c, YoldaStyle.current(c), 999));
		v.setGravity(Gravity.CENTER);
		v.setMaxLines(1);
		YoldaKit.whole(v);
		v.setPadding(Math.round(widthDp * d), 0, Math.round(widthDp * d), 0);
		v.setMinHeight(Math.round(48 * d));
		LayoutParams lp = new LayoutParams(-2, Math.round(48 * d));
		if (getChildCount() > 0) lp.leftMargin = Math.round((pane ? 2 : YoldaStyle.gap(c, 8)) * d);
		addView(v, lp);
		if (on) choose(v);
	}

	/** Seçili sekmenin yazı rengi. */
	public static int ink(Context ctx) {
		return YoldaGlass.primaryInk(ctx, 0xFF0B0E2A);
	}

	public void choose(@Nullable View v) {
		chosen = v;
		color = YoldaGlass.primary(getContext(), 0xF2FFFFFF) | 0xFF000000;
		shadeH = 0;
		at.start();
		invalidate();
		if (v != null) post(this::show);
	}

	private void show() {
		View v = chosen;
		if ((v == null) || (v.getParent() != this) || !(getParent() instanceof HorizontalScrollView hs) || (hs.getWidth() == 0)) return;
		int to = hs.getScrollX(), in = Math.round(36 * d);
		if (v.getRight() + in > to + hs.getWidth()) to = v.getRight() + in - hs.getWidth();
		else if (v.getLeft() - in < to) to = Math.max(0, v.getLeft() - in);
		if (to != hs.getScrollX()) hs.smoothScrollTo(to, 0);
	}

	@Override
	protected void onDraw(@NonNull Canvas c) {
		super.onDraw(c);
		View v = chosen;
		if ((v == null) || (v.getParent() != this) || (v.getWidth() == 0)) return;
		boolean more = at.step(v.getLeft(), v.getRight());
		float top = v.getTop() + 2 * d, bottom = v.getBottom() - 2 * d, q = (bottom - top) / 2;
		if (shadeH != v.getHeight()) {
			shadeH = v.getHeight();
			p.setShader(new LinearGradient(0, top, 0, bottom, YoldaKokpitPalette.blend(color, 0xFFFFFFFF, .2f), color, Shader.TileMode.CLAMP));
			line.setColor(YoldaStyle.alpha(YoldaKokpitPalette.blend(color, 0xFFFFFFFF, .6f), .8f));
		}
		c.drawRoundRect(at.l, top, at.r, bottom, q, q, p);
		c.drawRoundRect(at.l + d / 2, top + d / 2, at.r - d / 2, bottom - d / 2, q, q, line);
		if (more) postInvalidateOnAnimation();
	}
}
