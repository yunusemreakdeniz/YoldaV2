package me.aap.fermata.ui.view;

import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;

/**
 * Harita bütün ekranı kaplarken üstünde yüzen camların (saat, sol sütun, Merhaba Yolda, sayfa çubuğunun düğmeleri) altına
 * haritadaki kartlarla aynı koyu zemini çizer: yollar ve yazılar camın içinden okunmayı bozmaz. Camların kendisi değişmez.
 */
final class YoldaMapShade {
	private final ViewGroup host;
	private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Rect r = new Rect();
	private float k;
	private boolean on;
	private ValueAnimator an;

	YoldaMapShade(ViewGroup host) {
		this.host = host;
	}

	void set(boolean want) {
		if (on == want) return;
		on = want;
		if (an != null) an.cancel();
		if (want) {
			p.setColor(YoldaMap.glass(host.getContext()));
			float d = host.getResources().getDisplayMetrics().density;
			p.setShadowLayer(12 * d, 0, 3 * d, 0x73000000);
		}
		if (YoldaMotion.still()) {
			k = want ? 1 : 0;
			host.invalidate();
			return;
		}
		an = ValueAnimator.ofFloat(k, want ? 1 : 0);
		an.setDuration(want ? 420 : 260);
		an.addUpdateListener(x -> {
			k = (float) x.getAnimatedValue();
			host.invalidate();
		});
		an.start();
	}

	boolean on() {
		return on;
	}

	/** Kabın çocukları çizilmeden önce. {@code radius}: px; büyük değer: tam yuvarlak uç. */
	void draw(@NonNull Canvas c, float radius, View... parts) {
		if (k <= 0) return;
		int a = p.getAlpha();
		p.setAlpha(Math.round(a * k));
		for (View v : parts) {
			if ((v == null) || (v.getVisibility() != View.VISIBLE) || (v.getWidth() == 0)) continue;
			r.set(0, 0, v.getWidth(), v.getHeight());
			host.offsetDescendantRectToMyCoords(v, r);
			float q = Math.min(radius, Math.min(r.width(), r.height()) / 2f);
			c.drawRoundRect(r.left, r.top, r.right, r.bottom, q, q, p);
		}
		p.setAlpha(a);
	}
}
