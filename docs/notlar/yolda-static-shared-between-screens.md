# yolda-static-shared-between-screens

> Yolda'da telefon ve araç ekranı aynı işlemde; ekrana bağlı bilgiyi static tutma (navigasyon araçta yarım açıldı, 27 Ara)

Telefon (MainActivity) ile Android Auto ekranı aynı işlemde birlikte yaşar. Düzen bilgisi static tutulunca biri ötekini bozar: `YoldaStyle.v5` telefon dikeyde yenilenince araçta false oluyor, iç sayfaların soluna boşluk giriyor, navigasyon yarım açılıyordu (kullanıcının araç fotoğrafı, 27 Aralık 2026). v2-427'de `YoldaStyle.v5(ctx)` oldu.

**Why:** emülatör testi tek ekran açtığı için bu tür hata testte görünmez; "uyanınca navigasyon" testi eski kodda da geçti.
**How to apply:** ekran ölçüsüne / sayfaya bağlı yeni bilgi hep Context'ten ya da etkinliğin alanından okunsun. Hâlâ static olanlar: `YoldaStyle.pageBar`, `BodyLayout.yoldaInline`, `BodyLayout.yoldaSplit`. Araç bildirimlerinde önce bunlardan şüphelen. İlgili: [yolda-test-fix-loop](yolda-test-fix-loop.md)
