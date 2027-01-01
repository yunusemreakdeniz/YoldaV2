#!/usr/bin/env bash
# bash araclar/bekle.sh KOSU KLASOR : koşu bitene dek bekler, raporu KLASOR'e indirir, özetler (arka planda çalıştır).
# KLASOR depo dışında olsun (ör. /tmp/r1). Ekran görüntüleri KLASOR/ekranlar, arayüz denetimi KLASOR/ekranlar/rapor.txt.
R=yunusemreakdeniz/YoldaV2; A=$(cd "$(dirname "$0")" && pwd)
until c=$(gh api "repos/$R/actions/runs/$1" -q 'select(.status=="completed")|.conclusion') && [ -n "$c" ]; do sleep 30; done
echo "$1 $c"
gh run download "$1" -R $R -n fonksiyonel-test-raporu -D "$2"
for p in arac arac2; do
  gh run download "$1" -R $R -n "fonksiyonel-test-raporu-$p" -D "$2-$p" 2>/dev/null || continue
  for f in "$2-$p"/*/; do n=$(basename "$f"); mkdir -p "$2/$n"; cp -rn "$f". "$2/$n/"; done
done
grep -hE "AssertionError|TestRunner.*failed:" "$2/tam-gunluk.txt" 2>/dev/null | cut -c1-600
tail -n 1 "$2/dayaniklilik-donmalar.txt" 2>/dev/null
grep -A6 "FATAL EXCEPTION" "$2/canli-gunluk.txt" 2>/dev/null | grep -A4 "com.yolda.auto" | head -20
echo "-- boş sınıf denetimi"; python3 -I "$A/bos.py" "$2" | grep BOS || echo "boş yok"
echo "-- 0 dışında biten parçalar (raporda düşen yoksa o parça hiç koşmamıştır)"; cat "$2"/cikis-*.txt "$2"-arac*/cikis-*.txt 2>/dev/null | awk '$2!=0' | sort -u | grep . || echo "yok"
echo "-- düşen testler"; python3 -I "$A/hata.py" "$2" | cut -c1-6000
