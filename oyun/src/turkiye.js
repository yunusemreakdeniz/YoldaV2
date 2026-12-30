import * as T from 'three';
import {mergeGeometries} from 'three/addons/utils/BufferGeometryUtils.js';

/** Türkiye haritaları: kır sahnesinin üstüne o yöreye özgü olanlar eklenir. Hepsi çizim, dosya gerekmez. */
const kutu = (w, h, d, x = 0, y = 0, z = 0) => new T.BoxGeometry(w, h, d).translate(x, y, z);
const boya = (g, c) => { const n = g.attributes.position.count, a = new Float32Array(n * 3), k = new T.Color(c); for (let i = 0; i < n; i++) k.toArray(a, i * 3); g.setAttribute('color', new T.BufferAttribute(a, 3)); return g; };
const birles = l => mergeGeometries(l.map(g => { const q = g.index ? g.toNonIndexed() : g; q.deleteAttribute('uv'); return q; }));
/** Üçgen çatı: x boyunca mahya. */
const cati = (w, h, d, y = 0) => { const a = w / 2, b = d / 2, p = [-a, y, b, a, y, b, a, y + h, 0, -a, y, b, a, y + h, 0, -a, y + h, 0, a, y, -b, -a, y, -b, -a, y + h, 0, a, y, -b, -a, y + h, 0, a, y + h, 0, -a, y, -b, -a, y, b, -a, y + h, 0, a, y, b, a, y, -b, a, y + h, 0], g = new T.BufferGeometry(); g.setAttribute('position', new T.Float32BufferAttribute(p, 3)); g.computeVertexNormals(); g.setAttribute('uv', new T.Float32BufferAttribute(new Float32Array(36), 2)); return g; };

export function bogaz(o) {
	const {g, Y, H, inst, ray, out, rr, rnd, nt, saat, hor, up, cv, tx, fbm} = o, pt = new T.Vector3(), W = H.w / 2;
	// ---- cepheler: iki apartman, bir ahşap yalı
	const c = cv(768, 512), e = cv(768, 512); e.fillStyle = '#000'; e.fillRect(0, 0, 768, 512);
	for (let k = 0; k < 3; k++) {
		const X = k * 256; c.fillStyle = '#fff'; c.fillRect(X, 0, 256, 512); const n = [4, 3, 5][k], m = [5, 4, 3][k], w = 256 / n, h = 512 / m;
		if (k === 2) { c.strokeStyle = 'rgba(0,0,0,.10)'; for (let y = 0; y < 512; y += 9) { c.beginPath(); c.moveTo(X, y); c.lineTo(X + 256, y); c.stroke(); } }
		for (let j = 0; j < m; j++) {
			c.fillStyle = 'rgba(0,0,0,.13)'; c.fillRect(X, j * h + h - 7, 256, 7);
			for (let i = 0; i < n; i++) {
				const x = X + i * w + w * .24, y = j * h + h * .2, a = w * .52, b = h * .54; c.fillStyle = '#f7f5ef'; c.fillRect(x - 5, y - 5, a + 10, b + 10); const q = c.createLinearGradient(0, y, 0, y + b); q.addColorStop(0, '#7f97a8'); q.addColorStop(1, '#25303a'); c.fillStyle = q; c.fillRect(x, y, a, b); c.fillStyle = '#f7f5ef'; c.fillRect(x + a / 2 - 2, y, 4, b); c.fillRect(x, y + b * .35, a, 4);
				if (k < 2 && i % 2 === 0) { c.fillStyle = 'rgba(40,44,50,.75)'; c.fillRect(x - 12, y + b - 16, a + 24, 3); for (let z = 0; z < 9; z++) c.fillRect(x - 12 + z * (a + 24) / 8, y + b - 16, 2, 22); }
				if (rnd() < .5) { e.fillStyle = `hsl(${rr(32, 46)},${rr(60, 90)}%,${rr(48, 72)}%)`; e.fillRect(x, y, a, b); e.fillStyle = 'rgba(0,0,0,.55)'; e.fillRect(x + a / 2 - 2, y, 4, b); }
			}
		}
	}
	const cm = tx(c), em = tx(e, 1), cep = new T.MeshStandardMaterial({map: cm, roughness: .85, emissive: 0xffffff, emissiveMap: em, emissiveIntensity: nt ? 1.1 : saat === 'aksam' ? .22 : 0});
	cep.onBeforeCompile = s => { s.vertexShader = s.vertexShader.replace('#include <uv_vertex>', '#include <uv_vertex>\nfloat sd=floor(fract(sin(dot(instanceMatrix[3].xz,vec2(12.9,78.2)))*43758.5)*3.);vec2 bu=abs(normal.y)>.5?vec2(.003,.999):vec2((uv.x*.98+.01+sd)/3.,uv.y);vMapUv=bu;vEmissiveMapUv=bu;'); };
	const renk = [0xf0e6d2, 0xe8d3b0, 0xd9b48f, 0xf4efe6, 0xcfd8d6, 0xe6c2a8, 0xc98f74, 0xefe2b8].map(x => new T.Color(x)), kiremit = [0xa8492e, 0x9b4229, 0xb85a38].map(x => new T.Color(x)), ev = [], cat = [];
	const dik = (x, z, yon, w, h, d, taban) => { const a = [x, taban + h / 2, z, yon, w, h, d], b = [x, taban + h, z, yon, w * 1.07, Math.min(2.6, d * .22), d * 1.07]; a.c = renk[Math.floor(rnd() * 8)]; b.c = kiremit[Math.floor(rnd() * 3)]; ev.push(a); cat.push(b); };
	for (let s = 0; s < Y.L; s += 9.5) for (let j = 0; j < 7; j++) { // yamaca basamak basamak yaslanan mahalle
		if (rnd() < .16 + j * .05) continue; Y.at(s + rr(-2, 2), 0, pt); const k = 1 - (W + 15 + j * 17 + rr(0, 6)) / Math.hypot(pt.x, pt.z), x = pt.x * k, z = pt.z * k, d = Y.near(x, z)[0]; if (d < W + 12 || out(x, z, Y.near(x, z)[1])) continue;
		const w = rr(8, 12), dd = rr(8, 11), h = rr(7, 14 + Math.min(j, 3) * 2); dik(x, z, Math.atan2(x, z) + Math.round(rnd()) * Math.PI + rr(-.12, .12), w, h + 4, dd, ray(x, z) - 4);
	}
	// ---- karşı kıyı: tepeler, ışıklı mahalleler
	const RK = 1010, ps = [], cl = [], ix = [], n = 260, ye = new T.Color(nt ? 0x0b1218 : saat === 'aksam' ? 0x4d5236 : 0x4c6236).lerp(hor, .32), tep = a => 46 + 92 * fbm(Math.cos(a) * 5 + 20, Math.sin(a) * 5 + 20);
	for (let i = 0; i <= n; i++) { const a = i / n * Math.PI * 2, h = tep(a); [[0, -12], [16, 2], [130, h * .62], [270, h], [470, h * .5]].forEach(([r, y]) => { ps.push(Math.cos(a) * (RK + r), y, Math.sin(a) * (RK + r)); const q = .82 + .36 * fbm(i * .7, r * .05); cl.push(ye.r * q, ye.g * q, ye.b * q); }); if (i < n) for (let j = 0; j < 4; j++) { const b = i * 5 + j; ix.push(b, b + 1, b + 5, b + 1, b + 6, b + 5); } }
	const kg = new T.BufferGeometry(); kg.setAttribute('position', new T.Float32BufferAttribute(ps, 3)); kg.setAttribute('color', new T.Float32BufferAttribute(cl, 3)); kg.setIndex(ix); kg.computeVertexNormals(); g.add(new T.Mesh(kg, new T.MeshStandardMaterial({vertexColors: true, roughness: 1, side: T.DoubleSide})));
	for (let i = 0; i < 620; i++) { const a = rr(0, 6.283), r = 14 + Math.pow(rnd(), 1.4) * 235, h = tep(a), y = r < 16 ? 0 : r < 130 ? 2 + (h * .62 - 2) * (r - 16) / 114 : h * .62 + h * .38 * (r - 130) / 140, w = rr(12, 24), hh = rr(9, 24); dik(Math.cos(a) * (RK + r), Math.sin(a) * (RK + r), Math.PI / 2 - a, w, hh + 6, rr(11, 17), y - 6); }
	inst(new T.BoxGeometry(1, 1, 1), cep, ev); inst(cati(1, 1, 1), new T.MeshStandardMaterial({color: 0xffffff, roughness: .85, side: T.DoubleSide}), cat, 0);
	// ---- camiler
	const kub = (r, x, y, z) => new T.SphereGeometry(r, 20, 10, 0, 6.2832, 0, Math.PI / 2).translate(x, y, z), tas = [], kur = [];
	tas.push(kutu(30, 13, 30, 0, 6.5, 0), kutu(22, 6, 22, 0, 16, 0), new T.CylinderGeometry(10.6, 10.6, 5, 24).translate(0, 20, 0), kutu(30, 8, 20, 0, 4, 26)); kur.push(kub(10.8, 0, 22, 0));
	for (const [x, z] of [[1, 1], [1, -1], [-1, 1], [-1, -1]]) { kur.push(kub(4.4, x * 10.5, 13, z * 10.5), new T.ConeGeometry(1.55, 9, 12).translate(x * 17.5, 49, z * 17.5)); tas.push(new T.CylinderGeometry(1.15, 1.45, 45, 12).translate(x * 17.5, 22, z * 17.5)); for (const y of [27, 36]) tas.push(new T.CylinderGeometry(2.1, 1.5, 1.4, 12).translate(x * 17.5, y, z * 17.5)); }
	for (const [x, z] of [[1, 0], [-1, 0], [0, 1], [0, -1]]) kur.push(kub(7.6, x * 8, 15, z * 8));
	const ca = [birles(tas), birles(kur)], cmt = [new T.MeshStandardMaterial({color: 0xd9d2c4, roughness: .85, emissive: nt ? 0xffb45e : 0, emissiveIntensity: .5}), new T.MeshStandardMaterial({color: 0x76858f, roughness: .5, metalness: .45, emissive: nt ? 0x5a7da0 : 0, emissiveIntensity: .25})], cy = [];
	for (const f of [.09, .37, .63, .86]) { Y.at(Y.L * f, 0, pt); const k = 1 - 78 / Math.hypot(pt.x, pt.z), x = pt.x * k, z = pt.z * k; if (Y.near(x, z)[0] > 45) cy.push([x, ray(x, z) - 1, z, Math.atan2(x, z), 1]); }
	for (const a of [.6, 1.9, 3.3, 4.9]) cy.push([Math.cos(a) * (RK + 175), tep(a) * .74 - 4, Math.sin(a) * (RK + 175), Math.PI / 2 - a, 1.55]);
	ca.forEach((q, i) => inst(q, cmt[i], cy));
	// ---- Boğaz köprüsü: yolun üstünden geçip karşı kıyıya uzanır
	const ko = new T.Group(), cel = new T.MeshStandardMaterial({color: 0xa9b1b8, metalness: .35, roughness: .5, emissive: nt ? 0x8f2440 : 0, emissiveIntensity: .16}), S0 = Y.L * .22; Y.at(S0, 0, pt); const R0 = Math.hypot(pt.x, pt.z), an = Math.atan2(pt.z, pt.x), D = 58, x0 = R0 + 34, x1 = RK - 8, pr = [];
	pr.push(kutu(RK + 150 - R0 + 190, 3, 26, (RK + 150 + R0 - 190) / 2, D, 0));
	for (const x of [x0, x1]) for (const z of [13.5, -13.5]) pr.push(kutu(6.5, 132, 5, x, 54, z)); for (const x of [x0, x1]) for (const y of [D - 6, 88, 116]) pr.push(kutu(5, 5, 24, x, y, 0));
	for (let x = R0 - 180; x < R0 - 24; x += 44) for (const z of [9, -9]) pr.push(kutu(4, D + 30, 4, x, D / 2 - 15, z));
	const kablo = x => { const u = (x - x0) / (x1 - x0); return D + 5 + (119 - D - 5) * (2 * u - 1) ** 2; };
	for (const z of [13.5, -13.5]) { const l = [new T.Vector3(x0 - 150, D, z)]; for (let i = 0; i <= 40; i++) { const x = x0 + (x1 - x0) * i / 40; l.push(new T.Vector3(x, kablo(x), z)); } l.push(new T.Vector3(x1 + 140, D, z)); pr.push(new T.TubeGeometry(new T.CatmullRomCurve3(l, false, 'catmullrom', .1), 90, .75, 5)); }
	for (let i = 1; i < 48; i++) { const x = x0 + (x1 - x0) * i / 48, y = kablo(x); for (const z of [13.5, -13.5]) pr.push(kutu(.35, y - D, .35, x, (y + D) / 2, z)); }
	const kmesh = new T.Mesh(birles(pr), cel); kmesh.castShadow = true; ko.add(kmesh);
	if (nt) { const q = []; for (let i = 0; i <= 90; i++) { const x = x0 + (x1 - x0) * i / 90; for (const z of [13.6, -13.6]) q.push(kutu(1.1, 1.1, 1.1, x, kablo(x) + .8, z), kutu(1.3, .7, .5, x, D + 1.6, z)); } ko.add(new T.Mesh(birles(q), new T.MeshBasicMaterial({color: new T.Color(3.2, .5, .9)}))); }
	ko.rotation.y = -an; g.add(ko);
	// ---- Kız Kulesi
	Y.at(Y.L * .52, 0, pt); { const k = 1 + 95 / Math.hypot(pt.x, pt.z), q = new T.Group(), tm = new T.MeshStandardMaterial({color: 0xefe7d8, roughness: .85, emissive: nt ? 0xffb868 : 0, emissiveIntensity: .55}); q.add(new T.Mesh(new T.CylinderGeometry(17, 20, 5, 28), new T.MeshStandardMaterial({color: 0x8d8678, roughness: 1})), new T.Mesh(birles([kutu(17, 7, 11, -3, 5.5, 0), kutu(8, 19, 8, 6, 11, 0), new T.CylinderGeometry(3.4, 3.6, 5, 16).translate(6, 23, 0)]), tm), new T.Mesh(birles([cati(17.8, 3, 11.8, 9).translate(-3, 0, 0), new T.ConeGeometry(4.3, 4, 16).translate(6, 27.4, 0), new T.CylinderGeometry(.15, .15, 7, 6).translate(6, 32, 0)]), new T.MeshStandardMaterial({color: 0x5d6a72, metalness: .3, roughness: .5, side: T.DoubleSide}))); q.position.set(pt.x * k, -9, pt.z * k); q.rotation.y = -Math.atan2(pt.z, pt.x); g.add(q); }
	// ---- vapurlar: kıyı boyunca ağır ağır gider
	const vb = boya(birles([(() => { const s = new T.Shape(); s.moveTo(-26, -4.6); s.lineTo(20, -4.6); s.quadraticCurveTo(27, -3, 31, 0); s.quadraticCurveTo(27, 3, 20, 4.6); s.lineTo(-26, 4.6); s.quadraticCurveTo(-30, 0, -26, -4.6); return new T.ExtrudeGeometry(s, {depth: 3.4, bevelEnabled: false}).rotateX(-Math.PI / 2); })()]), 0x23282d), vu = boya(birles([kutu(47, 3, 8.6, -2, 4.9, 0), kutu(38, 2.7, 7.8, -3, 7.8, 0), kutu(7, 2.6, 6, 13, 10.4, 0)]), 0xf3f1ea), vs = boya(birles([kutu(45, 1.1, 8.75, -2, 5.2, 0), kutu(36, 1, 7.95, -3, 8, 0)]), nt ? 0xffd58a : 0x35424d), vf = boya(new T.CylinderGeometry(1.5, 1.7, 6, 14).translate(-4, 12, 0).toNonIndexed(), 0xe8b92e), vk = boya(new T.CylinderGeometry(1.6, 1.6, 1.3, 14).translate(-4, 15.2, 0).toNonIndexed(), 0x15181b); [vf, vk].forEach(q => q.deleteAttribute('uv'));
	const vg = mergeGeometries([vb, vu, vf, vk]), vm = new T.MeshStandardMaterial({vertexColors: true, roughness: .6}), wm = new T.MeshBasicMaterial({vertexColors: true, color: nt ? new T.Color(1.8, 1.8, 1.8) : 0xffffff}), iz = (() => { const q = cv(256, 64), l = q.createLinearGradient(0, 0, 256, 0); l.addColorStop(0, 'rgba(255,255,255,0)'); l.addColorStop(1, 'rgba(255,255,255,.75)'); q.fillStyle = l; q.beginPath(); q.moveTo(256, 24); q.lineTo(0, 4); q.lineTo(0, 60); q.lineTo(256, 40); q.fill(); return new T.MeshBasicMaterial({map: tx(q), transparent: true, depthWrite: false, opacity: nt ? .25 : .7}); })(), vp = [];
	for (let i = 0; i < 7; i++) { const q = new T.Group(); q.add(new T.Mesh(vg, vm), new T.Mesh(vs, wm)); const w = new T.Mesh(new T.PlaneGeometry(90, 18).rotateX(-Math.PI / 2), iz); w.position.set(-68, 1.5, 0); q.add(w); g.add(q); vp.push([q, 760 + i % 3 * 80, i * .9, (i % 2 ? 1 : -1) * rr(5, 8)]); }
	up.push(t => { for (const [q, r, a0, v] of vp) { const a = a0 + v * t / r; q.position.set(Math.cos(a) * r, -10.6 + Math.sin(t * .7 + a0) * .25, Math.sin(a) * r); q.rotation.y = -a - Math.PI / 2 * Math.sign(v); } });
	// ---- sahil lambaları
	const lp = []; for (let s = 0; s < Y.L; s += 34) { Y.at(s, 0, pt); const dis = Math.hypot(pt.x, pt.z); let k = 1; Y.at(s, W + 1.5, pt); if (Math.hypot(pt.x, pt.z) < dis) { k = -1; Y.at(s, -W - 1.5, pt); } lp.push([pt.x, pt.y - .3, pt.z, Y.yaw + (k > 0 ? Math.PI : 0), 1]); }
	inst(birles([new T.CylinderGeometry(.06, .11, 6.4, 8).translate(0, 3.2, 0), kutu(1.7, .07, .09, -.8, 6.35, 0)]), new T.MeshStandardMaterial({color: 0x2c3238, metalness: .6, roughness: .45}), lp); inst(kutu(.6, .1, .24, -1.5, 6.29, 0), new T.MeshBasicMaterial({color: nt ? new T.Color(4, 3.3, 2.3) : 0xc8ccd0}), lp, 0);
	if (nt) { const q = cv(128, 128), l = q.createRadialGradient(64, 64, 0, 64, 64, 64); l.addColorStop(0, 'rgba(255,220,165,.5)'); l.addColorStop(1, 'rgba(255,190,120,0)'); q.fillStyle = l; q.fillRect(0, 0, 128, 128); inst(new T.PlaneGeometry(1, 1).rotateX(-Math.PI / 2), new T.MeshBasicMaterial({map: tx(q), transparent: true, blending: T.AdditiveBlending, depthWrite: false, opacity: .55}), lp.map(a => [a[0] - Math.cos(a[3]) * 2.4, a[1] + .36, a[2] + Math.sin(a[3]) * 2.4, 0, 17, 1, 17]), 0).renderOrder = 3; }
}

export function kapadokya(o) {
	const {g, Y, H, inst, ray, rr, rnd, nt, saat, up, noise, fbm, DK, scene} = o, pt = new T.Vector3(), W = H.w / 2;
	// ---- peri bacaları: gövde açık tüf, başında koyu şapka
	const BC = [[[1, 0], [.86, .12], [.66, .34], [.5, .56], [.38, .72], [.31, .79]], [[1, 0], [.8, .16], [.63, .42], [.46, .68], [.27, .88], [.05, 1]], [[1, 0], [.9, .1], [.78, .3], [.66, .5], [.52, .66], [.42, .76]]];
	const sk = [[.30, .77], [.56, .80], [.53, .86], [.30, .94], [.02, 1]], mk = new T.MeshStandardMaterial({map: DK.kaya, vertexColors: true, roughness: 1});
	const geo = BC.map((P, v) => {
		const l = [[P, 0]]; if (v !== 1) l.push([sk, 1]);
		return mergeGeometries(l.map(([p, sap]) => { const q = new T.LatheGeometry(new T.SplineCurve(p.map(a => new T.Vector2(a[0], a[1]))).getPoints(sap ? 9 : 16), 18), a = q.attributes.position, col = [], uv = q.attributes.uv; for (let i = 0; i < a.count; i++) { const x = a.getX(i), y = a.getY(i), z = a.getZ(i), t = Math.atan2(z, x), r = 1 + (noise(Math.cos(t) * 2.2 + v * 9 + 9, Math.sin(t) * 2.2 + y * 4 + 9) - .5) * (sap ? .28 : .42) + (sap ? 0 : .06 * Math.sin(t * 7 + v)); a.setXYZ(i, x * r, y, z * r); const s = .9 + .16 * Math.sin(y * 34 + v) + .14 * (noise(t * 3 + 9, y * 9) - .5), k = sap ? [.62, .47, .38] : [2.5 - y * .25, 2.05 - y * .2, 1.62 - y * .1]; col.push(k[0] * s, k[1] * s, k[2] * s); uv.setXY(i, uv.getX(i) * 3, y * 2.2); } q.setAttribute('color', new T.Float32BufferAttribute(col, 3)); q.computeVertexNormals(); return q; }));
	}), bl = [[], [], []], dl = [];
	const koy = (x, z, h) => { const d = Y.near(x, z)[0], r = h * rr(.24, .36); if (d < W + 5 + r) return; const v = Math.floor(rnd() * 3), y = ray(x, z) - 1.2; bl[v].push([x, y, z, rr(0, 6.28), r, h, r]); if (h > 9 && d < 90) for (let i = 0; i < 3; i++) if (rnd() < .6) { const a = rr(0, 6.28), t = rr(.18, .5), q = r * (.92 - t * .85); dl.push([x + Math.cos(a) * q, y + h * t, z + Math.sin(a) * q, -a, .8, rr(1, 1.7), rr(.7, 1.2)]); } };
	for (let s = 0; s < Y.L; s += 24) { if (rnd() < .3) continue; const k = rnd() < .5 ? 1 : -1, d = W + 10 + Math.pow(rnd(), 1.6) * 70; for (let i = 0, n = 2 + rnd() * 6; i < n; i++) { Y.at(s + rr(-14, 14), k * (d + rr(-8, 14)), pt); koy(pt.x, pt.z, rr(5, 13 + d * .16)); } }
	for (let i = 0; i < 520; i++) { const x = rr(-820, 820), z = rr(-860, 860); if (fbm(x * .008 + 3, z * .008) > .47) koy(x, z, rr(9, 34)); }
	bl.forEach((l, v) => inst(geo[v], mk, l)); inst(new T.BoxGeometry(1, 1, 1), new T.MeshStandardMaterial({color: 0x17110d, roughness: 1}), dl, 0);
	// ---- Uçhisar: kayaya oyulmuş kale
	{ const q = geo[0].clone(), m = new T.Mesh(q, mk); m.scale.set(92, 118, 78); m.position.set(0, ray(0, 0) - 14, 0); g.add(m); const w = []; for (let i = 0; i < 90; i++) { const a = rr(0, 6.28), t = rr(.12, .6), r = 1 - t * .82; w.push([Math.cos(a) * r * 92, ray(0, 0) - 14 + 118 * t, Math.sin(a) * r * 78, -a, 5, rr(2.4, 4.4), rr(2, 3.4)]); } inst(new T.BoxGeometry(1, 1, 1), new T.MeshBasicMaterial({color: nt ? new T.Color(1.5, .95, .45) : 0x2a1d15}), w, 0); }
	// ---- balonlar
	const pf = [[.02, -1.0], [.17, -.98], [.30, -.86], [.62, -.45], [.90, -.02], [1, .34], [.93, .66], [.70, .90], [.36, 1.03], [.02, 1.06]], pal = [[0xd8342b, 0xf6c335], [0x1f6fc4, 0xf4f1e6], [0xe8742a, 0x7a2f8f], [0x2f9d57, 0xf6d55c], [0xc7356a, 0xf7efe2], [0x243b8f, 0xf08c2e]], bm = new T.MeshStandardMaterial({vertexColors: true, roughness: .7, side: T.DoubleSide, emissive: nt ? 0xffb060 : saat === 'aksam' ? 0x40200a : 0, emissiveIntensity: nt ? 1.5 : .5}), sm = new T.MeshStandardMaterial({color: 0x6b4526, roughness: 1}), sepet = birles([kutu(.17, .13, .17, 0, -1.33, 0), ...[[1, 1], [1, -1], [-1, 1], [-1, -1]].map(([x, z]) => kutu(.007, .3, .007, x * .08, -1.13, z * .08))]), ba = [];
	if (nt) bm.onBeforeCompile = s => { s.fragmentShader = s.fragmentShader.replace('#include <emissivemap_fragment>', 'totalEmissiveRadiance*=vColor.rgb;'); }; // içindeki alev kumaşın rengini aydınlatır
	const bg = pal.map(([a, b], n) => { const q = new T.LatheGeometry(new T.SplineCurve(pf.map(p => new T.Vector2(...p))).getPoints(24), 24).toNonIndexed(), p = q.attributes.position, col = new Float32Array(p.count * 3), A = new T.Color(a), B = new T.Color(b); for (let i = 0; i < p.count; i += 3) { const x = (p.getX(i) + p.getX(i + 1) + p.getX(i + 2)) / 3, y = (p.getY(i) + p.getY(i + 1) + p.getY(i + 2)) / 3, z = (p.getZ(i) + p.getZ(i + 1) + p.getZ(i + 2)) / 3, d = Math.floor((Math.atan2(z, x) / 6.2832 + .5) * 24), k = n % 3 === 1 ? (d + Math.floor((y + 1) * 5)) % 2 : n % 3 === 2 ? (y > .1 && y < .55 ? 1 : d % 4 === 0 ? 1 : 0) : (d >> 1) % 2; for (let j = 0; j < 3; j++) (k ? B : A).toArray(col, (i + j) * 3); } q.setAttribute('color', new T.BufferAttribute(col, 3)); q.computeVertexNormals(); return q; });
	for (let i = 0; i < 26; i++) { const q = new T.Group(), s = rr(8.5, 11.5), a = rr(0, 6.28), r = i < 14 ? 0 : rr(500, 1100); q.add(new T.Mesh(bg[i % 6], bm), new T.Mesh(sepet, sm)); if (nt || saat === 'aksam') { const f = new T.Mesh(new T.ConeGeometry(.05, .22, 8).translate(0, -.98, 0), new T.MeshBasicMaterial({color: new T.Color(4, 2, .5)})); q.add(f); } q.scale.setScalar(s); if (r) q.position.set(Math.cos(a) * r, rr(90, 260), Math.sin(a) * r); else { Y.at(Y.L * i / 14 + rr(-40, 40), (rnd() < .5 ? 1 : -1) * rr(38, 120), pt); q.position.set(pt.x, ray(pt.x, pt.z) + rr(34, 105), pt.z); } q.rotation.y = rr(0, 6); g.add(q); ba.push([q, q.position.clone(), rr(0, 6)]); }
	up.push(t => { for (const [q, p, f] of ba) q.position.set(p.x + Math.sin(t * .03 + f) * 14, p.y + Math.sin(t * .11 + f) * 5, p.z + Math.cos(t * .026 + f) * 14); });
}

export function yayla(o) {
	const {g, Y, H, inst, ray, rr, rnd, nt, saat, hor, hava, cv, tx, fbm, DK} = o, pt = new T.Vector3(), W = H.w / 2;
	// ---- ahşap yayla evleri: taş taban, tahta duvar, paslı teneke ya da hartama çatı
	const c = cv(512, 256), e = cv(512, 256); e.fillStyle = '#000'; e.fillRect(0, 0, 512, 256); for (let y = 0; y < 256; y += 16) { c.fillStyle = `hsl(${rr(22, 30)},${rr(30, 42)}%,${rr(26, 38)}%)`; c.fillRect(0, y, 512, 16); c.fillStyle = 'rgba(0,0,0,.4)'; c.fillRect(0, y + 14, 512, 2); } if (DK.kaya?.image) c.drawImage(DK.kaya.image, 0, 0, 512, 160, 0, 190, 512, 66);
	for (const x of [60, 190, 330, 440]) { c.fillStyle = '#efe9da'; c.fillRect(x - 5, 65, 58, 74); c.fillStyle = '#20282c'; c.fillRect(x, 70, 48, 64); c.fillStyle = '#efe9da'; c.fillRect(x + 22, 70, 4, 64); c.fillRect(x, 98, 48, 4); if (rnd() < .8) { e.fillStyle = '#ffc266'; e.fillRect(x, 70, 48, 64); } }
	const wm = new T.MeshStandardMaterial({map: tx(c), roughness: .95, emissive: 0xffffff, emissiveMap: tx(e), emissiveIntensity: nt ? 1.4 : hava === 'sis' ? .5 : saat === 'aksam' ? .3 : 0}), ev = [], ct = [], bc = [], pas = [0x7d4a33, 0x5e6166, 0x8a5a3c, 0x4f5a5e].map(x => new T.Color(x));
	const evK = (x, z, yon) => { const w = rr(8, 12), d = rr(6.5, 8.5), h = rr(4.6, 6.2), y = ray(x, z) - 1.1; ev.push([x, y + h / 2, z, yon, w, h, d]); const a = [x, y + h - .05, z, yon, w * 1.16, rr(2.4, 3.2), d * 1.22]; a.c = pas[Math.floor(rnd() * 4)]; ct.push(a); bc.push([x + Math.cos(yon) * w * .28, y + h + 2.1, z - Math.sin(yon) * w * .28, yon, .8, 2.6, .8]); };
	for (let s = 30; s < Y.L; s += rr(46, 120)) { const k = rnd() < .5 ? 1 : -1, n = 1 + rnd() * 4; for (let i = 0; i < n; i++) { Y.at(s + i * 17 + rr(-3, 3), k * (W + rr(15, 30) + (i % 2) * 14), pt); if (Y.near(pt.x, pt.z)[0] > W + 11) evK(pt.x, pt.z, Y.yaw + Math.PI / 2 + rr(-.35, .35)); } }
	for (let i = 0; i < 110; i++) { const x = rr(-620, 620), z = rr(-660, 660); if (Y.near(x, z)[0] > 40 && fbm(x * .01, z * .01) > .5) evK(x, z, rr(0, 6)); }
	inst(new T.BoxGeometry(1, 1, 1), wm, ev); inst(cati(1, 1, 1), new T.MeshStandardMaterial({color: 0xffffff, roughness: .7, metalness: .25, side: T.DoubleSide}), ct); inst(new T.BoxGeometry(1, 1, 1), new T.MeshStandardMaterial({color: 0x8c867c, roughness: 1}), bc);
	// ---- inekler ve koyunlar
	const top = (r, x, y, z, a, b, d) => new T.SphereGeometry(r, 9, 7).scale(a, b, d).translate(x, y, z), bac = (x, z, h, w) => kutu(w, h, w, x, h / 2, z);
	const inek = r => mergeGeometries([boya(birles([top(1, 0, 1.12, 0, .38, .42, .92), top(1, 0, 1.38, .98, .2, .24, .34), kutu(.24, .4, .4, 0, 1.3, .8)]), r[0]), boya(birles([top(1, .12, 1.22, .1, .3, .33, .36), top(1, -.1, 1.16, -.45, .32, .35, .28), top(1, 0, 1.32, 1.22, .14, .14, .13)]), r[1]), boya(birles([bac(.24, .55, .85, .13), bac(-.24, .55, .85, .13), bac(.24, -.6, .85, .13), bac(-.24, -.6, .85, .13), kutu(.44, .06, .06, 0, 1.6, .92)]), r[2])]);
	const koyun = mergeGeometries([boya(birles([top(1, 0, .62, 0, .33, .31, .5)]), 0xe9e2d2), boya(birles([top(1, 0, .78, .55, .13, .16, .2), bac(.14, .28, .42, .08), bac(-.14, .28, .42, .08), bac(.14, -.28, .42, .08), bac(-.14, -.28, .42, .08)]), 0x2c2723)]);
	const hm = new T.MeshStandardMaterial({vertexColors: true, roughness: .95}), hl = [[], [], []];
	for (let s = 10; s < Y.L; s += rr(26, 80)) { const k = rnd() < .5 ? 1 : -1, tur = Math.floor(rnd() * 3), n = tur === 2 ? 5 + rnd() * 7 : 1 + rnd() * 4, d = W + rr(8, 34); for (let i = 0; i < n; i++) { Y.at(s + rr(-9, 9), k * (d + rr(-3, 9)), pt); if (Y.near(pt.x, pt.z)[0] > W + 5) hl[tur].push([pt.x, ray(pt.x, pt.z) - .03, pt.z, rr(0, 6.28), rr(.92, 1.12)]); } }
	inst(inek([0xf0ebe2, 0x1f1c1a, 0x2a2522]), hm, hl[0]); inst(inek([0x8a4f28, 0x74401f, 0x3a2415]), hm, hl[1]); inst(koyun, hm, hl[2]);
	// ---- tahta çit
	const dr = [], ks = []; let ac = false, sol = 0; for (const k of [1, -1]) for (let s = 0; s < Y.L; s += 2.6) { if (--sol < 0) { ac = !ac; sol = Math.floor(ac ? rr(18, 50) : rr(12, 46)); } if (!ac || Math.abs(Y.K[Math.floor(s / Y.d) % Y.N]) > .003) continue; Y.at(s, k * (W + 3.7), pt); const y = Math.max(ray(pt.x, pt.z), pt.y - .75), yw = Y.yaw; dr.push([pt.x, y + .45, pt.z, yw, .13, 1.35, .13]); for (const h of [.45, .85]) ks.push([pt.x + Math.sin(yw) * 1.3, y + h, pt.z + Math.cos(yw) * 1.3, yw, .06, .11, 2.75]); }
	const odun = new T.MeshStandardMaterial({color: 0x7b6148, roughness: 1}); inst(new T.BoxGeometry(1, 1, 1), odun, dr); inst(new T.BoxGeometry(1, 1, 1), odun, ks);
	// ---- vadide asılı sis
	const q = cv(256, 128); for (let i = 0; i < 26; i++) { const x = rr(50, 206), y = rr(48, 84), r = rr(18, 46), l = q.createRadialGradient(x, y, 0, x, y, r); l.addColorStop(0, 'rgba(255,255,255,.22)'); l.addColorStop(1, 'rgba(255,255,255,0)'); q.fillStyle = l; q.fillRect(0, 0, 256, 128); }
	const sm = new T.SpriteMaterial({map: tx(q), color: hor.clone().lerp(new T.Color(1, 1, 1), nt ? .02 : .35), transparent: true, depthWrite: false, opacity: nt ? .4 : .8, fog: false}); for (let i = 0; i < 44; i++) { const a = rr(0, 6.28), r = i < 16 ? rr(120, 330) : rr(640, 1150), s = new T.Sprite(sm), b = rr(140, 330); s.scale.set(b, b * .32, 1); s.position.set(Math.cos(a) * r, rr(26, 95), Math.sin(a) * r); s.renderOrder = 4; g.add(s); }
}
