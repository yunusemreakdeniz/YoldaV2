package me.aap.fermata.ui.view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import me.aap.fermata.ui.fragment.YoldaDeck;

/** Kartların canlı sahneleri: hiçbir kart sönük kalmasın, kutular sırayla canlansın. */
public class YoldaSceneTest {
	@Test
	public void herKartinSahnesiVar() throws Exception {
		int n = 0;
		for (Field f : YoldaDeck.class.getDeclaredFields()) {
			if ((f.getType() != String.class) || !Modifier.isPublic(f.getModifiers()) || !Modifier.isStatic(f.getModifiers())) continue;
			String type = (String) f.get(null);
			boolean own = type.equals(YoldaDeck.MUSIC) || type.equals(YoldaDeck.WEATHER) || type.equals(YoldaDeck.NAV); // kapak, gökyüzü, yol
			assertEquals(f.getName(), !own, YoldaScene.has(type));
			n++;
		}
		assertTrue("tür sayısı " + n, n >= 35);
	}

	@Test
	public void kutularSiraylaCanlanir() {
		for (long now = 0; now < 30_000; now += 70) {
			int awake = 0;
			for (int i = 0; i < 4; i++) {
				long nap = YoldaScene.nap(now, i);
				if (nap == 0) awake++;
				else {
					assertEquals(0, YoldaScene.wake(now, i), 0);
					assertEquals("uyandığında sırası gelmiş olmalı", 0, YoldaScene.nap(now + nap, i));
				}
			}
			assertEquals(1, awake);
		}
	}
}
