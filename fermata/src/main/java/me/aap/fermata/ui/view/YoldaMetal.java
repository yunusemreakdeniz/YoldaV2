package me.aap.fermata.ui.view;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.graphics.SweepGradient;

import java.util.Locale;

import me.aap.fermata.ui.fragment.YoldaKokpitPalette;

/**
 * "Liquid Metal" görünümü (tasarım onayı 26 Ara): Liquid camı ile tek tonda metal ışık. Rengi temadan değil seçilen
 * metal tondan alır ({@link YoldaStyle#current} bu görünümde tonun temasını döndürür), arkasında sese göre kabaran
 * dalgalar akar. Yanındaki seçimler: ton, cam (Liquid / Mercekli / Düz metal), dalgalar. Hız göstergesinin biçimi
 * bütün cam görünümlerinde geçerlidir.
 */
public final class YoldaMetal {
	public static final String PREF_TONE = "metal_tone", PREF_KIND = "metal_glass", PREF_WAVES = "metal_waves",
			PREF_GAUGE = "speed_gauge";
	public static final String LIQUID = "liquid", LENS = "lens", FLAT = "flat";
	public static final String[][] KINDS = {{LIQUID, "Liquid"}, {LENS, "Mercekli"}, {FLAT, "Düz metal"}};
	public static final String LIVE = "live", CALM = "calm", OFF = "off";
	public static final String[][] WAVES = {{LIVE, "Canlı"}, {CALM, "Sakin"}, {OFF, "Kapalı"}};
	public static final String PLAIN = "plain", DROP = "drop", FRAME = "frame", TUBE = "tube", BADGE = "badge";
	/** Tek Cam'ın göstergesi: seçim yapılmadıysa orada bu kullanılır. */
	static final String ARC = "arc";
	public static final String[][] GAUGES = {{FRAME, "Çerçeve"}, {DROP, "Damla"}, {TUBE, "Tüp"}, {BADGE, "Rozet"}, {PLAIN, "Sade"}};

	/** Metalin tonları: parlak uç, gövde, gölge, en koyu ve üstüne yazılan mürekkep. */
	public record Tone(String name, int hi, int m, int lo, int deep, int ink) {
	}

	public static final Tone[] TONES = {
			new Tone("Bakır", 0xFFF6DCC2, 0xFFDFB491, 0xFFA8704D, 0xFF2C1D17, 0xFF1B120D),
			new Tone("Gümüş", 0xFFF4F6FA, 0xFFC3CAD6, 0xFF77808F, 0xFF20242C, 0xFF12151B),
			new Tone("Buz mavisi", 0xFFD8F0FF, 0xFF8FC9EE, 0xFF3F7FAE, 0xFF132534, 0xFF0A1722),
			new Tone("Gül", 0xFFFFDFE2, 0xFFEAA5AE, 0xFFA85A69, 0xFF2E171D, 0xFF1F0D12)};

	private static final YoldaStyle.Theme[] THEMES = new YoldaStyle.Theme[TONES.length];

	static {
		for (int i = 0; i < TONES.length; i++) {
			Tone t = TONES[i];
			int base = YoldaKokpitPalette.blend(t.deep, 0xFF09080C, 0.55f);
			THEMES[i] = new YoldaStyle.Theme("Metal " + t.name, base, new int[]{t.lo, YoldaKokpitPalette.blend(t.lo, t.deep, 0.5f),
					YoldaKokpitPalette.blend(t.m, t.deep, 0.45f), base}, t.m, YoldaStyle.CARDS_NOBLE);
		}
	}

	private YoldaMetal() {
	}

	private static SharedPreferences prefs(Context ctx) {
		return YoldaStyle.prefs(ctx);
	}

	/** Liquid Metal seçili mi. */
	public static boolean on(Context ctx) {
		return YoldaGlass.METAL.equals(YoldaGlass.style(ctx));
	}

	public static int toneIndex(Context ctx) {
		return Math.floorMod(prefs(ctx).getInt(PREF_TONE, 0), TONES.length);
	}

	public static Tone tone(Context ctx) {
		return TONES[toneIndex(ctx)];
	}

	static YoldaStyle.Theme theme(Context ctx) {
		return THEMES[toneIndex(ctx)];
	}

	public static void setTone(Context ctx, int i) {
		prefs(ctx).edit().putInt(PREF_TONE, Math.floorMod(i, TONES.length)).apply();
	}

	private static String pick(Context ctx, String key, String def, String[][] all) {
		String s = prefs(ctx).getString(key, def);
		for (String[] a : all) if (a[0].equals(s)) return s;
		return def;
	}

	public static String kind(Context ctx) {
		return pick(ctx, PREF_KIND, LIQUID, KINDS);
	}

	public static void setKind(Context ctx, String k) {
		prefs(ctx).edit().putString(PREF_KIND, k).apply();
	}

	public static String waves(Context ctx) {
		return pick(ctx, PREF_WAVES, LIVE, WAVES);
	}

	public static void setWaves(Context ctx, String w) {
		prefs(ctx).edit().putString(PREF_WAVES, w).apply();
	}

	/** Hız göstergesinin biçimi; seçilmediyse Liquid Metal'de Çerçeve, öteki görünümlerde bugünkü sade düzen. */
	public static String gauge(Context ctx) {
		return pick(ctx, PREF_GAUGE, on(ctx) ? FRAME : PLAIN, GAUGES);
	}

	/** Kullanıcı göstergeyi kendisi seçti mi. */
	static boolean gaugePicked(Context ctx) {
		return prefs(ctx).contains(PREF_GAUGE);
	}

	public static void setGauge(Context ctx, String g) {
		prefs(ctx).edit().putString(PREF_GAUGE, g).apply();
	}

	/** Düz metal: kartlar opak, arkası görünmez. */
	static boolean flat(Context ctx) {
		return on(ctx) && FLAT.equals(kind(ctx));
	}

	/** Zemindeki dalgaların gücü (0: dalga yok). */
	static float waveGain(Context ctx) {
		String w = waves(ctx);
		return OFF.equals(w) ? 0f : CALM.equals(w) ? 0.45f : 1f;
	}

	public static String label(Context ctx) {
		return "Liquid Metal · " + tone(ctx).name;
	}

	/** Sesle: "liquid metal", "bakır", "gül metal"; metal açıkken yalnız ton adı da yeter. Anlaşılmadıysa false. */
	public static boolean setByName(Context ctx, String spoken) {
		int i = match(spoken, on(ctx));
		if (i == -2) return false;
		if (i >= 0) setTone(ctx, i);
		if (!on(ctx)) YoldaGlass.setStyle(ctx, YoldaGlass.METAL);
		return true;
	}

	/** Tonun sırası; -1: metal görünümü istendi ama ton söylenmedi; -2: metal değil. */
	static int match(String spoken, boolean metalOn) {
		String q = spoken.toLowerCase(new Locale("tr")).trim();
		boolean metal = q.contains("metal");
		q = q.replace("liquid", "").replace("likit", "").replace("metalik", "").replace("metal", "").trim();
		for (int i = 0; i < TONES.length; i++) {
			boolean is = q.equals(TONES[i].name.toLowerCase(new Locale("tr")));
			if (is && (metal || metalOn || (i == 0))) return i; // Bakır yalnız metalde var
		}
		return (metal && q.isEmpty()) ? -1 : -2;
	}

	// ---- metal ışığı ----

	/** Sol üstten vuran ışık. */
	static LinearGradient shine(Tone t, float x, float y, float x2, float y2) {
		return new LinearGradient(x, y, x2, y2, new int[]{t.hi, t.m, t.lo}, new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP);
	}

	/** Tornalanmış metal halka: ışık çepeçevre parlayıp söner. */
	static SweepGradient turned(Tone t, float x, float y) {
		return new SweepGradient(x, y, new int[]{t.m, t.hi, t.m, t.lo, t.m, t.hi, t.m, t.lo, t.m},
				new float[]{0f, .1f, .2f, .34f, .47f, .6f, .7f, .85f, 1f});
	}
}
