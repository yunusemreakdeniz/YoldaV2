package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Maps yönlendirme bildirimini okuma: mesafe, sokak, varış satırı, adım ilerlemesi, varış sözleri. */
public class YoldaMapsNavTest {

	@Test
	public void mesafeBaslikta() {
		YoldaMapsNav.Parsed p = YoldaMapsNav.parse("300 m", "Atatürk Caddesi'ne sağa dönün", "18 dk · 12 km · Varış 14:32", null);
		assertNotNull(p);
		assertEquals("300 m", p.dist());
		assertEquals(300, p.meters());
		assertEquals("Atatürk Caddesi'ne sağa dönün", p.street());
		assertEquals("18 dk · 12 km · Varış 14:32", p.eta());
	}

	@Test
	public void darBoslukluMesafe() {
		// yeni Android sayı ile birim arasına dar bölünmez boşluk (U+202F) ya da ince boşluk koyabiliyor
		YoldaMapsNav.Parsed p = YoldaMapsNav.parse("250\u202Fm", "\u2068Atatürk Blv.\u2069 yönünde sola dönün", null, null);
		assertNotNull(p);
		assertEquals("250 m", p.dist());
		assertEquals(250, p.meters());
		assertEquals("Atatürk Blv. yönünde sola dönün", p.street());
		YoldaMapsNav.Parsed q = YoldaMapsNav.parse("Sağa dönün", "1,2\u2009km", null, null);
		assertNotNull(q);
		assertEquals(1200, q.meters());
	}

	@Test
	public void mesafeYazida() {
		YoldaMapsNav.Parsed p = YoldaMapsNav.parse("Kennedy Caddesi'ne sola dönün", "1,4 km", "9 dk · varış 14:32", null);
		assertNotNull(p);
		assertEquals("1,4 km", p.dist());
		assertEquals(1400, p.meters());
		assertEquals("Kennedy Caddesi'ne sola dönün", p.street());
		assertEquals("9 dk · varış 14:32", p.eta());
	}

	@Test
	public void mesafeVeYonAyniSatirda() {
		YoldaMapsNav.Parsed p = YoldaMapsNav.parse("250 m · Bağdat Caddesi'ne sağa dönün", "12 dk · 5,2 km", null, null);
		assertNotNull(p);
		assertEquals(250, p.meters());
		assertEquals("Bağdat Caddesi'ne sağa dönün", p.street());
		assertEquals("12 dk · 5,2 km", p.eta());
	}

	@Test
	public void ingilizceBirimler() {
		assertEquals(805, YoldaMapsNav.meters("0.5 mi"));
		assertEquals(152, YoldaMapsNav.meters("500 ft"));
		assertEquals(2300, YoldaMapsNav.meters("2.3 km"));
		assertEquals(-1, YoldaMapsNav.meters("sağa dönün"));
		YoldaMapsNav.Parsed p = YoldaMapsNav.parse("500 ft", "Turn right onto Main St", "12 min · 14:32 ETA", null);
		assertNotNull(p);
		assertEquals("500 ft", p.dist());
		assertEquals("Turn right onto Main St", p.street());
		assertEquals("12 min · 14:32 ETA", p.eta());
	}

	@Test
	public void mesafeYoksaOkunmaz() {
		assertNull(YoldaMapsNav.parse("Rota yeniden hesaplanıyor", "Google Maps", null, null));
		assertNull(YoldaMapsNav.parse(null, null, null, null));
		assertNull(YoldaMapsNav.parse("Konum paylaşılıyor", "3 kişiyle", null, null));
	}

	@Test
	public void gorunmezKarakterlerTemizlenir() {
		YoldaMapsNav.Parsed p = YoldaMapsNav.parse("⁨300 m⁩", "Sola dönün", null, null);
		assertNotNull(p);
		assertEquals("300 m", p.dist());
		assertEquals(300, p.meters());
		assertNull(p.eta());
	}

	@Test
	public void mesafeParcalari() {
		assertEquals("1,4", YoldaMapsNav.distParts("1,4 km")[0]);
		assertEquals("km", YoldaMapsNav.distParts("1,4 km")[1]);
		assertEquals("", YoldaMapsNav.distParts("300")[1]);
		assertEquals("300 m", YoldaMapsNav.normDist("300m"));
		assertEquals("300 m", YoldaMapsNav.normDist("300 metre"));
	}

	@Test
	public void yaklasmaVeIlerleme() {
		assertTrue(YoldaMapsNav.near(80));
		assertTrue(YoldaMapsNav.near(100));
		assertFalse(YoldaMapsNav.near(101));
		assertFalse(YoldaMapsNav.near(-1));
		assertEquals(0.733f, YoldaMapsNav.progress(80, 300), 0.01f); // tasarım: 300 m'lik adımın 80 m'si kaldı
		assertEquals(0.2f, YoldaMapsNav.progress(80, 0), 0.01f); // adım başı bilinmiyor: son 100 m
		assertEquals(1f, YoldaMapsNav.progress(0, 300), 0.001f);
		assertEquals(0f, YoldaMapsNav.progress(400, 300), 0.001f);
	}

	@Test
	public void adimBasi() {
		assertEquals(300, YoldaMapsNav.nextStepStart(null, -1, "Sağa dönün", 300));
		assertEquals(300, YoldaMapsNav.nextStepStart("Sağa dönün", 300, "Sağa dönün", 120)); // aynı adım
		assertEquals(1400, YoldaMapsNav.nextStepStart("Sağa dönün", 300, "Sola dönün", 1400)); // yeni adım
		assertEquals(500, YoldaMapsNav.nextStepStart("Sağa dönün", 300, "Sağa dönün", 500)); // rota değişti
	}

	@Test
	public void varisSozleri() {
		assertTrue(YoldaMapsNav.isArrivalText("Vardınız"));
		assertTrue(YoldaMapsNav.isArrivalText("Hedefinize ulaştınız"));
		assertTrue(YoldaMapsNav.isArrivalText("You have arrived"));
		assertFalse(YoldaMapsNav.isArrivalText("300 m"));
		assertFalse(YoldaMapsNav.isArrivalText(null));
	}

	@Test
	public void cikisDugmesi() {
		assertTrue(YoldaMapsNav.isExitText("Çık"));
		assertTrue(YoldaMapsNav.isExitText("Exit navigation"));
		assertFalse(YoldaMapsNav.isExitText("Sesi kapat"));
	}

	@Test
	public void donusYonu() {
		assertEquals(1, YoldaMapsNav.turnOf("Atatürk Caddesi'ne sağa dönün"));
		assertEquals(-1, YoldaMapsNav.turnOf("Kennedy Caddesi'ne sola dönün"));
		assertEquals(0, YoldaMapsNav.turnOf("Düz devam edin"));
		assertEquals(1, YoldaMapsNav.turnOf("Turn right onto Main St"));
	}
}
