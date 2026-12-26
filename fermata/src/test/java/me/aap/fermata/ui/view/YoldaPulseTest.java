package me.aap.fermata.ui.view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import java.util.List;
import java.util.Set;

import me.aap.fermata.ui.fragment.YoldaInfo;

/** Günün şeridi: ekranda kartı olan bilgi elenir, sıradaki vakit doğru yazılır. */
public class YoldaPulseTest {
	private static YoldaPulse.Fact f(String type) {
		return new YoldaPulse.Fact(type, 0, 0, type, "", "");
	}

	@Test
	public void kartiOlanTekrarEdilmez() {
		List<YoldaPulse.Fact> all = List.of(f("news"), f("fuel"), f("alert"));
		assertEquals(List.of(f("fuel"), f("alert")), YoldaPulse.pick(all, Set.of("news")));
		assertEquals("Hepsinin kartı varsa boş kalmaz", all, YoldaPulse.pick(all, Set.of("news", "fuel", "alert")));
	}

	@Test
	public void siradakiVakit() {
		List<YoldaInfo.Prayer> l = List.of(new YoldaInfo.Prayer("Öğle", "13:05"), new YoldaInfo.Prayer("İkindi", "15:32"));
		YoldaPulse.Fact p = YoldaPulse.prayerFact(l, 14 * 60 + 20);
		assertEquals("İkindi 15:32", p.title());
		assertEquals("1 sa 12 dk kaldı", p.sub());
		assertNull(YoldaPulse.prayerFact(List.of(), 0));
	}
}
