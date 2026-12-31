package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Pil: GPS ne zaman çalışır, hizmet ne zaman kapanır, süsler ne zaman durur (kullanıcı 30 Ara: "şarj çok tüketiyor"). */
public class YoldaPowerTest {
	private static final long MIN = 60_000L;

	/** İşteyken harita 5,7 km geride gösteriyordu: kaba konum eski yeri bırakmalı, iyi konum eski yeri doğrulamamalı. */
	@Test
	public void eskiYerTakilmaz() {
		assertEquals("ilk konum kaba bile olsa eski yer bırakılır", YoldaRadar.Place.TAKE, YoldaRadar.place(5700, 500, 0));
		assertEquals("iyi konum eski yeri doğrulamaz", YoldaRadar.Place.TAKE, YoldaRadar.place(5700, 30, 0));
		assertEquals(YoldaRadar.Place.SAME, YoldaRadar.place(60, 30, 0));
		assertEquals("kaba konum bir şey söylemez", YoldaRadar.Place.UNSURE, YoldaRadar.place(700, 800, 0));
		assertEquals("yer hiç bilinmiyorsa kaba konum da alınır", YoldaRadar.Place.TAKE, YoldaRadar.place(-1, 900, 0));
		assertEquals("kaba yerin yerine iyisi geçer", YoldaRadar.Place.TAKE, YoldaRadar.place(150, 25, 500));
	}

	@Test
	public void gpsHizi() {
		assertEquals("araçta hep sürekli", YoldaRadar.Rate.FAST, YoldaRadar.rate(true, false, false, -1, -1, -1));
		assertEquals("yolda sürekli", YoldaRadar.Rate.FAST, YoldaRadar.rate(false, false, false, MIN, -1, -1));
		assertEquals("yeni açılan ekranda konum bulunsun", YoldaRadar.Rate.SLOW, YoldaRadar.rate(false, true, false, -1, -1, MIN));
		assertEquals("masada açık duran telefonda GPS yok", YoldaRadar.Rate.REST, YoldaRadar.rate(false, true, false, -1, -1, 5 * MIN));
		assertEquals("arkada GPS yok", YoldaRadar.Rate.REST, YoldaRadar.rate(false, false, false, 4 * MIN, -1, MIN));
		assertEquals("kısa mola", YoldaRadar.Rate.SLOW, YoldaRadar.rate(false, false, true, 4 * MIN, -1, -1));
		assertEquals("uzun mola", YoldaRadar.Rate.REST, YoldaRadar.rate(false, false, true, 20 * MIN, -1, -1));
		assertEquals("telefon oynadı: bir dakika bakılır", YoldaRadar.Rate.FAST, YoldaRadar.rate(false, false, false, -1, 5000, -1));
		assertEquals(YoldaRadar.Rate.REST, YoldaRadar.rate(false, false, false, -1, 2 * MIN, -1));
	}

	@Test
	public void yerindenAyrildi() {
		assertTrue(YoldaRadar.left(320, 30));
		assertFalse("evin içinde Wi-Fi konumu oynar", YoldaRadar.left(90, 30));
		assertFalse("baz istasyonu konumu kabadır", YoldaRadar.left(900, 800));
		assertTrue(YoldaRadar.left(3000, 800));
	}

	@Test
	public void hizmetKapanir() {
		assertTrue("arkada kalan ekran hizmeti ayakta tutmaz", YoldaDriveService.done(false, false, false, 16 * MIN));
		assertFalse(YoldaDriveService.done(false, false, false, 10 * MIN));
		assertFalse("araçta kapanmaz", YoldaDriveService.done(true, false, false, 600 * MIN));
		assertFalse("ekranda görünürken kapanmaz", YoldaDriveService.done(false, true, false, 600 * MIN));
		assertFalse("yol tarifi sürerken mola", YoldaDriveService.done(false, false, true, 40 * MIN));
		assertTrue(YoldaDriveService.done(false, false, true, 100 * MIN));
	}

	@Test
	public void tarifDinlenir() {
		assertTrue(YoldaGuide.sleeps(false, false, false, false, 11 * MIN));
		assertFalse("kırmızı ışık", YoldaGuide.sleeps(false, false, false, false, 2 * MIN));
		assertFalse(YoldaGuide.sleeps(true, false, false, false, 60 * MIN));
		assertFalse(YoldaGuide.sleeps(false, true, false, false, 60 * MIN));
		assertFalse("yeniden yola çıktı", YoldaGuide.sleeps(false, false, true, false, 60 * MIN));
		assertFalse("Haritalar için bir kez bakılıyor", YoldaGuide.sleeps(false, false, false, true, 60 * MIN));
	}

	@Test
	public void susler() {
		assertTrue(YoldaPower.saving(18, false, false));
		assertFalse("şarjdayken durmaz", YoldaPower.saving(5, true, true));
		assertTrue("pil tasarrufu", YoldaPower.saving(80, false, true));
		assertFalse(YoldaPower.saving(60, false, false));
		assertFalse("okunamadı", YoldaPower.saving(-1, false, false));
	}

	@Test
	public void gunlukSatiri() {
		assertEquals(" · son 12 dk: pil -3, işlemci %8, GPS sürekli 4 dk, seyrek 2 dk",
				YoldaPower.spent(12 * MIN, 3, 12 * MIN * 8 / 100, 4 * MIN, 2 * MIN));
	}
}
