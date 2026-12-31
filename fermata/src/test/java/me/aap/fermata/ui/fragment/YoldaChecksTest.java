package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Kurulum ve onarım sırası, sürüm notları ve "yeni sürüm var" bilgisi. */
public class YoldaChecksTest {
	private static YoldaChecks.Check c(String id, int level) {
		return new YoldaChecks.Check(id, 0, id, "", level, false);
	}

	private final List<YoldaChecks.Check> all = List.of(c("arac", YoldaChecks.FIX), c("aa", YoldaChecks.OK), c("ekran", YoldaChecks.EXTRA),
			c("konum", YoldaChecks.FIX), c("arama", YoldaChecks.FIX));

	@Test
	public void sorunlarOnce() {
		StringBuilder b = new StringBuilder();
		for (YoldaChecks.Check x : YoldaChecks.sorted(all)) b.append(x.id()).append(' ');
		assertEquals("arac konum arama ekran aa ", b.toString());
		assertEquals(3, YoldaChecks.problems(all));
	}

	@Test
	public void siraylaOnar() {
		Set<String> tried = new HashSet<>();
		StringBuilder b = new StringBuilder();
		for (YoldaChecks.Check x; (x = YoldaChecks.next(all, tried)) != null; ) {
			b.append(x.id()).append(' ');
			tried.add(x.id());
		}
		assertEquals("Araç kurulumu en sonda, isteğe bağlılar sorulmaz", "konum arama arac ", b.toString());
	}

	@Test
	public void surumNotlari() {
		int newest = YoldaNews.ALL.get(0).build();
		assertEquals(newest, YoldaNews.forBuild(newest).get(0).build());
		assertEquals("Notu olmayan sürüm de listenin başında", newest + 3, YoldaNews.forBuild(newest + 3).get(0).build());
		assertEquals("Kuruludan yeni not gösterilmez", newest - 1, YoldaNews.forBuild(newest - 1).get(0).build());
		assertEquals(YoldaNews.ALL, YoldaNews.forBuild(0));
		int last = Integer.MAX_VALUE;
		for (YoldaNews.Note n : YoldaNews.ALL) {
			assertTrue("Yeniden eskiye", n.build() < last);
			last = n.build();
		}
	}

	/** Süsler ortak ritimde: farklı anlarda çizilenler manzarayla aynı karelere denk gelir, geçmişe kurulmaz. */
	@Test
	public void ortakRitim() {
		for (long gap : new long[]{28, 40}) { // dalga açık (saniyede 30) ve kapalı (20)
			float beat = (gap == 28) ? 33.333f : 50f;
			Set<Long> frames = new HashSet<>();
			for (long delay : new long[]{24, 28, 33, 40, 45, 50, 60, 66, 100, 160})
				for (long now = 1000; now < 1040; now++) {
					long t = me.aap.fermata.ui.view.YoldaMotion.beat(1000, now, delay, gap);
					assertTrue(delay + " ms, " + now + ": " + t, (t >= now + 6) && (t - now <= delay + beat + 10));
					frames.add(t);
				}
			for (long t : frames) {
				float k = (t + beat - gap - 1000) / beat;
				assertTrue("Vuruşta değil: " + t, Math.abs(k - Math.round(k)) < .03f);
			}
			assertEquals("Manzaranın kendi aralığı", 1000 + gap, me.aap.fermata.ui.view.YoldaMotion.beat(1000, 1000, 28, gap));
		}
	}

	/** Ritim karenin başından sayılır: çizim sırası gecikse de manzara aynı tazelemede kalır; eski ya da ilerideki an sayılmaz. */
	@Test
	public void ritimKareninBasindan() {
		for (int late = 0; late < 25; late++) assertEquals(1000, me.aap.fermata.ui.view.YoldaMotion.frame(1000, 1000 + late));
		assertEquals("Kare dışında çizim", 1500, me.aap.fermata.ui.view.YoldaMotion.frame(1000, 1500));
		assertEquals("İleri an", 1000, me.aap.fermata.ui.view.YoldaMotion.frame(1016, 1000));
	}

	@Test
	public void yeniSurum() {
		assertEquals("v2-430", YoldaUpdate.newer("v2-430", 426));
		assertNull(YoldaUpdate.newer("v2-426", 426));
		assertNull(YoldaUpdate.newer((String) null, 426));
		assertNull("Numarasız derleme", YoldaUpdate.newer("v2-430", 0));
	}
}
