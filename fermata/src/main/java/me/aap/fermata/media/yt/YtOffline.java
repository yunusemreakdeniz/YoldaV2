package me.aap.fermata.media.yt;

import android.content.Context;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import me.aap.utils.app.App;
import me.aap.utils.log.Log;

/**
 * İndirilen şarkılar: internet yokken de çalar. Yolda'nın çaldığı dosyalar uygulamanın kendi alanında durur; bir
 * kopyası telefonun Müzik/Yolda klasörüne de konur ({@link YtPhoneCopy}). Aynı anda tek şarkı iner, öbürleri sırada bekler.
 * Liste ana iş parçacığından okunur; indirme arkada yürür, haberler ana iş parçacığında verilir.
 */
public final class YtOffline {
	/** İnen şarkı. */
	public record Entry(YtMusic.Track track, String file, long size) {
	}

	public interface Listener {
		/** @param list true: şarkı eklendi / silindi / kuyruğa girdi; false: yalnız ilerleme değişti. */
		void offlineChanged(@NonNull String id, boolean list);
	}

	private static final String INDEX = "liste.json";
	private static final int CHUNK = 1024 * 1024;
	/** Cihazda en az bu kadar boş yer kalmalı. */
	private static final long KEEP_FREE = 200L * 1024 * 1024;

	private static final Map<String, Entry> entries = new LinkedHashMap<>(); // kilit: entries
	private static final Map<String, String> images = new ConcurrentHashMap<>(); // kapak adresi -> inen dosya
	private static final Map<String, Job> jobs = new LinkedHashMap<>(); // kilit: jobs
	private static final List<Listener> listeners = new CopyOnWriteArrayList<>();
	private static volatile boolean loaded;
	private static ExecutorService worker;

	private static final class Job {
		final YtMusic.Track track;
		volatile int percent;
		volatile boolean canceled;

		Job(YtMusic.Track track) {
			this.track = track;
		}
	}

	private YtOffline() {
	}

	// ---- okuma ----

	private static File dir() {
		File d = new File(App.get().getFilesDir(), "muzik");
		if (!d.isDirectory() && !d.mkdirs()) Log.w("Müzik klasörü açılamadı: ", d);
		return d;
	}

	private static void load() {
		if (loaded) return;
		synchronized (entries) {
			if (loaded) return;
			File d = dir();
			try {
				File idx = new File(d, INDEX);
				if (idx.isFile()) {
					JSONArray a = new JSONArray(new String(Files.readAllBytes(idx.toPath()), StandardCharsets.UTF_8));
					for (int i = 0; i < a.length(); i++) {
						Entry e = parse(a.getJSONObject(i));
						// dosyası olmayan kayıt listede durmasın
						if ((e != null) && new File(d, e.file()).isFile()) put(e);
					}
				}
			} catch (Exception ex) {
				Log.e(ex, "İndirilen şarkı listesi okunamadı");
			}
			File[] half = d.listFiles((x, n) -> n.endsWith(".part"));
			if (half != null) for (File f : half) f.delete(); // yarım kalanlar
			loaded = true;
		}
	}

	private static void put(Entry e) {
		entries.put(e.track().id(), e);
		File c = coverFile(e.track().id());
		if ((e.track().thumb() != null) && c.isFile()) {
			String l = Uri.fromFile(c).toString();
			images.put(e.track().thumb(), l);
			images.put(big(e.track().thumb()), l);
		}
	}

	private static String big(String thumb) {
		String b = me.aap.fermata.ui.fragment.MusicFragment.bigThumb(thumb);
		return (b != null) ? b : thumb;
	}

	private static File coverFile(String id) {
		return new File(dir(), safe(id) + ".jpg");
	}

	/** Dosya adı: kimlikte klasör ayıracı vb. olamaz. */
	@VisibleForTesting
	static String safe(String id) {
		String s = id.replaceAll("[^A-Za-z0-9_-]", "_");
		return (s.length() > 64) ? s.substring(s.length() - 64) : s;
	}

	public static boolean has(@Nullable YtMusic.Track t) {
		if (t == null) return false;
		load();
		synchronized (entries) {
			return entries.containsKey(t.id());
		}
	}

	/** İnen dosyadan çalınacak akış; şarkı inmemişse null. */
	@Nullable
	static YtMusic.Stream stream(YtMusic.Track t) {
		load();
		Entry e;
		synchronized (entries) {
			e = entries.get(t.id());
		}
		if (e == null) return null;
		File f = new File(dir(), e.file());
		if (!f.isFile()) return null;
		return new YtMusic.Stream(Uri.fromFile(f).toString(), null, e.track().durationSec(), e.track().thumb());
	}

	/** Kapak adresinin inen kopyası (internet yokken de görünsün); yoksa null. */
	@Nullable
	public static String localImage(@Nullable String uri) {
		if ((uri == null) || !uri.startsWith("http")) return null;
		load();
		return images.get(uri);
	}

	/** İnen şarkılar, en yeni başta. */
	public static List<YtMusic.Track> list() {
		load();
		List<YtMusic.Track> l = new ArrayList<>();
		synchronized (entries) {
			for (Entry e : entries.values()) l.add(0, e.track());
		}
		return l;
	}

	/** İnmekte olan ve sırada bekleyen şarkılar. */
	public static List<YtMusic.Track> pending() {
		List<YtMusic.Track> l = new ArrayList<>();
		synchronized (jobs) {
			for (Job j : jobs.values()) l.add(j.track);
		}
		return l;
	}

	public static long totalBytes() {
		load();
		long n = 0;
		synchronized (entries) {
			for (Entry e : entries.values()) n += e.size();
		}
		return n;
	}

	/** İnerken yüzde (0-100); inmiyorsa -1. */
	public static int progress(@Nullable YtMusic.Track t) {
		if (t == null) return -1;
		synchronized (jobs) {
			Job j = jobs.get(t.id());
			return (j == null) ? -1 : j.percent;
		}
	}

	public static void addListener(Listener l) {
		if (!listeners.contains(l)) listeners.add(l);
	}

	public static void removeListener(Listener l) {
		listeners.remove(l);
	}

	private static void fire(String id, boolean list) {
		new Handler(Looper.getMainLooper()).post(() -> {
			for (Listener l : listeners) l.offlineChanged(id, list);
		});
	}

	// ---- indirme ----

	/** Sonuç: ana iş parçacığında; hata yoksa null. */
	public interface Done {
		void done(@NonNull YtMusic.Track t, @Nullable Throwable err);
	}

	/** Şarkıyı indirir (zaten inmiş ya da iniyorsa bir şey yapmaz). */
	public static void download(YtMusic.Track t, @Nullable Done done) {
		start(t, null, done);
	}

	/** @param from verilirse akış aranmaz, bu adresten iner (testler). */
	@VisibleForTesting
	public static void start(YtMusic.Track t, @Nullable YtMusic.Stream from, @Nullable Done done) {
		if (has(t)) return;
		Job j = new Job(t);
		synchronized (jobs) {
			if (jobs.containsKey(t.id())) return;
			jobs.put(t.id(), j);
		}
		fire(t.id(), true);
		worker().submit(() -> {
			Throwable err = null;
			try {
				if (!j.canceled) run(j, from);
			} catch (Throwable ex) {
				err = ex;
				if (!j.canceled) Log.e(ex, "Şarkı indirilemedi: ", t.title());
			}
			synchronized (jobs) {
				jobs.remove(t.id(), j);
			}
			fire(t.id(), true);
			Throwable res = err;
			if ((done != null) && !j.canceled) new Handler(Looper.getMainLooper()).post(() -> done.done(t, res));
		});
	}

	private static ExecutorService worker() {
		synchronized (jobs) {
			if (worker == null) worker = Executors.newSingleThreadExecutor(r -> {
				Thread th = new Thread(r, "yolda-indir");
				th.setPriority(Thread.MIN_PRIORITY); // müzik ve ekran takılmasın
				return th;
			});
			return worker;
		}
	}

	/** Daha önce inmiş şarkıların telefondaki kopyası eksikse tamamlar (arkada, sırayla). */
	public static void copyMissing() {
		if (!YtPhoneCopy.enabled() || !YtPhoneCopy.allowed()) return;
		List<Entry> l = new ArrayList<>();
		load();
		synchronized (entries) {
			for (Entry e : entries.values()) if (!YtPhoneCopy.has(e.track().id())) l.add(e);
		}
		if (l.isEmpty()) return;
		worker().submit(() -> {
			for (Entry e : l) {
				if (dir().getUsableSpace() < KEEP_FREE + e.size()) return;
				if (has(e.track())) YtPhoneCopy.copy(e.track(), new File(dir(), e.file()));
			}
			fire("", true);
		});
	}

	public static void cancel(YtMusic.Track t) {
		synchronized (jobs) {
			Job j = jobs.remove(t.id());
			if (j != null) j.canceled = true;
		}
		fire(t.id(), true);
	}

	private static void run(Job j, @Nullable YtMusic.Stream from) throws Exception {
		YtMusic.Track t = j.track;
		File d = dir();
		if (d.getUsableSpace() < KEEP_FREE) throw new IOException("Cihazda yer kalmadı");
		YtMusic.Stream s = (from != null) ? from : resolve(t);
		File part = new File(d, safe(t.id()) + ".part");
		try {
			try {
				fetch(j, s, part);
			} catch (IOException once) { // adresin süresi dolmuş olabilir: bir kez yeni adresle
				if (j.canceled || (from != null)) throw once;
				Log.w("İndirme koptu, yeni adresle bir kez daha: ", once);
				YtMusic.forget(t);
				fetch(j, s = resolve(t), part);
			}
			if (j.canceled) return;
			String thumb = (t.thumb() != null) ? t.thumb() : s.thumb();
			if (thumb != null) saveCover(big(thumb), coverFile(t.id()));
			File f = new File(d, safe(t.id()) + ".ses");
			if (!part.renameTo(f)) throw new IOException("Dosya kaydedilemedi");
			long dur = (s.durationSec() > 0) ? s.durationSec() : t.durationSec();
			Entry e = new Entry(new YtMusic.Track(t.url(), t.title(), t.artist(), thumb, dur), f.getName(), f.length());
			load();
			synchronized (entries) {
				if (j.canceled) {
					f.delete();
					return;
				}
				put(e);
				save();
			}
			YtPhoneCopy.copy(e.track(), f);
			if (j.canceled) YtPhoneCopy.delete(t.id());
		} finally {
			part.delete();
		}
	}

	private static YtMusic.Stream resolve(YtMusic.Track t) throws Exception {
		java.util.concurrent.atomic.AtomicReference<Throwable> err = new java.util.concurrent.atomic.AtomicReference<>();
		java.util.concurrent.atomic.AtomicReference<YtMusic.Stream> res = new java.util.concurrent.atomic.AtomicReference<>();
		java.util.concurrent.CountDownLatch l = new java.util.concurrent.CountDownLatch(1);
		YtMusic.resolve(t).onCompletion((s, ex) -> {
			res.set(s);
			err.set(ex);
			l.countDown();
		});
		if (!l.await(90, java.util.concurrent.TimeUnit.SECONDS)) throw new IOException("YouTube yanıt vermedi");
		if (err.get() instanceof Exception ex) throw ex;
		if (res.get() == null) throw new IOException("Ses akışı bulunamadı", err.get());
		return res.get();
	}

	/** Parça parça iner (YouTube tek seferde istenen dosyayı yavaşlatıyor); kopan parça kaldığı yerden sürer. */
	private static void fetch(Job j, YtMusic.Stream s, File part) throws IOException {
		long total = -1, at = 0;
		int fails = 0;
		try (RandomAccessFile out = new RandomAccessFile(part, "rw")) {
			out.setLength(0);
			while (((total < 0) || (at < total)) && !j.canceled) {
				long before = at;
				HttpURLConnection c = (HttpURLConnection) new URL(s.url()).openConnection();
				try {
					c.setConnectTimeout(15000);
					c.setReadTimeout(20000);
					if (s.userAgent() != null) c.setRequestProperty("User-Agent", s.userAgent());
					c.setRequestProperty("Accept-Encoding", "identity");
					c.setRequestProperty("Range", "bytes=" + at + "-" + (at + CHUNK - 1));
					int code = c.getResponseCode();
					if (code == 206) {
						long tl = totalOf(c.getHeaderField("Content-Range"));
						if (tl > 0) total = tl;
					} else if (code == 200) { // sunucu parça desteklemiyor: baştan, tek seferde
						at = 0;
						out.seek(0);
						total = c.getContentLengthLong();
					} else if ((code == 416) && (at > 0) && (total < 0)) {
						break; // boyunu söylemeyen sunucuda dosya bitti
					} else {
						throw new IOException("Sunucu yanıtı " + code);
					}
					try (InputStream in = c.getInputStream()) {
						byte[] buf = new byte[32 * 1024];
						for (int n; !j.canceled && ((n = in.read(buf)) > 0); ) {
							out.write(buf, 0, n);
							at += n;
							report(j, at, total);
						}
					}
					if ((total < 0) && (code == 200)) break;
					if ((total < 0) && (at - before < CHUNK)) break;
					if ((at == before) && !j.canceled) throw new IOException("Veri gelmedi");
					fails = 0;
				} catch (IOException ex) {
					if (j.canceled) return;
					if (at > before) fails = 0;
					if (++fails > 3) throw ex;
					try {
						Thread.sleep(1000L * fails);
					} catch (InterruptedException ie) {
						throw new IOException(ie);
					}
				} finally {
					c.disconnect();
				}
			}
			if (!j.canceled && (at < 1024)) throw new IOException("Dosya boş geldi");
		}
	}

	/** "bytes 0-99/1234" -> 1234; bilinmiyorsa -1. */
	@VisibleForTesting
	static long totalOf(@Nullable String contentRange) {
		if (contentRange == null) return -1;
		int i = contentRange.lastIndexOf('/');
		if (i < 0) return -1;
		try {
			return Long.parseLong(contentRange.substring(i + 1).trim());
		} catch (NumberFormatException ex) {
			return -1;
		}
	}

	private static void report(Job j, long at, long total) {
		int p = (total > 0) ? (int) Math.min(99, at * 100 / total) : 0;
		if (p == j.percent) return;
		j.percent = p;
		fire(j.track.id(), false);
	}

	/** Kapak inmese de şarkı iner. */
	private static void saveCover(String url, File f) {
		HttpURLConnection c = null;
		try {
			c = (HttpURLConnection) new URL(url).openConnection();
			c.setConnectTimeout(8000);
			c.setReadTimeout(10000);
			if (c.getResponseCode() != 200) return;
			try (InputStream in = c.getInputStream(); FileOutputStream out = new FileOutputStream(f)) {
				byte[] buf = new byte[16 * 1024];
				for (int n; (n = in.read(buf)) > 0; ) out.write(buf, 0, n);
			}
		} catch (Exception ex) {
			Log.w("Kapak indirilemedi: ", ex);
			f.delete();
		} finally {
			if (c != null) c.disconnect();
		}
	}

	// ---- silme, kayıt ----

	public static void delete(YtMusic.Track t) {
		load();
		synchronized (entries) {
			Entry e = entries.remove(t.id());
			if (e == null) return;
			images.values().removeIf(Uri.fromFile(coverFile(t.id())).toString()::equals);
			save();
			new File(dir(), e.file()).delete();
			coverFile(t.id()).delete();
		}
		fire(t.id(), true);
	}

	/** Önce yan dosyaya yazılır: yarıda kesilirse eski liste kalır. */
	private static void save() {
		JSONArray a = new JSONArray();
		for (Entry e : entries.values()) a.put(json(e));
		File tmp = new File(dir(), INDEX + ".yeni");
		try {
			Files.write(tmp.toPath(), a.toString().getBytes(StandardCharsets.UTF_8));
			if (!tmp.renameTo(new File(dir(), INDEX))) Log.w("İndirilen şarkı listesi kaydedilemedi");
		} catch (IOException ex) {
			Log.e(ex, "İndirilen şarkı listesi yazılamadı");
		}
	}

	private static JSONObject json(Entry e) {
		JSONObject o = new JSONObject();
		try {
			o.put("u", e.track().url());
			o.put("t", e.track().title());
			if (e.track().artist() != null) o.put("a", e.track().artist());
			if (e.track().thumb() != null) o.put("i", e.track().thumb());
			o.put("d", e.track().durationSec());
			o.put("f", e.file());
			o.put("s", e.size());
		} catch (Exception ignore) {
		}
		return o;
	}

	@Nullable
	private static Entry parse(JSONObject o) {
		String u = o.optString("u"), f = o.optString("f");
		if (u.isEmpty() || f.isEmpty() || f.contains("/")) return null;
		return new Entry(new YtMusic.Track(u, o.optString("t"), o.has("a") ? o.optString("a") : null,
				o.has("i") ? o.optString("i") : null, o.optLong("d")), f, o.optLong("s"));
	}

	/** "186 MB" */
	public static String sizeText(long bytes) {
		long mb = Math.round(bytes / 1048576d);
		return (mb < 1) ? "1 MB'tan az" : (mb < 1000) ? (mb + " MB")
				: String.format(new java.util.Locale("tr"), "%.1f GB", bytes / 1073741824d);
	}
}
