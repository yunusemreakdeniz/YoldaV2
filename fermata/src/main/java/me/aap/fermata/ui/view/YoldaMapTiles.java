package me.aap.fermata.ui.view;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.SystemClock;
import android.util.LruCache;

import androidx.annotation.Nullable;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import me.aap.fermata.ui.fragment.YoldaInfo;
import me.aap.fermata.ui.fragment.YoldaLog;
import me.aap.fermata.ui.fragment.YoldaTomTom;

/**
 * Haritanın kareleri (OpenStreetMap). Görünenler bellekte (en çok 10 MB), gezilen yerler diskte 30 gün durur: aynı yol
 * internetsiz de çizilir, sunucuya yeniden sorulmaz. Yalnız ekranda görünen kareler istenir.
 */
final class YoldaMapTiles {
	private static final int MEM = 10 << 20;
	/** Trafik katmanının karesi (TomTom): diske yazılmaz, 4 dakikada bir tazelenir. */
	static final long FLOW = 1L << 56, FLOW_FRESH = 4 * 60_000L;
	private static volatile long flowOffUntil;
	@Nullable
	private static volatile Context app;
	private static final long KEEP = 30L * 24 * 3600_000L, DISK = 100L << 20;
	static final int MAX_Z = 19;

	static final class Tile {
		final Bitmap bmp;
		final long at;

		Tile(Bitmap b, long at) {
			bmp = b;
			this.at = at;
		}
	}

	private static final LruCache<Long, Tile> cache = new LruCache<Long, Tile>(MEM) {
		@Override
		protected int sizeOf(Long k, Tile t) {
			return t.bmp.getAllocationByteCount();
		}
	};
	private static final Object lock = new Object();
	/** Sıradaki istekler: en önemlisi başta; harita her çiziminde yeniler. */
	private static List<Long> queue = new ArrayList<>();
	private static final Set<Long> busy = new HashSet<>();
	private static final ConcurrentHashMap<Long, Long> failed = new ConcurrentHashMap<>();
	private static final Set<Runnable> listeners = ConcurrentHashMap.newKeySet();
	private static int workers;
	private static boolean pruned;
	private static volatile boolean logged;
	@Nullable
	private static volatile File dir;

	private YoldaMapTiles() {
	}

	static long key(int z, int x, int y) {
		return ((long) z << 48) | ((long) x << 24) | y;
	}

	/** Trafik katmanı çizilebilir mi: kullanıcının TomTom anahtarı var ve sunucu kapatmadı. */
	static boolean flow(Context ctx) {
		return (SystemClock.elapsedRealtime() >= flowOffUntil) && (YoldaTomTom.tileKey(ctx) != null);
	}

	@Nullable
	static Tile get(long k) {
		return cache.get(k);
	}

	/** Bellekteki kare sayısı (test). */
	static int loaded() {
		return cache.snapshot().size();
	}

	static void addListener(Runnable r) {
		listeners.add(r);
	}

	static void removeListener(Runnable r) {
		listeners.remove(r);
	}

	/** Harita kapandı: bekleyen istekler düşer, belleğin çoğu boşalır (kareler diskte). */
	static void release() {
		synchronized (lock) {
			queue = new ArrayList<>();
		}
		if (listeners.isEmpty()) cache.trimToSize(MEM / 5);
		else for (Runnable r : listeners) r.run(); // başka bir harita görünüyor: isteğini yenilesin
	}

	static void want(Context ctx, List<Long> keys) {
		if (keys.isEmpty()) return;
		long now = SystemClock.elapsedRealtime();
		synchronized (lock) {
			if (app == null) app = ctx.getApplicationContext();
			if (dir == null) dir = new File(ctx.getApplicationContext().getCacheDir(), "harita");
			queue = new ArrayList<>();
			for (long k : keys) {
				Long f = failed.get(k);
				if (busy.contains(k) || ((f != null) && (now - f < 15_000))) continue;
				queue.add(k);
			}
			for (int i = Math.min(3, queue.size()) - workers; i > 0; i--) {
				workers++;
				Thread t = new Thread(YoldaMapTiles::work, "yolda-harita");
				t.setPriority(Thread.MIN_PRIORITY + 1);
				t.setDaemon(true);
				t.start();
			}
		}
	}

	private static void work() {
		while (true) {
			long k;
			synchronized (lock) {
				if (queue.isEmpty()) {
					workers--;
					break;
				}
				k = queue.remove(0);
				busy.add(k);
			}
			Bitmap b = null;
			try {
				int z = (int) ((k >>> 48) & 0xFF), x = (int) ((k >>> 24) & 0xFFFFFF), y = (int) (k & 0xFFFFFF);
				b = ((k & FLOW) != 0) ? loadFlow(z, x, y) : load(z, x, y);
			} catch (Throwable ex) {
				if (!logged) YoldaLog.add("Harita karesi alınamadı: " + ex.getClass().getSimpleName());
				logged = true;
			}
			if (b != null) {
				failed.remove(k);
				cache.put(k, new Tile(b, SystemClock.uptimeMillis()));
			} else failed.put(k, SystemClock.elapsedRealtime());
			synchronized (lock) {
				busy.remove(k);
			}
			if (b != null) for (Runnable r : listeners) r.run();
		}
		prune();
	}

	/** Trafiğin akışı (yeşil, turuncu, kırmızı yollar; zemini saydam). Adres anahtarı taşır: günlüğe yazılmaz. */
	@Nullable
	private static Bitmap loadFlow(int z, int x, int y) throws Exception {
		Context c = app;
		String key = (c == null) ? null : YoldaTomTom.tileKey(c);
		if (key == null) return null;
		int[] code = new int[1];
		byte[] d = fetch("https://api.tomtom.com/traffic/map/4/tile/flow/relative0/" + z + "/" + x + "/" + y + ".png?key="
				+ java.net.URLEncoder.encode(key, "UTF-8"), code);
		YoldaTomTom.onCode(YoldaTomTom.FLOW, code[0], null);
		if (d != null) return BitmapFactory.decodeByteArray(d, 0, d.length);
		// anahtarın trafik izni yok ya da kota doldu: bir süre sorma (hız sınırı isteklerini etkilemez)
		if ((code[0] == 401) || (code[0] == 403) || (code[0] == 429)) {
			flowOffUntil = SystemClock.elapsedRealtime() + ((code[0] == 429) ? 3_600_000L : 6 * 3_600_000L);
			YoldaLog.add("Trafik katmanı kapandı: TomTom yanıtı " + code[0]);
		}
		return null;
	}

	@Nullable
	private static Bitmap load(int z, int x, int y) throws Exception {
		File f = new File(dir, z + "/" + x + "/" + y + ".png");
		boolean has = f.length() > 0;
		if (has && (System.currentTimeMillis() - f.lastModified() < KEEP)) {
			Bitmap b = decode(java.nio.file.Files.readAllBytes(f.toPath()));
			if (b != null) return b;
		}
		byte[] d;
		try {
			int[] code = new int[1];
			d = fetch("https://tile.openstreetmap.org/" + z + "/" + x + "/" + y + ".png", code);
			if (d == null) throw new java.io.IOException("HTTP " + code[0]);
		} catch (Exception ex) {
			if (has) return decode(java.nio.file.Files.readAllBytes(f.toPath())); // internet yok: eskimiş kare de iş görür
			throw ex;
		}
		Bitmap b = decode(d);
		if (b == null) return null;
		File p = f.getParentFile(), tmp = new File(f.getPath() + ".tmp");
		if ((p != null) && (p.isDirectory() || p.mkdirs() || p.isDirectory())) {
			try (FileOutputStream o = new FileOutputStream(tmp)) {
				o.write(d);
			} catch (java.io.IOException ignore) { // yer yok: kare yine de çizilir
				return b;
			}
			if (!tmp.renameTo(f)) tmp.delete();
		}
		return b;
	}

	@Nullable
	private static Bitmap decode(byte[] d) {
		BitmapFactory.Options o = new BitmapFactory.Options();
		o.inPreferredConfig = Bitmap.Config.RGB_565;
		return BitmapFactory.decodeByteArray(d, 0, d.length, o);
	}

	/** Yanıt 200 değilse null; kodu {@code code}'da. */
	@Nullable
	private static byte[] fetch(String url, int[] code) throws Exception {
		HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
		c.setConnectTimeout(8000);
		c.setReadTimeout(10_000);
		c.setRequestProperty("User-Agent", YoldaInfo.APP_UA);
		try {
			if ((code[0] = c.getResponseCode()) != 200) return null;
			try (InputStream in = c.getInputStream(); ByteArrayOutputStream out = new ByteArrayOutputStream(32_768)) {
				byte[] b = new byte[8192];
				for (int n; (n = in.read(b)) > 0; ) out.write(b, 0, n);
				return out.toByteArray();
			}
		} finally {
			c.disconnect();
		}
	}

	/** Açılış başına bir kez: disk sınırı aşıldıysa en eski kareler silinir. */
	private static void prune() {
		File root;
		synchronized (lock) {
			if (pruned || (dir == null)) return;
			pruned = true;
			root = dir;
		}
		try {
			List<File> all = new ArrayList<>();
			long sum = 0;
			File[] zs = root.listFiles();
			if (zs != null) for (File z : zs) {
				File[] xs = z.listFiles();
				if (xs != null) for (File x : xs) {
					File[] ys = x.listFiles();
					if (ys == null) continue;
					all.addAll(Arrays.asList(ys));
					for (File y : ys) sum += y.length();
				}
			}
			if (sum <= DISK) return;
			java.util.Map<File, Long> at = new java.util.HashMap<>(); // sıralarken değişmesin
			for (File f : all) at.put(f, f.lastModified());
			all.sort((a, b) -> Long.compare(at.get(a), at.get(b)));
			for (File f : all) {
				if (sum <= DISK * 3 / 4) break;
				long n = f.length();
				if (f.delete()) sum -= n;
			}
		} catch (Throwable ignore) {
		}
	}
}
