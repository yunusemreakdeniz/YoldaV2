package me.aap.fermata.ui.fragment;

import android.content.Context;
import android.location.Address;
import android.location.Geocoder;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Rota boyunca hava: navigasyon hedefi girilince yol (OSRM) yaklaşık 70 km arayla duraklara bölünür, her durağa
 * varış saati yolun süresinden hesaplanır, o saatteki hava Open-Meteo'dan tek istekle alınır. Yer adları
 * telefonun adres çözücüsünden (ilçe / il). Yolculuk sürdükçe 30 dakikada bir bulunduğun yerden yenilenir; hedefe
 * varınca ya da 8 saat sonra kalkar. Kısa yolda (60 km altı) gösterilmez.
 */
public final class YoldaRouteWeather {
	static final double STEP_M = 70_000, MIN_ROUTE_M = 60_000;
	static final int MAX_STOPS = 8;
	private static final long REFRESH = 30 * 60_000L, TTL = 8 * 3_600_000L;
	private static final ExecutorService NET = Executors.newSingleThreadExecutor();

	/** Durak: yer, varış (duvar saati), başlangıçtan km, hava kodu, sıcaklık. */
	public record Stop(String place, long etaMs, int km, int code, int temp) {
	}

	/** Rota: hedefin adı, toplam süre, duraklar (ilki bulunduğun yer, sonuncusu hedef). */
	public record Route(String to, long durationMs, int meters, List<Stop> stops, long fetchedAt) {
	}

	@Nullable
	private static volatile Route route;
	private static volatile double destLat = Double.NaN, destLon = Double.NaN;
	private static volatile String destName = "";
	private static volatile long destAt, fetchedAt;
	private static volatile boolean busy;
	/** Her yeni hedefte ve iptalde artar: yolda kalan eski sorgunun sonucu yazılmasın. */
	private static final java.util.concurrent.atomic.AtomicInteger GEN = new java.util.concurrent.atomic.AtomicInteger();

	private YoldaRouteWeather() {
	}

	/** Gösterilecek rota havası (yoksa null). */
	@Nullable
	public static Route current() {
		return route;
	}

	// ---- giriş ----

	/** Navigasyon hedefi girildi (adres ya da "lat,lon"). */
	public static void onDestination(Context ctx, @Nullable String dest) {
		if ((dest == null) || dest.trim().isEmpty()) return;
		if (NavFragment.isKind(dest.trim())) return; // "benzin istasyonu" bir yer adı değil: uzak bir yerin havası çıkıyordu
		Context app = ctx.getApplicationContext();
		String d = dest.trim();
		int g = GEN.incrementAndGet();
		if (route != null) { // eski hedefin havası yeni yolculukta kalmasın
			route = null;
			changed();
		}
		destLat = destLon = Double.NaN;
		NET.submit(() -> {
			if (g != GEN.get()) return;
			double[] to = YoldaRouteRadars.parseLatLon(d);
			if (to == null) to = YoldaRouteRadars.geocodeNear(app, d);
			if (to == null) {
				YoldaLog.add("Rota havası: hedef bulunamadı (" + d + ")");
				return;
			}
			if (g != GEN.get()) return; // bu arada iptal edildi ya da başka yere gidiliyor
			destLat = to[0];
			destLon = to[1];
			String nm = (YoldaRouteRadars.parseLatLon(d) != null) ? place(app, to[0], to[1]) : d;
			destName = ((nm == null) || nm.isEmpty()) ? d : shortName(nm);
			destAt = System.currentTimeMillis();
			refresh(app);
		});
	}

	/** Konum geldikçe (araçta): 30 dk'da bir yenile; hedefe varınca (1 km) ya da 8 saat sonra kaldır. */
	static void onLocation(Context ctx, double la, double lo) {
		if (Double.isNaN(destLat) || busy) return;
		long now = System.currentTimeMillis();
		if ((now - destAt > TTL) || (YoldaRadarCore.dist(la, lo, destLat, destLon) < 1000)) {
			clear();
			return;
		}
		if (now - fetchedAt > REFRESH) NET.submit(() -> refresh(ctx.getApplicationContext()));
	}

	public static void clear() {
		GEN.incrementAndGet();
		boolean had = (route != null);
		destLat = destLon = Double.NaN;
		route = null;
		if (had) changed();
	}

	/** Rota havası değişince (ana iş parçacığında) çağrılır: hava kartı yenilenir. */
	private static final java.util.Set<Runnable> listeners = new java.util.concurrent.CopyOnWriteArraySet<>();

	public static void addListener(Runnable r) {
		listeners.add(r);
	}

	public static void removeListener(Runnable r) {
		listeners.remove(r);
	}

	private static void changed() {
		me.aap.utils.app.App.get().getHandler().post(() -> {
			for (Runnable r : listeners) {
				try {
					r.run();
				} catch (Throwable ignore) {
				}
			}
		});
	}

	// ---- servis ----

	private static void refresh(Context app) {
		if (busy || Double.isNaN(destLat)) return;
		busy = true;
		int g = GEN.get();
		double toLat = destLat, toLon = destLon;
		fetchedAt = System.currentTimeMillis();
		try {
			if (Double.isNaN(toLat)) return;
			double la = YoldaRadar.lat, lo = YoldaRadar.lon;
			if (Double.isNaN(la)) {
				double[] last = YoldaRadar.lastKnown(app);
				if (last == null) throw new IllegalStateException("konum yok");
				la = last[0];
				lo = last[1];
			}
			JSONObject r = new JSONObject(YoldaInfo.get(String.format(Locale.ROOT,
					"https://router.project-osrm.org/route/v1/driving/%.5f,%.5f;%.5f,%.5f?overview=simplified&geometries=geojson",
					lo, la, toLon, toLat))).getJSONArray("routes").getJSONObject(0);
			double dur = r.getDouble("duration"), dist = r.getDouble("distance");
			if (g != GEN.get()) return;
			if (dist < MIN_ROUTE_M) {
				if (route != null) {
					route = null;
					changed();
				}
				YoldaLog.add("Rota havası: yol kısa (" + Math.round(dist / 1000) + " km), gösterilmiyor");
				return;
			}
			JSONArray c = r.getJSONObject("geometry").getJSONArray("coordinates");
			double[][] pts = new double[c.length()][];
			for (int i = 0; i < pts.length; i++) pts[i] = new double[]{c.getJSONArray(i).getDouble(1), c.getJSONArray(i).getDouble(0)};
			long now = System.currentTimeMillis();
			List<double[]> sm = sample(pts, dur, now, STEP_M, MAX_STOPS);
			StringBuilder lat = new StringBuilder(), lon = new StringBuilder();
			for (double[] s : sm) {
				lat.append((lat.length() > 0) ? "," : "").append(String.format(Locale.ROOT, "%.3f", s[0]));
				lon.append((lon.length() > 0) ? "," : "").append(String.format(Locale.ROOT, "%.3f", s[1]));
			}
			String w = YoldaInfo.get("https://api.open-meteo.com/v1/forecast?latitude=" + lat + "&longitude=" + lon
					+ "&hourly=temperature_2m,weather_code&forecast_days=2&timezone=auto&timeformat=unixtime");
			JSONArray wa = w.trim().startsWith("[") ? new JSONArray(w) : new JSONArray().put(new JSONObject(w));
			List<Stop> stops = new ArrayList<>();
			for (int i = 0; i < sm.size(); i++) {
				double[] s = sm.get(i);
				long eta = (long) s[2];
				int[] cw = (i < wa.length()) ? at(wa.getJSONObject(i).getJSONObject("hourly"), eta) : null;
				if (cw == null) continue;
				String nm = (i == sm.size() - 1) ? destName : shortName(place(app, s[0], s[1]));
				if ((nm == null) || nm.isEmpty()) nm = Math.round(s[3] / 1000) + ". km";
				stops.add(new Stop(nm, eta, (int) Math.round(s[3] / 1000), cw[0], cw[1]));
			}
			if (g != GEN.get()) return; // yolculuk iptal edildi: geç gelen sonuç karta yazılmaz
			route = stops.isEmpty() ? null : new Route(destName, (long) (dur * 1000), (int) dist, stops, now);
			Stop wst = worst(stops);
			YoldaLog.add("Rota havası: " + destName + " · " + stops.size() + " durak"
					+ ((wst != null) ? (" · dikkat " + wst.place() + " " + YoldaWeather.text(wst.code()) + " " + wst.temp() + "°") : ""));
			changed();
		} catch (Throwable ex) {
			YoldaLog.add("Rota havası alınamadı: " + ex.getClass().getSimpleName() + " " + ex.getMessage());
		} finally {
			busy = false;
		}
	}

	/** O saate en yakın saatlik tahmin: {kod, sıcaklık}; yoksa null. */
	@Nullable
	static int[] at(JSONObject hourly, long etaMs) throws Exception {
		JSONArray t = hourly.getJSONArray("time"), tc = hourly.getJSONArray("temperature_2m"), wc = hourly.getJSONArray("weather_code");
		int best = -1;
		long bd = Long.MAX_VALUE;
		for (int i = 0; i < t.length(); i++) {
			long d = Math.abs(t.getLong(i) * 1000 - etaMs);
			if (d < bd) {
				bd = d;
				best = i;
			}
		}
		if ((best < 0) || (bd > 2 * 3_600_000L) || tc.isNull(best) || wc.isNull(best)) return null;
		return new int[]{wc.getInt(best), (int) Math.round(tc.getDouble(best))};
	}

	@Nullable
	@SuppressWarnings("deprecation")
	private static String place(Context app, double la, double lo) {
		try {
			List<Address> l = new Geocoder(app, new Locale("tr", "TR")).getFromLocation(la, lo, 1);
			if ((l == null) || l.isEmpty()) return null;
			Address a = l.get(0);
			String il = a.getAdminArea(), ilce = a.getSubAdminArea();
			if ((ilce != null) && (il != null) && !ilce.equalsIgnoreCase(il) && !"Merkez".equalsIgnoreCase(ilce)) return ilce + ", " + il;
			return (il != null) ? il : (a.getLocality() != null) ? a.getLocality() : ilce;
		} catch (Throwable ex) {
			return null;
		}
	}

	/** Testler için: rota havasını elle kur (null: kaldır). */
	public static void setForTest(@Nullable Route r) {
		GEN.incrementAndGet();
		destLat = destLon = Double.NaN;
		route = r;
		changed();
	}

	// ---- saf hesap (birim testli) ----

	/**
	 * Yolu duraklara böler: başlangıç, her step metrede bir nokta (en çok max-2 ara durak, gerekirse aralık
	 * büyür) ve hedef. Varış saati, gidilen mesafenin toplam mesafeye oranı × süre.
	 *
	 * @param pts {lat, lon} noktaları
	 * @return {lat, lon, varış ms, başlangıçtan metre}
	 */
	static List<double[]> sample(double[][] pts, double durSec, long nowMs, double step, int max) {
		List<double[]> out = new ArrayList<>();
		if (pts.length == 0) return out;
		double[] cum = new double[pts.length];
		for (int i = 1; i < pts.length; i++)
			cum[i] = cum[i - 1] + YoldaRadarCore.dist(pts[i - 1][0], pts[i - 1][1], pts[i][0], pts[i][1]);
		double total = cum[pts.length - 1];
		if (total <= 0) return out;
		int mid = (int) Math.floor(total / step);
		if (cum.length > 0 && (total - mid * step) < step * 0.4) mid--; // hedefe çok yakın ara durak olmasın
		mid = Math.max(0, mid);
		double st = step;
		if (mid > max - 2) {
			mid = max - 2;
			st = total / (mid + 1);
		}
		out.add(new double[]{pts[0][0], pts[0][1], nowMs, 0});
		int j = 1;
		for (int k = 1; k <= mid; k++) {
			double target = k * st;
			while ((j < cum.length - 1) && (cum[j] < target)) j++;
			out.add(new double[]{pts[j][0], pts[j][1], nowMs + durSec * 1000 * (cum[j] / total), cum[j]});
		}
		int e = pts.length - 1;
		out.add(new double[]{pts[e][0], pts[e][1], nowMs + durSec * 1000, total});
		return out;
	}

	/** Sürüş için tehlike derecesi: 0 yok, 1 yağmur / çisenti, 2 sis / kuvvetli yağmur, 3 kar / donan yağış / fırtına / buzlanma. */
	static int hazard(int code, int temp) {
		boolean wet = (code >= 51);
		if ((code >= 71 && code <= 77) || code == 85 || code == 86 || code == 56 || code == 57 || code == 66 || code == 67 || code >= 95)
			return 3;
		if (wet && (temp <= 0)) return 3; // donma noktasında yağış: buzlanma
		if (code == 45 || code == 48 || code == 65 || code == 82 || code == 63 || code == 81) return 2;
		if (wet) return 1;
		return 0;
	}

	/** Duraklar içinde en tehlikelisi (eşitlikte en erken); hiç tehlike yoksa null. */
	@Nullable
	static Stop worst(List<Stop> l) {
		Stop b = null;
		int bh = 0;
		for (Stop s : l) {
			int h = hazard(s.code(), s.temp());
			if (h > bh) {
				bh = h;
				b = s;
			}
		}
		return b;
	}

	/** "Kar, −1°, buzlanma" gibi kısa durum. */
	static String cond(int code, int temp) {
		String t = YoldaWeather.text(code) + " " + temp + "°";
		if ((code >= 51) && (temp <= 0)) t += " · buzlanma";
		return t;
	}

	/** "Gerede, Bolu" → "Gerede"; yer adının ilk parçası (kartta kısa). */
	static String shortName(@Nullable String s) {
		if (s == null) return "";
		int i = s.indexOf(',');
		return ((i > 0) ? s.substring(0, i) : s).trim();
	}

	static String hhmm(long ms) {
		Calendar c = Calendar.getInstance();
		c.setTimeInMillis(ms);
		return String.format(Locale.ROOT, "%02d:%02d", c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE));
	}
}
