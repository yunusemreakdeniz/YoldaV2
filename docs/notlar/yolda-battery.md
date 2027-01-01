# yolda-battery

> 30 Ara "şarj çok tüketiyor" — GPS ve hizmet neden açık kalıyordu, v2-461'deki kural, günlükte "Pil (" satırları

30 Aralık 2026: kullanıcı "Şarj çok tüketiyor" dedi. v2-461'de: `YoldaRadar.Rate` (OFF/REST/SLOW/FAST); duran telefonda GPS kapalı, hareket ağ konumu + `TYPE_SIGNIFICANT_MOTION` ile anlaşılır; dakikada bir `review()`. `YoldaDriveService` arkada kalan ekranı "açık" saymaz (`YoldaWake.shown()`), 15 dk (tarif/yolculuk sürerken 90 dk) sonra kapanır. Tarif parkta `YoldaGuide.rest()`. Pil ≤%20 / tasarruf: süsler durur (`YoldaMotion.calm()`).

**Why:** eskiden aralık yalnız konum gelince ayarlanıyordu; kapalı yerde konum gelmeyince GPS saniyede bir aramayı sürdürüyordu, arka plandaki etkinlik de hizmeti sonsuza dek ayakta tutuyordu.

**How to apply:** yeni konum/algılayıcı işi eklerken `YoldaWake.shown()` ve `Rate` kuralına uy. Kullanıcı yeni günlük gönderirse "Pil (" satırlarına bak (yüzde, işlemci, GPS süreleri). Araçta mikrofon + Vosk sürekli çalışıyor: kalan en büyük aday o (ses eşiği eklenmedi, uyandırma bozulmasın diye). İlgili: [yolda-car-keyboard-driving](yolda-car-keyboard-driving.md), [yolda-vector-map](yolda-vector-map.md).
