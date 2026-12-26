package me.aap.fermata.ui.view;

import android.annotation.SuppressLint;
import android.content.Context;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

import me.aap.fermata.R;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.fragment.InfoFragment;
import me.aap.fermata.ui.fragment.NavFragment;
import me.aap.fermata.ui.fragment.TripFragment;
import me.aap.fermata.ui.fragment.YoldaBgCache;
import me.aap.fermata.ui.fragment.YoldaCalendar;
import me.aap.fermata.ui.fragment.YoldaDeck;
import me.aap.fermata.ui.fragment.YoldaDriveCore;
import me.aap.fermata.ui.fragment.YoldaFuel;
import me.aap.fermata.ui.fragment.YoldaFuelLocal;
import me.aap.fermata.ui.fragment.YoldaInfo;
import me.aap.fermata.ui.fragment.YoldaRadar;
import me.aap.fermata.ui.fragment.YoldaSpeak;
import me.aap.fermata.ui.fragment.YoldaWeather;

/**
 * Ana ekranın üst satırındaki günün şeridi: görünümün adı yerine o an işe yarayan tek bilgi (sürüş riski, sıradaki
 * etkinlik, vakit, bugünkü yol, haber…). Birkaç saniyede bir yumuşakça değişir, dokununca ilgili sayfa açılır. Ekranda
 * kartı olan bilgi tekrar edilmez; yol tarifi başlayınca yerini yol şeridi alır.
 */
@SuppressLint("ViewConstructor")
public final class YoldaPulse extends LinearLayout {
	static final long TURN_MS = 12_000;

	/** Şeritte görünen tek bilgi; {@code go}: gidilecek yer (etkinliğin konumu), yoksa boş. */
	public record Fact(String type, @DrawableRes int icon, int color, String title, String sub, String go) {
	}

	private static final YoldaBgCache<List<Fact>> CACHE = new YoldaBgCache<>(60_000L, () -> gather(me.aap.utils.app.App.get()));
	@Nullable
	private static volatile List<Fact> testFacts;
	/** Ekran yeniden kurulunca kaldığı yerden sürsün. */
	private static int turn;

	private final MainActivityDelegate a;
	private final Collection<String> onScreen;
	private final LinearLayout body;
	private final FrameLayout well;
	private final TextView title, sub;
	@Nullable
	private Fact shown;
	/** Canlı sahnede hapın yerine önümüzdeki saatlerin yayı (durak varsa). */
	@Nullable
	private final YoldaAhead ahead;
	private final View chevron;
	private final android.graphics.drawable.Drawable glass;
	@Nullable
	private static volatile List<YoldaAhead.Stop> testStops;

	/** @param onScreen ekranda kartı olan bilgi türleri: yalnız başka bilgi yoksa gösterilir */
	public YoldaPulse(Context ctx, MainActivityDelegate a, Collection<String> onScreen) {
		super(ctx);
		this.a = a;
		this.onScreen = onScreen;
		YoldaStyle.Theme th = YoldaStyle.current(ctx);
		setGravity(Gravity.CENTER_VERTICAL);
		setMinimumHeight(YoldaKit.dp(ctx, 48));
		setPadding(YoldaKit.dp(ctx, 7), 0, YoldaKit.dp(ctx, 12), 0);
		glass = YoldaStyle.glass(ctx, th, 999);
		setBackground(glass);
		setClickable(true);
		setFocusable(true);
		setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			open();
		});
		YoldaMotion.press(this);
		body = new LinearLayout(ctx);
		body.setGravity(Gravity.CENTER_VERTICAL);
		well = new FrameLayout(ctx);
		body.addView(well, new LayoutParams(YoldaKit.dp(ctx, 34), YoldaKit.dp(ctx, 34)));
		LinearLayout tx = YoldaKit.vbox(ctx);
		title = YoldaKit.text(ctx, "", 15, true, th.ink);
		title.setEllipsize(TextUtils.TruncateAt.END);
		title.setIncludeFontPadding(false);
		sub = YoldaKit.one(ctx, "", 12, false, th.muted);
		sub.setIncludeFontPadding(false);
		sub.setPadding(0, YoldaKit.dp(ctx, 2), 0, 0);
		sub.setFontFeatureSettings("tnum");
		tx.addView(title);
		tx.addView(sub);
		LayoutParams tl = new LayoutParams(0, -2, 1f);
		tl.leftMargin = YoldaKit.dp(ctx, 10);
		body.addView(tx, tl);
		addView(body, new LayoutParams(0, -2, 1f));
		chevron = YoldaKit.chevron(ctx);
		addView(chevron);
		ahead = YoldaWorld.backed(ctx) ? new YoldaAhead(ctx) : null;
		if (ahead != null) {
			ahead.setVisibility(GONE);
			ahead.setClickable(true);
			ahead.setOnClickListener(v -> {
				YoldaAhead.Stop s = ahead.touched();
				if (s == null) return;
				YoldaStyle.haptic(v);
				go(s.type().equals("sun") ? YoldaDeck.WEATHER : s.type(), s.go(), s.time() + ", " + s.label());
			});
			addView(ahead, new LayoutParams(-1, YoldaKit.dp(ctx, YoldaStyle.TITLE_ROW)));
		}
		bind(greeting());
		arc();
	}

	/** Durak varsa yay, yoksa hap. Yay görünüyorsa true. */
	private boolean arc() {
		if (ahead == null) return false;
		List<YoldaAhead.Stop> l = testStops;
		if (l == null) l = (testFacts != null) ? List.of() : YoldaAhead.CACHE.get(List.of());
		boolean on = !l.isEmpty();
		if (on) ahead.show(l);
		if (on == (ahead.getVisibility() == VISIBLE)) return on;
		ahead.setVisibility(on ? VISIBLE : GONE);
		body.setVisibility(on ? GONE : VISIBLE);
		chevron.setVisibility(on ? GONE : VISIBLE);
		setBackground(on ? null : glass);
		int l1 = YoldaKit.dp(getContext(), on ? 0 : 7), r1 = YoldaKit.dp(getContext(), on ? 0 : 12);
		setPadding(l1, 0, r1, 0);
		setClickable(!on);
		setFocusable(!on);
		return on;
	}

	// ---- bilgiler ----

	/** Arka planda: elde olan bilgiler, önem sırasıyla. */
	private static List<Fact> gather(Context ctx) {
		List<Fact> l = new ArrayList<>();
		add(l, () -> weather(l));
		add(l, () -> event(ctx, l));
		add(l, () -> prayer(ctx, l));
		add(l, () -> trip(ctx, l));
		add(l, () -> fuel(ctx, l));
		add(l, () -> {
			// haberler yalnız kartı kullanılmışsa (kayıt varsa) yenilenir
			if (YoldaInfo.news(ctx, false).isEmpty()) return;
			List<YoldaInfo.News> n = YoldaInfo.news(ctx, true);
			for (int i = 0; i < Math.min(6, n.size()); i++) l.add(new Fact("news", R.drawable.yi_news, 0xFFF9A8D4, n.get(i).title(), "", ""));
		});
		return l;
	}

	/** Bir kaynak okunamazsa öbürleri yine görünür. */
	private static void add(List<Fact> l, Runnable r) {
		try {
			r.run();
		} catch (Throwable ignore) {
		}
	}

	private static void weather(List<Fact> l) {
		YoldaWeather.Now n = YoldaWeather.cachedNow();
		if (n == null) return;
		String risk = YoldaWeather.driveAlert(n), hint = YoldaWeather.changeHint(n);
		String now = YoldaWeather.text(n.code()) + " · " + n.temp() + "°";
		if (!risk.isEmpty()) {
			String[] p = risk.split(" · ", 2);
			l.add(new Fact("alert", R.drawable.yi_rain, 0xFFFDBA74, p[0], ((p.length > 1) ? upper(p[1]) + " · " : "") + "dikkatli sür", ""));
		} else if (!hint.isEmpty()) l.add(new Fact(YoldaDeck.WEATHER, R.drawable.yi_rain, 0xFF7DD3FC, upper(hint), "Şimdi " + now, ""));
	}

	private static void event(Context ctx, List<Fact> l) {
		long now = System.currentTimeMillis();
		for (YoldaCalendar.Event e : YoldaCalendar.upcoming(ctx)) {
			if (e.allDay() || (e.begin() - now > 14 * 3_600_000L)) continue;
			l.add(new Fact(YoldaDeck.CALENDAR, e.location().isEmpty() ? R.drawable.yi_clock : R.drawable.yi_place, 0xFFA5B4FC, e.title(),
					YoldaCalendar.when(e, now) + (e.location().isEmpty() ? "" : (" · " + e.location())), e.location()));
			return;
		}
	}

	private static void prayer(Context ctx, List<Fact> l) {
		if (YoldaInfo.prayers(ctx, false).isEmpty()) return; // hiç kullanılmamış
		Fact f = prayerFact(YoldaInfo.prayers(ctx, true), minute());
		if (f != null) l.add(f);
	}

	@Nullable
	static Fact prayerFact(List<YoldaInfo.Prayer> pl, int minute) {
		YoldaInfo.Prayer p = YoldaInfo.next(pl, minute);
		if ((p == null) || (p.minute() < 0)) return null;
		return new Fact("prayer", R.drawable.yi_clock, 0xFF86EFAC, p.name() + " " + p.time(), YoldaInfo.left(p, minute) + " kaldı", "");
	}

	private static void trip(Context ctx, List<Fact> l) {
		Calendar c = Calendar.getInstance();
		c.set(Calendar.HOUR_OF_DAY, 0);
		c.set(Calendar.MINUTE, 0);
		c.set(Calendar.SECOND, 0);
		int m = YoldaRadar.tripActive() ? YoldaRadar.tripMeters() : 0;
		long ms = 0;
		int n = 0;
		for (YoldaDriveCore.TripRec r : YoldaRadar.trips(ctx)) {
			if (r.startWall() < c.getTimeInMillis()) continue;
			m += r.meters();
			ms += r.durationMs();
			n++;
		}
		if (m < 1000) return;
		l.add(new Fact(YoldaDeck.TRIPS, R.drawable.yi_car, 0xFFF2C14E, String.format(new Locale("tr"), "Bugün %.0f km", m / 1000f),
				(n == 0) ? "Yolculuk sürüyor" : (n + " yolculuk · " + YoldaDriveCore.duration(ms)), ""));
	}

	private static void fuel(Context ctx, List<Fact> l) {
		String t = YoldaFuel.type(ctx);
		Object[] p = YoldaFuelLocal.price(ctx, t, YoldaFuel.cached(ctx));
		double v = (double) p[0];
		if (Double.isNaN(v) || (v <= 0)) return;
		l.add(new Fact(YoldaDeck.FUEL, R.drawable.yi_fuel, 0xFFF59E6B, YoldaFuel.label(t) + " " + YoldaFuel.money(v), upper((String) p[1]), ""));
	}

	private static int minute() {
		Calendar c = Calendar.getInstance();
		return c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE);
	}

	private static String upper(String s) {
		return s.isEmpty() ? s : (s.substring(0, 1).toUpperCase(new Locale("tr")) + s.substring(1));
	}

	/** Hiç bilgi yokken: selam ve sesli komut. */
	private static Fact greeting() {
		int h = minute() / 60;
		return new Fact("hello", R.drawable.yi_mic, 0xFFF2C14E, (h < 5) ? "İyi geceler" : (h < 12) ? "Günaydın" : (h < 18) ? "İyi günler" : "İyi akşamlar",
				"Dokun, ne istediğini söyle", "");
	}

	/** Kartı ekranda olanlar elenir; geriye bir şey kalmıyorsa hepsi kalır. */
	static List<Fact> pick(List<Fact> all, Collection<String> onScreen) {
		List<Fact> l = new ArrayList<>();
		for (Fact f : all) if (!onScreen.contains(f.type())) l.add(f);
		return l.isEmpty() ? all : l;
	}

	// ---- gösterim ----

	private final Runnable next = new Runnable() {
		@Override
		public void run() {
			removeCallbacks(this);
			if (!isAttachedToWindow() || (getWindowVisibility() != VISIBLE)) return;
			long wait = TURN_MS;
			if (isShown() && arc()) wait = 30_000;
			else if (isShown() && (body.getWidth() > 0)) {
				List<Fact> test = testFacts, l = pick((test != null) ? test : CACHE.get(List.of()), onScreen);
				if ((l.isEmpty() && !CACHE.loaded()) || ((ahead != null) && !YoldaAhead.CACHE.loaded())) wait = 1500; // ilk yükleme sürüyor
				Fact f = null;
				for (int i = 0; (i < l.size()) && (f == null); i++) {
					Fact g = l.get(Math.floorMod(turn++, l.size()));
					if (fits(g)) f = g;
				}
				swap((f != null) ? f : greeting());
			} else wait = 1000;
			postDelayed(this, wait);
		}
	};

	/** Haber başlığı iki satıra tam sığıyorsa gösterilir ("…" ile kesilmez). */
	private boolean fits(Fact f) {
		if (!f.sub().isEmpty()) return true;
		int w = title.getWidth();
		if (w <= 0) return false;
		android.text.TextPaint p = new android.text.TextPaint(title.getPaint());
		p.setTextSize(px(13.5f));
		return StaticLayout.Builder.obtain(f.title(), 0, f.title().length(), p, w).setAlignment(Layout.Alignment.ALIGN_NORMAL)
				.build().getLineCount() <= 2;
	}

	private float px(float sp) {
		return android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_SP, sp, getResources().getDisplayMetrics());
	}

	private void swap(Fact f) {
		if (f.equals(shown)) return;
		body.animate().cancel();
		if (YoldaMotion.still()) {
			body.setAlpha(1f);
			body.setTranslationY(0);
			bind(f);
			return;
		}
		float d = YoldaKit.dp(getContext(), 9);
		body.animate().alpha(0f).translationY(-d).setDuration(170).withEndAction(() -> {
			bind(f);
			body.setTranslationY(d);
			body.animate().alpha(1f).translationY(0).setDuration(240).start();
		}).start();
	}

	private void bind(Fact f) {
		shown = f;
		boolean two = f.sub().isEmpty();
		title.setTextSize(two ? 13.5f : 15);
		title.setMaxLines(two ? 2 : 1);
		title.setText(f.title());
		sub.setText(f.sub());
		sub.setVisibility(two ? GONE : VISIBLE);
		well.removeAllViews();
		well.addView(YoldaKit.iconTile(getContext(), f.icon(), f.color(), 34), new FrameLayout.LayoutParams(-1, -1));
		setContentDescription(two ? f.title() : (f.title() + ", " + f.sub()));
	}

	private void open() {
		Fact f = shown;
		if (f != null) go(f.type(), f.go(), f.sub() + ", " + f.title());
	}

	private void go(String type, String place, String say) {
		switch (type) {
			case "alert", YoldaDeck.WEATHER -> a.showFragment(R.id.yolda_weather_fragment);
			case YoldaDeck.TRIPS -> {
				TripFragment.showIndex = 0;
				a.showFragment(R.id.yolda_trip_fragment);
			}
			case YoldaDeck.FUEL -> a.showFragment(R.id.yolda_fuel_fragment);
			case "prayer", "news" -> {
				InfoFragment.mode = type;
				a.showFragment(R.id.yolda_info_fragment);
			}
			case YoldaDeck.CALENDAR -> {
				if (place.isEmpty()) YoldaSpeak.sayAlways(getContext(), say);
				else NavFragment.navigateTo(getContext(), place, true);
			}
			default -> a.startVoiceAssistant();
		}
	}

	@Override
	protected void onAttachedToWindow() {
		super.onAttachedToWindow();
		postDelayed(next, 600);
	}

	@Override
	protected void onDetachedFromWindow() {
		removeCallbacks(next);
		super.onDetachedFromWindow();
	}

	@Override
	protected void onWindowVisibilityChanged(int v) {
		super.onWindowVisibilityChanged(v);
		removeCallbacks(next);
		if (v == VISIBLE) postDelayed(next, 600);
	}

	/** Testler: verilen bilgiler (null: gerçekler). */
	public static void forTest(@Nullable List<Fact> l) {
		testFacts = l;
		turn = 0;
	}

	/** Testler: yaydaki duraklar "saat|ad|tür" (null: gerçekler). */
	public static void stopsForTest(@Nullable List<String> l) {
		List<YoldaAhead.Stop> s = new ArrayList<>();
		if (l != null) for (String x : l) {
			String[] p = x.split("\\|");
			s.add(new YoldaAhead.Stop(p[2], Integer.parseInt(p[0].substring(0, 2)) * 60 + Integer.parseInt(p[0].substring(3)), p[1], "", p[2].equals(YoldaDeck.WEATHER)));
		}
		testStops = (l == null) ? null : s;
	}

	/** Testler: yay görünüyorsa durak sayısı, hapsa 0. */
	public int arcForTest() {
		return ((ahead != null) && ahead.isShown()) ? ahead.stops().size() : 0;
	}

	/** Testler: şu an yazan bilgi. */
	@NonNull
	public String textForTest() {
		return ((ahead != null) && (ahead.getVisibility() == VISIBLE)) ? String.valueOf(ahead.getContentDescription()) : (title.getText() + "|" + sub.getText());
	}
}
