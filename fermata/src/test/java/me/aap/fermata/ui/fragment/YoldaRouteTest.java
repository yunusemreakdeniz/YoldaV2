package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.List;

/** Kendi yol tarifimiz: rota ayrıştırma, yola oturtma, dönüş cümleleri, yoldaki radarlar. */
public class YoldaRouteTest {
	/** 1 km doğuya, sonra 1 km kuzeye (41° enlem). */
	private static final String OSRM = "{\"code\":\"Ok\",\"routes\":[{\"distance\":2000,\"duration\":180,\"geometry\":{\"coordinates\":"
			+ "[[29.0,41.0],[29.0119,41.0],[29.0119,41.009]]},\"legs\":[{\"steps\":["
			+ "{\"distance\":400,\"name\":\"Birinci Sokak\",\"maneuver\":{\"type\":\"depart\"}},"
			+ "{\"distance\":600,\"name\":\"Yeni Ad\",\"maneuver\":{\"type\":\"new name\",\"modifier\":\"straight\"}},"
			+ "{\"distance\":1000,\"name\":\"\",\"ref\":\"D100\",\"maneuver\":{\"type\":\"turn\",\"modifier\":\"left\"}},"
			+ "{\"distance\":0,\"name\":\"\",\"maneuver\":{\"type\":\"arrive\"}}]}]}]}";

	private static YoldaRoute.Plan plan() throws Exception {
		return YoldaRoute.parseOsrm(OSRM, "Ev").get(0);
	}

	@Test
	public void osrm() throws Exception {
		YoldaRoute.Plan p = plan();
		assertEquals(3, p.size());
		assertEquals(2000, p.meters(), 15);
		assertEquals(180, p.seconds());
		assertFalse(p.live());
		assertEquals("yalnız gerçek dönüş ve varış", 2, p.steps().size());
		YoldaRoute.Step s = p.steps().get(0);
		assertEquals(-90, s.angle());
		assertEquals("yol numarası ad yerine geçer", "D100", s.road());
		assertEquals(1000, s.at(), 15);
		assertTrue(p.steps().get(1).arrive());
		assertTrue(YoldaRoute.parseOsrm("{\"code\":\"NoRoute\"}", "Ev").isEmpty());
	}

	@Test
	public void donelKavsak() throws Exception {
		String js = OSRM.replace("{\"type\":\"turn\",\"modifier\":\"left\"}", "{\"type\":\"roundabout\",\"modifier\":\"straight\",\"exit\":3}");
		YoldaRoute.Step s = YoldaRoute.parseOsrm(js, "Ev").get(0).steps().get(0);
		assertEquals("Dönel kavşakta 3. çıkıştan çık", YoldaRoute.verb(s));
	}

	@Test
	public void tomTom() throws Exception {
		String js = "{\"routes\":[{\"summary\":{\"lengthInMeters\":2000,\"travelTimeInSeconds\":300,\"trafficDelayInSeconds\":120},"
				+ "\"legs\":[{\"points\":[{\"latitude\":41.0,\"longitude\":29.0},{\"latitude\":41.0,\"longitude\":29.0119},{\"latitude\":41.009,\"longitude\":29.0119}]}],"
				+ "\"sections\":[{\"sectionType\":\"TRAFFIC\",\"startPointIndex\":1,\"endPointIndex\":2,\"magnitudeOfDelay\":3},"
				+ "{\"sectionType\":\"TRAVEL_MODE\",\"startPointIndex\":0,\"endPointIndex\":2}],"
				+ "\"guidance\":{\"instructions\":[{\"routeOffsetInMeters\":0,\"maneuver\":\"DEPART\"},{\"routeOffsetInMeters\":1000,\"maneuver\":\"TURN_LEFT\",\"street\":\"Bağdat Caddesi\"},"
				+ "{\"routeOffsetInMeters\":2000,\"maneuver\":\"ARRIVE\"}]}}]}";
		YoldaRoute.Plan p = YoldaRoute.parseTomTom(js, "İş").get(0);
		assertTrue(p.live());
		assertEquals(120, p.delay());
		assertEquals(2, p.steps().size());
		assertEquals("Bağdat Caddesi", p.steps().get(0).road());
		assertEquals(1, p.jams().size());
		assertEquals(2, p.jams().get(0).level());
		assertEquals(1000, p.jams().get(0).from(), 15);
	}

	@Test
	public void cumleler() throws Exception {
		YoldaRoute.Step s = plan().steps().get(0), v = plan().steps().get(1);
		assertEquals("300 metre sonra sola dön, D100", YoldaRoute.say(s, 300));
		assertEquals("Sola dön, D100", YoldaRoute.say(s, 0));
		assertEquals("2 kilometre sonra sola dön, D100", YoldaRoute.say(s, 2000));
		assertEquals("200 metre sonra hedefindesin", YoldaRoute.say(v, 200));
		assertEquals("Hedefine vardın", YoldaRoute.say(v, 0));
		assertEquals("850 m", YoldaRoute.dist(848));
		assertEquals("35 m", YoldaRoute.dist(33));
		assertEquals("2,4 km", YoldaRoute.dist(2400));
		assertEquals("18 km", YoldaRoute.dist(18200));
		assertEquals("1 sa 10 dk", YoldaRoute.time(4200));
		assertEquals("1 dk", YoldaRoute.time(5));
	}

	@Test
	public void yolaOturur() throws Exception {
		YoldaRoute.Plan p = plan();
		YoldaRoute.Snap s = YoldaRoute.snap(p, 41.0001, 29.00595, -1);
		assertEquals(11, s.off(), 2);
		assertEquals(500, s.at(), 10);
		assertEquals(90, s.bearing(), 1);
		assertTrue("yoldan uzak", YoldaRoute.snap(p, 41.005, 29.0, 100).off() > 400);
		double[] a = YoldaRoute.at(p, 1500);
		assertEquals(41.0045, a[0], .0002);
		assertEquals(29.0119, a[1], .0002);
		assertEquals(0, a[2], 1);
		assertEquals("dönüşe gelmeden", -90, YoldaRoute.next(p, 0).angle());
		assertTrue("dönüşten sonra varış", YoldaRoute.next(p, 1100).arrive());
		assertNull(YoldaRoute.next(p, 5000));
	}

	/** Gidiş dönüş aynı yoldan geçen rotada konum, gelinen yere en yakın parçaya oturur; ileri / geri sıçramaz. */
	@Test
	public void ayniYoldanDonuste() throws Exception {
		String js = "{\"code\":\"Ok\",\"routes\":[{\"distance\":4000,\"duration\":180,\"geometry\":{\"coordinates\":[[29.0,41.0],[29.0238,41.0],[29.0,41.0]]},\"legs\":[]}]}";
		YoldaRoute.Plan p = YoldaRoute.parseOsrm(js, "Ev").get(0);
		assertEquals(3000, YoldaRoute.snap(p, 41.0, 29.0119, 2900).at(), 40);
		assertEquals(1000, YoldaRoute.snap(p, 41.0, 29.0119, 900).at(), 40);
	}

	@Test
	public void yoldakiRadarlar() throws Exception {
		List<YoldaRoute.Cam> l = YoldaRoute.along(plan(), List.of(
				new YoldaRadarCore.Cam(1, 41.005, 29.0119, 70, -1, 'r'), // ikinci sokakta
				new YoldaRadarCore.Cam(2, 41.0, 29.006, 50, 90, 'r'), // gidiş yönünde
				new YoldaRadarCore.Cam(3, 41.0, 29.009, 50, 270, 'r'), // karşı yönü ölçer
				new YoldaRadarCore.Cam(4, 41.004, 29.003, 50, -1, 'r'), // yolda değil
				new YoldaRadarCore.Cam(5, 41.0051, 29.0119, 70, -1, 'r'))); // aynı yerde ikinci kayıt
		assertEquals(2, l.size());
		assertEquals(2, l.get(0).cam().id());
		assertEquals(1, l.get(1).cam().id());
	}

	@Test
	public void soylemeKademeleri() {
		assertEquals(0, YoldaGuide.level(800, 10));
		assertEquals(1, YoldaGuide.level(450, 10));
		assertEquals(2, YoldaGuide.level(150, 10));
		assertEquals(3, YoldaGuide.level(30, 10));
		assertEquals("otoyolda 2 km kala", 1, YoldaGuide.level(1900, 30));
		assertEquals(300, YoldaGuide.round(312));
		assertEquals(50, YoldaGuide.round(12));
	}

	@Test
	public void yakindakiYerler() throws Exception {
		String js = "{\"elements\":[{\"lat\":41.01,\"lon\":29.0,\"tags\":{\"amenity\":\"fuel\",\"brand\":\"Opet\",\"opening_hours\":\"24/7\"}},"
				+ "{\"center\":{\"lat\":41.001,\"lon\":29.0},\"tags\":{\"name\":\"Kıyı Petrol\",\"brand\":\"Shell\"}},{\"lat\":41.02,\"lon\":29.0},{\"type\":\"way\"}]}";
		List<YoldaNearby.Spot> l = YoldaNearby.parseAmenity(js, 41, 29, "Benzin", 10);
		assertEquals(3, l.size());
		assertEquals("Kıyı Petrol", l.get(0).name());
		assertEquals("Shell", l.get(0).info());
		assertEquals("Opet", l.get(1).name());
		assertEquals("24 saat açık", l.get(1).info());
		assertEquals("Benzin", l.get(2).name());
	}
}
