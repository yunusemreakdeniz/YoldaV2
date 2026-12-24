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
		onMain(a -> {
			a.showFragment(R.id.home_fragment);
			YoldaThemePicker.show(a);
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
		assertEquals("Klasik kart zemini", 4, cardLayers()); // koyu cam, ışıltı, parlaklık, kenar: eski çizim aynen
		tap("Cam görünümü: Liquid");
		assertTrue("Liquid seçilmedi", YoldaGlass.liquid(ctx()));
		assertEquals("Liquid kart zemini", 2, cardLayers());
		tap("Cam görünümü: Mercekli Liquid");
		assertTrue("Mercekli seçilmedi", YoldaGlass.lens(ctx()));
		screenshot("secici_mercekli");
		assertEquals("Mercekli kart zemini", 3, cardLayers());
		onMain(a -> YoldaThemePicker.hide(a));
	}

	/** Soldaki hız göstergesi cam yüzeyde: normal, radar yakın, aşım; yazı kesilmez, Klasik'te kart yok. */
	@Test
	public void hizGostergesiCamda() {
		try {
			scenario.onActivity(a -> a.setRequestedOrientation(android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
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
					assertNotNull("Hız göstergesi camda değil", b.getBackground());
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
				assertEquals("Klasik'te kart olmamalı", null, findDesc(a.findViewById(R.id.main_activity), "Hız sınırı ve radar").getBackground());
				return null;
			});
		} finally {
			YoldaGlass.setStyle(ctx(), style());
			scenario.onActivity(a -> a.setRequestedOrientation(android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED));
			shell("wm size reset");
			shell("wm density reset");
			waitIdle(1500);
		}
	}

	private static void cutText(View v, StringBuilder out) {
		if ((v instanceof android.widget.TextView t) && (t.getLayout() != null) && (t.getLayout().getLineCount() > 0)
				&& ((t.getLayout().getEllipsisCount(0) > 0) || (t.getPaint().measureText(t.getText().toString())
				> t.getWidth() - t.getTotalPaddingLeft() - t.getTotalPaddingRight() + 1))) out.append(t.getText()).append("; ");
		if (v instanceof android.view.ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) cutText(g.getChildAt(i), out);
	}

	private static View findPicker(View v) {
		if ((v == null) || (v instanceof YoldaThemePicker)) return v;
		if (v instanceof android.view.ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) {
			View f = findPicker(g.getChildAt(i));
			if (f != null) return f;
		}
		return null;
	}

	/** Ortalı düğme yazısı üç nokta olmadan da kesilebilir ("Havaya g", "Otomati"): gerçek genişliğe bakılır. */
	private static void cutChips(View v, StringBuilder out) {
		if (v == null) return;
		if ((v instanceof android.widget.TextView t) && t.isClickable() && t.isShown() && (t.getLayout() != null)
				&& (t.getLayout().getLineCount() > 0)) {
			float need = t.getPaint().measureText(t.getText().toString());
			int have = t.getWidth() - t.getTotalPaddingLeft() - t.getTotalPaddingRight();
			if ((t.getLayout().getLineCount() == 1) && (need > have + 1)) out.append(t.getText()).append("; ");
		}
		if (v instanceof android.view.ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) cutChips(g.getChildAt(i), out);
	}

	private void tap(String desc) {
		onMain(a -> {
			View v = findDesc(a.findViewById(R.id.main_activity), desc);
			assertNotNull(desc + " yok", v);
			v.performClick();
			return null;
		});
		waitIdle(2500);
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
			best[1] = l.getNumberOfLayers();
		}
		if (v instanceof android.view.ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) scan(g.getChildAt(i), best);
	}
}
