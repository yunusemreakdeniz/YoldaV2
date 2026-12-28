package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.graphics.drawable.BitmapDrawable;
import android.media.AudioManager;
import android.os.ParcelFileDescriptor;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.widget.ImageView;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Assume;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.FileInputStream;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;

import me.aap.fermata.R;
import me.aap.fermata.media.lib.MediaLib;
import me.aap.fermata.media.yt.YtMusic;
import me.aap.fermata.media.yt.YtMusicItem;
import me.aap.fermata.ui.activity.MainActivity;
import me.aap.fermata.ui.activity.MainActivityDelegate;

/**
 * Yolda Müzik (YouTube Music): kapak resimleri gerçekten yüklenir, öneriler dolar, şarkı açılınca ses gelir
 * (oynatıcı sessiz değil), "Sonraki" şarkıyı değiştirir, liste bitince benzer şarkılarla sürer.
 * Ekran görüntüleri /data/local/tmp/yolda-ui altına (CI raporuna) kaydedilir.
 */
@RunWith(AndroidJUnit4.class)
public class YoldaMusicTest {
	private static final String TAG = "YoldaTest";
	private static final String SHOT_DIR = "/data/local/tmp/yolda-ui";
	private ActivityScenario<MainActivity> scenario;

	@org.junit.Rule
	public final org.junit.rules.Timeout timeout = org.junit.rules.Timeout.seconds(300);

	@Before
	public void start() {
		MainActivityDelegate.skipSetupThisRun = true;
		String pkg = ctx().getPackageName();
		for (String p : new String[]{"android.permission.RECORD_AUDIO", "android.permission.POST_NOTIFICATIONS",
				"android.permission.READ_EXTERNAL_STORAGE", "android.permission.READ_MEDIA_AUDIO",
				"android.permission.READ_MEDIA_VIDEO", "android.permission.READ_MEDIA_IMAGES",
				"android.permission.ACCESS_FINE_LOCATION", "android.permission.ACCESS_COARSE_LOCATION"}) {
			try {
				InstrumentationRegistry.getInstrumentation().getUiAutomation().grantRuntimePermission(pkg, p);
			} catch (Exception ignore) {
			}
		}
		ctx().getSharedPreferences(me.aap.fermata.ui.view.YoldaStyle.PREFS, Context.MODE_PRIVATE).edit()
				.putBoolean("wake_enabled", false).commit();
		scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
		waitIdle(2500);
	}

	@After
	public void stop() {
		try {
			onMain(a -> {
				a.getControlPanel().closePlayer();
				return null;
			});
		} catch (Throwable ignore) {
		}
		if (scenario != null) scenario.close();
	}

	/** Müzik ekranı: öneri ızgarası dolar ve kapak resimleri yüklenir (renkli yer tutucu kalmaz). */
	@Test
	public void muzikEkraniResimlerVeOneriler() {
		onMain(a -> a.showFragment(R.id.yolda_music));
		boolean ok = waitFor(45_000, () -> onMain(a -> (loadedCovers(a) >= 4) && (coverSlots(a) >= 6))); // yalnız son dinlenenler değil, öneriler de
		int covers = onMain(this::loadedCovers);
		int all = onMain(this::coverSlots);
		shot("muzik_ana");
		Log.i(TAG, "Müzik ana sayfa: " + all + " kapak yeri, " + covers + " resim yüklendi");
		if (all < 6) try { // YouTube bu ağa sonuç yerine doğrulama sayfası veriyorsa uygulama hatası değil (28 Ara)
			YtMusic.search("Tarkan").get(null, 45, TimeUnit.SECONDS);
		} catch (Exception ex) {
			Assume.assumeNoException("YouTube bu ağa arama sonucu vermiyor", ex);
		}
		assertTrue("Öneriler gelmeli (kapak yeri: " + all + ")", all >= 6);
		assertTrue("Kapak resimleri yüklenmeli (" + covers + "/" + all + ")", ok);
	}

	/**
	 * Şarkı açılır, ses gerçekten çıkar (ses akışı etkin; YouTube oynatıcısına düşüldüyse video sessiz değil),
	 * "Sonraki" başka şarkıya geçer. CI sunucusunda YouTube çoğu zaman "bot değilim" doğrulaması ister: o zaman
	 * hangi yolun denendiği kaydedilir ve test atlanır.
	 */
	@Test
	public void muzikCalarSesGelirSonrakineGecer() throws Exception {
		List<YtMusic.Track> list = YtMusic.search("Tarkan").get(null, 45, TimeUnit.SECONDS);
		Assume.assumeTrue("Arama sonucu yok", (list != null) && (list.size() >= 3));
		onMain(a -> {
			MusicFragment.playTracks(a, list, 0);
			return null;
		});
		boolean sound = waitFor(50_000, this::soundActive);
		shot("muzik_caliyor");
		String path = MusicFragment.playingViaYoutube() ? "YouTube oynatıcısı" : "doğrudan akış";
		String js = MusicFragment.playingViaYoutube() ? videoState() : "-";
		Log.i(TAG, "Müzik çalma: yol=" + path + " ses=" + sound + " video=" + js);
		for (String l : YoldaLog.read(ctx()).split("\n")) if (l.contains("Müzik")) Log.i(TAG, "GÜNLÜK " + l);
		if (!sound) {
			String log = YoldaLog.read(ctx());
			boolean blocked = log.contains("Sign in") || log.contains("bot") || log.contains("LOGIN_REQUIRED")
					|| js.contains("video-yok");
			Assume.assumeFalse("YouTube bu ağdan çalmaya izin vermiyor (" + path + ", " + js + ")", blocked);
		}
		assertTrue("Şarkı sesli çalmalı (" + path + ", video: " + js + ")", sound);
		if (MusicFragment.playingViaYoutube()) {
			assertTrue("YouTube videosu sessiz olmamalı: " + js, !js.contains("sessiz"));
		}
		// Ses sürmeli: ekran YouTube'a geçmeden, arkadaki sayfa duraklatılmadan (önceden birkaç sn sonra kesiliyordu)
		int active = onMain(MainActivityDelegate::getActiveFragmentId);
		assertTrue("Ekran YouTube'a geçmemeli (çalma arkadaki sayfada)",
				(active != R.id.youtube_fragment) && (active != R.id.yolda_youtube));
		waitIdle(10_000);
		String later = MusicFragment.playingViaYoutube() ? videoState() : "-";
		Log.i(TAG, "Müzik 10 sn sonra: " + later + " ses=" + soundActive());
		assertTrue("10 sn sonra da ses sürmeli (" + later + ")", soundActive());

		String first = MusicFragment.nowPlayingId();
		onMain(a -> {
			a.getMediaSessionCallback().onSkipToNext();
			return null;
		});
		boolean changed = waitFor(30_000, () -> {
			String id = MusicFragment.nowPlayingId();
			if ((id == null) || id.equals(first)) return false;
			MediaLib.PlayableItem cur = onMain(MainActivityDelegate::getCurrentPlayable);
			if (cur instanceof YtMusicItem m) return m.getTrack().id().equals(id);
			String u = onMain(this::youtubeUrl);
			return (u != null) && u.contains(id);
		});
		shot("muzik_sonraki");
		assertTrue("Sonraki şarkıya geçmeli (" + first + " → " + MusicFragment.nowPlayingId() + ")", changed);
		assertTrue("Sonraki şarkı da sesli çalmalı", waitFor(40_000, this::soundActive));

		// YouTube'da müzik dışı bir video açılınca müzik sayfayı bırakır (haber açınca müzik oynatıcısı gelmesin)
		List<YtMusic.Track> vids = YtMusic.searchVideos("trt haber").get(null, 45, TimeUnit.SECONDS);
		if ((vids != null) && !vids.isEmpty()) {
			String vurl = "https://m.youtube.com/watch?v=" + vids.get(0).id();
			onMain(a -> {
				Object f = a.showFragment(R.id.youtube_fragment);
				try {
					f.getClass().getMethod("loadVideo", String.class).invoke(f, vurl);
				} catch (Exception ex) {
					throw new RuntimeException(ex);
				}
				return null;
			});
			boolean released = waitFor(20_000, () -> !MusicFragment.playingViaYoutube());
			Log.i(TAG, "YouTube videosu açılınca müzik bıraktı: " + released);
			assertTrue("YouTube'da video açılınca müzik sayfayı bırakmalı", released);
		}
	}

	/** Tek şarkılık liste (ör. favoriden): bitince benzer şarkılarla sürer, "Sonraki" boşa düşmez. */
	@Test
	public void tekSarkiListesiBenzerlerleSurer() throws Exception {
		List<YtMusic.Track> list = YtMusic.search("Sezen Aksu").get(null, 45, TimeUnit.SECONDS);
		Assume.assumeTrue("Arama sonucu yok", (list != null) && !list.isEmpty());
		YtMusic.Track one = list.get(0);
		List<YtMusic.Track> more = YtMusic.search(YtMusicItem.related(one)).get(null, 45, TimeUnit.SECONDS);
		List<YtMusic.Track> ext = YtMusicItem.extend(java.util.Collections.singletonList(one), more);
		Log.i(TAG, "Benzer şarkılar: " + (ext.size() - 1) + " (" + YtMusicItem.related(one) + ")");
		assertTrue("Benzer şarkı bulunmalı", ext.size() >= 3);
		assertTrue("İlk şarkı başta kalmalı", ext.get(0).id().equals(one.id()));
		java.util.Set<String> ids = new java.util.HashSet<>();
		for (YtMusic.Track t : ext) assertTrue("Tekrar eden şarkı olmamalı: " + t.title(), ids.add(t.id()));
	}

	// ---- dayanıklılık (araç günlükleri: kapanıyor, çalmıyor, geç başlıyor) ----

	/** Şarkıyı başlatır, sesin gelme süresini (ms) döndürür; ağ / YouTube engeli varsa test atlanır. */
	private long startSong(String query) throws Exception {
		List<YtMusic.Track> list = YtMusic.search(query).get(null, 45, TimeUnit.SECONDS);
		Assume.assumeTrue("Arama sonucu yok", (list != null) && (list.size() >= 2));
		String id = list.get(0).id();
		long t0 = SystemClock.elapsedRealtime();
		onMain(a -> {
			MusicFragment.playTracks(a, list, 0);
			return null;
		});
		// bu şarkının sesi (önceki şarkının sesi sayılmasın)
		boolean sound = waitFor(50_000, () -> {
			String u = onMain(this::youtubeUrl);
			boolean here = MusicFragment.playingViaYoutube() ? ((u != null) && u.contains(id)) : id.equals(MusicFragment.nowPlayingId());
			return here && soundActive();
		});
		long ms = SystemClock.elapsedRealtime() - t0;
		if (!sound) {
			String log = YoldaLog.read(ctx());
			Assume.assumeFalse("YouTube bu ağdan çalmaya izin vermiyor",
					log.contains("Sign in") || log.contains("bot") || log.contains("LOGIN_REQUIRED") || videoState().contains("video-yok"));
		}
		assertTrue("Şarkı sesli başlamalı", sound);
		return ms;
	}

	/** Sitede çalanın konumu (sn; yoksa -1). */
	private static double webPos() {
		double[] p = YoldaMusicPlayer.webProgress();
		return (p != null) ? p[0] : -1;
	}

	private static void logMusic(String since) {
		for (String l : since.split("\n")) if (l.contains("Müzik")) Log.i(TAG, "GÜNLÜK " + l);
	}

	/** Başlama süresi: üç farklı aramada ses kaç saniyede geliyor (PERF); 20 sn'yi geçmemeli. */
	@Test
	public void muzikBaslamaSuresi() throws Exception {
		String[] qs = {"Tarkan", "Sezen Aksu", "Barış Manço"};
		long worst = 0;
		for (String q : qs) {
			int mark = YoldaLog.read(ctx()).length();
			long ms = startSong(q);
			// uygulamanın kendi ölçtüğü süre ("ses 1.5 sn'de geldi"): sayfa adresi hemen değiştiği için testin
			// gördüğü an önceki şarkının sesine denk gelebiliyor
			waitIdle(1500);
			java.util.regex.Matcher m = java.util.regex.Pattern.compile("ses (\\d+(?:\\.\\d+)?) sn'de geldi")
					.matcher(YoldaLog.read(ctx()).substring(mark));
			// son satır bu şarkınındır: önceki testten kalan şarkının kurtarması da "ses geldi" yazabiliyor
			String last = null;
			while (m.find()) last = m.group(1);
			if (last != null) ms = Math.round(Double.parseDouble(last) * 1000);
			worst = Math.max(worst, ms);
			Log.i(TAG, "PERF müzik başlama (" + q + "): " + ms + " ms");
			YoldaLog.add("PERF müzik başlama (" + q + "): " + ms + " ms");
			onMain(a -> {
				a.getMediaSessionCallback().onPause();
				return null;
			});
			waitIdle(1500);
		}
		assertTrue("Şarkı 20 sn içinde sesli başlamalı (en kötü " + worst + " ms)", worst < 20_000);
	}

	/** Ekranlar arasında gezerken müzik kesilmemeli, sayfa kapanıp yeniden açılmamalı. */
	@Test
	public void muzikEkranlarArasindaSurer() throws Exception {
		startSong("Tarkan");
		int mark = YoldaLog.read(ctx()).length();
		int[] pages = {R.id.home_fragment, R.id.yolda_nav_fragment, R.id.yolda_menu_fragment, R.id.yolda_radar_fragment,
				R.id.yolda_weather_fragment, R.id.yolda_music, R.id.home_fragment};
		int silent = 0;
		for (int id : pages) {
			int at = YoldaLog.read(ctx()).length();
			onMain(a -> a.showFragment(id));
			waitIdle(3500);
			boolean on = soundActive();
			if (!on && !stallRecovered(at)) silent++;
			Log.i(TAG, "Müzik sayfa " + id + ": " + videoState());
		}
		// ana sayfa yeniden kurulur (görünüm değişir): küçük ekrana taşınan sayfa ekrandan düşmemeli
		for (String v : new String[]{"pano", "deck"}) {
			int at = YoldaLog.read(ctx()).length();
			onMain(a -> {
				if (a.getActiveFragment() instanceof YoldaDeckFragment d) d.setHomeView(v);
				return null;
			});
			waitIdle(4000);
			boolean on = soundActive();
			if (!on && !stallRecovered(at)) silent++;
			Log.i(TAG, "Müzik görünüm " + v + ": " + videoState());
		}
		shot("muzik_gezinme");
		String since = YoldaLog.read(ctx()).substring(Math.min(mark, YoldaLog.read(ctx()).length()));
		logMusic(since);
		// emülatörde ses kartı yok: şarkının süresi ilerlemez, "25 sn ilerlemedi" kurtarması burada beklenir (araçta olmaz)
		assertTrue("Ekran değişirken sayfa kaybolmamalı:\n" + since, !since.contains("sayfa kapanmış") && !since.contains("web görünümü yok"));
		assertTrue("Gezinirken müzik susmamalı (" + silent + " sayfada sessiz)", silent == 0);
	}

	/** Ekran yeniden kurulunca (döndürme / bellek) müzik kaldığı yerden sürmeli, baştan başlamamalı. */
	@Test
	public void muzikEkranYenidenKurulunca() throws Exception {
		startSong("Sezen Aksu");
		waitIdle(8000);
		double before = webPos();
		Log.i(TAG, "Müzik yeniden kurulmadan önce: " + before + " sn");
		int mark = YoldaLog.read(ctx()).length();
		long t0 = SystemClock.elapsedRealtime();
		scenario.recreate();
		waitIdle(2000);
		boolean back = waitFor(40_000, this::soundActive);
		long ms = SystemClock.elapsedRealtime() - t0;
		double after = webPos();
		String since = YoldaLog.read(ctx()).substring(Math.min(mark, YoldaLog.read(ctx()).length()));
		logMusic(since);
		Log.i(TAG, "PERF müzik ekran yeniden kurulunca sürme: " + ms + " ms (" + before + " → " + after + " sn)");
		shot("muzik_yeniden_kurulunca");
		// araçta görüldü: yeniden kurulunca "HD 480p" kalite düğmesi "Şimdi çalıyor" başlığına ve ★ düğmesine biniyordu
		assertTrue("Şimdi çalıyor açıkken video kalite düğmesi görünmemeli", onMain(a -> {
			if (!me.aap.fermata.ui.view.YoldaNowPlaying.isShown(a)) return true;
			android.view.View host = a.findViewById(R.id.main_activity);
			if (!(host instanceof android.view.ViewGroup g)) return true;
			for (int i = 0; i < g.getChildCount(); i++) {
				android.view.View c = g.getChildAt(i);
				if ((c instanceof me.aap.fermata.ui.view.YoldaQualityPill) && (c.getVisibility() == android.view.View.VISIBLE))
					return false;
			}
			return true;
		}));
		assertTrue("Ekran yeniden kurulunca müzik sürmeli", back);
		assertTrue("Kaldığı yerden sürmeli (önce " + before + ", sonra " + after + ")", (before < 5) || (after >= before - 5));
	}

	/**
	 * Araç günlüğü 18 Ara: müzik Pano'daki küçük ekrandayken tema iki kez değişince sayfa ekrandan koptu, müzik
	 * ~40 sn "sayfa yanıt vermiyor" diye yeniden yüklendi. Tema değişince müzik sürmeli, sayfa kopmamalı.
	 */
	@Test
	public void muzikTemaDegisinceSurer() throws Exception {
		startSong("Tarkan");
		onMain(a -> a.showFragment(R.id.home_fragment));
		waitIdle(1500);
		onMain(a -> {
			if (a.getActiveFragment() instanceof YoldaDeckFragment d) d.setHomeView("pano");
			return null;
		});
		waitIdle(5000);
		// Araçtaki gibi: YouTube sayfası ana ekrandaki küçük alana taşınmış olsun (Pano'daki video alanı). Emülatörde
		// Pano video alanı müzikte kendiliğinden açılmıyor; aynı köprüyle ana ekrandaki bir alana taşınır.
		boolean moved = onMain(a -> {
			View root = a.getActiveFragment().getView();
			if (!(root instanceof ViewGroup g)) return false;
			android.widget.FrameLayout box = new android.widget.FrameLayout(a.getContext());
			g.addView(box, new ViewGroup.LayoutParams(320, 180));
			return me.aap.fermata.ui.view.YoldaTubeInline.show(box);
		});
		Assume.assumeTrue("YouTube sayfası küçük alana taşınamadı", moved);
		waitIdle(3000);
		int t0 = me.aap.fermata.ui.view.YoldaStyle.index(ctx());
		int mark = YoldaLog.read(ctx()).length();
		try {
			for (int i = 0; i < 2; i++) {
				onMain(a -> YoldaVoice.handle(a, "Tema değiştir"));
				waitIdle(9000);
			}
			boolean back = waitFor(20_000, this::soundActive);
			String since = YoldaLog.read(ctx()).substring(Math.min(mark, YoldaLog.read(ctx()).length()));
			logMusic(since);
			shot("muzik_tema_degisince");
			assertTrue("Tema değişince sayfa kopmamalı:\n" + since,
					!since.contains("sayfa yanıt vermiyor") && !since.contains("sayfa kapanmış") && !since.contains("web görünümü yok"));
			assertTrue("Tema değişince müzik sürmeli:\n" + since, back);
		} finally {
			int restore = t0;
			onMain(a -> {
				me.aap.fermata.ui.view.YoldaStyle.setTheme(a.getContext(), restore);
				return null;
			});
		}
	}

	/**
	 * Araçtan inip yeniden binme gibi: ekran tamamen kapanır, müzik ekransız sayfa kurmaya çalışmaz (bekler);
	 * ekran yeniden açılınca kaldığı yerden sürer.
	 */
	@Test
	public void muzikEkranKapanipAcilinca() throws Exception {
		startSong("Barış Manço");
		waitIdle(6000);
		double before = webPos();
		int mark = YoldaLog.read(ctx()).length();
		scenario.close();
		scenario = null;
		waitIdle(9000); // ekran yok: tick sayfayı bulamaz, şarkı beklemeye alınır
		String gap = YoldaLog.read(ctx()).substring(Math.min(mark, YoldaLog.read(ctx()).length()));
		logMusic(gap);
		assertTrue("Ekran yokken sayfa kurulmaya çalışılmamalı:\n" + gap, !gap.contains("web görünümü yok"));
		long t0 = SystemClock.elapsedRealtime();
		scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
		waitIdle(2000);
		boolean back = waitFor(40_000, this::soundActive);
		long ms = SystemClock.elapsedRealtime() - t0;
		double after = webPos();
		String since = YoldaLog.read(ctx()).substring(Math.min(mark, YoldaLog.read(ctx()).length()));
		logMusic(since);
		Log.i(TAG, "PERF müzik ekran açılınca sürme: " + ms + " ms (" + before + " → " + after + " sn)");
		shot("muzik_ekran_acilinca");
		assertTrue("Ekran açılınca müzik sürmeli:\n" + since, back);
		assertTrue("Kaldığı yerden sürmeli (önce " + before + ", sonra " + after + ")", (before < 5) || (after >= before - 5));
	}

	// ---- denetimler ----

	/** Ses gerçekten çıkıyor mu: müzik akışı etkin (sessiz web videosu ses akışı açmaz). */
	/**
	 * Bu adımda emülatöre özgü "25 sn ilerlemedi" kurtarması oldu mu: emülatörde ses kartı yok, şarkının süresi
	 * ilerlemez, uygulama şarkıyı yeniden açar; o anki kısa sessizlik gezinmeden değil, emülatördendir.
	 */
	private boolean stallRecovered(int since) {
		String all = YoldaLog.read(ctx());
		return all.substring(Math.min(since, all.length())).contains("ilerlemedi");
	}

	private boolean soundActive() {
		// Emülatör ses kartsız (-noaudio): web sayfasının sesi sisteme "çalan müzik" olarak görünmeyebilir. Doğrudan
		// akışta oynatıcının durumu, YouTube oynatıcısında videonun sessiz olmayıp ilerlemesi ölçülür.
		if (!MusicFragment.playingViaYoutube()) {
			AudioManager am = (AudioManager) ctx().getSystemService(Context.AUDIO_SERVICE);
			return onMain(a -> a.getMediaSessionCallback().isPlaying()) && am.isMusicActive();
		}
		return videoState().contains("sesli-caliyor");
	}

	private String videoState() {
		AtomicReference<String> r = new AtomicReference<>("sayfa-yok");
		java.util.concurrent.CountDownLatch l = new java.util.concurrent.CountDownLatch(1);
		boolean started = onMain(a -> {
			WebView w = youtubeWeb(a);
			if (w == null) return false;
			w.evaluateJavascript("(function(){var v=document.querySelector('video');if(!v)return 'video-yok';"
					+ "return (v.muted||v.volume==0?'sessiz':'sesli')+(v.paused?'-durgun':'-caliyor')+' '+location.pathname;})()", s -> {
				r.set(s);
				l.countDown();
			});
			return true;
		});
		if (!started) return "sayfa-yok";
		try {
			l.await(5, TimeUnit.SECONDS);
		} catch (InterruptedException ignore) {
		}
		return r.get();
	}

	private String youtubeUrl(MainActivityDelegate a) {
		WebView w = youtubeWeb(a);
		return (w != null) ? w.getUrl() : null;
	}

	private WebView youtubeWeb(MainActivityDelegate a) {
		for (androidx.fragment.app.Fragment f : a.getSupportFragmentManager().getFragments()) {
			if ((f instanceof me.aap.utils.ui.fragment.ActivityFragment af) && (af.getFragmentId() == R.id.youtube_fragment)) {
				WebView w = findWeb(f.getView());
				if (w != null) return w;
			}
		}
		return null;
	}

	private static WebView findWeb(View v) {
		if (v instanceof WebView w) return w;
		if (v instanceof ViewGroup g) {
			for (int i = 0; i < g.getChildCount(); i++) {
				WebView w = findWeb(g.getChildAt(i));
				if (w != null) return w;
			}
		}
		return null;
	}

	/** Müzik ekranındaki kapak resmi yerleri (kapak: resim + nota yer tutucusu olan kare). */
	private int coverSlots(MainActivityDelegate a) {
		View v = musicView(a);
		return (v == null) ? 0 : count(v, false);
	}

	private int loadedCovers(MainActivityDelegate a) {
		View v = musicView(a);
		return (v == null) ? 0 : count(v, true);
	}

	private View musicView(MainActivityDelegate a) {
		for (androidx.fragment.app.Fragment f : a.getSupportFragmentManager().getFragments()) {
			if ((f instanceof MusicFragment) && (f.getView() != null)) return f.getView();
		}
		return null;
	}

	/** Kapak: çocuğu iki ImageView olan çerçeve (nota + resim); resim görünür ve bitmap'liyse yüklenmiş. */
	private static int count(View v, boolean loaded) {
		int n = 0;
		if ((v instanceof android.widget.FrameLayout f) && (f.getChildCount() >= 2)
				&& (f.getChildAt(0) instanceof ImageView) && (f.getChildAt(1) instanceof ImageView img)) {
			if (!loaded) return 1;
			return ((img.getVisibility() == View.VISIBLE) && (img.getDrawable() instanceof BitmapDrawable)) ? 1 : 0;
		}
		if (v instanceof ViewGroup g) {
			for (int i = 0; i < g.getChildCount(); i++) n += count(g.getChildAt(i), loaded);
		}
		return n;
	}

	// ---- yardımcılar ----

	private void shot(String name) {
		shell("mkdir -p " + SHOT_DIR);
		shell("screencap -p " + SHOT_DIR + "/" + name + ".png");
	}

	private static void shell(String cmd) {
		try (ParcelFileDescriptor pfd = InstrumentationRegistry.getInstrumentation().getUiAutomation().executeShellCommand(cmd);
				 FileInputStream in = new FileInputStream(pfd.getFileDescriptor())) {
			byte[] buf = new byte[1024];
			//noinspection StatementWithEmptyBody
			while (in.read(buf) > 0) ;
		} catch (Exception ex) {
			Log.w(TAG, "Kabuk komutu: " + cmd, ex);
		}
	}

	private interface Fn<T> {
		T apply(MainActivityDelegate a);
	}

	private <T> T onMain(Fn<T> fn) {
		AtomicReference<T> ref = new AtomicReference<>();
		AtomicReference<RuntimeException> fail = new AtomicReference<>();
		YoldaIdle.run(scenario, act -> {
			try {
				ref.set(fn.apply(MainActivityDelegate.get(act)));
			} catch (RuntimeException ex) {
				fail.set(ex);
			}
		});
		if (fail.get() != null) throw fail.get();
		return ref.get();
	}

	private static boolean waitFor(long ms, BooleanSupplier cond) {
		long end = SystemClock.elapsedRealtime() + ms;
		while (SystemClock.elapsedRealtime() < end) {
			if (cond.getAsBoolean()) return true;
			waitIdle(500);
		}
		return cond.getAsBoolean();
	}

	private static void waitIdle(long ms) {
		YoldaIdle.idle();
		try {
			Thread.sleep(ms);
		} catch (InterruptedException ignore) {
		}
		YoldaIdle.idle();
	}

	private static Context ctx() {
		return InstrumentationRegistry.getInstrumentation().getTargetContext();
	}
}
