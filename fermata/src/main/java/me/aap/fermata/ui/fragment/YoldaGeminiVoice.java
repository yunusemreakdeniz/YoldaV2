package me.aap.fermata.ui.fragment;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.util.Base64;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONObject;

import me.aap.fermata.ui.view.YoldaStyle;

/**
 * Gemini doğal sesi (Mola'dan uyarlandı): Merhaba Yolda yanıtları isteğe bağlı olarak Gemini'nin konuşma modeliyle
 * okunur (telefonun robotik sesi yerine). Kullanıcının kendi Gemini anahtarıyla; uyarılar (radar) her zaman
 * telefonun sesiyle (hızlı olsun). Ses gelmezse ya da hata olursa telefonun sesine düşülür. Varsayılan kapalı.
 */
public final class YoldaGeminiVoice {
	static final String PREF = "gemini_voice";
	static final String[] MODELS = {"gemini-2.5-flash-preview-tts", "gemini-2.5-flash-tts"};
	static final String VOICE = "Kore";
	static final int RATE = 24000;
	private static volatile int modelIdx;

	private YoldaGeminiVoice() {
	}

	private static SharedPreferences prefs(Context ctx) {
		return ctx.getApplicationContext().getSharedPreferences(YoldaStyle.PREFS, Context.MODE_PRIVATE);
	}

	/** Açık mı (ayar açık ve Gemini anahtarı var). */
	public static boolean on(Context ctx) {
		return prefs(ctx).getBoolean(PREF, false) && YoldaGemini.isEnabled(ctx);
	}

	public static boolean setting(Context ctx) {
		return prefs(ctx).getBoolean(PREF, false);
	}

	public static void set(Context ctx, boolean on) {
		prefs(ctx).edit().putBoolean(PREF, on).apply();
		phoneUntil = 0; // ayar değişti: Gemini hemen yeniden denensin
	}

	/** İstek gövdesi: metin → ses (tek konuşmacı, Türkçe metin). */
	static String body(String text) throws Exception {
		return new JSONObject()
				.put("contents", new JSONArray().put(new JSONObject().put("parts", new JSONArray().put(new JSONObject().put("text", text)))))
				.put("generationConfig", new JSONObject()
						.put("responseModalities", new JSONArray().put("AUDIO"))
						.put("speechConfig", new JSONObject().put("voiceConfig", new JSONObject()
								.put("prebuiltVoiceConfig", new JSONObject().put("voiceName", VOICE)))))
				.toString();
	}

	/**
	 * 400 sonrası yeniden deneme metni: seslendirme modeli düz metni bazen yanıtlanacak bir istek sanıp "metin
	 * üretmeye çalıştı" diye reddediyor; açık "seslendir" talimatıyla yalnız okunacak kısım okunur.
	 */
	static String sayPrompt(String text) {
		return "Aşağıdaki metni hiçbir şey eklemeden, doğal, akıcı ve canlı bir Türkçeyle seslendir:\n" + text;
	}

	/** Hata yanıtındaki açıklama (tanı günlüğü için, en çok 160 harf); yoksa boş. */
	static String errorMessage(@Nullable String json) {
		if ((json == null) || json.isEmpty()) return "";
		try {
			JSONObject e = new JSONObject(json).optJSONObject("error");
			String m = (e != null) ? e.optString("message") : "";
			m = m.replaceAll("\\s+", " ").trim();
			return (m.length() > 160) ? m.substring(0, 160) + "…" : m;
		} catch (Throwable ex) {
			return "";
		}
	}

	/** Yanıttaki ses verisi (base64, 16 bit PCM, 24 kHz, mono); yoksa null. */
	@Nullable
	static String audioBase64(String json) throws Exception {
		JSONArray c = new JSONObject(json).optJSONArray("candidates");
		if ((c == null) || (c.length() == 0)) return null;
		JSONObject content = c.getJSONObject(0).optJSONObject("content");
		JSONArray parts = (content != null) ? content.optJSONArray("parts") : null;
		if (parts == null) return null;
		for (int i = 0; i < parts.length(); i++) {
			JSONObject in = parts.getJSONObject(i).optJSONObject("inlineData");
			if ((in != null) && !in.optString("data").isEmpty()) return in.optString("data");
		}
		return null;
	}

	/** İlk parçanın sesi bu sürede gelmezse telefonun sesi okur (yanıt yazıldıktan sonra uzun sessizlik olmasın). */
	static final long FIRST_DEADLINE_MS = 2500;

	/** Gemini sesi bir kez gecikince / gelmeyince bu süre boyunca telefonun sesi okur (ses her yanıtta değişmesin). */
	static final long PHONE_HOLD_MS = 180_000;
	private static volatile long phoneUntil;

	/** Gemini sesi gelmedi: {@link #PHONE_HOLD_MS} boyunca telefonun sesi. */
	static void hold(long now) {
		phoneUntil = now + PHONE_HOLD_MS;
	}

	/** Şu an telefonun sesi mi okumalı (yakın zamanda Gemini sesi gelmedi). */
	static boolean held(long now) {
		return now < phoneUntil;
	}

	/**
	 * Gemini sesiyle oku; olmazsa {@code fallback} (telefonun sesi, verilen metni okur). Arka planda çalışır.
	 * Metin cümle cümle parçalanır: ilk kısa parça hemen istenir ve çalınırken sıradaki hazırlanır (önceden bütün
	 * yanıt tek seferde sese çevriliyordu; uzun yanıtta okuma saniyelerce gecikiyordu). İlk parça
	 * {@link #FIRST_DEADLINE_MS} içinde gelmezse bütün metin telefonun sesiyle okunur; sonraki bir parça
	 * alınamazsa kalan kısmı telefonun sesi okur.
	 */
	public static void speak(Context ctx, String text, java.util.function.Consumer<String> fallback) {
		Context app = ctx.getApplicationContext();
		String key = YoldaGemini.key(app);
		if (key == null) {
			fallback.accept(text);
			return;
		}
		int gen0 = stopGen;
		long t0 = android.os.SystemClock.elapsedRealtime();
		if (held(t0)) {
			YoldaLog.add("Gemini sesi az önce gelmedi: " + ((phoneUntil - t0) / 1000) + " sn daha telefonun sesi okuyor");
			fallback.accept(text);
			return;
		}
		java.util.List<String> parts = chunks(text);
		// 0: bekliyor, 1: Gemini çalıyor, 2: telefonun sesine geçildi (yalnız biri kazanır)
		java.util.concurrent.atomic.AtomicInteger state = new java.util.concurrent.atomic.AtomicInteger();
		android.os.Handler h = me.aap.utils.app.App.get().getHandler();
		h.postDelayed(() -> {
			if (state.compareAndSet(0, 2)) {
				hold(android.os.SystemClock.elapsedRealtime());
				YoldaLog.add("Gemini sesi " + FIRST_DEADLINE_MS + " ms'de gelmedi: telefonun sesi okuyor");
				fallback.accept(text);
			}
		}, FIRST_DEADLINE_MS);
		// iki iş parçacığı: biri çalınırken sıradaki iki parça birden hazırlanır (kısa cümleden sonra bekleme olmasın)
		java.util.concurrent.ExecutorService ex = java.util.concurrent.Executors.newFixedThreadPool(2);
		float pace = YoldaSpeak.PACE_GEMINI[YoldaSpeak.pace(app)];
		new Thread(() -> {
			AudioManager am = app.getSystemService(AudioManager.class);
			AudioFocusRequest focus = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
					.setAudioAttributes(attrs()).build();
			boolean focused = false;
			Out out = null;
			try {
				java.util.List<java.util.concurrent.Future<byte[]>> next = new java.util.ArrayList<>();
				next.add(ex.submit(() -> fetch(key, parts.get(0))));
				for (int i = 0; i < parts.size(); i++) {
					byte[] pcm;
					try {
						pcm = next.get(i).get();
					} catch (Throwable e) {
						pcm = null;
					}
					next.set(i, null); // çalınan parça bellekte kalmasın
					if (i == 0) {
						if (pcm == null) {
							if (state.compareAndSet(0, 2)) {
								hold(android.os.SystemClock.elapsedRealtime());
								h.post(() -> fallback.accept(text));
							}
							return;
						}
						if (!state.compareAndSet(0, 1)) return; // süre doldu, telefonun sesi okuyor
						YoldaLog.add("Gemini sesi " + (android.os.SystemClock.elapsedRealtime() - t0) + " ms'de başladı ("
								+ parts.size() + " parça)");
					} else if (pcm == null) { // kalan kısım telefonun sesiyle
						if (out != null) out.finish(gen0); // önceki parçanın sonu kesilmesin
						String rest = String.join(" ", parts.subList(i, parts.size()));
						YoldaLog.add("Gemini sesi " + (i + 1) + ". parçada alınamadı: kalanı telefonun sesi okuyor");
						hold(android.os.SystemClock.elapsedRealtime());
						state.set(3); // konuşma telefonun sesiyle sürüyor: bitişini o bildirir
						if (stopGen == gen0) h.post(() -> fallback.accept(rest));
						return;
					}
					if (stopGen != gen0) return; // bu arada "dur" denildi
					while ((next.size() < parts.size()) && (next.size() <= i + 2)) {
						String np = parts.get(next.size());
						next.add(ex.submit(() -> fetch(key, np)));
					}
					if (!focused && (am != null)) { // bütün parçalar boyunca müzik kısık kalsın (parça arasında açılmasın)
						am.requestAudioFocus(focus);
						focused = true;
					}
					if (out == null) out = new Out(pace);
					if (!out.write(trim(pcm), gen0)) return;
				}
				if (out != null) out.finish(gen0);
			} catch (Throwable e) {
				YoldaLog.add("Gemini sesi çalınamadı: " + e.getClass().getSimpleName());
			} finally {
				ex.shutdownNow();
				if (out != null) out.release();
				if (focused) am.abandonAudioFocusRequest(focus);
				if (state.get() == 1) YoldaSpeak.done(); // Gemini sesi bitti: bekleyen mikrofon açılışı şimdi
			}
		}, "gemini-voice").start();
	}

	/** Bir parçanın sesi (16 bit PCM); alınamazsa null. */
	@Nullable
	private static byte[] fetch(String key, String part) {
		try {
			for (int mi = modelIdx; mi < MODELS.length; mi++) {
				String url = "https://generativelanguage.googleapis.com/v1beta/models/" + MODELS[mi] + ":generateContent";
				int[] code = new int[1];
				String resp = YoldaGemini.postTo(url, key, body(part), code, 9000);
				if (code[0] == 400) { // düz metin reddedildi: bir kez açık "seslendir" talimatıyla
					YoldaLog.add("Gemini sesi " + MODELS[mi] + ": 400 " + errorMessage(resp) + " · talimatla yeniden");
					resp = YoldaGemini.postTo(url, key, body(sayPrompt(part)), code, 9000);
				}
				if (code[0] == 200) {
					String a = audioBase64(resp);
					if (a == null) return null;
					modelIdx = mi;
					return Base64.decode(a, Base64.DEFAULT);
				}
				YoldaLog.add("Gemini sesi " + MODELS[mi] + ": " + code[0] + " " + errorMessage(resp));
				if (code[0] != 404) return null; // model yoksa sıradaki, diğer hatada telefonun sesi
			}
		} catch (Throwable ex) {
			YoldaLog.add("Gemini sesi alınamadı: " + ex.getClass().getSimpleName());
		}
		return null;
	}

	/**
	 * Okunacak parçalar: cümle sonlarından bölünür; ilk parça kısa (çabuk gelsin, ~90 harf), sonrakiler ~220 harfe
	 * dek birleştirilir. Tek cümle uzunsa bölünmez.
	 */
	static java.util.List<String> chunks(String text) {
		java.util.List<String> sent = new java.util.ArrayList<>();
		java.util.regex.Matcher m = java.util.regex.Pattern.compile("[^.!?…\\n]+[.!?…]*\\s*|\\n+").matcher(text);
		while (m.find()) {
			String s = m.group().trim();
			if (!s.isEmpty()) sent.add(s);
		}
		java.util.List<String> out = new java.util.ArrayList<>();
		StringBuilder cur = new StringBuilder();
		for (String s : sent) {
			int max = out.isEmpty() ? 90 : 220;
			if ((cur.length() > 0) && (cur.length() + 1 + s.length() > max)) {
				out.add(cur.toString());
				cur.setLength(0);
			}
			if (cur.length() > 0) cur.append(' ');
			cur.append(s);
		}
		if (cur.length() > 0) out.add(cur.toString());
		if (out.isEmpty()) out.add(text);
		return out;
	}

	@Nullable
	private static volatile AudioTrack current;
	private static volatile int stopGen;

	/** "Dur", duraklat, mikrofon: Gemini sesini hemen kes. */
	static void stopPlayback() {
		stopGen++;
		AudioTrack t = current;
		if (t != null) try {
			t.pause();
			t.flush();
		} catch (Throwable ignore) {
		}
	}

	/** Ses özellikleri (ilk kullanımda: sınıf Android'siz birim testinde de yüklenebilsin). */
	private static AudioAttributes attrs() {
		return new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANT)
				.setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build();
	}

	/** Parçanın başında / sonunda kalacak en çok sessizlik (ms): cümle arası doğal bir nefes kadar. */
	static final int HEAD_MS = 40, TAIL_MS = 140;

	/** Baştaki ve sondaki uzun sessizliği kırp: model her parçaya yarım saniyeyi bulan boşluk ekliyor. */
	static byte[] trim(byte[] pcm) {
		int n = pcm.length / 2, first = -1, last = -1;
		for (int i = 0; i < n; i++) {
			int v = (short) ((pcm[2 * i] & 0xFF) | (pcm[2 * i + 1] << 8));
			if (Math.abs(v) > 350) {
				if (first < 0) first = i;
				last = i;
			}
		}
		if (first < 0) return pcm; // hep sessiz: dokunma
		int from = Math.max(0, first - RATE * HEAD_MS / 1000);
		int to = Math.min(n, last + 1 + RATE * TAIL_MS / 1000);
		return ((from == 0) && (to == n)) ? pcm : java.util.Arrays.copyOfRange(pcm, from * 2, to * 2);
	}

	/**
	 * Bütün parçaların aktığı tek ses çıkışı: önceden her parça ayrı bir oynatıcıyla çalınıyor, aralarda duyulur
	 * boşluk kalıyordu. Hız sesin perdesini değiştirmeden uygulanır.
	 */
	private static final class Out {
		private final AudioTrack t;
		private final float speed;
		private long frames;

		Out(float pace) {
			int min = AudioTrack.getMinBufferSize(RATE, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT);
			t = new AudioTrack.Builder().setAudioAttributes(attrs())
					.setAudioFormat(new AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(RATE)
							.setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
					.setBufferSizeInBytes(Math.max(min * 2, RATE / 2)).setTransferMode(AudioTrack.MODE_STREAM).build();
			float s = 1f;
			if (pace != 1f) try {
				t.setPlaybackParams(new android.media.PlaybackParams().setSpeed(pace).setPitch(1f)
						.setAudioFallbackMode(android.media.PlaybackParams.AUDIO_FALLBACK_MODE_DEFAULT));
				s = pace;
			} catch (Throwable ignore) { // bu cihaz hızlandıramıyor: doğal hızında
			}
			speed = s;
			current = t;
			t.play();
		}

		/** Sesi sıraya yaz; "dur" denince false. */
		boolean write(byte[] pcm, int gen) {
			int block = RATE / 5; // ~100 ms
			for (int i = 0; i < pcm.length; ) {
				if (gen != stopGen) return false;
				YoldaSpeak.markBusy(); // çalarken de konuşuyor
				int w = t.write(pcm, i, Math.min(block, pcm.length - i));
				if (w <= 0) return false;
				i += w;
				frames += w / 2;
			}
			return gen == stopGen;
		}

		/** Yazılan sesin sonuna dek bekle. */
		void finish(int gen) throws InterruptedException {
			long left = frames - (t.getPlaybackHeadPosition() & 0xFFFFFFFFL);
			long end = android.os.SystemClock.elapsedRealtime() + (long) (Math.max(0, left) * 1000 / (RATE * speed)) + 400;
			while ((gen == stopGen) && ((t.getPlaybackHeadPosition() & 0xFFFFFFFFL) < frames)
					&& (android.os.SystemClock.elapsedRealtime() < end)) Thread.sleep(20);
			if (gen == stopGen) Thread.sleep(60); // ses donanımındaki son kırıntı
		}

		void release() {
			if (current == t) current = null;
			try {
				t.stop();
			} catch (Throwable ignore) {
			}
			t.release();
		}
	}
}
