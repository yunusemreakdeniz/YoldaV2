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

	/** Mercekle Notlar ekranı emülatörü kapatıyordu (26 Ara): dikey ve yatay ayrı denenir. */
	@org.junit.Test
	public void notlarDikey() {
		sayfa(me.aap.fermata.R.id.yolda_notes_fragment, "notlar");
	}

	@org.junit.Test
	public void notlarYatay() {
		yatay();
		sayfa(me.aap.fermata.R.id.yolda_notes_fragment, "notlar");
	}

	/** Aynı yuvarlak vurgulu düğme Kişiler'de de var. */
	@org.junit.Test
	public void kisilerYatay() {
		yatay();
		sayfa(me.aap.fermata.R.id.yolda_contacts_fragment, "kisiler");
	}

	/** Kapanma her açılışta olmuyordu: yuvarlak vurgulu düğmeli iki ekran art arda sekizer kez açılır. */
	@org.junit.Test
	public void yuvarlakDugmeTekrar() {
		for (int i = 0; i < 8; i++) {
			for (int id : new int[]{me.aap.fermata.R.id.home_fragment, me.aap.fermata.R.id.yolda_notes_fragment, me.aap.fermata.R.id.yolda_contacts_fragment}) {
				onMain(a -> a.showFragment(id));
				waitIdle(1200);
			}
			android.util.Log.i("YoldaUiUx", "Yuvarlak düğme açılış " + (i + 1) + " tamam");
		}
		screenshot("yuvarlak_dugme");
	}

	private void yatay() {
		YoldaIdle.run(scenario, a -> a.setRequestedOrientation(android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
		waitIdle(2000);
	}

	private void sayfa(int id, String ad) {
		onMain(a -> a.showFragment(id));
		for (int i = 0; i < 4; i++) waitIdle(1000);
		screenshot(ad);
	}
}
