package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class YoldaLeaveTest {
	private static final long Q = YoldaLeave.QUARTER, M = 60_000L;
	private static final long NOW = 1_800_000_000_000L / Q * Q;

	@Test
	public void enErkenVarisSonrakiCeyrek() {
		assertEquals(NOW + 2 * Q, YoldaLeave.earliest(NOW, 20 * 60));
		assertEquals("tam çeyrekte olduğu gibi", NOW + 2 * Q, YoldaLeave.earliest(NOW, 30 * 60));
	}

	@Test
	public void secilenSaatSinirlanir() {
		assertEquals(NOW + 2 * Q, YoldaLeave.clamp(NOW - Q, NOW, 20 * 60));
		assertEquals(NOW + 8 * Q, YoldaLeave.clamp(NOW + 8 * Q, NOW, 20 * 60));
		assertEquals(NOW + 2 * Q + 24 * 3_600_000L, YoldaLeave.clamp(NOW + 999 * Q, NOW, 20 * 60));
	}

	@Test
	public void cikisVeHaber() {
		long out = YoldaLeave.depart(NOW + 4 * Q, 22 * 60 + 10);
		assertEquals("dakikaya aşağı", NOW + 37 * M, out);
		assertEquals(out - 10 * M, YoldaLeave.remindAt(out, NOW));
		assertEquals("on dakika kalmamışsa çıkışta", out, YoldaLeave.remindAt(out, out - 5 * M));
		assertTrue(YoldaLeave.message("Ev", out, NOW + 4 * Q, out - 10 * M).startsWith("Hatırlatma: 10 dakika sonra yola çık. Ev, varış "));
		assertTrue(YoldaLeave.message("Ev", out, NOW + 4 * Q, out).startsWith("Hatırlatma: yola çıkma vakti. Ev, varış "));
	}

	@Test
	public void tomTomIstegi() throws Exception {
		String u = YoldaLeave.url(YoldaRoute.tomTomUrl("K", 41, 29, 41.1, 29.1, -1, 0, new YoldaRoute.Avoid(true, false, false)), NOW);
		assertTrue(u, u.contains("&arriveAt=20") && u.contains("routeRepresentation=summaryOnly") && u.contains("avoid=tollRoads"));
		assertFalse("varış saatiyle seçenek istenmez", u.contains("maxAlternatives"));
		assertEquals(1500, YoldaLeave.parse("{\"routes\":[{\"summary\":{\"lengthInMeters\":9000,\"travelTimeInSeconds\":1500}}]}"));
	}
}
