package me.aap.fermata.ui.fragment;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;

import java.util.Locale;

import me.aap.utils.app.App;
import me.aap.utils.log.Log;

/**
 * Merhaba Yolda'nın sesli yanıtı: komut anlaşılınca kısa bir Türkçe cümleyle söylenir (araçta ekrana bakmadan
 * ne olduğunu duyarsın). Konuşurken çalan müzik kısılır (ducking), bitince eski sesine döner.
 * Ayar: "Sesli yanıt" (Menü) ya da "sesli yanıtı kapat / aç" komutu.
 */
public final class YoldaSpeak {
	private static final String PREFS = "yolda_voice";
	private static final String PREF_REPLY = "voice_reply";
	private static TextToSpeech tts;
	private static boolean ready;
	private static String pending;
	private static AudioFocusRequest focus;
	/** Testler için: son söylenen (ya da söylenmesi istenen) cümle. */
	public static volatile String lastSpoken;

	private YoldaSpeak() {
	}

	private static SharedPreferences prefs(Context ctx) {
		return ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
	}

	public static boolean isEnabled(Context ctx) {
		return prefs(ctx).getBoolean(PREF_REPLY, true);
	}

	public static void setEnabled(Context ctx, boolean on) {
		prefs(ctx).edit().putBoolean(PREF_REPLY, on).apply();
	}

	private static final String PREF_PACE = "voice_pace";
	/** Konuşma hızları: adı, telefonun sesi ve Gemini sesi için çarpan. */
	public static final String[] PACE_NAMES = {"Sakin", "Normal", "Hızlı"};
	static final float[] PACE_TTS = {1.1f, 1.35f, 1.6f};
	static final float[] PACE_GEMINI = {1f, 1.18f, 1.35f};

	/** Seçili konuşma hızı ({@link #PACE_NAMES} sırası), varsayılan Normal. */
	public static int pace(Context ctx) {
		return Math.max(0, Math.min(PACE_NAMES.length - 1, prefs(ctx).getInt(PREF_PACE, 1)));
	}

	public static void setPace(Context ctx, int p) {
		prefs(ctx).edit().putInt(PREF_PACE, Math.max(0, Math.min(PACE_NAMES.length - 1, p))).apply();
	}

	/**
	 * Okunuşu akıtan küçük düzeltmeler: süs işaretleri virgül olur (motor onları okumaya çalışıp duraksıyordu),
	 * uzunluk değişmez ki okunan kelime yazıda doğru yerde parlasın.
	 */
	static String fluent(String text) {
		StringBuilder b = new StringBuilder(text);
		for (int i = 0; i < b.length(); i++) {
			char c = b.charAt(i);
			if ((c == '·') || (c == '•') || (c == '|') || (c == '—')) b.setCharAt(i, ',');
			else if ((c == '\n') && (i > 0) && (".!?,:;…".indexOf(b.charAt(i - 1)) >= 0)) b.setCharAt(i, ' ');
			else if ((c == '*') || (c == '#') || (c == '_')) b.setCharAt(i, ' ');
		}
		return b.toString();
	}

	/** Motoru önceden hazırla (ilk yanıt gecikmesin). */
	public static void warmUp(Context ctx) {
		if (isEnabled(ctx)) init(ctx.getApplicationContext());
	}

	/** Kısa yanıtı söyle (ayar kapalıysa yalnız kaydedilir). */
	public static void say(Context ctx, String text) {
		if ((text == null) || text.isEmpty()) return;
		lastSpoken = text;
		sayAt = android.os.SystemClock.elapsedRealtime();
		YoldaLog.add("Merhaba Yolda yanıtı: " + text);
		if (!isEnabled(ctx)) return;
		// Konuşma istendiği andan bitene dek "konuşuyor": Gemini sesi inerken / çalarken de (yoksa mikrofon
		// 1,2 sn sonra açılıp Gemini'nin söylediklerini yazıyor, "Merhaba Yolda" da onun sesiyle uyanıyordu)
		markBusy();
		if (YoldaGeminiVoice.on(ctx)) { // isteğe bağlı Gemini doğal sesi; olmazsa telefonun sesi
			YoldaGeminiVoice.speak(ctx, text, t -> speakNow(ctx, t));
			return;
		}
		speakNow(ctx, text);
	}

	/** Uyarılar (radar): Merhaba Yolda yanıt ayarından bağımsız; kendi ayarı radar ekranında. */
	public static void sayAlways(Context ctx, String text) {
		if ((text == null) || text.isEmpty()) return;
		speakNow(ctx, text);
	}

	/** Son sesli uyarı ve anı: ikinci uyarı birincinin sözünü kesmesin. */
	private static volatile String alertText;
	private static volatile long alertAt;

	/** Sürüş uyarısı: acil olan hemen, öteki okunmakta olan uyarı bitince (en çok 6 sn bekler) söylenir. */
	public static void sayAlert(Context ctx, String text, boolean urgent) {
		sayAlert(ctx, text, urgent, android.os.SystemClock.elapsedRealtime());
	}

	private static void sayAlert(Context ctx, String text, boolean urgent, long asked) {
		long now = android.os.SystemClock.elapsedRealtime();
		boolean alertOn = isSpeaking() && (alertText != null) && (alertText.equals(spokenText) || (now - alertAt < 1500));
		if (!urgent && alertOn && (now - asked < 6000)) {
			App.get().getHandler().postDelayed(() -> sayAlert(ctx, text, false, asked), 300);
			return;
		}
		alertText = text;
		alertAt = now;
		sayAlways(ctx, text);
	}

	private static void speakNow(Context ctx, String text) {
		markBusy(); // telefonun sesi başlayana dek de konuşuyor sayılır
		Context app = ctx.getApplicationContext();
		App.get().getHandler().post(() -> {
			try {
				init(app);
				if (!ready) {
					pending = text;
					return;
				}
				speak(app, text);
			} catch (Throwable ex) {
				Log.e(ex, "Sesli yanıt verilemedi");
			}
		});
	}

	private static void init(Context app) {
		if (tts != null) return;
		tts = new TextToSpeech(app, status -> {
			if (status != TextToSpeech.SUCCESS) {
				YoldaLog.add("Sesli yanıt: konuşma motoru açılamadı (" + status + ")");
				tts = null;
				pending = null;
				done(); // bekleyen mikrofon açılışı takılı kalmasın
				return;
			}
			Locale tr = new Locale("tr", "TR");
			int r = tts.setLanguage(tr);
			if ((r == TextToSpeech.LANG_MISSING_DATA) || (r == TextToSpeech.LANG_NOT_SUPPORTED))
				YoldaLog.add("Sesli yanıt: Türkçe ses paketi yok, varsayılan dil kullanılıyor");
			preferLocalVoice(tts);
			tts.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
					.setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build());
			tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
				@Override
				public void onStart(String id) {
					long at = sayAt;
					sayAt = 0;
					if (at > 0) YoldaLog.add("Sesli yanıt " + (android.os.SystemClock.elapsedRealtime() - at) + " ms'de başladı (telefonun sesi)");
					markBusy();
					notifyLong(longText);
				}

				@Override
				public void onRangeStart(String id, int start, int end, int frame) { // okunan kelime: yanıt kartında parlar
					java.util.function.IntConsumer l = wordListener;
					if (l != null) App.get().getHandler().post(() -> l.accept(end));
				}

				@Override
				public void onDone(String id) {
					speaking = false;
					spokeAt = android.os.SystemClock.elapsedRealtime();
					abandon(app);
					notifyLong(false);
					runAfter();
				}

				@Override
				public void onError(String id) {
					speaking = false;
					spokeAt = android.os.SystemClock.elapsedRealtime();
					abandon(app);
					notifyLong(false);
					runAfter();
				}
			});
			ready = true;
			String p = pending;
			pending = null;
			if (p != null) speak(app, p);
		});
	}

	/** Yanıtın istendiği an (gecikmeyi günlüğe yazmak için), 0: yok. */
	private static volatile long sayAt;

	/**
	 * Seçili Türkçe ses internet gerektiriyorsa (her cümle sunucudan gelir, okuma geç başlar) telefondaki en iyi
	 * yüklü Türkçe sese geç.
	 */
	private static void preferLocalVoice(TextToSpeech t) {
		try {
			android.speech.tts.Voice cur = t.getVoice();
			if ((cur == null) || !cur.isNetworkConnectionRequired()) return;
			android.speech.tts.Voice best = null;
			for (android.speech.tts.Voice v : t.getVoices()) {
				if (!"tr".equals(v.getLocale().getLanguage()) || v.isNetworkConnectionRequired()) continue;
				if ((v.getFeatures() != null) && v.getFeatures().contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)) continue;
				if ((best == null) || (v.getQuality() > best.getQuality())) best = v;
			}
			if (best != null) {
				t.setVoice(best);
				YoldaLog.add("Sesli yanıt: internetsiz Türkçe ses seçildi (" + best.getName() + ")");
			}
		} catch (Throwable ignore) {
		}
	}

	/** Ekranda "Okumayı durdur" düğmesini gösterecek dinleyici (true: uzun okuma başladı, false: bitti / durdu). */
	@androidx.annotation.Nullable
	public static volatile java.util.function.Consumer<Boolean> longListener;
	private static volatile boolean longText;
	/** Telefonun sesiyle okurken okunan son kelimenin bittiği yer (Gemini sesinde bilinmez, çağrılmaz). */
	@androidx.annotation.Nullable
	public static volatile java.util.function.IntConsumer wordListener;
	/** Şu an okunan metin. */
	@androidx.annotation.Nullable
	public static volatile String spokenText;

	private static void notifyLong(boolean on) {
		java.util.function.Consumer<Boolean> l = longListener;
		if (l != null) App.get().getHandler().post(() -> l.accept(on));
	}

	/** Şu an konuşuyor mu. */
	public static boolean isSpeaking() {
		// konuşma başlamadan takılı kalırsa (motor yanıt vermedi) 45 sn sonra konuşmuyor say
		return speaking && (android.os.SystemClock.elapsedRealtime() - busyAt < 45_000);
	}

	/** Konuşmayı hemen kes (haber okuma, uzun yanıt): ekrandaki düğme, duraklat tuşu, "dur / sus", mikrofon. */
	public static void stop() {
		if (after != null) me.aap.fermata.ui.fragment.YoldaWake.assistantBusy = false; // bekleyen dinleme iptal: "Merhaba Yolda" takılı kalmasın
		after = null;
		pending = null;
		boolean was = speaking;
		speaking = false;
		spokeAt = android.os.SystemClock.elapsedRealtime();
		try {
			if (tts != null) tts.stop();
		} catch (Throwable ignore) {
		}
		YoldaGeminiVoice.stopPlayback();
		if (was) YoldaLog.add("Sesli okuma durduruldu");
		notifyLong(false);
	}

	private static void speak(Context app, String text) {
		spokenText = text;
		longText = text.length() > 120; // haber başlıkları, uzun yanıtlar: durdurma düğmesi göster
		AudioManager am = (AudioManager) app.getSystemService(Context.AUDIO_SERVICE);
		if (am != null) {
			focus = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
					.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
							.setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build())
					.setOnAudioFocusChangeListener(f -> {
					}).build();
			am.requestAudioFocus(focus);
		}
		tts.setSpeechRate(PACE_TTS[pace(app)]); // her okumada: ayar değişince hemen geçerli
		tts.speak(fluent(text), TextToSpeech.QUEUE_FLUSH, null, "yolda-" + System.nanoTime());
	}

	private static void abandon(Context app) {
		AudioFocusRequest f = focus;
		focus = null;
		AudioManager am = (AudioManager) app.getSystemService(Context.AUDIO_SERVICE);
		if ((am != null) && (f != null)) am.abandonAudioFocusRequest(f);
	}

	@androidx.annotation.Nullable
	private static volatile Runnable after;

	/**
	 * Şu anki konuşma bitince (ses kapalıysa ya da konuşmuyorsa 400 ms sonra) bir kez çalıştır: Gemini soru sorunca
	 * mikrofonun kendi sesini duymadan açılması için.
	 */
	public static void afterSpeech(Runnable r) {
		after = r;
		long t0 = android.os.SystemClock.elapsedRealtime();
		App.get().getHandler().postDelayed(new Runnable() {
			@Override
			public void run() {
				if (after != r) return;
				// konuşma bitti (ya da hiç başlamadı: ses kapalı); takılı kalan durum 60 sn sonra yok sayılır
				if (!isSpeaking() || (android.os.SystemClock.elapsedRealtime() - t0 > 60_000)) runAfter();
				else App.get().getHandler().postDelayed(this, 200);
			}
		}, 300); // önceden 600: konuşma bitince mikrofon daha çabuk açılsın
	}

	/** Konuşma istendi (henüz başlamamış olabilir: Gemini sesi iniyor, motor hazırlanıyor). */
	static void markBusy() {
		busyAt = android.os.SystemClock.elapsedRealtime();
		speaking = true;
	}

	/** Gemini sesi bitti / kesildi: konuşma bitti say (bekleyen mikrofon açılışı şimdi). */
	static void done() {
		speaking = false;
		spokeAt = android.os.SystemClock.elapsedRealtime();
	}

	private static volatile long busyAt;

	private static void runAfter() {
		Runnable r = after;
		after = null;
		if (r != null) App.get().getHandler().postDelayed(r, 400);
	}

	private static volatile boolean speaking;
	private static volatile long spokeAt;

	/** Yolda şu an konuşuyor ya da az önce konuştu ("Ben Yolda…" kendi sesiyle "Merhaba Yolda"yı açmasın). */
	public static boolean recentlySpoke() {
		return isSpeaking() || (android.os.SystemClock.elapsedRealtime() - spokeAt < 2500); // yankı kuyruğu da sayılır
	}

	/** "Merhaba Yolda" duyulunca kısa bip: dinlemeye başladığını ekrana bakmadan anla. */
	public static void wakeBeep() {
		try {
			ToneGenerator tg = new ToneGenerator(AudioManager.STREAM_MUSIC, 70);
			tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 160);
			App.get().getHandler().postDelayed(tg::release, 400);
		} catch (Throwable ex) {
			Log.d(ex, "Bip çalınamadı");
		}
	}
}
