package me.aap.fermata.ui.view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Hava efektinin saati ve kaydırırken kare aralığı. */
public class YoldaGlowTest {
	@Test
	public void kaydirirkenYavaslamaz() {
		assertEquals(YoldaGlow.SMOOTH, YoldaGlow.holdGap(YoldaGlow.SMOOTH, 0)); // telefon
		assertTrue(YoldaGlow.holdGap(YoldaGlow.SMOOTH, 66) <= 40); // araç
	}

	@Test
	public void takilincaDamlaSicramaz() {
		assertEquals(1.028f, YoldaGlow.advance(1f, 28), 1e-4f);
		assertEquals(1.1f, YoldaGlow.advance(1f, 3000), 1e-4f);
		assertEquals(1f, YoldaGlow.advance(1f, -5), 1e-4f);
	}
}
