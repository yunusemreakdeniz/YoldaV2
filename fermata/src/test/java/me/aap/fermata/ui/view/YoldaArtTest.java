package me.aap.fermata.ui.view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import me.aap.fermata.ui.fragment.YoldaKokpitPalette;

/** Kapaktan renk çıkarma, ses düzeyini duyulan ana eşleme, gökyüzü ve örtü renklerinde yazının okunması. */
public class YoldaArtTest {
	private static int[] fill(int top, int bottom) {
		int[] px = new int[144];
		for (int i = 0; i < 144; i++) px[i] = (i < 72) ? top : bottom;
		return px;
	}

	/** YouTube'un 4:3 resmindeki siyah bantlar tanınır; koyu ama dolu kapak kırpılmaz. */
	@Test
	public void siyahBantTaninir() {
		int[] px = new int[16 * 24];
		java.util.Arrays.fill(px, 0xFF101010);
		for (int i = 48; i < px.length - 48; i++) px[i] = 0xFF7090B0;
		assertTrue(YoldaArt.banded(px));
		px[5] = 0xFF604020;
		assertTrue("üstte resim var", !YoldaArt.banded(px));
	}

	@Test
	public void renkUstVeAltYaridan() {
		int[] t = YoldaArt.tints(fill(0xFF1F6F8B, 0xFFB23A48));
		assertTrue("üst mavi", (t[0] & 0xFF) > ((t[0] >> 16) & 0xFF));
		assertTrue("alt kırmızı", ((t[1] >> 16) & 0xFF) > (t[1] & 0xFF));
	}

	@Test
	public void siyahVeBeyazKapakUygunParlaklikta() {
		for (int c : YoldaArt.tints(fill(0xFF000000, 0xFFFFFFFF))) {
			int max = Math.max((c >> 16) & 0xFF, Math.max((c >> 8) & 0xFF, c & 0xFF));
			assertTrue("parlaklık " + max, max <= 200);
		}
	}

	@Test
	public void duyulanAnaGoreDuzey() {
		long[] at = {0, 100_000, 200_000, 300_000};
		float[] lev = {0f, 0.09f, 0.25f, 1f};
		assertEquals(Math.sqrt(0.09) * 1.35, YoldaSound.pick(at, lev, 150_000), 0.001);
		assertEquals(1f, YoldaSound.pick(at, lev, 350_000), 0.001);
		assertEquals("eskimiş ses", -1f, YoldaSound.pick(at, lev, 900_000), 0.001);
	}

	@Test
	public void yaziOkunur() {
		for (int s = YoldaSky.NONE; s <= YoldaSky.STORM; s++) for (boolean n : new boolean[]{false, true})
			for (int c : YoldaSkyCard.colors(s, n)) assertTrue("gökyüzü " + s, YoldaKokpitPalette.contrast(0xFFFFFFFF, c) >= 4);
		for (int c : new int[]{0xFFFFFFFF, 0xFFFFEE00, 0xFF1F6F8B, 0xFF000000}) { // en kötü durum: beyaz kapak
			int k = YoldaKokpitPalette.blend(0xFFFFFFFF, YoldaCover.shade(c), 0.80f);
			assertTrue("örtü " + Integer.toHexString(k), YoldaKokpitPalette.contrast(0xFFFFFFFF, k) >= 4.5);
		}
	}
}
