package me.aap.fermata.ui.view;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.view.View;
import android.view.animation.LinearInterpolator;

import androidx.annotation.Nullable;

/**
 * Yolda'nın açılış ekranı. Logo (Cam Y: birleşip tek yola akan iki yol) simgeyle aynı 108 birimlik çizimdir; yollar
 * çizilir, üstlerinden bir ışık geçer, altından "Yolda" yazısı çıkar, dipte dalgalar akar. Tek görünüm, tek sayaç: açılışta ana
 * iş parçacığı zaten dolu olduğundan görünüm ağacı ve ayrı canlandırmalar kurulmaz.
 */
@SuppressLint("ViewConstructor")
public final class YoldaSplash extends View {
	static final int SHOW_MS = 1450, FADE_MS = 300;
	private static final int BG = 0xFF0A0D1C, BG_METAL = 0xFF120E12;
	private final Paint right = stroke(12.2f), left = stroke(12.2f), edge = stroke(1f), light = stroke(5.2f);
	private final Paint bg = new Paint(Paint.DITHER_FLAG), wave = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Path rightPath = new Path(), leftPath = new Path(), leftEdge = new Path(), rightEdge = new Path(), seg = new Path(), wavePath = new Path();
	private final PathMeasure rightLen, leftLen, leftEdgeLen, rightEdgeLen;
	private final int[] waves;
	private final int glow, base;
	private final boolean drawIn;
	private final float dp;
	private final int[] loc = new int[2];
	private float t; // geçen süre, ms
	@Nullable
	private ValueAnimator anim;
	@Nullable
	private Runnable end;

	public YoldaSplash(Context ctx, @Nullable YoldaMetal.Tone tone, boolean drawIn) {
		super(ctx);
		this.drawIn = drawIn;
		dp = ctx.getResources().getDisplayMetrics().density;
		leftPath.moveTo(36.4f, 35f);
		leftPath.cubicTo(36.4f, 48.6f, 54f, 48.6f, 54f, 62.4f);
		leftPath.lineTo(54f, 74.4f);
		rightPath.moveTo(71.6f, 35f);
		rightPath.cubicTo(71.6f, 48.6f, 54f, 48.6f, 54f, 62.4f);
		rightPath.lineTo(54f, 74.4f);
		leftEdge.moveTo(33f, 35.4f);
		leftEdge.cubicTo(33f, 49f, 50.4f, 51f, 50.4f, 62.6f);
		leftEdge.lineTo(50.4f, 73.6f);
		rightEdge.moveTo(68.2f, 35f);
		rightEdge.cubicTo(68.2f, 45.6f, 55.6f, 48.6f, 51.6f, 56f);
		leftLen = new PathMeasure(leftPath, false);
		rightLen = new PathMeasure(rightPath, false);
		leftEdgeLen = new PathMeasure(leftEdge, false);
		rightEdgeLen = new PathMeasure(rightEdge, false);
		int[] rc, lc; // sağ (öndeki) ve sol kolun camı
		int name;
		if (tone != null) {
			int hi = tone.hi() | 0xFF000000, m = tone.m() | 0xFF000000, lo = tone.lo() | 0xFF000000;
			rc = new int[]{alpha(Color.WHITE, 0xFA), alpha(mix(hi, Color.WHITE, 0.4f), 0xE6), alpha(mix(hi, m, 0.6f), 0xD8)};
			lc = new int[]{alpha(mix(hi, m, 0.6f), 0xF0), alpha(m, 0xE0), alpha(lo, 0xD0)};
			waves = new int[]{alpha(hi, 0x12), alpha(m, 0x22), alpha(m, 0x2A)};
			glow = mix(BG_METAL, m, 0.24f);
			base = BG_METAL;
			name = mix(hi, Color.WHITE, 0.6f);
		} else {
			rc = new int[]{0xFAFFFFFF, 0xE6E6EFFF, 0xD8A9C2FF};
			lc = new int[]{0xF07FE3FF, 0xE04FA8FF, 0xD03F6FF5};
			waves = new int[]{0x1C58C7FF, 0x264D7CFF, 0x1E7FE3FF};
			glow = 0xFF23366B;
			base = BG;
			name = Color.WHITE;
		}
		float[] at = {0, .5f, 1};
		right.setShader(new LinearGradient(72, 30, 54, 80, rc, at, Shader.TileMode.CLAMP));
		left.setShader(new LinearGradient(36, 30, 54, 80, lc, at, Shader.TileMode.CLAMP));
		edge.setShader(new LinearGradient(54, 30, 54, 76, new int[]{0xD0FFFFFF, 0x50FFFFFF, 0x10FFFFFF}, at, Shader.TileMode.CLAMP));
		light.setColor(Color.WHITE);
		text.setColor(name);
		text.setTextAlign(Paint.Align.CENTER);
		text.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
		text.setTextSize(36 * dp);
		setClickable(true); // altındaki düğmelere dokunuş geçmesin
		setContentDescription("Yolda");
	}

	private static Paint stroke(float w) {
		Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
		p.setStyle(Paint.Style.STROKE);
		p.setStrokeCap(Paint.Cap.ROUND);
		p.setStrokeJoin(Paint.Join.ROUND);
		p.setStrokeWidth(w);
		return p;
	}

	private static int alpha(int c, int a) {
		return (c & 0xFFFFFF) | (a << 24);
	}

	private static int mix(int a, int b, float f) {
		return androidx.core.graphics.ColorUtils.blendARGB(a, b, f);
	}

	/** Canlandırmayı başlat; bitince (ya da animasyonlar kapalıysa hemen) bir kez {@code onEnd}. */
	public void play(Runnable onEnd) {
		end = onEnd;
		ValueAnimator a = ValueAnimator.ofFloat(0, SHOW_MS + FADE_MS);
		a.setDuration(SHOW_MS + FADE_MS);
		a.setInterpolator(new LinearInterpolator());
		a.addUpdateListener(v -> {
			t = (float) v.getAnimatedValue();
			setAlpha(1 - clamp((t - SHOW_MS) / FADE_MS));
			invalidate();
		});
		a.addListener(new AnimatorListenerAdapter() {
			@Override
			public void onAnimationEnd(Animator x) {
				finish();
			}
		});
		anim = a;
		a.start();
		postDelayed(this::finish, 5000); // sayaç takılırsa açılış ekranda kalmasın
	}

	private void finish() {
		Runnable r = end;
		end = null;
		if (r != null) post(r); // görünüm kendi çizim / kopma sırasında ağaçtan çıkarılmasın
	}

	@Override
	protected void onDetachedFromWindow() {
		super.onDetachedFromWindow();
		ValueAnimator a = anim;
		anim = null;
		end = null;
		if (a != null) a.cancel();
	}

	@Override
	protected void onSizeChanged(int w, int h, int ow, int oh) {
		if ((w > 0) && (h > 0)) bg.setShader(new RadialGradient(w / 2f, h * .44f, Math.max(w, h) * .55f, glow, base, Shader.TileMode.CLAMP));
	}

	private static float clamp(float f) {
		return Math.max(0, Math.min(1, f));
	}

	/** {@code from}–{@code to} ms arasında 0 → 1, yumuşak duruş. */
	private float ease(float from, float to) {
		float f = 1 - clamp((t - from) / (to - from));
		return 1 - f * f * f;
	}

	@Override
	protected void onDraw(Canvas c) {
		int w = getWidth(), h = getHeight();
		if ((w == 0) || (h == 0)) return;
		c.drawRect(0, 0, w, h, bg);

		float rise = ease(60, 900);
		for (int i = 0; i < waves.length; i++) drawWave(c, w, h, i, rise);

		// logo: sistem açılışındaki yerinden (pencere ortası) yazıya yer açarak yükselir
		float box = Math.min(288 * dp, Math.min(w, h) * .9f), k = box / 108f;
		float up = ease(drawIn ? 300 : 80, drawIn ? 1000 : 780);
		getLocationInWindow(loc);
		float sx = drawIn ? w / 2f : getRootView().getWidth() / 2f - loc[0];
		float sy = drawIn ? h / 2f : getRootView().getHeight() / 2f - loc[1];
		float cx = sx + (w / 2f - sx) * up;
		float cy = sy + (h / 2f - 32 * dp - sy) * up;
		float lp = drawIn ? ease(0, 640) : 1, rp = drawIn ? ease(140, 780) : 1; // kollar yukarıdan inip birleşir
		c.save();
		c.translate(cx - box / 2, cy - box / 2);
		c.scale(k, k);
		if (lp > 0) {
			c.drawPath(part(leftLen, 0, lp), left);
			c.drawPath(part(leftEdgeLen, 0, lp), edge);
		}
		if (rp > 0) {
			c.drawPath(part(rightLen, 0, rp), right);
			c.drawPath(part(rightEdgeLen, 0, rp), edge);
		}
		float s = clamp((t - (drawIn ? 620 : 180)) / 640); // iki koldan inip birleşen ışık
		if ((s > 0) && (s < 1)) {
			light.setAlpha((int) (52 * Math.sin(Math.PI * s)));
			for (int i = 0; i < 3; i++) { // kısalan üç parça: kuyruklu, yumuşak ışık (bulanıklık efektine gerek yok)
				light.setStrokeWidth(9f - 2.6f * i);
				float from = clamp(s - .22f + .06f * i);
				c.drawPath(part(leftLen, from, s), light);
				c.drawPath(part(rightLen, from, s), light);
			}
		}
		c.restore();

		float n = ease(drawIn ? 560 : 260, drawIn ? 1150 : 880);
		text.setAlpha((int) (255 * n));
		text.setLetterSpacing(.10f * (1 - n) - .01f);
		c.drawText("Yolda", w / 2f, cy + .24f * box + 44 * dp + 14 * dp * (1 - n), text);
	}

	private Path part(PathMeasure m, float from, float to) {
		seg.rewind();
		m.getSegment(m.getLength() * from, m.getLength() * to, seg, true);
		return seg;
	}

	private void drawWave(Canvas c, int w, int h, int i, float rise) {
		float top = h * (.80f + i * .055f) + h * .24f * (1 - rise), amp = h * (.030f - i * .004f);
		float ph = t * (.0016f + i * .0005f) + i * 1.7f;
		wavePath.rewind();
		wavePath.moveTo(0, h);
		for (int x = 0; x <= 24; x++) {
			float f = x / 24f;
			wavePath.lineTo(w * f, top + amp * (float) (Math.sin(f * 5.2f + ph) + .4 * Math.sin(f * 9.5f - ph * .7f)));
		}
		wavePath.lineTo(w, h);
		wavePath.close();
		wave.setColor(waves[i]);
		c.drawPath(wavePath, wave);
	}
}
