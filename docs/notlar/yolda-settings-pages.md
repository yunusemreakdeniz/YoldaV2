# yolda-settings-pages

> Yolda Ayarlar düzeni ve sade sol düğmeler (kullanıcı onayı 27 Aralık 2026, v2-426); gereksiz satır geri gelmesin

Kullanıcı 27 Aralık 2026'da "profesyonel uygulamalar gibi hakkımızda, sürüm, yenilikler neden yok; ayarlarda neden gereksiz sayfalar var; telefon ile kurulum kalmalı, sorun varsa oradan onarılmalı" dedi ve dört ekranlık tasarımı "Olur" diye onayladı. v2-426'da yayında: YoldaMenuFragment (Görünüm, Ses ve asistan, Oynatma, Araç, Hesaplar, Onarım, Yenilikler, Hakkında; sekiz kutu tek ekrana sığar). Soldaki Geri / Ana sayfa / Tam ekran yalnız simge. Dalga zemini YoldaRidges (beş ışıklı sırt): eski teller "çok kötü" bulunmuştu.

**Why:** Kullanıcı sade, bölümlü ayar istiyor; süs ya da teknik satır istemiyor.

**How to apply:** Her sürümde YoldaNews.java'ya kısa sürüm notu ekle (Yenilikler oradan okur). Yeni ayar uygun bölüme girer, teknik olan Uzman ayarları'na. Seçim ve yazı girişi ayrı pencerede açılmaz, sayfa içinde açılır (kullanıcı isteği; v2-436: choice / write); pencere yalnız onay sorusu için. `YoldaCarSimTest#ayarlarSayfalari` bütün bölümleri dört ölçüde denetler. Bkz. [yolda-design-keep-our-look](yolda-design-keep-our-look.md), [yolda-living-scenes](yolda-living-scenes.md).
