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
	public YoldaPerch(Context ctx) {
		super(ctx);
	}

	public YoldaPerch(Context ctx, @Nullable AttributeSet attrs) {
		super(ctx, attrs);
	}

	/**
	 * {@code v}'yi {@code to} içine koyar.
	 *
	 * @return pencereden hiç ayrılmadan geçtiyse true
	 */
	public static boolean move(View v, ViewGroup to, int index, ViewGroup.LayoutParams lp) {
		int at = Math.max(0, Math.min(index, to.getChildCount()));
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
