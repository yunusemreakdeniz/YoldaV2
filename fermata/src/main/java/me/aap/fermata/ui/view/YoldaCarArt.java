package me.aap.fermata.ui.view;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;

import androidx.annotation.DrawableRes;
import androidx.annotation.Nullable;

import me.aap.fermata.R;

/** Oyundaki arabanın gri hâli: Sürüş ve Yolculuklar kartlarının sahnesinde durur (oyunun modelinden çekildi, saydam). */
final class YoldaCarArt {
	static final int FRONT = 0, SIDE = 1, BACK = 2;
	@DrawableRes
	private static final int[] RES = {R.drawable.yolda_araba_on, R.drawable.yolda_araba_yan, R.drawable.yolda_araba_arka};
	private static final Bitmap[] ART = new Bitmap[RES.length]; // üçü birlikte ~2 MB; ilk çizimde açılır
	private static final Paint P = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
	private static final RectF AT = new RectF();

	private YoldaCarArt() {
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
