package me.aap.fermata.ui.fragment;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.net.Uri;
import android.os.SystemClock;
import android.provider.Settings;

import androidx.annotation.DrawableRes;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import me.aap.fermata.R;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.view.YoldaStyle;
import me.aap.utils.log.Log;

/** Kurulum ve onarım sayfasının denetimleri: Yolda'nın çalışması için gereken izinler ve bağlantılar, her birinin onarımı. */
final class YoldaChecks {
	/** Durum: tamam, isteğe bağlı (kullanılmıyorsa sorun değil), onarılmalı. */
	static final int OK = 0, EXTRA = 1, FIX = 2;
	private static final String CAR = "arac", AA = "com.google.android.projection.gearhead";

	/**
	 * {@code screen}: onarım başka bir ekranda yapılır (sistem ayarı); sıradaki iş oradan dönünce başlar. Değilse izin
	 * penceresidir, sonucu hemen bildirilir.
	 */
	record Check(String id, @DrawableRes int icon, String name, String state, int level, boolean screen) {
	}

	private YoldaChecks() {
	}

	static List<Check> all(Context ctx) {
		List<Check> l = new ArrayList<>();
		boolean read = YoldaMessages.isEnabled(ctx), msg = YoldaMessages.hasAccess(ctx);
		l.add(new Check("mesaj", R.drawable.yi_bell, "Mesajları okuma izni", msg ? "Gelen mesajlar araçta okunabilir"
				: read ? "Kapalı: mesajlar araçta okunmaz" : "Mesaj okuma kapalı, izin gerekmiyor", (msg || !read) ? OK : FIX, true));
		boolean ready = YoldaInstaller.isCarReady(ctx), seen = YoldaInstaller.seenInCar(ctx);
		l.add(new Check(CAR, R.drawable.yi_car, "Araç modu", !ready ? "Kurulu değil: araçta düz liste çıkar"
				: seen ? "Yolda araçta kendi ekranıyla açılıyor" : "Kurulum tamam, Android Auto adımları kaldı", (ready && seen) ? OK : FIX, true));
		boolean aa = installed(ctx, AA);
		l.add(new Check("aa", R.drawable.yi_phone, "Android Auto", aa ? "Telefonda kurulu" : "Telefonda bulunamadı", aa ? OK : FIX, true));
		boolean mic = granted(ctx, Manifest.permission.RECORD_AUDIO), model = YoldaWake.isModelReady(ctx), wake = YoldaWake.isEnabled(ctx);
		l.add(new Check("mikrofon", R.drawable.yi_mic, "Mikrofon ve ses modeli", !mic ? "Mikrofon izni yok: sesli komut çalışmaz"
				: !wake ? "Mikrofon izni verildi" : model ? "“Merhaba Yolda” dinleyebiliyor" : "Ses modeli hazır değil: “Merhaba Yolda” duymaz",
				(mic && (model || !wake)) ? OK : FIX, false));
		boolean call = granted(ctx, CALL);
		l.add(new Check("arama", R.drawable.yi_person, "Arama ve rehber", call ? "İzin verildi" : "İzin yok: sesle arama yapılamaz", call ? OK : FIX, false));
		boolean loc = granted(ctx, Manifest.permission.ACCESS_FINE_LOCATION), on = locationOn(ctx);
		l.add(new Check("konum", R.drawable.yi_locate, "Konum", !loc ? "İzin yok: hız, radar ve navigasyon çalışmaz"
				: on ? "Hız, radar ve navigasyon için açık" : "Telefonun konumu kapalı", (loc && on) ? OK : FIX, loc));
		boolean bt = YoldaCarOpen.hasPermission(ctx), open = YoldaCarOpen.isEnabled(ctx);
		l.add(new Check("yakin", R.drawable.yi_play, "Araçta kendisi açılma", !open ? "Ayarlardan kapatılmış" : bt ? "Arabaya bağlanınca açılır"
				: "Yakındaki cihazlar izni yok", (bt || !open) ? OK : FIX, false));
		boolean ph = YoldaPhonePerms.missing(ctx).isEmpty();
		l.add(new Check("ekran", R.drawable.yi_tv, "Telefon ekranını araçta kullanma", ph ? "İzinler verildi"
				: "Telefonu ya da ekranını araçta kullanmak istersen", ph ? OK : EXTRA, true));
		boolean media = YoldaMedia.hasPermission(ctx), cal = YoldaCalendar.hasPermission(ctx);
		l.add(new Check("medya", R.drawable.yi_movie, "Videolar, fotoğraflar ve takvim", (media && cal) ? "İzin verildi"
				: "Medya ve Takvim kartlarını kullanmak istersen", (media && cal) ? OK : EXTRA, false));
		boolean net = online(ctx);
		l.add(new Check("internet", R.drawable.yi_globe, "İnternet", net ? "Bağlı" : "Bağlantı yok", net ? OK : FIX, true));
		return l;
	}

	/** Önce onarılacaklar, sonra isteğe bağlılar, sonra tamam olanlar; kendi içlerinde sıra korunur. */
	static List<Check> sorted(List<Check> l) {
		List<Check> r = new ArrayList<>(l);
		r.sort((a, b) -> b.level() - a.level());
		return r;
	}

	static int problems(List<Check> l) {
		int n = 0;
		for (Check c : l) if (c.level() == FIX) n++;
		return n;
	}

	/** Sırayla onarmada sıradaki iş ({@code tried}: bu turda denenenler). Araç modu en sona: kendi sihirbazı açılır. */
	@Nullable
	static Check next(List<Check> l, Collection<String> tried) {
		Check car = null;
		for (Check c : l) {
			if ((c.level() != FIX) || tried.contains(c.id())) continue;
			if (!CAR.equals(c.id())) return c;
			car = c;
		}
		return car;
	}

	/** Onarımı başlatır. {@code done}: izin penceresi kapanınca (başka ekranda yapılanlarda çağrılmaz). */
	static void repair(MainActivityDelegate a, Check c, Runnable done) {
		Context ctx = a.getContext();
		if (a.isCarActivity()) { // izin pencereleri araç ekranında açılamıyor
			YoldaStyle.toast(ctx, "Arabadayken düzeltilemiyor: telefonda Ayarlar → Kurulum ve onarım");
			return;
		}
		YoldaLog.add("Onarım: " + c.name() + " · " + c.state());
		switch (c.id()) {
			case "mesaj" -> start(ctx, YoldaMessages.accessSettings());
			case CAR -> YoldaSetupFragment.openWizard(a);
			case "aa" -> start(ctx, new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + AA)));
			case "mikrofon" -> ask(a, () -> {
				if (YoldaWake.isEnabled(ctx)) YoldaWake.setEnabled(a, true); // model yoksa hazırlanır, dinleme başlar
				done.run();
			}, Manifest.permission.RECORD_AUDIO);
			case "arama" -> ask(a, () -> {
				me.aap.fermata.ui.view.YoldaCallScreen.start(a); // arama ekranı dinlemeye başlasın
				done.run();
			}, CALL);
			case "konum" -> {
				if (c.screen()) start(ctx, new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS));
				else ask(a, done, Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION);
			}
			case "yakin" -> YoldaCarOpen.askPermission(a, done);
			case "ekran" -> YoldaSetupFragment.openPerms(a);
			case "medya" -> {
				List<String> p = new ArrayList<>(java.util.Arrays.asList(YoldaMedia.permissions()));
				p.add(Manifest.permission.READ_CALENDAR);
				ask(a, done, p.toArray(new String[0]));
			}
			case "internet" -> start(ctx, new Intent(Settings.ACTION_WIRELESS_SETTINGS));
			default -> done.run();
		}
	}

	private static final String[] CALL = {Manifest.permission.CALL_PHONE, Manifest.permission.READ_CONTACTS, Manifest.permission.READ_PHONE_STATE};

	/** İzin ister. Daha önce kalıcı olarak reddedildiyse Android pencereyi hiç açmaz: o zaman uygulama bilgisi açılır. */
	private static void ask(MainActivityDelegate a, Runnable done, String... perms) {
		Context ctx = a.getContext();
		long at = SystemClock.elapsedRealtime();
		a.getAppActivity().checkPermissions(perms).onCompletion((r, err) -> {
			if (!granted(ctx, perms) && (SystemClock.elapsedRealtime() - at < 400)) {
				YoldaStyle.toast(ctx, "İzinler → buradan aç");
				YoldaPhonePerms.openAppInfo(ctx);
			}
			done.run();
		});
	}

	private static void start(Context ctx, Intent i) {
		try {
			ctx.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
		} catch (Exception ex) {
			Log.e(ex, "Açılamadı: ", i);
			YoldaStyle.toast(ctx, "Ayar ekranı açılamadı");
		}
	}

	private static boolean granted(Context ctx, String... perms) {
		for (String p : perms) if (ctx.checkSelfPermission(p) != PackageManager.PERMISSION_GRANTED) return false;
		return true;
	}

	private static boolean installed(Context ctx, String pkg) {
		try {
			return ctx.getPackageManager().getApplicationInfo(pkg, 0).enabled;
		} catch (Exception ex) {
			return false;
		}
	}

	private static boolean locationOn(Context ctx) {
		android.location.LocationManager m = ctx.getSystemService(android.location.LocationManager.class);
		return (m != null) && m.isLocationEnabled();
	}

	private static boolean online(Context ctx) {
		try {
			ConnectivityManager m = ctx.getSystemService(ConnectivityManager.class);
			NetworkCapabilities n = (m == null) ? null : m.getNetworkCapabilities(m.getActiveNetwork());
			return (n != null) && n.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
		} catch (Exception ex) {
			return true; // öğrenilemedi: yanlış uyarı verme
		}
	}
}
