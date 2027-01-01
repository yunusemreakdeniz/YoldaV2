# yolda-v5-layout

> YoldaV2 v2-284: yüzen kabuk her yerden kaldırıldı (kullanıcı isteği); araç kurulumu adım adım korunuyor; YoldaCarSimTest araç taklidi

**v2-284 (5 Aralık 2026, main 2968ac5):** yüzen kabuk (sesli düğme, geri, park, dock, küre) hiçbir yerde görünmez. Kullanıcı "kabuk hiçbir yerde olmasın" dedi.
- Gezinme: v5'te sol sütun; dikey telefon ana sayfasında Hey Yolda çubuğu; diğer her yerde (yatay ana sayfa dahil) sayfa çubuğu.
- Hız/radar göstergesi (speedRail) kabuk sayılmaz: yalnız tam ekran videoda gösterilir.

**Android Auto boş ekran + kabuk sorunu:** v2-280'de ClassCastException'ın bir nedeni düzeltildi.
- v2-283'te araç kurulumunun her adımı ayrı korunuyor (yoldaStep). Hatalar tanı günlüğüne "Kurulum hatası (…, araç): … @ satır" ve "Araç açılış hatası" olarak yazılıyor.
- 3. saniyede sol sütun yoksa yeniden kuruluyor.
- Gerçek araçta doğrulanmadı.

**YoldaCarSimTest:** yansıtma kipi (FermataApplication.mirroringMode alanı yansımayla yazılır) + wm size 800x480 @160. Gerçek CarActivity farklarını yakalamaz.

**Why:** emülatörde araç yok; tahmin düzeltmeleri beş kez boşa gitti, kullanıcı çok sinirlendi.
**How to apply:**
- Araç kodunda android.app.Activity dönüşümü yapma.
- Kabuğu geri getirme.
- Kullanıcıdan "Kurulum hatası" / "Araç tanı" satırlarını iste.
- Açık işler: araç boyutunda (sütunsuz yatay) ana sayfa kartı sağa yaslanıyor, solda boşluk kalıyor; "TRT Çocuk" 14 dp taşması.

Ayrıntılar: [yolda-test-fix-loop](yolda-test-fix-loop.md).

- 6 Ara 2026 kullanıcı: iç sayfa başlığına geri düğmesi koyma; geri zaten sol sütun/sayfa çubuğunda. Tasarım tuvali: https://claude.ai/artifact/1xZ6bg6DvjL4Xb6zzrwDPC (telefon iç sayfaları, 33 araç sayfası, 33 yığın kartı)
- 6 Ara 2026: tasarım uygulamaya geçti (YoldaKit iç sayfa kiti, v2-286 = b487c2f). Kullanıcı ayrı "Telefon" görünümünü kaldırttı (dikeyde de deste; Pano/Izgara/Panel duruyor). Tek satır yazıyı küçültmek için YoldaKit.shrinkable (setSingleLine autosize'ı bozar).
- 6 Ara 2026 kullanıcı: kart içindeki ＋ ekle / ✎ düzenle başlık satırının sağında simge olmalı (altta kalınca asıl içerik aşağı itiliyordu; Favoriler ve Eczane örnek). v2-290 (68df7d2): tüm kartlarda böyle; ＋/✎ varken › yok. TV/Radyo/Hava/Navigasyon/Kişiler "Yolda · Yığın kartları" tasarımına göre yeniden yapıldı (designed()). Araç kart görüntüleri: YoldaCarSimTest.aracDesteKartlari → arac_kart_*.
- 6 Ara 2026: v2-291 (d7f4a36): 31 kart ortak şablonda (spec()/buildSpec(): başlıkta canlı etiket, gövde, en çok iki alt düğme; ＋/✎ başlıkta). Sürüş, Ekle, tek kanal kartları eski düzende. Tasarım kaynağı tuval 07c1b001 (Yigin_01–33). Veri dolu hâlleri emülatörde görülmedi.

**25 Ara 2026, v2-388 "Mercekli Liquid 2" (kullanıcı: "Tüm görünümler için yap ama başla ve bitir"):** araçta/yatayda tek geniş kart (komşu görünmez), sayfa noktaları başlıkta, dolu kartlar (Müzik, Yol, Hava) başlıksız `hero` şablonu, ana düğme kartın renginde, sol sütunda büyük hız kutusu + 2×2 kısayol, kartta filigran ve çalışma alanı çerçevesi yok. Araçta doğrulanmadı; geri bildirim bekleniyor.
