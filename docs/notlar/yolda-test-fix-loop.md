# yolda-test-fix-loop

> YoldaV2 döngüsünün önceliği: sürekli test → hataları düzelt → ek özellik → yeniden test, uygulama sorunsuz olana dek

21 Kasım 2026 kullanıcı: "Sürekli testler gerçekleştirerek uygulamanın fonksiyonel ve UX açısından sorunsuz hale gelmesini sağla. Ek özellikleri ekle, tekrar test et; bu döngü uygulama sorunsuz çalışana kadar devam etsin."

**Why:** Kullanıcı gerçek cihazda / Android Auto'da çok hata buldu (uyarılar görünmüyor, efekt yok, görünüm erişimi, üst üste binmeler); önce kararlılık istiyor.

**How to apply:** Her turda önce son main emülatör koşusunun (tests.yml, tüm sınıflar, ekranlar/rapor.txt, dayanıklılık çökme/donma) sonucuna bak; düşen her gerçek testi ve UI denetim sorununu düzelt (atlanan ağ testleri hariç). Sonra kalan Mola özelliklerinden birini ekle (Mola listesi), tasarim dalında birim + ilgili emülatör testini çalıştır, geçince main'e gönder. Ekran görüntüsüyle doğrulamadan "düzeldi" deme. [yolda-loop-batch-work](yolda-loop-batch-work.md) kuralları geçerli.

25 Kasım 2026 ek: "UI/UX testleri gerçekleştir, uygulamayı en iyi görünüm ve kullanım durumuna getir; bunu da loopa ekle." Her turda ayrıca bir UI/UX turu yapılır: YoldaUiUxTest (tüm boyutlar, yatay geniş, araç) + Pano/Deste/telefon ekran görüntülerine gerçekten bakılır; denetimin yakalamadığı görsel sorunlar da (sıkışık başlık, kesik yazı, boş alan, hizasızlık, 48dp altı dokunma alanı, okunurluk) düzeltilir. Kullanıcının sevdiği yön: Pano'da solda video, sağda 2 sütun kart, altta tam genişlik kısayol şeridi.

27 Aralık 2026 ek: "Bu verdiğim gibi hataları ve istediğim geliştirmeler gibi geliştirilecek yerleri tespit edip sürekli geliştirme eğiliminde ol, aynı zamanda testlere de devam et." Kullanıcının bildirmesini bekleme: her turda aynı türden sorunları kendin tara (açılır pencere yerine sayfa, uygulama dışına çıkan ya da çalışmayan dokunuş, ekranda sürekli duran düğme, kayan / taşan uyarı, bozulan orta alan, zayıf öneri içeriği, inen dosyanın nerede olduğunun belli olmaması), düzelt, testini ekle, sürümde ne bulduğunu kısaca söyle. Android Auto bölünmüş harita gibi kapatılmış konulara dönme.
