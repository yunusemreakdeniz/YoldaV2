package me.aap.fermata.ui.view;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Shader;

/**
 * Zeminde akan, sese bağlı dalgalar. Dalga zemininde ışıklı sırtlar ({@link YoldaRidges}), manzaranın göğünde çizgiler: bas büyük gövdeyi kaldırır, orta sesler kıvrımı artırır, tizler
 * ince çizgileri titretir; ses durunca yatışır. Hem küçük zemin görüntüsüne (camların içinden görünen) hem ekrana
 * (keskin çizgiler) aynı durumla çizilir.
 */
final class YoldaWaves {
	private static final int N = 60, LINES = 9;
	private YoldaMetal.Tone tone;
	/** Dalgaların yüksekliği (0 üst – 1 alt) ve canlı sahnenin üstünde mi: orada gövde yok, ses yokken çizgiler geri çekilir. */
	private float level = .6f;
	private boolean sky;
	/** Çizgilerin görünürlüğü: manzaranın perdesi koyulaştıkça azalır. */
	private float dim = 1f;
	private final float gain;
	private final float[] env = new float[N + 1];
	private final float[] band = new float[3], peak = {.05f, .05f, .02f}, avg = new float[3];
	private float bass, mid, treble, on, phase = 2.4f;
	private long last;
	private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final float[] pts = new float[N * 4];
	private final Path path = new Path();
	private final Matrix mx = new Matrix();

	YoldaWaves(YoldaMetal.Tone tone, float gain) {
		this.tone = tone;
		this.gain = gain;
		for (int i = 0; i <= N; i++) env[i] = (float) Math.pow(Math.sin(Math.PI * i / N), 0.7);
		env[0] = env[N] = 0f;
		p.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SCREEN)); // toplamada çizginin ortası beyaza doyuyor, koyu camın altında gri görünüyordu
		p.setStrokeCap(Paint.Cap.BUTT);
		p.setStrokeJoin(Paint.Join.ROUND);
	}

	void dim(float k) {
		dim = k;
	}

	/** Canlı sahnenin göğünde akan dalgalar. */
	static YoldaWaves over(YoldaMetal.Tone tone, float gain, float level) {
		YoldaWaves w = new YoldaWaves(tone, gain);
		w.sky = true;
		w.level = level;
		return w;
	}

	/** Renk değişti (çalan kapak, tema): akış kaldığı yerden sürer. */
	void tint(YoldaMetal.Tone t) {
		tone = t;
		w0 = 0;
		stale = true;
	}

	/** Durağan kalan süre sonradan tek adımda yaşanmasın. */
	void rest(long now) {
		last = now;
	}

	/** Bir adım ilerler. {@code drift}: ses yokken de yavaşça süzülsün. Yeni kare gerekiyorsa true. */
	boolean step(long now, boolean live, boolean drift) {
		float dt = Math.max(0f, Math.min(0.12f, (now - last) / 1000f));
		last = now;
		on += ((live ? 1f : 0f) - on) * Math.min(1f, dt * 2.4f);
		float b = 0, m = 0, z = 0;
		if (live) {
			if (YoldaSound.bands(android.os.SystemClock.elapsedRealtime(), band)) {
				for (int i = 0; i < 3; i++) { // kısık seste de dalgalansın: son saniyelerin tepesine göre
					peak[i] = Math.max(band[i], Math.max((i == 2) ? 0.006f : 0.015f, peak[i] * (1f - 0.12f * dt)));
					float v = band[i] / peak[i];
					avg[i] += (v - avg[i]) * Math.min(1f, dt * 1.5f);
					band[i] = Math.max(0f, Math.min(1f, v * 0.45f + (v - avg[i]) * 1.6f)); // vuruş ortalamanın üstüne çıkandır
				}
				b = band[0];
				m = band[1];
				z = band[2];
			} else { // YouTube'un sesi okunamaz: temsilî ritim
				double s = now / 1000.0;
				b = (float) (Math.pow(Math.max(0, Math.sin(s * 11.6)), 5) * (.7 + .3 * Math.sin(s * .9)));
				m = (float) (.35 + .65 * Math.abs(Math.sin(s * 2.9) * Math.cos(s * 1.7)));
				z = (float) (Math.pow(Math.max(0, Math.sin(s * 23.2 + 1)), 3) * (.5 + .5 * Math.sin(s * 1.3)));
			}
		}
		bass = follow(bass, b, dt, 16);
		mid = follow(mid, m, dt, 7);
		treble = follow(treble, z, dt, 20);
		stale = true;
		swell += (.35f * mid + .65f * bass - swell) * Math.min(1f, dt * 1.8f);
		slow += dt * ((drift ? .30f : .30f * on) + on * (.22f + .35f * swell));
		phase += dt * ((drift ? 0.35f : 0.35f * on) + on * (1.1f + bass * 2.2f));
		return live || drift || (on > 0.03f) || (mid > 0.02f);
	}

	private static float follow(float v, float to, float dt, float speed) {
		return v + (to - v) * Math.min(1f, dt * ((to > v) ? speed : speed * .35f));
	}

	/** Testler için: şu anki kabarma (0–1). */
	float swell() {
		return bass;
	}

	float middle() {
		return mid;
	}

	float shine() {
		return treble;
	}

	private float y(float h, float l, int i) {
		float u = i / (float) N, s = l * .55f;
		return h * level + (l - 3) * h * (sky ? .024f : .034f) - env[i] * gain * h * (((sky ? .06f : .035f) + (sky ? .10f : .15f) * bass) * sin(u * 5.2f - phase * 1.25f + s)
				+ ((sky ? .022f : .02f) + (sky ? .06f : .095f) * mid) * sin(u * 9.4f + phase * .9f + s * 1.7f) + .05f * treble * sin(u * 34 - phase * 5 + l));
	}

	private static float sin(float v) {
		return (float) Math.sin(v);
	}

	/** Işıklı sırtlar ({@link YoldaRidges}); ekran ölçüsünde hesaplanır, küçük bulanık görüntüye küçültülerek çizilir. */
	@androidx.annotation.Nullable
	private YoldaRidges ridges;
	private static final Paint MESH = new Paint();
	private float sw, sh;
	private boolean stale = true;
	/** Sırtların kendi akışı: vuruşla hızlanıp sıçramaz. */
	private float slow = 2.4f, swell;

	private void ridges(Canvas c, float w, float h, float px, boolean full) {
		if (ridges == null) ridges = new YoldaRidges();
		if ((sw == 0) || (!full && (stale || (w != sw) || (h != sh)))) {
			if (!full || (sw == 0)) {
				sw = w;
				sh = h;
			}
			ridges.frame(sw, sh, swell * gain, Math.min(1f, bass * gain + .25f * treble), slow, Math.max(.8f, .7f * px), .88f + .12f * on, tone.hi(), tone.m(), tone.lo());
			stale = full;
		}
		c.save();
		c.scale(w / sw, h / sh);
		MESH.setColor(0xFFFFFFFF);
		c.drawVertices(Canvas.VertexMode.TRIANGLES, ridges.at.length, ridges.at, 0, null, 0, ridges.color, 0, ridges.index, 0, ridges.index.length, MESH);
		c.restore();
	}

	private float w0, h0;
	private Shader body;
	private Shader line, spark;

	private void size(float w, float h) {
		if ((w == w0) && (h == h0)) return;
		w0 = w;
		h0 = h;
		body = new LinearGradient(0, h * (.6f - .24f * gain), 0, h, new int[]{YoldaStyle.alpha(tone.m(), .9f),
				YoldaStyle.alpha(tone.lo(), .75f), YoldaStyle.alpha(tone.lo(), 0f)}, null, Shader.TileMode.CLAMP);
		line = new LinearGradient(0, 0, w, 0, new int[]{YoldaStyle.alpha(tone.m(), 0f), tone.m(), tone.m(), YoldaStyle.alpha(tone.m(), 0f)},
				new float[]{0f, .12f, .88f, 1f}, Shader.TileMode.CLAMP);
		spark = new LinearGradient(0, 0, w * .28f, 0, new int[]{YoldaStyle.alpha(tone.m(), 0f), tone.m(), YoldaStyle.alpha(tone.m(), 0f)},
				null, Shader.TileMode.CLAMP);
	}

	/** {@code full}: gövdeler ve kalın çizgiler (küçük zemin görüntüsü); değilse yalnız keskin çizgiler ve zerreler. */
	void draw(Canvas c, float w, float h, float px, boolean full) {
		if ((w <= 0) || (h <= 0)) return;
		if (!sky && (YoldaWorld.flows() || !c.isHardwareAccelerated())) {
			ridges(c, w, h, px, full);
			return;
		}
		size(w, h);
		float back = sky ? (.8f + .2f * on) : 1f;
		if (full && !sky) {
			p.setStyle(Paint.Style.FILL);
			p.setShader(body);
			p.setAlpha(Math.round(255 * Math.min(1f, .16f + .22f * bass * gain)));
			for (int l = 0; l < 3; l++) {
				path.rewind();
				path.moveTo(0, h);
				for (int i = 0; i <= N; i += 2) path.lineTo(w * i / N, y(h, l * 2.6f, i));
				path.lineTo(w, h);
				path.close();
				c.drawPath(path, p);
			}
		}
		p.setStyle(Paint.Style.STROKE);
		for (int l = 0; l < LINES; l++) {
			if (full && sky && (l != 3)) continue; // buzlu camın ardında ince çizgiler seçilmez; küçük kopyada kalın halat oluyorlardı
			boolean thick = full || (l == 3); // kalın çizgide ekler belli olmasın
			float px0 = 0, py0 = y(h, l, 0);
			path.rewind();
			path.moveTo(px0, py0);
			for (int i = 1, k = 0; i <= N; i++, k += 4) {
				float x1 = w * i / N, y1 = y(h, l, i);
				if (thick) path.lineTo(x1, y1);
				pts[k] = px0;
				pts[k + 1] = py0;
				pts[k + 2] = px0 = x1;
				pts[k + 3] = py0 = y1;
			}
			float a = ((sky ? .36f : .16f) + (sky ? .3f : .46f) * mid * gain) * (1f - Math.abs(l - 3) / 8f) * back * dim;
			p.setShader(line);
			float sw = px * ((l == 3) ? (2.4f + bass * 3f) : 1.1f), thin = 1f;
			if (full && sky) { // ana dalga camda çizgi değil, geniş ve silik bir ışık
				thin = .26f;
				sw = Math.max(6f, sw * 2.4f);
			}
			p.setAlpha(Math.round(255 * a * thin * (full ? (sky ? .9f : .55f) : 1f)));
			p.setStrokeWidth(Math.max(1f, sw));
			if (thick) c.drawPath(path, p);
			else c.drawLines(pts, p);
			if (full || ((l & 1) == 0)) continue; // ışık yalnız dört çizgide gezer
			mx.setTranslate(((phase * .16f + l * .17f) % 1.6f - .3f) * w, 0);
			spark.setLocalMatrix(mx);
			p.setShader(spark);
			p.setAlpha(Math.round(255 * Math.min(.8f, a * 1.5f + .16f * back * dim)));
			if (thick) c.drawPath(path, p);
			else c.drawLines(pts, p);
		}
		p.setShader(null);
		if (full) return;
		p.setStyle(Paint.Style.FILL);
		for (int i = 0; i < 18; i++) { // çizgilerden kopan ışık zerreleri
			float u = (i * .0555f + phase * .03f * (1 + (i % 3) * .4f)) % 1f, k = (phase * .5f + i * .37f) % 1f;
			p.setColor(YoldaStyle.alpha(tone.hi(), (.15f + .6f * treble) * (1f - k) * back * dim));
			c.drawCircle(u * w, y(h, i % LINES, Math.min(N, (int) (u * N))) - k * h * .16f * gain, px * (1f + (i % 3) * .5f), p);
		}
	}
}
