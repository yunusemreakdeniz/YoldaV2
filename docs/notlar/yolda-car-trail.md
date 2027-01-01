# yolda-car-trail

> Ana ekrandaki arkadan görünen arabanın hareket efekti; kullanıcı "Işık izi"ni onayladı, manzaranın yolu yine akmaz

31 Aralık 2026: kullanıcı ana ekrandaki arabaya hareket efekti istedi; üç seçenekten önerileni ("Işık izi": stopların kızılı arkada uzar, arabanın altındaki asfalt kayar, hıza ve frene bağlı) seçti. Kod `YoldaCarTrail`, v2-477 ile yayında.

**Why:** araba arkadan görünüyor ama duruyor gibiydi.
**How to apply:** hareket yalnız arabanın altında ve çevresinde kalır; manzaranın yolu akmaz (26 Ara isteği). Dururken, "Animasyonları azalt"ta, pil azken ve radar yaklaşırken kapalı. İlgili: [yolda-game](yolda-game.md), [yolda-own-car-import](yolda-own-car-import.md), [yolda-living-scenes](yolda-living-scenes.md).
