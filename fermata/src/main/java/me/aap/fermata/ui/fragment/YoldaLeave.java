package me.aap.fermata.ui.fragment;

import android.content.Context;

import org.json.JSONObject;

import java.util.List;
import java.util.Locale;

/**
 * "Ne zaman çıkayım?": varmak istenen saatten yolun süresi geri sayılır. TomTom anahtarı varsa süre o saatteki olağan
 * trafikle sorulur, yoksa şimdiki süre kullanılır.
 */
final class YoldaLeave {
	static final long QUARTER = 15 * 60_000L;

	/** Şimdi çıkılsa varılan saatten sonraki ilk çeyrek: bundan erkenine yetişilmez. */
	static long earliest(long now, int seconds) {
		long t = now + seconds * 1000L;
		return (t + QUARTER - 1) / QUARTER * QUARTER;
	}

	/** Seçilen saat en erkenden önceyse ona, bir günden uzaksa bir güne çekilir. */
	static long clamp(long arrive, long now, int seconds) {
		return Math.max(earliest(now, seconds), Math.min(arrive, earliest(now, seconds) + 24 * 3_600_000L));
	}

	/** Çıkış saati (dakikaya aşağı yuvarlanır: geç kalınmasın). */
	static long depart(long arrive, int seconds) {
		return (arrive - seconds * 1000L) / 60_000L * 60_000L;
	}

	/** Haber saati: çıkıştan 10 dakika önce; o da geçmişse çıkış anında. */
	static long remindAt(long depart, long now) {
		long t = depart - 10 * 60_000L;
		return (t > now + 30_000L) ? t : depart;
	}

	static String message(String name, long depart, long arrive, long remind) {
		return "Hatırlatma: " + ((remind < depart) ? "10 dakika sonra yola çık" : "yola çıkma vakti") + ". " + name + ", varış " + clock(arrive);
	}

	static String clock(long t) {
		return new java.text.SimpleDateFormat("HH:mm", Locale.ROOT).format(new java.util.Date(t));
	}

	static String url(String base, long arrive) throws Exception {
		String iso = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.ROOT).format(new java.util.Date(arrive));
		return base.replace("maxAlternatives=0&instructionsType=text&language=tr-TR&sectionType=traffic&sectionType=tollRoad&sectionType=lanes",
				"routeRepresentation=summaryOnly&arriveAt=" + java.net.URLEncoder.encode(iso, "UTF-8"));
	}

	static int parse(String json) throws Exception {
		return new JSONObject(json).getJSONArray("routes").getJSONObject(0).getJSONObject("summary").getInt("travelTimeInSeconds");
	}

	/** O saatte varmak için yolun süresi (sn); anahtar ya da ağ yoksa 0. Arka planda çağrılır. */
	static int ask(Context ctx, double[] from, YoldaRoute.Plan p, List<YoldaRoute.Stop> via, long arrive) {
		String key = YoldaTomTom.takeKey(ctx);
		if (key == null) return 0;
		try {
			double[] to = {p.pts()[p.pts().length - 2], p.pts()[p.pts().length - 1]};
			int[] code = new int[1];
			String s = YoldaTomTom.fetch(url(YoldaRoute.tomTomUrl(key, from[0], from[1], to[0], to[1], -1, 0, YoldaRoute.avoid(ctx), via), arrive), code);
			if (code[0] == 200) return parse(s);
			YoldaLog.add("Çıkış saati: TomTom yanıt vermedi (" + code[0] + ")");
		} catch (Exception ex) {
			YoldaLog.add("Çıkış saati sorulamadı: " + ex.getClass().getSimpleName());
		}
		return 0;
	}

	private YoldaLeave() {
	}
}
