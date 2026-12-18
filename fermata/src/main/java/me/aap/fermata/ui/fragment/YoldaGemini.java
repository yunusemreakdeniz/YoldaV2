package me.aap.fermata.ui.fragment;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.Date;
import java.util.Locale;
import java.util.function.Consumer;

import me.aap.utils.app.App;

/**
 * Merhaba Yolda'nın Gemini bağlantısı: Yolda'nın kendi komutlarıyla çözülemeyen sorular, sohbet ve bilgi soruları
 * Google Gemini'ye sorulur. Kullanıcı kendi API anahtarını girer (Google AI Studio'dan ücretsiz alınır);
 * anahtar yalnız bu telefonda saklanır, günlüğe yazılmaz. Konuşmanın son birkaç adımı hatırlanır (ardışık sorular).
 */
public final class YoldaGemini {
	private static final String PREFS = "yolda_ai";
	private static final String KEY = "gemini_key";
	/**
	 * Model sırası: sesli asistan için önce hızlı Lite modeller (2-3 sn, yoğunlukta da çoğunlukla açık), sonra
	 * Flash. 2.5 modelleri yeni anahtarlara kapalı (404); Flash modelleri yoğunlukta 503 ya da uzun süre yanıtsız.
	 */
	static final String[] MODELS = {"gemini-3.5-flash-lite", "gemini-flash-lite-latest", "gemini-3.5-flash", "gemini-flash-latest"};
	private static final int MAX_TURNS = 6;
	private static final ArrayDeque<String[]> history = new ArrayDeque<>();
	private static volatile int modelIdx;

	private YoldaGemini() {
	}

	private static SharedPreferences prefs(Context ctx) {
		return ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
	}

	public static boolean isEnabled(Context ctx) {
		String k = prefs(ctx).getString(KEY, null);
		return (k != null) && !k.trim().isEmpty();
	}

	public static void setKey(Context ctx, @Nullable String key) {
		SharedPreferences.Editor e = prefs(ctx).edit();
		if ((key == null) || key.trim().isEmpty()) e.remove(KEY);
		else e.putString(KEY, key.trim());
		e.apply();
		synchronized (history) {
			history.clear();
		}
	}

	/** Son deneme: true anahtar çalıştı, false anahtar geçersiz / yetkisiz, null henüz bilinmiyor. */
	@Nullable
	public static volatile Boolean keyOk;
	/** Son hata geçici mi (internet yok, kota, sunucu): öyleyse yerel asistan devralır. */
	public static volatile boolean transientError;

	/** Bütün sesli konuşma Gemini'den mi: anahtar girilmiş ve geçersiz olduğu anlaşılmamış. */
	public static boolean leads(Context ctx) {
		return isEnabled(ctx) && !Boolean.FALSE.equals(keyOk);
	}

	/** Sesli asistanın verdiği anlık durum (araç / telefon, çalan, hız); yönergeye eklenir. */
	@Nullable
	public static volatile String state;
	/** Son soru zamanı: 10 dakika sessizlikten sonra konuşma geçmişi unutulur (eski konu karışmasın). */
	private static volatile long lastAskAt;

	/** Sesle okunacak hale getir: markdown, madde işareti, emoji ve fazla boşluk atılır. */
	public static String spoken(@Nullable String s) {
		if (s == null) return "";
		String t = s.replaceAll("[*_#`>~]+", " ").replaceAll("(?m)^\\s*[-•]\\s+", "")
				.replaceAll("[\\x{1F300}-\\x{1FAFF}\\x{2600}-\\x{27BF}]", "").replaceAll("\\s+", " ").trim();
		return t;
	}

	/** Sistem yönergesi: sürücüye, Türkçe, kısa, sesle okunacak düz metin. */
	static String system(@Nullable String place) {
		String now = new SimpleDateFormat("d MMMM yyyy EEEE, HH:mm", new Locale("tr")).format(new Date());
		return "Sen Yolda adlı araç içi sesli asistansın. Kullanıcı araba kullanıyor olabilir. Her zaman Türkçe yanıt ver. "
				+ "Yanıtların sesli okunacak: en fazla 2-3 kısa cümle, madde işareti, emoji, başlık ya da markdown kullanma. "
				+ "Sohbete sıcak ve doğal katıl. Bilmediğin güncel bilgiler için tahmin yürütme, bilmediğini söyle. "
				+ "Sürüş güvenliğini öncele; dikkat dağıtacak uzun içerik verme. "
				+ "Uygulamayı sen yönetirsin. Kullanıcı bir iş isterse (müzik, kanal, yol tarifi, arama, ses, tema, kart, "
				+ "sürüş uyarısı, hatırlatma...) yanıtın YALNIZCA tek satır olsun: \"KOMUT: <komut>\". Komut aşağıdaki "
				+ "katalogdaki kalıplardan biri, köşeli parantezleri gerçek değerle doldur; en çok 3 komutu \" ; \" ile ayır. "
				+ "Doğal istekleri anlamına göre çevir: \"biraz rahatlatıcı bir şey aç\" → \"KOMUT: rahatlatıcı müzik çal\", "
				+ "\"beni en yakın eczaneye götür\" → \"KOMUT: en yakın nöbetçi eczane\", \"çok gürültülü\" → \"KOMUT: sesi kıs\". "
				+ "Soru ya da sohbetse komut yazma, normal yanıt ver.\nKatalog:\n" + YoldaActions.forPrompt()
				+ "Şu an: " + now + ((place != null) ? (". Kullanıcının bulunduğu yer: " + place) : "") + ". "
				+ ((state != null) ? state : "");
	}

	/** Soruyu sor; yanıt ana iş parçacığında {@code out}'a gelir (hata olursa null ve neden {@code err}'e). */
	/** Ad {@code ms} içinde çözülüyor mu (çözüm ayrı iş parçacığında; takılırsa beklenmez). */
	static boolean resolves(String host, long ms) {
		java.util.concurrent.FutureTask<Boolean> t = new java.util.concurrent.FutureTask<>(() -> {
			java.net.InetAddress.getByName(host);
			return true;
		});
		Thread th = new Thread(t, "Yolda-dns");
		th.setDaemon(true);
		th.start();
		try {
			return t.get(ms, java.util.concurrent.TimeUnit.MILLISECONDS);
		} catch (Throwable ex) {
			return false;
		}
	}

	public static void ask(Context ctx, String question, Consumer<String> out, Consumer<String> err) {
		Context app = ctx.getApplicationContext();
		String key = prefs(app).getString(KEY, null);
		if ((key == null) || key.trim().isEmpty()) {
			err.accept("Gemini anahtarı girilmemiş");
			return;
		}
		long now0 = System.currentTimeMillis();
		if (now0 - lastAskAt > 10 * 60_000L) synchronized (history) {
			history.clear();
		}
		lastAskAt = now0;
		App.get().getExecutor().submit(() -> {
			String answer = null, problem = null;
			try {
				// İnternet yokken ad çözümlemesi ~25 sn takılıyordu (araç günlüğü 18 Ara): 3 sn'de çözülmezse
				// bağlantı yok sayılır, söz hemen yerel asistana gider
				if (!resolves("generativelanguage.googleapis.com", 3000))
					throw new java.net.UnknownHostException("ad 3 sn'de çözülemedi");
				String place = null; // konum adı (varsa) hava durumundan
				try {
					YoldaWeather.Now n = YoldaWeather.cachedNow();
					if ((n != null) && (n.place() != null)) place = n.place();
				} catch (Throwable ignore) {
				}
				JSONObject body = new JSONObject();
				body.put("systemInstruction", new JSONObject().put("parts", new JSONArray().put(new JSONObject().put("text", system(place)))));
				JSONArray contents = new JSONArray();
				synchronized (history) {
					for (String[] t : history) {
						contents.put(turn("user", t[0]));
						contents.put(turn("model", t[1]));
					}
				}
				contents.put(turn("user", question));
				body.put("contents", contents);
				body.put("generationConfig", new JSONObject().put("maxOutputTokens", 400).put("temperature", 0.7));
				// Sunucu yoğunsa (503 "model aşırı yüklü", 500/502/504) aynı modeli kısa beklemeyle bir kez daha dene,
				// olmazsa sıradaki modele geç (bu soru için; yük geçici olduğundan kalıcı geçiş yok).
				int start = Math.min(modelIdx, MODELS.length - 1);
				int lastCode = 0;
				outer:
				for (int mi = start; mi < MODELS.length; mi++) {
					for (int tryNo = 0; tryNo < 2; tryNo++) {
						int[] code = new int[1];
						String resp;
						try {
							resp = post("https://generativelanguage.googleapis.com/v1beta/models/" + MODELS[mi] + ":generateContent",
									key.trim(), body.toString(), code);
						} catch (java.net.SocketTimeoutException ex) { // model yanıtsız (yoğun): sıradakine geç
							YoldaLog.add("Gemini " + MODELS[mi] + " zaman aşımı");
							lastCode = 504;
							continue outer;
						}
						lastCode = code[0];
						if (code[0] == 404) { // model adı yok: kalıcı olarak sonrakine
							if (mi + 1 < MODELS.length) modelIdx = mi + 1;
							continue outer;
						}
						if ((code[0] == 400) && !keyError(resp)) { // anahtar değil, istek / model sorunu: sıradaki model
							YoldaLog.add("Gemini " + MODELS[mi] + " 400: " + errorMessage(resp));
							continue outer;
						}
						if ((code[0] == 400) || (code[0] == 401) || (code[0] == 403)) {
							problem = "Gemini anahtarı geçersiz ya da yetkisiz";
							keyOk = false;
							transientError = false;
							break outer;
						}
						if (code[0] == 429) {
							problem = "Gemini kullanım sınırı doldu, biraz sonra tekrar dene";
							transientError = true;
							break outer;
						}
						if (overloaded(code[0])) {
							YoldaLog.add("Gemini " + MODELS[mi] + " yoğun (" + code[0] + "): " + errorMessage(resp));
							if (tryNo == 0) Thread.sleep(900);
							continue;
						}
						if (code[0] != 200) {
							problem = "Gemini yanıt vermedi (" + code[0] + ")";
							transientError = true;
							break outer;
						}
						keyOk = true;
						transientError = false;
						answer = parse(resp);
						if (answer == null) problem = "Gemini boş yanıt verdi";
						if (mi != start) YoldaLog.add("Gemini yedek modelden yanıtladı: " + MODELS[mi]);
						break outer;
					}
				}
				if ((answer == null) && (problem == null)) {
					transientError = true;
					problem = overloaded(lastCode) ? "Gemini sunucuları şu an yoğun, biraz sonra tekrar dene"
							: ("Gemini yanıt vermedi (" + lastCode + ")");
				}
			} catch (java.net.UnknownHostException | java.net.ConnectException ex) {
				problem = "İnternet bağlantısı yok";
				transientError = true;
			} catch (Throwable ex) {
				problem = "Gemini'ye ulaşılamadı";
				transientError = true;
				YoldaLog.add("Gemini hatası: " + ex.getClass().getSimpleName());
			}
			if (answer != null) {
				synchronized (history) {
					history.addLast(new String[]{question, answer});
					while (history.size() > MAX_TURNS) history.removeFirst();
				}
			}
			String fa = answer, fp = problem;
			App.get().getHandler().post(() -> {
				if (fa != null) out.accept(fa);
				else err.accept(fp);
			});
		});
	}

	/** Google tarafı geçici yoğunluk / arıza: tekrar denenir, başka modele geçilir. */
	static boolean overloaded(int code) {
		return (code == 500) || (code == 502) || (code == 503) || (code == 504);
	}

	/** 400 yanıtı anahtar hatası mı (API_KEY_INVALID); değilse istek / model sorunudur. */
	static boolean keyError(@Nullable String json) {
		return (json != null) && (json.contains("API_KEY") || json.contains("API key"));
	}

	/** Hata yanıtından kısa açıklama (günlük için; anahtar içermez). */
	static String errorMessage(@Nullable String json) {
		try {
			JSONObject e = new JSONObject(json).optJSONObject("error");
			if (e == null) return "";
			String m = e.optString("status", "") + " " + e.optString("message", "");
			return (m.length() > 120) ? m.substring(0, 120) : m.trim();
		} catch (Throwable ex) {
			return "";
		}
	}

	private static JSONObject turn(String role, String text) throws Exception {
		return new JSONObject().put("role", role).put("parts", new JSONArray().put(new JSONObject().put("text", text)));
	}

	/** Yanıttan düz metin: parçalar birleştirilir, markdown işaretleri atılır. */
	@Nullable
	static String parse(String json) throws Exception {
		JSONObject o = new JSONObject(json);
		JSONArray c = o.optJSONArray("candidates");
		if ((c == null) || (c.length() == 0)) return null;
		JSONObject content = c.getJSONObject(0).optJSONObject("content");
		if (content == null) return null;
		JSONArray parts = content.optJSONArray("parts");
		if (parts == null) return null;
		StringBuilder b = new StringBuilder();
		for (int i = 0; i < parts.length(); i++) {
			JSONObject p = parts.getJSONObject(i);
			if (p.optBoolean("thought", false)) continue;
			b.append(p.optString("text", ""));
		}
		String t = b.toString().replaceAll("[*_#`>]+", "").replaceAll("\\s+", " ").trim();
		return t.isEmpty() ? null : t;
	}

	/** Kayıtlı anahtar (yoksa null). Yalnız bu telefonda saklanır. */
	@Nullable
	static String key(Context ctx) {
		String k = prefs(ctx).getString(KEY, null);
		return ((k == null) || k.trim().isEmpty()) ? null : k.trim();
	}

	/** Başka Gemini istekleri (doğal ses) için: okuma süresi ayarlı. */
	static String postTo(String url, String key, String body, int[] code, int readMs) throws Exception {
		return post(url, key, body, code, readMs);
	}

	private static String post(String url, String key, String body, int[] code) throws Exception {
		return post(url, key, body, code, 12000);
	}

	private static String post(String url, String key, String body, int[] code, int readMs) throws Exception {
		HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
		c.setConnectTimeout(8000);
		c.setReadTimeout(readMs); // yanıtsız model sürücüyü bekletmesin: sıradakine geçilir
		c.setRequestMethod("POST");
		c.setDoOutput(true);
		c.setRequestProperty("Content-Type", "application/json; charset=utf-8");
		c.setRequestProperty("x-goog-api-key", key);
		try (OutputStream os = c.getOutputStream()) {
			os.write(body.getBytes(StandardCharsets.UTF_8));
		}
		code[0] = c.getResponseCode();
		try (InputStream in = (code[0] < 400) ? c.getInputStream() : c.getErrorStream()) {
			if (in == null) return "";
			ByteArrayOutputStream b = new ByteArrayOutputStream();
			byte[] buf = new byte[8192];
			for (int n; (n = in.read(buf)) > 0; ) b.write(buf, 0, n);
			return b.toString(StandardCharsets.UTF_8.name());
		} finally {
			c.disconnect();
		}
	}
}
