package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/** Yakındakiler alınamayınca günlüğe yazılan kısa sebep (her sunucu için). */
public class YoldaNearbyErrorTest {
	@Test
	public void kisaSebep() {
		assertEquals("HTTP 504", YoldaNearby.brief(new java.io.IOException("HTTP 504 https://overpass.kumi.systems/api/interpreter")));
		assertEquals("SocketTimeoutException", YoldaNearby.brief(new java.net.SocketTimeoutException("timeout")));
		assertEquals("IOException", YoldaNearby.brief(new java.io.IOException()));
	}
}
