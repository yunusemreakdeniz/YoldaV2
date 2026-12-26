package me.aap.fermata.media.yt;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import org.junit.Test;

public class YtOfflineTest {
	@Test
	public void boyBilgisi() {
		assertEquals(1234, YtOffline.totalOf("bytes 0-99/1234"));
		assertEquals(-1, YtOffline.totalOf("bytes 0-99/*"));
		assertEquals(-1, YtOffline.totalOf(null));
	}

	@Test
	public void dosyaAdiKlasordenCikamaz() {
		assertEquals("dQw4w9WgXcQ", YtOffline.safe("dQw4w9WgXcQ"));
		assertFalse(YtOffline.safe("../../x/y").contains("/"));
		assertFalse(YtOffline.safe("../../x/y").contains("."));
	}

	@Test
	public void boyYazisi() {
		assertEquals("186 MB", YtOffline.sizeText(186L * 1024 * 1024));
		assertEquals("1,5 GB", YtOffline.sizeText(1536L * 1024 * 1024));
	}
}
