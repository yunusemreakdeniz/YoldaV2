import {HARITA} from './dunya.js';
/** Günün üç görevi, uzun hedefler ve rekorlar. Hepsi yalnız bu telefonda durur. */
const oku = (k, v) => { try { return JSON.parse(localStorage.getItem('yo_' + k)) ?? v; } catch { return v; } }, yaz = (k, v) => { try { localStorage.setItem('yo_' + k, JSON.stringify(v)); } catch {} };
const km = m => (m / 1000).toLocaleString('tr', {maximumFractionDigits: m < 1e4 ? 1 : 0});
/** t: ne sayılır; h: hedef; f: yalnız bu yerde/havada/saatte; b: birim (km yazılır). temiz ve puan en iyisi, diğerleri toplam. */
const A = [{t: 'yol', h: 10000, ad: '10 km yol yap'}, {t: 'temiz', h: 3000, ad: 'Çarpmadan 3 km git'}, {t: 'puan', h: 1500, ad: 'Tek sürüşte 1.500 puan'}, {t: 'yol', h: 15000, ad: '15 km yol yap'}, {t: 'temiz', h: 5000, ad: 'Çarpmadan 5 km git'}];
const C = [{t: 'gecis', h: 20, ad: '20 araba geç'}, {t: 'kazan', h: 1, ad: 'Bir yarış kazan'}, {t: 'ilk3', h: 2, ad: 'İki yarışta ilk üçe gir'}, {t: 'tur', h: 6, ad: '6 tur tamamla'}, {t: 'gecis', h: 35, ad: '35 araba geç'}, {t: 'kupa', h: 1, ad: 'Bir kupayı bitir'}];
const D = [...Object.entries(HARITA).map(([k, h]) => ({t: 'yol', h: 4000, f: {harita: k}, ad: h.ad + ': 4 km'})), {t: 'yol', h: 4000, f: {hava: 'yagmur'}, ad: 'Yağmurda 4 km'}, {t: 'yol', h: 5000, f: {saat: 'gece'}, ad: 'Gece 5 km'}, {t: 'yol', h: 3000, f: {hava: 'sis'}, ad: 'Siste 3 km'}];
export const UZUN = [{t: 'yol', ad: 'Toplam yol', b: [25e3, 1e5, 25e4, 5e5, 1e6, 25e5]}, {t: 'gecis', ad: 'Geçilen araba', b: [50, 250, 1000, 3000]}, {t: 'kazan', ad: 'Kazanılan yarış', b: [1, 5, 20, 50]}];
const SAN = [[0, 'Çaylak'], [5, 'Şoför'], [15, 'Usta'], [35, 'Kaptan'], [70, 'Efsane']];
export const gunAdi = (d = new Date()) => `${d.getFullYear()}-${d.getMonth() + 1}-${d.getDate()}`;
let ist = null, gun = null, kirli = 0, son = 0;
export function gunSec(ad) { let h = 7; for (const c of ad) h = (h * 31 + c.charCodeAt(0)) >>> 0; const r = n => { h = (h * 1103515245 + 12345) >>> 0; return (h >>> 8) % n; }; return [A[r(A.length)], D[r(D.length)], C[r(C.length)]].map(m => ({...m, p: 0})); }
/** Öbür ekran (araç ya da telefon) da yazmış olabilir: ekran açılırken yeniden okunur. */
export function tazele() { if (kirli) sakla(); ist = Object.assign({yol: 0, canli: 0, temiz: 0, puan: 0, gecis: 0, yaris: 0, kazan: 0, kupa: 0, yildiz: 0, u: {}}, oku('ist', {})); gun = oku('gun', null); return bugun(); }
function bugun() { if (!ist) return tazele(); const g = gunAdi(); if (gun?.g !== g) { gun = {g, m: gunSec(g)}; kirli = 1; } return gun.m; }
export function sakla() { if (!kirli) return; yaz('ist', ist); yaz('gun', gun); kirli = 0; son = performance.now(); }
/** @return yeni bitenler: [yazı, kazanılan yıldız] */
export function isle(t, n, o = {}) {
	const b = [], enIyi = t === 'temiz' || t === 'puan', M = bugun(); if (!(n > 0)) return b; kirli = 1;
	if (t in ist) ist[t] = enIyi ? Math.max(ist[t], n) : ist[t] + n;
	for (const m of M) { if (m.t !== t || m.p >= m.h || (m.f && Object.keys(m.f).some(k => m.f[k] !== o[k]))) continue; m.p = Math.min(m.h, enIyi ? Math.max(m.p, n) : m.p + n); if (m.p >= m.h) { ist.yildiz++; b.push([m.ad, 1]); } }
	for (const u of UZUN) if (u.t === t) while ((ist.u[t] || 0) < u.b.length && ist[t] >= u.b[ist.u[t] || 0]) { const h = u.b[ist.u[t] || 0]; ist.u[t] = (ist.u[t] || 0) + 1; ist.yildiz += 2; b.push([`${u.ad}: ${t === 'yol' ? km(h) + ' km' : h}`, 2]); }
	if (b.length || performance.now() - son > 4000) sakla(); return b;
}
export const yildiz = () => { bugun(); return ist.yildiz; };
export const san = (y = yildiz()) => SAN.filter(s => s[0] <= y).pop()[1];
const cub = o => `<p class="cb"><i style="width:${Math.min(100, o * 100).toFixed(1)}%"></i></p>`, sayi = (t, v) => t === 'yol' || t === 'temiz' ? km(v) + ' km' : Math.floor(v).toLocaleString('tr');
export function sayfa(ik, rekor, boya) {
	const M = tazele(), y = ist.yildiz, sb = boya.find(r => r[2] > y);
	return {ust: `${y} yıldız · ${san(y)}`, odul: sb ? `${sb[2]} yıldızda yeni renk: ${sb[0]}` : 'Bütün renkler açıldı', ic: `
	<div class="cam gk"><h3>Bugün</h3>${M.map(m => { const ok = m.p >= m.h; return `<div class="gs${ok ? ' ok' : ''}">${ik(ok ? 'tamam' : 'yildiz')}<div><b>${m.ad}</b>${ok ? '<span>Tamam, 1 yıldız</span>' : cub(m.p / m.h) + `<span>${sayi(m.t, m.p)} / ${sayi(m.t, m.h)}</span>`}</div></div>`; }).join('')}</div>
	<div class="cam gk"><h3>Uzun hedefler</h3>${UZUN.map(u => { const i = ist.u[u.t] || 0, h = u.b[i], v = ist[u.t]; return `<div class="gs${h ? '' : ' ok'}">${ik(h ? 'kupa' : 'tamam')}<div><b>${u.ad}</b>${h ? cub(v / h) + `<span>${sayi(u.t, v)} / ${sayi(u.t, h)}</span>` : `<span>${sayi(u.t, v)}</span>`}</div></div>`; }).join('')}</div>
	<div class="cam gk rk"><h3>Rekorlar</h3><dl>${[[rekor[1] ? `En iyi tur <small>${rekor[1]}</small>` : 'En iyi tur', rekor[0]], ['En uzun temiz', ist.temiz ? km(ist.temiz) + ' km' : '–'], ['En yüksek puan', ist.puan ? Math.round(ist.puan).toLocaleString('tr') : '–'], ['Yarış', ist.yaris ? `${ist.kazan} birincilik / ${ist.yaris}` : '–'], ['Kupa', ist.kupa || '–'], ['Arabanla birlikte', ist.canli ? km(ist.canli) + ' km' : '–']].map(([a, b]) => `<dt>${a}</dt><dd>${b}</dd>`).join('')}</dl></div>`};
}
