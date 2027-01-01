# yolda-call-screen-glass

> 28 Aralık araç fotoğrafları - arama ekranı mavi levhada, görüşme şeridi yeşil boyalı ve bekleme saatini kesiyordu; v2-446'da düzeltildi

Kullanıcı 28 Aralık 2026'da iki araç fotoğrafı attı (yazısız): görüşme ekranı manzaranın ortasında mavi levha gibiydi; küçültülmüş şerit düz yeşildi ve bekleme saatinin tepesini kesiyordu.

- Çalışma alanını kaplayan sayfa kendi `Backdrop` zeminini çizmez: `YoldaTwin` uygulamanın manzarasını tam yerinden çizer. Gövdeyi saydamlaştırma yolu seçilmedi: video yüzeyi saydamlıktan etkilenmiyor, bekleme saatinin gövde gizleme düzeniyle çakışıyor.
- Üst satır saat camıyla, cam alt çizgide Merhaba Yolda ile hizalı. Üste şerit gelince saat `setTopSpace` ile aşağı iner.

**Why:** aynı tür sorunları (ayrı kutu, renge boyanmış kutu, üst üste binme) kullanıcı tekrar tekrar bildiriyor.
**How to apply:** yeni tam sayfa katmanında `YoldaTwin`, yeni şeritte `YoldaFrost`; test `aramaTasarimi`. İlgili: [yolda-liquid-alerts-veil](yolda-liquid-alerts-veil.md), [yolda-tek-cam-grid](yolda-tek-cam-grid.md)

29 Ara (v2-460): kullanıcı B tasarımını onayladı: arayan sol sütunda (`YoldaCallSide`), konuşurken Merhaba Yolda'nın yerinde kapsül; tam ekran yalnız dokununca. Araca binmeden başlamış görüşme araçta da görünür.
