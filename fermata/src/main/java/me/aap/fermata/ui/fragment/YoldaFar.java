package me.aap.fermata.ui.fragment;

import android.os.SystemClock;

import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import me.aap.utils.app.App;

/**
 * Yolla uzaklık. Listelerdeki benzinlik, şarj ve eczane uzaklıkları kuş uçuşuydu: "1,6 km" yazan yere harita 6 km yol
 * çiziyordu, üstelik en yakın görünen çoğu kez yolla en yakın değildi (kullanıcı, 30 Ara). Tek istekte bütün listenin yolu
 * ve süresi sorulur; yanıt gelmezse uzaklık "kuş uçuşu" diye yazılır.
 */
public final class YoldaFar {
	/** Yolla uzaklık (m) ve trafiksiz süre (sn). */
	public record Leg(int meters, int seconds) {
	}

	/** Tek istekte sorulan en çok yer. */
	static final int MAX = 30;
	/** Yol bilinmiyorken tahmin: yol, kuş uçuşunun ortalama bu katı (sıralama için). */
	static final double BEND = 1.5;

	private YoldaFar() {
	}

	static String valhallaUrl(double la, double lo, double heading, YoldaRoute.Avoid av, List<double[]> to) throws Exception {
		JSONObject from = new JSONObject().put("lat", la).put("lon", lo);
		if (heading >= 0) from.put("heading", Math.round(heading) % 360);
		JSONArray t = new JSONArray();
		for (double[] p : to) t.put(new JSONObject().put("lat", p[0]).put("lon", p[1]));
		JSONObject q = new JSONObject().put("sources", new JSONArray().put(from)).put("targets", t).put("costing", "auto").put("units", "kilometers");
		if (!av.letters().isEmpty()) q.put("costing_options", new JSONObject().put("auto", YoldaRoute.costing(av))); // kapatılan yollar listede de kapalı
		return "https://valhalla1.openstreetmap.de/sources_to_targets?json=" + URLEncoder.encode(q.toString(), "UTF-8");
	}

	static String osrmUrl(double la, double lo, List<double[]> to) {
		StringBuilder b = new StringBuilder(String.format(Locale.ROOT, "https://router.project-osrm.org/table/v1/driving/%.5f,%.5f", lo, la));
		for (double[] p : to) b.append(String.format(Locale.ROOT, ";%.5f,%.5f", p[1], p[0]));
		return b.append("?sources=0&annotations=distance,duration").toString();
	}

	/** Hedef sırasıyla; yolu bulunamayan null. */
	static Leg[] parseValhalla(String js, int n) throws Exception {
		Leg[] out = new Leg[n];
		JSONArray r = new JSONObject(js).getJSONArray("sources_to_targets").getJSONArray(0);
		for (int i = 0; i < r.length(); i++) {
			JSONObject o = r.optJSONObject(i);
			if (o == null) continue;
			int k = o.optInt("to_index", i);
			double km = o.optDouble("distance", Double.NaN), s = o.optDouble("time", Double.NaN);
			if ((k >= 0) && (k < n) && !Double.isNaN(km) && !Double.isNaN(s)) out[k] = new Leg((int) Math.round(km * 1000), (int) Math.round(s));
		}
		return out;
	}

	static Leg[] parseOsrm(String js, int n) throws Exception {
		Leg[] out = new Leg[n];
		JSONObject o = new JSONObject(js);
		JSONArray d = o.getJSONArray("distances").getJSONArray(0), s = o.getJSONArray("durations").getJSONArray(0);
		for (int i = 0; i < n; i++) { // ilki başlangıcın kendisi
			double m = d.optDouble(i + 1, Double.NaN), t = s.optDouble(i + 1, Double.NaN);
			if (!Double.isNaN(m) && !Double.isNaN(t)) out[i] = new Leg((int) Math.round(m), (int) Math.round(t));
		}
		return out;
	}

	/** Test: ağ yerine bu yanıt verir. */
	@VisibleForTesting
	@Nullable
	static volatile java.util.function.Function<List<double[]>, Leg[]> forTest;

	/** Verilen yerlere yolla uzaklık (arka planda çağır); servis yoksa hepsi null. En çok {@link #MAX} yer. */
	static Leg[] ask(double la, double lo, double heading, YoldaRoute.Avoid av, List<double[]> to) {
		if (to.isEmpty()) return new Leg[0];
		java.util.function.Function<List<double[]>, Leg[]> f = forTest;
		if (f != null) return f.apply(to);
		if (YoldaRadar.ignoreGps) return new Leg[to.size()]; // testlerin uydurma konumu için ağa çıkılmaz
		String why = "";
		for (int i = 0; i < 2; i++) {
			try {
				Leg[] l = (i == 0) ? parseValhalla(YoldaInfo.get(valhallaUrl(la, lo, heading, av, to), YoldaInfo.APP_UA, null, 3000, 5000), to.size())
						: parseOsrm(YoldaInfo.get(osrmUrl(la, lo, to), YoldaInfo.APP_UA, null, 3000, 5000), to.size());
				for (Leg x : l) if (x != null) return l;
				why += " boş";
			} catch (Throwable ex) {
				why += " " + YoldaNearby.brief(ex);
			}
		}
		YoldaLog.add("Yolla uzaklık alınamadı, kuş uçuşu gösteriliyor:" + why);
		return new Leg[to.size()];
	}

	/** Liste yolla uzaklıklarıyla, yolla yakından uzağa. Yanıt yoksa liste olduğu gibi (kuş uçuşu). */
	static List<YoldaNearby.Spot> byRoad(double la, double lo, double heading, YoldaRoute.Avoid av, List<YoldaNearby.Spot> in) {
		if (in.isEmpty()) return in;
		List<YoldaNearby.Spot> some = in.subList(0, Math.min(MAX, in.size()));
		List<double[]> to = new ArrayList<>();
		for (YoldaNearby.Spot s : some) to.add(new double[]{s.lat(), s.lon()});
		return apply(in, ask(la, lo, heading, av, to));
	}

	static List<YoldaNearby.Spot> apply(List<YoldaNearby.Spot> in, Leg[] legs) {
		List<YoldaNearby.Spot> out = new ArrayList<>();
		for (int i = 0; i < in.size(); i++) {
			YoldaNearby.Spot s = in.get(i);
			Leg l = (i < legs.length) ? legs[i] : null;
			out.add((l == null) ? s : new YoldaNearby.Spot(s.name(), s.lat(), s.lon(), l.meters(), s.info(), s.hours(), s.phone(), l.seconds()));
		}
		out.sort((a, b) -> Double.compare(likely(a), likely(b)));
		return out;
	}

	private static double likely(YoldaNearby.Spot s) {
		return (s.seconds() >= 0) ? s.meters() : s.meters() * BEND;
	}

	/** "6 dk"; bir dakikadan azı da 1 dk. */
	static String minutes(int seconds) {
		return (seconds < 3600) ? (Math.max(1, Math.round(seconds / 60f)) + " dk") : YoldaRoute.time(seconds);
	}

	/** Satırın başına: "6 dk", yol bilinmiyorsa "kuş uçuşu". */
	static String how(YoldaNearby.Spot s) {
		return (s.seconds() >= 0) ? minutes(s.seconds()) : "kuş uçuşu";
	}

	// ---- kart yüzleri: tek yere uzaklık, sürerken de güncel ----

	private record Known(double la, double lo, int air, Leg leg, long at) {
	}

	private static final Map<String, Known> known = new LinkedHashMap<>();
	private static long askedAt;
	private static final long EVERY = 3 * 60_000L;

	private static String key(double la, double lo) {
		return String.format(Locale.ROOT, "%.4f,%.4f", la, lo);
	}

	/** Listeden öğrenilen: kart yüzü aynı uzaklığı yazsın. */
	static void learn(double la, double lo, double toLa, double toLo, Leg leg) {
		synchronized (known) {
			if (known.size() > 60) known.clear();
			known.put(key(toLa, toLo), new Known(la, lo, (int) YoldaRadarCore.dist(la, lo, toLa, toLo), leg, SystemClock.elapsedRealtime()));
		}
	}

	/**
	 * Yolun son ölçülen uzunluğu, o günden bu yana gidilenle orantılı; hiç ölçülmediyse -1. Ölçülen yerden epey uzaklaşıldıysa
	 * oran güvenilmez.
	 */
	static int scaled(int roadThen, int airThen, int airNow) {
		if ((roadThen <= 0) || (airThen <= 0)) return -1;
		return (int) Math.round(airNow * Math.max(1, Math.min(6, (double) roadThen / airThen)));
	}

	/** Bir yere yolla uzaklık (m); henüz bilinmiyorsa kuş uçuşu. Arada bir arka planda yeniden sorar. */
	static int meters(double la, double lo, double toLa, double toLo) {
		int air = (int) YoldaRadarCore.dist(la, lo, toLa, toLo);
		Known k;
		synchronized (known) {
			k = known.get(key(toLa, toLo));
		}
		long now = SystemClock.elapsedRealtime();
		boolean stale = (k == null) || (YoldaRadarCore.dist(la, lo, k.la(), k.lo()) > 700);
		if (stale && ((askedAt == 0) || (now - askedAt > EVERY)) && (air < 100_000)) {
			askedAt = now;
			App.get().getExecutor().submit(() -> {
				Leg l = ask(la, lo, -1, YoldaRoute.avoid(App.get()), List.of(new double[]{toLa, toLo}))[0];
				if (l != null) learn(la, lo, toLa, toLo, l);
			});
		}
		int road = (k == null) ? -1 : scaled(k.leg().meters(), k.air(), air);
		return (road < 0) ? air : road;
	}
}
