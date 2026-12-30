package me.aap.fermata.ui.fragment;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import me.aap.fermata.ui.view.YoldaStyle;

/** Kayıtlı yerlerim: Ev ve İş dışında adıyla saklanan yerler. Yalnız bu telefonda durur. */
final class YoldaSaved {
	/** {@code dest}: yol tarifi hedefi (çoğu zaman "41.0,29.0"), {@code about}: adın altında yazan. */
	record Place(String name, String dest, String about) {
	}

	private static final String KEY = "nav_saved";
	static final int MAX = 30, NAME_MAX = 40;
	/** Bu kadar (m) yakındaki iki nokta aynı yerdir. */
	private static final int SAME = 40;
	/**
	 * Addan sonra kalabilecek ekler (yönelme ekini komut zaten ayırır): "annemin evi", "annemler", "annemlerin evi". Harfler
	 * sadeleştirilmiş. Çoğul yalnız uzun adda: "Ada" kayıtlıyken "adalara git" o yer değildir.
	 */
	private static final Pattern HOUSE = Pattern.compile("['’]?[ny]?[iu]n evi?n?"), PLURAL = Pattern.compile("['’]?l[ae]r([iu]n( evi?n?)?)?");

	private YoldaSaved() {
	}

	static List<Place> list(Context ctx) {
		return decode(ctx.getApplicationContext().getSharedPreferences(YoldaStyle.PREFS, Context.MODE_PRIVATE).getString(KEY, null));
	}

	private static void save(Context ctx, List<Place> l) {
		ctx.getApplicationContext().getSharedPreferences(YoldaStyle.PREFS, Context.MODE_PRIVATE).edit().putString(KEY, encode(l)).apply();
	}

	static void add(Context ctx, Place p) {
		save(ctx, put(list(ctx), p));
	}

	static void remove(Context ctx, String dest) {
		save(ctx, drop(list(ctx), dest));
	}

	@Nullable
	static Place of(Context ctx, @Nullable String dest) {
		return find(list(ctx), dest);
	}

	static List<Place> decode(@Nullable String s) {
		List<Place> l = new ArrayList<>();
		if (s == null) return l;
		try {
			JSONArray a = new JSONArray(s);
			for (int i = 0; i < a.length(); i++) {
				JSONObject o = a.getJSONObject(i);
				String n = o.optString("n"), d = o.optString("d");
				if (!n.isEmpty() && !d.isEmpty()) l.add(new Place(n, d, o.optString("a")));
			}
		} catch (Exception ignored) { // bozuk kayıt: okunabilen kadarı
		}
		return l;
	}

	static String encode(List<Place> l) {
		JSONArray a = new JSONArray();
		try {
			for (Place p : l) a.put(new JSONObject().put("n", p.name()).put("d", p.dest()).put("a", p.about()));
		} catch (Exception ignored) { // yazılar ve düz nesneler: olmaz
		}
		return a.toString();
	}

	/** Aynı yerse adı, aynı adsa yeri değişir ve sırası korunur; yeni yer başa gelir. */
	static List<Place> put(List<Place> l, Place p) {
		String n = p.name().trim().replaceAll("\\s+", " ");
		if (n.length() > NAME_MAX) n = n.substring(0, NAME_MAX).trim();
		if (n.isEmpty() || p.dest().isEmpty()) return l;
		Place q = new Place(n, p.dest(), p.about());
		List<Place> r = new ArrayList<>();
		boolean in = false;
		for (Place x : l) {
			if (!same(x.dest(), q.dest()) && !YoldaPlaceSuggest.fold(x.name()).equals(YoldaPlaceSuggest.fold(n))) r.add(x);
			else if (!in) {
				r.add(q);
				in = true;
			}
		}
		if (!in) r.add(0, q);
		return (r.size() > MAX) ? new ArrayList<>(r.subList(0, MAX)) : r;
	}

	static List<Place> drop(List<Place> l, String dest) {
		List<Place> r = new ArrayList<>();
		for (Place x : l) if (!same(x.dest(), dest)) r.add(x);
		return r;
	}

	@Nullable
	static Place find(List<Place> l, @Nullable String dest) {
		if (dest != null) for (Place x : l) if (same(x.dest(), dest)) return x;
		return null;
	}

	private static boolean same(@NonNull String a, @NonNull String b) {
		if (a.equals(b)) return true;
		double[] p = YoldaRouteRadars.parseLatLon(a), q = YoldaRouteRadars.parseLatLon(b);
		return (p != null) && (q != null) && (YoldaRadarCore.dist(p[0], p[1], q[0], q[1]) <= SAME);
	}

	/** Söylenen ya da yazılan ad kayıtlı bir yer mi: "annemlere", "yazlığa", "annemin evi". */
	@Nullable
	static Place said(List<Place> l, @Nullable String spoken) {
		if (spoken == null) return null;
		String s = YoldaPlaceSuggest.fold(spoken);
		if (s.isEmpty()) return null;
		Place best = null;
		int len = 0;
		for (Place p : l) {
			String n = YoldaPlaceSuggest.fold(p.name());
			if (n.equals(s)) return p;
			if ((n.length() < 3) || (n.length() <= len)) continue;
			String soft = n.endsWith("k") ? (n.substring(0, n.length() - 1) + "g") : n.endsWith("p") ? (n.substring(0, n.length() - 1) + "b")
					: n.endsWith("t") ? (n.substring(0, n.length() - 1) + "d") : n;
			if (!s.startsWith(n) && !s.startsWith(soft)) continue;
			String end = s.substring(n.length());
			if (!end.isEmpty() && !HOUSE.matcher(end).matches() && ((n.length() < 5) || !PLURAL.matcher(end).matches())) continue;
			best = p;
			len = n.length();
		}
		return best;
	}
}
