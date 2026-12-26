package me.aap.fermata.addon;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.List;

import me.aap.fermata.BuildConfig;
import me.aap.utils.pref.BasicPreferenceStore;

/**
 * Otomatik altyazı ve çeviri kitaplıkları pakette yok: eklenti listesinde görünmemeli, eskiden
 * açılmış ayar da hiçbir şeyi çalıştırmaya kalkmamalı.
 */
public class YoldaAddonsTest {

	@Test
	public void cikarilanlarListedeYok() {
		List<String> gone = List.of("whisper", "opusmt", "mlkit", "subgen", "translate");
		for (AddonInfo i : BuildConfig.ADDONS) {
			assertFalse(i.moduleName, gone.contains(i.moduleName));
			for (String d : i.depends) assertFalse(i.moduleName + " -> " + d, gone.contains(d));
		}
	}

	@Test
	public void gerekliEklentilerDuruyor() {
		for (String m : List.of("tv", "web")) {
			boolean found = false;
			for (AddonInfo i : BuildConfig.ADDONS) found |= m.equals(i.moduleName);
			assertTrue(m, found);
		}
	}

	@Test
	public void eskiAyarKapaliOkunur() {
		BasicPreferenceStore ps = new BasicPreferenceStore();
		ps.applyBooleanPref(me.aap.utils.pref.PreferenceStore.Pref.b("SG_ENABLED", false), true);
		assertFalse(ps.getBooleanPref(SubGenAddon.ENABLED));
	}
}
