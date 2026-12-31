import * as T from 'three';
import {GLTFLoader} from 'three/addons/loaders/GLTFLoader.js';
import {mergeVertices} from 'three/addons/utils/BufferGeometryUtils.js';
import {MeshoptDecoder} from './meshopt.js';
import {MeshoptSimplifier} from 'meshopt-sade';
// Atölye: kullanıcının kendi arabası (GLB). Yere oturtur, önünü ve boyunu düzeltir, ışıklarının yerini alır; sonra Arabam'ın
// bütün görünümlerini çeker ve oyun için hafif bir kopya çıkarır. Sayfa yalnız uygulamanın içinde çalışır, ağa çıkmaz.
const Q = Object.fromEntries(new URLSearchParams(location.search)), B = window.Atolye, V3 = T.Vector3, haber = o => { const s = JSON.stringify(o); B ? B.olay(s) : console.log('OLAY ' + s.slice(0, 600)); };
const cl = T.MathUtils.clamp, el = document.getElementById('o'), RENK = (Q.renkler || '737980,dde0e3,0b0c0f,7a0f18,1f4f86').split(',');
const AD = {
	teker: /wheel|tire|tyre|teker|lastik|jant|pneu|roda(?!p)|rueda|felge|reifen|(^|[^a-z])(rim|disk|disc|rotor)s?([^a-z]|$)/i, tekerdegil: /steer|direksiyon|volan|spare|stepne|arch|well|house|fender/i,
	far: /head.?_?l(ight|amp)|front.?_?l(ight|amp)|(^|[^a-z])far(lar)?([^a-z]|$)|phare|scheinwerfer|farol|faro_?del|low.?beam|high.?beam/i,
	stop: /tail.?_?l(ight|amp)|brake.?_?l(ight|amp)|rear.?_?l(ight|amp)|back.?_?l(ight|amp)|stop.?_?l(ight|amp)|(^|[^a-z])stop(lar)?([^a-z]|$)|lanterna|r(ü|ue?)ckl/i,
	boya: /paint|boya|karosser|lack(?!l)|pintura|carroc|kaporta|gövde|govde|(^|[^a-z])(body|coat|exterior)([^a-z]|$)|car_?body/i, boyadegil: /glass|cam([^a-z]|$)|window|interior|trim|black|chrome|wheel|light|lamp|plastic|rubber|mirror|brake|caliper/i,
	yer: /ground|floor|zemin|plane|platform|backdrop|studio|shadow|stage/i,
};

const ren = new T.WebGLRenderer({antialias: true, alpha: true, powerPreference: 'high-performance'});
const DPR = Math.min(2, devicePixelRatio || 1); ren.setPixelRatio(DPR); ren.setClearColor(0, 0); ren.toneMapping = T.ACESFilmicToneMapping; el.append(ren.domElement);
ren.domElement.addEventListener('webglcontextlost', () => haber({e: 'hata', m: 'bellek'}));
const sc = new T.Scene(), cam = new T.PerspectiveCamera(24, 1, .1, 80), araba = new T.Group(); sc.add(araba);

/** Stüdyo: tavanda ışık çizgileri, yanlarda paneller. Gece: yalnız arkadan ve tepeden kenar ışığı. */
function studyo(gece) {
	const es = new T.Scene(), m = (x, y, z, w, h, k) => { const o = new T.Mesh(new T.PlaneGeometry(w, h), new T.MeshBasicMaterial({color: new T.Color(k, k, k), side: T.DoubleSide})); o.position.set(x, y, z); o.lookAt(0, .6, 0); es.add(o); };
	if (gece) { es.background = new T.Color(0, 0, 0); m(0, 4.8, -5, 9, .5, 9); m(-7, 2.2, -4, .6, 5, 8); m(7, 2.2, -4, .6, 5, 8); m(0, 6, 0, .16, 9, 5); }
	else { es.background = new T.Color(.05, .055, .065); for (let i = -2; i <= 2; i++) m(i * 1.7, 4.6, 0, .3, 11, 9); m(-7, 1.6, 1, 1, 8, 6); m(7, 1.6, 1, 1, 8, 6); m(0, 2.6, 9, 8, 1, 4); m(0, 2.2, -9, 12, .8, 4); }
	const pm = new T.PMREMGenerator(ren), t = pm.fromScene(es, .01).texture; pm.dispose(); es.traverse(o => { o.geometry?.dispose(); o.material?.dispose(); }); return t;
}
const gun = studyo(0), gece = studyo(1), isik = new T.DirectionalLight(0xffffff, 1.4); isik.position.set(-3, 6, 4); sc.add(isik); sc.environment = gun;
const vurgu = new T.Color('#' + (Q.renk || '8fc4ff')), halka = new T.Mesh(new T.RingGeometry(.985, 1, 160).rotateX(-Math.PI / 2), new T.MeshBasicMaterial({color: vurgu, transparent: true, opacity: .9, toneMapped: false, side: T.DoubleSide})); sc.add(halka);
const golge = (() => { const c = document.createElement('canvas'); c.width = 128; c.height = 256; const x = c.getContext('2d'), g = x.createRadialGradient(64, 64, 6, 64, 64, 63); g.addColorStop(0, 'rgba(0,0,0,.95)'); g.addColorStop(.62, 'rgba(0,0,0,.72)'); g.addColorStop(1, 'rgba(0,0,0,0)'); x.scale(1, 2); x.fillStyle = g; x.fillRect(0, 0, 128, 128); const m = new T.Mesh(new T.PlaneGeometry(1, 1).rotateX(-Math.PI / 2), new T.MeshBasicMaterial({map: new T.CanvasTexture(c), transparent: true, depthWrite: false})); m.position.y = .004; m.renderOrder = -1; return m; })(); sc.add(golge);

let kok = null, ham = null, D = {cevir: 0, boy: 4.4, far: [], stop: []}, bilgi = {}, boyalar = [], olcu = new V3(1.8, 1.45, 4.4), adim = 1, mesgul = 0;

/** Dosyayı okur; eski "specular-glossiness" malzemelerini bugünkülere çevirir (Sketchfab indirmelerinde sık). */
function duzelt(buf) {
	const d = new DataView(buf); if (d.byteLength < 20 || d.getUint32(0, true) !== 0x46546c67) throw new Error('GLB değil');
	const n = d.getUint32(12, true), J = JSON.parse(new TextDecoder().decode(new Uint8Array(buf, 20, n))), gerek = J.extensionsRequired || [];
	if (gerek.includes('KHR_draco_mesh_compression')) throw new Error('draco'); if (gerek.includes('KHR_texture_basisu')) throw new Error('ktx');
	const SG = 'KHR_materials_pbrSpecularGlossiness'; let var_ = 0;
	for (const m of J.materials || []) { const s = m.extensions?.[SG]; if (!s) continue; var_ = 1; const p = s.specularFactor || [1, 1, 1], k = Math.max(...p), g = s.glossinessFactor ?? 1, c = s.diffuseFactor || [1, 1, 1, 1], koyu = Math.max(c[0], c[1], c[2]) < .06 && k > .45 && !s.diffuseTexture; m.pbrMetallicRoughness = {baseColorFactor: koyu ? [...p, c[3]] : c, metallicFactor: koyu ? 1 : 0, roughnessFactor: cl(1 - g, .04, 1), ...(s.diffuseTexture ? {baseColorTexture: s.diffuseTexture} : {})}; delete m.extensions[SG]; }
	if (!var_) return buf;
	for (const k of ['extensionsUsed', 'extensionsRequired']) if (J[k]) { J[k] = J[k].filter(x => x !== SG); if (!J[k].length) delete J[k]; }
	let j = new TextEncoder().encode(JSON.stringify(J)); const L = Math.ceil(j.length / 4) * 4, bin = new Uint8Array(buf, 20 + n), o = new Uint8Array(20 + L + bin.length).fill(32, 20, 20 + L), v = new DataView(o.buffer); o.set(j, 20); o.set(bin, 20 + L);
	v.setUint32(0, 0x46546c67, true); v.setUint32(4, 2, true); v.setUint32(8, o.length, true); v.setUint32(12, L, true); v.setUint32(16, 0x4e4f534a, true); return o.buffer;
}

/** Kaplamalar sırayla açılıp küçültülür: hepsi birden açılırsa telefonun belleği yetmez. */
function kaplamalar(p) {
	let sira = Promise.resolve(); const hazir = {}, enb = Math.min(2048, ren.capabilities.maxTextureSize);
	p.loadImageSource = i => hazir[i] ? hazir[i].then(t => t.clone()) : hazir[i] = sira = sira.catch(() => 0).then(async () => {
		const s = p.json.images[i]; let b = null; if (s.bufferView !== undefined) b = new Blob([await p.getDependency('bufferView', s.bufferView)], {type: s.mimeType}); else if (/^data:/.test(s.uri || '')) b = await (await fetch(s.uri)).blob(); else throw new Error('eksik');
		let im = await createImageBitmap(b, {colorSpaceConversion: 'none', premultiplyAlpha: 'none'}); const k = enb / Math.max(im.width, im.height);
		if (k < 1) { const y = await createImageBitmap(im, {resizeWidth: Math.round(im.width * k), resizeHeight: Math.round(im.height * k), resizeQuality: 'medium'}); im.close(); im = y; }
		const t = new T.Texture(im); t.needsUpdate = true; t.userData.mimeType = s.mimeType; return t;
	}); return {name: 'YOLDA_KAPLAMA'};
}

const adlar = (m, ust) => { let s = m.name || ''; if (ust) for (let p = m.parent, i = 0; p && p !== kok && i < 4; p = p.parent, i++) s += ' ' + (p.name || ''); return s; };
const kutu = o => new T.Box3().setFromObject(o, true);

async function yukle(u) {
	const y = await fetch(u); if (!y.ok) throw new Error('dosya'); const buf = duzelt(await y.arrayBuffer()); await MeshoptDecoder.ready;
	const l = new GLTFLoader(); l.setMeshoptDecoder(MeshoptDecoder); l.register(kaplamalar); const g = await l.parseAsync(buf, ''); kok = g.scene; if (!kok) throw new Error('sahne');
	const sil = [], M = []; kok.traverse(o => { if (o.isLight || o.isCamera || o.isLine || o.isPoints || o.isSprite) sil.push(o); else if (o.isMesh && o.visible) M.push(o); }); sil.forEach(o => o.removeFromParent()); if (!M.length) throw new Error('bos');
	kok.updateMatrixWorld(true);
	// arabanın altındaki zemin levhası sayılmasın: çok ince ve ötekilerden geniş
	const K = M.map(m => [m, kutu(m)]); if (M.length > 1) for (const [m, b] of K) { const s = b.getSize(new V3()), d = [s.x, s.y, s.z].sort((a, b) => a - b), r = new T.Box3(); for (const [n, c] of K) if (n !== m && n.parent) r.union(c); const t = r.getSize(new V3()), e = Math.max(t.x, t.y, t.z); if (d[0] < d[2] * .02 && (d[2] > e * 1.12 || AD.yer.test(adlar(m) + ' ' + m.material.name) && d[2] > e * .9)) m.removeFromParent(); }
	const T_ = new Set(); let uc = 0;
	kok.traverse(o => { if (!o.isMesh) return; uc += (o.geometry.index || o.geometry.attributes.position).count / 3 * (o.isInstancedMesh ? o.count : 1); if (!o.geometry.attributes.normal) o.geometry.computeVertexNormals(); o.frustumCulled = false; [].concat(o.material).forEach(m => T_.add(m)); });
	for (const m of T_) { if (m.transmission > 0) { m.transmission = 0; m.transparent = true; m.opacity = Math.min(m.opacity, .42); m.depthWrite = false; } if (m.envMapIntensity !== undefined) m.envMapIntensity = 1; }
	bilgi.ucgen = uc | 0; ham = kok; araba.add(kok); yerlestir(); incele();
}

/** Uzun eksen boydur, en alt nokta yere oturur, araba ortalanır. Yan yatmış dosya (z yukarı) kaldırılır. */
function yerlestir() {
	kok.rotation.set(0, 0, 0); kok.position.set(0, 0, 0); kok.scale.setScalar(1); araba.rotation.set(0, 0, 0); araba.updateMatrixWorld(true); let b = kutu(kok), s = b.getSize(new V3());
	if (s.y > 1.25 * Math.min(s.x, s.z)) { kok.rotation.x = -Math.PI / 2; araba.updateMatrixWorld(true); b = kutu(kok); s = b.getSize(new V3()); }
	const don = new T.Group(); don.add(kok); araba.add(don); if (s.x > s.z) { don.rotation.y = Math.PI / 2; araba.updateMatrixWorld(true); b = kutu(don); s = b.getSize(new V3()); }
	D.boy = s.z >= 2.6 && s.z <= 6.8 ? Math.round(s.z * 10) / 10 : 4.4; bilgi.ham = s.z; bilgi.don = don; const o = b.getCenter(new V3()); don.position.set(-o.x, -b.min.y, -o.z); boyla();
}
function boyla() { const k = D.boy / bilgi.ham; bilgi.don.parent.scale.setScalar(k); araba.rotation.y = 0; araba.updateMatrixWorld(true); kutu(araba).getSize(olcu); araba.rotation.y = D.cevir ? Math.PI : 0; araba.updateMatrixWorld(true); }

/** Üçgenler arabanın kendi uzayında (önü +z), malzeme malzeme. */
function parcala() {
	const P = [], ters = new T.Matrix4(), v = new V3(), nm = new T.Matrix3(), n = new V3(); araba.updateMatrixWorld(true); const y = new T.Matrix4().makeRotationY(D.cevir ? Math.PI : 0), olc = new T.Matrix4().makeScale(araba.scale.x, araba.scale.x, araba.scale.x); ters.copy(araba.matrixWorld).invert().premultiply(olc).premultiply(y);
	araba.traverse(m => {
		if (!m.isMesh) return; let g = m.geometry; if (!g.index) { try { g = mergeVertices(g, 1e-5); } catch { g = g.clone(); g.setIndex([...Array(g.attributes.position.count).keys()]); } }
		const A = g.attributes, ix = g.index.array, W = [], mats = [].concat(m.material), gr = g.groups.length && mats.length > 1 ? g.groups : [{start: 0, count: ix.length, materialIndex: 0}];
		if (m.isInstancedMesh) for (let i = 0; i < m.count; i++) { const q = new T.Matrix4(); m.getMatrixAt(i, q); W.push(q.premultiply(m.matrixWorld).premultiply(ters)); } else W.push(new T.Matrix4().multiplyMatrices(ters, m.matrixWorld));
		for (const w of W) {
			const c = A.position.count, pos = new Float32Array(c * 3), nor = new Float32Array(c * 3); nm.getNormalMatrix(w); const aynali = w.determinant() < 0;
			for (let i = 0; i < c; i++) { if (m.isSkinnedMesh) m.getVertexPosition(i, v); else v.fromBufferAttribute(A.position, i); v.applyMatrix4(w); pos[i * 3] = v.x; pos[i * 3 + 1] = v.y; pos[i * 3 + 2] = v.z; n.fromBufferAttribute(A.normal, i).applyMatrix3(nm).normalize(); nor[i * 3] = n.x; nor[i * 3 + 1] = n.y; nor[i * 3 + 2] = n.z; }
			for (const q of gr) { const mt = mats[q.materialIndex] || mats[0]; let x = Uint32Array.from(ix.slice(q.start, q.start + Math.min(q.count, ix.length - q.start))); if (aynali) for (let i = 0; i < x.length; i += 3) { const t = x[i]; x[i] = x[i + 1]; x[i + 1] = t; } P.push({m: mt, ad: adlar(m) + ' ' + (mt.name || ''), ust: adlar(m, 1), pos, nor, ix: x, A}); }
		}
	});
	return P;
}
const orta = (p, i) => { const a = p.ix[i] * 3, b = p.ix[i + 1] * 3, c = p.ix[i + 2] * 3; return [0, 1, 2].map(e => (p.pos[a + e] + p.pos[b + e] + p.pos[c + e]) / 3); };
const alan = (p, i) => { const a = p.ix[i] * 3, b = p.ix[i + 1] * 3, c = p.ix[i + 2] * 3, P = p.pos, x1 = P[b] - P[a], y1 = P[b + 1] - P[a + 1], z1 = P[b + 2] - P[a + 2], x2 = P[c] - P[a], y2 = P[c + 1] - P[a + 1], z2 = P[c + 2] - P[a + 2]; return Math.hypot(y1 * z2 - z1 * y2, z1 * x2 - x1 * z2, x1 * y2 - y1 * x2) / 2; };

/** Tekerlekler: adından bulunur, dört köşede ve yuvarlak olmaları beklenir; değilse gövdeyle birlikte kalır. */
function tekerler(P) {
	const h = olcu.y, dene = ust => {
		const K = [0, 1, 2, 3].map(() => [1e9, 1e9, 1e9, -1e9, -1e9, -1e9]);
		for (const p of P) { const s = ust ? p.ad + ' ' + p.ust : p.ad; if (!AD.teker.test(s) || AD.tekerdegil.test(s)) continue; for (let i = 0; i < p.ix.length; i += 3) { const c = orta(p, i); if (c[1] > h * .6 || Math.abs(c[0]) < olcu.x * .22 || Math.abs(c[2]) < olcu.z * .14) continue; const k = K[(c[2] > 0 ? 0 : 2) + (c[0] > 0 ? 0 : 1)]; for (let e = 0; e < 3; e++) { const v = p.ix[i + e] * 3; for (let q = 0; q < 3; q++) { k[q] = Math.min(k[q], p.pos[v + q]); k[q + 3] = Math.max(k[q + 3], p.pos[v + q]); } } } }
		const W = K.map(k => ({x: (k[0] + k[3]) / 2, y: (k[1] + k[4]) / 2, z: (k[2] + k[5]) / 2, r: (k[4] - k[1]) / 2, d: (k[5] - k[2]) / 2, x0: k[0], x1: k[3]}));
		return W.every(w => w.r > .2 && w.r < .55 && Math.abs(w.d / w.r - 1) < .22 && Math.abs(w.y - w.r) < .16 && w.x1 - w.x0 < .6) ? W : null;
	};
	return dene(0) || dene(1);
}

/** Adından bulunan ışıkların iki yandaki ortası. */
function isiklar(P, re, on) {
	const S = [[0, 0, 0, 0], [0, 0, 0, 0]]; for (const p of P) { if (!re.test(p.ad) && !re.test(p.ust)) continue; for (let i = 0; i < p.ix.length; i += 3) { const c = orta(p, i), z = c[2] / olcu.z * on; if (z < .26 || c[1] < olcu.y * .22 || c[1] > olcu.y * .72 || Math.abs(c[0]) < olcu.x * .16) continue; const a = alan(p, i) + 1e-7, s = S[c[0] > 0 ? 0 : 1]; s[0] += c[0] * a; s[1] += c[1] * a; s[2] += c[2] * a; s[3] += a; } }
	return S.every(s => s[3] > 0) ? S.map(s => yuzey(s[0] / s[3], s[1] / s[3], on)).filter(Boolean) : [];
}
const isin = new T.Raycaster();
/** (x, y) noktasının önden (1) ya da arkadan (-1) görünen yüzeyi. */
function yuzey(x, y, on) { const a = araba.rotation.y; araba.rotation.y = D.cevir ? Math.PI : 0; araba.updateMatrixWorld(true); isin.set(new V3(x, y, on * 20), new V3(0, 0, -on)); const v = isin.intersectObject(araba, true)[0]; araba.rotation.y = a; araba.updateMatrixWorld(true); return v && v.point.z * on > 0 ? [v.point.x, v.point.y, v.point.z + on * .02] : null; }

function incele() {
	let P = parcala(); const on = isik_yonu(P); if (on < 0) { D.cevir = 1; boyla(); P = parcala(); }
	const A = new Map(); let tum = 0; for (const p of P) { let a = 0; for (let i = 0; i < p.ix.length; i += 3) a += alan(p, i); A.set(p.m, (A.get(p.m) || 0) + a); tum += a; }
	const s = [...A].filter(([m]) => !m.map && !m.transparent).sort((a, b) => b[1] - a[1]), b = s.find(([m, a]) => AD.boya.test(m.name || '') && !AD.boyadegil.test(m.name || '') && a > tum * .08) || s.find(([m, a]) => m.clearcoat > .3 && a > tum * .14);
	boyalar = b ? s.map(x => x[0]).filter(m => m === b[0] || AD.boya.test(m.name || '') && !AD.boyadegil.test(m.name || '') && Math.abs(m.color.r - b[0].color.r) + Math.abs(m.color.g - b[0].color.g) + Math.abs(m.color.b - b[0].color.b) < .06) : [];
	bilgi.teker = tekerler(P); if (!D.far.length) D.far = isiklar(P, AD.far, 1); if (!D.stop.length) D.stop = isiklar(P, AD.stop, -1);
}
/** Farlar bir uçta, stoplar öbür uçtaysa araba kendiliğinden doğru döner. */
function isik_yonu(P) { let z = 0; for (const p of P) { const f = AD.far.test(p.ad), s = AD.stop.test(p.ad); if (f === s) continue; let a = 0, t = 0; for (let i = 0; i < p.ix.length; i += 3) { const q = alan(p, i); a += orta(p, i)[2] * q; t += q; } if (t > 0) z += Math.sign(a) * (f ? 1 : -1); } return z; }

// ---- önizleme ----
let yaw = 0, hy = 0, kal = .10, hk = .10, elde = 0, son = 0, salin = 0;
const ACI = {1: .42, 2: .30, 3: Math.PI - .30};
function boyut() { const w = el.clientWidth || 1, h = el.clientHeight || 1; ren.setPixelRatio(DPR); ren.setSize(w, h); cam.aspect = w / h; }
addEventListener('resize', () => { if (!mesgul) boyut(); });
/** Araba hangi yöne dönerse dönsün kutuya sığsın. */
function bak() { const r = olcu.z * .54, d = 9, hy2 = olcu.y * .44; cam.fov = 2 * Math.max(Math.atan(r / d / cam.aspect), Math.atan((olcu.y * .62 + r * .16) / d)) * 180 / Math.PI; cam.position.set(0, hy2 + Math.sin(kal) * d, Math.cos(kal) * d); cam.lookAt(0, hy2, 0); cam.updateProjectionMatrix(); }
function kare(t) {
	requestAnimationFrame(kare); if (mesgul || !kok) return; const dt = Math.min(.05, (t - son) / 1000); son = t; if (!elde && adim === 1) salin += dt;
	const f = 1 - Math.exp(-dt * 7); yaw += (hy + (adim === 1 ? Math.sin(salin * .5) * .22 : 0) - yaw) * f; kal += (hk - kal) * f; araba.rotation.y = (D.cevir ? Math.PI : 0) + yaw; const r = olcu.z * .52; halka.scale.set(r, 1, r); golge.scale.set(olcu.x * 1.32, 1, olcu.z * 1.2); golge.rotation.y = yaw; bak(); ren.render(sc, cam); isaretle();
}
/** İşaretler: sayfanın üstünde halkalar; sürüklenir. */
const HAL = [0, 1].map(i => { const d = document.createElement('div'); d.className = 'hal'; d.dataset.i = i; el.append(d); return d; });
const dunya = p => new V3(...p).applyAxisAngle(new V3(0, 1, 0), yaw), liste = () => adim === 2 ? D.far : adim === 3 ? D.stop : [];
function isaretle() { const L = liste(); HAL.forEach((d, i) => { const p = L[i]; d.style.display = p ? 'block' : 'none'; d.className = 'hal' + (adim === 3 ? ' stp' : ''); if (p) { const v = dunya(p).project(cam); d.style.transform = `translate(${((v.x + 1) / 2 * el.clientWidth).toFixed(1)}px,${((1 - v.y) / 2 * el.clientHeight).toFixed(1)}px)`; } }); }
function vur(e) { const r = el.getBoundingClientRect(); araba.updateMatrixWorld(true); isin.setFromCamera(new T.Vector2((e.clientX - r.left) / r.width * 2 - 1, 1 - (e.clientY - r.top) / r.height * 2), cam); const v = isin.intersectObject(araba, true)[0]; if (!v) return null; const p = v.point.clone().applyAxisAngle(new V3(0, 1, 0), -yaw), on = adim === 3 ? -1 : 1; if (p.z * on < 0) return null; return [p.x, p.y, p.z + on * .02]; }
function nokta(p, i) { const L = liste(); if (i == null) { if (!L.length) { L.push(p); const e = yuzey(-p[0], p[1], adim === 3 ? -1 : 1); if (e && Math.abs(p[0]) > .15) L.push(e); } else if (L.length === 1) L.push(p); else L[Math.abs(L[0][0] - p[0]) < Math.abs(L[1][0] - p[0]) ? 0 : 1] = p; } else L[i] = p; soyle(); }
const soyle = () => haber({e: 'nokta', far: D.far.length, stop: D.stop.length, boy: D.boy, teker: !!bilgi.teker, d: D});
let bas = null, sur = 0;
el.addEventListener('pointerdown', e => { if (mesgul || !kok) return; el.setPointerCapture?.(e.pointerId); const h = e.target.dataset?.i; bas = {x: e.clientX, y: e.clientY, t: performance.now(), yol: 0, hy: yaw, hk, i: h != null ? +h : null}; elde = 1; if (bas.i == null) hy = yaw; });
el.addEventListener('pointermove', e => { if (!bas) return; const dx = e.clientX - bas.x, dy = e.clientY - bas.y; bas.yol = Math.max(bas.yol, Math.hypot(dx, dy)); if (bas.i != null) { if (performance.now() - sur < 40) return; sur = performance.now(); const p = vur(e); if (p) nokta(p, bas.i); return; } if (bas.yol < 8) return; hy = bas.hy + dx / el.clientWidth * 4; hk = cl(bas.hk + dy / el.clientHeight * .9, .02, .7); if (adim === 1) salin = 0; });
const birak = e => { if (!bas) return; if (bas.i == null && bas.yol < 8 && performance.now() - bas.t < 600 && adim > 1) { const p = vur(e); if (p) nokta(p); } bas = null; elde = 0; };
el.addEventListener('pointerup', birak); el.addEventListener('pointercancel', () => { bas = null; elde = 0; });

// ---- çekim ----
/** Corolla'nın resimleriyle aynı açılar; [ad, en, boy, kamera, bakış ya da dönüş, açı, resmin eni]. */
const GOR = [['hero', 1400, 760, [-2.9, 1.0, 6.4], 0, 24, 1000], ['on', 1000, 560, [0, 1.5, 8.6], -.72, 17, 640], ['yan', 1000, 560, [0, 1.25, 8.6], .95, 21, 640], ['arka', 1000, 560, [0, 2.1, 8.6], Math.PI, 13, 480], ['ust', 700, 900, [0, 8.5, -8.2], 0, 26, 240], ['profil', 1200, 552, [0, 1.0, 8.6], -Math.PI / 2, 17, 900]];
const tuval = document.createElement('canvas'), tx = tuval.getContext('2d', {willReadFrequently: true}), cikti = document.createElement('canvas'), cx = cikti.getContext('2d');
function kamera(g) {
	const [, W, H, kp, dn, fov] = g, ay = olcu.y * .42; araba.rotation.y = (D.cevir ? Math.PI : 0) + dn; golge.rotation.y = dn; araba.updateMatrixWorld(true); cam.aspect = W / H; cam.fov = fov; cam.position.set(...kp); cam.lookAt(0, ay, g[0] === 'ust' ? .1 : 0); cam.updateProjectionMatrix(); cam.updateMatrixWorld(true);
	let e = 0; const v = new V3(); for (let i = 0; i < 8; i++) { v.set((i & 1 ? .5 : -.5) * olcu.x, i & 2 ? olcu.y : 0, (i & 4 ? .5 : -.5) * olcu.z).applyAxisAngle(new V3(0, 1, 0), dn).project(cam); e = Math.max(e, Math.abs(v.x), Math.abs(v.y)); } cam.fov = 2 * Math.atan(Math.tan(fov * Math.PI / 360) * e * 1.03) * 180 / Math.PI; cam.updateProjectionMatrix(); // hangi boyda olursa olsun kareyi doldurur
}
function cek(g, kes) {
	const [, W, H, , , , en] = g; ren.setPixelRatio(1); ren.setSize(W * 1.5, H * 1.5, false); const gl = golge.visible; if (!kes) golge.visible = false; ren.render(sc, cam); tuval.width = W; tuval.height = H; tx.imageSmoothingQuality = 'high'; tx.clearRect(0, 0, W, H); tx.drawImage(ren.domElement, 0, 0, W, H);
	if (!kes) { const d = tx.getImageData(0, 0, W, H).data; let a = W, b = -1, c = H, e = -1; for (let y = 0; y < H; y++) for (let x = 0; x < W; x++) if (d[(y * W + x) * 4 + 3] > 110) { if (x < a) a = x; if (x > b) b = x; if (y < c) c = y; if (y > e) e = y; } if (b < 0) throw new Error('bos'); a = Math.max(0, a - 3); c = Math.max(0, c - 3); kes = [a, c, Math.min(W, b + 4) - a, Math.min(H, e + 4 + Math.round((e - c) * .05)) - c]; golge.visible = gl; if (gl) return cek(g, kes); }
	const k = en / kes[2]; cikti.width = en; cikti.height = Math.round(kes[3] * k); cx.imageSmoothingQuality = 'high'; cx.drawImage(tuval, ...kes, 0, 0, cikti.width, cikti.height);
	if (gl) { const y = cikti.height, f = cx.createLinearGradient(0, y * .955, 0, y); f.addColorStop(0, '#000'); f.addColorStop(1, 'rgba(0,0,0,0)'); cx.globalCompositeOperation = 'destination-in'; cx.fillStyle = f; cx.fillRect(0, 0, cikti.width, y); cx.globalCompositeOperation = 'source-over'; } // gölge kesik bitmesin
	return [cikti.toDataURL('image/webp', .88), kes];
}
/** Işıkların bu resimdeki yeri ve ne kadar karşıdan göründüğü: [x, y, güç]. */
function gorunen(g, L, on, kes) {
	const [, W, H, , dn] = g, C = []; for (const p of L) { const y = new V3(0, 1, 0), w = new V3(...p).applyAxisAngle(y, dn), n = new V3(0, 0, on).applyAxisAngle(y, dn), k = cam.position.clone().sub(w), u = k.length(); k.normalize(); let guc = cl(n.dot(k) * 1.15 + (g[0] === 'ust' ? .35 : 0), 0, 1); isin.set(w, k); isin.far = u; const engel = isin.intersectObject(araba, true).find(h => h.distance > .12); isin.far = Infinity; if (engel) guc *= g[0] === 'ust' ? .8 : .12; if (guc < .06) continue; const v = w.project(cam); C.push([((v.x + 1) / 2 * W - kes[0]) / kes[2], ((1 - v.y) / 2 * H - kes[1]) / kes[3], guc].map(x => +x.toFixed(4))); }
	return C;
}
const nefes = () => new Promise(r => setTimeout(r, 0));
const ver = (ad, u) => { const s = u.slice(u.indexOf(',') + 1), n = 400000; for (let i = 0; i < s.length; i += n) B?.yaz?.(ad, s.slice(i, i + n), i + n >= s.length); if (!B) (window.CIKTI ||= {})[ad] = u; };

async function hazirla() {
	if (mesgul || !kok) return; mesgul = 1; halka.visible = false; HAL.forEach(d => d.style.display = 'none'); ren.domElement.style.visibility = 'hidden';
	const takim = [''].concat(boyalar.length ? RENK.map((_, i) => String(i)) : []), top = GOR.length * takim.length + 3, R = {}, asil = boyalar.map(m => m.color.clone()); let say = 0; const ilerle = async () => { haber({e: 'ilerleme', p: Math.round(++say / top * 100)}); await nefes(); };
	try {
		haber({e: 'ilerleme', p: 1}); await nefes(); golge.scale.set(olcu.x * 1.14, 1, olcu.z * 1.07);
		for (const g of GOR) {
			kamera(g); golge.visible = true; let kes = null;
			for (const t of takim) { boyalar.forEach((m, i) => t ? m.color.set('#' + RENK[+t]) : m.color.copy(asil[i])); const [u, k] = cek(g, kes); kes ||= k; ver(g[0] + (t && '_' + t) + '.webp', u); await ilerle(); }
			boyalar.forEach((m, i) => m.color.copy(asil[i])); R[g[0]] = {far: gorunen(g, D.far, 1, kes), stop: gorunen(g, D.stop, -1, kes)};
			if (g[0] === 'hero') { golge.visible = false; isik.visible = false; sc.environment = gece; ver('gece.webp', cek(g, kes)[0]); sc.environment = gun; isik.visible = true; await ilerle(); }
		}
		const b = await oyunIcin(); await ilerle(); ver('araba.bin', 'data:,' + b64(b)); await ilerle();
		haber({e: 'bitti', bilgi: {surum: 1, resim: R, boya: boyalar.length > 0, teker: !!bilgi.teker, boy: D.boy, cevir: D.cevir, far: D.far, stop: D.stop}});
	} catch (e) { boyalar.forEach((m, i) => m.color.copy(asil[i])); haber({e: 'hata', m: String(e.message || e)}); }
	mesgul = 0; golge.visible = halka.visible = true; ren.domElement.style.visibility = ''; boyut();
}
const b64 = u => { let s = ''; for (let i = 0; i < u.length; i += 32766) s += btoa(String.fromCharCode.apply(null, u.subarray(i, i + 32766))); return s; };

// Kimi model her üçgeni ayrı yüzeyle kaydeder; ortak nokta kalmayınca sadeleşmez. Aynı yerdeki, yönü yakın noktalar birleşir.
function kaynak(I, F, N, uv) {
	const n = F.length / 3, hd = new Map(), yer = new Uint32Array(n), T3 = new Float32Array(N.length); for (let i = 0; i < n; i++) {
		const a = i * 3, k = Math.round(F[a] * 5e3) + ',' + Math.round(F[a + 1] * 5e3) + ',' + Math.round(F[a + 2] * 5e3) + (uv.length ? ',' + Math.round(uv[i * 2] * 2e3) + ',' + Math.round(uv[i * 2 + 1] * 2e3) : ''); let L = hd.get(k), j = -1; if (!L) hd.set(k, L = []);
		for (const c of L) if (N[c * 3] * N[a] + N[c * 3 + 1] * N[a + 1] + N[c * 3 + 2] * N[a + 2] > .8) { j = c; break; } if (j < 0) L.push(j = i); yer[i] = j; for (let e = 0; e < 3; e++) T3[j * 3 + e] += N[a + e];
	}
	for (let i = 0; i < n; i++) { const a = i * 3, u = Math.hypot(T3[a], T3[a + 1], T3[a + 2]); if (u > 1e-6) for (let e = 0; e < 3; e++) N[a + e] = T3[a + e] / u; } const o = []; for (let i = 0; i < I.length; i += 3) { const a = yer[I[i]], b = yer[I[i + 1]], c = yer[I[i + 2]]; if (a !== b && b !== c && a !== c) o.push(a, b, c); } return new Uint32Array(o);
}
// ---- oyun için hafif kopya ----
async function oyunIcin() {
	await MeshoptSimplifier.ready; const P = parcala(), W = bilgi.teker = tekerler(P), G = new Map(); let tum = 0;
	for (const p of P) {
		const kat = [[], [], [], [], []]; for (let i = 0; i < p.ix.length; i += 3) { let k = 4; if (W) { const c = orta(p, i); k = W.findIndex(w => Math.hypot(c[1] - w.y, c[2] - w.z) < w.r * (AD.teker.test(p.ad) || AD.teker.test(p.ust) ? 1.06 : .9) && c[0] > w.x0 - .02 && c[0] < w.x1 + .02); if (k < 0) k = 4; } kat[k].push(p.ix[i], p.ix[i + 1], p.ix[i + 2]); }
		kat.forEach((x, k) => { if (!x.length) return; let q = G.get(p.m); if (!q) G.set(p.m, q = []); (q[k] ||= []).push([p, x]); tum += x.length / 3; });
	}
	const oran = Math.min(1, 70000 / tum), doku = new Map(), dizi = [], mal = [], parca = []; let off = 0; const koy = u => { const o = off; dizi.push(u); off += u.length; const pay = (4 - off % 4) % 4; if (pay) { dizi.push(new Uint8Array(pay)); off += pay; } return [o, u.length]; };
	const resim = async (t, en) => { if (!t?.image) return null; const k = t.source.uuid + en; if (doku.has(k)) return doku.get(k); const im = t.image, s = Math.min(1, en / Math.max(im.width, im.height)), c = document.createElement('canvas'); c.width = Math.max(1, Math.round(im.width * s)); c.height = Math.max(1, Math.round(im.height * s)); c.getContext('2d').drawImage(im, 0, 0, c.width, c.height); const b = await new Promise(r => c.toBlob(r, 'image/webp', .85)), y = koy(new Uint8Array(await b.arrayBuffer())); doku.set(k, y); return y; };
	for (const [m, K] of G) {
		const ilk = m.map || m.normalMap || m.metalnessMap || m.roughnessMap || m.emissiveMap; ilk?.updateMatrix(); const kan = ilk?.channel || 0, uy = t => { if (!t || (t.channel || 0) !== kan) return null; t.updateMatrix(); return t.matrix.equals(ilk.matrix) ? t : null; }, no = mal.length, r3 = c => c ? [c.r, c.g, c.b].map(x => +x.toFixed(4)) : null;
		mal.push({c: r3(m.color) || [.8, .8, .8], m: m.metalness ?? 0, r: m.roughness ?? .8, o: m.transparent ? m.opacity : 1, s: !!m.transparent, a: m.alphaTest || 0, y: m.side === T.DoubleSide, e: r3(m.emissive), ei: m.emissiveIntensity ?? 1, cc: m.clearcoat || 0, b: boyalar.includes(m), d: await resim(m.map, 1024), n: await resim(uy(m.normalMap), 512), ns: m.normalScale ? +m.normalScale.x.toFixed(3) : 1, mr: await resim(uy(m.metalnessMap || m.roughnessMap), 512), ed: await resim(uy(m.emissiveMap), 512)}); const kap = mal[no], uvli = kap.d || kap.n || kap.mr || kap.ed;
		for (let k = 0; k < 5; k++) {
			if (!K[k]) continue; const harita = new Map(), pos = [], nor = [], uv = [], ix = [], w = W && k < 4 ? W[k] : {x: 0, y: 0, z: 0}, u2 = new T.Vector2(); let no2 = 0;
			for (const [p, x] of K[k]) { no2++; const U = uvli && p.A[kan ? 'uv' + kan : 'uv'], M = new Map(); for (const i of x) { let j = M.get(i); if (j === undefined) { j = pos.length / 3; M.set(i, j); pos.push(p.pos[i * 3] - w.x, p.pos[i * 3 + 1] - w.y, p.pos[i * 3 + 2] - w.z); nor.push(p.nor[i * 3], p.nor[i * 3 + 1], p.nor[i * 3 + 2]); if (uvli) { if (U) { u2.fromBufferAttribute(U, i); u2.applyMatrix3(ilk.matrix); } else u2.set(0, 0); uv.push(u2.x, u2.y); } } ix.push(j); } }
			let I = new Uint32Array(ix); const F = new Float32Array(pos), N = new Float32Array(nor), hedef = Math.max(36, Math.floor(I.length * oran / 3) * 3);
			if (oran < 1 && I.length > 300) { I = kaynak(I, F, N, uv); const at = new Float32Array(F.length / 3 * (uvli ? 5 : 3)), s = uvli ? 5 : 3; for (let i = 0; i < F.length / 3; i++) { at[i * s] = N[i * 3]; at[i * s + 1] = N[i * 3 + 1]; at[i * s + 2] = N[i * 3 + 2]; if (uvli) { at[i * s + 3] = uv[i * 2]; at[i * s + 4] = uv[i * 2 + 1]; } } const ag = uvli ? [.3, .3, .3, .4, .4] : [.3, .3, .3]; let [y] = MeshoptSimplifier.simplifyWithAttributes(I, F, 3, at, s, ag, null, hedef, .008, ['Prune']); if (y.length > hedef * 1.6) [y] = MeshoptSimplifier.simplifyWithAttributes(I, F, 3, at, s, ag, null, hedef, .03, uvli ? ['Prune'] : ['Prune', 'Permissive']); if (y.length > hedef * 3) [y] = MeshoptSimplifier.simplifySloppy(I, F, 3, null, hedef, .02); I = y; }
			if (!I.length) continue; const yer = new Int32Array(F.length / 3).fill(-1), sira = []; for (let i = 0; i < I.length; i++) { const v = I[i]; if (yer[v] < 0) { yer[v] = sira.length; sira.push(v); } I[i] = yer[v]; }
			const n = sira.length, fp = new Float32Array(n * 3), fn = new Int8Array(n * 4), fu = uvli ? new Float32Array(n * 2) : null; sira.forEach((v, i) => { for (let e = 0; e < 3; e++) { fp[i * 3 + e] = F[v * 3 + e]; fn[i * 4 + e] = Math.round(cl(N[v * 3 + e], -1, 1) * 127); } if (fu) { fu[i * 2] = uv[v * 2]; fu[i * 2 + 1] = uv[v * 2 + 1]; } }); const X = n < 65536 ? new Uint16Array(I) : I, by = a => new Uint8Array(a.buffer, a.byteOffset, a.byteLength);
			parca.push({t: W ? k : 4, m: no, p: koy(by(fp)), n: koy(by(fn)), u: fu ? koy(by(fu)) : null, x: koy(by(X)), g: X.BYTES_PER_ELEMENT}); await nefes();
		}
	}
	let h = new TextEncoder().encode(JSON.stringify({surum: 1, mal, parca, teker: W?.map(w => [w.x, w.y, w.z, w.r].map(v => +v.toFixed(4))), far: D.far, stop: D.stop, olcu: olcu.toArray().map(v => +v.toFixed(3))})); const L = Math.ceil(h.length / 4) * 4, o = new Uint8Array(4 + L + off).fill(32, 4, 4 + L); new DataView(o.buffer).setUint32(0, L, true); o.set(h, 4); let y = 4 + L; for (const d of dizi) { o.set(d, y); y += d.length; }
	console.log(`oyun: ${tum | 0} → ${parca.reduce((a, p) => a + p.x[1] / p.g / 3, 0)} üçgen, ${o.length >> 10} KB, ${parca.length} parça`); return o;
}

window.atolye = {
	adim(n) { adim = n; hy = ACI[n]; hk = n === 1 ? .10 : .13; salin = 0; }, cevir() { D.cevir ^= 1; D.far = []; D.stop = []; boyla(); const P = parcala(); D.far = isiklar(P, AD.far, 1); D.stop = isiklar(P, AD.stop, -1); yaw += Math.PI; soyle(); },
	boy(v) { const k = v / D.boy; D.boy = v; for (const L of [D.far, D.stop]) for (const p of L) for (let i = 0; i < 3; i++) p[i] *= k; boyla(); bilgi.teker = tekerler(parcala()); soyle(); }, kur(d) { D = d; boyla(); bilgi.teker = tekerler(parcala()); soyle(); }, sil(n) { if (n === 2) D.far = []; else D.stop = []; soyle(); }, hazirla, durum: () => ({D, bilgi: {ucgen: bilgi.ucgen, teker: bilgi.teker}, boya: boyalar.map(m => m.name)}),
};
boyut();
yukle(Q.m || 'benim/yeni.glb').then(() => { atolye.adim(1); yaw = hy; requestAnimationFrame(kare); haber({e: 'hazir', ucgen: bilgi.ucgen, boy: D.boy, boya: boyalar.length > 0, teker: !!bilgi.teker, far: D.far.length, stop: D.stop.length}); document.title = 'ok'; }).catch(e => { haber({e: 'hata', m: String(e.message || e)}); console.log(e.stack); document.title = 'ok'; });
