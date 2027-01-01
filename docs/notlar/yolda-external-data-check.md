# yolda-external-data-check

> Yolda'nın dış veri kaynakları emülatör testinde görünmeyen yanlışlar verir; gerçek yanıtla karşılaştırma yöntemi ve bilinen tuzaklar

Emülatör testleri "çalışıyor ama verisi yanlış" hatalarını yakalamıyor. 1 Ocak 2027'de gerçek yanıtlar kodla karşılaştırılınca birkaç eski hata çıktı: maç saatleri 3 saat erken (v2-490), yakıtta yanlış ilçe, Habertürk düğmesi HT Spor'u açıyordu, birkaç TV adresi ölmüştü (v2-491 adayı).

**Why:** kullanıcı bu tür hataları arabada fark ediyor; testler yeşil kalıyor.
**How to apply:** ara sıra (ayda bir, bir de kullanıcı veri yanlışı bildirince) kaynakları curl ile çağırıp sonucu ekrandakiyle karşılaştır. Tuzaklar:
- Photon Türkiye'de ilçeyi `city` alanında, mahalleyi `district` alanında verir; `county` çoğu zaman yok.
- Opet İstanbul'u iki kayıtta tutar: 34 Anadolu, 934 Avrupa.
- OpenVan ortalaması günlerce eski kalabilir; tarihi ve değişimi Opet fiyatına yazılmaz.
- yolda.m3u'dan kanal silinmez, sırası değişmez (kimlikler sıra numarasıyla); yalnız adres değişir, yeni kanal sona.
- "Kanal denetimi" iş akışı her pazartesi rapor üretir, kendiliğinden uygulanmaz: raporu oku. GitHub adları listede ölü görünebilir (yurt dışı engeli), Türkiye'den de dene.

İlgili: [yolda-loop-workstreams](yolda-loop-workstreams.md), [yolda-test-fix-loop](yolda-test-fix-loop.md)
