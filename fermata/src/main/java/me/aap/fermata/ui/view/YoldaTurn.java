package me.aap.fermata.ui.view;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import me.aap.fermata.ui.fragment.YoldaRoute;

/** Dönüş oku (kendi çizimimiz): açıya göre kıvrılan kalın ok, dönel kavşakta çıkış numarası, varışta hedef damlası. */
public final class YoldaTurn extends Drawable {
	private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG), fill = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Path path = new Path(), head = new Path();
	private final RectF r = new RectF();
	private final YoldaRoute.Step step;

	public YoldaTurn(YoldaRoute.Step step, int color) {
		this.step = step;
		line.setStyle(Paint.Style.STROKE);
		line.setStrokeWidth(3.1f);
		line.setStrokeJoin(Paint.Join.ROUND);
		line.setStrokeCap(Paint.Cap.ROUND);
		line.setColor(color);
		fill.setColor(color);
		fill.setTextAlign(Paint.Align.CENTER);
		fill.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
	}

	private static String key;
	private static Bitmap last;

	/** Şerit ve kartlar için beyaz resmi (aynı dönüşte yeniden çizilmez). */
	public static synchronized Bitmap bitmap(Context ctx, YoldaRoute.Step s) {
		String k = s.angle() + "/" + s.exit() + "/" + s.arrive();
		if ((last != null) && k.equals(key)) return last;
		int px = Math.round(56 * ctx.getResources().getDisplayMetrics().density);
		Bitmap b = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888);
		YoldaTurn t = new YoldaTurn(s, 0xFFFFFFFF);
		t.setBounds(0, 0, px, px);
		t.draw(new Canvas(b));
		key = k;
		last = b;
		return b;
	}

	@Override
	public void draw(@NonNull Canvas c) {
		c.save();
		c.translate(getBounds().left, getBounds().top);
		c.scale(getBounds().width() / 24f, getBounds().height() / 24f); // 24 birimlik kutuda çizilir
		path.rewind();
		if (step.arrive() || step.stop()) {
			r.set(6, 3, 18, 15);
			path.arcTo(r, 145, 250, true);
			path.quadTo(14.5f, 18, 12, 21.5f);
			path.quadTo(9.5f, 18, 7.1f, 12.4f);
			path.close();
			path.addCircle(12, 9, 2.3f, Path.Direction.CW);
			path.setFillType(Path.FillType.EVEN_ODD);
			c.drawPath(path, fill);
			path.setFillType(Path.FillType.WINDING);
		} else if (step.exit() > 0) {
			c.drawCircle(11, 10.5f, 6, line);
			c.drawLine(11, 16.5f, 11, 22, line);
			fill.setTextSize(8);
			c.drawText(Integer.toString(step.exit()), 11, 13.4f, fill);
			tip(c, 17, 10.5f, 90, 22.5f, 10.5f);
		} else if (Math.abs(step.angle()) == 180) {
			path.moveTo(17, 21.5f);
			path.lineTo(17, 9);
			r.set(7, 4, 17, 14);
			path.arcTo(r, 0, -180);
			path.lineTo(7, 15);
			c.drawPath(path, line);
			head(c, 7, 20.5f, 180);
		} else {
			double a = Math.toRadians(step.angle());
			float sn = (float) Math.sin(a), cs = (float) Math.cos(a), x = 12 - sn * 5, y = (step.angle() == 0) ? 12 : (Math.abs(step.angle()) > 90) ? 8 : 10;
			float ex = x + sn * 9, ey = y - cs * 8;
			path.moveTo(x, 21.5f);
			path.lineTo(x, y + 3);
			path.quadTo(x, y, x + sn * 3, y - cs * 3);
			path.lineTo(ex, ey);
			c.drawPath(path, line);
			head(c, ex + sn * 4.5f, ey - cs * 4.5f, step.angle());
		}
		c.restore();
	}

	private void tip(Canvas c, float x, float y, float rot, float ex, float ey) {
		c.drawLine(x, y, ex - 3, ey, line);
		head(c, ex, ey, rot);
	}

	/** Ok başı: ucu verilen noktada. */
	private void head(Canvas c, float x, float y, float rot) {
		c.save();
		c.translate(x, y);
		c.rotate(rot);
		head.rewind();
		head.moveTo(0, 0);
		head.lineTo(5.2f, 7);
		head.lineTo(-5.2f, 7);
		head.close();
		c.drawPath(head, fill);
		c.restore();
	}

	@Override
	public void setAlpha(int a) {
		line.setAlpha(a);
		fill.setAlpha(a);
	}

	@Override
	public void setColorFilter(@Nullable ColorFilter f) {
		line.setColorFilter(f);
		fill.setColorFilter(f);
	}

	@Override
	public int getOpacity() {
		return PixelFormat.TRANSLUCENT;
	}
}
