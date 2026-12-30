package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.Socket;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/** İki telefonla oyunun yerel sunucusu: dosyalar, anahtar, canlı bağlantı. */
public class YoldaLanTest {
	private final BlockingQueue<String> got = new LinkedBlockingQueue<>(), back = new LinkedBlockingQueue<>();

	private YoldaLan open() throws Exception {
		return new YoldaLan(p -> p.equals("index.html") ? new ByteArrayInputStream("<b>ğ</b>".getBytes("UTF-8")) : null, new YoldaLan.Events() {
			@Override
			public void message(String s) {
				got.add(s);
			}

			@Override
			public void link(boolean on) {
				got.add(on ? "+" : "-");
			}
		});
	}

	private static int code(YoldaLan l, String p) throws Exception {
		return ((HttpURLConnection) new URL("http://127.0.0.1:" + l.port() + p).openConnection()).getResponseCode();
	}

	private static String body(YoldaLan l, String p) throws Exception {
		try (DataInputStream in = new DataInputStream(new URL("http://127.0.0.1:" + l.port() + p).openStream())) {
			ByteArrayOutputStream b = new ByteArrayOutputStream();
			for (int c; (c = in.read()) >= 0; ) b.write(c);
			return b.toString("UTF-8");
		}
	}

	/** Tarayıcının yaptığı gibi bağlanan, yazıyı maskeleyerek yollayan karşı taraf. */
	private final class Peer {
		private final Socket s;

		Peer(YoldaLan l) throws Exception {
			s = new Socket("127.0.0.1", l.port());
			s.getOutputStream().write(("GET " + l.path() + "ws HTTP/1.1\r\nHost: x\r\nUpgrade: websocket\r\nConnection: Upgrade\r\n"
					+ "Sec-WebSocket-Key: dGhlIHNhbXBsZSBub25jZQ==\r\nSec-WebSocket-Version: 13\r\n\r\n").getBytes(StandardCharsets.ISO_8859_1));
			DataInputStream in = new DataInputStream(s.getInputStream());
			StringBuilder h = new StringBuilder();
			while (!h.toString().endsWith("\r\n\r\n")) h.append((char) in.readUnsignedByte());
			assertTrue(h.toString(), h.toString().startsWith("HTTP/1.1 101") && h.toString().contains("s3pPLMBiTxaQ9kYGzzhZRbK+xOo="));
			Thread t = new Thread(() -> {
				try {
					while (true) {
						int op = in.readUnsignedByte(), n = in.readUnsignedByte(); // sunucu maskelemez
						if (n == 126) n = in.readUnsignedShort();
						byte[] d = new byte[n];
						in.readFully(d);
						back.add(((op & 15) == 1 ? "" : "#" + (op & 15) + ":") + new String(d, StandardCharsets.UTF_8));
					}
				} catch (IOException ignored) { // kapandı
				}
			});
			t.setDaemon(true);
			t.start();
		}

		void send(int op, String m) throws IOException {
			byte[] d = m.getBytes(StandardCharsets.UTF_8), k = {7, 91, -3, 44};
			ByteArrayOutputStream b = new ByteArrayOutputStream();
			b.write(0x80 | op);
			if (d.length < 126) b.write(0x80 | d.length);
			else {
				b.write(0x80 | 126);
				b.write(d.length >> 8);
				b.write(d.length);
			}
			b.write(k);
			for (int i = 0; i < d.length; i++) b.write(d[i] ^ k[i & 3]);
			s.getOutputStream().write(b.toByteArray());
		}
	}

	private static String next(BlockingQueue<String> q) throws Exception {
		return q.poll(5, TimeUnit.SECONDS);
	}

	@Test
	public void anahtarsizHicbirSeyVerilmez() throws Exception {
		try (YoldaLan l = open()) {
			assertEquals(200, code(l, l.path() + "?k"));
			assertEquals("<b>ğ</b>", body(l, l.path()));
			for (String p : new String[]{"/", "/index.html", "/ws", l.path() + "yok.js", l.path() + "../index.html", l.path() + "%2e%2e/index.html", l.path().toLowerCase() + "x"})
				assertEquals(p, 404, code(l, p));
		}
		try (YoldaLan a = open(); YoldaLan b = open()) {
			assertNotEquals("Anahtar her açılışta değişmeli", a.path(), b.path());
		}
	}

	@Test
	public void ikiTelefonKarsilikliKonusur() throws Exception {
		YoldaLan l = open();
		Peer w = new Peer(l);
		assertEquals("+", next(got));
		assertTrue(l.linked());
		w.send(1, "{\"t\":\"merhaba\",\"r\":3}");
		assertEquals("{\"t\":\"merhaba\",\"r\":3}", next(got));
		String uzun = "ğ".repeat(9000);
		w.send(1, uzun);
		assertEquals(uzun, next(got));
		l.send("{\"d\":[[1,2,3]]}");
		assertEquals("{\"d\":[[1,2,3]]}", next(back));
		l.send(uzun);
		assertEquals(uzun, next(back));
		// sayfa yenilenince yeni bağlantı eskisinin yerine geçer, "ayrıldı" denmez
		Peer w2 = new Peer(l);
		assertEquals("+", next(got));
		w2.send(1, "a");
		assertEquals("a", next(got));
		w2.send(9, "p");
		assertEquals("Yoklamaya yanıt", "#10:p", next(back));
		w2.send(8, "");
		assertEquals("-", next(got));
		assertFalse(l.linked());
		l.close();
		assertEquals("Kapanınca haber gelmez", null, got.poll(300, TimeUnit.MILLISECONDS));
	}

	@Test
	public void dogruAgSecilir() throws Exception {
		assertTrue("İnternet paylaşımı Wi-Fi'dan önce", YoldaLan.rank("ap0") > YoldaLan.rank("wlan0"));
		assertTrue(YoldaLan.rank("wlan0") > 0);
		for (String s : new String[]{"rmnet_data0", "tun0", "p2p0", "ccmni1", "dummy0"}) assertEquals(s, 0, YoldaLan.rank(s));
		assertEquals("s3pPLMBiTxaQ9kYGzzhZRbK+xOo=", YoldaLan.acceptKey("dGhlIHNhbXBsZSBub25jZQ=="));
	}
}
