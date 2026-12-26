package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/** Görünüm düğmesi: her dokunuşta sıradaki görünüm (pencere yok). */
public class YoldaHomeViewTest {
	@Test
	public void sira() {
		assertEquals("pano", YoldaDeckFragment.nextHomeView("deck", false)); // ayrı telefon görünümü kaldırıldı
		assertEquals("deck", YoldaDeckFragment.nextHomeView("phone", false)); // eski kayıt: desteye döner
		assertEquals("tek", YoldaDeckFragment.nextHomeView("pano", false));
		assertEquals("grid", YoldaDeckFragment.nextHomeView("tek", false));
		assertEquals("Tek Cam", YoldaDeckFragment.homeViewName("tek"));
		assertEquals("dash", YoldaDeckFragment.nextHomeView("grid", false));
		assertEquals("deck", YoldaDeckFragment.nextHomeView("dash", false));
		assertEquals("pano", YoldaDeckFragment.nextHomeView("deck", true));
		assertEquals("tek", YoldaDeckFragment.nextHomeView("pano", true));
		assertEquals("grid", YoldaDeckFragment.nextHomeView("tek", true));
		assertEquals("dash", YoldaDeckFragment.nextHomeView("grid", true));
		assertEquals("deck", YoldaDeckFragment.nextHomeView("dash", true));
		assertEquals("Panel", YoldaDeckFragment.homeViewName("dash"));
		assertEquals("Deste", YoldaDeckFragment.homeViewName("phone"));
		assertEquals("Izgara", YoldaDeckFragment.homeViewName("grid"));
	}

	@Test
	public void izgaraSutun() {
		assertEquals(2, YoldaDeckFragment.gridCols(360));
		assertEquals(4, YoldaDeckFragment.gridCols(720));
		assertEquals(5, YoldaDeckFragment.gridCols(1280));
	}
}
