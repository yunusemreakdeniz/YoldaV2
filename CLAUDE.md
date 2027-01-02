# Yolda: Claude Code çalışma notu

Bu dosya her oturumda kendiliğinden okunur. 1 Ocak 2027'den beri iş bilgisayardan değil, GitHub üzerinden bulut
oturumlarında yürüyor. Ayrıntılar:

- `docs/notlar/`: konu konu kararlar ve nedenleri. **Bir konuya dokunmadan önce ilgili notu oku** (liste aşağıda).
  Notlar tarih sırasıyla büyüdü: çelişen yerde en yeni tarih ve bu dosya geçerlidir.
- `YOLDA.md` ürün, `YOLDA_YAPILACAKLAR.md` istek listesi, `YOLDA_UI_GUNLUGU.md` görünüm geçmişi.
- `araclar/`: test ve yayın betikleri. `/yolda-yayin` ve `/yolda-tasarim` becerileri nasıl kullanılacağını anlatır.

Bulut oturumunun kendi belleği kalıcı değildir: kullanıcı yeni bir karar verirse `docs/notlar/` altındaki ilgili nota
yaz ve işle birlikte gönder.

## Gizlilik (depo HERKESE AÇIK)

- Anahtar, parola, TomTom / Gemini anahtarı ve bunları içeren adresler yazdırılmaz, günlüğe yazılmaz, gönderilmez.
- Kullanıcının plakası, konumu, ev / iş adresi, araç günlükleri, başka projeleri depoya girmez. Örnek plaka `34 YLD 210`.
- Günlükteki gerçek konum dış servis isteklerinde kullanılmaz; deneme için herkesin bildiği bir yer seç.
- İmza anahtarı GitHub gizli ayarlarında (`KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`).
  Değiştirilmez: değişirse telefondaki uygulama güncellenemez. Depo adı ve herkese açık oluşu da aynı nedenle kalır
  (uygulama güncellemeyi bu deponun sürümlerinden alır).

## Kesin kurallar

- **Her yanıt Türkçe**, ara durum notları ve commit mesajları dahil. Uygulama metinleri "sen" diliyle.
- **Force push yok.** Commit ve PR sonuna, oturumun verdiği Claude Code imza satırı.
- "Hata istemiyorum", "stabil çalışsın": ekran görüntüsüyle doğrulamadan "düzeldi" deme. Tahminle araç düzeltmesi
  yapma, günlük satırı iste.
- Doğrudan istenen düzeltme / özellik hemen kodlanır ve APK verilir. Tasarım istenirse önce tasarım gösterilir, onaydan
  sonra kodlanır. Var olan iskelet, tema ve cam bozulmaz, üstüne konur. Mercekli Liquid olduğu gibi kalır.
- icisleri.gov.tr sorgulanmaz; radarkontrol.com kazınmaz; bot korumaları aşılmaz.
- Mola kodu (moris545454) yalnız okunur: çalıştırılmaz, kopyalanmaz; fikir kendi kodumuz ve çizimimizle yapılır.
- Shizuku'ya bağlı kullanıcı özelliği yok (yalnız kurulum ve Android Auto hazırlığı). Kendi kendini kurma `pm install`
  ile **yapılmaz** (`docs/notlar/yolda-aa-install-source.md`).
- Görünür metinde "Fermata" yok (test korur); iç kimlikler (`me.aap.fermata`, sınıf adları) kalır. Paket `com.yolda.auto`.
- Her şey ücretsiz olmalı. Google rota / trafik verisi kendi haritamızda kullanılmaz; trafik TomTom'dan.
- OpenFreeMap: kullanıcının başlattığı her indirme en çok 3.000 kare ve 50 MB, 4 eş zamanlı istek, atıf yazılı.
- `kanallar/yolda.m3u`: kanal silinmez, sırası değişmez (kimlikler sıra numarası); adres yerinde değişir, yeni kanal sona.

### Görünüm

- İç sayfa başlığında geri düğmesi yok. Kartlarda sol şerit yok. Yüzen kabuk yok.
- Ekranı süpüren ışık / parıltı animasyonu yok; akıcılık gösterişten önce gelir. Ana ekranda kapağın renginden ışıma yok.
  Manzaranın yolu akmaz.
- Uyarı ve durum renkleri kutuyu boyamaz (YoldaFrost, YoldaSpeedGlow). Saat camı sağ üst düğme kapsülüyle aynı boy ve çizgide.
- Sol sütun her görünümde tek cam. Navigasyon kutuları sütunun çizgilerinde. Sürüş düğmeleri altta, radar sağ üstte.
  Harita geçişleri tam sayfa.
- Ayarlarda seçim ve yazı girişi sayfa içinde açılır; pencere yalnız onay sorusu için.
- Simgeler Google Material Symbols Rounded, dolgun. Radyoda internet logosu ve beyaz plaka yok.
- Dokunma alanı en az 48 dp; yazı kesilmez, taşmaz. "Yakındaki" listeleri yol uzaklığı yazar (YoldaFar).
- Kartlar ortak şablonda (`spec()` / `buildSpec()`): başlıkta canlı etiket ve ＋/✎, gövde, en çok iki alt düğme.
- Kullanıcının ekran görüntülerinde sol alttaki yarı saydam mavi şerit kendi telefonuna ait, yok say.

### Araç ve ayarlar

- Araç klavyesi sürerken de açılır; "Sürüş güvenliği" ayarı isteğe bağlı ve **varsayılan kapalı**.
- Bütün araba çizimleri "Arabam" ayarına bağlı ve **varsayılan kapalı**. Arabalı yeni kart da buna uyar.
- Oyun: sürücü oynamaz. Kimse oynamıyorsa oyun gerçek arabayı izler (hep sol şerit, karşıdan araç yok, kendiliğinden
  selektör); yolcu telefondan serbestçe oynar. Gerçek hıza göre kazanma / kaybetme yok. Model adı (tonielpro520, CC BY)
  KAYNAKLAR.txt ve lisanslarda kalır. Oyunun `v/` dosyaları toplamı 3.000.000 baytı geçmez (yer kalmadı).

### Kapatılmış konular (yeniden önerme)

Telefon widget'ı · Android Auto bölünmüş harita · Android Auto alt çubuğunu gizleme / "Yolda Tam Ekran" / oyun gibi tanıtıp tam ekran video ("Yolda Sinema") · Shizuku ile
Maps'i kutucukta açma · Phosphor ve ince / iki tonlu simgeler. Tablet çalışması ertelendi, istenmeden başlama.

## Çalışma düzeni

- Çalışma dalı `tasarim`, yayın dalı `main`. main'e her gönderim `v2-NNN` imzalı APK üretir ve tam testi başlatır.
- **Derleme yalnız GitHub Actions'ta** (oturumda Android SDK kurma). minSdk 28, Java 17.
- Kod: `fermata/` (asıl uygulama, `Yolda*` sınıfları), `modules/web` (YouTube vb.), `oyun/` (oyunun kaynağı).
- Adımlar: `/yolda-yayin`. Kısaca `araclar/ci.sh` gönderir ve derler, `araclar/bekle.sh` emülatör sonucunu indirir,
  ekran görüntülerine bakılır, main'e gönderilir, `araclar/surum.sh NNN` doğrular.
- **Bağlantı vermeden önce kısa test geçmeli**: `YoldaCarSimTest#solSutunHepVar YoldaCarSimTest#tekCam`; harita değiştiyse
  `YoldaCarSimTest#navigasyonTasarimi` ve `#navigasyonTasarimi2` de. Kullanıcı "önce sürümü ver" derse verilir, neyin
  denenmediği açıkça yazılır.
- Her sürümde `YoldaNews.java` başına kısa, teknik olmayan not eklenir.
- İş toplu yapılır: bir turda birkaç ilgili madde, tek sürüm, her yeni mantığa test. Boş tur yok: istek yoksa kullanıcının
  bildirdiği türden sorunları kendin tara ve düzelt. Her turda haritaya da bir geliştirme.
- Kullanıcıdan onay istenirse soru en sonda, kendi paragrafında.

### Bilinmesi gereken tuzaklar

- Telefon ve araç ekranı aynı işlemde: ekrana bağlı bilgi `static` tutulmaz.
- Emülatör ekranı 640×1280 px; `wm size` dikey yönde verilir. Araç ölçüsü için `aracEkrani()` / `carSize()` kullan.
- Emülatörde gerçek YouTube çoğu zaman oynamaz (test Assume ile atlanır). Tam koşuda 6 bilinen atlama var.
- fermata androidTest'leri `modules/web` sınıflarını göremez.
- `YoldaFitText` bir geçişte iki kez ölçülür; TextWatcher'lı TextView "…" koymaz; `setSingleLine` autosize'ı bozar
  (`YoldaKit.shrinkable` kullan). `YoldaStyle.onAccent` ile `YoldaGlass.primary` birlikte kullanılır.
- Küçük harfe çevirirken `Locale.ROOT` ya da `tr`; varsayılan dil kullanılmaz.

## Notlar

| Konu | Dosya (`docs/notlar/`) |
|---|---|
| Döngü, test, iş kolları | yolda-loop-batch-work, yolda-loop-workstreams, yolda-test-fix-loop, yolda-release-after-rail-test |
| Görünüm | yolda-design-keep-our-look, yolda-living-scenes, yolda-tek-cam-grid, yolda-tek-cam-sade, yolda-v5-layout, yolda-liquid-metal, yolda-liquid-alerts-veil, yolda-speed-glow, yolda-icons, yolda-settings-pages |
| Harita | yolda-vector-map, yolda-aa-split-map-parked |
| Araba ve oyun | yolda-game, yolda-own-car-import, yolda-car-trail |
| Android Auto | yolda-aa-install-source, yolda-aa-full-screen, yolda-tablet-in-car, yolda-car-keyboard-driving, yolda-no-shizuku-only-features, yolda-static-shared-between-screens |
| YouTube, arama, pil, veri | yolda-youtube-layers, yolda-call-screen-glass, yolda-battery, yolda-external-data-check |
| Ölçüm, paket | yolda-perf-measure, yolda-emulator-screen-size, yolda-package-id |

## Son durum (2 Ocak 2027)

- **Yayında:** v2-508 (main = 60e5ec9d): süre etiketi yol seçme kartının arkasında kalmaz (`YoldaMap.tags`). Tam testi
  53271875890: 276 test, düşen yok, 7 bilinen atlama.
- v2-507: "İndirilen haritalar"da km seçimi kaydırmadan görünür. Tam testi
  53260911450: 276 test, düşen yok, 13 atlama (altısı ek: YouTube Müzik o koşuda ağdan çalmadı).
- v2-506: "İndirilen haritalar"da İndir düğmesi altta sabit. Tam testi 53240778482: yalnız bellek testi düştü; sızıntı değil, ölçüm
  hatasıydı (yolda-perf-measure), test v2-507'de düzeltildi ve sıkılaştı.
- v2-505: "Merhaba Yolda" sondaki uydurma sözcüğe takılmaz (`YoldaWake.strays`), harita
  listelerinde yarım satır yok. Tam testi 53229286755: 276 test, düşen yok, 7 bilinen atlama.
- v2-504: devam oku yalnız boş yer varken (`YoldaRowScroll.clean`). Tam testi 53215741085: yalnız uyandırma testi düştü (v2-505'te
  düzeltildi).
- v2-503: yol seçerken süre etiketi radarı ve iğneyi örtmez (`YoldaMap.around`), yol bilgisi kartı ve camlı sayfalarda yarım satır
  yerine devam oku (`YoldaRowScroll`). Tam testi 53202324719: 276 test, düşen yok, 7 bilinen atlama.
- v2-502: hız levhası her ekranda tek ölçüden (`YoldaSign`). Tam testi 53183265062: 276 test, düşen yok, 7 bilinen atlama.
- v2-501: kare araç ekranında "İş burası mı?" altında süre tek satır (`yer_ozet`). Tam testi 53175222247 başarılı.
- v2-500: Rozet hız göstergesi yenilendi (`YoldaGauge.badge`, `YoldaSpeedGlow`). Tam testi 53152223573: düşen yok; koşmayan
  araç ekranı parçası (`YoldaCarSimTest@4/8`, derleme belleği) v2-501 koduyla ayrıca koştu, geçti.
- Test düzeni: `bekle.sh` artık 0 dışında biten parçayı yazar. Görüntüde dikey genişlikte düz beyaz alan: test aracının kendi
  `EmptyActivity` penceresi (1 Oca, günlükten), Yolda değil.
- v2-499 tam testi (53133939262) başarılı. Sürüşte işaret baloncuğu çalışıyor (görüntüyle doğrulandı); test onu
  `holdNoteForTest` ile açık tutar, çünkü emülatör sürüş haritasında 4-5 sn gecikiyor.
- **Yetki (1 Ocak):** kullanıcı sürekli geliştirme ve testi, temiz çıkanı main'e göndermeyi sormadan istedi.
- **Araçtan doğrulandı (1 Ocak fotoğrafı):** soldaki küçük oynatıcıda YouTube videosunun resmi ve adı görünüyor; kırmızı ışık
  güneşte seçiliyor (kalitesi v2-500'de düzeltildi, yolda-speed-glow).
- **Kullanıcıdan beklenen:**
  "Merhaba Yolda" yol soruları; iki telefonla yarış; kendi arabanı ekleme gerçek telefonda; hareket izinin akıcılığı;
  araç günlüğünde "Merhaba Yolda: duyulan", "Pil (" ve "Oyun: … kare/sn" satırları.
- **Cevap beklenen soru:** Android Auto'daki simge de temaya uysun mu (isteğe bağlı, kapalı gelir)? Evet denmeden kodlama.
- **Bilinen küçük eksikler:** kendi arabada plaka çizilmez; oyunun kare hızı gerçek telefonda ölçülmedi; güvenilir adresi
  bulunamayan kanallar (Tele 1, TLC, TJK TV, DMAX); sürekli dinlemenin pil payı.
