package me.aap.fermata.ui.view;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.view.View;
import android.view.ViewOutlineProvider;

import androidx.annotation.NonNull;

import java.util.Random;

/**
 * Kartı kenardan kenara dolduran manzara: Namaz'da günün o anki göğü, güneşin / ayın gerçek yeri ve cami; Akaryakıt'ta
 * istasyon; Radar'da yol, kameranın direği gerçek uzaklığında; Hava'da (metal) o anki gök; Spor'da stadyum. Resim durur (yalnız veri değişince yeniden çizilir), yazı
 * solda, manzaranın asıl parçası sağdadır. Metal görünümde renkler seçilen madene döner.
 */
@SuppressLint("ViewConstructor")
public final class YoldaScenery extends View {
	public static final int PRAYER = 1, FUEL = 2, RADAR = 3, WEATHER = 4, SPORTS = 5;

	private final int kind;
	private final float den;
	private final YoldaMetal.Tone metal;
	private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Path path = new Path();
	private final RectF o = new RectF();
	/** Namaz: şu an ve altı vakit (dakika). Radar: uzaklık (m), sınır, aşıldı mı (0/1). Akaryakıt: gece mi (0/1). Hava: gece mi, hava kodu. */
	private float[] v;
	private float foot;

	public YoldaScenery(Context ctx, int kind, float... v) {
		super(ctx);
		this.kind = kind;
		this.v = v.clone();
		den = ctx.getResources().getDisplayMetrics().density;
		metal = YoldaMetal.on(ctx) ? YoldaMetal.tone(ctx) : null;
		setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
		p.setTextAlign(Paint.Align.CENTER);
	}

	/** Köşeleri kartın köşesi gibi yuvarlar; camın ince ışıklı kenarı manzaranın üstünde de durur. */
	public YoldaScenery rounded(float radPx) {
		if (YoldaGlass.liquid(getContext())) setForeground(YoldaGlass.rimOnly(getContext(), radPx));
		setClipToOutline(true);
		setOutlineProvider(new ViewOutlineProvider() {
			@Override
			public void getOutline(View x, Outline ol) {
				ol.setRoundRect(0, 0, x.getWidth(), x.getHeight(), radPx);
			}
		});
		return this;
	}

	/** Alt düğmelerin kapladığı yer (px): ufuk bunun üstünde kalır. */
	public YoldaScenery footer(float px) {
		foot = px;
		return this;
	}

	public void set(float... n) {
		if (java.util.Arrays.equals(v, n)) return;
		v = n.clone();
		invalidate();
	}

	@Override
	protected void onDraw(@NonNull Canvas c) {
		int w = getWidth(), h = getHeight();
		if ((w < 2) || (h < 2)) return;
		switch (kind) {
			case PRAYER -> prayer(c, w, h);
			case FUEL -> fuel(c, w, h);
			case WEATHER -> weather(c, w, h);
			case SPORTS -> stadium(c, w, h);
			default -> radar(c, w, h);
		}
		// yazının arkası: soldan sağa ve düğmelerin altında koyulaşır
		p.setAlpha(255);
		p.setStyle(Paint.Style.FILL);
		if (kind == SPORTS) fill(new LinearGradient(0, 0, 0, h, 0x59080A10, 0x40080A10, Shader.TileMode.CLAMP)); // skor ortada
		else fill(new LinearGradient(0, 0, w * .68f, 0, new int[]{0xB3080A10, 0x73080A10, 0x00080A10}, new float[]{0, .55f, 1}, Shader.TileMode.CLAMP));
		c.drawRect(0, 0, w, h, p);
		fill(new LinearGradient(0, h * .5f, 0, h, 0x00080A10, 0x99080A10, Shader.TileMode.CLAMP));
		c.drawRect(0, h * .5f, w, h, p);
		p.setShader(null);
		if (kind == SPORTS) lamps(c, w, h);
		if ((kind == WEATHER) && (foot > 0)) { // saatlerin arkası: gündüz göğü açık renk, beyaz yazı kayboluyordu
			fill(new LinearGradient(0, h - foot * 1.25f, 0, h - foot * .85f, 0x00080A10, 0x59080A10, Shader.TileMode.CLAMP));
			c.drawRect(0, h - foot * 1.25f, w, h, p);
			p.setShader(null);
		}
	}

	// ---- Ortak ----

	/** Metal görünümde renk, aynı parlaklıkta madenin rengine yaklaşır. */
	private int t(int col) {
		if (metal == null) return col;
		float l = (.299f * ((col >> 16) & 255) + .587f * ((col >> 8) & 255) + .114f * (col & 255)) / 255f;
		int to = (l < .5f) ? YoldaRoad.mix(metal.ink(), metal.m(), l * 2) : YoldaRoad.mix(metal.m(), metal.hi(), (l - .5f) * 2);
		return (YoldaRoad.mix(col, to, .72f) & 0xFFFFFF) | (col & 0xFF000000);
	}

	/** Gölgelendirici boyanın o anki saydamlığıyla çarpılıyor: yıldızların soluk rengi zemine geçip sahneyi söndürüyordu. */
	private void fill(Shader s) {
		p.setColor(0xFF000000);
		p.setShader(s);
	}

	private static int al(int col, float a) {
		return (col & 0xFFFFFF) | (Math.round(255 * Math.max(0, Math.min(1, a))) << 24);
	}

	private void sky(Canvas c, int w, float hor, int top, int bottom) {
		p.setStyle(Paint.Style.FILL);
		fill(new LinearGradient(0, 0, 0, hor, t(top), t(bottom), Shader.TileMode.CLAMP));
		c.drawRect(0, 0, w, hor + 1, p);
		p.setShader(null);
	}

	private void glow(Canvas c, float x, float y, float r, int col, float a) {
		if (a <= 0) return;
		int k = t(col);
		p.setStyle(Paint.Style.FILL);
		fill(new RadialGradient(x, y, r, new int[]{al(k, a), al(k, a * .35f), al(k, 0)}, new float[]{0, .4f, 1}, Shader.TileMode.CLAMP));
		c.drawCircle(x, y, r, p);
		p.setShader(null);
	}

	private void stars(Canvas c, int w, float hor, float a) {
		if (a <= .02f) return;
		Random r = new Random(7);
		p.setStyle(Paint.Style.FILL);
		for (int i = 0; i < 70; i++) {
			float x = r.nextFloat() * w, y = r.nextFloat() * hor * .8f, s = (.5f + r.nextFloat() * .8f) * den;
			p.setColor(al(0xFFFFFFFF, a * (.25f + .6f * r.nextFloat()) * (1 - y / hor)));
			c.drawCircle(x, y, s, p);
		}
	}

	/** Uzak sırt: birkaç dalganın toplamı, her açılışta aynı. */
	private void hills(Canvas c, int w, int h, float base, float amp, float seed, int col) {
		path.rewind();
		path.moveTo(0, h);
		for (int i = 0; i <= 48; i++) {
			float x = i / 48f, y = (float) (Math.sin(x * 5.1 + seed) * .5 + Math.sin(x * 11.7 + seed * 2.3) * .3 + Math.sin(x * 23 + seed) * .12);
			path.lineTo(x * w, base - amp * (.5f + .5f * y));
		}
		path.lineTo(w, h);
		path.close();
		p.setStyle(Paint.Style.FILL);
		p.setColor(t(col));
		c.drawPath(path, p);
	}

	// ---- Namaz ----

	/** Göğün rengi, vakitlerin arasında yumuşakça geçer: gece, tan, gündüz, ikindi, gün batımı. */
	private static int[] skyAt(float now, float[] m) {
		float[] at = {0, m[1] - 30, m[2], m[2] + 70, m[4], m[5] - 40, m[5] + 8, m[6], 1440};
		int[] tops = {0xFF070B1E, 0xFF0B1230, 0xFF2D3F78, 0xFF2A6FB2, 0xFF2F6BA8, 0xFF3B4F8A, 0xFF2A2456, 0xFF0B1030, 0xFF070B1E};
		int[] lows = {0xFF1B2650, 0xFF24305F, 0xFFE9A27C, 0xFF8FBCDD, 0xFF9DC0D6, 0xFFF0B070, 0xFFD0695E, 0xFF2A2E62, 0xFF1B2650};
		for (int i = 1; i < at.length; i++) {
			if ((now > at[i]) && (i < at.length - 1)) continue;
			float k = (at[i] <= at[i - 1]) ? 1 : Math.max(0, Math.min(1, (now - at[i - 1]) / (at[i] - at[i - 1])));
			return new int[]{YoldaRoad.mix(tops[i - 1], tops[i], k), YoldaRoad.mix(lows[i - 1], lows[i], k)};
		}
		return new int[]{tops[0], lows[0]};
	}

	/** Güneşin (gündüz) ya da ayın (gece) yolundaki yeri, 0…1. */
	static float along(float now, float rise, float set) {
		if ((now >= rise) && (now <= set)) return (now - rise) / Math.max(1, set - rise);
		float night = 1440 - (set - rise), in = (now > set) ? (now - set) : (now + 1440 - set);
		return Math.max(0, Math.min(1, in / Math.max(1, night)));
	}

	private void prayer(Canvas c, int w, int h) {
		if (v.length < 7) return;
		float now = v[0], rise = v[2], set = v[5], hor = (h - foot) * .90f;
		boolean day = (now >= rise) && (now <= set);
		int[] s = skyAt(now, v);
		sky(c, w, hor, s[0], s[1]);
		float dark = day ? 0 : 1;
		if (!day) stars(c, w, hor, .9f);
		// günün yayı: gerçek vakitler üstünde nokta, güneş / ay şimdiki yerinde
		float l = w * .46f, r = w * .97f, topY = Math.max(24 * den, hor * .17f), f = along(now, rise, set);
		path.rewind();
		for (int i = 0; i <= 40; i++) {
			float k = i / 40f, x = l + (r - l) * k, y = hor - (hor - topY) * (float) Math.sin(Math.PI * k);
			if (i == 0) path.moveTo(x, y);
			else path.lineTo(x, y);
		}
		p.setStyle(Paint.Style.STROKE);
		p.setStrokeWidth(1.5f * den);
		p.setColor(0x4DFFFFFF);
		c.drawPath(path, p);
		p.setStyle(Paint.Style.FILL);
		for (int i = 1; i <= 6; i++) {
			boolean mine = (v[i] >= rise) && (v[i] <= set);
			if (mine != day) continue; // gündüz: güneş, öğle, ikindi, akşam; gece: yatsı, imsak
			float k = along(v[i], rise, set);
			if ((k < .04f) || (k > .96f)) continue;
			p.setColor(0xD9FFFFFF);
			c.drawCircle(l + (r - l) * k, hor - (hor - topY) * (float) Math.sin(Math.PI * k), 3f * den, p);
		}
		float x = l + (r - l) * f, y = hor - (hor - topY) * (float) Math.sin(Math.PI * f), rr = 11 * den;
		if (day) {
			glow(c, x, y, 74 * den, 0xFFFFE0A6, .85f);
			p.setColor(t(0xFFFFF4DA));
			c.drawCircle(x, y, rr, p);
		} else {
			glow(c, x, y, 56 * den, 0xFFC9D6FF, .5f);
			moon(c, x, y, rr);
		}
		int far = YoldaRoad.mix(s[1], 0xFF0A0E1C, day ? .42f : .55f), near = YoldaRoad.mix(s[1], 0xFF080B16, day ? .72f : .82f);
		hills(c, w, h, hor + 2 * den, 26 * den, 1.3f, far);
		mosque(c, w * .76f, hor + 6 * den, Math.min(hor * .62f, w * .20f), near, dark > 0);
		hills(c, w, h, hor + 16 * den, 14 * den, 4.2f, near);
	}

	private void moon(Canvas c, float x, float y, float r) {
		path.rewind();
		path.addCircle(x, y, r, Path.Direction.CW);
		Path cut = new Path();
		cut.addCircle(x + r * .52f, y - r * .22f, r * .86f, Path.Direction.CW);
		path.op(cut, Path.Op.DIFFERENCE);
		p.setStyle(Paint.Style.FILL);
		p.setColor(t(0xFFF3F0E2));
		c.drawPath(path, p);
	}

	// ---- Hava ----

	/** O anki gök: açıkta güneş / ay, buluta göre bulutlar, yağışta damla ya da kar, altta sırtlar ve gece şehrin ışıkları. */
	private void weather(Canvas c, int w, int h) {
		boolean night = (v.length > 0) && (v[0] > 0);
		YoldaHeroArt.Sky k = YoldaHeroArt.skyOf((v.length > 1) ? Math.round(v[1]) : 0);
		boolean clear = (k == YoldaHeroArt.Sky.CLEAR) || (k == YoldaHeroArt.Sky.PARTLY), wet = !clear && (k != YoldaHeroArt.Sky.CLOUD);
		int top, low;
		if (night) {
			top = clear ? 0xFF070B1E : 0xFF0B0F1C;
			low = clear ? 0xFF31407C : 0xFF2B3550;
		} else {
			top = clear ? 0xFF2465A8 : wet ? 0xFF2E3B52 : 0xFF45566E;
			low = clear ? 0xFF6F9FC4 : wet ? 0xFF5C6B82 : 0xFF7C8CA0;
		}
		float hor = h - foot * .62f, open = h - foot, x = w * .82f, y = Math.max(open * .46f, 34 * den), r = Math.max(16 * den, Math.min(34 * den, open * .22f));
		sky(c, w, h, top, low);
		if (night && clear) stars(c, w, hor, .9f);
		if (clear) {
			if (night) {
				glow(c, x, y, r * 4.4f, 0xFFC9D6FF, .5f);
				moon(c, x, y, r);
			} else {
				glow(c, x, y, r * 5.2f, 0xFFFFE0A6, .9f);
				p.setStyle(Paint.Style.FILL);
				p.setColor(t(0xFFFFF4DA));
				c.drawCircle(x, y, r, p);
			}
		}
		int cl = night ? 0xFF8A97BE : wet ? 0xFFB4BFCE : 0xFFF6F9FD, cd = night ? 0xFF3A4668 : wet ? 0xFF5E6C82 : 0xFFB4C4D6;
		if (k == YoldaHeroArt.Sky.PARTLY) {
			cloud(c, x - r * 1.05f, y + r * .95f, r * 1.05f, cl, cd, .94f);
			cloud(c, x + r * 2f, y + r * .1f, r * .62f, cl, cd, .7f);
		} else if (!clear) {
			cloud(c, w * .58f, y - r * .5f, r * .8f, cl, cd, .55f);
			cloud(c, w * .94f, y - r * .35f, r * .95f, cl, cd, .7f);
			cloud(c, w * .77f, y + r * .15f, r * 1.4f, cl, cd, .96f);
		}
		hills(c, w, h, hor, 34 * den, 2.1f, YoldaRoad.mix(low, 0xFF0A0E1C, night ? .52f : .40f));
		if (k == YoldaHeroArt.Sky.FOG) for (int i = 0; i < 4; i++) { // sırtların önünde yatay sis
			float fy = hor - (34 - i * 16) * den;
			p.setStyle(Paint.Style.FILL);
			fill(new LinearGradient(0, fy, 0, fy + 26 * den, al(t(cl), .34f), al(t(cl), 0), Shader.TileMode.CLAMP));
			c.drawRect(0, fy, w, fy + 26 * den, p);
			p.setShader(null);
		}
		hills(c, w, h, hor + 20 * den, 22 * den, 5.3f, YoldaRoad.mix(low, 0xFF080B16, night ? .82f : .66f));
		Random n = new Random(11);
		if (night) for (int i = 0; i < 46; i++) { // uzaktaki şehir
			p.setStyle(Paint.Style.FILL);
			p.setColor(al(t(0xFFFFD08A), .35f + .55f * n.nextFloat()));
			c.drawCircle(w * (.44f + .56f * n.nextFloat()), hor + (6 + 16 * n.nextFloat()) * den, (.7f + .8f * n.nextFloat()) * den, p);
		}
		if ((k == YoldaHeroArt.Sky.RAIN) || (k == YoldaHeroArt.Sky.STORM)) {
			p.setStyle(Paint.Style.STROKE);
			p.setStrokeCap(Paint.Cap.ROUND);
			for (int i = 0; i < 90; i++) {
				float px = w * (.40f + .62f * n.nextFloat()), py = y + r * 1.1f + (h - y - r * 1.1f) * n.nextFloat(), s = (7 + 9 * n.nextFloat()) * den;
				p.setStrokeWidth((.8f + .7f * n.nextFloat()) * den);
				p.setColor(al(t(0xFFCFE3F7), (.22f + .4f * n.nextFloat()) * ((py > open) ? .4f : 1))); // saatlerin arkasında soluk
				c.drawLine(px, py, px - s * .28f, py + s, p);
			}
			p.setStrokeCap(Paint.Cap.BUTT);
			p.setStyle(Paint.Style.FILL);
		} else if (k == YoldaHeroArt.Sky.SNOW) {
			p.setStyle(Paint.Style.FILL);
			for (int i = 0; i < 80; i++) {
				p.setColor(al(0xFFFFFFFF, .35f + .5f * n.nextFloat()));
				c.drawCircle(w * (.40f + .60f * n.nextFloat()), y + r * 1.1f + (h - y - r * 1.1f) * n.nextFloat(), (1 + 1.6f * n.nextFloat()) * den, p);
			}
		}
		if (k == YoldaHeroArt.Sky.STORM) {
			float bx = w * .76f, by = y + r * .7f, bs = r * 1.5f;
			glow(c, bx, by + bs * .5f, bs * 1.8f, 0xFFFFE9A8, .6f);
			path.rewind();
			path.moveTo(bx + bs * .16f, by);
			path.lineTo(bx - bs * .24f, by + bs * .56f);
			path.lineTo(bx + bs * .01f, by + bs * .56f);
			path.lineTo(bx - bs * .14f, by + bs);
			path.lineTo(bx + bs * .30f, by + bs * .40f);
			path.lineTo(bx + bs * .05f, by + bs * .40f);
			path.close();
			p.setColor(t(0xFFFFE27A));
			c.drawPath(path, p);
		}
	}

	/** Kabarık bulut: {@code s} büyük topun yarıçapı, üstü açık altı koyu. */
	private void cloud(Canvas c, float cx, float cy, float s, int light, int dark, float a) {
		path.rewind();
		o.set(cx - s * 1.9f, cy - s * .05f, cx + s * 1.9f, cy + s * .85f);
		path.addRoundRect(o, s * .45f, s * .45f, Path.Direction.CW);
		path.addCircle(cx - s * .95f, cy + s * .05f, s * .62f, Path.Direction.CW);
		path.addCircle(cx + s * .05f, cy - s * .25f, s, Path.Direction.CW);
		path.addCircle(cx + s * 1.05f, cy + s * .08f, s * .66f, Path.Direction.CW);
		p.setStyle(Paint.Style.FILL);
		fill(new LinearGradient(0, cy - s * 1.25f, 0, cy + s * .85f, al(t(light), a), al(t(dark), a), Shader.TileMode.CLAMP));
		c.drawPath(path, p);
		p.setShader(null);
	}

	// ---- Spor ----

	/** Gece maçı: tribün, iki ışık direği, perspektifte çizgili saha; skor kartın kendi yazısıdır. */
	private void stadium(Canvas c, int w, int h) {
		float hor = h * .46f, cx = w / 2f;
		sky(c, w, hor, 0xFF060A1A, 0xFF1D2A4C);
		stars(c, w, hor * .7f, .5f);
		// tribün: iki kat, seyircinin ışıkları
		Random n = new Random(23);
		for (int i = 0; i < 2; i++) {
			float ty = hor * (.52f + .22f * i);
			path.rewind();
			path.moveTo(0, ty - h * .07f);
			path.quadTo(cx, ty + h * .07f, w, ty - h * .07f);
			path.lineTo(w, hor + 2 * den);
			path.lineTo(0, hor + 2 * den);
			path.close();
			p.setStyle(Paint.Style.FILL);
			p.setColor(t((i == 0) ? 0xFF141B33 : 0xFF1C2644));
			c.drawPath(path, p);
			for (int j = 0; j < 150; j++) {
				float fx = n.nextFloat(), curve = h * (.28f * fx * (1 - fx) - .07f);
				p.setColor(al(t(0xFFE9EEFF), .08f + .3f * n.nextFloat()));
				c.drawCircle(fx * w, ty + curve + (5 + 26 * n.nextFloat()) * den, (.7f + .6f * n.nextFloat()) * den, p);
			}
		}
		// saha: önümüzde genişleyen çim, sırayla açık koyu biçilmiş
		float tl = w * .16f, tr = w * .84f, bl = -w * .22f, br = w * 1.22f;
		for (int i = 0; i < 10; i++) {
			float a = i / 10f, b = (i + 1) / 10f;
			path.rewind();
			path.moveTo(tl + (tr - tl) * a, hor);
			path.lineTo(tl + (tr - tl) * b + 1, hor);
			path.lineTo(bl + (br - bl) * b + 1, h);
			path.lineTo(bl + (br - bl) * a, h);
			path.close();
			boolean odd = (i % 2) == 0;
			fill(new LinearGradient(0, hor, 0, h, t(odd ? 0xFF2B8A52 : 0xFF237645), t(odd ? 0xFF135030 : 0xFF0F4328), Shader.TileMode.CLAMP));
			c.drawPath(path, p);
		}
		fill(new LinearGradient(0, hor, 0, h, t(0xFF1B5A37), t(0xFF0A2E1B), Shader.TileMode.CLAMP)); // saha dışı
		for (int i = -1; i <= 1; i += 2) {
			path.rewind();
			path.moveTo((i < 0) ? 0 : w, hor);
			path.lineTo((i < 0) ? tl : tr, hor);
			path.lineTo((i < 0) ? bl : br, h);
			path.lineTo((i < 0) ? 0 : w, h);
			path.close();
			c.save();
			c.clipRect(0, hor, w, h);
			c.drawPath(path, p);
			c.restore();
		}
		p.setShader(null);
		p.setStyle(Paint.Style.STROKE);
		p.setStrokeWidth(1.6f * den);
		p.setColor(0x8CFFFFFF); // orta çizgi ve yuvarlak yok: maç satırının üstünü çizilmiş gösteriyordu
		c.drawLine(tl, hor + den, tr, hor + den, p);
		c.drawLine(tl, hor, bl, h, p);
		c.drawLine(tr, hor, br, h, p);
		p.setStyle(Paint.Style.FILL);
	}

	/** Işık direkleri ve sahaya düşen ışık: koyultmanın üstünde, lambalar gerçekten yansın. */
	private void lamps(Canvas c, int w, int h) {
		float hor = h * .46f, cx = w / 2f;
		for (int i = -1; i <= 1; i += 2) {
			float lx = cx + i * w * .40f, ly = Math.max(20 * den, h * .10f), u = Math.max(13 * den, h * .055f);
			int beam = t(0xFFEAF2FF);
			path.rewind();
			path.moveTo(lx - u, ly);
			path.lineTo(lx + u, ly);
			path.lineTo(cx - i * w * .06f, h * .92f);
			path.lineTo(cx + i * w * .52f, h * .92f);
			path.close();
			fill(new LinearGradient(0, ly, 0, h * .92f, al(beam, .26f), al(beam, .02f), Shader.TileMode.CLAMP));
			c.drawPath(path, p);
			p.setShader(null);
			glow(c, lx, ly, u * 4.2f, 0xFFDCE8FF, .75f);
			p.setColor(t(0xFF2A3352));
			c.drawRect(lx - 1.6f * den, ly, lx + 1.6f * den, hor * .72f, p);
			o.set(lx - u * 1.15f, ly - u * .62f, lx + u * 1.15f, ly + u * .62f);
			c.drawRoundRect(o, 3 * den, 3 * den, p);
			p.setColor(t(0xFFFFFFFF));
			for (int a = 0; a < 8; a++) c.drawCircle(lx + ((a % 4) - 1.5f) * u * .52f, ly + ((a / 4) - .5f) * u * .56f, u * .17f, p);
		}
	}

	/** Cami: büyük kubbe, yarım kubbeler, iki minare; {@code u} minarenin boyu. Gece şerefe ve pencereler yanar. */
	private void mosque(Canvas c, float cx, float base, float u, int col, boolean lit) {
		if (lit) glow(c, cx, base - u * .3f, u * 1.05f, 0xFFFFC98A, .26f);
		p.setStyle(Paint.Style.FILL);
		p.setColor(t(col));
		float bw = u * .46f;
		c.drawRect(cx - bw, base - u * .24f, cx + bw, base + u * .3f, p);
		c.drawRect(cx - bw * .72f, base - u * .34f, cx + bw * .72f, base, p);
		dome(c, cx, base - u * .34f, u * .27f, u * .27f);
		dome(c, cx - bw * .62f, base - u * .24f, u * .14f, u * .13f);
		dome(c, cx + bw * .62f, base - u * .24f, u * .14f, u * .13f);
		c.drawRect(cx - .7f * den, base - u * .72f, cx + .7f * den, base - u * .58f, p); // alem
		for (int i = -1; i <= 1; i += 2) {
			float x = cx + i * (bw + u * .09f), mw = Math.max(2.2f * den, u * .026f);
			c.drawRect(x - mw, base - u * .80f, x + mw, base + u * .2f, p);
			for (float k : new float[]{.46f, .66f}) c.drawRect(x - mw * 1.9f, base - u * k - 1.6f * den, x + mw * 1.9f, base - u * k + 1.6f * den, p);
			path.rewind();
			path.moveTo(x - mw * 1.2f, base - u * .80f);
			path.lineTo(x, base - u);
			path.lineTo(x + mw * 1.2f, base - u * .80f);
			path.close();
			c.drawPath(path, p);
			if (lit) for (float k : new float[]{.46f, .66f}) {
				glow(c, x, base - u * k - 2 * den, 9 * den, 0xFFFFD79A, .8f);
				p.setColor(t(0xFFFFE9C4));
				c.drawRect(x - mw * 1.7f, base - u * k - 3 * den, x + mw * 1.7f, base - u * k - 1.8f * den, p);
				p.setColor(t(col));
			}
		}
		if (!lit) return;
		p.setColor(al(t(0xFFFFD08A), .92f));
		float ww = u * .030f;
		for (int i = -3; i <= 3; i++) {
			float x = cx + i * bw * .27f, y = base - u * .06f;
			o.set(x - ww, y - ww * 3.2f, x + ww, y + ww * 1.4f);
			c.drawRoundRect(o, ww, ww, p);
		}
		for (int i = -2; i <= 2; i++) c.drawCircle(cx + i * bw * .22f, base - u * .29f, ww * .7f, p);
	}

	private void dome(Canvas c, float cx, float base, float r, float ht) {
		path.rewind();
		path.moveTo(cx - r, base + 1);
		path.cubicTo(cx - r, base - ht * .8f, cx - r * .45f, base - ht, cx, base - ht * 1.06f);
		path.cubicTo(cx + r * .45f, base - ht, cx + r, base - ht * .8f, cx + r, base + 1);
		path.close();
		c.drawPath(path, p);
	}

	// ---- Akaryakıt ----

	private void fuel(Canvas c, int w, int h) {
		boolean night = (v.length == 0) || (v[0] > 0);
		float hor = h - foot - 8 * den;
		sky(c, w, hor, night ? 0xFF0A1028 : 0xFF2C64A0, night ? 0xFF3A2E5C : 0xFFA9C6DC);
		if (night) stars(c, w, hor, .7f);
		hills(c, w, h, hor + 2 * den, 30 * den, 2.6f, night ? 0xFF1A1B38 : 0xFF6E8CA6);
		// zemin: ışığın vurduğu asfalt
		fill(new LinearGradient(0, hor, 0, h, t(night ? 0xFF23243A : 0xFF59626E), t(night ? 0xFF0C0D16 : 0xFF343A44), Shader.TileMode.CLAMP));
		c.drawRect(0, hor, w, h, p);
		p.setShader(null);
		// sundurma ortada, tabela (kartın görünümü) sağda kalır
		float u = Math.min(hor * .66f, w * .22f), l = w * .46f, r = w - ((v.length > 1) ? (v[1] * den) : (w * .32f)) - 8 * den;
		float half = Math.max(26 * den, Math.min(u * .70f, (r - l) / 2)), cx = (l + r) / 2, top = hor - Math.min(u, half * 1.7f), th = u * .11f;
		u = hor - top;
		int body = t(night ? 0xFF151729 : 0xFF3B4454);
		if (night) {
			path.rewind();
			path.moveTo(cx - half * .86f, top + th);
			path.lineTo(cx + half * .86f, top + th);
			path.lineTo(cx + half * 1.12f, hor + 10 * den);
			path.lineTo(cx - half * 1.12f, hor + 10 * den);
			path.close();
			int k = t(0xFFFFE7B8);
			fill(new LinearGradient(0, top, 0, hor + 10 * den, al(k, .46f), al(k, .06f), Shader.TileMode.CLAMP));
			c.drawPath(path, p);
			p.setShader(null);
			glow(c, cx, hor + 4 * den, half * 1.3f, 0xFFFFE0A8, .34f);
		}
		p.setColor(body);
		for (int i = -1; i <= 1; i += 2) c.drawRect(cx + i * half * .62f - 2.6f * den, top + th, cx + i * half * .62f + 2.6f * den, hor + 2 * den, p);
		o.set(cx - half, top, cx + half, top + th);
		c.drawRoundRect(o, 4 * den, 4 * den, p);
		p.setColor(t(0xFFFB923C));
		o.set(cx - half, top + th * .36f, cx + half, top + th * .64f);
		c.drawRect(o, p);
		if (night) glow(c, cx, top + th * .5f, half * .9f, 0xFFFB923C, .22f);
		float ph = Math.min(u * .46f, half * .8f);
		if (YoldaCarArt.isOn(getContext(), YoldaCarArt.CARDS)) { // Arabam: tek pompa, önünde depo kapağı pompadan yana duran araba
			float cw = half * 1.66f;
			pump(c, cx + half * .60f, hor + 1 * den, ph, night);
			YoldaCarArt.draw(getContext(), c, YoldaCarArt.PROFILE, cx - half * .34f, hor + 7 * den, cw, 1);
			return;
		}
		for (int i = -1; i <= 1; i += 2) pump(c, cx + i * half * .30f, hor + 3 * den, ph, night);
	}

	private void pump(Canvas c, float cx, float base, float u, boolean night) {
		float bw = u * .27f;
		p.setStyle(Paint.Style.FILL);
		p.setColor(t(night ? 0xFFDDE1EC : 0xFFF4F6FA));
		o.set(cx - bw, base - u, cx + bw, base);
		c.drawRoundRect(o, 3 * den, 3 * den, p);
		p.setColor(t(0xFFFB923C));
		c.drawRect(cx - bw, base - u * .36f, cx + bw, base - u * .22f, p);
		p.setColor(t(0xFF16202E));
		o.set(cx - bw * .68f, base - u * .88f, cx + bw * .68f, base - u * .52f);
		c.drawRoundRect(o, 2 * den, 2 * den, p);
		p.setColor(t(0xFF7CF5B0));
		for (int i = 0; i < 2; i++) c.drawRect(cx - bw * .46f, base - u * (.80f - i * .13f), cx + bw * (.46f - i * .3f), base - u * (.75f - i * .13f), p);
		p.setStyle(Paint.Style.STROKE); // hortum
		p.setStrokeWidth(1.8f * den);
		p.setColor(t(night ? 0xFF8A90A4 : 0xFF2A303A));
		path.rewind();
		path.moveTo(cx + bw, base - u * .74f);
		path.cubicTo(cx + bw * 2f, base - u * .7f, cx + bw * 1.9f, base - u * .05f, cx + bw, base - u * .16f);
		c.drawPath(path, p);
		p.setStyle(Paint.Style.FILL);
	}

	// ---- Radar ----

	/** Yolun uzaklığa göre ufka yakınlığı: 0 ufukta, 1 önümüzde. */
	static float near(float meters) {
		float k = 1 - Math.max(0, Math.min(1500, meters)) / 1500f;
		return .10f + .90f * k * k;
	}

	private void radar(Canvas c, int w, int h) {
		float m = (v.length > 0) ? v[0] : 1500;
		int limit = (v.length > 1) ? Math.round(v[1]) : 0;
		boolean over = (v.length > 2) && (v[2] > 0);
		float hor = h * .36f, vx = w * .70f;
		sky(c, w, hor, 0xFF090D20, over ? 0xFF6A2430 : 0xFF5A3A44);
		stars(c, w, hor, .6f);
		glow(c, vx, hor, w * .30f, over ? 0xFFFF6B6B : 0xFFFFB26B, .42f);
		hills(c, w, h, hor + 3 * den, 20 * den, 3.4f, 0xFF17172A);
		fill(new LinearGradient(0, hor, 0, h, t(0xFF1B1C2C), t(0xFF0B0C14), Shader.TileMode.CLAMP));
		c.drawRect(0, hor + 2 * den, w, h, p);
		// yol
		float hw = w * .34f;
		path.rewind();
		path.moveTo(vx - 2 * den, hor);
		path.lineTo(vx + 2 * den, hor);
		path.lineTo(vx + hw, h);
		path.lineTo(vx - hw, h);
		path.close();
		fill(new LinearGradient(0, hor, 0, h, t(0xFF30313F), t(0xFF1C1D28), Shader.TileMode.CLAMP));
		c.drawPath(path, p);
		p.setShader(null);
		p.setStyle(Paint.Style.STROKE);
		for (int i = -1; i <= 1; i += 2) {
			p.setStrokeWidth(1.8f * den);
			p.setColor(0x80FFFFFF);
			c.drawLine(vx + i * 2 * den, hor, vx + i * hw * .94f, h, p);
		}
		p.setStyle(Paint.Style.FILL);
		for (int i = 0; i < 8; i++) { // ortadaki kesik çizgi, uzaklaştıkça kısalır
			float a = (float) Math.pow((i + .15f) / 8f, 2.1), b = (float) Math.pow((i + .62f) / 8f, 2.1);
			float ya = hor + (h - hor) * a, yb = hor + (h - hor) * b;
			path.rewind();
			path.moveTo(vx - hw * .016f * a, ya);
			path.lineTo(vx + hw * .016f * a, ya);
			path.lineTo(vx + hw * .016f * b, yb);
			path.lineTo(vx - hw * .016f * b, yb);
			path.close();
			p.setColor(0xB3FFFFFF);
			c.drawPath(path, p);
		}
		// kameranın direği: gerçek uzaklıkta, yaklaştıkça büyür; ışığı yola düşer
		float k = near(m), gy = hor + (h - foot - hor) * (.10f + .80f * k), side = vx + (gy - hor) / (h - hor) * hw + 8 * den * k;
		float ht = Math.min(gy - 14 * den, (26 + 92 * k) * den);
		int warn = over ? 0xFFFF5A5A : 0xFFFDBA74;
		float bx = side - ht * .36f, by = gy - ht;
		int beam = t(warn);
		path.rewind();
		path.moveTo(bx, by + ht * .04f);
		path.lineTo(vx - (gy - hor) / (h - hor) * hw * .8f, gy + 6 * den * k);
		path.lineTo(vx + (gy - hor) / (h - hor) * hw * .8f, gy + 6 * den * k);
		path.close();
		fill(new LinearGradient(0, by, 0, gy, al(beam, .42f), al(beam, .04f), Shader.TileMode.CLAMP));
		c.drawPath(path, p);
		p.setShader(null);
		p.setStyle(Paint.Style.STROKE);
		p.setStrokeWidth(Math.max(1.6f * den, 4 * den * k));
		p.setStrokeCap(Paint.Cap.ROUND);
		p.setColor(t(0xFFB8BECC));
		c.drawLine(side, gy, side, by, p);
		c.drawLine(side, by, bx, by, p);
		p.setStrokeCap(Paint.Cap.BUTT);
		p.setStyle(Paint.Style.FILL);
		float cw = ht * .17f, ch = ht * .10f;
		p.setColor(t(0xFFE8EBF2));
		o.set(bx - cw * .7f, by - ch * .4f, bx + cw * .7f, by + ch * 1.2f);
		c.drawRoundRect(o, ch * .3f, ch * .3f, p);
		glow(c, bx - cw * .4f, by + ch * .4f, ch * 2.6f, warn, .9f);
		p.setColor(t(warn));
		c.drawCircle(bx - cw * .4f, by + ch * .4f, ch * .42f, p);
		float cy = h - Math.max(foot, 10 * den) - 4 * den, lane = (cy - hor) / (h - hor) * hw * .94f; // bizim araba sağ şeritte
		if (YoldaCarArt.isOn(getContext(), YoldaCarArt.CARDS)) YoldaCarArt.draw(getContext(), c, YoldaCarArt.BACK, vx + lane * .5f, cy, lane * .80f, 1);
		if (limit <= 0) return;
		// direğin üstünde gerçek sınır levhası (rengi metalde de kırmızı: anlamı var)
		float sr = Math.max(9 * den, ht * .17f), sy = by + ht * .46f;
		p.setColor(0xFFFFFFFF);
		c.drawCircle(side, sy, sr, p);
		p.setStyle(Paint.Style.STROKE);
		p.setStrokeWidth(sr * .24f);
		p.setColor(0xFFE02B2B);
		c.drawCircle(side, sy, sr * .88f, p);
		p.setStyle(Paint.Style.FILL);
		p.setColor(0xFF14161C);
		p.setTypeface(Typeface.DEFAULT_BOLD);
		p.setTextSize(sr * ((limit >= 100) ? .74f : .92f));
		c.drawText(String.valueOf(limit), side, sy + p.getTextSize() * .35f, p);
	}
}
