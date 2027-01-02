package me.aap.fermata.ui.fragment;

import android.content.Context;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

import me.aap.fermata.R;
import me.aap.fermata.ui.view.YoldaKit;
import me.aap.fermata.ui.view.YoldaMap;
import me.aap.fermata.ui.view.YoldaMapArea;
import me.aap.fermata.ui.view.YoldaStyle;
import me.aap.utils.app.App;

/** Navigasyonun "İndirilen haritalar" bölümü: bölge seç (bulunduğun yer, arama ya da haritadan), indir, yenile, sil. */
final class NavOffline {
	static final String KEY = "map_area";
	private final NavFragment nav;
	/** İndirilecek yerin ortası; seçilmediyse bulunduğun yer. */
	private double lat = Double.NaN, lon = Double.NaN;
	private String name = "";
	private int km = YoldaMapArea.SIZES[1];
	/** Silmek için bir kez dokunulan bölge. */
	@Nullable
	private String sure;
	private boolean here = true;
	private int asked;

	NavOffline(NavFragment nav) {
		this.nav = nav;
	}

	/** Aranan ya da haritadan seçilen yer. */
	void choose(String dest, String title) {
		here = false;
		boolean raw = title.startsWith("haritada") || title.startsWith("Şu anki"); // adı ilçesinden gelir
		name = raw ? "Seçilen yer" : title;
		int sq = ++asked;
		String[] p = dest.split(",");
		if (p.length == 2) try {
			at(sq, Double.parseDouble(p[0].trim()), Double.parseDouble(p[1].trim()), raw);
			return;
		} catch (NumberFormatException ignore) {
		}
		lat = lon = Double.NaN;
		name = title + " aranıyor…";
		double[] me = YoldaGuide.me();
		nav.offline();
		App.get().getExecutor().submit(() -> {
			double[] f = null;
			try {
				f = YoldaPlaces.at(dest, (me == null) ? Double.NaN : me[0], (me == null) ? Double.NaN : me[1]);
			} catch (Throwable ignore) {
			}
			double[] r = f;
			App.get().getHandler().post(() -> {
				if (sq != asked) return;
				if (r == null) {
					here = true;
					name = "";
					if (nav.isAdded()) {
						YoldaStyle.toast(nav.requireContext(), title + " bulunamadı");
						nav.offline();
					}
					return;
				}
				name = title;
				at(sq, r[0], r[1], false);
			});
		});
	}

	private void at(int sq, double la, double lo, boolean raw) {
		lat = la;
		lon = lo;
		if (raw) named(sq, la, lo);
		nav.offline();
	}

	/** Yerin ilçesi ve ili (internet varsa). */
	private void named(int sq, double la, double lo) {
		App.get().getExecutor().submit(() -> {
			String[] r = YoldaPlaceSuggest.geocoderReverse(App.get(), la, lo);
			if (r == null) return;
			String s = r[1].isEmpty() ? r[0] : (r[1] + ", " + r[0]);
			App.get().getHandler().post(() -> {
				if (sq != asked) return;
				name = s;
				if (nav.isAdded() && nav.isOffline()) nav.offline();
			});
		});
	}

	/** Haritada görünsün: inen bölgeler ve seçilen yer {enlem, boylam, km, seçili mi}. */
	void rings(Context ctx, YoldaMap map, boolean look, float l, float t, float r, float b) {
		List<double[]> a = new ArrayList<>();
		for (YoldaMapArea.Area x : YoldaMapArea.list(ctx)) a.add(new double[]{x.lat(), x.lon(), x.km(), 0});
		if (!Double.isNaN(lat)) a.add(new double[]{lat, lon, km, 1});
		map.setRings(a, look, l, t, r, b);
	}

	/** @param foot kaymayan bölüm: indirme düğmesi listenin altında hep görünür */
	void fill(Context ctx, LinearLayout l, LinearLayout foot) {
		double[] me = YoldaGuide.me();
		if (here && (me != null) && (Double.isNaN(lat) || (YoldaRadarCore.dist(lat, lon, me[0], me[1]) > 500))) {
			lat = me[0];
			lon = me[1];
			if (name.isEmpty()) {
				name = "Çevrem";
				named(++asked, lat, lon);
			}
		}
		List<YoldaMapArea.Area> all = YoldaMapArea.list(ctx);
		for (YoldaMapArea.Area a : all) l.addView(row(ctx, a), new LinearLayout.LayoutParams(-1, -2));

		YoldaKit.add(l, YoldaKit.text(ctx, all.isEmpty() ? "Bölgeyi seç, indir" : "Yeni bölge", 14, false, 0xE6FFFFFF), all.isEmpty() ? 0 : 14);
		boolean known = !Double.isNaN(lat);
		String title = known ? name : name.isEmpty() ? "Konum bekleniyor" : name;
		// başka yer seçiliyken bulunduğun yere dönüş satırın sonunda: ayrı düğme km seçimini ekranın dışına itiyordu
		View end = here ? YoldaKit.chevron(ctx) : button(ctx, R.drawable.yi_locate, "Bulunduğum yeri seç", v -> {
			here = true;
			name = "";
			lat = lon = Double.NaN;
			asked++;
			nav.offline();
		});
		YoldaKit.add(l, YoldaKit.row(ctx, R.drawable.yi_place, YoldaMap.glow(ctx), title, "Başka yer seç: şehir yaz ya da haritaya basılı tut", end,
				v -> nav.pickArea()), 2);
		int[] s = YoldaMapArea.SIZES;
		String[] n = new String[s.length];
		int at = 0;
		for (int i = 0; i < s.length; i++) {
			n[i] = s[i] + " km";
			if (s[i] == km) at = i;
		}
		YoldaKit.add(l, YoldaKit.segmented(ctx, n, at, i -> {
			km = s[i];
			nav.offline();
		}), 10);
		boolean in = known && covered(all);
		YoldaKit.add(foot, YoldaKit.pill(ctx, in ? "Bu bölge telefonda" : ("İndir · " + YoldaMapArea.about(km)), in ? YoldaKit.Kind.GHOST : YoldaKit.Kind.PRIMARY,
				in ? R.drawable.yi_check : R.drawable.yi_download, v -> {
					if (!known) YoldaStyle.toast(ctx, "Önce bir yer seç");
					else if (in) YoldaStyle.toast(ctx, "Bu bölge zaten telefonda");
					else if (YoldaMapArea.add(ctx, name, lat, lon, km) == null) YoldaStyle.toast(ctx, "En çok 12 bölge: önce birini sil");
					else nav.offline();
				}), 10).setMinimumHeight(YoldaKit.dp(ctx, 52));
		YoldaKit.add(l, YoldaKit.text(ctx, "İnternet çekmeyen yerde harita telefondan açılır, başladığın yol tarifi sürer. Yeni yol, arama ve trafik için internet gerekir.",
				13, false, 0xCCFFFFFF), 12);
		YoldaMapArea.listen(() -> {
			if (l.isAttachedToWindow() && nav.isAdded() && nav.isOffline() && !refresh(ctx, l)) nav.offline();
		});
	}

	private boolean covered(List<YoldaMapArea.Area> all) {
		for (YoldaMapArea.Area a : all)
			if ((YoldaMapArea.percent(a.id()) == -1) && a.done() && (YoldaRadarCore.dist(a.lat(), a.lon(), lat, lon) / 1000 + km <= a.km() + 1)) return true;
		return false;
	}

	/** İnerken yalnız yüzde değişir; bölgelerin durumu değiştiyse sayfa yeniden kurulur ({@code false}). */
	private static boolean refresh(Context ctx, LinearLayout l) {
		for (YoldaMapArea.Area a : YoldaMapArea.list(ctx)) {
			View r = l.findViewWithTag("area_" + a.id());
			TextView t = (r == null) ? null : r.findViewWithTag("note");
			if ((t == null) || !state(a).equals(r.getTag(R.id.yolda_nav_fragment))) return false;
			t.setText(YoldaMapArea.note(a));
		}
		return true;
	}

	private static String state(YoldaMapArea.Area a) {
		return Math.min(0, YoldaMapArea.percent(a.id())) + "/" + a.done() + "/" + (YoldaMapArea.error(a.id()) != null);
	}

	private View row(Context ctx, YoldaMapArea.Area a) {
		LinearLayout r = YoldaKit.hbox(ctx);
		r.setMinimumHeight(YoldaKit.dp(ctx, 64));
		r.setTag("area_" + a.id());
		r.setTag(R.id.yolda_nav_fragment, state(a));
		LinearLayout tx = YoldaKit.vbox(ctx);
		tx.addView(YoldaKit.one(ctx, a.name(), 16, true, 0xFFFFFFFF));
		TextView n = YoldaKit.text(ctx, YoldaMapArea.note(a), 13, false, 0xD9FFFFFF);
		n.setMaxLines(2);
		n.setTag("note");
		tx.addView(n);
		r.addView(tx, new LinearLayout.LayoutParams(0, -2, 1f));
		boolean run = YoldaMapArea.percent(a.id()) != -1;
		if (!run && (!a.done() || a.old() || (YoldaMapArea.error(a.id()) != null)))
			r.addView(button(ctx, a.done() ? R.drawable.yi_refresh : R.drawable.yi_download, a.name() + (a.done() ? ", yenile" : ", tamamla"), v -> {
				YoldaMapArea.resume(ctx, a.id());
				nav.offline();
			}));
		if (a.id().equals(sure)) r.addView(YoldaKit.pill(ctx, "Sil", YoldaKit.Kind.DANGER, 0, v -> {
			sure = null;
			YoldaMapArea.delete(ctx, a.id());
			nav.offline();
		}));
		else r.addView(button(ctx, R.drawable.yi_close, a.name() + (run ? ", durdur" : ", sil"), v -> {
			if (run) YoldaMapArea.stop(ctx, a.id());
			else sure = a.id();
			nav.offline();
		}));
		return r;
	}

	private static View button(Context ctx, int icon, String desc, View.OnClickListener click) {
		View v = YoldaKit.round(ctx, icon, desc, YoldaKit.Kind.GHOST, 48, click);
		if (v.getLayoutParams() instanceof LinearLayout.LayoutParams lp) lp.leftMargin = YoldaKit.dp(ctx, 8);
		return v;
	}
}
