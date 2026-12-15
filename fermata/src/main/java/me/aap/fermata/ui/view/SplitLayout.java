package me.aap.fermata.ui.view;

import android.content.Context;
import android.content.res.Configuration;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.LayoutRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.ConstraintSet;
import androidx.constraintlayout.widget.Guideline;

import me.aap.fermata.R;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.utils.function.DoubleSupplier;
import me.aap.utils.pref.PreferenceStore.Pref;

/**
 * @author Andrey Pavlenko
 */
public abstract class SplitLayout extends ConstraintLayout implements View.OnTouchListener {

	protected SplitLayout(@NonNull Context ctx, @Nullable AttributeSet attrs) {
		super(ctx, attrs);
		var portrait = isPortrait();
		layoutPortrait = portrait;
		inflate(ctx, getLayout(portrait), this);
		getSplitLine().setOnTouchListener(this);
		getSplitHandle().setOnTouchListener(this);
		MainActivityDelegate.getActivityDelegate(ctx)
				.onSuccess(a -> a.getPrefs().getFloatPref(getSplitPercentPref(portrait)));
	}

	@LayoutRes
	protected abstract int getLayout(boolean portrait);

	protected abstract Pref<DoubleSupplier> getSplitPercentPref(boolean portrait);

	/** Kısıtların kurulduğu yön (dikeyde ayraç yatay, yatayda dikey). */
	private boolean layoutPortrait;
	private boolean orientationFixPosted;

	@Override
	protected void onConfigurationChanged(Configuration newConfig) {
		super.onConfigurationChanged(newConfig);
		applyOrientation();
		setSplitPercent(getActivity().getPrefs().getFloatPref(getSplitPercentPref(layoutPortrait)));
	}

	private void applyOrientation() {
		var ctx = getContext();
		var cs = new ConstraintSet();
		var layout = new ConstraintLayout(ctx);
		var portrait = isPortrait();
		var img = portrait ? R.drawable.horizontal_split : R.drawable.vertical_split;
		inflate(ctx, getLayout(portrait), layout);
		cs.clone(layout);
		cs.applyTo(this);
		getSplitHandle().setImageResource(img);
		layoutPortrait = portrait;
	}

	/**
	 * Ekran döndüğünde görünüm o an bağlı değilse (yazı boyutu değişip etkinlik yeniden kurulurken) yön bildirimi
	 * kaçıyordu: kısıtlar dikey kalıyor, kip yatay sanılıp ayraç %100'e konuyor, sayfa alanı 0 yükseklikte kalıyordu
	 * (büyük yazıda boş ana ekran). Ölçerken yön uyuşmazsa kısıtlar yeniden kurulur.
	 */
	@Override
	protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
		if ((layoutPortrait != isPortrait()) && !orientationFixPosted) {
			orientationFixPosted = true;
			post(() -> {
				orientationFixPosted = false;
				if (layoutPortrait == isPortrait()) return;
				applyOrientation();
				onOrientationFixed();
			});
		}
		super.onMeasure(widthMeasureSpec, heightMeasureSpec);
	}

	/** Kısıtlar yeni yöne göre yeniden kurulduktan sonra (alt sınıf kipini yeniden uygular). */
	protected void onOrientationFixed() {
	}

	protected boolean isLayoutPortrait() {
		return layoutPortrait;
	}

	protected Guideline getGuideline() {
		return findViewById(R.id.guideline);
	}

	protected View getSplitLine() {
		return findViewById(R.id.split_line);
	}

	protected AppCompatImageView getSplitHandle() {
		return findViewById(R.id.split_handle);
	}

	@Override
	public boolean onTouch(View v, MotionEvent event) {
		switch (event.getActionMasked()) {
			case MotionEvent.ACTION_DOWN:
				return true;
			case MotionEvent.ACTION_MOVE:
				var portrait = isPortrait();
				var percent = portrait ? event.getRawY() / getRootView().getHeight() :
						event.getRawX() / getRootView().getWidth();
				setSplitPercent(percent);
				getActivity().getPrefs().applyFloatPref(getSplitPercentPref(portrait), percent);
				return true;
			default:
				return false;
		}
	}

	protected boolean isPortrait() {
		return getResources().getConfiguration().orientation == Configuration.ORIENTATION_PORTRAIT;
	}

	protected MainActivityDelegate getActivity() {
		return MainActivityDelegate.get(getContext());
	}

	private void setSplitPercent(float percent) {
		var gl = getGuideline();
		var params = (LayoutParams) gl.getLayoutParams();
		params.guidePercent = Math.max(0.1f, Math.min(0.9f, percent));
		gl.setLayoutParams(params);
	}
}
