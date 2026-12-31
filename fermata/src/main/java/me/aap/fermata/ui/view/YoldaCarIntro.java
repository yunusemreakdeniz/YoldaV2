package me.aap.fermata.ui.view;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.BlendMode;
import android.graphics.Canvas;
import android.graphics.ComposeShader;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.Build;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Calendar;
import java.util.Locale;

import me.aap.fermata.R;
import me.aap.fermata.ui.fragment.YoldaWeather;

/**
 * "Arabam" açıkken açılış filmi, beş saniye: farın yakın planı (gündüz ışığı uyanır, farlar açılır), yandan ışığın çizdiği
 * hat, karşıdan ayna zeminde araba ve selam; sonra kararır, ana ekran belirir. Duran resimlerin yavaşça yaklaşmasıyla
 * kurulur, telefonu yormaz. Dokununca biter. Resimler arka planda hazırlanır; süre çizilen karelerle ilerler (takılınca
 * atlamaz), dokuz saniyede her durumda kapanır. Kullanıcının kendi arabasında film kareleri yoktur: araba karanlıkta kenar
 * ışığıyla belirir, farları yanar, selam verir.
 */
@SuppressLint("ViewConstructor")
public final class YoldaCarIntro extends View {
	/** Test: bu anda (ms) donar; -1: kendi akar. */
	@androidx.annotation.VisibleForTesting
	public static int freezeForTest = -1;
	/** Sahnelerin bitişi, kararmanın sonu ve ana ekranın tam göründüğü an. */
	static final int NEAR = 950, SIDE = 1600, DARK = 2820, END = 3220;
	private static final float W = 1440, H = 666; // film karesi

	/** Sahnenin akış hızı: üç saniyede geçince selam okunamıyordu (31 Ara); far 1,4 sn, ışık 1 sn, karşıdan bakış 2,4 sn. */
	private static float pace(float t) {
		return (t < NEAR) ? .68f : (t < SIDE) ? .62f : (t < DARK) ? .5f : .9f;
	}

	private static final float[] NEAR_PLATE = {-.0894f, .7371f, .1623f, .7624f, .1597f, .9317f, -.0923f, .8899f};
	private static final float[] FRONT_PLATE = {.6840f, .5397f, .7755f, .5425f, .7768f, .5995f, .6852f, .6005f};
	/** Karşıdan bakışta arabanın karedeki yeri: ortası ve eni. */
	private static final float CAR_X = .526f, CAR_W = .560f;

	private final Paint pic = new Paint(Paint.FILTER_BITMAP_FLAG), add = new Paint(Paint.FILTER_BITMAP_FLAG), flat = new Paint(Paint.DITHER_FLAG), ink = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Matrix m = new Matrix();
	private final String hello, line;
	private final boolean own;
	private final float d;
	/** Yakın: kare, gündüz ışığı, far; yan: kare; karşı: kare, far. Biten sahneninki bırakılır. */
	private final Bitmap[] film = new Bitmap[6];
	private volatile int ready; // hazır sahne sayısı
	private volatile boolean gone;
	private float t, sx, ox, oy; // sx: karenin ekrandaki ölçeği, ox / oy: sol üst köşesi
	private long last;
	@Nullable
	private Runnable end;

	public YoldaCarIntro(Context ctx) {
		super(ctx);
		d = ctx.getResources().getDisplayMetrics().density;
		own = YoldaCarArt.own(ctx);
		hello = hello(Calendar.getInstance().get(Calendar.HOUR_OF_DAY));
		line = line();
		setContentDescription(hello);
		if (Build.VERSION.SDK_INT >= 29) add.setBlendMode(BlendMode.PLUS);
		else add.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.ADD));
	}

	static String hello(int h) {
		return (h < 5) ? "İyi geceler" : (h < 12) ? "Günaydın" : (h < 18) ? "İyi günler" : "İyi akşamlar";
	}

	/** "3° · yağmur 02:00": sıcaklık ve değişeceği saat, bilinmiyorsa boş. */
	private static String line() {
		try {
			YoldaWeather.Now n = YoldaWeather.cachedNow();
			if (n == null) return "";
			Calendar c = Calendar.getInstance();
			YoldaAhead.Stop s = YoldaAhead.rain(n, c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE));
			return n.temp() + "° · " + ((s == null) ? YoldaWeather.text(n.code()).toLowerCase(new Locale("tr"))
					: String.format(Locale.ROOT, "%s %02d:%02d", s.label().toLowerCase(new Locale("tr")), (s.at() / 60) % 24, s.at() % 60));
		} catch (Throwable ex) {
			return "";
		}
	}

	public void play(Runnable onEnd) {
		end = onEnd;
		if (freezeForTest < 0) postDelayed(this::finish, 9000);
		Context ctx = getContext();
		YoldaCarMix.Look look = YoldaCarArt.look(ctx, 1, 1, 1), side = new YoldaCarMix.Look(look.rim(), 0, 1, 1, 1, 0); // yanda araba karanlıkta: yalnız ışığın rengi
		new Thread(() -> {
			try {
				if (own) { // resimleri ekranlarla ortak: yalnız hazır olsunlar
					YoldaCarArt.ratio(ctx, YoldaCarArt.NIGHT);
					YoldaCarArt.ratio(ctx, YoldaCarArt.HERO);
					ready = 3;
					return;
				}
				put(0, YoldaCarMix.mix(ctx, R.drawable.yolda_film_yakin, R.drawable.yolda_film_yakin_k, look));
				put(1, YoldaCarMix.load(ctx, R.drawable.yolda_film_yakin_gunduz, false));
				put(2, YoldaCarMix.load(ctx, R.drawable.yolda_film_yakin_far, false));
				ready = 1;
				put(3, YoldaCarMix.mix(ctx, R.drawable.yolda_film_yan, R.drawable.yolda_film_yan_k, side));
				ready = 2;
				put(4, YoldaCarMix.mix(ctx, R.drawable.yolda_film_on, R.drawable.yolda_film_on_k, look));
				put(5, YoldaCarMix.load(ctx, R.drawable.yolda_film_on_far, false));
				ready = 3;
			} catch (Throwable ex) { // bellek yetmedi: film kısa kesilir, ana ekran gelir
				gone = true;
			}
		}, "yolda-film").start();
		invalidate();
	}

	private void put(int i, @Nullable Bitmap b) {
		if (b == null) throw new IllegalStateException();
		b.prepareToDraw();
		film[i] = b;
	}

	private void finish() {
		Runnable r = end;
		end = null;
		if (r != null) post(r); // kendi çizimi sırasında ağaçtan çıkarılmasın
	}

	@Override
	protected void onDetachedFromWindow() {
		super.onDetachedFromWindow();
		end = null;
		java.util.Arrays.fill(film, null);
	}

	@SuppressLint("ClickableViewAccessibility")
	@Override
	public boolean onTouchEvent(MotionEvent e) {
		if (e.getActionMasked() == MotionEvent.ACTION_DOWN) t = Math.max(t, DARK);
		return true;
	}

	private float part(float from, float till) {
		float f = Math.max(0, Math.min(1, (t - from) / (till - from)));
		return f * f * (3 - 2 * f);
	}

	/** Kareyi yerleştirir: s ölçeğinde, karenin (fx, fy) noktası ekranın (x, y) noktasında. */
	private void place(float s, float fx, float fy, float x, float y) {
		sx = s;
		ox = x - fx * W * s;
		oy = y - fy * H * s;
	}

	private void draw(Canvas c, int i, Paint p, float power) {
		Bitmap b = film[i];
		if ((b == null) || (power <= 0)) return;
		float s = sx * W / b.getWidth();
		m.setScale(s, s);
		m.postTranslate(ox, oy);
		p.setAlpha(Math.round(255 * Math.min(1, power)));
		c.drawBitmap(b, m, p);
	}

	@Override
	protected void onDraw(@NonNull Canvas c) {
		int w = getWidth(), h = getHeight();
		if ((w <= 0) || (h <= 0)) return;
		long now = SystemClock.uptimeMillis();
		if (gone) t = Math.max(t, DARK);
		int to = (ready == 0) ? 0 : (ready == 1) ? NEAR : (ready == 2) ? SIDE : END; // sahnesi hazır değilse bekler
		if (last != 0) t = Math.max(t, Math.min((t >= DARK) ? END : to, t + Math.min(48, now - last) * pace(t)));
		last = now;
		if (freezeForTest >= 0) t = freezeForTest;
		if (t >= END) {
			finish();
			return;
		}
		flat.setShader(null);
		flat.setColor(0xFF000000);
		flat.setAlpha(Math.round(255 * (1 - part(DARK, END))));
		c.drawRect(0, 0, w, h, flat);
		if (t >= NEAR) film[0] = film[1] = film[2] = null; // biten sahne bellekte kalmasın
		if (t >= SIDE) film[3] = null;
		if (t < DARK) {
			boolean tall = h > w;
			float fit = w / W, fill = Math.max(fit, h / H);
			if (own) mine(c, w, h, tall);
			else if (t < NEAR) near(c, w, h, tall, fit, fill);
			else if (t < SIDE) side(c, w, h, tall, fit, fill);
			else front(c, w, h, tall, fit, fill);
			if (!tall) { // sinema çerçevesi
				flat.setColor(0xFF000000);
				c.drawRect(0, 0, w, h * .08f, flat);
				c.drawRect(0, h * .92f, w, h, flat);
			}
			float dark = part(DARK - 200, DARK);
			if (dark > 0) {
				flat.setColor(0xFF000000);
				flat.setAlpha(Math.round(255 * dark));
				c.drawRect(0, 0, w, h, flat);
			}
		}
		postInvalidateOnAnimation();
	}

	/** Kendi arabası: karanlıkta kenar ışığı, iki selektör, yanan farlar ve selam; araba yavaşça yaklaşır. */
	private void mine(Canvas c, int w, int h, boolean tall) {
		Context ctx = getContext();
		float q = YoldaCarArt.ratio(ctx, YoldaCarArt.HERO), z = .94f + .10f * t / DARK;
		float cw = (tall ? (w * .92f) : Math.min(w * .54f, h * .56f / q)) * z, cx = w * (tall ? .5f : .66f), bottom = h * (tall ? .50f : .72f);
		float lit = part(1180, 1560), edge = part(60, 700) * (1 - lit * .6f);
		boolean blink = ((t > 860) && (t < 930)) || ((t > 1000) && (t < 1070));
		if (lit < 1) YoldaCarArt.draw(ctx, c, YoldaCarArt.NIGHT, cx, bottom, cw, edge);
		YoldaCarArt.podium(ctx, c, cx, bottom, cw, lit, .9f);
		if (blink) YoldaCarArt.headlights(ctx, c, YoldaCarArt.NIGHT, cx, bottom, cw, 1.3f);
		float say = part(1640, 1820) * (1 - part(2660, 2800));
		if (say > 0) greet(c, w, h, tall, tall ? (w * .88f) : (cx - cw / 2 - w * .06f - 10 * d), bottom + cw * q * .16f, say);
	}

	private void near(Canvas c, int w, int h, boolean tall, float fit, float fill) {
		float z = 1.02f + .05f * t / NEAR;
		float base = tall ? (fit * 1.9f) : fill;
		// ekran kareden dar ya da genişse kesilen pay fara göre bölüşülür
		if (tall) place(base * z, .48f, .47f, w * .48f, h * .46f);
		else place(base * z, .42f, .45f, .42f * (w - W * base) + .42f * W * base, .45f * (h - H * base) + .45f * H * base);
		float lamp = part(550, 710), power = part(0, 220) * (.42f + .16f * part(250, 410) + .42f * lamp);
		int save = c.save();
		if (tall) c.clipRect(0, h * .46f - H * base * .47f, w, h * .46f + H * base * .53f);
		draw(c, 0, pic, power);
		YoldaCarArt.plate(getContext(), c, NEAR_PLATE, ox, oy, W * sx, H * sx, Math.round(230 * power));
		draw(c, 1, add, part(250, 410));
		draw(c, 2, add, lamp);
		c.restoreToCount(save);
	}

	/** Işık önden arkaya akar: geçtiği yer görünür kalır, geçtiği an parlar. */
	private void side(Canvas c, int w, int h, boolean tall, float fit, float fill) {
		float u = (t - NEAR) / (SIDE - NEAR), z = 1.07f - .04f * u;
		place((tall ? (fit * 1.25f) : Math.min(fill, fit * 1.12f)) * z, .5f, .5f, w / 2f, h * (tall ? .46f : .5f));
		float x = w * (-.20f + 1.48f * u), r = w * .17f, out = 1 - part(SIDE - 70, SIDE) * .8f;
		draw(c, 3, pic, out);
		Bitmap b = film[3];
		if (b != null) {
			BitmapShader s = new BitmapShader(b, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
			m.setScale(sx * W / b.getWidth(), sx * W / b.getWidth());
			m.postTranslate(ox, oy);
			s.setLocalMatrix(m);
			add.setShader(new ComposeShader(s, new LinearGradient(x - r, 0, x + r, 0, new int[]{0, 0xFFFFFFFF, 0}, null, Shader.TileMode.CLAMP), PorterDuff.Mode.MULTIPLY));
			add.setAlpha(Math.round(255 * out));
			c.drawRect(Math.max(0, x - r), Math.max(0, oy), Math.min(w, x + r), Math.min(h, oy + H * sx), add);
			add.setShader(null);
		}
		flat.setShader(new LinearGradient(x - r, 0, x + r * .9f, 0, 0, 0xFF000000, Shader.TileMode.CLAMP));
		flat.setAlpha(255);
		c.drawRect(x - r, 0, w, h, flat);
		flat.setShader(null);
	}

	private void front(Canvas c, int w, int h, boolean tall, float fit, float fill) {
		float z = 1.05f - .05f * part(SIDE, DARK - 70);
		float s = tall ? (w * .94f / (CAR_W * W)) : Math.min(fill, w * .60f / (CAR_W * W)); // dar ekranda selama yer kalsın
		float cx = w * (tall ? .5f : .655f), cy = h * (tall ? .42f : .5f);
		place(s * z, CAR_X, .5f, cx, cy);
		float lamp = part(1780, 1920), power = part(1580, 1700) * (.5f + .5f * lamp);
		draw(c, 4, pic, power);
		YoldaCarArt.plate(getContext(), c, FRONT_PLATE, ox, oy, W * sx, H * sx, Math.round(255 * power));
		draw(c, 5, add, lamp);
		float foot = oy + H * sx; // karenin altı ekranın içindeyse yansıma orada kesilmesin
		if (foot < h + 1) {
			float up = H * sx * .16f;
			flat.setShader(new LinearGradient(0, foot - up, 0, foot - 1, 0, 0xFF000000, Shader.TileMode.CLAMP));
			flat.setAlpha(255);
			c.drawRect(0, foot - up, w, foot + 2, flat);
			flat.setShader(null);
		}
		float say = part(1840, 2000) * (1 - part(2660, 2800));
		if (say <= 0) return;
		greet(c, w, h, tall, tall ? (w * .88f) : (cx - CAR_W * W * s / 2 - w * .06f - 10 * d), foot, say);
	}

	/** Selam ve altında hava; {@code foot}: dikey ekranda arabanın bittiği yer. */
	private void greet(Canvas c, int w, int h, boolean tall, float room, float foot, float say) {
		float size = tall ? (w * .095f) : Math.min(h * .115f, w * .044f);
		ink.setTypeface(Typeface.DEFAULT_BOLD);
		ink.setTextSize(size);
		float tw = ink.measureText(hello);
		if (tw > room) ink.setTextSize(size *= room / tw);
		ink.setTextAlign(tall ? Paint.Align.CENTER : Paint.Align.LEFT);
		float x = tall ? (w / 2f) : (w * .06f), y = tall ? (foot + size * 1.1f) : (h * .49f);
		ink.setColor(0xFFFFFFFF);
		ink.setAlpha(Math.round(255 * say));
		c.drawText(hello, x, y + (1 - say) * 8 * d, ink);
		if (line.isEmpty()) return;
		size *= .5f;
		ink.setTypeface(Typeface.DEFAULT);
		ink.setTextSize(size);
		tw = ink.measureText(line);
		if (tw > room) ink.setTextSize(size * room / tw);
		ink.setColor(0xFFE3D3C4);
		ink.setAlpha(Math.round(255 * say));
		c.drawText(line, x, y + size * 1.55f + (1 - say) * 8 * d, ink);
	}
}
