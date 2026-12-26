package me.aap.fermata.ui.view;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.View;

import androidx.annotation.NonNull;

/**
 * Sesli asistanın ışık dalgası: ince ışık telleri dinlerken sesinle kabarır, düşünürken üstünden bir ışık geçer,
 * yanıt okunurken konuşur gibi dalgalanır, iş bitince yatışır. Kutusu yok, zeminin üstünde akar.
 */
public final class YoldaVoiceWave extends View {
	public static final int REST = 0, LISTEN = 1, THINK = 2, SPEAK = 3;
	private static final int N = 44, LINES = 15;
	private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final float[] pts = new float[N * 4], env = new float[N + 1];
	private final Matrix mx = new Matrix();
	private final int hi, lo;
	private final float d;
	private Shader warm, cool, sweep;
	private int mode = LISTEN;
	private float level, swell, think, phase = 1.7f, run;
	private long last;
	private boolean queued;
	private final Runnable frame = () -> {
		queued = false;
		invalidate();
	};

	public YoldaVoiceWave(Context ctx) {
		super(ctx);
		d = getResources().getDisplayMetrics().density;
		if (YoldaMetal.on(ctx)) {
			YoldaMetal.Tone t = YoldaMetal.tone(ctx);
			hi = t.hi();
			lo = t.m();
		} else {
			int[] c = YoldaAiGlow.colors(YoldaStyle.current(ctx));
			hi = c[0];
			lo = c[1];
		}
		for (int i = 0; i <= N; i++) env[i] = (float) Math.pow(Math.sin(Math.PI * i / N), 1.3);
		env[0] = env[N] = 0f;
		p.setStyle(Paint.Style.STROKE);
		setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
	}

	/** Ses düzeyi (0–1). */
	public void setLevel(float l) {
		level = Math.max(0f, Math.min(1f, l));
	}

	public void setMode(int m) {
		if (mode == m) return;
		mode = m;
		invalidate();
	}

	public int mode() {
		return mode;
	}

	@Override
	protected void onSizeChanged(int w, int h, int ow, int oh) {
		super.onSizeChanged(w, h, ow, oh);
		if (w <= 0) return;
		float[] at = {0f, .16f, .84f, 1f};
		warm = new LinearGradient(0, 0, w, 0, new int[]{hi & 0xFFFFFF, hi | 0xFF000000, hi | 0xFF000000, hi & 0xFFFFFF}, at, Shader.TileMode.CLAMP);
		cool = new LinearGradient(0, 0, w, 0, new int[]{lo & 0xFFFFFF, lo | 0xFF000000, lo | 0xFF000000, lo & 0xFFFFFF}, at, Shader.TileMode.CLAMP);
		sweep = new LinearGradient(-w * .22f, 0, w * .22f, 0, new int[]{0x00FFFFFF, 0xFFFFFFFF, 0x00FFFFFF}, null, Shader.TileMode.CLAMP);
	}

	@Override
	protected void onDraw(@NonNull Canvas c) {
		int w = getWidth(), h = getHeight();
		if ((w <= 0) || (h <= 0) || (warm == null)) return;
		long now = SystemClock.uptimeMillis();
		float dt = (last == 0) ? 0f : Math.min(.1f, (now - last) / 1000f);
		last = now;
		float want = switch (mode) {
			case LISTEN -> .12f + .88f * level;
			case THINK -> .16f;
			case SPEAK -> .30f + .50f * (float) Math.abs(Math.sin(now / 137.0) * Math.sin(now / 526.0));
			default -> .05f;
		};
		swell += (want - swell) * Math.min(1f, dt * ((want > swell) ? 9f : 3.5f));
		think += (((mode == THINK) ? 1f : 0f) - think) * Math.min(1f, dt * 5f);
		phase += dt * (1.1f + 1.9f * swell);
		run = (run + dt * .95f) % 1f;
		float mid = h * .5f, amp = h * .40f * swell + h * .035f, open = h * (.05f + .13f * swell);
		for (int l = 0; l < LINES; l++) {
			float f = l / (LINES - 1f), a = amp * (1f - .55f * f), px = 0, py = mid;
			for (int i = 0, k = 0; i <= N; i++) {
				float u = i / (float) N, x = w * u;
				float y = mid + env[i] * ((f - .5f) * open - a * ((float) Math.sin(u * 7.2f - phase * 1.6f + f * 1.9f) * .62f
						+ (float) Math.sin(u * 13.1f + phase * 2.1f + f * 2.6f) * .3f * (.4f + swell)));
				if (i > 0) {
					pts[k++] = px;
					pts[k++] = py;
					pts[k++] = x;
					pts[k++] = y;
				}
				px = x;
				py = y;
			}
			float glow = 1f - Math.abs(f - .5f) * 1.5f;
			p.setShader((f < .5f) ? warm : cool);
			p.setAlpha(Math.round(255 * Math.min(1f, .14f + .62f * glow * (.45f + .55f * swell))));
			p.setStrokeWidth(d * ((l == LINES / 2) ? 2.4f : 1.2f));
			c.drawLines(pts, p);
			if ((think > .02f) && (l % 2 == 0)) { // düşünürken teller boyunca geçen ışık
				mx.setTranslate(w * (run * 1.4f - .2f), 0);
				sweep.setLocalMatrix(mx);
				p.setShader(sweep);
				p.setAlpha(Math.round(230 * think * (.4f + .6f * glow)));
				c.drawLines(pts, p);
			}
		}
		p.setShader(null);
		boolean still = (mode == REST) && (swell < .055f);
		if (!still && !queued && ValueAnimator.areAnimatorsEnabled()) {
			queued = true;
			postDelayed(frame, 24); // iki ekran karesinde bir: düzenli aralık, araçta takılmaz
		}
	}

	@Override
	protected void onDetachedFromWindow() {
		super.onDetachedFromWindow();
		removeCallbacks(frame);
		queued = false;
	}
}
