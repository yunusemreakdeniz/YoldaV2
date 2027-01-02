# yolda-aa-full-screen

> Android Auto alt çubuğunu kaplama isteği kapandı; çubuk gizlenemez, yeni tasarımda da aynı yeri kaplar

31 Ara 2026: Kullanıcı sürerken Android Auto'nun alt çubuğu olmadan yalnız Yolda'yı görmek istedi. Root'suz yolu yok: çubuğu Android Auto çizer. Park uygulaması (Android 15+) araba hareket edince kapanır. Android Auto 18.3+ tasarımında (kullanıcıda var) harita uygulamalarının üstünde yüzen çubuk opak ve boydan boya, yer kazandırmaz.
"Yolda Tam Ekran" denemesi yazıldı, çizimi görünce kullanıcı "gerek yok" dedi, geri alındı (yayınlanmadı).

**Why:** İstediği çubuğun tamamen gitmesiydi, yüzen çubuk değil.
**How to apply:** Yeniden önerme; ancak Android Auto çubuğu gerçekten gizleyen bir yol açarsa gündeme getir. Android'li araç kutusu tek donanım seçeneği, denenmedi. [yolda-aa-split-map-parked](yolda-aa-split-map-parked.md)

2 Ocak 2027: Kullanıcı konuyu kendisi yeniden açtı: "Videoyu tam boy yapınca oyun gibi algılatıp android barı kaldıralım, sence nasıl olur". Google belgesi (developer.android.com/training/cars/platforms/android-auto ve parked/games): Android 15+ telefonda Android Auto `appCategory="game"` ve `CAR_LAUNCHER` taşıyan uygulamayı park hâlinde **her zaman tam ekran** açar; araç hareket edince uygulamadan **kendisi çıkar**. Video türü Android Auto'da henüz yalnız erken erişimde. Kategori bütün uygulamaya yazılır, tek ekrana yazılmaz: asıl Yolda'ya konursa projeksiyon etkilenebilir, denenecekse ayrı küçük uygulamayla. Belgede yazmayan: mağaza dışı kurulumda görünür mü, Yolda'nın içinden doğrudan açılabilir mi. Ayrı "Yolda Sinema" denemesi önerildi, kullanıcı "Gerek yok" dedi: kapandı, yeniden önerme.
