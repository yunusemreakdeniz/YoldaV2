package me.aap.fermata.ui.view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Araç klavyesi: yalnız dururken, tuş etkisi, sesle yazma sözleri. */
public class YoldaCarKeyboardTest {
	/** Sürüş güvenliği: hareket edince örtülür, 3 sn durunca açılır, dur kalkta ve tünelde açılmaz. */
	@Test
	public void surusGuvenligi() {
		YoldaSafe.Gate g = new YoldaSafe.Gate();
		assertFalse("konum yoksa açık", g.feed(0, false, 80));
		assertFalse("yavaş manevra", g.feed(1000, true, 7));
		assertTrue("hareket etti", g.feed(2000, true, 12));
		assertTrue("yavaşladı ama durmadı", g.feed(3000, true, 6));
		assertTrue(g.feed(4000, true, 0));
		assertTrue("durdu, henüz 3 sn olmadı", g.feed(6000, true, 0));
		assertTrue("kıpırdadı: süre baştan", g.feed(6500, true, 6));
		assertTrue(g.feed(8000, true, 0));
		assertFalse("3 sn durdu", g.feed(11_000, true, 0));
		assertTrue(g.feed(12_000, true, 60));
		assertTrue("tünel", g.feed(12_000 + YoldaSafe.LOST_MS - 1, false, -1));
		assertFalse("uzun süre konum yok: park", g.feed(12_000 + YoldaSafe.LOST_MS, false, -1));
	}

	@Test
	public void tuslar() {
		StringBuilder sb = new StringBuilder("trt");
		int c = YoldaCarKeyboard.apply(sb, 3, " ");
		c = YoldaCarKeyboard.apply(sb, c, "1");
		assertEquals("trt 1", sb.toString());
		assertEquals(5, c);
		c = YoldaCarKeyboard.apply(sb, c, "⌫");
		assertEquals("trt ", sb.toString());
		assertEquals(4, c);
		assertEquals(0, YoldaCarKeyboard.apply(new StringBuilder(), 0, "⌫"));
		StringBuilder mid = new StringBuilder("ab");
		YoldaCarKeyboard.apply(mid, 1, "ş");
		assertEquals("aşb", mid.toString());
	}

	@Test
	public void sesleYazmaSozleri() {
		assertEquals(YoldaSearchMic.Edit.CLEAR, YoldaSearchMic.spokenEdit("Temizle"));
		assertEquals(YoldaSearchMic.Edit.CANCEL, YoldaSearchMic.spokenEdit("vazgeç."));
		assertEquals(YoldaSearchMic.Edit.SUBMIT, YoldaSearchMic.spokenEdit("ara"));
		assertEquals(YoldaSearchMic.Edit.TEXT, YoldaSearchMic.spokenEdit("tarkan şımarık"));
	}
}
