package me.aap.fermata.ui.fragment;

import org.junit.After;
import org.junit.Before;

import me.aap.fermata.ui.view.YoldaGlass;

/** Araç benzetimi Liquid Metal görünümünde: bütün araç denetimleri ve "PERF" ölçümleri dalgalarla. */
public class YoldaMetalCarTest extends YoldaCarSimTest {
	@Before
	@Override
	public void start() throws Exception {
		shotPrefix = "metal_";
		YoldaGlass.setStyle(ctx(), YoldaGlass.METAL);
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
