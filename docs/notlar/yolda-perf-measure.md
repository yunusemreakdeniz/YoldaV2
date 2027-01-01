# yolda-perf-measure

> YoldaV2 araç performansı ölçümle yapılır (aracPerformans testi); fermata testleri modules/web sınıflarını göremez

YoldaV2'de araç performansı tahminle değil `YoldaCarSimTest#aracPerformans` ile ölçülür (CI'da `classes="YoldaCarSimTest#aracPerformans"`; sonuç canli-gunluk.txt'te "PERF" satırları: boşta ana iş parçacığı/CPU, kaydırma gfxinfo, sayfa↔ana ekran geçiş ms ve en pahalı iletiler). 7 Ara 2026 temeli: boşta %0–1, Hey Yolda %5–7 CPU; kanallar→ana 797→17 ms (v2-301).

**Why:** Kullanıcı "araç için performans optimizasyonu" istedi; emülatör yazılımla çizdiği için kare yüzdeleri abartılı, karşılaştırma aynı testle yapılmalı.

**How to apply:** Optimizasyondan önce/sonra bu testi çalıştır. fermata androidTest'leri dinamik `modules/web` (YouTube) sınıflarına erişemez — test için gereken değerleri fermata'daki bir sınıfa (ör. YoldaStyle) yaz. CI ağından YouTube videosu genelde oynamaz (test Assume ile atlanır). İlgili: [yolda-test-fix-loop](yolda-test-fix-loop.md)
