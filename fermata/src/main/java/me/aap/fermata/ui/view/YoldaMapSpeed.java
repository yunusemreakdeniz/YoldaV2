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
 * telefon) ikisi de kayboluyordu. Camın üstünde solda hız, sağda levha; sınır bilinmiyorsa yalnız hız. Ortalama hız
 * denetiminde en sağa o ana kadarki ortalama eklenir (31 Ara).
 */
@SuppressLint("ViewConstructor")
public final class YoldaMapSpeed extends View {
	private static final int RED = 0xFFE5342B, OVER = 0xFFFF6B5E;
	private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG), tx = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
	private final float d;
	private int speed = -1, limit;
	private boolean guess, over, avgOver;
	private int avg = -2;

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
		say();
		if (size) requestLayout();
		invalidate();
	}

	private void say() {
		setContentDescription(((speed < 0) ? "Hız bilinmiyor" : ("Hız " + speed)) + ((limit > 0) ? (", sınır " + limit + (guess ? ", tahmin" : "")) : "")
				+ ((avg >= 0) ? (", ortalama " + avg) : ""));
	}

	/** Ortalama hız denetimi: -2 denetim yok, -1 başladı ama henüz belli değil. */
	public void average(int km, boolean over) {
		if ((km == avg) && (over == avgOver)) return;
		boolean size = (km == -2) != (avg == -2);
		avg = km;
		avgOver = over;
		say();
		if (size) requestLayout();
		invalidate();
	}

	/** Ortalama da yazıyor: kutu geniş. */
	public boolean isLong() {
		return avg != -2;
	}

	private float base() {
		return ((limit > 0) ? 134 : 82) * d;
	}

	@Override
	protected void onMeasure(int w, int h) {
		setMeasuredDimension(Math.round(base() + ((avg == -2) ? 0 : 70 * d)), Math.round(60 * d));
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
		if (avg != -2) {
			float ax = base() + 28 * d;
			p.setStyle(Paint.Style.FILL);
			p.setColor(0x40FFFFFF);
			c.drawRect(base() - 5 * d, h / 2 - 16 * d, base() - 4 * d, h / 2 + 16 * d, p);
			tx.setColor(avgOver ? OVER : 0xFFFFFFFF);
			tx.setTextSize(24 * d);
			c.drawText((avg < 0) ? "…" : Integer.toString(avg), ax, h / 2 + 4 * d, tx);
			tx.setColor(0xCCFFFFFF);
			tx.setTextSize(12 * d);
			c.drawText("ortalama", ax, h / 2 + 20 * d, tx);
		}
		if (limit <= 0) return;
		float cx = base() - 34 * d, cy = h / 2, r = 24 * d;
		p.setStyle(Paint.Style.FILL);
		p.setColor(0xFFFFFFFF);
		c.drawCircle(cx, cy, r, p);
		p.setStyle(Paint.Style.STROKE);
		p.setStrokeWidth(5 * d);
		p.setColor(guess ? YoldaStyle.alpha(RED, .5f) : RED);
		c.drawCircle(cx, cy, r - 2.5f * d, p);
		tx.setColor(0xFF101014);
		tx.setTextSize(48 * YoldaSign.digits((limit >= 100) ? 3 : 2) * d);
		c.drawText(Integer.toString(limit), cx, cy - (tx.ascent() + tx.descent()) / 2, tx);
	}
}
