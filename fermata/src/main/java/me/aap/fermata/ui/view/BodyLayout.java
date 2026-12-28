package me.aap.fermata.ui.view;

import static me.aap.fermata.R.id.subtitles_fragment;
import static me.aap.fermata.ui.activity.MainActivityPrefs.L_SPLIT_PERCENT;
import static me.aap.fermata.ui.activity.MainActivityPrefs.P_SPLIT_PERCENT;
import static me.aap.utils.async.Completed.completedVoid;

import android.content.Context;
import android.content.res.Configuration;
import android.util.AttributeSet;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.Guideline;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import me.aap.fermata.R;
import me.aap.fermata.media.engine.MediaEngine;
import me.aap.fermata.media.engine.SubtitleStreamInfo;
import me.aap.fermata.media.lib.MediaLib;
import me.aap.fermata.media.service.FermataServiceUiBinder;
import me.aap.fermata.media.service.MediaSessionCallback;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.activity.MainActivityListener;
import me.aap.fermata.ui.fragment.MainActivityFragment;
import me.aap.fermata.ui.fragment.SubtitlesFragment;
import me.aap.utils.app.App;
import me.aap.utils.async.FutureSupplier;
import me.aap.utils.async.Promise;
import me.aap.utils.function.DoubleSupplier;
import me.aap.utils.pref.PreferenceStore.Pref;
import me.aap.utils.ui.fragment.ActivityFragment;

/**
 * @author Andrey Pavlenko
 */
public class BodyLayout extends SplitLayout
		implements SwipeRefreshLayout.OnRefreshListener, SwipeRefreshLayout.OnChildScrollUpCallback,
		MainActivityListener, FermataServiceUiBinder.Listener, MediaSessionCallback.Listener {
	private Mode mode;
	private FutureSupplier<?> startingPlayback = completedVoid();

	public BodyLayout(@NonNull Context ctx, @Nullable AttributeSet attrs) {
		super(ctx, attrs);

		SwipeRefreshLayout srl = getSwipeRefresh();
		srl.setId(R.id.swiperefresh);
		srl.setOnRefreshListener(this);
		srl.setOnChildScrollUpCallback(this);
		setMode(Mode.FRAME);

		MainActivityDelegate.getActivityDelegate(ctx).onSuccess(a -> {
			FermataServiceUiBinder b = a.getMediaServiceBinder();
			b.addBroadcastListener(this);
			a.addBroadcastListener(this, FRAGMENT_CHANGED | ACTIVITY_DESTROY);
			b.getMediaSessionCallback().addBroadcastListener(this);
			onPlayableChanged(null, b.getCurrentItem());
		});
	}

	@Override
	protected int getLayout(boolean portrait) {
		return portrait ? R.layout.body_layout : R.layout.body_layout_land;
	}

	@Override
	protected Pref<DoubleSupplier> getSplitPercentPref(boolean portrait) {
		return portrait ? P_SPLIT_PERCENT : L_SPLIT_PERCENT;
	}

	public Mode getMode() {
		return mode;
	}

	public boolean isFrameMode() {
		return getMode() == Mode.FRAME;
	}

	public boolean isVideoMode() {
		return getMode() == Mode.VIDEO;
	}

	/** Küçük pencerede videonun genişliği (ekranın oranı). */
	static final float INLINE_VIDEO = 0.36f;

	/** Pano'daki Şimdi çalıyor kartının video alanı (gövdeye göre); null: video sağda küçük pencere. */
	@Nullable
	private android.graphics.Rect yoldaInlineRect;
	@Nullable
	private android.view.ViewGroup.LayoutParams yoldaVvLp;
	@Nullable
	private android.graphics.drawable.Drawable yoldaFrameBg;
	private boolean yoldaFrameBgSaved;

	/**
	 * Pano: video Şimdi çalıyor kartının büyük alanında oynar (kullanıcı isteği). Video yüzeyi o alanın konumuna
	 * taşınır, sayfa tam genişlikte kalır; sayfa zemini saydamlaşır (yüzey sayfanın altında çizilir). null: geri.
	 */
	public void setYoldaInlineRect(@Nullable android.graphics.Rect r) {
		if (java.util.Objects.equals(r, yoldaInlineRect)) return;
		yoldaInlineRect = r;
		if (isBothMode() && inlineHome(getActivity())) setMode(Mode.BOTH);
		else if (r == null) restoreInline();
	}

	/** Video şu an Pano kartının içinde mi oynuyor. */
	public static boolean yoldaInlineCard(MainActivityDelegate a) {
		try {
			BodyLayout b = a.getBody();
			return (b != null) && b.isBothMode() && (b.yoldaInlineRect != null) && b.inlineHome(a);
		} catch (Throwable ex) {
			return false;
		}
	}

	private void applyInline(android.graphics.Rect r) {
		VideoView vv = getVideoView();
		if (yoldaVvLp == null) yoldaVvLp = vv.getLayoutParams();
		ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(r.width(), r.height());
		lp.startToStart = ConstraintLayout.LayoutParams.PARENT_ID;
		lp.topToTop = ConstraintLayout.LayoutParams.PARENT_ID;
		lp.leftMargin = r.left;
		lp.topMargin = r.top;
		vv.setLayoutParams(lp);
		// görüntü yeni alana göre yeniden boyutlansın ve ortalansın (önceki boyutla sol üstte kalıyordu)
		android.view.View sf = vv.getVideoSurface();
		if (sf.getLayoutParams() instanceof android.widget.FrameLayout.LayoutParams fl && (fl.gravity != android.view.Gravity.CENTER)) {
			fl.gravity = android.view.Gravity.CENTER;
			sf.setLayoutParams(fl);
		}
		vv.post(() -> {
			MediaEngine eng = getActivity().getMediaServiceBinder().getCurrentEngine();
			if (eng != null) vv.setSurfaceSize(eng);
			me.aap.fermata.ui.view.YoldaQualityPill.update(getActivity());
		});
		View fr = findViewById(me.aap.fermata.R.id.frame_layout);
		if ((fr != null) && !yoldaFrameBgSaved) {
			yoldaFrameBg = fr.getBackground();
			yoldaFrameBgSaved = true;
			fr.setBackground(null);
		}
	}

	private void restoreInline() {
		if (yoldaVvLp != null) {
			getVideoView().setLayoutParams(yoldaVvLp);
			yoldaVvLp = null;
		}
		if (yoldaFrameBgSaved) {
			View fr = findViewById(me.aap.fermata.R.id.frame_layout);
			if (fr != null) fr.setBackground(yoldaFrameBg);
			yoldaFrameBg = null;
			yoldaFrameBgSaved = false;
		}
	}

	/** Yatay Pano ana ekranda mı (video başlarsa tam ekran yerine küçük pencere). */
	private boolean inlineHome(MainActivityDelegate a) {
		return a.yoldaInlineVideo && !isPortrait() && (a.getActiveFragmentId() == me.aap.fermata.R.id.home_fragment);
	}

	/** Ana ekranda çalan video küçük pencerede gösterilebilir mi. */
	private boolean inlineVideo(MainActivityDelegate a) {
		if (!a.yoldaInlineVideo || isPortrait() || (a.getActiveFragmentId() != me.aap.fermata.R.id.home_fragment)) return false;
		MediaSessionCallback cb = a.getMediaSessionCallback();
		MediaEngine eng = cb.getEngine();
		MediaLib.PlayableItem i = (eng != null) ? eng.getSource() : null;
		return (i != null) && i.isVideo() && eng.isSplitModeSupported() && (cb.getVideoView() == getVideoView());
	}

	public boolean isBothMode() {
		return getMode() == Mode.BOTH;
	}

	/** Videoyu kullanıcı isteğiyle tam ekran yap. */
	public void enlarge() {
		setMode(Mode.VIDEO);
		getActivity().yoldaUserFull = true;
	}

	public void setMode(Mode mode) {
		// v5 (sabit sütun + alan): bölünmüş görünüm yok; video alanda ya da tam ekranda (Pano kartı hariç). Bölünmüş
		// kip sahneyi ikiye ayırıp solda soluk deste bırakıyordu.
		if ((mode == Mode.BOTH) && YoldaStyle.v5(getContext()) && !inlineHome(getActivity())) { // Pano kartı (alan ölçülmeden önce de) hariç
			getActivity().yoldaSplitOn = false;
			mode = Mode.VIDEO;
		}
		// ana sayfa ekranı videoyla bölmez: yatayda kartta oynayan video telefon dikeye dönünce ekranın üst yarısında boş alan,
		// bölme tutamağı ve kalite düğmesi bırakıyordu (kullanıcı 28 Ara). Ses sürer, yataya dönünce video yine kartta
		if ((mode == Mode.BOTH) && YoldaStyle.DECK && !getActivity().yoldaSplitOn && !inlineHome(getActivity())
				&& (getActivity().getActiveFragmentId() == me.aap.fermata.R.id.home_fragment)) mode = Mode.FRAME;
		if (mode != Mode.VIDEO) getActivity().yoldaUserFull = false;
		this.mode = mode;
		boolean inlineCard = (mode == Mode.BOTH) && (yoldaInlineRect != null) && inlineHome(getActivity());
		if (!inlineCard) restoreInline(); // video kartın alanında değilse eski yerine
		Guideline gl = getGuideline();
		ConstraintLayout.LayoutParams lp = (ConstraintLayout.LayoutParams) gl.getLayoutParams();
		MainActivityDelegate a = getActivity();
		VideoView vv = getVideoView();

		switch (mode) {
			case FRAME -> {
				vv.setVisibility(GONE);
				getSplitLine().setVisibility(GONE);
				getSplitHandle().setVisibility(GONE);
				getSwipeRefresh().setVisibility(VISIBLE);
				lp.guidePercent = isPortrait() ? 0f : 1f;
				// YouTube'un tam ekranı gövdenin değil sayfanın: video her yeniden oynamaya başlayınca (yükleme bitince) gövde
				// liste kipine dönüyor, tam ekranın düğmeleri kayboluyordu
				if (!YoldaAmbient.tubeFull(a)) a.setVideoMode(false, vv);
			}
			case VIDEO -> {
				vv.setVisibility(VISIBLE);
				getSplitLine().setVisibility(GONE);
				getSplitHandle().setVisibility(GONE);
				getSwipeRefresh().setVisibility(GONE);
				lp.guidePercent = isPortrait() ? 1f : 0f;
				vv.showVideo(true);
				a.setVideoMode(true, vv);
				App.get().getHandler().post(vv::requestFocus);
			}
			case BOTH -> {
				vv.setVisibility(VISIBLE);
				getSplitLine().setVisibility(VISIBLE);
				getSplitHandle().setVisibility(VISIBLE);
				getSwipeRefresh().setVisibility(VISIBLE);
				lp.guidePercent = a.getPrefs().getFloatPref(getSplitPercentPref(isPortrait()));
				if (a.yoldaInlineVideo && !isPortrait() && (a.getActiveFragmentId() == me.aap.fermata.R.id.home_fragment)) {
					getSplitLine().setVisibility(GONE);
					getSplitHandle().setVisibility(GONE);
					if (yoldaInlineRect != null) { // Pano kartının video alanında; sayfa tam genişlik
						lp.guidePercent = 1f;
						applyInline(yoldaInlineRect);
					} else lp.guidePercent = 1f - INLINE_VIDEO; // alan ölçülene dek sağda küçük pencere
				}
				vv.showVideo(true);
				a.setVideoMode(true, vv);
				MediaItemListView.focusActive(getContext(), vv);
			}
		}

		gl.setLayoutParams(lp);
		try { // Yolda: görüntü görünmüyorsa en düşük kalite (mobil veri)
			var eng = a.getMediaSessionCallback().getEngine();
			if (eng != null) eng.setVideoHidden(mode == Mode.FRAME);
		} catch (Throwable ignore) {
		}
		pane();
		if (mode == Mode.VIDEO) YoldaAmbient.poke(a);
		a.fireBroadcastEvent(MODE_CHANGED);
	}

	public VideoView getVideoView() {
		return findViewById(R.id.video_view);
	}

	private SwipeRefreshLayout getSwipeRefresh() {
		return findViewById(R.id.swiperefresh);
	}

	@Override
	protected void onConfigurationChanged(Configuration newConfig) {
		super.onConfigurationChanged(newConfig);
		setMode(getMode());
	}

	@Override
	protected void onOrientationFixed() {
		me.aap.fermata.ui.fragment.YoldaLog.add("Gövde düzeni yönle uyuşmuyordu (" + (isPortrait() ? "dikey" : "yatay")
				+ "): yeniden kuruldu");
		setMode(getMode());
	}

	/** İç sayfaların ortak camını sayfaya göre kurar ya da kaldırır. */
	public void pane() {
		try {
			YoldaPane.apply(getActivity(), this);
			getActivity().yoldaLoading();
		} catch (Throwable ex) {
			me.aap.utils.log.Log.e(ex, "Sayfanın camı kurulamadı");
		}
	}

	@Override
	public void onActivityEvent(MainActivityDelegate a, long e) {
		if (e == FRAGMENT_CHANGED) pane(); // önce cam: yeni sayfa doğru boyda yerleşsin
		if (handleActivityDestroyEvent(a, e)) {
			FermataServiceUiBinder b = a.getMediaServiceBinder();
			b.removeBroadcastListener(this);
			b.getMediaSessionCallback().removeBroadcastListener(this);
		} else if (e == FRAGMENT_CHANGED) {
			// Yolda bölünmüş ekran: video + haritayı (tarayıcı) yan yana tutar; tarayıcıya geçiş onu kapatmasın
			if (a.yoldaSplitOn && (a.getActiveFragmentId() == me.aap.fermata.R.id.web_browser_fragment)) {
				if (!isBothMode()) setMode(Mode.BOTH);
				return;
			}
			a.yoldaSplitOn = false;
			if (inlineVideo(a)) { // Pano'ya dönüldü, video oynuyor: küçük pencerede sürsün
				if (!isBothMode()) setMode(Mode.BOTH);
				return;
			}
			if (a.getActiveMediaLibFragment() == null) {
				setMode(Mode.FRAME);
			} else {
				MediaSessionCallback cb = a.getMediaSessionCallback();
				MediaEngine eng = cb.getEngine();

				if (eng == null) {
					setMode(Mode.FRAME);
					return;
				}

				MediaLib.PlayableItem i = eng.getSource();

				if ((i != null) && i.isVideo() && eng.isSplitModeSupported() &&
						(cb.getVideoView() == getVideoView())) {
					setMode(Mode.BOTH);
				} else {
					setMode(Mode.FRAME);
				}
			}
		}
	}

	public void playItem(MediaLib.PlayableItem i) {
		startingPlayback.cancel();
		MainActivityDelegate a = getActivity();

		if (i.isVideo() && !getVideoView().isSurfaceCreated() &&
				!a.getMediaSessionCallback().hasCustomEngineProvider()) {
			setMode(inlineHome(a) ? Mode.BOTH : BodyLayout.Mode.VIDEO); // Pano'da başlayan video küçük pencerede
			getVideoView().onSurfaceCreated(() -> playItem(i));
			return;
		}

		FermataServiceUiBinder b = a.getMediaServiceBinder();
		MediaLib.PlayableItem cur = b.getCurrentItem();
		startingPlayback = new Promise<Void>().thenRun(() -> startingPlayback = completedVoid());
		a.setContentLoading(startingPlayback);
		b.playItem(i);
		MediaEngine eng = b.getCurrentEngine();
		if (i.equals(cur) && (eng != null) && eng.isVideoModeRequired())
			setMode(inlineHome(a) ? Mode.BOTH : BodyLayout.Mode.VIDEO);
	}

	@Override
	public void onPlayableChanged(MediaLib.PlayableItem oldItem, MediaLib.PlayableItem newItem) {
		startingPlayback.cancel();
		MainActivityDelegate a = getActivity();
		if (!(a.getActiveFragment() instanceof MainActivityFragment f)) return;
		if (f instanceof SubtitlesFragment) a.goToCurrent();
		else if (!f.isVideoModeSupported()) return;
		MediaEngine eng = a.getMediaServiceBinder().getCurrentEngine();
		// Kanal değişirken yeni motor henüz kurulmamış olabilir: videodan yalnız sese düşürme (TV'de bir iki
		// kanal geçince görüntü gelmiyordu); motor hazır olunca görüntü aynı yüzeye bağlanır
		if ((newItem != null) && newItem.isVideo() && ((eng == null) || !newItem.equals(eng.getSource())) && !isFrameMode()) {
			getVideoView().showVideo(false);
			return;
		}

		if ((newItem == null) || !newItem.isVideo() || (eng == null) || !eng.isSplitModeSupported()) {
			setMode(Mode.FRAME);
		} else {
			if (!eng.isVideoModeRequired()) setMode(Mode.FRAME);
			else if (isFrameMode()) setMode(inlineHome(a) ? Mode.BOTH : Mode.VIDEO);
			else getVideoView().showVideo(false);
		}

		if ((eng != null) && (newItem != null) && !newItem.isVideo() && (getMode() == Mode.FRAME)) {
			eng.selectSubtitleStream();
		}
	}

	@Override
	public void onSubtitleStreamChanged(MediaSessionCallback cb, @Nullable SubtitleStreamInfo info) {
		if (getMode() != Mode.FRAME) return;
		var i = cb.getCurrentItem();
		if ((i == null) || i.isVideo()) return;
		var a = getActivity();
		var f = a.getActiveFragment();
		if (info == null) {
			if (f instanceof SubtitlesFragment) a.goToCurrent();
		} else if (f instanceof SubtitlesFragment) {
			((SubtitlesFragment) f).restart();
		} else {
			a.showFragment(subtitles_fragment);
		}
	}

	@Override
	public void onPlaybackError(String message) {
		onPlaybackStopped();
		Toast.makeText(getContext(), message, Toast.LENGTH_LONG).show();
	}

	@Override
	public void onPlaybackStopped() {
		startingPlayback.cancel();
		var a = getActivity();
		if (a.getActiveFragment() instanceof SubtitlesFragment) a.goToCurrent();
	}

	@Override
	public void onRefresh() {
		ActivityFragment f = getActivity().getActiveFragment();
		if (f != null) f.onRefresh(getSwipeRefresh()::setRefreshing);
	}

	@Override
	public boolean canChildScrollUp(@NonNull SwipeRefreshLayout parent, @Nullable View child) {
		MainActivityDelegate a = getActivity();
		if (a.isMenuActive()) return true;
		ActivityFragment f = a.getActiveFragment();
		return (f != null) && f.canScrollUp();
	}

	public enum Mode {
		FRAME, VIDEO, BOTH
	}
}
