package me.aap.fermata.ui.fragment;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Yakındaki yerler (OpenStreetMap / Overpass): otoparklar ve elektrikli araç şarj istasyonları. Gidilecek yer
 * adı Photon ile koordinata çevrilir ("Gideceğin yerdeki otoparklar"). Ayrıştırma saf (testlerle denetlenir).
 */
public final class YoldaNearby {
	// radardaki yedeklerin aynısı: testte iki sunucu birden 504 verdi, şarj istasyonları "Alınamadı" kaldı (23 Ara)
	private static final String[] OVERPASS = {"https://overpass-api.de/api/interpreter",
			"https://overpass.kumi.systems/api/interpreter", "https://maps.mail.ru/osm/tools/overpass/api/interpreter",
			"https://overpass.private.coffee/api/interpreter"};

	/**
	 * Bir yer: ad, konum, uzaklık (m), bilgi satırı (otopark: ücretli / ücretsiz, kapasite, katlı; şarj: priz
	 * türleri, güç, işletmeci); çalışma saatleri ({@link YoldaHours}) ve telefonu biliniyorsa.
	 */
	public record Spot(String name, double lat, double lon, int meters, String info, @Nullable String hours, @Nullable String phone) {
		public Spot(String name, double lat, double lon, int meters, String info) {
			this(name, lat, lon, meters, info, null, null);
		}
	}

	/** Çalışma saatleri; "24 saat açık" bilgi satırında zaten yazıyorsa null. */
	@Nullable
	private static String hours(JSONObject t, String info) {
		String h = t.optString("opening_hours", "").trim();
		return (h.isEmpty() || info.contains("24 saat açık")) ? null : h;
	}

	/** Aranabilir ilk numara; yoksa null. */
	@Nullable
	static String phone(JSONObject t) {
		String s = t.optString("phone", t.optString("contact:phone", t.optString("contact:mobile", ""))).split("[;,/]")[0].trim();
		return (s.replaceAll("\\D", "").length() < 7) ? null : s;
	}

	private YoldaNearby() {
	}

	static String parkingQuery(double la, double lo, int r) {
		return String.format(Locale.ROOT, "[out:json][timeout:20];nwr(around:%d,%.5f,%.5f)[\"amenity\"=\"parking\"]"
				+ "[\"access\"!~\"private|no\"];out center tags 40;", r, la, lo);
	}

	static String chargerQuery(double la, double lo, int r) {
		return String.format(Locale.ROOT, "[out:json][timeout:20];nwr(around:%d,%.5f,%.5f)[\"amenity\"=\"charging_station\"];"
				+ "out center tags 40;", r, la, lo);
	}

	/** Yol çalışmaları (Mola'dan): yapımı süren yollar ve yol çalışması işaretleri. */
	static String roadworksQuery(double la, double lo, int r) {
		return String.format(Locale.ROOT, "[out:json][timeout:25];(way(around:%d,%.5f,%.5f)[\"highway\"=\"construction\"];"
				+ "node(around:%d,%.5f,%.5f)[\"highway\"=\"construction\"];"
				+ "node(around:%d,%.5f,%.5f)[\"hazard\"=\"roadworks\"];"
				+ "way(around:%d,%.5f,%.5f)[\"construction\"~\"motorway|trunk|primary|secondary|tertiary\"];);out center tags 60;",
				r, la, lo, r, la, lo, r, la, lo, r, la, lo);
	}

	/** Yol çalışması satırı: ad (yoksa yol türü), bilgi: yol türü · bitiş tarihi (varsa). */
	static Spot roadwork(JSONObject t, double a, double b, int m) {
		String kind = t.optString("construction", "");
		String kt = switch (kind) {
			case "motorway" -> "Otoyol";
			case "trunk" -> "Devlet yolu";
			case "primary" -> "Ana yol";
			case "secondary" -> "İl yolu";
			case "tertiary" -> "Bağlantı yolu";
			default -> "Yol";
		};
		String n = t.optString("name", t.optString("ref", "")).trim();
		List<String> p = new ArrayList<>();
		p.add(kt + " çalışması");
		String end = t.optString("opening_date", t.optString("end_date", ""));
		if (!end.isEmpty()) p.add("bitiş " + end);
		String ref = t.optString("ref", "");
		if (!ref.isEmpty() && !ref.equals(n)) p.add(ref);
		return new Spot(n.isEmpty() ? (kt + " çalışması") : n, a, b, m, String.join(" · ", p));
	}

	public static List<Spot> roadworks(double la, double lo, int radius, int n) throws Exception {
		String q = roadworksQuery(la, lo, radius);
		StringBuilder why = new StringBuilder(); // her sunucunun sonucu: araç logunda hangisinin neden düştüğü görünsün
		for (String s : OVERPASS) {
			try {
				return parseRoadworks(YoldaInfo.get(s + "?data=" + URLEncoder.encode(q, "UTF-8"), YoldaInfo.APP_UA), la, lo, n);
			} catch (Exception ex) {
				if (why.length() > 0) why.append(" · ");
				why.append(java.net.URI.create(s).getHost()).append(": ").append(brief(ex));
			}
		}
		throw new java.io.IOException(why.length() > 0 ? why.toString() : "Overpass yok");
	}

	static List<Spot> parseRoadworks(String json, double la, double lo, int n) throws Exception {
		JSONArray el = new JSONObject(json).optJSONArray("elements");
		List<Spot> out = new ArrayList<>();
		if (el == null) return out;
		java.util.Set<String> seen = new java.util.HashSet<>();
		for (int i = 0; i < el.length(); i++) {
			JSONObject o = el.getJSONObject(i);
			JSONObject t = o.optJSONObject("tags");
			if (t == null) t = new JSONObject();
			JSONObject c = o.optJSONObject("center");
			double a = (c != null) ? c.optDouble("lat", Double.NaN) : o.optDouble("lat", Double.NaN);
			double b = (c != null) ? c.optDouble("lon", Double.NaN) : o.optDouble("lon", Double.NaN);
			if (Double.isNaN(a) || Double.isNaN(b)) continue;
			Spot sp = roadwork(t, a, b, (int) YoldaRadarCore.dist(la, lo, a, b));
			if (!seen.add(sp.name() + (sp.meters() / 500))) continue; // aynı yolun parçaları tek satır
			out.add(sp);
		}
		out.sort((x, y) -> Integer.compare(x.meters(), y.meters()));
		return (out.size() > n) ? new ArrayList<>(out.subList(0, n)) : out;
	}

	/** Overpass yanıtı → yerler, yakından uzağa (en çok n). */
	static List<Spot> parse(String json, double la, double lo, boolean charger, int n) throws Exception {
		JSONArray el = new JSONObject(json).optJSONArray("elements");
		List<Spot> out = new ArrayList<>();
		if (el == null) return out;
		for (int i = 0; i < el.length(); i++) {
			JSONObject o = el.getJSONObject(i);
			JSONObject t = o.optJSONObject("tags");
			if (t == null) t = new JSONObject();
			JSONObject c = o.optJSONObject("center");
			double a = (c != null) ? c.optDouble("lat", Double.NaN) : o.optDouble("lat", Double.NaN);
			double b = (c != null) ? c.optDouble("lon", Double.NaN) : o.optDouble("lon", Double.NaN);
			if (Double.isNaN(a) || Double.isNaN(b)) continue;
			int m = (int) YoldaRadarCore.dist(la, lo, a, b);
			String info = charger ? chargerInfo(t) : parkingInfo(t);
			out.add(new Spot(name(t, charger), a, b, m, info, hours(t, info), phone(t)));
		}
		out.sort((x, y) -> Integer.compare(x.meters(), y.meters()));
		return (out.size() > n) ? new ArrayList<>(out.subList(0, n)) : out;
	}

	static String name(JSONObject t, boolean charger) {
		String n = t.optString("name", "").trim();
		if (n.isEmpty()) n = t.optString("operator", t.optString("brand", "")).trim();
		if (!n.isEmpty()) return n;
		if (charger) return "Şarj istasyonu";
		return "multi-storey".equals(t.optString("parking")) ? "Katlı otopark"
				: "underground".equals(t.optString("parking")) ? "Kapalı otopark" : "Otopark";
	}

	static String parkingInfo(JSONObject t) {
		List<String> p = new ArrayList<>();
		String fee = t.optString("fee", "");
		if ("yes".equals(fee)) p.add("ücretli");
		else if ("no".equals(fee)) p.add("ücretsiz");
		String cap = t.optString("capacity", "");
		if (cap.matches("\\d+")) p.add(cap + " araç");
		String k = t.optString("parking", "");
		if ("multi-storey".equals(k)) p.add("katlı");
		else if ("underground".equals(k)) p.add("yer altı");
		else if ("street_side".equals(k) || "lane".equals(k)) p.add("yol kenarı");
		return String.join(" · ", p);
	}

	static String chargerInfo(JSONObject t) {
		List<String> p = new ArrayList<>();
		String[][] sockets = {{"socket:type2_combo", "CCS"}, {"socket:chademo", "CHAdeMO"}, {"socket:type2", "Type 2"},
				{"socket:tesla_supercharger", "Tesla"}};
		for (String[] s : sockets) if (t.has(s[0]) && !"no".equals(t.optString(s[0]))) p.add(s[1]);
		String out = t.optString("socket:type2_combo:output", t.optString("charging_station:output", t.optString("maxpower", "")));
		if (!out.isEmpty()) p.add(out.replace(" ", ""));
		String cap = t.optString("capacity", "");
		if (cap.matches("\\d+")) p.add(cap + " soket");
		String op = t.optString("operator", "");
		String nm = t.optString("name", "");
		if (!op.isEmpty() && !nm.isEmpty() && !op.equals(nm)) p.add(op); // adı yoksa işletmeci zaten ad olarak görünür
		return String.join(" · ", p);
	}

	/** Kısa hata: "HTTP 504", "SocketTimeoutException"… (adres tekrar yazılmaz). */
	static String brief(Throwable ex) {
		String m = ex.getMessage();
		if (m != null) {
			java.util.regex.Matcher h = java.util.regex.Pattern.compile("HTTP \\d{3}").matcher(m);
			if (h.find()) return h.group();
		}
		return ex.getClass().getSimpleName();
	}

	/** Yakındaki otoparklar / şarj istasyonları (arka planda çağır). */
	public static List<Spot> find(double la, double lo, boolean charger, int radius, int n) throws Exception {
		String q = charger ? chargerQuery(la, lo, radius) : parkingQuery(la, lo, radius);
		StringBuilder why = new StringBuilder(); // her sunucunun sonucu: araç logunda hangisinin neden düştüğü görünsün
		for (String s : OVERPASS) {
			try {
				return parse(YoldaInfo.get(s + "?data=" + URLEncoder.encode(q, "UTF-8"), YoldaInfo.APP_UA), la, lo, charger, n);
			} catch (Exception ex) {
				if (why.length() > 0) why.append(" · ");
				why.append(java.net.URI.create(s).getHost()).append(": ").append(brief(ex));
			}
		}
		throw new java.io.IOException(why.length() > 0 ? why.toString() : "Overpass yok");
	}

	static String amenityQuery(double la, double lo, String kind, int r) {
		return String.format(Locale.ROOT, "[out:json][timeout:20];nwr(around:%d,%.5f,%.5f)[\"amenity\"~\"^(%s)$\"][\"access\"!~\"private|no\"];out center tags 60;",
				r, la, lo, kind);
	}

	/** Yakındaki yerler (navigasyon ekranı): benzin, otopark, şarj, yemek, kafe; adı yoksa {@code title}. */
	static List<Spot> amenity(double la, double lo, String kind, String title, int radius, int n) throws Exception {
		if ("parking".equals(kind)) return find(la, lo, false, radius, n);
		if ("charging_station".equals(kind)) return find(la, lo, true, radius, n);
		StringBuilder why = new StringBuilder();
		for (String s : OVERPASS) {
			try {
				return parseAmenity(YoldaInfo.get(s + "?data=" + URLEncoder.encode(amenityQuery(la, lo, kind, radius), "UTF-8"), YoldaInfo.APP_UA), la, lo, title, n);
			} catch (Exception ex) {
				if (why.length() > 0) why.append(" · ");
				why.append(java.net.URI.create(s).getHost()).append(": ").append(brief(ex));
			}
		}
		throw new java.io.IOException(why.length() > 0 ? why.toString() : "Overpass yok");
	}

	/** Yolun önümüzdeki bu kadarında aranır (m); çizgiden en çok {@link #BESIDE} m uzaktaki yerler. */
	static final int AHEAD = 60_000, BESIDE = 350;

	/** Yolun kalanı boyunca arama: çizgi en çok 90 noktayla gönderilir. */
	static String alongQuery(YoldaRoute.Plan p, int from, String kind) {
		int to = Math.min(p.meters(), from + AHEAD);
		double step = Math.max(200, (to - from) / 88d);
		StringBuilder b = new StringBuilder();
		for (double m = from; ; m += step) {
			double[] q = YoldaRoute.at(p, Math.min(m, to));
			b.append(String.format(Locale.ROOT, ",%.4f,%.4f", q[0], q[1]));
			if (m >= to) break;
		}
		return String.format(Locale.ROOT, "[out:json][timeout:20];nwr(around:%d%s)[\"amenity\"~\"^(%s)$\"][\"access\"!~\"private|no\"];out center tags 120;", BESIDE, b, kind);
	}

	/** Yol üstündeki yerler, sırayla: {@link Spot#meters()} kaç metre sonra. Arka planda çağır. */
	static List<Spot> along(YoldaRoute.Plan p, int from, String kind, String title) throws Exception {
		String q = alongQuery(p, from, kind);
		double[] me = YoldaRoute.at(p, from);
		boolean ev = "charging_station".equals(kind);
		StringBuilder why = new StringBuilder();
		for (String s : OVERPASS) {
			try {
				String js = YoldaInfo.get(s + "?data=" + URLEncoder.encode(q, "UTF-8"), YoldaInfo.APP_UA);
				return ahead(p, from, ev ? parse(js, me[0], me[1], true, 200) : parseAmenity(js, me[0], me[1], title, 200), 25);
			} catch (Exception ex) {
				if (why.length() > 0) why.append(" · ");
				why.append(java.net.URI.create(s).getHost()).append(": ").append(brief(ex));
			}
		}
		throw new java.io.IOException(why.length() > 0 ? why.toString() : "Overpass yok");
	}

	/** Geride kalanlar ve yoldan uzaklar atılır; hangi tarafta olduğu bilgiye yazılır. */
	static List<Spot> ahead(YoldaRoute.Plan p, int from, List<Spot> in, int n) {
		List<Spot> out = new ArrayList<>();
		for (Spot s : in) {
			YoldaRoute.Snap k = YoldaRoute.snapBefore(p, s.lat(), s.lon(), -1, p.meters());
			if ((k.off() > BESIDE + 150) || (k.at() < from + 150)) continue;
			String side = "";
			if (k.off() > 12) {
				double a = (YoldaRadarCore.bearing(k.lat(), k.lon(), s.lat(), s.lon()) - k.bearing() + 540) % 360 - 180;
				side = (a >= 0) ? "sağda" : "solda";
			}
			out.add(new Spot(s.name(), s.lat(), s.lon(), k.at() - from, side.isEmpty() ? s.info() : s.info().isEmpty() ? side : (side + " · " + s.info()), s.hours(), s.phone()));
		}
		out.sort((x, y) -> Integer.compare(x.meters(), y.meters()));
		return (out.size() > n) ? new ArrayList<>(out.subList(0, n)) : out;
	}

	static List<Spot> parseAmenity(String json, double la, double lo, String title, int n) throws Exception {
		JSONArray el = new JSONObject(json).optJSONArray("elements");
		List<Spot> out = new ArrayList<>();
		for (int i = 0; (el != null) && (i < el.length()); i++) {
			JSONObject o = el.getJSONObject(i), t = o.optJSONObject("tags"), c = o.optJSONObject("center");
			double a = ((c != null) ? c : o).optDouble("lat", Double.NaN), b = ((c != null) ? c : o).optDouble("lon", Double.NaN);
			if (Double.isNaN(a) || Double.isNaN(b)) continue;
			if (t == null) t = new JSONObject();
			String brand = t.optString("brand", t.optString("operator", "")).trim(), nm = t.optString("name", "").trim();
			if (nm.isEmpty()) nm = brand;
			List<String> p = new ArrayList<>();
			if (!brand.isEmpty() && !nm.toLowerCase(new Locale("tr")).contains(brand.toLowerCase(new Locale("tr")))) p.add(brand);
			if ("24/7".equals(t.optString("opening_hours"))) p.add("24 saat açık");
			String street = t.optString("addr:street", "").trim();
			if (!street.isEmpty()) p.add(street);
			String info = String.join(" · ", p);
			out.add(new Spot(nm.isEmpty() ? title : nm, a, b, (int) YoldaRadarCore.dist(la, lo, a, b), info, hours(t, info), phone(t)));
		}
		out.sort((x, y) -> Integer.compare(x.meters(), y.meters()));
		return (out.size() > n) ? new ArrayList<>(out.subList(0, n)) : out;
	}

	// ---- haritada dokunulan yer ----

	private static final String[][] SORTS = {{"hospital", "Hastane"}, {"clinic", "Klinik"}, {"doctors", "Muayenehane"}, {"dentist", "Diş hekimi"},
			{"pharmacy", "Eczane"}, {"school", "Okul"}, {"kindergarten", "Anaokulu"}, {"university", "Üniversite"}, {"college", "Yüksekokul"},
			{"library", "Kütüphane"}, {"restaurant", "Restoran"}, {"fast_food", "Hızlı yemek"}, {"cafe", "Kafe"}, {"bar", "Bar"}, {"pub", "Bar"},
			{"bank", "Banka"}, {"atm", "ATM"}, {"fuel", "Benzinlik"}, {"charging_station", "Şarj istasyonu"}, {"parking", "Otopark"},
			{"car_wash", "Oto yıkama"}, {"car_repair", "Oto tamir"}, {"tyres", "Lastikçi"}, {"place_of_worship", "İbadet yeri"}, {"police", "Polis"},
			{"post_office", "Postane"}, {"townhall", "Belediye"}, {"theatre", "Tiyatro"}, {"cinema", "Sinema"}, {"supermarket", "Süpermarket"},
			{"convenience", "Market"}, {"bakery", "Fırın"}, {"butcher", "Kasap"}, {"greengrocer", "Manav"}, {"mall", "Alışveriş merkezi"},
			{"clothes", "Giyim"}, {"hairdresser", "Kuaför"}, {"electronics", "Elektronik"}, {"furniture", "Mobilya"}, {"hotel", "Otel"},
			{"guest_house", "Pansiyon"}, {"museum", "Müze"}, {"attraction", "Gezi yeri"}, {"viewpoint", "Seyir yeri"}, {"park", "Park"},
			{"playground", "Oyun parkı"}, {"stadium", "Stadyum"}, {"sports_centre", "Spor merkezi"}, {"fitness_centre", "Spor salonu"}};

	/** Yerin türü ("Eczane"); bilinmiyorsa boş. */
	static String sort(JSONObject t) {
		for (String k : new String[]{"amenity", "shop", "tourism", "leisure"}) {
			String v = t.optString(k, "");
			for (String[] s : SORTS) if (s[0].equals(v)) return s[1];
		}
		return "";
	}

	static String placeQuery(double la, double lo) {
		return String.format(Locale.ROOT, "[out:json][timeout:15];nwr(around:90,%.5f,%.5f)[\"name\"][~\"^(amenity|shop|tourism|leisure|office)$\"~\".\"];out center tags 60;", la, lo);
	}

	/** Haritadaki adla aynı yerin türü, sokağı, saatleri ve telefonu; eşleşen yoksa null (komşunun bilgisi yazılmaz). */
	@Nullable
	static Spot parsePlace(String json, Spot s) throws Exception {
		JSONArray el = new JSONObject(json).optJSONArray("elements");
		String want = YoldaPlaceSuggest.fold(s.name());
		Spot best = null;
		for (int i = 0; (el != null) && (i < el.length()); i++) {
			JSONObject o = el.getJSONObject(i), t = o.optJSONObject("tags"), c = o.optJSONObject("center");
			if (t == null) continue;
			boolean same = false;
			for (String k : new String[]{"name", "name:tr", "short_name", "brand"}) same |= YoldaPlaceSuggest.fold(t.optString(k, "")).equals(want);
			double a = ((c != null) ? c : o).optDouble("lat", Double.NaN), b = ((c != null) ? c : o).optDouble("lon", Double.NaN);
			if (!same || want.isEmpty() || Double.isNaN(a) || Double.isNaN(b)) continue;
			int m = (int) YoldaRadarCore.dist(s.lat(), s.lon(), a, b);
			if ((best != null) && (best.meters() <= m)) continue;
			List<String> p = new ArrayList<>();
			String kind = sort(t), street = t.optString("addr:street", "").trim(), no = t.optString("addr:housenumber", "").trim();
			if (!kind.isEmpty() && !YoldaPlaceSuggest.fold(s.name()).contains(YoldaPlaceSuggest.fold(kind))) p.add(kind);
			if ("24/7".equals(t.optString("opening_hours"))) p.add("24 saat açık");
			if (!street.isEmpty()) p.add(no.isEmpty() ? street : (street + " " + no));
			String info = String.join(" · ", p);
			best = new Spot(s.name(), s.lat(), s.lon(), m, info, hours(t, info), phone(t));
		}
		return best;
	}

	/** Dokunulan yerin bilgileri; bulunamazsa null. */
	@Nullable
	static Spot place(Spot s) throws Exception {
		Exception last = null;
		for (String u : OVERPASS) {
			try {
				return parsePlace(YoldaInfo.get(u + "?data=" + URLEncoder.encode(placeQuery(s.lat(), s.lon()), "UTF-8"), YoldaInfo.APP_UA), s);
			} catch (Exception ex) {
				last = ex;
			}
		}
		throw (last != null) ? last : new java.io.IOException("Overpass yok");
	}

	/** Photon ters arama → "Bağdat Cd. 120, Kadıköy"; sokak da yer adı da yoksa null. */
	@Nullable
	static String parseAddress(String json) throws Exception {
		JSONArray f = new JSONObject(json).optJSONArray("features");
		JSONObject p = ((f == null) || (f.length() == 0)) ? null : f.getJSONObject(0).optJSONObject("properties");
		if (p == null) return null;
		String street = p.optString("street", "").trim(), no = p.optString("housenumber", "").trim(), name = p.optString("name", "").trim();
		String first = !street.isEmpty() ? (no.isEmpty() ? street : (street + " " + no)) : name;
		if (first.isEmpty()) return null;
		for (String k : new String[]{"county", "city", "district", "state"}) {
			String v = p.optString(k, "").trim();
			if (!v.isEmpty() && !v.equals(first)) return first + ", " + v;
		}
		return first;
	}

	/** Haritada basılı tutulan noktanın adresi; bulunamazsa null. */
	@Nullable
	static String address(double la, double lo) throws Exception {
		return parseAddress(YoldaPlaceSuggest.photonGet(String.format(Locale.ROOT, "https://photon.komoot.io/reverse?lat=%.5f&lon=%.5f&lang=default", la, lo), 8000, 12000));
	}

	/** Yer adını koordinata çevir (Photon; ulaşılamaz ya da boşsa telefonun adres araması). Bulunamazsa null. */
	@Nullable
	public static double[] geocode(String place, double la, double lo) throws Exception {
		String u = "https://photon.komoot.io/api/?q=" + URLEncoder.encode(place, "UTF-8") + "&limit=1"
				+ (Double.isNaN(la) ? "" : String.format(Locale.ROOT, "&lat=%.4f&lon=%.4f", la, lo));
		try {
			double[] r = firstCoord(YoldaPlaceSuggest.photonGet(u, 8000, 12000));
			if (r != null) return r;
		} catch (Exception ex) {
			if (!YoldaPlaceSuggest.isConnectFailure(ex) && !YoldaPlaceSuggest.photonDown()) throw ex;
		}
		return YoldaPlaceSuggest.geocoderCoord(me.aap.utils.app.App.get(), place, la, lo); // yedek: telefonun adres araması
	}

	@Nullable
	static double[] firstCoord(String json) throws Exception {
		JSONArray f = new JSONObject(json).optJSONArray("features");
		if ((f == null) || (f.length() == 0)) return null;
		JSONArray xy = f.getJSONObject(0).getJSONObject("geometry").getJSONArray("coordinates");
		return new double[]{xy.getDouble(1), xy.getDouble(0)};
	}
}
