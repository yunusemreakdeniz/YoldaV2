package me.aap.fermata.ui.view;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.HorizontalScrollView;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

import me.aap.fermata.media.lib.MediaLib;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.fragment.YoldaLog;

/**
 * Yayında videoya dokununca görüntünün altında, oynatıcı çubuğunun üstünde açılan kanal şeridi: yana kaydırılır,
 * dokunulan kanala geçilir. Kontrollerle birlikte gizlenir; görüntünün ortası açık kalır (önceden sağdaki liste
 * ekranın üçte birini kapatıyordu). Yalnız TV kanalı çalarken görünür (YouTube videosu, film vb. değil).
 */
@SuppressLint("ViewConstructor")
public final class YoldaChannelRail extends FrameLayout {
	private final LinearLayout list;
	private final HorizontalScrollView scroll;
	@Nullable
	private String shownFor;

	private YoldaChannelRail(Context ctx) {
		super(ctx);
		setClickable(true);
		scroll = new HorizontalScrollView(ctx);
		scroll.setHorizontalScrollBarEnabled(false);
		scroll.setHorizontalFadingEdgeEnabled(true);
		scroll.setFadingEdgeLength(dp(24));
		scroll.setClipToPadding(false);
		scroll.setPadding(dp(4), 0, dp(4), 0);
		list = new LinearLayout(ctx);
		list.setOrientation(LinearLayout.HORIZONTAL);
		scroll.addView(list, new LayoutParams(-2, -1));
		addView(scroll, new LayoutParams(-1, -1));
		setContentDescription("Kanal listesi");
	}

	/** Videonun içindeki şerit (yoksa kurulur). */
	public static YoldaChannelRail of(ViewGroup video) {
		for (int i = 0; i < video.getChildCount(); i++) {
			if (video.getChildAt(i) instanceof YoldaChannelRail r) return r;
		}
		YoldaChannelRail r = new YoldaChannelRail(video.getContext());
		r.setVisibility(GONE);
		r.setElevation(r.dp(6));
		// saat (varsa) son çocuk kalmalı: VideoView onu son sıradan bulur
		video.addView(r, Math.min(3, video.getChildCount()), railLp(video));
		return r;
	}

	/** Görünen şerit; yoksa ya da gizliyse null. */
	@Nullable
	public static YoldaChannelRail shown(ViewGroup video) {
		for (int i = 0; i < video.getChildCount(); i++)
			if ((video.getChildAt(i) instanceof YoldaChannelRail r) && (r.getVisibility() == VISIBLE)) return r;
		return null;
	}

	private static FrameLayout.LayoutParams railLp(ViewGroup video) {
		float d = video.getResources().getDisplayMetrics().density;
		FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-1, Math.round(HEIGHT * d), Gravity.BOTTOM);
		lp.leftMargin = lp.rightMargin = Math.round(8 * d);
		lp.bottomMargin = Math.round(12 * d);
		return lp;
	}

	/** Şeridin yüksekliği ve karosunun eni, dp. */
	private static final int HEIGHT = 84, TILE = 112;

	/** Alttaki oynatıcı çubuğu görünürken hemen üstünde durur. */
	private void place(MainActivityDelegate a) {
		if (!(getParent() instanceof ViewGroup p) || !(getLayoutParams() instanceof FrameLayout.LayoutParams lp)) return;
		int want = dp(12);
		View bar = a.getControlPanel();
		if ((bar != null) && (bar.getVisibility() == VISIBLE) && (bar.getHeight() > 0)) {
			int[] v = new int[2], c = new int[2];
			p.getLocationInWindow(v);
			bar.getLocationInWindow(c);
			int over = v[1] + p.getHeight() - c[1];
			if ((over > 0) && (over < p.getHeight() / 2)) want = over + dp(8);
		}
		if (lp.bottomMargin == want) return;
		lp.bottomMargin = want;
		setLayoutParams(lp);
	}

	/** Testler için: şeritteki kanal sayısı (görünürse). */
	public int channelCount() {
		return (getVisibility() == VISIBLE) ? list.getChildCount() : 0;
	}

	/** Testler için: sıradaki kanala dokunur. */
	public boolean clickChannel(int i) {
		if ((i < 0) || (i >= list.getChildCount())) return false;
		return list.getChildAt(i).performClick();
	}

	/** Çalan bir TV kanalıysa şeridi doldurup gösterir; değilse gizli kalır. */
	public void showFor(MainActivityDelegate a) {
		MediaLib.PlayableItem cur = a.getCurrentPlayable();
		// kanal henüz açılıyorsa (dokunuldu, yayın bekleniyor) o kanal
		if (cur == null) cur = me.aap.fermata.media.service.MediaSessionCallback.yoldaOpeningItem();
		if ((cur == null) || !cur.isVideo() || !isTvChannel(cur)) {
			setVisibility(GONE);
			return;
		}
		setVisibility(VISIBLE);
		place(a);
		post(() -> place(a)); // çubuk da şimdi görünür oldu: yeri yerleşimden sonra belli
		setAlpha(0f);
		animate().alpha(1f).setDuration(160).start(); // yerinde belirir (kayma yok)
		if (cur.getId().equals(shownFor) && (list.getChildCount() > 0)) {
			mark(cur.getId());
			return;
		}
		MediaLib.PlayableItem c = cur;
		shownFor = c.getId();
		channels(a, c).main().onSuccess(l -> {
			if (!c.getId().equals(shownFor)) return;
			fill(a, l, c.getId());
		});
	}

	public void hide() {
		if (getVisibility() != VISIBLE) return;
		animate().alpha(0f).setDuration(140).withEndAction(() -> setVisibility(GONE)).start();
	}

	/** Dokunuldukça kontroller açık kalsın (kaydırırken şerit kaybolmasın). */
	@Override
	public boolean dispatchTouchEvent(MotionEvent e) {
		try {
			MainActivityDelegate.get(getContext()).getControlPanel().keepVideoControls();
		} catch (Throwable ignore) {
		}
		return super.dispatchTouchEvent(e);
	}

	/** Ekrandaki (ya da açılan) yayın bir TV kanalı: kanallar şeritte, alttaki oynatıcı çubuğuna gerek yok. */
	public static boolean tvNow(MainActivityDelegate a) {
		if (!YoldaStyle.DECK) return false;
		MediaLib.PlayableItem cur = a.getCurrentPlayable();
		if (cur == null) cur = me.aap.fermata.media.service.MediaSessionCallback.yoldaOpeningItem();
		return (cur != null) && cur.isVideo() && isTvChannel(cur);
	}

	private static boolean isTvChannel(MediaLib.PlayableItem pi) {
		for (MediaLib.Item i = pi.getParent(); i != null; i = i.getParent()) {
			if ("TV".equals(i.getId())) return true; // TV eklentisinin kökü (TvRootItem.ID)
		}
		return false;
	}

	/** TV kanalları (radyo hariç): çalan kanalın kökündeki tüm video kanallar. */
	private static me.aap.utils.async.FutureSupplier<List<MediaLib.PlayableItem>> channels(MainActivityDelegate a,
																																														MediaLib.PlayableItem cur) {
		MediaLib.Item root = cur.getParent();
		while ((root != null) && !"TV".equals(root.getId())) root = root.getParent();
		if (!(root instanceof MediaLib.BrowsableItem br)) {
			return me.aap.utils.async.Completed.completed(new ArrayList<>());
		}
		Context ctx = a.getContext();
		return br.getPlayableChildren(true).map(l -> {
			List<MediaLib.PlayableItem> out = new ArrayList<>();
			for (MediaLib.PlayableItem pi : l) if (pi.isVideo()) out.add(pi);
			return userOrder(ctx, out, cur.getId());
		});
	}

	/**
	 * Kullanıcının TV kartında / Kanallar ekranında yaptığı sıra ve gizlediği kanallar (çalan kanal gizli olsa da
	 * şeritte kalır, yeri bulunsun diye).
	 */
	static List<MediaLib.PlayableItem> userOrder(Context ctx, List<MediaLib.PlayableItem> l, String curId) {
		List<MediaLib.PlayableItem> out = new ArrayList<>(l);
		me.aap.fermata.ui.fragment.YoldaChannelOrder.sort(out,
				me.aap.fermata.ui.fragment.YoldaChannelOrder.order(ctx), MediaLib.PlayableItem::getId);
		out.removeIf(p -> !p.getId().equals(curId)
				&& me.aap.fermata.ui.fragment.YoldaChannelOrder.isHidden(ctx, p.getName()));
		return out;
	}

	private void fill(MainActivityDelegate a, List<MediaLib.PlayableItem> l, String curId) {
		list.removeAllViews();
		Context ctx = getContext();
		for (MediaLib.PlayableItem pi : l) {
			YoldaStationTile row = new YoldaStationTile(ctx, pi.getName(), me.aap.fermata.ui.fragment.ChannelsFragment.color(pi.getName()), false, true);
			row.setTag(pi.getId());
			row.setOnClickListener(v -> {
				YoldaStyle.haptic(v);
				YoldaLog.add("Kanal şeridi: " + pi.getName());
				shownFor = pi.getId();
				mark(pi.getId());
				a.getBody().playItem(pi);
				a.getControlPanel().keepVideoControls();
			});
			LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(TILE), -1);
			if (list.getChildCount() > 0) lp.leftMargin = dp(8);
			list.addView(row, lp);
			pi.getIconUri().main().onSuccess(u -> {
				if (u == null) return;
				a.getLib().getBitmap(u.toString(), true, true).main().onSuccess(b -> {
					if (b != null) row.setLogo(b);
				});
			});
		}
		mark(curId);
	}

	/** Çalan kanal vurgulu ve görünür yerde. */
	private void mark(String id) {
		View sel = null;
		for (int i = 0; i < list.getChildCount(); i++) {
			View r = list.getChildAt(i);
			boolean on = id.equals(r.getTag());
			if (r instanceof YoldaStationTile t) t.setPlaying(on);
			if (on) sel = r;
		}
		View s = sel;
		if (s != null) scroll.post(() -> scroll.smoothScrollTo(Math.max(0, (s.getLeft() + s.getRight() - scroll.getWidth()) / 2), 0));
	}

	private int dp(int v) {
		return Math.round(v * getResources().getDisplayMetrics().density);
	}
}
