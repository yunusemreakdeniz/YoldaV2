package me.aap.fermata.ui.view;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.util.LruCache;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.PathParser;

import java.util.HashMap;
import java.util.Map;

import me.aap.fermata.ui.fragment.YoldaDeck;
import me.aap.fermata.ui.fragment.YoldaKokpitPalette;

/**
 * Liquid Metal kartlarının çizimleri: her kart türü için kendi nesnesi (radyo, plak, pompa, pusula…), seçili tonun
 * metalinden. Çizim bir kez küçük bir resme basılır ve paylaşılır; dalgalar akarken yeniden hesaplanmaz.
 */
public final class YoldaMetalArt extends Drawable {
	/** Çizim alanı (birim). */
	private static final float W = 124, H = 106;
	/** En çok ~6 MB çizim bellekte; dolunca en eskisi bırakılır. */
	private static final LruCache<String, Bitmap> cache = new LruCache<>(6 << 20) {
		@Override
		protected int sizeOf(@NonNull String k, @NonNull Bitmap b) {
			return b.getByteCount();
		}
	};

	/**
	 * Her satır bir parça. İlk harf malzeme: B koyu gövde, K siyah gövde, G metal, U parlak, F oyuk (en koyu), O gölge
	 * metal, W beyaz iz, R kırmızı; çizgiler M metal, H parlak, I mürekkep, w beyaz iz (yanındaki sayı kalınlık);
	 * T yazı. Yolda kısaltmalar: @x,y,r; daire, #x,y,en,boy,köşe; kutu, *x,y,dış,iç,diş; dişli.
	 */
	private static final Map<String, String[]> ART = new HashMap<>();

	private static void put(String type, String... parts) {
		ART.put(type, parts);
	}

	static {
		put(YoldaDeck.RESUME, "K:@60,50,41;", "H5:M60 9A41 41 0 1 1 21 37", "H4:M60 26V51L77 61", "G:@60,51,5;", "M3:M12 28L20 39L31 31");
		put(YoldaDeck.YOUTUBE, "B:#8,14,104,68,13;", "G:@60,42,18;", "I0:M55 33L69 42L55 51z", "w4:M20 70H100", "M4:M20 70H62", "U:@62,70,5;");
		put(YoldaDeck.YT_CHANNEL, "G:#10,18,100,66,20;", "F:M50 36L76 51L50 66z", "W:M30 18H90A20 20 0 0 1 110 38C90 30 40 30 10 44V38A20 20 0 0 1 30 18z");
		put(YoldaDeck.MUSIC, "K:@56,54,42;", "w1:@56,54,35;@56,54,29;@56,54,23;", "W:M56 19A35 35 0 0 1 81 30L66 44A14 14 0 0 0 56 40zM56 89A35 35 0 0 1 31 78L46 64A14 14 0 0 0 56 68z",
				"G:@56,54,15;", "F:@56,54,3;", "H3.4:M101 12V44L82 68", "M8:M87 61L78 73", "G:@101,12,7;");
		put(YoldaDeck.TV, "M4:M44 94H76M60 80V94", "B:#8,12,104,68,10;", "O:M16 60C32 38 44 56 58 42S84 28 104 34V66A6 6 0 0 1 98 72H22A6 6 0 0 1 16 66z", "U:@34,32,8;", "R:@98,24,4;");
		put(YoldaDeck.TV_CHANNEL, "M4:M44 94H76M60 80V94", "B:#8,12,104,68,10;", "G:@60,46,20;", "I0:M54 36L70 46L54 56z", "R:@98,24,4;");
		put(YoldaDeck.RADIO, "H3:M38 34L92 10", "G:@92,10,4;", "M2.4:M101 3A12 12 0 0 1 101 17M108 -2A21 21 0 0 1 108 22", "B:#10,34,100,58,12;", "K:@37,63,19;",
				"w1.6:@37,63,12;", "G:@37,63,5;", "U:#64,44,38,17,4;", "I1.4:M69 48v5M74 48v3M79 48v5M84 48v3M89 48v5M94 48v3", "r2.4:M82 46V59", "G:@73,77,6.5;@93,77,6.5;");
		String[] tower = {"M4:M60 40L38 94M60 40L82 94M45 76H75M50 60H70", "G:@60,32,9;", "M3:M42 18A24 24 0 0 0 42 46M78 18A24 24 0 0 1 78 46",
				"H2.4:M30 8A40 40 0 0 0 30 56M90 8A40 40 0 0 1 90 56", "G:#28,90,64,6,3;"};
		put(YoldaDeck.RADIO_CHANNEL, tower);
		put(YoldaDeck.RADIO_STREAM, tower);
		put(YoldaDeck.MEDIA, "B:#4,18,112,64,9;", "O:" + holes(24) + holes(70), "G:#12,34,45,31,4;#63,34,45,31,4;", "F:M12 65L27 48L38 58L45 52L57 63V65z", "F:M80 41L94 49.5L80 58z");
		put(YoldaDeck.PODCAST, "G:#42,4,36,60,18;", "I2:M43 26H77M43 36H77M43 46H77", "M4:M30 42V47A30 30 0 0 0 90 47V42M60 77V92M42 92H78", "H2.4:M18 26A30 30 0 0 0 18 56M102 26A30 30 0 0 1 102 56");
		put(YoldaDeck.NAV, "B:#6,8,108,82,14;", "U:@84,30,10;", "O:M8 54Q34 32 58 48T112 40V76A13 13 0 0 1 99 88H21A13 13 0 0 1 8 76z", "F:M50 50C72 56 32 64 36 88H78C74 68 84 62 58 50z", "H2.6:M57 86C55 72 63 66 54 54");
		put(YoldaDeck.FAVS, "B:@60,50,42;", "G:M60 18L69.5 38.5L92 41L75 56L80 78L60 66.5L40 78L45 56L28 41L50.5 38.5z", "W:M60 18L69.5 38.5L92 41L60 52z");
		put(YoldaDeck.WEATHER, "H4:M46 2V10M18 14L24 20M6 42H14M74 14L68 20", "G:@46,40,22;", "B:M36 88A19 19 0 0 1 38 50A27 27 0 0 1 90 48A20 20 0 0 1 92 88z", "w3:M44 76H84");
		put(YoldaDeck.PHARMACY, "B:#18,6,84,86,18;", "G:M50 22H70V39H87V59H70V76H50V59H33V39H50z", "W:M50 22H70V39H87L33 59V39H50z");
		put(YoldaDeck.FUEL, "B:#22,8,52,84,9;", "U:#30,18,36,20,4;", "I2:M36 32L42 25M48 32V24", "G:M48 46C57 57 60 62 60 68A12 12 0 0 1 36 68C36 62 39 57 48 46z", "M3.6:M74 42H80A8 8 0 0 1 88 50V72A8 8 0 0 0 104 72V38L90 24", "G:#14,88,68,6,3;");
		put(YoldaDeck.CHARGER, "B:#22,8,50,84,11;", "G:M52 18L33 54H46L41 82L62 44H49z", "M3.6:M72 46H78A8 8 0 0 1 86 54V72A8 8 0 0 0 102 72V52", "G:#93,34,18,18,5;", "H3.4:M98 34V25M106 34V25", "G:#14,88,66,6,3;");
		put(YoldaDeck.EQ, "B:#8,12,104,76,13;", "w4:M28 24V76M49 24V76M70 24V76M91 24V76", "M4:M28 58V76M49 38V76M70 52V76M91 34V76", "G:#19,50,18,12,5;#40,30,18,12,5;#61,45,18,12,5;#82,27,18,12,5;");
		put(YoldaDeck.FX, "B:@78,60,32;", "Th78,72,34:$", "G:@44,40,34;", "I1.6:@44,40,28;", "Ti44,54,38:₺");
		put(YoldaDeck.PRAYER, "G:M30 60C30 40 52 34 60 18C68 34 90 40 90 60z", "B:#24,60,72,32,4;", "G:#8,28,9,64,3;#103,28,9,64,3;", "H3:M12.5 26V10M107.5 26V10", "F:M50 92V78A10 10 0 0 1 70 78V92z",
				"U:M64 0A8 8 0 1 0 68 13A9 9 0 0 1 64 0z", "w2.4:M34 72V84M86 72V84");
		put(YoldaDeck.NEWS, "B:M92 30H102A7 7 0 0 1 109 37V80A10 10 0 0 1 89 80z", "B:#8,10,84,80,9;", "G:#17,20,34,26,4;", "M3.4:M60 24H83M60 34H83M60 44H76", "w3.4:M17 58H83M17 68H83M17 78H58");
		put(YoldaDeck.STATUS, "B:#32,4,56,92,13;", "w3:M52 13H68", "M5:M44 44V38M54 44V34M64 44V30M74 44V25", "F:#42,54,34,20,5;", "G:#44,56,24,16,4;", "M4:M79 60V68", "w3:M50 87H70");
		put(YoldaDeck.NOTES, "G:M22 8H72L94 30V92H22z", "U:M72 8V30H94z", "I3:M34 42H78M34 55H72M34 68H58", "B:M66 84L98 50L108 60L76 93L64 96z", "H2:M92 57L101 66");
		put(YoldaDeck.QUICKMSG, "G:M26 10H92A13 13 0 0 1 105 23V55A13 13 0 0 1 92 68H54L34 88V68H26A13 13 0 0 1 13 55V23A13 13 0 0 1 26 10z", "F:@38,39,5.5;@59,39,5.5;@80,39,5.5;", "W:M26 10H92A13 13 0 0 1 105 23C80 20 40 22 13 34V23A13 13 0 0 1 26 10z");
		put(YoldaDeck.CALENDAR, "B:#12,14,96,78,12;", "G:M24 14H96A12 12 0 0 1 108 26V38H12V26A12 12 0 0 1 24 14z", "H4.4:M36 6V22M84 6V22", "W:#24,48,13,12,3;#44,48,13,12,3;#64,48,13,12,3;#84,48,13,12,3;#24,68,13,12,3;#44,68,13,12,3;#84,68,13,12,3;", "G:#62,66,17,16,4;");
		put(YoldaDeck.CARCARE, "K:@48,54,40;", "G:@48,54,27;", "F:" + bolts(48, 54, 17, 4) + "@48,54,6;", "I1.4:@48,54,22;", "H7:M72 62L92 34", "H6:M89 14A12 12 0 1 0 107 26");
		put(YoldaDeck.TRAFFIC, "M3.4:M40 16H28L40 28M80 16H92L80 28M40 42H28L40 54M80 42H92L80 54M60 86V98", "B:#40,2,40,84,16;", "R:@60,20,10;", "O:@60,44,10;", "G:@60,68,10;");
		put(YoldaDeck.SPORTS, "G:@60,50,42;", "F:M60 32L77 44L70.5 64H49.5L43 44z", "F:M46 10L60 17L74 10A42 42 0 0 0 46 10zM100 37L90 49L96 64A42 42 0 0 0 100 37zM20 37L30 49L24 64A42 42 0 0 1 20 37zM80 87L77 74L88 81zM40 87L43 74L32 81z", "I2:M60 32V17M77 44L90 49M43 44L30 49M70.5 64L77 74M49.5 64L43 74");
		put(YoldaDeck.QUAKE, "B:#8,12,104,76,12;", "w1.4:M16 32H104M16 50H104M16 68H104", "H3.4:M16 50H32L38 38L46 63L55 22L65 78L74 40L80 50H92", "G:@95,50,5;");
		put(YoldaDeck.RADAR, "M6:M54 62V96", "B:#16,14,74,48,11;", "G:@46,38,17;", "F:@46,38,9;", "U:@42,34,3;", "G:#69,23,13,11,3;", "H2.6:M97 26A18 18 0 0 1 97 50M105 17A31 31 0 0 1 105 59", "G:#38,92,32,6,3;");
		put(YoldaDeck.PARK, "G:#16,4,88,88,22;", "F:M44 75V22H65A18.5 18.5 0 0 1 65 59H57V75zM57 34V47H64A6.5 6.5 0 0 0 64 34z", "W:M38 4H82A22 22 0 0 1 104 26C80 22 40 24 16 40V26A22 22 0 0 1 38 4z");
		put(YoldaDeck.TRIPS, "w9:M22 84C66 84 28 48 58 48S76 40 92 46", "M3.4:M22 84C66 84 28 48 58 48S76 40 92 46", "G:@22,84,9;", "F:@22,84,3.6;", "G:M92 0A18 18 0 0 1 110 18C110 32 92 48 92 48S74 32 74 18A18 18 0 0 1 92 0z", "F:@92,18,7;");
		put(YoldaDeck.CALLS, "G:M29 14C35 10 39 12 42 18L49 32C51 37 50 40 46 43L40 48C44 58 54 68 64 72L69 66C72 62 75 61 80 63L94 70C100 73 102 77 98 83C90 95 78 97 64 91C42 82 27 64 19 44C14 30 17 21 29 14z", "H3:M68 24A30 30 0 0 1 90 46M70 6A48 48 0 0 1 108 44");
		put(YoldaDeck.PHONE, "B:#30,2,60,94,13;", "G:#40,13,18,18,5;#62,37,18,18,5;#40,61,18,18,5;", "O:#62,13,18,18,5;#40,37,18,18,5;#62,61,18,18,5;", "w3:M52 88H68");
		put(YoldaDeck.MIRROR, "M4:M58 86H92M75 70V86", "B:#36,10,78,60,10;", "H3.4:M76 58A6 6 0 0 0 70 52M84 58A14 14 0 0 0 70 44M92 58A22 22 0 0 0 70 36", "G:#6,32,38,62,9;", "F:#11,39,28,46,4;", "I2:M20 90H30");
		put(YoldaDeck.WEB, "G:@60,50,42;", "I2:M18 50H102M60 8V92M60 8C30 30 30 70 60 92M60 8C90 30 90 70 60 92M26 26C44 36 76 36 94 26M26 74C44 64 76 64 94 74");
		put(YoldaDeck.URL, "B:#8,12,104,78,12;", "G:M20 12H100A12 12 0 0 1 112 24V34H8V24A12 12 0 0 1 20 12z", "F:@21,23,3.4;@32,23,3.4;@43,23,3.4;", "O:#18,44,38,34,5;", "w4:M66 48H102M66 60H102M66 72H88");
		put(YoldaDeck.SETTINGS, "G:*60,50,43,33,9;@60,50,14;", "I1.6:@60,50,22;");
		put(YoldaDeck.ADD, "K:@60,50,41;", "G:M54 27H66V44H83V56H66V73H54V56H37V44H54z");
	}

	private static String holes(int y) {
		StringBuilder b = new StringBuilder();
		for (int i = 0; i < 8; i++) b.append('#').append(12 + i * 13).append(',').append(y).append(",6,6,1.5;");
		return b.toString();
	}

	private static String bolts(float x, float y, float r, float s) {
		StringBuilder b = new StringBuilder();
		for (int i = 0; i < 5; i++) {
			double a = Math.PI * 2 * i / 5 - Math.PI / 2;
			b.append('@').append(x + r * Math.cos(a)).append(',').append(y + r * Math.sin(a)).append(',').append(s).append(';');
		}
		return b.toString();
	}

	/** Kart türünün kendi çizimi var mı (testler: hiçbir kart eksik kalmasın). */
	public static boolean has(String type) {
		return ART.containsKey(type);
	}

	private final String type;
	private final YoldaMetal.Tone tone;
	private final Paint p = new Paint(Paint.FILTER_BITMAP_FLAG);
	private final Rect to = new Rect();
	private Bitmap bmp;

	private YoldaMetalArt(String type, YoldaMetal.Tone tone) {
		this.type = type;
		this.tone = tone;
	}

	/** Liquid Metal açıksa kartın çizimi, değilse null. */
	@Nullable
	public static Drawable of(Context ctx, String type) {
		if (!YoldaMetal.on(ctx)) return null;
		return new YoldaMetalArt(has(type) ? type : YoldaDeck.URL, YoldaMetal.tone(ctx));
	}

	/** Temalar'daki küçük örnek (seçili görünümden bağımsız). */
	static Drawable sample(YoldaMetal.Tone t) {
		return new YoldaMetalArt(YoldaDeck.RADIO, t);
	}

	/**
	 * Kutunun zemini ve sağ üstünde büyük çizim. Yazılar altta kalır; alçak kutuda çizim sağa, dikeyde ortaya geçer ve
	 * yazılara sağdan yer açılır.
	 */
	public static void behind(View v, String type) {
		Context ctx = v.getContext();
		Drawable art = of(ctx, type);
		if (art == null) return;
		Drawable base = v.getBackground();
		v.setBackground(null);
		int l = v.getPaddingLeft(), t = v.getPaddingTop(), r = v.getPaddingRight(), b = v.getPaddingBottom();
		float d = ctx.getResources().getDisplayMetrics().density;
		v.setBackground(new Behind(base, art, d));
		v.setPadding(l, t, r, b);
		v.addOnLayoutChangeListener((x, x1, y1, x2, y2, o1, o2, o3, o4) -> {
			int w = x2 - x1, h = y2 - y1, want = r + (Behind.side(w, h, d) ? Math.round(Behind.width(w, h, d)) : 0);
			if ((w > 0) && (x.getPaddingRight() != want)) x.post(() -> x.setPadding(l, t, want, b));
		});
	}

	/** Geniş deste kartının sağ altında, metale işlenmiş gibi silik büyük çizim. */
	public static void engrave(View v, String type) {
		Drawable art = of(v.getContext(), type), base = v.getBackground();
		if ((art == null) || (base == null)) return;
		art.setAlpha(26);
		v.setBackground(null);
		v.setBackground(new LayerDrawable(new Drawable[]{base, art}) {
			@Override
			protected void onBoundsChange(@NonNull Rect b) {
				super.onBoundsChange(b);
				int h = Math.round(b.height() * 0.86f), w = Math.round(h * W / H), m = h / 14;
				getDrawable(1).setBounds(b.right - w - m, b.bottom - h - m, b.right - m, b.bottom - m);
			}

			@Override
			public void getOutline(@NonNull Outline o) {
				getDrawable(0).getOutline(o);
			}
		});
	}

	private static final class Behind extends LayerDrawable {
		private final float d;

		Behind(@Nullable Drawable base, Drawable art, float d) {
			super(new Drawable[]{(base == null) ? new ColorDrawable(0) : base, art});
			this.d = d;
		}

		/** Yazıların üstünde çizime yer kalmıyor. */
		static boolean side(int w, int h, float d) {
			return (h - 66 * d) * W / H < 54 * d;
		}

		static float width(int w, int h, float d) {
			return side(w, h, d) ? Math.min(w * 0.34f, (h - 20 * d) * W / H) : Math.min(w * 0.72f, (h - 66 * d) * W / H);
		}

		@Override
		protected void onBoundsChange(@NonNull Rect b) {
			super.onBoundsChange(b);
			float w = width(b.width(), b.height(), d), h = w * H / W, x = b.right - 10 * d - w;
			float y = side(b.width(), b.height(), d) ? (b.exactCenterY() - h / 2) : (b.top + 10 * d);
			getDrawable(1).setBounds(Math.round(x), Math.round(y), Math.round(x + w), Math.round(y + h));
		}

		@Override
		public void getOutline(@NonNull Outline o) {
			getDrawable(0).getOutline(o);
		}
	}

	@Override
	protected void onBoundsChange(@NonNull Rect b) {
		bmp = null;
	}

	@Override
	public void draw(@NonNull Canvas c) {
		Rect b = getBounds();
		if (b.isEmpty()) return;
		float k = Math.min(b.width() / W, b.height() / H);
		int w = Math.max(1, Math.round(W * k)), h = Math.max(1, Math.round(H * k));
		if (bmp == null) {
			float s = Math.min(1f, 420f / w); // çok büyük kartta da küçük resim: yumuşak kenarlı, fark edilmez
			bmp = render(type, tone, Math.max(1, Math.round(w * s)), Math.max(1, Math.round(h * s)));
		}
		to.set(b.centerX() - w / 2, b.centerY() - h / 2, b.centerX() - w / 2 + w, b.centerY() - h / 2 + h);
		c.drawBitmap(bmp, null, to, p);
	}

	private static Bitmap render(String type, YoldaMetal.Tone t, int w, int h) {
		String key = type + t.name() + w;
		Bitmap b = cache.get(key);
		if (b != null) return b;
		b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
		Canvas c = new Canvas(b);
		c.scale(w / W, h / H);
		c.translate(2, 4);
		for (String s : ART.get(type)) part(c, s, t);
		cache.put(key, b);
		return b;
	}

	private static void part(Canvas c, String s, YoldaMetal.Tone t) {
		int i = s.indexOf(':');
		char m = s.charAt(0);
		String arg = s.substring(1, i), body = s.substring(i + 1);
		Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
		if (m == 'T') {
			String[] a = arg.substring(1).split(",");
			p.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
			p.setTextAlign(Paint.Align.CENTER);
			p.setTextSize(Float.parseFloat(a[2]));
			p.setColor((arg.charAt(0) == 'i') ? t.ink() : t.hi());
			c.drawText(body, Float.parseFloat(a[0]), Float.parseFloat(a[1]), p);
			return;
		}
		Path q = path(body);
		RectF b = new RectF();
		q.computeBounds(b, true);
		boolean line = Character.isLowerCase(m) || (m == 'M') || (m == 'H') || ((m == 'I') && !"0".equals(arg));
		int black = 0xFF0E0C11;
		switch (m) {
			case 'B' -> p.setShader(new LinearGradient(b.left, b.top, b.right, b.bottom, YoldaKokpitPalette.blend(t.deep(), t.lo(), 0.30f),
					YoldaKokpitPalette.blend(t.deep(), 0xFF000000, 0.55f), Shader.TileMode.CLAMP));
			case 'K', 'F' -> p.setColor(black);
			case 'G' -> p.setShader(YoldaMetal.shine(t, b.left, b.top, b.left + b.width() * .75f, b.bottom));
			case 'U', 'H' -> p.setColor(t.hi());
			case 'O' -> p.setColor(YoldaStyle.alpha(t.lo(), 0.85f));
			case 'W' -> p.setColor(0x38FFFFFF);
			case 'w' -> p.setColor(0x33FFFFFF);
			case 'R', 'r' -> p.setColor(0xFFE5453B);
			case 'I' -> p.setColor(t.ink());
			default -> p.setColor(t.m());
		}
		if (line) {
			p.setStyle(Paint.Style.STROKE);
			p.setStrokeWidth(Float.parseFloat(arg));
			p.setStrokeCap(Paint.Cap.ROUND);
			p.setStrokeJoin(Paint.Join.ROUND);
			c.drawPath(q, p);
			return;
		}
		c.drawPath(q, p);
		if ((m == 'B') || (m == 'K') || (m == 'G')) { // metal kenar: ışık sol üstten
			Paint e = new Paint(Paint.ANTI_ALIAS_FLAG);
			e.setStyle(Paint.Style.STROKE);
			e.setStrokeWidth((m == 'G') ? 1.1f : 2.2f);
			e.setShader((m == 'G') ? new LinearGradient(b.left, b.top, b.right, b.bottom, 0xD9FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP)
					: YoldaMetal.shine(t, b.left, b.top, b.right, b.bottom));
			c.drawPath(q, e);
		}
	}

	private static Path path(String s) {
		Path out = new Path();
		out.setFillType(Path.FillType.EVEN_ODD);
		StringBuilder svg = new StringBuilder();
		for (int i = 0; i < s.length(); i++) {
			char ch = s.charAt(i);
			if ((ch != '@') && (ch != '#') && (ch != '*')) {
				svg.append(ch);
				continue;
			}
			int e = s.indexOf(';', i);
			String[] a = s.substring(i + 1, e).split(",");
			float[] v = new float[a.length];
			for (int k = 0; k < v.length; k++) v[k] = Float.parseFloat(a[k]);
			if (ch == '@') out.addCircle(v[0], v[1], v[2], Path.Direction.CW);
			else if (ch == '#') out.addRoundRect(v[0], v[1], v[0] + v[2], v[1] + v[3], v[4], v[4], Path.Direction.CW);
			else gear(out, v[0], v[1], v[2], v[3], (int) v[4]);
			i = e;
		}
		if (svg.length() > 0) {
			Path q = PathParser.createPathFromPathData(svg.toString());
			if (q != null) out.addPath(q);
		}
		return out;
	}

	private static void gear(Path q, float x, float y, float big, float small, int n) {
		float step = (float) (2 * Math.PI / n);
		float[][] at = {{-.30f, small}, {-.20f, big}, {.20f, big}, {.30f, small}};
		for (int i = 0; i < n; i++)
			for (int k = 0; k < 4; k++) {
				double a = i * step + at[k][0] * step - Math.PI / 2;
				float px = x + at[k][1] * (float) Math.cos(a), py = y + at[k][1] * (float) Math.sin(a);
				if ((i == 0) && (k == 0)) q.moveTo(px, py);
				else q.lineTo(px, py);
			}
		q.close();
	}

	@Override
	public void setAlpha(int a) {
		p.setAlpha(a);
		invalidateSelf();
	}

	@Override
	public int getAlpha() {
		return p.getAlpha();
	}

	@Override
	public void setColorFilter(@Nullable ColorFilter cf) {
	}

	@Override
	public int getOpacity() {
		return PixelFormat.TRANSLUCENT;
	}
}
