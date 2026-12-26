package me.aap.fermata.ui.fragment;

import android.content.Context;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Yolda'nın kendi rotası (navigasyon ekranı): yolun çizgisi, süresi, dönüşleri, trafiği ve üstündeki radarlar.
 * Kullanıcının TomTom anahtarı varsa canlı trafikli TomTom, yoksa (ya da yanıt vermezse) açık OSRM servisi.
 */
public final class YoldaRoute {
	/** Dönüş: yolun başından kaç metrede, dönüş açısı (sağ +, sol −, 0 düz, 180 U), dönel kavşakta çıkış, yolun adı. */
	public record Step(int at, int angle, int exit, String road, boolean arrive) {
	}

	/** Sıkışık bölüm (baş ve son metre; ağırlık 1 yavaş, 2 sıkışık). */
	public record Jam(int from, int to, int level) {
	}

	/** Yolun üstündeki radar: kaç metrede. */
	public record Cam(YoldaRadarCore.Cam cam, int at) {
	}

	/** Bir seçenek: {@code pts} enlem, boylam sırayla; {@code cum} her noktanın başa uzaklığı (m). */
	public record Plan(String dest, double[] pts, int[] cum, int meters, int seconds, int delay, boolean live,
										 List<Step> steps, List<Jam> jams, List<Cam> cams) {
		public int size() {
			return cum.length;
		}

		Plan with(List<Cam> c) {
			return new Plan(dest, pts, cum, meters, seconds, delay, live, steps, jams, c);
		}
	}

	/** Yola oturtulmuş konum: yoldan sapma (m), yolun kaçıncı metresi, hangi parça, o parçanın yönü. */
	public record Snap(double off, int at, int seg, double bearing, double lat, double lon) {
	}

	private YoldaRoute() {
	}

	// ---- alma ----

	/** Hedefe giden yollar (en çok iki; ilki en hızlısı). Arka planda çağır. */
	public static List<Plan> fetch(Context ctx, String dest, double la, double lo) throws Exception {
		double[] to = YoldaRouteRadars.parseLatLon(dest);
		if (to == null) to = YoldaNearby.geocode(dest, la, lo);
		if (to == null) throw new java.io.FileNotFoundException("Yer bulunamadı");
		List<Plan> out = null;
		String key = YoldaTomTom.takeKey(ctx);
		if (key != null) {
			try {
				int[] code = new int[1];
				String s = YoldaTomTom.fetch(tomTomUrl(key, la, lo, to[0], to[1]), code);
				if (code[0] == 200) out = parseTomTom(s, dest);
				else {
					YoldaTomTom.onCode(code[0]);
					YoldaLog.add("Rota: TomTom yanıt vermedi (" + code[0] + ")");
				}
			} catch (Exception ex) {
				YoldaLog.add("Rota: TomTom'a ulaşılamadı, " + ex.getClass().getSimpleName());
			}
		}
		if ((out == null) || out.isEmpty()) out = parseOsrm(YoldaInfo.get(osrmUrl(la, lo, to[0], to[1]), YoldaInfo.APP_UA), dest);
		if (out.isEmpty()) throw new java.io.FileNotFoundException("Yol bulunamadı");
		List<YoldaRadarCore.Cam> cams = YoldaRadar.effectiveCams();
		List<Plan> l = new ArrayList<>();
		for (Plan p : out) l.add(p.with(along(p, cams)));
		return l;
	}

	static String osrmUrl(double la, double lo, double la2, double lo2) {
		return String.format(Locale.ROOT, "https://router.project-osrm.org/route/v1/driving/%.5f,%.5f;%.5f,%.5f"
				+ "?overview=full&geometries=geojson&steps=true&alternatives=true", lo, la, lo2, la2);
	}

	static String tomTomUrl(String key, double la, double lo, double la2, double lo2) throws Exception {
		return String.format(Locale.ROOT, "https://api.tomtom.com/routing/1/calculateRoute/%.5f,%.5f:%.5f,%.5f/json", la, lo, la2, lo2)
				+ "?traffic=true&travelMode=car&routeType=fastest&maxAlternatives=1&instructionsType=text&language=tr-TR&sectionType=traffic&key="
				+ java.net.URLEncoder.encode(key, "UTF-8");
	}

	// ---- ayrıştırma (birim testli) ----

	static List<Plan> parseOsrm(String json, String dest) throws Exception {
		JSONObject o = new JSONObject(json);
		List<Plan> out = new ArrayList<>();
		JSONArray rs = o.optJSONArray("routes");
		if (!"Ok".equals(o.optString("code")) || (rs == null)) return out;
		for (int i = 0; (i < rs.length()) && (i < 2); i++) {
			JSONObject r = rs.getJSONObject(i);
			JSONArray c = r.getJSONObject("geometry").getJSONArray("coordinates");
			if (c.length() < 2) continue;
			double[] pts = new double[c.length() * 2];
			for (int k = 0; k < c.length(); k++) {
				pts[k * 2] = c.getJSONArray(k).getDouble(1);
				pts[k * 2 + 1] = c.getJSONArray(k).getDouble(0);
			}
			int[] cum = cum(pts);
			int total = cum[cum.length - 1];
			List<Step> st = new ArrayList<>();
			double at = 0, len = Math.max(1, r.optDouble("distance", total));
			JSONArray legs = r.optJSONArray("legs");
			for (int l = 0; (legs != null) && (l < legs.length()); l++) {
				JSONArray ss = legs.getJSONObject(l).optJSONArray("steps");
				for (int k = 0; (ss != null) && (k < ss.length()); k++) {
					JSONObject s = ss.getJSONObject(k), m = s.getJSONObject("maneuver");
					String type = m.optString("type"), mod = m.optString("modifier", "");
					int ang = angle(mod);
					String road = s.optString("name", "").trim();
					if (road.isEmpty()) road = s.optString("ref", "").trim();
					boolean arrive = "arrive".equals(type), round = type.contains("rotary") || type.contains("roundabout");
					int exit = round ? m.optInt("exit", 0) : 0;
					// yalnız sürücünün bir şey yapacağı yerler: yol adının değişmesi, düz devam ve kavşaktan çıkış satırı sayılmaz
					boolean skip = "depart".equals(type) || type.startsWith("exit r") || (round && (exit == 0))
							|| (!round && !arrive && ((ang == 0) || "new name".equals(type) || "notification".equals(type)
							|| ("continue".equals(type) && (Math.abs(ang) < 90))));
					if (!skip) st.add(new Step((int) Math.round(at * total / len), arrive ? 0 : ang, exit, road, arrive));
					at += s.optDouble("distance", 0);
				}
			}
			out.add(new Plan(dest, pts, cum, total, (int) Math.round(r.optDouble("duration")), 0, false, st, new ArrayList<>(), new ArrayList<>()));
		}
		return out;
	}

	static List<Plan> parseTomTom(String json, String dest) throws Exception {
		List<Plan> out = new ArrayList<>();
		JSONArray rs = new JSONObject(json).optJSONArray("routes");
		if (rs == null) return out;
		for (int i = 0; (i < rs.length()) && (i < 2); i++) {
			JSONObject r = rs.getJSONObject(i), sum = r.getJSONObject("summary");
			List<double[]> q = new ArrayList<>();
			JSONArray legs = r.getJSONArray("legs");
			for (int l = 0; l < legs.length(); l++) {
				JSONArray p = legs.getJSONObject(l).getJSONArray("points");
				for (int k = 0; k < p.length(); k++) q.add(new double[]{p.getJSONObject(k).getDouble("latitude"), p.getJSONObject(k).getDouble("longitude")});
			}
			if (q.size() < 2) continue;
			double[] pts = new double[q.size() * 2];
			for (int k = 0; k < q.size(); k++) {
				pts[k * 2] = q.get(k)[0];
				pts[k * 2 + 1] = q.get(k)[1];
			}
			int[] cum = cum(pts);
			int total = cum[cum.length - 1];
			double len = Math.max(1, sum.optDouble("lengthInMeters", total));
			List<Step> st = new ArrayList<>();
			JSONObject g = r.optJSONObject("guidance");
			JSONArray in = (g != null) ? g.optJSONArray("instructions") : null;
			for (int k = 0; (in != null) && (k < in.length()); k++) {
				JSONObject s = in.getJSONObject(k);
				String m = s.optString("maneuver"), road = s.optString("street", "").trim();
				if (road.isEmpty() && (s.optJSONArray("roadNumbers") != null) && (s.getJSONArray("roadNumbers").length() > 0))
					road = s.getJSONArray("roadNumbers").getString(0);
				boolean arrive = m.startsWith("ARRIVE"), round = m.startsWith("ROUNDABOUT");
				int ang = tomTomAngle(m);
				if (!arrive && !round && (ang == 0)) continue;
				st.add(new Step((int) Math.round(s.optDouble("routeOffsetInMeters", 0) * total / len), ang,
						round ? parse(s.optString("roundaboutExitNumber", "0")) : 0, road, arrive));
			}
			List<Jam> jams = new ArrayList<>();
			JSONArray se = r.optJSONArray("sections");
			for (int k = 0; (se != null) && (k < se.length()); k++) {
				JSONObject s = se.getJSONObject(k);
				int lvl = s.optInt("magnitudeOfDelay", 0), a = s.optInt("startPointIndex", -1), b = s.optInt("endPointIndex", -1);
				if (!"TRAFFIC".equals(s.optString("sectionType")) || (lvl < 1) || (a < 0) || (b <= a) || (b >= cum.length)) continue;
				jams.add(new Jam(cum[a], cum[b], (lvl >= 2) ? 2 : 1));
			}
			out.add(new Plan(dest, pts, cum, total, sum.optInt("travelTimeInSeconds"), sum.optInt("trafficDelayInSeconds", 0), true, st, jams, new ArrayList<>()));
		}
		return out;
	}

	private static int parse(String s) {
		try {
			return Integer.parseInt(s.trim());
		} catch (NumberFormatException ex) {
			return 0;
		}
	}

	static int angle(String mod) {
		return switch (mod) {
			case "slight right" -> 45;
			case "right" -> 90;
			case "sharp right" -> 135;
			case "slight left" -> -45;
			case "left" -> -90;
			case "sharp left" -> -135;
			case "uturn" -> 180;
			default -> 0;
		};
	}

	static int tomTomAngle(String m) {
		return switch (m) {
			case "TURN_RIGHT", "ROUNDABOUT_RIGHT" -> 90;
			case "TURN_LEFT", "ROUNDABOUT_LEFT" -> -90;
			case "SHARP_RIGHT" -> 135;
			case "SHARP_LEFT" -> -135;
			case "BEAR_RIGHT", "KEEP_RIGHT", "MOTORWAY_EXIT_RIGHT", "TAKE_EXIT" -> 45;
			case "BEAR_LEFT", "KEEP_LEFT", "MOTORWAY_EXIT_LEFT" -> -45;
			case "MAKE_UTURN", "TRY_MAKE_UTURN", "ROUNDABOUT_BACK" -> 180;
			default -> 0;
		};
	}

	// ---- sözler ----

	/** "Sağa dön", "2. çıkıştan çık", "Hedefe vardın". */
	public static String verb(Step s) {
		if (s.arrive()) return "Hedefe varıyorsun";
		if (s.exit() > 0) return "Dönel kavşakta " + s.exit() + ". çıkıştan çık";
		return switch (s.angle()) {
			case 45 -> "Hafif sağa";
			case 90 -> "Sağa dön";
			case 135 -> "Keskin sağa dön";
			case -45 -> "Hafif sola";
			case -90 -> "Sola dön";
			case -135 -> "Keskin sola dön";
			case 180 -> "Geri dön";
			default -> "Düz devam et";
		};
	}

	/** Söylenecek cümle: "300 metre sonra sağa dön, Söğütlü Çeşme Caddesi"; {@code m} 0: şimdi. */
	static String say(Step s, int m) {
		String v = verb(s);
		if (m > 0) v = ((m >= 1000) ? (Math.round(m / 1000f) + " kilometre") : (m + " metre")) + " sonra "
				+ (s.arrive() ? "hedefindesin" : (v.substring(0, 1).toLowerCase(new Locale("tr")) + v.substring(1)));
		else if (s.arrive()) return "Hedefine vardın";
		return (s.arrive() || s.road().isEmpty()) ? v : (v + ", " + s.road());
	}

	/** "850 m", "2,4 km", "18 km". */
	public static String dist(int m) {
		if (m < 1000) return Math.max(0, (m >= 100) ? (Math.round(m / 10f) * 10) : (Math.round(m / 5f) * 5)) + " m";
		return String.format(new Locale("tr"), (m < 10_000) ? "%.1f km" : "%.0f km", m / 1000f);
	}

	/** "24 dk", "1 sa 10 dk". */
	public static String time(int sec) {
		int m = Math.max(1, Math.round(sec / 60f));
		return (m >= 60) ? ((m / 60) + " sa " + (m % 60) + " dk") : (m + " dk");
	}

	/** Şimdi yola çıkılırsa varış saati. */
	public static String arrive(int sec) {
		return new java.text.SimpleDateFormat("HH:mm", Locale.ROOT).format(new java.util.Date(System.currentTimeMillis() + sec * 1000L));
	}

	// ---- geometri (birim testli) ----

	static int[] cum(double[] pts) {
		int n = pts.length / 2;
		int[] c = new int[n];
		double d = 0;
		for (int i = 1; i < n; i++) {
			d += YoldaRadarCore.dist(pts[i * 2 - 2], pts[i * 2 - 1], pts[i * 2], pts[i * 2 + 1]);
			c[i] = (int) Math.round(d);
		}
		return c;
	}

	/** Konumu yola oturt. {@code near}: son bilinen metre (önce yakınında aranır); -1: bütün yol. */
	public static Snap snap(Plan p, double la, double lo, int near) {
		Snap s = null;
		if (near >= 0) {
			s = snap(p, la, lo, Math.max(0, near - 150), near + 1500);
			if (s.off() <= 45) return s;
		}
		Snap all = snap(p, la, lo, 0, Integer.MAX_VALUE);
		return ((s != null) && (s.off() <= all.off() + 10)) ? s : all;
	}

	private static Snap snap(Plan p, double la, double lo, int from, int to) {
		double kx = Math.cos(Math.toRadians(la)) * 111_320d, ky = 110_540d, best = Double.MAX_VALUE, bt = 0;
		int bi = 0;
		int[] cum = p.cum();
		double[] q = p.pts();
		for (int i = 0; i < cum.length - 1; i++) {
			if ((cum[i + 1] < from) || (cum[i] > to)) continue;
			double ax = (q[i * 2 + 1] - lo) * kx, ay = (q[i * 2] - la) * ky, bx = (q[i * 2 + 3] - lo) * kx, by = (q[i * 2 + 2] - la) * ky;
			double dx = bx - ax, dy = by - ay, l2 = dx * dx + dy * dy, t = (l2 == 0) ? 0 : Math.max(0, Math.min(1, -(ax * dx + ay * dy) / l2));
			double x = ax + dx * t, y = ay + dy * t, d = x * x + y * y;
			if (d < best) {
				best = d;
				bi = i;
				bt = t;
			}
		}
		double sla = q[bi * 2] + (q[bi * 2 + 2] - q[bi * 2]) * bt, slo = q[bi * 2 + 1] + (q[bi * 2 + 3] - q[bi * 2 + 1]) * bt;
		return new Snap(Math.sqrt(best), (int) Math.round(cum[bi] + (cum[bi + 1] - cum[bi]) * bt), bi,
				YoldaRadarCore.bearing(q[bi * 2], q[bi * 2 + 1], q[bi * 2 + 2], q[bi * 2 + 3]), sla, slo);
	}

	/** Yolun {@code m} metresindeki nokta: {enlem, boylam, yön}. */
	public static double[] at(Plan p, double m) {
		int[] c = p.cum();
		int lo = 0, hi = c.length - 2;
		while (lo < hi) {
			int k = (lo + hi + 1) >>> 1;
			if (c[k] <= m) lo = k;
			else hi = k - 1;
		}
		double[] q = p.pts();
		double t = Math.max(0, Math.min(1, (m - c[lo]) / Math.max(1, c[lo + 1] - c[lo])));
		return new double[]{q[lo * 2] + (q[lo * 2 + 2] - q[lo * 2]) * t, q[lo * 2 + 1] + (q[lo * 2 + 3] - q[lo * 2 + 1]) * t,
				YoldaRadarCore.bearing(q[lo * 2], q[lo * 2 + 1], q[lo * 2 + 2], q[lo * 2 + 3])};
	}

	/** Yolun üstündeki radarlar (yola en çok 35 m, yönü uyan), sırayla; 80 m içinde yinelenen sayılmaz. */
	static List<Cam> along(Plan p, List<YoldaRadarCore.Cam> cams) {
		double la0 = 90, la1 = -90, lo0 = 180, lo1 = -180;
		double[] q = p.pts();
		for (int i = 0; i < q.length; i += 2) {
			la0 = Math.min(la0, q[i]);
			la1 = Math.max(la1, q[i]);
			lo0 = Math.min(lo0, q[i + 1]);
			lo1 = Math.max(lo1, q[i + 1]);
		}
		List<Cam> l = new ArrayList<>();
		for (YoldaRadarCore.Cam c : cams) {
			if ((c.lat() < la0 - .001) || (c.lat() > la1 + .001) || (c.lon() < lo0 - .001) || (c.lon() > lo1 + .001)) continue;
			Snap s = snap(p, c.lat(), c.lon(), 0, Integer.MAX_VALUE);
			if ((s.off() > 35) || ((c.dir() >= 0) && (YoldaRadarCore.angleDiff(s.bearing(), c.dir()) > YoldaRadarCore.DIR_DEG))) continue;
			l.add(new Cam(c, s.at()));
		}
		Collections.sort(l, (a, b) -> Integer.compare(a.at(), b.at()));
		List<Cam> out = new ArrayList<>();
		for (Cam c : l) if (out.isEmpty() || (c.at() - out.get(out.size() - 1).at() > 80)) out.add(c);
		return out;
	}

	/** Bu metreden sonraki ilk dönüş (yoksa null). */
	@Nullable
	public static Step next(Plan p, int at) {
		for (Step s : p.steps()) if (s.at() > at + 5) return s;
		return null;
	}
}
