package me.aap.fermata.ui.view;

/** Testler için YoldaGlass'ın paket içi yöntemlerine erişim. */
public final class YoldaGlassAccess {
	private YoldaGlassAccess() {
	}

	public static int primary(int[] blobs, int fallback) {
		return YoldaGlass.primaryOf(blobs, fallback);
	}

	public static int light(int c) {
		return YoldaGlass.light(c);
	}

	public static int[] card(int base, int c1, int c2, boolean calm) {
		return YoldaGlass.cardColors(base, c1, c2, calm);
	}
}
