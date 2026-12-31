package me.aap.fermata.media.yt;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class YtPicksTest {
	private static YtMusic.Track t(String id, String title, String by, long sec) {
		return new YtMusic.Track("https://www.youtube.com/watch?v=" + id, title, by, null, sec);
	}

	private static YtMusic.Found f(String id, String title, String by, long sec, long views, int days) {
		return new YtMusic.Found(t(id, title, by, sec), views, days, false, false);
	}

	/** YouTube Müzik kapalıyken video sonuçları şarkı gibi gösterilir. */
	@Test
	public void videolardanSarkilar() {
		List<YtMusic.Track> r = YtMusic.asSongs(List.of(t("a", "Tarkan - Kuzu Kuzu (Official Video)", "Tarkan Resmi", 240), t("b", "Kısa", "X", 30),
				t("c", "2 saat kesintisiz pop", "Y", 7200), t("d", "Şımarık | Official Audio", "Tarkan", 200), t("e", "Sezen Aksu - Gülümse [Lyric Video] (Remix)", "Z", 210), t("f", "(Official Video)", "Q", 100)));
		assertEquals(4, r.size());
		assertEquals("Kuzu Kuzu", r.get(0).title());
		assertEquals("Tarkan", r.get(0).artist());
		assertEquals("Şımarık", r.get(1).title());
		assertEquals("Tarkan", r.get(1).artist());
		assertEquals("Gülümse (Remix)", r.get(2).title());
		assertEquals("(Official Video)", r.get(3).title());
	}

	@Test
	public void kisaVideoVeTikTuzagiElenir() {
		List<YtMusic.Found> l = new ArrayList<>();
		l.add(f("aaaaaaaaaa1", "Evren nasıl başladı", "Barış Özcan", 900, 2_000_000, 40));
		l.add(f("aaaaaaaaaa2", "Komik an #shorts", "X", 90, 9_000_000, 2));
		l.add(f("aaaaaaaaaa3", "Kısa", "X", 20, 9_000_000, 2));
		l.add(f("aaaaaaaaaa4", "İNANILMAZ OLAY HERKES ŞOKTA KALDI!!!", "X", 600, 9_000_000, 2));
		l.add(f("aaaaaaaaaa5", "Kimse izlemedi", "Y", 600, 12, 900));
		List<YtMusic.Track> r = YtPicks.videos(List.of(l), Set.of(), 3, 10, false);
		assertEquals(1, r.size());
		assertEquals("aaaaaaaaaa1", r.get(0).id());
	}

	@Test
	public void birKanalSayfayiKaplamaz() {
		List<YtMusic.Found> a = new ArrayList<>(), b = new ArrayList<>();
		for (int i = 0; i < 9; i++) {
			a.add(f("kanalbir00" + i, "Bölüm " + i, "Bir", 900, 5_000_000, 10));
			b.add(f("kanaliki00" + i, "Kısım " + i, "İki", 900, 50_000, 10));
		}
		List<YtMusic.Track> r = YtPicks.videos(List.of(a, b), Set.of("kanalbir000"), 2, 10, false);
		assertEquals(4, r.size());
		assertEquals("Bir", r.get(0).artist());
		assertEquals("Kaynaklar sırayla", "İki", r.get(1).artist());
		for (YtMusic.Track x : r) assertNotEquals("İzlenen yeniden önerilmez", "kanalbir000", x.id());
	}

	@Test
	public void haberEskimez() {
		List<YtMusic.Found> l = List.of(f("haberhabe01", "Dünkü haber", "TRT Haber", 300, 40_000, 1), f("haberhabe02", "Eski haber", "TRT Haber", 300, 4_000_000, 60));
		List<YtMusic.Track> r = YtPicks.videos(List.of(l), Set.of(), 5, 10, true);
		assertEquals(1, r.size());
		assertEquals("haberhabe01", r.get(0).id());
	}

	@Test
	public void ayniSarkiTekrarEtmez() {
		List<YtMusic.Track> a = List.of(t("sarkisark01", "Dudu", "Tarkan", 270), t("sarkisark02", "Dudu (Remix)", "Tarkan", 300), t("sarkisark03", "Kuzu Kuzu", "Tarkan", 230));
		List<YtMusic.Track> b = List.of(t("sarkisark04", "Gülpembe", "Barış Manço", 280), t("sarkisark05", "Bir saatlik karışım", "Barış Manço", 3700));
		List<YtMusic.Track> r = YtPicks.songs(List.of(a, b), new HashSet<>(), 4, 10);
		assertEquals(List.of("sarkisark01", "sarkisark04", "sarkisark03"), r.stream().map(YtMusic.Track::id).toList());
	}

	@Test
	public void gunlukSecimSabitAmaHerGunBaska() {
		String[] pool = YtPicks.MUSIC.get("Türkçe Pop");
		assertEquals(YtPicks.pick(pool, 100, 5), YtPicks.pick(pool, 100, 5));
		boolean other = false;
		for (int d = 101; d < 106; d++) other |= !YtPicks.pick(pool, 100, 5).equals(YtPicks.pick(pool, d, 5));
		assertTrue(other);
		assertEquals(3, YtPicks.pick(new String[]{"a", "b", "c"}, 1, 9).size());
	}

	@Test
	public void sevilenSanatcilar() {
		List<YtMusic.Track> h = List.of(t("aaaaaaaaaa1", "x", "Duman", 200), t("aaaaaaaaaa2", "y", "Tarkan - Topic", 200), t("aaaaaaaaaa3", "z", "Tarkan & Ajda Pekkan", 200));
		assertEquals(List.of("Tarkan", "Duman"), YtPicks.favorites(h, 5));
	}

	@Test
	public void tarihVeIzlenme() {
		assertEquals(21, YtPicks.days("3 hafta önce"));
		assertEquals(0, YtPicks.days("5 saat önce"));
		assertEquals(730, YtPicks.days("2 years ago"));
		assertEquals(-1, YtPicks.days(null));
		assertEquals("1,2 Mn izlenme · 3 gün önce", YtPicks.facts(f("aaaaaaaaaa1", "x", "y", 200, 1_230_000, 3)));
		assertEquals("45 B izlenme · 2 ay önce", YtPicks.facts(f("aaaaaaaaaa1", "x", "y", 200, 45_300, 65)));
	}

	@Test
	public void telefonKopyasininAdi() {
		assertEquals("Tarkan - Dudu", YtPhoneCopy.name(t("aaaaaaaaaa1", "Dudu", "Tarkan - Topic", 200)));
		assertEquals("Tarkan - Dudu", YtPhoneCopy.name(t("aaaaaaaaaa1", "Tarkan - Dudu", "Tarkan", 200)));
		assertFalse(YtPhoneCopy.name(t("aaaaaaaaaa1", "a/b\\c:d*?", "x", 200)).matches(".*[\\\\/:*?].*"));
		assertEquals(".webm", YtPhoneCopy.kind(new byte[]{0x1A, 0x45, (byte) 0xDF, (byte) 0xA3}, 4)[0]);
		assertEquals(".m4a", YtPhoneCopy.kind(new byte[]{0, 0, 0, 24, 'f', 't', 'y', 'p'}, 8)[0]);
	}
}
