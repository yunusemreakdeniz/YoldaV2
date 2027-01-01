#!/usr/bin/env bash
# bash araclar/surum.sh 497 : sürümün APK'sını bekler; "DOGRU <sha> <bağlantı>" yazarsa bağlantı verilebilir
R=yunusemreakdeniz/YoldaV2
for i in $(seq 100); do
  x=$(gh api "repos/$R/releases/tags/v2-$1" -q 'select(.assets|length>0)|.target_commitish+" "+.assets[0].browser_download_url' 2>/dev/null)
  case "$x" in *" https://github.com/"*) break;; esac; x=""; sleep 20
done
m=$(gh api "repos/$R/commits/main" -q .sha)
[ -n "$x" ] && [ "${x%% *}" = "$m" ] && echo "DOGRU $x" || echo "UYUSMUYOR $x main=$m"
gh run list -b main -R $R -L 2 --json databaseId,workflowName,headSha
