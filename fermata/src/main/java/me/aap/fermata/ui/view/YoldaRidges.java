package me.aap.fermata.ui.view;

/**
 * Dalga zemini (kullanıcı 27 Ara: "dalga çok kötü"): ince teller ve üst üste binen kumaşlar yerine arkadan öne beş geniş
 * sırt; her sırtın tepesinde ince bir ışık, altında yumuşak gölge. Biçim yavaş değişir (vuruşla sıçramaz), vuruş yalnız
 * ışığı parlatır. Bütün zemini kaplar, arkası görünmez. Burada yalnız noktalar ve renkler hesaplanır (Android'e bağlı
 * değil); çizen {@link YoldaWaves}, tek üçgen ağı olarak.
 */
final class YoldaRidges {
	static final int N = 56, RIDGES = 5;
	private static final int SX = 20, SY = 12, SKY = (SX + 1) * (SY + 1);
	/** Sırtın altındaki derinlikler (ekran boyuna göre). */
	private static final float[] DEPTH = {.014f, .032f, .056f, .088f, .13f, .19f, .28f, .42f};
	/** Tepenin üstünde üç hale satırı, tepe çizgisi ve hemen altı, sonra derinlikler, en altta ekranın dibi. */
	static final int ROWS = 5 + DEPTH.length + 1;
	/** {yükseklik, genlik, faz, sıklık, öne yakınlık}: arkadan öne. */
	private static final float[][] RIDGE = {{.30f, .075f, .3f, 3.1f, .10f}, {.40f, .085f, 2f, 2.6f, .25f}, {.52f, .080f, 4.1f, 3f, .45f},
			{.65f, .070f, 5.6f, 2.4f, .72f}, {.80f, .060f, 1.2f, 2.8f, 1f}};
	/** Noktalar (x, y) ve renkleri. */
	final float[] at = new float[(SKY + RIDGES * (N + 1) * ROWS) * 2];
	final int[] color = new int[SKY + RIDGES * (N + 1) * ROWS];
	final short[] index = new short[(SX * SY + RIDGES * N * (ROWS - 1)) * 6];

	/** Parlak yerleri doyurmadan yumuşatan eğri (0–2 → 0–255). */
	private static final int[] CURVE = new int[513];

	static {
		for (int i = 0; i <= 512; i++)
			CURVE[i] = (int) Math.min(255, Math.round(255 * (1 - Math.exp(-1.25 * i / 256)) / (1 - Math.exp(-1.25))));
	}

	YoldaRidges() {
		int k = 0;
		for (int y = 0; y < SY; y++)
			for (int x = 0; x < SX; x++) {
				int o = y * (SX + 1) + x;
				k = quad(k, o, o + 1, o + SX + 1, o + SX + 2);
			}
		for (int r = 0; r < RIDGES; r++)
			for (int q = 0; q < ROWS - 1; q++)
				for (int i = 0; i < N; i++) k = quad(k, point(r, i, q), point(r, i + 1, q), point(r, i, q + 1), point(r, i + 1, q + 1));
	}

	static int point(int r, int i, int q) {
		return SKY + (r * (N + 1) + i) * ROWS + q;
	}

	private int quad(int k, int a, int b, int c, int d) {
		index[k] = (short) a;
		index[k + 1] = index[k + 3] = (short) b;
		index[k + 2] = index[k + 5] = (short) c;
		index[k + 4] = (short) d;
		return k + 6;
	}

	private static float sin(float v) {
		return (float) Math.sin(v);
	}

	private static float exp(float v) {
		return (float) Math.exp(v);
	}

	private static float clamp(float v) {
		return Math.max(0f, Math.min(1f, v));
	}

	/** Rengi doygunlaştırıp karartır ({@code s}: doygunluk, {@code v}: parlaklık). */
	private static void shade(float[] to, float[] c, float s, float v) {
		float g = (c[0] + c[1] + c[2]) / 3;
		for (int i = 0; i < 3; i++) to[i] = clamp((g + (c[i] - g) * s) * v);
	}

	private static void rgb(float[] to, int c) {
		for (int i = 0; i < 3; i++) to[i] = ((c >> (16 - 8 * i)) & 255) / 255f;
	}

	private static int pack(float r, float g, float b, float a) {
		return (Math.round(255 * clamp(a)) << 24) | (curve(r) << 16) | (curve(g) << 8) | curve(b);
	}

	private static int curve(float v) {
		return CURVE[Math.max(0, Math.min(512, Math.round(v * 256)))];
	}

	private final float[] lo = new float[3], m = new float[3], hi = new float[3], dark = new float[3], glow = new float[3], from = new float[3],
			to = new float[3], deep = new float[3], crest = new float[3];

	private void put(int o, float x, float y, int c) {
		at[o * 2] = x;
		at[o * 2 + 1] = y;
		color[o] = c;
	}

	/**
	 * Bir kare. {@code swell}: yavaş kabarma (0–1), {@code beat}: vuruşun ışığı (0–1), {@code wire}: tepe çizgisinin kalınlığı
	 * (px), {@code power}: bütün ışık (0–1).
	 */
	void frame(float w, float h, float swell, float beat, float phase, float wire, float power, int chi, int cm, int clo) {
		rgb(lo, clo);
		rgb(m, cm);
		rgb(hi, chi);
		float wide = w / h, tall = Math.max(.45f, Math.min(1f, wide / 1.6f)); // dikey ekranda sırtlar dikleşmesin
		shade(dark, lo, 1.15f, 1f);
		shade(glow, m, 1.1f, .75f);
		for (int y = 0; y <= SY; y++)
			for (int x = 0; x <= SX; x++) {
				float u = x / (float) SX, v = y / (float) SY, dx = (u - .70f) * wide, dy = v - .16f, d2 = dx * dx + dy * dy;
				float base = .15f - .05f * v * v * (3 - 2 * v), a = .20f * power * exp(-d2 / .3025f), b = .05f * power * exp(-d2 / .0324f);
				put(y * (SX + 1) + x, u * w, v * h, pack(dark[0] * base + glow[0] * a + hi[0] * b, dark[1] * base + glow[1] * a + hi[1] * b,
						dark[2] * base + glow[2] * a + hi[2] * b, 1f));
			}
		for (int r = 0; r < RIDGES; r++) {
			float[] e = RIDGE[r];
			float near = e[4], ph = phase * (.55f + .12f * r) * (((r & 1) == 1) ? 1 : -1) + e[2], amp = e[1] * tall * (1f + swell);
			float f1 = e[3] * 1.55f, f2 = e[3] * 3.1f, spot = .80f - .17f * r + .10f * sin(ph * .7f);
			shade(from, lo, 1.2f, (.26f + .30f * near) * power);
			shade(to, m, 1.1f, (.52f + .16f * near) * power);
			shade(deep, lo, 1.2f, .05f + .05f * near);
			for (int i = 0; i <= N; i++) {
				float u = i / (float) N, x = u * w;
				float y = e[0] + amp * (sin(u * f1 + ph) + .42f * sin(u * f2 - ph * 1.3f + e[2]));
				float slope = amp * (f1 * (float) Math.cos(u * f1 + ph) + .42f * f2 * (float) Math.cos(u * f2 - ph * 1.3f + e[2]));
				float q = (u - spot) / .30f, light = exp(-q * q), face = clamp(.55f + 1.5f * slope), lit = clamp(.30f + .70f * light * face + .25f * beat * light);
				float line = (.08f + .62f * light * face) * (.8f + .5f * beat) * .85f, halo = (.03f + .16f * light) * (1f + 1.2f * beat) * power;
				int o = point(r, i, 0);
				int mist = pack(m[0], m[1], m[2], 0) & 0xFFFFFF;
				put(o, x, (y - .080f) * h, mist);
				put(o + 1, x, (y - .030f) * h, mist | (Math.round(255 * clamp(halo * .34f)) << 24));
				put(o + 2, x, y * h - wire, mist | (Math.round(255 * clamp(halo)) << 24));
				for (int k = 0; k < 3; k++) crest[k] = from[k] + (to[k] - from[k]) * lit;
				put(o + 3, x, y * h, pack(crest[0] + hi[0] * line, crest[1] + hi[1] * line, crest[2] + hi[2] * line, 1f));
				put(o + 4, x, y * h + wire, pack(crest[0], crest[1], crest[2], 1f));
				float fall = 1f / (.085f + .05f * lit);
				for (int k = 0; k < DEPTH.length; k++) {
					float g = exp(-DEPTH[k] * fall);
					put(o + 5 + k, x, (y + DEPTH[k]) * h, pack(deep[0] + (crest[0] - deep[0]) * g, deep[1] + (crest[1] - deep[1]) * g, deep[2] + (crest[2] - deep[2]) * g, 1f));
				}
				put(o + ROWS - 1, x, Math.max(h, (y + .5f) * h), pack(deep[0], deep[1], deep[2], 1f));
			}
		}
	}
}
