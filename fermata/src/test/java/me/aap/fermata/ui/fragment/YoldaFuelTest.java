package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Akaryakıt: OpenVan.camp yanıtı, değişim oku, yol maliyeti. */
public class YoldaFuelTest {
	@Test
	public void turkiyeOkunur() throws Exception {
		String json = "{\"success\":true,\"data\":{\"DE\":{\"prices\":{\"gasoline\":1.8}},"
				+ "\"TR\":{\"currency\":\"TRY\",\"prices\":{\"gasoline\":71.0886,\"diesel\":95.1446,\"lpg\":50.7367,\"cng\":null},"
				+ "\"price_changes\":{\"gasoline\":-4.5055,\"diesel\":-0.9349,\"lpg\":0},\"fetched_at\":\"2026-11-15T18:28:46+03:00\"}}}";
		YoldaFuel.Prices p = YoldaFuel.parse(json);
		assertNotNull(p);
		assertEquals(71.0886, p.of("gasoline"), 1e-6);
		assertEquals(95.1446, p.of("diesel"), 1e-6);
		assertEquals(50.7367, p.of("lpg"), 1e-6);
		assertEquals("▼ 4,51", YoldaFuel.change(p.changeOf("gasoline")));
		assertEquals("", YoldaFuel.change(p.changeOf("lpg")));
		assertEquals("71,09 ₺", YoldaFuel.money(p.of("gasoline")));
		assertNull(YoldaFuel.parse("{\"data\":{}}"));
	}

	/** LPG ve Opet'in yanıt vermediği yer il ortalamasından; saklanan kısa kayıt aynı fiyatları verir. */
	@Test
	public void ilOrtalamasi() throws Exception {
		org.json.JSONObject tr = new org.json.JSONObject("{\"prices\":{\"gasoline\":77.27,\"diesel\":89.13,\"lpg\":46.57},\"fetched_at\":\"2026-12-27T18:32:59+03:00\","
				+ "\"sources\":[\"x\"],\"subdivisions\":[{\"code\":\"TR-01\",\"name\":\"Adana\",\"prices\":{\"gasoline\":79.2,\"diesel\":91.1,\"lpg\":46.94}},{\"code\":\"TR-X\"}]}");
		org.json.JSONObject s = YoldaFuel.slim(tr);
		org.junit.Assert.assertFalse(s.has("sources"));
		YoldaFuel.Prices p = YoldaFuel.parse("{\"data\":{\"TR\":" + s + "}}");
		assertEquals(46.94, p.of(1, "lpg"), 1e-9);
		assertEquals(91.1, p.of(1, "diesel"), 1e-9);
		assertTrue(Double.isNaN(p.of(6, "lpg")) && Double.isNaN(p.of(0, "lpg")) && Double.isNaN(p.of(934, "lpg")));
		assertEquals(46.57, p.of("lpg"), 1e-9);
	}

	@Test
	public void maliyet() {
		assertEquals(497.62, YoldaFuel.cost(100_000, 7, 71.0886), 0.01);
		assertEquals(248.81, YoldaFuel.cost(50_000, 7, 71.0886), 0.01);
		assertTrue(Double.isNaN(YoldaFuel.cost(0, 7, 71)));
		assertEquals("498 ₺", YoldaFuel.trip(100_000, 7, 71.0886));
		assertEquals("2.239 ₺", YoldaFuel.trip(450_000, 7, 71.0886));
		assertEquals("", YoldaFuel.trip(100_000, 7, Double.NaN));
		assertEquals("—", YoldaFuel.money(Double.NaN));
		assertEquals("▲ 1,20", YoldaFuel.change(1.2));
	}
}
