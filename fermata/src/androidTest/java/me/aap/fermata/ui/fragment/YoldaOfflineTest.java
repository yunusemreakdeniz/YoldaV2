package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.os.ParcelFileDescriptor;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;

import me.aap.fermata.R;
import me.aap.fermata.media.lib.MediaLib;
import me.aap.fermata.media.yt.YtMusic;
import me.aap.fermata.media.yt.YtOffline;
import me.aap.fermata.ui.activity.MainActivity;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.view.YoldaDownloadButton;
import me.aap.fermata.ui.view.YoldaNowPlaying;

/** İndirilen şarkılar: parça parça iner, kopunca sürer, sunucu kapalıyken (internetsiz) çalar, silinince gider. */
@RunWith(AndroidJUnit4.class)
public class YoldaOfflineTest {
	private static final String TAG = "YoldaTest";
	private static final String SHOT_DIR = "/data/local/tmp/yolda-ui";
	private ActivityScenario<MainActivity> scenario;
	private Server server;

	@org.junit.Rule
	public final org.junit.rules.Timeout timeout = org.junit.rules.Timeout.seconds(200);

	@Before
	public void start() throws Exception {
		MainActivityDelegate.skipSetupThisRun = true;
		for (String p : new String[]{"android.permission.RECORD_AUDIO", "android.permission.POST_NOTIFICATIONS",
				"android.permission.READ_EXTERNAL_STORAGE", "android.permission.READ_MEDIA_AUDIO",
				"android.permission.READ_MEDIA_VIDEO", "android.permission.READ_MEDIA_IMAGES", "android.permission.ACCESS_FINE_LOCATION"}) {
			try {
				InstrumentationRegistry.getInstrumentation().getUiAutomation()
						.grantRuntimePermission(ctx().getPackageName(), p);
			} catch (Exception ignore) {
			}
		}
		ctx().getSharedPreferences(me.aap.fermata.ui.view.YoldaStyle.PREFS, Context.MODE_PRIVATE).edit()
				.putBoolean("wake_enabled", false).commit();
		scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
		waitIdle(2500);
		for (YtMusic.Track t : YtOffline.list()) YtOffline.delete(t);
		server = new Server(wav(30));
	}

	@After
	public void stop() {
		try {
			onMain(a -> {
				a.getControlPanel().closePlayer();
				return null;
			});
			for (YtMusic.Track t : YtOffline.list()) {
				YtOffline.delete(t);
				me.aap.fermata.media.yt.YtPhoneCopy.delete(t.id());
			}
		} catch (Throwable ignore) {
		}
		if (server != null) server.close();
		if (scenario != null) scenario.close();
	}

	@Test
	public void inerVeInternetsizCalar() {
		YtMusic.Track a = track("yoldatest01", "Gece Yolculuğu"), b = track("yoldatest02", "Kuzey Rüzgârı");
		server.cutFirst.set(1); // ilk yanıt yarıda kesilir: kaldığı yerden sürmeli
		AtomicReference<Object> done = new AtomicReference<>();
		YtOffline.start(a, stream(), (t, err) -> done.set((err == null) ? "tamam" : err));
		YtOffline.start(b, stream(), null);
		assertTrue("İki şarkı inmeli", waitFor(40_000, () -> YtOffline.has(a) && YtOffline.has(b)));
		waitIdle(500);
		assertEquals("tamam", done.get());
		assertEquals("Dosya eksiksiz olmalı", 2L * server.data.length, YtOffline.totalBytes());
		assertNotNull("Kapak da inmeli", YtOffline.localImage(a.thumb()));
		assertTrue("Birden çok parça istenmeli: " + server.requests.get(), server.requests.get() >= 4);
		if (me.aap.fermata.media.yt.YtPhoneCopy.allowed()) { // telefonun Müzik/Yolda klasöründe de durur
			assertTrue("Telefon klasörüne kopya", waitFor(10_000, () -> me.aap.fermata.media.yt.YtPhoneCopy.has(a.id()) && me.aap.fermata.media.yt.YtPhoneCopy.has(b.id())));
			Log.i("YoldaOffline", "Kopya: " + me.aap.fermata.media.yt.YtPhoneCopy.placeOf(a.id()));
		}
		server.close(); // bundan sonrası internetsiz

		onMain(d -> d.showFragment(R.id.yolda_music));
		waitIdle(1500);
		assertTrue("İndirilenler sekmesi", onMain(d -> click(d.getActiveFragment().getView(), "İndirilenler")));
		waitIdle(1500);
		shot("indirilenler");
		assertTrue("Şarkı listede", onMain(d -> find(d.getActiveFragment().getView(), "Kuzey Rüzgârı") != null));
		assertTrue("Hepsini çal", onMain(d -> click(d.getActiveFragment().getView(), "Hepsini çal")));
		assertTrue("İnternetsiz çalmalı", waitFor(20_000, () -> onMain(d -> d.getMediaSessionCallback().isPlaying())));
		MediaLib.PlayableItem cur = onMain(MainActivityDelegate::getCurrentPlayable);
		assertEquals("Dosyadan çalmalı", "file", cur.getLocation().getScheme());
		assertFalse("Siteye geçmemeli", MusicFragment.playingViaYoutube());
		waitIdle(2500);
		shot("indirilen_caliyor");
		assertTrue("Çalan ekranda indirme düğmesi \"indi\" demeli", onMain(d -> {
			YoldaDownloadButton x = button(d.findViewById(R.id.main_activity).getRootView());
			return (x != null) && String.valueOf(x.getContentDescription()).startsWith("İndirildi");
		}));
		String first = MusicFragment.nowPlayingId();
		onMain(d -> {
			d.getMediaSessionCallback().onSkipToNext();
			return null;
		});
		assertTrue("Sonraki de dosyadan çalmalı", waitFor(20_000, () -> !first.equals(MusicFragment.nowPlayingId())
				&& onMain(d -> d.getMediaSessionCallback().isPlaying())));

		YtOffline.delete(a);
		assertFalse(YtOffline.has(a));
		assertNull(YtOffline.localImage("http://127.0.0.1/yok.png"));
		assertEquals(server.data.length, YtOffline.totalBytes());
	}

	/**
	 * Müzik döngüsü (kullanıcı isteği, 1 Oca): "bu şarkı"da şarkı bitince baştan çalar, "sonraki" yine başka şarkıya
	 * geçer; "liste"de son şarkıdan başa döner. Araç ekranının tekrar düğmesi ve kumandanın sırası da çalışır.
	 */
	@Test
	public void donguTekrarEder() throws Exception {
		server.close();
		server = new Server(wav(8));
		YtMusic.Track a = track("yoldatest11", "Gece Yolculuğu"), b = track("yoldatest12", "Kuzey Rüzgârı"), c = track("yoldatest13", "Son Durak");
		for (YtMusic.Track t : new YtMusic.Track[]{a, b, c}) YtOffline.start(t, stream(), null);
		assertTrue("Şarkılar inmeli", waitFor(40_000, () -> YtOffline.has(a) && YtOffline.has(b) && YtOffline.has(c)));
		try {
			onMain(d -> {
				YoldaMusicPlayer.play(d, List.of(a, b), 0);
				return null;
			});
			assertTrue("Çalmalı", waitFor(20_000, () -> onMain(d -> d.getMediaSessionCallback().isPlaying())));
			assertTrue("Döngü düğmesi", waitFor(5000, () -> onMain(d -> named(d.findViewById(R.id.main_activity), "Döngü kapalı") != null)));
			for (String s : new String[]{"Döngü kapalı", "Döngü: liste"}) {
				assertTrue(s, onMain(d -> named(d.findViewById(R.id.main_activity), s).performClick()));
				waitIdle(700);
			}
			assertEquals(YoldaLoop.Mode.ONE, onMain(YoldaLoop::shown));
			shot("dongu_bu_sarki");
			// 8 sn'lik şarkı: 20 sn içinde en az bir kez baştan başlamalı, şarkı değişmemeli
			long[] last = {-1};
			boolean[] wrapped = {false};
			waitFor(25_000, () -> {
				long p = onMain(d -> YoldaNowPlaying.positionOf(d.getMediaSessionCallback()));
				if ((last[0] > 4000) && (p < last[0] - 3000)) wrapped[0] = true;
				last[0] = p;
				return wrapped[0];
			});
			assertTrue("Şarkı baştan başlamalı (konum " + last[0] + ")", wrapped[0]);
			waitIdle(1500);
			assertEquals("Aynı şarkı sürmeli", a.id(), MusicFragment.nowPlayingId());
			assertTrue("Ses sürmeli", waitFor(8000, () -> onMain(d -> d.getMediaSessionCallback().isPlaying())));

			onMain(d -> {
				d.getMediaSessionCallback().onSkipToNext();
				return null;
			});
			assertTrue("Sonraki, döngüde de geçmeli", waitFor(10_000, () -> b.id().equals(MusicFragment.nowPlayingId())));
			assertEquals("Şarkı döngüsü o şarkıyla biter, liste döngüsü kalır", YoldaLoop.Mode.ALL, onMain(YoldaLoop::shown));
			assertTrue("Son şarkıdan başa dönmeli", waitFor(25_000, () -> a.id().equals(MusicFragment.nowPlayingId())));

			// araç ekranının tekrar düğmesi
			onMain(d -> {
				d.getMediaSessionCallback().onCustomAction("me.aap.fermata.action.repeat.disable", null);
				return null;
			});
			assertEquals(YoldaLoop.Mode.OFF, onMain(YoldaLoop::shown));
			// kumanda: "Sıraya ekle" çalanın hemen arkasına
			assertTrue("Sıraya eklenmeli", onMain(d -> YoldaMusicPlayer.enqueue(d, c)));
			assertEquals(c.id(), onMain(d -> {
				YoldaMusicPlayer.Queue q = YoldaMusicPlayer.queueOf(d);
				return q.list().get(q.index() + 1).id();
			}));
			waitIdle(1000);
			assertTrue("Eklenen şarkı ekranda", onMain(d -> find(d.findViewById(R.id.main_activity), "Son Durak") != null));
		} finally {
			ctx().getSharedPreferences(me.aap.fermata.ui.view.YoldaStyle.PREFS, Context.MODE_PRIVATE).edit().remove("muzik_dongu").commit();
			onMain(d -> YoldaLoop.apply(d, YoldaLoop.Mode.OFF));
		}
	}

	/** Ekranda görünen, ekran okuyucu adı bu olan öğe. */
	private static View named(View v, String desc) {
		if (v.isShown() && (v.getContentDescription() != null) && desc.contentEquals(v.getContentDescription())) return v;
		if (v instanceof ViewGroup g) {
			for (int i = 0; i < g.getChildCount(); i++) {
				View f = named(g.getChildAt(i), desc);
				if (f != null) return f;
			}
		}
		return null;
	}

	@Test
	public void vazgecinceDosyaKalmaz() {
		YtMusic.Track a = track("yoldatest03", "Son Durak");
		server.slow = true;
		YtOffline.start(a, stream(), null);
		assertTrue("İnmeye başlamalı", waitFor(10_000, () -> YtOffline.progress(a) > 0));
		YtOffline.cancel(a);
		assertEquals(-1, YtOffline.progress(a));
		server.slow = false;
		waitIdle(3000);
		assertFalse("Vazgeçilen şarkı listeye girmemeli", YtOffline.has(a));
		String[] left = new java.io.File(ctx().getFilesDir(), "muzik").list((d, n) -> n.startsWith("yoldatest03"));
		assertEquals("Yarım dosya kalmamalı", 0, (left == null) ? 0 : left.length);
	}

	// ---- yardımcılar ----

	private YtMusic.Track track(String id, String title) {
		return new YtMusic.Track("https://music.youtube.com/watch?v=" + id, title, "Deniz Arda",
				"http://127.0.0.1:" + server.port + "/" + id + ".png", 30);
	}

	private YtMusic.Stream stream() {
		return new YtMusic.Stream("http://127.0.0.1:" + server.port + "/ses", null, 30, null);
	}

	/** Kısık bir ton: 44,1 kHz, 16 bit, tek kanal. */
	private static byte[] wav(int sec) {
		int rate = 44100, n = rate * sec * 2;
		ByteBuffer b = ByteBuffer.allocate(44 + n).order(ByteOrder.LITTLE_ENDIAN);
		b.put("RIFF".getBytes(StandardCharsets.US_ASCII)).putInt(36 + n).put("WAVEfmt ".getBytes(StandardCharsets.US_ASCII));
		b.putInt(16).putShort((short) 1).putShort((short) 1).putInt(rate).putInt(rate * 2).putShort((short) 2)
				.putShort((short) 16).put("data".getBytes(StandardCharsets.US_ASCII)).putInt(n);
		for (int i = 0; i < n / 2; i++) b.putShort((short) (1500 * Math.sin(i * 2 * Math.PI * 220 / rate)));
		return b.array();
	}

	/** Range destekleyen küçük sunucu. */
	private static final class Server {
		final byte[] data;
		final ServerSocket ss;
		final int port;
		final AtomicInteger requests = new AtomicInteger();
		final AtomicInteger cutFirst = new AtomicInteger();
		volatile boolean slow;

		Server(byte[] data) throws Exception {
			this.data = data;
			ss = new ServerSocket(0, 20, InetAddress.getByName("127.0.0.1"));
			port = ss.getLocalPort();
			Thread th = new Thread(() -> {
				while (!ss.isClosed()) {
					try (Socket s = ss.accept()) {
						serve(s);
					} catch (Exception ignore) {
					}
				}
			});
			th.setDaemon(true);
			th.start();
		}

		private void serve(Socket s) throws Exception {
			java.io.BufferedReader r = new java.io.BufferedReader(new java.io.InputStreamReader(s.getInputStream()));
			String line = r.readLine(), range = null;
			if (line == null) return;
			boolean img = line.contains(".png");
			for (String h; ((h = r.readLine()) != null) && !h.isEmpty(); )
				if (h.toLowerCase(java.util.Locale.ROOT).startsWith("range:")) range = h.substring(h.indexOf('=') + 1).trim();
			OutputStream o = s.getOutputStream();
			if (img) {
				android.graphics.Bitmap bm = android.graphics.Bitmap.createBitmap(240, 240, android.graphics.Bitmap.Config.ARGB_8888);
				bm.eraseColor(0xFFC46A5B);
				ByteArrayOutputStream bo = new ByteArrayOutputStream();
				bm.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, bo);
				o.write(("HTTP/1.1 200 OK\r\nContent-Length: " + bo.size() + "\r\nConnection: close\r\n\r\n").getBytes());
				bo.writeTo(o);
				o.flush();
				return;
			}
			requests.incrementAndGet();
			int from = 0, to = data.length - 1;
			if (range != null) {
				String[] p = range.split("-");
				from = Integer.parseInt(p[0]);
				if (p.length > 1) to = Math.min(to, Integer.parseInt(p[1]));
			}
			int len = to - from + 1;
			o.write(("HTTP/1.1 206 Partial Content\r\nContent-Range: bytes " + from + "-" + to + "/" + data.length
					+ "\r\nContent-Length: " + len + "\r\nConnection: close\r\n\r\n").getBytes());
			if (cutFirst.getAndDecrement() > 0) len /= 2;
			for (int i = 0; i < len; i += 32768) {
				o.write(data, from + i, Math.min(32768, len - i));
				if (slow) Thread.sleep(150);
			}
			o.flush();
		}

		void close() {
			try {
				ss.close();
			} catch (Exception ignore) {
			}
		}
	}

	private static View find(View v, String text) {
		if ((v instanceof TextView t) && text.contentEquals(t.getText()) && v.isShown()) return v;
		if (v instanceof ViewGroup g) {
			for (int i = 0; i < g.getChildCount(); i++) {
				View f = find(g.getChildAt(i), text);
				if (f != null) return f;
			}
		}
		return null;
	}

	private static boolean click(View root, String text) {
		View v = find(root, text);
		return (v != null) && v.performClick();
	}

	/** Çalan ekrandaki indirme düğmesi. */
	private static YoldaDownloadButton button(View v) {
		return button(v, false);
	}

	private static YoldaDownloadButton button(View v, boolean inPlayer) {
		if (v instanceof YoldaNowPlaying) inPlayer = true;
		if (inPlayer && (v instanceof YoldaDownloadButton b) && b.isShown()) return b;
		if (v instanceof ViewGroup g) {
			for (int i = 0; i < g.getChildCount(); i++) {
				YoldaDownloadButton f = button(g.getChildAt(i), inPlayer);
				if (f != null) return f;
			}
		}
		return null;
	}

	private void shot(String name) {
		shell("mkdir -p " + SHOT_DIR);
		shell("screencap -p " + SHOT_DIR + "/" + name + ".png");
	}

	private static void shell(String cmd) {
		try (ParcelFileDescriptor pfd = InstrumentationRegistry.getInstrumentation().getUiAutomation().executeShellCommand(cmd);
				 FileInputStream in = new FileInputStream(pfd.getFileDescriptor())) {
			byte[] buf = new byte[1024];
			//noinspection StatementWithEmptyBody
			while (in.read(buf) > 0) ;
		} catch (Exception ex) {
			Log.w(TAG, "Kabuk komutu: " + cmd, ex);
		}
	}

	private interface Fn<T> {
		T apply(MainActivityDelegate a);
	}

	private <T> T onMain(Fn<T> fn) {
		AtomicReference<T> ref = new AtomicReference<>();
		AtomicReference<RuntimeException> fail = new AtomicReference<>();
		YoldaIdle.run(scenario, act -> {
			try {
				ref.set(fn.apply(MainActivityDelegate.get(act)));
			} catch (RuntimeException ex) {
				fail.set(ex);
			}
		});
		if (fail.get() != null) throw fail.get();
		return ref.get();
	}

	private static boolean waitFor(long ms, BooleanSupplier cond) {
		long end = SystemClock.elapsedRealtime() + ms;
		while (SystemClock.elapsedRealtime() < end) {
			if (cond.getAsBoolean()) return true;
			waitIdle(300);
		}
		return cond.getAsBoolean();
	}

	private static void waitIdle(long ms) {
		YoldaIdle.idle();
		try {
			Thread.sleep(ms);
		} catch (InterruptedException ignore) {
		}
		YoldaIdle.idle();
	}

	private static Context ctx() {
		return InstrumentationRegistry.getInstrumentation().getTargetContext();
	}
}
