package me.aap.fermata.ui.view;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import me.aap.fermata.ui.fragment.YoldaLog;
import me.aap.utils.app.App;

/**
 * İndirilen haritalar: kullanıcının seçtiği bölgeler. Gezerken biriken karelerden ayrı durur, yer açmak için silinmez;
 * internet çekmeyen yerde harita buradan çizilir. Yarım kalan indirme kaldığı yerden sürer.
 * <p>
 * Veriyi veren OpenFreeMap'in koşulu: kullanıcının başlattığı her indirme en çok 3000 kare ve 50 MB, aynı anda en çok 4
 * istek. Bu yüzden bölgeler tek tek iner ve yarıçap 40 km ile sınırlıdır.
 */
public final class YoldaMapArea {
	private static final String LIST = "map_areas", AT = "map_area_at", SIZE = "map_area_size", KM = "map_area_km";
	private static final long DAY = 24 * 3600_000L, FRESH = 7 * DAY, ROOM = 300L << 20;
	/** Bu kadar eskiyen bölge için yenileme önerilir. */
	private static final long OLD = 90 * DAY;
	static final int MAX_TILES = 3000, WORKERS = 3, MAX_AREAS = 12;
	static final long MAX_BYTES = 50_000_000L;
	public static final int[] SIZES = {10, 25, 40};
	/** Yarıçapların yaklaşık boyu (kırsal ile büyük kent arası; ölçüldü). */
	private static final String[] ABOUT = {"4–15 MB", "5–30 MB", "5–45 MB"};

	/** @param done tamamı telefonda mı; değilse yarım */
	public record Area(String id, String name, double lat, double lon, int km, long at, long bytes, boolean done) {
		public boolean old() {
			return done && (System.currentTimeMillis() - at > OLD);
		}
	}

	private static volatile int seq, percent;
	/** İnen bölge ve sırada bekleyenler (ilki inen). */
	private static final List<String> queue = new ArrayList<>();
	@Nullable
	private static volatile String error, errorId;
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

	// ---- liste ----

	public static synchronized List<Area> list(Context ctx) {
		List<Area> l = new ArrayList<>();
		SharedPreferences p = prefs(ctx);
		if (p.getLong(AT, 0) > 0) { // tek bölgeli sürümden
			Area a = old(root(ctx), p.getInt(KM, 25), p.getLong(AT, 0), p.getLong(SIZE, 0));
			p.edit().remove(AT).remove(SIZE).remove(KM).apply();
			if (a != null) {
				l.add(a);
				store(ctx, l);
			}
			return l;
		}
		try {
			JSONArray a = new JSONArray(p.getString(LIST, "[]"));
			for (int i = 0; i < a.length(); i++) {
				JSONObject o = a.getJSONObject(i);
				l.add(new Area(o.getString("id"), o.getString("n"), o.getDouble("la"), o.getDouble("lo"), o.getInt("km"), o.optLong("at"), o.optLong("b"), o.optBoolean("ok")));
			}
		} catch (Exception ignore) {
		}
		return l;
	}

	private static synchronized void store(Context ctx, List<Area> l) {
		JSONArray a = new JSONArray();
		try {
			for (Area x : l) a.put(new JSONObject().put("id", x.id).put("n", x.name).put("la", x.lat).put("lo", x.lon).put("km", x.km).put("at", x.at).put("b", x.bytes).put("ok", x.done));
		} catch (Exception ignore) {
		}
		prefs(ctx).edit().putString(LIST, a.toString()).apply();
	}

	/** Eski sürüm bölgenin yerini yazmıyordu: ayrıntılı karelerin ortası. */
	@Nullable
	static Area old(File root, int km, long at, long bytes) {
		int x0 = Integer.MAX_VALUE, x1 = -1, y0 = Integer.MAX_VALUE, y1 = -1;
		File[] xs = new File(root, "" + YoldaVector.MAX_Z).listFiles();
		if (xs != null) for (File x : xs) try {
			int n = Integer.parseInt(x.getName());
			x0 = Math.min(x0, n);
			x1 = Math.max(x1, n);
			String[] ys = x.list();
			if (ys != null) for (String y : ys) if (y.endsWith(".pbf")) {
				n = Integer.parseInt(y.substring(0, y.length() - 4));
				y0 = Math.min(y0, n);
				y1 = Math.max(y1, n);
			}
		} catch (NumberFormatException ignore) {
		}
		if ((x1 < 0) || (y1 < 0)) return null;
		double n = 1L << YoldaVector.MAX_Z, lon = (x0 + x1 + 1) / 2d / n * 360 - 180, lat = Math.toDegrees(Math.atan(Math.sinh(Math.PI * (1 - (y0 + y1 + 1) / n))));
		return new Area("cevre", "Çevrem", lat, lon, Math.min(km, SIZES[SIZES.length - 1]), at, bytes, true);
	}

	@Nullable
	private static Area find(List<Area> l, String id) {
		for (Area a : l) if (a.id.equals(id)) return a;
		return null;
	}

	private static synchronized void put(Context ctx, Area a) {
		List<Area> l = list(ctx);
		for (int i = 0; i < l.size(); i++) if (l.get(i).id.equals(a.id)) {
			l.set(i, a);
			store(ctx, l);
			return;
		}
		l.add(0, a);
		store(ctx, l);
	}

	/** Bu yer indirilmiş bir bölgenin içinde mi. */
	public static boolean covers(Context ctx, double lat, double lon) {
		for (Area a : list(ctx)) if (a.done && (km(a.lat, a.lon, lat, lon) <= a.km)) return true;
		return false;
	}

	private static double km(double la, double lo, double lat, double lon) {
		double x = (lo - lon) * Math.cos(Math.toRadians((la + lat) / 2)), y = la - lat;
		return Math.hypot(x, y) * 111.195;
	}

	// ---- durum ----

	/** Bu bölge iniyorsa yüzdesi, sırada bekliyorsa -2, ikisi de değilse -1. */
	public static int percent(String id) {
		synchronized (queue) {
			int i = queue.indexOf(id);
			return (i < 0) ? -1 : (i == 0) ? percent : -2;
		}
	}

	public static boolean busy() {
		synchronized (queue) {
			return !queue.isEmpty();
		}
	}

	/** Son indirme yarım kaldıysa nedeni. */
	@Nullable
	public static String error(String id) {
		return id.equals(errorId) ? error : null;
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

	public static String about(int km) {
		for (int i = 0; i < SIZES.length; i++) if (SIZES[i] == km) return ABOUT[i];
		return "";
	}

	/** Bölgenin durum satırı. */
	public static String note(Area a) {
		int p = percent(a.id);
		if (p == -2) return "Sırada bekliyor";
		if (p >= 0) return "İniyor · %" + p;
		String e = error(a.id);
		if (e != null) return e;
		String s = a.km + " km çevresi · ";
		if (!a.done) return s + "yarım kaldı";
		return s + Math.max(1, Math.round(a.bytes / 1e6)) + " MB · " + new SimpleDateFormat("d MMMM", new Locale("tr")).format(new Date(a.at)) + (a.old() ? " · eskidi" : "");
	}

	// ---- indirme ----

	/** Yeni bölge; aynı yerdeki (5 km içinde) daha küçük ya da eşit bölgenin yerine geçer. @return kimliği, yer kalmadıysa null */
	@Nullable
	public static String add(Context ctx, String name, double lat, double lon, int km) {
		String id = null;
		List<Area> l = list(ctx);
		for (Area a : l) if ((a.km <= km) && (km(a.lat, a.lon, lat, lon) < 5)) id = a.id;
		if ((id == null) && (l.size() >= MAX_AREAS)) return null;
		if (id == null) id = Long.toString(System.currentTimeMillis(), 36);
		put(ctx, new Area(id, name, lat, lon, km, System.currentTimeMillis(), 0, false));
		resume(ctx, id);
		return id;
	}

	/** Yarım kalanı sürdürür, eskiyeni yeniler (bir haftadan yeni kareler yeniden inmez). */
	public static void resume(Context ctx, String id) {
		error = errorId = null;
		boolean first;
		synchronized (queue) {
			if (queue.contains(id)) return;
			first = queue.isEmpty();
			queue.add(id);
			if (first) percent = 0;
		}
		if (first) next(ctx.getApplicationContext());
		changed();
	}

	private static void next(Context ctx) {
		int me = ++seq;
		String id;
		synchronized (queue) {
			if (queue.isEmpty()) return;
			id = queue.get(0);
			percent = 0;
		}
		Thread t = new Thread(() -> {
			Area a = find(list(ctx), id);
			if (a != null) run(ctx, me, a);
			synchronized (queue) {
				if (me != seq) return; // durduruldu: sıradakini durduran başlattı
				queue.remove(id);
			}
			changed();
			next(ctx);
		}, "yolda-harita-bolge");
		t.setPriority(Thread.MIN_PRIORITY);
		t.setDaemon(true);
		t.start();
	}

	/** Bu bölgenin indirmesini durdurur; inen kısmı kalır. */
	public static void stop(Context ctx, String id) {
		boolean was;
		synchronized (queue) {
			was = queue.indexOf(id) == 0;
			queue.remove(id);
			if (was) seq++;
		}
		if (was) next(ctx.getApplicationContext());
		changed();
	}

	/** Bölge listeden ve telefondan silinir; başka bölgeyle ortak kareler kalır. */
	public static void delete(Context ctx, String id) {
		stop(ctx, id);
		synchronized (YoldaMapArea.class) {
			List<Area> l = list(ctx);
			l.removeIf(a -> a.id.equals(id));
			store(ctx, l);
		}
		Context c = ctx.getApplicationContext();
		Thread t = new Thread(() -> sweep(c), "yolda-harita-sil");
		t.setDaemon(true);
		t.start();
		changed();
	}

	/** Hiçbir bölgeye ait olmayan kareler silinir. */
	private static void sweep(Context ctx) {
		File root = root(ctx);
		File[] zs = root.listFiles();
		if (zs == null) return;
		for (File z : zs) {
			File[] xs = z.listFiles();
			if (xs != null) for (File x : xs) {
				Set<Long> keep = tiles(list(ctx)); // silerken yeni bölge eklenmiş olabilir
				File[] ys = x.listFiles();
				if (ys != null) for (File y : ys) if (!keep.contains(key(z, x, y))) y.delete();
				x.delete(); // boşsa
			}
			z.delete();
		}
		root.delete();
	}

	private static long key(File z, File x, File y) {
		try {
			String n = y.getName();
			return YoldaMapTiles.key(Integer.parseInt(z.getName()), Integer.parseInt(x.getName()), Integer.parseInt(n.substring(0, n.length() - 4)));
		} catch (RuntimeException ex) {
			return -1;
		}
	}

	private static List<Area> lastAreas = List.of();
	private static Set<Long> lastTiles = Set.of();

	/** Bölgelerin bütün kareleri. */
	static synchronized Set<Long> tiles(List<Area> l) {
		if (l.equals(lastAreas) && !l.isEmpty()) return lastTiles;
		Set<Long> s = new HashSet<>();
		for (Area a : l) s.addAll(tiles(a.lat, a.lon, a.km));
		lastAreas = l;
		return lastTiles = s;
	}

	/** Bir bölgenin kareleri: uzaktan yakına, ortadan dışarı; sınırı aşmaz. */
	static List<Long> tiles(double lat, double lon, int km) {
		List<Long> l = YoldaVector.around(lat, lon, km);
		return (l.size() > MAX_TILES) ? l.subList(0, MAX_TILES) : l;
	}

	private static void run(Context ctx, int me, Area a) {
		File root = root(ctx);
		List<Long> all = tiles(a.lat, a.lon, a.km);
		long now = System.currentTimeMillis();
		YoldaMapTiles.ready(ctx);
		root.mkdirs();
		AtomicInteger at = new AtomicInteger(), bad = new AtomicInteger(), row = new AtomicInteger(), got = new AtomicInteger();
		AtomicLong down = new AtomicLong();
		String[] err = new String[1];
		Runnable work = () -> {
			for (int i; (i = at.getAndIncrement()) < all.size(); ) {
				if ((me != seq) || (err[0] != null)) return;
				long k = all.get(i);
				int z = (int) ((k >>> 48) & 0xFF), x = (int) ((k >>> 24) & 0xFFFFFF), y = (int) (k & 0xFFFFFF);
				File f = file(root, z, x, y);
				if (!f.exists() || (now - f.lastModified() > FRESH)) try {
					if ((i % 50 == 0) && (root.getUsableSpace() < ROOM)) {
						err[0] = "Telefonda yer kalmadı, harita yarım";
						return;
					}
					if (down.get() > MAX_BYTES) return; // en dıştaki kareler ayrıntısız kalır
					byte[] d = YoldaMapTiles.download(z, x, y);
					YoldaMapTiles.save(f, d); // boş kare de yazılır (deniz): yeniden sorulmasın
					down.addAndGet(d.length);
					got.incrementAndGet();
					row.set(0);
					Thread.sleep(25);
				} catch (InterruptedException ex) {
					return;
				} catch (Exception ex) {
					bad.incrementAndGet();
					if (row.incrementAndGet() >= 8) { // bağlantı koptu
						err[0] = "İnternet kesildi · dokun, kaldığı yerden sürer";
						return;
					}
				}
				int p = Math.min(99, (i + 1) * 100 / all.size());
				if ((me == seq) && (p > percent)) {
					percent = p;
					changed();
				}
			}
		};
		Thread[] ts = new Thread[WORKERS - 1];
		for (int i = 0; i < ts.length; i++) {
			ts[i] = new Thread(work, "yolda-harita-bolge-" + (i + 2));
			ts[i].setPriority(Thread.MIN_PRIORITY);
			ts[i].setDaemon(true);
			ts[i].start();
		}
		work.run();
		try {
			for (Thread t : ts) t.join();
		} catch (InterruptedException ex) {
			return;
		}
		if (me != seq) return;
		if ((err[0] == null) && (bad.get() > 0)) err[0] = bad.get() + " parça inmedi · dokun, tamamlansın";
		long bytes = 0;
		for (long k : all) bytes += file(root, (int) ((k >>> 48) & 0xFF), (int) ((k >>> 24) & 0xFFFFFF), (int) (k & 0xFFFFFF)).length();
		if (find(list(ctx), a.id) != null) put(ctx, new Area(a.id, a.name, a.lat, a.lon, a.km, System.currentTimeMillis(), bytes, err[0] == null));
		error = err[0];
		errorId = (err[0] == null) ? null : a.id;
		YoldaLog.add("İndirilen harita: " + a.km + " km, " + got.get() + " yeni parça, " + (bytes >> 20) + " MB" + ((err[0] == null) ? "" : (" · " + err[0])));
	}
}
