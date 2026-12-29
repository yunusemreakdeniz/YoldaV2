package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Telefonun arama bildiriminde kişi adı ile durum yazısı ayrılır. */
public class YoldaCallNameTest {
	@Test
	public void durumYazisiKisiDegil() {
		for (String s : new String[]{"Gelen arama", "Süren görüşme", "Aranıyor…", "Ahmet arıyor", "00:42", "Incoming call", "Çağrı bekletiliyor", "SIM 1", "", "Bağlanıyor"})
			assertTrue(s, YoldaMessages.status(s));
	}

	@Test
	public void adKisidir() {
		for (String s : new String[]{"Cihan", "Ayşe Karaman", "Simge Yıldız", "Barış Aram", "Callum", "0532 123 45 67"})
			assertFalse(s, YoldaMessages.status(s));
	}
}
