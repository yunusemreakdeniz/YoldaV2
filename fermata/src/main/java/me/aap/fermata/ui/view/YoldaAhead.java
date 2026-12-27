package me.aap.fermata.ui.view;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.text.TextPaint;
import android.text.TextUtils;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import me.aap.fermata.ui.fragment.YoldaBgCache;
import me.aap.fermata.ui.fragment.YoldaCalendar;
import me.aap.fermata.ui.fragment.YoldaDeck;
import me.aap.fermata.ui.fragment.YoldaInfo;
import me.aap.fermata.ui.fragment.YoldaRadar;
import me.aap.fermata.ui.fragment.YoldaWeather;

/**
 * Önündeki yol (tasarım onayı 26 Ara): üst satırda, gökyüzünde bir yay. Solda "şimdi", üstünde sırayla önümüzdeki
 * duraklar: randevu, yağmurun başlayacağı saat, vakit, gün batımı. Durağa dokununca kendi sayfası açılır. Yalnız canlı
 * sahnede ({@link YoldaWorld}); {@link YoldaPulse} barındırır.
 */
@SuppressLint("ViewConstructor")
final class YoldaAhead extends View {
	static final int MAX = 3;

	/** Yay üstündeki durak; {@code at}: günün dakikası (yarınsa 1440 eklenmiş), {@code hot}: sürüş için uyarı. */
	public record Stop(String type, int at, String label, String go, boolean hot) {
		String time() {
			return String.format(Locale.ROOT, "%02d:%02d", at / 60 % 24, at % 60);
		}
	}

	static final YoldaBgCache<List<Stop>> CACHE = new YoldaBgCache<>(60_000L, () -> gather(me.aap.utils.app.App.get()));

	private final TextPaint big = new TextPaint(Paint.ANTI_ALIAS_FLAG), small = new TextPaint(Paint.ANTI_ALIAS_FLAG);
	private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG), dot = new Paint(Paint.ANTI_ALIAS_FLAG), glow = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Path arc = new Path();
	private final int light, dark;
	private final float d;
	private List<Stop> all = List.of(), stops = all;
	private float touchX;

	YoldaAhead(Context ctx) {
		super(ctx);
		d = getResources().getDisplayMetrics().density;
		YoldaStyle.Theme t = YoldaStyle.current(ctx);
		light = YoldaMetal.on(ctx) ? YoldaMetal.tone(ctx).hi() : YoldaRoad.mix(t.accent | 0xFF000000, 0xFFFFFFFF, .62f);
		dark = YoldaRoad.mix(t.base | 0xFF000000, 0xFF000000, .4f);
		big.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
		big.setColor(0xFFFFFFFF);
		small.setColor(0xE6FFFFFF);
		for (TextPaint p : new TextPaint[]{big, small}) {
			p.setTextAlign(Paint.Align.CENTER);
			p.setShadowLayer(3 * d, 0, d, 0xA6000000);
		}
		big.setFontFeatureSettings("tnum");
		line.setStyle(Paint.Style.STROKE);
		line.setStrokeWidth(1.8f * d);
		line.setStrokeCap(Paint.Cap.ROUND);
	}

	void show(List<Stop> list) {
		all = list;
		List<Stop> l = fit(list, getWidth() / d);
		if (l.equals(stops)) return;
		stops = l;
		StringBuilder s = new StringBuilder("Önümüzdeki saatler");
		for (Stop x : l) s.append(", ").append(x.time()).append(' ').append(x.label());
		setContentDescription(s);
		invalidate();
	}

	List<Stop> stops() {
		return stops;
	}

	/** Dar yerde daha az durak: her durağa en az 84 dp. */
	static List<Stop> fit(List<Stop> l, float widthDp) {
		int n = (widthDp <= 0) ? MAX : Math.max(1, Math.min(MAX, (int) ((widthDp - 56) / 84)));
		return (l.size() > n) ? List.copyOf(l.subList(0, n)) : l;
	}

	// ---- duraklar ----

	private static List<Stop> gather(Context ctx) {
		Calendar c = Calendar.getInstance();
		int now = c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE);
		long ms = System.currentTimeMillis();
		List<Stop> l = new ArrayList<>();
		part(() -> {
			int n = 0;
			for (YoldaCalendar.Event e : YoldaCalendar.upcoming(ctx)) {
				long in = (e.begin() - ms) / 60_000L;
				if (e.allDay() || (in < 0) || (in > 14 * 60) || (n++ >= 2)) continue;
				l.add(new Stop(YoldaDeck.CALENDAR, now + (int) in, e.title(), e.location(), false));
			}
		});
		part(() -> {
			Stop s = rain(YoldaWeather.cachedNow(), now);
			if (s != null) l.add(s);
		});
		part(() -> {
			if (YoldaInfo.prayers(ctx, false).isEmpty()) return; // hiç kullanılmamış
			int n = 0;
			for (YoldaInfo.Prayer p : YoldaInfo.prayers(ctx, true))
				if ((p.minute() > now) && (n++ < 2)) l.add(new Stop("prayer", p.minute(), p.name(), "", false));
		});
		part(() -> {
			Stop s = sun(ms, now, YoldaRadar.lat, YoldaRadar.lon);
			if (s != null) l.add(s);
		});
		return order(l);
	}

	private static void part(Runnable r) {
		try {
			r.run();
		} catch (Throwable ignore) { // bir kaynak okunamazsa öbürleri görünür
		}
	}

	/** Zaman sırası; aynı dakikalara denk gelen (akşam vakti ve gün batımı) bir kez, en çok üç durak. */
	static List<Stop> order(List<Stop> all) {
		List<Stop> l = new ArrayList<>(all), out = new ArrayList<>();
		l.sort((a, b) -> Integer.compare(a.at(), b.at()));
		for (Stop s : l) {
			boolean same = false;
			for (Stop o : out)
				if (o.type().equals("sun") || s.type().equals("sun")) // vakit cetveli gün doğumundan birkaç dakika oynar
					same |= Math.abs(o.at() - s.at()) <= ((o.type().equals("prayer") || s.type().equals("prayer")) ? 20 : 8);
			if (!same && (out.size() < MAX)) out.add(s);
		}
		return out;
	}

	/** Havanın değişeceği saat: kuruysa ilk yağış, yağışlıysa dineceği saat. */
	@Nullable
	static Stop rain(@Nullable YoldaWeather.Now n, int now) {
		if (n == null) return null;
		boolean wet = n.code() >= 51;
		for (int i = 1; i < n.hours().size(); i++) {
			YoldaWeather.Hour h = n.hours().get(i);
			int c = h.code();
			if ((c >= 51) == wet) continue;
			int at = Integer.parseInt(h.time().substring(0, 2)) * 60;
			if (at <= now) at += 1440;
			String s = wet ? "Yağış diner" : (((c >= 71) && (c <= 77)) || ((c >= 85) && (c <= 86))) ? "Kar" : (c >= 95) ? "Fırtına" : "Yağmur";
			return new Stop(YoldaDeck.WEATHER, at, s, "", !wet);
		}
		return null;
	}

	/** Sıradaki gün batımı ya da doğumu (12 saat içinde). */
	@Nullable
	static Stop sun(long ms, int now, double lat, double lon) {
		if (Double.isNaN(lat) || Double.isNaN(lon)) return null;
		boolean up = YoldaRoad.sunAltitude(ms, lat, lon) > -.83f;
		for (int m = 1; m <= 12 * 60; m++)
			if ((YoldaRoad.sunAltitude(ms + m * 60_000L, lat, lon) > -.83f) != up)
				return new Stop("sun", now + m, up ? "Gün batımı" : "Gün doğumu", "", false);
		return null;
	}

	// ---- çizim ----

	@Override
	protected void onSizeChanged(int w, int h, int ow, int oh) {
		show(all);
		arc.rewind();
		for (int i = 0; i <= 40; i++) {
			float q = i / 40f;
			if (i == 0) arc.moveTo(x(q), y(q));
			else arc.lineTo(x(q), y(q));
		}
		line.setShader(new LinearGradient(0, 0, w, 0, new int[]{light, YoldaStyle.alpha(light, .60f), YoldaStyle.alpha(light, .10f)},
				new float[]{0f, .6f, 1f}, Shader.TileMode.CLAMP));
		big.setTextSize(Math.min(15 * d, h * .29f));
		small.setTextSize(Math.min(11.5f * d, h * .225f));
	}

	private float x(float q) {
		return 4 * d + q * (getWidth() - 8 * d);
	}

	private float y(float q) {
		float h = getHeight(), o = 1 - q;
		return h * (.50f * o * o * o + 3 * .02f * o * o * q + 3 * .0f * o * q * q + .36f * q * q * q) + 4 * d;
	}

	private float at(int i) {
		int n = stops.size();
		return (n == 1) ? .60f : (n == 2) ? (.40f + .40f * i) : (.33f + .265f * i);
	}

	@Override
	protected void onDraw(@NonNull Canvas c) {
		float h = getHeight(), now = .085f;
		if ((getWidth() <= 0) || (h <= 0)) return;
		c.drawPath(arc, line);
		YoldaSky.glow(c, glow, x(now), y(now), 15 * d, light, 0xB0);
		dot.setStyle(Paint.Style.FILL);
		dot.setColor(0xFFFFFFFF);
		c.drawCircle(x(now), y(now), 4.6f * d, dot);
		float gap = big.getTextSize() * 1.02f, wide = (stops.size() > 1) ? (x(at(1)) - x(at(0)) - 6 * d) : getWidth() * .5f;
		c.drawText("şimdi", Math.max(x(now), small.measureText("şimdi") / 2 + d), Math.min(h - small.descent(), y(now) + 19 * d), small);
		for (int i = 0; i < stops.size(); i++) {
			Stop s = stops.get(i);
			float x = x(at(i)), y = y(at(i)), room = Math.min(wide, 2 * (getWidth() - x));
			int col = s.hot() ? 0xFFFFB067 : light;
			dot.setStyle(Paint.Style.FILL);
			dot.setColor(s.hot() ? col : dark);
			c.drawCircle(x, y, 3.6f * d, dot);
			dot.setStyle(Paint.Style.STROKE);
			dot.setStrokeWidth(1.8f * d);
			dot.setColor(col);
			c.drawCircle(x, y, 3.8f * d, dot);
			float t = Math.min(y + 6 * d + gap, h - small.descent() - small.getTextSize() * 1.18f - .5f * d); // "Gün doğumu"nun ğ'si altta kesiliyordu
			c.drawText(s.time(), x, t, big);
			c.drawText(TextUtils.ellipsize(s.label(), small, room, TextUtils.TruncateAt.END).toString(), x, t + small.getTextSize() * 1.18f, small);
		}
	}

	@SuppressLint("ClickableViewAccessibility")
	@Override
	public boolean onTouchEvent(MotionEvent e) {
		touchX = e.getX();
		return super.onTouchEvent(e);
	}

	/** Dokunulan yere en yakın durak. */
	@Nullable
	Stop touched() {
		Stop best = null;
		float near = Float.MAX_VALUE;
		for (int i = 0; i < stops.size(); i++) {
			float g = Math.abs(touchX - x(at(i)));
			if (g < near) {
				near = g;
				best = stops.get(i);
			}
		}
		return best;
	}
}
