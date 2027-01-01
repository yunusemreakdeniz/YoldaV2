package me.aap.fermata.ui.fragment;

import android.os.Handler;
import android.os.SystemClock;
import android.view.View;
import android.webkit.WebView;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

import me.aap.fermata.R;
import me.aap.fermata.media.lib.MediaLib;
import me.aap.fermata.media.service.MediaSessionCallback;
import me.aap.fermata.media.yt.YtMusic;
import me.aap.fermata.media.yt.YtMusicItem;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.view.YoldaNowPlaying;
import me.aap.fermata.ui.view.YoldaStyle;
import me.aap.utils.app.App;
import me.aap.utils.log.Log;
import me.aap.utils.ui.fragment.ActivityFragment;

/**
 * Yolda Müzik'in çalma denetleyicisi. Sıra, "sıradaki" zamanlayıcısı ve direksiyon önceki/sonraki kancası
 * Müzik sayfasından bağımsızdır: sayfa kapansa, ekran değişse ya da döndürülse de müzik ve sıra sürer.
 * <p>
 * İki yol: varsayılan YouTube Music sitesi (arkadaki gizli YouTube sayfasında), ayarla doğrudan akış
 * (Yolda'nın oynatıcısı). Doğrudan akış başlamazsa ya da koparsa site yoluna geçilir.
 */
public final class YoldaMusicPlayer {
	/** Müzik sayfasına durum yazısı (null: yalnız "çalıyor" işaretini tazele). */
	public interface Listener {
		void onStatus(@Nullable String text, boolean refresh);
	}

	private static WeakReference<MainActivityDelegate> actRef = new WeakReference<>(null);
	private static List<YtMusic.Track> queue;
	private static int index = -1;
	private static volatile boolean viaWeb;
	private static volatile String nowId;
	private static volatile long startAt;
	/** "ses ... sn'de geldi" ölçümünün başı: şarkı açılışı ya da yeniden açılış (önceden araç yeniden bağlanınca
	 * şarkının ilk açılışından sayılıyor, "ses 2360 sn'de geldi" yazıyordu, araç günlüğü 20 Ara). */
	private static volatile long soundFrom;
	private static boolean advanced;
	private static int seq;
	private static long directBrokenAt;
	@Nullable
	private static Listener listener;
	private static Runnable ticker;

	// site yolunda izleme durumu
	private static double lastT = -1;
	/** Şarkının çalarken görülen son sağlam konumu (sn): sayfa ana sayfaya dönerken bir an 0 bildirince kurtarma
	 * şarkıyı baştan açıyordu (araç günlüğü 23 Ara 23:38 "ana sayfada, şarkı 0. saniyeden"). */
	private static double goodT = -1;
	private static long lastMoveAt;
	private static int noWebTicks;
	/** Duraklatılmış şarkının sayfası öldü: oynat'a basılınca kaldığı yerden açılır (kendiliğinden çalmaz). */
	private static volatile boolean pausedHold;
	/**
	 * Kullanıcı duraklattı (düğme, kumanda, araç); oynat'la kalkar. Sayfanın "duraklatılmış" durumu tek başına
	 * yetmez: ekran yeniden kurulurken Android sayfayı kendisi duraklatıyor, müzik sürmüyordu (emülatör testi).
	 */
	private static volatile boolean userPaused;

	/** Oynatıcı duraklatıldı (MediaSessionCallback.onPause): sitede çalan şarkı için kullanıcı isteği sayılır. */
	public static void notePause() {
		if (!playingViaYoutube()) return;
		userPaused = true;
		// sayfa bir sonraki okumada doğrular; reklam sürerken konum okunmadığından "duraklatıldı" bilinmiyor, ekran
		// yeniden kurulunca kapatılan müzik kendiliğinden başlıyordu (emülatör testi, 27 Ara)
		webPaused = true;
		adPlaying = false;
	}

	/** ✕ basıldığı an (0: açık). Sayfa o sırada yükleniyorsa ya da reklamdaysa şarkı sonradan kendi başlamasın. */
	private static volatile long closedAt;

	/** Oynatıcı ✕ ile kapatıldı: oynatıcı daha hazır değilken onPause buraya hiç ulaşmıyordu. */
	public static void noteClosed() {
		if (!playingViaYoutube()) return;
		notePause();
		closedAt = SystemClock.elapsedRealtime();
		pausePage();
	}

	private static void pausePage() {
		WebView w = web();
		if (w != null) w.evaluateJavascript(PAUSE_JS, null);
	}

	/**
	 * Sayfada birden çok video olabilir: YouTube şarkıdan önceki reklamı ayrı bir videoda oynatıyor. Yalnız ilkine
	 * bakılınca sesli çalan reklam "duraklatılmış" sanılıyor, düğme ▶ kalıyor, basınca reklam susmuyordu (emülatör
	 * günlüğü, 27 Ara). Önce ses çıkaran, reklamda durdurulmuşsa o reklam, yoksa ilk video.
	 */
	static final String PICK_JS = "var vs=document.querySelectorAll('video'),v=null;"
			+ "for(var i=0;i<vs.length;i++)if(!vs[i].paused&&!vs[i].ended&&!vs[i].muted){v=vs[i];break;}"
			+ "if(!v&&document.querySelector('.ad-showing,.ad-interrupting')){var o=window.__yoldaV;"
			+ "if(o&&o.isConnected&&!o.ended)v=o;}"
			+ "if(!v)v=vs.length?vs[0]:null;window.__yoldaV=v;";

	/** Müzik sayfayı bırakınca şarkı döngüsü de biter. */
	private static final String UNLOOP_JS = "window.__yoldaDongu=false;document.querySelectorAll('video').forEach(function(x){x.loop=false;});";

	/** Sayfada çalan her şeyi durdurur (reklam ayrı videoda olsa da). */
	static final String PAUSE_JS = "(function(){var vs=document.querySelectorAll('video');"
			+ "for(var i=0;i<vs.length;i++)if(!vs[i].paused)vs[i].pause();})()";

	/** Son kurtarmanın açtığı saniye. */
	private static double recoverT;
	private static int reloads;
	private static String lastLoggedOther;
	// sitede çalanın son okunan konumu (telefon kumandasındaki ilerleme çubuğu için)
	private static volatile double webT = -1, webD;
	private static volatile boolean webPaused = true;
	/** Şarkıdan önceki reklam sesli çalıyor: düğme ⏸ göstersin (önceden ses varken ▶ duruyordu). */
	private static volatile boolean adPlaying;
	private static volatile long webAt;
	private static volatile String webId;

	private YoldaMusicPlayer() {
	}

	public static void setListener(@Nullable Listener l) {
		listener = l;
	}

	private static void status(@Nullable String s, boolean refresh) {
		Listener l = listener;
		if (l == null) return;
		try {
			l.onStatus(s, refresh);
		} catch (Throwable ex) {
			Log.e(ex, "Müzik durum yazısı");
		}
	}

	private static Handler handler() {
		return App.get().getHandler();
	}

	/**
	 * Şarkının sayfasını taşıyan canlı ekran. Son çalan ekran kapandıysa: araçta çalıyorduysa bağlı araç ekranı
	 * (yoksa null: araçtan inildi, müzik telefonda sürmez, araç bağlanınca sürer); telefonda çalıyorduysa yeniden
	 * kurulan telefon ekranı. Önceden kapanmış araç ekranında sayfa kurulmaya çalışılıyor, "ses açılamadı, web
	 * görünümü yok" deniyordu (araç günlüğü 13 Ara).
	 */
	@Nullable
	private static MainActivityDelegate act() {
		MainActivityDelegate a = actRef.get();
		if (alive(a)) return a;
		MainActivityDelegate n = hostWasCar ? YoldaRemote.car() : YoldaRemote.phone();
		if (alive(n)) {
			actRef = new WeakReference<>(n);
			return n;
		}
		return null;
	}

	/** Şarkı araç ekranında mı başlatıldı (ekran kapanınca hangisinde süreceği). */
	private static boolean hostWasCar;

	/**
	 * Ekran gerçekten açık mı. Ekran yeniden kurulunca eski ekranın görünümü bir süre "bağlı" görünüyordu: müzik yok
	 * edilmiş ekrana bağlı kalıyor, sayfayı ona kurmaya çalışıp hiç çalmıyordu (emülatör testi, 13 Ara). Ekranın ve
	 * sayfa yöneticisinin yok edilmemiş olması da aranır.
	 */
	static boolean alive(@Nullable MainActivityDelegate a) {
		if (a == null) return false;
		try {
			Object act = a.getAppActivity();
			if ((act instanceof android.app.Activity ac) && (ac.isDestroyed() || ac.isFinishing())) return false;
			if (a.getSupportFragmentManager().isDestroyed()) return false;
			View h = a.findViewById(R.id.main_activity);
			return (h != null) && h.isAttachedToWindow();
		} catch (Throwable ex) {
			return false;
		}
	}

	/** Ekran yokken bekleyen kurtarma (null: yok); ekran açılınca ({@link #screenReady}) ya da oynat isteğinde yapılır. */
	@Nullable
	private static String parked;

	private static void park(String why) {
		if (parked != null) return;
		parked = why;
		YoldaLog.add("Müzik: ekran yok (" + why + "), şarkı " + resumeSec(lastT, goodT) + ". saniyede bekliyor; "
				+ (hostWasCar ? "araç bağlanınca" : "ekran açılınca") + " sürecek");
		status("Beklemede · ekran açılınca sürecek", false);
	}

	/** Her ekran açılışında (MainActivityDelegate): bekleyen şarkı varsa ve bu ekran uygunsa kaldığı yerden sürer. */
	public static void screenReady(MainActivityDelegate a) {
		if (!viaWeb || (nowId == null)) return;
		if (a.isCarActivity() != hostWasCar) return; // araçta çalan şarkı telefonda açılmaz (ve tersi)
		if (parked == null) {
			// Şarkı çalarken ekran yeniden kuruldu (döndürme / bellek): Android eski sayfayı kendisi geri yüklüyor ama
			// şarkı baştan ve sessiz açılıyordu, müzik bunu fark etmiyordu (emülatör testi, 13 Ara: 42 sn ses yok).
			// Şarkı yeni ekranda kaldığı yerden bilerek yeniden açılır.
			MainActivityDelegate prev = actRef.get();
			if ((prev == null) || (prev == a)) return;
			String id = nowId;
			handler().postDelayed(() -> {
				if (!viaWeb || !id.equals(nowId) || (parked != null)) return;
				if (!alive(a)) return;
				actRef = new WeakReference<>(a);
				recover("ekran yeniden kuruldu");
			}, 1500);
			return;
		}
		String why = parked;
		// ekran kurulurken sayfa açılmasın: biraz sonra
		handler().postDelayed(() -> {
			if ((parked == null) || !viaWeb || (nowId == null)) return;
			actRef = new WeakReference<>(a);
			if (act() == null) return;
			parked = null;
			YoldaLog.add("Müzik: ekran açıldı, şarkı sürüyor");
			recover(why);
		}, 1500);
	}

	// ---- dışarıya açık durum ----

	@Nullable
	public static String nowPlayingId() {
		if (!viaWeb) {
			YtMusic.Track t = directTrack();
			if (t != null) return t.id();
		}
		return nowId;
	}

	public static boolean playingViaYoutube() {
		return viaWeb && (nowId != null);
	}

	/** Şarkı YouTube Music sitesinde çalıyor ve duraklatılmamış. */
	public static boolean webPlaying() {
		return playingViaYoutube() && (adPlaying || !webPaused);
	}

	/** Sitede çalan şarkının konumu ve süresi (sn); site yolunda değilse ya da henüz okunmadıysa null. */
	@Nullable
	public static double[] webProgress() {
		String id = nowId;
		double t = webT, d = webD;
		if (!playingViaYoutube() || (t < 0) || (d <= 0) || (id == null) || !id.equals(webId)) return null;
		if (!webPaused) t += Math.min(3000, SystemClock.elapsedRealtime() - webAt) / 1000.0;
		return new double[]{Math.min(t, d), d};
	}

	/** Sitede çalan şarkıyı verilen saniyeye sar (telefon kumandası). */
	public static void seekWeb(double sec) {
		if (!playingViaYoutube()) return;
		WebView w = web();
		if (w == null) return;
		double s = Math.max(0, sec);
		w.evaluateJavascript("(function(){var v=document.querySelector('video');if(!v)return 'yok';v.currentTime="
				+ String.format(java.util.Locale.ROOT, "%.1f", s) + ";return 'ok';})()",
				r -> YoldaLog.add("Müzik (YouTube Music): " + Math.round(s) + ". saniyeye sarıldı (" + r + ")"));
		webT = s;
		webAt = SystemClock.elapsedRealtime();
	}

	/** Çalan sıra: liste ve çalanın yeri (telefon kumandası "Sıra"). Liste canlıdır: değişiklik sırayı değiştirir. */
	public record Queue(List<YtMusic.Track> list, int index) {
	}

	@Nullable
	public static Queue queueOf(MainActivityDelegate a) {
		try {
			MediaLib.PlayableItem cur = a.getCurrentPlayable();
			if ((cur instanceof YtMusicItem m) && !viaWeb) return new Queue(m.getQueue(), m.getIndex());
		} catch (Throwable ex) {
			Log.w("Sıra okunamadı: ", ex);
		}
		List<YtMusic.Track> q = queue;
		if (viaWeb && (nowId != null) && (q != null)) return new Queue(q, index);
		return null;
	}

	/**
	 * YouTube Music sitesinde çalan şarkıyı oynat / duraklat (▶, direksiyon, Android Auto). Önceden ▶ uygulamanın
	 * kendi oynatıcısına gidiyor, ✕ ile kapatılan son yayını (TRT 1) açıyordu.
	 *
	 * @param playOnly true ise yalnız oynat (duraklatmaz)
	 */
	public static void toggleWeb(boolean playOnly) {
		if (!playingViaYoutube()) return;
		closedAt = 0;
		WebView w = web();
		if (w == null) {
			recover("oynat isteği, sayfa yok");
			return;
		}
		String js = "(function(){" + PICK_JS + "if(!v)return 'video-yok';"
				+ "if(v.paused||" + playOnly + "){v.muted=false;v.play();return 'oynat';}v.pause();return 'duraklat';})()";
		w.evaluateJavascript(js, r -> {
			YoldaLog.add("Müzik (YouTube Music): " + r + " düğmesi");
			if (r != null) {
				if (r.contains("duraklat")) userPaused = true;
				else if (r.contains("oynat")) userPaused = false;
			}
			if (pausedHold && ((r == null) || r.equals("null") || r.contains("video-yok"))) recover("oynat isteği, sayfa yeniden kurulmuş");
			else if ((r == null) || r.equals("null")) recover("sayfa yanıt vermiyor");
		});
	}

	/** Çalan (ya da açılan) şarkı; doğrudan çalarken oynatıcıdaki öğeden okunur (kendi kendine ilerler). */
	@Nullable
	public static YtMusic.Track current() {
		if (!viaWeb) {
			YtMusic.Track t = directTrack();
			if (t != null) return t;
		}
		List<YtMusic.Track> q = queue;
		int i = index;
		return ((q != null) && (i >= 0) && (i < q.size())) ? q.get(i) : null;
	}

	@Nullable
	private static YtMusic.Track directTrack() {
		MainActivityDelegate a = act();
		if (a == null) return null;
		try {
			MediaLib.PlayableItem cur = a.getCurrentPlayable();
			if (cur instanceof YtMusicItem m) {
				// doğrudan yolda sıra öğenin içinde ilerler: denetleyicinin sırası da ona uysun
				queue = new ArrayList<>(m.getQueue());
				index = m.getIndex();
				return m.getTrack();
			}
		} catch (Throwable ignore) {
		}
		return null;
	}

	static boolean directBroken() {
		return (directBrokenAt != 0) && (SystemClock.elapsedRealtime() - directBrokenAt < 10 * 60_000L);
	}

	static void markDirectBroken(String why) {
		directBrokenAt = SystemClock.elapsedRealtime();
		YoldaLog.add("Müzik: doğrudan çalınamadı (" + why + "), YouTube Music sitesine geçildi");
	}

	/**
	 * YouTube'da müzik dışı bir video açıldı (haber vb.): müzik arkadaki sayfayı bırakır.
	 *
	 * @param force false ise şarkı yeni başlatıldıysa (8 sn) bırakılmaz: sayfa kurulurken eski adresini açıyor.
	 */
	public static void releaseYoutube(boolean force) {
		if (!viaWeb || (nowId == null)) return;
		if (!force && (SystemClock.elapsedRealtime() - startAt < 8000)) return;
		WebView w = web();
		if (w != null) w.evaluateJavascript(UNLOOP_JS, null); // açılan video döngüde kalmasın
		viaWeb = false;
		nowId = null;
		seq++;
		stopTicker();
		YoldaNowPlaying.setExternal(null);
		MediaSessionCallback.yoldaSkip = null;
		YoldaLog.add("Müzik: YouTube'da başka bir video açıldı, müzik sayfayı bıraktı");
		status("", true);
	}

	// ---- çalma ----

	/** Listedeki şarkıyı çalar (kullanıcı seçti: "Şimdi çalıyor" açılır); Müzik sayfası açık olmak zorunda değil. */
	public static void play(MainActivityDelegate a, List<YtMusic.Track> list, int idx) {
		play(a, list, idx, true);
	}

	/**
	 * @param showPlayer false ise büyük oynatıcı açılmaz: direksiyon/araç önceki-sonraki, şarkı bitince geçiş ve
	 *                   kurtarma şarkıyı arkada değiştirir, ekran olduğu gibi kalır.
	 */
	static void play(MainActivityDelegate a, List<YtMusic.Track> list, int idx, boolean showPlayer) {
		if ((a == null) || (list == null) || (idx < 0) || (idx >= list.size())) return;
		actRef = new WeakReference<>(a);
		hostWasCar = a.isCarActivity();
		parked = null;
		List<YtMusic.Track> q = new ArrayList<>(list);
		YtMusic.Track tr = q.get(idx);
		YoldaLoop.list(q);
		YoldaLoop.startingKey(tr.id());
		int my = ++seq;
		queue = q;
		index = idx;
		advanced = false;
		lastT = -1;
		goodT = -1;
		lastMoveAt = SystemClock.elapsedRealtime();
		noWebTicks = 0;
		pausedHold = false;
		userPaused = false;
		closedAt = 0;
		reloads = 0;
		homeTicks = 0;
		nullTicks = 0;
		adShown = false;
		adPlaying = false;
		try {
			MusicFragment.addRecent(a.getContext(), tr);
		} catch (Throwable ignore) {
		}
		extendIfNeeded(q, idx);
		// site yolu az önce şarkıyı açamadıysa (ana sayfaya düştü) doğrudan akış denenir; o da bozuksa yine site
		boolean web = !me.aap.fermata.media.yt.YtOffline.has(tr) && (!MusicFragment.directPreferred(a.getContext()) || directBroken())
				&& !(webBroken() && !directBroken());
		viaWeb = web;
		nowId = tr.id();
		startAt = SystemClock.elapsedRealtime();
		soundFrom = startAt;
		hookSkip();
		stopTicker();
		if (!web) YoldaNowPlaying.setExternal(null);
		YoldaNowPlaying.expect(tr.title(), tr.artist(), tr.thumb()); // akış aranırken de şarkı görünsün
		if (showPlayer) {
			try {
				YoldaNowPlaying.show(a);
			} catch (Throwable ex) {
				Log.e(ex, "Şimdi çalıyor açılamadı");
			}
		}
		if (web) {
			status("Çalıyor: " + tr.title(), true);
			playWeb(a, tr);
			return;
		}
		status("Açılıyor…", false);
		YtMusicItem.create(a.getLib(), q, idx).main().onCompletion((item, err) -> {
			if (my != seq) return; // bu arada başka şarkı seçildi
			if ((err != null) || (item == null)) {
				YoldaNowPlaying.clearExpected();
				Log.e(err, "Doğrudan çalınamadı, YouTube Music sitesine geçiliyor");
				markDirectBroken(MusicFragment.reason(err));
				status("YouTube Music'te (" + MusicFragment.reason(err) + ")", false);
				playWeb(a, tr);
				return;
			}
			playItem(a, item);
			status("Çalıyor: " + tr.title(), true);
			checkStarted(tr, my, 0);
		});
	}

	private static void playItem(MainActivityDelegate a, MediaLib.PlayableItem item) {
		try {
			if (a.getBody() != null) {
				a.getBody().playItem(item);
				return;
			}
		} catch (Throwable ex) {
			Log.e(ex, "Gövde üzerinden çalınamadı");
		}
		a.getMediaSessionCallback().playItem(item, 0);
	}

	/**
	 * Şarkıyı çalanın hemen arkasına ekler (telefondan kumanda: "Sıraya ekle"). Doğrudan çalarken sıra oynatıcıdaki
	 * öğenin içinde, sitede çalarken denetleyicide.
	 *
	 * @return false ise çalan müzik yok (çağıran şarkıyı doğrudan çalar)
	 */
	public static boolean enqueue(MainActivityDelegate a, YtMusic.Track tr) {
		try {
			MediaLib.PlayableItem cur = a.getCurrentPlayable();
			if ((cur instanceof YtMusicItem m) && !viaWeb) {
				List<YtMusic.Track> q = m.getQueue();
				q.add(Math.min(m.getIndex() + 1, q.size()), tr);
				YoldaLoop.keep(tr);
				return true;
			}
		} catch (Throwable ex) { // değiştirilemeyen liste: site yoluna bakılır
			Log.w("Sıraya eklenemedi (doğrudan): ", ex);
		}
		List<YtMusic.Track> q = queue;
		if (viaWeb && (nowId != null) && (q != null)) {
			q.add(Math.min(index + 1, q.size()), tr);
			YoldaLoop.keep(tr);
			return true;
		}
		return false;
	}

	/** Liste bitmek üzere: benzer şarkılarla uzat ("Sonraki" hep çalışsın). */
	private static void extendIfNeeded(List<YtMusic.Track> q, int idx) {
		if ((idx < q.size() - 2) || YoldaLoop.all()) return; // liste döngüsünde başa dönülür, benzer şarkı gerekmez
		YtMusic.Track tr = q.get(idx);
		YtMusic.search(YtMusicItem.related(tr)).main().onSuccess(l -> {
			if (queue != q) return;
			List<YtMusic.Track> nq = YtMusicItem.extend(q, l);
			YoldaLoop.extended(nq, q.size());
			q.addAll(nq.subList(q.size(), nq.size()));
		});
	}

	/** Döngü değişti: liste döngüsü kapandıysa listenin sonundayken benzer şarkılar hazırlansın. */
	static void loopChanged() {
		List<YtMusic.Track> q = queue;
		int i = index;
		if (viaWeb && (nowId != null) && (q != null) && (i >= 0) && (i < q.size())) extendIfNeeded(q, i);
	}

	/** Araç ekranındaki karıştır düğmesi. */
	public static void shuffleNext() {
		MainActivityDelegate a = act();
		if (a != null) YoldaStyle.toast(a.getContext(), YoldaLoop.sayShuffle(YoldaLoop.shuffle(a)));
	}

	/** Doğrudan çalma başladı mı: 6 ve 12. saniyede bakılır; başlamadıysa site yoluna geçilir. */
	private static void checkStarted(YtMusic.Track tr, int my, int attempt) {
		handler().postDelayed(() -> {
			MainActivityDelegate a = act();
			if ((a == null) || (my != seq) || viaWeb) return;
			MediaLib.PlayableItem cur = a.getCurrentPlayable();
			if (!(cur instanceof YtMusicItem m) || !m.getTrack().id().equals(tr.id())) return; // başka şey seçildi
			if (a.getMediaSessionCallback().isPlaying()) {
				status(null, true);
				return;
			}
			if (me.aap.fermata.media.yt.YtOffline.has(tr)) return; // inen şarkı: siteye geçmeye gerek yok
			if (attempt == 0) {
				status("Bağlanıyor…", false);
				checkStarted(tr, my, 1);
				return;
			}
			markDirectBroken("12 sn içinde başlamadı");
			try {
				a.getMediaSessionCallback().onStop();
			} catch (Throwable ignore) {
			}
			status("YouTube Music'te", false);
			viaWeb = true;
			playWeb(a, tr);
		}, 6000);
	}

	/**
	 * Doğrudan akış oynatıcıda tekrar tekrar koptu (MediaSessionCallback'ten): aynı şarkıyı site yolunda sürdür.
	 *
	 * @return true ise devralındı
	 */
	public static boolean directFailed(List<YtMusic.Track> q, int idx, String why) {
		MainActivityDelegate a = act();
		if ((a == null) || (q == null) || (idx < 0) || (idx >= q.size())) return false;
		if (me.aap.fermata.media.yt.YtOffline.has(q.get(idx))) {
			// inen dosya çalmıyor (bozulmuş): silinir, şarkı internetten sürer; yoksa aynı dosya sonsuza dek denenirdi
			YoldaLog.add("Müzik: inen dosya çalınamadı, siliniyor: " + q.get(idx).title());
			me.aap.fermata.media.yt.YtOffline.delete(q.get(idx));
		} else markDirectBroken(why);
		handler().post(() -> play(a, q, idx, false));
		return true;
	}

	/** Site yolu: şarkıyı arkadaki gizli YouTube sayfasında YouTube Music olarak aç (ekran değişmez). */
	private static void playWeb(MainActivityDelegate a, YtMusic.Track tr) {
		viaWeb = true;
		nowId = tr.id();
		startAt = SystemClock.elapsedRealtime();
		soundFrom = startAt;
		List<YtMusic.Track> q = queue;
		if (q != null) YoldaNowPlaying.setExternal(new YoldaNowPlaying.External(tr, q, index));
		YoldaNowPlaying.clearExpected();
		forceSound(tr.id());
		startTicker();
		String url = watchUrl(tr.id(), 0);
		YoldaLog.add("Müzik: YouTube Music'te çalınıyor (" + (MusicFragment.signedIn() ? "hesapla" : "giriş yapılmamış") + ")");
		Fragment existing = ytFragment(a);
		WebView w = (existing != null) ? webOf(existing) : null;
		if (w != null) {
			// Şarkı adresi her zaman doğrudan yüklenir. Önceden sayfa içi bağlantıya tıklatılıyordu (daha hızlı), ama
			// araçta (giriş yapılmamış) iki kez de sayfa ana sayfaya düştü, müzik sustu; doğrudan yükleme 1,5 sn'de
			// çaldı (araç günlüğü 11 Ara).
			if (homeSuspect()) freshPage(a, url);
			else loadInto(existing, url);
			return;
		}
		openPage(a, tr.id(), url);
	}

	/**
	 * Arkadaki YouTube sayfası. Ekran yeniden kurulunca Android eski sayfayı geri yüklüyor ama görünümü hiç
	 * kurulmuyordu: yükleme isteği boşa gidiyor, müzik bir daha çalmıyordu (emülatör testi, 13 Ara). Görünümsüz
	 * kalan sayfa kaldırılıp yenisi kurulur.
	 */
	/** Görünümsüz sayfa yenisiyle değiştirildi: şarkı yenisine yüklenmeli. */
	private static boolean pageRenewed;

	@Nullable
	private static Object pageFragment(MainActivityDelegate a) {
		Fragment f = ytFragment(a);
		if (f != null) return f;
		ActivityFragment e = a.ensureFragment(R.id.youtube_fragment);
		if ((e == null) || (e.getView() != null)) return e;
		try {
			String st = pageState(a, e);
			a.getSupportFragmentManager().beginTransaction().remove(e).commitNowAllowingStateLoss();
			YoldaLog.add("Müzik: arkadaki sayfa görünümsüz kalmıştı, yeniden kuruldu (" + st + ")");
			pageRenewed = true;
			return a.ensureFragment(R.id.youtube_fragment);
		} catch (Throwable ex) {
			Log.e(ex, "YouTube sayfası yeniden kurulamadı");
			return e;
		}
	}

	/** Görünümsüz sayfanın durumu (günlük için): neden görünüm kurulmadığı anlaşılsın. */
	private static String pageState(MainActivityDelegate a, Fragment e) {
		try {
			Object act = a.getAppActivity();
			var fm = a.getSupportFragmentManager();
			String life = (act instanceof androidx.lifecycle.LifecycleOwner lo) ? String.valueOf(lo.getLifecycle().getCurrentState()) : "?";
			boolean fin = (act instanceof android.app.Activity ac) && ac.isFinishing();
			boolean dead = (act instanceof android.app.Activity ac2) && ac2.isDestroyed();
			View fl = a.findViewById(R.id.frame_layout);
			return "etkinlik " + Integer.toHexString(System.identityHashCode(act)) + " " + life
					+ (fin ? " bitiyor" : "") + (dead ? " yok edildi" : "")
					+ " · sayfa " + e.getLifecycle().getCurrentState() + (e.isAdded() ? " ekli" : " ekli değil")
					+ (e.isHidden() ? " gizli" : "") + (e.isDetached() ? " ayrık" : "") + (e.isRemoving() ? " kaldırılıyor" : "")
					+ " · yönetici " + (fm.isDestroyed() ? "yok edildi" : fm.isStateSaved() ? "durum kaydedildi" : "açık")
					+ " · kap " + ((fl == null) ? "yok" : fl.isAttachedToWindow() ? "var" : "ekrandan kopuk")
					+ " · sayfa sayısı " + fm.getFragments().size();
		} catch (Throwable ex) {
			return "durum okunamadı: " + ex;
		}
	}

	/** Son sayfa açma (ilk açılış / kurtarma) anı: sayfa kurulurken "sayfa kapanmış" sanılmasın. */
	private static long openedAt;

	/**
	 * Arkadaki YouTube sayfasında şarkıyı açar. Sayfa yeni kuruluyorsa görünümü henüz olmayabilir: YouTube sayfası
	 * görünümsüzken yükleme isteğini sessizce yok sayıyordu ve kurtarma bir daha denemiyordu, müzik bir daha çalmıyordu
	 * (emülatör testi, 13 Ara: ekran yeniden kurulunca 40 sn ses yok). Sayfa hazır olana dek birkaç kez denenir.
	 */
	private static void openPage(MainActivityDelegate a, String id, String url) {
		openedAt = SystemClock.elapsedRealtime();
		Object f = ytFragment(a);
		if (f == null) f = a.ensureFragment(R.id.youtube_fragment);
		YoldaLog.add("Müzik: arkadaki sayfa " + ((f == null) ? "kurulamadı" : ("hazır, görünüm "
				+ ((f instanceof Fragment fr) && (fr.getView() != null) ? "var" : "yok"))));
		if (f == null) {
			try { // YouTube sayfası yoksa uygulama düşmesin: bildir, dur
				f = a.showFragment(R.id.youtube_fragment);
			} catch (IllegalArgumentException ex) {
				YoldaLog.add("Müzik: YouTube sayfası açılamadı (" + ex.getMessage() + ")");
				YoldaStyle.toast(a.getContext(), "Müzik şu an çalınamıyor: YouTube sayfası açılamadı");
				return;
			}
		}
		if (f == null) return;
		loadInto(f, url);
		// Sekme ilk kez açılıyorsa kendi ana sayfasını yükleyip bizimkinin üstüne yazabilir; görünüm sonradan
		// kurulabilir: yeniden dene (son denemede yalnız sayfa hâlâ boşsa)
		long[] at = {800, 2500, 5000, 8000};
		for (int i = 0; i < at.length; i++) {
			boolean onlyEmpty = i >= 2, at2500 = i == 1;
			handler().postDelayed(() -> {
				if (!id.equals(nowId) || !viaWeb) return;
				MainActivityDelegate cur = act();
				if (cur == null) return;
				Object t = pageFragment(cur);
				if (t == null) return;
				// web görünümü hiç yoksa (sayfa yeni kuruldu) yükle; varsa ve adresi henüz boşsa sayfa yükleniyordur:
				// yeniden yüklemek yüklemeyi baştan başlatıp yavaş ağda hiç bitirmiyordu (emülatör testi, 13 Ara).
				// Sayfa kendi ana sayfasını bizimkinin üstüne yüklediyse (adres var, şarkı değil) ilk iki denemede düzelt.
				boolean noWeb = !(t instanceof Fragment fr) || (webOf(fr) == null) || pageRenewed;
				if (!noWeb || (t instanceof Fragment fr2) && (webOf(fr2) != null)) pageRenewed = false;
				String u = urlOf(t);
				// yükleme isteği kaybolmuş: adres yok ve sayfa bir şey yüklemiyor (yüklüyor olsa ilerleme 100 olmaz)
				WebView idle = noWeb ? null : webOf((Fragment) t);
				boolean lost = (idle != null) && (at2500 || onlyEmpty) && (closedAt == 0) && ((u == null) || u.equals("about:blank")) && (idle.getProgress() >= 100);
				boolean other = (u != null) && !u.contains(id) && !onlyEmpty && !lost;
				if (noWeb) {
					YoldaLog.add("Müzik: sayfa görünümü yeni kuruldu, şarkı yükleniyor");
					openedAt = SystemClock.elapsedRealtime();
					loadInto(t, url);
				} else if (lost) {
					YoldaLog.add("Müzik: sayfa boş kalmış, şarkı yeniden yükleniyor");
					openedAt = SystemClock.elapsedRealtime();
					loadInto(t, url);
					forceSound(id);
				} else if (other) {
					// adres ana sayfa olsa da şarkı küçük oynatıcıda çalıyor ya da yeni sayfa hâlâ yükleniyor olabilir:
					// sayfaya sorulur (önceden çalan şarkı bir saniye sonra yeniden yükleniyor, sesi de açılmıyordu)
					WebView wv = webOf((Fragment) t);
					if (wv == null) return;
					wv.evaluateJavascript("(function(){if(window.__yoldaEski&&(Date.now()-window.__yoldaEski<7000))return 'eski-sayfa';return "
							+ PLAYER_ID_JS + ";})()", pid -> {
						if (!id.equals(nowId) || !viaWeb || ((pid != null) && (pid.contains("eski-sayfa") || pid.contains(id)))) return;
						YoldaLog.add("Müzik: sayfa başka adreste, şarkı yükleniyor");
						openedAt = SystemClock.elapsedRealtime();
						loadInto(t, url);
						forceSound(id); // yeni yüklenen sayfanın sesi de açılır
					});
				}
			}, at[i]);
		}
	}

	private static String watchUrl(String id, int sec) {
		return "https://music.youtube.com/watch?v=" + id + ((sec > 3) ? ("&t=" + sec + "s") : "");
	}

	@Nullable
	private static String urlOf(Object f) {
		try {
			Object u = f.getClass().getMethod("getUrl").invoke(f);
			return (u instanceof String s) ? s : null;
		} catch (Exception ex) {
			return null;
		}
	}

	private static void loadInto(Object f, String url) {
		try { // kapanmakta olan sayfa damgalanır: forceSound onun sesini yeni açılan şarkınınki sanmasın
			WebView old = (f instanceof Fragment fr) ? webOf(fr) : null;
			if (old != null) old.evaluateJavascript(OLD_PAGE_JS, null);
		} catch (Throwable ignore) {
		}
		try {
			f.getClass().getMethod("loadUrl", String.class).invoke(f, url);
		} catch (Exception ex) {
			Log.e(ex, "YouTube oynatıcısı açılamadı");
		}
	}

	@Nullable
	private static Fragment ytFragment(@Nullable MainActivityDelegate a) {
		if (a == null) return null;
		try {
			for (Fragment fr : a.getSupportFragmentManager().getFragments()) {
				if ((fr instanceof ActivityFragment af) && (af.getFragmentId() == R.id.youtube_fragment)
						&& (fr.getView() != null)) return fr;
			}
		} catch (Exception ignore) {
		}
		return null;
	}

	@Nullable
	private static WebView web() {
		Fragment f = ytFragment(act());
		return (f != null) ? webOf(f) : null;
	}

	/** Sayfanın web görünümü; Pano'daki küçük ekrana taşındıysa oradaki (sayfa kapanmış sanılmasın). */
	@Nullable
	static WebView webOf(Fragment f) {
		WebView w = MusicFragment.findWeb(f.getView());
		return (w != null) ? w : me.aap.fermata.ui.view.YoldaTubeInline.page();
	}

	/**
	 * YouTube'un sitesi sayfayı dokunmadan açınca videoyu çoğu zaman sessiz başlatır: şarkı çalıyor görünür ama
	 * ses gelmez. Şarkı açıldıktan sonra birkaç kez sesi açıp oynatmayı sürdürür.
	 */
	private static void forceSound(String id) {
		String js = "(function(){if(window.__yoldaEski&&(Date.now()-window.__yoldaEski<7000))return 'eski-sayfa';" + PICK_JS + "var p=document.getElementById('movie_player');"
				+ "try{if(p&&p.unMute)p.unMute();if(p&&p.setVolume)p.setVolume(100);}catch(e){}"
				+ "var b=document.querySelector('.ytp-unmute,.ytmUnmuteButton,button.unmute-button,.ytm-unmute-button');"
				+ "if(b)try{b.click();}catch(e){}"
				+ "if(v){v.muted=false;if(v.volume<1)v.volume=1;if(v.paused&&!v.ended&&(v.currentTime<1))v.play();"
				+ "return (v.muted?'sessiz':'sesli')+(v.paused?'-durgun':'-caliyor');}return 'video-yok';})()";
		boolean[] done = {false};
		for (long d : new long[]{1500, 3000, 5000, 8000, 12000, 18000}) {
			handler().postDelayed(() -> {
				if (done[0] || !id.equals(nowId) || !viaWeb) return;
				if (closedAt != 0) return; // ✕ ile kapatıldı: sesi açmaya çalışmak şarkıyı geri başlatıyordu
				WebView w = web();
				if (w == null) {
					if (d == 3000) YoldaLog.add("Müzik: ses açılamadı, web görünümü yok");
					return;
				}
				String u = w.getUrl();
				if ((u == null) || !u.contains(id)) {
					// adres şarkı değil: küçük oynatıcıda (adres ana sayfa) bu şarkı çalıyor olabilir, oynatıcıya sorulur
					w.evaluateJavascript(PLAYER_ID_JS, pid -> {
						if ((pid != null) && pid.contains(id)) w.evaluateJavascript(js, r -> soundResult(r, d, done));
						else if ((d == 3000) || (d == 12000)) YoldaLog.add("Müzik: sayfa adresi şarkı değil: " + u);
					});
					return;
				}
				w.evaluateJavascript(js, r -> soundResult(r, d, done));
			}, d);
		}
	}

	/**
	 * Yeni adres yüklenirken eski sayfaya konan damga (yeni sayfada bulunmaz). Aynı şarkı yeniden açılırken (ağ koptu,
	 * 25 sn ilerlemedi) kapanmamış eski sayfa "çalıyor" diyor, yeni sayfanın sesi hiç açılmıyor, müzik sessiz kalıyordu.
	 */
	static final String OLD_PAGE_JS = "window.__yoldaEski=Date.now();";

	/** Oynatıcıda yüklü şarkının kimliği (adres ana sayfa olsa da). */
	private static final String PLAYER_ID_JS = "(function(){var mp=document.getElementById('movie_player');"
			+ "try{return (mp&&mp.getVideoData)?(mp.getVideoData().video_id||''):'';}catch(e){return '';}})()";

	private static void soundResult(@Nullable String r, long d, boolean[] done) {
		if ((d == 3000) || (d == 12000)) YoldaLog.add("Müzik (YouTube Music): " + r);
		// sesli çalmaya başladıysa bir daha dokunma: kullanıcı duraklatınca şarkı yeniden başlamasın
		if ((r != null) && r.contains("sesli-caliyor") && !done[0]) {
			done[0] = true;
			YoldaLog.add("Müzik: ses " + ((SystemClock.elapsedRealtime() - soundFrom) / 100 / 10f) + " sn'de geldi"
					+ (adShown ? " (reklam)" : ""));
		}
	}

	// ---- site yolunda izleme: şarkı bitince sıradaki, "orada mısın" sorusu, kopma ----

	/**
	 * Sayfadaki videonun durumu. "Hâlâ dinliyor musun?" sorusu çıkarsa onaylanır ve çalma sürdürülür
	 * (yoksa araçta müzik birkaç şarkı sonra kendiliğinden duruyordu).
	 */
	private static final String STATE_JS = "(function(){" + PICK_JS
			+ "var m=location.href.match(/[?&]v=([^&#]+)/);var asked=false;"
			+ "var y=document.querySelector('ytmusic-you-there-renderer');"
			+ "if(y&&(y.offsetParent!==null)){var b=y.querySelector('button,tp-yt-paper-button,yt-button-renderer');"
			+ "if(b){try{b.click();}catch(e){}asked=true;}}"
			+ "if(asked&&v&&v.paused)try{v.play();}catch(e){}"
			// reklam: oynatıcı 'ad-showing' sınıfını alır; "Reklamı atla" düğmesi görününce kullanıcının yerine basılır
			+ "var mp=document.getElementById('movie_player');"
			+ "var ad=!!(mp&&(mp.classList.contains('ad-showing')||mp.classList.contains('ad-interrupting')));"
			+ "var sk=document.querySelector('.ytp-ad-skip-button,.ytp-ad-skip-button-modern,.ytp-skip-ad-button');"
			+ "var skipped=false;if(ad&&sk&&(sk.offsetParent!==null)){try{sk.click();skipped=true;}catch(e){}}"
			// "bu şarkı" döngüsü: sayfa şarkı bitince kendi önerisine geçmeden başa sarar (reklam tekrarlanmaz)
			+ "var lp=!!window.__yoldaDongu&&!ad;if(v&&v.loop!==lp)v.loop=lp;"
			// küçük oynatıcıda (adres ana sayfa) çalan şarkının kimliği oynatıcıdan okunur
			+ "var vid='';try{if(mp&&mp.getVideoData){vid=mp.getVideoData().video_id||'';}}catch(e){}"
			+ "return {id:m?m[1]:vid,music:location.host.indexOf('music.youtube.com')>=0,"
			+ "t:v?v.currentTime:-1,d:(v&&isFinite(v.duration))?v.duration:0,e:v?v.ended:false,"
			+ "p:v?v.paused:true,asked:asked,ad:ad,skipped:skipped,n:vs.length};})()";

	private static void startTicker() {
		stopTicker();
		Runnable tk = new Runnable() {
			@Override
			public void run() {
				if (ticker != this) return;
				try {
					tick();
				} catch (Throwable ex) {
					Log.e(ex, "Müzik izleme");
				}
				if (ticker == this) handler().postDelayed(this, 1000);
			}
		};
		ticker = tk;
		handler().postDelayed(tk, 1500);
	}

	private static void stopTicker() {
		if (ticker != null) handler().removeCallbacks(ticker);
		ticker = null;
	}

	private static void tick() {
		if (!viaWeb || (nowId == null)) {
			stopTicker();
			return;
		}
		String id = nowId;
		int my = seq;
		WebView w = web();
		if (w == null) {
			// sayfa az önce açıldı / yeniden kuruluyor: görünümü birkaç saniye yok olabilir (önceden ikinci bir
			// kurtarma başlıyor, şarkı iki kez baştan açılıyordu)
			if (SystemClock.elapsedRealtime() - openedAt < 10_000) return;
			// Arkadaki sayfa ekran değişiminde kapandı: yeniden kur, şarkıyı kaldığı yerden aç. Kurtarma boşa
			// giderse 10 sn'de bir yeniden denenir (önceden bir kez denenip müzik bir daha çalmıyordu)
			if (++noWebTicks % 10 == 4) recover("sayfa kapanmış");
			return;
		}
		noWebTicks = 0;
		w.evaluateJavascript("window.__yoldaDongu=" + YoldaLoop.one(id) + ";" + STATE_JS, r -> {
			if ((my != seq) || !id.equals(nowId) || !viaWeb) return;
			onState(r, id);
		});
	}

	private static void onState(@Nullable String r, String id) {
		if ((r == null) || r.equals("null")) {
			// sayfa yanıt vermiyor (bellek için kapatılıp yeniden kurulurken boş kaldı): önceden fark edilmiyordu,
			// "sayfa adresi şarkı değil: null" diye müzik bir daha çalmıyordu (araç günlüğü 11 Ara)
			if ((++nullTicks >= 8) && (SystemClock.elapsedRealtime() - startAt > 8000)) {
				nullTicks = 0;
				if (reloads >= 3) giveUp("sayfa yanıt vermiyor");
				else recover("sayfa yanıt vermiyor");
			}
			return;
		}
		nullTicks = 0;
		JSONObject o;
		try {
			o = new JSONObject(r);
		} catch (Exception ex) {
			return;
		}
		String pageId = o.optString("id", "");
		double t = o.optDouble("t", -1);
		double d = o.optDouble("d", 0);
		boolean ended = o.optBoolean("e", false);
		boolean paused = o.optBoolean("p", true);
		if (o.optBoolean("asked", false)) YoldaLog.add("Müzik: \"Hâlâ dinliyor musun?\" onaylandı, çalma sürüyor");
		long now = SystemClock.elapsedRealtime();
		boolean ad = o.optBoolean("ad", false);
		if (o.optBoolean("skipped", false)) YoldaLog.add("Müzik: reklam atlandı");
		if (!paused && (closedAt != 0)) {
			if (now - closedAt < 30_000) { // sayfa ✕'ten sonra yüklendi, kendi başladı
				YoldaLog.add("Müzik: kapatılan şarkı sayfada kendi başladı, durduruldu");
				pausePage();
				webPaused = true;
				lastMoveAt = now;
				return;
			}
			closedAt = 0;
		}
		adPlaying = ad && !paused;
		if (ad) {
			// reklam çalarken şarkı bitti sanılmaz (önceden reklamın sonu sıradakine geçiriyordu: yeni şarkıda yine
			// reklam, şarkı geç başlıyor / atlanıyordu) ve takıldı sanılıp sayfa yeniden yüklenmez
			if (!adShown) {
				adShown = true;
				adAt = now;
				YoldaLog.add("Müzik: reklam çalıyor (" + Math.round(d) + " sn), bitince şarkı başlayacak" + (paused ? " · duruyor" : "")
						+ ((o.optInt("n", 1) > 1) ? " · " + o.optInt("n") + " video" : ""));
				status("Reklam · bitince şarkı başlayacak", false);
			}
			lastMoveAt = now;
			return;
		}
		if (adShown) {
			adShown = false;
			YoldaLog.add("Müzik: reklam bitti (" + ((now - adAt) / 1000) + " sn)");
			status(null, true);
			lastT = -1;
			lastMoveAt = now;
			return; // bu turdaki süre / konum reklamınki olabilir: bir sonraki turda şarkıya bakılır
		}
		boolean settled = now - startAt > 8000;
		YtMusic.Track cur = current();
		if (d <= 0 && (cur != null) && (cur.durationSec() > 0)) d = cur.durationSec();
		webT = t;
		webD = d;
		webPaused = paused;
		webAt = now;
		webId = id;

		// sayfa şarkıda değil, YouTube Music ana sayfasında (ya da başka bir sayfasında): önceden bu fark edilmiyor,
		// müzik sessizce bitiyordu (araç günlüğü 11 Ara: "sayfa adresi şarkı değil: https://music.youtube.com/")
		// Şarkı çalıyorsa ana sayfa adresi sorun değil: sayfa küçük ekrana taşınınca YouTube Music oynatıcıyı alttaki
		// küçük çubuğa indiriyor, adres ana sayfaya dönüyor ama şarkı sürüyor. Önceden bu hata sanılıp çalan şarkı
		// yeniden yükleniyordu (araç günlüğü 11 Ara: denetleyici bırakınca sayfa 8 dk sorunsuz çaldı).
		boolean playingHere = !paused && (t > 0);
		if (pageId.isEmpty() && settled && o.optBoolean("music", false) && !playingHere) {
			if (++homeTicks < 6) return;
			homeTicks = 0;
			if (reloads >= 3) {
				giveUp("YouTube Music şarkıyı açmadı, sayfa hep ana sayfaya dönüyor");
				return;
			}
			recover("sayfa şarkıda değil, ana sayfada");
			return;
		}
		homeTicks = 0;
		if (!pageId.isEmpty() && !pageId.equals(id)) {
			if (!settled) return; // sayfa kurulurken eski adres
			if (!o.optBoolean("music", false)) return; // YouTube'da başka bir şey: releaseYoutube karar verir
			// YouTube Music kendi önerisine geçti (şarkı bitti): bizim listede sıradakine geç
			if (!pageId.equals(lastLoggedOther)) {
				lastLoggedOther = pageId;
				YoldaLog.add("Müzik: site kendi önerisine geçti, listede " + (YoldaLoop.one(id) ? "aynı şarkı açılıyor" : "sıradakine geçiliyor"));
			}
			advance(true, false);
			return;
		}
		boolean one = YoldaLoop.one(id);
		// döngü başa sardı: eski "son sağlam konum" kurtarmada şarkıyı ortasından açmasın
		if (one && (t >= 0) && (t < 5) && (d > 0) && (lastT > d - 6)) goodT = -1;
		if (t >= 0 && Math.abs(t - lastT) > 0.2) {
			lastT = t;
			lastMoveAt = now;
			if ((t >= 1) && !paused) goodT = t;
			// kurtarmadan sonra şarkı düzgün ilerliyor: sayaç sıfırlanır (önceden uzun bir şarkıda birkaç ekran
			// değişimi, sorunsuz çalan şarkıyı "toparlanamadı" diye atlatabiliyordu)
			if ((reloads > 0) && (t > recoverT + 20)) reloads = 0;
		}
		if (songEnded(false, ended, one ? -1 : t, d)) { // döngüde sayfa kendisi başa sarar, son saniyesi kesilmez
			advance(true, true);
			return;
		}
		// duraklatılmışken geçen süre takılma sayılmaz: önceden uzun bir duraklamadan sonra ▶'ye basılınca şarkı
		// hemen "25 sn ilerlemedi" diye baştan yeniden açılıyordu (araç günlüğü 20 Ara)
		if (paused) lastMoveAt = now;
		// Çalması gerekirken 25 sn ilerlemiyor (ağ koptu, sayfa takıldı): kaldığı yerden yeniden yükle
		if (!paused && settled && (now - lastMoveAt > 25_000)) recover("25 sn ilerlemedi");
	}

	/** Sayfa kaç turdur şarkıda değil (ana sayfada) / hiç yanıt vermiyor. */
	private static int homeTicks, nullTicks;

	/**
	 * Uygulamanın oynatıcısında başka bir yayın (TV, radyo) açıldı: sitedeki şarkı durdurulur, denetleyici bırakır.
	 * Önceden müzik hâlâ çalıyor sanılıyordu: ▶ TV yerine sayfadaki şarkıya gidiyordu (araç günlüğü 11 Ara).
	 */
	public static void stopForOther(String what) {
		if (!viaWeb || (nowId == null)) return;
		WebView w = web();
		if (w != null) w.evaluateJavascript(UNLOOP_JS + PAUSE_JS, null);
		viaWeb = false;
		nowId = null;
		seq++;
		stopTicker();
		YoldaNowPlaying.setExternal(null);
		MediaSessionCallback.yoldaSkip = null;
		YoldaLog.add("Müzik: uygulamada " + what + " açıldı, YouTube Music durduruldu");
		status("", true);
	}

	/** Sayfanın şarkıdan ana sayfaya döndüğü son an (0: hiç). */
	private static long homeFailAt;

	static boolean homeSuspect() {
		return (homeFailAt != 0) && (SystemClock.elapsedRealtime() - homeFailAt < 10 * 60_000L);
	}

	/**
	 * YouTube sayfasını sıfırdan kurup şarkıyı orada açar. Araç günlüğü 11 Ara (v2-318): yeni kurulan sayfada
	 * ilk şarkı sorunsuz çaldı; aynı sayfaya sonradan yüklenen şarkılar çalmaya başlayıp birkaç saniye içinde
	 * ana sayfaya döndü, aynı sayfaya yeniden yüklemek de düzeltmedi.
	 */
	private static void freshPage(MainActivityDelegate a, String url) {
		Fragment old = ytFragment(a);
		if (old != null) {
			YoldaLog.add("Müzik: YouTube sayfası sıfırdan kuruluyor");
			me.aap.fermata.ui.view.YoldaTubeInline.restore(); // Pano'daki küçük ekrandaki görüntü sayfasına dönsün
			try {
				a.recreateFragment(old);
			} catch (Throwable ex) {
				Log.e(ex, "YouTube sayfası yeniden kurulamadı");
			}
		}
		openedAt = SystemClock.elapsedRealtime();
		String id = nowId;
		handler().postDelayed(() -> {
			if ((id != null) && id.equals(nowId) && viaWeb) openPage(a, id, url);
		}, (old != null) ? 700 : 0);
	}

	/** Site yolunun şarkıyı açamadığı an (0: hiç). */
	private static long webBrokenAt;

	static boolean webBroken() {
		return (webBrokenAt != 0) && (SystemClock.elapsedRealtime() - webBrokenAt < 10 * 60_000L);
	}

	/**
	 * Şarkı birkaç denemede açılamadı. Doğrudan akış bozuk değilse aynı şarkı onunla denenir; o da bozuksa sonsuz
	 * yeniden yükleme / şarkı atlama yerine durur ve bildirir.
	 */
	private static void giveUp(String why) {
		MainActivityDelegate a0 = act();
		List<YtMusic.Track> q0 = queue;
		int i0 = index;
		if (!directBroken() && (a0 != null) && (q0 != null) && (i0 >= 0) && (i0 < q0.size())) {
			webBrokenAt = SystemClock.elapsedRealtime();
			YoldaLog.add("Müzik: " + why + ", şarkı doğrudan akışla deneniyor");
			stopTicker();
			handler().post(() -> play(a0, q0, i0, false));
			return;
		}
		YoldaLog.add("Müzik: " + why + ", çalma durduruldu");
		viaWeb = false;
		nowId = null;
		seq++;
		stopTicker();
		YoldaNowPlaying.setExternal(null);
		MediaSessionCallback.yoldaSkip = null;
		status("YouTube Music şarkıyı açmadı. Müzik sayfasından yeniden dene.", false);
		MainActivityDelegate a = act();
		if (a != null) YoldaStyle.toast(a.getContext(), "YouTube Music şarkıyı açmadı");
	}

	/** Reklam çalıyor (bu şarkıda) ve başladığı an. */
	private static boolean adShown;
	private static long adAt;

	/**
	 * Kurtarmada şarkının açılacağı saniye. Son okunan konum birden başa düştüyse (sayfa ana sayfaya dönerken /
	 * yeniden kurulurken 0 bildirir) çalarken görülen son sağlam konum kullanılır.
	 */
	static int resumeSec(double last, double good) {
		if ((good >= 1) && (last < 5) && (good - last > 10)) return (int) good;
		return (int) Math.max(0, last);
	}

	/** Şarkı bitti mi (reklamın sonu şarkının sonu sayılmaz). */
	static boolean songEnded(boolean ad, boolean ended, double t, double d) {
		if (ad) return false;
		return ended || ((d > 0) && (t >= d - 1.2));
	}

	/**
	 * @param natural şarkı kendi bitti (false: açılamadı, atlanıyor; döngüde de başka şarkıya geçilir)
	 * @param here    sayfa hâlâ bu şarkıda: yeniden yüklemeden başa sarılabilir
	 */
	private static void advance(boolean natural, boolean here) {
		if (advanced) return;
		List<YtMusic.Track> q = queue;
		if (q == null) return;
		int n = YoldaLoop.nextIndex(q, index);
		if (natural && YoldaLoop.one(nowId) && YoldaLoop.again()) {
			WebView w = web();
			if (here && (w != null) && (YoldaLoop.againCount() == 0)) {
				w.evaluateJavascript("(function(){" + PICK_JS + "if(!v)return 'yok';v.currentTime=0;v.play();return 'bastan';})()",
						r -> YoldaLog.add("Müzik: döngü, şarkı baştan (" + r + ")"));
				lastT = -1;
				goodT = -1;
				lastMoveAt = SystemClock.elapsedRealtime();
				return;
			}
			n = index;
		} else if (!natural && (n == index)) n = index + 1; // tek şarkılık liste döngüde ama şarkı açılmıyor: aynı şarkı durmadan denenmesin
		if (n >= q.size()) {
			extendIfNeeded(q, index);
			return; // liste uzayınca bir sonraki turda geçilir
		}
		advanced = true;
		MainActivityDelegate a = act();
		if (a != null) play(a, q, n, false);
	}

	private static volatile long askedAt;

	/** Oynat'a basıldı, sayfa yeniden açılıyor; ses birkaç saniye içinde gelecek. */
	static boolean opening() {
		return (askedAt != 0) && (SystemClock.elapsedRealtime() - askedAt < 20_000);
	}

	private static void recover(String why) {
		adPlaying = false;
		MainActivityDelegate a = act();
		YtMusic.Track tr = current();
		if (tr == null) return;
		if (a == null) {
			park(why);
			return;
		}
		parked = null;
		// Kullanıcı duraklatmıştı, sonra sayfa bellek için kapandı / ekran yeniden kuruldu: kurtarma şarkıyı sesli
		// açıyordu, duraklatılan müzik kendiliğinden çalıyordu (araç günlüğü 21 Ara 18:31). Oynat'ı bekler.
		boolean ask = why.startsWith("oynat isteği");
		if (!ask && userPaused && webPaused
				&& (why.contains("kapanmış") || why.contains("yanıt vermiyor") || why.contains("yeniden kuruldu"))) {
			if (!pausedHold) {
				pausedHold = true;
				YoldaLog.add("Müzik: " + why + "; şarkı duraklatılmıştı, oynat'a basınca "
						+ resumeSec(lastT, goodT) + ". saniyeden sürecek");
			}
			return;
		}
		pausedHold = false;
		if (ask) { // oynat'a basıldı: sayfa açılana dek düğme yanıtsız sanılmasın
			userPaused = false;
			askedAt = SystemClock.elapsedRealtime();
			me.aap.fermata.ui.view.YoldaStyle.toast(a.getContext(), "Şarkı açılıyor…");
		}
		closedAt = 0;
		if (reloads >= 3) {
			if (reloads++ == 3) YoldaLog.add("Müzik: sayfa toparlanamadı (" + why + "), sıradaki deneniyor");
			lastMoveAt = SystemClock.elapsedRealtime();
			advance(false, false);
			return;
		}
		reloads++;
		lastMoveAt = SystemClock.elapsedRealtime();
		int sec = resumeSec(lastT, goodT);
		recoverT = sec;
		YoldaLog.add("Müzik: " + why + ", şarkı " + sec + ". saniyeden yeniden açılıyor");
		soundFrom = SystemClock.elapsedRealtime();
		// İlk deneme aynı sayfaya yükler; yine kapanmış / yanıtsızsa sayfa sıfırdan kurulur: aynı ölü görünüme
		// yüklemek boşa gidiyor, müzik 40 sn'ye yakın gelmiyordu (araç günlüğü 18 Ara)
		boolean stuck = (reloads >= 2) && (why.contains("yanıt vermiyor") || why.contains("kapanmış"));
		if (why.contains("ana sayfa") || stuck) {
			if (why.contains("ana sayfa")) homeFailAt = SystemClock.elapsedRealtime();
			freshPage(a, watchUrl(tr.id(), sec));
		} else openPage(a, tr.id(), watchUrl(tr.id(), sec));
		forceSound(tr.id());
	}

	// ---- direksiyon / araç önceki-sonraki ----

	/**
	 * Direksiyon ‹ TRACK › ve araç ekranındaki önceki/sonraki: site yolunda çalan şarkıda listede ilerle.
	 * Doğrudan çalan şarkıda (YtMusicItem) sıra öğenin içindedir, oynatıcı kendisi geçer.
	 */
	private static void hookSkip() {
		MediaSessionCallback.yoldaSkip = dir -> {
			if (!viaWeb || (nowId == null) || (queue == null)) return false;
			MainActivityDelegate a = act();
			if (a == null) return false;
			try {
				if (a.getCurrentPlayable() instanceof YtMusicItem) return false;
			} catch (Throwable ignore) {
			}
			List<YtMusic.Track> q = queue;
			int i = (dir > 0) ? YoldaLoop.nextIndex(q, index) : (index + dir);
			if (i < 0) i = 0; // ilk şarkıda "önceki": baştan çal
			if (i >= q.size()) {
				extendIfNeeded(q, index);
				YoldaStyle.toast(a.getContext(), "Sıradaki şarkılar hazırlanıyor");
				return true;
			}
			int to = i;
			handler().post(() -> play(a, q, to, false));
			return true;
		};
	}
}
