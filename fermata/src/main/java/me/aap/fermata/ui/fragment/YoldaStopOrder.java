package me.aap.fermata.ui.fragment;

import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Durakları en kısa sıraya dizer: bulunulan yer, duraklar ve varış arasındaki bütün yolların süresi tek istekte sorulur,
 * her sıra denenir (en çok beş durak, 120 sıra). Varış hep sondadır.
 */
final class YoldaStopOrder {
	/** Yeni sıra ve kazandırdığı süre (sn): 0 ise sıra aynıdır, -1 ise şimdiki sıranın süresi bilinmiyordu. */
	record Found(List<YoldaRoute.Stop> stops, int gain) {
	}

	/** Bundan az kazanç için sıra değişmez (sn). */
	static final int WORTH = 60;

	private YoldaStopOrder() {
	}

	/** Test: ağ yerine bu tabloyu verir. */
	@VisibleForTesting
	@Nullable
	static volatile YoldaFar.Leg[][] forTest;

	/** Arka planda çağır. Yollar öğrenilemediyse null. */
	@Nullable
	static Found find(double[] me, double heading, YoldaRoute.Avoid av, List<YoldaRoute.Stop> stops, double[] to) {
		List<double[]> pts = new ArrayList<>();
		pts.add(me);
		for (YoldaRoute.Stop s : stops) pts.add(new double[]{s.lat(), s.lon()});
		pts.add(to);
		YoldaFar.Leg[][] t = forTest;
		if (t == null) t = ask(pts, heading, av);
		return (t == null) ? null : arrange(t, stops);
	}

	@Nullable
	static Found arrange(YoldaFar.Leg[][] t, List<YoldaRoute.Stop> stops) {
		int n = stops.size();
		int[] now = new int[n], best = new int[n];
		for (int i = 0; i < n; i++) now[i] = best[i] = i + 1;
		long was = cost(t, now), min = best(t, now.clone(), 0, best, was);
		if (min == Long.MAX_VALUE) return null;
		if (was == Long.MAX_VALUE) was = min - 1; // şimdiki sıranın yolu bilinmiyor: bulunan sıra yine önerilir
		else if (was - min < WORTH) return new Found(List.copyOf(stops), 0);
		List<YoldaRoute.Stop> l = new ArrayList<>();
		for (int i : best) l.add(stops.get(i - 1));
		return new Found(l, (int) (was - min));
	}

	private static long best(YoldaFar.Leg[][] t, int[] p, int k, int[] best, long min) {
		if (k == p.length) {
			long c = cost(t, p);
			if (c < min) System.arraycopy(p, 0, best, 0, p.length);
			return Math.min(c, min);
		}
		for (int i = k; i < p.length; i++) {
			swap(p, i, k);
			min = best(t, p, k + 1, best, min);
			swap(p, i, k);
		}
		return min;
	}

	private static void swap(int[] p, int a, int b) {
		int x = p[a];
		p[a] = p[b];
		p[b] = x;
	}

	/** Bu sırayla toplam süre; bilinmeyen bir yol varsa {@link Long#MAX_VALUE}. */
	private static long cost(YoldaFar.Leg[][] t, int[] p) {
		long s = 0;
		int from = 0;
		for (int i = 0; i <= p.length; i++) {
			int to = (i < p.length) ? p[i] : (p.length + 1);
			YoldaFar.Leg l = (from < t.length) && (to < t[from].length) ? t[from][to] : null;
			if (l == null) return Long.MAX_VALUE;
			s += l.seconds();
			from = to;
		}
		return s;
	}

	@Nullable
	private static YoldaFar.Leg[][] ask(List<double[]> pts, double heading, YoldaRoute.Avoid av) {
		if (YoldaRadar.ignoreGps) return null; // testlerin uydurma konumu için ağa çıkılmaz
		String why = "";
		for (int i = 0; i < 2; i++) {
			try {
				return (i == 0) ? parseValhalla(YoldaInfo.get(valhallaUrl(pts, heading, av), YoldaInfo.APP_UA, null, 4000, 7000), pts.size())
						: parseOsrm(YoldaInfo.get(osrmUrl(pts), YoldaInfo.APP_UA, null, 4000, 7000), pts.size());
			} catch (Throwable ex) {
				why += " " + YoldaNearby.brief(ex);
			}
		}
		YoldaLog.add("Durak sırası bulunamadı:" + why);
		return null;
	}

	static String valhallaUrl(List<double[]> pts, double heading, YoldaRoute.Avoid av) throws Exception {
		JSONArray a = new JSONArray(), b = new JSONArray();
		for (double[] p : pts) {
			JSONObject o = new JSONObject().put("lat", p[0]).put("lon", p[1]);
			if ((a.length() == 0) && (heading >= 0)) o.put("heading", Math.round(heading) % 360);
			a.put(o);
			b.put(new JSONObject().put("lat", p[0]).put("lon", p[1]));
		}
		JSONObject q = new JSONObject().put("sources", a).put("targets", b).put("costing", "auto").put("units", "kilometers");
		if (!av.letters().isEmpty()) q.put("costing_options", new JSONObject().put("auto", YoldaRoute.costing(av)));
		return "https://valhalla1.openstreetmap.de/sources_to_targets?json=" + URLEncoder.encode(q.toString(), "UTF-8");
	}

	static String osrmUrl(List<double[]> pts) {
		StringBuilder b = new StringBuilder("https://router.project-osrm.org/table/v1/driving/");
		for (int i = 0; i < pts.size(); i++) b.append(String.format(Locale.ROOT, (i == 0) ? "%.5f,%.5f" : ";%.5f,%.5f", pts.get(i)[1], pts.get(i)[0]));
		return b.append("?annotations=distance,duration").toString();
	}

	/** Satır: nereden, sütun: nereye. */
	static YoldaFar.Leg[][] parseValhalla(String js, int n) throws Exception {
		YoldaFar.Leg[][] out = new YoldaFar.Leg[n][n];
		JSONArray rows = new JSONObject(js).getJSONArray("sources_to_targets");
		for (int r = 0; r < Math.min(n, rows.length()); r++) {
			JSONArray row = rows.getJSONArray(r);
			for (int i = 0; i < row.length(); i++) {
				JSONObject o = row.optJSONObject(i);
				if (o == null) continue;
				int f = o.optInt("from_index", r), k = o.optInt("to_index", i);
				put(out, f, k, o.optDouble("distance", Double.NaN) * 1000, o.optDouble("time", Double.NaN));
			}
		}
		return out;
	}

	static YoldaFar.Leg[][] parseOsrm(String js, int n) throws Exception {
		YoldaFar.Leg[][] out = new YoldaFar.Leg[n][n];
		JSONObject o = new JSONObject(js);
		JSONArray d = o.getJSONArray("distances"), s = o.getJSONArray("durations");
		for (int r = 0; r < n; r++) for (int i = 0; i < n; i++) put(out, r, i, d.getJSONArray(r).optDouble(i, Double.NaN), s.getJSONArray(r).optDouble(i, Double.NaN));
		return out;
	}

	private static void put(YoldaFar.Leg[][] out, int f, int t, double m, double s) {
		if ((f < 0) || (t < 0) || (f >= out.length) || (t >= out.length) || Double.isNaN(m) || Double.isNaN(s)) return;
		out[f][t] = new YoldaFar.Leg((int) Math.round(m), (int) Math.round(s));
	}

	/** Ekrana yazılan ve sesle söylenen sonuç. */
	static String say(@Nullable Found f) {
		if (f == null) return "Sıra bulunamadı · internetini kontrol et";
		if (f.gain() == 0) return "Duraklar zaten en kısa sırada";
		if (f.gain() < 0) return "Duraklar en kısa sıraya dizildi";
		return "Duraklar en kısa sıraya dizildi · " + YoldaRoute.time(f.gain()) + " kazandın";
	}
}
