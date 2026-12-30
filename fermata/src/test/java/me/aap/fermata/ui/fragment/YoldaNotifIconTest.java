package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.File;
import java.nio.file.Files;

/** Bildirim çubuğundaki simge Yolda'nın "Y"si olmalı; eski üçgen simge geri gelmesin. */
public class YoldaNotifIconTest {
	@Test
	public void bildirimSimgesiYolda() throws Exception {
		File res = new File("src/main/res");
		String x = new String(Files.readAllBytes(new File(res, "drawable/notification.xml").toPath()), "UTF-8");
		assertTrue("tek çizim olmalı", x.contains("<vector"));
		assertFalse("başka çizime bağlı", x.contains("@drawable/"));
		assertEquals("Y iki çizgiden oluşur", 2, x.split("<path", -1).length - 1);
		File[] dirs = res.listFiles(d -> d.getName().startsWith("drawable"));
		assertTrue(dirs != null && dirs.length > 0);
		for (File d : dirs) {
			for (String n : new String[]{"fermata_l.xml", "fermata_s.xml"})
				assertFalse("eski simge: " + d.getName() + "/" + n, new File(d, n).exists());
			if (!d.getName().equals("drawable"))
				assertFalse("notification başka klasörde eziliyor: " + d.getName(), new File(d, "notification.xml").exists());
		}
	}
}
