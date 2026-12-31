package me.aap.fermata.ui.fragment;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.Normalizer;
import java.util.Locale;

/**
 * Bulunduğun ile (ve ilçeye) göre akaryakıt fiyatı: konum Photon ile il / ilçe adına çevrilir, il plaka koduyla
 * Opet'in sitesinin kullandığı fiyat servisinden ilçe fiyatları alınır (belgelenmiş açık bir servis değil; yanıt
 * alınamazsa il, o da yoksa Türkiye ortalamasına düşülür). LPG bu yanıtta yok: il ortalamasından. Kullanıcı pompadaki
 * fiyatı elle girebilir (maliyet hesabı onu kullanır).
 */
public final class YoldaFuelLocal {
	private static final String PREFS = "yolda_fuel";
	/** Plaka sırasıyla 81 il (1 Adana … 81 Düzce). */
	static final String[] PROVINCES = {"Adana", "Adıyaman", "Afyonkarahisar", "Ağrı", "Amasya", "Ankara", "Antalya", "Artvin",
			"Aydın", "Balıkesir", "Bilecik", "Bingöl", "Bitlis", "Bolu", "Burdur", "Bursa", "Çanakkale", "Çankırı", "Çorum", "Denizli",
			"Diyarbakır", "Edirne", "Elazığ", "Erzincan", "Erzurum", "Eskişehir", "Gaziantep", "Giresun", "Gümüşhane", "Hakkari",
			"Hatay", "Isparta", "Mersin", "İstanbul", "İzmir", "Kars", "Kastamonu", "Kayseri", "Kırklareli", "Kırşehir", "Kocaeli",
			"Konya", "Kütahya", "Malatya", "Manisa", "Kahramanmaraş", "Mardin", "Muğla", "Muş", "Nevşehir", "Niğde", "Ordu", "Rize",
			"Sakarya", "Samsun", "Siirt", "Sinop", "Sivas", "Tekirdağ", "Tokat", "Trabzon", "Tunceli", "Şanlıurfa", "Uşak", "Van",
			"Yozgat", "Zonguldak", "Aksaray", "Bayburt", "Karaman", "Kırıkkale", "Batman", "Şırnak", "Bartın", "Ardahan", "Iğdır",
			"Yalova", "Karabük", "Kilis", "Osmaniye", "Düzce"};

	private static final long DAY = 24 * 3600_000L;
	/** Opet İstanbul'u iki il gibi tutuyor: 34 yalnız Anadolu yakası. */
	static final int ISTANBUL = 34, ISTANBUL_EUROPE = 934;

	/** İl fiyatı: benzin, motorin (TL / litre, bilinmiyorsa NaN), il ve ilçe adı (ilçe listede yoksa boş). */
	public record Local(double gasoline, double diesel, String province, String district) {
	}

	private YoldaFuelLocal() {
	}

	static String fold(String s) {
		String n = s.toLowerCase(new Locale("tr")).replace('ı', 'i');
		return Normalizer.normalize(n, Normalizer.Form.NFD).replaceAll("\\p{Mn}+", "").replaceAll("[^a-z]", "");
	}

	/** İl adından plaka kodu ("Ankara" → 6, "İstanbul" → 34, "Mersin" / "İçel" → 33); bulunamazsa 0. */
	static int plate(@Nullable String name) {
		if (name == null) return 0;
		String f = fold(name.replaceAll("(?i)\\s*(ili|province|il)$", ""));
		if (f.equals("icel")) return 33;
		if (f.equals("afyon")) return 3;
		if (f.equals("maras")) return 46;
		if (f.equals("urfa")) return 63;
		for (int i = 0; i < PROVINCES.length; i++) if (fold(PROVINCES[i]).equals(f)) return i + 1;
		return 0;
	}

	/** Photon ters arama yanıtı → {il, ilçe} (bulunamazsa null). */
	@Nullable
	static String[] parseReverse(String json) throws Exception {
		JSONArray f = new JSONObject(json).optJSONArray("features");
		if ((f == null) || (f.length() == 0)) return null;
		JSONObject p = f.getJSONObject(0).optJSONObject("properties");
		if (p == null) return null;
		String il = p.optString("state", p.optString("city", ""));
		// Türkiye'de ilçe "city" alanında geliyor, "district" mahalle: Beşiktaş'ta "Yıldız" aranıyor, bulunamayınca
		// listenin ilk ilçesi (Adalar) gösteriliyordu (1 Oca)
		String ilce = p.optString("county", p.optString("city", p.optString("district", "")));
		if (plate(il) == 0) { // bazı yerlerde il "city" alanında
			String c = p.optString("city", "");
			if (plate(c) != 0) il = c;
		}
		return il.isEmpty() ? null : new String[]{il, ilce};
	}

	/** İlçe adı → Opet listesindeki sırası; önce aynısı, sonra başı aynı olan ("Eyüp" / "Eyüpsultan"). Yoksa -1. */
	private static int find(JSONArray a, @Nullable String district) throws Exception {
		String want = (district == null) ? "" : fold(district);
		if (want.isEmpty()) return -1;
		for (int i = 0; i < a.length(); i++) if (fold(a.getJSONObject(i).optString("districtName")).equals(want)) return i;
		if (want.length() >= 4) for (int i = 0; i < a.length(); i++) {
			String n = fold(a.getJSONObject(i).optString("districtName"));
			if ((n.length() >= 4) && (n.startsWith(want) || want.startsWith(n))) return i;
		}
		return -1;
	}

	/** Bu yanıtta o ilçe var mı? */
	static boolean covers(String json, @Nullable String district) throws Exception {
		return find(new JSONArray(json), district) >= 0;
	}

	/** Opet yanıtı → ilçenin (listede yoksa il merkezinin) benzin ve motorin fiyatı. */
	@Nullable
	static Local parseOpet(String json, @Nullable String district) throws Exception {
		JSONArray a = new JSONArray(json);
		if (a.length() == 0) return null;
		int at = find(a, district);
		JSONObject pick = a.getJSONObject(Math.max(0, at));
		if (at < 0) for (int i = 0; i < a.length(); i++) {
			if (!fold(a.getJSONObject(i).optString("districtName")).endsWith("merkez")) continue;
			pick = a.getJSONObject(i);
			break;
		}
		double g = Double.NaN, d = Double.NaN;
		JSONArray pr = pick.optJSONArray("prices");
		if (pr != null) for (int i = 0; i < pr.length(); i++) {
			JSONObject p = pr.getJSONObject(i);
			String n = fold(p.optString("productName"));
			double v = p.optDouble("amount", Double.NaN);
			if (Double.isNaN(g) && n.contains("benzin")) g = v;
			else if (n.contains("motorin") && (Double.isNaN(d) || n.contains("eco"))) d = v; // standart motorin önce
		}
		if (Double.isNaN(g) && Double.isNaN(d)) return null;
		String il = title(pick.optString("provinceName"));
		if (il.startsWith("İstanbul")) il = "İstanbul"; // "İSTANBUL ANADOLU"
		return new Local(g, d, il, (at < 0) ? "" : title(pick.optString("districtName"))); // bulunamayan ilçe yerine başka ilçe adı yazılmaz
	}

	/** "ANKARA" → "Ankara". */
	static String title(String s) {
		if ((s == null) || s.isEmpty()) return "";
		String l = s.toLowerCase(new Locale("tr"));
		return l.substring(0, 1).toUpperCase(new Locale("tr")) + l.substring(1);
	}

	private static SharedPreferences prefs(Context ctx) {
		return ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
	}

	private static volatile String memoJson, memoDistrict;
	private static volatile Local memo;

	/** Son alınan ilçe fiyatı (önbellek), yoksa ya da on günden eskiyse null. */
	@Nullable
	public static Local cached(Context ctx) {
		SharedPreferences p = prefs(ctx);
		String js = p.getString("local_json", null), d = p.getString("local_district", null);
		if ((js == null) || (System.currentTimeMillis() - p.getLong("local_at", 0) > 10 * DAY)) return null;
		if ((js == memoJson) && java.util.Objects.equals(d, memoDistrict)) return memo; // kart her çizildiğinde yeniden ayrıştırılmasın
		Local l = null;
		try {
			l = parseOpet(js, d);
		} catch (Exception ignore) {
		}
		memo = l;
		memoDistrict = d;
		memoJson = js;
		return l;
	}

	private static String ask(int code) throws Exception {
		return YoldaInfo.get("https://api.opet.com.tr/api/fuelprices/prices?ProvinceCode=" + code);
	}

	/**
	 * Konuma göre il / ilçe fiyatını yenile (6 saatte bir ya da 20 km'den fazla yer değişince). Konum yoksa son
	 * bilinen ilçe sorulur. Arka planda çağır. Alınamazsa önbellek ya da null.
	 */
	@Nullable
	public static Local refresh(Context ctx, boolean force) {
		SharedPreferences p = prefs(ctx);
		double la = YoldaRadar.lat, lo = YoldaRadar.lon;
		boolean here = !Double.isNaN(la);
		int code = p.getInt("local_plate", 0);
		if (!here && (code == 0)) return cached(ctx);
		boolean moved = here && (YoldaRadarCore.dist(la, lo, p.getFloat("local_lat", 0), p.getFloat("local_lon", 0)) > 20_000);
		// eski sürümün kaydında plaka yok, ilçesi de yanlış olabilir: hemen yenilenir
		if (!force && !moved && (code != 0) && (System.currentTimeMillis() - p.getLong("local_at", 0) < 6 * 3600_000L)) return cached(ctx);
		try {
			String ilce = p.getString("local_district", "");
			if (here) {
				String[] where;
				try {
					where = parseReverse(YoldaPlaceSuggest.photonGet(String.format(Locale.ROOT,
							"https://photon.komoot.io/reverse?lat=%.5f&lon=%.5f&lang=default", la, lo), 8000, 12000));
				} catch (Exception ex) {
					if (!YoldaPlaceSuggest.isConnectFailure(ex) && !YoldaPlaceSuggest.photonDown()) throw ex;
					where = YoldaPlaceSuggest.geocoderReverse(ctx, la, lo); // yedek: telefonun adres araması
				}
				code = (where != null) ? plate(where[0]) : 0;
				if (code == 0) return cached(ctx);
				ilce = where[1];
			}
			String js = ask(code);
			if ((code == ISTANBUL) && !covers(js, ilce)) {
				String eu = ask(ISTANBUL_EUROPE);
				if (covers(eu, ilce)) js = eu;
			}
			Local l = parseOpet(js, ilce);
			if (l == null) return cached(ctx);
			long now = System.currentTimeMillis();
			SharedPreferences.Editor e = p.edit();
			String old = (code == p.getInt("local_plate", 0)) ? p.getString("local_json", null) : null;
			Local was = null;
			if ((old != null) && (now - p.getLong("local_at", 0) < 7 * DAY)) try {
				was = parseOpet(old, ilce);
			} catch (Exception ignore) {
			}
			if (was == null) e.remove("chg_gasoline").remove("chg_diesel").remove("chg_gasoline_at").remove("chg_diesel_at");
			else {
				step(e, "gasoline", l.gasoline() - was.gasoline(), now);
				step(e, "diesel", l.diesel() - was.diesel(), now);
			}
			e.putString("local_json", js).putString("local_district", ilce).putLong("local_at", now).putInt("local_plate", code);
			if (here) e.putFloat("local_lat", (float) la).putFloat("local_lon", (float) lo);
			e.apply();
			return l;
		} catch (Throwable ex) {
			YoldaLog.add("İl akaryakıt fiyatı alınamadı: " + ex.getClass().getSimpleName());
			return cached(ctx);
		}
	}

	private static void step(SharedPreferences.Editor e, String type, double d, long now) {
		if (Double.isNaN(d) || (Math.abs(d) < .005)) return;
		e.putFloat("chg_" + type, (float) d).putLong("chg_" + type + "_at", now);
	}

	/** Pompada görülen fiyat (elle; NaN = yok) — maliyet hesabı önce bunu kullanır. */
	public static double manual(Context ctx, String type) {
		return prefs(ctx).getFloat("manual_" + type, Float.NaN);
	}

	public static void setManual(Context ctx, String type, double v) {
		SharedPreferences.Editor e = prefs(ctx).edit();
		if (Double.isNaN(v) || (v <= 0)) e.remove("manual_" + type);
		else e.putFloat("manual_" + type, (float) v);
		e.apply();
	}

	private static double local(Context ctx, String type) {
		Local l = "lpg".equals(type) ? null : cached(ctx);
		return (l == null) ? Double.NaN : "diesel".equals(type) ? l.diesel() : l.gasoline();
	}

	/** Bu yakıt için geçerli fiyat ve kaynağı: elle girilen > ilçe (Opet) > il ortalaması > Türkiye ortalaması. */
	public static Object[] price(Context ctx, String type, @Nullable YoldaFuel.Prices national) {
		double m = manual(ctx, type);
		if (!Double.isNaN(m)) return new Object[]{m, "pompada girdiğin fiyat"};
		double v = local(ctx, type);
		if (!Double.isNaN(v)) {
			Local l = cached(ctx);
			return new Object[]{v, "Opet · " + l.province() + (l.district().isEmpty() ? "" : (" / " + l.district()))};
		}
		int il = prefs(ctx).getInt("local_plate", 0);
		v = (national != null) ? national.of(il, type) : Double.NaN;
		if (!Double.isNaN(v)) return new Object[]{v, PROVINCES[il - 1] + " ortalaması"};
		return new Object[]{(national != null) ? national.of(type) : Double.NaN, "Türkiye ortalaması"};
	}

	/** Gösterilen fiyatın tarihi "yyyy-MM-dd" (elle girilende boş): Opet fiyatının yanında ortalamanın eski tarihi yazıyordu. */
	public static String date(Context ctx, String type, @Nullable YoldaFuel.Prices national) {
		if (!Double.isNaN(manual(ctx, type))) return "";
		if (!Double.isNaN(local(ctx, type)))
			return java.time.Instant.ofEpochMilli(prefs(ctx).getLong("local_at", 0)).atZone(java.time.ZoneId.systemDefault()).toLocalDate().toString();
		return ((national != null) && (national.fetchedAt().length() >= 10)) ? national.fetchedAt().substring(0, 10) : "";
	}

	/** Gösterilen fiyatın son değişimi; bilinmiyorsa NaN. Başka kaynağın değişimi bu fiyata yazılmaz. */
	public static double change(Context ctx, String type, @Nullable YoldaFuel.Prices national) {
		if (!Double.isNaN(manual(ctx, type))) return Double.NaN;
		if (Double.isNaN(local(ctx, type))) return (national != null) ? national.changeOf(type) : Double.NaN;
		SharedPreferences p = prefs(ctx);
		return (System.currentTimeMillis() - p.getLong("chg_" + type + "_at", 0) < 7 * DAY) ? p.getFloat("chg_" + type, Float.NaN) : Double.NaN;
	}

	/** Resmi fiyat sayfaları (uygulama içinde açılır). */
	public static final String OPET_PAGE = "https://www.opet.com.tr/akaryakit-fiyatlari";
	public static final String PO_PAGE = "https://www.petrolofisi.com.tr/akaryakit-fiyatlari";
}
