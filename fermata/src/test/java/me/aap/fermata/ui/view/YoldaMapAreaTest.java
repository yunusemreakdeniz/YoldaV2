package me.aap.fermata.ui.view;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.util.List;
import java.util.Set;

/** İndirilen haritalar: veri kaynağının sınırı, ortak kareler, eski tek bölgeden geçiş. */
public class YoldaMapAreaTest {
	@Rule
	public TemporaryFolder tmp = new TemporaryFolder();

	/** Haritadaki hız levhası: rakamı dönüş kutusuna değiyorsa çizilmez, açıkta tam görünür. */
	@Test
	public void levhaKutununAltindaYarimKalmaz() {
		List<float[]> box = List.of(new float[]{200, 10, 580, 140});
		assertTrue(YoldaMap.inside(box, 585, 118, 10)); // ortası dışarıda ama rakam altta
		assertTrue(YoldaMap.inside(box, 400, 60, 10));
		org.junit.Assert.assertFalse(YoldaMap.inside(box, 600, 118, 10));
		org.junit.Assert.assertFalse(YoldaMap.inside(box, 400, 160, 10));
	}

	/** Üst üste gelen işaretler: iğnenin altındaki levha yarım çizilmez, yeri olan çizilir ve yer tutar. */
	@Test
	public void ustUsteIsaretNoktaOlur() {
		List<float[]> busy = new java.util.ArrayList<>(List.of(new float[]{100, 100, 14}));
		org.junit.Assert.assertFalse(YoldaMap.roomy(busy, 115, 105, 16, 5));
		assertEquals("sığmayan yer tutmaz", 1, busy.size());
		assertTrue("kenarı azıcık binen", YoldaMap.roomy(busy, 126, 100, 16, 5));
		org.junit.Assert.assertFalse("konan da yer tutar", YoldaMap.roomy(busy, 140, 100, 16, 5));
		assertTrue(YoldaMap.roomy(busy, 180, 100, 16, 5));
	}

	/** Çalan ekranının üst yazısı: yer varsa geniş, dar telefonda harf arası kapanır. */
	@Test
	public void ustYaziDugmeyeDegmez() {
		assertEquals(.14f, YoldaNowPlaying.labelAir(50, 84, 110, 16), 0);
		assertEquals(.02f, YoldaNowPlaying.labelAir(50, 84, 72, 16), 0);
		assertEquals("çok dar", -.03f, YoldaNowPlaying.labelAir(66, 84, 72, 16), 0);
	}

	/** Dokunulan işaretin baloncuğu: önce üstünde; orası doluysa başka yanında, düğmelere hiç binmez. */
	@Test
	public void isaretBaloncugu() {
		java.util.List<float[]> none = new java.util.ArrayList<>(), top = java.util.List.of(new float[]{0, 0, 800, 190});
		assertArrayEquals(new float[]{400, 150}, YoldaMap.beside(none, none, 400, 200, 80, 28, 22, 6, 800, 480), .1f);
		assertArrayEquals("üstte kart: altına", new float[]{400, 250}, YoldaMap.beside(top, none, 400, 200, 80, 28, 22, 6, 800, 480), .1f);
		assertArrayEquals("kenarda kayar", new float[]{90, 150}, YoldaMap.beside(none, none, 50, 200, 80, 28, 22, 6, 800, 480), .1f);
		assertArrayEquals("süre baloncuğu yumuşak engel", new float[]{400, 250}, YoldaMap.beside(none, top, 400, 200, 80, 28, 22, 6, 800, 480), .1f);
	}

	/** YouTube kartı: resmin kendi yazısı adın arkasından okunmasın, buz adın bittiği yere kadar sürer. */
	@Test
	public void buzAdinSonunaKadar() {
		assertEquals("kısa ad", 420, YoldaStage.frostEnd(300, 1000), .1f);
		assertEquals(560, YoldaStage.frostEnd(560, 1000), .1f);
		assertEquals("yüz açık kalır", 620, YoldaStage.frostEnd(900, 1000), .1f);
	}

	@Test
	public void bolgeSinirinIcinde() {
		for (double lat : new double[]{36, 38.4, 41, 42})
			for (int km : YoldaMapArea.SIZES) {
				int n = YoldaVector.around(lat, 30, km).size();
				assertTrue(lat + "°, " + km + " km: " + n + " kare", n <= YoldaMapArea.MAX_TILES);
			}
		assertEquals("daha büyüğü istense de sınır aşılmaz", YoldaMapArea.MAX_TILES, YoldaMapArea.tiles(39, 30, 90).size());
		assertTrue("aynı anda en çok 4 istek", YoldaMapArea.WORKERS <= 4);
		assertTrue(YoldaMapArea.MAX_BYTES <= 50_000_000L);
	}

	@Test
	public void ortakKarelerBirKezSayilir() {
		YoldaMapArea.Area a = area("a", 41.0, 29.0), b = area("b", 41.05, 29.0);
		Set<Long> one = YoldaMapArea.tiles(List.of(a)), two = YoldaMapArea.tiles(List.of(a, b));
		assertTrue(two.containsAll(one));
		assertTrue(two.size() < 2 * one.size());
		assertTrue(YoldaMapArea.tiles(List.of()).isEmpty());
	}

	private static YoldaMapArea.Area area(String id, double lat, double lon) {
		return new YoldaMapArea.Area(id, id, lat, lon, 10, 0, 0, true);
	}

	@Test
	public void eskiBolgeninYeriKarelerinden() throws Exception {
		File root = tmp.getRoot();
		for (long k : YoldaVector.around(39.92, 32.85, 10)) {
			File f = YoldaMapArea.file(root, (int) (k >>> 48), (int) ((k >>> 24) & 0xFFFFFF), (int) (k & 0xFFFFFF));
			assertTrue(f.getParentFile().isDirectory() || f.getParentFile().mkdirs());
			assertTrue(f.createNewFile());
		}
		YoldaMapArea.Area a = YoldaMapArea.old(root, 50, 5, 7);
		assertNotNull(a);
		assertEquals(39.92, a.lat(), .02);
		assertEquals(32.85, a.lon(), .02);
		assertEquals("50 km artık yok", 40, a.km());
		assertNull(YoldaMapArea.old(new File(root, "yok"), 25, 5, 7));
	}

	/** Süre baloncuğu radarı örtmez: kendi yeri doluysa yanına konur, açık haritada yer yoksa null. */
	@Test
	public void baloncukRadariOrtmez() {
		java.util.List<float[]> cam = new java.util.ArrayList<>();
		cam.add(new float[]{185, 185, 215, 215});
		float[] at = YoldaMap.clear(cam, 200, 200, 40, 14, 2, 0, 400, 400, 1);
		assertNotNull(at);
		org.junit.Assert.assertFalse(YoldaMap.hits(cam, at[0], at[1], 40, 14, 2));
		assertTrue(YoldaMap.hits(cam, 200, 200, 40, 14, 2));
		cam.add(new float[]{0, 0, 400, 400});
		assertNull(YoldaMap.clear(cam, 200, 200, 40, 14, 2, 0, 400, 400, 1));
		org.junit.Assert.assertArrayEquals("hiç yer yoksa kendi yerinde", new float[]{200, 200}, YoldaMap.clear(cam, 200, 200, 40, 14, 2, 100, 300, 300), .01f);
	}

	/** Alta sığmayan satır: ucu görünen gizlenir, okunacak kadarı görünen ya da tam sığan kalır. */
	@Test
	public void yarimSatir() {
		assertTrue("ucu görünüyor", YoldaRowScroll.sliver(80, 105, 90, 48));
		org.junit.Assert.assertFalse("tam sığıyor", YoldaRowScroll.sliver(80, 105, 105, 48));
		org.junit.Assert.assertFalse("çoğu görünüyor", YoldaRowScroll.sliver(110, 170, 160, 48));
		org.junit.Assert.assertFalse("neredeyse sığıyor", YoldaRowScroll.sliver(80, 105, 102, 48));
		org.junit.Assert.assertFalse("tümü aşağıda", YoldaRowScroll.sliver(110, 170, 100, 48));
	}

	/** Uzağa kayan süre baloncuğu yoluna bağlanır, yolunun üstünde duran bağlanmaz. */
	@Test
	public void baloncukCizgisi() {
		float[] r = {100, 100, 180, 128};
		org.junit.Assert.assertNull(YoldaMap.leader(r, 140, 114, 12));
		org.junit.Assert.assertNull(YoldaMap.leader(r, 140, 138, 12));
		org.junit.Assert.assertArrayEquals(new float[]{166, 114}, YoldaMap.leader(r, 260, 150, 12), .01f);
		org.junit.Assert.assertArrayEquals(new float[]{114, 114}, YoldaMap.leader(r, 40, 114, 12), .01f);
		org.junit.Assert.assertArrayEquals(new float[]{150, 114}, YoldaMap.leader(r, 150, 200, 12), .01f);
	}

	/** Araç oku üstteki soruyla alttaki düğmelerin arasında. */
	@Test
	public void aracinYeri() {
		org.junit.Assert.assertEquals(355, YoldaMap.clampCar(355, 480, 0, 0, 30), .01f);
		org.junit.Assert.assertEquals(325, YoldaMap.clampCar(355, 480, 0, 125, 30), .01f);
		org.junit.Assert.assertEquals(380, YoldaMap.clampCar(355, 480, 350, 65, 30), .01f);
		org.junit.Assert.assertEquals(375, YoldaMap.clampCar(355, 480, 350, 80, 30), .01f);
	}
}
