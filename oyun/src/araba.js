import * as T from 'three';
import {MeshoptDecoder} from './meshopt.js';
// "2023 Toyota Corolla Hybrid" — tonielpro520, CC BY 4.0 (sadeleştirildi, malzemeleri yenilendi; ön tampon, ızgara ve farlar yeniden çizildi: on.mjs)
const WR = .32, WZ = [1.38, -1.32], WX = .79;
let GEO = null, sozu = null;
/** Araba modeli bir kez açılır; iki ayrıntı düzeyi: oyuncu (0) ve trafik (1). */
export function arabaYukle(base) {
	return sozu ||= (async () => {
		let b; for (let i = 0; !b; i++) try { const r = await fetch(base + 'araba.bin'); if (!r.ok) throw 0; b = await r.arrayBuffer(); } catch (e) { if (i > 3) { sozu = null; throw new Error('Araba açılamadı'); } await new Promise(r => setTimeout(r, 250)); }
		await MeshoptDecoder.ready; const n = new DataView(b).getUint32(0, true), H = JSON.parse(new TextDecoder().decode(new Uint8Array(b, 4, n))), o0 = 4 + n, G = [{}, {}, {}], al = ([o, l]) => new Uint8Array(b, o0 + o, l);
		for (const p of H.parca) {
			const v = new Uint8Array(p.n * 8), q = new Uint8Array(p.n * 8), x = new Uint8Array(p.i * p.b); MeshoptDecoder.decodeVertexBuffer(v, p.n, 8, al(p.v)); MeshoptDecoder.decodeVertexBuffer(q, p.n, 8, al(p.nn)); MeshoptDecoder.decodeIndexBuffer(x, p.i, p.b, al(p.ix));
			const a = new Int16Array(v.buffer), f = new Float32Array(p.n * 3), t = p.g[1] === '_', g = new T.BufferGeometry(); for (let i = 0; i < p.n; i++) { f[i * 3] = a[i * 4] / 32767 * 2.6 - (t ? WX : 0); f[i * 3 + 1] = a[i * 4 + 1] / 32767 * 2.6 - (t ? WR : 0); f[i * 3 + 2] = a[i * 4 + 2] / 32767 * 2.6 - (t ? WZ[0] : 0); }
			g.setAttribute('position', new T.BufferAttribute(f, 3)); g.setAttribute('normal', new T.InterleavedBufferAttribute(new T.InterleavedBuffer(new Int16Array(q.buffer), 4), 3, 0, true)); g.setIndex(new T.BufferAttribute(p.b === 2 ? new Uint16Array(x.buffer) : new Uint32Array(x.buffer), 1)); g.computeBoundingSphere(); G[p.L][p.g] = g;
		}
		GEO = G;
	})();
}
export const kabin = () => GEO?.[2].kabin;
let BEN = '34 YLD 210', GS = null; const PL = {};
export function plaka(t) { if (t) BEN = t; }
const cv = (w, h) => { const c = document.createElement('canvas'); c.width = w; c.height = h; return c.getContext('2d'); };
function plakaDoku(t) {
	if (PL[t]) return PL[t]; const c = cv(512, 112); c.fillStyle = '#f4f6f8'; c.beginPath(); c.roundRect(0, 0, 512, 112, 12); c.fill(); c.strokeStyle = '#11151a'; c.lineWidth = 5; c.beginPath(); c.roundRect(3, 3, 506, 106, 10); c.stroke(); c.fillStyle = '#1746b8'; c.fillRect(6, 6, 46, 100); c.fillStyle = '#fff'; c.font = '700 26px Arial'; c.textAlign = 'center'; c.fillText('TR', 29, 96);
	c.fillStyle = '#11151a'; c.textBaseline = 'middle'; let p = 88; do c.font = `700 ${p}px Arial`; while (c.measureText(t).width > 430 && p-- > 30); c.fillText(t, 282, 60); const x = new T.CanvasTexture(c.canvas); x.colorSpace = T.SRGBColorSpace; x.anisotropy = 8; return PL[t] = x;
}
/** Bütün arabaların ortak malzemeleri; boya, fren ve plaka her arabada ayrıdır. */
function ortak() {
	if (GS) return GS; const S = (c, m, r, o) => new T.MeshStandardMaterial({color: c, metalness: m, roughness: r, ...o}), sh = cv(128, 256), g = sh.createRadialGradient(64, 64, 4, 64, 64, 62); g.addColorStop(0, 'rgba(0,0,0,.92)'); g.addColorStop(.6, 'rgba(0,0,0,.72)'); g.addColorStop(1, 'rgba(0,0,0,0)'); sh.scale(1, 2); sh.fillStyle = g; sh.fillRect(0, 0, 128, 128);
	const hl = cv(64, 64), hg = hl.createRadialGradient(32, 32, 0, 32, 32, 32); hg.addColorStop(0, 'rgba(255,255,255,1)'); hg.addColorStop(.12, 'rgba(236,243,255,.62)'); hg.addColorStop(.4, 'rgba(190,212,255,.16)'); hg.addColorStop(1, 'rgba(160,190,255,0)'); hl.fillStyle = hg; hl.fillRect(0, 0, 64, 64);
	const hn = new T.BufferGeometry(), fp = (GEO[0].mercek || GEO[0].far).attributes.position, or = [0, 0, 0]; let fn = 0; // farın merceklerinin ortası
	for (let i = 0; i < fp.count; i++) if (fp.getX(i) > 0 && fp.getY(i) > .5) { fn++; or[0] += fp.getX(i); or[1] += fp.getY(i); or[2] += fp.getZ(i); }
	const [hx, hy, hz] = or.map(v => v / (fn || 1)); hn.setAttribute('position', new T.Float32BufferAttribute([hx, hy, hz + .1, -hx, hy, hz + .1], 3));
	return GS = {hn, hale: new T.PointsMaterial({map: new T.CanvasTexture(hl.canvas), size: 1.5, transparent: true, opacity: .75, depthWrite: false, blending: T.AdditiveBlending}), krom: S(0xc9ced3, .95, .16, {envMapIntensity: 1.2}), siyah: S(0x0b0c0e, .1, .42), izgara: S(0x3c4249, .55, .36), piyano: S(0x060709, .25, .1, {envMapIntensity: 1.3, side: T.DoubleSide}), mercek: S(0x141b24, .55, .04, {envMapIntensity: 2}), farcam: new T.MeshPhysicalMaterial({color: 0x8fa3b5, roughness: .24, transparent: true, opacity: .13, envMapIntensity: 2.4, clearcoat: 1, clearcoatRoughness: .20, depthWrite: false}), gumus: S(0xd4d8dc, .92, .2, {envMapIntensity: 1.35}), ic: S(0x17181b, 0, .9), ayna: S(0x9fb0c0, 1, .04), stopic: S(0x8a0a0e, .2, .25), sinyal: S(0xc8590c, .1, .4), t_jant: S(0xb9bec4, .85, .26, {envMapIntensity: 1.35}), t_lastik: S(0x131416, 0, .84), t_disk: S(0x6e7276, .8, .42),
		golge: new T.MeshBasicMaterial({map: new T.CanvasTexture(sh.canvas), transparent: true, depthWrite: false, opacity: .8}), gg: new T.PlaneGeometry(2.55, 5.7).rotateX(-Math.PI / 2), pg: new T.PlaneGeometry(.52, .114), pk: new T.BoxGeometry(.55, .14, .02), ka: S(0x0c0d0f, 0, .6)};
}
// ---- kullanıcının kendi arabası (atolye.js çıkarır) ----
let BENIM = null;
export async function benimYukle(url, boya) {
	const r = await fetch(url); if (!r.ok) throw new Error('kendi araban yok'); const b = await r.arrayBuffer(), n = new DataView(b).getUint32(0, true), H = JSON.parse(new TextDecoder().decode(new Uint8Array(b, 4, n))), o = 4 + n, al = ([y, l]) => new Uint8Array(b, o + y, l), D = new Map();
	const doku = async (y, renk) => { if (!y) return null; const k = y[0] + (renk ? 'r' : ''); if (D.has(k)) return D.get(k); const u = URL.createObjectURL(new Blob([al(y)], {type: 'image/webp'})), im = new Image(); im.src = u; await im.decode(); URL.revokeObjectURL(u); const t = new T.Texture(im); t.flipY = false; t.wrapS = t.wrapT = T.RepeatWrapping; t.anisotropy = 4; if (renk) t.colorSpace = T.SRGBColorSpace; t.needsUpdate = true; D.set(k, t); return t; };
	const mal = []; for (const m of H.mal) { const s = {color: new T.Color(...m.c), metalness: m.m, roughness: m.r, transparent: m.s, opacity: m.o, alphaTest: m.a, side: m.y ? T.DoubleSide : T.FrontSide, depthWrite: !m.s, map: await doku(m.d, 1), normalMap: await doku(m.n), emissive: new T.Color(...(m.e || [0, 0, 0])), emissiveIntensity: m.ei, emissiveMap: await doku(m.ed, 1)}; s.metalnessMap = s.roughnessMap = await doku(m.mr); if (s.normalMap) s.normalScale = new T.Vector2(m.ns ?? 1, m.ns ?? 1); if (m.b && boya) s.color.set('#' + boya); mal.push(m.cc > 0 ? new T.MeshPhysicalMaterial({...s, clearcoat: m.cc, clearcoatRoughness: .04}) : new T.MeshStandardMaterial(s)); }
	const parca = H.parca.map(p => { const g = new T.BufferGeometry(), f = (y, C) => new C(b.slice(o + y[0], o + y[0] + y[1])); g.setAttribute('position', new T.BufferAttribute(f(p.p, Float32Array), 3)); g.setAttribute('normal', new T.InterleavedBufferAttribute(new T.InterleavedBuffer(f(p.n, Int8Array), 4), 3, 0, true)); if (p.u) g.setAttribute('uv', new T.BufferAttribute(f(p.u, Float32Array), 2)); g.setIndex(new T.BufferAttribute(f(p.x, p.g === 2 ? Uint16Array : Uint32Array), 1)); g.computeBoundingSphere(); return {g, m: mal[p.m], t: p.t}; });
	BENIM = {parca, teker: H.teker, far: H.far, stop: H.stop, olcu: H.olcu};
}
export const benim = () => BENIM;
function benimCar(o) {
	const M = ortak(), c = new T.Group(), tilt = new T.Group(), dis = [], wheels = [], lamp = o.lamp ?? 1, W = (BENIM.teker || []).map(([x, y, z]) => { const w = new T.Group(), s = new T.Group(); w.add(s); w.position.set(x, y, z); c.add(w); const t = {w, s, f: z > 0}; wheels.push(t); return t; });
	for (const p of BENIM.parca) { const m = new T.Mesh(p.g, p.m), t = W[p.t]; if (t) t.s.add(m); else { if (p.m.transparent) m.renderOrder = 3; else m.castShadow = true; dis.push(m); tilt.add(m); } }
	const nokta = (L, renk, boy) => { if (!L.length) return null; const g = new T.BufferGeometry(), on = Math.sign(L[0][2]) || 1; g.setAttribute('position', new T.Float32BufferAttribute(L.flatMap(p => [p[0], p[1], p[2] + on * .08]), 3)); const m = M.hale.clone(); m.color.set(renk); m.size = boy; const n = new T.Points(g, m); n.renderOrder = 4; dis.push(n); tilt.add(n); return m; };
	const F = nokta(BENIM.far, 0xffffff, 1.5), S = nokta(BENIM.stop, 0xff3020, 1.25), ft = .18 + lamp * .57, st = lamp > .9 ? .55 : .12; if (F) F.opacity = ft; if (S) S.opacity = st; c.add(tilt);
	const s = new T.Mesh(M.gg, M.golge); s.scale.set(BENIM.olcu[0] / 1.83, 1, BENIM.olcu[2] / 4.63); s.position.y = .014; s.renderOrder = 2; c.add(s);
	let bv = 0, fv = ft; c.userData = {dis, tilt, wheels, far: {taban: ft, m: {get emissiveIntensity() { return fv; }, set emissiveIntensity(v) { fv = v; if (F) { F.opacity = Math.min(1, v); F.size = v > ft ? 2.4 : 1.5; } }}}, u: {brake: {get value() { return bv; }, set value(v) { if (v !== bv) { bv = v; if (S) { S.opacity = v ? 1 : st; S.size = v ? 1.9 : 1.25; } } }}}, toJSON: () => ({})};
	return c;
}
/** @param o lamp: far gücü, ben: oyuncunun plakası, sade: trafik ayrıntısı */
export function car(color, o = {}) {
	if (o.ben && BENIM) return benimCar(o);
	const M = ortak(), L = o.sade ? 1 : 0, G = GEO[L], c = new T.Group(), tilt = new T.Group(), lamp = o.lamp ?? 1, ak = new T.Color(color), acik = ak.getHSL({}).l > .7;
	const boya = new T.MeshPhysicalMaterial({color, metalness: acik ? .05 : .45, roughness: acik ? .32 : .36, clearcoat: 1, clearcoatRoughness: .03, envMapIntensity: 1.12, side: T.DoubleSide});
	const cam = new T.MeshPhysicalMaterial({color: 0x050709, metalness: 0, roughness: .03, transparent: true, opacity: o.sade ? .93 : .74, envMapIntensity: 1.7, clearcoat: 1, clearcoatRoughness: .02, side: T.DoubleSide, depthWrite: false});
	const stop = new T.MeshStandardMaterial({color: 0x9c0a10, metalness: 0, roughness: .1, transparent: true, opacity: .88, emissive: 0xff1512, side: T.DoubleSide}), far = new T.MeshStandardMaterial({color: 0xe6edf5, metalness: .6, roughness: .12, emissive: 0xdfeaff, emissiveIntensity: .8 + lamp * 4.2});
	const drl = new T.MeshStandardMaterial({color: 0xf4f8ff, roughness: .3, emissive: 0xe6f0ff, emissiveIntensity: .7 + lamp * 1.1}), mal = {...M, boya, cam, stop, far, drl}, dis = [];
	for (const k in G) if (k[1] !== '_' && mal[k]) { const m = new T.Mesh(G[k], mal[k]); m.castShadow = k === 'boya' || k === 'cam'; if (k === 'cam' || k === 'farcam') m.renderOrder = 3; if (k === 'cam' || k === 'ic') dis.push(m); tilt.add(m); }
	const yazi = new T.MeshStandardMaterial({map: plakaDoku(o.ben ? BEN : '34 TR 2210'), roughness: .5, metalness: 0});
	for (const [y, z, r, e] of [[.425, 2.318, 0, -.05], [.80, -2.262, Math.PI, .13]]) { const p = new T.Group(), a = new T.Mesh(M.pg, yazi), b = new T.Mesh(M.pk, M.ka); a.position.z = .0115; p.add(a, b); p.position.set(0, y, z); p.rotation.order = 'YXZ'; p.rotation.y = r; p.rotation.x = e; tilt.add(p); }
	if (lamp > .9) { const h = new T.Points(M.hn, M.hale); h.renderOrder = 4; dis.push(h); tilt.add(h); } // gece farın çevresindeki ışık
	c.add(tilt); const wheels = [];
	for (const z of WZ) for (const k of [1, -1]) { const w = new T.Group(), s = new T.Group(), t = new T.Group(); for (const n of ['t_lastik', 't_jant', 't_disk']) if (G[n]) t.add(new T.Mesh(G[n], M[n])); if (k < 0) t.rotation.y = Math.PI; s.add(t); w.add(s); w.position.set(WX * k, WR, z); c.add(w); wheels.push({w, s, f: z > 0}); }
	const s = new T.Mesh(M.gg, M.golge); s.position.y = .014; s.renderOrder = 2; c.add(s);
	let bv = 0; const taban = .25 + lamp * .9; stop.emissiveIntensity = taban; c.userData = {mat: boya, dis, tilt, wheels, far: {taban: far.emissiveIntensity, m: far}, u: {brake: {get value() { return bv; }, set value(v) { if (v !== bv) { bv = v; stop.emissiveIntensity = v ? 5.5 : taban; } }}}, toJSON: () => ({})}; // yansıma için kopyalanırken arabanın bütün parçaları metne çevrilmesin
	return c;
}
