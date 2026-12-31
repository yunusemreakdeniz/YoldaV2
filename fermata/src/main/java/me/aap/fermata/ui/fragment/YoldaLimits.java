package me.aap.fermata.ui.fragment;

import android.content.Context;
import android.os.SystemClock;

import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import me.aap.fermata.ui.fragment.YoldaRadarCore.Road;

/**
 * Yolun ilerisinde hız sınırı nerede düşüyor: haritada o noktada levha durur, "hız sınırı kaç" sorusuna da eklenir.
 * Yalnız haritada yazılı sınırlara bakılır; tahminle uyarı verilmez. Yollar tarifin önündeki birkaç kilometre için bir
 * kerede istenir (her 2-3 km'de bir), konum başına istek yok.
 */
public final class YoldaLimits {
	/** Sınırın düştüğü yer: yolun metresi ve yeni sınır. */
	public record Drop(int at, int limit, double lat, double lon) {
	}

	/** Bu kadar ilerisine bakılır (m). */
	static final int REACH = 1500;
	/** Bir istekte istenen yol (m); önde bundan az kalınca yenisi istenir. */
	static final int SPAN = 4500, KEEP = 1800;
	private static final int STEP = 25, SURE = 4;
	private static final long GAP = 20_000, FAILED = 90_000;

	/** Kendi sırası: yavaş yanıt, bulunulan yolun sınırını bekletmesin. */
	private static final ExecutorService NET = Executors.newSingleThreadExecutor();
	private static volatile List<Road> roads = new ArrayList<>();
	/** Yolları bilinen noktalar (enlem, boylam sırayla). */
	private static volatile double[] known = new double[0];
	@Nullable
	private static volatile Drop drop;
	private static volatile boolean asking;
	private static volatile long askAt, failAt;
	@Nullable
	private static List<Road> seenRoads;
	@Nullable
	private static YoldaRoute.Plan seenPlan;
	private static int seenAt, seenLimit;

	private YoldaLimits() {
	}

	/** Önde sınırın düştüğü ilk yer; yoksa ya da geçildiyse null. */
	@Nullable
	public static Drop next() {
		return drop;
	}

	/** Tarif sürerken her konumda (ana iş parçacığı). */
	static void onRoute(Context ctx, YoldaRoute.Plan p, int at) {
		if (pinned != null) return;
		if (!YoldaRadar.isEnabled(ctx)) {
			drop = null;
			return;
		}
		int lim = YoldaRadar.limitEstimated ? 0 : YoldaRadar.limit;
		List<Road> l = roads;
		Drop dr = drop;
		if ((l != seenRoads) || (p != seenPlan) || (lim != seenLimit) || (Math.abs(at - seenAt) >= 60) || ((dr != null) && (at >= dr.at()))) {
			seenRoads = l;
			seenPlan = p;
			seenLimit = lim;
			seenAt = at;
			Drop n = find(p, at, l, lim);
			if ((n != null) && ((dr == null) || (dr.limit() != n.limit()) || (YoldaRadarCore.dist(dr.lat(), dr.lon(), n.lat(), n.lon()) > 100)))
				YoldaLog.add("Hız sınırı " + (n.at() - at) + " m sonra " + n.limit() + " (şimdi " + lim + ")");
			drop = n;
		}
		if (!covered(p, at, known)) ask(p, at);
	}

	static void clear() {
		drop = null;
		seenPlan = null;
	}

	/**
	 * Yolun önünde sınırın {@code now}'dan en az 10 düştüğü ilk yer. Yolun buradaki sınırı {@code now} ile aynı değilse
	 * (yan yol, eski veri) ya da sınır önce artıyorsa null: emin olunmadan levha gösterilmez.
	 */
	@Nullable
	static Drop find(YoldaRoute.Plan p, int at, List<Road> roads, int now) {
		if ((now <= 0) || roads.isEmpty()) return null;
		int end = Math.min(p.meters(), at + REACH), from = -1, lim = 0, hits = 0;
		List<Near> near = new ArrayList<>();
		for (Road r : roads) near.add(Near.of(r));
		if (limitAt(p, at, near) != now) return null;
		for (int m = at + STEP; m <= end; m += STEP) {
			int l = limitAt(p, m, near);
			if ((l == 0) || (l == now)) {
				hits = 0;
				continue;
			}
			if (l > now) return null;
			if (l > now - 10) {
				hits = 0;
				continue;
			}
			if ((hits == 0) || (l != lim)) {
				hits = 0;
				from = m;
				lim = l;
			}
			if (++hits < SURE) continue;
			double[] q = YoldaRoute.at(p, from);
			return new Drop(from, lim, q[0], q[1]);
		}
		return null;
	}

	/** Yolun o metresindeki yazılı sınır; bilinmiyorsa 0. */
	private static int limitAt(YoldaRoute.Plan p, int m, List<Near> roads) {
		double[] q = YoldaRoute.at(p, m);
		Road best = null;
		double min = 26; // kesişen yol (30 ve üstü) hiç sayılmaz
		for (Near n : roads) {
			if (!n.has(q[0], q[1])) continue;
			double s = YoldaRadarCore.roadScore(n.road(), q[0], q[1], q[2]);
			if (s >= min) continue;
			min = s;
			best = n.road();
		}
		return ((best == null) || best.estimated()) ? 0 : best.limit();
	}

	/** Yol ve kapladığı kutu: uzaktaki yolların her parçası tek tek ölçülmesin. */
	private record Near(Road road, double la0, double la1, double lo0, double lo1) {
		static Near of(Road r) {
			double a0 = 90, a1 = -90, o0 = 180, o1 = -180;
			double[] q = r.pts();
			for (int i = 0; i + 1 < q.length; i += 2) {
				a0 = Math.min(a0, q[i]);
				a1 = Math.max(a1, q[i]);
				o0 = Math.min(o0, q[i + 1]);
				o1 = Math.max(o1, q[i + 1]);
			}
			return new Near(r, a0 - .0004, a1 + .0004, o0 - .0004, o1 + .0004);
		}

		boolean has(double la, double lo) {
			return (la >= la0) && (la <= la1) && (lo >= lo0) && (lo <= lo1);
		}
	}

	/** Öndeki {@link #KEEP} metrenin yolları biliniyor mu. */
	static boolean covered(YoldaRoute.Plan p, int at, double[] known) {
		for (int m = at; m <= Math.min(p.meters(), at + KEEP); m += 300) {
			double[] q = YoldaRoute.at(p, m);
			boolean near = false;
			for (int i = 0; !near && (i < known.length); i += 2) near = YoldaRadarCore.dist(q[0], q[1], known[i], known[i + 1]) < 120;
			if (!near) return false;
		}
		return true;
	}

	/** Yolun önündeki noktalar, 100 m arayla. */
	static double[] ahead(YoldaRoute.Plan p, int at) {
		int n = Math.max(2, (Math.min(p.meters(), at + SPAN) - at) / 100 + 1);
		double[] l = new double[n * 2];
		for (int i = 0; i < n; i++) {
			double[] q = YoldaRoute.at(p, Math.min(p.meters(), at + i * 100));
			l[i * 2] = q[0];
			l[i * 2 + 1] = q[1];
		}
		return l;
	}

	/** Hattın 25 m çevresindeki yollar. */
	static String query(double[] line) {
		StringBuilder b = new StringBuilder("[out:json][timeout:20];way(around:25");
		for (double v : line) b.append(',').append(String.format(Locale.ROOT, "%.5f", v));
		return b.append(")[\"highway\"~\"^(motorway|trunk|primary|secondary|tertiary|unclassified|residential|living_street|motorway_link|"
				+ "trunk_link|primary_link|secondary_link|tertiary_link)$\"];out tags geom;").toString();
	}

	private static void ask(YoldaRoute.Plan p, int at) {
		long now = SystemClock.elapsedRealtime();
		if (asking || ((askAt != 0) && (now - askAt < GAP)) || ((failAt != 0) && (now - failAt < FAILED))) return;
		asking = true;
		askAt = now;
		double[] line = ahead(p, at);
		NET.submit(() -> {
			try {
				JSONArray el = new JSONObject(YoldaRadar.overpass(query(line), 25_000)).getJSONArray("elements");
				roads = YoldaRadar.roadsOf(el, false);
				known = line;
				failAt = 0;
			} catch (Throwable ex) {
				failAt = SystemClock.elapsedRealtime();
				YoldaLog.add("Yolun önündeki hız sınırları alınamadı: " + ex.getClass().getSimpleName());
			} finally {
				asking = false;
			}
		});
	}

	/** Test: levha bu (null: gerçek hesap). */
	@VisibleForTesting
	@Nullable
	static Drop pinned;

	@VisibleForTesting
	static void pin(@Nullable Drop d) {
		pinned = drop = d;
	}
}
