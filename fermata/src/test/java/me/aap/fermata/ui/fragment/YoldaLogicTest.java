package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import me.aap.fermata.media.yt.YtMusic;

/**
 * Yolda'nın cihaz gerektirmeyen mantığı: sesli komut çözümleme, şarkı kimliği, kapak adresi, süre biçimi.
 */
public class YoldaLogicTest {

	// ---- sesli komut: şarkı isteği ----

	@Test
	public void songQuery_cal() {
		assertEquals("tarkan", YoldaVoice.songQuery("Tarkan çal"));
		assertEquals("sezen aksu", YoldaVoice.songQuery("sezen aksu çalar mısın"));
		assertEquals("duman", YoldaVoice.songQuery("duman çalsana"));
	}

	@Test
	public void songQuery_sarkisiniAc() {
		assertEquals("sezen aksu", YoldaVoice.songQuery("Sezen Aksu şarkısını aç"));
		assertEquals("mor ve ötesi", YoldaVoice.songQuery("mor ve ötesi şarkılarını dinle"));
		assertEquals("tarkan", YoldaVoice.songQuery("tarkan şarkısını çal"));
	}

	@Test
	public void songQuery_genelMuzik() {
		assertEquals("Türkçe pop", YoldaVoice.songQuery("müzik çal"));
		assertEquals("Türkçe pop", YoldaVoice.songQuery("bir şarkı çal"));
	}

	@Test
	public void songQuery_sarkiIstegiDegil() {
		assertNull(YoldaVoice.songQuery("trt haber aç"));
		assertNull(YoldaVoice.songQuery("eve git"));
		assertNull(YoldaVoice.songQuery("çal"));
		assertNull(YoldaVoice.songQuery(""));
		assertNull(YoldaVoice.songQuery(null));
	}

	@Test
	public void musicContextQuery() {
		assertEquals("duman", YoldaVoice.musicContextQuery("duman şarkılarını"));
		assertEquals("tarkan", YoldaVoice.musicContextQuery("tarkan"));
		assertEquals("sezen aksu", YoldaVoice.musicContextQuery("sezen aksu albümünü"));
		assertNull(YoldaVoice.musicContextQuery("  "));
		assertNull(YoldaVoice.musicContextQuery(null));
	}

	@Test
	public void norm_turkceVeIsaretler() {
		assertEquals("trthaber", YoldaVoice.norm("TRT Haber"));
		assertEquals("showtv", YoldaVoice.norm("Show TV"));
		assertEquals("kralpop", YoldaVoice.norm("Kral Pop!"));
		assertEquals("cnnturk", YoldaVoice.norm("CNN Türk"));
		assertEquals("ikinci", YoldaVoice.norm("İkinci"));
	}

	// ---- şarkı kimliği ----

	@Test
	public void trackId() {
		assertEquals("JJPlzNajdUs", track("https://music.youtube.com/watch?v=JJPlzNajdUs").id());
		assertEquals("abc", track("https://music.youtube.com/watch?v=abc&list=RD").id());
		// telefondan kumanda: kanal araması Türkçe harflere duyarsız, şarkı alt satırı sanatçı · süre
		assertEquals("trt cocuk", YoldaRemote.norm("TRT Çocuk"));
		assertEquals("istanbul fm", YoldaRemote.norm("İSTANBUL FM").replace("i̇", "i"));
		assertEquals("Acem Kızı · 3:42", YoldaRemote.songSub(new me.aap.fermata.media.yt.YtMusic.Track("u", "Gel Artık", "Acem Kızı", null, 222)));
		assertEquals("3:05", YoldaRemote.songSub(new me.aap.fermata.media.yt.YtMusic.Track("u", "t", null, null, 185)));
		assertEquals("Tarkan", YoldaRemote.songSub(new me.aap.fermata.media.yt.YtMusic.Track("u", "t", "Tarkan", null, 0)));
		// çözücü music.youtube.com adresini kabul etmiyor (araç günlüğü 11 Ara)
		assertEquals("https://www.youtube.com/watch?v=3Y9kGFSWG_w", me.aap.fermata.media.yt.YtMusic.streamUrl(new me.aap.fermata.media.yt.YtMusic.Track("https://music.youtube.com/watch?v=3Y9kGFSWG_w", "a", "b", null, 0)));
		assertEquals("https://www.youtube.com/watch?v=x1", me.aap.fermata.media.yt.YtMusic.streamUrl(new me.aap.fermata.media.yt.YtMusic.Track("https://www.youtube.com/watch?v=x1", "a", "b", null, 0)));
		assertEquals("https://x/y", track("https://x/y").id());
	}

	// ---- kapak adresi ----

	@Test
	public void bigThumb_googleusercontent() {
		assertEquals("https://lh3.googleusercontent.com/abc=w720-h720-l90-rj",
				MusicFragment.bigThumb("https://lh3.googleusercontent.com/abc=w120-h120-l90-rj"));
		assertEquals("https://yt3.ggpht.com/abc=s720",
				MusicFragment.bigThumb("https://yt3.ggpht.com/abc=s88-c-k-c0x00ffffff-no-rj"));
	}

	@Test
	public void bigThumb_ytimg() {
		assertEquals("https://i.ytimg.com/vi/x/hqdefault.jpg",
				MusicFragment.bigThumb("https://i.ytimg.com/vi/x/default.jpg"));
		assertEquals("https://i.ytimg.com/vi/x/hqdefault.jpg",
				MusicFragment.bigThumb("https://i.ytimg.com/vi/x/mqdefault.jpg"));
		assertNull(MusicFragment.bigThumb(null));
	}

	// ---- süre ve alt yazı ----

	@Test
	public void fmt() {
		assertEquals("0:00", MusicFragment.fmt(0));
		assertEquals("0:09", MusicFragment.fmt(9));
		assertEquals("4:11", MusicFragment.fmt(251));
		assertEquals("1:01:01", MusicFragment.fmt(3661));
		assertEquals("4:36:43", MusicFragment.fmt(16603));
	}

	@Test
	public void subtitle() {
		assertEquals("Şarkı • Mustafa Sandal • 4:11",
				MusicFragment.subtitle(new YtMusic.Track("u", "t", "Mustafa Sandal", null, 251)));
		assertEquals("Şarkı", MusicFragment.subtitle(new YtMusic.Track("u", "t", null, null, 0)));
		assertTrue(MusicFragment.subtitle(new YtMusic.Track("u", "t", "", null, 30)).endsWith("0:30"));
	}

	// ---- sürüş puanı ----

	@Test
	public void surusPuani() {
		YoldaDriveCore.Scorer sc = new YoldaDriveCore.Scorer();
		long t = 0;
		// sakin hızlanma (saniyede 5 km/s) ve sakin yavaşlama: olay yok
		for (int v = 0; v <= 60; v += 5) sc.feed(t += 1000, v, 0, false);
		for (int v = 60; v >= 0; v -= 6) sc.feed(t += 1000, v, 0, false);
		YoldaDriveCore.DriveScore r = sc.result(10_000);
		assertEquals(0, r.brakes());
		assertEquals(0, r.accels());
		assertEquals(100, r.score());
		// ani fren: 60'tan 45'e 1 sn'de (15 km/s/s), hemen ardından ikinci düşüş 5 sn içinde: tek sayılır
		sc.reset();
		t = 0;
		sc.feed(t += 1000, 60, 0, false);
		sc.feed(t += 1000, 45, 0, false);
		sc.feed(t += 1000, 30, 0, false);
		assertEquals(1, sc.result(10_000).brakes());
		// 20 km/s altından fren sayılmaz; GPS boşluğu (5 sn) olay sayılmaz
		sc.reset();
		t = 0;
		sc.feed(t += 1000, 18, 0, false);
		sc.feed(t += 1000, 2, 0, false);
		sc.feed(t += 5000, 80, 0, false);
		r = sc.result(10_000);
		assertEquals(0, r.brakes());
		assertEquals(0, r.accels());
		// sert kalkış: 20'den 32'ye 1 sn'de
		sc.reset();
		t = 0;
		sc.feed(t += 1000, 20, 0, false);
		sc.feed(t += 1000, 32, 0, false);
		assertEquals(1, sc.result(10_000).accels());
		// sınır üstü: 50 sınırda 70 ile 60 sn (tahmini sınır sayılmaz)
		sc.reset();
		t = 0;
		for (int i = 0; i <= 60; i++) sc.feed(t += 1000, 70, 50, true);
		r = sc.result(10_000);
		assertEquals(60_000, r.overMs());
		assertEquals(20, r.overMax());
		sc.reset();
		t = 0;
		for (int i = 0; i <= 60; i++) sc.feed(t += 1000, 70, 50, false);
		assertEquals(0, sc.result(10_000).overMs());
		// puan: uzun yolda tek fren az düşürür
		assertEquals(92, YoldaDriveCore.score(5_000, 1, 0, 0));
		assertEquals(98, YoldaDriveCore.score(40_000, 1, 0, 0));
		assertEquals(0, YoldaDriveCore.score(1_000, 20, 0, 0));
		// haftalık: mesafe ağırlıklı, puansız (-1) sayılmaz
		assertEquals(90, YoldaDriveCore.weekScore(new int[]{100, 80, -1}, new int[]{10_000, 10_000, 50_000}));
		assertEquals(-1, YoldaDriveCore.weekScore(new int[]{-1}, new int[]{1000}));
	}

	// ---- müzik: reklamın sonu şarkının sonu değil ----

	@Test
	public void aractaYoldaYokYardimi() {
		assertEquals("am force-stop com.google.android.projection.gearhead", YoldaInstaller.AA_REFRESH);
		String ok = YoldaSetupFragment.carHelp(true, "kuran Play Store · başlatan com.google.android.packageinstaller", null);
		assertTrue(ok.startsWith("✓ Kurulum kaynağı uygun"));
		assertTrue(ok.contains("✓ Android Auto yenilendi"));
		assertTrue(ok.contains("Başlatıcıyı özelleştir"));
		String bad = YoldaSetupFragment.carHelp(false, "kuran Play Store · başlatan com.android.shell", "Shizuku izni yok");
		assertTrue(bad.contains("✗ Kurulum kaynağı uygun değil (kuran Play Store · başlatan com.android.shell)"));
		assertTrue(bad.contains("✗ Android Auto yenilenemedi (Shizuku izni yok)"));
		// silip yeniden kurunca yedekten "araçta açıldı" geri gelip sihirbazı atlatmasın
		assertEquals("yolda_device", YoldaInstaller.DEVICE_PREFS);
		for (String f : new String[]{"src/main/res/xml/backup_descriptor.xml", "src/main/res/xml/data_extraction_rules.xml"}) {
			try {
				String x = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(f)), "UTF-8");
				int n = x.split("yolda_device.xml", -1).length - 1;
				assertEquals(f, f.contains("extraction") ? 2 : 1, n);
			} catch (java.io.IOException ex) {
				throw new AssertionError(ex);
			}
		}
		assertEquals(6, bad.split("\n").length);
	}

	@Test
	public void kurulumSihirbaziAdimi() {
		// wizardStep(ready, started, shizukuKurulu, shizukuCalisiyor, aaAyariYapildi)
		assertEquals(0, YoldaSetupFragment.wizardStep(false, false, false, false, false)); // karşılama
		assertEquals(1, YoldaSetupFragment.wizardStep(false, true, false, false, false));
		assertEquals(2, YoldaSetupFragment.wizardStep(false, true, true, false, false));
		assertEquals(3, YoldaSetupFragment.wizardStep(false, true, true, true, false));
		assertEquals(4, YoldaSetupFragment.wizardStep(true, false, false, false, false)); // yeniden kurulumdan sonra
		assertEquals(5, YoldaSetupFragment.wizardStep(true, false, false, false, true));
	}

	@Test
	public void geminiSesiParcalari() {
		// ilk parça kısa (çabuk gelsin), sonrakiler birleşik; hiçbir söz kaybolmaz
		String t = "Yarın İstanbul'da hava yağmurlu. Sıcaklık 9 derece olacak. Akşam saatlerinde rüzgar kuvvetleniyor, "
				+ "dışarı çıkarken şemsiye almayı unutma! Hafta sonu ise güneşli ve ılık bir hava bekleniyor.";
		java.util.List<String> p = YoldaGeminiVoice.chunks(t);
		assertTrue("birden çok parça: " + p, p.size() >= 2);
		assertTrue("ilk parça kısa: " + p.get(0), p.get(0).length() <= 90);
		assertEquals("Yarın İstanbul'da hava yağmurlu. Sıcaklık 9 derece olacak.", p.get(0));
		assertEquals(t.replaceAll("\\s+", " "), String.join(" ", p));
		assertEquals(java.util.List.of("Tamam"), YoldaGeminiVoice.chunks("Tamam"));
		for (String s : p) assertTrue(s.length() <= 220);
	}

	@Test
	public void guncellemeShizukuKomutu() {
		// yükleyici kabuk adına açılır: kuran Play Store, başlatan paket yükleyici (pm install başlatanı kabuk yapar)
		String c = YoldaInstaller.systemInstallCommand("content://x.FileProvider/updates/a.apk", "com.google.android.packageinstaller");
		assertTrue(c.contains(" -p com.google.android.packageinstaller "));
		assertTrue(!YoldaInstaller.systemInstallCommand("content://a", null).contains(" -p "));
		// KingInstaller gibi uygulamalar değil, sistemin yükleyicisi
		assertEquals("com.samsung.android.packageinstaller", YoldaInstaller.pickInstaller(
				java.util.List.of("com.android.settings", "com.samsung.android.packageinstaller")));
		assertEquals("com.android.settings", YoldaInstaller.pickInstaller(java.util.List.of("com.android.settings")));
		assertNull(YoldaInstaller.pickInstaller(java.util.List.of()));
		assertTrue(c.startsWith("am start --user 0 -a android.intent.action.INSTALL_PACKAGE -d 'content://x.FileProvider/updates/a.apk'"));
		assertTrue(c.contains("--es android.intent.extra.INSTALLER_PACKAGE_NAME com.android.vending"));
		assertTrue(c.contains("--ez android.intent.extra.NOT_UNKNOWN_SOURCE true"));
		assertTrue(c.contains("-f 0x10000001"));
		// Android Auto'nun baktığı kaynak
		assertTrue(YoldaInstaller.carReady("com.android.vending", "com.google.android.packageinstaller", 34));
		assertTrue(YoldaInstaller.carReady("com.android.vending", "com.samsung.android.packageinstaller", 34));
		assertTrue(YoldaInstaller.carReady("com.android.vending", "com.android.vending", 34));
		assertTrue(!YoldaInstaller.carReady("com.android.vending", "com.android.shell", 34));
		assertTrue(!YoldaInstaller.carReady("com.android.vending", null, 34));
		assertTrue(!YoldaInstaller.carReady("com.google.android.packageinstaller", "com.google.android.packageinstaller", 34));
		assertTrue(YoldaInstaller.carReady("com.android.vending", null, 29));
	}

	@Test
	public void videoKalitesiSeviye() {
		String[] lv = {"hd1080", "hd720", "large", "medium", "small", "tiny", "auto"};
		assertEquals("hd720", me.aap.fermata.ui.view.YoldaStyle.expectedLevel(lv, "720"));
		assertEquals("large", me.aap.fermata.ui.view.YoldaStyle.expectedLevel(lv, "480"));
		assertEquals("medium", me.aap.fermata.ui.view.YoldaStyle.expectedLevel(lv, "360"));
		assertEquals("medium", me.aap.fermata.ui.view.YoldaStyle.expectedLevel(new String[]{"medium", "small"}, "1080"));
		assertNull(me.aap.fermata.ui.view.YoldaStyle.expectedLevel(lv, "auto"));
		assertNull(me.aap.fermata.ui.view.YoldaStyle.expectedLevel(new String[0], "720"));
		assertEquals(720, me.aap.fermata.ui.view.YoldaStyle.levelLines("hd720"));
		assertEquals(0, me.aap.fermata.ui.view.YoldaStyle.levelLines("auto"));
	}

	@Test
	public void muzikReklam() {
		org.junit.Assert.assertFalse(YoldaMusicPlayer.songEnded(true, false, 14.5, 15)); // reklam bitiyor
		org.junit.Assert.assertFalse(YoldaMusicPlayer.songEnded(true, true, 15, 15));
		assertTrue(YoldaMusicPlayer.songEnded(false, false, 199.2, 200)); // şarkı bitiyor
		assertTrue(YoldaMusicPlayer.songEnded(false, true, 10, 200));
		org.junit.Assert.assertFalse(YoldaMusicPlayer.songEnded(false, false, 100, 200));
		org.junit.Assert.assertFalse(YoldaMusicPlayer.songEnded(false, false, 5, 0)); // süre bilinmiyor
	}

	// ---- rota boyunca hava ----

	@Test
	public void rotaHavasi() throws Exception {
		// düz bir yol: 0,0'dan doğuya 0.01 derece arayla 300 nokta (~333 km), 4 saat
		double[][] pts = new double[300][];
		for (int i = 0; i < pts.length; i++) pts[i] = new double[]{0, i * 0.01};
		long now = 1_000_000L;
		java.util.List<double[]> sm = YoldaRouteWeather.sample(pts, 4 * 3600, now, 70_000, 8);
		// başlangıç + 4 ara durak (70, 140, 210, 280 km) + hedef = 6
		assertEquals(6, sm.size());
		assertEquals(now, (long) sm.get(0)[2]);
		assertEquals(now + 4 * 3_600_000L, (long) sm.get(sm.size() - 1)[2]);
		for (int i = 1; i < sm.size(); i++) assertTrue("varış saatleri artmalı", sm.get(i)[2] > sm.get(i - 1)[2]);
		double km1 = sm.get(1)[3] / 1000;
		assertTrue("ilk ara durak ~70 km: " + km1, (km1 >= 69) && (km1 <= 72));
		// çok uzun yol: en çok 8 durak
		double[][] lng = new double[2000][];
		for (int i = 0; i < lng.length; i++) lng[i] = new double[]{0, i * 0.01};
		assertEquals(8, YoldaRouteWeather.sample(lng, 20 * 3600, now, 70_000, 8).size());
		// tehlike: kar / donan yağış 3, sis 2, hafif yağmur 1, açık 0; sıfırın altında yağmur buzlanma (3)
		assertEquals(3, YoldaRouteWeather.hazard(73, -1));
		assertEquals(3, YoldaRouteWeather.hazard(61, -1));
		assertEquals(2, YoldaRouteWeather.hazard(45, 5));
		assertEquals(1, YoldaRouteWeather.hazard(61, 8));
		assertEquals(0, YoldaRouteWeather.hazard(1, 8));
		java.util.List<YoldaRouteWeather.Stop> st = java.util.Arrays.asList(
				new YoldaRouteWeather.Stop("Ankara", 0, 0, 0, 7), new YoldaRouteWeather.Stop("Gerede", 1, 140, 61, 6),
				new YoldaRouteWeather.Stop("Bolu", 2, 185, 73, -1), new YoldaRouteWeather.Stop("İstanbul", 3, 450, 61, 9));
		assertEquals("Bolu", YoldaRouteWeather.worst(st).place());
		assertNull(YoldaRouteWeather.worst(java.util.Collections.singletonList(new YoldaRouteWeather.Stop("A", 0, 0, 0, 7))));
		assertEquals("Gerede", YoldaRouteWeather.shortName("Gerede, Bolu"));
		// saatlik tahminden varışa en yakın saat; 2 saatten uzaksa yok
		org.json.JSONObject h = new org.json.JSONObject("{\"time\":[3600,7200,10800],\"temperature_2m\":[1.4,-0.6,3],\"weather_code\":[3,71,61]}");
		int[] r = YoldaRouteWeather.at(h, 7_500_000L);
		assertEquals(71, r[0]);
		assertEquals(-1, r[1]);
		assertNull(YoldaRouteWeather.at(h, 30_000_000L));
	}

	// ---- "Merhaba Yolda" uyandırma ----

	private static String mw(double cm, double ms, double me, double cy, double ys, double ye, String yw) {
		return "{\"result\" : [{\"conf\" : " + cm + ", \"end\" : " + me + ", \"start\" : " + ms + ", \"word\" : \"merhaba\"}, "
				+ "{\"conf\" : " + cy + ", \"end\" : " + ye + ", \"start\" : " + ys + ", \"word\" : \"" + yw + "\"}], "
				+ "\"text\" : \"merhaba " + yw + "\"}";
	}

	@Test
	public void merhabaYolda() {
		String ok = mw(0.97, 0.30, 0.82, 0.95, 0.84, 1.25, "yolda");
		assertTrue(YoldaWake.isWake(ok));
		// tanıyıcı yenileme: az büyüdüyse hiç, büyüdüyse dakikada bir, video sesiyle hızla büyüdüyse 10 saniyede bir
		org.junit.Assert.assertFalse(YoldaWake.due(39, Long.MAX_VALUE));
		org.junit.Assert.assertFalse(YoldaWake.due(45, 30_000));
		assertTrue(YoldaWake.due(45, 60_000));
		org.junit.Assert.assertFalse(YoldaWake.due(120, 5_000));
		assertTrue(YoldaWake.due(120, 10_000));
		assertTrue(YoldaWake.isWake(ok.replace("\"text\" : \"merhaba", "\"text\" : \"[unk] merhaba"))); // önünde bir "ee"
		assertTrue(YoldaWake.isWake(ok.replace("merhaba", "MERHABA").replace("yolda", "Yolda")));
		assertTrue(YoldaWake.isWake(mw(0.9, 0.3, 0.8, 0.8, 0.82, 1.1, "yola"))); // model "yola" verebilir
		assertTrue(YoldaWake.isWake(mw(0.9, 0.3, 0.8, 0.8, 0.82, 1.2, "yoldan"))); // gürültüde
		// bir şey çalarken eşik 0.7; normal kipte 0.45
		assertTrue(YoldaWake.isWake(mw(0.75, 0.3, 0.8, 0.72, 0.82, 1.2, "yolda"), true, true));
		org.junit.Assert.assertFalse(YoldaWake.isWake(mw(0.65, 0.3, 0.8, 0.9, 0.82, 1.2, "yolda"), true, true));
		org.junit.Assert.assertFalse(YoldaWake.isWake(mw(0.55, 0.3, 0.8, 0.9, 0.82, 1.2, "yolda")));
		assertTrue(YoldaWake.isWake(mw(0.5, 0.3, 0.8, 0.5, 0.82, 1.2, "yolda"), false, false));
		// iki sözcük ayrı ayrı söylendi (arada 1,5 sn) / çok kısa / çok uzun
		org.junit.Assert.assertFalse(YoldaWake.isWake(mw(0.9, 0.3, 0.8, 0.9, 2.3, 2.7, "yolda")));
		org.junit.Assert.assertFalse(YoldaWake.isWake(mw(0.9, 0.30, 0.40, 0.9, 0.40, 0.55, "yolda")));
		org.junit.Assert.assertFalse(YoldaWake.isWake(mw(0.9, 0.3, 1.8, 0.9, 1.9, 3.2, "yolda")));
		// ara sonuç, güvensiz sonuç (sıkı kip), devamı olan cümle, uzun cümlenin içi
		org.junit.Assert.assertFalse(YoldaWake.isWake("{\"partial\" : \"merhaba yolda\"}"));
		org.junit.Assert.assertFalse(YoldaWake.isWake("{\"text\" : \"merhaba yolda\"}"));
		assertTrue(YoldaWake.isWake("{\"text\" : \"merhaba yolda\"}", false, false));
		org.junit.Assert.assertFalse(YoldaWake.isWake(ok.replace("\"text\" : \"merhaba yolda\"", "\"text\" : \"merhaba yolda [unk]\"")));
		org.junit.Assert.assertFalse(YoldaWake.isWake(ok.replace("\"text\" : \"merhaba yolda\"", "\"text\" : \"[unk] [unk] merhaba yolda\"")));
		org.junit.Assert.assertFalse(YoldaWake.isWake("{\"partial\" : \"\"}"));
		org.junit.Assert.assertFalse(YoldaWake.isWake(null));
		org.junit.Assert.assertFalse(YoldaWake.isWake("bozuk"));
	}

	/** Sessizlikte uydurulan son sözcük uyanmayı engellemez; bitişik ya da güvenle söylenen söz engeller. */
	@Test
	public void sessizlikteUydurulanSozcuk() {
		assertTrue(YoldaWake.isWake(tail(0.468, 1.83, "zaman"))); // 2 Oca tam testindeki gerçek sonuç
		assertTrue(YoldaWake.isWake(tail(0.94, 1.90, "fc")));
		org.junit.Assert.assertFalse("bitişik", YoldaWake.isWake(tail(0.4, 1.65, "zaman")));
		org.junit.Assert.assertFalse("bitişik ünlüsüz", YoldaWake.isWake(tail(0.94, 1.63, "fc")));
		org.junit.Assert.assertFalse("güvenle söylenmiş", YoldaWake.isWake(tail(0.9, 1.83, "trafik")));
		org.junit.Assert.assertFalse("aradan sonra soru", YoldaWake.isWake(tail(0.95, 1.9, "mısın")));
	}

	private static String tail(double conf, double start, String word) {
		return "{\"result\" : [{\"conf\" : 1.0, \"end\" : 1.02, \"start\" : 0.42, \"word\" : \"merhaba\"}, "
				+ "{\"conf\" : 0.730109, \"end\" : 1.62, \"start\" : 1.08, \"word\" : \"yolda\"}, "
				+ "{\"conf\" : " + conf + ", \"end\" : " + (start + .4) + ", \"start\" : " + start + ", \"word\" : \"" + word + "\"}], "
				+ "\"text\" : \"merhaba yolda " + word + "\"}";
	}

	/** Eski "Hey Yolda" ile kendiliğinden açılan gerçek araç sonuçları: hiçbiri artık uyandırmaz. */
	@Test
	public void eskiYanlisUyanmalarArtikYok() {
		String[] real = {
				"{\"result\" : [{\"conf\" : 0.938070, \"end\" : 0.720000, \"start\" : 0.300000, \"word\" : \"yolda\"}], \"text\" : \"yolda\"}",
				"{\"result\" : [{\"conf\" : 0.922792, \"end\" : 2733.349951, \"start\" : 2733.169951, \"word\" : \"yolda\"}], \"text\" : \"yolda\"}",
				"{\"result\" : [{\"conf\" : 0.622609, \"end\" : 1536.614673, \"start\" : 1536.222827, \"word\" : \"hey\"}, "
						+ "{\"conf\" : 0.627517, \"end\" : 1536.949976, \"start\" : 1536.639985, \"word\" : \"yolda\"}], \"text\" : \"hey yolda\"}",
				"{\"result\" : [{\"conf\" : 0.453084, \"end\" : 1658.913101, \"start\" : 1658.673101, \"word\" : \"yola\"}, "
						+ "{\"conf\" : 0.954901, \"end\" : 1659.199976, \"start\" : 1658.929214, \"word\" : \"yolda\"}], \"text\" : \"yola yolda\"}",
				"{ \"result\" : [{ \"conf\" : 0.776618, \"end\" : 222.660175, \"start\" : 222.480006, \"word\" : \"yola\" }], \"text\" : \"yola\" }",
				"{\"text\" : \"hey yolda\"}", "{\"text\" : \"yolda\"}", "{\"text\" : \"merhaba\"}", "{\"text\" : \"[unk] yolda\"}",
				"{\"result\" : [{\"conf\" : 0.99, \"end\" : 0.8, \"start\" : 0.3, \"word\" : \"merhaba\"}], \"text\" : \"merhaba\"}",
				"{\"text\" : \"merhaba [unk] yolda\"}", "{\"text\" : \"yolda merhaba\"}",
				// serbest tanımanın doğal seslerdeki sonuçları (14 Ara): ifade cümlenin parçası
				"{\"result\" : [{\"conf\" : 1.0, \"end\" : 0.9, \"start\" : 0.5, \"word\" : \"merhaba\"}, "
						+ "{\"conf\" : 1.0, \"end\" : 1.5, \"start\" : 0.95, \"word\" : \"yoldayız\"}], \"text\" : \"merhaba yoldayız\"}",
				"{\"text\" : \"merhaba yoldaş\"}", "{\"text\" : \"herkese merhaba yolda trafik var\"}",
				"{\"text\" : \"merhaba yoldan sesleniyorum\"}", "{\"text\" : \"yoldayım geliyorum\"}",
				"{\"text\" : \"merhaba yolda mısın\"}"};
		for (String r : real)
			for (boolean playing : new boolean[]{false, true})
				for (boolean strict : new boolean[]{true, false})
					org.junit.Assert.assertFalse(r + " " + playing + " " + strict, YoldaWake.isWake(r, playing, strict));
	}

	@Test
	public void uyandirmaKonusmaArasinda() {
		org.junit.Assert.assertFalse(YoldaWake.isolated(10_000, 9_000, true));
		assertTrue(YoldaWake.isolated(10_000, 7_500, true));
		assertTrue(YoldaWake.isolated(10_000, 9_900, false));
		assertTrue(YoldaWake.hasSpeech("{\"text\" : \"[unk] [unk]\"}"));
		org.junit.Assert.assertFalse(YoldaWake.hasSpeech("{\"text\" : \"\"}"));
		org.junit.Assert.assertFalse(YoldaWake.hasSpeech("{\"partial\" : \"yolda\"}"));
	}

	@Test
	public void merhabaYoldaKomutOnEki() {
		assertEquals("trt haber aç", YoldaIntents.clean("Merhaba Yolda, TRT Haber aç lütfen."));
		assertEquals("saat kaç", YoldaIntents.clean("merhaba yolda saat kaç"));
	}

	// ---- radyo sesli komutu ----

	@Test
	public void radyoKomutu() {
		assertEquals("kral fm", YoldaVoice.radioQuery("kral fm aç"));
		assertEquals("joy türk", YoldaVoice.radioQuery("joy türk radyosunu aç"));
		assertEquals("metro fm", YoldaVoice.radioQuery("radyo metro fm"));
		assertNull(YoldaVoice.radioQuery("trt 1 aç"));
		assertNull(YoldaVoice.radioQuery("radyo aç"));
	}

	// ---- tanı günlüğü: önceki kapanış nedenleri ----

	@Test
	public void kapanisNedenleri() {
		assertEquals("BELLEK YETMEDİ (sistem kapattı)", YoldaLog.reasonName(3));
		assertEquals("ÇÖKME (Java)", YoldaLog.reasonName(4));
		assertEquals("YEREL ÇÖKME (native)", YoldaLog.reasonName(5));
		assertEquals("YANIT VERMEDİ (ANR)", YoldaLog.reasonName(6));
		assertEquals("bilinmiyor (99)", YoldaLog.reasonName(99));
	}

	private static YtMusic.Track track(String url) {
		return new YtMusic.Track(url, "t", "a", null, 0);
	}

	/** Araç günlüğü 23 Ara 23:38: sayfa ana sayfaya dönerken konum 0 göründü, şarkı baştan açıldı. */
	@Test
	public void muzikKurtarmaKaldigiYerdenAcar() {
		assertEquals(182, YoldaMusicPlayer.resumeSec(0, 182.4)); // konum başa düştü: son sağlam konum
		assertEquals(182, YoldaMusicPlayer.resumeSec(-1, 182.4));
		assertEquals(95, YoldaMusicPlayer.resumeSec(95.2, 95.2)); // normal
		assertEquals(0, YoldaMusicPlayer.resumeSec(-1, -1)); // yeni şarkı
		assertEquals(3, YoldaMusicPlayer.resumeSec(3, 8)); // gerçekten başlarda
		assertEquals(40, YoldaMusicPlayer.resumeSec(40, 182)); // geri sarıldı: okunan konum
	}
}
