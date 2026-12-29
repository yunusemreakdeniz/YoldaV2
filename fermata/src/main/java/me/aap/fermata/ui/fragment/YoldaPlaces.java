package me.aap.fermata.ui.fragment;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import me.aap.fermata.ui.view.YoldaStyle;
import me.aap.utils.app.App;

/**
 * Yazıyla verilen hedefin yeri. Eskiden seçilen yerin yalnız yazısı saklanıyor, yola çıkarken yeniden aranıp ilk sonuca
 * gidiliyordu: "İstanbul Havalimanı" 31 km ötedeki metro durağına çözülüyordu (kullanıcı 29 Ara: "yol tamamen yanlıştı").
 * Artık seçilen yerin konumu saklanır; bilinmeyen yazı iki servise birden sorulur ve en iyi uyan yer alınır.
 */
final class YoldaPlaces {
	/** Aday yer. {@code transit}: durak, hat gibi; {@code google}: telefonun adres servisinden. */
	record Spot(String name, String about, double lat, double lon, boolean transit, boolean google) {
	}

	/** Bulunan yer: {@code match} yazıya uyumu (0..1). */
	record Found(Spot spot, double match) {
		boolean sure() {
			return match >= .7;
		}
	}

	private static final String KEY = "nav_points";
	private static final int KEEP = 80;
	/** Önerilerde görülen ve bu oturumda aranan yerler. */
	private static final Map<String, double[]> seen = lru(300);
	private static final Map<String, Found> found = lru(60);

	private YoldaPlaces() {
	}

	private static <T> Map<String, T> lru(int n) {
		return Collections.synchronizedMap(new LinkedHashMap<>(16, .75f, true) {
			@Override
			protected boolean removeEldestEntry(Map.Entry<String, T> e) {
				return size() > n;
			}
		});
	}

	private static SharedPreferences prefs(Context ctx) {
		return ctx.getApplicationContext().getSharedPreferences(YoldaStyle.PREFS, Context.MODE_PRIVATE);
	}

	/** Öneri listesinde çıkan yer: seçilirse yeniden aranmaz. */
	static void offered(YoldaPlaceSuggest.Suggestion s) {
		if (!Double.isNaN(s.lat())) seen.put(s.dest(), new double[]{s.lat(), s.lon()});
	}

	/** Kullanıcı bu yeri seçti ya da oraya vardı: konumu kalıcı. */
	static synchronized void remember(Context ctx, String dest, double la, double lo) {
		if (YoldaRouteRadars.parseLatLon(dest) != null) return;
		try {
			JSONObject o = new JSONObject(prefs(ctx).getString(KEY, "{}"));
			o.remove(dest);
			o.put(dest, String.format(Locale.ROOT, "%.6f,%.6f", la, lo));
			for (Iterator<String> i = o.keys(); (o.length() > KEEP) && i.hasNext(); ) {
				i.next();
				i.remove();
			}
			prefs(ctx).edit().putString(KEY, o.toString()).apply();
		} catch (Exception ignore) {
		}
	}

	/** Hedefe varıldı: bulunan yer doğruymuş. */
	static void confirm(Context ctx, @Nullable String dest) {
		double[] at = (dest == null) ? null : known(ctx, dest);
		if (at != null) remember(ctx, dest, at[0], at[1]);
	}

	/** Kullanıcının seçtiği ya da vardığı yer mi. */
	static boolean kept(Context ctx, String dest) {
		return (YoldaRouteRadars.parseLatLon(dest) != null) || has(ctx, dest);
	}

	private static boolean has(Context ctx, String dest) {
		try {
			return new JSONObject(prefs(ctx).getString(KEY, "{}")).has(dest);
		} catch (Exception ex) {
			return false;
		}
	}

	/** Bilinen konum; yoksa null (aranır). */
	@Nullable
	static double[] known(Context ctx, String dest) {
		double[] q = YoldaRouteRadars.parseLatLon(dest);
		if (q == null) q = seen.get(dest);
		if (q == null) {
			try {
				q = YoldaRouteRadars.parseLatLon(new JSONObject(prefs(ctx).getString(KEY, "{}")).optString(dest));
			} catch (Exception ignore) {
			}
		}
		if (q == null) {
			Found f = found.get(dest);
			if (f != null) q = new double[]{f.spot().lat(), f.spot().lon()};
		}
		return q;
	}

	/** Bu oturumda aranıp bulunan yer (yoksa null). */
	@Nullable
	static Found foundOf(String dest) {
		return found.get(dest);
	}

	/** Yazının yeri; bulunamazsa null, ağ yoksa hata. Arka planda çağır. */
	@Nullable
	static double[] at(String place, double la, double lo) throws Exception {
		Context ctx = App.get();
		double[] k = known(ctx, place);
		if (k != null) return k;
		List<Spot> l = new ArrayList<>(google(ctx, place, la, lo));
		Exception err = null;
		if (l.isEmpty() || (match(place, l.get(0)) < .99)) {
			try {
				l.addAll(photon(YoldaPlaceSuggest.photonGet(YoldaPlaceSuggest.url(place, la, lo), 6000, 8000)));
			} catch (Exception ex) {
				err = ex;
			}
		}
		Found f = best(place, l, la, lo);
		if (f == null) {
			if ((err != null) && l.isEmpty()) throw err;
			return null;
		}
		found.put(place, f);
		YoldaLog.add("Yer arandı: " + (f.spot().google() ? "telefonun adres servisi" : "açık harita") + ", uyum %" + Math.round(f.match() * 100)
				+ (Double.isNaN(la) ? "" : (", kuş uçuşu " + YoldaRoute.dist((int) YoldaRadarCore.dist(la, lo, f.spot().lat(), f.spot().lon())))) + ", " + f.spot().about());
		return new double[]{f.spot().lat(), f.spot().lon()};
	}

	@SuppressWarnings("deprecation")
	private static List<Spot> google(Context ctx, String q, double la, double lo) {
		List<Spot> out = new ArrayList<>();
		try {
			if (!android.location.Geocoder.isPresent()) return out;
			android.location.Geocoder g = new android.location.Geocoder(ctx, new Locale("tr", "TR"));
			List<android.location.Address> l = new ArrayList<>();
			if (!Double.isNaN(la)) add(l, g.getFromLocationName(q, 4, la - 1, lo - 1, la + 1, lo + 1));
			if (Double.isNaN(la) || YoldaPlaceSuggest.inTurkey(la, lo)) add(l, g.getFromLocationName(q, 3, YoldaPlaceSuggest.TR_BOX[1], YoldaPlaceSuggest.TR_BOX[0],
					YoldaPlaceSuggest.TR_BOX[3], YoldaPlaceSuggest.TR_BOX[2]));
			else add(l, g.getFromLocationName(q, 3));
			for (android.location.Address a : l) {
				if (!a.hasLatitude()) continue;
				String line = (a.getAddressLine(0) != null) ? a.getAddressLine(0) : "", name = (a.getFeatureName() != null) ? a.getFeatureName() : "";
				out.add(new Spot(name, line.isEmpty() ? name : line, a.getLatitude(), a.getLongitude(), false, true));
			}
		} catch (Throwable ex) {
			YoldaLog.add("Yer arama: telefonun adres servisi yanıt vermedi, " + ex.getClass().getSimpleName());
		}
		return out;
	}

	private static <T> void add(List<T> to, @Nullable List<T> l) {
		if (l != null) to.addAll(l);
	}

	static List<Spot> photon(String json) throws Exception {
		List<Spot> out = new ArrayList<>();
		JSONArray f = new JSONObject(json).optJSONArray("features");
		for (int i = 0; (f != null) && (i < f.length()); i++) {
			JSONObject o = f.getJSONObject(i), p = o.optJSONObject("properties"), g = o.optJSONObject("geometry");
			JSONArray xy = (g == null) ? null : g.optJSONArray("coordinates");
			if ((p == null) || (xy == null) || (xy.length() < 2)) continue;
			List<String> parts = new ArrayList<>();
			for (String k : new String[]{"name", "street", "housenumber", "locality", "district", "city", "county", "state"}) {
				String s = p.optString(k, "").trim();
				if (!s.isEmpty() && !parts.contains(s)) parts.add(s);
			}
			String key = p.optString("osm_key"), val = p.optString("osm_value");
			out.add(new Spot(p.optString("name", ""), String.join(", ", parts), xy.getDouble(1), xy.getDouble(0),
					key.equals("railway") || key.equals("public_transport") || key.equals("route") || val.equals("bus_stop") || val.equals("subway_entrance"), false));
		}
		return out;
	}

	private static final Set<String> SKIP = Set.of("mah", "mahalle", "mahallesi", "mh", "cad", "cadde", "caddesi", "cd", "sk", "sok", "sokak", "sokagi", "blv", "bul", "bulv", "bulvar",
			"bulvari", "no", "turkiye", "tr", "kat", "daire", "apt", "apartmani", "blok", "ve");

	/** Karşılaştırılacak sözcükler: "Mah.", "No:" gibi ekler ve posta kodu sayılmaz. */
	static Set<String> words(String s) {
		Set<String> out = new HashSet<>(), all = new HashSet<>();
		for (String w : YoldaPlaceSuggest.fold(s).split("[^\\p{L}\\p{N}]+")) {
			if (w.isEmpty()) continue;
			all.add(w);
			if (!SKIP.contains(w) && !w.matches("\\d{5}")) out.add(w);
		}
		return out.isEmpty() ? all : out;
	}

	/** Yazılan sözcüklerin ne kadarı bulunan yerde geçiyor (0..1); kapı numarası yarım sayılır. */
	static double match(String q, Spot s) {
		Set<String> have = words(s.name() + " " + s.about());
		double sum = 0, hit = 0;
		for (String w : words(q)) {
			double k = Character.isDigit(w.charAt(0)) ? .5 : 1;
			sum += k;
			for (String h : have) if (h.equals(w) || ((w.length() > 3) && (h.length() > 3) && (h.startsWith(w) || w.startsWith(h)))) {
				hit += k;
				break;
			}
		}
		return (sum == 0) ? 0 : (hit / sum);
	}

	/** En iyi uyan aday: sözcük uyumu, adın birebirliği, yakınlık; durak ve hatlar ancak istenince. */
	@Nullable
	static Found best(String q, List<Spot> l, double la, double lo) {
		Found out = null;
		double max = -9;
		Set<String> w = words(q);
		boolean wants = false;
		for (String x : w) wants |= x.startsWith("metro") || x.startsWith("durag") || x.startsWith("durak") || x.startsWith("istasyon") || x.startsWith("gar") || x.startsWith("tramvay");
		for (Spot s : l) {
			double m = match(q, s), v = m + (s.google() ? .2 : 0) + (words(s.name()).equals(w) ? .3 : 0) - ((s.transit() && !wants) ? .5 : 0);
			if (!Double.isNaN(la)) v -= Math.min(.35, YoldaRadarCore.dist(la, lo, s.lat(), s.lon()) / 400_000);
			if (v <= max) continue;
			max = v;
			out = new Found(s, (s.transit() && !wants) ? Math.min(m, .5) : m);
		}
		return ((out == null) || (out.match() < .3)) ? null : out;
	}

	/** Test. */
	static void putForTest(String dest, Found f) {
		found.put(dest, f);
	}

	/** Test. */
	static void forget() {
		seen.clear();
		found.clear();
	}
}
