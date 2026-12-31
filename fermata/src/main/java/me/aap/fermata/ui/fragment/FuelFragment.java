package me.aap.fermata.ui.fragment;

import android.content.Context;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;
import java.util.Locale;

import me.aap.fermata.R;
import me.aap.fermata.ui.view.YoldaKit;
import me.aap.fermata.ui.view.YoldaStyle;

/**
 * Akaryakıt sayfası (Akaryakıt kartına dokununca): benzin, motorin, LPG Türkiye ortalaması ve haftalık değişim;
 * yakıt türü ve tüketim seçimi; 100 km ve son yolculuğun yakıt maliyeti; en yakın benzinliğe yol tarifi.
 */
public class FuelFragment extends MainActivityFragment {
	private static final String[] TYPES = {"gasoline", "diesel", "lpg"};
	private FrameLayout root;
	private YoldaStyle.Theme t;
	private boolean loading;

	@Override
	public int getFragmentId() {
		return R.id.yolda_fuel_fragment;
	}

	@Override
	public CharSequence getTitle() {
		return "Akaryakıt";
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
		if (!hidden) {
			render();
			load(false);
		}
	}

	private void load(boolean force) {
		if (loading) return;
		loading = true;
		Context app = requireContext().getApplicationContext();
		me.aap.utils.function.CheckedSupplier<YoldaFuel.Prices, Throwable> job = () -> {
			YoldaFuelLocal.refresh(app, force); // bulunduğun il / ilçe fiyatı (Opet), alınamazsa ortalama
			return YoldaFuel.refresh(app, force);
		};
		me.aap.utils.app.App.get().execute(job).onCompletion((p, err) -> me.aap.utils.app.App.get().getHandler().post(() -> {
			loading = false;
			render();
		}));
	}

	/** "2027-01-01…" → "01.01.2027"; boşsa boş. */
	private static String day(String d) {
		return (d.length() < 10) ? "" : (d.substring(8, 10) + "." + d.substring(5, 7) + "." + d.substring(0, 4));
	}

	private void render() {
		if ((root == null) || !isAdded()) return;
		Context ctx = requireContext();
		t = YoldaStyle.current(ctx);
		root.removeAllViews();
		LinearLayout col = YoldaKit.page(root, ctx);
		YoldaFuel.Prices p = YoldaFuel.cached(ctx);
		String type = YoldaFuel.type(ctx);
		String when = "";
		if ((p != null) && (p.fetchedAt().length() >= 10)) when = day(p.fetchedAt());
		String own = (p == null) ? "" : day(YoldaFuelLocal.date(ctx, type, p));
		String src = (p == null) ? (loading ? "Fiyatlar alınıyor…" : "")
				: (YoldaFuelLocal.price(ctx, type, p)[1] + (own.isEmpty() ? "" : (" · " + own)));
		col.addView(YoldaKit.header(ctx, "Akaryakıt", src,
				YoldaKit.round(ctx, R.drawable.yi_refresh, loading ? "Yenileniyor" : "Fiyatları yenile", YoldaKit.Kind.GHOST, 48, v -> load(true))));

		if (p == null) {
			YoldaKit.add(col, YoldaKit.emptyScene(ctx, "fuel", loading ? "Fiyatlar alınıyor…" : "Fiyatlar alınamadı. İnternet bağlantısını kontrol et.",
					loading ? null : YoldaKit.pill(ctx, "Yeniden dene", YoldaKit.Kind.PRIMARY, R.drawable.yi_refresh, v -> load(true))));
		} else {
			LinearLayout[] cs = YoldaKit.columns(col, 1f, 1f, 480);
			// Yakıt türleri: seçili olan vurgulu, dokununca seçilir
			LinearLayout types = YoldaKit.vbox(ctx);
			for (String ty : TYPES) {
				boolean sel = ty.equals(type);
				double tp = (double) YoldaFuelLocal.price(ctx, ty, p)[0];
				double dv = YoldaFuelLocal.change(ctx, ty, p);
				String ch = YoldaFuel.change(dv);
				LinearLayout r = YoldaKit.hbox(ctx);
				r.setPadding(dp(16), dp(10), dp(16), dp(10));
				r.setMinimumHeight(dp(68));
				YoldaKit.select(r, sel);
				LinearLayout tl = YoldaKit.vbox(ctx);
				tl.addView(YoldaKit.one(ctx, YoldaFuel.label(ty), 16, true, t.ink));
				TextView cv = YoldaKit.one(ctx, !ch.isEmpty() ? (ch + " ₺ son değişim") : Double.isNaN(dv) ? "Litre fiyatı" : "Değişim yok", 13, true,
						ch.startsWith("▲") ? YoldaKit.BAD : ch.startsWith("▼") ? YoldaKit.GOOD : t.muted);
				YoldaKit.shrinkable(cv);
				LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(-1, -2);
				cl.topMargin = dp(3);
				tl.addView(cv, cl);
				r.addView(tl, new LinearLayout.LayoutParams(0, -2, 1f));
				r.addView(YoldaKit.big(ctx, YoldaFuel.money(tp).replace(" ₺", "").replace("₺", "").trim(), "₺/L", 26));
				r.setClickable(true);
				r.setContentDescription(YoldaFuel.label(ty) + " " + YoldaFuel.money(tp) + (sel ? ", seçili" : ", seç"));
				r.setOnClickListener(v -> {
					YoldaStyle.haptic(v);
					YoldaFuel.setType(ctx, ty);
					draft = Double.NaN;
					render();
				});
				YoldaKit.add(types, r, YoldaStyle.gap(ctx, 8));
			}
			cs[0].addView(types);

			// Yol maliyeti ve tüketim
			Object[] cur = YoldaFuelLocal.price(ctx, type, p);
			double per = YoldaFuel.consumption(ctx), price = (double) cur[0];
			LinearLayout cost = YoldaKit.card(ctx);
			cost.addView(YoldaKit.label(ctx, "Yol maliyeti · " + YoldaFuel.label(type)));
			LinearLayout hr = YoldaKit.hbox(ctx);
			hr.setGravity(Gravity.BOTTOM);
			hr.addView(YoldaKit.one(ctx, "100 km", 15, false, t.muted));
			TextView money = YoldaKit.one(ctx, YoldaFuel.money(YoldaFuel.cost(100_000, per, price)), 30, true, t.ink);
			LinearLayout.LayoutParams ml = new LinearLayout.LayoutParams(-2, -2);
			ml.leftMargin = dp(8);
			hr.addView(money, ml);
			YoldaKit.add(cost, hr, 6);
			List<YoldaRadar.TripItem> trips = YoldaRadar.tripItems(ctx);
			if (!trips.isEmpty()) {
				YoldaRadar.TripItem last = trips.get(0);
				String rt = last.route().isEmpty() ? "Son yolculuk" : last.route();
				TextView lt = YoldaKit.text(ctx, rt + " · " + String.format(new Locale("tr"), "%.1f km", last.rec().meters() / 1000f)
						+ " ≈ " + YoldaFuel.money(YoldaFuel.cost(last.rec().meters(), per, price)), 14, false, t.muted);
				YoldaKit.add(cost, lt, 4);
			}
			LinearLayout adj = YoldaKit.hbox(ctx);
			LinearLayout al = YoldaKit.vbox(ctx);
			al.addView(YoldaKit.one(ctx, "Aracının tüketimi", 13, false, t.muted));
			TextView pv = YoldaKit.one(ctx, fmt(per) + " L / 100 km", 17, true, t.ink);
			YoldaKit.shrinkable(pv);
			al.addView(pv, new LinearLayout.LayoutParams(-1, -2));
			adj.addView(al, new LinearLayout.LayoutParams(0, -2, 1f));
			View minus = YoldaKit.round(ctx, R.drawable.yi_down, "Tüketimi azalt", YoldaKit.Kind.GHOST, 48, v -> {
				YoldaFuel.setConsumption(ctx, per - 0.5);
				render();
			});
			View plus = YoldaKit.round(ctx, R.drawable.yi_up, "Tüketimi artır", YoldaKit.Kind.GHOST, 48, v -> {
				YoldaFuel.setConsumption(ctx, per + 0.5);
				render();
			});
			adj.addView(minus);
			LinearLayout.LayoutParams pl = new LinearLayout.LayoutParams(dp(48), dp(48));
			pl.leftMargin = dp(8);
			adj.addView(plus, pl);
			YoldaKit.add(cost, adj, 12);
			cs[1].addView(cost);

			// Dağıtıcı fiyatları ve pompadaki fiyat
			YoldaFuelLocal.Local loc = YoldaFuelLocal.cached(ctx);
			String il = (loc != null) ? (" · " + loc.province()) : "";
			LinearLayout dist = YoldaKit.section(ctx, "Dağıtıcı fiyatları" + il);
			YoldaKit.add(dist, YoldaKit.grid(ctx, 8,
					YoldaKit.pill(ctx, "Opet", YoldaKit.Kind.GHOST, 0, v -> HomeFragment.openWeb(getActivityDelegate(), YoldaFuelLocal.OPET_PAGE)),
					YoldaKit.pill(ctx, "Petrol Ofisi", YoldaKit.Kind.GHOST, 0, v -> HomeFragment.openWeb(getActivityDelegate(), YoldaFuelLocal.PO_PAGE))), 8);
			YoldaKit.add(cs[1], dist);
		}

		// Eylemler
		String ty0 = YoldaFuel.type(ctx);
		boolean hasManual = !Double.isNaN(YoldaFuelLocal.manual(ctx, ty0));
		View near = YoldaKit.pill(ctx, "En yakın istasyon", YoldaKit.Kind.PRIMARY, R.drawable.yi_nav,
				v -> NavFragment.navigateTo(ctx, "benzin istasyonu", false));
		View man = YoldaKit.pill(ctx, hasManual ? ("Pompa: " + YoldaFuel.money(YoldaFuelLocal.manual(ctx, ty0))) : "Fiyat gir",
				YoldaKit.Kind.GHOST, me.aap.fermata.ui.view.YoldaPane.wanted(ctx) ? R.drawable.yi_edit : 0, v -> {
					draft = !Double.isNaN(draft) ? Double.NaN : hasManual ? YoldaFuelLocal.manual(ctx, ty0)
							: (p != null) ? (double) YoldaFuelLocal.price(ctx, ty0, p)[0] : 45;
					render();
				}); // dikey telefonda simgeye yer yok, yazı kesiliyordu
		man.setContentDescription(hasManual ? "Pompadaki fiyat " + YoldaFuel.money(YoldaFuelLocal.manual(ctx, ty0)) + ", değiştir ya da sil"
				: "Pompadaki " + YoldaFuel.label(ty0).toLowerCase(new Locale("tr")) + " fiyatını gir");
		YoldaKit.add(col, YoldaKit.actions(ctx, near, man), 16);
		if (!Double.isNaN(draft)) YoldaKit.add(col, pumpEditor(ctx, ty0, hasManual), 10);

		// Kaynak (lisans gereği görünür)
		TextView srcNote = YoldaKit.text(ctx, "İl / ilçe benzin ve motorin: Opet'in fiyat servisi (alınamazsa il ortalaması). Ortalama ve LPG: "
				+ YoldaFuel.ATTRIBUTION + (when.isEmpty() ? "" : (" · " + when)) + ". İstasyon fiyatları farklı olabilir.", 12, false, t.muted);
		YoldaKit.add(col, srcNote, 16);
	}

	/** Girilmekte olan pompa fiyatı; giriş kapalıyken NaN. */
	private double draft = Double.NaN;

	/** Pompadaki fiyat: yazmadan, bilinen fiyattan başlayıp − / + ile (açılır pencere yok). */
	private View pumpEditor(Context ctx, String ty0, boolean has) {
		LinearLayout c = YoldaKit.card(ctx);
		c.addView(YoldaKit.label(ctx, "Pompadaki fiyat · " + YoldaFuel.label(ty0)));
		TextView v = YoldaKit.one(ctx, YoldaFuel.money(draft), 34, true, t.ink);
		v.setGravity(android.view.Gravity.CENTER);
		YoldaKit.add(c, v, 6);
		java.util.List<View> l = new java.util.ArrayList<>();
		for (int by : new int[]{-100, -10, 10, 100}) {
			String s = ((by < 0) ? "−" : "+") + ((Math.abs(by) == 100) ? "1 ₺" : "10 kr");
			View b = YoldaKit.pill(ctx, s, YoldaKit.Kind.GHOST, 0, x -> {
				draft = Math.max(1, Math.round(draft * 100 + by) / 100.0);
				v.setText(YoldaFuel.money(draft));
			});
			b.setContentDescription((by < 0) ? ("Fiyatı azalt: " + s.substring(1)) : ("Fiyatı artır: " + s.substring(1)));
			l.add(b);
		}
		YoldaKit.add(c, YoldaKit.gridN(ctx, 4, 8, l), 10);
		View save = YoldaKit.pill(ctx, "Kaydet", YoldaKit.Kind.PRIMARY, R.drawable.yi_check, x -> setPump(ctx, ty0, draft));
		YoldaKit.add(c, has ? YoldaKit.actions(ctx, save, YoldaKit.pill(ctx, "Sil", YoldaKit.Kind.DANGER, 0, x -> setPump(ctx, ty0, Double.NaN)))
				: YoldaKit.actions(ctx, save), 10);
		return c;
	}

	private void setPump(Context ctx, String ty0, double val) {
		YoldaFuelLocal.setManual(ctx, ty0, val);
		draft = Double.NaN;
		render();
	}

	private static String fmt(double v) {
		return String.format(new Locale("tr"), "%.1f", v);
	}

	private int dp(int v) {
		return Math.round(v * me.aap.fermata.ui.view.YoldaKit.density(this));
	}
}
