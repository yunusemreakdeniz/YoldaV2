package me.aap.fermata.ui.fragment;

import android.app.Notification;
import android.app.PendingIntent;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Icon;
import android.os.Bundle;
import android.os.Looper;
import android.service.notification.StatusBarNotification;

import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import me.aap.utils.app.App;

/**
 * Google Maps arka planda yol tarif ederken onun yönlendirme bildirimini okur (tasarım: "Yolda · araçta Maps
 * dönüş kartı"). Mesaj okumanın aldığı bildirim erişimiyle çalışır, yeni izin yok. Okunan: sıradaki dönüşe
 * mesafe, ne yapılacağı (sokak), varış satırı ve Maps'in çizdiği dönüş oku. Yolda bunları Navigasyon kartında
 * ve başka sayfadayken üstteki yol şeridinde gösterir. Bildirim metni günlüğe yazılmaz.
 */
public final class YoldaMapsNav {
	public static final String MAPS = "com.google.android.apps.maps";
	/** Bu mesafenin altında kart "yaklaşıyor" görünümüne geçer (vurgu dolgusu, ilerleme çubuğu). */
	public static final int NEAR_M = 100;
	/** Varış kartı bu kadar kalır. */
	public static final long ARRIVAL_MS = 10_000;

	/** Sıradaki dönüş. */
	public record Guide(String dist, int meters, String street, @Nullable String eta, @Nullable Bitmap arrow,
											@Nullable PendingIntent open, @Nullable PendingIntent exit, long startedAt, int stepStart) {
		public boolean near() {
			return YoldaMapsNav.near(meters);
		}

		/** Bu adımda alınan yol (0..1): adım başındaki mesafeye göre. */
		public float progress() {
			return YoldaMapsNav.progress(meters, stepStart);
		}
	}

	/** Varış: hedefin adı (biliniyorsa) ve yolun süresi. */
	public record Arrival(@Nullable String where, long tookMs, long at) {
	}

	/** Bildirimden ayrıştırılan yazılar. */
	public record Parsed(String dist, int meters, String street, @Nullable String eta) {
	}

	@Nullable
	private static volatile Guide guide;
	@Nullable
	private static volatile Arrival arrival;
	/** Yolda'nın başlattığı son hedef (varış kartında adı yazılır). */
	@Nullable
	private static volatile String lastDest;
	private static final List<Runnable> listeners = new CopyOnWriteArrayList<>();

	private YoldaMapsNav() {
	}

	@Nullable
	public static Guide guide() {
		return guide;
	}

	/** Varış kartı gösterilecekse varış (10 sn sonra kendiliğinden düşer). */
	@Nullable
	public static Arrival arrival() {
		Arrival a = arrival;
		if ((a != null) && (System.currentTimeMillis() - a.at() > ARRIVAL_MS)) {
			arrival = null;
			return null;
		}
		return a;
	}

	/** Şu an gösterilecek bir şey (yönlendirme ya da varış) var mı. */
	public static boolean active() {
		return (guide != null) || (arrival() != null);
	}

	public static void onDestination(@Nullable String dest) {
		// ev / iş tahmini koordinatla gelir: adı yok, varışta yazılmaz
		lastDest = ((dest == null) || dest.isBlank() || dest.trim().matches("-?\\d+(\\.\\d+)?\\s*,\\s*-?\\d+(\\.\\d+)?"))
				? null : dest.trim();
	}

	public static void dismissArrival() {
		if (arrival == null) return;
		arrival = null;
		changed();
	}

	public static void addListener(Runnable r) {
		listeners.add(r);
	}

	public static void removeListener(Runnable r) {
		listeners.remove(r);
	}

	private static void changed() {
		if (Looper.myLooper() != Looper.getMainLooper()) {
			App.get().getHandler().post(YoldaMapsNav::changed);
			return;
		}
		for (Runnable r : listeners) {
			try {
				r.run();
			} catch (Throwable ex) {
				YoldaLog.add("Yol tarifi dinleyicisi: " + ex.getClass().getSimpleName());
			}
		}
	}

	/** Karta ya da şeride dokununca: araçta Android Auto'nun haritası, telefonda Maps'in yönlendirme ekranı. */
	public static void openMaps(me.aap.fermata.ui.activity.MainActivityDelegate a) {
		Context ctx = a.getContext();
		if (YoldaGuide.active()) { // tarif Yolda'nın kendisinden
			a.showFragment(me.aap.fermata.R.id.yolda_nav_fragment);
			return;
		}
		if (a.isCarActivity()) {
			NavFragment.carNav(a, null);
			return;
		}
		Guide g = guide;
		if ((g != null) && (g.open() != null)) {
			try {
				g.open().send();
				return;
			} catch (Exception ignore) { // bildirim kalkmış: uygulamayı aç
			}
		}
		try {
			android.content.Intent i = ctx.getPackageManager().getLaunchIntentForPackage(MAPS);
			if (i != null) ctx.startActivity(i.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK));
			else me.aap.fermata.ui.view.YoldaStyle.toast(ctx, "Google Maps bulunamadı");
		} catch (Exception ex) {
			me.aap.fermata.ui.view.YoldaStyle.toast(ctx, "Google Maps açılamadı");
		}
	}

	/** Maps'in "Çık" düğmesi (varsa): yol tarifini bitirir. */
	public static boolean exit() {
		if (YoldaGuide.active()) {
			YoldaGuide.stop();
			return true;
		}
		Guide g = guide;
		if ((g == null) || (g.exit() == null)) return false;
		try {
			g.exit().send();
			return true;
		} catch (Exception ex) {
			return false;
		}
	}

	// ---- bildirim ----

	/** Maps'in yönlendirme bildirimi mi (devam eden ya da navigasyon türünde). */
	static boolean isGuidance(StatusBarNotification sbn) {
		if (!MAPS.equals(sbn.getPackageName())) return false;
		Notification n = sbn.getNotification();
		return "navigation".equals(n.category) || ((n.flags & Notification.FLAG_ONGOING_EVENT) != 0);
	}

	static void onPosted(Context ctx, StatusBarNotification sbn) {
		if (isGuidance(sbn)) YoldaGuide.giveBack();
		if (YoldaGuide.active() && !YoldaGuide.following() && !YoldaGuide.there()) return; // Yolda'nın kendi tarifi sürüyor
		Notification n = sbn.getNotification();
		Bundle ex = n.extras;
		CharSequence title = ex.getCharSequence(Notification.EXTRA_TITLE);
		CharSequence text = ex.getCharSequence(Notification.EXTRA_TEXT);
		CharSequence sub = ex.getCharSequence(Notification.EXTRA_SUB_TEXT);
		CharSequence big = ex.getCharSequence(Notification.EXTRA_BIG_TEXT);
		if (!isGuidance(sbn)) {
			// tanı: Maps'ten gelen ama yol tarifi sayılmayan bildirim (kullanıcı: "izinler açık ama gelmiyor", 20 Ara)
			diag("Maps bildirimi yol tarifi sayılmadı (tür " + n.category + ", sürekli "
					+ ((n.flags & Notification.FLAG_ONGOING_EVENT) != 0) + ")", "g|" + n.category + "|" + n.flags);
			return;
		}
		if (isArrivalText(title) || isArrivalText(text)) {
			if (YoldaGuide.active()) YoldaGuide.arrived();
			else arrive();
			return;
		}
		Parsed p = parse(title, text, sub, big);
		if (YoldaGuide.there()) { // vardık; Haritalar'da yeni bir yolculuk başladıysa eskisi kalkar
			if ((p == null) || (YoldaMapsSync.left(p.eta()) < 500)) return;
			YoldaGuide.stop();
			YoldaMapsSync.reset();
		}
		if (YoldaGuide.active()) { // Haritalar'ın yolculuğu Yolda'nın haritasında da sürüyor: şeridi Yolda yazar
			if (p != null) YoldaMapsSync.check(p.eta());
			return;
		}
		if (p == null) { // "rota hesaplanıyor" gibi: önceki dönüş kalır
			diag("Maps yol tarifi okunamadı: başlık «" + cut(title) + "» · yazı «" + cut(text) + "» · alt «" + cut(sub)
					+ "»", "p|" + shape(title) + "|" + shape(text));
			return;
		}
		PendingIntent exit = null;
		if (n.actions != null) for (Notification.Action a : n.actions) {
			if ((a.title != null) && isExitText(a.title.toString())) exit = a.actionIntent;
		}
		update(p, arrowOf(ctx, n), n.contentIntent, exit);
	}

	static void onRemoved(StatusBarNotification sbn) {
		if (!isGuidance(sbn) || (guide == null)) return;
		if (YoldaGuide.active()) {
			if (!YoldaGuide.following()) return;
			if (YoldaGuide.left() <= 150) {
				YoldaGuide.arrived();
				YoldaMapsSync.reset();
			} else YoldaGuide.keep(App.get()); // telefon görüşmesinde bildirim kalkabiliyor: tarif kullanıcı bitirene dek sürer
			return;
		}
		Guide g = guide;
		// hedefe çok yakınken kalktıysa varış; değilse yol tarifi bırakıldı
		if ((g != null) && (g.meters() >= 0) && (g.meters() <= 150)) arrive();
		else stop();
	}

	private static void update(Parsed p, @Nullable Bitmap arrow, @Nullable PendingIntent open, @Nullable PendingIntent exit) {
		Guide old = guide;
		boolean first = (old == null);
		long started = first ? System.currentTimeMillis() : old.startedAt();
		int step = nextStepStart(first ? null : old.street(), first ? -1 : old.stepStart(), p.street(), p.meters());
		guide = new Guide(p.dist(), p.meters(), p.street(), p.eta(), arrow, open, exit, started, step);
		arrival = null;
		if (first) YoldaLog.add("Yol tarifi: Maps yönlendirmesi okunuyor");
		Guide g = guide;
		App.get().getHandler().post(() -> YoldaMapsSync.onGuide(App.get(), g, lastDest));
		changed();
	}

	/** Yolu Google Haritalar mı tarif ediyor (Yolda'nın kendi tarifi değil). */
	static boolean fromMaps() {
		return (guide != null) && !YoldaGuide.active();
	}

	/** Yolda'nın kendi yol tarifi ({@link YoldaGuide}): aynı kartlar, şerit ve kumanda onu da gösterir. */
	static void own(String dist, int meters, String what, String eta, @Nullable Bitmap arrow) {
		Guide old = guide;
		int step = nextStepStart((old == null) ? null : old.street(), (old == null) ? -1 : old.stepStart(), what, meters);
		guide = new Guide(dist, meters, what, eta, arrow, null, null, (old == null) ? System.currentTimeMillis() : old.startedAt(), step);
		arrival = null;
		changed();
	}

	static void ownArrive() {
		arrive();
	}

	static void ownStop() {
		guide = null;
		changed();
	}

	private static void arrive() {
		Guide g = guide;
		guide = null;
		long took = (g != null) ? (System.currentTimeMillis() - g.startedAt()) : 0;
		arrival = new Arrival(lastDest, took, System.currentTimeMillis());
		lastDest = null;
		YoldaLog.add("Yol tarifi: hedefe varıldı");
		YoldaMapsSync.reset();
		changed();
		App.get().getHandler().postDelayed(YoldaMapsNav::changed, ARRIVAL_MS + 200); // kart düşsün
	}

	private static void stop() {
		guide = null;
		YoldaLog.add("Yol tarifi: Maps yönlendirmesi bitti");
		YoldaMapsSync.reset();
		changed();
	}

	/** Maps'in dönüş oku (bildirimin büyük simgesi); yoksa null (kart yazıdan ok seçer). */
	@Nullable
	private static Bitmap arrowOf(Context ctx, Notification n) {
		try {
			Icon ic = n.getLargeIcon();
			if (ic == null) return null;
			Drawable d = ic.loadDrawable(ctx);
			if (d == null) return null;
			if (d instanceof BitmapDrawable bd) return bd.getBitmap();
			int w = Math.max(1, d.getIntrinsicWidth()), h = Math.max(1, d.getIntrinsicHeight());
			Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
			Canvas c = new Canvas(b);
			d.setBounds(0, 0, w, h);
			d.draw(c);
			return b;
		} catch (Throwable ex) {
			return null;
		}
	}

	/** Tanı satırları: aynı tür bir kez, en çok 30 sn'de bir. */
	private static final java.util.Set<String> diagSeen = java.util.Collections.synchronizedSet(new java.util.HashSet<>());
	private static long diagAt;

	private static void diag(String msg, String key) {
		long now = System.currentTimeMillis();
		if ((now - diagAt < 30_000) || !diagSeen.add(key)) return;
		if (diagSeen.size() > 50) diagSeen.clear();
		diagAt = now;
		YoldaLog.add("Yol tarifi: " + msg);
	}

	private static String cut(@Nullable CharSequence c) {
		String s = clean(c);
		return (s.length() > 60) ? (s.substring(0, 60) + "…") : s;
	}

	/** Yazının biçimi (rakamlar # ile): aynı biçimdeki bildirimler bir kez yazılsın. */
	private static String shape(@Nullable CharSequence c) {
		String s = cut(c).replaceAll("\\d", "#");
		return (s.length() > 20) ? s.substring(0, 20) : s;
	}

	// ---- ayrıştırma (birim testli) ----

	private static final Pattern DIST = Pattern.compile(
			"^\\s*(\\d+(?:[.,]\\d+)?)\\s*(km|m|mi|ft|yd|mil|metre)\\b\\.?", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
	private static final Pattern ETA = Pattern.compile(
			"(varış|\\beta\\b|\\d+\\s*(dk|sa|min|hr|h)\\b)", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

	/**
	 * Bildirimin yazılarından dönüş bilgisi. Maps sürüme göre mesafeyi başlığa ya da yazıya koyuyor; mesafe
	 * hangisindeyse o, öbürü (ya da mesafeden sonrası) ne yapılacağı, varış satırı alt yazı ya da uzun yazıda.
	 *
	 * @return mesafe bulunamazsa null
	 */
	@Nullable
	public static Parsed parse(@Nullable CharSequence title, @Nullable CharSequence text, @Nullable CharSequence sub,
														 @Nullable CharSequence big) {
		String t = clean(title), x = clean(text), s = clean(sub), b = clean(big);
		String dist = null, street = null;
		Matcher m;
		if ((m = DIST.matcher(t)).find()) {
			dist = m.group().trim();
			String rest = trimSep(t.substring(m.end()));
			street = !rest.isEmpty() ? rest : (!isEta(x) ? x : "");
		} else if ((m = DIST.matcher(x)).find()) {
			dist = m.group().trim();
			String rest = trimSep(x.substring(m.end()));
			street = !rest.isEmpty() ? rest : (!isEta(t) ? t : "");
		}
		if (dist == null) return null;
		int meters = meters(dist);
		if (meters < 0) return null;
		String eta = null;
		for (String c : new String[]{s, x, b}) {
			if (!c.isEmpty() && !c.equals(street) && isEta(c) && !DIST.matcher(c).lookingAt()) {
				eta = c;
				break;
			}
		}
		if (street.isEmpty() && !b.isEmpty() && !b.equals(eta)) street = b.split("\n")[0].trim();
		return new Parsed(normDist(dist), meters, street, eta);
	}

	/** "300 m" → 300, "1,4 km" → 1400, "0.5 mi" → 805, "500 ft" → 152; anlaşılmazsa -1. */
	public static int meters(@Nullable String dist) {
		if (dist == null) return -1;
		Matcher m = DIST.matcher(dist);
		if (!m.find()) return -1;
		double v;
		try {
			v = Double.parseDouble(m.group(1).replace(',', '.'));
		} catch (NumberFormatException ex) {
			return -1;
		}
		String u = m.group(2).toLowerCase(Locale.ROOT);
		double k = switch (u) {
			case "km" -> 1000;
			case "mi", "mil" -> 1609.344;
			case "ft" -> 0.3048;
			case "yd" -> 0.9144;
			default -> 1;
		};
		return (int) Math.round(v * k);
	}

	/** Gösterim: "300 m", "1,4 km" (sayı ile birim arasında tek boşluk). */
	static String normDist(String d) {
		Matcher m = DIST.matcher(d);
		if (!m.find()) return d.trim();
		String u = m.group(2).toLowerCase(Locale.ROOT);
		if (u.equals("metre")) u = "m";
		return m.group(1) + " " + u;
	}

	/** Mesafenin sayısı ve birimi ayrı (kartta sayı büyük, birim küçük). */
	public static String[] distParts(String dist) {
		int i = dist.lastIndexOf(' ');
		return (i > 0) ? new String[]{dist.substring(0, i), dist.substring(i + 1)} : new String[]{dist, ""};
	}

	public static boolean near(int meters) {
		return (meters >= 0) && (meters <= NEAR_M);
	}

	/** Bu adımda alınan yol (0..1); adım başı bilinmiyorsa son 100 m'ye göre. */
	public static float progress(int meters, int stepStart) {
		if (meters < 0) return 0f;
		int from = Math.max(stepStart, NEAR_M);
		if (from <= 0) return 1f;
		return Math.max(0f, Math.min(1f, 1f - meters / (float) from));
	}

	/** Yeni adımın başındaki mesafe: yön (sokak) değişti ya da mesafe büyüdüyse yeni adım başlar. */
	static int nextStepStart(@Nullable String oldStreet, int oldStart, String street, int meters) {
		if ((oldStreet == null) || (oldStart < 0) || !oldStreet.equals(street) || (meters > oldStart)) return meters;
		return oldStart;
	}

	static boolean isArrivalText(@Nullable CharSequence c) {
		if (c == null) return false;
		String s = c.toString().toLowerCase(new Locale("tr"));
		return s.contains("vardınız") || s.contains("hedefe ulaştınız") || s.contains("hedefinize ulaştınız")
				|| s.startsWith("you have arrived") || s.startsWith("you've arrived") || s.startsWith("arrived");
	}

	static boolean isExitText(String s) {
		String l = s.toLowerCase(new Locale("tr"));
		return l.contains("çık") || l.contains("bitir") || l.contains("durdur") || l.contains("exit") || l.contains("stop")
				|| l.contains("end");
	}

	/** Dönüş yönü (Maps'in oku yoksa): -1 sol, 1 sağ, 0 düz. */
	public static int turnOf(@Nullable String street) {
		if (street == null) return 0;
		String s = street.toLowerCase(new Locale("tr"));
		if (s.contains("sağa") || s.contains("sağdan") || s.contains("right")) return 1;
		if (s.contains("sola") || s.contains("soldan") || s.contains("left")) return -1;
		return 0;
	}

	private static boolean isEta(String s) {
		return !s.isEmpty() && ETA.matcher(s).find();
	}

	private static String clean(@Nullable CharSequence c) {
		// tüm boşluk türleri (dar bölünmez boşluk U+202F dahil: yeni Android sayı ile birim arasına koyabiliyor, önceden
		// mesafe okunamaz, yol tarifi görünmezdi) tek boşluğa; yön işaretleri atılır
		return (c == null) ? "" : c.toString().replaceAll("[\\p{Zs}\\t\\r\\n]+", " ")
				.replaceAll("[\\u200B-\\u200F\\u202A-\\u202E\\u2066-\\u2069\\u061C\\uFEFF]", "")
				.replaceAll(" +", " ").trim();
	}

	private static String trimSep(String s) {
		return s.replaceAll("^[\\s·•,\\-–—:]+", "").trim();
	}

	// ---- testler ----

	/** Test: Maps bildirimi gelmiş gibi. */
	@VisibleForTesting
	public static void simulate(@Nullable String title, @Nullable String text, @Nullable String sub) {
		if (isArrivalText(title) || isArrivalText(text)) {
			arrive();
			return;
		}
		Parsed p = parse(title, text, sub, null);
		if (p != null) update(p, null, null, null);
	}

	/** Test: Maps bildirimi kalkmış gibi. */
	@VisibleForTesting
	public static void simulateRemoved() {
		Guide g = guide;
		if (g == null) return;
		if ((g.meters() >= 0) && (g.meters() <= 150)) arrive();
		else stop();
	}

	@VisibleForTesting
	public static void reset() {
		guide = null;
		arrival = null;
		lastDest = null;
		YoldaMapsSync.reset();
		changed();
	}
}
