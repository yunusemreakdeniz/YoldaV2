package me.aap.fermata.ui.fragment;

import java.util.List;

/** Yenilikler sayfasının sürüm notları: yeniden eskiye, kısa ve teknik olmayan cümlelerle. Her yayında başa yeni kayıt eklenir. */
final class YoldaNews {
	record Note(int build, String date, List<String> items) {
	}

	static final List<Note> ALL = List.of(
			new Note(448, "28 Aralık", List.of("Oynatıcıdaki ince dalgalar sessiz bölümde de ayrı ayrı görünür; kapak sağa ve alta doğru daha yumuşak erir",
					"Yola çıkmadan önce haritadaki her yolun üstünde süresi yazar, ücretli olanda ₺ var; üstüne dokununca o yol seçilir",
					"Alçak araç ekranında radar ve yol çalışması kaydırmadan görünür")),
			new Note(447, "28 Aralık", List.of("Arka plan daha sakin: manzaranın önündeki perde koyulaştı. Koyuluğunu Ayarlar → Görünüm → Perde koyuluğu'ndan seç: Yok, Hafif, Dengeli, Koyu, Daha koyu",
					"Araç ekranında sol ve sağ sütun biraz dar, ortadaki şarkıya daha çok yer var",
					"Tek Cam oynatıcısı yenilendi: kapak kutusuz, sağa doğru manzarada erir; çalınan kısım ince bir dalga demeti, altında geçen ve toplam süre",
					"Tek Cam'da üst satır sadeleşti: solda saat ve derece, sağda Görünüm ve üç nokta. Üç noktaya basınca Düzenle, Tema, Perde ve Ayarlar sağdaki camda açılır",
					"Alt şeritte Kişiler, Müzik ve TV var; Favoriler kartı ve sesli komut duruyor",
					"Video ışığı yalnız tam ekranda yanar, artık YouTube'da da",
					"YouTube videosu ana sayfadaki küçük ekrana geçince durmuyor; orada sayfanın başlığı değil yalnız video görünüyor",
					"Araç ekranında arkadaki müzik dalgaları ince ve derli toplu; çizgiler telefonun ekranına göre kalın çiziliyordu",
					"YouTube'dan ana sayfaya dönünce alttaki şeridin arkasında köşeli levha kalmıyor",
					"Yol tarifi sürerken araç ya da uygulama kapanırsa yolculuk unutulmaz: Navigasyon'da \"Yarım kaldı\" kartına dokun ya da \"yola devam et\" de, kalan duraklarıyla yeniden hesaplanır")),
			new Note(446, "28 Aralık", List.of("YouTube'da ana sayfadaki küçük ekrandan dönünce sayfa dokunmaya yanıt veriyor; tam ekran, geri ve kapat düğmeleri yerinde",
					"Görüşme ve numara çevirme ekranı uygulamanın manzarasının üstünde tek cam: arkasındaki mavi levha kalktı, saat ve Merhaba Yolda ile aynı çizgilerde",
					"Küçültülen görüşme şeridi saat camıyla aynı boyda ve aynı camdan; bekleme saatinin üstüne binmiyor",
					"Sürerken varış saatinin altında kalan yolun trafiği ince şerit olarak görünür: nerede sıkışık, durakların nerede",
					"Haritada birbirine çok yakın benzinlik ve yerler üst üste binmiyor: yakındaki damla, ötekiler nokta")),
			new Note(445, "28 Aralık", List.of("Harita tam ekrandayken hızın ve yolun hız sınırı haritanın üstünde görünür; dikey telefonda da öyle",
					"Durak olarak istediğin yeri ekle: adını ya da adresini yaz, haritada dokun ya da basılı tut, Ev, İş ve son gidilenlerden seç",
					"Beş durağa kadar eklenir, sırası değişir; yeni durak yolu en az uzatan yere girer. Sesle de olur: \"Migros'a uğra\"",
					"Trafik 3 dakikada bir, önünde yoğunluk varken 2 dakikada bir yenilenir; varış saati öndeki yoğunluğu kendi yerinde sayar",
					"Yol tarifi sürerken çevredeki yolların trafiği de haritada görünür (TomTom anahtarıyla)",
					"Ağır tıkanıklık ve kapalı yol haritada koyu kırmızı; önün kapalıysa başka yol önerilir")),
			new Note(444, "28 Aralık", List.of("Haritayı yakınlaştırınca yol çizgisi kaybolmuyor; sürerken elle kaydırınca aracın uzağındaki yol da görünüyor",
					"Sürerken alttaki varış saatine dokun: kalan yolun tamamı görünür, birazdan harita araca döner",
					"Sürerken hız levhası ve radar işareti dönüş kartının camından yazının arkasında görünmüyor",
					"Yola çıkmadan önce yoldaki çalışma ve kapalı yol kaç km sonra, ne kadar geciktiriyor diye yazar")),
			new Note(443, "28 Aralık", List.of("Sürerken öndeki yoğunluk, kaç dakika geciktirdiği ve nedeni (yol çalışması, kapalı yol) dönüş kartının altında yazar, bir kez de söylenir",
					"Otoparkta yol tarifi başlarken eski konum yüzünden yol yeniden yeniden hesaplanmıyor")),
			new Note(442, "28 Aralık", List.of("Sol sütun her görünümde tek cam: hız, sınır ve kısayollar bir arada, iç sayfalarda da aynı",
					"Küçük yatay telefonda Canlı yayın, Müzik ve YouTube araması üst satırdan açılır: kutu İzle düğmesinin üstüne binmiyor")),
			new Note(441, "28 Aralık", List.of("Haritada bir yere dokununca türü, adresi, açık mı kapalı mı olduğu ve telefonu gelir; basılı tuttuğun noktanın sokağı yazar",
					"Çevrenin haritasını telefona indir (Navigasyon seçenekleri): 10, 25 ya da 50 km; internet çekmeyen yerde de açılır",
					"Konum kesin değilken haritada noktanın çevresinde yanılma payı dairesi görünür",
					"Bekleyen şarkıda oynat'a basınca \"Şarkı açılıyor\" yazar",
					"Video ya da müzik açıkken Merhaba Yolda'nın tuttuğu bellek çok daha erken boşaltılıyor")),
			new Note(440, "28 Aralık", List.of("Uyarılar Liquid camda: renk kutuyu boyamıyor, ışıkta, kenarda ve ilerleme çizgisinde; kısa bildirimler de aynı camdan",
					"Manzaranın önünde kendi renginde saydam perde: arka plan sakin, yazılar önde. Gücünü Tema ekranından seç: Yok, Hafif, Dengeli",
					"Saat, imza, tarih ve hava sağ üstteki düğmelerle aynı boyda bir camda",
					"Otoparktan ya da site içinden çıkarken yol yeniden yeniden hesaplanmıyor: haritada araçtan yola noktalı çizgi ve kalan uzaklık görünür",
					"Yoldan sapınca araç haritada sıçramadan akar", "Uygulamaya dönünce bekleme saati hemen açılmıyor")),
			new Note(439, "28 Aralık", List.of("Ev, İş ve park ettiğin araç haritada simgeyle durur, dokununca yol tarifi açılır",
					"Sürerken harita bakışını seç: eğik, düz ya da kuzey yukarı (Navigasyon seçenekleri)")),
			new Note(438, "28 Aralık", List.of("Harita elle daha rahat: hızlı kaydırınca akar, iki parmakla döner ve eğilir, iki kez dokunup sürükleyince tek parmakla yakınlaşır, iki parmakla dokununca uzaklaşır",
					"Harita dönükken pusula çıkar, dokununca kuzey yukarı gelir; yakınlaştırırken ölçek görünür",
					"Telefonun ana ekranındaki simge, arka planda müzik ya da Merhaba Yolda açıkken de temanın rengine geçer; Ayarlar → Görünüm'den seçtiğin renk hemen uygulanır",
					"Deprem ve şarj kartlarında harita yazıları düğmelerin arkasından görünmüyor")),
			new Note(437, "28 Aralık", List.of("Küçük araç ekranında ana kartların açıklaması düğmeleri kartın dışına itmiyor",
					"Hazır mesaj, Tarayıcı ve Ses ayarı kartlarında son satırın altı kesilmiyor",
					"Şarkı durunca oynatıcının üstünde ÇALIYOR yazmıyor")),
			new Note(436, "28 Aralık", List.of("Ayarlardaki seçimler ayrı pencere yerine sayfanın içinde açılır; Telefondaki simge renklerini logolarıyla gösterir",
					"TomTom ve Gemini anahtarı, Xtream ve karşılama adı kendi sayfasında girilir: kopyaladığın anahtarı Yapıştır'a dokunup kaydet",
					"Tanı günlüğü kendi sayfasında",
					"Bellek: araca bağlanınca ya da ekran dönünce kapanan ekran, internetten öneri beklerken bellekte kalmıyor",
					"Radar sayfasında GPS durumu tek yerde ve canlı")),
			new Note(435, "28 Aralık", List.of("Yakındaki ve yol üstündeki yerlerin açık mı kapalı mı olduğu, kaçta kapandığı yazar; sen vardığında kapalıysa önceden görürsün",
					"Seçtiğin yerin telefonu varsa tek dokunuşla ara", "Harita yakınlaşınca tek yönlü sokakların yönü oklarla görünür",
					"Ekolayzer temanın renginde; arama düğmelerinde ahize, hazır mesajlarda sohbet simgesi",
					"Kaldığın yerden kartı alçak ekranda taşmıyor, ana sayfa bir kez daha kurulmuyor")),
			new Note(434, "28 Aralık", List.of("Yol üstünde ara: sürerken ya da yola çıkmadan önündeki benzin, şarj, yemek ve kafeleri sırayla gör, birine dokununca durak eklenir",
					"Tarif sürerken \"yol üstünde benzinlik\" ya da \"en yakın kafe\" de: yalnız önündeki yolda aranır",
					"Durağın yolu kaç dakika uzattığı eklemeden önce yazar; duraktan sonra tarif hedefe kendiliğinden sürer")),
			new Note(433, "28 Aralık", List.of("Simgeler Google'ın yuvarlak simge setine geçti: dolgun, araçta uzaktan daha kolay seçilir")),
			new Note(432, "28 Aralık", List.of("Telefonun ana ekranındaki Yolda simgesi temanın renginde; istersen Ayarlar → Görünüm'den rengini kendin seç")),
			new Note(431, "28 Aralık", List.of("Bütün simgeler yenilendi; menüde seçili olanın içi dolar",
					"Telefon dönünce ve tema değişince eski görseller hemen silinir, uygulama daha az bellek tutar")),
			new Note(430, "28 Aralık", List.of("Yol tarifinde binalar yükselirken uygulamanın kapanması düzeldi",
					"TomTom anahtarının geçerli olup olmadığı, hangi hizmetin çalıştığı ve istek sınırı Ayarlar → Hesaplar'da yazar",
					"Trafik anlık yoğunlukta bir saat değil, birkaç saniye bekler", "Merhaba Yolda uzun süre dinlerken bellek şişmez",
					"Dikey telefonda çıkış numarası kesilmez")),
			new Note(429, "27 Aralık", List.of("Harita baştan yazıldı: yollar keskin, yazılar harita dönse de düz",
					"Sürerken binalar üç boyutlu yükselir", "Kavşakta hangi şeritten gideceğin, çıkış numarası ve levhadaki yön görünür",
					"Haritadaki kafeye, hastaneye, durağa dokununca yolu çizilir", "Yolun haritası önceden iner, tünelde ve çekmeyen yerde kaybolmaz",
					"İstersen gündüz açık renkli harita")),
			new Note(428, "27 Aralık", List.of("Yol tarifinde üç seçenek: ücretli, ücretsiz ve süre farkı yan yana",
					"Ücretli yollar, otoyollar ve feribot kapatılabilir", "Sürerken trafik yoğunlaşırsa daha hızlı yol önerilir",
					"TomTom: anahtarın hangi hizmetlerinin çalıştığı ayrı ayrı yazar",
					"İndirilen güncelleme saklanır, kurulum yarıda kalırsa yeniden inmez",
					"Telefonda olan, araçtaki video penceresini etkilemez")),
			new Note(427, "27 Aralık", List.of("Sürüş güvenliği: istersen Ayarlar → Araç'tan aç, sürerken video ve klavye kapanır",
					"Logo ve açılış ekranı seçtiğin temanın renginde", "Müziğe basınca bazen ses gelmemesi ve tarayıcının açılması düzeldi",
					"Araçta navigasyon ve iç sayfalar artık yarım açılmıyor")),
			new Note(426, "27 Aralık", List.of("Ayarlar yeniden düzenlendi, Hakkında ve Yenilikler geldi",
					"Onarım: eksik olan tek dokunuşla düzelir",
					"Soldaki düğmeler sade simge oldu, hız göstergesi büyüdü", "Tam ekranda Kişiler düzgün görünür",
					"Dalga görünümü yenilendi")),
			new Note(425, "27 Aralık", List.of("Uyarılar sırayla ve hep aynı boyda çıkar",
					"TV açıkken arabanın tuşları kanal değiştirir", "Telefon kumandasından şarkı indirilir")),
			new Note(424, "27 Aralık", List.of("Şarkı takılınca müzik sessiz kalmaz, kaldığı yerden sürer")),
			new Note(423, "27 Aralık", List.of("Tarihin yanında hava durumu", "Üstteki düğmeler alttaki kutuyla aynı genişlikte")),
			new Note(422, "27 Aralık", List.of("Ana ekranda sol, orta ve sağ aynı hizada", "Merhaba Yolda kendi camında")),
			new Note(421, "27 Aralık", List.of("Kaydırırken takılma yapan ışık kaldırıldı")),
			new Note(420, "27 Aralık", List.of("TV, Radyo, Müzik ve YouTube sayfaları arka planla uyumlu",
					"Canlı TV duraklatılınca kapanmaz")),
			new Note(419, "27 Aralık", List.of("Yeni logo ve açılış ekranı", "Sesli yanıt daha akıcı", "Telefon kumandası yenilendi",
					"Şarkıya dokununca kendi oynatıcımız açılır")),
			new Note(418, "27 Aralık", List.of("İç sayfalar cam görünümüne geçti")),
			new Note(417, "27 Aralık", List.of("Hava, spor ve deprem kartlarına canlı çizimler")),
			new Note(416, "27 Aralık", List.of("TV, Radyo, YouTube, Müzik, namaz ve yakıt kartlarına canlı çizimler")));

	private YoldaNews() {
	}

	/** Kurulu sürümün notu listede yoksa (numara yazıdan önce ilerlediyse) başa genel bir not konur; daha yeni notlar gösterilmez. */
	static List<Note> forBuild(int build) {
		if (build <= 0) return ALL; // numarasız derleme
		java.util.ArrayList<Note> l = new java.util.ArrayList<>();
		for (Note n : ALL) if (n.build() <= build) l.add(n);
		if (l.isEmpty() || (l.get(0).build() != build)) l.add(0, new Note(build, "", List.of("Düzeltmeler ve iyileştirmeler")));
		return l;
	}
}
