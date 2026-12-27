package me.aap.fermata.ui.view;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.animation.DecelerateInterpolator;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import me.aap.fermata.ui.fragment.YoldaKokpitPalette;

/**
 * "Tek Cam" görünümü (tasarım 26 Ara): ekran ayrı kutulardan değil, birkaç büyük camdan oluşur. Solda hız, yol
 * kısayolları ve Merhaba Yolda tek cam; sağda kartlar tek camın satırları; altta tek şerit. Hepsinin üstünden aynı
 * anda tek bir ışık geçer, kenarları çalan sesle birlikte nefes alır, sayfa dokunulan camın genişlemesiyle açılır.
 */
public final class YoldaOne {
	public static final String KEY = "tek", NAME = "Tek Cam";
	/** Araç ve telefon ayrı; açıkken Pano anahtarı da açıktır (düzenin iskeleti Pano). */
	public static final String PREF = "one_view", PREF_CAR = "car_one_view";
	/** Bütün camların ortak köşesi (dp). */
	public static final int RADIUS = 30;
	private static final long SWEEP_EVERY = 9000, SWEEP = 1700;

	private YoldaOne() {
	}

	/** Seçili mi. */
	public static boolean on(Context ctx, boolean car) {
		SharedPreferences p = YoldaStyle.prefs(ctx);
		return p.getBoolean(car ? PREF_CAR : PREF, false) && p.getBoolean(car ? "car_pano_view" : "pano_view", false);
	}

	/** Birleşik camın yüzeyi: üstte ışık, altta yazı okunsun diye hafif koyu. */
	public static GradientDrawable glass(Context ctx) {
		GradientDrawable g;
		if (!YoldaGlass.liquid(ctx)) {
			g = new GradientDrawable();
			g.setColor(0xB3181A20);
			g.setStroke(Math.max(1, Math.round(ctx.getResources().getDisplayMetrics().density)), 0x24FFFFFF);
		} else if (YoldaMetal.flat(ctx)) {
			YoldaMetal.Tone t = YoldaMetal.tone(ctx);
			g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{t.deep() | 0xFF000000, YoldaKokpitPalette.blend(t.deep() | 0xFF000000, 0xFF000000, .45f)});
		} else g = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{0x24FFFFFF, 0x2E0A0608, 0x570A0608});
		g.setCornerRadius(RADIUS * ctx.getResources().getDisplayMetrics().density);
		return g;
	}

	/** İç sayfanın camı: yazı yoğun olduğu için saydam görünümlerde daha koyu (manzaranın parlak yerinde soluk yazı kayboluyordu). */
	static GradientDrawable page(Context ctx) {
		GradientDrawable g = glass(ctx);
		if (YoldaGlass.liquid(ctx) && !YoldaMetal.flat(ctx)) g.setColors(new int[]{0x4D0A0608, 0x730A0608, 0x800A0608});
		return g;
	}

	/** Görünümü birleşik cam yapar; içindekiler köşelerde kesilir. */
	public static void paint(View v, boolean clip) {
		YoldaGlass.paint(v, glass(v.getContext()));
		if (!clip) return;
		float r = RADIUS * v.getResources().getDisplayMetrics().density;
		v.setOutlineProvider(new ViewOutlineProvider() {
			@Override
			public void getOutline(View x, Outline o) {
				o.setRoundRect(0, 0, x.getWidth(), x.getHeight(), r);
			}
		});
		v.setClipToOutline(true);
	}

	/** Basınca hafifçe parlayan, kendi kutusu olmayan düğme. */
	public static void flat(View v, float radiusDp) {
		GradientDrawable mask = new GradientDrawable();
		mask.setColor(0xFFFFFFFF);
		mask.setCornerRadius(radiusDp * v.getResources().getDisplayMetrics().density);
		v.setBackground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(0x38FFFFFF), null, mask));
	}

	/** İçinde satırlar olan kabı tek cama çevirir: düğmelerin kendi kutuları kalkar, aralarına ince çizgi gelir. */
	public static void join(LinearLayout g, boolean car) {
		for (int i = 0; i < g.getChildCount(); i++) {
			if (!(g.getChildAt(i) instanceof ViewGroup r)) continue;
			((LinearLayout.LayoutParams) r.getLayoutParams()).topMargin = 0;
			for (int j = 0; j < r.getChildCount(); j++) {
				View v = r.getChildAt(j);
				int l = v.getPaddingLeft(), t = v.getPaddingTop(), rr = v.getPaddingRight(), b = v.getPaddingBottom();
				flat(v, 20);
				v.setPadding(l, t, rr, b);
				if (v.getLayoutParams() instanceof LinearLayout.LayoutParams x) x.leftMargin = 0;
			}
		}
		paint(g, true);
		g.setForeground(new Lines(g, false, true));
	}

	// ---- bölmeler ----

	/** Camın içindeki ince çizgiler: satırların arası ve (istenirse) satırdaki düğmelerin arası; uçları kaybolur. */
	public static final class Lines extends Drawable {
		private final ViewGroup of;
		private final boolean edges, cells;
		private final Paint p = new Paint();
		private final float d;
		private Shader across, down;
		private final Matrix m = new Matrix();

		/** {@code of}: satırları tutan görünüm; {@code edges}: en üstte ve en altta da çizgi; {@code cells}: düğmelerin arası. */
		public Lines(ViewGroup of, boolean edges, boolean cells) {
			this.of = of;
			this.edges = edges;
			this.cells = cells;
			d = Math.max(1f, of.getResources().getDisplayMetrics().density * .8f);
			int c = 0x40FFFFFF, no = 0x00FFFFFF;
			across = new LinearGradient(0, 0, 1, 0, new int[]{no, c, c, no}, new float[]{0f, .18f, .82f, 1f}, Shader.TileMode.CLAMP);
			down = new LinearGradient(0, 0, 0, 1, new int[]{no, c, c, no}, new float[]{0f, .25f, .75f, 1f}, Shader.TileMode.CLAMP);
		}

		private void h(Canvas c, float y, float w) {
			m.setScale(w, 1);
			across.setLocalMatrix(m);
			p.setShader(across);
			c.drawRect(0, y - d / 2, w, y + d / 2, p);
		}

		@Override
		public void draw(@NonNull Canvas c) {
			int n = of.getChildCount();
			float w = getBounds().width();
			if ((n == 0) || (w <= 0)) return;
			if (edges) {
				h(c, Math.max(d / 2, of.getChildAt(0).getTop()), w);
				h(c, Math.min(getBounds().height() - d / 2, of.getChildAt(n - 1).getBottom()), w);
			}
			for (int i = 0; i < n; i++) {
				View r = of.getChildAt(i);
				if (i > 0) h(c, r.getTop(), w);
				if (!cells || !(r instanceof ViewGroup g)) continue;
				for (int j = 1; j < g.getChildCount(); j++) {
					float x = (g.getChildAt(j - 1).getRight() + g.getChildAt(j).getLeft()) / 2f;
					m.setScale(1, r.getHeight());
					m.postTranslate(0, r.getTop());
					down.setLocalMatrix(m);
					p.setShader(down);
					c.drawRect(x - d / 2, r.getTop(), x + d / 2, r.getBottom(), p);
				}
			}
		}

		@Override
		public void setAlpha(int a) {
		}

		@Override
		public void setColorFilter(@Nullable ColorFilter cf) {
		}

		@Override
		public int getOpacity() {
			return PixelFormat.TRANSLUCENT;
		}
	}

	// ---- ortak ışık ----

	/** Camın üstünden geçen ışık ve sesle parlayan kenar. Yeri ekrana göre hesaplanır: ışık bir camdan ötekine geçer. */
	public static final class Sheen extends Drawable {
		private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG), rim = new Paint(Paint.ANTI_ALIAS_FLAG);
		private final float d, left;
		private final boolean car;
		private final RectF r = new RectF();
		private final Path clip = new Path();
		private final Matrix m = new Matrix();
		private final int[] at = new int[2];
		private final Runnable tick = this::invalidateSelf;
		private Shader band;
		private float span;

		/** {@code leftPx}: camın görünümün solundan uzaklığı (px). */
		Sheen(Context ctx, float leftPx, boolean car) {
			d = ctx.getResources().getDisplayMetrics().density;
			left = leftPx;
			this.car = car;
			rim.setStyle(Paint.Style.STROKE);
			rim.setStrokeWidth(1.6f * d);
			rim.setColor((YoldaMetal.on(ctx) ? YoldaMetal.tone(ctx).hi() : YoldaKokpitPalette.blend(YoldaStyle.signal(ctx) | 0xFF000000, 0xFFFFFFFF, .35f)) & 0xFFFFFF);
		}

		public static void on(View v, float leftPx, boolean car) {
			v.setForeground(new Sheen(v.getContext(), leftPx, car));
		}

		@Override
		protected void onBoundsChange(@NonNull Rect b) {
			r.set(b.left + left, b.top, b.right, b.bottom);
			clip.reset();
			float q = Math.min(RADIUS * d, r.height() / 2);
			clip.addRoundRect(r, q, q, Path.Direction.CW);
		}

		@Override
		public void draw(@NonNull Canvas c) {
			unscheduleSelf(tick);
			if (r.isEmpty() || !YoldaMotion.calm()) return;
			long now = SystemClock.uptimeMillis(), ph = now % SWEEP_EVERY;
			boolean play = YoldaArt.playing();
			if (play) {
				float q = Math.min(RADIUS * d, r.height() / 2), in = .8f * d;
				rim.setAlpha(Math.round(255 * Math.min(.85f, .10f + .75f * YoldaGlow.beat())));
				c.drawRoundRect(r.left + in, r.top + in, r.right - in, r.bottom - in, q, q, rim);
			}
			if (ph < SWEEP) {
				Drawable.Callback cb = getCallback();
				View v = (cb instanceof View x) ? x : null, root = (v == null) ? null : v.getRootView();
				if (v != null) {
					v.getLocationInWindow(at);
					float w = root.getWidth();
					if ((band == null) || (span != w)) {
						span = w;
						band = new LinearGradient(0, 0, w * .16f, 0, new int[]{0x00FFFFFF, 0x2EFFFFFF, 0x4DFFFFFF, 0x00FFFFFF},
								new float[]{0f, .55f, .8f, 1f}, Shader.TileMode.CLAMP);
					}
					float k = ph / (float) SWEEP;
					m.setSkew(-.35f, 0);
					m.postTranslate((k * 1.4f - .2f) * w - at[0] + at[1] * -.35f, 0);
					band.setLocalMatrix(m);
					p.setShader(band);
					c.save();
					c.clipPath(clip);
					c.drawRect(r, p);
					c.restore();
				}
			}
			long gap = (ph < SWEEP) ? (YoldaGlow.holding(now) ? 90 : YoldaGlow.SMOOTH) : play ? (YoldaGlow.holding(now) ? 120 : car ? 66 : 33) : (SWEEP_EVERY - ph);
			scheduleSelf(tick, now + gap);
		}

		@Override
		public boolean setVisible(boolean visible, boolean restart) {
			boolean b = super.setVisible(visible, restart);
			if (visible) invalidateSelf();
			else unscheduleSelf(tick);
			return b;
		}

		@Override
		public void setAlpha(int a) {
		}

		@Override
		public void setColorFilter(@Nullable ColorFilter cf) {
		}

		@Override
		public int getOpacity() {
			return PixelFormat.TRANSLUCENT;
		}
	}

	/** Yatayda kayan ışık: önde giden kenar hızlı, arkadaki yavaş; ışık uzar, sonra toplanır. */
	static final class Slide {
		float l = -1, r = -1;
		private long last;

		void start() {
			last = 0;
		}

		/** Bir kare ilerler; hedefe varmadıysa true. */
		boolean step(float tl, float tr) {
			long now = SystemClock.uptimeMillis();
			if ((l < 0) || YoldaMotion.still()) {
				l = tl;
				r = tr;
			} else {
				float dt = (last == 0) ? .016f : Math.min(.05f, (now - last) / 1000f);
				boolean right = tl > l;
				l += (tl - l) * Math.min(1f, dt * (right ? 9 : 20));
				r += (tr - r) * Math.min(1f, dt * (right ? 20 : 9));
			}
			last = now;
			if (Math.abs(l - tl) + Math.abs(r - tr) > 1) return true;
			l = tl;
			r = tr;
			last = 0;
			return false;
		}
	}

	// ---- alt şerit ----

	/**
	 * Dört düğmenin tek camı: dokunulan düğmenin altında ışık belirir ve söner. Kalıcı seçim yok: ana sayfada hiçbir
	 * düğme seçili değil; eskiden son dokunulan (ör. TV) ana sayfaya dönünce de işaretli kalıyordu.
	 */
	public static final class Dock extends LinearLayout {
		private int chosen = -1;
		private float lit;
		private long at, frame;
		private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG), line = new Paint(Paint.ANTI_ALIAS_FLAG);
		private final float d;
		private int fillH;

		public Dock(Context ctx, boolean car) {
			super(ctx);
			d = getResources().getDisplayMetrics().density;
			setGravity(android.view.Gravity.CENTER_VERTICAL);
			YoldaOne.paint(this, false);
			setWillNotDraw(false);
			line.setStyle(Paint.Style.STROKE);
			line.setStrokeWidth(d);
			line.setColor(0x66FFFFFF);
			Sheen.on(this, 0, car);
		}

		@Override
		public boolean onInterceptTouchEvent(MotionEvent e) {
			if (e.getActionMasked() == MotionEvent.ACTION_DOWN)
				for (int i = 0; i < getChildCount(); i++)
					if ((e.getX() >= getChildAt(i).getLeft()) && (e.getX() < getChildAt(i).getRight())) choose(i);
			return false;
		}

		public void choose(int i) {
			chosen = i;
			at = frame = SystemClock.uptimeMillis();
			invalidate();
		}

		/** Şu an parlayan düğme (testler); yoksa -1. */
		public int marked() {
			return (lit > .01f) ? chosen : -1;
		}

		@Override
		protected void onDraw(@NonNull Canvas c) {
			super.onDraw(c);
			if ((chosen < 0) || (chosen >= getChildCount())) return;
			long now = SystemClock.uptimeMillis();
			boolean on = now - at < 260;
			float dt = Math.min(.05f, (now - frame) / 1000f);
			frame = now;
			lit += ((on ? 1f : 0f) - lit) * Math.min(1f, dt * (on ? 22 : 7));
			if (!on && ((lit < .02f) || YoldaMotion.still())) {
				lit = 0;
				chosen = -1;
				return;
			}
			View v = getChildAt(chosen);
			float in = 5 * d, tl = v.getLeft() + in, tr = v.getRight() - in, h = getHeight();
			if (fillH != getHeight()) {
				fillH = getHeight();
				p.setShader(new LinearGradient(0, in, 0, h - in, 0x52FFFFFF, 0x1AFFFFFF, Shader.TileMode.CLAMP));
			}
			float q = (h - 2 * in) / 2;
			p.setAlpha(Math.round(255 * lit));
			line.setAlpha(Math.round(0x66 * lit));
			c.drawRoundRect(tl, in, tr, h - in, q, q, p);
			c.drawRoundRect(tl, in, tr, h - in, q, q, line);
			postInvalidateOnAnimation();
		}
	}

	// ---- giriş ----

	/** Camlar sırayla yerine oturur: {@code views} sırasıyla, her biri verilen yönden (dp). */
	public static void enter(View[] views, float[][] from) {
		if (YoldaMotion.still()) return;
		for (int i = 0; i < views.length; i++) {
			View v = views[i];
			if (v == null) continue;
			float d = v.getResources().getDisplayMetrics().density;
			v.animate().cancel();
			v.setAlpha(0f);
			v.setTranslationX(from[i][0] * d);
			v.setTranslationY(from[i][1] * d);
			v.animate().alpha(1f).translationX(0f).translationY(0f).setStartDelay((long) from[i][2]).setDuration(460)
					.setInterpolator(new DecelerateInterpolator(2.2f)).withEndAction(() -> rest(v)).start();
			v.postDelayed(() -> rest(v), (long) from[i][2] + 900); // yarıda kesilen canlandırma camı görünmez bırakmasın
		}
	}

	private static void rest(View v) {
		v.animate().setStartDelay(0);
		v.setAlpha(1f);
		v.setTranslationX(0f);
		v.setTranslationY(0f);
	}

	// ---- cam akarak açılır ----

	@Nullable
	private static int[] source;
	private static long sourceAt;
	@Nullable
	private static ValueAnimator running;
	/** Son açılan sayfanın büyüdüğü cam: ana sayfaya dönünce cam oraya toplanır. */
	@Nullable
	private static int[] back;
	private static long homeAt;

	/** Ana sayfaya dönülüyor. */
	public static void homecoming() {
		homeAt = SystemClock.uptimeMillis();
	}

	/** Açılacak sayfa bu camdan büyüsün. */
	public static void flowFrom(View glass, int leftPx) {
		int[] a = new int[2];
		glass.getLocationOnScreen(a);
		source = new int[]{a[0] + leftPx, a[1], a[0] + glass.getWidth(), a[1] + glass.getHeight()};
		sourceAt = SystemClock.uptimeMillis();
	}

	/** Yeni sayfa: dokunulan cam sayfanın boyuna akar, içerik onun içinde belirir. Yapıldıysa true. */
	static boolean flow(View page) {
		long now = SystemClock.uptimeMillis();
		boolean home = now - homeAt < 900;
		int[] s = home ? back : source;
		homeAt = 0;
		source = null;
		if (!home && (now - sourceAt > 900)) s = null;
		back = home ? null : s;
		if (running != null) running.end();
		if ((s == null) || YoldaMotion.still() || (page.getWidth() == 0)
				|| !(page.getParent() instanceof ViewGroup host)) return false;
		int[] o = new int[2], a = new int[2];
		page.setTranslationY(0f);
		page.setScaleX(1f);
		page.setScaleY(1f);
		host.getLocationOnScreen(o);
		page.getLocationOnScreen(a);
		float d = page.getResources().getDisplayMetrics().density;
		boolean pane = !home && YoldaPane.is(host); // sayfaların ortak camı: kabın kendisi dokunulan camdan büyür
		float e8 = pane ? 0 : 8 * d;
		float[] to = {a[0] - o[0] + e8, a[1] - o[1] + e8, a[0] - o[0] + page.getWidth() - e8, a[1] - o[1] + page.getHeight() - e8};
		Rect grown = pane ? new Rect() : null;
		if (pane) YoldaPane.reveal(host, grown);
		float[] from = {s[0] - o[0], s[1] - o[1], s[2] - o[0], s[3] - o[1]};
		GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{0x47FFFFFF, 0x1FFFFFFF, 0x2EFFFFFF});
		g.setCornerRadius(RADIUS * d);
		g.setStroke(Math.max(1, Math.round(1.4f * d)), 0x8CFFFFFF);
		page.setAlpha(home ? 1f : 0f);
		host.getOverlay().add(g);
		ValueAnimator an = running = ValueAnimator.ofFloat(0f, 1f);
		an.setDuration(380);
		an.setInterpolator(null);
		an.addUpdateListener(x -> {
			float t = (float) x.getAnimatedValue(), e = 1 - (float) Math.exp(-7.5f * t) * (1 + 7.5f * t), k = home ? 1 - e : e; // taşmadan yetişir; dönüşte tersine
			g.setBounds(Math.round(from[0] + (to[0] - from[0]) * k), Math.round(from[1] + (to[1] - from[1]) * k),
					Math.round(from[2] + (to[2] - from[2]) * k), Math.round(from[3] + (to[3] - from[3]) * k));
			g.setAlpha(Math.round(255 * Math.max(0f, Math.min(1f, (1 - t) / .45f))));
			if (grown != null) {
				grown.set(g.getBounds());
				if (!grown.intersect(0, 0, host.getWidth(), host.getHeight())) grown.set(0, 0, host.getWidth(), host.getHeight());
				host.invalidateOutline();
			}
			host.invalidate();
			if (home) return; // ana sayfanın camları kendi sırasıyla gelir
			float in = Math.max(0f, Math.min(1f, (t - .3f) / .6f));
			page.setAlpha(in);
			page.setTranslationY((1 - in) * (1 - in) * 16 * d);
		});
		an.addListener(new AnimatorListenerAdapter() {
			@Override
			public void onAnimationEnd(@NonNull Animator x) {
				if (running == an) running = null;
				host.getOverlay().remove(g);
				if (grown != null) YoldaPane.reveal(host, null);
				page.setAlpha(1f);
				page.setTranslationY(0f);
			}
		});
		an.start();
		return true;
	}

	// ---- uçan kapak ----

	/** Ana sayfadaki küçük kapak: sayfa açılınca sol cama, dönünce geri uçar. */
	@Nullable
	private static java.lang.ref.WeakReference<View> cover;
	private static int[] coverAt;

	public static void cover(@Nullable View v) {
		cover = (v == null) ? null : new java.lang.ref.WeakReference<>(v);
		if (v == null) coverAt = null;
	}

	/** Kapağın ana sayfadaki yeri; sayfa gizlenince de bilinir (son görülen yeri). Yoksa null. */
	@Nullable
	static int[] coverRect() {
		View v = (cover == null) ? null : cover.get();
		int[] r = rect(v);
		if (r != null) coverAt = r;
		return coverAt;
	}

	@Nullable
	static View coverView() {
		return (cover == null) ? null : cover.get();
	}

	/** Görünümün ekrandaki yeri; ekranda değilse null. */
	@Nullable
	static int[] rect(@Nullable View v) {
		if ((v == null) || !v.isShown() || (v.getWidth() == 0)) return null;
		int[] a = new int[2];
		v.getLocationOnScreen(a);
		return new int[]{a[0], a[1], a[0] + v.getWidth(), a[1] + v.getHeight()};
	}

	/** Kapak bir yerden ötekine yay çizerek uçar; {@code target} uçuş bitene dek saklanır. */
	static void fly(View root, android.graphics.Bitmap bmp, @Nullable int[] from, View target) {
		int[] to = rect(target);
		if ((from == null) || (to == null) || YoldaMotion.still() || !(root instanceof ViewGroup host)) return;
		int[] o = new int[2];
		host.getLocationOnScreen(o);
		float d = root.getResources().getDisplayMetrics().density;
		Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
		android.graphics.BitmapShader sh = new android.graphics.BitmapShader(bmp, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
		p.setShader(sh);
		p.setShadowLayer(10 * d, 0, 4 * d, 0x80000000);
		RectF r = new RectF();
		Matrix m = new Matrix();
		Drawable art = new Drawable() {
			@Override
			public void draw(@NonNull Canvas c) {
				float k = Math.max(r.width() / bmp.getWidth(), r.height() / bmp.getHeight());
				m.setScale(k, k);
				m.postTranslate(r.centerX() - bmp.getWidth() * k / 2, r.centerY() - bmp.getHeight() * k / 2);
				sh.setLocalMatrix(m);
				c.drawRoundRect(r, r.width() * .24f, r.width() * .24f, p);
			}

			@Override
			public void setAlpha(int a) {
				p.setAlpha(a);
			}

			@Override
			public void setColorFilter(@Nullable ColorFilter cf) {
			}

			@Override
			public int getOpacity() {
				return PixelFormat.TRANSLUCENT;
			}
		};
		art.setBounds(0, 0, host.getWidth(), host.getHeight());
		host.getOverlay().add(art);
		target.setAlpha(0f);
		ValueAnimator an = ValueAnimator.ofFloat(0f, 1f);
		an.setDuration(520);
		an.setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator());
		float lift = 34 * d;
		an.addUpdateListener(x -> {
			float t = (float) x.getAnimatedValue(), up = (float) Math.sin(Math.PI * t) * lift, big = 1 + .22f * (float) Math.sin(Math.PI * t);
			float cx = lerp(from[0] + from[2], to[0] + to[2], t) / 2 - o[0], cy = lerp(from[1] + from[3], to[1] + to[3], t) / 2 - o[1] - up;
			float hw = lerp(from[2] - from[0], to[2] - to[0], t) * big / 2, hh = lerp(from[3] - from[1], to[3] - to[1], t) * big / 2;
			r.set(cx - hw, cy - hh, cx + hw, cy + hh);
			art.invalidateSelf();
			host.invalidate();
		});
		an.addListener(new AnimatorListenerAdapter() {
			@Override
			public void onAnimationEnd(@NonNull Animator x) {
				host.getOverlay().remove(art);
				target.setAlpha(1f);
			}
		});
		an.start();
	}

	private static float lerp(float a, float b, float t) {
		return a + (b - a) * t;
	}
}
