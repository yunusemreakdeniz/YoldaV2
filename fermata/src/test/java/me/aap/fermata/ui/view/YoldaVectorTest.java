package me.aap.fermata.ui.view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Haritanın çizgi verisi: çözme, bina çatısı, yazıların yeri ve çizim sırası. */
public class YoldaVectorTest {
	private static void var(ByteArrayOutputStream o, long v) {
		while ((v & ~127L) != 0) {
			o.write((int) (v & 127) | 128);
			v >>>= 7;
		}
		o.write((int) v);
	}

	private static void part(ByteArrayOutputStream o, int field, byte[] b) {
		var(o, (field << 3) | 2);
		var(o, b.length);
		o.write(b, 0, b.length);
	}

	private static int zig(int n) {
		return (n << 1) ^ (n >> 31);
	}

	/** Tek özellikli katman: tag çiftleri ve halkalar / çizgiler. */
	private static byte[] layer(String name, int type, String[] tags, int[]... parts) {
		ByteArrayOutputStream l = new ByteArrayOutputStream(), f = new ByteArrayOutputStream(), t = new ByteArrayOutputStream(), g = new ByteArrayOutputStream();
		part(l, 1, name.getBytes(StandardCharsets.UTF_8));
		for (int i = 0; i < tags.length; i++) var(t, i / 2);
		part(f, 2, t.toByteArray());
		var(f, 3 << 3);
		var(f, type);
		int x = 0, y = 0;
		for (int[] p : parts) {
			for (int i = 0; i < p.length; i += 2) {
				if (i == 0) var(g, (1 << 3) | 1);
				else if (i == 2) var(g, ((long) (p.length / 2 - 1) << 3) | 2);
				var(g, zig(p[i] - x));
				var(g, zig(p[i + 1] - y));
				x = p[i];
				y = p[i + 1];
			}
			if (type == 3) var(g, (1 << 3) | 7);
		}
		part(f, 4, g.toByteArray());
		part(l, 2, f.toByteArray());
		for (int i = 0; i < tags.length; i += 2) part(l, 3, tags[i].getBytes(StandardCharsets.UTF_8));
		for (int i = 1; i < tags.length; i += 2) {
			ByteArrayOutputStream v = new ByteArrayOutputStream();
			if (tags[i].matches("\\d+")) {
				var(v, 5 << 3);
				var(v, Long.parseLong(tags[i]));
			} else part(v, 1, tags[i].getBytes(StandardCharsets.UTF_8));
			part(l, 4, v.toByteArray());
		}
		var(l, 5 << 3);
		var(l, 4096);
		ByteArrayOutputStream o = new ByteArrayOutputStream();
		part(o, 3, l.toByteArray());
		return o.toByteArray();
	}

	private static byte[] join(byte[]... all) {
		ByteArrayOutputStream o = new ByteArrayOutputStream();
		for (byte[] b : all) o.write(b, 0, b.length);
		return o.toByteArray();
	}

	@Test
	public void yolVeBinaCozulur() {
		YoldaVector.Tile t = YoldaVector.parse(join(
				layer("building", 3, new String[]{"render_height", "24"}, new int[]{100, 100, 500, 100, 500, 400, 100, 400}, new int[]{200, 200, 200, 300, 300, 300, 300, 200}),
				layer("transportation", 2, new String[]{"class", "motorway", "brunnel", "bridge", "ramp", "1"}, new int[]{0, 0, 4096, 4096}),
				layer("transportation", 2, new String[]{"class", "primary_construction"}, new int[]{0, 0, 90, 90}),
				layer("water", 3, new String[]{"class", "lake"}, new int[]{0, 0, 1000, 0, 1000, 1000})));
		assertEquals(1, t.blocks.size());
		assertEquals(24, t.blocks.get(0).height, .01);
		assertEquals("delik aynı binanın parçası", 2, t.blocks.get(0).ends.length);
		assertEquals("yapılan yol çizilmez", 1, t.lines.size());
		assertEquals(YoldaVector.MOTORWAY, t.lines.get(0).kind);
		assertEquals(1, t.lines.get(0).level);
		assertTrue(t.lines.get(0).ramp);
		assertEquals(YoldaVector.WATER, t.areas.get(0).kind);
		assertTrue(t.bytes > 0);
	}

	@Test
	public void bozukVeriCokertmez() {
		byte[] ok = layer("water", 3, new String[]{"class", "lake"}, new int[]{0, 0, 1000, 0, 1000, 1000});
		for (int i = 1; i < ok.length; i++) {
			try {
				YoldaVector.parse(java.util.Arrays.copyOf(ok, i));
			} catch (IllegalArgumentException expected) {
				continue;
			}
			fail("yarım veri kabul edildi: " + i);
		}
		assertTrue(YoldaVector.parse(new byte[0]).areas.isEmpty());
	}

	/** Çatının üçgenleri ayak izini tam örter (içe girintili bina). */
	@Test
	public void catiAyakIziniOrter() {
		YoldaVector.Tile t = YoldaVector.parse(layer("building", 3, new String[]{"render_height", "10"},
				new int[]{0, 0, 900, 0, 900, 300, 300, 300, 300, 600, 900, 600, 900, 900, 0, 900}));
		YoldaVector.Block b = t.blocks.get(0);
		short[] r = YoldaVector.roof(b);
		double sum = 0;
		for (int i = 0; i < r.length; i += 3) {
			short[] q = {b.pts[r[i] * 2], b.pts[r[i] * 2 + 1], b.pts[r[i + 1] * 2], b.pts[r[i + 1] * 2 + 1], b.pts[r[i + 2] * 2], b.pts[r[i + 2] * 2 + 1]};
			sum += Math.abs(YoldaVector.signed(q));
		}
		assertEquals((8 - 2) * 3, r.length);
		assertEquals(YoldaVector.signed(b.pts), sum, 1);
	}

	@Test
	public void yazilar() {
		YoldaVector.Tile t = YoldaVector.parse(join(
				layer("transportation_name", 2, new String[]{"class", "primary", "name", "Bağdat Caddesi", "ref", "D-100"}, new int[]{100, 100, 1100, 100, 1100, 1300}),
				layer("place", 1, new String[]{"class", "city", "name", "İstanbul", "rank", "1"}, new int[]{50, 60}),
				layer("place", 1, new String[]{"class", "city", "name", "Komşu", "rank", "1"}, new int[]{-50, 60}),
				layer("poi", 1, new String[]{"class", "atm", "name", "Banka", "rank", "1"}, new int[]{50, 60}),
				layer("poi", 1, new String[]{"class", "fuel", "name", "Opet", "rank", "9"}, new int[]{50, 60})));
		List<String> l = new ArrayList<>();
		for (YoldaVector.Label b : t.labels) l.add(b.text);
		assertEquals("önce şehir", "İstanbul", l.get(0));
		assertTrue(l.toString(), l.contains("Bağdat Cd.") && l.contains("D-100") && l.contains("Opet"));
		assertFalse("başka karenin yazısı", l.contains("Komşu"));
		assertFalse("kalabalık eden yerler", l.contains("Banka"));
		for (YoldaVector.Label b : t.labels) if (b.kind == YoldaVector.ROAD) {
			assertTrue("yazı düz parçada", (b.run > 900) && (Math.abs(b.dx * b.dy) < .01));
		}
		assertEquals("Moda Sk.", YoldaVector.brief("Moda Sokağı"));
		assertEquals("Atatürk Blv.", YoldaVector.brief("Atatürk Bulvarı"));
		YoldaVector.Label fuel = t.labels.get(l.indexOf("Opet"));
		assertTrue("benzinci sürerken de görünür", YoldaMapLabels.fits(fuel, 16.6, true));
		assertFalse(YoldaMapLabels.fits(fuel, 12, false));
	}

	/** Önemli yol üstte ve kalın; köprü en son çizilir; tünelin kenarı yok. */
	@Test
	public void cizimSirasi() {
		YoldaVector.Tile t = YoldaVector.parse(join(
				layer("transportation", 2, new String[]{"class", "motorway"}, new int[]{0, 0, 4096, 4096}),
				layer("transportation", 2, new String[]{"class", "minor"}, new int[]{0, 0, 4096, 0}),
				layer("transportation", 2, new String[]{"class", "minor", "brunnel", "bridge"}, new int[]{0, 0, 0, 4096}),
				layer("transportation", 2, new String[]{"class", "minor", "brunnel", "tunnel"}, new int[]{0, 0, 9, 4096})));
		List<String> log = new ArrayList<>();
		YoldaMapInk ink = new YoldaMapInk(0xFF4DA3FF, 0xFF0B1420, false);
		ink.draw(new YoldaMapInk.Pen() {
			@Override
			public void fill(YoldaVector.Shape s, int color) {
			}

			@Override
			public void line(YoldaVector.Shape s, int color, float w, float dash, boolean round) {
				log.add(s.kind + ":" + s.level);
			}

			@Override
			public void arrow(double x, double y, double dx, double dy, float l, float w, int color) {
				log.add("ok");
			}
		}, t, 16, 1, 2, .5f, new int[]{0, 0, 4096, 4096});
		assertEquals("[2:-1, 2:0, 7:0, 2:0, 7:0, 2:1, 2:1]", log.toString());
		for (int z = 13; z < 19; z++) {
			double m = Math.pow(2, z - 17);
			assertTrue(YoldaMapInk.width(YoldaVector.MOTORWAY, false, z, m, 2) > YoldaMapInk.width(YoldaVector.MINOR, false, z, m, 2));
			assertTrue(YoldaMapInk.width(YoldaVector.MINOR, false, z + 1, m * 2, 2) >= YoldaMapInk.width(YoldaVector.MINOR, false, z, m, 2));
		}
	}

	private static List<double[]> oklar(int zoom, byte[]... layers) {
		List<double[]> got = new ArrayList<>();
		new YoldaMapInk(0xFF4DA3FF, 0xFF0B1420, false).draw(new YoldaMapInk.Pen() {
			@Override
			public void fill(YoldaVector.Shape s, int color) {
			}

			@Override
			public void line(YoldaVector.Shape s, int color, float w, float dash, boolean round) {
			}

			@Override
			public void arrow(double x, double y, double dx, double dy, float l, float w, int color) {
				got.add(new double[]{x, y, dx, dy});
			}
		}, YoldaVector.parse(join(layers)), zoom, .55 * 2 * Math.pow(2, zoom - 16), 2, 512f / (4096 >> (zoom - 14)), new int[]{0, 0, 4096, 4096});
		return got;
	}

	/** Tek yön okları: doğru yöne bakar, çift yönlü yolda, uzaktan ve yol adının altında çizilmez. */
	@Test
	public void tekYonOklari() {
		int[] road = {500, 1000, 1500, 1000};
		byte[] one = layer("transportation", 2, new String[]{"class", "minor", "oneway", "1"}, road);
		List<double[]> l = oklar(17, one);
		assertEquals("256 birim = 128 dp, dört-beş ok", 4.5, l.size(), .6);
		for (double[] a : l) {
			assertEquals(1000, a[1], .01);
			assertEquals("çizim yönünde", 1, a[2], .001);
		}
		assertTrue("uzaktan yok", oklar(15, one).isEmpty());
		assertTrue("dar yolda yok", oklar(16, one).isEmpty());
		assertTrue("çift yön", oklar(17, layer("transportation", 2, new String[]{"class", "minor"}, road)).isEmpty());
		assertTrue("tünelde yok", oklar(17, layer("transportation", 2, new String[]{"class", "minor", "oneway", "1", "brunnel", "tunnel"}, road)).isEmpty());
		assertTrue("kısa parçada yok", oklar(17, layer("transportation", 2, new String[]{"class", "minor", "oneway", "1"}, new int[]{500, 1000, 530, 1000})).isEmpty());
		byte[] name = layer("transportation_name", 2, new String[]{"class", "minor", "name", "Bağdat Caddesi"}, road);
		List<double[]> n = oklar(17, one, name);
		assertTrue("ad var, ok yine var", n.size() >= 2);
		for (double[] a : n) assertTrue("yazının üstünde ok: " + a[0], Math.abs(a[0] - 1000) > 100);
	}

	/** Çevre haritası: daire biçiminde, ortası içinde, yakından uzağa. */
	@Test
	public void cevreKareleri() {
		List<Long> l = YoldaVector.around(41, 29, 25);
		List<Long> fine = new java.util.ArrayList<>();
		for (long k : l) if ((k >>> 48) == 14) fine.add(k);
		assertEquals("bulunulan kare ilk iner", (14L << 48) | (9511L << 24) | 6142, (long) fine.get(0));
		assertTrue("25 km ≈ 570 + kenar: " + fine.size(), (fine.size() > 540) && (fine.size() < 760));
		assertEquals("yinelenmez", l.size(), new java.util.HashSet<>(l).size());
		assertEquals("uzaktan görünüş önce", 6L, l.get(0) >>> 48);
		assertTrue(YoldaVector.around(41, 29, 50).size() > 3 * fine.size());
	}

	/** Yolun haritası: yakını ayrıntılı, tamamı uzaktan; uzun düz parçada ara kare atlanmaz. */
	@Test
	public void yolBoyuncaKareler() {
		double[] pts = {41, 29, 41, 29.5, 41, 33};
		int[] cum = {0, 42_000, 335_000};
		List<Long> l = YoldaVector.along(pts, cum, 50_000);
		java.util.Map<Long, Integer> n = new java.util.TreeMap<>();
		for (long k : l) n.merge((k >>> 48) & 0xFF, 1, Integer::sum);
		assertEquals("yarım derece, z14", 24, n.get(14L), 2);
		assertEquals("dört derece, z10", 12, n.get(10L), 2);
		assertEquals(4, n.get(8L), 1);
		assertTrue(l.size() < 60);
	}
}
