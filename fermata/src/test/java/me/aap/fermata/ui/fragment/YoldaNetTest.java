package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;

public class YoldaNetTest {
	private int calls;

	@Before
	public void start() {
		YoldaNet.pauseMs = 1;
		calls = 0;
	}

	@Test
	public void takilanAgdaBirKezDahaDener() throws Exception {
		assertEquals("tamam", YoldaNet.retry(() -> {
			if (++calls == 1) throw new SocketTimeoutException("timeout");
			return "tamam";
		}));
		assertEquals(2, calls);
	}

	@Test
	public void ikinciDenemeDeDuserseHataIletilir() {
		assertThrows(SocketException.class, () -> YoldaNet.retry(() -> {
			calls++;
			throw new SocketException("Connection reset");
		}));
		assertEquals(2, calls);
	}

	@Test
	public void internetYoksaYaDaSunucuHatasindaBeklemez() {
		assertThrows(UnknownHostException.class, () -> YoldaNet.retry(() -> {
			calls++;
			throw new UnknownHostException("api");
		}));
		assertThrows(IOException.class, () -> YoldaNet.retry(() -> {
			calls++;
			throw new IOException("HTTP 403");
		}));
		assertEquals(2, calls);
	}
}
