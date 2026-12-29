package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.List;

public class YoldaTripTest {
	private static final YoldaTrip T = new YoldaTrip("Ev", 41.02, 29.01, List.of(new YoldaRoute.Stop("Migros \"Moda\"", 40.98, 29.03, 0)), 1_000_000L);

	@Test
	public void yazilanYolculukAynenOkunur() {
		assertEquals(T, YoldaTrip.decode(T.encode()));
		assertNull(YoldaTrip.decode(null));
		assertNull(YoldaTrip.decode("{bozuk"));
	}

	@Test
	public void eskiYaDaVarilmisYolculukOnerilmez() {
		assertTrue(T.worth(1_000_000L + 3_600_000L, new double[]{40.9, 29.2, -1}));
		assertTrue(T.worth(1_000_000L, null));
		assertFalse(T.worth(1_000_000L + YoldaTrip.OLD + 1, null));
		assertEquals(true, T.fresh(1_000_000L + 5 * 60_000));
		assertFalse("yirmi dakikadan eskisi sorulur", T.fresh(1_000_000L + 21 * 60_000));
		assertFalse(T.worth(1_000_000L, new double[]{41.0201, 29.0101, -1}));
	}
}
