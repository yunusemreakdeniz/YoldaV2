#!/usr/bin/env bash
# bash araclar/ci.sh "commit mesajı" "SINIF#metot SINIF2"
# Değişiklikleri tasarim dalına gönderir, emülatör testini başlatır, derleme ve birim testini bekler (5-8 dk).
# Son satırlar: koşu kimliği ve "birim success". Derleme hatasında hata satırlarını yazar. Sınıf boşsa hepsi koşar.
# IMZA: commit sonuna eklenecek satır (oturumun verdiği).
R=yunusemreakdeniz/YoldaV2; cd "$(git rev-parse --show-toplevel)" || exit 1
T=${TMPDIR:-/tmp}
git add -A && git commit -qm "$1

${IMZA:-Co-Authored-By: Claude Code <noreply@anthropic.com>}"
git push -q origin HEAD:tasarim || exit 1
gh workflow run tests.yml --ref tasarim -R $R -f classes="$2"; sleep 15
ID=$(gh run list -w tests.yml -R $R -b tasarim -L 1 --json databaseId -q '.[0].databaseId'); echo "$ID"
for i in $(seq 60); do
  c=$(gh api "repos/$R/actions/runs/$ID/jobs" -q '.jobs[]|select(.name=="birim" and .status=="completed")|.conclusion'); [ -n "$c" ] && break; sleep 15
done
echo "birim $c"
if [ "$c" != success ]; then
  J=$(gh api "repos/$R/actions/runs/$ID/jobs" -q '.jobs[]|select(.name=="birim")|.id')
  gh api "repos/$R/actions/jobs/$J/logs" > "$T/birim.log"
  grep -E " error: |FAILED|  symbol:|  location:|Test.*Exception|AssertionError" -A2 "$T/birim.log" | cut -c30-260 | head -70
fi
