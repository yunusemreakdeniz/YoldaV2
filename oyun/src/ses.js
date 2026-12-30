/**
 * Oyunun bütün sesleri dosyasız üretilir. Motor: dört silindirin ateşleme darbeleri egzoz borusundan ve susturucudan
 * geçirilip altı devirde, gazlı ve gazsız dalga olarak hazırlanır; sürerken devre göre aralarında geçilir.
 */
const SR = 32000, DEV = [950, 1600, 2500, 3500, 4700, 6200];
const rast = t => { let s = t >>> 0; return () => { s = s + 0x6D2B79F5 | 0; let x = Math.imul(s ^ s >>> 15, 1 | s); x = x + Math.imul(x ^ x >>> 7, 61 | x) ^ x; return ((x ^ x >>> 14) >>> 0) / 4294967296; }; };
/** İki kutuplu süzgeç katsayıları: 0 alçak, 1 bant (tepe kazancı 1), 2 yüksek geçiren. */
function suz(tur, f, q) { const w = 2 * Math.PI * Math.min(f, SR * .45) / SR, c = Math.cos(w), a = Math.sin(w) / 2 / q, n = 1 + a, b = tur === 1 ? [a, 0, -a] : tur ? [(1 + c) / 2, -1 - c, (1 + c) / 2] : [(1 - c) / 2, 1 - c, (1 - c) / 2]; return [b[0] / n, b[1] / n, b[2] / n, -2 * c / n, (1 - a) / n]; }
/** Dalga döngü olduğu için süzgeç iki tur döner: ikinci turda dikiş yeri kalmaz. */
function gec(x, k, y = new Float32Array(x.length)) { let a = 0, b = 0, c = 0, d = 0; for (let t = 0; t < 2; t++) for (let i = 0; i < x.length; i++) { const v = k[0] * x[i] + k[1] * a + k[2] * b - k[3] * c - k[4] * d; b = a; a = x[i]; d = c; c = y[i] = v; } return y; }
/** @param yuk 1 gazda, 0 gaz bırakılmış */
export function motor(dev, yuk) {
	const r = rast(dev * 2 + yuk), cev = SR * 120 / dev, n = Math.max(6, Math.round(1.7 * SR / cev)), N = Math.round(cev * n), x = new Float32Array(N), g = new Float32Array(N), SIL = [[0, 1, 0], [.25, .90, .0011], [.5, 1.05, .0005], [.75, .93, .0016]];
	for (let c = 0; c < n; c++) for (const [f, a, gk] of SIL) { // egzoz darbesi: hızlı yükselir, yavaş söner; her yanma biraz farklı
		const b = (c + f) * N / n + gk * SR + (r() - .5) * cev * .0035, guc = a * (.93 + .14 * r()) * (yuk ? 1 : .42), t1 = cev * (yuk ? .020 : .028), son = Math.round(t1 * 11);
		for (let i = 0; i < son; i++) { const t = i / t1, p = guc * (t * Math.exp(1 - t) - .30 * (t / 3.2) * Math.exp(1 - t / 3.2)), j = (Math.round(b) + i + N) % N; x[j] += p; g[j] += Math.max(0, p); }
	}
	// türbülans: gaz çıkarken hışırtı
	for (let i = 0; i < N; i++) x[i] += g[i] * (r() * 2 - 1) * (yuk ? .34 : .14);
	// boru: ucundan ters yansıyan dalga
	const L1 = Math.round(SR * 2 * 1.55 / 420), L2 = Math.round(SR * 2 * .62 / 420), y = new Float32Array(N); let s1 = 0, s2 = 0; for (let t = 0; t < 3; t++) for (let i = 0; i < N; i++) { s1 += (y[(i - L1 + N) % N] - s1) * .42; s2 += (y[(i - L2 + N) % N] - s2) * .55; y[i] = x[i] - .50 * s1 - .24 * s2; }
	const alc = gec(y, suz(0, (yuk ? 1500 : 800) + dev * .16, .72)), o = new Float32Array(N), ek = (q, k) => { for (let i = 0; i < N; i++) o[i] += q[i] * k; };
	ek(alc, 1); ek(gec(y, suz(1, 128, 1.6)), .55); ek(gec(y, suz(1, 255, 2.2)), .45); ek(gec(y, suz(1, 520, 2.6)), yuk ? .42 : .16); ek(gec(y, suz(1, 1150, 2)), yuk ? .30 : .08); ek(gec(y, suz(1, 2500, 1.4)), yuk ? .16 : .05);
	const h = gec(gec(o, suz(2, 38, .7)), suz(0, 6500, .7)); let e = 0; for (const v of h) e += v * v; e = .16 / Math.sqrt(e / N); for (let i = 0; i < N; i++) h[i] = Math.tanh(h[i] * e * 1.5) / 1.35; return h;
}
/** Kesintisiz dönen gürültü. */
function gurultu(sn, tur, c = 0) { const N = SR * sn, r = rast(77 + c), x = new Float32Array(N); let a = 0; for (let i = 0; i < N; i++) { const w = r() * 2 - 1; if (tur === 'dam') x[i] = r() < .0016 ? w * 3 : x[i - 1] * .55 || 0; else { a = a * .97 + w * .10; x[i] = tur === 'ak' ? w * .5 : a * 1.8; } } for (let i = 0; i < 1600; i++) { const k = i / 1600; x[i] = x[i] * k + x[N - 1600 + i] * (1 - k); } return x.subarray(0, N - 1600); }
let dalga = null;
export const hazirla = () => dalga ||= {m: DEV.map(d => [motor(d, 0), motor(d, 1)]), pem: gurultu(3, 'pem'), ak: gurultu(2, 'ak', 5), dam: gurultu(3, 'dam', 9)};
const VT = [13, 21, 29, 37, 45, 56]; // yarış vitesleri: devir sınırına gelinen hız (m/sn)

export class Ses {
	constructor(A) {
		const a = this.a = A || new (window.AudioContext || window.webkitAudioContext)(), D = hazirla(), G = (v, to) => { const q = a.createGain(); q.gain.value = v; q.connect(to); return q; }, F = (t, f, q, to) => { const s = a.createBiquadFilter(); s.type = t; s.frequency.value = f; s.Q.value = q; s.connect(to); return s; }, B = x => { const b = a.createBuffer(1, x.length, SR); b.getChannelData(0).set(x); return b; };
		const don = (b, to, k = 1) => { const s = a.createBufferSource(); s.buffer = b; s.loop = true; s.playbackRate.value = k; s.connect(to); s.start(0, Math.random() * b.duration); return s; };
		const sik = a.createDynamicsCompressor(); sik.threshold.value = -14; sik.ratio.value = 4; sik.connect(a.destination); this.v = G(.8, sik); this.pem = B(D.pem); this.ak = B(D.ak);
		this.kab = F('lowpass', 5200, .6, this.v); this.mg = G(0, this.kab); this.k = D.m.map((c, i) => c.map(x => { const g = G(0, this.mg); return {g, s: don(B(x), g), d: DEV[i]}; }));
		this.yol = G(0, this.v); this.yf = F('lowpass', 300, .5, this.yol); don(this.pem, this.yf); // lastik uğultusu
		this.ru = G(0, this.v); this.rf = F('bandpass', 900, .5, this.ru); don(this.ak, this.rf, .9); // rüzgâr
		this.ka = G(0, this.v); const kf = F('bandpass', 1050, 7, this.ka), kf2 = F('bandpass', 1640, 9, this.ka); don(this.ak, kf, .8); don(this.ak, kf2, .7); this.kf = kf; // lastik sesi
		this.cam = G(0, this.v); this.cf = F('lowpass', 2600, .4, this.cam); don(this.pem, this.cf, 1.6); don(B(D.dam), F('bandpass', 1500, .7, G(5.5, this.cam))); // tavana vuran yağmur
		this.eg = G(0, this.kab); this.e = [1, 2.02, 6.01].map((k, i) => { const o = a.createOscillator(); o.type = 'sine'; o.connect(G([.5, .3, .12][i], this.eg)); o.start(); return [o, k]; }); // elektrik motoru
		this.dev = 950; this.vit = 0; this.gec = 0; this.yuk = 0; this.sf = 0;
	}
	/** @param d {v m/sn, gaz 0-1, a ivme, kay, dis, yaris, ic, yagmur, dur, sil} */
	ayar(d, dt) {
		const a = this.a, t = a.currentTime, S = (p, v, k = .05) => p.setTargetAtTime(v, t, k); if (d.dur) { for (const g of [this.mg, this.yol, this.ru, this.ka, this.cam, this.eg]) S(g.gain, 0, .08); return; }
		let hd, yk, guc; this.gec = Math.max(0, this.gec - dt);
		if (d.yaris) { // altı vites: devir yükselir, vites atınca düşer
			const q = v => 6200 * d.v / VT[v]; if (!this.gec) { if (this.vit < 5 && q(this.vit) > 5950) { this.vit++; this.gec = .22; } else if (this.vit && q(this.vit) < 2700 && q(this.vit - 1) < 5200) { this.vit--; this.gec = .16; } }
			hd = Math.max(1150 + d.gaz * (d.v < 4 ? 1900 : 0), q(this.vit)); yk = this.gec > .06 ? .1 : d.gaz * (d.fren ? 0 : 1); guc = 1;
		} else { // hibrit: yavaşta elektrikle sessiz gider, hızlanınca motor yumuşakça girer
			const is = Math.max(0, d.a) * .16; hd = 1050 + d.v * 44 + Math.min(1, is) * 1500; yk = Math.min(1, .22 + is) * (d.fren || d.a < -.8 ? 0 : 1); guc = Math.min(1, Math.max(0, (d.v - 5) / 7) + Math.min(.8, is)) * (d.v < .5 ? .25 : 1) * .72;
		}
		this.dev += (hd - this.dev) * (1 - Math.exp(-dt * (this.gec ? 13 : d.yaris ? 16 : 4))); this.yuk += (yk - this.yuk) * (1 - Math.exp(-dt * 11)); const D = this.dev, y = this.yuk;
		for (let i = 0; i < 6; i++) { const al = i ? DEV[i - 1] : 0, u = i < 5 ? DEV[i + 1] : 1e9, w = D <= DEV[i] ? (i ? (D - al) / (DEV[i] - al) : 1) : i < 5 ? (u - D) / (u - DEV[i]) : 1, p = Math.sin(Math.max(0, w) * Math.PI / 2); [1 - y, y].forEach((q, j) => { const k = this.k[i][j]; S(k.g.gain, p * Math.sqrt(q), .03); if (p > 0) S(k.s.playbackRate, D / DEV[i], .03); }); }
		S(this.mg.gain, guc * (.42 + .40 * y + D / 6200 * .22) * (d.ic ? .85 : 1), .06); S(this.kab.frequency, d.ic ? 1500 + y * 700 : 5200, .1);
		const k = Math.min(1, d.v / 42); S(this.yol.gain, k * (d.ic ? .62 : .42) + (d.dis ? .5 * Math.min(1, d.v / 8) : 0)); S(this.yf.frequency, d.dis ? 190 : 170 + d.v * 13); S(this.ru.gain, k * k * (d.ic ? .16 : .26)); S(this.rf.frequency, 500 + d.v * 24);
		const ka = Math.min(1, Math.max(0, (d.kay - .05) * 5)) * Math.min(1, d.v / 9); S(this.ka.gain, ka * .9, .04); S(this.kf.frequency, 960 + ka * 170 + Math.sin(t * 23) * 26, .02);
		S(this.cam.gain, d.yagmur ? (d.ic ? .13 : .085) : 0, .3); S(this.eg.gain, d.yaris ? 0 : Math.min(1, d.v / 3) * Math.max(0, 1 - d.v / 19) * (.009 + .011 * Math.min(1, Math.abs(d.a) * .4)), .08); for (const [o, q] of this.e) S(o.frequency, (90 + d.v * 58) * q, .04);
		if (d.yagmur && d.ic) { const u = Math.floor(t / .65); if (u !== this.sf) { this.sf = u; this.hisir(.055, 900, 420, .34); } } // silecek
	}
	/** Kısa hışırtı: silecek, yanından geçen araba. */
	hisir(g, f0, f1, sn, pan = 0) { const a = this.a, t = a.currentTime, s = a.createBufferSource(), f = a.createBiquadFilter(), q = a.createGain(); s.buffer = this.ak; s.loop = true; f.type = 'bandpass'; f.Q.value = .8; f.frequency.setValueAtTime(f0, t); f.frequency.exponentialRampToValueAtTime(f1, t + sn); q.gain.setValueAtTime(.0001, t); q.gain.exponentialRampToValueAtTime(g, t + sn * .35); q.gain.exponentialRampToValueAtTime(.0001, t + sn); let u = q; if (pan && a.createStereoPanner) { u = a.createStereoPanner(); u.pan.value = pan; q.connect(u); } s.connect(f).connect(q); u.connect(this.v); s.start(t, Math.random()); s.stop(t + sn + .05); }
	gecis(hiz, pan) { this.hisir(Math.min(.5, .12 + hiz * .008), 900 + hiz * 14, 260, .62, pan); }
	carp(g = 1) { const a = this.a, t = a.currentTime, o = a.createOscillator(), q = a.createGain(); o.frequency.setValueAtTime(150, t); o.frequency.exponentialRampToValueAtTime(38, t + .22); q.gain.setValueAtTime(.8 * g, t); q.gain.exponentialRampToValueAtTime(.001, t + .3); o.connect(q).connect(this.v); o.start(t); o.stop(t + .32); this.hisir(.5 * g, 1700, 320, .22); }
	bip(f, s = .16) { const a = this.a, t = a.currentTime, o = a.createOscillator(), q = a.createGain(); o.frequency.value = f; q.gain.setValueAtTime(.14, t); q.gain.exponentialRampToValueAtTime(.001, t + s); o.connect(q).connect(this.v); o.start(t); o.stop(t + s); }
	korna(b) {
		const a = this.a, t = a.currentTime; if (!b) { if (this.kv) { this.kv.q.gain.setTargetAtTime(0, t, .025); this.kv.o.forEach(o => o.stop(t + .2)); this.kv = null; } return; } if (this.kv) return;
		const q = a.createGain(), f = a.createBiquadFilter(), f2 = a.createBiquadFilter(); f.type = 'lowpass'; f.frequency.value = 2700; f2.type = 'peaking'; f2.frequency.value = 1250; f2.gain.value = 9; f2.Q.value = 1.1; q.gain.value = 0; q.gain.setTargetAtTime(.13, t, .010); f.connect(f2).connect(q).connect(this.v);
		this.kv = {q, o: [[410, 'sawtooth'], [507, 'sawtooth'], [412.5, 'square']].map(([h, w]) => { const o = a.createOscillator(); o.type = w; o.frequency.value = h; o.connect(f); o.start(); return o; })};
	}
	kapat() { try { this.a.close(); } catch {} }
}
