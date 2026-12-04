package me.aap.fermata.ui.view;

import android.content.Context;

import androidx.annotation.Nullable;

/**
 * Kart renkleri (tema seçicide "Kart renkleri"): temaya göre (varsayılan), renk skalası (kartlar sırayla bir
 * renkten ötekine geçer) ya da tek renk (bütün kartlar aynı renk). Kartın kendi seçilmiş rengi her zaman önce gelir.
 */
public final class YoldaCardColors {
	public static final String KEY = "card_colors"; // "theme" | "scale:N" | "single:N"
	public static final String THEME = "theme", SCALE = "scale", SINGLE = "single";

	/** Skalalar: ad ve 3 durak rengi (kartlar soldan sağa / yukarıdan aşağı bu duraklardan geçer). */
	public static final Object[][] SCALES = {
			{"Gün batımı", new int[]{0xFFFBBF24, 0xFFFB7185, 0xFF7C3AED}},
			{"Okyanus", new int[]{0xFF5EEAD4, 0xFF38BDF8, 0xFF4338CA}},
			{"Orman", new int[]{0xFFBEF264, 0xFF34D399, 0xFF0F766E}},
			{"Gül", new int[]{0xFFFDA4AF, 0xFFF472B6, 0xFF9D174D}},
			{"Ateş", new int[]{0xFFFDE047, 0xFFF97316, 0xFFDC2626}},
			{"Kuzey ışıkları", new int[]{0xFF22D3A5, 0xFF38BDF8, 0xFFA78BFA}},
			{"Gece", new int[]{0xFF93C5FD, 0xFF6366F1, 0xFF312E81}},
			{"Gri tonlar", new int[]{0xFFCBD5E1, 0xFF64748B, 0xFF1E293B}}};

	/** Tek renkler: ad, üst renk, alt renk. */
	public static final Object[][] SINGLES = {
			{"Kırmızı", 0xFFFF4D4D, 0xFF9F0019}, {"Turuncu", 0xFFFBBF24, 0xFFC2410C}, {"Altın", 0xFFFDE68A, 0xFFB45309},
			{"Yeşil", 0xFF34D399, 0xFF047857}, {"Turkuaz", 0xFF22D3EE, 0xFF0E7490}, {"Mavi", 0xFF3B82F6, 0xFF1E3A8A},
			{"Mor", 0xFFA78BFA, 0xFF5B21B6}, {"Pembe", 0xFFF472B6, 0xFF9D174D}, {"Grafit", 0xFF64748B, 0xFF0F172A}};

	private YoldaCardColors() {
	}

	public static String mode(Context ctx) {
		String s = YoldaStyle.prefs(ctx).getString(KEY, THEME);
		return (s == null) ? THEME : s;
	}

	public static void set(Context ctx, String mode) {
		YoldaStyle.prefs(ctx).edit().putString(KEY, mode).apply();
	}

	public static String kind(String mode) {
		int i = mode.indexOf(':');
		return (i < 0) ? mode : mode.substring(0, i);
	}

	public static int index(String mode, int max) {
		int i = mode.indexOf(':');
		if (i < 0) return 0;
		try {
			return Math.floorMod(Integer.parseInt(mode.substring(i + 1)), max);
		} catch (NumberFormatException ex) {
			return 0;
		}
	}

	/**
	 * Kartın renkleri {üst, alt}: n kart içinde pos sıradaki. Temaya göreyse null (kartın kendi / tema renkleri).
	 */
	@Nullable
	public static int[] colors(String mode, int pos, int n) {
		String k = kind(mode);
		if (SINGLE.equals(k)) {
			Object[] s = SINGLES[index(mode, SINGLES.length)];
			return new int[]{(int) s[1], (int) s[2]};
		}
		if (SCALE.equals(k)) {
			int[] st = (int[]) SCALES[index(mode, SCALES.length)][1];
			float f = (n <= 1) ? 0f : Math.max(0f, Math.min(1f, pos / (float) (n - 1)));
			int top = at(st, f);
			return new int[]{top, darker(top)};
		}
		return null;
	}

	/** Durakların f (0-1) noktasındaki renk. */
	static int at(int[] stops, float f) {
		if (stops.length == 1) return stops[0];
		float x = f * (stops.length - 1);
		int i = Math.min(stops.length - 2, (int) Math.floor(x));
		return mix(stops[i], stops[i + 1], x - i);
	}

	static int darker(int c) {
		return mix(c, 0xFF000000, 0.55f);
	}

	static int mix(int a, int b, float k) {
		int r = Math.round(((a >> 16) & 0xFF) + (((b >> 16) & 0xFF) - ((a >> 16) & 0xFF)) * k);
		int g = Math.round(((a >> 8) & 0xFF) + (((b >> 8) & 0xFF) - ((a >> 8) & 0xFF)) * k);
		int bl = Math.round((a & 0xFF) + ((b & 0xFF) - (a & 0xFF)) * k);
		return 0xFF000000 | (r << 16) | (g << 8) | bl;
	}
}
