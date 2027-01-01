package me.aap.fermata.ui.fragment;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Yolda'nın kendi rotası (navigasyon ekranı): yolun çizgisi, süresi, dönüşleri, trafiği ve üstündeki radarlar.
 * Kullanıcının TomTom anahtarı varsa canlı trafikli TomTom, yoksa (ya da yanıt vermezse) açık Valhalla, o da olmazsa OSRM.
 */
public final class YoldaRoute {
	/**
	 * Dönüş: yolun başından kaç metrede, dönüş açısı (sağ +, sol −, 0 düz, 180 U), dönel kavşakta çıkış, yolun (levhada
	 * yazan yerin) adı, otoyol çıkışının numarası ({@code gate}, "K-9") ve şeritler.
	 */
	public record Step(int at, int angle, int exit, String road, boolean arrive, String gate, List<Integer> lanes) {
		public Step(int at, int angle, int exit, String road, boolean arrive) {
			this(at, angle, exit, road, arrive, "", List.of());
		}

		/** Yol üstündeki durağa varış mı. */
		public boolean stop() {
			return angle == STOP;
		}
	}

	/** Durağa varışın {@link Step#angle()} değeri. */
	static final int STOP = 360;

	/** Yol üstündeki durak: adı, yeri, yolun kaçıncı metresinde. */
	public record Stop(String name, double lat, double lon, int at) {
	}

	/** Şeridin yönleri ({@link Step#lanes()}: soldan sağa, bit bit) ve gidilecek şeridin işareti. */
	public static final int LANE_THROUGH = 2, LANE_LEFT = 8, LANE_SLIGHT_LEFT = 16, LANE_SLIGHT_RIGHT = 32, LANE_RIGHT = 64, LANE_UTURN = 256, LANE_GO = 1 << 16;

	/** Sıkışık bölüm (baş ve son metre; ağırlık 1 yavaş, 2 sıkışık; gecikme sn; {@code why}: "", {@link #WORK}, {@link #CLOSED}). */
	public record Jam(int from, int to, int level, int delay, String why) {
		public Jam(int from, int to, int level) {
			this(from, to, level, 0, "");
		}
	}

	static final String WORK = "ROAD_WORK", CLOSED = "ROAD_CLOSURE";

	/** Öndeki yoğunluk: birbirine yakın sıkışık bölümlerin bütünü ({@code delay} kalan gecikme, sn). */
	public record Slow(int from, int to, int delay, String why) {
		String name() {
			return CLOSED.equals(why) ? "kapalı yol" : WORK.equals(why) ? "yol çalışması" : "yavaş trafik";
		}
	}

	/** Söylemeye değer ilk yoğunluk: en az 1 dakika geciktiren, 300 m'den uzun sıkışan ya da nedeni bilinen (yoksa null). */
	@Nullable
	static Slow slow(Plan p, int at) {
		List<Jam> js = new ArrayList<>(p.jams());
		js.sort(java.util.Comparator.comparingInt(Jam::from));
		for (int i = 0; i < js.size(); ) {
			int from = js.get(i).from(), to = js.get(i).to(), heavy = 0;
			double delay = 0;
			String why = "";
			for (; (i < js.size()) && (js.get(i).from() <= to + 300); i++) {
				Jam j = js.get(i);
				to = Math.max(to, j.to());
				int rest = Math.max(0, j.to() - Math.max(at, j.from()));
				if (rest == 0) continue;
				delay += j.delay() * (double) rest / Math.max(1, j.to() - j.from());
				if (j.level() >= 2) heavy += rest;
				if (why.isEmpty()) why = j.why();
			}
			if ((to > at + 50) && ((delay >= 60) || (heavy >= 300) || !why.isEmpty())) return new Slow(from, to, (int) Math.round(delay), why);
		}
		return null;
	}

	/** Yoldayken sorulan sorunun sesli yanıtı: {@code eta} kalan yol ve varış, {@code next} sıradaki dönüş, {@code traffic} öndeki yoğunluk. */
	static String tell(String what, Plan p, int at, @Nullable Stop stop) {
		if ("next".equals(what)) {
			Step s = next(p, at);
			if (s == null) return "Önünde dönüş yok, yolu izle";
			int m = s.at() - at;
			return say(s, (m < 30) ? 0 : YoldaGuide.round(m)) + then(p, s, 14);
		}
		if ("traffic".equals(what)) {
			Slow s = slow(p, at);
			if (s == null) return p.live() ? "Önünde yavaş trafik görünmüyor" : "Bu yol için canlı trafik bilgisi yok";
			String late = (s.delay() >= 60) ? (", yaklaşık " + words(time(s.delay())) + " gecikme") : "";
			if (s.from() > at + 30) return YoldaGuide.spoken(s.from() - at) + " sonra " + s.name() + late;
			return s.name().substring(0, 1).toUpperCase(new Locale("tr")) + s.name().substring(1) + ", " + YoldaGuide.spoken(s.to() - at) + " daha sürüyor" + late;
		}
		int left = Math.max(0, p.meters() - at), sec = seconds(p, at, p.meters());
		String to = (stop == null) ? "" : (stop.name() + " durağına " + YoldaGuide.spoken(Math.max(0, stop.at() - at)) + ", " + words(time(seconds(p, at, stop.at()))) + ". Hedefe ");
		return to + YoldaGuide.spoken(left) + ", " + words(time(sec)) + " kaldı. Varış " + arrive(sec);
	}

	/** "Yolda kaç radar var": kalan radarlar, sıradakinin uzaklığı ve sınırı. */
	static String tellCams(Plan p, int at) {
		Cam first = null;
		int n = 0;
		for (Cam c : p.cams()) {
			if (c.at() <= at) continue;
			n++;
			if ((first == null) || (c.at() < first.at())) first = c;
		}
		if (first == null) return "Yolunun kalanında bilinen radar yok";
		return "Yolunda " + n + " radar var, " + ((n > 1) ? "ilki " : "") + YoldaGuide.spoken(first.at() - at) + " sonra"
				+ ((first.cam().limit() > 0) ? (", sınır " + first.cam().limit()) : "");
	}

	/** "Kaç durak var", "sonraki durak ne": sıradaki durak, yolu ve süresi. */
	static String tellStops(Plan p, int at, List<Stop> l) {
		if (l.isEmpty()) return "Önünde durak yok";
		Stop s = l.get(0);
		return ((l.size() > 1) ? (l.size() + " durağın var. Sıradaki ") : "Sıradaki durak ") + s.name() + ", " + YoldaGuide.spoken(Math.max(0, s.at() - at)) + ", "
				+ words(time(seconds(p, at, s.at()))) + " kaldı";
	}

	/** Kısaltmaları okunur yapar: "1 sa 10 dk" → "1 saat 10 dakika", "300 m" → "300 metre". */
	static String words(String s) {
		return s.replaceAll("\\bsa\\b", "saat").replaceAll("\\bdk\\b\\.?", "dakika").replaceAll("(\\d) ?km\\b", "$1 kilometre").replaceAll("(\\d) ?m\\b", "$1 metre").replace(" 0 dakika", "");
	}

	/** "1,2 km sonra yavaş trafik, +4 dk"; içindeyken "Yavaş trafik, 800 m daha". */
	/** Dar yer için kısası: "Yol çalışması, +4 dk". */
	static String slowShort(Slow s) {
		String n = s.name();
		return n.substring(0, 1).toUpperCase(new java.util.Locale("tr")) + n.substring(1) + ((s.delay() >= 60) ? (", +" + time(s.delay())) : "");
	}

	static String slowText(Slow s, int at) {
		String n = s.name();
		if (s.from() > at + 30) return dist(s.from() - at) + " sonra " + n + ((s.delay() >= 60) ? (", +" + time(s.delay())) : "");
		return n.substring(0, 1).toUpperCase(new java.util.Locale("tr")) + n.substring(1) + ", " + dist(s.to() - at) + " daha";
	}

	/** Haritada dokunulan radar: "Radar, sınır 50 · 1,7 km sonra". */
	public static String camText(Cam c, int at) {
		return ((c.cam().kind() == 'a') ? "Ortalama hız denetimi" : c.cam().label()) + ((c.cam().limit() > 0) ? (", sınır " + c.cam().limit()) : "")
				+ " · " + dist(Math.max(0, c.at() - at)) + " sonra";
	}

	/** Haritada dokunulan yol çalışması ya da kapalı yol: "Yol çalışması, +4 dk · 360 m sonra". */
	public static String jamText(Jam j, int at) {
		return slowShort(new Slow(j.from(), j.to(), j.delay(), j.why())) + " · " + dist(Math.max(0, j.from() - at)) + " sonra";
	}

	/** Yolun üstündeki radar: kaç metrede. */
	public record Cam(YoldaRadarCore.Cam cam, int at) {
	}

	/**
	 * Bir seçenek: {@code pts} enlem, boylam sırayla; {@code cum} her noktanın başa uzaklığı (m); {@code toll} ücretli
	 * bölüm (m; -1 bilinmiyor); {@code via} en uzun gidilen yolun adı.
	 */
	public record Plan(String dest, double[] pts, int[] cum, int meters, int seconds, int delay, boolean live,
										 List<Step> steps, List<Jam> jams, List<Cam> cams, int toll, String via, List<Stop> stops) {
		public Plan(String dest, double[] pts, int[] cum, int meters, int seconds, int delay, boolean live,
								List<Step> steps, List<Jam> jams, List<Cam> cams, int toll, String via) {
			this(dest, pts, cum, meters, seconds, delay, live, steps, jams, cams, toll, via, List.of());
		}

		/** İlk durak (yoksa null). */
		@Nullable
		public Stop stop() {
			return stops.isEmpty() ? null : stops.get(0);
		}

		public Plan(String dest, double[] pts, int[] cum, int meters, int seconds, int delay, boolean live,
								List<Step> steps, List<Jam> jams, List<Cam> cams) {
			this(dest, pts, cum, meters, seconds, delay, live, steps, jams, cams, -1, "");
		}

		/** Ücretli bölümü var mı (köprü ve tünel de sayılır). */
		public boolean paid() {
			return toll > 50;
		}

		public int size() {
			return cum.length;
		}

		Plan with(List<Cam> c) {
			return new Plan(dest, pts, cum, meters, seconds, delay, live, steps, jams, c, toll, via, stops);
		}

		/** Servisin adsız duraklarına sırayla adlarını ver; durak yoksa kendisi. */
		Plan named(List<Stop> names) {
			if (stops.isEmpty()) return this;
			List<Step> l = new ArrayList<>();
			int k = 0;
			for (Step x : steps) l.add((x.stop() && (k < names.size())) ? new Step(x.at(), STOP, 0, names.get(k++).name(), false) : x);
			List<Stop> st = new ArrayList<>();
			for (int i = 0; i < stops.size(); i++) {
				Stop s = names.get(Math.min(i, names.size() - 1));
				st.add(new Stop(s.name(), s.lat(), s.lon(), stops.get(i).at()));
			}
			return new Plan(dest, pts, cum, meters, seconds, delay, live, l, jams, cams, toll, via, st);
		}
	}

	/** Yola oturtulmuş konum: yoldan sapma (m), yolun kaçıncı metresi, hangi parça, o parçanın yönü. */
	public record Snap(double off, int at, int seg, double bearing, double lat, double lon) {
	}

	/** Kullanıcının kapattığı yollar (Navigasyon seçenekleri); mümkün olduğunca kaçınılır. */
	public record Avoid(boolean toll, boolean motorway, boolean ferry) {
		static final Avoid NONE = new Avoid(false, false, false);

		/** Google Haritalar'ın harfleri: t ücretli, h otoyol, f feribot. */
		String letters() {
			return (toll ? "t" : "") + (motorway ? "h" : "") + (ferry ? "f" : "");
		}
	}

	static final String NO_TOLL = "nav_no_toll", NO_MOTORWAY = "nav_no_motorway", NO_FERRY = "nav_no_ferry";

	static Avoid avoid(Context ctx) {
		SharedPreferences p = prefs(ctx);
		return new Avoid(p.getBoolean(NO_TOLL, false), p.getBoolean(NO_MOTORWAY, false), p.getBoolean(NO_FERRY, false));
	}

	/** Yolu aç / kapat; hesaplanmış yollar ve süreler yeniden sorulur. */
	static void setAvoid(Context ctx, String key, boolean on) {
		prefs(ctx).edit().putBoolean(key, on).apply();
		YoldaTraffic.forget();
		YoldaCardMap.forget();
		YoldaLog.add("Yol seçenekleri: kapalı olanlar \"" + avoid(ctx).letters() + "\"");
	}

	private static SharedPreferences prefs(Context ctx) {
		return ctx.getApplicationContext().getSharedPreferences(me.aap.fermata.ui.view.YoldaStyle.PREFS, Context.MODE_PRIVATE);
	}

	private YoldaRoute() {
	}

	// ---- duraklar ----

	/** En çok durak. */
	static final int STOPS = 5;

	/** Yeni durağı yolu en az uzatan yere koyar (kuş uçuşu); ötekilerin sırası bozulmaz. */
	static List<Stop> insert(List<Stop> l, Stop s, double[] from, double[] to) {
		int best = 0;
		double min = Double.MAX_VALUE;
		for (int i = 0; i <= l.size(); i++) {
			double la = (i == 0) ? from[0] : l.get(i - 1).lat(), lo = (i == 0) ? from[1] : l.get(i - 1).lon();
			double la2 = (i == l.size()) ? to[0] : l.get(i).lat(), lo2 = (i == l.size()) ? to[1] : l.get(i).lon();
			double more = YoldaRadarCore.dist(la, lo, s.lat(), s.lon()) + YoldaRadarCore.dist(s.lat(), s.lon(), la2, lo2) - YoldaRadarCore.dist(la, lo, la2, lo2);
			if (more >= min) continue;
			min = more;
			best = i;
		}
		List<Stop> out = new ArrayList<>(l);
		out.add(best, s);
		return out;
	}

	/**
	 * Yolun iki metresi arası kaç saniye: sıkışık yerlerin gecikmesi kendi yerinde sayılır, kalanı uzunluğa bölünür.
	 * Eskiden bütün süre uzunluğa bölünüyordu; öndeki sıkışıklık geçilene dek varış erken görünüyordu.
	 */
	static int seconds(Plan p, int from, int to) {
		from = Math.max(0, from);
		to = Math.min(p.meters(), to);
		if ((to <= from) || (p.meters() <= 0)) return 0;
		double all = 0, in = 0;
		for (Jam j : p.jams()) {
			all += j.delay();
			in += j.delay() * (double) Math.max(0, Math.min(to, j.to()) - Math.max(from, j.from())) / Math.max(1, j.to() - j.from());
		}
		double k = (all <= p.seconds() * .7) ? 1 : (p.seconds() * .7 / all); // iç içe bildirimler süreyi aşmasın
		return (int) Math.round((p.seconds() - all * k) * (to - from) / p.meters() + in * k);
	}

	/** Önde kapalı yol var mı. */
	static boolean closed(Plan p, int at) {
		for (Jam j : p.jams()) if (CLOSED.equals(j.why()) && (j.to() > at)) return true;
		return false;
	}

	// ---- alma ----

	/** Hedefe giden en iyi yol (kart haritaları). Arka planda çağır. */
	public static List<Plan> fetch(Context ctx, String dest, double la, double lo) throws Exception {
		return fetch(ctx, dest, la, lo, -1, 0);
	}

	/** Seçenekler (en çok üç; ilki önerilen). En iyisi ücretliyse ücretsiz bir yol da aranır. Arka planda çağır. */
	public static List<Plan> options(Context ctx, String dest, double la, double lo) throws Exception {
		return options(ctx, dest, la, lo, List.of());
	}

	/** {@code via}: önce uğranacak duraklar, sırayla. */
	static List<Plan> options(Context ctx, String dest, double la, double lo, List<Stop> via) throws Exception {
		double hd = YoldaGuide.heading(); // sürerken: ters yöne yol verilmesin
		List<Plan> l = fetch(ctx, dest, la, lo, hd, 2, via);
		Avoid av = avoid(ctx);
		if (av.toll() || !needsFree(l)) return l;
		try {
			double[] to = {l.get(0).pts()[l.get(0).pts().length - 2], l.get(0).pts()[l.get(0).pts().length - 1]};
			List<Plan> f = ask(ctx, dest, la, lo, to, hd, 0, new Avoid(true, av.motorway(), av.ferry()), via);
			return withFree(l, cams(f));
		} catch (Exception ex) { // ücretsiz seçenek ek bilgi: alınamazsa eldekiler gösterilir
			YoldaLog.add("Rota: ücretsiz yol alınamadı, " + ex.getClass().getSimpleName());
			return l;
		}
	}

	/** {@code heading}: gidilen yön (-1 bilinmiyor; yoldayken ters yöne yol verilmesin), {@code alts}: başka seçenek sayısı. */
	static List<Plan> fetch(Context ctx, String dest, double la, double lo, double heading, int alts) throws Exception {
		return fetch(ctx, dest, la, lo, heading, alts, List.of());
	}

	static List<Plan> fetch(Context ctx, String dest, double la, double lo, double heading, int alts, List<Stop> via) throws Exception {
		double[] to = YoldaRouteRadars.parseLatLon(dest);
		if (to == null) {
			to = YoldaNearby.geocode(dest, la, lo);
			if (to != null) FOUND.put(dest, to);
		}
		if (to == null) throw new java.io.FileNotFoundException("Yer bulunamadı");
		Avoid av = avoid(ctx);
		List<Plan> l = ask(ctx, dest, la, lo, to, heading, alts, av, via);
		return cams(tidy(l, !av.letters().isEmpty()));
	}

	private static List<Plan> cams(List<Plan> in) {
		List<YoldaRadarCore.Cam> cams = YoldaRadar.effectiveCams();
		List<Plan> l = new ArrayList<>();
		for (Plan p : in) l.add(p.with(along(p, cams)));
		return l;
	}

	private static List<Plan> ask(Context ctx, String dest, double la, double lo, double[] to, double heading, int alts, Avoid av, List<Stop> via) throws Exception {
		List<Plan> out = null;
		String key = YoldaTomTom.takeKey(ctx);
		if (key != null) {
			try {
				int[] code = new int[1];
				String u = tomTomUrl(key, la, lo, to[0], to[1], heading, alts, av, via), s = YoldaTomTom.fetch(u, code);
				if (code[0] == 400) s = YoldaTomTom.fetch(simpler(u, !via.isEmpty()), code); // istenen ek bilgilerden biri kabul edilmedi
				YoldaTomTom.onCode(YoldaTomTom.ROUTE, code[0], (code[0] == 200) ? null : s);
				if (code[0] == 200) out = parseTomTom(s, dest);
				else {
					YoldaLog.add("Rota: TomTom yanıt vermedi (" + code[0] + ")");
				}
			} catch (Exception ex) {
				YoldaLog.add("Rota: TomTom'a ulaşılamadı, " + ex.getClass().getSimpleName());
			}
		}
		if ((out == null) || out.isEmpty()) {
			try {
				out = parseValhalla(YoldaInfo.get(valhallaUrl(la, lo, to[0], to[1], heading, via.isEmpty() ? alts : 0, av, via), YoldaInfo.APP_UA), dest);
			} catch (Exception ex) {
				YoldaLog.add("Rota: ilk servis yanıt vermedi, " + ex.getClass().getSimpleName());
			}
		}
		// OSRM ücretli yol bilmez: yalnız son çare
		if (((out == null) || out.isEmpty()) && (heading >= 0)) {
			try {
				out = parseOsrm(YoldaInfo.get(osrmUrl(la, lo, to[0], to[1], via) + bearings(heading, via.size()), YoldaInfo.APP_UA), dest);
			} catch (Exception ex) { // bu yönde yol yok: yönsüz sorulur
				YoldaLog.add("Rota: yönüyle bulunamadı, " + ex.getClass().getSimpleName());
			}
		}
		if ((out == null) || out.isEmpty()) out = parseOsrm(YoldaInfo.get(osrmUrl(la, lo, to[0], to[1], via), YoldaInfo.APP_UA), dest);
		if (out.isEmpty()) throw new java.io.FileNotFoundException("Yol bulunamadı");
		if (!via.isEmpty()) out.replaceAll(p -> p.named(via));
		return out;
	}

	/** Aynı istek en yalın hâliyle: şeritsiz, ücretli yolun yeni adıyla; duraklıysa seçeneksiz. */
	static String simpler(String url, boolean stops) {
		String u = url.replace("&sectionType=lanes", "").replace("&sectionType=tollRoad", "&sectionType=toll");
		return stops ? u.replaceAll("maxAlternatives=\\d+", "maxAlternatives=0") : u;
	}

	/** Çok dolambaçlı seçenekler atılır; yol kapatılmadıysa en hızlısı başa gelir (kapatıldıysa servisin önerdiği). */
	static List<Plan> tidy(List<Plan> in, boolean keepOrder) {
		List<Plan> l = new ArrayList<>(in);
		if (!keepOrder) Collections.sort(l, (a, b) -> Integer.compare(a.seconds(), b.seconds()));
		if (l.isEmpty()) return l;
		for (int i = l.size() - 1; i > 0; i--) for (int k = 0; k < i; k++) if (twin(l.get(k), l.get(i))) {
			l.remove(i);
			break;
		}
		int max = l.get(0).seconds() * 3 / 2 + 600;
		for (int i = l.size() - 1; i > 0; i--) if ((l.get(i).seconds() > max) || (i > 2)) l.remove(i);
		if (!keepOrder) shorter(l);
		return l;
	}

	/** İki seçenek gidene göre aynı yol mu: süresi, ücreti ve uzunluğu bir, yalnız bir iki sokağı ayrı (listede iki kez "24 dk" yazıyordu). */
	static boolean twin(Plan a, Plan b) {
		return (Math.abs(a.seconds() - b.seconds()) < 60) && (Math.abs(a.meters() - b.meters()) <= Math.max(a.meters(), b.meters()) * .03)
				&& (a.toll() == b.toll()) && (same(a, 0, b) >= .97) && (same(b, 0, a) >= .97);
	}

	/** Bir iki dakika kazanmak için kilometrelerce dolaşılmaz: en çok 90 sn geç, en az dörtte bir kısa yol başa gelir. */
	private static void shorter(List<Plan> l) {
		Plan fast = l.get(0), best = fast;
		for (Plan p : l) if ((p.seconds() - fast.seconds() <= 90) && (p.meters() * 4L <= fast.meters() * 3L) && (p.meters() < best.meters())
				&& (p.toll() <= Math.max(0, fast.toll()))) best = p;
		if (best == fast) return;
		l.remove(best);
		l.add(0, best);
	}

	/** Bütün seçenekler belirgin ücretli mi (ücretsizi ayrıca sorulsun). */
	static boolean needsFree(List<Plan> l) {
		if (l.isEmpty() || !l.get(0).paid()) return false;
		for (Plan p : l) if ((p.toll() >= 0) && (p.toll() < l.get(0).toll() / 3)) return false;
		return true;
	}

	/** Ücretsiz (ya da çok daha az ücretli) yolu seçeneklere ekler: en çok üç, ücretsiz olan sonda. */
	static List<Plan> withFree(List<Plan> l, List<Plan> free) {
		if (free.isEmpty() || (free.get(0).toll() < 0) || (free.get(0).toll() >= l.get(0).toll() / 3)) return l;
		List<Plan> out = new ArrayList<>(l.subList(0, Math.min(2, l.size())));
		out.add(free.get(0));
		return out;
	}

	/** Yalnız ilk noktanın yönü verilir (±60°); ötekiler boş. */
	static String bearings(double heading, int stops) {
		return "&bearings=" + (Math.round(heading) % 360) + ",60" + ";".repeat(stops + 1);
	}

	static String osrmUrl(double la, double lo, double la2, double lo2, List<Stop> via) {
		StringBuilder mid = new StringBuilder();
		for (Stop s : via) mid.append(String.format(Locale.ROOT, "%.5f,%.5f;", s.lon(), s.lat()));
		return String.format(Locale.ROOT, "https://router.project-osrm.org/route/v1/driving/%.5f,%.5f;", lo, la)
				+ mid
				+ String.format(Locale.ROOT, "%.5f,%.5f?overview=full&geometries=geojson&steps=true&alternatives=", lo2, la2) + via.isEmpty();
	}

	static String tomTomUrl(String key, double la, double lo, double la2, double lo2, double heading, int alts, Avoid av) throws Exception {
		return tomTomUrl(key, la, lo, la2, lo2, heading, alts, av, List.of());
	}

	static String tomTomUrl(String key, double la, double lo, double la2, double lo2, double heading, int alts, Avoid av, List<Stop> via) throws Exception {
		StringBuilder mid = new StringBuilder();
		for (Stop s : via) mid.append(String.format(Locale.ROOT, "%.5f,%.5f:", s.lat(), s.lon()));
		return String.format(Locale.ROOT, "https://api.tomtom.com/routing/1/calculateRoute/%.5f,%.5f:", la, lo) + mid + String.format(Locale.ROOT, "%.5f,%.5f/json", la2, lo2)
				+ "?traffic=true&travelMode=car&routeType=fastest&maxAlternatives=" + alts + "&instructionsType=text&language=tr-TR"
				+ "&sectionType=traffic&sectionType=tollRoad&sectionType=lanes" + tomTomAvoid(av)
				+ ((heading >= 0) ? ("&vehicleHeading=" + (Math.round(heading) % 360)) : "")
				+ "&key=" + java.net.URLEncoder.encode(key, "UTF-8");
	}

	static String tomTomAvoid(Avoid av) {
		return (av.toll() ? "&avoid=tollRoads" : "") + (av.motorway() ? "&avoid=motorways" : "") + (av.ferry() ? "&avoid=ferries" : "");
	}

	/** Kapatılan yolların Valhalla ayarı. */
	static JSONObject costing(Avoid av) throws Exception {
		JSONObject opt = new JSONObject();
		if (av.toll()) opt.put("use_tolls", 0); // tamamen yasaklanınca köprü yerine denizin çevresini dolaştırıyor
		if (av.motorway()) opt.put("exclude_highways", true);
		if (av.ferry()) opt.put("use_ferry", 0);
		return opt;
	}

	static String valhallaUrl(double la, double lo, double la2, double lo2, double heading, int alts, Avoid av) throws Exception {
		return valhallaUrl(la, lo, la2, lo2, heading, alts, av, List.of());
	}

	static String valhallaUrl(double la, double lo, double la2, double lo2, double heading, int alts, Avoid av, List<Stop> via) throws Exception {
		JSONObject from = new JSONObject().put("lat", la).put("lon", lo), opt = costing(av);
		if (heading >= 0) from.put("heading", Math.round(heading) % 360);
		JSONArray where = new JSONArray().put(from);
		for (Stop s : via) where.put(new JSONObject().put("lat", s.lat()).put("lon", s.lon()));
		JSONObject q = new JSONObject().put("locations", where.put(new JSONObject().put("lat", la2).put("lon", lo2)))
				.put("costing", "auto").put("alternates", alts).put("units", "kilometers").put("directions_type", "maneuvers").put("turn_lanes", true).put("language", "tr-TR")
				.put("costing_options", new JSONObject().put("auto", opt));
		return "https://valhalla1.openstreetmap.de/route?json=" + java.net.URLEncoder.encode(q.toString(), "UTF-8");
	}

	// ---- ayrıştırma (birim testli) ----

	static List<Plan> parseOsrm(String json, String dest) throws Exception {
		JSONObject o = new JSONObject(json);
		List<Plan> out = new ArrayList<>();
		JSONArray rs = o.optJSONArray("routes");
		if (!"Ok".equals(o.optString("code")) || (rs == null)) return out;
		for (int i = 0; (i < rs.length()) && (i < 3); i++) {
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
			Map<String, Double> roads = new HashMap<>();
			JSONArray legs = r.optJSONArray("legs");
			List<Stop> stops = new ArrayList<>();
			for (int l = 0; (legs != null) && (l < legs.length()); l++) {
				if (l > 0) stops.add(halt(st, pts, cum, (int) Math.round(at * total / len)));
				JSONArray ss = legs.getJSONObject(l).optJSONArray("steps");
				for (int k = 0; (ss != null) && (k < ss.length()); k++) {
					JSONObject s = ss.getJSONObject(k), m = s.getJSONObject("maneuver");
					String type = m.optString("type"), mod = m.optString("modifier", "");
					int ang = angle(mod);
					String road = s.optString("name", "").trim();
					if (road.isEmpty()) road = s.optString("ref", "").trim();
					if ("arrive".equals(type) && (l < legs.length() - 1)) continue; // durak
					boolean arrive = "arrive".equals(type), round = type.contains("rotary") || type.contains("roundabout");
					int exit = round ? m.optInt("exit", 0) : 0;
					// yalnız sürücünün bir şey yapacağı yerler: yol adının değişmesi, düz devam ve kavşaktan çıkış satırı sayılmaz
					boolean skip = "depart".equals(type) || type.startsWith("exit r") || (round && (exit == 0))
							|| (!round && !arrive && ((ang == 0) || "new name".equals(type) || "notification".equals(type)
							|| ("continue".equals(type) && (Math.abs(ang) < 90))));
					if (!skip) st.add(new Step((int) Math.round(at * total / len), arrive ? 0 : ang, exit, road, arrive));
					roads.merge(number(s.optString("ref", ""), road), s.optDouble("distance", 0), Double::sum);
					at += s.optDouble("distance", 0);
				}
			}
			out.add(new Plan(dest, pts, cum, total, (int) Math.round(r.optDouble("duration")), 0, false, st, new ArrayList<>(), new ArrayList<>(), -1, longest(roads), stops));
		}
		return out;
	}

	/** Yolun {@code at} metresine durak koyar: dönüşlerin arasına varış satırı girer. */
	private static Stop halt(List<Step> st, double[] pts, int[] cum, int at) {
		int k = 0, i = 0;
		while ((k < st.size()) && (st.get(k).at() <= at)) k++;
		st.add(k, new Step(at, STOP, 0, "", false));
		while ((i < cum.length - 1) && (cum[i] < at)) i++;
		return new Stop("", pts[i * 2], pts[i * 2 + 1], at);
	}

	static List<Plan> parseTomTom(String json, String dest) throws Exception {
		List<Plan> out = new ArrayList<>();
		JSONArray rs = new JSONObject(json).optJSONArray("routes");
		if (rs == null) return out;
		for (int i = 0; (i < rs.length()) && (i < 3); i++) {
			JSONObject r = rs.getJSONObject(i), sum = r.getJSONObject("summary");
			List<double[]> q = new ArrayList<>();
			JSONArray legs = r.getJSONArray("legs");
			List<Integer> ends = new ArrayList<>(); // durakların noktaları
			for (int l = 0; l < legs.length(); l++) {
				if ((l > 0) && !q.isEmpty()) ends.add(q.size() - 1);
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
			Map<String, Double> roads = new HashMap<>();
			for (int k = 0; (in != null) && (k < in.length()); k++) {
				JSONObject s = in.getJSONObject(k);
				String m = s.optString("maneuver"), road = s.optString("street", "").trim();
				if (road.isEmpty() && (s.optJSONArray("roadNumbers") != null) && (s.getJSONArray("roadNumbers").length() > 0))
					road = s.getJSONArray("roadNumbers").getString(0);
				JSONArray nums = s.optJSONArray("roadNumbers");
				roads.merge(number(((nums != null) && (nums.length() > 0)) ? nums.getString(0) : "", road), ((k + 1 < in.length())
						? in.getJSONObject(k + 1).optDouble("routeOffsetInMeters", 0) : len) - s.optDouble("routeOffsetInMeters", 0), Double::sum);
				boolean arrive = m.startsWith("ARRIVE"), round = m.startsWith("ROUNDABOUT");
				int ang = tomTomAngle(m);
				if (!arrive && !round && (ang == 0)) continue;
				String sign = s.optString("signpostText", "").trim(), gate = s.optString("exitNumber", "").trim();
				if (!arrive && !round && !sign.isEmpty() && (m.contains("EXIT") || m.contains("KEEP") || m.contains("MOTORWAY"))) road = sign;
				st.add(new Step((int) Math.round(s.optDouble("routeOffsetInMeters", 0) * total / len), ang,
						round ? parse(s.optString("roundaboutExitNumber", "0")) : 0, road, arrive, (gate.length() <= 7) ? gate : "", List.of()));
			}
			List<Jam> jams = new ArrayList<>();
			JSONArray se = r.optJSONArray("sections");
			int toll = 0;
			for (int k = 0; (se != null) && (k < se.length()); k++) {
				JSONObject s = se.getJSONObject(k);
				int lvl = s.optInt("magnitudeOfDelay", 0), a = s.optInt("startPointIndex", -1), b = s.optInt("endPointIndex", -1);
				if (s.optString("sectionType").startsWith("TOLL") && (a >= 0) && (b > a) && (b < cum.length)) toll += cum[b] - cum[a];
				if ("LANES".equals(s.optString("sectionType")) && (b >= 0) && (b < cum.length)) tomTomLanes(st, s.optJSONArray("lanes"), cum[b]);
				if (!"TRAFFIC".equals(s.optString("sectionType")) || (lvl < 1) || (a < 0) || (b <= a) || (b >= cum.length)) continue;
				{
					String why = s.optString("simpleCategory");
					jams.add(new Jam(cum[a], cum[b], CLOSED.equals(why) ? 3 : Math.min((lvl == 4) ? 2 : 3, lvl), Math.max(0, s.optInt("delayInSeconds", 0)), (WORK.equals(why) || CLOSED.equals(why)) ? why : ""));
				}
			}
			List<Stop> stops = new ArrayList<>();
			for (int k : ends) stops.add(halt(st, pts, cum, cum[k]));
			out.add(new Plan(dest, pts, cum, total, sum.optInt("travelTimeInSeconds"), sum.optInt("trafficDelayInSeconds", 0), true, st, jams, new ArrayList<>(),
					toll, longest(roads), stops));
		}
		return out;
	}

	static List<Plan> parseValhalla(String json, String dest) throws Exception {
		List<Plan> out = new ArrayList<>();
		JSONObject o = new JSONObject(json);
		List<JSONObject> trips = new ArrayList<>();
		if (o.optJSONObject("trip") != null) trips.add(o.getJSONObject("trip"));
		JSONArray al = o.optJSONArray("alternates");
		for (int i = 0; (al != null) && (i < al.length()) && (trips.size() < 3); i++) trips.add(al.getJSONObject(i).getJSONObject("trip"));
		for (JSONObject t : trips) {
			JSONArray legs = t.getJSONArray("legs");
			double[] pts = shape(legs.getJSONObject(0).getString("shape"));
			int[] ends = new int[legs.length()]; // parçaların son noktası
			ends[0] = pts.length / 2 - 1;
			for (int l = 1; l < legs.length(); l++) { // duraklı yol: parçalar uç uca (ortak nokta bir kez)
				double[] more = shape(legs.getJSONObject(l).getString("shape"));
				if (more.length >= 4) {
					int n = pts.length;
					pts = java.util.Arrays.copyOf(pts, n + more.length - 2);
					System.arraycopy(more, 2, pts, n, more.length - 2);
				}
				ends[l] = pts.length / 2 - 1;
			}
			if (pts.length < 4) continue;
			int[] cum = cum(pts);
			List<Step> st = new ArrayList<>();
			Map<String, Double> roads = new HashMap<>();
			double toll = 0;
			JSONArray ms = new JSONArray();
			for (int l = 0, from = 0; l < legs.length(); l++) {
				JSONArray a = legs.getJSONObject(l).getJSONArray("maneuvers");
				for (int k = 0; k < a.length(); k++) {
					JSONObject m = a.getJSONObject(k);
					if ((l < legs.length() - 1) && (k == a.length() - 1)) continue; // durağa varış aşağıda eklenir
					ms.put(m.put("begin_shape_index", from + m.optInt("begin_shape_index")));
				}
				from = ends[l];
			}
			for (int k = 0; k < ms.length(); k++) {
				JSONObject m = ms.getJSONObject(k);
				int type = m.optInt("type"), ang = valhallaAngle(type), exit = (type == 26) ? Math.max(1, m.optInt("roundabout_exit_count", 1)) : 0;
				double km = m.optDouble("length", 0);
				if (m.optBoolean("toll")) toll += km * 1000;
				JSONArray names = m.optJSONArray("street_names");
				String name = "", num = "";
				for (int i = 0; (names != null) && (i < names.length()); i++) {
					String n = names.getString(i).trim();
					if (NUMBER.matcher(n).matches()) num = num.isEmpty() ? n : num;
					else if (name.isEmpty()) name = n;
				}
				roads.merge(number(num, name), km, Double::sum);
				boolean arrive = (type >= 4) && (type <= 6);
				if (!arrive && (ang == 0) && (exit == 0)) continue;
				// kavşak ve ayrımlarda levhada yazan yer, sokakta sokağın adı söylenir
				String sign = ((type >= 18) && (type <= 24)) ? toward(m.optJSONObject("sign")) : "";
				// dönel kavşağın kendi adı yok: çıkılan yolun adı bir sonraki satırda
				if ((exit > 0) && (k + 1 < ms.length()) && (ms.getJSONObject(k + 1).optJSONArray("street_names") != null)
						&& (ms.getJSONObject(k + 1).getJSONArray("street_names").length() > 0)) name = ms.getJSONObject(k + 1).getJSONArray("street_names").getString(0);
				int at = cum[Math.max(0, Math.min(cum.length - 1, m.optInt("begin_shape_index")))];
				JSONArray no = (m.optJSONObject("sign") == null) ? null : m.getJSONObject("sign").optJSONArray("exit_number_elements");
				String gate = ((no == null) || (no.length() == 0)) ? "" : no.getJSONObject(0).optString("text").trim();
				st.add(new Step(at, arrive ? 0 : ang, exit, !sign.isEmpty() ? sign : !name.isEmpty() ? name : num, arrive, (gate.length() <= 7) ? gate : "",
						valhallaLanes(m.optJSONArray("lanes"))));
			}
			JSONObject sum = t.getJSONObject("summary");
			List<Stop> stops = new ArrayList<>();
			for (int l = 0; l < legs.length() - 1; l++) stops.add(halt(st, pts, cum, cum[ends[l]]));
			out.add(new Plan(dest, pts, cum, cum[cum.length - 1], (int) Math.round(sum.getDouble("time")), 0, false, st, new ArrayList<>(),
					new ArrayList<>(), (int) Math.round(toll), longest(roads), stops));
		}
		return out;
	}

	/** "O-4", "D-100", "E80", "34-11" gibi yol numarası. */
	private static final java.util.regex.Pattern NUMBER = java.util.regex.Pattern.compile("[A-ZÇĞİÖŞÜ]{0,2}-?\\d[\\d\\-./]*");

	/** Uzun yolun kısa adı: otoyol ve devlet yolunun numarası, yoksa adı. */
	private static String number(String ref, String name) {
		String r = ref.split(";")[0].trim();
		return ((r.startsWith("O") || r.startsWith("D")) && (r.length() <= 7)) ? r : name;
	}

	/** En çok gidilen yolun adı (adsız bölümler sayılmaz). */
	static String longest(Map<String, Double> roads) {
		String best = "";
		double max = 0;
		for (Map.Entry<String, Double> e : roads.entrySet()) {
			if (e.getKey().isEmpty() || (e.getValue() <= max)) continue;
			max = e.getValue();
			best = e.getKey();
		}
		return best;
	}

	/** Valhalla'nın şeritleri: yönleri bizimkiyle aynı bitler; gidilecek şerit işaretlenir. Hepsi aynıysa boş (bilgi vermez). */
	static List<Integer> valhallaLanes(@Nullable JSONArray a) {
		List<Integer> l = new ArrayList<>();
		if ((a == null) || (a.length() < 2) || (a.length() > 9)) return l;
		boolean active = false;
		for (int i = 0; i < a.length(); i++) active |= a.optJSONObject(i).optInt("active") > 0;
		int go = 0;
		for (int i = 0; i < a.length(); i++) {
			JSONObject o = a.optJSONObject(i);
			int on = o.optInt(active ? "active" : "valid"), d = lane(o.optInt("directions"));
			if (on > 0) go++;
			l.add(d | ((on > 0) ? LANE_GO : 0));
		}
		return ((go == 0) || (go == l.size())) ? new ArrayList<>() : l;
	}

	/** Keskin dönüşler dönüş, katılma şeridi düz sayılır. */
	private static int lane(int d) {
		if ((d & 4) != 0) d |= LANE_LEFT;
		if ((d & 128) != 0) d |= LANE_RIGHT;
		if ((d & (512 | 1024)) != 0) d |= LANE_THROUGH;
		d &= LANE_THROUGH | LANE_LEFT | LANE_SLIGHT_LEFT | LANE_SLIGHT_RIGHT | LANE_RIGHT | LANE_UTURN;
		return (d == 0) ? LANE_THROUGH : d;
	}

	private static int lane(String s) {
		if (s.contains("U_TURN")) return LANE_UTURN;
		if (s.equals("SLIGHT_LEFT")) return LANE_SLIGHT_LEFT;
		if (s.equals("SLIGHT_RIGHT")) return LANE_SLIGHT_RIGHT;
		return s.endsWith("LEFT") ? LANE_LEFT : s.endsWith("RIGHT") ? LANE_RIGHT : LANE_THROUGH;
	}

	/** TomTom'un şerit bölümü {@code end} metrede bitiyor: hemen ardındaki dönüşe yazılır. */
	private static void tomTomLanes(List<Step> st, @Nullable JSONArray a, int end) {
		if ((a == null) || (a.length() < 2) || (a.length() > 9)) return;
		List<Integer> l = new ArrayList<>();
		int go = 0;
		for (int i = 0; i < a.length(); i++) {
			JSONObject o = a.optJSONObject(i);
			JSONArray d = o.optJSONArray("directions");
			int v = 0;
			for (int k = 0; (d != null) && (k < d.length()); k++) v |= lane(d.optString(k));
			String f = o.optString("follow", "");
			if (!f.isEmpty()) {
				v |= LANE_GO;
				go++;
			}
			l.add(((v & ~LANE_GO) == 0) ? (v | LANE_THROUGH) : v);
		}
		if ((go == 0) || (go == l.size())) return;
		for (int i = 0; i < st.size(); i++) {
			Step s = st.get(i);
			if (s.at() < end - 60) continue;
			if (!s.arrive() && (s.at() - end < 400)) st.set(i, new Step(s.at(), s.angle(), s.exit(), s.road(), false, s.gate(), l)); // son bölüm kazanır: dönüşe en yakını
			return;
		}
	}

	/** Levhadaki yönler: en çok ikisi ("Beşiktaş / Karaköy"). */
	private static String toward(@Nullable JSONObject sign) throws Exception {
		JSONArray a = (sign == null) ? null : sign.optJSONArray("exit_toward_elements");
		StringBuilder b = new StringBuilder();
		for (int i = 0; (a != null) && (i < a.length()) && (i < 2); i++) b.append((i > 0) ? " / " : "").append(a.getJSONObject(i).optString("text").trim());
		return b.toString();
	}

	static int valhallaAngle(int type) {
		return switch (type) {
			case 9, 18, 20, 23 -> 45;
			case 10 -> 90;
			case 11 -> 135;
			case 12, 13 -> 180;
			case 14 -> -135;
			case 15 -> -90;
			case 16, 19, 21, 24 -> -45;
			default -> 0;
		};
	}

	/** Sıkıştırılmış çizgi (Google biçimi, 6 basamak) → enlem, boylam sırayla. */
	static double[] shape(String s) {
		double[] out = new double[s.length() + 2];
		int n = 0, i = 0;
		long[] v = new long[2];
		while (i < s.length()) {
			for (int k = 0; k < 2; k++) {
				long r = 0;
				int sh = 0, b;
				do {
					if (i >= s.length()) return java.util.Arrays.copyOf(out, n); // yarım kalmış yanıt
					b = s.charAt(i++) - 63;
					r |= (long) (b & 31) << sh;
					sh += 5;
				} while (b >= 32);
				v[k] += ((r & 1) != 0) ? ~(r >> 1) : (r >> 1);
			}
			out[n++] = v[0] / 1e6;
			out[n++] = v[1] / 1e6;
		}
		return java.util.Arrays.copyOf(out, n);
	}

	/** Sürülen yolun kalanı ({@code at} metreden sonrası) ne kadar {@code p} üstünde: 0..1. Trafik yoklamasında aynı yolu tanır. */
	static double same(Plan old, int at, Plan p) {
		int n = 40, on = 0;
		for (int i = 0; i < n; i++) {
			if (runs(p, at(old, at + (old.meters() - at) * (i + .5) / n))) on++;
		}
		return on / (double) n;
	}

	/** Öndeki 3 km birebir aynı mı: sürülen yolun yerine yalnız aynı dönüşleri olan yol sessizce geçebilir. */
	static boolean ahead(Plan old, int at, Plan p) {
		double end = Math.min(old.meters(), at + 3000);
		for (double m = at + 60; m < end; m += 40) if (!runs(p, at(old, m))) return false;
		return true;
	}

	/** Yol bu noktadan aynı yöne geçiyor mu ({@code q}: enlem, boylam, yön): bölünmüş yolun karşı şeridi sayılmaz. */
	private static boolean runs(Plan p, double[] q) {
		Snap s = track(p, q[0], q[1], q[2], 0, Integer.MAX_VALUE, 0, -1);
		return (s.off() < 35) && (YoldaRadarCore.angleDiff(s.bearing(), q[2]) < 60);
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
		if (s.stop()) return "Durağa varıyorsun";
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
				+ (s.arrive() ? "hedefindesin" : s.stop() ? "durağındasın" : (v.substring(0, 1).toLowerCase(new Locale("tr")) + v.substring(1)));
		else if (s.arrive()) return "Hedefine vardın";
		else if (s.stop()) return s.road().isEmpty() ? "Durağına vardın" : ("Durağına vardın, " + s.road());
		return (s.arrive() || s.road().isEmpty()) ? v : (v + ", " + s.road());
	}

	// ---- varış ----

	/** Adla aranıp bulunan hedeflerin yeri (son 40). */
	private static final Map<String, double[]> FOUND = Collections.synchronizedMap(new java.util.LinkedHashMap<>(16, .75f, true) {
		@Override
		protected boolean removeEldestEntry(Map.Entry<String, double[]> e) {
			return size() > 40;
		}
	});

	/** Hedefin kendi yeri, yolun bittiği yerden ayrıysa (12-400 m); değilse ya da bilinmiyorsa null. */
	@Nullable
	public static double[] target(Plan p) {
		if ((p.dest() == null) || (p.size() < 2)) return null;
		double[] t = YoldaRouteRadars.parseLatLon(p.dest());
		if (t == null) t = FOUND.get(p.dest());
		if (t == null) return null;
		int m = away(p, t);
		return ((m >= 12) && (m <= 400)) ? t : null;
	}

	private static int away(Plan p, double[] t) {
		int n = p.pts().length;
		return (int) Math.round(YoldaRadarCore.dist(p.pts()[n - 2], p.pts()[n - 1], t[0], t[1]));
	}

	/** Hedef yolun hangi yanında: "sağ tarafta", "sol tarafta" ya da "" (önünde, dibinde ya da bilinmiyor). */
	static String side(Plan p) {
		double[] t = target(p), q = p.pts();
		if (t == null) return "";
		int n = q.length;
		double la = q[n - 2], lo = q[n - 1], k = Math.cos(Math.toRadians(la)), dx = 0, dy = 0;
		for (int i = n - 4; i >= 0; i -= 2) { // son metrelerin yönü: tek bir kısa parça yanıltmasın
			dx = (lo - q[i + 1]) * k;
			dy = la - q[i];
			if (YoldaRadarCore.dist(q[i], q[i + 1], la, lo) >= 15) break;
		}
		double len = Math.hypot(dx, dy), tx = (t[1] - lo) * k, ty = t[0] - la, far = Math.hypot(tx, ty);
		if ((len == 0) || (far == 0)) return "";
		double right = (tx * dy - ty * dx) / len;
		return (Math.abs(right) < far * .5) ? "" : (right > 0) ? "sağ tarafta" : "sol tarafta";
	}

	/** Varınca söylenir: "Hedefine vardın, sağ tarafta"; yol hedefe dek gitmiyorsa kalan metreyle. */
	static String arrived(Plan p) {
		double[] t = target(p);
		String s = side(p);
		if (t == null) return "Hedefine vardın";
		int m = away(p, t);
		if (m >= 60) return "Yolun sonundasın, hedefin " + Math.round(m / 10f) * 10 + " metre " + (s.isEmpty() ? "ileride" : s);
		return s.isEmpty() ? "Hedefine vardın" : ("Hedefine vardın, " + s);
	}

	/** Dönüşün hemen ardındaki dönüş: ", ardından hemen sola dön" (yakın değilse ""): ikisi birlikte söylenir. */
	static String then(Plan p, Step s, double speed) {
		if (s.arrive() || s.stop()) return "";
		Step t = next(p, s.at());
		if ((t == null) || (t.at() - s.at() > Math.max(120, Math.min(250, speed * 9)))) return "";
		if (t.arrive()) return side(p).isEmpty() ? ", ardından hedefindesin" : (", ardından hedefin " + side(p));
		if (t.stop()) return ", ardından durağındasın";
		String v = verb(t);
		return ", ardından hemen " + v.substring(0, 1).toLowerCase(new Locale("tr")) + v.substring(1);
	}

	/** Adım listesinin satırı: {"Sağa dön", "350 m sonra · Çınar Caddesi · çıkış K-9"}; {@code from}: önceki dönüşün metresi. */
	static String[] line(Step s, int from) {
		StringBuilder b = new StringBuilder(dist(Math.max(0, s.at() - from))).append(" sonra");
		if (!s.gate().isEmpty()) b.append(" · çıkış ").append(s.gate());
		if (!s.road().isEmpty() && !s.arrive()) b.append(" · ").append(s.road());
		return new String[]{s.arrive() ? "Hedef" : s.stop() ? "Durak" : verb(s), b.toString()};
	}

	/** "850 m", "2,4 km", "18 km". */
	public static String dist(int m) {
		if (m < 995) return Math.max(0, (m >= 100) ? (Math.round(m / 10f) * 10) : (Math.round(m / 5f) * 5)) + " m";
		return String.format(new Locale("tr"), (m < 10_000) ? "%.1f km" : "%.0f km", m / 1000f);
	}

	/** "24 dk", "1 sa 10 dk". */
	public static String time(int sec) {
		int m = Math.max(1, Math.round(sec / 60f));
		return (m >= 60) ? ((m / 60) + " sa " + (m % 60) + " dk") : (m + " dk");
	}

	/** Şimdi yola çıkılırsa varış saati. */
	public static String arrive(int sec) {
		return clock(System.currentTimeMillis() + sec * 1000L);
	}

	static String clock(long ms) {
		return new java.text.SimpleDateFormat("HH:mm", Locale.ROOT).format(new java.util.Date(ms));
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

	/** Durağa daha varılmadı: konum yolun duraktan sonrasına oturmaz (gidiş ve dönüş aynı sokaktaysa karışıyordu). */
	static Snap snapBefore(Plan p, double la, double lo, int near, int stop) {
		Snap s = (near < 0) ? null : snap(p, la, lo, Math.max(0, near - 150), Math.min(near + 1500, stop));
		return ((s != null) && (s.off() <= 45)) ? s : snap(p, la, lo, 0, stop);
	}

	/**
	 * Süren aracı yola oturt: yakınlık, gidiş yönü ({@code head} -1: bilinmiyor) ve son yerden ({@code near} -1: yeni yol)
	 * bu yana gidilmiş olabilecek yol ({@code run}) birlikte tartılır. Karşı şerit ve ileride yeniden geçilecek yer yanıltmaz.
	 */
	static Snap track(Plan p, double la, double lo, double head, int near, double run, int cap) {
		Snap s = null;
		if (near >= 0) {
			s = track(p, la, lo, head, Math.max(0, near - 80), Math.min(cap, near + 1500 + (int) run), near, run);
			if (s.off() <= 45) return s;
		}
		Snap all = track(p, la, lo, head, 0, cap, near, -1);
		if (s == null) return all;
		boolean way = (head < 0) || (YoldaRadarCore.angleDiff(all.bearing(), head) < 60); // yola başka yerden ancak kendi yönünde girilir
		return ((all.off() <= 45) && way) ? all : (s.off() <= all.off() + 10) ? s : all;
	}

	/** @param run eksi: bütün yolda ara, uzaklık az sayılır */
	private static Snap track(Plan p, double la, double lo, double head, int from, int to, int near, double run) {
		double kx = Math.cos(Math.toRadians(la)) * 111_320d, ky = 110_540d, best = Double.MAX_VALUE, bt = 0, bd = 0;
		int bi = 0, n = p.cum().length;
		int[] cum = p.cum();
		double[] q = p.pts();
		for (int i = 0; i < n - 1; i++) {
			if ((cum[i + 1] < from) || (cum[i] > to)) continue;
			double ax = (q[i * 2 + 1] - lo) * kx, ay = (q[i * 2] - la) * ky, bx = (q[i * 2 + 3] - lo) * kx, by = (q[i * 2 + 2] - la) * ky;
			double dx = bx - ax, dy = by - ay, l2 = dx * dx + dy * dy, t = (l2 == 0) ? 0 : Math.max(0, Math.min(1, -(ax * dx + ay * dy) / l2));
			double span = cum[i + 1] - cum[i];
			if (span > 0) t = Math.max(Math.min(1, (from - cum[i]) / span), Math.min(t, Math.max(0, (to - cum[i]) / span))); // uzun parçanın penceredeki bölümü
			double d = Math.hypot(ax + dx * t, ay + dy * t), c = d, m = cum[i] + span * t;
			if ((head >= 0) && (l2 > 0)) {
				double diff = YoldaRadarCore.angleDiff((Math.toDegrees(Math.atan2(dx, dy)) + 360) % 360, head);
				c += (diff > 110) ? 50 : (diff > 60) ? 20 : 0;
			}
			if (near < 0) c += Math.min(15, m * .01); // yeni yolda araç başa yakındır
			else if (run < 0) c += Math.min(20, Math.abs(m - near) * .004);
			else if (m > near + run + 40) c += Math.min(45, (m - near - run - 40) * .06);
			else if (m < near - 15) c += Math.min(45, (near - 15 - m) * .3);
			if (c < best) {
				best = c;
				bi = i;
				bt = t;
				bd = d;
			}
		}
		if (best == Double.MAX_VALUE) return snap(p, la, lo, 0, to);
		double sla = q[bi * 2] + (q[bi * 2 + 2] - q[bi * 2]) * bt, slo = q[bi * 2 + 1] + (q[bi * 2 + 3] - q[bi * 2 + 1]) * bt;
		return new Snap(bd, (int) Math.round(cum[bi] + (cum[bi + 1] - cum[bi]) * bt), bi,
				YoldaRadarCore.bearing(q[bi * 2], q[bi * 2 + 1], q[bi * 2 + 2], q[bi * 2 + 3]), sla, slo);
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
