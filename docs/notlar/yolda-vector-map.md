# yolda-vector-map

> 27 Aralık - kullanıcı "haritayı Google Maps seviyesine getir" dedi; kendi vektör harita motoru yazıldı (v2-429 adayı)

Kullanıcı 27 Aralık 2026'da haritanın Google Haritalar seviyesine çıkarılmasını istedi. MapLibre yerine kendi motorumuz seçildi: APK büyümesin, araçta denenmiş kamera/rota kodu kalsın.

- Veri: OpenFreeMap vektör kareleri (anahtarsız; adresi haftada bir değişir, `/planet` JSON'undan okunur). Olmazsa OSM hazır kareleri.
- `YoldaVector` + `YoldaMapInk` Android'e bağlı değil: bilgisayardaki JDK 11 ile derlenip görüntüsü üretilebilir (CI beklemeden renk/çizim denemesi).
- Şerit ve levha bilgisi Valhalla'dan (`turn_lanes`) ve TomTom'dan (`sectionType=lanes`) gelir.

**Why:** hazır kareler bulanıktı, harita dönünce yazılar eğriliyordu.
**How to apply:** harita işlerinde önce bilgisayarda çiz, sonra emülatör testi `navigasyonTasarimi`. Eklenmedi: uydu görüntüsü, sokak görünümü. İlgili: [yolda-perf-measure](yolda-perf-measure.md), [yolda-living-scenes](yolda-living-scenes.md)

28 Aralık 2026: kullanıcı "Yolda haritayı sürekli geliştir en iyi duruma gelmesini istiyorum" dedi: döngünün her turunda haritaya en az bir gerçek geliştirme (his, bilgi, çizim) girsin ve sürüm notuna yazılsın.

28 Aralık 2026 (v2-445): kullanıcı durak olarak benzin/yemek dışında HER yeri elle eklemek istedi: yazarak, haritadan, Ev/İş/son gidilenlerden, sesle; en çok 5 durak. Trafik için "Google kullanılamıyor mu" diye sordu: Google koşulları (hizmet koşulları 20.2, ana sözleşme 3.2.3 e/f) rota ve trafik verisinin Google dışı haritada ve araçta kullanımını yasaklıyor; TomTom'da kalındı. Google trafiği yalnız sayfadaki Yolda/Google seçimiyle, Google'ın kendi haritasında.
Çizgi tuzağı: uzun yol tek Path olarak çizilince yakınlaşınca ekran kartı sınırını aşıp kayboluyordu; çizim görünen alana kırpılır (v2-444, test: lineCheck).

28 Aralık 2026 (tam sayfa harita, v2-454 adayı): kullanıcı harita geçişlerinin kutunun içinde değil TAM SAYFA üzerinde olmasını istedi ve onayladı: harita bütün ekranı kaplar, saat / sol sütun / kartlar üstünde yüzer; açılış "yoldan havalanış", "Yola çık" inişi, Yolda-Google dairesi. Google'ın sayfası kutusunda kalır (kendi arama satırı ve düğmeleri var).
Parlama şikayeti: trafik renkleri yakınlık değişince ya da sunucu susunca kayboluyordu (eski kodda testle kanıtlandı); trafik kareleri ayrı bellekte, eldeki kare hep çizilir. Kare belleği ekrandaki karelere yetmeli (test: haritaTitremez).

**29 Ara, v2-455 (kullanıcı onayladı):** sol sütunlu düzende navigasyon kutuları sütunun çizgilerinde: üst satır saat boyunda, alt satır Merhaba Yolda boyunda, sağ düğmeler ortadaki camın üst/alt çizgisinde, sağ kenar tek (NavFragment `grid()`; testte `navLines`). Yeni kutu eklenirse bu çizgilere otursun.
**Why:** "Güzel beğendim sadece yerleşimde düzensizlikler var". **How to apply:** sabit 12 dp kenar payı yazma, `edge()/header()/second()/topH()/lowH()` kullan. İlgili: [yolda-tek-cam-grid](yolda-tek-cam-grid.md).

29 Ara, v2-459/460: tünelde konum kesilince araç yolda son hızla yürür (YoldaGuide.lost/blind); varışta hedefin yanı söylenir, yolun sonundan hedefe noktalı çizgi (YoldaRoute.target/side/arrived). Harita kesilmesi dersi: tam sayfa haritada kök çocukları kırpmamalı, tek karar yeri `YoldaIdleClock.clipHost`.
Çizim sıklığı ölçerken Choreographer iletisi değil çizilen kare sayılır: süs kendi karesinde çizim isteyince Android ardından boş kare uyandırıyor.

**29 Ara 2026 — "bugün işe gidemedim, sürekli yanlış yol gösterdi":** konumu yola oturtma yalnız uzaklığa bakıyordu; bölünmüş yolda karşı şeride atlıyor, ters / yan yolu anlamıyordu. v2-460'ta YoldaTrack (gidiş yönü + kat edilen yol), trafik tazelemesi ancak öndeki 3 km birebir aynıysa sessizce geçer, "Önce yola çık" sürerken takılmaz. Gürültülü sürüş benzetimi: YoldaTrackTest.
**Why:** kullanıcı gerçek yolculukta mağdur oldu; tarifin doğruluğu görünümden önce gelir.
**How to apply:** yol tarifi mantığına dokunan her değişiklikte YoldaTrackTest + gürültülü benzetim çalıştır. Aynı gün: tarif kullanıcı bitirmeden kapanmasın (YoldaGuide.there / keep / restore).

30 Ara: "benzinlik, eczane haritada daha uzun km gösteriyor" → listelerdeki uzaklık kuş uçuşuydu; `YoldaFar` Valhalla matrisi (yedek OSRM table) ile yolla uzaklık ve süre yazar, ona göre sıralar (v2-461). Yeni "yakındaki" listelerinde kuş uçuşu yazma.

30 Ara, v2-462: çevrim dışı harita birden çok bölge alır (kullanıcı "çevrim dışı haritayı da eklemeye başla" dedi). OpenFreeMap koşulları toplu indirmeyi yasaklıyor: her indirme kullanıcının başlattığı, en çok 3.000 kare ve 50 MB, 4 eş zamanlı istek; büyütme isteği gelirse kendi sunucu/paket gerekir. Yeni rota, arama ve trafik hâlâ internet ister.
Aynı sürüm: aracın park yeri kendiliğinden kaydolur (önceden yalnız Yolda ekranı açılınca dinleniyordu, işlem ölünce bağlantı kopması kaçıyordu).

31 Ara v2-474: "Ne zaman çıkayım?" (YoldaLeave, TomTom arriveAt); hatırlatmalar YoldaAlarm (AlarmManager) ile, uygulama kapalıyken de gelir. Türkçe telefonda `name().toLowerCase()` "FILL"→"fıll" yapar (YouTube ölçekleme bozuktu): hep Locale.ROOT; YoldaLocaleTest hem bunu hem Türkçesi eksik metni yakalar.

**31 Aralık (v2-478, yayında):** "Navigasyon beni uzakta gösteriyor" şikâyetinin nedeni kayıtlı adresin yanlış yere çözülmesiydi, ilk tahmin (eski konum) değildi. Artık yazıyla kaydedilen Ev/İş adresi hemen haritada açılıp "burası mı?" diye sorulur (NavFragment `checking`/`checkRow`), seçeneklerde uzaklığı yazar. Aynı sürümde: bina içinde eski konumda kalma düzeltmesi (YoldaRadar.place) ve "En kısa sıraya diz" (YoldaStopOrder).
**Uygulama:** "konum yanlış" şikâyetinde önce kayıtlı adresin nereye çözüldüğünü sor/bak.

**v2-480 (31 Ara):** Yol tarifi sürerken sesli soru ve komut (NAV_ASK / NAV_DO: "ne kadar kaldı", "başka yol var mı", "yola geç") Gemini açıkken de önce yerelde çözülür (`YoldaIntents.drive`). Tuzak: uyandırma sözü kalıbı cümle başındaki "yola"yı siler; "yola" ile başlayan yeni komut eklenirse WAKE istisnasına da yazılmalı.

31 Ara (v2-484, kullanıcı isteği): sürüşte düğmeler altta yan yana (genişte varış çubuğuyla aynı satır, dar ekranda üstünde), sıradaki radarın mesafesi sağ üstte. Düğmeleri yukarı geri taşıma. `driveLines()` testi korur.

1 Ocak (v2-503): önizlemede süre baloncuğu işaretleri örtmez: önce kendi yolunun üstünde boş nokta (`seats`), olmazsa yanı + ince çizgi, hiç yer yoksa eskisi gibi. Bilgi satırları ve camlı ayar sayfaları `YoldaRowScroll` ile kayar: en üstteyken ucu görünen satır çizilmez (satıra dokunulmaz, çizim kırpılır), ok gösterilir (v2-504: yalnız son tam satırın altında 11 dp boşluk varsa; sayfalarda yoksa solma kalır) (kullanıcının "net olmayan yerler" isteği).

**v2-509 (2 Oca):** Yeri tahmini olan adresin uyarısı ("Adres tam bulunamadı") yol bilgisinin ilk satırı (`NavFragment.doubt`); kare araç ekranında süre tek satıra iner. Öncesinde kaydırmadan görünmüyordu.
