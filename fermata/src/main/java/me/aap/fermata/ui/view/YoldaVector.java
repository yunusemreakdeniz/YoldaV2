package me.aap.fermata.ui.view;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Haritanın çizgi verisi (vektör kare, OpenMapTiles düzeni). Sunucudan gelen baytlar burada yol, su, park, bina ve yazı
 * parçalarına ayrılır; Android'e bağlı değildir. Koordinatlar karenin içinde 0..{@link #EXT} (kenarda biraz taşar).
 */
final class YoldaVector {
	static final int EXT = 4096;
	/** Verinin en ayrıntılı yakınlığı: daha yakını aynı veriden çizilir. */
	static final int MAX_Z = 14;

	// Alanlar (küçükten büyüğe çizilir)
	static final int FARM = 0, GRASS = 1, WOOD = 2, SAND = 3, TOWN = 4, INDUSTRY = 5, SCHOOL = 6, HOSPITAL = 7, GRAVE = 8, PITCH = 9, WATER = 10, APRON = 11,
			PLAZA = 12;
	// Yollar (önemsizden önemliye)
	static final int PATH = 0, SERVICE = 1, MINOR = 2, TERTIARY = 3, SECONDARY = 4, PRIMARY = 5, TRUNK = 6, MOTORWAY = 7;
	// Yol olmayan çizgiler
	static final int RAIL = 8, FERRY = 9, STREAM = 10, BORDER = 11, PROVINCE = 12, RUNWAY = 13;
	// Yazılar
	static final int COUNTRY = 0, STATE = 1, CITY = 2, TOWNNAME = 3, SUBURB = 4, VILLAGE = 5, SEA = 6, ROAD = 7, SHIELD = 8, POI = 9, HOUSE = 10, EXIT = 11, AIRPORT = 12,
			PEAK = 13;

	/** Bir alan ya da çizgi: noktaları ve sınır kutusu. */
	static class Shape {
		int kind;
		/** Çizgide: -1 tünel, 0 zemin, 1 köprü. */
		int level;
		boolean ramp;
		/** Tek yön: 1 çizim yönünde, -1 tersine, 0 çift yön. */
		int oneway;
		short[] pts;
		/** Halkaların bittiği yer (nokta sayısı olarak); çizgide tek parça. */
		int[] ends;
		int x0, y0, x1, y1;

		void box() {
			x0 = y0 = Integer.MAX_VALUE;
			x1 = y1 = Integer.MIN_VALUE;
			for (int i = 0; i < pts.length; i += 2) {
				x0 = Math.min(x0, pts[i]);
				x1 = Math.max(x1, pts[i]);
				y0 = Math.min(y0, pts[i + 1]);
				y1 = Math.max(y1, pts[i + 1]);
			}
		}
	}

	/** Bina: ayak izi, yüksekliği ve çatısının üçgenleri. */
	static final class Block extends Shape {
		float height, base;
		/** Çatı üçgenleri (dış halkanın nokta sıraları); ilk gerektiğinde hesaplanır. */
		short[] roof;
	}

	static final class Label {
		int kind;
		String text;
		/** Yerin türü (cafe, fuel, …) ya da yolun sınıfı. */
		String type;
		int x, y, rank;
		/** Yol yazısı: yolun buradaki yönü ve düz gittiği uzunluk (kare birimi). */
		float dx, dy, run;
	}

	static final class Tile {
		final List<Shape> areas = new ArrayList<>(), lines = new ArrayList<>();
		final List<Block> blocks = new ArrayList<>();
		final List<Label> labels = new ArrayList<>();
		/** Bellekteki yaklaşık yeri (bayt). */
		int bytes;
	}

	private YoldaVector() {
	}

	// ---- baytlar ----

	private static final class In {
		final byte[] b;
		int p, end;

		In(byte[] b, int p, int end) {
			this.b = b;
			this.p = p;
			this.end = end;
		}

		boolean more() {
			return p < end;
		}

		long var() {
			long r = 0;
			for (int s = 0; s < 64; s += 7) {
				if (p >= end) throw new IllegalArgumentException("kısa veri");
				byte c = b[p++];
				r |= (long) (c & 127) << s;
				if (c >= 0) return r;
			}
			throw new IllegalArgumentException("bozuk sayı");
		}

		int num() {
			return (int) var();
		}

		int zig() {
			int n = num();
			return (n >>> 1) ^ -(n & 1);
		}

		In sub() {
			int n = num();
			if ((n < 0) || (n > end - p)) throw new IllegalArgumentException("bozuk uzunluk");
			In i = new In(b, p, p + n);
			p += n;
			return i;
		}

		String text() {
			In i = sub();
			return new String(b, i.p, i.end - i.p, StandardCharsets.UTF_8);
		}

		void skip(int wire) {
			if (wire == 0) var();
			else if (wire == 1) p += 8;
			else if (wire == 2) sub();
			else if (wire == 5) p += 4;
			else throw new IllegalArgumentException("bozuk alan");
			if (p > end) throw new IllegalArgumentException("kısa veri");
		}
	}

	private static Object value(In i) {
		Object r = null;
		while (i.more()) {
			int k = i.num();
			switch (k >>> 3) {
				case 1:
					r = i.text();
					break;
				case 2:
					r = (double) Float.intBitsToFloat(fixed(i, 4));
					break;
				case 3: {
					long lo = fixed(i, 4) & 0xFFFFFFFFL, hi = fixed(i, 4) & 0xFFFFFFFFL;
					r = Double.longBitsToDouble(lo | (hi << 32));
					break;
				}
				case 4:
				case 5:
					r = (double) i.var();
					break;
				case 6: {
					long n = i.var();
					r = (double) ((n >>> 1) ^ -(n & 1));
					break;
				}
				case 7:
					r = (double) i.var();
					break;
				default:
					i.skip(k & 7);
			}
		}
		return r;
	}

	private static int fixed(In i, int n) {
		if (i.p + n > i.end) throw new IllegalArgumentException("kısa veri");
		int r = 0;
		for (int s = 0; s < n; s++) r |= (i.b[i.p++] & 0xFF) << (8 * s);
		return r;
	}

	// ---- çözme ----

	private static final class Layer {
		String name = "";
		int extent = EXT;
		final List<In> feats = new ArrayList<>();
		final List<String> keys = new ArrayList<>();
		final List<Object> vals = new ArrayList<>();
	}

	private static final List<String> USED = Arrays.asList("landcover", "landuse", "water", "waterway", "aeroway", "transportation", "transportation_name", "building",
			"boundary", "place", "poi", "water_name", "aerodrome_label", "mountain_peak", "housenumber");

	/** Kareyi çözer; veri bozuksa IllegalArgumentException. */
	static Tile parse(byte[] data) {
		Tile t = new Tile();
		In in = new In(data, 0, data.length);
		while (in.more()) {
			int k = in.num();
			if ((k >>> 3) != 3) {
				in.skip(k & 7);
				continue;
			}
			In l = in.sub();
			Layer y = new Layer();
			while (l.more()) {
				int f = l.num();
				switch (f >>> 3) {
					case 1:
						y.name = l.text();
						break;
					case 2:
						y.feats.add(l.sub());
						break;
					case 3:
						y.keys.add(l.text());
						break;
					case 4:
						y.vals.add(value(l.sub()));
						break;
					case 5:
						y.extent = Math.max(1, l.num());
						break;
					default:
						l.skip(f & 7);
				}
			}
			if (USED.contains(y.name)) layer(t, y);
		}
		t.lines.sort((a, b) -> Integer.compare(a.kind, b.kind));
		t.areas.sort((a, b) -> Integer.compare(a.kind, b.kind));
		t.labels.sort((a, b) -> Integer.compare(order(a), order(b)));
		int n = 0;
		for (Shape s : t.areas) n += 90 + s.pts.length * 2;
		for (Shape s : t.lines) n += 90 + s.pts.length * 2;
		for (Shape s : t.blocks) n += 110 + s.pts.length * 4;
		t.bytes = n + t.labels.size() * 110;
		return t;
	}

	/** Yer ararken önce kime yer verilir. */
	static int order(Label l) {
		switch (l.kind) {
			case COUNTRY:
				return l.rank;
			case CITY:
				return 20 + l.rank;
			case STATE:
				return 60 + l.rank;
			case SHIELD:
				return 90 + l.rank;
			case TOWNNAME:
				return 120 + l.rank;
			case AIRPORT:
				return 180 + l.rank;
			case ROAD:
				return 200 + (MOTORWAY - l.rank) * 20;
			case EXIT:
				return 235;
			case SEA:
				return 245;
			case SUBURB:
				return 290 + Math.min(99, l.rank);
			case VILLAGE:
				return 290 + Math.min(99, l.rank);
			case POI:
				return (weight(l.type) ? 300 : 420) + Math.min(400, l.rank);
			case PEAK:
				return 900;
			default:
				return 1000;
		}
	}

	private static void layer(Tile t, Layer l) {
		int[] tags = new int[64];
		for (In f : l.feats) {
			Map<String, Object> p = new HashMap<>();
			In geo = null;
			int type = 0;
			while (f.more()) {
				int k = f.num();
				switch (k >>> 3) {
					case 2: {
						In g = f.sub();
						int n = 0;
						while (g.more()) {
							if (n == tags.length) tags = Arrays.copyOf(tags, n * 2);
							tags[n++] = g.num();
						}
						for (int i = 0; i + 1 < n; i += 2) {
							if ((tags[i] < 0) || (tags[i] >= l.keys.size()) || (tags[i + 1] < 0) || (tags[i + 1] >= l.vals.size())) continue;
							p.put(l.keys.get(tags[i]), l.vals.get(tags[i + 1]));
						}
						break;
					}
					case 3:
						type = f.num();
						break;
					case 4:
						geo = f.sub();
						break;
					default:
						f.skip(k & 7);
				}
			}
			if (geo != null) feature(t, l, p, type, geo);
		}
	}

	private static String str(Map<String, Object> p, String k) {
		Object o = p.get(k);
		return (o instanceof String) ? (String) o : "";
	}

	private static int num(Map<String, Object> p, String k, int def) {
		Object o = p.get(k);
		return (o instanceof Double) ? ((Double) o).intValue() : def;
	}

	private static void feature(Tile t, Layer l, Map<String, Object> p, int type, In geo) {
		String c = str(p, "class");
		switch (l.name) {
			case "landcover":
			case "landuse": {
				int k = area(l.name, c);
				if ((k >= 0) && (type == 3)) areas(t.areas, rings(geo, l.extent, true), k);
				break;
			}
			case "water":
				if ((type == 3) && !"tunnel".equals(str(p, "brunnel"))) areas(t.areas, rings(geo, l.extent, true), WATER);
				break;
			case "waterway":
				if ((type == 2) && !"tunnel".equals(str(p, "brunnel"))) lines(t, geo, l, STREAM, p);
				break;
			case "aeroway":
				if (type == 3) areas(t.areas, rings(geo, l.extent, true), APRON);
				else if (type == 2) lines(t, geo, l, RUNWAY, p);
				break;
			case "boundary": {
				int a = num(p, "admin_level", 99);
				if ((type != 2) || (num(p, "maritime", 0) == 1) || (a > 4)) break;
				lines(t, geo, l, (a <= 2) ? BORDER : PROVINCE, p);
				break;
			}
			case "transportation": {
				int k = road(c);
				if ((k >= 0) && (type == 2)) lines(t, geo, l, k, p);
				else if ((type == 3) && (k >= 0) && (k <= MINOR)) areas(t.areas, rings(geo, l.extent, true), PLAZA);
				break;
			}
			case "building": {
				if ((type != 3) || (num(p, "hide_3d", 0) == 1)) break;
				List<Shape> to = new ArrayList<>();
				areas(to, rings(geo, l.extent, true), 0);
				for (Shape s : to) {
					Block b = new Block();
					b.pts = s.pts;
					b.ends = s.ends;
					b.box();
					b.height = Math.max(3, num(p, "render_height", 5));
					b.base = Math.max(0, num(p, "render_min_height", 0));
					if (b.base < b.height) t.blocks.add(b);
				}
				break;
			}
			default:
				label(t, l, p, c, type, geo);
		}
	}

	private static int area(String layer, String c) {
		switch (c) {
			case "farmland":
				return FARM;
			case "grass":
			case "wetland":
				return GRASS;
			case "wood":
			case "forest":
				return WOOD;
			case "sand":
			case "rock":
				return SAND;
			case "residential":
			case "suburb":
			case "neighbourhood":
			case "quarter":
				return TOWN;
			case "commercial":
			case "industrial":
			case "retail":
			case "garages":
			case "military":
			case "bus_station":
			case "railway":
			case "quarry":
				return INDUSTRY;
			case "school":
			case "university":
			case "college":
			case "education":
			case "kindergarten":
				return SCHOOL;
			case "hospital":
				return HOSPITAL;
			case "cemetery":
				return GRAVE;
			case "pitch":
			case "stadium":
			case "track":
			case "playground":
			case "theme_park":
			case "zoo":
				return PITCH;
			default:
				return -1;
		}
	}

	static int road(String c) {
		switch (c) {
			case "motorway":
				return MOTORWAY;
			case "trunk":
				return TRUNK;
			case "primary":
				return PRIMARY;
			case "secondary":
				return SECONDARY;
			case "tertiary":
				return TERTIARY;
			case "minor":
				return MINOR;
			case "service":
			case "busway":
			case "raceway":
				return SERVICE;
			case "path":
			case "track":
				return PATH;
			case "rail":
			case "transit":
				return RAIL;
			case "ferry":
				return FERRY;
			default: // yapım aşamasındaki yollar çizilmez: gidilemez
				return -1;
		}
	}

	// ---- geometri ----

	/** Halkalar / çizgi parçaları, karenin {@link #EXT} birimine çevrilmiş. */
	private static List<short[]> rings(In g, int extent, boolean close) {
		List<short[]> out = new ArrayList<>();
		short[] buf = new short[64];
		int n = 0, x = 0, y = 0;
		float k = EXT / (float) extent;
		while (g.more()) {
			int c = g.num(), op = c & 7, cnt = c >>> 3;
			if (op == 7) continue;
			if ((op != 1) && (op != 2)) throw new IllegalArgumentException("bozuk çizim");
			for (int i = 0; i < cnt; i++) {
				if (op == 1) {
					if (n >= (close ? 6 : 4)) out.add(Arrays.copyOf(buf, n));
					n = 0;
				}
				x += g.zig();
				y += g.zig();
				if (n + 2 > buf.length) buf = Arrays.copyOf(buf, n * 2);
				buf[n++] = clip(x * k);
				buf[n++] = clip(y * k);
			}
		}
		if (n >= (close ? 6 : 4)) out.add(Arrays.copyOf(buf, n));
		return out;
	}

	private static short clip(float v) {
		return (short) Math.max(-16000, Math.min(16000, Math.round(v)));
	}

	/** İşaretli alan (ekran yönünde): dış halka artı, delik eksi. */
	static double signed(short[] p) {
		double a = 0;
		int n = p.length;
		for (int i = 0, j = n - 2; i < n; j = i, i += 2) a += (double) p[j] * p[i + 1] - (double) p[i] * p[j + 1];
		return a / 2;
	}

	/** Dış halkaları delikleriyle birleştirip ayrı ayrı şekiller yapar. */
	private static void areas(List<Shape> to, List<short[]> rings, int kind) {
		List<short[]> cur = new ArrayList<>();
		for (short[] r : rings) {
			double a = signed(r);
			if (a == 0) continue;
			if ((a > 0) && !cur.isEmpty()) {
				add(to, cur, kind);
				cur.clear();
			}
			cur.add(r);
		}
		if (!cur.isEmpty()) add(to, cur, kind);
	}

	private static void add(List<Shape> to, List<short[]> rings, int kind) {
		Shape s = new Shape();
		int n = 0;
		for (short[] r : rings) n += r.length;
		s.kind = kind;
		s.pts = new short[n];
		s.ends = new int[rings.size()];
		n = 0;
		for (int i = 0; i < s.ends.length; i++) {
			short[] r = rings.get(i);
			System.arraycopy(r, 0, s.pts, n, r.length);
			n += r.length;
			s.ends[i] = n / 2;
		}
		s.box();
		to.add(s);
	}

	private static void lines(Tile t, In geo, Layer l, int kind, Map<String, Object> p) {
		String b = str(p, "brunnel");
		for (short[] r : rings(geo, l.extent, false)) {
			Shape s = new Shape();
			s.kind = kind;
			s.pts = r;
			s.level = "tunnel".equals(b) ? -1 : "bridge".equals(b) ? 1 : 0;
			s.ramp = num(p, "ramp", 0) == 1;
			s.oneway = num(p, "oneway", 0);
			s.box();
			t.lines.add(s);
		}
	}

	// ---- yazılar ----

	/** Kullanıcının okuyabileceği ad: Latin harfli değilse Latin karşılığı. */
	private static String name(Map<String, Object> p) {
		String n = str(p, "name");
		for (int i = 0; i < n.length(); i++) {
			char c = n.charAt(i);
			if (!Character.isLetter(c) || (c < 0x250)) continue;
			String l = str(p, "name:latin");
			if (l.isEmpty()) l = str(p, "name_en");
			return l.isEmpty() ? n : l;
		}
		return n;
	}

	/** Sokak adının haritada kısa yazılışı. */
	static String brief(String s) {
		return s.replaceFirst(" Caddesi$", " Cd.").replaceFirst(" (Sokağı|Sokak)$", " Sk.").replaceFirst(" (Bulvarı|Bulvar)$", " Blv.").replaceFirst(" Mahallesi$", " Mah.")
				.replaceFirst(" Otoyolu$", " Oto Yolu").trim();
	}

	/** Yolda işe yarayan yerler: önce bunlara yer verilir, sürerken yalnız bunlar görünür. */
	static boolean weight(String type) {
		switch (type) {
			case "fuel":
			case "hospital":
			case "railway":
			case "ferry_terminal":
			case "charging_station":
				return true;
			default:
				return false;
		}
	}

	private static void label(Tile t, Layer l, Map<String, Object> p, String c, int type, In geo) {
		String n = name(p);
		int rank = num(p, "rank", 99), kind = -1;
		switch (l.name) {
			case "place":
				kind = "country".equals(c) ? COUNTRY : ("state".equals(c) || "province".equals(c)) ? STATE : "city".equals(c) ? CITY : "town".equals(c) ? TOWNNAME
						: ("suburb".equals(c) || "quarter".equals(c) || "neighbourhood".equals(c)) ? SUBURB : ("village".equals(c) || "island".equals(c)) ? VILLAGE : -1;
				break;
			case "poi": {
				if (n.isEmpty()) return;
				String sub = str(p, "subclass");
				if ("gate".equals(c) || "office".equals(c) || "atm".equals(c) || "bus".equals(c) || "bollard".equals(c) || "garden".equals(c)) return;
				if ("charging_station".equals(sub)) c = sub;
				if ("tram_stop".equals(sub)) c = "tram";
				kind = POI;
				break;
			}
			case "water_name":
				kind = SEA;
				break;
			case "aerodrome_label":
				kind = AIRPORT;
				if ("military".equals(c) || "private".equals(c)) return;
				break;
			case "mountain_peak":
				kind = PEAK;
				if (rank > 1) return;
				break;
			case "housenumber":
				n = str(p, "housenumber");
				kind = HOUSE;
				break;
			case "transportation_name":
				if (type == 2) {
					roadNames(t, p, c, n, rings(geo, l.extent, false));
					return;
				}
				n = str(p, "ref");
				if (n.isEmpty() || (n.length() > 6) || !"junction".equals(str(p, "subclass"))) return;
				kind = EXIT;
				break;
			default:
		}
		if ((kind < 0) || n.isEmpty()) return;
		int x, y;
		if (type == 1) {
			if (!geo.more() || ((geo.num() & 7) != 1)) return;
			x = geo.zig();
			y = geo.zig();
		} else if (type == 2) { // deniz ve körfez adı: çizginin ortası
			List<short[]> r = rings(geo, l.extent, false);
			if (r.isEmpty()) return;
			short[] q = r.get(0);
			x = q[(q.length / 4) * 2] * l.extent / EXT;
			y = q[(q.length / 4) * 2 + 1] * l.extent / EXT;
		} else return;
		if ((x < 0) || (y < 0) || (x >= l.extent) || (y >= l.extent)) return; // komşu kare kendi yazısını getirir
		Label b = new Label();
		b.kind = kind;
		b.text = n;
		b.type = c;
		b.rank = rank;
		b.x = Math.round(x * (EXT / (float) l.extent));
		b.y = Math.round(y * (EXT / (float) l.extent));
		t.labels.add(b);
	}

	private static void roadNames(Tile t, Map<String, Object> p, String c, String name, List<short[]> parts) {
		int k = road(c);
		if ((k < 0) || (k > MOTORWAY)) return;
		String ref = str(p, "ref").replaceFirst("^([OD])(\\d)", "$1-$2"), nm = brief(name);
		boolean shield = !ref.isEmpty() && (ref.length() <= 6) && (k >= PRIMARY) && Character.isLetter(ref.charAt(0));
		if (nm.isEmpty() && !shield) return;
		for (short[] r : parts) {
			// düz giden parçaların ortasına bir yazı: dönemeçte harfler kırılmasın
			int n = r.length / 2, i = 0;
			double since = 1e9;
			while (i < n - 1) {
				double sx = r[i * 2], sy = r[i * 2 + 1], len = 0, base = 0;
				int j = i;
				while (j < n - 1) {
					double ax = r[j * 2 + 2] - r[j * 2], ay = r[j * 2 + 3] - r[j * 2 + 1], d = Math.hypot(ax, ay);
					if (d > 0) {
						double a = Math.atan2(ay, ax);
						if (len == 0) base = a;
						else if (Math.abs(Math.IEEEremainder(a - base, 2 * Math.PI)) > .3) break;
					}
					len += d;
					j++;
					if (len > 1400) break;
				}
				since += len;
				double mx = (sx + r[j * 2]) / 2, my = (sy + r[j * 2 + 1]) / 2, dx = r[j * 2] - sx, dy = r[j * 2 + 1] - sy, m = Math.hypot(dx, dy);
				if ((m > 60) && (since > 500) && (mx >= 0) && (my >= 0) && (mx < EXT) && (my < EXT)) {
					// yazı yolun tam üstünde dursun: kirişe en yakın nokta
					double best = 1e18, bx = mx, by = my;
					for (int s = i; s < j; s++) {
						double ax = r[s * 2], ay = r[s * 2 + 1], ex = r[s * 2 + 2] - ax, ey = r[s * 2 + 3] - ay, e2 = ex * ex + ey * ey;
						double u = (e2 == 0) ? 0 : Math.max(0, Math.min(1, ((mx - ax) * ex + (my - ay) * ey) / e2)), qx = ax + ex * u, qy = ay + ey * u;
						double q = Math.hypot(qx - mx, qy - my);
						if (q >= best) continue;
						best = q;
						bx = qx;
						by = qy;
					}
					if (!nm.isEmpty()) t.labels.add(road(ROAD, nm, c, k, bx, by, dx / m, dy / m, m));
					if (shield) t.labels.add(road(SHIELD, ref, c, MOTORWAY - k, r[i * 2], r[i * 2 + 1], dx / m, dy / m, m));
					since = 0;
				}
				i = Math.max(j, i + 1);
			}
		}
	}

	private static Label road(int kind, String text, String type, int rank, double x, double y, double dx, double dy, double run) {
		Label b = new Label();
		b.kind = kind;
		b.text = text;
		b.type = type;
		b.rank = rank;
		b.x = (int) Math.round(x);
		b.y = (int) Math.round(y);
		b.dx = (float) dx;
		b.dy = (float) dy;
		b.run = (float) run;
		return b;
	}

	/** Yol boyunca gereken verinin kare anahtarları: yakını ayrıntılı ({@code near} metreye dek), tamamı uzaktan. */
	static List<Long> along(double[] pts, int[] cum, int near) {
		java.util.LinkedHashSet<Long> l = new java.util.LinkedHashSet<>();
		int[][] zs = {{14, near}, {12, near * 3}, {10, Integer.MAX_VALUE}, {8, Integer.MAX_VALUE}};
		for (int[] z : zs) {
			double n = 1L << z[0], px = -1, py = -1;
			for (int i = 0; (i < cum.length) && (cum[i] <= z[1]); i++) {
				double la = Math.toRadians(pts[i * 2]), x = (pts[i * 2 + 1] + 180) / 360 * n, y = (.5 - Math.log(Math.tan(Math.PI / 4 + la / 2)) / (2 * Math.PI)) * n;
				int steps = (px < 0) ? 1 : (int) Math.ceil(Math.max(Math.abs(x - px), Math.abs(y - py)) * 4) + 1; // uzun düz parçada ara kareler atlanmasın
				for (int s = 1; s <= steps; s++) {
					double qx = (px < 0) ? x : (px + (x - px) * s / steps), qy = (py < 0) ? y : (py + (y - py) * s / steps);
					l.add(((long) z[0] << 48) | ((long) (int) qx << 24) | (int) qy);
				}
				px = x;
				py = y;
			}
		}
		return new ArrayList<>(l);
	}

	/** Bir yerin çevresinin ({@code km} yarıçap) kare anahtarları: önce uzaktan görünüş, sonra yakından uzağa ayrıntı. */
	static List<Long> around(double lat, double lon, int km) {
		List<Long> out = new ArrayList<>();
		for (int z = 6; z <= MAX_Z; z++) {
			double n = 1L << z, la = Math.toRadians(lat), x = (lon + 180) / 360 * n, y = (.5 - Math.log(Math.tan(Math.PI / 4 + la / 2)) / (2 * Math.PI)) * n;
			double r = km * n / (40_075.016 * Math.cos(la));
			List<double[]> l = new ArrayList<>();
			for (int ty = (int) Math.max(0, Math.floor(y - r)); ty <= Math.min(n - 1, y + r); ty++)
				for (int tx = (int) Math.max(0, Math.floor(x - r)); tx <= Math.min(n - 1, x + r); tx++) {
					double far = Math.hypot(Math.max(0, Math.abs(x - tx - .5) - .5), Math.max(0, Math.abs(y - ty - .5) - .5));
					if (far <= r) l.add(new double[]{far, tx, ty});
				}
			l.sort((a, b) -> Double.compare(a[0], b[0]));
			for (double[] t : l) out.add(((long) z << 48) | ((long) t[1] << 24) | (long) t[2]);
		}
		return out;
	}

	// ---- çatı ----

	/** Dış halkanın üçgenleri (kulak kesme): çatı üç boyutlu çizilirken. Delikler yok sayılır. */
	static short[] roof(Block b) {
		if (b.roof != null) return b.roof;
		int n = b.ends[0];
		while ((n > 3) && (b.pts[0] == b.pts[n * 2 - 2]) && (b.pts[1] == b.pts[n * 2 - 1])) n--;
		int[] v = new int[n];
		for (int i = 0; i < n; i++) v[i] = i;
		short[] out = new short[Math.max(0, n - 2) * 3];
		int o = 0, left = n, guard = 0;
		for (int i = 0; (left > 3) && (guard < 2 * left); ) {
			int a = v[(i + left - 1) % left], c = v[i % left], e = v[(i + 1) % left];
			if (ear(b.pts, v, left, a, c, e)) {
				out[o++] = (short) a;
				out[o++] = (short) c;
				out[o++] = (short) e;
				int at = i % left;
				System.arraycopy(v, at + 1, v, at, left - at - 1);
				left--;
				i = at;
				guard = 0;
			} else {
				i++;
				guard++;
			}
		}
		if (left == 3) {
			out[o++] = (short) v[0];
			out[o++] = (short) v[1];
			out[o++] = (short) v[2];
		}
		return b.roof = (o == out.length) ? out : Arrays.copyOf(out, o);
	}

	private static double cross(short[] p, int a, int b, int c) {
		return (double) (p[b * 2] - p[a * 2]) * (p[c * 2 + 1] - p[a * 2 + 1]) - (double) (p[b * 2 + 1] - p[a * 2 + 1]) * (p[c * 2] - p[a * 2]);
	}

	private static boolean ear(short[] p, int[] v, int n, int a, int b, int c) {
		if (cross(p, a, b, c) <= 0) return false;
		for (int i = 0; i < n; i++) {
			int q = v[i];
			if ((q == a) || (q == b) || (q == c)) continue;
			if ((cross(p, a, b, q) >= 0) && (cross(p, b, c, q) >= 0) && (cross(p, c, a, q) >= 0)) return false;
		}
		return true;
	}
}
