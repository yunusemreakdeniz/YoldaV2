package me.aap.fermata.ui.fragment;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

/** Varışını paylaş: "Yoldayım, 14:32 gibi varırım". Yazıyı yalnız kullanıcının seçtiği kişi alır; konum yazılmaz. */
final class YoldaArrive {
	private YoldaArrive() {
	}

	/** {@code place}: hedefin adı (bilinmiyorsa boş), {@code arrive}: "14:32", {@code left}: "84 km". */
	static String text(String place, String arrive, String left, boolean there) {
		String p = "Seçilen yer".equals(place) ? "" : place.trim();
		if (there) return p.isEmpty() ? "Vardım" : ("Vardım: " + p);
		return "Yoldayım, " + arrive + " gibi varırım" + (p.isEmpty() ? "" : (". Hedef: " + p)) + ". " + left + " kaldı.";
	}

	private static Intent chooser(String text) {
		return Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text), "Kime gönderilsin?")
				.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
	}

	/** Paylaşım ekranı; açılamazsa false. */
	static boolean pick(Context ctx, String text) {
		try {
			ctx.startActivity(chooser(text));
			return true;
		} catch (Exception ex) {
			YoldaLog.add("Paylaşım açılamadı: " + ex.getClass().getSimpleName());
			return false;
		}
	}

	/** Araç ekranında kişi seçilemez: telefona bildirim gelir, dokununca paylaşım ekranı açılır. */
	static boolean toPhone(Context ctx, String text) {
		try {
			Context app = ctx.getApplicationContext();
			NotificationManager nm = app.getSystemService(NotificationManager.class);
			if (!nm.areNotificationsEnabled()) return false;
			String ch = "yolda_paylas";
			if (nm.getNotificationChannel(ch) == null) nm.createNotificationChannel(new NotificationChannel(ch, "Varış paylaşımı", NotificationManager.IMPORTANCE_HIGH));
			PendingIntent pi = PendingIntent.getActivity(app, 7, chooser(text), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
			nm.notify(0x59_57, new Notification.Builder(app, ch).setSmallIcon(me.aap.fermata.R.drawable.notification).setContentTitle("Varışını paylaş")
					.setContentText(text).setStyle(new Notification.BigTextStyle().bigText(text)).setContentIntent(pi).setAutoCancel(true).setTimeoutAfter(30 * 60_000L).build());
			return true;
		} catch (Exception ex) {
			YoldaLog.add("Paylaşım bildirimi gösterilemedi: " + ex.getClass().getSimpleName());
			return false;
		}
	}
}
