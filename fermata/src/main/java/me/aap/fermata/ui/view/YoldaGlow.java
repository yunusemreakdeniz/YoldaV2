package me.aap.fermata.ui.view;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Yolda V2 arka planı: uygulamanın en dış katmanına (kenar payları dahil tüm ekran) çizilen zemin ve
 * ortadaki kartın renginde ışıltılar. Kart destesi renkleri bildirir; renk yumuşakça geçer, ışıklar yavaşça
 * süzülür (araçta ve animasyonlar kapalıyken sabit).
 */
public final class YoldaGlow extends Drawable {
	private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Paint sky = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final int base;
	private int c1, c2, t1, t2;
	private long start = SystemClock.uptimeMillis();
	private boolean drift = true;

	/** Liquid cam: ışıklar daha canlı (cam ancak arkasında renk varsa cam gibi durur). */
	private final boolean liquid;

	public YoldaGlow(YoldaStyle.Theme t, boolean liquid) {
		this.liquid = liquid;
		base = t.base | 0xFF000000;
		c1 = t1 = lit(t.blobs[0]);
		c2 = t2 = lit(t.blobs[2]);
	}

	private int lit(int c) {
		return liquid ? YoldaGlass.light(c) : c;
	}

	/** Etkinliğin kökündeki ışıltı (yoksa null). */
	@Nullable
	public static YoldaGlow of(@Nullable View root) {
		return ((root != null) && (root.getBackground() instanceof YoldaGlow g)) ? g : null;
	}

	public void setColors(int a, int b) {
		YoldaStyle.glowTint = a;
		a = lit(a);
		b = lit(b);
		if ((a == t1) && (b == t2)) return;
		t1 = a;
		t2 = b;
		invalidateSelf();
	}

	public int[] colors() {
		return new int[]{t1, t2};
	}

	private final Runnable tick = this::invalidateSelf;

	/**
	 * Kullanıcı kaydırırken / dokunurken zemin animasyonu bekler (ekran kartı ve ana iş parçacığı kaydırmaya
	 * kalsın): bu zamana kadar sahne ve ışıklar donuk çizilir. {@link #hold} her kaydırma olayında uzatılır.
	 */
	private static volatile long holdUntil;

	/** Kaydırma / dokunma: zemin {@code ms} boyunca beklesin (sonra kaldığı yerden devam eder). */
	public static void hold(long ms) {
		holdUntil = Math.max(holdUntil, SystemClock.uptimeMillis() + ms);
	}

	/** Şu an bekliyor mu (birim testi ve çizim). */
	static boolean holding(long now) {
		return now < holdUntil;
	}

	/** En kısa kare aralığı (ms): araçta 66 (≈15 kare; görüntü araca kodlanıp gönderilir, yükü az olsun). */
	private int minFrameMs;

	public void setMinFrameMs(int ms) {
		minFrameMs = ms;
	}

	public void setDrift(boolean d) {
		if (drift == d) return;
		drift = d;
		invalidateSelf();
	}

	private static boolean motionOn() {
		if (android.os.Build.VERSION.SDK_INT < 26) return true;
		return android.animation.ValueAnimator.areAnimatorsEnabled();
	}

	private static int towards(int from, int to, float k) {
		int r = Math.round(((from >> 16) & 0xFF) + (((to >> 16) & 0xFF) - ((from >> 16) & 0xFF)) * k);
		int g = Math.round(((from >> 8) & 0xFF) + (((to >> 8) & 0xFF) - ((from >> 8) & 0xFF)) * k);
		int b = Math.round((from & 0xFF) + ((to & 0xFF) - (from & 0xFF)) * k);
		return 0xFF000000 | (r << 16) | (g << 8) | b;
	}

	@Override
	public void draw(@NonNull Canvas c) {
		Rect bd = getBounds();
		float w = bd.width(), h = bd.height();
		if ((w <= 0) || (h <= 0)) return;
		c.drawColor(base);
		boolean motion = motionOn();
		boolean anim = drift && motion;
		c1 = motion ? towards(c1, t1, 0.12f) : t1;
		c2 = motion ? towards(c2, t2, 0.12f) : t2;
		long now = SystemClock.uptimeMillis();
		// Kaydırırken efekt durmaz (kullanıcı: 'kartlar arası geçerken efektler duruyor'); yalnız kare hızı ~20'ye
		// iner, böylece kaydırma akıcı kalır
		boolean hold = holding(now);
		float s = anim ? ((now - start) / 1000f) : 0f;
		float r = Math.max(w, h) * 0.62f;
		blob(c, c1, bd.left + w * (0.25f + 0.08f * (float) Math.sin(s * 0.21)),
				bd.top + h * (0.30f + 0.10f * (float) Math.cos(s * 0.17)), r, liquid ? 0xD0 : 0x99);
		blob(c, c2, bd.left + w * (0.78f + 0.07f * (float) Math.cos(s * 0.19)),
				bd.top + h * (0.72f + 0.09f * (float) Math.sin(s * 0.23)), r, liquid ? 0xC0 : 0x88);
		blob(c, towards(c1, 0xFFFFFFFF, 0.25f), bd.left + w * (0.55f + 0.12f * (float) Math.sin(s * 0.13)),
				bd.top + h * 0.10f, r * 0.55f, liquid ? 0x44 : 0x33);
		int scene = YoldaSky.current();
		YoldaSky.draw(c, sky, bd, scene, s); // hava durumuna göre sahne (yağmur, kar, güneş, yıldız)
		boolean settling = motion && ((c1 != t1) || (c2 != t2));
		if (settling) { // renk geçişi: en çok ~30 kare (her vsync'te tam ekran yeniden çizim kaydırmayı yoruyordu)
			unscheduleSelf(tick);
			scheduleSelf(tick, now + 33);
		} else if (anim && hold) { // kaydırırken: sürer, daha seyrek
			unscheduleSelf(tick);
			scheduleSelf(tick, now + Math.max(Math.max(50, minFrameMs), YoldaSky.frameMs(scene)));
		} else if (anim) { // damla / kar / yıldız ~30 kare, güneş / bulut / sis ~20 kare, sahnesiz ~12 kare (pil)
			unscheduleSelf(tick);
			scheduleSelf(tick, SystemClock.uptimeMillis() + Math.max(minFrameMs, YoldaSky.frameMs(scene)));
		}
	}

	private void blob(Canvas c, int color, float x, float y, float r, int alpha) {
		YoldaSky.glow(c, p, x, y, r, color, alpha); // ışık bir kez kurulur, her karede yalnız taşınır (takılma yok)
	}

	@Override
	public void setAlpha(int alpha) {
	}

	@Override
	public void setColorFilter(@Nullable ColorFilter cf) {
	}

	@Override
	public int getOpacity() {
		return PixelFormat.OPAQUE;
	}
}
