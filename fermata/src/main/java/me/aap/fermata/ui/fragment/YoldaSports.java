package me.aap.fermata.ui.fragment;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Spor kartı: Süper Lig'in son sonuçları ve sıradaki maçları (TheSportsDB, herkese açık deneme anahtarı; günde
 * az istek, 30 dakika önbellek; TheSportsDB yanıt vermezse ESPN). Tuttuğun takım seçilirse onun maçları öne gelir. Skorlar canlı değildir.
 */
public final class YoldaSports {
	private static final String PREFS = "yolda_sports";
	static final String LEAGUE = "4339"; // Türkiye Süper Lig
	// eski "3" deneme anahtarı servis tarafından kapatıldı (403); yeni herkese açık deneme anahtarı "123"
	private static final String API = "https://www.thesportsdb.com/api/v1/json/123/";
	/** Yedek: ESPN'in herkese açık, anahtarsız Süper Lig fikstürü (gün gün; tarih aralığı kabul etmiyor). */
	private static final String ESPN = "https://site.api.espn.com/apis/site/v2/sports/soccer/tur.1/scoreboard";

	/** Maç: ev, deplasman, skorlar (oynanmadıysa -1), tarih (yyyy-MM-dd), saat (HH:mm, boş olabilir). */
	public record Match(String home, String away, int hs, int as, String date, String time) {
		public boolean played() {
			return (hs >= 0) && (as >= 0);
		}

		public String line() {
			return played() ? (home + " " + hs + "-" + as + " " + away) : (home + " - " + away + " · " + day(date) + (time.isEmpty() ? "" : (" " + time)));
		}

		/** yyyy-MM-dd → "20 Ara" (ay.gün "12.20" okunurken karışıyordu). */
		public static String day(String d) {
			try {
				java.util.Date dt = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.ROOT).parse(d);
				return (dt == null) ? d : new java.text.SimpleDateFormat("d MMM", new java.util.Locale("tr")).format(dt);
			} catch (Exception ex) {
				return d;
			}
		}

		boolean has(String team) {
			String t = YoldaChannelAlt.norm(team);
			return !t.isEmpty() && (YoldaChannelAlt.norm(home).contains(t) || YoldaChannelAlt.norm(away).contains(t));
		}
	}

	private YoldaSports() {
	}

	static List<Match> parse(String json) throws Exception {
		JSONArray ev = new JSONObject(json).optJSONArray("events");
		List<Match> out = new ArrayList<>();
		if (ev == null) return out;
		for (int i = 0; i < ev.length(); i++) {
			JSONObject e = ev.getJSONObject(i);
			String hs = e.optString("intHomeScore", ""), as = e.optString("intAwayScore", "");
			String time = e.optString("strTime", "");
			if (time.length() >= 5) time = time.substring(0, 5);
			out.add(new Match(e.optString("strHomeTeam"), e.optString("strAwayTeam"), num(hs), num(as), e.optString("dateEvent", ""),
					"00:00".equals(time) ? "" : time));
		}
		return out;
	}

	private static int num(String s) {
		try {
			return ((s == null) || s.isEmpty() || "null".equals(s)) ? -1 : Integer.parseInt(s.trim());
		} catch (NumberFormatException ex) {
			return -1;
		}
	}

	private static SharedPreferences prefs(Context ctx) {
		return ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
	}

	@Nullable
	public static String team(Context ctx) {
		return prefs(ctx).getString("team", null);
	}

	public static void setTeam(Context ctx, @Nullable String t) {
		SharedPreferences.Editor e = prefs(ctx).edit();
		if ((t == null) || t.trim().isEmpty()) e.remove("team");
		else e.putString("team", t.trim());
		e.apply();
	}

	/** Son sonuçlar ve sıradaki maçlar: {son, sıradaki}; tutulan takımınki öne. Arka planda çağır (30 dk önbellek). */
	@SuppressWarnings("unchecked")
	public static List<Match>[] matches(Context ctx, boolean refresh) {
		SharedPreferences p = prefs(ctx);
		if (refresh && (System.currentTimeMillis() - p.getLong("at", 0) > 30 * 60_000L)) {
			String[] got = null;
			try {
				got = new String[]{YoldaInfo.get(API + "eventspastleague.php?id=" + LEAGUE),
						YoldaInfo.get(API + "eventsnextleague.php?id=" + LEAGUE)};
				if (parse(got[0]).isEmpty() && parse(got[1]).isEmpty()) throw new java.io.IOException("boş yanıt");
			} catch (Throwable ex) {
				YoldaLog.add("Spor sonuçları alınamadı (TheSportsDB): " + ex.getClass().getSimpleName() + " " + ex.getMessage()
						+ " · ESPN deneniyor");
				got = fromEspn();
			}
			if (got != null)
				p.edit().putString("past", got[0]).putString("next", got[1]).putLong("at", System.currentTimeMillis()).apply();
		}
		String t0 = team(ctx);
		long at = p.getLong("at", 0);
		if ((memo != null) && (memoAt == at) && java.util.Objects.equals(memoTeam, t0))
			return new List[]{new ArrayList<>(memo[0]), new ArrayList<>(memo[1])}; // aynı veri: yeniden ayrıştırma
		List<Match> past = new ArrayList<>(), next = new ArrayList<>();
		try {
			past = parse(p.getString("past", "{}"));
			java.util.Collections.reverse(past); // en yeni önce
			next = parse(p.getString("next", "{}"));
		} catch (Throwable ignore) {
		}
		String t = team(ctx);
		if (t != null) {
			past.sort((a, b) -> Boolean.compare(b.has(t), a.has(t)));
			next.sort((a, b) -> Boolean.compare(b.has(t), a.has(t)));
		}
		memo = new List[]{past, next};
		memoAt = at;
		memoTeam = t;
		return new List[]{new ArrayList<>(past), new ArrayList<>(next)};
	}

	/** Yedek kaynak: ESPN'in anahtarsız günlük fikstürü; dünden 3 gün sonrasına. Hiç gün gelmezse null. */
	@Nullable
	private static String[] fromEspn() {
		java.time.ZoneId tz = java.time.ZoneId.of("Europe/Istanbul");
		java.time.LocalDate today = java.time.LocalDate.now(tz);
		List<String> days = new ArrayList<>();
		for (int d = -3; d <= 3; d++) {
			String ymd = today.plusDays(d).toString().replace("-", "");
			try {
				days.add(YoldaInfo.get(ESPN + "?dates=" + ymd));
			} catch (Throwable ex) {
				YoldaLog.add("Spor (ESPN) " + ymd + ": " + ex.getMessage());
			}
		}
		if (days.isEmpty()) return null;
		try {
			return espnToEvents(days, tz);
		} catch (Throwable ex) {
			YoldaLog.add("Spor (ESPN) ayrıştırılamadı: " + ex.getMessage());
			return null;
		}
	}

	/**
	 * ESPN günlük yanıtlarını TheSportsDB biçimine çevirir: {oynanmış (eskiden yeniye), oynanacak}. Yalnız biten
	 * maçın skoru yazılır; süren maç sıradakilerde, skorsuz durur.
	 */
	static String[] espnToEvents(List<String> days, java.time.ZoneId tz) throws Exception {
		List<JSONObject> past = new ArrayList<>(), next = new ArrayList<>();
		java.util.Set<String> seen = new java.util.HashSet<>();
		for (String js : days) {
			JSONArray ev = new JSONObject(js).optJSONArray("events");
			if (ev == null) continue;
			for (int i = 0; i < ev.length(); i++) {
				JSONObject e = ev.getJSONObject(i);
				if (!seen.add(e.optString("id", e.optString("date") + i))) continue;
				JSONArray cs = e.getJSONArray("competitions").getJSONObject(0).getJSONArray("competitors");
				String home = "", away = "", hs = "", as = "";
				for (int j = 0; j < cs.length(); j++) {
					JSONObject c = cs.getJSONObject(j);
					String name = c.getJSONObject("team").optString("shortDisplayName", c.getJSONObject("team").optString("displayName"));
					if ("home".equals(c.optString("homeAway"))) {
						home = name;
						hs = c.optString("score", "");
					} else {
						away = name;
						as = c.optString("score", "");
					}
				}
				boolean done = "post".equals(e.getJSONObject("status").getJSONObject("type").optString("state"));
				java.time.ZonedDateTime when = java.time.OffsetDateTime.parse(e.getString("date").replaceAll("T(\\d\\d:\\d\\d)Z$", "T$1:00Z"))
						.atZoneSameInstant(tz);
				JSONObject o = new JSONObject().put("strHomeTeam", home).put("strAwayTeam", away)
						.put("intHomeScore", done ? hs : "").put("intAwayScore", done ? as : "")
						.put("dateEvent", when.toLocalDate().toString())
						.put("strTime", String.format(java.util.Locale.ROOT, "%02d:%02d:00", when.getHour(), when.getMinute()))
						.put("t", when.toEpochSecond());
				(done ? past : next).add(o);
			}
		}
		java.util.Comparator<JSONObject> byTime = java.util.Comparator.comparingLong(o -> o.optLong("t"));
		past.sort(byTime);
		next.sort(byTime);
		return new String[]{new JSONObject().put("events", new JSONArray(past)).toString(),
				new JSONObject().put("events", new JSONArray(next)).toString()};
	}

	private static volatile List<Match>[] memo;
	private static volatile long memoAt;
	private static volatile String memoTeam;
}
