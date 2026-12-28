package me.aap.fermata.ui.view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Video ışıması: kenar renkleri, sinema şeritleri, uzaklaştıkça sönme; sığan yazı seçimi. */
public class YoldaAmbientTest {
	private static final int W = YoldaAmbient.SW, H = YoldaAmbient.SH, GW = YoldaAmbient.GW, GH = YoldaAmbient.GH;

	/** Sol yarısı kırmızı, sağ yarısı mavi kare; üstte ve altta {@code bar} satır siyah. */
	private static float[] frame(int bar) {
		int[] px = new int[W * H];
		for (int y = 0; y < H; y++) for (int x = 0; x < W; x++)
			px[y * W + x] = ((y < bar) || (y >= H - bar)) ? 0xFF000000 : (x < W / 2) ? 0xFFC02020 : 0xFF2020C0;
		float[] c = new float[YoldaAmbient.W * YoldaAmbient.H * 3];
		assertTrue(YoldaAmbient.reduce(px, W, H, c) > 14);
		return c;
	}

	private static int r(int c) {
		return (c >> 16) & 255;
	}

	private static int b(int c) {
		return c & 255;
	}

	@Test
	public void kenarRengiYayilir() {
		int[] o = new int[GW * GH];
		YoldaAmbient.spread(frame(0), 400, 225, 90, o);
		int mid = GH / 2 * GW;
		int left = o[mid + 4], right = o[mid + GW - 5];
		assertTrue(r(left) > 2 * b(left));
		assertTrue(b(right) > 2 * r(right));
		assertTrue("Kenara yakın daha güçlü", (o[mid + 5] >>> 24) > (o[mid + 1] >>> 24));
		assertEquals("Köşe sönük", 0, o[0] >>> 24);
		assertEquals("Videonun arkası dolu", 255, o[mid + GW / 2] >>> 24);
	}

	@Test
	public void sinemaSeridiIsigiKarartmaz() {
		float[] a = frame(0), b = frame(5);
		for (int i = 0; i < a.length; i++) assertEquals(a[i], b[i], 1f);
	}

	@Test
	public void simsiyahKare() {
		float[] c = new float[YoldaAmbient.W * YoldaAmbient.H * 3];
		assertEquals(0, YoldaAmbient.reduce(new int[W * H], W, H, c));
	}

	@Test
	public void sayfadanGelenKare() {
		int[] px = new int[2];
		assertEquals(1920 / 1080f, YoldaAmbient.parse("1920x1080:ff000000ff7f", px), 1e-4);
		assertEquals(0xFFFF0000, px[0]);
		assertEquals(0xFF00FF7F, px[1]);
		for (String bad : new String[]{"", "null", "1920x1080:ff", "0x0:ff000000ff7f", "axb:ff000000ff7f", "1920x1080:zz000000ff7f"})
			assertEquals(bad, 0, YoldaAmbient.parse(bad, px), 0);
	}

	@Test
	public void siganYazi() {
		assertEquals(1, YoldaFitText.pick(new float[]{200, 90, 40}, 100));
		assertEquals(2, YoldaFitText.pick(new float[]{200, 190, 140}, 100));
		assertEquals("Boş seçenek atlanır", 1, YoldaFitText.pick(new float[]{0, 60}, 100));
	}
}
