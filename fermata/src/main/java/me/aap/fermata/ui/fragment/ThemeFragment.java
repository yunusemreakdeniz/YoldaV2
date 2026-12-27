package me.aap.fermata.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import me.aap.fermata.R;
import me.aap.fermata.ui.view.YoldaThemePicker;

/** Temalar sayfası; içeriği {@link YoldaThemePicker}. */
public class ThemeFragment extends MainActivityFragment {
	private YoldaThemePicker picker;

	@Override
	public int getFragmentId() {
		return R.id.yolda_theme_fragment;
	}

	@Override
	public CharSequence getTitle() {
		return "Temalar";
	}

	@Override
	public me.aap.utils.ui.view.ToolBarView.Mediator getToolBarMediator() {
		return YoldaFullScreen.instance;
	}

	@Override
	public me.aap.utils.ui.view.FloatingButton.Mediator getFloatingButtonMediator() {
		return YoldaNoFab.instance;
	}

	@Nullable
	@Override
	public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
		return picker = new YoldaThemePicker(requireContext());
	}

	@Override
	public void onViewCreated(@NonNull View view, @Nullable Bundle state) {
		ViewGroup.LayoutParams lp = view.getLayoutParams();
		if (lp == null) return;
		lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
		lp.height = ViewGroup.LayoutParams.MATCH_PARENT;
		view.setLayoutParams(lp);
	}

	@Override
	public void onHiddenChanged(boolean hidden) {
		super.onHiddenChanged(hidden);
		if (!hidden && (picker != null)) picker.render();
	}
}
