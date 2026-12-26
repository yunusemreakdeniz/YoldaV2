package me.aap.fermata.ui.view;

/**
 * İpek dalga: üst üste akan üç kumaş ve üstlerindeki ince ışık telleri. Bas kumaşı kabartır, orta sesler kıvrımı açar,
 * tizler tellerde gezen ışığı parlatır. Burada yalnız noktalar ve renkler hesaplanır (Android'e bağlı değil); çizen
 * {@link YoldaWaves}, tek üçgen ağı olarak.
 */
final class YoldaSilk {
	static final int N = 56, SHEETS = 3, FOLDS = 9, LINES = 10;
	/** Kumaşların, sonra tellerin noktaları: x, y çiftleri ve renkleri. */
	private static final int CLOTH = SHEETS * (N + 1) * (FOLDS + 1), WIRES = SHEETS * LINES * (N + 1) * 3;
	final float[] at = new float[(CLOTH + WIRES) * 2];
	final int[] color = new int[CLOTH + WIRES];
	final short[] index = new short[SHEETS * N * FOLDS * 6 + SHEETS * LINES * N * 12];
	private final float[] env = new float[N + 1];
	/** {yükseklik payı, genlik, faz, hız, güç}: arkadan öne. */
	private static final float[][] SHEET = {{-.10f, .95f, 0f, .55f, .55f}, {.05f, 1.15f, 2.1f, -.42f, .80f}, {.15f, .85f, 4.4f, .70f, 1f}};

	YoldaSilk() {
		int k = 0;
		for (int s = 0; s < SHEETS; s++)
			for (int i = 0; i < N; i++)
				for (int f = 0; f < FOLDS; f++) k = quad(k, cloth(s, i, f), cloth(s, i + 1, f), cloth(s, i, f + 1), cloth(s, i + 1, f + 1));
		for (int l = 0; l < SHEETS * LINES; l++)
			for (int i = 0; i < N; i++)
				for (int q = 0; q < 2; q++) k = quad(k, wire(l, i, q), wire(l, i + 1, q), wire(l, i, q + 1), wire(l, i + 1, q + 1));
		for (int i = 0; i <= N; i++) env[i] = (float) Math.pow(Math.sin(Math.PI * (.04 + .92 * i / N)), .55);
	}

	private static int cloth(int s, int i, int f) {
		return (s * (N + 1) + i) * (FOLDS + 1) + f;
	}

	private static int wire(int l, int i, int q) {
		return CLOTH + (l * (N + 1) + i) * 3 + q;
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

	/**
	 * Bir kare. {@code level}: dalganın yüksekliği (0 üst – 1 alt), {@code gain}: kabarma (Sakin .45, Canlı 1), {@code wire}: tel
	 * kalınlığı (px), {@code power}: bütün ışık (0–1).
	 */
	void frame(float w, float h, float level, float gain, float bass, float mid, float treble, float phase, float wire, float power, int hi, int m, int lo) {
		for (int s = 0; s < SHEETS; s++) {
			float[] e = SHEET[s];
			float ph = phase * e[3] + e[2], a1 = (.050f + .085f * bass * gain) * e[1], a2 = (.022f + .060f * mid * gain) * e[1], wide = .070f + .055f * bass * gain;
			for (int i = 0; i <= N; i++) {
				float u = i / (float) N;
				float c = level + e[0] + a1 * sin(u * 4.4f + ph * 1.5f) + a2 * sin(u * 8.7f - ph * 2.1f + e[2]);
				float half = (wide + .045f * sin(u * 3.1f + ph * 1.1f + 1)) * (.55f + .45f * env[i]);
				float twist = u * 4.6f + ph * 1.2f + .55f * sin(u * 6.2f - ph * 1.7f);
				float shine = .5f + .5f * sin(u * 7f - phase * 1.4f + e[2] * 3); // kumaşta gezen parlama
				for (int f = 0; f <= FOLDS; f++) {
					float v = f / (float) FOLDS, an = twist + (v - .5f) * 2.5f;
					int o = cloth(s, i, f);
					at[o * 2] = u * w;
					at[o * 2 + 1] = (c + half * sin(an) + (v - .5f) * .05f) * h;
					float lit = Math.max(0f, (float) Math.cos(an - .7f));
					lit = lit * lit;
					float rim = sin((float) Math.PI * v);
					color[o] = paint(lit * (.42f + .22f * shine), (.20f + .52f * lit * (.6f + .4f * shine)) * rim * env[i] * e[4] * power, hi, m, lo);
				}
				for (int l = 0; l < LINES; l++) {
					float v = (l + .5f) / LINES, an = twist + (v - .5f) * 2.5f, y = (c + half * sin(an) + (v - .5f) * .05f) * h;
					float lit = Math.max(0f, (float) Math.cos(an - .7f));
					float run = Math.max(0f, sin(u * 5.2f - phase * 2.2f + l * .55f + e[2])); // telde koşan ışık
					run = run * run * run;
					run *= run;
					float a = (.07f + .34f * lit * lit + run * (.40f + .5f * treble)) * env[i] * e[4] * power * (.8f + .5f * mid);
					int o = wire(s * LINES + l, i, 0), rgb = paint(Math.min(1f, .25f + lit * .45f + run), Math.min(.92f, a), hi, m, lo);
					float t = wire * (1f + .5f * run);
					at[o * 2] = at[o * 2 + 2] = at[o * 2 + 4] = u * w;
					at[o * 2 + 1] = y - t;
					at[o * 2 + 3] = y;
					at[o * 2 + 5] = y + t;
					color[o] = color[o + 2] = rgb & 0xFFFFFF;
					color[o + 1] = rgb;
				}
			}
		}
	}

	/** Gölgede koyu ton, ışıkta orta, tam ışıkta açık ton. */
	private static int paint(float lit, float a, int hi, int m, int lo) {
		int from = (lit < .5f) ? lo : m, to = (lit < .5f) ? m : hi;
		float k = (lit < .5f) ? lit * 2 : lit * 2 - 1;
		int c = Math.max(0, Math.min(255, Math.round(255 * a)));
		for (int i = 16; i >= 0; i -= 8) {
			int x = (from >> i) & 255, y = (to >> i) & 255;
			c = (c << 8) | Math.round(x + (y - x) * k);
		}
		return c;
	}
}
