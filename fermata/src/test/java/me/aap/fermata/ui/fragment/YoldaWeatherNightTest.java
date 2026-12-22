package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.time.Instant;

/** Hava simgesi gece / gündüz: güneş ufkun altındaysa ay (gece 02:27'de "☀️ Açık" görünüyordu). */
public class YoldaWeatherNightTest {
	private static long t(String iso) {
		return Instant.parse(iso).toEpochMilli();
	}

	@Test
	public void ankara() {
		assertFalse(YoldaWeather.isNight(t("2026-12-22T09:00:00Z"), 39.93, 32.85)); // 12:00
		assertTrue(YoldaWeather.isNight(t("2026-12-22T19:00:00Z"), 39.93, 32.85)); // 22:00
		assertTrue(YoldaWeather.isNight(t("2026-12-22T02:30:00Z"), 39.93, 32.85)); // 05:30
		assertFalse(YoldaWeather.isNight(t("2026-06-21T16:30:00Z"), 39.93, 32.85)); // yaz 19:30, güneş batmadı
		assertTrue(YoldaWeather.isNight(t("2026-06-21T18:30:00Z"), 39.93, 32.85)); // yaz 21:30
	}

	@Test
	public void mendocino() { // testteki konum: 02:27 UTC = 18:27 yerel, güneş batmış
		assertTrue(YoldaWeather.isNight(t("2026-12-22T02:27:00Z"), 39.3, -123.4));
		assertFalse(YoldaWeather.isNight(t("2026-12-21T20:00:00Z"), 39.3, -123.4)); // 12:00 yerel
	}

	@Test
	public void ekvator() {
		assertFalse(YoldaWeather.isNight(t("2026-03-20T12:00:00Z"), 0, 0));
		assertTrue(YoldaWeather.isNight(t("2026-03-20T00:00:00Z"), 0, 0));
	}

	@Test
	public void saatlikTahminGeceAySimgesi() {
		String sun = YoldaWeather.emoji(0);
		assertEquals("🌙", YoldaWeather.emojiAt(0, "21:00", "08:12", "17:35"));
		assertEquals("🌙", YoldaWeather.emojiAt(1, "03:00", "08:12", "17:35"));
		assertEquals("☁️", YoldaWeather.emojiAt(2, "17:35", "08:12", "17:35"));
		assertEquals(sun, YoldaWeather.emojiAt(0, "12:00", "08:12", "17:35"));
		assertEquals(sun, YoldaWeather.emojiAt(0, "21:00", "", ""));
		assertEquals(YoldaWeather.emoji(61), YoldaWeather.emojiAt(61, "23:00", "08:12", "17:35"));
	}
}
