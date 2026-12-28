package me.aap.fermata.ui.view;

import java.util.function.BooleanSupplier;

/**
 * Canlı sahnenin resmi (tasarım onayı 26 Ara): gökyüzü, bulut, güneş ya da ay, sisli dağlar, ufukta şehir ışıkları ve göğü
 * yansıtan ıslak yol. Yalnız sayı hesaplar (Android'e bağlı değil): arka planda bir kez çizilir, renk değişince yenilenir.
 * Akan ışık izleri {@link YoldaWorld} tarafından her karede üstüne çizilir; ikisi de aynı {@link Cam} ile yerleşir.
 */
final class YoldaWorldArt {
	/** Işık izleri: ilk yarısı bizim yönümüz (kırmızı), ikincisi karşıdan gelen (sıcak beyaz). */
	static final int TRAILS = 14;
	private static final float H = .545f;
	private static final int N = 256, RIDGES = 4;
	private static final float[] NOISE = new float[N * N];
	private static final int[] TONE = new int[2048];
	private static final float TONE_MAX = 4f;

	static {
		for (int y = 0; y < N; y++) for (int x = 0; x < N; x++) NOISE[y * N + x] = hash(x, y);
		for (int i = 0; i < TONE.length; i++) {
			float c = i * TONE_MAX / (TONE.length - 1);
			c = c / (1 + c * .42f);
			TONE[i] = Math.min(255 * 256, Math.round(255 * 256 * (float) Math.pow(c, .92)));
		}
	}

	private YoldaWorldArt() {
	}

	/** Sahnenin görünüme yerleşimi: ufuk çizgisi, birim uzunluk ve yolun kaybolduğu nokta (px). */
	static final class Cam {
		final float w, h, r, hy, vx;

		Cam(float w, float h) {
			this.w = w;
			this.h = h;
			r = Math.min(h, w * 1.3f); // dikey ekranda sahne genişliğe göre: güneş ekranı kaplamasın
			hy = h * (1 - H);
			vx = w * .5f + ((w > h) ? .05f * r : 0);
		}

		/** Güneşin (gece ayın) yeri ve yarıçapı. */
		float sunX(boolean moon) {
			return vx + (moon ? .085f : .015f) * r;
		}

		float sunY(boolean moon) {
			return hy - (moon ? .155f : .035f) * r;
		}

		float sunR(boolean moon) {
			return (moon ? .036f : .085f) * r;
		}

		/** {@code z} uzaklığında, yolun ortasından {@code lane} kadar yandaki noktanın yatay yeri. */
		float x(float lane, float z) {
			return vx + (bend(z) * .25f + lane / z) * r;
		}
	}

	/** Gökyüzünün renkleri: tepe, orta, ufuk, ışık, dağ (0–1); ay / kuzey ışığı ve havanın kapalılığı. */
	static final class Look {
		final float[] top, mid, low, light, dark;
		final boolean moon, aurora;
		final float cloud;

		Look(int color, boolean night, float cloud) {
			float[] hsv = hsv(color);
			float h = hsv[0], s = hsv[1];
			boolean warm = (h < 62) || (h > 320);
			float vivid = Math.min(.84f, s * 1.55f);
			float dim = night ? .62f : 1f;
			moon = night;
			aurora = night && !warm && (s > .25f) && (cloud < .5f);
			this.cloud = cloud;
			float v = (warm ? 1f : .86f) * dim;
			low = rgb(h, vivid * (warm ? 1f : .98f), v);
			mid = rgb(warm ? (h - 20) : (h + 8), Math.min(.82f, s * 1.3f), (warm ? .42f : .32f) * (night ? .72f : 1f));
			top = rgb(warm ? (h - 30) : (h + 4), Math.min(.8f, s * 1.1f), night ? .040f : .056f);
			light = night ? rgb(h, Math.min(.25f, s * .4f), 1f) : rgb(warm ? (h + 14) : h, Math.min(.50f, s * .75f), 1f);
			dark = rgb(h, Math.min(.7f, s), night ? .030f : .046f);
			if (cloud > 0) for (float[] c : new float[][]{low, mid, light}) { // kapalı hava: renk söner
				float g = c[0] * .3f + c[1] * .59f + c[2] * .11f;
				for (int i = 0; i < 3; i++) c[i] = (c[i] + (g * (.92f + .06f * i) - c[i]) * .42f * cloud) * (1 - .22f * cloud);
			}
		}
	}

	// ---- hesaplar ----

	/** Kapak ya da tema renklerinden sahnenin rengi: en canlısı. */
	static int vivid(int... colors) {
		int best = colors[0];
		float top = -1;
		for (int c : colors) {
			float[] h = hsv(c);
			float k = h[1] * Math.min(1f, h[2] * 2.2f);
			if (k > top + .08f) {
				top = k;
				best = c;
			}
		}
		return best | 0xFF000000;
	}

	static float[] hsv(int c) {
		float r = ((c >> 16) & 255) / 255f, g = ((c >> 8) & 255) / 255f, b = (c & 255) / 255f;
		float max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b)), d = max - min, h = 0;
		if (d > 0) {
			if (max == r) h = 60 * ((g - b) / d);
			else if (max == g) h = 60 * ((b - r) / d + 2);
			else h = 60 * ((r - g) / d + 4);
		}
		return new float[]{(h + 360) % 360, (max == 0) ? 0 : d / max, max};
	}

	private static float[] rgb(float h, float s, float v) {
		h = ((h % 360) + 360) % 360 / 60f;
		float c = v * s, x = c * (1 - Math.abs(h % 2 - 1)), m = v - c;
		float[] o = (h < 1) ? new float[]{c, x, 0} : (h < 2) ? new float[]{x, c, 0} : (h < 3) ? new float[]{0, c, x}
				: (h < 4) ? new float[]{0, x, c} : (h < 5) ? new float[]{x, 0, c} : new float[]{c, 0, x};
		for (int i = 0; i < 3; i++) o[i] += m;
		return o;
	}

	private static float hash(float x, float y) {
		double a = x * 123.34, b = y * 456.21;
		a -= Math.floor(a);
		b -= Math.floor(b);
		double q = a * (a + 45.32) + b * (b + 45.32);
		a += q;
		b += q;
		double r = a * b;
		return (float) (r - Math.floor(r));
	}

	static float h1(int x, int y) {
		return NOISE[((y & (N - 1)) * N) + (x & (N - 1))];
	}

	private static float noise(float x, float y) {
		int ix = (int) x, iy = (int) y;
		if (x < ix) ix--;
		if (y < iy) iy--;
		float fx = x - ix, fy = y - iy;
		fx = fx * fx * (3 - 2 * fx);
		fy = fy * fy * (3 - 2 * fy);
		float a = h1(ix, iy), b = h1(ix + 1, iy), c = h1(ix, iy + 1), d = h1(ix + 1, iy + 1);
		a += (b - a) * fx;
		c += (d - c) * fx;
		return a + (c - a) * fy;
	}

	private static float fbm(float x, float y, int n) {
		float a = .5f, s = 0;
		for (int i = 0; i < n; i++) {
			s += a * noise(x, y);
			x = x * 2.03f + 17.3f;
			y = y * 2.03f + 9.1f;
			a *= .5f;
		}
		return s;
	}

	private static float ridge(float x, float s, float o) {
		float a = .5f, v = 0;
		x = x * s + o;
		for (int i = 0; i < 6; i++) {
			v += a * (1 - Math.abs(2 * noise(x, o) - 1));
			x *= 2.1f;
			a *= .48f;
		}
		return v;
	}

	static float smooth(float a, float b, float v) {
		v = (v - a) / (b - a);
		v = (v < 0) ? 0 : (v > 1) ? 1 : v;
		return v * v * (3 - 2 * v);
	}

	/** e^-v, tablo gibi hızlı ve yeterince doğru. */
	private static float fade(float v) {
		if (v <= 0) return 1;
		if (v > 9) return 0;
		v = 1 + v / 32f;
		v *= v;
		v *= v;
		v *= v;
		v *= v;
		v *= v;
		return 1 / v;
	}

	/** Yolun kıvrımı. */
	static float bend(float z) {
		return .34f * (float) (Math.sin(z * .115f) * (1 - Math.exp(-z * .10f)));
	}

	/** İzin yerden yüksekliği, şeridi ve kendine özgü sayısı. */
	static float trailRise(int i) {
		return .006f + .028f * h1(i, 37);
	}

	static float trailLane(int i) {
		return ((i < TRAILS / 2) ? 1 : -1) * (.060f + .105f * h1(i, 91));
	}

	static int trailColor(int i) {
		float r = h1(i, 37);
		float[] a = (i < TRAILS / 2) ? new float[]{1f, .07f + .23f * r, .04f + .01f * r}
				: new float[]{1f - .15f * r, .80f + .12f * r, .50f + .5f * r};
		return 0xFF000000 | (Math.round(255 * a[0]) << 16) | (Math.round(255 * a[1]) << 8) | Math.round(255 * a[2]);
	}

	private static void mix(float[] c, float[] to, float k, float gain) {
		for (int i = 0; i < 3; i++) c[i] += (to[i] * gain - c[i]) * k;
	}

	private static void add(float[] c, float[] v, float k) {
		for (int i = 0; i < 3; i++) c[i] += v[i] * k;
	}

	// ---- resim ----

	/** Perdenin güçleri (hafif → daha koyu): kalan renk; üstte, ufukta ve altta örtme. */
	private static final float[][] VEIL = {{.88f, .34f, .26f, .40f}, {.74f, .62f, .50f, .66f}, {.68f, .73f, .64f, .76f}, {.62f, .82f, .75f, .85f}};

	/**
	 * Manzaranın önündeki saydam perde (kullanıcı onayı 28 Ara): sahnenin kendi renginde koyu bir katman, renkler biraz
	 * söner; ufuk ve ışıklar yazılarla yarışmaz. Resme bir kez işlenir, her karede ek iş yok; camlar da perdeli resmi görür.
	 */
	static void veil(int[] px, int w, int h, Look l, int kind) {
		if (kind <= 0) return;
		int n4 = Math.min(kind, VEIL.length) - 1;
		float keep = VEIL[n4][0], a0 = VEIL[n4][1], a1 = VEIL[n4][2], a2 = VEIL[n4][3];
		for (int y = 0; y < h; y++) {
			float t = y / Math.max(1f, h - 1f), a, k; // k: üstte koyu gök, ortada ufkun tonu, altta koyu zemin
			if (t < .52f) {
				float q = t / .52f;
				a = a0 + (a1 - a0) * q;
				k = .28f + (.70f - .28f) * q;
			} else {
				float q = (t - .52f) / .48f;
				a = a1 + (a2 - a1) * q;
				k = .70f + (.19f - .70f) * q;
			}
			float vr = 255 * l.mid[0] * k * a, vg = 255 * l.mid[1] * k * a, vb = 255 * l.mid[2] * k * a, b = 1 - a;
			for (int x = 0, i = y * w; x < w; x++, i++) {
				int c = px[i];
				float r = (c >> 16) & 255, g = (c >> 8) & 255, u = c & 255, m = (r * .3f + g * .59f + u * .11f) * (1 - keep), n = .25f + .5f * h1(x, y); // titreme: geçişte bant olmasın
				px[i] = 0xFF000000 | ((int) ((r * keep + m) * b + vr + n) << 16) | ((int) ((g * keep + m) * b + vg + n) << 8) | (int) ((u * keep + m) * b + vb + n);
			}
		}
	}

	/** {@code out}: satır satır ARGB. {@code stop} true dönerse yarıda bırakılır (daha yeni bir istek var); biterse true. */
	static boolean render(int[] out, int w, int h, Look l, BooleanSupplier stop) {
		Cam cam = new Cam(w, h);
		int hy = Math.max(1, Math.min(h - 1, Math.round(cam.hy)));
		float r = cam.r, vx = cam.vx, top = cam.hy / r;
		float[] up = new float[3 * w * hy]; // gök ve dağlar; yol buradan yansıtır
		float[] ux = new float[w];
		float[][] hill = new float[RIDGES][w];
		for (int x = 0; x < w; x++) {
			float u = ux[x] = (x + .5f - vx) / r;
			float open = 1 - (float) Math.exp(-u * 2.3f * u * 2.3f);
			for (int i = 0; i < RIDGES; i++) {
				float v = .012f + (.27f - .058f * i) * ridge(u + .05f, 1.15f + i * .75f, 3.7f + i * 11.3f) - .030f * (3 - i) * .55f;
				float flat = -.002f + .02f * (3 - i) / 3f;
				hill[i][x] = flat + (v - flat) * (.25f + .75f * open);
			}
		}
		float sx = (cam.sunX(l.moon) - vx) / r, sy = (cam.hy - cam.sunY(l.moon)) / r, sr = cam.sunR(l.moon) / r;
		float[] c = new float[3], k = new float[3];
		for (int y = 0; y < hy; y++) {
			if (stop.getAsBoolean()) return false;
			float v = (cam.hy - y - .5f) / r, yy = Math.min(1, v / top);
			float s1 = smooth(0, .42f, yy), s2 = smooth(.25f, 1, yy), rise = smooth(.02f, .16f, v) * (1 - .55f * yy);
			for (int x = 0; x < w; x++) {
				float u = ux[x];
				for (int i = 0; i < 3; i++) c[i] = l.low[i] * .85f;
				mix(c, l.mid, s1, 1);
				mix(c, l.top, s2, 1);
				float dx = u - sx, dy = v - sy, d = (float) Math.sqrt(dx * dx + dy * dy * 1.32f), sd = (float) Math.sqrt(dx * dx + dy * dy);
				float glow = l.moon ? .45f : 1;
				add(c, l.low, .55f * fade(d * 3.2f) * glow);
				add(c, l.light, .55f * fade(d * 9) * glow);
				float cl = 0;
				if (rise > .01f) {
					float qx = u * 1.25f + 3.1f, qy = v * 5.2f;
					float f = fbm(qx * 1.6f + fbm(qx * 2.3f, qy * 2.3f, 4) * .9f, qy * 1.6f, 5) + .10f * l.cloud;
					cl = smooth(.46f, .80f, f) * rise;
					if (cl > .003f) {
						float lit = smooth(.85f, 0, d) * (1 - smooth(.55f, .95f, f) * .6f) * (l.moon ? .7f : 1);
						for (int i = 0; i < 3; i++) {
							float a = l.top[i] * 1.7f, b = l.low[i] * 1.25f + l.light[i] * .25f;
							k[i] = a + (b - a) * lit;
						}
						mix(c, k, cl * .72f, 1);
					}
				}
				if (l.aurora) {
					float a = 0;
					for (int i = 0; i < 3; i++) {
						float e = v - (.20f + .07f * i + .055f * (float) Math.sin(u * (2.4f + i) + i * 2) + .03f * (float) Math.sin(u * 6));
						if (e < -.012f) continue;
						a += smooth(-.012f, .02f, e) * fade(Math.max(e, 0) * (9 - i * 1.5f)) * (.55f + .45f * noise(u * 26 + i * 7 + 64, 3.3f));
					}
					float g = smooth(.2f, .55f, v);
					a *= .42f * (1 - .6f * cl);
					c[0] += (.05f + .40f * g) * a;
					c[1] += (.95f - .70f * g) * a;
					c[2] += (.62f + .38f * g) * a;
				}
				c0(c, l.light, sd, sr, l.moon);
				for (int i = 0; i < RIDGES; i++) {
					float hh = hill[i][x], m = smooth(hh + .0030f, hh - .0015f, v);
					if (m <= 0) continue;
					float t = (i + .6f) / 3.9f, near = fade(sd * 3.5f) * .42f * (1 - i / 4.2f),
							edge = .6f * fade(Math.abs(v - hh) * 160) * fade(sd * 2.8f) * (1 - i / 5f), fog = .45f * fade(v * 20) * (1 - i / 4f);
					for (int j = 0; j < 3; j++) {
						float a = l.low[j] * .60f + l.mid[j] * .35f;
						a += (l.dark[j] - a) * t + l.low[j] * near + l.light[j] * edge;
						k[j] = a + (l.low[j] * .62f + l.mid[j] * .2f - a) * fog;
					}
					mix(c, k, m, 1);
				}
				int o = 3 * (y * w + x);
				up[o] = c[0];
				up[o + 1] = c[1];
				up[o + 2] = c[2];
			}
		}
		town(up, w, hy, r, ux);
		float[] tr = new float[TRAILS], tw = new float[TRAILS], tg = new float[TRAILS];
		float[][] col = new float[TRAILS][];
		for (int i = 0; i < TRAILS; i++) {
			int q = trailColor(i);
			col[i] = new float[]{((q >> 16) & 255) / 255f, ((q >> 8) & 255) / 255f, (q & 255) / 255f};
		}
		float side = (w > h) ? 1 : 0;
		for (int row = 0; row < h; row++) { // önce yol: yıldızlar suda tek tek görünmesin
			if (stop.getAsBoolean()) return false;
			int y = (row + hy) % h;
			if (y == 0) stars(up, w, hy, r, l);
			boolean sky = y < hy;
			float dy = (y + .5f - cam.hy) / r;
			float z = .16f / Math.max(.0004f, dy), curve = bend(z) * .25f, mist = .75f * fade(Math.max(0, dy) * 16);
			float far = smooth(26, 4, z), far2 = smooth(30, 3, z), thin = .0011f * z;
			boolean dash = ((z * .42f) % 1f) > .45f;
			if (!sky) for (int i = 0; i < TRAILS; i++) {
				float tz = (.16f - trailRise(i)) / Math.max(.0012f, dy);
				tr[i] = bend(tz) * .25f + trailLane(i) / tz;
				tw[i] = .00055f + .0024f / tz;
				tg[i] = (tz > 120) ? 0 : tz * 9;
			}
			float seen = smooth(.0035f, .018f, dy) * .42f, ny = ((y + .5f) / h - .48f) * 1.15f;
			for (int x = 0; x < w; x++) {
				float u = ux[x];
				if (sky) {
					int o = 3 * (y * w + x);
					c[0] = up[o];
					c[1] = up[o + 1];
					c[2] = up[o + 2];
				} else {
					float X = (u - curve) * z, n = fbm(X * 6.3f + 40, z * 2.3f, 5);
					int mx = Math.max(0, Math.min(w - 1, Math.round(x + (n - .5f) * .05f / (1 + z * .12f) * r)));
					int my = Math.max(0, Math.min(hy - 1, hy - 1 - Math.round((dy * .92f + (n - .5f) * .05f) * r)));
					int o = 3 * (my * w + mx);
					float ax = Math.abs(X), road = smooth(.235f + thin, .222f - thin, ax), wet = .34f + .36f * smooth(.42f, .62f, n) + .1f * l.cloud,
							soil = .35f + .35f * smooth(.45f, .6f, n);
					float line = ((ax < .02f) && dash) ? smooth(.0045f + thin, .0032f, ax) * far * .55f : 0;
					line += smooth(.0040f + thin, .0028f, Math.abs(ax - .205f)) * .30f * far2;
					for (int i = 0; i < 3; i++) {
						float ref = Math.min(up[o + i], l.low[i] * 1.1f + l.light[i] * .12f), a = l.dark[i] * .9f + l.mid[i] * .10f * n, b = .017f + l.mid[i] * .05f;
						a += (ref * .33f - a) * soil;
						b += (ref * .72f - b) * wet;
						a += (b - a) * road;
						a += (l.low[i] * .62f + l.mid[i] * .25f - a) * mist;
						c[i] = a + line * (1 - .07f * i);
					}
					for (int i = 0; i < TRAILS; i++) {
						float d = Math.abs(u - tr[i]), e = d * tg[i];
						if ((tg[i] == 0) || (e > 5)) continue;
						float g = tw[i] / (d + tw[i] * .55f) * fade(e);
						add(c, col[i], g * (float) Math.sqrt(g) * seen);
					}
				}
				float vy = (cam.hy - y - .5f) / r;
				add(c, l.light, (l.moon ? .16f : .30f) * fade((float) Math.sqrt(u * u + 9 * vy * vy) * 13));
				float nx = ((x + .5f) / w - .5f) * 1.88f, vg = .42f + .58f * smooth(1.35f, .35f, (float) Math.sqrt(nx * nx + ny * ny));
				if (side > 0) vg *= .62f + .38f * smooth(-1f, -.50f, ((x + .5f) / w - .5f) * 2);
				int q = 0xFF000000, dither = Math.round(256 * h1(x * 7 + y * 3, y * 5 + x));
				for (int i = 0; i < 3; i++) {
					int t = Math.round(Math.max(0, c[i]) * 1.05f * (TONE.length - 1) / TONE_MAX);
					int b = (Math.round(TONE[Math.min(TONE.length - 1, t)] * vg) + dither) >> 8;
					q |= Math.min(255, b) << (16 - 8 * i);
				}
				out[y * w + x] = q;
			}
		}
		return true;
	}

	private static void c0(float[] c, float[] light, float sd, float sr, boolean moon) {
		float m = smooth(sr, sr - .005f, sd);
		if (m > 0) mix(c, light, m, moon ? 1.15f : 1.35f);
		add(c, light, .4f * fade(Math.max(sd - sr, 0) * 22));
	}

	private static void stars(float[] up, int w, int hy, float r, Look l) {
		int n = Math.round(w * hy / 900f * (l.moon ? 1f : .55f) * (1 - .8f * l.cloud));
		for (int i = 0; i < n; i++) {
			float x = h1(i, 201 + i / N) * w, y = h1(i, 150 + i / N) * hy * .72f, a = (.25f + .75f * h1(i, 120 + i / N)) * (1 - y / hy);
			float size = (.55f + .6f * h1(i, 77 + i / N)) * Math.max(1f, r / 620f);
			dot(up, w, hy, x, y, size, a * .9f, 1f, .96f, .92f);
		}
	}

	/** Ufuktaki şehir: dağların eteğinde küçük ışıklar. */
	private static void town(float[] up, int w, int hy, float r, float[] ux) {
		int n = Math.round(w * .55f);
		for (int i = 0; i < n; i++) {
			float x = h1(i, 31 + i / N) * w, q = h1(i, 62 + i / N), v = .030f * q * q;
			float open = smooth(.10f, .3f, Math.abs(ux[Math.min(w - 1, (int) x)]));
			if (open <= .02f) continue;
			boolean cold = h1(i, 13 + i / N) > .8f;
			float a = open * (.35f + .65f * h1(i, 5 + i / N)) * fade(v * 30);
			dot(up, w, hy, x, hy - 1 - v * r, .75f * Math.max(1f, r / 620f), a, cold ? .8f : 1f, cold ? .9f : .72f, cold ? 1f : .38f);
		}
	}

	private static void dot(float[] up, int w, int hy, float x, float y, float s, float a, float r, float g, float b) {
		int d = (int) Math.ceil(s * 2);
		for (int py = Math.max(0, (int) y - d); py <= Math.min(hy - 1, (int) y + d); py++)
			for (int px = Math.max(0, (int) x - d); px <= Math.min(w - 1, (int) x + d); px++) {
				float dx = px + .5f - x, dy = py + .5f - y, k = a * fade((dx * dx + dy * dy) / (s * s));
				int o = 3 * (py * w + px);
				up[o] += r * k;
				up[o + 1] += g * k;
				up[o + 2] += b * k;
			}
	}

	/** Buzlu camın gördüğü görüntü: küçültülmüş, bulanık, rengi biraz daha canlı. {@code n}: kaç pikselde bir. */
	static int[] frost(int[] px, int w, int h, int n) {
		int fw = Math.max(2, w / n), fh = Math.max(2, h / n);
		float[] a = new float[3 * fw * fh], b = new float[a.length];
		for (int y = 0; y < fh; y++)
			for (int x = 0; x < fw; x++) {
				int x0 = x * w / fw, x1 = Math.max(x0 + 1, (x + 1) * w / fw), y0 = y * h / fh, y1 = Math.max(y0 + 1, (y + 1) * h / fh), o = 3 * (y * fw + x);
				for (int v = y0; v < y1; v++)
					for (int u = x0; u < x1; u++) {
						int c = px[v * w + u];
						a[o] += (c >> 16) & 255;
						a[o + 1] += (c >> 8) & 255;
						a[o + 2] += c & 255;
					}
				for (int i = 0; i < 3; i++) a[o + i] /= (x1 - x0) * (y1 - y0);
			}
		for (int pass = 0; pass < 2; pass++) {
			blur(a, b, fw, fh, 3, 3 * fw);
			blur(b, a, fh, fw, 3 * fw, 3);
		}
		int[] out = new int[fw * fh];
		for (int i = 0; i < out.length; i++) {
			float r = a[3 * i], g = a[3 * i + 1], bl = a[3 * i + 2], l = r * .3f + g * .59f + bl * .11f;
			out[i] = 0xFF000000 | (sat(r, l) << 16) | (sat(g, l) << 8) | sat(bl, l);
		}
		return out;
	}

	private static int sat(float v, float l) {
		return Math.max(0, Math.min(255, Math.round(l + (v - l) * 1.3f)));
	}

	/** Bir yönde beş örneklik yumuşatma. */
	private static void blur(float[] from, float[] to, int n, int lines, int step, int line) {
		for (int j = 0; j < lines; j++)
			for (int i = 0; i < n; i++)
				for (int c = 0; c < 3; c++) {
					float s = 0;
					for (int k = -2; k <= 2; k++) s += from[j * line + Math.max(0, Math.min(n - 1, i + k)) * step + c] * ((k == 0) ? .3f : (Math.abs(k) == 1) ? .22f : .13f);
					to[j * line + i * step + c] = s;
				}
	}
}
