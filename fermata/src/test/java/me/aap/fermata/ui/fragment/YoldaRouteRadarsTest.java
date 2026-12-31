package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.json.JSONObject;
import org.junit.Test;

/**
 * İçişleri Bakanlığı rota yanıtının ayrıştırılması. Örnek, bakanlık sayfasının kodunun okuduğu alanlarla kurulmuştur
 * (Radars: x, y, activity, owner; SpeedTunnels: activity, startLatY / startLonX, endLatY / endLonX).
 */
public class YoldaRouteRadarsTest {
	private static final String SAMPLE = "{\"success\":true,\"data\":{\"FromDistrict\":\"Kadıköy\",\"ToDistrict\":\"Çankaya\","
			+ "\"RadarCount\":3,\"ControlPointCount\":4,\"CorridorCount\":1,"
			+ "\"Coordinates\":[{\"x\":29.03,\"y\":40.99},{\"x\":32.85,\"y\":39.92}],"
			+ "\"Radars\":[{\"x\":29.5,\"y\":40.8,\"activity\":3,\"owner\":2},"
			+ "{\"x\":30.1,\"y\":40.7,\"activity\":3,\"owner\":1},"     // başka birimin: sayfada gösterilmiyor
			+ "{\"x\":31.0,\"y\":40.5,\"activity\":1,\"owner\":2},"     // etkin değil
			+ "{\"x\":32.0,\"y\":40.1,\"activity\":3,\"owner\":2}],"
			+ "\"SpeedTunnels\":[{\"name\":\"Bolu Dağı\",\"activity\":3,\"startLatY\":40.75,\"startLonX\":31.4,"
			+ "\"endLatY\":40.72,\"endLonX\":31.55,\"coordinates\":[]},"
			+ "{\"name\":\"Kapalı\",\"activity\":0,\"startLatY\":40.6,\"startLonX\":31.9,\"endLatY\":40.55,\"endLonX\":32.0}]}}";

	@Test
	public void rotaYaniti() throws Exception {
		YoldaRouteRadars.Route r = YoldaRouteRadars.parse(new JSONObject(SAMPLE));
		assertEquals("Kadıköy", r.from());
		assertEquals("Çankaya", r.to());
		long radars = r.cams().stream().filter(c -> c.kind() == 'r').count();
		long corr = r.cams().stream().filter(c -> c.kind() == 'a').count();
		assertEquals("yalnız etkin ve emniyetin radarları", 2, radars);
		assertEquals("etkin koridorun başı ve sonu", 2, corr);
		YoldaRadarCore.Cam first = r.cams().get(0);
		assertEquals(40.8, first.lat(), 1e-9);
		assertEquals(29.5, first.lon(), 1e-9);
		assertTrue("OSM kimlikleriyle çakışmasın", first.id() < 0);
	}

	/** Günlükteki tanı: sunucunun sayısı ve süzgecin elediği radarlar görünsün ("0 radar" nedeni okunabilsin). */
	@Test
	public void taniSatiri() throws Exception {
		YoldaRouteRadars.parse(new JSONObject(SAMPLE));
		String s = YoldaRouteRadars.lastParse;
		assertEquals("sunucu 3 radar, 1 koridor · listede 4 · etkinlik 1:1 3:3 · birim 1:1 2:3", s);
		YoldaRouteRadars.parse(new JSONObject("{\"success\":true,\"data\":{\"RadarCount\":0,\"FromDistrict\":\"A\"}}"));
		assertTrue("liste yoksa alan adları yazılmalı: " + YoldaRouteRadars.lastParse,
				YoldaRouteRadars.lastParse.startsWith("sunucu 0 radar, -1 koridor · listede 0 · alanlar ")
						&& YoldaRouteRadars.lastParse.contains("FromDistrict"));
	}

	@Test
	public void hataYaniti() throws Exception {
		try {
			YoldaRouteRadars.parse(new JSONObject("{\"success\":false,\"message\":\"Veri alınamadı\"}"));
			fail();
		} catch (IllegalStateException ex) {
			assertEquals("Veri alınamadı", ex.getMessage());
		}
	}

	@Test
	public void kaynakDegisinceSoylenir() {
		YoldaRouteRadars.Source O = YoldaRouteRadars.Source.OSM, B = YoldaRouteRadars.Source.OFFICIAL;
		assertEquals("Radar kaynağı İçişleri Bakanlığı. Rotada 12 radar ve 2 ortalama hız koridoru var",
				YoldaRouteRadars.announceText(O, B, 12, 2, null));
		assertEquals("Radar kaynağı İçişleri Bakanlığı. Rotada 3 radar var", YoldaRouteRadars.announceText(O, B, 3, 0, null));
		assertEquals("Radar kaynağı İçişleri Bakanlığı. Rotada 1 ortalama hız koridoru var", YoldaRouteRadars.announceText(O, B, 0, 1, null));
		String none = YoldaRouteRadars.announceText(O, B, 0, 0, null); // "Rotada 0 radar var" haritadaki radarla çelişiyordu
		assertTrue(none, none.contains("radar yok") && none.contains("uyarmaya devam"));
		assertEquals("Hedefe varıldı. Radar kaynağı OpenStreetMap",
				YoldaRouteRadars.announceText(B, O, 0, 0, "Hedefe varıldı; OpenStreetMap radarları kullanılıyor"));
		assertEquals("Radar kaynağı OpenStreetMap'e döndü", YoldaRouteRadars.announceText(B, O, 0, 0, null));
		assertNull("kaynak değişmediyse söylenmez", YoldaRouteRadars.announceText(O, O, 0, 0, null));
	}

	@Test
	public void yardimcilar() {
		assertEquals(41.01, YoldaRouteRadars.parseLatLon("41.010000,28.980000")[0], 1e-9);
		assertNull(YoldaRouteRadars.parseLatLon("Taksim"));
		assertEquals("istanbul", YoldaRouteRadars.fold("İstanbul"));
		assertEquals("canakkale", YoldaRouteRadars.fold("Çanakkale"));
		assertEquals(YoldaRouteRadars.id('r', 40.8, 29.5), YoldaRouteRadars.id('r', 40.8, 29.5));
		assertNotEquals(YoldaRouteRadars.id('r', 40.8, 29.5), YoldaRouteRadars.id('r', 40.8, 29.6));
	}

	/** İl adı eşleşmese (ör. "Istanbul Province") ya da hiç gelmese de il bulunur. */
	@Test
	public void ilBulunur() throws Exception {
		org.json.JSONArray c = new org.json.JSONArray("[{\"Id\":34,\"Name\":\"İSTANBUL\"},{\"Id\":41,\"Name\":\"KOCAELİ\"},"
				+ "{\"Id\":6,\"Name\":\"ANKARA\"}]");
		assertEquals(java.util.List.of(34), YoldaRouteRadars.citiesFor(c, "Istanbul Province", 41.0, 29.0));
		assertEquals(java.util.List.of(34), YoldaRouteRadars.citiesFor(c, "İstanbul", 41.0, 29.0));
		// adres servisi yok: il merkezine uzaklıktan en yakın üç il (Gebze: Yalova, Kocaeli, İstanbul)
		java.util.List<Integer> g = YoldaRouteRadars.citiesFor(c, null, 40.80, 29.43);
		assertTrue(g.toString(), g.contains(41) && g.contains(34));
		assertEquals(java.util.List.of(6), YoldaRouteRadars.citiesFor(c, "Bilinmeyen", 39.9, 32.8).subList(0, 1));
	}
}
