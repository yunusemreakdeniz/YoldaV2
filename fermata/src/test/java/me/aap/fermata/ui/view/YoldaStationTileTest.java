package me.aap.fermata.ui.view;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class YoldaStationTileTest {
	/** Kısa sondaki sözcük öncekine bağlanır; uzun adda bağlanmaz ki sözcük ortasından bölünmesin. */
	@Test
	public void adBolunmez() {
		assertEquals("TRT Radyo\u00A01", YoldaStationTile.glue("TRT Radyo 1"));
		assertEquals("TRT\u00A0FM", YoldaStationTile.glue("TRT FM"));
		assertEquals("DamarTurk FM", YoldaStationTile.glue("DamarTurk FM"));
		assertEquals("Megasite", YoldaStationTile.glue("Megasite"));
	}
}
