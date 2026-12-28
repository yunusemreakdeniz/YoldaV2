package me.aap.fermata.ui.fragment;

import android.content.Context;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import me.aap.fermata.media.lib.MediaLib;
import me.aap.fermata.media.lib.MediaLib.PlayableItem;
import me.aap.fermata.media.radio.YoldaStreamItem;
import me.aap.utils.async.FutureSupplier;

/**
 * Önceki / sonraki için sıralar. Radyo: favori istasyonlar (listeden ya da internetten) önde, ardından listedeki öteki
 * istasyonlar kullanıcının sırasıyla; ana sayfadaki istasyon şeridi ile direksiyon tuşları aynı sırayı kullanır. Telefondaki
 * video: Medya kartındaki sıra (en yeni önde).
 */
public final class YoldaStations {
	private static volatile List<PlayableItem> channels = List.of();
	/** Favoriler ve liste değişmedikçe aynı liste döner (şerit yeniden kurulmasın); çalan listede yoksa başına eklenmişi. */
	private static String sig, curSig;
	private static List<PlayableItem> base = List.of(), withCur = List.of();

	/** Listedeki ve favorilerdeki radyo azsa şerit Türkiye'de en çok dinlenenlerle dolar: tek istasyon kalmasın (kullanıcı 28 Ara). */
	static final int ENOUGH = 12;
	private static final String PREF_TOP = "radio_top", PREF_TOP_AT = "radio_top_at";
	private static List<String[]> popular;
	/** Sade ad → tür (istasyon dizininden). */
	private static final java.util.Map<String, String> genres = new java.util.concurrent.ConcurrentHashMap<>();
	private static long askedAt;
	/** Bu oturumda listede olmadığı hâlde çalanlar: şeritte kalır, "önceki" ile dönülebilir. */
	private static final java.util.LinkedHashMap<String, PlayableItem> played = new java.util.LinkedHashMap<>();

	private YoldaStations() {
	}

	/** En çok dinlenenler: {ad, adres, logo}; saklı liste hemen, günde bir tazelenir. */
	private static List<String[]> popular(Context ctx) {
		android.content.SharedPreferences sp = ctx.getApplicationContext().getSharedPreferences(me.aap.fermata.ui.view.YoldaStyle.PREFS, Context.MODE_PRIVATE);
		if (popular == null) learn(popular = decode(sp.getString(PREF_TOP, "")));
		long now = System.currentTimeMillis();
		boolean stale = popular.isEmpty() || (now - sp.getLong(PREF_TOP_AT, 0) > 24 * 3600_000L);
		if (stale && (now - askedAt > 60_000)) {
			askedAt = now;
			me.aap.fermata.media.radio.RadioBrowser.topTurkey().main().onSuccess(l -> {
				if ((l == null) || l.isEmpty()) return;
				List<String[]> n = new ArrayList<>();
				for (var s : l) n.add(new String[]{s.name(), s.url(), (s.logo() == null) ? "" : s.logo(), me.aap.fermata.media.radio.RadioBrowser.genreOf(s.name(), s.tags())});
				learn(n);
				synchronized (YoldaStations.class) {
					popular = n;
					sig = null;
				}
				sp.edit().putString(PREF_TOP, encode(n)).putLong(PREF_TOP_AT, now).apply();
			});
		}
		return popular;
	}

	private static void learn(List<String[]> l) {
		for (String[] s : l) if (!s[3].isEmpty()) genres.putIfAbsent(plain(s[0]), s[3]);
	}

	/** İstasyonun türü ("Pop"); bilinmiyorsa boş. */
	public static String genre(PlayableItem pi) {
		String g = genres.get(plain(pi.getName()));
		if (g != null) return g;
		return me.aap.fermata.media.radio.RadioBrowser.genreOf(pi.getName(), (pi instanceof YoldaStreamItem s) ? s.getTags() : null);
	}

	static String encode(List<String[]> l) {
		StringBuilder b = new StringBuilder();
		for (String[] s : l) b.append(s[0].replaceAll("[\\t\\n]", " ")).append('\t').append(s[1]).append('\t').append(s[2]).append('\t').append(s[3]).append('\n');
		return b.toString();
	}

	static List<String[]> decode(String s) {
		List<String[]> l = new ArrayList<>();
		for (String r : s.split("\n")) {
			String[] c = r.split("\t", -1);
			if ((c.length == 4) && !c[0].isEmpty() && !c[1].isEmpty()) l.add(c);
		}
		return l;
	}

	/** Aynı istasyon listede başka adresle varsa ikinci kez gösterilmez: "Kral Pop" ile "KRAL POP FM" aynıdır. */
	static String plain(@Nullable String name) {
		if (name == null) return "";
		return name.toLowerCase(new java.util.Locale("tr")).replaceAll("\\b(fm|radyo|radio|türkiye)\\b", "").replaceAll("[^\\p{L}\\p{N}]", "");
	}

	/** Liste yenilenince kanalın kimliği değişebiliyor: geçmişteki kayıt adından bulunur; yoksa null. */
	@Nullable
	static <T> T named(List<T> l, @Nullable String name, Function<T, String> of) {
		String n = plain(name);
		if (!n.isEmpty()) for (T t : l) if (n.equals(plain(of.apply(t)))) return t;
		return null;
	}

	/** Radyo listesinde bu adlı istasyon; yoksa null. */
	@Nullable
	static synchronized PlayableItem byName(@Nullable String name) {
		PlayableItem p = named(channels, name, PlayableItem::getName);
		return (p != null) ? p : named(base, name, PlayableItem::getName); // favori ya da hazır istasyon
	}

	/** Listedeki radyolar yüklendi (kullanıcının sırasıyla). */
	static synchronized void set(List<PlayableItem> l) {
		channels = List.copyOf(l);
		sig = null;
	}

	public static boolean isRadio(@Nullable PlayableItem pi) {
		return (pi != null) && pi.isStream() && !pi.isVideo();
	}

	/** İstasyon sırası; {@code cur} (çalan) her zaman içindedir. */
	public static synchronized List<PlayableItem> ring(Context ctx, MediaLib lib, @Nullable PlayableItem cur) {
		String s = YoldaFavs.raw(ctx);
		if (!s.equals(sig)) {
			List<PlayableItem> favs = new ArrayList<>(), rest = new ArrayList<>();
			for (YoldaDeck.Card c : YoldaFavs.load(ctx)) {
				if (YoldaDeck.RADIO_STREAM.equals(c.type())) favs.add(YoldaStreamItem.create(lib, c.data(), c.title(), c.logo(), "Radyo"));
				else if (YoldaDeck.RADIO_CHANNEL.equals(c.type())) for (PlayableItem p : channels) if (p.getId().equals(c.data())) favs.add(p);
			}
			for (PlayableItem p : channels) if (!YoldaChannelOrder.isHidden(ctx, p.getName())) rest.add(p);
			java.util.Set<String> known = new java.util.HashSet<>();
			for (PlayableItem p : favs) known.add(plain(p.getName()));
			for (PlayableItem p : rest) known.add(plain(p.getName()));
			for (PlayableItem p : played.values()) if (known.add(plain(p.getName()))) rest.add(p);
			base = merge(favs, rest, null, PlayableItem::getId);
			if (base.size() < ENOUGH) {
				java.util.Set<String> names = new java.util.HashSet<>();
				for (PlayableItem p : base) names.add(plain(p.getName()));
				for (String[] c : popular(ctx))
					if ((base.size() < 24) && names.add(plain(c[0]))) base.add(YoldaStreamItem.create(lib, c[1], c[0], c[2].isEmpty() ? null : c[2], "Radyo"));
			}
			sig = s;
			curSig = null;
		}
		if (cur == null) return base;
		for (PlayableItem p : base) if (p.getId().equals(cur.getId())) return base;
		if (!cur.getId().equals(curSig)) {
			withCur = place(base, cur, p -> plain(p.getName()));
			curSig = cur.getId();
			if (cur.isStream()) played.put(cur.getId(), cur); // liste yeniden kurulunca da şeritte kalsın
			base = withCur;
		}
		return withCur;
	}

	/** Çalan, aynı adlı istasyonun (başka adresle) yerine geçer; adı da yoksa başa eklenir. */
	static <T> List<T> place(List<T> l, T cur, Function<T, String> name) {
		List<T> r = new ArrayList<>();
		String n = name.apply(cur);
		boolean in = false;
		for (T t : l) {
			if (!n.equals(name.apply(t))) r.add(t);
			else if (!in) in = r.add(cur);
		}
		if (!in) r.add(0, cur);
		return r;
	}

	/** Favoriler, sonra ötekiler; yinelenen yok, çalan listede değilse başta. */
	static <T> List<T> merge(List<T> favs, List<T> rest, @Nullable T cur, Function<T, String> id) {
		java.util.Map<String, T> m = new java.util.LinkedHashMap<>();
		for (T t : favs) m.putIfAbsent(id.apply(t), t);
		for (T t : rest) m.putIfAbsent(id.apply(t), t);
		List<T> l = new ArrayList<>(m.values());
		if ((cur != null) && !m.containsKey(id.apply(cur))) l.add(0, cur);
		return l;
	}

	/** Sıradaki komşu (uçta başa döner); tek öğe varsa ya da {@code id} listede yoksa null. */
	@Nullable
	static <T> T neighbour(List<T> l, @Nullable String id, int dir, Function<T, String> key) {
		if ((id == null) || (l.size() < 2)) return null;
		for (int i = 0; i < l.size(); i++) if (id.equals(key.apply(l.get(i)))) return l.get(Math.floorMod(i + dir, l.size()));
		return null;
	}

	/** Yayının oturumdaki adı sıra numarası içerebiliyor ("2. TRT Radyo 1"): öğenin kendi adında yoksa atılır. */
	@Nullable
	static String noNumber(@Nullable String title, @Nullable String name) {
		if (title == null) return null;
		int i = 0;
		while ((i < title.length()) && Character.isDigit(title.charAt(i))) i++;
		if ((i == 0) || (i > 4) || !title.startsWith(". ", i)) return title;
		return ((name != null) && name.startsWith(title.substring(0, i + 1))) ? title : title.substring(i + 2);
	}

	/** Radyoda önceki / sonraki istasyon; başka istasyon yoksa null. */
	@Nullable
	public static PlayableItem next(Context ctx, MediaLib lib, PlayableItem cur, int dir) {
		return neighbour(ring(ctx, lib, cur), cur.getId(), dir, PlayableItem::getId);
	}

	/** Telefondaki video, baştan. */
	static PlayableItem video(MediaLib lib, YoldaMedia.Item v) {
		YoldaStreamItem i = YoldaStreamItem.createFile(lib, v.uri().toString(), v.name(), true, null, "Video", v.durMs());
		i.getPrefs().setPositionPref(0); // geçmişten açılırken yazılan eski yer kalmasın
		return i;
	}

	/** Telefondaki videoda önceki / sonraki video (galeriden, arka planda). */
	public static FutureSupplier<PlayableItem> nextVideo(Context ctx, MediaLib lib, YoldaStreamItem cur, int dir) {
		Context app = ctx.getApplicationContext();
		me.aap.utils.function.CheckedSupplier<YoldaMedia.Item, Throwable> job =
				() -> neighbour(YoldaMedia.videos(app, 500), cur.getStreamUrl(), dir, i -> i.uri().toString());
		return me.aap.utils.app.App.get().execute(job).main().map(n -> (n == null) ? null : video(lib, n));
	}
}
