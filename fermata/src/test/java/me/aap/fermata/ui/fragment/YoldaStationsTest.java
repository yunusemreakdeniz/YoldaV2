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
	public void komsu() {
		List<String> l = List.of("a", "b", "c");
		assertEquals("c", YoldaStations.neighbour(l, "b", 1, ID));
		assertEquals("a", YoldaStations.neighbour(l, "c", 1, ID));
		assertEquals("c", YoldaStations.neighbour(l, "a", -1, ID));
		assertNull(YoldaStations.neighbour(l, "yok", 1, ID));
		assertNull(YoldaStations.neighbour(List.of("a"), "a", 1, ID));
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
