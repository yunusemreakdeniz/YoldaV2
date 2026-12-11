package me.aap.fermata.ui.fragment;

import android.Manifest;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.annotation.Nullable;

import org.vosk.LibVosk;
import org.vosk.LogLevel;
import org.vosk.Model;
import org.vosk.Recognizer;
import org.vosk.android.RecognitionListener;
import org.vosk.android.SpeechService;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.view.YoldaStyle;
import me.aap.utils.app.App;
import me.aap.utils.log.Log;
import me.aap.utils.ui.UiUtils;

/**
 * "Hey Yolda" uyandırma sözcüğü: cihazda, internetsiz çalışan açık kaynak Vosk ses tanıma (Apache-2.0)
 * yalnız birkaç sözcüklük dilbilgisiyle dinler; "Hey Yolda" duyunca Yolda'nın sesli asistanını açar.
 * Türkçe küçük model (~37 MB) ilk açılışta bir kez indirilir. Uygulama ekrandayken dinler, sesli asistan
 * konuşurken susar, sonra yeniden dinler.
 */
public final class YoldaWake {
	private static final String PREF = "wake_enabled";
	private static final String MODEL_URL = "https://alphacephei.com/vosk/models/vosk-model-small-tr-0.3.zip";
	private static final String MODEL_DIR = "vosk-tr";
	static final String GRAMMAR =
			"[\"hey yolda\", \"ey yolda\", \"yolda\", \"hey yola\", \"ey yola\", \"yola\", \"[unk]\"]";

	/** Model yükleme / mikrofon açma tek bir arka plan iş parçacığında, sırayla (iki dinleyici açılmasın). */
	private static final java.util.concurrent.ExecutorService EXEC = java.util.concurrent.Executors.newSingleThreadExecutor();
	private static Model model;
	/** Tek tanıyıcı, her dinlemede sıfırlanıp yeniden kullanılır (önceden her seferinde yenisi açılıp bellek sızıyordu). */
	private static Recognizer recognizer;
	/** Her başlat/durdur isteğinde artar: araya durdurma girdiyse geç biten başlatma çöpe atılır. */
	private static int gen;
	private static boolean starting;
	@Nullable
	private static SpeechService service;
	@Nullable
	private static MainActivityDelegate owner;
	/**
	 * Araç ekranı (açıksa): "Hey Yolda" komutu her zaman araçta işlenir. Önceden telefon ekranı bir kez öne gelince
	 * komut telefonda işleniyor, araçta "dinliyor ama bir şey yapmıyor" oluyordu.
	 */
	private static MainActivityDelegate carOwner;

	/** Ekran kapandı: ona bağlı dinleyici sahipliği bırakılır. */
	public static void forget(MainActivityDelegate a) {
		visible.remove(a);
		if (carOwner == a) carOwner = null;
		if (owner == a) owner = (carOwner != null) ? carOwner : null;
		releaseIfHidden(a.getContext());
	}

	/** Ekranda olan Yolda ekranları (telefon / araç). */
	private static final java.util.Set<MainActivityDelegate> visible = new java.util.HashSet<>();

	/**
	 * Mikrofon yalnız Yolda ekrandayken ya da araç ekranı bağlıyken açık olabilir. Uygulama kapatılınca / arka plana
	 * geçince (araç yoksa) dinleme ve mikrofon hizmeti kesin kapanır; hata ya da asistan bitişi yeniden açamaz
	 * (önceden kapatılan uygulama mikrofonu kullanmayı sürdürüyordu).
	 */
	static boolean allowed() {
		return !visible.isEmpty() || (carOwner != null);
	}

	/** Ekran öne geldi: dinlemeye izin ver ve başla (açıksa). */
	public static void resumed(MainActivityDelegate a) {
		visible.add(a);
		start(a);
	}

	private static void releaseIfHidden(Context ctx) {
		if (allowed()) return;
		boolean was = !paused;
		paused = true;
		assistantBusy = false;
		stopService();
		YoldaWakeService.stop(ctx);
		if (was) YoldaLog.add("Hey Yolda: uygulama ekranda değil, mikrofon kapatıldı"); // zaten kapalıysa yazma
	}
	private static boolean paused;
	private static boolean downloading;
	private static long lastWake;

	private YoldaWake() {
	}

	public static boolean isEnabled(Context ctx) {
		// Varsayılan açık: mikrofon izni verilmişse "Hey Yolda" kurulumsuz çalışsın
		return prefs(ctx).getBoolean(PREF, true);
	}

	public static boolean isModelReady(Context ctx) {
		// Türkçe küçük model eski düzende (final.mdl kökte; conf/ am/ yok): önceden hazır sayılmıyor, her
		// açılışta yeniden açılıyor ve dinleme hiç başlamıyordu
		File d = modelDir(ctx);
		return new File(d, "final.mdl").isFile() || new File(d, "am/final.mdl").isFile()
				|| new File(d, "conf").isDirectory() || new File(d, "am").isDirectory();
	}

	/** Menüden aç/kapat; açılırken model yoksa indirilir. */
	public static void setEnabled(MainActivityDelegate a, boolean on) {
		Context ctx = a.getContext();
		prefs(ctx).edit().putBoolean(PREF, on).apply();
		if (on) {
			YoldaWakeService.start(ctx);
			start(a);
		} else {
			stop();
			YoldaWakeService.stop(ctx);
		}
	}

	/** Şu an dinliyor mu (sesli düğmedeki yeşil nokta). */
	public static boolean isListening() {
		return service != null;
	}

	/** Uygulama ekrana gelince (ve sesli asistan bitince) çağrılır. */
	public static void start(MainActivityDelegate a) {
		Context ctx = a.getContext();
		if (a.isCarActivity()) carOwner = a;
		if (!allowed()) return; // ekranda değil: mikrofon açılmaz
		owner = a;
		paused = false;
		if (!isEnabled(ctx) || (service != null) || starting) return;
		if (ctx.checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
			YoldaLog.add("Hey Yolda: mikrofon izni yok");
			return;
		}
		// Telefonda uygulama açıkken mikrofon hizmetini başlat: araçtayken (telefonda arka planda) de duyulsun.
		// İzin yokken başlatılmaz (mikrofon türündeki hizmet izinsiz açılınca Android uygulamayı kapatıyor).
		if (!a.isCarActivity()) YoldaWakeService.start(ctx);
		if (!isModelReady(ctx)) {
			if (hasBundledModel(ctx)) extractBundled(a); // APK'nın içindeki model: internetsiz açılır
			else download(a);
			return;
		}
		starting = true;
		int g = ++gen;
		String dir = modelDir(ctx).getAbsolutePath();
		EXEC.submit(() -> {
			SpeechService s = null;
			Throwable fail = null;
			try {
				LibVosk.setLogLevel(LogLevel.WARNINGS);
				if (model == null) model = new Model(dir);
				if (recognizer == null) {
					recognizer = new Recognizer(model, 16000.0f, GRAMMAR);
					recognizer.setWords(true); // sözcük güveni: yanlış uyanmayı ayıklamak için
				}
				else recognizer.reset();
				s = new SpeechService(recognizer, 16000.0f);
			} catch (Throwable ex) {
				fail = ex;
			}
			SpeechService fs = s;
			Throwable ff = fail;
			App.get().getHandler().post(() -> {
				starting = false;
				if (fs == null) { // çoğunlukla mikrofon o an başka bir uygulamada: biraz sonra yeniden dene
					Log.e(ff, "Hey Yolda başlatılamadı");
					YoldaLog.add("Hey Yolda başlatılamadı: " + ff);
					if (!paused) retrySoon(3000);
					return;
				}
				if ((g != gen) || paused || (owner == null) || !isEnabled(ctx) || (service != null) || !allowed()) {
					try {
						fs.shutdown();
					} catch (Throwable ignore) {
					}
					// bu arada durdurulup yeniden istendiyse (asistan bitti) şimdi başlat
					if (!paused && (owner != null) && (service == null) && isEnabled(ctx) && allowed()) start(owner);
					return;
				}
				service = fs;
				fs.startListening(listener);
				YoldaLog.add("Hey Yolda: dinliyor (" + (a.isCarActivity() ? "araç" : "telefon") + ")");
				App.get().getHandler().postDelayed(() -> checkSilenced(a, fs), 3000);
			});
		});
	}

	/** Son denetimde Android mikrofonu susturuyor muydu (test ve tanı için). */
	static volatile boolean silenced;
	private static boolean silencedNoticeShown;

	/**
	 * Android arka plandaki uygulamaya mikrofonu sessiz verir (hata da vermez): araç bağlıyken telefonda Yolda
	 * açılmadıysa "Hey Yolda" hiçbir şey duymaz. Bunu algılayıp nedenini söyler.
	 */
	private static void checkSilenced(MainActivityDelegate a, SpeechService s) {
		if ((service != s) || (Build.VERSION.SDK_INT < 29)) return;
		try {
			android.media.AudioManager am = a.getContext().getSystemService(android.media.AudioManager.class);
			boolean sil = false;
			for (android.media.AudioRecordingConfiguration c : am.getActiveRecordingConfigurations()) {
				if (c.isClientSilenced()) sil = true;
			}
			silenced = sil;
			if (!sil) return;
			YoldaLog.add("Hey Yolda: Android mikrofonu susturuyor (Yolda telefonda arka planda, hizmet başlamamış)");
			if (!silencedNoticeShown) {
				silencedNoticeShown = true;
				UiUtils.showInfo(a.getContext(), "“Hey Yolda” şu an duyamıyor: Android mikrofonu kapattı. Arabaya "
						+ "bağlanmadan önce telefonda Yolda'yı bir kez aç; bildirimde “Hey Yolda dinliyor” görünür.");
			}
		} catch (Throwable ex) {
			Log.d(ex);
		}
	}

	/** Sesli asistan mikrofonu kullanırken. */
	public static void pause() {
		paused = true;
		stopService();
	}

	/**
	 * Bir ekran arka plana geçti. Araç bağlanınca telefondaki uygulama arka plana geçer; araç ekranı
	 * dinlerken telefonun duraklaması dinlemeyi kapatmamalı (önceki hata buydu).
	 */
	public static void pause(MainActivityDelegate a) {
		visible.remove(a);
		if (!allowed()) { // ne telefonda ne araçta ekranda: her şeyi kapat
			releaseIfHidden(a.getContext());
			return;
		}
		if ((owner != null) && (owner != a)) return;
		YoldaLog.add("Hey Yolda: dinleme durdu (ekran arka planda)");
		pause();
	}

	public static void stop() {
		paused = true;
		stopService();
	}

	/** Sesli asistan bitince biraz bekleyip yeniden dinlemeye başla. */
	public static void resumeSoon() {
		if (!allowed()) return; // uygulama kapatıldı / arka planda: yeniden dinleme yok
		paused = false;
		retrySoon(1200);
	}

	/** Sesli asistan dinliyor: "Hey Yolda" mikrofonu almasın (ikinci komutta mikrofon çakışıyordu). */
	public static volatile boolean assistantBusy;

	private static void retrySoon(long delay) {
		MainActivityDelegate a = owner;
		if (a == null) return;
		App.get().getHandler().postDelayed(() -> {
			if (assistantBusy) { // asistan hâlâ dinliyor: biraz sonra yeniden dene
				if (!paused) retrySoon(1500);
				return;
			}
			if ((owner == a) && (service == null) && !paused && allowed()) start(a);
		}, delay);
	}

	/**
	 * Dinlemeyi hemen bırakır: mikrofon bu çağrı dönünce boştur (sesli asistan hemen ardından mikrofonu
	 * açabilir). Vosk'un okuma iş parçacığı en fazla bir ses parçası (~0,2 sn) sonra durur.
	 */
	private static void stopService() {
		gen++;
		SpeechService s = service;
		service = null;
		if (s != null) {
			try {
				s.stop();
				s.shutdown();
			} catch (Throwable ignore) {
			}
		}
	}

	private static final RecognitionListener listener = new RecognitionListener() {
		@Override
		public void onPartialResult(String hypothesis) {
			check(hypothesis);
		}

		@Override
		public void onResult(String hypothesis) {
			check(hypothesis);
		}

		@Override
		public void onFinalResult(String hypothesis) {
			check(hypothesis);
		}

		@Override
		public void onError(Exception e) {
			Log.e(e, "Hey Yolda dinleme hatası");
			stopService();
			resumeSoon();
		}

		@Override
		public void onTimeout() {
			stopService();
			resumeSoon();
		}
	};

	static boolean isWake(String json) {
		return isWake(json, false);
	}

	static boolean isWake(String json, boolean playing) {
		return isWake(json, playing, true);
	}

	private static final java.util.Set<String> STRONG = new java.util.HashSet<>(java.util.Arrays.asList(
			"hey yolda", "ey yolda", "hey yol da", "heyolda", "eyolda"));

	/** Sıkı kip (varsayılan): yanlış uyanmaya karşı yüksek güven eşiği. Normal kip eski, daha duyarlı eşik. */
	static final double CONF_STRICT = 0.88, CONF_NORMAL = 0.6;

	/**
	 * Uyandırma sözcüğü mü. Türkçe küçük model "hey"i çoğunlukla duymaz, "hey yolda"yı tek "yolda" olarak verir;
	 * bu yüzden "yolda" tek başına kabul edilir ama yalnız sıkı koşullarla (yanlış uyanma: sohbet, radyo, müzik):
	 * <ul>
	 * <li>yalnız kesin sonuç (ara sonuçlar gürültülü, sayılmaz),</li>
	 * <li>sonuç yalnız uyandırma sözcüğü: önünde en çok bir bilinmeyen ("hey"), ardında hiçbir şey,</li>
	 * <li>sözcük güveni sıkı kipte en az 0.88 (gerçek "hey yolda" kayıtlarında 0.94-0.99),</li>
	 * <li>"yolda" 0.15-1.2 sn sürmeli (çok kısa gürültü, uzatılmış sözcük değil; araçta kısa söylenen
	 * gerçek "hey yolda" 0.18 sn, güven 0.92 geldi),</li>
	 * <li>tek "yola" uyandırmaz (gündelik sözcük); bir şey çalarken yalnız açıkça "hey yolda".</li>
	 * </ul>
	 *
	 * @param playing hoparlörden ses geliyor
	 * @param strict  sıkı kip (Menü → "Hey Yolda" hassasiyeti)
	 */
	static boolean isWake(String json, boolean playing, boolean strict) {
		if (json == null) return false;
		String s = json.toLowerCase(new Locale("tr"));
		boolean partial = s.contains("\"partial\"");
		if (partial && strict) return false;
		String text;
		java.util.Map<String, Double> conf = new java.util.HashMap<>();
		double dur = -1;
		try {
			org.json.JSONObject o = new org.json.JSONObject(s);
			text = o.optString(partial ? "partial" : "text", "");
			org.json.JSONArray r = o.optJSONArray("result");
			if (r != null) for (int i = 0; i < r.length(); i++) {
				org.json.JSONObject w = r.getJSONObject(i);
				String word = w.optString("word");
				conf.merge(word, w.optDouble("conf", 1), Math::min);
				if (word.equals("yolda") && w.has("start") && w.has("end")) dur = w.optDouble("end") - w.optDouble("start");
			}
		} catch (Throwable ex) {
			int q = s.lastIndexOf(':');
			if (q < 0) return false;
			text = s.substring(q + 1).replaceAll("[\"{}]+", " ");
		}
		String[] words = text.trim().split("\\s+");
		int lead = 0;
		while ((lead < words.length) && words[lead].equals("[unk]")) lead++;
		if (lead > 1) return false; // önünde birden çok bilinmeyen sözcük: uzun cümlenin içi
		StringBuilder b = new StringBuilder();
		for (int i = lead; i < words.length; i++) {
			if (words[i].equals("[unk]")) return false; // ardından konuşma sürüyor ("yola çıkalım")
			if (!words[i].isEmpty()) b.append(b.length() > 0 ? " " : "").append(words[i]);
		}
		String r = b.toString();
		double min = strict ? (playing ? 0.93 : CONF_STRICT) : CONF_NORMAL;
		// "hey" ile "yolda" ikisi de ayrı ayrı duyuldu: kazara olması çok zor, araç gürültüsünde güven 0.6'ya
		// düşüyor (araç günlüğü 10 Ara: müzik çalarken "hey 0.62 yolda 0.63" açmadı)
		boolean explicit = (lead == 0) && (r.equals("hey yolda") || r.equals("ey yolda"));
		if (explicit) min = Math.min(min, CONF_NORMAL);
		// "yola yolda" / "hey yola yolda": "hey" "yola" diye duyulmuş, son sözcük kesin "yolda" (0.95)
		String[] rw = r.split(" ");
		if (!partial && (lead == 0) && (rw.length >= 2) && (rw.length <= 3) && rw[rw.length - 1].equals("yolda")) {
			boolean lead2 = true;
			for (int i = 0; i < rw.length - 1; i++)
				if (!java.util.Arrays.asList("hey", "ey", "yola").contains(rw[i])) lead2 = false;
			Double cy = conf.get("yolda");
			if (lead2 && rw[rw.length - 2].equals("yola") && (cy != null) && (cy >= min)
					&& (!strict || ((dur >= MIN_DUR) && (dur <= 1.2)))) return true;
		}
		for (String w : new String[]{"hey", "ey", "yolda", "yola", "yol", "da"}) {
			Double c = conf.get(w);
			if ((c != null) && (c < min)) return false;
		}
		if (strict && (dur >= 0) && ((dur < MIN_DUR) || (dur > 1.2))) return false;
		if (STRONG.contains(r)) return (lead == 0) || !playing;
		if (!strict && (r.equals("hey yola") || r.equals("ey yola"))) return lead == 0;
		// tek "yolda" (sohbette "yoldayım", "yolda kaldık" da böyle çıkar): sıkı kipte sözcük güveni ve süresi
		// bilinmeli (önceden güven bilgisi yokken de uyanıyordu: gereksiz açılma)
		if (r.equals("yolda")) return !partial && !playing && (!strict || (!conf.isEmpty() && (dur >= 0)));
		if (r.equals("yola")) return !strict && !partial && !playing;
		return false;
	}

	/** Son duyulan (uyandırma olmayan) konuşma: sohbetin ortasındaki "yolda" uyandırmasın. */
	private static long lastSpeechAt;
	/** Son "neredeyse uyandırma" (tek başına "yolda", güven eşiğin altında). */
	private static long lastNearAt;

	static final double MIN_DUR = 0.15;
	/** İkinci deneme bu süre içinde gelirse sayılır (kullanıcı duyulmadığını görüp yineliyor). */
	static final long REPEAT_MS = 120_000; // araçta denemeler 80-100 sn arayla geldi (11 Ara)

	/**
	 * Tek başına söylenmiş ama sıkı eşiğe takılmış "yolda" (araç gürültüsünde güven 0.6-0.7 geliyor): kesin sonuç,
	 * yalnız uyandırma sözcüğü, güven en az 0.6, süre doğal, bir şey çalmıyor.
	 */
	static boolean nearWake(String json, boolean playing) {
		return !playing && (json != null) && !json.contains("\"partial\"") && isWake(json, false, false)
				&& wakeDurOk(json);
	}

	private static boolean wakeDurOk(String json) {
		try {
			org.json.JSONArray r = new org.json.JSONObject(json).optJSONArray("result");
			if (r == null) return false; // güven/süre bilinmiyor: yinelemeyle uyandırma yok
			for (int i = 0; i < r.length(); i++) {
				org.json.JSONObject w = r.getJSONObject(i);
				if (!w.optString("word").equals("yolda")) continue;
				double d = w.optDouble("end", -1) - w.optDouble("start", 0);
				return (d >= MIN_DUR) && (d <= 1.2);
			}
		} catch (Throwable ignore) {
		}
		return false;
	}

	/**
	 * İkinci "neredeyse" deneme: öncekinden sonra 60 sn içinde ve arada başka konuşma yok. Sohbette "yolda" tek
	 * başına iki kez, arada hiç konuşma olmadan pek çıkmaz; kullanıcı duyulmayınca yineler.
	 */
	static boolean repeatWake(long now, long lastNear, long lastSpeech) {
		// iki ayrı kesin sonuç: araçta peş peşe söylenen iki deneme 1,2 sn arayla geldi (araç günlüğü 10 Ara)
		return (lastNear > 0) && (now - lastNear <= REPEAT_MS) && (now - lastNear >= 800) && (lastSpeech < lastNear);
	}

	/** Son ara sonuçta "yolda" duyulduğu an (kesin sonuç sonra "yola" diye gelebiliyor). */
	private static long lastPartialYoldaAt;

	/**
	 * Tek başına "yola": araçta "hey yolda" çoğu kez yalnız "yola" diye geliyor (araç günlüğü 10 Ara: 0.97, 0.78,
	 * 0.59, 0.35; ara sonuç "yolda"). Tek başına uyandırmaz (gündelik sözcük), yalnız "neredeyse" sayılır: ikinci kez
	 * söylenirse açılır. Tek başına düşük güvenli "yolda" da böyle. Güven en az 0.4 (bir şey çalarken 0.55); ara sonuç
	 * az önce "yolda" dediyse güvene bakılmaz.
	 */
	static boolean loneYola(String json, boolean playing, boolean partialYolda) {
		if ((json == null) || json.contains("\"partial\"")) return false;
		try {
			org.json.JSONObject o = new org.json.JSONObject(json);
			String[] w = o.optString("text", "").trim().split("\\s+");
			int lead = (w.length == 2 && w[0].equals("[unk]")) ? 1 : 0;
			if ((w.length - lead != 1) || !(w[lead].equals("yola") || w[lead].equals("yolda"))) return false;
			String word = w[lead];
			org.json.JSONArray r = o.optJSONArray("result");
			if (r == null) return false;
			for (int i = 0; i < r.length(); i++) {
				org.json.JSONObject x = r.getJSONObject(i);
				if (!x.optString("word").equals(word)) continue;
				double d = x.optDouble("end", -1) - x.optDouble("start", 0);
				if ((d < MIN_DUR) || (d > 1.2)) return false;
				// araç günlüğü 11 Ara: TV çalarken "yola" 0.585, tek "yolda" 0.41 geldi
				return partialYolda || (x.optDouble("conf", 0) >= (playing ? 0.55 : 0.4));
			}
		} catch (Throwable ignore) {
		}
		return false;
	}

	/** Uyandırma sözcüğü tek başına mı söylendi: önceki konuşmadan en az 2 sn sonra (sıkı kipte). */
	static boolean isolated(long now, long lastSpeech, boolean strict) {
		return !strict || (now - lastSpeech >= 2000);
	}

	/** Sonuçta (ara sonuç değil) uyandırma dışında konuşma var mı. */
	static boolean hasSpeech(@androidx.annotation.Nullable String json) {
		if ((json == null) || json.contains("\"partial\"")) return false;
		try {
			String t = new org.json.JSONObject(json).optString("text", "").trim();
			return !t.isEmpty();
		} catch (Throwable ex) {
			return false;
		}
	}

	public static boolean isStrict(Context ctx) {
		return ctx.getApplicationContext().getSharedPreferences(YoldaStyle.PREFS, Context.MODE_PRIVATE).getBoolean("wake_strict", true);
	}

	public static void setStrict(Context ctx, boolean on) {
		ctx.getApplicationContext().getSharedPreferences(YoldaStyle.PREFS, Context.MODE_PRIVATE).edit().putBoolean("wake_strict", on).apply();
	}

	private static void check(String json) {
		if ((json != null) && json.contains("yol")) YoldaLog.add("Hey Yolda: duyulan " + json.replaceAll("\\s+", " "));
		if (assistantBusy) return; // asistan zaten açık / dinliyor: kendiliğinden ikinci kez açılmasın
		boolean playing = false;
		try {
			MainActivityDelegate o = (carOwner != null) ? carOwner : owner;
			playing = (o != null) && o.getMediaSessionCallback().isPlaying();
			android.media.AudioManager am = App.get().getSystemService(android.media.AudioManager.class);
			if (am != null) {
				int mode = am.getMode();
				// telefon görüşmesi: karşı tarafın "yoldayım"ı asistanı açmasın
				if ((mode == android.media.AudioManager.MODE_IN_CALL) || (mode == android.media.AudioManager.MODE_IN_COMMUNICATION)) return;
				// başka uygulama da ses çalıyor (radyo, navigasyon sesi, Spotify): sıkı eşik, yalnız açık "hey yolda"
				if (am.isMusicActive()) playing = true;
			}
		} catch (Throwable ignore) {
		}
		MainActivityDelegate oo = (carOwner != null) ? carOwner : owner;
		boolean strict = (oo == null) || isStrict(oo.getContext());
		long t0 = System.currentTimeMillis();
		if ((json != null) && json.contains("\"partial\"") && json.contains("yolda")) lastPartialYoldaAt = t0;
		if (!isWake(json, playing, strict)) {
			if ((strict && nearWake(json, playing)) || loneYola(json, playing, t0 - lastPartialYoldaAt < 3000)) {
				if (repeatWake(t0, lastNearAt, lastSpeechAt)) {
					YoldaLog.add("Hey Yolda: ikinci denemede kabul edildi (güven düşüktü)");
					lastNearAt = 0;
				} else {
					lastNearAt = t0;
					YoldaLog.add("Hey Yolda: güven düşük, bir kez daha söylenirse açılır");
					return;
				}
			} else {
				if (hasSpeech(json)) lastSpeechAt = t0; // sohbet sürüyor
				return;
			}
		}
		if (!isolated(t0, lastSpeechAt, strict)) {
			YoldaLog.add("Hey Yolda: konuşmanın ortasında, sayılmadı");
			lastSpeechAt = t0;
			return;
		}
		if (YoldaSpeak.recentlySpoke()) { // Yolda'nın kendi sesi ("Ben Yolda…")
			YoldaLog.add("Hey Yolda: kendi sesi, sayılmadı");
			return;
		}
		long now = System.currentTimeMillis();
		if (now - lastWake < 3000) return;
		lastWake = now;
		MainActivityDelegate a = (carOwner != null) ? carOwner : owner;
		if (a == null) return;
		YoldaLog.add("Hey Yolda duyuldu (" + (a.isCarActivity() ? "araç" : "telefon") + " ekranında işleniyor)");
		pause(); // mikrofonu sesli asistana bırak
		YoldaSpeak.wakeBeep(); // ekrana bakmadan dinlemeye başladığını anla
		App.get().getHandler().postDelayed(() -> {
			try {
				a.startVoiceAssistant();
			} catch (Throwable ex) {
				Log.e(ex, "Sesli asistan açılamadı");
				resumeSoon();
			}
		}, 250);
	}

	// ---- model indirme ----

	private static boolean downloadNoticeShown;
	private static long lastFail;

	private static void download(MainActivityDelegate a) {
		if (downloading) return;
		// Başarısız olduysa her açılışta yeniden deneyip uyarı göstermesin: 10 dakika bekle
		if ((lastFail > 0) && (System.currentTimeMillis() - lastFail < 10 * 60_000L)) return;
		downloading = true;
		Context ctx = a.getContext().getApplicationContext();
		if (!downloadNoticeShown) {
			downloadNoticeShown = true;
			UiUtils.showInfo(a.getContext(), "“Hey Yolda” için Türkçe ses modeli indiriliyor (37 MB, bir kez)…");
		}
		YoldaLog.add("Hey Yolda modeli indiriliyor");
		App.get().getExecutor().submit(() -> {
			File tmp = new File(ctx.getCacheDir(), "vosk-tr.zip");
			try {
				HttpURLConnection c = (HttpURLConnection) new URL(MODEL_URL).openConnection();
				c.setConnectTimeout(20000);
				c.setReadTimeout(60000);
				c.setInstanceFollowRedirects(true);
				c.setRequestProperty("User-Agent", "Yolda/2");
				int code = c.getResponseCode();
				if (code != 200) throw new java.io.IOException("Sunucu yanıtı " + code);
				try (InputStream in = new BufferedInputStream(c.getInputStream());
						 OutputStream out = new FileOutputStream(tmp)) {
					byte[] buf = new byte[65536];
					for (int n; (n = in.read(buf)) > 0; ) out.write(buf, 0, n);
				}
				unzip(tmp, modelDir(ctx));
				YoldaLog.add("Hey Yolda modeli indirildi");
				App.get().getHandler().post(() -> {
					downloading = false;
					UiUtils.showInfo(a.getContext(), "Hazır: “Hey Yolda” deyince asistan açılır");
					start(a);
				});
			} catch (Throwable ex) {
				Log.e(ex, "Model indirilemedi");
				YoldaLog.add("Hey Yolda modeli indirilemedi: " + ex);
				App.get().getHandler().post(() -> {
					downloading = false;
					lastFail = System.currentTimeMillis();
					UiUtils.showInfo(a.getContext(), "Ses modeli indirilemedi; internet bağlantısını kontrol et");
				});
			} finally {
				//noinspection ResultOfMethodCallIgnored
				tmp.delete();
			}
		});
	}

	/** Zip'teki tek üst klasörü atlayarak hedefe açar (vosk-model-small-tr-0.3/… → vosk-tr/…). */
	private static final String BUNDLED = "vosk-tr.zip";

	/** Test: modeli (gerekirse gömülüden açarak) hazırlar; bu iş parçacığında, eşzamanlı. */
	static File prepareModelSync(Context ctx) throws Exception {
		File d = modelDir(ctx);
		if (!isModelReady(ctx)) {
			try (InputStream in = ctx.getAssets().open(BUNDLED)) {
				unzip(in, d);
			}
		}
		return d;
	}

	/** APK'nın içinde ses modeli var mı (GitHub derlemesi gömer). */
	static boolean hasBundledModel(Context ctx) {
		try (InputStream in = ctx.getAssets().open(BUNDLED)) {
			return in.read() >= 0;
		} catch (Exception ex) {
			return false;
		}
	}

	/** İçteki modeli bir kez açar (internet gerekmez), sonra dinlemeye başlar. */
	private static void extractBundled(MainActivityDelegate a) {
		if (downloading) return;
		downloading = true;
		Context ctx = a.getContext().getApplicationContext();
		YoldaLog.add("Hey Yolda modeli uygulamanın içinden açılıyor");
		App.get().getExecutor().submit(() -> {
			try (InputStream in = ctx.getAssets().open(BUNDLED)) {
				unzip(in, modelDir(ctx));
				YoldaLog.add("Hey Yolda modeli hazır (gömülü)");
				App.get().getHandler().post(() -> {
					downloading = false;
					if (isModelReady(ctx)) start(a);
					else YoldaLog.add("Hey Yolda: model açıldı ama tanınmadı; dosyalar: "
							+ java.util.Arrays.toString(modelDir(ctx).list()));
				});
			} catch (Throwable ex) {
				Log.e(ex, "Gömülü model açılamadı");
				YoldaLog.add("Gömülü model açılamadı: " + ex + "; internetten indirilecek");
				App.get().getHandler().post(() -> {
					downloading = false;
					download(a);
				});
			}
		});
	}

	private static void unzip(File zip, File dest) throws Exception {
		try (InputStream in = new java.io.FileInputStream(zip)) {
			unzip(in, dest);
		}
	}

	/** Zip'teki tek üst klasörü atlayarak hedefe açar (vosk-model-small-tr-0.3/… → vosk-tr/…). */
	private static void unzip(InputStream src, File dest) throws Exception {
		File part = new File(dest.getParentFile(), dest.getName() + ".part");
		deleteTree(part);
		//noinspection ResultOfMethodCallIgnored
		part.mkdirs();
		String destPath = part.getCanonicalPath() + File.separator;
		try (ZipInputStream zin = new ZipInputStream(new BufferedInputStream(src))) {
			byte[] buf = new byte[65536];
			for (ZipEntry e; (e = zin.getNextEntry()) != null; ) {
				String name = e.getName();
				int slash = name.indexOf('/');
				if (slash >= 0) name = name.substring(slash + 1);
				if (name.isEmpty()) continue;
				File f = new File(part, name);
				if (!f.getCanonicalPath().startsWith(destPath)) continue; // zip içinden dışarı yazma yok
				if (e.isDirectory()) {
					//noinspection ResultOfMethodCallIgnored
					f.mkdirs();
					continue;
				}
				//noinspection ResultOfMethodCallIgnored
				f.getParentFile().mkdirs();
				try (OutputStream out = new FileOutputStream(f)) {
					for (int n; (n = zin.read(buf)) > 0; ) out.write(buf, 0, n);
				}
			}
		}
		deleteTree(dest);
		if (!part.renameTo(dest)) throw new IllegalStateException("Model klasörü taşınamadı");
	}

	private static void deleteTree(File f) {
		File[] l = f.listFiles();
		if (l != null) for (File c : l) deleteTree(c);
		//noinspection ResultOfMethodCallIgnored
		f.delete();
	}

	private static File modelDir(Context ctx) {
		return new File(ctx.getApplicationContext().getFilesDir(), MODEL_DIR);
	}

	private static SharedPreferences prefs(Context ctx) {
		return ctx.getApplicationContext().getSharedPreferences(YoldaStyle.PREFS, Context.MODE_PRIVATE);
	}
}
