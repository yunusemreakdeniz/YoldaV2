package me.aap.fermata.ui.fragment;

import android.content.Context;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;

import me.aap.fermata.R;
import me.aap.fermata.media.lib.MediaLib;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.view.YoldaKit;
import me.aap.fermata.ui.view.YoldaStyle;

/**
 * "Kaldığın yerden" sayfası (karta dokununca): son çalınan / izlenenlerin tamamı (en yenisi üstte), türü,
 * ne zaman ve ne kadarı dinlendiği; her satırda Devam et; en üstte "Sonuncuyu sürdür"; tümünü temizle.
 */
public class HistoryFragment extends MainActivityFragment {
	private FrameLayout root;
	private YoldaStyle.Theme t;
	private long clearAskedAt;

	@Override
	public int getFragmentId() {
		return R.id.yolda_history_fragment;
	}

	@Override
	public CharSequence getTitle() {
		return "Kaldığın yerden";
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
		root = new FrameLayout(requireContext());
		render();
		return root;
	}

	@Override
	public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
		ViewGroup.LayoutParams lp = view.getLayoutParams();
		if (lp != null) {
			lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
			lp.height = ViewGroup.LayoutParams.MATCH_PARENT;
			view.setLayoutParams(lp);
		}
	}

	@Override
	public void onHiddenChanged(boolean hidden) {
		super.onHiddenChanged(hidden);
		if (!hidden) render();
	}

	private void render() {
		if ((root == null) || !isAdded()) return;
		Context ctx = requireContext();
		t = YoldaStyle.current(ctx);
		root.removeAllViews();
		LinearLayout col = YoldaKit.page(root, ctx);
		List<YoldaPlayHistory.Entry> l = YoldaPlayHistory.all(ctx);
		col.addView(YoldaKit.header(ctx, "Kaldığın yerden", l.isEmpty() ? "Dinlediklerin burada" : (l.size() + " kayıt")));
		if (l.isEmpty()) {
			YoldaKit.add(col, YoldaKit.emptyScene(ctx, "resume", "Henüz bir şey dinlemedin. Kanal, radyo, şarkı ya da video açınca burada listelenir.", null), 16);
			return;
		}
		long now = System.currentTimeMillis();
		MainActivityDelegate a = getActivityDelegate();
		LinearLayout[] cs = YoldaKit.columns(col, 1, 1.1f);

		// En üstte: sonuncuyu sürdür
		YoldaPlayHistory.Entry first = l.get(0);
		LinearLayout hero = YoldaKit.tinted(ctx, YoldaKit.accent(ctx), 18);
		hero.addView(YoldaKit.label(ctx, first.kind() + " · " + YoldaPlayHistory.ago(first.at(), now)));
		TextView hn = YoldaKit.text(ctx, first.name(), 24, true, t.ink);
		hn.setMaxLines(2);
		hn.setEllipsize(TextUtils.TruncateAt.END);
		YoldaKit.add(hero, hn, 8);
		if (first.percent() >= 0) {
			YoldaKit.add(hero, YoldaKit.bar(ctx, first.percent(), YoldaKit.accent(ctx)), 12);
			YoldaKit.add(hero, YoldaKit.one(ctx, "%" + first.percent() + " dinlendi", 13, false, t.muted), 6);
		}
		YoldaKit.add(hero, YoldaKit.pill(ctx, (first.percent() > 0) ? "Devam et" : "Aç", YoldaKit.Kind.PRIMARY, R.drawable.yi_play,
				v -> play(a, first)), 14);
		hero.setContentDescription("Sürdür: " + first.name());
		YoldaKit.scene(hero, "resume");
		YoldaKit.add(cs[0], hero, 0);
		boolean sure = System.currentTimeMillis() - clearAskedAt < 4000;
		YoldaKit.add(cs[0], YoldaKit.pill(ctx, sure ? "Emin misin? Tekrar dokun" : "Geçmişi temizle", YoldaKit.Kind.DANGER, 0, v -> {
			if (System.currentTimeMillis() - clearAskedAt < 4000) {
				clearAskedAt = 0;
				YoldaPlayHistory.clear(ctx);
				YoldaStyle.toast(ctx, "Geçmiş temizlendi");
			} else {
				clearAskedAt = System.currentTimeMillis();
			}
			render();
		}), 12);

		// Geri kalanı
		if (l.size() > 1) {
			YoldaKit.add(cs[1], YoldaKit.label(ctx, "Önceki"), 0);
			java.util.List<View> rows = new java.util.ArrayList<>();
			for (int i = 1; i < l.size(); i++) {
				YoldaPlayHistory.Entry e = l.get(i);
				int pc = e.percent();
				rows.add(YoldaKit.row(ctx, icon(e.kind()), YoldaKit.accent(ctx), e.name(),
						e.kind() + " · " + YoldaPlayHistory.ago(e.at(), now) + ((pc >= 0) ? (" · %" + pc + " dinlendi") : ""),
						YoldaKit.round(ctx, R.drawable.yi_play, ((pc > 0) ? "Devam et: " : "Aç: ") + e.name(), YoldaKit.Kind.GHOST, 44,
								v -> play(a, e)), v -> play(a, e)));
			}
			YoldaKit.add(cs[1], YoldaKit.list(ctx, rows), 8);
		}
	}

	private static int icon(String kind) {
		if (kind == null) return R.drawable.yi_play;
		return switch (kind) {
			case "TV" -> R.drawable.yi_tv;
			case "Radyo" -> R.drawable.yi_live;
			case "Video", "YouTube" -> R.drawable.yi_youtube;
			default -> R.drawable.yi_music;
		};
	}

	/** Geçmişteki öğeyi aç: adresiyle (radyo dizini / yedek TV) ya da kütüphane kimliğiyle. */
	static void play(MainActivityDelegate a, YoldaPlayHistory.Entry e) {
		if (e.url() != null) {
			if (!e.isLive()) { // telefondaki video, podcast bölümü: kaldığı yerden
				var f = me.aap.fermata.media.radio.YoldaStreamItem.createFile(a.getLib(), e.url(), e.name(), e.isVideo(), null, e.isVideo() ? "Video" : "Podcast", e.durMs());
				f.getPrefs().setPositionPref(((e.posMs() > 5000) && ((e.durMs() <= 0) || (e.posMs() < e.durMs() - 10_000))) ? e.posMs() : 0);
				a.getBody().playItem(f);
				return;
			}
			a.getBody().playItem("TV".equals(e.kind())
					? me.aap.fermata.media.radio.YoldaStreamItem.createVideo(a.getLib(), e.url(), e.name())
					: me.aap.fermata.media.radio.YoldaStreamItem.create(a.getLib(), e.url(), e.name(), null, null));
			return;
		}
		if (e.id().startsWith("ytm://")) { // YouTube Music şarkısı kitaplıkta yok: son dinlenenlerden, sırasıyla sürer
			java.util.List<me.aap.fermata.media.yt.YtMusic.Track> rec = MusicFragment.recent(a.getContext());
			me.aap.fermata.media.yt.YtMusic.Track tr = MusicFragment.recentOf(a.getContext(), e.id());
			if (tr != null) MusicFragment.playTracks(a, rec, rec.indexOf(tr));
			else MusicFragment.playTracks(a, java.util.List.of(new me.aap.fermata.media.yt.YtMusic.Track(
					"https://music.youtube.com/watch?v=" + e.id().substring(6), e.name(), "", null, e.durMs() / 1000)), 0);
			return;
		}
		a.getLib().getItem(e.id()).main().onCompletion((it, err) -> {
			MediaLib.PlayableItem same = ((it == null) && "Radyo".equals(e.kind())) ? YoldaStations.byName(e.name()) : null;
			if (it instanceof MediaLib.PlayableItem pi) a.getBody().playItem(pi);
			else if (same != null) a.getBody().playItem(same); // liste yenilenmiş: aynı istasyonun yeni kaydı
			else YoldaStyle.toast(a.getContext(), e.name() + " bulunamadı");
		});
	}

	private static TextView text(Context ctx, String s, float size, boolean bold, int color) {
		TextView v = YoldaKit.whole(new TextView(ctx));
		v.setText(s);
		v.setTextSize(YoldaStyle.type(size) * YoldaStyle.textScale(ctx));
		v.setTextColor(color);
		if (bold) v.setTypeface(Typeface.DEFAULT_BOLD);
		return v;
	}

	private int dp(int v) {
		return Math.round(v * me.aap.fermata.ui.view.YoldaKit.density(this));
	}
}
