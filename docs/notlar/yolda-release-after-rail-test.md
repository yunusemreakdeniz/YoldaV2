# yolda-release-after-rail-test

> v2-412 sol sütunsuz yayınlandı (birim yeşildi, emülatör beklenmedi); yayın bağlantısından önce kısa duman testi şart

v2-412 (26 Ara 2026) yalnız derleme yeşilken yayınlandı; YoldaRail kurucusunda NPE vardı, sol menü, bekleme saati ve arama ekranı hiç kurulmadı. Kullanıcı "Soldaki menü kayboldu" diye bildirdi.

**Why:** Kullanıcı APK'yı önce istiyor ama açılmayan ekran güveni bozuyor; kurulum adımı hataları yalnız günlüğe yazılıyor, uygulama çökmüyor.
**How to apply:** main'e göndermekle birlikte tests.yml'i `YoldaCarSimTest#solSutunHepVar YoldaCarSimTest#tekCam` ile koştur (~20 dk), geçmeden bağlantıyı verme. [yolda-living-scenes](yolda-living-scenes.md)

**28 Ara:** v2-429 kullanıcı isteyince testi bitmeden verildi; 3B binalar ilk çizimde NPE ile navigasyonu kapatıyordu (v2-430'da düzeldi). Harita / navigasyon değiştiyse kısa teste `YoldaCarSimTest#navigasyonTasarimi` de eklenir; kullanıcı hemen isterse önceki sağlam sürüm verilir, yenisinin denenmediği açıkça yazılır.
