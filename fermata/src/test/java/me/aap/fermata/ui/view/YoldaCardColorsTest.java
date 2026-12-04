package me.aap.fermata.ui.view;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

/** Kart renkleri: temaya göre (null), tek renk (hepsi aynı), skala (uçlar skalanın uçları, sıra boyunca değişir). */
public class YoldaCardColorsTest {
	@Test
	public void kipler() {
		assertNull(YoldaCardColors.colors("theme", 0, 5));
		int[] a = YoldaCardColors.colors("single:1", 0, 5), b = YoldaCardColors.colors("single:1", 4, 5);
		assertArrayEquals(a, b);
		int[] st = (int[]) YoldaCardColors.SCALES[0][1];
		assertEquals(st[0], YoldaCardColors.colors("scale:0", 0, 5)[0]);
		assertEquals(st[2], YoldaCardColors.colors("scale:0", 4, 5)[0]);
		assertNotEquals(YoldaCardColors.colors("scale:0", 1, 5)[0], YoldaCardColors.colors("scale:0", 3, 5)[0]);
		assertEquals(st[0], YoldaCardColors.colors("scale:0", 0, 1)[0]); // tek kart
		assertEquals("bozuk sıra: ilk", YoldaCardColors.colors("single:0", 0, 1)[0], YoldaCardColors.colors("single:x", 0, 1)[0]);
	}
}
