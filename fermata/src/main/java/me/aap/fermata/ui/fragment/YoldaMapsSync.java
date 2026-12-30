package me.aap.fermata.ui.fragment;

import android.content.Context;
import android.os.SystemClock;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import me.aap.utils.app.App;

/**
 * Google Haritalar'da başlayan yolculuk Yolda'da da başlasın (kullanıcı isteği 27 Ara). Haritalar bildiriminde hedefin
 * adı yok; yalnız sıradaki dönüş, kalan yol ve varış saati var. Kalan yol ve ilk dönüş Ev, İş ve son gidilenlere giden
 * yolla karşılaştırılır; tutan hedefin yolu Yolda'nın haritasında sessizce sürer (sesi Haritalar verir). Tutan yoksa
 * harita aracı izler, dönüşler Haritalar'dan gelir.
 */
final class YoldaMapsSync {
	private static final ExecutorService NET = Executors.newSingleThreadExecutor();
	private static final long AGAIN = 45_000;
	private static final int TRIES = 5;
	private static final Map<String, double[]> places = new LinkedHashMap<>();

	private static boolean busy, stopped;
	private static int tries, wrong;
	private static long triedAt;

	private YoldaMapsSync() {
	}

	private static final Pattern LEFT = Pattern.compile("(\\d+(?:[.,]\\d+)?)\\s*(km|mil|mi|m|ft)\\b", Pattern.CASE_INSENSITIVE);

	/** Varış satırından kalan yol: "21 dk · 6,7 km · varış 21:04" → 6700; yoksa -1. */
	static int left(@Nullable String eta) {
		if (eta == null) return -1;
		Matcher m = LEFT.matcher(eta);
		return m.find() ? YoldaMapsNav.meters(m.group(1) + " " + m.group(2)) : -1;
	}

	/**
	 * Bu yol Haritalar'ın gösterdiği yol olabilir mi: kalan yol %5 içinde ve sıradaki dönüş aynı yerde ya da aynı sokakta.
	 * @return sapma (m); olamazsa -1
	 */
	static int fits(YoldaRoute.Plan p, int left, int turn, String street) {
		int d = Math.abs(p.meters() - left);
		if ((left < 300) || (d > Math.max(250, left * .05))) return -1;
		YoldaRoute.Step s = YoldaRoute.next(p, 0);
		if ((s == null) || (turn < 0)) return d;
		boolean near = Math.abs(s.at() - turn) <= Math.max(90, turn * .25);
		String a = plain(street), b = plain(s.road());
		boolean same = (b.length() > 3) && a.contains(b);
		return (near || same) ? d : -1;
	}

	private static String plain(String s) {
		return s.toLowerCase(new Locale("tr")).replaceAll("\\b(caddesi|cad|cd|sokağı|sokak|sk|sok|bulvarı|blv|bulv)\\b\\.?", "").replaceAll("[^\\p{L}\\p{N}]", "");
	}

	/** Haritalar'ın tarifi bitti: bir dahaki yolculukta yeniden aranır. */
	static void reset() {
		tries = wrong = 0;
		triedAt = 0;
		stopped = false;
	}

	/** Kullanıcı Yolda'daki eşi kapattı: bu yolculukta yeniden açılmaz. */
	static void userStopped() {
		stopped = true;
	}

	/** Haritalar'dan yeni bilgi (ana iş parçacığında): hedef bilinmiyorsa aranır. */
	static void onGuide(Context ctx, YoldaMapsNav.Guide g, @Nullable String dest) {
		long now = SystemClock.elapsedRealtime();
		int left = left(g.eta());
		double[] me = YoldaGuide.me();
		if (YoldaGuide.active() || busy || stopped || (left < 0) || (tries >= TRIES) || ((triedAt != 0) && (now - triedAt < AGAIN))) return;
		if (me == null) {
			YoldaGuide.peek(ctx); // konum henüz bilinmiyor: bir sonraki bildirimde
			return;
		}
		Context app = ctx.getApplicationContext();
		LinkedHashMap<String, String> want = new LinkedHashMap<>(); // hedef → görünen adı
		if (NavFragment.isKind(dest)) dest = null; // "benzin istasyonu" bir yer adı değil
		String known = dest;
		if (dest != null) want.put(dest, dest);
		String home = NavFragment.savedPlace(app, "nav_home"), work = NavFragment.savedPlace(app, "nav_work");
		if (home != null) want.put(home, "Ev");
		if (work != null) want.put(work, "İş");
		for (YoldaSaved.Place p : YoldaSaved.list(app)) want.putIfAbsent(p.dest(), p.name());
		for (String r : NavFragment.recent(app)) if (!want.containsKey(r)) want.put(r, NavFragment.nameOf(app, r));
		if (want.isEmpty()) return;
		busy = true;
		triedAt = now;
		tries++;
		NET.submit(() -> {
			YoldaRoute.Plan best = null;
			String name = null;
			int bd = Integer.MAX_VALUE;
			for (Map.Entry<String, String> e : want.entrySet()) {
				try {
					double[] to = place(e.getKey(), me);
					if (to == null) continue;
					double air = YoldaRadarCore.dist(me[0], me[1], to[0], to[1]);
					if ((air > left * 1.03 + 150) || (air < left * .25)) continue; // kuş uçuşu tutmuyor: yol hiç sorulmaz
					boolean sure = e.getKey().equals(known);
					for (YoldaRoute.Plan p : YoldaRoute.options(app, String.format(Locale.ROOT, "%.6f,%.6f", to[0], to[1]), me[0], me[1])) {
						int d = fits(p, left, g.meters(), g.street());
						if ((d < 0) && sure && (Math.abs(p.meters() - left) < Math.max(600, left * .2))) d = 0;
						if ((d < 0) || (d >= bd)) continue;
						bd = d;
						best = p;
						name = e.getValue();
					}
					if (sure && (best != null)) break;
				} catch (Throwable ex) { // bu hedef olmadı: ötekine bak
					YoldaLog.add("Haritalar eşlemesi: " + ex.getClass().getSimpleName());
				}
			}
			YoldaRoute.Plan p = best;
			String nm = name;
			App.get().getHandler().post(() -> {
				busy = false;
				if (stopped || YoldaGuide.active() || (YoldaMapsNav.guide() == null)) return;
				if (p == null) {
					YoldaLog.add("Haritalar eşlemesi: hedef Ev, İş ve son gidilenlerden değil (" + tries + ")");
					return;
				}
				wrong = 0;
				YoldaGuide.follow(app, p, nm);
			});
		});
	}

	/** Eş yol sürerken Haritalar'ın kalan yolu bizimkini tutmuyorsa hedef değişmiştir: eş kapanır, yeniden aranır. */
	static void check(@Nullable String eta) {
		int left = left(eta);
		if (left < 0) return;
		wrong = (Math.abs(YoldaGuide.left() - left) > Math.max(800, left * .2)) ? (wrong + 1) : 0;
		if ((wrong < 5) || YoldaGuide.rerouting()) return;
		wrong = tries = 0;
		triedAt = 0;
		YoldaLog.add("Haritalar eşlemesi: hedef değişti, yeniden aranıyor");
		YoldaGuide.stop();
	}

	@Nullable
	private static double[] place(String d, double[] me) throws Exception {
		double[] to = YoldaRouteRadars.parseLatLon(d);
		if (to != null) return to;
		synchronized (places) {
			if (places.containsKey(d)) return places.get(d);
		}
		to = YoldaNearby.geocode(d, me[0], me[1]);
		synchronized (places) {
			places.put(d, to);
		}
		return to;
	}

	// ---- paylaşım: Haritalar → Paylaş → Yolda ----

	/** Harita bağlantısı mı (Google Haritalar, Waze, geo:). */
	static boolean isMap(@Nullable String url) {
		if (url == null) return false;
		String l = url.toLowerCase(Locale.ROOT);
		return l.startsWith("geo:") || l.startsWith("google.navigation:") || l.contains("maps.app.goo.gl") || l.contains("goo.gl/maps")
				|| l.matches("https?://(www\\.|maps\\.)?google\\.[a-z.]+/maps.*") || l.matches("https?://maps\\.google\\..*")
				|| l.matches("https?://(www\\.|ul\\.)?waze\\.com/.*");
	}

	private static final Pattern PIN = Pattern.compile("!3d(-?\\d{1,2}\\.\\d+)!4d(-?\\d{1,3}\\.\\d+)"),
			DIR_PIN = Pattern.compile("!1d(-?\\d{1,3}\\.\\d+)!2d(-?\\d{1,2}\\.\\d+)"),
			AT = Pattern.compile("@(-?\\d{1,2}\\.\\d+),(-?\\d{1,3}\\.\\d+)"),
			PARAM = Pattern.compile("[?&](?:destination|daddr|q|query|ll|sll)=([^&#]+)"),
			DIR = Pattern.compile("/maps/dir/([^?#]*)"), PLACE = Pattern.compile("/maps/(?:place|search)/([^/@?#]+)");

	/** Uzun harita adresinden hedef: "39.92,32.85" ya da adres yazısı; bulunamazsa null. */
	@Nullable
	static String destOf(@Nullable String url) {
		if (url == null) return null;
		Matcher m;
		if ((m = DIR.matcher(url)).find()) { // yol tarifi: son iğne ya da son durak
			String pin = null;
			Matcher k = DIR_PIN.matcher(url);
			while (k.find()) pin = k.group(2) + "," + k.group(1);
			if (pin != null) return pin;
			String last = null;
			for (String s : m.group(1).split("/")) {
				if (s.startsWith("@") || s.startsWith("data=")) break;
				if (!s.isEmpty()) last = s;
			}
			if (last != null) return text(last);
		}
		String pin = null;
		m = PIN.matcher(url);
		while (m.find()) pin = m.group(1) + "," + m.group(2);
		if (pin != null) return pin;
		m = PARAM.matcher(url);
		while (m.find()) {
			String t = text(m.group(1));
			if (!t.isEmpty() && !t.matches("0(\\.0+)?,\\s*0(\\.0+)?")) return t;
		}
		if ((m = PLACE.matcher(url)).find()) return text(m.group(1));
		if ((m = AT.matcher(url)).find()) return m.group(1) + "," + m.group(2);
		return null;
	}

	private static String text(String s) {
		try {
			return java.net.URLDecoder.decode(s, "UTF-8").trim();
		} catch (Exception ex) {
			return s;
		}
	}

	/** Paylaşılan yazıdaki yer adı: bağlantıdan önceki ilk dolu satır; yoksa null. */
	@Nullable
	static String nameOf(String text) {
		for (String s : text.split("\\R")) {
			String t = s.replaceAll("https?://\\S+", "").trim();
			if (!t.isEmpty()) return t;
		}
		return null;
	}

	/** Kısa bağlantıyı açar ve hedefi verir; {@code done} ana iş parçacığında çağrılır (bulunamazsa null). */
	static void resolve(String url, String text, java.util.function.Consumer<String> done) {
		NET.submit(() -> {
			String at = url, dest = null;
			try {
				for (int i = 0; i < 7; i++) {
					String l = at.toLowerCase(Locale.ROOT);
					if (l.contains("consent.google")) { // onay sayfası: asıl adres "continue" içinde
						Matcher c = Pattern.compile("[?&]continue=([^&]+)").matcher(at);
						if (c.find()) at = text(c.group(1));
					}
					dest = destOf(at);
					if ((dest != null) || !at.startsWith("http")) break;
					java.net.HttpURLConnection h = (java.net.HttpURLConnection) new java.net.URL(at.replaceFirst("^http:", "https:")).openConnection();
					h.setInstanceFollowRedirects(false);
					h.setConnectTimeout(8000);
					h.setReadTimeout(8000);
					String to;
					try {
						int code = h.getResponseCode();
						to = ((code >= 300) && (code < 400)) ? h.getHeaderField("Location") : null;
					} finally {
						h.disconnect();
					}
					if (to == null) break;
					at = new java.net.URL(new java.net.URL(at), to).toString();
				}
			} catch (Throwable ex) {
				YoldaLog.add("Paylaşılan yer açılamadı: " + ex.getClass().getSimpleName());
			}
			if (dest == null) { // bağlantı bir şey vermedi: yazıdaki ad ve adres
				List<String> l = new ArrayList<>();
				for (String s : text.split("\\R")) {
					String t = s.replaceAll("https?://\\S+", "").trim();
					if (!t.isEmpty()) l.add(t);
				}
				if (!l.isEmpty()) dest = l.get(l.size() - 1);
			}
			String d = dest;
			App.get().getHandler().post(() -> done.accept(d));
		});
	}
}
