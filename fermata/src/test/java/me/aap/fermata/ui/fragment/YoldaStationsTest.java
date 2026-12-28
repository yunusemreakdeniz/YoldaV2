package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.List;
import java.util.function.Function;

public class YoldaStationsTest {
	private static final Function<String, String> ID = Function.identity();

	@Test
	public void favorilerOnde() {
		assertEquals(List.of("Kral", "TRT FM", "Power"), YoldaStations.merge(List.of("Kral"), List.of("TRT FM", "Kral", "Power"), "Power", ID));
		assertEquals(List.of("Net", "Kral"), YoldaStations.merge(List.of("Kral"), List.of(), "Net", ID));
	}

	@Test
	public void ayniIstasyonYerindeKalir() {
		Function<String, String> name = s -> s.substring(1);
		assertEquals(List.of("1a", "2b", "1c"), YoldaStations.place(List.of("1a", "1b", "1c", "3b"), "2b", name));
		assertEquals(List.of("2x", "1a"), YoldaStations.place(List.of("1a"), "2x", name));
	}

	@Test
	public void komsu() {
		List<String> l = List.of("a", "b", "c");
		assertEquals("c", YoldaStations.neighbour(l, "b", 1, ID));
		assertEquals("a", YoldaStations.neighbour(l, "c", 1, ID));
		assertEquals("c", YoldaStations.neighbour(l, "a", -1, ID));
		assertNull(YoldaStations.neighbour(l, "yok", 1, ID));
		assertNull(YoldaStations.neighbour(List.of("a"), "a", 1, ID));
	}

	@Test
	public void enCokDinlenenlerSaklanir() {
		List<String[]> l = YoldaStations.decode(YoldaStations.encode(List.of(new String[]{"Kral\tPop", "https://a/1", "", "Pop"}, new String[]{"TRT FM", "https://a/2", "https://l/2.png", ""})));
		assertEquals(2, l.size());
		assertEquals("Kral Pop", l.get(0)[0]);
		assertEquals("https://l/2.png", l.get(1)[2]);
		assertTrue(YoldaStations.decode("").isEmpty());
		assertEquals(YoldaStations.plain("Kral Pop"), YoldaStations.plain("KRAL POP FM"));
	}

	@Test
	public void adlarDuzgunYazilir() {
		String[][] t = {{"JOY TÜRK TURKEY", "Joy Türk"}, {"KRAL FM", "Kral FM"}, {"DamarTurk FM", "Damar Turk FM"}, {"Power POP", "Power Pop"},
				{"TRT FM", "TRT FM"}, {"Virgin Radio Türkiye", "Virgin Radio Türkiye"}, {"VIRGIN RADIO", "Virgin Radio"}, {"Radyo 7 (128 kbps)", "Radyo 7"},
				{"İSTANBUL FM", "İstanbul FM"}, {"90'lar", "90'lar"}, {"", ""}};
		for (String[] p : t) assertEquals(p[1], me.aap.fermata.ui.view.YoldaStationStrip.pretty(p[0]));
	}

	@Test
	public void turKisaYazilir() {
		assertEquals("Arabesk", me.aap.fermata.media.radio.RadioBrowser.genreOf("Kral FM", "arabesk,pop,turkish"));
		assertEquals("Pop", me.aap.fermata.media.radio.RadioBrowser.genreOf("Power POP", "rock,pop"));
		assertEquals("", me.aap.fermata.media.radio.RadioBrowser.genreOf("Radyo 7", null));
	}

	/** YouTube 440×210 dp'de videoyu durduruyor: sayfa hiçbir ana sayfa alanında o kadar küçük yerleşmez. */
	@Test
	public void kucukEkrandaSayfaKuculmez() {
		for (float[] s : new float[][]{{390, 160}, {300, 240}, {250, 140}, {900, 200}, {200, 500}}) {
			float k = me.aap.fermata.ui.view.YoldaPerch.zoom(s[0], s[1]);
			assertTrue((s[0] * k >= 639) && (s[1] * k >= 329));
		}
		assertEquals(1f, me.aap.fermata.ui.view.YoldaPerch.zoom(900, 420), 0f);
	}

	@Test
	public void siraNumarasiAtilir() {
		assertEquals("TRT Radyo 1", YoldaStations.noNumber("2. TRT Radyo 1", "TRT Radyo 1"));
		assertEquals("100. Yıl Radyosu", YoldaStations.noNumber("100. Yıl Radyosu", "100. Yıl Radyosu"));
		assertEquals("Radyo 7", YoldaStations.noNumber("Radyo 7", "Radyo 7"));
		assertNull(YoldaStations.noNumber(null, "x"));
	}

	/** Eski kayıtlarda telefondaki video "TV" diye duruyor: canlı sayılmaz. */
	@Test
	public void telefondakiVideoCanliDegil() {
		assertFalse(new YoldaPlayHistory.Entry("1", "VID", "TV", "content://media/external/video/media/5", 0, 0, 1).isLive());
		assertTrue(new YoldaPlayHistory.Entry("1", "TRT 1", "TV", "https://a/b.m3u8", 0, 0, 1).isLive());
	}
}
