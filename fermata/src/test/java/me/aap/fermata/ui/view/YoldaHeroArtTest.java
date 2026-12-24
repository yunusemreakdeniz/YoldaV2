package me.aap.fermata.ui.view;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/** Hava resmi: WMO kodu doğru gökyüzüne eşlenir. */
public class YoldaHeroArtTest {
	@Test
	public void kodlarDogruResme() {
		int[] code = {0, 1, 2, 3, 45, 48, 51, 61, 65, 80, 71, 77, 85, 86, 95, 99};
		String[] sky = {"CLEAR", "PARTLY", "PARTLY", "CLOUD", "FOG", "FOG", "RAIN", "RAIN", "RAIN", "RAIN", "SNOW", "SNOW", "SNOW", "SNOW",
				"STORM", "STORM"};
		for (int i = 0; i < code.length; i++) assertEquals("kod " + code[i], sky[i], YoldaHeroArt.skyOf(code[i]).name());
	}
}
