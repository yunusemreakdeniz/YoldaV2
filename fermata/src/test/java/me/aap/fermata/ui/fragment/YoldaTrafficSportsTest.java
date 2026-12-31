package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.List;

/** Trafik (OSRM süresi) ve spor (TheSportsDB) ayrıştırma; sesli komutlar. */
public class YoldaTrafficSportsTest {
	@Test
	public void osrm() throws Exception {
		YoldaTraffic.Eta e = YoldaTraffic.parseOsrm("{\"code\":\"Ok\",\"routes\":[{\"duration\":1520.4,\"distance\":18250.0}]}");
		assertEquals(25, e.minutes());
		assertEquals("25 dk · 18 km", YoldaTraffic.text(e));
		assertEquals("1 sa 10 dk · 9,5 km", YoldaTraffic.text(new YoldaTraffic.Eta(70, 9.5)));
		assertNull(YoldaTraffic.parseOsrm("{\"code\":\"NoRoute\"}"));
	}

	@Test
	public void spor() throws Exception {
		String js = "{\"events\":[{\"strHomeTeam\":\"Galatasaray\",\"strAwayTeam\":\"Fenerbahçe\",\"intHomeScore\":\"2\",\"intAwayScore\":\"1\","
				+ "\"dateEvent\":\"2026-11-16\",\"strTime\":\"19:00:00\"},{\"strHomeTeam\":\"Beşiktaş\",\"strAwayTeam\":\"Trabzonspor\","
				+ "\"intHomeScore\":null,\"intAwayScore\":null,\"dateEvent\":\"2026-11-22\",\"strTime\":\"20:00:00\"}]}";
		List<YoldaSports.Match> l = YoldaSports.parse(js);
		assertEquals("Galatasaray 2-1 Fenerbahçe", l.get(0).line());
		assertEquals("Beşiktaş - Trabzonspor · 22 Kas 20:00", l.get(1).line());
		assertTrue(l.get(0).has("fenerbahce"));
		assertTrue(!l.get(1).has("galatasaray"));
	}

	/** TheSportsDB saati UTC verir (gerçek yanıt, 1 Oca 2027): maç 3 saat erken yazıyordu. Gece yarısını aşan maç ertesi güne geçer. */
	@Test
	public void macSaatiTurkiye() throws Exception {
		String js = "{\"events\":[{\"strTimestamp\":\"2027-01-15T17:00:00\",\"strHomeTeam\":\"Gaziantep\",\"strAwayTeam\":\"Galatasaray\",\"intHomeScore\":null,"
				+ "\"intAwayScore\":null,\"dateEvent\":\"2027-01-15\",\"strTime\":\"17:00:00\"},{\"strTimestamp\":\"2027-01-31T22:30:00\",\"strHomeTeam\":\"A\","
				+ "\"strAwayTeam\":\"B\",\"dateEvent\":\"2027-01-31\",\"strTime\":\"22:30:00\"}]}";
		List<YoldaSports.Match> l = YoldaSports.parse(js);
		assertEquals("Gaziantep - Galatasaray · 15 Oca 20:00", l.get(0).line());
		assertEquals("2027-02-01", l.get(1).date());
		assertEquals("01:30", l.get(1).time());
	}

	/** Kartta son maçın altında sıradaki maç durur; fikstürün tamamı gelince bir önceki sonuca dönmesin. */
	@Test
	@SuppressWarnings("unchecked")
	public void kartinAltSatiri() {
		YoldaSports.Match p1 = new YoldaSports.Match("A", "B", 1, 0, "2026-12-20", ""), p2 = new YoldaSports.Match("C", "D", 2, 2, "2026-12-19", ""),
				n1 = new YoldaSports.Match("Istanbul Basaksehir", "B", -1, -1, "2027-01-15", "20:00"), n2 = new YoldaSports.Match("D", "A", -1, -1, "2027-01-16", "20:00");
		List<YoldaSports.Match> no = java.util.Collections.emptyList();
		assertEquals(n1, YoldaSports.second(new List[]{java.util.Arrays.asList(p1, p2), java.util.Arrays.asList(n1, n2)}));
		assertEquals(p2, YoldaSports.second(new List[]{java.util.Arrays.asList(p1, p2), no}));
		assertEquals(n2, YoldaSports.second(new List[]{no, java.util.Arrays.asList(n1, n2)}));
		assertEquals(null, YoldaSports.second(new List[]{no, no}));
		assertTrue(new YoldaSports.Match("Başakşehir", "B", -1, -1, "", "").has("Istanbul Basaksehir"));
	}

	@Test
	public void sporAylariVeAdlar() throws Exception {
		assertEquals(java.util.Arrays.asList("202612", "202701", "202702"), YoldaSports.months(java.time.LocalDate.of(2027, 1, 1)));
		assertEquals(java.util.Arrays.asList("202703", "202704"), YoldaSports.months(java.time.LocalDate.of(2027, 3, 25)));
		assertEquals("Gençlerbirliği", YoldaSports.turkish("Genclerbirligi"));
		assertEquals("Başakşehir", YoldaSports.turkish("Istanbul Basaksehir"));
		assertEquals("İstanbulspor", YoldaSports.turkish("Istanbulspor"));
		assertEquals("Konyaspor", YoldaSports.turkish("Konyaspor"));
		String off = "{\"events\":[{\"id\":\"9\",\"date\":\"2026-12-12T16:00Z\",\"status\":{\"type\":{\"state\":\"post\",\"name\":\"STATUS_POSTPONED\"}},\"competitions\":[]}]}";
		String[] r = YoldaSports.espnToEvents(java.util.Arrays.asList(off), java.time.ZoneId.of("Europe/Istanbul"));
		assertTrue(YoldaSports.parse(r[0]).isEmpty() && YoldaSports.parse(r[1]).isEmpty());
	}

	@Test
	public void sesliKomut() {
		assertEquals("home", YoldaIntents.parse("eve kaç dakika").arg());
		assertEquals("work", YoldaIntents.parse("işe ne kadar sürer").arg());
		assertEquals(YoldaIntents.Kind.SPORTS, YoldaIntents.parse("maç sonuçları").kind());
		assertEquals("galatasaray", YoldaIntents.parse("galatasaray maçı ne zaman").arg());
	}

	@Test
	public void sporEspnYedek() throws Exception {
		String d1 = "{\"events\":[{\"id\":\"1\",\"date\":\"2026-12-12T16:00Z\",\"status\":{\"type\":{\"state\":\"post\"}},"
				+ "\"competitions\":[{\"competitors\":[{\"homeAway\":\"home\",\"score\":\"0\",\"team\":{\"shortDisplayName\":\"Eyupspor\"}},"
				+ "{\"homeAway\":\"away\",\"score\":\"4\",\"team\":{\"shortDisplayName\":\"Galatasaray\"}}]}]}]}";
		String d2 = "{\"events\":[{\"id\":\"2\",\"date\":\"2026-12-14T17:00:00Z\",\"status\":{\"type\":{\"state\":\"in\"}},"
				+ "\"competitions\":[{\"competitors\":[{\"homeAway\":\"away\",\"score\":\"1\",\"team\":{\"displayName\":\"Trabzonspor\"}},"
				+ "{\"homeAway\":\"home\",\"score\":\"0\",\"team\":{\"shortDisplayName\":\"Besiktas\"}}]}]}]}";
		String[] r = YoldaSports.espnToEvents(java.util.Arrays.asList(d1, d2, d1, "{}"), java.time.ZoneId.of("Europe/Istanbul"));
		List<YoldaSports.Match> past = YoldaSports.parse(r[0]), next = YoldaSports.parse(r[1]);
		assertEquals(1, past.size()); // aynı maç iki günde gelse de bir kez
		assertEquals("Eyüpspor 0-4 Galatasaray", past.get(0).line());
		assertEquals("2026-12-12", past.get(0).date());
		assertEquals("19:00", past.get(0).time()); // UTC 16:00 → İstanbul 19:00
		assertEquals(1, next.size());
		assertTrue(!next.get(0).played()); // süren maçın skoru yazılmaz
		assertEquals("Beşiktaş - Trabzonspor · 14 Ara 20:00", next.get(0).line());
	}
}
