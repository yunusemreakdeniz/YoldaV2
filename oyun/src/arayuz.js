import {Oyun, RENK, ZOR, LIMIT} from './oyun.js';
import {HARITA, SAAT, HAVA} from './dunya.js';
import {ik} from './ikon.js';
import * as gor from './gorev.js';
import {Ses} from './ses.js';
import {qrSvg} from './qr.js';

const $ = (s, e = document) => e.querySelector(s), Q = Object.fromEntries(new URLSearchParams(location.search));
const oku = (k, v) => { try { return JSON.parse(localStorage.getItem('yo_' + k)) ?? v; } catch { return v; } }, yaz = (k, v) => { try { localStorage.setItem('yo_' + k, JSON.stringify(v)); } catch {} };
const sn = t => `${Math.floor(t / 60)}:${(t % 60).toFixed(1).padStart(4, '0')}`.replace('.', ',');
const GOK = {acik: 'Açık', bulut: 'Bulutlu', yagmur: 'Yağmur', sis: 'Sis', kar: 'Kar'};
const S = Object.assign({renk: 0, harita: 'sahil', hava: 'acik', saat: 'aksam', zor: 'orta', gaz: 1, ses: 1, mod: 'yaris', plaka: '34 YLD 210', cam: 'arka', tur: '5', yol: 'uzun', yer: 'tel', egim: 0}, oku('sec', {}));
for (const k of ['harita', 'hava', 'saat', 'zor', 'mod', 'plaka', 'tur', 'yol']) if (Q[k]) S[k] = Q[k];
if (Q.renk) S.renk = +Q.renk;
/** Kendi arabasının adı kullanıcının dosyasından gelir. */
const ad = (Q.ad || 'Arabam').replace(/[<>&"]/g, '').slice(0, 24);
/** Plaka Ayarlar'da da yazılabilir: iki yer aynı plakayı kullanır. */
const plkEs = () => { const p = window.Yolda?.plakaAl?.(); if (p && !Q.plaka) S.plaka = p; }; plkEs();
const TUR = {2: '2', 5: '5', 10: '10', kupa: 'Kupa', tkupa: 'Türkiye'}, YOL = {uzun: 'Uzun yol', tek: 'Tek yer'};
/** Uzun yol: sekiz kilometrede bir yer, gün ve hava değişir; hiç bitmez. */
const ETAP = [['orman', 'acik', 'gunduz'], ['sahil', 'acik', 'aksam'], ['yayla', 'bulut', 'gunduz'], ['kapadokya', 'acik', 'gunduz'], ['bogaz', 'acik', 'aksam'], ['tokyo', 'yagmur', 'gece'], ['kar', 'kar', 'gunduz'], ['orman', 'sis', 'gunduz'], ['kapadokya', 'acik', 'aksam'], ['yayla', 'sis', 'gunduz'], ['sahil', 'bulut', 'gunduz'], ['bogaz', 'acik', 'gece'], ['kar', 'acik', 'aksam'], ['orman', 'yagmur', 'aksam'], ['yayla', 'acik', 'aksam'], ['sahil', 'acik', 'gunduz'], ['tokyo', 'acik', 'gece'], ['kapadokya', 'acik', 'gece'], ['bogaz', 'yagmur', 'gunduz'], ['orman', 'acik', 'gece']], ETM = +(Q.etap || 8000);
const uzun = () => S.mod === 'surus' && S.yol === 'uzun', kupada = () => S.mod === 'yaris' && !!KUPALAR[S.tur];
/** Kupa: dört haritada dörder tur, puan toplanır. */
const KUPALAR = {kupa: [['orman', 'acik', 'gunduz'], ['sahil', 'acik', 'aksam'], ['kar', 'kar', 'gunduz'], ['tokyo', 'yagmur', 'gece']], tkupa: [['sahil', 'acik', 'gunduz'], ['yayla', 'bulut', 'gunduz'], ['kapadokya', 'acik', 'aksam'], ['bogaz', 'acik', 'gece']]}, PUAN = [10, 7, 5, 3, 2, 1], AD = ['Sen', 'Poyraz', 'Lodos', 'Karayel', 'Meltem', 'Bora'];
let yolda = null, kupa = null, kdurum = null;
const CANLI = ['orman', 'sahil', 'yayla', 'bogaz', 'kapadokya', 'tokyo'];
/** Ayar: araba giderken araç ekranında oynanmaz, yolcu kendi telefonunda oynar. İki ekran da aynı ayarı okur. */
const gid = () => !!oku('gid', 0) && A.hiz >= 8, aracta = () => ROL === 'yolcu' && S.yer === 'arac' && !gid(), kl = () => KUPALAR[S.tur] || KUPALAR.kupa;
const kaydet = () => { yaz('sec', S); window.Yolda?.plaka?.(S.plaka); };
/** İki telefonla yarış: ikinci telefon oyunu buradan açar (yerel ağ), arabasını kendi sürer. ag: süren yarış. */
let iki = 0, r2 = 4, ag = null, ws = null; const konuk = () => ROL === 'konuk';
const agDurum = () => { try { return JSON.parse(B?.ag?.('durum', '') || '{}'); } catch { return {}; } }, agYolla = o => { const s = JSON.stringify(o); if (konuk()) { if (ws?.readyState === 1) ws.send(s); } else B?.ag?.('gonder', s); };
const agBitir = () => { if (ag && !konuk()) agYolla({t: 'dur'}); ag = null; };

const ui = $('#ui'), B = window.Yolda; let g;
/** Rol: '' telefon, 'arac' araba ekranı, 'yolcu' araba bağlıyken telefon (kendi ekranında ya da kumanda). */
const ROL = Q.rol || ('k' in Q ? 'konuk' : ''), A = {hiz: -1, hava: 'acik', saat: 'gunduz', dz: 0};
// eski WebView'da (Chrome 99 öncesi) yok
CanvasRenderingContext2D.prototype.roundRect ||= function (x, y, w, h, r) { r = Math.min(+(r?.[0] ?? r) || 0, w / 2, h / 2); this.moveTo(x + r, y); this.arcTo(x + w, y, x + w, y + h, r); this.arcTo(x + w, y + h, x, y + h, r); this.arcTo(x, y + h, x, y, r); this.arcTo(x, y, x + w, y, r); this.closePath(); };
window.addEventListener('error', e => B?.hata?.(String(e.message).slice(0, 200))); window.addEventListener('unhandledrejection', e => B?.hata?.(String(e.reason?.message || e.reason).slice(0, 200)));
try { g = new Oyun($('#o')); } catch (e) { ui.className = 'yukle'; ui.innerHTML = '<div class="cam yk"><b>Oyun açılamadı</b><span>Bu ekran üç boyutlu görüntüyü desteklemiyor</span></div>'; B?.hata?.('webgl ' + e.message); throw e; }
g.base = window.VARLIK || '../varlik/';
let ekran = '', son = 0, dur = false, don = 0, ses = null;
const cam = (c, i, ek = '') => `<div class="cam ${c}" ${ek}>${i}</div>`;
/** Her ekranda aynı köşede: tek dokunuşla uygulamaya döner. */
const kpt = () => B ? dg('don', ik('kapat') + 'Yolda', 'Uygulamaya dön', 'data-a="kapat"') : '';
const dg = (c, i, ad, ek = '') => `<button class="cam dg ${c}" aria-label="${ad}" ${ek}>${i}</button>`;

// ---- ses
/** Araba giderken oyun arabayı izlerken ses çıkmaz: arabanın kendi sesi var. */
function sesAc() { if (S.ses && !ses && (window.AudioContext || window.webkitAudioContext)) try { ses = new Ses(); } catch (e) { B?.hata?.('ses ' + e.message); S.ses = 0; } }
const sesKapat = () => { ses?.kapat(); ses = null; }, bip = (f, s) => ses?.bip(f, s);

// ---- ekranlar
/** İkinci telefon için kod: kamerasıyla okutur, oyun tarayıcısında açılır. */
let ikiSaat = 0;
function ikiAc() {
	B.ag('ac', ''); B.ag('sahip', ''); ekran = 'iki'; ui.className = 'sec iki2'; let adr = null;
	const ciz = () => { if (ekran !== 'iki') { clearInterval(ikiSaat); return; } const d = agDurum(); if (d.bagli && !iki) { iki = 1; sec(); bil('İkinci telefon bağlandı', 'tamam'); clearInterval(ikiSaat); return; } if (d.adres === adr) return; adr = d.adres;
		ui.innerHTML = `<div class="ark" style="background-image:url(${resim(S.harita)})"></div><div class="ust"><div class="ad"><b>İki kişi yarış</b><span>Herkes kendi telefonunda</span></div><div class="bos"></div>${dg('oy', 'Vazgeç', 'Vazgeç', 'data-a="ikiKapat"')}${kpt()}</div><div class="ikg"><div class="kod">${adr ? qrSvg(adr) : ik('ikili')}</div><div class="cam adm"><ol><li>${adr ? 'İkinci telefon aynı Wi-Fi ağında ya da bu telefonun internet paylaşımında olsun' : 'Bu telefonun internet paylaşımını (mobil erişim noktası) aç ya da bir Wi-Fi ağına bağlan'}</li><li>${adr ? 'Kamerasıyla bu kodu okutsun. Uygulama kurmasına gerek yok' : 'Kod burada kendiliğinden çıkar'}</li><li>Bağlanınca haritayı seçip yarışı buradan başlat</li></ol><div class="bk"><i class="nb"></i>${adr ? 'İkinci telefon bekleniyor' : 'Ağ bekleniyor'}</div></div></div><div id="bil"></div>`; };
	clearInterval(ikiSaat); ikiSaat = setInterval(ciz, 1000); ciz();
}
function ikiKapat() { iki = 0; agBitir(); B?.ag?.('kapat', ''); clearInterval(ikiSaat); sec(); }
/** İkinci telefonun bekleme ekranı. */
function bekle(t) {
	ekran = 'bekle'; ag = null; const bagli = ws?.readyState === 1; ui.className = 'sec iki2'; ui.innerHTML = `<div class="ark" style="background-image:url(${resim(S.harita)})"></div><div class="ust"><div class="ad"><b>${t || (bagli ? 'Bağlandın' : 'Bağlanıyor…')}</b><span>${bagli ? 'Yarışı öbür telefon başlatır' : 'Öbür telefonda oyun açık kalsın'}</span></div><div class="bos"></div>${document.documentElement.requestFullscreen ? dg('oy', 'Tam ekran', 'Tam ekran', 'data-a="tam"') : ''}</div><div class="alt">${cam('renk', RENK.slice(0, 6).map((r, i) => `<button aria-label="${r[0]}" data-renk="${i}" class="${i === S.renk ? 'on' : ''}" style="--c:#${r[1].toString(16).padStart(6, '0')}"></button>`).join('') + `<span>${RENK[S.renk][0]}</span>`)}</div><div id="bil"></div>`;
}
function agBagla() {
	ws = new WebSocket(location.origin.replace('http', 'ws') + location.pathname.replace(/[^/]*$/, '') + 'ws'); ws.onopen = () => { agYolla({t: 'merhaba', r: S.renk, id: ag?.id}); if (ekran === 'bekle') bekle(); }; ws.onmessage = e => window.yolda.agGel(e.data);
	ws.onclose = () => { if (ekran === 'bekle') bekle(); else bil('Bağlantı koptu, yeniden deneniyor'); setTimeout(agBagla, 1200); };
}
function garaj() {
	if (konuk()) return bekle(); agBitir();
	if (ekran === 'canli') Object.assign(S, oku('sec', {})); plkEs(); yolda = null; ekran = 'garaj'; window.Yolda?.plaka?.(S.plaka); g.renk = S.renk; g.plakaYaz?.(S.plaka); g.garaj({kay: innerWidth > innerHeight ? .15 : 0, fov: innerWidth > innerHeight ? 25 : 50}); g.derle(); ui.className = 'garaj';
	gor.tazele(); if (RENK[S.renk]?.[2] > gor.yildiz()) S.renk = 0;
	ui.innerHTML = `<div class="ust"><div class="ad"><b>${g.benim ? ad : 'Corolla'}</b><span>${g.benim ? 'Kendi araban' : '1.8 Hybrid · E210'}</span></div><div class="bos"></div>${ROL === 'yolcu' ? cam('sira yer', `<button data-s="yer:tel" class="${S.yer === 'arac' ? '' : 'on'}">Telefonda</button><button data-s="yer:arac" class="${S.yer === 'arac' ? 'on' : ''}">Araç ekranında</button>`) : ''}${dg('oy', ik('yildiz') + `<b>${gor.yildiz()}</b> Görevler`, 'Görevler ve rekorlar', 'data-a="gorev"')}${dg('yuv', ik('ayar'), 'Ayarlar', 'data-a="ayar"')}${kpt()}</div>
	<div class="modlar">${[['yaris', 'bayrak', 'Yarış', 'Altı araba, kısa tur ya da kupa'], ['surus', 'yol', 'Sürüş', 'Bitmeyen yol, değişen hava']].map(m => dg('mod' + (S.mod === m[0] ? ' on' : ''), `<i>${ik(m[1])}</i><div><b>${m[2]}</b><span>${m[3]}</span></div>`, m[2], `data-mod="${m[0]}"`)).join('')}</div>
	<div class="alt">${g.benim ? '' : cam('renk', RENK.map((r, i) => r[2] > gor.yildiz() ? '' : `<button aria-label="${r[0]}" data-renk="${i}" class="${i === S.renk ? 'on' : ''}" style="--c:#${r[1].toString(16).padStart(6, '0')}"></button>`).join('') + `<span>${RENK[S.renk][0]}</span>`)}
	${g.benim ? '' : dg('plk', `<em></em><b>${S.plaka}</b>${ik('kalem')}`, 'Plakayı değiştir', 'data-a="plaka"')}<div class="bos"></div>${dg('ana', 'Harita seç' + ik('sag'), 'Harita seç', 'data-a="sec"')}</div>${oku('cevirdi', 0) ? '' : `<div id="cvr">${ik('cevir')}Parmağınla çevir</div>`}<div id="bil"></div>`;
}
function sec() {
	if (konuk()) return bekle(); ekran = 'sec'; const yarisi = S.mod === 'yaris', kp = kupada(); ui.className = 'sec' + (kp ? ' kp' : '');
	const s = (ad, o, k, ic) => cam('sira', `<u>${ad}</u>` + Object.entries(o).map(([a, b]) => `<button data-s="${k}:${a}" class="${S[k] === a ? 'on' : ''}">${ic ? ik(ic[a] || a) : ''}<span>${Array.isArray(b) ? b[0] : b}</span></button>`).join(''));
	ui.innerHTML = `<div class="ark" style="background-image:url(${resim(S.harita)})"></div><div class="ust"><div class="ad"><b>${yarisi ? 'Yarış' : 'Sürüş'}</b><span>${iki && yarisi ? 'İki telefonla' : 'Nerede, nasıl bir günde?'}</span></div><div class="bos"></div>${yarisi && B?.ag ? dg('oy' + (iki ? ' ac' : ''), ik('ikili') + (iki ? 'Bağlı' : 'İki kişi'), 'İki kişi yarış', 'data-a="ikiAc"') : ''}${dg('yuv', ik('araba'), 'Garaj', 'data-a="garaj"')}${kpt()}</div>
	<div class="har">${(kp ? kl().map(e => [e[0], HARITA[e[0]]]) : Object.entries(HARITA)).map(([k, h]) => `<button class="kart ${S.harita === k ? 'on' : ''}" data-s="harita:${k}" style="background-image:url(${resim(k)})"><div><b>${h.ad}</b><span>${kp ? kl().findIndex(e => e[0] === k) + 1 + '. yarış' : h.alt}</span></div></button>`).join('')}</div>
	<div class="sec2">${s('Hava', GOK, 'hava', {})}${yarisi ? s('Rakipler', ZOR, 'zor') : cam('hap lim', `<b>${LIMIT[S.harita]}</b><span>km/s sınır</span>`)}</div>
	<div class="alt">${s('Zaman', SAAT, 'saat', {})}${yarisi ? s('Tur', TUR, 'tur') : s('Yol', YOL, 'yol')}<div class="bos"></div>${dg('ana', ik('oyna') + (aracta() ? 'Araçta başlat' : 'Başla'), 'Başla', 'data-a="basla"')}</div><div id="bil"></div>`;
}
const resim = k => `${window.VARLIK || '../varlik/'}r_${k}.webp`;

const eniyi = () => { const l = Object.entries(oku('rekor', {})).filter(e => e[1] && HARITA[e[0]]).sort((a, b) => a[1] - b[1])[0]; return l ? [sn(l[1]), HARITA[l[0]].ad] : ['–', '']; };
function gorev() {
	ekran = 'gorev'; const p = gor.sayfa(ik, eniyi(), RENK); ui.className = 'sec gor';
	ui.innerHTML = `<div class="ark" style="background-image:url(${resim(S.harita)})"></div><div class="ust"><div class="ad"><b>Görevler</b><span>${p.ust}</span></div><div class="bos"></div>${dg('yuv', ik('araba'), 'Garaj', 'data-a="garaj"')}${kpt()}</div><div class="gkl">${p.ic}</div><div class="odul">${ik('yildiz')}${p.odul}</div><div id="bil"></div>`;
}
/** Ayarlar sayfanın içinde açılır. */
function ayar() {
	$('#dr')?.remove(); const p = document.createElement('div'), a = (ad, alt, l) => `<div class="ay"><div><b>${ad}</b>${alt ? `<span>${alt}</span>` : ''}</div><div class="sg">${l.map(([t, v, on]) => `<button data-t="${v}" class="${on ? 'on' : ''}">${t}</button>`).join('')}</div></div>`; p.id = 'dr'; const gd = !!oku('gid', 0);
	p.innerHTML = cam('sonuc ayr', `<div class="ayu"><h1>Ayarlar</h1>${dg('ana', 'Tamam', 'Tamam', 'data-a="kapa"')}</div>${ROL ? a('Araba giderken oyun', gd ? 'Araç ekranı arabayı izler, yolcu kendi telefonunda oynar' : 'Yolcu telefonuyla araç ekranında oynar', [['Araç ekranında', 'gid:0', !gd], ['Yalnız telefonda', 'gid:1', gd]]) : ''}${a('Ses', '', [['Kapalı', 'ses:0', !S.ses], ['Açık', 'ses:1', S.ses]])}${a('Gaz', S.gaz ? 'Araba kendi hızlanır, sen fren ve yön verirsin' : 'Gaza sen basarsın', [['Kendiliğinden', 'gaz:1', S.gaz], ['Pedalla', 'gaz:0', !S.gaz]])}${ROL === 'arac' ? '' : a('Yön', S.egim ? 'Telefonu direksiyon gibi çevir' : 'Ekrandaki topu sağa sola çek', [['Dokunarak', 'egim:0', !S.egim], ['Çevirerek', 'egim:1', S.egim]])}`); ui.append(p);
}
/** Plaka kendi tuş takımıyla yazılır: araç ekranında da telefonda da aynı, sistem klavyesi gerekmez. */
let py = '';
function plaka() {
	py = S.plaka; $('#dr')?.remove(); const p = document.createElement('div'); p.id = 'dr';
	p.innerHTML = cam('sonuc plp', `<div class="ayu">${dg('', 'Vazgeç', 'Vazgeç', 'data-a="kapa"')}<div class="plg"><em>TR</em><b id="py"></b></div>${dg('ana', 'Tamam', 'Tamam', 'data-a="plkal"')}</div>${['1234567890', 'QWERTYUIOP', 'ASDFGHJKL', 'ZXCVBNM'].map((r, i) => `<div class="tr">${[...r].map(c => `<button data-p="${c}">${c}</button>`).join('')}${i === 3 ? '<button data-p=" " class="bs">Boşluk</button><button data-p="<" class="sl" aria-label="Sil">Sil</button>' : ''}</div>`).join('')}`); ui.append(p); plkYaz();
}
const plkYaz = () => { const e = $('#py'); if (e) e.textContent = py || ' '; };
function hud(canli) {
	if (konuk() && !ag) return bekle(); const y = S.mod === 'yaris';
	ui.className = 'hud ' + (canli ? 'canli' : y ? 'y' : 's') + (g.ic ? ' ici' : '');
	const har = cam('har2', `<svg viewBox="0 0 100 100"><path d="${g.path}"/><g id="nok"></g></svg>`);
	if (canli) { ui.innerHTML = `<div class="ust">${cam('hap cn', `<i class="nb"></i><b>Canlı</b><span id="cy">arabanla birlikte gidiyor</span>`)}<div class="bos"></div>${dg('oy', ik('oyna') + 'Oyna', 'Oyna', 'data-a="garaj" id="oyna" hidden')}${cam('hap', ik(S.hava === 'acik' ? S.saat : S.hava) + `<b>${GOK[S.hava]}</b>`)}${kpt()}</div><div class="alt">${cam('hizb', `<b id="hz">0</b><span>km/s</span>`)}<div class="bos"></div></div>`; return; }
	ui.innerHTML = `<div class="ust">${y ? cam('yer', `<b id="yr">6</b><span>/6</span><div><u>Tur</u><b id="tr">1/${g.turSay}</b></div>${ag ? '<div><u>Öbür oyuncu</u><b id="rk">–</b></div>' : '<div><u>Süre</u><b id="sr">0:00,0</b></div>'}`) : cam('yer', `<b id="kt">×1</b><div class="gn"><u>Temiz sürüş</u><p class="cb"><i id="tz"></i></p></div><div><u>Puan</u><b id="pn">0</b></div><div><u>Yol</u><b id="km">0,0 km</b></div>`)}<div class="bos"></div>${har}<div class="dik">${dg('yuv', ik('dur'), 'Duraklat', 'data-a="dur"')}${dg('yuv', ik('foto'), 'Kamera', 'data-a="cam"')}</div>${kpt()}</div>
	<div id="orta"></div><div id="bil"></div>
	<div class="alt"><div class="cam yonl" id="dir"><i class="l">${ik('sol')}</i><i class="r">${ik('sag')}</i><em id="tpz"></em></div><div class="bos"></div>
	<div class="hizb2"><b id="hz">0</b><span>km/s</span>${y ? '' : `<u id="lm">${g.limit}</u>`}</div><div class="bos"></div>
	<div class="ped"><div class="kos">${dg('yuv', ik('selek'), 'Selektör', 'id="sl"')}${dg('yuv', ik('korna'), 'Korna', 'id="kn"')}</div>${y ? `<button class="cam pd gc" id="gc" aria-label="Güç"><svg viewBox="0 0 80 80"><circle cx="40" cy="40" r="36"/><circle id="gh" class="d" cx="40" cy="40" r="36" pathLength="100"/></svg>${ik('guc')}<span>Güç</span></button>` : ''}<button class="cam pd fr" id="fr" aria-label="Fren"><b></b><span>Fren</span></button>${S.gaz ? '' : `<button class="cam pd gz" id="gz" aria-label="Gaz"><b></b><span>Gaz</span></button>`}</div></div>`;
	bagla();
}
function bagla() {
	const d = $('#dir'), t = $('#tpz'); let id = null, x0 = 0;
	const c = e => { const r = d.getBoundingClientRect(), v = Math.max(-1, Math.min(1, (e.clientX - r.left - r.width / 2) / (r.width / 2 - 24))); g.in.steer = Math.sign(v) * Math.pow(Math.abs(v), 1.35); t.style.transform = `translateX(${v * (r.width / 2 - 30)}px)`; };
	d.onpointerdown = e => { id = e.pointerId; d.setPointerCapture(id); c(e); }; d.onpointermove = e => { if (e.pointerId === id) c(e); };
	d.onpointerup = d.onpointercancel = () => { id = null; g.in.steer = 0; t.style.transform = ''; };
	const b = (q, k) => { const e = $(q); if (!e) return; e.onpointerdown = v => { e.setPointerCapture(v.pointerId); g.in[k] = 1; e.classList.add('on'); }; e.onpointerup = e.onpointercancel = () => { g.in[k] = 0; e.classList.remove('on'); }; };
	kosBagla(korna, selek); b('#gc', 'guc'); b('#fr', 'fren'); b('#gz', 'gas'); g.in = {steer: 0, gas: S.gaz ? 1 : 0, fren: 0, guc: 0};
}
/** Korna basılı tutuldukça çalar, selektör her dokunuşta iki kez yakar. */
function korna(b) { if (b) { g.yolVer?.(45); sesAc(); } ses?.korna(b); }
const selek = () => { if (ekran === 'oyun' && !dur) g.selektor(); };
function kosBagla(k, s) { const a = $('#kn'), c = $('#sl'); if (!a) return; a.onpointerdown = e => { a.setPointerCapture(e.pointerId); a.classList.add('on'); navigator.vibrate?.(10); k(1); }; a.onpointerup = a.onpointercancel = () => { a.classList.remove('on'); k(0); }; c.onpointerdown = () => { c.classList.add('on'); setTimeout(() => c.classList.remove('on'), 600); navigator.vibrate?.(10); s(); }; }
let btm; const bil = (t, i) => { const e = $('#bil'); if (!e) return; e.innerHTML = cam('hap', (i ? ik(i) : '') + `<b>${t}</b>`); e.className = 'on'; clearTimeout(btm); btm = setTimeout(() => e.className = '', 1700); };

if (ROL === 'yolcu' && !oku('yerSec', 0)) S.yer = 'arac'; // araç bağlı: telefon kumandadır
if (ROL === 'arac') S.cam = 'ic'; // araçta görüş sürücü koltuğundan
const etapOf = y => y.canli ? [CANLI[y.i % CANLI.length], A.hava, A.saat] : ETAP[y.i];
/** Yer değişirken tünel gibi kısa bir karartma; hız, puan ve yol sürer. */
async function etap() {
	const y = yolda, e = etapOf(y); if (!e || y.gec) return; y.gec = 1; const p = document.createElement('div'); p.id = 'tunel'; p.innerHTML = `<div><span>${y.canli ? 'Sırada' : ((y.km + g.yolu) / 1000 | 0) + '. kilometre'}</span><b>${HARITA[e[0]].ad}</b><span>${GOK[e[1]]} · ${SAAT[e[2]]}</span></div>`; ui.append(p); requestAnimationFrame(() => p.classList.add('on'));
	await new Promise(r => setTimeout(r, 750)); const once = {puan: g.puan, temiz: g.temiz, kat: g.kat, sure: g.sure}, v = g.cars[0].v; y.km += g.yolu; g.yolu = 0; y.bas = 0;
	const D = {harita: e[0], hava: e[1], saat: e[2]}; try { await g.yukle(D); } catch { y.gec = 0; y.bas = 0; p.remove(); return; } if (yolda !== y || ekran === 'garaj') return;
	g.basla({...g.o, ...D, v, s: 60}); await g.derle(); if (yolda !== y || ekran === 'garaj') return; Object.assign(g, once); y.i = (y.i + 1) % ETAP.length; if (!y.canli && ETAP[y.i][0] === D.harita) y.i = (y.i + 1) % ETAP.length; y.gec = 0; y.on = 0; if (y.canli) { Object.assign(S, D); hud(1); ui.append(p); }
	const h = $('.har2 path'); if (h) h.setAttribute('d', g.path); const l = $('#lm'); if (l) l.textContent = g.limit; g.yerlestir(1 / 60); g.ciz(); son = performance.now(); bir = 0; if (Q.dene) console.log('etap', y.canli || '', y.km | 0, D.harita, D.hava, D.saat, 'hiz', Math.round(v * 3.6), Math.round(g.cars[0].v * 3.6), 'geo', g.ren.info.memory.geometries, 'doku', g.ren.info.memory.textures, 'js', performance.memory?.usedJSHeapSize >> 20, 'puan', g.puan | 0); p.classList.remove('on'); setTimeout(() => p.remove(), 800);
}
async function basla(o = {}) {
	if (konuk() && !ag) return bekle(); if (konuk() === false) agBitir(); if (iki && KUPALAR[S.tur]) S.tur = '5';
	if (aracta() && !o.canli) { B?.arac('basla', JSON.stringify({...S, iki, r2})); kumanda(); return; }
	if (iki && !konuk() && !o.canli && S.mod === 'yaris') { if (agDurum().bagli) { B.ag('sahip', ''); ag = {ev: 1, id: Date.now() % 1e7, t0: performance.now()}; agYolla({t: 'basla', id: ag.id, r: S.renk, c: {harita: S.harita, hava: S.hava, saat: S.saat, zor: S.zor, tur: S.tur}}); } else iki = 0; }
	yolda = null; if (kupada() && !o.canli) { if (!kupa || kupa.i >= 4) kupa = {i: 0, p: [0, 0, 0, 0, 0, 0]}; [S.harita, S.hava, S.saat] = kl()[kupa.i]; } else kupa = null;
	if (uzun() && !o.canli) { const k = ETAP.findIndex(e => e[0] === S.harita); yolda = {i: (k + 1) % ETAP.length, km: 0}; }
	if (o.canli) yolda = {canli: 1, i: CANLI.indexOf(S.harita) + 1, km: 0};
	ekran = 'yukle'; ui.className = 'yukle'; ui.innerHTML = `<div class="ark" style="background-image:url(${resim(S.harita)})"></div>${cam('yk', `<b>${HARITA[S.harita].ad}</b><span>${GOK[S.hava]} · ${SAAT[S.saat]}</span><p class="cb"><i></i></p>`)}`;
	await new Promise(r => setTimeout(r, 60)); try { await g.yukle(S); } catch (e) { B?.hata?.(e.message); garaj(); return; } if (ekran !== 'yukle') return;
	if (!o.canli) sesAc(); gs0 = null; try { g.renk = S.renk; g.basla({harita: S.harita, hava: S.hava, saat: S.saat, mod: S.mod, zor: S.zor, plaka: S.plaka, cam: S.cam, s: +(Q.s || 60), v: 0, tur: KUPALAR[S.tur] ? 4 : +S.tur, ag: ag && (ag.ev ? 'ev' : 'konuk'), renk2: r2, ...o}); if (ag) { g.bekle = ag.git ? 0 : 1; ag.kur = 1; } await g.derle(); if (ag && !ag.ev) agYolla({t: 'hazir', id: ag.id}); } catch (e) { B?.hata?.('dünya: ' + e.message); garaj(); bil('Bu yer açılamadı'); return; } if (ekran !== 'yukle') return; g.yerlestir(1 / 60); g.ciz(); son = performance.now(); bir = 0; dur = false; ekran = o.canli ? 'canli' : 'oyun';
	g.olay = (n, v) => { if (n === 'tur') kutla(gor.isle('tur', 1)); if (n === 'basla') { bip(990, .5); bil('Başla!'); } if (n === 'tur' && v) { const k = S.harita, r = oku('rekor', {}); if (!r[k] || v < r[k]) { r[k] = v; yaz('rekor', r); bil(`En iyi tur ${sn(v)}`, 'kupa'); } else bil(`Tur ${sn(v)}`, 'sure'); } if (n === 'kat') { bil(`Temiz sürüş ×${v}`, 'temiz'); bip(700); } if (n === 'carp') { navigator.vibrate?.(40); ses?.carp(); } if (n === 'karsi') ses?.gecis(g.cars[0].v + v.v, -.7); if (n === 'kurtar') { bil('Yola döndün'); ui.classList.remove('kur'); void ui.offsetWidth; ui.classList.add('kur'); } if (n === 'bitti') setTimeout(bitti, 1800, v); };
	g.gercek = o.canli ? A.hiz : null; g.havaAd = GOK[S.hava]; hud(!!o.canli); const b = window.yolda.bek; window.yolda.bek = null; if (b != null) window.yolda.komut('basla', b);
}
function bitti(v) {
	if (ekran !== 'oyun') return; ekran = 'bitti'; ui.className = 'bitti'; v = {...v, ys: v.sira}; const y = v.sira <= 3 ? 4 - v.sira : 0; let tablo = '', dv = 'Yeniden yarış';
	if (kupa) { v.dizi.forEach((c, i) => kupa.p[c] += PUAN[i]); kupa.i++; const l = kupa.p.map((p, i) => [p, i]).sort((a, b) => b[0] - a[0] || a[1] - b[1]); tablo = `<div class="tbl">${l.map(([p, i], n) => `<div class="${i ? '' : 'ben'}"><u>${n + 1}</u><b>${AD[i]}</b><span>${p}</span></div>`).join('')}</div>`; dv = kupa.i < 4 ? 'Sıradaki: ' + HARITA[kl()[kupa.i][0]].ad : 'Yeni kupa'; if (kupa.i >= 4) v = {...v, sira: 1 + l.findIndex(a => !a[1]), kupa: 1}; }
	kutla([...gor.isle('yaris', 1), ...(v.sira === 1 && !v.kupa ? gor.isle('kazan', 1) : []), ...(v.ys <= 3 ? gor.isle('ilk3', 1) : []), ...(v.kupa ? gor.isle('kupa', 1) : [])]); gor.sakla();
	const ob = ag ? `<p class="ob">${v.dizi.indexOf(0) < v.dizi.indexOf(1) ? 'Öbür oyuncuyu geçtin' : 'Öbür oyuncu önündeydi'}</p>` : '';
	window.yolda.sonuc = {sira: v.sira, dv}; ui.innerHTML = cam('sonuc', `<div class="yl">${[1, 2, 3].map(i => `<i class="${i <= y ? 'on' : ''}">${ik('yildiz')}</i>`).join('')}</div><h1>${v.sira}. oldun</h1>${ob}${tablo}<div class="uc"><div><u>Toplam</u><b>${sn(v.sure)}</b></div><div><u>En iyi tur</u><b>${sn(v.tur)}</b></div><div><u>Harita</u><b>${HARITA[S.harita].ad}</b></div></div>${konuk() ? '<p class="ob">Yeni yarışı öbür telefon başlatır</p>' : ''}<div class="iki"${konuk() ? ' hidden' : ''}>${dg('', ik('araba') + 'Garaj', 'Garaj', 'data-a="garaj"')}${dg('ana', (kupa && kupa.i < 4 ? ik('oyna') : ik('yine')) + dv, dv, 'data-a="basla"')}</div>`);
}
/** Araba gidiyor ve yolcu oynamıyor: oyun arabanın gerçek hızını, frenini ve dönüşlerini izler; araç ekranına dokunulmaz. */
function canliAc(sec) {
	const sn = oku('sec', {}); Object.assign(S, {harita: A.hava === 'kar' ? 'kar' : (sec || CANLI.includes(sn.harita)) && sn.harita ? sn.harita : 'orman', hava: A.hava, saat: A.saat, mod: 'surus'}); kupa = null; dur = false;
	basla({canli: 1, auto: 1, v: Math.max(0, A.hiz) / 3.6, hiz: Math.max(0, A.hiz) / 3.6});
}
/** Telefon kumanda olur: oyun arabanın ekranında, yönlendirme burada. */
const kin = {s: 0, f: 0, g: 1, u: 0, tut: null, sen: 0}; let kt = 0, ks = '';
function kumanda() {
	ekran = 'kumanda'; kdurum = null; kin.s = kin.f = kin.u = 0; kin.g = S.gaz ? 1 : 0; const y = S.mod === 'yaris'; ui.className = 'kumanda';
	ui.innerHTML = `<div class="ark" style="background-image:url(${resim(S.harita)})"></div><div class="ust">${cam('hap cn', `<i class="nb"></i><b>Araç ekranında</b><span id="kh">${HARITA[S.harita].ad}</span>`)}<div class="bos"></div>${cam('hap', `<b id="k1">–</b><span id="k2"></span>`)}${dg('oy', ik('oyna') + 'Oyna', 'Oyna', 'data-k="basla" id="yz" hidden')}${dg('yuv', ik('dur'), 'Duraklat', 'data-k="dur" id="kd"')}${dg('yuv', ik('foto'), 'Kamera', 'data-k="cam"')}${dg('yuv', ik('araba'), 'Garaj', 'data-k="garaj"')}${kpt()}</div>
	<div class="ort"><div class="dirk" id="dk"><div class="cam jk" id="jk"><i class="l">${ik('sol')}</i><i class="r">${ik('sag')}</i><em id="dg"></em></div><span id="dy">Sola sağa çek, aşağı çekince fren</span></div><div class="bos"></div><div class="kos">${dg('yuv', ik('selek'), 'Selektör', 'id="sl"')}${dg('yuv', ik('korna'), 'Korna', 'id="kn"')}</div><div class="pdl"><button class="cam pdk" id="pf" aria-label="Fren"><b></b><span>Fren</span></button>${S.gaz ? '' : `<button class="cam pdk gz" id="pg" aria-label="Gaz"><b></b><span>Gaz</span></button>`}</div>${y ? `<button class="cam gck" id="pu" aria-label="Güç"><svg viewBox="0 0 80 80"><circle cx="40" cy="40" r="36"/><circle id="gh" class="d" cx="40" cy="40" r="36" pathLength="100"/></svg>${ik('guc')}<span>Güç</span></button>` : ''}</div><div id="bil"></div>`;
	const b = (q, k) => { const e = $(q); if (!e) return; e.onpointerdown = v => { e.setPointerCapture(v.pointerId); kin[k] = 1; e.classList.add('on'); navigator.vibrate?.(12); }; e.onpointerup = e.onpointercancel = () => { kin[k] = 0; e.classList.remove('on'); }; }; b('#pf', 'f'); b('#pg', 'g'); b('#pu', 'u'); kosBagla(v => B?.arac('korna', String(v)), () => B?.arac('selek', ''));
	const d = $('#jk'), cek = e => { const r = d.getBoundingClientRect(), R = r.width / 2 - 34, x = e.clientX - r.left - r.width / 2, y = e.clientY - r.top - r.height / 2, l = Math.max(1, Math.hypot(x, y) / R), v = x / l / R; kin.y = y / l / R; kin.s = Math.sign(v) * Math.pow(Math.abs(v), 1.3); kin.f = kin.y > .6 ? 1 : 0; };
	kin.y = 0; d.onpointerdown = e => { d.setPointerCapture(e.pointerId); kin.tut = e.pointerId; navigator.vibrate?.(10); cek(e); }; d.onpointermove = e => { if (e.pointerId === kin.tut) cek(e); }; d.onpointerup = d.onpointercancel = () => { kin.tut = null; kin.y = kin.f = 0; if (!kin.sen) kin.s = 0; };
}
/** Telefonu direksiyon gibi çevirme (kumandada kendiliğinden; telefonda oynarken isteğe bağlı). */
window.addEventListener('devicemotion', e => {
	const k = ekran === 'kumanda', o = ekran === 'oyun' && S.egim, a = e.accelerationIncludingGravity; if (!(k || o) || !a || a.x == null) return; const {x, y} = a; if (Math.hypot(x, y) < 3) return; // telefon yatık duruyor
	const q = (screen.orientation?.angle ?? window.orientation ?? 90), t = (q === 90 ? Math.atan2(y, x) : q === 270 || q === -90 ? Math.atan2(-y, -x) : Math.atan2(-x, y)) * 57.3, m = Math.max(0, Math.abs(t) - 2) / 30, v = Math.sign(t) * Math.min(1, m);
	if (o) { g.in.steer = v; return; } if (!kin.sen) { kin.sen = 1; const w = $('#dy'); if (w) w.textContent = 'Çek ya da telefonu direksiyon gibi çevir'; } if (kin.tut == null) kin.s = kin.s * .6 + v * .4;
});
function kumGonder(t) {
	const n = $('#dg'); if (n) { const R = n.parentNode.clientWidth / 2 - 34; n.style.transform = `translate(${(Math.sign(kin.s) * Math.pow(Math.abs(kin.s), .77) * R).toFixed(1)}px,${((kin.y || 0) * R).toFixed(1)}px)`; } const m = [kin.s.toFixed(2), kin.f, kin.g, kin.u].join();
	if ((m !== ks && t - kt > 33) || t - kt > 220) { ks = m; kt = t; B?.gir(+kin.s.toFixed(2), kin.f, kin.g, kin.u); }
}
/** Uygulamanın çağırdıkları (araç ve telefon ekranları birbirini uygulama üzerinden duyar). */
window.yolda = {
	arac(hiz, hava, saat) {
		A.hiz = hiz; if (GOK[hava]) A.hava = hava; if (SAAT[saat]) A.saat = saat; if (ROL === 'yolcu' && ekran === 'kumanda' && gid()) { B?.arac('birak', ''); basla().then(() => bil('Araba gidiyor, oyun telefonda')); return; } if (ROL !== 'arac') return; A.dz = hiz < 3 ? A.dz + 1 : 0;
		const n = performance.now(); if (n - (this.at || 0) > 600 && ekran !== 'yukle') this.tik = (this.tik || 0) + 1; this.at = n;
		ui.classList.toggle('kilit', hiz >= 8 && ekran !== 'canli'); // araba giderken araç ekranına dokunarak oynanmaz
		if (hiz >= 8 && ekran && ekran !== 'canli' && ekran !== 'yukle' && !((ekran === 'oyun' || ekran === 'bitti') && this.yolcu())) { canliAc(); return; }
		g.gercek = ekran === 'canli' ? hiz : null; if (ekran === 'canli') { g.o.hiz = Math.max(0, hiz) / 3.6; const o = $('#oyna'); if (o) o.hidden = A.dz < 4; const c = $('#cy'); if (c) c.textContent = A.dz >= 4 ? 'araban duruyor' : 'arabanla birlikte gidiyor'; }
	},
	/** Gerçek arabanın hızı (km/sa) ve dönüşü (derece/sn, sağa artı): saniyede bir, konum geldikçe. */
	hareket(h, d) { if (ekran !== 'canli' || !g.o) return; A.hiz = h; g.gercek = h; g.o.hiz = Math.max(0, h) / 3.6; g.o.don = -d / 57.3; },
	/** Yolcunun telefonunda kumanda açık mı (açıkken durmadan haber verir). Dört sessiz saniye sayılır; harita yüklenirken donan ekran sayılmaz. */
	yolcu() { return !!this.yo && this.tik < 4 && !gid(); },
	gir(s, f, gz, u) { this.yo = performance.now(); this.tik = 0; if (ekran !== 'oyun') return; g.in = {steer: s, fren: f, gas: gz, guc: u}; this.son = this.yo; if (!ui.classList.contains('uzak')) ui.classList.add('uzak'); },
	/** Öbür telefondan gelen: araba konumları ya da haber. */
	agGel(m) {
		if (typeof m === 'string') try { m = JSON.parse(m); } catch { return; } if (!m) return;
		if (m.d) { if (!ag?.kur || !g.cars) return; if (ag.ev) g.uzakAl(1, m.d[0]); else m.d.forEach((d, i) => g.uzakAl(i + 1, d)); return; }
		if (m.r != null && RENK[m.r] && m.t !== 'git') r2 = m.r;
		if (konuk()) { if (m.t === 'basla' && HARITA[m.c?.harita]) { Object.assign(S, m.c, {mod: 'yaris'}); ag = {id: m.id}; dur = false; basla(); } else if (m.t === 'git' && ag) { ag.git = 1; g.bekle = 0; } else if (m.t === 'dur') bekle('Yarış bitti'); return; }
		if (m.t === 'hazir' && m.id === ag?.id) ag.hazir = 1; else if (m.t === 'merhaba' && ag && m.id === ag.id && g.cars?.[1]) g.cars[1].uzak = 1;
		else if (m.t === 'koptu') { const c = ag?.kur && g.cars?.[1]; if (c?.uzak) { c.uzak = 0; c.tx = c.x; c.vt = 34; bil('İkinci oyuncu ayrıldı'); } if (ag) ag.hazir = 1; if (ekran === 'sec' && iki) { iki = 0; sec(); bil('İkinci telefon ayrıldı'); } }
	},
	komut(k, v) {
		if (k === 'birak') { this.yo = 0; return; } if (k === 'korna' || k === 'selek') { if (ekran === 'oyun' && !dur) k === 'korna' ? korna(+v) : selek(); else korna(0); return; }
		this.yo = performance.now(); this.tik = 0; if (ekran === 'yukle') { if (k === 'basla') this.bek = v; return; } if (ekran === 'canli' && k !== 'basla') { if (k === 'cam') kamera(); return; }
		if (ekran === 'canli') Object.assign(S, oku('sec', {}), {cam: S.cam});
		if (k === 'basla') { if (v) { const p = JSON.parse(v); iki = p.iki ? 1 : 0; r2 = p.r2 ?? 4; delete p.iki; delete p.r2; Object.assign(S, p, {cam: S.cam}); kaydet(); } if (dur) { dur = false; } basla(); } else if (k === 'dur') durakla(); else if (k === 'cam') kamera(); else if (k === 'garaj') { dur = false; garaj(); }
	},
	durum() {
		const y = S.mod === 'yaris', o = {e: ekran, dur, mod: S.mod, harita: S.harita}; if (ekran === 'canli' && g.cars) Object.assign(o, {hz: A.hiz, a: String(Math.max(0, A.hiz)), b: 'km/s · arabanın hızı', dz: A.dz}); if (ekran === 'oyun' && g.cars) Object.assign(o, {hz: Math.round(g.cars[0].v * 3.6), a: y ? String(g.sira()) : (((yolda?.km || 0) + g.yolu) / 1000).toFixed(1).replace('.', ','), b: y ? `/6 · Tur ${Math.max(1, Math.min(g.turSay, g.cars[0].lap + 1))}/${g.turSay}` : 'km · ×' + g.kat, gu: g.guc, geri: g.hal === 'geri'}); if (ekran === 'bitti') o.s = this.sonuc; if (ekran === 'garaj' && g.me) o.yaw = +g.me.rotation.y.toFixed(3); return JSON.stringify(o);
	},
	durumYaz(d) {
		if (ekran !== 'kumanda' || !d) return; if (typeof d === 'string') d = JSON.parse(d); const once = kdurum?.e; kdurum = d; const w = (i, t) => { const x = $(i); if (x && x.textContent !== t) x.textContent = t; };
		if (d.e === 'yok') { garaj(); bil('Araç ekranındaki oyun kapandı'); return; }
		const yz = $('#yz'); if (yz) { yz.hidden = d.e !== 'canli'; $('#kd').hidden = !yz.hidden; }
		w('#k1', d.a || '–'); w('#k2', d.dur ? 'Durdu' : d.b || (d.e === 'yukle' ? 'Yükleniyor' : '')); const h = $('#gh'); if (h) h.style.strokeDashoffset = 100 - (d.gu || 0) * 100;
		if (d.e === 'bitti' && once !== 'bitti') { const p = document.createElement('div'); p.id = 'dr'; p.innerHTML = cam('sonuc', `<h1>${d.s?.sira || ''}. oldun</h1><div class="iki">${dg('', ik('araba') + 'Harita seç', 'Harita seç', 'data-k="garaj"')}${dg('ana', ik('oyna') + (d.s?.dv || 'Yeniden yarış'), 'Devam', 'data-k="basla"')}</div>`); ui.append(p); } else if (d.e !== 'bitti') { const p = $('#dr'); if (p && !d.dur) p.remove(); }
	},
	gizle(b) { if (b) { gor.sakla(); korna(0); if (ekran === 'oyun' && !dur) durakla(); ses?.a.suspend(); this.uyku = 1; } else { this.uyku = 0; if (ekran !== 'oyun' || !dur) ses?.a.resume(); } },
	geri() { if (ekran === 'oyun') { if (dur) garaj(); else durakla(); return true; } if (ekran === 'kumanda') { B?.arac('garaj', ''); garaj(); return true; } if ($('#dr')) { $('#dr').remove(); return true; } if (ekran === 'iki') { ikiKapat(); return true; } if (ekran === 'sec' || ekran === 'gorev' || ekran === 'bitti') { dur = false; garaj(); return true; } return false; }
};
function durakla() {
	if (ekran !== 'oyun') return; dur = !dur; let p = $('#dr'); if (!dur) { p?.remove(); return; }
	p = document.createElement('div'); p.id = 'dr'; p.innerHTML = cam('sonuc', `<h1>${ag ? 'Yarış sürüyor' : 'Durdu'}</h1><div class="uc"><button data-t="gaz" class="${S.gaz ? 'on' : ''}">Otomatik gaz</button>${ROL === 'arac' ? '' : `<button data-t="egim" class="${S.egim ? 'on' : ''}">Çevirerek sür</button>`}<button data-t="ses" class="${S.ses ? 'on' : ''}">Ses</button></div><div class="iki">${konuk() ? '' : dg('', ik('araba') + 'Garaj', 'Garaj', 'data-a="garaj"')}${konuk() || ag ? '' : dg('', ik('yine') + 'Baştan', 'Baştan', 'data-a="basla"')}${dg('ana', ik('oyna') + 'Devam', 'Devam', 'data-a="dur"')}</div>`); ui.append(p);
}
const icMi = () => ui.classList.toggle('ici', g.ic);
function kamera() { const l = ['ic', 'arka', 'alcak', 'kus']; S.cam = l[(l.indexOf(S.cam) + 1) % 4]; if (g.o && g.cars) { g.kamera(S.cam); icMi(); } kaydet(); }
ui.addEventListener('click', e => {
	const b = e.target.closest('button'); if (!b) return; if (ekran !== 'kumanda') sesAc(); const d = b.dataset;
	if (d.p) { py = d.p === '<' ? py.slice(0, -1) : plkSil(py + d.p); plkYaz(); return; }
	if (d.k) { B?.arac(d.k, ''); if (d.k === 'garaj') garaj(); return; }
	if (d.renk) { S.renk = +d.renk; kaydet(); garaj(); agYolla({t: 'renk', r: S.renk}); } else if (d.mod) { S.mod = d.mod; kaydet(); garaj(); }
	else if (d.s) { const [k, v] = d.s.split(':'); S[k] = v; if (k === 'harita') { if (kupada()) S.tur = '5'; S.hava = HARITA[v].hava; S.saat = HARITA[v].saat; } kaydet(); if (k === 'yer') { yaz('yerSec', 1); garaj(); return; } const l = $('.har')?.scrollLeft; sec(); $('.har').scrollLeft = l; if (k === 'tur') $('.har').scrollLeft = 0; }
	else if (d.t && d.t.includes(':')) { const [k, v] = d.t.split(':'); if (k === 'gid') yaz('gid', +v); else { S[k] = +v; kaydet(); if (k === 'ses' && !S.ses) sesKapat(); } ayar(); }
	else if (d.t) { S[d.t] = S[d.t] ? 0 : 1; kaydet(); b.classList.toggle('on'); if (d.t === 'egim') g.in.steer = 0; else if (d.t === 'ses') { if (!S.ses) sesKapat(); else sesAc(); } else { const du = dur; hud(); dur = false; if (du) durakla(); } }
	else if (d.a === 'cam') kamera(); else if (d.a === 'kapat') { if (ekran === 'kumanda') B?.arac('kapat', ''); B?.kapat(); }
	else ({sec, garaj, gorev, ikiAc: () => iki ? ikiKapat() : ikiAc(), ikiKapat, tam: () => document.documentElement.requestFullscreen?.().then(() => screen.orientation?.lock?.('landscape')).catch(() => 0), ayar, plaka, plkal: () => { S.plaka = plkSil(py).trim() || '34 YLD 210'; kaydet(); garaj(); }, kapa: () => $('#dr')?.remove(), basla: () => { if (kupa && dur) kupa = null; basla(); }, dur: durakla})[d.a]?.();
});
const plkSil = t => t.toLocaleUpperCase('tr').replace(/[^0-9A-ZÇĞİÖŞÜ ]/g, '').replace(/ +/g, ' ').slice(0, 11);
const tus = (e, v) => { const k = {ArrowLeft: 'l', a: 'l', ArrowRight: 'r', d: 'r', ArrowUp: 'g', w: 'g', ArrowDown: 'f', s: 'f', ' ': 'b', Shift: 'b'}[e.key]; if (!k || ekran !== 'oyun') return; e.preventDefault(); tus[k] = v; g.in.steer = (tus.r ? 1 : 0) - (tus.l ? 1 : 0); g.in.fren = tus.f ? 1 : 0; g.in.guc = tus.b ? 1 : 0; g.in.gas = S.gaz ? 1 : tus.g ? 1 : 0; };
addEventListener('keydown', e => { if (e.key === 'Escape') durakla(); else tus(e, 1); }); addEventListener('keyup', e => tus(e, 0));
document.addEventListener('visibilitychange', () => { if (document.hidden && ekran === 'oyun' && !dur) durakla(); });
let ren0 = innerWidth; addEventListener('resize', () => { if (ekran === 'garaj' && innerWidth !== ren0 && !$('#dr')) garaj(); ren0 = innerWidth; });

// ---- döngü: sabit adım, görüntü hızına göre ölçek
let bir = 0, gs = -1;
/** Biten görevler sırayla gösterilir. */
function kutla(l) { l.forEach(([t, y], i) => setTimeout(() => { bil(`${t} · ${y} yıldız`, 'yildiz'); bip(880, .3); }, 400 + i * 1900)); }
let gs0 = null;
function gorevIsle() {
	const n = performance.now(); if (!gs0) { gs0 = {t: n, y: g.yolu, g: g.gecti || 0}; return; } if (n - gs0.t < 500) return; const dy = g.yolu - gs0.y, dg0 = (g.gecti || 0) - gs0.g; gs0 = {t: n, y: g.yolu, g: Math.max(gs0.g, g.gecti || 0)}; if (g.gecti === 0) gs0.g = 0;
	if (ekran === 'canli') { gor.isle('canli', dy); return; } const o = g.o; kutla([...gor.isle('yol', dy, o), ...gor.isle('gecis', dg0), ...(S.mod === 'surus' ? [...gor.isle('temiz', g.temiz), ...gor.isle('puan', Math.floor(g.puan))] : [])]);
}
function guncelle() {
	if (!dur) gorevIsle();
	const m = g.cars[0], e = (i, v) => { const x = $(i); if (x && x.textContent !== v) x.textContent = v; };
	if (ekran !== 'canli' || A.hiz < 0) e('#hz', String(Math.round(m.v * 3.6)));
	const nk = $('#nok'); if (nk) nk.innerHTML = g.cars.filter(c => !c.ters).map(c => { const p = g.kx(c.c.position); return `<circle cx="${p[0].toFixed(1)}" cy="${p[1].toFixed(1)}" r="${c.me ? 5.4 : 3.4}" class="${c.me ? 'me' : ag && c === g.cars[1] ? 'ra' : ''}"/>`; }).reverse().join('');
	if (yolda && !yolda.gec) { if (g.yolu > ETM - 900 && !yolda.on) { yolda.on = 1; const e = etapOf(yolda); g.yukle({harita: e[0], hava: e[1], saat: e[2]}).catch(() => 0); } if (g.yolu > ETM) etap(); }
	if (ekran === 'canli') { if (A.hiz >= 0) e('#hz', String(A.hiz)); return; }
	if (S.mod === 'yaris') { e('#yr', String(g.sira())); e('#tr', `${Math.max(1, Math.min(g.turSay, m.lap + 1))}/${g.turSay}`); e('#sr', sn(g.sure)); if (ag) e('#rk', g.cars[1].uzak ? g.dizi().indexOf(1) + 1 + '.' : 'Ayrıldı'); $('#gh').style.strokeDashoffset = 100 - g.guc * 100; $('#gc').classList.toggle('var', g.guc > .25); }
	else { e('#kt', '×' + g.kat); const km = ((yolda?.km || 0) + g.yolu) / 1000; e('#km', km.toLocaleString('tr', {minimumFractionDigits: 1, maximumFractionDigits: 1}) + ' km');
		e('#pn', Math.round(g.puan).toLocaleString('tr')); $('#tz').style.width = (g.kat >= 5 ? 100 : g.temiz % 500 / 5) + '%'; $('#lm').classList.toggle('asti', m.v * 3.6 > g.limit * 1.1); }
	const o = $('#orta'); if (g.hal === 'geri' && g.bekle) { if (gs !== -2) { gs = -2; o.innerHTML = `<div class="cam hap"><b>${konuk() ? 'Öbür oyuncu bekleniyor' : 'İkinci oyuncu hazırlanıyor'}</b></div>`; } } else if (g.hal === 'geri') { const n = Math.ceil(g.geri - .6); if (n !== gs) { gs = n; o.innerHTML = n > 0 ? `<b>${n}</b>` : ''; if (n > 0) bip(520); } } else if (o.innerHTML) { o.innerHTML = ''; gs = -1; }
}
/** Garajda araba parmakla 360° döner; bırakınca kendi hızıyla yavaşlar, bir süre sonra yeniden hafifçe salınır. */
const CV = {y: -.62, v: 0, u: 0, k: 1, t: 0, bos: 9, id: null, bu: 0};
function cevir(dt) {
	if (!g.me) return;
	if (CV.id == null) { CV.bos += dt; CV.y += CV.v * dt; CV.v *= Math.exp(-dt * 2.6); if (Math.abs(CV.v) < .02) CV.v = 0; if (CV.bos > 5) { CV.k = Math.min(1, CV.k + dt / 3); CV.t += dt * .22 * CV.k; } } else CV.v *= Math.exp(-dt * 9); // parmak dururken hız birikmesin
	const y = CV.y + Math.sin(CV.t) * .5; g.me.rotation.y = y; if (g.ref) g.ref.rotation.y = y; g.kaldir?.(CV.u);
}
addEventListener('pointerdown', e => { if (ekran !== 'garaj' || CV.id != null || $('#dr') || e.target.closest?.('button,input,.cam')) return; CV.y += Math.sin(CV.t) * .5; CV.t = CV.k = CV.v = CV.bos = 0; CV.id = e.pointerId; CV.px = e.clientX; CV.py = e.clientY; CV.pt = e.timeStamp; });
addEventListener('pointermove', e => { if (e.pointerId !== CV.id) return; if (ekran !== 'garaj') { CV.id = null; return; } const d = (e.clientX - CV.px) * 5.2 / Math.max(420, Math.min(innerWidth, 900)), s = Math.max(.004, (e.timeStamp - CV.pt) / 1000); CV.y += d; CV.v = CV.v * .4 + Math.max(-7, Math.min(7, d / s)) * .6; CV.u = Math.max(-.6, Math.min(1, CV.u + (e.clientY - CV.py) / innerHeight * 1.6)); CV.px = e.clientX; CV.py = e.clientY; CV.pt = e.timeStamp; CV.bu += Math.abs(d); if (CV.bu > 1) $('#cvr')?.classList.add('git'); });
for (const n of ['pointerup', 'pointercancel']) addEventListener(n, e => { if (e.pointerId === CV.id) { CV.id = null; CV.bos = 0; if (CV.bu > 1) yaz('cevirdi', 1); } });
export function kare(dt) {
	if (g.derleniyor) return;
	if (g.mod === 'garaj') { cevir(dt); g.ciz(); return; }
	if (!g.cars || ekran === 'yukle') return;
	if (!dur || ag) { bir = Math.min(.1, bir + dt); while (bir >= 1 / 120) { g.step(1 / 120); bir -= 1 / 120; } g.yerlestir(dt); }
	g.ciz(); if (ekran === 'oyun' || ekran === 'canli') { guncelle(); const m = g.cars[0]; ses?.ayar({v: m.v, gaz: g.in.gas && g.hal === 'sur' ? 1 : 0, fren: g.in.fren, a: m.a || 0, kay: Math.abs(m.kay || 0), dis: m.dis, yaris: S.mod === 'yaris', ic: g.ic, yagmur: g.o.hava === 'yagmur', dur: (dur && !ag) || ekran === 'canli'}, dt); }
}
/** Görüntü kademeleri: [çözünürlük, parlama, gölge]. Telefon yetişemezse bir alt kademeye iner, bulduğu kademeyi sonraki açılışta hatırlar. */
const KADEME = [[1, 1, 1], [.86, 1, 1], [.72, 1, 1], [.72, 0, 1], [.6, 0, 1], [.6, 0, 0], [.48, 0, 0]];
let kd = Math.min(KADEME.length - 1, Math.max(0, +(Q.kd ?? oku('kademe', 0)) || 0)), taban = 0, dus = KADEME.map(() => 0), say = 0, top = -2, iyi = 0, takil = 0, sonComp = null, rapor = 0;
function kaliteKur() {
	sonComp = g.comp; if (g.sade) return; const [o, b, gl] = KADEME[kd], p = +(Math.min(2, devicePixelRatio || 1) * (g.mod === 'garaj' ? Math.max(.8, o) : o)).toFixed(2);
	g.comp.guc = b ? g.parlama[0] : 0;
	if (g.ren.shadowMap.enabled !== !!gl) { g.ren.shadowMap.enabled = !!gl; g.sc.traverse(x => { if (x.material) [].concat(x.material).forEach(m => m.needsUpdate = true); }); }
	if (Math.abs(p - g.ren.getPixelRatio()) > .02) { g.ren.setPixelRatio(p); g.boy(); }
}
function kaliteOlc(dt) {
	if (!g.comp) return; if (sonComp !== g.comp) { kaliteKur(); say = 0; top = -2; return; } // yeni yer: ilk iki saniye ölçülmez
	if (Q.kd || g.mod === 'garaj' || dur || g.sade || ekran === 'yukle') { say = 0; top = Math.min(0, top); return; }
	if (dt > .25 && ++takil < 4) return; if (dt <= .25) takil = 0; // tek tük takılma görüntüyü düşürmesin
	top += dt; if (top < 0) return; say++; if (top < 1.5) return;
	const f = say / top, hd = ekran === 'canli' ? 24 : 42; say = top = 0; window.FPS = f;
	if (++rapor === 12) B?.hata?.(`${Math.round(f)} kare/sn, görüntü kademesi ${kd} · ${g.kart.slice(0, 60)}`);
	if (f < hd && kd < KADEME.length - 1) { if (++dus[kd] > 1) taban = kd + 1; kd = Math.min(KADEME.length - 1, kd + (f < hd * .6 ? 2 : 1)); iyi = 0; yaz('kademe', kd); kaliteKur(); top = -.7; }
	else if (f > (ekran === 'canli' ? 28.5 : 56) && kd > taban) { if (++iyi >= 6) { kd--; iyi = 0; yaz('kademe', kd); kaliteKur(); top = -.7; } } else iyi = 0;
}
function dongu(t) {
	requestAnimationFrame(dongu); if (window.yolda.uyku) { son = t; return; } if (ekran === 'kumanda') { son = t; kumGonder(t); return; }
	if (t - son < (ekran === 'canli' || (ekran === 'garaj' && CV.id == null && Math.abs(CV.v) < .1) ? 30 : 13)) return; if (ekran === 'sec' || ekran === 'gorev' || ekran === 'iki' || ekran === 'bekle' || (ekran === 'bitti' && !ag)) { son = t; return; } // 30 / 60 kare: pil ve ısı
	if (window.yolda.son && ekran === 'oyun' && performance.now() - window.yolda.son > 700) { window.yolda.son = 0; g.in = {steer: 0, fren: 0, gas: S.gaz ? 1 : 0, guc: 0}; } // kumanda sustu
	if (ag?.kur && g.cars && t - (ag.gt || 0) > 48) { ag.gt = t; if (ag.ev) { if (g.bekle && (ag.hazir || t - ag.t0 > 45000)) { g.bekle = 0; agYolla({t: 'git'}); } agYolla({d: [0, 2, 3, 4, 5].map(i => g.uzakVer(i))}); } else agYolla({d: [g.uzakVer(0)]}); }
	const gercek = (t - son) / 1000, dt = Math.min(.05, gercek); son = t; if (Q.elle) return; kare(dt);
	kaliteOlc(gercek);
}
g.boy(); if (Q.kd) { window.G = g; g.gor = gor; }
if (Q.dene) { S.yol = 'uzun'; S.mod = 'surus'; Q.elle = 1; basla({auto: 1, v: 24, vt: 25}).then(async () => { for (let i = 0; i < 400 && (yolda?.km || 0) < ETM * 13; i++) { if (!yolda.gec) { for (let j = 0; j < 240; j++) g.step(1 / 60); g.yerlestir(1 / 60); g.ciz(); guncelle(); } await new Promise(r => setTimeout(r, 40)); } console.log('bitti', yolda.km | 0); document.title = 'ok'; }); }
else if (Q.ekran === 'kumanda') { kumanda(); if (Q.hiz) { kin.s = -.2; kumGonder(0); window.yolda.durumYaz({e: 'oyun', a: '3', b: '/6 · Tur 2/5', gu: .65}); } setTimeout(() => document.title = 'ok', 900); }
else if (Q.ekran === 'sec') { sec(); setTimeout(() => document.title = 'ok', 900); }
else if (Q.ekran === 'bitti') { basla({auto: 1, v: 20}).then(() => { for (let i = 0; i < 200; i++) { g.step(1 / 60); g.yerlestir(1 / 60); } g.ciz(); ekran = 'oyun'; bitti({sira: 1, dizi: [0, 3, 1, 5, 2, 4], sure: 168.4, tur: 81.7}); setTimeout(() => document.title = 'ok', 400); }); }
else if (Q.ekran === 'oyun' || Q.ekran === 'canli') { basla({auto: +(Q.auto ?? 1), v: +(Q.v || 30), vt: +(Q.vt || 38), canli: Q.ekran === 'canli'}).then(() => { if (Q.ekran === 'canli') A.hiz = +(Q.v || 20) * 3.6 | 0; const n = +(Q.t || 4) * 60; if (Q.guc) g.guc = +Q.guc; for (let i = 0; i < n; i++) { g.step(1 / 60); g.yerlestir(1 / 60); } if (Q.lap) g.cars.forEach(c => c.lap = +Q.lap - 1); if (Q.sure) g.sure = +Q.sure; if (Q.puan) { g.puan = +Q.puan; g.temiz = 1360; g.kat = 3; } g.yerlestir(1 / 60); g.ciz(); guncelle(); if (Q.bil) bil(...Q.bil.split('|')); setTimeout(() => { g.ciz(); document.title = 'ok'; }, 500); }); }
else { ui.className = 'yukle'; if (konuk()) { S.renk = 4; S.gaz = 1; S.cam = 'arka'; agBagla(); setInterval(() => agYolla({t: 'p'}), 3000); } g.arabaYukle().then(() => Q.benim ? g.benimYukle('benim/araba.bin', Q.boya).catch(e => B?.hata?.('kendi araban: ' + e.message)) : 0).then(() => { if (!ekran) garaj(); setTimeout(() => document.title = 'ok', 700); }).catch(e => { console.log(e.stack); ui.innerHTML = '<div class="cam yk"><b>Oyun açılamadı</b></div>'; B?.hata?.(e.message); }); }
requestAnimationFrame(t => { son = t; dongu(t); });
