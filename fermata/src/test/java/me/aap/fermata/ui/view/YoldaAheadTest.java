package me.aap.fermata.ui.view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import java.util.List;

import me.aap.fermata.ui.fragment.YoldaWeather;

/** Önündeki yol: duraklar zaman sırasında, tekrarsız; yağmur ve gün batımı doğru saatte. */
public class YoldaAheadTest {
	private static YoldaAhead.Stop s(String type, int at) {
		return new YoldaAhead.Stop(type, at, type, "", false);
	}

	@Test
	public void siraliVeTekrarsiz() {
		assertEquals(List.of(s("calendar", 930), s("prayer", 1023), s("weather", 1100)),
				YoldaAhead.order(List.of(s("weather", 1100), s("sun", 1026), s("prayer", 1023), s("calendar", 930), s("prayer", 1130))));
		// Güneş vakti ile gün doğumu aynı olay; yağmur ise ayrı durak
		assertEquals(1, YoldaAhead.order(List.of(s("prayer", 444), s("sun", 460))).size());
		assertEquals(2, YoldaAhead.order(List.of(s("weather", 1020), s("sun", 1035))).size());
		assertEquals("00:15", s("calendar", 1455).time());
	}

	@Test
	public void darYerdeAzDurak() {
		List<YoldaAhead.Stop> l = List.of(s("a", 1), s("b", 2), s("c", 3));
		assertEquals(3, YoldaAhead.fit(l, 330).size());
		assertEquals(2, YoldaAhead.fit(l, 240).size());
		assertEquals(1, YoldaAhead.fit(l, 100).size());
	}

	@Test
	public void yagmur() {
		List<YoldaWeather.Hour> h = List.of(new YoldaWeather.Hour("14:00", 11, 3), new YoldaWeather.Hour("15:00", 11, 3), new YoldaWeather.Hour("16:00", 10, 61));
		YoldaAhead.Stop r = YoldaAhead.rain(new YoldaWeather.Now(11, 3, 5, "", h), 14 * 60 + 10);
		assertEquals("16:00", r.time());
		assertEquals("Yağmur", r.label());
		assertEquals("Yağış diner", YoldaAhead.rain(new YoldaWeather.Now(11, 61, 5, "", h), 14 * 60 + 10).label());
		assertNull(YoldaAhead.rain(null, 0));
	}

	@Test
	public void gunBatimi() {
		long noon = 1798272000000L; // 26 Aralık 2026 08:00 UTC = 11:00 TSİ
		YoldaAhead.Stop g = YoldaAhead.sun(noon, 11 * 60, 41.0, 29.0);
		assertNotNull(g);
		assertEquals("Gün batımı", g.label());
		assertEquals(17 * 60 + 41, g.at(), 6); // İstanbul 17:41
	}
}
