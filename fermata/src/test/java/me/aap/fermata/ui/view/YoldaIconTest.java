package me.aap.fermata.ui.view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

public class YoldaIconTest {
	/** Her temanın ve metal tonunun simgesi listede var; tema adı değişirse mavi kalmasın. */
	@Test
	public void herTemaninSimgesiVar() {
		List<String> ids = Arrays.asList(YoldaIcon.IDS);
		for (YoldaStyle.Theme t : YoldaStyle.THEMES) {
			String id = YoldaIcon.forTheme(t.name);
			assertTrue(t.name + " → " + id, ids.contains(id));
			if (!t.name.equals("Gece") && !t.name.equals("Gece mavi")) assertTrue(t.name + " mavi kaldı", !"mavi".equals(id));
		}
		for (YoldaMetal.Tone t : YoldaMetal.TONES) assertTrue(t.name(), !"mavi".equals(YoldaIcon.forTheme("Metal " + t.name())));
		assertEquals(YoldaIcon.IDS.length + 1, YoldaIcon.options().length);
	}
}
