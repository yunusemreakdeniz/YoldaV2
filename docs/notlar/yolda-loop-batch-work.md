# yolda-loop-batch-work

> YoldaV2 loop: every tick must ship real work (features, UI/UX fixes from test reports, performance) in batches; never idle-noop

YoldaV2 geliştirme döngüsünde maddeleri tek tek değil toplu yap (bir turda birden çok madde, tek sürüm); kendi geliştirmelerini ve testlerini de ekle. Döngü saatte bir çalışır.

**Boş tur yok:** Kullanıcı isteği ya da açık madde olmasa da her turda somut iş yap: emülatör UI/UX raporu (ekranlar/rapor.txt) ve tıklama testi bulgularını düzelt, canli-gunluk'taki "Akıcılık" (YoldaJank) satırlarından yavaş ekranları hızlandır, ekran görüntülerinden görünümü iyileştir, yeni kullanışlı özellik ekle (testiyle).

**Why:** 19 Kasım 2026: "küçük parçalar halinde değil toplu yap, loop'ta kendin de geliştirme ve testlerde bulun", "loop'lar saatte bir". 20 Kasım 2026: art arda boş turlardan sonra "Döngülerde yeni özellik eklemiyor musun, UI/UX testleri yapıp en iyi görünüme ve performanslı hale getirmiyor musun".

**How to apply:** Her saatlik turda birkaç ilgili maddeyi birlikte yap, tek commit / tek APK; her yeni mantık için birim testi, gerekiyorsa emülatör testi ekle. "noop" bekleme yalnız CI sonucu beklenirken. Öncelik: tasarım taslağındaki telefon görünümü (bkz. Türkçe yanıt kuralı).

**1 Ocak 2027:** kullanıcı "Bana sorma, geliştir ve test et sürekli. Tüm geliştirmeleri main'de yapabilirsin commitleyerek" dedi. Turlar arasında onay sorulmaz; kısa emülatör testi temiz olan iş doğrudan main'e gönderilir. Tasarım değişikliğinde önce taslak kuralı, kapatılmış konular ve force push yasağı sürer.
