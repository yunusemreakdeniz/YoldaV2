package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.ParcelFileDescriptor;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Assume;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.FileInputStream;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;

import me.aap.fermata.R;
import me.aap.fermata.ui.activity.MainActivity;
import me.aap.fermata.ui.activity.MainActivityDelegate;

/**
 * Telefondan araç kumandası. Emülatörde ikinci (araç) etkinlik yok: aynı etkinlik araç hedefi sayılır
 * ({@link YoldaRemote#testCar}). Kumanda boş / saydam açılmaz, telefon görünümüne geçince altta sayfa kalır, seçilen
 * kanal / şarkı / video hedefte açılır. Ekran görüntüleri /data/local/tmp/yolda-ui altına.
 */
@RunWith(AndroidJUnit4.class)
public class YoldaRemoteTest {
	private static final String TAG = "YoldaTest";
	private static final String SHOT_DIR = "/data/local/tmp/yolda-ui";
	private ActivityScenario<MainActivity> scenario;

	@org.junit.Rule
	public final org.junit.rules.Timeout timeout = org.junit.rules.Timeout.seconds(240);

	@Before
	public void start() {
		MainActivityDelegate.skipSetupThisRun = true;
		String pkg = ctx().getPackageName();
		// medya izni verilmezse izin penceresi etkinliği PAUSED bırakır (yeniden kurma testi düşüyordu)
		for (String p : new String[]{"android.permission.READ_EXTERNAL_STORAGE", "android.permission.READ_MEDIA_AUDIO",
				"android.permission.READ_MEDIA_VIDEO", "android.permission.READ_MEDIA_IMAGES", "android.permission.RECORD_AUDIO", "android.permission.POST_NOTIFICATIONS",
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
		Assume.assumeFalse("Bu test telefon ekranında çalışır", onMain(MainActivityDelegate::isCarActivity));
	}

	@After
	public void stop() {
		try {
			onMain(a -> {
				YoldaRemote.resetForTest();
				YoldaRemote.sync(a);
				a.getControlPanel().closePlayer();
				return null;
			});
		} catch (Throwable ignore) {
		}
		YoldaRemote.resetForTest();
		if (scenario != null) scenario.close();
	}

	private YoldaRemote open() {
		onMain(a -> {
			YoldaRemote.testCar = a;
			YoldaRemote.sync(a);
			return null;
		});
		assertTrue("Kumanda açılmalı", waitFor(5000, () -> onMain(a -> YoldaRemote.find(a) != null)));
		waitIdle(600);
		return onMain(YoldaRemote::find);
	}

	/** Kumanda tam ekranı kaplar, zemini opak, başlığı ve çalan satırı dolu (boş ekran yok). */
	@Test
	public void kumandaAcilirBosDegil() {
		open();
		onMain(a -> {
			YoldaRemote r = YoldaRemote.find(a);
			assertNotNull(r);
			View host = a.findViewById(R.id.main_activity);
			assertEquals("Kumanda genişliği", host.getWidth(), r.getWidth());
			assertEquals("Kumanda yüksekliği", host.getHeight(), r.getHeight());
			assertTrue("Kumanda görünür", r.isShown());
			Drawable bg = r.getBackground();
			assertTrue("Zemin opak olmalı", (bg instanceof ColorDrawable cd) && (Color_alpha(cd.getColor()) == 255));
			assertTrue("Başlık görünmeli", hasText(r, "Araç kumandası"));
			assertTrue("Telefon görünümü düğmesi", hasText(r, "Telefon"));
			assertTrue("Çalan satırı dolu", r.nowTitleForTest().length() > 0);
			return null;
		});
		shot("kumanda_muzik");
	}

	/** TV · Radyo sekmesi kanalları listeler, aramayla süzer; dokunulan kanal araçta açılır. */
	@Test
	public void kanalAractaAcilir() {
		YoldaRemote r = open();
		onMain(a -> {
			YoldaRemote.find(a).searchForTest(2, "");
			return null;
		});
		boolean listed = waitFor(20_000, () -> onMain(a -> YoldaRemote.find(a).rowsForTest() > 0));
		Assume.assumeTrue("Kanal listesi yok (TV eklentisi kapalı)", listed);
		int all = onMain(a -> YoldaRemote.find(a).rowsForTest());
		shot("kumanda_tv");
		onMain(a -> {
			YoldaRemote.find(a).searchForTest(2, "trt");
			return null;
		});
		waitIdle(800);
		int trt = onMain(a -> YoldaRemote.find(a).rowsForTest());
		Log.i(TAG, "Kumanda kanallar: " + all + ", 'trt' ile " + trt);
		assertTrue("Arama süzmeli (" + trt + " / " + all + ")", (trt > 0) && (trt <= all));
		assertTrue("İlk kanala dokunulmalı", onMain(a -> YoldaRemote.find(a).clickFirstForTest()));
		assertTrue("Telefonda onay görünmeli", waitFor(5000,
				() -> onMain(a -> YoldaRemote.find(a).sentForTest().toString().contains("araçta açılıyor"))));
		// yayın başlamadan da (CI ağı yavaş) oynatıcıya verildiği "açılan öğe"den görülür
		boolean opened = waitFor(20_000, () -> onMain(a -> {
			me.aap.fermata.media.lib.MediaLib.PlayableItem cur = a.getCurrentPlayable();
			if (cur == null) cur = me.aap.fermata.media.service.MediaSessionCallback.yoldaOpeningItem();
			return (cur != null) && cur.getName().toLowerCase(java.util.Locale.ROOT).contains("trt");
		}));
		Log.i(TAG, "Kumanda: kanal hedefte " + (opened ? "açıldı" : "açılmadı (ağ?)"));
		assertTrue("Seçilen kanal hedef oynatıcıya verilmeli", opened);
		shot("kumanda_tv_acildi");
	}

	/** Şarkı aranır, dokunulan şarkı araçta (hedefte) çalmaya başlar. Ağ yoksa atlanır. */
	@Test
	public void sarkiAractaCalar() {
		open();
		onMain(a -> {
			YoldaRemote.find(a).searchForTest(0, "Tarkan");
			return null;
		});
		boolean found = waitFor(45_000, () -> onMain(a -> YoldaRemote.find(a).rowsForTest() > 0));
		Assume.assumeTrue("Şarkı araması sonuç vermedi (ağ)", found);
		shot("kumanda_sarki_sonuc");
		assertTrue("Şarkı satırlarında indirme düğmesi olmalı", onMain(a -> YoldaRemote.find(a).downloadsForTest() > 0));
		onMain(a -> me.aap.fermata.ui.view.YoldaNowPlaying.hide(a));
		assertTrue(onMain(a -> YoldaRemote.find(a).clickFirstForTest()));
		assertTrue("Şarkı hedefte açılmalı", waitFor(10_000, () -> YoldaMusicPlayer.nowPlayingId() != null));
		assertFalse("Kumandadan seçilen şarkı araçta büyük oynatıcıyı açmamalı", onMain(me.aap.fermata.ui.view.YoldaNowPlaying::isShown));
		assertTrue("Telefonda onay", onMain(a -> YoldaRemote.find(a).sentForTest().toString().contains("araçta çalıyor")));
	}

	/** Video aranır, dokunulan video hedefte YouTube'da açılır. Ağ yoksa atlanır. */
	@Test
	public void videoAractaAcilir() {
		open();
		onMain(a -> {
			YoldaRemote.find(a).searchForTest(1, "haber");
			return null;
		});
		boolean found = waitFor(45_000, () -> onMain(a -> YoldaRemote.find(a).rowsForTest() > 0));
		Assume.assumeTrue("Video araması sonuç vermedi (ağ)", found);
		shot("kumanda_video_sonuc");
		assertTrue(onMain(a -> YoldaRemote.find(a).clickFirstForTest()));
		assertTrue("YouTube hedefte açılmalı", waitFor(10_000,
				() -> onMain(a -> a.getActiveFragmentId() == R.id.youtube_fragment)));
	}

	/** Telefon görünümü: kumanda kalkar, altta sayfa var (boş değil), düğmeyle kumandaya dönülür. */
	@Test
	public void telefonGorunumuBosKalmaz() {
		open();
		onMain(a -> {
			YoldaRemote.dismissForTest(a);
			return null;
		});
		waitIdle(800);
		onMain(a -> {
			assertNull("Kumanda kalkmalı", YoldaRemote.find(a));
			assertTrue("Kumandaya dönüş düğmesi", YoldaRemote.pillShownForTest(a));
			assertTrue("Altta bir sayfa açık olmalı", a.getActiveFragmentId() != 0);
			View body = a.findViewById(R.id.body_layout);
			assertTrue("Sayfa görünür olmalı", (body != null) && body.isShown() && (body.getHeight() > 0));
			return null;
		});
		shot("kumanda_telefon_gorunumu");
		assertTrue(onMain(YoldaRemote::clickPillForTest));
		waitIdle(600);
		onMain(a -> {
			assertNotNull("Kumanda geri gelmeli", YoldaRemote.find(a));
			assertFalse("Düğme kalkmalı", YoldaRemote.pillShownForTest(a));
			return null;
		});
	}

	/** Araç ekranı kopunca kumanda kapanır, düğme de kalmaz. */
	@Test
	public void aracKopuncaKapanir() {
		open();
		onMain(a -> {
			YoldaRemote.testCar = null;
			YoldaRemote.sync(a);
			assertNotNull("Kısa kopmada kumanda kapanmamalı", YoldaRemote.find(a));
			assertTrue("Beklediğini yazmalı", YoldaRemote.find(a).statusForTest().toString().contains("bekleniyor"));
			return null;
		});
		assertTrue("Kumanda kapanmalı", waitFor(YoldaRemote.GRACE_MS + 5000, () -> onMain(a -> YoldaRemote.find(a) == null)));
		onMain(a -> {
			assertFalse("Düğme olmamalı", YoldaRemote.pillShownForTest(a));
			return null;
		});
	}

	/** Araç ekranı kısa süre kaybolup dönünce (tema değişimi, yeniden bağlanma) kumanda aynı kalır, yazı silinmez. */
	@Test
	public void kisaKopmadaKalir() {
		YoldaRemote r = open();
		onMain(a -> {
			YoldaRemote.find(a).searchForTest(YoldaRemote.TAB_TV, "trt");
			YoldaRemote.testCar = null;
			YoldaRemote.sync(a);
			return null;
		});
		waitIdle(2500);
		onMain(a -> {
			YoldaRemote.testCar = a;
			YoldaRemote.sync(a);
			assertTrue("Aynı kumanda sürmeli", YoldaRemote.find(a) == r);
			assertEquals("trt", r.queryForTest());
			assertFalse("Durum yenilenmeli", r.statusForTest().toString().contains("bekleniyor"));
			return null;
		});
	}

	/** Ekran dönünce sekme ve arama kalır; yatayda da her düğme ekranda ve en az 48 dp. */
	@Test
	public void ekranDonunceSurer() {
		open();
		onMain(a -> {
			YoldaRemote.find(a).searchForTest(YoldaRemote.TAB_TV, "trt");
			return null;
		});
		waitIdle(2500);
		String dik = onMain(a -> touches(YoldaRemote.find(a)));
		shot("kumanda_dik");
		scenario.onActivity(a -> a.setRequestedOrientation(android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
		try {
			assertTrue("Yatay düzen kurulmalı", waitFor(12_000, () -> onMain(a -> {
				YoldaRemote r = YoldaRemote.find(a);
				return (r != null) && (r.getWidth() > r.getHeight());
			})));
			waitIdle(3000);
			shot("kumanda_yatay");
			onMain(a -> {
				YoldaRemote r = YoldaRemote.find(a);
				assertEquals("Sekme kalmalı", YoldaRemote.TAB_TV, r.tabNowForTest());
				assertEquals("Yazı kalmalı", "trt", r.queryForTest());
				return null;
			});
			String yan = onMain(a -> touches(YoldaRemote.find(a)));
			assertTrue("Dik: " + dik + " Yatay: " + yan, (dik + yan).isEmpty());
		} finally {
			scenario.onActivity(a -> a.setRequestedOrientation(android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT));
			waitIdle(2500);
			scenario.onActivity(a -> a.setRequestedOrientation(android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED));
		}
	}

	/** Geri tuşu arkadaki sayfayı değil kumandayı ilgilendirir: önce sıra, sonra arama kapanır. */
	@Test
	public void geriTusu() {
		open();
		onMain(a -> {
			int page = a.getActiveFragmentId();
			YoldaRemote r = YoldaRemote.find(a);
			r.searchForTest(YoldaRemote.TAB_TV, "trt");
			r.showQueueForTest();
			a.onBackPressed();
			assertFalse("Önce sıra kapanmalı", r.queueShownForTest());
			assertEquals("trt", r.queryForTest());
			a.onBackPressed();
			assertEquals("Sonra arama temizlenmeli", "", r.queryForTest());
			assertTrue("Kumanda açık kalmalı", YoldaRemote.find(a) == r);
			assertEquals("Arkadaki sayfa değişmemeli", page, a.getActiveFragmentId());
			return null;
		});
	}

	/** 48 dp'den küçük ya da kumandanın dışına taşan düğmeler (kayan listenin içindekiler taşabilir). */
	private static String touches(YoldaRemote r) {
		StringBuilder b = new StringBuilder();
		touches(r, r, r.getResources().getDisplayMetrics().density, false, b);
		return b.toString();
	}

	private static void touches(View v, YoldaRemote root, float d, boolean scrolled, StringBuilder b) {
		if (!v.isShown()) return;
		if ((v != root) && v.isClickable()) {
			String n = (v.getContentDescription() != null) ? v.getContentDescription().toString() : v.getClass().getSimpleName();
			if ((v.getWidth() < 47.5f * d) || (v.getHeight() < 47.5f * d))
				b.append(n).append(' ').append(Math.round(v.getWidth() / d)).append('x').append(Math.round(v.getHeight() / d)).append("; ");
			int[] p = new int[2], q = new int[2];
			v.getLocationOnScreen(p);
			root.getLocationOnScreen(q);
			boolean out = (p[0] < q[0]) || (p[0] + v.getWidth() > q[0] + root.getWidth())
					|| (!scrolled && ((p[1] < q[1]) || (p[1] + v.getHeight() > q[1] + root.getHeight())));
			if (out) b.append(n).append(" ekran dışında; ");
			android.graphics.Rect vis = new android.graphics.Rect();
			if (!scrolled && (!v.getGlobalVisibleRect(vis) || (vis.width() < v.getWidth() - 2) || (vis.height() < v.getHeight() - 2)))
				b.append(n).append(" kesik; ");
		}
		if (!scrolled && (v instanceof android.widget.TextView t) && !(v instanceof android.widget.EditText) && (t.getLayout() != null)
				&& (t.getText().length() < 12) && (t.getLayout().getLineCount() > 0) && (t.getLayout().getEllipsisCount(0) > 0))
			b.append('"').append(t.getText()).append("\" kısalmış; ");
		if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++)
			touches(g.getChildAt(i), root, d, scrolled || (v instanceof android.widget.ScrollView), b);
	}

	/** Etkinlik yeniden kurulunca (tema, dönme) kumanda kendiliğinden yeniden açılır, boş değil. */
	@Test
	public void yenidenKurulunca() {
		open();
		scenario.recreate();
		onMain(a -> {
			YoldaRemote.testCar = a;
			return null;
		});
		assertTrue("Kumanda yeniden açılmalı", waitFor(8000, () -> onMain(a -> YoldaRemote.find(a) != null)));
		waitIdle(600);
		onMain(a -> {
			YoldaRemote r = YoldaRemote.find(a);
			assertTrue("Başlık görünmeli", hasText(r, "Araç kumandası"));
			assertTrue("Tam ekran", r.getHeight() == a.findViewById(R.id.main_activity).getHeight());
			return null;
		});
		shot("kumanda_yeniden");
	}

	/** Çalan kartı: kanal açılınca favoriye eklenir, Favoriler sekmesinde görünür; ses düğmeleri çalışır. */
	@Test
	public void favoriVeSes() {
		open();
		onMain(a -> {
			YoldaRemote.find(a).searchForTest(YoldaRemote.TAB_TV, "trt");
			return null;
		});
		boolean listed = waitFor(20_000, () -> onMain(a -> YoldaRemote.find(a).rowsForTest() > 0));
		Assume.assumeTrue("Kanal listesi yok (TV eklentisi kapalı)", listed);
		assertTrue(onMain(a -> YoldaRemote.find(a).clickFirstForTest()));
		assertTrue("Favori düğmesi görünmeli", waitFor(10_000, () -> onMain(a -> {
			YoldaRemote r = YoldaRemote.find(a);
			r.refreshNow();
			return r.favShownForTest();
		})));
		String vol = onMain(a -> YoldaRemote.find(a).volumeForTest().toString());
		assertTrue("Ses düzeyi yazmalı: " + vol, vol.startsWith("Ses %"));
		onMain(a -> {
			YoldaRemote r = YoldaRemote.find(a);
			r.volumeStepForTest(1);
			r.volumeStepForTest(-1);
			return null;
		});
		Context ctx = ctx();
		int before = YoldaFavs.load(ctx).size();
		boolean wasFav = onMain(a -> {
			String[] e = YoldaFavs.entryOf(curOrOpening(a));
			return (e != null) && YoldaFavs.contains(ctx, e[0], e[2]);
		});
		onMain(a -> {
			YoldaRemote.find(a).toggleFavForTest();
			return null;
		});
		waitIdle(400);
		YoldaDeck.Card added = null;
		for (YoldaDeck.Card c : YoldaFavs.load(ctx)) {
			if (c.title().toLowerCase(java.util.Locale.ROOT).contains("trt")) added = c;
		}
		try {
			if (!wasFav) assertEquals("Favori eklenmeli", before + 1, YoldaFavs.load(ctx).size());
			assertNotNull("TRT favorilerde olmalı", added);
			shot("kumanda_calan");
			String name = added.title();
			onMain(a -> {
				YoldaRemote.find(a).tabForTest(YoldaRemote.TAB_FAVS);
				return null;
			});
			waitIdle(500);
			assertTrue("Favoriler sekmesinde görünmeli", onMain(a -> YoldaRemote.find(a).resultsHaveTextForTest(name)));
			shot("kumanda_favoriler");
		} finally {
			if (!wasFav && (added != null)) YoldaFavs.remove(ctx, added.type(), added.data());
		}
	}

	/** Yol sekmesi: boşken yerler ya da yönerge; yazınca yazının kendisi ilk satırda (ağsız), öneriler sonra. */
	@Test
	public void yolSekmesi() {
		open();
		onMain(a -> {
			YoldaRemote.find(a).tabForTest(YoldaRemote.TAB_NAV);
			return null;
		});
		waitIdle(500);
		assertTrue("Yol sekmesi boş olmamalı", onMain(a -> {
			YoldaRemote r = YoldaRemote.find(a);
			return r.resultsHaveTextForTest("yol tarifi") || r.resultsHaveTextForTest("Yerler") || r.resultsHaveTextForTest("Araçta rota");
		}));
		onMain(a -> {
			YoldaRemote.find(a).searchForTest(YoldaRemote.TAB_NAV, "Kadıköy");
			return null;
		});
		assertTrue("Yazılan yer ilk satırda", waitFor(3000, () -> onMain(a -> YoldaRemote.find(a).resultsHaveTextForTest("“Kadıköy”"))));
		assertTrue("Satır dokunulabilir", onMain(a -> YoldaRemote.find(a).rowsForTest() >= 1));
		shot("kumanda_yol");
		boolean more = waitFor(15_000, () -> onMain(a -> YoldaRemote.find(a).rowsForTest() > 1));
		Log.i(TAG, "Kumanda yol önerileri: " + (more ? "geldi" : "gelmedi (ağ?)"));
		if (more) shot("kumanda_yol_oneriler");
	}

	/** Sıra: çalan şarkı yokken bilgi yazısı; sekmeye dokununca sıradan çıkılır. */
	@Test
	public void siraBosken() {
		open();
		onMain(a -> {
			YoldaRemote r = YoldaRemote.find(a);
			r.showQueueForTest();
			assertTrue(r.queueShownForTest());
			assertTrue("Sıra yok yazısı", r.resultsHaveTextForTest("Sıra yok"));
			r.tabForTest(YoldaRemote.TAB_MUSIC);
			assertFalse("Sekme seçilince sıradan çıkılmalı", r.queueShownForTest());
			return null;
		});
	}

	/** Sesle arama: duyulan yazı kutuya girer ve aranır (emülatörde mikrofon yok: sonuç doğrudan verilir). */
	@Test
	public void sesleAramaSonucuArar() {
		open();
		onMain(a -> {
			YoldaRemote.find(a).tabForTest(YoldaRemote.TAB_TV);
			return null;
		});
		boolean listed = waitFor(20_000, () -> onMain(a -> YoldaRemote.find(a).rowsForTest() > 0));
		Assume.assumeTrue("Kanal listesi yok (TV eklentisi kapalı)", listed);
		int all = onMain(a -> YoldaRemote.find(a).rowsForTest());
		onMain(a -> {
			YoldaRemote.find(a).voiceResult("trt");
			return null;
		});
		waitIdle(500);
		int trt = onMain(a -> YoldaRemote.find(a).rowsForTest());
		assertTrue("Sesle arama süzmeli (" + trt + " / " + all + ")", (trt > 0) && (trt <= all));
	}

	/** Şarkı listesi araçta çalınca sıra görünür, ilerleme çubuğu gelir. Ağ yoksa atlanır. */
	@Test
	public void siraVeIlerleme() {
		open();
		onMain(a -> {
			YoldaRemote.find(a).searchForTest(YoldaRemote.TAB_MUSIC, "Tarkan");
			return null;
		});
		boolean found = waitFor(45_000, () -> onMain(a -> YoldaRemote.find(a).rowsForTest() > 1));
		Assume.assumeTrue("Şarkı araması sonuç vermedi (ağ)", found);
		assertTrue(onMain(a -> YoldaRemote.find(a).clickFirstForTest()));
		Assume.assumeTrue("Şarkı başlamadı (ağ)", waitFor(15_000, () -> YoldaMusicPlayer.nowPlayingId() != null));
		onMain(a -> {
			YoldaRemote.find(a).showQueueForTest();
			return null;
		});
		waitIdle(500);
		assertTrue("Sırada çalan işaretli", onMain(a -> YoldaRemote.find(a).resultsHaveTextForTest("Çalıyor")));
		assertTrue("Sıradaki şarkılar listelenmeli", onMain(a -> YoldaRemote.find(a).rowsForTest() > 0));
		shot("kumanda_sira");
		boolean prog = waitFor(30_000, () -> onMain(a -> {
			YoldaRemote r = YoldaRemote.find(a);
			r.refreshNow();
			return r.progressShownForTest();
		}));
		Log.i(TAG, "Kumanda ilerleme çubuğu: " + (prog ? "göründü" : "görünmedi (şarkı çalmadı?)"));
		if (prog) shot("kumanda_ilerleme");
	}

	/**
	 * Akıcılık: kumanda 2 sn'de bir çalan kartını yeniler, kanal araması her harfte süzer. İkisi de ana iş
	 * parçacığında; süreleri PERF satırı olarak yazılır, sınırı aşarsa test düşer (önceden her yenilemede simgeler
	 * yeniden yükleniyor, favoriler kayıttan okunuyordu).
	 */
	@Test
	public void akicilik() {
		open();
		onMain(a -> {
			YoldaRemote.find(a).refreshNow(); // ısınma
			return null;
		});
		long refreshUs = onMain(a -> {
			YoldaRemote r = YoldaRemote.find(a);
			long t0 = System.nanoTime();
			for (int i = 0; i < 40; i++) r.refreshNow();
			return (System.nanoTime() - t0) / 40 / 1000;
		});
		Log.i(TAG, "PERF kumanda: çalan kartı yenileme " + refreshUs + " µs");
		YoldaLog.add("PERF kumanda: çalan kartı yenileme " + refreshUs + " µs");
		assertTrue("Çalan kartı yenilemesi 12 ms altında olmalı: " + refreshUs + " µs", refreshUs < 12_000);
		onMain(a -> {
			YoldaRemote.find(a).tabForTest(YoldaRemote.TAB_TV);
			return null;
		});
		boolean listed = waitFor(20_000, () -> onMain(a -> YoldaRemote.find(a).rowsForTest() > 0));
		Assume.assumeTrue("Kanal listesi yok (TV eklentisi kapalı)", listed);
		long searchUs = onMain(a -> {
			YoldaRemote r = YoldaRemote.find(a);
			String[] qs = {"t", "tr", "trt", "trt ", "trt 1", "trt", "", "a", "at", ""};
			long t0 = System.nanoTime();
			for (String q : qs) r.searchForTest(YoldaRemote.TAB_TV, q);
			return (System.nanoTime() - t0) / qs.length / 1000;
		});
		Log.i(TAG, "PERF kumanda: kanal araması (harf başına) " + searchUs + " µs");
		YoldaLog.add("PERF kumanda: kanal araması (harf başına) " + searchUs + " µs");
		assertTrue("Kanal araması harf başına 150 ms altında olmalı: " + searchUs + " µs", searchUs < 150_000);
		long tabUs = onMain(a -> {
			YoldaRemote r = YoldaRemote.find(a);
			int[] ts = {YoldaRemote.TAB_FAVS, YoldaRemote.TAB_NAV, YoldaRemote.TAB_TV, YoldaRemote.TAB_MUSIC};
			long t0 = System.nanoTime();
			for (int t : ts) r.tabForTest(t);
			return (System.nanoTime() - t0) / ts.length / 1000;
		});
		Log.i(TAG, "PERF kumanda: sekme değiştirme " + tabUs + " µs");
		YoldaLog.add("PERF kumanda: sekme değiştirme " + tabUs + " µs");
		assertTrue("Sekme değiştirme 150 ms altında olmalı: " + tabUs + " µs", tabUs < 150_000);
	}

	private static me.aap.fermata.media.lib.MediaLib.PlayableItem curOrOpening(MainActivityDelegate a) {
		me.aap.fermata.media.lib.MediaLib.PlayableItem op = me.aap.fermata.media.service.MediaSessionCallback.yoldaOpeningItem();
		return (op != null) ? op : a.getCurrentPlayable();
	}

	// ---- yardımcılar ----

	private static int Color_alpha(int c) {
		return c >>> 24;
	}

	private static boolean hasText(View v, String s) {
		if ((v instanceof TextView t) && t.isShown() && t.getText().toString().contains(s)) return true;
		if (!(v instanceof ViewGroup g)) return false;
		for (int i = 0; i < g.getChildCount(); i++) if (hasText(g.getChildAt(i), s)) return true;
		return false;
	}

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
		AtomicReference<Throwable> fail = new AtomicReference<>();
		scenario.onActivity(act -> {
			try {
				ref.set(fn.apply(MainActivityDelegate.get(act)));
			} catch (Throwable ex) {
				fail.set(ex);
			}
		});
		Throwable f = fail.get();
		if (f instanceof RuntimeException re) throw re;
		if (f instanceof Error er) throw er;
		if (f != null) throw new RuntimeException(f);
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
		InstrumentationRegistry.getInstrumentation().waitForIdleSync();
		try {
			Thread.sleep(ms);
		} catch (InterruptedException ignore) {
		}
		InstrumentationRegistry.getInstrumentation().waitForIdleSync();
	}

	private static Context ctx() {
		return InstrumentationRegistry.getInstrumentation().getTargetContext();
	}
}
