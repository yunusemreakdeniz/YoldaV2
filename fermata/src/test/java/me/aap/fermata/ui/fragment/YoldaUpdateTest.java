package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

/** Uygulama içi güncelleme: sürüm numarası ve GitHub sürüm listesinden seçim. */
public class YoldaUpdateTest {
	private static final String JS = "[{\"tag_name\":\"v2-226\",\"draft\":true,\"assets\":[{\"name\":\"YoldaV2-226.apk\","
			+ "\"browser_download_url\":\"https://github.com/x/226.apk\",\"size\":1}]},"
			+ "{\"tag_name\":\"v2-225\",\"assets\":[{\"name\":\"YoldaV2-225.apk\",\"browser_download_url\":\"https://github.com/x/225.apk\","
			+ "\"size\":102760448}]},"
			+ "{\"tag_name\":\"v2-224\",\"assets\":[{\"name\":\"YoldaV2-224.apk\",\"browser_download_url\":\"https://github.com/x/224.apk\","
			+ "\"size\":1}]},{\"tag_name\":\"v2-227\",\"assets\":[]}]";

	@Test
	public void numara() {
		assertEquals(224, YoldaUpdate.buildNumber("2.0.2-yolda.224"));
		assertEquals(0, YoldaUpdate.buildNumber("2.0.2"));
		assertEquals(0, YoldaUpdate.buildNumber(null));
		assertEquals(225, YoldaUpdate.tagNumber("v2-225"));
		assertEquals(-1, YoldaUpdate.tagNumber("v1.0"));
		org.junit.Assert.assertFalse("numarasız derlemede açılışta sorulmaz", YoldaUpdate.autoCheck(0));
		org.junit.Assert.assertTrue(YoldaUpdate.autoCheck(227));
	}

	@Test
	public void secim() throws Exception {
		// taslak (226) ve APK'sız (227) atlanır; en yeni APK'lı 225
		String[] p = YoldaUpdate.pick(JS, 224);
		assertArrayEquals(new String[]{"v2-225", "https://github.com/x/225.apk", "98"}, java.util.Arrays.copyOf(p, 3));
		assertEquals("98", String.valueOf(Math.round(Long.parseLong(p[3]) / 1048576.0)));
		assertNull("güncel", YoldaUpdate.pick(JS, 225));
		assertEquals("v2-225", YoldaUpdate.pick(JS, 0)[0]);
	}

	/** Kullanıcı isteği (27 Ara): indirilen güncelleme yeniden indirilmesin; eksik ya da bozuk dosya kurulmasın. */
	@Test
	public void indirilenDosyaSaklanir() throws Exception {
		java.io.File f = java.io.File.createTempFile("Yolda-", ".apk");
		try {
			java.nio.file.Files.write(f.toPath(), "abc".getBytes("US-ASCII"));
			String sha = "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad";
			assertEquals(true, YoldaUpdate.whole(f, 3, sha));
			assertEquals(true, YoldaUpdate.whole(f, 3, ""));
			assertEquals("yarım dosya", false, YoldaUpdate.whole(f, 4, ""));
			assertEquals("bozuk dosya", false, YoldaUpdate.whole(f, 3, sha.replace('b', 'c')));
		} finally {
			f.delete();
		}
		assertEquals("kurulmuş sürüm silinir", true, YoldaUpdate.stale("Yolda-v2-427.apk", 427, null));
		assertEquals("bekleyen sürüm kalır", false, YoldaUpdate.stale("Yolda-v2-428.apk", 427, null));
		assertEquals(false, YoldaUpdate.stale("Yolda-v2-428.apk", 427, "v2-428"));
		assertEquals("daha yenisi çıktı", true, YoldaUpdate.stale("Yolda-v2-428.apk", 427, "v2-429"));
		assertEquals("süren indirme", false, YoldaUpdate.stale("Yolda-v2-428.apk123.incomplete", 427, "v2-428"));
	}
}
