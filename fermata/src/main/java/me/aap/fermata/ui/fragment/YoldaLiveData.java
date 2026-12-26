package me.aap.fermata.ui.fragment;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import me.aap.fermata.media.engine.YoldaEq;
import me.aap.fermata.ui.view.YoldaArt;
import me.aap.fermata.media.yt.YtMusic;
import me.aap.fermata.ui.view.YoldaLive;
import me.aap.fermata.ui.view.YoldaLive.Data;
import me.aap.fermata.ui.view.YoldaStyle;

/** Kartların canlı göstergelerinin verisi: hepsi eldeki (önbellekteki) gerçek bilgiden; bilgi yoksa null (kart süs çizimini gösterir). */
public final class YoldaLiveData {
	private static final int RED = 0xFFF87171, AMBER = 0xFFFBBF24, GREEN = 0xFF4ADE80;
	private static final double AROUND_M = 5000;

	/** Testler için: verilen türlerin göstergesi buradan gelir. */
	@Nullable
	public static java.util.Map<String, Data> forTest;

	private YoldaLiveData() {
	}

	@Nullable
	public static Data of(Context ctx, String type, @Nullable YoldaWeather.Now weather, @Nullable YoldaTraffic.Eta home, @Nullable YoldaTraffic.Eta work, String nowType) {
		if ((forTest != null) && forTest.containsKey(type)) return forTest.get(type);
		try {
			return switch (type) {
				case YoldaDeck.WEATHER -> weather(weather);
				case YoldaDeck.TRAFFIC -> traffic(home, work);
				case YoldaDeck.TRIPS -> trips(ctx);
				case YoldaDeck.PRAYER -> prayer(YoldaInfo.prayers(ctx, false), minuteNow());
				case YoldaDeck.PARK -> {
					double[] pk = YoldaRadar.park(ctx);
					yield (pk == null) ? null : toward(pk[0], pk[1]);
				}
				case YoldaDeck.PHARMACY -> {
					YoldaPharmacy.Near n = YoldaPharmacy.nearest(ctx);
					yield (n == null) ? null : toward(n.lat(), n.lon());
				}
				case YoldaDeck.CHARGER -> {
					List<YoldaNearby.Spot> l = NearbyFragment.lastChargers;
					yield l.isEmpty() ? null : toward(l.get(0).lat(), l.get(0).lon());
				}
				case YoldaDeck.RADAR -> radars(YoldaRadar.cams(), YoldaRadar.lat, YoldaRadar.lon, head());
				case YoldaDeck.FX -> fx(ctx);
				case YoldaDeck.QUAKE -> quakes(YoldaQuake.cached());
				case YoldaDeck.FUEL -> fuel(ctx);
				case YoldaDeck.CALENDAR -> YoldaCalendar.hasPermission(ctx) ? hours(YoldaCalendar.upcomingCached(ctx), System.currentTimeMillis()) : null;
				case YoldaDeck.CARCARE -> care(ctx);
				case YoldaDeck.NOTES -> remind(YoldaNotes.reminders(ctx), System.currentTimeMillis());
				case YoldaDeck.SPORTS -> form(YoldaSports.matches(ctx, false)[0], YoldaSports.team(ctx));
				case YoldaDeck.STATUS -> battery(StatusFragment.battery(ctx));
				case YoldaDeck.EQ -> eq(YoldaEq.gains(ctx, YoldaEq.current(ctx)));
				case YoldaDeck.RESUME -> resume(YoldaPlayHistory.all(ctx));
				case YoldaDeck.MUSIC, YoldaDeck.TV, YoldaDeck.RADIO, YoldaDeck.YOUTUBE -> YoldaArt.playing() && type.equals(nowType) ? new Data(YoldaLive.SOUND, new float[]{1}) // şu an bu kart çalıyor: sesle oynayan çubuklar
						: switch (type) {
							case YoldaDeck.MUSIC -> covers(MusicFragment.recent(ctx));
							case YoldaDeck.YOUTUBE -> covers(YoutubeHomeFragment.picks(ctx));
							case YoldaDeck.TV -> screens(YoldaPlayHistory.all(ctx));
							default -> dial(YoldaPlayHistory.all(ctx));
						};
				case YoldaDeck.PODCAST -> {
					List<String> l = new java.util.ArrayList<>();
					for (YoldaPodcast.Show s : YoldaPodcast.subscriptions(ctx)) if ((s.art() != null) && !s.art().isEmpty() && (l.size() < 3)) l.add(s.art() + "\t");
					yield l.isEmpty() ? null : new Data(YoldaLive.PICS, new float[]{1}, -1, 0, String.join("\n", l));
				}
				default -> null;
			};
		} catch (Throwable ex) { // gösterge kartı asla bozmasın
			return null;
		}
	}

	/** Son üç şarkının kapağı / videonun resmi: "adres⇥ad" satırları. */
	@Nullable
	static Data covers(List<YtMusic.Track> l) {
		StringBuilder b = new StringBuilder();
		int n = 0;
		for (YtMusic.Track t : l) {
			if ((t.thumb() == null) || t.thumb().isEmpty()) continue;
			b.append((n > 0) ? "\n" : "").append(t.thumb()).append('\t').append(t.title().replaceAll("[\\n\\t]", " "));
			if (++n == 3) break;
		}
		return (n == 0) ? null : new Data(YoldaLive.PICS, new float[]{1}, -1, 0, b.toString());
	}

	/** Son izlenen üç kanalın logosu (ekran oranında). */
	@Nullable
	static Data screens(List<YoldaPlayHistory.Entry> all) {
		StringBuilder b = new StringBuilder();
		int n = 0;
		for (YoldaPlayHistory.Entry e : all) {
			if (!"TV".equals(e.kind())) continue;
			b.append((n > 0) ? "\n" : "").append((e.url() == null) ? ("i:" + e.id()) : "").append('\t').append(e.name().replaceAll("[\\n\\t]", " "));
			if (++n == 3) break;
		}
		return (n == 0) ? null : new Data(YoldaLive.PICS, new float[]{1.5f}, -1, 0, b.toString());
	}

	/** Son dinlenen istasyonlar küçük kadranda: ortada sonuncusu. */
	@Nullable
	static Data dial(List<YoldaPlayHistory.Entry> all) {
		List<String> l = new java.util.ArrayList<>();
		for (YoldaPlayHistory.Entry e : all) if ("Radyo".equals(e.kind()) && !l.contains(e.name()) && (l.size() < 3)) l.add(e.name());
		return l.isEmpty() ? null : new Data(YoldaLive.DIAL, new float[]{l.size()}, -1, 0, String.join("|", l));
	}

	private static int minuteNow() {
		Calendar c = Calendar.getInstance();
		return c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE);
	}

	/** Gidiş yönü; duruyorken bilinmez (0: kuzey yukarıda). */
	private static double head() {
		return ((YoldaRadar.heading >= 0) && (YoldaRadar.speed >= 6)) ? YoldaRadar.heading : 0;
	}

	@Nullable
	static Data weather(@Nullable YoldaWeather.Now n) {
		if ((n == null) || (n.hours() == null) || (n.hours().size() < 3)) return null;
		int c = Math.min(8, n.hours().size());
		float[] v = new float[c];
		StringBuilder b = new StringBuilder();
		for (int i = 0; i < c; i++) {
			v[i] = (i == 0) ? n.temp() : n.hours().get(i).temp();
			b.append((i == 0) ? "" : "|").append((int) v[i]).append('°');
		}
		return new Data(YoldaLive.LINE, v, 0, 0, b.toString());
	}

	@Nullable
	static Data traffic(@Nullable YoldaTraffic.Eta h, @Nullable YoldaTraffic.Eta w) {
		if ((h == null) && (w == null)) return null;
		if ((h == null) || (w == null)) {
			YoldaTraffic.Eta e = (h != null) ? h : w;
			return new Data(YoldaLive.LANES, new float[]{e.minutes(), e.delayMin()}, -1, 0, (h != null) ? "Ev" : "İş");
		}
		return new Data(YoldaLive.LANES, new float[]{h.minutes(), h.delayMin(), w.minutes(), w.delayMin()}, -1, 0, "Ev|İş");
	}

	@Nullable
	private static Data trips(Context ctx) {
		List<YoldaDriveCore.TripRec> l = new ArrayList<>();
		for (YoldaRadar.TripItem ti : YoldaRadar.tripItems(ctx)) l.add(ti.rec());
		YoldaCardStats.Week w = YoldaCardStats.week(l, System.currentTimeMillis());
		if (w.count() == 0) return null;
		float[] v = new float[7];
		for (int i = 0; i < 7; i++) v[i] = w.dayMeters()[i];
		return new Data(YoldaLive.BARS, v, w.today(), 0, "Pt|Sa|Ça|Pe|Cu|Ct|Pz");
	}

	/** Günün yayı: ilk vakitten son vakte; önü ve arkası biraz pay. */
	@Nullable
	static Data prayer(List<YoldaInfo.Prayer> l, int now) {
		List<Integer> m = new ArrayList<>();
		for (YoldaInfo.Prayer p : l) if (p.minute() >= 0) m.add(p.minute());
		if (m.size() < 3) return null;
		float from = m.get(0) - 30f, len = m.get(m.size() - 1) + 30f - from;
		float[] v = new float[m.size() + 1];
		v[0] = Math.max(0, Math.min(1, (now - from) / len));
		int next = 0; // gece yarısına doğru: sıradaki yarının ilk vakti
		for (int i = m.size() - 1; i >= 0; i--) {
			v[i + 1] = (m.get(i) - from) / len;
			if (m.get(i) > now) next = i;
		}
		return new Data(YoldaLive.ARC, v, next, 0, "");
	}

	@Nullable
	private static Data toward(double la, double lo) {
		if (Double.isNaN(YoldaRadar.lat) || Double.isNaN(la) || ((la == 0) && (lo == 0))) return null;
		double m = YoldaRadarCore.dist(YoldaRadar.lat, YoldaRadar.lon, la, lo);
		float a = (float) (YoldaRadarCore.bearing(YoldaRadar.lat, YoldaRadar.lon, la, lo) - head());
		return new Data(YoldaLive.COMPASS, new float[]{Math.round(a / 4) * 4f, (float) Math.max(0, 1 - m / 5000)});
	}

	/** Çevredeki (5 km) en yakın radarlar: gidiş yönüne göre açı ve uzaklık. */
	@Nullable
	static Data radars(List<YoldaRadarCore.Cam> cams, double la, double lo, double head) {
		if (Double.isNaN(la)) return null;
		double dl = AROUND_M / 111_000, dn = dl / Math.max(.2, Math.cos(Math.toRadians(la)));
		List<double[]> near = new ArrayList<>();
		for (YoldaRadarCore.Cam c : cams) {
			if ((Math.abs(c.lat() - la) > dl) || (Math.abs(c.lon() - lo) > dn)) continue;
			double m = YoldaRadarCore.dist(la, lo, c.lat(), c.lon());
			if (m <= AROUND_M) near.add(new double[]{YoldaRadarCore.bearing(la, lo, c.lat(), c.lon()) - head, m / AROUND_M});
		}
		if (near.isEmpty()) return null;
		near.sort(java.util.Comparator.comparingDouble(x -> x[1]));
		int n = Math.min(8, near.size());
		float[] v = new float[2 * n];
		for (int i = 0; i < n; i++) {
			v[2 * i] = Math.round(near.get(i)[0]);
			v[2 * i + 1] = Math.round(near.get(i)[1] * 50) / 50f;
		}
		return new Data(YoldaLive.RADAR, v);
	}

	/** Kartın kısa bilgisi için: 5 km içindeki radar sayısı (gösterge en çok 8 nokta çizer). */
	static int around(@Nullable Data radar) {
		return (radar == null) ? 0 : (radar.v().length / 2);
	}

	/** İlk kurun (dolar) gün gün son değerleri: her gün bir nokta, en çok 14. */
	@Nullable
	private static Data fx(Context ctx) {
		List<YoldaInfo.Rate> rs = YoldaInfo.rates(ctx, false);
		if (rs.isEmpty()) return null;
		YoldaInfo.Rate r = rs.get(0);
		SharedPreferences p = ctx.getApplicationContext().getSharedPreferences(YoldaStyle.PREFS, Context.MODE_PRIVATE);
		String key = "fx_h_" + r.code(), old = p.getString(key, ""), day = new java.text.SimpleDateFormat("yyyyMMdd", Locale.ROOT).format(new java.util.Date());
		String cur = fxPush(old, day, r.sell());
		if (!cur.equals(old)) p.edit().putString(key, cur).apply();
		return fxLine(cur);
	}

	static String fxPush(String stored, String day, double sell) {
		List<String> l = new ArrayList<>();
		for (String s : stored.split(",")) if ((s.indexOf(':') > 0) && !s.startsWith(day + ":")) l.add(s);
		l.add(day + ":" + sell);
		while (l.size() > 14) l.remove(0);
		return String.join(",", l);
	}

	@Nullable
	static Data fxLine(String stored) {
		String[] f = stored.split(",");
		if (f.length < 3) return null; // iki noktadan eğri olmaz
		float[] v = new float[f.length];
		StringBuilder b = new StringBuilder();
		for (int i = 0; i < f.length; i++) {
			v[i] = Float.parseFloat(f[i].substring(f[i].indexOf(':') + 1));
			b.append((i == 0) ? "" : "|").append(String.format(new Locale("tr"), "%.2f", v[i]));
		}
		return new Data(YoldaLive.LINE, v, v.length - 1, 0, b.toString());
	}

	@Nullable
	static Data quakes(List<YoldaQuake.Quake> l) {
		int n = Math.min(6, l.size());
		if (n == 0) return null;
		float[] v = new float[n];
		for (int i = 0; i < n; i++) v[n - 1 - i] = (float) l.get(i).mag();
		return new Data(YoldaLive.SEISMO, v, -1, YoldaQuake.color(l.get(0)), "");
	}

	@Nullable
	private static Data fuel(Context ctx) {
		YoldaFuel.Prices p = YoldaFuel.cached(ctx);
		if (p == null) return null;
		String[] ty = {"gasoline", "diesel", "lpg"};
		String my = YoldaFuel.type(ctx);
		float[] v = new float[3];
		int mark = 0;
		for (int i = 0; i < 3; i++) {
			double d = (double) YoldaFuelLocal.price(ctx, ty[i], p)[0];
			if (Double.isNaN(d)) return null;
			v[i] = (float) d;
			if (ty[i].equals(my)) mark = i;
		}
		return new Data(YoldaLive.BARS, v, mark, 0, "B|M|L");
	}

	/** Önümüzdeki 12 saatin işleri (bütün gün sürenler hariç). */
	@Nullable
	static Data hours(List<YoldaCalendar.Event> l, long now) {
		double win = 12 * 3_600_000.0;
		List<Float> f = new ArrayList<>();
		for (YoldaCalendar.Event e : l) {
			if (e.allDay() || (e.end() <= now) || (e.begin() - now >= win) || (f.size() >= 10)) continue;
			f.add((float) Math.max(0, (e.begin() - now) / win));
			f.add((float) Math.min(1, (e.end() - now) / win));
		}
		if (f.isEmpty()) return null;
		float[] v = new float[f.size()];
		for (int i = 0; i < v.length; i++) v[i] = Math.round(f.get(i) * 144) / 144f; // 5 dakikalık adım: her saniye yeni veri sayılmasın
		return new Data(YoldaLive.HOURS, v);
	}

	@Nullable
	private static Data care(Context ctx) {
		long now = System.currentTimeMillis();
		int best = Integer.MAX_VALUE;
		for (String[] it : YoldaCarCare.ITEMS) {
			long due = YoldaCarCare.due(ctx, it[0]);
			if (due >= 0) best = Math.min(best, YoldaCarCare.daysLeft(due, now));
		}
		return (best == Integer.MAX_VALUE) ? null : careRing(best);
	}

	static Data careRing(int days) {
		int col = (days <= 7) ? RED : (days <= 30) ? AMBER : 0;
		return new Data(YoldaLive.RING, new float[]{(days <= 0) ? 1f : Math.min(1f, days / 365f)}, -1, col, (days < 0) ? "!" : String.valueOf(days));
	}

	/** Sıradaki hatırlatmaya kalan: son bir saatte halka boşalır. */
	@Nullable
	static Data remind(List<YoldaNotes.Reminder> l, long now) {
		if (l.isEmpty()) return null;
		long m = Math.max(0, (l.get(0).due() - now + 59_999) / 60_000);
		return new Data(YoldaLive.RING, new float[]{Math.min(1f, m / 60f)}, -1, (m <= 5) ? AMBER : 0, (m < 100) ? String.valueOf(m) : ((m / 60) + "s"));
	}

	/** Takımın son maçları, eskiden yeniye; takım seçilmemişse null (kazanan kime göre belli değil). */
	@Nullable
	static Data form(List<YoldaSports.Match> last, @Nullable String team) {
		if ((team == null) || team.trim().isEmpty()) return null;
		String t = YoldaPharmacy.fold(team);
		List<Float> f = new ArrayList<>();
		for (YoldaSports.Match m : last) {
			boolean h = YoldaPharmacy.fold(m.home()).contains(t), a = YoldaPharmacy.fold(m.away()).contains(t);
			if ((h == a) || (m.hs() < 0) || (m.as() < 0) || (f.size() >= 5)) continue;
			f.add(0, (float) Integer.signum(h ? (m.hs() - m.as()) : (m.as() - m.hs())));
		}
		if (f.size() < 2) return null;
		float[] v = new float[f.size()];
		for (int i = 0; i < v.length; i++) v[i] = f.get(i);
		return new Data(YoldaLive.FORM, v);
	}

	@Nullable
	static Data battery(int[] b) {
		if (b[0] < 0) return null;
		return new Data(YoldaLive.RING, new float[]{b[0] / 100f}, -1, (b[1] == 1) ? GREEN : (b[0] <= 15) ? RED : (b[0] <= 30) ? AMBER : 0, String.valueOf(b[0]));
	}

	static Data eq(int[] g) {
		float[] v = new float[g.length + 2]; // uçlar sıfırda: düz ayar da çizgi olarak görünür
		for (int i = 0; i < g.length; i++) v[i + 1] = g[i];
		return new Data(YoldaLive.LINE, v);
	}

	/** Son çalınanın neresinde kalındı (canlı yayında yok). */
	@Nullable
	static Data resume(List<YoldaPlayHistory.Entry> l) {
		if (l.isEmpty()) return null;
		YoldaPlayHistory.Entry e = l.get(0);
		if ((e.durMs() < 60_000) || (e.posMs() <= 0)) return null;
		int pc = (int) Math.min(100, e.posMs() * 100 / e.durMs());
		return new Data(YoldaLive.RING, new float[]{pc / 100f}, -1, 0, "%" + pc);
	}

	/** Geçmişteki türün kartı. */
	static String cardOf(@Nullable String kind) {
		return (kind == null) ? YoldaDeck.MUSIC : switch (kind) {
			case "TV" -> YoldaDeck.TV;
			case "Radyo" -> YoldaDeck.RADIO;
			case "Video", "YouTube" -> YoldaDeck.YOUTUBE;
			default -> YoldaDeck.MUSIC;
		};
	}
}
