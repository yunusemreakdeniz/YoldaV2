# yolda-speed-glow

> Yolda sol sütunda hız aşımı / radar ışığı kararı (1 Oca 2027, v2-496)

Kullanıcı hız kutusunun düz kırmızıya boyanmasını istemedi; üç seçenekten "A · Göstergeden yayılan" seçildi, v2-496 ile yayında (YoldaSpeedGlow).

**Why:** uyarının rengi kutuyu boyamaz; ışık göstergeden cama yayılıp söner, az aşımda hafif, çok aşımda güçlü, önde radar varken turuncu.

**1 Oca, v2-500 (kullanıcının araçtan fotoğrafı, Rozet, 85 / 50):** "bu kısım kaliteli durmuyor". Levhanın kendi kırmızı çemberinin dışına ikinci
kırmızı halka çizilmez; levha koyu yuvada, çember ona değmeden biter; gövde opak, ışık içine sızmaz; hale ince ve sönük. Işık güneşte
görünüyor, güçlendirmek gerekmez.

**How to apply:** yeni uyarı ya da durum renklerinde düz dolgu kullanma, bu ışığı örnek al. İlgili: [yolda-liquid-alerts-veil](yolda-liquid-alerts-veil.md), [yolda-tek-cam-grid](yolda-tek-cam-grid.md).

**1 Oca, v2-502 ("net olmayan yerler varsa oranları da net yapalım, bu şekilde"):** aynı temizlik her yerde. Hız levhası tek
yerden çizilir (`YoldaSign.on` + `fit`): kırmızı kenar çapın %10,5'i, rakam %43'ü (üç hanelide %34'ü); yeni levha için elle
`GradientDrawable` yazma. Göstergelerde aşımda levhanın çevresine ikinci kırmızı halka çizilmez, ışıklı çizginin basamaklı solması yok.
