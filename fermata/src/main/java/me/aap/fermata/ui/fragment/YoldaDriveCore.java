package me.aap.fermata.ui.fragment;

import java.util.ArrayList;
import java.util.List;

/**
 * Sürüş yardımcılarının cihaz gerektirmeyen hesabı (birim testli): ortalama hız koridoru, yorgunluk
 * hatırlatıcısı, okul / hastane bölgesi, yol üstündeki mola yerleri.
 */
public final class YoldaDriveCore {
	private YoldaDriveCore() {
	}

	// ---- ortalama hız koridoru ----

	/**
	 * Ortalama hız denetimi noktasından (kind 'a') geçince koridor başlar: gidilen yol / geçen süre. Bir sonraki
	 * denetim noktasında (en az 1 km sonra) ya da 60 km'de biter. OSM'de koridorlar yalnız giriş / çıkış
	 * noktası olarak var: ikisi eşlenmiyor, sıradaki noktada biter.
	 */
	public static final class AvgSpeed {
		private boolean active;
		private long startCam, startMs, lastMs, endCam = Long.MIN_VALUE;
		private double meters, lastLat = Double.NaN, lastLon;
		private int limit;
		private int lastResult = -1;

		/**
		 * @param passed bu konumda 40 m içinden geçilen ortalama hız noktası (yoksa null)
		 * @return true koridor bu adımda bittiyse ({@link #lastResult()} ortalama)
		 */
		public boolean update(double lat, double lon, long nowMs, YoldaRadarCore.Cam passed) {
			boolean ended = false;
			if (active && !Double.isNaN(lastLat)) {
				double d = YoldaRadarCore.dist(lastLat, lastLon, lat, lon);
				if (d < 500) meters += d; // GPS sıçraması sayılmaz
			}
			lastLat = lat;
			lastLon = lon;
			lastMs = nowMs;
			if (passed != null && passed.kind() == 'a') {
				if (!active) {
					if (passed.id() != endCam) start(passed, nowMs); // çıkış noktası yeni koridor başlatmasın
				} else if ((passed.id() != startCam) && (meters >= 1000)) {
					lastResult = average();
					active = false;
					endCam = passed.id();
					ended = true;
				}
			}
			if (active && (meters > 60_000)) {
				lastResult = average();
				active = false;
				ended = true;
			}
			return ended;
		}

		private void start(YoldaRadarCore.Cam c, long nowMs) {
			active = true;
			startCam = c.id();
			startMs = nowMs;
			meters = 0;
			limit = c.limit();
		}

		public boolean isActive() {
			return active;
		}

		/** Şu ana kadarki ortalama km/s (en az 200 m ve 10 sn sonra; öncesinde -1). */
		public int average() {
			long ms = lastMs - startMs;
			if (!active && (lastResult >= 0)) return lastResult;
			if ((meters < 200) || (ms < 10_000)) return -1;
			return (int) Math.round(meters / (ms / 1000d) * 3.6);
		}

		public int meters() {
			return (int) Math.round(meters);
		}

		public int limit() {
			return limit;
		}

		public int lastResult() {
			return lastResult;
		}

		public void cancel() {
			active = false;
		}
	}

	/**
	 * Ortalama sınırın üstündeyken denetimin kalanında hangi hızla gidilirse sınıra inilir (beşin katına yuvarlanır).
	 * Sınırın yarısından çok yavaş gitmek gerekiyorsa söylenmez (yolda tehlikeli): -1.
	 */
	static int pace(int meters, int average, int limit, int left) {
		if ((left <= 0) || (meters <= 0) || (limit <= 0) || (average <= limit)) return -1;
		double hours = (meters + left) / 1000d / limit - meters / 1000d / average;
		if (hours <= 0) return -1;
		int v = (int) (left / 1000d / hours) / 5 * 5;
		return (v >= Math.max(30, limit * .65)) ? v : -1;
	}

	/** "Ortalamam kaç" yanıtı; {@code left}: denetimin bitmesine kalan metre, bilinmiyorsa 0. */
	static String averageText(boolean active, int meters, int average, int limit, int left) {
		if (!active) return "Şu an ortalama hız denetiminde değilsin";
		String end = (left > 0) ? (". Denetimin bitmesine yaklaşık " + YoldaGuide.spoken(left)) : "";
		if (average < 0) return "Denetim yeni başladı, ortalaman birazdan belli olur" + ((limit > 0) ? (". Sınır " + limit) : "") + end;
		if (limit <= 0) return "Ortalaman " + average + ", sınırı bilmiyorum" + end;
		int v = pace(meters, average, limit, left);
		return "Ortalaman " + average + ", sınır " + limit + end + ((average <= limit) ? "" : (v > 0) ? (". " + v + " ile gidersen sınıra inersin") : ". Yavaşla");
	}

	// ---- yorgunluk ----

	/**
	 * Kesintisiz sürüş süresi: 15 km/s üstü sürüş sayılır; 10 dakika duran (5 km/s altı) mola vermiş sayılır.
	 * İlk hatırlatma 2 saatte, sonra her 30 dakikada.
	 */
	public static final class Fatigue {
		public static final long FIRST = 2 * 3600_000L, EVERY = 30 * 60_000L, BREAK = 10 * 60_000L;
		private long drivingMs, stoppedSince = -1, lastMs = -1, nextAt = FIRST;

		/** @return hatırlatma zamanı geldiyse true. */
		public boolean update(long nowMs, int speedKmh) {
			long dt = (lastMs < 0) ? 0 : Math.min(nowMs - lastMs, 60_000); // uzun boşluk (uygulama kapalı) sayılmaz
			lastMs = nowMs;
			if (speedKmh >= 15) {
				drivingMs += dt;
				stoppedSince = -1;
			} else if (speedKmh >= 0 && speedKmh < 5) {
				if (stoppedSince < 0) stoppedSince = nowMs;
				if (nowMs - stoppedSince >= BREAK) {
					drivingMs = 0;
					nextAt = FIRST;
				}
			}
			if (drivingMs >= nextAt) {
				nextAt = drivingMs + EVERY;
				return true;
			}
			return false;
		}

		public long drivingMs() {
			return drivingMs;
		}
	}

	/** "2 saat 15 dakika" */
	public static String duration(long ms) {
		long min = Math.round(ms / 60_000d); // 19 dk 59 sn → 20 dakika
		long h = min / 60, m = min % 60;
		if (h == 0) return m + " dakika";
		return h + " saat" + ((m > 0) ? (" " + m + " dakika") : "");
	}

	// ---- yolculuk özeti ----

	/** Biten yolculuk: başlangıç / bitiş (duvar saati), metre, hareket süresi, en yüksek hız, geçilen radar. */
	public record TripRec(long startWall, long endWall, int meters, long movingMs, int maxKmh, int radars,
												double startLat, double startLon, double endLat, double endLon) {
		/** 20 km ve üstü yolculuklar geçmişte kalıcı tutulur (kullanıcı silene kadar). */
		public static final int LONG_M = 20_000;

		public boolean isLong() {
			return meters >= LONG_M;
		}

		public int avgKmh() {
			if (movingMs <= 0) return 0;
			int v = (int) Math.round(meters / (movingMs / 1000d) * 3.6);
			// GPS sıçraması / çok kısa hareket süresi: ortalama en yüksek hızı aşamaz ("ortalama 502" diyordu)
			return (maxKmh > 0) ? Math.min(v, maxKmh) : v;
		}

		public long durationMs() {
			return endWall - startWall;
		}

		/** "42,3 km · 38 dakika · ort. 67 · en yüksek 112 · 3 radar" */
		public String summary() {
			return String.format(new java.util.Locale("tr"), "%.1f km", meters / 1000f) + " · " + duration(durationMs())
					+ " · ort. " + avgKmh() + " · en yüksek " + maxKmh() + ((radars > 0) ? (" · " + radars + " radar") : "");
		}
	}

	/**
	 * Yolculuk: 15 km/s'yi geçince başlar; 10 dakika durunca (5 km/s altı) ya da araç bağlantısı kesilince biter.
	 * 1 km'den kısa yolculuk kaydedilmez. Bitiş zamanı son hareket anıdır (bekleme sayılmaz).
	 */
	public static final class Trip {
		public static final long STOP = 10 * 60_000L;
		/** Elle başlatılan yolculuk ancak bu kadar hareketsizlikte kendiliğinden biter (kullanıcı bitirir). */
		public static final long STOP_MANUAL = 60 * 60_000L;
		private boolean active, manual;
		private long startWall, lastMs = -1, stopSince = -1, lastMoveWall, movingMs;
		private double meters, lastLat = Double.NaN, lastLon, sLat, sLon, eLat, eLon;
		private int max;
		private final java.util.Set<Long> radars = new java.util.HashSet<>();
		/** Sürüş puanı (yolculuk başlayınca sıfırlanır; bitince son yolculuğun puanı okunur). */
		public final Scorer scorer = new Scorer();

		/**
		 * @param passedCam bu konumda 40 m içinden geçilen radar (yoksa null)
		 * @return bu adımda biten yolculuk (kaydedilecekse), yoksa null
		 */
		public TripRec update(long nowMs, long wallMs, double lat, double lon, int speedKmh, Long passedCam) {
			return update(nowMs, wallMs, lat, lon, speedKmh, passedCam, true);
		}

		/**
		 * @param autoStart hızla kendiliğinden başlasın mı (yalnız Android Auto bağlıyken; telefonda düğmeyle)
		 */
		public TripRec update(long nowMs, long wallMs, double lat, double lon, int speedKmh, Long passedCam, boolean autoStart) {
			long dt = (lastMs < 0) ? 0 : Math.min(nowMs - lastMs, 60_000);
			lastMs = nowMs;
			TripRec done = null;
			if (active && Double.isNaN(sLat) && !Double.isNaN(lat)) { // konumsuz başladı (araç bağlanınca): ilk konum başlangıç
				sLat = eLat = lat;
				sLon = eLon = lon;
			}
			if (!active) {
				if (autoStart && (speedKmh >= 15)) begin(wallMs, lat, lon, speedKmh, false);
			} else {
				if (!Double.isNaN(lastLat)) {
					double d = YoldaRadarCore.dist(lastLat, lastLon, lat, lon);
					if (d < 500) meters += d; // GPS sıçraması sayılmaz
				}
				if (speedKmh >= 5) {
					movingMs += dt;
					stopSince = -1;
					lastMoveWall = wallMs;
					eLat = lat;
					eLon = lon;
				} else {
					if (stopSince < 0) stopSince = nowMs;
					if (nowMs - stopSince >= (manual ? STOP_MANUAL : STOP)) done = finish();
				}
				if (active) {
					max = Math.max(max, speedKmh);
					if (passedCam != null) radars.add(passedCam);
				}
			}
			lastLat = lat;
			lastLon = lon;
			return done;
		}

		/** Araç bağlantısı kesildi / hizmet kapanıyor: yolculuğu bitir. */
		public TripRec end() {
			return active ? finish() : null;
		}

		public long startedAt() {
			return startWall;
		}

		/**
		 * Yolculuğu şimdi başlat (Android Auto bağlanınca ya da telefonda "Yolculuğu başlat"). Zaten sürüyorsa
		 * değişmez. Konum bilinmiyorsa (NaN) ilk konum başlangıç olur.
		 *
		 * @return yeni başladıysa true
		 */
		public boolean start(long wallMs, double lat, double lon, boolean byHand) {
			if (active) {
				if (byHand) manual = true;
				return false;
			}
			begin(wallMs, lat, lon, 0, byHand);
			return true;
		}

		private void begin(long wallMs, double lat, double lon, int speedKmh, boolean byHand) {
			active = true;
			manual = byHand;
			startWall = wallMs;
			lastMoveWall = wallMs;
			meters = 0;
			movingMs = 0;
			max = speedKmh;
			stopSince = -1;
			radars.clear();
			scorer.reset();
			sLat = eLat = lat;
			sLon = eLon = lon;
			lastLat = lat; // başlamadan önceki (eski) konumdan mesafe sayılmasın
			lastLon = lon;
		}

		public boolean isManual() {
			return active && manual;
		}

		private TripRec finish() {
			active = false;
			manual = false;
			stopSince = -1;
			if (meters < 1000) return null;
			return new TripRec(startWall, lastMoveWall, (int) Math.round(meters), movingMs, max, radars.size(), sLat, sLon, eLat, eLon);
		}

		public boolean isActive() {
			return active;
		}

		public int meters() {
			return (int) Math.round(meters);
		}
	}

	// ---- sürüş puanı ----

	/** Yolculuğun sürüş puanı (0-100) ve nedenleri: ani fren, sert kalkış, hız sınırı üstünde geçen süre. */
	public record DriveScore(int score, int brakes, int accels, long overMs, int overMax) {
	}

	/** Ani fren eşiği: saniyede 11 km/s ve üstü yavaşlama (≈0,3 g), 20 km/s üstünden. */
	public static final float BRAKE_KMH_S = 11f;
	/** Sert kalkış eşiği: saniyede 10 km/s ve üstü hızlanma. */
	public static final float ACCEL_KMH_S = 10f;

	/**
	 * Puan: 100'den ceza düşülür; ceza 10 km başına ölçülür (uzun yolda tek fren puanı çökertmesin).
	 * Ani fren 8, sert kalkış 5, sınır üstünde her dakika 3 puan.
	 */
	public static int score(int meters, int brakes, int accels, long overMs) {
		double per = Math.max(1, meters / 10_000d);
		double pen = brakes * 8 + accels * 5 + (overMs / 60_000d) * 3;
		return (int) Math.max(0, Math.min(100, Math.round(100 - pen / per)));
	}

	/** Haftalık puan: yolculuk puanlarının mesafeyle ağırlıklı ortalaması (puansız yolculuk yoksa -1). */
	public static int weekScore(int[] scores, int[] meters) {
		double sum = 0, w = 0;
		for (int i = 0; i < scores.length; i++) {
			if (scores[i] < 0) continue;
			double m = Math.max(1, meters[i]);
			sum += scores[i] * m;
			w += m;
		}
		return (w > 0) ? (int) Math.round(sum / w) : -1;
	}

	/**
	 * Yolculuk boyunca GPS hızından olayları sayar (saniyede bir hız). Aynı olay 5 sn içinde iki kez sayılmaz;
	 * 3 sn'den uzun konum boşluğunda hız farkı olay sayılmaz (tünel, GPS kopması).
	 */
	public static final class Scorer {
		static final long GAP = 5000, MAX_DT = 3000;
		private long lastMs = -1, lastBrake = Long.MIN_VALUE / 2, lastAccel = Long.MIN_VALUE / 2, overMs;
		private int lastKmh = -1, brakes, accels, overMax;

		public void reset() {
			lastMs = -1;
			lastKmh = -1;
			lastBrake = lastAccel = Long.MIN_VALUE / 2;
			brakes = accels = overMax = 0;
			overMs = 0;
		}

		/** @param limitKnown sınır yol etiketinden / radardan biliniyor (tahmin değil) */
		public void feed(long nowMs, int kmh, int limit, boolean limitKnown) {
			if (lastMs >= 0) {
				long dt = nowMs - lastMs;
				if ((dt >= 500) && (dt <= MAX_DT) && (lastKmh >= 0)) {
					float rate = (kmh - lastKmh) * 1000f / dt;
					if ((rate <= -BRAKE_KMH_S) && (lastKmh >= 20) && (nowMs - lastBrake >= GAP)) {
						brakes++;
						lastBrake = nowMs;
					}
					if ((rate >= ACCEL_KMH_S) && (kmh >= 20) && (nowMs - lastAccel >= GAP)) {
						accels++;
						lastAccel = nowMs;
					}
				}
				if (limitKnown && (dt > 0) && (dt <= MAX_DT) && YoldaRadarCore.overSpeed(kmh, limit)) {
					overMs += dt;
					overMax = Math.max(overMax, kmh - limit);
				}
			}
			lastMs = nowMs;
			lastKmh = kmh;
		}

		public DriveScore result(int meters) {
			return new DriveScore(score(meters, brakes, accels, overMs), brakes, accels, overMs, overMax);
		}
	}

	/**
	 * Hangi yolculuklar saklanır (en yeni önce verilir): 20 km ve üstü olanların hepsi (en çok maxLong), kısalardan
	 * en yeni maxShort tanesi.
	 */
	public static boolean[] retain(int[] metersNewestFirst, int maxShort, int maxLong) {
		boolean[] keep = new boolean[metersNewestFirst.length];
		int s = 0, l = 0;
		for (int i = 0; i < metersNewestFirst.length; i++) {
			if (metersNewestFirst[i] >= TripRec.LONG_M) keep[i] = (l++ < maxLong);
			else keep[i] = (s++ < maxShort);
		}
		return keep;
	}

	/** "Kadıköy → Beşiktaş" (aynı ilde ilçeler), "İstanbul → Ankara" (iller arası); bilinmiyorsa "". */
	public static String route(String fromIlce, String fromIl, String toIlce, String toIl) {
		String f, t;
		if (!fromIl.isEmpty() && !toIl.isEmpty() && !fromIl.equals(toIl)) {
			f = fromIl;
			t = toIl;
		} else {
			f = fromIlce.isEmpty() ? fromIl : fromIlce;
			t = toIlce.isEmpty() ? toIl : toIlce;
		}
		if (f.isEmpty() && t.isEmpty()) return "";
		if (f.equals(t)) return f;
		return (f.isEmpty() ? "?" : f) + " → " + (t.isEmpty() ? "?" : t);
	}

	/**
	 * Ev / iş tahmini: aracın durduğu yerler {lat, lon, zaman (ms)} 300 m içinde kümelenir; ev = gece (20:00-07:00)
	 * en çok durulan, iş = hafta içi gündüz (08:00-18:00) en çok durulan ve evden farklı küme. En az 3 kez durulmuş
	 * olmalı. Dönüş: {evLat, evLon, işLat, işLon}; bulunamayan NaN.
	 */
	public static double[] guessHomeWork(List<double[]> stops, java.util.TimeZone tz) {
		List<double[]> centers = new ArrayList<>(); // {lat, lon, gece, gündüz, n}
		java.util.Calendar cal = java.util.Calendar.getInstance(tz);
		for (double[] s : stops) {
			if (Double.isNaN(s[0])) continue;
			cal.setTimeInMillis((long) s[2]);
			int h = cal.get(java.util.Calendar.HOUR_OF_DAY), dw = cal.get(java.util.Calendar.DAY_OF_WEEK);
			boolean night = (h >= 20) || (h < 7);
			boolean work = (dw != java.util.Calendar.SATURDAY) && (dw != java.util.Calendar.SUNDAY) && (h >= 8) && (h < 18);
			double[] best = null;
			for (double[] c : centers) {
				if (YoldaRadarCore.dist(c[0], c[1], s[0], s[1]) <= 300) {
					best = c;
					break;
				}
			}
			if (best == null) {
				best = new double[]{s[0], s[1], 0, 0, 0};
				centers.add(best);
			}
			best[0] = (best[0] * best[4] + s[0]) / (best[4] + 1);
			best[1] = (best[1] * best[4] + s[1]) / (best[4] + 1);
			best[4]++;
			if (night) best[2]++;
			if (work) best[3]++;
		}
		double[] home = null, office = null;
		for (double[] c : centers) if ((c[2] >= 3) && ((home == null) || (c[2] > home[2]))) home = c;
		for (double[] c : centers) {
			if ((c == home) || (c[3] < 3)) continue;
			if ((home != null) && (YoldaRadarCore.dist(c[0], c[1], home[0], home[1]) < 500)) continue;
			if ((office == null) || (c[3] > office[3])) office = c;
		}
		return new double[]{(home != null) ? home[0] : Double.NaN, (home != null) ? home[1] : Double.NaN,
				(office != null) ? office[0] : Double.NaN, (office != null) ? office[1] : Double.NaN};
	}

	/** Park yeri: araçtan ne kadar uzaktasın ("350 m", "1,2 km"). */
	public static String distText(double meters) {
		return (meters >= 1000) ? String.format(new java.util.Locale("tr"), "%.1f km", meters / 1000) : (Math.round(meters) + " m");
	}

	// ---- okul / hastane bölgesi ----

	/** Yer: kind s = okul, h = hastane, f = akaryakıt, r = dinlenme tesisi. */
	public record Place(long id, double lat, double lon, char kind, String name) {
		public String label() {
			return switch (kind) {
				case 's' -> "Okul";
				case 'h' -> "Hastane";
				case 'f' -> "Akaryakıt";
				case 'r' -> "Dinlenme tesisi";
				default -> "Yer";
			};
		}
	}

	/** Okul uyarısı yalnız okul saatlerinde: hafta içi 07:00 - 18:30. */
	public static boolean schoolHours(int dayOfWeek, int hour, int minute) {
		// java.util.Calendar: Pazar = 1, Cumartesi = 7
		if ((dayOfWeek == 1) || (dayOfWeek == 7)) return false;
		int t = hour * 60 + minute;
		return (t >= 7 * 60) && (t <= 18 * 60 + 30);
	}

	/**
	 * Yaklaşılan bölge: gidiş yönünde 200 m içindeki (ya da 60 m içinde olduğun) okul / hastane; okul saati
	 * dışında okullar sayılmaz. Bulunamazsa null.
	 */
	public static Place zone(double lat, double lon, double heading, List<Place> places, boolean schoolTime) {
		Place best = null;
		double bd = Double.MAX_VALUE;
		for (Place p : places) {
			if ((p.kind() != 's') && (p.kind() != 'h')) continue;
			if ((p.kind() == 's') && !schoolTime) continue;
			double d = YoldaRadarCore.dist(lat, lon, p.lat(), p.lon());
			if (d > 200) continue;
			if ((d > 60) && (heading >= 0) && (YoldaRadarCore.angleDiff(heading, YoldaRadarCore.bearing(lat, lon, p.lat(), p.lon())) > 50))
				continue;
			if (d < bd) {
				bd = d;
				best = p;
			}
		}
		return best;
	}

	/** Bölgede önerilen en yüksek hız: okul 30, hastane 30 (Türkiye'de okul / hastane geçitleri). */
	public static final int ZONE_SPEED = 30;

	// ---- yol üstü mola yerleri ----

	/** Önündeki yer ve uzaklığı. */
	public record Stop(Place place, int meters) {
	}

	/**
	 * Gidiş yönündeki akaryakıt ve dinlenme tesisleri (en fazla maxM metre, yönden en fazla 35° sapma; uzaklaştıkça
	 * yol kıvrılacağı için sapma payı 5 km'ye kadar 35°, sonra 25°). Yön bilinmiyorsa yakındakiler.
	 */
	public static List<Stop> stopsAhead(double lat, double lon, double heading, List<Place> places, int maxM, int max) {
		List<Stop> l = new ArrayList<>();
		for (Place p : places) {
			if ((p.kind() != 'f') && (p.kind() != 'r')) continue;
			double d = YoldaRadarCore.dist(lat, lon, p.lat(), p.lon());
			if ((d > maxM) || (d < 30)) continue;
			if (heading >= 0) {
				double tol = (d <= 5000) ? 35 : 25;
				if (YoldaRadarCore.angleDiff(heading, YoldaRadarCore.bearing(lat, lon, p.lat(), p.lon())) > tol) continue;
			}
			l.add(new Stop(p, (int) Math.round(d)));
		}
		l.sort((a, b) -> Integer.compare(a.meters(), b.meters()));
		return (l.size() > max) ? new ArrayList<>(l.subList(0, max)) : l;
	}
}
