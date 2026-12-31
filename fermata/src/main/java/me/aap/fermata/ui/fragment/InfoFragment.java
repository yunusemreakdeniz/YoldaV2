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

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import me.aap.fermata.R;
import me.aap.fermata.ui.view.YoldaKit;
import me.aap.fermata.ui.view.YoldaStyle;

/**
 * Bilgi kartlarının sayfası (Döviz ve altın, Namaz vakitleri, Haberler): hangisi açılacağı {@link #mode}.
 * Veri arka planda yenilenir; satırlar en az 56dp; haberlerde satıra dokununca başlık okunur, basılı tutunca
 * haber tarayıcıda açılır.
 */
public class InfoFragment extends MainActivityFragment {
	public static final String FX = "fx", PRAYER = "prayer", NEWS = "news";
	/** Açılacak bilgi: FX, PRAYER ya da NEWS (kart açmadan önce yazılır). */
	public static volatile String mode = FX;
	private FrameLayout root;
	private YoldaStyle.Theme t;
	private boolean loading;
	private List<YoldaInfo.Rate> rates = new ArrayList<>();
	private List<YoldaInfo.Prayer> prayers = new ArrayList<>();
	private List<YoldaInfo.News> news = new ArrayList<>();

	@Override
	public int getFragmentId() {
		return R.id.yolda_info_fragment;
	}

	@Override
	public CharSequence getTitle() {
		return title(mode);
	}

	static String title(String m) {
		return switch (m) {
			case PRAYER -> "Namaz vakitleri";
			case NEWS -> "Haberler";
			default -> "Döviz ve altın";
		};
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
		load(false);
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
		if (!hidden) load(false);
	}

	private void load(boolean force) {
		Context app = requireContext().getApplicationContext();
		String m = mode;
		// önce önbellek (anında), sonra ağ
		rates = YoldaInfo.rates(app, false);
		prayers = YoldaInfo.prayers(app, false);
		news = YoldaInfo.news(app, false);
		if (loading) {
			render();
			return;
		}
		loading = true; // ilk çizimden önce: önbellek boşken yüklenirken "Veri alınamadı" görünüyordu
		render();
		me.aap.utils.app.App.get().execute(() -> {
			if (force) app.getSharedPreferences("yolda_info", Context.MODE_PRIVATE).edit()
					.remove("fx_at").remove("news_at").remove("pr_day").apply();
			switch (m) {
				case PRAYER -> YoldaInfo.prayers(app, true);
				case NEWS -> YoldaInfo.news(app, true);
				default -> YoldaInfo.rates(app, true);
			}
		}).onCompletion((r, err) -> me.aap.utils.app.App.get().getHandler().post(() -> {
			loading = false;
			if (!isAdded()) return;
			rates = YoldaInfo.rates(app, false);
			prayers = YoldaInfo.prayers(app, false);
			news = YoldaInfo.news(app, false);
			render();
		}));
	}

	private void render() {
		if ((root == null) || !isAdded()) return;
		Context ctx = requireContext();
		t = YoldaStyle.current(ctx);
		root.removeAllViews();
		LinearLayout col = YoldaKit.page(root, ctx);
		String src = switch (mode) {
			case PRAYER -> "Aladhan · Diyanet hesap yöntemi, bulunduğun yere göre";
			case NEWS -> "TRT Haber son dakika · Anadolu Ajansı";
			default -> YoldaInfo.fxFromTcmb(ctx) ? "TCMB günlük kurları (döviz satış) · Truncgil (altın)" : "Truncgil (döviz ve altın, satış)";
		};
		col.addView(YoldaKit.header(ctx, title(mode), loading ? "Yenileniyor…" : src,
				YoldaKit.round(ctx, R.drawable.yi_refresh, "Yenile", YoldaKit.Kind.GHOST, 52, v -> load(true))));
		switch (mode) {
			case PRAYER -> renderPrayer(ctx, col);
			case NEWS -> renderNews(ctx, col);
			default -> renderFx(ctx, col);
		}
	}

	private void empty(Context ctx, LinearLayout col) {
		YoldaKit.add(col, YoldaKit.emptyScene(ctx, switch (mode) {
			case PRAYER -> "prayer";
			case NEWS -> "news";
			default -> "fx";
		}, loading ? "Yükleniyor…" : "Veri alınamadı. İnternet bağlantısını kontrol et.",
				loading ? null : YoldaKit.pill(ctx, "Yenile", YoldaKit.Kind.PRIMARY, R.drawable.yi_refresh, v -> load(true))), 16);
	}

	private void renderFx(Context ctx, LinearLayout col) {
		if (rates.isEmpty()) {
			empty(ctx, col);
			return;
		}
		if (me.aap.fermata.ui.view.YoldaPane.wanted(ctx)) { // ortak camda: solda döviz, sağda altın; sürerken bir bakışta okunan büyük sayılar
			java.util.List<View> fx = new java.util.ArrayList<>(), gold = new java.util.ArrayList<>();
			for (YoldaInfo.Rate r : rates) {
				boolean au = r.name().toLowerCase(new java.util.Locale("tr")).contains("altın");
				LinearLayout w = YoldaKit.row(ctx, 0, 0, r.name(), "alış " + YoldaInfo.money(r.buy()), YoldaKit.one(ctx, YoldaInfo.money(r.sell()), 28, true, t.ink), null);
				w.setContentDescription(r.name() + " satış " + YoldaInfo.money(r.sell()) + ", alış " + YoldaInfo.money(r.buy()));
				(au ? gold : fx).add(w);
			}
			if (!fx.isEmpty()) {
				LinearLayout[] cs = YoldaKit.columns(col, 1, 1, 480);
				YoldaKit.add(cs[0], YoldaKit.label(ctx, "Döviz · satış"), 0);
				YoldaKit.add(cs[0], YoldaKit.list(ctx, fx), 4);
				YoldaKit.add(cs[1], YoldaKit.label(ctx, "Altın · satış"), 0);
				YoldaKit.add(cs[1], !gold.isEmpty() ? YoldaKit.list(ctx, gold) : noGold(ctx), 4);
				return;
			}
		}
		java.util.List<View> tiles = new java.util.ArrayList<>();
		for (YoldaInfo.Rate r : rates) {
			LinearLayout b = YoldaKit.card(ctx, 14, 20);
			b.addView(YoldaKit.label(ctx, r.name()));
			TextView v = YoldaKit.one(ctx, YoldaInfo.money(r.sell()), 26, true, t.ink);
			LinearLayout.LayoutParams vp = new LinearLayout.LayoutParams(-2, -2);
			vp.topMargin = YoldaKit.dp(ctx, 8);
			b.addView(v, vp);
			LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-2, -2);
			sp.topMargin = YoldaKit.dp(ctx, 4);
			b.addView(YoldaKit.one(ctx, "Satış · alış " + YoldaInfo.money(r.buy()), 12, false, t.muted), sp);
			b.setContentDescription(r.name() + " satış " + YoldaInfo.money(r.sell()) + ", alış " + YoldaInfo.money(r.buy()));
			tiles.add(b);
		}
		YoldaKit.add(col, new YoldaKit.AutoGrid(ctx, 150, 8, tiles), 16);
		boolean au = false;
		for (YoldaInfo.Rate r : rates) au |= r.name().toLowerCase(new java.util.Locale("tr")).contains("altın");
		if (!au) YoldaKit.add(col, noGold(ctx), 12);
	}

	/** Altın gelmediyse sayfa bunu söyler: "Döviz ve altın" başlığı altında sessizce eksik kalıyordu. */
	private View noGold(Context ctx) {
		return YoldaKit.note(ctx, R.drawable.yi_info, YoldaKit.accent(ctx), loading ? "Altın fiyatları yükleniyor…" : "Altın fiyatları şu an alınamadı. Sağ üstteki düğmeyle yeniden dene.");
	}

	private void renderPrayer(Context ctx, LinearLayout col) {
		if (prayers.isEmpty()) {
			empty(ctx, col);
			return;
		}
		Calendar c = Calendar.getInstance();
		int now = c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE);
		YoldaInfo.Prayer nx = YoldaInfo.next(prayers, now);
		LinearLayout[] cs = YoldaKit.columns(col, 1, 1, 480);
		if (nx != null) {
			LinearLayout hero = YoldaKit.tinted(ctx, YoldaKit.accent(ctx), 18);
			hero.addView(YoldaKit.label(ctx, "Sıradaki"));
			YoldaKit.add(hero, YoldaKit.one(ctx, nx.name(), 22, true, t.ink), 6);
			YoldaKit.add(hero, YoldaKit.big(ctx, nx.time(), "", 56), 4);
			YoldaKit.add(hero, YoldaKit.one(ctx, YoldaInfo.left(nx, now) + " kaldı", 15, true, YoldaKit.accent(ctx)), 4);
			YoldaKit.scene(hero, "prayer");
			YoldaKit.add(cs[0], hero, 0);
		}
		java.util.List<View> rows = new java.util.ArrayList<>();
		for (YoldaInfo.Prayer p : prayers) {
			boolean sel = (nx != null) && p.name().equals(nx.name());
			TextView tm = YoldaKit.one(ctx, p.time(), 22, true, sel ? YoldaKit.accent(ctx) : t.ink);
			LinearLayout r = YoldaKit.row(ctx, 0, 0, p.name(), sel ? "Sıradaki" : null, tm, null);
			r.setContentDescription(p.name() + " " + p.time() + (sel ? ", sıradaki" : ""));
			rows.add(r);
		}
		YoldaKit.add(cs[1], YoldaKit.list(ctx, rows), 0);
	}

	private void renderNews(Context ctx, LinearLayout col) {
		if (news.isEmpty()) {
			empty(ctx, col);
			return;
		}
		YoldaKit.add(col, YoldaKit.pill(ctx, YoldaSpeak.isSpeaking() ? "Okumayı durdur" : "İlk beş başlığı oku", YoldaKit.Kind.PRIMARY,
				R.drawable.yi_volume, v -> {
					if (YoldaSpeak.isSpeaking()) YoldaSpeak.stop();
					else YoldaSpeak.sayAlways(ctx, YoldaInfo.newsSpoken(news, 5));
				}), 16);
		java.util.List<View> rows = new java.util.ArrayList<>();
		for (YoldaInfo.News n : news) {
			LinearLayout r = YoldaKit.hbox(ctx);
			r.setMinimumHeight(YoldaKit.dp(ctx, 60));
			r.setPadding(0, YoldaKit.dp(ctx, 10), 0, YoldaKit.dp(ctx, 10));
			TextView tv = YoldaKit.text(ctx, n.title(), 16, true, t.ink);
			tv.setMaxLines(3);
			tv.setEllipsize(TextUtils.TruncateAt.END);
			r.addView(tv, new LinearLayout.LayoutParams(0, -2, 1f));
			if (!n.link().isEmpty()) {
				View open = YoldaKit.round(ctx, R.drawable.yi_globe, "Haberi aç", YoldaKit.Kind.GHOST, 44, v -> {
					YoldaStyle.haptic(v);
					HomeFragment.openWeb(getActivityDelegate(), n.link()); // Yolda'nın kendi tarayıcısı: Geri haberlere döner
				});
				LinearLayout.LayoutParams op = new LinearLayout.LayoutParams(YoldaKit.dp(ctx, 44), YoldaKit.dp(ctx, 44));
				op.leftMargin = YoldaKit.dp(ctx, 10);
				r.addView(open, op);
			}
			r.setClickable(true);
			r.setContentDescription(n.title() + ", dokun: sesli oku");
			r.setOnClickListener(v -> {
				YoldaStyle.haptic(v);
				if (YoldaSpeak.isSpeaking()) YoldaSpeak.stop();
				else YoldaSpeak.sayAlways(ctx, n.title());
			});
			rows.add(r);
		}
		YoldaKit.add(col, YoldaKit.list(ctx, rows), 12);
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
