package me.aap.fermata.ui.view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Canlı yol hesapları: güneş, gökyüzü, dönüşün yaklaşması. */
public class YoldaRoadTest {
	private static long utc(int mo, int day, int h, int min) {
		return java.time.OffsetDateTime.of(2026, mo, day, h, min, 0, 0, java.time.ZoneOffset.UTC).toInstant().toEpochMilli();
	}

	@Test
	public void gunesGercekYerinde() {
		// Ankara: 21 Haziran öğle ~73.5°, 21 Aralık öğle ~26.7°; gece ufkun çok altında
		assertEquals(73.5f, YoldaRoad.sunAltitude(utc(6, 21, 9, 51), 39.9, 32.85), 1f);
		assertEquals(26.7f, YoldaRoad.sunAltitude(utc(12, 21, 9, 47), 39.9, 32.85), 1f);
		assertTrue(YoldaRoad.sunAltitude(utc(12, 21, 21, 0), 39.9, 32.85) < -40);
		for (int h = 0; h < 24; h++) { // var olan gün batımı hesabıyla uyumlu
			long at = utc(12, 26, h, 0);
			float a = YoldaRoad.sunAltitude(at, 41, 29);
			if (Math.abs(a) > 2) assertEquals("saat " + h, a < 0, YoldaStyle.sunDown(at, 41, 29));
		}
	}

	@Test
	public void gokyuzuKararir() {
		assertEquals(1f, YoldaRoad.darkness(-20), 0);
		assertEquals(0f, YoldaRoad.darkness(30), 0);
		int[] gece = YoldaRoad.skyColors(-30), gun = YoldaRoad.skyColors(40);
		for (int i = 0; i < 3; i++) assertTrue((gece[i] & 255) < (gun[i] & 255));
	}

	@Test
	public void donusYaklasir() {
		float once = 0;
		for (int m = 1000; m >= 0; m -= 50) {
			float q = YoldaRoad.turnDepth(m);
			assertTrue((q >= once) && (q >= .13f) && (q <= .5f));
			once = q;
		}
	}
}
