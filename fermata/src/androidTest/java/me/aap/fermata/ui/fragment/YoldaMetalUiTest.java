package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ScrollView;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import me.aap.fermata.R;
import me.aap.fermata.ui.view.YoldaArt;
import me.aap.fermata.ui.view.YoldaGauge;
import me.aap.fermata.ui.view.YoldaGlass;
import me.aap.fermata.ui.view.YoldaGlow;
import me.aap.fermata.ui.view.YoldaMetal;
import me.aap.fermata.ui.view.YoldaMetalArt;
import me.aap.fermata.ui.view.YoldaRecord;
import me.aap.fermata.ui.view.YoldaStyle;
import me.aap.fermata.ui.view.YoldaThemePicker;

/**
 * Liquid Metal: bütün ekran denetimleri bu görünümde; ayrıca ton, cam, dalga ve gösterge seçimi, dönen plak, sese bağlı
 * dalgalar ve her kartın kendi çizimi. {@code gh workflow run tests.yml -f classes=YoldaMetalUiTest}.
 */
public class YoldaMetalUiTest extends YoldaLiquidUiTest {
	@Before
	@Override
	public void start() {
		clean();
		super.start();
	}

	@After
	@Override
	public void stop() {
		clean();
		super.stop();
	}

	private static void clean() {
		ctx().getSharedPreferences(YoldaStyle.PREFS, 0).edit().remove(YoldaMetal.PREF_TONE).remove(YoldaMetal.PREF_KIND)
				.remove(YoldaMetal.PREF_WAVES).remove(YoldaMetal.PREF_GAUGE).remove(me.aap.fermata.ui.view.YoldaWorld.PREF).commit();
	}

	@Override
	String style() {
		return YoldaGlass.METAL;
	}

	@Override
	String shotPrefix() {
		return "metal_";
	}

	@Override
	String[] looks() {
		return new String[]{YoldaGlass.METAL};
	}

	/** Temalar: Liquid Metal, dört ton, üç cam, üç dalga, beş gösterge; hepsi seçilir, hiçbir yazı kesilmez. */
	@Test
	@Override
	public void temalardanSecilir() {
		YoldaGlass.setStyle(ctx(), YoldaGlass.LIQUID);
		onMain(a -> {
			a.showFragment(R.id.home_fragment);
			YoldaThemePicker.show(a, YoldaThemePicker.LOOK);
			return null;
		});
		waitIdle(1500);
		tap("Cam görünümü: Liquid Metal");
		assertTrue("Liquid Metal seçilmedi", YoldaMetal.on(ctx()));
		StringBuilder cut = new StringBuilder();
		onMain(a -> {
			cutChips(findPicker(a.findViewById(R.id.main_activity)), cut);
			return null;
		});
		assertEquals("Temalar: sığmayan düğme yazısı", "", cut.toString());
		for (int y = 0; y < 3; y++) {
			int to = y;
			onMain(a -> {
				ScrollView sv = scroller(findPicker(a.findViewById(R.id.main_activity)));
				sv.scrollTo(0, Math.round(to * sv.getHeight() * 0.85f));
				return null;
			});
			waitIdle(700);
			screenshot("secici_" + y);
		}
		tab(YoldaThemePicker.COLOR);
		for (int i = YoldaMetal.TONES.length - 1; i >= 0; i--) {
			if (i == YoldaMetal.toneIndex(ctx())) continue;
			tap("Metal tonu: " + YoldaMetal.TONES[i].name());
			assertEquals(i, YoldaMetal.toneIndex(ctx()));
			assertEquals("Metal " + YoldaMetal.TONES[i].name(), YoldaStyle.current(ctx()).name);
		}
		tab(YoldaThemePicker.LOOK);
		tap("Metalin camı: Mercekli");
		assertEquals(YoldaMetal.LENS, YoldaMetal.kind(ctx()));
		tap("Metalin camı: Düz metal");
		assertFalse("Düz metalde zemin camdan geçmez", YoldaGlass.lens(ctx()));
		assertEquals("Manzara seçili gelir", me.aap.fermata.ui.view.YoldaWorld.LIVE, me.aap.fermata.ui.view.YoldaWorld.kind(ctx()));
		tap("Arka plan: Sade ışık");
		assertFalse("Sade seçilmedi", me.aap.fermata.ui.view.YoldaWorld.backed(ctx()));
		tap("Arka plan: Dalga");
		assertEquals("Dalga seçilmedi", me.aap.fermata.ui.view.YoldaWorld.WAVES, me.aap.fermata.ui.view.YoldaWorld.kind(ctx()));
		tap("Arka plan: Manzara");
		assertTrue("Manzara seçilmedi", me.aap.fermata.ui.view.YoldaWorld.on(ctx()));
		tap("Dalgalar: Kapalı");
		assertEquals(YoldaMetal.OFF, YoldaMetal.waves(ctx()));
		tab(YoldaThemePicker.SPEED);
		for (String[] g : YoldaMetal.GAUGES) {
			if (g[0].equals(YoldaMetal.gauge(ctx()))) continue;
			tap("Hız göstergesi: " + g[1]);
			assertEquals(g[0], YoldaMetal.gauge(ctx()));
		}
		tab(YoldaThemePicker.LOOK);
		tap("Cam görünümü: Klasik");
		assertFalse("Klasik'e dönülmedi", YoldaGlass.liquid(ctx()));
		assertEquals("Gösterge seçimi görünümden bağımsız", YoldaMetal.PLAIN, YoldaMetal.gauge(ctx()));
		onMain(a -> YoldaThemePicker.hide(a));
	}

	private void tab(int which) {
		onMain(a -> {
			YoldaThemePicker.show(a, which);
			return null;
		});
		waitIdle(1200);
	}

	private static ScrollView scroller(View v) {
		if (v instanceof ScrollView s) return s;
		if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) {
			ScrollView s = scroller(g.getChildAt(i));
			if (s != null) return s;
		}
		return null;
	}

	/** Dört gösterge araç sütununda: boşta, sınır altında, üç haneli, tam sınırda, radar yakın, aşım, sınırsız. */
	@Test
	public void gostergeler() {
		carScreen();
		try {
			onMain(a -> a.showFragment(R.id.home_fragment));
			waitIdle(1500);
			int[][] st = {{-1, 0, -1}, {47, 82, -1}, {110, 110, -1}, {74, 90, 1250}, {127, 110, -1}, {63, 0, -1}, {50, 30, -1}, {85, 50, -1}};
			String[] ad = {"bos", "47_82", "110_110", "radar", "asim", "sinirsiz", "cokasim", "85_50_asim"};
			List<String> bad = new ArrayList<>();
			for (String[] g : YoldaMetal.GAUGES) {
				YoldaMetal.setGauge(ctx(), g[0]);
				waitIdle(1800);
				for (int i = 0; i < st.length; i++) {
					int[] v = st[i];
					onMain(a -> {
						a.getYoldaRail().showSpeed(v[0], v[1], false, v[2]);
						return null;
					});
					waitIdle(900);
					String name = "gosterge_" + g[0] + "_" + ad[i];
					screenshot(name);
					onMain(a -> {
						YoldaGauge x = a.getYoldaRail().gauge();
						boolean lit = name.endsWith("asim") || name.endsWith("radar");
						if ((a.getYoldaRail().glowPower() > 0) != lit) bad.add(name + " ışık " + a.getYoldaRail().glowPower());
						if (YoldaMetal.PLAIN.equals(g[0])) assertNull("Sade'de eski düzen", x);
						else {
							assertNotNull(name + ": gösterge yok", x);
							if (!x.fits()) bad.add(name);
							if (x.redAroundSign() > 0) bad.add(name + " levhanın çevresinde ikinci halka " + x.redAroundSign());
						}
						return null;
					});
				}
			}
			assertTrue("Göstergede sıkışan yazı: " + bad, bad.isEmpty());
		} finally {
			resetScreen();
		}
	}

	private void carScreen() {
		YoldaIdle.run(scenario, a -> a.setRequestedOrientation(android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
		shell("wm size 640x1066"); // araç: 800×480 dp (yatay)
		shell("wm density 213");
		waitIdle(2500);
	}

	private void resetScreen() {
		YoldaIdle.run(scenario, a -> a.setRequestedOrientation(android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED));
		shell("wm size reset");
		shell("wm density reset");
		waitIdle(1500);
	}

	/** Müzik çalarken plak döner ve dalgalar akar; radar uyarısında dalga durur, müzik durunca plak da durur. */
	@Test
	@Override
	public void kapakVeIsik() {
		Bitmap bm = Bitmap.createBitmap(300, 300, Bitmap.Config.ARGB_8888);
		Canvas cv = new Canvas(bm);
		cv.drawColor(0xFF1E3A8A);
		android.graphics.Paint p = new android.graphics.Paint();
		p.setColor(0xFFF59E0B);
		cv.drawCircle(110, 120, 80, p);
		String[] was = {null};
		List<String> errs = new ArrayList<>();
		shell("settings put global animator_duration_scale 1"); // test cihazında animasyonlar kapalı: hareket denensin
		carScreen();
		try {
			for (String[] w : YoldaMetal.KINDS) {
				YoldaMetal.setKind(ctx(), w[0]);
				// dört görünüm ilk türde, ötekilerde Pano: hareketliyken emülatör yavaş, test süresi sınırlı
				String[] views = w[0].equals(YoldaMetal.KINDS[0][0]) ? new String[]{"pano", "dash", "grid", "deck"} : new String[]{"pano"};
				for (String view : views) {
					onMainNow(a -> {
						a.showFragment(R.id.home_fragment);
						YoldaArt.forTest(bm, true);
						return null;
					});
					android.os.SystemClock.sleep(800); // boşta beklenmez: akan dalgada kuyruk hiç boşalmayabilir
					onMainNow(a -> {
						YoldaDeckFragment d = (YoldaDeckFragment) a.getActiveFragment();
						if (was[0] == null) was[0] = "deck";
						d.setHomeView(view);
						return null;
					});
					android.os.SystemClock.sleep(2500);
					screenshot("plak_" + w[0] + "_" + view);
					String s = onMainNow(a -> {
						YoldaRecord r = record(a.findViewById(R.id.main_activity));
						if (!YoldaGlow.of(a.findViewById(R.id.main_activity)).flowing()) return "dalga akmıyor";
						if (view.equals("pano") && (r == null)) return ""; // Pano'da kapak yolun ufkunda doğar, ayrı plak yok
						if (view.equals("pano") || view.equals("dash")) return (r == null) ? "plak yok" : r.spinning() ? "" : "plak dönmüyor";
						return "";
					});
					if (!s.isEmpty()) errs.add(w[0] + "/" + view + ": " + s);
				}
			}
			onMainNow(a -> {
				((YoldaDeckFragment) a.getActiveFragment()).setHomeView("pano");
				return null;
			});
			android.os.SystemClock.sleep(1500);
			boolean calm = false; // radar uyarısında dalga durur (saniyelik güncelleme uyarıyı kaldırabilir: birkaç kez denenir)
			for (int i = 0; (i < 6) && !calm; i++) {
				onMainNow(a -> {
					YoldaRadar.ahead = new YoldaRadarCore.Ahead(new YoldaRadarCore.Cam(1, 41, 29, 50, 0, 'r'), 420); // saniyelik güncelleme uyarıyı kaldırmasın
					YoldaGlow.of(a.findViewById(R.id.main_activity)).setAlert(0xFFFFB03A);
					return null;
				});
				android.os.SystemClock.sleep(550);
				calm = !onMainNow(a -> YoldaGlow.of(a.findViewById(R.id.main_activity)).flowing());
			}
			if (!calm) errs.add("radar uyarısında dalga akıyor");
			onMainNow(a -> {
				YoldaRadar.ahead = null;
				YoldaGlow.of(a.findViewById(R.id.main_activity)).setAlert(0);
				YoldaArt.forTest(bm, false);
				return null;
			});
			android.os.SystemClock.sleep(6000);
			boolean stop = onMainNow(a -> {
				YoldaRecord r = record(a.findViewById(R.id.main_activity));
				return (r == null) || !r.spinning();
			});
			if (!stop) errs.add("müzik durdu, plak dönüyor");
		} finally {
			shell("settings put global animator_duration_scale 0");
			onMainNow(a -> {
				YoldaArt.forTest(null, false);
				if (a.getActiveFragment() instanceof YoldaDeckFragment d) d.setHomeView("deck");
				return null;
			});
			resetScreen();
		}
		assertTrue(errs.toString(), errs.isEmpty());
	}

	private static YoldaRecord record(View v) {
		if ((v instanceof YoldaRecord r) && r.isShown()) return r;
		if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) {
			YoldaRecord r = record(g.getChildAt(i));
			if (r != null) return r;
		}
		return null;
	}

	/** Açılış ekranı her tonda metalin renginde gelir ve kendiliğinden kalkar. */
	@Test
	public void acilisMetalde() {
		shell("settings put global animator_duration_scale 1"); // animasyonlar kapalıyken ekran hemen kalkıyor
		try {
			acilis();
		} finally {
			shell("settings put global animator_duration_scale 0");
		}
	}

	/** Açılış ekranı metal olmayan görünümde: renkli Cam Y, yazı ve dalgalar; kendiliğinden kalkar. */
	@Test
	public void acilisRenkli() {
		shell("settings put global animator_duration_scale 1");
		String style = me.aap.fermata.ui.view.YoldaGlass.look(ctx());
		try {
			me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), me.aap.fermata.ui.view.YoldaGlass.CLASSIC);
			waitAnim();
			waitIdle(1500);
			boolean shown = onMain(a -> { // aynı çağrıda bakılır: onMain boşta kalmayı bekliyor, yavaş cihazda o arada açılış bitiyordu
				a.splashForTest();
				return splashIn(a);
			});
			assertTrue("Açılış ekranı gelmedi", shown);
			android.os.SystemClock.sleep(900);
			screenshot("acilis_renkli");
			waitIdle(3500);
			assertFalse("Açılış ekranı kalkmadı", splashShown());
		} finally {
			me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), "metal");
			shell("settings put global animator_duration_scale 0");
		}
	}

	/** Animasyon ayarı uygulamaya sonradan ulaşıyor: ulaşmadan açılış ekranı hemen kalkar. */
	private static void waitAnim() {
		for (int i = 0; (i < 50) && !onUi(android.animation.ValueAnimator::areAnimatorsEnabled); i++) android.os.SystemClock.sleep(200);
		assertTrue("Animasyonlar açılmadı", onUi(android.animation.ValueAnimator::areAnimatorsEnabled));
	}

	private static boolean onUi(java.util.function.BooleanSupplier s) {
		boolean[] r = new boolean[1];
		androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> r[0] = s.getAsBoolean());
		return r[0];
	}

	/** Açılış ekranı duruyor mu (geçici yazılar da aynı kaba eklendiği için çocuk sayısına bakılmaz). */
	private boolean splashShown() {
		return onMain(YoldaMetalUiTest::splashIn);
	}

	private static boolean splashIn(me.aap.fermata.ui.activity.MainActivityDelegate a) {
		ViewGroup g = a.findViewById(R.id.main_activity);
		for (int i = 0; i < g.getChildCount(); i++) if (g.getChildAt(i) instanceof me.aap.fermata.ui.view.YoldaSplash) return true;
		return false;
	}

	private void acilis() {
		waitAnim();
		waitIdle(1500);
		for (int i = 0; i < YoldaMetal.TONES.length; i++) {
			YoldaMetal.setTone(ctx(), i);
			boolean shown = onMain(a -> { // aynı çağrıda bakılır: onMain boşta kalmayı bekliyor, yavaş cihazda o arada açılış bitiyordu
				a.splashForTest();
				return splashIn(a);
			});
			assertTrue("Açılış ekranı gelmedi", shown);
			android.os.SystemClock.sleep(750);
			screenshot("acilis_" + i);
			waitIdle(3500);
			assertFalse("Açılış ekranı kalkmadı", splashShown());
		}
	}

	/** Eklenebilen bütün kart türlerinin kendi çizimi var ve boş değil. */
	@Test
	public void herKartinCizimi() throws Exception {
		List<String> none = new ArrayList<>();
		int n = 0;
		for (java.lang.reflect.Field f : YoldaDeck.class.getDeclaredFields()) {
			if ((f.getType() != String.class) || !java.lang.reflect.Modifier.isPublic(f.getModifiers())
					|| !java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
			String type = (String) f.get(null);
			n++;
			if (!YoldaMetalArt.has(type)) {
				none.add(type);
				continue;
			}
			android.graphics.drawable.Drawable d = YoldaMetalArt.of(ctx(), type);
			Bitmap b = Bitmap.createBitmap(124, 106, Bitmap.Config.ARGB_8888);
			d.setBounds(0, 0, 124, 106);
			d.draw(new Canvas(b));
			int full = 0;
			for (int x = 0; x < 124; x += 2) for (int y = 0; y < 106; y += 2) if (Color.alpha(b.getPixel(x, y)) > 40) full++;
			if (full < 300) none.add(type + " (boş: " + full + ")");
		}
		assertTrue("Kart türleri okunamadı", n >= 35);
		assertTrue("Çizimi eksik kart: " + none, none.isEmpty());
	}
}
