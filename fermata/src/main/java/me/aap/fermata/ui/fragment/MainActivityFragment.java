package me.aap.fermata.ui.fragment;

import android.content.Context;

import androidx.annotation.CallSuper;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.play.core.splitcompat.SplitCompat;

import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.activity.VoiceCommand;
import me.aap.utils.ui.fragment.ActivityFragment;
import me.aap.utils.ui.menu.OverlayMenu;
import me.aap.utils.ui.view.FloatingButton;

/**
 * @author Andrey Pavlenko
 */
public abstract class MainActivityFragment extends ActivityFragment {

	@Override
	public void onAttach(@NonNull Context context) {
		super.onAttach(context);
		SplitCompat.install(context);
	}

	@Nullable
	private java.lang.ref.WeakReference<MainActivityDelegate> lastDelegate;

	/** Sayfa kalktıktan sonra açık kalan alt pencerenin düğmesi buraya gelebilir: çökme yerine son ekran döner. */
	@Override
	public MainActivityDelegate getActivityDelegate() {
		if ((getContext() == null) && (lastDelegate != null)) {
			MainActivityDelegate l = lastDelegate.get();
			if (l != null) return l;
		}
		MainActivityDelegate d = (MainActivityDelegate) super.getActivityDelegate();
		if ((lastDelegate == null) || (lastDelegate.get() != d)) lastDelegate = new java.lang.ref.WeakReference<>(d);
		return d;
	}

	@Override
	public NavBarMediator getNavBarMediator() {
		return getActivityDelegate().getNavBarMediator();
	}

	@Override
	public FloatingButton.Mediator getFloatingButtonMediator() {
		return FloatingButtonMediator.instance;
	}

	@CallSuper
	@Override
	public void onHiddenChanged(boolean hidden) {
		super.onHiddenChanged(hidden);
		if (hidden) discardSelection();
	}

	@Override
	public boolean onBackPressed() {
		discardSelection();
		return super.onBackPressed();
	}

	public void contributeToNavBarMenu(OverlayMenu.Builder builder) {
	}

	public void discardSelection() {
	}

	public boolean isVideoModeSupported() {
		return false;
	}

	public boolean isVoiceCommandsSupported() {
		return false;
	}

	public boolean startVoiceAssistant() {
		return false;
	}

	public void voiceCommand(VoiceCommand cmd) {
	}
}
