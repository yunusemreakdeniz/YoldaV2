package me.aap.fermata.media.yt;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.schabi.newpipe.extractor.Image;
import org.schabi.newpipe.extractor.InfoItem;
import org.schabi.newpipe.extractor.MediaFormat;
import org.schabi.newpipe.extractor.NewPipe;
import org.schabi.newpipe.extractor.ServiceList;
import org.schabi.newpipe.extractor.localization.ContentCountry;
import org.schabi.newpipe.extractor.localization.Localization;
import org.schabi.newpipe.extractor.search.SearchExtractor;
import org.schabi.newpipe.extractor.services.youtube.YoutubeParsingHelper;
import org.schabi.newpipe.extractor.services.youtube.linkHandler.YoutubeSearchQueryHandlerFactory;
import org.schabi.newpipe.extractor.stream.AudioStream;
import org.schabi.newpipe.extractor.stream.DeliveryMethod;
import org.schabi.newpipe.extractor.stream.StreamInfo;
import org.schabi.newpipe.extractor.stream.StreamInfoItem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import me.aap.utils.app.App;
import me.aap.utils.async.FutureSupplier;
import me.aap.utils.async.Promise;
import me.aap.utils.log.Log;

/**
 * Yolda Müzik: YouTube Music'te arama ve şarkının ses akışını bulma (açık kaynak NewPipeExtractor, GPL-3).
 * Tarayıcı yok, reklam yok; ses Yolda'nın kendi oynatıcısında çalar.
 * Ağ işleri arka planda yapılır; sonuçlar {@link FutureSupplier} ile döner.
 */
public final class YtMusic {
	private static final Localization LOC = new Localization("tr", "TR");
	private static boolean initialized;

	private YtMusic() {
	}

	/** Bir şarkı: arama sonucundan gelen bilgiler. */
	public record Track(String url, String title, String artist, @Nullable String thumb, long durationSec) {
		public String id() {
			int i = url.indexOf("v=");
			if (i < 0) return url;
			int e = url.indexOf('&', i);
			return (e < 0) ? url.substring(i + 2) : url.substring(i + 2, e);
		}
	}

	/** Çalınacak akış: adres ve o adres için gereken tarayıcı kimliği. */
	public record Stream(String url, @Nullable String userAgent, long durationSec, @Nullable String thumb) {
	}

	private static synchronized void init() {
		if (initialized) return;
		NewPipe.init(new YtDownloader(), LOC, new ContentCountry("TR"));
		initialized = true;
	}

	/** YouTube video araması (Yolda'nın YouTube ekranı): kanal adı "artist" alanında. */
	public static FutureSupplier<List<Track>> searchVideos(String query) {
		return search(query, YoutubeSearchQueryHandlerFactory.VIDEOS);
	}

	public static FutureSupplier<List<Track>> search(String query) {
		return search(query, YoutubeSearchQueryHandlerFactory.MUSIC_SONGS);
	}

	/** Aramada bulunan video: öneri sıralaması için izlenme sayısı (-1 bilinmiyor) ve kaç günlük olduğu (-1). */
	public record Found(Track track, long views, int days, boolean live, boolean shorts) {
	}

	/** Video araması, sıralama bilgileriyle. */
	public static FutureSupplier<List<Found>> findVideos(String query) {
		return YtMusic.<Found>run(query, () -> {
			SearchExtractor ex = ServiceList.YouTube.getSearchExtractor(query,
					Collections.singletonList(YoutubeSearchQueryHandlerFactory.VIDEOS), "");
			ex.fetchPage();
			return found(ex.getInitialPage().getItems());
		});
	}

	/** Bir videonun yanında YouTube'un önerdikleri. */
	public static FutureSupplier<List<Found>> relatedVideos(Track t) {
		return YtMusic.<Found>run(t.id(), () -> {
			org.schabi.newpipe.extractor.stream.StreamExtractor ex = ServiceList.YouTube.getStreamExtractor(streamUrl(t));
			ex.fetchPage();
			org.schabi.newpipe.extractor.InfoItemsCollector<? extends InfoItem, ?> c = ex.getRelatedItems();
			return (c == null) ? new ArrayList<>() : found(c.getItems());
		});
	}

	private static List<Found> found(List<? extends InfoItem> items) {
		List<Found> out = new ArrayList<>();
		for (InfoItem i : items) {
			if (!(i instanceof StreamInfoItem s)) continue;
			Track t = new Track(s.getUrl(), s.getName(), s.getUploaderName(), bestImage(s.getThumbnails()), Math.max(0, s.getDuration()));
			String ty = String.valueOf(s.getStreamType());
			out.add(new Found(t, s.getViewCount(), YtPicks.days(s.getTextualUploadDate()), ty.contains("LIVE"), s.isShortFormContent()));
		}
		return out;
	}

	private static <T> FutureSupplier<List<T>> run(String what, java.util.concurrent.Callable<List<T>> c) {
		Promise<List<T>> p = new Promise<>();
		QUIET.submit(() -> {
			if (p.isDone()) return; // isteyen sayfa kapandı: sıradakini bekletme
			try {
				init();
				p.complete(c.call());
			} catch (Throwable ex) {
				Log.w(ex, "Öneri alınamadı: ", what);
				p.completeExceptionally(ex);
			}
		});
		return p;
	}

	/**
	 * Öneri istekleri: en çok ikisi birden ve arka plan önceliğinde. Bir raf 7 arama istiyor; hepsi birden normal
	 * öncelikte çalışınca çalan müziği ve ekranı takıltabilirdi.
	 */
	private static final java.util.concurrent.ExecutorService QUIET = quiet();

	private static java.util.concurrent.ExecutorService quiet() {
		java.util.concurrent.ThreadPoolExecutor e = new java.util.concurrent.ThreadPoolExecutor(2, 2, 20, java.util.concurrent.TimeUnit.SECONDS,
				new java.util.concurrent.LinkedBlockingQueue<>(), r -> new Thread(() -> {
			android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND);
			r.run();
		}, "yolda-oneri"));
		e.allowCoreThreadTimeOut(true);
		return e;
	}

	/** Öneri rafı için şarkı araması: çalan müziği bekletmez. */
	public static FutureSupplier<List<Track>> suggest(String query) {
		return search(query, YoutubeSearchQueryHandlerFactory.MUSIC_SONGS, QUIET);
	}

	private static FutureSupplier<List<Track>> search(String query, String filter) {
		return search(query, filter, App.get().getExecutor());
	}

	private static FutureSupplier<List<Track>> search(String query, String filter, java.util.concurrent.ExecutorService on) {
		Promise<List<Track>> p = new Promise<>();
		on.submit(() -> {
			if (p.isDone()) return;
			try {
				init();
				p.complete(YoutubeSearchQueryHandlerFactory.MUSIC_SONGS.equals(filter) ? findSongs(query) : fetch(query, filter));
			} catch (Throwable ex) {
				Log.e(ex, "Müzik araması başarısız: ", query);
				p.completeExceptionally(ex);
			}
		});
		return p;
	}

	private static List<Track> fetch(String query, String filter) throws Exception {
		SearchExtractor ex = ServiceList.YouTube.getSearchExtractor(query, Collections.singletonList(filter), "");
		ex.fetchPage();
		List<Track> out = new ArrayList<>();
		for (InfoItem i : ex.getInitialPage().getItems()) {
			if (!(i instanceof StreamInfoItem s)) continue;
			out.add(new Track(s.getUrl(), s.getName(), s.getUploaderName(), bestImage(s.getThumbnails()), Math.max(0, s.getDuration())));
		}
		return out;
	}

	/** YouTube Müzik'in kapalı olduğu süre: her aramada yeniden sorup beklenmez. */
	private static final long SHUT_MS = 10 * 60_000L;
	private static volatile long shutAt;

	@androidx.annotation.VisibleForTesting
	public static void shutForTest(boolean shut) {
		shutAt = shut ? Math.max(1, android.os.SystemClock.elapsedRealtime()) : 0;
	}

	/**
	 * Şarkı araması. YouTube Müzik arama yerine web sayfası döndürüyorsa (bazı ağlarda oluyor; test ağında 31 Ara'da
	 * bütün müzik ekranı boş kaldı) uygulamanın YouTube ekranındaki olağan video araması kullanılır.
	 */
	private static List<Track> findSongs(String query) throws Exception {
		long now = android.os.SystemClock.elapsedRealtime();
		Exception why = null;
		if ((shutAt == 0) || (now - shutAt > SHUT_MS)) {
			try {
				List<Track> l = fetch(query, YoutubeSearchQueryHandlerFactory.MUSIC_SONGS);
				shutAt = 0;
				if (!l.isEmpty()) return l;
			} catch (java.io.IOException noNet) {
				throw noNet; // internet yok: ikinci arama da boşuna
			} catch (Exception ex) {
				why = ex;
				shutAt = now;
				android.util.Log.i("Yolda", "YouTube Müzik yanıt vermiyor (" + ex.getClass().getSimpleName() + "), şarkılar YouTube'dan aranıyor");
			}
		}
		List<Track> l = asSongs(fetch(query, YoutubeSearchQueryHandlerFactory.VIDEOS));
		if (l.isEmpty() && (why != null)) throw why;
		return l;
	}

	private static final java.util.regex.Pattern EXTRA = java.util.regex.Pattern.compile(
			"(?iu)\\s*[(\\[|][^)\\]|]*\\b(official|resmi|video|klip|clip|audio|lyrics?|sözleri|visualizer|hd|4k)\\b[^)\\]|]*[)\\]]?");

	/** Video sonuçlarından şarkılar: çok kısa ve çok uzunlar elenir, "Sanatçı - Şarkı (Official Video)" ayrılır. */
	static List<Track> asSongs(List<Track> videos) {
		List<Track> out = new ArrayList<>();
		for (Track v : videos) {
			if ((v.durationSec() < 60) || (v.durationSec() > 12 * 60)) continue;
			String name = EXTRA.matcher(v.title()).replaceAll("").trim(), by = v.artist();
			int d = name.indexOf(" - ");
			if ((d > 0) && (d + 3 < name.length())) {
				by = name.substring(0, d).trim();
				name = name.substring(d + 3).trim();
			}
			out.add(new Track(v.url(), name.isEmpty() ? v.title() : name, by, v.thumb(), v.durationSec()));
		}
		return out;
	}

	/** Bulunan akışlar 2 saat saklanır (YouTube adresleri ~6 saat geçerli): sıradaki şarkı beklemeden başlar. */
	private static final long CACHE_MS = 2 * 60 * 60 * 1000L;
	private static final java.util.Map<String, Stream> cache = new java.util.concurrent.ConcurrentHashMap<>();
	private static final java.util.Map<String, Long> cacheTime = new java.util.concurrent.ConcurrentHashMap<>();
	private static final java.util.concurrent.ConcurrentMap<String, Promise<Stream>> inflight =
			new java.util.concurrent.ConcurrentHashMap<>();

	/** Şarkının akışını önceden bul (sıradaki şarkı için). */
	public static void prefetch(Track t) {
		if (cached(t) == null) resolve(t);
	}

	/** Akış adresi çalışmadıysa (süresi dolmuş olabilir) unut: bir dahakinde yeniden aranır. */
	public static void forget(Track t) {
		cache.remove(t.id());
		cacheTime.remove(t.id());
	}

	@Nullable
	private static Stream cached(Track t) {
		Long at = cacheTime.get(t.id());
		if ((at == null) || (System.currentTimeMillis() - at > CACHE_MS)) return null;
		return cache.get(t.id());
	}

	/** Şarkının en iyi ses akışı (önce m4a, sonra en yüksek bit hızı; yalnız doğrudan HTTP). */
	/**
	 * Çözücüye verilecek adres: music.youtube.com adresini kabul etmiyor ("URL not accepted", araç günlüğü 11 Ara),
	 * aynı şarkının www.youtube.com adresi kullanılır.
	 */
	public static String streamUrl(Track t) {
		String u = t.url();
		if ((u != null) && u.contains("music.youtube.com")) return "https://www.youtube.com/watch?v=" + t.id();
		return u;
	}

	public static FutureSupplier<Stream> resolve(Track t) {
		Stream off = YtOffline.stream(t); // indirilmiş şarkı: internet gerekmez
		if (off != null) return me.aap.utils.async.Completed.completed(off);
		Stream hit = cached(t);
		if (hit != null) return me.aap.utils.async.Completed.completed(hit);
		// Aynı şarkı için süren istek varsa ona katıl (önden alma + çalma aynı anda iki istek açmasın)
		Promise<Stream> p = new Promise<>();
		Promise<Stream> running = inflight.putIfAbsent(t.id(), p);
		if (running != null) return running;
		App.get().getExecutor().submit(() -> {
			try {
				init();
				StreamInfo info;
				try {
					info = StreamInfo.getInfo(ServiceList.YouTube, streamUrl(t));
				} catch (org.schabi.newpipe.extractor.exceptions.ContentNotAvailableException noRetry) {
					throw noRetry; // kaldırılmış / bot doğrulaması: yeniden denemek boşuna
				} catch (Exception once) {
					Log.w("Şarkı bilgisi alınamadı, bir kez daha deneniyor: ", once);
					Thread.sleep(800);
					info = StreamInfo.getInfo(ServiceList.YouTube, streamUrl(t));
				}
				AudioStream best = null;
				for (AudioStream a : info.getAudioStreams()) {
					if (a.getDeliveryMethod() != DeliveryMethod.PROGRESSIVE_HTTP || !a.isUrl()) continue;
					if ((best == null) || score(a) > score(best)) best = a;
				}
				if (best == null) throw new IllegalStateException("Ses akışı bulunamadı");
				String url = best.getContent();
				String thumb = (t.thumb() != null) ? t.thumb() : bestImage(info.getThumbnails());
				Stream s = new Stream(url, userAgentFor(url), info.getDuration(), thumb);
				cache.put(t.id(), s);
				cacheTime.put(t.id(), System.currentTimeMillis());
				inflight.remove(t.id(), p);
				p.complete(s);
			} catch (Throwable ex) {
				Log.e(ex, "Şarkı açılamadı: ", t.url());
				inflight.remove(t.id(), p);
				p.completeExceptionally(ex);
			}
		});
		return p;
	}

	private static int score(AudioStream a) {
		int s = Math.max(a.getAverageBitrate(), a.getBitrate() / 1000);
		if (a.getFormat() == MediaFormat.M4A) s += 10_000; // MediaPlayer m4a'yı her cihazda çalar
		return s;
	}

	/** YouTube akış adresini hangi istemcinin verdiğine göre o istemcinin kimliği gerekir; yoksa 403. */
	@Nullable
	private static String userAgentFor(String url) {
		try {
			if (YoutubeParsingHelper.isVisionOsStreamingUrl(url))
				return YoutubeParsingHelper.getVisionOsUserAgent(LOC);
		} catch (Throwable ignore) {
		}
		return YtDownloader.UA;
	}

	@Nullable
	private static String bestImage(@NonNull List<Image> images) {
		Image best = null;
		for (Image i : images) {
			if ((best == null) || (i.getHeight() > best.getHeight())) best = i;
		}
		return (best != null) ? best.getUrl() : null;
	}
}
