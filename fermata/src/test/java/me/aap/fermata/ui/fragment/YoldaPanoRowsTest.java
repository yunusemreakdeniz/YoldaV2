package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.List;

/** Pano'nun dizilişi: her kart bir kez, satırlar dolu, boşluk yok. */
public class YoldaPanoRowsTest {
	@Test
	public void herKartBirKezVeSatirlarDolu() {
		for (int cols = 1; cols <= 3; cols++) for (int n = 0; n <= 40; n++) {
			int cards = 0;
			for (int[] r : YoldaDeckFragment.bentoRows(n, cols)) {
				int sum = 0;
				for (int s : r) {
					assertTrue(s > 0);
					sum += s;
				}
				assertEquals("Satır dolu: " + n + " kart, " + cols + " sütun", cols, sum);
				cards += r.length;
			}
			assertEquals(n, cards);
		}
	}

	@Test
	public void ilkKartGenis() {
		List<int[]> two = YoldaDeckFragment.bentoRows(10, 2), three = YoldaDeckFragment.bentoRows(16, 3);
		assertEquals(1, two.get(0).length);
		assertEquals(2, two.get(1).length);
		assertEquals(1, two.get(3).length);
		assertEquals(2, three.get(0)[0]);
		assertEquals("Karşı köşede", 2, three.get(3)[1]);
	}

	@Test
	public void kisaYazilarHerKartta() {
		for (YoldaDeck.Card c : new YoldaDeck().cards()) {
			assertTrue(c.type(), YoldaDeck.shortNote(c.type()).length() <= 16);
			if (YoldaDeck.RESUME.equals(c.type())) assertTrue("640x480: satır boş kalıyordu", YoldaDeck.tinyNote(c.type()).length() <= 9);
			assertTrue(c.type(), YoldaDeck.shortName(c).length() <= 11);
		}
	}
}
