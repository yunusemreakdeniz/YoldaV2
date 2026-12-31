package me.aap.fermata.ui.fragment;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Spor kartı: Süper Lig'in son sonuçları ve sıradaki maçları (ESPN'in aylık fikstürü, 30 dakika önbellek; yanıt vermezse
 * TheSportsDB'nin herkese açık deneme anahtarı). Tuttuğun takım seçilirse onun maçları öne gelir. Skorlar canlı değildir.
 */
public final class YoldaSports {
	private static final String PREFS = "yolda_sports";
	static final String LEAGUE = "4339"; // Türkiye Süper Lig
	// eski "3" deneme anahtarı servis tarafından kapatıldı (403); yeni herkese açık deneme anahtarı "123"
	private static final String API = "https://www.thesportsdb.com/api/v1/json/123/";
	private static final java.time.ZoneId TR = java.time.ZoneId.of("Europe/Istanbul");
	/** ESPN'in herkese açık, anahtarsız Süper Lig fikstürü (gün ya da ay; tarih aralığı kabul etmiyor). */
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
			String t = YoldaChannelAlt.norm(turkish(team)); // eski sürümde seçilen "Istanbul Basaksehir" de tutar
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
			String date = e.optString("dateEvent", ""), utc = e.optString("strTimestamp", "");
			if ((utc.length() >= 16) && !time.isEmpty() && !"00:00".equals(time)) try { // TheSportsDB saati UTC verir: maçlar 3 saat erken yazıyordu
				java.time.ZonedDateTime z = java.time.LocalDateTime.parse(utc.substring(0, 16)).atOffset(java.time.ZoneOffset.UTC).atZoneSameInstant(TR);
				date = z.toLocalDate().toString();
				time = String.format(java.util.Locale.ROOT, "%02d:%02d", z.getHour(), z.getMinute());
			} catch (java.time.DateTimeException ignore) {
			}
			out.add(new Match(e.optString("strHomeTeam"), e.optString("strAwayTeam"), num(hs), num(as), date, "00:00".equals(time) ? "" : time));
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
			String[] got = fromEspn(); // bütün fikstür; TheSportsDB ücretsiz anahtarla yalnız bir geçmiş, bir sıradaki maç veriyor
			if (got == null) try {
				got = new String[]{YoldaInfo.get(API + "eventspastleague.php?id=" + LEAGUE),
						YoldaInfo.get(API + "eventsnextleague.php?id=" + LEAGUE)};
				if (parse(got[0]).isEmpty() && parse(got[1]).isEmpty()) throw new java.io.IOException("boş yanıt");
			} catch (Throwable ex) {
				YoldaLog.add("Spor sonuçları alınamadı (TheSportsDB): " + ex.getClass().getSimpleName() + " " + ex.getMessage());
				got = null;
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
			String today = java.time.LocalDate.now(TR).toString();
			next.removeIf(m -> !m.date().isEmpty() && (m.date().compareTo(today) < 0)); // eski kayıtta oynanıp bitmiş maç "sıradaki" kalmasın
		} catch (Throwable ignore) {
		}
		String t = team(ctx);
		if (t != null) {
			past.sort((a, b) -> Boolean.compare(b.has(t), a.has(t)));
			next.sort((a, b) -> Boolean.compare(b.has(t), a.has(t)));
		}
		past = cut(past);
		next = cut(next);
		memo = new List[]{past, next};
		memoAt = at;
		memoTeam = t;
		return new List[]{new ArrayList<>(past), new ArrayList<>(next)};
	}

	/** Kartın alt satırı: büyük yazılan maçtan sonra sıradaki maç; yoksa bir önceki sonuç. */
	@Nullable
	static Match second(List<Match>[] ms) {
		if (ms[0].isEmpty()) return (ms[1].size() > 1) ? ms[1].get(1) : null;
		return !ms[1].isEmpty() ? ms[1].get(0) : (ms[0].size() > 1) ? ms[0].get(1) : null;
	}

	/** İki haftalık maç yeter (18 takım); uzun liste sayfayı doldurmasın. */
	private static List<Match> cut(List<Match> l) {
		return (l.size() > 18) ? new ArrayList<>(l.subList(0, 18)) : l;
	}

	/** İstenecek aylar (yyyyMM): üç hafta öncesinden beş hafta sonrasına. */
	static List<String> months(java.time.LocalDate today) {
		List<String> l = new ArrayList<>();
		java.time.YearMonth end = java.time.YearMonth.from(today.plusDays(35));
		for (java.time.YearMonth m = java.time.YearMonth.from(today.minusDays(21)); !m.isAfter(end); m = m.plusMonths(1))
			l.add(m.toString().replace("-", ""));
		return l;
	}

	/** ESPN'in anahtarsız aylık fikstürü. Hiç maç gelmezse null. */
	@Nullable
	private static String[] fromEspn() {
		List<String> got = new ArrayList<>();
		for (String ym : months(java.time.LocalDate.now(TR))) {
			try {
				got.add(YoldaInfo.get(ESPN + "?dates=" + ym + "&limit=100"));
			} catch (Throwable ex) {
				YoldaLog.add("Spor (ESPN) " + ym + ": " + ex.getMessage());
				return null; // eksik ay "sıradaki maç"ı yanlış gösterir: öbür kaynağa geçilir
			}
		}
		try {
			String[] r = espnToEvents(got, TR);
			return (parse(r[0]).isEmpty() && parse(r[1]).isEmpty()) ? null : r;
		} catch (Throwable ex) {
			YoldaLog.add("Spor (ESPN) ayrıştırılamadı: " + ex.getMessage());
			return null;
		}
	}

	/** ESPN takım adlarını Türkçe harfsiz yazar: "Besiktas" → "Beşiktaş". Bilinmeyen ad olduğu gibi kalır. */
	private static final String[] NAMES = {"Fenerbahçe", "Beşiktaş", "Göztepe", "Çaykur Rizespor", "Gençlerbirliği", "Eyüpspor", "Kasımpaşa",
			"Fatih Karagümrük", "Ümraniyespor", "Iğdır FK", "Bandırmaspor", "İstanbulspor", "Ankaragücü", "Çorum FK", "Keçiörengücü", "Boluspor",
			"Bodrum FK", "Şanlıurfaspor", "Esenler Erokspor", "Elazığspor"};

	static String turkish(String s) {
		String n = YoldaChannelAlt.norm(s);
		if (n.startsWith("istanbulb")) return "Başakşehir"; // Istanbul BB, Istanbul Basaksehir
		if (n.equals("erzurumbb") || n.equals("erzurum")) return "Erzurumspor";
		if (n.equals("amedsfk")) return "Amedspor";
		if (n.equals("rizespor")) return "Çaykur Rizespor";
		if (n.equals("karagumruk")) return "Fatih Karagümrük";
		if (n.equals("gaziantepfk")) return "Gaziantep";
		for (String t : NAMES) if (YoldaChannelAlt.norm(t).equals(n)) return t;
		return s;
	}

	/**
	 * ESPN yanıtlarını TheSportsDB biçimine çevirir: {oynanmış (eskiden yeniye), oynanacak}. Yalnız biten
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
				JSONObject st = e.getJSONObject("status").getJSONObject("type");
				if (st.optString("name").matches(".*(POSTPONED|CANCELED|ABANDONED|SUSPENDED).*")) continue; // ertelenen maç 0-0 bitmiş görünmesin
				JSONArray cs = e.getJSONArray("competitions").getJSONObject(0).getJSONArray("competitors");
				String home = "", away = "", hs = "", as = "";
				for (int j = 0; j < cs.length(); j++) {
					JSONObject c = cs.getJSONObject(j);
					JSONObject tm = c.getJSONObject("team");
					String name = turkish(tm.optString("displayName", tm.optString("shortDisplayName"))); // kısa ad kesik geliyor ("Genclerbirli")
					if ("home".equals(c.optString("homeAway"))) {
						home = name;
						hs = c.optString("score", "");
					} else {
						away = name;
						as = c.optString("score", "");
					}
				}
				boolean done = "post".equals(st.optString("state"));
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
