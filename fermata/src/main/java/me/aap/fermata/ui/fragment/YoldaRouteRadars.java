package me.aap.fermata.ui.fragment;

import android.content.Context;
import android.location.Address;
import android.location.Geocoder;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.HttpCookie;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import me.aap.fermata.ui.fragment.YoldaRadarCore.Cam;
import me.aap.utils.app.App;

/**
 * Rotadaki resmi radarlar (İçişleri Bakanlığı "İller Arası Radar ve Kontrol Noktası" sayfasının kullandığı
 * servis): hedef girilince bulunduğun ilçe → hedef ilçe için bir kez, telefonun kendisinden, sayfayı açmışsın
 * gibi istenir; 30 dakikada bir yenilenir. Dönen radarlar ve hız koridorlarının başlangıç / bitiş noktaları
 * uyarılara eklenir. Hedef yoksa ya da servis yanıt vermezse OpenStreetMap listesi kullanılır (uyarı kesilmez).
 */
public final class YoldaRouteRadars {
	private static final String BASE = "https://www.icisleri.gov.tr";
	private static final String PAGE = BASE + "/iller-arasi-radar-ve-kontrol-noktasi-uygulama-sayilari";
	private static final String API = BASE + "/ISAYWebPart/PolGenControlPointV2/";
	private static final long REFRESH = 30 * 60_000L, ROUTE_TTL = 8 * 3600_000L;
	private static final ExecutorService NET = Executors.newSingleThreadExecutor();

	/** Rotanın resmi radarları (OpenStreetMap listesine eklenir). */
	public static volatile List<Cam> cams = new ArrayList<>();
	/** Durum: "İstanbul Kadıköy → Ankara Çankaya · 34 radar, 5 hız koridoru (14:20)" ya da hata; yoksa null. */
	@Nullable
	public static volatile String status;
	public static volatile long fetchedAt;
	/** Son hata (Radar ekranında gösterilir). */
	@Nullable
	public static volatile String lastError;
	private static volatile double destLat = Double.NaN, destLon = Double.NaN;
	private static volatile long routeAt;
	private static volatile boolean busy;

	// ---- radar kaynağı: değişince sesli söylenir (haritadayken de) ----

	/** Uyarılarda kullanılan radar kaynağı. */
	public enum Source {OSM, OFFICIAL}

	/** Şu anki kaynak (bakanlığın rota listesi yüklüyse OFFICIAL). */
	public static volatile Source source = Source.OSM;
	/** Bu hedef için "alınamadı" söylendi mi (aynı hedefte tekrar tekrar söylenmesin). */
	private static volatile boolean failSaid;
	@Nullable
	private static volatile Context appCtx;

	/** Kaynak değişince söylenecek cümle; söylenecek bir şey yoksa null. */
	@Nullable
	static String announceText(Source from, Source to, int radars, int corridors, @Nullable String why) {
		if (to == Source.OFFICIAL) {
			if ((radars <= 0) && (corridors <= 0)) return "Bakanlığın listesinde bu yolda radar yok. Haritadaki radarlar uyarmaya devam ediyor"; // liste boş, OpenStreetMap radarları sürüyor
			return "Radar kaynağı İçişleri Bakanlığı. Rotada " + ((radars > 0) ? (radars + " radar") : "")
					+ ((corridors > 0) ? (((radars > 0) ? " ve " : "") + corridors + " ortalama hız koridoru") : "") + " var";
		}
		if (from == Source.OFFICIAL) {
			return ((why != null) && why.startsWith("Hedefe varıldı")) ? "Hedefe varıldı. Radar kaynağı OpenStreetMap"
					: "Radar kaynağı OpenStreetMap'e döndü";
		}
		return null;
	}

	/** Kaynak değiştiyse sesli ve yazılı bildir (radar sesli uyarısı açıksa). */
	private static void announce(Source to, int radars, int corridors, @Nullable String why) {
		Source from = source;
		source = to;
		String text = announceText(from, to, radars, corridors, why);
		say(text);
	}

	private static void say(@Nullable String text) {
		Context c = appCtx;
		if ((text == null) || (c == null)) return;
		YoldaLog.add("Radar kaynağı: " + text);
		if (!YoldaRadar.isEnabled(c)) return;
		me.aap.utils.app.App.get().getHandler().post(() -> {
			me.aap.fermata.ui.view.YoldaStyle.toast(c, text);
			if (YoldaRadar.voice(c)) YoldaSpeak.sayAlways(c, text);
		});
	}

	private YoldaRouteRadars() {
	}

	/** Rota sonucu (ayrıştırılmış). */
	public record Route(String from, String to, int radarCount, int controlCount, int corridorCount, List<Cam> cams) {
	}

	// ---- giriş: hedef belli oldu ----

	/** Navigasyon hedefi girildi (adres ya da "lat,lon"): rotanın resmi radarlarını al. */
	public static void onDestination(Context ctx, @Nullable String dest) {
		if ((dest == null) || dest.trim().isEmpty() || NavFragment.isKind(dest.trim())) return;
		Context app = ctx.getApplicationContext();
		if (!YoldaRadar.isEnabled(app) || !YoldaRadar.feature(app, "official")) return;
		appCtx = app;
		failSaid = false;
		int g = GEN.incrementAndGet();
		NET.submit(() -> {
			if (g != GEN.get()) return;
			double[] to = parseLatLon(dest);
			if (to == null) to = geocodeNear(app, dest);
			if (g != GEN.get()) return; // bu arada iptal edildi ya da başka yere gidiliyor
			if (to == null) {
				status = "Hedefin konumu bulunamadı; OpenStreetMap radarları kullanılıyor";
				YoldaLog.add("Resmi radarlar: hedef bulunamadı (" + dest + ")");
				say("Hedefin konumu bulunamadı. Radar kaynağı OpenStreetMap");
				return;
			}
			if (!cams.isEmpty() && !(YoldaRadarCore.dist(destLat, destLon, to[0], to[1]) < 1000)) { // eski yolun radarları kalmasın
				cams = new ArrayList<>();
				YoldaRadar.routeChanged();
			}
			destLat = to[0];
			destLon = to[1];
			routeAt = System.currentTimeMillis();
			refresh(app);
		});
	}

	/** Konum geldikçe: 30 dk'da bir yenile; hedefe varınca (300 m) ya da 8 saat sonra rotayı bırak. */
	static void onLocation(Context ctx, double la, double lo) {
		if (Double.isNaN(destLat) || busy) return;
		long now = System.currentTimeMillis();
		if ((now - routeAt > ROUTE_TTL) || (YoldaRadarCore.dist(la, lo, destLat, destLon) < 300)) {
			clear("Hedefe varıldı; OpenStreetMap radarları kullanılıyor");
			return;
		}
		if (now - fetchedAt > REFRESH) NET.submit(() -> refresh(ctx.getApplicationContext()));
	}

	/** Her yeni hedefte ve iptalde artar: yolda kalan eski sorgunun sonucu yazılmasın, söylenmesin. */
	private static final java.util.concurrent.atomic.AtomicInteger GEN = new java.util.concurrent.atomic.AtomicInteger();

	public static void clear(@Nullable String why) {
		GEN.incrementAndGet();
		destLat = destLon = Double.NaN;
		cams = new ArrayList<>();
		status = why;
		YoldaRadar.routeChanged();
		if (source == Source.OFFICIAL) announce(Source.OSM, 0, 0, why);
	}

	public static boolean active() {
		return !Double.isNaN(destLat) && !cams.isEmpty();
	}

	// ---- servis ----

	private static void refresh(Context app) {
		if (busy) return;
		busy = true;
		int g = GEN.get();
		double toLat = destLat, toLon = destLon;
		try {
			if (Double.isNaN(toLat)) return;
			double la = YoldaRadar.lat, lo = YoldaRadar.lon;
			if (Double.isNaN(la)) {
				double[] last = YoldaRadar.lastKnown(app);
				if (last == null) throw new IllegalStateException("konum yok");
				la = last[0];
				lo = last[1];
			}
			CookieManager jar = new CookieManager(null, CookiePolicy.ACCEPT_ALL);
			http(jar, "GET", PAGE, null); // sayfayı aç (oturum çerezi)
			JSONArray cities = new JSONArray(http(jar, "GET", API + "GetCities", null));
			int[] from = district(app, jar, cities, la, lo);
			int[] to = district(app, jar, cities, toLat, toLon);
			if ((from == null) || (to == null)) throw new IllegalStateException("ilçe bulunamadı");
			String body = "fromLatitude=" + enc(from[1] / 1e6) + "&fromLongitude=" + enc(from[2] / 1e6)
					+ "&toLatitude=" + enc(to[1] / 1e6) + "&toLongitude=" + enc(to[2] / 1e6)
					+ "&fromDistrictId=" + from[0] + "&toDistrictId=" + to[0];
			Route r = parse(new JSONObject(http(jar, "POST", API + "CreateRoute", body)));
			if (g != GEN.get()) return; // yolculuk iptal edildi
			cams = r.cams();
			fetchedAt = System.currentTimeMillis();
			int corr = 0;
			for (Cam c : r.cams()) if (c.kind() == 'a') corr++;
			status = r.from() + " → " + r.to() + " · " + (r.cams().size() - corr) + " radar, " + (corr / 2) + " hız koridoru ("
					+ new java.text.SimpleDateFormat("HH:mm", new Locale("tr")).format(new java.util.Date()) + ")";
			YoldaLog.add("Resmi radarlar: " + status + " · " + lastParse);
			YoldaRadar.routeChanged();
			if (source != Source.OFFICIAL) announce(Source.OFFICIAL, r.cams().size() - corr, corr / 2, null);
			failSaid = false;
		} catch (Throwable ex) {
			if (g != GEN.get()) return;
			YoldaLog.add("Resmi radarlar alınamadı: " + ex.getMessage());
			lastError = ex.getMessage();
			if (cams.isEmpty()) {
				status = "Resmi radarlar alınamadı (" + ex.getMessage() + "); OpenStreetMap radarları kullanılıyor";
				if (!failSaid) { // bu hedefte bir kez
					failSaid = true;
					say("Bakanlığın radar listesi alınamadı. Radar kaynağı OpenStreetMap");
				}
			}
			fetchedAt = System.currentTimeMillis() - REFRESH + 5 * 60_000L; // 5 dk sonra yeniden dene
		} finally {
			busy = false;
		}
	}

	/**
	 * Konuma en yakın ilçe: {id, lat×1e6, lon×1e6}. İl önce konumun il adından (telefonun adres servisi); ad
	 * bulunamazsa ya da listedekiyle eşleşmezse (ör. "Istanbul Province", adres servisi olmayan araç ünitesi) il
	 * merkezlerine uzaklıktan en yakın üç il denenir.
	 */
	@Nullable
	private static int[] district(Context app, CookieManager jar, JSONArray cities, double la, double lo) throws Exception {
		List<Integer> tryCities = citiesFor(cities, adminArea(app, la, lo), la, lo);
		if (tryCities.isEmpty()) throw new IllegalStateException("il listesi boş ya da eşleşmedi (" + cities.length() + " il)");
		int[] best = null;
		double bd = Double.MAX_VALUE;
		for (int cityId : tryCities) {
			JSONArray ds = new JSONArray(http(jar, "GET", API + "GetDistricts?cityId=" + cityId, null));
			for (int i = 0; i < ds.length(); i++) {
				JSONObject d = ds.getJSONObject(i);
				double dla = d.optDouble("Latitude", Double.NaN), dlo = d.optDouble("Longitude", Double.NaN);
				if (Double.isNaN(dla) || Double.isNaN(dlo)) continue;
				double dist = YoldaRadarCore.dist(la, lo, dla, dlo);
				if (dist < bd) {
					bd = dist;
					best = new int[]{d.getInt("Id"), (int) Math.round(dla * 1e6), (int) Math.round(dlo * 1e6)};
				}
			}
		}
		return best;
	}

	/** Denenecek iller: adla eşleşen; yoksa il merkezine en yakın üç il (servisin il listesindeki adla). */
	static List<Integer> citiesFor(JSONArray cities, @Nullable String il, double la, double lo) throws Exception {
		List<Integer> out = new ArrayList<>();
		String fi = (il != null) ? fold(il) : "";
		if (!fi.isEmpty()) {
			for (int i = 0; i < cities.length(); i++) {
				JSONObject c = cities.getJSONObject(i);
				String n = fold(c.optString("Name"));
				if (!n.isEmpty() && (n.equals(fi) || fi.startsWith(n) || n.startsWith(fi))) out.add(c.getInt("Id"));
			}
			if (!out.isEmpty()) return out;
		}
		// en yakın üç il merkezi (sınıra yakın konumda ilçe komşu ilde olabilir)
		String[] near = new String[3];
		double[] nd = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE};
		for (int k = 0; k < IL.length; k += 3) {
			double d = YoldaRadarCore.dist(la, lo, (double) IL[k + 1], (double) IL[k + 2]);
			String nm = (String) IL[k];
			for (int j = 0; j < 3; j++) {
				if (d < nd[j]) {
					for (int m = 2; m > j; m--) {
						nd[m] = nd[m - 1];
						near[m] = near[m - 1];
					}
					nd[j] = d;
					near[j] = nm;
					break;
				}
			}
		}
		for (String nm : near) {
			if (nm == null) continue;
			String f = fold(nm);
			for (int i = 0; i < cities.length(); i++) {
				JSONObject c = cities.getJSONObject(i);
				if (fold(c.optString("Name")).equals(f)) out.add(c.getInt("Id"));
			}
		}
		return out;
	}

	/** 81 il merkezi (yaklaşık): ad, enlem, boylam. */
	private static final Object[] IL = {
			"Adana", 37.00, 35.32, "Adıyaman", 37.76, 38.28, "Afyonkarahisar", 38.76, 30.54, "Ağrı", 39.72, 43.05,
			"Amasya", 40.65, 35.83, "Ankara", 39.93, 32.86, "Antalya", 36.89, 30.71, "Artvin", 41.18, 41.82,
			"Aydın", 37.85, 27.85, "Balıkesir", 39.65, 27.88, "Bilecik", 40.14, 29.98, "Bingöl", 38.88, 40.50,
			"Bitlis", 38.40, 42.11, "Bolu", 40.74, 31.61, "Burdur", 37.72, 30.29, "Bursa", 40.19, 29.06,
			"Çanakkale", 40.15, 26.41, "Çankırı", 40.60, 33.62, "Çorum", 40.55, 34.95, "Denizli", 37.78, 29.09,
			"Diyarbakır", 37.91, 40.24, "Edirne", 41.68, 26.56, "Elazığ", 38.68, 39.22, "Erzincan", 39.75, 39.49,
			"Erzurum", 39.90, 41.27, "Eskişehir", 39.78, 30.52, "Gaziantep", 37.07, 37.38, "Giresun", 40.91, 38.39,
			"Gümüşhane", 40.46, 39.48, "Hakkari", 37.58, 43.74, "Hatay", 36.20, 36.16, "Isparta", 37.76, 30.55,
			"Mersin", 36.81, 34.64, "İstanbul", 41.01, 28.98, "İzmir", 38.42, 27.14, "Kars", 40.60, 43.10,
			"Kastamonu", 41.38, 33.78, "Kayseri", 38.73, 35.48, "Kırklareli", 41.73, 27.22, "Kırşehir", 39.15, 34.16,
			"Kocaeli", 40.77, 29.92, "Konya", 37.87, 32.48, "Kütahya", 39.42, 29.98, "Malatya", 38.36, 38.31,
			"Manisa", 38.61, 27.43, "Kahramanmaraş", 37.58, 36.94, "Mardin", 37.31, 40.74, "Muğla", 37.22, 28.36,
			"Muş", 38.74, 41.49, "Nevşehir", 38.62, 34.71, "Niğde", 37.97, 34.68, "Ordu", 40.98, 37.88,
			"Rize", 41.03, 40.52, "Sakarya", 40.76, 30.40, "Samsun", 41.29, 36.33, "Siirt", 37.93, 41.94,
			"Sinop", 42.03, 35.15, "Sivas", 39.75, 37.02, "Tekirdağ", 40.98, 27.51, "Tokat", 40.31, 36.55,
			"Trabzon", 41.00, 39.72, "Tunceli", 39.11, 39.55, "Şanlıurfa", 37.17, 38.79, "Uşak", 38.68, 29.41,
			"Van", 38.49, 43.38, "Yozgat", 39.82, 34.81, "Zonguldak", 41.45, 31.79, "Aksaray", 38.37, 34.03,
			"Bayburt", 40.26, 40.23, "Karaman", 37.18, 33.22, "Kırıkkale", 39.85, 33.51, "Batman", 37.89, 41.13,
			"Şırnak", 37.52, 42.46, "Bartın", 41.64, 32.34, "Ardahan", 41.11, 42.70, "Iğdır", 39.92, 44.05,
			"Yalova", 40.65, 29.27, "Karabük", 41.20, 32.62, "Kilis", 36.72, 37.12, "Osmaniye", 37.07, 36.25,
			"Düzce", 40.84, 31.16};

	/**
	 * CreateRoute yanıtı → radarlar ve hız koridorları (sayfa gibi yalnız etkin olanlar: radar activity 3 ve owner 2,
	 * koridor activity 3). Koridorun başlangıcı ve bitişi "ortalama hız" noktası olarak eklenir.
	 */
	public static Route parse(JSONObject res) throws Exception {
		if (!res.optBoolean("success", true) || !res.has("data") || res.isNull("data"))
			throw new IllegalStateException(res.optString("message", "veri yok"));
		JSONObject d = res.getJSONObject("data");
		List<Cam> l = new ArrayList<>();
		JSONArray rs = d.optJSONArray("Radars");
		lastParse = summary(d, rs);
		if (rs != null) {
			for (int i = 0; i < rs.length(); i++) {
				JSONObject r = rs.getJSONObject(i);
				if ((r.optInt("activity") != 3) || (r.optInt("owner") != 2)) continue;
				double y = r.optDouble("y", Double.NaN), x = r.optDouble("x", Double.NaN);
				if (Double.isNaN(x) || Double.isNaN(y)) continue;
				l.add(new Cam(id('r', y, x), y, x, 0, -1, 'r'));
			}
		}
		JSONArray ts = d.optJSONArray("SpeedTunnels");
		if (ts != null) {
			for (int i = 0; i < ts.length(); i++) {
				JSONObject t = ts.getJSONObject(i);
				if (t.optInt("activity") != 3) continue;
				double sy = t.optDouble("startLatY", Double.NaN), sx = t.optDouble("startLonX", Double.NaN);
				double ey = t.optDouble("endLatY", Double.NaN), ex = t.optDouble("endLonX", Double.NaN);
				if (Double.isNaN(sy) || Double.isNaN(sx) || Double.isNaN(ey) || Double.isNaN(ex)) continue;
				l.add(new Cam(id('a', sy, sx), sy, sx, 0, -1, 'a'));
				l.add(new Cam(id('a', ey, ex), ey, ex, 0, -1, 'a'));
			}
		}
		return new Route(d.optString("FromDistrict"), d.optString("ToDistrict"), d.optInt("RadarCount"),
				d.optInt("ControlPointCount"), d.optInt("CorridorCount"), l);
	}

	/** Son yanıtın tanısı (günlüğe): sunucunun sayısı, listedeki radarlar, etkinlik / birim dağılımı. */
	@Nullable
	static volatile String lastParse;

	/**
	 * "sunucu 12 radar · listede 15 (etkin 12) · birim 2:10 1:5": süzgecin neyi elediği görülsün (araçta hep
	 * "0 radar" geliyordu, 13 Ara; nedeni yanıtın kendisinden okunur).
	 */
	static String summary(JSONObject d, @Nullable JSONArray rs) {
		java.util.TreeMap<String, Integer> owners = new java.util.TreeMap<>(), acts = new java.util.TreeMap<>();
		int n = (rs != null) ? rs.length() : 0;
		for (int i = 0; i < n; i++) {
			JSONObject r = rs.optJSONObject(i);
			if (r == null) continue;
			owners.merge(r.optString("owner", "?"), 1, Integer::sum);
			acts.merge(r.optString("activity", "?"), 1, Integer::sum);
		}
		StringBuilder b = new StringBuilder("sunucu ").append(d.optInt("RadarCount", -1)).append(" radar, ")
				.append(d.optInt("CorridorCount", -1)).append(" koridor · listede ").append(n);
		if (n > 0) {
			b.append(" · etkinlik");
			for (java.util.Map.Entry<String, Integer> e : acts.entrySet()) b.append(' ').append(e.getKey()).append(':').append(e.getValue());
			b.append(" · birim");
			for (java.util.Map.Entry<String, Integer> e : owners.entrySet()) b.append(' ').append(e.getKey()).append(':').append(e.getValue());
		}
		if (n == 0) {
			java.util.Iterator<String> k = d.keys();
			StringBuilder ks = new StringBuilder();
			while (k.hasNext()) ks.append((ks.length() > 0) ? "," : "").append(k.next());
			b.append(" · alanlar ").append(ks);
		}
		return b.toString();
	}

	/** Kararlı kimlik (OSM kimlikleriyle çakışmasın: negatif, 2^40 üstü). */
	static long id(char kind, double la, double lo) {
		long a = Math.round(la * 1e5), b = Math.round(lo * 1e5);
		return -((1L << 41) + Math.abs((a * 1_000_003L + b) * 31 + kind) % (1L << 40));
	}

	@Nullable
	static double[] parseLatLon(String s) {
		java.util.regex.Matcher m = java.util.regex.Pattern.compile("^\\s*(-?\\d{1,2}\\.\\d+)\\s*,\\s*(-?\\d{1,3}\\.\\d+)\\s*$").matcher(s);
		return m.matches() ? new double[]{Double.parseDouble(m.group(1)), Double.parseDouble(m.group(2))} : null;
	}

	static String fold(String s) {
		String t = s.replace('İ', 'i').replace('I', 'ı').toLowerCase(new Locale("tr")).replace('ı', 'i');
		return Normalizer.normalize(t, Normalizer.Form.NFD).replaceAll("\\p{Mn}+", "").replaceAll("[^a-z]", "");
	}

	/**
	 * Hedefi bulunduğun yere yakın ara: Maps'in verdiği hedef çoğu zaman bir yer adı ("etli kuzu kelle söğüş");
	 * konumsuz aranınca başka ilde aynı adlı bir yer çıkıyordu (Ankara'da giderken rota Kayseri Felahiye'ye
	 * çözülüp "0 radar" ve yanlış rota havası geliyordu, 13 Ara). Sıra: telefonun adres servisi çevrede (~110 km),
	 * Photon (konuma yakın olan önce), sonra konumsuz arama.
	 */
	@Nullable
	static double[] geocodeNear(Context app, String q) {
		double[] known = YoldaPlaces.known(app, q);
		if (known != null) return known;
		double la = YoldaRadar.lat, lo = YoldaRadar.lon;
		if (Double.isNaN(la)) {
			double[] last = YoldaRadar.lastKnown(app);
			if (last != null) {
				la = last[0];
				lo = last[1];
			}
		}
		if (!Double.isNaN(la)) {
			double[] r = geocodeBox(app, q, la, lo, 1.0);
			if (r != null) return r;
			try {
				r = YoldaNearby.geocode(q, la, lo);
				if ((r != null) && (YoldaRadarCore.dist(la, lo, r[0], r[1]) < 150_000)) return r;
			} catch (Throwable ignore) {
			}
		}
		return geocode(app, q);
	}

	@Nullable
	@SuppressWarnings("deprecation")
	private static double[] geocodeBox(Context app, String q, double la, double lo, double deg) {
		try {
			List<Address> l = new Geocoder(app, new Locale("tr", "TR")).getFromLocationName(q, 1, la - deg, lo - deg, la + deg, lo + deg);
			if ((l != null) && !l.isEmpty()) return new double[]{l.get(0).getLatitude(), l.get(0).getLongitude()};
		} catch (Throwable ignore) {
		}
		return null;
	}

	@Nullable
	@SuppressWarnings("deprecation")
	static double[] geocode(Context app, String q) {
		try {
			List<Address> l = new Geocoder(app, new Locale("tr", "TR")).getFromLocationName(q + ", Türkiye", 1);
			if ((l != null) && !l.isEmpty()) return new double[]{l.get(0).getLatitude(), l.get(0).getLongitude()};
		} catch (Throwable ignore) {
		}
		return null;
	}

	@Nullable
	@SuppressWarnings("deprecation")
	private static String adminArea(Context app, double la, double lo) {
		try {
			List<Address> l = new Geocoder(app, new Locale("tr", "TR")).getFromLocation(la, lo, 1);
			if ((l != null) && !l.isEmpty()) return l.get(0).getAdminArea();
		} catch (Throwable ignore) {
		}
		return null;
	}

	private static String enc(double v) {
		return String.format(Locale.ROOT, "%.6f", v);
	}

	/** Tarayıcı gibi istek: oturum çerezi, sayfanın gönderdiği başlıklar. */
	private static String http(CookieManager jar, String method, String url, @Nullable String form) throws Exception {
		HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
		c.setConnectTimeout(10_000);
		c.setReadTimeout(20_000);
		c.setRequestMethod(method);
		c.setInstanceFollowRedirects(true);
		c.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14) Yolda/2");
		c.setRequestProperty("Accept", url.equals(PAGE) ? "text/html" : "application/json, text/javascript, */*; q=0.01");
		if (!url.equals(PAGE)) {
			c.setRequestProperty("X-Requested-With", "XMLHttpRequest");
			c.setRequestProperty("Referer", PAGE);
		}
		List<HttpCookie> ck = jar.getCookieStore().get(URI.create(BASE));
		if (!ck.isEmpty()) {
			StringBuilder b = new StringBuilder();
			for (HttpCookie h : ck) b.append((b.length() > 0) ? "; " : "").append(h.getName()).append('=').append(h.getValue());
			c.setRequestProperty("Cookie", b.toString());
		}
		if (form != null) {
			byte[] data = form.getBytes(StandardCharsets.UTF_8);
			c.setDoOutput(true);
			c.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
			c.setFixedLengthStreamingMode(data.length);
			try (OutputStream o = c.getOutputStream()) {
				o.write(data);
			}
		}
		int code = c.getResponseCode();
		java.util.Map<String, List<String>> hdr = c.getHeaderFields();
		jar.put(URI.create(BASE), hdr);
		if (code != 200) throw new IllegalStateException(url.substring(url.lastIndexOf('/') + 1) + ": HTTP " + code);
		try (InputStream in = c.getInputStream(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
			byte[] buf = new byte[16384];
			for (int n; (n = in.read(buf)) > 0; ) out.write(buf, 0, n);
			return out.toString(StandardCharsets.UTF_8.name());
		} finally {
			c.disconnect();
		}
	}
}
