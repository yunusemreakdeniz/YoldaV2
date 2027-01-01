# yolda-icons

> Yolda simge seti (Google Material Symbols) ve temaya göre değişen uygulama simgesi (activity-alias) kuralları

28 Ara 2026: Phosphor (v2-431) denendi, kullanıcı beğenmedi: "Google inkine geçelim". v2-433'ten beri Google Material Symbols Rounded, dolgun (Apache 2.0). `yi_*`, `yi_f_*` (harita) ve `yi_on_*` (menüde seçili) aynı dolgun set; ince çizgi / iki tonlu set yeniden önerme.
Uygulama simgesi (v2-432): manifestte her renk için activity-alias; `YoldaIcon` temaya göre, MainActivity.onStop sonrası (elle seçimde hemen) değiştirir. onTrimMemory(UI_HIDDEN) kullanma: müzik/dinleme servisi açıkken Android hiç göndermiyor, kullanıcının HyperOS 4 telefonunda simge bu yüzden değişmiyordu (28 Ara). Araçtaki simge hep mavi kalır.

**Why:** Kullanıcı "Logo değişmiyor" dedi; Android simgeyi çalışırken boyatmıyor.
**How to apply:** Manifestten alias adı silme (seçili simgesi silinen telefonda uygulama ana ekrandan kaybolur). `MainActivity` adı artık alias; kodda ve testte `YoldaActivity.TYPE` açılır. Yeni tema eklenince `YoldaIcon.forTheme` eşlemesi de eklenir (test korur). [yolda-package-id](yolda-package-id.md)

Bildirim çubuğu simgesi (30 Ara, v2-470 adayı): kullanıcı eski üçgen Fermata simgesini gördü. Bütün bildirimler tek dosyadan geçer: `res/drawable/notification.xml` (Yolda'nın Y'si, beyaz tek renk); `YoldaNotifIconTest` korur.
