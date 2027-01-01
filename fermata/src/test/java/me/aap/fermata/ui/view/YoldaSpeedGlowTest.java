package me.aap.fermata.ui.view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class YoldaSpeedGlowTest {
	/** Işık aşımla güçlenir, hep görünür kalır ve 1'i geçmez. */
	@Test
	public void asimlaGuclenir() {
		assertEquals(0f, YoldaSpeedGlow.over(50, 0), 0);
		assertTrue(YoldaSpeedGlow.over(36, 30) < .7f);
		assertEquals(1f, YoldaSpeedGlow.over(50, 30), .001f);
		float p = 0;
		for (int s = 122; s < 260; s++) {
			float v = YoldaSpeedGlow.over(s, 110);
			assertTrue((v >= Math.max(p, .5f)) && (v <= 1f));
			p = v;
		}
	}

	@Test
	public void radaraYaklastikcaGuclenir() {
		assertTrue(YoldaSpeedGlow.radar(150) > YoldaSpeedGlow.radar(900));
		assertEquals(.5f, YoldaSpeedGlow.radar(4000), .001f);
		assertEquals(.85f, YoldaSpeedGlow.radar(0), .001f);
	}
}
