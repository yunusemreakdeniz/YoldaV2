package me.aap.fermata.ui.fragment;

import android.os.Debug;
import android.os.SystemClock;

import me.aap.utils.app.App;

/**
 * Bellek eşiği günlüğü: toplam (PSS) 300 MB'ı ve sonra her 100 MB'ı geçince dağılımıyla bir satır yazar.
 * Telefonda uygulama 560 MB'ta "bellek yetmedi" ile kapatıldı (araç günlüğü 22 Ara 23:38) ama neyin büyüdüğü
 * görünmüyordu; testlerde ~190 MB'ta kararlı. Ölçüm pahalı (yüzlerce ms): arka planda, en sık 2 dk'da bir.
 * {@link #RELIEF_MB} aşılırsa bellek boşaltılır (görseller, gizli web sayfaları, web motorunun önbellekleri).
 */
public final class YoldaMemWatch {
	static final int FIRST_MB = 300;
	static final int STEP_MB = 100;
	private static final long EVERY_MS = 2 * 60_000L;
	private static volatile long lastAt;
	private static volatile boolean busy;
	private static int nextMb = FIRST_MB;
	/** Bu toplamı geçince boşaltılır: telefonda uygulama 560 MB'ta kapatılmıştı. */
	static final int RELIEF_MB = 380;
	private static final long RELIEF_EVERY_MS = 10 * 60_000L;
	/** Son boşaltma işe yaramadıysa (az yer açıldıysa) bu kadar beklenir: boşuna tekrarlanmasın. */
	private static final long RELIEF_IDLE_MS = 30 * 60_000L;
	private static final int RELIEF_MIN_GAIN = 20;
	private static volatile long reliefAt;
	private static volatile int reliefGain = RELIEF_MIN_GAIN;

	/** Boşaltma zamanı mı ({@code since}: son boşaltmadan beri geçen ms, hiç yapılmadıysa -1). */
	static boolean reliefDue(int totalMb, long since, int lastGain) {
		if (totalMb < RELIEF_MB) return false;
		return (since < 0) || (since >= ((lastGain >= RELIEF_MIN_GAIN) ? RELIEF_EVERY_MS : RELIEF_IDLE_MS));
	}

	private YoldaMemWatch() {
	}

	/** Ekran kurulduktan ne kadar sonra eskisinin görselleri toplanır (kurulum bitsin, geçiş takılmasın). */
	private static final long TIDY_MS = 4000;
	/** Son toplamadan beri yerel bellek bu kadar büyüdüyse sıradaki turda da toplanır. */
	private static final int TIDY_GROW_MB = 40;
	private static volatile long tidyMb;

	/**
	 * Eski ekranın görsellerini hemen geri verir. Görseller yerel bellekte durur, onları tutan nesneler küçüktür: Java
	 * belleği dolmadığı için Android çöp toplamayı dakikalarca erteliyor, telefon her döndüğünde ya da tema
	 * değiştiğinde 40 MB kadar ölü görsel birikiyordu (27 Ara günlüğü: yerel bellek 4 dakikada 200 → 357 MB).
	 */
	public static void tidySoon() {
		App.get().getHandler().removeCallbacks(TIDY);
		App.get().getHandler().postDelayed(TIDY, TIDY_MS);
	}

	private static final Runnable TIDY = () -> App.get().getExecutor().submit(YoldaMemWatch::tidy);

	private static void tidy() {
		Runtime.getRuntime().gc(); // arka planda: ekran çizimini durdurmaz
		SystemClock.sleep(300);
		tidyMb = Debug.getNativeHeapAllocatedSize() >> 20;
	}

	/** Ekrandan çekildikten ne kadar sonra arka plan boşaltması yapılır: ses modeli (60 sn) bırakılmış olsun. */
	static volatile long HIDDEN_MS = 75_000L;

	/**
	 * Uygulama ekrandan çekildi. Gizli sayfalar ve görseller duruyordu; arka plandaki uygulama ne kadar büyükse Android
	 * onu o kadar erken kapatır (28 Ara günlüğü: ekrandan çekildikten 7,5 dk sonra "bellek yetmedi").
	 */
	public static void leave() {
		tidySoon();
		App.get().getHandler().removeCallbacks(HIDDEN);
		App.get().getHandler().postDelayed(HIDDEN, HIDDEN_MS);
	}

	/** Yeniden ekranda: bekleyen arka plan boşaltması yapılmaz. */
	public static void enter() {
		App.get().getHandler().removeCallbacks(HIDDEN);
	}

	private static final Runnable HIDDEN = () -> {
		if (!YoldaWake.hidden()) return; // araç ekranı ya da telefon hâlâ ekranda
		App.get().getExecutor().submit(() -> {
			Debug.MemoryInfo mi = new Debug.MemoryInfo();
			Debug.getMemoryInfo(mi);
			relieve(mi.getTotalPss() / 1024, "Arka planda bellek boşaltıldı: ");
		});
	};

	/** Bir sonraki günlük eşiği: geçilen değerin üstündeki ilk 100'ün katı (en az ilk eşik). */
	static int nextThreshold(int totalMb) {
		return Math.max(FIRST_MB, (totalMb / STEP_MB + 1) * STEP_MB);
	}

	/** Sık çağrılabilir (sürüş hizmetinin dakikalık turu); gerekirse arka planda ölçer. */
	public static void check() {
		long now = SystemClock.elapsedRealtime();
		if (busy || ((lastAt != 0) && (now - lastAt < EVERY_MS))) return;
		lastAt = now;
		busy = true;
		try {
			App.get().getExecutor().submit(YoldaMemWatch::measure);
		} catch (Throwable ex) {
			busy = false;
		}
	}

	private static void measure() {
		try {
			if ((Debug.getNativeHeapAllocatedSize() >> 20) - tidyMb >= TIDY_GROW_MB) tidy();
			Debug.MemoryInfo mi = new Debug.MemoryInfo();
			Debug.getMemoryInfo(mi);
			int total = mi.getTotalPss() / 1024;
			if (total >= nextMb) {
				nextMb = nextThreshold(total);
				log(total, mi);
			}
			long now = SystemClock.elapsedRealtime();
			if (!reliefDue(total, (reliefAt == 0) ? -1 : (now - reliefAt), reliefGain)) return;
			reliefAt = now;
			relieve(total);
		} catch (Throwable ignore) {
		} finally {
			busy = false;
		}
	}

	/**
	 * Sistem uyarısı beklenmez: o çoğu zaman uygulama kapatılmadan hemen önce geliyor ya da hiç gelmiyor. Aynı yol
	 * kullanılır (onTrimMemory): açık ekranlar gizli sayfalarını ve görselleri, web motoru kendi önbelleklerini bırakır.
	 */
	static void relieve(int before) {
		relieve(before, "Bellek boşaltıldı: ");
	}

	private static void relieve(int before, String label) {
		App.get().getHandler().post(() -> {
			App.get().onTrimMemory(android.content.ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL);
			App.get().getHandler().postDelayed(() -> App.get().getExecutor().submit(() -> {
				Runtime.getRuntime().gc();
				SystemClock.sleep(1500);
				Debug.MemoryInfo mi = new Debug.MemoryInfo();
				Debug.getMemoryInfo(mi);
				int after = mi.getTotalPss() / 1024;
				reliefGain = before - after;
				nextMb = nextThreshold(after);
				YoldaLog.add(label + before + " → " + after + " MB");
			}), 5000);
		});
	}

	private static void log(int total, Debug.MemoryInfo mi) {
		YoldaLog.add("Bellek yüksek: " + total + " MB (Java " + mb(mi, "summary.java-heap") + ", yerel "
				+ mb(mi, "summary.native-heap") + ", grafik " + mb(mi, "summary.graphics") + ", kod " + mb(mi, "summary.code")
				+ ", diğer " + mb(mi, "summary.private-other") + ", sistem " + mb(mi, "summary.system")
				+ ") · görsel " + me.aap.fermata.FermataApplication.get().getBitmapCache().heldMb() + " MB"
				+ (YoldaWake.modelLoaded() ? " · ses modeli" : "")
				+ (YoldaMusicPlayer.playingViaYoutube() ? " · web müzik çalıyor" : ""));
	}

	private static String mb(Debug.MemoryInfo mi, String key) {
		try {
			String v = mi.getMemoryStat(key);
			return (v == null) ? "?" : (Integer.parseInt(v.trim()) / 1024) + " MB";
		} catch (Throwable ex) {
			return "?";
		}
	}
}
