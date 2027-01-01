package me.aap.fermata.ui.view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class YoldaSignTest {
	@Test
	public void oran() {
		assertEquals(YoldaSign.TWO, YoldaSign.digits(1), 0);
		assertEquals(YoldaSign.TWO, YoldaSign.digits(2), 0);
		assertEquals(YoldaSign.THREE, YoldaSign.digits(3), 0);
		// rakam kırmızı kenara değmez: Roboto kalın rakamı boyunun yaklaşık .58'i genişlikte
		for (int n = 2; n <= 3; n++) assertTrue(n * .58f * YoldaSign.digits(n) < (1 - 2 * YoldaSign.EDGE) * .8f);
	}
}
