package me.aap.fermata.ui.view;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BlendMode;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.Build;

import androidx.annotation.DrawableRes;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;

import me.aap.fermata.R;

/**
 * Oyundaki araba (oyunun modelinden çekildi, saydam; rengi {@link YoldaCarMix} ile): açılışta, ana ekranda, haritada,
 * bekleme saatinde ve kartlarda. Herkes Corolla kullanmıyor: Ayarlar'daki "Arabam" ile açılır, kapalı gelir; açıkken yerler
 * tek tek kapatılır. Kullanıcı kendi arabasını eklediyse ({@link YoldaOwnCar}) bütün yerlerde o çizilir.
 */
public final class YoldaCarArt {
	public static final int FRONT = 0, SIDE = 1, BACK = 2, HERO = 3, NIGHT = 4, TOP = 5, PROFILE = 6;
	/** Göründüğü yerler. */
	public static final int OPEN = 0, HOME = 1, MAP = 2, CARDS = 3, CLOCK = 4;

	/** Boyasız hâlleri ve gri katları; gece, öndeki arabanın yalnız kenar ışığı ve lambaları. */
	@DrawableRes
	private static final int[] RES = {R.drawable.yolda_araba_on, R.drawable.yolda_araba_yan, R.drawable.yolda_araba_arka, R.drawable.yolda_araba_hero,
			R.drawable.yolda_araba_hero, R.drawable.yolda_araba_ust, R.drawable.yolda_araba_profil};
	@DrawableRes
	private static final int[] MAPS = {R.drawable.yolda_araba_on_k, R.drawable.yolda_araba_yan_k, R.drawable.yolda_araba_arka_k, R.drawable.yolda_araba_hero_k,
			R.drawable.yolda_araba_hero_k, R.drawable.yolda_araba_ust_k, R.drawable.yolda_araba_profil_k};
	/** Corolla'nın resimlerinin boyu / eni: yerler buna göre ayrıldı. */
	private static final float[] SHAPE = {.477f, .369f, .717f, .572f, .572f, 1.706f, .292f};
	private static long retryAt;
	private static final Bitmap[] ART = new Bitmap[RES.length]; // en büyüğü ~2 MB; yalnız çizilince açılır
	private static final long[] KEY = new long[RES.length]; // hangi boya ve kenar ışığıyla kuruldu
	/** Boş plakanın köşeleri (resmin oranıyla; sol üstten saat yönünde); plakası görünmeyende null. */
	private static final float[] HERO_PLATE = {.7024f, .6074f, .8817f, .5911f, .8826f, .6719f, .7034f, .6918f};
	private static final float[][] PLATE = {
			{.0489f, .6203f, .1463f, .6529f, .1455f, .7280f, .0483f, .6918f},
			{.8735f, .6420f, .9212f, .6122f, .9220f, .6861f, .8743f, .7204f},
			{.3606f, .5671f, .6394f, .5671f, .6386f, .6476f, .3613f, .6476f}, HERO_PLATE, HERO_PLATE, null, null};
	/** Boyalar: adı, sahnedeki ve (düz ışıklı) kartlardaki rengi. */
	public static final String[] COLORS = {"Gri", "Beyaz", "Siyah", "Kırmızı", "Mavi"};
	private static final int[] PAINT = {0xFF8B9298, 0xFFE4E7E9, 0xFF0B0C0F, 0xFF7A0F18, 0xFF1F4F86}, FLAT = {0xFF737980, 0xFFDDE0E3, 0xFF0B0C0F, 0xFF7A0F18, 0xFF1F4F86};
	/** Renk düğmelerinde görünen hâli. */
	public static final int[] SWATCH = {0xFF8B9298, 0xFFE4E7E9, 0xFF0B0C0F, 0xFF8F1420, 0xFF1F4F86};
	private static final Paint P = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
	private static final Paint INK = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
	private static final Paint GLOW = new Paint(Paint.ANTI_ALIAS_FLAG);
	private static final RectF AT = new RectF();
	private static final Matrix M = new Matrix();
	private static final float[] FROM = {0, 0, 512, 0, 512, 112}, TO = new float[6];

	private static final String PREF = "my_car", PLATE_PREF = "my_car_plate", COLOR_PREF = "my_car_color", NO_PLATE = "34 YLD 210";
	private static final String[] KEYS = {"my_car_open", "my_car_home", "my_car_map", "my_car_cards", "my_car_clock"};
	private static volatile Boolean on;
	private static final Boolean[] PLACES = new Boolean[KEYS.length];
	private static volatile String plate;
	private static volatile int color = -1;

	static {
		INK.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
		INK.setTextAlign(Paint.Align.CENTER);
		if (Build.VERSION.SDK_INT >= 29) GLOW.setBlendMode(BlendMode.PLUS);
		else GLOW.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.ADD));
	}

	private YoldaCarArt() {
	}

	private static SharedPreferences prefs(Context ctx) {
		return ctx.getApplicationContext().getSharedPreferences(YoldaStyle.PREFS, Context.MODE_PRIVATE);
	}

	/** "Arabam" açık mı (her karede sorulur; diske bir kez bakılır). */
	public static boolean isOn(Context ctx) {
		Boolean o = on;
		if (o == null) on = o = prefs(ctx).getBoolean(PREF, false);
		return o;
	}

	/** Bu yerde görünsün mü. */
	public static boolean isOn(Context ctx, int place) {
		return isOn(ctx) && chosen(ctx, place);
	}

	/** Alt anahtar: "Arabam" açıkken bu yer seçili mi (varsayılan açık). */
	public static boolean chosen(Context ctx, int place) {
		Boolean o = PLACES[place];
		if (o == null) PLACES[place] = o = prefs(ctx).getBoolean(KEYS[place], (place != CLOCK) || prefs(ctx).getBoolean(KEYS[CARDS], true)); // saat önce kartlarla ortaktı
		return o;
	}

	public static void set(Context ctx, boolean v) {
		on = v;
		prefs(ctx).edit().putBoolean(PREF, v).apply();
		if (!v) drop(); // resimler bellekte kalmasın
	}

	public static void set(Context ctx, int place, boolean v) {
		PLACES[place] = v;
		prefs(ctx).edit().putBoolean(KEYS[place], v).apply();
	}

	static synchronized void drop() {
		java.util.Arrays.fill(ART, null);
		java.util.Arrays.fill(KEY, 0);
	}

	/** Çizilen, kullanıcının kendi arabası mı. */
	public static boolean own(Context ctx) {
		return YoldaOwnCar.active(ctx);
	}

	/** Seçili boya ({@link #COLORS} sırasıyla). */
	public static int color(Context ctx) {
		int c = color;
		if (c < 0) color = c = Math.max(0, Math.min(COLORS.length - 1, prefs(ctx).getInt(COLOR_PREF, 0)));
		return c;
	}

	public static void setColor(Context ctx, int c) {
		color = c;
		prefs(ctx).edit().putInt(COLOR_PREF, c).apply();
	}

	/** Boyanın web rengi (oyun ve atölye). */
	public static String hex(int c) {
		return String.format(java.util.Locale.ROOT, "%06x", FLAT[c] & 0xFFFFFF);
	}

	/** Kenar ışığı: temanın vurgusu, beyaza yakın (araba boyanmış gibi durmasın). */
	private static int rim(Context ctx) {
		return androidx.core.graphics.ColorUtils.blendARGB(YoldaKit.accent(ctx), 0xFFFFFFFF, .28f);
	}

	static YoldaCarMix.Look look(Context ctx, float light, float body, float edge) {
		return new YoldaCarMix.Look(PAINT[color(ctx)], rim(ctx), 3, light, body, edge);
	}

	/** Açılıştaki ve ana ekrandaki resimler arka planda hazırlansın: ilk çizimde ekran beklemesin. */
	public static void warm(Context ctx) {
		if (!isOn(ctx, HOME)) return;
		Context app = ctx.getApplicationContext();
		int key = rim(ctx); // tema ekranın bağlamından okunur
		Thread t = new Thread(() -> art(app, HERO, key), "yolda-araba");
		t.setPriority(Thread.NORM_PRIORITY - 1);
		t.start();
	}

	/** Oyunun garajında yazılan plaka (yalnız bu telefonda durur). */
	public static String plate(Context ctx) {
		String s = plate;
		if (s == null) plate = s = prefs(ctx).getString(PLATE_PREF, NO_PLATE);
		return s;
	}

	/** Yazılmış plaka; hiç yazılmadıysa boş. */
	public static String savedPlate(Context ctx) {
		return prefs(ctx).getString(PLATE_PREF, "");
	}

	public static void setPlate(Context ctx, @Nullable String s) {
		String t = (s == null) ? "" : s.trim();
		if (t.isEmpty() || (t.length() > 16)) t = NO_PLATE;
		if (t.equals(plate(ctx))) return;
		plate = t;
		prefs(ctx).edit().putString(PLATE_PREF, t).apply();
	}

	@VisibleForTesting
	public static void resetForTest(Context ctx) {
		SharedPreferences.Editor e = prefs(ctx).edit().remove(PREF).remove(PLATE_PREF).remove(COLOR_PREF);
		for (String k : KEYS) e.remove(k);
		e.commit();
		YoldaOwnCar.remove(ctx);
		on = null;
		plate = null;
		color = -1;
		java.util.Arrays.fill(PLACES, null);
	}

	@Nullable
	private static Bitmap art(Context ctx, int view) {
		return art(ctx, view, ((view == HERO) || (view == NIGHT)) ? rim(ctx) : 0);
	}

	@Nullable
	private static synchronized Bitmap art(Context ctx, int view, int rim) {
		boolean own = own(ctx);
		int c = own ? (YoldaOwnCar.color(ctx) + 101) : color(ctx);
		long key = ((long) c << 32) | (rim & 0xFFFFFFFFL);
		Bitmap b = ART[view];
		if ((b != null) && (KEY[view] == key)) return b;
		if ((b == null) && (KEY[view] == key) && (android.os.SystemClock.uptimeMillis() < retryAt)) return null; // bellek yetmedi: her karede denenmesin
		boolean night = view == NIGHT;
		if (own) b = YoldaOwnCar.bitmap(ctx, view, rim);
		else b = YoldaCarMix.mix(ctx, RES[view], MAPS[view], (rim == 0) ? new YoldaCarMix.Look(FLAT[c], 0, 1.4f, 1, 1, 0)
				: new YoldaCarMix.Look(PAINT[c], rim, 3, night ? .3f : 1, night ? .10f : 1, night ? .42f : 1));
		if (b != null) b.setHasMipMap(true); // küçük kutuda pürüzsüz küçülsün
		else retryAt = android.os.SystemClock.uptimeMillis() + 5000;
		KEY[view] = key;
		return ART[view] = b;
	}

	/** Ayarlar'daki seçim kutusunun küçük resmi; öteki araba da görünür, seçili olanın resimlerine dokunmaz. */
	@Nullable
	public static Bitmap thumb(Context ctx, boolean own) {
		Bitmap b = (own(ctx) == own) ? art(ctx, HERO) : own ? YoldaOwnCar.bitmap(ctx, HERO, rim(ctx))
				: YoldaCarMix.mix(ctx, RES[HERO], MAPS[HERO], look(ctx, 1, 1, 1));
		return (b == null) ? null : Bitmap.createScaledBitmap(b, 560, Math.max(1, 560 * b.getHeight() / b.getWidth()), true);
	}

	/** Boyu / eni (verilen ene göre kapladığı boy). */
	public static float ratio(Context ctx, int view) {
		Bitmap b = art(ctx, view);
		return (b == null) ? .5f : (fit(ctx, view, b) * b.getHeight() / b.getWidth());
	}

	/** Yüksek bir araba (minibüs, arazi aracı) yerinden taşmasın: verilen enin bu kadarını kullanır. */
	private static float fit(Context ctx, int view, Bitmap b) {
		return own(ctx) ? fit(view, (float) b.getHeight() / b.getWidth()) : 1;
	}

	static float fit(int view, float ratio) {
		return Math.min(1, SHAPE[view] * ((view == TOP) ? 1.25f : 1.12f) / ratio);
	}

	/** Araba ortası cx, gölgesinin altı bottom, eni width olacak biçimde plakasıyla çizilir. */
	public static void draw(Context ctx, Canvas c, int view, float cx, float bottom, float width, float alpha) {
		Bitmap b = art(ctx, view);
		if ((b == null) || (width <= 0) || (alpha <= 0)) return;
		width *= fit(ctx, view, b);
		float h = width * b.getHeight() / b.getWidth();
		AT.set(cx - width / 2, bottom - h, cx + width / 2, bottom);
		int a = Math.round(255 * Math.min(1, alpha));
		P.setAlpha(a);
		c.drawBitmap(b, null, AT, P);
		float[] q = own(ctx) ? null : PLATE[view];
		if (q != null) plate(ctx, c, q, AT.left, AT.top, width, h, (view == NIGHT) ? (a / 2) : a);
	}

	/** Plakanın yazısı; q: köşeleri, resmin oranıyla. */
	static void plate(Context ctx, Canvas c, float[] q, float left, float top, float width, float h, int alpha) {
		if ((alpha <= 0) || (width * (q[2] - q[0]) < 5)) return;
		for (int i = 0; i < 6; i += 2) {
			TO[i] = left + q[i] * width;
			TO[i + 1] = top + q[i + 1] * h;
		}
		if (!M.setPolyToPoly(FROM, 0, TO, 0, 3)) return;
		String s = plate(ctx);
		INK.setColor(0xFF11151A);
		INK.setAlpha(alpha);
		INK.setTextSize(92);
		float w = INK.measureText(s);
		if (w > 425) INK.setTextSize(92 * 425 / w);
		c.save();
		c.concat(M);
		c.drawText(s, 280, 57 - (INK.ascent() + INK.descent()) / 2, INK);
		c.restore();
	}

	private static final Paint RING = new Paint(Paint.ANTI_ALIAS_FLAG), FADE = new Paint();

	/** Sahnenin arabanın altına taşan payı (arabanın boyuyla). */
	static final float FOOT = .095f;

	/** Vitrin: arabanın altında temanın renginde ışıklı halka, zemine vuran ışık ve yansıma; üstünde araba, farları yanık. */
	static void podium(Context ctx, Canvas c, float cx, float bottom, float width, float alpha, float lights) {
		Bitmap b = art(ctx, HERO);
		if ((b == null) || (width <= 0) || (alpha <= 0)) return;
		float full = width;
		width *= fit(ctx, HERO, b);
		float h = width * b.getHeight() / b.getWidth(), d = ctx.getResources().getDisplayMetrics().density;
		int rim = rim(ctx);
		oval(c, cx, bottom - h * .34f, width * .74f, h * .62f, 0xFF000000, .42f * alpha); // manzara arabanın arkasında sakinleşsin
		oval(c, cx, bottom - h * .02f, width * .62f, h * .22f, rim, .34f * alpha);
		float l = cx - width * .51f, t = bottom - h * .275f, r = cx + width * .51f, g = bottom + h * .085f;
		RING.setStyle(Paint.Style.STROKE);
		for (int i = 0; i < 3; i++) { // ince çizgi, çevresinde ışıması; arkası sönük
			RING.setStrokeWidth(d * (i == 0 ? 9 : i == 1 ? 4.5f : 1.4f));
			int k = Math.round(255 * alpha * (i == 0 ? .08f : i == 1 ? .16f : .85f));
			RING.setShader(new android.graphics.LinearGradient(0, t, 0, g, new int[]{(rim & 0xFFFFFF) | ((k / 8) << 24), (rim & 0xFFFFFF) | ((k / 5) << 24), (rim & 0xFFFFFF) | (k << 24)},
					new float[]{0, .45f, 1}, Shader.TileMode.CLAMP));
			c.drawOval(l, t, r, g, RING);
		}
		RING.setShader(null);
		float axis = bottom - h * .1225f, deep = h * .34f; // yansıma
		c.saveLayer(cx - width / 2, axis, cx + width / 2, axis + deep, null);
		c.save();
		c.scale(1, -1, 0, axis);
		AT.set(cx - width / 2, bottom - h, cx + width / 2, bottom);
		P.setAlpha(Math.round(255 * .28f * alpha));
		c.drawBitmap(b, null, AT, P);
		c.restore();
		FADE.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));
		FADE.setShader(new android.graphics.LinearGradient(0, axis, 0, axis + deep, 0xFF000000, 0, Shader.TileMode.CLAMP));
		c.drawRect(cx - width / 2, axis, cx + width / 2, axis + deep, FADE);
		c.restore();
		draw(ctx, c, HERO, cx, bottom, full, alpha);
		headlights(ctx, c, HERO, cx, bottom, full, alpha * lights);
	}

	private static void oval(Canvas c, float x, float y, float rx, float ry, int color, float power) {
		int a = Math.round(255 * Math.min(1, power)), k = color & 0xFFFFFF;
		RING.setStyle(Paint.Style.FILL);
		RING.setShader(new RadialGradient(0, 0, 1, new int[]{(a << 24) | k, ((a / 3) << 24) | k, k}, new float[]{0, .55f, 1}, Shader.TileMode.CLAMP));
		c.save();
		c.translate(x, y);
		c.scale(rx, ry);
		c.drawCircle(0, 0, 1, RING);
		c.restore();
		RING.setShader(null);
	}

	private static RadialGradient white, red;

	/** Farın ya da stopun ışığı: arkadakini aydınlatan yumuşak daire. */
	public static void glow(Canvas c, float x, float y, float rx, float ry, boolean tail, float power) {
		if ((power <= .01f) || (rx <= 0) || (ry <= 0)) return;
		if (white == null) {
			white = new RadialGradient(0, 0, 1, new int[]{0xFFFFF4E4, 0x5CFFF4E4, 0x00FFF4E4}, new float[]{0, .24f, 1}, Shader.TileMode.CLAMP);
			red = new RadialGradient(0, 0, 1, new int[]{0xFFFF4632, 0x5CFF4632, 0x00FF4632}, new float[]{0, .30f, 1}, Shader.TileMode.CLAMP);
		}
		GLOW.setShader(tail ? red : white);
		GLOW.setAlpha(Math.round(255 * Math.min(1, power)));
		c.save();
		c.translate(x, y);
		c.scale(rx, ry);
		c.drawCircle(0, 0, 1, GLOW);
		c.restore();
	}

	/** Arabanın bu görünümde yanan farları; kendi arabasında işaretlediği yerlerden. */
	public static void headlights(Context ctx, Canvas c, int view, float cx, float bottom, float width, float power) {
		if (own(ctx)) {
			lamps(ctx, c, view, cx, bottom, width, false, power);
			return;
		}
		if ((view != HERO) && (view != NIGHT)) return; // ötekilerde ışığın yeri sahnenin kendisinde
		float ratio = ratio(ctx, view);
		float l = cx - width / 2, t = bottom - width * ratio, h = width * ratio;
		glow(c, l + width * .508f, t + h * .482f, width * .105f, width * .105f, false, power * .60f);
		glow(c, l + width * .958f, t + h * .470f, width * .045f, width * .045f, false, power * .40f);
		glow(c, l + width * .455f, t + h * .755f, width * .050f, width * .050f, false, power * .52f);
	}

	/** Kendi arabasında işaretlenen ışıklar: ne kadar karşıdan görünüyorsa o kadar parlak. */
	public static void lamps(Context ctx, Canvas c, int view, float cx, float bottom, float width, boolean tail, float power) {
		YoldaOwnCar.Info i = YoldaOwnCar.info(ctx);
		Bitmap b = art(ctx, view);
		if ((i == null) || (b == null)) return;
		width *= fit(ctx, view, b);
		float h = width * b.getHeight() / b.getWidth();
		float[] p = (tail ? i.stop() : i.far())[view];
		float r = (view == TOP) ? .24f : tail ? .16f : .105f;
		for (int k = 0; k + 2 < p.length; k += 3) {
			float q = width * r * (.55f + .45f * p[k + 2]);
			glow(c, cx - width / 2 + p[k] * width, bottom - h + p[k + 1] * h, q, q, tail, power * .62f * (.35f + .65f * p[k + 2]));
		}
	}

	/** Arkadan görünen arabanın sol ve sağ stopunun yeri (x, y, x, y); kendi arabasında işaretlediği yerler, hiç işaretlemediyse null. */
	@Nullable
	static float[] tailSpots(Context ctx, float cx, float bottom, float width, float[] out) {
		if (!own(ctx)) {
			float h = width * ratio(ctx, BACK);
			out[0] = cx - width * .306f;
			out[2] = cx + width * .306f;
			out[1] = out[3] = bottom - h * .512f;
			return out;
		}
		YoldaOwnCar.Info i = YoldaOwnCar.info(ctx);
		Bitmap b = art(ctx, BACK);
		if ((i == null) || (b == null) || (i.stop()[BACK].length < 3)) return null;
		width *= fit(ctx, BACK, b);
		return YoldaCarTrail.spots(i.stop()[BACK], cx, bottom, width, width * b.getHeight() / b.getWidth(), out);
	}

	/** Arkadan görünen arabanın (BACK) stop ışıkları ve yoldaki kızıllığı. */
	public static void taillights(Context ctx, Canvas c, float cx, float bottom, float width, float power) {
		float h = width * ratio(ctx, BACK);
		glow(c, cx, bottom - h * .02f, width * .72f, width * .16f, true, power * .42f);
		if (own(ctx)) {
			lamps(ctx, c, BACK, cx, bottom, width, true, power);
			return;
		}
		glow(c, cx - width * .29f, bottom - h * .515f, width * .17f, width * .15f, true, power * .60f);
		glow(c, cx + width * .29f, bottom - h * .515f, width * .17f, width * .15f, true, power * .60f);
	}
}
