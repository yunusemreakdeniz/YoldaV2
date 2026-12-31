package me.aap.fermata.ui.view;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/** Uyarı cümlesinden kalan yol, ne olduğu ve sınır ayrılır. */
public class YoldaAlertPartsTest {
	private static void is(String text, int m, String what, int lim) {
		YoldaAlertOverlay.Parts p = YoldaAlertOverlay.parse(text);
		assertEquals(text, m, p.meters());
		assertEquals(text, what, p.what());
		assertEquals(text, lim, p.limit());
	}

	@Test
	public void parcalar() {
		is("⚠ 500 metre sonra radar, hız sınırı 70", 500, "Radar", 70);
		is("1 kilometre sonra ortalama hız denetimi, hız sınırı 110", 1000, "Ortalama hız denetimi", 110);
		is("Dikkat, kırmızı ışık kamerası", -1, "Kırmızı ışık kamerası", 0);
		is("Dikkat, radar, hız sınırı 50", -1, "Radar", 50);
		is("200 metre sonra tünel, farlarını aç", 200, "Tünel, farlarını aç", 0);
		is("Ortalaman 96, sınır 82. Yavaşla", -1, "Ortalaman 96. Yavaşla", 82);
		is("Ortalama hız denetimi başladı, sınır 110", -1, "Ortalama hız denetimi başladı", 110);
		is("Ortalama hız denetimi başladı, sınır 82. Yaklaşık 3 kilometre sürüyor", -1, "Ortalama hız denetimi başladı. Yaklaşık 3 kilometre sürüyor", 82);
		is("Ortalaman 96, sınır 82. 70 ile gidersen sınıra inersin", -1, "Ortalaman 96. 70 ile gidersen sınıra inersin", 82);
		is("Okul bölgesi, yavaşla", -1, "Okul bölgesi, yavaşla", 0);
	}

	/** Aynı anda gelen uyarılar: önemli olan öne geçer, eşit olan bekler; bekleyen mesafe uyarısı bayatlar. */
	@Test
	public void sira() {
		YoldaAlertOverlay.Note mola = new YoldaAlertOverlay.Note("mola", false, 'f', 0), hava = new YoldaAlertOverlay.Note("hava", false, 'w', 0),
				radar = new YoldaAlertOverlay.Note("500", false, 'r', 0), yakin = new YoldaAlertOverlay.Note("150", true, 'r', 0),
				kasis = new YoldaAlertOverlay.Note("kasis", false, 'h', 0);
		org.junit.Assert.assertTrue(YoldaAlertOverlay.interrupts(mola, radar));
		org.junit.Assert.assertTrue(YoldaAlertOverlay.interrupts(radar, yakin));
		org.junit.Assert.assertFalse(YoldaAlertOverlay.interrupts(mola, hava));
		org.junit.Assert.assertFalse(YoldaAlertOverlay.interrupts(radar, kasis));
		org.junit.Assert.assertTrue(hava.fresh(20_000));
		org.junit.Assert.assertFalse(kasis.fresh(6_000));
	}

	/** Dar yol şeridi: varış satırı kesilmez, kısalır. */
	@Test
	public void dardaVaris() {
		String s = "21 dk · 6,7 km · varış 20:30";
		org.junit.Assert.assertEquals(s, YoldaNavStrip.fitEta(s, x -> true));
		org.junit.Assert.assertEquals("21 dk · 6,7 km · 20:30", YoldaNavStrip.fitEta(s, x -> x.length() <= 23));
		org.junit.Assert.assertEquals("21 dk · 20:30", YoldaNavStrip.fitEta(s, x -> x.length() <= 15));
		org.junit.Assert.assertEquals("20:30", YoldaNavStrip.fitEta(s, x -> false));
	}

	@Test
	public void bildirimdeEmojiYinelenmez() {
		org.junit.Assert.assertEquals("Radar listesi", YoldaStyle.plain("📡 Radar listesi"));
		org.junit.Assert.assertEquals("“Merhaba Yolda” hazır", YoldaStyle.plain("“Merhaba Yolda” hazır"));
		org.junit.Assert.assertEquals("3 radar", YoldaStyle.plain("⚠️ 3 radar"));
		org.junit.Assert.assertEquals("✓", YoldaStyle.plain("✓"));
	}
}
