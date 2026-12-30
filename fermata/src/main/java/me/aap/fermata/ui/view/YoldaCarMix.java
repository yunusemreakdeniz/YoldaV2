package me.aap.fermata.ui.view;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import androidx.annotation.DrawableRes;
import androidx.annotation.Nullable;

/**
 * Araba resmi iki dosyadan kurulur: boyasız hâli ({@code base}) ve gri katları ({@code maps}: alt alta boyanın aldığı ışık;
 * sahneli resimlerde kenar ışığının kendisi ve boyadaki izi). Böylece tek takım resimle her boya, kenar ışığı da temanın
 * renginde olur. Hesap doğrusal ışıkta yapılır; sonuç oyunun kendi çizimiyle aynıdır.
 */
final class YoldaCarMix {
	private static final float[] LIN = new float[256];
	private static final byte[] OUT = new byte[8192];
	private static final int PER = OUT.length / 4; // 0..4 arası ışık

	static {
		for (int i = 0; i < 256; i++) LIN[i] = lin(i / 255f);
		for (int i = 0; i < OUT.length; i++) {
			double x = (double) i / PER, v = Math.min(1, x * (2.51 * x + .03) / (x * (2.43 * x + .59) + .14)); // film eğrisi
			OUT[i] = (byte) Math.round(255 * ((v <= .0031308) ? (12.92 * v) : (1.055 * Math.pow(v, 1 / 2.4) - .055)));
		}
	}

	private YoldaCarMix() {
	}

	private static float lin(float v) {
		return (v <= .04045f) ? (v / 12.92f) : (float) Math.pow((v + .055) / 1.055, 2.4);
	}

	/**
	 * @param gain  gri katların kaç kat parlak saklandığı
	 * @param light tavan ışığı ve lambalar, {@code body} boyanın aldığı, {@code edge} kenar ışığı (1: olduğu gibi)
	 */
	record Look(int paint, int rim, float gain, float light, float body, float edge) {
	}

	/** Bir satır: base (ARGB) yerinde değişir; paint, rim, both: gri katlar (kenar ışığı yoksa null). */
	static void row(int[] base, int[] paint, @Nullable int[] rim, @Nullable int[] both, int n, Look k) {
		float[] a = {LIN[(k.paint >> 16) & 255] / k.gain, LIN[(k.paint >> 8) & 255] / k.gain, LIN[k.paint & 255] / k.gain};
		float[] t = {LIN[(k.rim >> 16) & 255] * k.edge * 2, LIN[(k.rim >> 8) & 255] * k.edge * 2, LIN[k.rim & 255] * k.edge * 2};
		float light = k.light * 2, body = k.body * 2;
		for (int i = 0; i < n; i++) {
			int c = base[i];
			if ((c >>> 24) == 0) continue;
			float p = LIN[paint[i] & 255] * body, e = (rim == null) ? 0 : LIN[rim[i] & 255], b = (both == null) ? 0 : LIN[both[i] & 255];
			base[i] = (c & 0xFF000000) | (out(LIN[(c >> 16) & 255] * light + p * a[0] + (e + b * a[0]) * t[0]) << 16)
					| (out(LIN[(c >> 8) & 255] * light + p * a[1] + (e + b * a[1]) * t[1]) << 8) | out(LIN[c & 255] * light + p * a[2] + (e + b * a[2]) * t[2]);
		}
	}

	private static int out(float v) {
		return OUT[Math.min(OUT.length - 1, (int) (v * PER + .5f))] & 255;
	}

	@Nullable
	static Bitmap load(Context ctx, @DrawableRes int res, boolean mutable) {
		BitmapFactory.Options o = new BitmapFactory.Options();
		o.inScaled = false;
		o.inMutable = mutable;
		return BitmapFactory.decodeResource(ctx.getResources(), res, o);
	}

	/** Resmi boyar; bellek yetmezse null. Büyük resimde ~30 ms: olabildiğince arka planda çağrılır. */
	@Nullable
	static Bitmap mix(Context ctx, @DrawableRes int base, @DrawableRes int maps, Look k) {
		try {
			Bitmap b = load(ctx, base, true), m = load(ctx, maps, false);
			if ((b == null) || (m == null)) return b;
			int w = b.getWidth(), h = b.getHeight(), kat = m.getHeight() / h;
			int[] c = new int[w], p = new int[w], r = (kat >= 3) ? new int[w] : null, q = (kat >= 3) ? new int[w] : null;
			for (int y = 0; y < h; y++) {
				b.getPixels(c, 0, w, 0, y, w, 1);
				m.getPixels(p, 0, w, 0, y, w, 1);
				if (r != null) {
					m.getPixels(r, 0, w, 0, h + y, w, 1);
					m.getPixels(q, 0, w, 0, 2 * h + y, w, 1);
				}
				row(c, p, r, q, w, k);
				b.setPixels(c, 0, w, 0, y, w, 1);
			}
			m.recycle();
			return b;
		} catch (OutOfMemoryError | RuntimeException ex) {
			return null;
		}
	}
}
