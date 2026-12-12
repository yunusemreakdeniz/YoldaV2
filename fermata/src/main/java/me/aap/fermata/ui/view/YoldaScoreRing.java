package me.aap.fermata.ui.view;

import android.content.Context;
import android.graphics.Typeface;
import android.view.View;

import androidx.annotation.NonNull;

/** Puan halkası: iz, puan kadar yay (85+ yeşil, 70+ sarı, altı turuncu), ortada sayı. */
public final class YoldaScoreRing extends View {
	private final int score;
	private final float textSp;
	private final android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
	private final android.graphics.RectF r = new android.graphics.RectF();

	public YoldaScoreRing(Context ctx, int score, float textSp) {
		super(ctx);
		this.score = Math.max(0, Math.min(100, score));
		this.textSp = textSp;
		setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
	}

	static int color(int score) {
		return (score >= 85) ? 0xFF6EE7B7 : (score >= 70) ? 0xFFFDE68A : 0xFFFDBA74;
	}

	@Override
	protected void onDraw(@NonNull android.graphics.Canvas c) {
		float w = getWidth(), h = getHeight(), d = getResources().getDisplayMetrics().density;
		float sw = Math.max(4 * d, Math.min(w, h) * 0.11f);
		r.set(sw / 2, sw / 2, w - sw / 2, h - sw / 2);
		p.setStyle(android.graphics.Paint.Style.STROKE);
		p.setStrokeWidth(sw);
		p.setStrokeCap(android.graphics.Paint.Cap.ROUND);
		p.setColor(0x1FFFFFFF);
		c.drawOval(r, p);
		p.setColor(color(score));
		c.drawArc(r, -90, 360f * score / 100f, false, p);
		p.setStyle(android.graphics.Paint.Style.FILL);
		p.setColor(0xFFFFFFFF);
		p.setTypeface(Typeface.DEFAULT_BOLD);
		p.setTextAlign(android.graphics.Paint.Align.CENTER);
		p.setTextSize(textSp * getResources().getDisplayMetrics().scaledDensity);
		android.graphics.Paint.FontMetrics fm = p.getFontMetrics();
		c.drawText(String.valueOf(score), w / 2, h / 2 - (fm.ascent + fm.descent) / 2, p);
	}
}
