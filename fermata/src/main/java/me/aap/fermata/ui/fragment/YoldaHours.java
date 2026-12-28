package me.aap.fermata.ui.fragment;

import androidx.annotation.Nullable;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Bir yerin çalışma saatleri (OpenStreetMap "opening_hours"). Yalnız günler ve saatlerden oluşan yaygın yazımlar
 * okunur ("Mo-Fr 08:00-18:00; Sa 09:00-13:00", "10:00-02:00", "24/7"); ay, mevsim, gün batımı gibi koşul varsa
 * sonuç yoktur: yanlış "açık" demektense hiç yazılmaz. Android'e bağlı değildir.
 */
final class YoldaHours {
	private static final int DAY = 1440, WEEK = 7 * DAY;
	private static final String[] DAYS = {"Mo", "Tu", "We", "Th", "Fr", "Sa", "Su"}, SHORT = {"Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz"};
	private static final String D = "(?:Mo|Tu|We|Th|Fr|Sa|Su|PH|SH)";
	private static final Pattern RULE = Pattern.compile("(?:(" + D + "(?:\\s*[-,]\\s*" + D + ")*)\\s*:?\\s*)?(.*)"),
			SPAN = Pattern.compile("(\\d{1,2}):(\\d{2})\\s*-\\s*(\\d{1,2}):(\\d{2})");

	/** {@code left}: açıksa kapanışa kaç dakika var; hiç kapanmıyorsa -1. */
	record State(boolean open, int left, String text) {
	}

	private YoldaHours() {
	}

	/** Haftanın hangi dakikalarında açık (pazartesi 00:00'dan); okunamazsa null. */
	@Nullable
	static boolean[] week(@Nullable String s) {
		if ((s == null) || (s = s.trim()).isEmpty() || (s.length() > 300)) return null;
		boolean[] w = new boolean[WEEK];
		if (s.equals("24/7")) {
			java.util.Arrays.fill(w, true);
			return w;
		}
		List<List<int[]>> days = new ArrayList<>();
		for (int i = 0; i < 7; i++) days.add(new ArrayList<>());
		boolean any = false;
		// "…18:00, Sa 09:00…": saatten sonraki gün adı yeni kuraldır
		for (String r : s.replaceAll("(?<=\\d)\\s*,\\s*(?=" + D + "\\b)", ";").split(";")) {
			r = r.trim();
			if (r.isEmpty()) continue;
			Matcher m = RULE.matcher(r);
			if (!m.matches()) return null;
			boolean[] on = new boolean[7];
			if (!days(m.group(1), on)) continue; // yalnız resmî tatil / okul tatili: bilinmez, atlanır
			String t = m.group(2).trim();
			List<int[]> l = new ArrayList<>();
			if (t.equals("24/7")) l.add(new int[]{0, DAY});
			else if (!t.equalsIgnoreCase("off") && !t.equalsIgnoreCase("closed")) {
				for (String p : t.split(",")) {
					Matcher k = SPAN.matcher(p.trim());
					if (!k.matches()) return null;
					int a = Integer.parseInt(k.group(1)) * 60 + Integer.parseInt(k.group(2)), b = Integer.parseInt(k.group(3)) * 60 + Integer.parseInt(k.group(4));
					if (b == DAY - 1) b = DAY; // "23:59" gün sonu demek
					if ((a >= DAY) || (b > 2 * DAY)) return null;
					if (b <= a) b += DAY; // gece yarısını geçer
					l.add(new int[]{a, b});
				}
			}
			for (int i = 0; i < 7; i++) {
				if (!on[i]) continue;
				days.get(i).clear(); // sonraki kural o günü baştan yazar
				days.get(i).addAll(l);
				any = true;
			}
		}
		if (!any) return null;
		for (int i = 0; i < 7; i++) for (int[] p : days.get(i)) for (int k = p[0]; k < p[1]; k++) w[(i * DAY + k) % WEEK] = true;
		return w;
	}

	/** @return günlerden en az biri haftanın günüyse true; gün yazmıyorsa her gün. */
	private static boolean days(@Nullable String s, boolean[] on) {
		if (s == null) {
			java.util.Arrays.fill(on, true);
			return true;
		}
		boolean any = false;
		for (String p : s.split(",")) {
			String[] e = p.trim().split("\\s*-\\s*");
			int a = day(e[0]), b = day(e[e.length - 1]);
			if ((a < 0) || (b < 0)) continue;
			for (int i = a; ; i = (i + 1) % 7) {
				on[i] = any = true;
				if (i == b) break;
			}
		}
		return any;
	}

	private static int day(String s) {
		for (int i = 0; i < 7; i++) if (DAYS[i].equals(s.trim())) return i;
		return -1;
	}

	/**
	 * O andaki durum; saatler bilinmiyorsa null.
	 *
	 * @param after kaç saniye sonrası sorulduğu: varış. Beş dakikadan uzaksa yazı "vardığında" diye başlar.
	 */
	@Nullable
	static State at(@Nullable String hours, LocalDateTime now, int after) {
		boolean[] w = week(hours);
		if (w == null) return null;
		LocalDateTime t = now.plusSeconds(after);
		int m = (t.getDayOfWeek().getValue() - 1) * DAY + t.getHour() * 60 + t.getMinute(), left = 1;
		boolean open = w[m];
		while ((left < WEEK) && (w[(m + left) % WEEK] == open)) left++;
		boolean later = after > 300;
		if (left >= WEEK) return open ? new State(true, -1, "24 saat açık") : new State(false, 0, later ? "Vardığında kapalı" : "Kapalı");
		int c = (m + left) % WEEK, day = c / DAY;
		String hm = String.format(Locale.ROOT, "%02d:%02d", (c % DAY) / 60, c % 60);
		if (open) return new State(true, left, (later ? "Vardığında açık" : "Açık") + ((left >= DAY) ? "" : (" · kapanış " + hm)));
		int today = now.getDayOfWeek().getValue() - 1;
		String when = (day == today) && (left < 6 * DAY) ? "" : (day == (today + 1) % 7) ? "yarın " : (SHORT[day] + " ");
		return new State(false, 0, (later ? "Vardığında kapalı" : "Kapalı") + " · açılış " + when + hm);
	}
}
