package me.aap.fermata.ui.fragment;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.location.Location;
import android.location.LocationManager;
import android.os.SystemClock;

import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;

import java.util.ArrayList;
import java.util.List;

import me.aap.utils.app.App;

/**
 * Aracın yerini kendiliğinden kaydeder. Önceden kayıt yalnız Yolda'nın ekranı açılmışsa, radar açıksa ve araç
 * ayrılırken uygulama çalışıyorsa yapılıyordu: Google Haritalar'la gidilen ya da sistemin uygulamayı kapattığı
 * yolculuğun sonunda park yeri boş kalıyordu (kullanıcı 30 Ara). Artık araçtayken son yer diske yazılır; ayrılma
 * kaçırıldıysa ya da o an konum yoksa Yolda bir sonraki açılışta tamamlar.
 */
public final class YoldaPark {
	private static final String ON = "pk_car", LA = "pk_la", LO = "pk_lo", AT = "pk_at", MOVE = "pk_move", LEFT = "pk_left", MISS = "pk_miss";
	private static final long MIN = 60_000L, DAY = 24 * 60 * MIN;
	/** Kayıt "yaklaşık": ayrılma anında konum yoktu, bilinen son yer. */
	static final int APPROX = 2;

	private static boolean ready;
	private static long wroteAt;
	private static boolean wroteMove;

	private YoldaPark() {
	}

	/** Bilinen bir yer; {@code at} duvar saatiyle. */
	record Fix(double lat, double lon, long at, boolean moving) {
	}

	/** Seçilen park yeri. */
	record Pick(double lat, double lon, boolean approx) {
	}

	/** Süreç başlarken: Yolda'nın ekranı hiç açılmasa da bağlantı izlenir. */
	static void init(Context ctx) {
		if (ready) return;
		ready = true;
		Context a = ctx.getApplicationContext();
		YoldaCar.addListener(now -> changed(a, now));
		YoldaCar.onKnown(now -> known(a, now));
	}

	private static SharedPreferences prefs(Context ctx) {
		return ctx.getApplicationContext().getSharedPreferences(YoldaRadar.PREFS, Context.MODE_PRIVATE);
	}

	/** Bağlantının ilk okunuşu. */
	private static void known(Context ctx, boolean on) {
		if (on) {
			prefs(ctx).edit().putBoolean(ON, true).apply();
			return;
		}
		if (!prefs(ctx).getBoolean(ON, false)) return;
		// Araçtayken kapanmışız. Android Auto henüz hazır olmayabilir: biraz bekleyip yeniden bakılır
		App.get().getHandler().postDelayed(() -> {
			if (!YoldaCar.isConnected()) missed(ctx);
		}, 15_000);
	}

	/** Araç ayrılırken uygulama çalışmıyordu: son görülen yer park yeridir (hareket hâlindeyken kapandıysa yaklaşık). */
	@VisibleForTesting
	static void missed(Context ctx) {
		SharedPreferences p = prefs(ctx);
		if (!p.getBoolean(ON, false)) return;
		Fix car = car(p);
		p.edit().remove(ON).apply();
		if (!YoldaRadar.feature(ctx, "park") || (car == null) || (System.currentTimeMillis() - car.at > 3 * DAY)) return;
		YoldaLog.add("Park yeri: araç ayrılırken Yolda kapalıydı, son görülen yer alındı");
		YoldaRadar.addPark(ctx, car.lat, car.lon, car.at, car.moving ? APPROX : 1);
	}

	private static void changed(Context ctx, boolean on) {
		if (on) {
			prefs(ctx).edit().putBoolean(ON, true).remove(LA).remove(LO).remove(AT).remove(LEFT).remove(MISS).apply();
			wroteAt = 0;
			return;
		}
		if (YoldaRadar.feature(ctx, "park")) leave(ctx, System.currentTimeMillis());
		prefs(ctx).edit().remove(ON).apply();
	}

	/** Araçtayken gelen konum: yaklaşık 15 saniyede bir ve durunca diske yazılır. */
	static void seen(Context ctx, double la, double lo, int speed) {
		if (!YoldaCar.isConnected()) return;
		long t = SystemClock.elapsedRealtime();
		boolean move = speed >= 8;
		if ((wroteAt != 0) && (t - wroteAt < 15_000) && (move || !wroteMove)) return;
		wroteAt = t;
		wroteMove = move;
		prefs(ctx).edit().putLong(LA, Double.doubleToLongBits(la)).putLong(LO, Double.doubleToLongBits(lo))
				.putLong(AT, System.currentTimeMillis()).putBoolean(MOVE, move).apply();
	}

	@Nullable
	private static Fix car(SharedPreferences p) {
		if (!p.contains(AT)) return null;
		return new Fix(Double.longBitsToDouble(p.getLong(LA, 0)), Double.longBitsToDouble(p.getLong(LO, 0)), p.getLong(AT, 0), p.getBoolean(MOVE, false));
	}

	/**
	 * Arabanın Bluetooth'u kesildi (Android Auto kullanılmayan ya da Yolda'nın kapalı olduğu yolculuk). Android Auto'nun
	 * kaydı varsa ona dokunulmaz.
	 */
	public static void bluetoothGone(Context ctx) {
		if (!YoldaRadar.feature(ctx, "park") || YoldaCar.isConnected()) return;
		double[] last = YoldaRadar.park(ctx);
		if ((last != null) && (System.currentTimeMillis() - (long) last[2] < 10 * MIN)) return;
		YoldaLog.add("Arabanın Bluetooth'u kesildi: park yeri");
		leave(ctx, System.currentTimeMillis());
		prefs(ctx).edit().remove(ON).apply();
	}

	private static void leave(Context ctx, long left) {
		SharedPreferences p = prefs(ctx);
		Pick k = pick(left, car(p), fixes(ctx));
		if ((k != null) && !k.approx) {
			p.edit().remove(LEFT).remove(MISS).apply();
			YoldaRadar.addPark(ctx, k.lat, k.lon, left, 1);
			YoldaRadar.notifyPark(ctx, k.lat, k.lon);
			return;
		}
		p.edit().putLong(LEFT, left).apply(); // arkadayken konum okunamayabilir: Yolda açılınca tamamlanır
		YoldaLog.add("Park yeri: ayrılırken konum alınamadı, Yolda açılınca tamamlanacak");
		if (YoldaWake.shown()) settle(ctx);
	}

	/** Yolda öne geldi: yarım kalan kayıt tamamlanır. */
	static void settle(Context ctx) {
		SharedPreferences p = prefs(ctx);
		long left = p.getLong(LEFT, 0);
		if ((left == 0) || !YoldaRadar.hasPermission(ctx)) return;
		Pick k = pick(left, car(p), fixes(ctx));
		SharedPreferences.Editor e = p.edit().remove(LEFT);
		if (k == null) {
			e.putLong(MISS, left).apply();
			YoldaLog.add("Park yeri kaydedilemedi: araçtan inildiği andan konum yok");
			return;
		}
		e.remove(MISS).apply();
		YoldaRadar.addPark(ctx, k.lat, k.lon, left, k.approx ? APPROX : 1);
	}

	/** Araçtan inildiği hâlde yeri bulunamayan son an (ms); yoksa 0. */
	static long missedAt(Context ctx) {
		return prefs(ctx).getLong(MISS, 0);
	}

	static void clearMiss(Context ctx) {
		prefs(ctx).edit().remove(MISS).remove(LEFT).apply();
	}

	/**
	 * Aracın bırakıldığı yer: ayrılma anına en yakın konum. 5 dakikadan yakınsa kesin, 30 dakikaya dek yaklaşık.
	 * Ayrıldıktan sonraki konum yürüyüş olabilir: en çok 3 dakikası sayılır.
	 */
	@Nullable
	static Pick pick(long left, @Nullable Fix car, List<Fix> all) {
		Fix best = null;
		long far = Long.MAX_VALUE;
		List<Fix> l = new ArrayList<>(all);
		if (car != null) l.add(0, car);
		for (Fix f : l) {
			long dt = f.at - left;
			if (dt > 3 * MIN) continue;
			long a = (dt > 0) ? (dt * 2) : -dt; // eşit uzaklıkta önceki konum yeğlenir
			if (a < far) {
				far = a;
				best = f;
			}
		}
		if ((best == null) || (far > 30 * MIN)) return null;
		return new Pick(best.lat, best.lon, far > 5 * MIN);
	}

	/** Uygulamanın ve telefonun bildiği yerler. */
	@SuppressLint("MissingPermission")
	private static List<Fix> fixes(Context ctx) {
		List<Fix> l = new ArrayList<>();
		long wall = System.currentTimeMillis(), up = SystemClock.elapsedRealtime();
		if (!Double.isNaN(YoldaRadar.lat) && (YoldaRadar.knownAt() > 0)) l.add(new Fix(YoldaRadar.lat, YoldaRadar.lon, wall - (up - YoldaRadar.knownAt()), false));
		if (YoldaRadar.ignoreGps || !YoldaRadar.hasPermission(ctx)) return l;
		try {
			LocationManager m = (LocationManager) ctx.getApplicationContext().getSystemService(Context.LOCATION_SERVICE);
			if (m != null) for (String s : m.getProviders(true)) {
				Location x = m.getLastKnownLocation(s);
				if ((x == null) || (x.hasAccuracy() && (x.getAccuracy() > 150))) continue;
				l.add(new Fix(x.getLatitude(), x.getLongitude(), wall - (up - x.getElapsedRealtimeNanos() / 1_000_000), false));
			}
		} catch (Throwable ex) {
			YoldaLog.add("Park yeri: son konum okunamadı, " + ex.getClass().getSimpleName());
		}
		return l;
	}
}
