# yolda-tek-cam-grid

> Tek Cam ana ekranında sol, orta ve sağ ortak satır çizgilerinde (kullanıcı onayı 27 Aralık 2026, v2-422); düzen değişikliğinde bozma

Kullanıcı 27 Aralık 2026'da hizalama tasarımında A'yı seçti: hız + kısayollar ayrı cam, Merhaba Yolda alt şeritle eş ayrı cam; sol cam, kapak ve sağ cam aynı yerde başlar, satır çizgileri karşılıklı, ilerleme çubuğu son satırın çizgisinde. v2-422'de yayında.

**Why:** Kullanıcı kutucukların yatayda hizalı olmasını önemsiyor (Pano için de 25 Aralık'ta aynı şeyi istedi).

**How to apply:** Ana ekran düzenine dokununca `YoldaCarSimTest#tekCam` hizayı denetler; satır sayısını sağdaki cam belirler. Bkz. [yolda-design-keep-our-look](yolda-design-keep-our-look.md), [yolda-living-scenes](yolda-living-scenes.md).

28 Aralık (v2-442): sol sütun artık **her görünümde** (Deste, Izgara, Panel, Pano, Tek Cam) ve iç sayfalarda tek cam: hız + sınır + kısayollar ince çizgilerle. Kullanıcı tasarımı onayladı ("Olur hızlı olsun ama"). `YoldaRail.one` yalnız Tek Cam'a özel işler için (kapak uçuşu, ana sayfada mini oynatıcı gizli, satır hizası, Merhaba Yolda biçimi).
**Why:** tasarım bütünlüğü; ayrı kutulara dönülmesin.
**How to apply:** sütuna yeni öğe eklenirse camın içinde satır olsun; `sideGlass` testi boşluğu yakalar.
