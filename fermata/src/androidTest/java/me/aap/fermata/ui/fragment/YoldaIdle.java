package me.aap.fermata.ui.fragment;

import android.app.Activity;
import android.app.Instrumentation;
import android.os.SystemClock;

import androidx.test.core.app.ActivityScenario;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry;
import androidx.test.runner.lifecycle.Stage;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import me.aap.fermata.ui.activity.MainActivity;

/**
 * Ana iş parçacığında sınama: uygulamanın boşa çıkması en çok {@link #MAX} beklenir. Canlı sahne sürekli çizdiği için
 * ActivityScenario.onActivity yavaş emülatörde tek adımda dakikalarca bekleyebiliyordu (28 Ara: tekCam 12 dakikada bitmedi).
 */
final class YoldaIdle {
	private static final long MAX = 2500;

	private YoldaIdle() {
	}

	/**
	 * Süren testin iş parçacığı (null: denetlenmez). Süresi dolan test arkada çalışmayı sürdürüp sonraki testlerin sayfasını
	 * değiştiriyordu (31 Ara: bir takılma üç düşüş gösterdi).
	 */
	static volatile Thread owner;

	static boolean stale() {
		Thread o = owner;
		return (o != null) && (o != Thread.currentThread());
	}

	static void idle() {
		if (stale()) throw new IllegalStateException("Süresi dolmuş test");
		CountDownLatch l = new CountDownLatch(1);
		inst().waitForIdle(l::countDown);
		try {
			l.await(MAX, TimeUnit.MILLISECONDS);
		} catch (InterruptedException ex) {
			Thread.currentThread().interrupt();
		}
	}

	@SuppressWarnings("unchecked")
	static <A extends Activity> void run(ActivityScenario<A> s, ActivityScenario.ActivityAction<A> act) {
		idle();
		AtomicReference<Throwable> fail = new AtomicReference<>();
		boolean[] done = new boolean[1];
		for (int i = 0; (i < 8) && !done[0]; i++) { // ekran yeniden kurulurken kısa süre etkinlik olmayabilir
			if (i > 0) SystemClock.sleep(250);
			inst().runOnMainSync(() -> {
				Activity a = current();
				if (a == null) return;
				done[0] = true;
				try {
					act.perform((A) a);
				} catch (Throwable ex) {
					fail.set(ex);
				}
			});
		}
		if (!done[0]) s.onActivity(act);
		Throwable t = fail.get();
		if (t instanceof RuntimeException r) throw r;
		if (t instanceof Error e) throw e;
	}

	/** Öndeki Yolda ekranı; önde değilse duraklatılmış olanı. */
	private static Activity current() {
		for (Stage st : new Stage[]{Stage.RESUMED, Stage.PAUSED, Stage.STARTED, Stage.STOPPED})
			for (Activity a : ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(st))
				if ((a instanceof MainActivity) && !a.isFinishing() && !a.isDestroyed()) return a;
		return null;
	}

	private static Instrumentation inst() {
		return InstrumentationRegistry.getInstrumentation();
	}
}
