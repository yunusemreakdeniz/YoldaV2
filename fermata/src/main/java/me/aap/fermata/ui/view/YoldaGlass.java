package me.aap.fermata.ui.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import me.aap.fermata.ui.fragment.YoldaKokpitPalette;

/**
 * Cam görünümü: Klasik (koyu, sade kartlar) ya da Liquid (renkler camdan süzülür, kenarlar ışık alır). Temadan ayrı
 * bir seçimdir, renkleri seçili temadan alır (tasarım onayı 24 Ara, A · Dengeli cam).
 * <p>
 * Klasik seçiliyken buradaki bütün yöntemler verileni aynen döndürür: çizim değişmez, ek bellek yok. Liquid'de
 * bulanıklık hesaplanmaz: arkadaki zemin zaten yumuşak ışıklardan oluşuyor, yarı saydam yüzey aynı görüntüyü veriyor.
 * Böylece ne bitmap tutulur ne de her karede bulanıklaştırma yapılır (araçta akıcı kalsın).
 */
public final class YoldaGlass {
	public static final String PREF = "glass_style";
	public static final String CLASSIC = "classic", LIQUID = "liquid", LENS = "lens", METAL = "metal";
	/** Liquid'de deste kartının köşesi (dp); Klasik'te 26. */
	public static final int CARD_RADIUS = 40;
	/** Beyaz yazının okunması için en düşük kontrast (WCAG AA 4,5). */
	static final double MIN_CONTRAST = 4.6;

	private YoldaGlass() {
	}

	/** Seçili görünüm: {@link #CLASSIC}, {@link #LIQUID}, {@link #LENS} ya da {@link #METAL}. */
	public static String style(Context ctx) {
		String s = YoldaStyle.prefs(ctx).getString(PREF, CLASSIC);
		return (LIQUID.equals(s) || LENS.equals(s) || METAL.equals(s)) ? s : CLASSIC;
	}

	/** Görünümü değiştiren bütün seçimler tek anahtarda: değişince yüzeyler yeniden kurulur. */
	public static String look(Context ctx) {
		String s = style(ctx);
		if (METAL.equals(s)) s += YoldaMetal.toneIndex(ctx) + YoldaMetal.kind(ctx) + '/' + YoldaMetal.waves(ctx);
		else if (YoldaWorld.backed(ctx)) s += YoldaMetal.waves(ctx);
		return s + '/' + YoldaMetal.gauge(ctx) + '/' + (liquid(ctx) ? YoldaWorld.kind(ctx) : YoldaWorld.PLAIN)
				+ (YoldaWorld.on(ctx) ? YoldaWorld.veil(ctx) : "");
	}

	/** Liquid görünümlerinden biri mi (renkler ve ana düğmeler ortak). */
	public static boolean liquid(Context ctx) {
		return !CLASSIC.equals(style(ctx));
	}

	/** Zemini tek görüntü olan ve camları ondan örnek alan görünüm ({@link YoldaLens}): Mercekli, Liquid Metal ve arkasında canlı sahne varken Liquid. */
	public static boolean lens(Context ctx) {
		String s = style(ctx);
		return LENS.equals(s) || (METAL.equals(s) && !YoldaMetal.FLAT.equals(YoldaMetal.kind(ctx))) || (LIQUID.equals(s) && YoldaWorld.backed(ctx));
	}

	/** Kenarda ışık bükülsün mü. */
	static boolean bend(Context ctx) {
		String s = style(ctx);
		return LENS.equals(s) || (METAL.equals(s) && YoldaMetal.LENS.equals(YoldaMetal.kind(ctx)));
	}

	/** Kenar ışığının rengi: beyaz; Liquid Metal'de metalin parlak tonu. */
	static int rim(Context ctx) {
		return YoldaMetal.on(ctx) ? YoldaKokpitPalette.blend(YoldaMetal.tone(ctx).hi(), 0xFFFFFFFF, 0.2f) : 0xFFFFFFFF;
	}

	/** Yüzeyin kenarı: bükülen camda kalın, ötekilerde ince. */
	private static Drawable edge(Context ctx, GradientDrawable g) {
		return bend(ctx) ? new YoldaLens.Edge(g, density(ctx), rim(ctx)) : new Rim(g, density(ctx), 1f, 1.3f, rim(ctx));
	}

	public static void setStyle(Context ctx, String style) {
		YoldaStyle.prefs(ctx).edit().putString(PREF, style).apply();
	}

	public static void setLiquid(Context ctx, boolean on) {
		YoldaStyle.prefs(ctx).edit().putString(PREF, on ? LIQUID : CLASSIC).apply();
	}

	/** Elle çizilen yüzeye Liquid'de ışıklı kenar ekler; yüzeyin rengi sonradan değişse de çalışır. */
	public static Drawable wrap(Context ctx, GradientDrawable g) {
		if (!liquid(ctx)) return g;
		int main = primary(ctx, 0);
		if ((main != 0) && (g.getColor() != null) && (g.getColor().getDefaultColor() == main)) return accent(ctx, g, main);
		if (lens(ctx) || (YoldaMetal.flat(ctx) && YoldaWorld.backed(ctx))) { // düz metalin saydam düğmeleri de yolun üstünde okunsun
			float d = density(ctx);
			android.content.res.ColorStateList c = g.getColor();
			boolean solid = (c != null) && (Color.alpha(c.getDefaultColor()) > 0xC0); // dolu düğme: arkası görünmez
			return solid ? new Layers(g, solidEdge(ctx, g)) : new Layers(new YoldaLens.Pane(g, d, false, 0), g, edge(ctx, g));
		}
		return new Layers(g, edge(ctx, g));
	}

	/** Elle çizilen yüzeyi görünüme koyar: Klasik'te olduğu gibi, Liquid'de ışıklı kenarla. */
	public static void paint(View v, GradientDrawable g) {
		show(v, wrap(v.getContext(), g));
	}

	/** Ana düğme: Liquid'de {@code color} (kartın kendi rengi) açıktan koyuya, altına kendi ışığını düşürür. */
	public static void paintMain(View v, GradientDrawable g, int color) {
		show(v, liquid(v.getContext()) ? accent(v.getContext(), g, readable(color)) : g);
	}

	/**
	 * Dolu düğmenin kenarı: arkası görünmediği için ekran kartı programı yerine aynı kalınlıkta sade kenar. Yuvarlak
	 * dolu düğmede (Notlar'daki mikrofon) program, Android 14 emülatörünü kapatıyordu.
	 */
	private static Drawable solidEdge(Context ctx, GradientDrawable g) {
		return bend(ctx) ? new Rim(g, density(ctx), 1.2f, 2f, rim(ctx)) : edge(ctx, g);
	}

	private static Drawable accent(Context ctx, GradientDrawable g, int c) {
		if (YoldaMetal.on(ctx)) { // metal düğme: ışık sol üstten, gövde tonun kendisi
			YoldaMetal.Tone t = YoldaMetal.tone(ctx);
			g.setOrientation(GradientDrawable.Orientation.TL_BR);
			int[] c3 = {t.hi(), t.m(), YoldaKokpitPalette.blend(t.m(), t.lo(), 0.5f)};
			g.setColors(c3);
			return button(ctx, g, t.lo(), c3, true);
		}
		g.setOrientation(GradientDrawable.Orientation.TOP_BOTTOM);
		int[] c3 = {YoldaKokpitPalette.blend(c, 0xFFFFFFFF, 0.12f), c, YoldaKokpitPalette.blend(c, 0xFF000000, 0.16f)};
		g.setColors(c3);
		return button(ctx, g, c, c3, false);
	}

	/**
	 * Ana düğmenin katmanları. Mercekli camda renk geçişi ve alt ışık ekran kartına hesaplatılmaz, bir kez çizilmiş
	 * minik resimden gelir: ikisi mercek programıyla birlikte Android 13, 14 ve 15 emülatörünü kapatıyordu (26 Ara).
	 */
	private static Drawable button(Context ctx, GradientDrawable g, int light, int[] c3, boolean diagonal) {
		boolean bake = bend(ctx) && YoldaLens.supported();
		return new Layers(new Light(g, light, bake), bake ? new Baked(g, c3, diagonal) : g, solidEdge(ctx, g));
	}

	static void show(View v, Drawable b) {
		v.setBackground(b);
		if (!(b instanceof Layers l) || !(l.getDrawable(0) instanceof Light)) return;
		openParents(v);
		v.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
			@Override
			public void onViewAttachedToWindow(@NonNull View x) {
				openParents(x);
			}

			@Override
			public void onViewDetachedFromWindow(@NonNull View x) {
			}
		});
	}

	/** Düğmenin ışığı kendi satırında düz bir çizgiyle kesilmesin (kart ve kaydırılan alan yine keser). */
	private static void openParents(View v) {
		android.view.ViewParent p = v.getParent();
		for (int i = 0; (i < 3) && (p instanceof android.view.ViewGroup g); i++, p = g.getParent()) {
			if (g.getClipToOutline() || (g instanceof android.widget.ScrollView) || (g instanceof android.widget.HorizontalScrollView)
					|| (g instanceof androidx.recyclerview.widget.RecyclerView)) return;
			// kaydırılan alanla kardeş (altta sabit düğme): kesme kalkarsa kayan satırlar düğmenin arkasından görünür
			for (int j = 0; j < g.getChildCount(); j++)
				if ((g.getChildAt(j) instanceof android.widget.ScrollView) || (g.getChildAt(j) instanceof androidx.recyclerview.widget.RecyclerView)) return;
			g.setClipChildren(false);
			g.setClipToPadding(false);
		}
	}

	/** Kartın altındaki yumuşak gölge ve kartın renginden sızan ışık (deste listesi kartlardan önce çizer). */
	public static void under(Canvas c, RectF b, int color, float strength, float d) {
		if (strength <= 0.02f) return;
		float cx = b.centerX(), rx = b.width() * 0.46f, ry = 44 * d;
		Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
		p.setShader(new android.graphics.RadialGradient(0, 0, 1f, new int[]{YoldaStyle.alpha(color, 0.55f * strength),
				YoldaStyle.alpha(color, 0.20f * strength), YoldaStyle.alpha(color, 0f)}, new float[]{0f, .55f, 1f}, Shader.TileMode.CLAMP));
		c.save();
		c.translate(cx, b.bottom - 8 * d);
		c.scale(rx, ry);
		c.drawCircle(0, 0, 1f, p);
		c.restore();
		float r = CARD_RADIUS * d;
		Paint s = new Paint(Paint.ANTI_ALIAS_FLAG);
		s.setStyle(Paint.Style.STROKE);
		for (int i = 1; i <= 6; i++) { // bulanıklık hesaplamadan, dışa doğru solan halkalar
			s.setStrokeWidth(2.2f * d);
			s.setColor(Color.argb(Math.round(46 * strength * (7 - i) / 6f), 0, 0, 0));
			float o = i * 2f * d;
			c.drawRoundRect(b.left - o, b.top - o * .4f, b.right + o, b.bottom + o * 1.5f, r + o, r + o, s);
		}
	}

	/** Yalnız kenar ışığı (içi boş): kapak ve gökyüzü zeminli kartlar camların yanında aynı aileden dursun. */
	static Drawable rimOnly(Context ctx, float radiusPx) {
		GradientDrawable g = new GradientDrawable();
		g.setCornerRadius(radiusPx);
		if (!liquid(ctx)) {
			g.setStroke(Math.max(1, Math.round(density(ctx))), 0x2EFFFFFF);
			return g;
		}
		return edge(ctx, g);
	}

	/** {@link #paint}, küçük simge kutuları için (hafif kenar). */
	public static void paintSoft(View v, GradientDrawable g) {
		v.setBackground(wrapSoft(v.getContext(), g));
	}

	/** {@link #wrap(Context, GradientDrawable)}, Liquid'de köşe yarıçapı da değişir (999: hap). */
	public static Drawable wrap(Context ctx, GradientDrawable g, int liquidRadiusDp) {
		if (!liquid(ctx)) return g;
		g.setCornerRadius(liquidRadiusDp * density(ctx));
		return wrap(ctx, g);
	}

	/** Küçük simge kutusu: kenar ışığı daha hafif (kart içinde kalabalık durmasın). */
	public static Drawable wrapSoft(Context ctx, GradientDrawable g) {
		return liquid(ctx) ? new Layers(g, new Rim(g, density(ctx), 0.6f, 1.3f, rim(ctx))) : g;
	}

	/** Liquid ise {@code l}, Klasik ise {@code c}. */
	public static int pick(Context ctx, int c, int l) {
		return liquid(ctx) ? l : c;
	}

	// ---- ana düğme ----

	/** Ana düğmenin dolgusu: Klasik'te verilen açık renk, Liquid'de temanın canlı rengi (soluk temada yine açık). */
	public static int primary(Context ctx, int classic) {
		if (YoldaMetal.on(ctx)) return YoldaMetal.tone(ctx).m();
		return liquid(ctx) ? primaryOf(YoldaStyle.current(ctx).blobs, classic) : classic;
	}

	/** Ana düğmenin yazı / simge rengi. */
	public static int primaryInk(Context ctx, int classic) {
		if (!liquid(ctx)) return classic;
		if (YoldaMetal.on(ctx)) return YoldaMetal.tone(ctx).ink();
		return (primaryOf(YoldaStyle.current(ctx).blobs, 0) == 0) ? classic : 0xFFFFFFFF;
	}

	/** Işıkların en canlısı, üstünde beyaz yazı okunacak kadar koyultulmuş; hepsi soluksa {@code fallback}. */
	static int primaryOf(int[] blobs, int fallback) {
		int best = 0;
		float top = 0.45f;
		for (int i = 0; i < Math.min(3, blobs.length); i++) {
			int r = (blobs[i] >> 16) & 0xFF, g = (blobs[i] >> 8) & 0xFF, b = blobs[i] & 0xFF;
			int max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b));
			float vivid = (max == 0) ? 0 : ((max - min) / (float) max * Math.min(1f, max / 255f * 1.6f)); // doygun ve koyu değil
			if (vivid > top) {
				top = vivid;
				best = blobs[i] | 0xFF000000;
			}
		}
		return (best == 0) ? fallback : readable(best);
	}

	/** Rengi, üstünde beyaz yazı okunana kadar koyultur (ton korunur). */
	static int readable(int color) {
		int c = color | 0xFF000000;
		for (int i = 0; (i < 40) && (YoldaKokpitPalette.contrast(0xFFFFFFFF, c) < MIN_CONTRAST); i++) {
			c = YoldaKokpitPalette.blend(c, 0xFF000000, 0.05f);
		}
		return c;
	}

	// ---- yüzeyler ----

	/** Zemindeki ışık: parlak temalarda (Buz mavisi) üstündeki beyaz yazı kaybolmasın. */
	static int light(int color) {
		int c = color | 0xFF000000;
		for (int i = 0; (i < 40) && (YoldaKokpitPalette.contrast(0xFFFFFFFF, c) < 5); i++) {
			c = YoldaKokpitPalette.blend(c, 0xFF000000, 0.05f);
		}
		return c;
	}

	/** Yarı saydam cam: temanın koyu tonu + sol üstten sağ alta beyaz dolgu + kenar ışığı. */
	static Drawable surface(Context ctx, YoldaStyle.Theme t, float radiusDp, int c1, int c2, int c3) {
		float d = density(ctx);
		boolean lens = lens(ctx);
		GradientDrawable tint = new GradientDrawable();
		tint.setColor(YoldaStyle.alpha(t.base, YoldaMetal.flat(ctx) ? 0.94f : lens ? ((radiusDp >= 100) ? 0.16f : 0.30f) : (radiusDp >= 100) ? 0.26f : 0.40f));
		tint.setCornerRadius(radiusDp * d);
		GradientDrawable fill = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{c1, c2, c3});
		fill.setCornerRadius(radiusDp * d);
		if (lens) return new Layers(new YoldaLens.Pane(fill, d, false, 0), tint, fill, edge(ctx, fill));
		return new Layers(tint, fill, edge(ctx, fill));
	}

	/**
	 * Deste kartı: kartın renginde camdan süzülen ışık. Yığında kartlar üst üste durduğu için neredeyse opak (arkadaki
	 * kartın yazısı görünmesin); koyuluk, soluk yazı da okunacak kadar.
	 */
	public static Drawable card(Context ctx, int base, int c1, int c2, boolean calm) {
		float d = density(ctx), r = CARD_RADIUS * d;
		if (lens(ctx) && !LIQUID.equals(style(ctx))) { // kartın içinden (bulanık) zemin geçer, kenarında bükülür
			GradientDrawable s = new GradientDrawable();
			s.setCornerRadius(r);
			int tint = deep(YoldaKokpitPalette.blend(base | 0xFF000000, c1 | 0xFF000000, calm ? 0.06f : 0.14f));
			if (YoldaMetal.on(ctx)) { // camın üstünde sol üstten süzülen metal parıltısı
				YoldaMetal.Tone m = YoldaMetal.tone(ctx);
				s.setOrientation(GradientDrawable.Orientation.TL_BR);
				s.setColors(new int[]{YoldaStyle.alpha(m.hi(), 0.13f), YoldaStyle.alpha(m.m(), 0.02f), YoldaStyle.alpha(m.lo(), 0.10f)});
			}
			return new Layers(new YoldaLens.Pane(s, d, true, tint), s, edge(ctx, s));
		}
		GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, cardColors(base, c1, c2, calm));
		g.setCornerRadius(r);
		return new Layers(g, edge(ctx, g));
	}

	static int[] cardColors(int base, int c1, int c2, boolean calm) {
		int b = base | 0xFF000000;
		float k = calm ? 0.45f : 1f;
		int a1 = deep(YoldaKokpitPalette.blend(b, c1 | 0xFF000000, 0.52f * k));
		int a2 = deep(YoldaKokpitPalette.blend(b, c1 | 0xFF000000, 0.16f * k));
		int a3 = deep(YoldaKokpitPalette.blend(b, c2 | 0xFF000000, 0.40f * k));
		return new int[]{YoldaStyle.alpha(a1, 0.95f), YoldaStyle.alpha(a2, 0.95f), YoldaStyle.alpha(a3, 0.95f)};
	}

	/** %70 beyaz yazının da okunacağı koyuluk. */
	static int deep(int c) {
		for (int i = 0; (i < 40) && (YoldaKokpitPalette.contrast(0xFFFFFFFF, c) < 8.4); i++) {
			c = YoldaKokpitPalette.blend(c, 0xFF000000, 0.05f);
		}
		return c;
	}

	/** Temalar ekranındaki önizleme parçası (seçili görünümden bağımsız çizilir). */
	static Drawable sample(Context ctx, YoldaStyle.Theme t, int radiusDp, boolean main, boolean liquid) {
		float d = density(ctx);
		GradientDrawable g = new GradientDrawable();
		g.setCornerRadius(radiusDp * d);
		if (main) g.setColor(liquid ? primaryOf(t.blobs, 0xFFF6F1F4) : 0xFFF6F1F4);
		else g.setColor(liquid ? YoldaStyle.alpha(t.base, 0.40f) : 0xE6181A20);
		if (liquid) return new Layers(g, new Rim(g, d, 1f));
		if (!main) g.setStroke(Math.max(1, Math.round(d)), 0x2EFFFFFF);
		return g;
	}

	private static float density(Context ctx) {
		return ctx.getResources().getDisplayMetrics().density;
	}

	/** Tuvale elle çizilen yüzey için kenar ışığı (bekleme saati). */
	static final class Edge {
		private final GradientDrawable shape = new GradientDrawable();
		private final Rim rim;

		Edge(Context ctx) {
			rim = new Rim(shape, density(ctx), 1f, 1.3f, rim(ctx));
		}

		void draw(Canvas c, RectF b, float radius, float strength) {
			shape.setCornerRadius(radius);
			rim.setBounds(Math.round(b.left), Math.round(b.top), Math.round(b.right), Math.round(b.bottom));
			rim.setAlpha(Math.round(255 * Math.min(1f, strength)));
			rim.draw(c);
		}
	}

	/** Ana düğmenin altına düşen kendi ışığı: düğmenin sınırının dışına taşar, yumuşak söner. */
	private static final class Light extends Drawable {
		private final GradientDrawable shape;
		private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
		private final int color;
		/** Mercekli camda: ışığın bir kez çizilmiş küçük resmi (yoksa null). */
		@Nullable
		private final android.graphics.Bitmap baked;
		private final RectF to = new RectF();

		Light(GradientDrawable shape, int c, boolean bake) {
			this.shape = shape;
			color = YoldaKokpitPalette.blend(c, 0xFFFFFFFF, 0.10f);
			baked = bake ? android.graphics.Bitmap.createBitmap(48, 48, android.graphics.Bitmap.Config.ARGB_8888) : null;
			p.setShader(new android.graphics.RadialGradient(0, 0, 1f, new int[]{YoldaStyle.alpha(color, 0.75f), YoldaStyle.alpha(color, 0.42f),
					YoldaStyle.alpha(color, 0.12f), YoldaStyle.alpha(color, 0f)}, new float[]{0f, .5f, .8f, 1f}, Shader.TileMode.CLAMP));
			if (baked == null) return;
			Canvas cv = new Canvas(baked);
			cv.translate(24, 24);
			cv.scale(23, 23); // kenarda bir piksel boş kalır: büyütülünce kesik görünmez
			cv.drawCircle(0, 0, 1f, p);
			p.setShader(null);
			p.setFilterBitmap(true);
		}

		@Override
		public void draw(@NonNull Canvas c) {
			Rect b = getBounds();
			if (b.isEmpty()) return;
			float h = Math.min(b.width(), b.height());
			float rx = b.width() / 2f * ((shape.getShape() == GradientDrawable.OVAL) ? 0.95f : 0.90f), ry = h * 0.46f;
			if (baked != null) {
				float x = b.exactCenterX(), y = b.bottom - h * 0.12f, k = 24f / 23f;
				to.set(x - rx * k, y - ry * k, x + rx * k, y + ry * k);
				c.drawBitmap(baked, null, to, p);
				return;
			}
			c.save();
			c.translate(b.exactCenterX(), b.bottom - h * 0.12f);
			c.scale(rx, ry);
			c.drawCircle(0, 0, 1f, p);
			c.restore();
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
	}

	/** Renk geçişli düğme yüzü, küçük bir resimden gerilir (bk. {@link #button}). */
	private static final class Baked extends Drawable {
		private static final int N = 32;
		final GradientDrawable shape;
		private final android.graphics.BitmapShader s;
		private final android.graphics.Matrix m = new android.graphics.Matrix();
		private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
		private final RectF r = new RectF();

		Baked(GradientDrawable shape, int[] colors, boolean diagonal) {
			this.shape = shape;
			android.graphics.Bitmap b = android.graphics.Bitmap.createBitmap(N, N, android.graphics.Bitmap.Config.ARGB_8888);
			Paint q = new Paint(Paint.DITHER_FLAG);
			q.setShader(new LinearGradient(0, 0, diagonal ? N : 0, N, colors, null, Shader.TileMode.CLAMP));
			new Canvas(b).drawRect(0, 0, N, N, q);
			s = new android.graphics.BitmapShader(b, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
			p.setShader(s);
		}

		@Override
		protected void onBoundsChange(@NonNull Rect b) {
			shape.setBounds(b); // gölge ve kırpma biçimi buradan okunur
			m.setScale(b.width() / (float) N, b.height() / (float) N);
			m.postTranslate(b.left, b.top);
			s.setLocalMatrix(m);
			p.setShader(s);
		}

		@Override
		public void draw(@NonNull Canvas c) {
			Rect b = getBounds();
			if (b.isEmpty()) return;
			r.set(b);
			float rad = YoldaLens.radius(shape, b);
			c.drawRoundRect(r, rad, rad, p);
		}

		@Override
		public void setAlpha(int a) {
			p.setAlpha(a);
			invalidateSelf();
		}

		@Override
		public void setColorFilter(@Nullable ColorFilter cf) {
		}

		@Override
		public int getOpacity() {
			return PixelFormat.TRANSLUCENT;
		}
	}

	/** Gölge ve kırpma ilk düz yüzeyin biçimini kullanır. */
	private static final class Layers extends LayerDrawable {
		Layers(Drawable... l) {
			super(l);
		}

		@Override
		public void getOutline(@NonNull Outline o) {
			for (int i = 0; i < getNumberOfLayers(); i++) {
				Drawable d = getDrawable(i);
				if (d instanceof Baked b) d = b.shape;
				if (!(d instanceof GradientDrawable)) continue;
				d.getOutline(o);
				return;
			}
		}
	}

	/**
	 * Camın kenarı: ışık sol üstten vurur (parlak), ortada söner, sağ altta hafifçe geri döner; içte ince ikinci çizgi
	 * camın kalınlığını verir, üst yarıda yumuşak yansıma. Biçimi sardığı yüzeyden her çizimde okunur.
	 */
	static final class Rim extends Drawable {
		private final GradientDrawable shape;
		private final float d, k;
		private final Paint edge = new Paint(Paint.ANTI_ALIAS_FLAG), inner = new Paint(Paint.ANTI_ALIAS_FLAG),
				sheen = new Paint(Paint.ANTI_ALIAS_FLAG);
		private final RectF r = new RectF();
		private final int color;
		private int alpha = 255;

		Rim(GradientDrawable shape, float density, float strength) {
			this(shape, density, strength, 1.3f, 0xFFFFFFFF);
		}

		Rim(GradientDrawable shape, float density, float strength, float widthDp, int color) {
			this.shape = shape;
			this.color = color;
			d = density;
			k = strength;
			edge.setStyle(Paint.Style.STROKE);
			edge.setStrokeWidth(Math.max(1f, widthDp * d));
			inner.setStyle(Paint.Style.STROKE);
			inner.setStrokeWidth(Math.max(1f, d));
		}

		private int white(float a) {
			return (Math.min(255, Math.round(255 * a * k)) << 24) | (color & 0xFFFFFF);
		}

		@Override
		protected void onBoundsChange(@NonNull Rect b) {
			if (b.isEmpty()) return;
			edge.setShader(new LinearGradient(b.left, b.top, b.right, b.bottom,
					new int[]{white(0.72f), white(0.20f), white(0.12f), white(0.46f)},
					new float[]{0f, 0.38f, 0.66f, 1f}, Shader.TileMode.CLAMP));
			inner.setShader(new LinearGradient(0, b.top, 0, b.bottom,
					new int[]{white(0.20f), white(0.03f), white(0.09f)}, null, Shader.TileMode.CLAMP));
			sheen.setShader(new LinearGradient(0, b.top, 0, b.top + b.height() * 0.45f, white(0.13f), white(0f),
					Shader.TileMode.CLAMP));
		}

		private float radius(float w, float h) {
			float half = Math.min(w, h) / 2;
			return (shape.getShape() == GradientDrawable.OVAL) ? half : Math.min(half, shape.getCornerRadius());
		}

		@Override
		public void draw(@NonNull Canvas c) {
			Rect b = getBounds();
			if (b.isEmpty() || (alpha == 0)) return;
			float[] cr = null;
			try {
				cr = shape.getCornerRadii(); // köşeleri ayrı yuvarlatılmış yüzey (alttan açılan panel) düz çizilir
			} catch (Throwable ignore) { // eski Android: köşe dizisi yokken hata veriyor
			}
			if (cr != null) return;
			r.set(b);
			float rad = radius(r.width(), r.height());
			c.drawRoundRect(r, rad, rad, sheen);
			float s = edge.getStrokeWidth() / 2;
			r.inset(s, s);
			c.drawRoundRect(r, Math.max(0, rad - s), Math.max(0, rad - s), edge);
			float in = s + inner.getStrokeWidth() / 2;
			r.inset(in, in);
			if ((r.width() > 0) && (r.height() > 0))
				c.drawRoundRect(r, Math.max(0, rad - s - in), Math.max(0, rad - s - in), inner);
		}

		@Override
		public void setAlpha(int a) {
			if (alpha == a) return;
			alpha = a;
			edge.setAlpha(a);
			inner.setAlpha(a);
			sheen.setAlpha(a);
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
}
