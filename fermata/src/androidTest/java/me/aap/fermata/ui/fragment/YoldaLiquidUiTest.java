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
