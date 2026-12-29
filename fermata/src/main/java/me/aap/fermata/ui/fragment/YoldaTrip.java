package me.aap.fermata.ui.fragment;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import me.aap.fermata.ui.view.YoldaStyle;
import me.aap.utils.app.App;

/**
 * Yarım kalan yolculuk: tarif sürerken araç kapanır ya da uygulama kapanırsa hedef ve kalan duraklar unutulmasın.
 * Varınca ya da tarif bitirilince silinir; Navigasyon sayfasında "Yarım kaldı" kartı ve sesle "yola devam et" açar.
 */
record YoldaTrip(String name, double lat, double lon, List<YoldaRoute.Stop> stops, long at) {
	private static final String KEY = "nav_trip";
	/** Bundan eski yolculuk önerilmez. */
	static final long OLD = 12 * 3_600_000L;
	/** Hedefe bu kadar (m) yakınsa zaten varılmış demektir. */
	static final int THERE = 400;

	String encode() {
		try {
			JSONArray a = new JSONArray();
			for (YoldaRoute.Stop s : stops) a.put(new JSONObject().put("n", s.name()).put("a", s.lat()).put("o", s.lon()));
			return new JSONObject().put("n", name).put("a", lat).put("o", lon).put("t", at).put("s", a).toString();
		} catch (JSONException ex) {
			return "";
		}
	}

	@Nullable
	static YoldaTrip decode(@Nullable String s) {
		if ((s == null) || s.isEmpty()) return null;
		try {
			JSONObject j = new JSONObject(s);
			JSONArray a = j.getJSONArray("s");
			List<YoldaRoute.Stop> l = new ArrayList<>();
			for (int i = 0; i < a.length(); i++) {
				JSONObject x = a.getJSONObject(i);
				l.add(new YoldaRoute.Stop(x.getString("n"), x.getDouble("a"), x.getDouble("o"), 0));
			}
			return new YoldaTrip(j.getString("n"), j.getDouble("a"), j.getDouble("o"), l, j.getLong("t"));
		} catch (JSONException ex) {
			return null;
		}
	}

	/** Sürdürülecek yolculuk mu: yeni ve hedefine daha varılmamış ({@code me}: bilinmiyorsa null). */
	boolean worth(long now, @Nullable double[] me) {
		if ((now - at > OLD) || (now < at - 60_000)) return false;
		return (me == null) || (YoldaRadarCore.dist(me[0], me[1], lat, lon) > THERE);
	}

	/** Az önce sürüyordu: uygulama kapanıp açıldıysa sorulmadan sürdürülür. */
	boolean fresh(long now) {
		return (now >= at - 60_000) && (now - at < 20 * 60_000L);
	}

	String dest() {
		return String.format(java.util.Locale.ROOT, "%.6f,%.6f", lat, lon);
	}

	private static SharedPreferences prefs(Context ctx) {
		return ctx.getApplicationContext().getSharedPreferences(YoldaStyle.PREFS, Context.MODE_PRIVATE);
	}

	static void save(Context ctx, YoldaRoute.Plan p, String name, List<YoldaRoute.Stop> left) {
		int n = p.pts().length;
		if (n < 2) return;
		prefs(ctx).edit().putString(KEY, new YoldaTrip(name, p.pts()[n - 2], p.pts()[n - 1], left, System.currentTimeMillis()).encode()).apply();
	}

	static void clear() {
		prefs(App.get()).edit().remove(KEY).apply();
	}

	/** Yarım kalan yolculuk; yoksa, eskiyse, hedefe varılmışsa ya da tarif sürüyorsa null. */
	@Nullable
	static YoldaTrip pending(Context ctx) {
		if (YoldaGuide.active()) return null;
		YoldaTrip t = decode(prefs(ctx).getString(KEY, null));
		return ((t != null) && t.worth(System.currentTimeMillis(), YoldaGuide.me())) ? t : null;
	}

	@VisibleForTesting
	static void putForTest(Context ctx, @Nullable YoldaTrip t) {
		prefs(ctx).edit().putString(KEY, (t == null) ? null : t.encode()).commit();
	}
}
