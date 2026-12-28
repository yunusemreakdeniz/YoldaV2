package me.aap.fermata.ui.view;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.Build;

import java.util.ArrayList;
import java.util.List;

/**
 * Üç boyutlu binalar: sürüşte eğilen haritada yakındaki binalar yükselir. Hepsi tek çizim çağrısında (köşe dizisi),
 * uzaktan yakına sıralı; araca yakın olmayanlar ve ufuktakiler çizilmez.
 */
final class YoldaMapBlocks {
	private static final int MAX = 760, VERTS = 48_000;

	private static final class Near {
		YoldaVector.Block b;
		double x, y, unit, dist;
		float near, fade;
	}

	private final YoldaMapInk ink;
	private final float d;
	private final Paint paint = new Paint(), edge = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final List<Near> list = new ArrayList<>();
	/** İlk eğilen haritada ayrılır: kartlardaki düz haritalar yer tutmasın. */
	private float[] verts, lines;
	private int[] colors;
	private float[] base = new float[256], top = new float[256];
	private long laidAt;
	private double laidX, laidY, laidZoom;
	private int laidSources, drawn;
	private float laidRot, grow;
	private long frameAt;

	YoldaMapBlocks(YoldaMapInk ink, float d) {
		this.ink = ink;
		this.d = d;
		paint.setColor(0xFFFFFFFF);
		edge.setStyle(Paint.Style.STROKE);
		edge.setStrokeWidth(Math.max(1, .8f * d));
	}

	int count() {
		return drawn;
	}

	/** @return yükselme sürüyor, yeniden çizilmeli. */
	boolean draw(Canvas c, YoldaMap.View3 v, List<YoldaMapLabels.Source> src, long now) {
		drawn = 0;
		boolean want = v.tilted() && (v.zoom() >= 15.3) && (Build.VERSION.SDK_INT >= 29);
		float step = (frameAt == 0) ? 0 : Math.min(.1f, (now - frameAt) / 700f);
		frameAt = now;
		if (!YoldaMotion.motionOn()) grow = want ? 1 : 0;
		else grow = Math.max(0, Math.min(1, grow + (want ? step : -step * 2)));
		if (!v.tilted() || (Build.VERSION.SDK_INT < 29) || (!want && (grow <= 0))) {
			grow = want ? grow : 0;
			return want;
		}
		if (verts == null) { // seçimden önce: yeri kalan binaları bunun boyu belirliyor
			verts = new float[VERTS * 2];
			lines = new float[VERTS];
			colors = new int[VERTS];
			laidSources = -1;
		}
		if ((src.size() != laidSources) || (Math.abs(v.zoom() - laidZoom) > .2) || (Math.abs(((v.rot() - laidRot) % 360 + 540) % 360 - 180) > 6)
				|| (Math.hypot(v.eyeX() - laidX, v.eyeY() - laidY) * v.meter() * 40_000_000 > 40 * d)) {
			if (now - laidAt > 200) {
				laidAt = now;
				laidX = v.eyeX();
				laidY = v.eyeY();
				laidZoom = v.zoom();
				laidRot = v.rot();
				laidSources = src.size();
				collect(v, src);
			}
		}
		double meter = v.meter() * grow;
		int n = 0, ln = 0;
		for (Near k : list) {
			YoldaVector.Block b = k.b;
			short[] roof = YoldaVector.roof(b);
			int m = b.ends[0];
			if (n + (m * 6 + roof.length) * 2 > verts.length) break;
			if (base.length < m * 2) {
				base = new float[m * 2];
				top = new float[m * 2];
			}
			double hi = b.height * meter, lo = b.base * meter;
			boolean ok = true;
			for (int i = 0; ok && (i < m); i++) {
				double x = k.x + b.pts[i * 2] * k.unit, y = k.y + b.pts[i * 2 + 1] * k.unit;
				ok = v.at(x, y, lo);
				base[i * 2] = v.x;
				base[i * 2 + 1] = v.y;
				ok &= v.at(x, y, hi);
				top[i * 2] = v.x;
				top[i * 2 + 1] = v.y;
			}
			if (!ok) continue;
			float a = k.fade * Math.max(0, Math.min(1, (k.near - .5f) / .14f)); // uzağa ve ufka doğru silinir
			if (a <= .02f) continue;
			if ((a > .4f) && (top[1] > 0) && (top[1] < v.eyeSy()) && (top[0] > 0) && (top[0] < v.width())) drawn++;
			for (int i = 0; i < m; i++) {
				int j = (i + 1) % m, p = i * 2, q = j * 2;
				float cx = (base[q] - base[p]) * (top[p + 1] - base[p + 1]) - (base[q + 1] - base[p + 1]) * (top[p] - base[p]);
				if (cx <= 0) continue; // arka duvar
				double ex = b.pts[q] - b.pts[p], ey = b.pts[q + 1] - b.pts[p + 1], len = Math.hypot(ex, ey);
				float t = (len == 0) ? 0 : (float) (.5 + .5 * (ey * .8 - ex * .6) / len); // güneş kuzeybatıdan
				int up = tone(ink.wallDark, ink.wallLight, t, a), down = tone(ink.wallDark, ink.wallLight, t * .35f, a);
				n = vert(n, base[p], base[p + 1], down);
				n = vert(n, base[q], base[q + 1], down);
				n = vert(n, top[q], top[q + 1], up);
				n = vert(n, base[p], base[p + 1], down);
				n = vert(n, top[q], top[q + 1], up);
				n = vert(n, top[p], top[p + 1], up);
			}
			int rc = tone(ink.roof, ink.roof, 0, a);
			for (short i : roof) n = vert(n, top[i * 2], top[i * 2 + 1], rc);
			if ((k.near > .8f) && (ln + m * 4 <= lines.length)) for (int i = 0; i < m; i++) { // yakındakilerin çatı kenarı parlar
				int j = (i + 1) % m;
				lines[ln++] = top[i * 2];
				lines[ln++] = top[i * 2 + 1];
				lines[ln++] = top[j * 2];
				lines[ln++] = top[j * 2 + 1];
			}
		}
		if (n > 0) c.drawVertices(Canvas.VertexMode.TRIANGLES, n, verts, 0, null, 0, colors, 0, null, 0, 0, paint);
		if (ln > 0) {
			edge.setColor(ink.roofEdge);
			c.drawLines(lines, 0, ln, edge);
		}
		return want && (grow < 1);
	}

	private int vert(int n, float x, float y, int color) {
		verts[n] = x;
		verts[n + 1] = y;
		colors[n / 2] = color;
		return n + 2;
	}

	private static int tone(int a, int b, float t, float alpha) {
		int r = Math.round((a >>> 24) * alpha) << 24;
		for (int s = 0; s <= 16; s += 8) {
			int x = (a >> s) & 0xFF, y = (b >> s) & 0xFF;
			r |= Math.round(x + (y - x) * t) << s;
		}
		return r;
	}

	private void collect(YoldaMap.View3 v, List<YoldaMapLabels.Source> src) {
		list.clear();
		int l = v.left(), t = v.top(), w = v.right(), h = v.bottom();
		float pad = 60 * d;
		for (YoldaMapLabels.Source s : src) {
			for (YoldaVector.Block b : s.tile.blocks) {
				double x = s.x + (b.x0 + b.x1) * .5 * s.unit, y = s.y + (b.y0 + b.y1) * .5 * s.unit;
				if (!v.at(x, y, 0) || (v.near < .52f) || (v.x < l - pad) || (v.x > w + pad) || (v.y < t - pad) || (v.y > h + pad * 3)) continue;
				Near k = new Near();
				k.b = b;
				k.x = s.x;
				k.y = s.y;
				k.unit = s.unit;
				k.near = v.near;
				double dx = (x - v.eyeX()), dy = (y - v.eyeY());
				k.dist = Math.hypot(dx, dy) * ((v.y > v.eyeSy()) ? 1.8 : 1); // önce aracın önündekiler
				list.add(k);
			}
		}
		list.sort((a, b) -> Double.compare(a.dist, b.dist)); // yakınlar kalsın
		int keep = 0, room = verts.length; // yer yetmezse uzaktakiler düşer
		while ((keep < list.size()) && (keep < MAX)) {
			room -= list.get(keep).b.ends[0] * 18;
			if (room < 0) break;
			keep++;
		}
		double far = (keep < list.size()) ? list.get(keep).dist : Double.MAX_VALUE; // sınırdakiler birden kesilmesin
		list.subList(keep, list.size()).clear();
		for (Near k : list) k.fade = (float) Math.max(0, Math.min(1, (far - k.dist) / (far * .3)));
		list.sort((a, b) -> Float.compare(a.near, b.near)); // uzaktan yakına çizilir
	}
}
