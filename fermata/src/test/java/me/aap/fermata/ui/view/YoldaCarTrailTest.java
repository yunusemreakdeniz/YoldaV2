package me.aap.fermata.ui.view;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Ana ekrandaki arabanın hareket izi: hıza göre güç, stopların yeri. */
public class YoldaCarTrailTest {
	@Test
	public void hizlaArtarDurunceKapanir() {
		assertEquals(0, YoldaCarTrail.power(-1), 0);
		assertEquals(0, YoldaCarTrail.power(0), 0);
		assertEquals(0, YoldaCarTrail.power(YoldaCarStage.REST), 0);
		assertTrue(YoldaCarTrail.power(30) < YoldaCarTrail.power(90));
		assertEquals(1.1f, YoldaCarTrail.power(240), 1e-6f);
		assertEquals(0, YoldaCarTrail.pace(0), 0);
		assertTrue(YoldaCarTrail.pace(.3f) < YoldaCarTrail.pace(1));
	}

	@Test
	public void stoplarinYeri() {
		float[] o = new float[4];
		// üç ışık: en soldaki ve en sağdaki alınır
		YoldaCarTrail.spots(new float[]{.5f, .3f, 1, .2f, .5f, 1, .8f, .5f, 1}, 100, 200, 100, 60, o);
		assertArrayEquals(new float[]{70, 170, 130, 170}, o, .01f);
		// boydan boya tek ışık: iki yanından
		YoldaCarTrail.spots(new float[]{.5f, .5f, 1}, 100, 200, 100, 60, o);
		assertArrayEquals(new float[]{72, 170, 128, 170}, o, .01f);
	}
}
