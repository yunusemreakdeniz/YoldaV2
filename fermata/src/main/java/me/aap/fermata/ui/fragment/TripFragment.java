package me.aap.fermata.ui.fragment;

import android.content.Context;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import me.aap.fermata.R;
import me.aap.fermata.ui.view.YoldaKit;
import me.aap.fermata.ui.view.YoldaStyle;

/**
 * Yolculuk özeti: araçtan inince gelen bildirime dokununca açılır. Nereden nereye, büyük mesafe, süre, ortalama
 * ve en yüksek hız, geçilen radarlar, beklenen süre; haritada göster; önceki yolculuklar (dokun: onu göster).
 * Boşluklar 8dp ızgarasında: kenar 16, aralık 8, bölüm 24.
 */
public class TripFragment extends MainActivityFragment {
	private FrameLayout root;
	private YoldaStyle.Theme t;
	/** Gösterilen yolculuğun sırası (0 = en son). */
	private int shown;
	private long clearAskedAt;
	/** Açılırken gösterilecek yolculuk (kart / bildirim); açılınca sıfırlanır. */
	public static volatile int showIndex;

	/** Bu ayın özeti: "Bu ay 12 yolculuk · 486 km · 9 sa 20 dk" (yoksa kısa açıklama). */
	public static String monthLine(Context ctx) {
		List<YoldaRadar.TripItem> l = YoldaRadar.tripItems(ctx);
		if (l.isEmpty()) return "Henüz yolculuk yok · araçla 1\u00A0km'den uzun yolculuklar burada";
		java.util.Calendar c = java.util.Calendar.getInstance();
		int m = c.get(java.util.Calendar.MONTH), y = c.get(java.util.Calendar.YEAR);
		int n = 0, meters = 0;
		long ms = 0;
		for (YoldaRadar.TripItem it : l) {
			c.setTimeInMillis(it.rec().startWall());
			if ((c.get(java.util.Calendar.MONTH) != m) || (c.get(java.util.Calendar.YEAR) != y)) continue;
			n++;
			meters += it.rec().meters();
			ms += it.rec().durationMs();
		}
		if (n == 0) return "Bu ay yolculuk yok · toplam " + l.size() + " kayıt";
		return "Bu ay " + n + " yolculuk · " + String.format(new Locale("tr"), "%.0f km", meters / 1000f) + " · "
				+ YoldaDriveCore.duration(ms);
	}

	@Override
	public int getFragmentId() {
		return R.id.yolda_trip_fragment;
	}

	@Override
	public CharSequence getTitle() {
		return "Yolculuk özeti";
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
		shown = showIndex;
		showIndex = 0;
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
		if (!hidden) {
			shown = showIndex;
			showIndex = 0;
			render();
		}
	}

	private void render() {
		if ((root == null) || !isAdded()) return;
		Context ctx = requireContext();
		t = YoldaStyle.current(ctx);
		root.removeAllViews();
		LinearLayout col = YoldaKit.page(root, ctx);
		boolean car = getActivityDelegate().isCarActivity();
		boolean on = YoldaRadar.tripActive();
		View toggle = car ? null : YoldaKit.pill(ctx, on ? "Bitir" : "Başlat", on ? YoldaKit.Kind.DANGER : YoldaKit.Kind.ACCENT,
				on ? R.drawable.yi_close : R.drawable.yi_play, v -> {
					YoldaStyle.toast(ctx, on ? YoldaRadar.stopTripByHand(ctx) : YoldaRadar.startTripByHand(ctx));
					render();
				});
		// boşken açıklama aşağıdaki kutuda: başlıkta aynı cümle ikinci kez yazılmasın
		String ml = YoldaRadar.tripItems(ctx).isEmpty() ? "Henüz yolculuk yok" : monthLine(ctx);
		col.addView(YoldaKit.header(ctx, "Yolculuk özeti", ml, toggle));
		if (on) YoldaKit.add(col, YoldaKit.note(ctx, R.drawable.yi_car, YoldaKit.GOOD,
				String.format(new Locale("tr"), "Yolculuk sürüyor · %.1f km", YoldaRadar.tripMeters() / 1000f)), 12);
		else if (!car) YoldaKit.add(col, YoldaKit.text(ctx, "Android Auto'ya bağlanınca yolculuk kendiliğinden başlar ve biter.", 13,
				false, t.muted), 8);
		List<YoldaRadar.TripItem> trips = YoldaRadar.tripItems(ctx);
		if (trips.isEmpty()) {
			YoldaKit.add(col, YoldaKit.emptyScene(ctx, "trips", "Henüz kayıtlı yolculuk yok. Araçla 1 km'den uzun bir yolculuktan sonra özeti burada görünür.",
					null), 16);
			return;
		}
		int idx = Math.max(0, Math.min(shown, trips.size() - 1));
		YoldaRadar.TripItem it = trips.get(idx);
		YoldaDriveCore.TripRec r = it.rec();
		Locale tr = new Locale("tr");
		LinearLayout[] cs = YoldaKit.columns(col, 1.1f, 1);

		// Kahraman: nereden nereye, büyük mesafe
		LinearLayout hero = YoldaKit.card(ctx, 18, 24);
		hero.addView(YoldaKit.label(ctx, (idx == 0) ? "Son yolculuk" : "Seçili yolculuk"));
		String route = it.route().isEmpty() ? "Yolculuk" : it.route();
		TextView rt = YoldaKit.text(ctx, route, 20, true, t.ink);
		rt.setMaxLines(2);
		rt.setEllipsize(TextUtils.TruncateAt.END);
		YoldaKit.add(hero, rt, 6);
		String when = new SimpleDateFormat("d MMMM EEEE, HH:mm", tr).format(new Date(r.startWall())) + " – "
				+ new SimpleDateFormat("HH:mm", tr).format(new Date(r.endWall()));
		YoldaKit.add(hero, YoldaKit.one(ctx, when, 13, false, t.muted), 4);
		YoldaKit.add(hero, YoldaKit.big(ctx, String.format(tr, "%.1f", r.meters() / 1000f), "km", 56), 10);
		YoldaKit.add(hero, YoldaKit.one(ctx, r.isLong() ? "Uzun yolculuk · geçmişte kalıcı tutulur" : "Kısa yolculuk", 13, false, t.muted), 4);
		if (!Double.isNaN(r.startLat()) && !Double.isNaN(r.endLat())) {
			// varılan yerin yakınındaysan dönüş yolu, değilse varılan yer; Yolda'nın haritasında açılır
			boolean there = YoldaRadar.hasFix() && (YoldaRadarCore.dist(YoldaRadar.lat, YoldaRadar.lon, r.endLat(), r.endLon()) < 500);
			YoldaKit.add(hero, YoldaKit.pill(ctx, there ? "Başladığın yere dön" : "Vardığın yere git", YoldaKit.Kind.PRIMARY, R.drawable.yi_nav, v ->
					NavFragment.openPlace(getActivityDelegate(), there ? r.startLat() : r.endLat(), there ? r.startLon() : r.endLon(),
							there ? "Yolculuğun başladığı yer" : "Yolculuğun vardığı yer")), 14);
		}
		YoldaKit.scene(hero, "trips");
		YoldaKit.add(cs[0], hero, 0);

		// Değer kutuları (2 × 2)
		long wait = Math.max(0, r.durationMs() - r.movingMs());
		java.util.List<View> st = new java.util.ArrayList<>();
		st.add(YoldaKit.stat(ctx, R.drawable.yi_history, YoldaKit.accent(ctx), "Süre", YoldaDriveCore.duration(r.durationMs()), null));
		st.add(YoldaKit.stat(ctx, R.drawable.yi_car, 0xFF60A5FA, "Ortalama", r.avgKmh() + " km/s", null));
		st.add(YoldaKit.stat(ctx, R.drawable.yi_up, YoldaKit.WARN, "En yüksek", r.maxKmh() + " km/s", null));
		st.add((r.radars() > 0) ? YoldaKit.stat(ctx, R.drawable.yi_radar, YoldaKit.BAD, "Radar", r.radars() + " geçildi", null)
				: YoldaKit.stat(ctx, R.drawable.yi_pause, YoldaKit.GOOD, "Bekleme", (wait >= 60_000) ? YoldaDriveCore.duration(wait) : "Yok", null));
		YoldaKit.add(cs[0], YoldaKit.gridN(ctx, 2, 8, st), 6);
		// Sürüş puanı (puan eklenmeden önceki yolculuklarda yok)
		YoldaDriveCore.DriveScore ds = it.score();
		if (ds != null) {
			long om = ds.overMs();
			String ov = (om <= 0) ? "Yok" : (om < 60_000) ? ((om / 1000) + " sn") : YoldaDriveCore.duration(om);
			java.util.List<View> sc = new java.util.ArrayList<>();
			sc.add(YoldaKit.stat(ctx, R.drawable.yi_star, (ds.score() >= 85) ? YoldaKit.GOOD : (ds.score() >= 70) ? 0xFFFDE68A : YoldaKit.WARN,
					"Sürüş puanı", ds.score() + " / 100", null));
			sc.add(YoldaKit.stat(ctx, R.drawable.yi_check, (ds.brakes() > 0) ? YoldaKit.WARN : YoldaKit.GOOD, "Ani fren",
					(ds.brakes() > 0) ? (ds.brakes() + " kez") : "Yok", null));
			sc.add(YoldaKit.stat(ctx, R.drawable.yi_up, (ds.accels() > 0) ? YoldaKit.WARN : YoldaKit.GOOD, "Sert kalkış",
					(ds.accels() > 0) ? (ds.accels() + " kez") : "Yok", null));
			sc.add(YoldaKit.stat(ctx, R.drawable.yi_radar, (om > 0) ? YoldaKit.BAD : YoldaKit.GOOD, "Sınır üstü",
					ov + ((ds.overMax() > 0) ? (" · en çok +" + ds.overMax()) : ""), null));
			YoldaKit.add(cs[0], YoldaKit.gridN(ctx, 2, 8, sc), 8);
		}

		// Bu yolculukta verilen uyarılar
		List<YoldaAlertLog.Entry> al = YoldaAlertLog.between(ctx, r.startWall(), r.endWall() + 60_000);
		YoldaKit.add(cs[1], YoldaKit.label(ctx, al.isEmpty() ? "Bu yolculukta uyarı yok" : ("Uyarılar · " + YoldaAlertLog.summary(al))), 0);
		for (int i = 0; i < Math.min(20, al.size()); i++) YoldaKit.add(cs[1], RadarFragment.alertRow(ctx, t, al.get(i)), 6);

		// Önceki yolculuklar
		if (trips.size() > 1) {
			YoldaKit.add(cs[1], YoldaKit.label(ctx, "Bütün yolculuklar · " + trips.size()), 18);
			SimpleDateFormat df = new SimpleDateFormat("d MMM HH:mm", tr);
			java.util.List<View> rows = new java.util.ArrayList<>();
			for (int i = 0; i < Math.min(60, trips.size()); i++) {
				if (i == idx) continue;
				YoldaRadar.TripItem p = trips.get(i);
				String title = p.route().isEmpty() ? df.format(new Date(p.rec().startWall())) : p.route();
				int pi = i;
				rows.add(YoldaKit.row(ctx, R.drawable.yi_car, YoldaKit.accent(ctx), title,
						df.format(new Date(p.rec().startWall())) + " · " + p.rec().summary(), YoldaKit.chevron(ctx), v -> {
							shown = pi;
							render();
						}));
			}
			YoldaKit.add(cs[1], YoldaKit.list(ctx, rows), 8);
		}
		addClear(ctx, cs[1], r);
	}

	/** Bu yolculuğu sil ve tümünü temizle (iki kez dokun). */
	private void addClear(Context ctx, LinearLayout col, YoldaDriveCore.TripRec r) {
		View one = YoldaKit.pill(ctx, "Bu yolculuğu sil", YoldaKit.Kind.GHOST, 0, v -> {
			YoldaRadar.deleteTrip(ctx, r.startWall());
			YoldaStyle.toast(ctx, "Yolculuk silindi");
			shown = 0;
			render();
		});
		boolean sure = System.currentTimeMillis() - clearAskedAt < 4000;
		View all = YoldaKit.pill(ctx, sure ? "Emin misin? Dokun" : "Tümünü temizle", YoldaKit.Kind.DANGER, 0, v -> {
			if (System.currentTimeMillis() - clearAskedAt < 4000) {
				clearAskedAt = 0;
				YoldaRadar.clearTrips(ctx);
				YoldaStyle.toast(ctx, "Yolculuklar temizlendi");
			} else {
				clearAskedAt = System.currentTimeMillis();
			}
			render();
		});
		YoldaKit.add(col, YoldaKit.grid(ctx, 8, one, all), 18);
	}

	private static TextView text(Context ctx, String s, float size, boolean bold, int color) {
		TextView v = YoldaKit.whole(new TextView(ctx));
		v.setText(s);
		v.setTextSize(size);
		v.setTextColor(color);
		if (bold) v.setTypeface(Typeface.DEFAULT_BOLD);
		return v;
	}

	private int dp(int v) {
		return Math.round(v * me.aap.fermata.ui.view.YoldaKit.density(this));
	}
}
