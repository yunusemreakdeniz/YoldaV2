package me.aap.fermata.ui.view;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import android.widget.FrameLayout;

import java.util.ArrayList;
import java.util.WeakHashMap;

import me.aap.fermata.R;
import me.aap.fermata.ui.fragment.YoldaLog;
import me.aap.fermata.ui.fragment.YoldaRadar;
import me.aap.utils.app.App;

/**
 * Sürüş güvenliği (kullanıcı isteği 27 Ara; varsayılan kapalı, Ayarlar → Araç): açıkken araç hareket edince video ve
 * site görüntüsü örtülür, araç klavyesi yerine sesle yazma açılır. Ses kesilmez; araç durunca her şey geri gelir.
 */
public final class YoldaSafe {
	public static final String PREF = "drive_safe";
	/** Bu hızda örtülür; bunun altında {@link #STILL_MS} kalınca açılır (dur kalkta yanıp sönmesin). */
	static final int MOVE_KMH = 10, STILL_KMH = 5;
	static final long STILL_MS = 3000;
	/** Tünelde konum kesilince görüntü açılmasın; bu kadar uzun kesilirse araç park etmiş sayılır. */
	static final long LOST_MS = 180_000;
	static final String TITLE = "Sürüşte görüntü kapalı", SUB = "Araç durunca açılır";

	private static final WeakHashMap<View, Runnable> watchers = new WeakHashMap<>();
	private static final Gate gate = new Gate();
	private static Boolean on;
	private static boolean hiding, ticking;

	/** Hız akışından "örtülsün mü" kararı. */
	static final class Gate {
		private boolean moving;
		private long stillAt = -1, fixAt;

		/** {@code kmh} &lt; 0: hız bilinmiyor; {@code fix}: konum taze mi. */
		boolean feed(long now, boolean fix, int kmh) {
			if (!fix) {
				if (moving && (now - fixAt >= LOST_MS)) reset();
				return moving;
			}
			fixAt = now;
			if (kmh >= MOVE_KMH) moving = true;
			if ((kmh < 0) || (kmh >= STILL_KMH)) stillAt = -1;
			else if (stillAt < 0) stillAt = now;
			else if (moving && (now - stillAt >= STILL_MS)) reset();
			return moving;
		}

		void reset() {
			moving = false;
			stillAt = -1;
		}
	}

	private YoldaSafe() {
	}

	private static SharedPreferences prefs(Context ctx) {
		return ctx.getApplicationContext().getSharedPreferences(YoldaStyle.PREFS, Context.MODE_PRIVATE);
	}

	public static boolean isOn(Context ctx) {
		Boolean o = on;
		if (o == null) on = o = prefs(ctx).getBoolean(PREF, false);
		return o;
	}

	public static void set(Context ctx, boolean v) {
		on = v;
		prefs(ctx).edit().putBoolean(PREF, v).apply();
		YoldaLog.add("Sürüş güvenliği " + (v ? "açıldı" : "kapatıldı"));
		if (v) YoldaRadar.permissionChanged(ctx); // radar kapalıyken de hız gerekir
		update(ctx);
	}

	/** Şu an görüntü örtülü ve klavye kapalı mı. */
	public static boolean hiding() {
		return hiding;
	}

	/** Yeni konum geldi ({@link YoldaRadar#feed}). */
	public static void onSpeed(Context ctx) {
		if (Looper.myLooper() == Looper.getMainLooper()) update(ctx);
		else App.get().getHandler().post(() -> update(ctx));
	}

	private static void update(Context ctx) {
		boolean h;
		if (isOn(ctx)) h = gate.feed(SystemClock.elapsedRealtime(), YoldaRadar.hasFix(), YoldaRadar.speed);
		else {
			gate.reset();
			h = false;
		}
		if (h && !ticking) { // konum kesilse de durum yaşlansın
			ticking = true;
			Context app = ctx.getApplicationContext();
			App.get().getHandler().postDelayed(() -> {
				ticking = false;
				update(app);
			}, 1000);
		}
		if (h == hiding) return;
		hiding = h;
		YoldaLog.add(h ? "Sürüş güvenliği: araç hareket ediyor, görüntü kapandı" : "Sürüş güvenliği: görüntü açıldı");
		for (Runnable r : new ArrayList<>(watchers.values())) r.run();
	}

	/** Ekrandaki görünüm: durum değişince {@code r} çalışır; hemen bir kez de şimdiki durumla. */
	static void watch(View v, Runnable r) {
		watchers.put(v, r);
		r.run();
	}

	static void unwatch(View v) {
		watchers.remove(v);
	}

	/** Sitenin (tarayıcı, YouTube sayfası) üstüne örtü koyar; yalnız sürüşte görünür. */
	public static void cover(View page) {
		if (page instanceof FrameLayout f) f.addView(new Cover(f.getContext()), new FrameLayout.LayoutParams(-1, -1));
	}

	private static final class Cover extends View {
		Cover(Context c) {
			super(c);
			setVisibility(GONE);
			setClickable(true); // dokunuş altındaki siteye geçmesin
			setElevation(YoldaKit.dp(c, 20));
			setOutlineProvider(null);
			setContentDescription(TITLE + ". " + SUB);
		}

		@Override
		protected void onAttachedToWindow() {
			super.onAttachedToWindow();
			watch(this, () -> setVisibility(hiding ? VISIBLE : GONE));
		}

		@Override
		protected void onDetachedFromWindow() {
			unwatch(this);
			super.onDetachedFromWindow();
		}

		@Override
		protected void onDraw(@androidx.annotation.NonNull Canvas c) {
			paint(c, getContext(), getWidth(), getHeight());
		}
	}

	/** Harf boyu (px): küçük oynatıcıda da tam ekranda da kutuya sığar. */
	static float textSize(int w, int h, float density) {
		return Math.max(9 * density, Math.min(22 * density, Math.min(w / 14f, h / 7f)));
	}

	/** Örtü: koyu zemin, kalkan simgesi, iki kısa satır. */
	static void paint(Canvas c, Context ctx, int w, int h) {
		if ((w <= 0) || (h <= 0)) return;
		float d = ctx.getResources().getDisplayMetrics().density, ts = textSize(w, h, d);
		Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
		YoldaLogo.Colors k = YoldaLogo.colors(ctx); // zemin de temanın koyusu: bakır temada lacivert durmasın
		p.setShader(new LinearGradient(0, 0, 0, h, YoldaLogo.mix(k.glow(), 0xFF000000, 0.35f), YoldaLogo.mix(k.base(), 0xFF000000, 0.35f), Shader.TileMode.CLAMP));
		c.drawRect(0, 0, w, h, p);
		p.setShader(null);
		p.setTextAlign(Paint.Align.CENTER);
		p.setTypeface(Typeface.DEFAULT_BOLD);
		p.setTextSize(ts);
		p.setTextSize(Math.min(ts, ts * (w * .92f) / Math.max(1, p.measureText(TITLE))));
		ts = p.getTextSize();
		float icon = ts * 2.2f, all = icon + ts * 3.2f;
		boolean room = h > all * 1.15f;
		float y = (h - (room ? all : ts * 2.6f)) / 2;
		if (room) {
			Drawable s = ctx.getDrawable(R.drawable.yi_shield);
			if (s != null) {
				s = s.mutate();
				s.setTint(YoldaStyle.signal(ctx) | 0xFF000000);
				int l = Math.round((w - icon) / 2), t = Math.round(y);
				s.setBounds(l, t, l + Math.round(icon), t + Math.round(icon));
				s.draw(c);
			}
			y += icon + ts * .6f;
		}
		p.setColor(Color.WHITE);
		c.drawText(TITLE, w / 2f, y + ts, p);
		p.setTypeface(Typeface.DEFAULT);
		p.setTextSize(ts * .82f);
		p.setColor(0xB3FFFFFF);
		c.drawText(SUB, w / 2f, y + ts * 2.35f, p);
	}
}
