# yolda-game

> Yolda içindeki araba oyunu — kararlar, mimari, araba modelinin lisansı, plaka kuralı

30 Ara 2026, v2-463: uygulamanın içinde araba oyunu (kart "Oyun", telefon kumandasında düğme, sesle "oyun aç").

- Kullanıcı kararları: her şey ÜCRETSİZ, boyut az artsın (~3 MB), E210 Corolla "aynısı" olsun, uzun yolculuğa göre uzun olsun, yarışsız sürüş de olsun, deniz güzel olsun. İki ayrı kip (kullanıcı 30 Ara'da düzeltti): (1) sürücü oynamaz, araç ekranındaki oyun arabayı İZLER: gerçek hız, fren ve dönüş, trafik de ona göre; (2) yolcu telefonu joystick yapıp araç ekranında KENDİ İSTEDİĞİ gibi, kendi hızıyla oynar, araba giderken de. Aşırı hız yok (sürüşte sınırlayıcı), varsayılan görünüm sürücü koltuğu, her ekranda 'Yolda' dönüş düğmesi, çarpışınca/takılınca kendiliğinden kurtarma.
- Kod: `YoldaGame` (WebView katmanı) + `assets/oyun` (three.js paketi). Kaynak depoda `oyun/` (GPL gereği), derleme `oyun/paket.sh`; üretilen dosyayı elle düzenleme.
- Araba: tonielpro520 "2023 Toyota Corolla Hybrid", CC BY 4.0; adı lisans sayfasında ve KAYNAKLAR.txt'te kalmalı. Elle çizilen araba reddedildi ("benzemiyor").
- Kullanıcının plakası koda ve depoya YAZILMAZ (depo herkese açık): garajda yazılan ayardır, varsayılan "34 YLD 210".

**Why:** yolculukta yolcu/çocuk oynasın, sürücüyü oyalamasın.
**How to apply:** test `YoldaCarSimTest#oyun` + `YoldaGameTest`. Telefonda gerçek kare hızı ölçülmedi; kullanıcıdan geri bildirim bekleniyor. İlgili: [yolda-release-after-rail-test](yolda-release-after-rail-test.md), [yolda-youtube-layers](yolda-youtube-layers.md)

30 Ara: telefon ana ekranı widget'ı tasarlandı, kullanıcı "Widget'a gerek yok" dedi → kodlanmayacak, yeniden önerme.

Dersler: emülatör WebView 91, `ctx.roundRect` yok (v2-463 eski WebView'da açılmadı, v2-464 düzeltti); gerçek dönüş yolun görüntüsünü gölgelendiricide kıvırarak yapılır (`kivir()`, izdüşüm matrisinin boş gözleri), yön GPS'ten saniyede bir.

30 Ara (v2-467): Boğaz, Kapadokya, yayla haritaları; Türkiye kupası; görevler/yıldızlar; silecek, korna, selektör; "yalnız telefonda" ayarı. Plaka oyunun kendi tuşlarıyla yazılır (sistem klavyesi `resize` tetikleyip kutuyu kapatıyordu).

Kullanıcı kuralı (30 Ara, v2-468 adayı): araba giderken oyunda araba HEP SOL şeritte, sağa sola gitmez, karşıdan araç gelmez; öndekine kendiliğinden selektör, o sağa çekilir; gerçekten yalnız hız alınır. Hıza göre kazanma/kaybetme yok (hız özendirmesin).

İki telefonla yarış: `YoldaLan` (yerel HTTP + WebSocket, adreste rastgele anahtar), ikinci telefon karekodla tarayıcıdan girer. Motor sesi sentez (`oyun/src/ses.js`); ben dinleyemedim, kullanıcının görüşü bekleniyor.

30 Ara (v2-470 adayı): model ABD sürümüydü; kullanıcı Türkiye'deki sedanın önünü istedi → ön yüz ve LED farlar `oyun/on.mjs` ile yeniden çizilip `arabapisir.mjs` ile pişirildi. Garajda araba parmakla 360° döner. Sürüş ve Yolculuklar kartlarındaki gri araba aynı modelden (`YoldaCarArt`, `kart.mjs`/`kart.py` ile üretilir); model değişirse kart resimlerini de yeniden üret.

Kullanıcı kararı (30 Ara): araba çizimleri (kartlar, açılış, ana ekran, harita, saat) tek "Arabam" ayarına bağlı ve KAPALI gelir, "herkes Corolla kullanmıyor". Kod: `YoldaCarArt.isOn` (pref my_car). Açılış/ana ekran/harita/saat/varış/park tasarımı gönderildi, onay bekliyor; onaysız kodlama.

**Arabam her yerde (v2-471, 31 Ara):** YoldaCarArt (plakasız 7 resim, plaka kodla yazılır), ayar kapalı gelir, dört alt anahtar (Açılışta, Ana ekranda, Haritada, Kartlarda). Ana ekrandaki araba yalnız yatay Tek Cam'da. Kullanıcı "bakım gibi kartlarda da olsun" dedi: bakım, navigasyon yolu, yakıt, trafik, yolculuklar da Corolla; araba geçen yeni bir kart yapılırsa Arabam'a uysun.

**Vitrin (v2-473, 31 Ara, onaylandı):** Arabam'ın Ayarlar'da kendi sayfası (beş renk, plaka, beş yer anahtarı; Bekleme saati ayrıldı), açılışta üç sahneli kısa film (`YoldaCarIntro`), ana ekranda ışıklı sahne + haftanın yolu ve yaklaşan bakım. Resimler boyasız; renk telefonda `YoldaCarMix` ile karıştırılır. Model temizlendi (far köşesi, 16 bit normal). Çizimleri yeniden üretmek: `oyun/hepsi.sh` (HQ=1 ile pişmiş araba.bin ister), oyuna sade model `CIK=... arabapisir.mjs` (v/ toplamı < 3.000.000 bayt, şu an 2.974.552: yer kalmadı). Karşılama kuralı: telefonda uygulama yeniden açılınca, araçta her bağlantıda.
