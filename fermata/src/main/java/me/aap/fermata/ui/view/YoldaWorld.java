package me.aap.fermata.ui.view;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.Shader;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayDeque;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import me.aap.fermata.ui.fragment.YoldaLog;

/**
 * Canlı sahne: Liquid camın arkasındaki dünya. Resmi {@link YoldaWorldArt} arka planda bir kez çizer; burada yalnız
 * gösterilir (renk değişince yumuşak geçiş) ve yoldaki ışık izleri tek çizimle üstüne eklenir. Yol akmaz (kullanıcı
 * isteği 26 Ara); izler yalnız çalan sesle parlar, ses yokken hiç kare harcanmaz. Camlar aynı resmin bulanık kopyasını gösterir ({@link YoldaLens}).
 */
public final class YoldaWorld {
	public static final String PREF = "world_bg";
	/** Duran manzara (varsayılan, kullanıcı isteği 26 Ara), ipek dalga ya da yalnız ışık. Eski "live" ve "waves" kayıtları manzara sayılır. */
	public static final String WAVES = "silk", LIVE = "road", PLAIN = "plain";
	public static final String[][] KINDS = {{LIVE, "Manzara"}, {WAVES, "Dalga"}, {PLAIN, "Sade ışık"}};
	/** Manzaranın önündeki saydam perde; varsayılan en koyusu (kullanıcı onayı 28 Ara: arka plan araçta gözü yoruyordu). */
	public static final String VEIL = "world_veil2";
	private static final String VEIL_OLD = "world_veil";
	public static final String[][] VEILS = {{"0", "Yok"}, {"1", "Hafif"}, {"2", "Dengeli"}, {"3", "Koyu"}, {"4", "Daha koyu"}};
	private static final int VEIL_DEFAULT = 4;
	/** Yoldaki ışık izleri ve göğün dalgaları resmin üstüne çizilir: perde koyulaştıkça onlar da kısılır. */
	private static final float[] FAINT = {1f, .72f, .48f, .34f, .22f}, WAVE = {1f, 1f, 1f, .80f, .62f};
	/** Resmin en çok kaç noktası olsun (≈2 MB). */
	private static final int PIXELS = 450_000, FROST = 6;
	private static final long FADE_MS = 700;
	private static final int STEPS = 28, T = YoldaWorldArt.TRAILS;
	/** Testler geceyi / gündüzü sabitler. */
	@Nullable
	public static volatile Boolean nightForTest;

	/** Bitmiş resim. */
	record Frame(String key, int w, int h, Bitmap scene, Bitmap frost) {
	}

	private static final ExecutorService WORK = Executors.newSingleThreadExecutor(r -> {
		Thread t = new Thread(() -> {
			Process.setThreadPriority(Process.THREAD_PRIORITY_DEFAULT + 3 * Process.THREAD_PRIORITY_LESS_FAVORABLE); // arka plan sınıfı değil: yavaş çekirdekte ekran uzun süre sade kalıyordu
			r.run();
		}, "YoldaWorld");
		t.setDaemon(true);
		return t;
	});
	/** Son iki resim: ekran dönünce ya da şarkı geri gelince yeniden hesaplanmaz (yalnız ana iş parçacığında). */
	private static final ArrayDeque<Frame> CACHE = new ArrayDeque<>();
	private static final Handler MAIN = new Handler(Looper.getMainLooper());

	private final int base, veil;
	private final Runnable ready;
	private String wanted = "";
	private volatile int turn;
	@Nullable
	private Frame cur, prev;
	private long fadeAt;
	private final Paint p = new Paint(Paint.FILTER_BITMAP_FLAG), light = new Paint(), sky = new Paint(Paint.ANTI_ALIAS_FLAG);
	private YoldaWorldArt.Look look;
	private YoldaWorldArt.Cam cam;
	private final YoldaWaves ear = new YoldaWaves(null, 1f);

	/** @param ready resim hazır olunca (ana iş parçacığında) */
	YoldaWorld(int base, int veil, Runnable ready) {
		this.veil = veil;
		this.base = base | 0xFF000000;
		this.ready = ready;
		light.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.ADD));
	}

	/** Camın arkasında canlı bir zemin (dalga ya da yol) var mı: camlar onu bulanık gösterir. */
	public static boolean backed(Context ctx) {
		return YoldaGlass.liquid(ctx) && !PLAIN.equals(kind(ctx));
	}

	/** Manzara seçili mi: yalnız Liquid görünümlerinde. */
	public static boolean on(Context ctx) {
		return YoldaGlass.liquid(ctx) && LIVE.equals(kind(ctx));
	}

	public static String kind(Context ctx) {
		String k = YoldaStyle.prefs(ctx).getString(PREF, LIVE);
		return PLAIN.equals(k) ? PLAIN : WAVES.equals(k) ? WAVES : LIVE;
	}

	public static int veil(Context ctx) {
		android.content.SharedPreferences p = YoldaStyle.prefs(ctx);
		int old = p.getInt(VEIL_OLD, 2); // eski sürümde bilerek açılmış perde açık kalır; ötekiler yeni varsayılana geçer
		return Math.max(0, Math.min(VEILS.length - 1, p.getInt(VEIL, (old < 2) ? old : VEIL_DEFAULT)));
	}

	/** Perdenin adları (ayar satırı). */
	public static String[] veilNames() {
		String[] n = new String[VEILS.length];
		for (int i = 0; i < n.length; i++) n[i] = VEILS[i][1];
		return n;
	}

	/** Bu perdede göğün dalgaları ne kadar görünür. */
	static float waves(int veil) {
		return WAVE[veil];
	}

	public static void setVeil(Context ctx, int v) {
		YoldaStyle.prefs(ctx).edit().putInt(VEIL, v).apply();
	}

	public static void setKind(Context ctx, String k) {
		YoldaStyle.prefs(ctx).edit().putString(PREF, k).apply();
	}

	private static boolean night() {
		Boolean t = nightForTest;
		return (t != null) ? t : YoldaSky.nightCached();
	}

	/** Havanın kapalılığı (0 açık – 1 fırtına). */
	static float cloud(int scene) {
		return switch (scene) {
			case YoldaSky.CLOUDS -> .5f;
			case YoldaSky.FOG, YoldaSky.SNOW -> .8f;
			case YoldaSky.RAIN -> .9f;
			case YoldaSky.STORM -> 1f;
			default -> 0f;
		};
	}

	/** Bu boyda ve renkte resim gerekiyor; yoksa arka planda çizilir, hazır olana kadar eskisi görünür. */
	void want(int w, int h, int color, int scene) {
		if ((w <= 0) || (h <= 0)) return;
		boolean night = night();
		float cloud = cloud(scene);
		// renk yuvarlanır: kapağın gözle görülmeyen farkı resmi yeniden çizdirmesin
		String k = w + "x" + h + '/' + Integer.toHexString(color & 0xF8F8F8) + '/' + night + '/' + cloud + '/' + veil;
		if (k.equals(wanted)) return;
		wanted = k;
		int my = ++turn;
		cam = new YoldaWorldArt.Cam(w, h);
		mesh(cam);
		look = new YoldaWorldArt.Look(color, night, cloud);
		for (Frame f : CACHE)
			if (f.key.equals(k)) {
				show(f);
				return;
			}
		if (cur == null) for (Frame f : CACHE) if ((f.w == w) && (f.h == h)) cur = f; // tema değişti: eskisinden yumuşak geç
		YoldaWorldArt.Look l = look;
		if (cur == null) draw(k, my, w, h, l, PIXELS / 18); // ilk açılış: önce küçük ve hızlı, ardından tam boy
		draw(k, my, w, h, l, PIXELS);
	}

	private void draw(String k, int my, int w, int h, YoldaWorldArt.Look l, int pixels) {
		boolean full = pixels == PIXELS;
		WORK.execute(() -> {
			if (my != turn) return;
			try {
				float s = Math.min(1f, (float) Math.sqrt(pixels / ((double) w * h)));
				int fn = full ? FROST : 2;
				int bw = Math.max(2, Math.round(w * s)), bh = Math.max(2, Math.round(h * s));
				int[] px = new int[bw * bh];
				if (!YoldaWorldArt.render(px, bw, bh, l, () -> my != turn)) return;
				YoldaWorldArt.veil(px, bw, bh, l, veil);
				Bitmap b = Bitmap.createBitmap(px, bw, bh, Bitmap.Config.ARGB_8888);
				Bitmap fr = Bitmap.createBitmap(YoldaWorldArt.frost(px, bw, bh, fn), Math.max(2, bw / fn), Math.max(2, bh / fn), Bitmap.Config.ARGB_8888);
				b.prepareToDraw();
				MAIN.post(() -> {
					Frame f = new Frame(full ? k : "", w, h, b, fr);
					if (!full) {
						if ((my == turn) && (cur == null)) show(f);
						return;
					}
					CACHE.removeIf(o -> o.key.equals(k));
					CACHE.addFirst(f);
					while (CACHE.size() > 2) CACHE.removeLast();
					if (my == turn) show(f);
				});
			} catch (Throwable ex) { // bellek yetmezse: düz zeminle sürer
				YoldaLog.add("Canlı sahne çizilemedi: " + ex);
			}
		});
	}

	private void show(Frame f) {
		if (f == cur) return;
		prev = cur;
		cur = f;
		fadeAt = 0;
		ready.run();
	}

	@Nullable
	Frame frame() {
		return cur;
	}

	/** Testler: istenen resim ekranda mı. */
	boolean settled() {
		return (cur != null) && cur.key.equals(wanted) && (prev == null);
	}

	@Nullable
	YoldaWorldArt.Cam cam() {
		return cam;
	}

	boolean moon() {
		return (look != null) && look.moon;
	}

	float bass() {
		return ear.swell();
	}

	// ---- ışık izleri ----

	private static final float PHASE = 3f;
	private final float[] verts = new float[T * STEPS * 4 * 2], deep = new float[T * STEPS], seen = new float[T * STEPS];
	private final int[] cols = new int[T * STEPS * 4], trail = new int[T];
	private static final short[] INDEX = index();

	private static short[] index() {
		short[] s = new short[T * (STEPS - 1) * 3 * 6];
		int n = 0;
		for (int i = 0; i < T; i++)
			for (int k = 0; k < STEPS - 1; k++)
				for (int q = 0; q < 3; q++) {
					int a = (i * STEPS + k) * 4 + q;
					for (int v : new int[]{a, a + 1, a + 4, a + 1, a + 4, a + 5}) s[n++] = (short) v;
				}
		return s;
	}

	/** Bu telefon izleri ekran kartında çizebilir mi (eskide resimdeki durağan izler kalır). */
	static boolean flows() {
		return Build.VERSION.SDK_INT >= 29;
	}

	/** İzlerin biçimi: ince parlak gövde, iki yana sönen ışık. Boyut değişmedikçe aynı kalır. */
	private void mesh(YoldaWorldArt.Cam c) {
		float d0 = .004f, d1 = (c.h - c.hy) / c.r + .03f;
		for (int i = 0; i < T; i++) {
			trail[i] = YoldaWorldArt.trailColor(i);
			float up = .16f - YoldaWorldArt.trailRise(i), lane = YoldaWorldArt.trailLane(i);
			for (int k = 0; k < STEPS; k++) {
				float dy = d0 * (float) Math.pow(d1 / d0, k / (STEPS - 1f)), z = up / dy, x = c.x(lane, z), y = c.hy + dy * c.r;
				float core = Math.max(.5f, (.0004f + .0010f / z) * c.r);
				int o = i * STEPS + k;
				deep[o] = (float) Math.sqrt(z) * .42f * (.8f + .4f * YoldaWorldArt.h1(i, 37));
				seen[o] = YoldaWorldArt.smooth(.0045f, .03f, dy);
				float[] at = {-core * 5f, -core * .8f, core * .8f, core * 5f};
				for (int q = 0; q < 4; q++) {
					verts[(o * 4 + q) * 2] = x + at[q];
					verts[(o * 4 + q) * 2 + 1] = y;
				}
			}
		}
	}

	/** Bir adım: izler sesle parlar. {@code go} değilse durur. */
	void step(long now, boolean go, boolean play) {
		if (!go) {
			ear.rest(now);
			return;
		}
		ear.step(now, play, false);
	}

	/** Geçiş sürüyor mu (kare istenir). */
	boolean fading() {
		return prev != null;
	}

	void draw(@NonNull Canvas c, Rect b, long now, boolean motion, boolean play) {
		Frame f = cur;
		if (f == null) {
			plain(c, b);
			return;
		}
		if (prev != null) {
			if (fadeAt == 0) fadeAt = now;
			float k = motion ? ((now - fadeAt) / (float) FADE_MS) : 1f;
			if (k >= 1) prev = null;
			else {
				p.setAlpha(255);
				c.drawBitmap(prev.scene, null, b, p);
				p.setAlpha(Math.round(255 * k * k * (3 - 2 * k)));
			}
		}
		c.drawBitmap(f.scene, null, b, p);
		p.setAlpha(255);
		if ((f.w != b.width()) || (f.h != b.height()) || (cam == null)) return; // boyut yeni değişti: resmi bekle
		c.save();
		c.translate(b.left, b.top);
		boolean moon = look.moon;
		float bass = play ? ear.swell() : 0f;
		if (play) YoldaSky.glow(c, sky, cam.sunX(moon), cam.sunY(moon), cam.sunR(moon) * (3.2f + 1.6f * bass), argb(look.light), Math.round((24 + 12 * Math.round(8.4f * bass)) * FAINT[veil]));
		if (flows() && motion) trails(c, (.62f + .38f * bass + (play ? .12f * ear.shine() : 0f)) * FAINT[veil]);
		c.restore();
	}

	private void trails(Canvas c, float gain) {
		for (int i = 0; i < T; i++) {
			boolean away = i < T / 2;
			float own = YoldaWorldArt.h1(i, 37), at = own * 7 + PHASE * (away ? -1 : 1) * (.75f + .5f * own);
			int rgb = trail[i], core = 0;
			for (int s = 16; s >= 0; s -= 8) core |= Math.round(((rgb >> s) & 255) * .72f + 255 * .28f) << s;
			for (int k = 0; k < STEPS; k++) {
				int o = i * STEPS + k;
				float q = deep[o] + at;
				q -= (float) Math.floor(q);
				float a = YoldaWorldArt.smooth(0f, .5f, q) * YoldaWorldArt.smooth(1f, .68f, q) * seen[o] * gain;
				int cc = (Math.min(235, Math.round(210 * a)) << 24) | core;
				cols[o * 4] = cols[o * 4 + 3] = rgb & 0xFFFFFF;
				cols[o * 4 + 1] = cols[o * 4 + 2] = cc;
			}
		}
		c.drawVertices(Canvas.VertexMode.TRIANGLES, verts.length, verts, 0, null, 0, cols, 0, INDEX, 0, INDEX.length, light);
	}

	private Shader wash;
	private int washH;

	/** İlk resim hazır olana kadar: aynı renklerde düz geçiş. */
	private void plain(Canvas c, Rect b) {
		c.drawColor(base);
		if (look == null) return;
		if ((wash == null) || (washH != b.height())) {
			washH = b.height();
			int mid = argb(look.mid);
			wash = new LinearGradient(0, b.top, 0, b.bottom, new int[]{base, mid, base}, new float[]{0f, .45f, 1f}, Shader.TileMode.CLAMP);
		}
		p.setShader(wash);
		p.setAlpha(150);
		c.drawRect(b, p);
		p.setAlpha(255);
		p.setShader(null);
	}

	private static int argb(float[] c) {
		int r = 0xFF;
		for (float v : c) r = (r << 8) | Math.max(0, Math.min(255, Math.round(255 * v)));
		return r;
	}

	/** Temalar ekranındaki küçük önizleme. */
	static Bitmap preview(int color, int w, int h) {
		int[] px = new int[w * h];
		YoldaWorldArt.render(px, w, h, new YoldaWorldArt.Look(color, false, 0), () -> false);
		return Bitmap.createBitmap(px, w, h, Bitmap.Config.ARGB_8888);
	}

	/** Temanın sahnedeki rengi. */
	static int themeColor(YoldaStyle.Theme t) {
		int[] b = t.blobs;
		int c = YoldaWorldArt.vivid(b[0] | 0xFF000000, b[1] | 0xFF000000, b[2] | 0xFF000000);
		return (YoldaWorldArt.hsv(c)[1] < .22f) ? YoldaWorldArt.vivid(c, t.accent | 0xFF000000) : c;
	}
}
