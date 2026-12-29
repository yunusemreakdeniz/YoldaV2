package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.List;

/** Yazıyla verilen hedef doğru yere çözülür. */
public class YoldaPlacesTest {
	private static YoldaPlaces.Spot spot(String name, String about, double la, double lo, boolean transit, boolean google) {
		return new YoldaPlaces.Spot(name, about, la, lo, transit, google);
	}

	@Test
	public void havalimaniMetroDuragiDegil() {
		YoldaPlaces.Spot metro = spot("M11 Gayrettepe-İstanbul Havalimanı-Halkalı Metro Hattı", "Mahmut Muhtar Sokağı, Esentepe, Şişli, İstanbul", 41.07, 29.01, true, false),
				air = spot("İstanbul Havalimanı", "İstanbul Havalimanı, Arnavutköy, İstanbul", 41.26, 28.74, false, false);
		assertEquals(air, YoldaPlaces.best("İstanbul Havalimanı", List.of(metro, air), 41.01, 29.0).spot());
		assertFalse("yalnız durak varsa emin değil", YoldaPlaces.best("İstanbul Havalimanı", List.of(metro), 41.01, 29.0).sure());
		assertEquals(metro, YoldaPlaces.best("İstanbul Havalimanı metro", List.of(metro), 41.01, 29.0).spot());
	}

	@Test
	public void adresinHepsiTutsun() {
		String q = "Barbaros Mah. Mor Sümbül Sk. No:5, 34746 Ataşehir/İstanbul, Türkiye";
		YoldaPlaces.Spot right = spot("5", "Barbaros, Mor Sümbül Sk. No:5, 34746 Ataşehir/İstanbul", 40.994, 29.103, false, true),
				wrong = spot("Barbaros Bulvarı", "Barbaros Bulvarı, Beşiktaş, İstanbul", 41.05, 29.0, false, false);
		YoldaPlaces.Found f = YoldaPlaces.best(q, List.of(wrong, right), 41.04, 29.0);
		assertEquals(right, f.spot());
		assertTrue(f.sure());
		assertFalse(YoldaPlaces.best(q, List.of(wrong), 41.04, 29.0).sure());
		assertNull(YoldaPlaces.best(q, List.of(spot("Kale", "Kale, Kayseri", 38.7, 35.5, false, false)), 41.04, 29.0));
	}

	@Test
	public void ayniAdlilardanYakindaki() {
		YoldaPlaces.Spot far = spot("Migros", "Migros, Kayseri", 38.7, 35.5, false, false), near = spot("Migros", "Migros, Kadıköy, İstanbul", 40.99, 29.03, false, false);
		assertEquals(near, YoldaPlaces.best("Migros", List.of(far, near), 41.0, 29.0).spot());
	}

	@Test
	public void gunlukteYolculukKesilmez() {
		StringBuilder b = new StringBuilder("29.12 08:01:00  Yol tarifi: Yolda başladı, 12 km\n");
		for (int i = 0; i < 400; i++) b.append("29.12 09:03:00  Zemin: başka satır ").append(i).append('\n');
		String s = YoldaLog.digest(b.toString());
		assertTrue(s.contains("Yolda başladı, 12 km"));
		assertTrue(s.contains("satır 399"));
		assertTrue(s.length() < 16_000);
		assertEquals("kısa", YoldaLog.digest("kısa"));
	}
}
