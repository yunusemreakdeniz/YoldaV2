package me.aap.fermata.ui.view;

import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.annotation.DrawableRes;

import java.util.ArrayList;
import java.util.List;

import me.aap.fermata.R;
import me.aap.fermata.ui.fragment.YoldaLog;
import me.aap.fermata.ui.fragment.YoldaWake;
import me.aap.utils.app.App;

/**
 * Telefonun ana ekranındaki simge, temanın renginde (kullanıcı isteği 28 Ara). Android simgeyi çalışırken boyatmaz:
 * manifestte her renk için hazır bir takma ad var, yalnız biri açık olur. Değişince ana ekran simgeyi kaldırıp yeniden
 * koyduğundan temayla gelen renk uygulama ekrandan çekilince ({@link #leave()}), ayarlardan elle seçilen renk hemen
 * uygulanır. Android'in "ekrandan çekildin" bellek bildirimine güvenilmez: müzik ya da dinleme servisi açıkken hiç
 * gelmiyor, simge de değişmiyordu (kullanıcı, HyperOS 4). Android Auto'daki simge manifestten okunur, hep mavidir.
 */
public final class YoldaIcon {
	private static final String PREF = "app_icon", AUTO = "auto", BASE = "me.aap.fermata.ui.activity.";
	/** Sıra ekrandaki sıradır. İlki, adı değişmeyen asıl simge. */
	public static final String[] IDS = {"mavi", "bakir", "gumus", "buz", "gul", "altin", "turuncu", "kirmizi", "yesil", "turkuaz", "mor"};
	private static final String[] NAMES = {"Mavi", "Bakır", "Gümüş", "Buz mavisi", "Gül", "Altın", "Turuncu", "Kırmızı", "Yeşil", "Turkuaz", "Mor"};
	private static final int[] ICONS = {R.drawable.launcher, R.drawable.launcher_bakir, R.drawable.launcher_gumus, R.drawable.launcher_buz,
			R.drawable.launcher_gul, R.drawable.launcher_altin, R.drawable.launcher_turuncu, R.drawable.launcher_kirmizi, R.drawable.launcher_yesil,
			R.drawable.launcher_turkuaz, R.drawable.launcher_mor};

	private YoldaIcon() {
	}

	/** Ayarlardaki seçenekler: ilki "Temaya uysun". */
	public static String[] options() {
		String[] o = new String[IDS.length + 1];
		o[0] = "Temaya uysun";
		System.arraycopy(NAMES, 0, o, 1, NAMES.length);
		return o;
	}

	public static int selected(Context ctx) {
		return index(YoldaStyle.prefs(ctx).getString(PREF, AUTO)) + 1;
	}

	/** @param option {@link #options()} sırası */
	public static void select(Context ctx, int option) {
		YoldaStyle.prefs(ctx).edit().putString(PREF, (option <= 0) ? AUTO : IDS[option - 1]).apply();
	}

	private static int index(String id) {
		for (int i = 0; i < IDS.length; i++) if (IDS[i].equals(id)) return i;
		return -1;
	}

	/** Olması gereken simge. */
	static String wanted(Context ctx) {
		String s = YoldaStyle.prefs(ctx).getString(PREF, AUTO);
		return (index(s) >= 0) ? s : themed(ctx);
	}

	/** Seçeneklerin resimleri, {@link #options()} sırasıyla. */
	public static int[] arts(Context ctx) {
		int[] a = new int[ICONS.length + 1];
		a[0] = drawable(themed(ctx));
		System.arraycopy(ICONS, 0, a, 1, ICONS.length);
		return a;
	}

	/** Temanın simgesi. */
	private static String themed(Context ctx) {
		if (YoldaMetal.on(ctx)) return forTheme("Metal " + YoldaMetal.tone(ctx).name());
		// gündüz / gece kendiliğinden değişen temada simge günde iki kez yer değiştirmesin: gece teması esas
		YoldaStyle.Theme t = YoldaStyle.isAuto(ctx) ? YoldaStyle.THEMES[YoldaStyle.nightTheme(ctx)] : YoldaStyle.current(ctx);
		return forTheme(t.name);
	}

	static String forTheme(String name) {
		return switch (name) {
			case "Metal Bakır" -> "bakir";
			case "Metal Gümüş", "Gümüş", "Asil", "Grafit", "Gece yarısı" -> "gumus";
			case "Metal Buz mavisi", "Buz mavisi" -> "buz";
			case "Metal Gül", "Gül" -> "gul";
			case "Altın" -> "altin";
			case "Gün batımı", "Kehribar" -> "turuncu";
			case "Kiraz", "Kırmızı" -> "kirmizi";
			case "Orman" -> "yesil";
			case "Okyanus", "Akdeniz", "Kuzey ışıkları" -> "turkuaz";
			case "Yumuşak", "Lavanta", "Pastel" -> "mor";
			default -> "mavi";
		};
	}

	public static ComponentName component(Context ctx, String id) {
		return new ComponentName(ctx.getPackageName(), BASE + ("mavi".equals(id) ? "MainActivity" : ("Icon_" + id)));
	}

	@DrawableRes
	public static int drawable(String id) {
		return ICONS[Math.max(0, index(id))];
	}

	/** Simge açık mı (ayarlanmadıysa manifestteki: yalnız mavi). */
	static boolean enabled(Context ctx, String id) {
		int s = ctx.getPackageManager().getComponentEnabledSetting(component(ctx, id));
		return (s == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT) ? "mavi".equals(id) : (s == PackageManager.COMPONENT_ENABLED_STATE_ENABLED);
	}

	private static final Runnable LEAVE = () -> { // geri dönüldüyse ya da araçtaysa simgeye dokunulmaz
		if (YoldaWake.hidden()) apply(App.get());
	};

	/** Ekran kapandı (telefon) ya da araç ayrıldı: gerekiyorsa simge az sonra değişir. */
	public static void leave() {
		App.get().getHandler().removeCallbacks(LEAVE);
		App.get().getHandler().postDelayed(LEAVE, 700);
	}

	/** @return istenen simge şimdi ana ekranda mı */
	public static boolean apply(Context ctx) {
		try {
			String id = wanted(ctx);
			set(ctx, id);
			return enabled(ctx, id);
		} catch (Throwable ex) {
			YoldaLog.add("Uygulama simgesi değişmedi: " + ex);
			return false;
		}
	}

	/** Ana ekrandaki simgenin adı; tanı günlüğü için istenenle birlikte. */
	public static String state(Context ctx) {
		StringBuilder b = new StringBuilder();
		for (int i = 0; i < IDS.length; i++) if (enabled(ctx, IDS[i])) b.append((b.length() > 0) ? "+" : "").append(NAMES[i]);
		String w = NAMES[index(wanted(ctx))];
		return b.toString().equals(w) ? w : (b + ", istenen " + w);
	}

	/** Önce yenisi açılır, sonra ötekiler kapanır: hiçbir anda simgesiz kalınmaz. */
	public static void set(Context ctx, String id) {
		PackageManager pm = ctx.getPackageManager();
		if (Build.VERSION.SDK_INT >= 33) { // ikisi tek işlemde: ana ekran tek bir değişiklik görür
			List<PackageManager.ComponentEnabledSetting> l = new ArrayList<>();
			for (String o : IDS)
				if (o.equals(id) != enabled(ctx, o)) l.add(new PackageManager.ComponentEnabledSetting(component(ctx, o), o.equals(id)
						? PackageManager.COMPONENT_ENABLED_STATE_ENABLED : PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP));
			if (l.isEmpty()) return;
			pm.setComponentEnabledSettings(l);
			YoldaLog.add("Uygulama simgesi: " + NAMES[index(id)]);
			return;
		}
		if (!enabled(ctx, id)) {
			pm.setComponentEnabledSetting(component(ctx, id), PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP);
			YoldaLog.add("Uygulama simgesi: " + NAMES[index(id)]);
		}
		if (!enabled(ctx, id)) return;
		for (String o : IDS)
			if (!o.equals(id) && enabled(ctx, o))
				pm.setComponentEnabledSetting(component(ctx, o), PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP);
	}
}
