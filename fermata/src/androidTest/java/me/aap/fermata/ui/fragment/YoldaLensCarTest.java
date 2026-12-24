package me.aap.fermata.ui.fragment;

import org.junit.Before;

import me.aap.fermata.ui.view.YoldaGlass;

/** Araç benzetimi Mercekli Liquid'de; "PERF" satırları {@link YoldaCarSimTest} (Klasik) ile karşılaştırılır. */
public class YoldaLensCarTest extends YoldaLiquidCarTest {
	@Before
	@Override
	public void start() throws Exception {
		super.start();
		shotPrefix = "lens_";
		YoldaGlass.setStyle(ctx(), YoldaGlass.LENS);
	}
}
