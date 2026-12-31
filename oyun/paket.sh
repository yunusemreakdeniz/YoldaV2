# oyunu ve atölyeyi paketler, uygulamanın assets klasörüne koyar (three.js ikisinin ortak dosyasında)
D=/d/MyRepo/YoldaV2/fermata/src/main/assets/oyun; mkdir -p $D/v
W=$(cygpath -m "$D"); A=$(cygpath -m "$PWD/lib/package"); N=$(cygpath -m "$PWD/node_modules/meshoptimizer/meshopt_simplifier.js")
rm -f "${D:?}"/ortak-*.js
node_modules/.bin/esbuild oyun=src/arayuz.js atolye=src/atolye.js --bundle --splitting --chunk-names=ortak-[hash] --minify --format=esm --target=chrome90 --charset=utf8 --legal-comments=none --alias:three=$A/build/three.module.min.js --alias:three/addons=$A/examples/jsm --alias:meshopt-sade=$N --outdir=$W 2>&1 | tail -8
node_modules/.bin/esbuild src/stil.css --target=chrome90 --minify --charset=utf8 --outfile=$W/stil.css 2>&1 | tail -1
cp src/atolye.html $D/atolye.html
cat > $D/index.html <<'I'
<!doctype html><html lang="tr"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1,viewport-fit=cover,user-scalable=no"><title>Yolda Oyun</title><link rel="stylesheet" href="stil.css"></head><body><div id="o"></div><div id="ui"></div>
<script>window.VARLIK="v/"</script><script type="module" src="oyun.js"></script></body></html>
I
rm -f "${D:?}"/v/*; cp varlik/*.webp varlik/araba.bin $D/v/
cat > $D/KAYNAKLAR.txt <<'I'
Oyunun kaynakları
- "2023 Toyota Corolla Hybrid" (araba.bin) — tonielpro520, CC BY 4.0, https://sketchfab.com/3d-models/2023-toyota-corolla-hybrid-cd2f6b34664442ad906a40bd00136881 (sadeleştirildi, malzemeleri yenilendi; ön tampon, ızgara ve farlar yeniden çizildi). Yolda'nın Sürüş ve Yolculuklar kartlarındaki gri araba da bu modelin görüntüsüdür
- three.js — MIT, © three.js authors
- meshoptimizer — MIT, © Arseny Kapoulkine
- Ağaç, ot, zemin ve gökyüzü görselleri — Poly Haven, CC0
- Simgeler — Material Symbols Rounded, Google, Apache 2.0; selektör simgesi Material Design Icons, Pictogrammers, Apache 2.0
Oyunun kendi kodu Yolda ile aynı lisanstadır (GPLv3).
I
du -cb $D/* $D/v/* | tail -1; ls -la $D
