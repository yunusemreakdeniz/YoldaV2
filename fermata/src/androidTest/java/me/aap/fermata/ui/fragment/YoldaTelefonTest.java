package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.app.UiAutomation;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.os.ParcelFileDescriptor;
import android.os.SystemClock;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.widget.TextView;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import me.aap.fermata.R;
import me.aap.fermata.media.lib.MediaLib;
import me.aap.fermata.media.yt.YtMusic;
import me.aap.fermata.ui.activity.MainActivity;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.view.VideoView;
import me.aap.fermata.ui.view.YoldaAlertOverlay;
import me.aap.fermata.ui.view.YoldaChannelRail;
import me.aap.fermata.ui.view.YoldaGlass;
import me.aap.fermata.ui.view.YoldaQualityPill;
import me.aap.fermata.ui.view.YoldaSeekLine;
import me.aap.fermata.ui.view.YoldaStationTile;
import me.aap.fermata.ui.view.YoldaStyle;

/**
 * Kullanıcının telefonunda (yatay 859×396 dp, solda kamera çentiği, Liquid Metal, Tek Cam) bildirdiği hatalar; her test o
 * ekranı aynı ölçüde kurup gerçek dokunuşla dener.
 */
@RunWith(AndroidJUnit4.class)
public class YoldaTelefonTest {
	private static final String TAG = "YoldaTelefon", SHOT_DIR = "/data/local/tmp/yolda-ui";
	private ActivityScenario<MainActivity> scenario;

	@Before
	public void start() {
		MainActivityDelegate.skipSetupThisRun = true;
		for (String p : new String[]{"RECORD_AUDIO", "POST_NOTIFICATIONS", "ACCESS_FINE_LOCATION", "ACCESS_COARSE_LOCATION",
				"READ_EXTERNAL_STORAGE", "READ_MEDIA_AUDIO", "READ_MEDIA_VIDEO", "READ_MEDIA_IMAGES"}) { // izin penceresi ekranı örtüyordu
			try {
				ui().grantRuntimePermission(ctx().getPackageName(), "android.permission." + p);
			} catch (Exception ignore) {
			}
		}
		prefs().edit().putBoolean("wake_enabled", false).putInt(YoldaDeckFragment.PREF_PANO_SIZE, 2).commit();
		screen(859, 396);
		YoldaGlass.setStyle(ctx(), "metal");
		launch();
		onMain(a -> {
			((YoldaDeckFragment) a.getActiveFragment()).setHomeView("tek");
			return null;
		});
		SystemClock.sleep(2500);
	}

	@After
	public void stop() {
		try {
			onMain(a -> {
				a.getControlPanel().closePlayer();
				((YoldaDeckFragment) a.showFragment(R.id.home_fragment)).setHomeView("deck");
				return null;
			});
		} catch (Throwable ignore) {
		}
		if (scenario != null) scenario.close();
		YoldaGlass.setStyle(ctx(), YoldaGlass.CLASSIC);
		prefs().edit().remove(YoldaDeckFragment.PREF_PANO_SIZE).commit();
		shell("wm size reset");
		shell("wm density reset");
	}

	/** Şarkı durunca ana ekranın ortası boşalmaz: sanatçı, ilerleme çizgisi ve önceki / sonraki çalarkenki gibi kalır. */
	@Test
	public void duranSarkiAyniKalir() {
		SharedPreferences hist = YoldaPlayHistory.prefsForTest(ctx());
		String rec = prefs().getString("ytm_recent", null), old = hist.getString("l", null);
		try {
			List<YtMusic.Track> l = new ArrayList<>();
			l.add(new YtMusic.Track("https://music.youtube.com/watch?v=yoldatest01", "Ey Aşk", "Sezen Aksu", null, 243));
			l.add(new YtMusic.Track("https://music.youtube.com/watch?v=yoldatest02", "Gesi Bağları", "Barış Manço", null, 200));
			prefs().edit().putString("ytm_recent", MusicFragment.encode(l, 9)).commit();
			YoldaPlayHistory.add(ctx(), "ytm://yoldatest01", "Ey Aşk", "Müzik", null, 0, 0);
			launch();
			SystemClock.sleep(3000);
			shot("tel_duran_sarki");
			String why = onMain(a -> {
				View r = a.getActiveFragment().getView();
				StringBuilder b = new StringBuilder();
				if (byText(r, "Sezen Aksu") == null) b.append("sanatçı yok ");
				for (String d : new String[]{"Önceki", "Sonraki", "Oynat / duraklat"}) if (byDesc(r, d) == null) b.append(d).append(" yok ");
				View line = find(r, YoldaSeekLine.class);
				if (line == null) b.append("ilerleme çizgisi yok ");
				return b.toString();
			});
			assertTrue("Duran şarkı: " + why, why.isEmpty());
		} finally {
			prefs().edit().putString("ytm_recent", rec).commit();
			hist.edit().putString("l", old).commit();
		}
	}

	/**
	 * Telefondaki kendi videon "CANLI TV" görünüyor, ilerlemesi ve sarması yoktu; telefon dikeye dönünce ana sayfanın üst
	 * yarısı boş kalıyordu (kullanıcı 28 Ara).
	 */
	@Test
	public void telefonVideosu() throws Exception {
		java.io.File f = new java.io.File(ctx().getCacheDir(), "yolda_video.mp4");
		shell("screenrecord --time-limit 6 --size 640x360 /data/local/tmp/yolda_video.mp4");
		try (ParcelFileDescriptor p = ui().executeShellCommand("cat /data/local/tmp/yolda_video.mp4"); FileInputStream in = new FileInputStream(p.getFileDescriptor());
				 java.io.FileOutputStream out = new java.io.FileOutputStream(f)) {
			byte[] buf = new byte[65536];
			for (int n; (n = in.read(buf)) > 0; ) out.write(buf, 0, n);
		}
		org.junit.Assume.assumeTrue("Deneme videosu çekilemedi: " + f.length(), f.length() > 2000);
		onMain(a -> {
			var it = new YoldaMedia.Item(android.net.Uri.fromFile(f), "Tatil videosu", "Kamera", 6000, 0);
			a.getBody().playItem(YoldaStations.video(a.getLib(), it));
			return null;
		});
		assertTrue("Video açılmadı", waitFor(15_000, () -> onMain(a -> a.getCurrentPlayable() != null)));
		// duran ekranın kaydı bir iki saniye sürebiliyor: bitmeden hemen bakılır, biterse yeniden açılır
		String why = "";
		for (int i = 0; i < 12; i++) {
			SystemClock.sleep(400);
			if (i > 0 && onMain(a -> a.getCurrentPlayable() == null)) onMain(a -> {
				a.getBody().playItem(YoldaStations.video(a.getLib(), new YoldaMedia.Item(android.net.Uri.fromFile(f), "Tatil videosu", "Kamera", 6000, 0)));
				return null;
			});
			why = ownVideo();
			if (why.isEmpty()) break;
		}
		shot("tel_kendi_videom");
		assertTrue("Kendi videom: " + why, why.isEmpty());
		YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT));
		SystemClock.sleep(5000);
		shot("tel_kendi_videom_dikey");
		why = onMain(a -> {
			if (a.getActiveFragmentId() != R.id.home_fragment) return "";
			View srl = a.getBody().findViewById(R.id.swiperefresh);
			return a.getBody().isBothMode() || (srl.getTop() > a.getBody().getHeight() / 8) ? "ana sayfanın üstü boş: " + srl.getTop() : "";
		});
		assertTrue(why, why.isEmpty());
	}

	private String ownVideo() {
		return onMain(a -> {
			var pi = a.getCurrentPlayable();
			StringBuilder b = new StringBuilder();
			if (pi == null) return "çalan yok";
			if (pi.isStream()) b.append("canlı yayın sayılıyor ");
			if (!pi.isSeekable()) b.append("sarılamıyor ");
			if (me.aap.fermata.ui.view.YoldaNowPlaying.durationOf(pi) <= 0) b.append("süresi yok ");
			for (View v : all(a.findViewById(R.id.main_activity)))
				if ((v instanceof TextView t) && v.isShown() && (t.getText().toString().contains("CANLI") || t.getText().toString().contains("canlı yayın"))) b.append("ekranda \"").append(t.getText()).append("\" ");
			return b.toString();
		});
	}

	private static List<View> all(View v) {
		List<View> l = new ArrayList<>();
		l.add(v);
		if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) l.addAll(all(g.getChildAt(i)));
		return l;
	}

	/** Ana ekrandaki simgenin rengi telefonda Görünüm sayfasından seçilir (araçta bu satır yok). */
	@Test
	public void simgeRengiSecilir() {
		onMain(a -> {
			YoldaMenuFragment.open(a, YoldaMenuFragment.LOOK);
			return null;
		});
		SystemClock.sleep(1500);
		shot("tel_gorunum");
		boolean ok = onMain(a -> {
			View v = byText(a.getActiveFragment().getView(), "Telefondaki simge");
			while ((v != null) && !v.isClickable()) v = (v.getParent() instanceof View p) ? p : null;
			return (v != null) && v.performClick();
		});
		assertTrue("Telefondaki simge satırı yok ya da tıklanmıyor", ok);
		SystemClock.sleep(1500);
		shot("tel_simge_sec");
		String s = onMain(a -> {
			YoldaMenuFragment f = (YoldaMenuFragment) a.getActiveFragment();
			String p = f.page() + ((byText(f.getView(), "Turkuaz") != null) ? "" : " (renkler yok)");
			a.yoldaBack();
			return p + " → " + f.page();
		});
		assertEquals("Simge renkleri sayfa içinde açılır, Geri Görünüm'e döner", YoldaMenuFragment.PICK + " → " + YoldaMenuFragment.LOOK, s);
	}

	/** Uygulamanın alanı kamera çentiği yüzünden ekrandan darken de radar uyarısı içinde kalır (sağdan taşıyordu). */
	@Test
	public void uyariCentikliEkranda() {
		int cut = Math.round(47 * density());
		int[] was = onMain(a -> {
			View v = a.findViewById(android.R.id.content);
			int[] p = {v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingRight(), v.getPaddingBottom()};
			v.setPadding(cut, p[1], p[2], p[3]);
			return p;
		});
		SystemClock.sleep(1500);
		boolean gps = YoldaRadar.ignoreGps;
		try {
			YoldaRadar.ignoreGps = true;
			onMain(a -> {
				YoldaRadar.ahead = new YoldaRadarCore.Ahead(new YoldaRadarCore.Cam(7, 41, 29, 70, 0, 'r'), 420);
				YoldaRadar.speed = 0;
				YoldaRadar.alertKind = 'r';
				YoldaAlertOverlay.show(a, "500 metre sonra radar, hız sınırı 70", false);
				return null;
			});
			SystemClock.sleep(1200);
			shot("tel_uyari_centik");
			String why = onMain(a -> {
				ViewGroup host = a.findViewById(R.id.main_activity);
				YoldaAlertOverlay o = null;
				for (int i = 0; i < host.getChildCount(); i++) if (host.getChildAt(i) instanceof YoldaAlertOverlay x) o = x;
				if (o == null) return "uyarı yok";
				int[] h = box(host), c = box(o.getChildAt(0)), r = box(a.getYoldaRail());
				if (c[0] + c[2] > h[0] + h[2] - 4) return "sağdan taşıyor " + (c[0] + c[2]) + " > " + (h[0] + h[2]);
				if (c[0] < r[0] + r[2] - 2) return "sol sütunun üstünde " + c[0] + " < " + (r[0] + r[2]);
				return "";
			});
			assertTrue("Uyarı: " + why, why.isEmpty());
		} finally {
			YoldaRadar.ahead = null;
			YoldaRadar.ignoreGps = gps;
			onMain(a -> {
				a.findViewById(android.R.id.content).setPadding(was[0], was[1], was[2], was[3]);
				return null;
			});
		}
	}

	/** Videonun üstündeki düğmeler yalnız ekrana dokununca görünür, süresi dolunca kaybolur; kanal şeridi çubuğun üstünde. */
	@Test
	public void videoDugmeleriDokununca() {
		MediaLib.PlayableItem ch = firstTv();
		onMain(a -> { // TV sayfasından açılır: ana ekranda başlatılan yayın ortadaki alanda oynar
			ChannelsFragment.openSegment(a, false);
			return null;
		});
		SystemClock.sleep(2000);
		onMain(a -> {
			a.getBody().playItem(ch);
			return null;
		});
		assertTrue("Video kipi", waitFor(10_000, () -> onMain(a -> a.getBody().isVideoMode() && (a.getBody().getVideoView() != null))));
		SystemClock.sleep(2000);
		shot("tel_video_1sade");
		assertTrue("Dokunmadan düğme görünmemeli: " + videoButtons(), videoButtons().isEmpty());
		int[] v = onMain(a -> box(a.getBody().getVideoView()));
		tap(v[0] + v[2] * .5f, v[1] + v[3] * .3f);
		assertTrue("Dokununca düğmeler gelmeli: " + videoButtons(), waitFor(3000, () -> videoButtons().size() >= 3));
		waitFor(8000, () -> onMain(a -> rail(a).channelCount() > 3));
		SystemClock.sleep(1500);
		shot("tel_video_2dokununca");
		String why = onMain(a -> {
			StringBuilder b = new StringBuilder();
			int[] r = box(rail(a)), c = box(a.getControlPanel()), vv = box(a.getBody().getVideoView());
			if ((a.getControlPanel().getVisibility() == View.VISIBLE) && (r[1] + r[3] > c[1] + 2)) b.append("şerit çubuğun altında ");
			if (r[1] < vv[1] + vv[3] * .4f) b.append("şerit görüntünün ortasını kapatıyor ");
			if (a.getFloatingButton().isShown()) b.append("ortada yuvarlak düğme ");
			if (a.getControlPanel().getVisibility() == View.VISIBLE) b.append("altta oynatıcı çubuğu var ");
			if (r[1] + r[3] < vv[1] + vv[3] - Math.round(24 * density())) b.append("şeridin altında boşluk ");
			return b.toString();
		});
		assertTrue(why, why.isEmpty());
		org.junit.Assume.assumeTrue("yayın bu ağdan açılmadı", onMain(a -> a.getBody().isVideoMode())); // TRT 1 yurt dışından bazen kapalı: video kipi kapanır
		for (int i = 0; (i < 3) && ((i == 0) || videoButtons().isEmpty()); i++) { // yavaş emülatörde süre tam bu sırada dolup gizlenebilir
			onMain(a -> {
				if (a.isYoldaVideoUi()) a.getControlPanel().keepVideoControls();
				else a.getControlPanel().onTouch(a.getBody().getVideoView());
				return null;
			});
			SystemClock.sleep(400);
			waitFor(2000, () -> videoButtons().size() >= 3);
		}
		List<String> pb = videoButtons();
		org.junit.Assume.assumeTrue("yayın bu ağda yarıda kesildi", !pb.isEmpty() || onMain(a -> a.getBody().isVideoMode()));
		assertTrue("Üstte duraklat düğmesi olmalı: " + pb, pb.contains("Duraklat") || pb.contains("Sürdür"));
		why = onMain(a -> { // üstteki düğmeler birbirine binmesin
			ViewGroup h = a.findViewById(R.id.main_activity);
			List<View> l = new ArrayList<>();
			for (int i = 0; i < h.getChildCount(); i++) {
				View c = h.getChildAt(i);
				if ((c.getVisibility() == View.VISIBLE) && (c.getAlpha() > .1f) && ((c instanceof YoldaQualityPill)
						|| List.of("Geri", "Duraklat", "Sürdür", "Küçült", "Tam ekran", "Videoyu kapat").contains(String.valueOf(c.getContentDescription())))) l.add(c);
			}
			StringBuilder b = new StringBuilder();
			for (int i = 0; i < l.size(); i++) for (int k = i + 1; k < l.size(); k++) {
				int[] p = box(l.get(i)), q = box(l.get(k));
				if ((p[0] < q[0] + q[2]) && (q[0] < p[0] + p[2]) && (p[1] < q[1] + q[3]) && (q[1] < p[1] + p[3]))
					b.append(l.get(i).getContentDescription()).append(" / ").append(l.get(k).getContentDescription()).append(' ');
			}
			return b.toString();
		});
		assertTrue("Üst üste düğme: " + why, why.isEmpty());
		for (int i = 0; i < 2; i++) { // büyüt, sonra küçült: simgesi de değişir
			boolean big = onMain(a -> {
				if (!a.isYoldaVideoUi()) a.getControlPanel().onTouch(a.getBody().getVideoView());
				ViewGroup h = a.findViewById(R.id.main_activity);
				View b = null;
				for (int k = 0; k < h.getChildCount(); k++) {
					String d = String.valueOf(h.getChildAt(k).getContentDescription());
					if ((h.getChildAt(k).getVisibility() == View.VISIBLE) && (d.equals("Tam ekran") || d.equals("Küçült"))) b = h.getChildAt(k);
				}
				org.junit.Assert.assertNotNull("Tam ekran düğmesi yok", b);
				boolean grow = "Tam ekran".contentEquals(b.getContentDescription());
				b.performClick();
				org.junit.Assert.assertEquals("Düğme değişmeli", grow ? "Küçült" : "Tam ekran", String.valueOf(b.getContentDescription()));
				return grow;
			});
			SystemClock.sleep(900);
			onMain(a -> {
				if (!a.isYoldaVideoUi()) a.getControlPanel().onTouch(a.getBody().getVideoView());
				return null;
			});
			SystemClock.sleep(600);
			shot("tel_video_2c_" + (big ? "buyuk" : "alanda"));
		}
		if (waitFor(12_000, () -> onMain(a -> a.getMediaSessionCallback().isPlaying()))) {
			onMain(a -> { // duraklat düğmesi yayını durdurur, simgesi değişir
				if (!a.isYoldaVideoUi()) a.getControlPanel().onTouch(a.getBody().getVideoView());
				View p = byDesc(a.findViewById(R.id.main_activity), "Duraklat");
				org.junit.Assert.assertNotNull("Duraklat düğmesi yok", p);
				p.performClick();
				return null;
			});
			assertTrue("Duraklamalı", waitFor(4000, () -> onMain(a -> !a.getMediaSessionCallback().isPlaying())));
			assertTrue("Simge ▶ olmalı", waitFor(3000, () -> onMain(a -> byDesc(a.findViewById(R.id.main_activity), "Sürdür") != null)));
			SystemClock.sleep(2500); // canlı yayın kapanmaz: video ekranı ve kanal yerinde bekler
			assertTrue("Duraklatınca video kapanmamalı", onMain(a -> a.isVideoMode() && (a.getCurrentPlayable() != null)
					&& (a.getMediaSessionCallback().getPlaybackState().getState() == android.support.v4.media.session.PlaybackStateCompat.STATE_PAUSED)));
			shot("tel_video_2b_durdu");
			onMain(a -> {
				if (!a.isYoldaVideoUi()) a.getControlPanel().onTouch(a.getBody().getVideoView());
				return byDesc(a.findViewById(R.id.main_activity), "Sürdür").performClick();
			});
			assertTrue("Sürdürünce yayın yeniden açılmalı", waitFor(20_000, () -> onMain(a -> a.getMediaSessionCallback().isPlaying() && a.isVideoMode())));
		}
		if (onMain(a -> rail(a).getVisibility() != View.VISIBLE)) onMain(a -> a.getControlPanel().onTouch(a.getBody().getVideoView()));
		SystemClock.sleep(600);
		onMain(a -> rail(a).clickChannel(1)); // şeritten geçince düğmeler sürelerini doldurup kaybolur (takılı kalıyordu)
		assertTrue("Süre dolunca kaybolmalı: " + videoButtons(), waitFor(14_000, () -> videoButtons().isEmpty() && onMain(a -> rail(a).getVisibility() != View.VISIBLE)));
		shot("tel_video_3sonra");
	}

	/**
	 * YouTube sayfasında çalan şarkı: dokununca site değil kendi oynatıcımız açılır, oradan Müzik sayfasına dönülür, site
	 * ekrandayken Geri şarkıyı kesmeden Müzik sayfasına geçer; ana ekranda video penceresi değil küçük oynatıcı durur.
	 * Gerçek video (www.youtube.com) eskisi gibi YouTube sayfasına gider. Ağ gerekmez: sayfanın yerine sahte motor.
	 */
	@Test
	public void sitedekiSarkiOynaticida() {
		YtMusic.Track tr = new YtMusic.Track("https://music.youtube.com/watch?v=yoldatest01", "Med Cezir", "Ceza", null, 254);
		SharedPreferences hist = YoldaPlayHistory.prefsForTest(ctx());
		String old = hist.getString("l", null);
		List<String> fails = new ArrayList<>();
		try {
			fakeTube("https://music.youtube.com/watch?v=yoldatest01", tr);
			onMain(a -> a.showFragment(R.id.home_fragment));
			SystemClock.sleep(3500);
			shot("tel_site_1ana");
			fails.add(onMain(a -> {
				View r = a.getActiveFragment().getView();
				StringBuilder b = new StringBuilder();
				View n = byText(r, "Med Cezir"), s = byText(r, "Ceza"), c = byDesc(r, "Çalanın kapağı: oynatıcıyı aç");
				if (n == null) b.append("şarkı adı yok ");
				if (s == null) b.append("sanatçı yok ");
				if (byDesc(r, "Video alanını küçült") != null) b.append("video penceresi duruyor ");
				if (c == null) b.append("kapak yok ");
				else if (c.getWidth() > r.getWidth() * .4f) b.append("kapak büyük ").append(c.getWidth());
				if (find(r, YoldaSeekLine.class) == null) b.append("ilerleme çizgisi yok ");
				return b.toString();
			}));
			onMain(a -> {
				me.aap.fermata.ui.view.YoldaNowPlaying.open(a);
				return null;
			});
			SystemClock.sleep(2000);
			shot("tel_site_2oynatici");
			if (!onMain(me.aap.fermata.ui.view.YoldaNowPlaying::isShown)) fails.add("dokununca oynatıcı açılmadı");
			if (onMain(MainActivityDelegate::getActiveFragmentId) == R.id.youtube_fragment) fails.add("YouTube sitesi açıldı");
			View list = onMain(a -> byDesc(a.findViewById(R.id.main_activity), "Müzik sayfası"));
			if (list == null) fails.add("Müzik sayfası düğmesi yok");
			else {
				onMain(a -> list.performClick());
				SystemClock.sleep(1500);
				if (onMain(MainActivityDelegate::getActiveFragmentId) != R.id.yolda_music) fails.add("düğme Müzik sayfasına götürmedi");
				if (onMain(me.aap.fermata.ui.view.YoldaNowPlaying::isShown)) fails.add("oynatıcı kapanmadı");
			}
			for (boolean rail : new boolean[]{true, false}) { // site ekranda: sütundaki Geri ve telefonun geri tuşu
				onMain(a -> a.showFragment(R.id.youtube_fragment));
				SystemClock.sleep(1500);
				shot("tel_site_3site" + rail);
				onMain(a -> {
					if (rail) a.yoldaBack();
					else a.onBackPressed();
					return null;
				});
				SystemClock.sleep(1200);
				if (onMain(MainActivityDelegate::getActiveFragmentId) != R.id.yolda_music) fails.add("siteden geri Müzik sayfasına gelmedi, sütun " + rail);
				if (!onMain(a -> a.getMediaSessionCallback().isPlaying())) fails.add("geri şarkıyı kesti, sütun " + rail);
			}
			onMain(a -> {
				a.yoldaBack();
				return null;
			});
			SystemClock.sleep(1200);
			if (onMain(MainActivityDelegate::getActiveFragmentId) == R.id.youtube_fragment) fails.add("geri siteye döndü");
			shot("tel_site_4geri");

			fakeTube("https://www.youtube.com/watch?v=yoldafilm01", null); // gerçek video
			onMain(a -> {
				a.showFragment(R.id.home_fragment);
				me.aap.fermata.ui.view.YoldaNowPlaying.open(a);
				return null;
			});
			SystemClock.sleep(1200);
			if (onMain(MainActivityDelegate::getActiveFragmentId) != R.id.youtube_fragment) fails.add("gerçek video YouTube sayfasını açmadı");
		} finally {
			me.aap.fermata.ui.view.YoldaNowPlaying.setExternal(null);
			onMain(a -> {
				a.getMediaSessionCallback().onStop();
				return null;
			});
			hist.edit().putString("l", old).commit();
		}
		fails.removeIf(String::isEmpty);
		assertTrue(fails.toString(), fails.isEmpty());
	}

	private void fakeTube(String url, YtMusic.Track song) {
		onMain(a -> {
			var cb = a.getMediaSessionCallback();
			SahteYoutube e = new SahteYoutube(a, url);
			cb.setEngine(e);
			me.aap.fermata.ui.view.YoldaNowPlaying.setExternal((song == null) ? null
					: new me.aap.fermata.ui.view.YoldaNowPlaying.External(song, List.of(song), 0));
			cb.onEngineStarted(e);
			return null;
		});
		assertTrue("Sahte sayfa çalmalı", waitFor(5000, () -> onMain(a -> a.getMediaSessionCallback().isPlaying())));
	}

	/** YouTube sayfasının motoru yerine: uygulama motoru sınıf adından tanır. */
	private static final class SahteYoutube implements me.aap.fermata.media.engine.MediaEngine {
		private final Oge src;

		SahteYoutube(MainActivityDelegate a, String url) {
			src = new Oge(url, new me.aap.fermata.media.lib.ExtRoot("youtube", a.getLib()));
		}

		private static final class Oge extends me.aap.fermata.media.lib.ExtPlayable {
			Oge(String url, me.aap.fermata.media.lib.ExtRoot root) {
				super("youtube:test", root, me.aap.utils.vfs.generic.GenericFileSystem.getInstance().create(url));
			}

			@Override
			public boolean isVideo() {
				return true;
			}

			@Override
			public boolean isSeekable() {
				return true;
			}
		}

		@Override
		public int getId() {
			return me.aap.fermata.media.pref.MediaPrefs.MEDIA_ENG_YT;
		}

		@Override
		public void prepare(MediaLib.PlayableItem s) {
		}

		@Override
		public void start() {
		}

		@Override
		public void stop() {
		}

		@Override
		public void pause() {
		}

		@Override
		public MediaLib.PlayableItem getSource() {
			return src;
		}

		@Override
		public me.aap.utils.async.FutureSupplier<Long> getDuration() {
			return me.aap.utils.async.Completed.completed(254_000L);
		}

		@Override
		public me.aap.utils.async.FutureSupplier<Long> getPosition() {
			return me.aap.utils.async.Completed.completed(60_000L);
		}

		@Override
		public void setPosition(long p) {
		}

		@Override
		public me.aap.utils.async.FutureSupplier<Float> getSpeed() {
			return me.aap.utils.async.Completed.completed(1f);
		}

		@Override
		public void setSpeed(float s) {
		}

		@Override
		public void setVideoView(VideoView v) {
		}

		@Override
		public float getVideoWidth() {
			return 0;
		}

		@Override
		public float getVideoHeight() {
			return 0;
		}

		@Override
		public boolean isSplitModeSupported() {
			return false;
		}

		@Override
		public void close() {
		}
	}

	private List<String> videoButtons() {
		return onMain(a -> {
			List<String> l = new ArrayList<>();
			ViewGroup h = a.findViewById(R.id.main_activity);
			for (int i = 0; i < h.getChildCount(); i++) {
				View c = h.getChildAt(i);
				if ((c.getVisibility() != View.VISIBLE) || (c.getAlpha() < .1f)) continue;
				String d = String.valueOf(c.getContentDescription());
				if (c instanceof YoldaQualityPill) l.add("kalite");
				else if (d.equals("Geri") || d.equals("Videoyu kapat") || d.equals("Tam ekran") || d.equals("Küçült") || d.equals("Duraklat") || d.equals("Sürdür")) l.add(d);
			}
			return l;
		});
	}

	/** TV ve Radyo karoları: adlar kesik değil, iki sıra ekranda, üstünü kapatan arama kutusu yok. */
	@Test
	public void kanalKarolari() {
		List<String> fails = new ArrayList<>();
		for (boolean radio : new boolean[]{true, false}) {
			onMain(a -> {
				ChannelsFragment.openSegment(a, radio);
				return null;
			});
			if (!waitFor(20_000, () -> !tiles().isEmpty())) fails.add("karo yok");
			SystemClock.sleep(3000);
			onMain(a -> { // sahneyi geç
				View t = tiles(a).get(0);
				android.view.ViewParent p = t.getParent();
				while (!(p instanceof android.widget.ScrollView)) p = p.getParent();
				android.widget.ScrollView sc = (android.widget.ScrollView) p;
				android.graphics.Rect r = new android.graphics.Rect(0, 0, t.getWidth(), t.getHeight());
				sc.offsetDescendantRectToMyCoords(t, r);
				sc.scrollTo(0, Math.max(0, r.top - Math.round(12 * density())));
				return null;
			});
			SystemClock.sleep(1500);
			shot("tel_karo_" + (radio ? "radyo" : "tv"));
			String why = onMain(a -> {
				int full = 0;
				StringBuilder b = new StringBuilder();
				for (YoldaStationTile t : tiles(a)) {
					android.graphics.Rect r = new android.graphics.Rect();
					if (t.getGlobalVisibleRect(r) && (r.height() >= t.getHeight() - 2)) full++;
					b.append(cut(t));
				}
				if (full < 8) b.append("tam görünen karo ").append(full);
				return b.toString();
			});
			if (!why.isEmpty()) fails.add((radio ? "radyo: " : "tv: ") + why);
		}
		assertTrue(fails.toString(), fails.isEmpty());
	}

	/** Kaydırırken yağmur ve kar donmaz: zemin kaydırma karelerinin en az üçte birinde ilerler (eskiden saniyede 11 kareye iniyordu). */
	@Test
	public void kaydirirkenYagmurAkar() {
		List<String> fails = new ArrayList<>();
		shell("settings put global animator_duration_scale 1");
		try {
			for (int i = 0; i < 40 && !onMain(a -> android.animation.ValueAnimator.areAnimatorsEnabled()); i++) SystemClock.sleep(200);
			for (String look : new String[]{"metal", "liquid"}) {
				YoldaGlass.setStyle(ctx(), look);
				for (int scene : new int[]{me.aap.fermata.ui.view.YoldaSky.RAIN, me.aap.fermata.ui.view.YoldaSky.SNOW}) {
					String nm = look + ((scene == me.aap.fermata.ui.view.YoldaSky.RAIN) ? "_yagmur" : "_kar");
					me.aap.fermata.ui.view.YoldaSky.forced = scene;
					launch();
					onMain(a -> {
						ChannelsFragment.openSegment(a, true);
						return null;
					});
					if (!waitFor(20_000, () -> !tiles().isEmpty())) fails.add(nm + " karo yok");
					SystemClock.sleep(3000);
					if (!waitFor(10_000, () -> !tiles().isEmpty())) fails.add(nm + " karolar kayboldu"); // liste ağdan yenilenirken bir an boş kalıyor
					int[] st = new int[4]; // çizilen kare, en uzun ara, bitti
					java.util.concurrent.CountDownLatch done = new java.util.concurrent.CountDownLatch(1);
					int before = me.aap.fermata.ui.view.YoldaGlow.skyFrames();
					onMain(a -> {
						android.view.ViewParent p = tiles(a).get(0).getParent();
						while (!(p instanceof android.widget.ScrollView)) p = p.getParent();
						android.widget.ScrollView sc = (android.widget.ScrollView) p;
						int max = sc.getChildAt(0).getHeight() - sc.getHeight();
						long t0 = System.nanoTime();
						android.view.Choreographer.getInstance().postFrameCallback(new android.view.Choreographer.FrameCallback() {
							long last = t0;

							@Override
							public void doFrame(long t) {
								st[0]++;
								st[1] = Math.max(st[1], (int) ((t - last) / 1_000_000));
								last = t;
								float k = (t - t0) / 4e9f;
								if (k >= 1) done.countDown();
								else {
									sc.scrollTo(0, Math.round(max * (.5f - .5f * (float) Math.cos(k * 4 * Math.PI))));
									android.view.Choreographer.getInstance().postFrameCallback(this);
								}
							}
						});
						return null;
					});
					try {
						done.await(12, TimeUnit.SECONDS);
					} catch (InterruptedException ignore) {
					}
					int sky = me.aap.fermata.ui.view.YoldaGlow.skyFrames() - before;
					Log.i(TAG, "PERF kaydırma " + nm + ": " + st[0] + " kare, yağış " + sky + " kare, en uzun ara " + st[1] + " ms");
					shot("tel_kaydir_" + nm);
					if (sky < Math.min(40, st[0] / 3)) fails.add(nm + " " + st[0] + " karede yağış " + sky);
				}
			}
		} finally {
			me.aap.fermata.ui.view.YoldaSky.forced = -1;
			YoldaGlass.setStyle(ctx(), "metal");
			shell("settings put global animator_duration_scale 0");
		}
		assertTrue(fails.toString(), fails.isEmpty());
	}

	/** Tarayıcı gerçek dokunuşla: bağlantı, yeni sekme isteyen bağlantı, alttaki düğme; telefonda ve araçta. */
	@Test
	public void tarayiciDokunma() throws Exception {
		List<String> fails = new ArrayList<>();
		try (Site site = new Site()) {
			for (int mode : new int[]{0, 1}) {
				mirroring(mode);
				launch();
				String nm = (mode == 0) ? "tel" : "arac";
				onMain(a -> a.showFragment(R.id.web_browser_fragment));
				SystemClock.sleep(3000);
				shot("tel_tarayici_" + nm + "_1baslangic");
				String home = site.url("ana");
				open(home);
				if (!waitFor(15_000, () -> url().equals(home))) {
					fails.add(nm + ": sayfa açılmadı " + url());
					continue;
				}
				SystemClock.sleep(1500);
				shot("tel_tarayici_" + nm + "_2sayfa");
				for (String[] k : new String[][]{{"a", "ikinci"}, {"b", "ucuncu"}}) {
					touch(k[0]);
					if (!waitFor(8000, () -> url().contains(k[1]))) fails.add(nm + ": bağlantıya dokununca açılmadı (" + k[1] + ") " + url());
					onMain(a -> {
						a.yoldaBack();
						return null;
					});
					if (!waitFor(8000, () -> url().equals(home))) {
						fails.add(nm + ": geri önceki sayfaya dönmedi " + url());
						open(home);
						waitFor(8000, () -> url().equals(home));
					}
					SystemClock.sleep(1200);
				}
				touch("c"); // sayfanın en altına sabitli "Kabul et": üstünde yüzen çubuk yok
				if (!waitFor(5000, () -> url().contains("#kabul"))) fails.add(nm + ": en alttaki düğme çalışmadı " + url());
				onMain(a -> {
					try {
						Object f = a.getActiveFragment();
						f.getClass().getMethod("yoldaSearch").invoke(f);
					} catch (Exception ex) {
						throw new RuntimeException(ex);
					}
					return null;
				});
				SystemClock.sleep(1200);
				shot("tel_tarayici_" + nm + "_3yaz");
				boolean typing = onMain(a -> ((MainActivity) a.getContext()).getCurrentFocus() instanceof android.widget.EditText);
				if (!typing) fails.add(nm + ": adres kutusu yazmaya açılmadı");
				onMain(a -> {
					a.yoldaBack();
					return null;
				});
			}
		} finally {
			mirroring(0);
		}
		assertTrue(String.join("\n", fails), fails.isEmpty());
	}

	/** Müzik ve YouTube önerileri: birden çok bölüm (ağ gerekir). */
	@Test
	public void oneriler() {
		onMain(a -> a.showFragment(R.id.yolda_music));
		boolean ok = waitFor(60_000, () -> onMain(a -> byText(a.getActiveFragment().getView(), "Bugün senin için") != null));
		SystemClock.sleep(15_000);
		shot("tel_oneri_muzik");
		onMain(a -> a.showFragment(R.id.yolda_youtube));
		waitFor(40_000, () -> onMain(a -> byText(a.getActiveFragment().getView(), "Bugün senin için") != null));
		SystemClock.sleep(12_000);
		shot("tel_oneri_youtube");
		org.junit.Assume.assumeTrue("Müzik araması bu ağdan yanıt vermedi", ok);
	}

	/**
	 * Karta dokununca açılır pencere değil sayfa gelir (Spor, Deprem, Bakım, Mesaj, Podcast, Favoriler, Medya, Takvim):
	 * telefonda yatay ve dik, araçta. Kesik yazı, taşma, 48 dp altı düğme yok.
	 */
	@Test
	public void kartSayfalari() throws Exception {
		seed();
		List<String> fails = new ArrayList<>();
		try {
			for (String form : new String[]{"yatay", "dik", "arac"}) {
				mirroring(form.equals("arac") ? 1 : 0);
				launch();
				if (form.equals("dik")) {
					YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT));
					SystemClock.sleep(3000);
				}
				for (String type : CardPageFragment.MODES) {
					onMain(a -> a.showFragment(R.id.home_fragment));
					SystemClock.sleep(1500);
					onMain(a -> {
						((YoldaDeckFragment) a.getActiveFragment()).open(new YoldaDeck.Card(type, type, type, "", null));
						return null;
					});
					SystemClock.sleep(2500);
					String name = "kart_" + form + "_" + type;
					shot(name);
					if (onMain(a -> a.getActiveFragmentId() != R.id.yolda_card_fragment)) {
						fails.add(name + ": sayfa açılmadı");
						continue;
					}
					if (onMain(a -> YoldaDeckFragment.of(a).hasInner())) fails.add(name + ": pencere açıldı");
					fails.addAll(onMain(a -> YoldaUiUxTest.check(a, name)));
					onMain(a -> {
						a.yoldaBack();
						return null;
					});
					SystemClock.sleep(700);
					if (onMain(a -> a.getActiveFragmentId() != R.id.home_fragment)) fails.add(name + ": Geri ana sayfaya dönmedi");
				}
			}
		} finally {
			mirroring(0);
			unseed();
		}
		assertTrue(String.join("\n", fails), fails.isEmpty());
	}

	/** Kart sayfalarının işleri: bakım tarihi yazmadan girilir, cevap sıralanır, takım seçilir, favori ekleme sayfanın üstünde açılır. */
	@Test
	public void kartSayfasiIsleri() {
		seed();
		try {
			page(YoldaDeck.CARCARE);
			long was = YoldaCarCare.due(ctx(), "kasko");
			click("Kasko");
			shot("kart_is_bakim");
			click("1 yıl sonra");
			click("Gün artır");
			click("Kaydet");
			long due = YoldaCarCare.due(ctx(), "kasko");
			int left = YoldaCarCare.daysLeft(due, System.currentTimeMillis());
			assertTrue("Kasko tarihi kaydedilmedi: " + was + " → " + left + " gün", (left >= 365) && (left <= 367));

			page(YoldaDeck.QUICKMSG);
			String second = YoldaQuickMsg.presets(ctx()).get(1);
			click("Hazır cevapları düzenle");
			click("Yukarı: " + second);
			shot("kart_is_mesaj");
			assertTrue("Cevap yukarı taşınmadı", second.equals(YoldaQuickMsg.presets(ctx()).get(0)));
			back();
			assertTrue("Geri düzenlemeyi kapatmalı, sayfa açık kalmalı", onMain(a -> (a.getActiveFragmentId() == R.id.yolda_card_fragment)
					&& (byDesc(a.getActiveFragment().getView(), "Hazır cevapları düzenle") != null)));

			page(YoldaDeck.SPORTS);
			click("Fenerbahçe");
			assertTrue("Takım seçilmedi: " + YoldaSports.team(ctx()), "Fenerbahçe".equals(YoldaSports.team(ctx())));
			shot("kart_is_takim");

			page(YoldaDeck.FAVS);
			click("Favori ekle");
			shot("kart_is_favori_ekle");
			assertTrue("Ekleme listesi sayfanın üstünde açılmalı", onMain(a -> (a.getActiveFragmentId() == R.id.yolda_card_fragment)
					&& (byText(a.getActiveFragment().getView(), "Şarkı ya da sanatçı") != null)));
			back();
			assertTrue("Geri listeyi kapatmalı", onMain(a -> (a.getActiveFragmentId() == R.id.yolda_card_fragment)
					&& (byText(a.getActiveFragment().getView(), "Şarkı ya da sanatçı") == null)));
			// görünüm değişince ana sayfa bırakılır: ekleme yine çalışmalı
			YoldaGlass.setStyle(ctx(), YoldaGlass.LIQUID);
			SystemClock.sleep(3000);
			click("Favori ekle");
			assertTrue("Görünüm değişince ekleme açılmadı", onMain(a -> byText(a.getActiveFragment().getView(), "Şarkı ya da sanatçı") != null));
			back();
		} finally {
			unseed();
		}
	}

	/** Küçük işler sayfanın içinde: pompa fiyatı düğmelerle girilir, Ev adresi haritanın kendi kutusundan kaydedilir (pencere yok). */
	@Test
	public void sayfaIciIsler() {
		String ty = YoldaFuel.type(ctx());
		double pump = YoldaFuelLocal.manual(ctx(), ty);
		String home = NavFragment.savedPlace(ctx(), "nav_home");
		try {
			YoldaFuelLocal.setManual(ctx(), ty, 50);
			onMain(a -> a.showFragment(R.id.yolda_fuel_fragment));
			SystemClock.sleep(3000);
			click("Pompadaki fiyat");
			click("Fiyatı artır: 1");
			click("Fiyatı azalt: 10");
			shot("ic_pompa");
			click("Kaydet");
			assertEquals("Pompa fiyatı", 50.9, YoldaFuelLocal.manual(ctx(), ty), 0.001);

			NavFragment.prefs(ctx()).edit().remove("nav_home").commit();
			onMain(a -> a.showFragment(R.id.yolda_nav_fragment));
			SystemClock.sleep(3000);
			click("Ev");
			shot("ic_ev_adresi");
			onMain(a -> {
				android.widget.EditText e = (android.widget.EditText) find(a.getActiveFragment().getView(), android.widget.EditText.class);
				org.junit.Assert.assertNotNull("Arama kutusu", e);
				assertTrue("Kutu adres istemeli: " + e.getHint(), String.valueOf(e.getHint()).startsWith("Ev adresini"));
				e.setText("Kadıköy, İstanbul");
				return null;
			});
			SystemClock.sleep(800);
			click("Adresi kaydet");
			assertEquals("Kadıköy, İstanbul", NavFragment.savedPlace(ctx(), "nav_home"));
			shot("ic_ev_kayitli");
		} finally {
			YoldaFuelLocal.setManual(ctx(), ty, pump);
			SharedPreferences.Editor e = NavFragment.prefs(ctx()).edit();
			if (home != null) e.putString("nav_home", home);
			else e.remove("nav_home");
			e.commit();
		}
	}

	/** Temalar açılır pencere değil sayfa: dört bölüm, yatay ve dik; seçimden sonra bölüm ve sayfa yerinde kalır. */
	@Test
	public void temaSayfasi() {
		List<String> fails = new ArrayList<>();
		for (String form : new String[]{"yatay", "dik"}) {
			if (form.equals("dik")) {
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT));
				SystemClock.sleep(3500);
			}
			for (String glass : new String[]{YoldaGlass.METAL, YoldaGlass.LIQUID}) {
				YoldaGlass.setStyle(ctx(), glass);
				SystemClock.sleep(2500);
				for (int i = 0; i < 4; i++) {
					int tab = i;
					onMain(a -> {
						me.aap.fermata.ui.view.YoldaThemePicker.show(a, tab);
						return null;
					});
					SystemClock.sleep(1500);
					String name = "tema_" + form + "_" + glass + "_" + tab;
					shot(name);
					fails.addAll(onMain(a -> YoldaUiUxTest.check(a, name)));
				}
			}
		}
		onMain(a -> {
			me.aap.fermata.ui.view.YoldaThemePicker.show(a, me.aap.fermata.ui.view.YoldaThemePicker.COLOR);
			return null;
		});
		SystemClock.sleep(1500);
		String second = YoldaStyle.THEMES[1].name;
		int was = YoldaStyle.index(ctx());
		click("Tema: " + second);
		SystemClock.sleep(2500);
		if (YoldaStyle.index(ctx()) != 1) fails.add("tema seçilmedi");
		if (onMain(a -> a.getActiveFragmentId() != R.id.yolda_theme_fragment)) fails.add("seçimden sonra sayfa kapandı");
		if (onMain(a -> byDesc(a.getActiveFragment().getView(), "Tema: " + second + " (seçili)") == null)) fails.add("seçimden sonra bölüm değişti");
		YoldaStyle.setTheme(ctx(), was);
		assertTrue(String.join("\n", fails), fails.isEmpty());
	}

	private String[] kept;

	/** Kartlara ağdan bağımsız örnek veri. */
	private void seed() {
		SharedPreferences sp = ctx().getSharedPreferences("yolda_sports", Context.MODE_PRIVATE);
		kept = new String[]{sp.getString("past", null), sp.getString("next", null), YoldaSports.team(ctx())};
		String d = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.ROOT).format(new java.util.Date());
		String[][] past = {{"Beşiktaş", "Trabzonspor", "1", "1"}, {"Göztepe", "Fenerbahçe", "0", "2"}, {"Galatasaray", "Gaziantep", "3", "0"}};
		String[][] next = {{"Fenerbahçe", "Beşiktaş"}, {"Çaykur Rizespor", "Galatasaray"}};
		sp.edit().putString("past", events(past, d)).putString("next", events(next, d)).putLong("at", System.currentTimeMillis()).commit();
		YoldaSports.setTeam(ctx(), null);
		long now = System.currentTimeMillis();
		List<YoldaQuake.Quake> q = new ArrayList<>();
		String[] where = {"Ege Denizi", "Manisa Akhisar", "Balıkesir Sındırgı", "Kütahya Simav", "Marmara Denizi"};
		double[] mag = {4.6, 2.4, 3.1, 2.2, 3.4};
		for (int i = 0; i < 5; i++) q.add(new YoldaQuake.Quake("t" + i, mag[i], 38.4 + i * .3, 27.1 + i * .2, 7 + i, now - (i + 1) * 47 * 60_000L, where[i], 38 + i * 41));
		YoldaQuake.setForTest(q);
		YoldaPodcast.saveSubscriptions(ctx(), List.of(new YoldaPodcast.Show("Fularsız Entellik", "Podbee Media", "http://127.0.0.1:9/a", null),
				new YoldaPodcast.Show("Tarih Sohbetleri", "Örnek Yapım", "http://127.0.0.1:9/b", null)));
		YoldaCarCare.setDue(ctx(), "muayene", now + 5 * 86_400_000L);
		YoldaCarCare.setDue(ctx(), "sigorta", now + 140 * 86_400_000L);
		for (String[] f : new String[][]{{YoldaDeck.URL, "Haber sitesi", "https://a.example"}, {YoldaDeck.YT_CHANNEL, "Barış Özcan", "Barış Özcan"},
				{YoldaFavs.MUSIC_QUERY, "Sezen Aksu", "Sezen Aksu"}}) YoldaFavs.add(ctx(), f[0], f[1], f[2], null);
	}

	private void unseed() {
		ctx().getSharedPreferences("yolda_sports", Context.MODE_PRIVATE).edit().putString("past", kept[0]).putString("next", kept[1]).putLong("at", 0).commit();
		YoldaSports.setTeam(ctx(), kept[2]);
		YoldaQuake.setForTest(new ArrayList<>());
		YoldaPodcast.saveSubscriptions(ctx(), new ArrayList<>());
		for (String k : new String[]{"muayene", "sigorta", "kasko"}) YoldaCarCare.setDue(ctx(), k, -1);
		YoldaQuickMsg.savePresets(ctx(), java.util.Arrays.asList(YoldaQuickMsg.DEFAULTS));
		YoldaFavs.setAll(ctx(), new ArrayList<>());
	}

	private static String events(String[][] l, String day) {
		StringBuilder b = new StringBuilder("{\"events\":[");
		for (String[] m : l) {
			if (b.charAt(b.length() - 1) == '}') b.append(',');
			b.append("{\"strHomeTeam\":\"").append(m[0]).append("\",\"strAwayTeam\":\"").append(m[1]).append("\",\"dateEvent\":\"").append(day)
					.append("\",\"strTime\":\"19:00:00\"");
			if (m.length > 2) b.append(",\"intHomeScore\":\"").append(m[2]).append("\",\"intAwayScore\":\"").append(m[3]).append('"');
			b.append('}');
		}
		return b.append("]}").toString();
	}

	private void page(String type) {
		onMain(a -> {
			CardPageFragment.open(a, type);
			return null;
		});
		SystemClock.sleep(1500);
	}

	private void back() {
		onMain(a -> {
			a.yoldaBack();
			return null;
		});
		SystemClock.sleep(1200);
	}

	/** Açık sayfada adı (ya da başı) verilen öğeye dokunur. */
	private void click(String desc) {
		String why = onMain(a -> {
			View v = byDesc(a.getActiveFragment().getView(), desc); // önce tam ad: "Fenerbahçe" maç satırı değil takım
			if ((v == null) || !v.isClickable()) v = startDesc(a.getActiveFragment().getView(), desc);
			if (v == null) return desc + " yok";
			v.performClick();
			return "";
		});
		assertTrue(why, why.isEmpty());
		SystemClock.sleep(1200);
	}

	private static View startDesc(View v, String s) {
		if ((v == null) || (v.getVisibility() != View.VISIBLE)) return null;
		if (v.isClickable() && (v.getContentDescription() != null) && v.getContentDescription().toString().startsWith(s)) return v;
		if (v instanceof ViewGroup g) for (int i = g.getChildCount() - 1; i >= 0; i--) { // üstte duran önce
			View f = startDesc(g.getChildAt(i), s);
			if (f != null) return f;
		}
		return null;
	}

	// ---- yardımcılar ----

	private void launch() {
		if (scenario != null) scenario.close();
		scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
		YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
		SystemClock.sleep(5000);
	}

	private MediaLib.PlayableItem firstTv() {
		AtomicReference<MediaLib.PlayableItem> r = new AtomicReference<>();
		waitFor(30_000, () -> {
			try {
				me.aap.utils.async.FutureSupplier<List<MediaLib.PlayableItem>> f = onMain(a -> a.getLib().getItem("TV")
						.then(root -> ((MediaLib.BrowsableItem) root).getPlayableChildren(true)));
				for (MediaLib.PlayableItem p : f.get(null, 20, TimeUnit.SECONDS)) if (p.isVideo()) {
					r.set(p);
					return true;
				}
			} catch (Throwable ignore) {
			}
			return false;
		});
		org.junit.Assume.assumeTrue("Kanal listesi gelmedi", r.get() != null);
		return r.get();
	}

	private static YoldaChannelRail rail(MainActivityDelegate a) {
		VideoView v = a.getBody().getVideoView();
		return YoldaChannelRail.of(v);
	}

	private List<YoldaStationTile> tiles() {
		return onMain(YoldaTelefonTest::tiles);
	}

	private static List<YoldaStationTile> tiles(MainActivityDelegate a) {
		List<YoldaStationTile> l = new ArrayList<>();
		if ((a.getActiveFragment() != null) && (a.getActiveFragment().getView() != null)) collect(a.getActiveFragment().getView(), l);
		return l;
	}

	private static void collect(View v, List<YoldaStationTile> l) {
		if (v instanceof YoldaStationTile t) l.add(t);
		else if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) collect(g.getChildAt(i), l);
	}

	private static String cut(View v) {
		if (v.getVisibility() != View.VISIBLE) return "";
		if ((v instanceof TextView t) && (t.getLayout() != null)) {
			for (int i = 0; i < t.getLayout().getLineCount(); i++) if (t.getLayout().getEllipsisCount(i) > 0) return "kesik: " + t.getText() + " ";
			if (t.getLayout().getHeight() > t.getHeight() + 2) return "taşan: " + t.getText() + " ";
		}
		StringBuilder b = new StringBuilder();
		if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) b.append(cut(g.getChildAt(i)));
		return b.toString();
	}

	private void open(String url) {
		onMain(a -> {
			try {
				Object f = a.getActiveFragment();
				f.getClass().getMethod("loadUrl", String.class).invoke(f, url);
			} catch (Exception ex) {
				throw new RuntimeException(ex);
			}
			return null;
		});
	}

	private String url() {
		return onMain(a -> {
			WebView w = web(a.getActiveFragment().getView());
			return ((w == null) || (w.getUrl() == null)) ? "" : w.getUrl();
		});
	}

	private static WebView web(View v) {
		if (v instanceof WebView w) return w;
		if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) {
			WebView w = web(g.getChildAt(i));
			if (w != null) return w;
		}
		return null;
	}

	/** Sayfadaki öğenin ortasına gerçek dokunuş. */
	private void touch(String id) {
		AtomicReference<String> r = new AtomicReference<>();
		onMain(a -> {
			web(a.getActiveFragment().getView()).evaluateJavascript("(function(){var b=document.getElementById('" + id
					+ "').getBoundingClientRect();return (b.left+b.width/2)/innerWidth+','+(b.top+b.height/2)/innerHeight})()", r::set);
			return null;
		});
		waitFor(5000, () -> r.get() != null);
		String[] p = String.valueOf(r.get()).replace("\"", "").split(",");
		int[] b = onMain(a -> box(web(a.getActiveFragment().getView())));
		tap(b[0] + b[2] * Float.parseFloat(p[0]), b[1] + b[3] * Float.parseFloat(p[1]));
	}

	/** Üç sayfalı küçük site (telefonun içinde). */
	private static final class Site implements AutoCloseable {
		final ServerSocket ss = new ServerSocket(0, 20, InetAddress.getByName("127.0.0.1"));

		Site() throws Exception {
			Thread t = new Thread(() -> {
				while (!ss.isClosed()) {
					try (Socket s = ss.accept()) {
						BufferedReader r = new BufferedReader(new InputStreamReader(s.getInputStream()));
						String line = String.valueOf(r.readLine());
						for (String h; ((h = r.readLine()) != null) && !h.isEmpty(); ) ;
						String body = line.contains("/ana") ? ANA : "<html><meta name=viewport content='width=device-width'><body style='font:28px sans-serif;padding:40px'><h1>"
								+ (line.contains("ikinci") ? "İkinci sayfa" : "Üçüncü sayfa") + "</h1></body></html>";
						byte[] b = body.getBytes(StandardCharsets.UTF_8);
						s.getOutputStream().write(("HTTP/1.1 200 OK\r\nContent-Type: text/html; charset=utf-8\r\nContent-Length: " + b.length + "\r\nConnection: close\r\n\r\n").getBytes());
						s.getOutputStream().write(b);
						s.getOutputStream().flush();
					} catch (Exception ignore) {
					}
				}
			});
			t.setDaemon(true);
			t.start();
		}

		private static final String ANA = "<html><meta name=viewport content='width=device-width'><title>Deneme</title><body style='font:22px sans-serif;margin:0;height:1600px'>"
				+ "<p style='padding:16px'><a id=a href='/ikinci' style='display:inline-block;padding:14px;background:#dde'>Aynı sayfada aç</a> "
				+ "<a id=b target=_blank href='/ucuncu' style='display:inline-block;padding:14px;background:#ded'>Yeni sekmede aç</a></p>"
				+ "<div style='position:fixed;left:0;right:0;bottom:0;background:#fff;border-top:1px solid #999;padding:4px'>Çerezler "
				+ "<button id=c style='font-size:20px;padding:8px' onclick=\"location.hash='kabul'\">Kabul et</button></div></body></html>";

		String url(String p) {
			return "http://127.0.0.1:" + ss.getLocalPort() + "/" + p;
		}

		@Override
		public void close() throws Exception {
			ss.close();
		}
	}

	private static View byText(View v, String s) {
		if ((v == null) || (v.getVisibility() != View.VISIBLE)) return null;
		if ((v instanceof TextView t) && s.contentEquals(t.getText())) return v;
		if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) {
			View f = byText(g.getChildAt(i), s);
			if (f != null) return f;
		}
		return null;
	}

	private static View byDesc(View v, String s) {
		if ((v == null) || (v.getVisibility() != View.VISIBLE)) return null;
		if ((v.getContentDescription() != null) && s.contentEquals(v.getContentDescription())) return v;
		if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) {
			View f = byDesc(g.getChildAt(i), s);
			if (f != null) return f;
		}
		return null;
	}

	private static View find(View v, Class<?> c) {
		if ((v == null) || (v.getVisibility() != View.VISIBLE)) return null;
		if (c.isInstance(v)) return v;
		if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) {
			View f = find(g.getChildAt(i), c);
			if (f != null) return f;
		}
		return null;
	}

	private static int[] box(View v) {
		int[] l = new int[2];
		v.getLocationOnScreen(l);
		return new int[]{l[0], l[1], v.getWidth(), v.getHeight()};
	}

	private static void tap(float x, float y) {
		long t = SystemClock.uptimeMillis();
		inject(MotionEvent.obtain(t, t, MotionEvent.ACTION_DOWN, x, y, 0));
		SystemClock.sleep(60);
		inject(MotionEvent.obtain(t, SystemClock.uptimeMillis(), MotionEvent.ACTION_UP, x, y, 0));
	}

	private static void inject(MotionEvent e) {
		e.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);
		ui().injectInputEvent(e, true);
		e.recycle();
	}

	private static float density() {
		return ctx().getResources().getDisplayMetrics().density;
	}

	private static void screen(int w, int h) {
		int dpi = (int) Math.floor(160 * Math.min(1280f / w, 640f / h));
		shell("wm size " + Math.round(h * dpi / 160f) + "x" + Math.round(w * dpi / 160f));
		shell("wm density " + dpi);
		SystemClock.sleep(1500);
	}

	private static void mirroring(int mode) throws Exception {
		java.lang.reflect.Field f = me.aap.fermata.FermataApplication.class.getDeclaredField("mirroringMode");
		f.setAccessible(true);
		f.setInt(me.aap.fermata.FermataApplication.get(), mode);
	}

	private static boolean waitFor(long ms, java.util.function.BooleanSupplier c) {
		long end = SystemClock.uptimeMillis() + ms;
		while (SystemClock.uptimeMillis() < end) {
			if (c.getAsBoolean()) return true;
			SystemClock.sleep(200);
		}
		return c.getAsBoolean();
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

	private static SharedPreferences prefs() {
		return ctx().getSharedPreferences(YoldaStyle.PREFS, Context.MODE_PRIVATE);
	}

	private static void shot(String name) {
		shell("mkdir -p " + SHOT_DIR);
		shell("screencap -p " + SHOT_DIR + "/" + name + ".png");
	}

	private static void shell(String cmd) {
		try (ParcelFileDescriptor pfd = ui().executeShellCommand(cmd); FileInputStream in = new FileInputStream(pfd.getFileDescriptor())) {
			byte[] buf = new byte[1024];
			//noinspection StatementWithEmptyBody
			while (in.read(buf) > 0) ;
		} catch (Exception ex) {
			Log.w(TAG, "Kabuk komutu: " + cmd, ex);
		}
	}

	private static UiAutomation ui() {
		return InstrumentationRegistry.getInstrumentation().getUiAutomation();
	}

	private static Context ctx() {
		return InstrumentationRegistry.getInstrumentation().getTargetContext();
	}
}
