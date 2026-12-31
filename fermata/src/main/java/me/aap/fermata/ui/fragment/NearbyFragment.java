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
import java.util.List;
import java.util.Locale;

import me.aap.fermata.R;
import me.aap.fermata.ui.view.YoldaKit;
import me.aap.fermata.ui.view.YoldaStyle;

/**
 * Yakın yerler sayfası: {@link #CHARGER} bulunduğun yerin çevresindeki şarj istasyonları (10 km),
 * {@link #PARK_DEST} son yol tarifi verilen yerin çevresindeki otoparklar (800 m). Her satırda uzaklık, bilgi
 * (ücret, kapasite, priz türü, güç) ve "Git".
 */
public class NearbyFragment extends MainActivityFragment {
	public static final String CHARGER = "charger", PARK_DEST = "park_dest", ROADWORKS = "roadworks";
	public static volatile String mode = CHARGER;
	/** Otopark aranacak yer (boşsa son gidilen yer). */
	@Nullable
	public static volatile String place;
	private FrameLayout root;
	private YoldaStyle.Theme t;
	private boolean loading;
	private String status = "";
	private List<YoldaNearby.Spot> spots = new ArrayList<>();
	/** Şarj kartı için son bulunanlar (kart yüzünde gösterilir). */
	static volatile List<YoldaNearby.Spot> lastChargers = new ArrayList<>();
	static volatile long lastChargersAt;

	@Override
	public int getFragmentId() {
		return R.id.yolda_nearby_fragment;
	}

	@Override
	public CharSequence getTitle() {
		return CHARGER.equals(mode) ? "Şarj istasyonları" : ROADWORKS.equals(mode) ? "Yol çalışmaları"
				: "Gideceğin yerdeki otoparklar";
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
		load();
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
		if (!hidden) load();
	}

	/** Gidilecek yer: verilen ya da son yol tarifi. */
	@Nullable
	static String destination(Context ctx) {
		String p = place;
		if ((p != null) && !p.isEmpty()) return p;
		List<String> r = NavFragment.recent(ctx);
		return r.isEmpty() ? null : r.get(0);
	}

	private void load() {
		if (loading) return;
		Context ctx = requireContext();
		boolean works = ROADWORKS.equals(mode); // yol çalışmaları: bulunduğun yerin 30 km çevresi
		boolean charger = CHARGER.equals(mode) || works;
		String dest = charger ? null : destination(ctx);
		double[] at0 = YoldaGuide.here(ctx);
		double la = (at0 == null) ? Double.NaN : at0[0], lo = (at0 == null) ? Double.NaN : at0[1];
		if (charger && (at0 != null)) YoldaGuide.refresh(ctx, () -> {
			if (isAdded() && !isHidden()) load();
		});
		if (!charger && (dest == null)) {
			status = "Önce Navigasyon'dan bir yere yol tarifi al; varacağın yerin otoparkları burada görünür.";
			spots = new ArrayList<>();
			render();
			return;
		}
		if (charger && Double.isNaN(la)) {
			status = "Konum henüz bilinmiyor; birkaç saniye sonra Yenile.";
			render();
			return;
		}
		loading = true;
		double head = YoldaGuide.heading();
		status = works ? "Yakındaki yol çalışmaları aranıyor…" : charger ? "Yakındaki şarj istasyonları aranıyor…"
				: ("“" + dest + "” çevresinde otopark aranıyor…");
		render();
		me.aap.utils.function.CheckedSupplier<List<YoldaNearby.Spot>, Throwable> job = () -> {
			if (works) return YoldaNearby.roadworks(la, lo, 30_000, 40);
			if (charger) return YoldaFar.byRoad(la, lo, head, YoldaRoute.avoid(ctx), YoldaNearby.find(la, lo, true, 10_000, 30));
			double[] at = YoldaNearby.geocode(dest, la, lo);
			if (at == null) return null;
			return YoldaNearby.find(at[0], at[1], false, 800, 30);
		};
		me.aap.utils.app.App.get().execute(job).onCompletion((l, err) -> me.aap.utils.app.App.get().getHandler().post(() -> {
			loading = false;
			if (!isAdded()) return;
			if (err != null) { // sebep günlüğe: araç logunda hangi sunucunun / neden düştüğü görünsün
				me.aap.fermata.ui.fragment.YoldaLog.add((works ? "Yol çalışmaları" : charger ? "Şarj istasyonları" : "Otoparklar")
						+ " alınamadı: " + err.getClass().getSimpleName() + ((err.getMessage() != null) ? (" · " + err.getMessage()) : ""));
				status = "Alınamadı (internet ya da harita sunucusu); Yenile ile tekrar dene.";
				spots = new ArrayList<>();
			} else if (l == null) {
				status = "“" + dest + "” haritada bulunamadı.";
				spots = new ArrayList<>();
			} else {
				spots = l;
				status = works ? (l.isEmpty() ? "30 km içinde haritada işaretli yol çalışması yok." : (l.size() + " yol çalışması · OpenStreetMap"))
						: l.isEmpty() ? (charger ? "10 km içinde şarj istasyonu bulunamadı." : "800 m içinde otopark bulunamadı.")
						: (l.size() + (charger ? " şarj istasyonu" : (" otopark · " + dest)));
				if (charger && !works) {
					lastChargers = l;
					lastChargersAt = System.currentTimeMillis();
				}
			}
			render();
		}));
	}

	private void render() {
		if ((root == null) || !isAdded()) return;
		Context ctx = requireContext();
		t = YoldaStyle.current(ctx);
		root.removeAllViews();
		LinearLayout col = YoldaKit.page(root, ctx);
		String kind = CHARGER.equals(mode) ? "charger" : ROADWORKS.equals(mode) ? "traffic" : "park";
		int icon = CHARGER.equals(mode) ? R.drawable.yi_ev : ROADWORKS.equals(mode) ? R.drawable.yi_work : R.drawable.yi_parking;
		int color = CHARGER.equals(mode) ? YoldaKit.GOOD : ROADWORKS.equals(mode) ? YoldaKit.WARN : 0xFF60A5FA;
		col.addView(YoldaKit.header(ctx, getTitle().toString(), loading ? "Aranıyor…" : (spots.isEmpty() ? "OpenStreetMap · yakınındakiler" : status),
				YoldaKit.round(ctx, R.drawable.yi_refresh, "Yenile", YoldaKit.Kind.GHOST, 52, v -> load())));
		if (spots.isEmpty()) {
			YoldaKit.add(col, YoldaKit.emptyScene(ctx, kind, loading ? "Yakındaki yerler aranıyor…" : ((status.isEmpty()) ? "Sonuç yok" : status),
					loading ? null : YoldaKit.pill(ctx, "Yenile", YoldaKit.Kind.PRIMARY, R.drawable.yi_refresh, v -> load())), 16);
		} else {
			YoldaNearby.Spot first = spots.get(0);
			LinearLayout[] cs = YoldaKit.columns(col, 1, 1.1f);
			LinearLayout hero = YoldaKit.tinted(ctx, color, 18);
			hero.addView(YoldaKit.label(ctx, "En yakın"));
			TextView hn = YoldaKit.text(ctx, first.name(), 22, true, t.ink);
			hn.setMaxLines(2);
			hn.setEllipsize(TextUtils.TruncateAt.END);
			YoldaKit.add(hero, hn, 6);
			YoldaKit.add(hero, YoldaKit.big(ctx, YoldaPlaceSuggest.distance(first.meters()), "", 34), 8);
			String about = far(first);
			if (!about.isEmpty()) {
				TextView in = YoldaKit.text(ctx, about, 13, false, t.muted);
				in.setMaxLines(2);
				in.setEllipsize(TextUtils.TruncateAt.END);
				YoldaKit.add(hero, in, 4);
			}
			YoldaKit.add(hero, YoldaKit.pill(ctx, "Yol tarifi", YoldaKit.Kind.PRIMARY, R.drawable.yi_nav, v -> go(ctx, first)), 14);
			YoldaKit.scene(hero, kind);
			YoldaKit.add(cs[0], hero, 0);
			if (spots.size() > 1) {
				YoldaKit.add(cs[1], YoldaKit.label(ctx, "Diğerleri · " + (spots.size() - 1)), 0);
				java.util.List<View> rows = new java.util.ArrayList<>();
				for (int i = 1; i < spots.size(); i++) {
					YoldaNearby.Spot s = spots.get(i);
					String more = far(s), sub = YoldaPlaceSuggest.distance(s.meters()) + (more.isEmpty() ? "" : (" · " + more));
					rows.add(YoldaKit.row(ctx, icon, color, s.name(), sub,
							YoldaKit.round(ctx, R.drawable.yi_nav, "Git: " + s.name(), YoldaKit.Kind.GHOST, 44, v -> go(ctx, s)), v -> go(ctx, s)));
				}
				YoldaKit.add(cs[1], YoldaKit.list(ctx, rows), 8);
			}
		}
		YoldaKit.add(col, YoldaKit.one(ctx, "Veri: OpenStreetMap katkıcıları (ODbL)", 12, false, t.muted), 16);
	}

	/** Bilgi satırı; şarj istasyonlarında başında yolla süresi (otopark hedefin çevresinde aranır, oraya süre yazılmaz). */
	private static String far(YoldaNearby.Spot s) {
		if (!CHARGER.equals(mode)) return s.info();
		return YoldaFar.how(s) + (s.info().isEmpty() ? "" : (" · " + s.info()));
	}

	private static void go(Context ctx, YoldaNearby.Spot s) {
		NavFragment.navigateTo(ctx, String.format(Locale.ROOT, "%.6f,%.6f", s.lat(), s.lon()), false);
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
