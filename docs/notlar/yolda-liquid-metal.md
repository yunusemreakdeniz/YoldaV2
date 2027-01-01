# yolda-liquid-metal

> Yolda Liquid Metal teması (v2-403), kapak döngüsü donması dersi, mercek + gradient emülatör kapanması (v2-404'te düzeldi)

26 Aralık 2026: v2-403 = Liquid Metal (4 ton, 3 cam, 4 yeni hız göstergesi + Sade; hepsi Temalar'dan seçilir). Klasik ve iki Liquid değişmeden kaldı.

**Why:** v2-402'de gömülü kapak resmi oturumdan her okunuşta yeni kopya verip sonsuz yenileme döngüsüyle ANR yapıyordu; v2-403'te düzeldi.
**How to apply:** Oturum metadata'sını geri okuma, eldeki nesneyi kullan. Mercek (AGSL) açıkken dolu düğmelerde renk geçişi boyası (gradient shader) Android 13-15 emülatörünü kapatıyordu; v2-404'te hazır minik resimle (Baked) düzeldi, gerçek telefonda hiç doğrulanmadı: mercekli camda düğmeye gradient shader ekleme. Mercek (AGSL) API 31 koşusunda hiç çalışmaz. tests.yml sınıf adları kısa yazılır (paket adı yazılırsa test koşmaz). İlgili: [yolda-test-fix-loop](yolda-test-fix-loop.md)
