package me.aap.fermata.ui.view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Dalga zemini: ağ geçerli, ekranı bütün kaplıyor, biçim kareler arasında sıçramıyor. */
public class YoldaRidgesTest {
	private static YoldaRidges at(float phase, float swell, float beat) {
		YoldaRidges r = new YoldaRidges();
		r.frame(2577, 1188, swell, beat, phase, 2f, 1f, 0xFFFFF0E0, 0xFFE9B48C, 0xFFA5643A);
		return r;
	}

	@Test
	public void agGecerliVeEkraniKaplar() {
		for (float p = 0; p < 60; p += 3.7f) {
			YoldaRidges r = at(p, 1f, 1f);
			assertEquals(r.color.length * 2, r.at.length);
			for (short s : r.index) assertTrue((s >= 0) && (s < r.color.length));
			for (float v : r.at) assertTrue(!Float.isNaN(v) && !Float.isInfinite(v));
			for (int k = 0; k < YoldaRidges.RIDGES; k++)
				for (int i = 0; i <= YoldaRidges.N; i++)
					for (int q = 1; q < YoldaRidges.ROWS; q++) // satırlar yukarıdan aşağı: üçgen ters dönmez
						assertTrue(r.at[YoldaRidges.point(k, i, q) * 2 + 1] >= r.at[YoldaRidges.point(k, i, q - 1) * 2 + 1]);
			float[] corner = {r.at[0], r.at[1]};
			assertEquals(0, corner[0], 0);
			assertEquals(0, corner[1], 0);
			assertEquals("Zemin saydam olmamalı", 255, r.color[0] >>> 24);
			for (int i = 0; i <= YoldaRidges.N; i++)
				assertTrue("Dibe kadar", r.at[YoldaRidges.point(4, i, YoldaRidges.ROWS - 1) * 2 + 1] >= 1188);
		}
	}

	/** En hızlı hâlde (dolu ses, 28 ms) tepe çizgisi kare başına ekranın yüzde birinden az oynar. */
	@Test
	public void sicramaz() {
		float step = .028f * (.30f + .22f + .35f);
		for (float p = 0; p < 40; p += 1.3f) {
			YoldaRidges a = at(p, 1f, 0f), b = at(p + step, 1f, 1f);
			for (int k = 0; k < YoldaRidges.RIDGES; k++)
				for (int i = 0; i <= YoldaRidges.N; i++) {
					int o = YoldaRidges.point(k, i, 3) * 2 + 1;
					assertTrue("Sıçrama " + Math.abs(a.at[o] - b.at[o]), Math.abs(a.at[o] - b.at[o]) < .0085f * 1188);
				}
		}
	}

	/** Yazıların arkası: saatin durduğu üst köşe koyu kalır. */
	@Test
	public void ustKoseKoyu() {
		int c = at(2.4f, 0f, 0f).color[0];
		assertTrue(Math.max((c >> 16) & 255, Math.max((c >> 8) & 255, c & 255)) < 90);
	}
}
