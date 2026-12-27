package me.aap.fermata.ui.view;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.RuntimeShader;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewTreeObserver;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import java.lang.ref.WeakReference;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

import me.aap.fermata.ui.fragment.YoldaLog;

/**
 * "Mercekli Liquid" cam görünümü (tasarım 24 Ara): zemin akışkan ışık kıvrımlarından oluşur ve cam yüzeyler
 * kenarlarında bu zemini büker. Zemin küçük tek bir görüntüdür (en çok {@link #MAX} px); hem ekrana çizilir hem de
 * camlar ondan örnek alır, ekran hiçbir zaman geri okunmaz.
 * <p>
 * Bükülme Android 13+ ister (AGSL); eskide ve yazılımla çizimde saydam kart + kalın kenar kalır.
 */
public final class YoldaLens {
	private static final int MAX = 480;
	/** Bulanık kopyanın küçültme oranı. */
	private static final int SOFT = 8;
	/** {y, dalga boyu, sıklık, faz, güç, renk}: tasarımdaki dört kıvrım. */
	private static final float[][] RIBBONS = {{.30f, .16f, 1.5f, .4f, .62f, 0}, {.58f, .15f, 1.25f, 2.2f, .58f, 1},
			{.84f, .12f, 1.8f, 4.1f, .45f, 2}, {.44f, .20f, 1.1f, 5.2f, .40f, 2}};

	/** Kenarda ışık bükülsün mü (Liquid Metal'in sade camında yalnız bulanık zemin geçer). */
	private final boolean bend;
	/** Liquid Metal'in tonu ve zemininde akan dalgalar (yoksa null). */
	@Nullable
	private final YoldaMetal.Tone metal;
	@Nullable
	private final YoldaWaves waves;
	private Bitmap still, half;
	private final Bitmap[] softs = new Bitmap[3];

	YoldaLens(boolean bend, @Nullable YoldaMetal.Tone metal, @Nullable YoldaWaves waves) {
		this.bend = bend;
		this.metal = metal;
		this.waves = waves;
		frosted = waves != null; // dalga camın içinden bulanık geçer, yazının arkasında çizgi kalmaz
	}

	private int w, h;
	private float outW, outH;
	private final Bitmap[] masks = new Bitmap[4]; // üç renk + parlak sırt
	private final Bitmap[] pool = new Bitmap[3]; // çizilen görüntü ekran kartında okunurken üstüne yazılmasın
	private int next;
	private Bitmap img, soft;
	private BitmapShader imgShader, softShader;
	private int version;
	private int k0, k1, k2, k3;
	private final Paint p = new Paint(Paint.FILTER_BITMAP_FLAG);
	/**
	 * Çizilmiş bütün camlar. Ortak liste: tema yenilenince zemin yeni bir mercekle değişir; liste merceğe özelken eski
	 * camlar yenisinden haberdar olmuyor, düğmeler eski temanın renginde kalıyordu.
	 */
	private static final List<WeakReference<Pane>> panes = new ArrayList<>();

	/** Zemin canlı sahne: camlar onun bulanık kopyasını gösterir (buzlu cam). */
	private boolean frosted;

	/** Sahnenin yeni resmi: bütün camlar yenilenir. */
	void show(YoldaWorld.Frame f) {
		frosted = true;
		img = f.scene();
		soft = f.frost();
		w = img.getWidth();
		h = img.getHeight();
		outW = f.w();
		outH = f.h();
		clear = f.frost();
		shaders();
	}

	/** Sahnenin dalgasız bulanık kopyası ve üstüne dalga çizilen üç kopya (gösterilen üstüne yazılmasın). */
	private Bitmap clear;
	private final Bitmap[] washed = new Bitmap[3];
	private int wash;

	/** Dalgalar camların içinden de görünsün: bulanık zemin şimdiki dalgayla yenilenir. */
	void wash(YoldaWaves sea) {
		if (clear == null) return;
		int bw = clear.getWidth(), bh = clear.getHeight();
		wash = (wash + 1) % washed.length;
		Bitmap b = washed[wash];
		if ((b == null) || (b.getWidth() != bw) || (b.getHeight() != bh)) b = washed[wash] = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888);
		Canvas cv = new Canvas(b);
		cv.drawBitmap(clear, 0, 0, null);
		sea.draw(cv, bw, bh, 2.75f * bw / outW, true);
		soft = b;
		shaders();
	}

	/** Zemini (gerekiyorsa) bu renklerle yeniden kurar. */
	void compose(float width, float height, int base, int c1, int c2, int c3) {
		if ((width <= 0) || (height <= 0)) return;
		float s = Math.min(1f, ((waves != null) ? MAX / 2f : MAX) / Math.max(width, height)); // akan zemin sürekli yenilenir: küçük kopya yeter
		int nw = Math.max(2, Math.round(width * s)), nh = Math.max(2, Math.round(height * s));
		boolean size = (nw != w) || (nh != h) || (outW != width) || (outH != height);
		if (!size && (img != null) && (k0 == base) && (k1 == c1) && (k2 == c2) && (k3 == c3)) return;
		if ((nw != w) || (nh != h) || (masks[0] == null)) {
			w = nw;
			h = nh;
			buildMasks(masks, w, h);
			pool[0] = pool[1] = pool[2] = softs[0] = softs[1] = softs[2] = null;
			still = half = null;
		}
		outW = width;
		outH = height;
		k0 = base;
		k1 = c1;
		k2 = c2;
		k3 = c3;
		if (waves != null) {
			if (still == null) still = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
			paint(still, masks, base, c1, c2, c3, 0.16f); // kumaş öne çıksın: durağan kıvrımlar yalnız sezilir
			flow();
			return;
		}
		img = take(pool, w, h);
		paint(img, masks, base, c1, c2, c3, (metal == null) ? 1f : bend ? 0.8f : 0.5f);
		publish();
	}

	/** Zemini dalgaların şimdiki haliyle yeniler (camlar da yenilenir). */
	void flow() {
		if ((waves == null) || (still == null)) return;
		img = take(pool, w, h);
		Canvas cv = new Canvas(img);
		cv.drawBitmap(still, 0, 0, null);
		waves.draw(cv, w, h, 2.75f * w / outW, true);
		publish();
	}

	private Bitmap take(Bitmap[] from, int bw, int bh) {
		if (from == pool) next = (next + 1) % pool.length;
		if (from[next] == null) from[next] = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888);
		return from[next];
	}

	private static void shrink(Bitmap from, Bitmap to) {
		new Canvas(to).drawBitmap(from, null, new Rect(0, 0, to.getWidth(), to.getHeight()), new Paint(Paint.FILTER_BITMAP_FLAG));
	}

	private void publish() {
		// iki adımda küçült: her adımda komşular ortalanır, sonuç yumuşak
		if (half == null) half = Bitmap.createBitmap(Math.max(2, w / 3), Math.max(2, h / 3), Bitmap.Config.ARGB_8888);
		shrink(img, half);
		soft = take(softs, Math.max(2, w / SOFT), Math.max(2, h / SOFT));
		shrink(half, soft);
		shaders();
	}

	private void shaders() {
		imgShader = new BitmapShader(img, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
		softShader = new BitmapShader(soft, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
		if (Build.VERSION.SDK_INT >= 33) {
			imgShader.setFilterMode(BitmapShader.FILTER_MODE_LINEAR);
			softShader.setFilterMode(BitmapShader.FILTER_MODE_LINEAR);
		}
		version++;
		each((pane, v) -> {
			pane.seen = version;
			v.invalidate();
		});
	}

	void draw(Canvas c, Rect bounds) {
		if (img != null) c.drawBitmap(img, null, bounds, p);
	}

	/** Temalar ekranındaki küçük önizleme. */
	static Bitmap preview(YoldaStyle.Theme t, int w, int h) {
		Bitmap[] m = new Bitmap[4];
		buildMasks(m, w, h);
		Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
		paint(b, m, t.base | 0xFF000000, light(t.blobs[0]), light(t.blobs[2]), light(t.blobs[1]), 1f);
		return b;
	}

	/** Liquid Metal'in küçük önizlemesi: tonun ışığı ve dalgaları. */
	static Bitmap previewMetal(YoldaMetal.Tone t, YoldaStyle.Theme th, int w, int h) {
		Bitmap[] m = new Bitmap[4];
		buildMasks(m, w, h);
		Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
		paint(b, m, th.base, th.blobs[0], th.blobs[1], th.blobs[2], 0.6f);
		new YoldaWaves(t, 1f).draw(new Canvas(b), w, h, 1.6f, false);
		return b;
	}

	private static void paint(Bitmap to, Bitmap[] masks, int base, int c1, int c2, int c3, float ribbon) {
		int w = to.getWidth(), h = to.getHeight();
		int[] c = {c1, c3, c2};
		Canvas cv = new Canvas(to);
		cv.drawColor(base | 0xFF000000);
		Paint p = new Paint();
		float q = Math.max(w, h);
		float[][] glows = {{.20f, .25f, .62f, .62f}, {.62f, .02f, .42f, .42f}, {.82f, .70f, .60f, .60f}};
		for (int i = 0; i < 3; i++) {
			float x = glows[i][0] * w, y = glows[i][1] * h, r = glows[i][2] * q, a = glows[i][3];
			p.setShader(new RadialGradient(x, y, r, new int[]{YoldaStyle.alpha(c[i], a), YoldaStyle.alpha(c[i], a * 0.84f),
					YoldaStyle.alpha(c[i], a * 0.5f), YoldaStyle.alpha(c[i], a * 0.16f), YoldaStyle.alpha(c[i], 0f)},
					new float[]{0f, .25f, .5f, .75f, 1f}, Shader.TileMode.CLAMP));
			cv.drawRect(0, 0, w, h, p);
		}
		p.setShader(null);
		for (int i = 0; i < 3; i++) {
			p.setColor(YoldaStyle.alpha(c[i], ribbon));
			cv.drawBitmap(masks[i], 0, 0, p);
		}
		p.setColor(YoldaStyle.alpha(0xFFFFFFFF, ribbon * ribbon));
		cv.drawBitmap(masks[3], 0, 0, p);
		// derinlik: kenarlar koyulaşır, göz ortadaki karta gider
		p.setColor(0xFF000000);
		p.setShader(new RadialGradient(0, 0, 1f, new int[]{0x00000000, 0x00000000, 0x4D000000, 0x8C000000},
				new float[]{0f, .55f, .85f, 1f}, Shader.TileMode.CLAMP));
		p.setDither(true);
		cv.save();
		cv.translate(w * .55f, h * .46f);
		cv.scale(w * .82f, h * .86f);
		cv.drawRect(-1, -1, 1, 1, p);
		cv.restore();
		p.setShader(null);
	}

	/** Kıvrımların maskeleri: üst kenarı keskin, altı yumuşak ışık şeritleri. Boyut değişmedikçe bir kez hesaplanır. */
	private static void buildMasks(Bitmap[] out, int w, int h) {
		float[][] a = new float[4][w * h];
		for (float[] e : RIBBONS) {
			float[] m = a[(int) e[5]];
			for (int x = 0; x < w; x++) {
				float u = x / (float) w;
				float yy = e[0] + e[1] * (float) Math.sin(u * e[2] * 3.14f + e[3]) + .05f * (float) Math.sin(u * 7 + e[3] * 2)
						- (u - .5f) * .35f;
				float amp = e[4] * (.55f + .45f * (float) Math.sin(u * 4 + e[3]));
				if (amp <= 0.01f) continue;
				int from = Math.max(0, (int) ((yy - .035f) * h)), to = Math.min(h - 1, (int) ((yy + .32f) * h));
				for (int y = from; y <= to; y++) {
					float d = y / (float) h - yy, f = amp * (float) Math.exp(-d * d * ((d < 0) ? 5200 : 48));
					int i = y * w + x;
					m[i] = 1 - (1 - m[i]) * (1 - f);
					float hi = f * .46f * ((d < 0) ? 1f : (float) Math.exp(-d * d * 1500));
					a[3][i] = 1 - (1 - a[3][i]) * (1 - hi);
				}
			}
		}
		for (int k = 0; k < 4; k++) {
			Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ALPHA_8);
			int row = b.getRowBytes();
			byte[] px = new byte[row * h];
			for (int y = 0; y < h; y++)
				for (int x = 0; x < w; x++) px[y * row + x] = (byte) Math.round(255 * a[k][y * w + x]);
			b.copyPixelsFromBuffer(ByteBuffer.wrap(px));
			out[k] = b;
		}
	}

	/** Zemin ışığı: çok koyu temada (Asil) kıvrım görünsün diye açılır, parlak temada yazı okunsun diye koyultulur. */
	static int light(int color) {
		int r = (color >> 16) & 0xFF, g = (color >> 8) & 0xFF, b = color & 0xFF;
		int max = Math.max(1, Math.max(r, Math.max(g, b)));
		if (max < 115) {
			float k = 115f / max;
			color = 0xFF000000 | (Math.min(255, Math.round(r * k)) << 16) | (Math.min(255, Math.round(g * k)) << 8)
					| Math.min(255, Math.round(b * k));
		}
		return YoldaGlass.light(color);
	}

	// ---- camın yeri ----

	private interface Each {
		void run(Pane p, View v);
	}

	private void each(Each e) {
		for (int i = panes.size() - 1; i >= 0; i--) {
			Pane p = panes.get(i).get();
			View v = (p == null) ? null : p.view();
			if ((v == null) || !v.isAttachedToWindow()) {
				if (p != null) p.listed = false; // yeniden çizilince kaydolur
				panes.remove(i);
			} else if (p.lens(v) == this) {
				e.run(p, v); // gizliler de: yoksa göründüğünde eski rengi gösteriyordu
			}
		}
	}

	/** Testler için: ekranda olup eski zemini gösteren cam sayısı. */
	public static int stale() {
		int n = 0;
		for (WeakReference<Pane> r : new ArrayList<>(panes)) {
			Pane p = r.get();
			View v = (p == null) ? null : p.view();
			if ((v == null) || !v.isShown()) continue;
			YoldaLens was = p.owner, l = p.lens(v);
			if ((l != null) && ((was != l) || (p.seen != l.version))) n++;
		}
		return n;
	}

	private long lastMove;
	private boolean late;

	/** Her kareden önce: kayan / taşınan camlar zeminin yeni yerini göstersin. {@code gapMs}: araçta seyrek. */
	private void moved(View host, int gapMs) {
		if (panes.isEmpty()) return;
		long now = SystemClock.uptimeMillis();
		if (now - lastMove < gapMs) {
			if (!late) {
				late = true;
				host.postDelayed(() -> {
					late = false;
					moved(host, 0);
				}, gapMs);
			}
			return;
		}
		lastMove = now;
		each((p, v) -> {
			if (!v.isShown()) return;
			if (p.locate(v) || (p.seen != version)) {
				p.seen = version;
				v.invalidate();
			}
		});
	}

	private static final java.util.WeakHashMap<View, Boolean> watched = new java.util.WeakHashMap<>();

	/** Zeminin çizildiği kök: cam yerlerini her kareden önce denetler (yalnız mercekli görünümde iş yapar). */
	static void watch(View root) {
		if (watched.put(root, Boolean.TRUE) != null) return;
		WeakReference<View> ref = new WeakReference<>(root); // dinleyici kökü tutmasın
		ViewTreeObserver.OnPreDrawListener l = () -> {
			View r = ref.get();
			if ((r != null) && (r.getBackground() instanceof YoldaGlow g) && (g.lens() != null))
				g.lens().moved(r, (g.minFrameMs() > 0) ? 66 : 0);
			return true;
		};
		// hangi sayfada olursa olsun kaydırırken bütün camların bulanık zemini yenilenmez (eskiden yalnız ana ekranda bekliyordu)
		ViewTreeObserver.OnScrollChangedListener sl = () -> YoldaGlow.hold(200);
		root.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
			@Override
			public void onViewAttachedToWindow(@NonNull View v) {
				v.getViewTreeObserver().addOnPreDrawListener(l);
				v.getViewTreeObserver().addOnScrollChangedListener(sl);
			}

			@Override
			public void onViewDetachedFromWindow(@NonNull View v) {
				v.getViewTreeObserver().removeOnPreDrawListener(l);
				v.getViewTreeObserver().removeOnScrollChangedListener(sl);
			}
		});
		if (root.isAttachedToWindow()) {
			root.getViewTreeObserver().addOnPreDrawListener(l);
			root.getViewTreeObserver().addOnScrollChangedListener(sl);
		}
	}

	// ---- cam ----

	/** Camın arkası: kenarlarda bükülmüş zemin; {@code fill} ise (deste kartı) bütün yüzey bulanık zemin + renk. */
	static final class Pane extends Drawable {
		private static final int[] tmp = new int[2];
		private final GradientDrawable shape;
		private final float d;
		private final boolean fill;
		private final int tint;
		private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
		private final int[] loc = new int[2], at = new int[2];
		private float scale = 1f;
		private int alpha = 255;
		private boolean fade;
		/** Çizildiği (ya da çizilmesi istenen) zemin sürümü. */
		private int seen = -1;
		private boolean listed;
		@Nullable
		private YoldaLens owner;
		@Nullable
		private WeakReference<View> host;

		Pane(GradientDrawable shape, float density, boolean fill, int tint) {
			this.shape = shape;
			d = density;
			this.fill = fill;
			this.tint = tint;
		}

		@Nullable
		private View view() {
			Callback c = getCallback();
			while (c instanceof Drawable dr) c = dr.getCallback();
			return (c instanceof View v) ? v : null;
		}

		/** Görünümün zemindeki yeri; değiştiyse true. */
		private boolean locate(View v) {
			View h = (host == null) ? null : host.get();
			if (h == null) return false;
			v.getLocationOnScreen(at);
			h.getLocationOnScreen(tmp);
			float s = 1f;
			for (View x = v; x != null; x = (x.getParent() instanceof View pv) ? pv : null) s *= x.getScaleX();
			int nx = at[0] - tmp[0], ny = at[1] - tmp[1];
			if ((nx == loc[0]) && (ny == loc[1]) && (Math.abs(s - scale) < 0.002f)) return false;
			loc[0] = nx;
			loc[1] = ny;
			scale = s;
			return true;
		}

		/** Bir kartın ya da dolu bir yüzeyin içinde mi: arkasında zemin değil o yüzey görünür. */
		private boolean nested(View v) {
			View top = (host == null) ? null : host.get();
			for (View x = (v.getParent() instanceof View pv) ? pv : null; (x != null) && (x != top); x = (x.getParent() instanceof View pv) ? pv : null) {
				Drawable b = x.getBackground();
				if ((b == null) || (b instanceof android.graphics.drawable.RippleDrawable)) continue;
				if (b instanceof android.graphics.drawable.ColorDrawable cd) {
					if (Color.alpha(cd.getColor()) > 0x40) return true;
				} else if (b instanceof android.graphics.drawable.LayerDrawable) return true;
				else if ((b instanceof GradientDrawable g) && ((g.getColor() == null) || (Color.alpha(g.getColor().getDefaultColor()) > 0x40))) return true;
			}
			return false;
		}

		private final Matrix fm = new Matrix();
		private BitmapShader fs;
		private YoldaLens fl;
		private int fv = -1;

		/** Zeminin bulanık kopyası, camın durduğu yerden. */
		private void frost(Canvas c, YoldaLens l, Rect b, float r) {
			if ((fs == null) || (fl != l) || (fv != l.version)) {
				fs = new BitmapShader(l.soft, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
				fl = l;
				fv = l.version;
			}
			float k = 1 / Math.max(0.01f, scale);
			fm.setScale(l.outW / l.soft.getWidth(), l.outH / l.soft.getHeight());
			fm.postTranslate(-loc[0], -loc[1]);
			fm.postScale(k, k);
			fs.setLocalMatrix(fm);
			p.setShader(fs);
			c.drawRoundRect(b.left, b.top, b.right, b.bottom, r, r, p);
			p.setShader(null);
		}

		@Nullable
		private YoldaLens lens(@Nullable View v) {
			if (v == null) return null;
			View h = (host == null) ? null : host.get();
			if ((h == null) || (h.getRootView() != v.getRootView())) {
				h = YoldaStyle.backdropFor(v);
				if (h == null) return null;
				host = new WeakReference<>(h);
			}
			YoldaLens l = (h.getBackground() instanceof YoldaGlow g) ? g.lens() : null;
			if (l == null) return null;
			if (!listed) { // resim henüz hazır değilse de: hazır olunca haberi olsun
				listed = true;
				panes.add(new WeakReference<>(this));
			}
			if (l.img == null) return null;
			if (owner != l) {
				owner = l;
				seen = -1;
			}
			return l;
		}

		@Override
		public void draw(@NonNull Canvas c) {
			Rect b = getBounds();
			if (b.isEmpty() || (alpha == 0) || rounded(shape)) return;
			float r = radius(shape, b);
			View v = view();
			YoldaLens l = lens(v);
			if (l != null) {
				locate(v);
				seen = l.version;
			}
			p.setAlpha(alpha);
			if (fade) {
				if (l != null) drawFade(c, l, b);
				return;
			}
			if ((l != null) && !fill && l.frosted && !nested(v)) {
				p.setColor(0xFF000000);
				p.setAlpha(alpha);
				frost(c, l, b, r);
			}
			if ((l != null) && l.bend && canBend(c) && Agsl.refract(l, this, b, r)) {
				c.drawRect(b, p);
				p.setShader(null);
				return;
			}
			if (!fill) return; // eski Android: küçük camda yalnız dolgu ve kenar
			RectF rf = new RectF(b);
			if (l != null) {
				Matrix m = new Matrix();
				float k = 1 / Math.max(0.01f, scale);
				m.setScale(l.outW / l.soft.getWidth(), l.outH / l.soft.getHeight());
				m.postTranslate(-loc[0], -loc[1]);
				m.postScale(k, k);
				BitmapShader s = new BitmapShader(l.soft, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
				s.setLocalMatrix(m);
				p.setShader(s);
				c.drawRoundRect(rf, r, r, p);
				p.setShader(null);
			}
			p.setColor(YoldaStyle.alpha(tint, ((l == null) ? 0.96f : (l.metal != null) ? 0.64f : 0.52f) * alpha / 255f));
			c.drawRoundRect(rf, r, r, p);
			p.setColor(0xFF000000);
		}

		private void drawFade(Canvas c, YoldaLens l, Rect b) {
			Matrix m = new Matrix();
			m.setScale(l.outW / l.w, l.outH / l.h);
			m.postTranslate(-loc[0], -loc[1]);
			float k = 1 / Math.max(0.01f, scale);
			m.postScale(k, k);
			BitmapShader s = new BitmapShader(l.img, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
			s.setLocalMatrix(m);
			android.graphics.LinearGradient g = new android.graphics.LinearGradient(0, b.top, 0, b.bottom,
					new int[]{0x00FFFFFF, 0xCCFFFFFF, 0xFFFFFFFF}, new float[]{0f, 0.45f, 0.8f}, Shader.TileMode.CLAMP);
			p.setShader(new android.graphics.ComposeShader(s, g, android.graphics.PorterDuff.Mode.DST_IN));
			c.drawRect(b, p);
			p.setShader(null);
		}

		@Override
		public void setAlpha(int a) {
			if (alpha == a) return;
			alpha = a;
			invalidateSelf();
		}

		@Override
		public int getAlpha() {
			return alpha;
		}

		@Override
		public void setColorFilter(@Nullable ColorFilter cf) {
		}

		@Override
		public int getOpacity() {
			return PixelFormat.TRANSLUCENT;
		}
	}

	/**
	 * Alttaki arama kutusunun arkası: zeminin kendisi, yukarı doğru saydamlaşır. İçerik kutunun altında kaybolur ama
	 * düz renkli bir blok görünmez (Klasik'te koyu zeminde sezilmiyordu, ışık kıvrımlarında kutu gibi duruyordu).
	 */
	static Drawable fade(float density) {
		Pane p = new Pane(new GradientDrawable(), density, true, 0);
		p.fade = true;
		return p;
	}

	/** Kalın cam kenarı: ışığın geldiği yöne bakan kenar parlar, karşısı hafif döner. */
	static final class Edge extends Drawable {
		private final GradientDrawable shape;
		private final float d;
		private final YoldaGlass.Rim plain;
		private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

		private final int color;

		Edge(GradientDrawable shape, float density, int color) {
			this.shape = shape;
			this.color = color;
			d = density;
			plain = new YoldaGlass.Rim(shape, density, 1.2f, 2f, color);
		}

		@Override
		protected void onBoundsChange(@NonNull Rect b) {
			plain.setBounds(b);
		}

		@Override
		public void draw(@NonNull Canvas c) {
			Rect b = getBounds();
			if (b.isEmpty() || rounded(shape)) return;
			if (canBend(c) && Agsl.edge(p, b, radius(shape, b), d, color)) {
				p.setAlpha(plain.getAlpha());
				c.drawRect(b, p);
				p.setShader(null);
			} else {
				plain.draw(c);
			}
		}

		@Override
		public void setAlpha(int a) {
			plain.setAlpha(a);
			invalidateSelf();
		}

		@Override
		public int getAlpha() {
			return plain.getAlpha();
		}

		@Override
		public void setColorFilter(@Nullable ColorFilter cf) {
		}

		@Override
		public int getOpacity() {
			return PixelFormat.TRANSLUCENT;
		}
	}

	/** Köşeleri ayrı yuvarlatılmış yüzey (alttan açılan panel) düz çizilir. */
	static boolean rounded(GradientDrawable g) {
		try {
			return g.getCornerRadii() != null;
		} catch (Throwable ignore) { // eski Android: köşe dizisi yokken hata veriyor
			return false;
		}
	}

	static float radius(GradientDrawable g, Rect b) {
		float half = Math.min(b.width(), b.height()) / 2f;
		return (g.getShape() == GradientDrawable.OVAL) ? half : Math.min(half, g.getCornerRadius());
	}

	private static boolean failed;

	/** Bu telefon ışığı bükebilir mi (Temalar ekranındaki not için de). */
	public static boolean supported() {
		return (Build.VERSION.SDK_INT >= 33) && !failed;
	}

	private static boolean canBend(Canvas c) {
		return supported() && c.isHardwareAccelerated();
	}

	/**
	 * Ekran kartında çalışan hesap. İki program bir kez derlenir ve bütün camlar paylaşır (değerler çizim anında
	 * kopyalanır); cam başına derlemek ekran kurulurken takılma yapardı.
	 */
	@RequiresApi(33)
	private static final class Agsl {
		private static final String SHAPE = """
				uniform float2 off;
				uniform float2 size;
				uniform float r;
				uniform float z;
				float2 normalAt(float2 fc) {
				  float2 a = fc - off - size * 0.5;
				  float2 b = abs(a) - (size * 0.5 - r);
				  float2 n = float2(0.0, 1.0);
				  if (b.x > 0.0 && b.y > 0.0) { n = b / max(length(b), 0.001); }
				  else if (b.x > b.y) { n = float2(1.0, 0.0); }
				  return n * float2(a.x < 0.0 ? -1.0 : 1.0, a.y < 0.0 ? -1.0 : 1.0);
				}
				float distAt(float2 fc) {
				  float2 b = abs(fc - off - size * 0.5) - (size * 0.5 - r);
				  return length(max(b, float2(0.0))) + min(max(b.x, b.y), 0.0) - r;
				}
				float lightAt(float2 n) {
				  float l = -(n.x * 0.55 + n.y * 0.835);
				  return pow(max(l, 0.0), 1.6) + 0.62 * pow(max(-l, 0.0), 2.4) + 0.10;
				}
				""";
		private static final String REFRACT = """
				uniform shader img;
				uniform shader soft;
				uniform float2 org;
				uniform float2 toImg;
				uniform float2 toSoft;
				uniform float sc;
				uniform float p;
				uniform float fill;
				uniform float4 tint;
				""" + SHAPE + """
				half4 main(float2 fc) {
				  float sd = distAt(fc);
				  float2 n = normalAt(fc);
				  float al = clamp(0.5 - sd, 0.0, 1.0);
				  float v = clamp(1.0 + sd / z, 0.0, 1.0);
				  float cover = al * mix(mix(0.50, 1.0, smoothstep(0.0, 0.9, v)), 1.0, fill);
				  if (cover <= 0.0) { return half4(0.0); }
				  float bend = p * (1.0 - sqrt(max(0.0, 1.0 - v * v)));
				  float2 q = fc - off;
				  float3 col = float3(
				    img.eval((org + (q - n * bend * 0.92) * sc) * toImg).r,
				    img.eval((org + (q - n * bend) * sc) * toImg).g,
				    img.eval((org + (q - n * bend * 1.08) * sc) * toImg).b);
				  if (fill > 0.5) {
				    float3 s = float3(soft.eval((org + (q - n * bend) * sc) * toSoft).rgb);
				    col = mix(col, s, 0.55 * (1.0 - 0.75 * v));
				    float lum = dot(col, float3(0.30, 0.59, 0.11));
				    col /= 1.0 + max(0.0, lum - 0.26) * 2.4;
				    col = mix(col, tint.rgb, tint.a * (1.0 - 0.35 * v));
				  }
				  col *= 1.0 - 0.16 * v * (1.0 - min(1.0, lightAt(n)));
				  return half4(half3(col * cover), half(cover));
				}
				""";
		private static final String EDGE = "uniform float d;\nuniform float3 rim;\n" + SHAPE + """
				half4 main(float2 fc) {
				  float sd = distAt(fc);
				  float al = clamp(0.5 - sd, 0.0, 1.0);
				  float v = clamp(1.0 + sd / z, 0.0, 1.0);
				  float t = (-sd / d - 1.1) / 0.95;
				  float sp = lightAt(normalAt(fc));
				  float a = exp(-t * t) * sp * 0.95 + v * v * v * sp * 0.26
				    + 0.05 * (1.0 - smoothstep(0.0, size.y * 0.5, fc.y - off.y));
				  a = clamp(a, 0.0, 1.0) * al;
				  return half4(half3(rim * a), half(a));
				}
				""";
		private static RuntimeShader refract, edge;
		private static WeakReference<YoldaLens> last = new WeakReference<>(null);
		private static int lastVersion;

		private static float set(RuntimeShader s, Rect b, float r, float depth) {
			float z = Math.max(1f, Math.min(depth, r));
			s.setFloatUniform("off", (float) b.left, (float) b.top);
			s.setFloatUniform("size", (float) b.width(), (float) b.height());
			s.setFloatUniform("r", r);
			s.setFloatUniform("z", z);
			return z;
		}

		static boolean refract(YoldaLens l, Pane q, Rect b, float r) {
			try {
				if (refract == null) refract = new RuntimeShader(REFRACT);
				RuntimeShader s = refract;
				if ((last.get() != l) || (lastVersion != l.version)) {
					s.setInputShader("img", l.imgShader);
					s.setInputShader("soft", l.softShader);
					last = new WeakReference<>(l);
					lastVersion = l.version;
				}
				float depth = (q.fill ? 34 : 19) * q.d, z = set(s, b, r, depth);
				s.setFloatUniform("org", q.loc[0] + b.left * q.scale, q.loc[1] + b.top * q.scale);
				s.setFloatUniform("toImg", l.w / l.outW, l.h / l.outH);
				s.setFloatUniform("toSoft", l.soft.getWidth() / l.outW, l.soft.getHeight() / l.outH);
				s.setFloatUniform("sc", q.scale);
				s.setFloatUniform("p", (q.fill ? 78 : 44) * q.d * z / depth);
				s.setFloatUniform("fill", q.fill ? 1f : 0f);
				s.setFloatUniform("tint", Color.red(q.tint) / 255f, Color.green(q.tint) / 255f, Color.blue(q.tint) / 255f, 0.38f);
				q.p.setShader(s);
				return true;
			} catch (Throwable ex) {
				return fail(ex);
			}
		}

		static boolean edge(Paint p, Rect b, float r, float d, int rim) {
			try {
				if (edge == null) edge = new RuntimeShader(EDGE);
				set(edge, b, r, 19 * d);
				edge.setFloatUniform("d", d);
				edge.setFloatUniform("rim", Color.red(rim) / 255f, Color.green(rim) / 255f, Color.blue(rim) / 255f);
				p.setShader(edge);
				return true;
			} catch (Throwable ex) {
				return fail(ex);
			}
		}

		/** Ekran kartı programı derleyemedi: bir kez yazılır, sade cama geçilir (ekran bozulmaz). */
		private static boolean fail(Throwable ex) {
			failed = true;
			YoldaLog.add("Mercekli cam bu telefonda çizilemedi, sade cam kullanılıyor: " + ex);
			return false;
		}
	}
}
