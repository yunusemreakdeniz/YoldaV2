package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.view.View;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import me.aap.fermata.R;
import me.aap.fermata.ui.view.YoldaGlass;
import me.aap.fermata.ui.view.YoldaThemePicker;
import me.aap.fermata.ui.view.YoldaWorld;

/**
 * Liquid cam görünümü: {@link YoldaUiUxTest}'in bütün ekranları ve denetimleri (taşma, çakışma, dokunma alanı, temalar)
 * Liquid seçiliyken yeniden koşar; ekran görüntüleri "liquid_" ile başlar. Ayrıca Temalar'dan seçim denenir.
 */
public class YoldaLiquidUiTest extends YoldaUiUxTest {
	@Before
	@Override
	public void start() {
		YoldaGlass.setStyle(ctx(), style());
		super.start();
	}

	@After
	@Override
	public void stop() {
		YoldaGlass.setLiquid(ctx(), false);
		super.stop();
	}

	String style() {
		return YoldaGlass.LIQUID;
	}

	@Override
	String shotPrefix() {
		return "liquid_";
	}

	/** Temalar ekranında Klasik / Liquid: seçim hemen uygulanır, pencere açık kalır, her iki yönde de. */
	@Test
	public void temalardanSecilir() {
		onMain(a -> a.showFragment(R.id.home_fragment));
		waitIdle(1500);
		onMain(a -> { // önceki sınıftan başka görünüm kalmış olabilir: deste kartı ölçülür
			if (a.getActiveFragment() instanceof YoldaDeckFragment d) d.setHomeView("deck");
			return null;
		});
		waitIdle(1500);
		onMain(a -> {
			YoldaThemePicker.show(a, YoldaThemePicker.LOOK);
			return null;
		});
		waitIdle(1500);
		screenshot("secici_liquid");
		StringBuilder cut = new StringBuilder();
		onMain(a -> {
			cutChips(findPicker(a.findViewById(R.id.main_activity)), cut);
			return null;
		});
		assertEquals("Temalar: sığmayan düğme yazısı", "", cut.toString());
		tap("Cam görünümü: Klasik");
		assertFalse("Klasik seçilmedi", YoldaGlass.liquid(ctx()));
		screenshot("secici_klasik");
		assertEquals("Klasik kart zemini", 4, layers(4)); // koyu cam, ışıltı, parlaklık, kenar: eski çizim aynen
		tap("Cam görünümü: Liquid");
		assertTrue("Liquid seçilmedi", YoldaGlass.liquid(ctx()));
		assertEquals("Liquid kart zemini", 2, layers(2));
		tap("Cam görünümü: Mercekli Liquid");
		assertTrue("Mercekli seçilmedi", YoldaGlass.lens(ctx()));
		screenshot("secici_mercekli");
		assertEquals("Mercekli kart zemini", 3, layers(3));
		onMain(a -> { // kart ölçümü ana sayfaya döndürdü
			YoldaThemePicker.show(a, YoldaThemePicker.LOOK);
			return null;
		});
		waitIdle(1500);
		tap("Manzaranın önündeki perde: Yok");
		assertEquals("Perde kapanmadı", 0, YoldaWorld.veil(ctx()));
		screenshot("secici_perde_yok");
		tap("Manzaranın önündeki perde: Dengeli");
		assertEquals("Perde açılmadı", 2, YoldaWorld.veil(ctx()));
		tap("Manzaranın önündeki perde: Daha koyu");
		assertEquals("Perde koyulaşmadı", 4, YoldaWorld.veil(ctx()));
		onMain(a -> {
			{ // seçim satırı görünecek kadar kaydır
				java.util.ArrayList<View> l = new java.util.ArrayList<>();
				a.findViewById(R.id.main_activity).findViewsWithText(l, "Manzaranın önündeki perde: Daha koyu", View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION);
				if (!l.isEmpty()) l.get(0).requestRectangleOnScreen(new android.graphics.Rect(0, -120, l.get(0).getWidth(), l.get(0).getHeight() + 160), true);
			}
			return null;
		});
		screenshot("secici_perde");
		onMain(a -> YoldaThemePicker.hide(a));
	}

	/** Soldaki hız göstergesi cam yüzeyde: normal, radar yakın, aşım; yazı kesilmez, Klasik'te kart yok. */
	@Test
	public void hizGostergesiCamda() {
		try {
			YoldaIdle.run(scenario, a -> a.setRequestedOrientation(android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
			shell("wm size 640x1066"); // araç: 800×480 dp (yatay)
			shell("wm density 213");
			waitIdle(2500);
			onMain(a -> a.showFragment(R.id.home_fragment));
			waitIdle(1500);
			int[][] st = {{84, 110, -1}, {84, 110, 640}, {127, 110, -1}};
			String[] ad = {"normal", "radar", "asim"};
			for (int i = 0; i < st.length; i++) {
				int[] v = st[i];
				onMain(a -> {
					a.getYoldaRail().showSpeed(v[0], v[1], false, v[2]);
					return null;
				});
				waitIdle(500);
				screenshot("hiz_" + ad[i]);
				onMain(a -> {
					View b = findDesc(a.findViewById(R.id.main_activity), "Hız sınırı ve radar");
					assertNotNull("Hız göstergesi yok", b);
					assertNotNull("Hız göstergesi camda değil", a.getYoldaRail().getGlass().getBackground());
					assertNotNull("Dört kısayol da sığmalı", findDesc(a.findViewById(R.id.main_activity), "Otopark"));
					StringBuilder cut = new StringBuilder();
					cutText(b, cut);
					assertEquals("Hız göstergesinde kesik yazı", "", cut.toString());
					return null;
				});
			}
			YoldaGlass.setStyle(ctx(), YoldaGlass.CLASSIC);
			onMain(a -> {
				a.getYoldaRail().applyTheme();
				assertNotNull("Klasik'te de hız kutusu kart", a.getYoldaRail().getGlass().getBackground());
				return null;
			});
		} finally {
			YoldaGlass.setStyle(ctx(), style());
			YoldaIdle.run(scenario, a -> a.setRequestedOrientation(android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED));
			shell("wm size reset");
			shell("wm density reset");
			waitIdle(1500);
		}
	}

	/** {@link #doluKartlar}'ın dolaşacağı görünümler. */
	String[] looks() {
		return new String[]{YoldaGlass.LENS, YoldaGlass.LIQUID, YoldaGlass.CLASSIC};
	}

	/** Dolu kartlar (müzik, yol, hava): bilgi varken başlıksız büyük düzen; araçta ve telefonda, üç görünümde. */
	@Test
	public void doluKartlar() throws Exception {
		java.lang.reflect.Method pm = MusicFragment.class.getDeclaredMethod("prefs", android.content.Context.class);
		pm.setAccessible(true);
		android.content.SharedPreferences mp = (android.content.SharedPreferences) pm.invoke(null, ctx());
		android.content.SharedPreferences np = mp;
		String oldRecent = mp.getString("ytm_recent", null), oldHome = np.getString("nav_home", null);
		java.lang.reflect.Field ef = YoldaDeckFragment.class.getDeclaredField("trafficEta");
		ef.setAccessible(true);
		@SuppressWarnings("unchecked") java.util.Map<String, YoldaTraffic.Eta> eta = (java.util.Map<String, YoldaTraffic.Eta>) ef.get(null);
		java.lang.reflect.Field wf = YoldaWeather.class.getDeclaredField("cached"), wa = YoldaWeather.class.getDeclaredField("cachedAt");
		wf.setAccessible(true);
		wa.setAccessible(true);
		Object oldW = wf.get(null);
		java.util.List<String> all = new java.util.ArrayList<>();
		try {
			java.util.List<YoldaWeather.Hour> hs = new java.util.ArrayList<>();
			int[] codes = {1, 2, 3, 61, 95, 0, 1};
			for (int i = 0; i < codes.length; i++) hs.add(new YoldaWeather.Hour((14 + i) + ":00", 24 - i, codes[i], 10, 10000, 0));
			wf.set(null, new YoldaWeather.Now(24, 1, 8, "Kadıköy", hs));
			wa.setLong(null, System.currentTimeMillis());
			mp.edit().putString("ytm_recent", "[{\"u\":\"https://www.youtube.com/watch?v=dQw4w9WgXcQ\",\"t\":\"Yaz Rüzgârı\",\"a\":\"Deneme Grubu\",\"d\":231},"
					+ "{\"u\":\"https://www.youtube.com/watch?v=aaaaaaaaaaa\",\"t\":\"Yol Şarkısı\",\"a\":\"İkinci Grup\",\"d\":180}]").commit();
			np.edit().putString("nav_home", "Deneme Mahallesi").commit();
			java.lang.reflect.Field af = YoldaDeckFragment.class.getDeclaredField("trafficAskedAt");
			af.setAccessible(true);
			af.setLong(null, System.currentTimeMillis()); // gerçek süre sorgusu denemeyi ezmesin
			eta.put("Deneme Mahallesi", new YoldaTraffic.Eta(32, 18.4, 6, true));
			for (String size : new String[]{"640x1066", "640x1280"}) {
				boolean car = size.equals("640x1066");
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(car ? android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
						: android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT));
				shell("wm size " + size);
				shell("wm density " + (car ? 213 : 256));
				waitIdle(2500);
				for (String st : looks()) {
					YoldaGlass.setStyle(ctx(), st);
					onMain(a -> {
						a.showFragment(R.id.yolda_channels_fragment);
						return null;
					});
					waitIdle(800);
					onMain(a -> {
						a.showFragment(R.id.home_fragment);
						return null;
					});
					waitIdle(1500);
					for (String c : new String[]{YoldaDeck.MUSIC, YoldaDeck.NAV, YoldaDeck.WEATHER, YoldaDeck.RADAR}) {
						int at = onMain(a -> {
							YoldaDeckFragment d = (YoldaDeckFragment) a.getActiveFragment();
							int i = d.getDeck().indexOf(c);
							if (i >= 0) d.scrollToCard(i);
							return i;
						});
						if (at < 0) continue;
						waitIdle(1200);
						String name = "dolu_" + (car ? "arac_" : "telefon_") + st + "_" + c;
						screenshot(name);
						String err = onMain(a -> {
							View k = ((YoldaDeckFragment) a.getActiveFragment()).cardView(at);
							if (k == null) return "kart yok";
							if (c.equals(YoldaDeck.WEATHER) && (findDesc(k, "Hava durumunu sesli söyle") == null)) return "hava kartı dolu değil";
							if (c.equals(YoldaDeck.MUSIC) && (findDesc(k, "Çal") == null) && (findDesc(k, "Duraklat") == null))
								return "müzik kartında çal düğmesi yok";
							if (c.equals(YoldaDeck.NAV) && !hasText(k, "32")) return "yol kartında süre yok";
							StringBuilder cut = new StringBuilder();
							cutText(k, cut);
							return cut.toString();
						});
						if (!err.isEmpty()) all.add(name + ": " + err);
					}
				}
			}
		} finally {
			wf.set(null, oldW);
			mp.edit().putString("ytm_recent", oldRecent).commit();
			np.edit().putString("nav_home", oldHome).commit();
			eta.remove("Deneme Mahallesi");
			YoldaGlass.setStyle(ctx(), style());
			YoldaIdle.run(scenario, a -> a.setRequestedOrientation(android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED));
			shell("wm size reset");
			shell("wm density reset");
			waitIdle(1500);
		}
		assertTrue(all.toString(), all.isEmpty());
	}

	private static void cutText(View v, StringBuilder out) {
		if ((v != null) && (v.getVisibility() != View.VISIBLE)) return;
		if ((v instanceof android.widget.TextView t) && (t.getLayout() != null) && (t.getLayout().getLineCount() > 0)
				&& ((t.getLayout().getEllipsisCount(0) > 0) || (t.getPaint().measureText(t.getText().toString())
				> t.getWidth() - t.getTotalPaddingLeft() - t.getTotalPaddingRight() + 1))) out.append(t.getText()).append("; ");
		if (v instanceof android.view.ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) cutText(g.getChildAt(i), out);
	}

	private static boolean hasText(View v, String s) {
		if ((v instanceof android.widget.TextView t) && s.contentEquals(t.getText())) return true;
		if (v instanceof android.view.ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) if (hasText(g.getChildAt(i), s)) return true;
		return false;
	}

	static View findPicker(View v) {
		if ((v == null) || (v instanceof YoldaThemePicker)) return v;
		if (v instanceof android.view.ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) {
			View f = findPicker(g.getChildAt(i));
			if (f != null) return f;
		}
		return null;
	}

	/** Ortalı düğme yazısı üç nokta olmadan da kesilebilir ("Havaya g", "Otomati"): gerçek genişliğe bakılır. */
	static void cutChips(View v, StringBuilder out) {
		if (v == null) return;
		if ((v instanceof android.widget.TextView t) && t.isClickable() && t.isShown() && (t.getLayout() != null)
				&& (t.getLayout().getLineCount() > 0)) {
			float need = t.getPaint().measureText(t.getText().toString());
			int have = t.getWidth() - t.getTotalPaddingLeft() - t.getTotalPaddingRight();
			if ((t.getLayout().getLineCount() == 1) && (need > have + 1)) out.append(t.getText()).append("; ");
		}
		if (v instanceof android.view.ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) cutChips(g.getChildAt(i), out);
	}

	void tap(String desc) {
		onMain(a -> {
			View v = findDesc(a.findViewById(R.id.main_activity), desc);
			assertNotNull(desc + " yok", v);
			v.performClick();
			return null;
		});
		waitIdle(2500);
	}

	/** Görünüm değişince ana ekran arkada yeniden kurulur; yavaş emülatörde beklenir. */
	private int layers(int want) {
		onMain(a -> a.showFragment(R.id.home_fragment)); // Temalar artık bir sayfa: kart ana sayfada ölçülür
		waitIdle(1500);
		int n = cardLayers();
		for (int i = 0; (i < 12) && (n != want); i++) {
			waitIdle(1000);
			n = cardLayers();
		}
		onMain(a -> {
			YoldaThemePicker.show(a, YoldaThemePicker.LOOK);
			return null;
		});
		waitIdle(1200);
		return n;
	}

	/** Ekrandaki deste kartının zemin katmanı sayısı (kart: kendi köşesiyle kırpılan, en büyük katmanlı görünüm). */
	private int cardLayers() {
		return onMain(a -> {
			int[] best = {0, 0};
			scan(((View) a.findViewById(R.id.main_activity)), best);
			return best[1];
		});
	}

	private static void scan(View v, int[] best) {
		if (!v.isShown() || (v instanceof YoldaThemePicker)) return;
		if (v.getClipToOutline() && (v.getBackground() instanceof android.graphics.drawable.LayerDrawable l)
				&& (v.getWidth() * v.getHeight() > best[0])) {
			best[0] = v.getWidth() * v.getHeight();
			// kartın sahnesi camı sarıyor (cam + sahne): ölçülen içteki cam
			while ((l.getNumberOfLayers() == 2) && (l.getDrawable(0) instanceof android.graphics.drawable.LayerDrawable in)) l = in;
			best[1] = l.getNumberOfLayers();
		}
		if (v instanceof android.view.ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) scan(g.getChildAt(i), best);
	}
}
