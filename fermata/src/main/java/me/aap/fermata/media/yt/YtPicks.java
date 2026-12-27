package me.aap.fermata.media.yt;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * YouTube ve müzik önerileri (kullanıcı isteği 27 Ara: "daha güzel içerikler"). Tek bir genel arama yerine bilinen
 * kanal ve sanatçı havuzlarından o güne göre seçilenler, izlenenlere / dinlenenlere benzeyenlerle karıştırılır;
 * kısa videolar, tekrarlar ve tıklama tuzağı başlıklar elenir. Ağ işi yoktur; seçim kuralları burada durur.
 */
public final class YtPicks {
	/** Video konuları: ad ve kaynak aramalar. */
	public static final Map<String, String[]> VIDEO = new LinkedHashMap<>();
	/** Müzik rafları: ad ve sanatçılar. */
	public static final Map<String, String[]> MUSIC = new LinkedHashMap<>();
	/** Ruh hâlleri: ad ve aramalar. */
	public static final Map<String, String[]> MOOD = new LinkedHashMap<>();

	static {
		VIDEO.put("Bilim ve belgesel", new String[]{"Barış Özcan", "Evrim Ağacı", "TRT Belgesel", "Ruhi Çenet", "belgesel uzay türkçe", "National Geographic Türkiye", "Bebar Bilim"});
		VIDEO.put("Tarih ve kültür", new String[]{"32. Gün Arşivi", "Beyaz Tarih", "Celal Şengör", "İlber Ortaylı", "Flu TV", "TRT 2 belgesel"});
		VIDEO.put("Eğlence", new String[]{"Güldür Güldür Show", "Konuşanlar Hasan Can Kaya", "Çok Güzel Hareketler 2", "Cem Yılmaz", "Tolga Çevik", "Olacak O Kadar"});
		VIDEO.put("Otomobil", new String[]{"Doğan Kabak otomobil", "Otopark com test", "Motor1 Türkiye", "ilk sürüş izlenimi", "Sekizsilindir"});
		VIDEO.put("Gezi", new String[]{"gezi vlog türkiye karavan", "Rotasız Seyyah", "Gezgin yol belgeseli", "Türkiye drone 4k", "tren yolculuğu belgesel türkçe"});
		VIDEO.put("Teknoloji", new String[]{"ShiftDelete Net", "Webtekno", "Technopat", "Donanım Arşivi", "yapay zeka türkçe anlatım"});
		VIDEO.put("Söyleşi", new String[]{"Mirgün Cabas söyleşi", "Oğuzhan Uğur Mevzular Açık Mikrofon", "Fatih Altaylı", "Cüneyt Özdemir", "podcast türkçe sohbet"});
		VIDEO.put("Haber", new String[]{"NTV haber", "Habertürk haber", "BBC News Türkçe", "DW Türkçe", "TRT Haber", "son dakika haber bugün"});
		VIDEO.put("Müzik", new String[]{"resmi video klip türkçe", "akustik performans türkçe", "JoyTurk Akustik", "netd müzik", "konser kaydı türkçe canlı"});
		VIDEO.put("Spor", new String[]{"beIN SPORTS Türkiye özet", "Süper Lig maç özeti", "UEFA Şampiyonlar Ligi özet", "TRT Spor özet", "Formula 1 yarış özeti", "Filenin Sultanları maç özeti"});
		VIDEO.put("Yemek", new String[]{"Refika'nın Mutfağı", "Nefis Yemek Tarifleri", "Arda'nın Mutfağı", "sokak lezzetleri türkiye", "Yemekte Bu Akşam"});
		VIDEO.put("Çocuk", new String[]{"TRT Çocuk", "Rafadan Tayfa", "Niloya", "Kukuli", "Pırıl çizgi film", "Masal dinle türkçe"});

		MUSIC.put("Türkçe Pop", new String[]{"Tarkan", "Sezen Aksu", "Sertab Erener", "Mabel Matiz", "Edis", "Simge", "Zeynep Bastık", "Melike Şahin", "Yalın", "Kenan Doğulu", "Gülşen", "Buray", "Levent Yüksel", "Nazan Öncel", "Ajda Pekkan", "Mustafa Sandal", "Hande Yener", "Emre Aydın"});
		MUSIC.put("Yolda iyi gider", new String[]{"Barış Manço", "Cem Karaca", "MFÖ", "Erkin Koray", "Duman", "Yüzyüzeyken Konuşuruz", "Dedublüman", "Pinhani", "Kaan Boşnak", "Evdeki Saat", "Madrigal", "Can Bonomo"});
		MUSIC.put("Rock ve alternatif", new String[]{"mor ve ötesi", "Şebnem Ferah", "Teoman", "maNga", "Athena", "Vega", "Kargo", "Yüksek Sadakat", "Adamlar", "Son Feci Bisiklet", "Redd", "Gripin"});
		MUSIC.put("Türkçe Rap", new String[]{"Ceza", "Sagopa Kajmer", "Ezhel", "Motive", "UZI", "Şanışer", "Gazapizm", "Ben Fero", "Contra", "Hidra", "Norm Ender", "Lvbel C5"});
		MUSIC.put("Arabesk", new String[]{"Müslüm Gürses", "Orhan Gencebay", "Ferdi Tayfur", "İbrahim Tatlıses", "Bergen", "Azer Bülbül", "Ebru Gündeş", "Hakan Altun", "Cengiz Kurtoğlu", "Yıldız Tilbe"});
		MUSIC.put("Türkü", new String[]{"Neşet Ertaş", "Selda Bağcan", "Zülfü Livaneli", "Ahmet Kaya", "Aşık Veysel", "Musa Eroğlu", "Belkıs Akkale", "Volkan Konak", "Kazım Koyuncu", "Sabahat Akkiraz"});
		MUSIC.put("Yabancı", new String[]{"The Weeknd", "Coldplay", "Dua Lipa", "Adele", "Queen", "Imagine Dragons", "Bruno Mars", "Billie Eilish", "Daft Punk", "ABBA", "Michael Jackson", "Arctic Monkeys", "Ed Sheeran", "Pink Floyd"});

		MOOD.put("Enerji", new String[]{"Tarkan", "Hande Yener", "Athena", "Dua Lipa", "Daft Punk", "Serdar Ortaç"});
		MOOD.put("Yolculuk", new String[]{"Barış Manço", "MFÖ", "Duman", "Coldplay", "Cem Karaca", "Pinhani", "Yeni Türkü"});
		MOOD.put("Dinlendirici", new String[]{"Birsen Tezer", "Bülent Ortaçgil", "Ludovico Einaudi", "Norah Jones", "Fikret Kızılok", "Jehan Barbur"});
		MOOD.put("Romantik", new String[]{"Yalın", "Sezen Aksu", "Kayahan", "Ed Sheeran", "Funda Arar", "Rafet El Roman"});
		MOOD.put("Hüzünlü", new String[]{"Müslüm Gürses", "Ahmet Kaya", "Emre Aydın", "Şebnem Ferah", "Adele", "Yıldız Tilbe"});
		MOOD.put("Parti", new String[]{"Gülşen", "Edis", "Simge", "David Guetta", "Mustafa Sandal", "Calvin Harris"});
		MOOD.put("Odaklanma", new String[]{"lofi beats", "Hans Zimmer", "Yann Tiersen", "Max Richter", "Tycho"});
		MOOD.put("Antrenman", new String[]{"Eminem", "Ceza", "Imagine Dragons", "Survivor eye of the tiger", "maNga", "The Prodigy"});
	}

	private YtPicks() {
	}

	/** Havuzdan o güne özgü n ad: her gün başka, gün içinde aynı. */
	public static List<String> pick(String[] pool, long seed, int n) {
		List<String> l = new ArrayList<>(List.of(pool));
		java.util.Collections.shuffle(l, new Random(seed * 31 + pool.length));
		return new ArrayList<>(l.subList(0, Math.min(n, l.size())));
	}

	/** En çok geçen kanal / sanatçılar; eşitlikte yeni olan önce. */
	public static List<String> favorites(List<YtMusic.Track> history, int n) {
		Map<String, Integer> c = new LinkedHashMap<>();
		for (YtMusic.Track t : history) {
			String a = artist(t.artist());
			if (!a.isEmpty()) c.merge(a, 1, Integer::sum);
		}
		List<String> l = new ArrayList<>(c.keySet());
		l.sort((x, y) -> c.get(y) - c.get(x)); // kararlı sıralama: eşitlikte ilk görülen
		return new ArrayList<>(l.subList(0, Math.min(n, l.size())));
	}

	static String artist(@Nullable String a) {
		if (a == null) return "";
		return a.replaceFirst(" - (Topic|Konu)$", "").split(" (ve|&|feat\\.?|ft\\.?) |, ")[0].trim();
	}

	/** Videoları eler ve sıralar: kısa video yok, tekrar yok, bir kanaldan en çok {@code perChannel}. */
	public static List<YtMusic.Track> videos(List<List<YtMusic.Found>> lists, Set<String> seen, int perChannel, int max, boolean fresh) {
		List<List<YtMusic.Found>> good = new ArrayList<>();
		for (List<YtMusic.Found> l : lists) {
			if (l == null) continue;
			List<YtMusic.Found> g = new ArrayList<>();
			for (YtMusic.Found f : l) if (worth(f, fresh)) g.add(f);
			g.sort((a, b) -> Double.compare(score(b, fresh), score(a, fresh)));
			good.add(g);
		}
		List<YtMusic.Track> out = new ArrayList<>();
		Set<String> ids = new HashSet<>(seen), names = new HashSet<>();
		Map<String, Integer> channel = new HashMap<>();
		boolean more = true;
		for (int i = 0; more && (out.size() < max); i++) { // sırayla her kaynaktan bir tane: tek kanal sayfayı kaplamasın
			more = false;
			for (List<YtMusic.Found> l : good) {
				if (i >= l.size()) continue;
				more = true;
				YtMusic.Track t = l.get(i).track();
				String ch = String.valueOf(t.artist());
				if (!ids.add(t.id()) || !names.add(plain(t.title()))) continue;
				if (channel.merge(ch, 1, Integer::sum) > perChannel) continue;
				out.add(t);
				if (out.size() >= max) break;
			}
		}
		return out;
	}

	static boolean worth(YtMusic.Found f, boolean fresh) {
		if (f.shorts() || (f.track().title() == null)) return false;
		if (!f.live() && (f.track().durationSec() < 75)) return false;
		if ((f.views() >= 0) && (f.views() < 2000) && !(fresh && (f.days() >= 0) && (f.days() < 2))) return false;
		if (fresh && (f.days() > 10)) return false; // haber ve maç özeti eskimesin
		String n = f.track().title();
		if (n.toLowerCase(Locale.ROOT).contains("#shorts")) return false;
		int up = 0, let = 0;
		for (int i = 0; i < n.length(); i++) {
			if (!Character.isLetter(n.charAt(i))) continue;
			let++;
			if (Character.isUpperCase(n.charAt(i))) up++;
		}
		return !((let > 24) && (up == let) && n.contains("!!")); // baştan sona büyük harf ve ünlem: tıklama tuzağı
	}

	static double score(YtMusic.Found f, boolean fresh) {
		double s = Math.log10(Math.max(1000, f.views()));
		int d = (f.days() < 0) ? 400 : f.days();
		if (fresh) return s - d * .8;
		if (d <= 14) s += 1.2;
		else if (d <= 60) s += .7;
		else if (d <= 365) s += .25;
		long t = f.track().durationSec();
		if ((t >= 240) && (t <= 3600)) s += .4;
		return s;
	}

	/** Şarkı listelerini sırayla karıştırır; aynı şarkının kopyaları (canlı, remix) tekrar etmez. */
	public static List<YtMusic.Track> songs(List<List<YtMusic.Track>> lists, Set<String> seen, int perList, int max) {
		List<YtMusic.Track> out = new ArrayList<>();
		Set<String> ids = new HashSet<>(seen), names = new HashSet<>();
		int[] took = new int[lists.size()];
		boolean more = true;
		for (int i = 0; more && (out.size() < max); i++) {
			more = false;
			for (int k = 0; k < lists.size(); k++) {
				List<YtMusic.Track> l = lists.get(k);
				if ((l == null) || (i >= l.size()) || (took[k] >= perList)) continue;
				more = true;
				YtMusic.Track t = l.get(i);
				if ((t.durationSec() > 0) && ((t.durationSec() < 60) || (t.durationSec() > 1200))) continue;
				if (ids.contains(t.id()) || !names.add(plain(t.title()) + '|' + artist(t.artist()).toLowerCase(Locale.ROOT))) continue;
				ids.add(t.id());
				out.add(t);
				took[k]++;
				if (out.size() >= max) break;
			}
		}
		return out;
	}

	/** Başlığın karşılaştırılacak hâli: parantez içi, noktalama ve büyük harf yok. */
	@NonNull
	static String plain(String s) {
		String p = s.toLowerCase(new Locale("tr")).replaceAll("[(\\[][^)\\]]*[)\\]]", " ").replaceAll("[^\\p{L}\\p{N}]+", " ").trim();
		return p.isEmpty() ? s : p;
	}

	private static final Pattern AGO = Pattern.compile("(\\d+)\\s*(saniye|dakika|saat|gün|hafta|ay|yıl|second|minute|hour|day|week|month|year)");

	/** "3 hafta önce" -> 21; bilinmiyorsa -1. */
	static int days(@Nullable String ago) {
		if (ago == null) return -1;
		Matcher m = AGO.matcher(ago.toLowerCase(new Locale("tr")));
		if (!m.find()) return -1;
		int n = Integer.parseInt(m.group(1));
		return switch (m.group(2)) {
			case "gün", "day" -> n;
			case "hafta", "week" -> n * 7;
			case "ay", "month" -> n * 30;
			case "yıl", "year" -> n * 365;
			default -> 0;
		};
	}

	/** "1,2 Mn izlenme · 3 gün önce" */
	public static String facts(YtMusic.Found f) {
		StringBuilder b = new StringBuilder();
		if (f.live()) b.append("Canlı");
		else if (f.views() >= 1000) b.append(count(f.views())).append(" izlenme");
		if (f.days() >= 0 && !f.live()) {
			if (b.length() > 0) b.append(" · ");
			int d = f.days();
			b.append((d == 0) ? "bugün" : (d < 7) ? (d + " gün önce") : (d < 30) ? (d / 7 + " hafta önce") : (d < 365) ? (d / 30 + " ay önce") : (d / 365 + " yıl önce"));
		}
		return b.toString();
	}

	static String count(long n) {
		Locale tr = new Locale("tr");
		if (n >= 1_000_000) return String.format(tr, (n < 10_000_000) ? "%.1f Mn" : "%.0f Mn", n / 1e6).replace(",0", "");
		return (n / 1000) + " B";
	}
}
