package me.aap.fermata.ui.fragment;

import android.content.Context;

import java.io.File;
import java.io.FileOutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Yolda tanı günlüğü: çökmeler (yığın izi), uygulamanın açılışları (telefon / araç) ve önemli olaylar
 * cihazda küçük bir dosyaya yazılır. Ayarlar → Hakkında → "Tanı günlüğü" ile görülür ve kopyalanır; araçta
 * "kendini yeniden başlatma" gibi sorunların nedenini bulmak için.
 */
public final class YoldaLog {
	private static final String FILE = "yolda_log.txt";
	private static final int MAX = 48 * 1024;
	private static volatile boolean installed;
	private static Context app;

	private YoldaLog() {
	}

	/** Yakalanmayan her hatayı günlüğe yazar, sonra önceki işleyiciye devreder (bir kez kurulur). */
	public static synchronized void install(Context ctx) {
		app = ctx.getApplicationContext();
		if (installed) return;
		installed = true;
		Thread.UncaughtExceptionHandler prev = Thread.getDefaultUncaughtExceptionHandler();
		Thread.setDefaultUncaughtExceptionHandler((t, e) -> {
			try {
				add("ÇÖKME [" + t.getName() + "] " + stack(e));
			} catch (Throwable ignore) {
			}
			if (prev != null) prev.uncaughtException(t, e);
		});
		logExitReasons(app);
	}

	/**
	 * Android 11+: uygulamanın önceki kapanışlarının gerçek nedeni (Java çökmesi, yerel çökme, yanıt vermeme,
	 * bellek yetmediği için sistemin kapatması…). "Yolda durduruldu" ve "kendini yeniden başlatıyor"
	 * sorunlarının nedeni böylece günlükte görünür.
	 */
	private static void logExitReasons(Context c) {
		if (android.os.Build.VERSION.SDK_INT < 30) return;
		try {
			android.app.ActivityManager am = c.getSystemService(android.app.ActivityManager.class);
			android.content.SharedPreferences p = c.getSharedPreferences("yolda_log", Context.MODE_PRIVATE);
			long seen = p.getLong("exit_seen", 0);
			long newest = seen;
			java.util.List<android.app.ApplicationExitInfo> l = am.getHistoricalProcessExitReasons(null, 0, 6);
			SimpleDateFormat df = new SimpleDateFormat("dd.MM HH:mm:ss", Locale.ROOT);
			for (int i = l.size() - 1; i >= 0; i--) {
				android.app.ApplicationExitInfo e = l.get(i);
				if (e.getTimestamp() <= seen) continue;
				newest = Math.max(newest, e.getTimestamp());
				StringBuilder b = new StringBuilder("Önceki kapanış ").append(df.format(new Date(e.getTimestamp())))
						.append(": ").append(reasonName(e.getReason()));
				if (e.getDescription() != null) b.append(" · ").append(e.getDescription());
				b.append(" · önem ").append(e.getImportance());
				if (e.getPss() > 0) b.append(" · bellek ").append(e.getPss() / 1024).append(" MB");
				if ((e.getReason() == 2) || (e.getReason() == 5)) b.append(" · sinyal ").append(e.getStatus());
				if (e.getReason() == 6) b.append('\n').append(anrTrace(e)); // yanıt vermedi: ana iş parçacığı nerede takıldı
				// yerel çökme: dökümdeki kütüphane / işlev adları (hangi parça çöktü: VLC, web görünümü, ses tanıma…)
				if ((e.getReason() == 5) && (android.os.Build.VERSION.SDK_INT >= 31)) b.append('\n').append(nativeTrace(e));
				add(b.toString());
			}
			if (newest != seen) p.edit().putLong("exit_seen", newest).apply();
		} catch (Throwable ex) {
			add("Kapanış nedenleri okunamadı: " + ex);
		}
	}

	static String reasonName(int r) {
		return switch (r) {
			case 1 -> "uygulama kendisi çıktı";
			case 2 -> "sinyal ile sonlandı";
			case 3 -> "BELLEK YETMEDİ (sistem kapattı)";
			case 4 -> "ÇÖKME (Java)";
			case 5 -> "YEREL ÇÖKME (native)";
			case 6 -> "YANIT VERMEDİ (ANR)";
			case 7 -> "başlatılamadı";
			case 8 -> "izin değişti";
			case 9 -> "aşırı kaynak kullanımı";
			case 10 -> "kullanıcı kapattı";
			case 11 -> "kullanıcı durdurdu";
			case 12 -> "bağlı işlem kapandı";
			case 13 -> "diğer (sistem)";
			case 14 -> "donduruldu";
			case 15 -> "paket durumu değişti";
			case 16 -> "uygulama güncellendi";
			default -> "bilinmiyor (" + r + ")";
		};
	}

	/**
	 * Yerel çökme dökümü (Android 12+, ikili biçim): içindeki okunabilir dizgilerden kütüphane ve işlev adları
	 * çıkarılır. Tam döküm çözülemez ama hangi kütüphanede çöktüğü (libvlc, webview, vosk…) görünür.
	 */
	@androidx.annotation.RequiresApi(30)
	static String nativeTrace(android.app.ApplicationExitInfo e) {
		try (java.io.InputStream in = e.getTraceInputStream()) {
			if (in == null) return "döküm yok";
			byte[] buf = new byte[300_000];
			int n = 0;
			for (int r; (n < buf.length) && ((r = in.read(buf, n, buf.length - n)) > 0); ) n += r;
			return printable(buf, n);
		} catch (Throwable ex) {
			return "döküm okunamadı: " + ex;
		}
	}

	/** İkili veriden kütüphane (.so) ve işlev adı gibi görünen dizgiler: sıralı, tekrarsız, en çok 20. */
	static String printable(byte[] buf, int n) {
		java.util.LinkedHashSet<String> out = new java.util.LinkedHashSet<>();
		StringBuilder cur = new StringBuilder();
		for (int i = 0; i <= n; i++) {
			int c = (i < n) ? (buf[i] & 0xff) : 0;
			if ((c >= 0x20) && (c < 0x7f)) {
				cur.append((char) c);
				continue;
			}
			if (cur.length() >= 6) {
				String t = cur.toString();
				if (t.contains(".so") || t.contains("Abort message") || t.startsWith("_Z") || t.contains("::")
						|| t.startsWith("SIG")) out.add(t.length() > 160 ? t.substring(0, 160) : t);
			}
			cur.setLength(0);
			if (out.size() >= 20) break;
		}
		return out.isEmpty() ? "dökümde okunur ad yok" : String.join(" | ", out);
	}

	@androidx.annotation.RequiresApi(30)
	private static String anrTrace(android.app.ApplicationExitInfo e) {
		try (java.io.InputStream in = e.getTraceInputStream()) {
			if (in == null) return "";
			byte[] buf = new byte[200_000];
			int n = 0;
			for (int r; (n < buf.length) && ((r = in.read(buf, n, buf.length - n)) > 0); ) n += r;
			String s = new String(buf, 0, n, StandardCharsets.UTF_8);
			int i = s.indexOf("\"main\"");
			if (i < 0) return "";
			int end = s.indexOf("\n\n", i);
			return s.substring(i, (end < 0) ? Math.min(s.length(), i + 3000) : Math.min(end, i + 3000));
		} catch (Throwable ex) {
			return "";
		}
	}

	private static String lastLine;
	private static int repeats;
	private static long repeatFrom;

	public static synchronized void add(String line) {
		android.util.Log.i("Yolda", line); // test ve hata ayıklama kayıtlarında da görünsün
		Context c = app;
		if (c == null) return;
		// aynı satır art arda gelirse (saniyede bir aynı bilgi) günlüğü doldurmasın: bir kez yazılır, sonra özet
		if (line.equals(lastLine)) {
			if (repeats++ == 0) repeatFrom = System.currentTimeMillis();
			return;
		}
		String summary = null;
		if (repeats > 0) summary = "  ↑ aynı satır " + repeats + " kez daha ("
				+ Math.max(1, (System.currentTimeMillis() - repeatFrom) / 1000) + " sn boyunca)";
		lastLine = line;
		repeats = 0;
		try {
			File f = new File(c.getFilesDir(), FILE);
			if (f.length() > MAX) trim(f);
			String ts = new SimpleDateFormat("dd.MM HH:mm:ss", Locale.ROOT).format(new Date());
			try (FileOutputStream out = new FileOutputStream(f, true)) {
				if (summary != null) out.write((ts + summary + "\n").getBytes(StandardCharsets.UTF_8));
				out.write((ts + "  " + line + "\n").getBytes(StandardCharsets.UTF_8));
			}
		} catch (Throwable ignore) {
		}
	}

	public static String read(Context ctx) {
		try {
			File f = new File(ctx.getApplicationContext().getFilesDir(), FILE);
			if (!f.isFile()) return "";
			byte[] b = java.nio.file.Files.readAllBytes(f.toPath());
			return new String(b, StandardCharsets.UTF_8);
		} catch (Throwable ex) {
			return "Günlük okunamadı: " + ex;
		}
	}

	/** Gösterilecek ve kopyalanacak bölüm: son kayıtlar, önünde kesilen yerdeki yolculuk satırları (29 Ara: işe gidişin kaydı kesilmişti). */
	static String digest(String all) {
		int max = 9000;
		if (all.length() <= max) return all;
		int cut = all.indexOf('\n', all.length() - max) + 1;
		java.util.ArrayDeque<String> trip = new java.util.ArrayDeque<>();
		int n = 0;
		for (String s : all.substring(0, cut).split("\n")) {
			if (!s.contains("Yol tarifi") && !s.contains("Rota") && !s.contains("Yer arandı") && !s.contains("Haritalar") && !s.contains("ÇÖKME") && !s.contains("Yolculuk")) continue;
			trip.add(s);
			n += s.length() + 1;
			while (n > 6000) n -= trip.poll().length() + 1;
		}
		return (trip.isEmpty() ? "…" : ("— Önceki yolculuk kayıtları —\n" + String.join("\n", trip) + "\n— Son kayıtlar —\n")) + all.substring(cut);
	}

	public static void clear(Context ctx) {
		//noinspection ResultOfMethodCallIgnored
		new File(ctx.getApplicationContext().getFilesDir(), FILE).delete();
	}

	static String stack(Throwable e) {
		StringWriter sw = new StringWriter();
		e.printStackTrace(new PrintWriter(sw));
		String s = sw.toString();
		return (s.length() > 4000) ? s.substring(0, 4000) + "…" : s;
	}

	private static void trim(File f) {
		try {
			byte[] b = java.nio.file.Files.readAllBytes(f.toPath());
			int from = Math.max(0, b.length - MAX / 2);
			try (FileOutputStream out = new FileOutputStream(f, false)) {
				out.write(b, from, b.length - from);
			}
		} catch (Throwable ignore) {
		}
	}
}
