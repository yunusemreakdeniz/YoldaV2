package me.aap.fermata.ui.fragment;

import org.junit.After;
import org.junit.Before;

import me.aap.fermata.ui.view.YoldaGlass;

/**
 * Araç benzetimi Liquid cam görünümünde: {@link YoldaCarSimTest}'in bütün denetimleri yeniden koşar. "PERF" satırları
 * Klasik koşuyla karşılaştırılır (bellek, boşta iş yükü, kaydırma kareleri).
 */
public class YoldaLiquidCarTest extends YoldaCarSimTest {
	@Before
	@Override
	public void start() throws Exception {
		shotPrefix = "liquid_";
		YoldaGlass.setLiquid(ctx(), true);
		super.start();
	}

	@After
	@Override
	public void stop() throws Exception {
		YoldaGlass.setLiquid(ctx(), false);
		shotPrefix = "";
		super.stop();
	}
}
