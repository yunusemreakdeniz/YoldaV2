/** Küçük QR üretici: bayt kipi, M düzeyi, sürüm 1–6 (en çok 106 harf). Bağlantı adresi için yeter. */
const V = [[16, 10, 1], [28, 16, 1], [44, 26, 1], [64, 18, 2], [86, 24, 2], [108, 16, 4]]; // [veri, blok başına düzeltme, blok]
const E = new Uint8Array(512), L = new Uint8Array(256); for (let i = 0, x = 1; i < 255; i++) { E[i] = E[i + 255] = x; L[x] = i; x = x << 1 ^ (x > 127 ? 285 : 0); }
const carp = (a, b) => a && b ? E[L[a] + L[b]] : 0;
function duzelt(d, n) { let g = [1]; for (let i = 0; i < n; i++) { const q = Array(g.length + 1).fill(0); g.forEach((c, j) => { q[j] ^= c; q[j + 1] ^= carp(c, E[i]); }); g = q; } const r = [...d, ...Array(n).fill(0)]; for (let i = 0; i < d.length; i++) { const c = r[i]; if (c) for (let j = 0; j < g.length; j++) r[i + j] ^= carp(g[j], c); } return r.slice(d.length); }
const MASKE = [(r, c) => (r + c) % 2, r => r % 2, (r, c) => c % 3, (r, c) => (r + c) % 3, (r, c) => ((r >> 1) + (c / 3 | 0)) % 2, (r, c) => r * c % 2 + r * c % 3, (r, c) => (r * c % 2 + r * c % 3) % 2, (r, c) => ((r + c) % 2 + r * c % 3) % 2];
/** @return satır satır 0/1 */
export function qr(yazi, maske) {
	const b = [...new TextEncoder().encode(yazi)], v = V.findIndex(q => b.length <= q[0] - 2) + 1; if (!v) throw new Error('QR için uzun'); const [nd, ne, nb] = V[v - 1], N = 17 + v * 4;
	let bit = ''; const yaz = (x, n) => bit += x.toString(2).padStart(n, '0'); yaz(4, 4); yaz(b.length, 8); b.forEach(x => yaz(x, 8)); bit += '0'.repeat(Math.min(4, nd * 8 - bit.length)); bit += '0'.repeat((8 - bit.length % 8) % 8); const d = []; for (let i = 0; i < bit.length; i += 8) d.push(parseInt(bit.slice(i, i + 8), 2)); for (let i = 0; d.length < nd; i++) d.push(i % 2 ? 17 : 236);
	const k = nd / nb, B = Array.from({length: nb}, (_, i) => d.slice(i * k, i * k + k)), C = B.map(x => duzelt(x, ne)), kod = []; for (let i = 0; i < k; i++) B.forEach(x => kod.push(x[i])); for (let i = 0; i < ne; i++) C.forEach(x => kod.push(x[i]));
	const m = Array.from({length: N}, () => Array(N).fill(0)), s = Array.from({length: N}, () => Array(N).fill(0)), koy = (r, c, x) => { if (r >= 0 && c >= 0 && r < N && c < N) { m[r][c] = x ? 1 : 0; s[r][c] = 1; } };
	for (const [R, K] of [[3, 3], [3, N - 4], [N - 4, 3]]) for (let r = -4; r < 5; r++) for (let c = -4; c < 5; c++) { const q = Math.max(Math.abs(r), Math.abs(c)); koy(R + r, K + c, q !== 2 && q < 4); }
	if (v > 1) { const a = 10 + v * 4; for (let r = -2; r < 3; r++) for (let c = -2; c < 3; c++) koy(a + r, a + c, Math.max(Math.abs(r), Math.abs(c)) !== 1); }
	for (let i = 8; i < N - 8; i++) { koy(6, i, i % 2 === 0); koy(i, 6, i % 2 === 0); }
	const bic = mk => { let f = mk << 10; for (let i = 4; i >= 0; i--) if (f >> i + 10 & 1) f ^= 1335 << i; f = (mk << 10 | f) ^ 21522; for (let i = 0; i < 15; i++) { const x = f >> i & 1; i < 6 ? koy(i, 8, x) : i < 8 ? koy(i + 1, 8, x) : koy(N - 15 + i, 8, x); i < 8 ? koy(8, N - 1 - i, x) : i < 9 ? koy(8, 7, x) : koy(8, 14 - i, x); } koy(N - 8, 8, 1); };
	bic(0); let i = 0; const yer = []; for (let c = N - 1, y = -1; c > 0; c -= 2, y = -y) { if (c === 6) c--; for (let q = 0; q < N; q++) { const r = y < 0 ? N - 1 - q : q; for (const e of [c, c - 1]) if (!s[r][e]) yer.push([r, e, kod[i >> 3] >> 7 - (i & 7) & 1]), i++; } }
	const dene = mk => { bic(mk); for (const [r, c, x] of yer) m[r][c] = (x || 0) ^ (MASKE[mk](r, c) === 0 ? 1 : 0); let p = 0; for (let r = 0; r < N; r++) for (let c = 0, a = 0, z = 0; c < N; c++) { a = c && m[r][c] === m[r][c - 1] ? a + 1 : 1; z = c && m[c][r] === m[c - 1][r] ? z + 1 : 1; p += (a === 5 ? 3 : a > 5 ? 1 : 0) + (z === 5 ? 3 : z > 5 ? 1 : 0); if (r && c && m[r][c] === m[r - 1][c] && m[r][c] === m[r][c - 1] && m[r][c] === m[r - 1][c - 1]) p += 3; } return p; };
	if (maske == null) { let e = 1e9; for (let q = 0; q < 8; q++) { const p = dene(q); if (p < e) { e = p; maske = q; } } } dene(maske); return m;
}
export const qrSvg = t => { const m = qr(t), n = m.length; let p = ''; m.forEach((r, y) => r.forEach((x, c) => { if (x) p += `M${c + 3} ${y + 3}h1v1h-1z`; })); return `<svg viewBox="0 0 ${n + 6} ${n + 6}" shape-rendering="crispEdges"><path d="${p}"/></svg>`; };
