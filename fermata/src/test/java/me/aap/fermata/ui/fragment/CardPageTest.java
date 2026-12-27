package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import java.util.Calendar;

/** Kart sayfalarının hesapları: tutulan takımın sonucu ve etkinliğin günü. */
public class CardPageTest {
	private static YoldaSports.Match m(String h, String a, int hs, int as) {
		return new YoldaSports.Match(h, a, hs, as, "2026-12-27", "");
	}

	@Test
	public void outcome() {
		assertEquals(Integer.valueOf(1), CardPageFragment.outcome(m("Göztepe", "Fenerbahçe", 0, 2), "Fenerbahçe"));
		assertEquals(Integer.valueOf(-1), CardPageFragment.outcome(m("Fenerbahçe", "Göztepe", 0, 2), "Fenerbahçe"));
		assertEquals(Integer.valueOf(0), CardPageFragment.outcome(m("Fenerbahçe", "Göztepe", 2, 2), "Fenerbahçe"));
		assertNull(CardPageFragment.outcome(m("Fenerbahçe", "Göztepe", -1, -1), "Fenerbahçe"));
		assertNull(CardPageFragment.outcome(m("Beşiktaş", "Göztepe", 1, 0), "Fenerbahçe"));
		assertNull(CardPageFragment.outcome(m("Beşiktaş", "Göztepe", 1, 0), null));
	}

	@Test
	public void dayNames() {
		Calendar c = Calendar.getInstance();
		c.set(2026, Calendar.DECEMBER, 31, 22, 0, 0);
		long now = c.getTimeInMillis(), h = 3_600_000L;
		assertEquals("Bugün", CardPageFragment.dayName(new YoldaCalendar.Event(now - h, now + h, "a", "", false), now));
		assertEquals("Bugün", CardPageFragment.dayName(new YoldaCalendar.Event(now + h, now + 2 * h, "a", "", false), now));
		assertEquals("Yarın", CardPageFragment.dayName(new YoldaCalendar.Event(now + 5 * h, now + 6 * h, "a", "", false), now)); // yıl dönümü
		assertEquals("2 Ocak Cumartesi", CardPageFragment.dayName(new YoldaCalendar.Event(now + 30 * h, now + 31 * h, "a", "", false), now));
	}
}
