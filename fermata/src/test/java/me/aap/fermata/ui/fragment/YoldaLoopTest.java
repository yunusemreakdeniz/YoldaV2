package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.List;
import java.util.Set;

import me.aap.fermata.ui.fragment.YoldaLoop.Mode;

/** Müzik döngüsü: sıradaki yer ve düğmenin sırası. */
public class YoldaLoopTest {

	@Test
	public void listeBasaDoner() {
		List<String> l = List.of("a", "b", "c");
		assertEquals(1, YoldaLoop.next(l, 0, Set.of()));
		assertEquals(2, YoldaLoop.next(l, 1, Set.of()));
		assertEquals(0, YoldaLoop.next(l, 2, Set.of()));
		assertEquals(0, YoldaLoop.next(List.of("a"), 0, Set.of()));
		assertEquals(0, YoldaLoop.next(l, -1, Set.of()));
	}

	/** Liste bitince arkasına eklenen benzer şarkılar döngüye girmez; onlardan biri çalıyorsa sırası sürer. */
	@Test
	public void benzerSarkilarDongudeCalmaz() {
		List<String> l = List.of("a", "b", "x", "y");
		Set<String> auto = Set.of("x", "y");
		assertEquals(1, YoldaLoop.next(l, 0, auto));
		assertEquals(0, YoldaLoop.next(l, 1, auto));
		assertEquals(3, YoldaLoop.next(l, 2, auto));
		assertEquals(0, YoldaLoop.next(l, 3, auto));
	}

	@Test
	public void dugmeSirasi() {
		assertEquals(Mode.ALL, YoldaLoop.after(Mode.OFF));
		assertEquals(Mode.ONE, YoldaLoop.after(Mode.ALL));
		assertEquals(Mode.OFF, YoldaLoop.after(Mode.ONE));
	}
}
