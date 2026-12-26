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
		is("Okul bölgesi, yavaşla", -1, "Okul bölgesi, yavaşla", 0);
	}
}
