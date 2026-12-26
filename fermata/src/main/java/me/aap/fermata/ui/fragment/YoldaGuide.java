package me.aap.fermata.ui.fragment;

import android.annotation.SuppressLint;
import android.content.Context;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Looper;
import android.os.SystemClock;

import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import me.aap.fermata.ui.view.YoldaStyle;
import me.aap.fermata.ui.view.YoldaTurn;
import me.aap.utils.app.App;

/**
 * Yolda'nın kendi yol tarifi: konumu yola oturtur, dönüşleri söyler, yoldan çıkınca yeniden hesaplar. Sıradaki dönüş
 * {@link YoldaMapsNav} üzerinden Navigasyon kartına, üst şeride ve telefon kumandasına da gider: sayfadan çıkınca tarif
 * sürer. Bütün durum ana iş parçacığında değişir.
 */
public final class YoldaGuide {
	private static final String MUTE = "nav_mute";
	/** Yoldan bu kadar (m) uzak kalınca yeniden hesaplanır; hesaplar arası en az {@link #AGAIN}. */
	private static final double OFF = 60;
	private static final long AGAIN = 15_000;
	/** Konum gelmezse araç son hızıyla en çok bu kadar yürütülür. */
	private static final long COAST = 4000;
	private static final ExecutorService NET = Executors.newSingleThreadExecutor();
	private static final Set<Runnable> listeners = new CopyOnWriteArraySet<>();

	@Nullable
	private static volatile YoldaRoute.Plan plan;
	private static String label = "";
	private static int at, off;
	private static double speed, shown = -1, offLat, offLon, offHead;
	private static long fixAt, frameAt, routeAt;
	private static boolean busy, offRoute;
	/** Yolculuk Google Haritalar'da da sürüyor: ses onda, burada yalnız harita ve kartlar. */
	private static boolean follow;
	/** Son söylenen dönüş ve kademesi. */
	@Nullable
	private static YoldaRoute.Step saidStep;
	private static int saidLevel;

	private static int watchers;
	@Nullable
	private static LocationManager lm;

	private YoldaGuide() {
	}

	public static boolean active() {
		return plan != null;
	}

	@Nullable
	public static YoldaRoute.Plan plan() {
		return plan;
	}

	/** Hedefin görünen adı. */
	public static String label() {
		return label;
	}

	public static void addListener(Runnable r) {
		listeners.add(r);
	}

	public static void removeListener(Runnable r) {
		listeners.remove(r);
	}

	private static void changed() {
		for (Runnable r : listeners) r.run();
	}

	public static boolean muted(Context ctx) {
		return ctx.getApplicationContext().getSharedPreferences(YoldaStyle.PREFS, Context.MODE_PRIVATE).getBoolean(MUTE, false);
	}

	public static void mute(Context ctx, boolean on) {
		ctx.getApplicationContext().getSharedPreferences(YoldaStyle.PREFS, Context.MODE_PRIVATE).edit().putBoolean(MUTE, on).apply();
		if (on) YoldaSpeak.stop();
	}

	// ---- tarif ----

	/** Yola çık. */
	public static void start(Context ctx, YoldaRoute.Plan p, String name) {
		begin(ctx, p, name, false);
	}

	/** Google Haritalar'da süren yolculuğu Yolda'nın haritasında da sürdür (sessiz: sesi Haritalar verir). */
	static void follow(Context ctx, YoldaRoute.Plan p, String name) {
		begin(ctx, p, name, true);
	}

	static boolean following() {
		return follow && active();
	}

	/** Haritalar "vardın" dedi. */
	static void arrived() {
		if (!active()) return;
		end();
		YoldaMapsNav.ownArrive();
		changed();
	}

	/** Konum bir kez okunsun (sayfa kapalıyken Haritalar eşlemesi için): en çok 20 sn dinlenir. */
	static void peek(Context ctx) {
		if (peeking) return;
		peeking = true;
		watch(ctx, true);
		App.get().getHandler().postDelayed(() -> {
			peeking = false;
			watch(App.get(), false);
		}, 20_000);
	}

	private static boolean peeking;

	private static void begin(Context ctx, YoldaRoute.Plan p, String name, boolean quiet) {
		boolean was = active();
		follow = quiet;
		plan = p;
		label = name;
		at = off = 0;
		speed = 0;
		shown = -1;
		offRoute = false;
		saidStep = null;
		saidLevel = 0;
		fixAt = 0;
		routeAt = SystemClock.elapsedRealtime();
		YoldaMapsNav.onDestination(name);
		if (!was) watch(ctx, true);
		YoldaLog.add((quiet ? "Yol tarifi: Haritalar'daki yolculuk Yolda'da da başladı, " : "Yol tarifi: Yolda başladı, ") + YoldaRoute.dist(p.meters()) + ", " + YoldaRoute.time(p.seconds())
				+ (p.live() ? " (canlı trafik)" : ""));
		YoldaRoute.Step n = YoldaRoute.next(p, 0);
		say(ctx, spoken(p.meters()) + ", " + YoldaRoute.time(p.seconds()).replace(" sa ", " saat ").replace(" dk", " dakika")
				+ ". " + ((n != null) && !n.arrive() ? (YoldaRoute.say(n, round(n.at())) + ".") : ""));
		if (n != null) level(n, n.at());
		publish(ctx);
		if (!Double.isNaN(YoldaRadar.lat)) fix(ctx, YoldaRadar.lat, YoldaRadar.lon, Math.max(0, YoldaRadar.speed) / 3.6, YoldaRadar.heading);
		changed();
	}

	/** Tarifi bitir. */
	public static void stop() {
		if (!active()) return;
		end();
		YoldaMapsNav.ownStop();
		changed();
	}

	private static void end() {
		plan = null;
		offRoute = follow = false;
		watch(App.get(), false);
	}

	/** Kalan yol (m). */
	public static int left() {
		YoldaRoute.Plan p = plan;
		return (p == null) ? 0 : Math.max(0, p.meters() - at);
	}

	/** Kalan süre (sn). */
	public static int seconds() {
		YoldaRoute.Plan p = plan;
		return (p == null) ? 0 : Math.round(p.seconds() * (left() / (float) Math.max(1, p.meters())));
	}

	/** Yolun kaçıncı metresinde. */
	public static int progress() {
		return at;
	}

	@Nullable
	public static YoldaRoute.Step next() {
		YoldaRoute.Plan p = plan;
		return (p == null) ? null : YoldaRoute.next(p, at);
	}

	/** Yoldaki sıradaki radar (yoksa null). */
	@Nullable
	public static YoldaRoute.Cam cam() {
		YoldaRoute.Plan p = plan;
		if (p != null) for (YoldaRoute.Cam c : p.cams()) if (c.at() > at) return c;
		return null;
	}

	/** Yeni yol hesaplanıyor mu. */
	public static boolean rerouting() {
		return busy;
	}

	/** Haritadaki aracın yeri (kare kare): {enlem, boylam, yön, metre, hız}. */
	@Nullable
	public static double[] position(long now) {
		YoldaRoute.Plan p = plan;
		if (p == null) return null;
		double est = Math.min(p.meters(), at + ((fixAt == 0) ? 0 : speed * Math.min(COAST, now - fixAt) / 1000));
		double dt = Math.min(.5, (now - frameAt) / 1000d);
		frameAt = now;
		if ((shown < 0) || (Math.abs(est - shown) > 250)) shown = est;
		else shown += (est - shown) * Math.min(1, dt * 3);
		if (offRoute) return new double[]{offLat, offLon, (offHead >= 0) ? offHead : 0, at, 0};
		double[] a = YoldaRoute.at(p, shown), b = YoldaRoute.at(p, Math.min(p.meters(), shown + 14));
		double hd = (p.meters() - shown > 14) ? YoldaRadarCore.bearing(a[0], a[1], b[0], b[1]) : a[2];
		return new double[]{a[0], a[1], hd, shown, speed + ((Math.abs(est - shown) > 1) ? 1 : 0)};
	}

	private static double roamLat, roamLon, roamHead = -1;
	private static double roamSpeed;
	private static long roamAt, roamFrame;
	private static double[] roam;

	/** Rota bilinmeden süren yolculukta aracın yeri (kare kare): son konumdan hızıyla yürür, yumuşak izler. */
	@Nullable
	static double[] roam(long now) {
		if (roamAt == 0) {
			double[] m = me();
			return (m == null) ? null : new double[]{m[0], m[1], Math.max(0, m[2]), 0, 0};
		}
		double run = roamSpeed * Math.min(COAST, now - roamAt) / 1000, h = Math.toRadians(Math.max(0, roamHead));
		double la = roamLat + run * Math.cos(h) / 111_320, lo = roamLon + run * Math.sin(h) / (111_320 * Math.cos(Math.toRadians(roamLat)));
		double dt = Math.min(.5, (now - roamFrame) / 1000d), k = 1 - Math.exp(-dt * 3);
		roamFrame = now;
		if ((roam == null) || (Math.abs(roam[0] - la) + Math.abs(roam[1] - lo) > .004)) roam = new double[]{la, lo, Math.max(0, roamHead), 0, 0};
		double left = Math.abs(la - roam[0]) + Math.abs(lo - roam[1]);
		roam[0] += (la - roam[0]) * k;
		roam[1] += (lo - roam[1]) * k;
		roam[2] = Math.max(0, roamHead);
		roam[4] = (roamSpeed > .7) ? roamSpeed : (left > 1e-5) ? .5 : 0;
		return roam;
	}

	/** Yeni konum (hız m/sn, yön -1: bilinmiyor). */
	private static void fix(Context ctx, double la, double lo, double sp, double head) {
		YoldaRoute.Plan p = plan;
		if (p == null) return;
		YoldaRoute.Snap s = YoldaRoute.snap(p, la, lo, (fixAt == 0) ? -1 : at);
		fixAt = SystemClock.uptimeMillis();
		speed = (sp < .7) ? 0 : sp;
		if (s.off() > OFF) {
			offRoute = true;
			offLat = la;
			offLon = lo;
			offHead = head;
			if (++off >= 3) reroute(ctx, la, lo);
			publish(ctx);
			changed();
			return;
		}
		off = 0;
		offRoute = false;
		at = s.at();
		if ((p.meters() - at < 30) || ((p.meters() - at < 80) && (speed < 1.5))) {
			say(ctx, "Hedefine vardın");
			end();
			YoldaMapsNav.ownArrive();
			changed();
			return;
		}
		announce(ctx, p);
		publish(ctx);
		changed();
	}

	private static void reroute(Context ctx, double la, double lo) {
		long now = SystemClock.elapsedRealtime();
		YoldaRoute.Plan old = plan;
		if (busy || (old == null) || (now - routeAt < AGAIN)) return;
		routeAt = now;
		busy = true;
		YoldaLog.add("Yol tarifi: yoldan çıkıldı, yeniden hesaplanıyor");
		Context app = ctx.getApplicationContext();
		int n = old.pts().length;
		String to = String.format(java.util.Locale.ROOT, "%.6f,%.6f", old.pts()[n - 2], old.pts()[n - 1]);
		NET.submit(() -> {
			List<YoldaRoute.Plan> l = null;
			try {
				l = YoldaRoute.fetch(app, to, la, lo);
			} catch (Throwable ex) {
				YoldaLog.add("Yol tarifi: yeni yol alınamadı, " + ex.getClass().getSimpleName());
			}
			YoldaRoute.Plan p = ((l == null) || l.isEmpty()) ? null : l.get(0);
			App.get().getHandler().post(() -> {
				busy = false;
				if ((p == null) || (plan != old)) {
					changed();
					return;
				}
				plan = p;
				at = off = 0;
				shown = -1;
				fixAt = 0;
				offRoute = false;
				saidStep = null;
				YoldaRoute.Step s = YoldaRoute.next(p, 0);
				say(app, "Yeni yol. " + ((s != null) ? YoldaRoute.say(s, round(s.at())) : ""));
				if (s != null) level(s, s.at());
				publish(app);
				changed();
			});
		});
	}

	// ---- sesli tarif ----

	/** Dönüşe kala söylenecek yerler (m): hızlıyken daha erken. */
	static int[] levels(double sp) {
		return (sp > 25) ? new int[]{2000, 800, 120} : (sp > 14) ? new int[]{900, 300, 60} : new int[]{500, 200, 35};
	}

	/** Söylenecek kademe: 0 daha uzak, 1 uzak, 2 yakın, 3 şimdi. */
	static int level(int meters, double sp) {
		int[] l = levels(sp);
		return (meters <= l[2]) ? 3 : (meters <= l[1]) ? 2 : (meters <= l[0]) ? 1 : 0;
	}

	private static void level(YoldaRoute.Step s, int meters) {
		saidStep = s;
		saidLevel = level(meters, speed);
	}

	private static void announce(Context ctx, YoldaRoute.Plan p) {
		YoldaRoute.Step s = YoldaRoute.next(p, at);
		if (s == null) return;
		int m = s.at() - at, lv = level(m, speed);
		if (s != saidStep) {
			saidStep = s;
			saidLevel = 0;
		}
		if (lv <= saidLevel) return;
		saidLevel = lv;
		if (s.arrive() && (lv == 3)) return; // varınca söylenir
		say(ctx, YoldaRoute.say(s, (lv == 3) ? 0 : round(m)));
	}

	/** Söylenecek mesafe: 50 m'nin katı, 1 km üstü olduğu gibi. */
	static int round(int m) {
		return (m >= 1000) ? m : Math.max(50, Math.round(m / 50f) * 50);
	}

	private static String spoken(int m) {
		return (m < 1000) ? (round(m) + " metre") : (String.format(new java.util.Locale("tr"), (m < 10_000) ? "%.1f" : "%.0f", m / 1000f)
				.replace(",0", "").replace(",", " virgül ") + " kilometre");
	}

	private static void say(Context ctx, String s) {
		if (!follow && !muted(ctx)) YoldaSpeak.sayAlways(ctx, s.trim());
	}

	private static void publish(Context ctx) {
		YoldaRoute.Plan p = plan;
		YoldaRoute.Step s = next();
		if (p == null) return;
		int m = (s == null) ? left() : (s.at() - at);
		String what = offRoute ? "Yol yeniden hesaplanıyor" : (s == null) ? label
				: s.arrive() ? ("Hedef: " + label) : (YoldaRoute.verb(s) + (s.road().isEmpty() ? "" : (" · " + s.road())));
		YoldaMapsNav.own(YoldaRoute.dist(m), m, what, YoldaRoute.time(seconds()) + " · " + YoldaRoute.dist(left()) + " · varış "
				+ YoldaRoute.arrive(seconds()), (s == null) ? null : YoldaTurn.bitmap(ctx, s));
	}

	// ---- konum ----

	/** Konum dinlensin (navigasyon ekranı açıkken ve tarif sürerken; sayılır). */
	@SuppressLint("MissingPermission")
	public static void watch(Context ctx, boolean on) {
		watchers = Math.max(0, watchers + (on ? 1 : -1));
		try {
			if (on && (lm == null) && YoldaRadar.hasPermission(ctx)) {
				LocationManager l = (LocationManager) ctx.getApplicationContext().getSystemService(Context.LOCATION_SERVICE);
				if (l == null) return;
				l.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000, 0, GPS, Looper.getMainLooper());
				lm = l;
				Location last = null;
				for (String pr : l.getProviders(true)) {
					Location x = l.getLastKnownLocation(pr);
					if ((x != null) && ((last == null) || (x.getTime() > last.getTime()))) last = x;
				}
				if ((last != null) && Double.isNaN(lat)) seen(last.getLatitude(), last.getLongitude(), -1);
			} else if ((watchers == 0) && (lm != null)) {
				lm.removeUpdates(GPS);
				lm = null;
			}
		} catch (Throwable ex) {
			YoldaLog.add("Yol tarifi: konum dinlenemedi, " + ex.getClass().getSimpleName());
		}
	}

	/** Son bilinen yer (radar kapalı olsa da). */
	private static double lat = Double.NaN, lon = Double.NaN, head = -1;

	/** {enlem, boylam, yön}; bilinmiyorsa null. */
	@Nullable
	public static double[] me() {
		if (!Double.isNaN(lat)) return new double[]{lat, lon, head};
		return Double.isNaN(YoldaRadar.lat) ? null : new double[]{YoldaRadar.lat, YoldaRadar.lon, YoldaRadar.heading};
	}

	private static void seen(double la, double lo, double hd) {
		lat = la;
		lon = lo;
		if (hd >= 0) head = hd;
	}

	private static final LocationListener GPS = new LocationListener() {
		@Override
		public void onLocationChanged(Location l) {
			if (YoldaRadar.ignoreGps) return;
			feed(App.get(), l.getLatitude(), l.getLongitude(), l.hasSpeed() ? l.getSpeed() : 0, l.hasBearing() ? l.getBearing() : -1);
		}

		@Override
		public void onStatusChanged(String p, int s, Bundle b) {
		}

		@Override
		public void onProviderEnabled(String p) {
		}

		@Override
		public void onProviderDisabled(String p) {
		}
	};

	/** Konum geldi (testler doğrudan verir; ana iş parçacığında). */
	@VisibleForTesting
	public static void feed(Context ctx, double la, double lo, double sp, double hd) {
		seen(la, lo, hd);
		roamLat = la;
		roamLon = lo;
		roamSpeed = (sp < .7) ? 0 : sp;
		if ((hd >= 0) && ((sp >= 1.4) || (roamHead < 0))) roamHead = hd; // dururken pusula gezinir
		roamAt = SystemClock.uptimeMillis();
		if (active()) fix(ctx, la, lo, sp, hd);
		else changed();
	}

	@VisibleForTesting
	public static void forget() {
		stop();
		lat = lon = Double.NaN;
		head = roamHead = -1;
		roamAt = 0;
		roam = null;
	}
}
