package me.aap.fermata.ui.fragment;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Bundle;
import android.os.Looper;
import android.os.SystemClock;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import me.aap.fermata.ui.fragment.YoldaRadarCore.Ahead;
import me.aap.fermata.ui.fragment.YoldaRadarCore.Cam;
import me.aap.fermata.ui.fragment.YoldaRadarCore.Road;
import me.aap.utils.app.App;
import me.aap.utils.log.Log;

/**
 * Radar ve hız sınırı: Yolda açıkken GPS izlenir; gidiş yönündeki radara yaklaşınca bip + sesli uyarı
 * (1000 / 500 / 150 m), bulunduğun yolun hız sınırı ve anlık hız sol kenarda gösterilir; sınır aşılınca uyarır.
 * Radarlar: OpenStreetMap (uygulamayla gelir, haftada bir güncellenir) + kullanıcının eklediği yerler.
 * Hız sınırı: OpenStreetMap yol etiketi; etiket yoksa yol türünden kesin olan genel sınır (otoyol 120…).
 */
public final class YoldaRadar {
	public static final String PREFS = "yolda_radar";
	private static final String ASSET = "yolda_radars.csv";
	private static final String FILE = "yolda_radars.csv";
	private static final long UPDATE_EVERY = 7L * 24 * 3600_000L;
	private static final String[] OVERPASS = {"https://overpass-api.de/api/interpreter",
			"https://overpass.kumi.systems/api/interpreter", "https://maps.mail.ru/osm/tools/overpass/api/interpreter",
			"https://overpass.private.coffee/api/interpreter"};
	private static final ExecutorService EXEC = Executors.newSingleThreadExecutor();
	private static final ExecutorService NET = Executors.newSingleThreadExecutor();

	private static final List<Runnable> listeners = new CopyOnWriteArrayList<>();
	private static volatile List<Cam> cams = new ArrayList<>();
	private static volatile boolean loaded;
	private static final Map<Long, Road> roads = new LinkedHashMap<>();
	private static final YoldaRadarCore.Alerter alerter = new YoldaRadarCore.Alerter();

	private static Context app;
	@androidx.annotation.Nullable
	private static java.lang.ref.WeakReference<Context> ui;
	/**
	 * Açık bütün Yolda ekranları (araç ve telefon). Önceden yalnız en son açılan tutuluyordu: Android Auto açıkken
	 * telefonda Yolda açılınca radar uyarı kartı araç yerine telefona gidiyordu.
	 */
	private static final java.util.List<java.lang.ref.WeakReference<Context>> uis = new java.util.ArrayList<>();

	private static java.util.List<Context> liveUis() {
		java.util.List<Context> l = new java.util.ArrayList<>();
		synchronized (uis) {
			uis.removeIf(r -> r.get() == null);
			for (java.lang.ref.WeakReference<Context> r : uis) l.add(r.get());
		}
		return l;
	}
	private static int users;
	private static boolean service;
	/** Son hareket (10 km/s üstü) anı: hizmet uzun süre hareketsizse kapanır. */
	public static volatile long lastMoveAt;
	public static final YoldaDriveCore.Trip trip = new YoldaDriveCore.Trip();
	private static LocationManager lm;
	private static boolean listening;

	// ---- anlık durum (ana iş parçacığı) ----
	public static volatile double lat = Double.NaN, lon = Double.NaN;
	/** Son yerin öğrenildiği an (elapsedRealtime). */
	static volatile long placeAt;
	public static volatile int speed = -1;
	public static volatile double heading = -1;
	public static volatile long fixAt;
	public static volatile Road road;
	public static volatile int limit;
	private static int ttLogged;
	/** Bulunulan yolun eşleştiği an (duvar saati): TomTom yanıtı bu yol için mi. */
	private static long roadSince;
	/** Harita / TomTom çelişkisi günlüğe bir kez (değişince). */
	private static String conflictLogged;
	public static volatile boolean limitEstimated;
	public static volatile Ahead ahead;

	/** Öndeki radara kalan yol (m); yoksa -1. */
	public static int aheadMeters() {
		Ahead a = ahead;
		return (a == null) ? -1 : a.meters();
	}

	/** Bilinen (tahmin olmayan) hız sınırı aşıldı mı. */
	public static boolean over() {
		return (limit > 0) && !limitEstimated && (speed > limit + 3) && hasFix();
	}
	/** Testler için: son verilen uyarı cümlesi. */
	public static volatile String lastAlert;
	private static double fetchLat = Double.NaN, fetchLon = Double.NaN;
	private static long fetchAt, failAt;
	private static boolean fetching;
	private static int mirror;
	private static long overSince, overWarnAt;
	private static int overWarnLimit;

	/** Testler için: hız aşımı bip aralığını sıfırla (önceki adımın bipi 20 sn içinde yenisini engelliyordu). */
	static void resetOverWarn() {
		overSince = overWarnAt = 0;
		overWarnLimit = 0;
	}

	// ---- sürüş yardımcıları ----
	public static final YoldaDriveCore.AvgSpeed avg = new YoldaDriveCore.AvgSpeed();
	public static final YoldaDriveCore.Fatigue fatigue = new YoldaDriveCore.Fatigue();
	public static volatile YoldaDriveCore.Place zone;
	public static volatile List<YoldaDriveCore.Stop> stops = new ArrayList<>();
	private static final Map<Long, YoldaDriveCore.Place> places = new LinkedHashMap<>();
	private static volatile int placesRev; // liste değiştikçe artar
	private static long lastZoneId = Long.MIN_VALUE, lastZoneAt, avgWarnAt;
	private static double placesLat = Double.NaN, placesLon = Double.NaN;
	private static long placesAt, placesFailAt;
	private static boolean placesFetching;
	/** Yol tehlikeleri (hemzemin geçit, kasis, tünel, gişe, köprü) ve yaya geçitleri (okul yanı süzülür). */
	private static final List<YoldaHazards.Hazard> hazards = new ArrayList<>(), crossings = new ArrayList<>();
	private static final YoldaHazards.Memory hzMem = new YoldaHazards.Memory();

	private YoldaRadar() {
	}

	private static SharedPreferences prefs(Context ctx) {
		return ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
	}

	// ---- ayarlar ----

	public static boolean isEnabled(Context ctx) {
		return prefs(ctx).getBoolean("enabled", true);
	}

	public static void setEnabled(Context ctx, boolean on) {
		prefs(ctx).edit().putBoolean("enabled", on).apply();
		YoldaLog.add("Radar uyarıları: " + (on ? "açık" : "kapalı"));
		if (on) {
			startListening(ctx);
			if (feature(ctx, "bg") && hasUi()) YoldaDriveService.start(ctx);
		} else {
			YoldaDriveService.stop(ctx);
			if (!me.aap.fermata.ui.view.YoldaSafe.isOn(ctx)) stopListening();
			ahead = null;
			alerter.reset();
		}
		changed();
	}

	public static boolean voice(Context ctx) {
		return prefs(ctx).getBoolean("voice", true);
	}

	public static void setVoice(Context ctx, boolean on) {
		prefs(ctx).edit().putBoolean("voice", on).apply();
		changed();
	}

	public static boolean overspeedWarn(Context ctx) {
		return prefs(ctx).getBoolean("overspeed", true);
	}

	public static void setOverspeedWarn(Context ctx, boolean on) {
		prefs(ctx).edit().putBoolean("overspeed", on).apply();
		changed();
	}

	/** Ayrı açılıp kapatılan özellikler: cams (radar uyarısı), avg, zones, stops, fatigue. */
	public static boolean feature(Context ctx, String key) {
		return prefs(ctx).getBoolean("f_" + key, true);
	}

	public static void setFeature(Context ctx, String key, boolean on) {
		if ("park".equals(key)) hasParkCache = null;
		prefs(ctx).edit().putBoolean("f_" + key, on).apply();
		YoldaLog.add("Sürüş yardımcısı " + key + ": " + (on ? "açık" : "kapalı"));
		if (!on && "avg".equals(key)) avg.cancel();
		if (!on && "zones".equals(key)) zone = null;
		if (!on && "cams".equals(key)) ahead = null;
		if ("bg".equals(key)) {
			if (on && isEnabled(ctx) && hasUi()) YoldaDriveService.start(ctx);
			else if (!on) YoldaDriveService.stop(ctx);
		}
		if (!on && "trips".equals(key)) trip.end();
		changed();
	}

	public static boolean hasPermission(Context ctx) {
		return ctx.checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
	}

	// ---- yaşam döngüsü: Yolda'nın her ekranı (telefon, araç) bağlanır ----

	/** Yolda ekranı (telefon ya da araç) açıldı. */
	public static void attach(Context ctx) {
		app = ctx.getApplicationContext();
		if (hiddenAt == 0) hiddenAt = SystemClock.elapsedRealtime(); // öne gelince silinir
		ui = new java.lang.ref.WeakReference<>(ctx);
		synchronized (uis) {
			uis.removeIf(r -> (r.get() == null) || (r.get() == ctx));
			uis.add(new java.lang.ref.WeakReference<>(ctx));
		}
		users++;
		YoldaDriveService.closed = false;
		load(app);
		initCar(app);
		if (!isEnabled(app)) {
			if (me.aap.fermata.ui.view.YoldaSafe.isOn(app)) startListening(app); // sürüş güvenliğine hız gerekir
		} else {
			startListening(app);
			if (feature(app, "bg")) YoldaDriveService.start(app); // ekran açıkken başlatılabilir (Android kuralı)
		}
	}

	public static void detach() {
		detach(null);
	}

	/** Ekran kapandı: listeden çıkar; en son ekran yoksa kalanlardan biri. */
	public static void detach(@androidx.annotation.Nullable Context ctx) {
		if (ctx != null) synchronized (uis) {
			uis.removeIf(r -> (r.get() == null) || (r.get() == ctx));
			if ((ui != null) && (ui.get() == ctx)) ui = uis.isEmpty() ? null : uis.get(uis.size() - 1);
		}
		if (--users <= 0) {
			users = 0;
			ui = null;
			if (!service) stopListening();
		}
	}

	/** Arka plan hizmeti başladı: ekran kapansa da dinlemeye devam. */
	public static void attachService(Context ctx) {
		app = ctx.getApplicationContext();
		service = true;
		lastMoveAt = SystemClock.elapsedRealtime();
		load(app);
		initCar(app);
		startListening(app);
	}

	public static void detachService() {
		service = false;
		Context c = app;
		if (c != null) endTrip(c);
		if ((users <= 0) || (!YoldaWake.shown() && !YoldaCar.isConnected())) stopListening();
	}

	/** Yolda ekranı açık mı (telefon ya da araç). */
	public static boolean hasUi() {
		return users > 0;
	}

	private static boolean carInit;

	private static void initCar(Context ctx) {
		if (carInit) return;
		carInit = true;
		YoldaPark.init(ctx);
		YoldaCar.init(ctx);
		YoldaCar.addListener(YoldaRadar::carChanged);
	}

	/** Araç bağlandı / ayrıldı: ayrılınca yolculuk biter, ekran yoksa hizmet kapanır (park yeri: {@link YoldaPark}). */
	public static void carChanged(boolean connected) {
		Context c = app;
		if (c == null) return;
		App.get().getHandler().post(YoldaRadar::review); // araçta her saniye, inince seyrek
		YoldaPower.note(connected ? "araca bağlandı" : "araçtan ayrıldı", true);
		if (!connected) App.get().getHandler().postDelayed(YoldaWake::carGone, 20_000);
		YoldaCarOff.carChanged(c, connected); // isteğe bağlı: araçtan inince durdur
		if (connected) {
			YoldaWelcome.onCarConnected(c); // isteğe bağlı sesli karşılama
			if (isEnabled(c) && feature(c, "bg") && hasUi()) YoldaDriveService.start(c);
			// Android Auto bağlanınca yolculuk hemen başlar (bağlantı kesilince biter)
			if (isEnabled(c) && feature(c, "trips") && trip.start(System.currentTimeMillis(), Double.NaN, Double.NaN, false)) // konumsuz: ilk taze konum başlangıç (eski konum mesafeyi şişirmesin)
			{
				YoldaLog.add("Yolculuk başladı (Android Auto)");
				YoldaWeather.warnForTrip(c); // sis, buzlanma, fırtına riski varsa sesli
			}
			return;
		}
		me.aap.fermata.ui.activity.MainActivityDelegate.carLeft();
		endTrip(c);
		if (!hasUi()) YoldaDriveService.stop(c);
	}

	/** İzin sonradan verildiyse dinlemeyi başlat. */
	public static void permissionChanged(Context ctx) {
		if (isEnabled(ctx)) {
			startListening(ctx);
			if (feature(ctx, "bg") && hasUi()) YoldaDriveService.start(ctx);
		} else if (me.aap.fermata.ui.view.YoldaSafe.isOn(ctx)) startListening(ctx);
		changed();
	}

	private static void startListening(Context ctx) {
		if (listening || ((users <= 0) && !service) || !hasPermission(ctx)) return;
		try {
			lm = (LocationManager) ctx.getApplicationContext().getSystemService(Context.LOCATION_SERVICE);
			if (lm == null) return;
			if (shownAt == 0) shownAt = SystemClock.elapsedRealtime();
			listening = true;
			listen(wantRate());
			Location last = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER);
			if ((last != null) && (System.currentTimeMillis() - last.getTime() < 60_000)) onLocation(last);
			else if (!ignoreGps) { // telefon bu arada yer değiştirdiyse kartlar eski yerde kalmasın
				double[] me = YoldaGuide.here(ctx);
				if (me != null) {
					lat = me[0];
					lon = me[1];
				}
			}
			YoldaLog.add("Radar: konum dinleniyor");
			later(REVIEW);
		} catch (Throwable ex) {
			listening = false;
			Log.e(ex, "Radar: konum dinlenemedi");
		}
	}

	private static void stopListening() {
		if (!listening) return;
		listening = false;
		try {
			if (lm != null) lm.removeUpdates(LISTENER);
			feel(false);
		} catch (Throwable ignore) {
		}
		current = Rate.OFF;
		YoldaPower.gps(current);
		fixAt = 0;
		speed = -1;
		changed();
	}

	public static boolean isListening() {
		return listening;
	}

	/**
	 * Konumun ne sıklıkla istendiği. Pil (kullanıcı 30 Ara: "şarj çok tüketiyor"): GPS yalnız yolda sürekli açık. Duran
	 * telefonda GPS hiç çalışmaz; hareket, baz istasyonu / Wi-Fi konumundan ve telefonun hareket algılayıcısından anlaşılır.
	 */
	enum Rate {
		OFF, REST, SLOW, FAST
	}

	private static Rate current = Rate.OFF;
	/** Son hareket (10 km/s üstü), telefonun yerinden oynadığından kuşkulanılan an, ekranın öne geldiği an. */
	private static long movingAt, probeAt, shownAt;
	private static final long REVIEW = 60_000L, PROBE = 60_000L, PROBE_GAP = 3 * 60_000L;
	/** Dinlenirken son bilinen yer: buradan uzaklaşılınca GPS açılır. */
	@androidx.annotation.Nullable
	private static Location rested;

	/**
	 * @param busy      yolculuk kaydı ya da yol tarifi sürüyor
	 * @param sinceMove 10 km/s üstü son hareketten, {@code sinceProbe} kuşkudan, {@code sinceShown} ekranın açılmasından bu
	 *                  yana geçen ms; hiç olmadıysa -1
	 */
	static Rate rate(boolean car, boolean visible, boolean busy, long sinceMove, long sinceProbe, long sinceShown) {
		if (car || within(sinceMove, 3 * 60_000L) || within(sinceProbe, PROBE)) return Rate.FAST;
		if ((visible && within(sinceShown, 2 * 60_000L)) || (busy && within(sinceMove, 15 * 60_000L))) return Rate.SLOW;
		return Rate.REST;
	}

	private static boolean within(long since, long ms) {
		return (since >= 0) && (since < ms);
	}

	private static long since(long at) {
		return (at == 0) ? -1 : (SystemClock.elapsedRealtime() - at);
	}

	/** Test: ekran ve hareket {@code ms} önce olmuş sayılır. */
	@androidx.annotation.VisibleForTesting
	static void agoForTest(long ms) {
		long t = SystemClock.elapsedRealtime() - ms;
		movingAt = probeAt = 0;
		shownAt = lastMoveAt = t;
		if (hiddenAt != 0) hiddenAt = t;
		review();
	}

	@androidx.annotation.VisibleForTesting
	static Rate rateForTest() {
		return current;
	}

	private static Rate wantRate() {
		return rate(YoldaCar.isConnected(), YoldaWake.shown(), trip.isActive() || (YoldaGuide.active() && !YoldaGuide.there()), since(movingAt),
				since(probeAt), since(shownAt));
	}

	/** Son üç dakikada araç hızında gidildi mi ya da gidildiğinden kuşkulanılıyor mu. */
	static boolean moving() {
		return within(since(movingAt), 3 * 60_000L) || within(since(probeAt), PROBE);
	}

	@SuppressLint("MissingPermission")
	private static void listen(Rate r) {
		lm.removeUpdates(LISTENER);
		current = r;
		YoldaPower.gps(r);
		List<String> has = lm.getProviders(true);
		if ((r == Rate.REST) && has.contains(LocationManager.NETWORK_PROVIDER)) {
			rested = Double.isNaN(lat) ? null : at(lat, lon);
			boolean seen = YoldaWake.shown();
			lm.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, seen ? 30_000 : 60_000, 100, LISTENER, Looper.getMainLooper());
			if (has.contains(LocationManager.PASSIVE_PROVIDER)) // başka uygulamanın (Haritalar) aldığı konum bedava
				lm.requestLocationUpdates(LocationManager.PASSIVE_PROVIDER, 15_000, 100, LISTENER, Looper.getMainLooper());
			feel(true);
			return;
		}
		feel(false);
		long ms = (r == Rate.FAST) ? 1000 : (r == Rate.SLOW) ? 20_000 : 60_000;
		if ((r == Rate.SLOW) && has.contains(LocationManager.NETWORK_PROVIDER)) { // kapalı yerde GPS konum bulamaz
			rested = Double.isNaN(lat) ? null : at(lat, lon);
			lm.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 20_000, 50, LISTENER, Looper.getMainLooper());
		}
		lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, ms, (r == Rate.FAST) ? 0 : 50, LISTENER, Looper.getMainLooper());
	}

	private static Location at(double la, double lo) {
		Location l = new Location("yolda");
		l.setLatitude(la);
		l.setLongitude(lo);
		return l;
	}

	private static void adjustRate() {
		Rate want = wantRate();
		if (!listening || (lm == null) || (want == current)) return;
		try {
			Rate was = current;
			listen(want);
			later(REVIEW);
			YoldaLog.add((want == Rate.FAST) ? "Konum: saniyede bir (yolda)" : (want == Rate.SLOW) ? "Konum: 20 saniyede bir"
					: "Konum: GPS kapalı, hareket bekleniyor (pil tasarrufu)");
			if ((want == Rate.FAST) || (was == Rate.FAST)) YoldaGuide.rest();
		} catch (Throwable ex) {
			Log.e(ex, "Konum aralığı değiştirilemedi");
		}
	}

	/** Dinlenirken gelen kaba konum: yerinden epey oynadıysa GPS açılır. */
	static boolean left(double meters, float accuracy) {
		return meters > 200 + 2 * accuracy;
	}

	/** Kapalı yerde gelen kaba konum bilinen yere ne yapar: yerine geçer, onu doğrular ya da bir şey söylemez. */
	enum Place {
		TAKE, SAME, UNSURE
	}

	/**
	 * Karar hep bilinen yere olan uzaklıkla verilir. Önce dinlenme yerine bakılıyordu: iş yerinde ilk konum kaba gelince eski yer
	 * kalıyor, sonraki iyi konum "hâlâ aynı yerde" sayılıp eski yeri taze gösteriyordu (kullanıcı, 31 Ara: işteyken 5,7 km uzakta).
	 *
	 * @param off   gelen konumun bilinen yere uzaklığı (m); yer bilinmiyorsa eksi
	 * @param known bilinen yerin yanılma payı
	 */
	static Place place(double off, float accuracy, float known) {
		if ((off < 0) || left(off, accuracy) || (accuracy * 2 < known)) return Place.TAKE; // bilinen yer kabaysa iyisi hep alınır
		return (accuracy <= 100) ? Place.SAME : Place.UNSURE;
	}

	/** Bilinen yerin yanılma payı (m); 0: bilinmiyor ya da GPS. */
	static volatile float placeAcc;

	/** Telefon yerinden oynadı gibi: GPS bir dakika açılır; araç hızı görülürse açık kalır, görülmezse yeniden kapanır. */
	private static void probe(String why) {
		if (!listening || (current != Rate.REST) || within(since(probeAt), PROBE_GAP)) return;
		probeAt = SystemClock.elapsedRealtime();
		YoldaLog.add("Konum: " + why + ", GPS bir dakika açılıyor");
		review();
		later(PROBE + 1000);
	}

	@androidx.annotation.Nullable
	private static android.hardware.TriggerEventListener feeler;

	/** Android'in kendi hareket algılayıcısı (yürüme, araç): neredeyse pil harcamaz, bir kez haber verir. */
	private static void feel(boolean on) {
		try {
			Context c = app;
			android.hardware.SensorManager sm = (c == null) ? null : (android.hardware.SensorManager) c.getSystemService(Context.SENSOR_SERVICE);
			android.hardware.Sensor s = (sm == null) ? null : sm.getDefaultSensor(android.hardware.Sensor.TYPE_SIGNIFICANT_MOTION);
			if (s == null) return;
			if (feeler != null) sm.cancelTriggerSensor(feeler, s);
			feeler = null;
			if (!on) return;
			feeler = new android.hardware.TriggerEventListener() {
				@Override
				public void onTrigger(android.hardware.TriggerEvent e) {
					App.get().getHandler().post(() -> {
						if (feeler != this) return;
						feeler = null;
						probe("telefon hareket ediyor");
						if (current == Rate.REST) App.get().getHandler().postDelayed(() -> { // az önce bakıldı: sonra yine dinle
							if ((current == Rate.REST) && (feeler == null)) feel(true);
						}, PROBE_GAP);
					});
				}
			};
			sm.requestTriggerSensor(feeler, s);
		} catch (Throwable ex) {
			Log.d(ex, "Hareket algılayıcısı yok");
		}
	}

	private static final Runnable REVIEWER = YoldaRadar::review;

	private static void later(long ms) {
		App.get().getHandler().removeCallbacks(REVIEWER);
		App.get().getHandler().postDelayed(REVIEWER, ms);
	}

	/**
	 * Konum hâlâ gerekli mi, ne sıklıkla. Yalnız konum geldikçe bakılınca kapalı yerde (konum gelmezken) GPS saniyede bir
	 * aramayı saatlerce sürdürüyordu; artık dakikada bir kendiliğinden de bakılır.
	 */
	static void review() {
		if (listening && !service && !YoldaWake.shown() && !YoldaCar.isConnected() && (since(hiddenAt) > REVIEW - 2000)) stopListening();
		adjustRate();
		YoldaGuide.rest();
		if ((listening && (current != Rate.REST)) || YoldaGuide.holding()) later(REVIEW);
	}

	private static long hiddenAt;

	/** Yolda bir ekranda öne geldi ya da arkaya gitti: görünmezken konum bırakılır, dönünce kaldığı yerden sürer. */
	public static void screenChanged() {
		Context c = app;
		if (c == null) return;
		if (YoldaWake.shown()) {
			hiddenAt = 0;
			shownAt = SystemClock.elapsedRealtime();
			App.get().getHandler().postDelayed(() -> YoldaPark.settle(c), 1500); // yarım kalan park kaydı
			if (isEnabled(c) || me.aap.fermata.ui.view.YoldaSafe.isOn(c)) startListening(c);
			if (isEnabled(c) && feature(c, "bg") && hasUi() && !YoldaDriveService.closed) YoldaDriveService.start(c);
			YoldaPower.note("ekran açıldı", false);
			review();
		} else {
			hiddenAt = SystemClock.elapsedRealtime();
			YoldaPower.note("ekran kapandı", false);
			later(REVIEW);
		}
	}

	private static final LocationListener LISTENER = new LocationListener() {
		@Override
		public void onLocationChanged(Location l) {
			if (ignoreGps) return;
			if (l.hasSpeed() && (l.getSpeed() * 3.6f >= 10)) movingAt = SystemClock.elapsedRealtime();
			if ((current != Rate.FAST) && !LocationManager.GPS_PROVIDER.equals(l.getProvider())) {
				float acc = l.hasAccuracy() ? l.getAccuracy() : 500;
				boolean away = (rested != null) && left(rested.distanceTo(l), acc);
				if ((rested == null) || away) rested = l;
				float off = Double.isNaN(lat) ? -1 : at(lat, lon).distanceTo(l);
				Place now = place(off, acc, placeAcc);
				if (now == Place.TAKE) { // hava, yakındakiler, "buradasın" eski yerde kalmasın
					if (off > 1000) YoldaLog.add("Konum: eski yer bırakıldı, " + Math.round(off / 100) / 10f + " km uzakta kalmıştı (yanılma " + Math.round(acc) + " m)");
					lat = l.getLatitude();
					lon = l.getLongitude();
					placeAcc = acc;
				}
				if (now != Place.UNSURE) placeAt = SystemClock.elapsedRealtime();
				if (now == Place.TAKE) changed();
				if (away) probe("yer değişti");
				adjustRate();
				return;
			}
			onLocation(l);
			adjustRate();
		}

		@Override
		public void onStatusChanged(String p, int s, Bundle b) {
		}

		@Override
		public void onProviderEnabled(String p) {
		}

		@Override
		public void onProviderDisabled(String p) {
			if (LocationManager.GPS_PROVIDER.equals(p)) {
				fixAt = 0;
				changed();
			}
		}
	};

	/** Testler için: gerçek GPS yok sayılır (benzetilen konum bozulmasın). */
	public static volatile boolean ignoreGps;

	private static void onLocation(Location l) {
		if (ignoreGps) return;
		int sp = l.hasSpeed() ? Math.round(l.getSpeed() * 3.6f) : -1;
		double hd = (l.hasBearing() && (sp >= 8)) ? l.getBearing() : ((sp >= 0) && (sp < 5) ? -1 : heading);
		feed(l.getLatitude(), l.getLongitude(), sp, hd);
		placeAcc = l.hasAccuracy() ? l.getAccuracy() : 0;
	}

	private static final YoldaRadarCore.RoadLock roadLock = new YoldaRadarCore.RoadLock();

	/** Yeni konum (testler doğrudan verir). speedKmh &lt; 0: bilinmiyor; heading &lt; 0: yön yok (duruyor). */
	public static void feed(double la, double lo, int speedKmh, double hd) {
		lat = la;
		lon = lo;
		placeAt = SystemClock.elapsedRealtime();
		speed = speedKmh;
		heading = hd;
		fixAt = SystemClock.elapsedRealtime();
		Context ctx = app;
		if (ctx == null) return;
		me.aap.fermata.ui.view.YoldaSafe.onSpeed(ctx);
		YoldaPark.seen(ctx, la, lo, speedKmh);
		if (!isEnabled(ctx)) {
			changed();
			return;
		}

		// hız sınırı: bulunduğun yol
		Road r;
		synchronized (roads) {
			// yavaşken (park, trafik) yön güvenilmez: yalnız uzaklıkla eşleşir
			double h = ((speedKmh >= 0) && (speedKmh < 8)) ? -1 : hd;
			r = roadLock.update(SystemClock.elapsedRealtime(), la, lo, h, new ArrayList<>(roads.values()));
		}
		if ((r != null) && ((road == null) || (road.id() != r.id()))) { // yol değişti: sınırın dayanağı tanı günlüğüne
			YoldaLog.add(YoldaRadarCore.limitLog(r.highway(), r.limit(), r.estimated(), inSettlement));
			roadSince = System.currentTimeMillis();
		}
		road = r;
		int osm = (r != null) ? r.limit() : 0;
		boolean osmEst = (r == null) || r.estimated();
		boolean written = (osm > 0) && !osmEst;
		// OSM'de sınır yazılı değilse (yok ya da tahmin) ya da haritayla çelişiyorsa: kullanıcının TomTom anahtarı
		// varsa TomTom'un sınırı (bkz. YoldaTomTom.resolve)
		int tt = YoldaTomTom.onPosition(ctx, la, lo, hd, !written || YoldaTomTom.recheck);
		int ttRoad = written ? YoldaTomTom.answerFor(roadSince, la, lo) : -1;
		int[] res = YoldaTomTom.resolve(osm, osmEst, tt, ttRoad);
		limit = res[0];
		limitEstimated = (res[1] == 1);
		YoldaTomTom.recheck = (res[2] == 1);
		if (written && (tt > 0) && (tt != osm)) {
			String c = osm + "/" + tt + "/" + ttRoad;
			if (!c.equals(conflictLogged)) {
				conflictLogged = c;
				YoldaLog.add("Hız sınırı çelişkisi: haritada " + osm + ", TomTom " + ((ttRoad > 0) ? ttRoad : tt)
						+ ((ttRoad > 0) ? " (bu yol için) → TomTom" : " (önceki yol) → emin olunana dek uyarı yok, TomTom'a soruluyor"));
			}
		}
		if ((tt > 0) && (limit == tt) && !limitEstimated) {
			if (tt != ttLogged) YoldaLog.add("Hız sınırı " + tt + " · TomTom"); // yalnız değişince (her konumda yazıyordu)
			ttLogged = tt;
		}
		if (tt <= 0) ttLogged = 0;
		if ((r == null) || needFetch(la, lo)) fetchRoads(la, lo);

		// radar
		Ahead a = feature(ctx, "cams") ? YoldaRadarCore.ahead(la, lo, hd, effectiveCams(), 1500) : null;
		ahead = a;
		if ((limit == 0) && (a != null) && (a.meters() < 300) && (a.cam().limit() > 0)) {
			limit = a.cam().limit(); // yol etiketi yoksa radarın sınırı
			limitEstimated = false;
		}
		int stage = alerter.update(a, Math.max(0, speedKmh));
		if (stage > 0) alert(ctx, YoldaRadarCore.alertText(a, stage, limit), stage <= 150, 'r');
		helpers(ctx, la, lo, speedKmh, hd);
		YoldaRouteRadars.onLocation(ctx, la, lo);
		YoldaRouteWeather.onLocation(ctx, la, lo); // rota boyunca hava: 30 dk'da bir yenile
		YoldaWeatherWatch.onLocation(ctx, la, lo); // araçta hava takibi
		if (speedKmh >= 10) lastMoveAt = SystemClock.elapsedRealtime();
		if (feature(ctx, "trips")) {
			Long passed = null;
			for (Ahead n : YoldaRadarCore.nearby(la, lo, effectiveCams(), 40, 1)) passed = n.cam().id();
			// hızla kendiliğinden başlama yalnız Android Auto bağlıyken; telefonda düğmeyle (Yolculuğu başlat)
			boolean wasActive = trip.isActive();
			YoldaDriveCore.TripRec rec = trip.update(SystemClock.elapsedRealtime(), System.currentTimeMillis(), la, lo, speedKmh, passed,
					YoldaCar.isConnected());
			if (trip.isActive() || wasActive) // sürüş puanı: ani fren, sert kalkış, sınır üstü
				trip.scorer.feed(SystemClock.elapsedRealtime(), speedKmh, limit, (limit > 0) && !limitEstimated);
			if (rec != null) saveTrip(ctx, rec);
		}

		// hız aşımı: 3 sn sürerse çift bip, sürerse 20 sn'de bir (sınır değişince hemen)
		long now = SystemClock.elapsedRealtime();
		if (overspeedWarn(ctx) && YoldaRadarCore.overSpeed(speedKmh, limit) && !limitEstimated) {
			if (overSince == 0) overSince = now;
			if ((now - overSince >= 3000) && ((now - overWarnAt > 20_000) || (overWarnLimit != limit))) {
				overWarnAt = now;
				overWarnLimit = limit;
				overBeep(ctx); // hız sınırı: yalnız bip (sol kenarda levha yanıp söner)
			}
		} else {
			overSince = 0;
		}
		changed();
	}

	/** Ortalama hız koridoru, okul / hastane bölgesi, yorgunluk, öndeki mola yerleri. */
	private static void helpers(Context ctx, double la, double lo, int sp, double hd) {
		long now = SystemClock.elapsedRealtime();
		// ortalama hız
		if (feature(ctx, "avg")) {
			Cam passed = null;
			for (Ahead n : YoldaRadarCore.nearby(la, lo, effectiveCams(), 40, 3)) {
				if (n.cam().kind() == 'a') {
					passed = n.cam();
					break;
				}
			}
			boolean was = avg.isActive();
			boolean ended = avg.update(la, lo, now, passed);
			int lim = (avg.limit() > 0) ? avg.limit() : limit;
			if (!was && avg.isActive()) {
				int len = YoldaGuide.zoneLeft();
				alert(ctx, "Ortalama hız denetimi başladı" + ((lim > 0) ? (", sınır " + lim) : "") + ((len > 0) ? (". Yaklaşık " + Math.max(1, Math.round(len / 1000f)) + " kilometre sürüyor") : ""), false, 'a');
			} else if (ended) {
				int res = avg.lastResult();
				alert(ctx, "Ortalama hız denetimi bitti" + ((res > 0) ? (", ortalaman " + res) : "")
						+ (((res > 0) && (lim > 0) && YoldaRadarCore.overSpeed(res, lim)) ? ", sınırın üstünde" : ""), false, 'a');
			} else if (avg.isActive() && (lim > 0) && YoldaRadarCore.overSpeed(avg.average(), lim) && (now - avgWarnAt > 60_000)) {
				avgWarnAt = now;
				int v = YoldaDriveCore.pace(avg.meters(), avg.average(), lim, YoldaGuide.zoneLeft());
				alert(ctx, "Ortalaman " + avg.average() + ", sınır " + lim + ((v > 0) ? (". " + v + " ile gidersen sınıra inersin") : ". Yavaşla"), false, 'a');
			}
		}
		// okul / hastane
		List<YoldaDriveCore.Place> pl;
		synchronized (places) {
			pl = new ArrayList<>(places.values());
		}
		if (feature(ctx, "zones")) {
			java.util.Calendar cal = java.util.Calendar.getInstance();
			YoldaDriveCore.Place z = YoldaDriveCore.zone(la, lo, hd, pl, YoldaDriveCore.schoolHours(
					cal.get(java.util.Calendar.DAY_OF_WEEK), cal.get(java.util.Calendar.HOUR_OF_DAY), cal.get(java.util.Calendar.MINUTE)));
			zone = z;
			if ((z != null) && ((z.id() != lastZoneId) || (now - lastZoneAt > 10 * 60_000L))) {
				lastZoneId = z.id();
				lastZoneAt = now;
				String what = (z.kind() == 's') ? "Okul bölgesi" : "Hastane bölgesi";
				if (sp > YoldaDriveCore.ZONE_SPEED + 10) alert(ctx, what + ", yavaşla", false, 'z');
				else {
					YoldaStyleToast.show(ctx, "⚠ " + what);
					mark('z');
					YoldaAlertLog.add(ctx, 'z', what, la, lo);
				}
			}
		} else {
			zone = null;
		}
		// yol tehlikeleri: hemzemin geçit, kasis, okul yanı yaya geçidi, keskin viraj, tünel, gişe, köprü
		String en = hazardKinds(ctx);
		if (!en.isEmpty()) {
			List<YoldaHazards.Hazard> hl;
			synchronized (hazards) {
				hl = new ArrayList<>(hazards);
				if (en.indexOf('p') >= 0) hl.addAll(YoldaHazards.nearSchools(crossings, pl));
			}
			Road rd = road;
			if ((rd != null) && (en.indexOf('c') >= 0) && (sp >= 60) && rd.highway().matches("^(motorway|trunk|primary|secondary|tertiary)(_link)?$"))
				hl.addAll(YoldaHazards.curves(rd.id(), rd.pts()));
			int t = YoldaWeatherWatch.knownTemp();
			boolean cold = (t != Integer.MIN_VALUE) && (t <= 3); // sıcaklık bilinmiyorsa "buzlanma" denmez (kışın 15°C'de de deniyordu)
			YoldaHazards.Hazard h = YoldaHazards.next(la, lo, hd, sp, hl, en, cold, hzMem, now);
			// cümle söylenene dek gidilen yol (~2 sn) düşülür: hızlıyken söylenen uzaklık geride kalıyordu
			if (h != null) alert(ctx, YoldaHazards.text(h.kind(), (int) Math.max(0, YoldaRadarCore.dist(la, lo, h.lat(), h.lon()) - sp / 3.6 * 2)), false, 'h');
		}
		// mola yerleri
		boolean rest = feature(ctx, "stops");
		List<YoldaDriveCore.Stop> way = rest ? YoldaRouteStops.now(pl, placesRev, 30_000, 8) : null; // yol tarifi varsa rotaya göre
		stops = !rest ? new ArrayList<>() : (way != null) ? way : YoldaDriveCore.stopsAhead(la, lo, hd, pl, 30_000, 8);
		if (feature(ctx, "zones") || feature(ctx, "stops") || !en.isEmpty()) fetchPlaces(la, lo);
		// yorgunluk
		if (feature(ctx, "fatigue") && fatigue.update(now, sp)) {
			String t = YoldaDriveCore.duration(fatigue.drivingMs()) + "dir ara vermeden sürüyorsun. Bir mola iyi gelir";
			List<YoldaDriveCore.Stop> st = stops;
			if (!st.isEmpty()) t += ". En yakın " + st.get(0).place().label().toLowerCase(new Locale("tr")) + " "
					+ RadarFragment.meters(st.get(0).meters()).replace(" km", " kilometre").replace(" m", " metre") + " ileride";
			alert(ctx, t, false, 'f');
		}
	}

	private static void fetchPlaces(double la, double lo) {
		long now = SystemClock.elapsedRealtime();
		if (placesFetching || ((placesFailAt != 0) && (now - placesFailAt < 60_000))) return;
		boolean moved = Double.isNaN(placesLat) || (YoldaRadarCore.dist(la, lo, placesLat, placesLon) > 1000);
		if (!moved && (now - placesAt < 10 * 60_000L)) return;
		if ((placesAt != 0) && (now - placesAt < 20_000)) return;
		placesFetching = true;
		placesAt = now;
		NET.submit(() -> {
			String q = String.format(Locale.ROOT, "[out:json][timeout:25];(nwr(around:1500,%1$.5f,%2$.5f)[\"amenity\"~\"^(school|hospital)$\"];"
					+ "nwr(around:20000,%1$.5f,%2$.5f)[\"amenity\"=\"fuel\"];nwr(around:30000,%1$.5f,%2$.5f)[\"highway\"~\"^(rest_area|services)$\"];"
					+ ");out center tags;", la, lo);
			try {
				JSONArray el = new JSONObject(overpass(q, 30_000)).getJSONArray("elements");
				List<YoldaDriveCore.Place> got = new ArrayList<>();
				for (int i = 0; i < el.length(); i++) {
					JSONObject o = el.getJSONObject(i);
					JSONObject t = o.optJSONObject("tags");
					if (t == null) continue;
					JSONObject c = o.optJSONObject("center");
					double pla = (c != null) ? c.getDouble("lat") : o.optDouble("lat", Double.NaN);
					double plo = (c != null) ? c.getDouble("lon") : o.optDouble("lon", Double.NaN);
					if (Double.isNaN(pla) || Double.isNaN(plo)) continue;
					String am = t.optString("amenity"), hw = t.optString("highway");
					char k = "school".equals(am) ? 's' : "hospital".equals(am) ? 'h' : "fuel".equals(am) ? 'f' : (!hw.isEmpty() ? 'r' : 0);
					if (k == 0) continue;
					String name = t.optString("name", t.optString("brand", ""));
					String type = o.optString("type");
					long id = o.getLong("id") * 4 + ("node".equals(type) ? 0 : "way".equals(type) ? 1 : 2);
					got.add(new YoldaDriveCore.Place(id, pla, plo, k, name));
				}
				synchronized (places) {
					for (YoldaDriveCore.Place p : got) places.put(p.id(), p);
					while (places.size() > 4000) places.remove(places.keySet().iterator().next());
					placesRev++;
				}
				fetchHazards(la, lo);
				placesLat = la;
				placesLon = lo;
				placesFailAt = 0;
			} catch (Throwable ex) {
				placesFailAt = SystemClock.elapsedRealtime();
				mirror++;
				Log.d(ex, "Sürüş yardımcıları: yerler alınamadı");
			} finally {
				placesFetching = false;
			}
		});
	}

	/** Açık tehlike türleri (YoldaHazards.KINDS içinden). */
	static String hazardKinds(Context ctx) {
		StringBuilder b = new StringBuilder();
		for (char k : YoldaHazards.KINDS.toCharArray()) if (feature(ctx, YoldaHazards.feature(k))) b.append(k);
		return b.toString();
	}

	/** Yakındaki yol tehlikelerini OSM'den al (yerlerle aynı arka plan işinde). */
	private static void fetchHazards(double la, double lo) {
		String hw = "^(motorway|trunk|primary|secondary|tertiary)(_link)?$";
		String q = String.format(Locale.ROOT, "[out:json][timeout:25];(node(around:3000,%1$.5f,%2$.5f)[\"railway\"=\"level_crossing\"];"
				+ "node(around:3000,%1$.5f,%2$.5f)[\"traffic_calming\"];node(around:6000,%1$.5f,%2$.5f)[\"barrier\"=\"toll_booth\"];"
				+ "node(around:1500,%1$.5f,%2$.5f)[\"highway\"=\"crossing\"];);out;"
				+ "(way(around:4000,%1$.5f,%2$.5f)[\"tunnel\"=\"yes\"][\"highway\"~\"%3$s\"];"
				+ "way(around:4000,%1$.5f,%2$.5f)[\"bridge\"=\"yes\"][\"highway\"~\"%3$s\"];);out tags geom;", la, lo, hw);
		try {
			JSONArray el = new JSONObject(overpass(q, 30_000)).getJSONArray("elements");
			List<YoldaHazards.Hazard> hz = new ArrayList<>(), cr = new ArrayList<>();
			for (int i = 0; i < el.length(); i++) {
				JSONObject o = el.getJSONObject(i);
				JSONObject t = o.optJSONObject("tags");
				if (t == null) continue;
				long id = o.getLong("id");
				if ("node".equals(o.optString("type"))) {
					double a = o.optDouble("lat", Double.NaN), b = o.optDouble("lon", Double.NaN);
					if (Double.isNaN(a) || Double.isNaN(b)) continue;
					if ("level_crossing".equals(t.optString("railway"))) hz.add(new YoldaHazards.Hazard(id * 8 + 1, a, b, 'l'));
					else if (!t.optString("traffic_calming").isEmpty() && !"island".equals(t.optString("traffic_calming")))
						hz.add(new YoldaHazards.Hazard(id * 8 + 2, a, b, 'b'));
					else if ("toll_booth".equals(t.optString("barrier"))) hz.add(new YoldaHazards.Hazard(id * 8 + 3, a, b, 'g'));
					else if ("crossing".equals(t.optString("highway"))) cr.add(new YoldaHazards.Hazard(id * 8 + 4, a, b, 'p'));
				} else {
					JSONArray g = o.optJSONArray("geometry");
					if ((g == null) || (g.length() < 2)) continue;
					char k = "yes".equals(t.optString("tunnel")) ? 't' : 'i';
					// iki ucu da giriş: hangi yönden gelinirse önündeki uç uyarılır
					JSONObject f = g.getJSONObject(0), l = g.getJSONObject(g.length() - 1);
					double a1 = f.getDouble("lat"), o1 = f.getDouble("lon"), a2 = l.getDouble("lat"), o2 = l.getDouble("lon"), dir = YoldaRadarCore.bearing(a1, o1, a2, o2);
					hz.add(new YoldaHazards.Hazard(id * 8 + 5, a1, o1, k, dir));
					hz.add(new YoldaHazards.Hazard(id * 8 + 6, a2, o2, k, dir));
				}
			}
			synchronized (hazards) {
				hazards.clear();
				hazards.addAll(hz);
				crossings.clear();
				crossings.addAll(cr);
			}
		} catch (Throwable ex) {
			Log.d(ex, "Sürüş yardımcıları: yol tehlikeleri alınamadı");
		}
	}

	/** Testler için: yol tehlikelerini değiştir. */
	public static void setHazards(List<YoldaHazards.Hazard> l) {
		synchronized (hazards) {
			hazards.clear();
			hazards.addAll(l);
		}
	}

	/** Testler için: yakındaki yerleri değiştir (ağdan alma bir süre beklesin). */
	public static void setPlaces(List<YoldaDriveCore.Place> l) {
		synchronized (places) {
			places.clear();
			for (YoldaDriveCore.Place p : l) places.put(p.id(), p);
			placesRev++;
		}
		placesLat = lat;
		placesLon = lon;
		placesAt = SystemClock.elapsedRealtime();
		lastZoneId = Long.MIN_VALUE;
	}

	/** Son uyarının zamanı ve türü (sol kenar o göstergeyi yanıp söndürür): r radar, o hız aşımı, a ortalama, z bölge, f mola, h yol tehlikesi. */
	public static volatile long alertAt;
	public static volatile char alertKind;
	/** Testler için: son hız aşımı bipinin zamanı. */
	public static volatile long overBeepAt;

	private static void mark(char kind) {
		alertKind = kind;
		alertAt = SystemClock.elapsedRealtime();
	}

	/** Hız sınırı aşımı: konuşmadan, yazısız, yalnız bip. */
	private static void overBeep(Context ctx) {
		overBeepAt = SystemClock.elapsedRealtime();
		YoldaLog.add("Hız sınırı aşıldı: " + speed + " / " + limit + " (bip)");
		YoldaAlertLog.add(ctx, 'o', "Hız " + speed + " km/s, sınır " + limit, lat, lon);
		mark('o');
		beep(false);
		App.get().getHandler().postDelayed(() -> beep(false), 260); // çift bip: radardan ayırt edilsin
	}

	/** Sürüş ekranındaki "Uyarıyı dene": gerçek radar uyarısının aynısı (500 m ya da acil 150 m). */
	public static void testAlert(Context ctx, boolean urgent) {
		int lim = (limit > 0) ? limit : 90;
		YoldaLog.add("Deneme uyarısı (" + (urgent ? "acil" : "normal") + ")");
		alert(ctx, (urgent ? "150 metre sonra radar" : "500 metre sonra radar") + ", hız sınırı " + lim, urgent, 'r');
		changed(); // sol kenar göstergesi de yanıp sönsün
	}

	private static void alert(Context ctx, String text, boolean urgent, char kind) {
		lastAlert = text;
		mark(kind);
		YoldaAlertLog.add(ctx, kind, text, lat, lon); // uyarı geçmişi
		YoldaLog.add("Radar uyarısı: " + text);
		beep(urgent);
		if (!screenAlert(text, urgent, kind)) YoldaStyleToast.show(ctx, "⚠ " + text);
		if (voice(ctx)) App.get().getHandler().postDelayed(() -> YoldaSpeak.sayAlert(ctx, text, urgent), 350);
	}

	/**
	 * Hava ve veri uyarısı da sürüş uyarılarıyla aynı camda ve sırayla (önceden altta ayrı bir yazıydı, radar uyarısıyla
	 * aynı anda iki yazı çıkıyordu). @return açık ekran varsa true
	 */
	public static boolean notice(String text, char kind) {
		return screenAlert(text, false, kind);
	}

	/**
	 * Radar uyarısı her ekranda: kenarlarda kırmızı ışık, ortada uyarı kartı (5 sn, ✕ ile kapanır). Hız sınırı
	 * soldaki göstergede kalır. @return gösterildiyse true
	 */
	private static boolean screenAlert(String text, boolean urgent, char kind) {
		boolean shown = false;
		for (Context c : liveUis()) { // açık her ekranda (araç ve telefon)
			try {
				me.aap.fermata.ui.activity.MainActivityDelegate a = me.aap.fermata.ui.activity.MainActivityDelegate.get(c);
				App.get().getHandler().post(() -> {
					try {
						me.aap.fermata.ui.view.YoldaAlertOverlay.show(a, "⚠ " + text, urgent, kind);
					} catch (Throwable ex) {
						Log.e(ex, "Radar uyarısı gösterilemedi");
					}
				});
				shown = true;
			} catch (Throwable ignore) {
			}
		}
		return shown;
	}

	private static void beep(boolean urgent) {
		try {
			ToneGenerator tg = new ToneGenerator(AudioManager.STREAM_MUSIC, 85);
			tg.startTone(urgent ? ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD : ToneGenerator.TONE_PROP_BEEP2, urgent ? 300 : 200);
			App.get().getHandler().postDelayed(tg::release, 600);
		} catch (Throwable ignore) {
		}
	}

	// ---- dinleyiciler ----

	public static void addListener(Runnable r) {
		listeners.add(r);
	}

	public static void removeListener(Runnable r) {
		listeners.remove(r);
	}

	private static void changed() {
		if (Looper.myLooper() != Looper.getMainLooper()) {
			App.get().getHandler().post(YoldaRadar::changed);
			return;
		}
		for (Runnable r : listeners) {
			try {
				r.run();
			} catch (Throwable ex) {
				Log.e(ex, "Radar dinleyicisi");
			}
		}
	}

	/** Konum taze mi (son 10 sn). */
	public static boolean hasFix() {
		return (fixAt != 0) && (SystemClock.elapsedRealtime() - fixAt < 10_000);
	}

	// ---- radar listesi ----

	public static List<Cam> cams() {
		return cams;
	}

	private static List<Cam> effBase, effRoute, eff = new ArrayList<>();

	/**
	 * Uyarılarda kullanılan liste: OpenStreetMap + eklediklerin + (hedef girildiyse) rotanın resmi radarları.
	 * Aynı radar iki kaynakta varsa (60 m) bir kez sayılır.
	 */
	public static synchronized List<Cam> effectiveCams() {
		List<Cam> b = cams, r = YoldaRouteRadars.cams;
		if ((b == effBase) && (r == effRoute)) return eff;
		List<Cam> l = new ArrayList<>(b);
		for (Cam c : r) {
			boolean dup = false;
			for (Cam o : b) {
				if ((Math.abs(o.lat() - c.lat()) < 0.001) && (YoldaRadarCore.dist(o.lat(), o.lon(), c.lat(), c.lon()) < 60)) {
					dup = true;
					break;
				}
			}
			if (!dup) l.add(c);
		}
		effBase = b;
		effRoute = r;
		eff = l;
		return l;
	}

	/** Rotanın resmi radarları değişti. */
	static void routeChanged() {
		alerter.reset();
		changed();
	}

	/** Telefonun bilinen son konumu {lat, lon}; yoksa null. */
	@SuppressLint("MissingPermission")
	@androidx.annotation.Nullable
	static double[] lastKnown(Context ctx) {
		try {
			LocationManager m = (LocationManager) ctx.getApplicationContext().getSystemService(Context.LOCATION_SERVICE);
			if ((m == null) || !hasPermission(ctx)) return null;
			Location l = m.getLastKnownLocation(LocationManager.GPS_PROVIDER);
			if (l == null) l = m.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
			return (l == null) ? null : new double[]{l.getLatitude(), l.getLongitude()};
		} catch (Throwable ex) {
			return null;
		}
	}

	/** Testler için: radar listesini değiştir. */
	public static void setCams(List<Cam> l) {
		cams = new ArrayList<>(l);
		loaded = true;
		alerter.reset();
	}

	private static void load(Context ctx) {
		if (loaded) return;
		loaded = true;
		EXEC.submit(() -> {
			List<Cam> l = new ArrayList<>();
			File f = new File(ctx.getFilesDir(), FILE);
			String csv = null;
			try {
				if (f.isFile() && (f.length() > 1000)) csv = new String(java.nio.file.Files.readAllBytes(f.toPath()),
						StandardCharsets.UTF_8);
			} catch (Throwable ignore) {
			}
			if (csv == null) {
				try (InputStream in = ctx.getAssets().open(ASSET)) {
					csv = new String(readAll(in), StandardCharsets.UTF_8);
				} catch (Throwable ex) {
					Log.e(ex, "Radar listesi okunamadı");
				}
			}
			l.addAll(YoldaRadarCore.parseCsv(csv));
			l.addAll(YoldaRadarCore.parseCsv(prefs(ctx).getString("user_cams", "")));
			cams = l;
			YoldaLog.add("Radar: " + l.size() + " radar yüklendi");
			changed();
			if (System.currentTimeMillis() - prefs(ctx).getLong("updated_at", 0) > UPDATE_EVERY) update(ctx, null);
		});
	}

	public static long updatedAt(Context ctx) {
		return prefs(ctx).getLong("updated_at", 0);
	}

	public static int userCount(Context ctx) {
		return YoldaRadarCore.parseCsv(prefs(ctx).getString("user_cams", "")).size();
	}

	/** Türkiye'nin radarlarını OpenStreetMap'ten yeniden al (haftada bir kendiliğinden). */
	public static void update(Context ctx, @androidx.annotation.Nullable java.util.function.Consumer<String> done) {
		Context c = ctx.getApplicationContext();
		NET.submit(() -> {
			String q = "[out:json][timeout:90];area[\"ISO3166-1\"=\"TR\"][admin_level=2]->.tr;(node[\"highway\"=\"speed_camera\"](area.tr);"
					+ "node[\"enforcement\"~\"^(maxspeed|average_speed|traffic_signals)$\"](area.tr););out body;";
			String res = null;
			try {
				JSONArray el = new JSONObject(overpass(q, 120_000)).getJSONArray("elements");
				List<Cam> l = new ArrayList<>();
				for (int i = 0; i < el.length(); i++) {
					JSONObject o = el.getJSONObject(i);
					JSONObject t = o.optJSONObject("tags");
					if ((t == null) || !o.has("lat")) continue;
					String enf = t.optString("enforcement");
					char kind = "average_speed".equals(enf) ? 'a' : "traffic_signals".equals(enf) ? 'k' : 'r';
					l.add(new Cam(o.getLong("id"), o.getDouble("lat"), o.getDouble("lon"),
							YoldaRadarCore.parseMaxspeed(t.optString("maxspeed")), YoldaRadarCore.parseDir(t.optString("direction")), kind));
				}
				if (l.size() < 100) throw new IllegalStateException("az radar: " + l.size());
				String csv = YoldaRadarCore.toCsv(l);
				try (OutputStream out = new java.io.FileOutputStream(new File(c.getFilesDir(), FILE))) {
					out.write(csv.getBytes(StandardCharsets.UTF_8));
				}
				prefs(c).edit().putLong("updated_at", System.currentTimeMillis()).apply();
				l.addAll(YoldaRadarCore.parseCsv(prefs(c).getString("user_cams", "")));
				cams = l;
				res = l.size() + " radar güncellendi";
				changed();
			} catch (Throwable ex) {
				Log.e(ex, "Radar listesi güncellenemedi");
				res = "Radar listesi güncellenemedi (internet / sunucu yoğun)";
			}
			YoldaLog.add("Radar: " + res);
			String r = res;
			if (done != null) App.get().getHandler().post(() -> done.accept(r));
		});
	}

	/** Bulunduğun yere radar ekle (OSM'de olmayan). */
	public static boolean addHere(Context ctx) {
		if (Double.isNaN(lat)) return false;
		List<Cam> u = YoldaRadarCore.parseCsv(prefs(ctx).getString("user_cams", ""));
		Cam c = new Cam(-System.currentTimeMillis(), lat, lon, limit, (heading >= 0) ? (int) Math.round(heading) : -1, 'u');
		u.add(c);
		prefs(ctx).edit().putString("user_cams", YoldaRadarCore.toCsv(u)).apply();
		List<Cam> all = new ArrayList<>(cams);
		all.add(c);
		cams = all;
		changed();
		return true;
	}

	public static void removeUser(Context ctx, long id) {
		List<Cam> u = YoldaRadarCore.parseCsv(prefs(ctx).getString("user_cams", ""));
		u.removeIf(c -> c.id() == id);
		prefs(ctx).edit().putString("user_cams", YoldaRadarCore.toCsv(u)).apply();
		List<Cam> all = new ArrayList<>(cams);
		all.removeIf(c -> c.id() == id);
		cams = all;
		changed();
	}

	// ---- hız sınırı: yakındaki yollar ----

	/** Son yol sorgusunda bulunulan yer yerleşim alanı mıydı (tanı ve sesli "neredeyim" için). */
	public static volatile boolean inSettlement;

	private static boolean needFetch(double la, double lo) {
		return Double.isNaN(fetchLat) || (YoldaRadarCore.dist(la, lo, fetchLat, fetchLon) > 220);
	}

	private static void fetchRoads(double la, double lo) {
		long now = SystemClock.elapsedRealtime();
		if (fetching || (now - fetchAt < 8000) || ((failAt != 0) && (now - failAt < 30_000))) return;
		if (!needFetch(la, lo) && (now - fetchAt < 120_000)) return;
		fetching = true;
		fetchAt = now;
		NET.submit(() -> {
			String q = String.format(Locale.ROOT, "[out:json][timeout:15];way(around:350,%.5f,%.5f)[\"highway\"~\"^(motorway|trunk|"
					+ "primary|secondary|tertiary|unclassified|residential|living_street|motorway_link|trunk_link|primary_link|"
					+ "secondary_link|tertiary_link)$\"];out tags geom;"
					// bulunulan noktayı kapsayan yerleşim alanı (şehir içi / dışı ayrımı için)
					// alanı çizilmemiş küçük yerler için yakındaki yerleşim noktaları
					+ "node(around:3000,%1$.5f,%2$.5f)[\"place\"~\"^(city|town|village|suburb|neighbourhood|quarter|hamlet)$\"];out;"
					+ "is_in(%1$.5f,%2$.5f)->.a;(area.a[\"landuse\"~\"^(residential|commercial|retail)$\"];"
					+ "area.a[\"place\"~\"^(city|town|village|suburb|neighbourhood|quarter|hamlet)$\"];);out tags;", la, lo);
			try {
				JSONArray el = new JSONObject(overpass(q, 20_000)).getJSONArray("elements");
				boolean settlement = YoldaRadarCore.settlementFromAreas(el) || YoldaRadarCore.settlementNear(el, la, lo);
				inSettlement = settlement;
				List<Road> got = roadsOf(el, settlement);
				synchronized (roads) {
					for (Road r : got) roads.put(r.id(), r);
					// En fazla 1500 yol: en eskiler çıkar
					while (roads.size() > 1500) roads.remove(roads.keySet().iterator().next());
				}
				fetchLat = la;
				fetchLon = lo;
				failAt = 0;
			} catch (Throwable ex) {
				failAt = SystemClock.elapsedRealtime();
				mirror++;
				Log.d(ex, "Radar: yol bilgisi alınamadı");
			} finally {
				fetching = false;
			}
		});
	}

	/** Overpass yanıtındaki yollar: yazılı sınırıyla; yazılı değilse yolun türünden tahminle. */
	static List<Road> roadsOf(JSONArray el, boolean settlement) throws org.json.JSONException {
		List<Road> got = new ArrayList<>();
		for (int i = 0; i < el.length(); i++) {
			JSONObject o = el.getJSONObject(i);
			JSONObject t = o.optJSONObject("tags");
			JSONArray g = o.optJSONArray("geometry");
			if ((t == null) || (g == null) || (g.length() < 2)) continue;
			double[] pts = new double[g.length() * 2];
			for (int j = 0; j < g.length(); j++) {
				pts[2 * j] = g.getJSONObject(j).getDouble("lat");
				pts[2 * j + 1] = g.getJSONObject(j).getDouble("lon");
			}
			String hw = t.optString("highway");
			boolean oneway = "yes".equals(t.optString("oneway")) || hw.equals("motorway");
			int lim = YoldaRadarCore.parseMaxspeed(t.optString("maxspeed"));
			boolean est = false;
			if (lim == 0) {
				lim = YoldaRadarCore.parseMaxspeed(t.optString("maxspeed:type", t.optString("source:maxspeed")));
				if (lim == 0) { // girilmemiş: yol türü ve yerleşim yerine göre yasal sınır (tahmini, "~")
					String sw = t.optString("sidewalk", t.optString("sidewalk:both", ""));
					boolean side = !sw.isEmpty() && !sw.equals("no") && !sw.equals("none") && !sw.equals("separate");
					lim = YoldaRadarCore.estimateLimit(hw, oneway, t.optString("name", null), t.optString("ref", null), side,
							t.optString("zone:maxspeed", t.optString("maxspeed:type", t.optString("source:maxspeed", null))), settlement);
					est = lim > 0;
				}
			}
			got.add(new Road(o.getLong("id"), hw, lim, est, oneway, pts));
		}
		return got;
	}

	static String overpass(String query, int timeout) throws Exception {
		Exception last = null;
		for (int k = 0; k < OVERPASS.length; k++) {
			String u = OVERPASS[Math.floorMod(mirror + k, OVERPASS.length)];
			HttpURLConnection c = null;
			try {
				c = (HttpURLConnection) new URL(u).openConnection();
				c.setConnectTimeout(8000);
				c.setReadTimeout(timeout);
				c.setRequestMethod("POST");
				c.setDoOutput(true);
				c.setRequestProperty("User-Agent", "Yolda/2 (Android)");
				c.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
				try (OutputStream out = c.getOutputStream()) {
					out.write(("data=" + URLEncoder.encode(query, "UTF-8")).getBytes(StandardCharsets.UTF_8));
				}
				if (c.getResponseCode() != 200) throw new IllegalStateException(u + ": HTTP " + c.getResponseCode());
				try (InputStream in = c.getInputStream()) {
					String s = new String(readAll(in), StandardCharsets.UTF_8);
					if (!s.contains("\"elements\"")) throw new IllegalStateException(u + ": yanıt yok");
					mirror = Math.floorMod(mirror + k, OVERPASS.length);
					return s;
				}
			} catch (Exception ex) {
				last = ex;
			} finally {
				if (c != null) c.disconnect();
			}
		}
		throw (last != null) ? last : new IllegalStateException("Overpass");
	}

	private static byte[] readAll(InputStream in) throws java.io.IOException {
		ByteArrayOutputStream b = new ByteArrayOutputStream();
		byte[] buf = new byte[16384];
		for (int n; (n = in.read(buf)) > 0; ) b.write(buf, 0, n);
		return b.toByteArray();
	}

	// ---- park yeri ----

	/** Park yeri: {lat, lon, zaman (ms)}; yoksa null. */
	@androidx.annotation.Nullable
	public static double[] park(Context ctx) {
		List<double[]> l = parks(ctx);
		return l.isEmpty() ? null : l.get(0);
	}

	/**
	 * Park yerleri (en yeni önce): {lat, lon, zaman (ms), otomatik mi (1 / 0)}. En yenisi "aracım". Eski tek
	 * kayıtlı sürümden geçişte o kayıt listeye alınır.
	 */
	public static synchronized List<double[]> parks(Context ctx) {
		List<double[]> l = new ArrayList<>();
		SharedPreferences p = prefs(ctx);
		try {
			JSONArray a = new JSONArray(p.getString("parks", "[]"));
			for (int i = 0; i < a.length(); i++) {
				JSONObject o = a.getJSONObject(i);
				l.add(new double[]{o.getDouble("la"), o.getDouble("lo"), o.getLong("at"), o.optBoolean("ap") ? YoldaPark.APPROX : o.optBoolean("auto") ? 1 : 0});
			}
		} catch (Throwable ignore) {
		}
		if (l.isEmpty() && p.contains("park_lat")) {
			l.add(new double[]{Double.longBitsToDouble(p.getLong("park_lat", 0)), Double.longBitsToDouble(p.getLong("park_lon", 0)),
					p.getLong("park_at", 0), 1});
			saveParks(ctx, l);
			p.edit().remove("park_lat").remove("park_lon").remove("park_at").apply();
		}
		return l;
	}

	private static volatile Boolean hasParkCache;

	/** Kayıtlı park yeri var mı (kapsüldeki 🅿 için; sık çağrılır, önbellekli). */
	public static boolean hasPark(Context ctx) {
		Boolean b = hasParkCache;
		if (b == null) hasParkCache = b = feature(ctx, "park") && !parks(ctx).isEmpty();
		return b;
	}

	private static void saveParks(Context ctx, List<double[]> l) {
		hasParkCache = null;
		try {
			JSONArray a = new JSONArray();
			for (double[] d : l) a.put(new JSONObject().put("la", d[0]).put("lo", d[1]).put("at", (long) d[2]).put("auto", d[3] != 0).put("ap", d[3] == YoldaPark.APPROX));
			prefs(ctx).edit().putString("parks", a.toString()).apply();
		} catch (Throwable ignore) {
		}
	}

	/** Aracın durduğu yerler {lat, lon, zaman}: park yerleri ve yolculuk bitişleri (ev / iş tahmini için). */
	public static List<double[]> stopPoints(Context ctx) {
		List<double[]> l = new ArrayList<>();
		for (double[] p : parks(ctx)) l.add(new double[]{p[0], p[1], p[2]});
		for (TripItem t : tripItems(ctx)) {
			YoldaDriveCore.TripRec r = t.rec();
			if (!Double.isNaN(r.endLat())) l.add(new double[]{r.endLat(), r.endLon(), r.endWall()});
		}
		return l;
	}

	/** Tek park yerini sil (zamanıyla); en yenisi silinirse bir öncekisi "aracım" olur. */
	public static synchronized void deletePark(Context ctx, long at) {
		List<double[]> l = parks(ctx);
		l.removeIf(d -> (long) d[2] == at);
		saveParks(ctx, l);
		changed();
	}

	public static synchronized void clearPark(Context ctx) {
		hasParkCache = null;
		YoldaPark.clearMiss(ctx);
		prefs(ctx).edit().remove("parks").remove("park_lat").remove("park_lon").remove("park_at").apply();
		changed();
	}

	/** Bilinen yerin alındığı an (elapsedRealtime); yoksa 0. */
	static long knownAt() {
		return Math.max(fixAt, placeAt);
	}

	/** Bulunduğun yeri park yeri olarak kaydet (son 5 dk içindeki konum; yoksa telefonun bilinen son konumu). */
	@SuppressLint("MissingPermission")
	public static boolean savePark(Context ctx) {
		double la = lat, lo = lon;
		if (Double.isNaN(la) || (SystemClock.elapsedRealtime() - knownAt() > 5 * 60_000L)) {
			try {
				LocationManager m = (LocationManager) ctx.getApplicationContext().getSystemService(Context.LOCATION_SERVICE);
				Location l = hasPermission(ctx) && (m != null) ? m.getLastKnownLocation(LocationManager.GPS_PROVIDER) : null;
				if (l == null && hasPermission(ctx) && (m != null)) l = m.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
				if (l != null) {
					la = l.getLatitude();
					lo = l.getLongitude();
				}
			} catch (Throwable ignore) {
			}
		}
		if (Double.isNaN(la)) {
			YoldaLog.add("Park yeri kaydedilemedi: konum yok");
			return false;
		}
		YoldaPark.clearMiss(ctx);
		addPark(ctx, la, lo, System.currentTimeMillis(), 0);
		return true;
	}

	/** @param how 0 elle, 1 kendiliğinden, {@link YoldaPark#APPROX} kendiliğinden ama yaklaşık */
	static void addPark(Context ctx, double la, double lo, long at, int how) {
		synchronized (YoldaRadar.class) {
			List<double[]> l = parks(ctx);
			// Aynı yerde (30 m) yeniden kaydedilince yeni kayıt açılmaz, zamanı güncellenir
			if (!l.isEmpty() && (YoldaRadarCore.dist(la, lo, l.get(0)[0], l.get(0)[1]) < 30)) l.remove(0);
			l.add(0, new double[]{la, lo, at, how});
			while (l.size() > 20) l.remove(l.size() - 1);
			saveParks(ctx, l);
		}
		YoldaLog.add(String.format(Locale.ROOT, "Park yeri kaydedildi%s: %.5f,%.5f", (how == YoldaPark.APPROX) ? " (yaklaşık)" : "", la, lo));
		changed();
	}

	/** Park yerine yürüyerek yol tarifi (Google Haritalar; yoksa harita uygulaması). */
	public static android.content.Intent walkIntent(double la, double lo) {
		return new android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(String.format(Locale.ROOT,
				"google.navigation:q=%.6f,%.6f&mode=w", la, lo))).setPackage("com.google.android.apps.maps")
				.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
	}

	public static void walkToPark(Context ctx) {
		double[] p = park(ctx);
		if (p != null) walkTo(ctx, p[0], p[1]);
	}

	/** Bir park yerine yürüyerek yol tarifi. */
	public static void walkTo(Context ctx, double la, double lo) {
		double[] p = {la, lo};
		try {
			ctx.startActivity(walkIntent(p[0], p[1]));
		} catch (Throwable ex) {
			try {
				ctx.startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(String.format(
						Locale.ROOT, "geo:%.6f,%.6f?q=%.6f,%.6f(Aracım)", p[0], p[1], p[0], p[1])))
						.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK));
			} catch (Throwable ignore) {
			}
		}
	}

	static void notifyPark(Context ctx, double la, double lo) {
		try {
			android.app.NotificationManager nm = ctx.getSystemService(android.app.NotificationManager.class);
			String ch = "yolda_park";
			if ((android.os.Build.VERSION.SDK_INT >= 26) && (nm.getNotificationChannel(ch) == null))
				nm.createNotificationChannel(new android.app.NotificationChannel(ch, "Park yeri", android.app.NotificationManager.IMPORTANCE_DEFAULT));
			android.app.PendingIntent pi = android.app.PendingIntent.getActivity(ctx, 3, walkIntent(la, lo),
					android.app.PendingIntent.FLAG_UPDATE_CURRENT | android.app.PendingIntent.FLAG_IMMUTABLE);
			android.app.Notification.Builder b = (android.os.Build.VERSION.SDK_INT >= 26)
					? new android.app.Notification.Builder(ctx, ch) : new android.app.Notification.Builder(ctx);
			nm.notify(0x59_50, b.setSmallIcon(me.aap.fermata.R.drawable.notification).setContentTitle("Aracının yeri kaydedildi")
					.setContentText("Dokun, aracına yürüyerek yol tarifi al").setContentIntent(pi).setAutoCancel(true).build());
		} catch (Throwable ex) {
			YoldaLog.add("Park bildirimi gösterilemedi: " + ex);
		}
	}

	// ---- yolculuklar ----

	private static void endTrip(Context ctx) {
		YoldaDriveCore.TripRec rec = trip.end();
		if (rec != null) saveTrip(ctx, rec);
	}

	/** Yolculuk sürüyor mu (kart ve sayfadaki Başlat / Bitir düğmesi için). */
	public static boolean tripActive() {
		return trip.isActive();
	}

	/** Süren yolculuğun şimdiye kadarki mesafesi (m). */
	public static int tripMeters() {
		return trip.isActive() ? trip.meters() : 0;
	}

	/**
	 * Telefonda elle yolculuk başlat: konum dinleme ve arka plan hizmeti açılır (ekran kapansa da kayıt sürer).
	 * @return kullanıcıya söylenecek kısa yanıt
	 */
	public static String startTripByHand(Context ctx) {
		Context a = ctx.getApplicationContext();
		app = a;
		if (!isEnabled(a)) return "Konum izni gerekli: Sürüş ayarlarından aç";
		startListening(a);
		YoldaDriveService.start(a);
		boolean started = trip.start(System.currentTimeMillis(), lat, lon, true);
		YoldaLog.add(started ? "Yolculuk başladı (elle)" : "Yolculuk zaten sürüyor");
		if (started) YoldaWeather.warnForTrip(a);
		return started ? "Yolculuk başladı; bitince ‘Yolculuğu bitir’" : "Yolculuk zaten sürüyor";
	}

	/** Elle yolculuğu bitir ve kaydet. @return kısa yanıt (kaydedildi / 1 km altı kaydedilmedi). */
	public static String stopTripByHand(Context ctx) {
		Context a = ctx.getApplicationContext();
		if (!trip.isActive()) return "Süren yolculuk yok";
		int m = trip.meters();
		YoldaDriveCore.TripRec rec = trip.end();
		if (rec != null) saveTrip(a, rec);
		if (!YoldaCar.isConnected() && !hasUi()) YoldaDriveService.stop(a);
		YoldaLog.add("Yolculuk bitti (elle): " + m + " m");
		return (rec != null) ? String.format(java.util.Locale.forLanguageTag("tr"), "Yolculuk kaydedildi: %.1f km", m / 1000f)
				: "Yolculuk 1 km'den kısa, kaydedilmedi";
	}

	/**
	 * Yolculuk bitti, yol tarifi de sürmüyor: hedef (resmi radar rotası, rota havası) unutulur. Önceden 8 saat
	 * kalıyordu; sonraki kısa yolculuklarda eski / yanlış hedefin rotası gösteriliyordu (13 Ara günlüğü).
	 */
	private static void forgetRoute() {
		if (YoldaMapsNav.active()) return;
		YoldaRouteRadars.clear("Yolculuk bitti; OpenStreetMap radarları kullanılıyor");
		YoldaRouteWeather.clear();
	}

	/** Kısa (20 km altı) yolculuklardan saklanan; 20 km ve üstü olanlar silinene kadar kalır. */
	private static final int MAX_SHORT = 30, MAX_LONG = 2000;

	private static synchronized void saveTrip(Context ctx, YoldaDriveCore.TripRec t) {
		try {
			YoldaQuickMsg.onTripEnded(ctx); // "varınca haber ver" istendiyse hatırlat
			JSONArray old = new JSONArray(prefs(ctx).getString("trips", "[]"));
			JSONArray all = new JSONArray();
			YoldaDriveCore.DriveScore ds = trip.scorer.result(t.meters());
			lastScore = ds;
			all.put(new JSONObject().put("s", t.startWall()).put("e", t.endWall()).put("m", t.meters()).put("mv", t.movingMs())
					.put("mx", t.maxKmh()).put("r", t.radars()).put("sla", t.startLat()).put("slo", t.startLon())
					.put("ela", t.endLat()).put("elo", t.endLon())
					.put("sc", ds.score()).put("hb", ds.brakes()).put("ha", ds.accels()).put("om", ds.overMs()).put("ox", ds.overMax()));
			for (int i = 0; i < old.length(); i++) all.put(old.get(i));
			int[] m = new int[all.length()];
			for (int i = 0; i < m.length; i++) m[i] = all.getJSONObject(i).optInt("m");
			boolean[] keep = YoldaDriveCore.retain(m, MAX_SHORT, MAX_LONG);
			JSONArray a = new JSONArray();
			for (int i = 0; i < keep.length; i++) if (keep[i]) a.put(all.get(i));
			prefs(ctx).edit().putString("trips", a.toString()).apply();
			nameTrip(ctx, t);
			lastTrip = t;
			YoldaLog.add("Yolculuk bitti: " + t.summary() + " · puan " + ds.score() + " (fren " + ds.brakes() + ", kalkış "
					+ ds.accels() + ", sınır üstü " + (ds.overMs() / 1000) + " sn)");
			YoldaStyleToast.show(ctx, "Yolculuk bitti: " + t.summary() + " · sürüş puanı " + ds.score());
			// sesle de söyler: puan ve en önemli neden (kullanıcı ekrana bakmadan öğrensin)
			String why = (ds.brakes() > 0) ? (ds.brakes() + " kez ani fren yaptın.")
					: (ds.overMs() >= 30_000) ? "Bir süre hız sınırının üstündeydin." : (ds.accels() > 0) ? (ds.accels() + " kez sert kalktın.") : "Çok sakin sürdün.";
			if (YoldaCar.isConnected()) YoldaSpeak.say(ctx, "Yolculuk bitti, sürüş puanın " + ds.score() + ". " + why); // araçtan inince telefondan konuşmasın
			notifyTrip(ctx, t);
			forgetRoute();
			changed();
		} catch (Throwable ex) {
			Log.e(ex, "Yolculuk kaydedilemedi");
		}
	}

	/** Araçtan inince: yolculuk özeti bildirimi; dokununca özet ekranı açılır. */
	private static void notifyTrip(Context ctx, YoldaDriveCore.TripRec t) {
		try {
			Context app = ctx.getApplicationContext();
			android.app.NotificationManager nm = app.getSystemService(android.app.NotificationManager.class);
			String ch = "yolda_trip";
			if (android.os.Build.VERSION.SDK_INT >= 26) nm.createNotificationChannel(
					new android.app.NotificationChannel(ch, "Yolculuk özeti", android.app.NotificationManager.IMPORTANCE_DEFAULT));
			android.content.Intent open = app.getPackageManager().getLaunchIntentForPackage(app.getPackageName());
			if (open == null) return;
			open.putExtra("yolda_open", "trip").addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK
					| android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP);
			android.app.PendingIntent pi = android.app.PendingIntent.getActivity(app, 7, open,
					android.app.PendingIntent.FLAG_UPDATE_CURRENT | android.app.PendingIntent.FLAG_IMMUTABLE);
			String title = String.format(new Locale("tr"), "Yolculuk bitti · %.1f km", t.meters() / 1000f);
			android.app.Notification.Builder b = (android.os.Build.VERSION.SDK_INT >= 26)
					? new android.app.Notification.Builder(app, ch) : new android.app.Notification.Builder(app);
			nm.notify(4712, b.setSmallIcon(me.aap.fermata.R.drawable.notification).setContentTitle(title)
					.setContentText(t.summary() + " · ayrıntı için dokun").setContentIntent(pi).setAutoCancel(true).build());
		} catch (Throwable ex) {
			YoldaLog.add("Yolculuk bildirimi gönderilemedi: " + ex);
		}
	}

	/** Testler için: son kaydedilen yolculuk. */
	public static volatile YoldaDriveCore.TripRec lastTrip;
	/** Son kaydedilen yolculuğun sürüş puanı. */
	@androidx.annotation.Nullable
	public static volatile YoldaDriveCore.DriveScore lastScore;

	/**
	 * Yolculuk ve nereden nereye ("Kadıköy → Ankara"; adı henüz bulunmadıysa ""); score: sürüş puanı (puan
	 * eklenmeden önce kaydedilen yolculuklarda null).
	 */
	public record TripItem(YoldaDriveCore.TripRec rec, String route, @androidx.annotation.Nullable YoldaDriveCore.DriveScore score) {
		public TripItem(YoldaDriveCore.TripRec rec, String route) {
			this(rec, route, null);
		}
	}

	/** Yolculuklar (en yeni önce): 20 km ve üstü olanların hepsi, kısalardan son 30. */
	public static List<YoldaDriveCore.TripRec> trips(Context ctx) {
		List<YoldaDriveCore.TripRec> l = new ArrayList<>();
		for (TripItem t : tripItems(ctx)) l.add(t.rec());
		return l;
	}

	public static List<TripItem> tripItems(Context ctx) {
		List<TripItem> l = new ArrayList<>();
		try {
			JSONArray a = new JSONArray(prefs(ctx).getString("trips", "[]"));
			for (int i = 0; i < a.length(); i++) {
				JSONObject o = a.getJSONObject(i);
				YoldaDriveCore.TripRec r = new YoldaDriveCore.TripRec(o.getLong("s"), o.getLong("e"), o.getInt("m"), o.getLong("mv"),
						o.getInt("mx"), o.optInt("r"), o.optDouble("sla", Double.NaN), o.optDouble("slo", Double.NaN),
						o.optDouble("ela", Double.NaN), o.optDouble("elo", Double.NaN));
				YoldaDriveCore.DriveScore ds = o.has("sc") ? new YoldaDriveCore.DriveScore(o.optInt("sc"), o.optInt("hb"), o.optInt("ha"),
						o.optLong("om"), o.optInt("ox")) : null;
				l.add(new TripItem(r, YoldaDriveCore.route(o.optString("fi"), o.optString("fl"), o.optString("ti"), o.optString("tl")), ds));
			}
		} catch (Throwable ignore) {
		}
		return l;
	}

	/** Tek yolculuğu sil (başlangıç zamanıyla). */
	public static synchronized void deleteTrip(Context ctx, long startWall) {
		try {
			JSONArray a = new JSONArray(prefs(ctx).getString("trips", "[]"));
			JSONArray b = new JSONArray();
			for (int i = 0; i < a.length(); i++) if (a.getJSONObject(i).optLong("s") != startWall) b.put(a.get(i));
			prefs(ctx).edit().putString("trips", b.toString()).apply();
		} catch (Throwable ignore) {
		}
		changed();
	}

	public static void clearTrips(Context ctx) {
		prefs(ctx).edit().remove("trips").apply();
		changed();
	}

	/** Başlangıç ve bitişin ilçe / il adı (arka planda; internet / Geocoder yoksa boş kalır). */
	private static void nameTrip(Context ctx, YoldaDriveCore.TripRec t) {
		if (Double.isNaN(t.startLat())) return;
		Context c = ctx.getApplicationContext();
		NET.submit(() -> {
			String[] f = place(c, t.startLat(), t.startLon()), to = place(c, t.endLat(), t.endLon());
			if ((f == null) && (to == null)) return;
			synchronized (YoldaRadar.class) {
				try {
					JSONArray a = new JSONArray(prefs(c).getString("trips", "[]"));
					for (int i = 0; i < a.length(); i++) {
						JSONObject o = a.getJSONObject(i);
						if (o.optLong("s") != t.startWall()) continue;
						if (f != null) o.put("fi", f[0]).put("fl", f[1]);
						if (to != null) o.put("ti", to[0]).put("tl", to[1]);
					}
					prefs(c).edit().putString("trips", a.toString()).apply();
				} catch (Throwable ignore) {
				}
			}
			changed();
		});
	}

	/** {ilçe, il}; bulunamazsa null. */
	@androidx.annotation.Nullable
	private static String[] place(Context ctx, double la, double lo) {
		try {
			android.location.Geocoder g = new android.location.Geocoder(ctx, new Locale("tr", "TR"));
			@SuppressWarnings("deprecation") List<android.location.Address> l = g.getFromLocation(la, lo, 1);
			if ((l == null) || l.isEmpty()) return null;
			android.location.Address ad = l.get(0);
			String ilce = (ad.getSubAdminArea() != null) ? ad.getSubAdminArea() : (ad.getLocality() != null) ? ad.getLocality() : "";
			String il = (ad.getAdminArea() != null) ? ad.getAdminArea() : "";
			return new String[]{ilce, il};
		} catch (Throwable ex) {
			return null;
		}
	}

	/** Kısa yazı: açık Yolda ekranında (arka planda yalnız ses). */
	private static final class YoldaStyleToast {
		static void show(Context ctx, String text) {
			for (Context c : liveUis()) App.get().getHandler().post(() -> me.aap.fermata.ui.view.YoldaStyle.toast(c, text));
		}
	}
}
