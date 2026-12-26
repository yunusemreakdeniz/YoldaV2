package me.aap.fermata.ui.view;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.view.View;

import androidx.annotation.NonNull;

/** Kartların büyük çizimleri (tasarım "Yolda Mercekli Liquid 2"): hava resmi ve yol çizgisi. Bitmap tutmaz. */
public final class YoldaHeroArt {
	private YoldaHeroArt() {
	}

	/** Hava resminin parçaları. */
	enum Sky {CLEAR, PARTLY, CLOUD, FOG, RAIN, SNOW, STORM}

	/** WMO hava kodundan resim. */
	static Sky skyOf(int code) {
		if (code <= 0) return Sky.CLEAR;
		if (code <= 2) return Sky.PARTLY;
		if (code == 3) return Sky.CLOUD;
		if (code <= 48) return Sky.FOG;
		if (code >= 95) return Sky.STORM;
		if (((code >= 71) && (code <= 77)) || (code == 85) || (code == 86)) return Sky.SNOW;
		return Sky.RAIN;
	}

	/** Yağış ya da sis: canlı gökyüzü bulut çizmez, resim ayrıca konur. */
	public static boolean wet(int code) {
		return switch (skyOf(code)) {
			case RAIN, SNOW, STORM, FOG -> true;
			default -> false;
		};
	}

	/** Güneş / ay, bulut, yağmur, kar, şimşek: hava koduna göre, verilen alana sığar. */
	@SuppressLint("ViewConstructor")
	public static final class Weather extends View {
		private final Sky sky;
		private final boolean night;
		private final YoldaMetal.Tone metal;
		private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
		private final Path cloud = new Path(), bolt = new Path();
		private Shader sun, body;
		private float u, x0, y0;

		public Weather(Context ctx, int code, boolean night) {
			super(ctx);
			sky = skyOf(code);
			this.night = night;
			metal = YoldaMetal.on(ctx) ? YoldaMetal.tone(ctx) : null;
			setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
		}

		@Override
		protected void onSizeChanged(int w, int h, int ow, int oh) {
			u = Math.min(w / 100f, h / 76f); // çizim 100×76 birimlik alanda
			x0 = (w - 100 * u) / 2;
			y0 = (h - 76 * u) / 2;
			float sx = (sky == Sky.CLEAR) ? 50 : 66, sy = (sky == Sky.CLEAR) ? 38 : 24, sr = (sky == Sky.CLEAR) ? 28 : 20;
			sun = new RadialGradient(sx - sr * .3f, sy - sr * .4f, sr * 1.7f,
					(metal != null) ? new int[]{metal.hi(), metal.m(), metal.lo()} : night ? new int[]{0xFFFFFFFF, 0xFFDCE6FF, 0xFFA9B8E8} : new int[]{0xFFFFF3C4, 0xFFFFD166, 0xFFFF9F43},
					null, Shader.TileMode.CLAMP);
			boolean dark = (sky == Sky.RAIN) || (sky == Sky.STORM);
			body = new LinearGradient(0, 14, 0, 62, dark ? 0xFFEAF1F8 : 0xFFFFFFFF, dark ? 0xFF8FA6BD : 0xFFA9CFE2,
					Shader.TileMode.CLAMP);
			if (metal != null) // koyu metal bulut, güneşin önünde seçilsin
				body = new LinearGradient(10, 14, 80, 66, YoldaStyle.calm(metal.lo(), .9f, dark ? .8f : 1.05f), metal.deep(), Shader.TileMode.CLAMP);
			cloud.reset();
			float dy = low() ? -4 : 2;
			cloud.addRoundRect(6, 34 + dy, 94, 62 + dy, 14, 14, Path.Direction.CW);
			cloud.addCircle(42, 34 + dy, 20, Path.Direction.CW);
			cloud.addCircle(66, 38 + dy, 14, Path.Direction.CW);
			bolt.reset();
			bolt.moveTo(52, 50);
			bolt.lineTo(42, 66);
			bolt.lineTo(50, 66);
			bolt.lineTo(46, 76);
			bolt.lineTo(60, 60);
			bolt.lineTo(52, 60);
			bolt.lineTo(57, 50);
			bolt.close();
		}

		/** Altında yağış var: bulut yukarıda dursun. */
		private boolean low() {
			return (sky == Sky.RAIN) || (sky == Sky.SNOW) || (sky == Sky.STORM) || (sky == Sky.FOG);
		}

		@Override
		protected void onDraw(@NonNull Canvas c) {
			if (u <= 0) return;
			c.save();
			c.translate(x0, y0);
			c.scale(u, u);
			p.setStyle(Paint.Style.FILL);
			p.setColor(0xFFFFFFFF);
			if ((sky == Sky.CLEAR) || (sky == Sky.PARTLY)) {
				float sx = (sky == Sky.CLEAR) ? 50 : 66, sy = (sky == Sky.CLEAR) ? 38 : 24, sr = (sky == Sky.CLEAR) ? 28 : 20;
				p.setShader(sun);
				c.drawCircle(sx, sy, sr, p);
				p.setShader(null);
				if (night) { // ayın lekeleri
					p.setColor(0x26304A86);
					c.drawCircle(sx - sr * .3f, sy - sr * .15f, sr * .2f, p);
					c.drawCircle(sx + sr * .25f, sy + sr * .3f, sr * .26f, p);
					c.drawCircle(sx + sr * .3f, sy - sr * .4f, sr * .13f, p);
				}
			}
			if (sky != Sky.CLEAR) {
				p.setColor(0xFFFFFFFF);
				p.setShader(body);
				c.drawPath(cloud, p);
				p.setShader(null);
				if (metal != null) { // üstüne vuran ışık
					c.save();
					c.clipPath(cloud);
					p.setColor(YoldaStyle.alpha(metal.hi(), .30f));
					c.drawCircle(36, low() ? 12 : 18, 22, p);
					c.restore();
				}
			}
			p.setStrokeCap(Paint.Cap.ROUND);
			switch (sky) {
				case RAIN -> {
					p.setColor((metal != null) ? metal.hi() : 0xFF8FD3FF);
					p.setStrokeWidth(3.4f);
					for (int i = 0; i < 4; i++) c.drawLine(26 + i * 16, 63, 22 + i * 16, 73, p);
				}
				case SNOW -> {
					p.setColor(0xFFFFFFFF);
					for (int i = 0; i < 4; i++) c.drawCircle(24 + i * 17, ((i & 1) == 0) ? 65 : 71, 2.8f, p);
				}
				case FOG -> {
					p.setColor(0xCCDCE8F2);
					p.setStrokeWidth(3f);
					c.drawLine(18, 65, 82, 65, p);
					c.drawLine(28, 73, 72, 73, p);
				}
				case STORM -> {
					p.setColor((metal != null) ? metal.hi() : 0xFFFFD166);
					c.drawPath(bolt, p);
				}
				default -> {
				}
			}
			c.restore();
		}
	}

	/** Yol çizgisi: solda çıkış, sağda varış; {@code at} (0-1) gidilen kısım, bulunulan yerde büyük nokta. */
	@SuppressLint("ViewConstructor")
	public static final class Route extends View {
		private final float at;
		private final int accent;
		private final YoldaMetal.Tone metal;
		private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
		private final Path all = new Path(), done = new Path();
		private final float[] a = new float[2], b = new float[2], m = new float[2];
		private float d;

		public Route(Context ctx, float at, int accent) {
			super(ctx);
			this.at = Math.max(0f, Math.min(1f, at));
			metal = YoldaMetal.on(ctx) ? YoldaMetal.tone(ctx) : null;
			this.accent = (metal != null) ? metal.lo() : (accent | 0xFF000000);
			setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
		}

		@Override
		protected void onSizeChanged(int w, int h, int ow, int oh) {
			d = getResources().getDisplayMetrics().density;
			float e = 13 * d, x = e, x2 = w - e, k = x2 - x, mid = h / 2f, r = Math.max(0, h / 2f - e);
			all.reset();
			all.moveTo(x, mid + r * .55f);
			all.cubicTo(x + k * .22f, mid + r * .7f, x + k * .24f, mid - r, x + k * .46f, mid - r * .55f);
			all.cubicTo(x + k * .62f, mid - r * .2f, x + k * .68f, mid + r, x + k * .84f, mid + r * .3f);
			all.quadTo(x + k * .92f, mid - r * .4f, x2, mid - r * .4f);
			PathMeasure pm = new PathMeasure(all, false);
			float len = pm.getLength();
			done.reset();
			pm.getSegment(0, len * at, done, true);
			pm.getPosTan(0, a, null);
			pm.getPosTan(len, b, null);
			pm.getPosTan(len * at, m, null);
		}

		private void dot(Canvas c, float[] o, float r, int color) {
			p.setStyle(Paint.Style.FILL);
			p.setColor(color);
			c.drawCircle(o[0], o[1], r * d, p);
		}

		@Override
		protected void onDraw(@NonNull Canvas c) {
			p.setStyle(Paint.Style.STROKE);
			p.setStrokeCap(Paint.Cap.ROUND);
			if (metal != null) { // asfalt: kenarları metal, ortasında kesik şerit
				p.setStrokeWidth(19 * d);
				p.setColor(metal.lo());
				c.drawPath(all, p);
				p.setStrokeWidth(15.5f * d);
				p.setColor(0xFF0E0C11);
				c.drawPath(all, p);
				p.setStrokeWidth(2.2f * d);
				p.setStrokeCap(Paint.Cap.BUTT);
				p.setPathEffect(new android.graphics.DashPathEffect(new float[]{11 * d, 9 * d}, 0));
				p.setColor(metal.hi());
				c.drawPath(all, p);
				p.setPathEffect(null);
				p.setStrokeCap(Paint.Cap.ROUND);
			}
			p.setStrokeWidth(7 * d);
			p.setColor(0x59FFFFFF);
			if (metal == null) c.drawPath(all, p);
			if (at > 0.01f) {
				p.setColor(0xFFFFFFFF);
				c.drawPath(done, p);
				dot(c, a, 8, 0xFFFFFFFF);
			}
			dot(c, b, 11, 0xFFFFFFFF);
			dot(c, b, 4.5f, accent);
			dot(c, m, 13, accent);
			dot(c, m, 8.5f, 0xFFFFFFFF);
		}
	}
}
