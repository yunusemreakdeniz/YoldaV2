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
		assertEquals("61:01", MusicFragment.fmt(3661));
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

	// ---- "Hey Yolda" uyandırma ----

	@Test
	public void heyYolda() {
		// gerçek (sentetik) "hey yolda" kayıtlarının Vosk sonucu: model "hey"i duymaz, tek "yolda" verir
		String real1 = "{\"result\" : [{\"conf\" : 0.938070, \"end\" : 0.720000, \"start\" : 0.300000, \"word\" : \"yolda\"}], \"text\" : \"yolda\"}";
		String real2 = "{\"result\" : [{\"conf\" : 0.991270, \"end\" : 1.290000, \"start\" : 0.720000, \"word\" : \"yolda\"}], \"text\" : \"yolda\"}";
		assertTrue(YoldaWake.isWake(real1));
		assertTrue(YoldaWake.isWake(real2));
		assertTrue(YoldaWake.isWake("{\"text\" : \"hey yolda\"}"));
		assertTrue(YoldaWake.isWake("{\"text\" : \"hey yol da\"}"));
		assertTrue(YoldaWake.isWake("{\"text\" : \"HEY YOLDA\"}"));
		assertTrue(YoldaWake.isWake("{\"text\" : \"ey yolda\"}"));
		assertTrue(YoldaWake.isWake("{\"result\" : [{\"conf\" : 1.0, \"word\" : \"hey\"}, "
				+ "{\"conf\" : 0.97, \"word\" : \"yolda\"}], \"text\" : \"hey yolda\"}"));
		// sıkı kip: ara sonuç sayılmaz
		org.junit.Assert.assertFalse(YoldaWake.isWake("{\"partial\" : \"hey yolda\"}"));
		org.junit.Assert.assertFalse(YoldaWake.isWake("{\"partial\" : \"yolda\"}"));
		// sıkı kip: güven düşük (sohbette "yoldayım", "yolda kaldık" benzeri)
		org.junit.Assert.assertFalse(YoldaWake.isWake(real1.replace("0.938070", "0.71")));
		org.junit.Assert.assertFalse(YoldaWake.isWake("{\"result\" : [{\"conf\" : 0.31, \"word\" : \"hey\"}, "
				+ "{\"conf\" : 0.42, \"word\" : \"yolda\"}], \"text\" : \"hey yolda\"}"));
		// sıkı kip: süre doğal değil (0.1 sn çıtırtı, 2 sn uzatılmış)
		org.junit.Assert.assertFalse(YoldaWake.isWake(real1.replace("\"end\" : 0.720000", "\"end\" : 0.400000")));
		org.junit.Assert.assertFalse(YoldaWake.isWake(real1.replace("\"end\" : 0.720000", "\"end\" : 2.300000")));
		// tek "yola" artık uyandırmaz; "hey yola" yalnız normal kipte
		org.junit.Assert.assertFalse(YoldaWake.isWake("{\"text\" : \"yola\"}"));
		// güven / süre bilgisi olmayan tek "yolda" sıkı kipte uyandırmaz (sohbette gereksiz açılma); normal kipte uyandırır
		org.junit.Assert.assertFalse(YoldaWake.isWake("{\"text\" : \"yolda\"}"));
		assertTrue(YoldaWake.isWake("{\"text\" : \"yolda\"}", false, false));
		org.junit.Assert.assertFalse(YoldaWake.isWake("{\"text\" : \"hey yola\"}"));
		assertTrue(YoldaWake.isWake("{\"text\" : \"hey yola\"}", false, false));
		// devamı olan ya da uzun cümle içi uyandırmaz
		org.junit.Assert.assertFalse(YoldaWake.isWake("{\"text\" : \"yola [unk]\"}"));
		org.junit.Assert.assertFalse(YoldaWake.isWake("{\"text\" : \"hey yolda [unk]\"}"));
		org.junit.Assert.assertFalse(YoldaWake.isWake("{\"text\" : \"[unk] [unk] yolda [unk]\"}"));
		// bir şey çalarken: tek "yolda" uyandırmaz, açık "hey yolda" yüksek güvenle uyandırır
		org.junit.Assert.assertFalse(YoldaWake.isWake(real2, true));
		org.junit.Assert.assertFalse(YoldaWake.isWake("{\"text\" : \"[unk] yolda\"}", true));
		assertTrue(YoldaWake.isWake("{\"result\" : [{\"conf\" : 0.99, \"word\" : \"hey\"}, {\"conf\" : 0.98, \"word\" : \"yolda\"}], "
				+ "\"text\" : \"hey yolda\"}", true));
		// normal kip (daha duyarlı): eski davranış
		assertTrue(YoldaWake.isWake("{\"partial\" : \"hey yolda\"}", false, false));
		assertTrue(YoldaWake.isWake(real1.replace("0.938070", "0.71"), false, false));
		org.junit.Assert.assertFalse(YoldaWake.isWake("{\"partial\" : \"\"}"));
		org.junit.Assert.assertFalse(YoldaWake.isWake(null));
	}

	@Test
	public void heyYoldaTekBasina() {
		// sohbetin ortasında: önceki konuşmadan 2 sn geçmeden "yolda" uyandırmaz (sıkı kip)
		org.junit.Assert.assertFalse(YoldaWake.isolated(10_000, 9_000, true));
		// araç günlüğü (9 Ara): kısa söylenen gerçek "hey yolda" (0.18 sn, 0.92) uyandırmalı
		assertTrue(YoldaWake.isWake("{\"result\" : [{\"conf\" : 0.922792, \"end\" : 2733.349951, \"start\" : 2733.169951, "
				+ "\"word\" : \"yolda\"}], \"text\" : \"yolda\"}"));
		// araç günlüğü (10 Ara, müzik çalarken): "hey" ve "yolda" ayrı ayrı duyuldu, güven 0.62
		String hey = "{\"result\" : [{\"conf\" : 0.622609, \"end\" : 1536.614673, \"start\" : 1536.222827, \"word\" : \"hey\"}, "
				+ "{\"conf\" : 0.627517, \"end\" : 1536.949976, \"start\" : 1536.639985, \"word\" : \"yolda\"}], \"text\" : \"hey yolda\"}";
		assertTrue(YoldaWake.isWake(hey, true, true));
		org.junit.Assert.assertFalse(YoldaWake.isWake(hey.replace("0.622609", "0.40"), true, true));
		// "yola yolda": "hey" "yola" duyulmuş, "yolda" kesin
		String yy = "{\"result\" : [{\"conf\" : 0.453084, \"end\" : 1658.913101, \"start\" : 1658.673101, \"word\" : \"yola\"}, "
				+ "{\"conf\" : 0.954901, \"end\" : 1659.199976, \"start\" : 1658.929214, \"word\" : \"yolda\"}], \"text\" : \"yola yolda\"}";
		assertTrue(YoldaWake.isWake(yy, true, true));
		org.junit.Assert.assertFalse(YoldaWake.isWake(yy.replace("0.954901", "0.80"), true, true));
		org.junit.Assert.assertFalse(YoldaWake.isWake("{\"text\" : \"yola yolda [unk]\"}"));
		// tek "yola" yine uyandırmaz (gündelik sözcük)
		org.junit.Assert.assertFalse(YoldaWake.isWake("{\"result\" : [{\"conf\" : 0.968743, \"end\" : 1527.589976, "
				+ "\"start\" : 1527.169976, \"word\" : \"yola\"}], \"text\" : \"yola\"}"));
		// güveni düşük tek "yolda": hemen değil, yinelenirse
		String low = "{\"result\" : [{\"conf\" : 0.686870, \"end\" : 2628.749687, \"start\" : 2628.420273, "
				+ "\"word\" : \"yolda\"}], \"text\" : \"yolda\"}";
		org.junit.Assert.assertFalse(YoldaWake.isWake(low));
		assertTrue(YoldaWake.nearWake(low, false));
		org.junit.Assert.assertFalse(YoldaWake.nearWake(low, true)); // bir şey çalarken yok
		org.junit.Assert.assertFalse(YoldaWake.nearWake("{\"text\" : \"yolda\"}", false)); // güven/süre bilinmiyor
		org.junit.Assert.assertFalse(YoldaWake.nearWake(low.replace("0.686870", "0.45"), false));
		org.junit.Assert.assertFalse(YoldaWake.nearWake("{\"text\" : \"yolda [unk]\"}", false));
		assertTrue(YoldaWake.repeatWake(100_000, 60_000, 10_000)); // 40 sn sonra yeniden, arada konuşma yok
		org.junit.Assert.assertFalse(YoldaWake.repeatWake(100_000, 60_000, 70_000)); // arada konuşma var
		org.junit.Assert.assertFalse(YoldaWake.repeatWake(200_000, 60_000, 10_000)); // çok önceydi
		org.junit.Assert.assertFalse(YoldaWake.repeatWake(100_000, 0, 0)); // önceki yok
		assertTrue(YoldaWake.repeatWake(61_200, 60_000, 10_000)); // araçta peş peşe iki deneme, 1,2 sn arayla
		org.junit.Assert.assertFalse(YoldaWake.repeatWake(60_300, 60_000, 10_000)); // aynı anda iki sonuç
		// araç günlüğü 10 Ara: "hey yolda" yalnız "yola" diye geldi; tek başına uyandırmaz, "neredeyse" sayılır
		String yola = "{ \"result\" : [{ \"conf\" : 0.776618, \"end\" : 222.660175, \"start\" : 222.480006, \"word\" : \"yola\" }], \"text\" : \"yola\" }";
		org.junit.Assert.assertFalse(YoldaWake.isWake(yola, false, true));
		org.junit.Assert.assertFalse(YoldaWake.isWake(yola, true, true));
		assertTrue(YoldaWake.loneYola(yola, false, false));
		assertTrue(YoldaWake.loneYola(yola, true, false)); // TV açıkken 0.78
		String weak = yola.replace("0.776618", "0.351741");
		org.junit.Assert.assertFalse(YoldaWake.loneYola(weak, false, false));
		assertTrue(YoldaWake.loneYola(weak, false, true)); // ara sonuç az önce "yolda" dedi
		org.junit.Assert.assertFalse(YoldaWake.loneYola(yola.replace("0.776618", "0.5"), true, false)); // çalarken eşik 0.55
		assertTrue(YoldaWake.loneYola(yola.replace("0.776618", "0.585142"), true, false)); // 11 Ara, TV açıkken
		assertTrue(YoldaWake.loneYola(yola.replace("0.776618", "0.409192").replace("\"yola\"", "\"yolda\""), false, false)); // tek "yolda" 0.41
		assertTrue(YoldaWake.repeatWake(180_000, 80_000, 10_000)); // 100 sn sonra ikinci deneme
		org.junit.Assert.assertFalse(YoldaWake.loneYola("{\"partial\" : \"yola\"}", false, true));
		org.junit.Assert.assertFalse(YoldaWake.loneYola("{\"text\" : \"yola\"}", false, true)); // süre bilinmiyor
		org.junit.Assert.assertFalse(YoldaWake.loneYola(yola.replace("\"text\" : \"yola\"", "\"text\" : \"yola [unk]\""), false, true));
		org.junit.Assert.assertFalse(YoldaWake.loneYola(yola.replace("222.660175", "224.0"), false, true)); // uzatılmış
		assertTrue(YoldaWake.isolated(10_000, 7_500, true));
		assertTrue(YoldaWake.isolated(10_000, 9_900, false));
		assertTrue(YoldaWake.hasSpeech("{\"text\" : \"[unk] [unk]\"}"));
		org.junit.Assert.assertFalse(YoldaWake.hasSpeech("{\"text\" : \"\"}"));
		org.junit.Assert.assertFalse(YoldaWake.hasSpeech("{\"partial\" : \"yolda\"}"));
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
}
