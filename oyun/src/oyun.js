import * as T from 'three';
import {Son} from './son.js';
import {car, plaka, arabaYukle, benimYukle, benim, kabin} from './araba.js';
import {kokpit, GOZ} from './kokpit.js';
import {kur, yukle, HARITA} from './dunya.js';

export const RENK = [['İnci beyazı', 0xe9ecee], ['Gümüş', 0xaeb6bd], ['Gece siyahı', 0x14171b], ['Gök mavisi', 0x2f6fb4], ['Kiraz', 0x8f1420], ['Yeşil', 0x274b3e], ['Turkuaz', 0x15808a, 5], ['Gün batımı', 0xb8481c, 15], ['Mor gece', 0x35235c, 35]]; // üçüncü sayı: açılması için gereken yıldız
/** Yol tutuşu: yağmurda ve karda araba gerçekten kayar. */
export const TUTUS = {acik: 1, bulut: 1, sis: .97, yagmur: .80, kar: .60};
export const ZOR = {kolay: ['Kolay', .84, .72], orta: ['Orta', .92, .84], zor: ['Zor', 1.0, .95]};
export const LIMIT = {tokyo: 60, orman: 90, sahil: 90, kar: 70, bogaz: 70, kapadokya: 80, yayla: 60};
const cl = T.MathUtils.clamp, lp = T.MathUtils.lerp;

export class Oyun {
	constructor(el) {
		this.el = el;
		const r = this.ren = new T.WebGLRenderer({antialias: false, powerPreference: 'high-performance', preserveDrawingBuffer: !window.VARLIK}); // yalnız ekran görüntüsü araçlarında; telefonda her kareyi kopyalatıp yavaşlatır
		const gl = r.getContext(), bi = gl.getExtension('WEBGL_debug_renderer_info'); this.kart = String(gl.getParameter(bi ? bi.UNMASKED_RENDERER_WEBGL : gl.RENDERER)); this.sade = /swiftshader|software|llvmpipe|basic render/i.test(this.kart) || /[?&]sade=1/.test(location.search); // ekran kartı yok: çizimi işlemci yapar
		r.setPixelRatio(this.sade ? .4 : Math.min(2, window.devicePixelRatio || 1)); this.duz = this.sade; r.toneMapping = T.ACESFilmicToneMapping; r.shadowMap.enabled = !this.sade; r.shadowMap.type = T.PCFSoftShadowMap;
		el.append(r.domElement);
		this.cam = new T.PerspectiveCamera(58, 1, .3, 4200);
		this.in = {steer: 0, gas: 1, fren: 0, guc: 0};
		this.renk = 0;
		this.boy = () => { const w = el.clientWidth, h = el.clientHeight; r.setSize(w, h); this.cam.aspect = w / h; this.cam.updateProjectionMatrix(); this.comp?.boy(w, h, r.getPixelRatio()); };
		addEventListener('resize', this.boy);
	}

	/** Uzun yolda bölüm değiştikçe eski dünya ekran kartından silinir. */
	bosalt() {
		const s = this.sc; if (!s) return; const at = m => { for (const k in m) { const v = m[k]; if (v?.isTexture) v.dispose(); } for (const k in m.uniforms || {}) { const v = m.uniforms[k].value; if (v?.isTexture) v.dispose(); } m.dispose(); };
		s.traverse(o => { o.geometry?.dispose(); if (o.material) [].concat(o.material).forEach(at); if (o.isInstancedMesh) o.dispose(); o.shadow?.map?.dispose(); });
		s.userData.ort?.dispose(); if (s.background?.isTexture) s.background.dispose(); this.comp?.birak(); this.ren.renderLists.dispose(); this.sc = null;
	}

	sahne(bloom) {
		this.bosalt();
		this.ren.info.reset();
		const s = this.sc = new T.Scene(), w = this.el.clientWidth, h = this.el.clientHeight, d = this.ren.getPixelRatio();
		this.comp = new Son(this.ren, w, h, d); [this.comp.guc, this.comp.esik] = this.parlama = bloom;
		return s;
	}

	/** Malzemeler ekran donmadan hazırlansın; bitene dek kare çizilmez (yükleme ya da tünel ekranı durur). */
	async derle() {
		const r = this.ren, s = this.sc; if (!s) return; const n = this.derleniyor = (this.derleniyor || 0) + 1;
		try { r.setRenderTarget(this.duz ? null : this.comp.ana); const m = [...r.compile(s, this.cam)]; r.setRenderTarget(null); const b = performance.now(); while (this.derleniyor === n && performance.now() - b < 15000 && m.some(x => r.properties.get(x).currentProgram?.isReady() === false)) await new Promise(x => setTimeout(x, 30)); } catch { r.setRenderTarget(null); }
		if (this.derleniyor === n) this.derleniyor = 0;
	}

	plakaYaz(t) { plaka(t); }

	async yukle(o) { const b = this.base || '../varlik/'; await Promise.all([arabaYukle(b), yukle(b, HARITA[o.harita], o.hava, o.saat)]); }
	arabaYukle() { return arabaYukle(this.base || '../varlik/'); }
	benimYukle(u, boya) { return benimYukle(u, boya); }
	get benim() { return !!benim(); }

	garaj(o = {}) {
		this.mod = 'garaj';
		const s = this.sahne([.16, .95]);
		s.background = new T.Color(0x07090d); s.fog = new T.Fog(0x07090d, 9, 24);
		const es = new T.Scene(), m = (x, y, z, w, h, k, c = 0xffffff) => { const q = new T.Mesh(new T.PlaneGeometry(w, h), new T.MeshBasicMaterial({color: new T.Color(c).multiplyScalar(k), side: T.DoubleSide})); q.position.set(x, y, z); q.lookAt(0, .6, 0); es.add(q); };
		es.background = new T.Color(0x0b0e13); m(0, 6, 0, 1.5, 9, 4.2); m(-1.9, 5.6, 0, .5, 9, 3); m(1.9, 5.6, 0, .5, 9, 3); m(-6, 2.6, 2, .5, 8, 4, 0xbfd8ff); m(6, 2.4, -1, .5, 8, 3.6, 0xbfd8ff); m(0, 2.6, -8, 9, .4, 3); m(0, 3.4, 9, 9, 2.6, 1.5); m(5.5, 1.8, 7, 1.2, 3.6, 2.6); m(-6, 1.5, 7, 1.6, 3, 1.4); const du = new T.Mesh(new T.SphereGeometry(20, 24, 12), new T.MeshBasicMaterial({color: 0x2a3038, side: T.BackSide})); es.add(du);
		const pm = new T.PMREMGenerator(this.ren), rt = pm.fromScene(es, .015); pm.dispose(); es.traverse(o => { o.geometry?.dispose(); o.material?.dispose(); }); s.environment = rt.texture; s.userData.ort = rt;
		const f = new T.Mesh(new T.CircleGeometry(24, 64), new T.MeshStandardMaterial({color: 0x14181e, roughness: .28, metalness: .5})); f.rotation.x = -Math.PI / 2; s.add(f);
		const ring = new T.Mesh(new T.RingGeometry(3.05, 3.08, 120), new T.MeshBasicMaterial({color: new T.Color(.9, 1.3, 1.9)})); ring.rotation.x = -Math.PI / 2; ring.position.y = .01; s.add(ring);
		const c = this.me = car(RENK[this.renk][1], {lamp: .8, ben: 1}); c.rotation.y = o.yaw ?? -.62; s.add(c);
		const ref = c.clone(); ref.scale.y = -1; ref.position.y = -.01; s.add(ref); f.material.transparent = true; f.material.opacity = .82; this.ref = ref;
		c.userData.wheels.forEach(w => { if (w.f) w.w.rotation.y = .32; });
		const sp = new T.SpotLight(0xffffff, 60, 14, .6, .8); sp.position.set(2, 7, 4); sp.target = c; s.add(sp); const dl = new T.DirectionalLight(0xffffff, 1.1); dl.position.set(-2, 4, 7); s.add(dl);
		this.cam.fov = o.fov ?? 25; this.cam.position.set(o.x ?? 0, o.y ?? 1.75, o.z ?? 8.6); this.cam.setViewOffset(this.el.clientWidth, this.el.clientHeight, -(o.kay ?? 0) * this.el.clientWidth, 0, this.el.clientWidth, this.el.clientHeight);
		this.cam.lookAt(0, .62, 0); this.cam.updateProjectionMatrix();
	}

	/** Garajda parmak yukarı aşağı: arabaya üstten ya da yerden bakış (-.6…1). Araba yan dönünce uzun görünür: kamera biraz geri çekilir. */
	kaldir(u) { const c = this.cam, q = Math.max(0, Math.abs(Math.sin(this.me.rotation.y)) - .56) / .44, r = 8.674 * (1 + .2 * q * q * (3 - 2 * q)), a = .13 + u * (u > 0 ? .42 : .14); c.position.set(0, .62 + Math.sin(a) * r, Math.cos(a) * r); c.lookAt(0, .62, 0); }

	basla(o) {
		this.o = o; this.mod = o.mod; plaka(o.plaka);
		const H = o.canli ? {...HARITA[o.harita], tek: 1} : HARITA[o.harita], s = this.sahne(o.saat === 'gece' ? [.5, .82] : [0, 1]);
		this.cam.clearViewOffset();
		const w = this.w = kur(s, H, o.hava, o.saat, this.ren), Y = this.Y = w.Y, lamp = w.nt || o.hava !== 'acik' ? 1 : .25;
		this.H = H; this.t = 0; this.ex = w.nt ? 1.15 : w.snow ? 1.9 : o.saat === 'aksam' ? 1.75 : o.hava === 'acik' ? 1.45 : 1.6;
		const lane = i => H.lanes === 4 ? [1.75, 5.25][i % 2] : H.w / 4;
		this.cars = []; this.serit = o.canli && H.lanes === 2 ? -lane(0) : lane(0); this.sagx = H.lanes === 2 ? lane(0) : 5.25; this.ara = 0; this.bekle = 0;
		const add = (c, d) => { c.rotation.order = 'YXZ'; s.add(c); this.cars.push(Object.assign({c, s: 0, x: 0, v: 0, psi: 0, st: 0, roll: 0, spin: 0, lap: 0}, d)); };
		const s0 = o.s ?? 60;
		this.tut = TUTUS[H.ad === 'Kar geçidi' ? 'kar' : o.hava]; this.guc = .35; this.gucta = 0; this.arka = 0; this.puan = 0; this.kat = 1; this.temiz = 0; this.yolu = 0; this.sure = 0; this.turlar = []; this.turSay = o.tur || 2; this.bitis = null; this.carpma = 0;
		this.hal = o.mod === 'yaris' && !o.auto ? 'geri' : 'sur'; this.geri = 3.6; this.limit = LIMIT[o.harita]; this.zk = ZOR[o.zor || 'orta'][2];
		const L0 = Y.L, grid = i => ({s: L0 - 14 - i * 8.5, x: (i % 2 ? 1 : -1) * H.w * .2, v: 0, lap: -1});
		if (this.hal === 'geri') { // altı araba, oyuncu en arkada başlar
			const ev = o.ag !== 'konuk', bas = o.ag ? 4 : 5; add(this.me = car(RENK[this.renk][1], {lamp, ben: 1}), {me: 1, ...grid(ev ? 5 : 4)});
			if (o.ag) add(car(RENK[o.renk2 ?? 4][1], {lamp}), {uzak: 1, ...grid(ev ? 4 : 5)}); // öbür telefonun arabası
			[3, 4, 1, 5, 2].slice(0, bas).forEach((r, i) => { const g = grid(i); if (o.ag === 'konuk') g.uzak = 1; add(car(RENK[r][1], {lamp, sade: 1}), {...g, tx: g.x, vt: (34.4 + (4 - i) * .9) * ZOR[o.zor || 'orta'][1]}); });
		} else if (o.mod === 'yaris') {
			add(this.me = car(RENK[this.renk][1], {lamp, ben: 1}), {me: 1, s: s0, x: lane(0), v: o.v ?? 0});
			[[11, 3], [24, 4], [38, 1], [-26, 5], [56, 2]].forEach(([d, r], i) => add(car(RENK[r][1], {lamp, sade: 1}), {s: s0 + d, x: (i % 2 ? 1 : -1) * H.w * .22, tx: (i % 2 ? 1 : -1) * H.w * .22, v: o.v ?? 0, vt: 41 + i * 1.3}));
		} else {
			add(this.me = car(RENK[this.renk][1], {lamp, ben: 1}), {me: 1, s: s0, x: this.serit, v: o.v ?? 0});
			for (let i = 0; i < 12; i++) { const ters = o.canli ? 0 : i % 2, r = [1, 2, 0, 4, 3][i % 5]; add(car(RENK[r][1], {lamp, sade: 1}), {ters, no: i, s: s0 + 48 + i * Y.L / 12 * (ters ? .5 : 1) + (i === 1 ? 20 : 0), x: (ters ? -1 : 1) * lane(1 + i), tx: (ters ? -1 : 1) * lane(1 + i), v: 14, vt: LIMIT[o.harita] / 3.6 * (.62 + i % 4 * .075)}); /* sınırda giden oyuncu öndekini geçebilsin */ }
		}
		if (w.nt || o.hava === 'sis') {
			const L = this.far = new T.SpotLight(0xf3f6ff, w.tk ? 260 : 620, 95, .46, .75, 1.5); s.add(L, L.target);
			const e = this.stop = new T.PointLight(0xff2418, 1.6, 6, 1.8); s.add(e);
		} else this.far = this.stop = null;
		this.cp = null; this.fov = 58; this.kp = null; this.kr = 0; this.ya = null; this.gen = false; this.gecti = 0; this.sel = 0; this.farG = null; this.kurt = 0; this.tikan = 0;
		this.mapFit(); this.kamera(o.cam);
	}

	/** Kamera: 'ic' sürücü koltuğu; kabin ilk istendiğinde kurulur. */
	kamera(k) {
		this.o.cam = k; this.cp = null; const ic = k === 'ic' && !!kabin(), u = this.me.userData; if (ic && !this.kp) { this.kp = kokpit(kabin(), this.w.nt, this.sc.fog.color, this.w.snow && this.o.hava === 'yagmur' ? 'kar' : this.o.hava); u.tilt.add(this.kp.g); this.gt = 0; }
		if (this.kp) this.kp.g.visible = ic; u.dis.forEach(m => m.visible = !ic); this.ic = ic; this.cam.near = ic ? .12 : .3; this.cam.updateProjectionMatrix();
	}

	/** Sürücünün gözü: baş arabayla gider, yatış ve frenleme yumuşar, bakış viraja döner. */
	goz(m, dt) {
		const b = this.cam, u = m.c.userData, V = T.Vector3; m.c.updateMatrixWorld(true); const f = 1 - Math.exp(-dt * 5); this.ga = lp(this.ga || 0, cl(m.a || 0, -9, 6), f); this.gv = lp(this.gv || 0, cl((this.o.canli ? this.kr || 0 : this.Y.k) * 24, -.28, .28), 1 - Math.exp(-dt * 2.2));
		b.position.copy(u.tilt.localToWorld(new V(GOZ[0] + m.roll * .25, GOZ[1], GOZ[2] - this.ga * .003))); b.up.set(0, 1, 0);
		b.lookAt(u.tilt.localToWorld(new V(GOZ[0] - .62 + this.gv * 4, GOZ[1] - .34 - this.ga * .006, 5))); const fv = b.aspect > 1.4 ? 50 : 62; if (b.fov !== fv) { b.fov = fv; b.updateProjectionMatrix(); }
		this.kp.don.rotation.z = lp(this.kp.don.rotation.z, m.st * (this.o.canli ? .7 : 1.2), 1 - Math.exp(-dt * 10));
		this.kp.sil(this.t); if ((this.gt -= dt) <= 0) { this.gt = .14; const q = this.kx(m.c.position); this.kp.yaz({hiz: Math.max(0, Math.round(this.gercek ?? m.v * 3.6)), limit: this.mod === 'yaris' || this.o.canli ? 0 : this.limit, /* canlıda gerçek yolun sınırı değil: yanıltmasın */ guc: cl(m.a / 7, -1, 1), km: (this.yolu / 1000).toFixed(1).replace('.', ','), yol: this.path, nok: q, yer: this.H.ad, hava: this.havaAd || '', saat: new Date().toTimeString().slice(0, 5)}); }
	}

	mapFit() { // küçük harita
		const P = this.Y.P; let a = 1e9, b = -1e9, c = 1e9, d = -1e9;
		for (const p of P) { a = Math.min(a, p.x); b = Math.max(b, p.x); c = Math.min(c, p.z); d = Math.max(d, p.z); }
		const k = 88 / Math.max(b - a, d - c); this.kx = p => [50 + (p.x - (a + b) / 2) * k, 50 + (p.z - (c + d) / 2) * k];
		this.path = 'M' + P.filter((_, i) => i % 6 === 0).map(p => this.kx(p).map(v => v.toFixed(1)).join(' ')).join('L') + 'Z';
	}

	/** Yarış akışı: geri sayım, turlar, bitiş; sürüşte temiz sürüş puanı. */
	akis(dt) {
		const m = this.cars[0], Y = this.Y;
		if (this.hal === 'geri') { if (this.bekle) return; this.geri -= dt; if (this.geri <= 0) { this.hal = 'sur'; this.olay?.('basla'); } return; }
		if (this.hal !== 'sur') return;
		this.sure += dt; this.yolu += m.v * dt; this.gucta = this.in.guc && this.guc > .02 && m.v > 8 ? 1 : 0;
		this.arka = 0; for (const c of this.cars) if (!c.me && !c.ters) { const d = (c.s - m.s + Y.L * 1.5) % Y.L - Y.L / 2; if (d > 5 && d < 20 && Math.abs(c.x - m.x) < 1.5 && m.v > 18) this.arka = 1; }
		if (this.mod === 'yaris') {
			this.guc = cl(this.guc + dt * (this.gucta ? -.34 : (this.arka ? .13 : 0) + Math.min(.16, Math.abs(m.kay || 0) * .7) + .012), 0, 1);
			if (m.lap > this.turlar.length) { const t = this.sure - this.turlar.reduce((a, b) => a + b, 0); this.turlar.push(t); this.olay?.('tur', t); if (m.lap >= this.turSay) { this.bitis = {dizi: this.dizi(), sira: this.sira(), sure: this.sure, tur: Math.min(...this.turlar)}; this.hal = 'bitti'; this.olay?.('bitti', this.bitis); } }
		} else { // hız sınırında, çarpmadan ve yoldan çıkmadan gidildikçe kat artar
			const iyi = (this.o.canli || m.v * 3.6 < this.limit * 1.1) && !this.carpma && !m.dis; if (iyi) { this.temiz += m.v * dt; if (m.v > 3) this.puan += m.v * dt * .1 * this.kat; } else this.temiz = Math.max(0, this.temiz - dt * 260);
			const k = 1 + Math.min(4, Math.floor(this.temiz / 500)); if (k !== this.kat) { if (k > this.kat) this.olay?.('kat', k); this.kat = k; }
		}
		if (!this.o.canli) for (const c of this.cars) if (!c.me && !c.ters) { const d = (c.s - m.s + Y.L * 1.5) % Y.L - Y.L / 2; if (c.ds > 0 && c.ds < 30 && d <= 0 && d > -30) this.gecti = (this.gecti || 0) + 1; else if (c.ds <= 0 && c.ds > -30 && d > 0 && d < 30) this.gecti = Math.max(0, (this.gecti || 0) - 1); c.ds = d; }
		if (this.o.canli) this.trafik(dt); else for (const c of this.cars) if (c.ters) { const d = (c.s - m.s + Y.L * 1.5) % Y.L - Y.L / 2; if (c.dt0 > 0 && c.dt0 < 20 && d <= 0) this.olay?.('karsi', c); c.dt0 = d; }
		if (this.carpma) this.carpma = Math.max(0, this.carpma - dt);
	}

	/** Korna ya da selektör: öndeki araba sağa çekilip hızlanır (yalnız sürüşte). */
	yolVer(uz) {
		if (this.mod !== 'surus' || this.o.canli) return; const m = this.cars[0], L = this.Y.L; let y = null, yd = uz;
		for (const c of this.cars) if (!c.me && !c.ters) { const d = (c.s - m.s + L * 1.5) % L - L / 2; if (d > 3 && d < yd) { yd = d; y = c; } }
		if (y) y.yv = 5;
	}
	selektor() { this.sel = .62; this.yolVer(80); }

	/**
	 * Canlı sürüş: yol tek yönlü, araban hep sol şeritte ve şeridinden çıkmaz; hızı gerçek hız. Sağdakiler sağda kalır,
	 * soldakine uzaktan selektör atılır, sağ şerit boşalınca çekilir. Sen durunca öndekiler de durur; kimseye yaklaşılmaz.
	 */
	trafik(dt) {
		const m = this.cars[0], L = this.Y.L, v = m.v, sol = this.serit, sag = this.sagx; let uz = 60; this.ara = Math.max(0, (this.ara || 0) - dt);
		for (const c of this.cars) if (!c.me) { c.d = (c.s - m.s + L * 1.5) % L - L / 2; if (c.kur) uz = Math.max(uz, c.d); }
		for (const c of this.cars) {
			if (c.me) continue;
			if (!c.kur || c.d < -45 || c.d > 640) { // geride kalan araba ileride yeniden belirir
				uz += 26 + (c.no * 37 + (c.sefer = (c.sefer || 0) + 1) * 53) % 46; c.kur = 1; c.d = uz; c.s = (m.s + uz) % L; c.sola = (c.no + c.sefer) % 2 === 0; c.x = c.tx = c.sola ? sol : sag; c.psi = 0; c.cek = 0; c.oran = (c.sola ? .66 : .60) + (c.no * 7 + c.sefer * 5) % 10 * .012; c.v = v * c.oran;
			}
			c.vt = v < .8 ? 0 : Math.min(v * c.oran, 36); if (c.d <= 0) continue;
			if (c.sola) {
				if (!c.cek && c.d < Math.max(34, v * 3.6) && v > 2.5 && !this.ara) { c.cek = .75; this.ara = 2.2; this.sel = .62; this.olay?.('selek'); }
				else if (c.cek > 0 && (c.cek -= dt) <= 0) c.cek = -1;
				if (c.cek < 0) { let y = 0; for (const o of this.cars) if (o !== c && !o.me && !o.sola && Math.abs(o.d - c.d) < 11) y = o.d > c.d ? -1 : 1; if (!y) { c.sola = 0; c.tx = sag; } else c.vt = v + 2; } // sağı doluysa önce onu geçer
				if (c.d < 10 + v * .55) c.vt = Math.max(c.vt, v + 1.5);
			} else if (c.d < 14 + v * .4 && Math.abs(c.x - sol) < 2.1) c.vt = Math.max(c.vt, v + 1); // çekilirken yavaşlamaz
		}
	}

	/** Görüntüdeki yol: oyunun kendi virajı silinir, yerine gerçek dönüş konur. */
	kivir() {
		const e = this.cam.projectionMatrix.elements; let b = 0, c = 0;
		if (this.o?.canli && this.mod !== 'garaj') {
			const Y = this.Y, m = this.cars[0], p = Y.at(m.s, m.x, new T.Vector3()), a = Y.yaw, tx = Math.sin(a), tz = Math.cos(a), f = z => { const q = Y.at(m.s + z, m.x, new T.Vector3()).sub(p), i = Math.max(z * .5, q.x * tx + q.z * tz); return [i, (-.5 * (this.kr || 0) * i * i - (-q.x * tz + q.z * tx)) / (i * i)]; }, [z1, g1] = f(55), [z2, g2] = f(135);
			c = (g2 - g1) / Math.max(20, z2 - z1); b = g1 - c * z1;
			const g = this.w.gok; if (g) { if (this.ya != null) { let d = a - this.ya; d = Math.atan2(Math.sin(d), Math.cos(d)); g.rotation.y += d; } g.rotation.y -= (this.kr || 0) * m.v * (this.kdt || 0); this.ya = a; }
			const gen = Math.abs(150 * 150 * (b + c * 150)) > 14; if (gen !== this.gen) { this.gen = gen; this.sc.traverse(o => { if (o.isMesh && (o.kes ??= o.frustumCulled)) o.frustumCulled = !gen; }); }
		}
		e[12] = b; e[13] = c;
	}

	/** Araba sıra numaraları, öndekinden arkaya. */
	dizi() { const L = this.Y.L; return this.cars.map((c, i) => [i, c.s + c.lap * L]).sort((a, b) => b[1] - a[1]).map(a => a[0]); }

	sira() { const m = this.cars[0]; return 1 + this.cars.filter(c => !c.me && !c.ters && c.s + c.lap * this.Y.L > m.s + m.lap * this.Y.L).length; }

	/** Takılan araba kendi şeridine, yola dönük ve hareketli bırakılır; kısa süre kimseye çarpmaz. */
	kurtar() {
		const m = this.cars[0], k = this.kime; m.x = this.mod === 'yaris' ? cl(m.x, -this.H.w * .25, this.H.w * .25) : this.serit; m.psi = m.kay = m.st = 0; m.v = Math.max(m.v, 9); m.hay = 2.6; this.kurt = this.tikan = this.carpma = 0; this.kime = null;
		if (k && !k.uzak) { k.s = (m.s - 16 + this.Y.L) % this.Y.L; k.x = k.tx; k.psi = 0; k.v = k.vt; } this.cp = null; this.olay?.('kurtar');
	}

	/** Öbür telefondan gelen araba: [yol (tur dahil), x, hız, açı, direksiyon, ivme, kayma]. Arada kendi hızıyla akıtılır. */
	uzakAl(i, d) { const c = this.cars?.[i]; if (c?.uzak && d) c.h = {m: d[0], x: d[1], v: d[2], psi: d[3], st: d[4], a: d[5], kay: d[6]}; }
	uzakVer(i) { const c = this.cars[i]; return [c.s + c.lap * this.Y.L, c.x, c.v, c.psi, c.st, c.a || 0, c.kay || 0].map(v => +v.toFixed(3)); }
	uzakAdim(c, dt) {
		const h = c.h, L = this.Y.L; if (!h) return; h.m += h.v * dt; let m = c.s + c.lap * L; const e = h.m - m, f = 1 - Math.exp(-dt * 7); m = Math.abs(e) > 30 ? h.m : m + h.v * dt + e * f;
		c.lap = Math.floor(m / L); c.s = m - c.lap * L; c.x = lp(c.x, h.x, f); c.psi = lp(c.psi, h.psi, f); c.st = lp(c.st, h.st, f); c.kay = lp(c.kay || 0, h.kay, f); c.v = h.v; c.a = h.a; c.spin += c.v * dt / .325;
	}

	/** Çarpışınca ya da gaza basıldığı halde gidemeyince kendiliğinden kurtarır. */
	takili(dt) {
		const m = this.cars[0]; if (m.hay > 0) m.hay -= dt; if (this.hal !== 'sur' || this.o.canli || this.o.auto) return;
		if (this.kurt > 0 && (this.kurt -= dt) <= 0) { this.kurtar(); return; }
		this.tikan = m.v < 2.2 && this.in.gas && !this.in.fren && this.sure > 3 ? this.tikan + dt : 0; if (this.tikan > 1.6) this.kurtar();
	}

	step(dt) {
		this.takili(dt);
		this.t += dt; this.akis(dt); const bekle = this.hal === 'geri', bitti = this.hal === 'bitti', me = this.cars[0], mp = me.s + me.lap * this.Y.L;
		const Y = this.Y, H = this.H, race = this.mod === 'yaris', auto = this.o.auto;
		for (const c of this.cars) {
			if (c.uzak) { this.uzakAdim(c, dt); continue; }
			const dir = c.ters ? -1 : 1; Y.at(c.s, 0, this.tmp ||= new T.Vector3());
			const k = Y.k * dir; let w, a;
			let kk = 0; for (let j = 0; j < 9; j++) kk = Math.max(kk, Math.abs(Y.K[(Math.floor(c.s / Y.d) + dir * j * 4 + Y.N * 9) % Y.N]));
			if (bekle) { c.v = 0; c.a = 0; continue; }
			if (c.me && this.o.canli) { // hız, fren ve dönüş gerçek arabanın; yol onun döndüğü kadar kıvrılır
				const o = this.o; o.dn = lp(o.dn || 0, o.don || 0, 1 - Math.exp(-dt * 2.4)); o.don = (o.don || 0) * Math.exp(-dt * .25); this.kr = lp(this.kr || 0, c.v > 1.5 ? cl(o.dn / Math.max(3, c.v), -.024, .024) : 0, 1 - Math.exp(-dt * 4));
				w = k * c.v + (cl((c.x - (o.tx ?? c.tx0 ?? (c.tx0 = c.x))) * .07, -.1, .1) - c.psi) * 4; a = cl(((o.hiz ?? 0) - c.v) * 1.6, -9, 7); c.st = lp(c.st, cl(-this.kr * 70, -1.5, 1.5), 1 - Math.exp(-dt * 8));
			} else if (c.me && !auto && !bitti) {
				c.st = lp(c.st, this.in.steer, 1 - Math.exp(-dt * 7));
				const ist = -c.st * Math.min(1.15, 13.5 / Math.max(6, c.v)) * cl(c.v / 5, 0, 1) + k * c.v * (race ? .35 : .85) * (1 - Math.min(1, Math.abs(c.st) * 1.6)), /* joystick ortadayken araba yolu izler */ enc = 10.8 * this.tut * (1 - this.in.fren * .25) / Math.max(5, c.v), as = Math.abs(ist) / enc;
				w = as > 1 ? Math.sign(ist) * enc * 1.04 : ist; c.kay = lp(c.kay || 0, as > 1 ? Math.sign(ist) * Math.min(.42, (as - 1) * .55 + this.in.fren * .12) : 0, 1 - Math.exp(-dt * (as > 1 ? 3.2 : 4.5))); c.v -= Math.abs(c.kay) * 5.5 * dt;
				a = this.in.gas * (7.6 + this.gucta * 5.5) * (1 - c.v / (race ? 45 + this.gucta * 7 + this.arka * 2 : 47)) - this.in.fren * 12 - .25 - (this.in.gas || this.in.fren ? 0 : 1.1);
				if (!race) a = Math.min(a, (this.limit / 3.6 - c.v) * 1.4); // hız sınırlayıcı: sürüşte sınır aşılmaz
				if (this.o.hiz != null) a = (this.o.hiz - c.v) * 1.2;
			} else {
				let vt = c.me ? (this.o.vt ?? 40) : c.vt; if (race && !auto && !c.me && !bitti) vt *= 1 + cl((mp - (c.s + c.lap * Y.L)) / 900, -.06, .07); if (bitti) vt = Math.min(vt, 24); vt = this.o.canli ? vt : Math.min(vt, Math.sqrt(9.5 * (this.tut ?? 1) * (race && !c.me && !auto ? this.zk : 1) / Math.max(.0012, kk)));
				let xt = c.me ? (this.o.tx ?? c.tx0 ?? (c.tx0 = c.x)) : c.tx;
				if (c.yv > 0) { c.yv -= dt; vt += 5; xt = H.lanes === 4 ? 5.25 : xt + 1.05; }
				for (const o of this.cars) if (o !== c && !o.ters === !c.ters) { const d = ((o.s - c.s) * dir + Y.L * 1.5) % Y.L - Y.L / 2; if (d > 0 && d < 9 + c.v * .5 && Math.abs(o.x - c.x) < 1.9) { if (race) xt = o.x > 0 ? o.x - 2.6 : o.x + 2.6; else vt = Math.min(vt, o.v * (d < 12 ? .85 : 1)); } }
				const pd = cl((c.x - xt) * dir * .07, -.12, .12); w = k * c.v + (pd - c.psi) * 3.2; a = cl((vt - c.v) * 1.6, -9, 6.5); c.st = lp(c.st, cl(-w * Math.max(6, c.v) / 11, -1, 1), .2);
			}
			c.a = a; c.v = Math.max(0, c.v + a * dt); c.psi += (w - k * c.v) * dt;
			if (c.me && !auto) c.psi *= Math.exp(-dt * .9); // yola yumuşak hizalama yardımı
			c.x -= Math.sin(c.psi) * c.v * dt * dir; c.s += Math.cos(c.psi) * c.v * dt * dir;
			const lim = H.w / 2 - (this.w.tk ? 1.05 : .4); c.dis = Math.abs(c.x) > lim - .05; if (Math.abs(c.x) > lim) { c.x = Math.sign(c.x) * lim; c.psi *= .3; if (c.me && !auto) c.v *= Math.exp(-dt * 1.4); }
			if (c.s > Y.L) { c.s -= Y.L; c.lap++; } else if (c.s < 0) c.s += Y.L;
			c.spin += c.v * dt / .325; c.roll = lp(c.roll, cl(-(c.me && this.o.canli ? this.kr * c.v : w) * c.v * .0052, -.07, .07), 1 - Math.exp(-dt * 6));
		}
		for (let i = 0; i < this.cars.length; i++) for (let j = i + 1; j < this.cars.length; j++) { // çarpışma
			const a = this.cars[i], b = this.cars[j], d = (b.s - a.s + Y.L * 1.5) % Y.L - Y.L / 2, x = b.x - a.x;
			if (Math.abs(d) < 4.6 && Math.abs(x) < 1.85) { if (a.hay > 0 || b.hay > 0) continue; if (this.o.canli) { const f = a.me ? b : b.me ? a : d > 0 ? a : b; f.x += (f === b ? 1 : -1) * (Math.sign(x) || 1) * .02; continue; }
				if ((a.me || b.me) && !this.carpma && Math.abs(a.v - b.v) + (a.ters !== b.ters ? 9 : 0) > 3) { this.carpma = 1; this.olay?.('carp'); } if (4.6 - Math.abs(d) < (1.85 - Math.abs(x)) * 2) { const f = d > 0 ? a : b, o = f === a ? b : a; if (a.ters !== b.ters) { a.v *= .5; b.v *= .5; if ((a.me || b.me) && !this.kurt) { this.kurt = .8; this.kime = a.me ? b : a; } } else { const v = f.v; f.v = Math.min(f.v, o.v * .92); o.v = Math.max(o.v, v * .9); } f.s -= (4.6 - Math.abs(d)) * (f.ters ? -1 : 1) * .5; } else { const p = (1.85 - Math.abs(x)) / 2 * (Math.sign(x) || 1); a.x -= p; b.x += p; } }
		}
	}

	yerlestir(dt) {
		this.kdt = dt; const Y = this.Y, p = new T.Vector3();
		for (const c of this.cars) {
			Y.at(c.s, c.x, p); c.c.position.copy(p); const u = c.c.userData;
			c.c.rotation.set(-Y.pitch * (c.ters ? -1 : 1), Y.yaw + (c.ters ? Math.PI : 0) + c.psi * 1.0 + (c.me ? -c.st * .035 + (c.kay || 0) : 0), 0);
			u.tilt.rotation.set(cl(-c.a * .0035, -.03, .03), 0, c.roll); u.u.brake.value = c.a < -2.2 ? 1 : 0;
			for (const w of u.wheels) { w.s.rotation.x = c.spin; if (w.f) w.w.rotation.y = -cl(c.st, -1, 1) * .34; }
		}
		const m = this.cars[0], b = this.cam, y = m.c.rotation.y - (m.kay || 0) * .72, k = this.o.cam || 'arka', dir = new T.Vector3(Math.sin(y), 0, Math.cos(y)), right = new T.Vector3(-dir.z, 0, dir.x), at = m.c.position;
		const kam = {arka: [-6.9, 2.15, 0, 9, .95], alcak: [-5.6, .95, 1.9, 6, .85], yan: [-4.4, 1.25, 4.1, 3.2, .7], on: [7.2, 1.05, 2.9, -2, .75], kus: [-15, 8.5, 0, 14, 0]}[k === 'ic' ? 'arka' : k];
		const tp = at.clone().addScaledVector(dir, kam[0] - m.v * (k === 'arka' ? .012 : 0)).addScaledVector(right, kam[2]); tp.y += kam[1]; if (this.hal === 'geri' && k === 'arka') { const g = cl(this.geri / 3.6, 0, 1), a = g * g * 2.2; tp.sub(at).applyAxisAngle(new T.Vector3(0, 1, 0), a).multiplyScalar(1 - .2 * g).add(at); tp.y -= g * .7; }
		const tl = at.clone().addScaledVector(dir, kam[3]); tl.y += kam[4]; if (k === 'arka' && this.o.canli) tl.addScaledVector(right, -(this.kr || 0) * 60); else if (k === 'arka') { const q = new T.Vector3(); Y.at(m.s + 16 + m.v * .35, m.x * .7, q); tl.lerp(q.setY(q.y + .9), .55); }
		if (this.ic) this.goz(m, dt); else {
		if (!this.cp) { this.cp = tp; this.cl = tl; } else { this.cp.lerp(tp, 1 - Math.exp(-dt * 11)); this.cl.lerp(tl, 1 - Math.exp(-dt * 9)); }
		b.position.copy(this.cp); b.up.set(Math.sin(c0(m.st) * .02), 1, 0); b.lookAt(this.cl);
		if ((m.dis || this.gucta || this.carpma) && m.v > 6 && !this.o.canli) { const e = (m.dis ? .05 : this.carpma ? .09 * this.carpma : .015); b.position.x += (Math.random() - .5) * e; b.position.y += (Math.random() - .5) * e; } const fv = 52 + cl(m.v, 0, 55) * .42 + (this.fg = lp(this.fg || 0, this.gucta * 9, 1 - Math.exp(-dt * 4))); if (Math.abs(fv - b.fov) > .05) { b.fov = fv; b.updateProjectionMatrix(); } }
		if (this.sel > 0 || this.selS) { this.sel -= dt; const y = this.sel > 0 && this.sel % .31 > .13, f = m.c.userData.far; this.selS = this.sel > 0; f.m.emissiveIntensity = f.taban * (y ? 3 : 1); if (this.far) { this.farG ??= this.far.intensity; this.far.intensity = this.farG * (y ? 2.6 : 1); } }
		if (this.far) { this.far.position.copy(at).addScaledVector(dir, 2.1); this.far.position.y += .75; this.far.target.position.copy(at).addScaledVector(dir, 26); this.far.target.position.y += .1; this.stop.position.copy(at).addScaledVector(dir, -3.1); this.stop.position.y += .7; }
		const v = dir.clone().multiplyScalar(m.v); for (const f of this.w.up) f(this.t, b.position, at, v);
	}

	ciz() { this.kivir(); const u = this.comp.uniforms; for (const y of this.sc.userData.yakin || []) y[0].visible = Math.hypot(y[1] - this.cam.position.x, y[2] - this.cam.position.z) < y[3]; u.hiz.value = this.mod === 'garaj' || this.ic ? 0 : cl((this.cars[0].v - 12) / 40, 0, 1) + (this.fg || 0) * .06; u.poz.value = this.poz ?? this.ex ?? 1.12; if (this.duz) this.ren.render(this.sc, this.cam); else this.comp.ciz(this.sc, this.cam); }
}
const c0 = x => x;
