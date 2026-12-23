package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class YoldaMemWatchTest {

	@Test
	public void esikler() {
		assertEquals(300, YoldaMemWatch.nextThreshold(190));
		assertEquals(400, YoldaMemWatch.nextThreshold(300));
		assertEquals(400, YoldaMemWatch.nextThreshold(345));
		assertEquals(600, YoldaMemWatch.nextThreshold(560));
	}
}
