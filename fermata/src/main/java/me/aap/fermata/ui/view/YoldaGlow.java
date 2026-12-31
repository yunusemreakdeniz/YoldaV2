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
	private boolean drift = true;

	/** Liquid cam: ışıklar daha canlı (cam ancak arkasında renk varsa cam gibi durur). */
	private final boolean liquid;

	/** Mercekli görünümde zemin görüntüsü (yoksa null). */
	@Nullable
	private final YoldaLens lens;
	private final int c3;
	private long composedAt;

	@Nullable
	YoldaLens lens() {
		return lens;
	}

	int minFrameMs() {
		return minFrameMs;
	}

	/** Liquid Metal: renk tondan gelir (kapak ve kart rengi karışmaz), arkada sese bağlı dalgalar akar. */
	@Nullable
	private final YoldaMetal.Tone metal;
	@Nullable
	private final YoldaWaves waves;
	/** Dalganın temadan gelen rengi (metalde kullanılmaz) ve şu an göründüğü renk. */
	private int waveColor, wavedAs;

	/** Arkasında ipek dalga akan zemin: Liquid Metal'in tonunda ya da ({@code metal} yoksa) temanın renginde; {@code waveGain} 0: dalga yok. */
	YoldaGlow(YoldaStyle.Theme t, @Nullable YoldaMetal.Tone metal, float waveGain, boolean bend) {
		liquid = true;
		this.metal = metal;
		waveColor = (metal != null) ? 0 : YoldaWorld.themeColor(t);
		waves = (waveGain > 0) ? new YoldaWaves(seaTone(waveColor), waveGain) : null;
		lens = new YoldaLens(bend, metal, waves);
		base = t.base | 0xFF000000;
		c1 = t1 = first1 = (metal != null) ? t.blobs[0] : lit(t.blobs[0]);
		c2 = t2 = first2 = (metal != null) ? t.blobs[1] : lit(t.blobs[1]);
		c3 = (metal != null) ? t.blobs[2] : lit(t.blobs[2]);
		if (metal != null) YoldaStyle.glowTint = metal.lo();
	}

	public YoldaGlow(YoldaStyle.Theme t, boolean liquid, boolean lensOn) {
		this.liquid = liquid;
		metal = null;
		waves = null;
		lens = lensOn ? new YoldaLens(true, null, null) : null;
		c3 = lensOn ? YoldaLens.light(t.blobs[1]) : 0;
		base = t.base | 0xFF000000;
		c1 = t1 = first1 = lit(t.blobs[0]);
		c2 = t2 = first2 = lit(t.blobs[2]);
	}

	/** Canlı sahne ({@link YoldaWorld}): Liquid camın arkasında yol, gök ve ışık izleri; renk temadan, tondan ya da kapaktan. */
	@Nullable
	private YoldaWorld world;
	private int worldColor;
	/** Sahnenin göğünde sesle kabaran dalgalar (kapalıysa null); ufkun biraz üstünde akar. */
	@Nullable
	private YoldaWaves sea;
	private int seaColor;
	private long washedAt, seaAt;
	private static final float SEA = .37f;

	/**
	 * Çizildiği ekranın yoğunluğu. Telefonunki kullanılıyordu: yoğunluğu düşük araç ekranında dalga çizgileri iki-üç kat
	 * kalın çıkıp göz yoruyordu (kullanıcı 28 Ara).
	 */
	private float density() {
		android.content.res.Resources r = (getCallback() instanceof android.view.View v) ? v.getResources() : android.content.res.Resources.getSystem();
		return r.getDisplayMetrics().density;
	}
	private static volatile float beat;

	/** Çalan sesin vuruşu (0–1): camların kenarı da onunla parlar. */
	static float beat() {
		return beat;
	}

	private YoldaMetal.Tone seaTone(int c) {
		return (metal != null) ? metal : tone(c);
	}

	private static YoldaMetal.Tone tone(int c) {
		c |= 0xFF000000;
		return new YoldaMetal.Tone("", towards(c, 0xFFFFFFFF, .78f), towards(c, 0xFFFFFFFF, .42f), c, c, c);
	}

	/** Dalgaların bir karesi: ses varken camların gördüğü bulanık zemin de seyrekçe yenilenir. */
	private void wave(Canvas c, Rect bd, long now, boolean go, boolean play) {
		int to = sceneColor();
		if ((to != seaColor) && world.settled()) {
			seaColor = to;
			sea.tint(seaTone(to));
			washedAt = 0;
		}
		if (go && holding(now) && (now - seaAt < 50)) { // kaydırırken dalganın biçimi seyrek hesaplanır, yağış her karede akar
		} else if (go) {
			seaAt = now;
			sea.step(now, play, true); // resim durur, dalga hep akar (kullanıcı isteği 26 Ara): ses yokken yavaş, sesle kabarır
			beat = play ? sea.swell() : 0f;
		} else sea.rest(now);
		if ((washedAt == 0) || (go && !holding(now) && (now - washedAt >= (play ? ((minFrameMs > 0) ? 90 : 55) : 140)))) {
			washedAt = now;
			lens.wash(sea);
		}
		if (alert != 0) return; // göz uyarıda kalsın
		c.save();
		c.translate(bd.left, bd.top);
		sea.draw(c, bd.width(), bd.height(), density(), false);
		c.restore();
	}

	/** Arkasında canlı sahne olan zemin; {@code metal}: Liquid Metal'in tonu (yoksa null). */
	YoldaGlow(YoldaStyle.Theme t, @Nullable YoldaMetal.Tone metal, boolean bend, float waveGain, int veil) {
		liquid = true;
		this.metal = metal;
		waves = null;
		lens = new YoldaLens(bend, metal, null);
		base = t.base | 0xFF000000;
		c3 = t.blobs[2];
		c1 = t1 = first1 = lit(t.blobs[0]);
		c2 = t2 = first2 = lit(t.blobs[1]);
		if (metal != null) YoldaStyle.glowTint = metal.lo();
		worldColor = (metal != null) ? metal.lo() : YoldaWorld.themeColor(t);
		world = new YoldaWorld(base, veil, this::arrived);
		seaColor = worldColor;
		if (waveGain > 0) {
			sea = YoldaWaves.over(seaTone(worldColor), waveGain, SEA);
			sea.dim(YoldaWorld.waves(veil));
		}
	}

	private void arrived() {
		YoldaWorld.Frame f = (world == null) ? null : world.frame();
		if ((f != null) && (lens != null)) lens.show(f);
		washedAt = 0;
		invalidateSelf();
	}

	/** Canlı sahne (sade zeminde null). */
	@Nullable
	YoldaWorld world() {
		return world;
	}

	/** Testler: istenen sahne ekrana geldi mi (sahne kapalıysa hep evet). */
	public boolean settled() {
		return (world == null) || world.settled();
	}

	/** Sahnenin rengi: metalde ton; ötekilerde çalan kapak, yoksa tema. Tek tek kartların rengi sahneyi değiştirmez. */
	private int sceneColor() {
		if (metal != null) return worldColor;
		int c = (clock1 != 0) ? YoldaWorldArt.vivid(clock1, clock2) : (cover1 != 0) ? YoldaWorldArt.vivid(cover1, cover2) : 0;
		return ((c == 0) || (YoldaWorldArt.hsv(c)[1] < .16f)) ? worldColor : c;
	}

	/** Sahne, üstünde akan izler ve yağmur / kar. Radar uyarısında durur ve ufuk uyarının rengine döner. */
	private void drawWorld(Canvas c, Rect bd) {
		long now = SystemClock.uptimeMillis();
		boolean motion = motionOn(), hold = holding(now), go = motion && drift && !paused && (alert == 0), play = go && YoldaArt.playing();
		int scene = YoldaSky.current();
		world.want(bd.width(), bd.height(), sceneColor(), scene);
		world.step(now, go, play);
		world.draw(c, bd, now, motion, play);
		if ((sea != null) && (world.frame() != null)) wave(c, bd, now, go, play);
		// kapalı havanın kendisi sahnede; üstüne yalnız düşen yağmur ve kar gelir (elle seçilen efekt her zaman)
		boolean fall = (scene != YoldaSky.NONE) && (!"auto".equals(YoldaSky.mode) || (scene == YoldaSky.RAIN) || (scene == YoldaSky.STORM) || (scene == YoldaSky.SNOW));
		if (fall) YoldaSky.draw(c, sky, bd, scene, skyTime(now, go));
		if (alert != 0) {
			c.drawColor(YoldaStyle.alpha(alert, 0.05f)); // zemin boyanmaz, ufuk hafifçe uyarının rengine döner (tasarım 28 Ara)
			YoldaSky.glow(c, p, bd.exactCenterX(), bd.top + bd.height() * .46f, Math.max(bd.width(), bd.height()) * .62f, alert | 0xFF000000, 0x40);
		}
		if (ambient != null) ambient.draw(c, place[0] - bd.left, place[1] - bd.top);
		unscheduleSelf(tick);
		boolean flow = go && (fall || play || (sea != null)); // dalga kapalıysa ve yağış yoksa manzara durur, kare harcanmaz
		if (world.fading() || flow) {
			int gap = (sea == null) && !play && !world.fading() ? Math.max(minFrameMs, 40) : SMOOTH;
			if (hold) gap = holdGap(gap, minFrameMs);
			if (flow) {
				steppedAt = now;
				YoldaMotion.lead(now, gap);
			}
			scheduleSelf(tick, YoldaMotion.frame(now) + gap); // karenin başından: süslerle aynı tazelemeye denk gelsin
		}
	}

	private int lit(int c) {
		return (lens != null) ? YoldaLens.light(c) : liquid ? YoldaGlass.light(c) : c;
	}

	/** Etkinliğin kökündeki ışıltı (yoksa null). */
	@Nullable
	public static YoldaGlow of(@Nullable View root) {
		return ((root != null) && (root.getBackground() instanceof YoldaGlow g)) ? g : null;
	}

	/** Işığın kaynakları, öncelik sırasıyla: radar uyarısı, bekleme saatindeki kapak, sayfadaki kapak, kart rengi. */
	private int alert, clock1, clock2, cover1, cover2, card1, card2, video1, video2;

	/** Oynayan görüntünün ışıması (yoksa null) ve zeminin penceredeki yeri. */
	@Nullable
	private YoldaAmbient ambient;
	private final int[] place = new int[2];

	void setAmbient(@Nullable YoldaAmbient a, View root) {
		ambient = a;
		root.getLocationInWindow(place);
	}

	/** Radar uyarısı var: video ışıması söner, göz uyarıda kalsın. */
	boolean alerting() {
		return alert != 0;
	}

	/** Zemin videonun renklerine döner (mercekli camda değil: her değişiklik bütün camları yeniden kurar); 0: video yok. */
	void setVideo(int a, int b) {
		if ((lens != null) || ((a == video1) && (b == video2))) return;
		if ((a != 0) && (video1 != 0) && (far(a, video1) + far(b, video2) < 60)) return;
		video1 = a;
		video2 = b;
		apply();
	}

	/** Radar yaklaşınca amber, sınır aşılınca kırmızı; 0: uyarı yok. */
	public void setAlert(int color) {
		if (alert == color) return;
		alert = color;
		apply();
	}

	/** Çalan kapağın rengi bütün ekrana yayılır (Pano, Panel, Izgara); null: kart rengi. */
	public void setCover(@Nullable YoldaArt.Art a) {
		cover1 = (a == null) ? 0 : a.c1();
		cover2 = (a == null) ? 0 : a.c2();
		apply();
	}

	/** Bekleme saati açıkken kapağın rengi. */
	void setClock(@Nullable YoldaArt.Art a) {
		clock1 = (a == null) ? 0 : a.c1();
		clock2 = (a == null) ? 0 : a.c2();
		apply();
	}

	public void setColors(int a, int b) {
		card1 = a;
		card2 = b;
		apply();
	}

	private void apply() {
		if (alert != 0) aim(towards(alert | 0xFF000000, base, .45f), towards(alert | 0xFF000000, base, .60f));
		else if (metal != null) {
			YoldaStyle.glowTint = metal.lo();
			if ((t1 == first1) && (t2 == first2)) return;
			t1 = first1;
			t2 = first2;
			invalidateSelf();
		} else if (clock1 != 0) aim(clock1, clock2);
		else if (video1 != 0) aim(video1, video2);
		else if (cover1 != 0) aim(cover1, cover2);
		else if (card1 != 0) aim(card1, card2);
		else {
			t1 = first1;
			t2 = first2;
			invalidateSelf();
		}
	}

	private final int first1, first2;

	private void aim(int a, int b) {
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

	/** Kaydırırken zeminin kare aralığı: telefonda aynı, araçta 40 ms. Eskiden 90 ms idi, yağmur ve dalga donuk görünüyordu. */
	static int holdGap(int gap, int minFrameMs) {
		return (minFrameMs > 0) ? Math.max(gap, 40) : gap;
	}

	private float skyS;
	private long skyAt;
	private static volatile int skyFrames;

	/** Testler: hava efektinin çizilen kare sayısı. */
	public static int skyFrames() {
		return skyFrames;
	}

	/** Hava efektinin saati: durunca olduğu yerde kalır; ekran takılırsa damlalar ileri sıçramaz. */
	private float skyTime(long now, boolean run) {
		if (run) {
			skyS = advance(skyS, now - skyAt);
			skyFrames++;
		}
		skyAt = now;
		return skyS;
	}

	static float advance(float s, long gapMs) {
		return s + Math.max(0, Math.min(100, gapMs)) / 1000f;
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
		return !YoldaMotion.still();
	}

	private static int towards(int from, int to, float k) {
		int r = Math.round(((from >> 16) & 0xFF) + (((to >> 16) & 0xFF) - ((from >> 16) & 0xFF)) * k);
		int g = Math.round(((from >> 8) & 0xFF) + (((to >> 8) & 0xFF) - ((from >> 8) & 0xFF)) * k);
		int b = Math.round((from & 0xFF) + ((to & 0xFF) - (from & 0xFF)) * k);
		return 0xFF000000 | (r << 16) | (g << 8) | b;
	}

	private boolean night;
	private float nightK;

	/** Bekleme saatinin gece modu: bütün zemin yavaşça siyaha yaklaşır (sürüşte göz almasın). */
	void setNight(boolean on) {
		if (night == on) return;
		night = on;
		invalidateSelf();
	}

	private boolean covered;

	/** Bütün ekranı kaplayan harita açık: görünmeyen manzara boşuna çizilmez, dalgası da ekranı yenilemez. */
	void cover(boolean on) {
		if (covered == on) return;
		covered = on;
		invalidateSelf();
	}

	/** Manzarayı kendi zemini yapan katman (arama ekranı): harita açıkken de çizilir. */
	void drawAlways(@NonNull Canvas c) {
		boolean was = covered;
		covered = false;
		draw(c);
		covered = was;
	}

	@Override
	public void draw(@NonNull Canvas c) {
		if (covered) {
			unscheduleSelf(tick);
			c.drawColor(0xFF000000 | base);
			return;
		}
		paint(c);
		float to = night ? 1f : 0f;
		if (nightK != to) {
			nightK = motionOn() ? (night ? Math.min(1f, nightK + 0.12f) : Math.max(0f, nightK - 0.2f)) : to;
			if (nightK != to) {
				unscheduleSelf(tick);
				scheduleSelf(tick, SystemClock.uptimeMillis() + 50);
			}
		}
		if (nightK > 0) c.drawColor(Math.round(0xE0 * nightK) << 24);
	}

	private void paint(Canvas c) {
		Rect bd = getBounds();
		float w = bd.width(), h = bd.height();
		if ((w <= 0) || (h <= 0)) return;
		if (world != null) {
			drawWorld(c, bd);
			return;
		}
		if (lens != null) {
			drawLens(c, bd);
			return;
		}
		c.drawColor(base);
		boolean motion = motionOn();
		boolean anim = drift && motion;
		c1 = motion ? towards(c1, t1, 0.12f) : t1;
		c2 = motion ? towards(c2, t2, 0.12f) : t2;
		long now = SystemClock.uptimeMillis();
		// Kaydırırken efekt durmaz ve yavaşlamaz (kullanıcı: "scroll yaparken yağmur donuyor gibi")
		float s = skyTime(now, anim);
		float r = Math.max(w, h) * 0.62f;
		blob(c, c1, bd.left + w * (0.25f + 0.08f * (float) Math.sin(s * 0.21)),
				bd.top + h * (0.30f + 0.10f * (float) Math.cos(s * 0.17)), r, liquid ? 0xD0 : 0x99);
		blob(c, c2, bd.left + w * (0.78f + 0.07f * (float) Math.cos(s * 0.19)),
				bd.top + h * (0.72f + 0.09f * (float) Math.sin(s * 0.23)), r, liquid ? 0xC0 : 0x88);
		blob(c, towards(c1, 0xFFFFFFFF, 0.25f), bd.left + w * (0.55f + 0.12f * (float) Math.sin(s * 0.13)),
				bd.top + h * 0.10f, r * 0.55f, liquid ? 0x44 : 0x33);
		int scene = YoldaSky.current();
		YoldaSky.draw(c, sky, bd, scene, s); // hava durumuna göre sahne (yağmur, kar, güneş, yıldız)
		if (liquid && (scene != YoldaSky.NONE)) shade(c, bd);
		if (ambient != null) ambient.draw(c, place[0] - bd.left, place[1] - bd.top);
		boolean settling = motion && ((c1 != t1) || (c2 != t2));
		if (settling) { // renk geçişi: en çok ~30 kare (her vsync'te tam ekran yeniden çizim kaydırmayı yoruyordu)
			unscheduleSelf(tick);
			scheduleSelf(tick, now + 33);
		} else if (anim) { // damla / kar / yıldız ~30 kare, güneş / bulut / sis ~20 kare, sahnesiz ~12 kare (pil)
			unscheduleSelf(tick);
			scheduleSelf(tick, SystemClock.uptimeMillis() + Math.max(minFrameMs, YoldaSky.frameMs(scene)));
		}
	}

	/**
	 * Mercekli zemin: ışık kıvrımları durağan (camların gösterdiğiyle hep aynı kalsın), yalnız kartın rengine geçer ve
	 * hava sahnesi oynar. Renk geçişinde görüntü seyrek yenilenir (her yenileme camları da yeniler).
	 */
	private void drawLens(Canvas c, Rect bd) {
		long now = SystemClock.uptimeMillis();
		boolean motion = motionOn();
		int gap = Math.max(80, 2 * minFrameMs);
		if (((c1 != t1) || (c2 != t2)) && (now - composedAt >= gap)) {
			boolean near = !motion || (far(c1, t1) + far(c2, t2) < 24);
			c1 = near ? t1 : towards(c1, t1, 0.45f);
			c2 = near ? t2 : towards(c2, t2, 0.45f);
			composedAt = now;
		}
		lens.compose(bd.width(), bd.height(), base, c1, c2, c3);
		if (waves != null) {
			drawWaves(c, bd, now, motion);
			if ((c1 != t1) || (c2 != t2)) {
				unscheduleSelf(tick);
				scheduleSelf(tick, now + gap);
			}
			return;
		}
		lens.draw(c, bd);
		int scene = YoldaSky.current();
		boolean anim = drift && motion && (scene != YoldaSky.NONE);
		YoldaSky.draw(c, sky, bd, scene, skyTime(now, anim));
		if (scene != YoldaSky.NONE) shade(c, bd);
		if (ambient != null) ambient.draw(c, place[0] - bd.left, place[1] - bd.top);
		unscheduleSelf(tick);
		if ((c1 != t1) || (c2 != t2)) scheduleSelf(tick, now + gap);
		else if (anim) scheduleSelf(tick, now + Math.max(minFrameMs, YoldaSky.frameMs(scene)));
	}

	/** Akıcı hareketin kare aralığı: 60 Hz ekranda tam iki tazelemede bir. 33 olunca kimi kare üçüncüye kayıyor, hareket kesik görünüyordu. */
	static final int SMOOTH = 28;
	private long steppedAt, flowedAt;
	private boolean paused;

	/** Zemin görünmüyor (tam ekran görüntü): dalgalar boşuna çizilmesin. */
	public void setPaused(boolean p) {
		if (paused == p) return;
		paused = p;
		if (!p) invalidateSelf();
	}

	/** Canlı sahnede dalga var mı (testler). */
	public boolean waving() {
		return (sea != null) || (waves != null);
	}

	/** Dalgalar akıyor mu (testler). */
	public boolean flowing() {
		return ((waves != null) || (world != null)) && (SystemClock.uptimeMillis() - steppedAt < 400);
	}

	/**
	 * Dalgalar: çalan sesle kabarır, ses yokken ağır ağır süzülür (araçta daha seyrek kareyle). Camların gördüğü görüntü
	 * çizgilerden seyrek yenilenir. Kaydırırken camlar yenilenmez; radar uyarısında ve animasyonlar kapalıyken kare harcanmaz.
	 */
	private void drawWaves(Canvas c, Rect bd, long now, boolean motion) {
		boolean car = minFrameMs > 0, go = motion && drift && !paused && (alert == 0), hold = holding(now);
		boolean live = go && YoldaArt.playing(), more = false;
		int gap = SMOOTH;
		worldColor = waveColor;
		int to = (alert != 0) ? alert : (metal != null) ? 0 : sceneColor(); // uyarıda bütün kumaş uyarının renginde; yoksa çalan kapağın ya da temanın
		if (to != wavedAs) {
			boolean ease = go && (metal == null) && (wavedAs != 0) && (far(wavedAs, to) > 24);
			wavedAs = ease ? towards(wavedAs, to, .14f) : to;
			waves.tint((alert != 0) ? tone(alert) : seaTone(wavedAs));
			if (!ease) lens.flow();
		}
		if (go) {
			long at = YoldaMotion.frame(now);
			if (at - steppedAt >= gap - 6) {
				more = waves.step(now, live, true); // ses yokken de ağır ağır süzülür
				beat = live ? waves.swell() : 0f;
				if (more) {
					steppedAt = at;
					YoldaMotion.lead(now, gap);
				}
				if (more && !hold && (now - flowedAt >= (live ? (car ? 80 : 50) : (car ? 160 : 110)))) { // camın içi dışarıdan geri kalmasın
					flowedAt = now;
					lens.flow();
				}
			} else more = true;
		} else waves.rest(now);
		if (!YoldaWorld.flows()) lens.draw(c, bd); // sırtlar bütün zemini kaplar: arkasını çizmek boşa iş
		c.save();
		c.translate(bd.left, bd.top);
		waves.draw(c, bd.width(), bd.height(), density(), false);
		c.restore();
		int scene = YoldaSky.current(); // dalganın önünde yalnız yağan görünür; elle seçilen efekt her zaman
		if ((scene != YoldaSky.NONE) && (!"auto".equals(YoldaSky.mode) || (scene == YoldaSky.RAIN) || (scene == YoldaSky.STORM) || (scene == YoldaSky.SNOW)))
			YoldaSky.draw(c, sky, bd, scene, skyTime(now, go));
		if (ambient != null) ambient.draw(c, place[0] - bd.left, place[1] - bd.top);
		unscheduleSelf(tick);
		if (more) scheduleSelf(tick, Math.max(now + 8, steppedAt + gap));
	}

	private android.graphics.LinearGradient shade;
	private final Paint shadeP = new Paint();
	private int shadeH, shadeTop;

	/** Liquid zemini parlak: bulut / kar üst kenarda başlıkların alt satırını okunmaz yapıyordu, orada hafif koyultulur. */
	private void shade(Canvas c, Rect bd) {
		int h = Math.round(bd.height() * 0.45f);
		if ((shade == null) || (h != shadeH) || (bd.top != shadeTop)) {
			shadeH = h;
			shadeTop = bd.top;
			shade = new android.graphics.LinearGradient(0, bd.top, 0, bd.top + h, new int[]{YoldaStyle.alpha(base, 0.50f),
					YoldaStyle.alpha(base, 0.42f), YoldaStyle.alpha(base, 0f)}, new float[]{0f, 0.5f, 1f},
					android.graphics.Shader.TileMode.CLAMP);
			shadeP.setShader(shade);
		}
		c.drawRect(bd.left, bd.top, bd.right, bd.top + h, shadeP);
	}

	private static int far(int a, int b) {
		return Math.abs(((a >> 16) & 0xFF) - ((b >> 16) & 0xFF)) + Math.abs(((a >> 8) & 0xFF) - ((b >> 8) & 0xFF))
				+ Math.abs((a & 0xFF) - (b & 0xFF));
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
