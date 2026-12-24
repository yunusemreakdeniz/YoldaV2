package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class YoldaMemWatchTest {

	@Test
	public void esikler() {
		assertEquals(300, YoldaMemWatch.nextThreshold(190));
		assertEquals(400, YoldaMemWatch.nextThreshold(300));
		assertEquals(400, YoldaMemWatch.nextThreshold(345));
		assertEquals(600, YoldaMemWatch.nextThreshold(560));
	}

	@Test
	public void bosaltmaZamani() {
		assertFalse(YoldaMemWatch.reliefDue(419, -1, 100)); // eşiğin altında
		assertTrue(YoldaMemWatch.reliefDue(420, -1, 20)); // ilk kez
		assertFalse(YoldaMemWatch.reliefDue(700, 9 * 60_000L, 100)); // çok sık değil
		assertTrue(YoldaMemWatch.reliefDue(700, 10 * 60_000L, 100));
		assertFalse(YoldaMemWatch.reliefDue(700, 10 * 60_000L, 5)); // işe yaramadıysa daha seyrek
		assertTrue(YoldaMemWatch.reliefDue(700, 30 * 60_000L, 5));
	}
}
