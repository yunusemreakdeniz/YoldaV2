package me.aap.fermata.ui.view;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Canlı sahnenin resmi: ufuk, güneş ve ay yerinde, renk temadan, yarıda bırakılabilir. */
public class YoldaWorldTest {
	private static int lum(int c) {
		return (((c >> 16) & 255) * 30 + ((c >> 8) & 255) * 59 + (c & 255) * 11) / 100;
	}

	private static int[] draw(int w, int h, int color, boolean night, float cloud) {
		int[] px = new int[w * h];
		assertTrue(YoldaWorldArt.render(px, w, h, new YoldaWorldArt.Look(color, night, cloud), () -> false));
		return px;
	}

	@Test
	public void gunesVeAyYerinde() {
		for (int[] s : new int[][]{{400, 192}, {180, 400}})
			for (boolean night : new boolean[]{false, true}) {
				int[] px = draw(s[0], s[1], 0xFFA8704D, night, 0);
				YoldaWorldArt.Cam c = new YoldaWorldArt.Cam(s[0], s[1]);
				int y = Math.round(c.sunY(night) - (night ? 0 : c.sunR(false) * .5f)), x = Math.round(c.sunX(night));
				int sun = lum(px[y * s[0] + x]), corner = lum(px[2 * s[0] + 2]);
				assertTrue("ışık " + sun, sun > 170);
				assertTrue("köşe koyu (yazı okunur) " + corner, corner < 60);
				for (int p : px) assertEquals(0xFF, p >>> 24);
			}
	}

	@Test
	public void renkTemadan() {
		int[] blue = draw(200, 96, 0xFF3F7FAE, true, 0), red = draw(200, 96, 0xFFA8704D, false, 0);
		long b = 0, r = 0;
		for (int i = 0; i < 200 * 40; i++) {
			b += (blue[i] & 255) - ((blue[i] >> 16) & 255);
			r += ((red[i] >> 16) & 255) - (red[i] & 255);
		}
		assertTrue(b > 0);
		assertTrue(r > 0);
		assertEquals(0xFFE02020, YoldaWorldArt.vivid(0xFF202020, 0xFFE02020, 0xFF808080));
	}

	/** Manzaranın önündeki perde: güçlendikçe ışık ve renk sakinleşir, resim siyaha dönmez. */
	@Test
	public void perdeSakinlestirir() {
		long[] sum = new long[5];
		int[] max = new int[5];
		for (int k = 0; k < 5; k++) {
			int[] px = draw(200, 96, 0xFFA8704D, false, 0);
			YoldaWorldArt.veil(px, 200, 96, new YoldaWorldArt.Look(0xFFA8704D, false, 0), k);
			for (int p : px) {
				assertEquals(0xFF, p >>> 24);
				sum[k] += lum(p);
				max[k] = Math.max(max[k], lum(p));
			}
		}
		String all = java.util.Arrays.toString(sum) + java.util.Arrays.toString(max);
		for (int k = 1; k < 5; k++) assertTrue(all, (sum[k] < sum[k - 1]) && (max[k] < max[k - 1]));
		assertTrue(all, sum[4] > sum[0] / 8);
		assertTrue("ufkun parlağı " + all, (max[2] < 170) && (max[4] < 110) && (max[4] > 30));
	}

	@Test
	public void kapaliHavaDahaKoyu() {
		long a = 0, b = 0;
		int[] open = draw(200, 96, 0xFF3F7FAE, false, 0), rain = draw(200, 96, 0xFF3F7FAE, false, 1);
		for (int i = 0; i < open.length; i++) {
			a += lum(open[i]);
			b += lum(rain[i]);
		}
		assertTrue(b < a);
	}

	@Test
	public void yaridaBirakilir() {
		assertFalse(YoldaWorldArt.render(new int[100 * 50], 100, 50, new YoldaWorldArt.Look(0xFF3F7FAE, false, 0), () -> true));
	}

	@Test
	public void buzluKopyaKucukVeYumusak() {
		int[] px = new int[60 * 30];
		java.util.Arrays.fill(px, 0xFF000000);
		px[15 * 60 + 30] = 0xFFFFFFFF;
		int[] f = YoldaWorldArt.frost(px, 60, 30, 6);
		assertEquals(10 * 5, f.length);
		for (int c : f) assertTrue(lum(c) < 20);
		int[] flat = new int[60 * 30];
		java.util.Arrays.fill(flat, 0xFF646464);
		assertArrayEquals(new int[]{0xFF646464}, new int[]{YoldaWorldArt.frost(flat, 60, 30, 6)[22]});
	}
}
