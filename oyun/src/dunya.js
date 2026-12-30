import * as T from 'three';
import {mergeGeometries} from 'three/addons/utils/BufferGeometryUtils.js';
import {bogaz, kapadokya, yayla} from './turkiye.js';

/** Canlı sürüşte yol gerçek yol gibi kıvrılır: ileri uzaklığa göre yana kaydırma. Katsayılar bakış matrisinin boş iki gözünde taşınır, her malzeme aynı anda görür. */
export const KIVIR = 'if(projectionMatrix[2][3]<-.5){float kb=projectionMatrix[3][0],kc=projectionMatrix[3][1],kz=clamp(KZ-4.,0.,150.);gl_Position.x+=projectionMatrix[0][0]*kz*kz*(kb+kc*kz)-kb;gl_Position.y-=kc;}';
T.ShaderChunk.project_vertex += '\n' + KIVIR.replace('KZ', '-mvPosition.z');
let seed = 7;
const rnd = () => { seed = (seed * 16807) % 2147483647; return seed / 2147483647; };
const rr = (a, b) => a + (b - a) * rnd();
const cv = (w, h) => { const c = document.createElement('canvas'); c.width = w; c.height = h; return c.getContext('2d'); };
const tx = (c, srgb = 1, rep = 0) => { const t = new T.CanvasTexture(c.canvas); t.anisotropy = 8; if (srgb) t.colorSpace = T.SRGBColorSpace; if (rep) t.wrapS = t.wrapT = T.RepeatWrapping; return t; };
const h2 = (x, y) => { const s = Math.sin(x * 127.1 + y * 311.7) * 43758.5453; return s - Math.floor(s); };
const noise = (x, y) => { const i = Math.floor(x), j = Math.floor(y), f = x - i, g = y - j, u = f * f * (3 - 2 * f), v = g * g * (3 - 2 * g); return (h2(i, j) * (1 - u) + h2(i + 1, j) * u) * (1 - v) + (h2(i, j + 1) * (1 - u) + h2(i + 1, j + 1) * u) * v; };
const fbm = (x, y) => noise(x, y) * .5 + noise(x * 2.1, y * 2.1) * .27 + noise(x * 4.3, y * 4.3) * .14 + noise(x * 9, y * 9) * .09;
const sst = T.MathUtils.smoothstep;

/** Fotoğraf dokuları: yalnız seçilen haritanın gerektirdikleri yüklenir. */
const DK = {};
export async function yukle(base, H, hava, saat) {
	const tk = H.ad === 'Tokyo', sea = !!H.den, kap = H.tip === 'kapa', snow = H.ad === 'Kar geçidi' || (hava === 'kar' && !tk && !sea && !kap);
	const l = ['asfn', snow ? 'karz' : 'asf'];
	if (saat !== 'gece') l.push(hava !== 'acik' ? 'g_bulut' : saat === 'aksam' ? 'g_aksam2' : 'g_gunduz');
	if (!tk) l.push(...(snow ? ['fidk', 'kaya'] : sea || kap ? ['kuru', 'yes', 'kaya', 'ada', 'fidan', 'otk'] : ['orm', 'yes', 'kaya', 'camb', 'fidan', 'jak', saat === 'aksam' && !H.tip ? 'otk' : 'ot']));
	const L = new T.TextureLoader();
	await Promise.all(l.filter(n => !DK[n]).map(async n => {
		let t; for (let i = 0; !t; i++) try { t = await L.loadAsync(base + n + '.webp'); } catch (e) { if (i > 3) throw new Error('Görsel açılamadı: ' + n); await new Promise(r => setTimeout(r, 200 * (i + 1))); } t.anisotropy = 8; if (!/n$/.test(n) || n === 'fidan') t.colorSpace = T.SRGBColorSpace;
		if (n[1] === '_') { t.generateMipmaps = false; t.minFilter = T.LinearFilter; t.wrapS = T.RepeatWrapping; } else t.wrapS = t.wrapT = T.RepeatWrapping;
		DK[n] = t;
	}));
}
/** Gök fotoğrafının ufuk rengi: sis de bu renge gider. */
function ufuk(t) { const c = cv(64, 1), i = t.image; c.drawImage(i, 0, i.height * .915, i.width, i.height * .03, 0, 0, 64, 1); const d = c.getImageData(0, 0, 64, 1).data; let a = 0, b = 0, e = 0; for (let j = 0; j < 256; j += 4) { a += d[j]; b += d[j + 1]; e += d[j + 2]; } return new T.Color().setRGB(a / 16320, b / 16320, e / 16320, T.SRGBColorSpace); }


export const HARITA = {
	tokyo: {ad: 'Tokyo', alt: 'Neon sokaklar', w: 14, lanes: 4, seed: 11, R: 430, hill: 0, saat: 'gece', hava: 'yagmur'},
	orman: {ad: 'Orman yolu', alt: 'Çamların arasında', w: 9, lanes: 2, seed: 23, R: 470, hill: 16, saat: 'aksam', hava: 'acik'},
	sahil: {ad: 'Ege sahili', alt: 'Deniz kenarı', w: 9.5, lanes: 2, seed: 37, R: 520, hill: 6, saat: 'gunduz', hava: 'acik', den: 1},
	kar: {ad: 'Kar geçidi', alt: 'Dağ yolu', w: 9, lanes: 2, seed: 51, R: 450, hill: 20, saat: 'gunduz', hava: 'kar'},
	bogaz: {ad: 'İstanbul Boğazı', alt: 'Köprü ve vapurlar', w: 10, lanes: 2, seed: 61, R: 500, hill: 4, saat: 'aksam', hava: 'acik', den: 1, tip: 'bogaz'},
	kapadokya: {ad: 'Kapadokya', alt: 'Peri bacaları, balonlar', w: 9, lanes: 2, seed: 73, R: 480, hill: 10, saat: 'gunduz', hava: 'acik', tip: 'kapa'},
	yayla: {ad: 'Karadeniz yaylası', alt: 'Yeşil yamaçlar', w: 8.6, lanes: 2, seed: 87, R: 460, hill: 24, saat: 'gunduz', hava: 'bulut', tip: 'yayla'}
};
export const SAAT = {gunduz: 'Gündüz', aksam: 'Gün batımı', gece: 'Gece'};
export const HAVA = {acik: 'Açık', bulut: 'Bulutlu', yagmur: 'Yağmur', sis: 'Sis', kar: 'Kar'};

/** Yolun kendisi: s boyunca mesafe, x sağa doğru yanal. */
export function yol(H) {
	seed = H.seed * 7919;
	const n = 13, p = [];
	for (let i = 0; i < n; i++) { const a = i / n * Math.PI * 2, k = H.R * rr(.72, 1.28); p.push(new T.Vector3(Math.cos(a) * k, 0, Math.sin(a) * k * 1.12)); }
	const c = new T.CatmullRomCurve3(p, true, 'catmullrom', .5);
	c.arcLengthDivisions = 1200;
	const L = c.getLength(), N = Math.round(L / 2.5), P = [], Tn = [], K = [];
	for (let i = 0; i < N; i++) {
		const u = i / N, q = c.getPointAt(u), a = u * Math.PI * 2;
		q.y = H.hill * (.5 * Math.sin(a * 2 + 1) + .3 * Math.sin(a * 5) + .2 * Math.sin(a * 3 + 2));
		P.push(q); Tn.push(c.getTangentAt(u));
	}
	for (let i = 0; i < N; i++) { const a = Tn[i], b = Tn[(i + 1) % N]; K.push(Math.asin(T.MathUtils.clamp(a.z * b.x - a.x * b.z, -1, 1)) / (L / N)); }
	const ks = K.map((_, i) => { let s = 0; for (let j = -4; j <= 4; j++) s += K[(i + j + N) % N]; return s / 9; });
	const o = {L, N, P, Tn, K: ks, W: H.w, d: L / N, yaw: 0, k: 0, pitch: 0};
	o.at = (s, x = 0, out = new T.Vector3()) => {
		s = ((s % L) + L) % L;
		const f = s / o.d, i = Math.floor(f) % N, j = (i + 1) % N, t = f - Math.floor(f), p = P[i], q = P[j], a = Tn[i], b = Tn[j], x1 = a.x + (b.x - a.x) * t, z1 = a.z + (b.z - a.z) * t;
		out.set(p.x + (q.x - p.x) * t - z1 * x, p.y + (q.y - p.y) * t, p.z + (q.z - p.z) * t + x1 * x);
		o.yaw = Math.atan2(x1, z1); o.k = ks[i]; o.pitch = Math.atan2(q.y - p.y, o.d);
		return out;
	};
	const G = 420, cs = 6.2, half = G * cs / 2, gi = new Int32Array(G * G).fill(-1), gd = new Float32Array(G * G).fill(1e12);
	const dene = (c, i, j, k) => { if (k < 0) return; const x = (i + .5) * cs - half, z = (j + .5) * cs - half, d = (P[k].x - x) ** 2 + (P[k].z - z) ** 2; if (d < gd[c]) { gd[c] = d; gi[c] = k; } };
	P.forEach((q, k) => { const i = Math.floor((q.x + half) / cs), j = Math.floor((q.z + half) / cs); for (let a = -1; a < 2; a++) for (let b = -1; b < 2; b++) dene((j + b) * G + i + a, i + a, j + b, k); });
	for (let t = 0; t < 2; t++) { // iki geçiş: ileri ve geri
		for (let j = 0; j < G; j++) for (let i = 0; i < G; i++) { const c = j * G + i; if (i) dene(c, i, j, gi[c - 1]); if (j) { dene(c, i, j, gi[c - G]); if (i) dene(c, i, j, gi[c - G - 1]); if (i < G - 1) dene(c, i, j, gi[c - G + 1]); } }
		for (let j = G - 1; j >= 0; j--) for (let i = G - 1; i >= 0; i--) { const c = j * G + i; if (i < G - 1) dene(c, i, j, gi[c + 1]); if (j < G - 1) { dene(c, i, j, gi[c + G]); if (i) dene(c, i, j, gi[c + G - 1]); if (i < G - 1) dene(c, i, j, gi[c + G + 1]); } }
	}
	o.near = (x, z) => {
		const i = Math.max(0, Math.min(G - 1, Math.floor((x + half) / cs))), j = Math.max(0, Math.min(G - 1, Math.floor((z + half) / cs))), k0 = gi[j * G + i];
		let b = 1e12, bi = 0;
		for (let a = -4; a <= 4; a++) { const k = (k0 + a + N) % N, d = (P[k].x - x) ** 2 + (P[k].z - z) ** 2; if (d < b) { b = d; bi = k; } }
		return [Math.sqrt(b), bi];
	};
	return o;
}

/** Yol boyunca şerit: x0 solda, x1 sağda. */
function ribbon(Y, x0, x1, h, vs, y1 = h) {
	const p = [], u = [], ix = [], v = new T.Vector3();
	for (let i = 0; i <= Y.N; i++) {
		const s = i * Y.d;
		Y.at(s, x0, v); p.push(v.x, v.y + h, v.z);
		Y.at(s, x1, v); p.push(v.x, v.y + y1, v.z);
		u.push(0, s / vs, 1, s / vs);
		if (i < Y.N) { const a = i * 2; ix.push(a, a + 1, a + 2, a + 1, a + 3, a + 2); }
	}
	const g = new T.BufferGeometry();
	g.setAttribute('position', new T.Float32BufferAttribute(p, 3));
	g.setAttribute('uv', new T.Float32BufferAttribute(u, 2));
	g.setIndex(ix); g.computeVertexNormals();
	return g;
}

function asphalt(H, snow) {
	const w = 1024, h = 1024, c = cv(w, h), r = cv(w, h), m = x => x / H.w * w;
	c.fillStyle = snow ? '#8f979f' : '#2b2d31'; c.fillRect(0, 0, w, h);
	r.fillStyle = '#fff'; r.fillRect(0, 0, w, h);
	const ft = DK[snow ? 'karz' : 'asf']?.image;
	if (ft) { for (let i = 0; i < 3; i++) for (let j = 0; j < 3; j++) c.drawImage(ft, i * w / 3, j * h / 3, w / 3 + 1, h / 3 + 1); c.fillStyle = snow ? 'rgba(226,232,240,.62)' : 'rgba(58,59,62,.38)'; c.fillRect(0, 0, w, h); }
	for (let i = 0; i < 26; i++) { const x = rnd() * w, y = rnd() * h, a = rr(60, 220), q = c.createRadialGradient(x, y, 0, x, y, a), k = snow ? 90 : rnd() < .5 ? 20 : 120; q.addColorStop(0, `rgba(${k},${k},${k + 3},.10)`); q.addColorStop(1, `rgba(${k},${k},${k + 3},0)`); c.fillStyle = q; c.fillRect(0, 0, w, h); }
	for (let l = 0; l < H.lanes; l++) for (const o of [-.78, .78]) {
		const x = (l + .5) / H.lanes * w + m(o), g = c.createLinearGradient(x - 34, 0, x + 34, 0), q = snow ? '60,66,74' : '12,13,15';
		g.addColorStop(0, `rgba(${q},0)`); g.addColorStop(.5, `rgba(${q},${snow ? .72 : .26})`); g.addColorStop(1, `rgba(${q},0)`);
		c.fillStyle = g; c.fillRect(x - 34, 0, 68, h);
	}
	c.fillStyle = snow ? 'rgba(255,255,255,.35)' : '#dfe3e6'; c.fillRect(m(.45), 0, m(.14), h); c.fillRect(w - m(.59), 0, m(.14), h);
	if (H.lanes === 2 && H.tek) { c.fillStyle = '#e2e6e8'; if (snow) c.globalAlpha = .4; c.fillRect(w / 2 - m(.07), 0, m(.14), h * .42); c.globalAlpha = 1; } // tek yönlü iki şerit: kesik çizgi
	else if (H.lanes === 2) { c.fillStyle = '#e2e6e8'; if (snow) c.globalAlpha = .4; c.fillRect(w / 2 - m(.2), 0, m(.12), h); c.fillRect(w / 2 + m(.08), 0, m(.12), h); c.globalAlpha = 1; }
	else for (let i = 1; i < H.lanes; i++) {
		const x = i / H.lanes * w; c.fillStyle = '#e8eaec';
		if (i === H.lanes / 2) { c.fillRect(x - m(.17), 0, m(.1), h); c.fillRect(x + m(.07), 0, m(.1), h); } else c.fillRect(x - m(.07), 0, m(.14), h * .42);
	}
	if (!snow) for (let i = 0; i < 9000; i++) { const g = rr(40, 90); c.fillStyle = `rgba(${g},${g},${g},.5)`; c.fillRect(rnd() * w, rnd() * h, rr(1, 3), rr(1, 3)); } // çizgiler de aşınır
	for (let i = 0; i < 46; i++) { // su birikintileri
		const x = rnd() * w, y = rnd() * h, a = rr(40, 190), g = r.createRadialGradient(0, 0, 0, 0, 0, a);
		g.addColorStop(0, 'rgba(30,30,30,.9)'); g.addColorStop(1, 'rgba(30,30,30,0)');
		r.save(); r.translate(x, y); r.scale(.5, 1.6); r.fillStyle = g; r.fillRect(-a, -a, 2 * a, 2 * a); r.restore();
	}
	return [tx(c, 1, 1), tx(r, 0, 1)];
}

const JP = '"Yu Gothic","Noto Sans CJK JP",sans-serif';

export function kur(scene, H, hava, saat, ren) {
	const Y = yol(H), g = new T.Group(), up = [];
	scene.add(g);
	const tk = H.ad === 'Tokyo', sea = !!H.den, bog = H.tip === 'bogaz', kap = H.tip === 'kapa', yay = H.tip === 'yayla', dag = H.ad === 'Kar geçidi', wet = hava === 'yagmur', snow = dag || (hava === 'kar' && !tk && !sea && !kap), nt = saat === 'gece';

	// ---- gök, ışık, sis
	const S = {
		gunduz: {t: 0x2f74c8, h: 0xbfdcf2, s: 0xfff3df, i: 3.1, a: 1, e: 46, z: 215},
		aksam: {t: 0x35589c, h: 0xffb877, s: 0xffb066, i: 5.2, a: 1.15, e: 17, z: 232},
		gece: {t: 0x050914, h: tk ? 0x3a2450 : 0x15233c, s: 0x9db8ff, i: tk ? .25 : .55, a: tk ? .42 : .34, e: 42, z: 200}
	}[saat];
	const grey = {acik: 0, bulut: .45, yagmur: .62, sis: .75, kar: .6}[hava], gc = new T.Color(nt ? (tk ? 0x1c1830 : 0x111a26) : saat === 'aksam' ? 0xb79a92 : 0xaab6c0);
	const top = new T.Color(S.t).lerp(gc, grey), hor = new T.Color(S.h).lerp(gc, grey), sun = new T.Vector3().setFromSphericalCoords(1, T.MathUtils.degToRad(90 - S.e), T.MathUtils.degToRad(S.z));
	const foto = DK[nt ? '' : hava !== 'acik' ? 'g_bulut' : saat === 'aksam' ? 'g_aksam2' : 'g_gunduz'], fk = nt ? 1 : hava === 'sis' ? .95 : hava !== 'acik' ? (saat === 'aksam' ? .55 : .8) : saat === 'aksam' ? .62 : 1;
	if (foto) { const u = ufuk(foto); if (hava !== 'acik') u.lerp(gc, .5); hor.copy(u).multiplyScalar(fk); if (saat === 'aksam') hor.multiply(new T.Color(1.22, .82, .60)); }
	const gunes = hava === 'acik' && saat === 'aksam' ? new T.Vector3().setFromSphericalCoords(1, T.MathUtils.degToRad(85), T.MathUtils.degToRad(S.z)) : sun;
	const sky = foto ? new T.Mesh(new T.SphereGeometry(2600, 48, 24), new T.ShaderMaterial({
		side: T.BackSide, depthWrite: false, fog: false,
		uniforms: {m: {value: foto}, b: {value: hor}, s: {value: gunes}, sc: {value: new T.Color(S.s)}, q: {value: new T.Vector3(Math.atan2(sun.z, sun.x), hava !== 'acik' ? .467 : saat === 'aksam' ? .612 : .595, fk)}, wr: {value: saat === 'aksam' ? new T.Vector3(1.22, .80, .56) : new T.Vector3(1, 1, 1)}, g: {value: 1 - grey}, y: {value: hava === 'sis' ? .5 : hava === 'kar' ? .22 : .035}},
		vertexShader: 'varying vec3 d;void main(){d=position;gl_Position=projectionMatrix*modelViewMatrix*vec4(position,1.);}',
		fragmentShader: `varying vec3 d;uniform sampler2D m;uniform vec3 b,s,sc,q,wr;uniform float g,y;
void main(){vec3 v=normalize(d);float e=asin(clamp(v.y,-1.,1.))*57.29578;vec2 u=vec2((atan(v.z,v.x)-q.x)/6.2831853+q.y,1.-(90.-max(e,-2.))/93.6);
vec3 c=texture2D(m,u).rgb;c=mix(vec3(dot(c,vec3(.3,.6,.1))),c,.88);c=c*(.85+.9*c*c)*q.z;float k=max(dot(v,s),0.);
c*=mix(vec3(1.),wr,smoothstep(.75,.0,v.y));c+=sc*(pow(k,1800.)*26.+pow(k,220.)*1.6+pow(k,18.)*.16)*g;c=mix(b,c,smoothstep(-.012,y,v.y));gl_FragColor=vec4(c,1.);
#include <tonemapping_fragment>
#include <colorspace_fragment>
}`})) : new T.Mesh(new T.SphereGeometry(2600, 48, 24), new T.ShaderMaterial({
		side: T.BackSide, depthWrite: false, fog: false,
		uniforms: {a: {value: top}, b: {value: hor}, s: {value: sun}, sc: {value: new T.Color(S.s)}, n: {value: nt ? 1 : 0}, c: {value: hava === 'acik' ? .45 : hava === 'bulut' ? 1 : .9}, g: {value: 1 - grey}},
		vertexShader: 'varying vec3 d;void main(){d=position;gl_Position=projectionMatrix*modelViewMatrix*vec4(position,1.);}',
		fragmentShader: `varying vec3 d;uniform vec3 a,b,s,sc;uniform float n,c,g;
float h(vec2 p){return fract(sin(dot(p,vec2(127.1,311.7)))*43758.5453);}
float N(vec2 p){vec2 i=floor(p),f=fract(p);f=f*f*(3.-2.*f);return mix(mix(h(i),h(i+vec2(1,0)),f.x),mix(h(i+vec2(0,1)),h(i+vec2(1,1)),f.x),f.y);}
float F(vec2 p){float v=0.,k=.5;for(int i=0;i<5;i++){v+=k*N(p);p=p*2.03+7.;k*=.5;}return v;}
void main(){vec3 v=normalize(d);float y=max(v.y,0.);vec3 k=mix(b,a,pow(clamp(y*1.6,0.,1.),.62));float m=max(dot(v,s),0.);
k+=sc*(pow(m,900.)*9.+pow(m,40.)*.35+pow(m,6.)*.16)*g*(n>.5?.35:1.);
if(v.y>.015){vec2 q=v.xz/(v.y+.09)*1.35;float f=F(q),w=smoothstep(.62-.28*c,.95-.2*c,f)*smoothstep(.015,.16,v.y);
vec3 cl=mix(mix(b,sc,.45)*1.05,b*.55,smoothstep(.45,.95,f));k=mix(k,n>.5?b*.7:cl,w*(n>.5?.5:.85)*c);
if(n>.5&&c<.6)k+=step(.9975,h(floor(v.xz/(v.y+.3)*260.)))*.8*(1.-w);}
gl_FragColor=vec4(k,1.);
#include <tonemapping_fragment>
#include <colorspace_fragment>
}`}));
	scene.add(sky);
	up.push((t, c) => sky.position.set(c.x, 0, c.z));
	scene.fog = new T.FogExp2(hor.clone().multiplyScalar(nt ? .75 : .96), {acik: tk ? .0011 : .00085, bulut: .0012, yagmur: .0021, sis: .0085, kar: .0042}[hava]);
	scene.add(new T.HemisphereLight(hor.clone().lerp(new T.Color(0xffffff), .35), new T.Color(tk ? 0x2a2030 : snow ? 0xb8c4d0 : 0x4a4a34), S.a * (foto ? .55 : 1.25)));
	const dl = new T.DirectionalLight(S.s, S.i * (1 - grey * .82)), q0 = dl.shadow.camera;
	dl.castShadow = true; dl.shadow.mapSize.set(2048, 2048); q0.left = -62; q0.right = 62; q0.top = 62; q0.bottom = -62; q0.far = 420; dl.shadow.bias = -.0004; dl.shadow.normalBias = .05;
	scene.add(dl, dl.target);
	up.push((t, c, p) => { dl.target.position.copy(p); dl.position.copy(p).addScaledVector(sun, 190); });
	{ // yansıma ortamı
		const es = new T.Scene(), gr = new T.Mesh(new T.CircleGeometry(2500, 24), new T.MeshBasicMaterial({color: tk ? 0x0a0a10 : snow ? 0xc5ced6 : nt ? 0x05070a : 0x37402c}));
		es.add(new T.Mesh(sky.geometry, sky.material)); gr.rotation.x = -Math.PI / 2; gr.position.y = -3; es.add(gr);
		if (tk) for (let i = 0; i < 70; i++) { const a = rr(0, 6.28), m = new T.Mesh(new T.BoxGeometry(rr(3, 10), rr(2, 22), rr(3, 10)), new T.MeshBasicMaterial({color: new T.Color().setHSL([.92, .55, .08, .62, .75][i % 5], .9, .55).multiplyScalar(rr(1.5, 5) * (nt ? 1 : .15))})); m.position.set(Math.cos(a) * 60, rr(3, 34), Math.sin(a) * 60); es.add(m); }
		const pm = new T.PMREMGenerator(ren), rt = pm.fromScene(es, .02, .1, 3000); pm.dispose(); es.traverse(o => { o.geometry?.dispose(); o.material?.dispose(); }); scene.environment = rt.texture; scene.userData.ort = rt;
		scene.environmentIntensity = nt ? (tk ? .75 : .5) : saat === 'aksam' ? 1.05 : .95;
	}

	const doku = (n, a, b) => { const t = DK[n].clone(); t.repeat.set(a, b); t.needsUpdate = true; return t; };
	// ---- yol
	const [am, rm] = asphalt(H, snow), road = new T.Mesh(ribbon(Y, -H.w / 2, H.w / 2, 0, H.w), new T.MeshStandardMaterial({
		map: am, roughnessMap: wet ? rm : null, normalMap: DK.asfn ? doku('asfn', 3, 3) : null, normalScale: new T.Vector2(wet ? .25 : .8, wet ? .25 : .8), roughness: wet ? .42 : .88, metalness: wet ? .12 : 0, color: wet ? 0x8f939a : snow ? 0xffffff : new T.Color(1.12, 1.12, 1.14), envMapIntensity: wet ? 1.5 : .8, transparent: wet && tk, opacity: wet && tk ? .80 : 1}));
	road.receiveShadow = true; road.renderOrder = 1; g.add(road);
	const M = new T.Matrix4(), Q = new T.Quaternion(), V = new T.Vector3(), C = new T.Vector3(), E = new T.Euler(), pt = new T.Vector3();
	/** Uzun listeyi kare kare böler: görünmeyen parça hiç çizilmez. [ögeler, orta x, orta z] */
	const parcala = (l, k) => { const m = new Map(); for (const a of l) { const x = Math.floor(a[0] / k), z = Math.floor(a[2] / k), n = x + ',' + z; if (!m.has(n)) m.set(n, [[], (x + .5) * k, (z + .5) * k]); m.get(n)[0].push(a); } return m.values(); };
	/** Öge: [x, y, z, yön, en, boy, derinlik] */
	const inst = (geo, mat, list, cast = 1) => {
		const m = new T.InstancedMesh(geo, mat, list.length);
		list.forEach((a, i) => { M.compose(C.set(a[0], a[1], a[2]), Q.setFromEuler(E.set(0, a[3] || 0, 0)), V.set(a[4] ?? 1, a[5] ?? a[4] ?? 1, a[6] ?? a[4] ?? 1)); m.setMatrixAt(i, M); if (a.c) m.setColorAt(i, a.c); });
		m.castShadow = m.receiveShadow = !!cast; m.frustumCulled = false; g.add(m);
		return m;
	};
	if (tk) sehir(); else kir();

	function sehir() {
		const refl = new T.Group(); refl.scale.y = -1;
		if (wet) g.add(refl);
		const mir = m => { if (wet) { const c = m.clone(); c.castShadow = c.receiveShadow = false; refl.add(c); } return m; };
		const gm = new T.Mesh(new T.CircleGeometry(1500, 40), new T.MeshStandardMaterial({color: 0x0c0c11, roughness: .7}));
		gm.rotation.x = -Math.PI / 2; gm.position.y = wet ? -200 : -.12; g.add(gm);
		const c0 = cv(128, 128); c0.fillStyle = '#45474e'; c0.fillRect(0, 0, 128, 128); c0.strokeStyle = '#30323a'; c0.lineWidth = 3; c0.strokeRect(0, 0, 64, 64); c0.strokeRect(64, 64, 64, 64);
		const pave = tx(c0, 1, 1); pave.repeat.set(3, 1);
		for (const k of [1, -1]) {
			const a = H.w / 2 * k, b = (H.w / 2 + 6) * k, m = new T.Mesh(ribbon(Y, Math.min(a, b), Math.max(a, b), .16, 3), new T.MeshStandardMaterial({map: pave, roughness: wet ? .32 : .8}));
			m.receiveShadow = true; g.add(m);
			g.add(new T.Mesh(ribbon(Y, a, a + .001, 0, 3, .16), new T.MeshStandardMaterial({color: 0x8d9097, side: T.DoubleSide})));
			for (const h of [.55, .9]) g.add(new T.Mesh(ribbon(Y, k * (H.w / 2 + .45), k * (H.w / 2 + .45) + .001, h, 4, h + .07), new T.MeshStandardMaterial({color: 0xc9ced4, metalness: .6, roughness: .35, side: T.DoubleSide})));
		}
		// binalar: pencereler dünya ölçüsünde
		const win = [0, 1, 2].map(v => {
			const c = cv(512, 512), n = [10, 8, 14][v], m = [16, 12, 18][v]; c.fillStyle = '#000'; c.fillRect(0, 0, 512, 512);
			for (let i = 0; i < n; i++) for (let j = 0; j < m; j++) {
				if (rnd() < (v === 2 ? .42 : .55)) continue;
				const w = 512 / n, h = 512 / m, hue = rnd() < .7 ? rr(32, 48) : rnd() < .6 ? rr(195, 215) : rr(300, 335);
				const X = i * w + w * .14, Z = j * h + h * .2, ww = w * (v === 1 ? .8 : .72), hh1 = h * .55, a = rr(.22, .95), sat = rr(35, 80), li = rr(50, 74), gr = c.createLinearGradient(0, Z, 0, Z + hh1);
				gr.addColorStop(0, `hsla(${hue},${sat}%,${li + 12}%,${a})`); gr.addColorStop(1, `hsla(${hue},${sat}%,${li - 26}%,${a * .8})`); c.fillStyle = gr; c.fillRect(X, Z, ww, hh1);
				c.fillStyle = 'rgba(0,0,0,.5)'; if (rnd() < .5) c.fillRect(X, Z, ww * rr(.15, .4), hh1); if (rnd() < .35) c.fillRect(X, Z, ww, hh1 * rr(.2, .5)); c.fillStyle = '#000'; c.fillRect(X + ww * .48, Z, 2, hh1); c.fillRect(X, Z + hh1 * .7, ww, 1.5);
			}
			return tx(c, 1, 1);
		});
		const B = [[], [], []], sg = [], ok = (x, z, r) => Y.near(x, z)[0] > H.w / 2 + 5 + r;
		for (let s = 0; s < Y.L;) {
			const w = rr(11, 22);
			for (const k of [1, -1]) for (let row = 0; row < 3; row++) {
				const d = rr(12, 20), off = H.w / 2 + 6.4 + d / 2 + row * 24; Y.at(s + row * 6, k * off, pt);
				const yw = Y.yaw; if (!ok(pt.x, pt.z, d * .45)) continue;
				const h = row === 0 ? rr(11, 34) : row === 1 ? rr(26, 70) : rr(48, 130);
				B[Math.floor(rnd() * 3)].push([pt.x, h / 2, pt.z, yw, d, h, w * .94]);
				if (row === 0) sg.push([s, k, h, w]);
			}
			s += w;
		}
		B.forEach((l, v) => {
			const mt = new T.MeshStandardMaterial({color: [0x1b1d27, 0x23212b, 0x161a22][v], roughness: .55, metalness: .25, emissive: 0xffffff, emissiveMap: win[v], emissiveIntensity: nt ? 1.15 : .05});
			if (!nt) mt.color.multiplyScalar(6);
			mt.onBeforeCompile = s => {
				s.vertexShader = s.vertexShader.replace('#include <uv_vertex>', `#include <uv_vertex>
vec3 sc=vec3(length(instanceMatrix[0].xyz),length(instanceMatrix[1].xyz),length(instanceMatrix[2].xyz));vec2 bu=abs(normal.x)>.5?vec2(position.z*sc.z,position.y*sc.y):vec2(position.x*sc.x,position.y*sc.y);
float sd=fract(sin(dot(instanceMatrix[3].xz,vec2(12.9,78.2)))*43758.5);vEmissiveMapUv=abs(normal.y)>.5?vec2(0.):(bu/vec2(21.,37.)+floor(sd*vec2(9.,7.))/vec2(10.,16.));`);
			};
			mir(inst(new T.BoxGeometry(1, 1, 1), mt, l));
		});
		// dükkânlar
		const sc = cv(2048, 1024);
		for (let i = 0; i < 8; i++) {
			const h = [350, 24, 200, 42, 205, 0, 300, 160][i], X = i % 2 * 1024, Z = (i >> 1) * 256, k = [1, 0, 1, 0, 1, 0, 1, 0][i], q = sc.createLinearGradient(0, Z + 70, 0, Z + 256);
			sc.save(); sc.beginPath(); sc.rect(X, Z, 1024, 256); sc.clip();
			q.addColorStop(0, k ? '#cfe0ea' : '#e8b878'); q.addColorStop(.55, k ? '#8fa3b0' : '#a8713a'); q.addColorStop(1, '#2a1c14'); sc.fillStyle = q; sc.fillRect(X, Z + 60, 1024, 196);
			for (let j = 0; j < 3; j++) { const y = Z + 118 + j * 34; sc.fillStyle = 'rgba(30,20,14,.55)'; sc.fillRect(X, y + 22, 1024, 4); for (let x = X + 6; x < X + 1020;) { const w = rr(7, 20), hh1 = rr(10, 21); sc.fillStyle = `hsla(${rr(0, 360)},${rr(25, 70)}%,${rr(28, 62)}%,.8)`; sc.fillRect(x, y + 22 - hh1, w, hh1); x += w + rr(1, 5); } }
			for (let j = 0; j < 7; j++) { const x = X + rr(20, 1000), b = rr(.85, 1.1); sc.fillStyle = `rgba(12,9,12,${rr(.7, .95)})`; sc.beginPath(); sc.ellipse(x, Z + 142, 8 * b, 10 * b, 0, 0, 7); sc.fill(); sc.beginPath(); sc.roundRect(x - 16 * b, Z + 153, 32 * b, 110, 11); sc.fill(); }
			for (let j = 0; j < 5; j++) { sc.fillStyle = 'rgba(255,250,235,.9)'; sc.fillRect(X + 90 + j * 205, Z + 72, 70, 5); }
			sc.fillStyle = '#0c0d11'; for (let j = 0; j <= 6; j++) sc.fillRect(X + j * 170 - 4, Z + 60, 8, 196); sc.fillRect(X, Z + 238, 1024, 18); sc.fillStyle = 'rgba(255,255,255,.05)'; for (let j = 0; j < 6; j++) { sc.beginPath(); sc.moveTo(X + j * 170 + 40, Z + 60); sc.lineTo(X + j * 170 + 90, Z + 60); sc.lineTo(X + j * 170 + 40, Z + 256); sc.lineTo(X + j * 170 - 10, Z + 256); sc.fill(); }
			const u = sc.createLinearGradient(0, Z, 0, Z + 62); u.addColorStop(0, `hsl(${h},80%,44%)`); u.addColorStop(1, `hsl(${h},85%,30%)`); sc.fillStyle = u; sc.fillRect(X, Z, 1024, 62); sc.fillStyle = `hsl(${h},90%,72%)`; sc.fillRect(X, Z + 58, 1024, 4);
			sc.fillStyle = '#fff'; sc.font = '800 46px ' + JP; sc.textAlign = 'center'; sc.textBaseline = 'middle'; const ad = ['ラーメン', '居酒屋', 'コンビニ', '喫茶店', '薬局', '焼肉', 'カラオケ', '本屋'][i]; sc.fillText(ad, X + 300, Z + 32); sc.font = '700 26px Arial'; sc.fillText(['RAMEN 24H', 'IZAKAYA', 'MART 24', 'COFFEE', 'DRUG STORE', 'YAKINIKU', 'KARAOKE', 'BOOKS'][i], X + 740, Z + 33);
			sc.restore();
		}
		const toRoad = k => Y.yaw + (k > 0 ? Math.PI / 2 : -Math.PI / 2), face = H.w / 2 + 6.4;
		const pm = new T.MeshBasicMaterial({map: tx(sc), color: nt ? 0xffffff : 0x99a0a8});
		pm.onBeforeCompile = s => { s.vertexShader = s.vertexShader.replace('#include <uv_vertex>', '#include <uv_vertex>\nfloat sd=floor(fract(sin(dot(instanceMatrix[3].xz,vec2(12.9,78.2)))*43758.5)*8.);vMapUv=vec2((uv.x+mod(sd,2.))/2.,1.-(1.-uv.y+floor(sd/2.))/4.);'); };
		mir(inst(new T.PlaneGeometry(1, 1), pm, sg.map(a => { Y.at(a[0], a[1] * (face - .06), pt); return [pt.x, 2.16, pt.z, toRoad(a[1]), a[3] * .92, 4, 1]; }), 0));
		// dikey neonlar: sürücüye bakar
		const words = ['東京', 'ラーメン', 'カラオケ', 'ホテル', '寿司', '居酒屋', '薬', 'ゲーム', '銀座', '焼肉', '渋谷', '喫茶'], at = cv(1536, 512);
		words.forEach((w, i) => {
			const h = [345, 190, 48, 320, 12, 210, 130, 280, 50, 0, 175, 30][i], x = i * 128, full = i % 3 === 0, n = w.length, f = Math.min(100, 470 / n);
			at.fillStyle = '#0a0a12'; at.fillRect(x, 0, 128, 512); at.fillStyle = full ? `hsl(${h},90%,46%)` : '#0d0d16'; at.fillRect(x + 6, 6, 116, 500);
			at.strokeStyle = `hsl(${h},100%,65%)`; at.lineWidth = 7; at.strokeRect(x + 9, 9, 110, 494);
			at.fillStyle = full ? '#fff' : `hsl(${h},100%,70%)`; at.font = `800 ${f}px ${JP}`; at.textAlign = 'center'; at.textBaseline = 'middle';
			[...w].forEach((ch, j) => at.fillText(ch, x + 64, 256 + (j - (n - 1) / 2) * f * 1.02));
		});
		const nm = new T.MeshBasicMaterial({map: tx(at), side: T.DoubleSide, color: new T.Color(1, 1, 1).multiplyScalar(nt ? 1.5 : .9)});
		nm.onBeforeCompile = s => { s.vertexShader = s.vertexShader.replace('#include <uv_vertex>', '#include <uv_vertex>\nfloat sd=floor(fract(sin(dot(instanceMatrix[3].xz,vec2(39.3,11.1)))*43758.5)*12.);vMapUv=vec2((uv.x+sd)/12.,uv.y);'); };
		const nl = [];
		for (const a of sg) for (let i = 0; i < (rnd() < .75 ? 1 : 2); i++) { const h = rr(5, Math.min(13, a[2] * .55)); Y.at(a[0] + rr(-.35, .35) * a[3], a[1] * (face - h * .125 - .1), pt); nl.push([pt.x, rr(4.6, 5.6) + h / 2 + i * h, pt.z, Y.yaw + Math.PI, h * .25, h, 1]); }
		mir(inst(new T.PlaneGeometry(1, 1), nm, nl, 0));
		// sokak lambaları ve yerdeki ışıkları
		const pole = mergeGeometries([new T.CylinderGeometry(.07, .11, 7.4, 8).translate(0, 3.7, 0), new T.BoxGeometry(2.4, .08, .12).translate(-1.15, 7.4, 0)]), pl = [];
		for (let s = 0; s < Y.L; s += 27) for (const k of [1, -1]) { Y.at(s + (k > 0 ? 0 : 13), k * (H.w / 2 + .9), pt); pl.push([pt.x, 0, pt.z, Y.yaw + (k > 0 ? Math.PI : 0), 1]); }
		mir(inst(pole, new T.MeshStandardMaterial({color: 0x3a3d45, metalness: .6, roughness: .4}), pl, 0));
		mir(inst(new T.BoxGeometry(.75, .08, .26).translate(-2.1, 7.34, 0), new T.MeshBasicMaterial({color: nt ? new T.Color(4, 3.5, 2.8) : 0x888888}), pl, 0));
		if (nt) {
			const c = cv(128, 128), q = c.createRadialGradient(64, 64, 0, 64, 64, 64); q.addColorStop(0, 'rgba(255,226,180,.55)'); q.addColorStop(1, 'rgba(255,200,140,0)'); c.fillStyle = q; c.fillRect(0, 0, 128, 128);
			inst(new T.PlaneGeometry(1, 1).rotateX(-Math.PI / 2), new T.MeshBasicMaterial({map: tx(c), transparent: true, blending: T.AdditiveBlending, depthWrite: false, opacity: .5}), pl.map(a => [a[0] - Math.cos(a[3]) * 2.6, .03, a[2] + Math.sin(a[3]) * 2.6, 0, 15]), 0).renderOrder = 3;
		}
		// üst levhalar
		[['渋谷', 'Shibuya'], ['銀座', 'Ginza'], ['新宿', 'Shinjuku'], ['上野', 'Ueno'], ['東京', 'Tokyo']].forEach((n, i) => {
			const c = cv(1024, 320); c.fillStyle = '#0d6b47'; c.fillRect(0, 0, 1024, 320); c.strokeStyle = '#fff'; c.lineWidth = 8; c.strokeRect(12, 12, 1000, 296); c.fillStyle = '#fff'; c.textAlign = 'center';
			c.font = '800 104px ' + JP; c.fillText(n[0], 340, 150); c.font = '600 62px Arial'; c.fillText(n[1], 340, 250); c.font = '800 150px Arial'; c.fillText('↑', 800, 210);
			const w = H.w + 3, gr = new T.Group(), mt = new T.MeshStandardMaterial({color: 0x6b7078, metalness: .6, roughness: .4}), im = tx(c);
			for (const k of [1, -1]) { const p = new T.Mesh(new T.CylinderGeometry(.16, .2, 7.6, 10), mt); p.position.set(k * w / 2, 3.8, 0); gr.add(p); }
			const b = new T.Mesh(new T.BoxGeometry(w, .3, .3), mt); b.position.y = 7.5; gr.add(b);
			const t = new T.Mesh(new T.PlaneGeometry(6.6, 2.1), new T.MeshStandardMaterial({map: im, emissive: 0xffffff, emissiveMap: im, emissiveIntensity: nt ? .75 : .1}));
			t.position.set(-w / 4 + .6, 6.5, -.2); t.rotation.y = Math.PI; gr.add(t);
			Y.at(140 + i * Y.L / 5, 0, pt); gr.position.copy(pt); gr.rotation.y = Y.yaw; g.add(gr); if (wet) refl.add(gr.clone());
		});
		// Tokyo Kulesi: halkanın ortasında, her yerden görünür
		const bar = (a, b, t) => { const d = b.clone().sub(a), l = d.length(), m = new T.BoxGeometry(t, l, t); m.applyQuaternion(new T.Quaternion().setFromUnitVectors(new T.Vector3(0, 1, 0), d.normalize())); return m.translate((a.x + b.x) / 2, (a.y + b.y) / 2, (a.z + b.z) / 2); };
		const tw = [], R = y => 58 * Math.pow(1 - y / 333, 2.1) + 2.2 * (1 - y / 333) + .8, ys = [0, 22, 42, 60, 77, 92, 106, 119, 131, 142, 152, 162, 172, 182, 192, 202, 212, 222, 232, 242, 252, 262, 272], co = (k, y) => { const r = R(y), a = k * Math.PI / 2 + Math.PI / 4; return new T.Vector3(Math.cos(a) * r, y, Math.sin(a) * r); };
		for (let i = 0; i < ys.length - 1; i++) for (let j = 0; j < 4; j++) { tw.push(bar(co(j, ys[i]), co(j, ys[i + 1]), 1.5), bar(co(j, ys[i + 1]), co(j + 1, ys[i + 1]), .8)); if (i) tw.push(bar(co(j, ys[i]), co(j + 1, ys[i + 1]), .7), bar(co(j + 1, ys[i]), co(j, ys[i + 1]), .7)); }
		tw.push(new T.CylinderGeometry(.5, 1.1, 60, 6).translate(0, 302, 0));
		const tt = new T.Group();
		tt.add(new T.Mesh(mergeGeometries(tw), new T.MeshBasicMaterial({color: nt ? new T.Color(2.1, .62, .16) : 0xd8492a})), new T.Mesh(mergeGeometries([new T.BoxGeometry(27, 11, 27).translate(0, 148, 0), new T.CylinderGeometry(6.5, 6.5, 9, 12).translate(0, 246, 0)]), new T.MeshBasicMaterial({color: nt ? new T.Color(1.7, 1.5, 1.25) : 0xe8e8e8})));
		g.add(tt); if (wet) refl.add(tt.clone());
	}

	function kir() {
		const N = 190, size = 2500, ge = new T.PlaneGeometry(size, size, N, N).rotateX(-Math.PI / 2), p = ge.attributes.position, col = [], c = new T.Color();
		const out = (x, z, i) => Math.hypot(x, z / 1.12) > Math.hypot(Y.P[i].x, Y.P[i].z / 1.12);
		const hh = (x, z) => {
			const [d, i] = Y.near(x, z), ry = Y.P[i].y;
			let h = (fbm(x * .0045 + 9, z * .0045 + 3) - .42) * (snow ? 150 : bog ? 120 : sea ? 70 : kap ? 74 : yay ? 190 : 88) + (fbm(x * .02, z * .02) - .5) * 7;
			const e = sea && out(x, z, i) ? sst(d, H.w / 2 + 3, H.w / 2 + 46) : sst(d, H.w / 2 + 12, H.w / 2 + (sea ? 60 : 72));
			if (sea) h = out(x, z, i) ? -36 : Math.abs(h) * 1.1 + 6;
			return (ry - .3) * (1 - e) + (h + (sea && h < 0 ? 0 : ry * .6 + 6)) * e;
		};
		const A = (snow ? [0xdfe8f0, 0xb9c7d4, 0x7d8791] : sea ? [0x8b8a4e, 0xa59a62, 0xb7a68a] : saat === 'aksam' ? [0x5c6a2c, 0x3f5226, 0x6b5c3a] : [0x4f6b2c, 0x36512a, 0x6d6344]).map(x => new T.Color(x));
		for (let i = 0; i < p.count; i++) { const x = p.getX(i), z = p.getZ(i); p.setY(i, hh(x, z)); c.copy(A[0]).lerp(A[1], T.MathUtils.clamp(fbm(x * .03, z * .03) * 1.7 - .35, 0, 1)); col.push(c.r, c.g, c.b); }
		ge.computeVertexNormals();
		const no = ge.attributes.normal;
		for (let i = 0; i < p.count; i++) { const s = sst(1 - no.getY(i), .1, .3); col[i * 3] += (A[2].r - col[i * 3]) * s; col[i * 3 + 1] += (A[2].g - col[i * 3 + 1]) * s; col[i * 3 + 2] += (A[2].b - col[i * 3 + 2]) * s; }
		ge.setAttribute('color', new T.Float32BufferAttribute(col, 3));
		const mk = []; // ot örtüsü, kaya, genel ton
		for (let i = 0; i < p.count; i++) { const x = p.getX(i), z = p.getZ(i), d = Y.near(x, z)[0]; mk.push(T.MathUtils.clamp(fbm(x * .03, z * .03) * 2.4 - .75 + (d < 16 ? .5 : 0), 0, 1), sst(1 - no.getY(i), sea ? .06 : .12, sea ? .2 : .32), .78 + .44 * fbm(x * .011 + 4, z * .011)); }
		ge.setAttribute('mk', new T.Float32BufferAttribute(mk, 3)); ge.deleteAttribute('color');
		const zemin = (t1, t2, t3, o, mask) => { const m = new T.MeshStandardMaterial({map: DK[t1], roughness: 1, envMapIntensity: .7, ...o}); m.onBeforeCompile = q => { Object.assign(q.uniforms, {t2: {value: DK[t2]}, t3: {value: DK[t3]}});
			q.vertexShader = q.vertexShader.replace('#include <common>', `#include <common>\nvarying vec3 wP,vK;${mask ? 'attribute vec3 mk;' : ''}`).replace('#include <begin_vertex>', `#include <begin_vertex>\nwP=(modelMatrix*vec4(position,1.)).xyz;vK=${mask ? 'mk' : 'vec3(uv.x,0.,1.)'};`);
			q.fragmentShader = q.fragmentShader.replace('#include <common>', `#include <common>\nvarying vec3 wP,vK;uniform sampler2D t2,t3;
vec3 iki(sampler2D t,vec2 p){return mix(texture2D(t,p).rgb,texture2D(t,p.yx*.27+.37).rgb,.45);}`).replace('#include <map_fragment>', `vec3 A=iki(map,wP.xz*.30),B=iki(t2,wP.xz*.24),K=iki(t3,vec2(wP.x+wP.z,wP.y*1.3)*.09);
float w=vK.x;${mask ? '' : `w=smoothstep(.25,.8,${mask === 0 ? 'vK.x' : '1.-vK.x'}+(A.g-.25)*.9);`}vec3 G=mix(A,B,smoothstep(.35,.65,w+(A.g-B.g)*.5));G=mix(G,K,vK.y);diffuseColor.rgb*=G*vK.z;`); }; m.customProgramCacheKey = () => 'zemin' + mask; return m; };
		const zt = snow ? ['karz', 'karz', 'kaya', {color: 0xf4f8ff}] : kap ? ['kuru', 'kuru', 'kaya', {color: new T.Color(1.75, 1.42, 1.05)}] : yay ? ['yes', 'orm', 'kaya', {color: new T.Color(.78, 1.12, .50)}] : sea ? ['kuru', 'yes', 'kaya', {color: new T.Color(1.15, 1.1, 1.0)}] : ['orm', 'yes', 'kaya', {color: saat === 'aksam' ? new T.Color(.85, .78, .55) : new T.Color(.72, .85, .55)}];
		const gm = new T.Mesh(ge, zemin(...zt, 1)); gm.receiveShadow = true; g.add(gm);
		const ray = (x, z) => { const f = size / N, u = (x + size / 2) / f, v = (z + size / 2) / f, i = Math.floor(u), j = Math.floor(v); if (i < 0 || j < 0 || i >= N || j >= N) return 0; const a = u - i, b = v - j, y = (I, J) => p.getY(J * (N + 1) + I); const B = y(i, j + 1), C = y(i + 1, j); if (a + b < 1) { const A = y(i, j); return A + (C - A) * a + (B - A) * b; } const D = y(i + 1, j + 1); return D + (B - D) * (1 - a) + (C - D) * (1 - b); }; // çizilen üçgenin tam üstü
		for (const k of [1, -1]) { // banket
			const a = H.w / 2 * k, b = (H.w / 2 + 3.4) * k, m = new T.Mesh(k > 0 ? ribbon(Y, a, b, -.01, 3, -.6) : ribbon(Y, b, a, -.6, 3, -.01), zemin(snow ? 'karz' : sea || kap ? 'kuru' : 'orm', snow ? 'karz' : kap ? 'kuru' : 'yes', 'kaya', {color: snow ? 0xf4f8ff : kap ? new T.Color(1.7, 1.4, 1.05) : sea ? new T.Color(1.35, 1.25, 1.1) : new T.Color(.85, .82, .66)}, k > 0 ? 0 : null));
			m.receiveShadow = true; g.add(m);
		}
		// ağaçlar
		const TUR = {camb: [6.3, 14.2, .24], fidan: [5.5, 8.91, .2], fidk: [5.5, 8.91, .2], ada: [4.64, 3.44, .12], jak: [25.68, 19.66, .3]};
		const agac = {};
		const put = (x, z, far) => {
			const [d, i] = Y.near(x, z); if (d < H.w / 2 + (far ? 6 : 4.2)) return;
			const y = ray(x, z) - .12; if (sea && (y < -4 || (out(x, z, i) && d > 14))) return;
			const q = rnd(); let k, s; if (bog && !far && d < 24 && q > .30) return; if (yay && (fbm(x * .011 + 5, z * .011) < (d < 60 ? .60 : .53) || (d < 20 && q > .35))) return; // yayla: açık çayır, yer yer koru
			if (snow) { k = 'fidk'; s = rr(.8, 1.9); } else if (kap) { k = 'ada'; s = rr(.4, 1.05); } else if (sea) { k = q < .84 ? 'ada' : 'fidan'; s = k === 'ada' ? rr(.8, 1.7) : rr(.7, 1.3); }
			else { k = q < .40 ? 'camb' : q < .93 || d < 20 ? 'fidan' : 'jak'; s = k === 'camb' ? rr(.85, 1.45) : k === 'fidan' ? rr(.55, 1.55) : rr(.5, .8); }
			const l = rr(.8, 1.12) * (1 - .30 * sst(d, 12, 40)), c = new T.Color(l, l, l * rr(.92, 1.04)); if (saat === 'aksam' && k === 'jak') c.multiply(new T.Color(1.9, 1.0, .35)); if (k === 'ada') c.multiply(new T.Color(1.05, 1.0, .95));
			(agac[k] ||= []).push([x, y, z, s, s * rr(.92, 1.1), rnd() * 8, c]);
		};
		for (let s = 0; s < Y.L; s += 2.1) for (const k of [1, -1]) for (let j = 0; j < 5; j++) { if (rnd() > (kap ? .07 : bog ? .14 : sea ? (j ? .2 : .3) : 1)) continue; Y.at(s + rr(-2, 2), k * (H.w / 2 + 4.4 + Math.pow(rnd(), 1.5) * (12 + j * 18)), pt); put(pt.x, pt.z); }
		for (let i = 0; i < (kap ? 1100 : bog ? 1500 : sea ? 1600 : 7000); i++) put(rr(-900, 900), rr(-950, 950), 1);
		// Ağaç fotoğrafı: sekiz yönden çekilmiş; kameraya en yakın iki yön arasında geçer.
		const yon = `attribute vec4 ek;uniform vec3 olc,gun;varying vec4 vC;varying vec2 vQ;varying float vG;
vec3 levha(vec3 bak,out vec3 nn){vec3 o=vec3(instanceMatrix[3].x,0.,instanceMatrix[3].z);vec3 d=normalize(vec3(bak.x,0.,bak.z)-o);vec3 sag=vec3(d.z,0.,-d.x);
float a=mod(atan(d.x,d.z)/6.2831853*8.+ek.x,8.),i=floor(a),f=a-i;vec2 k0=vec2(mod(i,4.),floor(i/4.)),k1;float j=mod(i+1.,8.);k1=vec2(mod(j,4.),floor(j/4.));
vec2 q=vec2(.5+position.x*.992,1.-position.y);vC=vec4((k0+q)*vec2(.25,.5),(k1+q)*vec2(.25,.5));vC.yw=1.-vC.yw;vG=smoothstep(.44,.56,f);vQ=position.xy;
nn=normalize(sag*position.x*1.5+d*.75+vec3(0.,.25+position.y*.6,0.));return sag*position.x*olc.x+vec3(0.,position.y*olc.y,0.);}`;
		const parca = `varying vec4 vC;varying vec2 vQ;varying float vG;`, oku = `vec4 k1=texture2D(map,vC.xy),k2=texture2D(map,vC.zw),kt=vG>fract(52.9829189*fract(dot(gl_FragCoord.xy,vec2(.06711056,.00583715))))?k2:k1;
{vec2 dx=dFdx(vC.xy)*vec2(1280.),dy=dFdy(vC.xy)*vec2(1280.);float mp=max(0.,.5*log2(max(dot(dx,dx),dot(dy,dy))));kt.a*=1.+mp*.35;}`;
		for (const k in agac) {
			const L = agac[k], [w, h] = TUR[k], q = new T.PlaneGeometry(1, 1).translate(0, .5, 0), u = {olc: {value: new T.Vector3(w, h, 0)}, gun: {value: sun}, gk: {value: hor.clone().lerp(new T.Color(S.s), saat === 'aksam' && hava === 'acik' ? .55 : .1).multiplyScalar(nt ? .35 : saat === 'aksam' ? .95 : .5)}};
			const mt = new T.MeshLambertMaterial({map: DK[k], alphaTest: .42, side: T.DoubleSide}); mt.alphaToCoverage = true;
			mt.onBeforeCompile = z => { Object.assign(z.uniforms, u);
				z.vertexShader = z.vertexShader.replace('#include <common>', '#include <common>\n' + yon).replace('#include <beginnormal_vertex>', 'vec3 nn;vec3 lp=levha(cameraPosition,nn);vec3 objectNormal=nn;').replace('#include <begin_vertex>', 'vec3 transformed=lp;');
				z.fragmentShader = z.fragmentShader.replace('#include <common>', '#include <common>\n' + parca).replace('#include <map_fragment>', oku + `diffuseColor*=vec4(kt.rgb*${snow ? '1.7' : '1.75'},kt.a);`).replace('#include <normal_fragment_begin>', 'vec3 normal=normalize(vNormal);vec3 nonPerturbedNormal=normal;').replace('#include <lights_fragment_end>', `#include <lights_fragment_end>\nreflectedLight.indirectDiffuse+=diffuseColor.rgb*gk;reflectedLight.directDiffuse*=.8;`).replace('uniform vec3 diffuse;', 'uniform vec3 diffuse,gk;'); };
			const dm = new T.MeshDepthMaterial({depthPacking: T.RGBADepthPacking, map: DK[k], alphaTest: .4, side: T.DoubleSide});
			dm.onBeforeCompile = z => { Object.assign(z.uniforms, u); z.vertexShader = z.vertexShader.replace('#include <common>', '#include <common>\n' + yon).replace('#include <begin_vertex>', 'vec3 nn;vec3 transformed=levha(instanceMatrix[3].xyz+gun*100.,nn);'); z.fragmentShader = z.fragmentShader.replace('#include <common>', '#include <common>\n' + parca).replace('#include <map_fragment>', oku + 'diffuseColor.a*=kt.a;'); };
			for (const [B, kx, kz] of parcala(L, 260)) {
				const qq = q.clone(), eb = new Float32Array(B.length * 4), m = new T.InstancedMesh(qq, mt, B.length); m.customDepthMaterial = dm; m.castShadow = true; let y0 = 1e9, y1 = -1e9;
				B.forEach((a, i) => { M.makeScale(a[3], a[4], a[3]); M.setPosition(a[0], a[1], a[2]); m.setMatrixAt(i, M); m.setColorAt(i, a[6]); eb[i * 4] = a[5]; y0 = Math.min(y0, a[1]); y1 = Math.max(y1, a[1] + h * a[4]); });
				m.boundingSphere = new T.Sphere(new T.Vector3(kx, (y0 + y1) / 2, kz), Math.hypot(185 + w, (y1 - y0) / 2)); qq.setAttribute('ek', new T.InstancedBufferAttribute(eb, 4)); g.add(m);
			}
		}
		if (!snow) { // otlar
			const kr = sea || kap || (saat === 'aksam' && !yay), gg = new T.PlaneGeometry(2.5, .94).translate(0, .40, 0), l = [];
			for (let s = 0; s < Y.L; s += .5) for (const k of [1, -1]) for (let j = 0; j < 3; j++) {
				if (kap && rnd() < .72) continue;
				Y.at(s, k * (H.w / 2 + 1.7 + Math.pow(rnd(), 1.5) * 11), pt);
				const [d, i] = Y.near(pt.x, pt.z); if (d < H.w / 2 + 1.5) continue;
				const y = d < H.w / 2 + 3.4 ? Math.max(Y.P[i].y - .03 - (d - H.w / 2) * .175, ray(pt.x, pt.z)) : ray(pt.x, pt.z); if (y < -7) continue;
				const e = rr(.35, 1) * (d < H.w / 2 + 3 ? .62 : 1), t = rr(.75, 1.2), a = [pt.x, y - .03, pt.z, 0, e * 1.1 * (rnd() < .5 ? -1 : 1), e, 1]; a.c = new T.Color(t * 2.2, t * 2.2, t * 2.0); l.push(a);
			}
			const om = new T.MeshLambertMaterial({map: DK[kr ? 'otk' : 'ot'], alphaTest: .4, side: T.DoubleSide}); om.alphaToCoverage = true;
			const ogk = {value: hor.clone().lerp(new T.Color(S.s), .3).multiplyScalar(nt ? .3 : .75)}; om.onBeforeCompile = z => { z.uniforms.gk = ogk; z.fragmentShader = z.fragmentShader.replace('uniform vec3 diffuse;', 'uniform vec3 diffuse,gk;').replace('#include <lights_fragment_end>', '#include <lights_fragment_end>\nreflectedLight.indirectDiffuse+=diffuseColor.rgb*gk;'); z.vertexShader = z.vertexShader.replace('#include <beginnormal_vertex>', 'vec3 objectNormal=vec3(0.,1.,0.);').replace('#include <begin_vertex>', 'vec3 oo=instanceMatrix[3].xyz,dd=normalize(vec3(cameraPosition.x-oo.x,0.,cameraPosition.z-oo.z));vec3 transformed=vec3(position.x*dd.z,position.y+sin(oo.x*3.+oo.z)*.02,-position.x*dd.x*instanceMatrix[0].x);'); z.fragmentShader = z.fragmentShader.replace('#include <map_fragment>', '#include <map_fragment>\ndiffuseColor.rgb*=mix(1.9,1.,smoothstep(0.,.45,vMapUv.y));diffuseColor.a*=smoothstep(.0,.16,vMapUv.y+diffuseColor.g*.5-.05);').replace('#include <normal_fragment_begin>', 'vec3 normal=normalize(vNormal);vec3 nonPerturbedNormal=normal;'); };
			for (const [B, x, z] of parcala(l, 60)) { const m = inst(gg.clone(), om, B, 0); m.receiveShadow = true; m.frustumCulled = true; m.computeBoundingSphere(); (scene.userData.yakin ||= []).push([m, x, z, 215]); }
		}
		const rk = new T.IcosahedronGeometry(1, 1), rq = rk.attributes.position, rl = [];
		for (let i = 0; i < rq.count; i++) { const w = .75 + .5 * noise(rq.getX(i) * 3 + 5, rq.getZ(i) * 3 + rq.getY(i) * 2); rq.setXYZ(i, rq.getX(i) * w, rq.getY(i) * w * .7, rq.getZ(i) * w); }
		rk.computeVertexNormals();
		for (let i = 0; i < 520; i++) { Y.at(rr(0, Y.L), (rnd() < .5 ? 1 : -1) * (H.w / 2 + rr(4, 24)), pt); if (Y.near(pt.x, pt.z)[0] < H.w / 2 + 3.4) continue; rl.push([pt.x, Math.max(ray(pt.x, pt.z), -9) + .05, pt.z, rr(0, 6), rr(.25, 1.4)]); }
		inst(rk, new T.MeshStandardMaterial({map: DK.kaya, color: snow ? 0xd9e4ee : new T.Color(1.2, 1.15, 1.05), roughness: 1}), rl);
		// korkuluk: virajın dışında, sahilde deniz tarafında
		const post = [], cu = new T.MeshStandardMaterial({color: 0xb9c0c6, metalness: .7, roughness: .38, side: T.DoubleSide});
		for (const k of [1, -1]) {
			const pos = [], ix = []; let run = false, b = 0;
			for (let i = 0; i <= Y.N; i++) {
				const s = i * Y.d, x = k * (H.w / 2 + .75); Y.at(s, x, pt);
				const kk = Y.K[i % Y.N], on = sea ? out(pt.x, pt.z, i % Y.N) : Math.abs(kk) > .0032;
				if (!on) { run = false; continue; }
				[.42, .52, .58, .68, .78].forEach((h, j) => { Y.at(s, x + (j % 2 ? -.05 : .02) * k, pt); pos.push(pt.x, pt.y + h, pt.z); });
				const o = pos.length / 3 - 5; if (run) for (let j = 0; j < 4; j++) ix.push(b + j, b + j + 1, o + j, b + j + 1, o + j + 1, o + j);
				b = o; run = true;
				if (i % 2 === 0) { Y.at(s, x + .1 * k, pt); post.push([pt.x, pt.y + .25, pt.z, Y.yaw, 1]); }
			}
			if (!ix.length) continue;
			const q = new T.BufferGeometry(); q.setAttribute('position', new T.Float32BufferAttribute(pos, 3)); q.setIndex(ix); q.computeVertexNormals();
			const m = new T.Mesh(q, cu); m.castShadow = true; g.add(m);
		}
		if (post.length) inst(new T.BoxGeometry(.1, 1.05, .12), new T.MeshStandardMaterial({color: 0x8a9096, metalness: .5, roughness: .5}), post);
		const dk = [];
		for (let s = 0; s < Y.L; s += 25) for (const k of [1, -1]) { Y.at(s, k * (H.w / 2 + .95), pt); dk.push([pt.x, pt.y + .38, pt.z, Y.yaw, 1]); }
		inst(new T.BoxGeometry(.11, 1.05, .05), new T.MeshStandardMaterial({color: 0xf1f3f5, roughness: .6}), dk);
		inst(new T.BoxGeometry(.12, .13, .055), new T.MeshBasicMaterial({color: nt ? new T.Color(2.4, .5, .2) : 0xc23a22}), dk.map(a => [a[0], a[1] + .32, a[2], a[3], 1]), 0);
		for (let L = 0; L < 2; L++) { // uzak dağlar
			const n = 220, ps = [], ix = [], R0 = 1500 + L * 520, cl = new T.Color(snow ? 0xdfe8f2 : kap ? 0xb99c7e : yay ? 0x4a7a4e : sea ? 0x7f93a6 : 0x3f5a56).lerp(hor, L ? .72 : .5);
			for (let i = 0; i <= n; i++) {
				const a = i / n * Math.PI * 2, h = (snow ? 420 : sea ? 170 : 250) * (.35 + fbm(Math.cos(a) * 3.2 + L * 9 + 20, Math.sin(a) * 3.2 + 20) * 1.15) * (1 + L * .45);
				ps.push(Math.cos(a) * R0, -60, Math.sin(a) * R0, Math.cos(a) * (R0 + 260), h, Math.sin(a) * (R0 + 260)); if (i < n) ix.push(i * 2, i * 2 + 1, i * 2 + 2, i * 2 + 1, i * 2 + 3, i * 2 + 2);
			}
			const q = new T.BufferGeometry(); q.setAttribute('position', new T.Float32BufferAttribute(ps, 3)); q.setIndex(ix);
			const m = new T.Mesh(q, new T.MeshBasicMaterial({color: nt ? cl.multiplyScalar(.35) : cl, fog: false, side: T.DoubleSide, transparent: true, depthWrite: false, opacity: hava === 'sis' ? 0 : hava === 'acik' ? 1 : .22})); m.renderOrder = -2 - L; g.add(m);
		}
		if (sea) {
			const c3 = cv(512, 512), im = c3.createImageData(512, 512), W2 = [];
			for (let i = 0; i < 34; i++) { const k = 2 + Math.floor(Math.pow(rnd(), 1.6) * 30), a = rr(-1.1, 1.1) + (rnd() < .3 ? 2 : 0), kx = Math.round(Math.cos(a) * k), ky = Math.round(Math.sin(a) * k); if (kx || ky) W2.push([kx, ky, rr(0, 6.28), 1 / Math.pow(Math.hypot(kx, ky), .95)]); }
			const hv = new Float32Array(512 * 512); for (let y = 0; y < 512; y++) for (let x = 0; x < 512; x++) { let h = 0; for (const [a, b, f, k] of W2) { const q = Math.sin((a * x + b * y) / 512 * 6.2831853 + f) * .5 + .5; h += (1 - Math.pow(1 - q, 1.6)) * k; } hv[y * 512 + x] = h; }
			let hmin = 1e9, hmax = -1e9; for (const h of hv) { hmin = Math.min(hmin, h); hmax = Math.max(hmax, h); }
			for (let y = 0; y < 512; y++) for (let x = 0; x < 512; x++) { const h = hv[y * 512 + x], i = (y * 512 + x) * 4; im.data[i] = 128 + (hv[y * 512 + (x + 1) % 512] - h) * 900; im.data[i + 1] = 128 + (hv[(y + 1) % 512 * 512 + x] - h) * 900; im.data[i + 2] = Math.max(0, Math.min(255, (h - hmin) / (hmax - hmin) * 255)); im.data[i + 3] = 255; }
			c3.putImageData(im, 0, 0);
			const n2 = tx(c3, 0, 1), sg2 = new T.PlaneGeometry(2500, 2500, 190, 190).rotateX(-Math.PI / 2), sp = sg2.attributes.position, dp = new Float32Array(sp.count); for (let i = 0; i < sp.count; i++) dp[i] = -10 - p.getY(i); sg2.setAttribute('dp', new T.BufferAttribute(dp, 1));
			const su = {n: {value: n2}, t: {value: 0}, m: {value: foto || null}, q: {value: new T.Vector3(Math.atan2(sun.z, sun.x), hava !== 'acik' ? .467 : saat === 'aksam' ? .612 : .595, fk)}, hz: {value: hor}, ug: {value: gunes}, sc: {value: new T.Color(S.s).multiplyScalar((1 - grey) * (nt ? .25 : 1))}, dr: {value: new T.Color(nt ? 0x020a12 : saat === 'aksam' ? 0x0a2c45 : 0x04395e)}, sg: {value: new T.Color(nt ? 0x06202a : saat === 'aksam' ? 0x2a7f86 : 0x2fc0bd)}, ay: {value: (nt ? .12 : saat === 'aksam' ? .55 : .9) * (1 - grey * .4)}, fd: {value: scene.fog.density}, ka: {value: foto ? 1 : 0}};
			const deniz = new T.ShaderMaterial({uniforms: su, vertexShader: 'attribute float dp;varying vec3 w;varying float d;void main(){d=dp;w=(modelMatrix*vec4(position,1.)).xyz;gl_Position=projectionMatrix*viewMatrix*vec4(w,1.);' + KIVIR.replace('KZ', '-(viewMatrix*vec4(w,1.)).z') + '}',
				fragmentShader: `uniform sampler2D n,m;uniform float t,ay,fd,ka;uniform vec3 q,hz,ug,sc,dr,sg;varying vec3 w;varying float d;
vec3 gok(vec3 v){v.y=abs(v.y);v=normalize(v);float e=asin(clamp(v.y,0.,1.))*57.29578;vec3 c=hz;if(ka>.5){c=texture2D(m,vec2((atan(v.z,v.x)-q.x)/6.2831853+q.y,1.-(90.-e)/93.6)).rgb;c=c*(.85+.9*c*c)*q.z;}return mix(hz,c,smoothstep(0.,.16,v.y));}
void main(){vec3 V=cameraPosition-w;float D=length(V);V/=D;vec2 p=w.xz;
vec3 a=texture2D(n,p*.012+t*vec2(.006,.003)).xyz,b=texture2D(n,p.yx*.037-t*vec2(.011,.007)).xyz,c=texture2D(n,p*.13+t*vec2(-.02,.028)).xyz,e=texture2D(n,p*.0031+t*vec2(.002,-.0014)).xyz;
vec2 g=((a.xy-.5)*1.0+(b.xy-.5)*.85+(c.xy-.5)*.5*smoothstep(260.,20.,D)+(e.xy-.5)*.7);float k=mix(.62,.10,smoothstep(30.,900.,D));vec3 N=normalize(vec3(-g.x*k,1.,-g.y*k));
float F=.02+.98*pow(1.-max(dot(N,V),0.),5.);F=mix(F,F*.72,smoothstep(80.,700.,D));vec3 R=reflect(-V,N);float sh=exp(-max(d,0.)*.13);float hh=a.z*.45+b.z*.35+e.z*.2;
vec3 su=mix(dr,sg,sh*.92);su*=.62+hh*.95;su+=sg*.22*pow(max(0.,hh-.42),1.2)*max(0.,dot(V,-ug)*.5+.5);su*=ay;
vec3 col=mix(su,gok(R),clamp(F,0.,1.));float s=max(dot(R,normalize(ug)),0.);col+=sc*(pow(s,900.)*24.+pow(s,120.)*1.1)*smoothstep(.0,.35,c.z+b.z*.4);
float kp=texture2D(n,p*.085+t*.012).z*.6+texture2D(n,p*.21-t*.02).z*.55,dl=.5+.5*sin(d*1.5+t*.9+a.z*7.);float fo=smoothstep(3.4,.1,d)*smoothstep(.40,.62,kp+dl*.22)+smoothstep(.9,-.1,d)*.7+smoothstep(.90,1.0,a.z*.55+b.z*.5)*.16*smoothstep(400.,40.,D);
col=mix(col,vec3(ay)*.92,clamp(fo,0.,.9));float f=1.-exp(-fd*fd*D*D);col=mix(col,hz,f);gl_FragColor=vec4(col,1.);
#include <tonemapping_fragment>
#include <colorspace_fragment>
}`});
			const w = new T.Mesh(sg2, deniz); w.position.y = -10; g.add(w); up.push(t => su.t.value = t);
			const w0 = new T.Mesh(new T.RingGeometry(1240, 2600, 64).rotateX(-Math.PI / 2), deniz); w0.geometry.setAttribute('dp', new T.BufferAttribute(new Float32Array(w0.geometry.attributes.position.count).fill(30), 1)); w0.position.y = -10.2; g.add(w0);
			const hs = [], rf = [];
			for (let i = 0; i < 90; i++) { Y.at(rr(0, Y.L), 0, pt); const k = 1 - rr(.05, .2), x = pt.x * k, z = pt.z * k, d = Y.near(x, z)[0]; if (d < 18 || d > 140) continue; const y = ray(x, z), s = rr(5, 9), h = rr(4, 7), a = rr(0, 6), e = rr(.8, 1.3); hs.push([x, y + h / 2 - 1, z, a, s, h + 2, s * e]); rf.push([x, y + h + .1, z, a, s * 1.05, .4, s * e * 1.05]); }
			if (!bog) inst(new T.BoxGeometry(1, 1, 1), new T.MeshStandardMaterial({color: 0xf3efe6, roughness: .9}), hs); if (!bog) inst(new T.BoxGeometry(1, 1, 1), new T.MeshStandardMaterial({color: 0x2f6fb0, roughness: .8}), rf);
		}
		const tr = {bogaz, kapa: kapadokya, yayla}[H.tip]; if (tr) tr({g, Y, H, inst, ray, out, rr, rnd, nt, saat, hava, hor, up, scene, cv, tx, fbm, noise, DK});
	}

	// ---- yağmur, kar: kameranın çevresindeki kutuda döner
	if (hava === 'yagmur' || hava === 'kar') {
		const k = hava === 'kar', n = k ? 5200 : 4200, ps = [], sd = [];
		for (let i = 0; i < n; i++) { const x = rr(-26, 26), y = rr(0, 20), z = rr(-26, 26), s = rnd() * .999; ps.push(x, y, z); sd.push(s); if (!k) { ps.push(x, y, z); sd.push(s + 2); } }
		const q = new T.BufferGeometry(); q.setAttribute('position', new T.Float32BufferAttribute(ps, 3)); q.setAttribute('s', new T.Float32BufferAttribute(sd, 1));
		const u = {t: {value: 0}, c: {value: new T.Vector3()}, v: {value: new T.Vector3()}, col: {value: new T.Color(k ? (nt ? 0x8fa0b5 : 0xffffff) : nt ? 0x9fb2d8 : 0xcfd8e0)}};
		const m = new (k ? T.Points : T.LineSegments)(q, new T.ShaderMaterial({transparent: true, depthWrite: false, uniforms: u,
			vertexShader: `attribute float s;uniform float t;uniform vec3 c,v;varying float a;void main(){float q=fract(s),e=step(1.5,s);vec3 p=position;float f=${k ? '2.2+q' : '17.+q*5.'};p.y-=t*f;
${k ? 'p.x+=sin(t*.9+q*40.)*1.1;p.z+=cos(t*.7+q*30.)*1.1;' : ''}p=mod(p-c+vec3(26.,3.,26.),vec3(52.,20.,52.))-vec3(26.,3.,26.)+c;${k ? '' : 'p-=e*(vec3(0.,-f,0.)-v)*.028;'}
vec4 m=viewMatrix*vec4(p,1.);gl_Position=projectionMatrix*m;a=${k ? '.95' : 'mix(.42,.05,e)'}*smoothstep(1.5,5.,-m.z)*smoothstep(26.,12.,-m.z);${k ? 'gl_PointSize=(38.+q*46.)/max(.5,-m.z);' : ''}}`,
			fragmentShader: `uniform vec3 col;varying float a;void main(){float k=1.;${k ? 'k=smoothstep(.5,.12,length(gl_PointCoord-.5));' : ''}gl_FragColor=vec4(col,a*k);
#include <colorspace_fragment>
}`}));
		m.frustumCulled = false; m.renderOrder = 9; scene.add(m);
		up.push((t, c, p, v) => { u.t.value = t; u.c.value.copy(c); if (v) u.v.value.copy(v); });
	}
	return {Y, up, wet, nt, snow, tk, gok: sky};
}
