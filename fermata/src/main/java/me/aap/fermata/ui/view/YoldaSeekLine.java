package me.aap.fermata.ui.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Yolda ilerleme çubuğu: kalın, yuvarlak uçlu, tutamaklı. Dokunma alanı görünen çizgiden çok daha geniş
 * (görünüm yüksekliğinin tamamı); sürüklerken çizgi kalınlaşır, tutamak büyür. Sürüklerken {@link Listener#onDrag}
 * (gidilecek yeri göstermek için), bırakınca {@link Listener#onSeek} çağrılır.
 */
public class YoldaSeekLine extends View {
	public interface Listener {
		void onDrag(float frac);

		void onSeek(float frac);
	}

	private final Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Paint fg = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Paint knob = new Paint(Paint.ANTI_ALIAS_FLAG);
	private float frac;
	private boolean dragging;
	private boolean seekable = true;
	/** Çizginin dikey konumu: 0.5 ortada, 1'e yakın altta. */
	private float lineY = 0.5f;
	private float inset;
	private float thin = 6;
	/** Çalan kısım sesle hafifçe dalgalansın (büyük oynatıcı). */
	private boolean wave;
	/** Çalan kısım tek tonda ince dalga demeti (Tek Cam ana sayfası); altında geçen ve toplam süre. */
	private boolean bundle, times;
	private final YoldaWave.Line line = new YoldaWave.Line();
	private final Paint wp = new Paint(Paint.ANTI_ALIAS_FLAG);
	@Nullable
	private Listener listener;
	/** Sürüklerken parmağın üstünde gidilecek süre (şarkının süresi, ms); yazı yoksa null. */
	@Nullable
	private java.util.function.LongSupplier bubble;
	private final Paint tp = new Paint(Paint.ANTI_ALIAS_FLAG);
	private long soughtAt;

	public YoldaSeekLine(Context ctx) {
		super(ctx);
		float d = getResources().getDisplayMetrics().density;
		bg.setColor(0x47FFFFFF);
		fg.setColor(0xFFFFFFFF);
		knob.setColor(0xFFFFFFFF);
		// gölge yok: yazılımla çizim katmanı gerektiriyordu (akıcılık)
		thin = 6 * d;
		inset = 8 * d;
		setContentDescription("İlerleme");
	}

	public void setListener(@Nullable Listener l) {
		listener = l;
	}

	/** Çizginin konumu ve kenar boşluğu (oynatıcı çubuğunda alt kenara oturur). */
	public void setLine(float yFrac, float insetPx, float thicknessPx) {
		lineY = yFrac;
		inset = insetPx;
		thin = thicknessPx;
		invalidate();
	}

	public void setWave(boolean w) {
		if (wave == w) return;
		wave = w;
		invalidate();
	}

	public void setBundle(boolean b) {
		if (bundle == b) return;
		bundle = b;
		invalidate();
	}

	/** Çizginin altında geçen ve toplam süre ({@link #setBubble} süresiyle). */
	public void setTimes(boolean t) {
		if (times == t) return;
		times = t;
		invalidate();
	}

	public void setColors(int track, int played) {
		bg.setColor(track);
		fg.setColor(played);
		invalidate();
	}

	public void setBubble(@Nullable java.util.function.LongSupplier durationMs) {
		bubble = durationMs;
	}

	public void setSeekable(boolean s) {
		seekable = s;
	}

	public boolean isDragging() {
		return dragging;
	}

	public void setProgress(float f) {
		// sardıktan sonra oynatıcı yeni yerine geçene dek eski yer bildiriliyor: çizgi geri sıçramasın
		if (dragging || (android.os.SystemClock.uptimeMillis() - soughtAt < 900)) return;
		f = Math.max(0f, Math.min(1f, f));
		if (Math.abs(f - frac) > 0.0005f) {
			frac = f;
			invalidate();
		}
	}

	@Override
	protected void onDraw(@NonNull Canvas c) {
		float l = inset, r = getWidth() - inset;
		if (r <= l) return;
		float h = dragging ? thin * 1.6f : thin;
		float y = getHeight() * lineY;
		float x = l + (r - l) * frac;
		if (wave) { // kalan kısım düz, çalan kısım dalgalı (sürüklerken düzleşir)
			boolean more = line.step(!dragging && YoldaMotion.music());
			float d = getResources().getDisplayMetrics().density;
			c.drawRoundRect(x, y - h / 2, r, y + h / 2, h, h, bg);
			wp.setStyle(Paint.Style.STROKE);
			wp.setStrokeCap(Paint.Cap.ROUND);
			wp.setStrokeJoin(Paint.Join.ROUND);
			wp.setStrokeWidth(h * 0.85f);
			wp.setColor(fg.getColor());
			if (bundle) line.bundle(c, wp, l + h / 2, x, y, 11 * d, 62 * d, 7, 1.1f * d, h);
			else line.draw(c, wp, l + h / 2, x, y, 5.5f * d, 30 * d);
			if (times) times(c, l, r, y, d);
			if (seekable) c.drawCircle(x, y, dragging ? thin * 2.2f : thin * 1.35f, knob);
			bubble(c, x, y);
			if (more) postInvalidateDelayed(YoldaMotion.pause(YoldaWave.FRAME));
			return;
		}
		c.drawRoundRect(l, y - h / 2, r, y + h / 2, h, h, bg);
		c.drawRoundRect(l, y - h / 2, Math.max(l + h, x), y + h / 2, h, h, fg);
		if (seekable) c.drawCircle(x, y, dragging ? thin * 2.2f : thin * 1.35f, knob);
		bubble(c, x, y);
	}

	private void times(Canvas c, float l, float r, float y, float d) {
		long ms = (bubble == null) ? 0 : bubble.getAsLong();
		if (ms <= 0) return;
		tp.setTextSize(14 * d);
		tp.setFakeBoldText(true);
		tp.setColor(0xE6FFFFFF);
		tp.setShadowLayer(4 * d, 0, d, 0xC0000000);
		float b = y + 30 * d;
		tp.setTextAlign(Paint.Align.LEFT);
		c.drawText(me.aap.fermata.ui.fragment.MusicFragment.fmt((long) (ms * frac) / 1000), l, b, tp);
		tp.setTextAlign(Paint.Align.RIGHT);
		c.drawText(me.aap.fermata.ui.fragment.MusicFragment.fmt(ms / 1000), r, b, tp);
		tp.clearShadowLayer();
	}

	private void bubble(Canvas c, float x, float y) {
		if (!dragging || (bubble == null)) return;
		long ms = bubble.getAsLong();
		if (ms <= 0) return;
		float d = getResources().getDisplayMetrics().density;
		String s = me.aap.fermata.ui.fragment.MusicFragment.fmt((long) (ms * frac) / 1000);
		tp.setTextSize(17 * d);
		tp.setFakeBoldText(true);
		tp.setTextAlign(Paint.Align.CENTER);
		float w = tp.measureText(s) / 2 + 12 * d, cx = Math.max(w, Math.min(getWidth() - w, x)), b = y - 16 * d, t = b - 32 * d;
		tp.setColor(0xF2FFFFFF);
		c.drawRoundRect(cx - w, t, cx + w, b, 16 * d, 16 * d, tp);
		tp.setColor(0xFF14141A);
		c.drawText(s, cx, (t + b) / 2 - (tp.ascent() + tp.descent()) / 2, tp);
	}

	@Override
	public boolean onTouchEvent(MotionEvent e) {
		if (!seekable) return false;
		float l = inset, r = getWidth() - inset;
		float f = Math.max(0f, Math.min(1f, (e.getX() - l) / Math.max(1f, r - l)));
		switch (e.getActionMasked()) {
			case MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
				dragging = true;
				if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
				frac = f;
				invalidate();
				if (listener != null) listener.onDrag(f);
				return true;
			}
			case MotionEvent.ACTION_UP -> {
				dragging = false;
				soughtAt = android.os.SystemClock.uptimeMillis();
				frac = f;
				invalidate();
				if (listener != null) listener.onSeek(f);
				return true;
			}
			case MotionEvent.ACTION_CANCEL -> {
				dragging = false;
				invalidate();
				return true;
			}
		}
		return false;
	}
}
