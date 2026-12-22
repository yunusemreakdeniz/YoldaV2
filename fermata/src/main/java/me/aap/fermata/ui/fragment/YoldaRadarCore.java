package me.aap.fermata.ui.fragment;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Radar uyarısının cihaz gerektirmeyen hesabı (birim testleriyle denetlenir): mesafe, yön, "radar önümde mi",
 * uyarı aşamaları, hız sınırı etiketinin çözümü, bulunduğun yolun eşleşmesi, hız aşımı.
 */
public final class YoldaRadarCore {
	private static final double R = 6_371_000d;

	private YoldaRadarCore() {
	}

	/** Radar: kind r = hız radarı, a = ortalama hız koridoru, k = kırmızı ışık, u = kullanıcının eklediği. */
	public record Cam(long id, double lat, double lon, int limit, int dir, char kind) {
		public String label() {
			return switch (kind) {
				case 'a' -> "Ortalama hız";
				case 'k' -> "Kırmızı ışık";
				case 'u' -> "Radar (eklediğin)";
				default -> "Radar";
			};
		}
	}

	/** Bulunduğun yol: hız sınırı (0 = bilinmiyor), tahmin mi (etiket yok, yol türünden), noktalar lat,lon,lat,lon… */
	public record Road(long id, String highway, int limit, boolean estimated, boolean oneway, double[] pts) {
	}

	/** Öndeki radar ve uzaklığı (metre). */
	public record Ahead(Cam cam, int meters) {
	}

	// ---- veri ----

	/** "id,lat,lon,limit,direction,kind" satırları (limit / direction boş olabilir). */
	public static List<Cam> parseCsv(String csv) {
		List<Cam> l = new ArrayList<>();
		if (csv == null) return l;
		for (String line : csv.split("\n")) {
			String[] f = line.trim().split(",", -1);
			if (f.length < 6) continue;
			try {
				l.add(new Cam(Long.parseLong(f[0]), Double.parseDouble(f[1]), Double.parseDouble(f[2]),
						parseMaxspeed(f[3]), parseDir(f[4]), f[5].isEmpty() ? 'r' : f[5].charAt(0)));
			} catch (RuntimeException ignore) {
			}
		}
		return l;
	}

	public static String toCsv(List<Cam> cams) {
		StringBuilder b = new StringBuilder();
		for (Cam c : cams) {
			b.append(c.id()).append(',').append(String.format(Locale.ROOT, "%.5f,%.5f", c.lat(), c.lon())).append(',')
					.append((c.limit() > 0) ? String.valueOf(c.limit()) : "").append(',')
					.append((c.dir() >= 0) ? String.valueOf(c.dir()) : "").append(',').append(c.kind()).append('\n');
		}
		return b.toString();
	}

	/** OSM direction: "120", "-60", "NE", "105;285" (ilk değer) → 0-359; yoksa -1. */
	static int parseDir(String s) {
		if ((s == null) || s.trim().isEmpty()) return -1;
		String t = s.trim().split("[;,]")[0].trim().toUpperCase(Locale.ROOT);
		String[] names = {"N", "NNE", "NE", "ENE", "E", "ESE", "SE", "SSE", "S", "SSW", "SW", "WSW", "W", "WNW", "NW", "NNW"};
		for (int i = 0; i < names.length; i++) if (names[i].equals(t)) return Math.round(i * 22.5f) % 360;
		try {
			return Math.floorMod(Math.round(Float.parseFloat(t)), 360);
		} catch (NumberFormatException ex) {
			return -1;
		}
	}

	/** OSM maxspeed: "50", "70kmh", "50 mph", "TR:urban", "TR:motorway" → km/s; bilinmiyorsa 0. */
	public static int parseMaxspeed(String s) {
		if ((s == null) || s.trim().isEmpty()) return 0;
		String t = s.trim().toLowerCase(Locale.ROOT).split(";")[0].trim();
		switch (t) {
			case "tr:urban", "tr:living_street" -> {
				return t.endsWith("street") ? 20 : 50;
			}
			case "tr:rural" -> {
				return 90;
			}
			case "tr:trunk", "tr:expressway" -> {
				return 110;
			}
			case "tr:motorway" -> {
				return 120;
			}
			case "walk" -> {
				return 10;
			}
			default -> {
			}
		}
		java.util.regex.Matcher m = java.util.regex.Pattern.compile("^(\\d{1,3})\\s*(km/h|kmh|kph|mph)?$").matcher(t);
		if (!m.matches()) return 0;
		int v = Integer.parseInt(m.group(1));
		if ("mph".equals(m.group(2))) v = Math.round(v * 1.609f);
		return ((v >= 5) && (v <= 160)) ? v : 0;
	}

	/**
	 * Etiketsiz yolda Türkiye'deki genel sınır (otomobil): yalnız yol türünden kesin olanlar; şehir içi / dışı
	 * belli olmayan yollarda (primary, secondary) 0 = gösterme.
	 */
	public static int defaultLimit(String highway, boolean oneway) {
		if (highway == null) return 0;
		return switch (highway) {
			case "motorway" -> 120;
			case "trunk" -> oneway ? 110 : 0; // bölünmüş yol
			case "residential" -> 50;
			case "living_street" -> 20;
			default -> 0;
		};
	}

	/**
	 * Sınırı girilmemiş yolda tahmini yasal sınır (otomobil; Karayolları Trafik Yönetmeliği genel sınırları):
	 * yerleşim yerinde 50, şehirlerarası iki yönlü yolda 90, bölünmüş yolda 110, otoyolda 120; yaya yolu 20.
	 * Yerleşim yeri OSM'de çoğunlukla yazmaz: adında Cadde / Bulvar / Sokak geçmesi, kaldırım ya da şehir
	 * içi sınır türü (TR:urban) şehir içi sayılır; "D" / "O" numaralı yol (ve adı cadde olmayan) şehirlerarası.
	 *
	 * @return km/s; tahmin yapılamazsa 0
	 */
	public static int estimateLimit(String highway, boolean oneway, @androidx.annotation.Nullable String name,
																	@androidx.annotation.Nullable String ref, boolean sidewalk, @androidx.annotation.Nullable String zone) {
		return estimateLimit(highway, oneway, name, ref, sidewalk, zone, false);
	}

	/**
	 * {@link #estimateLimit} ve yerleşim alanı bilgisi: bulunulan nokta OSM'de bir yerleşim alanının (konut / ticaret
	 * alanı, şehir / kasaba / köy / mahalle sınırı) içindeyse yol şehir içi sayılır (adında Cadde geçmese de).
	 * Otoyol yerleşim alanında da 120; açık sınır türü (TR:rural) her zaman önce gelir.
	 */
	public static int estimateLimit(String highway, boolean oneway, @androidx.annotation.Nullable String name,
																	@androidx.annotation.Nullable String ref, boolean sidewalk, @androidx.annotation.Nullable String zone,
																	boolean settlement) {
		if (highway == null) return 0;
		if (settlement && ((zone == null) || zone.isEmpty())) zone = "urban-area";
		String z = (zone == null) ? "" : zone.toLowerCase(Locale.ROOT);
		boolean area = z.equals("urban-area"); // yerleşim alanından çıkarım (etiket değil)
		if (z.contains("urban") && !area) return z.contains("living") ? 20 : 50;
		if (z.contains("rural")) return oneway ? 110 : 90;
		String n = (name == null) ? "" : name.toLowerCase(new Locale("tr"));
		boolean cityName = n.matches(".*(cadde|bulvar|sokak|sokağ| cad\\.| sk\\.).*");
		boolean stateRoad = (ref != null) && ref.trim().toUpperCase(Locale.ROOT).matches("^[DO][ -]?\\d+.*");
		boolean urban = cityName || sidewalk || area;
		return switch (highway) {
			case "motorway" -> 120;
			case "motorway_link" -> 80;
			case "living_street" -> 20;
			case "residential", "unclassified", "tertiary", "tertiary_link", "secondary_link", "primary_link" -> 50;
			case "trunk" -> urban ? (oneway ? 70 : 50) : (oneway ? 110 : 90);
			case "trunk_link" -> urban ? 50 : 70;
			case "primary", "secondary" -> urban ? 50 : ((stateRoad && oneway) ? 110 : 90);
			default -> 0;
		};
	}

	/**
	 * Overpass "is_in" yanıtındaki alanlardan noktanın yerleşim yerinde olup olmadığı: konut / ticaret / perakende
	 * alanı ya da şehir, kasaba, köy, mahalle, semt alanı. Sanayi, tarla, orman ve idari sınırlar (köy toprağının
	 * tamamını da kapsar) sayılmaz.
	 */
	public static boolean settlementFromAreas(org.json.JSONArray el) {
		if (el == null) return false;
		for (int i = 0; i < el.length(); i++) {
			org.json.JSONObject o = el.optJSONObject(i);
			if ((o == null) || !"area".equals(o.optString("type"))) continue;
			org.json.JSONObject t = o.optJSONObject("tags");
			if (t == null) continue;
			if (t.optString("landuse").matches("^(residential|commercial|retail)$")) return true;
			if (t.optString("place").matches("^(city|town|village|suburb|neighbourhood|quarter|hamlet)$")) return true;
		}
		return false;
	}

	/**
	 * Yerleşim noktasına (OSM place düğümü: köy, kasaba, mahalle...) göre yerleşim yerinde mi: alanı çizilmemiş
	 * küçük yerler için yedek. Yarıçap yerin büyüklüğüne göre: mezra 300 m, köy 600, mahalle / semt 500,
	 * banliyö 1000, kasaba 1500, şehir 3000 (merkez noktası).
	 */
	public static boolean settlementNear(org.json.JSONArray el, double la, double lo) {
		if (el == null) return false;
		for (int i = 0; i < el.length(); i++) {
			org.json.JSONObject o = el.optJSONObject(i);
			if ((o == null) || !"node".equals(o.optString("type"))) continue;
			org.json.JSONObject t = o.optJSONObject("tags");
			if (t == null) continue;
			int r = placeRadius(t.optString("place"));
			if (r <= 0) continue;
			if (dist(la, lo, o.optDouble("lat"), o.optDouble("lon")) <= r) return true;
		}
		return false;
	}

	/** Yerleşim türüne göre etki yarıçapı (m); yerleşim değilse 0. */
	static int placeRadius(String place) {
		return switch ((place == null) ? "" : place) {
			case "hamlet" -> 300;
			case "neighbourhood", "quarter" -> 500;
			case "village" -> 600;
			case "suburb" -> 1000;
			case "town" -> 1500;
			case "city" -> 3000;
			default -> 0;
		};
	}

	/** Tanı günlüğü satırı: yol türü, sınır ve dayanağı. */
	public static String limitLog(String highway, int limit, boolean estimated, boolean settlement) {
		if (limit <= 0) return "Hız sınırı yok · yol: " + highway;
		return "Hız sınırı " + (estimated ? "~" : "") + limit + " · yol: " + highway
				+ (estimated ? (" · tahmin, " + (settlement ? "yerleşim içi" : "yerleşim dışı")) : " · haritada yazılı");
	}

	// ---- geometri ----

	public static double dist(double lat1, double lon1, double lat2, double lon2) {
		double p1 = Math.toRadians(lat1), p2 = Math.toRadians(lat2);
		double dp = p2 - p1, dl = Math.toRadians(lon2 - lon1);
		double a = Math.sin(dp / 2) * Math.sin(dp / 2) + Math.cos(p1) * Math.cos(p2) * Math.sin(dl / 2) * Math.sin(dl / 2);
		return 2 * R * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
	}

	/** Kuzeyden saat yönünde 0-360. */
	public static double bearing(double lat1, double lon1, double lat2, double lon2) {
		double p1 = Math.toRadians(lat1), p2 = Math.toRadians(lat2), dl = Math.toRadians(lon2 - lon1);
		double y = Math.sin(dl) * Math.cos(p2);
		double x = Math.cos(p1) * Math.sin(p2) - Math.sin(p1) * Math.cos(p2) * Math.cos(dl);
		return (Math.toDegrees(Math.atan2(y, x)) + 360) % 360;
	}

	/** İki yön arasındaki fark, 0-180. */
	public static double angleDiff(double a, double b) {
		double d = Math.abs(((a - b) % 360 + 360) % 360);
		return (d > 180) ? (360 - d) : d;
	}

	/** Noktanın AB doğru parçasına uzaklığı (metre; kısa mesafede düzlem yaklaşımı). */
	static double distToSeg(double lat, double lon, double aLat, double aLon, double bLat, double bLon) {
		double k = Math.cos(Math.toRadians(lat)) * 111_320d;
		double ax = (aLon - lon) * k, ay = (aLat - lat) * 110_540d;
		double bx = (bLon - lon) * k, by = (bLat - lat) * 110_540d;
		double dx = bx - ax, dy = by - ay;
		double l2 = dx * dx + dy * dy;
		double t = (l2 == 0) ? 0 : Math.max(0, Math.min(1, -(ax * dx + ay * dy) / l2));
		double px = ax + t * dx, py = ay + t * dy;
		return Math.sqrt(px * px + py * py);
	}

	// ---- radar önümde mi ----

	/** Önde sayılmak için radarın gidiş yönünden en fazla bu kadar sapması (derece). */
	static final double AHEAD_DEG = 30;
	/** Radar yönü belliyse gidiş yönüyle en fazla bu kadar farklı olabilir. */
	static final double DIR_DEG = 75;

	/**
	 * Gidiş yönündeki en yakın radar (en fazla maxM metre). heading &lt; 0 (duruyor / yön bilinmiyor) ise yalnız
	 * çok yakındaki (250 m) en yakın radar. Yönü belli radar ters yöndeki trafiği ölçüyorsa sayılmaz.
	 */
	public static Ahead ahead(double lat, double lon, double heading, List<Cam> cams, int maxM) {
		Cam best = null;
		double bestD = Double.MAX_VALUE;
		double dLat = maxM / 110_540d, dLon = maxM / (Math.cos(Math.toRadians(lat)) * 111_320d);
		for (Cam c : cams) {
			if ((Math.abs(c.lat() - lat) > dLat) || (Math.abs(c.lon() - lon) > dLon)) continue;
			double d = dist(lat, lon, c.lat(), c.lon());
			if (d > maxM) continue;
			if (heading < 0) {
				if (d > 250) continue;
			} else {
				// Çok yakındayken (radarın üstü) açı anlamsızlaşır: 40 m içinde yönden bağımsız
				if ((d > 40) && (angleDiff(heading, bearing(lat, lon, c.lat(), c.lon())) > AHEAD_DEG)) continue;
				if ((c.dir() >= 0) && (angleDiff(heading, c.dir()) > DIR_DEG)) continue;
			}
			if (d < bestD) {
				bestD = d;
				best = c;
			}
		}
		return (best == null) ? null : new Ahead(best, (int) Math.round(bestD));
	}

	/** Gidiş yönünden bağımsız, yakındaki radarlar (en yakın önce). */
	public static List<Ahead> nearby(double lat, double lon, List<Cam> cams, int maxM, int max) {
		List<Ahead> l = new ArrayList<>();
		for (Cam c : cams) {
			double d = dist(lat, lon, c.lat(), c.lon());
			if (d <= maxM) l.add(new Ahead(c, (int) Math.round(d)));
		}
		l.sort((x, y) -> Integer.compare(x.meters(), y.meters()));
		return (l.size() > max) ? new ArrayList<>(l.subList(0, max)) : l;
	}

	// ---- uyarı aşamaları ----

	/**
	 * Her radar için aşamalar bir kez söylenir: hızlıyken 1000 m, sonra 500 m ve 150 m. Radar geçilince
	 * (uzaklık artmaya başlayıp 60 m'yi aşınca) ya da önde başka radar olunca baştan başlar.
	 */
	public static final class Alerter {
		private long camId = Long.MIN_VALUE;
		private int stage; // 0 = hiç, 1 = 1000, 2 = 500, 3 = 150
		private int minSeen = Integer.MAX_VALUE;

		/** @return söylenecek aşama mesafesi (1000 / 500 / 150), yoksa 0. */
		public int update(Ahead a, int speedKmh) {
			if (a == null) return 0;
			if (a.cam().id() != camId) {
				camId = a.cam().id();
				stage = 0;
				minSeen = Integer.MAX_VALUE;
			}
			if (a.meters() < minSeen) minSeen = a.meters();
			else if ((a.meters() > minSeen + 60) && (minSeen < 100)) { // geçildi
				stage = 3;
				return 0;
			}
			int want;
			if (a.meters() <= 150) want = 3;
			else if (a.meters() <= 500) want = 2;
			else if ((a.meters() <= 1000) && (speedKmh >= 70)) want = 1;
			else want = 0;
			if (want > stage) {
				// Bir aşamayı kaçırdıysa (ör. 1000'i görmeden 400'de) yalnız en son aşama söylenir
				stage = want;
				return switch (want) {
					case 1 -> 1000;
					case 2 -> 500;
					default -> 150;
				};
			}
			return 0;
		}

		public void reset() {
			camId = Long.MIN_VALUE;
			stage = 0;
			minSeen = Integer.MAX_VALUE;
		}
	}

	/** Uyarı cümlesi: "500 metre sonra radar, hız sınırı 70". */
	public static String alertText(Ahead a, int stageM, int roadLimit) {
		int lim = (a.cam().limit() > 0) ? a.cam().limit() : roadLimit;
		String what = switch (a.cam().kind()) {
			case 'a' -> "ortalama hız denetimi";
			case 'k' -> "kırmızı ışık kamerası";
			default -> "radar";
		};
		String where = (stageM >= 1000) ? "1 kilometre sonra " : (stageM >= 500) ? (round50(a.meters()) + " metre sonra ")
				: "Dikkat, ";
		return where + what + ((lim > 0) ? (", hız sınırı " + lim) : "");
	}

	private static int round50(int m) {
		return Math.max(50, Math.round(m / 50f) * 50);
	}

	// ---- bulunduğun yol ----

	/**
	 * En yakın yol (25 m içinde). Gidiş yönü belliyse yol parçasının doğrultusu yöne uyanlar öne geçer
	 * (köprü altındaki yan yol yerine üstteki ana yol).
	 */
	public static Road matchRoad(double lat, double lon, double heading, List<Road> roads) {
		Road best = null;
		double bestScore = Double.MAX_VALUE;
		for (Road r : roads) {
			double score = roadScore(r, lat, lon, heading);
			if (score < bestScore) {
				bestScore = score;
				best = r;
			}
		}
		return best;
	}

	/** Konumun yola en kısa uzaklığı (m). */
	public static double roadDist(Road r, double lat, double lon) {
		double best = Double.MAX_VALUE;
		double[] p = r.pts();
		for (int i = 0; i + 3 < p.length; i += 2) best = Math.min(best, distToSeg(lat, lon, p[i], p[i + 1], p[i + 2], p[i + 3]));
		return best;
	}

	/** Yolun konuma uyumu (küçük iyi): uzaklık + doğrultu farkı; 25 m'den uzaksa MAX_VALUE. */
	public static double roadScore(Road r, double lat, double lon, double heading) {
		double best = Double.MAX_VALUE;
		double[] p = r.pts();
		for (int i = 0; i + 3 < p.length; i += 2) {
			double d = distToSeg(lat, lon, p[i], p[i + 1], p[i + 2], p[i + 3]);
			if (d > 25) continue;
			double score = d;
			if (heading >= 0) {
				double b = bearing(p[i], p[i + 1], p[i + 2], p[i + 3]);
				double ad = r.oneway() ? angleDiff(heading, b) : Math.min(angleDiff(heading, b), angleDiff(heading, b + 180));
				if (ad > 60) score += 30; // doğrultu uymuyor: kesişen ya da yan yol
				else score += ad / 6;
			}
			best = Math.min(best, score);
		}
		return best;
	}

	/**
	 * Bulunulan yolu kararlı tutar: GPS sapması kavşakta / paralel yolda (yan yol, bağlantı yolu) her konumda
	 * başka yolu seçtirip hız sınırını oynatıyordu. Mevcut yol hâlâ uyuyorsa ve yeni aday belirgin iyi değilse
	 * kalınır; aday iki konum üst üste öndeyse geçilir; mevcut yol artık uymuyorsa hemen geçilir. Hiç yol
	 * bulunamazsa son yol {@link #HOLD_MS} boyunca tutulur (levha bir anlığına kaybolmasın).
	 */
	public static final class RoadLock {
		static final double MARGIN = 8;
		public static final long HOLD_MS = 8000;
		/** Yoldan bu kadar uzaktaysa tutulmaz (anlık GPS sapması değil, sıçrama). */
		public static final double JUMP_M = 150;
		private Road cur, pending;
		private int hits;
		private long lostAt;

		public Road update(long now, double lat, double lon, double heading, List<Road> roads) {
			Road best = matchRoad(lat, lon, heading, roads);
			double curScore = (cur == null) ? Double.MAX_VALUE : roadScore(cur, lat, lon, heading);
			if (best == null) {
				pending = null;
				if (cur == null) return null;
				// konum yoldan çok uzağa sıçradı (GPS sıçraması / tünel çıkışı / taklit konum): eski yolun sınırı
				// 8 sn boyunca kalıyordu (testte 9000 km öteden 88 sınırı radar göstergesinde göründü)
				if (roadDist(cur, lat, lon) > JUMP_M) {
					cur = null;
					lostAt = 0;
					return null;
				}
				if (lostAt == 0) lostAt = now;
				if (now - lostAt <= HOLD_MS) return cur;
				cur = null;
				return null;
			}
			lostAt = 0;
			if ((cur != null) && (best.id() == cur.id())) {
				pending = null;
				return cur;
			}
			boolean curFits = curScore < Double.MAX_VALUE;
			if ((cur == null) || !curFits) { // ilk yol ya da yoldan çıkıldı (dönüş): hemen geç
				cur = best;
				pending = null;
				return cur;
			}
			if (curScore <= roadScore(best, lat, lon, heading) + MARGIN) { // fark küçük: sapma, kal
				pending = null;
				return cur;
			}
			if ((pending != null) && (pending.id() == best.id())) hits++;
			else {
				pending = best;
				hits = 1;
			}
			if (hits >= 2) {
				cur = best;
				pending = null;
			}
			return cur;
		}

		public void reset() {
			cur = pending = null;
			hits = 0;
			lostAt = 0;
		}
	}

	/** Türkiye'de %10 hoşgörü: sınırın %10'undan (en az 5 km/s) fazlası aşım sayılır. */
	public static boolean overSpeed(int speedKmh, int limit) {
		return (limit > 0) && (speedKmh > limit + Math.max(5, Math.round(limit * 0.1f)));
	}
}
