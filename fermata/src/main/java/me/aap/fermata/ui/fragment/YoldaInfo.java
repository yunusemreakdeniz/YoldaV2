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
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Bilgi kartlarının verisi (anahtar gerektirmeyen açık kaynaklar, telefonda önbellekli):
 * <ul>
 * <li>Döviz: TCMB günlük kurları (today.xml); altın: Truncgil açık verisi (gram, çeyrek).</li>
 * <li>Namaz vakitleri: Aladhan, Diyanet hesap yöntemi (method 13), bulunduğun yere göre.</li>
 * <li>Haberler: TRT Haber son dakika RSS, alınamazsa Anadolu Ajansı güncel RSS.</li>
 * </ul>
 * Ayrıştırma saf Java (testlerle denetlenir); ağ işi arka planda çağrılır.
 */
public final class YoldaInfo {
	private static final String PREFS = "yolda_info";

	public record Rate(String code, String name, double buy, double sell) {
	}

	public record Prayer(String name, String time) {
		/** Günün dakikası (00:00'dan). */
		public int minute() {
			String[] p = time.split(":");
			try {
				return Integer.parseInt(p[0].trim()) * 60 + Integer.parseInt(p[1].trim().substring(0, 2));
			} catch (Exception ex) {
				return -1;
			}
		}
	}

	public record News(String title, String link) {
	}

	private YoldaInfo() {
	}

	// ---- ayrıştırma (saf) ----

	private static final Pattern TCMB = Pattern.compile("<Currency[^>]*Kod=\"([A-Z]{3})\"[^>]*>.*?<Unit>(\\d+)</Unit>.*?<Isim>([^<]*)</Isim>"
			+ ".*?<ForexBuying>([0-9.]*)</ForexBuying>.*?<ForexSelling>([0-9.]*)</ForexSelling>", Pattern.DOTALL);

	/** TCMB today.xml → USD, EUR, GBP (birim başına). */
	static List<Rate> parseTcmb(String xml) {
		List<Rate> out = new ArrayList<>();
		Matcher m = TCMB.matcher(xml);
		while (m.find()) {
			String code = m.group(1);
			if (!code.equals("USD") && !code.equals("EUR") && !code.equals("GBP")) continue;
			try {
				int unit = Integer.parseInt(m.group(2));
				double b = Double.parseDouble(m.group(4)) / unit, s = Double.parseDouble(m.group(5)) / unit;
				String n = switch (code) {
					case "USD" -> "Dolar";
					case "EUR" -> "Euro";
					default -> "Sterlin";
				};
				out.add(new Rate(code, n, b, s));
			} catch (NumberFormatException ignore) {
			}
		}
		return out;
	}

	/** "2.950,12" → 2950.12 (Türkçe sayı biçimi). */
	static double trNum(String s) {
		if (s == null) return Double.NaN;
		String t = s.replaceAll("[^0-9,.\\-]", "");
		if (t.contains(",")) t = t.replace(".", "").replace(',', '.');
		else if (t.matches("\\d{1,3}(\\.\\d{3})+")) t = t.replace(".", ""); // "4.800" = dört bin sekiz yüz
		try {
			return Double.parseDouble(t);
		} catch (NumberFormatException ex) {
			return Double.NaN;
		}
	}

	/** Truncgil today.json → gram ve çeyrek altın. */
	static List<Rate> parseGold(String json) throws Exception {
		JSONObject o = new JSONObject(json);
		List<Rate> out = new ArrayList<>();
		String[][] want = {{"gram-altin", "Gram altın"}, {"ceyrek-altin", "Çeyrek altın"}};
		for (String[] w : want) {
			JSONObject g = o.optJSONObject(w[0]);
			if (g == null) continue;
			double b = trNum(g.optString("Alış", g.optString("Alis", ""))), s = trNum(g.optString("Satış", g.optString("Satis", "")));
			if (!Double.isNaN(s)) out.add(new Rate(w[0], w[1], b, s));
		}
		return out;
	}

	/**
	 * Truncgil today.json → USD, EUR, GBP: TCMB alınamayınca yedek (24 Ara: tcmb.gov.tr sertifika zinciri bozuldu,
	 * telefonlar SSLHandshakeException veriyordu; döviz sayfasında yalnız altın kalıyordu).
	 */
	static List<Rate> parseTruncgilFx(String json) throws Exception {
		JSONObject o = new JSONObject(json);
		List<Rate> out = new ArrayList<>();
		String[][] want = {{"USD", "Dolar"}, {"EUR", "Euro"}, {"GBP", "Sterlin"}};
		for (String[] w : want) {
			JSONObject g = o.optJSONObject(w[0]);
			if (g == null) continue;
			double b = trNum(g.optString("Alış", g.optString("Alis", ""))), s = trNum(g.optString("Satış", g.optString("Satis", "")));
			if (!Double.isNaN(s) && (s > 0)) out.add(new Rate(w[0], w[1], b, s));
		}
		return out;
	}

	/** Aladhan yanıtı → İmsak, Güneş, Öğle, İkindi, Akşam, Yatsı. */
	static List<Prayer> parsePrayer(String json) throws Exception {
		JSONObject t = new JSONObject(json).getJSONObject("data").getJSONObject("timings");
		String[][] map = {{"Fajr", "İmsak"}, {"Sunrise", "Güneş"}, {"Dhuhr", "Öğle"}, {"Asr", "İkindi"}, {"Maghrib", "Akşam"},
				{"Isha", "Yatsı"}};
		List<Prayer> out = new ArrayList<>();
		for (String[] m : map) {
			String v = t.optString(m[0], "");
			if (v.length() >= 5) out.add(new Prayer(m[1], v.substring(0, 5)));
		}
		return out;
	}

	private static final Pattern ITEM = Pattern.compile("<item>(.*?)</item>", Pattern.DOTALL);
	private static final Pattern TITLE = Pattern.compile("<title>\\s*(?:<!\\[CDATA\\[)?(.*?)(?:\\]\\]>)?\\s*</title>", Pattern.DOTALL);
	private static final Pattern LINK = Pattern.compile("<link>\\s*(?:<!\\[CDATA\\[)?(.*?)(?:\\]\\]>)?\\s*</link>", Pattern.DOTALL);

	/** RSS → başlıklar (en çok 15, HTML işaretleri çözülür). */
	static List<News> parseRss(String xml) {
		List<News> out = new ArrayList<>();
		Matcher m = ITEM.matcher(xml);
		while (m.find() && (out.size() < 15)) {
			Matcher t = TITLE.matcher(m.group(1));
			if (!t.find()) continue;
			String title = unescape(t.group(1)).replaceAll("\\s+", " ").trim();
			if (title.isEmpty()) continue;
			Matcher l = LINK.matcher(m.group(1));
			out.add(new News(title, l.find() ? unescape(l.group(1)).trim() : ""));
		}
		return out;
	}

	static String unescape(String s) {
		return s.replace("&amp;", "&").replace("&quot;", "\"").replace("&#39;", "'").replace("&apos;", "'")
				.replace("&lt;", "<").replace("&gt;", ">").replace("&#8217;", "’").replaceAll("<[^>]+>", "");
	}

	/** Sıradaki vakit (şu anki dakikadan sonraki ilk; günün sonundaysa ertesi İmsak), yoksa null. */
	@Nullable
	public static Prayer next(List<Prayer> l, int nowMinute) {
		for (Prayer p : l) if (p.minute() > nowMinute) return p;
		return l.isEmpty() ? null : l.get(0);
	}

	/** "1 sa 12 dk" / "25 dk" kalan süre. */
	public static String left(Prayer p, int nowMinute) {
		int d = p.minute() - nowMinute;
		if (d < 0) d += 24 * 60;
		return (d >= 60) ? ((d / 60) + " sa " + (d % 60) + " dk") : (d + " dk");
	}

	public static String money(double v) {
		if (Double.isNaN(v)) return "—";
		return String.format(new Locale("tr"), (v >= 1000) ? "%,.0f ₺" : "%.2f ₺", v);
	}

	// ---- ağ ve önbellek ----

	private static SharedPreferences prefs(Context ctx) {
		return ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
	}

	static final String UA = "Mozilla/5.0 (Linux; Android 14) YoldaV2/2";
	/** overpass-api.de "Mozilla" ile başlayan (tarayıcı gibi görünen) kimliklere HTTP 406 veriyor. */
	public static final String APP_UA = "Yolda/2 (Android)";

	/**
	 * TCMB sunucusu ara sertifikayı göndermiyor (24 Ara'dan beri "unable to get local issuer certificate"); tarayıcılar
	 * onu kendisi indiriyor, Android indirmiyor. DigiCert'in herkese açık GeoTrust EV RSA CA G2 ara sertifikası (DigiCert
	 * Global Root G2 imzalı, 2 Tem 2030'a kadar) yalnız TCMB isteği sertifika hatası verince güvenilir sayılır.
	 * SHA-256: 2D:14:0F:20:B8:A9:6E:2B:4D:2F:1C:C5:AC:A5:E5:A1:E7:DC:56:A7:49:1E:51:09:06:96:0F:38:D2:D2:1A:EF
	 */
	static final String GEOTRUST_EV_RSA_CA_G2 = ""
			+ "-----BEGIN CERTIFICATE-----\n"
			+ "MIIFPDCCBCSgAwIBAgIQDWASYsinchpuqwNh5WGVgDANBgkqhkiG9w0BAQsFADBh\n"
			+ "MQswCQYDVQQGEwJVUzEVMBMGA1UEChMMRGlnaUNlcnQgSW5jMRkwFwYDVQQLExB3\n"
			+ "d3cuZGlnaWNlcnQuY29tMSAwHgYDVQQDExdEaWdpQ2VydCBHbG9iYWwgUm9vdCBH\n"
			+ "MjAeFw0yMDA3MDIxMjQyNTdaFw0zMDA3MDIxMjQyNTdaMEQxCzAJBgNVBAYTAlVT\n"
			+ "MRUwEwYDVQQKEwxEaWdpQ2VydCBJbmMxHjAcBgNVBAMTFUdlb1RydXN0IEVWIFJT\n"
			+ "QSBDQSBHMjCCASIwDQYJKoZIhvcNAQEBBQADggEPADCCAQoCggEBANDSvFMMGIOI\n"
			+ "D2N+rpyaGTPfyItp3atCyimRJCPtAakU984EB19Zugrb82ui0iy0zLKMDrOuN+Ku\n"
			+ "H6jF4F4ZCoHjN7tFdMtSsCUAbrpFVO/5BLY+VTIg7YUN5LwRHUb2QVSGwKyIeYS+\n"
			+ "SqPV8mzTMkG9GnWjG1IQT0F1+Xu7+uAGRFVnIdYCSBgl7iG4qOWZjcPKnW+3OJRO\n"
			+ "dZtwGE39E7WoasoW8Nvpu5FFp2WIsvY6B/0whr3w+xKeBYb2WNKI1ZXvk4y+AmUa\n"
			+ "BdRTY0HPBZ4+6Ipcq2Rl+QLQXQuGXH95YujYNYpbnV7ASU5/dVmqVPY0LHnp2sNK\n"
			+ "IN65/n+DbcsCAwEAAaOCAgswggIHMB0GA1UdDgQWBBQo0s/uCYR13bWytb881aDG\n"
			+ "c4hdHzAfBgNVHSMEGDAWgBROIlQgGJXm427mD/r6uRLtBhePOTAOBgNVHQ8BAf8E\n"
			+ "BAMCAYYwHQYDVR0lBBYwFAYIKwYBBQUHAwEGCCsGAQUFBwMCMBIGA1UdEwEB/wQI\n"
			+ "MAYBAf8CAQAwNAYIKwYBBQUHAQEEKDAmMCQGCCsGAQUFBzABhhhodHRwOi8vb2Nz\n"
			+ "cC5kaWdpY2VydC5jb20wewYDVR0fBHQwcjA3oDWgM4YxaHR0cDovL2NybDMuZGln\n"
			+ "aWNlcnQuY29tL0RpZ2lDZXJ0R2xvYmFsUm9vdEcyLmNybDA3oDWgM4YxaHR0cDov\n"
			+ "L2NybDQuZGlnaWNlcnQuY29tL0RpZ2lDZXJ0R2xvYmFsUm9vdEcyLmNybDCBzgYD\n"
			+ "VR0gBIHGMIHDMIHABgRVHSAAMIG3MCgGCCsGAQUFBwIBFhxodHRwczovL3d3dy5k\n"
			+ "aWdpY2VydC5jb20vQ1BTMIGKBggrBgEFBQcCAjB+DHxBbnkgdXNlIG9mIHRoaXMg\n"
			+ "Q2VydGlmaWNhdGUgY29uc3RpdHV0ZXMgYWNjZXB0YW5jZSBvZiB0aGUgUmVseWlu\n"
			+ "ZyBQYXJ0eSBBZ3JlZW1lbnQgbG9jYXRlZCBhdCBodHRwczovL3d3dy5kaWdpY2Vy\n"
			+ "dC5jb20vcnBhLXVhMA0GCSqGSIb3DQEBCwUAA4IBAQBVbQs8KD6qRnOf/dtOHNAy\n"
			+ "ieoRcA1Zk3lGMLwqNfuLpTb9gDQFpvxGN/3X7i0mAEtRhN/r9fDv8oiVLn6gfpm0\n"
			+ "UUN47vFJCzf5dqkV/N7LkMTqlhDA0Ve/GBJ3A2E5yFT7TgAGN4wJ9cCZrKbqKHVU\n"
			+ "RatwJ+T58jmhbvtEM7t2ucB7u+Dmu4KoOTEx8LR8+qn8OyLh1VLq75vzDTsnhTN5\n"
			+ "3AgPdMVFk6F8sjT2P2xbvAb0kAlyAtldAtpGvBzXhacmRs7rTqz/oTDwYZLkrm+q\n"
			+ "EltdmGwUOWvFPjwucH6tS+gQgiUYiNJqijzI1jr8TZ01VGOSTW7rRUKgkN5WJqDA\n"
			+ "-----END CERTIFICATE-----\n";

	private static volatile javax.net.ssl.SSLSocketFactory tcmbSsl;

	static javax.net.ssl.SSLSocketFactory tcmbSsl() throws Exception {
		javax.net.ssl.SSLSocketFactory f = tcmbSsl;
		if (f != null) return f;
		java.security.cert.Certificate ca = java.security.cert.CertificateFactory.getInstance("X.509")
				.generateCertificate(new java.io.ByteArrayInputStream(GEOTRUST_EV_RSA_CA_G2.getBytes(StandardCharsets.US_ASCII)));
		java.security.KeyStore ks = java.security.KeyStore.getInstance(java.security.KeyStore.getDefaultType());
		ks.load(null, null);
		ks.setCertificateEntry("geotrust-ev-rsa-ca-g2", ca);
		javax.net.ssl.TrustManagerFactory tmf = javax.net.ssl.TrustManagerFactory.getInstance(javax.net.ssl.TrustManagerFactory.getDefaultAlgorithm());
		tmf.init(ks);
		javax.net.ssl.SSLContext c = javax.net.ssl.SSLContext.getInstance("TLS");
		c.init(null, tmf.getTrustManagers(), null);
		return tcmbSsl = c.getSocketFactory();
	}

	/** TCMB isteği: önce sistemin güvendikleriyle; sertifika hatasında eksik ara sertifikayla yeniden. */
	static String getTcmb(String url) throws Exception {
		try {
			return get(url);
		} catch (javax.net.ssl.SSLException ex) {
			return get(url, UA, tcmbSsl());
		}
	}

	/** Ağ takılırsa bir kez daha dener; yedek sunucusu olanlar (yakındaki yerler) iki değişkenli biçimi kullanır. */
	static String get(String url) throws Exception {
		return YoldaNet.retry(() -> get(url, UA));
	}

	static String get(String url, String ua) throws Exception {
		return get(url, ua, null);
	}

	static String get(String url, String ua, @androidx.annotation.Nullable javax.net.ssl.SSLSocketFactory ssl) throws Exception {
		return get(url, ua, ssl, 8000, 12000);
	}

	static String get(String url, String ua, @androidx.annotation.Nullable javax.net.ssl.SSLSocketFactory ssl, int connectMs, int readMs) throws Exception {
		HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
		if ((ssl != null) && (c instanceof javax.net.ssl.HttpsURLConnection h)) h.setSSLSocketFactory(ssl);
		c.setConnectTimeout(connectMs);
		c.setReadTimeout(readMs);
		c.setRequestProperty("User-Agent", ua);
		c.setInstanceFollowRedirects(true);
		int code = c.getResponseCode();
		if (code >= 400) { // günlükte nedeni görünsün (önceden yalnız FileNotFoundException yazıyordu)
			c.disconnect();
			throw new java.io.IOException("HTTP " + code + " " + url.replaceAll("[?].*", ""));
		}
		try (InputStream in = c.getInputStream(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
			byte[] b = new byte[16384];
			for (int n; (n = in.read(b)) > 0; ) out.write(b, 0, n);
			return out.toString(StandardCharsets.UTF_8.name());
		} finally {
			c.disconnect();
		}
	}

	private static boolean fresh(Context ctx, String key, long ttl) {
		return System.currentTimeMillis() - prefs(ctx).getLong(key + "_at", 0) < ttl;
	}

	private static void store(Context ctx, String key, String val) {
		prefs(ctx).edit().putString(key, val).putLong(key + "_at", System.currentTimeMillis()).apply();
	}

	/** Kurlar ve altın (önbellek 30 dk). Arka planda çağır. */
	public static List<Rate> rates(Context ctx, boolean refresh) {
		if (refresh && !fresh(ctx, "fx", 30 * 60_000L)) {
			boolean ok = false;
			try {
				store(ctx, "fx_tcmb", getTcmb("https://www.tcmb.gov.tr/kurlar/today.xml"));
				ok = true;
			} catch (Throwable ex) {
				YoldaLog.add("Döviz kurları alınamadı: " + ex.getClass().getSimpleName() + " (yedek: Truncgil)");
			}
			prefs(ctx).edit().putBoolean("fx_tcmb_ok", ok).apply();
			boolean gold = false;
			try {
				store(ctx, "fx_gold", get("https://finans.truncgil.com/today.json"));
				gold = true;
			} catch (Throwable ex) {
				YoldaLog.add("Altın fiyatları alınamadı: " + ex.getClass().getSimpleName());
			}
			// biri alınamadıysa 3 dakika sonra yeniden sorulur: tek bir kopuklukta altın yarım saat görünmüyordu
			prefs(ctx).edit().putLong("fx_at", System.currentTimeMillis() - ((ok && gold) ? 0 : 27 * 60_000L)).apply();
		}
		List<Rate> out = fxFromTcmb(ctx) ? new ArrayList<>(parseTcmb(prefs(ctx).getString("fx_tcmb", ""))) : new ArrayList<>();
		String g = prefs(ctx).getString("fx_gold", null);
		if (out.isEmpty() && (g != null)) { // TCMB yok ya da son yenilemede alınamadı: dövizler Truncgil'den
			try {
				out.addAll(parseTruncgilFx(g));
			} catch (Throwable ignore) {
			}
		}
		try {
			if (g != null) out.addAll(parseGold(g));
		} catch (Throwable ignore) {
		}
		return out;
	}

	/** Dövizler TCMB'den mi (son yenilemede alındıysa ve kayıt varsa); değilse Truncgil. */
	public static boolean fxFromTcmb(Context ctx) {
		return prefs(ctx).getBoolean("fx_tcmb_ok", true) && !parseTcmb(prefs(ctx).getString("fx_tcmb", "")).isEmpty();
	}

	/** Bugünün namaz vakitleri (gün ve yer değişince yenilenir). Arka planda çağır. */
	public static List<Prayer> prayers(Context ctx, boolean refresh) {
		double la = YoldaRadar.lat, lo = YoldaRadar.lon;
		if (Double.isNaN(la)) {
			la = prefs(ctx).getFloat("pr_lat", 39.93f); // konum yoksa son bilinen, o da yoksa Ankara
			lo = prefs(ctx).getFloat("pr_lon", 32.86f);
		}
		Calendar c = Calendar.getInstance();
		String day = c.get(Calendar.YEAR) + "-" + c.get(Calendar.DAY_OF_YEAR);
		boolean moved = Math.abs(la - prefs(ctx).getFloat("pr_lat", 0)) > 0.3 || Math.abs(lo - prefs(ctx).getFloat("pr_lon", 0)) > 0.3;
		if (refresh && (!day.equals(prefs(ctx).getString("pr_day", "")) || moved)) {
			try {
				java.util.Calendar cal = java.util.Calendar.getInstance(); // tarihli adres: servis tarihsizden yönlendiriyordu
				String js = get(String.format(Locale.ROOT, "https://api.aladhan.com/v1/timings/%02d-%02d-%04d?latitude=%.4f&longitude=%.4f&method=13",
						cal.get(java.util.Calendar.DAY_OF_MONTH), cal.get(java.util.Calendar.MONTH) + 1, cal.get(java.util.Calendar.YEAR), la, lo));
				parsePrayer(js); // geçerli mi
				store(ctx, "pr", js);
				prefs(ctx).edit().putString("pr_day", day).putFloat("pr_lat", (float) la).putFloat("pr_lon", (float) lo).apply();
			} catch (Throwable ex) {
				YoldaLog.add("Namaz vakitleri alınamadı: " + ex.getClass().getSimpleName() + " " + ex.getMessage());
			}
		}
		try {
			String js = prefs(ctx).getString("pr", null);
			return (js != null) ? parsePrayer(js) : new ArrayList<>();
		} catch (Throwable ex) {
			return new ArrayList<>();
		}
	}

	/** Son dakika haberleri (önbellek 15 dk). Arka planda çağır. */
	public static List<News> news(Context ctx, boolean refresh) {
		if (refresh && !fresh(ctx, "news", 15 * 60_000L)) {
			for (String u : new String[]{"https://www.trthaber.com/sondakika_articles.rss",
					"https://www.aa.com.tr/tr/rss/default?cat=guncel"}) {
				try {
					String x = get(u);
					if (!parseRss(x).isEmpty()) {
						store(ctx, "news", x);
						break;
					}
				} catch (Throwable ex) {
					YoldaLog.add("Haberler alınamadı (" + u + "): " + ex.getClass().getSimpleName());
				}
			}
		}
		return parseRss(prefs(ctx).getString("news", ""));
	}

	/** Haber başlıklarını okunacak tek metne çevir. */
	public static String newsSpoken(List<News> l, int n) {
		StringBuilder b = new StringBuilder();
		for (int i = 0; i < Math.min(n, l.size()); i++) b.append((i == 0) ? "" : ". ").append(l.get(i).title());
		return b.toString();
	}

	/** Kaydedilmiş veriyi JSON'a (testler için yardımcı değil; günlükte kısa özet). */
	static String summary(List<Rate> l) {
		JSONArray a = new JSONArray();
		for (Rate r : l) a.put(r.name() + " " + money(r.sell()));
		return a.toString();
	}
}
