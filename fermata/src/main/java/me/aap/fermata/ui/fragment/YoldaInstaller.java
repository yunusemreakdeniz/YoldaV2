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
 * telefonun paket yükleyicisini Play Store kaynağıyla açarak yeniden kurar (KingInstaller yöntemi).
 * Shizuku sınıfları yoksa ya da erişilemezse her şey sessizce kapanır (uygulama normal çalışır).
 */
public final class YoldaInstaller {
	public static final int SHIZUKU_REQUEST = 7001;
	private static final String PLAY = "com.android.vending";

	private YoldaInstaller() {
	}

	/** Araç modu hazır mı: kurulum kaynağı Play Store (ya da benzeri) görünüyor mu. */
	public static boolean isCarReady(Context ctx) {
		return carReady(installer(ctx), initiator(ctx), Build.VERSION.SDK_INT);
	}

	/**
	 * Android Auto, kurulumu yapan Play Store olsa bile kurulumu başlatan kabuksa (pm install) uygulamayı
	 * gizler. Başlatan, telefonun paket yükleyicisi (ya da Play Store) olmalı. KingInstaller da buna bakar.
	 */
	static boolean carReady(String installing, String initiating, int sdk) {
		if (!PLAY.equals(installing)) return false;
		if (sdk < 30) return true;
		if (initiating == null) return false;
		return PLAY.equals(initiating) || initiating.contains("packageinstaller");
	}

	/** Kurulumu başlatan paket (Android 11+), yoksa null. */
	public static String initiator(Context ctx) {
		try {
			if (Build.VERSION.SDK_INT >= 30)
				return ctx.getPackageManager().getInstallSourceInfo(ctx.getPackageName()).getInitiatingPackageName();
		} catch (Throwable ignore) {
		}
		return null;
	}

	/** Tanı için: "kuran X · başlatan Y". */
	public static String sourceSummary(Context ctx) {
		return "kuran " + installerLabel(ctx) + " · başlatan " + initiator(ctx);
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
	 * Kendini Play Store kaynağıyla yeniden kurar: kendi APK'sını önbelleğe kopyalayıp telefonun yükleyicisini
	 * Shizuku kabuğu adına açar (bkz. {@link #installViaSystem}). Kullanıcı yükleyicide "Güncelle"ye basar.
	 */
	public static FutureSupplier<String> makeCarReady(Context ctx) {
		Promise<String> p = new Promise<>();
		App.get().getExecutor().submit(() -> {
			try {
				if (!shizukuGranted()) {
					p.complete("Önce Shizuku izni gerekli.");
					return;
				}
				java.io.File dir = new java.io.File(ctx.getCacheDir(), "updates");
				//noinspection ResultOfMethodCallIgnored
				dir.mkdirs();
				java.io.File apk = new java.io.File(dir, "yolda-arac.apk");
				try (java.io.InputStream in = new java.io.FileInputStream(ctx.getApplicationInfo().sourceDir);
						 java.io.OutputStream out = new java.io.FileOutputStream(apk)) {
					byte[] buf = new byte[64 * 1024];
					int n;
					while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
				}
				p.complete(installViaSystem(ctx, apk));
			} catch (Throwable ex) {
				Log.e(ex, "Araç modu hazırlanamadı");
				p.complete("Hata: " + ex.getClass().getSimpleName());
			}
		});
		return p;
	}

	/**
	 * APK'yı telefonun paket yükleyicisiyle kurar; yükleyici Shizuku kabuğu adına açıldığı için "kuran" Play
	 * Store, "başlatan" paket yükleyici olur ve Android Auto Yolda'yı gösterir. ({@code pm install -i} ile
	 * başlatan kabuk olur, Android Auto gizler.) Kullanıcı yükleyicide onaylar. Arka iş parçacığında çağrılmalı;
	 * yükleyici açıldıysa null, değilse neden.
	 */
	@androidx.annotation.Nullable
	public static String installViaSystem(Context ctx, java.io.File apk) {
		try {
			if (!shizukuGranted()) return "Shizuku izni yok";
			if (apk.length() <= 0) return "APK boş";
			android.net.Uri uri = androidx.core.content.FileProvider.getUriForFile(ctx,
					ctx.getPackageName() + ".FileProvider", apk);
			grantToInstallers(ctx, uri);
			String target = systemInstaller(ctx, uri);
			YoldaLog.add("Paket yükleyici: " + target);
			Process proc = newProcess(new String[]{"sh", "-c", systemInstallCommand(uri.toString(), target)});
			if (proc == null) return "Shizuku kabuğu açılamadı";
			StringBuilder res = new StringBuilder();
			try (BufferedReader r = new BufferedReader(new InputStreamReader(proc.getInputStream()))) {
				String line;
				while ((line = r.readLine()) != null) res.append(line).append('\n');
			}
			try (BufferedReader r = new BufferedReader(new InputStreamReader(proc.getErrorStream()))) {
				String line;
				while ((line = r.readLine()) != null) res.append(line).append('\n');
			}
			int code = proc.waitFor();
			String s = res.toString().trim();
			if ((code == 0) && !s.contains("Error")) return null;
			return s.isEmpty() ? ("kod " + code) : s;
		} catch (Throwable ex) {
			Log.e(ex, "Yükleyici açılamadı");
			return "Hata: " + ex.getClass().getSimpleName();
		}
	}

	private static final String[] INSTALLERS = {"com.android.shell", "com.google.android.packageinstaller",
			"com.android.packageinstaller", "com.samsung.android.packageinstaller", "com.miui.packageinstaller",
			"com.coloros.packageinstaller", "com.oplus.packageinstaller", "com.huawei.appmarket"};

	/** APK'nın okunabilmesi için kabuğa ve telefondaki paket yükleyicilere okuma izni. */
	private static void grantToInstallers(Context ctx, android.net.Uri uri) {
		java.util.Set<String> pkgs = new java.util.LinkedHashSet<>(java.util.Arrays.asList(INSTALLERS));
		try {
			android.content.Intent i = new android.content.Intent(android.content.Intent.ACTION_INSTALL_PACKAGE);
			i.setDataAndType(uri, APK_MIME);
			for (android.content.pm.ResolveInfo ri : ctx.getPackageManager().queryIntentActivities(i, 0))
				pkgs.add(ri.activityInfo.packageName);
		} catch (Throwable ignore) {
		}
		for (String p : pkgs) {
			try {
				ctx.grantUriPermission(p, uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION);
			} catch (Throwable ignore) {
			}
		}
	}

	static final String APK_MIME = "application/vnd.android.package-archive";

	/**
	 * Telefonun kendi (sistem) paket yükleyicisi. Belirtilmezse APK kurabilen başka bir uygulama (ör. KingInstaller)
	 * açılabiliyor; o zaman "başlatan" o uygulama olur. Bulunamazsa null (seçimi sistem yapar).
	 */
	@androidx.annotation.Nullable
	static String systemInstaller(Context ctx, android.net.Uri uri) {
		PackageManager pm = ctx.getPackageManager();
		java.util.List<String> sys = new java.util.ArrayList<>();
		try {
			android.content.Intent i = new android.content.Intent(android.content.Intent.ACTION_INSTALL_PACKAGE);
			i.setDataAndType(uri, APK_MIME);
			for (android.content.pm.ResolveInfo ri : pm.queryIntentActivities(i, PackageManager.MATCH_SYSTEM_ONLY)) {
				android.content.pm.ApplicationInfo ai = ri.activityInfo.applicationInfo;
				if ((ai.flags & android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0) sys.add(ri.activityInfo.packageName);
			}
		} catch (Throwable ignore) {
		}
		String pick = pickInstaller(sys);
		if (pick != null) return pick;
		for (String p : INSTALLERS) {
			if (!p.contains("packageinstaller")) continue;
			try {
				android.content.pm.ApplicationInfo ai = pm.getApplicationInfo(p, 0);
				if ((ai.flags & android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0) return p;
			} catch (Throwable ignore) {
			}
		}
		return null;
	}

	/** Sistem uygulamaları arasından paket yükleyiciyi seçer ("packageinstaller" adlısı önce). */
	@androidx.annotation.Nullable
	static String pickInstaller(java.util.List<String> systemPkgs) {
		for (String p : systemPkgs) if (p.contains("packageinstaller")) return p;
		return systemPkgs.isEmpty() ? null : systemPkgs.get(0);
	}

	/** Paket yükleyiciyi kabuk adına, Play Store kaynağıyla açan komut; pkg verilirse yalnız o uygulama açılır. */
	static String systemInstallCommand(String uri, @androidx.annotation.Nullable String pkg) {
		return "am start --user 0 -a android.intent.action.INSTALL_PACKAGE -d '" + uri.replace("'", "") + "' -t " + APK_MIME
				+ ((pkg != null) ? " -p " + pkg.replaceAll("[^A-Za-z0-9._]", "") : "")
				+ " -f 0x10000001"
				+ " --es android.intent.extra.INSTALLER_PACKAGE_NAME " + PLAY
				+ " --ez android.intent.extra.NOT_UNKNOWN_SOURCE true"
				+ " --es android.intent.extra.REFERRER_NAME android-app://" + PLAY
				+ " --ei android.content.pm.extra.INSTALL_REASON 1";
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
