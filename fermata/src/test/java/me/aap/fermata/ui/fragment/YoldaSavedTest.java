package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

/** Kayıtlı yerler: saklama, aynı yer / aynı ad, söyleyişten bulma; varış mesajı. */
public class YoldaSavedTest {
	private static YoldaSaved.Place p(String n, String d) {
		return new YoldaSaved.Place(n, d, "");
	}

	@Test
	public void saklanirVeOkunur() {
		List<YoldaSaved.Place> l = YoldaSaved.put(new ArrayList<>(), new YoldaSaved.Place("  Annem  ", "39.900000,32.800000", "Çınar Sokağı 4"));
		l = YoldaSaved.put(l, p("Yazlık", "38.2,26.3"));
		l = YoldaSaved.decode(YoldaSaved.encode(l));
		assertEquals(2, l.size());
		assertEquals("Yazlık", l.get(0).name());
		assertEquals(new YoldaSaved.Place("Annem", "39.900000,32.800000", "Çınar Sokağı 4"), l.get(1));
		assertTrue(YoldaSaved.decode("bozuk").isEmpty());
		assertTrue(YoldaSaved.decode(null).isEmpty());
	}

	@Test
	public void ayniYerVeAyniAdTekKayit() {
		List<YoldaSaved.Place> l = List.of(p("Annem", "39.900000,32.800000"), p("Okul", "39.95,32.85"));
		List<YoldaSaved.Place> r = YoldaSaved.put(l, p("Annemler", "39.900010,32.800010"));
		assertEquals(2, r.size());
		assertEquals("Ad değişir, sıra korunur", "Annemler", r.get(0).name());
		r = YoldaSaved.put(l, p("okul", "40.1,33"));
		assertEquals(2, r.size());
		assertEquals("40.1,33", r.get(1).dest());
		assertEquals(l, YoldaSaved.put(l, p("  ", "1,1")));
		assertEquals(1, YoldaSaved.drop(l, "39.95,32.85").size());
		assertEquals("Okul", YoldaSaved.find(l, "39.950010,32.850000").name());
		assertNull(YoldaSaved.find(l, "39.96,32.85"));
		assertNull(YoldaSaved.find(l, null));
		List<YoldaSaved.Place> many = new ArrayList<>();
		for (int i = 0; i < 40; i++) many = YoldaSaved.put(many, p("Yer " + i, (30 + i) + ",30"));
		assertEquals(YoldaSaved.MAX, many.size());
	}

	@Test
	public void soylenenYerBulunur() {
		List<YoldaSaved.Place> l = List.of(p("Annem", "1,1"), p("Yazlık", "2,2"), p("Ada", "3,3"), p("Ömer'in yeri", "4,4"));
		for (String s : new String[]{"annem", "Annemler", "annemin evi", "annemlerin evi"}) assertEquals(s, "Annem", YoldaSaved.said(l, s).name());
		for (String s : new String[]{"yazlık", "yazlığ"}) assertEquals(s, "Yazlık", YoldaSaved.said(l, s).name());
		assertEquals("Ömer'in yeri", YoldaSaved.said(l, "ömer'in yeri").name());
		for (String s : new String[]{"adana", "adalar", "annemarie", "kızılay", "", "yazlıkçılar"}) assertNull(s, YoldaSaved.said(l, s));
		assertNull(YoldaSaved.said(l, null));
	}

	@Test
	public void varisMesaji() {
		assertEquals("Yoldayım, 14:32 gibi varırım. Hedef: Annem. 84 km kaldı.", YoldaArrive.text("Annem", "14:32", "84 km", false));
		assertEquals("Yoldayım, 14:32 gibi varırım. 84 km kaldı.", YoldaArrive.text("Seçilen yer", "14:32", "84 km", false));
		assertEquals("Vardım: Annem", YoldaArrive.text("Annem", "14:32", "0 m", true));
		assertEquals("Vardım", YoldaArrive.text("", "14:32", "0 m", true));
	}

	@Test
	public void onerilerdeSiralama() {
		List<YoldaPlaceSuggest.Suggestion> l = YoldaPlaceSuggest.local("an", List.of("Ankara Kalesi"), "Anıttepe", null, List.of(p("Annem", "1,1"), p("Okul", "2,2")));
		assertEquals("Ev", l.get(0).title());
		assertEquals("Annem", l.get(1).title());
		assertEquals("Ankara Kalesi", l.get(2).title());
		assertEquals(3, l.size());
	}
}
