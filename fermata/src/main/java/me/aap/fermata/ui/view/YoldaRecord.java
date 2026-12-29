package me.aap.fermata.ui.view;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.os.SystemClock;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Liquid Metal'in plağı: ortasında çalan şarkının kapağı, oluklarında ışık, çevresinde sesle uzayan çizgiler. Çalarken
 * döner, durunca yavaşlayarak durur ve iğne kalkar. Görünmezken ya da animasyonlar kapalıyken kare harcamaz.
 */
@SuppressLint("ViewConstructor")
public final class YoldaRecord extends View {
	private static final int TICKS = 72;
	private final YoldaMetal.Tone t;
	private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG), art = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG),
			rim = new Paint(Paint.ANTI_ALIAS_FLAG), sheen = new Paint(Paint.ANTI_ALIAS_FLAG), glow = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Matrix m = new Matrix();
	private final Path note = new Path();
	private final float[] lines = new float[TICKS * 4];
	private final boolean car;
	@Nullable
	private YoldaArt.Art cover;
	private float cx, cy, r, turn, speed, arm, level;
	private long last;
	private boolean mine = true;

	public YoldaRecord(Context ctx, boolean car) {
		super(ctx);
		this.car = car;
		t = YoldaMetal.tone(ctx);
		p.setStrokeCap(Paint.Cap.ROUND);
		setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
	}

	/** Kapak (yoksa ortada metal etiket). */
	public void set(@Nullable YoldaArt.Art a) {
		if (java.util.Objects.equals(a, cover)) return;
		cover = a;
		art.setShader((a == null) ? null : new BitmapShader(a.bmp(), Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));
		invalidate();
	}

	/** Çalan bu plak mı (kart başka bir şarkıyı gösteriyorsa dönmesin). */
	public void setLive(boolean on) {
		if (mine == on) return;
		mine = on;
		invalidate();
	}

	public boolean spinning() {
		return speed > 0.05f;
	}

	@Override
	protected void onSizeChanged(int w, int h, int ow, int oh) {
		r = Math.min(w / 2.62f, h / 2.42f); // çizgiler, kol ve parıltı içeride kalsın
		cx = w / 2f;
		cy = h / 2f;
		if (r <= 0) return;
		rim.setStyle(Paint.Style.STROKE);
		rim.setShader(YoldaMetal.turned(t, cx, cy));
		int w1 = 0x00FFFFFF, w2 = 0x2EFFFFFF;
		sheen.setShader(new SweepGradient(cx, cy, new int[]{w1, w2, w1, w1, w1, w2, w1, w1, w1},
				new float[]{0f, .08f, .17f, .3f, .5f, .58f, .67f, .8f, 1f}));
		glow.setShader(new RadialGradient(cx, cy, r * 1.2f, new int[]{YoldaStyle.alpha(t.lo(), .75f), YoldaStyle.alpha(t.lo(), .45f),
				YoldaStyle.alpha(t.lo(), 0f)}, new float[]{0f, .72f, 1f}, Shader.TileMode.CLAMP));
	}

	@Override
	protected void onDraw(@NonNull Canvas c) {
		if (r <= 4) return;
		long now = SystemClock.uptimeMillis();
		float dt = Math.max(0f, Math.min(0.1f, (now - last) / 1000f));
		last = now;
		boolean motion = !YoldaMotion.still(), play = mine && YoldaArt.playing();
		if (motion) {
			speed += ((play ? 1f : 0f) - speed) * Math.min(1f, dt * (play ? 3f : 1.6f));
			arm += ((play ? 1f : 0f) - arm) * Math.min(1f, dt * 4f);
			level += ((play ? YoldaSound.level(SystemClock.elapsedRealtime()) : 0f) - level) * Math.min(1f, dt * 9f);
		} else {
			speed = 0f;
			arm = play ? 1f : 0f;
			level = play ? .4f : 0f;
		}
		turn = (turn + dt * 120f * speed) % 360f;

		c.drawCircle(cx, cy, r * 1.2f, glow);
		// sesle uzayan çizgiler
		for (int i = 0; i < TICKS; i++) {
			double a = Math.PI * 2 * i / TICKS;
			float cos = (float) Math.cos(a), sin = (float) Math.sin(a);
			float v = Math.abs((float) (Math.sin(i * 1.7 + now * .0031) * Math.cos(i * .63 - now * .0019)));
			float from = r * 1.055f, to = from + r * (.02f + .13f * level * (.25f + .75f * v));
			lines[i * 4] = cx + cos * from;
			lines[i * 4 + 1] = cy + sin * from;
			lines[i * 4 + 2] = cx + cos * to;
			lines[i * 4 + 3] = cy + sin * to;
		}
		p.setStyle(Paint.Style.STROKE);
		p.setColor(YoldaStyle.alpha(t.m(), .45f + .5f * Math.min(1f, level)));
		p.setStrokeWidth(Math.max(1f, r * .016f));
		c.drawLines(lines, p);
		// plak
		p.setStyle(Paint.Style.FILL);
		p.setColor(0xFF0C0A0E);
		c.drawCircle(cx, cy, r, p);
		p.setStyle(Paint.Style.STROKE);
		p.setStrokeWidth(Math.max(1f, r * .008f));
		for (int i = 0; i < 6; i++) {
			p.setColor((i % 3 == 2) ? 0x30FFFFFF : 0x17FFFFFF);
			c.drawCircle(cx, cy, r * (.50f + i * .078f), p);
		}
		c.save();
		c.rotate(turn * .06f, cx, cy); // ışık neredeyse yerinde durur, oluklar altından geçer
		c.drawCircle(cx, cy, r * .97f, sheen);
		c.restore();
		rim.setStrokeWidth(r * .035f);
		c.drawCircle(cx, cy, r * .985f, rim);
		// ortada kapak
		float in = r * .42f;
		c.save();
		c.rotate(turn, cx, cy);
		if (cover != null) {
			float k = 2 * in / Math.min(cover.bmp().getWidth(), cover.bmp().getHeight());
			m.setScale(k, k);
			m.postTranslate(cx - cover.bmp().getWidth() * k / 2, cy - cover.bmp().getHeight() * k / 2);
			art.getShader().setLocalMatrix(m);
			c.drawCircle(cx, cy, in, art);
		} else {
			p.setStyle(Paint.Style.FILL);
			p.setShader(YoldaMetal.shine(t, cx - in, cy - in, cx + in, cy + in));
			c.drawCircle(cx, cy, in, p);
			p.setShader(null);
			note(c, in);
		}
		c.restore();
		rim.setStrokeWidth(r * .022f);
		c.drawCircle(cx, cy, in, rim);
		p.setStyle(Paint.Style.FILL);
		p.setColor(0xFF0C0A0E);
		c.drawCircle(cx, cy, r * .035f, p);
		arm(c);
		if (motion && (play || (speed > .02f) || (arm > .02f) || (level > .02f)))
			postInvalidateDelayed(YoldaMotion.pause(car ? 66 : 33));
	}

	private void note(Canvas c, float in) {
		float u = in / 24f;
		p.setColor(t.ink());
		c.drawCircle(cx - 6 * u, cy + 8 * u, 4 * u, p);
		c.drawCircle(cx + 7 * u, cy + 5 * u, 4 * u, p);
		note.rewind();
		note.moveTo(cx - 4 * u, cy + 8 * u);
		note.lineTo(cx - 4 * u, cy - 9 * u);
		note.lineTo(cx + 9 * u, cy - 12 * u);
		note.lineTo(cx + 9 * u, cy + 5 * u);
		p.setStyle(Paint.Style.STROKE);
		p.setStrokeWidth(2.6f * u);
		c.drawPath(note, p);
	}

	/** İğne kolu: çalarken plağın üstüne iner. */
	private void arm(Canvas c) {
		float ax = cx + r * 1.12f, ay = cy - r * .80f;
		c.save();
		c.rotate(-24f * (1f - arm), ax, ay);
		float ex = cx + r * 1.02f, ey = cy + r * .10f, nx = cx + r * .72f, ny = cy + r * .46f;
		p.setStyle(Paint.Style.STROKE);
		p.setColor(0x66000000);
		p.setStrokeWidth(r * .05f);
		c.drawLine(ax + r * .02f, ay + r * .03f, ex + r * .02f, ey + r * .03f, p);
		c.drawLine(ex + r * .02f, ey + r * .03f, nx + r * .02f, ny + r * .03f, p);
		p.setColor(t.hi());
		p.setStrokeWidth(r * .036f);
		c.drawLine(ax, ay, ex, ey, p);
		c.drawLine(ex, ey, nx, ny, p);
		p.setColor(t.m());
		p.setStrokeWidth(r * .085f);
		c.drawLine(nx + (ex - nx) * .22f, ny + (ey - ny) * .22f, nx, ny, p);
		c.restore();
		p.setStyle(Paint.Style.FILL);
		p.setShader(YoldaMetal.shine(t, ax - r * .1f, ay - r * .1f, ax + r * .1f, ay + r * .1f));
		c.drawCircle(ax, ay, r * .095f, p);
		p.setShader(null);
		p.setColor(t.ink());
		c.drawCircle(ax, ay, r * .032f, p);
	}
}
