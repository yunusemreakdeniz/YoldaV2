package me.aap.fermata.ui.view;

import androidx.annotation.Nullable;

/** Ayarlar'da yazılan plakanın biçimi. */
public final class YoldaPlate {
	private YoldaPlate() {
	}

	/** Yazılanı plakaya çevirir: "34yld210" → "34 YLD 210"; tanınmayan biçim (yabancı plaka) büyük harfle olduğu gibi kalır, plaka olamayacak yazı boş döner. */
	public static String clean(@Nullable String s) {
		if (s == null) return "";
		String t = s.trim().replace('ı', 'I').replace('i', 'I').replace('İ', 'I').toUpperCase(java.util.Locale.ROOT)
				.replace('Ş', 'S').replace('Ğ', 'G').replace('Ü', 'U').replace('Ö', 'O').replace('Ç', 'C').replaceAll("[^A-Z0-9]+", " ").trim();
		java.util.regex.Matcher m = TR.matcher(t.replace(" ", ""));
		if (m.matches()) return m.group(1) + " " + m.group(2) + " " + m.group(3);
		return ((t.length() < 2) || (t.length() > 12)) ? "" : t;
	}

	private static final java.util.regex.Pattern TR = java.util.regex.Pattern.compile("(\\d{2})([A-Z]{1,3})(\\d{2,5})");
}
