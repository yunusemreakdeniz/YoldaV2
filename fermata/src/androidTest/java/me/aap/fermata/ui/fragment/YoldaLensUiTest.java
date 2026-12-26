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

	/** Tanı: düğme olduğu gibi. */
	@org.junit.Test
	public void taniTam() {
		tani(0, 1, 2);
	}

	/** Tanı: düğme düz renk (geçişsiz, ışıksız). */
	@org.junit.Test
	public void taniDuz() {
		duz = true;
		tani(1);
	}

	private boolean duz;

	/** Tanı (yalnız alt ışık): yuvarlak düğmenin katmanları tek tek, altı açılış. */
	@org.junit.Test
	public void taniIsik() {
		tani(0);
	}

	/** Tanı (yalnız dolgu): yuvarlak düğmenin katmanları tek tek, altı açılış. */
	@org.junit.Test
	public void taniDolgu() {
		tani(1);
	}

	/** Tanı (dolgu + kenar): yuvarlak düğmenin katmanları tek tek, altı açılış. */
	@org.junit.Test
	public void taniDolguKenar() {
		tani(1, 2);
	}

	/** Tanı (düğme çıplak): yuvarlak düğmenin katmanları tek tek, altı açılış. */
	@org.junit.Test
	public void taniCamsiz() {
		tani();
	}

	private void tani(int... keep) {
		for (int k = 0; k < 6; k++) {
			onMain(a -> a.showFragment(me.aap.fermata.R.id.home_fragment));
			waitIdle(1200);
			onMain(a -> {
				a.showFragment(me.aap.fermata.R.id.yolda_notes_fragment);
				((androidx.fragment.app.FragmentActivity) a.getContext()).getSupportFragmentManager().executePendingTransactions();
				java.util.ArrayList<android.view.View> out = new java.util.ArrayList<>();
				a.getActiveFragment().getView().findViewsWithText(out, "Sesle not al", android.view.View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION);
				android.view.View b = out.get(0);
				android.graphics.drawable.LayerDrawable l = (android.graphics.drawable.LayerDrawable) b.getBackground();
				android.graphics.drawable.Drawable[] d = new android.graphics.drawable.Drawable[keep.length];
				for (int i = 0; i < d.length; i++) d[i] = l.getDrawable(keep[i]);
				if (duz) ((android.graphics.drawable.GradientDrawable) d[0]).setColor(0xFFF6F1F4);
				b.setBackground((d.length == 0) ? null : new android.graphics.drawable.LayerDrawable(d));
				android.util.Log.i("YoldaUiUx", "Tanı: " + l.getNumberOfLayers() + " katmandan " + d.length + " kaldı");
				return null;
			});
			waitIdle(2000);
			android.util.Log.i("YoldaUiUx", "Tanı açılış " + (k + 1) + " tamam");
		}
	}

	private void yatay() {
		scenario.onActivity(a -> a.setRequestedOrientation(android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
		waitIdle(2000);
	}

	private void sayfa(int id, String ad) {
		onMain(a -> a.showFragment(id));
		for (int i = 0; i < 4; i++) waitIdle(1000);
		screenshot(ad);
	}
}
