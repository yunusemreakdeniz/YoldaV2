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
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.text.SimpleDateFormat;
import java.util.Locale;

import me.aap.fermata.R;
import me.aap.fermata.ui.view.YoldaKit;
import me.aap.fermata.ui.view.YoldaStyle;

/**
 * Hava durumu (uygulama içi, tarayıcı değil): şimdiki hava, hissedilen, nem, rüzgâr, gün doğumu / batımı;
 * 24 saatlik kaydırılabilir şerit; 7 günlük liste. Open-Meteo; 15 dakika saklanır, "Yenile" ile hemen.
 */
public class WeatherFragment extends MainActivityFragment {
	private FrameLayout root;
	private YoldaStyle.Theme t;
	/** Hava kartının "Rota havası" düğmesiyle açıldı: rota bölümü sayfanın en üstünde. */
	public static boolean showRoute;
	private final Runnable routeListener = () -> {
		if (isAdded() && !isHidden()) render();
	};
	@Nullable
	private YoldaWeather.Detail data;
	private boolean loading;
	private String error;

	@Override
	public int getFragmentId() {
		return R.id.yolda_weather_fragment;
	}

	@Override
	public CharSequence getTitle() {
		return "Hava durumu";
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
	public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
													 @Nullable Bundle savedInstanceState) {
		root = new FrameLayout(requireContext());
		YoldaRouteWeather.addListener(routeListener);
		load(false);
		return root;
	}

	@Override
	public void onDestroyView() {
		YoldaRouteWeather.removeListener(routeListener);
		showRoute = false;
		super.onDestroyView();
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
		else showRoute = false; // sonraki açılışta rota en üstte kalmasın (yalnız kartın Rota havası düğmesiyle)
	}

	private static final String OFFLINE = "Hava durumu alınamadı. İnternet bağlantısını kontrol et.";

	private void load(boolean force) {
		if (getContext() == null) return; // sayfa etkinliğe bağlı değil (kurulumu yarım kaldı)
		loading = true;
		error = null;
		render();
		YoldaWeather.detail(requireContext(), force).main().onCompletion((d, err) -> {
			loading = false;
			if (d != null) data = d;
			else error = OFFLINE;
			if (isAdded()) render();
		});
	}

	/** Testler için: internet yokken görünen hâl. */
	public void failForTest() {
		data = null;
		loading = false;
		error = OFFLINE;
		render();
	}

	/** Testler için. */
	@Nullable
	public YoldaWeather.Detail getData() {
		return data;
	}

	/** Rota boyunca hava: her durak (varış saati, yer, km, durum); dikkat gereken duraklar turuncu. */
	private View routeSection(Context ctx, YoldaRouteWeather.Route rw) {
		LinearLayout sec = YoldaKit.section(ctx, "Rota boyunca · " + rw.to() + " · " + YoldaDriveCore.duration(rw.durationMs()));
		for (int i = 0; i < rw.stops().size(); i++) {
			YoldaRouteWeather.Stop st = rw.stops().get(i);
			int hz = YoldaRouteWeather.hazard(st.code(), st.temp());
			int col = (hz >= 2) ? YoldaKit.WARN : (hz == 1) ? rain(ctx) : t.ink;
			LinearLayout r = YoldaKit.hbox(ctx);
			r.setMinimumHeight(dp(48));
			r.setGravity(Gravity.CENTER_VERTICAL);
			r.addView(YoldaKit.one(ctx, YoldaRouteWeather.hhmm(st.etaMs()), 15, true, t.ink), new LinearLayout.LayoutParams(dp(56), -2));
			String km = (i == 0) ? "çıkış" : (i == rw.stops().size() - 1) ? "varış" : (st.km() + " km");
			TextView pl = YoldaKit.one(ctx, st.place() + " · " + km, 15, true, t.ink);
			r.addView(pl, new LinearLayout.LayoutParams(0, -2, 1f));
			TextView cd = YoldaKit.one(ctx, YoldaWeather.emoji(st.code()) + " " + YoldaRouteWeather.cond(st.code(), st.temp()), 15, true, col);
			cd.setGravity(Gravity.END);
			LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(-2, -2);
			cl.leftMargin = dp(8);
			r.addView(cd, cl);
			r.setContentDescription("Saat " + YoldaRouteWeather.hhmm(st.etaMs()) + ", " + st.place() + ", " + km + ", "
					+ YoldaRouteWeather.cond(st.code(), st.temp()));
			YoldaKit.add(sec, r, (i == 0) ? 8 : 2);
		}
		YoldaKit.add(sec, YoldaKit.label(ctx, "Tahmini saat · yarım saatte bir yenilenir"), 6);
		return sec;
	}

	private void render() {
		if ((root == null) || !isAdded()) return;
		Context ctx = requireContext();
		t = YoldaStyle.current(ctx);
		root.removeAllViews();
		LinearLayout col = YoldaKit.page(root, ctx);
		YoldaWeather.Detail d = data;

		View refresh = YoldaKit.round(ctx, R.drawable.yi_refresh, loading ? "Yükleniyor" : "Hava durumunu yenile", YoldaKit.Kind.GHOST, 48, v -> {
			if (!loading) load(true);
		});
		View head = YoldaKit.header(ctx, (d != null) ? d.place() : "Hava durumu",
				loading ? "Yükleniyor…" : ((d != null) ? "Open-Meteo · bulunduğun yer" : null), refresh);
		col.addView(head);
		if (d == null) {
			YoldaKit.add(col, YoldaKit.emptyScene(ctx, "weather", (error != null) ? error : "Hava durumu alınıyor…",
					(error != null) ? YoldaKit.pill(ctx, "Yeniden dene", YoldaKit.Kind.PRIMARY, R.drawable.yi_refresh, v -> load(true)) : null));
			return;
		}
		YoldaRouteWeather.Route rw = YoldaRouteWeather.current();
		boolean routeTop = showRoute && (rw != null);
		if (routeTop) YoldaKit.add(col, routeSection(ctx, rw), 4);
		LinearLayout[] cs = YoldaKit.columns(col, 1.1f, 1f);
		LinearLayout left = cs[0], right = cs[1];
		if ((rw != null) && !routeTop) YoldaKit.add(right, routeSection(ctx, rw), 0);

		// Şimdi: büyük sıcaklık, durum, en yüksek / en düşük; altında üç değer kutusu ve UV / hava kalitesi rozetleri
		LinearLayout now = YoldaKit.card(ctx, 18, 24);
		LinearLayout top = YoldaKit.hbox(ctx);
		boolean narrow = YoldaStyle.widthDp(ctx) < 400; // dar telefonda "10°" yerine "1…" kalıyordu
		// kartlardaki hava resmiyle aynı çizim (emoji telefondan telefona değişiyordu)
		top.addView(new me.aap.fermata.ui.view.YoldaHeroArt.Weather(ctx, d.code(), YoldaWeather.nightNow()),
				new LinearLayout.LayoutParams(dp(narrow ? 60 : 84), dp(narrow ? 49 : 68)));
		LinearLayout bt = YoldaKit.vbox(ctx);
		TextView temp = YoldaKit.one(ctx, d.temp() + "°", narrow ? 48 : 60, false, t.ink);
		YoldaKit.shrinkable(temp);
		temp.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
		bt.addView(temp);
		// durum ve hissedilen ayrı satırda: dar telefonda "Çisenti · hissedilen" üç satıra bölünüp değer kesiliyordu
		TextView cond = YoldaKit.text(ctx, YoldaWeather.text(d.code()), 16, true, t.ink);
		cond.setMaxLines(2);
		bt.addView(cond);
		TextView feels = YoldaKit.one(ctx, "Hissedilen " + d.feels() + "°", 14, false, t.muted); // değer tek başına alt satıra düşmesin
		YoldaKit.shrinkable(feels);
		bt.addView(feels, new LinearLayout.LayoutParams(-1, -2));
		LinearLayout.LayoutParams btl = new LinearLayout.LayoutParams(0, -2, 1f);
		btl.leftMargin = dp(narrow ? 8 : 14);
		top.addView(bt, btl);
		if (!d.days().isEmpty()) {
			YoldaWeather.Day today = d.days().get(0);
			TextView hl = YoldaKit.text(ctx, "En yüksek " + today.max() + "°\nEn düşük " + today.min() + "°", 13, false, t.muted);
			hl.setGravity(Gravity.END);
			top.addView(hl);
		}
		now.addView(top);
		YoldaKit.add(now, YoldaKit.grid(ctx, 8, mini(ctx, "Rüzgâr", d.wind() + " km/s"), mini(ctx, "Nem", "%" + d.humidity()),
				mini(ctx, d.sunset().isEmpty() ? "Hissedilen" : "Batış", d.sunset().isEmpty() ? (d.feels() + "°") : d.sunset())), 14);
		LinearLayout badges = YoldaKit.hbox(ctx);
		double uv = YoldaWeather.uvNow();
		if (uv >= 1) {
			long ur = Math.round(uv);
			View b = badge(ctx, "UV " + ur + " · " + YoldaWeather.uvText(uv), YoldaWeather.uvColor(uv));
			b.setContentDescription("UV indeksi " + ur + ", " + YoldaWeather.uvText(uv) + ((ur >= 6) ? ", güneş gözlüğü ve gölge önerilir" : ""));
			badges.addView(b);
		}
		if (d.aqi() >= 0) {
			View b = badge(ctx, "Hava kalitesi · " + YoldaWeather.aqiText(d.aqi()), YoldaWeather.aqiColor(d.aqi()));
			b.setContentDescription("Hava kalitesi " + YoldaWeather.aqiText(d.aqi()) + ", indeks " + d.aqi());
			LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(-2, -2);
			if (badges.getChildCount() > 0) bl.leftMargin = dp(8);
			badges.addView(b, bl);
		}
		if (badges.getChildCount() > 0) YoldaKit.add(now, badges, 12);
		now.setContentDescription("Şimdi " + d.temp() + " derece, " + YoldaWeather.text(d.code()) + ", hissedilen " + d.feels());
		left.addView(now);

		// Sürüş riski (saatlik tahminden)
		YoldaWeather.Now wn = YoldaWeather.cachedNow();
		String al = (wn != null) ? YoldaWeather.driveAlert(wn) : "";
		if (!al.isEmpty()) YoldaKit.add(left, YoldaKit.note(ctx, R.drawable.yi_radar, YoldaKit.WARN, "Yolda: " + al), 12);

		// Saatlik
		if (!d.hours().isEmpty()) {
			LinearLayout hs = YoldaKit.section(ctx, "Saatlik");
			LinearLayout hours = YoldaKit.hbox(ctx);
			boolean anyPop = false; // yağış yazısı olmayan saatin kutusu kısa kalmasın
			for (YoldaWeather.HourD h : d.hours()) anyPop |= h.pop() > 0;
			for (YoldaWeather.HourD h : d.hours()) {
				LinearLayout c = YoldaKit.card(ctx, 10, 16);
				c.setGravity(Gravity.CENTER_HORIZONTAL);
				c.setMinimumWidth(dp(62));
				TextView hm = YoldaKit.one(ctx, h.time(), 13, false, t.muted);
				hm.setGravity(Gravity.CENTER);
				c.addView(hm);
				View ic = new me.aap.fermata.ui.view.YoldaHeroArt.Weather(ctx, h.code(), YoldaWeather.nightAt(h.time(), d.sunrise(), d.sunset()));
				LinearLayout.LayoutParams il = new LinearLayout.LayoutParams(dp(38), dp(30));
				il.topMargin = dp(4);
				c.addView(ic, il);
				TextView tt = YoldaKit.one(ctx, h.temp() + "°", 16, true, t.ink);
				LinearLayout.LayoutParams tl = new LinearLayout.LayoutParams(-2, -2);
				tl.topMargin = dp(4);
				c.addView(tt, tl);
				if (anyPop) {
					TextView pp = YoldaKit.one(ctx, "%" + h.pop(), 12, true, rain(ctx));
					pp.setGravity(Gravity.CENTER);
					if (h.pop() <= 0) pp.setVisibility(View.INVISIBLE);
					c.addView(pp);
				}
				c.setContentDescription("Saat " + h.time() + ", " + h.temp() + " derece" + ((h.pop() > 0) ? (", yağış yüzde " + h.pop()) : ""));
				LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
				if (hours.getChildCount() > 0) lp.leftMargin = dp(8);
				hours.addView(c, lp);
			}
			android.widget.HorizontalScrollView hsv = new android.widget.HorizontalScrollView(ctx);
			hsv.setHorizontalScrollBarEnabled(false);
			hsv.addView(hours);
			YoldaKit.add(hs, hsv, 8);
			YoldaKit.add(left, hs, 16);
		}

		// 7 gün: gün adı, simge, en düşük, aralık çubuğu, en yüksek
		LinearLayout ds = YoldaKit.section(ctx, d.days().size() + " gün");
		int lo = Integer.MAX_VALUE, hi = Integer.MIN_VALUE;
		for (YoldaWeather.Day day : d.days()) {
			lo = Math.min(lo, day.min());
			hi = Math.max(hi, day.max());
		}
		float span = Math.max(1, hi - lo);
		SimpleDateFormat in = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);
		SimpleDateFormat out = new SimpleDateFormat("EEEE", new Locale("tr"));
		java.util.List<View> rows = new java.util.ArrayList<>();
		for (int i = 0; i < d.days().size(); i++) {
			YoldaWeather.Day day = d.days().get(i);
			String name;
			if (i == 0) name = "Bugün";
			else if (i == 1) name = "Yarın";
			else {
				try {
					name = out.format(in.parse(day.date()));
					name = Character.toUpperCase(name.charAt(0)) + name.substring(1);
				} catch (Exception ex) {
					name = day.date();
				}
			}
			LinearLayout r = YoldaKit.hbox(ctx);
			r.setMinimumHeight(dp(46));
			r.addView(YoldaKit.one(ctx, name, 15, true, t.ink), new LinearLayout.LayoutParams(dp(92), -2));
			r.addView(new me.aap.fermata.ui.view.YoldaHeroArt.Weather(ctx, day.code(), false), new LinearLayout.LayoutParams(dp(30), dp(24)));
			TextView mn = YoldaKit.one(ctx, day.min() + "°", 14, false, t.muted);
			mn.setGravity(Gravity.END);
			r.addView(mn, new LinearLayout.LayoutParams(dp(36), -2));
			LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(0, dp(6), 1f);
			bl.leftMargin = bl.rightMargin = dp(10);
			r.addView(range(ctx, (day.min() - lo) / span, (day.max() - lo) / span), bl);
			r.addView(YoldaKit.one(ctx, day.max() + "°", 15, true, t.ink), new LinearLayout.LayoutParams(dp(36), -2));
			r.setContentDescription(name + ", " + YoldaWeather.text(day.code()) + ", en yüksek " + day.max() + ", en düşük "
					+ day.min() + ((day.pop() > 0) ? (", yağış yüzde " + day.pop()) : ""));
			rows.add(r);
		}
		YoldaKit.add(ds, YoldaKit.list(ctx, rows), 8);
		right.addView(ds);
		YoldaKit.add(col, YoldaKit.text(ctx, "Kaynak: Open-Meteo", 12, false, t.muted), 16);
	}

	private View mini(Context ctx, String k, String v) {
		LinearLayout b = YoldaKit.vbox(ctx);
		b.setBackground(YoldaKit.fill(ctx, 0x33000000, 14));
		b.setPadding(dp(10), dp(10), dp(10), dp(10));
		b.addView(YoldaKit.label(ctx, k));
		TextView vv = YoldaKit.one(ctx, v, 16, true, t.ink);
		YoldaKit.shrinkable(vv); // dar telefonda "10 km…" diye kesiliyordu: önce küçülsün
		LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
		lp.topMargin = dp(4);
		b.addView(vv, lp);
		b.setContentDescription(k + " " + v);
		return b;
	}

	private View badge(Context ctx, String s, int color) {
		TextView b = YoldaKit.one(ctx, s, 13, true, color | 0xFF000000);
		b.setPadding(dp(10), dp(6), dp(10), dp(6));
		b.setBackground(YoldaKit.fill(ctx, (color & 0x00FFFFFF) | 0x29000000, 999));
		return b;
	}

	/** Yağış rengi: açık mavi; Liquid Metal'de metalin açık tonu. */
	private static int rain(Context ctx) {
		return me.aap.fermata.ui.view.YoldaMetal.on(ctx) ? me.aap.fermata.ui.view.YoldaMetal.tone(ctx).hi() : 0xFF7DD3FC;
	}

	/** Gün aralığı çubuğu: tüm günlerin en düşüğü–en yükseği içinde o günün aralığı. */
	private View range(Context ctx, float from, float to) {
		FrameLayout f = new FrameLayout(ctx);
		f.setBackground(YoldaKit.fill(ctx, 0x1FFFFFFF, 999));
		View seg = new View(ctx);
		android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable(
				android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT, me.aap.fermata.ui.view.YoldaMetal.on(ctx) ? new int[]{me.aap.fermata.ui.view.YoldaMetal.tone(ctx).lo(), me.aap.fermata.ui.view.YoldaMetal.tone(ctx).hi()} : new int[]{0xFF7DD3FC, 0xFFFCD34D});
		g.setCornerRadius(dp(999));
		seg.setBackground(g);
		f.addView(seg, new FrameLayout.LayoutParams(0, -1));
		f.addOnLayoutChangeListener((v, l, tp, r, b, ol, ot, or, ob) -> {
			int w = r - l;
			FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) seg.getLayoutParams();
			int x = Math.round(w * Math.max(0, from)), ww = Math.max(dp(6), Math.round(w * (Math.min(1, to) - Math.max(0, from))));
			if ((lp.leftMargin != x) || (lp.width != ww)) {
				lp.leftMargin = x;
				lp.width = ww;
				seg.post(() -> seg.setLayoutParams(lp));
			}
		});
		f.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
		return f;
	}

	private int dp(int v) {
		return Math.round(v * me.aap.fermata.ui.view.YoldaKit.density(this));
	}
}
