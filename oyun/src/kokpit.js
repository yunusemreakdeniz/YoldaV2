import * as T from 'three';
import {RoundedBoxGeometry} from 'three/addons/geometries/RoundedBoxGeometry.js';

/**
 * Sürücü koltuğundan görünüm. Kabuk (direkler, tavan, kapılar, koltuklar) araba modelinin kendi içi; torpido, direksiyon,
 * gösterge ve orta ekran ayrıntılı çizilir. Araba ölçüsünde: +z ileri, +x sürücü tarafı, y yerden yükseklik.
 */
export const GOZ = [.365, 1.185, -.12];
const cv = (w, h) => { const c = document.createElement('canvas'); c.width = w; c.height = h; return c.getContext('2d'); };
const YAZI = (k, p) => `${k} ${p}px Roboto,"Segoe UI",sans-serif`;

function deri() { // ince deri dokusu
	const n = 128, c = cv(n, n), d = c.createImageData(n, n), h = new Float32Array(n * n), R = i => { const x = Math.sin(i * 127.1 + 3.7) * 43758.5453; return x - Math.floor(x); };
	const P = []; for (let i = 0; i < 420; i++) P.push([R(i) * n, R(i + 999) * n]);
	for (let y = 0; y < n; y++) for (let x = 0; x < n; x++) { let a = 99, b = 99; for (const p of P) { let dx = Math.abs(p[0] - x), dy = Math.abs(p[1] - y); dx = Math.min(dx, n - dx); dy = Math.min(dy, n - dy); const q = Math.hypot(dx, dy); if (q < a) { b = a; a = q; } else if (q < b) b = q; } h[y * n + x] = Math.min(1, (b - a) * .55); }
	for (let y = 0; y < n; y++) for (let x = 0; x < n; x++) { const g = (X, Y) => h[((Y + n) % n) * n + (X + n) % n], a = (g(x - 1, y) - g(x + 1, y)) * .5, b = (g(x, y - 1) - g(x, y + 1)) * .5, l = Math.hypot(a, b, 1), i = (y * n + x) * 4; d.data[i] = 127 + a / l * 127; d.data[i + 1] = 127 + b / l * 127; d.data[i + 2] = 127 + 127 / l; d.data[i + 3] = 255; }
	c.putImageData(d, 0, 0); const t = new T.CanvasTexture(c.canvas); t.wrapS = t.wrapT = T.RepeatWrapping; t.anisotropy = 4; return t;
}

/** Kenar çizgisi (z,y) verilen parçayı arabanın eni boyunca uzatır; orta kısım hafifçe öne doğru kavislidir. */
function profil(P, x0, x1, kav = .05, n = 28, yumusak = 1) {
	const pos = [], uv = [], ix = [], m = P.length; let u = 0; const U = P.map((p, i) => i ? u += Math.hypot(p[0] - P[i - 1][0], p[1] - P[i - 1][1]) : 0);
	for (let i = 0; i <= n; i++) { const x = x0 + (x1 - x0) * i / n, k = kav * (x * x) / .55; P.forEach(([z, y], j) => { pos.push(x, y, z - k); uv.push(x * 9, U[j] * 9); }); }
	for (let i = 0; i < n; i++) for (let j = 0; j < m - 1; j++) { const a = i * m + j, b = a + m; ix.push(a, a + 1, b, b, a + 1, b + 1); }
	const g = new T.BufferGeometry(); g.setAttribute('position', new T.Float32BufferAttribute(pos, 3)); g.setAttribute('uv', new T.Float32BufferAttribute(uv, 2)); g.setIndex(ix); if (!yumusak) return g.toNonIndexed(); g.computeVertexNormals(); return g;
}
/** Köşeleri yumuşatılmış çizgi. */
const yuvar = (P, r = .02) => { const o = []; P.forEach((p, i) => { if (!i || i === P.length - 1) { o.push(p); return; } const a = P[i - 1], b = P[i + 1], la = Math.hypot(a[0] - p[0], a[1] - p[1]), lb = Math.hypot(b[0] - p[0], b[1] - p[1]), q = Math.min(r, la / 2.05, lb / 2.05), A = [p[0] + (a[0] - p[0]) * q / la, p[1] + (a[1] - p[1]) * q / la], B = [p[0] + (b[0] - p[0]) * q / lb, p[1] + (b[1] - p[1]) * q / lb]; for (let t = 0; t <= 4; t++) { const s = t / 4; o.push([0, 1].map(e => A[e] * (1 - s) * (1 - s) + 2 * p[e] * s * (1 - s) + B[e] * s * s)); } }); return o; };

/** @param gece gece mi  @param ufuk ufkun rengi (camdan içeri dolan ışık) */
export function kokpit(kabin, gece, ufuk, yagis = '') {
	const k = new T.Group(), dk = deri(), S = (c, m, r, o) => new T.MeshStandardMaterial({color: c, metalness: m, roughness: r, side: T.DoubleSide, ...o}), e = gece ? .8 : .62;
	const M = {ped: S(0x191a1d, 0, .82, {normalMap: dk, normalScale: new T.Vector2(.55, .55), envMapIntensity: e}), alt: S(0x232428, 0, .78, {normalMap: dk, normalScale: new T.Vector2(.5, .5), envMapIntensity: e}), piyano: S(0x050607, .1, .09, {envMapIntensity: .9}), krom: S(0xb4bac0, .95, .3, {envMapIntensity: .9}), koyu: S(0x0b0c0d, 0, .7, {envMapIntensity: e}), deri: S(0x131417, 0, .56, {normalMap: dk, normalScale: new T.Vector2(.5, .5), envMapIntensity: .8})};
	const ek = (g, m, x = 0, y = 0, z = 0, p = k) => { const q = new T.Mesh(g, m); q.position.set(x, y, z); p.add(q); return q; };
	// kabuk: üstü açık gri döşeme, altı koyu
	const g0 = kabin.clone(), p0 = g0.attributes.position, col = new Float32Array(p0.count * 3); for (let i = 0; i < p0.count; i++) { const y = p0.getY(i), z = p0.getZ(i), t = z > -.55 || y > 1.3 ? T.MathUtils.smoothstep(y, .985, 1.03) : 0, a = [.018, .019, .021], b = [.40, .39, .37]; for (let j = 0; j < 3; j++) col[i * 3 + j] = a[j] + (b[j] - a[j]) * t; }
	g0.setAttribute('color', new T.BufferAttribute(col, 3)); const km = new T.MeshStandardMaterial({vertexColors: true, roughness: .92, envMapIntensity: e * .5, side: T.DoubleSide}), isik = {value: ufuk.clone().lerp(new T.Color(1, 1, 1), .35).multiplyScalar(gece ? .17 : .30)}; km.onBeforeCompile = q => { q.uniforms.isik = isik; q.fragmentShader = q.fragmentShader.replace('uniform vec3 diffuse;', 'uniform vec3 diffuse,isik;').replace('#include <emissivemap_fragment>', '#include <emissivemap_fragment>\ntotalEmissiveRadiance+=vColor.rgb*isik;'); }; ek(g0, km);
	// torpido: üst yastık, parlak şerit, alt yastık
	ek(profil(yuvar([[1.34, .972], [1.2, .974], [.98, .972], [.76, .962], [.70, .945], [.695, .925], [.735, .915]], .03), -.76, .76), M.ped);
	ek(profil(yuvar([[.735, .916], [.728, .898], [.724, .872], [.73, .866]], .006), -.76, .76), M.piyano);
	ek(profil([[.7245, .8745], [.7195, .8715], [.7235, .8685]], -.76, .76), M.krom);
	ek(profil(yuvar([[.735, .867], [.675, .855], [.655, .82], [.67, .74], [.74, .62], [.86, .52]], .035), -.76, .76), M.alt);
	const dikis = new T.LineDashedMaterial({color: 0x8b9098, dashSize: .007, gapSize: .004}); { const q = []; for (let i = 0; i <= 60; i++) { const x = -.75 + 1.5 * i / 60; q.push(new T.Vector3(x, .9495, .6985 - .05 * x * x / .55)); } const l = new T.Line(new T.BufferGeometry().setFromPoints(q), dikis); l.computeLineDistances(); k.add(l); }
	// yan havalandırmalar: dik, krom çerçeveli
	for (const x of [.66, -.66]) { const v = new T.Group(); v.position.set(x, .885, .668); v.rotation.y = x > 0 ? .1 : -.1; k.add(v); ek(new RoundedBoxGeometry(.105, .078, .05, 3, .016), M.krom, 0, 0, .004, v); ek(new RoundedBoxGeometry(.094, .067, .05, 3, .012), M.koyu, 0, 0, -.001, v); for (let i = -2; i < 3; i++) ek(new T.BoxGeometry(.086, .0035, .02), M.piyano, 0, i * .0125, -.024, v).rotation.x = .35; }
	// orta havalandırmalar ve klima
	for (const x of [.055, -.115]) { ek(new RoundedBoxGeometry(.142, .034, .03, 3, .01), M.krom, x, .846, .668); ek(new RoundedBoxGeometry(.134, .027, .03, 3, .008), M.koyu, x, .846, .665); for (let i = -1; i < 2; i++) ek(new T.BoxGeometry(.126, .0025, .01), M.piyano, x, .846 + i * .008, .652); }
	ek(new RoundedBoxGeometry(.33, .062, .03, 3, .012), M.piyano, -.03, .778, .650).rotation.x = .12;
	const kl = cv(512, 96); kl.fillStyle = '#050607'; kl.fillRect(0, 0, 512, 96); kl.fillStyle = '#cfe6ff'; kl.textAlign = 'center'; kl.textBaseline = 'middle'; kl.font = YAZI(600, 44); kl.fillText('21,5°', 112, 50); kl.fillText('21,5°', 410, 50); kl.font = YAZI(500, 26); kl.fillText('AUTO', 256, 32); for (let i = 0; i < 7; i++) { kl.globalAlpha = i < 3 ? 1 : .3; kl.fillRect(196 + i * 18, 58, 12, 12); }
	const kt = new T.CanvasTexture(kl.canvas); kt.colorSpace = T.SRGBColorSpace; const ks = ek(new T.PlaneGeometry(.30, .052), new T.MeshBasicMaterial({map: kt, color: new T.Color().setScalar(gece ? .9 : .8)}), -.03, .7790, .6335); ks.rotation.set(-.12, Math.PI, 0, 'YXZ');
	for (const x of [.122, -.182]) { const d = ek(new T.CylinderGeometry(.0165, .0175, .02, 24), M.krom, x, .742, .640); d.rotation.x = Math.PI / 2 - .1; ek(new T.CylinderGeometry(.0135, .0135, .022, 24), M.koyu, x, .742, .639).rotation.x = Math.PI / 2 - .1; }
	// sürücü göstergesinin siperliği ve ekranı
	const sip = new T.Group(); sip.position.set(.365, .934, .70); k.add(sip);
	{ const s = new T.Shape(), a = .185, b = .062; s.moveTo(-a, -.06); s.bezierCurveTo(-a, b * .9, -a * .72, b, -a * .4, b); s.lineTo(a * .4, b); s.bezierCurveTo(a * .72, b, a, b * .9, a, -.06); s.lineTo(-a, -.06); const i = new T.Path(), c = a - .014, d = b - .012; i.moveTo(-c, -.054); i.bezierCurveTo(-c, d * .9, -c * .72, d, -c * .4, d); i.lineTo(c * .4, d); i.bezierCurveTo(c * .72, d, c, d * .9, c, -.054); i.lineTo(-c, -.054); s.holes.push(i); const g = new T.ExtrudeGeometry(s, {depth: .18, bevelEnabled: true, bevelSize: .004, bevelThickness: .006, bevelSegments: 3, curveSegments: 20}); ek(g, M.ped, 0, 0, -.096, sip); }
	const gc = cv(768, 256), gt = new T.CanvasTexture(gc.canvas); gt.colorSpace = T.SRGBColorSpace; gt.anisotropy = 4; const ge = ek(new T.PlaneGeometry(.342, .114), new T.MeshBasicMaterial({map: gt, color: new T.Color().setScalar(gece ? 1 : 1.25)}), 0, -.004, -.047, sip); ge.rotation.set(-.16, Math.PI, 0, 'YXZ');
	// yüzen orta ekran
	const oe = new T.Group(); oe.position.set(-.02, .948, .628); oe.rotation.set(-.14, 0, 0); k.add(oe); ek(new RoundedBoxGeometry(.262, .158, .022, 4, .010), M.piyano, 0, 0, .012, oe); ek(new RoundedBoxGeometry(.20, .10, .06, 2, .01), M.koyu, 0, -.02, .04, oe);
	const oc = cv(640, 368), ot = new T.CanvasTexture(oc.canvas); ot.colorSpace = T.SRGBColorSpace; ot.anisotropy = 4; const om = ek(new T.PlaneGeometry(.238, .137), new T.MeshBasicMaterial({map: ot, color: new T.Color().setScalar(gece ? .9 : 1.15)}), 0, .002, -.0005, oe); om.rotation.y = Math.PI;
	// dikiz aynası: gökyüzünü ve yolu yansıtır
	const mc = cv(256, 96), mt = new T.CanvasTexture(mc.canvas), hx = '#' + ufuk.getHexString(); mt.colorSpace = T.SRGBColorSpace; const mm = new T.MeshBasicMaterial({map: mt, color: new T.Color().setScalar(gece ? .5 : .62), side: T.DoubleSide});
	const arkasi = f => { const c = mc; const l = c.createLinearGradient(0, 0, 0, 52); l.addColorStop(0, gece ? '#0a0f18' : '#7f9bb8'); l.addColorStop(1, hx); c.fillStyle = l; c.fillRect(0, 0, 256, 52); c.fillStyle = gece ? '#0c1014' : '#5a5d4c'; c.fillRect(0, 48, 256, 48); c.fillStyle = gece ? '#15171b' : '#3c3e43'; c.beginPath(); c.moveTo(118, 48); c.lineTo(138, 48); c.lineTo(250, 96); c.lineTo(6, 96); c.fill(); c.fillStyle = '#d9dde0'; for (let i = 0; i < 7; i++) { const a = ((i + 1 - f) / 7) ** 2.2, b = ((i + .55 - f) / 7); if (b <= 0) continue; const y0 = 48 + 48 * b ** 2.2, y1 = 48 + 48 * Math.min(1, a), w0 = .5 + 5 * b ** 2.2, w1 = .5 + 5 * a; c.beginPath(); c.moveTo(128 - w0, y0); c.lineTo(128 + w0, y0); c.lineTo(128 + w1, y1); c.lineTo(128 - w1, y1); c.fill(); } mt.needsUpdate = true; }; arkasi(0);
	const ay = ek(new T.PlaneGeometry(.205, .046), mm, 0, 1.252, .4245); ay.rotation.set(.1, Math.PI + .28, 0, 'YXZ');
	for (const q of [1, -1]) { const y = ek(new T.CircleGeometry(1, 40), mm, q * .932, .999, .618); y.scale.set(.092, .056, 1); y.rotation.set(.04, Math.PI + q * .12, 0, 'YXZ'); }
	// direksiyon
	const di = new T.Group(), don = new T.Group(); di.position.set(.365, .895, .425); di.rotation.x = .47; di.add(don); k.add(di);
	{ const R = .183, t = new T.TorusGeometry(R, .0165, 18, 72); ek(t, M.deri, 0, 0, 0, don); // tutma yerleri daha dolgun
		for (const a of [.08, Math.PI - .78]) { const h = new T.TorusGeometry(R, .0182, 18, 20, .7); ek(h, M.deri, 0, 0, 0, don).rotation.z = a; }
		const gb = new T.SphereGeometry(1, 36, 18), hub = ek(gb, M.alt, 0, -.006, .012, don); hub.scale.set(.083, .066, .034);
		const kol = (P, m, z, d = .012) => { const s = new T.Shape(P.map(p => new T.Vector2(...p))); return ek(new T.ExtrudeGeometry(s, {depth: d, bevelEnabled: true, bevelSize: .005, bevelThickness: .005, bevelSegments: 3}), m, 0, 0, z, don); };
		for (const q of [1, -1]) { kol([[q * .06, .026], [q * .12, .022], [q * .176, .030], [q * .177, -.006], [q * .13, -.020], [q * .062, -.034]], M.koyu, .006); kol([[q * .078, .014], [q * .150, .014], [q * .153, .0], [q * .128, -.010], [q * .08, -.016]], M.piyano, -.003, .008); kol([[q * .060, -.036], [q * .128, -.022], [q * .152, -.008], [q * .155, -.014], [q * .130, -.030], [q * .064, -.046]], M.krom, 0, .006);
			for (const [x, y] of [[.098, .002], [.118, .004], [.138, .006]]) { const b = ek(new T.CylinderGeometry(.0052, .0052, .004, 14), M.krom, q * x, y, -.009, don); b.rotation.x = Math.PI / 2; } }
		kol([[-.030, -.05], [.030, -.05], [.024, -.176], [-.024, -.176]], M.koyu, .010); kol([[-.017, -.075], [.017, -.075], [.013, -.168], [-.013, -.168]], M.krom, .003, .008);
		const hal = (a, b, r, x = 0, y = 0) => { const h = ek(new T.TorusGeometry(1, r, 10, 40), M.krom, x, y - .004, -.0235, don); h.scale.set(a, b, .02); }; hal(.024, .0162, .09); hal(.0085, .0148, .20); hal(.0165, .0068, .16, 0, .0088); }
	// silecekler camın dibinde
	const CB = [0, .978, 1.135], CG = [0, .4636, -.886], SL = [[.50, .60, 1.72], [-.10, .46, 1.60]], kol = SL.map(([x, l]) => { // cam düzleminde: x ekseni yolcuya, y ekseni camın yukarısına
		const q = new T.Group(), d = new T.Group(), g = new T.Vector3(...CG), e = new T.Vector3(-1, 0, 0); q.matrixAutoUpdate = false; q.matrix.makeBasis(e, g, e.clone().cross(g)).setPosition(x, CB[1], CB[2]); k.add(q); q.add(d);
		ek(new T.BoxGeometry(l * .56, .011, .008), M.koyu, l * .28, 0, .004, d); ek(new T.BoxGeometry(l * .84, .006, .013), M.koyu, l * .58, 0, -.004, d); ek(new T.CylinderGeometry(.014, .017, .02, 14).rotateX(Math.PI / 2), M.koyu, 0, 0, 0, d); return d; });
	const YA = {yagmur: [1.3, 1.3], kar: [1.5, 3.4]}[yagis], ut = {value: 0};
	if (YA) { // camdaki damlalar: silecek geçince silinir, ardından yeniden birikir
		const n = 14, ps = [], uv = [], ix = [], w = v => .72 - .19 * v / .82; for (let j = 0; j <= 4; j++) for (let i = 0; i <= n; i++) { const v = .84 * j / 4, x = (i / n * 2 - 1) * w(v); ps.push(x, CB[1] + CG[1] * v, CB[2] + CG[2] * v); uv.push(x, v); if (i < n && j < 4) { const a = j * (n + 1) + i; ix.push(a, a + 1, a + n + 1, a + 1, a + n + 2, a + n + 1); } }
		const g = new T.BufferGeometry(); g.setAttribute('position', new T.Float32BufferAttribute(ps, 3)); g.setAttribute('uv', new T.Float32BufferAttribute(uv, 2)); g.setIndex(ix); const kr = yagis === 'kar', a = ufuk.clone().lerp(new T.Color(1, 1, 1), kr ? .7 : .28), b = ufuk.clone().multiplyScalar(kr ? .75 : .16);
		const m = ek(g, new T.ShaderMaterial({transparent: true, depthWrite: false, side: T.DoubleSide, uniforms: {t: ut, gk: {value: gece ? a.multiplyScalar(.30).add(new T.Color(.012, .013, .016)) : a}, yr: {value: b}}, vertexShader: 'varying vec2 p;void main(){p=uv;gl_Position=projectionMatrix*modelViewMatrix*vec4(position,1.);}',
			fragmentShader: `uniform float t;uniform vec3 gk,yr;varying vec2 p;
float yas(vec2 c,float L,float A){vec2 q=p-c;float r=length(q),f=atan(q.y,-q.x);if(r>L||r<L*.15||f<0.||f>A)return 99.;float u=${YA[0].toFixed(2)}/6.2831853*acos(clamp(1.-2.*f/A,-1.,1.));return min(mod(t-u,${YA[1].toFixed(2)}),mod(t-${YA[0].toFixed(2)}+u,${YA[1].toFixed(2)}));}
vec3 h(vec2 v){return fract(sin(vec3(dot(v,vec2(127.1,311.7)),dot(v,vec2(269.5,183.3)),dot(v,vec2(419.2,371.9))))*43758.5453);}
void main(){float y=min(yas(vec2(${SL[0][0].toFixed(3)},0.),${SL[0][1].toFixed(3)},${SL[0][2]}),yas(vec2(${SL[1][0].toFixed(3)},0.),${SL[1][1].toFixed(3)},${SL[1][2].toFixed(2)}));vec4 o=vec4(gk,.05*smoothstep(.0,3.,y)+.07*smoothstep(.22,.0,y));
for(int i=0;i<2;i++){float s=i==0?.036:.019;vec2 v=p/s+float(i)*7.3,k=floor(v);vec3 n=h(k);float yy=y>90.?mod(t*.35+n.x*9.,9.)+.3:y,b=smoothstep(0.,.22,yy-n.z*${kr ? '2.4' : '1.5'});if(b<=0.||n.y<(i==0?.62:.48))continue;
float r=(.13+.17*n.x)*b;vec2 d=(fract(v)-.5-(n.yz-.5)*(1.-2.*r)*.9)/r;d.y*=.86;float l=length(d);if(l>1.)continue;vec3 c=mix(yr,gk,smoothstep(.35,-.7,d.y));c*=1.-.45*smoothstep(.62,1.,l);c+=gk*.9*smoothstep(.34,.0,length(d-vec2(-.32,.42)));o=mix(o,vec4(c,1.),${kr ? '.72' : '.66'}*smoothstep(1.,.78,l));}
gl_FragColor=o;
#include <colorspace_fragment>
}`})); m.renderOrder = 8;
	}
	/** Silecekler: yağmurda durmadan, karda aralıklı. */
	const sil = t => { ut.value = t; const u = YA ? t % YA[1] : 0, a = u && u < YA[0] ? .5 - .5 * Math.cos(u / YA[0] * Math.PI * 2) : 0; kol.forEach((d, i) => d.rotation.z = a * SL[i][2]); }; sil(0);
	let sg = '', so = '';
	/** Göstergeler yalnız değişince çizilir. */
	let sf = 0;
	const yaz = (d) => {
		if (d.hiz > 0) { sf = (sf + d.hiz * .0022) % 1; arkasi(1 - sf); }
		const a = [d.hiz, d.limit, Math.round(d.guc * 24), d.km, d.gece].join(); if (a !== sg) { sg = a; const c = gc, w = 768, h = 256; c.fillStyle = '#04060a'; c.fillRect(0, 0, w, h); const l = c.createLinearGradient(0, 0, 0, h); l.addColorStop(0, '#0b1622'); l.addColorStop(1, '#04060a'); c.fillStyle = l; c.fillRect(0, 0, w, h);
			c.textAlign = 'center'; c.textBaseline = 'alphabetic'; c.fillStyle = '#fff'; c.font = YAZI(700, 138); c.fillText(d.hiz, w / 2, 158); c.font = YAZI(500, 30); c.fillStyle = '#9db4c9'; c.fillText('km/s', w / 2, 204);
			c.lineWidth = 15; c.lineCap = 'round'; const x = 128, y = 138, A = Math.PI * .78, B = Math.PI * 2.22; c.strokeStyle = '#1d2c3b'; c.beginPath(); c.arc(x, y, 82, A, B); c.stroke(); const s0 = A + (B - A) * .25, s1 = s0 + (B - A) * .75 * Math.max(-.333, d.guc); c.strokeStyle = d.guc < 0 ? '#4ade80' : '#6bb8ff'; if (Math.abs(d.guc) > .02) { c.beginPath(); c.arc(x, y, 82, Math.min(s0, s1), Math.max(s0, s1)); c.stroke(); } c.fillStyle = '#fff'; c.font = YAZI(700, 36); c.fillText(d.guc < -.04 ? 'ŞARJ' : d.guc < .45 ? 'EKO' : 'GÜÇ', x, y + 12);
			if (d.limit) { const X = 640, Y = 104; c.fillStyle = '#fff'; c.beginPath(); c.arc(X, Y, 56, 0, 7); c.fill(); c.strokeStyle = '#d6232b'; c.lineWidth = 13; c.beginPath(); c.arc(X, Y, 50, 0, 7); c.stroke(); c.fillStyle = '#101418'; c.font = YAZI(800, 52); c.fillText(d.limit, X, Y + 18); } c.fillStyle = '#9db4c9'; c.font = YAZI(500, 28); c.fillText(d.km + ' km', 640, 208); gt.needsUpdate = true; }
		const b = [d.yol?.length, Math.round(d.nok[0]), Math.round(d.nok[1]), d.yer, d.saat].join(); if (b !== so) { so = b; const c = oc, w = 640, h = 368; c.fillStyle = '#0d1722'; c.fillRect(0, 0, w, h); c.fillStyle = '#13212f'; for (let i = 0; i < 14; i++) c.fillRect((i * 131) % 600, (i * 89) % 330, 60 + i * 7 % 50, 34 + i * 11 % 40); c.save(); c.translate(250, 20); c.scale(3.3, 3.3); const p = new Path2D(d.yol); c.lineJoin = 'round'; c.strokeStyle = '#33485c'; c.lineWidth = 7; c.stroke(p); c.strokeStyle = '#6bb8ff'; c.lineWidth = 3.6; c.stroke(p); c.fillStyle = '#fff'; c.beginPath(); c.arc(d.nok[0], d.nok[1], 5, 0, 7); c.fill(); c.fillStyle = '#2f86ea'; c.beginPath(); c.arc(d.nok[0], d.nok[1], 3.4, 0, 7); c.fill(); c.restore();
			c.textAlign = 'left'; c.fillStyle = '#fff'; c.font = YAZI(700, 50); c.fillText(d.saat, 30, 66); c.font = YAZI(700, 34); c.fillText(d.yer, 30, 300); c.font = YAZI(400, 26); c.fillStyle = '#9db4c9'; c.fillText(d.hava, 30, 336); ot.needsUpdate = true; }
	};
	return {g: k, don, yaz, sil};
}
