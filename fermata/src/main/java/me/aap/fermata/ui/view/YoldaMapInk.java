package me.aap.fermata.ui.view;

import java.util.List;

/**
 * Haritanın renkleri ve çizim sırası. Hangi yolun hangi yakınlıkta, ne kalınlıkta ve hangi renkte çizileceği burada;
 * kâğıda vuran kalem ({@link Pen}) ayrıdır. Android'e bağlı değildir.
 */
final class YoldaMapInk {
	/** Kâğıda çizen: noktalar karenin 0..4096 biriminde. */
	interface Pen {
		void fill(YoldaVector.Shape s, int color);

		/** {@code dash}: kesik çizgi (genişliğin katı), 0 düz. {@code round}: uçları yuvarlak. */
		void line(YoldaVector.Shape s, int color, float widthPx, float dash, boolean round);

		/** Tek yön oku: ortası (x, y) ve yönü (dx, dy; birim uzunlukta) kare biriminde, boyu ve eni px. */
		void arrow(double x, double y, double dx, double dy, float longPx, float widePx, int color);
	}

	final int land, water, green, wood, sand, town, industry, school, hospital, grave, pitch, farm, plaza;
	final int minor, middle, major, fast, edge, path, rail, border, footprint;
	/** Binaların çatısı, aydınlık ve gölge duvarı. */
	final int roof, wallLight, wallDark, roofEdge;
	/** Yazılar: önemli yer, semt, yol, su, yer imi ve zeminden ayıran çevre çizgisi. */
	final int city, area, street, sea, poi, halo;
	final boolean day;

	/** {@code accent}: temanın vurgusu, {@code deep}: temanın koyusu. */
	YoldaMapInk(int accent, int deep, boolean day) {
		this.day = day;
		if (day) {
			land = mix(0xFFF2F1EC, accent, .03f);
			water = 0xFF9CC7E6;
			green = 0xFFD0E8C6;
			wood = 0xFFBFDDB4;
			sand = 0xFFF1E6C4;
			town = 0xFFEBEAE5;
			industry = 0xFFE7E5E2;
			school = 0xFFEFE8D6;
			hospital = 0xFFF7E1E1;
			grave = 0xFFD5E2CD;
			pitch = 0xFFC2E2B8;
			farm = 0xFFEFEEDD;
			plaza = 0xFFFAFAF8;
			minor = 0xFFFFFFFF;
			middle = 0xFFFFFFFF;
			major = 0xFFFFE9A8;
			fast = 0xFFFFC65C;
			edge = 0xFFC9C6BE;
			path = 0xFFD9D4C6;
			rail = 0xFFB3AEA6;
			border = 0xFF8F8AA0;
			footprint = 0xFFE0DED8;
			roof = 0xF2EDEBE6;
			wallLight = 0xF2D9D6CF;
			wallDark = 0xF2C4C0B8;
			roofEdge = 0x66A8A49B;
			city = 0xFF23262D;
			area = 0xFF5B5F6B;
			street = 0xFF4B4F58;
			sea = 0xFF3E7CA8;
			poi = 0xFF4A4E57;
			halo = 0xF2FFFFFF;
			return;
		}
		int tone = mix(accent, 0xFF7A8699, .62f);
		land = mix(mix(0xFF1D232D, deep, .34f), tone, .05f);
		water = mix(mix(0xFF0C1D33, deep, .30f), 0xFF1F5E96, .22f);
		green = mix(land, 0xFF2F7A52, .24f);
		wood = mix(land, 0xFF2C8A52, .34f);
		sand = mix(land, 0xFFC9A86A, .16f);
		town = mix(land, tone, .05f);
		industry = mix(land, 0xFF8C93A6, .09f);
		school = mix(land, 0xFFC9A86A, .11f);
		hospital = mix(land, 0xFFE0555A, .15f);
		grave = mix(land, 0xFF4F7A62, .20f);
		pitch = mix(land, 0xFF3FA064, .30f);
		farm = mix(land, 0xFF8A8A50, .07f);
		plaza = mix(land, tone, .13f);
		minor = mix(land, mix(0xFFAEB9CC, tone, .4f), .26f);
		middle = mix(land, mix(0xFFB9C3D6, tone, .4f), .38f);
		major = mix(land, mix(0xFFD9C9A4, tone, .35f), .52f);
		fast = mix(land, mix(0xFFE5C07A, tone, .25f), .68f);
		edge = mix(land, 0xFF000000, .48f);
		path = mix(land, tone, .30f);
		rail = mix(land, 0xFFAEB6C6, .34f);
		border = mix(land, 0xFFC7CCDA, .55f);
		footprint = mix(land, 0xFFB4BED2, .10f);
		roof = alpha(mix(land, mix(0xFFBCC8DE, tone, .35f), .30f), .93f);
		wallLight = alpha(mix(land, mix(0xFFBCC8DE, tone, .35f), .20f), .93f);
		wallDark = alpha(mix(land, 0xFF000000, .16f), .93f);
		roofEdge = alpha(mix(0xFFD5DEF0, accent, .3f), .30f);
		city = 0xFFFFFFFF;
		area = mix(0xFFC3CADA, tone, .25f);
		street = 0xFFE3E8F2;
		sea = 0xFF7FB2DC;
		poi = 0xFFD5DAE5;
		halo = alpha(mix(land, 0xFF000000, .55f), .92f);
	}

	static int mix(int a, int b, float t) {
		int r = 0;
		for (int s = 0; s <= 16; s += 8) {
			int x = (a >> s) & 0xFF, y = (b >> s) & 0xFF;
			r |= Math.round(x + (y - x) * t) << s;
		}
		return 0xFF000000 | r;
	}

	static int alpha(int c, float a) {
		return (Math.round(255 * a) << 24) | (c & 0xFFFFFF);
	}

	private int area(int kind) {
		switch (kind) {
			case YoldaVector.FARM:
				return farm;
			case YoldaVector.GRASS:
				return green;
			case YoldaVector.WOOD:
				return wood;
			case YoldaVector.SAND:
				return sand;
			case YoldaVector.TOWN:
				return town;
			case YoldaVector.INDUSTRY:
			case YoldaVector.APRON:
				return industry;
			case YoldaVector.SCHOOL:
				return school;
			case YoldaVector.HOSPITAL:
				return hospital;
			case YoldaVector.GRAVE:
				return grave;
			case YoldaVector.PITCH:
				return pitch;
			case YoldaVector.PLAZA:
				return plaza;
			default:
				return water;
		}
	}

	private int road(int kind) {
		switch (kind) {
			case YoldaVector.MOTORWAY:
			case YoldaVector.TRUNK:
				return fast;
			case YoldaVector.PRIMARY:
				return major;
			case YoldaVector.SECONDARY:
			case YoldaVector.TERTIARY:
				return middle;
			default:
				return minor;
		}
	}

	/** Yol bu yakınlıkta görünür mü (kalabalık olmasın). */
	static int from(int kind, boolean ramp) {
		switch (kind) {
			case YoldaVector.MOTORWAY:
				return ramp ? 12 : 5;
			case YoldaVector.TRUNK:
				return ramp ? 13 : 6;
			case YoldaVector.PRIMARY:
				return ramp ? 13 : 9;
			case YoldaVector.SECONDARY:
				return 11;
			case YoldaVector.TERTIARY:
				return 12;
			case YoldaVector.MINOR:
				return 13;
			case YoldaVector.SERVICE:
				return 15;
			case YoldaVector.PATH:
				return 16;
			default:
				return 0;
		}
	}

	/** Yolun genişliği (px). {@code meter}: bir metre kaç px, {@code d}: ekran yoğunluğu. */
	static float width(int kind, boolean ramp, double zoom, double meter, float d) {
		float real, low;
		switch (kind) {
			case YoldaVector.MOTORWAY:
				real = 15;
				low = (float) (1.6 + Math.max(0, zoom - 7) * .52);
				break;
			case YoldaVector.TRUNK:
				real = 14;
				low = (float) (1.3 + Math.max(0, zoom - 8) * .55);
				break;
			case YoldaVector.PRIMARY:
				real = 13;
				low = (float) (1.1 + Math.max(0, zoom - 9) * .55);
				break;
			case YoldaVector.SECONDARY:
				real = 12;
				low = (float) (1 + Math.max(0, zoom - 11) * .7);
				break;
			case YoldaVector.TERTIARY:
				real = 10.5f;
				low = (float) (.9 + Math.max(0, zoom - 12) * .8);
				break;
			case YoldaVector.MINOR:
				real = 8.5f;
				low = (float) (.7 + Math.max(0, zoom - 13) * .9);
				break;
			case YoldaVector.SERVICE:
				real = 5;
				low = (float) (.6 + Math.max(0, zoom - 15) * .7);
				break;
			default:
				real = 2.4f;
				low = 1.1f;
		}
		float w = (float) Math.max(low * d, real * meter);
		return ramp ? (w * .62f) : w;
	}

	/**
	 * Kareyi sırasıyla çizer: alanlar, su, bina izleri, tüneller, yollar, köprüler, ray ve sınırlar.
	 *
	 * @param zoom  çizilen karenin yakınlığı
	 * @param meter bir metre kaç px
	 * @param unit  bir kare birimi kaç px
	 * @param box   görünen parça (kare biriminde: sol, üst, sağ, alt); dışındakiler atlanır
	 */
	void draw(Pen pen, YoldaVector.Tile t, int zoom, double meter, float d, float unit, int[] box) {
		for (YoldaVector.Shape s : t.areas) {
			if (out(s, box) || ((s.kind == YoldaVector.SCHOOL) && (zoom < 13))) continue;
			pen.fill(s, area(s.kind));
		}
		float hair = Math.max(1, .8f * d);
		for (YoldaVector.Shape s : t.lines) {
			if ((s.kind == YoldaVector.STREAM) && !out(s, box)) pen.line(s, water, Math.max(hair, (float) (3 * meter)), 0, true);
			else if ((s.kind == YoldaVector.RUNWAY) && !out(s, box)) pen.line(s, middle, Math.max(hair, (float) (30 * meter)), 0, false);
		}
		if (zoom >= 15) for (YoldaVector.Block b : t.blocks) if (!out(b, box)) pen.fill(b, footprint);
		roads(pen, t.lines, zoom, meter, d, box, -1);
		roads(pen, t.lines, zoom, meter, d, box, 0);
		arrows(pen, t, zoom, meter, d, unit, box, 0);
		if (zoom >= 11) for (YoldaVector.Shape s : t.lines) {
			if ((s.kind != YoldaVector.RAIL) || (s.level < 0) || out(s, box)) continue;
			float w = Math.max(1.1f * d, (float) (1.6 * meter));
			pen.line(s, rail, w, 0, false);
			if (zoom >= 15) pen.line(s, rail, w * 2.6f, .5f, false); // traversler
		}
		roads(pen, t.lines, zoom, meter, d, box, 1);
		arrows(pen, t, zoom, meter, d, unit, box, 1);
		for (YoldaVector.Shape s : t.lines) {
			if (out(s, box)) continue;
			if ((s.kind == YoldaVector.FERRY) && (zoom >= 13)) pen.line(s, alpha(sea, .3f), hair, 6, false);
			else if (s.kind == YoldaVector.BORDER) pen.line(s, border, 1.5f * d, 0, true);
			else if ((s.kind == YoldaVector.PROVINCE) && (zoom >= 7)) pen.line(s, alpha(border, .45f), hair, 4, false);
		}
	}

	/** Tek yönlü yolların okları: yol boyunca eşit aralıklı, yol adının altına girmez, keskin dönüşe konmaz. */
	private void arrows(Pen pen, YoldaVector.Tile t, int zoom, double meter, float d, float unit, int[] box, int level) {
		if (zoom < 16) return;
		for (YoldaVector.Shape s : t.lines) {
			if (s.kind > YoldaVector.MOTORWAY) break; // yollar başta sıralı
			if ((s.oneway == 0) || (s.level != level) || (s.kind == YoldaVector.PATH) || (zoom < from(s.kind, s.ramp)) || out(s, box)) continue;
			float w = width(s.kind, s.ramp, zoom, meter, d);
			if (w < 6.5f * d) continue; // dar yolda ok leke gibi durur
			float tall = Math.max(8 * d, Math.min(13 * d, w * .9f)), wide = Math.min(8 * d, w * .55f);
			double half = tall / unit / 2, len = 0;
			int n = s.pts.length / 2;
			for (int i = 1; i < n; i++) len += Math.hypot(s.pts[i * 2] - s.pts[i * 2 - 2], s.pts[i * 2 + 1] - s.pts[i * 2 - 1]);
			if (len < half * 5) continue;
			int road = road(s.kind), color = day ? mix(road, 0xFF3C4454, .62f) : mix(road, 0xFFFFFFFF, .5f), count = Math.max(1, (int) Math.round(len * unit / (110 * d)));
			double step = len / count;
			for (int k = 0; k < count; k++) {
				for (double shift : SHIFT) {
					double[] a = at(s.pts, (k + .5 + shift) * step - half), b = at(s.pts, (k + .5 + shift) * step + half);
					double x = (a[0] + b[0]) / 2, y = (a[1] + b[1]) / 2, dx = b[0] - a[0], dy = b[1] - a[1], m = Math.hypot(dx, dy);
					if (m < half * 1.9) continue; // dönemeç
					if ((x < half) || (y < half) || (x > YoldaVector.EXT - half) || (y > YoldaVector.EXT - half)) continue; // yandaki kare yarısını çizmezdi
					dx /= m;
					dy /= m;
					if (named(t.labels, x, y, dx, dy, half, d / unit)) continue;
					int way = (s.oneway < 0) ? -1 : 1;
					pen.arrow(x, y, dx * way, dy * way, tall, wide, color);
					break;
				}
			}
		}
	}

	/** Yer doluysa ok yol boyunca biraz kayar. */
	private static final double[] SHIFT = {0, .3, -.3};

	/** Çizginin başından {@code far} uzaktaki noktası. */
	private static double[] at(short[] p, double far) {
		int n = p.length / 2;
		for (int i = 1; i < n; i++) {
			double ax = p[i * 2 - 2], ay = p[i * 2 - 1], ex = p[i * 2] - ax, ey = p[i * 2 + 1] - ay, l = Math.hypot(ex, ey);
			if ((l > 0) && ((far <= l) || (i == n - 1))) {
				double u = Math.max(0, Math.min(1, far / l));
				return new double[]{ax + ex * u, ay + ey * u};
			}
			far -= l;
		}
		return new double[]{p[p.length - 2], p[p.length - 1]};
	}

	/** Bu yolun adı tam burada mı yazıyor. {@code dp}: bir dp kaç kare birimi. */
	private static boolean named(List<YoldaVector.Label> l, double x, double y, double dx, double dy, double half, double dp) {
		for (YoldaVector.Label b : l) {
			if ((b.kind != YoldaVector.ROAD) && (b.kind != YoldaVector.SHIELD)) continue;
			double ex = x - b.x, ey = y - b.y, reach = half + (b.text.length() * 3.6 + 8) * dp;
			if ((Math.abs(ex) > reach) || (Math.abs(ey) > reach)) continue;
			if ((Math.abs(ex * b.dx + ey * b.dy) < reach) && (Math.abs(ex * b.dy - ey * b.dx) < 9 * dp)) return true;
		}
		return false;
	}

	private static boolean out(YoldaVector.Shape s, int[] b) {
		return (s.x1 < b[0]) || (s.x0 > b[2]) || (s.y1 < b[1]) || (s.y0 > b[3]);
	}

	/** Bir kattaki yollar: önce hepsinin kenarı, sonra içi (kavşaklar birleşik görünsün); önemliler üstte. */
	private void roads(Pen pen, List<YoldaVector.Shape> l, int zoom, double meter, float d, int[] box, int level) {
		boolean tunnel = level < 0;
		for (int pass = tunnel ? 1 : 0; pass < 2; pass++) {
			for (YoldaVector.Shape s : l) {
				if (s.kind > YoldaVector.MOTORWAY) break; // yollar başta sıralı
				if ((s.level != level) || (zoom < from(s.kind, s.ramp)) || out(s, box)) continue;
				float w = width(s.kind, s.ramp, zoom, meter, d);
				if (s.kind == YoldaVector.PATH) {
					if (pass == 1) pen.line(s, tunnel ? alpha(path, .4f) : path, w, 2, false);
					continue;
				}
				if (pass == 0) {
					if (w >= 2.2f * d) pen.line(s, (level > 0) ? mix(edge, 0xFF000000, day ? .12f : .3f) : edge, w + Math.max(1.6f, 1.3f * d), 0, level == 0);
				} else pen.line(s, tunnel ? alpha(road(s.kind), .38f) : road(s.kind), w, 0, true);
			}
		}
	}
}
