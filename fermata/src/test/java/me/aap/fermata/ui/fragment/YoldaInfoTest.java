package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import java.util.List;

/** Bilgi kartları: TCMB kurları, altın, namaz vakitleri, RSS haberleri ve sesli komutlar. */
public class YoldaInfoTest {
	@Test
	public void tcmbKurlari() {
		String xml = "<Tarih_Date><Currency CrossOrder=\"0\" Kod=\"USD\" CurrencyCode=\"USD\"><Unit>1</Unit><Isim>ABD DOLARI</Isim>"
				+ "<CurrencyName>US DOLLAR</CurrencyName><ForexBuying>34.4848</ForexBuying><ForexSelling>34.5469</ForexSelling></Currency>"
				+ "<Currency CrossOrder=\"9\" Kod=\"JPY\" CurrencyCode=\"JPY\"><Unit>100</Unit><Isim>JAPON YENİ</Isim>"
				+ "<ForexBuying>22.1</ForexBuying><ForexSelling>22.3</ForexSelling></Currency>"
				+ "<Currency CrossOrder=\"9\" Kod=\"EUR\" CurrencyCode=\"EUR\"><Unit>1</Unit><Isim>EURO</Isim>"
				+ "<ForexBuying>37.0</ForexBuying><ForexSelling>37.1</ForexSelling></Currency></Tarih_Date>";
		List<YoldaInfo.Rate> l = YoldaInfo.parseTcmb(xml);
		assertEquals(2, l.size()); // yalnız dolar, euro, sterlin
		assertEquals("Dolar", l.get(0).name());
		assertEquals(34.5469, l.get(0).sell(), 1e-9);
		assertEquals("Euro", l.get(1).name());
	}

	@Test
	public void altinVeSayiBicimi() throws Exception {
		assertEquals(2950.12, YoldaInfo.trNum("2.950,12"), 1e-9);
		assertEquals(34.5, YoldaInfo.trNum("34.5"), 1e-9);
		assertEquals(4800, YoldaInfo.trNum("4.800"), 1e-9);
		assertEquals(34.5469, YoldaInfo.trNum("34.5469"), 1e-9);
		String js = "{\"gram-altin\":{\"Alış\":\"2.950,12\",\"Satış\":\"2.951,40\"},\"ceyrek-altin\":{\"Alış\":\"4.800\",\"Satış\":\"4.900,5\"}}";
		List<YoldaInfo.Rate> l = YoldaInfo.parseGold(js);
		assertEquals(2, l.size());
		assertEquals("Gram altın", l.get(0).name());
		assertEquals(2951.40, l.get(0).sell(), 1e-9);
		assertEquals("2.951 ₺", YoldaInfo.money(2951.4));
		assertEquals("34,55 ₺", YoldaInfo.money(34.5469));
	}

	/** TCMB alınamayınca dövizler Truncgil'den (24 Ara: tcmb.gov.tr sertifika zinciri bozuldu). */
	@Test
	public void truncgilDovizYedegi() throws Exception {
		String js = "{\"Update_Date\":\"2026-12-24 04:45:02\",\"USD\":{\"Alış\":\"51,6117\",\"Tür\":\"Döviz\",\"Satış\":\"51,6461\"},"
				+ "\"EUR\":{\"Alış\":\"55,1472\",\"Satış\":\"55,2064\"},\"GBP\":{\"Alış\":\"65,9520\",\"Satış\":\"66,0283\"},"
				+ "\"gram-altin\":{\"Alış\":\"6.009,13\",\"Satış\":\"6.010,16\"}}";
		List<YoldaInfo.Rate> l = YoldaInfo.parseTruncgilFx(js);
		assertEquals(3, l.size());
		assertEquals("USD", l.get(0).code());
		assertEquals("Dolar", l.get(0).name());
		assertEquals(51.6461, l.get(0).sell(), 1e-9);
		assertEquals("Sterlin", l.get(2).name());
		assertEquals(1, YoldaInfo.parseGold(js).size()); // altın ayrı okunur, dövizle karışmaz
	}

	@Test
	public void namazVakitleri() throws Exception {
		String js = "{\"data\":{\"timings\":{\"Fajr\":\"05:58\",\"Sunrise\":\"07:28\",\"Dhuhr\":\"12:30\",\"Asr\":\"15:03\","
				+ "\"Maghrib\":\"17:22 (+03)\",\"Isha\":\"18:46\"}}}";
		List<YoldaInfo.Prayer> l = YoldaInfo.parsePrayer(js);
		assertEquals(6, l.size());
		assertEquals("Akşam", l.get(4).name());
		assertEquals("17:22", l.get(4).time());
		YoldaInfo.Prayer n = YoldaInfo.next(l, 16 * 60 + 10);
		assertEquals("Akşam", n.name());
		assertEquals("1 sa 12 dk", YoldaInfo.left(n, 16 * 60 + 10));
		assertEquals("İmsak", YoldaInfo.next(l, 23 * 60).name()); // gece: ertesi günün imsakı
		assertEquals("7 sa 58 dk", YoldaInfo.left(YoldaInfo.next(l, 22 * 60), 22 * 60));
	}

	@Test
	public void rssHaberleri() {
		String x = "<rss><channel><title>TRT</title><item><title><![CDATA[Son dakika: Deprem &amp; artçı]]></title>"
				+ "<link>https://x/1</link></item><item><title>İkinci haber</title><link><![CDATA[https://x/2]]></link></item>"
				+ "<item><title>  </title></item></channel></rss>";
		List<YoldaInfo.News> l = YoldaInfo.parseRss(x);
		assertEquals(2, l.size());
		assertEquals("Son dakika: Deprem & artçı", l.get(0).title());
		assertEquals("https://x/2", l.get(1).link());
		assertEquals("Son dakika: Deprem & artçı. İkinci haber", YoldaInfo.newsSpoken(l, 5));
	}

	@Test
	public void sesliKomutlar() {
		assertEquals(YoldaIntents.Kind.FX, YoldaIntents.parse("dolar kaç").kind());
		assertEquals("Dolar", YoldaIntents.parse("dolar kaç").arg());
		assertEquals("Gram altın", YoldaIntents.parse("gram altın ne kadar").arg());
		assertEquals("Çeyrek altın", YoldaIntents.parse("çeyrek altın kaç").arg());
		assertEquals(YoldaIntents.Kind.PRAYER, YoldaIntents.parse("akşam ezanı ne zaman").kind());
		assertEquals("Akşam", YoldaIntents.parse("akşam ezanı ne zaman").arg());
		assertNull(YoldaIntents.parse("namaz vakitleri").arg());
		assertEquals(YoldaIntents.Kind.NEWS, YoldaIntents.parse("haberleri oku").kind());
		assertEquals(YoldaIntents.Kind.NEWS, YoldaIntents.parse("son dakika").kind());
	}

	/** TCMB'nin göndermediği ara sertifika okunuyor, doğru sertifika ve süresi geçmemiş. */
	@Test
	public void tcmbAraSertifikasi() throws Exception {
		java.security.cert.X509Certificate c = (java.security.cert.X509Certificate) java.security.cert.CertificateFactory.getInstance("X.509")
				.generateCertificate(new java.io.ByteArrayInputStream(YoldaInfo.GEOTRUST_EV_RSA_CA_G2.getBytes(java.nio.charset.StandardCharsets.US_ASCII)));
		org.junit.Assert.assertTrue(c.getSubjectX500Principal().getName().contains("GeoTrust EV RSA CA G2"));
		org.junit.Assert.assertTrue(c.getIssuerX500Principal().getName().contains("DigiCert Global Root G2"));
		c.checkValidity();
		byte[] fp = java.security.MessageDigest.getInstance("SHA-256").digest(c.getEncoded());
		StringBuilder h = new StringBuilder();
		for (byte b : fp) h.append(String.format("%02X", b));
		org.junit.Assert.assertEquals("2D140F20B8A96E2B4D2F1CC5ACA5E5A1E7DC56A7491E510906960F38D2D21AEF", h.toString());
		org.junit.Assert.assertNotNull(YoldaInfo.tcmbSsl());
	}
}
