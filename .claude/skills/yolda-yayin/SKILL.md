---
name: yolda-yayin
description: Yolda'yı test et, hataları düzelt ve yeni v2-NNN APK sürümünü yayınla. "Test et", "yayınla", "sürüm çıkar", "sürüm nerde" denince ya da bir iş bitince kullan.
---

# Yolda test → düzelt → yayın

Tüm yazışma Türkçe. Force push yok. Derleme yalnız GitHub Actions'ta.

## 1. Gönder ve derle
```bash
git checkout tasarim && git pull -q --ff-only origin tasarim   # oturum başında
bash araclar/ci.sh "feat(yolda): ..." "YoldaRemoteTest YoldaCarSimTest#solSutunHepVar YoldaCarSimTest#tekCam"
```
- Sınıf adları kısa, boşlukla ayrılır; `Sinif#metot` olur. Liste `.github/scripts/android-tests.sh` içinde; yeni sınıf
  oraya da eklenir. Komut 5-8 dakika sürer: süre sınırını 10 dakika ver ya da arka planda çalıştır.
- `tasarim` koşuları sıraya girer: yerine yenisi gelen kendi koşunu `gh run cancel KIMLIK` ile durdurabilirsin.

## 2. Emülatör sonucu
```bash
bash araclar/bekle.sh KIMLIK /tmp/r1      # arka planda; kısa test ~20-40 dk, tam koşu ~1,5-2 saat
```
- Düşen testler, çökme ve donmalar özetin içinde. Kesin günlük: `/tmp/r1/canli-gunluk.txt`.
- **Değişen ekranların görüntülerini (`/tmp/r1/ekranlar/*.png`) aç ve gerçekten incele**: kesik yazı, taşma, üst üste
  binme, boş alan, 48 dp altı dokunma alanı. Çok resim varsa `araclar/grid.py` ile topla.
- Ağ yüzünden atlanan (Assume) testler hata değildir. Hata varsa düzelt, 1. adıma dön.

## 3. Yayınla
```bash
git fetch -q origin; h=$(git rev-parse HEAD)
git merge-base --is-ancestor origin/main $h && git push origin $h:refs/heads/main
bash araclar/surum.sh NNN                 # NNN: son sürüm + 1
```
- Denenen koşunun commit'i yayınlananla aynı olmalı (arada yalnız belge değiştiyse sorun değil).
- **Bağlantıyı ancak "DOGRU" yazarsa ver.** Yanında kısa Türkçe özet: ne değişti, neyi arabada denemeli, ne denenmedi.
- main'e gönderim tam testi kendiliğinden başlatır; sonucuna sonra bakılır, bulgular sıradaki sürümde düzeltilir.

## 4. Kayıt
- Sürümden önce `YoldaNews.java` notu. Sonra `CLAUDE.md` "Son durum" ve yeni karar varsa `docs/notlar/`.

## GitHub erişimi
Bulut oturumunda `gh` kuruludur. `gh pr` / `gh issue` gibi GraphQL kullanan komutlar engellenebilir; yerine `gh api`.
Rapor inmiyorsa ortamın ağ erişimi kısıtlıdır: kullanıcıdan ortam ayarında "Full" seçmesini iste.
