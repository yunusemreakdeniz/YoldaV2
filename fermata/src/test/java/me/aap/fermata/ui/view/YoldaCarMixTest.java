package me.aap.fermata.ui.view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Arabanın boyanması: boyasız yer renk almaz, boya ve kenar ışığı rengini verir, boş yer boş kalır. */
public class YoldaCarMixTest {
	private static int one(int base, int paint, int rim, int both, int color, int light) {
		int[] c = {base};
		YoldaCarMix.row(c, new int[]{paint}, new int[]{rim}, new int[]{both}, 1, new YoldaCarMix.Look(color, light, 3, 1, 1, 1));
		return c[0];
	}

	@Test
	public void boya() {
		assertEquals(0x00123456, one(0x00123456, 255, 255, 255, 0xFFFF0000, 0xFFFFFFFF)); // saydam yer olduğu gibi
		assertEquals(0xFF000000, one(0xFF000000, 0, 0, 0, 0xFFFF0000, 0xFFFFFFFF));
		int red = one(0xFF000000, 200, 0, 0, 0xFFC01010, 0xFFFFFFFF);
		assertTrue(Integer.toHexString(red), (((red >> 16) & 255) > 120) && ((red & 255) < 40) && ((red >>> 24) == 255));
		int blue = one(0x80000000, 0, 160, 0, 0xFFC01010, 0xFF2040FF); // boyasız parçada yalnız ışığın rengi
		assertTrue(Integer.toHexString(blue), ((blue & 255) > 120) && (((blue >> 16) & 255) < 40) && ((blue >>> 24) == 0x80));
		assertTrue((one(0xFF000000, 200, 0, 0, 0xFFE4E7E9, 0) & 255) > (one(0xFF000000, 200, 0, 0, 0xFF0B0C0F, 0) & 255) + 60);
		int[] g = {0xFF404040};
		YoldaCarMix.row(g, new int[]{0}, null, null, 1, new YoldaCarMix.Look(0, 0, 1.4f, 1, 1, 0));
		assertEquals(g[0] & 255, (g[0] >> 8) & 255);
	}
}
