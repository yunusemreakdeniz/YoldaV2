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

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import me.aap.fermata.ui.view.YoldaIcon;

/** Telefonun ana ekranındaki simge: hangi renk seçilirse seçilsin tam bir simge olmalı ve uygulamayı açmalı. */
@RunWith(AndroidJUnit4.class)
public class YoldaIconUiTest {
	private static Context ctx() {
		return InstrumentationRegistry.getInstrumentation().getTargetContext();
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
