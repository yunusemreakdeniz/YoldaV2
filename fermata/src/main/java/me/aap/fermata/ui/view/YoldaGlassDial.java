package me.aap.fermata.ui.view;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.graphics.Typeface;
import android.view.View;

import androidx.annotation.NonNull;

import java.util.Calendar;

import me.aap.fermata.ui.fragment.YoldaKokpitPalette;

/**
 * Bekleme saatinin cam kadranı: arkasında temanın ışığı, üstünde ışık kıran cam disk, saniyeyle dolan ışıklı çizgiler.
 * Gece modunda cam söner, yalnız ibreler ve ince bir halka sıcak renkte kalır. Gölgelendiriciler boy ya da renk
 * değişmedikçe yeniden kurulmaz.
 */
final class YoldaGlassDial {
	/** Gece modunun yazı rengi: mavisi az, sıcak. */
	static final int NIGHT_INK = 0xFFE8C9A0;
	private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final float d;
	private final int rim;
	private final boolean liquid;
	private Shader glow, body, edge, gloss, floor;
	private float kx, ky, kr;
	private int kc;
	private boolean kn;
	/** Işığın kadrana göre yarıçapı (önizlemede dar: kutusunun kenarında kesilmesin). */
	private float spread = 1.4f;

	YoldaGlassDial(Context ctx) {
		d = ctx.getResources().getDisplayMetrics().density;
		liquid = YoldaGlass.liquid(ctx);
		rim = YoldaGlass.rim(ctx);
	}

	private static int a(int c, float f) {
		return (Math.round(Math.max(0, Math.min(1, f)) * 255) << 24) | (c & 0xFFFFFF);
	}

	private void build(float cx, float cy, float r, int accent, boolean night) {
		if ((glow != null) && (kx == cx) && (ky == cy) && (kr == r) && (kc == accent) && (kn == night)) return;
		kx = cx;
		ky = cy;
		kr = r;
		kc = accent;
		kn = night;
		float g = night ? 0.10f : 0.55f;
		glow = new RadialGradient(cx, cy, r * spread, new int[]{a(accent, g), a(accent, g), a(accent, g * 0.45f), a(accent, g * 0.14f), a(accent, 0)},
				new float[]{0f, 0.98f / spread, (1 + (spread - 1) * 0.3f) / spread, (1 + (spread - 1) * 0.65f) / spread, 1f}, Shader.TileMode.CLAMP);
		int dark = YoldaKokpitPalette.blend(accent, 0xFF05040A, 0.86f);
		int light = YoldaKokpitPalette.blend(dark, 0xFFFFFFFF, liquid ? 0.30f : 0.10f);
		int back = YoldaKokpitPalette.blend(dark, accent, liquid ? 0.45f : 0.20f);
		body = night ? new RadialGradient(cx, cy, r, new int[]{0xB3060509, 0xD9030204}, null, Shader.TileMode.CLAMP)
				: new LinearGradient(cx - r * 0.7f, cy - r * 0.7f, cx + r * 0.7f, cy + r * 0.7f,
				new int[]{a(light, liquid ? 0.62f : 0.86f), a(dark, liquid ? 0.58f : 0.88f), a(back, liquid ? 0.66f : 0.88f)},
				null, Shader.TileMode.CLAMP);
		float k = night ? 0.30f : 1f;
		int rc = night ? NIGHT_INK : rim;
		// ışık sol üstten gelir, sağ altta geri yansır
		edge = new SweepGradient(cx, cy, new int[]{a(rc, 0.55f * k), a(rc, 0.80f * k), a(rc, 0.18f * k), a(rc, 0.30f * k), a(rc, k),
				a(rc, 0.30f * k), a(rc, 0.14f * k), a(rc, 0.55f * k)}, new float[]{0f, 0.125f, 0.27f, 0.48f, 0.625f, 0.77f, 0.90f, 1f});
		gloss = new LinearGradient(0, cy - r, 0, cy + r * 0.05f, a(0xFFFFFF, liquid ? 0.20f : 0.08f), a(0xFFFFFF, 0f), Shader.TileMode.CLAMP);
		floor = new RadialGradient(0, 0, 1f, new int[]{a(YoldaKokpitPalette.blend(accent, 0xFFFFFFFF, 0.35f), 0.55f), a(accent, 0.16f), a(accent, 0f)},
				new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP);
	}

	/**
	 * @param ring   şarkının ilerlemesi kenarda gösterilecek: saniye çizgileri sönük kalır
	 * @param second saniyeyle dolan ışık ve saniye ibresi (gece yok)
	 */
	void draw(Canvas cv, float cx, float cy, float r, int accent, boolean night, boolean simple, boolean ring, boolean second) {
		build(cx, cy, r, accent, night);
		p.setStyle(Paint.Style.FILL);
		p.setColor(0xFFFFFFFF);
		p.setShader(glow);
		cv.drawCircle(cx, cy, r * spread, p);
		if (!night) { // camdan geçen ışık alt kenarın dışına düşer
			cv.save();
			cv.translate(cx, cy + r * 1.02f);
			cv.scale(r * 0.62f, r * 0.15f);
			p.setShader(floor);
			cv.drawCircle(0, 0, 1f, p);
			cv.restore();
		}
		p.setShader(body);
		cv.drawCircle(cx, cy, r, p);
		if (!night) { // üst yarıda parlama
			p.setShader(gloss);
			cv.drawOval(cx - r * 0.80f, cy - r * 0.965f, cx + r * 0.80f, cy + r * 0.05f, p);
		}
		p.setStyle(Paint.Style.STROKE);
		p.setShader(edge);
		p.setStrokeWidth((night ? 1.5f : 3f) * d);
		cv.drawCircle(cx, cy, r - 1.5f * d, p);
		p.setShader(null);
		if (!night && liquid) { // kenarda kırılan ikinci ince çizgi
			p.setStrokeWidth(d);
			p.setColor(a(rim, 0.12f));
			cv.drawCircle(cx, cy, r - 7 * d, p);
		}

		Calendar c = Calendar.getInstance();
		int hh = c.get(Calendar.HOUR), mm = c.get(Calendar.MINUTE), ss = c.get(Calendar.SECOND);
		int ink = night ? NIGHT_INK : 0xFFFFFFFF, lit = YoldaKokpitPalette.blend(accent, 0xFFFFFFFF, 0.45f);
		// 60 ince çizgi; geçen saniyeler temanın renginde yanar
		p.setStrokeCap(Paint.Cap.ROUND);
		float o = r - (ring ? 17 : 13) * d;
		int step = night ? 5 : 1;
		for (int i = 0; i < 60; i += step) {
			boolean major = i % 5 == 0, on = second && !ring && (i <= ss);
			float len = major ? r * 0.085f : r * 0.045f;
			double ang = Math.toRadians(i * 6);
			float sx = (float) Math.sin(ang), sy = (float) -Math.cos(ang);
			p.setStrokeWidth((major ? 3f : 1.6f) * d);
			p.setColor(night ? a(ink, (i % 15 == 0) ? 0.75f : 0.35f) : on ? a(lit, major ? 1f : 0.9f) : a(ink, major ? 0.72f : 0.26f));
			cv.drawLine(cx + sx * (o - len), cy + sy * (o - len), cx + sx * o, cy + sy * o, p);
		}
		if (!simple) {
			p.setStyle(Paint.Style.FILL);
			p.setTextAlign(Paint.Align.CENTER);
			p.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
			p.setTextSize(r * 0.165f);
			float nr = r * 0.70f - (ring ? 4 * d : 0), off = p.getTextSize() * 0.35f;
			for (int i = 1; i <= 12; i++) {
				boolean main = i % 3 == 0;
				double ang = Math.toRadians(i * 30);
				p.setColor(a(ink, night ? (main ? 0.62f : 0.30f) : main ? 0.96f : 0.55f));
				cv.drawText(String.valueOf(i), cx + (float) Math.sin(ang) * nr, cy - (float) Math.cos(ang) * nr + off, p);
			}
			p.setTypeface(Typeface.DEFAULT);
		}
		p.setStyle(Paint.Style.STROKE);
		hand(cv, cx, cy, (hh + mm / 60f) * 30f, r * 0.48f, r * 0.055f, ink, night);
		hand(cv, cx, cy, (mm + ss / 60f) * 6f, r * 0.74f, r * 0.038f, ink, night);
		if (second) {
			p.setColor(lit);
			p.setStrokeWidth(2 * d);
			line(cv, cx, cy, ss * 6f, -r * 0.16f, r * 0.80f);
		}
		p.setStyle(Paint.Style.FILL);
		p.setColor(night ? a(ink, 0.9f) : 0xFFFFFFFF);
		cv.drawCircle(cx, cy, r * 0.048f, p);
		p.setColor(night ? 0xFF0A0708 : lit);
		cv.drawCircle(cx, cy, r * 0.024f, p);
	}

	/** İbre: merkezde ince sap, ucunda dolgun kapsül. */
	private void hand(Canvas cv, float cx, float cy, float deg, float len, float w, int ink, boolean night) {
		w = Math.max(w, 4 * d);
		if (!night) { // yumuşak gölge
			p.setColor(0x40000000);
			p.setStrokeWidth(w + 3 * d);
			cv.save();
			cv.translate(0, 2 * d);
			line(cv, cx, cy, deg, len * 0.24f, len);
			cv.restore();
		}
		p.setColor(night ? a(ink, 0.92f) : ink);
		p.setStrokeWidth(Math.max(2.5f * d, w * 0.36f));
		line(cv, cx, cy, deg, 0, len * 0.3f);
		p.setStrokeWidth(w);
		line(cv, cx, cy, deg, len * 0.24f, len);
	}

	private void line(Canvas cv, float cx, float cy, float deg, float from, float to) {
		double ang = Math.toRadians(deg);
		float sx = (float) Math.sin(ang), sy = (float) -Math.cos(ang);
		cv.drawLine(cx + sx * from, cy + sy * from, cx + sx * to, cy + sy * to, p);
	}

	/** Gece modu düğmesinin simgesi: hilâl ya da güneş. */
	static void sign(Canvas cv, Paint p, float cx, float cy, float r, int color, boolean moon) {
		p.setShader(null);
		p.setColor(color);
		p.setStyle(Paint.Style.FILL);
		if (moon) {
			Path m = new Path(), cut = new Path();
			m.addCircle(cx, cy, r, Path.Direction.CW);
			cut.addCircle(cx + r * 0.52f, cy - r * 0.34f, r * 0.82f, Path.Direction.CW);
			m.op(cut, Path.Op.DIFFERENCE);
			cv.drawPath(m, p);
			return;
		}
		cv.drawCircle(cx, cy, r * 0.5f, p);
		p.setStyle(Paint.Style.STROKE);
		p.setStrokeCap(Paint.Cap.ROUND);
		p.setStrokeWidth(r * 0.2f);
		for (int i = 0; i < 8; i++) {
			double g = Math.toRadians(i * 45);
			float sx = (float) Math.sin(g), sy = (float) -Math.cos(g);
			cv.drawLine(cx + sx * r * 0.78f, cy + sy * r * 0.78f, cx + sx * r, cy + sy * r, p);
		}
		p.setStyle(Paint.Style.FILL);
	}

	/** Ayar penceresindeki önizleme: seçili yüz ve gece hâli, gerçek kadranla aynı çizim. */
	@SuppressLint("ViewConstructor")
	static final class Preview extends View {
		private final YoldaGlassDial dial;
		private final boolean simple, night;
		private final int accent;

		Preview(Context ctx, boolean simple, boolean night) {
			super(ctx);
			dial = new YoldaGlassDial(ctx);
			dial.spread = 1.12f;
			this.simple = simple;
			this.night = night;
			accent = YoldaIdleClock.tint(ctx, night);
		}

		@Override
		protected void onDraw(@NonNull Canvas cv) {
			float r = Math.min(getWidth(), getHeight()) / 2f / 1.12f;
			dial.draw(cv, getWidth() / 2f, getHeight() / 2f, r, accent, night, simple, false, !night);
		}
	}
}
