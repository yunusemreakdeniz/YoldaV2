# yolda-emulator-screen-size

> Yolda emülatör testlerinde wm size doğal (dikey) yönde verilir; yanlış yazılınca test sessizce başka ekranda koşar

Emülatör ekranı 640×1280 px; `wm size` doğal (dikey) yönde verilir, büyüğü kırpılır. "800x480" yazmak 640×480, "1600x800" dikey 320×400 dp açıyordu; araç testleri 26 Aralık 2026'ya dek yanlış ölçüde koştu (v2-405'te düzeldi).

**How to apply:** Yatay araç için `YoldaUiUxTest.aracEkrani()` ya da `YoldaCarSimTest.carSize("800x384")` kullan (yatay istek + yoğunluk). Ekran görüntüsünün piksel ölçüsüne bak. İlgili: [yolda-test-fix-loop](yolda-test-fix-loop.md)
