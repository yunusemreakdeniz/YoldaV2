package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.List;

/** Yol tehlikesi uyarıları: yön, mesafe, bir kez uyarma, buzlanma ve keskin viraj. */
public class YoldaHazardsTest {
	// kuzeye giderken (yön 0) önde ~200 m'de kasis, arkada hemzemin geçit
	private static final double LA = 39.9, LO = 32.8, M = 1 / 111_320.0;
	private final List<YoldaHazards.Hazard> list = List.of(
			new YoldaHazards.Hazard(1, LA + 140 * M, LO, 'b'),
			new YoldaHazards.Hazard(2, LA - 200 * M, LO, 'l'),
			new YoldaHazards.Hazard(3, LA + 250 * M, LO, 'i'));

	@Test
	public void ondekiBirKezUyarilir() {
		YoldaHazards.Memory mem = new YoldaHazards.Memory();
		YoldaHazards.Hazard h = YoldaHazards.next(LA, LO, 0, 50, list, YoldaHazards.KINDS, false, mem, 1000);
		assertNotNull(h);
		assertEquals('b', h.kind());
		assertNull(YoldaHazards.next(LA, LO, 0, 50, list, YoldaHazards.KINDS, false, mem, 2000)); // bir kez
		assertNull(YoldaHazards.next(LA, LO, 180, 50, list.subList(0, 1), YoldaHazards.KINDS, false,
				new YoldaHazards.Memory(), 0)); // arkada kalan uyarılmaz
	}

	@Test
	public void kapaliTurVeBuzlanma() {
		assertNull(YoldaHazards.next(LA, LO, 0, 50, list.subList(0, 1), "l", false, new YoldaHazards.Memory(), 0));
		// köprü yalnız soğukta; 50 km/s'de köprü 300 m içinde
		YoldaHazards.Hazard h = YoldaHazards.next(LA, LO, 0, 50, list.subList(2, 3), YoldaHazards.KINDS, true,
				new YoldaHazards.Memory(), 0);
		assertNotNull(h);
		assertNull(YoldaHazards.next(LA, LO, 0, 50, list.subList(2, 3), YoldaHazards.KINDS, false, new YoldaHazards.Memory(), 0));
		assertEquals("250 metre sonra köprü, buzlanma olabilir", YoldaHazards.text('i', 252));
		assertEquals("Dikkat, kasis", YoldaHazards.text('b', 90));
	}

	/** Haritada köprü parça parça: hangi hızla geçilirse geçilsin bütün viyadük boyunca tek uyarı. */
	@Test
	public void parcaliKopruBirKezSoylenir() {
		List<YoldaHazards.Hazard> l = new java.util.ArrayList<>();
		for (int i = 0; i < 20; i++) {
			l.add(new YoldaHazards.Hazard(i * 8L + 5, LA + (600 + i * 50) * M, LO, 'i', 0));
			l.add(new YoldaHazards.Hazard(i * 8L + 6, LA + (650 + i * 50) * M, LO, 'i', 0));
		}
		for (int kmh : new int[]{20, 50, 120}) {
			YoldaHazards.Memory mem = new YoldaHazards.Memory();
			int n = 0;
			double step = kmh / 3.6;
			for (int s = 0; s * step < 2000; s++)
				if (YoldaHazards.next(LA + s * step * M, LO, 0, kmh, l, YoldaHazards.KINDS, true, mem, s * 1000L) != null) n++;
			assertEquals(kmh + " km/sa", 1, n);
		}
	}

	@Test
	public void baskaYolunKoprusuSayilmaz() {
		// yolumun üstünden geçen köprü (doğu-batı) ve 150 m yandaki yolun köprüsü
		assertNull(YoldaHazards.next(LA, LO, 0, 100, List.of(new YoldaHazards.Hazard(5, LA + 300 * M, LO + 15 * M, 'i', 90)), YoldaHazards.KINDS, true, new YoldaHazards.Memory(), 0));
		assertNull(YoldaHazards.next(LA, LO, 0, 100, List.of(new YoldaHazards.Hazard(5, LA + 300 * M, LO + 150 / .767 * M, 'i', 0)), YoldaHazards.KINDS, true, new YoldaHazards.Memory(), 0));
		// karşı yönden çizilmiş ama benim yolumdaki köprü sayılır
		assertNotNull(YoldaHazards.next(LA, LO, 0, 100, List.of(new YoldaHazards.Hazard(5, LA + 300 * M, LO, 'i', 180)), YoldaHazards.KINDS, true, new YoldaHazards.Memory(), 0));
	}

	/** Ayrı türler üst üste binmez; hemzemin geçit beklemez, bekleyen uyarı kaybolmaz. */
	@Test
	public void uyarilarUstUsteBinmez() {
		YoldaHazards.Memory mem = new YoldaHazards.Memory();
		List<YoldaHazards.Hazard> l = List.of(new YoldaHazards.Hazard(1, LA + 100 * M, LO, 'b'), new YoldaHazards.Hazard(5, LA + 280 * M, LO, 't', 0),
				new YoldaHazards.Hazard(9, LA + 350 * M, LO, 'l'));
		assertEquals('b', YoldaHazards.next(LA, LO, 0, 50, l, "bt", false, mem, 0).kind());
		assertNull(YoldaHazards.next(LA, LO, 0, 50, l, "bt", false, mem, 2000));
		assertEquals('l', YoldaHazards.next(LA, LO, 0, 50, l, "btl", false, mem, 3000).kind());
		assertEquals('t', YoldaHazards.next(LA, LO, 0, 50, l, "btl", false, mem, 11000).kind());
	}

	@Test
	public void keskinViraj() {
		// 300 m kuzeye, sonra 300 m doğuya: 90 derecelik dönüş
		double[] pts = {LA, LO, LA + 150 * M, LO, LA + 300 * M, LO, LA + 300 * M, LO + 150 * M / Math.cos(Math.toRadians(LA)),
				LA + 300 * M, LO + 300 * M / Math.cos(Math.toRadians(LA))};
		List<YoldaHazards.Hazard> c = YoldaHazards.curves(7, pts);
		assertEquals(1, c.size());
		assertEquals('c', c.get(0).kind());
		assertTrue(c.get(0).id() < 0);
		// düz yol: viraj yok
		assertTrue(YoldaHazards.curves(8, new double[]{LA, LO, LA + 100 * M, LO, LA + 200 * M, LO}).isEmpty());
	}
}
