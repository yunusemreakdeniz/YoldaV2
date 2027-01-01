#!/usr/bin/env bash
# Yolda emülatör testleri: her test sınıfı ayrı ve süre sınırlı çalışır, sonuçları hemen kaydedilir.
# Bir sınıf takılırsa yalnız o sınıf kesilir; diğerlerinin raporu, günlüğü ve ekran görüntüleri yine toplanır.
set -u
OUT=test-sonuclari
mkdir -p "$OUT"
code=0
# Donan emülatörde adb sonsuza dek bekliyordu (26 Ara: 1 saat): cihaz cevap vermiyorsa komut süreyle kesilir
alive() { [ "$(timeout 30 adb shell echo var 2>/dev/null | tr -d '\r')" = "var" ]; }
LIMIT=40; [ -n "${CLASSES:-}" ] && LIMIT=80
# Yeni açılan emülatörde Google servisleri işlemciyi doldururken ilk test 5 sn takılıp "yanıt vermiyor" ile düşüyordu
# (27 Ara): işlemci üst üste iki ölçümde yarıdan çok boşalana dek beklenir (en çok 2 dk)
cpu() { timeout 20 adb shell "head -1 /proc/stat" 2>/dev/null | tr -d '\r' | awk '{t=0; for (i=2;i<=9;i++) t+=$i; print $5+$6, t}'; }
calm=0
for i in $(seq 1 24); do
  read -r i0 t0 <<< "$(cpu)"; sleep 4; read -r i1 t1 <<< "$(cpu)"
  d=$(( ${t1:-0} - ${t0:-0} )); idle=0
  [ $d -gt 0 ] && idle=$(( (${i1:-0} - ${i0:-0}) * 100 / d ))
  if [ $idle -ge 50 ]; then calm=$((calm + 1)); else calm=0; fi
  [ $calm -ge 2 ] && break
done
echo "Emülatör hazır: işlemcinin %$idle kadarı boş ($i. ölçüm)"
adb logcat -c || true
# adb bağlantısı bir an koparsa günlük de o anda bitiyor, sonraki çökmeler görülmüyordu (1 Oca): günlük yeniden bağlanır,
# kopma sayılır; o sırada düşen sınıf bir kez daha koşar
: > "$OUT/kopma.txt"
(
  from=""
  while true; do
    adb logcat $from -v time -s YoldaTest:I YoldaUiUx:I YoldaClick:I TestRunner:I AndroidRuntime:E YoldaV2:W Yolda:I chromium:E cr_AwContents:W DEBUG:F libc:F >> "$OUT/canli-gunluk.txt" 2>&1
    echo "$(date -u +%H:%M:%S)" >> "$OUT/kopma.txt"; from="-T 1"
    timeout 60 adb wait-for-device; sleep 1
  done
) &
LOGPID=$!
# Tek sınıf istendiğinde bütün sistem günlüğü de tutulur (emülatör kapanınca geriye yalnız bu kalıyor)
[ -n "${CLASSES:-}" ] && (adb logcat -v time > "$OUT/tam-gunluk.txt" 2>&1 &)
# "Sınıf@i/n": sınıfın testleri n parçaya bölünür (tek parça süre sınırına sığmıyordu: 26 Ara; 3 parça da sınırdaydı: 27 Ara)
# Tam koşu iki emülatörde (PART): araç ekranı testleri bir yanda, kalan sınıflar ve dayanıklılık öbür yanda
# 31 Ara: 5 parçadan biri 40 dakikaya sığmadı; 8 parça, iki emülatörde
CAR="YoldaCarSimTest@0/8 YoldaCarSimTest@1/8 YoldaCarSimTest@2/8 YoldaCarSimTest@3/8"
CAR2="YoldaCarSimTest@4/8 YoldaCarSimTest@5/8 YoldaCarSimTest@6/8 YoldaCarSimTest@7/8 YoldaAtoZTest"
REST="YoldaRemoteTest YoldaIconUiTest YoldaMapHandTest YoldaWakeTest YoldaFunctionalTest YoldaPlaybackTest YoldaMusicTest YoldaOfflineTest YoldaTelefonTest YoldaGestureTest YoldaPharmacyTest YoldaUiUxTest YoldaClickAllTest YoldaStabilityTest"  # YoldaLiquidUiTest ayrı koşulur (-f classes=YoldaLiquidUiTest): süre sınırı
case "${PART:-}" in arac) ALL=$CAR;; arac2) ALL=$CAR2;; genel) ALL=$REST;; *) ALL="$CAR $CAR2 $REST";; esac
again=""
set -- ${CLASSES:-$ALL} # CLASSES verilirse yalnız onlar (hata ayıklarken hızlı)
while [ $# -gt 0 ]; do
  c=$1; whole=$1; shift
  drops=$(wc -l < "$OUT/kopma.txt")
  echo "=== $c başlıyor $(date -u +%H:%M:%S)"
  # -k: TERM ile kapanmazsa 30 sn sonra KILL (Gradle bazen TERM'i yutup takılı kalıyordu)
  # Tek tek istenen sınıflar (ör. YoldaLiquidUiTest) uzun olabilir; tam koşuda sınıf başına 25 dk
  part=""; t=$c
  case "$c" in *@*) t=${c%%@*}; p=${c#*@}; c="$t-$((${p%/*} + 1))"
    part="-Pandroid.testInstrumentationRunnerArguments.numShards=${p#*/} -Pandroid.testInstrumentationRunnerArguments.shardIndex=${p%/*}";;
  esac
  timeout -k 30s ${LIMIT}m ./gradlew fermata:connectedAutoDebugAndroidTest $GRADLE_ARGS \
    -Pandroid.testInstrumentationRunnerArguments.class=me.aap.fermata.ui.fragment.$t $part &
  gp=$!
  # Uygulama çökerse test süreci de ölür; Gradle bunu bazen fark etmeyip süre sınırına dek bekliyordu ve çökme
  # "süre doldu" gibi görünüyordu. Çökmeden 90 sn sonra sınıf hâlâ sürüyorsa kesilir ve çökme yazılır.
  own() { grep -c "Process: com.yolda.auto" "$OUT/canli-gunluk.txt" || true; }
  base=$(own); seen=0; crashed=0
  while kill -0 $gp 2>/dev/null; do
    sleep 10
    if [ "$(own)" -gt "$base" ]; then
      seen=$((seen + 1))
      if [ $seen -ge 9 ]; then kill $gp 2>/dev/null; break; fi
    fi
  done
  wait $gp; rc=$?
  if [ "$(own)" -gt "$base" ]; then
    crashed=1; [ $rc -eq 0 ] && rc=1
    echo "!!! $c sırasında Yolda ÇÖKTÜ:"
    grep -A25 "Process: com.yolda.auto" "$OUT/canli-gunluk.txt" | tail -60 | tee -a "$OUT/cokmeler.txt"
  fi
  if [ -f "$OUT/tam-gunluk.txt" ] && grep "ANR in com.yolda.auto" "$OUT/tam-gunluk.txt" | tail -3 | cut -c1-300 | grep .; then echo "!!! Yukarıdaki satır: Yolda YANIT VERMEDİ (ANR)"; fi
  echo "=== $c bitti: çıkış $rc $(date -u +%H:%M:%S)"
  if [ $rc -ne 0 ] && [ $crashed -eq 0 ] && [ "$(wc -l < "$OUT/kopma.txt")" -gt "$drops" ] && [[ " $again " != *" $whole "* ]]; then
    echo "!!! $c sırasında adb bağlantısı koptu: sınıf bir kez daha koşacak"
    again="$again $whole"; set -- "$whole" "$@"; rc=0
  fi
  echo "$c $rc" >> "$OUT/cikis-${PART:-tek}.txt" # derleme yarıda kalırsa rapor klasörü hiç oluşmuyordu: bekle.sh buradan söyler
  [ $rc -ne 0 ] && code=1
  mkdir -p "$OUT/$c"
  cp -r fermata/build/reports/androidTests/. "$OUT/$c/" 2>/dev/null || true
  if [ $rc -eq 124 ] || [ $rc -eq 137 ] || [ $rc -eq 143 ] || [ $crashed -eq 1 ]; then
    [ $crashed -eq 0 ] && echo "!!! $c süre sınırında kesildi: ana iş parçacığı yığını"
    timeout 30 adb shell "kill -3 \$(pidof com.yolda.auto.debug)" || true
    sleep 3
    timeout 60 adb shell "cat /data/anr/traces.txt 2>/dev/null; ls /data/anr" > "$OUT/$c/takilma.txt" 2>&1 || true
    timeout 60 adb logcat -d -b main | grep -A40 '"main"' | head -80 >> "$OUT/$c/takilma.txt" || true
    # takılan sınıf sonrakileri bekletmesin: cihazdaki test ve uygulama süreçleri ile Gradle durdurulur
    timeout 30 adb shell am force-stop com.yolda.auto.debug.test || true
    timeout 30 adb shell am force-stop com.yolda.auto.debug || true
    ./gradlew --stop >/dev/null 2>&1 || true
  fi
  # Yarıda kesilen sınıf araç ekranı ölçüsünü bırakıyordu, sonraki sınıfın telefon testleri düşüyordu (26 Ara)
  for s in "wm size reset" "wm density reset" "settings put system font_scale 1.0"; do timeout 30 adb shell $s >/dev/null 2>&1 || true; done
  # Emülatörün kendisi çöktüyse sonraki sınıflar olmayan cihazı süre sınırına dek bekliyordu: hemen bitir
  if ! alive; then
    sleep 20
    if ! alive; then
      echo "!!! EMÜLATÖR ÖLDÜ ($c sonrası): kalan testler koşmadı" | tee "$OUT/emulator-oldu.txt"
      kill $LOGPID 2>/dev/null || true
      exit 1
    fi
  fi
done
# ---- Dayanıklılık: binlerce rastgele dokunuş, kaydırma, tuş; çökme ya da donma (ANR) aranır ----
PKG=com.yolda.auto.debug
# Tüm eklentiler içinde tek APK (kullanıcıya verilenle aynı yapı); yalnız ana parça eklentisiz çöker
APK=$(ls fermata/build/outputs/apk_from_bundle/autoDebug/*.apk 2>/dev/null | head -1)
echo "Dayanıklılık APK: $APK"
if [ -n "$APK" ] && [[ "${PART:-}" != arac* ]]; then
  echo "=== Dayanıklılık testi başlıyor $(date -u +%H:%M:%S)"
  adb uninstall $PKG >/dev/null 2>&1 || true
  adb install -r -g "$APK" || true
  adb shell monkey -p $PKG -c android.intent.category.LAUNCHER 1 >/dev/null 2>&1; sleep 6
  adb logcat -c || true
  for seed in 11 29 47; do
    timeout 10m adb shell monkey -p $PKG -s $seed --throttle 120 --pct-syskeys 0 --pct-appswitch 3 \
      --ignore-crashes --ignore-timeouts --ignore-security-exceptions \
      --pct-touch 45 --pct-motion 25 --pct-nav 10 --pct-majornav 10 -v 2500 > "$OUT/dayaniklilik-$seed.txt" 2>&1
    echo "tohum $seed: çıkış $? · $(grep -c 'CRASH' "$OUT/dayaniklilik-$seed.txt") çökme · $(grep -c 'NOT RESPONDING' "$OUT/dayaniklilik-$seed.txt") donma"
    timeout 30 adb shell am force-stop $PKG || true
    if ! alive && { sleep 20; ! alive; }; then
      echo "!!! EMÜLATÖR DONDU (dayanıklılık, tohum $seed): kalan tohumlar koşmadı" | tee "$OUT/emulator-oldu.txt"
      break
    fi
  done
  timeout 120 adb logcat -d -v time > "$OUT/dayaniklilik-gunluk.txt" 2>&1 || true
  # Yalnız Yolda'nın kendi çökmeleri ve donmaları sayılır
  awk '/FATAL EXCEPTION/{f=1} f{print} /^$/{f=0}' "$OUT/dayaniklilik-gunluk.txt" | head -300 > "$OUT/dayaniklilik-cokmeler.txt"
  crashes=$(grep -c "Process: $PKG" "$OUT/dayaniklilik-cokmeler.txt" || true)
  # Donma: Yolda'nınki (ActivityManager "ANR in"), her biri bir kez. Emülatörün ses sunucusu (AudioFlinger) son 15
  # sn içinde çöktüyse ortam kaynaklı sayılır (ses çağrıları sunucu yeniden kalkana kadar bekler); ayrıca raporlanır.
  # Ana iş parçacığı çizimi beklerken çizim iş parçacığı WebView'ün ekran kartı sürecini bekliyorsa (YouTube ilk açılırken
  # öykünmüş ekran kartı gölgelendiricileri saniyelerce derliyor) o da ortam kaynaklıdır: yığından bakılır.
  timeout 30 adb root >/dev/null 2>&1 && sleep 2 && timeout 120 adb pull /data/anr "$OUT/anr" >/dev/null 2>&1 || true
  python3 - "$OUT/dayaniklilik-gunluk.txt" "$PKG" "$OUT/anr" > "$OUT/dayaniklilik-donmalar.txt" <<'PYX'
import glob, os, re, sys
from datetime import datetime
log, pkg, anrdir = sys.argv[1:4]
def ts(l):
    try: return datetime.strptime('2024-' + l[:18], '%Y-%m-%d %H:%M:%S.%f')
    except Exception: return None
deaths, anrs = [], []
for l in open(log, encoding='utf-8', errors='replace'):
    if 'AudioFlinger server died' in l or 'AudioPolicyService server died' in l:
        t = ts(l)
        if t: deaths.append(t)
    if ('E/ActivityManager' in l) and ('ANR in ' + pkg) in l:
        t = ts(l)
        if t: anrs.append(t)
def thread(t, name):
    m = re.search(r'^"' + name + r'" .*?(?=^\s*$)', t, re.M | re.S)
    return m.group(0) if m else ''
def webview(t):
    """Donma anının yığını: WebView'ün ilk çizimi mi bekleniyordu?"""
    for f in glob.glob(os.path.join(anrdir, 'anr_*')):
        m = re.search(r'anr_\d{4}-(\d\d-\d\d)-(\d\d)-(\d\d)-(\d\d)', f)
        if not m: continue
        at = ts('%s %s:%s:%s.000' % m.groups())
        if at is None or abs((t - at).total_seconds()) > 15: continue
        s = open(f, encoding='utf-8', errors='replace').read()
        i = s.find('Cmd line: ' + pkg)
        if i < 0: continue
        s = s[i:].split('\n----- end ')[0]
        if 'HardwareRenderer.n' in thread(s, 'main') and re.search('TrichromeLibrary|libmonochrome|libwebviewchromium', thread(s, 'RenderThread')):
            return True
    return False
own = env = 0
for t in anrs:
    if any(0 <= (t - d).total_seconds() <= 15 for d in deaths):
        env += 1; print('ortam (ses)', t)
    elif webview(t):
        env += 1; print('ortam (WebView çizimi)', t)
    else:
        own += 1; print('yolda', t)
print('SAYI', own, env)
PYX
  anrs=$(awk '/^SAYI/{print $2}' "$OUT/dayaniklilik-donmalar.txt")
  envanr=$(awk '/^SAYI/{print $3}' "$OUT/dayaniklilik-donmalar.txt")
  echo "=== Dayanıklılık bitti: Yolda çökmesi $crashes, donma $anrs (ortam kaynaklı: ${envanr:-0})"
  if [ "${crashes:-0}" -gt 0 ] || [ "${anrs:-0}" -gt 0 ]; then
    code=1
    echo "--- Dayanıklılık çökme yığınları"
    grep -B2 -A40 "Process: $PKG" "$OUT/dayaniklilik-cokmeler.txt" | head -150
  fi
fi
kill $LOGPID 2>/dev/null || true
mkdir -p "$OUT/ekranlar"
timeout 300 adb pull /data/local/tmp/yolda-ui/. "$OUT/ekranlar/" || true
echo "--- Yolda günlük satırları"
grep -E "YoldaTest|YoldaUiUx|YoldaClick|AndroidRuntime" "$OUT/canli-gunluk.txt" | tail -150
ls "$OUT/ekranlar" | head -80
[ -f "$OUT/emulator-oldu.txt" ] && code=1
exit $code
