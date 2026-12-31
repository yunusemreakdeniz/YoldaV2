package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

/** İle göre akaryakıt: il adı → plaka, Photon ters arama, Opet ilçe fiyatı. */
public class YoldaFuelLocalTest {
	@Test
	public void plakaKodu() {
		assertEquals(81, YoldaFuelLocal.PROVINCES.length);
		assertEquals(6, YoldaFuelLocal.plate("Ankara"));
		assertEquals(34, YoldaFuelLocal.plate("İstanbul"));
		assertEquals(34, YoldaFuelLocal.plate("Istanbul"));
		assertEquals(33, YoldaFuelLocal.plate("Mersin"));
		assertEquals(33, YoldaFuelLocal.plate("İçel"));
		assertEquals(46, YoldaFuelLocal.plate("Kahramanmaraş"));
		assertEquals(81, YoldaFuelLocal.plate("Düzce"));
		assertEquals(0, YoldaFuelLocal.plate("Berlin"));
	}

	@Test
	public void tersArama() throws Exception {
		String[] w = YoldaFuelLocal.parseReverse("{\"features\":[{\"properties\":{\"state\":\"Ankara\",\"county\":\"Çankaya\"}}]}");
		assertEquals("Ankara", w[0]);
		assertEquals("Çankaya", w[1]);
		assertNull(YoldaFuelLocal.parseReverse("{\"features\":[]}"));
		// gerçek yanıt (1 Oca 2027): ilçe "city", mahalle "district" alanında
		w = YoldaFuelLocal.parseReverse("{\"features\":[{\"properties\":{\"state\":\"İstanbul\",\"city\":\"Beşiktaş\",\"district\":\"Yıldız\"}}]}");
		assertEquals("Beşiktaş", w[1]);
	}

	@Test
	public void opetIlceFiyati() throws Exception {
		String js = "[{\"provinceName\":\"ANKARA\",\"districtName\":\"AKYURT\",\"prices\":["
				+ "{\"productName\":\"Kurşunsuz Benzin 95\",\"amount\":72.24},{\"productName\":\"Motorin UltraForce\",\"amount\":96.38},"
				+ "{\"productName\":\"Motorin EcoForce\",\"amount\":96.30}]},"
				+ "{\"provinceName\":\"ANKARA\",\"districtName\":\"ÇANKAYA\",\"prices\":["
				+ "{\"productName\":\"Kurşunsuz Benzin 95\",\"amount\":72.10},{\"productName\":\"Motorin EcoForce\",\"amount\":96.20}]}]";
		YoldaFuelLocal.Local l = YoldaFuelLocal.parseOpet(js, "Çankaya");
		assertEquals("Çankaya", l.district());
		assertEquals("Ankara", l.province());
		assertEquals(72.10, l.gasoline(), 1e-9);
		assertEquals(96.20, l.diesel(), 1e-9);
		YoldaFuelLocal.Local f = YoldaFuelLocal.parseOpet(js, "Yok"); // ilçe de merkez de yoksa ilk fiyat, ilçe adı yazılmadan
		assertEquals("", f.district());
		assertEquals(96.30, f.diesel(), 1e-9); // standart (EcoForce) motorin
		assertNull(YoldaFuelLocal.parseOpet("[]", null));
	}

	/** Opet İstanbul'u iki kayıtta tutuyor; bulunamayan ilçe yerine "Adalar" yazılıyordu. */
	@Test
	public void istanbulYakalari() throws Exception {
		String asia = "[{\"provinceName\":\"İSTANBUL ANADOLU\",\"districtName\":\"ADALAR\",\"prices\":[{\"productName\":\"Kurşunsuz Benzin 95\",\"amount\":77.28}]},"
				+ "{\"provinceName\":\"İSTANBUL ANADOLU\",\"districtName\":\"ANADOLU_Y_MERKEZ\",\"prices\":[{\"productName\":\"Kurşunsuz Benzin 95\",\"amount\":77.30}]}]",
				europe = "[{\"provinceName\":\"İSTANBUL AVRUPA\",\"districtName\":\"BEŞİKTAŞ\",\"prices\":[{\"productName\":\"Kurşunsuz Benzin 95\",\"amount\":77.43}]},"
						+ "{\"provinceName\":\"İSTANBUL AVRUPA\",\"districtName\":\"EYÜPSULTAN\",\"prices\":[{\"productName\":\"Kurşunsuz Benzin 95\",\"amount\":77.44}]}]";
		org.junit.Assert.assertFalse(YoldaFuelLocal.covers(asia, "Beşiktaş"));
		org.junit.Assert.assertTrue(YoldaFuelLocal.covers(europe, "Beşiktaş"));
		assertEquals("Eyüpsultan", YoldaFuelLocal.parseOpet(europe, "Eyüp").district());
		YoldaFuelLocal.Local l = YoldaFuelLocal.parseOpet(asia, "Beşiktaş");
		assertEquals("", l.district());
		assertEquals("İstanbul", l.province());
		assertEquals(77.30, l.gasoline(), 1e-9); // merkez fiyatı
		org.junit.Assert.assertFalse(YoldaFuelLocal.covers(asia, ""));
	}
}
