package me.aap.fermata.auto;

import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.app.job.JobScheduler;
import android.app.job.JobService;
import android.content.ComponentName;
import android.content.Context;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;

import me.aap.fermata.media.service.FermataMediaServiceConnection;
import me.aap.fermata.ui.fragment.YoldaCar;
import me.aap.fermata.ui.fragment.YoldaCarOpen;
import me.aap.fermata.ui.fragment.YoldaLog;
import me.aap.fermata.ui.view.YoldaStyle;
import me.aap.utils.log.Log;

/**
 * Bluetooth'tan sonra Android Auto'nun bağlanması yarım dakikayı bulur; o sırada Android uygulamayı kapatmasın diye
 * kısa bir iş. Bağlantı gelince müziği hazırlar, Yolda açılınca ya da iki dakika dolunca biter.
 */
public class YoldaCarWait extends JobService {
	private static final int ID = 7411;
	private static final long STEP = 1000;
	private static final int MAX = 120;
	private final Handler handler = new Handler(Looper.getMainLooper());

	/** Araçta kendisi açılsın ya da araçta otomatik çal açık. */
	static boolean isWanted(Context ctx) {
		return YoldaCarOpen.isEnabled(ctx) || autoPlay(ctx);
	}

	private static boolean autoPlay(Context ctx) {
		return ctx.getSharedPreferences(YoldaStyle.PREFS, MODE_PRIVATE).getBoolean("car_autoplay", true);
	}

	public static void start(Context ctx) {
		JobScheduler js = (JobScheduler) ctx.getSystemService(JOB_SCHEDULER_SERVICE);
		if (js == null) return;
		ComponentName cn = new ComponentName(ctx, YoldaCarWait.class);
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
			if (js.schedule(new JobInfo.Builder(ID, cn).setExpedited(true).build()) == JobScheduler.RESULT_SUCCESS) return;
		}
		js.schedule(new JobInfo.Builder(ID, cn).setOverrideDeadline(0).build());
	}

	@Override
	public boolean onStartJob(JobParameters params) {
		handler.post(new Runnable() {
			private int n;
			private boolean media;

			@Override
			public void run() {
				boolean connected = YoldaCar.isConnected();
				if (connected && !media) {
					media = true;
					if (autoPlay(YoldaCarWait.this)) FermataMediaServiceConnection.connect(null).onFailure(Log::e);
					handler.postDelayed(this, 2 * STEP);
					return;
				}
				if (connected && !YoldaCarOpen.isPending()) {
					jobFinished(params, false);
				} else if (++n >= MAX) {
					if (!connected) YoldaLog.add("Android Auto bağlanmadı, bekleme bitti");
					jobFinished(params, false);
				} else {
					handler.postDelayed(this, STEP);
				}
			}
		});
		return true;
	}

	@Override
	public boolean onStopJob(JobParameters params) {
		handler.removeCallbacksAndMessages(null);
		return false;
	}
}
