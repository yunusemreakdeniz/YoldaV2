package me.aap.fermata.ui.fragment;

import android.Manifest;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;

import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.view.YoldaStyle;

/**
 * Araca bağlanınca Yolda araç ekranına kendisi gelir. Bir bağlantıda bir kez: sürücü başka bir uygulamaya geçtiyse
 * geri çağırmaz; Yolda zaten ekrandaysa hiç karışmaz. Android Auto henüz hazır değilse birkaç kez yeniden dener.
 */
public final class YoldaCarOpen {
	/** Android Auto'ya "Yolda'yı aç" isteği (auto derlemesi verir). */
	public interface Opener {
		void open(Context ctx);
	}

	private static final String PREF = "car_open_self";
	private static final String PREF_AT = "car_open_at";
	/** Uygulama yolda yeniden başlarsa haritanın üstüne gelmesin: bu süre içindeki eski açılış sayılır. */
	static final long SAME_TRIP = 3 * 3600_000L;
	static final long[] WAITS = {3000, 5000, 7000, 10000};

	private static final Handler handler = new Handler(Looper.getMainLooper());
	private static Opener opener;
	private static Context app;
	private static boolean shown;
	private static int tries;
	private static boolean pending;
	private static final Runnable attempt = YoldaCarOpen::attempt;

	private YoldaCarOpen() {
	}

	public static boolean isEnabled(Context ctx) {
		return prefs(ctx).getBoolean(PREF, true);
	}

	public static void setEnabled(Context ctx, boolean on) {
		prefs(ctx).edit().putBoolean(PREF, on).apply();
		if (!on) cancel();
	}

	/** Uygulama kapalıyken arabanın Bluetooth'unu fark edebilmek için (Android 12+). */
	public static boolean hasPermission(Context ctx) {
		return (Build.VERSION.SDK_INT < Build.VERSION_CODES.S)
				|| (ctx.checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED);
	}

	/** Ayar satırının yazısı. */
	public static String label(Context ctx) {
		if (!isEnabled(ctx)) return "Araçta kendisi açılsın: Kapalı";
		return "Araçta kendisi açılsın: " + (hasPermission(ctx) ? "Açık" : "İzin gerekli");
	}

	/** Ayar satırına dokunuş: izin yoksa önce izin istenir (araçta istenemez, telefonda verilmesi söylenir). */
	static void toggle(MainActivityDelegate a, Runnable done) {
		Context ctx = a.getContext();
		if (isEnabled(ctx) && hasPermission(ctx)) {
			setEnabled(ctx, false);
			done.run();
		} else {
			setEnabled(ctx, true);
			if (hasPermission(ctx)) done.run();
			else askPermission(a, done);
		}
	}

	static void askPermission(MainActivityDelegate a, Runnable done) {
		if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return;
		if (a.isCarActivity()) {
			YoldaStyle.toast(a.getContext(), "İzni telefonda ver: Ayarlar → Araç");
			done.run();
			return;
		}
		a.getAppActivity().checkPermissions(Manifest.permission.BLUETOOTH_CONNECT).onCompletion((r, err) -> done.run());
	}

	/** Süreç her başladığında: Android Auto bağlantısı izlenir. */
	public static void init(Context ctx, Opener o) {
		app = ctx.getApplicationContext();
		opener = o;
		YoldaCar.addListener(now -> changed(now, false));
		YoldaCar.onFirstConnected(() -> changed(true, true));
		YoldaPark.init(app); // Yolda'nın ekranı açılmadan gidilen yolculukta da park yeri kaydedilsin
		YoldaCar.init(app);
	}

	/** Arabanın Bluetooth'u bağlandı: yeni yolculuk, eski açılış unutulur. */
	public static void carNear(Context ctx) {
		if (!YoldaCar.isConnected()) prefs(ctx).edit().remove(PREF_AT).apply();
	}

	/** Yolda araç ekranında göründü. */
	public static void onShown() {
		if ((tries > 0) && !shown) YoldaLog.add("Araç ekranı: Yolda kendisi açıldı");
		shown = true;
		cancel();
		if (app != null) prefs(app).edit().putLong(PREF_AT, System.currentTimeMillis()).apply();
	}

	/** Bu bağlantıda yapılacak iş kaldı mı. */
	public static boolean isPending() {
		return pending;
	}

	static void changed(boolean connected, boolean first) {
		cancel();
		if (app == null) return;
		if (!connected) {
			shown = false;
			tries = 0;
			prefs(app).edit().remove(PREF_AT).apply();
			return;
		}
		if (shown || !isEnabled(app)) return;
		if (first && sameTrip(prefs(app).getLong(PREF_AT, 0), System.currentTimeMillis())) {
			YoldaLog.add("Araç ekranı: bu yolculukta açılmıştı, yeniden açılmadı");
			return;
		}
		tries = 0;
		later(WAITS[0]);
	}

	static boolean sameTrip(long openedAt, long now) {
		return (openedAt > 0) && (now >= openedAt) && ((now - openedAt) < SAME_TRIP);
	}

	private static void later(long ms) {
		pending = true;
		handler.postDelayed(attempt, ms);
	}

	private static void cancel() {
		pending = false;
		handler.removeCallbacks(attempt);
	}

	private static void attempt() {
		pending = false;
		if (shown || (opener == null) || !YoldaCar.isConnected() || !isEnabled(app)) return;
		if (tries >= WAITS.length) {
			YoldaLog.add("Araç ekranı: Yolda kendisi açılamadı (" + tries + " deneme)");
			return;
		}
		tries++;
		prefs(app).edit().putLong(PREF_AT, System.currentTimeMillis()).apply();
		YoldaLog.add("Araç ekranı: Yolda açılıyor (" + tries + ". deneme)");
		try {
			opener.open(app);
		} catch (Throwable ex) {
			YoldaLog.add("Araç ekranı: açma isteği gönderilemedi: " + ex);
		}
		later(WAITS[Math.min(tries, WAITS.length - 1)]);
	}

	/** Testler: gerçek araç yokken istekleri sayar. */
	static Opener openerForTest(Opener o) {
		Opener old = opener;
		opener = o;
		return old;
	}

	private static SharedPreferences prefs(Context ctx) {
		return ctx.getSharedPreferences(YoldaStyle.PREFS, Context.MODE_PRIVATE);
	}
}
