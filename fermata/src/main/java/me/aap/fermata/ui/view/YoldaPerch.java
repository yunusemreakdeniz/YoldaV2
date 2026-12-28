package me.aap.fermata.ui.view;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.Keep;
import androidx.annotation.Nullable;

/**
 * Oynayan görüntünün iki yeri: YouTube sayfası ve ana sayfadaki küçük ekran. Görünüm birinden ötekine <b>pencereden
 * ayrılmadan</b> geçer. removeView / addView ile taşınınca web görünümü pencereden bir an kopuyor, tarayıcı motoru
 * videoyu "artık görünmüyor" diye durduruyordu ve telefonda bir daha oynamıyordu (kullanıcı 28 Ara).
 */
@Keep
public class YoldaPerch extends FrameLayout {
	/**
	 * YouTube'un oynatıcısı alanı bundan küçükse videoyu kendisi durduruyor ve her saniye yeniden durduruyor (gerçek sayfada
	 * ölçüldü, 28 Ara: 440×210 ve 300×240'ta duruyor, 440×240'ta sürüyor). Pay bırakıldı.
	 */
	private static final int MIN_W = 640, MIN_H = 330;
	/** Küçük ekran: içindeki görüntü en az {@link #MIN_W}×{@link #MIN_H} dp yerleşir, alana küçültülerek çizilir. */
	private boolean mini;
	public YoldaPerch(Context ctx) {
		super(ctx);
	}

	public YoldaPerch(Context ctx, @Nullable AttributeSet attrs) {
		super(ctx, attrs);
	}

	/** Ana sayfadaki küçük ekran. */
	public static YoldaPerch mini(Context ctx) {
		YoldaPerch p = new YoldaPerch(ctx);
		p.mini = true;
		return p;
	}

	/** {@code w×h} dp'lik alana görüntü kaç kat büyük yerleşir (1: olduğu gibi). */
	public static float zoom(float w, float h) {
		return ((w <= 0) || (h <= 0)) ? 1f : Math.max(1f, Math.max(MIN_W / w, MIN_H / h));
	}

	@Override
	protected void onMeasure(int ws, int hs) {
		super.onMeasure(ws, hs);
		if (!mini || (getChildCount() < 2)) return;
		float d = getResources().getDisplayMetrics().density, k = zoom(getMeasuredWidth() / d, getMeasuredHeight() / d);
		getChildAt(0).measure(MeasureSpec.makeMeasureSpec(Math.round(getMeasuredWidth() * k), MeasureSpec.EXACTLY),
				MeasureSpec.makeMeasureSpec(Math.round(getMeasuredHeight() * k), MeasureSpec.EXACTLY));
	}

	@Override
	protected void onLayout(boolean changed, int l, int t, int r, int b) {
		super.onLayout(changed, l, t, r, b);
		if (!mini || (getChildCount() < 2)) return;
		View v = getChildAt(0);
		int w = v.getMeasuredWidth(), h = v.getMeasuredHeight();
		if ((w == 0) || (h == 0)) return;
		v.layout(0, 0, w, h);
		v.setPivotX(0);
		v.setPivotY(0);
		v.setScaleX((r - l) / (float) w);
		v.setScaleY((b - t) / (float) h);
	}

	/** Küçük ekrandan çıkan görüntü eski ölçüsüne döner. */
	private static void unshrink(View v) {
		v.setScaleX(1f);
		v.setScaleY(1f);
		v.resetPivot();
	}

	/**
	 * {@code v}'yi {@code to} içine koyar.
	 *
	 * @return pencereden hiç ayrılmadan geçtiyse true
	 */
	public static boolean move(View v, ViewGroup to, int index, ViewGroup.LayoutParams lp) {
		int at = Math.max(0, Math.min(index, to.getChildCount()));
		if (!(to instanceof YoldaPerch m) || !m.mini) unshrink(v);
		if ((v.getParent() instanceof YoldaPerch from) && (to instanceof YoldaPerch t) && (from != t) && v.isAttachedToWindow()
				&& from.isAttachedToWindow() && t.isAttachedToWindow() && (from.getRootView() == t.getRootView())) {
			if (from.getFocusedChild() == v) {
				v.clearFocus();
				if (from.getFocusedChild() == v) from.clearChildFocus(v);
			}
			from.detachViewFromParent(v);
			t.attachViewToParent(v, at, lp);
			v.requestLayout();
			from.requestLayout();
			t.requestLayout();
			from.invalidate();
			t.invalidate();
			return true;
		}
		if (v.getParent() instanceof ViewGroup cur) cur.removeView(v);
		to.addView(v, Math.min(at, to.getChildCount()), lp);
		return false;
	}
}
