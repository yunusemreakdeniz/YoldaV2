package me.aap.fermata.ui.view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import me.aap.fermata.ui.fragment.YoldaKokpitPalette;

/** Liquid Metal tonları okunur ve sesle seçilir. */
public class YoldaMetalTest {
	@Test
	public void dugmeYazisiVeZeminOkunur() {
		for (YoldaMetal.Tone t : YoldaMetal.TONES) {
			for (int k : new int[]{t.hi(), t.m(), YoldaKokpitPalette.blend(t.m(), t.lo(), 0.5f)})
				assertTrue(t.name() + " düğmesi", YoldaKokpitPalette.contrast(t.ink(), k) >= 4.5);
			assertTrue(t.name() + " zemini", YoldaKokpitPalette.contrast(0xFFFFFFFF,
					YoldaKokpitPalette.blend(t.deep(), 0xFF09080C, 0.55f)) >= 12);
		}
	}

	@Test
	public void adiylaSecilir() {
		assertEquals(-1, YoldaMetal.match("liquid metal", false));
		assertEquals(0, YoldaMetal.match("bakır", false));
		assertEquals(3, YoldaMetal.match("Metal Gül", false));
		assertEquals(3, YoldaMetal.match("gül", true));
		assertEquals("renk teması olan Gül", -2, YoldaMetal.match("gül", false));
		assertEquals(2, YoldaMetal.match("buz mavisi metal", false));
		assertEquals(-2, YoldaMetal.match("okyanus", true));
	}

	@Test
	public void degisinceEkranlarYenilenir() {
		for (String k : new String[]{YoldaMetal.PREF_TONE, YoldaMetal.PREF_KIND, YoldaMetal.PREF_WAVES, YoldaMetal.PREF_GAUGE})
			assertTrue(k, YoldaStyle.THEME_KEYS.contains(k));
	}
}
