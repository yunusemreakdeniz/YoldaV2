package me.aap.fermata.ui.view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import java.util.Locale;

public class YoldaLocaleTest {
	@Test
	public void telefonBaskaDildeyseTurkce() {
		assertEquals(new Locale("tr", "TR"), YoldaLocale.wanted(null, Locale.US));
		assertEquals(new Locale("tr", "TR"), YoldaLocale.wanted(null, Locale.GERMANY));
	}

	@Test
	public void turkceTelefonaDokunulmaz() {
		assertNull(YoldaLocale.wanted(null, new Locale("tr", "TR")));
		assertNull(YoldaLocale.wanted(null, new Locale("tr", "CY")));
	}

	@Test
	public void secilenDilGecerli() {
		assertEquals(Locale.GERMAN, YoldaLocale.wanted(Locale.GERMAN, new Locale("tr", "TR")));
	}
}
