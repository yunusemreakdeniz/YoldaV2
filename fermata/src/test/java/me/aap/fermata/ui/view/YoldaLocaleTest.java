package me.aap.fermata.ui.view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class YoldaLocaleTest {
	@Test
	public void telefonBaskaDildeyseTurkce() {
		assertEquals(new Locale("tr", "TR"), YoldaLocale.wanted(null, Locale.US));
		assertEquals(new Locale("tr", "TR"), YoldaLocale.wanted(null, Locale.GERMANY));
	}

	@Test
	public void turkceTelefonaDokunulmaz() {
		assertNull(YoldaLocale.wanted(null, new Locale("tr", "TR")));
		assertNull(YoldaLocale.wanted(null, new Locale("tr", "CY")));
	}

	@Test
	public void secilenDilGecerli() {
		assertEquals(Locale.GERMAN, YoldaLocale.wanted(Locale.GERMAN, new Locale("tr", "TR")));
	}

	/** Türkçe telefonda "FILL".toLowerCase() "fıll" olur: YouTube ekrana oturtma ayarı bu yüzden işlemiyordu (31 Ara). */
	@Test
	public void sabitAdlarTurkceKucukHarfeCevrilmez() throws IOException {
		List<String> bad = new ArrayList<>();
		for (File f : files(".java")) {
			if (read(f).contains("name().toLowerCase()") || read(f).contains("name().toUpperCase()")) bad.add(f.getName());
		}
		assertEquals(List.of(), bad);
	}

	/** Tarayıcı ve YouTube ayarlarının Türkçesi hiç yoktu, hepsi İngilizce görünüyordu (31 Ara). */
	@Test
	public void herMetninTurkcesiVar() throws IOException {
		Pattern p = Pattern.compile("<string name=\"([^\"]+)\"([^>]*)>([^<]*)<");
		List<String> bad = new ArrayList<>();
		int seen = 0;
		for (File f : files("strings.xml")) {
			if (!f.getParentFile().getName().equals("values")) continue;
			File tr = new File(f.getParentFile().getParentFile(), "values-tr/strings.xml");
			String t = tr.isFile() ? read(tr) : "";
			for (Matcher m = p.matcher(read(f)); m.find(); ) {
				seen++;
				if (m.group(2).contains("translatable=\"false\"") || m.group(3).isBlank() || m.group(3).startsWith("@")) continue;
				if (!t.contains("name=\"" + m.group(1) + "\"")) bad.add(f.getPath() + ":" + m.group(1));
			}
		}
		org.junit.Assert.assertTrue("Metin dosyaları bulunamadı", seen > 100);
		assertEquals(List.of(), bad);
	}

	private static List<File> files(String end) throws IOException {
		List<File> l = new ArrayList<>();
		for (String root : new String[]{"src", "../modules", "../depends/utils/src"}) {
			try (Stream<Path> s = Files.walk(new File(root).toPath())) {
				l.addAll(s.filter(x -> x.toString().endsWith(end)).map(Path::toFile)
						.filter(x -> !x.getPath().replace('\\', '/').contains("/build/") && !x.getPath().contains("est" + File.separator + "java"))
						.collect(Collectors.toList()));
			}
		}
		return l;
	}

	private static String read(File f) throws IOException {
		return new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
	}
}
