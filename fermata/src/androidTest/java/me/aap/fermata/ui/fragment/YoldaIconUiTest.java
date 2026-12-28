package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.os.ParcelFileDescriptor;

import android.os.SystemClock;

import androidx.lifecycle.Lifecycle;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import me.aap.fermata.ui.activity.MainActivity;
import me.aap.fermata.ui.activity.YoldaActivity;
import me.aap.fermata.ui.view.YoldaIcon;

/** Telefonun ana ekranındaki simge: hangi renk seçilirse seçilsin tam bir simge olmalı ve uygulamayı açmalı. */
@RunWith(AndroidJUnit4.class)
public class YoldaIconUiTest {
	private static Context ctx() {
		return InstrumentationRegistry.getInstrumentation().getTargetContext();
	}

	/**
	 * Gerçek telefonda görülen hata: servis açıkken Android "ekrandan çekildin" bildirimini göndermiyor, simge hiç
	 * değişmiyordu. Test altında da gelmediği için eski kod burada düşer.
	 */
	@Test
	public void ekrandanCikincaVeSecinceDegisir() {
		me.aap.fermata.ui.activity.MainActivityDelegate.skipSetupThisRun = true;
		try (ActivityScenario<MainActivity> s = ActivityScenario.launch(YoldaActivity.TYPE)) {
			SystemClock.sleep(4000);
			YoldaIcon.select(ctx(), 1 + Arrays.asList(YoldaIcon.IDS).indexOf("bakir"));
			assertTrue("Ekrandayken kendiliğinden değişmez: " + YoldaIcon.state(ctx()), YoldaIcon.state(ctx()).startsWith("Mavi"));
			InstrumentationRegistry.getInstrumentation().getUiAutomation()
					.performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_HOME);
			long end = SystemClock.uptimeMillis() + 15_000;
			while (!"Bakır".equals(YoldaIcon.state(ctx())) && (SystemClock.uptimeMillis() < end)) SystemClock.sleep(200);
			assertEquals("Bakır", YoldaIcon.state(ctx()));
			ctx().startActivity(new Intent(ctx(), YoldaActivity.TYPE).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT));
			SystemClock.sleep(4000);
			YoldaIcon.select(ctx(), 1 + Arrays.asList(YoldaIcon.IDS).indexOf("gul")); // elle seçim: uygulama açıkken hemen
			assertTrue(YoldaIcon.apply(ctx()));
			assertEquals("Gül", YoldaIcon.state(ctx()));
			SystemClock.sleep(12_000); // Android paket değişikliğini en geç 10 sn'de duyurur
			assertEquals("Simge değişince uygulama kapanmamalı", Lifecycle.State.RESUMED, s.getState());
		} finally {
			YoldaIcon.select(ctx(), 0);
			YoldaIcon.set(ctx(), "mavi");
		}
	}

	/** Kullanıcı günlüğü (28 Ara): uygulama arka planda beklemişse açılınca ana ekran gelmeli, bekleme saati değil. */
	@Test
	public void donunceBeklemeSaatiAcilmaz() {
		me.aap.fermata.ui.activity.MainActivityDelegate.skipSetupThisRun = true;
		android.content.SharedPreferences p = ctx().getSharedPreferences("yolda_home", Context.MODE_PRIVATE);
		int was = p.getInt("idle_clock_min", -1);
		p.edit().putInt("idle_clock_min", 1).commit();
		try (ActivityScenario<MainActivity> s = ActivityScenario.launch(YoldaActivity.TYPE)) {
			SystemClock.sleep(3000);
			InstrumentationRegistry.getInstrumentation().getUiAutomation()
					.performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_HOME);
			SystemClock.sleep(2500);
			me.aap.fermata.ui.view.YoldaIdleClock.expireForTest();
			SystemClock.sleep(4500); // arka planda da açılmamalı
			ctx().startActivity(new Intent(ctx(), YoldaActivity.TYPE).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT));
			SystemClock.sleep(6000);
			boolean[] on = {false, false};
			s.onActivity(a -> {
				on[0] = me.aap.fermata.ui.view.YoldaIdleClock.isShowing(a.findViewById(me.aap.fermata.R.id.main_activity));
				me.aap.fermata.ui.view.YoldaIdleClock.expireForTest();
			});
			assertTrue("Dönünce saat açıldı", !on[0]);
			SystemClock.sleep(5000);
			s.onActivity(a -> on[1] = me.aap.fermata.ui.view.YoldaIdleClock.isShowing(a.findViewById(me.aap.fermata.R.id.main_activity)));
			assertTrue("Süre dolunca saat yine açılmalı", on[1]);
		} finally {
			if (was < 0) p.edit().remove("idle_clock_min").commit();
			else p.edit().putInt("idle_clock_min", was).commit();
		}
	}

	@Test
	public void herRenkteTekSimgeKalir() throws Exception {
		PackageManager pm = ctx().getPackageManager();
		Set<Integer> looks = new HashSet<>();
		int n = YoldaIcon.IDS.length;
		Bitmap sheet = Bitmap.createBitmap(200 * n, 200, Bitmap.Config.ARGB_8888);
		try {
			for (int i = 0; i < n; i++) {
				String id = YoldaIcon.IDS[i];
				YoldaIcon.set(ctx(), id);
				List<ResolveInfo> l = pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
						.setPackage(ctx().getPackageName()), 0);
				l.removeIf(r -> !r.activityInfo.name.startsWith("me.aap.fermata.ui.activity.")); // hata ayıklama araçlarının simgesi
				assertEquals(id + ": tek simge olmalı", 1, l.size());
				assertEquals(YoldaIcon.component(ctx(), id).getClassName(), l.get(0).activityInfo.name);
				assertEquals("me.aap.fermata.ui.activity.YoldaActivity", l.get(0).activityInfo.targetActivity);
				assertEquals(YoldaIcon.drawable(id), l.get(0).activityInfo.icon);
				assertNotNull(id, pm.getLaunchIntentForPackage(ctx().getPackageName()));
				Drawable d = l.get(0).loadIcon(pm);
				Bitmap b = Bitmap.createBitmap(180, 180, Bitmap.Config.ARGB_8888);
				d.setBounds(0, 0, 180, 180);
				d.draw(new Canvas(b));
				looks.add(b.getPixel(90, 150));
				new Canvas(sheet).drawBitmap(b, 200 * i + 10, 10, null);
			}
		} finally {
			YoldaIcon.set(ctx(), "mavi");
		}
		File f = new File(ctx().getExternalFilesDir(null), "simgeler.png");
		try (FileOutputStream o = new FileOutputStream(f)) {
			sheet.compress(Bitmap.CompressFormat.PNG, 100, o);
		}
		for (String c : new String[]{"mkdir -p /data/local/tmp/yolda-ui", "cp " + f + " /data/local/tmp/yolda-ui/uygulama_simgeleri.png"}) {
			ParcelFileDescriptor fd = InstrumentationRegistry.getInstrumentation().getUiAutomation().executeShellCommand(c);
			try (InputStream in = new ParcelFileDescriptor.AutoCloseInputStream(fd)) {
				while (in.read() >= 0) continue;
			}
		}
		assertTrue("Renkler birbirinden ayrı olmalı: " + looks.size(), looks.size() >= n - 1);
	}
}
