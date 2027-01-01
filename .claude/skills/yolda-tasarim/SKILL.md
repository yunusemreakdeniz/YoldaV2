---
name: yolda-tasarim
description: Yolda'da görünüm/arayüz değişikliğinden önce tasarım taslağı hazırla ve onay al. Yeni ekran, kart, sekme ya da yerleşim değişikliği istenince kullan.
---

# Yolda: önce tasarım, sonra kod

Kullanıcı tasarım isteyince önce çizim gösterilir, onaydan sonra kodlanır. Doğrudan istenen düzeltme ve özellikler
hemen kodlanır. Kararlar `docs/notlar/` içinde: önce ilgili görünüm notunu oku.

1. **Mevcut hâli gör**: ilgili ekranın son CI ekran görüntüsüne bak (`fonksiyonel-test-raporu` → `ekranlar/`),
   ilgili `Yolda*` sınıfını oku.
2. **Taslak**: claude-artifacts ile HTML tasarım tuvali yayınla (ya da var olan tuvale pano ekle):
   - Ana tuval: https://claude.ai/artifact/1xZ6bg6DvjL4Xb6zzrwDPC
   - Telefon kumandası: https://claude.ai/artifact/AM6HyoCPXSobbrXZphqXv2
   Telefon (dar, ~360 dp) ve araç (800x480 @160) boyutlarını ayrı çiz; koyu tema; gerçek Türkçe metinlerle.
3. **Kurallar**:
   - İç sayfa başlığında geri düğmesi yok; araç kartlarında sol şerit yok; yüzen kabuk yok.
   - Kart şablonu: başlıkta canlı etiket ve ＋/✎ simgeleri, gövde, en çok iki alt düğme.
   - Dokunma alanı ≥ 48 dp (araçta daha büyük); dar ekranda yazı `YoldaKit.shrinkable` ile küçülür, kesilmez.
   - Shizuku gerektiren özellik önerme.
4. **Sun**: kullanıcıya bağlantıyı ve kısa Türkçe özeti ver, hangi seçeneği önerdiğini söyle, onay bekle.
5. **Onaydan sonra**: uygula, emülatör testi ve ekran görüntüsü ekle, `/yolda-yayin` ile test et ve yayınla.
   Uygulamada tasarımdan sapma olduysa kullanıcıya söyle.
