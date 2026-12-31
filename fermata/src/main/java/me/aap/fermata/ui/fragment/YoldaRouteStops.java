package me.aap.fermata.ui.fragment;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Yol tarifi sürerken mola yerleri rotaya göre: yalnız gidilecek yolun üstündekiler, kuş uçuşu değil yoldan uzaklıkla.
 * Önceden yöne bakılıyordu; yolun sapacağı yerden sonrası da "ileride" görünüyordu.
 */
final class YoldaRouteStops {
	private static final ExecutorService WORK = Executors.newSingleThreadExecutor(r -> {
		Thread t = new Thread(r, "yolda-molalar");
		t.setDaemon(true);
		return t;
	});

	/** Yerin rotadaki yeri: baştan {@code at} metre sonra. */
	record At(YoldaDriveCore.Place place, int at) {
	}

	private record Ready(YoldaRoute.Plan plan, int rev, List<At> list) {
	}

	@Nullable
	private static volatile Ready ready;
	private static volatile boolean busy;

	private YoldaRouteStops() {
	}

	/** Rotanın üstündeki akaryakıt ve dinlenme tesisleri, sırayla. Karşı yöndeki (soldaki) dinlenme tesisine girilemez: atılır. */
	static List<At> place(YoldaRoute.Plan p, List<YoldaDriveCore.Place> places) {
		List<At> l = new ArrayList<>();
		for (YoldaDriveCore.Place x : places) {
			if ((x.kind() != 'f') && (x.kind() != 'r')) continue;
			YoldaRoute.Snap k = YoldaRoute.snapBefore(p, x.lat(), x.lon(), -1, p.meters());
			if (k.off() > YoldaNearby.BESIDE) continue;
			if ((x.kind() == 'r') && (k.off() > 25)) {
				double a = (YoldaRadarCore.bearing(k.lat(), k.lon(), x.lat(), x.lon()) - k.bearing() + 540) % 360 - 180;
				if (a < 0) continue;
			}
			l.add(new At(x, k.at()));
		}
		l.sort((a, b) -> Integer.compare(a.at(), b.at()));
		return l;
	}

	/** Araç rotada {@code from} metredeyken önündekiler. */
	static List<YoldaDriveCore.Stop> ahead(List<At> l, int from, int maxM, int max) {
		List<YoldaDriveCore.Stop> out = new ArrayList<>();
		for (At a : l) {
			int m = a.at() - from;
			if (m < 100) continue;
			if ((m > maxM) || (out.size() >= max)) break;
			out.add(new YoldaDriveCore.Stop(a.place(), m));
		}
		return out;
	}

	/**
	 * @param rev yer listesinin sayacı: liste ya da rota değişince arka planda yeniden hesaplanır
	 * @return null: rota yok ya da ilk hesap sürüyor
	 */
	@Nullable
	static List<YoldaDriveCore.Stop> now(List<YoldaDriveCore.Place> places, int rev, int maxM, int max) {
		YoldaRoute.Plan p = YoldaGuide.plan();
		if ((p == null) || (p.pts().length < 4)) {
			ready = null;
			return null;
		}
		Ready r = ready;
		if (((r == null) || (r.plan() != p) || (r.rev() != rev)) && !busy) {
			busy = true;
			WORK.execute(() -> {
				try {
					ready = new Ready(p, rev, place(p, places));
				} catch (Throwable ex) {
					YoldaLog.add("Yol üstü mola yerleri hesaplanamadı: " + ex);
					ready = new Ready(p, rev, List.of());
				} finally {
					busy = false;
				}
			});
		}
		return ((r == null) || (r.plan() != p)) ? null : ahead(r.list(), YoldaGuide.progress(), maxM, max);
	}
}
