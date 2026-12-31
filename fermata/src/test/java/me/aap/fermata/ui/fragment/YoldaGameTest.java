package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.File;
import java.util.List;

public class YoldaGameTest {
	private static final String H = "appassets.androidplatform.net";

	@Test
	public void yalnizOyununDosyalari() {
		assertEquals("oyun/v/araba.bin", YoldaGame.assetOf("https", H, "/oyun/v/araba.bin"));
		assertNull(YoldaGame.assetOf("https", H, "/licenses/a.txt"));
		assertNull(YoldaGame.assetOf("https", H, "/oyun/../yolda_radars.csv"));
		assertNull(YoldaGame.assetOf("https", "example.com", "/oyun/index.html"));
		assertNull(YoldaGame.assetOf("file", H, "/oyun/index.html"));
		assertEquals("text/javascript", YoldaGame.mime("/oyun/oyun.js"));
		assertEquals("image/webp", YoldaGame.mime("/oyun/v/a.webp"));
	}

	@Test
	public void havaOyununHavasi() {
		assertEquals("acik", YoldaGame.sky(null));
		int[] c = {0, 1, 2, 3, 45, 61, 75, 80, 86, 95};
		String[] w = {"acik", "acik", "bulut", "bulut", "sis", "yagmur", "kar", "yagmur", "kar", "yagmur"};
		for (int i = 0; i < c.length; i++) assertEquals("kod " + c[i], w[i], YoldaGame.sky(new YoldaWeather.Now(10, c[i], 0, "", List.of())));
	}

	@Test
	public void tuneldeHizKisaSureKorunur() {
		assertEquals(70, YoldaGame.keepSpeed(70, 60_000));
		assertEquals("Uzun süre konum yoksa bilinmiyor", -1, YoldaGame.keepSpeed(70, 10 * 60_000));
		assertEquals("Dururken kesilirse bilinmiyor", -1, YoldaGame.keepSpeed(3, 1000));
	}

	@Test
	public void gercekDonusOyunaGecer() {
		assertEquals("Sağa", 10, YoldaGame.turn(80, 90, 1000), .01);
		assertEquals("Sola", -10, YoldaGame.turn(90, 80, 1000), .01);
		assertEquals("Kuzeyden geçerken", 6, YoldaGame.turn(357, 3, 1000), .01);
		assertEquals("Kuzeyden sola", -6, YoldaGame.turn(3, 357, 1000), .01);
		assertEquals("Yön yok", 0, YoldaGame.turn(-1, 90, 1000), 0);
		assertEquals("Ara uzun (tünel)", 0, YoldaGame.turn(10, 90, 9000), 0);
		assertEquals("Sıçrama sınırlı", 45, YoldaGame.turn(0, 170, 1000), .01);
	}

	/** Oyunun istediği bütün dosyalar pakette ve toplamı küçük (uygulama şişmesin). */
	@Test
	public void dosyalarEksiksizVeKucuk() {
		File d = new File("src/main/assets/oyun");
		long n = 0;
		for (String f : new String[]{"index.html", "oyun.js", "stil.css", "atolye.html", "atolye.js", "KAYNAKLAR.txt", "v/araba.bin", "v/asf.webp", "v/r_tokyo.webp", "v/r_orman.webp", "v/r_sahil.webp", "v/r_kar.webp", "v/r_bogaz.webp", "v/r_kapadokya.webp", "v/r_yayla.webp"})
			assertTrue(f + " yok", new File(d, f).isFile());
		int ortak = 0; // three.js oyunla atölyenin ortak dosyasında: eskisi pakette kalıp yer kaplamasın
		for (File f : d.listFiles()) if (f.getName().startsWith("ortak-")) ortak++;
		assertEquals("Ortak dosya", 1, ortak);
		for (File f : new File(d, "v").listFiles()) n += f.length();
		assertTrue("Görseller büyüdü: " + n, n < 3_000_000);
	}
}
