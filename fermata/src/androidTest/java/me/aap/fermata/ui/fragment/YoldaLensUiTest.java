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
		notlar(null);
	}

	@org.junit.Test
	public void notlarYatay() {
		yatay();
		notlar(null);
	}

	/** Tanı: yalnız mikrofon düğmesinin camı kalır. */
	@org.junit.Test
	public void notlarMikrofon() {
		notlar(v -> !((v instanceof android.widget.ImageView) && "Sesle not al".contentEquals(String.valueOf(v.getContentDescription()))));
	}

	/** Tanı: yalnız "Ekle" düğmesinin camı kalır. */
	@org.junit.Test
	public void notlarEkle() {
		notlar(v -> !("Ekle".contentEquals(String.valueOf(v.getContentDescription()))));
	}

	/** Tanı: yalnız sesli ipucu satırının camı kalır. */
	@org.junit.Test
	public void notlarIpucu() {
		notlar(v -> !((v instanceof android.widget.LinearLayout g) && (g.getChildCount() == 2) && (g.getChildAt(0) instanceof android.widget.ImageView)));
	}

	/** Tanı: yalnız boş liste kutusunun camı kalır. */
	@org.junit.Test
	public void notlarBos() {
		notlar(v -> !((v instanceof android.widget.LinearLayout g) && (g.getChildCount() == 1) && (g.getChildAt(0) instanceof android.widget.TextView)));
	}

	private void yatay() {
		scenario.onActivity(a -> a.setRequestedOrientation(android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
		waitIdle(2000);
	}

	private void notlar(java.util.function.Predicate<android.view.View> bare) {
		onMain(a -> {
			a.showFragment(me.aap.fermata.R.id.yolda_notes_fragment);
			((androidx.fragment.app.FragmentActivity) a.getContext()).getSupportFragmentManager().executePendingTransactions();
			android.view.View root = a.getActiveFragment().getView();
			android.util.Log.i("YoldaUiUx", "Notlar kuruldu: " + (root != null));
			if ((bare != null) && (root != null)) strip(root, bare);
			return null;
		});
		for (int i = 0; i < 6; i++) {
			waitIdle(1000);
			android.util.Log.i("YoldaUiUx", "Notlar açık: " + i);
		}
		screenshot("notlar");
		android.util.Log.i("YoldaUiUx", "Notlar görüntüsü alındı");
	}

	private static void strip(android.view.View v, java.util.function.Predicate<android.view.View> bare) {
		if (bare.test(v)) v.setBackground(null);
		else if (v.getBackground() != null) android.util.Log.i("YoldaUiUx", "Camı kalan: " + v);
		if (v instanceof android.view.ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) strip(g.getChildAt(i), bare);
	}
}
