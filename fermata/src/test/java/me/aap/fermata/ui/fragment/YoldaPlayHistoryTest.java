package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

/** "Kaldığın yerden" geçmişi: başa alma, sınır, ilerleme, zaman yazısı. */
public class YoldaPlayHistoryTest {
	private static YoldaPlayHistory.Entry e(String id, long pos, long dur, long at) {
		return new YoldaPlayHistory.Entry(id, "Ad " + id, "Müzik", null, pos, dur, at);
	}

	@Test
	public void basaAlirVeSinirlar() {
		List<YoldaPlayHistory.Entry> l = new ArrayList<>();
		for (int i = 0; i < 20; i++) l = YoldaPlayHistory.push(l, e("x" + i, 0, 0, i));
		assertEquals(YoldaPlayHistory.MAX, l.size());
		assertEquals("x19", l.get(0).id());
		l = YoldaPlayHistory.push(l, e("x15", 0, 0, 99)); // yeniden çalındı: başa, tek kez
		assertEquals("x15", l.get(0).id());
		assertEquals(YoldaPlayHistory.MAX, l.size());
		assertEquals(1, l.stream().filter(x -> x.id().equals("x15")).count());
		List<YoldaPlayHistory.Entry> back = YoldaPlayHistory.decode(YoldaPlayHistory.encode(l));
		assertEquals(l, back);
	}

	@Test
	public void ilerlemeVeZaman() {
		assertEquals(42, e("a", 42_000, 100_000, 0).percent());
		assertEquals(-1, e("a", 0, 0, 0).percent());
		long now = 10L * 24 * 3600_000;
		assertEquals("az önce", YoldaPlayHistory.ago(now - 30_000, now));
		assertEquals("5 dk önce", YoldaPlayHistory.ago(now - 5 * 60_000, now));
		assertEquals("2 sa önce", YoldaPlayHistory.ago(now - 2 * 3600_000, now));
		assertEquals("dün", YoldaPlayHistory.ago(now - 25 * 3600_000L, now));
		assertEquals("3 gün önce", YoldaPlayHistory.ago(now - 3 * 24 * 3600_000L, now));
		List<YoldaPlayHistory.Entry> l = List.of(new YoldaPlayHistory.Entry("t", "TRT 1", "TV", null, 0, 0, now - 5 * 60_000),
				e("s", 42_000, 100_000, 0));
		assertEquals("TRT 1 · 5 dk önce · Ad s %42", YoldaPlayHistory.line(l, now));
		// yeni başlamış (%0): yüzde yazılmaz
		List<YoldaPlayHistory.Entry> z = List.of(new YoldaPlayHistory.Entry("x", "x36xhzz", "Video", null, 200, 600_000, now));
		assertEquals("x36xhzz · az önce", YoldaPlayHistory.line(z, now));
	}

	/** Çıplak adres yerine okunur ad (Panel'de "https://test-streams.mux…" yazıyordu). */
	@Test
	public void adrestenOkunurAd() {
		assertEquals("Film Adı", YoldaPlayHistory.displayName("https://site.com/yol/Film_Ad%C4%B1.mp4?x=1", null));
		assertEquals("x36xhzz", YoldaPlayHistory.displayName("https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8", null));
		assertEquals("radyo.example.com", YoldaPlayHistory.displayName("https://www.radyo.example.com:8000/live/index.m3u8", null));
		assertEquals("Şarkı", YoldaPlayHistory.displayName("Şarkı", "https://a.b/c.mp3"));
		assertEquals("c", YoldaPlayHistory.displayName("", "https://a.b/x/cc.mp3").substring(0, 1));
		assertEquals("a.b", YoldaPlayHistory.displayName(null, "https://a.b/"));
		assertEquals("Film Adı", new YoldaPlayHistory.Entry("1", "https://s.com/Film_Adı.mkv", "Video", null, 0, 0, 0).name());
		// aynı adres farklı kimlikle: tek kayıt
		List<YoldaPlayHistory.Entry> l = new ArrayList<>();
		for (int i = 0; i < 3; i++)
			l = YoldaPlayHistory.push(l, new YoldaPlayHistory.Entry("id" + i, "x", "Video", "https://a.b/x.m3u8", 0, 0, i));
		assertEquals(1, l.size());
	}

	/** Makinenin verdiği kod ad diye gösterilmez; gerçek adlara dokunulmaz. */
	@Test
	public void kodAdDegil() {
		String id = "9f1c2e7a-0b4d-4c1e-9a77-3d2f5b6c8e10";
		assertEquals("site.com", YoldaPlayHistory.displayName("https://www.site.com/v/" + id + ".mp4", null));
		assertEquals("site.com", YoldaPlayHistory.displayName(id, "https://site.com/v/" + id + ".mp4"));
		assertEquals("Adsız kayıt", YoldaPlayHistory.displayName(id, null));
		assertEquals("Adsız kayıt", YoldaPlayHistory.displayName(id + ".mp3", "file:///storage/" + id + ".mp3"));
		assertEquals("Adsız kayıt", YoldaPlayHistory.cleanTitle("d41d8cd98f00b204e9800998ecf8427e.mp4"));
		for (String s : new String[]{"VID_20240512_101112", "Beyaz Show 2024", "5445", "dQw4w9WgXcQ", "Facebookabcdefabcdefab"}) assertEquals(s, YoldaPlayHistory.displayName(s, null));
	}

	/** Şimdi çalıyor başlığında dosya uzantısı / adres görünmez. */
	@Test
	public void temizBaslik() {
		assertEquals("x36xhzz", YoldaPlayHistory.cleanTitle("x36xhzz.m3u8"));
		assertEquals("Film Adı", YoldaPlayHistory.cleanTitle("Film_Adı.MKV"));
		assertEquals("Şarkı adı.mp3 değil", YoldaPlayHistory.cleanTitle("Şarkı adı.mp3 değil"));
		assertEquals("Dr. Dre - Still D.R.E.", YoldaPlayHistory.cleanTitle("Dr. Dre - Still D.R.E."));
		assertEquals("TRT 1", YoldaPlayHistory.cleanTitle("TRT 1"));
		assertEquals("x36xhzz", YoldaPlayHistory.cleanTitle("https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"));
		assertEquals(null, YoldaPlayHistory.cleanTitle(null));
	}
}
