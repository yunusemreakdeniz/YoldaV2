package me.aap.fermata.ui.fragment;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * İki telefonla oyun: ikinci telefon tarayıcısıyla bu telefona bağlanır, oyunun dosyalarını buradan alır ve arabaların
 * yerini karşılıklı bildirir. Yalnız oyun açıkken ve yalnız yerel ağda çalışır; adresin içinde her açılışta değişen
 * rastgele bir anahtar vardır, onu bilmeyene hiçbir şey verilmez. Verilen tek şey oyunun kendi dosyalarıdır.
 */
final class YoldaLan implements Closeable {
	interface Files {
		/** Dosyanın içi ya da yoksa null. */
		@Nullable
		InputStream open(String path) throws IOException;
	}

	interface Events {
		void message(String s);

		void link(boolean on);
	}

	private static final int MAX_FRAME = 64 * 1024, HEAD = 8 * 1024, IDLE_MS = 12_000;
	private static final String ABC = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";

	private final ServerSocket server;
	private final Files files;
	private final Events events;
	private final String token;
	private final ThreadPoolExecutor pool = new ThreadPoolExecutor(0, 16, 20, TimeUnit.SECONDS, new SynchronousQueue<>(), r -> {
		Thread t = new Thread(r, "yolda-oyun-ag");
		t.setDaemon(true);
		return t;
	});
	private final ThreadPoolExecutor sender = new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS, new java.util.concurrent.LinkedBlockingQueue<>(), r -> {
		Thread t = new Thread(r, "yolda-oyun-gonder");
		t.setDaemon(true);
		return t;
	});
	private final AtomicInteger waiting = new AtomicInteger();
	@Nullable
	private volatile Socket peer;
	private volatile boolean closed;

	YoldaLan(Files files, Events events) throws IOException {
		this.files = files;
		this.events = events;
		SecureRandom r = new SecureRandom();
		StringBuilder b = new StringBuilder();
		for (int i = 0; i < 8; i++) b.append(ABC.charAt(r.nextInt(ABC.length())));
		token = b.toString();
		server = new ServerSocket(0, 16);
		Thread t = new Thread(this::accept, "yolda-oyun-sunucu");
		t.setDaemon(true);
		t.start();
	}

	int port() {
		return server.getLocalPort();
	}

	String path() {
		return "/" + token + "/";
	}

	boolean linked() {
		return peer != null;
	}

	/** Karekoda yazılan adres; telefon hiçbir yerel ağda değilse null. */
	@Nullable
	String url() {
		String ip = address();
		return (ip == null) ? null : ("http://" + ip + ":" + port() + path() + "?k");
	}

	/** İkinci telefonun ulaşabileceği adres: önce bu telefonun internet paylaşımı, sonra Wi-Fi. */
	@Nullable
	static String address() {
		String best = null;
		int top = 0;
		try {
			for (NetworkInterface n : Collections.list(NetworkInterface.getNetworkInterfaces())) {
				if (!n.isUp() || n.isLoopback()) continue;
				int k = rank(n.getName());
				if (k <= top) continue;
				for (InetAddress a : Collections.list(n.getInetAddresses())) {
					if (!(a instanceof Inet4Address) || !a.isSiteLocalAddress()) continue;
					best = a.getHostAddress();
					top = k;
				}
			}
		} catch (Exception ignored) { // ağ bilgisi okunamadı: adres yok sayılır
		}
		return best;
	}

	/** Arayüz adından öncelik; mobil veri, VPN ve arabaya giden bağlantı 0 (ikinci telefon oradan ulaşamaz). */
	static int rank(String name) {
		String n = name.toLowerCase(Locale.ROOT);
		if (n.startsWith("ap") || n.startsWith("swlan") || n.startsWith("softap") || n.startsWith("wlan1") || n.startsWith("wlan2")) return 3;
		if (n.startsWith("wlan") || n.startsWith("wifi")) return 2;
		if (n.startsWith("eth") || n.startsWith("bt-pan")) return 1;
		return 0;
	}

	private void accept() {
		while (!closed) {
			Socket s = null;
			try {
				s = server.accept();
				Socket c = s;
				pool.execute(() -> handle(c));
			} catch (Exception ex) { // kapandı ya da aynı anda çok bağlantı var
				quiet(s);
			}
		}
	}

	private void handle(Socket s) {
		try {
			InetAddress from = s.getInetAddress();
			if (!from.isSiteLocalAddress() && !from.isLinkLocalAddress() && !from.isLoopbackAddress()) return;
			s.setSoTimeout(IDLE_MS);
			s.setTcpNoDelay(true);
			InputStream in = new java.io.BufferedInputStream(s.getInputStream());
			String[] head = head(in);
			if (head == null) return;
			String[] q = head[0].split(" ");
			OutputStream out = s.getOutputStream();
			String p = (q.length < 2) ? "" : q[1].replaceAll("[?#].*$", "");
			if (!q[0].equals("GET") || !p.startsWith(path()) || p.contains("..") || p.contains("%")) {
				reply(out, "404 Not Found", "text/plain", new byte[0]);
				return;
			}
			p = p.substring(path().length());
			if (p.equals("ws")) {
				Map<String, String> h = new HashMap<>();
				for (int i = 1; i < head.length; i++) {
					int c = head[i].indexOf(':');
					if (c > 0) h.put(head[i].substring(0, c).trim().toLowerCase(Locale.ROOT), head[i].substring(c + 1).trim());
				}
				String key = h.get("sec-websocket-key");
				if (key != null) link(s, in, out, key);
				return;
			}
			if (p.isEmpty()) p = "index.html";
			byte[] b = null;
			try (InputStream f = files.open(p)) {
				if (f != null) b = all(f);
			} catch (IOException ignored) { // yok
			}
			if (b == null) reply(out, "404 Not Found", "text/plain", new byte[0]);
			else reply(out, "200 OK", YoldaGame.mime(p), b);
		} catch (Exception ignored) { // karşı taraf kapattı
		} finally {
			quiet(s);
		}
	}

	/** İstek satırı ve başlıklar; çok uzunsa null. */
	@Nullable
	private static String[] head(InputStream in) throws IOException {
		ByteArrayOutputStream b = new ByteArrayOutputStream();
		for (int c, n = 0; (c = in.read()) >= 0; ) {
			b.write(c);
			n = (c == '\n') ? (n + 1) : (c == '\r') ? n : 0;
			if (n == 2) return b.toString("ISO-8859-1").split("\r?\n");
			if (b.size() > HEAD) return null;
		}
		return null;
	}

	private static byte[] all(InputStream f) throws IOException {
		ByteArrayOutputStream b = new ByteArrayOutputStream();
		byte[] buf = new byte[32 * 1024];
		for (int n; (n = f.read(buf)) > 0; ) b.write(buf, 0, n);
		return b.toByteArray();
	}

	private static void reply(OutputStream out, String code, String mime, byte[] b) throws IOException {
		out.write(("HTTP/1.1 " + code + "\r\nContent-Type: " + mime + (mime.startsWith("text/") ? "; charset=utf-8" : "") + "\r\nContent-Length: " + b.length
				+ "\r\nCache-Control: no-cache\r\nX-Content-Type-Options: nosniff\r\nConnection: close\r\n\r\n").getBytes(StandardCharsets.ISO_8859_1));
		out.write(b);
		out.flush();
	}

	static String acceptKey(String key) throws Exception {
		return Base64.getEncoder().encodeToString(MessageDigest.getInstance("SHA-1")
				.digest((key + "258EAFA5-E914-47DA-95CA-C5AB0DC85B11").getBytes(StandardCharsets.ISO_8859_1)));
	}

	/** Canlı bağlantı: tek ikinci telefon; yenisi gelirse (sayfa yenilendi) eskisinin yerine geçer. */
	private void link(Socket s, InputStream in, OutputStream out, String key) throws Exception {
		out.write(("HTTP/1.1 101 Switching Protocols\r\nUpgrade: websocket\r\nConnection: Upgrade\r\nSec-WebSocket-Accept: " + acceptKey(key) + "\r\n\r\n")
				.getBytes(StandardCharsets.ISO_8859_1));
		out.flush();
		Socket old = peer;
		peer = s;
		quiet(old);
		events.link(true);
		try {
			for (String m; !closed && ((m = frame(in, s)) != null); ) if (!m.isEmpty() && (peer == s)) events.message(m);
		} finally {
			if (peer == s) {
				peer = null;
				if (!closed) events.link(false);
			}
		}
	}

	/** Gelen yazı; denetim çerçevesinde boş, bağlantı bitince null. */
	@Nullable
	private String frame(InputStream in, Socket s) throws IOException {
		int a = in.read(), b = in.read();
		if ((a < 0) || (b < 0)) return null;
		long n = b & 0x7F;
		int more = (n == 126) ? 2 : (n == 127) ? 8 : 0;
		if (more > 0) {
			n = 0;
			for (byte x : read(in, more)) n = (n << 8) | (x & 0xFF);
		}
		int op = a & 0x0F;
		if (((b & 0x80) == 0) || ((a & 0x80) == 0) || (n < 0) || (n > MAX_FRAME)) return null; // tarayıcı hep maskeler, parçalı yazı beklenmez
		byte[] m = read(in, 4), d = read(in, (int) n);
		for (int i = 0; i < d.length; i++) d[i] ^= m[i & 3];
		if (op == 8) return null;
		if (op == 9) write(s, 10, d);
		return (op == 1) ? new String(d, StandardCharsets.UTF_8) : "";
	}

	private static byte[] read(InputStream in, int n) throws IOException {
		byte[] b = new byte[n];
		for (int i = 0; i < n; ) {
			int k = in.read(b, i, n - i);
			if (k < 0) throw new EOFException();
			i += k;
		}
		return b;
	}

	private synchronized void write(Socket s, int op, byte[] d) throws IOException {
		byte[] h = (d.length < 126) ? new byte[]{(byte) (0x80 | op), (byte) d.length}
				: new byte[]{(byte) (0x80 | op), 126, (byte) (d.length >> 8), (byte) d.length};
		byte[] all = java.util.Arrays.copyOf(h, h.length + d.length);
		System.arraycopy(d, 0, all, h.length, d.length);
		s.getOutputStream().write(all);
		s.getOutputStream().flush();
	}

	/** İkinci telefona gönder; ağ yetişemezse eskiyen araba konumları atlanır, haberler atlanmaz. */
	void send(@NonNull String m) {
		Socket s = peer;
		byte[] d = m.getBytes(StandardCharsets.UTF_8);
		if ((s == null) || closed || (d.length > 0xFFFF) || ((waiting.get() > 2) && m.startsWith("{\"d\""))) return;
		waiting.incrementAndGet();
		try {
			sender.execute(() -> {
				try {
					write(s, 1, d);
				} catch (IOException ex) {
					quiet(s);
				} finally {
					waiting.decrementAndGet();
				}
			});
		} catch (java.util.concurrent.RejectedExecutionException ex) { // kapanıyor
			waiting.decrementAndGet();
		}
	}

	private static void quiet(@Nullable Closeable c) {
		if (c == null) return;
		try {
			c.close();
		} catch (IOException ignored) {
		}
	}

	@Override
	public void close() {
		closed = true;
		quiet(server);
		quiet(peer);
		peer = null;
		pool.shutdownNow();
		sender.shutdownNow();
	}
}
