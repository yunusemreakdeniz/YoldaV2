package me.aap.fermata.ui.view;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/** Ayarlar'da yazılan plaka. */
public class YoldaPlateTest {
	@Test
	public void bicim() {
		assertEquals("34 YLD 210", YoldaPlate.clean("34yld210"));
		assertEquals("34 YLD 210", YoldaPlate.clean("  34 yld-210 "));
		assertEquals("35 IZ 1234", YoldaPlate.clean("35 iz 1234"));
		assertEquals("06 A 12345", YoldaPlate.clean("06 a 12345"));
		assertEquals("B AB 1234", YoldaPlate.clean("b ab 1234")); // yabancı plaka
		assertEquals("", YoldaPlate.clean(""));
		assertEquals("", YoldaPlate.clean("  -  "));
		assertEquals("", YoldaPlate.clean("bu bir plaka değil ki"));
		assertEquals("", YoldaPlate.clean(null));
	}
}
