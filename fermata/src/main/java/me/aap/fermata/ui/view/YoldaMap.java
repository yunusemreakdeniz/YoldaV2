package me.aap.fermata.ui.view;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Camera;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

import me.aap.fermata.ui.fragment.YoldaKokpitPalette;
import me.aap.fermata.ui.fragment.YoldaLimits;
import me.aap.fermata.ui.fragment.YoldaNearby;
import me.aap.fermata.ui.fragment.YoldaRoute;

/**
 * Yolda'nın kendi haritası (navigasyon ekranı, tasarım 26 Ara): OpenStreetMap kareleri seçili temanın koyu tonunda,
 * üstünde ışıklı yol, radarlar, yerler ve araç oku. Sürüşte harita öne eğilir, araçla döner. Yalnız bir şey kıpırdarken
 * yeniden çizilir.
 */
@SuppressLint("ViewConstructor")
public final class YoldaMap extends View {
	/** Haritadan olaylar. */
	public interface Events {
		/** Kullanıcı haritayı parmağıyla kaydırdı. */
		void onUserMove();

		void onSpot(YoldaNearby.Spot s);

		/** Basılı tutulan yer. */
		void onHold(double lat, double lon);

		/** Haritada yazılı bir yere (kafe, hastane, durak…) dokunuldu. */
		default void onPlace(String name, double lat, double lon) {
		}

		/** Kayıtlı yere (Ev, İş, park edilen araç) dokunuldu. */
		default void onMark(Mark m) {
		}

		/** Soluk çizilen başka yol seçeneğine dokunuldu. */
		default void onRoute(YoldaRoute.Plan p) {
		}

		/** Yoldaki radar levhasına ya da yol çalışması işaretine dokunuldu. */
		default void onSign(String about) {
		}
	}

	/** Haritada hep duran kayıtlı yer; {@code dest}: yol tarifine verilecek adres. */
	public record Mark(String name, String dest, double lat, double lon, Drawable icon, int color) {
	}

	/** Sürüşte aracın yeri: {enlem, boylam, yön, yolun metresi, hız m/sn}; bilinmiyorsa null. */
	public interface Follow {
		@Nullable
		double[] at(long uptime);
	}

	private static final int CAM_RED = 0xFFE5342B;

	private final float d, tp;
	private final Events events;
	private final Paint tile = new Paint(Paint.FILTER_BITMAP_FLAG), line = new Paint(Paint.ANTI_ALIAS_FLAG), fill = new Paint(Paint.ANTI_ALIAS_FLAG),
			ink = new Paint(Paint.ANTI_ALIAS_FLAG), haze = new Paint();
	private final int bg, accent, light, deep, dim;
	private final boolean day;
	private final Path path = new Path(), shape = new Path();
	private final RectF rf = new RectF(), view = new RectF();
	private final Paint flowPaint = new Paint(Paint.FILTER_BITMAP_FLAG), plain = new Paint(Paint.FILTER_BITMAP_FLAG);
	private final Rect src = new Rect();
	private final Matrix m = new Matrix(), inv = new Matrix(), tm = new Matrix();
	private final Camera cam = new Camera();
	private final float tiltSign;
	private final float[] p2 = new float[2], q = new float[8];

	/** Kamera: ortadaki yer (0..1 dünya), yakınlık, dönüş, eğim ve o yerin ekrandaki noktası. */
	private static final class Eye {
		double x = .597, y = .38, zoom = 5.4; // konum gelene dek Türkiye
		float rot, tilt, fx, fy;

		void set(Eye o) {
			x = o.x;
			y = o.y;
			zoom = o.zoom;
			rot = o.rot;
			tilt = o.tilt;
			fx = o.fx;
			fy = o.fy;
		}
	}

	/** Çizilecek yol: noktaları dünya koordinatında. */
	private static final class Line {
		final YoldaRoute.Plan plan;
		final double[] x, y;
		/** Süre baloncuğunun durduğu nokta (yolun ötekilerden en uzak yeri); -1: henüz seçilmedi. */
		int tag = -1;
		int[] seats = {}; // süre baloncuğunun sırayla denenecek noktaları
		/** Hedefin kendi yeri, yol oraya dek gitmiyorsa (yoksa null). */
		@Nullable
		final double[] aim;

		Line(YoldaRoute.Plan p) {
			plan = p;
			aim = YoldaRoute.target(p);
			int n = p.size();
			x = new double[n];
			y = new double[n];
			for (int i = 0; i < n; i++) {
				x[i] = wx(p.pts()[i * 2 + 1]);
				y[i] = wy(p.pts()[i * 2]);
			}
		}
	}

	private final Eye cur = new Eye(), from = new Eye(), to = new Eye();
	private long animAt, animMs, lastFrame;
	/** Ölçü bilinince hesaplanacak hedef. */
	@Nullable
	private Runnable pending;
	private boolean placed;
	@Nullable
	private Follow follow;
	private boolean following;
	private double driveZoom = 16.6, driveRot = Double.NaN, passed = -1;

	private double meLat = Double.NaN, meLon = Double.NaN, meHead = -1;
	@Nullable
	private Line main;
	/** Diğer seçenekler (soluk). */
	private List<Line> alts = new ArrayList<>();
	private boolean driving;
	@Nullable
	private YoldaRoute.Step turn;
	private List<YoldaNearby.Spot> spots = new ArrayList<>();
	@Nullable
	private Drawable spotIcon;
	@Nullable
	private YoldaNearby.Spot chosen;
	private List<Mark> marks = new ArrayList<>();
	private float footer, creditX;
	/** Haritanın kartların dizildiği alandan taşan kenarları (px): sayfa tam ekranken sol sütunun ve boşlukların arkası. */
	private int il, it, ir, ib;
	private int areaW, areaH;
	private long routeAt;
	private int hazeW, hazeH, hazeT;
	private final List<Long> missing = new ArrayList<>();
	private final List<double[]> order = new ArrayList<>();
	private final YoldaMapTiles.Look look;
	private final YoldaMapLabels labels;
	private final YoldaMapBlocks blocks;
	/** Çizilen karelerin çizgi verisi: yazılar ve binalar bunlardan. */
	private final List<YoldaMapLabels.Source> sources = new ArrayList<>();
	private final java.util.HashSet<Long> seen = new java.util.HashSet<>();
	private final View3 v3 = new View3();
	private boolean fading, full;
	private final boolean tall;
	private final int look3;
	private int budget;
	private final Runnable loaded = this::postInvalidate;
	private final GestureDetector tap;
	private final Fingers fingers = new Fingers();

	private boolean still, credit = true, flow;

	public YoldaMap(Context ctx, Events events) {
		this(ctx, events, 1);
	}

	/** Karttaki duran harita: dokunuşu almaz (kartın kendisi alır). {@code chip}: simge boyunda, çizgileri ince. */
	public static YoldaMap still(Context ctx, boolean chip) {
		YoldaMap m = new YoldaMap(ctx, null, chip ? .55f : 1);
		m.still = true;
		m.credit = !chip; // simge boyunda yazı sığmaz; dokununca açılan haritada yazıyor
		m.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
		return m;
	}

	private YoldaMap(Context ctx, @Nullable Events events, float scale) {
		super(ctx);
		this.events = events;
		d = getResources().getDisplayMetrics().density * scale;
		tp = 256 * (1 + (d - 1) * .35f);
		YoldaStyle.Theme t = YoldaStyle.current(ctx);
		accent = YoldaGlass.primary(ctx, YoldaKit.accent(ctx)) | 0xFF000000;
		day = day(ctx);
		light = day ? YoldaKokpitPalette.blend(accent, 0xFF000000, .12f) : YoldaKokpitPalette.blend(accent, 0xFFFFFFFF, .45f);
		deep = YoldaKokpitPalette.blend((YoldaMetal.on(ctx) ? YoldaMetal.tone(ctx).deep() : t.base) | 0xFF000000, 0xFF000000, .5f);
		int tint = YoldaKokpitPalette.blend(0xFFFFFFFF, accent, .28f);
		if (!day) tile.setColorFilter(new ColorMatrixColorFilter(night(tint, deep)));
		look = YoldaMapTiles.look(accent, deep, day, Math.min(560, Math.round(tp * 1.12f)), d);
		bg = look.ink.land;
		dim = day ? bg : deep;
		labels = new YoldaMapLabels(ctx, look.ink, d);
		blocks = new YoldaMapBlocks(look.ink, d);
		tall = tall(ctx);
		look3 = angle(ctx);
		line.setStyle(Paint.Style.STROKE);
		line.setStrokeCap(Paint.Cap.ROUND);
		line.setStrokeJoin(Paint.Join.ROUND);
		ink.setTextAlign(Paint.Align.CENTER);
		ink.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
		cam.save();
		cam.rotateX(30);
		cam.getMatrix(tm); // eğimin yönü: üst kenar uzaklaşmalı
		cam.restore();
		float[] top = {-100, -100, 100, -100};
		tm.mapPoints(top);
		tiltSign = ((top[2] - top[0]) < 200) ? 1 : -1;
		setContentDescription("Harita");
		tap = new GestureDetector(ctx, new GestureDetector.SimpleOnGestureListener() {
			@Override
			public boolean onDown(@NonNull MotionEvent e) {
				return true;
			}

			@Override
			public boolean onScroll(@Nullable MotionEvent a, @NonNull MotionEvent b, float dx, float dy) {
				if (fingers.busy()) return true;
				hold();
				double[] w = world(b.getX() + dx, b.getY() + dy);
				anchor(b.getX(), b.getY(), w);
				invalidate();
				return true;
			}

			/** Hızlı bırakılan harita biraz daha akar. */
			@Override
			public boolean onFling(@Nullable MotionEvent a, @NonNull MotionEvent b, float vx, float vy) {
				if (fingers.busy() || !YoldaMotion.motionOn()) return true;
				float v = (float) Math.hypot(vx, vy), max = 3200 * d;
				if (v < 260 * d) return true;
				float k = Math.min(1, max / v);
				slideX = vx * k;
				slideY = vy * k;
				lastFrame = 0;
				invalidate();
				return true;
			}

			@Override
			public boolean onDoubleTap(@NonNull MotionEvent e) {
				tap.setIsLongpressEnabled(false); // basılı tutup sürüklerken yakınlaşma kesilmesin
				oneY = e.getY();
				oneZoom = Double.NaN;
				return true;
			}

			/** İki kez dokun: yakınlaş; ikincisini bırakmadan aşağı / yukarı sürükle: tek parmakla yakınlaş / uzaklaş. */
			@Override
			public boolean onDoubleTapEvent(@NonNull MotionEvent e) {
				int act = e.getActionMasked();
				if (fingers.busy()) return true;
				if (act == MotionEvent.ACTION_MOVE) {
					float dy = e.getY() - oneY;
					if (Double.isNaN(oneZoom)) {
						if (Math.abs(dy) < 10 * d) return true;
						hold();
						oneY = e.getY();
						oneZoom = cur.zoom;
						dy = 0;
					}
					zoomTo(oneZoom + dy / (95 * d), cur.fx, cur.fy);
				} else if ((act == MotionEvent.ACTION_UP) && Double.isNaN(oneZoom)) {
					hold();
					zoomBy(1, e.getX(), e.getY());
				}
				return true;
			}

			@Override
			public void onLongPress(@NonNull MotionEvent e) {
				if (fingers.busy()) return;
				double[] w = world(e.getX(), e.getY());
				YoldaStyle.haptic(YoldaMap.this);
				YoldaMap.this.events.onHold(lat(w[1]), lon(w[0]));
			}

			@Override
			public boolean onSingleTapUp(@NonNull MotionEvent e) {
				if (!Float.isNaN(compassX) && (Math.hypot(e.getX() - compassX, e.getY() - compassY) < 28 * d)) {
					north();
					return true;
				}
				YoldaNearby.Spot best = null;
				float bd = 34 * d;
				matrix();
				if (!picking) for (YoldaNearby.Spot s : spots) {
					screen(wx(s.lon()), wy(s.lat()));
					float r = (float) Math.hypot(p2[0] - e.getX(), p2[1] - 20 * d - e.getY());
					if (r >= bd) continue;
					bd = r;
					best = s;
				}
				if (best != null) {
					YoldaMap.this.events.onSpot(best);
					return true;
				}
				note = null;
				invalidate();
				// kayıtlı yerden önce: "İş" radara yakın düşünce dokunuşu o alıyor, hiçbir şey olmuyordu
				String about = picking ? null : signAt(e.getX(), e.getY());
				if (about != null) {
					note = about;
					noteAt = SystemClock.uptimeMillis();
					YoldaMap.this.events.onSign(about);
					return true;
				}
				if (!driving) for (Mark k : marks) {
					screen(wx(k.lon), wy(k.lat));
					if (Math.hypot(p2[0] - e.getX(), p2[1] - e.getY()) > 24 * d) continue;
					YoldaMap.this.events.onMark(k);
					return true;
				}
				YoldaRoute.Plan p = picking ? null : altAt(e.getX(), e.getY());
				if (p != null) {
					YoldaMap.this.events.onRoute(p);
					return true;
				}
				YoldaMapLabels.Place l = (driving && !picking) ? null : labels.hit(e.getX(), e.getY());
				if (l != null) YoldaMap.this.events.onPlace(l.name, lat(l.y), lon(l.x));
				else if (picking) {
					double[] w = world(e.getX(), e.getY());
					YoldaMap.this.events.onHold(lat(w[1]), lon(w[0]));
				}
				return (l != null) || picking;
			}
		});
	}

	/** Dokunulan yerdeki radar ya da yol çalışmasının anlatımı; süre baloncuğunun altındaki işaret dokunulmaz. */
	@Nullable
	private String signAt(float x, float y) {
		if ((main == null) || inside(tags, x, y, 0) || inside(under, x, y, 0)) return null;
		String s = null;
		float best = 24 * d;
		int at = driving ? (int) passed : 0;
		for (YoldaRoute.Cam k : main.plan.cams()) {
			if (k.at() < at) continue;
			screen(wx(k.cam().lon()), wy(k.cam().lat()));
			float r = (float) Math.hypot(p2[0] - x, p2[1] - y);
			if (r >= best) continue;
			best = r;
			s = YoldaRoute.camText(k, at);
			noteX = wx(k.cam().lon());
			noteY = wy(k.cam().lat());
		}
		for (YoldaRoute.Jam j : main.plan.jams()) {
			if (j.why().isEmpty() || (j.from() < at)) continue;
			double[] q = YoldaRoute.at(main.plan, j.from());
			screen(wx(q[1]), wy(q[0]));
			float r = (float) Math.hypot(p2[0] - x, p2[1] - y);
			if (r >= best) continue;
			best = r;
			s = YoldaRoute.jamText(j, at);
			noteX = wx(q[1]);
			noteY = wy(q[0]);
		}
		return s;
	}

	private static final int NOTE_MS = 4500;
	private int noteMs = NOTE_MS;

	/** Test: yavaş emülatörde görüntü alınana kadar baloncuk açık kalsın; {@code false}: kapanır, süre eski haline döner. */
	public void holdNoteForTest(boolean on) {
		noteMs = on ? 60_000 : NOTE_MS;
		if (!on) note = null;
		invalidate();
	}

	/** Dokunulan işaretin yanında duran bilgi ("Radar, sınır 50 · 1,7 km sonra"), haritadaki yeri ve çıktığı an. */
	@Nullable
	private String note;
	private double noteX, noteY;
	private long noteAt;
	private float[] noteBox;

	/** Bilgi işaretin yanında iki satırlık baloncukta: ekranın altındaki yazı "Yola çık" düğmesini ve yolları örtüyordu. */
	private void note(Canvas c, long now) {
		float[] was = noteBox;
		noteBox = null;
		if (note == null) return;
		if ((main == null) || (now - noteAt > noteMs)) {
			note = null;
			return;
		}
		postInvalidateDelayed(noteMs - (now - noteAt) + 20);
		screen(noteX, noteY);
		if (off(0) || behind()) return;
		float x = p2[0], y = p2[1];
		int cut = note.indexOf(" · ");
		String up = (cut < 0) ? note : note.substring(0, cut), low = (cut < 0) ? "" : note.substring(cut + 3);
		tagInk.setTextAlign(Paint.Align.CENTER);
		tagInk.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
		tagInk.setTextSize(16 * d);
		float w = Math.max(tagInk.measureText(up), tagInk.measureText(low)) / 2 + 16 * d, h = 28 * d;
		float[] at = beside(under, tags, x, y, w, h, 22 * d, 6 * d, aw(), ah());
		x = at[0];
		y = at[1];
		noteBox = new float[]{x - w, y - h, x + w, y + h};
		if (!java.util.Arrays.equals(was, noteBox)) postInvalidateOnAnimation(); // altında kalan süre baloncuğu bir sonraki karede gizlenir
		fill.setColor(0x59000000);
		c.drawRoundRect(x - w - d, y - h + d, x + w + d, y + h + 2.5f * d, 18 * d, 18 * d, fill);
		fill.setColor(0xF52A2F36);
		c.drawRoundRect(x - w, y - h, x + w, y + h, 18 * d, 18 * d, fill);
		tagInk.setColor(0xFFFFFFFF);
		c.drawText(up, x, y - 5 * d, tagInk);
		tagInk.setColor(0xFFD5D9DF);
		c.drawText(low, x, y + 16 * d, tagInk);
	}

	/**
	 * İşaretin yanındaki baloncuğun ortası: üstünde, altında, sağında ya da solunda; kartlara ve düğmelere ({@code shut}) hiç,
	 * süre baloncuklarına ({@code soft}) yer varsa binmez. Hiçbiri olmazsa üstünde, ekranın içinde.
	 */
	static float[] beside(List<float[]> shut, List<float[]> soft, float x, float y, float w, float h, float gap, float edge, float right, float bottom) {
		for (int pass = 0; pass < 2; pass++) for (int[] s : new int[][]{{0, -1}, {0, 1}, {1, 0}, {-1, 0}}) for (float slide : new float[]{0, .5f, -.5f, 1, -1}) {
			float cx = x + s[0] * (w + gap) + ((s[0] == 0) ? (slide * w) : 0), cy = y + s[1] * (h + gap) + ((s[1] == 0) ? (slide * h) : 0);
			if ((cx - w < edge) || (cx + w > right - edge) || (cy - h < edge) || (cy + h > bottom - edge)) continue;
			if (!meets(shut, cx, cy, w, h) && ((pass == 1) || !meets(soft, cx, cy, w, h))) return new float[]{cx, cy};
		}
		return new float[]{Math.max(w + edge, Math.min(right - w - edge, x)), Math.max(h + edge, y - h - gap)};
	}

	private boolean underNote(float[] r) {
		float[] b = noteBox;
		return (note != null) && (b != null) && (r[0] < b[2]) && (r[2] > b[0]) && (r[1] < b[3]) && (r[3] > b[1]);
	}

	private static boolean meets(List<float[]> boxes, float x, float y, float w, float h) {
		for (float[] r : boxes) if ((x - w < r[2]) && (x + w > r[0]) && (y - h < r[3]) && (y + h > r[1])) return true;
		return false;
	}

	/** Test: bilgi baloncuğu çizildi mi ve kartların, düğmelerin üstüne biniyor mu; sorun yoksa boş. */
	public String noteForTest() {
		float[] r = noteBox;
		if (r == null) return "baloncuk yok: " + note;
		if ((r[0] < 0) || (r[1] < 0) || (r[2] > aw()) || (r[3] > ah())) return "baloncuk ekrandan taşıyor " + java.util.Arrays.toString(r);
		return meets(under, (r[0] + r[2]) / 2, (r[1] + r[3]) / 2, (r[2] - r[0]) / 2, (r[3] - r[1]) / 2) ? ("baloncuk düğmelerin üstünde " + java.util.Arrays.toString(r)) : "";
	}

	/** Test: dokunulabilen ilk yol çalışmasının yeri (px); yoksa null. */
	@Nullable
	public float[] jamForTest() {
		if (main == null) return null;
		matrix();
		for (YoldaRoute.Jam j : main.plan.jams()) {
			if (j.why().isEmpty()) continue;
			double[] q = YoldaRoute.at(main.plan, j.from());
			screen(wx(q[1]), wy(q[0]));
			float x = p2[0], y = p2[1];
			String s = (off(0) || behind()) ? null : signAt(x, y);
			if ((s != null) && !s.contains("adar")) return new float[]{x + il, y + it};
		}
		return null;
	}

	/** Test: dokunulabilen ilk radarın yeri (px); yoksa null. */
	@Nullable
	public float[] camForTest() {
		if (main == null) return null;
		matrix();
		for (YoldaRoute.Cam k : main.plan.cams()) {
			screen(wx(k.cam().lon()), wy(k.cam().lat()));
			float x = p2[0], y = p2[1];
			if (!off(0) && !behind() && (signAt(x, y) != null)) return new float[]{x + il, y + it};
		}
		return null;
	}

	// ---- tam ekran ----

	/** Görünümün, kartların dizildiği alandan taşan kenarları. Bütün hesap (ortalama, sığdırma, kart payları) o alanda yapılır. */
	public void setBleed(int l, int t, int r, int b) {
		if ((il == l) && (it == t) && (ir == r) && (ib == b)) return;
		il = l;
		it = t;
		ir = r;
		ib = b;
		invalidate();
	}

	/** Kartların dizildiği alanın eni ve boyu (px). */
	public int aw() {
		return Math.max(0, getWidth() - il - ir);
	}

	public int ah() {
		return Math.max(0, getHeight() - it - ib);
	}

	private static final int OPEN_MS = 620, RISE_MS = 1500, LAND_MS = 1400, ARC = 1;
	private boolean rise;
	/** Süren hareketin biçimi: {@link #ARC} yumuşak kalkış ve iniş. */
	private int way;
	private long openAt, goAt;
	private float openX = Float.NaN, openY;
	private final Paint mask = new Paint();
	private final RadialGradient spread = new RadialGradient(0, 0, 1, new int[]{0xFFFFFFFF, 0xFFFFFFFF, 0x00FFFFFF}, new float[]{0, .7f, 1}, Shader.TileMode.CLAMP);

	/**
	 * Sayfa açılışı (kullanıcı onayı 28 Ara, "yoldan havalanış"): harita manzaranın içinden yumuşakça yayılır; kamera yol
	 * hizasından başlayıp yukarı süzülür. Dokununca hemen biter.
	 */
	public void rise() {
		if (YoldaMotion.still()) return;
		rise = YoldaMotion.calm(); // radar yaklaşırken kamera oynamaz
		open(Float.NaN, 0);
	}

	/** Harita verilen noktadan (NaN: baktığı yerden) açılır. */
	public void open(float x, float y) {
		if (YoldaMotion.still()) return;
		openX = x;
		openY = y;
		openAt = SystemClock.uptimeMillis();
		invalidate();
	}

	/** Kameranın kalkış yeri: hedefin üstünde, yol hizasında; sürerken biraz yukarıda (araca iner). */
	private void lift() {
		rise = false;
		boolean ride = following;
		if (!ride && Double.isNaN(meLat) && (main == null)) return; // yer bilinmiyor: Türkiye haritası olduğu gibi
		from.set(to);
		if (ride) {
			from.zoom = to.zoom - 1.8;
			from.tilt = 0;
		} else {
			from.zoom = Math.max(16.6, to.zoom);
			from.tilt = 56;
			from.fy = ah() * .72f;
			from.fx = aw() / 2f;
			if (main != null) {
				from.x = main.x[0];
				from.y = main.y[0];
				from.rot = (float) YoldaRoute.at(main.plan, Math.min(60, main.plan.meters()))[2];
			} else {
				from.x = wx(meLon);
				from.y = wy(meLat);
				from.rot = (meHead >= 0) ? (float) meHead : -24;
			}
		}
		cur.set(from);
		animAt = SystemClock.uptimeMillis();
		animMs = ride ? LAND_MS : RISE_MS;
		way = ARC;
	}

	/** Süren açılış, dokununca kısalır: parmak hareketsiz bir harita bulur. */
	private void hurry() {
		rise = false;
		if ((way != ARC) || (animMs <= 0) || following) return;
		from.set(cur);
		animAt = SystemClock.uptimeMillis();
		animMs = 160;
		way = 0;
	}

	/** Haritanın küçük resmi (sayfa kapanırken soluklaşır); çizilemiyorsa null. */
	@Nullable
	public android.graphics.Bitmap shot(float k) {
		if ((getWidth() <= 0) || (getHeight() <= 0)) return null;
		try {
			android.graphics.Bitmap b = android.graphics.Bitmap.createBitmap(Math.max(1, Math.round(getWidth() * k)), Math.max(1, Math.round(getHeight() * k)), android.graphics.Bitmap.Config.RGB_565);
			Canvas c = new Canvas(b);
			c.scale(k, k);
			openAt = 0;
			draw(c);
			return b;
		} catch (RuntimeException | OutOfMemoryError ex) { // süs: yer yoksa geçişsiz kapanır
			return null;
		}
	}

	// ---- ayarlar ----

	/** Haritanın rengi: 0 koyu (temanın renginde), 1 açık, 2 gündüz açık gece koyu. */
	public static int tone(Context ctx) {
		return ctx.getSharedPreferences(YoldaStyle.PREFS, Context.MODE_PRIVATE).getInt("nav_map_tone", 0);
	}

	public static void setTone(Context ctx, int t) {
		ctx.getSharedPreferences(YoldaStyle.PREFS, Context.MODE_PRIVATE).edit().putInt("nav_map_tone", t).apply();
	}

	private static boolean day(Context ctx) {
		int t = tone(ctx);
		return (t == 1) || ((t == 2) && !YoldaStyle.isNight(ctx));
	}

	/** Sürerken binalar yükselsin mi. */
	public static boolean tall(Context ctx) {
		return ctx.getSharedPreferences(YoldaStyle.PREFS, Context.MODE_PRIVATE).getBoolean("nav_map_3d", true);
	}

	public static void setTall(Context ctx, boolean on) {
		ctx.getSharedPreferences(YoldaStyle.PREFS, Context.MODE_PRIVATE).edit().putBoolean("nav_map_3d", on).apply();
	}

	/** Sürerken bakış: 0 eğik, 1 düz (kuş bakışı), 2 kuzey yukarı. */
	public static int angle(Context ctx) {
		return ctx.getSharedPreferences(YoldaStyle.PREFS, Context.MODE_PRIVATE).getInt("nav_map_angle", 0);
	}

	public static void setAngle(Context ctx, int a) {
		ctx.getSharedPreferences(YoldaStyle.PREFS, Context.MODE_PRIVATE).edit().putInt("nav_map_angle", a).apply();
	}

	/** Yolun haritası önceden iner: tünelde, çekmeyen yerde harita kaybolmaz. */
	public static void keep(Context ctx, YoldaRoute.Plan p) {
		YoldaMapTiles.keep(ctx, p.pts(), p.cum());
	}

	// ---- renk ----

	/** Açık haritayı koyu yapar: aydınlık ters çevrilir, yolların ve suyun rengi korunur, hepsi temaya boyanır. */
	private static float[] night(int tint, int deep) {
		float keep = .55f;
		float[] lum = {.299f, .587f, .114f}, out = new float[20];
		int[] tc = {Color.red(tint), Color.green(tint), Color.blue(tint)}, dc = {Color.red(deep), Color.green(deep), Color.blue(deep)};
		for (int c = 0; c < 3; c++) {
			float s = .98f * tc[c] / 255f;
			for (int k = 0; k < 3; k++) out[c * 5 + k] = -(s + keep) * lum[k] + ((k == c) ? keep : 0);
			out[c * 5 + 4] = 9 + dc[c] * .5f + s * 255;
		}
		out[18] = 1;
		return out;
	}

	// ---- koordinat ----

	private static double wx(double lon) {
		return (lon + 180) / 360;
	}

	private static double wy(double lat) {
		double s = Math.sin(Math.toRadians(Math.max(-85, Math.min(85, lat))));
		return .5 - Math.log((1 + s) / (1 - s)) / (4 * Math.PI);
	}

	private static double lon(double x) {
		return x * 360 - 180;
	}

	private static double lat(double y) {
		return Math.toDegrees(Math.atan(Math.sinh(Math.PI * (1 - 2 * y))));
	}

	private static double clampZoom(double z) {
		return Math.max(3, Math.min(YoldaMapTiles.MAX_Z, z));
	}

	/** Dünyanın bu yakınlıktaki eni (px). */
	private double size(double zoom) {
		return tp * Math.pow(2, zoom);
	}

	/** Bir metre kaç px (bu yakınlıkta, bu enlemde). */
	private double perMeter(double zoom, double y) {
		return size(zoom) / (40_075_016d * Math.cos(Math.toRadians(lat(y))));
	}

	/** Kameranın ortasına göre px → ekran. */
	private void matrix() {
		m.reset();
		m.postRotate(-cur.rot);
		if (cur.tilt > .5f) {
			cam.save();
			cam.setLocation(0, 0, -Math.max(ah(), aw() * .6f) * 1.55f / 72f);
			cam.rotateX(cur.tilt * tiltSign);
			cam.getMatrix(tm);
			cam.restore();
			m.postConcat(tm);
		}
		m.postTranslate(cur.fx, cur.fy);
		m.invert(inv);
		v3.set();
	}

	/** Dünya noktasının (gerekirse yerden yüksekte) ekrandaki yeri; {@link #m} ile aynı bakış, her kare binlerce nokta için. */
	final class View3 {
		private double s, ox, oy, cos, sin, tc, ts, dist;
		private float fx, fy;
		/** Son noktanın ekrandaki yeri ve kameraya uzaklığının oranı (1: ortadaki uzaklık, küçük: uzakta). */
		float x, y, near;

		private void set() {
			s = size(cur.zoom);
			ox = cur.x;
			oy = cur.y;
			double r = Math.toRadians(-cur.rot), t = Math.toRadians((cur.tilt > .5f) ? cur.tilt : 0);
			cos = Math.cos(r);
			sin = Math.sin(r);
			tc = Math.cos(t);
			ts = Math.sin(t);
			dist = Math.max(ah(), aw() * .6f) * 1.55;
			fx = cur.fx;
			fy = cur.fy;
		}

		/** {@code up}: yerden yükseklik (px). Kameranın arkasındaysa false. */
		boolean at(double wx, double wy, double up) {
			double px = (wx - ox) * s, py = (wy - oy) * s, rx = px * cos - py * sin, ry = px * sin + py * cos, depth = dist - ry * ts - up * tc;
			if (depth < dist * .12) return false;
			double k = dist / depth;
			near = (float) k;
			x = (float) (fx + rx * k);
			y = (float) (fy + (ry * tc - up * ts) * k);
			return true;
		}

		boolean tilted() {
			return ts > .15;
		}

		double zoom() {
			return cur.zoom;
		}

		/** Bir metre kaç px. */
		double meter() {
			return perMeter(cur.zoom, cur.y);
		}

		double eyeX() {
			return ox;
		}

		double eyeY() {
			return oy;
		}

		/** Kameranın ortasının (sürerken aracın) ekrandaki yüksekliği. */
		float eyeSy() {
			return fy;
		}

		float rot() {
			return cur.rot;
		}

		/** Haritanın görünen kenarları (tam ekranda kartların alanından taşar). */
		int left() {
			return -il;
		}

		int top() {
			return -it;
		}

		int right() {
			return aw() + ir;
		}

		int bottom() {
			return ah() + ib;
		}

		int width() {
			return aw();
		}

		int height() {
			return ah();
		}
	}

	/** Test: eğik bakışta iki hesabın farkı (px). */
	public float projectionError() {
		matrix();
		float e = 0;
		for (int i = 0; i < 9; i++) {
			double x = cur.x + (i % 3 - 1) * 200 / size(cur.zoom), y = cur.y + (i / 3 - 1) * 200 / size(cur.zoom);
			screen(x, y);
			if (!v3.at(x, y, 0)) return 1e6f;
			e = Math.max(e, (float) Math.hypot(v3.x - p2[0], v3.y - p2[1]));
		}
		return e;
	}

	/** Haritada şu an yazılı adlar (test). */
	public List<String> shownLabels() {
		return labels.texts();
	}

	/** Şu an çizilen üç boyutlu bina sayısı (test). */
	public int shownBlocks() {
		return blocks.count();
	}

	/** Dünya noktasının ekrandaki yeri {@link #p2}'ye. */
	private void screen(double x, double y) {
		double s = size(cur.zoom);
		p2[0] = (float) ((x - cur.x) * s);
		p2[1] = (float) ((y - cur.y) * s);
		m.mapPoints(p2);
	}

	/** Ekran noktası → dünya. */
	private double[] world(float sx, float sy) {
		matrix();
		float[] p = {sx, sy};
		inv.mapPoints(p);
		double s = size(cur.zoom);
		return new double[]{cur.x + p[0] / s, cur.y + p[1] / s};
	}

	/** Verilen dünya noktası parmağın altında kalsın. */
	private void anchor(float sx, float sy, double[] w) {
		double[] n = world(sx, sy);
		cur.x = Math.max(0, Math.min(1, cur.x + w[0] - n[0]));
		cur.y = Math.max(0, Math.min(1, cur.y + w[1] - n[1]));
	}

	// ---- dışarıdan ----

	/** Bulunulan yer (keşifte nokta); yön yoksa -1. */
	public void setMe(double la, double lo, double head) {
		if (Double.isNaN(la) || ((la == meLat) && (lo == meLon) && (head == meHead))) return;
		meLat = la;
		meLon = lo;
		meHead = head;
		if (!placed) center(false);
		invalidate();
	}

	private float unsure;

	/** Konumun yanılma payı (m): keşifte noktanın çevresinde soluk daire. */
	public void setAccuracy(float m) {
		if (Math.abs(m - unsure) < 1) return;
		unsure = m;
		invalidate();
	}

	/** Kapalı otopark, tünel çıkışı, dar sokak: nokta kesin değilse ne kadar yanılabileceği görünür. */
	private void unsure(Canvas c, float x, float y) {
		float r = (float) (Math.min(unsure, 1500) * perMeter(cur.zoom, cur.y));
		if (r < 24 * d) return;
		float ry = r * (float) Math.cos(Math.toRadians(cur.tilt));
		fill.setShader(null);
		fill.setColor(YoldaStyle.alpha(accent, .13f));
		c.drawOval(x - r, y - ry, x + r, y + ry, fill);
		line.setColor(YoldaStyle.alpha(accent, .5f));
		line.setStrokeWidth(1.5f * d);
		c.drawOval(x - r, y - ry, x + r, y + ry, line);
	}

	/** Haritanın üstündeki camların zemini (temanın koyusu, arkası harita olduğu için neredeyse dolu). */
	public static int glass(Context ctx) {
		int t = (YoldaMetal.on(ctx) ? YoldaMetal.tone(ctx).deep() : YoldaStyle.current(ctx).base) | 0xFF000000;
		return YoldaStyle.alpha(YoldaKokpitPalette.blend(YoldaKokpitPalette.blend(t, 0xFF000000, .3f), 0xFFFFFFFF, .06f), .88f);
	}

	/** Haritadaki ışığın rengi: temanın vurgusu, koyu zeminde okunacak açıklıkta. */
	public static int glow(Context ctx) {
		return YoldaKokpitPalette.blend(YoldaGlass.primary(ctx, YoldaKit.accent(ctx)) | 0xFF000000, 0xFFFFFFFF, .45f);
	}

	/** Kaynak yazısı sağdan / alttan bu kadar içeride dursun (px): üstüne düğme binmesin. */
	/** Sürüşte aracın ekrandaki yeri (yumuşak izler). */
	private float driveX = Float.NaN, driveY = Float.NaN, coverLeft;

	/** Sürerken soldan bu kadarı (px) kartla kapalı: araç sağındaki boşluğa kayar (0: kart yok). */
	public void setCover(float left) {
		if (coverLeft == left) return;
		coverLeft = left;
		invalidate();
	}

	private float floor;

	/** Sürerken alttaki düğmelerin ve çubuğun kapladığı yer (px): araç oku bunların üstünde durur. */
	public void setFloor(float px) {
		if (floor == px) return;
		floor = px;
		invalidate();
	}

	private float roof;

	/** Sürerken üstte açık duran sorunun alt kenarı (px, 0: yok): araç oku onun altında kalan boşlukta durur. */
	public void setRoof(float px) {
		if (roof == px) return;
		roof = px;
		invalidate();
	}

	/** Aracın ekrandaki yüksekliği: istenen yer, üstteki soruyla alttaki düğmelerin arasına alınır; arası darsa ortası. */
	static float clampCar(float want, float h, float roof, float floor, float room) {
		float lo = (roof > 0) ? (roof + room) : 0, hi = (floor > 0) ? Math.max(h * .3f, h - floor - room) : h;
		return (lo > hi) ? ((lo + hi) / 2) : Math.max(lo, Math.min(hi, want));
	}

	/** Sürüşte aracın ekrandaki yeri (px, görünümün içinde); izlemiyorsa null. */
	@Nullable
	public float[] carAt() {
		return (driving && following && !Float.isNaN(driveX)) ? new float[]{il + driveX, it + driveY} : null;
	}

	public void setCredit(float right, float bottom) {
		if ((creditX == right) && (footer == bottom)) return;
		creditX = right;
		footer = bottom;
		invalidate();
	}

	@androidx.annotation.VisibleForTesting
	public float creditForTest() {
		return footer;
	}

	/** Bulunulan yeri ortala. */
	public void center(boolean animate) {
		if (Double.isNaN(meLat)) return;
		follow(null);
		driving = false;
		boolean first = !placed;
		placed = true;
		double z = first ? 15 : Math.max(14.2, Math.min(16, cur.zoom));
		pending = () -> {
			to.x = wx(meLon);
			to.y = wy(meLat);
			to.zoom = z;
			to.rot = to.tilt = 0;
			to.fx = aw() / 2f;
			to.fy = ah() / 2f;
		};
		start(animate ? 700 : 0);
	}

	/** Yolları göster ({@code others}: diğer seçenekler, soluk); harita hepsini içine alır. Kenar payları px. */
	public void setRoute(@Nullable YoldaRoute.Plan plan, @Nullable List<YoldaRoute.Plan> others, float l, float t, float r, float b) {
		boolean fresh = (main == null) || (main.plan != plan);
		if (fresh) main = (plan == null) ? null : new Line(plan);
		alts = lines(others);
		driving = false;
		turn = null;
		passed = -1;
		if (fresh) routeAt = SystemClock.uptimeMillis();
		follow(null);
		if (plan != null) {
			double x0 = 1, x1 = 0, y0 = 1, y1 = 0;
			List<Line> all = new ArrayList<>(alts);
			all.add(main);
			for (Line n : all) {
				for (int i = 0; i < n.x.length; i++) {
					x0 = Math.min(x0, n.x[i]);
					x1 = Math.max(x1, n.x[i]);
					y0 = Math.min(y0, n.y[i]);
					y1 = Math.max(y1, n.y[i]);
				}
			}
			fit(x0, y0, x1, y1, l, t, r, b);
		}
		invalidate();
	}

	private static List<Line> lines(@Nullable List<YoldaRoute.Plan> l) {
		List<Line> out = new ArrayList<>();
		if (l != null) for (YoldaRoute.Plan p : l) out.add(new Line(p));
		return out;
	}

	/** Sürerken önerilen yol soluk çizilir (null: kaldır). */
	public void setOffer(@Nullable YoldaRoute.Plan p) {
		if ((p == null) ? alts.isEmpty() : ((alts.size() == 1) && (alts.get(0).plan == p))) return;
		alts = lines((p == null) ? null : List.of(p));
		invalidate();
	}

	/** Dokunulan yerdeki soluk seçenek (yoksa null); {@code x, y} görünümde px. Yalnız kuşbakışı haritada. */
	@Nullable
	private YoldaRoute.Plan altAt(float x, float y) {
		if (driving || (main == null)) return null;
		for (int i = 0; i < tags.size(); i++) {
			float[] r = tags.get(i);
			if ((x > r[0] - 8 * d) && (x < r[2] + 8 * d) && (y > r[1] - 10 * d) && (y < r[3] + 10 * d)) return (tagged.get(i) == main.plan) ? null : tagged.get(i);
		}
		double[] w = world(x, y);
		double px = w[0], py = w[1], r = 26 * d / size(cur.zoom);
		if (near(main, px, py) < r / 2) return null;
		Line best = null;
		for (Line n : alts) {
			double v = near(n, px, py);
			if (v >= r) continue;
			r = v;
			best = n;
		}
		return (best == null) ? null : best.plan;
	}

	/** Önizlemede yolların süre baloncukları: her biri kendi yolunun ötekilerden ayrıldığı yerde (dokununca o yol seçilir). */
	private final List<float[]> tags = new ArrayList<>();
	private final List<YoldaRoute.Plan> tagged = new ArrayList<>();
	private final List<String> texts = new ArrayList<>();
	private final Paint tagInk = new Paint(Paint.ANTI_ALIAS_FLAG), leadInk = new Paint(Paint.ANTI_ALIAS_FLAG);

	/** Baloncuktan yolundaki {@code x, y} noktasına çizginin başı; baloncuk o noktaya {@code near} kadar yakınsa null. */
	@Nullable
	static float[] leader(float[] r, float x, float y, float near) {
		float cx = Math.max(r[0], Math.min(r[2], x)), cy = Math.max(r[1], Math.min(r[3], y));
		if (Math.hypot(x - cx, y - cy) <= near) return null;
		float in = (r[3] - r[1]) / 2; // yuvarlak uçların dışından başlamasın
		return new float[]{Math.max(r[0] + in, Math.min(r[2] - in, x)), (r[1] + r[3]) / 2};
	}

	/** {@code n} yolunun, {@code rest} yollarına en uzak noktası; uçlardan %12 içeride. Uzun yolda seyrek bakılır. */
	private static int apart(Line n, Line main, List<Line> rest) {
		double[] far = {0};
		int best = apart(n, rest, far);
		double size = Math.hypot(n.x[n.x.length - 1] - n.x[0], n.y[n.y.length - 1] - n.y[0]);
		if ((n == main) || (far[0] > size * .02)) return best;
		// başka bir seçenekle neredeyse aynı yol: hiç ayrılmadığı için baloncuk başlangıca yapışıyordu; seçili yoldan ayrıldığı yer
		int own = apart(n, List.of(main), far);
		return (far[0] > 0) ? own : best;
	}

	private static int apart(Line n, List<Line> rest, double[] dist) {
		int len = n.x.length, lo = len * 12 / 100, hi = Math.max(lo + 1, len - lo), step = Math.max(1, (hi - lo) / 48), best = len / 2;
		double far = -1;
		for (int i = lo; i < hi; i += step) {
			double m = gapTo(n, i, rest);
			if (m <= far) continue;
			far = m;
			best = i;
		}
		dist[0] = far;
		return best;
	}

	/** {@code n} yolunun {@code i}. noktasının öbür yollara uzaklığı. */
	private static double gapTo(Line n, int i, List<Line> rest) {
		double m = Double.MAX_VALUE;
		for (Line o : rest) {
			if (o == n) continue;
			int st = Math.max(1, o.x.length / 400);
			for (int k = 0; k < o.x.length; k += st) m = Math.min(m, Math.hypot(n.x[i] - o.x[k], n.y[i] - o.y[k]));
		}
		return m;
	}

	/** Baloncuğun durabileceği noktalar: en ayrık yer, sonra onun iki yanı; öbür yollara yaklaşan nokta alınmaz. */
	private static int[] seats(Line n, int tag, List<Line> rest) {
		int len = n.x.length, lo = len * 12 / 100, k = 1;
		double far = gapTo(n, tag, rest);
		int[] out = new int[11];
		out[0] = tag;
		for (int s = 1; s <= 5; s++) for (int g = -1; g <= 1; g += 2) {
			int i = tag + g * s * Math.max(1, len * 6 / 100);
			if ((i >= lo) && (i < len - lo) && (gapTo(n, i, rest) >= far * .5)) out[k++] = i;
		}
		return java.util.Arrays.copyOf(out, k);
	}

	/** Süre baloncuğunun örtmemesi gerekenler: radarlar, yol çalışmaları, duraklar, hedef, bulunulan yer. */
	private void signBoxes(List<float[]> out) {
		for (YoldaRoute.Cam k : main.plan.cams()) spot(out, wx(k.cam().lon()), wy(k.cam().lat()), 15, 15);
		for (YoldaRoute.Jam j : main.plan.jams()) {
			if (j.why().isEmpty()) continue;
			double[] q = YoldaRoute.at(main.plan, j.from());
			spot(out, wx(q[1]), wy(q[0]), 15, 15);
		}
		for (YoldaRoute.Stop st : main.plan.stops()) spot(out, wx(st.lon()), wy(st.lat()), 15, 38);
		int n = main.x.length - 1;
		spot(out, main.x[n], main.y[n], 17, 44);
		spot(out, main.x[0], main.y[0], 12, 12);
	}

	static boolean hits(List<float[]> taken, float cx, float cy, float w, float h, float gap) {
		for (float[] o : taken) if ((cx - w < o[2] + gap) && (cx + w > o[0] - gap) && (cy - h < o[3] + gap) && (cy + h > o[1] - gap)) return true;
		return false;
	}

	/** Yol seçme kartının ya da düğmelerin arkasında kalan süre baloncuğu sayısı (testler). */
	public int tagsUnderCardsForTest() {
		List<float[]> cards = new ArrayList<>();
		covered(cards);
		int n = 0;
		for (float[] r : tags) if (hits(cards, (r[0] + r[2]) / 2, (r[1] + r[3]) / 2, (r[2] - r[0]) / 2, (r[3] - r[1]) / 2, 0)) n++;
		return n;
	}

	/** Süre baloncuğunun örttüğü radar sayısı (testler). */
	public int hiddenCamsForTest() {
		int n = 0;
		for (YoldaRoute.Cam k : main.plan.cams()) {
			screen(wx(k.cam().lon()), wy(k.cam().lat()));
			if (hits(tags, p2[0], p2[1], 10 * d, 10 * d, 0)) n++;
		}
		return n;
	}

	private void tags(Canvas c) {
		tags.clear();
		tagged.clear();
		texts.clear();
		if (driving || (main == null) || alts.isEmpty() || !spots.isEmpty()) return; // durak ararken iğneler baloncuğun üstüne biniyordu
		List<Line> all = new ArrayList<>(alts);
		all.add(main); // seçili yolunki en üstte
		boolean paid = false, free = false;
		for (Line n : all) {
			paid |= n.plan.paid();
			free |= !n.plan.paid();
		}
		tagInk.setTextSize(15 * d);
		tagInk.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
		tagInk.setTextAlign(Paint.Align.CENTER);
		List<float[]> ends = new ArrayList<>(), full = new ArrayList<>();
		signBoxes(full);
		List<float[]> cards = new ArrayList<>(); // yol seçme kartı ve düğmeler: süre camın arkasından karttaki yazıya karışıyordu
		covered(cards);
		full.addAll(cards);
		float roof = fitTop * .4f, wall = aw(), ground = ah() - Math.max(0, fitBottom - 14 * d);
		for (int i = all.size() - 1; i >= 0; i--) { // yer önce seçili yolun
			Line n = all.get(i);
			if (n.tag < 0) {
				n.tag = apart(n, main, all);
				n.seats = seats(n, n.tag, all);
			}
			int stem = n.tag; // bağlantı çizgisinin ucu: işaretin üstüne düşmeyen ilk nokta
			for (int k : n.seats) {
				screen(n.x[k], n.y[k]);
				if (off(0) || hits(full, p2[0], p2[1], 5 * d, 5 * d, 0)) continue;
				stem = k;
				break;
			}
			screen(n.x[stem], n.y[stem]);
			if (off(0) || inside(cards, p2[0], p2[1], 0)) continue; // yakınlaşınca yolun orası kartın altında: süre kartta yazıyor
			String s = YoldaRoute.time(n.plan.seconds()) + ((paid && free && n.plan.paid()) ? " ₺" : "");
			float w = tagInk.measureText(s) / 2 + 11 * d, h = 14 * d, x = p2[0], y = p2[1];
			float[] at = null;
			for (int k : n.seats) { // kendi yolunun üstünde, radarı ve iğneyi örtmeyen ilk nokta
				screen(n.x[k], n.y[k]);
				float cx = p2[0], cy = p2[1];
				if ((cx - w < 0) || (cx + w > wall) || (cy - h < roof) || (cy + h > ground) || hits(full, cx, cy, w, h, 2 * d)) continue;
				at = new float[]{x = cx, y = cy};
				break;
			}
			if (at == null) at = around(full, x, y, w, h, 2 * d, 10 * d, roof, wall, ground);
			if (at == null) at = clear(tags, x, y, w, h, 4 * d, roof, wall, ground);
			if (hits(cards, at[0], at[1], w, h, 0)) continue;
			float[] box = {at[0] - w, at[1] - h, at[0] + w, at[1] + h};
			tags.add(box);
			full.add(new float[]{box[0] - 2 * d, box[1] - 2 * d, box[2] + 2 * d, box[3] + 2 * d});
			tagged.add(n.plan);
			ends.add(new float[]{x, y});
			texts.add(s);
		}
		for (int i = 0; i < tags.size(); i++) { // yer bulamayıp uzağa kayan baloncuk ince bir çizgiyle kendi yoluna bağlanır
			float[] e = ends.get(i), from = leader(tags.get(i), e[0], e[1], 12 * d);
			if ((from == null) || underNote(tags.get(i))) continue;
			leadInk.setStyle(Paint.Style.STROKE);
			leadInk.setStrokeCap(Paint.Cap.ROUND);
			leadInk.setColor(0xB3000000);
			leadInk.setStrokeWidth(4 * d);
			c.drawLine(from[0], from[1], e[0], e[1], leadInk);
			leadInk.setColor(0xFFF2F4F7);
			leadInk.setStrokeWidth(1.8f * d);
			c.drawLine(from[0], from[1], e[0], e[1], leadInk);
			fill.setColor(0xB3000000);
			c.drawCircle(e[0], e[1], 5 * d, fill);
			fill.setColor(0xFFF2F4F7);
			c.drawCircle(e[0], e[1], 3.6f * d, fill);
		}
		for (int i = 0; i < tags.size(); i++) {
			float[] r = tags.get(i);
			if (underNote(r)) continue; // baloncuğun kenarından yarısı görünüyordu; aynı süre alttaki kartta da yazıyor
			float x = (r[0] + r[2]) / 2, y = (r[1] + r[3]) / 2, w = (r[2] - r[0]) / 2, h = (r[3] - r[1]) / 2;
			String s = texts.get(i);
			boolean on = tagged.get(i) == main.plan;
			fill.setColor(0x59000000);
			c.drawRoundRect(x - w - d, y - h + d, x + w + d, y + h + 2.5f * d, h, h, fill);
			fill.setColor(on ? 0xFFFFFFFF : 0xF02A2F36);
			c.drawRoundRect(x - w, y - h, x + w, y + h, h, h, fill);
			tagInk.setColor(on ? 0xFF14171C : 0xFFF2F4F7);
			c.drawText(s, x, y - (tagInk.ascent() + tagInk.descent()) / 2, tagInk);
		}
	}

	/** Baloncuğun ortası için boş yer: kendi yeri, yoksa çevresi (yakından uzağa); önce açık haritada, olmazsa her yerde. */
	static float[] clear(List<float[]> taken, float x, float y, float w, float h, float gap, float top, float right, float bottom) {
		for (int pass = 0; pass < 2; pass++) for (int ring = 0; ring < 4; ring++) for (int[] s : SIDES) {
			if ((ring == 0) && ((s[0] != 0) || (s[1] != 1))) continue;
			float cx = x + s[0] * ring * (w + gap), cy = y + s[1] * ring * (2 * h + gap + 1);
			if (s[1] == 0) cx = x + s[0] * ring * (2 * w + gap + 1);
			if ((cx - w < 0) || (cx + w > right)) continue;
			if ((pass == 0) && ((cy - h < top) || (cy + h > bottom))) continue;
			if (!hits(taken, cx, cy, w, h, gap)) return new float[]{cx, cy};
		}
		return new float[]{x, y};
	}

	/** {@code x, y} noktasına en yakın boş yer: {@code step} aralıklı halkalarla her yönde, yalnız açık haritada; yoksa null. */
	@Nullable
	static float[] around(List<float[]> taken, float x, float y, float w, float h, float gap, float step, float top, float right, float bottom) {
		for (int ring = 1; ring <= 16; ring++) for (int i = 0; i < 24; i++) {
			double a = Math.PI * i / 12;
			float cx = x + (float) Math.cos(a) * ring * step, cy = y + (float) Math.sin(a) * ring * step;
			if ((cx - w < 0) || (cx + w > right) || (cy - h < top) || (cy + h > bottom)) continue;
			if (!hits(taken, cx, cy, w, h, gap)) return new float[]{cx, cy};
		}
		return null;
	}

	private static final int[][] SIDES = {{0, 1}, {0, -1}, {1, 0}, {-1, 0}, {1, 1}, {-1, 1}, {1, -1}, {-1, -1}};
	private float fitTop, fitBottom, fitMin = 80;

	/** Sığdırılan alan bundan (dp) alçak sayılmaz; küçük kart haritasında daha az, yoksa alttaki yer kaynak yazısına değiyor. */
	public void setFitMin(float dp) {
		fitMin = dp;
	}

	/** Süre baloncukları: {sol, üst, sağ, alt} (testler). */
	public List<float[]> tagsForTest() {
		return tags;
	}

	private static double near(Line n, double x, double y) {
		double m = Double.MAX_VALUE;
		for (int i = 0; i < n.x.length - 1; i++) {
			double dx = n.x[i + 1] - n.x[i], dy = n.y[i + 1] - n.y[i], l = dx * dx + dy * dy;
			double t = (l == 0) ? 0 : Math.max(0, Math.min(1, ((x - n.x[i]) * dx + (y - n.y[i]) * dy) / l));
			m = Math.min(m, Math.hypot(x - n.x[i] - dx * t, y - n.y[i] - dy * t));
		}
		return m;
	}

	/** Yerleri göster ve yakındakileri (bulunulan yerle) içine al. */
	/** Tek yer gösterilirken bulunulan yer de sığdırılsın mı: derece olarak en çok bu kadar uzaksa. */
	private double reach = .35;

	public void setReach(double deg) {
		reach = deg;
	}

	public void setSpots(List<YoldaNearby.Spot> list, @Nullable Drawable icon, float l, float t, float r, float b) {
		spots = list;
		spotIcon = icon;
		chosen = null;
		if (!list.isEmpty()) {
			boolean me = !Double.isNaN(meLat) // çok uzaktaki tek yer (ör. başka şehirdeki park): ikisini sığdırınca harita boş deniz oluyordu
					&& ((list.size() > 1) || (Math.hypot(list.get(0).lat() - meLat, list.get(0).lon() - meLon) < reach));
			double x0 = me ? wx(meLon) : 1, x1 = me ? x0 : 0, y0 = me ? wy(meLat) : 1, y1 = me ? y0 : 0;
			for (int i = 0; i < Math.min(8, list.size()); i++) {
				double x = wx(list.get(i).lon()), y = wy(list.get(i).lat());
				x0 = Math.min(x0, x);
				x1 = Math.max(x1, x);
				y0 = Math.min(y0, y);
				y1 = Math.max(y1, y);
			}
			follow(null);
			fit(x0, y0, x1, y1, l, t, r, b);
		}
		invalidate();
	}

	/** Sürerken yol üstündeki yerler: harita aracı izlemeyi sürdürür. */
	public void setAhead(List<YoldaNearby.Spot> list, @Nullable Drawable icon) {
		spots = list;
		spotIcon = icon;
		chosen = null;
		invalidate();
	}

	/** İndirilen haritaların sınırları {enlem, boylam, km, seçili mi}. */
	@Nullable
	private List<double[]> rings;

	/** {@code look}: seçilen (yoksa bütün) bölgeler ekrana sığdırılır. */
	public void setRings(@Nullable List<double[]> list, boolean look, float l, float t, float r, float b) {
		boolean same = (list != null) && (rings != null) && (list.size() == rings.size());
		if (same) for (int i = 0; i < list.size(); i++) same &= java.util.Arrays.equals(list.get(i), rings.get(i));
		if (same || ((list == null) && (rings == null))) return;
		rings = list;
		invalidate();
		if (!look || (list == null) || list.isEmpty()) return;
		double x0 = 1, y0 = 1, x1 = 0, y1 = 0;
		boolean one = list.get(list.size() - 1)[3] > 0;
		for (double[] a : list) {
			if (one && (a[3] <= 0)) continue;
			double x = wx(a[1]), y = wy(a[0]), k = a[2] / (40_075.016 * Math.cos(Math.toRadians(a[0])));
			x0 = Math.min(x0, x - k);
			x1 = Math.max(x1, x + k);
			y0 = Math.min(y0, y - k);
			y1 = Math.max(y1, y + k);
		}
		follow(null);
		fit(x0, y0, x1, y1, l, t, r, b);
	}

	private void rings(Canvas c) {
		if (rings == null) return;
		double s = size(cur.zoom);
		for (double[] a : rings) {
			float x = (float) ((wx(a[1]) - cur.x) * s), y = (float) ((wy(a[0]) - cur.y) * s), r = (float) (a[2] / (40_075.016 * Math.cos(Math.toRadians(a[0]))) * s);
			boolean pick = a[3] > 0;
			fill.setColor(YoldaStyle.alpha(accent, pick ? .16f : .09f));
			c.drawCircle(x, y, r, fill);
			line.setColor(pick ? light : YoldaStyle.alpha(accent, .6f));
			line.setStrokeWidth((pick ? 3 : 2) * d);
			c.drawCircle(x, y, r, line);
		}
	}

	private boolean picking;
	/** Bu karede çizilen trafik karesi sayısı (sürüşte sınırlı). */
	private int flows;

	/** Haritadan yer seçiliyor: her dokunuş bir yer bildirir (ada dokununca onu, boşluğa dokununca o noktayı). */
	public void setPicking(boolean on) {
		picking = on;
	}

	/** Ev, İş, park yeri: sürüş dışında haritada durur. */
	public void setMarks(List<Mark> l) {
		marks = l;
		invalidate();
	}

	public void choose(@Nullable YoldaNearby.Spot s) {
		chosen = s;
		invalidate();
	}

	private void fit(double x0, double y0, double x1, double y1, float l, float t, float r, float b) {
		placed = true;
		fitTop = t;
		fitBottom = b;
		pending = () -> {
			float w = Math.max(Math.min(80 * d, aw() * .5f), aw() - l - r), h = Math.max(Math.min(fitMin * d, ah() * .4f), ah() - t - b);
			double z = Math.log(Math.min(w / Math.max(1e-7, x1 - x0), h / Math.max(1e-7, y1 - y0)) / tp) / Math.log(2);
			to.zoom = Math.max(4, Math.min(16.5, z));
			to.x = (x0 + x1) / 2;
			to.y = (y0 + y1) / 2;
			to.rot = to.tilt = 0;
			to.fx = l + w / 2;
			to.fy = t + h / 2;
		};
		start(900);
	}

	/** Sürüş: harita araçla birlikte akar, öne eğilir. */
	public void drive(YoldaRoute.Plan plan, Follow f) {
		if ((main == null) || (main.plan != plan)) main = new Line(plan);
		alts = new ArrayList<>();
		spots = new ArrayList<>();
		chosen = null;
		driving = true;
		placed = true;
		follow = f;
		if (!following) driveRot = Double.NaN;
		following = true;
		pending = null;
		land();
	}

	/** Sürerken kalan yolun tamamı kuşbakışı; araca dönüş elle kaydırmadaki gibi. Kenar payları px. */
	public void rest(float l, float t, float r, float b) {
		if (!driving || (main == null)) return;
		hold();
		double[] m = Double.isNaN(meLat) ? YoldaRoute.at(main.plan, (int) passed) : new double[]{meLat, meLon};
		double x0 = wx(m[1]), x1 = x0, y0 = wy(m[0]), y1 = y0;
		int[] cum = main.plan.cum();
		for (int i = 0; i < main.x.length; i++) {
			if ((cum[i] < passed) && (i < main.x.length - 1)) continue;
			x0 = Math.min(x0, main.x[i]);
			x1 = Math.max(x1, main.x[i]);
			y0 = Math.min(y0, main.y[i]);
			y1 = Math.max(y1, main.y[i]);
		}
		fit(x0, y0, x1, y1, l, t, r, b);
	}

	/** Bir yerin ekrandaki noktası (test). */
	public float[] onScreen(double la, double lo) {
		screen(wx(lo), wy(la));
		return new float[]{p2[0], p2[1]};
	}

	/** Rota bilinmeden sürüş (tarifi Google Haritalar veriyor): harita araçla akar, yol çizgisi yok. */
	public void roam(Follow f) {
		main = null;
		alts = new ArrayList<>();
		turn = null;
		spots = new ArrayList<>();
		chosen = null;
		driving = true;
		placed = true;
		follow = f;
		if (!following) driveRot = Double.NaN;
		following = true;
		pending = null;
		land();
	}

	/** Yola çıkış: kamera yolun üstünden aracın arkasına iner. */
	private void land() {
		start(YoldaMotion.still() ? 1 : LAND_MS);
		way = ARC;
		goAt = animAt;
	}

	/** Sürüş sürerken yol değiştiyse (yeniden hesaplandı) yenisini al. */
	public void drive(YoldaRoute.Plan plan) {
		if ((main == null) || (main.plan != plan)) main = new Line(plan);
		invalidate();
	}

	/** Sıradaki dönüş (yolun üstüne ok çizilir). */
	public void setTurn(@Nullable YoldaRoute.Step s) {
		turn = s;
	}

	/** Yola çıkmadan bir dönüşe yakından bak: çevresi ortaya gelir, dönüşün oku çizilir. */
	public void peek(YoldaRoute.Step s, float l, float t, float r, float b) {
		if ((main == null) || driving) return;
		double[] e = YoldaRoute.at(main.plan, s.at());
		double x = wx(e[1]), y = wy(e[0]), g = 130 / (40_075_016d * Math.cos(Math.toRadians(e[0])));
		turn = s;
		fit(x - g, y - g, x + g, y + g, l, t, r, b);
	}

	/** Harita aracı izliyor mu (kullanıcı eline almadı). */
	public boolean isFollowing() {
		return following;
	}

	private void follow(@Nullable Follow f) {
		follow = f;
		following = (f != null);
	}

	/** Yolların canlı trafik renkleri (yalnız kullanıcının TomTom anahtarı varsa görünür). */
	public void setTraffic(boolean on) {
		if (flow == on) return;
		flow = on;
		invalidate();
	}

	/** Yakınlaş (+1) / uzaklaş (-1). */
	public void zoom(int by) {
		hold();
		zoomBy(by, cur.fx, cur.fy);
	}

	private void zoomBy(double by, float sx, float sy) {
		double[] w = world(sx, sy);
		double z = cur.zoom, x = cur.x, y = cur.y;
		cur.zoom = clampZoom(z + by);
		anchor(sx, sy, w);
		to.set(cur);
		cur.zoom = z;
		cur.x = x;
		cur.y = y;
		start(260);
		scaleAt = animAt + 260;
	}

	/** Kullanıcı eline aldı: süren hareket durur, araç izlenmez. */
	private void hold() {
		place();
		if ((animMs > 0) && !following && (pending != null) && (to.tilt == 0) && (cur.tilt > 0) && (from.tilt < 57)) cur.rot = cur.tilt = 0; // açılış yarıda kesildi: harita yan yatık kalmasın
		animMs = 0;
		rise = false;
		slideX = slideY = 0;
		pending = null;
		following = false;
		placed = true;
		to.set(cur);
		events.onUserMove();
	}

	private void start(long ms) {
		from.set(cur);
		slideX = slideY = 0;
		animAt = SystemClock.uptimeMillis();
		way = 0;
		animMs = YoldaMotion.motionOn() ? Math.max(1, ms) : 1;
		invalidate();
	}

	private void place() {
		if (aw() <= 0) return;
		boolean first = (cur.fx == 0);
		if (pending != null) pending.run();
		if (!first) return;
		if (pending != null) { // ilk yerleşme: kayarak değil doğrudan
			cur.set(to);
			from.set(to);
		} else {
			cur.fx = from.fx = aw() / 2f;
			cur.fy = from.fy = ah() / 2f;
		}
	}

	/** Alanın ölçüsü değişti (ekran döndü, sütun gizlendi): bakılan yer alanın ortasında kalır. */
	private void area() {
		int w = aw(), h = ah();
		if ((w == areaW) && (h == areaH)) return;
		if ((areaW > 0) && !following && (pending == null)) {
			cur.fx += (w - areaW) / 2f;
			cur.fy += (h - areaH) / 2f;
			to.set(cur);
		}
		areaW = w;
		areaH = h;
	}

	@Override
	protected void onAttachedToWindow() {
		super.onAttachedToWindow();
		YoldaMapTiles.addListener(loaded);
	}

	@Override
	protected void onDetachedFromWindow() {
		YoldaMapTiles.removeListener(loaded);
		YoldaMapTiles.release();
		super.onDetachedFromWindow();
	}

	@SuppressLint("ClickableViewAccessibility")
	@Override
	public boolean onTouchEvent(MotionEvent e) {
		if (still) return false;
		e.offsetLocation(-il, -it);
		try {
			return touch(e);
		} finally {
			e.offsetLocation(il, it);
		}
	}

	private boolean touch(MotionEvent e) {
		if ((e.getActionMasked() == MotionEvent.ACTION_DOWN) && (getParent() != null)) getParent().requestDisallowInterceptTouchEvent(true);
		if (e.getActionMasked() == MotionEvent.ACTION_DOWN) {
			slideX = slideY = 0; // akan harita parmağın altında durur
			hurry();
			tap.setIsLongpressEnabled(true);
		}
		fingers.touch(e);
		tap.onTouchEvent(e);
		return true;
	}

	/** Bırakılan haritanın hızı (px/sn); 0: akmıyor. */
	private float slideX, slideY;
	/** Tek parmakla yakınlaştırma: başladığı yer ve yakınlık (NaN: henüz sürüklenmedi). */
	private float oneY;
	private double oneZoom = Double.NaN;

	private void zoomTo(double z, float sx, float sy) {
		double[] w = world(sx, sy);
		cur.zoom = clampZoom(z);
		anchor(sx, sy, w);
		scaleAt = SystemClock.uptimeMillis();
		invalidate();
	}

	/** Kuzey yukarı, kuş bakışı. */
	private void north() {
		YoldaStyle.haptic(this);
		hold();
		to.rot = to.tilt = 0;
		start(380);
	}

	/**
	 * İki parmak: aç / kapa yakınlaşır, çevir döner, birlikte yukarı / aşağı kaydır eğilir, iki parmakla kısa dokunuş
	 * uzaklaşır. Dönme ancak belirgin bir çevirmeyle başlar: yakınlaştırırken harita kendiliğinden yan yatmasın.
	 */
	private final class Fingers {
		private static final int NONE = 0, WAIT = 1, FREE = 2, TILT = 3;
		private static final float TURN = 11, MAX_TILT = 58;
		private int mode;
		private boolean turning;
		private long since, endAt;
		private float x, y, span, angle, turned, y0, y1, x0s, y0s, span0;

		/** İki parmak sürüyor ya da yeni kalktı: kalan parmağın kıpırtısı haritayı sıçratmasın. */
		boolean busy() {
			return (mode != NONE) || (SystemClock.uptimeMillis() - endAt < 180);
		}

		private void read(MotionEvent e) {
			float dx = e.getX(1) - e.getX(0), dy = e.getY(1) - e.getY(0);
			x = (e.getX(0) + e.getX(1)) / 2;
			y = (e.getY(0) + e.getY(1)) / 2;
			span = Math.max(1, (float) Math.hypot(dx, dy));
			angle = (float) Math.toDegrees(Math.atan2(dy, dx));
		}

		void touch(MotionEvent e) {
			switch (e.getActionMasked()) {
				case MotionEvent.ACTION_POINTER_DOWN -> {
					if (e.getPointerCount() != 2) {
						mode = NONE; // üç parmak: harita durur
						return;
					}
					read(e);
					mode = WAIT;
					turning = false;
					turned = 0;
					since = e.getEventTime();
					y0 = e.getY(0);
					y1 = e.getY(1);
					x0s = x;
					y0s = y;
					span0 = span;
				}
				case MotionEvent.ACTION_MOVE -> {
					if ((mode != NONE) && (e.getPointerCount() == 2)) move(e);
				}
				case MotionEvent.ACTION_POINTER_UP -> {
					if ((mode == WAIT) && (e.getEventTime() - since < 260)) {
						hold();
						zoomBy(-1, x, y);
					}
					end();
				}
				case MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
					if (mode != NONE) end();
				}
			}
		}

		private void end() {
			if (mode != NONE) endAt = SystemClock.uptimeMillis();
			mode = NONE;
		}

		private void move(MotionEvent e) {
			float ox = x, oy = y, os = span, oa = angle;
			read(e);
			float da = ((angle - oa) % 360 + 540) % 360 - 180;
			if (mode == WAIT) {
				turned += da;
				float a = e.getY(0) - y0, b = e.getY(1) - y1;
				boolean level = Math.abs(e.getX(1) - e.getX(0)) > Math.abs(e.getY(1) - e.getY(0)) * 1.2f, grew = Math.abs(span - span0) > 12 * d;
				if (level && !grew && (a * b > 0) && (Math.min(Math.abs(a), Math.abs(b)) > 12 * d)) mode = TILT;
				else if (grew || (Math.abs(turned) > TURN) || (Math.hypot(x - x0s, y - y0s) > 26 * d)) {
					mode = FREE;
					turning = Math.abs(turned) > TURN;
				} else return;
				hold();
				return;
			}
			if (mode == TILT) {
				cur.tilt = Math.max(0, Math.min(MAX_TILT, cur.tilt - (y - oy) / d * .32f));
				invalidate();
				return;
			}
			if (!turning) {
				turned += da;
				if (Math.abs(turned) > TURN) turning = true;
				da = 0;
			}
			double[] w = world(ox, oy);
			if (span != os) scaleAt = SystemClock.uptimeMillis();
			cur.zoom = clampZoom(cur.zoom + Math.log(span / os) / Math.log(2));
			cur.rot = ((cur.rot - da) % 360 + 540) % 360 - 180;
			anchor(x, y, w);
			invalidate();
		}
	}

	/** Bakış (test): enlem, boylam, yakınlık, dönüş, eğim. */
	public double[] eye() {
		return new double[]{lat(cur.y), lon(cur.x), cur.zoom, cur.rot, cur.tilt};
	}

	/** Pusulanın yeri (test); görünmüyorsa null. */
	@Nullable
	public float[] compassAt() {
		return Float.isNaN(compassX) ? null : new float[]{compassX, compassY};
	}

	// ---- çizim ----

	/** Kamerayı ilerletir. @return bir şey kıpırdıyor mu. */
	private boolean advance(long now) {
		float dt = Math.min(.1f, (lastFrame == 0) ? .016f : (now - lastFrame) / 1000f);
		lastFrame = now;
		area();
		place();
		boolean move = false;
		double[] f = (follow != null) ? follow.at(now) : null;
		if (f != null) {
			meLat = f[0];
			meLon = f[1];
			meHead = f[2];
			passed = f[3];
			move = f[4] > .3;
		}
		if (following && (f != null)) {
			if (Double.isNaN(driveRot)) driveRot = f[2];
			double diff = ((f[2] - driveRot) % 360 + 540) % 360 - 180;
			driveRot += diff * (1 - Math.exp(-dt * 2.6));
			double want = 17.1 - Math.max(0, Math.min(1.7, (f[4] - 9) * .062)); // hızlıyken daha uzağı göster
			if ((turn != null) && (turn.at() - f[3] < 160)) want = Math.max(want, 17);
			driveZoom += (want - driveZoom) * (1 - Math.exp(-dt * .9));
			to.x = wx(meLon);
			to.y = wy(meLat);
			to.zoom = driveZoom;
			to.rot = (look3 == 2) ? 0 : (float) driveRot;
			to.tilt = (look3 == 0) ? 48 : 0;
			int h = ah(); // araç açık panelin ve kartın altında kalmaz, boş yere kayar
			float fx = (coverLeft + aw() - creditX) / 2f, fy = (footer > h * .3f) ? Math.max(h * .3f, h - footer - 26 * d) : h * ((look3 == 2) ? .56f : (coverLeft > 0) ? .62f : .74f);
			fy = clampCar(fy, h, roof, floor, 30 * d); // kareye yakın ekranda ok ses düğmesinin altında kalıyordu
			if (Float.isNaN(driveX)) {
				driveX = fx;
				driveY = fy;
			}
			float ease = 1 - (float) Math.exp(-dt * 5);
			driveX += (fx - driveX) * ease;
			driveY += (fy - driveY) * ease;
			to.fx = driveX;
			to.fy = driveY;
			move |= (Math.abs(fx - driveX) > 1) || (Math.abs(fy - driveY) > 1);
			move |= (Math.abs(diff) > .4) || (Math.abs(want - driveZoom) > .02);
		}
		if (rise && (!following || (f != null))) lift();
		if (animMs > 0) {
			float p = Math.min(1, (now - animAt) / (float) animMs), e = 1 - (float) Math.pow(1 - p, 3);
			if (way == ARC) e = (p < .5f) ? (4 * p * p * p) : (1 - (float) Math.pow(2 - 2 * p, 3) / 2);
			if (p < 1) {
				cur.zoom = from.zoom + (to.zoom - from.zoom) * e;
				double g = near(from.zoom, to.zoom, cur.zoom, e);
				cur.x = from.x + (to.x - from.x) * g;
				cur.y = from.y + (to.y - from.y) * g;
				cur.rot = from.rot + (((to.rot - from.rot) % 360 + 540) % 360 - 180) * e;
				cur.tilt = from.tilt + (to.tilt - from.tilt) * e;
				cur.fx = from.fx + (to.fx - from.fx) * e;
				cur.fy = from.fy + (to.fy - from.fy) * e;
			} else {
				animMs = 0;
				cur.set(to);
				pending = null;
			}
			return true;
		}
		if ((slideX != 0) || (slideY != 0)) {
			double[] w = world(cur.fx, cur.fy);
			anchor(cur.fx + slideX * dt, cur.fy + slideY * dt, w);
			float k = (float) Math.exp(-dt * 3.4);
			slideX *= k;
			slideY *= k;
			if (Math.hypot(slideX, slideY) < 24 * d) slideX = slideY = 0;
			to.set(cur);
			return true;
		}
		if (following && (f != null)) cur.set(to);
		return move;
	}

	/**
	 * Yakınlık değişirken ortadaki yerin payı: haritadaki uzaklık her kademede ikiye katlandığı için pay da öyle ilerler;
	 * düz ilerleyince uzak hedefe inerken yol ekranın dışından geçiyordu.
	 */
	static double near(double z0, double z1, double z, double e) {
		if (Math.abs(z1 - z0) < .01) return e;
		double a = Math.pow(2, -z0);
		return (Math.pow(2, -z) - a) / (Math.pow(2, -z1) - a);
	}

	private boolean blocksOff;
	/** Binaların çizim hatası (testler bakar). */
	@Nullable
	static volatile RuntimeException blockFault;

	@Nullable
	public static RuntimeException blockFault() {
		return blockFault;
	}

	@Override
	protected void onDraw(@NonNull Canvas c) {
		int w = aw(), h = ah();
		if ((w <= 0) || (h <= 0)) return;
		long now = SystemClock.uptimeMillis();
		boolean move = advance(now);
		float k = (openAt == 0) ? 1 : Math.min(1, (now - openAt) / (float) OPEN_MS);
		if (k >= 1) openAt = 0;
		c.save();
		if (k < 1) c.saveLayer(0, 0, getWidth(), getHeight(), null);
		c.translate(il, it);
		c.drawColor(bg);
		matrix();
		c.save();
		c.concat(m);
		boolean fade = tiles(c, w, h, now);
		c.restore();
		if (tall && !blocksOff) try {
			fade |= blocks.draw(c, v3, sources, now);
		} catch (RuntimeException ex) { // süs katmanı: hatası yol tarifini düşürmesin
			blocksOff = true;
			blockFault = ex;
			me.aap.fermata.ui.fragment.YoldaLog.add("Harita: binalar çizilemedi, kapatıldı: " + ex);
		}
		c.save();
		c.concat(m);
		rings(c);
		boolean grow = routes(c, now);
		c.restore();
		if (full) fade |= labels.draw(c, v3, sources, driving, still, coverHash(), this::reserve, now);
		haze(c, w, h);
		pins(c);
		credit(c, w, h);
		if (!still && (events != null)) {
			compass(c, w, h);
			fade |= scale(c, w, now);
			note(c, now);
		}
		if (k < 1) {
			spread(c, w, h, k);
			c.restore();
		}
		c.restore();
		if (grow || (k < 1) || (animMs > 0) || (slideX != 0) || (slideY != 0)) postInvalidateOnAnimation();
		else if (move || fade) postInvalidateDelayed(YoldaMotion.motionOn() ? YoldaMotion.pause(24) : 400);
		else lastFrame = 0;
	}

	/** Haritanın açılan kısmı: yumuşak kenarlı, giderek büyüyen oval. */
	private void spread(Canvas c, int w, int h, float k) {
		float x = Float.isNaN(openX) ? cur.fx : openX, y = Float.isNaN(openX) ? cur.fy : openY;
		float rx = Math.max(x + il, w + ir - x), ry = Math.max(y + it, h + ib - y), e = (k < .5f) ? (4 * k * k * k) : (1 - (float) Math.pow(2 - 2 * k, 3) / 2);
		tm.setScale(Math.max(1, rx * 2.05f * e), Math.max(1, ry * 2.05f * e)); // köşeler de solma payının içinde kalır
		tm.postTranslate(x, y);
		spread.setLocalMatrix(tm);
		mask.setShader(spread);
		mask.setXfermode(new android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.DST_IN));
		c.drawRect(-il, -it, w + ir, h + ib, mask);
	}

	private float min(int o) {
		return Math.min(Math.min(q[o], q[o + 2]), Math.min(q[o + 4], q[o + 6]));
	}

	private float max(int o) {
		return Math.max(Math.max(q[o], q[o + 2]), Math.max(q[o + 4], q[o + 6]));
	}

	private void quad(float l, float t, float r, float b) {
		q[0] = q[6] = l;
		q[2] = q[4] = r;
		q[1] = q[3] = t;
		q[5] = q[7] = b;
	}

	/**
	 * Kareler: uzaktakiler daha az ayrıntılı (büyük) kareden çizilir, yakındakiler bölünür. Eğik bakışta ufka doğru
	 * yüzlerce küçük kare gerekmez.
	 */
	private boolean tiles(Canvas c, int w, int h, long now) {
		quad(-il, -it, w + ir, h + ib);
		inv.mapPoints(q);
		view.set(min(0), min(1), max(0), max(1));
		int top = (int) Math.max(2, Math.min(YoldaMapTiles.MAX_Z, Math.floor(cur.zoom + .5))), z = Math.max(2, top - ((cur.tilt > 10) ? 4 : 1));
		double s = size(cur.zoom);
		order.clear();
		sources.clear();
		seen.clear();
		fading = false;
		full = YoldaMapTiles.vector();
		budget = 90;
		flowShown = 0;
		flows = cells = held = srcCells = srcHeld = 0;
		int n, x0, x1, y0, y1;
		while (true) {
			n = 1 << z;
			double ts = s / n;
			x0 = (int) Math.floor((cur.x * s + view.left) / ts);
			x1 = (int) Math.floor((cur.x * s + view.right) / ts);
			y0 = Math.max(0, (int) Math.floor((cur.y * s + view.top) / ts));
			y1 = Math.min(n - 1, (int) Math.floor((cur.y * s + view.bottom) / ts));
			if (((long) (x1 - x0 + 1) * (y1 - y0 + 1) <= 36) || (z <= 2)) break;
			z--;
		}
		boolean fl = flow && YoldaMapTiles.flow(getContext());
		for (int y = y0; y <= y1; y++) for (int x = x0; x <= x1; x++) cell(c, z, x, y, top, w, h, s, now, fl);
		tile.setAlpha(255);
		if (!order.isEmpty()) {
			order.sort((a, b) -> Double.compare(a[0], b[0])); // aracın / ortanın yakını önce
			missing.clear();
			int one = look.px * look.px * 2, room = YoldaMapTiles.room(cells * one) - held; // ekrandakiler atılmadan sığacak kadarı istenir
			int srcOne = sources.isEmpty() ? (300 << 10) : (srcHeld / sources.size()), srcRoom = YoldaMapTiles.sourceRoom(srcCells * srcOne) - srcHeld;
			for (double[] o : order) {
				long kind = (long) o[4];
				if (kind == YoldaMapTiles.SOURCE) {
					if ((srcRoom -= srcOne) < 0) continue;
				} else if (kind != YoldaMapTiles.FLOW) {
					if ((room -= one) < 0) continue;
				}
				missing.add(kind | YoldaMapTiles.key((int) o[1], (int) o[2], (int) o[3]));
			}
			YoldaMapTiles.want(getContext(), missing);
		}
		return fading;
	}

	private void cell(Canvas c, int z, int x, int y, int top, int w, int h, double s, long now, boolean fl) {
		int n = 1 << z;
		double ts = s / n;
		float l = (float) (x * ts - cur.x * s), t = (float) (y * ts - cur.y * s), r = (float) (l + ts), b = (float) (t + ts);
		boolean behind = false; // köşesi kameranın arkasında: ekrandaki yeri hesaplanamaz, bölünür
		for (int i = 0; i < 4; i++) {
			if (v3.at((x + (((i == 1) || (i == 2)) ? 1 : 0)) / (double) n, (y + ((i > 1) ? 1 : 0)) / (double) n, 0)) {
				q[i * 2] = v3.x;
				q[i * 2 + 1] = v3.y;
			} else behind = true;
		}
		float sl = 0, st = 0, sr = 0, sb = 0;
		if (!behind) {
			sl = min(0);
			sr = max(0);
			st = min(1);
			sb = max(1);
			if ((sr < -il) || (sl > w + ir) || (sb < -it) || (st > h + ib)) return;
		}
		double edge = 0;
		if (!behind) for (int i = 0; i < 4; i++) {
			int j = (i + 1) % 4;
			edge = Math.max(edge, Math.hypot(q[j * 2] - q[i * 2], q[j * 2 + 1] - q[i * 2 + 1]));
		}
		if ((z < top) && (behind || (edge > tp * 1.45f))) {
			for (int i = 0; i < 4; i++) cell(c, z + 1, x * 2 + (i & 1), y * 2 + (i >> 1), top, w, h, s, now, fl);
			return;
		}
		if (behind || (budget-- <= 0)) return;
		int xx = Math.floorMod(x, n);
		double far = Math.hypot((sl + sr) / 2 - cur.fx, (st + sb) / 2 - cur.fy);
		long k = look.key | YoldaMapTiles.key(z, xx, y);
		YoldaMapTiles.Tile a = YoldaMapTiles.get(k);
		if ((a != null) && a.raster && full) a = null; // veri yeniden geliyor: hazır resmin yerine çizilsin
		rf.set(l - .7f, t - .7f, r + .7f, b + .7f);
		boolean motion = YoldaMotion.motionOn();
		cells++;
		if (a != null) held += a.bmp.getAllocationByteCount();
		int alpha = (a == null) ? 0 : (!motion || a.back) ? 255 : (int) Math.min(255, 40 + (now - a.at) * 1.1f);
		if (alpha < 255) parent(c, z, xx, y);
		if (a == null) order.add(new double[]{far, z, xx, y, look.key});
		else {
			fading |= alpha < 255;
			Paint p = a.raster ? tile : plain;
			p.setAlpha(alpha);
			c.drawBitmap(a.bmp, null, rf, p);
		}
		if (full && !(still && !credit)) { // yazıların verisi (simge boyundaki haritada yazı yok)
			int up = Math.max(0, z - YoldaVector.MAX_Z);
			long sk = YoldaMapTiles.key(z - up, xx >> up, y >> up);
			if (seen.add(sk)) {
				YoldaVector.Tile v = YoldaMapTiles.source(z - up, xx >> up, y >> up);
				srcCells++;
				if (v != null) {
					srcHeld += v.bytes + 256;
					sources.add(new YoldaMapLabels.Source(v, z - up, x >> up, y >> up));
				}
				else order.add(new double[]{far + 1e5, z - up, xx >> up, y >> up, YoldaMapTiles.SOURCE});
			}
		}
		if (!flow || (z < 6)) return;
		long now2 = now - YoldaMapTiles.FLOW_KEEP;
		YoldaMapTiles.Tile f = YoldaMapTiles.get(YoldaMapTiles.FLOW | YoldaMapTiles.key(z, xx, y));
		if ((f != null) && (f.at < now2)) f = null; // çok eski trafik yanıltır
		// yeni istek: anahtar varsa ve (sürerken) yalnız yakındaki yollar; gelmiş olan her durumda çizilir, yoksa renkler yanıp sönüyordu
		if (fl && ((f == null) || (now - f.at > YoldaMapTiles.FLOW_FRESH)) && (!driving || ((far <= Math.max(w, h) * .75) && (flows++ < 14))))
			order.add(new double[]{1e6 + far, z, xx, y, YoldaMapTiles.FLOW}); // önce haritanın kendisi
		rf.set(l, t, r, b);
		if (f != null) {
			c.drawBitmap(f.bmp, null, rf, flowPaint);
			flowShown++;
			return;
		}
		for (int up = 1; (up <= 3) && (z - up >= 6); up++) { // yakınlaşınca yenisi gelene dek eldekinin o parçası
			f = YoldaMapTiles.get(YoldaMapTiles.FLOW | YoldaMapTiles.key(z - up, xx >> up, y >> up));
			if ((f == null) || (f.at < now2)) continue;
			int s2 = f.bmp.getWidth() >> up, mask = (1 << up) - 1;
			src.set((xx & mask) * s2, (y & mask) * s2, ((xx & mask) + 1) * s2, ((y & mask) + 1) * s2);
			c.drawBitmap(f.bmp, src, rf, flowPaint);
			flowShown++;
			return;
		}
	}

	/** Kare gelene dek daha uzak yakınlıktaki karenin o parçası (boş kare görünmesin). */
	private void parent(Canvas c, int z, int x, int y) {
		for (int up = 1; (up <= 4) && (z - up >= 2); up++) {
			YoldaMapTiles.Tile p = YoldaMapTiles.get(look.key | YoldaMapTiles.key(z - up, x >> up, y >> up));
			if (p == null) continue;
			int s = p.bmp.getWidth() >> up, mask = (1 << up) - 1;
			src.set((x & mask) * s, (y & mask) * s, ((x & mask) + 1) * s, ((y & mask) + 1) * s);
			Paint q = p.raster ? tile : plain;
			q.setAlpha(255);
			c.drawBitmap(p.bmp, src, rf, q);
			return;
		}
	}

	/**
	 * Yolun iki metre arasındaki parçası (kameranın ortasına göre px) {@link #path}'e; sık noktalar atlanır, ekranın dışı
	 * kırpılır: yakınlaşınca on binlerce px'e uzayan çizgiyi ekran kartı hiç çizmiyordu (kullanıcı bildirdi, 28 Ara).
	 */
	private void trace(Line n, double a, double b) {
		path.rewind();
		int[] cum = n.plan.cum();
		double s = size(cur.zoom), lx = 0, ly = 0;
		boolean on = false;
		pen = false;
		for (int i = 0; i < cum.length - 1; i++) {
			if (cum[i + 1] < a) continue;
			if (cum[i] > b) break;
			double len = Math.max(1, cum[i + 1] - cum[i]), t0 = Math.max(0, (a - cum[i]) / len), t1 = Math.min(1, (b - cum[i]) / len);
			if (!on) {
				lx = (n.x[i] + (n.x[i + 1] - n.x[i]) * t0 - cur.x) * s;
				ly = (n.y[i] + (n.y[i + 1] - n.y[i]) * t0 - cur.y) * s;
				on = true;
			}
			double x = (n.x[i] + (n.x[i + 1] - n.x[i]) * t1 - cur.x) * s, y = (n.y[i] + (n.y[i + 1] - n.y[i]) * t1 - cur.y) * s;
			boolean last = (i == cum.length - 2) || (t1 < 1);
			if (!last && (Math.abs(x - lx) + Math.abs(y - ly) < 3)) continue;
			segment(lx, ly, x, y);
			lx = x;
			ly = y;
		}
	}

	/** Son parça görünen alanın içinde bitti: çizgi kesilmeden sürer. */
	private boolean pen;
	private double cut0, cut1;

	/** Parçanın görünen (ve kameranın önünde kalan) bölümünü {@link #path}'e ekler. */
	private void segment(double x0, double y0, double x1, double y1) {
		double g = 48 * d, dx = x1 - x0, dy = y1 - y0;
		cut0 = 0;
		cut1 = 1;
		boolean in = cut(-dx, x0 - (view.left - g)) && cut(dx, view.right + g - x0) && cut(-dy, y0 - (view.top - g)) && cut(dy, view.bottom + g - y0)
				&& cut((dx * v3.sin + dy * v3.cos) * v3.ts, v3.dist * .86 - (x0 * v3.sin + y0 * v3.cos) * v3.ts);
		if (!in) {
			pen = false;
			return;
		}
		if (!pen || (cut0 > 0)) path.moveTo((float) (x0 + dx * cut0), (float) (y0 + dy * cut0));
		path.lineTo((float) (x0 + dx * cut1), (float) (y0 + dy * cut1));
		pen = cut1 >= 1;
	}

	/** Sınırın bir yanı: {@code p * t <= q} kalan aralık boşsa false. */
	private boolean cut(double p, double q) {
		if (p == 0) return q >= 0;
		double t = q / p;
		if (p < 0) cut0 = Math.max(cut0, t);
		else cut1 = Math.min(cut1, t);
		return cut0 < cut1;
	}

	private int flowShown;
	/** Son çizimde ekrana düşen kare ve çizgi verisi sayısı, bellekteki baytları. */
	private int cells, held, srcCells, srcHeld;

	/** Test: son çizimde trafiği görünen kare sayısı. */
	@androidx.annotation.VisibleForTesting
	public int flowShownForTest() {
		return flowShown;
	}

	/** Test: elle yakınlaşılmış gibi bu noktaya bak. */
	@androidx.annotation.VisibleForTesting
	public void lookForTest(double lat, double lon, double zoom) {
		hold();
		cur.x = wx(lon);
		cur.y = wy(lat);
		cur.zoom = zoom;
		cur.fx = aw() / 2f;
		cur.fy = ah() / 2f;
		to.set(cur);
		invalidate();
	}

	/** Test: çizilen yolun ekrandaki kutusu (görünmüyorsa boş). */
	@androidx.annotation.VisibleForTesting
	public RectF lineForTest() {
		RectF r = new RectF();
		if (main == null) return r;
		matrix();
		quad(-il, -it, aw() + ir, ah() + ib);
		inv.mapPoints(q);
		view.set(min(0), min(1), max(0), max(1));
		trace(main, driving ? Math.max(0, passed) : 0, main.plan.meters());
		path.computeBounds(r, true);
		return r;
	}

	private void stroke(Canvas c, int color, float width) {
		line.setColor(color);
		line.setStrokeWidth(width);
		c.drawPath(path, line);
	}

	private boolean routes(Canvas c, long now) {
		if (main == null) return false;
		int total = main.plan.meters();
		if (driving) {
			double pm = perMeter(cur.zoom, cur.y), at = Math.max(0, passed), reach = !following ? Double.MAX_VALUE // elle bakılıyor: aracın uzağındaki yol da görünsün
					: (at + Math.max(ah(), aw()) * 3.2 / Math.max(.01, pm));
			for (Line n : alts) { // daha hızlı yol önerisi
				trace(n, 0, Math.min(n.plan.meters(), reach));
				stroke(c, 0x66000000, 11 * d);
				stroke(c, 0xFF4ADE80, 7 * d);
			}
			trace(main, at, Math.min(total, reach));
			stroke(c, YoldaStyle.alpha(accent, .20f), 30 * d);
			stroke(c, YoldaStyle.alpha(accent, .34f), 21 * d);
			stroke(c, light, 12 * d);
			for (YoldaRoute.Jam j : main.plan.jams()) {
				if ((j.to() < at) || (j.from() > reach)) continue;
				trace(main, Math.max(j.from(), at), Math.min(j.to(), reach));
				stroke(c, jam(j.level()), 12 * d);
			}
			if ((turn != null) && !turn.arrive() && !turn.stop() && (turn.at() > at) && (turn.at() < reach)) arrow(c, pm, at);
			link(c, pm, at);
			lastSteps(c, pm);
			return false;
		}
		float p = YoldaMotion.motionOn() ? Math.min(1, (now - routeAt) / 1100f) : 1, e = 1 - (float) Math.pow(1 - p, 3);
		for (Line n : alts) {
			trace(n, 0, n.plan.meters());
			stroke(c, YoldaStyle.alpha(0xFF000000, .4f * e), 8 * d);
			stroke(c, YoldaStyle.alpha(YoldaKokpitPalette.blend(light, 0xFF808080, .6f), e), 5 * d);
		}
		trace(main, 0, total * e); // yol baştan sona çizilerek gelir
		stroke(c, YoldaStyle.alpha(accent, .18f), 20 * d);
		stroke(c, YoldaStyle.alpha(accent, .32f), 13 * d);
		stroke(c, light, 6 * d);
		if (p >= 1) for (YoldaRoute.Jam j : main.plan.jams()) {
			trace(main, j.from(), j.to());
			stroke(c, jam(j.level()), 6 * d);
		}
		if ((p >= 1) && (turn != null) && !turn.arrive() && !turn.stop()) arrow(c, perMeter(cur.zoom, cur.y), 0);
		if (p >= 1) lastSteps(c, perMeter(cur.zoom, cur.y));
		return p < 1;
	}

	/** Yolun bittiği yerden hedefin kendisine noktalı çizgi. */
	private void lastSteps(Canvas c, double pm) {
		if (main.aim == null) return;
		int n = main.x.length - 1;
		double s = size(cur.zoom);
		dots(c, (float) ((main.x[n] - cur.x) * s), (float) ((main.y[n] - cur.y) * s), (float) ((wx(main.aim[1]) - cur.x) * s), (float) ((wy(main.aim[0]) - cur.y) * s), 12 * pm);
	}

	/** Araç yolda değilse (otopark, sapma) araçtan yola noktalı çizgi. */
	private void link(Canvas c, double pm, double at) {
		if (Double.isNaN(meLat)) return;
		double[] e = YoldaRoute.at(main.plan, at);
		double s = size(cur.zoom);
		float x0 = (float) ((wx(meLon) - cur.x) * s), y0 = (float) ((wy(meLat) - cur.y) * s), x1 = (float) ((wx(e[1]) - cur.x) * s), y1 = (float) ((wy(e[0]) - cur.y) * s);
		dots(c, x0, y0, x1, y1, 25 * pm);
	}

	private void dots(Canvas c, float x0, float y0, float x1, float y1, double min) {
		float len = (float) Math.hypot(x1 - x0, y1 - y0);
		if ((len < min) || (len < 20 * d)) return; // uzaktan bakarken damlanın altında kalır
		int n = Math.max(2, Math.min(60, Math.round(len / (15 * d))));
		for (int i = 1; i < n; i++) {
			float x = x0 + (x1 - x0) * i / n, y = y0 + (y1 - y0) * i / n;
			fill.setColor(0x80000000);
			c.drawCircle(x, y, 5.5f * d, fill);
			fill.setColor(light);
			c.drawCircle(x, y, 4 * d, fill);
		}
	}

	public static int jam(int level) {
		return (level >= 3) ? 0xFFB3122B : (level == 2) ? 0xFFFF4D3D : 0xFFFF9F2E; // koyu kırmızı: çok ağır ya da kapalı
	}

	/** Dönüşün üstünde beyaz ok. */
	private void arrow(Canvas c, double pm, double at) {
		double half = 26 * d / pm, b = Math.min(main.plan.meters(), turn.at() + half);
		trace(main, Math.max(at, turn.at() - half), b);
		stroke(c, YoldaStyle.alpha(deep, .9f), 7 * d);
		stroke(c, 0xFFFFFFFF, 4 * d);
		double[] e = YoldaRoute.at(main.plan, b);
		double s = size(cur.zoom);
		c.save();
		c.translate((float) ((wx(e[1]) - cur.x) * s), (float) ((wy(e[0]) - cur.y) * s));
		c.rotate((float) e[2]);
		shape.rewind();
		shape.moveTo(0, -12 * d);
		shape.lineTo(9 * d, 4 * d);
		shape.lineTo(-9 * d, 4 * d);
		shape.close();
		fill.setShader(null);
		fill.setColor(0xFFFFFFFF);
		c.drawPath(shape, fill);
		c.restore();
	}

	/** Üstte ufuk, altta düğmelerin zemini: kenarlar temanın koyusuna solar. */
	private void haze(Canvas c, int aw, int ah) {
		int w = aw + il + ir, h = ah + it + ib;
		if ((hazeW != w) || (hazeH != h) || (hazeT != it)) {
			hazeT = it;
			hazeW = w;
			hazeH = h;
			haze.setShader(new LinearGradient(0, -it, 0, h - it, new int[]{YoldaStyle.alpha(dim, .92f), YoldaStyle.alpha(dim, .25f), YoldaStyle.alpha(dim, 0),
					YoldaStyle.alpha(dim, 0), YoldaStyle.alpha(dim, .55f)}, new float[]{0, .2f, .38f, .74f, 1}, Shader.TileMode.CLAMP));
		}
		haze.setAlpha((int) (110 + 145 * Math.min(1, cur.tilt / 48)));
		c.drawRect(-il, -it, w - il, h - it, haze);
	}

	/** Haritanın üstündeki düğme ve kartlar: yazılar altlarına girmez. */
	@Nullable
	private android.view.ViewGroup cover;

	public void setCover(@Nullable android.view.ViewGroup over) {
		cover = over;
	}

	private final Rect cr = new Rect();

	private interface Box {
		void at(View v);
	}

	/** Zemini olan görünür parçalar; yalnız dizmeye yarayan kutuların içine bakılır. */
	private static void covers(View v, Box b) {
		if ((v.getVisibility() != VISIBLE) || (v.getWidth() == 0)) return;
		if ((v instanceof android.view.ViewGroup g) && (v.getBackground() == null) && !(v instanceof android.widget.HorizontalScrollView)) {
			for (int i = 0; i < g.getChildCount(); i++) covers(g.getChildAt(i), b);
		} else b.at(v);
	}

	private int hash;

	private int coverHash() {
		hash = marks.size() * 3 + tags.size() * 13 + spots.size() * 7 + ((chosen == null) ? 0 : chosen.hashCode());
		if (cover != null) for (int i = 0; i < cover.getChildCount(); i++) covers(cover.getChildAt(i), v -> hash = hash * 31 + v.getTop() * 7 + v.getWidth() * 3 + v.getHeight());
		return hash;
	}

	private final List<float[]> under = new ArrayList<>();
	private int underAt = -1;

	/** Haritanın üstündeki kart ve düğmelerin yerleri. */
	private void covered(List<float[]> out) {
		if (cover != null) for (int i = 0; i < cover.getChildCount(); i++) covers(cover.getChildAt(i), v -> {
			cr.set(0, 0, v.getWidth(), v.getHeight());
			try {
				cover.offsetDescendantRectToMyCoords(v, cr);
			} catch (IllegalArgumentException ex) { // bu sırada kaldırıldı
				return;
			}
			out.add(new float[]{cr.left, cr.top, cr.right, cr.bottom});
		});
	}

	/** Sürerken levha ve radar kartın camından yazının arkasında görünmesin: ortası (rakamı) karta değiyorsa çizilmez. */
	private boolean behind() {
		return driving && inside(under, p2[0], p2[1], 10 * d); // rakamın yarısı kartın altında kalıyordu ("50" yerine "0")
	}

	static boolean inside(List<float[]> boxes, float x, float y, float near) {
		for (float[] r : boxes) if ((x > r[0] - near) && (x < r[2] + near) && (y > r[1] - near) && (y < r[3] + near)) return true;
		return false;
	}

	/** Yazı konmayacak yerler: düğmeler, kartlar, iğneler, radarlar, araç oku, kaynak yazısı. */
	private void reserve(List<float[]> out) {
		if (still && (footer > 0)) out.add(new float[]{0, ah() - footer, aw(), ah()}); // karttaki düğmelerin arkası
		if (il > 40 * d) out.add(new float[]{-il, -it, -4 * d, ah() + ib}); // sol sütunun ve üstteki çubuğun arkasına yazı girmez
		if (it > 40 * d) out.add(new float[]{-il, -it, aw() + ir, 0});
		covered(out);
		if (main != null) {
			for (YoldaRoute.Jam j : main.plan.jams()) if (!j.why().isEmpty() && (!driving || (j.from() >= passed))) {
				double[] q = YoldaRoute.at(main.plan, j.from());
				spot(out, wx(q[1]), wy(q[0]), 19, 19);
			}
			for (YoldaRoute.Cam k : main.plan.cams()) if (!driving || (k.at() >= passed)) spot(out, wx(k.cam().lon()), wy(k.cam().lat()), 17, 17);
			YoldaLimits.Drop dr = drop();
			if (dr != null) spot(out, wx(dr.lon()), wy(dr.lat()), 22, 66);
			int n = main.x.length - 1;
			spot(out, main.x[n], main.y[n], 17, 44);
			for (YoldaRoute.Stop st : main.plan.stops()) if (!driving || (passed < st.at())) spot(out, wx(st.lon()), wy(st.lat()), 15, 38);
			if (!driving) spot(out, main.x[0], main.y[0], 12, 12);
		}
		if (!driving) out.addAll(tags);
		for (YoldaNearby.Spot s : spots) spot(out, wx(s.lon()), wy(s.lat()), 15, 38);
		if (!driving) for (Mark k : marks) spot(out, wx(k.lon), wy(k.lat), 17, 17);
		if (!Double.isNaN(meLat)) spot(out, wx(meLon), wy(meLat), driving ? 28 : 13, driving ? 28 : 13);
		if (credit) {
			float y = (creditY > 0) ? (creditY + 5 * d) : (ah() - footer);
			out.add(new float[]{aw() - creditX - 200 * d, y - (creditTwo() ? 30 : 18) * d, aw() - creditX, y});
		}
	}

	/** İğnenin kapladığı yer: noktanın iki yanı ve üstü (dp). */
	private void spot(List<float[]> out, double x, double y, float side, float up) {
		if (v3.at(x, y, 0)) out.add(new float[]{v3.x - side * d, v3.y - up * d, v3.x + side * d, v3.y + Math.min(up, 12) * d});
	}

	/** Bu karede üstte çizilecek iğneler ve konmuş işaretler: {x, y, yarıçap}. */
	private final List<float[]> busy = new ArrayList<>();

	/** Yarıçapı {@code r} olan işarete yer var mı; varsa yer tutulur. {@code over}: kenarların bu kadar binmesi sorun değil. */
	static boolean roomy(List<float[]> busy, float x, float y, float r, float over) {
		for (float[] o : busy) if (Math.hypot(o[0] - x, o[1] - y) < r + o[2] - over) return false;
		busy.add(new float[]{x, y, r});
		return true;
	}

	/** İşaretlerin üstüne çizilecekler: duraklar, hedef, seçilen yer, yakındaki yerler, araç oku. */
	private void crowd() {
		busy.clear();
		if (main != null) {
			int n = main.x.length - 1;
			for (YoldaRoute.Stop st : main.plan.stops()) if (!driving || (passed < st.at())) head(wx(st.lon()), wy(st.lat()), 1);
			if (main.aim == null) head(main.x[n], main.y[n], 1.15f);
			else head(wx(main.aim[1]), wy(main.aim[0]), 1.15f);
		}
		for (YoldaNearby.Spot s : spots) if (s != chosen) head(wx(s.lon()), wy(s.lat()), .92f);
		if (chosen != null) head(wx(chosen.lon()), wy(chosen.lat()), 1.25f);
		if (driving && !Double.isNaN(meLat)) {
			screen(wx(meLon), wy(meLat));
			busy.add(new float[]{p2[0], p2[1], 18 * d});
		}
	}

	private void head(double x, double y, float k) {
		screen(x, y);
		if (!off(60)) busy.add(new float[]{p2[0], p2[1] - 24 * d * k, 14 * d * k});
	}

	/** Radarlar, hız levhası, yol çalışmaları: sığmayanın yerine küçük nokta konur, altta kalan "70" yerine "0" okunmasın. */
	private void signs(Canvas c, boolean dots) {
		crowd();
		for (YoldaRoute.Cam k : main.plan.cams()) {
			if (driving && (k.at() < passed)) continue;
			screen(wx(k.cam().lon()), wy(k.cam().lat()));
			if (off(30) || behind() || !full(c, 16, 0, CAM_RED, dots)) continue;
			if (driving && (k.cam().limit() > 0)) sign(c, p2[0], p2[1], k.cam().limit());
			else camera(c, p2[0], p2[1]);
		}
		YoldaLimits.Drop dr = drop();
		if (dr != null) {
			screen(wx(dr.lon()), wy(dr.lat()));
			if (!off(40) && !behind() && full(c, 20, 42, CAM_RED, dots)) post(c, p2[0], p2[1], dr.limit());
		}
		for (YoldaRoute.Jam j : main.plan.jams()) {
			if (j.why().isEmpty() || (driving && (j.from() < passed))) continue;
			double[] q = YoldaRoute.at(main.plan, j.from());
			screen(wx(q[1]), wy(q[0]));
			if (!off(30) && !behind() && full(c, 15, 0, 0xFFFFC02E, dots)) works(c, p2[0], p2[1]);
		}
	}

	/** Bulunduğu yere ({@link #p2}) bütün işaret sığar ve şimdi çizilecek mi; {@code dots}: bu turda yalnız sığmayanların noktası. */
	private boolean full(Canvas c, float r, float up, int color, boolean dots) {
		if (roomy(busy, p2[0], p2[1] - up * d, r * d, 5 * d)) return !dots;
		if (!dots) return false;
		circle(c, p2[0], p2[1], 6.5f * d, 0xFFFFFFFF);
		circle(c, p2[0], p2[1], 4.8f * d, color);
		return false;
	}

	private void pins(Canvas c) {
		int at = coverHash();
		if (at != underAt) {
			underAt = at;
			under.clear();
			covered(under);
		}
		if (!driving) for (Mark k : marks) {
			screen(wx(k.lon), wy(k.lat));
			if (off(24)) continue;
			glow(c, p2[0], p2[1] + 2 * d, 20 * d, 0x66000000);
			circle(c, p2[0], p2[1], 15 * d, 0xFFFFFFFF);
			circle(c, p2[0], p2[1], 13 * d, k.color);
			int i = Math.round(8.5f * d), x = Math.round(p2[0]), y = Math.round(p2[1]);
			k.icon.setTint(0xFFFFFFFF);
			k.icon.setBounds(x - i, y - i, x + i, y + i);
			k.icon.draw(c);
		}
		if (main != null) {
			for (int pass = 0; pass < 2; pass++) signs(c, pass == 0); // önce noktalar: tam işaretin üstünde leke gibi durmasınlar
			int n = main.x.length - 1;
			if (!driving) {
				screen(main.x[0], main.y[0]);
				dot(c, p2[0], p2[1], false);
			}
			for (YoldaRoute.Stop st : main.plan.stops()) {
				if (driving && (passed >= st.at())) continue;
				screen(wx(st.lon()), wy(st.lat()));
				if (!off(40)) drop(c, p2[0], p2[1], stopIcon(), 1);
			}
			if (main.aim == null) screen(main.x[n], main.y[n]);
			else screen(wx(main.aim[1]), wy(main.aim[0]));
			if (!off(60)) drop(c, p2[0], p2[1], null, 1.15f);
		}
		tags(c);
		places(c);
		if (chosen != null) {
			screen(wx(chosen.lon()), wy(chosen.lat()));
			drop(c, p2[0], p2[1], spotIcon, 1.25f);
		}
		if (Double.isNaN(meLat) || ((main != null) && !driving)) return;
		screen(wx(meLon), wy(meLat));
		if (!driving) unsure(c, p2[0], p2[1]);
		if (off(40)) return;
		if (driving) puck(c, p2[0], p2[1], (float) (meHead - cur.rot));
		else dot(c, p2[0], p2[1], true);
	}

	private float[] kept = new float[32];
	private final List<YoldaNearby.Spot> open = new ArrayList<>();

	/** Yerler: üst üste binenlerden öndeki (yakın olan) damla, ötekiler küçük nokta; yakınlaşınca onlar da açılır. */
	private void places(Canvas c) {
		if (spots.isEmpty()) return;
		if (kept.length < spots.size() * 2 + 2) kept = new float[spots.size() * 2 + 2];
		open.clear();
		int n = 0;
		if (chosen != null) {
			screen(wx(chosen.lon()), wy(chosen.lat()));
			kept[n++] = p2[0];
			kept[n++] = p2[1];
		}
		for (YoldaNearby.Spot s : spots) {
			if (s == chosen) continue;
			screen(wx(s.lon()), wy(s.lat()));
			if (off(40)) continue;
			boolean fits = true;
			for (int i = 0; fits && (i < n); i += 2) fits = (Math.abs(kept[i] - p2[0]) > 24 * d) || (Math.abs(kept[i + 1] - p2[1]) > 30 * d);
			if (fits) {
				kept[n++] = p2[0];
				kept[n++] = p2[1];
				open.add(s);
			} else {
				circle(c, p2[0], p2[1], 6.5f * d, deep);
				circle(c, p2[0], p2[1], 5 * d, light);
			}
		}
		for (int i = open.size() - 1; i >= 0; i--) { // yakındaki en üstte
			YoldaNearby.Spot s = open.get(i);
			screen(wx(s.lon()), wy(s.lat()));
			drop(c, p2[0], p2[1], spotIcon, .92f);
		}
		open.clear();
	}

	private boolean off(float dp) {
		float x = dp * d;
		return !((p2[0] > -x - il) && (p2[0] < aw() + ir + x) && (p2[1] > -x - it) && (p2[1] < ah() + ib + x));
	}

	private void circle(Canvas c, float x, float y, float r, int color) {
		fill.setShader(null);
		fill.setColor(color);
		c.drawCircle(x, y, r, fill);
	}

	private void glow(Canvas c, float x, float y, float r, int color) {
		fill.setColor(0xFFFFFFFF);
		fill.setShader(new RadialGradient(x, y, r, color, color & 0x00FFFFFF, Shader.TileMode.CLAMP));
		c.drawCircle(x, y, r, fill);
		fill.setShader(null);
	}

	private void dot(Canvas c, float x, float y, boolean halo) {
		if (halo) glow(c, x, y, 34 * d, YoldaStyle.alpha(accent, .6f));
		circle(c, x, y, 10 * d, 0xFFFFFFFF);
		circle(c, x, y, 6.5f * d, accent);
	}

	private void camera(Canvas c, float x, float y) {
		circle(c, x, y + d, 15.5f * d, 0x55000000);
		circle(c, x, y, 14.5f * d, 0xFFFFFFFF);
		circle(c, x, y, 12.5f * d, CAM_RED);
		fill.setColor(0xFFFFFFFF);
		rf.set(x - 7 * d, y - 4.5f * d, x + 2.5f * d, y + 4.5f * d);
		c.drawRoundRect(rf, 2 * d, 2 * d, fill);
		shape.rewind();
		shape.moveTo(x + 3.5f * d, y);
		shape.lineTo(x + 7.5f * d, y - 3.8f * d);
		shape.lineTo(x + 7.5f * d, y + 3.8f * d);
		shape.close();
		c.drawPath(shape, fill);
	}

	/** Yol çalışması ya da kapalı yol: sarı baklava içinde ünlem. */
	private void works(Canvas c, float x, float y) {
		for (int i = 0; i < 3; i++) {
			float r = ((i == 0) ? 19 : (i == 1) ? 17.5f : 14.5f) * d, cy = (i == 0) ? (y + d) : y;
			shape.rewind();
			shape.moveTo(x, cy - r);
			shape.lineTo(x + r, cy);
			shape.lineTo(x, cy + r);
			shape.lineTo(x - r, cy);
			shape.close();
			fill.setColor((i == 0) ? 0x55000000 : (i == 1) ? 0xFF101014 : 0xFFFFC02E);
			c.drawPath(shape, fill);
		}
		fill.setColor(0xFF101014);
		rf.set(x - 1.6f * d, y - 7.5f * d, x + 1.6f * d, y + 2 * d);
		c.drawRoundRect(rf, 1.6f * d, 1.6f * d, fill);
		circle(c, x, y + 5.5f * d, 1.9f * d, 0xFF101014);
	}

	/** Sürerken önde hız sınırının düştüğü yer (yoksa null). */
	@Nullable
	private YoldaLimits.Drop drop() {
		YoldaLimits.Drop dr = driving ? YoldaLimits.next() : null;
		return ((dr != null) && (dr.at() > passed)) ? dr : null;
	}

	/** Yol kenarı levhası: sınırın düştüğü yer. Direkli ve beyaz tabelalı, yuvarlak radar işaretiyle karışmaz. */
	private void post(Canvas c, float x, float y, int limit) {
		circle(c, x, y, 5 * d, 0xFF101014);
		circle(c, x, y, 3 * d, 0xFFFFFFFF);
		rf.set(x - 1.5f * d, y - 22 * d, x + 1.5f * d, y - 3 * d);
		fill.setColor(0xFFFFFFFF);
		c.drawRect(rf, fill);
		rf.set(x - 20 * d, y - 63 * d, x + 20 * d, y - 21 * d);
		fill.setColor(0x55000000);
		c.drawRoundRect(rf, 9 * d, 9 * d, fill);
		rf.inset(d, d);
		fill.setColor(0xFFFFFFFF);
		c.drawRoundRect(rf, 8 * d, 8 * d, fill);
		float cy = y - 42 * d;
		circle(c, x, cy, 17 * d, CAM_RED);
		circle(c, x, cy, 17 * (1 - 2 * YoldaSign.EDGE) * d, 0xFFFFFFFF);
		ink.setColor(0xFF101014);
		ink.setTextSize(34 * YoldaSign.digits((limit >= 100) ? 3 : 2) * d);
		c.drawText(Integer.toString(limit), x, cy - (ink.ascent() + ink.descent()) / 2, ink);
	}

	private void sign(Canvas c, float x, float y, int limit) {
		circle(c, x, y + d, 18 * d, 0x55000000);
		circle(c, x, y, 17 * d, CAM_RED);
		circle(c, x, y, 17 * (1 - 2 * YoldaSign.EDGE) * d, 0xFFFFFFFF);
		ink.setColor(0xFF101014);
		ink.setTextSize(34 * YoldaSign.digits((limit >= 100) ? 3 : 2) * d);
		c.drawText(Integer.toString(limit), x, y - (ink.ascent() + ink.descent()) / 2, ink);
	}

	@Nullable
	private Drawable stopIcon;

	@Nullable
	private Drawable stopIcon() {
		if (stopIcon == null) {
			stopIcon = getContext().getDrawable(me.aap.fermata.R.drawable.yi_pause);
			if (stopIcon != null) stopIcon = stopIcon.mutate();
		}
		return stopIcon;
	}

	/** Damla: hedef (içi noktalı) ya da yer (içinde simgesi). */
	private void drop(Canvas c, float x, float y, @Nullable Drawable icon, float k) {
		float r = 14 * d * k, cy = y - 24 * d * k;
		glow(c, x, y, 11 * d * k, 0x77000000);
		shape.rewind();
		rf.set(x - r, cy - r, x + r, cy + r);
		shape.arcTo(rf, 145, 250, true);
		shape.quadTo(x + r * .35f, y - 5 * d * k, x, y);
		shape.quadTo(x - r * .35f, y - 5 * d * k, x - r * .82f, cy + r * .57f);
		shape.close();
		fill.setColor(light);
		c.drawPath(shape, fill);
		if (icon == null) {
			circle(c, x, cy, 5.5f * d * k, deep);
			return;
		}
		int i = Math.round(9 * d * k);
		icon.setTint(deep);
		icon.setBounds(Math.round(x) - i, Math.round(cy) - i, Math.round(x) + i, Math.round(cy) + i);
		icon.draw(c);
	}

	private void puck(Canvas c, float x, float y, float rot) {
		glow(c, x, y, 48 * d, YoldaStyle.alpha(accent, .8f));
		float in = Math.min(1, Math.max(0, SystemClock.uptimeMillis() - goAt) / 420f);
		c.save();
		c.translate(x, y);
		if (in < 1) c.scale(.35f + .65f * in * (2 - in), .35f + .65f * in * (2 - in));
		c.rotate(rot);
		if (YoldaCarArt.isOn(getContext(), YoldaCarArt.MAP)) { // ok yerine araba; boyu okunkinden uzun, yolu kapatmayacak kadar dar
			float cw = 40 * d, ch = cw * YoldaCarArt.ratio(getContext(), YoldaCarArt.TOP);
			YoldaCarArt.draw(getContext(), c, YoldaCarArt.TOP, 0, ch * .56f, cw, 1);
			if (YoldaCarArt.own(getContext())) YoldaCarArt.lamps(getContext(), c, YoldaCarArt.TOP, 0, ch * .56f, cw, true, .8f);
			else for (int i = -1; i <= 1; i += 2) YoldaCarArt.glow(c, i * cw * .33f, ch * .27f, 8 * d, 8 * d, true, .55f);
			c.restore();
			return;
		}
		shape.rewind();
		shape.moveTo(0, -25 * d);
		shape.lineTo(18 * d, 17 * d);
		shape.quadTo(0, 6 * d, -18 * d, 17 * d);
		shape.close();
		fill.setColor(0xFFFFFFFF);
		c.drawPath(shape, fill);
		line.setColor(accent);
		line.setStrokeWidth(3 * d);
		c.drawPath(shape, line);
		c.restore();
	}

	private float compassX = Float.NaN, compassY;
	private long scaleAt;
	private final List<RectF> taken = new ArrayList<>();

	/** Haritanın üstündeki düğme ve kartların yerleri {@link #taken}'a. */
	private void taken() {
		taken.clear();
		if (cover != null) for (int i = 0; i < cover.getChildCount(); i++) covers(cover.getChildAt(i), v -> {
			cr.set(0, 0, v.getWidth(), v.getHeight());
			try {
				cover.offsetDescendantRectToMyCoords(v, cr);
				taken.add(new RectF(cr));
			} catch (IllegalArgumentException ignore) { // bu sırada kaldırıldı
			}
		});
	}

	private boolean free(float l, float t, float r, float b) {
		for (RectF o : taken) if (o.intersects(l, t, r, b)) return false;
		return true;
	}

	/** Pusula: harita dönük ya da eğikse sağda (yer yoksa solda) ilk boş yerde; dokununca kuzey yukarı. */
	private void compass(Canvas c, int w, int h) {
		compassX = Float.NaN;
		if (following || ((Math.abs(cur.rot % 360) < 1) && (cur.tilt < 1))) return;
		taken();
		float r = 21 * d, g = 6 * d;
		for (float x : new float[]{w - creditX - 12 * d - r, coverLeft + 12 * d + r}) {
			for (float y = 12 * d + r; y < h - footer - 24 * d - r; y += 8 * d) {
				if (!free(x - r - g, y - r - g, x + r + g, y + r + g)) continue;
				compassX = x;
				compassY = y;
				break;
			}
			if (!Float.isNaN(compassX)) break;
		}
		if (Float.isNaN(compassX)) return;
		circle(c, compassX, compassY, r, glass(getContext()));
		line.setColor(0x40FFFFFF);
		line.setStrokeWidth(d);
		c.drawCircle(compassX, compassY, r, line);
		c.save();
		c.translate(compassX, compassY);
		c.rotate(-cur.rot);
		for (int i = 0; i < 2; i++) { // kırmızı uç kuzey
			shape.rewind();
			shape.moveTo(0, (i == 0) ? -14 * d : 14 * d);
			shape.lineTo(5.5f * d, 0);
			shape.lineTo(-5.5f * d, 0);
			shape.close();
			fill.setColor((i == 0) ? 0xFFFF4B3E : 0xFFFFFFFF);
			c.drawPath(shape, fill);
		}
		c.restore();
	}

	/** Ölçek çubuğu: yakınlık değişince kaynak yazısının üstünde kısa süre görünür. @return sürüyor mu */
	private boolean scale(Canvas c, int w, long now) {
		float left = 2000 - (now - scaleAt);
		if ((scaleAt == 0) || (left <= 0) || (cur.tilt > 12) || (creditY <= 0)) return false;
		double m1 = perMeter(cur.zoom, cur.y), max = 92 * d / m1, step = Math.pow(10, Math.floor(Math.log10(max)));
		double len = (step * 5 <= max) ? step * 5 : (step * 2 <= max) ? step * 2 : step;
		float px = (float) (len * m1), right = w - creditX - 12 * d, y = creditY - 17 * d - (creditTwo() ? 12 * d : 0);
		String s = (len >= 1000) ? (Math.round(len / 1000) + " km") : (Math.round(len) + " m");
		taken();
		if (!free(right - Math.max(px, 40 * d), y - 18 * d, right, y + 3 * d)) return true;
		int a = Math.round(255 * Math.min(1, left / 400));
		int col = day ? 0xFF202430 : 0xFFFFFFFF;
		line.setColor(YoldaStyle.alpha(col, a / 255f));
		line.setStrokeWidth(2 * d);
		path.rewind();
		path.moveTo(right - px, y - 5 * d);
		path.lineTo(right - px, y);
		path.lineTo(right, y);
		path.lineTo(right, y - 5 * d);
		c.drawPath(path, line);
		ink.setTextAlign(Paint.Align.RIGHT);
		ink.setTextSize(12 * d);
		ink.setColor(YoldaStyle.alpha(col, a / 255f));
		c.drawText(s, right - 5 * d, y - 5 * d, ink);
		ink.setTextAlign(Paint.Align.CENTER);
		return true;
	}

	/** Harita verisinin kaynağı (lisans gereği hep görünür). */
	private float creditY;

	/** Dar ekranda sürerken iki satır: tek satırın başı araç okunun altında kalıyordu. */
	private boolean creditTwo() {
		return driving && (aw() < 480 * d);
	}

	private void credit(Canvas c, int w, int h) {
		if (!credit) return;
		ink.setTextAlign(Paint.Align.RIGHT);
		ink.setTextSize(10 * d);
		ink.setColor(day ? 0xB3202430 : 0xA6FFFFFF);
		boolean two = creditTwo();
		String s = two ? "© OpenStreetMap" : "© OpenMapTiles © OpenStreetMap";
		float tall = two ? 22 * d : 10 * d;
		float right = w - creditX - 12 * d, left = right - ink.measureText(s);
		creditY = h - footer - 5 * d;
		if (cover != null) for (int i = 0; i < cover.getChildCount(); i++) covers(cover.getChildAt(i), v -> { // dar ekranda alttaki çubuk örtmesin
			cr.set(0, 0, v.getWidth(), v.getHeight());
			try {
				cover.offsetDescendantRectToMyCoords(v, cr);
			} catch (IllegalArgumentException ex) { // bu sırada kaldırıldı
				return;
			}
			if ((cr.height() < h / 4) && (cr.left < right) && (cr.right > left) && (cr.top < creditY) && (cr.bottom > creditY - tall)) creditY = cr.top - 6 * d;
		});
		c.drawText(s, right, creditY, ink);
		if (two) c.drawText("© OpenMapTiles", right, creditY - 12 * d, ink);
		ink.setTextAlign(Paint.Align.CENTER);
	}
}
