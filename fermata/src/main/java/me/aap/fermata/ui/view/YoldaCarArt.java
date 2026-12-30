package me.aap.fermata.ui.view;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;

import androidx.annotation.DrawableRes;
import androidx.annotation.Nullable;

import me.aap.fermata.R;

/**
 * Oyundaki arabanın gri hâli: Sürüş, Yolculuklar ve Oyun kartlarının sahnesinde durur (oyunun modelinden çekildi, saydam).
 * Herkes Corolla kullanmıyor: Ayarlar'daki "Arabam" ile açılır, kapalı gelir.
 */
public final class YoldaCarArt {
	static final int FRONT = 0, SIDE = 1, BACK = 2;
	@DrawableRes
	private static final int[] RES = {R.drawable.yolda_araba_on, R.drawable.yolda_araba_yan, R.drawable.yolda_araba_arka};
	private static final Bitmap[] ART = new Bitmap[RES.length]; // üçü birlikte ~2 MB; ilk çizimde açılır
	private static final Paint P = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
	private static final RectF AT = new RectF();

	private static final String PREF = "my_car";
	private static volatile Boolean on;

	private YoldaCarArt() {
	}

	private static SharedPreferences prefs(Context ctx) {
		return ctx.getApplicationContext().getSharedPreferences(YoldaStyle.PREFS, Context.MODE_PRIVATE);
	}

	/** Kartlarda araba görünsün mü (her karede sorulur; diske bir kez bakılır). */
	public static boolean isOn(Context ctx) {
		Boolean o = on;
		if (o == null) on = o = prefs(ctx).getBoolean(PREF, false);
		return o;
	}

	public static void set(Context ctx, boolean v) {
		on = v;
		prefs(ctx).edit().putBoolean(PREF, v).apply();
		if (!v) for (int i = 0; i < ART.length; i++) ART[i] = null; // resimler bellekte kalmasın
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

	/** Araba ortası cx, gölgesinin altı bottom, eni width olacak biçimde çizilir. */
	static void draw(Context ctx, Canvas c, int view, float cx, float bottom, float width, float alpha) {
		Bitmap b = art(ctx, view);
		if ((b == null) || (width <= 0)) return;
		AT.set(cx - width / 2, bottom - width * b.getHeight() / b.getWidth(), cx + width / 2, bottom);
		P.setAlpha(Math.round(255 * Math.max(0, Math.min(1, alpha))));
		c.drawBitmap(b, null, AT, P);
	}
}
