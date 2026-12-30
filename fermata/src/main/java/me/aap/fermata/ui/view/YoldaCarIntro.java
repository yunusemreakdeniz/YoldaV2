package me.aap.fermata.ui.view;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Calendar;
import java.util.Locale;

import me.aap.fermata.ui.fragment.YoldaWeather;

/**
 * "Arabam" açıkken açılış: karanlıkta gündüz farları yanar, araba belirir, farlar açılır ve selam yazar; sonra araba ana
 * ekrandaki yerine oturur. Yaklaşık iki saniye, dokununca hemen biter. Açılışta ana iş parçacığı dolu: süre çizilen
 * karelerle ilerler (takılınca atlamaz), beş saniyede her durumda kapanır.
 */
@SuppressLint("ViewConstructor")
public final class YoldaCarIntro extends View {
	/** Test: bu anda (ms) donar; -1: kendi akar. */
	@androidx.annotation.VisibleForTesting
	public static int freezeForTest = -1;
	static final int LAND_MS = 1700, END_MS = 2250;
	private static final int BASE = 0xFF060405;
	private final Paint bg = new Paint(), fog = new Paint(Paint.DITHER_FLAG), ink = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final RectF at = new RectF(), to = new RectF();
	private final View root;
	private final String hello, line;
	private final float d;
	private float t;
	private long last;
	private boolean landing;
	@Nullable
	private YoldaCarStage stage;
	@Nullable
	private Runnable end;

	public YoldaCarIntro(Context ctx, View root) {
		super(ctx);
		this.root = root;
		d = ctx.getResources().getDisplayMetrics().density;
		hello = hello(Calendar.getInstance().get(Calendar.HOUR_OF_DAY));
		line = line();
		setContentDescription(hello);
	}

	static String hello(int h) {
		return (h < 5) ? "İyi geceler" : (h < 12) ? "Günaydın" : (h < 18) ? "İyi günler" : "İyi akşamlar";
	}

	/** "3° · yağmur 02:00": sıcaklık ve değişeceği saat, bilinmiyorsa boş. */
	private static String line() {
		try {
			YoldaWeather.Now n = YoldaWeather.cachedNow();
			if (n == null) return "";
			Calendar c = Calendar.getInstance();
			YoldaAhead.Stop s = YoldaAhead.rain(n, c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE));
			return n.temp() + "° · " + ((s == null) ? YoldaWeather.text(n.code()).toLowerCase(new Locale("tr"))
					: String.format(Locale.ROOT, "%s %02d:%02d", s.label().toLowerCase(new Locale("tr")), (s.at() / 60) % 24, s.at() % 60));
		} catch (Throwable ex) {
			return "";
		}
	}

	public void play(Runnable onEnd) {
		end = onEnd;
		if (freezeForTest < 0) postDelayed(this::finish, 5000);
		invalidate();
	}

	private void finish() {
		Runnable r = end;
		end = null;
		if (stage != null) stage.hold(false);
		if (r != null) post(r); // kendi çizimi sırasında ağaçtan çıkarılmasın
	}

	@Override
	protected void onDetachedFromWindow() {
		super.onDetachedFromWindow();
		if (stage != null) stage.hold(false);
		end = null;
	}

	@SuppressLint("ClickableViewAccessibility")
	@Override
	public boolean onTouchEvent(MotionEvent e) {
		if (e.getActionMasked() == MotionEvent.ACTION_DOWN) t = Math.max(t, LAND_MS + 200);
		return true;
	}

	@Override
	protected void onSizeChanged(int w, int h, int ow, int oh) {
		boolean tall = h > w;
		float q = YoldaCarArt.ratio(getContext(), YoldaCarArt.HERO);
		float cw = tall ? (w * .96f) : Math.min(w * .60f, h * .72f / q), bottom = h * (tall ? .56f : .86f), cx = w * (tall ? .5f : .44f);
		at.set(cx - cw / 2, bottom - cw * q, cx + cw / 2, bottom);
		float foot = bottom - cw * q * .09f;
		fog.setShader(new LinearGradient(0, foot, 0, foot + cw * q * .55f, new int[]{0x99060405, BASE}, null, Shader.TileMode.CLAMP));
	}

	private float part(float from, float till) {
		return Math.max(0, Math.min(1, (t - from) / (till - from)));
	}

	private static float soft(float f) {
		return f * f * (3 - 2 * f);
	}

	@Override
	protected void onDraw(@NonNull Canvas c) {
		int w = getWidth(), h = getHeight();
		if ((w <= 0) || (h <= 0)) return;
		long now = SystemClock.uptimeMillis();
		if (last != 0) t += Math.min(48, now - last);
		last = now;
		if (freezeForTest >= 0) t = freezeForTest;
		if (t >= END_MS) {
			finish();
			return;
		}
		if (!landing && (t >= LAND_MS)) { // ana ekran hazırsa araba oradaki yerine gider
			landing = true;
			stage = YoldaCarStage.find(root);
			RectF r = (stage == null) ? null : stage.place(root);
			if (r == null) stage = null;
			else {
				to.set(r);
				stage.hold(true);
			}
		}
		Context ctx = getContext();
		float drl = soft(part(100, 330)), body = soft(part(420, 900)), day = soft(part(1000, 1330)), beam = part(1000, 1150);
		float go = soft(part(LAND_MS, END_MS - 90)), veil = 1 - soft(part(LAND_MS + 60, END_MS - 90));
		float q = YoldaCarArt.ratio(ctx, YoldaCarArt.HERO), cx = at.centerX(), bottom = at.bottom, cw = at.width();
		if (stage != null) {
			cx += (to.centerX() - cx) * go;
			bottom += (to.bottom - bottom) * go;
			cw += (to.width() - cw) * go;
		}
		bg.setColor(BASE);
		bg.setAlpha(Math.round(255 * veil));
		c.drawRect(0, 0, w, h, bg);
		float gone = (stage == null) ? veil : 1;
		if ((day > 0) && (go == 0)) { // farların yere vuran ışığı ve ıslak zemindeki yansıma
			YoldaCarArt.glow(c, cx - cw * .12f, bottom - cw * q * .05f, cw * .62f, cw * .13f, false, .30f * day);
			float foot = bottom - cw * q * .09f;
			c.save();
			c.scale(1, -1, 0, foot);
			YoldaCarArt.draw(ctx, c, YoldaCarArt.HERO, cx, bottom, cw, .20f * day);
			c.restore();
			c.drawRect(0, foot, w, h, fog);
		}
		if (body > 0) YoldaCarArt.draw(ctx, c, YoldaCarArt.NIGHT, cx, bottom, cw, body * gone);
		if (day > 0) YoldaCarArt.draw(ctx, c, YoldaCarArt.HERO, cx, bottom, cw, day * gone);
		float light = drl * .40f + beam * (.32f + .75f * (1 - part(1150, 1480))); // açılınca bir an parlar
		YoldaCarArt.headlights(c, cx, bottom, cw, q, light * gone);
		float say = soft(part(1080, 1340)) * (1 - part(LAND_MS, LAND_MS + 140)); // selam, ana ekran belirmeden çekilir
		if (say > 0) {
			boolean tall = h > w;
			ink.setTextAlign(tall ? Paint.Align.CENTER : Paint.Align.RIGHT);
			float x = tall ? (w / 2f) : (w - Math.max(28 * d, w * .05f)), y = tall ? (h * .68f) : (h - 58 * d);
			ink.setTypeface(Typeface.DEFAULT_BOLD);
			ink.setTextSize(Math.min(38 * d, h * .095f));
			ink.setColor(0xFFFFFFFF);
			ink.setAlpha(Math.round(255 * say));
			c.drawText(hello, x, y + (1 - say) * 8 * d, ink);
			if (!line.isEmpty()) {
				ink.setTypeface(Typeface.DEFAULT);
				ink.setTextSize(Math.min(19 * d, h * .05f));
				ink.setColor(0xFFDCCFC6);
				ink.setAlpha(Math.round(255 * say));
				c.drawText(line, x, y + 28 * d + (1 - say) * 8 * d, ink);
			}
		}
		postInvalidateOnAnimation();
	}
}
