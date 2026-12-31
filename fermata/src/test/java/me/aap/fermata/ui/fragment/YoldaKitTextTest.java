package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import me.aap.fermata.ui.view.YoldaKit;

/** Boş durum yazıları: sayı birimden, son kısa sözcük öncekinden ayrı satıra düşmez. */
public class YoldaKitTextTest {
	@Test
	public void sayiBirimdenAyrilmaz() {
		String s = YoldaKit.keepLastWords("Araçla 1 km'den uzun bir yolculuktan sonra özeti burada görünür.");
		assertEquals("Araçla 1\u00A0km'den uzun bir yolculuktan sonra özeti burada görünür.", s);
		assertEquals("kartında görünür; tek dokunuşla aranır.", YoldaKit.keepLastWords("kartında görünür; tek dokunuşla aranır."));
		assertEquals("Bağlantıyı kontrol\u00A0et.", YoldaKit.keepLastWords("Bağlantıyı kontrol et."));
		assertEquals("Mola 15\u00A0dk\u00A0sonra", YoldaKit.keepLastWords("Mola 15 dk sonra"));
		assertEquals("2 kmlik yol", YoldaKit.keepLastWords("2 kmlik yol").replace('\u00A0', ' ')); // birim değil
		assertEquals("Kat 3 merdiven", YoldaKit.keepLastWords("Kat 3 merdiven").replace('\u00A0', ' '));
	}

	@org.junit.Test
	public void ilkOkunurSozcuk() {
		org.junit.Assert.assertEquals("⚠ Kuvvetli", me.aap.fermata.ui.view.YoldaKit.firstWord("⚠ Kuvvetli yağış · 21:00'de"));
		org.junit.Assert.assertEquals("Sağanak", me.aap.fermata.ui.view.YoldaKit.firstWord("Sağanak yağış"));
		org.junit.Assert.assertEquals("⚠", me.aap.fermata.ui.view.YoldaKit.firstWord("⚠"));
	}
}
