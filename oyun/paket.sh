# oyunu tek dosyaya toplar ve uygulamanın assets klasörüne koyar
D=/d/MyRepo/YoldaV2/fermata/src/main/assets/oyun; mkdir -p $D/v
W=$(cygpath -m "$D"); A=$(cygpath -m "$PWD/lib/package")
node_modules/.bin/esbuild src/arayuz.js --bundle --minify --format=esm --target=chrome90 --charset=utf8 --legal-comments=none --alias:three=$A/build/three.module.min.js --alias:three/addons=$A/examples/jsm --outfile=$W/oyun.js 2>&1 | tail -3
node_modules/.bin/esbuild src/stil.css --target=chrome90 --minify --charset=utf8 --outfile=$W/stil.css 2>&1 | tail -1
cat > $D/index.html <<'H'
<!doctype html><html lang="tr"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1,viewport-fit=cover,user-scalable=no"><title>Yolda Oyun</title><link rel="stylesheet" href="stil.css"></head><body><div id="o"></div><div id="ui"></div>
<script>window.VARLIK="v/"</script><script type="module" src="oyun.js"></script></body></html>
H
rm -f "${D:?}"/v/*; cp varlik/*.webp varlik/araba.bin $D/v/
cat > $D/KAYNAKLAR.txt <<'H'
Oyunun kaynakları
- "2023 Toyota Corolla Hybrid" (araba.bin) — tonielpro520, CC BY 4.0, https://sketchfab.com/3d-models/2023-toyota-corolla-hybrid-cd2f6b34664442ad906a40bd00136881 (sadeleştirildi, malzemeleri yenilendi; ön tampon, ızgara ve farlar yeniden çizildi). Yolda'nın Sürüş ve Yolculuklar kartlarındaki gri araba da bu modelin görüntüsüdür
- three.js — MIT, © three.js authors
- meshoptimizer — MIT, © Arseny Kapoulkine
- Ağaç, ot, zemin ve gökyüzü görselleri — Poly Haven, CC0
- Simgeler — Material Symbols Rounded, Google, Apache 2.0; selektör simgesi Material Design Icons, Pictogrammers, Apache 2.0
Oyunun kendi kodu Yolda ile aynı lisanstadır (GPLv3).
H
du -cb $D/* $D/v/* | tail -1; ls -la $D
