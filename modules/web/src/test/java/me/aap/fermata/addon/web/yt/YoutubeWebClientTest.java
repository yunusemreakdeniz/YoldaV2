package me.aap.fermata.addon.web.yt;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class YoutubeWebClientTest {

	/** Google'ın hesap / izin denetimi YouTube sayfasında sürer; benzer görünen başka adresler sayılmaz. */
	@Test
	public void googleAdresi() {
		for (String h : new String[]{"accounts.google.com", "consent.google.com.tr", "accounts.google.co.uk", "google.com", "Accounts.Google.com"})
			assertTrue(h, YoutubeWebClient.google(h));
		for (String h : new String[]{null, "", "google.com.kotu.com", "notgoogle.com", "googleads.g.doubleclick.net", "google.evil"})
			assertFalse(String.valueOf(h), YoutubeWebClient.google(h));
	}
}
