package me.aap.fermata.ui.fragment;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import me.aap.fermata.media.lib.MediaLib;
import me.aap.fermata.media.pref.BrowsableItemPrefs;
import me.aap.fermata.media.yt.YtMusic;
import me.aap.fermata.media.yt.YtMusicItem;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.view.YoldaStyle;
import me.aap.utils.app.App;

/**
 * Müzik döngüsü (kullanıcı isteği, 1 Oca): liste baştan ya da yalnız çalan şarkı. Liste döngüsü kalıcıdır; şarkı
 * döngüsü o şarkıya bağlıdır, başka şarkıya geçince kendiliğinden biter (sonraki gün başka bir şarkı takılı kalmasın).
 * Telefondaki dosyalarda liste döngüsü oynatıcının kendi klasör ayarıdır. Radyo, TV ve videoda yoktur.
 */
public final class YoldaLoop {
	public enum Mode {OFF, ALL, ONE}

	private static final String KEY = "muzik_dongu";
	/** Tekrarlanan şarkı (null: yok). */
	@Nullable
	private static volatile String oneId;
	@Nullable
	private static volatile Boolean all;
	/** Liste bitince arkasına kendiliğinden eklenen benzer şarkılar: liste döngüsü bunlardan önce başa döner. */
	private static final Set<String> added = ConcurrentHashMap.newKeySet();

	private YoldaLoop() {
	}

	@Nullable
	private static SharedPreferences prefs() {
		App a = App.get();
		return (a == null) ? null : a.getSharedPreferences(YoldaStyle.PREFS, Context.MODE_PRIVATE);
	}

	/** Liste döngüsü açık mı (Yolda Müzik listeleri). */
	public static boolean all() {
		Boolean b = all;
		if (b == null) {
			SharedPreferences p = prefs();
			if (p == null) return false;
			all = b = p.getBoolean(KEY, false);
		}
		return b;
	}

	private static void setAll(boolean on) {
		all = on;
		SharedPreferences p = prefs();
		if (p != null) p.edit().putBoolean(KEY, on).apply();
	}

	/** Bu şarkı tekrarlanıyor mu. */
	public static boolean one(@Nullable String key) {
		String id = oneId;
		return (id != null) && id.equals(key);
	}

	/** Şarkının kimliği; döngüye alınamayan içerikte (radyo, TV, video) null. */
	@Nullable
	public static String key(@Nullable MediaLib.PlayableItem i) {
		return YoldaMusicPlayer.playingViaYoutube() ? YoldaMusicPlayer.nowPlayingId() : itemKey(i);
	}

	@Nullable
	private static String itemKey(@Nullable MediaLib.PlayableItem i) {
		if (i == null) return null;
		if (i instanceof YtMusicItem m) return m.getTrack().id();
		return (i.isVideo() || i.isStream() || i.isExternal()) ? null : i.getId();
	}

	/** Yolda Müzik listesinden mi çalıyor (değilse telefondaki dosya). */
	static boolean queued(@Nullable MediaLib.PlayableItem i) {
		return (i instanceof YtMusicItem) || YoldaMusicPlayer.playingViaYoutube();
	}

	public static Mode mode(@Nullable MediaLib.PlayableItem i) {
		String k = key(i);
		if (k == null) return Mode.OFF;
		if (one(k)) return Mode.ONE;
		if (queued(i)) return all() ? Mode.ALL : Mode.OFF;
		BrowsableItemPrefs p = i.getParent().getPrefs();
		return k.equals(p.getRepeatItemPref()) ? Mode.ONE : p.getRepeatPref() ? Mode.ALL : Mode.OFF;
	}

	/** @return false: bu içerik döngüye alınamaz */
	public static boolean set(@Nullable MediaLib.PlayableItem i, Mode m) {
		String k = key(i);
		if (k == null) return false;
		oneId = (m == Mode.ONE) ? k : null;
		if (queued(i)) {
			if (m != Mode.ONE) setAll(m == Mode.ALL);
			YoldaMusicPlayer.loopChanged();
		} else {
			BrowsableItemPrefs p = i.getParent().getPrefs();
			p.setRepeatItemPref(null);
			if (m != Mode.ONE) p.setRepeatPref(m == Mode.ALL);
		}
		YoldaLog.add("Müzik: döngü " + ((m == Mode.ONE) ? "bu şarkı" : (m == Mode.ALL) ? "liste" : "kapalı"));
		return true;
	}

	/** Düğmeye her dokunuşta: kapalı → liste → bu şarkı → kapalı. */
	static Mode after(Mode m) {
		return (m == Mode.OFF) ? Mode.ALL : (m == Mode.ALL) ? Mode.ONE : Mode.OFF;
	}

	/** Çalan ekranı, kumanda, ses: döngüyü değiştirir, araç ekranındaki düğme de uyar. @return yeni durum ya da null */
	@Nullable
	public static Mode apply(MainActivityDelegate a, @Nullable Mode want) {
		MediaLib.PlayableItem i = a.getCurrentPlayable();
		Mode m = (want != null) ? want : after(mode(i));
		if (!set(i, m)) return null;
		a.getMediaSessionCallback().yoldaLoopChanged();
		return m;
	}

	/** Şarkı çalarken düğmenin durumu; döngüye alınamıyorsa null. */
	@Nullable
	public static Mode shown(MainActivityDelegate a) {
		MediaLib.PlayableItem i = a.getCurrentPlayable();
		return (key(i) == null) ? null : mode(i);
	}

	public static String say(Mode m) {
		return (m == Mode.ONE) ? "Bu şarkı tekrarlanacak" : (m == Mode.ALL) ? "Liste bitince baştan başlayacak" : "Döngü kapatıldı";
	}

	public static int icon(Mode m) {
		return (m == Mode.ONE) ? me.aap.fermata.R.drawable.yi_repeat_one : me.aap.fermata.R.drawable.yi_repeat;
	}

	/** Ekran okuyucu için düğme adı. */
	public static String label(Mode m) {
		return (m == Mode.ONE) ? "Döngü: bu şarkı" : (m == Mode.ALL) ? "Döngü: liste" : "Döngü kapalı";
	}

	// ---- oynatıcının kullandığı ----

	/** Yeni bir öğe başlıyor: tekrarlanan şarkı değilse şarkı döngüsü biter. */
	public static void starting(@Nullable MediaLib.PlayableItem i) {
		if (!YoldaMusicPlayer.playingViaYoutube()) startingKey(itemKey(i));
	}

	static void startingKey(@Nullable String k) {
		String id = oneId;
		if ((id != null) && !id.equals(k)) oneId = null;
	}

	private static long againAt;
	private static int againN;

	/**
	 * Oynatıcıda biten şarkı baştan çalınacak mı. Açılır açılmaz biten (bozuk) şarkıda döngü oynatıcıyı durmadan
	 * yeniden kurmasın: arka arkaya üçüncü çok kısa bitişte sıradakine geçilir.
	 */
	public static boolean again(@Nullable MediaLib.PlayableItem i) {
		return !YoldaMusicPlayer.playingViaYoutube() && one(itemKey(i)) && again();
	}

	static synchronized boolean again() {
		long now = SystemClock.elapsedRealtime();
		againN = ((againAt != 0) && (now - againAt < 5_000)) ? (againN + 1) : 0;
		againAt = now;
		return againN < 2;
	}

	/** Son tekrar arka arkaya kaçıncı (0: şarkı normal bitti). */
	static int againCount() {
		return againN;
	}

	/** Liste döngüsünde sıradaki yer: liste (ya da kullanıcının kendi şarkıları) bitince 0. */
	static int next(List<String> ids, int idx, Collection<String> auto) {
		int n = idx + 1;
		if ((n >= ids.size()) || (idx < 0)) return 0;
		return (auto.contains(ids.get(n)) && !auto.contains(ids.get(idx))) ? 0 : n;
	}

	/** Sıradaki şarkının yeri; döngü kapalıyken listenin sonunda liste boyunu döner. */
	public static int nextIndex(List<YtMusic.Track> q, int idx) {
		if (!all()) return idx + 1;
		List<String> ids = new ArrayList<>(q.size());
		for (YtMusic.Track t : q) ids.add(t.id());
		return next(ids, idx, added);
	}

	/** "Sıradaki" alanında gösterilecek yerler, çalınma sırasıyla (en çok max). */
	public static List<Integer> upcoming(List<YtMusic.Track> q, int idx, int max) {
		List<Integer> l = new ArrayList<>();
		for (int i = nextIndex(q, idx); (i < q.size()) && (i != idx) && (l.size() < max) && !l.contains(i); i = nextIndex(q, i)) l.add(i);
		return l;
	}

	/** Listeye benzer şarkı eklendi (YtMusicItem.extend sonucu): eskisinden uzun kısım kendiliğinden eklenendir. */
	public static void extended(List<YtMusic.Track> longer, int from) {
		for (int i = Math.max(0, from); i < longer.size(); i++) added.add(longer.get(i).id());
	}

	/** Kullanıcı bu şarkıyı kendisi sıraya koydu / yerini değiştirdi / çıkardı: artık "kendiliğinden eklenen" sayılmaz. */
	static void keep(YtMusic.Track t) {
		added.remove(t.id());
	}

	/** Yeni liste çalıyor: önceki listeye eklenen benzer şarkılar unutulur. */
	static void list(List<YtMusic.Track> q) {
		if (added.isEmpty()) return;
		Set<String> ids = new java.util.HashSet<>();
		for (YtMusic.Track t : q) ids.add(t.id());
		if (!ids.containsAll(added)) added.clear();
	}

	/** Sıradakileri karıştırır (çalan şarkı değişmez). @return karışan şarkı sayısı */
	public static int shuffle(MainActivityDelegate a) {
		YoldaMusicPlayer.Queue q = YoldaMusicPlayer.queueOf(a);
		if ((q == null) || (q.index() < 0) || (q.index() >= q.list().size())) return 0;
		List<YtMusic.Track> l = q.list();
		int from = q.index() + 1, to = l.size();
		if (all()) { // başa dönülecek yer bozulmasın: benzer şarkılar yerinde kalır, baştakiler de karışır
			boolean own = !added.contains(l.get(q.index()).id());
			for (int i = from; own && (i < to); i++) if (added.contains(l.get(i).id())) to = i;
		}
		int n = Math.max(0, to - from);
		if (n > 1) java.util.Collections.shuffle(l.subList(from, to));
		if (all() && (q.index() > 1)) {
			java.util.Collections.shuffle(l.subList(0, q.index()));
			n += q.index();
		}
		if (n > 1) YoldaLog.add("Müzik: sıradaki " + n + " şarkı karıştırıldı");
		return (n > 1) ? n : 0;
	}

	public static String sayShuffle(int n) {
		return (n > 0) ? "Sıradakiler karıştırıldı" : "Karıştırılacak şarkı yok";
	}
}
