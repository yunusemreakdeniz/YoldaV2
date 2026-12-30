package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import me.aap.fermata.ui.view.YoldaMapArea;
import me.aap.fermata.ui.view.YoldaMap;

/** Haritanın parmak hareketleri: akma, iki parmakla dönme / eğilme / yakınlaşma, tek parmakla yakınlaşma, pusula. */
@RunWith(AndroidJUnit4.class)
public class YoldaMapHandTest {
	private static final int W = 800, H = 480;
	private YoldaMap map;
	private Canvas canvas;
	private float d;
	private long down;
	private String marked;

	private static void main(Runnable r) {
		InstrumentationRegistry.getInstrumentation().runOnMainSync(r);
	}

	@Before
	public void open() {
		Context ctx = InstrumentationRegistry.getInstrumentation().getTargetContext();
		d = ctx.getResources().getDisplayMetrics().density;
		canvas = new Canvas(Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888));
		main(() -> {
			map = new YoldaMap(new android.view.ContextThemeWrapper(ctx, me.aap.fermata.R.style.AppTheme_Black), new YoldaMap.Events() {
				@Override
				public void onUserMove() {
				}

				@Override
				public void onSpot(YoldaNearby.Spot s) {
				}

				@Override
				public void onHold(double lat, double lon) {
				}

				@Override
				public void onMark(YoldaMap.Mark k) {
					marked = k.name();
				}
			});
			map.measure(View.MeasureSpec.makeMeasureSpec(W, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(H, View.MeasureSpec.EXACTLY));
			map.layout(0, 0, W, H);
			map.setMe(41.01, 28.98, -1);
			map.draw(canvas);
		});
		frames(3);
	}

	private void frames(int n) {
		for (int i = 0; i < n; i++) {
			main(() -> map.draw(canvas));
			SystemClock.sleep(16);
		}
	}

	private double[] eye() {
		double[][] e = new double[1][];
		main(() -> e[0] = map.eye());
		return e[0];
	}

	private void send(int action, float... xy) {
		long now = SystemClock.uptimeMillis();
		if (action == MotionEvent.ACTION_DOWN) down = now;
		int n = xy.length / 2;
		MotionEvent.PointerProperties[] pp = new MotionEvent.PointerProperties[n];
		MotionEvent.PointerCoords[] pc = new MotionEvent.PointerCoords[n];
		for (int i = 0; i < n; i++) {
			pp[i] = new MotionEvent.PointerProperties();
			pp[i].id = i;
			pp[i].toolType = MotionEvent.TOOL_TYPE_FINGER;
			pc[i] = new MotionEvent.PointerCoords();
			pc[i].x = xy[i * 2];
			pc[i].y = xy[i * 2 + 1];
			pc[i].pressure = pc[i].size = 1;
		}
		MotionEvent e = MotionEvent.obtain(down, now, action, n, pp, pc, 0, 0, 1, 1, 0, 0, android.view.InputDevice.SOURCE_TOUCHSCREEN, 0);
		main(() -> map.onTouchEvent(e));
		e.recycle();
	}

	private static final int SECOND = 1 << MotionEvent.ACTION_POINTER_INDEX_SHIFT;

	/** İki parmak a'dan b'ye. */
	private void two(float[] a, float[] b) {
		send(MotionEvent.ACTION_DOWN, a[0], a[1]);
		send(MotionEvent.ACTION_POINTER_DOWN | SECOND, a);
		for (int i = 1; i <= 24; i++) {
			float[] p = new float[4];
			for (int k = 0; k < 4; k++) p[k] = a[k] + (b[k] - a[k]) * i / 24;
			send(MotionEvent.ACTION_MOVE, p);
			SystemClock.sleep(8);
		}
		send(MotionEvent.ACTION_POINTER_UP | SECOND, b);
		send(MotionEvent.ACTION_UP, b[0], b[1]);
		SystemClock.sleep(400);
	}

	/** CI emülatöründe sistem animasyonları kapalı; harita o zaman bilerek akmaz. */
	private static void motion(float scale) throws Exception {
		android.animation.ValueAnimator.class.getMethod("setDurationScale", float.class).invoke(null, scale);
	}

	@org.junit.After
	public void still() throws Exception {
		motion(0);
	}

	/** Bölgeler sırayla iner; biri silinince ortak kareler öbüründe kalır, hepsi silinince yer kalmaz. */
	@Test
	public void bolgelerInerSilinir() {
		Context ctx = InstrumentationRegistry.getInstrumentation().getTargetContext();
		for (YoldaMapArea.Area a : YoldaMapArea.list(ctx)) YoldaMapArea.delete(ctx, a.id());
		String[] id = new String[2];
		main(() -> {
			id[0] = YoldaMapArea.add(ctx, "Taksim", 41.037, 28.985, 2);
			SystemClock.sleep(5); // kimlik saatten
			id[1] = YoldaMapArea.add(ctx, "Kadıköy", 40.990, 29.028, 3);
		});
		assertEquals("ikincisi sırada bekler", -2, YoldaMapArea.percent(id[1]));
		for (int i = 0; (i < 240) && YoldaMapArea.busy(); i++) SystemClock.sleep(500);
		assertTrue("indirme bitmedi", !YoldaMapArea.busy());
		java.util.List<YoldaMapArea.Area> l = YoldaMapArea.list(ctx);
		assertEquals(2, l.size());
		for (YoldaMapArea.Area a : l) {
			String err = YoldaMapArea.error(a.id());
			org.junit.Assume.assumeTrue("Harita sunucusuna bu ağdan ulaşılamadı: " + err, a.done());
			assertTrue(YoldaMapArea.note(a), YoldaMapArea.note(a).contains(" MB · "));
		}
		assertTrue(YoldaMapArea.covers(ctx, 41.037, 28.985));
		java.io.File root = new java.io.File(ctx.getNoBackupFilesDir(), "harita-cevre"), wide = new java.io.File(root, "6");
		assertTrue("kareler yok", new java.io.File(root, "14").isDirectory());
		main(() -> YoldaMapArea.delete(ctx, id[0]));
		SystemClock.sleep(1500);
		assertTrue("ortak kare silindi", wide.isDirectory());
		assertTrue(YoldaMapArea.covers(ctx, 40.990, 29.028) && !YoldaMapArea.covers(ctx, 41.037, 28.940));
		main(() -> YoldaMapArea.delete(ctx, id[1]));
		for (int i = 0; (i < 20) && root.exists(); i++) SystemClock.sleep(250);
		assertTrue("silinmedi", !root.exists() && YoldaMapArea.list(ctx).isEmpty());
	}

	@Test
	public void hizliKaydirincaAkarVeDurur() throws Exception {
		motion(1);
		send(MotionEvent.ACTION_DOWN, 600, 240);
		for (int i = 1; i <= 8; i++) {
			SystemClock.sleep(8);
			send(MotionEvent.ACTION_MOVE, 600 - i * 40 * d, 240);
		}
		send(MotionEvent.ACTION_UP, 600 - 8 * 40 * d, 240);
		double at = eye()[1];
		frames(12);
		double later = eye()[1];
		assertTrue("Bırakınca akmalı: " + at + " → " + later, later > at + 1e-5);
		SystemClock.sleep(50);
		for (int i = 0; i < 60; i++) {
			main(() -> map.draw(canvas));
			SystemClock.sleep(60);
		}
		double end = eye()[1];
		frames(5);
		assertEquals("Sonunda durmalı", end, eye()[1], 1e-9);
	}

	@Test
	public void ikiParmaklaDonerPusulaDuzeltir() {
		double r = 90 * d;
		send(MotionEvent.ACTION_DOWN, (float) (400 - r), 240);
		send(MotionEvent.ACTION_POINTER_DOWN | SECOND, (float) (400 - r), 240, (float) (400 + r), 240);
		for (int i = 1; i <= 30; i++) { // saat yönünde 60°
			double a = Math.toRadians(i * 2);
			float x = (float) (Math.cos(a) * r), y = (float) (Math.sin(a) * r);
			send(MotionEvent.ACTION_MOVE, 400 - x, 240 - y, 400 + x, 240 + y);
			SystemClock.sleep(6);
		}
		float x = (float) (Math.cos(Math.toRadians(60)) * r), y = (float) (Math.sin(Math.toRadians(60)) * r);
		send(MotionEvent.ACTION_POINTER_UP | SECOND, 400 - x, 240 - y, 400 + x, 240 + y);
		send(MotionEvent.ACTION_UP, 400 - x, 240 - y);
		double[] e = eye();
		assertTrue("Harita parmakla dönmeli: " + e[3], (e[3] < -40) && (e[3] > -62));
		assertEquals("Dönerken yakınlık değişmemeli", 15, e[2], .15);
		SystemClock.sleep(400);
		frames(2);
		float[][] k = new float[1][];
		main(() -> k[0] = map.compassAt());
		assertNotNull("Harita dönükken pusula görünmeli", k[0]);
		send(MotionEvent.ACTION_DOWN, k[0][0], k[0][1]);
		send(MotionEvent.ACTION_UP, k[0][0], k[0][1]);
		frames(45);
		assertEquals("Pusula kuzeyi yukarı almalı", 0, eye()[3], .01);
		main(() -> k[0] = map.compassAt());
		assertNull("Kuzey yukarıdayken pusula gizli", k[0]);
	}

	@Test
	public void kayitliYereDokununca() {
		Context ctx = InstrumentationRegistry.getInstrumentation().getTargetContext();
		main(() -> map.setMarks(java.util.List.of(new YoldaMap.Mark("İş", "41.01,28.98", 41.01, 28.98, ctx.getDrawable(me.aap.fermata.R.drawable.yi_work).mutate(), 0xFF7C5CD6))));
		frames(2);
		send(MotionEvent.ACTION_DOWN, 400, 240);
		send(MotionEvent.ACTION_UP, 400, 240);
		assertEquals("İş", marked);
	}

	@Test
	public void yakinlastirinceYanYatmazEgmeAyri() {
		float s = 40 * d, b = 110 * d;
		two(new float[]{400 - s, 240, 400 + s, 240}, new float[]{400 - b, 236, 400 + b, 246}); // açarken hafif eğrilik
		double[] e = eye();
		assertEquals("Yakınlaşırken dönmemeli", 0, e[3], 0);
		assertTrue("Açınca yakınlaşmalı: " + e[2], e[2] > 16);
		two(new float[]{400 - b, 340, 400 + b, 340}, new float[]{400 - b, 340 - 120 * d, 400 + b, 340 - 120 * d});
		double[] t = eye();
		assertTrue("Birlikte yukarı kaydırınca eğilmeli: " + t[4], t[4] > 20);
		assertEquals("Eğerken yakınlık değişmemeli", e[2], t[2], .01);
	}

	@Test
	public void tekParmaklaYakinlasirIkiParmaklaUzaklasir() {
		double z = eye()[2];
		send(MotionEvent.ACTION_DOWN, 400, 200);
		send(MotionEvent.ACTION_UP, 400, 200);
		SystemClock.sleep(70);
		send(MotionEvent.ACTION_DOWN, 400, 200);
		for (int i = 1; i <= 60; i++) { // yarım saniyeden uzun: basılı tutma sayılıp kesilmemeli
			send(MotionEvent.ACTION_MOVE, 400, 200 + i * 2.5f * d);
			SystemClock.sleep(12);
		}
		send(MotionEvent.ACTION_UP, 400, 200 + 150 * d);
		double in = eye()[2];
		assertTrue("Aşağı sürükleyince yakınlaşmalı: " + z + " → " + in, in > z + 1.1);
		SystemClock.sleep(500);
		send(MotionEvent.ACTION_DOWN, 350, 240);
		send(MotionEvent.ACTION_POINTER_DOWN | SECOND, 350, 240, 450, 240);
		SystemClock.sleep(60);
		send(MotionEvent.ACTION_POINTER_UP | SECOND, 350, 240, 450, 240);
		send(MotionEvent.ACTION_UP, 350, 240);
		frames(35);
		assertEquals("İki parmakla dokununca bir kademe uzaklaşmalı", in - 1, eye()[2], .02);
	}
}
