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
 * Oyundaki arabanın gri hâli (oyunun modelinden çekildi, saydam): açılışta, ana ekranda, haritada, bekleme saatinde ve
 * kartlarda. Herkes Corolla kullanmıyor: Ayarlar'daki "Arabam" ile açılır, kapalı gelir; açıkken yerler tek tek kapatılır.
 */
public final class YoldaCarArt {
	public static final int FRONT = 0, SIDE = 1, BACK = 2, HERO = 3, NIGHT = 4, TOP = 5, PROFILE = 6;
	/** Göründüğü yerler. */
	public static final int OPEN = 0, HOME = 1, MAP = 2, CARDS = 3;

	@DrawableRes
	private static final int[] RES = {R.drawable.yolda_araba_on, R.drawable.yolda_araba_yan, R.drawable.yolda_araba_arka, R.drawable.yolda_araba_hero,
			R.drawable.yolda_araba_gece, R.drawable.yolda_araba_ust, R.drawable.yolda_araba_profil};
	private static final Bitmap[] ART = new Bitmap[RES.length]; // en büyüğü ~2 MB; yalnız çizilince açılır
	/** Boş plakanın köşeleri (resmin oranıyla; sol üstten saat yönünde); plakası görünmeyende null. */
	private static final float[][] PLATE = {
			{.0825f, .6200f, .1764f, .6527f, .1757f, .7277f, .0819f, .6915f},
			{.8735f, .6421f, .9212f, .6121f, .9220f, .6861f, .8743f, .7204f},
			{.3606f, .5671f, .6394f, .5671f, .6387f, .6476f, .3613f, .6476f},
			{.0972f, .6080f, .2346f, .6219f, .2335f, .7065f, .0961f, .6892f},
			{.0972f, .6080f, .2346f, .6219f, .2335f, .7065f, .0961f, .6892f}, null, null};
	private static final Paint P = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
	private static final Paint INK = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
	private static final Paint GLOW = new Paint(Paint.ANTI_ALIAS_FLAG);
	private static final RectF AT = new RectF();
	private static final Matrix M = new Matrix();
	private static final float[] FROM = {0, 0, 512, 0, 512, 112}, TO = new float[6];

	private static final String PREF = "my_car", PLATE_PREF = "my_car_plate", NO_PLATE = "34 YLD 210";
	private static final String[] KEYS = {"my_car_open", "my_car_home", "my_car_map", "my_car_cards"};
	private static volatile Boolean on;
	private static final Boolean[] PLACES = new Boolean[KEYS.length];
	private static volatile String plate;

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
		if (o == null) PLACES[place] = o = prefs(ctx).getBoolean(KEYS[place], true);
		return o;
	}

	public static void set(Context ctx, boolean v) {
		on = v;
		prefs(ctx).edit().putBoolean(PREF, v).apply();
		if (!v) for (int i = 0; i < ART.length; i++) ART[i] = null; // resimler bellekte kalmasın
	}

	public static void set(Context ctx, int place, boolean v) {
		PLACES[place] = v;
		prefs(ctx).edit().putBoolean(KEYS[place], v).apply();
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
		SharedPreferences.Editor e = prefs(ctx).edit().remove(PREF).remove(PLATE_PREF);
		for (String k : KEYS) e.remove(k);
		e.commit();
		on = null;
		plate = null;
		java.util.Arrays.fill(PLACES, null);
	}

	@Nullable
	private static Bitmap art(Context ctx, int view) {
		Bitmap b = ART[view];
		if (b != null) return b;
		BitmapFactory.Options o = new BitmapFactory.Options();
		o.inScaled = false;
		b = BitmapFactory.decodeResource(ctx.getResources(), RES[view], o);
		if (b != null) b.setHasMipMap(true); // küçük kutuda pürüzsüz küçülsün
		return ART[view] = b;
	}

	/** Boyu / eni. */
	public static float ratio(Context ctx, int view) {
		Bitmap b = art(ctx, view);
		return (b == null) ? .5f : ((float) b.getHeight() / b.getWidth());
	}

	/** Araba ortası cx, gölgesinin altı bottom, eni width olacak biçimde plakasıyla çizilir. */
	public static void draw(Context ctx, Canvas c, int view, float cx, float bottom, float width, float alpha) {
		Bitmap b = art(ctx, view);
		if ((b == null) || (width <= 0) || (alpha <= 0)) return;
		float h = width * b.getHeight() / b.getWidth();
		AT.set(cx - width / 2, bottom - h, cx + width / 2, bottom);
		int a = Math.round(255 * Math.min(1, alpha));
		P.setAlpha(a);
		c.drawBitmap(b, null, AT, P);
		float[] q = PLATE[view];
		if ((q == null) || (width * (q[2] - q[0]) < 5)) return;
		for (int i = 0; i < 6; i += 2) {
			TO[i] = AT.left + q[i] * width;
			TO[i + 1] = AT.top + q[i + 1] * h;
		}
		if (!M.setPolyToPoly(FROM, 0, TO, 0, 3)) return;
		String s = plate(ctx);
		INK.setColor(0xFF11151A);
		INK.setAlpha(a);
		INK.setTextSize(92);
		float w = INK.measureText(s);
		if (w > 425) INK.setTextSize(92 * 425 / w);
		c.save();
		c.concat(M);
		c.drawText(s, 280, 57 - (INK.ascent() + INK.descent()) / 2, INK);
		c.restore();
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

	/** Öndeki arabanın (HERO, NIGHT) far ve sis farı ışıkları. */
	static void headlights(Canvas c, float cx, float bottom, float width, float ratio, float power) {
		float l = cx - width / 2, t = bottom - width * ratio, h = width * ratio;
		glow(c, l + width * .395f, t + h * .47f, width * .10f, width * .10f, false, power * .62f);
		glow(c, l + width * .083f, t + h * .46f, width * .055f, width * .055f, false, power * .48f);
		glow(c, l + width * .450f, t + h * .755f, width * .055f, width * .055f, false, power * .52f);
	}

	/** Arkadan görünen arabanın stop ışıkları ve yoldaki kızıllığı. */
	static void taillights(Canvas c, float cx, float bottom, float width, float ratio, float power) {
		float h = width * ratio;
		glow(c, cx, bottom - h * .02f, width * .72f, width * .16f, true, power * .42f);
		glow(c, cx - width * .29f, bottom - h * .515f, width * .17f, width * .15f, true, power * .60f);
		glow(c, cx + width * .29f, bottom - h * .515f, width * .17f, width * .15f, true, power * .60f);
	}
}
