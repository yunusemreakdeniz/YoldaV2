package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import me.aap.fermata.ui.fragment.YoldaIntents.Intent;
import me.aap.fermata.ui.fragment.YoldaIntents.Kind;

/** Hey Yolda: söylenen cümle → niyet. Arabada söylenebilecek gerçek cümlelerle. */
public class YoldaIntentsTest {

	/** Noktasız web adresi (ör. "justintv") açılmayan sayfa yerine Google'da aranır; gerçek adreslere dokunulmaz. */
	@Test
	public void noktasizAdresAranir() {
		assertEquals("https://www.google.com/search?q=justintv", HomeFragment.webOrSearch("https://justintv/"));
		assertEquals("https://www.google.com/search?q=justintv", HomeFragment.webOrSearch("https://justintv"));
		for (String u : new String[]{"https://sozcu.com.tr", "https://sozcu.com.tr/x", "http://localhost/", "http://localhost:8080", "https://a/b"})
			assertEquals(u, HomeFragment.webOrSearch(u));
	}

	private static Intent p(String s) {
		return YoldaIntents.parse(s);
	}

	private static void kind(Kind k, String s) {
		Intent i = p(s);
		assertTrue("“" + s + "” → " + i, (i != null) && (i.kind() == k));
	}

	private static void kind(Kind k, String arg, String s) {
		Intent i = p(s);
		assertTrue("“" + s + "” → " + i, (i != null) && (i.kind() == k));
		assertEquals("“" + s + "”", arg, i.arg());
	}

	private static void num(Kind k, int n, String s) {
		Intent i = p(s);
		assertTrue("“" + s + "” → " + i, (i != null) && (i.kind() == k));
		assertEquals("“" + s + "”", n, i.num());
	}

	// ---- temizlik ----

	@Test
	public void clean_uyandirmaVeNezaket() {
		assertEquals("trt haber aç", YoldaIntents.clean("Hey Yolda, TRT Haber aç lütfen."));
		assertEquals("trt haber aç", YoldaIntents.clean("yolda trt haber açar mısın"));
		assertEquals("tarkan çal", YoldaIntents.clean("Lütfen Tarkan çalar mısın?"));
		assertEquals("bir daha", YoldaIntents.clean("bir daha"));
		assertEquals("", YoldaIntents.clean(null));
	}

	// ---- oynatma ----

	@Test
	public void oynatma() {
		kind(Kind.PAUSE, "duraklat");
		kind(Kind.PAUSE, "Hey Yolda dur");
		kind(Kind.PLAY, "devam et");
		kind(Kind.NEXT, "sonraki şarkı");
		kind(Kind.NEXT, "atla");
		kind(Kind.NEXT, "başka kanal");
		kind(Kind.PREV, "önceki kanal");
		kind(Kind.STOP, "radyoyu kapat");
		kind(Kind.STOP, "kapat");
		kind(Kind.STOP, "oynatıcıyı kapat");
		kind(Kind.RESUME, "kaldığım yerden devam et");
		kind(Kind.REPEAT, "bir daha");
		kind(Kind.HELP, "ne yapabilirsin");
	}

	/** Müzik döngüsü; yalın "tekrarla" eskisi gibi son komutu yineler. */
	@Test
	public void muzikDongusu() {
		for (String s : new String[]{"bu şarkıyı tekrarla", "şarkıyı tekrarla", "bu şarkıyı döngüye al", "çalan şarkıyı sürekli çal", "bunu döngüye al", "Merhaba Yolda bu şarkıyı tekrar tekrar çal"})
			kind(Kind.LOOP, "one", s);
		for (String s : new String[]{"listeyi tekrarla", "müziği döngüye al", "döngüye al", "listeyi döngüye al", "döngüyü aç", "şarkıları tekrarla"})
			kind(Kind.LOOP, "all", s);
		for (String s : new String[]{"döngüyü kapat", "döngüden çık", "şarkıyı tekrarlama", "tekrarı kapat"}) kind(Kind.LOOP, "off", s);
		for (String s : new String[]{"karıştır", "listeyi karıştır", "karışık çal"}) kind(Kind.SHUFFLE, s);
		kind(Kind.REPEAT, "tekrarla");
		kind(Kind.REPEAT, "tekrar et");
		kind(Kind.SONG_DOWNLOAD, "bu şarkıyı indir");
	}

	// ---- ses ----

	@Test
	public void ses() {
		kind(Kind.VOL_UP, "sesi aç");
		kind(Kind.VOL_UP, "sesi biraz aç");
		kind(Kind.VOL_UP, "sesi yükselt");
		kind(Kind.VOL_DOWN, "sesi kıs");
		kind(Kind.VOL_DOWN, "sesi biraz azalt");
		kind(Kind.MUTE, "sustur");
		kind(Kind.MUTE, "sessize al");
		num(Kind.VOL_SET, 50, "sesi yüzde elli yap");
		num(Kind.VOL_SET, 30, "ses yüzde 30");
		num(Kind.VOL_SET, 100, "sesi sonuna kadar aç");
		num(Kind.VOL_SET, 50, "sesi yarıya indir");
		num(Kind.VOL_SET, 75, "ses seviyesini yetmiş beş yap".replace("yetmiş beş", "75"));
		num(Kind.VOL_SET, 35, "sesi yüzde otuz beş yap");
		num(Kind.VOL_SET, 100, "ses on beş"); // telefon ölçeği 0-15
	}

	// ---- uyku zamanlayıcısı ----

	@Test
	public void uyku() {
		num(Kind.SLEEP, 30, "otuz dakika sonra kapat");
		num(Kind.SLEEP, 30, "yarım saat sonra kapat");
		num(Kind.SLEEP, 60, "bir saat sonra kapat");
		num(Kind.SLEEP, 120, "2 saat sonra kapat");
		num(Kind.SLEEP, 45, "kırk beş dakika sonra dursun");
		num(Kind.SLEEP, 20, "uyku zamanlayıcısı 20 dakika");
		num(Kind.SLEEP, 30, "uyku zamanlayıcısını kur");
		kind(Kind.SLEEP_CANCEL, "zamanlayıcıyı iptal et");
		assertEquals(15, YoldaIntents.minutes("çeyrek saat"));
		assertEquals(-1, YoldaIntents.minutes("biraz"));
	}

	// ---- bilgi ----

	@Test
	public void bilgi() {
		kind(Kind.TIME, "saat kaç");
		kind(Kind.WEATHER, "hava nasıl");
		kind(Kind.WEATHER, "bugün hava nasıl olacak");
		kind(Kind.WEATHER, "dışarısı kaç derece");
		kind(Kind.WHAT_PLAYING, "ne çalıyor");
		kind(Kind.WHAT_PLAYING, "bu hangi şarkı");
	}

	// ---- favoriler, tema, yanıt ----

	@Test
	public void favoriTemaYanit() {
		kind(Kind.SONG_DOWNLOAD, "bu şarkıyı indir");
		kind(Kind.SONG_DOWNLOAD, "şarkıyı indir");
		kind(Kind.PLAY_DOWNLOADS, "indirilenleri çal");
		kind(Kind.PLAY_DOWNLOADS, "indirilen şarkıları aç");
		kind(Kind.PLAY_DOWNLOADS, "indirdiğim şarkıları çal");
		kind(Kind.PLAY_DOWNLOADS, "internetsiz müzik çal");
		kind(Kind.FAV_ADD, "favorilere ekle");
		kind(Kind.FAV_ADD, "bu kanalı favorilere ekle");
		kind(Kind.FAV_OPEN, "kral pop", "favorilerimden kral pop'u aç");
		kind(Kind.FAV_OPEN, "trt haber", "favorilerden trt haberi aç");
		kind(Kind.THEME_NEXT, "temayı değiştir");
		kind(Kind.THEME_AUTO, "otomatik tema");
		kind(Kind.SPEAK_OFF, "sesli yanıtı kapat");
		kind(Kind.SPEAK_ON, "sesli yanıtı aç");
		kind(Kind.SPEAK_FAST, "daha hızlı konuş");
		kind(Kind.SPEAK_FAST, "çok yavaş konuşuyorsun");
		kind(Kind.SPEAK_SLOW, "biraz yavaş konuş");
		kind(Kind.SPEAK_NORMAL, "normal hızda konuş");
	}

	// ---- navigasyon ----

	@Test
	public void navigasyon() {
		kind(Kind.NAV_HOME, "eve git");
		kind(Kind.NAV_HOME, "beni evime götür");
		kind(Kind.NAV_WORK, "işe git");
		kind(Kind.NAV_TO, "taksim", "Taksim'e git");
		kind(Kind.NAV_TO, "ankara", "Ankara'ya yol tarifi");
		kind(Kind.NAV_TO, "kadıköy", "kadıköy'e navigasyon başlat");
		kind(Kind.NAV_STOP, "migros", "Migros'a uğra");
		kind(Kind.NAV_RESUME, null, "yola devam et");
		kind(Kind.NAV_SHARE, null, "varışımı paylaş");
		kind(Kind.NAV_SHARE, null, "varış saatimi gönder");
		kind(Kind.NAV_SHARE, null, "ne zaman varacağımı yaz");
		kind(Kind.NAV_RESUME, null, "yarım kalan yolculuğa devam et");
		kind(Kind.NAV_STOP, "migros", "önce Migros'a uğrayalım");
		kind(Kind.NAV_STOP, "ev", "eve uğra");
		kind(Kind.NAV_STOP, "kadıköy rıhtım", "yolda Kadıköy Rıhtım'a uğrayalım");
		kind(Kind.NAV_STOP, "", "durak ekle");
		kind(Kind.NAV_SORT, null, "durakları sırala");
		kind(Kind.NAV_SORT, null, "durakları en kısa sıraya diz");
		kind(Kind.NAV_SORT, null, "durakların sırasını düzelt");
		kind(Kind.NAV_STOP, "sabiha gökçen", "durak ekle Sabiha Gökçen");
		kind(Kind.NAV_NEARBY, "benzin istasyonu", "en yakın benzinlik");
		kind(Kind.NAV_NEARBY, "benzin istasyonu", "en yakın benzinliğe git");
		kind(Kind.NAV_NEARBY, "eczane", "en yakın eczaneye götür");
		kind(Kind.NAV_NEARBY, "benzin istasyonu", "yol üstünde benzinlik");
		kind(Kind.NAV_NEARBY, "benzin istasyonu", "yolumun üstünde bir benzinlik bul");
		kind(Kind.NAV_NEARBY, "kafe", "yol üstündeki kafe");
		kind(Kind.NAV_NEARBY, "elektrikli araç şarj istasyonu", "önümdeki şarj istasyonu");
		kind(Kind.NAV_NEARBY, "hastane", "en yakın hastane nerede");
		kind(Kind.NAV_NEARBY, "market", "yakındaki marketi göster");
		kind(Kind.NAV_NEARBY, "nöbetçi eczane", "en yakın nöbetçi eczane");
		kind(Kind.NAV_NEARBY, "otopark", "en yakın otoparka git");
		// Uygulama adı hedef değil
		kind(Kind.OPEN_APP, "youtube", "YouTube'a git");
	}

	// ---- ekranlar ----

	@Test
	public void ekranlar() {
		kind(Kind.OPEN_APP, "music", "müzik aç");
		kind(Kind.OPEN_APP, "youtube", "youtube aç");
		kind(Kind.OPEN_APP, "pharmacy", "nöbetçi eczaneler");
		kind(Kind.OPEN_APP, "nav", "haritayı aç");
		kind(Kind.OPEN_APP, "channels", "radyolar");
		kind(Kind.OPEN_APP, "web", "tarayıcıyı aç".replace("tarayıcıyı", "tarayıcı"));
		kind(Kind.OPEN_APP, "favs", "favorilerim");
		kind(Kind.HOME, "ana sayfaya dön");
		kind(Kind.HOME, "ana ekran");
		kind(Kind.BACK, "geri dön");
	}

	// ---- içerik ----

	@Test
	public void icerik() {
		kind(Kind.YT_SEARCH, "trt haber", "YouTube'da TRT Haber aç");
		kind(Kind.YT_SEARCH, "kedi videoları", "youtubeda kedi videoları ara");
		kind(Kind.YT_SEARCH, "galatasaray", "galatasaray videosunu aç");
		kind(Kind.SONG, "tarkan", "Tarkan çal");
		kind(Kind.SONG, "sezen aksu", "Sezen Aksu şarkılarını dinle");
		kind(Kind.SONG, "Türkçe pop", "müzik çal");
		kind(Kind.RADIO_SEARCH, "kral fm", "Kral FM aç");
		kind(Kind.RADIO_SEARCH, "joy türk", "Joy Türk radyosunu çal");
		kind(Kind.CHANNEL, "trt haber", "TRT Haber'i aç");
		kind(Kind.CHANNEL, "trt haber", "hey yolda trt haber açar mısın");
		kind(Kind.CHANNEL, "show tv", "show tv izle");
		kind(Kind.CHANNEL, "a spor", "A Spor");
		assertNull(p(""));
		assertNull(p("a"));
	}

	// ---- kanal adı eşleşmesi ----

	@Test
	public void kanalPuanlari() {
		assertEquals(100, YoldaIntents.channelScore("TRT Haber", "trt haber"));
		assertEquals(100, YoldaIntents.channelScore("Show TV", "şov tivi"));
		assertEquals(100, YoldaIntents.channelScore("ATV", "a tv"));
		assertEquals(100, YoldaIntents.channelScore("Kanal D", "kanal di"));
		assertEquals(100, YoldaIntents.channelScore("CNN Türk", "cnn turk"));
		assertTrue(YoldaIntents.channelScore("TRT Haber", "trt haber canlı") >= 70);
		assertTrue(YoldaIntents.channelScore("TRT Haber HD", "trt haber") >= 80);
		assertTrue("küçük telaffuz farkı", YoldaIntents.channelScore("Habertürk", "haber türkk") >= 50);
		assertEquals(0, YoldaIntents.channelScore("TRT 1", "kral pop"));
		assertEquals(0, YoldaIntents.channelScore("TV8", "tv"));
	}

	@Test
	public void radar() {
		kind(Kind.RADAR_OFF, "radarları kapat");
		kind(Kind.RADAR_OFF, "radar uyarılarını kapat");
		kind(Kind.RADAR_ON, "radarları aç");
		kind(Kind.RADAR_ON, "radar uyarısını aç");
		kind(Kind.RADAR_INFO, "önde radar var mı");
		kind(Kind.RADAR_INFO, "hız sınırı kaç");
		kind(Kind.RADAR_INFO, "ileride hız sınırı kaç");
		kind(Kind.RADAR_INFO, "hız sınırı nerede düşüyor");
		kind(Kind.RADAR_INFO, "en yakın radar nerede");
		kind(Kind.RADAR_ADD, "burada radar var");
		kind(Kind.RADAR_ADD, "buraya radar ekle");
		kind(Kind.OPEN_APP, "radar", "radar ekranı");
	}

	@Test
	public void yoldaykenSorular() {
		for (String s : new String[]{"ne kadar kaldı", "ne kadar yolum kaldı", "daha ne kadar var", "kaç kilometre kaldı", "kaç dakika kaldı", "yolun bitmesine ne kadar kaldı",
				"hedefe ne kadar kaldı", "daha çok var mı", "kaçta varırım", "ne zaman varırız", "varış saati kaç", "geldik mi"}) kind(Kind.NAV_ASK, "eta", s);
		for (String s : new String[]{"sonraki dönüş ne", "sıradaki dönüş nerede", "şimdi nereye dönüyorum", "ne tarafa döneceğim", "sonraki çıkış", "tarifi tekrarla"}) kind(Kind.NAV_ASK, "next", s);
		for (String s : new String[]{"önümde trafik var mı", "yolda trafik var mı", "yolda trafik nasıl", "ileride kaza var mı", "yolun trafiği nasıl", "trafik var mı"}) kind(Kind.NAV_ASK, "traffic", s);
		for (String s : new String[]{"yolda kaç radar var", "kaç radar kaldı", "önümde kaç radar var", "yolumda daha kaç tane radar var", "sonraki radar nerede", "sıradaki radar ne kadar uzakta"}) kind(Kind.NAV_ASK, "cams", s);
		assertTrue(YoldaIntents.parse("yolda radar var mı").kind() == Kind.RADAR_INFO);
		for (String s : new String[]{"ortalamam kaç", "ortalama hızım kaç", "ortalama hızım ne", "koridorun bitmesine ne kadar kaldı"}) kind(Kind.NAV_ASK, "avg", s);
		kind(Kind.TRAFFIC, "home", "eve ne kadar kaldı"); // komşu komutlar yerinde
		kind(Kind.TRAFFIC, "work", "işe ne zaman varırım");
		kind(Kind.NAV_SHARE, null, "ne zaman varacağımı yaz");
		kind(Kind.RADAR_INFO, "önde radar var mı");
		kind(Kind.TRIP_INFO, "kaç kilometre yaptım");
		assertTrue(YoldaIntents.parse("internetim ne kadar kaldı").kind() != Kind.NAV_ASK);
	}

	@Test
	public void yoldaykenKomutlar() {
		for (String s : new String[]{"yola geç", "bu yola geç", "yeni yola geçelim", "hızlı yola geç"}) kind(Kind.NAV_DO, "accept", s);
		for (String s : new String[]{"bu yolda kal", "bu yolda devam et", "yolu değiştirme"}) kind(Kind.NAV_DO, "refuse", s);
		for (String s : new String[]{"başka yol var mı", "alternatif rota göster", "daha hızlı bir yol bul", "yolu değiştir", "başka yol"}) kind(Kind.NAV_DO, "others", s);
		for (String s : new String[]{"navigasyonu kapat", "yol tarifini bitir", "rotayı iptal et"}) kind(Kind.NAV_DO, "stop", s);
		for (String s : new String[]{"navigasyonu sustur", "navigasyonun sesini kapat", "tarifin sesini kıs"}) kind(Kind.NAV_DO, "mute", s);
		for (String s : new String[]{"navigasyonun sesini aç", "navigasyonu seslendir"}) kind(Kind.NAV_DO, "unmute", s);
		for (String s : new String[]{"sonraki durak ne", "sıradaki durak neresi", "kaç durak kaldı", "kaç durağım var", "durağa ne kadar kaldı", "başka durak var mı", "duraklarım neler"}) kind(Kind.NAV_ASK, "stop", s);
		for (String s : new String[]{"durağı atla", "sıradaki durağı geç", "durağı iptal et", "bu durağa uğramayalım", "sonraki durağı kaldır"}) kind(Kind.NAV_DO, "skip", s);
		for (String s : new String[]{"yolun tamamını göster", "kalan yolu göster", "bütün yolu göster", "rotanın tamamını göster"}) kind(Kind.NAV_DO, "all", s);
		for (String s : new String[]{"haritayı yakınlaştır", "haritayı biraz daha yakınlaştır", "haritayı büyüt"}) kind(Kind.NAV_DO, "in", s);
		for (String s : new String[]{"haritayı uzaklaştır", "haritayı küçült"}) kind(Kind.NAV_DO, "out", s);
		for (String s : new String[]{"haritayı ortala", "haritada beni göster", "arabama dön"}) kind(Kind.NAV_DO, "me", s);
		kind(Kind.NAV_STOP, "", "durak ekle");
		kind(Kind.NAV_SORT, null, "durakları sırala");
		kind(Kind.OPEN_APP, "nav", "haritayı aç");
		kind(Kind.OPEN_APP, "nav", "navigasyonu aç"); // komşu komutlar yerinde
		kind(Kind.NAV_RESUME, null, "yola devam et");
		kind(Kind.TRIP, "stop", "yolculuğu bitir");
		// kısa yanıt yalnız ekranda soru dururken
		assertEquals("accept", YoldaIntents.drive("evet", true).arg());
		assertEquals("accept", YoldaIntents.drive("Geç", true).arg());
		assertEquals("refuse", YoldaIntents.drive("hayır", true).arg());
		assertEquals("refuse", YoldaIntents.drive("kal", true).arg());
		for (String s : new String[]{"evet", "geç", "kal", "hayır", "sesi kıs", "eve git", "TRT Haber aç"}) assertEquals(s, null, YoldaIntents.drive(s, false));
		assertEquals(null, YoldaIntents.drive("sesi kıs", true));
		assertEquals("eta", YoldaIntents.drive("ne kadar kaldı", false).arg());
		assertEquals("Başka yol buldum, 7 dakika daha kısa, ücretli. Geçmek için yola geç de.", YoldaGuide.offered(420, true));
		assertEquals("Başka yol buldum, 3 dakika daha uzun. Geçmek için yola geç de.", YoldaGuide.offered(-180, false));
		assertEquals("Başka yol buldum, süresi aynı. Geçmek için yola geç de.", YoldaGuide.offered(10, false));
	}

	@Test
	public void parkVeYolculuk() {
		kind(Kind.PARK_WHERE, "arabam nerede");
		kind(Kind.PARK_WHERE, "aracımı nereye park ettim");
		kind(Kind.PARK_WHERE, "arabama götür");
		kind(Kind.PARK_SET, "buraya park ettim");
		kind(Kind.TRIP_INFO, "yolculuk özeti");
		kind(Kind.TRIP_INFO, "kaç kilometre yaptım");
	}

	@Test
	public void sayilar() {
		assertEquals(35, YoldaIntents.number("otuz beş"));
		assertEquals(90, YoldaIntents.number("doksan"));
		assertEquals(7, YoldaIntents.number("7"));
		assertEquals(-1, YoldaIntents.number("hiç"));
	}
}
