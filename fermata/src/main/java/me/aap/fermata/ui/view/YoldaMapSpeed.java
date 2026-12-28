package me.aap.fermata.ui.view;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.view.View;

import androidx.annotation.NonNull;

/**
 * Haritanın üstünde hız ve yolun hız sınırı (kullanıcı isteği 28 Ara): sol sütun görünmüyorken (tam ekran, dikey
 * telefon) ikisi de kayboluyordu. Camın üstünde solda hız, sağda levha; sınır bilinmiyorsa yalnız hız.
 */
@SuppressLint("ViewConstructor")
public final class YoldaMapSpeed extends View {
	private static final int RED = 0xFFE5342B, OVER = 0xFFFF6B5E;
	private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG), tx = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
	private final float d;
	private int speed = -1, limit;
	private boolean guess, over;

	public YoldaMapSpeed(Context ctx) {
		super(ctx);
		d = getResources().getDisplayMetrics().density;
		tx.setTextAlign(Paint.Align.CENTER);
		tx.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
		tx.setFontFeatureSettings("tnum");
	}

	/** {@code spd} &lt; 0: konum yok; {@code lim} ≤ 0: sınır bilinmiyor; {@code guess}: sınır yolun türünden tahmin. */
	public void set(int spd, int lim, boolean guess, boolean over) {
		if ((spd == speed) && (lim == limit) && (guess == this.guess) && (over == this.over)) return;
		boolean size = (lim > 0) != (limit > 0);
		speed = spd;
		limit = lim;
		this.guess = guess;
		this.over = over;
		setContentDescription(((spd < 0) ? "Hız bilinmiyor" : ("Hız " + spd)) + ((lim > 0) ? (", sınır " + lim + (guess ? ", tahmin" : "")) : ""));
		if (size) requestLayout();
		invalidate();
	}

	@Override
	protected void onMeasure(int w, int h) {
		setMeasuredDimension(Math.round(((limit > 0) ? 134 : 82) * d), Math.round(60 * d));
	}

	@Override
	protected void onDraw(@NonNull Canvas c) {
		float h = getHeight(), x = 41 * d;
		tx.setColor(over ? OVER : 0xFFFFFFFF);
		tx.setTextSize(27 * d);
		c.drawText((speed < 0) ? "—" : Integer.toString(speed), x, h / 2 + 5 * d, tx);
		tx.setColor(0xCCFFFFFF);
		tx.setTextSize(12 * d);
		c.drawText("km/s", x, h / 2 + 20 * d, tx);
		if (limit <= 0) return;
		float cx = getWidth() - 34 * d, cy = h / 2, r = 24 * d;
		p.setStyle(Paint.Style.FILL);
		p.setColor(0xFFFFFFFF);
		c.drawCircle(cx, cy, r, p);
		p.setStyle(Paint.Style.STROKE);
		p.setStrokeWidth(5 * d);
		p.setColor(guess ? YoldaStyle.alpha(RED, .5f) : RED);
		c.drawCircle(cx, cy, r - 2.5f * d, p);
		tx.setColor(0xFF101014);
		tx.setTextSize(((limit >= 100) ? 16.5f : 20) * d);
		c.drawText(Integer.toString(limit), cx, cy - (tx.ascent() + tx.descent()) / 2, tx);
	}
}
