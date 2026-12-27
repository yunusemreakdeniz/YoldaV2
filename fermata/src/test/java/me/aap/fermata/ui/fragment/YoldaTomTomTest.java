package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.List;

/** TomTom Snap to Roads hız sınırı: istek adresi, yanıt, kota ve geçerlilik kuralları. */
public class YoldaTomTomTest {
	@Test
	public void istekAdresi() throws Exception {
		String u = YoldaTomTom.url("ABC", List.of(new double[]{39.9, 32.85, 90}, new double[]{39.901, 32.851, -1}));
		assertTrue(u, u.startsWith("https://api.tomtom.com/snapToRoads/1?key=ABC&points="));
		// TomTom sırası boylam,enlem; noktalar ; ile; yönü olmayan boş
		String pts = java.net.URLDecoder.decode(u.replaceAll(".*points=([^&]*).*", "$1"), "UTF-8");
		assertEquals("32.850000,39.900000;32.851000,39.901000", pts);
		assertEquals("90;", java.net.URLDecoder.decode(u.replaceAll(".*headings=([^&]*).*", "$1"), "UTF-8"));
		assertEquals(YoldaTomTom.FIELDS, java.net.URLDecoder.decode(u.replaceAll(".*fields=([^&]*).*", "$1"), "UTF-8"));
		assertTrue(u.endsWith("&vehicleType=PassengerCar&measurementSystem=metric"));
	}

	/** İnternet yokken her dakika denenmez: 1, 2, 4, 8, en çok 10 dk beklenir (araç günlüğü 18 Ara). */
	@Test
	public void baglantiHatasindaBekleme() {
		assertEquals(0, YoldaTomTom.netBackoffMs(0));
		assertEquals(60_000L, YoldaTomTom.netBackoffMs(1));
		assertEquals(120_000L, YoldaTomTom.netBackoffMs(2));
		assertEquals(240_000L, YoldaTomTom.netBackoffMs(3));
		assertEquals(480_000L, YoldaTomTom.netBackoffMs(4));
		assertEquals(600_000L, YoldaTomTom.netBackoffMs(5));
		assertEquals(600_000L, YoldaTomTom.netBackoffMs(50));
	}

	@Test
	public void yanit() throws Exception {
		String js = "{\"route\":[{\"properties\":{\"id\":\"a\",\"speedLimits\":{\"value\":50,\"unit\":\"kmph\",\"type\":\"Maximum\"}}},"
				+ "{\"properties\":{\"id\":\"b\",\"speedLimits\":{\"value\":82,\"unit\":\"kmph\",\"type\":\"Maximum\"}}}],"
				+ "\"projectedPoints\":[{\"properties\":{\"routeIndex\":0,\"snapResult\":\"Matched\"}},"
				+ "{\"properties\":{\"routeIndex\":1,\"snapResult\":\"Matched\"}}]}";
		assertEquals(82, YoldaTomTom.parse(js)); // son nokta = bulunulan yer
		// son nokta yol dışı: bir öncekinin yolu
		assertEquals(50, YoldaTomTom.parse(js.replace("{\"routeIndex\":1,\"snapResult\":\"Matched\"}",
				"{\"routeIndex\":null,\"snapResult\":\"OffRoad\"}")));
		// mil, önerilen sınır (azami değil), sınır yok
		assertEquals(80, YoldaTomTom.parse(js.replace("\"value\":82,\"unit\":\"kmph\"", "\"value\":50,\"unit\":\"mph\"")));
		assertEquals(0, YoldaTomTom.parse(js.replace("\"value\":82,\"unit\":\"kmph\",\"type\":\"Maximum\"",
				"\"value\":82,\"unit\":\"kmph\",\"type\":\"Recommended\"")));
		assertEquals(0, YoldaTomTom.parse("{\"route\":[{\"properties\":{\"id\":\"a\"}}],"
				+ "\"projectedPoints\":[{\"properties\":{\"routeIndex\":0,\"snapResult\":\"Matched\"}}]}"));
		assertEquals(0, YoldaTomTom.parse("{\"detailedError\":{\"code\":\"INVALID_REQUEST\"}}"));
	}

	@Test
	public void kotaVeSiklik() {
		long now = 1_000_000;
		assertTrue(YoldaTomTom.shouldAsk(now, 0, Double.NaN, 0, 0)); // ilk istek
		assertFalse(YoldaTomTom.shouldAsk(now, now - 5_000, 1000, 0, 0)); // 20 sn dolmadı
		assertFalse(YoldaTomTom.shouldAsk(now, now - 60_000, 150, 0, 0)); // 400 m gidilmedi
		assertTrue(YoldaTomTom.shouldAsk(now, now - 60_000, 450, 0, 0));
		assertFalse(YoldaTomTom.shouldAsk(now, 0, Double.NaN, YoldaTomTom.DAILY_MAX, 0)); // günlük sınır
		assertFalse(YoldaTomTom.shouldAsk(now, 0, Double.NaN, 0, now + 1)); // 429 sonrası bekleme
		// günlük sınır ücretsiz kotanın (2.500) altında
		assertTrue(YoldaTomTom.DAILY_MAX < 2500);
	}

	@Test
	public void gecerlilik() {
		long now = 10_000_000;
		assertTrue(YoldaTomTom.valid(now, now - 60_000, 200));
		assertFalse(YoldaTomTom.valid(now, now - 6 * 60_000L, 200)); // 5 dk geçti
		assertFalse(YoldaTomTom.valid(now, now - 60_000, 700)); // 600 m uzaklaşıldı
		assertFalse(YoldaTomTom.valid(now, 0, 0)); // hiç alınmadı
	}
	@Test
	public void anahtarTemizlenirVeDurumuYazar() {
		assertEquals("abc123", YoldaTomTom.clean(" \"abc 123\"\n"));
		assertEquals("anahtar …6789", YoldaTomTom.keyNote("0123456789abcdef0123456789456789"));
		assertTrue(YoldaTomTom.keyNote("kisa").contains("4 karakter"));
		try {
			for (int i = 0; i < 3; i++) YoldaTomTom.onCode(i, 200, null);
			assertEquals("Anahtar geçerli, çalışıyor", YoldaTomTom.summary());
			assertEquals("Çalışıyor", YoldaTomTom.status(YoldaTomTom.FLOW));
			for (int i = 0; i < 8; i++) YoldaTomTom.onCode(YoldaTomTom.FLOW, 429, null); // aynı anda istenen kareler: tek takılma
			assertTrue(YoldaTomTom.status(YoldaTomTom.FLOW), YoldaTomTom.status(YoldaTomTom.FLOW).contains("birazdan"));
			assertFalse("istek sınırı anahtarı geçersiz yapmaz", YoldaTomTom.trouble());
			YoldaTomTom.onCode(YoldaTomTom.LIMIT, 401, null);
			assertTrue(YoldaTomTom.summary().contains("geçersiz"));
			assertTrue(YoldaTomTom.help().contains("tanımıyor"));
		} finally {
			for (int i = 0; i < 3; i++) YoldaTomTom.onCode(i, 200, null);
		}
	}

	/** 401 anahtarı, 403 yalnız o hizmeti kapatır (kullanıcı bildirimi 27 Ara: hız sınırı gelirken "anahtar geçersiz"). */
	@Test
	public void izniOlmayanHizmetOtekileriKapatmaz() {
		try {
			YoldaTomTom.keyBad = false;
			YoldaTomTom.onCode(YoldaTomTom.LIMIT, 200, null);
			YoldaTomTom.onCode(YoldaTomTom.ROUTE, 500, "hata");
			assertTrue(YoldaTomTom.can(YoldaTomTom.ROUTE));
			YoldaTomTom.onCode(YoldaTomTom.ROUTE, 403, "{\"detailedError\":{\"message\":\"You are not allowed to access this endpoint\"}}");
			assertFalse(YoldaTomTom.can(YoldaTomTom.ROUTE));
			assertTrue("hız sınırı sürer", YoldaTomTom.can(YoldaTomTom.LIMIT));
			assertFalse(YoldaTomTom.keyBad);
			assertEquals("İzni yok: yol tarifi", YoldaTomTom.summary());
			assertTrue(YoldaTomTom.help().contains("Routing"));
			YoldaTomTom.onCode(YoldaTomTom.ROUTE, 403, "<h1>Developer Over Rate</h1>");
			assertEquals("kota aşımı izin eksiği değil", "Anahtar geçerli, istek sınırına takıldı: yol tarifi", YoldaTomTom.summary());
			YoldaTomTom.onCode(YoldaTomTom.ROUTE, 200, null);
			assertTrue(YoldaTomTom.can(YoldaTomTom.ROUTE));
			assertFalse(YoldaTomTom.trouble());
			YoldaTomTom.onCode(YoldaTomTom.FLOW, 401, null);
			assertTrue(YoldaTomTom.keyBad);
			assertFalse(YoldaTomTom.can(YoldaTomTom.LIMIT));
		} finally {
			YoldaTomTom.keyBad = false;
			for (int i = 0; i < 3; i++) YoldaTomTom.onCode(i, 200, null);
		}
	}

	/**
	 * Harita ile TomTom çelişince (araç günlüğü 21 Ara 20:51: TomTom 82 derken haritada 50 yazılı yola geçildi,
	 * bir dakika "102 / 50" diye yanlış bip): emin olunana dek bip yok, TomTom bu yol için yanıtlayınca o geçerli.
	 */
	@Test
	public void haritaIleTomTomCelisince() {
		// haritada yazılı değil: TomTom varsa o (eskisi gibi)
		assertArrayEquals(new int[]{82, 0, 0}, YoldaTomTom.resolve(50, true, 82, -1));
		assertArrayEquals(new int[]{50, 1, 0}, YoldaTomTom.resolve(50, true, 0, -1));
		assertArrayEquals(new int[]{70, 0, 0}, YoldaTomTom.resolve(0, false, 70, -1));
		assertArrayEquals(new int[]{0, 0, 0}, YoldaTomTom.resolve(0, false, 0, -1));
		// yazılı ve uyuşuyor / TomTom yok: harita
		assertArrayEquals(new int[]{50, 0, 0}, YoldaTomTom.resolve(50, false, 50, -1));
		assertArrayEquals(new int[]{50, 0, 0}, YoldaTomTom.resolve(50, false, 0, -1));
		// yazılı, eldeki TomTom önceki yol için ve farklı: tahmin sayılır (bip yok), yeniden sorulur
		assertArrayEquals(new int[]{50, 1, 1}, YoldaTomTom.resolve(50, false, 82, -1));
		// TomTom bu yol için yanıtladı: çelişirse TomTom, "sınır yok" derse harita
		assertArrayEquals(new int[]{82, 0, 0}, YoldaTomTom.resolve(50, false, 82, 82));
		assertArrayEquals(new int[]{50, 0, 0}, YoldaTomTom.resolve(50, false, 82, 0));
		assertArrayEquals(new int[]{30, 0, 0}, YoldaTomTom.resolve(50, false, 30, 30));
	}
}
