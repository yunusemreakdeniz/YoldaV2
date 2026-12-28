package me.aap.fermata.ui.view;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.SystemClock;
import android.view.PixelCopy;
import android.view.Surface;
import android.view.SurfaceView;
import android.view.View;

import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

import me.aap.fermata.R;
import me.aap.fermata.ui.activity.MainActivityDelegate;

/**
 * Video ışıması, yalnız büyük (tam ekran) görüntüde, YouTube'da da; ana sayfadaki küçük ekranda yok, orada renk
 * kalabalığı yapıyordu (kullanıcı isteği 28 Ara). Oynayan görüntünün kenar renkleri videonun arkasından zemine yayılır (televizyon arkası ışık gibi).
 * Görüntüden saniyede bir iki kez çok küçük bir örnek alınır (ayrı iş parçacığında), renkler yumuşakça geçer; zemine
 * tek küçük resim büyütülerek çizilir. Radar uyarısında söner, görüntü yokken hiç çalışmaz.
 */
public final class YoldaAmbient {
	/** Alınan örnek, renk ızgarası ve ışığın resmi. */
	static final int SW = 64, SH = 36, W = 16, H = 9, GW = 56, GH = 34;
	private static final Handler ui = new Handler(Looper.getMainLooper());
	private static final WeakHashMap<MainActivityDelegate, YoldaAmbient> all = new WeakHashMap<>();
	@Nullable
	private static Handler worker;
	/** Tam ekrandaki YouTube görüntüsünün kabı (web oynatıcısı, ayrı yüzeyi yok). */
	@Nullable
	private static WeakReference<View> tube;
	@Nullable
	private static Bitmap testFrame;
	@Nullable
	private static WeakReference<View> testView;

	private final WeakReference<MainActivityDelegate> act;
	private final Bitmap shot = Bitmap.createBitmap(SW, SH, Bitmap.Config.ARGB_8888);
	private final Bitmap light = Bitmap.createBitmap(GW, GH, Bitmap.Config.ARGB_8888);
	private final int[] halo = new int[GW * GH];
	private final float[] cur = new float[W * H * 3];
	private float[] target = new float[W * H * 3];
	private final Paint p = new Paint(Paint.FILTER_BITMAP_FLAG);
	private final Rect dst = new Rect(), old = new Rect(), box = new Rect();
	private final int[] at = new int[2];
	private float level;
	private boolean running, lit, seen;
	private volatile boolean busy;
	private int fails;
	private long asked, toned;
	@Nullable
	private WeakReference<View> host;

	private YoldaAmbient(MainActivityDelegate a) {
		act = new WeakReference<>(a);
	}

	/** Görüntü açılmış olabilir: ışığı başlat (çalışıyorsa bir şey yapmaz). Ana iş parçacığından çağrılır. */
	public static void poke(MainActivityDelegate a) {
		YoldaAmbient m = all.get(a);
		if (m == null) all.put(a, m = new YoldaAmbient(a));
		if (m.running) return;
		m.running = true;
		ui.post(m.loop);
	}

	/** YouTube videosu bu kapta tam ekran oldu; null: tam ekrandan çıktı. */
	public static void tube(@Nullable View full) {
		tube = (full == null) ? null : new WeakReference<>(full);
	}

	/** YouTube sayfası açık ve videosu tam ekranda mı. */
	static boolean tubeFull(MainActivityDelegate a) {
		View f = (tube == null) ? null : tube.get();
		return (f != null) && f.isShown() && (a.getActiveFragmentId() == R.id.youtube_fragment)
				&& (f.getContext() != null) && (f.getRootView() == a.findViewById(R.id.main_activity).getRootView());
	}

	/** Testler: verilen kare, verilen alanda oynuyormuş gibi; null: bitti. */
	public static void forTest(@Nullable Bitmap frame, @Nullable View where) {
		testFrame = frame;
		testView = (where == null) ? null : new WeakReference<>(where);
	}

	/** Testler: ışığın gücü (0: kapalı). */
	public static float levelForTest(MainActivityDelegate a) {
		YoldaAmbient m = all.get(a);
		return (m == null) ? 0f : m.level;
	}

	/** Testler: ışığın neden yanmadığını anlatan durum. */
	public static String stateForTest(MainActivityDelegate a) {
		YoldaAmbient m = all.get(a);
		return (m == null) ? "hiç başlamadı" : ("çalışıyor " + m.running + ", görüntü " + (find(a) != null) + ", video kipi " + a.isVideoMode() + ", renk " + m.lit + ", hata " + m.fails + ", güç " + m.level);
	}

	// ---- hesaplar (saf) ----

	private static int luma(int c) {
		return (((c >> 16) & 255) * 3 + ((c >> 8) & 255) * 6 + (c & 255)) / 10;
	}

	/** Örneği renk ızgarasına indirger; sinema şeritleri (siyah kenarlar) sayılmaz. En parlak noktayı döndürür. */
	static int reduce(int[] px, int w, int h, float[] out) {
		int top = 0, bottom = h - 1, left = 0, right = w - 1, max = 0;
		while ((top < h * 2 / 5) && dark(px, w, top * w, 1, w)) top++;
		while ((h - 1 - bottom < h * 2 / 5) && dark(px, w, bottom * w, 1, w)) bottom--;
		while ((left < w * 2 / 5) && dark(px, w, left, w, h)) left++;
		while ((w - 1 - right < w * 2 / 5) && dark(px, w, right, w, h)) right--;
		int cw = right - left + 1, ch = bottom - top + 1;
		for (int y = 0; y < H; y++) {
			int y0 = top + y * ch / H, y1 = Math.max(y0 + 1, top + (y + 1) * ch / H);
			for (int x = 0; x < W; x++) {
				int x0 = left + x * cw / W, x1 = Math.max(x0 + 1, left + (x + 1) * cw / W);
				long r = 0, g = 0, b = 0;
				int n = 0;
				for (int j = y0; j < y1; j++) for (int i = x0; i < x1; i++) {
					int c = px[j * w + i];
					r += (c >> 16) & 255;
					g += (c >> 8) & 255;
					b += c & 255;
					max = Math.max(max, luma(c));
					n++;
				}
				int k = (y * W + x) * 3;
				out[k] = r / (float) n;
				out[k + 1] = g / (float) n;
				out[k + 2] = b / (float) n;
			}
		}
		return max;
	}

	/** Satır ya da sütun baştan sona siyah mı. */
	private static boolean dark(int[] px, int w, int from, int step, int n) {
		for (int i = 0; i < n; i++) if (luma(px[from + i * step]) > 14) return false;
		return true;
	}

	/** Işık biraz daha canlı ve parlak: zeminde gri leke gibi durmasın. */
	static int vivid(float r, float g, float b, float a) {
		float l = r * .3f + g * .6f + b * .1f;
		return (Math.round(255 * a) << 24) | (ch(l, r) << 16) | (ch(l, g) << 8) | ch(l, b);
	}

	/** Karanlık sahnede ışık kaybolmasın: koyu renk biraz daha açılır, simsiyah yine karanlık kalır. */
	private static float gain(float l) {
		return 1.25f + .55f * Math.max(0, Math.min(1, (110 - l) / 80));
	}

	private static int ch(float l, float v) {
		return Math.max(0, Math.min(255, Math.round((l + (v - l) * 1.6f) * gain(l))));
	}

	/**
	 * Görüntünün çevresine yayılan ışık: her nokta en yakın kenarın renginde. Kenarın dibinde parlak, uzaklaştıkça hem
	 * söner hem komşu renklerle karışır (gerçek ışık gibi; uzakta keskin renk şeritleri kalmaz).
	 */
	static void spread(float[] c, float vw, float vh, float margin, int[] out) {
		for (int y = 0; y < GH; y++) {
			float py = (y + .5f) / GH * (vh + 2 * margin) - margin, v = Math.max(0, Math.min(1, py / vh));
			float dy = Math.max(0, Math.max(-py, py - vh));
			for (int x = 0; x < GW; x++) {
				float px = (x + .5f) / GW * (vw + 2 * margin) - margin, u = Math.max(0, Math.min(1, px / vw));
				float dx = Math.max(0, Math.max(-px, px - vw));
				float t = Math.min(1, (float) Math.sqrt(dx * dx + dy * dy) / margin), q = 1 - t;
				float f = .75f * q * q * (3 - 2 * q) + .25f * q * (float) Math.exp(-6 * t);
				int cx = Math.round(u * (W - 1)), cy = Math.round(v * (H - 1));
				int nx = (dy > 0) ? Math.round(t * 3) : 0, ny = (dx > 0) ? Math.round(t * 2) : 0, n = 0;
				float r = 0, g = 0, b = 0;
				for (int j = Math.max(0, cy - ny); j <= Math.min(H - 1, cy + ny); j++)
					for (int i = Math.max(0, cx - nx); i <= Math.min(W - 1, cx + nx); i++) {
						int k = (j * W + i) * 3;
						r += c[k];
						g += c[k + 1];
						b += c[k + 2];
						n++;
					}
				out[y * GW + x] = vivid(r / n, g / n, b / n, f);
			}
		}
	}

	// ---- döngü ----

	private final Runnable loop = this::step;

	/** Işığın geldiği görüntü: ekrandaki yeri, (ayrı yüzeyse) yüzeyi, siyah kenarı ışıyan kap; {@code web}: görüntü kabın ortasında, kenarları sayfanın siyahı. */
	private record Source(View view, @Nullable SurfaceView surface, @Nullable FrameLayout full, float web) {
	}

	@Nullable
	private static Source find(MainActivityDelegate a) {
		try {
			View t = (testView == null) ? null : testView.get();
			if (testFrame != null) return ((t != null) && t.isShown()) ? new Source(t, null, null, 0) : null;
			if (!a.isVideoMode()) return null;
			if ((tube != null) && (a.getActiveFragmentId() == R.id.youtube_fragment)) {
				return ((tube.get() instanceof FrameLayout f) && f.isShown() && (f.getWidth() > 0)
						&& (f.getRootView() == a.findViewById(R.id.main_activity).getRootView())) ? new Source(f, null, f, webAspect) : null;
			}
			BodyLayout b = a.getBody();
			if ((b == null) || !b.isVideoMode()) return null; // küçük pencerede ışık yok
			VideoView vv = b.getVideoView();
			if ((vv == null) || !vv.isShown() || !(vv.getChildAt(0) instanceof SurfaceView s) || !s.isShown() || (s.getWidth() <= 0)) return null;
			return new Source(s, s, vv, 0);
		} catch (Throwable ex) {
			return null;
		}
	}

	/** Web oynatıcısındaki videonun eni / boyu. */
	private static float webAspect = 16f / 9;

	/** Sayfadan gelen kare: "1920x1080:RRGGBB…"; {@code out} dolarsa videonun en / boy oranı, okunamadıysa 0. */
	static float parse(String s, int[] out) {
		int x = s.indexOf('x'), p = s.indexOf(':');
		if ((x <= 0) || (p < x) || (s.length() != p + 1 + out.length * 6)) return 0;
		try {
			float w = Integer.parseInt(s.substring(0, x)), h = Integer.parseInt(s.substring(x + 1, p));
			if ((w <= 0) || (h <= 0)) return 0;
			for (int i = 0; i < out.length; i++) out[i] = 0xFF000000 | Integer.parseInt(s.substring(p + 1 + i * 6, p + 7 + i * 6), 16);
			return Math.max(.4f, Math.min(3f, w / h));
		} catch (NumberFormatException ex) {
			return 0;
		}
	}

	/** Kabın ortasına sığan görüntü (web oynatıcısı böyle yerleştirir). */
	static Rect fit(int left, int top, int w, int h, float aspect) {
		int vw = Math.min(w, Math.round(h * aspect)), vh = Math.min(h, Math.round(w / aspect));
		int x = left + (w - vw) / 2, y = top + (h - vh) / 2;
		return new Rect(x, y, x + vw, y + vh);
	}

	private void step() {
		MainActivityDelegate a = act.get();
		View main = null;
		try {
			main = (a == null) ? null : a.findViewById(R.id.main_activity);
		} catch (Throwable ignore) { // ekran kapanıyor
		}
		if ((main == null) || !main.isAttachedToWindow()) {
			running = false;
			level = 0;
			return;
		}
		YoldaGlow glow = YoldaGlow.of(main);
		long now = SystemClock.uptimeMillis();
		boolean still = YoldaMotion.still(), car = a.isCarActivity();
		Source s = find(a);
		boolean playing = (testFrame != null) || a.getMediaSessionCallback().isPlaying();
		if (s != null) {
			if (!seen) {
				seen = true;
				lit = false;
				fails = 0;
				asked = 0;
			}
			place(s, main);
			if (busy && (now - asked > 4000)) busy = false; // sayfa kapandı, cevap gelmeyecek
			if (playing && !busy && (now - asked >= (still ? 2500 : car ? 500 : 400) * (long) ((fails > 4) ? 5 : 1))) {
				asked = now;
				busy = true;
				sample(a, s);
			}
		} else seen = false;
		boolean on = (s != null) && lit && ((glow == null) || !glow.alerting());
		float to = on ? 1f : 0f, was = level;
		level = still ? to : (Math.abs(to - level) < .04f) ? to : (level + (to - level) * .22f);
		float move = 0;
		if (level > 0) {
			float k = still ? 1f : .20f;
			for (int i = 0; i < cur.length; i++) {
				float q = (target[i] - cur[i]) * k;
				move = Math.max(move, Math.abs(q));
				cur[i] += q;
			}
		}
		if ((move > .6f) || (was != level) || !old.equals(dst)) {
			old.set(dst);
			float m = margin(main);
			spread(cur, Math.max(1, dst.width() - 2 * m), Math.max(1, dst.height() - 2 * m), m, halo);
			light.setPixels(halo, 0, GW, 0, 0, GW, GH);
			show(main, glow, s);
		}
		if (glow != null) {
			if (!on) glow.setVideo(0, 0);
			else if (now - toned > 2500) { // bütün zemin de videonun rengine döner; seyrek, sürekli çizim olmasın
				toned = now;
				glow.setVideo(average(0, W / 2), average(W / 2, W));
			}
		}
		if ((s == null) && (level == 0)) {
			running = false;
			return;
		}
		ui.postDelayed(loop, (!playing && (move <= .6f) && (was == level)) ? 700 : still ? 500 : car ? 130 : 90);
	}

	private static float margin(View v) {
		return 150 * v.getResources().getDisplayMetrics().density;
	}

	private void place(Source s, View main) {
		int m = Math.round(margin(main));
		View v = s.view();
		v.getLocationInWindow(at);
		if (s.web() > 0) box.set(fit(at[0], at[1], v.getWidth(), v.getHeight(), s.web()));
		else box.set(at[0], at[1], at[0] + v.getWidth(), at[1] + v.getHeight());
		dst.set(box.left - m, box.top - m, box.right + m, box.bottom + m);
	}

	/** Işığı gösteren yerler: sayfanın zemini ve videonun kendi siyah kenarları. */
	private void show(View main, @Nullable YoldaGlow glow, @Nullable Source s) {
		if (glow != null) {
			glow.setAmbient((level > 0) ? this : null, main);
			glow.invalidateSelf();
		}
		FrameLayout vv = (s == null) ? null : s.full();
		if ((vv != null) && (s.web() > 0)) { // sayfanın siyahı opak: ışık önüne, görüntünün dışına eklenir
			if (!(vv.getForeground() instanceof Front f) || (f.of != this)) vv.setForeground(new Front(this, vv));
			else f.invalidateSelf();
			host = new WeakReference<>(vv);
		} else if (vv != null) {
			if (!(vv.getBackground() instanceof Back b) || (b.of != this)) vv.setBackground(new Back(this, vv));
			else b.invalidateSelf();
			host = new WeakReference<>(vv);
		} else if ((host != null) && (host.get() != null)) host.get().invalidate();
	}

	private int average(int from, int to) {
		float r = 0, g = 0, b = 0;
		for (int y = 0; y < H; y++) for (int x = from; x < to; x++) {
			int k = (y * W + x) * 3;
			r += target[k];
			g += target[k + 1];
			b += target[k + 2];
		}
		int n = H * (to - from);
		return vivid(r / n, g / n, b / n, 1f);
	}

	/** YouTube karesinin boyu: görüntü ayrı donanım katmanında çizilebiliyor, ekrandan siyah okunuyordu; sayfadan alınır. */
	private static final int WW = 32, WH = 18;

	private void sample(MainActivityDelegate a, Source s) {
		if ((s.web() > 0) && (testFrame == null)) {
			YoldaTubeInline.Host h = YoldaTubeInline.host;
			boolean sent = (h != null) && h.grab(WW, WH, r -> {
				int[] px = new int[WW * WH];
				float k = parse(r, px);
				if (k > 0) webAspect = k;
				got((k > 0) ? px : null, WW, WH);
			});
			if (!sent) got(null, 0, 0);
			return;
		}
		if (worker == null) {
			HandlerThread t = new HandlerThread("yolda-isik", android.os.Process.THREAD_PRIORITY_BACKGROUND);
			t.start();
			worker = new Handler(t.getLooper());
		}
		Bitmap tf = testFrame;
		Surface sf = (s.surface() == null) ? null : s.surface().getHolder().getSurface();
		android.view.Window win = (s.surface() == null) ? a.getWindow() : null;
		Rect r = new Rect(box);
		worker.post(() -> {
			try {
				if (tf != null) {
					new Canvas(shot).drawBitmap(tf, null, new Rect(0, 0, SW, SH), p);
					took(PixelCopy.SUCCESS);
				} else if (sf != null) {
					if (sf.isValid()) PixelCopy.request(sf, shot, this::took, worker);
					else took(PixelCopy.ERROR_SOURCE_INVALID);
				} else if ((win != null) && (win.peekDecorView() != null)) PixelCopy.request(win, r, shot, this::took, worker);
				else took(PixelCopy.ERROR_SOURCE_INVALID);
			} catch (Throwable ex) { // görüntü o an kapandı
				took(PixelCopy.ERROR_UNKNOWN);
			}
		});
	}

	/** Örnek alındı (ayrı iş parçacığı). */
	private void took(int result) {
		int[] px = null;
		if (result == PixelCopy.SUCCESS) shot.getPixels(px = new int[SW * SH], 0, SW, 0, 0, SW, SH);
		got(px, SW, SH);
	}

	private void got(@Nullable int[] px, int w, int h) {
		float[] next = null;
		if (px != null) {
			float[] o = new float[W * H * 3];
			if ((reduce(px, w, h, o) >= 10) || lit) next = o; // baştan beri simsiyahsa görüntü okunamıyor demektir
		}
		float[] n = next;
		ui.post(() -> {
			busy = false;
			if (n != null) fails = 0;
			else if (++fails < 4) return;
			float[] v = (n != null) ? n : lit ? null : cover();
			if (v == null) return;
			target = v;
			if (!lit) System.arraycopy(v, 0, cur, 0, cur.length);
			lit = true;
		});
	}

	/** Görüntü okunamıyorsa videonun resminin renkleri (varsa). */
	@Nullable
	private static float[] cover() {
		YoldaArt.Art a = YoldaArt.current();
		if (a == null) return null;
		float[] o = new float[W * H * 3];
		for (int i = 0; i < W * H; i++) {
			int c = (i % W < W / 2) ? a.c1() : a.c2();
			o[i * 3] = Color.red(c);
			o[i * 3 + 1] = Color.green(c);
			o[i * 3 + 2] = Color.blue(c);
		}
		return o;
	}

	/** Işığı çizer; {@code x, y}: çizim alanının penceredeki yeri. */
	void draw(Canvas c, int x, int y) {
		if (level <= 0) return;
		p.setAlpha(Math.round(245 * level));
		c.save();
		c.translate(-x, -y);
		c.drawBitmap(light, null, dst, p);
		c.restore();
	}

	/**
	 * Tam ekran YouTube: ışık sayfanın üstüne, yalnız görüntünün dışına eklenir. Toplanarak karıştığı için kenardaki
	 * oynatıcı düğmeleri okunur kalır; dokunmayı yutmaz.
	 */
	private static final class Front extends Drawable {
		final YoldaAmbient of;
		private final WeakReference<View> v;
		private final int[] q = new int[2];
		private final Paint add = new Paint(Paint.FILTER_BITMAP_FLAG);

		Front(YoldaAmbient of, View v) {
			this.of = of;
			this.v = new WeakReference<>(v);
			add.setXfermode(new android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.ADD));
		}

		@Override
		public void draw(@NonNull Canvas c) {
			View w = v.get();
			if ((w == null) || (of.level <= 0)) return;
			w.getLocationInWindow(q);
			c.save();
			c.translate(-q[0], -q[1]);
			c.clipOutRect(of.box);
			add.setAlpha(Math.round(200 * of.level));
			c.drawBitmap(of.light, null, of.dst, add);
			c.restore();
		}

		@Override
		public void setAlpha(int alpha) {
		}

		@Override
		public void setColorFilter(@Nullable ColorFilter f) {
		}

		@Override
		public int getOpacity() {
			return PixelFormat.TRANSLUCENT;
		}
	}

	/** Videonun siyah kenarları: ışık oraya da taşar. */
	private static final class Back extends Drawable {
		final YoldaAmbient of;
		private final WeakReference<View> v;
		private final int[] q = new int[2];

		Back(YoldaAmbient of, View v) {
			this.of = of;
			this.v = new WeakReference<>(v);
		}

		@Override
		public void draw(@NonNull Canvas c) {
			c.drawColor(Color.BLACK);
			View w = v.get();
			if (w == null) return;
			w.getLocationInWindow(q);
			of.draw(c, q[0], q[1]);
		}

		@Override
		public void setAlpha(int alpha) {
		}

		@Override
		public void setColorFilter(@Nullable ColorFilter f) {
		}

		@Override
		public int getOpacity() {
			return PixelFormat.OPAQUE;
		}
	}
}
