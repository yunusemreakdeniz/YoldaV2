package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.List;
import java.util.Map;

/** Yolla uzaklık: iki servisin yanıtı, listenin sırası ve yazısı. */
public class YoldaFarTest {
	@Test
	public void valhallaYaniti() throws Exception {
		YoldaFar.Leg[] l = YoldaFar.parseValhalla("{\"sources_to_targets\":[[{\"from_index\":0,\"to_index\":1,\"time\":1663,\"distance\":9.077},"
				+ "{\"from_index\":0,\"to_index\":0,\"time\":1163,\"distance\":8.445},{\"from_index\":0,\"to_index\":2,\"time\":null,\"distance\":null}]]}", 3);
		assertEquals(new YoldaFar.Leg(8445, 1163), l[0]);
		assertEquals(new YoldaFar.Leg(9077, 1663), l[1]);
		assertNull("yolu bulunamayan", l[2]);
	}

	@Test
	public void osrmYaniti() throws Exception {
		YoldaFar.Leg[] l = YoldaFar.parseOsrm("{\"code\":\"Ok\",\"distances\":[[0,8447.8,null]],\"durations\":[[0,700.4,null]]}", 2);
		assertEquals(new YoldaFar.Leg(8448, 700), l[0]);
		assertNull(l[1]);
	}

	@Test
	public void istekler() throws Exception {
		List<double[]> to = List.of(new double[]{38.4622, 27.2166}, new double[]{38.3895, 27.0801});
		assertEquals("https://router.project-osrm.org/table/v1/driving/27.14200,38.43050;27.21660,38.46220;27.08010,38.38950?sources=0&annotations=distance,duration",
				YoldaFar.osrmUrl(38.4305, 27.142, to));
		String v = java.net.URLDecoder.decode(YoldaFar.valhallaUrl(38.4305, 27.142, 271.4, YoldaRoute.Avoid.NONE, to), "UTF-8");
		assertTrue(v, v.contains("\"heading\":271") && v.contains("\"sources\"") && v.contains("27.2166"));
		assertTrue("yön bilinmiyorsa yazılmaz", !YoldaFar.valhallaUrl(38.4305, 27.142, -1, YoldaRoute.Avoid.NONE, to).contains("heading"));
		assertTrue("kapatılan yollar listede de kapalı", java.net.URLDecoder.decode(YoldaFar.valhallaUrl(38.4305, 27.142, -1,
				new YoldaRoute.Avoid(true, true, false), to), "UTF-8").contains("\"exclude_highways\":true"));
	}

	@Test
	public void listeYollaSiralanir() {
		List<YoldaNearby.Spot> air = List.of(new YoldaNearby.Spot("Karşı yaka", 38.1, 27.1, 1581, "24 saat açık"),
				new YoldaNearby.Spot("Yol üstü", 38.2, 27.2, 1900, ""), new YoldaNearby.Spot("Bilinmeyen", 38.3, 27.3, 2000, ""));
		List<YoldaNearby.Spot> l = YoldaFar.apply(air, new YoldaFar.Leg[]{new YoldaFar.Leg(6274, 610), new YoldaFar.Leg(2300, 250), null});
		assertEquals(List.of("Yol üstü", "Bilinmeyen", "Karşı yaka"), List.of(l.get(0).name(), l.get(1).name(), l.get(2).name()));
		assertEquals(2300, l.get(0).meters());
		assertEquals("4 dk", YoldaFar.how(l.get(0)));
		assertEquals("kuş uçuşu", YoldaFar.how(l.get(1)));
		assertEquals("24 saat açık", l.get(2).info());
		List<YoldaNearby.Spot> none = YoldaFar.apply(air, new YoldaFar.Leg[3]);
		assertEquals("servis yoksa kuş uçuşu sırası", air, none);
	}

	@Test
	public void eczaneYollaSiralanir() {
		YoldaPharmacy.Pharmacy a = new YoldaPharmacy.Pharmacy("A", "", "", "", "", 38.44, 27.142, null),
				b = new YoldaPharmacy.Pharmacy("B", "", "", "", "", 38.445, 27.142, null),
				c = new YoldaPharmacy.Pharmacy("C", "", "", "", "", Double.NaN, Double.NaN, null);
		double[] me = {38.4305, 27.142};
		assertEquals("A", YoldaPharmacy.sortByRoad(List.of(c, b, a), me, Map.of()).get(0).name());
		List<YoldaPharmacy.Pharmacy> l = YoldaPharmacy.sortByRoad(List.of(c, b, a), me, Map.of(YoldaPharmacy.legKey(a), new YoldaFar.Leg(6000, 600)));
		assertEquals("yolu uzun olan arkaya", "B", l.get(0).name());
		assertEquals("konumsuz sonda", "C", l.get(2).name());
	}

	@Test
	public void yeniKonumEskisiniGecer() {
		assertTrue("sabahki yer akşam kullanılmaz", YoldaGuide.newer(9 * 3_600_000L, 3_600_000L));
		assertTrue("aynı anda gelen iki kaynak", !YoldaGuide.newer(10_000, 9_000));
	}

	@Test
	public void kartYuzu() {
		assertEquals("yaklaştıkça yolla uzaklık da azalır", 3000, YoldaFar.scaled(6000, 2000, 1000));
		assertEquals("yol kuş uçuşundan kısa olamaz", 1000, YoldaFar.scaled(1500, 2000, 1000));
		assertEquals(-1, YoldaFar.scaled(0, 2000, 1000));
		assertEquals("1 dk", YoldaFar.minutes(20));
	}
}
