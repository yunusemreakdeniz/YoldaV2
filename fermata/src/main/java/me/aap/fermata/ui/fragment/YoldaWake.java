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
 * "Merhaba Yolda" uyandırma ifadesi (önceden "Hey Yolda"): cihazda, internetsiz çalışan açık kaynak Vosk ses tanıma (Apache-2.0)
 * tüm sözlükle serbest dinler, yalnız cümlenin tamamı bu ifadeyse; "Merhaba Yolda" duyunca Yolda'nın sesli asistanını açar.
 * Türkçe küçük model (~37 MB) ilk açılışta bir kez indirilir. Uygulama ekrandayken dinler, sesli asistan
 * konuşurken susar, sonra yeniden dinler.
 */
public final class YoldaWake {
	private static final String PREF = "wake_enabled";
	private static final String MODEL_URL = "https://alphacephei.com/vosk/models/vosk-model-small-tr-0.3.zip";
	private static final String MODEL_DIR = "vosk-tr";
	/**
	 * Serbest tanıma (dilbilgisi yok): model tüm sözlüğüyle dinler. Önceden birkaç sözcüklük dilbilgisi her şeyi
	 * o sözcüklere zorluyordu: "yoldayım" → "yolda", "merhaba yoldayız" → "merhaba yolda" (güven 1.00), bu yüzden
	 * "Hey Yolda" sürekli kendiliğinden açılıyordu. Serbest tanımada cümle olduğu gibi yazılır, yalnız tam
	 * "merhaba yolda" uyandırır (14 Ara 2026, doğal Türkçe seslerle denendi).
	 */
	static Recognizer newRecognizer(Model m) throws java.io.IOException {
		Recognizer r = new Recognizer(m, 16000.0f);
		r.setWords(true); // sözcük güveni ve süresi
		return r;
	}

	/** Model yükleme / mikrofon açma tek bir arka plan iş parçacığında, sırayla (iki dinleyici açılmasın). */
	private static final java.util.concurrent.ExecutorService EXEC = java.util.concurrent.Executors.newSingleThreadExecutor();
	private static volatile Model model;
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
	 * Araç ekranı (açıksa): "Merhaba Yolda" komutu her zaman araçta işlenir. Önceden telefon ekranı bir kez öne gelince
	 * komut telefonda işleniyor, araçta "dinliyor ama bir şey yapmıyor" oluyordu.
	 */
	private static MainActivityDelegate carOwner;

	/** Ekran kapandı: ona bağlı dinleyici sahipliği bırakılır. */
	public static void forget(MainActivityDelegate a) {
		if (visible.remove(a)) YoldaRadar.screenChanged();
		if (carOwner == a) {
			carOwner = null;
			me.aap.fermata.ui.view.YoldaIcon.leave(); // araçtayken ertelenen simge
		}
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

	/** Yolda ne telefonda ne araçta ekranda. */
	public static boolean hidden() {
		return !allowed();
	}

	/** Yolda şu an bir ekranda (telefon ya da araç) görünüyor mu. */
	static boolean shown() {
		return !visible.isEmpty();
	}

	/** Araç ayrıldı ama araç ekranı kapanmadıysa: mikrofon telefonda görünmeden açık kalmasın. */
	static void carGone() {
		MainActivityDelegate a = carOwner;
		if ((a == null) || YoldaCar.isConnected() || visible.contains(a)) return;
		carOwner = null;
		if (owner == a) owner = null;
		YoldaLog.add("Araç ayrıldı, araç ekranı bırakıldı");
		releaseIfHidden(a.getContext());
	}

	/** Araç ekranı bağlı. */
	static boolean inCar() {
		return carOwner != null;
	}

	/** Ekran öne geldi: dinlemeye izin ver ve başla (açıksa). */
	public static void resumed(MainActivityDelegate a) {
		visible.add(a);
		YoldaRadar.screenChanged();
		start(a);
	}

	private static void releaseIfHidden(Context ctx) {
		if (allowed()) return;
		boolean was = !paused;
		paused = true;
		assistantBusy = false;
		stopService();
		YoldaWakeService.stop(ctx);
		if (was) YoldaLog.add("Merhaba Yolda: uygulama ekranda değil, mikrofon kapatıldı"); // zaten kapalıysa yazma
		App.get().getHandler().removeCallbacks(freeModel);
		App.get().getHandler().postDelayed(freeModel, FREE_MODEL_MS);
	}

	/** Ekran kapandıktan ne kadar sonra ses modeli bırakılır (kısa süreli geçişte yeniden yüklenmesin). */
	static volatile long FREE_MODEL_MS = 60_000L;

	/**
	 * Dinleme kapalıyken de ses modeli yerel bellekte kalıyordu: arka plandaki uygulama ne kadar büyükse Android onu o
	 * kadar erken kapatır. Ekran açılınca model yeniden yüklenir (arka planda).
	 */
	private static final Runnable freeModel = () -> {
		if (allowed() || (service != null) || starting) return;
		// başlatma / durdurma ile aynı sıralı iş parçacığı: bu iş koşarken dinleyen bir tanıyıcı olamaz
		EXEC.submit(() -> {
			if (model == null) return;
			try {
				if (recognizer != null) recognizer.close();
				model.close();
			} catch (Throwable ex) {
				Log.e(ex, "Ses modeli bırakılamadı");
			}
			recognizer = null;
			model = null;
			YoldaLog.add("Merhaba Yolda: ses modeli bellekten bırakıldı (ekran kapalı)");
		});
	};

	/** Tanıyıcının yerel belleği bu kadar büyüyünce (MB) yenisiyle değişir. */
	private static final int GROW_MB = 40;
	private static volatile long freshMb = -1;

	private static long nativeMb() {
		return android.os.Debug.getNativeHeapAllocatedSize() >> 20;
	}

	/** Tanıyıcı yeni kuruldu. */
	static void fresh() {
		freshMb = nativeMb();
	}

	/**
	 * Vosk duyduğu her yeni sözcük yolunu tanıyıcının önbelleğinde tutar ve geri vermez: dakikalarca konuşma / müzik
	 * duyunca yerel bellek 150 MB büyüyor, ekran kapanınca sistem uygulamayı kapatıyordu (27 Ara günlüğü).
	 */
	static boolean stale() {
		return (freshMb >= 0) && (nativeMb() - freshMb >= GROW_MB);
	}

	/** Ses modeli bellekte mi (test için). */
	static boolean modelLoaded() {
		return model != null;
	}
	private static boolean paused;
	private static boolean downloading;
	private static long lastWake;

	private YoldaWake() {
	}

	public static boolean isEnabled(Context ctx) {
		// Varsayılan açık: mikrofon izni verilmişse "Merhaba Yolda" kurulumsuz çalışsın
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
			YoldaLog.add("Merhaba Yolda: mikrofon izni yok");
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
					recognizer = newRecognizer(model);
					fresh();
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
					Log.e(ff, "Merhaba Yolda başlatılamadı");
					YoldaLog.add("Merhaba Yolda başlatılamadı: " + ff);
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
				YoldaLog.add("Merhaba Yolda: dinliyor (" + (a.isCarActivity() ? "araç" : "telefon") + ")");
				App.get().getHandler().postDelayed(() -> checkSilenced(a, fs), 3000);
			});
		});
	}

	/** Son denetimde Android mikrofonu susturuyor muydu (test ve tanı için). */
	static volatile boolean silenced;
	private static boolean silencedNoticeShown;

	/**
	 * Android arka plandaki uygulamaya mikrofonu sessiz verir (hata da vermez): araç bağlıyken telefonda Yolda
	 * açılmadıysa "Merhaba Yolda" hiçbir şey duymaz. Bunu algılayıp nedenini söyler.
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
			YoldaLog.add("Merhaba Yolda: Android mikrofonu susturuyor (Yolda telefonda arka planda, hizmet başlamamış)");
			if (!silencedNoticeShown) {
				silencedNoticeShown = true;
				UiUtils.showInfo(a.getContext(), "“Merhaba Yolda” şu an duyamıyor: Android mikrofonu kapattı. Arabaya "
						+ "bağlanmadan önce telefonda Yolda'yı bir kez aç; bildirimde “Merhaba Yolda dinliyor” görünür.");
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
		YoldaRadar.screenChanged();
		if (!allowed()) { // ne telefonda ne araçta ekranda: her şeyi kapat
			releaseIfHidden(a.getContext());
			return;
		}
		if ((owner != null) && (owner != a)) return;
		YoldaLog.add("Merhaba Yolda: dinleme durdu (ekran arka planda)");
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

	/** Sesli asistan dinliyor: "Merhaba Yolda" mikrofonu almasın (ikinci komutta mikrofon çakışıyordu). */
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
		if (s == null) return;
		// Durdurma ana iş parçacığında yapılmaz: ses sunucusu o an çökmüşse (Android onu yeniden
		// başlatırken) AudioRecord kilidi ~5 sn bekler ve ekran donar (ANR). Başlatmayla aynı sıralı
		// iş parçacığında durdurulur; normalde ~0,2 sn'de biter, en çok STOP_WAIT kadar beklenir.
		java.util.concurrent.Future<?> f = EXEC.submit(() -> {
			try {
				s.stop();
				s.shutdown();
			} catch (Throwable ignore) {
			}
		});
		try {
			f.get(STOP_WAIT, java.util.concurrent.TimeUnit.MILLISECONDS);
		} catch (Throwable ex) {
			YoldaLog.add("Merhaba Yolda: mikrofon geç bırakılıyor (ses sistemi yanıt vermiyor)");
		}
	}

	private static long renewedAt;

	/**
	 * Yenileme zamanı mı. Video ya da müzik açıkken konuşma hiç bitmez, bellek dakikada 150 MB büyüyebiliyor (28 Ara
	 * günlüğü): çok büyüdüyse bir dakika beklenmez.
	 */
	static boolean due(long grownMb, long sinceMs) {
		if (grownMb < GROW_MB) return false;
		return sinceMs >= ((grownMb >= 2 * GROW_MB) ? 10_000 : 60_000);
	}

	/** Cümle bitince: önbelleği büyüyen tanıyıcı kapatılıp yenisiyle sürdürülür (ana iş parçacığı beklemez). */
	private static void renewIfStale() {
		SpeechService s = service;
		MainActivityDelegate a = owner;
		long now = android.os.SystemClock.elapsedRealtime();
		if ((s == null) || (a == null) || paused || (freshMb < 0) || !due(nativeMb() - freshMb, (renewedAt == 0) ? Long.MAX_VALUE : (now - renewedAt))) return;
		renewedAt = now;
		gen++;
		service = null;
		long before = nativeMb();
		EXEC.submit(() -> {
			try {
				s.stop();
				s.shutdown();
			} catch (Throwable ignore) {
			}
			try {
				if (recognizer != null) recognizer.close();
			} catch (Throwable ignore) {
			}
			recognizer = null;
			YoldaLog.add("Merhaba Yolda: tanıyıcı yenilendi, yerel bellek " + before + " → " + nativeMb() + " MB");
			App.get().getHandler().post(() -> {
				if ((service == null) && !paused && (owner == a) && allowed() && !assistantBusy) start(a);
			});
		});
	}

	/** stopService'in ana iş parçacığında en çok bekleyeceği süre (ms). */
	static final long STOP_WAIT = 800;

	private static final RecognitionListener listener = new RecognitionListener() {
		@Override
		public void onPartialResult(String hypothesis) {
			check(hypothesis);
		}

		@Override
		public void onResult(String hypothesis) {
			check(hypothesis);
			renewIfStale();
		}

		@Override
		public void onFinalResult(String hypothesis) {
			check(hypothesis);
		}

		@Override
		public void onError(Exception e) {
			Log.e(e, "Merhaba Yolda dinleme hatası");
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

	/** Sözcük güveni: sıkı kip / bir şey çalarken / normal (daha duyarlı) kip. */
	static final double CONF_STRICT = 0.6, CONF_PLAYING = 0.7, CONF_NORMAL = 0.45;
	/** "merhaba" başından "yolda" sonuna süre (sn): çok kısa gürültü ya da uzatılmış konuşma değil. */
	static final double MIN_SPAN = 0.35, MAX_SPAN = 2.5;
	/** İki sözcük arasındaki en uzun boşluk (sn): birlikte söylenmeli. */
	static final double MAX_GAP = 0.8;

	/**
	 * Uyandırma ifadesi mi: "Merhaba Yolda". Önceki "Hey Yolda"da model "hey"i duymadığından tek "yolda" ve iki kez
	 * "yola" da kabul ediliyordu; "yolda" gündelik sözcük olduğundan sohbette ve radyoda sürekli kendiliğinden
	 * açılıyordu (14 Ara). Artık yalnız iki sözcük birlikte:
	 * <ul>
	 * <li>yalnız kesin sonuç (ara sonuçta güven yok),</li>
	 * <li>duyulan cümlenin tamamı "merhaba yolda" ("merhaba yoldayız", "herkese merhaba yolda trafik var" değil),</li>
	 * <li>iki sözcüğün güveni en az 0.6 (bir şey çalarken 0.7, normal kipte 0.45),</li>
	 * <li>ardında konuşma yok; sessizlikte uydurulan parça sayılmaz ({@link #strays}),</li>
	 * <li>iki sözcük art arda (arada en çok 0.8 sn), ifade 0.35-2.5 sn.</li>
	 * </ul>
	 *
	 * @param playing hoparlörden ses geliyor
	 * @param strict  sıkı kip (Menü → uyandırma hassasiyeti)
	 */
	static boolean isWake(String json, boolean playing, boolean strict) {
		if (json == null) return false;
		String s = json.toLowerCase(new Locale("tr"));
		if (s.contains("\"partial\"")) return false;
		String text;
		org.json.JSONArray res;
		try {
			org.json.JSONObject o = new org.json.JSONObject(s);
			text = o.optString("text", "");
			res = o.optJSONArray("result");
		} catch (Throwable ex) {
			return false;
		}
		String[] words = text.trim().split("\\s+");
		words = java.util.Arrays.copyOf(words, words.length - strays(words, res));
		int lead = 0;
		while ((lead < words.length) && words[lead].equals("[unk]")) lead++;
		if (lead > 1) return false; // uzun cümlenin içi
		StringBuilder b = new StringBuilder();
		for (int i = lead; i < words.length; i++) {
			if (words[i].equals("[unk]")) return false; // ardından konuşma sürüyor ("merhaba yoldayız")
			if (!words[i].isEmpty()) b.append(b.length() > 0 ? " " : "").append(words[i]);
		}
		String r = b.toString();
		// gürültüde "yolda" bazen "yola"/"yoldan" duyuluyor (yol gürültüsüyle 3 dB'de); tek başına söylenmiş olmalı
		if (!r.equals("merhaba yolda") && !r.equals("merhaba yola") && !r.equals("merhaba yoldan")) return false;
		if (res == null) return !strict; // güven/süre bilinmiyor: sıkı kipte sayılmaz
		double min = !strict ? CONF_NORMAL : (playing ? CONF_PLAYING : CONF_STRICT);
		double mStart = -1, mEnd = -1, yStart = -1, yEnd = -1;
		try {
			for (int i = 0; i < res.length(); i++) {
				org.json.JSONObject w = res.getJSONObject(i);
				String word = w.optString("word");
				boolean m = word.equals("merhaba"), y = word.equals("yolda") || word.equals("yola") || word.equals("yoldan");
				if (!m && !y) continue;
				if (w.optDouble("conf", 0) < min) return false;
				if (m) {
					mStart = w.optDouble("start", -1);
					mEnd = w.optDouble("end", -1);
				} else {
					yStart = w.optDouble("start", -1);
					yEnd = w.optDouble("end", -1);
				}
			}
		} catch (Throwable ex) {
			return false;
		}
		if ((mStart < 0) || (yEnd < 0)) return !strict;
		double span = yEnd - mStart, gap = yStart - mEnd;
		return (span >= MIN_SPAN) && (span <= MAX_SPAN) && (gap <= MAX_GAP);
	}

	/** Sessizlikte uydurulan sözcüğün konuşmadan en az bu kadar (sn) sonra başlaması gerekir; gerçek cümlede ara 0-0.1 sn. */
	static final double STRAY_GAP = 0.15;

	/**
	 * "merhaba yolda"nın ardındaki sessizliği tanıyıcı bazen sözcük sanıyor ("merhaba yolda zaman" 0.47, "fc", "z"; 2 Oca,
	 * tam test): sondaki böyle en çok iki parça sayılmaz. Parça ya ünlüsüz (sözcük olamaz) ya da güveni 0.5'in altında
	 * olmalı ve "yolda"dan belli bir aradan sonra gelmeli; "yoldan sesleniyorum" gibi bitişik söz cümlenin devamıdır.
	 */
	static int strays(String[] words, @Nullable org.json.JSONArray res) {
		if ((res == null) || (res.length() != words.length)) return 0;
		int n = 0;
		for (int i = words.length - 1; (i > 1) && (n < 2); i--) {
			org.json.JSONObject w = res.optJSONObject(i);
			if ((w == null) || !words[i].equals(w.optString("word"))) return 0;
			boolean junk = !words[i].matches(".*[aeıioöuüâîû].*") || (w.optDouble("conf", 1) < 0.5);
			if (!junk || words[i].equals("[unk]")) break;
			n++;
		}
		if (n == 0) return 0;
		org.json.JSONObject last = res.optJSONObject(words.length - n - 1), first = res.optJSONObject(words.length - n);
		if (last == null) return 0;
		return (first.optDouble("start", 0) - last.optDouble("end", Double.MAX_VALUE) >= STRAY_GAP) ? n : 0;
	}

	/** Son duyulan (uyandırma olmayan) konuşma: sohbetin ortasındaki "merhaba yolda" uyandırmasın. */
	private static long lastSpeechAt;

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
		// yalnız uyandırma denemeleri günlüğe (serbest tanımada çevredeki konuşmanın tamamı yazılmasın)
		if ((json != null) && !json.contains("\"partial\"") && json.contains("merhaba") && json.contains("yol")) {
			String t = json.replaceAll("\\s+", " ");
			YoldaLog.add("Merhaba Yolda: duyulan " + ((t.length() > 400) ? t.substring(0, 400) + "…" : t));
		}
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
		if (!isWake(json, playing, strict)) {
			if (hasSpeech(json)) lastSpeechAt = t0; // sohbet sürüyor
			return;
		}
		if (!isolated(t0, lastSpeechAt, strict)) {
			YoldaLog.add("Merhaba Yolda: konuşmanın ortasında, sayılmadı");
			lastSpeechAt = t0;
			return;
		}
		if (YoldaSpeak.recentlySpoke()) { // Yolda'nın kendi sesi ("Ben Yolda…")
			YoldaLog.add("Merhaba Yolda: kendi sesi, sayılmadı");
			return;
		}
		long now = System.currentTimeMillis();
		if (now - lastWake < 3000) return;
		lastWake = now;
		MainActivityDelegate a = (carOwner != null) ? carOwner : owner;
		if (a == null) return;
		YoldaLog.add("Merhaba Yolda duyuldu (" + (a.isCarActivity() ? "araç" : "telefon") + " ekranında işleniyor)");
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
			UiUtils.showInfo(a.getContext(), "“Merhaba Yolda” için Türkçe ses modeli indiriliyor (37 MB, bir kez)…");
		}
		YoldaLog.add("Merhaba Yolda modeli indiriliyor");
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
				YoldaLog.add("Merhaba Yolda modeli indirildi");
				App.get().getHandler().post(() -> {
					downloading = false;
					UiUtils.showInfo(a.getContext(), "Hazır: “Merhaba Yolda” deyince asistan açılır");
					start(a);
				});
			} catch (Throwable ex) {
				Log.e(ex, "Model indirilemedi");
				YoldaLog.add("Merhaba Yolda modeli indirilemedi: " + ex);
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
		YoldaLog.add("Merhaba Yolda modeli uygulamanın içinden açılıyor");
		App.get().getExecutor().submit(() -> {
			try (InputStream in = ctx.getAssets().open(BUNDLED)) {
				unzip(in, modelDir(ctx));
				YoldaLog.add("Merhaba Yolda modeli hazır (gömülü)");
				App.get().getHandler().post(() -> {
					downloading = false;
					if (isModelReady(ctx)) start(a);
					else YoldaLog.add("Merhaba Yolda: model açıldı ama tanınmadı; dosyalar: "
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
