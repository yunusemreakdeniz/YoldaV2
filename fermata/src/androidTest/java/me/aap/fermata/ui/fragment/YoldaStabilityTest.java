package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.Application;
import android.content.ComponentCallbacks2;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.ParcelFileDescriptor;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;

import me.aap.fermata.R;
import me.aap.fermata.media.lib.MediaLib;
import me.aap.fermata.ui.activity.MainActivity;
import me.aap.fermata.ui.activity.MainActivityDelegate;

/**
 * Dayanıklılık: rastgele dokunma testinin (monkey) denemediği, araçta gerçekten yaşanan durumlar. Her sayfa
 * ekran yeniden kurulunca, bellek azalınca, arka plana gidip gelince, internet yokken, tema / yazı boyu / yön
 * değişince ve art arda hızlı geçişlerde çökmeden, donmadan ayakta kalmalı. Her testte ana iş parçacığı
 * ölçülür (en uzun takılma) ve uygulama günlüğünde "ÇÖKME" satırı aranır.
 */
@RunWith(AndroidJUnit4.class)
public class YoldaStabilityTest {
	private static final String TAG = "YoldaTest";
	private static final String SHOT_DIR = "/data/local/tmp/yolda-ui";
	/** Android 5 sn takılmada "yanıt vermiyor" der; emülatör yavaş, ekran kurulumu 2-3 sn sürebiliyor: 4 sn sınır. */
	private static final long MAX_STALL_MS = 4000;
	private static final int[] PAGES = {R.id.home_fragment, R.id.yolda_music, R.id.yolda_channels_fragment,
			R.id.yolda_nav_fragment, R.id.yolda_menu_fragment, R.id.yolda_radar_fragment, R.id.yolda_weather_fragment,
			R.id.yolda_trip_fragment, R.id.yolda_contacts_fragment, R.id.yolda_park_fragment, R.id.yolda_fuel_fragment,
			R.id.yolda_pharmacy_fragment, R.id.yolda_nearby_fragment, R.id.yolda_notes_fragment,
			R.id.yolda_history_fragment, R.id.yolda_info_fragment, R.id.yolda_status_fragment, R.id.yolda_eq_fragment, R.id.yolda_card_fragment};

	private ActivityScenario<MainActivity> scenario;
	private int logMark;
	private Watchdog dog;
	/** Test interneti / görünüm ayarlarını değiştirdi (sonunda geri alınacak). */
	private boolean netChanged;
	private boolean uiChanged;

	@org.junit.Rule
	public final org.junit.rules.Timeout timeout = org.junit.rules.Timeout.seconds(600);

	@Before
	public void start() {
		MainActivityDelegate.skipSetupThisRun = true;
		String pkg = ctx().getPackageName();
		// izinlerin hepsi önceden verilir: izin penceresi ekranın önüne geçip etkinliği duraklatıyordu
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
		logMark = YoldaLog.read(ctx()).length();
		scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
		waitIdle(2500);
		dog = new Watchdog();
	}

	@After
	public void stop() {
		if (dog != null) dog.stop();
		// testin değiştirdiği cihaz ayarları geri alınır. Yalnız değiştiren testte: değişmeyen ayarı "geri almak" da
		// ekranı yeniden kurduruyor, sonraki testin açılışında test aracı ekranın izini kaybediyordu.
		if (netChanged) {
			shell("cmd connectivity airplane-mode disable");
			shell("svc wifi enable");
			shell("svc data enable");
		}
		if (uiChanged) {
			shell("cmd uimode night no");
			shell("settings put system font_scale 1.0");
			shell("settings put system user_rotation 0");
		}
		if (netChanged || uiChanged) waitIdle(4000);
		try {
			onMain(a -> {
				a.getControlPanel().closePlayer();
				return null;
			});
		} catch (Throwable ignore) {
		}
		if (scenario != null) scenario.close();
	}

	// ---- testler ----

	/** Her sayfada ekran yeniden kurulur (döndürme / bellek için Android'in kapatıp açması): sayfa geri gelmeli. */
	@Test
	public void herSayfaEkranYenidenKurulunca() {
		List<String> bad = new ArrayList<>();
		for (int id : PAGES) {
			String name = name(id);
			onMain(a -> a.showFragment(id));
			waitIdle(1200);
			scenario.recreate();
			// açılış bekçisi 2,5 sn'de bakar: aynı oturumda yeniden kurulan ekranın sayfası korunmalı
			waitIdle(3500);
			if (!pageUp()) bad.add(name);
			Integer now = onMain(a -> a.getActiveFragmentId());
			if ((now == null) || (now != id)) bad.add(name + " → " + ((now == null) ? "yok" : name(now)) + " açıldı");
			Log.i(TAG, "Dayanıklılık yeniden kurma: " + name + " → " + (pageUp() ? "tamam" : "SAYFA YOK")
					+ " · açık sayfa " + ((now == null) ? "yok" : name(now)));
		}
		shot("dayaniklilik_yeniden_kurma");
		finish("Ekran yeniden kurulunca sayfa gelmeli: " + bad, bad.isEmpty());
	}

	/** Bellek azaldı uyarıları (tüm düzeyler) her sayfada: gizli sayfalar boşaltılır, uygulama düşmez. */
	@Test
	public void bellekAzalinca() {
		int[] levels = {ComponentCallbacks2.TRIM_MEMORY_RUNNING_MODERATE, ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW,
				ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL, ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN,
				ComponentCallbacks2.TRIM_MEMORY_BACKGROUND, ComponentCallbacks2.TRIM_MEMORY_MODERATE,
				ComponentCallbacks2.TRIM_MEMORY_COMPLETE};
		List<String> bad = new ArrayList<>();
		for (int id : PAGES) {
			onMain(a -> a.showFragment(id));
			waitIdle(800);
			for (int lv : levels) {
				onMain(a -> {
					Application app = (Application) a.getContext().getApplicationContext();
					app.onTrimMemory(lv);
					return null;
				});
			}
			onMain(a -> {
				((Application) a.getContext().getApplicationContext()).onLowMemory();
				return null;
			});
			waitIdle(800);
			if (!pageUp()) bad.add(name(id));
		}
		// sistemin kendi uyarısı da (sahte değil, gerçek yol)
		shell("am send-trim-memory " + ctx().getPackageName() + " RUNNING_CRITICAL");
		waitIdle(1500);
		// boşaltılan sayfalar yeniden açılabilmeli
		for (int id : PAGES) {
			onMain(a -> a.showFragment(id));
			waitIdle(500);
			if (!pageUp()) bad.add(name(id) + " (sonra)");
		}
		finish("Bellek azalınca sayfalar ayakta kalmalı: " + bad, bad.isEmpty());
	}

	/** Arka plana gidip gelme (araç ekranı kapanıp açılır, telefona bakılır): 3 tur, her sayfada. */
	@Test
	public void arkaPlanaGidipGelince() {
		List<String> bad = new ArrayList<>();
		for (int round = 0; round < 3; round++) {
			for (int id : PAGES) {
				onMain(a -> a.showFragment(id));
				waitIdle(300);
				scenario.moveToState(Lifecycle.State.CREATED);
				waitIdle(round == 0 ? 600 : 150);
				scenario.moveToState(Lifecycle.State.RESUMED);
				waitIdle(400);
				if (!pageUp()) bad.add(name(id) + " (tur " + (round + 1) + ")");
			}
		}
		finish("Arka plandan dönünce sayfa gelmeli: " + bad, bad.isEmpty());
	}

	/**
	 * İnternet yokken (tünel, çekmeyen yol): her sayfa açılır, TV kanalı ve müzik denenir, hava / yakıt / eczane /
	 * radar istekleri hata verir; uygulama düşmemeli, donmamalı. İnternet gelince yeniden çalışmalı.
	 */
	@Test
	public void internetYokken() {
		MediaLib.PlayableItem ch = channel("TRT 1");
		netChanged = true;
		shell("cmd connectivity airplane-mode enable");
		shell("svc wifi disable");
		shell("svc data disable");
		waitIdle(2500);
		List<String> bad = new ArrayList<>();
		for (int id : PAGES) {
			onMain(a -> a.showFragment(id));
			waitIdle(1500);
			if (!pageUp()) bad.add(name(id));
		}
		if (ch != null) {
			onMain(a -> {
				a.getBody().playItem(ch);
				return null;
			});
			waitIdle(6000);
		}
		onMain(a -> a.showFragment(R.id.yolda_music));
		waitIdle(3000);
		shot("dayaniklilik_internet_yok");
		shell("cmd connectivity airplane-mode disable");
		shell("svc wifi enable");
		shell("svc data enable");
		waitIdle(5000);
		for (int id : new int[]{R.id.home_fragment, R.id.yolda_weather_fragment, R.id.yolda_music}) {
			onMain(a -> a.showFragment(id));
			waitIdle(1500);
			if (!pageUp()) bad.add(name(id) + " (internet gelince)");
		}
		finish("İnternet yokken sayfalar ayakta kalmalı: " + bad, bad.isEmpty());
	}

	private void net(boolean on) {
		netChanged = true;
		shell("cmd connectivity airplane-mode " + (on ? "disable" : "enable"));
		shell("svc wifi " + (on ? "enable" : "disable"));
		shell("svc data " + (on ? "enable" : "disable"));
	}

	private boolean playing() {
		return Boolean.TRUE.equals(onMain(a -> a.getMediaSessionCallback().isPlaying()));
	}

	/**
	 * Tünel: radyo çalarken internet kesilir, yayın düşer, "İnternet bekleniyor" yazar; internet gelince kendiliğinden
	 * sürer. Beklerken durdurulan yayın ise internet gelince çalmaya başlamaz.
	 */
	@Test
	public void tuneldenCikincaRadyoSurer() {
		MediaLib.PlayableItem r = channel("TRT FM");
		org.junit.Assume.assumeTrue("TRT FM yok", r != null);
		onMain(a -> {
			a.getBody().playItem(r);
			return null;
		});
		org.junit.Assume.assumeTrue("yayın bu ağdan açılmadı", waitFor(30_000, this::playing));
		waitIdle(5000);
		for (boolean stop : new boolean[]{false, true}) {
			net(false);
			assertTrue("Yayın kesilince internet beklenmeli (durdur=" + stop + ")", waitFor(150_000,
					me.aap.fermata.media.service.MediaSessionCallback::yoldaNetWaiting));
			onMain(a -> {
				me.aap.fermata.ui.view.YoldaNowPlaying.open(a);
				return null;
			});
			waitIdle(1500);
			shot("tunel_internet_bekleniyor");
			if (stop) {
				onMain(a -> {
					a.getMediaSessionCallback().onStop();
					return null;
				});
			}
			net(true);
			if (stop) {
				waitIdle(20_000);
				assertTrue("Durdurulan yayın kendiliğinden başlamamalı", !playing());
			} else {
				assertTrue("İnternet gelince radyo sürmeli", waitFor(90_000, this::playing));
				waitIdle(5000);
				shot("tunel_sonrasi");
			}
		}
		finish("Tünel", true);
	}

	/** Tünel, TV: kanal çalarken internet kesilir; internet gelince aynı kanal görüntüsüyle birlikte kendiliğinden döner. */
	@Test
	public void tuneldenCikincaTvSurer() {
		MediaLib.PlayableItem r = channel("TRT 1");
		org.junit.Assume.assumeTrue("TRT 1 yok", r != null);
		onMain(a -> {
			a.getBody().playItem(r);
			return null;
		});
		org.junit.Assume.assumeTrue("yayın bu ağdan açılmadı", waitFor(30_000, this::playing));
		waitIdle(8000);
		net(false);
		assertTrue("TV kesilince internet beklenmeli", waitFor(150_000,
				me.aap.fermata.media.service.MediaSessionCallback::yoldaNetWaiting));
		boolean told = false;
		for (int k = 0; (k < 60) && !told; k++) { // yazı görünürken yakalansın (boşta bekleme yok: canlandırma sürerken uzuyor)
			sleep(200);
			told = Boolean.TRUE.equals(onMain(a -> {
				View t = a.findViewById(R.id.main_activity).findViewWithTag("yolda_toast");
				return (t instanceof android.widget.TextView tv) && tv.isShown()
						&& tv.getText().toString().contains("İnternet bekleniyor") && (tv.getAlpha() > 0.8f);
			}));
		}
		assertTrue("Siyah ekranda neden beklendiği yazmalı", told);
		shot("tunel_tv_bekleniyor");
		net(true);
		assertTrue("İnternet gelince TV sürmeli", waitFor(90_000, this::playing));
		String id = onMain(a -> (a.getCurrentPlayable() == null) ? "yok" : a.getCurrentPlayable().getName());
		assertTrue("Aynı kanal dönmeli: " + id, r.getName().equals(id));
		assertTrue("Görüntü de gelmeli", waitFor(30_000, () -> Boolean.TRUE.equals(onMain(a -> {
			var e = a.getMediaSessionCallback().getEngine();
			return (e != null) && (e.getVideoWidth() > 0);
		}))));
		waitIdle(6000);
		shot("tunel_tv_sonrasi");
		finish("Tünel TV", true);
	}

	/** Gece/gündüz teması, büyük yazı, yatay/dikey: her biri ekranı yeniden kurar, her sayfada denenir. */
	@Test
	public void temaYaziVeYonDegisince() {
		String[][] steps = {{"cmd uimode night yes"}, {"settings put system font_scale 1.3"},
				{"settings put system accelerometer_rotation 0", "settings put system user_rotation 1"},
				{"cmd uimode night no", "settings put system font_scale 1.0", "settings put system user_rotation 0"}};
		List<String> bad = new ArrayList<>();
		int[] some = {R.id.home_fragment, R.id.yolda_music, R.id.yolda_channels_fragment, R.id.yolda_nav_fragment,
				R.id.yolda_radar_fragment, R.id.yolda_weather_fragment, R.id.yolda_menu_fragment, R.id.yolda_fuel_fragment};
		uiChanged = true;
		for (String[] step : steps) {
			for (String c : step) shell(c);
			waitIdle(3000);
			for (int id : some) {
				onMain(a -> a.showFragment(id));
				waitIdle(700);
				if (!pageUp()) bad.add(name(id) + " (" + step[step.length - 1] + ")");
			}
		}
		finish("Tema / yazı / yön değişince sayfalar gelmeli: " + bad, bad.isEmpty());
	}

	/**
	 * Uzun sürüş gibi: tüm sayfalar 12 tur hızla gezilir. Bellek her turda büyümemeli (sızıntı → araçta "bellek
	 * yetmedi" kapanması, 10 Ara günlüğü), ana iş parçacığı takılmamalı. Önbellekler 2. ile 6. tur arasında bir kez
	 * dolup aynı tavanda (~220 MB) kalıyor; hangi turda dolduğu koşudan koşuya değişir. Bu yüzden ilk altı turun
	 * tavanı ile son turlar karşılaştırılır: çöp iyice toplanınca fark 4 MB (2 Oca, üç koşu);
	 * tur başına 4 MB'lık sızıntı yakalanır (eskiden 15 MB).
	 */
	@Test
	public void uzunGezintideBellekSizmaz() {
		long first = 0;
		long last = Long.MAX_VALUE;
		StringBuilder log = new StringBuilder();
		for (int round = 0; round < 12; round++) {
			for (int id : PAGES) {
				onMain(a -> a.showFragment(id));
				waitIdle(250);
			}
			onMain(a -> a.showFragment(R.id.home_fragment));
			waitIdle(1500);
			for (int k = 0; k < 3; k++) { // tek toplama, sonlandırıcıda bekleyen görselleri bırakmaya yetmiyor
				Runtime.getRuntime().gc();
				System.runFinalization();
				sleep(200);
			}
			android.os.Debug.MemoryInfo mi = new android.os.Debug.MemoryInfo();
			android.os.Debug.getMemoryInfo(mi);
			long used = mi.getTotalPss() / 1024;
			Log.i(TAG, "PERF bellek tur " + (round + 1) + ": " + used + " MB " + mi.getMemoryStats());
			log.append(' ').append(used);
			if (round < 6) first = Math.max(first, used);
			else if (round >= 10) last = Math.min(last, used); // son iki turun küçüğü: tek bir geç toplama sayılmaz
		}
		YoldaLog.add("PERF bellek:" + log + " MB");
		finish("Bellek turdan tura büyümemeli (ilk 6 turun tavanı " + first + " MB, sonda " + last + " MB):" + log, last - first < 20);
	}

	/**
	 * Telefon elde çevrilirken yerel bellek (görseller) turdan tura büyümemeli: 27 Ara günlüğünde bu
	 * sırada 200 → 357 MB oldu.
	 */
	@Test
	public void donerkenBellekSismez() {
		uiChanged = true;
		long first = 0, last = 0, waste = 0;
		StringBuilder log = new StringBuilder();
		shell("settings put system accelerometer_rotation 0");
		onMain(a -> a.showFragment(R.id.home_fragment));
		for (int round = 0; round < 10; round++) {
			shell("settings put system user_rotation " + (((round & 1) == 0) ? 1 : 0));
			waitIdle(2500);
			sleep(5000); // uygulama eski görselleri kendisi toplar
			long hot = android.os.Debug.getNativeHeapAllocatedSize() >> 20; // çöp toplanmadan: kullanıcının gördüğü
			for (int k = 0; k < 3; k++) {
				Runtime.getRuntime().gc();
				System.runFinalization();
				sleep(200);
			}
			last = android.os.Debug.getNativeHeapAllocatedSize() >> 20;
			if (round == 3) first = last;
			waste = Math.max(waste, hot - last);
			log.append(' ').append(hot).append('/').append(last);
		}
		Log.i(TAG, "PERF dönerken yerel bellek (çöp öncesi/sonrası MB):" + log + " · toplam " + usedMb() + " MB");
		finish("Dönerken bellek büyümemeli, eski görseller birikmemeli:" + log, (last - first < 30) && (waste < 20));
	}

	/**
	 * Ekran art arda yeniden kurulunca (araç bağlanıp koparken, tema / yön değişince) eski ekranlar bellekten
	 * silinmeli: tam koşuda bu sırada bellek 453 → 594 MB çıktı (25 Ara). Yaşayan eski ekran sayısı doğrudan sayılır.
	 */
	@Test
	public void ekranYenidenKuruluncaEskisiBirakilir() {
		List<java.lang.ref.WeakReference<Object>> old = new ArrayList<>();
		int[] some = {R.id.home_fragment, R.id.yolda_music, R.id.yolda_channels_fragment, R.id.yolda_weather_fragment};
		long first = 0;
		long last = 0;
		int alive = 0;
		for (int round = 0; round < 12; round++) {
			int id = some[round % some.length];
			onMain(a -> a.showFragment(id));
			waitIdle(1000);
			YoldaIdle.run(scenario, act -> old.add(new java.lang.ref.WeakReference<>(act)));
			scenario.recreate();
			waitIdle(2500);
			long used = usedMb();
			if (round == 3) first = used;
			last = used;
			Object[] cur = new Object[1];
			YoldaIdle.run(scenario, act -> cur[0] = act);
			for (int k = 0; k < 4; k++) {
				Runtime.getRuntime().gc();
				System.runFinalization();
				sleep(300);
			}
			StringBuilder who = new StringBuilder();
			alive = 0;
			for (int i = 0; i < old.size(); i++) {
				Object o = old.get(i).get();
				if ((o == null) || (o == cur[0])) continue;
				alive++;
				who.append(i + 1).append(' ');
			}
			Log.i(TAG, "PERF ekran yeniden kurma tur " + (round + 1) + ": " + used + " MB (Java " + javaMb() + " MB) · yaşayan eski ekran "
					+ alive + " [" + who.toString().trim() + "]");
		}
		if (alive > 2) try { // kimin tuttuğunu bulmak için
			String dump = ctx().getExternalFilesDir(null) + "/ekran_sizinti.hprof";
			android.os.Debug.dumpHprofData(dump);
			for (String cmd : new String[]{"mkdir -p /data/local/tmp/yolda-ui",
					"cp " + dump + " /data/local/tmp/yolda-ui/ekran_sizinti.hprof"}) {
				android.os.ParcelFileDescriptor fd = InstrumentationRegistry.getInstrumentation().getUiAutomation()
						.executeShellCommand(cmd);
				try (java.io.InputStream in = new android.os.ParcelFileDescriptor.AutoCloseInputStream(fd)) {
					while (in.read() >= 0) continue;
				}
			}
		} catch (Throwable ex) {
			Log.i(TAG, "Döküm alınamadı: " + ex);
		}
		finish("Eski ekranlar bırakılmalı: yaşayan " + alive + " (4. tur " + first + " MB, 12. tur " + last + " MB)", alive <= 2);
	}

	/**
	 * YouTube sayfası art arda yeniden kurulunca (müzik kurtarma, araç bağlanması, ekran yeniden kurulumu) eski web
	 * görünümleri yok edilmeli. Hiç destroy() edilmiyorlardı: telefonda uygulama 560 MB'ta "bellek yetmedi" ile
	 * kapatıldı (araç günlüğü 22 Ara 23:38).
	 */
	@Test
	public void youtubeSayfasiYenidenKuruluncaBellekSizmaz() {
		onMain(a -> a.showFragment(R.id.youtube_fragment));
		waitIdle(4000);
		long first = 0;
		long last = 0;
		for (int round = 0; round < 8; round++) {
			onMain(a -> {
				for (Fragment fr : a.getSupportFragmentManager().getFragments()) {
					if ((fr instanceof me.aap.utils.ui.fragment.ActivityFragment af) && (af.getFragmentId() == R.id.youtube_fragment)
							&& (fr.getView() != null)) {
						a.recreateFragment(fr);
						break;
					}
				}
				return null;
			});
			waitIdle(3000);
			long used = usedMb();
			Log.i(TAG, "PERF youtube sayfası bellek tur " + (round + 1) + ": " + used + " MB (Java " + javaMb() + " MB)");
			if (round == 1) first = used;
			last = used;
		}
		onMain(a -> a.showFragment(R.id.home_fragment));
		YoldaLog.add("PERF youtube sayfası bellek: 2. tur " + first + " MB → 8. tur " + last + " MB");
		finish("YouTube sayfası yeniden kurulunca bellek büyümemeli (2. tur " + first + " MB, 8. tur " + last + " MB)",
				last - first < 80);
	}

	/**
	 * Uzun sürüşte kanal kanal gezmek: her geçişte eski oynatıcı ve ses efektleri bırakılmalı. Dayanıklılık koşusunda
	 * hızlı kanal geçişinde yerel bellek 155 → 232 MB çıktı (23 Ara); turdan tura büyüyorsa sızıntıdır.
	 */
	@Test
	public void kanalDegistikceBellekSizmaz() {
		List<MediaLib.PlayableItem> chs = new ArrayList<>();
		for (String n : new String[]{"TRT 1", "Show TV", "Kanal D", "TRT Haber"}) {
			MediaLib.PlayableItem c = channel(n);
			if (c != null) chs.add(c);
		}
		org.junit.Assume.assumeTrue("Kanal listesi yok", chs.size() >= 2);
		long first = 0;
		long last = 0;
		for (int round = 0; round < 6; round++) {
			for (MediaLib.PlayableItem c : chs) {
				onMain(a -> {
					a.getBody().playItem(c);
					return null;
				});
				sleep(2500);
			}
			waitIdle(1500);
			long used = usedMb();
			Log.i(TAG, "PERF kanal geçişi bellek tur " + (round + 1) + ": " + used + " MB (Java " + javaMb() + " MB)");
			if (round == 1) first = used;
			last = used;
		}
		onMain(a -> {
			me.aap.fermata.media.service.MediaSessionCallback cb = a.getMediaSessionCallback();
			if (cb != null) cb.onStop();
			return null;
		});
		YoldaLog.add("PERF kanal geçişi bellek: 2. tur " + first + " MB → 6. tur " + last + " MB");
		finish("Kanal geçişlerinde bellek turdan tura büyümemeli (2. tur " + first + " MB, 6. tur " + last + " MB)",
				last - first < 80);
	}

	/**
	 * Uzun listelerde gezmek: yüzlerce kapak / logo yüklenir. Görsel önbelleği yumuşak başvuruluydu; piksel verisi yerel
	 * bellekte durduğu, Java belleği dolmadığı için hiç bırakılmıyor, yerel bellek sürüş boyunca büyüyordu (araç günlüğü
	 * 23 Ara: 568 → 706 MB). ~150 MB'lık görsel yüklenir; bırakıldıktan sonra bellekte en çok 60 MB kalmalı.
	 */
	@Test
	public void kapaklarBellekteBirikmez() throws Exception {
		java.io.File f = new java.io.File(ctx().getCacheDir(), "bellek_kapak.png");
		android.graphics.Bitmap src = android.graphics.Bitmap.createBitmap(600, 600, android.graphics.Bitmap.Config.ARGB_8888);
		src.eraseColor(0xFF884422);
		try (java.io.FileOutputStream out = new java.io.FileOutputStream(f)) {
			src.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out);
		}
		src.recycle();
		MediaLib lib = onMain(MainActivityDelegate::getLib);
		String base = android.net.Uri.fromFile(f).toString();
		android.graphics.Bitmap one = lib.getBitmap(base + "?i=ilk", true, true).get(20, java.util.concurrent.TimeUnit.SECONDS);
		org.junit.Assert.assertNotNull("Görsel yüklenmeli", one);
		int each = one.getAllocationByteCount();
		one = null;
		int n = Math.min(2500, (150 << 20) / each);
		long before = nativeMb();
		long run = System.nanoTime();
		for (int i = 0; i < n; i++) {
			org.junit.Assert.assertNotNull(lib.getBitmap(base + "?i=" + run + "_" + i, true, true).get(20, java.util.concurrent.TimeUnit.SECONDS));
		}
		long kept = nativeMb() - before;
		YoldaLog.add("PERF kapak önbelleği: " + n + " görsel × " + (each >> 10) + " KB, yerel bellekte kalan " + kept + " MB");
		finish("Kapaklar bellekte birikmemeli: " + n + " görselden kalan " + kept + " MB (en çok 60)", kept <= 60);
	}

	/**
	 * Müzik çalarken YouTube sayfası küçük ekrana (Pano / bekleme saati) taşınır. Sayfa o sırada kapanınca web görünümü
	 * kendi ağacında aranıp bulunamıyor, yok edilmeden bellekte kalıyordu.
	 */
	@Test
	public void kucukEkrandakiYoutubeSayfasiBirakilir() {
		onMain(a -> a.showFragment(R.id.youtube_fragment));
		waitIdle(4000);
		onMain(a -> a.showFragment(R.id.home_fragment));
		waitIdle(1000);
		List<View> pages = new ArrayList<>();
		android.widget.FrameLayout box = onMain(a -> {
			android.widget.FrameLayout b = new android.widget.FrameLayout(a.getContext());
			((android.app.Activity) a.getContext()).addContentView(b, new android.view.ViewGroup.LayoutParams(300, 200));
			return b;
		});
		for (int i = 0; i < 3; i++) {
			boolean moved = false;
			for (int go = 0; !moved && (go < 3); go++) { // emülatörde bellek azalınca gizli sayfa bilerek boşaltılıyor: yeniden açılıp denenir
				if (go > 0) {
					onMain(a -> a.showFragment(R.id.youtube_fragment));
					waitIdle(4000);
					onMain(a -> a.showFragment(R.id.home_fragment));
					waitIdle(300);
				}
				moved = Boolean.TRUE.equals(onMain(a -> {
				var h = me.aap.fermata.ui.view.YoldaTubeInline.host;
				if ((h == null) || !me.aap.fermata.ui.view.YoldaTubeInline.show(box)) return false;
				pages.add(h.page());
				for (Fragment fr : a.getSupportFragmentManager().getFragments()) {
					if ((fr instanceof me.aap.utils.ui.fragment.ActivityFragment af) && (af.getFragmentId() == R.id.youtube_fragment)) {
						a.recreateFragment(fr);
						break;
					}
				}
				return true;
				}));
			}
			assertTrue("YouTube sayfası küçük alana taşınabilmeli (tur " + i + ")", moved);
			waitIdle(1000);
			onMain(a -> a.showFragment(R.id.youtube_fragment));
			waitIdle(3000);
			onMain(a -> a.showFragment(R.id.home_fragment));
			waitIdle(500);
		}
		int alive = 0;
		for (View v : pages) {
			try {
				if (!Boolean.TRUE.equals(v.getClass().getMethod("yoldaIsDestroyed").invoke(v))) alive++;
			} catch (Exception ex) {
				throw new AssertionError(ex);
			}
		}
		YoldaLog.add("PERF küçük ekrandaki YouTube: " + pages.size() + " kapanan sayfadan bellekte kalan " + alive);
		finish("Kapanan YouTube sayfaları yok edilmeli: " + pages.size() + " sayfadan " + alive + " tanesi kaldı", alive == 0);
	}

	/** Art arda hızlı dokunuş: kanallar arasında 150 ms'de bir geçiş, sayfalar arasında 80 ms'de bir. */
	@Test
	public void hizliArtArdaGecis() {
		List<MediaLib.PlayableItem> chs = new ArrayList<>();
		for (String n : new String[]{"TRT 1", "Show TV", "Kanal D", "Star TV", "ATV", "TRT Haber"}) {
			MediaLib.PlayableItem c = channel(n);
			if (c != null) chs.add(c);
		}
		for (int i = 0; i < 18 && !chs.isEmpty(); i++) {
			MediaLib.PlayableItem c = chs.get(i % chs.size());
			onMain(a -> {
				a.getBody().playItem(c);
				return null;
			});
			sleep(150);
		}
		waitIdle(4000);
		for (int i = 0; i < 3; i++) {
			for (int id : PAGES) {
				onMain(a -> a.showFragment(id));
				sleep(80);
			}
		}
		waitIdle(2000);
		boolean up = pageUp();
		finish("Hızlı geçişlerden sonra sayfa ayakta olmalı", up);
	}

	// ---- denetim ----

	/** Sonuç: kendi koşulu + ana iş parçacığı takılmadı + günlükte çökme yok. */
	private void finish(String msg, boolean ok) {
		long stall = dog.stop();
		String log = YoldaLog.read(ctx());
		String since = log.substring(Math.min(logMark, log.length()));
		List<String> crashes = new ArrayList<>();
		for (String l : since.split("\n")) if (l.contains("ÇÖKME") || l.contains("Araç açılış hatası")) crashes.add(l);
		Log.i(TAG, "PERF ana iş parçacığı en uzun takılma: " + stall + " ms");
		for (String l : crashes) Log.e(TAG, "GÜNLÜK " + l);
		assertTrue(msg, ok);
		assertTrue("Uygulama günlüğünde çökme var:\n" + String.join("\n", crashes), crashes.isEmpty());
		assertTrue("Ana iş parçacığı " + stall + " ms takıldı (en çok " + MAX_STALL_MS + ")", stall <= MAX_STALL_MS);
	}

	/** Etkin sayfa var, görünümü ekranda. */
	private boolean pageUp() {
		try {
			Boolean r = onMain(a -> {
				Fragment f = (Fragment) a.getActiveFragment();
				View v = (f != null) ? f.getView() : null;
				return (v != null) && v.isAttachedToWindow();
			});
			return Boolean.TRUE.equals(r);
		} catch (Throwable ex) {
			Log.w(TAG, "Sayfa denetlenemedi", ex);
			return false;
		}
	}

	private static String name(int id) {
		try {
			return ctx().getResources().getResourceEntryName(id);
		} catch (Exception ex) {
			return String.valueOf(id);
		}
	}

	/** Ana iş parçacığını 100 ms'de bir yoklar; en uzun gecikmeyi tutar. */
	private static final class Watchdog {
		private final Handler main = new Handler(Looper.getMainLooper());
		private final AtomicLong worst = new AtomicLong();
		private volatile boolean on = true;
		private final Thread th;

		Watchdog() {
			th = new Thread(() -> {
				while (on) {
					long t0 = SystemClock.uptimeMillis();
					java.util.concurrent.CountDownLatch l = new java.util.concurrent.CountDownLatch(1);
					main.post(l::countDown);
					try {
						l.await();
					} catch (InterruptedException ex) {
						return;
					}
					long d = SystemClock.uptimeMillis() - t0;
					if (d > worst.get()) worst.set(d);
					try {
						Thread.sleep(100);
					} catch (InterruptedException ex) {
						return;
					}
				}
			}, "yolda-bekci");
			th.setDaemon(true);
			th.start();
		}

		long stop() {
			on = false;
			return worst.get();
		}
	}

	// ---- yardımcılar ----

	private static long usedMb() {
		android.os.Debug.MemoryInfo mi = new android.os.Debug.MemoryInfo();
		Runtime.getRuntime().gc();
		android.os.Debug.getMemoryInfo(mi);
		return mi.getTotalPss() / 1024;
	}

	/** Yerel yığında ayrılmış bellek (bitmap pikselleri burada); çöp toplandıktan sonra. */
	/** Bellek bekçisi eşiği aşınca gerçekten boşaltmalı: gizli web sayfası ve görseller bırakılır, ekrandaki sayfa kalır. */
	@Test
	public void bellekBekcisiBosaltir() throws Exception {
		onMain(a -> a.showFragment(R.id.youtube_fragment));
		waitIdle(4000);
		onMain(a -> a.showFragment(R.id.home_fragment));
		waitIdle(1000);
		java.io.File f = new java.io.File(ctx().getCacheDir(), "bellek_bekci.png");
		android.graphics.Bitmap src = android.graphics.Bitmap.createBitmap(600, 600, android.graphics.Bitmap.Config.ARGB_8888);
		try (java.io.FileOutputStream out = new java.io.FileOutputStream(f)) {
			src.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out);
		}
		MediaLib lib = onMain(MainActivityDelegate::getLib);
		String base = android.net.Uri.fromFile(f).toString();
		for (int i = 0; i < 20; i++) {
			lib.getBitmap(base + "?b=" + System.nanoTime(), true, true).get(20, java.util.concurrent.TimeUnit.SECONDS);
		}
		var cache = me.aap.fermata.FermataApplication.get().getBitmapCache();
		assertTrue("Önbellek dolu olmalı", cache.heldMb() > 0);
		YoldaMemWatch.relieve(500);
		sleep(1500);
		int held = cache.heldMb();
		boolean hidden = Boolean.TRUE.equals(onMain(a -> {
			for (Fragment fr : a.getSupportFragmentManager().getFragments()) {
				if ((fr instanceof me.aap.utils.ui.fragment.ActivityFragment af) && (af.getFragmentId() == R.id.youtube_fragment)) return true;
			}
			return false;
		}));
		sleep(9000);
		String log = YoldaLog.read(ctx());
		assertTrue("Ekrandaki sayfa kalmalı", Boolean.TRUE.equals(onMain(a -> a.getActiveFragmentId() == R.id.home_fragment)));
		assertTrue("Sonuç günlüğe yazılmalı: " + log, log.contains("Bellek boşaltıldı: 500 → "));
		assertTrue("Görseller bırakılmalı, kalan " + held + " MB", held <= 5);
		finish("Gizli YouTube sayfası bırakılmalı", !hidden);
	}

	/** Uygulama ekrandan çekilince gizli web sayfası ve görseller bırakılır; dönünce ana sayfa yerinde ve YouTube yeniden açılır. */
	@Test
	public void arkaPlandaBosaltir() {
		long old = YoldaMemWatch.HIDDEN_MS;
		YoldaMemWatch.HIDDEN_MS = 1500;
		try {
			onMain(a -> a.showFragment(R.id.youtube_fragment));
			waitIdle(4000);
			onMain(a -> a.showFragment(R.id.home_fragment));
			waitIdle(1000);
			scenario.moveToState(androidx.lifecycle.Lifecycle.State.CREATED); // ekrandan çekildi
			long end = android.os.SystemClock.elapsedRealtime() + 25_000;
			String log = "";
			while (!log.contains("Arka planda bellek boşaltıldı: ") && (android.os.SystemClock.elapsedRealtime() < end)) {
				sleep(1000);
				log = YoldaLog.read(ctx());
			}
			scenario.moveToState(androidx.lifecycle.Lifecycle.State.RESUMED);
			waitIdle(2000);
			assertTrue("Arka planda boşaltma günlüğe yazılmalı", log.contains("Arka planda bellek boşaltıldı: "));
			assertTrue("Gizli YouTube sayfası bırakılmalı", Boolean.TRUE.equals(onMain(a -> {
				for (Fragment fr : a.getSupportFragmentManager().getFragments())
					if ((fr instanceof me.aap.utils.ui.fragment.ActivityFragment af) && (af.getFragmentId() == R.id.youtube_fragment)) return false;
				return a.getActiveFragmentId() == R.id.home_fragment;
			})));
			onMain(a -> a.showFragment(R.id.youtube_fragment));
			waitIdle(3000);
			assertTrue("YouTube yeniden açılmalı", Boolean.TRUE.equals(onMain(a -> a.getActiveFragmentId() == R.id.youtube_fragment)));
		} finally {
			YoldaMemWatch.HIDDEN_MS = old;
		}
	}

	/** Pil: masada duran telefonda GPS kapanır, arkada kalan uygulamanın hizmeti ve konumu bırakılır, dönünce sürer. */
	@Test
	public void duruncaGpsKapanir() {
		android.content.Context c = ctx();
		org.junit.Assume.assumeTrue("konum izni yok", YoldaRadar.hasPermission(c));
		boolean on = YoldaRadar.isEnabled(c), bg = YoldaRadar.feature(c, "bg"), was = YoldaRadar.ignoreGps;
		YoldaRadar.ignoreGps = true;
		try {
			onMain(a -> {
				YoldaCar.set(false);
				YoldaRadar.trip.end();
				YoldaGuide.stop();
				YoldaRadar.setFeature(c, "bg", true);
				YoldaRadar.setEnabled(c, true);
				return null;
			});
			long end = android.os.SystemClock.elapsedRealtime() + 8000;
			while (!YoldaDriveService.running && (android.os.SystemClock.elapsedRealtime() < end)) sleep(200);
			assertTrue("Hizmet çalışmalı", YoldaDriveService.running);
			onMain(a -> {
				YoldaRadar.agoForTest(20 * 60_000L);
				return null;
			});
			assertEquals("Ekranda ama duruyor: GPS kapalı", YoldaRadar.Rate.REST, YoldaRadar.rateForTest());
			assertTrue("Ekrandayken hizmet kapanmaz", Boolean.TRUE.equals(onMain(a -> {
				YoldaDriveService.checkForTest();
				return YoldaDriveService.running;
			})));
			scenario.moveToState(androidx.lifecycle.Lifecycle.State.CREATED);
			sleep(1000);
			InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
				YoldaRadar.agoForTest(20 * 60_000L);
				YoldaDriveService.checkForTest();
			});
			end = android.os.SystemClock.elapsedRealtime() + 5000;
			while (YoldaDriveService.running && (android.os.SystemClock.elapsedRealtime() < end)) sleep(200);
			assertFalse("Arkada kalan uygulamanın hizmeti kapanmalı", YoldaDriveService.running);
			InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {}); // hizmetin kapanışı bitsin: konum ondan hemen sonra bırakılır
			assertFalse("Konum bırakılmalı", YoldaRadar.isListening());
			scenario.moveToState(androidx.lifecycle.Lifecycle.State.RESUMED);
			end = android.os.SystemClock.elapsedRealtime() + 8000;
			while (!(YoldaDriveService.running && YoldaRadar.isListening()) && (android.os.SystemClock.elapsedRealtime() < end)) sleep(200);
			assertTrue("Dönünce konum yeniden dinlenmeli", YoldaRadar.isListening());
			assertTrue("Dönünce hizmet yeniden başlamalı", YoldaDriveService.running);
			assertEquals(YoldaRadar.Rate.SLOW, YoldaRadar.rateForTest());
			String log = YoldaLog.read(c);
			assertTrue("Pil notu günlükte olmalı", log.contains("Pil ("));
		} finally {
			onMain(a -> {
				YoldaRadar.setFeature(c, "bg", bg);
				YoldaRadar.setEnabled(c, on);
				return null;
			});
			YoldaRadar.ignoreGps = was;
		}
	}

	/** Ekran kapanınca ses modeli bellekten bırakılır, açılınca yeniden yüklenip dinler (birkaç kez, çökmeden). */
	@Test
	public void sesModeliEkranKapanincaBirakilir() {
		org.junit.Assume.assumeTrue("APK'da ses modeli yok", YoldaWake.hasBundledModel(ctx()));
		android.content.SharedPreferences prefs =
				ctx().getSharedPreferences(me.aap.fermata.ui.view.YoldaStyle.PREFS, Context.MODE_PRIVATE);
		long delay = YoldaWake.FREE_MODEL_MS;
		try {
			prefs.edit().putBoolean("wake_enabled", true).commit();
			YoldaWake.FREE_MODEL_MS = 1500;
			onMain(a -> {
				YoldaWake.resumed(a);
				return null;
			});
			for (int i = 0; i < 4; i++) {
				assertTrue("Ses modeli yüklenmeli (tur " + i + ")", waitModel(true, 90_000));
				waitIdle(1500);
				long loaded = nativeMb();
				scenario.moveToState(androidx.lifecycle.Lifecycle.State.CREATED);
				assertTrue("Ekran kapanınca ses modeli bırakılmalı (tur " + i + ")", waitModel(false, 20_000));
				YoldaLog.add("PERF ses modeli: yerel bellek " + loaded + " → " + nativeMb() + " MB");
				scenario.moveToState(androidx.lifecycle.Lifecycle.State.RESUMED);
			}
			assertTrue("Ekran açılınca model yeniden yüklenmeli", waitModel(true, 60_000));
			// kısa süreli geçiş: süre dolmadan dönülürse model yerinde kalır
			YoldaWake.FREE_MODEL_MS = 5000;
			scenario.moveToState(androidx.lifecycle.Lifecycle.State.CREATED);
			sleep(1000);
			scenario.moveToState(androidx.lifecycle.Lifecycle.State.RESUMED);
			sleep(6000);
			finish("Kısa geçişte model bırakılmamalı", YoldaWake.modelLoaded());
		} finally {
			YoldaWake.FREE_MODEL_MS = delay;
			prefs.edit().putBoolean("wake_enabled", false).commit();
			onMain(a -> {
				YoldaWake.stop();
				return null;
			});
		}
	}

	private static boolean waitModel(boolean loaded, long ms) {
		long end = SystemClock.elapsedRealtime() + ms;
		while (SystemClock.elapsedRealtime() < end) {
			if (YoldaWake.modelLoaded() == loaded) return true;
			sleep(250);
		}
		return false;
	}

	private static long nativeMb() {
		for (int i = 0; i < 3; i++) {
			Runtime.getRuntime().gc();
			System.runFinalization();
			sleep(400);
		}
		return android.os.Debug.getNativeHeapAllocatedSize() >> 20;
	}

	private static long javaMb() {
		Runtime r = Runtime.getRuntime();
		return (r.totalMemory() - r.freeMemory()) >> 20;
	}

	private MediaLib.PlayableItem channel(String name) {
		long end = SystemClock.elapsedRealtime() + 20_000;
		while (SystemClock.elapsedRealtime() < end) {
			try {
				AtomicReference<List<MediaLib.PlayableItem>> ref = new AtomicReference<>();
				java.util.concurrent.CountDownLatch l = new java.util.concurrent.CountDownLatch(1);
				onMain(a -> {
					a.getLib().getItem("TV").then(root -> ((MediaLib.BrowsableItem) root).getPlayableChildren(true))
							.onCompletion((r, err) -> {
								ref.set(r);
								l.countDown();
							});
					return null;
				});
				l.await(10, java.util.concurrent.TimeUnit.SECONDS);
				if (ref.get() != null) for (MediaLib.PlayableItem pi : ref.get()) if (name.equals(pi.getName())) return pi;
			} catch (Exception ex) {
				Log.i(TAG, "Kanal listesi henüz hazır değil: " + ex);
			}
			waitIdle(1000);
		}
		return null;
	}

	private void shot(String name) {
		shell("mkdir -p " + SHOT_DIR);
		shell("screencap -p " + SHOT_DIR + "/" + name + ".png");
	}

	private static String shell(String cmd) {
		try (ParcelFileDescriptor pfd = InstrumentationRegistry.getInstrumentation().getUiAutomation().executeShellCommand(cmd);
				 FileInputStream in = new FileInputStream(pfd.getFileDescriptor())) {
			ByteArrayOutputStream out = new ByteArrayOutputStream();
			byte[] buf = new byte[1024];
			int n;
			while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
			return out.toString();
		} catch (Exception ex) {
			Log.w(TAG, "Kabuk komutu: " + cmd, ex);
			return "";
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

	@SuppressWarnings("unused")
	private static boolean waitFor(long ms, BooleanSupplier cond) {
		long end = SystemClock.elapsedRealtime() + ms;
		while (SystemClock.elapsedRealtime() < end) {
			if (cond.getAsBoolean()) return true;
			waitIdle(500);
		}
		return cond.getAsBoolean();
	}

	private static void sleep(long ms) {
		try {
			Thread.sleep(ms);
		} catch (InterruptedException ignore) {
		}
	}

	private static void waitIdle(long ms) {
		YoldaIdle.idle();
		sleep(ms);
		YoldaIdle.idle();
	}

	private static Context ctx() {
		return InstrumentationRegistry.getInstrumentation().getTargetContext();
	}

	/** Kapanan ana sayfanın kartı gölgesini yeniden hesaplayınca çöküyordu (rastgele dokunma testi, 26 Ara). */
	@Test
	public void kapananSayfaninGolgesiCokertmez() {
		for (String view : new String[]{"deck", "pano", "grid", "dash"}) {
			List<View> vs = new ArrayList<>();
			onMain(a -> {
				a.showFragment(R.id.home_fragment);
				return null;
			});
			waitIdle(1200);
			onMain(a -> {
				((YoldaDeckFragment) a.getActiveFragment()).setHomeView(view);
				return null;
			});
			waitIdle(1500);
			onMain(a -> {
				collect(a.getActiveFragment().getView(), vs);
				return null;
			});
			assertTrue(view + ": görünüm yok", vs.size() > 5);
			scenario.recreate();
			waitIdle(1500);
			onMain(a -> { // eski sayfa artık bağlı değil
				for (View v : vs) if (v.getOutlineProvider() != null) v.getOutlineProvider().getOutline(v, new android.graphics.Outline());
				return null;
			});
		}
		onMain(a -> {
			if (a.getActiveFragment() instanceof YoldaDeckFragment d) d.setHomeView("deck");
			return null;
		});
	}

	private static void collect(View v, List<View> out) {
		out.add(v);
		if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) collect(g.getChildAt(i), out);
	}
}
