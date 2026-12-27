package me.aap.fermata.ui.fragment;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.Locale;

import me.aap.fermata.ui.view.YoldaStyle;

/**
 * TomTom Snap to Roads ile hız sınırı (isteğe bağlı): kullanıcı Menü'den kendi ücretsiz TomTom anahtarını girerse,
 * haritada (OSM) sınırı yazılı olmayan yollarda son GPS noktaları TomTom'a gönderilir, bulunulan yol parçasının
 * sınırı alınır. Sıra: OSM'de yazılı sınır, sonra TomTom, en son tahmin. Ücretsiz kota (günde 2.500 istek) aşılmasın:
 * en çok 20 sn ve 400 m'de bir, günde en çok 2.000 istek; sonuç 5 dk / 600 m geçerli, kalıcı saklanmaz.
 * Anahtar yalnız bu telefonda saklanır.
 */
public final class YoldaTomTom {
	static final String KEY = "tomtom_key";
	static final int DAILY_MAX = 2000;
	static final long MIN_GAP_MS = 20_000, VALID_MS = 5 * 60_000L, BACKOFF_429_MS = 60 * 60_000L;
	static final double MIN_MOVE_M = 400, VALID_M = 600, POINT_GAP_M = 25;
	static final String FIELDS = "{projectedPoints{properties{routeIndex,snapResult}},route{properties{id,speedLimits{value,unit,type}}}}";

	private static final java.util.concurrent.ExecutorService NET = java.util.concurrent.Executors.newSingleThreadExecutor();
	/** Son noktalar: {lat, lon, yön}. */
	private static final ArrayDeque<double[]> pts = new ArrayDeque<>();
	private static volatile int limit;
	private static volatile long limitAt, lastAskAt, backoffUntil;
	/** Son yanıt (sınır yoksa da): zamanı (duvar saati), değeri (0: bu yolda yok) ve sorulan nokta. */
	private static volatile long answerAt;
	private static volatile int answerVal;
	private static volatile double answerLat = Double.NaN, answerLon = Double.NaN;
	/** Harita ile TomTom çelişiyor: elde geçerli bir sınır olsa da bu yol için yeniden sorulur. */
	static volatile boolean recheck;

	/**
	 * Bulunulan yol için TomTom'un yanıtı: yol {@code roadSince}'ten (duvar saati) sonra sorulup yanıtlandıysa ve
	 * sorulan noktaya yakınsa değeri (0: bu yolda sınır yok), yoksa -1 (bu yol için bilinmiyor).
	 */
	public static int answerFor(long roadSince, double la, double lo) {
		long at = answerAt;
		if ((at == 0) || (at <= roadSince) || !valid(System.currentTimeMillis(), at, YoldaRadarCore.dist(answerLat, answerLon, la, lo))) return -1;
		return answerVal;
	}

	/**
	 * Hız sınırının dayanağı (araç günlüğü 21 Ara 20:51: TomTom 82 derken haritada yazılı 50'li yola geçildi,
	 * bir dakika boyunca "102 / 50" diye yanlış bip çaldı). Döner: {sınır, tahmin mi (1/0), TomTom'a yeniden sor (1/0)}.
	 *
	 * @param osm      haritadaki sınır (0: yok)
	 * @param osmEst   haritadaki sınır yol türünden tahmin mi
	 * @param ttCur    elde geçerli TomTom sınırı (0: yok; başka yol için sorulmuş olabilir)
	 * @param ttRoad   bu yol için TomTom yanıtı: -1 bilinmiyor, 0 sınır yok, &gt;0 sınır
	 */
	static int[] resolve(int osm, boolean osmEst, int ttCur, int ttRoad) {
		if ((osm == 0) || osmEst) { // haritada yazılı değil: varsa TomTom (eskisi gibi)
			if (ttCur > 0) return new int[]{ttCur, 0, 0};
			return new int[]{osm, (osm > 0) ? 1 : 0, 0};
		}
		if (ttRoad > 0) return new int[]{ttRoad, 0, 0}; // TomTom bu yol için yanıtladı: çelişirse o geçerli
		if (ttRoad == 0) return new int[]{osm, 0, 0}; // TomTom'da bu yolda sınır yok: harita
		// bu yol için TomTom bilinmiyor; elde başka değer varsa çelişki: emin olunana dek bip yok, yeniden sorulur
		if ((ttCur > 0) && (ttCur != osm)) return new int[]{osm, 1, 1};
		return new int[]{osm, 0, 0};
	}
	/** Art arda bağlantı hatası sayısı (başarıda sıfırlanır). */
	private static volatile int netFails;

	/**
	 * Bağlantı hatasından sonra bekleme: 1, 2, 4, 8 dk, en çok 10 dk. İnternet yokken her dakika denenip günlük
	 * yarım saat "TomTom'a ulaşılamadı" ile doluyordu (araç günlüğü 18 Ara).
	 */
	static long netBackoffMs(int fails) {
		if (fails <= 0) return 0;
		return Math.min(10 * 60_000L, 60_000L << Math.min(fails - 1, 4));
	}
	private static volatile double limitLat, limitLon, askLat = Double.NaN, askLon;
	private static volatile boolean asking;
	/** Anahtar geçersiz çıktı (401): yeniden girilene ya da Hesaplar sayfasında yeniden denenene kadar sorulmaz. */
	static volatile boolean keyBad;

	/**
	 * Anahtarın hizmetleri ayrı ayrı açılıp kapanır: birinin izni yoksa (403) yalnız o durur. Önceden tek bir 403
	 * bütün anahtarı "geçersiz" sayıyordu, hız sınırı çalışırken bile (kullanıcı bildirimi 27 Ara).
	 */
	public static final int LIMIT = 0, ROUTE = 1, FLOW = 2;
	private static final long OFF_403_MS = 6 * 60 * 60_000L;
	/** Son yanıt (0 henüz sorulmadı) ve hizmetin yeniden sorulacağı zaman (duvar saati). */
	private static final int[] state = new int[3];
	private static final long[] offUntil = new long[3];
	private static volatile long checkedAt;
	private static volatile boolean checking;

	/** Yeni açılan anahtar TomTom'da geç etkinleşebiliyor: geçersiz sayılan anahtar yarım saatte bir yeniden denenir. */
	private static final long BAD_RETRY_MS = 30 * 60_000L;
	private static volatile long badAt;
	/** Son denemede internet yoktu. */
	private static volatile boolean offline;
	/** Art arda hız sınırına (429) takılma sayısı ve buna göre bekleme: anlık yoğunlukta kısa, sürerse uzun. */
	private static final int[] hits = new int[3];
	private static final long[] WAIT_429 = {20_000L, 60_000L, 5 * 60_000L, BACKOFF_429_MS};

	static boolean can(int service) {
		long now = System.currentTimeMillis();
		return (!keyBad || (now - badAt >= BAD_RETRY_MS)) && (now >= backoffUntil) && (now >= offUntil[service]);
	}

	/**
	 * Bir hizmetin yanıtı: 401 anahtarı, 403 yalnız o hizmeti 6 saat kapatır. Hız sınırı (429 ya da "over" diyen 403) önce
	 * 20 sn, sürerse 1 dk, 5 dk, 1 saat bekletir: tek bir anlık yoğunluk trafiği bir saat söndürmesin.
	 */
	public static synchronized void onCode(int service, int code, @Nullable String body) {
		long now = System.currentTimeMillis();
		if ((code == 403) && (body != null) && body.toLowerCase(Locale.ROOT).contains("over ")) code = 429;
		if (code == 401) badAt = now;
		if (code == 200) keyBad = false;
		if ((code == 401) && !keyBad) {
			keyBad = true;
			YoldaLog.add("TomTom anahtarı geçersiz (401): " + detail(body));
		} else if (((code == 403) || (code == 429)) && (state[service] != code)) {
			YoldaLog.add("TomTom " + NAMES[service] + ": " + ((code == 403) ? "bu anahtarda izni yok (403) " : "istek sınırına takıldı (429) ") + detail(body));
		}
		if (code == 403) offUntil[service] = now + OFF_403_MS;
		else if ((code == 429) && (now >= offUntil[service])) offUntil[service] = now + WAIT_429[Math.min(hits[service]++, WAIT_429.length - 1)];
		else if (code == 200) {
			offUntil[service] = 0;
			hits[service] = 0;
		}
		if ((code == 200) || (code == 401) || (code == 403) || (code == 429)) state[service] = code;
	}

	private static final String[] NAMES = {"hız sınırı", "yol tarifi", "trafik renkleri"};

	/** Sunucunun açıklaması, kısa ve anahtarsız. */
	private static String detail(@Nullable String body) {
		if (body == null) return "";
		int i = body.indexOf("\"message\":\"");
		String s = (i >= 0) ? body.substring(i + 11).split("\"")[0] : body.replaceAll("<[^>]*>", " ");
		s = s.replaceAll("[A-Za-z0-9]{24,}", "…").replaceAll("\\s+", " ").trim();
		return (s.length() > 100) ? s.substring(0, 100) : s;
	}

	/** Hesaplar satırı: ne çalışıyor, neyin izni yok. */
	static String summary() {
		if (keyBad) return "Anahtar geçersiz: TomTom tanımadı";
		String no = names(403), over = names(429);
		if (!no.isEmpty()) return "İzni yok: " + no;
		if (!over.isEmpty()) return "Anahtar geçerli, istek sınırına takıldı: " + over;
		if (names(200).isEmpty()) return checking ? "Deneniyor…" : offline ? "Kayıtlı, internet olmadığı için denenemedi" : "Kayıtlı, henüz denenmedi";
		return "Anahtar geçerli, çalışıyor";
	}

	/** Hizmetin ekrandaki adı ve şu anki durumu (Hesaplar sayfası): anahtarın geçerli olup olmadığı buradan görülür. */
	static String title(int service) {
		return (service == LIMIT) ? "Hız sınırı" : (service == ROUTE) ? "Yol tarifi ve trafik süresi" : "Haritada trafik renkleri";
	}

	static String status(int service) {
		if (keyBad) return "Çalışmıyor: anahtar geçersiz";
		long left = offUntil[service] - System.currentTimeMillis();
		return switch (state[service]) {
			case 200 -> "Çalışıyor";
			case 403 -> "İzni yok: TomTom sayfasında anahtarına " + PRODUCTS[service] + " ürününü ekle";
			case 429 -> (left <= 0) ? "İstek sınırına takılmıştı, yeniden denenecek"
					: "İstek sınırına takıldı, " + ((left < 60_000) ? "birazdan" : ((left + 59_999) / 60_000) + " dk sonra") + " yeniden denenir";
			default -> checking ? "Deneniyor…" : offline ? "Denenemedi, internet yok" : "Henüz denenmedi";
		};
	}

	static boolean bad(int service) {
		return keyBad || (state[service] == 403);
	}

	private static final String[] PRODUCTS = {"Snap to Roads", "Routing", "Traffic Flow"};

	/** Son deneme, bugünkü istekler ve kayıtlı anahtarın sonu (yalnız ekranda; günlüğe yazılmaz). */
	static String facts(Context ctx) {
		SharedPreferences p = prefs(ctx);
		String k = p.getString(KEY, "").trim();
		return ((checkedAt == 0) || offline ? "" : "Son deneme " + new java.text.SimpleDateFormat("HH:mm", Locale.ROOT).format(new java.util.Date(checkedAt)) + " · ")
				+ "bugün " + countToday(p, false) + " istek · " + keyNote(k);
	}

	static String keyNote(String k) {
		return "anahtar …" + k.substring(Math.max(0, k.length() - 4)) + ((k.length() == 32) ? "" : ", " + k.length() + " karakter (olması gereken 32)");
	}

	/** Yapıştırırken araya giren boşluk, satır sonu ve tırnaklar atılır. */
	static String clean(@Nullable String key) {
		return (key == null) ? "" : key.replaceAll("[\\s\"'\u200B\u00A0]", "");
	}

	/** Kırmızı gösterilsin mi. */
	static boolean trouble() {
		return keyBad || !names(403).isEmpty();
	}

	private static String names(int code) {
		StringBuilder b = new StringBuilder();
		for (int i = 0; i < state.length; i++) if (state[i] == code) b.append((b.length() > 0) ? ", " : "").append(NAMES[i]);
		return b.toString();
	}

	/** İzin eksikse nereden açılacağı (anahtar penceresinde). */
	static String help() {
		if (keyBad) return "\n\nTomTom bu anahtarı tanımıyor. developer.tomtom.com'da anahtarının tamamını kopyalayıp yeniden gir. Yeni açtıysan birkaç "
				+ "dakika sonra bir daha dene.";
		if (names(403).isEmpty()) return "";
		return "\n\nAnahtar çalışıyor ama şunların izni yok: " + names(403) + ". developer.tomtom.com'da anahtarını açıp ürünlerden "
				+ "Snap to Roads, Routing ve Traffic Flow'u işaretle.";
	}

	/** Üç hizmeti de birer istekle dener (sabit bir noktayla; konum gönderilmez); 10 dakikada bir. */
	static void check(Context ctx, boolean force, Runnable done) {
		String k = prefs(ctx).getString(KEY, null);
		if ((checking && !force) || (k == null) || k.trim().isEmpty() || (!force && (System.currentTimeMillis() - checkedAt < 10 * 60_000L))) return;
		checking = true;
		String key = k.trim();
		NET.submit(() -> {
			try {
				String q = URLEncoder.encode(key, "UTF-8");
				String[] u = {url(key, java.util.List.of(new double[]{41.0422, 29.0067, -1}, new double[]{41.0430, 29.0080, -1})),
						"https://api.tomtom.com/routing/1/calculateRoute/41.0422,29.0067:41.0500,29.0100/json?key=" + q,
						"https://api.tomtom.com/traffic/map/4/tile/flow/relative0/12/2378/1534.png?key=" + q};
				boolean bad = true;
				offline = false;
				for (int i = 0; i < u.length; i++) {
					int[] code = new int[1];
					String body = get(u[i], code);
					if (code[0] != 401) {
						if (bad) keyBad = bad = false;
					} else if (!bad) code[0] = 403; // öteki hizmet kabul etti: anahtar geçerli
					onCode(i, code[0], (code[0] == 200) ? null : body);
				}
				checkedAt = System.currentTimeMillis();
				YoldaLog.add("TomTom denetimi: " + summary());
			} catch (Throwable ex) { // internet yok: bilinenler kalır
				offline = true;
				checkedAt = System.currentTimeMillis() - 9 * 60_000L;
			} finally {
				checking = false;
				me.aap.utils.app.App.get().getHandler().post(done);
			}
		});
	}

	private YoldaTomTom() {
	}

	private static SharedPreferences prefs(Context ctx) {
		return ctx.getApplicationContext().getSharedPreferences(YoldaStyle.PREFS, Context.MODE_PRIVATE);
	}

	public static boolean isEnabled(Context ctx) {
		String k = prefs(ctx).getString(KEY, null);
		return (k != null) && !k.trim().isEmpty();
	}

	public static void setKey(Context ctx, @Nullable String key) {
		SharedPreferences.Editor e = prefs(ctx).edit();
		if ((key == null) || key.trim().isEmpty()) e.remove(KEY);
		else e.putString(KEY, clean(key));
		e.apply();
		keyBad = false;
		java.util.Arrays.fill(state, 0);
		java.util.Arrays.fill(offUntil, 0);
		java.util.Arrays.fill(hits, 0);
		offline = false;
		checkedAt = 0;
		backoffUntil = 0;
		limit = 0;
	}

	/** Sorulmalı mı: kota, bekleme, en az 20 sn ve (ilk değilse) 400 m. */
	static boolean shouldAsk(long now, long lastAsk, double movedM, int countToday, long backoff) {
		if (now < backoff) return false;
		if (countToday >= DAILY_MAX) return false;
		if ((lastAsk != 0) && (now - lastAsk < MIN_GAP_MS)) return false;
		return (lastAsk == 0) || Double.isNaN(movedM) || (movedM >= MIN_MOVE_M);
	}

	/** Alınan sınır hâlâ geçerli mi (5 dk ve 600 m). */
	static boolean valid(long now, long at, double distM) {
		return (at != 0) && (now - at < VALID_MS) && (distM < VALID_M);
	}

	/** İstek adresi: noktalar boylam,enlem (TomTom sırası); yön yoksa boş. */
	static String url(String key, java.util.List<double[]> points) throws Exception {
		StringBuilder p = new StringBuilder(), h = new StringBuilder();
		for (int i = 0; i < points.size(); i++) {
			double[] q = points.get(i);
			if (i > 0) {
				p.append(';');
				h.append(';');
			}
			p.append(String.format(Locale.ROOT, "%.6f,%.6f", q[1], q[0]));
			if (q[2] >= 0) h.append(Math.round(q[2]) % 360);
		}
		return "https://api.tomtom.com/snapToRoads/1?key=" + URLEncoder.encode(key, "UTF-8")
				+ "&points=" + URLEncoder.encode(p.toString(), "UTF-8")
				+ "&headings=" + URLEncoder.encode(h.toString(), "UTF-8")
				+ "&fields=" + URLEncoder.encode(FIELDS, "UTF-8")
				+ "&vehicleType=PassengerCar&measurementSystem=metric";
	}

	/** Yanıttan son noktanın (bulunulan yer) yolunun azami sınırı (km/s); yoksa 0. */
	static int parse(String json) throws Exception {
		JSONObject o = new JSONObject(json);
		JSONArray pp = o.optJSONArray("projectedPoints"), route = o.optJSONArray("route");
		if ((pp == null) || (route == null)) return 0;
		for (int k = pp.length() - 1; k >= 0; k--) { // en son eşleşen nokta
			JSONObject pr = pp.getJSONObject(k).optJSONObject("properties");
			if ((pr == null) || !"Matched".equals(pr.optString("snapResult")) || pr.isNull("routeIndex")) continue;
			int ri = pr.optInt("routeIndex", -1);
			if ((ri < 0) || (ri >= route.length())) continue;
			JSONObject rp = route.getJSONObject(ri).optJSONObject("properties");
			JSONObject sl = (rp != null) ? rp.optJSONObject("speedLimits") : null;
			if ((sl == null) || !"Maximum".equalsIgnoreCase(sl.optString("type", "Maximum"))) return 0;
			int v = sl.optInt("value", 0);
			if ("mph".equalsIgnoreCase(sl.optString("unit"))) v = Math.round(v * 1.609f);
			return ((v >= 5) && (v <= 160)) ? v : 0;
		}
		return 0;
	}

	/**
	 * Başka bir TomTom isteği (trafik kartının canlı süresi) için anahtar: anahtar girilmiş, geçersiz değil, kota ve
	 * bekleme uygunsa döner ve isteği günlük sayaca yazar; değilse null (çağıran ücretsiz kaynağa düşer).
	 */
	@Nullable
	static String takeKey(Context ctx) {
		if (!can(ROUTE)) return null;
		SharedPreferences p = prefs(ctx);
		String k = p.getString(KEY, null);
		if ((k == null) || k.trim().isEmpty()) return null;
		synchronized (YoldaTomTom.class) {
			if (countToday(p, false) >= DAILY_MAX) return null;
			countToday(p, true);
		}
		return k.trim();
	}

	/** Harita karesi için anahtar (karelerin kotası ayrı, burada sayılmaz); yoksa ya da şu an sorulmamalıysa null. */
	@Nullable
	public static String tileKey(Context ctx) {
		if (!can(FLOW)) return null;
		String k = prefs(ctx).getString(KEY, null);
		return ((k == null) || k.trim().isEmpty()) ? null : k.trim();
	}

	static String fetch(String url, int[] code) throws Exception {
		return get(url, code);
	}

	/** Bugünkü istek sayısı (gün değişince sıfırlanır). */
	private static int countToday(SharedPreferences p, boolean inc) {
		String day = new java.text.SimpleDateFormat("yyyyMMdd", Locale.ROOT).format(new java.util.Date());
		int n = day.equals(p.getString("tt_day", "")) ? p.getInt("tt_count", 0) : 0;
		if (inc) p.edit().putString("tt_day", day).putInt("tt_count", ++n).apply();
		return n;
	}

	/**
	 * Her konumda çağrılır. need: OSM'de bu yolun sınırı yazılı değil (yok ya da tahmin). Geçerli TomTom sınırı
	 * varsa döner (km/s), yoksa 0; gerekirse arka planda yeni istek başlatır.
	 */
	public static int onPosition(Context ctx, double la, double lo, double hd, boolean need) {
		synchronized (pts) {
			double[] last = pts.peekLast();
			if ((last == null) || (YoldaRadarCore.dist(last[0], last[1], la, lo) >= POINT_GAP_M)) {
				pts.addLast(new double[]{la, lo, hd});
				while (pts.size() > 6) pts.removeFirst();
			}
		}
		long now = System.currentTimeMillis();
		int cur = valid(now, limitAt, YoldaRadarCore.dist(limitLat, limitLon, la, lo)) ? limit : 0;
		if (!need || asking || !can(LIMIT)) return cur;
		String key = prefs(ctx).getString(KEY, null);
		if ((key == null) || key.trim().isEmpty()) return cur;
		double moved = Double.isNaN(askLat) ? Double.NaN : YoldaRadarCore.dist(askLat, askLon, la, lo);
		SharedPreferences p = prefs(ctx);
		if (((cur > 0) && !recheck) || !shouldAsk(now, lastAskAt, moved, countToday(p, false), backoffUntil)) return cur;
		java.util.List<double[]> send;
		synchronized (pts) {
			if (pts.size() < 2) return cur; // TomTom en az iki nokta ister
			send = new java.util.ArrayList<>(pts);
		}
		asking = true;
		lastAskAt = now;
		askLat = la;
		askLon = lo;
		countToday(p, true);
		NET.submit(() -> {
			try {
				int[] code = new int[1];
				String body = get(url(key.trim(), send), code);
				if (code[0] == 200) {
					netFails = 0;
					onCode(LIMIT, 200, null);
					int v = parse(body);
					answerVal = Math.max(0, v);
					answerLat = la;
					answerLon = lo;
					answerAt = System.currentTimeMillis();
					recheck = false;
					if (v > 0) {
						limit = v;
						limitAt = System.currentTimeMillis();
						limitLat = la;
						limitLon = lo;
					}
					YoldaLog.add("TomTom hız sınırı: " + ((v > 0) ? (v + " km/s") : "bu yolda yok"));
				} else if ((code[0] == 401) || (code[0] == 403) || (code[0] == 429)) {
					onCode(LIMIT, code[0], body);
					if (keyBad) me.aap.utils.app.App.get().getHandler().post(() ->
							YoldaStyle.toast(ctx, "TomTom anahtarı geçersiz: Ayarlar → Hesaplar'dan yeniden gir"));
				} else { // sunucu hatası (5xx vb.): bağlantı hatası gibi artan bekleme, günlüğe yalnız bekleme uzadıkça
					int f = ++netFails;
					long wait = netBackoffMs(f);
					backoffUntil = Math.max(backoffUntil, System.currentTimeMillis() + wait);
					if ((f == 1) || (wait > netBackoffMs(f - 1)))
						YoldaLog.add("TomTom yanıt vermedi (" + code[0] + ") · " + (wait / 60_000) + " dk sonra yeniden denenecek");
				}
			} catch (Throwable ex) {
				int f = ++netFails;
				long wait = netBackoffMs(f);
				backoffUntil = Math.max(backoffUntil, System.currentTimeMillis() + wait);
				// yalnız ilk hatada ve bekleme uzadıkça yazılır (günlük dolmasın)
				if ((f == 1) || (wait > netBackoffMs(f - 1)))
					YoldaLog.add("TomTom'a ulaşılamadı: " + ex.getClass().getSimpleName() + " · " + (wait / 60_000) + " dk sonra yeniden denenecek");
			} finally {
				asking = false;
			}
		});
		return cur;
	}

	private static String get(String url, int[] code) throws Exception {
		HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
		c.setConnectTimeout(8000);
		c.setReadTimeout(10000);
		c.setRequestProperty("User-Agent", "Yolda/2 (Android)");
		try {
			code[0] = c.getResponseCode();
			try (InputStream in = (code[0] < 400) ? c.getInputStream() : c.getErrorStream()) {
				if (in == null) return "";
				ByteArrayOutputStream b = new ByteArrayOutputStream();
				byte[] buf = new byte[8192];
				for (int n; (n = in.read(buf)) > 0; ) b.write(buf, 0, n);
				return b.toString(StandardCharsets.UTF_8.name());
			}
		} finally {
			c.disconnect();
		}
	}
}
