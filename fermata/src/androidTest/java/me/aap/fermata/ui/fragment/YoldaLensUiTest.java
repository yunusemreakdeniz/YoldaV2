package me.aap.fermata.ui.fragment;

import me.aap.fermata.ui.view.YoldaGlass;

/**
 * Mercekli Liquid: bütün ekran denetimleri bu görünümde. Işığın bükülmesi Android 13+ istediği için API 34 emülatörde
 * koşulur: {@code gh workflow run tests.yml -f classes=YoldaLensUiTest -f api=34}.
 */
public class YoldaLensUiTest extends YoldaLiquidUiTest {
	@Override
	String style() {
		return YoldaGlass.LENS;
	}

	@Override
	String shotPrefix() {
		return "lens_";
	}

	/** Ekran kartı programları gerçekten derlendi (derlenmezse sade cama düşülür ve bu yanlış döner). */
	@org.junit.Test
	public void isikBukulur() {
		org.junit.Assume.assumeTrue(android.os.Build.VERSION.SDK_INT >= 33);
		onMain(a -> a.showFragment(me.aap.fermata.R.id.home_fragment));
		waitIdle(2500);
		org.junit.Assert.assertTrue("Mercek çizilemedi", me.aap.fermata.ui.view.YoldaLens.supported());
	}

	/** Zemin yeni bir mercekle değişince (tema yenilemesi) ekrandaki camlar da yeni zemini gösterir. */
	@org.junit.Test
	public void camlarYeniZeminiGosterir() {
		onMain(a -> a.showFragment(me.aap.fermata.R.id.home_fragment));
		waitIdle(2000);
		onMain(a -> {
			me.aap.fermata.ui.view.YoldaStyle.refreshBackdrop(a.getContext());
			return null;
		});
		waitIdle(2000);
		org.junit.Assert.assertEquals("Eski zeminde kalan cam", 0, (int) onMain(a -> me.aap.fermata.ui.view.YoldaLens.stale()));
	}
}
