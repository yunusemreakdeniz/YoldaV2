# yolda-youtube-layers

> YouTube sayfasında dokunma/tam ekran çalışmıyorsa bakılacak yer - video katmanı ve küçük ekrandan dönüş

28 Aralık 2026'da kullanıcı "YouTube ekranında tıklama yapılamıyor, tam ekran yapamadım" dedi. Koddan bulunan iki neden (araç günlüğüyle doğrulanmadı), v2-446'da düzeltildi:
1. Tam ekran video ana sayfadaki küçük ekrandayken tam ekran biterse video katmanı görünür dönüp sayfanın üstünde dokunuşları yutuyordu.
2. Ana sayfa uygulamanın video kipini kapatıyor, web sayfası kendini hâlâ tam ekranda sanıyordu; dönünce düğmeler yok, "tam ekran" boşa.

**Why:** tam ekran bilgisi iki yerde tutuluyor (web istemcisi ve uygulamanın video kipi); biri değişince öteki geride kalabiliyor.
**How to apply:** YoutubeFragment'taki layers()/settle() korunsun; test YoldaCarSimTest#youtubeDokunma. Şikâyet sürerse günlükte "YouTube:" satırlarını iste. İlgili: [yolda-test-fix-loop](yolda-test-fix-loop.md), [yolda-release-after-rail-test](yolda-release-after-rail-test.md).

28 Aralık (v2-446 sonrası, araç fotoğrafı 19:00): video küçük ekrana geçince duruyordu ve sayfanın başlığı görünüyordu. v2-447'de: YoutubeMediaEngine.moving() ekran değişirken duran videoyu sürdürür (kullanıcının durdurduğuna ve aramaya dokunmaz), yoldaSmall() yalnız videoyu gösterir. Test: youtubeKucukEkrandaSurer (videoyu tarayıcıda üretir; emülatör ağında gerçek YouTube oynamaz).
Ekran yoğunluğu tuzağı: Resources.getSystem() telefonun yoğunluğunu verir; araç ekranında çizgiler 2-3 kat kalın çıkar. Çizimde görünümün kendi kaynağı kullanılmalı.

28 Aralık (v2-448 sonrası): kullanıcı "ana ekranda hala YouTube videosu oynamıyor" dedi; yeniden oynatma denemeleri telefonda yetmedi. v2-449 adayı: görüntü YoldaPerch ile pencereden HİÇ ayrılmadan taşınır (detachViewFromParent/attachViewToParent); removeView/addView'a dönme. Ayrıca "oynat"a yanıt gelmezse sayfa kaldığı saniyeden yeniden açılır. Kök neden (kopunca Chromium'un videoyu durdurması) varsayım; telefonda doğrulanmadı.

**KÖK NEDEN BULUNDU (28 Ara, v2-449 günlüğü + bilgisayarda gerçek m.youtube.com denemesi):** YouTube oynatıcısı, kullanıcı dokunuşundan sonra görünen alan küçükse (440×210 ve 300×240 dp'de duruyor, 440×240'ta sürüyor) videoyu saniyede birkaç kez kendi betiğiyle duraklatıyor. Yukarıdaki "Chromium durduruyor" varsayımı yanlıştı. v2-450: YoldaPerch.mini sayfayı en az 640×330 dp yerleştirip ölçekle küçültür; sayfayı küçük alana küçültme.
**Yöntem:** emülatörde gerçek YouTube oynamıyor ama bir bilgisayarda Edge headless + CDP (mobil UA) oynuyor; YouTube davranışı böyle denenir.
