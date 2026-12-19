package me.aap.fermata.ui.view;

import static java.util.Objects.requireNonNull;
import static me.aap.utils.ui.UiUtils.isVisible;

import android.content.Context;
import android.content.res.Configuration;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import me.aap.fermata.media.lib.MediaLib;
import me.aap.fermata.media.lib.MediaLib.Item;
import me.aap.fermata.media.lib.MediaLib.PlayableItem;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.activity.MainActivityPrefs;
import me.aap.fermata.ui.fragment.MediaLibFragment;
import me.aap.utils.app.App;
import me.aap.utils.pref.PreferenceStore;
import me.aap.utils.ui.fragment.ActivityFragment;
import me.aap.utils.ui.view.NavBarView;
import me.aap.utils.ui.view.ToolBarView;

/**
 * @author Andrey Pavlenko
 */
public class MediaItemListView extends RecyclerView implements PreferenceStore.Listener {
	private boolean isSelectionActive;
	private boolean grid;
	private int focusReq;
	/** Liste boşken ortada gösterilen ipucu (null: yok). */
	@androidx.annotation.Nullable
	private java.util.function.Supplier<CharSequence> emptyHint;
	private long emptySince;
	@androidx.annotation.Nullable
	private android.text.StaticLayout hintLayout;
	@androidx.annotation.Nullable
	private CharSequence hintText;

	public MediaItemListView(Context ctx, AttributeSet attrs) {
		super(ctx, attrs);
		configure(ctx.getResources().getConfiguration());
		setDescendantFocusability(FOCUS_AFTER_DESCENDANTS);
	}

	@Override
	protected void onConfigurationChanged(Configuration newConfig) {
		super.onConfigurationChanged(newConfig);
		configure(newConfig);
	}

	private void configure(Configuration cfg) {
		Context ctx = getContext();
		MainActivityDelegate.getActivityDelegate(getContext()).onSuccess(a -> {
			MainActivityPrefs prefs = a.getPrefs();
			grid = a.isGridView();

			if (grid) {
				float scale = prefs.getTextIconSizePref(a);
				int span = (int) Math.max(cfg.screenWidthDp / (128 * scale), 2);
				setLayoutManager(new GridLayoutManager(ctx, span));
			} else {
				setLayoutManager(new LinearLayoutManager(ctx));
			}
		});
	}

	/** Liste boşken gösterilecek ipucu (ör. "Henüz klasör yok — + ile ekleyin"). */
	public void setEmptyHint(@androidx.annotation.Nullable java.util.function.Supplier<CharSequence> hint) {
		emptyHint = hint;
		invalidate();
	}

	/** Boş listede ipucuna dokununca yapılacak iş (ör. klasör ekle); null: yok. */
	public void setEmptyHintAction(@androidx.annotation.Nullable Runnable action) {
		emptyAction = action;
	}

	@androidx.annotation.Nullable
	private Runnable emptyAction;

	@Override
	@android.annotation.SuppressLint("ClickableViewAccessibility")
	public boolean onTouchEvent(android.view.MotionEvent e) {
		Runnable act = emptyAction;
		if ((act != null) && (hintLayout != null)) {
			if (e.getActionMasked() == android.view.MotionEvent.ACTION_UP) {
				me.aap.fermata.ui.view.YoldaStyle.haptic(this);
				act.run();
			}
			return true;
		}
		return super.onTouchEvent(e);
	}

	/** Boş liste ipucu şu an görünüyor mu (testler için). */
	@androidx.annotation.Nullable
	public CharSequence getShownEmptyHint() {
		return (hintLayout != null) ? hintText : null;
	}

	@Override
	protected void dispatchDraw(@NonNull android.graphics.Canvas c) {
		super.dispatchDraw(c);
		hintLayout = null;
		java.util.function.Supplier<CharSequence> h = emptyHint;
		RecyclerView.Adapter<?> ad = super.getAdapter();
		if ((h == null) || (ad == null) || (ad.getItemCount() != 0) || (getWidth() == 0)) {
			emptySince = 0;
			return;
		}
		long now = android.os.SystemClock.uptimeMillis();
		if (emptySince == 0) emptySince = now;
		if (now - emptySince < 700) { // yüklenirken kısa süre boş kalır: hemen gösterme
			postInvalidateDelayed(750);
			return;
		}
		CharSequence text = h.get();
		if ((text == null) || (text.length() == 0)) return;
		float d = getResources().getDisplayMetrics().density;
		android.text.TextPaint p = new android.text.TextPaint(android.graphics.Paint.ANTI_ALIAS_FLAG);
		p.setTextSize(16 * d * getResources().getConfiguration().fontScale);
		android.util.TypedValue tv = new android.util.TypedValue();
		int color = 0xB3FFFFFF;
		if (getContext().getTheme().resolveAttribute(android.R.attr.textColorSecondary, tv, true)) {
			try {
				color = (tv.resourceId != 0) ? getContext().getColorStateList(tv.resourceId).getDefaultColor() : tv.data;
			} catch (Throwable ignore) {
			}
		}
		p.setColor(color);
		// sağ alttaki yuvarlak geri düğmesi (56 dp + kenar boşluğu) yazının üstüne binmesin: iki yandan 80 dp
		// bırakılır; dar ekranda yine de en az 200 dp genişlik kalır
		int w = Math.max(1, Math.max(Math.min(getWidth() - Math.round(48 * d), Math.round(200 * d)),
				Math.min(getWidth() - Math.round(160 * d), Math.round(420 * d))));
		android.text.StaticLayout l = android.text.StaticLayout.Builder.obtain(text, 0, text.length(), p, w)
				.setAlignment(android.text.Layout.Alignment.ALIGN_CENTER).setLineSpacing(4 * d, 1f).build();
		c.save();
		c.translate((getWidth() - w) / 2f, Math.max(0, (getHeight() - l.getHeight()) / 2f));
		l.draw(c);
		c.restore();
		hintLayout = l;
		hintText = text;
	}

	@NonNull
	@Override
	public MediaItemListViewAdapter getAdapter() {
		return (MediaItemListViewAdapter) requireNonNull(super.getAdapter());
	}

	public boolean isSelectionActive() {
		return isSelectionActive;
	}

	public void select(boolean select) {
		if (!select && !isSelectionActive) return;

		boolean selectAll = isSelectionActive;
		isSelectionActive = select;

		for (MediaItemWrapper w : getAdapter().getList()) {
			if (selectAll) w.setSelected(select, true);
			else w.refreshViewCheckbox();
		}
	}

	public void discardSelection() {
		select(false);
	}

	public void refresh() {
		for (int childCount = getChildCount(), i = 0; i < childCount; ++i) {
			MediaItemViewHolder h = (MediaItemViewHolder) getChildViewHolder(getChildAt(i));
			h.getItemView().refresh();
		}
	}

	public void refreshState() {
		for (int childCount = getChildCount(), i = 0; i < childCount; ++i) {
			MediaItemViewHolder h = (MediaItemViewHolder) getChildViewHolder(getChildAt(i));
			h.getItemView().refresh();
		}
	}

	@Override
	public void smoothScrollToPosition(int position) {
		scrollToPosition(position);
	}

	@Override
	public void scrollToPosition(int position) {
		scrollToPosition(position, true);
	}

	public void scrollToPosition(int position, boolean focus) {
		List<MediaItemWrapper> list = getAdapter().getList();
		if ((position < 0) || (position >= list.size())) return;

		focusReq = -1;
		super.scrollToPosition(position);
		if (!focus || !isVisible(this)) return;
		MainActivityDelegate a = getActivity();
		if (a.getBody().isVideoMode()) return;
		MediaItemWrapper w = list.get(position);
		MediaItemViewHolder h = w.getViewHolder();
		if ((h != null) && h.isAttached() && (h.getItemWrapper() == w)) h.getItemView().requestFocus();
		else focusReq = position;
	}

	public int getScrollPosition() {
		List<MediaItemWrapper> list = getAdapter().getList();
		if (list.isEmpty()) return 0;

		for (int i = 0, n = getChildCount(); i < n; i++) {
			MediaItemView v = (MediaItemView) getChildAt(i);
			MediaItemWrapper w = v.getItemWrapper();
			if (w == null) continue;
			MediaItemViewHolder h = w.getViewHolder();
			if ((h != null) && h.isAttached() && (h.getItemWrapper() == w)) {
				for (int j = 0, s = list.size(); j < s; j++) {
					if (list.get(j) == w) return j;
				}
			}
		}
		return 0;
	}

	void holderAttached(MediaItemViewHolder h) {
		if ((focusReq != -1) && (h.getAdapterPosition() == focusReq)) {
			focusReq = -1;
			h.getItemView().requestFocus();
		}
	}

	public void pageUp() {
		int cnt = getChildCount();
		if (cnt == 0) return;
		MediaItemWrapper w = ((MediaItemView) getChildAt(0)).getItemWrapper();
		if (w == null) return;
		int idx = getAdapter().getList().indexOf(w);
		if (idx > 0) scrollToPosition(Math.max(idx - cnt, 0), false);
	}

	public void pageDown() {
		int cnt = getChildCount();
		if (cnt == 0) return;
		MediaItemWrapper w = ((MediaItemView) getChildAt(cnt - 1)).getItemWrapper();
		if (w == null) return;
		int idx = getAdapter().getList().indexOf(w);
		if (idx < 0) return;
		int size = getAdapter().getList().size();
		scrollToPosition(Math.min(idx + cnt, size - 1), false);
	}

	@Nullable
	public static View focusSearchFirst(Context ctx, @Nullable View focused) {
		ActivityFragment f = MainActivityDelegate.get(ctx).getActiveFragment();
		if (f instanceof MediaLibFragment) {
			MediaItemListView v = ((MediaLibFragment) f).getListView();
			List<MediaItemWrapper> list = v.getAdapter().getList();
			return ((list != null) && !list.isEmpty()) ? v.focusTo(focused, list, 0) : v.focusEmpty();
		}
		return null;
	}

	@Nullable
	public static View focusSearchFirstVisible(Context ctx, @Nullable View focused) {
		ActivityFragment f = MainActivityDelegate.get(ctx).getActiveFragment();
		if (f instanceof MediaLibFragment) {
			MediaItemListView lv = ((MediaLibFragment) f).getListView();
			LinearLayoutManager lm = (LinearLayoutManager) lv.getLayoutManager();
			if (lm != null) {
				int pos = lm.findFirstVisibleItemPosition();
				if (pos != RecyclerView.NO_POSITION) {
					return lv.getAdapter().getList().get(pos).getView();
				}
			}
			View first = lv.getChildAt(0);
			return (first != null) ? first : lv.focusEmpty();
		}
		return focused;
	}

	@Nullable
	public static View focusSearchLast(Context ctx, @Nullable View focused) {
		ActivityFragment f = MainActivityDelegate.get(ctx).getActiveFragment();
		if (f instanceof MediaLibFragment) {
			MediaItemListView v = ((MediaLibFragment) f).getListView();
			List<MediaItemWrapper> list = v.getAdapter().getList();
			return ((list != null) && !list.isEmpty())
					? v.focusTo(focused, list, list.size() - 1)
					: v.focusEmpty();
		}
		return null;
	}

	public static void focusActive(Context ctx, @Nullable View focused) {
		View v = focusSearchActive(ctx, focused);
		if (v != null) App.get().getHandler().post(v::requestFocus);
	}

	public static View focusSearchActive(Context ctx, @Nullable View focused) {
		ActivityFragment f = MainActivityDelegate.get(ctx).getActiveFragment();
		return (f instanceof MediaLibFragment)
				? (((MediaLibFragment) f).getListView()).findActive(focused) : null;
	}

	private View findActive(View focused) {
		List<MediaItemWrapper> list = getAdapter().getList();
		MainActivityDelegate a = getActivity();
		PlayableItem p = a.getCurrentPlayable();

		if (p != null) {
			for (int i = 0, n = list.size(); i < n; i++) {
				MediaItemWrapper w = list.get(i);
				if (w.getItem() == p) return focusTo(focused, w, i);
			}
		}

		int n = list.size();
		if (n == 0) return focusEmpty();

		for (int i = 0; i < n; i++) {
			MediaItemWrapper w = list.get(i);
			Item item = w.getItem();
			if ((item instanceof PlayableItem) && ((PlayableItem) item).isLastPlayed()) {
				return focusTo(focused, w, i);
			}
		}

		return focusTo(focused, list.get(0), 0);
	}

	private View focusEmpty() {
		View v = getActivity().getFloatingButton();
		return isVisible(v) ? v : this;
	}

	@Override
	public View focusSearch(@Nullable View focused, int direction) {
		if (!(focused instanceof MediaItemView) || (focused.getParent() != this)) return focused;
		if (MainActivityDelegate.get(focused.getContext()).getActiveMenu() instanceof View v)
			return v.findFocus();

		if (grid) {
			if (direction == FOCUS_LEFT) {
				List<MediaItemWrapper> list = getAdapter().getList();
				if (list != null) return focusTo(focused, list, indexOf(list, focused) - 1);
			} else if (direction == FOCUS_RIGHT) {
				List<MediaItemWrapper> list = getAdapter().getList();
				int idx = indexOf(list, focused);
				if ((idx != -1) && (idx < list.size() - 1)) return focusTo(focused, list, idx + 1);
				else return focusRight(focused);
			}

			return super.focusSearch(focused, direction);
		}

		if (direction == FOCUS_LEFT) return focusLeft(focused);
		if (direction == FOCUS_RIGHT) return focusRight(focused);

		List<MediaItemWrapper> list = getAdapter().getList();

		if ((list == null) || list.isEmpty()) {
			return (direction == FOCUS_UP) ? focusUp(focused) : focusDown(focused);
		}

		ViewHolder vh = getChildViewHolder(focused);
		if (!(vh instanceof MediaItemViewHolder)) return focused;

		int pos = vh.getAdapterPosition();
		if ((pos < 0) || (pos >= list.size())) return focused;
		return focusTo(focused, list, (direction == FOCUS_UP) ? (pos - 1) : (pos + 1));
	}

	private View focusLeft(@Nullable View focused) {
		MainActivityDelegate a = getActivity();
		NavBarView n = a.getNavBar();
		if (isVisible(n) && n.isLeft()) return n.focusSearch();
		List<MediaItemWrapper> list = getAdapter().getList();
		return ((list != null) && !list.isEmpty()) ? focusTo(focused, list, 0) : focused;
	}

	private View focusRight(@Nullable View focused) {
		MainActivityDelegate a = getActivity();
		BodyLayout b = a.getBody();
		if (b.isBothMode() || b.isVideoMode()) return b.getVideoView();
		View v = a.getFloatingButton();
		if (isVisible(v)) return v;
		NavBarView n = a.getNavBar();
		return (isVisible(n) && n.isRight()) ? n.focusSearch() : focused;
	}

	private View focusUp(@Nullable View focused) {
		ToolBarView tb = getActivity().getToolBar();
		if (isVisible(tb)) return tb.focusSearch();

		List<MediaItemWrapper> list = getAdapter().getList();
		return ((list != null) && !list.isEmpty()) ? focusTo(focused, list, list.size() - 1) : focused;
	}

	private View focusDown(@Nullable View focused) {
		MainActivityDelegate a = getActivity();
		ControlPanelView p = a.getControlPanel();
		if (isVisible(p)) return p.focusSearch();

		NavBarView n = a.getNavBar();
		if (isVisible(n) && n.isBottom()) return n.focusSearch();

		List<MediaItemWrapper> list = getAdapter().getList();
		return ((list != null) && !list.isEmpty()) ? focusTo(focused, list, 0) : focused;
	}

	@Nullable
	public MediaItemView focusTo(Item i) {
		List<MediaItemWrapper> list = getAdapter().getList();
		int pos = 0;
		for (MediaItemWrapper w : list) {
			if (i == w.getItem()) {
				View focus = focusTo(null, w, pos);
				if (focus != null) focus.requestFocus();
				return (MediaItemView) focus;
			}
			pos++;
		}
		return null;
	}

	public View focusTo(@Nullable View focused, List<MediaItemWrapper> list, int pos) {
		if (pos < 0) return focusUp(focused);
		if (pos >= list.size()) return focusDown(focused);
		return focusTo(focused, list.get(pos), pos);
	}

	private View focusTo(@Nullable View focused, MediaItemWrapper w, int pos) {
		MediaItemViewHolder h = w.getViewHolder();

		if ((h != null) && h.isAttached() && (h.getItemWrapper() == w)) {
			super.scrollToPosition(pos);
			return h.getItemView();
		} else {
			focusReq = pos;
			super.scrollToPosition(pos);
			return focused;
		}
	}

	@Override
	public void onPreferenceChanged(PreferenceStore store, List<PreferenceStore.Pref<?>> prefs) {
		MainActivityDelegate a = getActivity();

		if (MainActivityPrefs.hasGridViewPref(a, prefs)) {
			configure(getContext().getResources().getConfiguration());
			MediaLibFragment f = a.getActiveMediaLibFragment();

			if ((f != null) && (f.getView() == this)) {
				MediaLib.BrowsableItem i = getAdapter().getParent();

				if (i != null) {
					i.getLastPlayedItem().onSuccess(pi -> {
						if (pi != null) f.revealItem(pi);
					});
				}
			}
		}
	}

	@NonNull
	private MainActivityDelegate getActivity() {
		return MainActivityDelegate.get(getContext());
	}

	private int indexOf(List<MediaItemWrapper> list, View v) {
		for (int i = 0, n = list.size(); i < n; i++) {
			MediaItemViewHolder h = list.get(i).getViewHolder();
			if ((h != null) && (h.getItemView() == v) && h.isAttached()) return i;
		}
		return -1;
	}
}
