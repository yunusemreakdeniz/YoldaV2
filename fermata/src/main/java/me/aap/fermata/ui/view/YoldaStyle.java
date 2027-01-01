package me.aap.fermata.ui.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.SystemClock;
import android.view.View;
import android.widget.FrameLayout;

import java.lang.ref.WeakReference;

/**
 * Yolda Liquid Glass tasarım dili (Apple iOS 26 tarzı):
 * - Zemin: koyu taban üzerinde canlı, yavaşça süzülen dört renk ışığı (duvar kâğıdı).
 * - Cam: berrak (koyu değil); sol üstten sağ alta hafifleyen beyaz dolgu, üst yarıda ışık yansıması,
 *   ince parlak kenar. Yazılar beyaz.
 * Tüm Yolda ekranları ve Fermata'nın çerçevesi (alt menü, mini oynatıcı) bunu kullanır.
 */
public final class YoldaStyle {

	public static final String PREFS = "yolda_home";

	public static final class Theme {
		public final String name;
		public final boolean light = false;
		public final int base, accent, hero1, hero2;
		public final int ink = 0xFFF2F4F7, muted = 0xFFCBD1DC;
		/** Dört duvar kâğıdı ışığı. */
		public final int[] blobs;
		public final int glassTop = 0x38FFFFFF, glassBottom = 0x14FFFFFF, edge = 0x59FFFFFF;
		public final int surface = 0x24FFFFFF, stroke = 0x59FFFFFF;
		public final int bg1, bg2;
		/** Kart üslubu: CARDS_VIVID canlı renk geçişi, CARDS_SOFT yarı doygun, CARDS_NOBLE koyu cam. */
		public final int cards;

		Theme(String name, int base, int[] blobs, int accent) {
			this(name, base, blobs, accent, CARDS_VIVID);
		}

		Theme(String name, int base, int[] blobs, int accent, int cards) {
			this.cards = cards;
			this.name = name;
			this.base = base;
			this.blobs = blobs;
			this.accent = accent;
			this.hero1 = blobs[0];
			this.hero2 = blobs[1];
			this.bg1 = base;
			this.bg2 = base;
		}
	}

	public static final int CARDS_VIVID = 0, CARDS_SOFT = 1, CARDS_NOBLE = 2;

	public static final Theme[] THEMES = {
			new Theme("Gece", 0xFF0A0D18, new int[]{0xFF5B21B6, 0xFF9D174D, 0xFF0369A1, 0xFF0A0D18}, 0xFFF5F7FF),
			new Theme("Gece mavi", 0xFF0B0E2A, new int[]{0xFF6D5BFF, 0xFF00B8FF, 0xFFFF4FA0, 0xFF2E1A78}, 0xFF7AA2FF),
			new Theme("Gün batımı", 0xFF24110C, new int[]{0xFFFF8A3D, 0xFFFF4F6D, 0xFFFFC857, 0xFF6B1E3F}, 0xFFFFC857),
			new Theme("Okyanus", 0xFF061A24, new int[]{0xFF00C9A7, 0xFF1E90FF, 0xFF7BDFF2, 0xFF0B3B5C}, 0xFF7BDFF2),
			new Theme("Gül", 0xFF220C1F, new int[]{0xFFFF6FB5, 0xFFB26BFF, 0xFFFFB38A, 0xFF5A1446}, 0xFFFFB38A),
			// Sakin temalar: kartlar koyu cam (renk yalnız vurgu) ya da yarı doygun; zemin ışıkları soluk
			new Theme("Asil", 0xFF0B0D12, new int[]{0xFF2A2740, 0xFF1C2433, 0xFF262230, 0xFF0B0D12}, 0xFFE6E8EE, CARDS_NOBLE),
			new Theme("Yumuşak", 0xFF0E0F15, new int[]{0xFF3E3566, 0xFF4A3340, 0xFF2D3F4A, 0xFF0E0F15}, 0xFFD6D1EA, CARDS_SOFT),
			// Yeni temalar (sona eklenir: kayıtlı seçimlerin sırası değişmesin)
			new Theme("Akdeniz", 0xFF04162B, new int[]{0xFF0EA5E9, 0xFF14B8A6, 0xFFFDE68A, 0xFF0C4A6E}, 0xFF67E8F9),
			new Theme("Kuzey ışıkları", 0xFF06121F, new int[]{0xFF22D3A5, 0xFF7C3AED, 0xFF38BDF8, 0xFF0B3B4A}, 0xFF5EEAD4),
			new Theme("Lavanta", 0xFF140F24, new int[]{0xFFA78BFA, 0xFFF0ABFC, 0xFF818CF8, 0xFF3B2A6B}, 0xFFE9D5FF),
			new Theme("Orman", 0xFF08140E, new int[]{0xFF16A34A, 0xFF84CC16, 0xFF0D9488, 0xFF14361F}, 0xFFBEF264),
			new Theme("Kehribar", 0xFF1A1206, new int[]{0xFFF59E0B, 0xFFEA580C, 0xFFFDE047, 0xFF5C3310}, 0xFFFCD34D),
			new Theme("Kiraz", 0xFF1C0710, new int[]{0xFFE11D48, 0xFFFB7185, 0xFFF97316, 0xFF4C0519}, 0xFFFDA4AF),
			new Theme("Pastel", 0xFF101218, new int[]{0xFF6366F1, 0xFFEC4899, 0xFF14B8A6, 0xFF101218}, 0xFFC7D2FE, CARDS_SOFT),
			new Theme("Gece yarısı", 0xFF07080D, new int[]{0xFF1E293B, 0xFF0F172A, 0xFF1F2937, 0xFF07080D}, 0xFF93C5FD, CARDS_NOBLE),
			new Theme("Grafit", 0xFF0E0F11, new int[]{0xFF2B2D31, 0xFF1F2124, 0xFF34373C, 0xFF0E0F11}, 0xFFF4B860, CARDS_NOBLE),
			// Mola'daki kart desenleri: altın, gümüş, buz mavisi, kırmızı
			new Theme("Altın", 0xFF140F05, new int[]{0xFFD4A017, 0xFFB8860B, 0xFFF5D76E, 0xFF3D2A08}, 0xFFF5D76E),
			new Theme("Gümüş", 0xFF0F1114, new int[]{0xFF9CA3AF, 0xFF6B7280, 0xFFD1D5DB, 0xFF1F2328}, 0xFFE5E7EB, CARDS_SOFT),
			new Theme("Buz mavisi", 0xFF071420, new int[]{0xFF7DD3FC, 0xFFBAE6FD, 0xFF38BDF8, 0xFF0C2A40}, 0xFFE0F2FE, CARDS_SOFT),
			new Theme("Kırmızı", 0xFF180607, new int[]{0xFFDC2626, 0xFF991B1B, 0xFFF87171, 0xFF3F0A0C}, 0xFFFCA5A5),
	};

	/** Rengi sakinleştirir: doygunluğu sat, parlaklığı val katıyla çarpar (HSV). */
	public static int calm(int c, float sat, float val) {
		float[] h = new float[3];
		Color.colorToHSV(c | 0xFF000000, h);
		h[1] = Math.min(1f, h[1] * sat);
		h[2] = Math.min(1f, h[2] * val);
		return Color.HSVToColor(h);
	}

	/** Asil temada kartın vurgu rengi: açık, pastel (koyu zemin üzerinde okunur). */
	public static int nobleAccent(int c) {
		float[] h = new float[3];
		Color.colorToHSV(c | 0xFF000000, h);
		h[1] = Math.min(h[1], 0.38f);
		h[2] = Math.max(h[2], 0.84f);
		return Color.HSVToColor(h);
	}

	/** Merhaba Yolda, kısayollar ve hızlı erişimin vurgu rengi: seçili temanın vurgusu (önceden sabit altındı). */
	public static int signal(Context ctx) {
		return current(ctx).accent | 0xFF000000;
	}

	/**
	 * Kişi avatarının rengi: temanın ışıklarından ve vurgusundan (sabit gökkuşağı değil); aynı ad hep aynı ton.
	 * Beyaz baş harf okunsun diye parlaklık orta bantta tutulur.
	 */
	public static int avatar(Context ctx, String name) {
		Theme t = current(ctx);
		int[] src = {t.blobs[0], t.blobs[1], t.blobs[2], t.accent};
		int h = (name == null) ? 0 : name.hashCode();
		float[] hsv = new float[3];
		Color.colorToHSV(src[Math.floorMod(h, src.length)] | 0xFF000000, hsv);
		hsv[0] = (hsv[0] + ((Math.floorMod(h >> 3, 5) - 2) * 9f) + 360f) % 360f; // aynı kaynaktan iki kişi ayrışsın
		if (hsv[1] > 0.08f) hsv[1] = Math.max(0.35f, Math.min(hsv[1], 0.75f)); // gri temalar gri kalır
		hsv[2] = Math.max(0.42f, Math.min(hsv[2], 0.66f));
		return Color.HSVToColor(hsv);
	}

	/** Merhaba Yolda dairesinin koyu dolgusu: vurgunun koyu tonları. */
	public static int[] signalDot(Context ctx) {
		int a = signal(ctx);
		return new int[]{calm(a, 0.9f, 0.32f), calm(a, 0.9f, 0.15f)};
	}

	/** Rengin saydamlığını ayarlar (0-1). */
	public static int alpha(int c, float a) {
		return (Math.round(a * 255) << 24) | (c & 0xFFFFFF);
	}

	/** Fermata "Yolda Cam" teması etkinse true: Yolda ekranları kendi zeminini çizmez, kökteki ortak zemin görünür. */
	public static volatile boolean glassActive;

	/** Yolda V2: alt / yan menü yok; ana ekran yığılmış kart destesi, sesli asistan ve geri düğmesi sol altta. */
	public static final boolean DECK = true;

	/**
	 * Üstte bırakılacak kamera çentiği payı. Telefondan ölçülür; araç ekranında çentik yoktur (telefonun piksel
	 * değeri araçta büyük bir boşluk açıyordu).
	 */
	public static int cutoutTop(Context ctx) {
		try {
			if (me.aap.fermata.ui.activity.MainActivityDelegate.get(ctx).isCarActivity()) return 0;
		} catch (Throwable ignore) {
		}
		return cutoutTopPx;
	}
	/** V2: sesli düğme ve yanındaki arama kutuları aynı boy ve aynı alt boşluk (tam aynı hizada). */
	public static final int VOICE_DP = 56;
	public static final int VOICE_BOTTOM_DP = 14;

	/** Ortak zemin çizilen kökler (telefon ve araç ekranı ayrı ayrı): tema değişince hepsi yenilenir. */
	private static final java.util.List<WeakReference<View>> backdropHosts = new java.util.ArrayList<>();

	private YoldaStyle() {
	}

	/** Otomatik tema: gündüz ve gece için ayrı tema, duruma göre kendiliğinden değişir. */
	public static final String PREF_AUTO = "theme_auto", PREF_DAY = "theme_day", PREF_NIGHT = "theme_night";
	/** Tema seçimini etkileyen ayarlar (değişince ekranlar yenilenir). */
	public static final java.util.Set<String> THEME_KEYS = java.util.Collections.unmodifiableSet(
			new java.util.HashSet<>(java.util.Arrays.asList("theme", "car_theme", PREF_AUTO, PREF_DAY, PREF_NIGHT, "card_colors",
					YoldaGlass.PREF, YoldaMetal.PREF_TONE, YoldaMetal.PREF_KIND, YoldaMetal.PREF_WAVES, YoldaMetal.PREF_GAUGE)));
	public static final int DEFAULT_DAY = 1, DEFAULT_NIGHT = 5; // Gece mavi / Asil
	/** Araç gece kipi (farlar / araç ışık algılayıcısı): araç ekranı açıkken o belirler. */
	private static volatile boolean carNight;
	private static volatile long carNightAt;

	static android.content.SharedPreferences prefs(Context ctx) {
		return ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
	}

	public static int index(Context ctx) {
		android.content.SharedPreferences p = prefs(ctx);
		if (p.getBoolean(PREF_AUTO, false)) {
			boolean night = isNight(ctx);
			return Math.floorMod(p.getInt(night ? PREF_NIGHT : PREF_DAY, night ? DEFAULT_NIGHT : DEFAULT_DAY), THEMES.length);
		}
		// Araç kendi son temasıyla açılır: telefonda seçilen tema Android Auto açılışını değiştirmesin
		if (isCar(ctx) && p.contains(PREF_CAR_THEME)) return Math.floorMod(p.getInt(PREF_CAR_THEME, 0), THEMES.length);
		return Math.floorMod(p.getInt("theme", 0), THEMES.length);
	}

	/** Araç ekranında en son seçilen tema (otomatik tema kapalıyken). */
	public static final String PREF_CAR_THEME = "car_theme";

	private static boolean isCar(Context ctx) {
		try {
			return me.aap.fermata.ui.activity.MainActivityDelegate.get(ctx).isCarActivity();
		} catch (Throwable ex) {
			return false;
		}
	}

	/** Araç ilk kez açılınca o anki temayı aracın teması olarak sakla: sonra telefonda değişse de araç aynı açılır. */
	public static void rememberCarTheme(Context ctx) {
		android.content.SharedPreferences p = prefs(ctx);
		if (!p.contains(PREF_CAR_THEME))
			p.edit().putInt(PREF_CAR_THEME, Math.floorMod(p.getInt("theme", 0), THEMES.length)).apply();
	}

	/** Tek tema kaydı: araçta aracın, telefonda telefonun anahtarına. */
	private static void putTheme(Context ctx, int i) {
		prefs(ctx).edit().putInt(isCar(ctx) ? PREF_CAR_THEME : "theme", Math.floorMod(i, THEMES.length)).apply();
	}

	public static boolean isAuto(Context ctx) {
		return prefs(ctx).getBoolean(PREF_AUTO, false);
	}

	public static void setAuto(Context ctx, boolean on) {
		android.content.SharedPreferences p = prefs(ctx);
		android.content.SharedPreferences.Editor e = p.edit().putBoolean(PREF_AUTO, on);
		if (on && !p.contains(PREF_DAY)) e.putInt(PREF_DAY, DEFAULT_DAY);
		if (on && !p.contains(PREF_NIGHT)) e.putInt(PREF_NIGHT, DEFAULT_NIGHT);
		e.apply();
	}

	public static int dayTheme(Context ctx) {
		return Math.floorMod(prefs(ctx).getInt(PREF_DAY, DEFAULT_DAY), THEMES.length);
	}

	public static int nightTheme(Context ctx) {
		return Math.floorMod(prefs(ctx).getInt(PREF_NIGHT, DEFAULT_NIGHT), THEMES.length);
	}

	public static void setDayTheme(Context ctx, int i) {
		prefs(ctx).edit().putInt(PREF_DAY, Math.floorMod(i, THEMES.length)).apply();
	}

	public static void setNightTheme(Context ctx, int i) {
		prefs(ctx).edit().putInt(PREF_NIGHT, Math.floorMod(i, THEMES.length)).apply();
	}

	/** Araç ekranı gece / gündüz kipini bildirir (Android Auto farlara göre değiştirir). */
	public static void setCarNight(boolean night) {
		carNight = night;
		carNightAt = android.os.SystemClock.elapsedRealtime();
	}

	/** Şu an gece mi: araç bağlıysa aracın kipi, değilse konuma göre güneşin batıp batmadığı. */
	public static boolean isNight(Context ctx) {
		if ((carNightAt != 0) && (android.os.SystemClock.elapsedRealtime() - carNightAt < 120_000)) return carNight;
		android.content.SharedPreferences p = prefs(ctx);
		return sunDown(System.currentTimeMillis(), p.getFloat("loc_lat", 39.9f), p.getFloat("loc_lon", 32.85f));
	}

	/** Güneş batmış mı (NOAA yaklaşık hesabı; dakika duyarlılığında yeterli). Varsayılan konum Ankara. */
	public static boolean sunDown(long utcMs, double lat, double lon) {
		java.util.Calendar c = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"));
		c.setTimeInMillis(utcMs);
		double g = 2 * Math.PI / 365 * (c.get(java.util.Calendar.DAY_OF_YEAR) - 1);
		double eq = 229.18 * (0.000075 + 0.001868 * Math.cos(g) - 0.032077 * Math.sin(g) - 0.014615 * Math.cos(2 * g)
				- 0.040849 * Math.sin(2 * g));
		double decl = 0.006918 - 0.399912 * Math.cos(g) + 0.070257 * Math.sin(g) - 0.006758 * Math.cos(2 * g)
				+ 0.000907 * Math.sin(2 * g) - 0.002697 * Math.cos(3 * g) + 0.00148 * Math.sin(3 * g);
		double la = Math.toRadians(lat);
		double x = Math.cos(Math.toRadians(90.833)) / (Math.cos(la) * Math.cos(decl)) - Math.tan(la) * Math.tan(decl);
		if (x >= 1) return true; // kutup gecesi
		if (x <= -1) return false; // kutup gündüzü
		double ha = Math.toDegrees(Math.acos(x));
		double rise = 720 - 4 * (lon + ha) - eq;
		double set = 720 - 4 * (lon - ha) - eq;
		double now = c.get(java.util.Calendar.HOUR_OF_DAY) * 60 + c.get(java.util.Calendar.MINUTE)
				+ c.get(java.util.Calendar.SECOND) / 60.0;
		// UTC dakikaları gün sınırını aşabilir: gün doğumundan itibaren geçen süreye göre karşılaştır
		double sinceRise = ((now - rise) % 1440 + 1440) % 1440;
		double dayLen = ((set - rise) % 1440 + 1440) % 1440;
		return sinceRise >= dayLen;
	}

	public static Theme current(Context ctx) {
		return YoldaMetal.on(ctx) ? YoldaMetal.theme(ctx) : THEMES[index(ctx)];
	}

	/** Sıradaki tema. Otomatikteyse şu anki dilimin (gündüz / gece) teması değişir. */
	/** Temayı seç: otomatikse şu anki dilimin (gündüz / gece) teması, değilse tek tema. */
	public static void setTheme(Context ctx, int i) {
		if (isAuto(ctx)) {
			if (isNight(ctx)) setNightTheme(ctx, i);
			else setDayTheme(ctx, i);
			return;
		}
		putTheme(ctx, i);
	}

	// ---- video kalitesi (veri kullanımı) ----

	/** Seçenekler: auto, 360, 480, 720, 1080. Varsayılan 480 (mobil veri dostu). */
	public static final String[] VIDEO_QUALITIES = {"360", "480", "720", "1080", "auto"};

	/** Uygulanan kalite: kullanıcının seçimi; mobil veri sınırı aşıkken (yalnız mobilde) 360p. */
	public static String videoQuality(Context ctx) {
		String q = chosenVideoQuality(ctx);
		try {
			if (me.aap.fermata.ui.fragment.YoldaData.lowered(ctx)) return "360";
		} catch (Throwable ignore) {
		}
		return q;
	}

	/** Kullanıcının seçtiği kalite (veri sınırı bunu değiştirmez). */
	public static String chosenVideoQuality(Context ctx) {
		return prefs(ctx).getString("video_quality", "480");
	}

	public static void putChosenVideoQuality(Context ctx, String q) {
		prefs(ctx).edit().putString("video_quality", q).apply();
	}

	/** Kullanıcı kaliteyi seçti: veri sınırı aşıksa ve 360p'den yükseğini seçtiyse bu ay kısıtı kaldırır. */
	public static void setVideoQuality(Context ctx, String q) {
		putChosenVideoQuality(ctx, q);
		try {
			if (!"360".equals(q) && me.aap.fermata.ui.fragment.YoldaData.limitReached(ctx)) {
				me.aap.fermata.ui.fragment.YoldaData.continueAnyway(ctx);
				me.aap.fermata.ui.fragment.YoldaLog.add("Veri: kalite elle " + videoQualityLabel(q) + " seçildi, sınırın 360p kısıtı bu ay kalktı");
			}
		} catch (Throwable ignore) {
		}
	}

	/** Son ölçülen oynayan video kalitesi (YouTube sayfası yazar; günlük ve test için), ölçülmediyse 0. */
	public static volatile int lastPlayingLines;
	/** Son kalite ölçümünün günlük satırı. */
	public static volatile String lastQualityNote = "";

	/** YouTube kalite seviyesinin satır sayısı: hd720 → 720, large → 480, medium → 360 (bilinmiyorsa 0). */
	public static int levelLines(String level) {
		if (level == null) return 0;
		return switch (level) {
			case "tiny" -> 144;
			case "small" -> 240;
			case "medium" -> 360;
			case "large" -> 480;
			case "hd720" -> 720;
			case "hd1080" -> 1080;
			case "hd1440" -> 1440;
			case "hd2160" -> 2160;
			case "highres" -> 4320;
			default -> 0;
		};
	}

	/**
	 * Sunulan seviyelerden istenene göre oynaması gereken: istenen ("720") ve altındaki en yükseği; "auto" ya da
	 * hiçbiri uymuyorsa null.
	 */
	@androidx.annotation.Nullable
	public static String expectedLevel(String[] levels, String want) {
		if ((levels == null) || "auto".equals(want)) return null;
		int max;
		try {
			max = Integer.parseInt(want);
		} catch (NumberFormatException ex) {
			return null;
		}
		String best = null;
		for (String l : levels) {
			int n = levelLines(l);
			if ((n > 0) && (n <= max) && ((best == null) || (n > levelLines(best)))) best = l;
		}
		return best;
	}

	/** Sıradaki kalite (çipe dokununca). */
	public static String nextVideoQuality(Context ctx) {
		String cur = videoQuality(ctx);
		int i = java.util.Arrays.asList(VIDEO_QUALITIES).indexOf(cur);
		String n = VIDEO_QUALITIES[(i + 1) % VIDEO_QUALITIES.length];
		setVideoQuality(ctx, n);
		return n;
	}

	/**
	 * Söylenen kalite: "720", "720p", "hd" → 720, "full hd" / "1080" / "en yüksek" → 1080, "düşük" → 360,
	 * "orta" / "normal" → 480, "otomatik" → auto; "artır" / "düşür" geçerli kalitenin bir üstü / altı.
	 * Anlaşılmazsa null.
	 */
	@androidx.annotation.Nullable
	public static String spokenVideoQuality(String s, String current) {
		String t = s.toLowerCase(new java.util.Locale("tr"));
		if (t.contains("1080") || t.contains("full") || t.contains("en yüksek") || t.contains("en iyi")) return "1080";
		if (t.contains("720") || t.matches(".*\\bhd\\b.*")) return "720";
		if (t.contains("480") || t.contains("orta") || t.contains("normal")) return "480";
		if (t.contains("360") || t.contains("en düşük") || t.contains("düşük")) return "360";
		if (t.contains("otomatik") || t.contains("oto")) return "auto";
		java.util.List<String> fixed = java.util.Arrays.asList("360", "480", "720", "1080");
		int i = fixed.indexOf(current);
		if (t.contains("artır") || t.contains("yükselt") || t.contains("yüksek")) return fixed.get(Math.min(3, (i < 0) ? 2 : i + 1));
		if (t.contains("düşür") || t.contains("azalt")) return fixed.get(Math.max(0, (i < 0) ? 1 : i - 1));
		return null;
	}

	public static String videoQualityLabel(String q) {
		return "auto".equals(q) ? "Otomatik" : (q + "p");
	}

	/** Bütün temaların adları ("gece, gece mavi, …"). */
	public static String names() {
		StringBuilder b = new StringBuilder();
		for (Theme t : THEMES) b.append((b.length() > 0) ? ", " : "").append(t.name.toLowerCase(new java.util.Locale("tr")));
		return b.toString();
	}

	/** Adıyla tema seç ("okyanus", "gece mavi"); bulunamazsa -1, bulunursa sırası. */
	public static int setByName(Context ctx, String spoken) {
		if (YoldaMetal.setByName(ctx, spoken)) return index(ctx);
		java.util.Locale tr = new java.util.Locale("tr");
		String q = spoken.toLowerCase(tr).trim();
		int best = -1;
		for (int i = 0; i < THEMES.length; i++) {
			String n = THEMES[i].name.toLowerCase(tr);
			if (n.equals(q)) {
				best = i;
				break;
			}
			if ((best < 0) && (n.startsWith(q) || q.startsWith(n))) best = i;
		}
		if (best < 0) return -1;
		if (YoldaMetal.on(ctx)) // renk teması istendi: metalden aynı ailenin camına dönülür
			YoldaGlass.setStyle(ctx, YoldaMetal.LENS.equals(YoldaMetal.kind(ctx)) ? YoldaGlass.LENS : YoldaGlass.LIQUID);
		if (isAuto(ctx)) {
			if (isNight(ctx)) setNightTheme(ctx, best);
			else setDayTheme(ctx, best);
		} else {
			putTheme(ctx, best);
		}
		return best;
	}

	public static void next(Context ctx) {
		if (YoldaMetal.on(ctx)) {
			YoldaMetal.setTone(ctx, YoldaMetal.toneIndex(ctx) + 1);
			return;
		}
		int n = Math.floorMod(index(ctx) + 1, THEMES.length);
		if (isAuto(ctx)) {
			if (isNight(ctx)) setNightTheme(ctx, n);
			else setDayTheme(ctx, n);
			return;
		}
		putTheme(ctx, n);
	}

	/** Tema adı ve otomatikse hangi dilimde olduğu: "Asil (gece, otomatik)". */
	public static String label(Context ctx) {
		if (YoldaMetal.on(ctx)) return YoldaMetal.label(ctx);
		String n = current(ctx).name;
		return isAuto(ctx) ? (n + " · otomatik " + (isNight(ctx) ? "gece" : "gündüz")) : n;
	}

	static float dp(Context ctx, float v) {
		return v * ctx.getResources().getDisplayMetrics().density;
	}

	// ---- cam yüzeyler ----

	/** Liquid Glass yüzey: berrak dolgu + üst ışık yansıması + ince parlak kenar. */
	public static Drawable glass(Context ctx, Theme t, float radiusDp) {
		return glass(ctx, radiusDp, 0x24FFFFFF, 0x12FFFFFF, 0x17FFFFFF, 0x33FFFFFF);
	}

	/** Vurgulu kutu (şartname: beyaz %12). */
	public static Drawable glassStrong(Context ctx, float radiusDp) {
		return glass(ctx, radiusDp, 0x2EFFFFFF, 0x1AFFFFFF, 0x1FFFFFFF, 0x40FFFFFF);
	}

	/** Birincil düğme: açık vurgu dolgu (#F5F7FF), üzerindeki ikon koyu (#0A0D18). */
	public static Drawable accentFill(Context ctx, float radiusDp) {
		GradientDrawable g = new GradientDrawable();
		g.setColor(YoldaGlass.primary(ctx, ACCENT));
		g.setCornerRadius(dp(ctx, radiusDp));
		return YoldaGlass.wrap(ctx, g);
	}

	/** {@link #accentFill} üstündeki yazı / simge rengi (Liquid'de dolgu renkli, yazı beyaz). */
	public static int onAccent(Context ctx) {
		return YoldaGlass.primaryInk(ctx, ON_ACCENT);
	}

	public static final int ACCENT = 0xFFF5F7FF;
	public static final int ON_ACCENT = 0xFF0A0D18;
	public static final int LIVE = 0xFFD93A3F;

	/** Alt menü ve mini oynatıcı için biraz daha belirgin cam. */
	public static Drawable pill(Context ctx, Theme t) {
		return glass(ctx, 999, 0x2EFFFFFF, 0x14FFFFFF, 0x1CFFFFFF, 0x40FFFFFF);
	}

	/** Dikey menü kipinde mi (araç): arama kutuları sesli düğme için sola boşluk bırakmaz. */
	public static volatile boolean railMode;

	/** Arama kutusunun soldan boşluğu (dp): telefonda sesli asistan düğmesinin sağında başlar. */
	/** Arama kutusunun sol boşluğu: araçta gövde zaten sol sütunun sağından başlıyor. */
	public static int searchLeft(Context ctx) {
		return sideRail(ctx) ? 16 : searchLeftDp(ctx);
	}

	/**
	 * Sesli ve ⌂ düğmeleri içeriğin solunda ayrı bir sütun mu: araçta ve yatay ekranda evet (gövde sağa kayar,
	 * düğmeler kanal kartlarının, menü satırlarının üstüne binmez). Dikey telefonda düğmeler içeriğin üstünde yüzer.
	 */
	public static boolean sideRail(Context ctx) {
		if (!DECK || v5(ctx)) return false;
		try {
			if (me.aap.fermata.ui.activity.MainActivityDelegate.get(ctx).isCarActivity()) return true;
		} catch (Throwable ignore) {
		}
		android.content.res.Configuration c = ctx.getResources().getConfiguration();
		return c.screenWidthDp > c.screenHeightDp;
	}

	/** Tüm sayfa başlıkları aynı ölçek (sp): araçta biraz küçük. */
	/**
	 * Açık / kapalı anahtarı: yuvarlak iz ve beyaz düğme; açıkken iz temanın vurgu renginde ve düğme sağda,
	 * kapalıyken soluk cam ve düğme solda. Yazı yok (yanındaki satır söyler); erişilebilirlik için açıklamalı.
	 */
	public static View toggleSwitch(Context ctx, boolean on, int accent0) {
		int accent = YoldaGlass.primary(ctx, accent0);
		float d = ctx.getResources().getDisplayMetrics().density;
		android.widget.FrameLayout track = new android.widget.FrameLayout(ctx);
		android.graphics.drawable.GradientDrawable tg = new android.graphics.drawable.GradientDrawable();
		tg.setCornerRadius(999 * d);
		tg.setColor(on ? accent : 0x26FFFFFF);
		tg.setStroke(Math.max(1, Math.round(d)), on ? 0x40FFFFFF : 0x59FFFFFF);
		YoldaGlass.paintSoft(track, tg);
		View knob = new View(ctx);
		android.graphics.drawable.GradientDrawable kg = new android.graphics.drawable.GradientDrawable();
		kg.setShape(android.graphics.drawable.GradientDrawable.OVAL);
		// Açık renkli vurguda (beyaza yakın tema) beyaz düğme kaybolmasın: koyu düğme
		boolean lightAccent = androidx.core.graphics.ColorUtils.calculateLuminance(accent) > 0.6;
		kg.setColor(on ? (lightAccent ? 0xFF1F2937 : 0xFFFFFFFF) : 0xFFCBD1DC);
		knob.setBackground(kg);
		knob.setElevation(2 * d);
		int k = Math.round(24 * d);
		android.widget.FrameLayout.LayoutParams lp = new android.widget.FrameLayout.LayoutParams(k, k,
				android.view.Gravity.CENTER_VERTICAL | (on ? android.view.Gravity.END : android.view.Gravity.START));
		lp.leftMargin = lp.rightMargin = Math.round(4 * d);
		track.addView(knob, lp);
		track.setContentDescription(on ? "açık" : "kapalı");
		return track;
	}

	public static int titleSp(Context ctx) {
		if (v5(ctx)) return 22; // v5 (tasarım): iç sayfa başlığı ölçülü; içerik alanı başlığa gitmesin
		try {
			if (me.aap.fermata.ui.activity.MainActivityDelegate.get(ctx).isCarActivity()) return 32;
		} catch (Throwable ignore) {
		}
		return 34;
	}

	/** Hafif dokunma titreşimi (sistemde dokunma geri bildirimi açıksa). */
	public static void haptic(@androidx.annotation.Nullable View v) {
		if (v == null) return;
		try {
			v.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY);
		} catch (Throwable ignore) {
		}
	}

	/**
	 * Kendini güncelleyen Türkçe tarih ("Perşembe, 12 Kasım"), telefonun dili ne olursa olsun. Birden çok biçim verilirse sığan ilk biçim kullanılır (ör. uzun "Cuma,
	 * 18 Aralık" sığmazsa "Cum 18 Ara", o da sığmazsa "18 Ara"; o da sığmazsa görünmez): araç ana ekranında "Cuma,…"
	 * diye kesiliyordu.
	 */
	public static android.widget.TextView turkishDate(Context ctx, String... patterns) {
		java.util.Locale tr = new java.util.Locale("tr", "TR");
		android.widget.TextView tv = new android.widget.TextView(ctx) {
			private final Runnable tick = new Runnable() {
				@Override
				public void run() {
					update();
					postDelayed(this, 30_000);
				}
			};

			private String fmt(String pattern) {
				String s = new java.text.SimpleDateFormat(pattern, tr).format(new java.util.Date());
				return s.isEmpty() ? s : (Character.toUpperCase(s.charAt(0)) + s.substring(1));
			}

			void update() {
				apply(getWidth(), isLaidOut());
			}

			// Ölçüm sırasında da seçilir: yalnız onSizeChanged'den sonra post edilen güncellemeye kalınca, yer
			// daraldığı anda bir kare (ve ekran görüntüsü) "19…" kalıyordu.
			@Override
			protected void onMeasure(int ws, int hs) {
				super.onMeasure(ws, hs);
				if ((patterns.length > 1) && (MeasureSpec.getMode(ws) != MeasureSpec.UNSPECIFIED)
						&& apply(MeasureSpec.getSize(ws), true)) super.onMeasure(ws, hs);
			}

			/** @return yazı değiştiyse true */
			boolean apply(int width, boolean measured) {
				int avail = width - getTotalPaddingLeft() - getTotalPaddingRight();
				String pick = fmt(patterns[0]);
				boolean fits = true;
				// yerleşmiş ama yeri sıfıra inmiş (yanındaki kutucuk tüm yeri almış) görünüm de "sığmıyor" sayılır;
				// yoksa genişliği birkaç piksel olan görünüm yalnız "…" gösterir
				if (measured && (width > 0) && (avail <= 0)) fits = false;
				else if (avail > 0) {
					fits = false;
					for (String p : patterns) {
						String s = fmt(p);
						pick = s;
						if (getPaint().measureText(s) <= avail) {
							fits = true;
							break;
						}
					}
				}
				boolean changed = !pick.contentEquals(getText());
				if (changed) setText(pick);
				// en kısa biçim de sığmıyorsa "19…" göstermek yerine görünmez (yeri korunur, düzen oynamaz)
				if (patterns.length > 1) setVisibility(fits ? VISIBLE : INVISIBLE);
				return changed;
			}

			@Override
			protected void onSizeChanged(int w, int h, int ow, int oh) {
				super.onSizeChanged(w, h, ow, oh);
				if ((patterns.length > 1) && (w != ow)) post(this::update);
			}

			@Override
			protected void onAttachedToWindow() {
				super.onAttachedToWindow();
				removeCallbacks(tick);
				tick.run();
			}

			@Override
			protected void onDetachedFromWindow() {
				removeCallbacks(tick);
				super.onDetachedFromWindow();
			}
		};
		tv.setSingleLine(true);
		tv.setEllipsize(android.text.TextUtils.TruncateAt.END);
		return tv;
	}

	/**
	 * Alttaki yüzen arama kutusu, sesli ve ⌂ düğmelerinin arkasında: içerik buraya doğru zemin rengine
	 * yumuşakça kaybolur (kanal adları kutunun altında karışık görünmesin).
	 */
	public static View bottomScrim(Context ctx, Theme t) {
		View v = new View(ctx);
		int c = t.bg1 | 0xFF000000;
		v.setBackground(YoldaGlass.lens(ctx) ? YoldaLens.fade(ctx.getResources().getDisplayMetrics().density)
				: new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
				new int[]{c & 0x00FFFFFF, (c & 0x00FFFFFF) | 0xCC000000, c}));
		v.setClickable(false);
		v.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
		return v;
	}

	public static android.widget.FrameLayout.LayoutParams bottomScrimLp(Context ctx) {
		return new android.widget.FrameLayout.LayoutParams(-1, Math.round(dp(ctx, VOICE_DP + VOICE_BOTTOM_DP + 46)),
				android.view.Gravity.BOTTOM);
	}

	/**
	 * Kısa bilgi: ekranın altında beliren yazı, ~1 sn sonra kendiliğinden kaybolur (onay kutusu yok).
	 * Tema değişince ekran yeniden kurulsa da görünsün diye etkinliğin kök görünümüne eklenir.
	 */
	/** Testler için: son gösterilen bilgi yazısı ve zamanı. */
	public static volatile String lastToast;
	public static volatile long lastToastAt;

	public static void toast(Context ctx, String text) {
		toast(ctx, text, Math.max(1000, text.length() * 50L)); // uzun yazı okunacak kadar kalsın
	}

	/** @param holdMs ekranda kalma süresi */
	public static void toast(Context ctx, String text, long holdMs) {
		// tema değişince ekran yeniden kuruluyor: yazı o bittikten sonra eklensin
		me.aap.utils.app.App.get().getHandler().postDelayed(() -> toastNow(ctx, text, holdMs, 0), 120);
	}

	/** Son bilgi yazısını gösteren ekran: arka plandan (hava uyarısı, servis) gelen yazı da ona düşer. */
	private static java.lang.ref.WeakReference<me.aap.fermata.ui.activity.MainActivityDelegate> lastHost =
			new java.lang.ref.WeakReference<>(null);

	public static void toastHost(me.aap.fermata.ui.activity.MainActivityDelegate a) {
		lastHost = new java.lang.ref.WeakReference<>(a);
	}

	/** Baştaki emoji atılır: camın kendi simgesi var, ikisi yan yana duruyordu. */
	static String plain(String text) {
		String s = text.replaceFirst("^[^\\p{L}\\p{N}“\"‘'(%+-]+", "");
		return s.isEmpty() ? text : s;
	}

	/** Kısa bildirimin üstüne düşmeyeceği görünüm (haritadaki radar mesafesi). */
	public static final String KEEP_CLEAR = "yolda_acik_kalsin";

	/** Kısa bildirim bunun üstüne düşecekse sağına, yer yoksa en alta geçer (haritadaki yeni yol / durak sorusunun düğmeleri). */
	public static final String KEEP_BESIDE = "yolda_yaninda";

	/** Sürüşteki dönüş kartı: genişte kısa bildirim onun yanında, yukarıda durur. */
	public static final String DRIVE_CARD = "yolda_donus_karti";

	/** Sürüşteki harita: kısa bildirim araç okunun üstüne düşmez. */
	public static final String DRIVE_MAP = "yolda_surus_haritasi";

	/** Kısa bildirimin simgesi: ne olduğu bir bakışta anlaşılsın. */
	@androidx.annotation.DrawableRes
	static int toastIcon(String text) {
		String s = text.toLowerCase(new java.util.Locale("tr"));
		if (s.contains("favori")) return me.aap.fermata.R.drawable.yi_star;
		if (s.contains("radar")) return me.aap.fermata.R.drawable.yi_radar;
		if (s.contains("indir")) return me.aap.fermata.R.drawable.yi_download;
		if (s.contains("park")) return me.aap.fermata.R.drawable.yi_parking;
		if (s.contains("internet") || s.contains("bağlantı")) return me.aap.fermata.R.drawable.yi_wifi;
		if (s.contains("kopyala") || s.contains("kaydedildi") || s.contains("eklendi") || s.contains("hazır") || s.contains("tamam")) return me.aap.fermata.R.drawable.yi_check;
		return me.aap.fermata.R.drawable.yi_info;
	}

	private static void toastNow(Context ctx0, String text, long holdMs, int waited) {
		try {
			boolean own = true;
			me.aap.fermata.ui.activity.MainActivityDelegate a;
			var df = (ctx0.getApplicationContext() == ctx0) ? null // uygulama bağlamında arama yapma (hata günlüğü basıyor)
					: me.aap.fermata.ui.activity.MainActivityDelegate.getActivityDelegate(ctx0);
			if ((df != null) && df.isDone() && !df.isFailed()) {
				a = df.peek();
				lastHost = new java.lang.ref.WeakReference<>(a);
			} else {
				a = lastHost.get(); // uygulama bağlamı (servis): açık ekran varsa ona
				if (a == null) return;
				own = false;
			}
			if (a == null) return;
			// kullanıcının dokunuşuna yanıt değilse sırasını bekler: ekranda uyarı ya da yeni çıkmış bir yazı varken binmesin
			if (!own && (waited < 40) && (YoldaAlertOverlay.isShown(a)
					|| (android.os.SystemClock.elapsedRealtime() - lastToastAt < 1500))) {
				me.aap.utils.app.App.get().getHandler().postDelayed(() -> toastNow(ctx0, text, holdMs, waited + 1), 500);
				return;
			}
			Context ctx = a.getContext();
			View host = a.findViewById(me.aap.fermata.R.id.main_activity);
			if (!(host instanceof androidx.constraintlayout.widget.ConstraintLayout cl)) return;
			android.widget.TextView t = new android.widget.TextView(ctx);
			t.setText(plain(text));
			t.setTextSize(16);
			t.setTextColor(0xFFFFFFFF);
			t.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
			t.setGravity(android.view.Gravity.CENTER);
			t.setMaxLines(2);
			float d = ctx.getResources().getDisplayMetrics().density;
			t.setPadding(Math.round(22 * d), Math.round(12 * d), Math.round(22 * d), Math.round(12 * d));
			t.setBackground(new YoldaFrost(ctx, signal(ctx), 28, 0f)); // uyarılarla aynı buzlu cam, renksiz
			android.graphics.drawable.Drawable ic = ctx.getDrawable(toastIcon(text));
			if (ic != null) {
				ic = ic.mutate();
				ic.setTint(signal(ctx));
				int is = Math.round(22 * d);
				ic.setBounds(0, 0, is, is);
				t.setCompoundDrawablesRelative(ic, null, null, null);
				t.setCompoundDrawablePadding(Math.round(10 * d));
				t.setPaddingRelative(Math.round(18 * d), Math.round(12 * d), Math.round(22 * d), Math.round(12 * d));
			}
			t.setElevation(60 * d);
			androidx.constraintlayout.widget.ConstraintLayout.LayoutParams lp =
					new androidx.constraintlayout.widget.ConstraintLayout.LayoutParams(-2, -2);
			lp.startToStart = lp.endToEnd = lp.bottomToBottom = androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.PARENT_ID;
			lp.constrainedWidth = true; // uzun yazı ekranın dışına taşmasın, ikinci satıra insin
			lp.leftMargin = lp.rightMargin = Math.round(16 * d);
			lp.bottomMargin = Math.round((VOICE_DP + VOICE_BOTTOM_DP + 16) * d);
			YoldaRail rail = v5(ctx) ? a.getYoldaRail() : null;
			View side = ((rail != null) && rail.isShown()) ? rail.getGlass() : null;
			if ((side != null) && (side.getWidth() > 0)) { // sol sütunun düğmelerine binmez: sayfanın ortasında, alt satırın hemen üstünde
				int[] p = new int[2], q = new int[2];
				side.getLocationOnScreen(p);
				cl.getLocationOnScreen(q);
				lp.leftMargin = Math.max(lp.leftMargin, p[0] + side.getWidth() - q[0] - cl.getPaddingLeft() + Math.round(16 * d));
				lp.bottomMargin = Math.round((INSET + YoldaRail.STRIP_DP + GAP) * d);
			}
			View keep = cl.findViewWithTag(KEEP_CLEAR);
			if ((keep != null) && keep.isShown() && (cl.getHeight() > 0)) { // dar ekranda radar mesafesinin üstüne düşüyordu: onun üstünde dursun
				int[] p = new int[2], q = new int[2];
				keep.getLocationOnScreen(p);
				cl.getLocationOnScreen(q);
				int top = p[1] - q[1], line = cl.getHeight() - cl.getPaddingBottom() - lp.bottomMargin;
				if ((top < line) && (top + keep.getHeight() > line - 48 * d)) lp.bottomMargin += line - top + Math.round(8 * d);
			}
			View turn = cl.findViewWithTag(DRIVE_CARD);
			boolean up = false;
			if ((turn != null) && turn.isShown() && (cl.getWidth() > cl.getHeight()) && (cl.getHeight() > 0)) { // altta tam araç okunun üstüne düşüyordu
				int[] p = new int[2], q = new int[2];
				turn.getLocationOnScreen(p);
				cl.getLocationOnScreen(q);
				int right = p[0] - q[0] + turn.getWidth();
				int end = cl.getWidth() - cl.getPaddingRight();
				if (end - right > 190 * d) {
					int top = p[1] - q[1] - cl.getPaddingTop();
					if ((keep != null) && keep.isShown()) { // sağ üstte radar mesafesi varsa onun soluna, sığmazsa altına
						keep.getLocationOnScreen(p);
						int from = p[0] - q[0], under = p[1] - q[1] + keep.getHeight();
						if ((from > right) && (under < cl.getHeight() / 2)) {
							if (from - right > 200 * d) lp.rightMargin = end - from + Math.round(8 * d);
							else top = Math.max(top, under - cl.getPaddingTop() + Math.round(8 * d));
						}
					}
					lp.bottomToBottom = androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.UNSET;
					lp.topToTop = androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.PARENT_ID;
					lp.topMargin = Math.max(0, top);
					lp.leftMargin = right - cl.getPaddingLeft() + Math.round(8 * d);
					t.setMaxLines(3);
					up = true;
				}
			}
			View by = up ? null : cl.findViewWithTag(KEEP_BESIDE);
			if ((by != null) && by.isShown() && (cl.getHeight() > 0)) {
				int[] p = new int[2], q = new int[2];
				by.getLocationOnScreen(p);
				cl.getLocationOnScreen(q);
				int right = p[0] - q[0] + by.getWidth(), line = cl.getHeight() - cl.getPaddingBottom() - lp.bottomMargin;
				if (p[1] - q[1] + by.getHeight() > line - 60 * d) {
					if (cl.getWidth() - right > 180 * d) {
						lp.leftMargin = right - cl.getPaddingLeft() + Math.round(8 * d);
						t.setMaxLines(3);
					} else lp.bottomMargin = Math.round(INSET * d); // yanında yer yok: en alta, sorunun düğmeleri açık kalsın
				}
			}
			float[] car = (!up && (turn != null) && turn.isShown() && (cl.findViewWithTag(DRIVE_MAP) instanceof YoldaMap map)) ? map.carAt() : null;
			if (car != null) { // dar ekranda yazı araç okuna denk geliyorsa: dönüş kartının altına, yer yoksa en alta
				int[] p = new int[2], q = new int[2];
				cl.findViewWithTag(DRIVE_MAP).getLocationOnScreen(p);
				cl.getLocationOnScreen(q);
				float cy = p[1] - q[1] + car[1], half = 24 * d;
				t.measure(View.MeasureSpec.makeMeasureSpec(Math.max(1, cl.getWidth() - cl.getPaddingLeft() - cl.getPaddingRight() - lp.leftMargin - lp.rightMargin),
						View.MeasureSpec.AT_MOST), View.MeasureSpec.UNSPECIFIED);
				int tall = t.getMeasuredHeight(), low = cl.getHeight() - cl.getPaddingBottom() - lp.bottomMargin;
				if ((low - tall < cy + half) && (low > cy - half)) {
					turn.getLocationOnScreen(p);
					int under = p[1] - q[1] + turn.getHeight() + Math.round(8 * d);
					if (under + tall <= cy - half) {
						lp.bottomToBottom = androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.UNSET;
						lp.topToTop = androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.PARENT_ID;
						lp.topMargin = Math.max(0, under - cl.getPaddingTop());
					} else lp.bottomMargin = Math.round(INSET * d);
				}
			}
			t.setTag("yolda_toast");
			for (int i = cl.getChildCount() - 1; i >= 0; i--) { // önceki yazı varsa hemen kalksın
				View c = cl.getChildAt(i);
				if ("yolda_toast".equals(c.getTag())) cl.removeView(c);
			}
			cl.addView(t, lp);
			t.setAlpha(0f);
			t.setTranslationY(12 * d);
			t.animate().alpha(1f).translationY(0).setDuration(150).start();
			// kalma süresi canlandırmaya bağlı değil: telefonda animasyonlar kapalıyken yazı görünmeden kayboluyordu
			t.postDelayed(() -> t.animate().alpha(0f).setDuration(220).withEndAction(() -> cl.removeView(t)).start(), 150 + holdMs);
			android.util.Log.i("Yolda", "Bilgi yazısı: " + text);
			lastToast = text;
			lastToastAt = android.os.SystemClock.elapsedRealtime();
		} catch (Throwable ex) {
			android.util.Log.i("Yolda", "Bilgi yazısı gösterilemedi: " + ex);
		}
	}

	/**
	 * Sol kabuğun (geri, ana sayfa, mikrofon) kenardan uzaklığı (dp): araç ekranında solda başka bir uygulamanın
	 * şeridi varsa kabuk onun altında kalmasın diye içeri alınır (Ayarlar → "Sol düğmelerin yeri").
	 */
	public static volatile int shellOffsetDp;
	public static final String PREF_SHELL_OFFSET = "shell_offset";
	public static final int[] SHELL_OFFSETS = {0, 40, 80};

	public static int shellOffset(android.content.Context c) {
		return c.getApplicationContext().getSharedPreferences(PREFS, android.content.Context.MODE_PRIVATE)
				.getInt(PREF_SHELL_OFFSET, 0);
	}

	/** Sıradaki uzaklık (0 → 40 → 80 → 0). */
	public static int nextShellOffset(int cur) {
		for (int i = 0; i < SHELL_OFFSETS.length; i++)
			if (SHELL_OFFSETS[i] == cur) return SHELL_OFFSETS[(i + 1) % SHELL_OFFSETS.length];
		return 0;
	}

	/**
	 * v5 düzeni açık mı: solda sabit sütun (YoldaRail), sağda tek çalışma alanı; kabuk (yüzen sesli / geri / ana
	 * sayfa düğmeleri) yok. Yatay ve en az 720 dp (araç ekranı). Her ekran kendi ölçüsüne bakar: önceden telefonla araç
	 * arasında ortak tutuluyordu, telefon dikeyde yenilenince araçta sayfaların soluna boşluk giriyor, navigasyon yarım
	 * açılıyordu (araç fotoğrafı, 27 Ara).
	 */
	public static boolean v5(Context ctx) {
		return glassActive && v5Wanted(ctx);
	}

	/** Arama kutusu başlıkta mı: araçta ve yatay telefonda altta yüzen kutu listeyi kapatıyor. */
	public static boolean searchOnTop(Context ctx, boolean car) {
		return car || v5Wanted(ctx) || ((widthDp(ctx) > heightDp(ctx)) && (heightDp(ctx) < 480));
	}

	/** Ekran v5 düzenine uygun mu (yatay, en az 720 dp genişlik). */
	public static boolean v5Wanted(Context ctx) {
		if (!DECK) return false;
		android.content.res.Configuration c = ctx.getResources().getConfiguration();
		if (c.screenWidthDp <= c.screenHeightDp) return false;
		if (c.screenWidthDp >= 720) return true;
		// araç ekranı (Android Auto) çoğu zaman 720 dp'den dar: orada da sabit sütun (yüzen kabuk karta biniyordu)
		try {
			// 540 dp sınırı bazı araç ekranlarında sütunu hiç göstermiyordu: 164 dp'lik sütunla içerik en az ~280 dp kalsın
			if (me.aap.fermata.ui.activity.MainActivityDelegate.get(ctx).isCarActivity()) return c.screenWidthDp >= 440;
		} catch (Throwable ignore) {
		}
		return false;
	}

	/** Dar ekranda iç sayfa: sabit sayfa çubuğu var, yüzen kabuk yok. */
	public static boolean pageBar(Context ctx) {
		try {
			return me.aap.fermata.ui.activity.MainActivityDelegate.get(ctx).yoldaPaged;
		} catch (Throwable ex) { // etkinlik dışı bağlam
			return false;
		}
	}

	/**
	 * Ana sayfada solda sayfa çubuğu olacak mı (yatay, geniş sütunsuz ekran). {@link #pageBar(Context)} ekran dönünce sayfa
	 * kurulduktan sonra güncellendiği için ana sayfa kararı ondan değil buradan alır.
	 */
	public static boolean homePageBar(Context ctx) {
		android.content.res.Configuration c = ctx.getResources().getConfiguration();
		return DECK && (c.screenWidthDp > c.screenHeightDp) && !v5Wanted(ctx);
	}

	public static int searchLeftDp(Context ctx) {
		if (v5(ctx)) return YoldaPane.SIDE;
		if (pageBar(ctx)) return 12; // v5 / sayfa çubuğu: kabuk yok, alanın kendi kenarı
		if (DECK) return 16 + shellOffsetDp + VOICE_DP + 12; // V2: sesli düğmenin sağında, aynı hizada (araçta gövde zaten kaydırılmış)
		return railMode ? 18 : 22; // sesli asistan artık alt menünün yanında
	}

	/** Menüde seçili düğme: düğmenin ortasında sabit boyutlu, yumuşak parlak cam (genişleyip uzamaz). */
	public static Drawable centeredHighlight(Context ctx, float wDp, float hDp, float radiusDp) {
		float d = ctx.getResources().getDisplayMetrics().density;
		final float w = wDp * d, h = hDp * d, r = radiusDp * d;
		return new Drawable() {
			private final android.graphics.Paint fill = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
			private final android.graphics.Paint edge = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
			private final android.graphics.RectF rect = new android.graphics.RectF();

			{
				edge.setStyle(android.graphics.Paint.Style.STROKE);
				edge.setStrokeWidth(Math.max(1f, d));
				edge.setColor(0x8CFFFFFF);
			}

			@Override
			public void draw(@androidx.annotation.NonNull android.graphics.Canvas c) {
				android.graphics.Rect b = getBounds();
				float cw = Math.min(w, b.width()), ch = Math.min(h, b.height());
				rect.set(b.exactCenterX() - cw / 2, b.exactCenterY() - ch / 2, b.exactCenterX() + cw / 2,
						b.exactCenterY() + ch / 2);
				fill.setShader(new android.graphics.LinearGradient(0, rect.top, 0, rect.bottom,
						0x40FFFFFF, 0x30FFFFFF, android.graphics.Shader.TileMode.CLAMP));
				edge.setShader(new android.graphics.LinearGradient(0, rect.top, 0, rect.bottom,
						0x80FFFFFF, 0x0FFFFFFF, android.graphics.Shader.TileMode.CLAMP));
				float rr = Math.min(r, ch / 2);
				c.drawRoundRect(rect, rr, rr, fill);
				c.drawRoundRect(rect, rr, rr, edge);
			}

			@Override
			public void setAlpha(int alpha) {
				fill.setAlpha(alpha);
			}

			@Override
			public void setColorFilter(@androidx.annotation.Nullable android.graphics.ColorFilter cf) {
				fill.setColorFilter(cf);
			}

			@Override
			public int getOpacity() {
				return android.graphics.PixelFormat.TRANSLUCENT;
			}
		};
	}

	/** Arka plan ışıltısının o anki rengi (sıvı cam kutular bu tona bürünür). */
	public static volatile int glowTint = 0xFF7C3AED;

	/**
	 * V2 sıvı cam kapsül (arama kutuları, tarayıcı adres kapsülü): koyu ama yarı saydam taban, ışıltının
	 * renginde ton, üstte sönen parıltı, ince parlak kenar; odaklanınca kenar vurgu renginde parlar.
	 * Gerçek bulanıklık yerine renk ve ışıkla taklit edilir (araçta akıcı kalsın).
	 */
	public static Drawable liquid(Context ctx, Theme t) {
		android.graphics.drawable.StateListDrawable s = new android.graphics.drawable.StateListDrawable();
		s.addState(new int[]{android.R.attr.state_focused}, liquidLayer(ctx, t, true));
		s.addState(new int[]{}, liquidLayer(ctx, t, false));
		return s;
	}

	private static Drawable liquidLayer(Context ctx, Theme t, boolean focused) {
		float r = dp(ctx, 999);
		int tint = glowTint;
		GradientDrawable base = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
				new int[]{(t.base & 0x00FFFFFF) | 0xA6000000, (t.base & 0x00FFFFFF) | 0xC7000000});
		base.setCornerRadius(r);
		GradientDrawable tone = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
				new int[]{(tint & 0x00FFFFFF) | 0x59000000, (tint & 0x00FFFFFF) | 0x1A000000});
		tone.setCornerRadius(r);
		GradientDrawable sheen = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
				new int[]{0x3DFFFFFF, 0x0DFFFFFF, 0x00FFFFFF});
		sheen.setCornerRadius(r);
		GradientDrawable rim = new GradientDrawable();
		rim.setCornerRadius(r);
		rim.setStroke(Math.max(1, Math.round(dp(ctx, focused ? 2 : 1))), focused ? (ACCENT & 0x00FFFFFF) | 0xE6000000 : 0x8CFFFFFF);
		if (YoldaGlass.liquid(ctx)) {
			if (!focused) rim.setStroke(0, 0);
			return new LayerDrawable(new Drawable[]{base, tone, YoldaGlass.wrap(ctx, rim)});
		}
		LayerDrawable l = new LayerDrawable(new Drawable[]{base, tone, sheen, rim});
		l.setLayerInset(2, 0, 0, 0, Math.round(dp(ctx, 22)));
		return l;
	}

	/** Arama kutusu: fazla saydam olmasın; koyu tema rengi dolgu, üstte cam parlaması, belirgin kenar. */
	public static Drawable searchField(Context ctx, Theme t) {
		if (DECK) return liquid(ctx, t);
		float r = dp(ctx, 999);
		GradientDrawable fill = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
				new int[]{(t.base & 0x00FFFFFF) | 0xEB000000, (t.base & 0x00FFFFFF) | 0xF5000000});
		fill.setCornerRadius(r);
		fill.setStroke(Math.max(1, Math.round(dp(ctx, 1))), 0x8CFFFFFF);
		return new android.graphics.drawable.LayerDrawable(new Drawable[]{fill,
				glass(ctx, 999, 0x2EFFFFFF, 0x0DFFFFFF, 0x14FFFFFF, 0x00FFFFFF)});
	}

	/** Seçili öğe (menüdeki aktif sekme, seçili çip): dolgun cam. */
	public static Drawable selected(Context ctx, float radiusDp) {
		return glass(ctx, radiusDp, 0x5CFFFFFF, 0x33FFFFFF, 0x40FFFFFF, 0x99FFFFFF);
	}

	private static Drawable glass(Context ctx, float radiusDp, int c1, int c2, int c3, int edge) {
		if (YoldaGlass.liquid(ctx)) return YoldaGlass.surface(ctx, current(ctx), radius(radiusDp), c1, c2, c3);
		float r = dp(ctx, radius(radiusDp));
		GradientDrawable fill = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{c1, c2, c3});
		fill.setCornerRadius(r);
		// Üst yarıda yumuşak ışık (camın üst kenarından düşen yansıma)
		GradientDrawable sheen = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
				new int[]{0x33FFFFFF, 0x00FFFFFF, 0x00FFFFFF});
		sheen.setCornerRadius(r);
		GradientDrawable border = new GradientDrawable();
		border.setColor(0x00000000);
		border.setCornerRadius(r);
		border.setStroke(Math.max(1, Math.round(dp(ctx, 1))), edge);
		return new LayerDrawable(new Drawable[]{fill, sheen, border});
	}

	/** Büyük vurgulu kart: temanın ilk iki ışığının geçişi + cam parıltısı. */
	public static Drawable hero(Context ctx, Theme t, float radiusDp) {
		float r = dp(ctx, radiusDp);
		GradientDrawable body = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{t.hero1, t.hero2});
		body.setCornerRadius(r);
		body.setStroke(Math.max(1, Math.round(dp(ctx, 1))), 0x73FFFFFF);
		GradientDrawable sheen = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
				new int[]{0x4DFFFFFF, 0x00FFFFFF, 0x00FFFFFF});
		sheen.setCornerRadius(r);
		if (YoldaGlass.liquid(ctx)) return YoldaGlass.wrap(ctx, body);
		return new LayerDrawable(new Drawable[]{body, sheen});
	}

	/** Uygulama simgesi zemini (iOS gibi yuvarlatılmış kare): renk geçişi + üst parlama + ince kenar. */
	public static Drawable appIcon(Context ctx, int c1, int c2, float radiusDp) {
		float r = dp(ctx, radiusDp);
		if (YoldaMetal.on(ctx) && (c1 != 0xFFFFFFFF)) { // bütün simge kutuları aynı metalden (beyaz marka kutusu kalır)
			YoldaMetal.Tone m = YoldaMetal.tone(ctx);
			c1 = m.lo();
			c2 = m.deep();
		}
		GradientDrawable body = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{c1, c2});
		body.setCornerRadius(r);
		GradientDrawable sheen = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
				new int[]{0x40FFFFFF, 0x00FFFFFF, 0x00FFFFFF});
		sheen.setCornerRadius(r);
		GradientDrawable border = new GradientDrawable();
		border.setColor(0x00000000);
		border.setCornerRadius(r);
		border.setStroke(Math.max(1, Math.round(dp(ctx, 1))), 0x66FFFFFF);
		return new LayerDrawable(new Drawable[]{body, sheen, border});
	}

	public static int onHero(Theme t) {
		return 0xFFFFFFFF;
	}

	public static int pastel(int i) {
		int[] c = {0xFFF4A7A7, 0xFFB8A9F5, 0xFF9ED9C5, 0xFF9CC9F5, 0xFFF6CFA0, 0xFFE9B3D6, 0xFFAFC0D9};
		return c[Math.floorMod(i, c.length)];
	}

	// ---- zemin ----

	/** Kök görünüme süzülen ışıklı zemini çizer (tüm uygulamanın arkası). */
	public static synchronized void applyBackdrop(View root) {
		backdropHosts.removeIf(r -> (r.get() == null) || (r.get() == root));
		backdropHosts.add(new WeakReference<>(root));
		YoldaSky.load(root.getContext());
		YoldaMotion.load(root.getContext());
		// V2: kart renginde ışıltılı zemin tüm ekranda (kenar payları dahil)
		root.setBackground(DECK ? glow(root.getContext()) : new BackdropDrawable(current(root.getContext())));
		YoldaLens.watch(root);
	}

	private static YoldaGlow glow(Context ctx) {
		if (YoldaWorld.on(ctx)) return new YoldaGlow(current(ctx), YoldaMetal.on(ctx) ? YoldaMetal.tone(ctx) : null, YoldaGlass.bend(ctx), YoldaMetal.waveGain(ctx), YoldaWorld.veil(ctx));
		boolean metal = YoldaMetal.on(ctx);
		if (metal || YoldaWorld.backed(ctx)) return new YoldaGlow(current(ctx), metal ? YoldaMetal.tone(ctx) : null,
				YoldaWorld.backed(ctx) ? YoldaMetal.waveGain(ctx) : 0f, YoldaGlass.bend(ctx));
		return new YoldaGlow(current(ctx), YoldaGlass.liquid(ctx), YoldaGlass.lens(ctx));
	}

	/** Zeminin üstünü bütünüyle harita kapladı / açtı. */
	public static void coverBackdrop(View root, boolean on) {
		if (root.getBackground() instanceof YoldaGlow g) g.cover(on);
	}

	/** Görünümün arkasındaki ortak zeminin kökü: aynı pencere, yoksa (açılan pencere) aynı ekran. */
	static synchronized View backdropFor(View v) {
		View same = null;
		for (WeakReference<View> r : backdropHosts) {
			View h = r.get();
			if ((h == null) || !h.isAttachedToWindow()) continue;
			if (h.getRootView() == v.getRootView()) return h;
			if ((h.getDisplay() != null) && (v.getDisplay() != null)
					&& (h.getDisplay().getDisplayId() == v.getDisplay().getDisplayId())) same = h;
		}
		return same;
	}

	/** Tema değişince ortak zemini yenile (önceden yalnız en son açılan ekranınki yenileniyordu). */
	public static synchronized void refreshBackdrop(Context ctx) {
		backdropHosts.removeIf(r -> r.get() == null);
		for (WeakReference<View> r : backdropHosts) {
			View v = r.get();
			if (v == null) continue;
			// her ekran kendi temasıyla (telefon ve araç ayrı temada olabilir); eski zeminin renkleri taşınmaz:
			// taşınınca Pano / Izgara / Panel'de tema değişse de arka plan eski renkte kalıyordu (deste kendi
			// kart rengini zaten yeniden verir)
			Theme th = current(v.getContext());
			v.setBackground(DECK ? glow(v.getContext()) : new BackdropDrawable(th));
		}
	}

	/** Hava değişince (ya da ayar) zemini yeniden çiz; sabit zeminde de yeni sahne görünsün. */
	public static synchronized void invalidateBackdrop() {
		backdropHosts.removeIf(r -> r.get() == null);
		for (WeakReference<View> r : backdropHosts) {
			View v = r.get();
			if ((v != null) && (v.getBackground() != null)) v.getBackground().invalidateSelf();
		}
	}

	/** Yolda ekranının zemini: ortak zemin varsa saydam, yoksa kendi ışıklı zemini. */
	public static void applyScreenBackground(FrameLayout root, Theme t) {
		if (glassActive) root.setBackground(null);
		else root.addView(new Backdrop(root.getContext(), t), 0, new FrameLayout.LayoutParams(-1, -1));
	}

	/** Duvar kâğıdı: taban + dört ışık; ışıklar çok yavaş süzülür. */
	static void drawLights(Canvas c, Theme t, Paint p, float w, float h, float s) {
		if (w <= 0 || h <= 0) return;
		c.drawColor(t.base);
		// Konum (genişlik/yükseklik oranı), yarıçap (genişliğe oranla), saydamlık — tasarım taslağıyla aynı
		float[][] pos = {{0.10f, 0.12f, 0.42f, 0.80f}, {0.88f, 0.18f, 0.44f, 0.73f},
				{0.62f, 0.92f, 0.50f, 0.67f}, {0.20f, 0.95f, 0.55f, 0.93f}};
		for (int i = 0; i < t.blobs.length && i < pos.length; i++) {
			float dx = (float) Math.sin(s * 0.06 + i * 2.1) * 0.05f * w;
			float dy = (float) Math.cos(s * 0.045 + i * 1.7) * 0.05f * h;
			float cx = pos[i][0] * w + dx, cy = pos[i][1] * h + dy, r = pos[i][2] * Math.max(w, h);
			int col = t.blobs[i];
			int a = Math.round(pos[i][3] * 255);
			p.setShader(new RadialGradient(cx, cy, r,
					new int[]{Color.argb(a, Color.red(col), Color.green(col), Color.blue(col)),
							Color.argb(0, Color.red(col), Color.green(col), Color.blue(col))},
					null, Shader.TileMode.CLAMP));
			c.drawCircle(cx, cy, r, p);
		}
	}

	/**
	 * Zemini bir kez yarım çözünürlükte bitmap'e çizer, sonra yalnız onu kopyalar. Işıklar zaten yumuşak
	 * geçişli olduğu için yarım çözünürlük fark edilmez; her karede gradyan hesaplanmaz → kasma yok.
	 */
	private static android.graphics.Bitmap render(Theme t, int w, int h) {
		int bw = Math.max(1, w / 2), bh = Math.max(1, h / 2);
		android.graphics.Bitmap bmp = android.graphics.Bitmap.createBitmap(bw, bh, android.graphics.Bitmap.Config.ARGB_8888);
		drawLights(new Canvas(bmp), t, new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG), bw, bh, 0f);
		return bmp;
	}

	/** Zemin (View olarak): Fermata teması Yolda Cam değilse Yolda ekranları bunu kendi arkasına koyar. */
	public static final class Backdrop extends View {
		private final Theme t;
		private final Paint fp = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.DITHER_FLAG);
		private android.graphics.Bitmap cache;
		private final Rect dst = new Rect();

		public Backdrop(Context ctx, Theme t) {
			super(ctx);
			this.t = t;
		}

		@Override
		protected void onDraw(Canvas c) {
			int w = getWidth(), h = getHeight();
			if (w <= 0 || h <= 0) return;
			if ((cache == null) || (cache.getWidth() != Math.max(1, w / 2)) || (cache.getHeight() != Math.max(1, h / 2)))
				cache = render(t, w, h);
			dst.set(0, 0, w, h);
			c.drawBitmap(cache, null, dst, fp);
		}
	}

	/** Zemin (arka plan olarak): boyut değişmedikçe yeniden çizilmez. */
	public static final class BackdropDrawable extends Drawable implements Runnable {
		private final Theme t;
		private final Paint fp = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.DITHER_FLAG);
		private android.graphics.Bitmap cache;

		BackdropDrawable(Theme t) {
			this.t = t;
		}

		@Override
		public void draw(Canvas c) {
			Rect b = getBounds();
			int w = b.width(), h = b.height();
			if (w <= 0 || h <= 0) return;
			if ((cache == null) || (cache.getWidth() != Math.max(1, w / 2)) || (cache.getHeight() != Math.max(1, h / 2)))
				cache = render(t, w, h);
			c.drawBitmap(cache, null, b, fp);
		}

		@Override
		public void run() {
			invalidateSelf();
		}

		@Override
		public void setAlpha(int alpha) {
		}

		@Override
		public void setColorFilter(android.graphics.ColorFilter cf) {
		}

		@Override
		public int getOpacity() {
			return PixelFormat.OPAQUE;
		}
	}

	// ---- duyarlı ölçüler: dar telefon / orta / geniş (araç) ekran ----
	public static int widthDp(android.content.Context c) {
		return c.getResources().getConfiguration().screenWidthDp;
	}

	public static int heightDp(android.content.Context c) {
		return c.getResources().getConfiguration().screenHeightDp;
	}

	/** Dikey telefon gibi dar ekran. */
	public static boolean compact(android.content.Context c) {
		return widthDp(c) < 600;
	}

	/** Araç ekranı gibi geniş ama alçak ekran. */
	public static boolean shortScreen(android.content.Context c) {
		return heightDp(c) < 520;
	}

	/**
	 * Sol sütunlu düzende (v5) bütün sayfaların ortak boşlukları (kullanıcı onayı 25 Ara): sütun → içerik 16, sağ kenar
	 * 24, üstte ve altta 12, alt çizgi "Merhaba Yolda" ile aynı, kart / düğme araları 10 dp. Kenarın bir kısmı çalışma alanının dış
	 * payı (BODY_*), kalan {@link #INSET} sayfanın iç payı (kartın ışıltısı alanın kenarında kesilmesin).
	 */
	public static final int INSET = 8, TOP = 12, GAP = 10, TITLE_ROW = 52, BODY_LEFT = 8, BODY_RIGHT = 16, BODY_BOTTOM = 4;

	/**
	 * Arama kutusu altta sabit olan sayfa: sol sütunlu düzende liste kutunun üstünde biter (kutunun arkasındaki karartma
	 * çalışma alanının kenarında koyu bir kutu gibi görünüyordu). Öteki düzenlerde false: karartma kullanılır.
	 */
	public static boolean endAbove(View scroll, int barDp) {
		Context c = scroll.getContext();
		if (!v5Wanted(c) || !(scroll.getLayoutParams() instanceof android.view.ViewGroup.MarginLayoutParams lp)) return false;
		lp.bottomMargin = Math.round((YoldaPane.SIDE + barDp + GAP) * c.getResources().getDisplayMetrics().density);
		scroll.setLayoutParams(lp);
		return true;
	}

	/** Sayfanın iç kenar payı: sol sütunlu düzende ortak, öteki düzenlerde verilen (dp). */
	public static int edge(android.content.Context c, int other) {
		return v5Wanted(c) ? YoldaPane.SIDE : other;
	}

	/** Kartlar / düğmeler arası: sol sütunlu düzende ortak, öteki düzenlerde verilen (dp). */
	public static int gap(android.content.Context c, int other) {
		return v5Wanted(c) ? GAP : other;
	}

	/** Sayfa yan boşluğu (dp). */
	public static int side(android.content.Context c) {
		if (v5Wanted(c)) return YoldaPane.SIDE;
		int w = widthDp(c);
		return (w < 600) ? 18 : (w < 900) ? 28 : 44;
	}

	/** Sayfa üst boşluğu (dp). */
	/** Tarayıcı üst çubuğu gizli mi (YouTube Music tam ekran açılır; "Tarayıcı" kartında çubuk görünür). */
	public static volatile boolean webNoToolbar;

	/** Yazı ölçeği: alçak geniş ekranda (araç, yatay telefon) yazılar daha küçük; yer kaplamasın. */
	/**
	 * Tasarım dili: yazı rengi tokenları (koyu cam zemin üstünde). Ana yazı tam beyaz; ikincil (alt satır,
	 * açıklama) %80; üçüncül (ipucu, saat) en az %65: araçta kısa bakışta okunur, soluk kalmaz.
	 */
	public static final int TEXT_1 = 0xFFFFFFFF, TEXT_2 = 0xCCFFFFFF, TEXT_3 = 0xA6FFFFFF;

	/** Tasarım dili: yazı ölçeği (sp). Bütün ekranların yazıları bu basamaklardan birine oturur. */
	public static final float[] TYPE_SCALE = {12, 13, 14, 15, 16, 17, 18, 20, 22, 24, 28, 34, 44, 56, 72};

	/**
	 * Verilen boyutu yazı ölçeğinin en yakın basamağına oturtur (eşitlikte küçüğe: dar düzenler taşmasın;
	 * 12'den küçük 12 olur, araçta okunsun). Ara değerler (19, 23, 26...) toplanır; görünüm tutarlı kalır.
	 */
	public static float type(float sp) {
		float best = TYPE_SCALE[0];
		for (float t : TYPE_SCALE) if (Math.abs(t - sp) < Math.abs(best - sp)) best = t;
		return (sp > TYPE_SCALE[TYPE_SCALE.length - 1]) ? sp : best;
	}

	/** Tasarım dili: köşe yarıçapı basamakları (dp); 30 ve üstü (hap / daire) olduğu gibi kalır. */
	public static float radius(float dp) {
		if (dp >= 30) return dp;
		float[] r = {8, 12, 16, 20, 24, 28};
		float best = r[0];
		for (float x : r) if (Math.abs(x - dp) < Math.abs(best - dp)) best = x;
		return best;
	}

	public static float textScale(android.content.Context c) {
		try { // Android Auto: yazılar biraz büyük ve net (önceden araçta küçültülüyordu, zor okunuyordu)
			if (me.aap.fermata.ui.activity.MainActivityDelegate.get(c).isCarActivity()) return 1.1f;
		} catch (Throwable ignore) {
		}
		if (shortScreen(c)) return 0.82f;
		return 1f;
	}

	/** Kamera çentiğinin üstten yüksekliği (px); tam ekran katmanlar içeriği bunun altına koyar. */
	public static volatile int cutoutTopPx;

	public static int top(android.content.Context c) {
		if (v5Wanted(c)) return 6; // sayfa ortak camın içinde
		return (compact(c) || shortScreen(c)) ? 16 : 28;
	}

	/** Alt menü + sesli asistan düğmesinin altında içerik kalmasın diye alt boşluk (dp). */
	public static int bottom(android.content.Context c) {
		if (v5(c)) return YoldaPane.SIDE;
		if (pageBar(c)) return 16; // sayfa çubuğu yanda / üstte: altta yüzen düğme yok (kurulumda içeriğe yer kalmıyordu)
		return 100; // v5: altta yüzen düğme / çubuk yok
	}

	// ---- menüler ve diyaloglar: koyu cam panel, büyük dokunma alanları ----

	/** Açılan menü / diyalog paneli: okunaklı olsun diye koyu, üstünde cam parlaması. */
	public static Drawable menuPanel(Context ctx) {
		Theme t = current(ctx);
		float d = ctx.getResources().getDisplayMetrics().density;
		android.graphics.drawable.GradientDrawable solid = new android.graphics.drawable.GradientDrawable();
		solid.setColor((t.base & 0x00FFFFFF) | 0xF2000000);
		solid.setCornerRadius(28 * d);
		if (!YoldaGlass.liquid(ctx)) solid.setStroke(Math.max(1, Math.round(d)), 0x40FFFFFF);
		return new android.graphics.drawable.LayerDrawable(new Drawable[]{solid, glass(ctx, t, 28)});
	}

	/** Basılı / seçili / odaklı satırda yumuşak cam hap, normalde saydam. */
	private static Drawable rowBackground(Context ctx) {
		float d = ctx.getResources().getDisplayMetrics().density;
		android.graphics.drawable.StateListDrawable sl = new android.graphics.drawable.StateListDrawable();
		int in = Math.round(2 * d);
		Drawable on = new android.graphics.drawable.InsetDrawable(selected(ctx, 18), in, in, in, in);
		sl.addState(new int[]{android.R.attr.state_pressed}, on);
		sl.addState(new int[]{android.R.attr.state_focused}, on);
		sl.addState(new int[]{android.R.attr.state_selected}, on);
		sl.addState(new int[]{}, new android.graphics.drawable.ColorDrawable(0));
		return sl;
	}

	public static void styleMenu(me.aap.utils.ui.menu.OverlayMenuView m) {
		if (!glassActive) return;
		Context ctx = m.getContext();
		float d = ctx.getResources().getDisplayMetrics().density;
		m.setBackground(menuPanel(ctx));
		m.setClipToOutline(true);
		m.setElevation(24 * d);
		int p = Math.round(10 * d);
		m.setPadding(p, p, p, p);
		int screenW = Math.round(widthDp(ctx) * d);
		m.setMinimumWidth(Math.min(Math.round(320 * d), screenW - Math.round(32 * d)));
		if (m.getLayoutParams() instanceof android.view.ViewGroup.MarginLayoutParams lp) {
			int mg = Math.round(16 * d);
			if (lp.leftMargin != mg) {
				lp.setMargins(mg, mg, mg, mg);
				m.setLayoutParams(lp);
			}
		}
		if (m.getChildCount() > 0) styleTree(ctx, m.getChildAt(0), d);
	}

	private static void styleTree(Context ctx, android.view.View v, float d) {
		if (v instanceof me.aap.utils.ui.menu.OverlayMenuItemView item) {
			item.setMinHeight(Math.round(56 * d));
			item.setGravity(android.view.Gravity.CENTER_VERTICAL | android.view.Gravity.START);
			item.setPadding(Math.round(18 * d), Math.round(6 * d), Math.round(18 * d), Math.round(6 * d));
			item.setCompoundDrawablePadding(Math.round(16 * d));
			item.setTextColor(0xFFFFFFFF);
			item.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 17);
			androidx.core.widget.TextViewCompat.setCompoundDrawableTintList(item,
					android.content.res.ColorStateList.valueOf(0xFFFFFFFF));
			item.setBackground(rowBackground(ctx));
			return;
		}
		if (v instanceof android.widget.EditText e) {
			e.setTextColor(0xFFFFFFFF);
			e.setHintTextColor(0x99FFFFFF);
			return;
		}
		if (v instanceof android.widget.Button b) {
			// Diyalog düğmeleri: büyük, yuvarlak cam
			b.setTextColor(0xFFFFFFFF);
			b.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 16);
			b.setAllCaps(false);
			b.setMinHeight(Math.round(52 * d));
			b.setMinWidth(Math.round(96 * d));
			b.setPadding(Math.round(20 * d), 0, Math.round(20 * d), 0);
			b.setBackground(new android.graphics.drawable.InsetDrawable(glass(ctx, current(ctx), 999),
					Math.round(4 * d)));
			return;
		}
		if (v instanceof android.widget.TextView t) {
			if (t.getId() == me.aap.utils.R.id.overlay_menu_title) {
				t.setTextColor(0xFFFFFFFF);
				t.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 19);
				t.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
			} else if (!(t instanceof android.widget.CompoundButton)) {
				t.setTextColor(0xF2FFFFFF);
			} else {
				t.setTextColor(0xFFFFFFFF);
				t.setMinHeight(Math.round(52 * d));
			}
			return;
		}
		if (v instanceof android.view.ViewGroup g) {
			for (int i = 0; i < g.getChildCount(); i++) styleTree(ctx, g.getChildAt(i), d);
		}
	}
}
