package me.aap.fermata.ui.fragment;

import android.os.Debug;
import android.os.SystemClock;

import me.aap.utils.app.App;

/**
 * Bellek eşiği günlüğü: toplam (PSS) 300 MB'ı ve sonra her 100 MB'ı geçince dağılımıyla bir satır yazar.
 * Telefonda uygulama 560 MB'ta "bellek yetmedi" ile kapatıldı (araç günlüğü 22 Ara 23:38) ama neyin büyüdüğü
 * görünmüyordu; testlerde ~190 MB'ta kararlı. Ölçüm pahalı (yüzlerce ms): arka planda, en sık 2 dk'da bir.
 */
public final class YoldaMemWatch {
	static final int FIRST_MB = 300;
	static final int STEP_MB = 100;
	private static final long EVERY_MS = 2 * 60_000L;
	private static volatile long lastAt;
	private static volatile boolean busy;
	private static int nextMb = FIRST_MB;

	private YoldaMemWatch() {
	}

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
			Debug.MemoryInfo mi = new Debug.MemoryInfo();
			Debug.getMemoryInfo(mi);
			int total = mi.getTotalPss() / 1024;
			if (total < nextMb) return;
			nextMb = nextThreshold(total);
			YoldaLog.add("Bellek yüksek: " + total + " MB (Java " + mb(mi, "summary.java-heap") + ", yerel "
					+ mb(mi, "summary.native-heap") + ", grafik " + mb(mi, "summary.graphics") + ", kod " + mb(mi, "summary.code")
					+ ")" + (YoldaMusicPlayer.playingViaYoutube() ? " · web müzik çalıyor" : ""));
		} catch (Throwable ignore) {
		} finally {
			busy = false;
		}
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
