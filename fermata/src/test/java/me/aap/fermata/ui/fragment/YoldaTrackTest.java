package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.List;
import java.util.Random;

/** Gürültülü konumla sürüş benzetimi: araç doğru yere oturur, yanlış yola girince birkaç saniyede anlaşılır. */
public class YoldaTrackTest {
	private static final double LA = 41, M = 1 / 111_320d, K = M / Math.cos(Math.toRadians(LA));

	/** {doğuya m, kuzeye m} noktalarından yol. */
	private static YoldaRoute.Plan plan(double[]... xy) {
		double[] q = new double[xy.length * 2];
		for (int i = 0; i < xy.length; i++) {
			q[i * 2] = LA + xy[i][1] * M;
			q[i * 2 + 1] = 29 + xy[i][0] * K;
		}
		int[] c = YoldaRoute.cum(q);
		return new YoldaRoute.Plan("Ev", q, c, c[c.length - 1], 600, 0, false, List.of(new YoldaRoute.Step(c[c.length - 1], 0, 0, "Ev", true)), List.of(), List.of());
	}

	/** Bölünmüş yol: 1 km doğuya, geri dönüş, 20 m kuzeydeki karşı şeritten 1,6 km batıya. */
	private static YoldaRoute.Plan turnBack() {
		return plan(new double[]{0, 0}, new double[]{500, 0}, new double[]{1000, 0}, new double[]{1010, 10}, new double[]{1000, 20}, new double[]{400, 20}, new double[]{-600, 20});
	}

	private static YoldaTrack.Fix fix(YoldaTrack t, double x, double y, double sp, double head, double run) {
		return t.step(LA + y * M, 29 + x * K, sp, head, run, Integer.MAX_VALUE);
	}

	@Test
	public void karsiSerideAtlamaz() {
		YoldaRoute.Plan p = turnBack();
		for (int seed = 0; seed < 40; seed++) {
			Random r = new Random(seed);
			YoldaTrack t = new YoldaTrack(p, true);
			double run = 0;
			for (double m = 0; m < p.meters() - 20; m += run) {
				boolean light = (m > 300) && (m < 316); // ışıkta 40 sn
				for (int i = 0; i < (light ? 40 : 1); i++) {
					double[] q = YoldaRoute.at(p, m);
					double sp = light ? 0 : 14;
					YoldaTrack.Fix f = t.step(q[0] + r.nextGaussian() * 7 * M, q[1] + r.nextGaussian() * 7 * K, sp, (q[2] + r.nextGaussian() * 8 + 360) % 360, sp, Integer.MAX_VALUE);
					assertFalse(seed + ": yoldayken yeniden hesapladı, " + m + " " + f.why(), f.reroute());
					assertEquals(seed + ": yanlış yere oturdu", m, f.snap().at(), 60);
				}
				run = 14;
			}
		}
	}

	@Test
	public void donusuKacirinca() {
		YoldaRoute.Plan p = plan(new double[]{0, 0}, new double[]{1000, 0}, new double[]{1000, 1000});
		YoldaTrack t = new YoldaTrack(p, true);
		int late = -1;
		for (double x = 700; (x < 1300) && (late < 0); x += 14) if (fix(t, x, 0, 14, 90, 14).reroute()) late = (int) x - 1000;
		assertTrue("düz gidince geç anladı: " + late, (late > 0) && (late <= 100));
	}

	@Test
	public void tersYone() {
		YoldaRoute.Plan p = plan(new double[]{0, 0}, new double[]{1000, 0}, new double[]{1000, 1000});
		YoldaTrack t = new YoldaTrack(p, true);
		int n = 0;
		for (double x = 500; x > 300; x -= 10, n++) if (fix(t, x, 3, 10, 270, 10).reroute()) break;
		assertTrue("ters yön " + n + " konumda anlaşıldı", n <= 4);
	}

	@Test
	public void yanYola() {
		YoldaRoute.Plan p = plan(new double[]{0, 0}, new double[]{5000, 0});
		YoldaTrack t = new YoldaTrack(p, true); // 120 m yandaki paralel yoldan, yola hiç çıkmadan
		assertEquals(YoldaTrack.State.APART, fix(t, 0, 120, 12, 90, 0).state());
		int at = -1;
		for (int x = 12; (x < 1500) && (at < 0); x += 12) if (fix(t, x, 120, 12, 90, 12).reroute()) at = x;
		assertTrue("yan yolda " + at + " m sonra", (at > 0) && (at < 450));
		YoldaTrack k = new YoldaTrack(p, false); // sürerken gelen yol uzaktaysa beklenmez
		int n = 0;
		while (!fix(k, n * 12, 120, 12, 90, 12).reroute()) n++;
		assertTrue(n <= 3);
	}

	@Test
	public void beklemeUzar() {
		assertEquals(5000, YoldaTrack.again(0));
		assertEquals(10_000, YoldaTrack.again(1));
		assertEquals(30_000, YoldaTrack.again(9));
	}

	/** Trafik yoklaması: %90'ı aynı ama önde başka sokağa giren yol, sürülen yol sayılmaz. */
	@Test
	public void benzeyenYolSessizceGecmez() {
		YoldaRoute.Plan p = plan(new double[]{0, 0}, new double[]{1000, 0}, new double[]{12_000, 0});
		YoldaRoute.Plan q = plan(new double[]{0, 0}, new double[]{1000, 0}, new double[]{1000, 200}, new double[]{1400, 200}, new double[]{1400, 0}, new double[]{12_000, 0});
		assertEquals(0, YoldaGuide.current(p, 0, List.of(p)));
		assertEquals(-1, YoldaGuide.current(p, 0, List.of(q)));
		assertEquals("karşı şerit aynı yol değil", 0, YoldaRoute.same(p, 0, plan(new double[]{12_000, 15}, new double[]{0, 15})), .01);
	}

	@Test
	public void yonluSorgu() {
		assertEquals("&bearings=91,60;", YoldaRoute.bearings(90.6, 0));
		assertEquals("&bearings=0,60;;", YoldaRoute.bearings(359.8, 1));
	}
}
