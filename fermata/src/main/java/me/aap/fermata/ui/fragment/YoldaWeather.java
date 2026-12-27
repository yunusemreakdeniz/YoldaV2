package me.aap.fermata.ui.fragment;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import me.aap.fermata.ui.view.YoldaStyle;
import me.aap.utils.app.App;
import me.aap.utils.async.Completed;
import me.aap.utils.async.FutureSupplier;
import me.aap.utils.async.Promise;
import me.aap.utils.log.Log;

/**
 * Hava durumu kartı: Open-Meteo (ücretsiz, anahtarsız). Konum telefonun bilinen son konumundan (izin yoksa
 * İstanbul); sonuç 15 dakika saklanır, internet yokken son bilinen gösterilir. Çok az veri harcar (~2 KB).
 */
public final class YoldaWeather {
	private static final long CACHE_MS = 15 * 60_000L;
	private static Now cached;
	@androidx.annotation.VisibleForTesting
	static volatile Boolean nightForTest;
	private static long cachedAt;

	private YoldaWeather() {
	}

	/** Saat: sıcaklık, hava kodu; sürüş uyarısı için rüzgâr hamlesi (km/s), görüş (m), yağış (mm); bilinmiyorsa -1. */
	public record Hour(String time, int temp, int code, int gust, int vis, double precip) {
		public Hour(String time, int temp, int code) {
			this(time, temp, code, -1, -1, -1);
		}
	}

	public record Now(int temp, int code, int wind, String place, List<Hour> hours) {
	}

	/** Son alınan hava kalitesi (Avrupa AQI), bilinmiyorsa -1. Kart ve ayrıntı sayfası ortak kullanır. */
	private static volatile int aqiLast = -1;
	/** Son UV indeksi (Open-Meteo, hava kalitesiyle aynı istek), bilinmiyorsa -1. */
	private static volatile double uvLast = -1;

	public static double uvNow() {
		return uvLast;
	}

	/** Hava kalitesi yanıtından UV indeksi (yoksa -1). */
	static double parseUv(String json) throws Exception {
		JSONObject c = new JSONObject(json).optJSONObject("current");
		if ((c == null) || c.isNull("uv_index")) return -1;
		double v = c.optDouble("uv_index", -1);
		return (Double.isNaN(v) || (v < 0)) ? -1 : v;
	}

	/** DSÖ UV bandı: 0-2 Düşük, 3-5 Orta, 6-7 Yüksek, 8-10 Çok yüksek, 11+ Aşırı. */
	public static String uvText(double uv) {
		if (uv < 0) return "";
		long u = Math.round(uv);
		if (u <= 2) return "Düşük";
		if (u <= 5) return "Orta";
		if (u <= 7) return "Yüksek";
		if (u <= 10) return "Çok yüksek";
		return "Aşırı";
	}

	public static int uvColor(double uv) {
		long u = Math.round(uv);
		if (u <= 2) return 0xFF34D399;
		if (u <= 5) return 0xFFFACC15;
		if (u <= 7) return 0xFFFB923C;
		if (u <= 10) return 0xFFF87171;
		return 0xFFC084FC;
	}

	public static int aqiNow() {
		return aqiLast;
	}

	private static int fetchAqi(double[] ll) throws Exception {
		String js = get(String.format(Locale.ROOT,
				"https://air-quality-api.open-meteo.com/v1/air-quality?latitude=%.3f&longitude=%.3f&current=european_aqi,uv_index&timezone=auto",
				ll[0], ll[1]));
		int v = parseAqi(js);
		if (v >= 0) aqiLast = v;
		uvLast = parseUv(js);
		return v;
	}

	/** Saat ("17:00") + Türkçe bulunma eki: 17:00'de, 16:00'da, 13:00'te (saat sesli okunuşuna göre). */
	static String atHour(String time) {
		int h;
		try {
			h = Integer.parseInt(time.substring(0, time.indexOf(':')));
		} catch (Exception ex) {
			return time;
		}
		String suf;
		if (h == 0) suf = "da"; // sıfır
		else if ((h == 10) || (h == 6) || (h == 9) || (h == 16) || (h == 19)) suf = "da"; // on, altı, dokuz
		else if ((h % 10 == 3) || (h % 10 == 4) || (h % 10 == 5)) suf = "te"; // üç, dört, beş
		else suf = "de";
		return time + "'" + suf;
	}

	/** Yağış kodu mu (çisenti, yağmur, kar, sağanak, fırtına). */
	static boolean wet(int code) {
		return code >= 51;
	}

	/**
	 * Önümüzdeki saatlerde hava değişimi: kuruysa ilk yağışlı saat ("17:00'de yağmur"), yağışlıysa ilk kuru saat
	 * ("19:00'da diner"); değişim yoksa boş.
	 */
	public static String changeHint(Now n) {
		List<Hour> hs = n.hours();
		boolean now = wet(n.code());
		for (int i = 1; i < hs.size(); i++) {
			Hour h = hs.get(i);
			if (wet(h.code()) == now) continue;
			if (now) return atHour(h.time()) + " diner";
			int c = h.code();
			String w = ((c >= 71) && (c <= 77)) || ((c >= 85) && (c <= 86)) ? "kar" : (c >= 95) ? "fırtına" : "yağmur";
			return atHour(h.time()) + " " + w;
		}
		return "";
	}

	/** Sürüş uyarısı türü ve eşikleri (saatlik tahminden; resmî uyarı değildir). */
	static final int GUST_KMH = 60, FOG_M = 500;
	static final double HEAVY_MM = 4;

	/** Bir saatin sürüş riski: buzlanma, yoğun sis, fırtına, kuvvetli yağış, kuvvetli rüzgâr; yoksa boş. */
	static String risk(Hour h) {
		int c = h.code();
		boolean wetNow = (h.precip() > 0) || wet(c);
		if ((h.temp() <= 1) && wetNow) return "Buzlanma riski";
		if (((h.vis() >= 0) && (h.vis() < FOG_M)) || (c == 45) || (c == 48)) return "Yoğun sis";
		if (c >= 95) return "Fırtına";
		if ((h.precip() >= HEAVY_MM) || (c == 65) || (c == 82) || (c == 75) || (c == 86)) return "Kuvvetli yağış";
		if (h.gust() >= GUST_KMH) return "Kuvvetli rüzgâr";
		return "";
	}

	/**
	 * Önümüzdeki saatlerin ilk sürüş riski: "Buzlanma riski · şimdi" / "Yoğun sis · 22:00'de"; yoksa boş.
	 * Kartta, telefon karosunda ve hava sayfasında uyarı olarak gösterilir.
	 */
	public static String driveAlert(Now n) {
		List<Hour> hs = n.hours();
		for (int i = 0; i < hs.size(); i++) {
			String r = risk(hs.get(i));
			if (r.isEmpty()) continue;
			return r + " · " + ((i == 0) ? "şimdi" : atHour(hs.get(i).time()));
		}
		return "";
	}

	/** Sürüş riskinin sesli hali: "Dikkat, yoğun sis 22:00'de" / "Dikkat, buzlanma riski şu an". */
	static String spokenAlert(String alert) {
		if (alert.isEmpty()) return "";
		String s = alert.replace(" · şimdi", " şu an").replace(" · ", " ");
		return "Dikkat, " + Character.toLowerCase(s.charAt(0)) + s.substring(1);
	}

	private static long tripWarnedAt;

	/** Yolculuk başlarken: önümüzdeki saatlerde sürüş riski varsa bir kez sesli söyle (saatte en çok bir kez). */
	public static void warnForTrip(Context ctx) {
		long now = System.currentTimeMillis();
		if (now - tripWarnedAt < 3_600_000L) return;
		Context app = ctx.getApplicationContext();
		App.get().getHandler().postDelayed(() -> get(app).onSuccess(n -> {
			String al = (n != null) ? driveAlert(n) : "";
			if (al.isEmpty()) return;
			tripWarnedAt = System.currentTimeMillis();
			YoldaLog.add("Sürüş riski (yolculuk başı): " + al);
			YoldaSpeak.sayAlways(app, spokenAlert(al));
		}), 8000); // araç bağlanınca ses yolu otursun
	}

	/** Saklanan son hava (yoksa null; ağ isteği yapmaz). */
	@Nullable
	public static Now cachedNow() {
		return cached;
	}

	/** Güncel hava (saklanan taze ise hemen). */
	public static FutureSupplier<Now> get(Context ctx) {
		Context app = ctx.getApplicationContext();
		if ((cached != null) && (System.currentTimeMillis() - cachedAt < CACHE_MS) && !moved(app, cachedLl))
			return Completed.completed(cached);
		Promise<Now> p = new Promise<>();
		App.get().getExecutor().submit(() -> {
			try {
				double[] ll = location(app);
				String place = placeName(app, ll);
				String url = String.format(Locale.ROOT, "https://api.open-meteo.com/v1/forecast?latitude=%.3f&longitude=%.3f"
						+ "&current=temperature_2m,weather_code,wind_speed_10m"
						+ "&hourly=temperature_2m,weather_code,wind_gusts_10m,visibility,precipitation"
						+ "&forecast_hours=8&timezone=auto", ll[0], ll[1]);
				Now n = parse(get(url), place);
				try { // hava kalitesi kart çipi için (ayrı servis; alınamazsa önceki değer kalır)
					fetchAqi(ll);
				} catch (Throwable ex) {
					Log.d("Hava kalitesi alınamadı: ", ex.getClass().getSimpleName());
				}
				cached = n;
				cachedAt = System.currentTimeMillis();
				cachedLl = ll;
				prefs(app).edit().putString("weather_last", serialize(n))
						.putFloat("loc_lat", (float) ll[0]).putFloat("loc_lon", (float) ll[1]).apply(); // otomatik tema (gün doğumu)
				p.complete(n);
			} catch (Throwable ex) {
				Log.e(ex, "Hava durumu alınamadı");
				Now last = deserialize(prefs(app).getString("weather_last", null));
				if (last != null) p.complete(last);
				else p.completeExceptionally(ex);
			}
		});
		return p;
	}

	private static double[] cachedLl;

	/** Saklanan hava başka bir yerin mi (3 km'den fazla uzaklaşıldı). */
	private static boolean moved(Context ctx, @Nullable double[] at) {
		if (at == null) return true;
		double[] now = location(ctx);
		return YoldaRadarCore.dist(at[0], at[1], now[0], now[1]) > 3000;
	}

	/**
	 * Konum: sürüşteki canlı konum, yoksa telefonun en yeni bilinen konumu, yoksa son kullanılan konum; hiçbiri
	 * yoksa İstanbul. (Önceden bilinen konum o an alınamayınca doğrudan İstanbul'a düşüyor, sesli asistan
	 * "Fatih" diyordu.)
	 */
	@SuppressLint("MissingPermission")
	private static double[] location(Context ctx) {
		try {
			if (YoldaRadar.hasFix() && !Double.isNaN(YoldaRadar.lat)) return new double[]{YoldaRadar.lat, YoldaRadar.lon};
		} catch (Throwable ignore) {
		}
		double[] l = lastKnown(ctx);
		if (l != null) return l;
		SharedPreferences p = prefs(ctx);
		if (p.contains("loc_lat")) return new double[]{p.getFloat("loc_lat", 41.01f), p.getFloat("loc_lon", 28.98f)};
		return new double[]{41.01, 28.98};
	}

	@SuppressLint("MissingPermission")
	@Nullable
	private static double[] lastKnown(Context ctx) {
		try {
			if ((ctx.checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION)
					== PackageManager.PERMISSION_GRANTED) || (ctx.checkSelfPermission(
					android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED)) {
				LocationManager lm = ctx.getSystemService(LocationManager.class);
				Location best = null;
				for (String pr : lm.getProviders(true)) {
					Location l = lm.getLastKnownLocation(pr);
					if ((l != null) && ((best == null) || (l.getTime() > best.getTime()))) best = l;
				}
				if (best != null) return new double[]{best.getLatitude(), best.getLongitude()};
			}
		} catch (Throwable ex) {
			Log.e(ex, "Konum alınamadı");
		}
		return null;
	}

	private static String placeName(Context ctx, double[] ll) {
		try {
			android.location.Geocoder g = new android.location.Geocoder(ctx, new Locale("tr", "TR"));
			@SuppressWarnings("deprecation") List<android.location.Address> a = g.getFromLocation(ll[0], ll[1], 1);
			if ((a != null) && !a.isEmpty()) {
				android.location.Address ad = a.get(0);
				String s = (ad.getSubAdminArea() != null) ? ad.getSubAdminArea() : ad.getLocality();
				if (s == null) s = ad.getAdminArea();
				if (s != null) return s;
			}
		} catch (Throwable ignore) {
		}
		return "Konumun";
	}

	private static String get(String url) throws Exception {
		return YoldaNet.retry(() -> getOnce(url));
	}

	private static String getOnce(String url) throws Exception {
		HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
		c.setConnectTimeout(8000);
		c.setReadTimeout(10000);
		c.setRequestProperty("User-Agent", "Yolda/2");
		try (InputStream in = c.getInputStream(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
			byte[] buf = new byte[8192];
			for (int n; (n = in.read(buf)) > 0; ) out.write(buf, 0, n);
			return out.toString(StandardCharsets.UTF_8.name());
		} finally {
			c.disconnect();
		}
	}

	static Now parse(String json, String place) throws Exception {
		JSONObject o = new JSONObject(json);
		JSONObject cur = o.getJSONObject("current");
		List<Hour> hours = new ArrayList<>();
		JSONObject h = o.optJSONObject("hourly");
		if (h != null) {
			JSONArray t = h.getJSONArray("time"), te = h.getJSONArray("temperature_2m"), wc = h.getJSONArray("weather_code");
			JSONArray gu = h.optJSONArray("wind_gusts_10m"), vi = h.optJSONArray("visibility"), pr = h.optJSONArray("precipitation");
			for (int i = 0; i < t.length(); i++) {
				String time = t.getString(i);
				int k = time.indexOf('T');
				int g = ((gu == null) || gu.isNull(i)) ? -1 : (int) Math.round(gu.optDouble(i, -1));
				int v = ((vi == null) || vi.isNull(i)) ? -1 : (int) Math.round(vi.optDouble(i, -1));
				double p = ((pr == null) || pr.isNull(i)) ? -1 : pr.optDouble(i, -1);
				hours.add(new Hour((k >= 0) ? time.substring(k + 1) : time, (int) Math.round(te.getDouble(i)), wc.getInt(i), g, v, p));
			}
		}
		return new Now((int) Math.round(cur.getDouble("temperature_2m")), cur.getInt("weather_code"),
				(int) Math.round(cur.optDouble("wind_speed_10m", 0)), place, hours);
	}

	// ---- hava durumu ekranı: ayrıntılı tahmin ----

	/** Saatlik: saat ("14:00"), sıcaklık, hava kodu, yağış olasılığı (%). */
	public record HourD(String time, int temp, int code, int pop) {
	}

	/** Günlük: tarih ("2026-11-14"), hava kodu, en yüksek / en düşük, yağış olasılığı (%). */
	public record Day(String date, int code, int max, int min, int pop) {
	}

	/** aqi: Avrupa hava kalitesi indeksi (Open-Meteo / CAMS), bilinmiyorsa -1. */
	public record Detail(String place, int temp, int feels, int humidity, int wind, int code, String sunrise, String sunset,
											 List<HourD> hours, List<Day> days, int aqi) {
		Detail withAqi(int a) {
			return new Detail(place, temp, feels, humidity, wind, code, sunrise, sunset, hours, days, a);
		}
	}

	/** Open-Meteo hava kalitesi yanıtı → Avrupa AQI (yoksa -1). */
	static int parseAqi(String json) throws Exception {
		JSONObject c = new JSONObject(json).optJSONObject("current");
		if ((c == null) || c.isNull("european_aqi")) return -1;
		double v = c.optDouble("european_aqi", -1);
		return (Double.isNaN(v) || (v < 0)) ? -1 : (int) Math.round(v);
	}

	/** Avrupa AQI bandı: 0-20 İyi, -40 Makul, -60 Orta, -80 Kötü, -100 Çok kötü, üstü Aşırı kötü. */
	public static String aqiText(int aqi) {
		if (aqi < 0) return "";
		if (aqi <= 20) return "İyi";
		if (aqi <= 40) return "Makul";
		if (aqi <= 60) return "Orta";
		if (aqi <= 80) return "Kötü";
		if (aqi <= 100) return "Çok kötü";
		return "Aşırı kötü";
	}

	/** Bant rengi (iyi yeşil … aşırı kötü mor). */
	public static int aqiColor(int aqi) {
		if (aqi <= 20) return 0xFF34D399;
		if (aqi <= 40) return 0xFFA3E635;
		if (aqi <= 60) return 0xFFFACC15;
		if (aqi <= 80) return 0xFFFB923C;
		if (aqi <= 100) return 0xFFF87171;
		return 0xFFC084FC;
	}

	private static Detail detailCached;
	private static long detailAt;

	/** Son alınan ayrıntılı tahmin (yoksa null); ağa gitmez. */
	@Nullable
	public static Detail detailNow() {
		return detailCached;
	}

	/** Ayrıntılı tahmin (15 dk saklanır): anlık, 24 saat, 7 gün. */
	public static FutureSupplier<Detail> detail(Context ctx, boolean force) {
		Context app = ctx.getApplicationContext();
		if (!force && (detailCached != null) && (System.currentTimeMillis() - detailAt < CACHE_MS))
			return Completed.completed(detailCached);
		Promise<Detail> p = new Promise<>();
		App.get().getExecutor().submit(() -> {
			try {
				double[] ll = location(app);
				String place = placeName(app, ll);
				String url = String.format(Locale.ROOT, "https://api.open-meteo.com/v1/forecast?latitude=%.3f&longitude=%.3f"
						+ "&current=temperature_2m,apparent_temperature,relative_humidity_2m,weather_code,wind_speed_10m"
						+ "&hourly=temperature_2m,weather_code,precipitation_probability&forecast_hours=24"
						+ "&daily=weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max,sunrise,sunset"
						+ "&forecast_days=7&timezone=auto", ll[0], ll[1]);
				Detail d = parseDetail(get(url), place);
				try { // hava kalitesi ayrı servis: alınamazsa tahmin yine gösterilir
					d = d.withAqi(fetchAqi(ll));
				} catch (Throwable ex) {
					Log.d("Hava kalitesi alınamadı: ", ex.getClass().getSimpleName());
				}
				detailCached = d;
				detailAt = System.currentTimeMillis();
				p.complete(d);
			} catch (Throwable ex) {
				Log.e(ex, "Ayrıntılı hava durumu alınamadı");
				if (detailCached != null) p.complete(detailCached);
				else p.completeExceptionally(ex);
			}
		});
		return p;
	}

	/**
	 * Saatlik listede konumun şimdiki saatinin ("2026-12-23T07:00") sırası; öncesi geçmiştir. Hepsi geçmişse (eski önbellek,
	 * sabit test verisi) 0: liste olduğu gibi gösterilir.
	 */
	static int firstCurrentHour(JSONArray times, int utcOffsetSec, long nowMs) {
		java.text.SimpleDateFormat f = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:00", Locale.ROOT);
		f.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));
		String cur = f.format(new java.util.Date(nowMs + utcOffsetSec * 1000L));
		for (int i = 0; i < times.length(); i++) {
			if (times.optString(i, "").compareTo(cur) >= 0) return i;
		}
		return 0;
	}

	static Detail parseDetail(String json, String place) throws Exception {
		JSONObject o = new JSONObject(json);
		JSONObject cur = o.getJSONObject("current");
		List<HourD> hours = new ArrayList<>();
		JSONObject h = o.optJSONObject("hourly");
		if (h != null) {
			JSONArray t = h.getJSONArray("time"), te = h.getJSONArray("temperature_2m"), wc = h.getJSONArray("weather_code");
			JSONArray pp = h.optJSONArray("precipitation_probability");
			// liste geçen saatten başlayabiliyor (araç ekranında 07:00'de ilk kutu 06:00): konumun saatine göre geçmiş saatler atılır
			int from = firstCurrentHour(t, o.optInt("utc_offset_seconds", 0), System.currentTimeMillis());
			for (int i = from; i < t.length(); i++) {
				String time = t.getString(i);
				int k = time.indexOf('T');
				hours.add(new HourD((k >= 0) ? time.substring(k + 1) : time, (int) Math.round(te.getDouble(i)), wc.getInt(i),
						(pp != null) ? pp.optInt(i, 0) : 0));
			}
		}
		List<Day> days = new ArrayList<>();
		String rise = "", set = "";
		JSONObject dl = o.optJSONObject("daily");
		if (dl != null) {
			JSONArray t = dl.getJSONArray("time"), wc = dl.getJSONArray("weather_code"), mx = dl.getJSONArray("temperature_2m_max"),
					mn = dl.getJSONArray("temperature_2m_min");
			JSONArray pp = dl.optJSONArray("precipitation_probability_max");
			for (int i = 0; i < t.length(); i++) {
				days.add(new Day(t.getString(i), wc.getInt(i), (int) Math.round(mx.getDouble(i)), (int) Math.round(mn.getDouble(i)),
						(pp != null) ? pp.optInt(i, 0) : 0));
			}
			JSONArray sr = dl.optJSONArray("sunrise"), ss = dl.optJSONArray("sunset");
			if ((sr != null) && (sr.length() > 0)) rise = hm(sr.getString(0));
			if ((ss != null) && (ss.length() > 0)) set = hm(ss.getString(0));
		}
		return new Detail(place, (int) Math.round(cur.getDouble("temperature_2m")),
				(int) Math.round(cur.optDouble("apparent_temperature", cur.getDouble("temperature_2m"))),
				cur.optInt("relative_humidity_2m", 0), (int) Math.round(cur.optDouble("wind_speed_10m", 0)), cur.getInt("weather_code"),
				rise, set, hours, days, -1);
	}

	private static String hm(String iso) {
		int k = iso.indexOf('T');
		return (k >= 0) ? iso.substring(k + 1) : iso;
	}

	/** WMO hava kodu → Türkçe kısa açıklama. */
	public static String text(int code) {
		if (code == 0) return "Açık";
		if (code <= 2) return "Parçalı bulutlu";
		if (code == 3) return "Kapalı";
		if (code <= 48) return "Sisli";
		if (code <= 57) return "Çisenti";
		if (code <= 67) return "Yağmurlu";
		if (code <= 77) return "Karlı";
		if (code <= 82) return "Sağanak";
		if (code <= 86) return "Kar sağanağı";
		return "Gök gürültülü";
	}

	/**
	 * Şu anki hava simgesi: gece açık / az bulutluda güneş yerine ay (gece 02:27'de "☀️ Açık" görünüyordu).
	 * Konum bilinmiyorsa gündüz simgesi.
	 */
	/** Şu an (konumda, yoksa havanın alındığı yerde) gece mi; yer bilinmiyorsa saate göre. */
	public static boolean nightNow() {
		if (nightForTest != null) return nightForTest;
		double la = YoldaRadar.lat, lo = YoldaRadar.lon;
		double[] wl = cachedLl;
		if ((Double.isNaN(la) || Double.isNaN(lo)) && (wl != null) && (wl.length >= 2)) {
			la = wl[0];
			lo = wl[1];
		}
		if (!Double.isNaN(la) && !Double.isNaN(lo)) return isNight(System.currentTimeMillis(), la, lo);
		int h = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY);
		return (h < 7) || (h >= 19);
	}

	public static String emojiNow(int code) {
		double la = YoldaRadar.lat, lo = YoldaRadar.lon;
		double[] wl = cachedLl; // konum henüz yoksa havanın alındığı yer (açılışta ☀️ kalmasın)
		if ((Double.isNaN(la) || Double.isNaN(lo)) && (wl != null) && (wl.length >= 2)) {
			la = wl[0];
			lo = wl[1];
		}
		if ((code <= 2) && !Double.isNaN(la) && !Double.isNaN(lo) && isNight(System.currentTimeMillis(), la, lo))
			return (code <= 1) ? "🌙" : "☁️";
		return emoji(code);
	}

	/**
	 * Saatlik tahmin simgesi: saat ("21:00") gün doğumundan önce ya da batımından sonraysa açık / az bulutluda ay.
	 * Doğuş/batış bilinmiyorsa gündüz simgesi. Gece yarısını aşan saatler bugünün doğuş/batışıyla yaklaşık değerlendirilir.
	 */
	public static String emojiAt(int code, String time, String rise, String set) {
		if ((code <= 2) && isHm(time) && isHm(rise) && isHm(set) && ((time.compareTo(rise) < 0) || (time.compareTo(set) >= 0)))
			return (code <= 1) ? "🌙" : "☁️";
		return emoji(code);
	}

	/** Günün o saatinde güneş batmış mı (saatler "HH:mm"; bilinmiyorsa gündüz). */
	public static boolean nightAt(String time, String rise, String set) {
		return isHm(time) && isHm(rise) && isHm(set) && ((time.compareTo(rise) < 0) || (time.compareTo(set) >= 0));
	}

	private static boolean isHm(String s) {
		return (s != null) && (s.length() >= 5) && Character.isDigit(s.charAt(0)) && Character.isDigit(s.charAt(1)) && (s.charAt(2) == ':')
				&& Character.isDigit(s.charAt(3)) && Character.isDigit(s.charAt(4));
	}

	/** Güneş ufkun altında mı (yaklaşık güneş yüksekliği, -0,833° kırılma payıyla). */
	static boolean isNight(long utcMs, double lat, double lon) {
		double d = utcMs / 86_400_000.0 + 2440587.5 - 2451545.0; // J2000'den bu yana gün
		double g = Math.toRadians((357.529 + 0.98560028 * d) % 360);
		double q = (280.459 + 0.98564736 * d) % 360;
		double l = Math.toRadians(q + 1.915 * Math.sin(g) + 0.020 * Math.sin(2 * g));
		double e = Math.toRadians(23.439 - 0.00000036 * d);
		double ra = Math.atan2(Math.cos(e) * Math.sin(l), Math.cos(l));
		double dec = Math.asin(Math.sin(e) * Math.sin(l));
		double gmst = (18.697374558 + 24.06570982441908 * d) % 24;
		double ha = Math.toRadians(gmst * 15 + lon) - ra;
		double p = Math.toRadians(lat);
		double alt = Math.asin(Math.sin(p) * Math.sin(dec) + Math.cos(p) * Math.cos(dec) * Math.cos(ha));
		return Math.toDegrees(alt) < -0.833;
	}

	public static String emoji(int code) {
		if (code == 0) return "☀️";
		if (code <= 2) return "⛅";
		if (code == 3) return "☁️";
		if (code <= 48) return "🌫️";
		if (code <= 67) return "🌧️";
		if (code <= 77) return "❄️";
		if (code <= 82) return "🌦️";
		if (code <= 86) return "🌨️";
		return "⛈️";
	}

	private static String serialize(Now n) {
		StringBuilder b = new StringBuilder();
		b.append(n.temp()).append(';').append(n.code()).append(';').append(n.wind()).append(';').append(n.place().replace(";", " "));
		for (Hour h : n.hours()) b.append(';').append(h.time()).append(',').append(h.temp()).append(',').append(h.code());
		return b.toString();
	}

	@Nullable
	private static Now deserialize(@Nullable String s) {
		if (s == null) return null;
		try {
			String[] f = s.split(";");
			List<Hour> hs = new ArrayList<>();
			for (int i = 4; i < f.length; i++) {
				String[] x = f[i].split(",");
				hs.add(new Hour(x[0], Integer.parseInt(x[1]), Integer.parseInt(x[2])));
			}
			return new Now(Integer.parseInt(f[0]), Integer.parseInt(f[1]), Integer.parseInt(f[2]), f[3], hs);
		} catch (Exception ex) {
			return null;
		}
	}

	private static SharedPreferences prefs(Context ctx) {
		return ctx.getSharedPreferences(YoldaStyle.PREFS, Context.MODE_PRIVATE);
	}
}
