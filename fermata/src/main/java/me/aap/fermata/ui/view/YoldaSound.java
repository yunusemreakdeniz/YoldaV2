package me.aap.fermata.ui.view;

import android.os.SystemClock;

/**
 * Çalan sesin anlık düzeyi (0–1). Radyo, TV ve telefondaki şarkılarda kendi oynatıcımız her ses parçasını, duyulacağı
 * zamanla birlikte bildirir; ekrandaki dalga duyulan ana göre okur. YouTube'un sesine erişilemez: orada düzey temsilîdir.
 */
public final class YoldaSound {
	private static final int N = 512;
	private static final long[] at = new long[N];
	private static final float[] lev = new float[N];
	private static int head;
	private static long posUs, posAt;
	private static long fedAt;

	private YoldaSound() {
	}

	/** Ses iş parçacığı: {@code timeUs} anında duyulacak parçanın düzeyi (RMS, 0–1). */
	public static synchronized void feed(long timeUs, float rms) {
		at[head] = timeUs;
		lev[head] = rms;
		head = (head + 1) % N;
		fedAt = SystemClock.elapsedRealtime();
	}

	/** Ses iş parçacığı: şu an duyulan yer. */
	public static synchronized void position(long timeUs) {
		posUs = timeUs;
		posAt = SystemClock.elapsedRealtime();
	}

	public static synchronized void clear() {
		java.util.Arrays.fill(at, Long.MIN_VALUE);
		fedAt = 0;
	}

	/** Duyulan sesin düzeyi; gerçek ses bilinmiyorsa yavaş, temsilî bir salınım. */
	static float level(long now) {
		float r = real(now);
		if (r >= 0) return r;
		double s = now / 1000.0;
		return (float) (0.50 + 0.22 * Math.sin(s * 2.1) + 0.14 * Math.sin(s * 5.3 + 1.0));
	}

	/** Gerçek düzey; bilinmiyorsa -1. */
	static synchronized float real(long now) {
		if ((fedAt == 0) || (now - posAt > 2500)) return -1;
		return pick(at, lev, posUs + Math.min(2000, now - posAt) * 1000);
	}

	/** {@code t} anını kapsayan parça: {@code t}'den önce başlayan en yakın; 400 ms'den eskiyse yok (-1). */
	static float pick(long[] at, float[] lev, long t) {
		long best = Long.MIN_VALUE;
		float v = -1;
		for (int i = 0; i < at.length; i++) if ((at[i] <= t) && (at[i] > best)) {
			best = at[i];
			v = lev[i];
		}
		if ((best == Long.MIN_VALUE) || (t - best > 400_000)) return -1;
		return Math.min(1f, (float) Math.sqrt(Math.max(0f, v)) * 1.35f); // kulak gibi: kısık ses de görünsün
	}
}
