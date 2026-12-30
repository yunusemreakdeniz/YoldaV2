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
 * Haritanın kareleri. Çizgi verisi (OpenFreeMap, OpenStreetMap'ten) iner, kareyi telefon kendisi çizer: her ekran
 * yoğunluğunda ve temada keskin. Veri alınamazsa OpenStreetMap'in hazır resimleri kullanılır. Görünenler bellekte,
 * gezilen yerler diskte 30 gün durur: aynı yol internetsiz de çizilir. Yalnız ekranda görünen kareler istenir.
 */
public final class YoldaMapTiles {
	/** En çok yer: görseller Java belleğinde değil, ama arka planda kapatılmamak için sınırlı. */
	private static final int MEM_MAX = 44 << 20, FLOW_MEM = 12 << 20;
	private static final int MEM = 20 << 20, SRC_MEM = (Runtime.getRuntime().maxMemory() >= (240L << 20)) ? (14 << 20) : (7 << 20);
	/** Trafik katmanının karesi (TomTom): diske yazılmaz, 4 dakikada bir tazelenir. */
	static final long FLOW = 1L << 56, FLOW_FRESH = 4 * 60_000L, FLOW_KEEP = 20 * 60_000L;
	@Nullable
	private static volatile Context app;
	/** Yalnız çizgi verisi istenir (yazılar ve binalar için), resmi çizilmez. */
	static final long SOURCE = 1L << 57;
	private static final int LOOK = 58;
	private static final long KEEP = 30L * 24 * 3600_000L, DISK = 160L << 20;
	static final int MAX_Z = 19;

	static final class Tile {
		final Bitmap bmp;
		final long at;
		/** Hazır resim (yedek kaynak): çizilirken temaya boyanır, yazısı içindedir. */
		final boolean raster;

		/** Az önce de görünüyordu: soluklaşmadan çizilir. */
		final boolean back;

		Tile(Bitmap b, long at, boolean raster, boolean back) {
			this.back = back;
			bmp = b;
			this.at = at;
			this.raster = raster;
		}
	}

	/** Karenin görünüşü: renkleri, piksel eni ve çizgi yoğunluğu (telefon, araç ve küçük harita ayrı ayrı). */
	static final class Look {
		final YoldaMapInk ink;
		final int px;
		final float d;
		private final String id;
		long key;

		Look(int accent, int deep, boolean day, int px, float d) {
			ink = new YoldaMapInk(accent, deep, day);
			this.px = px;
			this.d = d;
			id = accent + "/" + deep + "/" + day + "/" + px + "/" + d;
		}
	}

	private static final Look[] looks = new Look[32];
	private static int nextLook;

	/** Aynı görünüş aynı kareleri paylaşır. */
	static Look look(int accent, int deep, boolean day, int px, float d) {
		Look n = new Look(accent, deep, day, px, d);
		synchronized (looks) {
			for (Look l : looks) if ((l != null) && l.id.equals(n.id)) return l;
			int i = nextLook++ % looks.length;
			n.key = (long) i << LOOK;
			boolean reuse = looks[i] != null;
			looks[i] = n;
			if (reuse) cache.evictAll(); // sıra başa döndü: eski renkte kare kalmasın
		}
		return n;
	}

	private static final LruCache<Long, YoldaVector.Tile> sources = new LruCache<Long, YoldaVector.Tile>(SRC_MEM) {
		@Override
		protected int sizeOf(Long k, YoldaVector.Tile t) {
			return t.bytes + 256;
		}
	};
	private static final Object[] gates = new Object[16];

	static {
		for (int i = 0; i < gates.length; i++) gates[i] = new Object();
	}

	private static volatile int vectorFails;
	private static volatile long vectorOffUntil;
	@Nullable
	private static volatile String base;
	private static volatile long baseAt;

	/** Karenin çizgi verisi (bellekteyse). */
	@Nullable
	static YoldaVector.Tile source(int z, int x, int y) {
		return sources.get(key(z, x, y));
	}

	/** Çizgi verisi kullanılıyor mu (yoksa hazır resimler). */
	static boolean vector() {
		return SystemClock.elapsedRealtime() >= vectorOffUntil;
	}

	private static final LruCache<Long, Tile> cache = new LruCache<Long, Tile>(MEM) {
		@Override
		protected int sizeOf(Long k, Tile t) {
			return t.bmp.getAllocationByteCount();
		}
	};
	/** Trafik kareleri ayrı durur: haritanın karelerini bellekten atmasın. */
	private static final LruCache<Long, Tile> flows = new LruCache<Long, Tile>(FLOW_MEM) {
		@Override
		protected int sizeOf(Long k, Tile t) {
			return t.bmp.getAllocationByteCount();
		}
	};
	/** Yakında çizilmiş kareler: bellekten düşüp geri gelen kare soluklaşarak (parlayarak) açılmaz. */
	private static final LruCache<Long, Boolean> known = new LruCache<>(600);

	/**
	 * Ekrandaki karelerin tümü belleğe sığmalı: sığmazsa her gelen kare görünen bir başkasını atıyor, o da yeniden çizilip
	 * soluklaşarak geliyordu; harita dururken bile durmadan parlıyordu (kullanıcı 28 Ara; yüksek çözünürlüklü telefon).
	 * Yer {@code bytes} kadar büyür. @return kullanılabilecek yer; ekranınki bunu aşıyorsa fazlası istenmez.
	 */
	static int room(int bytes) {
		int want = Math.max(MEM, Math.min(MEM_MAX, bytes / 4 * 5));
		if (want > cache.maxSize()) cache.resize(want);
		return cache.maxSize();
	}

	/** {@link #room} gibi, çizgi verisi için. */
	static int sourceRoom(int bytes) {
		int want = Math.max(SRC_MEM, Math.min(SRC_MEM * 2, bytes / 4 * 5));
		if (want > sources.maxSize()) sources.resize(want);
		return sources.maxSize();
	}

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
		if (flowForTest != null) return !flowDown;
		return YoldaTomTom.tileKey(ctx) != null; // izin, istek sınırı ve bekleme orada (yeni anahtar girilince hemen açılır)
	}

	/** Test: TomTom yerine bu kare; {@link #flowDown}: sunucu şu an yanıt vermiyor. */
	@androidx.annotation.VisibleForTesting
	@Nullable
	public static volatile Bitmap flowForTest;
	@androidx.annotation.VisibleForTesting
	public static volatile boolean flowDown;
	/** Açılıştan beri belleğe konan kare: harita dururken artmamalı (testler bakar). */
	private static volatile int made;

	@androidx.annotation.VisibleForTesting
	public static int madeForTest() {
		return made;
	}

	@Nullable
	static Tile get(long k) {
		return (((k & FLOW) != 0) ? flows : cache).get(k);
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
		if (listeners.isEmpty()) {
			cache.resize(MEM);
			cache.trimToSize(MEM / 5);
			flows.trimToSize(FLOW_MEM / 4);
			sources.resize(SRC_MEM);
			sources.trimToSize(SRC_MEM / 4);
		}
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
			Tile b = null;
			boolean ok = false;
			try {
				int z = (int) ((k >>> 48) & 0xFF), x = (int) ((k >>> 24) & 0xFFFFFF), y = (int) (k & 0xFFFFFF);
				if ((k & SOURCE) != 0) ok = fetchSource(z, x, y) != null;
				else if ((k & FLOW) != 0) b = tile(loadFlow(z, x, y), true);
				else b = load(looks[(int) (k >>> LOOK) & 31], z, x, y);
				ok |= b != null;
				if ((b != null) && ((k & FLOW) == 0) && (known.put(k, Boolean.TRUE) != null)) b = new Tile(b.bmp, b.at, b.raster, true);
			} catch (Throwable ex) {
				if (!logged) YoldaLog.add("Harita karesi alınamadı: " + ex.getClass().getSimpleName());
				logged = true;
			}
			if (ok) {
				failed.remove(k);
				if (b != null) {
					(((k & FLOW) != 0) ? flows : cache).put(k, b);
					made++;
				}
			} else failed.put(k, SystemClock.elapsedRealtime());
			synchronized (lock) {
				busy.remove(k);
			}
			if (ok) for (Runnable r : listeners) r.run();
		}
		prune();
	}

	/** Trafiğin akışı (yeşil, turuncu, kırmızı yollar; zemini saydam). Adres anahtarı taşır: günlüğe yazılmaz. */
	@Nullable
	private static Bitmap loadFlow(int z, int x, int y) throws Exception {
		Context c = app;
		if (flowForTest != null) return flowDown ? null : flowForTest.copy(Bitmap.Config.ARGB_8888, false);
		String key = (c == null) ? null : YoldaTomTom.tileKey(c);
		if (key == null) return null;
		int[] code = new int[1];
		byte[] d = fetch("https://api.tomtom.com/traffic/map/4/tile/flow/relative0/" + z + "/" + x + "/" + y + ".png?key="
				+ java.net.URLEncoder.encode(key, "UTF-8"), code);
		YoldaTomTom.onCode(YoldaTomTom.FLOW, code[0], null);
		if (d != null) return BitmapFactory.decodeByteArray(d, 0, d.length);
		return null;
	}

	@Nullable
	private static Tile tile(@Nullable Bitmap b, boolean raster) {
		return (b == null) ? null : new Tile(b, SystemClock.uptimeMillis(), raster, false);
	}

	/** Kareyi çizgi verisinden çizer; veri gelmiyorsa hazır resmini alır. */
	@Nullable
	private static Tile load(@Nullable Look l, int z, int x, int y) throws Exception {
		if (l == null) return null;
		if (vector()) {
			int up = Math.max(0, z - YoldaVector.MAX_Z);
			try {
				YoldaVector.Tile t = fetchSource(z - up, x >> up, y >> up);
				if (t != null) return tile(paint(l, t, z, x, y), false);
			} catch (OutOfMemoryError ex) {
				sources.evictAll();
				YoldaLog.add("Harita karesi için bellek yetmedi");
				return null;
			}
			if (vector()) return null; // birazdan yeniden denenir
		}
		return tile(loadRaster(z, x, y), true);
	}

	/** Çizgi verisi: bellekten, diskten, sunucudan. Alınamazsa null; üst üste alınamazsa bir süre hazır resme geçilir. */
	@Nullable
	private static YoldaVector.Tile fetchSource(int z, int x, int y) {
		long k = key(z, x, y);
		YoldaVector.Tile t = sources.get(k);
		if (t != null) return t;
		synchronized (gates[(int) ((x * 31L + y) & 15)]) { // aynı veriyi iki iş parçacığı indirmesin
			if ((t = sources.get(k)) != null) return t;
			File f = new File(dir, "v" + z + "/" + x + "/" + y + ".pbf");
			boolean has = f.length() > 0;
			try {
				if (has && (System.currentTimeMillis() - f.lastModified() < KEEP)) t = parse(java.nio.file.Files.readAllBytes(f.toPath()));
			} catch (Exception ignore) { // yarım kalmış dosya: yenisi iner
				has = false;
			}
			if ((t == null) && (app != null)) try { // kullanıcının indirdiği çevre haritası
				File a = YoldaMapArea.file(YoldaMapArea.root(app), z, x, y);
				if (a.exists() && (System.currentTimeMillis() - a.lastModified() < 4 * KEEP)) t = parse(java.nio.file.Files.readAllBytes(a.toPath()));
			} catch (Exception ignore) {
			}
			if (t == null) try {
				byte[] d = download(z, x, y);
				t = parse(d);
				if (d.length > 0) save(f, d);
				vectorFails = 0;
			} catch (Exception ex) {
				File a = (app == null) ? null : YoldaMapArea.file(YoldaMapArea.root(app), z, x, y);
				if (has || ((a != null) && a.exists())) try { // internet yok: eskimiş veri de iş görür
					t = parse(java.nio.file.Files.readAllBytes((has ? f : a).toPath()));
				} catch (Exception ignore) {
				}
				if ((t == null) && (++vectorFails >= 6)) {
					vectorFails = 0;
					if (online()) vectorOffUntil = SystemClock.elapsedRealtime() + 5 * 60_000L;
					if (!vector()) YoldaLog.add("Harita verisi alınamadı, hazır karelere geçildi: " + ex.getClass().getSimpleName() + " " + ex.getMessage());
				}
			}
			if (t != null) sources.put(k, t);
			return t;
		}
	}

	/** İnternet var ama harita verisi mi gelmiyor: yalnız o zaman hazır karelere geçilir (internetsizken inmiş veri çizilir). */
	private static boolean online() {
		try {
			return fetch("https://tile.openstreetmap.org/2/2/1.png", new int[1]) != null;
		} catch (Exception ex) {
			return false;
		}
	}

	private static YoldaVector.Tile parse(byte[] d) throws java.io.IOException {
		if ((d.length > 2) && (d[0] == 0x1f) && ((d[1] & 0xFF) == 0x8b)) {
			try (InputStream in = new java.util.zip.GZIPInputStream(new java.io.ByteArrayInputStream(d), 16_384)) {
				d = all(in);
			}
		}
		return YoldaVector.parse(d);
	}

	/** Karenin sıkıştırılmış baytları. Verinin adresi haftada bir değişir: üç günde bir ve kare bulunamayınca yeniden sorulur. */
	static byte[] download(int z, int x, int y) throws Exception {
		int[] code = new int[1];
		for (int i = 0; ; i++) {
			String b = base(i > 0);
			byte[] d = fetch(b.replace("{z}", "" + z).replace("{x}", "" + x).replace("{y}", "" + y), code, true);
			if (d != null) return d;
			if (code[0] == 204) return new byte[0];
			if ((i > 0) || ((code[0] != 404) && (code[0] != 410))) throw new java.io.IOException("HTTP " + code[0]);
		}
	}

	private static synchronized String base(boolean again) throws Exception {
		File f = new File(dir, "adres.txt");
		String b = base;
		long now = System.currentTimeMillis();
		if ((b == null) && (f.length() > 0)) {
			b = new String(java.nio.file.Files.readAllBytes(f.toPath()), java.nio.charset.StandardCharsets.UTF_8);
			baseAt = f.lastModified();
		}
		boolean old = (b == null) || (now - baseAt > (again ? 60_000L : 3 * 24 * 3600_000L));
		if (old) try {
			byte[] d = fetch("https://tiles.openfreemap.org/planet", new int[1]);
			if (d == null) throw new java.io.IOException("harita adresi alınamadı");
			String n = new org.json.JSONObject(new String(d, java.nio.charset.StandardCharsets.UTF_8)).getJSONArray("tiles").getString(0);
			if (!n.startsWith("https://")) throw new java.io.IOException("harita adresi geçersiz");
			b = n;
			save(f, n.getBytes(java.nio.charset.StandardCharsets.UTF_8));
		} catch (Exception ex) {
			if (b == null) throw ex;
		}
		if (old) baseAt = now; // sorulamadıysa da hemen yineleme
		return base = b;
	}

	static void save(File f, byte[] d) {
		File p = f.getParentFile(), tmp = new File(f.getPath() + "." + Thread.currentThread().getId());
		if ((p == null) || !(p.isDirectory() || p.mkdirs() || p.isDirectory())) return;
		try (FileOutputStream o = new FileOutputStream(tmp)) {
			o.write(d);
		} catch (java.io.IOException ignore) { // yer yok: harita yine de çizilir
			tmp.delete();
			return;
		}
		if (!tmp.renameTo(f)) tmp.delete();
	}

	/** Kareyi çizer (iş parçacığında, yazılımla). */
	private static Bitmap paint(Look l, YoldaVector.Tile t, int z, int x, int y) {
		int up = Math.max(0, z - YoldaVector.MAX_Z), side = YoldaVector.EXT >> up, bx = (x & ((1 << up) - 1)) * side, by = (y & ((1 << up) - 1)) * side;
		Bitmap b = Bitmap.createBitmap(l.px, l.px, Bitmap.Config.RGB_565);
		b.setHasAlpha(false);
		android.graphics.Canvas c = new android.graphics.Canvas(b);
		c.drawColor(l.ink.land);
		float unit = l.px / (float) side;
		c.scale(unit, unit);
		c.translate(-bx, -by);
		double lat = Math.atan(Math.sinh(Math.PI * (1 - 2 * (y + .5) / (1L << z)))), meter = l.px * (double) (1L << z) / (40_075_016d * Math.cos(lat));
		int pad = Math.round(30 * l.d / unit);
		l.ink.draw(new Pen(c, unit), t, z, meter, l.d, unit, new int[]{bx - pad, by - pad, bx + side + pad, by + side + pad});
		return b;
	}

	/** Çizim sırasını kâğıda döken kalem. */
	private static final class Pen implements YoldaMapInk.Pen {
		private final android.graphics.Canvas c;
		private final float unit;
		private final android.graphics.Path p = new android.graphics.Path();
		private final android.graphics.Paint fill = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG),
				line = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);

		Pen(android.graphics.Canvas c, float unit) {
			this.c = c;
			this.unit = unit;
			line.setStyle(android.graphics.Paint.Style.STROKE);
			line.setStrokeJoin(android.graphics.Paint.Join.ROUND);
			p.setFillType(android.graphics.Path.FillType.EVEN_ODD);
		}

		/** Bir pikselden yakın noktalar atlanır. */
		private void path(YoldaVector.Shape s, boolean close) {
			p.rewind();
			p.setFillType(android.graphics.Path.FillType.EVEN_ODD);
			float skip = .6f / unit;
			int from = 0, parts = (s.ends == null) ? 1 : s.ends.length;
			for (int r = 0; r < parts; r++) {
				int to = (s.ends == null) ? (s.pts.length / 2) : s.ends[r];
				float lx = 0, ly = 0;
				for (int i = from; i < to; i++) {
					float x = s.pts[i * 2], y = s.pts[i * 2 + 1];
					if (i == from) p.moveTo(x, y);
					else if ((i < to - 1) && (Math.abs(x - lx) + Math.abs(y - ly) < skip)) continue;
					else p.lineTo(x, y);
					lx = x;
					ly = y;
				}
				if (close) p.close();
				from = to;
			}
		}

		@Override
		public void fill(YoldaVector.Shape s, int color) {
			if ((s.x1 - s.x0 + s.y1 - s.y0) * unit < 1.2f) return;
			path(s, true);
			fill.setColor(color);
			c.drawPath(p, fill);
		}

		@Override
		public void line(YoldaVector.Shape s, int color, float w, float dash, boolean round) {
			path(s, false);
			line.setColor(color);
			line.setStrokeWidth(w / unit);
			line.setStrokeCap(round ? android.graphics.Paint.Cap.ROUND : android.graphics.Paint.Cap.BUTT);
			line.setPathEffect((dash > 0) ? new android.graphics.DashPathEffect(new float[]{dash * w / unit, dash * w / unit}, 0) : null);
			c.drawPath(p, line);
		}

		@Override
		public void arrow(double x, double y, double dx, double dy, float longPx, float widePx, int color) {
			float h = longPx / unit / 2, w = widePx / unit / 2, tx = (float) (x + dx * h), ty = (float) (y + dy * h), ux = (float) dx, uy = (float) dy;
			p.rewind();
			p.moveTo((float) (x - dx * h), (float) (y - dy * h));
			p.lineTo(tx, ty);
			p.moveTo(tx - (ux + uy) * w, ty - (uy - ux) * w);
			p.lineTo(tx, ty);
			p.lineTo(tx - (ux - uy) * w, ty - (uy + ux) * w);
			line.setColor(color);
			line.setStrokeWidth(Math.max(1.5f, longPx * .15f) / unit);
			line.setStrokeCap(android.graphics.Paint.Cap.ROUND);
			line.setPathEffect(null);
			c.drawPath(p, line);
		}
	}

	@Nullable
	private static Bitmap loadRaster(int z, int x, int y) throws Exception {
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
		return fetch(url, code, false);
	}

	/** {@code raw}: sıkıştırılmış yanıt açılmadan gelir (diske öyle yazılır). */
	@Nullable
	private static byte[] fetch(String url, int[] code, boolean raw) throws Exception {
		HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
		c.setConnectTimeout(8000);
		c.setReadTimeout(10_000);
		c.setRequestProperty("User-Agent", YoldaInfo.APP_UA);
		if (raw) c.setRequestProperty("Accept-Encoding", "gzip");
		try {
			if ((code[0] = c.getResponseCode()) != 200) return null;
			try (InputStream in = c.getInputStream()) {
				return all(in);
			}
		} finally {
			c.disconnect();
		}
	}

	private static byte[] all(InputStream in) throws java.io.IOException {
		ByteArrayOutputStream out = new ByteArrayOutputStream(65_536);
		byte[] b = new byte[16_384];
		for (int n; (n = in.read(b)) > 0; ) out.write(b, 0, n);
		return out.toByteArray();
	}

	/** Kareler ekranda harita yokken inecek: klasör ve bağlam hazır olsun. */
	static void ready(Context ctx) {
		synchronized (lock) {
			if (app == null) app = ctx.getApplicationContext();
			if (dir == null) dir = new File(ctx.getApplicationContext().getCacheDir(), "harita");
		}
	}

	private static volatile int keepSeq;

	/** Yolun verisini arka planda diske indirir; yeni yol gelince eskisi bırakılır. Kotalı ağda daha azı iner. */
	static void keep(Context ctx, double[] pts, int[] cum) {
		// OpenFreeMap'in koşulu: indirme başına en çok 50 MB ve 3000 kare (bkz. YoldaMapArea)
		int me = ++keepSeq;
		Context a = ctx.getApplicationContext();
		android.net.ConnectivityManager cm = a.getSystemService(android.net.ConnectivityManager.class);
		boolean metered = (cm == null) || cm.isActiveNetworkMetered();
		Thread t = new Thread(() -> {
			synchronized (lock) {
				if (app == null) app = a;
				if (dir == null) dir = new File(a.getCacheDir(), "harita");
			}
			int got = 0, bad = 0;
			long bytes = 0, max = metered ? (12L << 20) : YoldaMapArea.MAX_BYTES;
			for (long k : YoldaVector.along(pts, cum, metered ? 40_000 : 200_000)) {
				if ((me != keepSeq) || (bad > 5) || (bytes > max) || (got >= YoldaMapArea.MAX_TILES)) break;
				int z = (int) ((k >>> 48) & 0xFF), x = (int) ((k >>> 24) & 0xFFFFFF), y = (int) (k & 0xFFFFFF);
				File f = new File(dir, "v" + z + "/" + x + "/" + y + ".pbf");
				if ((f.length() > 0) && (System.currentTimeMillis() - f.lastModified() < KEEP)) continue;
				try {
					byte[] d = download(z, x, y);
					if (d.length > 0) save(f, d);
					bytes += d.length;
					got++;
					Thread.sleep(40);
				} catch (InterruptedException ex) {
					return;
				} catch (Exception ex) {
					bad++;
				}
			}
			if (got > 0) YoldaLog.add("Yolun haritası indi: " + got + " parça, " + (bytes >> 10) + " KB");
		}, "yolda-harita-yol");
		t.setPriority(Thread.MIN_PRIORITY);
		t.setDaemon(true);
		t.start();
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
