package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/** Yerel çökme dökümünden (ikili) kütüphane / işlev adlarının ayıklanması. */
public class YoldaCrashDumpTest {
	private static byte[] dump(String... parts) {
		ByteArrayOutputStream o = new ByteArrayOutputStream();
		for (String p : parts) {
			o.write(0x0a);
			o.write(p.length());
			byte[] b = p.getBytes(StandardCharsets.UTF_8);
			o.write(b, 0, b.length);
			o.write(0x00);
		}
		return o.toByteArray();
	}

	@Test
	public void kutuphaneVeIslevAdlariCikar() {
		byte[] b = dump("SIGSEGV", "/data/app/x/lib/arm64/libvlc.so", "_ZN3vlc6decodeEv", "abc", "ESOut::send",
				"/data/app/x/lib/arm64/libvlc.so");
		String s = YoldaLog.printable(b, b.length);
		assertTrue(s, s.contains("libvlc.so"));
		assertTrue(s, s.contains("_ZN3vlc6decodeEv"));
		assertTrue(s, s.contains("ESOut::send"));
		assertTrue(s, s.contains("SIGSEGV"));
		assertFalse("kısa dizgiler alınmaz: " + s, s.contains("abc"));
		assertEquals("tekrar yok: " + s, s.indexOf("libvlc.so"), s.lastIndexOf("libvlc.so"));
	}

	@Test
	public void bosVeAdsizDokum() {
		assertEquals("dökümde okunur ad yok", YoldaLog.printable(new byte[0], 0));
		byte[] b = dump("merhaba dünya yok", "123456789");
		assertEquals("dökümde okunur ad yok", YoldaLog.printable(b, b.length));
	}

	@Test
	public void enCok20Ad() {
		String[] p = new String[40];
		for (int i = 0; i < p.length; i++) p[i] = "/lib/lib" + i + ".so";
		byte[] b = dump(p);
		String s = YoldaLog.printable(b, b.length);
		assertEquals(20, s.split(" \\| ").length);
	}
}
