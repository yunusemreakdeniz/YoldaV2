package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.List;

/** Google Haritalar'daki yolculuğun Yolda'daki eşi: kalan yol, yol eşleştirme, paylaşılan bağlantıdan hedef. */
public class YoldaMapsSyncTest {
	private static YoldaRoute.Plan plan(int meters, int turnAt, String road) {
		return new YoldaRoute.Plan("Ev", new double[]{40, 29, 40.05, 29.05}, new int[]{0, meters}, meters, 900, 0, false,
				List.of(new YoldaRoute.Step(turnAt, 90, 0, road, false), new YoldaRoute.Step(meters, 0, 0, "", true)), List.of(), List.of());
	}

	@Test
	public void kalanYol() {
		assertEquals(6700, YoldaMapsSync.left("21 dk · 6,7 km · varış 21:04"));
		assertEquals(450, YoldaMapsSync.left("2 dk · 450 m · Varış 21:04"));
		assertEquals(12000, YoldaMapsSync.left("18 min · 12 km · 14:32"));
		assertEquals(-1, YoldaMapsSync.left("21 dk · varış 21:04"));
		assertEquals(-1, YoldaMapsSync.left(null));
	}

	@Test
	public void yolTutuyor() {
		YoldaRoute.Plan p = plan(6700, 300, "Atatürk Caddesi");
		assertTrue(YoldaMapsSync.fits(p, 6700, 300, "Atatürk Cd. yönünde sağa dönün") >= 0);
		assertTrue(YoldaMapsSync.fits(p, 6600, 340, "Başka sokak") >= 0); // dönüş aynı yerde
		assertTrue(YoldaMapsSync.fits(p, 6600, 900, "Atatürk Cd. yönünde sağa dönün") >= 0); // sokak aynı
		assertEquals(-1, YoldaMapsSync.fits(p, 6700, 900, "Başka sokak")); // boyu tuttu, dönüş başka
		assertEquals(-1, YoldaMapsSync.fits(p, 9000, 300, "Atatürk Cd."));
		assertEquals(-1, YoldaMapsSync.fits(p, 100, 300, "Atatürk Cd."));
	}

	@Test
	public void haritaBaglantisi() {
		assertTrue(YoldaMapsSync.isMap("https://maps.app.goo.gl/AbC123"));
		assertTrue(YoldaMapsSync.isMap("https://www.google.com.tr/maps/place/X/@39.9,32.8,17z"));
		assertTrue(YoldaMapsSync.isMap("https://waze.com/ul?ll=39.9,32.8"));
		assertTrue(YoldaMapsSync.isMap("geo:39.9,32.8"));
		assertFalse(YoldaMapsSync.isMap("https://www.google.com/search?q=maps"));
		assertFalse(YoldaMapsSync.isMap("https://youtu.be/dQw4w9WgXcQ"));
		assertFalse(YoldaMapsSync.isMap(null));
	}

	@Test
	public void baglantidanHedef() {
		assertEquals("39.920770,32.854110", YoldaMapsSync.destOf("https://www.google.com/maps/place/K%C4%B1z%C4%B1lay/@39.91,32.84,17z/data=!3m1!4b1!4m6!3m5!1s0x0:0x0!8m2!3d39.920770!4d32.854110"));
		assertEquals("Kızılay", YoldaMapsSync.destOf("https://www.google.com/maps/place/K%C4%B1z%C4%B1lay/"));
		assertEquals("Ankara Kalesi", YoldaMapsSync.destOf("https://www.google.com/maps/dir/39.9,32.8/Ankara+Kalesi/@39.9,32.8,14z"));
		assertEquals("39.94,32.86", YoldaMapsSync.destOf("https://www.google.com/maps/dir/A/B/data=!4m8!1m3!2m2!1d32.80!2d39.90!1m3!2m2!1d32.86!2d39.94"));
		assertEquals("39.9,32.8", YoldaMapsSync.destOf("https://maps.google.com/maps?q=39.9,32.8"));
		assertEquals("39.9,32.8", YoldaMapsSync.destOf("https://waze.com/ul?ll=39.9%2C32.8&navigate=yes"));
		assertEquals("39.91,32.84", YoldaMapsSync.destOf("https://www.google.com/maps/@39.91,32.84,17z"));
		assertNull(YoldaMapsSync.destOf("https://maps.app.goo.gl/AbC123"));
	}

	@Test
	public void paylasilanAd() {
		assertEquals("Ankara Kalesi", YoldaMapsSync.nameOf("Ankara Kalesi\nhttps://maps.app.goo.gl/AbC123"));
		assertNull(YoldaMapsSync.nameOf("https://maps.app.goo.gl/AbC123"));
	}

	@Test
	public void konumAdresi() {
		assertEquals("39.9,32.8", YoldaShare.geoDest("geo:39.9,32.8"));
		assertEquals("Kızılay", YoldaShare.geoDest("geo:39.9,32.8?q=K%C4%B1z%C4%B1lay"));
		assertEquals("39.92,32.85", YoldaShare.geoDest("geo:0,0?q=39.92,32.85(Ev)"));
		assertEquals("39.92,32.85", YoldaShare.geoDest("google.navigation:q=39.92,32.85&mode=d"));
		assertNull(YoldaShare.geoDest("geo:0,0"));
	}
}
