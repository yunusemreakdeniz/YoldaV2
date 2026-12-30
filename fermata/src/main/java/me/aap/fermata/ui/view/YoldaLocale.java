package me.aap.fermata.ui.view;

import android.content.Context;
import android.content.res.Configuration;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Locale;

/**
 * Yolda'nın ekranları Türkçe: telefonun dili başka olsa da başlıklar ("Favorites"), tarihler ve sesli tanıma Türkçe kalır.
 * Dil ayarı seçilmişse o geçerli; telefon zaten Türkçeyse hiçbir şeye dokunulmaz.
 */
public final class YoldaLocale {
	private YoldaLocale() {
	}

	/** Bu dil için ne kurulmalı; null: olduğu gibi kalsın. */
	@Nullable
	public static Locale wanted(@Nullable Locale chosen, @NonNull Locale phone) {
		if (chosen != null) return chosen;
		return "tr".equals(phone.getLanguage()) ? null : new Locale("tr", "TR");
	}

	public static Context wrap(Context ctx, @Nullable Locale chosen) {
		Locale l = wanted(chosen, ctx.getResources().getConfiguration().getLocales().get(0));
		if (l == null) return ctx;
		Locale.setDefault(l);
		Configuration c = new Configuration(); // yalnız dil: ekran ölçüsü ve yönü ekrandan gelsin
		c.fontScale = 0;
		c.setLocale(l);
		return ctx.createConfigurationContext(c);
	}
}
