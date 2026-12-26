package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.List;

import me.aap.fermata.media.yt.YtMusic;
import me.aap.fermata.ui.view.YoldaLive;

/** Canlı göstergelerin verisi: gerçek bilgiden, uydurma yok. */
public class YoldaLiveDataTest {
	@Test
	public void doviz() {
		String s = "";
		for (int i = 1; i <= 20; i++) s = YoldaLiveData.fxPush(s, "202612" + (i + 9), 40 + i);
		assertEquals(14, s.split(",").length);
		s = YoldaLiveData.fxPush(s, "20261229", 99); // aynı gün: son değer geçerli
		assertEquals(14, s.split(",").length);
		assertTrue(s.endsWith("20261229:99.0"));
		assertNull(YoldaLiveData.fxLine("20261229:1.0,20261230:2.0")); // iki günden eğri çizilmez
		YoldaLive.Data d = YoldaLiveData.fxLine(s);
		assertNotNull(d);
		assertEquals(13, d.mark());
	}

	@Test
	public void namaz() {
		List<YoldaInfo.Prayer> l = List.of(new YoldaInfo.Prayer("İmsak", "06:00"), new YoldaInfo.Prayer("Öğle", "13:00"), new YoldaInfo.Prayer("Akşam", "18:00"),
				new YoldaInfo.Prayer("Yatsı", "20:00"));
		YoldaLive.Data d = YoldaLiveData.prayer(l, 13 * 60 + 1);
		assertNotNull(d);
		assertEquals(5, d.v().length);
		assertEquals(2, d.mark()); // sıradaki Akşam
		assertTrue((d.v()[0] > d.v()[2]) && (d.v()[0] < d.v()[3]));
		assertEquals(0, YoldaLiveData.prayer(l, 23 * 60).mark()); // gece: yarının İmsak'ı
		assertNull(YoldaLiveData.prayer(List.of(), 60));
	}

	@Test
	public void radarlar() {
		List<YoldaRadarCore.Cam> c = List.of(new YoldaRadarCore.Cam(1, 41.01, 29, 50, 0, 'r'), new YoldaRadarCore.Cam(2, 41, 29.02, 50, 0, 'r'),
				new YoldaRadarCore.Cam(3, 42, 29, 50, 0, 'r'));
		YoldaLive.Data d = YoldaLiveData.radars(c, 41, 29, 0);
		assertNotNull(d);
		assertEquals(2, YoldaLiveData.around(d)); // 111 km ötedeki sayılmaz
		assertEquals(0, d.v()[0], 1);
		assertEquals(90, d.v()[2], 1);
		assertEquals(-90, YoldaLiveData.radars(c, 41, 29, 90).v()[0], 1); // doğuya giderken kuzeydeki solda
		assertNull(YoldaLiveData.radars(c, Double.NaN, 29, 0));
		assertNull(YoldaLiveData.radars(List.of(), 41, 29, 0));
	}

	@Test
	public void macDizisi() {
		List<YoldaSports.Match> l = List.of(new YoldaSports.Match("Fenerbahçe", "Rize", 2, 0, "", ""), new YoldaSports.Match("Trabzon", "Fenerbahçe", 1, 1, "", ""),
				new YoldaSports.Match("Göztepe", "Fenerbahçe", 3, 1, "", ""), new YoldaSports.Match("Konya", "Bursa", 3, 1, "", ""));
		assertArrayEquals(new float[]{-1, 0, 1}, YoldaLiveData.form(l, "Fenerbahçe").v(), 0);
		assertNull(YoldaLiveData.form(l, null)); // takım seçilmemiş: kazanan kime göre belli değil
	}

	@Test
	public void takvimVeHatirlatma() {
		long now = 1_800_000_000_000L, h = 3_600_000L;
		List<YoldaCalendar.Event> ev = List.of(new YoldaCalendar.Event(now - h, now + h, "Toplantı", "", false), new YoldaCalendar.Event(now, now + 24 * h, "Bayram", "", true),
				new YoldaCalendar.Event(now + 6 * h, now + 7 * h, "Diş", "", false), new YoldaCalendar.Event(now + 20 * h, now + 21 * h, "Yarın", "", false));
		assertArrayEquals(new float[]{0, 1 / 12f, .5f, 7 / 12f}, YoldaLiveData.hours(ev, now).v(), .01f);
		assertNull(YoldaLiveData.hours(List.of(), now));
		YoldaLive.Data r = YoldaLiveData.remind(List.of(new YoldaNotes.Reminder(now + 30 * 60_000, "x")), now);
		assertEquals("30", r.label());
		assertEquals("2s", YoldaLiveData.remind(List.of(new YoldaNotes.Reminder(now + 2 * h, "x")), now).label());
	}

	@Test
	public void halkaVeBaslik() {
		assertEquals("!", YoldaLiveData.careRing(-3).label());
		assertEquals("78", YoldaLiveData.battery(new int[]{78, 0}).label());
		assertNull(YoldaLiveData.battery(new int[]{-1, 0}));
		assertNull(YoldaLiveData.resume(List.of(new YoldaPlayHistory.Entry("a", "TRT 1", "TV", null, 0, 0, 1)))); // canlı yayının neresi olmaz
		assertEquals("%50", YoldaLiveData.resume(List.of(new YoldaPlayHistory.Entry("a", "x", "Video", null, 300_000, 600_000, 1))).label());
		assertEquals("Meteoroloji'den dört il için…", YoldaCardStats.headline("Meteoroloji'den dört il için kuvvetli yağış uyarısı", 30));
		assertEquals("Kısa başlık", YoldaCardStats.headline("Kısa başlık", 30));
	}

	@Test
	public void medyaResimleri() {
		assertNull(YoldaLiveData.covers(java.util.List.of()));
		YoldaLive.Data d = YoldaLiveData.covers(java.util.List.of(new YtMusic.Track("https://y/watch?v=a", "Bir\tşarkı", "x", "https://r/1.jpg", 10),
				new YtMusic.Track("https://y/watch?v=b", "Resimsiz", "x", null, 10)));
		assertEquals("https://r/1.jpg\tBir şarkı", d.label());
		java.util.List<YoldaPlayHistory.Entry> l = java.util.List.of(new YoldaPlayHistory.Entry("tv:1", "TRT 1", "TV", null, 0, 0, 3),
				new YoldaPlayHistory.Entry("r:1", "Kral FM", "Radyo", null, 0, 0, 2), new YoldaPlayHistory.Entry("x", "Yayın", "TV", "http://a/b.m3u8", 0, 0, 1));
		assertEquals("i:tv:1\tTRT 1\n\tYayın", YoldaLiveData.screens(l).label());
		assertEquals("Kral FM", YoldaLiveData.dial(l).label());
		assertNull(YoldaLiveData.dial(l.subList(0, 1)));
	}
}
