package me.aap.fermata.ui.fragment;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.IBinder;
import android.os.SystemClock;

import androidx.annotation.Nullable;

import me.aap.fermata.R;
import me.aap.utils.app.App;

/**
 * Sürüş yardımcıları arka planda: Android Auto'da haritaya geçince, telefon kilitliyken ya da Yolda kapalıyken
 * de konum izlenir, radar / hız / bölge uyarıları sesle verilir. Bildirimde hız ve öndeki radar görünür;
 * "Kapat" ile durur. Araç bağlı değilken ve Yolda ekranda değilken 15 dakika hareket olmazsa kendiliğinden kapanır.
 */
public class YoldaDriveService extends Service {
	private static final String CHANNEL = "yolda_drive";
	private static final int ID = 0x59_44;
	private static final String STOP = "me.aap.fermata.yolda.DRIVE_STOP";
	private static final long IDLE_STOP = 15 * 60_000L, BUSY_STOP = 90 * 60_000L;
	public static volatile boolean running;
	/** Kullanıcı bildirimden kapattı: ekran öne gelince değil, Yolda yeniden açılınca ya da araca bağlanınca başlar. */
	static volatile boolean closed;
	private final Runnable listener = this::onRadar;
	private final Runnable tick = this::tick;
	private long notifiedAt;
	private String lastText;
	private static int retries;

	/** Android ön plana almayı reddettiyse (araç ekranı açılırken uygun durum değil) bir süre sonra yeniden dene. */
	private static void scheduleRetry() {
		if (retries >= 6) return;
		retries++;
		App.get().getHandler().postDelayed(() -> {
			Context c = App.get();
			if (!running && YoldaRadar.isEnabled(c) && YoldaRadar.feature(c, "bg")
					&& (YoldaRadar.hasUi() || YoldaCar.isConnected())) start(c);
		}, 30_000L * retries);
	}

	public static void start(Context ctx) {
		try {
			Context app = ctx.getApplicationContext();
			if (running || !YoldaRadar.hasPermission(app)) return; // izinsiz konum hizmeti Android 14'te çöker
			Intent i = new Intent(app, YoldaDriveService.class);
			if (Build.VERSION.SDK_INT >= 26) app.startForegroundService(i);
			else app.startService(i);
		} catch (Throwable ex) {
			YoldaLog.add("Sürüş hizmeti başlatılamadı: " + ex);
		}
	}

	public static void stop(Context ctx) {
		try {
			Context app = ctx.getApplicationContext();
			app.stopService(new Intent(app, YoldaDriveService.class));
		} catch (Throwable ignore) {
		}
	}

	@Override
	public int onStartCommand(Intent intent, int flags, int startId) {
		if ((intent != null) && STOP.equals(intent.getAction())) {
			YoldaLog.add("Sürüş hizmeti bildirimden kapatıldı");
			closed = true;
			stopSelf();
			return START_NOT_STICKY;
		}
		try {
			NotificationManager nm = getSystemService(NotificationManager.class);
			if ((Build.VERSION.SDK_INT >= 26) && (nm.getNotificationChannel(CHANNEL) == null)) {
				NotificationChannel ch = new NotificationChannel(CHANNEL, "Radar ve sürüş yardımcıları", NotificationManager.IMPORTANCE_LOW);
				ch.setShowBadge(false);
				nm.createNotificationChannel(ch);
			}
			Notification n = build("Konum bekleniyor…");
			if (Build.VERSION.SDK_INT >= 29) startForeground(ID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION);
			else startForeground(ID, n);
			if (!running) {
				running = true;
				self = this;
				retries = 0;
				YoldaRadar.attachService(this);
				YoldaRadar.addListener(listener);
				App.get().getHandler().postDelayed(tick, 60_000);
				YoldaLog.add("Sürüş hizmeti çalışıyor (harita açıkken de uyarır)");
			}
		} catch (Throwable ex) {
			if (retries == 0) YoldaLog.add("Sürüş hizmeti ön plana alınamadı, yeniden denenecek: " + ex);
			stopSelf();
			scheduleRetry();
		}
		return START_NOT_STICKY;
	}

	@Override
	public void onDestroy() {
		if (running) {
			running = false;
			self = null;
			App.get().getHandler().removeCallbacks(tick);
			YoldaRadar.removeListener(listener);
			YoldaRadar.detachService();
			YoldaLog.add("Sürüş hizmeti durdu");
		}
		super.onDestroy();
	}

	/**
	 * Hizmet kapansın mı: araç yok, Yolda hiçbir ekranda görünmüyor ve uzun süredir hareket yok. Önceden telefonda açılıp
	 * arkada bırakılan ekran da "açık" sayılıyordu: hizmet ve GPS gün boyu çalışıyordu. Yol tarifi ya da yolculuk kaydı
	 * sürerken mola için daha uzun beklenir.
	 */
	static boolean done(boolean car, boolean visible, boolean busy, long still) {
		return !car && !visible && (still > (busy ? BUSY_STOP : IDLE_STOP));
	}

	private long noted;

	/** Dakikada bir: gerek kalmadıysa kapan. */
	private void tick() {
		if (!running) return;
		App.get().getHandler().removeCallbacks(tick);
		YoldaMemWatch.check(); // bellek yüksekse günlüğe dağılımıyla (telefonda 560 MB'ta kapatılmıştı)
		YoldaRadar.review();
		long now = SystemClock.elapsedRealtime();
		if (now - noted > 15 * 60_000L) {
			noted = now;
			YoldaPower.note("ara not", false);
		}
		boolean busy = YoldaRadar.trip.isActive() || (YoldaGuide.active() && !YoldaGuide.there());
		if (!YoldaRadar.isEnabled(this) || !YoldaRadar.feature(this, "bg")
				|| done(YoldaCar.isConnected(), YoldaWake.shown(), busy, now - YoldaRadar.lastMoveAt)) {
			YoldaLog.add("Sürüş hizmeti kendiliğinden kapanıyor (hareket yok / kapalı)");
			stopSelf();
			return;
		}
		App.get().getHandler().postDelayed(tick, 60_000);
	}

	@androidx.annotation.VisibleForTesting
	static void checkForTest() {
		YoldaDriveService s = self;
		if (s != null) s.tick();
	}

	@Nullable
	private static YoldaDriveService self;

	private void onRadar() {
		long now = SystemClock.elapsedRealtime();
		if (now - notifiedAt < 5000) return;
		String t = text();
		if (t.equals(lastText)) return;
		notifiedAt = now;
		lastText = t;
		try {
			getSystemService(NotificationManager.class).notify(ID, build(t));
		} catch (Throwable ignore) {
		}
	}

	private String text() {
		if (!YoldaRadar.hasFix()) return "Konum bekleniyor…";
		StringBuilder b = new StringBuilder();
		if (YoldaRadar.speed >= 0) b.append(YoldaRadar.speed).append(" km/s");
		if (YoldaRadar.limit > 0) b.append(" · sınır ").append(YoldaRadar.limit);
		YoldaRadarCore.Ahead a = YoldaRadar.ahead;
		if (a != null) b.append(" · önde radar ").append(RadarFragment.meters(a.meters()));
		if (YoldaRadar.avg.isActive() && (YoldaRadar.avg.average() > 0)) b.append(" · ort. ").append(YoldaRadar.avg.average());
		// radar kaynağı: haritadayken de hangi listeye bakıldığı görünsün
		b.append(" · kaynak ").append((YoldaRouteRadars.source == YoldaRouteRadars.Source.OFFICIAL) ? "Bakanlık" : "OSM");
		return b.toString();
	}

	private Notification build(String text) {
		Notification.Builder b = (Build.VERSION.SDK_INT >= 26) ? new Notification.Builder(this, CHANNEL)
				: new Notification.Builder(this);
		int fl = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
		PendingIntent stop = PendingIntent.getService(this, 1, new Intent(this, YoldaDriveService.class).setAction(STOP), fl);
		Intent open = getPackageManager().getLaunchIntentForPackage(getPackageName());
		if (open != null) b.setContentIntent(PendingIntent.getActivity(this, 2, open, fl));
		return b.setSmallIcon(R.drawable.notification).setContentTitle("Yolda radar ve sürüş yardımcıları")
				.setContentText(text).setOngoing(true).setOnlyAlertOnce(true)
				.addAction(new Notification.Action.Builder(null, "Kapat", stop).build()).build();
	}

	@Nullable
	@Override
	public IBinder onBind(Intent intent) {
		return null;
	}
}
