# yolda-living-scenes

> Yolda tasarım yönü (26 Ara 2026) — kullanıcı "vaov" istiyor; her kartta canlı sahne, Liquid cam altta aynen kalır

Kullanıcı 26 Aralık 2026'da: "hiç yaratıcı değilsin, waovvv tepkisi vereceğim bir şeyler arıyordum" ve "Tüm kartlar sönük, Liquid kalacak şekilde tüm kartlar üzerinde çalışalım" dedi.

**Why:** Küçük cilalar yetmiyor; ama kendi cam görünümü bozulursa da reddediyor ([yolda-design-keep-our-look](yolda-design-keep-our-look.md)).

**How to apply:** Yeni/yenilenen kartta YoldaScene'e türün kendi hareketli sahnesini çiz (YoldaSceneTest eksik türü yakalar); Cam zemin değişmez. En çok Pano'yu kullanıyor, önce orada bak.


Aynı gün: bekleme saatini "Liquid'den uzak, gece modu belli değil" diye beğenmedi; istediği: her ekran temanın camıyla aynı dilde, durum (gece/gündüz) ekranda yazılı, bütün görünümler (Klasik, Liquid, Mercekli, metal) birbiriyle uyumlu. Onay beklemeden, durmadan iyileştirme istiyor. v2-409'da cam saat ve büyük kart çizimleri çıktı; araçta görüşü henüz gelmedi.


26 Aralık akşamı: tam ekran "canlı sahne" tasarımını "profesyonel olsun, Liquid yapıyı bozmadan entegre edelim" diyerek kodlattı. v2-411'de YoldaWorld (Temalar > Arka plan, varsayılan açık) ve üst satırda YoldaAhead yayı çıktı. Araçta görüşü bekleniyor. APK'yı testlerden önce istiyor ("Ne zaman vereceksin").


26 Aralık gece (arka plan kısmı aşağıda değişti): "Arkadaki hareketli yolu beğenmedim, Wave efektini istiyordum; bir de daha iyi kullanışlı tasarım" ve "İç sayfaları da düzenle, aşırı efor harcamanı istiyorum" dedi. İç sayfalar tek ortak camda (YoldaPane): kutu yığını yok, ince çizgiler, bir ekranda daha çok iş. "Parça parça" görünüm istemiyor.


26 Aralık 21:30 (son söz): ipek dalga "çok kötü, kasıyor, uyumlu değil". Tek Cam + gün batımı ekranını görünce "Bu iyi işte", "arka plan resmi dursun, üzerinde dalgalar olsun" dedi. **Varsayılan: duran manzara (YoldaWorld LIVE "Manzara") + üstünde akan ince dalgalar; yol akmaz.** Kullanıcı artık Tek Cam kullanıyor gibi (alt şeritte kalıcı işaret istemiyor). Hareket kesik görünmesin: kare aralığı YoldaGlow.SMOOTH (28 ms), 66 ms olmasın.


26 Aralık gece (son): asistan + uyarı + navigasyon tasarımını gösterince "Evet çok güzel, senden bu özveriyi bekliyordum, devam et, yapabileceğin tüm kartlar için değerlendir, tasarla ve uygula" dedi. Onaylanan yön: süs çizimi yerine **kartın gerçek verisi canlı gösterge olur** (YoldaLive / YoldaLiveData), veri yoksa YoldaScene çizimi kalır.


27 Aralık gece (v2-415 üstüne istekler): "Navigasyon kartı çok iyi olmuş; Radyo, TV, YouTube, Müzik öncelikli diğer tüm kartları da bu şekilde geliştirelim." Ayrıca: tam ekran "Şimdi çalıyor" elden geçsin; navigasyon varsayılan olarak Yolda'nın kendisi olsun ve telefondaki Google Haritalar yolculuğu Yolda'da da sürsün (Google bildiriminde hedef adresi yok: yalnız Ev/İş/son yerlerle eşleşirse tam rota, yoksa Haritalar'dan Paylaş → Yolda). Asistan yanıtı yüzen kutu değil, dinleme sahnesinin devamı. Kullanıcının ekran görüntülerindeki sol kenardaki mavi çubuk Yolda'nın değil (yüzen başka uygulama tutamacı).

27 Ara (gece) ek istekler: Trafik / Park / Eczane / Şarj kartında Yolda haritası + her yerde tek "Yolda / Google" seçimi (nav_own); ana ekranda ilerleme çizgisinden sarma, kapağa dokununca oynatıcı; ana ekranın üst ve alt boşluğu 12 dp. Hepsi v2-416 ile çıktı (27 Aralık 06:20, main 85c0d0ea).
APK boyutu: kullanıcı "Kısaltalım" diyerek otomatik altyazı + çeviri kitaplıklarının kaldırılmasını onayladı; v2-415 104,8 MB → v2-416 71,3 MB. Geri kalanın çoğu Vosk "Merhaba Yolda" modeli.

Kartı kenardan kenara dolduran manzaralar YoldaScenery'de: radar, namaz, akaryakıt (v2-416); hava (metal), spor stadyumu, deprem haritası (v2-417, 27 Aralık, main 4773888e). Dikey telefon hiç v5 değildir; telefon kipini sınayan araç testi setMirroring(0) ister.

v2-418 (27 Aralık, main 117f88bc): iç sayfalar saydam camda koyulaşır (YoldaOne.page), alt düğmeler kartla hizalı cam şeritte (YoldaPane.bar); dar yatık kartta açıklama çizimin solunda; spor kartında takım adları ScoreRow ile aynı boyda.

v2-419 (27 Aralık, main f3d3f46e): kullanıcı eski ikonu / açılışı beğenmedi, sunulan altı çizimden **"D cam Y"yi seçti** (iki cam kollu Y; yolda_bg / fg / fg_metal / mono, YoldaSplash). Aynı sürümde: kumanda baştan, ses hızı ayarı (varsayılan Normal = 1,35×; "çok ağır konuşuyor" demişti), kart açılır pencereleri sayfa oldu.

**v2-420 (27 Aralık 2026, main 10c47d37):** TV/Radyo/Müzik/YouTube sayfalarının zemini opak değil, ortak cam + sönen ışık (kullanıcı: "arka planla uyumlu, Liquid'e uyumlu olsun heryer"). Yeni sayfa/sahne yaparken opak zemin ve kenarda kesilen ışık olmasın; `sahneler` testi bunu denetler. TV'de alt oynatıcı çubuğu yok, duraklat üstte; şarkı kendi oynatıcımızda açılır.

**v2-421 (27 Aralık 2026, main a58a3ffca):** camların üstünden soldan sağa geçen ışık kaldırıldı. **Why:** kullanıcı "kasıntı yapıyor, olmasa da olur" dedi. **How to apply:** bütün ekranı süpüren sürekli ışık/parıltı animasyonu geri eklenmesin; akıcılık gösterişten önce gelir.
