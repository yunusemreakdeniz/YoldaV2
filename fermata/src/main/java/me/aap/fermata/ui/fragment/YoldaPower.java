package me.aap.fermata.ui.fragment;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.os.PowerManager;
import android.os.Process;
import android.os.SystemClock;

import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;

import me.aap.utils.app.App;

/** Pil: ne zaman tutumlu olunacağı ve tanı günlüğüne ne harcandığı. */
public final class YoldaPower {
	/** Şarjda değilken bu yüzdeye inince süs hareketleri durur. */
	static final int LOW = 20;
	private static final long FRESH = 60_000L, GAP = 2 * 60_000L;
	private static volatile int level = -1;
	private static volatile boolean charging, saver;
	private static volatile long at;

	private YoldaPower() {
	}

	@VisibleForTesting
	@Nullable
	public static volatile Boolean savingForTest;

	static boolean saving(int level, boolean charging, boolean saver) {
		return !charging && (saver || ((level >= 0) && (level <= LOW)));
	}

	/** Pil tasarrufu açık ya da pil az: manzara ve dalgalar durur (her karede sorulur, dakikada bir okunur). */
	public static boolean saving() {
		Boolean t = savingForTest;
		if (t != null) return t;
		read(false);
		return saving(level, charging, saver);
	}

	private static void read(boolean now) {
		long n = SystemClock.elapsedRealtime();
		if (!now && (at != 0) && (n - at < FRESH)) return;
		at = n;
		try {
			Context c = App.get();
			Intent b = c.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
			if (b != null) {
				int l = b.getIntExtra(BatteryManager.EXTRA_LEVEL, -1), s = b.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
				level = ((l < 0) || (s <= 0)) ? -1 : (l * 100 / s);
				charging = b.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) != 0;
			}
			PowerManager pm = (PowerManager) c.getSystemService(Context.POWER_SERVICE);
			saver = (pm != null) && pm.isPowerSaveMode();
		} catch (Throwable ignore) {
		}
	}

	// ---- günlük ----

	private static long noteAt, cpuAt, rateAt, fast, slow;
	private static int noteLevel = -1;
	private static YoldaRadar.Rate rate = YoldaRadar.Rate.OFF;

	/** GPS'in hangi hızda ne kadar çalıştığı sayılır. */
	static synchronized void gps(YoldaRadar.Rate r) {
		count();
		rate = r;
	}

	private static void count() {
		long n = SystemClock.elapsedRealtime();
		if (rateAt != 0) {
			if (rate == YoldaRadar.Rate.FAST) fast += n - rateAt;
			else if (rate == YoldaRadar.Rate.SLOW) slow += n - rateAt;
		}
		rateAt = n;
	}

	/** Önceki nottan bu yana ne harcandı; kısa aralıklarla yazılmaz. */
	static synchronized void note(String why, boolean force) {
		long n = SystemClock.elapsedRealtime(), cpu = Process.getElapsedCpuTime();
		if (!force && (noteAt != 0) && (n - noteAt < GAP)) return;
		read(true);
		count();
		StringBuilder b = new StringBuilder("Pil (" + why + "): %" + level + (charging ? " şarjda" : "") + (saver ? " tasarruf açık" : ""));
		if ((noteAt != 0) && (n - noteAt > 30_000)) b.append(spent(n - noteAt, noteLevel - level, cpu - cpuAt, fast, slow));
		if (YoldaWake.isListening()) b.append(" · mikrofon açık");
		YoldaLog.add(b.toString());
		noteAt = n;
		cpuAt = cpu;
		noteLevel = level;
		fast = slow = 0;
	}

	/** " · son 12 dk: pil -3, işlemci %8, GPS sürekli 4 dk, seyrek 2 dk". */
	static String spent(long ms, int drop, long cpuMs, long fast, long slow) {
		return " · son " + min(ms) + " dk: pil " + ((drop > 0) ? "-" : "+") + Math.abs(drop) + ", işlemci %" + (cpuMs * 100 / Math.max(1, ms))
				+ ", GPS sürekli " + min(fast) + " dk, seyrek " + min(slow) + " dk";
	}

	private static long min(long ms) {
		return Math.round(ms / 60_000d);
	}
}
