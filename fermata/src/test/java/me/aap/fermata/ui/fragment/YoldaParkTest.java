package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.List;

/** Araçtan inilen yerin seçimi (kullanıcı 30 Ara: "Aracımın son yerini kaydetmiyor"). */
public class YoldaParkTest {
	private static final long MIN = 60_000L, LEFT = 1_000 * MIN;

	private static YoldaPark.Fix fix(double lat, long min) {
		return new YoldaPark.Fix(lat, 30, LEFT + min * MIN, false);
	}

	@Test
	public void ayrilmaAninaEnYakinKonum() {
		YoldaPark.Pick p = YoldaPark.pick(LEFT, fix(40.1, -20), List.of(fix(40.2, -1), fix(40.3, 60)));
		assertNotNull(p);
		assertEquals("saatler sonraki yer aracın yeri değildir", 40.2, p.lat(), 0);
		assertFalse(p.approx());
	}

	@Test
	public void yuruyuseDegilAracaBakar() {
		YoldaPark.Pick p = YoldaPark.pick(LEFT, fix(40.1, -2), List.of(fix(40.2, 2)));
		assertNotNull(p);
		assertEquals("aynı uzaklıkta ayrılmadan önceki yer", 40.1, p.lat(), 0);
	}

	@Test
	public void uzakKonumYaklasik() {
		YoldaPark.Pick p = YoldaPark.pick(LEFT, null, List.of(fix(40.2, -12)));
		assertNotNull(p);
		assertTrue(p.approx());
		assertNull("yarım saatten eski yer park yeri diye yazılmaz", YoldaPark.pick(LEFT, null, List.of(fix(40.2, -45), fix(40.3, 10))));
		assertNull(YoldaPark.pick(LEFT, null, List.of()));
	}
}
