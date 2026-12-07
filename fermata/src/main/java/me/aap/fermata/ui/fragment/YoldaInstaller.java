package me.aap.fermata.ui.fragment;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.lang.reflect.Method;

import me.aap.utils.app.App;
import me.aap.utils.async.FutureSupplier;
import me.aap.utils.async.Promise;
import me.aap.utils.log.Log;

/**
 * Yolda gömülü kurulum: araç ekranında Yolda'nın kendi tasarımının açılması için uygulamanın
 * "Play Store'dan kurulmuş" sayılması gerekir. Shizuku'nun kabuk (shell) yetkisiyle kendimizi
 * {@code pm install -i com.android.vending} ile yeniden kurar. KingInstaller gerekmez.
 * Shizuku sınıfları yoksa ya da erişilemezse her şey sessizce kapanır (uygulama normal çalışır).
 */
public final class YoldaInstaller {
	public static final int SHIZUKU_REQUEST = 7001;
	private static final String PLAY = "com.android.vending";

	private YoldaInstaller() {
	}

	/** Araç modu hazır mı: kurulum kaynağı Play Store (ya da benzeri) görünüyor mu. */
	public static boolean isCarReady(Context ctx) {
		return PLAY.equals(installer(ctx));
	}

	private static final String SEEN_KEY = "aa_seen_in_car";

	/** Yolda'nın kendi tasarımı araç ekranında en az bir kez açıldı mı. */
	public static boolean seenInCar(Context ctx) {
		return prefs(ctx).getBoolean(SEEN_KEY, false);
	}

	public static void markSeenInCar(Context ctx) {
		prefs(ctx).edit().putBoolean(SEEN_KEY, true).apply();
	}

	/**
	 * Bu cihaza ait kurulum durumu. Yedeğe girmez (backup_descriptor, data_extraction_rules): silip yeniden
	 * kurunca Android eski "araçta açıldı" bilgisini geri yükleyip sihirbazı atlatmasın.
	 */
	public static final String DEVICE_PREFS = "yolda_device";

	static android.content.SharedPreferences prefs(Context ctx) {
		return ctx.getApplicationContext().getSharedPreferences(DEVICE_PREFS, Context.MODE_PRIVATE);
	}

	/** Kurulumu yapan uygulamanın okunur adı (KingInstaller Play Store gibi görünür). */
	public static String installerLabel(Context ctx) {
		String i = installer(ctx);
		if (i == null) return "bilinmiyor";
		if (PLAY.equals(i)) return "Play Store";
		try {
			PackageManager pm = ctx.getPackageManager();
			return String.valueOf(pm.getApplicationLabel(pm.getApplicationInfo(i, 0)));
		} catch (Throwable ex) {
			return i;
		}
	}

	public static String installer(Context ctx) {
		try {
			PackageManager pm = ctx.getPackageManager();
			if (Build.VERSION.SDK_INT >= 30)
				return pm.getInstallSourceInfo(ctx.getPackageName()).getInstallingPackageName();
			return pm.getInstallerPackageName(ctx.getPackageName());
		} catch (Throwable ex) {
			return null;
		}
	}

	// ---- Shizuku durumu ----

	public static boolean shizukuInstalled(Context ctx) {
		try {
			ctx.getPackageManager().getPackageInfo("moe.shizuku.privileged.api", 0);
			return true;
		} catch (Throwable ex) {
			return false;
		}
	}

	/** Shizuku çalışıyor (binder bağlı) mu. */
	public static boolean shizukuRunning() {
		try {
			return rikka.shizuku.Shizuku.pingBinder();
		} catch (Throwable ex) {
			return false;
		}
	}

	public static boolean shizukuGranted() {
		try {
			return shizukuRunning() && !rikka.shizuku.Shizuku.isPreV11()
					&& (rikka.shizuku.Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED);
		} catch (Throwable ex) {
			return false;
		}
	}

	public static void requestShizuku() {
		try {
			rikka.shizuku.Shizuku.requestPermission(SHIZUKU_REQUEST);
		} catch (Throwable ex) {
			Log.e(ex, "Shizuku izni istenemedi");
		}
	}

	/**
	 * Kendini Play Store kaynağıyla yeniden kurar (Shizuku kabuğunda {@code pm install -i ...}).
	 * Başarılıysa sistem uygulamayı kısa süre sonra yeniden başlatır.
	 */
	public static FutureSupplier<String> makeCarReady(Context ctx) {
		Promise<String> p = new Promise<>();
		App.get().getExecutor().submit(() -> {
			try {
				if (!shizukuGranted()) {
					p.complete("Önce Shizuku izni gerekli.");
					return;
				}
				String apk = ctx.getApplicationInfo().sourceDir;
				String cmd = "pm install -r -i " + PLAY + " \"" + apk + "\"";
				Process proc = newProcess(new String[]{"sh", "-c", cmd});
				if (proc == null) {
					p.complete("Shizuku kabuğu açılamadı.");
					return;
				}
				StringBuilder out = new StringBuilder();
				try (BufferedReader r = new BufferedReader(new InputStreamReader(proc.getInputStream()))) {
					String line;
					while ((line = r.readLine()) != null) out.append(line).append('\n');
				}
				int code = proc.waitFor();
				String res = out.toString().trim();
				if ((code == 0) || res.contains("Success")) p.complete(null); // uygulama birazdan yeniden başlar
				else p.complete("Kurulum tamamlanamadı: " + (res.isEmpty() ? ("kod " + code) : res));
			} catch (Throwable ex) {
				Log.e(ex, "Araç modu hazırlanamadı");
				p.complete("Hata: " + ex.getClass().getSimpleName());
			}
		});
		return p;
	}

	/**
	 * Uygulama içi güncelleme: indirilen APK'yı Shizuku kabuğunda Play Store kaynağıyla kurar
	 * ({@code pm install -r -i com.android.vending -S <boyut>}, dosya standart girişten akar: kabuğun uygulamanın
	 * klasörünü okuyabilmesi gerekmez). Normal kurulum kaynağı Yolda'ya çevirir ve Android Auto Yolda'yı gizler.
	 * Arka iş parçacığında çağrılmalı. Başarılıysa null (sistem uygulamayı birazdan yeniden başlatır), değilse neden.
	 */
	@androidx.annotation.Nullable
	public static String installUpdate(java.io.File apk) {
		try {
			if (!shizukuGranted()) return "Shizuku izni yok";
			long size = apk.length();
			if (size <= 0) return "APK boş";
			Process proc = newProcess(new String[]{"sh", "-c", installCommand(size)});
			if (proc == null) return "Shizuku kabuğu açılamadı";
			try (java.io.InputStream in = new java.io.FileInputStream(apk);
					 java.io.OutputStream out = proc.getOutputStream()) {
				byte[] buf = new byte[64 * 1024];
				int n;
				while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
			}
			StringBuilder res = new StringBuilder();
			try (BufferedReader r = new BufferedReader(new InputStreamReader(proc.getInputStream()))) {
				String line;
				while ((line = r.readLine()) != null) res.append(line).append('\n');
			}
			int code = proc.waitFor();
			String s = res.toString().trim();
			if ((code == 0) || s.contains("Success")) return null;
			return s.isEmpty() ? ("kod " + code) : s;
		} catch (Throwable ex) {
			Log.e(ex, "Shizuku ile güncelleme kurulamadı");
			return ex.getClass().getSimpleName();
		}
	}

	/** Standart girişten gelen APK'yı Play Store kaynağıyla kuran komut. */
	static String installCommand(long size) {
		return "pm install -r -i " + PLAY + " -S " + size;
	}

	/**
	 * Android Auto'yu durdurur: uygulama listesini bir sonraki bağlantıda yeniden okur (yeni kurulan / kaynağı
	 * değişen Yolda görünsün). Bağlı değilken zararsızdır. Hata metni ya da null döner.
	 */
	public static String refreshAndroidAuto() {
		try {
			if (!shizukuGranted()) return "Shizuku izni yok";
			Process proc = newProcess(new String[]{"sh", "-c", AA_REFRESH});
			if (proc == null) return "Shizuku kabuğu açılamadı";
			int code = proc.waitFor();
			return (code == 0) ? null : ("kod " + code);
		} catch (Throwable ex) {
			Log.e(ex, "Android Auto yenilenemedi");
			return ex.getClass().getSimpleName();
		}
	}

	static final String AA_REFRESH = "am force-stop com.google.android.projection.gearhead";

	/** Shizuku.newProcess gizli bir yöntem; yansıma ile çağrılır. */
	private static Process newProcess(String[] cmd) throws Exception {
		Method m = rikka.shizuku.Shizuku.class.getDeclaredMethod(
				"newProcess", String[].class, String[].class, String.class);
		m.setAccessible(true);
		return (Process) m.invoke(null, cmd, null, null);
	}
}
