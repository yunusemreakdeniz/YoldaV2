package me.aap.fermata.ui.view;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.SystemClock;
import android.view.View;

import androidx.annotation.NonNull;

/**
 * İnce ilerleme çizgisi; çalan kısmı sesle hafifçe dalgalanır, durunca düzleşir. Çizimi {@link Line} tutar (kart
 * çizgisi, oynatıcı çubuğu ve bekleme saatinin halkası aynı dalgayı kullanır). En çok 20 kare; yalnız çizilirken çalışır.
 */
@SuppressLint("ViewConstructor")
public final class YoldaWave extends View {
	/** Kareler arası (ms). */
	static final int FRAME = 50;

	/** Dalganın durumu ve çizimi. */
	static final class Line {
		private final Path path = new Path();
		private float amp, phase;
		private long last;

		/** Zamanı ilerletir; {@code live} değilse dalga söner. Yeni kare gerekiyorsa true. */
		boolean step(boolean live) {
			long now = SystemClock.elapsedRealtime();
			float dt = Math.min(0.25f, (now - last) / 1000f);
			last = now;
			float to = live ? (0.18f + 0.82f * YoldaSound.level(now)) : 0f;
			if (YoldaMotion.still()) amp = to = 0f;
			amp += (to - amp) * Math.min(1f, dt * 5f);
			phase += dt * 3.2f;
			if (!live && (amp < 0.03f)) amp = 0f;
			return live || (amp > 0f);
		}

		/** Yatay çizginin {@code l–x} arası; tepe {@code h}, dalga boyu {@code wl} (px). */
		void draw(Canvas c, Paint p, float l, float x, float y, float h, float wl) {
			if (x <= l) return;
			if (amp <= 0f) {
				c.drawLine(l, y, x, y, p);
				return;
			}
			path.rewind();
			path.moveTo(l, y);
			float st = Math.max(2f, wl / 10f);
			for (float i = l + st; i < x; i += st) path.lineTo(i, y + off(i - l, x - l, h, wl));
			path.lineTo(x, y);
			c.drawPath(path, p);
		}

		private float[] pts = new float[0];

		/**
		 * İnce dalga demeti (kullanıcı onayı 28 Ara): tek tonda {@code n} çizgi, ortadaki belirgin, dıştakiler ince ve soluk.
		 * Çalmazken hepsi ortadaki çizgide birleşir. {@code gap}: çizgilerin arası (px).
		 */
		void bundle(Canvas c, Paint p, float l, float x, float y, float h, float wl, int n, float gap, float thick) {
			if (x <= l) return;
			int a = p.getAlpha(), mid = n / 2, seg = (amp <= 0f) ? 0 : Math.max(2, Math.min(90, (int) Math.ceil((x - l) / (wl / 14f))));
			if (seg > 0) {
				if (pts.length < seg * 4) pts = new float[seg * 4];
				float len = x - l, open = Math.min(1f, amp * 6), high = open * (.40f + .60f * amp); // sessiz yerde de teller ayrı durur
				for (int s = 0; s < n; s++) {
					int off = Math.abs(s - mid);
					float px = l, py = y;
					for (int i = 1; i <= seg; i++) {
						float t = len * i / seg, edge = Math.max(0f, Math.min(1f, Math.min(t, len - t) / wl));
						float swell = .66f + .34f * (float) Math.sin(t / wl * 2.1f + phase * .21f);
						float nx = l + t, ny = y + ((s - mid) * gap * open + (float) Math.sin(t / wl * 2 * Math.PI - phase + s * .34f) * h * (1 - .13f * off) * swell * high) * edge;
						int o = (i - 1) * 4;
						pts[o] = px;
						pts[o + 1] = py;
						pts[o + 2] = px = nx;
						pts[o + 3] = py = ny;
					}
					p.setStrokeWidth(thick * ((off == 0) ? .7f : .36f));
					p.setAlpha(Math.round(a * Math.max(.16f, 1 - .24f * off)));
					p.setStrokeCap((off == 0) ? Paint.Cap.ROUND : Paint.Cap.BUTT); // saydam çizgide yuvarlak uçlar üst üste binip noktalanıyor
					c.drawLines(pts, 0, seg * 4, p);
				}
				p.setAlpha(a);
				p.setStrokeCap(Paint.Cap.ROUND);
			}
			if (amp < 1f) { // yavaşlarken düz çizgi yerini alır
				p.setStrokeWidth(thick * .85f);
				p.setAlpha(Math.round(a * (1 - Math.min(1f, amp * 6))));
				if (p.getAlpha() > 0) c.drawLine(l, y, x, y, p);
				p.setAlpha(a);
			}
		}

		/** Çember yayı: {@code from}'dan {@code sweep} derece, yarıçap {@code r}. */
		void arc(Canvas c, Paint p, float cx, float cy, float r, float from, float sweep, float h, float wl) {
			if (sweep <= 0f) return;
			float len = (float) Math.toRadians(sweep) * r;
			int n = Math.max(2, Math.round(len / Math.max(2f, wl / 8f)));
			path.rewind();
			for (int i = 0; i <= n; i++) {
				float k = i / (float) n, rr = r + ((amp <= 0f) ? 0f : off(k * len, len, h, wl));
				double a = Math.toRadians(from + sweep * k);
				float px = cx + (float) Math.cos(a) * rr, py = cy + (float) Math.sin(a) * rr;
				if (i == 0) path.moveTo(px, py);
				else path.lineTo(px, py);
			}
			c.drawPath(path, p);
		}

		/** Uçlarda sıfıra iner: çizgi düz başlar, bulunulan yerde düz biter. */
		private float off(float d, float len, float h, float wl) {
			float edge = Math.min(1f, Math.min(d, len - d) / wl);
			return (float) Math.sin(d / wl * 2 * Math.PI - phase) * h * amp * Math.max(0f, edge);
		}
	}

	private final Line line = new Line();
	private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final float d, thick;
	private int bg = 0x40FFFFFF, fg = 0xFFFFFFFF;
	private float frac;

	public YoldaWave(Context ctx, float thickDp) {
		super(ctx);
		d = getResources().getDisplayMetrics().density;
		thick = thickDp * d;
		p.setStyle(Paint.Style.STROKE);
		p.setStrokeCap(Paint.Cap.ROUND);
		p.setStrokeJoin(Paint.Join.ROUND);
		setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
	}

	public void setColors(int track, int played) {
		if ((bg == track) && (fg == played)) return;
		bg = track;
		fg = played;
		invalidate();
	}

	public void setProgress(float f) {
		f = Math.max(0f, Math.min(1f, f));
		boolean wake = YoldaArt.playing() && (f > 0f);
		if (!wake && (Math.abs(f - frac) < 0.0005f)) return;
		frac = f;
		invalidate();
	}

	@Override
	protected void onDraw(@NonNull Canvas c) {
		float l = thick / 2, r = getWidth() - l, y = getHeight() / 2f;
		if (r <= l) return;
		float x = l + (r - l) * frac;
		boolean more = line.step(YoldaMotion.music() && (frac > 0f));
		p.setStrokeWidth(thick);
		p.setColor(bg);
		c.drawLine(Math.min(r, (frac > 0f) ? (x + thick) : l), y, r, y, p);
		if (frac > 0f) {
			p.setColor(fg);
			line.draw(c, p, l, x, y, Math.max(0f, Math.min(y - thick / 2, 4.5f * d)), 26 * d);
		}
		if (more) postInvalidateDelayed(YoldaMotion.pause(FRAME));
	}
}
