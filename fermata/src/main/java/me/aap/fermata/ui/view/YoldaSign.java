package me.aap.fermata.ui.view;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Hız sınırı levhası: kırmızı kenar ve rakam her ekranda aynı oranda (kullanıcı 1 Oca: "oranları da net yapalım"). Önceden
 * her yerin kenarı ve yazısı ayrı dp ile veriliyordu: kenar çapın %9'u ile %13'ü, rakam %32'si ile %42'si arasında değişiyordu.
 */
public final class YoldaSign extends Drawable {
	/** Çapa oranla: kenar, iki haneli ve üç haneli rakamın boyu. Gösterge ({@link YoldaGauge}) ve harita da bunları kullanır. */
	static final float EDGE = .105f, TWO = .43f, THREE = .34f;
	static final int RED = 0xFFE53935;
	private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

	private YoldaSign() {
	}

	/** Rakamın çapa oranı. */
	static float digits(int length) {
		return (length > 2) ? THREE : TWO;
	}

	/** Yazıyı levhaya çevirir; ölçüsü yerleşimdeki genişliğidir. */
	public static void on(TextView v) {
		v.setBackground(new YoldaSign());
		v.setGravity(Gravity.CENTER);
		v.setTextColor(0xFF111111);
		v.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
		v.setIncludeFontPadding(false);
		v.setPadding(0, 0, 0, 0);
		v.setShadowLayer(2 * v.getResources().getDisplayMetrics().density, 0, 0, 0); // gölge rakamı bulandırıyordu; saydamı kesilmeyi önler
	}

	/** Rakamı levhanın çapına göre boyar: yazı değişince çağrılır. {@code size}: çap (px). */
	public static void fit(TextView v, int size) {
		if (size <= 0) return;
		float px = size * digits(v.length());
		if (Math.abs(v.getTextSize() - px) > .5f) v.setTextSize(TypedValue.COMPLEX_UNIT_PX, px);
	}

	public static void fit(TextView v) {
		ViewGroup.LayoutParams l = v.getLayoutParams();
		fit(v, ((l != null) && (l.width > 0)) ? l.width : v.getWidth());
	}

	@Override
	public void draw(@NonNull Canvas c) {
		Rect b = getBounds();
		float s = Math.min(b.width(), b.height()), x = b.exactCenterX(), y = b.exactCenterY(), w = s * EDGE;
		p.setColor(RED);
		c.drawCircle(x, y, s / 2, p);
		p.setColor(0xFFFFFFFF);
		c.drawCircle(x, y, s / 2 - w, p);
	}

	@Override
	public void setAlpha(int a) {
	}

	@Override
	public void setColorFilter(@Nullable ColorFilter cf) {
	}

	@Override
	public int getOpacity() {
		return PixelFormat.TRANSLUCENT;
	}
}
