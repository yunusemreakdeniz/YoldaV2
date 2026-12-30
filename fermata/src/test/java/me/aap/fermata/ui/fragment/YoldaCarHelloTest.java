package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import me.aap.fermata.ui.activity.MainActivityDelegate;

/** Arabam karşılaması ne zaman çıkar. */
public class YoldaCarHelloTest {
	@Test
	public void aracta() {
		assertTrue("ilk bağlantı", MainActivityDelegate.carHelloDue(true, false, true, 0, -1));
		assertTrue("eski ekranla yeniden bağlantı", MainActivityDelegate.carHelloDue(true, false, false, 3_600_000, 0));
		assertFalse("aynı bağlantıda haritadan dönüş", MainActivityDelegate.carHelloDue(true, true, false, 3_600_000, 0));
		assertFalse("giderken kopup bağlandı", MainActivityDelegate.carHelloDue(true, false, false, 30_000, 70));
	}

	@Test
	public void telefonda() {
		assertTrue("ilk açılış", MainActivityDelegate.carHelloDue(false, false, true, 0, -1));
		assertTrue("bellekteyken yeniden açılış", MainActivityDelegate.carHelloDue(false, true, true, 0, -1));
		assertTrue("uzun aradan dönüş", MainActivityDelegate.carHelloDue(false, true, false, 6 * 60_000L, 0));
		assertFalse("kısa ara", MainActivityDelegate.carHelloDue(false, true, false, 60_000, 0));
		assertFalse("ekran döndü", MainActivityDelegate.carHelloDue(false, true, false, 0, 0));
	}
}
