package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

/** Durakların en kısa sırası: tek yönlü süreler, küçük kazanç, eksik yol, iki servisin yanıtı. */
public class YoldaStopOrderTest {
	private static List<YoldaRoute.Stop> stops(String... names) {
		List<YoldaRoute.Stop> l = new ArrayList<>();
		for (String s : names) l.add(new YoldaRoute.Stop(s, 0, 0, 0));
		return l;
	}

	/** Düz bir yolda duran yerler: süre, aradaki uzaklık kadar dakika. */
	private static YoldaFar.Leg[][] line(int... at) {
		YoldaFar.Leg[][] t = new YoldaFar.Leg[at.length][at.length];
		for (int i = 0; i < at.length; i++) for (int k = 0; k < at.length; k++) t[i][k] = new YoldaFar.Leg(Math.abs(at[i] - at[k]) * 1000, Math.abs(at[i] - at[k]) * 60);
		return t;
	}

	private static String names(YoldaStopOrder.Found f) {
		StringBuilder b = new StringBuilder();
		for (YoldaRoute.Stop s : f.stops()) b.append(s.name());
		return b.toString();
	}

	@Test
	public void enKisaSira() {
		YoldaStopOrder.Found f = YoldaStopOrder.arrange(line(0, 30, 10, 20, 40), stops("C", "A", "B")); // 30+20+10+20 = 80 dk yerine 40
		assertEquals("ABC", names(f));
		assertEquals(40 * 60, f.gain());
		assertEquals("Duraklar en kısa sıraya dizildi · 40 dk kazandın", YoldaStopOrder.say(f));
		f = YoldaStopOrder.arrange(line(0, 50, 40, 30, 20, 10, 60), stops("E", "D", "C", "B", "A")); // en çok durak
		assertEquals("ABCDE", names(f));
	}

	@Test
	public void azKazancIcinDegismez() {
		YoldaFar.Leg[][] t = line(0, 20, 20, 40);
		t[0][2] = new YoldaFar.Leg(19_900, 20 * 60 - 40);
		YoldaStopOrder.Found f = YoldaStopOrder.arrange(t, stops("A", "B"));
		assertEquals("AB", names(f));
		assertEquals(0, f.gain());
		assertEquals("Duraklar zaten en kısa sırada", YoldaStopOrder.say(f));
	}

	@Test
	public void tekYonluSureler() { // B'den A'ya dönüş uzun: sıra yönüne göre seçilir
		YoldaFar.Leg[][] t = line(0, 10, 10, 20);
		t[1][2] = new YoldaFar.Leg(0, 1800);
		t[2][1] = new YoldaFar.Leg(0, 60);
		assertEquals("BA", names(YoldaStopOrder.arrange(t, stops("A", "B"))));
	}

	@Test
	public void eksikYol() {
		YoldaFar.Leg[][] t = line(0, 10, 20, 30);
		t[1][2] = null;
		assertEquals("bilinen tek sıra", "BA", names(YoldaStopOrder.arrange(t, stops("A", "B"))));
		t[2][1] = null;
		assertNull(YoldaStopOrder.arrange(t, stops("A", "B")));
		assertTrue(YoldaStopOrder.say(null).startsWith("Sıra bulunamadı"));
	}

	@Test
	public void servisler() throws Exception {
		YoldaFar.Leg[][] v = YoldaStopOrder.parseValhalla("{\"sources_to_targets\":[[{\"from_index\":0,\"to_index\":0,\"time\":0,\"distance\":0},{\"from_index\":0,\"to_index\":1,\"time\":120,\"distance\":1.5}],"
				+ "[{\"from_index\":1,\"to_index\":0,\"time\":180,\"distance\":2.25},{\"from_index\":1,\"to_index\":1,\"time\":null,\"distance\":null}]]}", 2);
		assertEquals(new YoldaFar.Leg(1500, 120), v[0][1]);
		assertEquals(new YoldaFar.Leg(2250, 180), v[1][0]);
		assertNull(v[1][1]);
		YoldaFar.Leg[][] o = YoldaStopOrder.parseOsrm("{\"distances\":[[0,1500],[2250.4,0]],\"durations\":[[0,119.6],[180,0]]}", 2);
		assertEquals(new YoldaFar.Leg(1500, 120), o[0][1]);
		assertEquals(new YoldaFar.Leg(2250, 180), o[1][0]);
		List<double[]> p = List.of(new double[]{38.4305, 27.142}, new double[]{38.4622, 27.2166});
		assertEquals("https://router.project-osrm.org/table/v1/driving/27.14200,38.43050;27.21660,38.46220?annotations=distance,duration", YoldaStopOrder.osrmUrl(p));
		assertTrue(java.net.URLDecoder.decode(YoldaStopOrder.valhallaUrl(p, 90, YoldaRoute.Avoid.NONE), "UTF-8").contains("\"heading\":90"));
	}
}
