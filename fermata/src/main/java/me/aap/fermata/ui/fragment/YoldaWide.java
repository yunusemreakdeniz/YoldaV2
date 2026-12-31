package me.aap.fermata.ui.fragment;

import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;

import me.aap.fermata.ui.view.YoldaStyle;

/** Ayarlar, Araç: Android Auto'nun uygulama listesine "Yolda Tam Ekran" girişlerini koyar ya da kaldırır. Kapalı gelir. */
final class YoldaWide {
	private static final String[] ENTRIES = {"me.aap.fermata.auto.YoldaWideService", "me.aap.fermata.auto.YoldaWideService$Both"};

	private YoldaWide() {
	}

	static boolean isOn(Context ctx) {
		return ctx.getPackageManager().getComponentEnabledSetting(new ComponentName(ctx.getPackageName(), ENTRIES[0]))
				== PackageManager.COMPONENT_ENABLED_STATE_ENABLED;
	}

	static void set(Context ctx, boolean on) {
		try {
			for (String e : ENTRIES)
				ctx.getPackageManager().setComponentEnabledSetting(new ComponentName(ctx.getPackageName(), e), on
						? PackageManager.COMPONENT_ENABLED_STATE_ENABLED : PackageManager.COMPONENT_ENABLED_STATE_DEFAULT, PackageManager.DONT_KILL_APP);
			YoldaLog.add("Android Auto tam ekran girişi " + (on ? "açıldı" : "kapandı"));
			YoldaStyle.toast(ctx, on ? "Telefonu araca yeniden bağla, listeden Yolda Tam Ekran'ı aç" : "Yolda Tam Ekran listeden kalktı");
		} catch (Throwable ex) {
			YoldaLog.add("Android Auto tam ekran girişi değişmedi: " + ex);
		}
	}
}
