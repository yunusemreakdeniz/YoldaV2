package me.aap.fermata.ui.fragment;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Navigasyon aramasında yazdıkça yer önerileri: OpenStreetMap tabanlı Photon (komoot) arama servisi, anahtar
 * gerektirmez; bulunduğun yere yakın sonuçlar öne gelir. Son gidilenler ve kayıtlı yerler ağsız, anında eşleşir.
 */
public final class YoldaPlaceSuggest {
	private static final String API = "https://photon.komoot.io/api/";

	/** Bir öneri: başlık (yer adı), alt satır (sokak, ilçe, il), gidilecek metin, uzaklık (m, bilinmiyorsa -1). */
	public record Suggestion(String title, String sub, String dest, int meters, double lat, double lon) {
		public Suggestion(String title, String sub, String dest, int meters) {
			this(title, sub, dest, meters, Double.NaN, Double.NaN);
		}
	}

	private YoldaPlaceSuggest() {
	}

	/** Ağdan öneriler (arka planda çağır). */
	/** Türkiye kutusu (boylam / enlem): içindeyken ya da konum bilinmiyorsa arama bununla sınırlanır. */
	static final double[] TR_BOX = {25.6, 35.7, 44.9, 42.2};

	static boolean inTurkey(double lat, double lon) {
		return !Double.isNaN(lat) && (lon >= TR_BOX[0]) && (lon <= TR_BOX[2]) && (lat >= TR_BOX[1]) && (lat <= TR_BOX[3]);
	}

	/** İstek adresi: yakına ağırlık (konum + yakınlaştırma), Türkiye'deyken ülke kutusu. */
	static String url(String q, double lat, double lon) throws Exception {
		StringBuilder u = new StringBuilder(API).append("?q=").append(URLEncoder.encode(q, "UTF-8")).append("&limit=10");
		boolean known = !Double.isNaN(lat) && !Double.isNaN(lon);
		if (known) u.append(String.format(Locale.ROOT, "&lat=%.4f&lon=%.4f&zoom=12&location_bias_scale=0.3", lat, lon));
		if (!known || inTurkey(lat, lon))
			u.append(String.format(Locale.ROOT, "&bbox=%.1f,%.1f,%.1f,%.1f", TR_BOX[0], TR_BOX[1], TR_BOX[2], TR_BOX[3]));
		return u.toString();
	}

	/** Yakın olanlar (50 km içi) öne; kendi aralarında servisin sırası korunur. */
	static List<Suggestion> nearFirst(List<Suggestion> l) {
		List<Suggestion> near = new ArrayList<>(), far = new ArrayList<>();
		for (Suggestion s : l) ((s.meters() >= 0) && (s.meters() <= 50_000) ? near : far).add(s);
		near.addAll(far);
		return near;
	}

	/** Photon bağlantı kuramazsa (zaman aşımı, ulaşılamıyor) 10 dk doğrudan yedeğe geçilir: her tuşta 6-8 sn beklenmesin.
	 * (24 Ara: photon.komoot.io Türkiye'den bağlantı zaman aşımına düşüyordu.) */
	private static volatile long downUntil;

	static boolean photonDown() {
		return System.currentTimeMillis() < downUntil;
	}

	static boolean isConnectFailure(Throwable ex) {
		return (ex instanceof java.net.SocketTimeoutException) || (ex instanceof java.net.ConnectException)
				|| (ex instanceof java.net.UnknownHostException) || (ex instanceof java.net.NoRouteToHostException)
				|| (ex instanceof javax.net.ssl.SSLException);
	}

	/** Photon isteği (uygulama kimliğiyle); bağlantı kurulamazsa bir süre "kapalı" sayılır. */
	static String photonGet(String url, int connectMs, int readMs) throws Exception {
		if (photonDown()) throw new java.io.IOException("Photon şu an ulaşılamıyor");
		HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
		c.setConnectTimeout(connectMs);
		c.setReadTimeout(readMs);
		c.setRequestProperty("User-Agent", YoldaInfo.APP_UA);
		try (InputStream in = c.getInputStream(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
			byte[] b = new byte[8192];
			for (int n; (n = in.read(b)) > 0; ) out.write(b, 0, n);
			return out.toString(StandardCharsets.UTF_8.name());
		} catch (Exception ex) {
			if (isConnectFailure(ex)) {
				downUntil = System.currentTimeMillis() + 10 * 60_000L;
				me.aap.fermata.ui.fragment.YoldaLog.add("Photon ulaşılamıyor (" + ex.getClass().getSimpleName() + "): 10 dk telefonun adres araması kullanılacak");
			}
			throw ex;
		} finally {
			c.disconnect();
		}
	}

	/** Yedek: Android adres aramasıyla yer adı → koordinat (bulunduğun yerin ±1° çevresi önce, sonra Türkiye). */
	@Nullable
	@SuppressWarnings("deprecation")
	static double[] geocoderCoord(android.content.Context ctx, String q, double la, double lo) {
		try {
			if (!android.location.Geocoder.isPresent()) return null;
			android.location.Geocoder g = new android.location.Geocoder(ctx, new Locale("tr", "TR"));
			List<android.location.Address> l = null;
			if (!Double.isNaN(la)) l = g.getFromLocationName(q, 1, la - 1, lo - 1, la + 1, lo + 1);
			if ((l == null) || l.isEmpty()) l = g.getFromLocationName(q + ", Türkiye", 1);
			if ((l != null) && !l.isEmpty() && l.get(0).hasLatitude()) return new double[]{l.get(0).getLatitude(), l.get(0).getLongitude()};
		} catch (Throwable ignore) {
		}
		return null;
	}

	/** Yedek: Android adres aramasıyla koordinat → {il, ilçe}; bulunamazsa null. */
	@Nullable
	@SuppressWarnings("deprecation")
	static String[] geocoderReverse(android.content.Context ctx, double la, double lo) {
		try {
			if (!android.location.Geocoder.isPresent()) return null;
			List<android.location.Address> l = new android.location.Geocoder(ctx, new Locale("tr", "TR")).getFromLocation(la, lo, 1);
			if ((l == null) || l.isEmpty() || (l.get(0).getAdminArea() == null)) return null;
			String ilce = l.get(0).getSubAdminArea();
			return new String[]{l.get(0).getAdminArea(), (ilce == null) ? "" : ilce};
		} catch (Throwable ignore) {
		}
		return null;
	}

	public static List<Suggestion> fetch(String q, double lat, double lon) throws Exception {
		List<Suggestion> l = nearFirst(parse(photonGet(url(q, lat, lon), 6000, 8000), lat, lon));
		l.forEach(YoldaPlaces::offered);
		return l;
	}

	/** Yedek öneriler: Android'in adres araması (Photon yanıt vermezse ya da boşsa). */
	public static List<Suggestion> geocoderSuggest(android.content.Context ctx, String q, double la, double lo) {
		List<Suggestion> out = new ArrayList<>();
		try {
			if (!android.location.Geocoder.isPresent()) return out;
			android.location.Geocoder g = new android.location.Geocoder(ctx, new java.util.Locale("tr", "TR"));
			@SuppressWarnings("deprecation")
			List<android.location.Address> as = inTurkey(la, lo) || Double.isNaN(la)
					? g.getFromLocationName(q, 5, 35.7, 25.6, 42.2, 44.9) : g.getFromLocationName(q, 5);
			if (as == null) return out;
			for (android.location.Address ad : as) {
				String title = (ad.getFeatureName() != null) ? ad.getFeatureName() : ad.getAddressLine(0);
				if (title == null) continue;
				List<String> parts = new ArrayList<>();
				for (String s : new String[]{ad.getThoroughfare(), ad.getSubLocality(), ad.getLocality(), ad.getAdminArea()})
					if ((s != null) && !s.equals(title) && !parts.contains(s)) parts.add(s);
				String sub = String.join(", ", parts);
				int m = (!Double.isNaN(la) && ad.hasLatitude()) ? (int) YoldaRadarCore.dist(la, lo, ad.getLatitude(), ad.getLongitude()) : -1;
				String dest = (ad.getAddressLine(0) != null) ? ad.getAddressLine(0) : (sub.isEmpty() ? title : (title + ", " + sub));
				Suggestion s = ad.hasLatitude() ? new Suggestion(title, sub, dest, m, ad.getLatitude(), ad.getLongitude()) : new Suggestion(title, sub, dest, m);
				YoldaPlaces.offered(s);
				out.add(s);
			}
		} catch (Throwable ex) {
			me.aap.utils.log.Log.d(ex, "Adres araması başarısız");
		}
		return out;
	}

	/** Photon GeoJSON yanıtını önerilere çevir (aynı başlık + alt satır bir kez). */
	static List<Suggestion> parse(String json, double lat, double lon) throws Exception {
		JSONArray f = new JSONObject(json).optJSONArray("features");
		List<Suggestion> out = new ArrayList<>();
		if (f == null) return out;
		for (int i = 0; i < f.length(); i++) {
			JSONObject o = f.getJSONObject(i);
			JSONObject p = o.optJSONObject("properties");
			if (p == null) continue;
			String street = p.optString("street", "");
			String hn = p.optString("housenumber", "");
			String name = p.optString("name", "");
			String district = p.optString("district", p.optString("locality", ""));
			String county = p.optString("county", "");
			String city = p.optString("city", ""), state = p.optString("state", ""); // il: "Merkez" ya da "Yenişehir" hangi ilde?
			String title = !name.isEmpty() ? name : (street + (hn.isEmpty() ? "" : (" " + hn))).trim();
			if (title.isEmpty()) continue;
			List<String> parts = new ArrayList<>();
			if (!name.isEmpty() && !street.isEmpty()) parts.add(street + (hn.isEmpty() ? "" : (" " + hn)));
			for (String s : new String[]{district, county, city, state}) {
				if (!s.isEmpty() && !s.equals(title) && !parts.contains(s)) parts.add(s);
			}
			String sub = String.join(", ", parts);
			int m = -1;
			JSONObject g = o.optJSONObject("geometry");
			JSONArray xy = (g != null) ? g.optJSONArray("coordinates") : null;
			if ((xy != null) && (xy.length() >= 2) && !Double.isNaN(lat))
				m = (int) YoldaRadarCore.dist(lat, lon, xy.getDouble(1), xy.getDouble(0));
			String dest = sub.isEmpty() ? title : (title + ", " + sub);
			boolean dup = false;
			for (Suggestion s : out) dup |= s.dest().equals(dest);
			boolean at = (xy != null) && (xy.length() >= 2);
			if (!dup) out.add(new Suggestion(title, sub, dest, m, at ? xy.getDouble(1) : Double.NaN, at ? xy.getDouble(0) : Double.NaN));
		}
		return out;
	}

	/** Son gidilenler ve kayıtlı yerlerden eşleşenler (Türkçe harf farkı gözetmeden, en fazla 3). */
	public static List<Suggestion> local(String q, List<String> recent, @Nullable String home, @Nullable String work) {
		List<Suggestion> out = new ArrayList<>();
		String k = fold(q);
		if (k.isEmpty()) return out;
		if ((home != null) && (fold(home).contains(k) || "ev".startsWith(k))) out.add(new Suggestion("Ev", home, home, -1));
		if ((work != null) && (fold(work).contains(k) || "is".startsWith(k))) out.add(new Suggestion("İş", work, work, -1));
		for (String r : recent) {
			if (out.size() >= 3) break;
			if (fold(r).contains(k)) out.add(new Suggestion(r, "Son gidilen", r, -1));
		}
		return out;
	}

	/** {@link #local} ile aynı; kullanıcının adıyla kaydettiği yerler Ev ve İş'ten sonra gelir. */
	static List<Suggestion> local(String q, List<String> recent, @Nullable String home, @Nullable String work, List<YoldaSaved.Place> saved) {
		List<Suggestion> out = new ArrayList<>(), l = local(q, recent, home, work);
		String k = fold(q);
		if (k.isEmpty()) return l;
		for (YoldaSaved.Place p : saved) if ((out.size() < 3) && (fold(p.name()).contains(k) || fold(p.about()).contains(k))) out.add(new Suggestion(p.name(), SAVED, p.dest(), -1));
		int at = 0;
		while ((at < l.size()) && !"Son gidilen".equals(l.get(at).sub())) at++;
		l.addAll(at, out);
		return l;
	}

	static final String SAVED = "Kayıtlı yer";

	static String fold(String s) {
		String n = s.toLowerCase(new Locale("tr")).replace('ı', 'i');
		return java.text.Normalizer.normalize(n, java.text.Normalizer.Form.NFD).replaceAll("\\p{Mn}+", "").trim();
	}

	/** Uzaklık yazısı: "850 m", "12 km". */
	public static String distance(int m) {
		if (m < 0) return "";
		if (m < 1000) return (Math.max(10, Math.round(m / 10f) * 10)) + " m";
		if (m < 10_000) return String.format(new Locale("tr"), "%.1f km", m / 1000f);
		return (m / 1000) + " km";
	}
}
