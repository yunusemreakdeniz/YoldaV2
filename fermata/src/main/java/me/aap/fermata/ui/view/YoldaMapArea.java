package me.aap.fermata.ui.view;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import me.aap.fermata.ui.fragment.YoldaLog;
import me.aap.utils.app.App;

/**
 * Kullanıcının indirdiği çevre haritası: gezerken biriken karelerden ayrı durur, yer açmak için silinmez. İnternet
 * çekmeyen yerde harita buradan çizilir. Yarım kalan indirme kaldığı yerden sürer.
 */
public final class YoldaMapArea {
	private static final String AT = "map_area_at", SIZE = "map_area_size", KM = "map_area_km";
	/** Bir karenin ortalama boyu (KB): indirmeden önce yazılan tahmin. */
	private static final int TILE_KB = 30;
	private static final long NEW = 7L * 24 * 3600_000L, ROOM = 300L << 20;
	public static final int[] SIZES = {10, 25, 50};

	private static volatile int seq, percent = -1;
	@Nullable
	private static volatile String error;
	@Nullable
	private static volatile Runnable listener;

	private YoldaMapArea() {
	}

	static File root(Context ctx) {
		return new File(ctx.getNoBackupFilesDir(), "harita-cevre");
	}

	static File file(File root, int z, int x, int y) {
		return new File(root, z + "/" + x + "/" + y + ".pbf");
	}

	private static SharedPreferences prefs(Context ctx) {
		return ctx.getSharedPreferences(YoldaStyle.PREFS, Context.MODE_PRIVATE);
	}

	/** İnerken yüzde; inmiyorsa -1. */
	public static int percent() {
		return percent;
	}

	/** Son indirme yarım kaldıysa nedeni. */
	@Nullable
	public static String error() {
		return error;
	}

	/** Değişince ana iş parçacığında çağrılır; null bırakır. */
	public static void listen(@Nullable Runnable r) {
		listener = r;
	}

	private static void changed() {
		App.get().getHandler().post(() -> {
			Runnable r = listener;
			if (r != null) r.run();
		});
	}

	public static boolean has(Context ctx) {
		return prefs(ctx).getLong(AT, 0) > 0;
	}

	/** Seçili yarıçap (km). */
	public static int km(Context ctx) {
		return prefs(ctx).getInt(KM, SIZES[1]);
	}

	public static void setKm(Context ctx, int km) {
		prefs(ctx).edit().putInt(KM, km).apply();
	}

	/** Bu yarıçapın yaklaşık boyu (MB). */
	public static int guess(double lat, double lon, int km) {
		return Math.max(1, YoldaVector.around(lat, lon, km).size() * TILE_KB / 1024);
	}

	/** Durum satırı. */
	public static String note(Context ctx) {
		int p = percent;
		if (p >= 0) return "İniyor · %" + p;
		String e = error;
		if (e != null) return e;
		SharedPreferences s = prefs(ctx);
		if (!has(ctx)) return "İnternet çekmeyen yerde de harita açılır";
		return "Telefonda · " + Math.max(1, s.getLong(SIZE, 0) >> 20) + " MB · " + new SimpleDateFormat("d MMMM", new Locale("tr")).format(new Date(s.getLong(AT, 0)));
	}

	public static void stop() {
		seq++;
		percent = -1;
		error = null;
		changed();
	}

	public static void delete(Context ctx) {
		stop();
		prefs(ctx).edit().remove(AT).remove(SIZE).apply();
		File r = root(ctx), gone = new File(r.getPath() + "-" + System.currentTimeMillis());
		if (!r.renameTo(gone)) gone = r;
		File g = gone;
		Thread t = new Thread(() -> drop(g), "yolda-harita-sil");
		t.setDaemon(true);
		t.start();
	}

	private static void drop(File f) {
		File[] l = f.listFiles();
		if (l != null) for (File c : l) drop(c);
		f.delete();
	}

	private static long size(File f) {
		File[] l = f.listFiles();
		if (l == null) return f.length();
		long n = 0;
		for (File c : l) n += size(c);
		return n;
	}

	public static void start(Context ctx, double lat, double lon, int km) {
		Context a = ctx.getApplicationContext();
		int me = ++seq;
		percent = 0;
		error = null;
		changed();
		Thread t = new Thread(() -> run(a, me, lat, lon, km), "yolda-harita-cevre");
		t.setPriority(Thread.MIN_PRIORITY);
		t.setDaemon(true);
		t.start();
	}

	private static void run(Context ctx, int me, double lat, double lon, int km) {
		File root = root(ctx);
		List<Long> all = YoldaVector.around(lat, lon, km);
		long now = System.currentTimeMillis();
		int bad = 0, row = 0, got = 0;
		String err = null;
		YoldaMapTiles.ready(ctx);
		root.mkdirs();
		for (int i = 0; i < all.size(); i++) {
			if (me != seq) return;
			long k = all.get(i);
			int z = (int) ((k >>> 48) & 0xFF), x = (int) ((k >>> 24) & 0xFFFFFF), y = (int) (k & 0xFFFFFF);
			File f = file(root, z, x, y);
			if (!f.exists() || (now - f.lastModified() > NEW)) try {
				if ((i % 50 == 0) && (root.getUsableSpace() < ROOM)) {
					err = "Telefonda yer kalmadı, harita yarım";
					break;
				}
				byte[] d = YoldaMapTiles.download(z, x, y);
				YoldaMapTiles.save(f, d); // boş kare de yazılır (deniz): yeniden sorulmasın
				got++;
				row = 0;
				Thread.sleep(25);
			} catch (InterruptedException ex) {
				return;
			} catch (Exception ex) {
				bad++;
				if (++row >= 6) { // bağlantı koptu
					err = "İnternet kesildi · İndir'e dokun, kaldığı yerden sürer";
					break;
				}
			}
			int p = Math.min(99, (i + 1) * 100 / all.size());
			if ((me == seq) && (p != percent)) {
				percent = p;
				changed();
			}
		}
		if (me != seq) return;
		if ((err == null) && (bad > 0)) err = bad + " parça inmedi · İndir'e dokun, tamamlansın";
		long bytes = size(root);
		if (bytes > 0) prefs(ctx).edit().putLong(AT, System.currentTimeMillis()).putLong(SIZE, bytes).apply();
		error = err;
		percent = -1;
		YoldaLog.add("Çevre haritası: " + km + " km, " + got + " yeni parça, " + (bytes >> 20) + " MB" + ((err == null) ? "" : (" · " + err)));
		changed();
	}
}
