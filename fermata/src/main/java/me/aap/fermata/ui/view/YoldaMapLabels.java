package me.aap.fermata.ui.view;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.util.LruCache;

import androidx.annotation.DrawableRes;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import me.aap.fermata.R;

/**
 * Haritanın yazıları: şehir, semt, sokak adları, yol numaraları ve yerler. Kareye basılmaz, ekrana ayrıca çizilir:
 * harita dönse de eğilse de düz ve keskin durur, birbirinin üstüne binmez, belirip kaybolurken yumuşak geçer.
 */
final class YoldaMapLabels {
	/** Çizilen karenin verisi ve dünyadaki yeri. */
	static final class Source {
		final YoldaVector.Tile tile;
		final double x, y, unit;

		Source(YoldaVector.Tile t, int z, int tx, int ty) {
			tile = t;
			unit = 1d / ((double) (1L << z) * YoldaVector.EXT);
			x = tx / (double) (1L << z);
			y = ty / (double) (1L << z);
		}
	}

	/** Dokunulan yer. */
	static final class Place {
		final String name;
		final double x, y;

		Place(String name, double x, double y) {
			this.name = name;
			this.x = x;
			this.y = y;
		}
	}

	private static final class Shown {
		final YoldaVector.Label l;
		final double x, y, dx, dy;
		final Bitmap bmp;
		float alpha, sx = Float.NaN, sy;
		boolean on;

		Shown(YoldaVector.Label l, double x, double y, double dx, double dy, Bitmap b) {
			this.l = l;
			this.x = x;
			this.y = y;
			this.dx = dx;
			this.dy = dy;
			bmp = b;
		}
	}

	private static final class Cand {
		YoldaVector.Label l;
		double x, y, unit;
		int order;
	}

	/** Yazıların resimleri: aynı ad her karede yeniden dizilmez. */
	private final LruCache<String, Bitmap> texts = new LruCache<String, Bitmap>(5 << 20) {
		@Override
		protected int sizeOf(String k, Bitmap b) {
			return b.getAllocationByteCount();
		}
	};
	private final Context ctx;
	private final YoldaMapInk ink;
	private final float d;
	private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG), halo = new Paint(Paint.ANTI_ALIAS_FLAG), fill = new Paint(Paint.ANTI_ALIAS_FLAG),
			paint = new Paint(Paint.FILTER_BITMAP_FLAG);
	private final Map<YoldaVector.Label, Shown> shown = new IdentityHashMap<>();
	private final List<Shown> list = new ArrayList<>();
	private final List<Cand> cands = new ArrayList<>();
	private final List<float[]> boxes = new ArrayList<>();
	private final RectF rf = new RectF();
	private long laidAt, frameAt;
	private double laidZoom, laidX, laidY;
	private float laidRot;
	private int laidSources, laidMode, laidCover;

	YoldaMapLabels(Context ctx, YoldaMapInk ink, float d) {
		this.ctx = ctx;
		this.ink = ink;
		this.d = d;
		halo.setStyle(Paint.Style.STROKE);
		halo.setStrokeJoin(Paint.Join.ROUND);
		halo.setColor(ink.halo);
	}

	/** Çizer. @return geçiş sürüyor, yeniden çizilmeli. */
	boolean draw(Canvas c, YoldaMap.View3 v, List<Source> src, boolean driving, boolean still, int cover, java.util.function.Consumer<List<float[]>> reserve, long now) {
		int mode = (driving ? 1 : 0) + (still ? 2 : 0);
		double moved = Math.hypot(v.eyeX() - laidX, v.eyeY() - laidY) * v.meter() * 40_000_000;
		boolean changed = (src.size() != laidSources) || (mode != laidMode) || (cover != laidCover) || (Math.abs(v.zoom() - laidZoom) > .06) || (moved > 14 * d)
				|| (Math.abs(((v.rot() - laidRot) % 360 + 540) % 360 - 180) > 3), wait = changed && (now - laidAt < 180);
		if (changed && !wait) {
			laidAt = now;
			laidZoom = v.zoom();
			laidX = v.eyeX();
			laidY = v.eyeY();
			laidRot = v.rot();
			laidSources = src.size();
			laidMode = mode;
			laidCover = cover;
			layout(v, src, driving, still, reserve);
		}
		float step = (frameAt == 0) ? 1 : Math.min(1, (now - frameAt) / (YoldaMotion.motionOn() ? 220f : 1f));
		frameAt = now;
		boolean busy = wait;
		for (int i = list.size() - 1; i >= 0; i--) {
			Shown s = list.get(i);
			s.alpha = Math.max(0, Math.min(1, s.alpha + (s.on ? step : -step)));
			if (!s.on && (s.alpha <= 0)) {
				list.remove(i);
				shown.remove(s.l);
				continue;
			}
			busy |= s.alpha < 1;
			if (!v.at(s.x, s.y, 0)) continue;
			float x = v.x, y = v.y;
			s.sx = x;
			s.sy = y;
			int a = Math.round(255 * s.alpha);
			if (v.tilted()) a = Math.round(a * Math.max(0, Math.min(1, (v.near - .42f) / .16f))); // ufukta silinir
			if (a <= 0) continue;
			paint.setAlpha(a);
			float w = s.bmp.getWidth(), h = s.bmp.getHeight();
			if (s.l.kind == YoldaVector.ROAD) {
				float an = angle(v, s.x, s.y, s.dx, s.dy);
				c.save();
				c.rotate(an, x, y);
				c.drawBitmap(s.bmp, x - w / 2, y - h / 2, paint);
				c.restore();
			} else if (s.l.kind == YoldaVector.POI) c.drawBitmap(s.bmp, Math.round(x - 11 * d), Math.round(y - h / 2), paint);
			else c.drawBitmap(s.bmp, Math.round(x - w / 2), Math.round(y - h / 2), paint);
		}
		return busy;
	}

	/** Yolun ekrandaki yönü (derece), yazı baş aşağı gelmeyecek şekilde. */
	private static float angle(YoldaMap.View3 v, double x, double y, double dx, double dy) {
		if (!v.at(x - dx, y - dy, 0)) return 0;
		float ax = v.x, ay = v.y;
		if (!v.at(x + dx, y + dy, 0)) return 0;
		float a = (float) Math.toDegrees(Math.atan2(v.y - ay, v.x - ax));
		return (a > 90) ? (a - 180) : (a < -90) ? (a + 180) : a;
	}

	/** Dokunulan yerin adı (yoksa null). */
	@Nullable
	Place hit(float x, float y) {
		Shown best = null;
		float bd = 26 * d;
		for (Shown s : list) {
			if ((s.l.kind != YoldaVector.POI) || !s.on || Float.isNaN(s.sx)) continue;
			float r = s.sx - 11 * d + s.bmp.getWidth(), dx = Math.max(0, Math.max(s.sx - 11 * d - x, x - r)), dist = (float) Math.hypot(dx, y - s.sy);
			if (dist >= bd) continue;
			bd = dist;
			best = s;
		}
		return (best == null) ? null : new Place(best.l.text, best.x, best.y);
	}

	List<String> texts() {
		List<String> r = new ArrayList<>();
		for (Shown s : list) if (s.on) r.add(s.l.text);
		return r;
	}

	/** Bu yakınlıkta yazılır mı. */
	static boolean fits(YoldaVector.Label l, double z, boolean driving) {
		switch (l.kind) {
			case YoldaVector.COUNTRY:
				return z < 7.2;
			case YoldaVector.CITY:
				return (z < 14) && (l.rank <= ((z < 6) ? 4 : (z < 7) ? 9 : (z < 8) ? 14 : 99));
			case YoldaVector.TOWNNAME:
				return (z >= 8.5) && (z < 15) && !driving;
			case YoldaVector.SUBURB:
				return (z >= 12) && (z < 16) && !driving;
			case YoldaVector.VILLAGE:
				return (z >= 11) && (z < 16);
			case YoldaVector.SEA:
				return z >= 6;
			case YoldaVector.AIRPORT:
				return (z >= 9.5) && (z < 16);
			case YoldaVector.PEAK:
				return (z >= 13) && !driving;
			case YoldaVector.SHIELD:
				return z >= 7;
			case YoldaVector.EXIT:
				return z >= 13.5;
			case YoldaVector.HOUSE:
				return (z >= 17.8) && !driving;
			case YoldaVector.ROAD: {
				double[] from = {17, 16.5, 15.2, 14.4, 13.5, 12.6, 11.5, 11.5};
				return z >= from[Math.max(0, Math.min(7, l.rank))];
			}
			case YoldaVector.POI:
				if (YoldaVector.weight(l.type)) return z >= (driving ? 15.4 : 14.3);
				return !driving && (z >= 15.4) && (l.rank <= (z - 14.6) * 16);
			default:
				return false;
		}
	}

	private void layout(YoldaMap.View3 v, List<Source> src, boolean driving, boolean still, java.util.function.Consumer<List<float[]>> reserve) {
		cands.clear();
		double z = v.zoom();
		int w = v.width(), h = v.height();
		float pad = 30 * d;
		for (Source s : src) {
			for (YoldaVector.Label l : s.tile.labels) {
				if (!fits(l, z, driving) || (still && ((l.kind == YoldaVector.POI) || (l.kind == YoldaVector.HOUSE) || (l.kind == YoldaVector.EXIT)))) continue;
				double x = s.x + l.x * s.unit, y = s.y + l.y * s.unit;
				if (!v.at(x, y, 0) || (v.x < -pad) || (v.x > w + pad) || (v.y < -pad) || (v.y > h + pad) || (v.tilted() && (v.near < .46f))) continue;
				Cand k = new Cand();
				k.l = l;
				k.x = x;
				k.y = y;
				k.unit = s.unit;
				Shown old = shown.get(l);
				k.order = YoldaVector.order(l) - (((old != null) && old.on) ? 45 : 0); // görünen yazı yerini kolay bırakmasın
				cands.add(k);
			}
		}
		cands.sort((a, b) -> Integer.compare(a.order, b.order));
		for (Shown s : list) s.on = false;
		boxes.clear();
		int max = Math.max(4, Math.min(60, Math.round(w / d * h / d / (driving ? 9000 : 5200))));
		reserve.accept(boxes);
		List<Object[]> names = new ArrayList<>();
		int n = 0;
		for (Cand k : cands) {
			if (n >= max) break;
			YoldaVector.Label l = k.l;
			v.at(k.x, k.y, 0);
			float x = v.x, y = v.y;
			boolean road = l.kind == YoldaVector.ROAD;
			if (road || (l.kind == YoldaVector.SHIELD) || (l.kind == YoldaVector.EXIT)) {
				if (near(names, l.text, x, y, (road ? 230 : 150) * d)) continue;
			}
			Shown old = shown.get(l);
			Bitmap b = (old != null) ? old.bmp : image(l);
			if (b == null) continue;
			float bw = b.getWidth(), bh = b.getHeight(), an = 0;
			double dx = 0, dy = 0;
			if (road) {
				dx = l.dx * l.run * .5 * k.unit;
				dy = l.dy * l.run * .5 * k.unit;
				if (!v.at(k.x - dx, k.y - dy, 0)) continue;
				float ax = v.x, ay = v.y;
				if (!v.at(k.x + dx, k.y + dy, 0) || (Math.hypot(v.x - ax, v.y - ay) < bw * .92f)) continue; // yola sığmıyor
				dx *= .25;
				dy *= .25;
				an = (float) Math.toRadians(angle(v, k.x, k.y, dx, dy));
			}
			int from = boxes.size();
			if (!place(x, y, bw, bh, an, l.kind == YoldaVector.POI)) {
				while (boxes.size() > from) boxes.remove(boxes.size() - 1);
				continue;
			}
			n++;
			names.add(new Object[]{l.text, x, y});
			if (old == null) {
				old = new Shown(l, k.x, k.y, dx, dy, b);
				shown.put(l, old);
				list.add(old);
			}
			old.on = true;
		}
	}

	private static boolean near(List<Object[]> names, String t, float x, float y, float r) {
		for (Object[] o : names) if (t.equals(o[0]) && (Math.hypot((float) o[1] - x, (float) o[2] - y) < r)) return true;
		return false;
	}

	/** Yazının yeri boşsa ayırır. Eğik yazı küçük kutularla: boş köşesi komşusunu engellemesin. */
	private boolean place(float x, float y, float w, float h, float an, boolean side) {
		float m = 3 * d;
		if (side) return box(x - 11 * d - m, y - h / 2 - m, x - 11 * d + w + m, y + h / 2 + m);
		if (Math.abs(Math.sin(an)) < .12) return box(x - w / 2 - m, y - h / 2 - m, x + w / 2 + m, y + h / 2 + m);
		int n = Math.max(1, Math.round(w / h)), from = boxes.size();
		float r = h * .5f + m;
		List<float[]> mine = new ArrayList<>(n);
		for (int i = 0; i < n; i++) {
			float t = ((i + .5f) / n - .5f) * w, cx = x + t * (float) Math.cos(an), cy = y + t * (float) Math.sin(an);
			float[] b = {cx - r, cy - r, cx + r, cy + r};
			if (hits(b, from)) return false;
			mine.add(b);
		}
		boxes.addAll(mine);
		return true;
	}

	private boolean box(float l, float t, float r, float b) {
		float[] q = {l, t, r, b};
		if (hits(q, boxes.size())) return false;
		boxes.add(q);
		return true;
	}

	private boolean hits(float[] a, int n) {
		for (int i = 0; i < n; i++) {
			float[] b = boxes.get(i);
			if ((a[0] < b[2]) && (a[2] > b[0]) && (a[1] < b[3]) && (a[3] > b[1])) return true;
		}
		return false;
	}

	// ---- yazının resmi ----

	@Nullable
	private Bitmap image(YoldaVector.Label l) {
		String k = l.kind + "/" + ((l.kind == YoldaVector.POI) ? l.type : (l.kind == YoldaVector.ROAD) ? ((l.rank >= YoldaVector.PRIMARY) ? "b" : "k") : (l.kind == YoldaVector.CITY) ? ((l.rank < 5) ? "b" : "k") : "") + "/" + l.text;
		Bitmap b = texts.get(k);
		if (b != null) return b;
		try {
			b = (l.kind == YoldaVector.SHIELD) ? shield(l.text, false) : (l.kind == YoldaVector.EXIT) ? shield(l.text, true) : (l.kind == YoldaVector.POI) ? poi(l) : plain(l);
		} catch (OutOfMemoryError ex) {
			return null;
		}
		texts.put(k, b);
		return b;
	}

	private void font(float dp, boolean bold, int color) {
		Typeface f = Typeface.create(bold ? "sans-serif" : "sans-serif-medium", bold ? Typeface.BOLD : Typeface.NORMAL);
		text.setTypeface(f);
		text.setTextSize(dp * d);
		text.setColor(color);
		halo.setTypeface(f);
		halo.setTextSize(dp * d);
		halo.setStrokeWidth(3.2f * d);
	}

	private Bitmap plain(YoldaVector.Label l) {
		switch (l.kind) {
			case YoldaVector.COUNTRY:
				font(17, true, ink.area);
				text.setLetterSpacing(.12f);
				break;
			case YoldaVector.CITY:
				font((l.rank < 5) ? 19 : 16, true, ink.city);
				break;
			case YoldaVector.TOWNNAME:
				font(14.5f, true, ink.city);
				break;
			case YoldaVector.SUBURB:
			case YoldaVector.VILLAGE:
				font(13, true, ink.area);
				break;
			case YoldaVector.SEA:
				font(13, false, ink.sea);
				break;
			case YoldaVector.HOUSE:
				font(10.5f, false, ink.area);
				break;
			case YoldaVector.ROAD:
				font((l.rank >= YoldaVector.PRIMARY) ? 13.5f : 12.5f, l.rank >= YoldaVector.PRIMARY, ink.street);
				break;
			default:
				font(12.5f, false, ink.poi);
		}
		halo.setLetterSpacing(text.getLetterSpacing());
		String[] rows = rows(l.text, (l.kind == YoldaVector.ROAD) ? 1e6f : 130 * d);
		Bitmap b = write(rows, 0);
		text.setLetterSpacing(0);
		halo.setLetterSpacing(0);
		return b;
	}

	/** Uzun ad iki satıra bölünür (en uygun boşluktan). */
	private String[] rows(String s, float max) {
		if (text.measureText(s) <= max) return new String[]{s};
		int best = -1;
		for (int i = s.indexOf(' '); i > 0; i = s.indexOf(' ', i + 1)) if ((best < 0) || (Math.abs(i - s.length() / 2) < Math.abs(best - s.length() / 2))) best = i;
		String[] r = (best < 0) ? new String[]{s} : new String[]{s.substring(0, best), s.substring(best + 1)};
		for (int i = 0; i < r.length; i++)
			r[i] = android.text.TextUtils.ellipsize(r[i], new android.text.TextPaint(text), max * 1.25f, android.text.TextUtils.TruncateAt.END).toString();
		return r;
	}

	/** {@code left}: solda simgeye bırakılan yer (px); 0 ise yazı ortalı. */
	private Bitmap write(String[] rows, float left) {
		float w = 0, lh = text.descent() - text.ascent(), m = 2.4f * d;
		for (String s : rows) w = Math.max(w, text.measureText(s));
		float h = Math.max(lh * rows.length + m, (left > 0) ? (24 * d) : 0);
		Bitmap b = Bitmap.createBitmap((int) Math.ceil(left + w + 2 * m), (int) Math.ceil(h), Bitmap.Config.ARGB_8888);
		Canvas c = new Canvas(b);
		float y = (b.getHeight() - lh * rows.length) / 2 - text.ascent();
		for (String s : rows) {
			float x = (left > 0) ? (left + m) : ((b.getWidth() - text.measureText(s)) / 2);
			c.drawText(s, x, y, halo);
			c.drawText(s, x, y, text);
			y += lh;
		}
		return b;
	}

	/** Yol numarası: otoyol yeşil, devlet yolu mavi tabela; kavşak numarası koyu. */
	private Bitmap shield(String s, boolean exit) {
		font(exit ? 11 : 12, true, 0xFFFFFFFF);
		float w = text.measureText(s) + 11 * d, h = (exit ? 17 : 19) * d;
		Bitmap b = Bitmap.createBitmap((int) Math.ceil(w + 2 * d), (int) Math.ceil(h + 2 * d), Bitmap.Config.ARGB_8888);
		Canvas c = new Canvas(b);
		char k = s.charAt(0);
		rf.set(d, d, d + w, d + h);
		fill.setColor(exit ? 0xF03A4252 : 0xF0FFFFFF);
		c.drawRoundRect(rf, 5.5f * d, 5.5f * d, fill);
		rf.inset(1.2f * d, 1.2f * d);
		fill.setColor(exit ? 0xFF2A313E : ((k == 'O') || (k == 'E')) ? 0xFF12804A : 0xFF1F62C4);
		c.drawRoundRect(rf, 4.5f * d, 4.5f * d, fill);
		c.drawText(s, (b.getWidth() - text.measureText(s)) / 2, b.getHeight() / 2f - (text.ascent() + text.descent()) / 2, text);
		return b;
	}

	/** Yerin simgesi ve adı. */
	private Bitmap poi(YoldaVector.Label l) {
		font(12, false, ink.poi);
		int color = 0xFF6B7688;
		@DrawableRes int ic = R.drawable.yi_f_place;
		switch (l.type) {
			case "fuel":
				color = 0xFFE0762B;
				ic = R.drawable.yi_f_fuel;
				break;
			case "charging_station":
				color = 0xFF1FA463;
				ic = R.drawable.yi_f_ev;
				break;
			case "hospital":
			case "doctors":
			case "clinic":
				color = 0xFFD9434B;
				ic = R.drawable.yi_add;
				break;
			case "pharmacy":
				color = 0xFFD9434B;
				ic = R.drawable.yi_f_pharmacy;
				break;
			case "cafe":
				color = 0xFFC98232;
				ic = R.drawable.yi_f_coffee;
				break;
			case "restaurant":
			case "fast_food":
			case "bakery":
			case "bar":
				color = 0xFFC98232;
				ic = R.drawable.yi_f_food;
				break;
			case "parking":
				color = 0xFF3A78D6;
				ic = R.drawable.yi_f_parking;
				break;
			case "railway":
			case "tram":
				color = 0xFF3A78D6;
				ic = R.drawable.yi_f_train;
				break;
			case "ferry_terminal":
				color = 0xFF3A78D6;
				break;
			case "park":
			case "stadium":
			case "pitch":
				color = 0xFF2E9B5B;
				break;
			default:
		}
		Bitmap b = write(rows(l.text, 118 * d), 22 * d);
		Canvas c = new Canvas(b);
		float r = 10 * d, x = 11 * d, y = b.getHeight() / 2f;
		fill.setColor(ink.halo);
		c.drawCircle(x, y, r + d, fill);
		fill.setColor(color);
		c.drawCircle(x, y, r - .3f * d, fill);
		Drawable g = ctx.getDrawable(ic);
		if (g != null) {
			g = g.mutate();
			g.setTint(0xFFFFFFFF);
			int i = Math.round(6.5f * d);
			g.setBounds(Math.round(x) - i, Math.round(y) - i, Math.round(x) + i, Math.round(y) + i);
			g.draw(c);
		}
		return b;
	}
}
