package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import me.aap.fermata.ui.view.YoldaGlass;
import me.aap.fermata.ui.view.YoldaGlassAccess;
import me.aap.fermata.ui.view.YoldaStyle;

/** Liquid cam görünümü bütün temalarda okunur kalır. */
public class YoldaGlassTest {
	private static final int WHITE = 0xFFFFFFFF;

	@Test
	public void anaDugmeHerTemadaOkunur() {
		int vivid = 0;
		for (YoldaStyle.Theme t : YoldaStyle.THEMES) {
			int c = YoldaGlassAccess.primary(t.blobs, 0);
			if (c == 0) continue; // soluk tema: Klasik'teki açık düğme kalır
			vivid++;
			assertTrue(t.name + ": beyaz yazı " + YoldaKokpitPalette.contrast(WHITE, c), YoldaKokpitPalette.contrast(WHITE, c) >= 4.5);
		}
		assertTrue("Canlı temaların çoğunda düğme temanın renginde: " + vivid, vivid >= 12);
	}

	@Test
	public void solukTemadaAcikDugmeKalir() {
		assertEquals(0xFFF6F1F4, YoldaGlassAccess.primary(new int[]{0xFF2B2D31, 0xFF1F2124, 0xFF34373C}, 0xFFF6F1F4));
	}

	@Test
	public void kartVeZeminHerTemadaOkunur() {
		int[] cards = {0xFFFFFFFF, 0xFFFDE047, 0xFF22D3EE, 0xFFEF4444, 0xFF5B21B6, 0xFF111111};
		for (YoldaStyle.Theme t : YoldaStyle.THEMES) {
			for (int b : t.blobs) {
				assertTrue(t.name + " ışığı", YoldaKokpitPalette.contrast(WHITE, YoldaGlassAccess.light(b)) >= 4.9);
				for (int c : cards) {
					for (int k : YoldaGlassAccess.card(t.base, c, b, false)) {
						int sub = YoldaKokpitPalette.blend(k, WHITE, 0.7f); // soluk alt yazı
						assertTrue(t.name + " kartı", YoldaKokpitPalette.contrast(sub, k) >= 4.4);
					}
				}
			}
		}
	}

	@Test
	public void gorunumDegisinceEkranlarYenilenir() {
		assertTrue(YoldaStyle.THEME_KEYS.contains(YoldaGlass.PREF));
	}
}
