package me.aap.fermata.ui.fragment;

import android.app.ActivityManager;
import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;

import androidx.annotation.Nullable;

/**
 * Hatırlatmaların telefon alarmı: uygulama kapalıyken ya da telefon uykudayken de vaktinde haber verir. Önceden yalnız
 * uygulamanın kendi sayacı vardı; uygulama kapanınca "Park süren doluyor" hiç gelmiyordu.
 */
public final class YoldaAlarm extends BroadcastReceiver {
	private static final String ACTION = "com.yolda.HATIRLAT", CHANNEL = "yolda_hatirlat";

	@Override
	public void onReceive(Context ctx, Intent i) {
		String msg = i.getStringExtra("x");
		long due = i.getLongExtra("d", 0);
		if ((msg == null) || !ACTION.equals(i.getAction())) return;
		boolean alive = YoldaAnswers.fire(due, msg); // uygulama açıksa kendi sesiyle söyler
		if (alive) return;
		YoldaLog.add("Hatırlatıcı (uygulama kapalıyken): " + msg);
		show(ctx, msg);
	}

	/** Uygulama ekranda değilse bildirim. */
	static void showIfHidden(Context ctx, String msg) {
		ActivityManager.RunningAppProcessInfo p = new ActivityManager.RunningAppProcessInfo();
		ActivityManager.getMyMemoryState(p);
		if (p.importance > ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND) show(ctx, msg);
	}

	private static void show(Context ctx, String msg) {
		try {
			NotificationManager nm = ctx.getSystemService(NotificationManager.class);
			if (nm.getNotificationChannel(CHANNEL) == null) {
				NotificationChannel c = new NotificationChannel(CHANNEL, "Hatırlatmalar", NotificationManager.IMPORTANCE_HIGH);
				c.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION),
						new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT).build());
				c.enableVibration(true);
				nm.createNotificationChannel(c);
			}
			Intent open = ctx.getPackageManager().getLaunchIntentForPackage(ctx.getPackageName());
			PendingIntent pi = (open == null) ? null : PendingIntent.getActivity(ctx, 11, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
			String s = msg.startsWith("Hatırlatma: ") ? msg.substring(12) : msg;
			nm.notify(msg.hashCode(), new Notification.Builder(ctx, CHANNEL).setSmallIcon(me.aap.fermata.R.drawable.notification).setContentTitle("Hatırlatma")
					.setContentText(s).setStyle(new Notification.BigTextStyle().bigText(s)).setCategory(Notification.CATEGORY_REMINDER)
					.setContentIntent(pi).setAutoCancel(true).build());
		} catch (Exception ex) {
			YoldaLog.add("Hatırlatma bildirimi gösterilemedi: " + ex.getClass().getSimpleName());
		}
	}

	static void set(Context ctx, long due, String msg) {
		try {
			AlarmManager am = ctx.getSystemService(AlarmManager.class);
			PendingIntent pi = intent(ctx, due, msg, PendingIntent.FLAG_UPDATE_CURRENT);
			if ((Build.VERSION.SDK_INT < 31) || am.canScheduleExactAlarms()) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, due, pi);
			else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, due, pi);
		} catch (Exception ex) { // izin yok: uygulama açıkken yine kendi sayacı çalışır
			YoldaLog.add("Hatırlatma alarmı kurulamadı: " + ex.getClass().getSimpleName());
		}
	}

	static void cancel(Context ctx, long due, String msg) {
		try {
			PendingIntent pi = intent(ctx, due, msg, PendingIntent.FLAG_NO_CREATE);
			if (pi == null) return;
			ctx.getSystemService(AlarmManager.class).cancel(pi);
			pi.cancel();
		} catch (Exception ignore) {
		}
	}

	static boolean isSet(Context ctx, long due, String msg) {
		return intent(ctx, due, msg, PendingIntent.FLAG_NO_CREATE) != null;
	}

	@Nullable
	private static PendingIntent intent(Context ctx, long due, String msg, int flag) {
		Intent i = new Intent(ACTION, Uri.parse("yolda:hatirlat/" + due + "/" + msg.hashCode()), ctx, YoldaAlarm.class).putExtra("d", due).putExtra("x", msg);
		return PendingIntent.getBroadcast(ctx, 0, i, flag | PendingIntent.FLAG_IMMUTABLE);
	}
}
