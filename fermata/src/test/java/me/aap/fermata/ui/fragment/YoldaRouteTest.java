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
	public void adimSatiri() {
		assertEquals(List.of("Sağa dön", "350 m sonra · Çınar Caddesi"), List.of(YoldaRoute.line(new YoldaRoute.Step(1350, 90, 0, "Çınar Caddesi", false), 1000)));
		assertEquals(List.of("Hafif sağa", "2,4 km sonra · çıkış K-9 · Ankara"),
				List.of(YoldaRoute.line(new YoldaRoute.Step(2400, 45, 0, "Ankara", false, "K-9", List.of()), 0)));
		assertEquals(List.of("Hedef", "100 m sonra"), List.of(YoldaRoute.line(new YoldaRoute.Step(1100, 0, 0, "Ev", true), 1000)));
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

	private static YoldaRadarCore.Road road(long id, int limit, boolean guess, double... pts) {
		return new YoldaRadarCore.Road(id, "primary", limit, guess, false, pts);
	}

	/** Sınırın düştüğü yer: 500. metrede 90'dan 50'ye; kesişen yol, tahmin ve uyuşmayan veri levha çıkarmaz. */
	@Test
	public void sinirNeredeDusuyor() throws Exception {
		YoldaRoute.Plan p = plan();
		YoldaRadarCore.Road a = road(1, 90, false, 41, 29, 41, 29.00595), cross = road(2, 30, false, 40.998, 29.003, 41.002, 29.003);
		List<YoldaRadarCore.Road> l = List.of(a, cross, road(3, 50, false, 41, 29.00595, 41, 29.0119));
		YoldaLimits.Drop d = YoldaLimits.find(p, 0, l, 90);
		assertEquals(50, d.limit());
		assertEquals(500, d.at(), 30);
		assertNull("şu anki sınır yola uymuyor", YoldaLimits.find(p, 0, l, 82));
		assertNull("geçildi", YoldaLimits.find(p, 600, l, 50));
		assertNull("tahmin", YoldaLimits.find(p, 0, List.of(a, road(3, 50, true, 41, 29.00595, 41, 29.0119)), 90));
		assertNull("önce artıyor", YoldaLimits.find(p, 0, List.of(a, road(3, 110, false, 41, 29.00595, 41, 29.0119)), 90));
		assertNull("sınır bilinmiyor", YoldaLimits.find(p, 0, l, 0));
		YoldaLimits.Drop turn = YoldaLimits.find(p, 0, List.of(road(1, 90, false, 41, 29, 41, 29.0119), road(4, 50, false, 41, 29.0119, 41.009, 29.0119)), 90);
		assertEquals("dönülen yolun sınırı", 1000, turn.at(), 40);
	}

	@Test
	public void sinirIstegi() throws Exception {
		YoldaRoute.Plan p = plan();
		double[] k = YoldaLimits.ahead(p, 0);
		assertTrue(YoldaLimits.covered(p, 0, k));
		assertFalse(YoldaLimits.covered(p, 0, new double[0]));
		assertFalse("yolun sonu bilinmiyor", YoldaLimits.covered(p, 900, java.util.Arrays.copyOf(k, 20)));
		String q = YoldaLimits.query(k);
		assertTrue(q, q.contains("way(around:25,41.00000,29.00000,"));
		assertFalse("ondalık virgül olmasın", q.contains("41,00"));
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
				+ "\"sections\":[{\"sectionType\":\"TRAFFIC\",\"startPointIndex\":1,\"endPointIndex\":2,\"magnitudeOfDelay\":3,\"simpleCategory\":\"ROAD_WORK\",\"delayInSeconds\":120},"
				+ "{\"sectionType\":\"TRAVEL_MODE\",\"startPointIndex\":0,\"endPointIndex\":2}],"
				+ "\"guidance\":{\"instructions\":[{\"routeOffsetInMeters\":0,\"maneuver\":\"DEPART\"},{\"routeOffsetInMeters\":1000,\"maneuver\":\"TURN_LEFT\",\"street\":\"Bağdat Caddesi\"},"
				+ "{\"routeOffsetInMeters\":2000,\"maneuver\":\"ARRIVE\"}]}}]}";
		YoldaRoute.Plan p = YoldaRoute.parseTomTom(js, "İş").get(0);
		assertTrue(p.live());
		assertEquals(120, p.delay());
		assertEquals(2, p.steps().size());
		assertEquals("Bağdat Caddesi", p.steps().get(0).road());
		assertEquals(1, p.jams().size());
		assertEquals("ağır gecikme", 3, p.jams().get(0).level());
		assertEquals(1000, p.jams().get(0).from(), 15);
		assertEquals(YoldaRoute.WORK, p.jams().get(0).why());
		YoldaRoute.Slow s = YoldaRoute.slow(p, 0);
		assertEquals(120, s.delay());
		assertTrue(YoldaRoute.slowText(s, 0), YoldaRoute.slowText(s, 0).endsWith(" km sonra yol çalışması, +2 dk"));
	}

	private static YoldaRoute.Plan jammed(YoldaRoute.Jam... j) {
		return new YoldaRoute.Plan("Ev", new double[0], new int[0], 9000, 900, 0, true, java.util.List.of(), java.util.List.of(j), java.util.List.of(), 0, "");
	}

	@Test
	public void ondekiYogunluk() {
		YoldaRoute.Plan p = jammed(new YoldaRoute.Jam(500, 700, 1), new YoldaRoute.Jam(2000, 2600, 1, 60, ""), new YoldaRoute.Jam(2800, 3400, 2, 120, ""));
		YoldaRoute.Slow s = YoldaRoute.slow(p, 0); // önemsiz ilk yavaşlama atlanır, yakın iki bölüm tek yoğunluk
		assertEquals(2000, s.from());
		assertEquals(3400, s.to());
		assertEquals("2,0 km sonra yavaş trafik, +3 dk".replace(",0", ""), YoldaRoute.slowText(s, 0).replace(",0", ""));
		s = YoldaRoute.slow(p, 3100); // içindeyken kalan
		assertEquals(60, s.delay());
		assertEquals("Yavaş trafik, 300 m daha", YoldaRoute.slowText(s, 3100));
		org.junit.Assert.assertNull("geçildi", YoldaRoute.slow(p, 3400));
		org.junit.Assert.assertNull(YoldaRoute.slow(jammed(), 0));
		s = YoldaRoute.slow(p, 800);
		assertTrue(YoldaGuide.warns(s, 800, 900));
		assertTrue("dönüş yakın", !YoldaGuide.warns(s, 800, 200));
		assertTrue("çok uzak", !YoldaGuide.warns(s, -200, 900));
	}

	/** Trafik varışı geciktirince: küçük oynamalar birikir, açılan trafik eritir, uzun yolda pay büyür. */
	@Test
	public void gecikmeHaberi() {
		assertEquals("birkaç saniye oynayınca saat değişmez", 1_000_000, YoldaGuide.steady(1_000_000, 1_044_000));
		assertEquals(1_046_000, YoldaGuide.steady(1_000_000, 1_046_000));
		assertEquals(900_000, YoldaGuide.steady(1_000_000, 900_000));
		int l = YoldaGuide.lateBy(0, 1800, 1980); // 3 dk
		assertEquals(180, l);
		assertTrue(!YoldaGuide.lateWorth(l, 1980));
		l = YoldaGuide.lateBy(l, 1700, 1850); // 2,5 dk daha
		assertTrue(YoldaGuide.lateWorth(l, 1850));
		assertEquals("açılan trafik", 0, YoldaGuide.lateBy(l, 1800, 1200));
		assertTrue("4 saatlik yolda 6 dakika", !YoldaGuide.lateWorth(360, 14_400));
		assertTrue(YoldaGuide.lateWorth(1500, 14_400));
	}

	/** Haritada dokunulan işaretin yazısı. */
	@Test
	public void isaretYazisi() {
		assertEquals("Radar, sınır 50 · 800 m sonra", YoldaRoute.camText(new YoldaRoute.Cam(new YoldaRadarCore.Cam(1, 0, 0, 50, -1, 'r'), 1000), 200));
		assertEquals("Ortalama hız denetimi · 1,7 km sonra", YoldaRoute.camText(new YoldaRoute.Cam(new YoldaRadarCore.Cam(1, 0, 0, 0, -1, 'a'), 1700), 0));
		assertEquals("Yol çalışması, +4 dk · 360 m sonra", YoldaRoute.jamText(new YoldaRoute.Jam(360, 900, 2, 240, YoldaRoute.WORK), 0));
	}

	/** "Yolda kaç radar var": geçilenler sayılmaz, sıradaki en yakın olandır. */
	@Test
	public void kalanRadarlar() {
		YoldaRoute.Plan p = jammed().with(java.util.List.of(new YoldaRoute.Cam(new YoldaRadarCore.Cam(1, 0, 0, 0, -1, 'f'), 3000),
				new YoldaRoute.Cam(new YoldaRadarCore.Cam(2, 0, 0, 50, -1, 'f'), 800)));
		assertEquals("Yolunda 2 radar var, ilki 800 metre sonra, sınır 50", YoldaRoute.tellCams(p, 0));
		assertEquals("Yolunda 1 radar var, 2 kilometre sonra", YoldaRoute.tellCams(p, 1000));
		assertEquals("Yolunun kalanında bilinen radar yok", YoldaRoute.tellCams(p, 3000));
	}

	@Test
	public void sorulanaYanit() throws Exception {
		YoldaRoute.Plan p = jammed(new YoldaRoute.Jam(2000, 3400, 2, 180, YoldaRoute.WORK));
		assertEquals("2 kilometre sonra yol çalışması, yaklaşık 3 dakika gecikme", YoldaRoute.tell("traffic", p, 0, null));
		assertEquals("Yol çalışması, 700 metre daha sürüyor, yaklaşık 2 dakika gecikme", YoldaRoute.tell("traffic", p, 2700, null));
		assertEquals("Önünde yavaş trafik görünmüyor", YoldaRoute.tell("traffic", p, 3400, null));
		String s = YoldaRoute.tell("eta", p, 0, null);
		assertTrue(s, s.matches("9 kilometre, 15 dakika kaldı\\. Varış \\d\\d:\\d\\d"));
		s = YoldaRoute.tell("eta", p, 0, new YoldaRoute.Stop("Migros", 0, 0, 1500));
		assertTrue(s, s.matches("Migros durağına 1 virgül 5 kilometre, 2 dakika\\. Hedefe 9 kilometre, 15 dakika kaldı\\. Varış \\d\\d:\\d\\d"));
		YoldaRoute.Stop mg = new YoldaRoute.Stop("Migros", 0, 0, 1500);
		assertEquals("Önünde durak yok", YoldaRoute.tellStops(p, 0, List.of()));
		assertEquals("Sıradaki durak Migros, 1 virgül 5 kilometre, 2 dakika kaldı", YoldaRoute.tellStops(p, 0, List.of(mg)));
		assertTrue(YoldaRoute.tellStops(p, 0, List.of(mg, new YoldaRoute.Stop("Shell", 0, 0, 2500))).startsWith("2 durağın var. Sıradaki Migros, "));
		assertEquals("Önünde dönüş yok, yolu izle", YoldaRoute.tell("next", p, 0, null));
		YoldaRoute.Step t = plan().steps().get(0);
		assertEquals("Sola dön, D100", YoldaRoute.tell("next", plan(), t.at() - 10, null));
		assertTrue(YoldaRoute.tell("next", plan(), t.at() - 310, null).startsWith("300 metre sonra sola dön, D100"));
		assertEquals("1 saat 10 dakika", YoldaRoute.words(YoldaRoute.time(4200)));
		assertEquals("2 saat", YoldaRoute.words("2 sa 0 dk"));
		assertEquals("400 metre sonra Atatürk Bulvarı", YoldaRoute.words("400 m sonra Atatürk Bulvarı"));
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
		assertEquals("990 m", YoldaRoute.dist(994));
		assertEquals("1,0 km", YoldaRoute.dist(998));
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

	private static String saat(String h, String when, int after) {
		YoldaHours.State s = YoldaHours.at(h, java.time.LocalDateTime.parse(when), after);
		return (s == null) ? null : s.text();
	}

	/** 28 Aralık 2026 pazartesi. */
	@Test
	public void calismaSaatleri() {
		String h = "Mo-Fr 08:00-18:00; Sa 09:00-13:00";
		assertEquals("Açık · kapanış 18:00", saat(h, "2026-12-28T10:00", 0));
		assertEquals("Kapalı · açılış 08:00", saat(h, "2026-12-28T06:30", 0));
		assertEquals("Kapalı · açılış yarın 08:00", saat(h, "2026-12-28T22:00", 0));
		assertEquals("Kapalı · açılış Pzt 08:00", saat(h, "2027-01-02T14:00", 0));
		assertEquals("yolda geçen süre sayılır", "Vardığında kapalı · açılış yarın 08:00", saat(h, "2026-12-28T17:30", 3600));
		assertEquals("Vardığında açık · kapanış 18:00", saat(h, "2026-12-28T07:30", 3600));
		assertEquals("virgülle ayrılan kural", "Açık · kapanış 13:00", saat("Mo-Fr 08:00-18:00, Sa 09:00-13:00", "2027-01-02T10:00", 0));
		assertEquals("gece yarısından sonra gün aynı", "Kapalı · açılış 08:00", saat(h, "2026-12-29T01:00", 0));
		assertEquals("gece yarısını geçer", "Açık · kapanış 02:00", saat("10:00-02:00", "2026-12-29T01:00", 0));
		assertEquals("öğle arası", "Kapalı · açılış 13:30", saat("Mo-Su 09:00-12:30,13:30-19:00", "2026-12-28T13:00", 0));
		assertEquals("24 saat açık", saat("24/7", "2026-12-28T03:00", 0));
		assertEquals("24 saat açık", saat("00:00-23:59", "2026-12-28T03:00", 0));
		assertEquals("24 saat açık", saat("Mo-Su 00:00-24:00", "2026-12-28T03:00", 0));
		assertEquals("pazar kapalı", "Kapalı · açılış yarın 09:00", saat("Mo-Su 09:00-22:00; Su off", "2027-01-03T23:30", 0));
		assertEquals("tatil kuralı atlanır", "Açık · kapanış 22:00", saat("Mo-Su 09:00-22:00; PH off", "2026-12-28T12:00", 0));
		assertEquals(20, YoldaHours.at(h, java.time.LocalDateTime.parse("2026-12-28T17:40"), 0).left());
		for (String bad : new String[]{null, "", "sunrise-sunset", "Apr-Oct 09:00-18:00", "08:00+", "Mo-Fr", "belli değil", "Mo[1] 10:00-12:00"})
			assertNull(bad, saat(bad, "2026-12-28T10:00", 0));
	}

	@Test
	public void yerinSaatiVeTelefonu() throws Exception {
		String js = "{\"elements\":[{\"lat\":41.01,\"lon\":29.0,\"tags\":{\"name\":\"Kahve\",\"opening_hours\":\"08:00-23:00\",\"phone\":\"+90 216 000 00 00; +90 1\"}},"
				+ "{\"lat\":41.02,\"lon\":29.0,\"tags\":{\"brand\":\"Opet\",\"opening_hours\":\"24/7\",\"phone\":\"yok\"}}]}";
		List<YoldaNearby.Spot> l = YoldaNearby.parseAmenity(js, 41, 29, "Kafe", 10);
		assertEquals("08:00-23:00", l.get(0).hours());
		assertEquals("+90 216 000 00 00", l.get(0).phone());
		assertNull("bilgi satırında zaten yazıyor", l.get(1).hours());
		assertNull(l.get(1).phone());
	}

	@Test
	public void dokunulanYerinBilgisi() throws Exception {
		YoldaNearby.Spot s = new YoldaNearby.Spot("Şifa Eczanesi", 41, 29, 0, "");
		String js = "{\"elements\":[{\"lat\":41.0001,\"lon\":29.0,\"tags\":{\"name\":\"Komşu Kafe\",\"amenity\":\"cafe\",\"phone\":\"+90 216 111 11 11\"}},"
				+ "{\"lat\":41.0002,\"lon\":29.0,\"tags\":{\"name\":\"ŞİFA ECZANESİ\",\"amenity\":\"pharmacy\",\"addr:street\":\"Çınar Sokağı\",\"addr:housenumber\":\"4\","
				+ "\"opening_hours\":\"Mo-Sa 09:00-19:00\",\"phone\":\"+90 216 222 22 22\"}}]}";
		YoldaNearby.Spot r = YoldaNearby.parsePlace(js, s);
		assertEquals("ad zaten eczane diyor", "Çınar Sokağı 4", r.info());
		assertEquals("Mo-Sa 09:00-19:00", r.hours());
		assertEquals("+90 216 222 22 22", r.phone());
		assertEquals("yeri değişmez", 41, r.lat(), 0);
		assertNull("komşunun bilgisi yazılmaz", YoldaNearby.parsePlace(js, new YoldaNearby.Spot("Başka Yer", 41, 29, 0, "")));
		assertEquals("Kafe", YoldaNearby.parsePlace(js.replace("Komşu Kafe", "Çardak"), new YoldaNearby.Spot("Çardak", 41, 29, 0, "")).info());
	}

	@Test
	public void basiliTutulanAdres() throws Exception {
		String a = "{\"features\":[{\"properties\":{", b = "}}]}";
		assertEquals("Bağdat Caddesi 120, Kadıköy", YoldaNearby.parseAddress(a + "\"street\":\"Bağdat Caddesi\",\"housenumber\":\"120\",\"county\":\"Kadıköy\",\"state\":\"İstanbul\"" + b));
		assertEquals("Moda Parkı, İstanbul", YoldaNearby.parseAddress(a + "\"name\":\"Moda Parkı\",\"state\":\"İstanbul\"" + b));
		assertNull(YoldaNearby.parseAddress(a + "\"state\":\"İstanbul\"" + b));
		assertNull(YoldaNearby.parseAddress("{\"features\":[]}"));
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

	// ---- seçenekler, ücretli yol, trafik ----

	/** Noktaları servisin sıkıştırılmış biçimine çevirir (6 basamak). */
	private static String encode(double... p) {
		StringBuilder b = new StringBuilder();
		long[] last = new long[2];
		for (int i = 0; i < p.length; i++) {
			long v = Math.round(p[i] * 1e6), d = v - last[i % 2];
			last[i % 2] = v;
			long e = (d < 0) ? ~(d << 1) : (d << 1);
			while (e >= 0x20) {
				b.append((char) ((0x20 | (e & 0x1f)) + 63));
				e >>= 5;
			}
			b.append((char) (e + 63));
		}
		return b.toString();
	}

	private static String trip(int sec, boolean toll) {
		String shape = encode(41.0, 29.0, 41.0, 29.0119, 41.009, 29.0119, 41.009, 29.0238).replace("\\", "\\\\").replace("\"", "\\\"");
		return "{\"legs\":[{\"shape\":\"" + shape + "\",\"maneuvers\":["
				+ "{\"type\":1,\"length\":0.4,\"begin_shape_index\":0,\"street_names\":[\"Birinci Sokak\"]},"
				+ "{\"type\":15,\"length\":1.0,\"begin_shape_index\":1,\"street_names\":[\"34-11\",\"Bağdat Caddesi\"]},"
				+ "{\"type\":20,\"length\":1.0,\"begin_shape_index\":2,\"street_names\":[\"O-1\"]" + (toll ? ",\"toll\":true" : "")
				+ ",\"sign\":{\"exit_toward_elements\":[{\"text\":\"Beşiktaş\"},{\"text\":\"Karaköy\"},{\"text\":\"Edirne\"}]}},"
				+ "{\"type\":4,\"length\":0,\"begin_shape_index\":3}]}],\"summary\":{\"time\":" + sec + ".4,\"length\":2.4}}";
	}

	/** Gidilecek şerit ve çıkış numarası: iki serviste de aynı bitler. */
	@Test
	public void seritler() throws Exception {
		int go = YoldaRoute.LANE_GO, up = YoldaRoute.LANE_THROUGH, sr = YoldaRoute.LANE_SLIGHT_RIGHT;
		String t = trip(600, false).replace("\"sign\":{", "\"lanes\":[{\"directions\":2},{\"directions\":2},{\"directions\":34,\"valid\":32},{\"directions\":32,\"active\":32}],"
				+ "\"sign\":{\"exit_number_elements\":[{\"text\":\"K-9\"}],");
		YoldaRoute.Step s = YoldaRoute.parseValhalla("{\"trip\":" + t + "}", "Ev").get(0).steps().get(1);
		assertEquals("K-9", s.gate());
		assertEquals(List.of(up, up, up | sr, sr | go), s.lanes());
		assertTrue("hepsi aynıysa bilgi vermez", YoldaRoute.valhallaLanes(new org.json.JSONArray("[{\"directions\":2,\"active\":2},{\"directions\":2,\"active\":2}]")).isEmpty());
		String js = "{\"routes\":[{\"summary\":{\"lengthInMeters\":2000,\"travelTimeInSeconds\":300},"
				+ "\"legs\":[{\"points\":[{\"latitude\":41.0,\"longitude\":29.0},{\"latitude\":41.0,\"longitude\":29.0119},{\"latitude\":41.009,\"longitude\":29.0119}]}],"
				+ "\"sections\":[{\"sectionType\":\"LANES\",\"startPointIndex\":0,\"endPointIndex\":1,\"lanes\":[{\"directions\":[\"STRAIGHT\"]},"
				+ "{\"directions\":[\"SLIGHT_RIGHT\"],\"follow\":\"SLIGHT_RIGHT\"}]}],"
				+ "\"guidance\":{\"instructions\":[{\"routeOffsetInMeters\":1000,\"maneuver\":\"TAKE_EXIT\",\"street\":\"O-1\",\"signpostText\":\"Levent\",\"exitNumber\":\"9\"},"
				+ "{\"routeOffsetInMeters\":2000,\"maneuver\":\"ARRIVE\"}]}}]}";
		List<YoldaRoute.Step> l = YoldaRoute.parseTomTom(js, "İş").get(0).steps();
		assertEquals(2, l.size());
		assertEquals("Levent", l.get(0).road());
		assertEquals("9", l.get(0).gate());
		assertEquals(List.of(up, sr | go), l.get(0).lanes());
		assertTrue(l.get(l.size() - 1).lanes().isEmpty());
	}

	@Test
	public void valhalla() throws Exception {
		double[] g = YoldaRoute.shape("_p~iF~ps|U_ulLnnqC_mqNvxq`@"); // Google'ın belgesindeki örnek
		assertEquals(6, g.length);
		assertEquals(3.85, g[0], 1e-9);
		assertEquals(-12.02, g[1], 1e-9);
		assertEquals(4.3252, g[4], 1e-9);
		assertEquals(-12.6453, g[5], 1e-9);

		List<YoldaRoute.Plan> l = YoldaRoute.parseValhalla("{\"trip\":" + trip(600, true) + ",\"alternates\":[{\"trip\":" + trip(700, false) + "}]}", "Ev");
		assertEquals(2, l.size());
		YoldaRoute.Plan p = l.get(0);
		assertEquals(600, p.seconds());
		assertEquals(3000, p.meters(), 30);
		assertTrue(p.paid());
		assertEquals(1000, p.toll());
		assertFalse(l.get(1).paid());
		assertEquals(3, p.steps().size());
		assertEquals("yol numarası değil adı söylenir", "Bağdat Caddesi", p.steps().get(0).road());
		assertEquals(-90, p.steps().get(0).angle());
		assertEquals(1000, p.steps().get(0).at(), 15);
		assertEquals("ayrımda levhadaki yön", "Beşiktaş / Karaköy", p.steps().get(1).road());
		assertTrue(p.steps().get(2).arrive());
		assertTrue(YoldaRoute.parseValhalla("{\"error\":\"No path\"}", "Ev").isEmpty());
	}

	private static YoldaRoute.Plan with(int sec, int toll) throws Exception {
		YoldaRoute.Plan p = plan();
		return new YoldaRoute.Plan("Ev", p.pts(), p.cum(), p.meters(), sec, 0, true, p.steps(), List.of(), List.of(), toll, "O-4");
	}

	private static YoldaRoute.Plan road(int sec, int meters, int toll) throws Exception {
		YoldaRoute.Plan p = plan();
		return new YoldaRoute.Plan("Ev", p.pts(), p.cum(), meters, sec, 0, true, p.steps(), List.of(), List.of(), toll, "");
	}

	@Test
	public void ayniYolIkiKezOnerilmez() throws Exception {
		assertEquals("süresi ve yolu aynı", 1, YoldaRoute.tidy(List.of(road(600, 9000, 0), road(620, 9050, 0)), false).size());
		assertEquals("servisin sırasında da", 1, YoldaRoute.tidy(List.of(road(620, 9000, 0), road(600, 9050, 0)), true).size());
		assertEquals("ücreti ayrı", 2, YoldaRoute.tidy(List.of(road(600, 9000, 0), road(620, 9050, 4000)), false).size());
		assertEquals("uzunluğu ayrı", 2, YoldaRoute.tidy(List.of(road(600, 9000, 0), road(620, 8000, 0)), false).size());
	}

	@Test
	public void azKazancIcinDolasilmaz() throws Exception {
		List<YoldaRoute.Plan> t = YoldaRoute.tidy(List.of(road(600, 9000, 0), road(660, 4000, 0)), false);
		assertEquals("bir dakika için 5 km dolaşılmaz", 4000, t.get(0).meters());
		assertEquals("En kısa", NavFragment.tileNote(t, 0));
		assertEquals("En hızlı", NavFragment.tileNote(t, 1));
		assertEquals("fark büyükse en hızlısı", 9000, YoldaRoute.tidy(List.of(road(600, 9000, 0), road(800, 4000, 0)), false).get(0).meters());
		assertEquals("azıcık kısaysa en hızlısı", 9000, YoldaRoute.tidy(List.of(road(600, 9000, 0), road(660, 8000, 0)), false).get(0).meters());
		assertEquals("ücretli yola kaydırılmaz", 9000, YoldaRoute.tidy(List.of(road(600, 9000, 0), road(660, 4000, 5000)), false).get(0).meters());
	}

	/** Süresi ve ana yolu aynı iki seçenek uzunluğuyla ayrılır. */
	@Test
	public void esitSecenekler() throws Exception {
		List<YoldaRoute.Plan> t = List.of(road(1440, 7600, 9000), road(1440, 8400, 9000), road(4000, 30_000, 0));
		assertEquals("₺ 7,6 km", NavFragment.tileNote(t, 0));
		assertEquals("₺ 8,4 km", NavFragment.tileNote(t, 1));
		assertEquals("Ücretsiz", NavFragment.tileNote(t, 2));
		assertEquals("ayırt edilemiyorsa yalnız ücreti", "Ücretli", NavFragment.tileNote(List.of(road(1440, 7600, 9000), road(1440, 7610, 9000), road(4000, 30_000, 0)), 0));
		List<YoldaRoute.Plan> f = List.of(road(600, 4000, 0), road(605, 5200, 0));
		assertEquals("En hızlı", NavFragment.tileNote(f, 0));
		assertEquals("5,2 km", NavFragment.tileNote(f, 1));
	}

	@Test
	public void secenekler() throws Exception {
		List<YoldaRoute.Plan> l = List.of(with(2000, 9000), with(1500, 8000), with(9000, 0));
		List<YoldaRoute.Plan> t = YoldaRoute.tidy(l, false);
		assertEquals("en hızlı başta, çok dolambaçlı olan yok", 2, t.size());
		assertEquals(1500, t.get(0).seconds());
		assertEquals("yol kapatıldıysa servisin sırası", 2000, YoldaRoute.tidy(l, true).get(0).seconds());
		assertTrue(YoldaRoute.needsFree(t));
		List<YoldaRoute.Plan> f = YoldaRoute.withFree(t, List.of(with(3000, 0)));
		assertEquals(3, f.size());
		assertEquals("Ücretli", NavFragment.tileNote(f, 0));
		assertEquals("Ücretsiz", NavFragment.tileNote(f, 2));
		YoldaRoute.Plan o1 = with(1600, 5000), named = new YoldaRoute.Plan("Ev", o1.pts(), o1.cum(), o1.meters(), 1600, 0, true, o1.steps(), List.of(), List.of(), 5000, "O-1");
		List<YoldaRoute.Plan> two = List.of(with(1500, 8000), named, with(4000, 0));
		assertEquals("iki ücretli yol adıyla ayrılır", "₺ O-4", NavFragment.tileNote(two, 0));
		assertEquals("₺ O-1", NavFragment.tileNote(two, 1));
		assertEquals("Ücretsiz", NavFragment.tileNote(two, 2));
		assertFalse("ücretsizi zaten var", YoldaRoute.needsFree(f));
		assertEquals("ücretsizi de ücretliyse eklenmez", 2, YoldaRoute.withFree(t, List.of(with(3000, 7000))).size());
		assertEquals("En hızlı", NavFragment.tileNote(t, 0));
		assertEquals("+8 dk", NavFragment.tileNote(t, 1));
		assertEquals("1 sa 12", NavFragment.tileTime(4320));
		assertEquals("24 dk", NavFragment.tileTime(1440));
		assertFalse("ücreti bilinmeyen yol ücretli sayılmaz", YoldaRoute.needsFree(List.of(with(900, -1))));
		assertNull(NavFragment.toll(with(900, -1), true));
		assertEquals("Ücretli yol · 8,0 km", NavFragment.toll(with(900, 8000), false));
		assertEquals("Ücretsiz yol", NavFragment.toll(with(900, 0), true));
	}

	@Test
	public void kapatilanYollar() throws Exception {
		YoldaRoute.Avoid av = new YoldaRoute.Avoid(true, false, true);
		assertEquals("tf", av.letters());
		String u = YoldaRoute.tomTomUrl("a b", 41, 29, 40, 30, 93.4, 2, av);
		assertTrue(u, u.contains("&avoid=tollRoads&avoid=ferries") && u.contains("maxAlternatives=2") && u.contains("vehicleHeading=93") && u.contains("key=a+b"));
		assertFalse(YoldaRoute.tomTomUrl("k", 41, 29, 40, 30, -1, 0, YoldaRoute.Avoid.NONE).contains("avoid"));
		String v = java.net.URLDecoder.decode(YoldaRoute.valhallaUrl(41, 29, 40, 30, -1, 2, av), "UTF-8");
		assertTrue(v, v.contains("\"use_tolls\":0") && v.contains("\"use_ferry\":0") && !v.contains("exclude_highways") && !v.contains("heading"));
	}

	@Test
	public void trafikYoklamasi() throws Exception {
		assertFalse(YoldaGuide.dueCheck(1_000_000, 850_000, 180_000, 9000, false));
		assertTrue(YoldaGuide.dueCheck(1_100_000, 800_000, 180_000, 9000, false));
		assertTrue("önde yoğunluk var", YoldaGuide.dueCheck(1_000_000, 850_000, 120_000, 9000, false));
		assertFalse("hedefe az kaldı", YoldaGuide.dueCheck(1_100_000, 800_000, 180_000, 2000, false));
		assertFalse("başka iş sürüyor", YoldaGuide.dueCheck(1_100_000, 800_000, 180_000, 9000, true));
		assertFalse("2 dakika için sorulmaz", YoldaGuide.worth(120, 900, -1, 0));
		assertTrue(YoldaGuide.worth(200, 900, -1, 0));
		assertFalse("uzun yolda 4 dakika az", YoldaGuide.worth(240, 7200, -1, 0));
		assertFalse("az önce geri çevrildi", YoldaGuide.worth(300, 1800, 60_000, 280));
		assertTrue("fark açıldı", YoldaGuide.worth(480, 1800, 60_000, 280));
		assertTrue(YoldaGuide.worth(300, 1800, 16 * 60_000, 280));
		assertEquals("6 dk daha hızlı yol", NavFragment.difference(355));
		assertEquals("4 dk daha uzun yol", NavFragment.difference(-240));
		assertEquals("Aynı sürede başka yol", NavFragment.difference(12));
		YoldaRoute.Plan p = plan();
		assertEquals("aynı yol", 0, YoldaGuide.current(p, 200, List.of(p)));
		String js = OSRM.replace("[29.0119,41.009]", "[29.0238,41.0]");
		assertEquals("kalanı başka yol", -1, YoldaGuide.current(p, 1000, YoldaRoute.parseOsrm(js, "Ev")));
	}

	/** Durak: üç serviste de iki parça uç uca eklenir, durağa varış dönüşlerin arasında, yalnız sonda varış var. */
	@Test
	public void durakli() throws Exception {
		YoldaRoute.Stop via = new YoldaRoute.Stop("Shell", 41.0001, 29.0119, 0);
		String a = encode(41.0, 29.0, 41.0, 29.0119).replace("\\", "\\\\").replace("\"", "\\\""), b = encode(41.0, 29.0119, 41.009, 29.0119, 41.009, 29.0238).replace("\\", "\\\\").replace("\"", "\\\"");
		String vh = "{\"trip\":{\"legs\":[{\"shape\":\"" + a + "\",\"maneuvers\":[{\"type\":1,\"length\":1,\"begin_shape_index\":0},{\"type\":4,\"length\":0,\"begin_shape_index\":1}]},"
				+ "{\"shape\":\"" + b + "\",\"maneuvers\":[{\"type\":1,\"length\":1,\"begin_shape_index\":0},{\"type\":10,\"length\":1,\"begin_shape_index\":1,\"street_names\":[\"Sahil Yolu\"]},"
				+ "{\"type\":4,\"length\":0,\"begin_shape_index\":2}]}],\"summary\":{\"time\":400}}}";
		String os = OSRM.replace("{\"distance\":1000,\"name\":\"\",\"ref\":\"D100\"", "{\"distance\":0,\"name\":\"\",\"maneuver\":{\"type\":\"arrive\"}}]},{\"steps\":[{\"distance\":1000,\"name\":\"\",\"ref\":\"D100\"");
		String tt = "{\"routes\":[{\"summary\":{\"lengthInMeters\":2000,\"travelTimeInSeconds\":300},\"legs\":[{\"points\":[{\"latitude\":41.0,\"longitude\":29.0},{\"latitude\":41.0,\"longitude\":29.0119}]},"
				+ "{\"points\":[{\"latitude\":41.0,\"longitude\":29.0119},{\"latitude\":41.009,\"longitude\":29.0119}]}],\"guidance\":{\"instructions\":[{\"routeOffsetInMeters\":1000,\"maneuver\":\"WAYPOINT_REACHED\"},"
				+ "{\"routeOffsetInMeters\":2000,\"maneuver\":\"ARRIVE\"}]}}]}";
		for (YoldaRoute.Plan q : List.of(YoldaRoute.parseValhalla(vh, "Ev").get(0), YoldaRoute.parseOsrm(os, "Ev").get(0), YoldaRoute.parseTomTom(tt, "Ev").get(0))) {
			assertEquals(1000, q.stop().at(), 15);
			YoldaRoute.Plan p = q.named(List.of(via));
			assertEquals("Shell", p.stop().name());
			assertEquals(41.0001, p.stop().lat(), 1e-9);
			int stops = 0, ends = 0;
			for (YoldaRoute.Step s : p.steps()) {
				if (s.stop()) stops++;
				if (s.arrive()) ends++;
			}
			assertEquals(1, stops);
			assertEquals(1, ends);
			YoldaRoute.Step s = YoldaRoute.next(p, 300);
			assertTrue(s.stop());
			assertEquals("300 metre sonra durağındasın, Shell", YoldaRoute.say(s, 300));
			assertEquals("Durağına vardın, Shell", YoldaRoute.say(s, 0));
			assertTrue("duraktan sonra yol sürer", YoldaRoute.next(p, 1010) != null);
		}
		YoldaRoute.Plan v = YoldaRoute.parseValhalla(vh, "Ev").get(0);
		assertEquals(3000, v.meters(), 30);
		assertEquals("ortak nokta bir kez", 4, v.size());
		assertEquals("ikinci parçanın dönüşü yerinde", 2000, v.steps().get(1).at(), 25);
		assertEquals("Sahil Yolu", v.steps().get(1).road());
		assertNull("duraksız yolda durak yok", plan().stop());
		assertTrue(YoldaRoute.tomTomUrl("k", 41, 29, 40, 30, -1, 0, YoldaRoute.Avoid.NONE, List.of(via)).contains("/41.00000,29.00000:41.00010,29.01190:40.00000,30.00000/"));
		assertTrue(YoldaRoute.osrmUrl(41, 29, 40, 30, List.of(via)).contains("29.00000,41.00000;29.01190,41.00010;30.00000,40.00000?"));
		assertTrue(YoldaRoute.osrmUrl(41, 29, 40, 30, List.of()).endsWith("alternatives=true"));
		assertTrue(java.net.URLDecoder.decode(YoldaRoute.valhallaUrl(41, 29, 40, 30, -1, 0, YoldaRoute.Avoid.NONE, List.of(via)), "UTF-8").contains("29.0119"));
	}

	/** İki durak: üç serviste de sırayla, adlarıyla ve yerinde. */
	@Test
	public void ikiDurakli() throws Exception {
		List<YoldaRoute.Stop> via = List.of(new YoldaRoute.Stop("Migros", 41, 29.0119, 0), new YoldaRoute.Stop("Ev", 41.009, 29.0119, 0));
		StringBuilder v = new StringBuilder(), o = new StringBuilder(), t = new StringBuilder();
		double[][] q = {{41, 29}, {41, 29.0119}, {41.009, 29.0119}, {41.009, 29.0238}};
		for (int i = 0; i < 3; i++) {
			String sep = (i == 0) ? "" : ",";
			v.append(sep).append("{\"shape\":\"").append(encode(q[i][0], q[i][1], q[i + 1][0], q[i + 1][1]).replace("\\", "\\\\").replace("\"", "\\\""))
					.append("\",\"maneuvers\":[{\"type\":10,\"length\":1,\"begin_shape_index\":0,\"street_names\":[\"Cadde ").append(i).append("\"]},{\"type\":4,\"length\":0,\"begin_shape_index\":1}]}");
			o.append(sep).append("{\"steps\":[{\"distance\":1000,\"name\":\"Cadde ").append(i).append("\",\"maneuver\":{\"type\":\"turn\",\"modifier\":\"right\"}},{\"distance\":0,\"name\":\"\",\"maneuver\":{\"type\":\"arrive\"}}]}");
			t.append(sep).append("{\"points\":[{\"latitude\":").append(q[i][0]).append(",\"longitude\":").append(q[i][1]).append("},{\"latitude\":").append(q[i + 1][0]).append(",\"longitude\":").append(q[i + 1][1]).append("}]}");
		}
		String vh = "{\"trip\":{\"legs\":[" + v + "],\"summary\":{\"time\":400}}}";
		String os = "{\"code\":\"Ok\",\"routes\":[{\"distance\":3000,\"duration\":300,\"geometry\":{\"coordinates\":[[29,41],[29.0119,41],[29.0119,41.009],[29.0238,41.009]]},\"legs\":[" + o + "]}]}";
		String tt = "{\"routes\":[{\"summary\":{\"lengthInMeters\":3000,\"travelTimeInSeconds\":300},\"legs\":[" + t + "],\"guidance\":{\"instructions\":[{\"routeOffsetInMeters\":3000,\"maneuver\":\"ARRIVE\"}]}}]}";
		for (YoldaRoute.Plan r : List.of(YoldaRoute.parseValhalla(vh, "İş").get(0), YoldaRoute.parseOsrm(os, "İş").get(0), YoldaRoute.parseTomTom(tt, "İş").get(0))) {
			YoldaRoute.Plan p = r.named(via);
			assertEquals(2, p.stops().size());
			assertEquals("Migros", p.stops().get(0).name());
			assertEquals("Ev", p.stops().get(1).name());
			assertEquals(1000, p.stops().get(0).at(), 20);
			assertEquals(2000, p.stops().get(1).at(), 40);
			List<String> names = new java.util.ArrayList<>();
			for (YoldaRoute.Step s : p.steps()) if (s.stop()) names.add(s.road());
			assertEquals(List.of("Migros", "Ev"), names);
			assertTrue(p.steps().get(p.steps().size() - 1).arrive());
			assertEquals("aradaki dönüş sayısı durakları bozmaz", 1, p.steps().stream().filter(YoldaRoute.Step::arrive).count());
		}
	}

	/** Yeni durak yolu en az uzatan yere girer; ötekilerin sırası durur. */
	@Test
	public void durakSirasi() {
		double[] from = {41, 29}, to = {41, 29.4};
		YoldaRoute.Stop a = new YoldaRoute.Stop("A", 41, 29.1, 0), b = new YoldaRoute.Stop("B", 41, 29.3, 0), c = new YoldaRoute.Stop("C", 41.01, 29.2, 0), z = new YoldaRoute.Stop("Z", 41, 29.38, 0);
		assertEquals(List.of(a, c, b), YoldaRoute.insert(List.of(a, b), c, from, to));
		assertEquals(List.of(a, b, z), YoldaRoute.insert(List.of(a, b), z, from, to));
		assertEquals(List.of(a), YoldaRoute.insert(List.of(), a, from, to));
	}

	/** Süre: gecikme sıkışık yerin üstünde sayılır; geçince düşer. */
	@Test
	public void sureTrafigeGore() {
		double[] pts = {41, 29, 41, 29.119};
		int[] cum = YoldaRoute.cum(pts);
		int m = cum[1];
		YoldaRoute.Plan p = new YoldaRoute.Plan("Ev", pts, cum, m, 1200, 600, true, List.of(), List.of(new YoldaRoute.Jam(m / 2, m / 2 + 1000, 2, 600, "")), List.of());
		assertEquals(1200, YoldaRoute.seconds(p, 0, m), 1);
		assertEquals("yoğunluğun yarısı kaldı", 600 * (m / 2 - 500) / (double) m + 300, YoldaRoute.seconds(p, m / 2 + 500, m), 2);
		assertEquals("yoğunluk bitti", 600 * (m / 2 - 1000) / (double) m, YoldaRoute.seconds(p, m / 2 + 1000, m), 2);
		assertEquals(0, YoldaRoute.seconds(p, m, m));
		YoldaRoute.Plan odd = new YoldaRoute.Plan("Ev", pts, cum, m, 300, 0, true, List.of(), List.of(new YoldaRoute.Jam(0, 1000, 2, 900, "")), List.of());
		assertEquals("gecikme süreyi aşamaz", 300, YoldaRoute.seconds(odd, 0, m), 1);
		assertTrue(YoldaRoute.seconds(odd, 1000, m) > 0);
		assertFalse(YoldaRoute.closed(p, 0));
		YoldaRoute.Plan shut = new YoldaRoute.Plan("Ev", pts, cum, m, 300, 0, true, List.of(), List.of(new YoldaRoute.Jam(2000, 2500, 3, 0, YoldaRoute.CLOSED)), List.of());
		assertTrue(YoldaRoute.closed(shut, 100));
		assertFalse("geçildi", YoldaRoute.closed(shut, 2600));
	}

	/** İstek kabul edilmezse en yalın hâliyle yeniden sorulur. */
	@Test
	public void yalinIstek() throws Exception {
		String u = YoldaRoute.tomTomUrl("k", 41, 29, 40, 30, -1, 2, YoldaRoute.Avoid.NONE, List.of(new YoldaRoute.Stop("a", 41, 29.5, 0), new YoldaRoute.Stop("b", 40.5, 29.7, 0)));
		assertTrue(u.contains("/41.00000,29.00000:41.00000,29.50000:40.50000,29.70000:40.00000,30.00000/"));
		assertTrue(u.contains("maxAlternatives=2"));
		String s = YoldaRoute.simpler(u, true);
		assertTrue(s.contains("maxAlternatives=0") && s.contains("sectionType=toll&") && !s.contains("lanes") && !s.contains("tollRoad"));
		assertTrue(YoldaRoute.simpler(u, false).contains("maxAlternatives=2"));
	}

	/** Durağa girilen sokaktan dönülüyorsa konum duraktan sonrasına oturmaz; durunca ya da geçince durak biter. */
	@Test
	public void durakGecilir() throws Exception {
		double[] pts = {41, 29, 41, 29.0119, 41, 29}; // git, aynı yoldan dön
		YoldaRoute.Plan p = new YoldaRoute.Plan("Ev", pts, YoldaRoute.cum(pts), 2000, 200, 0, false, List.of(), List.of(), List.of());
		assertEquals(500, YoldaRoute.snapBefore(p, 41, 29.00595, 450, 1000).at(), 15);
		assertEquals(500, YoldaRoute.snapBefore(p, 41, 29.00595, -1, 1000).at(), 15);
		YoldaRoute.Stop s = new YoldaRoute.Stop("Shell", 41, 29.0119, 1000);
		assertFalse("yanından geçiyor", YoldaGuide.reached(s, 80, 14, true, 920));
		assertTrue("durdu", YoldaGuide.reached(s, 80, 1, false, 0));
		assertTrue("geçti", YoldaGuide.reached(s, 500, 14, true, 990));
		assertFalse(YoldaGuide.reached(s, 500, 0, true, 500));
		assertEquals("4 dk uzatır", NavFragment.longer(-235));
		assertEquals("Yolu uzatmaz", NavFragment.longer(20));
	}

	/** Otopark: yolun başı uzaktayken sapma sayılmaz; yola çıkınca, uzaklaşınca ve çok uzakta yine sayılır. */
	@Test
	public void yolaCikis() {
		assertEquals(150, YoldaGuide.gap(-1, 150), 0);
		assertEquals(110, YoldaGuide.gap(150, 110), 0);
		assertEquals("biraz dolanıyor", 110, YoldaGuide.gap(110, 160), 0);
		assertEquals("yola çıktı", 0, YoldaGuide.gap(110, 40), 0);
		assertEquals("uzaklaşıyor", 0, YoldaGuide.gap(110, 175), 0);
		assertEquals("başka yerde", 0, YoldaGuide.gap(-1, 2000), 0);
		assertEquals("yoldayken sapma", 0, YoldaGuide.gap(0, 90), 0);
	}

	/** Varışta hedefin yanı ve arka arkaya iki dönüş söylenir. */
	@Test
	public void varisVeArdindan() throws Exception {
		YoldaRoute.Plan p = plan();
		double[] q = p.pts();
		double la = q[q.length - 2], lo = q[q.length - 1]; // yol kuzeye doğru biter
		assertEquals("Hedefine vardın", YoldaRoute.arrived(to(p, la, lo)));
		assertEquals("Hedefine vardın, sağ tarafta", YoldaRoute.arrived(to(p, la, lo + .0004)));
		assertEquals("Hedefine vardın, sol tarafta", YoldaRoute.arrived(to(p, la, lo - .0004)));
		assertEquals("Yolun sonundasın, hedefin 170 metre sağ tarafta", YoldaRoute.arrived(to(p, la, lo + .002)));
		assertEquals("Yolun sonundasın, hedefin 110 metre ileride", YoldaRoute.arrived(to(p, la + .001, lo)));
		assertEquals("çok uzakta bulunan yer karışmaz", "Hedefine vardın", YoldaRoute.arrived(to(p, la, lo + .02)));
		assertEquals("", YoldaRoute.side(p));
		YoldaRoute.Step a = new YoldaRoute.Step(500, 90, 0, "", false), b = new YoldaRoute.Step(590, -90, 0, "", false), v = new YoldaRoute.Step(p.meters(), 0, 0, "Ev", true);
		YoldaRoute.Plan r = new YoldaRoute.Plan("Ev", q, p.cum(), p.meters(), 100, 0, false, List.of(a, b, v), List.of(), List.of());
		assertEquals(", ardından hemen sola dön", YoldaRoute.then(r, a, 10));
		assertEquals("uzaktaki dönüş kendi sırasında söylenir", "", YoldaRoute.then(r, b, 10));
		assertEquals("", YoldaRoute.then(r, v, 10));
		YoldaRoute.Step z = new YoldaRoute.Step(p.meters() - 60, 90, 0, "", false);
		assertEquals(", ardından hedefindesin", YoldaRoute.then(new YoldaRoute.Plan("Ev", q, p.cum(), p.meters(), 100, 0, false, List.of(z, v), List.of(), List.of()), z, 10));
		assertEquals(", ardından hedefin sağ tarafta", YoldaRoute.then(new YoldaRoute.Plan(String.format(java.util.Locale.ROOT, "%.6f,%.6f", la, lo + .0004), q, p.cum(), p.meters(), 100, 0, false,
				List.of(z, v), List.of(), List.of()), z, 10));
	}

	private static YoldaRoute.Plan to(YoldaRoute.Plan p, double la, double lo) {
		return new YoldaRoute.Plan(String.format(java.util.Locale.ROOT, "%.6f,%.6f", la, lo), p.pts(), p.cum(), p.meters(), p.seconds(), 0, false, p.steps(), List.of(), List.of());
	}

	/** Tünel: konumsuz araç yolda yürür ama dönüşü geçmez, geri gitmez; kaba konum sapma sayılmaz. */
	@Test
	public void tunel() {
		assertEquals(1200, YoldaGuide.blind(1000, 20, 10_000, 5000), .1);
		assertEquals("dönüş geçilmez", 1475, YoldaGuide.blind(1000, 20, 60_000, 1500), .1);
		assertEquals("dönüşün dibinde geri gitmez", 1490, YoldaGuide.blind(1490, 20, 60_000, 1500), .1);
		assertEquals("dört dakikadan sonra durur", 1000 + 20 * 240, YoldaGuide.blind(1000, 20, 900_000, 90_000), .1);
		assertTrue(YoldaGuide.weak(80, 90));
		assertTrue(YoldaGuide.weak(10, 150));
		assertFalse("gerçek sapma", YoldaGuide.weak(120, 20));
		assertFalse(YoldaGuide.weak(20, 30));
	}

	@Test
	public void yolUstu() throws Exception {
		YoldaRoute.Plan p = plan(); // 1 km doğuya, 1 km kuzeye
		String q = YoldaNearby.alongQuery(p, 100, "fuel");
		assertTrue(q, q.contains("around:350,41.0000,29.0012,") && q.contains(",41.0090,29.0119)[") && q.contains("^(fuel)$"));
		List<YoldaNearby.Spot> l = YoldaNearby.ahead(p, 300, List.of(
				new YoldaNearby.Spot("Kuzeyde", 41.0045, 29.0129, 0, "24 saat açık"), new YoldaNearby.Spot("Geride", 41.0003, 29.001, 0, ""),
				new YoldaNearby.Spot("Uzakta", 41.0045, 29.03, 0, ""), new YoldaNearby.Spot("Doğuda", 41.0008, 29.008, 0, "")), 9);
		assertEquals(2, l.size());
		assertEquals("Doğuda", l.get(0).name());
		assertEquals("solda", l.get(0).info());
		assertEquals(372, l.get(0).meters(), 15);
		assertEquals("sağda · 24 saat açık", l.get(1).info());
		assertEquals(1200, l.get(1).meters(), 25);
	}
}
