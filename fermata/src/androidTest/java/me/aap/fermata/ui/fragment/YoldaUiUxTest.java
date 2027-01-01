package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.UiAutomation;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.os.ParcelFileDescriptor;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.webkit.WebView;
import android.widget.HorizontalScrollView;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Assume;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import me.aap.fermata.R;
import me.aap.fermata.ui.activity.MainActivity;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.view.ControlPanelView;
import me.aap.fermata.ui.view.YoldaNowPlaying;

/**
 * Yolda UI/UX testleri: her ekran dikey, yatay ve araç boyutunda (800×400 dp) açılır, ekran görüntüsü
 * alınır ve ölçülebilir kurallar denetlenir:
 * <ul>
 *   <li>dokunulabilir her öğe en az 36 dp (parmakla, araçta sürüş sırasında rahat basılsın)</li>
 *   <li>dokunulabilir öğeler birbirinin üstüne binmez</li>
 *   <li>kaydırılabilir alan dışında hiçbir öğe ekrandan taşmaz</li>
 * </ul>
 * Ekran görüntüleri ve bulgular cihazda Android/data/&lt;paket&gt;/files/ui altına yazılır (CI bunları toplar).
 */
@RunWith(AndroidJUnit4.class)
public class YoldaUiUxTest {
	private static final String TAG = "YoldaUiUx";
	private static final int MIN_TOUCH_DP = 36;
	private static final int[] SCREENS = {R.id.home_fragment, R.id.yolda_channels_fragment, R.id.yolda_youtube,
			R.id.yolda_nav_fragment, R.id.yolda_menu_fragment, R.id.yolda_setup_fragment, R.id.yolda_music, R.id.yolda_pharmacy_fragment,
			R.id.yolda_radar_fragment, R.id.yolda_park_fragment, R.id.yolda_fuel_fragment, R.id.yolda_history_fragment, R.id.yolda_eq_fragment, R.id.yolda_info_fragment, R.id.yolda_status_fragment, R.id.yolda_nearby_fragment, R.id.yolda_notes_fragment, R.id.yolda_trip_fragment, R.id.yolda_contacts_fragment, R.id.yolda_card_fragment, R.id.yolda_theme_fragment,
			R.id.yolda_weather_fragment,
			// Ayarlardan açılan Fermata sayfaları (araçta alt çubuk kesik görünüyordu)
			R.id.folders_fragment, R.id.playlists_fragment, R.id.favorites_fragment};

	ActivityScenario<MainActivity> scenario;
	private final List<String> report = new ArrayList<>();

	/** Takılan test tüm işi kilitlemesin: süre aşılırsa yalnız o test başarısız olur. */
	@org.junit.Rule
	public final org.junit.rules.Timeout timeout = org.junit.rules.Timeout.seconds(240);

	@Before
	public void start() {
		MainActivityDelegate.skipSetupThisRun = true;
		MainActivityDelegate.yoldaPageError = null;
		String pkg = ctx().getPackageName();
		for (String p : new String[]{"android.permission.READ_EXTERNAL_STORAGE", "android.permission.READ_MEDIA_AUDIO",
				"android.permission.READ_MEDIA_VIDEO", "android.permission.READ_MEDIA_IMAGES", "android.permission.RECORD_AUDIO",
				"android.permission.POST_NOTIFICATIONS", "android.permission.ACCESS_FINE_LOCATION", "android.permission.ACCESS_COARSE_LOCATION"}) {
			try {
				ui().grantRuntimePermission(pkg, p);
			} catch (Exception ignore) {
			}
		}
		// "Hey Yolda" varsayılan açık; emülatörde ses aygıtı yok, dinleyici testleri yavaşlatmasın (ayrı testi var)
		InstrumentationRegistry.getInstrumentation().getTargetContext().getSharedPreferences(
				me.aap.fermata.ui.view.YoldaStyle.PREFS, Context.MODE_PRIVATE).edit().putBoolean("wake_enabled", false).commit();
		YoldaPharmacy.select(ctx(), new YoldaPharmacy.Place("ankara", "Ankara"), null);
		scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
		waitIdle(3000);
	}

	/**
	 * Araç ekranı: yatay 800×400 dp. "wm size" doğal (dikey) yönde verilir ve emülatör 1280×640 px'ten büyüğünü kırpar;
	 * eskiden kullanılan 1600x800 yatay istenmeden 320×400 dp dikey, istenince 400×320 dp açılıyordu (26 Ara).
	 */
	void aracEkrani() {
		YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
		shell("wm size 640x1280");
		shell("wm density 256");
		android.content.res.Configuration c = null;
		for (int i = 0; i < 10; i++) { // ölçü gerçekten geldi mi: yanlış ekranda sessizce geçmesin
			waitIdle(1000);
			c = onMain(a -> ((Activity) a.getContext()).getResources().getConfiguration());
			if ((c.screenWidthDp >= 720) && (c.screenWidthDp > c.screenHeightDp)) return;
		}
		org.junit.Assert.fail("Araç ekranı kurulamadı: " + c.screenWidthDp + "x" + c.screenHeightDp + " dp");
	}

	@After
	public void stop() {
		shell("wm size reset");
		shell("wm density reset");
		shell("settings put system font_scale 1.0");
		if (scenario != null) scenario.close();
		writeReport();
		org.junit.Assert.assertNull("Açılamayan sayfa", MainActivityDelegate.yoldaPageError);
	}

	/**
	 * Anahtar satırı (ör. Park "Kendiliğinden kaydet"): satır, anahtarın 52×30dp ölçüsünü ezmemeli. Ezildiğinde
	 * anahtar düğme kadar daralıp hilal gibi görünüyordu.
	 */
	@Test
	public void anahtarSatiriOlcusuKorunur() {
		AtomicReference<String> err = new AtomicReference<>();
		YoldaIdle.run(scenario, a -> {
			float d = a.getResources().getDisplayMetrics().density;
			android.widget.LinearLayout r = me.aap.fermata.ui.view.YoldaKit.switchRow(a, "Deneme", "alt satır", true, () -> {});
			r.measure(View.MeasureSpec.makeMeasureSpec(Math.round(400 * d), View.MeasureSpec.EXACTLY),
					View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
			View sw = r.getChildAt(r.getChildCount() - 1);
			int w = Math.round(sw.getMeasuredWidth() / d), h = Math.round(sw.getMeasuredHeight() / d);
			if ((w < 48) || (h < 28)) err.set("anahtar " + w + "x" + h + "dp (beklenen 52x30)");
		});
		assertTrue(String.valueOf(err.get()), err.get() == null);
	}

	/** Ekran yeniden kurulurken gelen tema değişikliği kapanmış ekranı yenilemeye kalkmaz (uygulama çöküyordu). */
	@Test
	public void temaDegisimiKapananEkraniCokertmez() {
		String before = me.aap.fermata.ui.view.YoldaGlass.style(ctx());
		MainActivityDelegate old = onMain(a -> a); // elde tutulur: dinleyicisi bellekten silinmesin
		try {
			scenario.recreate();
			waitIdle(1500);
			for (String s : new String[]{"liquid", "lens", "classic"}) {
				me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), s);
				waitIdle(700);
			}
			onMain(a -> { // eski ekran için doğrudan çağrı da zararsız
				old.yoldaAutoThemeTick();
				assertTrue("Ekran yeniden kurulmadı", a != old);
				return null;
			});
		} finally {
			me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), before);
			waitIdle(700);
		}
	}

	/** Uygulama tamamen Yolda: Türkçe ve İngilizce hiçbir metinde eski "Fermata" adı görünmemeli. */
	@Test
	public void metinlerdeFermataAdiYok() throws Exception {
		Context ctx = InstrumentationRegistry.getInstrumentation().getTargetContext();
		List<String> bad = new ArrayList<>();
		for (String lang : new String[]{"tr", "en"}) {
			android.content.res.Configuration c = new android.content.res.Configuration(ctx.getResources().getConfiguration());
			c.setLocale(new java.util.Locale(lang));
			android.content.res.Resources r = ctx.createConfigurationContext(c).getResources();
			for (java.lang.reflect.Field f : R.string.class.getFields()) {
				String v;
				try {
					v = r.getString(f.getInt(null));
				} catch (android.content.res.Resources.NotFoundException e) {
					continue;
				}
				if (v.toLowerCase(java.util.Locale.ROOT).contains("fermata")) bad.add(lang + ":" + f.getName());
			}
		}
		assertTrue("Fermata geçen metinler: " + bad, bad.isEmpty());
	}

	/** Telefon İngilizce olsa da ekranlar Türkçe: "Favorites", "Media engine" gibi başlıklar kalıyordu (31 Ara). */
	@Test
	public void telefonIngilizceykenEkranlarTurkce() {
		String[] s = onMain(a -> new String[]{a.getContext().getString(R.string.favorites),
				a.getContext().getString(R.string.engine_prefs),
				me.aap.fermata.FermataApplication.get().getString(R.string.favorites)});
		org.junit.Assert.assertArrayEquals(new String[]{"Favoriler", "Medya motoru", "Favoriler"}, s);
	}

	/**
	 * Tasarım "Hey Yolda — sesli arama": dinlerken Hey Yolda düğmesi ve sesli asistan paneli (dinliyor, sonuç).
	 * Emülatörde mikrofon olmadığı için panel elle kurulur; panel ekrana sığmalı, sonuç satırı görünmeli.
	 */
	@Test
	public void sesliAsistanTasarimi() {
		YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT));
		waitIdle(1500);
		onMain(a -> {
			a.showFragment(R.id.home_fragment);
			return null;
		});
		waitIdle(1500);
		onMain(a -> {
			me.aap.fermata.ui.view.YoldaAiGlow.setListening(true);
			return null;
		});
		waitIdle(1000);
		screenshot("dikey_hey_yolda_dinliyor");
		me.aap.fermata.ui.view.VoiceGlowView[] g = new me.aap.fermata.ui.view.VoiceGlowView[1];
		onMain(a -> {
			android.widget.TextView said = new android.widget.TextView(a.getContext());
			said.setText("TRT Haber'i aç");
			g[0] = new me.aap.fermata.ui.view.VoiceGlowView(a.getContext(), me.aap.fermata.ui.view.YoldaStyle.current(a.getContext()),
					said, java.util.List.of("Kral FM'i aç", "Eve yol tarifi", "Sesi kıs", "Yakında eczane"));
			a.addVoicePanel((androidx.constraintlayout.widget.ConstraintLayout) a.findViewById(R.id.main_activity), g[0]);
			return null;
		});
		waitIdle(1200);
		screenshot("dikey_sesli_panel_dinliyor");
		float under = onMain(a -> (a.getYoldaPageBar() == null) ? 0f : a.getYoldaPageBar().getAlpha());
		assertTrue("Dinlerken alttaki çubuk örnek komutların arkasından görünmemeli: " + under, under < .05f);
		int[] pr = onMain(a -> {
			int[] p = new int[2];
			g[0].pill.getLocationOnScreen(p);
			android.util.DisplayMetrics dm = a.getContext().getResources().getDisplayMetrics();
			return new int[]{p[0], p[1], p[0] + g[0].pill.getWidth(), p[1] + g[0].pill.getHeight(), dm.widthPixels, dm.heightPixels,
					g[0].pill.isShown() ? 1 : 0};
		});
		Log.i(TAG, "Sesli panel: " + java.util.Arrays.toString(pr));
		assertTrue("Sesli panel görünmeli", pr[6] == 1);
		assertTrue("Sesli panel ekrana sığmalı: " + java.util.Arrays.toString(pr),
				(pr[0] >= 0) && (pr[1] >= 0) && (pr[2] <= pr[4]) && (pr[3] <= pr[5]) && (pr[2] - pr[0] > 0));
		onMain(a -> {
			g[0].showResult("TRT Haber açılıyor");
			return null;
		});
		waitIdle(1200);
		screenshot("dikey_sesli_panel_sonuc");
		Object rt = onMain(a -> g[0].resultText());
		assertEquals("TRT Haber açılıyor", String.valueOf(rt));
		onMain(a -> {
			if (g[0].getParent() instanceof ViewGroup p) p.removeView(g[0]);
			me.aap.fermata.ui.view.YoldaAiGlow.setListening(false);
			return null;
		});
		waitIdle(500);
		float after = onMain(a -> (a.getYoldaPageBar() == null) ? 1f : a.getYoldaPageBar().getAlpha());
		assertTrue("Dinleme bitince alttaki çubuk dönmeli: " + after, after > .95f);
		assertTrue("Dinleme bitince düğmeler eski hâline dönmeli", !onMain(a -> me.aap.fermata.ui.view.YoldaAiGlow.isListening()));
	}

	/** Dik telefonda internet yokken: uyarı yazısı ve "Yeniden dene" kesilmez (27 Ara: "Yeniden…" yazıyordu). */
	@Test
	public void dikeyInternetYok() {
		YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT));
		waitIdle(1500);
		onMain(a -> a.showFragment(me.aap.fermata.R.id.yolda_weather_fragment));
		waitIdle(3000);
		onMain(a -> {
			((WeatherFragment) a.getActiveFragment()).failForTest();
			return null;
		});
		waitIdle(600);
		List<String> all = audit("dikey_internet_yok");
		assertTrue(fmt(all), all.isEmpty());
	}

	@Test
	public void dikeyEkranlar() {
		YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT));
		waitIdle(1500);
		auditAll("dikey");
		// dikey ana sayfa: kabuk yok (sol üstte kapsül / ⌂ yok), kartlar alttaki Hey Yolda'nın altına girmez
		onMain(a -> {
			a.showFragment(me.aap.fermata.R.id.home_fragment);
			return null;
		});
		waitIdle(2000);
		if (onMain(a -> a.isYoldaHomeBar())) {
			assertTrue("Dikey ana sayfada yüzen kapsül olmamalı", onMain(a -> (a.getYoldaDock() == null) || !a.getYoldaDock().isShown()));
			int[] r = onMain(a -> {
				int[] b = new int[2], p = new int[2];
				a.getBody().getLocationOnScreen(b);
				View bar = a.getYoldaPageBarView();
				bar.getLocationOnScreen(p);
				return new int[]{b[1] + a.getBody().getHeight(), p[1], bar.isShown() ? 1 : 0};
			});
			assertTrue("Altta Hey Yolda çubuğu görünmeli", r[2] == 1);
			assertTrue("Kartlar Hey Yolda çubuğunun üstünde bitmeli: alan altı " + r[0] + ", çubuk " + r[1], r[0] <= r[1]);
			// Ayarlar kartı: çipler yana kaymaz, alt alta sarılır (sağda kesik görünmesin)
			int pos = onMain(a -> ((YoldaDeckFragment) a.getActiveFragment()).getDeck().indexOf(me.aap.fermata.ui.fragment.YoldaDeck.SETTINGS));
			if (pos >= 0) {
				onMain(a -> {
					((YoldaDeckFragment) a.getActiveFragment()).scrollToCard(pos);
					return null;
				});
				waitIdle(1500);
				boolean hs = onMain(a -> {
					View cv = ((YoldaDeckFragment) a.getActiveFragment()).cardView(pos);
					return (cv != null) && hasHScroll(cv);
				});
				screenshot("dikey_ayarlar_karti");
				assertTrue("Dikeyde Ayarlar kartındaki çipler sarılmalı (yana kaymamalı)", !hs);
			}
		}
	}

	private static boolean hasHScroll(View v) {
		if (v instanceof HorizontalScrollView) return true;
		if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) if (hasHScroll(g.getChildAt(i))) return true;
		return false;
	}

	@Test
	public void yatayEkranlar() {
		YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
		waitIdle(2000);
		auditAll("yatay");
		// dar yatay ana sayfa: yüzen kabuk yok, solda sabit sütun (hız göstergesi + mikrofon)
		onMain(a -> {
			a.showFragment(me.aap.fermata.R.id.home_fragment);
			return null;
		});
		waitIdle(2000);
		if (!onMain(a -> me.aap.fermata.ui.view.YoldaStyle.v5(a.getContext()))) {
			assertTrue("Dar yatay ana sayfada solda sütun olmalı", onMain(a -> (a.getYoldaPageBar() != null) && a.getYoldaPageBar().isShown()));
			assertTrue("Dar yatay ana sayfada yüzen kapsül olmamalı", onMain(a -> (a.getYoldaDock() == null) || !a.getYoldaDock().isShown()));
		}
		audit("yatay_ana_sutun");
	}

	/** Android Auto ekranına benzer: geniş ve alçak (800×400 dp). */
	@Test
	public void aracBoyutu() {
		aracEkrani();
		waitIdle(3000);
		auditAll("arac");
	}

	/**
	 * Araç ekranı 800×384 dp'de "Şimdi çalıyor": "Sıradaki" kartlarının altı kesiliyordu (araç fotoğrafı, 20 Ara).
	 * Kartlar ekranın içinde bitmeli.
	 */
	@Test
	public void simdiCaliyorSiradakiAractaSigar() {
		try {
			YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
			shell("wm size 614x1280"); // doğal (dikey) yön; 256 dpi ile 384×800 dp
			shell("wm density 256");
			waitIdle(3000);
			onMain(a -> {
				a.showFragment(R.id.home_fragment);
				me.aap.fermata.ui.view.YoldaNowPlaying.show(a);
				return null;
			});
			waitIdle(1500);
			onMain(a -> {
				me.aap.fermata.ui.view.YoldaNowPlaying.fillQueueForTest(a);
				return null;
			});
			waitIdle(1500);
			screenshot("simdi_caliyor_arac_siradaki");
			int[] b = onMain(me.aap.fermata.ui.view.YoldaNowPlaying::queueBottomForTest);
			assertTrue("Sıradaki alanı görünmeli", b != null);
			assertTrue("Sıradaki kartı ekranın altından taşmamalı: kart altı " + b[0] + " px, ekran altı " + b[1] + " px",
					b[0] <= b[1]);
		} finally {
			onMain(a -> {
				me.aap.fermata.ui.view.YoldaNowPlaying.hide(a);
				return null;
			});
		}
	}

	/**
	 * v3 tasarımı araç ölçülerinde: 800×480 ve 800×400 dp'de dört görünüm (Deste, Pano, Izgara, Panel); her biri
	 * denetlenir (taşma, kesik, küçük dokunma alanı) ve ekran görüntüsü tasarımla karşılaştırmak için kaydedilir.
	 */
	@Test
	public void v3AracOlculeri() {
		List<String> all = new ArrayList<>();
		try {
			// emülatör ekranı 1280×640 px (daha büyüğü kırpılıyor): dp ölçüsü yoğunlukla elde edilir
			for (String[] sz : new String[][]{{"800x480", "640x1066", "213"}, {"800x400", "640x1280", "256"}}) { // wm size: doğal (dikey) yön
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
				shell("wm size " + sz[1]);
				shell("wm density " + sz[2]);
				waitIdle(2500);
				for (String view : new String[]{"deck", "pano", "grid", "dash"}) {
					onMain(a -> {
						a.showFragment(R.id.home_fragment);
						return null;
					});
					waitIdle(800);
					onMain(a -> {
						try {
							if (a.getActiveFragment() instanceof YoldaDeckFragment d) {
								java.lang.reflect.Method m = YoldaDeckFragment.class.getDeclaredMethod("setHomeView", String.class);
								m.setAccessible(true);
								m.invoke(d, view);
							}
						} catch (Exception ex) {
							throw new RuntimeException(ex);
						}
						return null;
					});
					waitIdle(2500);
					all.addAll(audit("v3_" + sz[0] + "_" + view));
				}
			}
		} finally {
			onMain(a -> {
				try {
					if (a.getActiveFragment() instanceof YoldaDeckFragment d) {
						java.lang.reflect.Method m = YoldaDeckFragment.class.getDeclaredMethod("setHomeView", String.class);
						m.setAccessible(true);
						m.invoke(d, "deck");
					}
				} catch (Exception ignore) {
				}
				return null;
			});
		}
		assertTrue(fmt(all), all.isEmpty());
	}

	/**
	 * v5 (araç, 800×480 dp): solda sabit sütun, sağda çalışma alanı; kabuk yok. Sütun alanla çakışmaz, imza
	 * sütunda saatin yanında, sesli komut düğmesi geniş, sayfalarda Geri / Ana sayfa sütunda, destede komşu kartlar
	 * kenardan görünür, her görünümde Düzenle var, kart renkleri (skala / tek renk) uygulanır.
	 */
	/**
	 * Yol tarifi şeridi Pano'da "Pano" yazısının yerinde (içerik aşağı itilmez); bekleme saati açıkken altta, saatin
	 * yazılarının yerinde. Araç fotoğrafı (13 Ara): üstte ayrı şerit kartları eziyor, saati bozuyordu.
	 */
	@Test
	public void yolSeridiPanoBasligindaVeSaatte() {
		YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
		shell("wm size 800x1280");
		shell("wm density 160");
		waitIdle(3000);
		android.content.SharedPreferences p = ctx().getSharedPreferences(me.aap.fermata.ui.view.YoldaStyle.PREFS, Context.MODE_PRIVATE);
		String[] was = {null};
		try {
			onMain(a -> {
				a.showFragment(R.id.home_fragment);
				return null;
			});
			waitIdle(2000);
			onMain(a -> {
				YoldaDeckFragment d = (YoldaDeckFragment) a.getActiveFragment();
				was[0] = d.homeView();
				d.setHomeView("pano");
				return null;
			});
			waitIdle(3000);
			onMain(a -> {
				YoldaMapsNav.simulate("1,4 km", "Keçiören/Havalimanı/Mamak/Samsun yönünde", "Varış 18:44");
				return null;
			});
			waitIdle(1500);
			assertTrue("Pano'da yol şeridi görünmeli", onMain(me.aap.fermata.ui.view.YoldaNavStrip::isShown));
			assertTrue("Şerit Pano başlığının yerinde olmalı", onMain(me.aap.fermata.ui.view.YoldaNavStrip::inTitleForTest));
			int[] pad = onMain(a -> new int[]{a.getBody().getPaddingTop(),
					Math.round(me.aap.fermata.ui.view.YoldaNavStrip.H_DP * a.getContext().getResources().getDisplayMetrics().density)});
			assertTrue("Başlıktaki şerit içeriği aşağı itmemeli: üst pay " + pad[0], pad[0] < pad[1]);
			String st = onMain(me.aap.fermata.ui.view.YoldaNavStrip::textForTest);
			assertTrue("Şeritte mesafe ve yön olmalı: " + st, (st != null) && st.contains("1,4") && st.contains("Keçiören"));
			screenshot("yol_serit_pano_basligi");
			// bekleme saati: şerit alta iner
			p.edit().putInt("idle_clock_min", 1).commit();
			me.aap.fermata.ui.view.YoldaIdleClock.expireForTest();
			waitIdle(4000);
			assertTrue("Bekleme saati gelmeli",
					onMain(a -> me.aap.fermata.ui.view.YoldaIdleClock.isShowing(a.findViewById(R.id.main_activity))));
			assertTrue("Saat açıkken şerit altta olmalı", onMain(me.aap.fermata.ui.view.YoldaNavStrip::atBottom));
			int[] pos = onMain(a -> {
				View host = a.findViewById(R.id.main_activity);
				int clockBottom = 0, stripTop = Integer.MAX_VALUE;
				if (host instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) {
					View c = g.getChildAt(i);
					if (c instanceof me.aap.fermata.ui.view.YoldaIdleClock) clockBottom = c.getBottom();
					if (c instanceof me.aap.fermata.ui.view.YoldaNavStrip) stripTop = c.getTop();
				}
				return new int[]{stripTop, clockBottom, host.getHeight()};
			});
			assertTrue("Şerit ekranın alt yarısında olmalı: " + pos[0] + " / " + pos[2], pos[0] > pos[2] / 2);
			screenshot("yol_serit_bekleme_saati");
			onMain(a -> {
				View host = a.findViewById(R.id.main_activity);
				if (host instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++)
					if (g.getChildAt(i) instanceof me.aap.fermata.ui.view.YoldaIdleClock c) c.performClick();
				return null;
			});
			waitIdle(1500);
			assertTrue("Saat kapanınca şerit yeniden başlıkta olmalı", onMain(me.aap.fermata.ui.view.YoldaNavStrip::inTitleForTest));
			onMain(a -> {
				YoldaMapsNav.reset();
				YoldaMapsNav.simulateRemoved();
				return null;
			});
			waitIdle(1000);
			assertTrue("Yol tarifi bitince şerit kalkmalı", !onMain(me.aap.fermata.ui.view.YoldaNavStrip::isShown));
		} finally {
			p.edit().putInt("idle_clock_min", 0).commit();
			onMain(a -> {
				YoldaMapsNav.reset();
				if ((was[0] != null) && (a.getActiveFragment() instanceof YoldaDeckFragment d)) d.setHomeView(was[0]);
				return null;
			});
		}
	}

	/** Bekleme saati: ayar açıkken ana ekranda süre dolunca çalışma alanında saat; dokununca kapanır; kapalıyken gelmez. */
	@Test
	public void beklemeSaati() {
		YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
		shell("wm size 640x1066");
		shell("wm density 213");
		waitIdle(3000);
		android.content.SharedPreferences p = ctx().getSharedPreferences(me.aap.fermata.ui.view.YoldaStyle.PREFS, Context.MODE_PRIVATE);
		android.webkit.WebView[] page = new android.webkit.WebView[1];
		me.aap.fermata.ui.view.YoldaTubeInline.Host hostWas = me.aap.fermata.ui.view.YoldaTubeInline.host;
		try {
			onMain(a -> {
				a.showFragment(R.id.home_fragment);
				return null;
			});
			waitIdle(2000);
			p.edit().putInt("idle_clock_min", 0).commit();
			me.aap.fermata.ui.view.YoldaIdleClock.expireForTest();
			waitIdle(4000);
			assertTrue("Kapalıyken bekleme saati gelmemeli",
					!onMain(a -> me.aap.fermata.ui.view.YoldaIdleClock.isShowing(a.findViewById(R.id.main_activity))));
			p.edit().putInt("idle_clock_min", 1).commit();
			me.aap.fermata.ui.view.YoldaIdleClock.expireForTest();
			waitIdle(4000);
			assertTrue("Süre dolunca ana ekranda bekleme saati gelmeli",
					onMain(a -> me.aap.fermata.ui.view.YoldaIdleClock.isShowing(a.findViewById(R.id.main_activity))));
			screenshot("bekleme_saati_klasik");
			p.edit().putString("idle_clock_face", "simple").commit();
			waitIdle(1500);
			screenshot("bekleme_saati_sade");
			// dokununca kapanır
			onMain(a -> {
				View host = a.findViewById(R.id.main_activity);
				if (host instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++)
					if (g.getChildAt(i) instanceof me.aap.fermata.ui.view.YoldaIdleClock c) c.performClick();
				return null;
			});
			waitIdle(1500);
			assertTrue("Dokununca bekleme saati kapanmalı",
					!onMain(a -> me.aap.fermata.ui.view.YoldaIdleClock.isShowing(a.findViewById(R.id.main_activity))));
			// Pano'daki küçük ekranda YouTube Music sayfası saatin altında gizli kalmamalı: gizli web görünümünde
			// Android videoyu duraklatıyor, müzik duruyordu. Araçta saat önce açılıyor, sayfa birkaç saniye sonra
			// Pano'ya geliyor (araç günlüğü 20 Ara, v2-352): saat açıkken sonradan gelen sayfa da görünür olmalı.
			me.aap.fermata.ui.view.YoldaIdleClock.expireForTest();
			waitIdle(4000);
			assertTrue("Saat yeniden gelmeli",
					onMain(a -> me.aap.fermata.ui.view.YoldaIdleClock.isShowing(a.findViewById(R.id.main_activity))));
			onMain(a -> {
				View root = (a.getActiveFragment() != null) ? a.getActiveFragment().getView() : null;
				if (root instanceof ViewGroup g) {
					page[0] = new android.webkit.WebView(a.getContext());
					g.addView(page[0], new ViewGroup.LayoutParams(40, 40));
				}
				return null;
			});
			assertTrue("Ana sayfaya deneme sayfası eklenebilmeli", page[0] != null);
			me.aap.fermata.ui.view.YoldaTubeInline.host = new me.aap.fermata.ui.view.YoldaTubeInline.Host() {
				@Override
				public boolean moveTo(ViewGroup target) {
					return false;
				}

				@Override
				public void restore() {
				}

				@Override
				public View page() {
					return page[0];
				}
			};
			waitIdle(2500);
			assertTrue("Sayfa gelince saat açık kalmalı",
					onMain(a -> me.aap.fermata.ui.view.YoldaIdleClock.isShowing(a.findViewById(R.id.main_activity))));
			assertTrue("Saat açıkken sonradan gelen YouTube sayfası görünür olmalı (yoksa müzik durur)",
					onMain(a -> page[0].isShown()));
		} finally {
			me.aap.fermata.ui.view.YoldaTubeInline.host = hostWas;
			onMain(a -> {
				if ((page[0] != null) && (page[0].getParent() instanceof ViewGroup g)) g.removeView(page[0]);
				if (page[0] != null) page[0].destroy();
				return null;
			});
			p.edit().putInt("idle_clock_min", 0).putString("idle_clock_face", "classic").commit();
		}
	}

	/**
	 * Bekleme saatinde müzik düğmeleri: üç düzen (Şerit, Halka, Yan yana) iki araç ölçüsünde. Düğmeler en az 48 dp,
	 * saatin içinde ve üst üste binmeden; düğmeye basmak saati kapatmaz, oynat / duraklat simgesi değişir.
	 */
	@Test
	public void beklemeSaatiMuzikDuzenleri() {
		android.content.SharedPreferences p = ctx().getSharedPreferences(me.aap.fermata.ui.view.YoldaStyle.PREFS, Context.MODE_PRIVATE);
		List<String> errs = new ArrayList<>();
		try {
			p.edit().putInt("idle_clock_min", 1).putString("idle_clock_face", "simple").commit();
			me.aap.fermata.ui.view.YoldaIdleClock.mediaForTest("Gesi Bağları (Uzun bir şarkı adı denemesi)", "Barış Manço");
			// son satır dikey telefon: dar alanda kapaksız şerit, küçük düğmeler; yan yana yerine şerit
			for (String[] sz : new String[][]{{"800x384", "614x1280", "256"}, {"800x480", "640x1066", "213"}, {"dikey", "640x1280", "280"}}) {
				boolean portrait = "dikey".equals(sz[0]);
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(portrait ? ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
						: ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
				shell("wm size " + sz[1]);
				shell("wm density " + sz[2]);
				waitIdle(3000);
				onMain(a -> {
					a.showFragment(R.id.home_fragment);
					return null;
				});
				waitIdle(1500);
				for (String mode : new String[]{"strip", "ring", "side"}) {
					p.edit().putString("idle_clock_media", mode).commit();
					me.aap.fermata.ui.view.YoldaIdleClock.mediaForTest("Gesi Bağları (Uzun bir şarkı adı denemesi)", "Barış Manço");
					me.aap.fermata.ui.view.YoldaIdleClock.expireForTest();
					waitIdle(4000);
					String tag = mode + " " + sz[0] + ": ";
					if (!onMain(a -> me.aap.fermata.ui.view.YoldaIdleClock.isShowing(a.findViewById(R.id.main_activity)))) {
						errs.add(tag + "saat açılmadı");
						continue;
					}
					screenshot("bekleme_saati_muzik_" + mode + "_" + sz[0]);
					String drawn = onMain(a -> me.aap.fermata.ui.view.YoldaIdleClock.drawnModeForTest(a.findViewById(R.id.main_activity)));
					String want = (portrait && "side".equals(mode)) ? "strip" : mode;
					if (!want.equals(drawn)) errs.add(tag + "beklenen düzen çizilmedi: " + drawn);
					float[] b = onMain(a -> me.aap.fermata.ui.view.YoldaIdleClock.buttonsForTest(a.findViewById(R.id.main_activity)));
					if (b == null) {
						errs.add(tag + "düğmeler çizilmedi");
						continue;
					}
					float d = ctx().getResources().getDisplayMetrics().density;
					for (int i = 0; i < 3; i++) {
						float l = b[i * 4], t = b[i * 4 + 1], r = b[i * 4 + 2], bt = b[i * 4 + 3];
						if ((r - l < 48 * d - 1) || (bt - t < 48 * d - 1)) errs.add(tag + "düğme " + i + " 48 dp'den küçük");
						if ((l < 0) || (t < 0) || (r > b[12]) || (bt > b[13])) errs.add(tag + "düğme " + i + " saatin dışına taşıyor");
						if ((i > 0) && (l < b[(i - 1) * 4 + 2])) errs.add(tag + "düğme " + i + " öncekine biniyor");
					}
					onMain(a -> me.aap.fermata.ui.view.YoldaIdleClock.tapForTest(a.findViewById(R.id.main_activity), 2));
					onMain(a -> me.aap.fermata.ui.view.YoldaIdleClock.tapForTest(a.findViewById(R.id.main_activity), 1));
					waitIdle(1000);
					if (!onMain(a -> me.aap.fermata.ui.view.YoldaIdleClock.isShowing(a.findViewById(R.id.main_activity))))
						errs.add(tag + "düğmeye basınca saat kapandı");
					List<Integer> acts = me.aap.fermata.ui.view.YoldaIdleClock.actionsForTest();
					if (!acts.equals(java.util.Arrays.asList(2, 1))) errs.add(tag + "düğmeler çalışmadı: " + acts);
					if ("strip".equals(mode)) screenshot("bekleme_saati_muzik_duraklatildi_" + sz[0]);
					if ("ring".equals(mode) && !portrait) {
						// araç fotoğrafı 21 Ara: saat açıkken büyük oynatıcı açılıp kapanınca gövde görünür kalıyor,
						// içindeki video yüzeyi saatin altında siyah şerit bırakıyordu
						onMain(a -> {
							me.aap.fermata.ui.view.YoldaNowPlaying.show(a);
							return null;
						});
						waitIdle(1200);
						onMain(a -> me.aap.fermata.ui.view.YoldaNowPlaying.hide(a));
						waitIdle(1500);
						if (!onMain(a -> me.aap.fermata.ui.view.YoldaIdleClock.isShowing(a.findViewById(R.id.main_activity))))
							errs.add(tag + "büyük oynatıcı kapanınca saat kapandı");
						else if (onMain(a -> a.getBody().getVisibility() == View.VISIBLE))
							errs.add(tag + "büyük oynatıcı kapanınca gövde saatin altında görünür kaldı (siyah şerit)");
						screenshot("bekleme_saati_oynatici_kapandi_" + sz[0]);
					}
					// saatin boş yerine dokununca kapanır
					onMain(a -> {
						View host = a.findViewById(R.id.main_activity);
						if (host instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++)
							if (g.getChildAt(i) instanceof me.aap.fermata.ui.view.YoldaIdleClock c) c.performClick();
						return null;
					});
					waitIdle(1000);
				}
			}
			assertTrue("Bekleme saati müzik düzenleri: " + errs, errs.isEmpty());
		} finally {
			me.aap.fermata.ui.view.YoldaIdleClock.mediaForTest(null, null);
			p.edit().putInt("idle_clock_min", 0).putString("idle_clock_face", "classic").remove("idle_clock_media").commit();
		}
	}

	/** Yüzen ← / ≡ düğmesi hiçbir sayfada içeriğin üstünde durmaz (kullanıcı isteği); "klasör ekle" kalır. */
	@Test
	public void yuzenGeriDugmesiYok() {
		List<String> all = new ArrayList<>();
		for (String size : new String[]{"yatay_800x360", "dikey_360x640"}) {
			boolean land = size.startsWith("yatay");
			shell("wm size " + (land ? "576x1280" : "720x1280")); // doğal (dikey) yön; 1600x720 yazılınca 320x360 dp açılıyordu
			shell("wm density " + (land ? 256 : 320));
			if (scenario != null) scenario.close();
			scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
			YoldaIdle.run(scenario, a -> a.setRequestedOrientation(land ? ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE : ActivityInfo.SCREEN_ORIENTATION_PORTRAIT));
			waitIdle(4000);
			for (int id : new int[]{R.id.web_browser_fragment, R.id.favorites_fragment, R.id.playlists_fragment,
					R.id.folders_fragment, R.id.yolda_menu_fragment, R.id.settings_fragment}) {
				onMain(a -> {
					a.showFragment(id);
					return null;
				});
				waitIdle(2000);
				String nm = ctx().getResources().getResourceEntryName(id);
				boolean shown = onMain(a -> {
					View fb = a.getFloatingButton();
					return (fb != null) && fb.isShown() && (fb.getScaleX() > 0.1f) && (fb.getAlpha() > 0.1f);
				});
				screenshot("yuzen_" + nm + "_" + size);
				if (id != R.id.web_browser_fragment) { // orada ← tarayıcının kendi geçmişi
					boolean bar = onMain(a -> {
						View b = a.getToolBar().findViewById(me.aap.utils.R.id.tool_bar_back_button);
						return (b != null) && b.isShown();
					});
					if (bar) all.add(size + " " + nm + ": araç çubuğunda ikinci geri düğmesi");
					if (id == R.id.settings_fragment) {
						int over = onMain(a -> {
							View l = a.findViewById(me.aap.utils.R.id.prefs_list_view), tb = a.getToolBar();
							if ((l == null) || !tb.isShown()) return 0;
							int[] x = new int[2], y = new int[2];
							l.getLocationOnScreen(x);
							tb.getLocationOnScreen(y);
							return x[1] + l.getHeight() - y[1];
						});
						if (over > 2) all.add(size + " Ayarlar: başlık listenin üstüne biniyor " + over + " px");
					}
				}
				if (shown != (id == R.id.folders_fragment)) all.add(size + " " + nm + ": yüzen düğme " + (shown ? "görünüyor" : "yok"));
			}
		}
		assertTrue(all.toString(), all.isEmpty());
	}

	/**
	 * "Kapak ve ışık": çalan şarkının kapağı Kartlar, Pano, Panel ve Izgara'da kartı doldurur, hava kartı gökyüzü olur,
	 * radar yaklaşınca zemin ışığı amber olur ve geçince geri döner; bekleme saatinin halkası şarkıyı gösterir.
	 */
	@Test
	public void kapakVeIsik() throws Exception {
		java.lang.reflect.Method pm = MusicFragment.class.getDeclaredMethod("prefs", Context.class);
		pm.setAccessible(true);
		android.content.SharedPreferences mp = (android.content.SharedPreferences) pm.invoke(null, ctx());
		android.content.SharedPreferences p = ctx().getSharedPreferences(me.aap.fermata.ui.view.YoldaStyle.PREFS, Context.MODE_PRIVATE);
		String oldRecent = mp.getString("ytm_recent", null);
		java.lang.reflect.Field wf = YoldaWeather.class.getDeclaredField("cached"), wa = YoldaWeather.class.getDeclaredField("cachedAt");
		wf.setAccessible(true);
		wa.setAccessible(true);
		Object oldW = wf.get(null);
		List<String> errs = new ArrayList<>();
		String[] was = {"deck"};
		android.graphics.Bitmap bm = android.graphics.Bitmap.createBitmap(720, 720, android.graphics.Bitmap.Config.ARGB_8888);
		android.graphics.Canvas c = new android.graphics.Canvas(bm);
		android.graphics.Paint q = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
		q.setShader(new android.graphics.LinearGradient(0, 0, 0, 720, new int[]{0xFF1F6F8B, 0xFFF2A65A, 0xFFB23A48}, null,
				android.graphics.Shader.TileMode.CLAMP)); // gün batımı: üstte mavi, altta sıcak
		c.drawRect(0, 0, 720, 720, q);
		q.setShader(null);
		q.setColor(0xFFFFF1C9);
		c.drawCircle(420, 300, 96, q);
		q.setColor(0xFF2B1B2E);
		c.drawOval(-120, 470, 520, 900, q);
		c.drawOval(260, 540, 900, 960, q);
		try {
			List<YoldaWeather.Hour> hs = new ArrayList<>();
			int[] codes = {61, 61, 3, 2, 1, 0, 1};
			for (int i = 0; i < codes.length; i++) hs.add(new YoldaWeather.Hour((14 + i) + ":00", 14 - i, codes[i], 10, 10000, 0));
			wf.set(null, new YoldaWeather.Now(14, 61, 8, "Kadıköy", hs));
			wa.setLong(null, System.currentTimeMillis());
			mp.edit().putString("ytm_recent", "[{\"u\":\"https://www.youtube.com/watch?v=dQw4w9WgXcQ\",\"t\":\"Yaz Rüzgârı\",\"a\":\"Deneme Grubu\",\"d\":231,\"i\":\"https://example.com/x.jpg\"}]").commit();
			for (String[] sz : new String[][]{{"arac", "640x1066", "213"}, {"genis", "720x1600", "320"}, {"dikey", "640x1280", "280"}}) {
				boolean portrait = "dikey".equals(sz[0]);
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(portrait ? ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
						: ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
				shell("wm size " + sz[1]);
				shell("wm density " + sz[2]);
				waitIdle(3000);
				for (String view : new String[]{"deck", "pano", "dash", "grid"}) {
					onMain(a -> {
						a.showFragment(R.id.home_fragment);
						me.aap.fermata.ui.view.YoldaArt.forTest(bm, true);
						return null;
					});
					waitIdle(800);
					onMain(a -> {
						YoldaDeckFragment d = (YoldaDeckFragment) a.getActiveFragment();
						d.setHomeView(view);
						return null;
					});
					waitIdle(2500);
					String tag = view + "_" + sz[0];
					if ("deck".equals(view)) for (String t : new String[]{YoldaDeck.RADIO, YoldaDeck.WEATHER, YoldaDeck.MUSIC}) {
						onMain(a -> {
							YoldaDeckFragment d = (YoldaDeckFragment) a.getActiveFragment();
							int i = d.getDeck().indexOf(t);
							if (i >= 0) d.scrollToCard(i);
							return null;
						});
						waitIdle(1800);
						screenshot("kapak_" + tag + "_" + t);
					}
					else screenshot("kapak_" + tag);
					int n = onMain(a -> ((YoldaDeckFragment) a.getActiveFragment()).coversForTest());
					if ((n == 0) && !("grid".equals(view) && !portrait)) errs.add(tag + ": kapak hiçbir kartta yok");
					int[] before = onMain(a -> me.aap.fermata.ui.view.YoldaGlow.of(a.findViewById(R.id.main_activity)).colors());
					onMain(a -> {
						YoldaRadar.ahead = new YoldaRadarCore.Ahead(new YoldaRadarCore.Cam(1, 41, 29, 50, 0, 'r'), 420);
						((YoldaDeckFragment) a.getActiveFragment()).radarChangedForTest();
						return null;
					});
					waitIdle(1200);
					int[] amber = onMain(a -> me.aap.fermata.ui.view.YoldaGlow.of(a.findViewById(R.id.main_activity)).colors());
					if ((amber[0] == before[0]) || (((amber[0] >> 16) & 0xFF) <= (amber[0] & 0xFF))) errs.add(tag + ": radar yaklaşınca ışık amber olmadı");
					if ("deck".equals(view) || "pano".equals(view)) screenshot("isik_radar_" + tag);
					onMain(a -> {
						YoldaRadar.ahead = null;
						((YoldaDeckFragment) a.getActiveFragment()).radarChangedForTest();
						return null;
					});
					waitIdle(400);
					int[] after = onMain(a -> me.aap.fermata.ui.view.YoldaGlow.of(a.findViewById(R.id.main_activity)).colors());
					if (after[0] != before[0]) errs.add(tag + ": radar geçince ışık geri dönmedi");
				}
				// bekleme saati: halka şarkıyı gösterir
				p.edit().putInt("idle_clock_min", 1).putString("idle_clock_media", "ring").commit();
				me.aap.fermata.ui.view.YoldaIdleClock.mediaForTest("Yaz Rüzgârı", "Deneme Grubu");
				me.aap.fermata.ui.view.YoldaIdleClock.expireForTest();
				waitIdle(4000);
				screenshot("kapak_saat_" + sz[0]);
				p.edit().putInt("idle_clock_min", 0).commit();
				me.aap.fermata.ui.view.YoldaIdleClock.mediaForTest(null, null);
				waitIdle(2500);
				// büyük oynatıcı değil: şarkı bitti, kapaklar kalkar ve kartların kendi zemini geri gelir
				int left = onMain(a -> {
					((YoldaDeckFragment) a.getActiveFragment()).setHomeView("pano");
					me.aap.fermata.ui.view.YoldaArt.forTest(null, false);
					return 0;
				});
				waitIdle(1500);
				left = onMain(a -> ((YoldaDeckFragment) a.getActiveFragment()).coversForTest());
				if (left != 0) errs.add(sz[0] + ": şarkı bitince kapak kaldı (" + left + ")");
			}
		} finally {
			me.aap.fermata.ui.view.YoldaIdleClock.mediaForTest(null, null);
			p.edit().putInt("idle_clock_min", 0).remove("idle_clock_media").commit();
			wf.set(null, oldW);
			mp.edit().putString("ytm_recent", oldRecent).commit();
			YoldaRadar.ahead = null;
			onMain(a -> {
				me.aap.fermata.ui.view.YoldaArt.forTest(null, false);
				if (a.getActiveFragment() instanceof YoldaDeckFragment d) d.setHomeView(was[0]);
				return null;
			});
			YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED));
			shell("wm size reset");
			shell("wm density reset");
			waitIdle(1500);
		}
		assertTrue(errs.toString(), errs.isEmpty());
	}

	@Test
	public void v5SutunVeAlan() {
		List<String> all = new ArrayList<>();
		YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
		shell("wm size 640x1066");
		shell("wm density 213");
		waitIdle(3000);
		try {
			onMain(a -> {
				a.showFragment(R.id.home_fragment);
				return null;
			});
			setView("deck");
			waitIdle(2500);
			String geo = onMain(a -> {
				Activity act = (Activity) a.getContext();
				me.aap.fermata.ui.view.YoldaRail r = a.getYoldaRail();
				View body = act.findViewById(R.id.body_layout);
				float d = act.getResources().getDisplayMetrics().density;
				StringBuilder err = new StringBuilder();
				if (!me.aap.fermata.ui.view.YoldaStyle.v5(a.getContext())) err.append("v5 açık değil; ");
				if ((r == null) || (r.getVisibility() != View.VISIBLE)) return err.append("sütun görünmüyor").toString();
				if (rect(body).left < rect(r).right - 2) err.append("alan sütunun üstüne biniyor; ");
				View mic = r.getMicButton();
				if ((mic.getWidth() < 150 * d) || (mic.getHeight() < 52 * d)) err.append("ses düğmesi dar: ").append(mic.getWidth() / d).append("; ");
				if (a.getYoldaVoiceButton() != mic) err.append("sesli düğme sütundaki değil; ");
				if (r.getDateView().getText().toString().contains("Ara")) err.append("saatin yanında tarih var; "); // kullanıcı isteği 28 Ara: yalnız saat ve derece
				// kabuk yok: sütun dışında görünür sesli / geri / ana sayfa düğmesi kalmamalı
				View db = a.getDeckBackButton();
				if ((db != null) && db.isShown()) err.append("kabuktaki ana sayfa düğmesi görünüyor; ");
				return err.toString();
			});
			if (!geo.isEmpty()) all.add("v5 deste: " + geo);
			// yatayda tek geniş kart: komşular görünmez (tasarım "Mercekli Liquid 2")
			float side = onMain(a -> {
				if (!(a.getActiveFragment() instanceof YoldaDeckFragment d)) return 0f;
				androidx.recyclerview.widget.RecyclerView rv = findRv(d.getView());
				if (rv == null) return 0f;
				float best = 0f;
				int mid = rv.getWidth() / 2;
				for (int i = 0; i < rv.getChildCount(); i++) {
					View c = rv.getChildAt(i);
					if (Math.abs((c.getLeft() + c.getRight()) / 2 - mid) < c.getWidth() / 3) continue;
					if ((c.getRight() > 0) && (c.getLeft() < rv.getWidth())) best = Math.max(best, c.getAlpha());
				}
				return best;
			});
			if (side > 0.05f) all.add("v5 deste: komşu kart görünüyor (saydamlık " + side + ")");
			all.addAll(audit("v5_deste"));
			for (String view : new String[]{"pano", "grid", "dash"}) {
				setView(view);
				waitIdle(2500);
				boolean edit = onMain(a -> hasDesc(a.getActiveFragment().getView(), "Kartları düzenle"));
				if (!edit) all.add("v5 " + view + ": Düzenle düğmesi yok");
				// alt şerit (Panel'de çipler): Kişiler, Müzik, TV; Ses ve Klasörler yok (kullanıcı isteği)
				for (String q : new String[]{"Kişiler", "Müzik", "TV"})
					if (!onMain(a -> hasDesc(a.getActiveFragment().getView(), q))) all.add("v5 " + view + ": şeritte yok: " + q);
				for (String q : new String[]{"Ses", "Klasörler", "Listeler"})
					if (onMain(a -> hasDesc(a.getActiveFragment().getView(), q))) all.add("v5 " + view + ": şeritte olmamalı: " + q);
				all.addAll(audit("v5_" + view));
			}
			setView("deck");
			waitIdle(2000);
			// sayfa açılınca: Geri ve Ana sayfa sütunda; Geri ana sayfaya döndürür
			onMain(a -> {
				a.showFragment(R.id.yolda_weather_fragment);
				return null;
			});
			waitIdle(2500);
			all.addAll(audit("v5_hava"));
			boolean back = onMain(a -> {
				View g = findDesc(a.getYoldaRail(), "Geri");
				if ((g == null) || !g.isShown()) return false;
				g.performClick();
				return true;
			});
			if (!back) all.add("v5 sayfa: sütunda Geri yok");
			waitIdle(1500);
			if (onMain(a -> a.getActiveFragmentId()) != R.id.home_fragment) all.add("v5: Geri ana sayfaya dönmedi");
			// kart renkleri: skala ve tek renk
			for (String m : new String[]{"scale:0", "single:5"}) {
				me.aap.fermata.ui.view.YoldaCardColors.set(ctx(), m);
				waitIdle(2500);
				screenshot("v5_kart_renkleri_" + m.replace(':', '_'));
			}
			// iç sayfalar v5'te (tasarım karşılaştırması için ekran görüntüsü)
			int[] pages = {R.id.yolda_channels_fragment, R.id.yolda_youtube, R.id.yolda_radar_fragment,
					R.id.yolda_pharmacy_fragment, R.id.yolda_nav_fragment, R.id.yolda_contacts_fragment, R.id.yolda_menu_fragment};
			for (int id : pages) {
				onMain(a -> {
					a.showFragment(id);
					return null;
				});
				waitIdle(2500);
				screenshot("v5_sayfa_" + ctx().getResources().getResourceEntryName(id));
			}
			// alan tam ekran: sütun gizlenir, soldaki dil ile geri gelir
			boolean full = onMain(a -> {
				View f = findDesc(a.getYoldaRail(), "Tam ekran");
				if ((f == null) || !f.isShown()) return false;
				f.performClick();
				return true;
			});
			if (!full) all.add("v5 sayfa: sütunda Tam ekran yok");
			waitIdle(1500);
			screenshot("v5_alan_tam_ekran");
			if (onMain(a -> a.getYoldaRail().getVisibility() == View.VISIBLE)) all.add("v5: Tam ekranda sütun gizlenmedi");
			boolean tab = onMain(a -> {
				View t = findDesc(a.findViewById(R.id.main_activity), "Sütunu göster");
				if ((t == null) || !t.isShown()) return false;
				t.performClick();
				return true;
			});
			if (!tab) all.add("v5: tam ekranda Sütunu göster dili yok");
			waitIdle(1200);
			if (onMain(a -> a.getYoldaRail().getVisibility() != View.VISIBLE)) all.add("v5: sütun geri gelmedi");
			onMain(a -> {
				a.showFragment(R.id.home_fragment);
				return null;
			});
			waitIdle(1500);
			onMain(a -> {
				me.aap.fermata.ui.view.YoldaThemePicker.show(a);
				return null;
			});
			waitIdle(1200);
			screenshot("v5_tema_secici"); // açık pencere alttaki düğmelerin üstünde: çakışma denetimi anlamsız
			onMain(a -> {
				me.aap.fermata.ui.view.YoldaThemePicker.hide(a);
				return null;
			});
		} finally {
			me.aap.fermata.ui.view.YoldaCardColors.set(ctx(), "theme");
			setView("deck");
		}
		assertTrue(fmt(all), all.isEmpty());
	}

	private void setView(String view) {
		onMain(a -> {
			try {
				if (a.getActiveFragment() instanceof YoldaDeckFragment d) {
					java.lang.reflect.Method m = YoldaDeckFragment.class.getDeclaredMethod("setHomeView", String.class);
					m.setAccessible(true);
					m.invoke(d, view);
				}
			} catch (Exception ex) {
				throw new RuntimeException(ex);
			}
			return null;
		});
	}

	private static boolean hasDesc(View v, String d) {
		return findDesc(v, d) != null;
	}

	@androidx.annotation.Nullable
	static View findDesc(View v, String d) {
		if (v == null) return null;
		if (v.isShown() && (v.getContentDescription() != null) && d.contentEquals(v.getContentDescription())) return v;
		if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) {
			View f = findDesc(g.getChildAt(i), d);
			if (f != null) return f;
		}
		return null;
	}

	/**
	 * Yatay tutulan geniş telefon (2340×1080, 420 dpi ≈ 891×411 dp; kullanıcının telefonu): alçak ekranda kartın
	 * içi kesilmemeli (önceden "Aç" düğmesi ve kutucuklar kartın altından taşıyordu). Oynatıcı çubuğu açıkken de.
	 */
	@Test
	public void yatayGenisTelefon() {
		YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
		shell("wm size 1080x2340");
		shell("wm density 420");
		waitIdle(3000);
		List<String> all = new ArrayList<>(deckAllCards("genis_yatay"));
		// Yatayda kart geniş ve üstte (oynatıcı çubuğunun yeri altta)
		int[] cw = onMain(a -> {
			if (!(a.getActiveFragment() instanceof YoldaDeckFragment d)) return new int[]{0, 1, 0, 0};
			androidx.recyclerview.widget.RecyclerView rv = findRv(d.getView());
			if (rv == null) return new int[]{0, 1, 0, 0};
			View best = null;
			int mid = rv.getWidth() / 2, bd = Integer.MAX_VALUE;
			for (int i = 0; i < rv.getChildCount(); i++) {
				View c = rv.getChildAt(i);
				int dd = Math.abs((c.getLeft() + c.getRight()) / 2 - mid);
				if (dd < bd) {
					bd = dd;
					best = c;
				}
			}
			View card = (best instanceof ViewGroup g && g.getChildCount() > 0) ? g.getChildAt(0) : best;
			return (card == null) ? new int[]{0, 1, 0, 0} : new int[]{card.getWidth(), rv.getWidth(), card.getTop(), rv.getHeight()};
		});
		android.util.Log.i(TAG, "Yatay kart: " + cw[0] + "/" + cw[1] + " px genişlik, üstten " + cw[2] + " px");
		// yatayda tek kart alanı doldurur
		float minW = 0.7f;
		assertTrue("Yatayda kart listenin en az %" + Math.round(minW * 100) + "'i genişliğinde olmalı: " + cw[0] + "/" + cw[1], cw[0] >= cw[1] * minW);
		assertTrue("Yatayda kart üstte olmalı: " + cw[2], cw[2] <= Math.round(8 * ctx().getResources().getDisplayMetrics().density));
		onMain(a -> {
			a.getControlPanel().setVisibility(View.VISIBLE);
			return null;
		});
		waitIdle(1500);
		all.addAll(audit("genis_yatay_cubuklu_deste"));
		onMain(a -> {
			a.getControlPanel().setVisibility(View.GONE);
			return null;
		});
		for (int id : SCREENS) {
			onMain(a -> a.showFragment(id));
			waitIdle(1800);
			all.addAll(audit("genis_yatay_" + ctx().getResources().getResourceEntryName(id)));
		}
		assertTrue(fmt(all), all.isEmpty());
	}

	/**
	 * Oynatıcı çubuğu açılınca içerik itilmez: arama kutusu yerinde kalır, ızgara küçülmez; çubuk arama
	 * kutusunun üstünde yüzer. Kart destesinde çubuk gösterilmez (kartlar tüm yüksekliği kullanır).
	 */
	@Test
	public void cubukAcilincaDuzenKaymaz() {
		onMain(a -> a.showFragment(R.id.yolda_channels_fragment));
		waitIdle(1800);
		int[] before = onMain(this::searchAndBody);
		onMain(a -> {
			a.getControlPanel().setVisibility(View.VISIBLE);
			return null;
		});
		waitIdle(1500);
		int[] after = onMain(this::searchAndBody);
		int[] bar = onMain(a -> {
			int[] l = new int[2];
			a.getControlPanel().getLocationOnScreen(l);
			return new int[]{l[1], l[1] + a.getControlPanel().getHeight(), a.getControlPanel().getVisibility()};
		});
		android.util.Log.i(TAG, "Arama y " + before[0] + "→" + after[0] + ", gövde " + before[1] + "→" + after[1]
				+ ", çubuk " + bar[0] + "-" + bar[1]);
		assertEquals("Arama kutusu yerinde kalmalı", before[0], after[0]);
		assertEquals("İçerik küçülmemeli", before[1], after[1]);
		assertEquals("Çubuk görünmeli", View.VISIBLE, bar[2]);
		assertTrue("Çubuk arama kutusunun üstünde olmalı", bar[1] <= after[0] + 2);
		screenshot("cubuk_kanallar");
		onMain(a -> a.showFragment(R.id.home_fragment));
		waitIdle(1500);
		assertEquals("Destede çubuk gizli", View.GONE, onMain(a -> a.getControlPanel().getVisibility()).intValue());
		onMain(a -> {
			a.getControlPanel().setVisibility(View.GONE);
			return null;
		});
	}

	/** Kanallar ekranındaki arama kutusunun üst kenarı ve gövdenin yüksekliği. */
	private int[] searchAndBody(MainActivityDelegate a) {
		View root = a.getActiveFragment().getView();
		View search = findEdit(root);
		int[] l = new int[2];
		if (search != null) search.getLocationOnScreen(l);
		return new int[]{(search != null) ? l[1] : -1, a.getBody().getHeight()};
	}

	private static View findEdit(View v) {
		if (v instanceof android.widget.EditText) return v;
		if (v instanceof ViewGroup g) {
			for (int i = 0; i < g.getChildCount(); i++) {
				View f = findEdit(g.getChildAt(i));
				if (f != null) return f;
			}
		}
		return null;
	}

	/** Menüde aşağıdaki bir ayar değişince sayfa başa atmaz (ekran yeniden kurulurken kaydırma yeri korunur). */
	@Test
	public void ayarDegisinceBasaAtmaz() {
		onMain(a -> {
			YoldaMenuFragment.open(a, YoldaMenuFragment.VOICE);
			return null;
		});
		waitIdle(1500);
		onMain(a -> { // bölümler kısa: kısa araç ekranı gibi, sayfa kaydırılacak boya iner
			View v = a.getActiveFragment().getView();
			ViewGroup.LayoutParams lp = v.getLayoutParams();
			lp.height = v.getHeight() / 3;
			v.setLayoutParams(lp);
			return null;
		});
		waitIdle(600);
		int y0 = onMain(a -> {
			ScrollView sv = firstScroll(a.getActiveFragment().getView());
			sv.scrollTo(0, sv.getChildAt(0).getHeight());
			return sv.getScrollY();
		});
		Assume.assumeTrue("Menü kaydırılacak kadar uzun değil", y0 > 0);
		for (int k = 0; k < 2; k++) { // iki kez: ayar eski hâline döner
			waitIdle(400);
			assertTrue("Mesajları sesli oku satırı bulunmalı", onMain(a -> {
				View v = textContaining(a.getActiveFragment().getView(), "Mesajları sesli oku");
				while ((v != null) && !v.isClickable()) v = (View) v.getParent();
				return (v != null) && v.performClick();
			}));
			waitIdle(1200);
			int y = onMain(a -> firstScroll(a.getActiveFragment().getView()).getScrollY());
			assertTrue("Ayar değişince sayfa başa atmamalı (önce " + y0 + ", sonra " + y + ")", y >= (y0 * 0.8));
		}
	}

	private static ScrollView firstScroll(View v) {
		if (v instanceof ScrollView s) return s;
		if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) {
			ScrollView s = firstScroll(g.getChildAt(i));
			if (s != null) return s;
		}
		return null;
	}

	private static View textContaining(View v, String s) {
		if ((v instanceof TextView tv) && (tv.getText() != null) && tv.getText().toString().contains(s)) return v;
		if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) {
			View r = textContaining(g.getChildAt(i), s);
			if (r != null) return r;
		}
		return null;
	}

	/**
	 * İlk kurulum sihirbazı: karşılama → Başla → "Adım 1 / 5" (emülatörde Shizuku yok); telefon kartlarından
	 * gelince sihirbaz değil izin listesi. Ekran görüntüleri tasarımla karşılaştırmak için.
	 */
	@Test
	public void kurulumSihirbazi() {
		org.junit.Assume.assumeFalse("Araç modu zaten hazır", YoldaInstaller.isCarReady(ctx()) && YoldaInstaller.seenInCar(ctx()));
		onMain(a -> {
			a.showFragment(R.id.yolda_setup_fragment);
			return null;
		});
		waitIdle(2000);
		screenshot("kurulum_0_karsilama");
		assertTrue("Karşılama görünmeli", onMain(a -> textContaining(a.findViewById(R.id.main_activity), "arabana çıkaralım") != null));
		boolean clicked = onMain(a -> {
			View b = textContaining(a.findViewById(R.id.main_activity), "Başla");
			if (b == null) return false;
			b.performClick();
			return true;
		});
		assertTrue("Başla düğmesi olmalı", clicked);
		waitIdle(1500);
		screenshot("kurulum_1_shizuku_indir");
		assertTrue("Adım 1 / 5 görünmeli", onMain(a -> textContaining(a.findViewById(R.id.main_activity), "Adım 1 / 5") != null));
		assertTrue("Shizuku'yu indir düğmesi", onMain(a -> textContaining(a.findViewById(R.id.main_activity), "Doğrudan indir") != null));
		onMain(a -> {
			a.showFragment(R.id.home_fragment);
			return null;
		});
		waitIdle(1000);
		onMain(a -> {
			YoldaSetupFragment.openPerms(a);
			return null;
		});
		waitIdle(1500);
		screenshot("kurulum_telefon_izinleri");
		assertTrue("Kartlardan gelince izin listesi", onMain(a -> textContaining(a.findViewById(R.id.main_activity), "Telefon ekranı için izinler") != null));
		onMain(a -> {
			a.showFragment(R.id.home_fragment);
			return null;
		});
		waitIdle(800);
	}

	/** Büyük yazı (Erişilebilirlik → yazı boyutu %130): yatayda kartlar ve ekranlar taşmamalı. */
	@Test
	public void buyukYazi() {
		shell("settings put system font_scale 1.3");
		YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
		waitIdle(3000);
		onMain(a -> a.showFragment(R.id.yolda_menu_fragment));
		waitIdle(800);
		onMain(a -> a.showFragment(R.id.home_fragment));
		waitIdle(2000);
		// Boş ekranda denetlenecek yazı olmadığından test geçiyordu (v2-326'dan beri büyük yazıda ekran boştu)
		String shape = onMain(YoldaUiUxTest::screenShape);
		Log.i(TAG, "Büyük yazı ekranı: " + shape);
		screenshot("buyuk_yazi_ana");
		int texts = onMain(a -> shownTexts(a.findViewById(R.id.main_activity)));
		assertTrue("Büyük yazıda ana ekran boş (" + texts + " yazı) — " + shape, texts >= 5);
		List<String> all = new ArrayList<>(deckAllCards("buyuk_yazi"));
		assertTrue(fmt(all), all.isEmpty());
	}

	/**
	 * Ekran ayarları art arda değişince (görüntü boyutu / yoğunluk değişip geri alınır, uygulama yeniden açılır,
	 * yazı büyütülür, ekran döner) ana ekran boş kalmamalı. Tam test turunda "geniş yatay" testinin ardından
	 * büyük yazı ekranı bomboş geliyordu; açılış bekçisi yeniden kursa da boş kalıyordu.
	 */
	@Test
	public void ekranAyarlariDegisinceBosKalmaz() {
		YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
		shell("wm size 1080x2340");
		shell("wm density 420");
		waitIdle(3000);
		shell("wm size reset");
		shell("wm density reset");
		shell("settings put system font_scale 1.0");
		scenario.close();
		scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
		waitIdle(3000);
		shell("settings put system font_scale 1.3");
		YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
		waitIdle(3000);
		onMain(a -> a.showFragment(R.id.yolda_menu_fragment));
		waitIdle(800);
		onMain(a -> a.showFragment(R.id.home_fragment));
		waitIdle(7000); // açılış bekçisi 2,5 ve 6 sn'de bakar
		String shape = onMain(YoldaUiUxTest::screenShape);
		Log.i(TAG, "Ayar değişimi sonrası ekran: " + shape);
		screenshot("ayar_degisimi_sonrasi");
		int texts = onMain(a -> shownTexts(a.findViewById(R.id.main_activity)));
		assertTrue("Ekran ayarları değişince ana ekran boş (" + texts + " yazı) — " + shape, texts >= 5);
	}

	/** Ekranda gerçekten görünen (boş olmayan) yazı sayısı. */
	private static int shownTexts(View v) {
		if ((v == null) || !v.isShown() || (v.getAlpha() < 0.05f)) return 0;
		int n = 0;
		if ((v instanceof TextView t) && (t.getText().length() > 0) && (t.getWidth() > 0) && (t.getHeight() > 0)) n++;
		if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) n += shownTexts(g.getChildAt(i));
		return n;
	}

	/** Boş ekran tanısı: ana parçaların görünürlüğü ve boyutu. */
	private static String screenShape(MainActivityDelegate a) {
		StringBuilder b = new StringBuilder();
		b.append("font ").append(a.getContext().getResources().getConfiguration().fontScale);
		View root = a.findViewById(R.id.main_activity);
		b.append(" · kök ").append(sz(root));
		View rail = a.getYoldaRail();
		b.append(" · sütun ").append(sz(rail));
		b.append(" · gövde ").append(sz(a.getBody()));
		androidx.fragment.app.Fragment f = a.getActiveFragment();
		b.append(" · sayfa ").append((f == null) ? "yok" : f.getClass().getSimpleName() + (f.isHidden() ? " gizli" : "")
				+ " " + sz(f.getView()));
		if (f instanceof YoldaDeckFragment d) b.append(" · boş? ").append(d.looksEmpty()).append(" kart ").append(d.getDeck().size());
		if ((f != null) && (f.getView() != null)) b.append(" · zincir ").append(MainActivityDelegate.heightChain(f.getView(), root));
		return b.toString();
	}

	private static String sz(View v) {
		if (v == null) return "null";
		String vis = (v.getVisibility() == View.VISIBLE) ? "" : ((v.getVisibility() == View.GONE) ? " GONE" : " INVIS");
		String kids = (v instanceof ViewGroup g) ? (" c" + g.getChildCount()) : "";
		return v.getWidth() + "x" + v.getHeight() + vis + (v.isShown() ? "" : " gizli") + " a" + v.getAlpha() + kids;
	}

	/** Destedeki her kart sırayla ortaya getirilip denetlenir (her kartın içeriği farklı). */
	private List<String> deckAllCards(String mode) {
		onMain(a -> a.showFragment(R.id.home_fragment));
		waitIdle(2000);
		int n = onMain(a -> (a.getActiveFragment() instanceof YoldaDeckFragment d) ? d.getDeck().size() : 0);
		List<String> all = new ArrayList<>();
		for (int i = 0; i < n; i++) {
			int pos = i;
			onMain(a -> {
				if (a.getActiveFragment() instanceof YoldaDeckFragment d) d.scrollToCard(pos);
				return null;
			});
			waitIdle(900);
			String key = onMain(a -> (a.getActiveFragment() instanceof YoldaDeckFragment d)
					? d.getDeck().get(pos).type() : "?");
			all.addAll(audit(mode + "_kart_" + pos + "_" + key));
			if (onMain(a -> (a.getActiveFragment() instanceof YoldaDeckFragment d) && d.headerCutForTest())) all.add(mode + "_kart_" + pos + ": üst satırda düğmeler kesik");
		}
		return all;
	}

	/** Oynatıcı çubuğu: görünür yapılıp ayrıca denetlenir (dikey ve araç boyutu). */
	/** Her tema (canlı, Asil, Yumuşak) kart destesinde denetlenir; ekran görüntüleri kaydedilir. */
	@Test
	public void temalarDeste() {
		YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
		android.content.SharedPreferences p = ctx().getSharedPreferences(me.aap.fermata.ui.view.YoldaStyle.PREFS,
				android.content.Context.MODE_PRIVATE);
		List<String> all = new ArrayList<>();
		try {
			for (int i = 0; i < me.aap.fermata.ui.view.YoldaStyle.THEMES.length; i++) {
				p.edit().putInt("theme", i).commit();
				onMain(a -> a.showFragment(R.id.yolda_menu_fragment));
				waitIdle(800);
				onMain(a -> a.showFragment(R.id.home_fragment));
				waitIdle(2000);
				int idx = i;
				assertEquals("Tema uygulanmalı", idx, onMain(a -> me.aap.fermata.ui.view.YoldaStyle.index(a.getContext())).intValue());
				all.addAll(audit("tema_" + i + "_deste"));
			}
		} finally {
			p.edit().putInt("theme", 0).commit();
		}
		assertTrue(fmt(all), all.isEmpty());
	}

	@Test
	public void oynaticiCubugu() {
		onMain(a -> {
			a.showFragment(R.id.home_fragment);
			ControlPanelView cp = a.getControlPanel();
			cp.setVisibility(View.VISIBLE);
			return null;
		});
		waitIdle(1500);
		List<String> issues = audit("oynatici_dikey");
		assertTrue("Oynatıcı çubuğu kurulmalı", onMain(a -> a.getControlPanel().getYoldaBar() != null));
		aracEkrani();
		waitIdle(2500);
		onMain(a -> {
			a.getControlPanel().setVisibility(View.VISIBLE);
			return null;
		});
		waitIdle(1000);
		issues.addAll(audit("oynatici_arac"));
		assertTrue(fmt(issues), issues.isEmpty());
	}

	/** Alçak ekranda (küçük araç ekranı, yan çevrilmiş telefon) uzun şarkı adı düğmeleri ezmez, hiçbir şey taşmaz. */
	@Test
	public void simdiCaliyorAlcakEkrandaSigar() {
		List<String> issues = new ArrayList<>();
		try {
			YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
			for (int[] s : new int[][]{{640, 320}, {720, 360}, {800, 384}}) {
				int dpi = (int) Math.floor(160 * Math.min(1280f / s[0], 640f / s[1])); // ekran 1280x640'tan büyüyemiyor
				shell("wm size " + Math.round(s[1] * dpi / 160f) + "x" + Math.round(s[0] * dpi / 160f)); // doğal (dikey) yön
				shell("wm density " + dpi);
				waitIdle(3000);
				int w = onMain(a -> Math.round(a.findViewById(R.id.main_activity).getWidth() / a.getContext().getResources().getDisplayMetrics().density));
				if (Math.abs(w - s[0]) > 60) issues.add("ekran " + w + " dp, istenen " + s[0]);
				String nm = "simdi_caliyor_" + s[0] + "x" + s[1];
				for (boolean queue : new boolean[]{false, true}) {
					onMain(a -> {
						a.showFragment(R.id.home_fragment);
						YoldaNowPlaying.expect("Bir Derdim Var Artık Tutamam İçimde Gitsem Nereye Kadar", "Mor ve Ötesi", null);
						YoldaNowPlaying.show(a);
						return null;
					});
					waitIdle(1500);
					if (queue) onMain(a -> {
						YoldaNowPlaying.fillQueueForTest(a);
						return null;
					});
					waitIdle(1500);
					for (String i : audit(nm + (queue ? "_sira" : ""))) if (!i.contains("Bir Derdim")) issues.add(i); // tek satırda uzun adın sonu "…" olabilir
					int over = onMain(YoldaNowPlaying::overflowForTest);
					if (over != 0) issues.add(nm + (queue ? " sıra varken" : "") + ": " + over + " dp taşıyor");
				}
			}
		} finally {
			YoldaNowPlaying.clearExpected();
			onMain(a -> {
				YoldaNowPlaying.hide(a);
				return null;
			});
			shell("wm size reset");
			shell("wm density reset");
			YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED));
		}
		assertTrue(fmt(issues), issues.isEmpty());
	}

	/** Tek "Şimdi çalıyor" ekranı: dikey telefon ve araç boyutunda. */
	@Test
	public void simdiCaliyorEkrani() {
		onMain(a -> {
			YoldaNowPlaying.expect("Şımarık", "Tarkan", null);
			YoldaNowPlaying.show(a);
			return null;
		});
		waitIdle(1500);
		assertTrue("Şimdi çalıyor açılmalı", onMain(YoldaNowPlaying::isShown));
		List<String> issues = audit("simdi_caliyor_dikey");
		aracEkrani();
		waitIdle(3000);
		onMain(a -> {
			YoldaNowPlaying.expect("Şımarık", "Tarkan", null);
			YoldaNowPlaying.show(a);
			return null;
		});
		waitIdle(1500);
		issues.addAll(audit("simdi_caliyor_arac"));
		// sol sütun tam örtülüyken gizli, kapanınca geri gelir (arkada açık kalıyordu, 26 Ara)
		if (onMain(a -> a.getYoldaRail().getVisibility() == View.VISIBLE)) issues.add("Şimdi çalıyor açıkken sütun arkada görünür");
		onMain(YoldaNowPlaying::hide);
		waitIdle(1000);
		if (onMain(a -> a.getYoldaRail().getVisibility() != View.VISIBLE)) issues.add("Şimdi çalıyor kapanınca sütun geri gelmedi");
		YoldaNowPlaying.clearExpected();
		assertTrue(fmt(issues), issues.isEmpty());
	}

	/**
	 * Tasarım "Yolda · araçta arama ekranları": gelen arama, görüşmede, sessizde, küçültülmüş şerit, bitti.
	 * Emülatörde gerçek arama yok: telefon durumu elle verilir. Dikey ve araç boyutunda; ekrana sığmalı.
	 */
	@Test
	public void aramaEkranlari() {
		List<String> issues = new ArrayList<>();
		for (String mode : new String[]{"dikey", "arac"}) {
			if (mode.equals("arac")) {
				aracEkrani();
				waitIdle(3000);
			}
			onMain(a -> {
				me.aap.fermata.ui.view.YoldaCallScreen.simulate(a, android.telephony.TelephonyManager.CALL_STATE_RINGING, "05321234567");
				return null;
			});
			waitIdle(1200);
			assertTrue("Arama gelince bildirim çıkmalı", onMain(me.aap.fermata.ui.view.YoldaCallScreen::isStripShown));
			assertTrue("Arama gelince sayfa örtülmemeli", !onMain(me.aap.fermata.ui.view.YoldaCallScreen::isShown));
			issues.addAll(audit("arama_" + mode + "_0_bildirim"));
			onMain(a -> {
				me.aap.fermata.ui.view.YoldaCallScreen.tapStripForTest(a);
				return null;
			});
			waitIdle(1200);
			assertTrue("Bildirime dokununca gelen arama ekranı açılmalı", onMain(me.aap.fermata.ui.view.YoldaCallScreen::isShown));
			issues.addAll(audit("arama_" + mode + "_1_gelen"));
			onMain(a -> {
				me.aap.fermata.ui.view.YoldaCallScreen.simulate(a, android.telephony.TelephonyManager.CALL_STATE_OFFHOOK, null);
				return null;
			});
			waitIdle(1200);
			issues.addAll(audit("arama_" + mode + "_2_gorusme"));
			onMain(a -> {
				me.aap.fermata.ui.view.YoldaCallScreen.setMutedForTest(a, true);
				return null;
			});
			waitIdle(800);
			issues.addAll(audit("arama_" + mode + "_3_sessiz"));
			onMain(a -> {
				me.aap.fermata.ui.view.YoldaCallScreen.minimizeForTest(a);
				return null;
			});
			waitIdle(1000);
			assertTrue("Küçültünce şerit kalmalı", onMain(me.aap.fermata.ui.view.YoldaCallScreen::isStripShown));
			assertTrue("Küçültünce tam ekran kapanmalı", !onMain(me.aap.fermata.ui.view.YoldaCallScreen::isShown));
			issues.addAll(audit("arama_" + mode + "_4_serit"));
			onMain(a -> { // tasarım 12: şeridin tamamı dokunulabilir, "Aç" düğmesi yok
				me.aap.fermata.ui.view.YoldaCallScreen.tapStripForTest(a);
				return null;
			});
			waitIdle(1000);
			assertTrue("Şeride dokununca arama ekranı açılmalı", onMain(me.aap.fermata.ui.view.YoldaCallScreen::isShown));
			assertTrue("Açılınca şerit kalkmalı", !onMain(me.aap.fermata.ui.view.YoldaCallScreen::isStripShown));
			onMain(a -> { // şeritten yeniden aç, sonra arama bitsin: bitti ekranı
				me.aap.fermata.ui.view.YoldaCallScreen.simulate(a, android.telephony.TelephonyManager.CALL_STATE_RINGING, "05321234567");
				me.aap.fermata.ui.view.YoldaCallScreen.simulate(a, android.telephony.TelephonyManager.CALL_STATE_OFFHOOK, null);
				me.aap.fermata.ui.view.YoldaCallScreen.tapStripForTest(a);
				me.aap.fermata.ui.view.YoldaCallScreen.simulate(a, android.telephony.TelephonyManager.CALL_STATE_IDLE, null);
				return null;
			});
			waitIdle(1000);
			assertTrue("Arama bitince bitti ekranı görünmeli", onMain(me.aap.fermata.ui.view.YoldaCallScreen::isShown));
			assertTrue("Arama bitince şerit kalmamalı", !onMain(me.aap.fermata.ui.view.YoldaCallScreen::isStripShown));
			issues.addAll(audit("arama_" + mode + "_5_bitti"));
			waitIdle(6000);
			assertTrue("Bitti ekranı kendiliğinden kapanmalı", !onMain(me.aap.fermata.ui.view.YoldaCallScreen::isShown));
		}
		assertTrue(fmt(issues), issues.isEmpty());
	}

	/**
	 * Tasarım "Yolda · araçta Maps dönüş kartı": Maps arka planda yol tarif ederken Navigasyon kartı dönüşü gösterir
	 * (deste öne kayar), son 100 m'de vurgulanır; başka sayfada üstte yol şeridi sayfayı aşağı iter; dokununca
	 * Maps açılır; yol tarifi bitince şerit kalkar; varışta "Vardınız". Dikey ve araç boyutunda.
	 */
	@Test
	public void yolTarifiKarti() {
		List<String> issues = new ArrayList<>();
		try {
			for (String mode : new String[]{"arac", "dikey"}) {
				if (mode.equals("arac")) {
					aracEkrani();
				} else {
					shell("wm size reset");
					shell("wm density reset");
					YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT));
				}
				waitIdle(3000);
				onMain(a -> {
					YoldaMapsNav.reset();
					a.showFragment(R.id.home_fragment);
					return null;
				});
				waitIdle(2000);
				onMain(a -> {
					YoldaMapsNav.simulate("300 m", "Atatürk Caddesi'ne sağa dönün", "18 dk · 12 km · Varış 14:32");
					return null;
				});
				waitIdle(1500);
				boolean card = onMain(a -> (a.getActiveFragment() instanceof YoldaDeckFragment d) && d.showsNavCard());
				if (card) {
					int[] cur = onMain(a -> {
						YoldaDeckFragment d = (YoldaDeckFragment) a.getActiveFragment();
						return new int[]{d.currentCard(), d.getDeck().indexOf(YoldaDeck.NAV)};
					});
					assertEquals("Yol tarifi başlayınca deste Navigasyon kartına kaymalı", cur[1], cur[0]);
					String t = onMain(a -> allText(((YoldaDeckFragment) a.getActiveFragment()).cardView(cur[1])));
					assertTrue("Kartta mesafe ve sokak görünmeli: " + t, t.contains("300") && t.contains("Atatürk Caddesi"));
					assertTrue("Kartta varış ya da Maps etiketi görünmeli: " + t, t.contains("Varış") || t.contains("MAPS"));
					assertTrue("Ana ekranda kart varken şerit olmamalı", !onMain(me.aap.fermata.ui.view.YoldaNavStrip::isShown));
				} else {
					assertTrue("Kart görünmüyorsa ana ekranda yol şeridi olmalı", onMain(me.aap.fermata.ui.view.YoldaNavStrip::isShown));
				}
				issues.addAll(audit("yol_" + mode + "_1_kart"));
				onMain(a -> { // aynı adım, son 100 m: kart vurgulanır, yazılar yerinde güncellenir
					YoldaMapsNav.simulate("80 m", "Atatürk Caddesi'ne sağa dönün", "Varış 14:32");
					return null;
				});
				waitIdle(1200);
				if (card) {
					String t = onMain(a -> {
						YoldaDeckFragment d = (YoldaDeckFragment) a.getActiveFragment();
						return allText(d.cardView(d.getDeck().indexOf(YoldaDeck.NAV)));
					});
					assertTrue("Yaklaşınca mesafe güncellenmeli: " + t, t.contains("80") && !t.contains("300"));
					String half = onMain(a -> { // yol adının son satırı yarım görünmesin
						YoldaDeckFragment d = (YoldaDeckFragment) a.getActiveFragment();
						java.util.ArrayDeque<View> q = new java.util.ArrayDeque<>();
						q.add(d.cardView(d.getDeck().indexOf(YoldaDeck.NAV)));
						while (!q.isEmpty()) {
							View v = q.poll();
							if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) q.add(g.getChildAt(i));
							if (!(v instanceof android.widget.TextView tv) || !tv.getText().toString().startsWith("Atatürk") || (tv.getLayout() == null)) continue;
							int need = tv.getLayout().getHeight() + tv.getTotalPaddingTop() + tv.getTotalPaddingBottom();
							android.graphics.Rect r = new android.graphics.Rect();
							int seen = tv.getLocalVisibleRect(r) ? r.height() : 0;
							if (seen < tv.getLayout().getHeight() - 4) return seen + " / " + need + " px";
						}
						return "";
					});
					assertEquals("Yaklaşma kartında yol adı yarım kesilmemeli (" + mode + ")", "", half);
				}
				issues.addAll(audit("yol_" + mode + "_2_yaklasma"));
				onMain(a -> {
					a.showFragment(R.id.yolda_music);
					return null;
				});
				waitIdle(2000);
				assertTrue("Başka sayfada yol şeridi görünmeli", onMain(me.aap.fermata.ui.view.YoldaNavStrip::isShown));
				String st = onMain(me.aap.fermata.ui.view.YoldaNavStrip::textForTest);
				assertTrue("Şeritte mesafe ve sokak olmalı: " + st, (st != null) && st.contains("80") && st.contains("Atatürk"));
				int[] pad = onMain(a -> new int[]{a.getBody().getPaddingTop(),
						Math.round(58 * a.getContext().getResources().getDisplayMetrics().density)}); // sütunluda 14 + 48, sütunsuzda 80
				assertTrue("Şerit sayfayı örtmemeli, aşağı itmeli: üst pay " + pad[0] + " < " + pad[1], pad[0] >= pad[1]);
				issues.addAll(audit("yol_" + mode + "_3_serit"));
				assertTrue("Şeritte tarif kesik (" + mode + ")", !onMain(me.aap.fermata.ui.view.YoldaNavStrip::streetCutForTest));
				onMain(a -> { // yeni adım, sonra yol tarifi bırakıldı: şerit kalkar, pay geri gelir
					YoldaMapsNav.simulate("Kennedy Caddesi'ne sola dönün", "1,4 km", "9 dk · varış 14:32");
					return null;
				});
				waitIdle(800);
				st = onMain(me.aap.fermata.ui.view.YoldaNavStrip::textForTest);
				assertTrue("Şerit yeni adıma geçmeli: " + st, (st != null) && st.contains("1,4") && st.contains("Kennedy"));
				issues.addAll(audit("yol_" + mode + "_4_serit_sol"));
				onMain(a -> {
					YoldaMapsNav.simulateRemoved();
					return null;
				});
				waitIdle(1000);
				assertTrue("Yol tarifi bitince şerit kalkmalı", !onMain(me.aap.fermata.ui.view.YoldaNavStrip::isShown));
				int[] pad2 = onMain(a -> new int[]{a.getBody().getPaddingTop(),
						Math.round(58 * a.getContext().getResources().getDisplayMetrics().density)});
				assertTrue("Şerit kalkınca üst pay geri gelmeli: " + pad2[0], pad2[0] < pad2[1]);
				onMain(a -> { // hedefe yakınken bildirim kalkar: varış
					YoldaMapsNav.onDestination("Kadıköy Rıhtım");
					YoldaMapsNav.simulate("40 m", "Hedef sağda", null);
					YoldaMapsNav.simulateRemoved();
					return null;
				});
				waitIdle(1000);
				st = onMain(me.aap.fermata.ui.view.YoldaNavStrip::textForTest);
				assertTrue("Varışta şerit hedefi yazmalı: " + st, (st != null) && st.contains("Kadıköy Rıhtım"));
				onMain(a -> {
					a.showFragment(R.id.home_fragment);
					return null;
				});
				waitIdle(2000);
				if (card) {
					onMain(a -> {
						YoldaDeckFragment d = (YoldaDeckFragment) a.getActiveFragment();
						d.scrollToCard(d.getDeck().indexOf(YoldaDeck.NAV));
						return null;
					});
					waitIdle(1200); // kart kaydırılıp çizilsin
					String t = onMain(a -> {
						YoldaDeckFragment d = (YoldaDeckFragment) a.getActiveFragment();
						return allText(d.cardView(d.getDeck().indexOf(YoldaDeck.NAV)));
					});
					assertTrue("Varışta kart \"Vardın\" göstermeli: " + t, t.contains("VARDIN") && t.contains("Kadıköy Rıhtım"));
				}
				issues.addAll(audit("yol_" + mode + "_5_varis"));
				onMain(a -> {
					YoldaMapsNav.dismissArrival();
					return null;
				});
				waitIdle(800);
				assertTrue("Varış kapanınca şerit kalmamalı", !onMain(me.aap.fermata.ui.view.YoldaNavStrip::isShown));
				if (card) issues.addAll(audit("yol_" + mode + "_6_bos")); // yol tarifi bitince kartın boş hâli de sığmalı
			}
		} finally {
			onMain(a -> {
				YoldaMapsNav.reset();
				return null;
			});
		}
		assertTrue(fmt(issues), issues.isEmpty());
	}

	/** Görünümdeki bütün yazılar (iç içe). */
	private static String allText(@androidx.annotation.Nullable View v) {
		StringBuilder sb = new StringBuilder();
		collectText(v, sb);
		return sb.toString();
	}

	private static void collectText(@androidx.annotation.Nullable View v, StringBuilder sb) {
		if (v == null) return;
		if ((v instanceof android.widget.TextView t) && (t.getVisibility() == View.VISIBLE)) sb.append(t.getText()).append(" | ");
		if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) collectText(g.getChildAt(i), sb);
	}

	/** Tasarım 8 "Numara tuşla": Kişiler'den açılır; dikey ve araç boyutunda sığmalı, numara gruplu görünmeli. */
	@Test
	public void tusTakimi() {
		List<String> issues = new ArrayList<>();
		for (String mode : new String[]{"dikey", "arac"}) {
			if (mode.equals("arac")) { // araç ekranı yatay
				aracEkrani();
				waitIdle(3000);
			} else YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT));
			onMain(a -> {
				a.showFragment(R.id.yolda_contacts_fragment);
				return null;
			});
			waitIdle(1500);
			onMain(a -> {
				me.aap.fermata.ui.view.YoldaDialPad.open(a);
				me.aap.fermata.ui.view.YoldaDialPad.typeForTest(a, "05321234567");
				return null;
			});
			waitIdle(1000);
			assertTrue("Tuş takımı açılmalı", onMain(me.aap.fermata.ui.view.YoldaDialPad::isShown));
			assertTrue("Numara gruplu görünmeli", findText("0532 123 45 67"));
			// tasarım 15-17: zemin seçili temanın ışıkları (siyah düz zemin değil); tuşların altında harfler
			assertTrue("Tuş takımının zemini tema olmalı", onMain(a -> {
				ViewGroup host = a.findViewById(R.id.main_activity);
				for (int i = 0; i < host.getChildCount(); i++)
					if ((host.getChildAt(i) instanceof me.aap.fermata.ui.view.YoldaDialPad dp) && (dp.getChildCount() > 0))
						return dp.getChildAt(0) instanceof me.aap.fermata.ui.view.YoldaTwin;
				return false;
			}));
			if (mode.equals("dikey")) assertTrue("Tuşlarda harfler görünmeli", findText("ABC"));
			int[] ks = onMain(me.aap.fermata.ui.view.YoldaDialPad::keySizeDpForTest);
			String size = ks[0] + "x" + ks[1] + " dp (alan " + ks[2] + "x" + ks[3] + " dp, " + ((ks[4] == 1) ? "geniş" : "dar") + ")";
			Log.i(TAG, "Tuş boyu (" + mode + "): " + size);
			issues.addAll(audit("tus_takimi_" + mode)); // ekran görüntüsü önce: tuş küçükse neden görülsün
			assertTrue("0 tuşu ve Ara ekranın içinde olmalı (taşmamalı): " + size, ks[5] == 1);
			if (ks[3] >= 340) // gerçek araç ekranı ve telefon: büyük tuş
				assertTrue("Tuşlar büyük olmalı (en az 56 dp boy, 80 dp en): " + size, (ks[0] >= 56) && (ks[1] >= 80));
			else // çok kısa alan (test emülatörünün 400x320 dp "araç"ı): yine de parmakla basılır
				assertTrue("Tuşlar parmakla basılacak boyda olmalı (en az 56 dp boy, 44 dp en): " + size, (ks[0] >= 56) && (ks[1] >= 44));
			onMain(a -> {
				me.aap.fermata.ui.view.YoldaDialPad.close(a);
				return null;
			});
			waitIdle(500);
			assertTrue("Kapat ile kapanmalı", !onMain(me.aap.fermata.ui.view.YoldaDialPad::isShown));
		}
		assertTrue(fmt(issues), issues.isEmpty());
	}

	private boolean findText(String s) {
		return onMain(a -> {
			View root = ((Activity) a.getContext()).getWindow().getDecorView();
			return textContaining(root, s) != null;
		});
	}

	// ---- denetim ----

	private void auditAll(String mode) {
		List<String> all = new ArrayList<>();
		for (int id : SCREENS) {
			onMain(a -> a.showFragment(id));
			waitIdle(1800);
			String name = mode + "_" + ctx().getResources().getResourceEntryName(id);
			all.addAll(audit(name));
		}
		assertTrue(fmt(all), all.isEmpty());
	}

	/** Etkin pencerenin görünür öğelerini kurallara göre denetler, ekran görüntüsünü kaydeder. */
	private List<String> audit(String name) {
		screenshot(name);
		if (name.contains("folders")) onMain(a -> { // tanı: alt araç çubuğu ölçüleri
			Activity act = (Activity) a.getContext();
			View root = act.findViewById(R.id.main_activity);
			View tb = act.findViewById(R.id.tool_bar);
			View cp = act.findViewById(R.id.control_panel);
			StringBuilder sb = new StringBuilder("çubuk tanı: kök " + root.getHeight() + " pad " + root.getPaddingTop() + "/" + root.getPaddingBottom());
			int[] xy = new int[2];
			root.getLocationInWindow(xy);
			sb.append(" kökY ").append(xy[1]);
			tb.getLocationInWindow(xy);
			sb.append(" | tb y ").append(xy[1]).append(" h ").append(tb.getHeight()).append(" vis ").append(tb.getVisibility())
					.append(" tY ").append(tb.getTranslationY()).append(" lp ").append(tb.getLayoutParams().height);
			if (tb.getLayoutParams() instanceof androidx.constraintlayout.widget.ConstraintLayout.LayoutParams tl)
				sb.append(" bm ").append(tl.bottomMargin).append(" b2b ").append(tl.bottomToBottom).append(" b2t ").append(tl.bottomToTop);
			if (tb instanceof android.view.ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) {
				View ch = g.getChildAt(i);
				if (ch.getVisibility() == View.VISIBLE) sb.append(" [").append(ch.getClass().getSimpleName()).append(' ')
						.append(ch.getTop()).append('-').append(ch.getBottom()).append(" tY ").append(ch.getTranslationY()).append(']');
			}
			cp.getLocationInWindow(xy);
			sb.append(" | cp y ").append(xy[1]).append(" h ").append(cp.getHeight()).append(" vis ").append(cp.getVisibility());
			android.util.Log.i(TAG, sb.toString());
			report.add(sb.toString());
			return null;
		});
		List<String> issues = onMain(a -> check(a, name));
		for (String s : issues) Log.w(TAG, s);
		report.add("== " + name + ": " + (issues.isEmpty() ? "sorun yok" : (issues.size() + " sorun")));
		report.addAll(issues);
		return issues;
	}

	/** Ekrandaki öğelerin kural denetimi: küçük dokunma alanı, taşma, kesik yazı, üst üste binme (öteki testler de kullanır). */
	static List<String> check(MainActivityDelegate a, String name) {
			List<String> out = new ArrayList<>();
			Activity act = (Activity) a.getContext();
			View root = act.getWindow().getDecorView();
			float d = root.getResources().getDisplayMetrics().density;
			int sw = root.getWidth();
			int sh = root.getHeight();
			List<View> clickables = new ArrayList<>();
			collect(root, clickables, out, d, sw, sh, name);
			// üst üste binen dokunulabilir öğeler
			for (int i = 0; i < clickables.size(); i++) {
				for (int j = i + 1; j < clickables.size(); j++) {
					View v1 = clickables.get(i), v2 = clickables.get(j);
					if (isAncestor(v1, v2) || isAncestor(v2, v1)) continue;
					// Kaydırılabilir içeriğin üstünde yüzen düğme (sesli asistan) sorun değil: içerik kaydırılınca
					// altındaki öğe açığa çıkar ve sayfalar altta bunun için boşluk bırakır
					if (inScrollable(v1) != inScrollable(v2)) continue;
					// sahnenin kapak şeridi bütün sahneyi kaplar (kaydırmak için); düğmeler bilerek onun üstünde
					if (v1.getClass().getSimpleName().equals("Reel") != v2.getClass().getSimpleName().equals("Reel")) continue;
					// arama ekranı / şeridi bilerek alttakilerin üstünü örter: yalnız kendi içindeki çakışmalar sayılır
					if (inCallOverlay(v1) != inCallOverlay(v2)) continue;
					Rect r1 = rect(v1), r2 = rect(v2);
					Rect in = new Rect();
					if (!in.setIntersect(r1, r2)) continue;
					long ia = (long) in.width() * in.height();
					long small = Math.min((long) r1.width() * r1.height(), (long) r2.width() * r2.height());
					if ((small > 0) && (ia * 4 > small)) {
						out.add(name + ": üst üste binme — " + desc(v1) + " ↔ " + desc(v2));
					}
				}
			}
			return out;
	}

	/** Dar kutuda sözcüğün ortasından alt satıra geçen yazı ("Plak / a"); yoksa boş. */
	static String splitWord(android.widget.TextView t) {
		android.text.Layout l = t.getLayout();
		if ((l == null) || (t instanceof android.widget.EditText)) return "";
		CharSequence s = l.getText();
		for (int i = 0; i < l.getLineCount() - 1; i++) {
			int e = l.getLineEnd(i);
			if ((e > 0) && (e < s.length()) && Character.isLetter(s.charAt(e - 1)) && Character.isLetter(s.charAt(e))) return "sözcük bölünmüş: " + t.getText();
		}
		return "";
	}

	private static void collect(View v, List<View> clickables, List<String> out, float d, int sw, int sh, String name) {
		if ((v.getVisibility() != View.VISIBLE) || (v.getAlpha() < 0.05f) || (v.getScaleX() < 0.05f)) return;
		if (v instanceof WebView) return; // web sayfasının içi denetlenmez
		Rect full = rect(v);
		Rect vis = new Rect();
		boolean shown = v.getGlobalVisibleRect(vis);
		if (!shown || full.isEmpty()) return;
		boolean fullyVisible = (vis.width() == full.width()) && (vis.height() == full.height());
		boolean inScroll = inScrollable(v);

		if (!inScroll && ((full.left < -2) || (full.right > sw + 2)) && (full.width() < sw * 2)) {
			out.add(name + ": ekrandan taşıyor — " + desc(v));
		}
		clipped(v, out, d, name);
		if ((v.isClickable() || v.hasOnClickListeners()) && v.isEnabled() && fullyVisible && !(v instanceof ViewGroup
				&& ((ViewGroup) v).getChildCount() > 3 && full.height() > sh / 2)) {
			int wd = Math.round(full.width() / d), hd = Math.round(full.height() / d);
			if (Math.min(wd, hd) < MIN_TOUCH_DP) {
				out.add(name + ": küçük dokunma alanı " + wd + "×" + hd + " dp — " + desc(v));
			}
			clickables.add(v);
		}
		if ((v instanceof android.widget.TextView tv) && !(v instanceof android.widget.EditText) && fullyVisible) {
			textIssues(tv, out, d, name);
			String cut = splitWord(tv);
			if (!cut.isEmpty()) out.add(name + ": " + cut);
		}
		// Düğme kendi satırının (LinearLayout) dışına taşıyor: ortalı satır sığmayınca iki uçtaki düğme yarım görünür
		// (düzenle kipinde kart altındaki ‹ ve ev düğmesi, 19 Ara)
		if ((v.isClickable() || v.hasOnClickListeners()) && (v.getParent() instanceof android.widget.LinearLayout pl)
				&& (pl.getOrientation() == android.widget.LinearLayout.HORIZONTAL) && (pl.getWidth() > 0)
				&& ((v.getLeft() < -Math.round(2 * d)) || (v.getRight() > pl.getWidth() + Math.round(2 * d)))) {
			out.add(name + ": düğme satırına sığmıyor, kesik görünüyor — " + desc(v));
		}
		// Hızlı başlat düğmesi (daire + altında ad; yan yana kapsül biçimi değil): ad dairenin tam altında olmalı (araçta ad sola kaymıştı, 19 Ara)
		CharSequence cd = v.getContentDescription();
		if ((cd != null) && cd.toString().startsWith("Başlat: ") && (v instanceof android.widget.LinearLayout qg)
				&& (qg.getOrientation() == android.widget.LinearLayout.VERTICAL) && (qg.getChildCount() >= 2)
				&& (qg.getChildAt(0).getVisibility() == View.VISIBLE) && (qg.getChildAt(1) instanceof android.widget.TextView lb)
				&& (lb.getVisibility() == View.VISIBLE) && (lb.getWidth() > 0)) {
			// Tek satırlı TextView yatay kaydırmalı düzen kurar (çok geniş): yazının yeri düzenden değil, kutunun ortası
			// ve yazı hizasından (ortalı ya da kutuyu dolduruyor) çıkarılır
			Rect dr = rect(qg.getChildAt(0)), lr = rect(lb);
			int avail = lr.width() - lb.getTotalPaddingLeft() - lb.getTotalPaddingRight();
			float tw = lb.getPaint().measureText(String.valueOf(lb.getText()));
			boolean centered = ((lb.getGravity() & android.view.Gravity.HORIZONTAL_GRAVITY_MASK) == android.view.Gravity.CENTER_HORIZONTAL)
					|| (tw >= avail - d);
			float off = lr.exactCenterX() - dr.exactCenterX();
			if (!centered || (Math.abs(off) > 3 * d)) {
				out.add(name + ": ad simgenin altında ortalı değil (" + (centered ? (Math.round(off / d) + " dp") : "yazı kutuda sola yaslı") + ") — " + desc(lb));
			}
		}
		if (v instanceof ViewGroup g) {
			for (int i = 0; i < g.getChildCount(); i++) collect(g.getChildAt(i), clickables, out, d, sw, sh, name);
		}
	}

	/**
	 * Yazı kusurları: sözcüğün ortadan bölünmesi ("Na/vig/as/yon", "Rady/o") ve büyük başlığın "…" ile kesilmesi
	 * ("Kaldığı…"). İkisi de ekranı amatör gösterir.
	 */
	private static void textIssues(android.widget.TextView tv, List<String> out, float d, String name) {
		android.text.Layout l = tv.getLayout();
		CharSequence t = tv.getText();
		if ((l == null) || (t == null) || (t.length() < 2)) return;
		for (int i = 0; i < l.getLineCount() - 1; i++) {
			int end = l.getLineEnd(i);
			if ((end <= 0) || (end >= t.length())) continue;
			if (Character.isLetter(t.charAt(end - 1)) && Character.isLetter(t.charAt(end))) {
				out.add(name + ": sözcük ortadan bölünmüş — " + desc(tv));
				return;
			}
		}
		// İlk sözcüğü bile sığmayan yazı ("Kaldığı…", "YouTu…", "Pazart…"): boyutu ne olursa olsun kusur. Uzun
		// alt yazının sonda "…" ile kısalması olağan; ama hiçbir sözcüğü tam görünmeyen yazı okunmaz.
		for (int i = 0; i < l.getLineCount(); i++) {
			if (l.getEllipsisCount(i) <= 0) continue;
			int ls = l.getLineStart(i);
			int shown = Math.max(0, Math.min(t.length(), ls + l.getEllipsisStart(i)));
			String vis = t.subSequence(ls, shown).toString().trim();
			if ((vis.length() < t.length() - ls) && (vis.indexOf(' ') < 0)) {
				out.add(name + ": ilk sözcük bile sığmıyor (\"" + vis + "…\") — " + desc(tv));
				return;
			}
		}
		// son harfin ucu kutunun dışında kalıyor mu ("Yolculuk", "Ara"): mürekkep, yazının çizim payından geniş
		boolean mixed = (t instanceof android.text.Spanned s) && (s.getSpans(0, t.length(), android.text.style.MetricAffectingSpan.class).length > 0); // iki boylu yazı tek kalemle ölçülmez
		for (int i = 0; (i < l.getLineCount()) && (tv.getShadowRadius() == 0) && !mixed; i++) {
			if (l.getEllipsisCount(i) > 0) continue;
			android.graphics.Rect ink = new android.graphics.Rect();
			int st = l.getLineStart(i), en = l.getLineVisibleEnd(i);
			if (en <= st) continue;
			tv.getPaint().getTextBounds(t.toString(), st, en, ink);
			float right = l.getLineLeft(i) + ink.right - tv.getScrollX(), room = tv.getWidth() - tv.getCompoundPaddingLeft() - tv.getCompoundPaddingRight();
			if (right > room + 1.2f) {
				out.add(name + ": son harfin ucu kesik (" + Math.round(right - room) + " px) — " + desc(tv));
				return;
			}
		}
		float sp = tv.getTextSize() / tv.getResources().getDisplayMetrics().scaledDensity;
		if (sp >= 20) {
			for (int i = 0; i < l.getLineCount(); i++) {
				if (l.getEllipsisCount(i) > 0) {
					out.add(name + ": başlık kesik — " + desc(tv));
					return;
				}
			}
		}
	}

	/**
	 * Kabına sığmayan öğe: düğme, yazı ya da resim kendi kabının (kart, satır) dışına taşıyor ve kesik görünüyor.
	 * Kaydırılan kaplar (liste, yatay şerit) sayılmaz; çok soluk süs simgeleri (zemin işareti) bilerek taşar.
	 */
	private static void clipped(View v, List<String> out, float d, String name) {
		if (v.getAlpha() < 0.3f) return;
		boolean leaf = (v instanceof android.widget.TextView) || (v instanceof android.widget.ImageView)
				|| v.isClickable() || v.hasOnClickListeners();
		if (!leaf || (v.getWidth() <= 0) || (v.getHeight() <= 0)) return;
		int tol = Math.round(3 * d);
		// v'nin konumu, sırayla her üst kabın içinde (yerleşim koordinatları; ölçek / kaydırma animasyonu hariç)
		int x = v.getLeft(), y = v.getTop();
		ViewParent p = v.getParent();
		for (int depth = 0; (depth < 10) && (p instanceof ViewGroup pg); depth++) {
			if (isScrollContainer(pg) || (pg.getWidth() <= 0) || (pg.getHeight() <= 0)) return;
			int over = Math.max(Math.max(-x, -y), Math.max(x + v.getWidth() - pg.getWidth(), y + v.getHeight() - pg.getHeight()));
			if (over > tol) {
				String m = name + ": kesik / kabına sığmıyor (" + Math.round(over / d) + " dp taşıyor) — " + desc(v)
						+ " ⊂ " + desc(pg);
				if (!out.contains(m)) out.add(m);
				return;
			}
			x += pg.getLeft() - pg.getScrollX();
			y += pg.getTop() - pg.getScrollY();
			p = pg.getParent();
		}
	}

	private static androidx.recyclerview.widget.RecyclerView findRv(View v) {
		if (v instanceof androidx.recyclerview.widget.RecyclerView r) return r;
		if (v instanceof ViewGroup g) {
			for (int i = 0; i < g.getChildCount(); i++) {
				androidx.recyclerview.widget.RecyclerView r = findRv(g.getChildAt(i));
				if (r != null) return r;
			}
		}
		return null;
	}

		private static boolean isScrollContainer(ViewGroup g) {
		String n = g.getClass().getName();
		return (g instanceof ScrollView) || (g instanceof HorizontalScrollView) || (g instanceof android.widget.AbsListView)
				|| n.contains("RecyclerView") || n.contains("ViewPager") || n.contains("NestedScrollView")
				|| n.contains("DecorView") || (g.getParent() == null);
	}

	private static boolean inScrollable(View v) {
		for (ViewParent p = v.getParent(); p instanceof View; p = p.getParent()) {
			if ((p instanceof HorizontalScrollView) || (p instanceof ScrollView)
					|| p.getClass().getName().contains("RecyclerView")) return true;
		}
		return false;
	}

	private static boolean isAncestor(View a, View b) {
		for (ViewParent p = b.getParent(); p instanceof View; p = p.getParent()) if (p == a) return true;
		return false;
	}

	private static Rect rect(View v) {
		int[] l = new int[2];
		v.getLocationOnScreen(l);
		return new Rect(l[0], l[1], l[0] + v.getWidth(), l[1] + v.getHeight());
	}

	private static String desc(View v) {
		String id = "";
		try {
			if (v.getId() != View.NO_ID) id = "#" + v.getResources().getResourceEntryName(v.getId());
		} catch (Exception ignore) {
		}
		CharSequence cd = v.getContentDescription();
		String text = (v instanceof android.widget.TextView tv) ? ("\"" + tv.getText() + "\"") : "";
		return v.getClass().getSimpleName() + id + " " + text + ((cd != null) ? (" (" + cd + ")") : "");
	}

	private static boolean inCallOverlay(View v) {
		for (View p = v; p != null; p = (p.getParent() instanceof View pv) ? pv : null) {
			String n = p.getClass().getName();
			if (n.startsWith("me.aap.fermata.ui.view.YoldaCallScreen") || n.startsWith("me.aap.fermata.ui.view.YoldaDialPad")) return true;
		}
		return false;
	}

	private static String fmt(List<String> issues) {
		return issues.isEmpty() ? "" : (issues.size() + " UI/UX sorunu:\n" + String.join("\n", issues));
	}

	// ---- ekran görüntüsü ve rapor ----

	/** Ekran görüntüsü adının önü (aynı denetimleri başka görünümde koşan sınıf kendi adını verir). */
	String shotPrefix() {
		return "";
	}

	void screenshot(String name0) {
		String name = shotPrefix() + name0;
		// Kabuk ile doğrudan /data/local/tmp'ye: test bitince uygulama kaldırılsa da CI dosyaları alır
		shell("mkdir -p " + SHOT_DIR);
		shell("screencap -p " + SHOT_DIR + "/" + name + ".png");
		try {
			Bitmap b = ui().takeScreenshot();
			if (b == null) return;
			File f = new File(outDir(), name + ".png");
			try (FileOutputStream out = new FileOutputStream(f)) {
				b.compress(Bitmap.CompressFormat.PNG, 90, out);
			}
		} catch (Exception ex) {
			Log.w(TAG, "Ekran görüntüsü alınamadı: " + name, ex);
		}
	}

	private void writeReport() {
		try (FileOutputStream out = new FileOutputStream(new File(outDir(), "rapor.txt"), true)) {
			for (String s : report) out.write((s + "\n").getBytes(java.nio.charset.StandardCharsets.UTF_8));
		} catch (Exception ignore) {
		}
		shell("mkdir -p " + SHOT_DIR);
		shell("cp " + new File(outDir(), "rapor.txt").getAbsolutePath() + " " + SHOT_DIR + "/" + shotPrefix() + "rapor.txt");
		for (String s : report) Log.i(TAG, "RAPOR " + s);
	}

	private static final String SHOT_DIR = "/data/local/tmp/yolda-ui";

	private static File outDir() {
		File d = new File(ctx().getExternalFilesDir(null), "ui");
		//noinspection ResultOfMethodCallIgnored
		d.mkdirs();
		return d;
	}

	// ---- yardımcılar ----

	interface Fn<T> {
		T apply(MainActivityDelegate a);
	}

	<T> T onMain(Fn<T> fn) {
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

	/**
	 * Ana iş parçacığında çalıştırır ama kuyruğun boşalmasını beklemez: sürekli hareket eden ekranda (akan dalga, dönen
	 * plak) yavaş emülatörde kuyruk hiç boşalmıyor, {@link #onMain} test süresi dolana dek takılıyordu.
	 */
	<T> T onMainNow(Fn<T> fn) {
		AtomicReference<T> ref = new AtomicReference<>();
		AtomicReference<RuntimeException> fail = new AtomicReference<>();
		InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
			try {
				for (android.app.Activity act : androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry.getInstance()
						.getActivitiesInStage(androidx.test.runner.lifecycle.Stage.RESUMED)) {
					if (!(act instanceof MainActivity)) continue;
					ref.set(fn.apply(MainActivityDelegate.get(act)));
					return;
				}
				throw new IllegalStateException("Açık ekran yok");
			} catch (RuntimeException ex) {
				fail.set(ex);
			}
		});
		if (fail.get() != null) throw fail.get();
		return ref.get();
	}

	static void shell(String cmd) {
		try (ParcelFileDescriptor pfd = ui().executeShellCommand(cmd);
				 FileInputStream in = new FileInputStream(pfd.getFileDescriptor())) {
			byte[] buf = new byte[1024];
			//noinspection StatementWithEmptyBody
			while (in.read(buf) > 0) ;
		} catch (Exception ex) {
			Log.w(TAG, "Kabuk komutu: " + cmd, ex);
		}
	}

	private static UiAutomation ui() {
		return InstrumentationRegistry.getInstrumentation().getUiAutomation();
	}

	static Context ctx() {
		return InstrumentationRegistry.getInstrumentation().getTargetContext();
	}

	static void waitIdle(long ms) {
		YoldaIdle.idle();
		try {
			Thread.sleep(ms);
		} catch (InterruptedException ignore) {
		}
		YoldaIdle.idle();
	}
}
