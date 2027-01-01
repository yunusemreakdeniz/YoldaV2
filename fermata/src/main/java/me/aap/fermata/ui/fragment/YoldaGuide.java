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
	/** Yoldan bu kadar (m) uzak kalınca yeniden hesaplanır; hesaplar arası bekleme {@link YoldaTrack#again}. */
	private static final double OFF = 60;
	/** Konum gelmezse araç son hızıyla en çok bu kadar yürütülür. */
	private static final long COAST = 4000;
	/** Tünelde konum hiç gelmez: bu kadar sessizlikten sonra araç yol üstünde son hızıyla yürütülür, en çok {@link #BLIND} (ms). */
	private static final long LOST = 5000, BLIND = 240_000;
	private static final ExecutorService NET = Executors.newSingleThreadExecutor(), AGAIN_NET = Executors.newSingleThreadExecutor(); // sapınca süren trafik sorgusu beklenmez
	private static final Set<Runnable> listeners = new CopyOnWriteArraySet<>();

	@Nullable
	private static volatile YoldaRoute.Plan plan;
	private static String label = "", dest = "";
	private static int at, off;
	private static double speed, shown = -1, offLat, offLon, offHead;
	private static long fixAt, frameAt, routeAt;
	private static boolean busy, offRoute;
	/**
	 * Yolun başı uzaktaysa (otopark, site içi) aracın yola şimdiye dek en çok yaklaştığı uzaklık (m); 0: yolda, -1: yeni yol,
	 * daha ölçülmedi. Böyleyken sapma sayılmaz: her 15 sn'de aynı yol yeniden hesaplanıyordu (günlük 28 Ara 09:39).
	 */
	private static YoldaTrack track;
	private static int apart;
	/** Yola oturulamadan art arda kaç kez yeniden hesaplandı. */
	private static int redo;
	/** Yolculuk Google Haritalar'da da sürüyor: ses onda, burada yalnız harita ve kartlar. */
	private static boolean follow;
	/** Son söylenen dönüş ve kademesi. */
	@Nullable
	private static YoldaRoute.Step saidStep;
	private static int saidLevel;

	/**
	 * Canlı trafik (TomTom anahtarı varsa): yol {@link #CHECK} (önde yoğunluk varken {@link #CHECK_SLOW}) arayla yeniden sorulur; süre ve sıkışık yerler tazelenir,
	 * belirgin hızlı başka yol varsa önerilir. Yol kullanıcı onaylamadan değişmez.
	 */
	private static final long CHECK = 3 * 60_000, CHECK_SLOW = 2 * 60_000, OFFER = 45_000, QUIET = 15 * 60_000;
	private static final String FASTER = "nav_faster";

	/** Önerilen yol: şimdikinden kaç saniye kısa (eksi: uzun); {@code asked}: kullanıcı kendi istedi; {@code added}: eklenecek durak (yoksa null). */
	public record Offer(YoldaRoute.Plan plan, int gain, boolean asked, @Nullable YoldaRoute.Stop added) {
		public boolean stop() {
			return added != null;
		}
	}

	/** Bu yolda geçilen durak sayısı: yeniden hesaplanan yol kalan duraklarla gider. */
	private static int done;

	/** Sıradaki durak (yoksa ya da geçildiyse null). */
	@Nullable
	public static YoldaRoute.Stop pending() {
		YoldaRoute.Plan p = plan;
		return ((p == null) || (done >= p.stops().size())) ? null : p.stops().get(done);
	}

	/** Uğranacak duraklar, sırayla. */
	public static List<YoldaRoute.Stop> pendings() {
		YoldaRoute.Plan p = plan;
		return ((p == null) || (done >= p.stops().size())) ? List.of() : List.copyOf(p.stops().subList(done, p.stops().size()));
	}

	/** Durağa varıldı mı: önünde durdu ya da yolun orasını geçti. */
	static boolean reached(YoldaRoute.Stop s, double meters, double sp, boolean onRoute, int at) {
		return ((meters < 90) && (sp < 4)) || (onRoute && (at >= s.at() - 20));
	}

	@Nullable
	private static Offer offer;
	private static long checkAt, refusedAt;
	private static int refusedGain;
	private static boolean looking;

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
		YoldaRoute.Plan p = plan;
		if ((p == null) || there) return;
		double[] m = me();
		if (m == null) m = YoldaRoute.at(p, p.meters());
		reach(App.get(), p, m[0], m[1], -1);
	}

	/**
	 * Hedefe varıldı. Tarif kendiliğinden kapanmaz (kullanıcı 29 Ara: "ben sonlandırmadan navigasyon sonlanmasın"): harita ve
	 * kart durur, susar, yeni yol aramaz; kullanıcı kapatınca ya da yeni yola çıkınca biter.
	 */
	private static boolean there;

	/** Varıldığı andaki özet: saat, yol (m), süre (ms; bilinmiyorsa 0), sürüş puanı (yoksa -1). */
	public record Summary(long at, int meters, long ms, int score) {
	}

	@Nullable
	private static Summary summary;

	@Nullable
	public static Summary summary() {
		return there() ? summary : null;
	}

	private static Summary sum(YoldaRoute.Plan p) {
		long now = System.currentTimeMillis();
		int m = YoldaRadar.tripMeters();
		if (m < 300) return new Summary(now, p.meters(), 0, -1); // yolculuk kaydı yok: yolun uzunluğu
		return new Summary(now, m, now - YoldaRadar.trip.startedAt(), (m < 1000) ? -1 : YoldaRadar.trip.scorer.result(m).score());
	}

	public static boolean there() {
		return there && active();
	}

	private static void reach(Context ctx, YoldaRoute.Plan p, double la, double lo, double head) {
		say(ctx, YoldaRoute.arrived(p));
		YoldaPlaces.confirm(ctx, dest);
		there = true;
		summary = sum(p);
		offer = null;
		lookSeq++;
		looking = offRoute = false;
		apart = 0;
		at = p.meters();
		offLat = la;
		offLon = lo;
		offHead = head;
		App.get().getHandler().removeCallbacks(coast);
		if (!follow) YoldaTrip.clear();
		watch(App.get(), false); // sayfa açıkken konumu sayfa dinler; kapalıyken pil harcanmaz
		YoldaMapsNav.ownArrive();
		changed();
	}

	/** Vardıktan sonra durak eklendi ya da yol değişti: tarif yeniden yürür. */
	private static void revive() {
		if (!there) return;
		there = false;
		watch(App.get(), true);
		App.get().getHandler().removeCallbacks(coast);
		App.get().getHandler().postDelayed(coast, 1000);
	}

	/** Haritalar'ın tarifi yolun ortasında kesildi (bildirimi kalktı) ve yolu Yolda sürdürüyor. */
	private static boolean kept;

	/** Eş yolculuk Haritalar olmadan da sürsün: sesi artık Yolda verir. */
	static void keep(Context ctx) {
		YoldaRoute.Plan p = plan;
		if ((p == null) || !follow) return;
		follow = false;
		kept = true;
		saidStep = null;
		if (!there) YoldaTrip.save(ctx, p, label, pendings());
		YoldaLog.add("Yol tarifi: Haritalar'ınki kesildi, Yolda sürdürüyor");
		changed();
	}

	/** Haritalar yeniden anlatmaya başladı: iki ses olmasın. */
	static void giveBack() {
		if (!kept || !active()) return;
		kept = false;
		follow = true;
		YoldaTrip.clear();
		YoldaLog.add("Yol tarifi: Haritalar yeniden anlatıyor");
		changed();
	}

	private static boolean restored;

	/**
	 * Yol tarifi sürerken uygulama kapandıysa (bellek, araç bağlantısı) açılınca kendiliğinden sürer; yalnız son yirmi
	 * dakikada yürüyen yolculuk. Daha eskisi Navigasyon sayfasında "Yarım kaldı" diye bekler.
	 */
	public static void restore(Context ctx) {
		if (restored || active() || (YoldaRadar.ignoreGps && !restoreForTest)) return;
		restored = true;
		YoldaTrip t = YoldaTrip.pending(ctx);
		if ((t == null) || !t.fresh(System.currentTimeMillis()) || !NavFragment.own(ctx)) return;
		YoldaLog.add("Yol tarifi: yarım kalan yolculuk kendiliğinden sürdürülüyor");
		watch(ctx, true);
		restore(ctx.getApplicationContext(), 0);
	}

	@VisibleForTesting
	static boolean restoreForTest;

	@VisibleForTesting
	static void restoreAgainForTest(Context ctx) {
		restored = false;
		restore(ctx);
	}

	private static void restore(Context ctx, int tried) {
		YoldaTrip t = YoldaTrip.pending(ctx); // bu arada bitirilmiş, varılmış ya da başka yola çıkılmış olabilir
		if ((t == null) || (tried > 60)) {
			watch(ctx, false);
			return;
		}
		if (roamAt == 0) { // taze konum bekleniyor
			App.get().getHandler().postDelayed(() -> restore(ctx, tried + 1), 2000);
			return;
		}
		double la = roamLat, lo = roamLon, hd = heading();
		NET.submit(() -> {
			List<YoldaRoute.Plan> l = null;
			try {
				l = YoldaRoute.fetch(ctx, t.dest(), la, lo, hd, 0, t.stops());
			} catch (Throwable ex) {
				YoldaLog.add("Yol tarifi: sürdürülecek yol alınamadı, " + ex.getClass().getSimpleName());
			}
			List<YoldaRoute.Plan> got = l;
			App.get().getHandler().post(() -> {
				if ((got == null) || got.isEmpty()) {
					App.get().getHandler().postDelayed(() -> restore(ctx, tried + 10), 15_000);
					return;
				}
				if (YoldaTrip.pending(ctx) != null) begin(ctx, got.get(0), t.name(), false);
				watch(ctx, false);
			});
		});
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
		boolean was = active() && !there;
		there = kept = false;
		follow = quiet;
		plan = p;
		label = name;
		dest = p.dest();
		at = off = 0;
		speed = 0;
		shown = -1;
		offRoute = false;
		track = new YoldaTrack(p, true);
		redo = 0;
		apart = 0;
		saidStep = null;
		saidLevel = 0;
		done = 0;
		lookSeq++; // önceki yolculuk için sorulanların yanıtı artık geçersiz
		looking = false;
		fixAt = 0;
		routeAt = checkAt = SystemClock.elapsedRealtime();
		offer = null;
		refusedAt = 0;
		late = 0;
		lateAt = 0;
		lostLogged = false;
		App.get().getHandler().removeCallbacks(coast);
		App.get().getHandler().postDelayed(coast, 1000);
		if (!quiet) YoldaTrip.save(ctx, p, name, p.stops());
		YoldaMapsNav.onDestination(name);
		if (!was) watch(ctx, true);
		me.aap.fermata.ui.view.YoldaMap.keep(ctx, p);
		YoldaLog.add((quiet ? "Yol tarifi: Haritalar'daki yolculuk Yolda'da da başladı, " : "Yol tarifi: Yolda başladı, ") + YoldaRoute.dist(p.meters()) + ", " + YoldaRoute.time(p.seconds())
				+ (p.live() ? " (canlı trafik)" : "") + (p.via().isEmpty() ? "" : (", en çok " + p.via()))
				+ (YoldaRoute.avoid(ctx).letters().isEmpty() ? "" : (", kapalı yollar \"" + YoldaRoute.avoid(ctx).letters() + "\"")));
		YoldaRoute.Step n = YoldaRoute.next(p, 0);
		say(ctx, spoken(p.meters()) + ", " + YoldaRoute.time(p.seconds()).replace(" sa ", " saat ").replace(" dk", " dakika")
				+ ". " + ((n != null) && !n.arrive() ? (YoldaRoute.say(n, round(n.at())) + ".") : ""));
		if (n != null) level(n, n.at());
		publish(ctx);
		// yalnız taze konum: önceki yolculuktan kalan yer "yoldaydın, saptın" saydırıyor, otoparkta yol yeniden yeniden hesaplanıyordu
		if (YoldaRadar.hasFix() && !Double.isNaN(YoldaRadar.lat)) fix(ctx, YoldaRadar.lat, YoldaRadar.lon, Math.max(0, YoldaRadar.speed) / 3.6, YoldaRadar.heading);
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
		if (!follow) YoldaTrip.clear();
		boolean was = there;
		there = kept = false;
		plan = slowPlan = null;
		YoldaLimits.clear();
		App.get().getHandler().removeCallbacks(coast);
		offer = null;
		lookSeq++;
		looking = false;
		offRoute = follow = false;
		if (!was) watch(App.get(), false);
	}

	/** Test: konum kesildi say (testlerde konum dışarıdan verilir, kendiliğinden yürümez). */
	@VisibleForTesting
	static boolean blindForTest;
	private static boolean lostLogged;

	/** Konum kesildi (tünel): yer, yolda son hızla tahmin ediliyor. */
	public static boolean lost() {
		return (plan != null) && !there && (fixAt != 0) && !offRoute && (apart == 0) && (speed >= 8) && (SystemClock.uptimeMillis() - fixAt > LOST)
				&& (!YoldaRadar.ignoreGps || blindForTest);
	}

	/** Konumsuz geçen {@code gone} ms sonunda yolun metresi; sıradaki dönüş ({@code turn}) konum gelmeden geçilmez. */
	static double blind(int at, double speed, long gone, int turn) {
		return Math.max(at, Math.min(at + speed * Math.min(gone, BLIND) / 1000, turn - 25));
	}

	/** Güvenilmez konum: yanılma payı büyük ya da yoldan uzaklığını açıklıyor (tünel ağzında sapma sayılıyordu). */
	static boolean weak(double off, float accuracy) {
		return (accuracy > 100) || ((off > OFF) && (accuracy >= off));
	}

	/** Yolun metresi: konum varken ölçülen, tünelde tahmin edilen. */
	private static double pos() {
		YoldaRoute.Plan p = plan;
		if ((p == null) || !lost()) return at;
		YoldaRoute.Step s = YoldaRoute.next(p, at);
		return blind(at, speed, SystemClock.uptimeMillis() - fixAt, (s == null) ? p.meters() : s.at());
	}

	private static final Runnable coast = new Runnable() {
		@Override
		public void run() {
			YoldaRoute.Plan p = plan;
			if (p == null) return;
			App.get().getHandler().postDelayed(this, 1000);
			if (!lost()) return;
			if (!lostLogged) {
				lostLogged = true;
				YoldaLog.add("Yol tarifi: konum kesildi, araç yolda tahminle ilerliyor");
			}
			announce(App.get(), p);
			publish(App.get());
			changed();
		}
	};

	/** Yolun {@code m} metresine kalan yol (m). */
	static int until(int m) {
		return (plan == null) ? 0 : (int) Math.max(0, m - pos());
	}

	/** Kalan yol (m). */
	public static int left() {
		YoldaRoute.Plan p = plan;
		if (there && (p != null)) { // vardı: hedefe kuş uçuşu
			double[] t = YoldaRoute.target(p), e = (t != null) ? t : YoldaRoute.at(p, p.meters());
			return (int) Math.round(YoldaRadarCore.dist(offLat, offLon, e[0], e[1]));
		}
		return (p == null) ? 0 : (int) Math.max(0, p.meters() - pos());
	}

	/** Kalan süre (sn). */
	public static int seconds() {
		YoldaRoute.Plan p = plan;
		return ((p == null) || there) ? 0 : YoldaRoute.seconds(p, (int) pos(), p.meters());
	}

	private static long arriveAt;

	/** Ekranda, uyarıda ve seste aynı varış saati: birkaç saniyelik oynama dakikayı ileri geri değiştirmez. */
	static String arrival() {
		arriveAt = steady(arriveAt, System.currentTimeMillis() + seconds() * 1000L);
		return YoldaRoute.clock(arriveAt);
	}

	/** Yazan varış ile yeni hesap arasında 45 saniyeden az varsa yazan kalır. */
	static long steady(long shown, long now) {
		return (Math.abs(now - shown) < 45_000) ? shown : now;
	}

	/** Yolun kaçıncı metresinde. */
	public static int progress() {
		return (int) pos();
	}

	@Nullable
	public static YoldaRoute.Step next() {
		YoldaRoute.Plan p = plan;
		return (p == null) ? null : YoldaRoute.next(p, (int) pos());
	}

	/** Yoldaki sıradaki radar (yoksa null). */
	@Nullable
	public static YoldaRoute.Cam cam() {
		YoldaRoute.Plan p = plan;
		int at = (int) pos();
		if (p != null) for (YoldaRoute.Cam c : p.cams()) if (c.at() > at) return c;
		return null;
	}

	/** İçinde olunan ortalama hız denetiminin bitmesine kalan metre (yoldaki sıradaki denetim noktası); bilinmiyorsa 0. */
	static int zoneLeft() {
		YoldaRoute.Plan p = plan;
		int at = (int) pos(), in = YoldaRadar.avg.meters();
		if ((p != null) && YoldaRadar.avg.isActive()) for (YoldaRoute.Cam c : p.cams())
			if ((c.cam().kind() == 'a') && (c.at() > at) && (in + c.at() - at >= 1000)) return c.at() - at;
		return 0;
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
		double est = lost() ? pos() : Math.min(p.meters(), at + ((fixAt == 0) ? 0 : speed * Math.min(COAST, now - fixAt) / 1000));
		double dt = Math.min(.5, (now - frameAt) / 1000d);
		frameAt = now;
		if ((shown < 0) || (Math.abs(est - shown) > 250)) shown = est;
		else shown += (est - shown) * Math.min(1, dt * 3);
		if (offRoute || there || (apart > 0)) {
			double[] r = ((roamAt != 0) && (now - roamAt < 10_000)) ? roam(now) : null; // saniyede bir sıçramasın, aksın
			return (r != null) ? new double[]{r[0], r[1], r[2], at, r[4]} : new double[]{offLat, offLon, (offHead >= 0) ? offHead : 0, at, 0};
		}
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

	private static long savedAt;

	/** Yeni konum (hız m/sn, yön -1: bilinmiyor). */
	private static void fix(Context ctx, double la, double lo, double sp, double head) {
		YoldaRoute.Plan p = plan;
		if (p == null) return;
		if (there) {
			offLat = la;
			offLon = lo;
			offHead = head;
			changed();
			return;
		}
		YoldaRoute.Stop halt = pending();
		long now = SystemClock.uptimeMillis();
		double run = (fixAt == 0) ? 0 : Math.max(speed, sp) * Math.min(BLIND, now - fixAt) / 1000;
		int cap = (halt != null) ? halt.at() : Integer.MAX_VALUE;
		if ((fixAt != 0) && !offRoute && (apart == 0) && (speed >= 8) && (now - fixAt < ((accuracy > 100) ? BLIND : 20_000)) && weak(YoldaRoute.track(p, la, lo, -1, at, run, cap).off(), accuracy)) return; // tünelde kaba konum: tahmin sürer
		if (track == null) track = new YoldaTrack(p, true);
		YoldaTrack.Fix f = track.step(la, lo, sp, head, run, cap);
		YoldaRoute.Snap s = f.snap();
		fixAt = now;
		if (lostLogged) {
			lostLogged = false;
			YoldaLog.add("Yol tarifi: konum geri geldi, tahminden " + Math.round(Math.abs(shown - s.at())) + " m ötede");
		}
		speed = (sp < .7) ? 0 : sp;
		if ((halt != null) && reached(halt, YoldaRadarCore.dist(la, lo, halt.lat(), halt.lon()), sp, s.off() <= OFF, s.at())) {
			done++;
			if (!follow) YoldaTrip.save(ctx, p, label, pendings());
			YoldaLog.add("Yol tarifi: durağa varıldı" + ((pending() != null) ? ", sıradaki durağa" : ""));
		}
		apart = (f.state() == YoldaTrack.State.APART) ? (int) Math.round(s.off()) : 0;
		if (apart > 0) {
			off = 0;
			offRoute = false;
			at = s.at();
			offLat = la;
			offLon = lo;
			offHead = head;
			publish(ctx);
			changed();
			return;
		}
		if (f.state() == YoldaTrack.State.OFF) {
			offRoute = true;
			offLat = la;
			offLon = lo;
			offHead = head;
			if (f.reroute()) reroute(ctx, la, lo, f.why());
			publish(ctx);
			changed();
			return;
		}
		off = 0;
		offRoute = false;
		at = s.at();
		YoldaLimits.onRoute(ctx, p, at);
		if (track.steady() > 10) redo = 0;
		if ((p.meters() - at < 30) || ((p.meters() - at < 45) && (speed < 1.5))) { // 80 m kala kırmızı ışıkta duran varmış sayılıyordu
			reach(ctx, p, la, lo, head);
			return;
		}
		if (!follow && (SystemClock.elapsedRealtime() - savedAt > 60_000)) { // uygulama kapanırsa nereden süreceği taze kalsın
			savedAt = SystemClock.elapsedRealtime();
			YoldaTrip.save(ctx, p, label, pendings());
		}
		announce(ctx, p);
		if (dueCheck(SystemClock.elapsedRealtime(), checkAt, (YoldaRoute.slow(p, at) != null) ? CHECK_SLOW : CHECK, left(), follow || busy || looking || (offer != null) || (track.steady() < 5))
				&& YoldaTomTom.isEnabled(ctx) && YoldaTomTom.can(YoldaTomTom.ROUTE)) look(ctx, la, lo, heading(), false);
		publish(ctx);
		changed();
	}

	// ---- trafik ve başka yollar ----

	/** Trafik yeniden sorulsun mu: {@code every} arayla, hedefe 3 km'den çok varken. */
	static boolean dueCheck(long now, long last, long every, int left, boolean busy) {
		return !busy && (left > 3000) && (now - last >= every);
	}

	/** Öneriye değer mi: en az 3 dakika ve yolun yüzde 8'i; geri çevrildiyse 15 dakika ancak 3 dakika daha kazandırırsa. */
	static boolean worth(int gain, int seconds, long sinceRefused, int refusedGain) {
		if (gain < Math.max(180, seconds * .08)) return false;
		return (sinceRefused < 0) || (sinceRefused > QUIET) || (gain >= refusedGain + 180);
	}

	public static boolean suggests(Context ctx) {
		return ctx.getApplicationContext().getSharedPreferences(YoldaStyle.PREFS, Context.MODE_PRIVATE).getBoolean(FASTER, true);
	}

	static void suggest(Context ctx, boolean on) {
		ctx.getApplicationContext().getSharedPreferences(YoldaStyle.PREFS, Context.MODE_PRIVATE).edit().putBoolean(FASTER, on).apply();
	}

	/** Bekleyen öneri (yoksa null). */
	@Nullable
	public static Offer offer() {
		return offer;
	}

	/** Başka yollar aranıyor mu. */
	public static boolean looking() {
		return looking;
	}

	/** Kullanıcı sürerken başka yol istedi. */
	public static void others(Context ctx) {
		double[] m = me();
		if (!active() || looking || busy || (m == null)) return;
		if ((pending() != null) && !(YoldaTomTom.isEnabled(ctx) && YoldaTomTom.can(YoldaTomTom.ROUTE))) { // ücretsiz servisler duraklı yolda seçenek vermiyor
			YoldaStyle.toast(ctx, "Duraklı yolda başka yol için TomTom anahtarı gerekir");
			return;
		}
		aloud = false;
		look(ctx, m[0], m[1], heading(), true);
		changed();
	}

	/** Bir yere uğra: yeni yol hesaplanır, ne kadar uzattığı sorulur ({@link #offer()}). Durak, yolu en az uzatan sıraya girer. */
	public static void addStop(Context ctx, String name, double la, double lo) {
		YoldaRoute.Plan p = plan;
		double[] m = me();
		if (p == null) return;
		if (m == null) {
			YoldaStyle.toast(ctx, "Konum bekleniyor");
			return;
		}
		List<YoldaRoute.Stop> now = pendings();
		if (now.size() >= YoldaRoute.STOPS) {
			YoldaStyle.toast(ctx, "En çok " + YoldaRoute.STOPS + " durak eklenir · önce birini kaldır");
			return;
		}
		YoldaRoute.Stop s = new YoldaRoute.Stop(name, la, lo, 0);
		int n = p.pts().length;
		restop(ctx, YoldaRoute.insert(now, s, m, new double[]{p.pts()[n - 2], p.pts()[n - 1]}), s, "");
	}

	/** Durağı kaldır ({@link #pendings()} sırası). */
	public static void dropStop(Context ctx, int i) {
		List<YoldaRoute.Stop> l = new java.util.ArrayList<>(pendings());
		if (i >= l.size()) return;
		l.remove(i);
		restop(ctx, l, null, "Durak kaldırıldı. ");
	}

	/** Durağı bir öne al. */
	public static void raiseStop(Context ctx, int i) {
		List<YoldaRoute.Stop> l = new java.util.ArrayList<>(pendings());
		if ((i <= 0) || (i >= l.size())) return;
		java.util.Collections.swap(l, i, i - 1);
		restop(ctx, l, null, "Durakların sırası değişti. ");
	}

	/** Kalan durakları en kısa sıraya diz; {@code said} sonucu alır (ana iş parçacığında). */
	static void sortStops(Context ctx, java.util.function.Consumer<String> said) {
		List<YoldaRoute.Stop> now = pendings();
		YoldaRoute.Plan p = plan;
		double[] m = me();
		if ((p == null) || (now.size() < 2)) {
			said.accept("Sıralamak için en az iki durak olmalı");
			return;
		}
		if (m == null) {
			said.accept("Konum bekleniyor");
			return;
		}
		double hd = heading();
		int n = p.pts().length;
		double[] to = {p.pts()[n - 2], p.pts()[n - 1]};
		Context app = ctx.getApplicationContext();
		YoldaRoute.Avoid av = YoldaRoute.avoid(ctx);
		NET.submit(() -> {
			YoldaStopOrder.Found f = YoldaStopOrder.find(m, hd, av, now, to);
			App.get().getHandler().post(() -> {
				if (!active() || !now.equals(pendings())) return; // bu arada durak geçildi ya da değişti
				if ((f != null) && !f.stops().equals(now)) restop(app, f.stops(), null, "");
				said.accept(YoldaStopOrder.say(f));
			});
		});
	}

	/** Süren istek: yenisi gelince eskisinin yanıtı atılır. */
	private static int lookSeq;

	private static void restop(Context ctx, List<YoldaRoute.Stop> via, @Nullable YoldaRoute.Stop added, String lead) {
		YoldaRoute.Plan old = plan;
		double[] m = me();
		if ((old == null) || (m == null)) return;
		int sq = ++lookSeq;
		double hd = heading();
		looking = true;
		offer = null;
		int n = old.pts().length;
		String to = String.format(java.util.Locale.ROOT, "%.6f,%.6f", old.pts()[n - 2], old.pts()[n - 1]);
		Context app = ctx.getApplicationContext();
		NET.submit(() -> {
			YoldaRoute.Plan p = null;
			try {
				p = YoldaRoute.fetch(app, to, m[0], m[1], hd, 0, via).get(0);
			} catch (Throwable ex) {
				YoldaLog.add("Yol tarifi: duraklı yol alınamadı, " + ex.getClass().getSimpleName());
			}
			YoldaRoute.Plan res = p;
			App.get().getHandler().post(() -> {
				if (sq != lookSeq) return;
				looking = false;
				if (active()) restopped(app, res, via.size(), added, lead);
				changed();
			});
		});
		changed();
	}

	/** Durakları değişen yol geldi (ana iş parçacığında): eklenen durak sorulur, kaldırılan ya da yeri değişen hemen uygulanır. */
	@VisibleForTesting
	static void restopped(Context ctx, @Nullable YoldaRoute.Plan p, int stops, @Nullable YoldaRoute.Stop added, String lead) {
		if ((p == null) || (p.stops().size() < stops)) {
			YoldaStyle.toast(ctx, "Yol alınamadı · internetini kontrol et");
			return;
		}
		checkAt = SystemClock.elapsedRealtime();
		if (added == null) {
			YoldaLog.add("Yol tarifi: duraklar değişti, " + stops + " durak");
			change(ctx, p, lead);
			return;
		}
		YoldaRoute.Stop in = p.stops().get(0);
		for (YoldaRoute.Stop s : p.stops()) if ((s.lat() == added.lat()) && (s.lon() == added.lon())) in = s;
		Offer o = offer = new Offer(p, seconds() - p.seconds(), true, in);
		say(ctx, in.name() + ". " + NavFragment.longer(o.gain()).replace(" sa ", " saat ").replace(" dk", " dakika") + ". Eklemek için ekle de ya da ekrana dokun.");
		App.get().getHandler().postDelayed(() -> {
			if (offer == o) refuse();
		}, OFFER);
	}

	private static void look(Context ctx, double la, double lo, double head, boolean asked) {
		YoldaRoute.Plan old = plan;
		if (old == null) return;
		checkAt = SystemClock.elapsedRealtime();
		looking = true;
		int sq = ++lookSeq, passed = done;
		int from = at, was = seconds(), n = old.pts().length;
		String to = String.format(java.util.Locale.ROOT, "%.6f,%.6f", old.pts()[n - 2], old.pts()[n - 1]);
		Context app = ctx.getApplicationContext();
		List<YoldaRoute.Stop> via = pendings();
		NET.submit(() -> {
			List<YoldaRoute.Plan> l = null;
			int cur = -1;
			try {
				l = YoldaRoute.fetch(app, to, la, lo, head, 2, via);
				cur = current(old, from, l);
			} catch (Throwable ex) {
				YoldaLog.add("Yol tarifi: trafik sorulamadı, " + ex.getClass().getSimpleName());
			}
			List<YoldaRoute.Plan> res = l;
			int c = cur;
			App.get().getHandler().post(() -> {
				if (sq != lookSeq) return;
				looking = false;
				if ((plan == old) && !offRoute && (done == passed)) found(app, res, c, was, asked);
				changed();
			});
		});
	}

	/** Seçeneklerden hangisi sürülen yol (yoksa -1). */
	static int current(YoldaRoute.Plan old, int from, List<YoldaRoute.Plan> l) {
		int best = -1;
		double max = .95;
		for (int i = 0; i < l.size(); i++) {
			double s = YoldaRoute.same(old, from, l.get(i));
			if ((s < max) || !YoldaRoute.ahead(old, from, l.get(i))) continue; // %85'i aynı olan yol sorulmadan yerine geçiyordu
			max = s;
			best = i;
		}
		return best;
	}

	/** Yanıt geldi: sürülen yol tazelenir, gerekirse başka yol önerilir (ana iş parçacığında). */
	@VisibleForTesting
	static void found(Context ctx, @Nullable List<YoldaRoute.Plan> l, int cur, int was, boolean asked) {
		YoldaRoute.Plan now = null, best = null;
		if (l != null) for (int i = 0; i < l.size(); i++) {
			YoldaRoute.Plan p = l.get(i);
			if (i == cur) now = p;
			else if ((best == null) || (p.seconds() < best.seconds())) best = p;
		}
		int secs = (now != null) ? now.seconds() : was;
		if ((now != null) && now.live()) {
			refresh(now);
			late = lateBy(late, was, secs);
		}
		if (best == null) {
			if (!asked) tellLate(ctx, secs);
			String none = (l == null) ? "Başka yol sorulamadı · internetini kontrol et" : "Buradan başka uygun yol yok";
			if (asked) YoldaStyle.toast(ctx, none);
			if (asked && aloud) YoldaSpeak.sayAlways(ctx, none.replace(" · ", ", "));
			aloud = false;
			return;
		}
		int gain = secs - best.seconds();
		long since = (refusedAt == 0) ? -1 : (SystemClock.elapsedRealtime() - refusedAt);
		boolean shut = (now != null) && best.live() && YoldaRoute.closed(now, 0) && !YoldaRoute.closed(best, 0) && ((since < 0) || (since > QUIET)); // kapalı yola girilmesin: süre farkına bakılmaz
		if (!asked && !shut && (!best.live() || !suggests(ctx) || !worth(gain, secs, since, refusedGain))) {
			if (gain < 180) tellLate(ctx, secs); // geri çevrilen hızlı yol dururken "daha hızlı yol yok" denmez
			return;
		}
		Offer o = offer = new Offer(best, gain, asked, null);
		YoldaLog.add("Yol tarifi: başka yol " + (asked ? "gösterildi, " : "önerildi, ") + (gain / 60) + " dk fark, " + best.via());
		if (asked && aloud) YoldaSpeak.sayAlways(ctx, offered(gain, best.paid()));
		aloud = false;
		if (!asked && shut) say(ctx, "Önünde kapalı yol var. Başka bir yol buldum. Geçmek için ekrana dokun ya da yola geç de.");
		else if (!asked) say(ctx, "Trafik yoğun. " + Math.round(gain / 60f) + " dakika daha hızlı bir yol var"
				+ (best.paid() ? ", ücretli" : "") + ". Geçmek için ekrana dokun ya da yola geç de.");
		App.get().getHandler().postDelayed(() -> {
			if (offer == o) refuse();
		}, OFFER);
	}

	/** Yola çıkalı (ya da son söylenenden beri) trafiğin eklediği süre (sn). */
	private static int late;

	/** Gecikme ne zaman söylendi: varış saati bir süre sarı kalır, yazıyı kaçıran da görür. */
	private static long lateAt;

	static boolean delayed() {
		return (lateAt != 0) && (SystemClock.elapsedRealtime() - lateAt < 5 * 60_000L);
	}

	/** Trafik yoklaması süreyi ne kadar değiştirdi: azalma birikeni eritir, yolda geçen süre sayılmaz. */
	static int lateBy(int late, int was, int secs) {
		return Math.max(0, late + secs - was);
	}

	/** Haber vermeye değer gecikme: en az 5 dakika ve kalan yolun onda biri. */
	static boolean lateWorth(int late, int secs) {
		return (late >= 300) && (late >= secs / 10);
	}

	/** Daha iyi yol yok ama trafik arttı: varış saati sessizce kayıyordu, sorulmadan bir kez söylenir. */
	private static void tellLate(Context ctx, int secs) {
		if (follow || there || !lateWorth(late, secs)) return;
		int m = Math.round(late / 60f);
		late = 0;
		lateAt = SystemClock.elapsedRealtime();
		String at = arrival();
		YoldaLog.add("Yol tarifi: trafik varışı " + m + " dk geciktirdi, " + at);
		YoldaStyle.toast(ctx, "Trafik arttı · varış " + m + " dk geç, " + at);
		YoldaRoute.Step s = next();
		if ((s == null) || (s.at() - progress() > 400)) say(ctx, "Trafik arttı. Varışın " + m + " dakika gecikti, " + at + ". Daha hızlı bir yol yok."); // dönüş yakınken sözü kesmez
	}

	/** Aynı yolun taze süresi ve trafiği: ses ve ekran bölünmeden yerine geçer. */
	private static void refresh(YoldaRoute.Plan p) {
		double[] m = me();
		plan = p;
		at = place(p, m);
		track = new YoldaTrack(p, false);
		track.at(at);
		off = 0;
		shown = -1;
		YoldaRoute.Step s = YoldaRoute.next(p, at);
		if (s != null) level(s, s.at() - at);
	}

	/** Yeni gelen yolda bulunulan metre; durak önündeyse duraktan öncesi. */
	private static int place(YoldaRoute.Plan p, @Nullable double[] m) {
		done = 0;
		if (m == null) return 0;
		return YoldaRoute.track(p, m[0], m[1], heading(), -1, 0, (p.stop() != null) ? p.stop().at() : Integer.MAX_VALUE).at();
	}

	/** Önerilen yola geç. */
	public static void accept(Context ctx) {
		Offer o = offer;
		if (o == null) return;
		offer = null;
		YoldaLog.add(o.stop() ? "Yol tarifi: durak eklendi" : "Yol tarifi: önerilen yola geçildi");
		change(ctx, o.plan(), o.stop() ? "Durak eklendi. " : "Yeni yol. ");
		changed();
	}

	/** Bu yolda kal. */
	public static void refuse() {
		Offer o = offer;
		if (o == null) return;
		offer = null;
		if (!o.asked()) {
			refusedAt = SystemClock.elapsedRealtime();
			refusedGain = o.gain();
		}
		changed();
	}

	/** Sürerken başka yola geç: konum yeniden oturur, ilk dönüş söylenir. */
	private static void change(Context ctx, YoldaRoute.Plan p, String lead) {
		double[] m = me();
		revive();
		plan = p;
		at = place(p, m);
		off = 0;
		shown = -1;
		fixAt = 0;
		offRoute = false;
		track = new YoldaTrack(p, speed < 5); // sürerken gelen yol: "önce yola çık" denmez, uzaksa hemen yeniden hesaplanır
		apart = 0;
		late = 0;
		lateAt = 0;
		saidStep = null;
		routeAt = SystemClock.elapsedRealtime();
		YoldaRoute.Step s = YoldaRoute.next(p, at);
		say(ctx, lead + ((s != null) ? YoldaRoute.say(s, round(s.at() - at)) : ""));
		if (s != null) level(s, s.at() - at);
		if (!follow) YoldaTrip.save(ctx, p, label, pendings());
		publish(ctx);
	}

	/** Yola daha çıkılmadıysa en yakın geçiş (m); yoldaysa, çok uzaksa ya da yeniden uzaklaşıyorsa 0 (sapma sayılır). */
	static double gap(double was, double off) {
		if (was < 0) return ((off > OFF) && (off < 400)) ? off : 0;
		if ((was == 0) || (off <= OFF) || (off > was + 60)) return 0;
		return Math.min(was, off);
	}

	/** Yola çıkmaya kalan (m, kuş uçuşu); 0: zaten yolda. */
	public static int apart() {
		return (plan == null) ? 0 : apart;
	}

	/** Aracın gittiği yön; duruyorsa durmadan önceki. Beş dakikadır yürümediyse bilinmez (-1). */
	static double heading() {
		return ((movedAt == 0) || (SystemClock.uptimeMillis() - movedAt > 5 * 60_000L)) ? -1 : roamHead;
	}

	private static long movedAt;

	private static void reroute(Context ctx, double la, double lo, String why) {
		double head = heading();
		long now = SystemClock.elapsedRealtime();
		YoldaRoute.Plan old = plan;
		if (busy || (old == null) || (now - routeAt < YoldaTrack.again(redo))) return;
		routeAt = now;
		busy = true;
		redo++;
		YoldaLog.add("Yol tarifi: yoldan çıkıldı, yeniden hesaplanıyor (" + why + ", hız " + Math.round(speed * 3.6) + ", konum payı " + Math.round(accuracy) + " m, "
				+ redo + ". deneme)");
		Context app = ctx.getApplicationContext();
		int n = old.pts().length;
		String to = String.format(java.util.Locale.ROOT, "%.6f,%.6f", old.pts()[n - 2], old.pts()[n - 1]);
		List<YoldaRoute.Stop> via = pendings();
		AGAIN_NET.submit(() -> {
			List<YoldaRoute.Plan> l = null;
			try {
				l = YoldaRoute.fetch(app, to, la, lo, head, 0, via);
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
				offer = null;
				checkAt = SystemClock.elapsedRealtime();
				change(app, p, "Yeni yol. ");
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
		boolean lost = lost();
		int at = (int) pos();
		YoldaRoute.Step s = YoldaRoute.next(p, at);
		if (s == null) return;
		if (!lost && warnSlow(ctx, p, s.at() - at)) return;
		int m = s.at() - at, lv = level(m, speed);
		if (s != saidStep) {
			saidStep = s;
			saidLevel = 0;
		}
		if (lost) lv = Math.min(lv, 2); // yer tahmini: "şimdi dön" denmez
		if (lv <= saidLevel) return;
		saidLevel = lv;
		if (s.arrive() && (lv == 3)) return; // varınca söylenir
		String side = s.arrive() ? YoldaRoute.side(p) : "";
		say(ctx, (lost ? "Yaklaşık " : "") + YoldaRoute.say(s, (lv == 3) ? 0 : round(m)) + (side.isEmpty() ? "" : (", " + side)) + ((lv >= 2) ? YoldaRoute.then(p, s, speed) : ""));
	}

	private static long slowSaidAt;
	private static int slowSaid;

	/** Öndeki yoğunluğu bir kez söyler: 300 m - 2 km kala, dönüş yakın değilken; yol yenilense de 4 dakika yinelemez. */
	private static boolean warnSlow(Context ctx, YoldaRoute.Plan p, int turn) {
		YoldaRoute.Slow z = YoldaRoute.slow(p, at);
		if ((z == null) || !warns(z, at, turn)) return false;
		long now = SystemClock.elapsedRealtime();
		if ((slowSaidAt != 0) && ((now - slowSaidAt < 4 * 60_000L) || ((slowPlan == p) && (z.from() < slowSaid)))) return false;
		slowSaidAt = now;
		slowSaid = z.to();
		slowPlan = p;
		say(ctx, spoken(z.from() - at) + " sonra " + z.name() + ((z.delay() >= 60) ? (", yaklaşık " + Math.round(z.delay() / 60f) + " dakika") : ""));
		return true;
	}

	@Nullable
	private static YoldaRoute.Plan slowPlan;

	static boolean warns(YoldaRoute.Slow z, int at, int turn) {
		int m = z.from() - at;
		return (m >= 300) && (m <= 2000) && (turn > 400) && ((z.delay() >= 120) || !z.why().isEmpty());
	}

	/** Söylenecek mesafe: 50 m'nin katı, 1 km üstü olduğu gibi. */
	/** Başka yol sesle istendi: sonuç da söylenir. */
	private static boolean aloud;

	/** Yoldayken verilen sesli komut ({@link YoldaIntents.Kind#NAV_DO}); dönen cümle söylenir. */
	static String act(Context ctx, String what) {
		switch (what) {
			case "mute", "unmute" -> {
				mute(ctx, "mute".equals(what));
				changed();
				return "mute".equals(what) ? "Dönüşleri söylemeyi kapattım, ekranda gösteriyorum" : "Dönüşleri yine söyleyeceğim";
			}
			case "stop" -> {
				if (active()) {
					if (following()) YoldaMapsSync.userStopped();
					stop();
					return "Yol tarifi bitti";
				}
				if (YoldaMapsNav.guide() == null) return "Şu an yol tarifi yok";
				return YoldaMapsNav.exit() ? "Google Haritalar'daki yol tarifi bitti" : "Google Haritalar'daki yol tarifini oradan kapatabilirsin";
			}
		}
		if (!active()) return (YoldaMapsNav.guide() != null) ? "Yolu Google Haritalar gösteriyor, onu oradan değiştirebilirsin" : "Şu an yol tarifi yok";
		Offer o = offer;
		switch (what) {
			case "accept" -> {
				if (o == null) return "Önerilen bir yol yok. Başka yol var mı diye sorabilirsin";
				accept(ctx);
				return (o.stop() ? "Durağı ekledim. " : "Yeni yola geçtim. ") + tell("next");
			}
			case "refuse" -> {
				refuse();
				return ((o != null) && o.stop()) ? "Durağı eklemedim" : "Bu yolda devam ediyoruz";
			}
		}
		if (looking || busy) return "Yol aranıyor, birazdan söyleyeceğim";
		if ("skip".equals(what)) {
			YoldaRoute.Stop s = pending();
			if (s == null) return "Önünde durak yok";
			if (me() == null) return "Konum bekleniyor";
			dropStop(ctx, 0);
			return s.name() + " durağını atlıyorum";
		}
		if (me() == null) return "Konum bekleniyor";
		others(ctx);
		aloud = looking;
		if (looking) return "Başka yol arıyorum";
		return "Duraklı yolda başka yol için TomTom anahtarı gerekir";
	}

	/** Bulunan seçenek yolun sesli anlatımı. */
	static String offered(int gain, boolean paid) {
		int m = Math.round(Math.abs(gain) / 60f);
		return "Başka yol buldum, " + ((m == 0) ? "süresi aynı" : (m + " dakika daha " + ((gain > 0) ? "kısa" : "uzun"))) + (paid ? ", ücretli" : "") + ". Geçmek için yola geç de.";
	}

	/** Yoldayken sorulan sorunun yanıtı ({@link YoldaIntents.Kind#NAV_ASK}); Google Haritalar yol gösteriyorsa onun bildirdikleriyle. */
	static String tell(String what) {
		if ("avg".equals(what)) {
			YoldaDriveCore.AvgSpeed v = YoldaRadar.avg;
			return YoldaDriveCore.averageText(v.isActive(), v.meters(), v.average(), (v.limit() > 0) ? v.limit() : YoldaRadar.limit, zoneLeft());
		}
		YoldaRoute.Plan p = plan;
		if ((p != null) && !there && "cams".equals(what)) return YoldaRoute.tellCams(p, (int) pos());
		if ((p != null) && !there && "stop".equals(what)) return YoldaRoute.tellStops(p, (int) pos(), pendings());
		if (p != null) return there ? (YoldaRoute.arrived(p) + ".") : YoldaRoute.tell(what, p, (int) pos(), pending()).replaceFirst("Varış \\d\\d:\\d\\d$", "Varış " + arrival());
		YoldaMapsNav.Guide g = YoldaMapsNav.guide();
		if (g == null) return "Şu an yol tarifi yok";
		if ("next".equals(what)) return YoldaRoute.words((g.dist().isEmpty() ? "" : (g.dist() + " sonra ")) + g.street());
		if ("eta".equals(what) && (g.eta() != null) && !g.eta().isEmpty()) return YoldaRoute.words(g.eta().replace(" · ", ", "));
		return "Yolu Google Haritalar gösteriyor, bu bilgi onda";
	}

	static int round(int m) {
		return (m >= 1000) ? m : Math.max(50, Math.round(m / 50f) * 50);
	}

	static String spoken(int m) {
		return (m < 1000) ? (round(m) + " metre") : (String.format(new java.util.Locale("tr"), (m < 10_000) ? "%.1f" : "%.0f", m / 1000f)
				.replace(",0", "").replace(",", " virgül ") + " kilometre");
	}

	private static void say(Context ctx, String s) {
		if (!follow && !muted(ctx)) YoldaSpeak.sayAlways(ctx, s.trim());
	}

	private static void publish(Context ctx) {
		YoldaRoute.Plan p = plan;
		YoldaRoute.Step s = next();
		if ((p == null) || there) return;
		int m = (s == null) ? left() : (s.at() - (int) pos());
		String what = offRoute ? "Yol yeniden hesaplanıyor" : (apart > 0) ? ("Yola çık, " + YoldaRoute.dist(apart)) : (s == null) ? label
				: s.arrive() ? ("Hedef: " + label) : (YoldaRoute.verb(s) + (s.road().isEmpty() ? "" : (" · " + s.road())));
		YoldaMapsNav.own(YoldaRoute.dist(m), m, what, YoldaRoute.time(seconds()) + " · " + YoldaRoute.dist(left()) + " · varış "
				+ arrival(), (s == null) ? null : YoldaTurn.bitmap(ctx, s));
	}

	// ---- konum ----

	/** Konum dinlensin (navigasyon ekranı açıkken ve tarif sürerken; sayılır). */
	@SuppressLint("MissingPermission")
	public static void watch(Context ctx, boolean on) {
		watchers = Math.max(0, watchers + (on ? 1 : -1));
		if (on) awakeAt = SystemClock.uptimeMillis();
		resting = on ? false : resting;
		listen(ctx);
	}

	/** Park edilmiş: tarif durur ama GPS kapanır. */
	private static boolean resting;
	private static long awakeAt;
	private static final long PARKED = 10 * 60_000L;

	/** Tarif sürerken GPS bırakılsın mı: araç yok, Yolda ekranda değil ve on dakikadır yürümedi. */
	static boolean sleeps(boolean car, boolean visible, boolean moving, boolean peeking, long still) {
		return !car && !visible && !moving && !peeking && (still > PARKED);
	}

	/** Konum dinleniyor mu. */
	static boolean holding() {
		return lm != null;
	}

	/** Ekran, araç ya da hareket değişti (dakikada bir de bakılır): GPS gerekiyor mu. */
	static void rest() {
		if (watchers == 0) return;
		boolean r = sleeps(YoldaCar.isConnected(), YoldaWake.shown(), YoldaRadar.moving(), peeking,
				SystemClock.uptimeMillis() - Math.max(movedAt, awakeAt));
		if (r == resting) return;
		resting = r;
		YoldaLog.add(r ? "Yol tarifi: park edildi, GPS dinleniyor (tarif duruyor)" : "Yol tarifi: GPS yeniden açıldı");
		listen(App.get());
	}

	@SuppressLint("MissingPermission")
	private static void listen(Context ctx) {
		boolean on = (watchers > 0) && !resting;
		try {
			if (on && (lm == null) && YoldaRadar.hasPermission(ctx)) {
				LocationManager l = (LocationManager) ctx.getApplicationContext().getSystemService(Context.LOCATION_SERVICE);
				if (l == null) return;
				l.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000, 0, GPS, Looper.getMainLooper());
				lm = l;
				if (l.getProviders(true).contains(LocationManager.NETWORK_PROVIDER)) // kapalı yerde GPS gelmez: kaba da olsa bugünkü yer
					l.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 10_000, 0, COARSE, Looper.getMainLooper());
				catchUp(ctx);
			} else if (!on && (lm != null)) {
				lm.removeUpdates(GPS);
				lm.removeUpdates(COARSE);
				lm = null;
			}
		} catch (Throwable ex) {
			YoldaLog.add("Yol tarifi: konum dinlenemedi, " + ex.getClass().getSimpleName());
		}
	}

	/** Son konumdaki hız (km/s); 10 sn'dir konum yoksa -1. */
	static int kmh() {
		return ((roamAt == 0) || (SystemClock.uptimeMillis() - roamAt > 10_000)) ? -1 : (int) Math.round(roamSpeed * 3.6);
	}

	/** Son bilinen yer (radar kapalı olsa da). */
	private static double lat = Double.NaN, lon = Double.NaN, head = -1;

	private static float accuracy;

	/** Konumun yanılma payı (m); bilinmiyorsa 0. */
	public static float accuracy() {
		return fromRadar() ? YoldaRadar.placeAcc : accuracy;
	}

	/** {enlem, boylam, yön}; bilinmiyorsa null. */
	@Nullable
	public static double[] me() {
		if (fromRadar()) return new double[]{YoldaRadar.lat, YoldaRadar.lon, YoldaRadar.heading};
		return Double.isNaN(lat) ? null : new double[]{lat, lon, head};
	}

	/** Radarın dinlediği yer bizimkinden yeni mi (ya da tek bilinen o mu). */
	private static boolean fromRadar() {
		return !Double.isNaN(YoldaRadar.lat) && (Double.isNaN(lat) || newer(YoldaRadar.placeAt, latAt));
	}

	/** Son bilinen yerin öğrenildiği an (elapsedRealtime). */
	private static long latAt;
	private static final long OLD = 2 * 60_000L;

	/** {@code a} anındaki konum {@code b} anındakinden belirgin yeni mi. */
	static boolean newer(long a, long b) {
		return a - b > 20_000;
	}

	/**
	 * Bilinen yer eskimiş mi. Navigasyon sayfası kapalıyken konumu dinlemez, açılınca saatler önceki yeri "buradasın"
	 * sayıyordu: benzinlik listesinde 4 km yazan yere harita, konum gelince 17 km yol çiziyordu (kullanıcı, 30 Ara).
	 */
	static boolean old() {
		return !YoldaRadar.ignoreGps && (SystemClock.elapsedRealtime() - Math.max(latAt, YoldaRadar.placeAt) > OLD);
	}

	/** Yer kabaca biliniyor (baz istasyonu) ya da yarım dakikadan eski: tam konum gelince hesap yenilensin. */
	static boolean rough() {
		return !YoldaRadar.ignoreGps && ((accuracy() > 150) || (SystemClock.elapsedRealtime() - Math.max(latAt, YoldaRadar.placeAt) > 30_000));
	}

	/** Telefonun bildiği en yeni yer; bizimki daha yeniyse o. Bilinmiyorsa null. */
	@Nullable
	static double[] here(Context ctx) {
		catchUp(ctx);
		return me();
	}

	/** Telefonun son bildiği konum bizimkinden yeniyse alınır. */
	@SuppressLint("MissingPermission")
	private static void catchUp(Context ctx) {
		if ((YoldaRadar.ignoreGps && !Double.isNaN(lat)) || !YoldaRadar.hasPermission(ctx)) return;
		try {
			LocationManager l = (LocationManager) ctx.getApplicationContext().getSystemService(Context.LOCATION_SERVICE);
			if (l == null) return;
			Location last = null;
			for (String pr : l.getProviders(true)) {
				Location x = l.getLastKnownLocation(pr);
				if ((x != null) && ((last == null) || (x.getElapsedRealtimeNanos() > last.getElapsedRealtimeNanos()))) last = x;
			}
			if (last == null) return;
			long at = last.getElapsedRealtimeNanos() / 1_000_000;
			if (!Double.isNaN(lat) && !newer(at, Math.max(latAt, YoldaRadar.placeAt))) return;
			seen(last.getLatitude(), last.getLongitude(), -1);
			latAt = at;
			accuracy = last.hasAccuracy() ? last.getAccuracy() : 0;
		} catch (Throwable ex) {
			YoldaLog.add("Son konum okunamadı, " + ex.getClass().getSimpleName());
		}
	}

	/** Yer eskimişse en çok 20 sn dinlenir; 300 metreden fazla değiştiyse {@code moved} çalışır (listeler yenilensin). */
	static void refresh(Context ctx, Runnable moved) {
		double[] was = here(ctx);
		if (!old()) return;
		Context app = ctx.getApplicationContext();
		watch(app, true);
		boolean[] done = new boolean[1];
		Runnable[] l = new Runnable[1];
		l[0] = () -> {
			if (done[0]) return;
			done[0] = true;
			App.get().getHandler().post(() -> removeListener(l[0]));
			watch(app, false);
			double[] now = me();
			if ((now != null) && ((was == null) || (YoldaRadarCore.dist(was[0], was[1], now[0], now[1]) > 300))) moved.run();
		};
		Runnable fix = l[0];
		l[0] = () -> {
			if (!old()) fix.run();
		};
		addListener(l[0]);
		App.get().getHandler().postDelayed(fix, 20_000);
	}

	private static void seen(double la, double lo, double hd) {
		lat = la;
		lon = lo;
		latAt = SystemClock.elapsedRealtime();
		if (hd >= 0) head = hd;
	}

	/** Baz istasyonu / Wi-Fi konumu: yalnız GPS yarım dakikadır susuyorsa. */
	private static final LocationListener COARSE = new LocationListener() {
		@Override
		public void onLocationChanged(Location l) {
			if (YoldaRadar.ignoreGps || (SystemClock.elapsedRealtime() - Math.max(latAt, YoldaRadar.placeAt) < 30_000)) return;
			if (l.hasAccuracy() && (l.getAccuracy() > 1000)) { // çok kaba: yalnız eskimiş yer kesinlikle yanlışsa
				double[] k = me();
				if ((k != null) && !(old() && YoldaRadar.left(YoldaRadarCore.dist(k[0], k[1], l.getLatitude(), l.getLongitude()), l.getAccuracy()))) return;
			}
			seen(l.getLatitude(), l.getLongitude(), -1);
			accuracy = l.hasAccuracy() ? l.getAccuracy() : 500;
			changed();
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

	private static final LocationListener GPS = new LocationListener() {
		@Override
		public void onLocationChanged(Location l) {
			if (YoldaRadar.ignoreGps) return;
			accuracy = l.hasAccuracy() ? l.getAccuracy() : 0;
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
		if ((hd >= 0) && (sp >= YoldaTrack.MOVING)) movedAt = SystemClock.uptimeMillis();
		roamAt = SystemClock.uptimeMillis();
		if (active()) fix(ctx, la, lo, sp, hd);
		else changed();
	}

	@VisibleForTesting
	public static void forget() {
		stop();
		lat = lon = Double.NaN;
		latAt = 0;
		head = roamHead = -1;
		movedAt = 0;
		accuracy = 0;
		roamAt = 0;
		roam = null;
	}
}
