package me.aap.fermata.addon.web.yt;

import static android.view.ViewGroup.LayoutParams.MATCH_PARENT;

import android.content.Context;
import android.util.AttributeSet;
import android.view.SurfaceView;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import me.aap.fermata.ui.view.VideoInfoView;
import me.aap.fermata.ui.view.VideoView;

/**
 * @author Andrey Pavlenko
 */
public class YoutubeVideoView extends VideoView {

	public YoutubeVideoView(Context context, AttributeSet attrs) {
		super(context, attrs);
	}

	@Override
	protected void init(Context context) {
		addView(new FrameLayout(context), new FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT));
		addInfoView(context);
	}

	/**
	 * Tam ekran video buradadır. Ana sayfaya geçerken gizlenen sayfa videoya "görünmüyorsun" diyor, YouTube onu
	 * durduruyordu; sayfanın kendisi gibi ({@link YoutubeWebView#onVisibilityChanged}) hep görünür sayılır.
	 */
	@Override
	protected void dispatchVisibilityChanged(@NonNull android.view.View changedView, int visibility) {
		super.dispatchVisibilityChanged(changedView, android.view.View.VISIBLE);
	}

	@Override
	public void dispatchWindowVisibilityChanged(int visibility) {
		super.dispatchWindowVisibilityChanged(android.view.View.VISIBLE);
	}

	@NonNull
	@Override
	public VideoInfoView getVideoInfoView() {
		return (VideoInfoView) getChildAt(1);
	}

	@Nullable
	@Override
	public SurfaceView getSubtitleSurface() {
		return null;
	}
}
