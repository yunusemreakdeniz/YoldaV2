package me.aap.fermata.ui.view;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;

import androidx.annotation.Nullable;

/**
 * Yoldaki arabanın hareketi (kullanıcı onayı 31 Ara, "Işık izi"): stopların kızılı arkada iki ipek şerit olarak uzar,
 * altındaki asfalt kayar. Manzaranın yolu yine durur (26 Ara). Her tel yumuşak kenarlı küçük bir ağ olarak çizilir:
 * karede yeni gölgelendirici ya da nesne yok, bütün yük kırk kadar küçük çizimdir.
 */
final class YoldaCarTrail {
	/** Tasarımdaki ölçüler: arabanın resmi bu kadar enliyken. */
	private static final float WIDE = 289;
	private static final int CUT = 12, GROUND = 32, STRANDS = 6;
	private static final int ROAD = 0xBEDAEC, RED = 0xFF402C, HOT = 0xFFAA78, HAZE = 0xFF2E1E;

	/** Bir tel: yönü, başı ve sonu (merkezden uzaklık), iki ucunun eni, bükülmesi, akışın başlangıcı ve hızı. */
	private record Wire(float x, float y, float from, float to, float thin, float wide, float bend, float phase, int speed, float power, int color) {
	}

	private static final Wire[] ground = new Wire[GROUND], tails = new Wire[STRANDS + 1];

	static {
		for (int i = 0; i < GROUND; i++) {
			float r = rnd(i + 50), k = (i + .5f + (r - .5f)) / GROUND * 2 - 1, far = Math.abs(k); // aşağı bakan yelpaze
			double a = Math.PI / 2 - k * 1.12;
			ground[i] = new Wire((float) Math.cos(a), (float) Math.sin(a), 70 + far * 30, 190 + far * 150, .8f, 1.6f + 1.8f * r, 0, r, 1 + (i % 2),
					(.12f + .28f * rnd(i + 7)) * (1 - far * far * far * far), ROAD);
		}
		for (int k = 0; k < STRANDS; k++) {
			float r = rnd(k * 7 + 2);
			double a = Math.PI * .285 + (k - 2.5) * .052;
			boolean hot = (k % 3) == 1;
			tails[k] = new Wire((float) Math.cos(a), (float) Math.sin(a), 2, .70f + .38f * r, 1.8f, hot ? 2.2f : 3.6f, -7 - 6 * r, r, (k % 2 == 0) ? 1 : 2, 1, hot ? HOT : RED);
		}
		tails[STRANDS] = new Wire((float) Math.cos(Math.PI * .285), (float) Math.sin(Math.PI * .285), 4, 1, 12, 58, -10, 0, 1, .16f, HAZE); // tellerin arasını dolduran ışıma
	}

	private final Paint p = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
	private final float[] at = new float[(CUT + 1) * 4];
	private final int[] ink = new int[(CUT + 1) * 2];
	private static Bitmap soft;

	YoldaCarTrail() {
		p.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.ADD));
	}

	/** Hızın gücü: dururken 0, 100 km/s'te 1. */
	static float power(int speed) {
		return (speed <= YoldaCarStage.REST) ? 0 : Math.min(1.1f, speed / 100f);
	}

	/** Akışın bir saniyede aldığı yol (tur). */
	static float pace(float v) {
		return (.22f + .62f * v) * smooth(0, .12f, v);
	}

	/** Arabanın altındaki ve yanındaki asfalt; arabadan önce çizilir. {@code floor}: alanın altı, oraya varmadan söner. */
	void ground(Canvas c, float cx, float bottom, float width, float floor, float phase, float v, float alpha) {
		if ((v <= .01f) || (alpha <= .01f)) return;
		float s = width / WIDE, y = bottom - 165 * s, len = .16f + .26f * v;
		for (Wire w : ground) wire(c, w, cx, y, s, 1, w.to, 0, w.power * v * alpha, len, phase, floor, true);
	}

	/** Stoplardan uzayan izler; arabadan sonra çizilir. {@code at}: sol ve sağ stopun yeri (yoksa null). */
	void tails(Canvas c, @Nullable float[] lamps, float width, float floor, float phase, float v, float alpha) {
		if ((lamps == null) || (v <= .01f) || (alpha <= .01f)) return;
		float s = width / WIDE, len = 60 + 190 * v;
		for (int side = 0; side < 2; side++) {
			for (Wire w : tails) wire(c, w, lamps[side * 2], lamps[side * 2 + 1], s, (side == 0) ? -1 : 1, w.to * len, .20f * v * w.power * alpha, .50f * v * w.power * alpha, .62f, phase + side * .23f, floor, false);
		}
	}

	private void wire(Canvas c, Wire w, float ox, float oy, float s, int side, float to, float rest, float peak, float len, float phase, float floor, boolean road) {
		float ux = w.x * side, uy = w.y, nx = -uy * side, ny = ux * side, mid = (w.from + to) / 2, run = phase * w.speed + w.phase, soften = 26 * s;
		run -= (float) Math.floor(run);
		boolean seen = false;
		for (int i = 0; i <= CUT; i++) {
			float t = (float) i / CUT, q = 1 - t, r = q * q * w.from + 2 * q * t * mid + t * t * to, b = (-2 * q * t + t * t) * w.bend, e = Math.max(.9f, (w.thin * q + w.wide * t) * s) * 1.1f;
			float x = ox + (ux * r + nx * b) * s, y = oy + (uy * r + ny * b) * s;
			at[i * 4] = x - nx * e;
			at[i * 4 + 1] = y - ny * e;
			at[i * 4 + 2] = x + nx * e;
			at[i * 4 + 3] = y + ny * e;
			float d = t - run + .5f; // akan parlaklık: dışa kayan yumuşak tepe
			d = d - (float) Math.floor(d) - .5f;
			float hill = (d < 0) ? smooth(-len, 0, d) : smooth(.10f, 0, d);
			float env = road ? (smooth(0, .30f, t) * smooth(1, .62f, t)) : (smooth(0, .08f, t) * (float) Math.pow(q, 1.25));
			int a = Math.round(255 * Math.min(1, env * (rest + peak * hill) * smooth(floor, floor - soften, y)));
			ink[i * 2] = ink[i * 2 + 1] = (a << 24) | w.color;
			seen |= a > 1;
		}
		if (seen) c.drawBitmapMesh(soft(), 1, CUT, at, 0, ink, 0, p);
	}

	/** Telin eni boyunca yumuşak kesiti. */
	private static Bitmap soft() {
		if (soft != null) return soft;
		int n = 16;
		Bitmap b = Bitmap.createBitmap(n, 4, Bitmap.Config.ARGB_8888);
		for (int x = 0; x < n; x++) {
			double k = Math.sin(Math.PI * (x + .5) / n);
			for (int y = 0; y < 4; y++) b.setPixel(x, y, ((int) Math.round(255 * k * k) << 24) | 0xFFFFFF);
		}
		return soft = b;
	}

	/** En soldaki ve en sağdaki ışık; tek ışık varsa (boydan boya şerit) iki yanından. */
	static float[] spots(float[] p, float cx, float bottom, float width, float h, float[] out) {
		int l = 0, r = 0;
		for (int k = 3; k + 2 < p.length; k += 3) {
			if (p[k] < p[l]) l = k;
			if (p[k] > p[r]) r = k;
		}
		boolean one = (p[r] - p[l]) < .12f;
		out[0] = cx - width / 2 + (one ? .22f : p[l]) * width;
		out[1] = bottom - h + p[l + 1] * h;
		out[2] = cx - width / 2 + (one ? .78f : p[r]) * width;
		out[3] = bottom - h + p[r + 1] * h;
		return out;
	}

	static float smooth(float a, float b, float x) {
		float t = Math.max(0, Math.min(1, (x - a) / (b - a)));
		return t * t * (3 - 2 * t);
	}

	private static float rnd(int n) {
		double x = Math.sin(n * 127.1 + 11.7) * 43758.5;
		return (float) (x - Math.floor(x));
	}
}
