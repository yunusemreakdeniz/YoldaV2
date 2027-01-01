# yolda-own-car-import

> Yolda'da kullanıcıların kendi arabasının 3B modelini (GLB) eklemesi; 31 Ara'da istendi, onaylandı, v2-476 ile yayında

31 Aralık 2026: kullanıcı, uygulamayı kullananların kendi arabalarının modelini ekleyebilmesini istedi ("bizimki zaten var, isteyen uğraşır"). Tasarım onaylandı ("Güzel kodla") ve aynı gün kodlandı; v2-476 ile yayınlandı.

Yapı: `oyun/src/atolye.js` (WebView'de GLB okur, resimleri çizer, oyun için hafif kopya yazar), `YoldaOwnCar` (telefonda saklama), `YoldaCarWorkshop` (hazırlama sayfası). Bilinen sınırlar: plaka kendi arabada çizilmez, oyun kabini Corolla'nın, iki telefonlu yarışta karşı taraf Corolla görür.

**Why:** herkes Corolla kullanmıyor.
**How to apply:** GLB telefonda three.js ile altı açıdan çizilip YoldaCarArt resimlerinin yerine geçer, oyunda da kullanılır; model telefonda kalır, Corolla varsayılan, Arabam kapalı gelir. İlgili: [yolda-game](yolda-game.md).
