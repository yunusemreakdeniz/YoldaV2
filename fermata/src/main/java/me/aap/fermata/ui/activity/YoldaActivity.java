package me.aap.fermata.ui.activity;

/**
 * Manifestteki asıl ekran. {@link MainActivity} adı manifestte ana ekran simgesinin takma adıdır ve tema renginde simge
 * seçilince kapanır; uygulamanın içinden hep bu sınıf ({@link #TYPE}) açılır.
 */
public final class YoldaActivity extends MainActivity {
	@SuppressWarnings("unchecked")
	public static final Class<MainActivity> TYPE = (Class<MainActivity>) (Class<?>) YoldaActivity.class;
}
