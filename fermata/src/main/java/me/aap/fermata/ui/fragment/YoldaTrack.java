package me.aap.fermata.ui.fragment;

/**
 * Konumu yola oturtur ve yoldan çıkıldığını anlar (Android'siz, birim testli). Yalnız uzaklığa bakmak yetmiyordu (kullanıcı
 * 29 Ara: "sürekli yanlış yol gösterdi"): bölünmüş yolda karşı şerit 20 m ötededir, araç ileride yapılacak geri dönüşün
 * ardına oturuyordu; ters yöne ya da yan yola girilince de sapma sayılmıyordu. Artık gidiş yönü ve kat edilen yol da sayılır.
 */
final class YoldaTrack {
	/** Bu hızın (m/sn) altında yön bilgisine güvenilmez. */
	static final double MOVING = 3;
	/** Bundan uzağı (m) kesin sapma; {@link #NEAR} ile arası yalnız uzaklaşırken. */
	static final double FAR = 60, NEAR = 40;

	enum State {ON, OFF, APART}

	/** {@code why}: günlüğe yazılacak neden (yoldaysa boş). */
	record Fix(State state, YoldaRoute.Snap snap, boolean reroute, String why) {
	}

	private final YoldaRoute.Plan p;
	/** Yola ilk çıkışta en çok yaklaşılan uzaklık; bkz. {@link YoldaGuide#gap(double, double)}. */
	private double gap;
	private double walked, limit, la0, lo0, last;
	private int at = -1, far, wrong, steady;

	/** @param fresh yolculuğun başı (otoparktan yola çıkılıyor olabilir); sürerken gelen yeni yolda false */
	YoldaTrack(YoldaRoute.Plan p, boolean fresh) {
		this.p = p;
		gap = fresh ? -1 : 0;
	}

	/** Kaç konumdur kesintisiz yolda. */
	int steady() {
		return steady;
	}

	/** Dışarıda bilinen metre (yol tazelenince). */
	void at(int m) {
		at = m;
	}

	/**
	 * @param sp hız (m/sn), @param head yön (-1 bilinmiyor), @param run son konumdan beri gidilmiş olabilecek yol (m),
	 * @param cap bu metreden sonrasına oturmaz (varılmamış durak)
	 */
	Fix step(double la, double lo, double sp, double head, double run, int cap) {
		boolean dir = (sp >= MOVING) && (head >= 0);
		YoldaRoute.Snap s = null;
		if ((at >= 0) && (sp < 1)) { // dururken konum gezinir: yer değişmez
			double[] q = YoldaRoute.at(p, at);
			double d = YoldaRadarCore.dist(la, lo, q[0], q[1]);
			if (d <= NEAR) s = new YoldaRoute.Snap(d, at, 0, q[2], q[0], q[1]);
		}
		if (s == null) s = YoldaRoute.track(p, la, lo, dir ? head : -1, at, run, cap);
		if ((at >= 0) && (s.at() < at) && (at - s.at() < 30) && (s.off() < NEAR)) // konum titremesi geçilen dönüşü geri getirmesin
			s = new YoldaRoute.Snap(s.off(), at, s.seg(), s.bearing(), s.lat(), s.lon());
		if (gap != 0) {
			if (gap < 0) limit = Math.max(350, 2 * s.off());
			else walked += YoldaRadarCore.dist(la0, lo0, la, lo);
			la0 = la;
			lo0 = lo;
			gap = (walked > limit) ? 0 : YoldaGuide.gap(gap, s.off()); // yola hiç çıkmadan yanından gidiyorsa başka yol gerekir
			if (gap > 0) {
				at = s.at();
				last = s.off();
				return new Fix(State.APART, s, false, "");
			}
		}
		double turn = dir ? turned(s.at(), head, 20 + sp * 1.5) : 0;
		boolean back = turn > 100, aside = (turn > 50) && (s.off() > 25);
		far = ((s.off() > FAR) || ((s.off() > NEAR) && (s.off() > last + 2))) ? (far + 1) : 0;
		wrong = (back || aside) ? (wrong + 1) : 0;
		last = s.off();
		boolean lost = (far >= 3) || (wrong >= 3);
		if (lost || (s.off() > FAR)) {
			steady = 0;
			return new Fix(State.OFF, s, lost, "sapma " + Math.round(s.off()) + " m, yön farkı " + Math.round(turn) + "°");
		}
		steady++;
		at = s.at();
		return new Fix(State.ON, s, false, "");
	}

	/** Gidiş yönünün, yolun bu metresi çevresindeki yönlerin en yakınından farkı (dönüşün ortasında sapma sayılmasın). */
	private double turned(int m, double head, double around) {
		double min = 180;
		for (double d = -around; d <= around; d += 5)
			min = Math.min(min, YoldaRadarCore.angleDiff(YoldaRoute.at(p, Math.max(0, Math.min(p.meters(), m + d)))[2], head));
		return min;
	}

	/** Yeniden hesaplar arası bekleme (ms): ilk sapmada kısa, yola bir türlü oturulamıyorsa uzar. */
	static long again(int tries) {
		return Math.min(30_000, 5_000L << Math.min(3, Math.max(0, tries)));
	}
}
