package me.aap.fermata.ui.view;

import android.graphics.Bitmap;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Collections;
import java.util.Objects;
import java.util.Set;
import java.util.WeakHashMap;

import me.aap.fermata.media.lib.MediaLib;
import me.aap.fermata.media.service.MediaSessionCallback;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.fragment.MusicFragment;

/**
 * Çalan şarkının kapağı ve kapaktan çıkan iki renk (tasarım "Yolda kapak ve ışık"). Bütün görünümler (Kartlar, Pano,
 * Panel, Izgara, bekleme saati, zemin ışığı) aynı küçültülmüş tek resmi kullanır; resim bir kez hazırlanır, sonra
 * yalnız taşınır. Yalnız ana iş parçacığından kullanılır.
 */
public final class YoldaArt {
	/** Kapak ve renkleri; {@code c1} üst, {@code c2} alt yarının canlı tonu. */
	public record Art(String key, Bitmap bmp, int c1, int c2) {
	}

	/** Kapağın en uzun kenarı (px): bütün kartı doldurmaya yeter, bellekte ~1,6 MB. */
	static final int MAX = 640;
	private static final Set<Runnable> listeners = Collections.newSetFromMap(new WeakHashMap<>());
	/** Son iki kapak: şarkı değişirken eskisi ile yenisi birlikte görünür. */
	private static final java.util.LinkedHashMap<String, Art> cache = new java.util.LinkedHashMap<>(4, 0.75f, true) {
		@Override
		protected boolean removeEldestEntry(java.util.Map.Entry<String, Art> e) {
			return size() > 2;
		}
	};
	@Nullable
	private static String key;
	@Nullable
	private static Art current;
	private static boolean playing, test;

	private YoldaArt() {
	}

	/** Çalan (ya da duraklatılmış) şarkının kapağı; radyo, TV ve kapaksız şarkıda null. */
	@Nullable
	public static Art current() {
		return current;
	}

	/** Şu an ses çıkıyor mu (dalga ve kapağın süzülmesi yalnız o zaman). */
	public static boolean playing() {
		return playing;
	}

	/** Kapak değişince çalışır; zayıf tutulur, sahibi alanında saklamalı. */
	public static void listen(@NonNull Runnable r) {
		listeners.add(r);
	}

	public static void unlisten(@NonNull Runnable r) {
		listeners.remove(r);
	}

	/** Çalana bakar; ekranların kendi saniyelik turlarından çağrılır, değişiklik yoksa hiçbir şey yapmaz. */
	public static void refresh(MainActivityDelegate a) {
		if (test || telling) return;
		try {
			MediaSessionCallback cb = a.getMediaSessionCallback();
			boolean was = playing;
			playing = cb.isPlaying() || me.aap.fermata.ui.fragment.YoldaMusicPlayer.webPlaying();
			if (was != playing) YoldaStyle.invalidateBackdrop(); // zemindeki dalgalar başlasın / yatışsın
			MediaLib.PlayableItem pi = a.getCurrentPlayable();
			if ((!playing && YoldaNowPlaying.isStopped(cb)) || ((pi != null) && pi.isStream())) {
				set(null, null);
				return;
			}
			String u = YoldaNowPlaying.artOf(cb);
			if ((u != null) && !u.isEmpty()) {
				u = MusicFragment.bigThumb(u);
				if (u.equals(key)) return;
				String k = key = u;
				load(a, u, art -> {
					if (k.equals(key)) set(k, art);
				});
				return;
			}
			Bitmap b = YoldaNowPlaying.metaBitmap(cb.getYoldaMetadata());
			if (b == null) {
				set(null, null);
				return;
			}
			offer(b);
		} catch (Throwable ex) { // kapak süstür: ekranı bozmasın
			me.aap.utils.log.Log.d(ex, "Kapak alınamadı");
		}
	}

	/** Dosyanın içindeki kapak. */
	static void offer(Bitmap b) {
		if (telling) return;
		String k = "bmp:" + System.identityHashCode(b);
		if (!k.equals(key)) set(k, make(k, b));
	}

	/** Kapak değişikliği duyuruluyor: dinleyen ekran kendini yenilerken buraya geri dönmesin (sonsuz döngü, donma). */
	private static boolean telling;

	/** Adresteki resmi küçültüp renklerini çıkarır; resim gelmezse {@code done} null alır. */
	public static void load(MainActivityDelegate a, String url, java.util.function.Consumer<Art> done) {
		Art c = (test && (current != null)) ? current : cache.get(url);
		if (c != null) {
			done.accept(c);
			return;
		}
		a.getLib().getBitmap(url, true, true).main().onCompletion((b, err) -> {
			Art n = null;
			try {
				if (b != null) n = make(url, b);
			} catch (Throwable ex) {
				me.aap.utils.log.Log.d(ex, "Kapak hazırlanamadı");
			}
			if (n != null) cache.put(url, n);
			done.accept(n);
		});
	}

	private static void set(@Nullable String k, @Nullable Art art) {
		key = k;
		if (Objects.equals(art, current)) return;
		current = art;
		boolean outer = telling;
		telling = true;
		try {
			for (Runnable r : listeners.toArray(new Runnable[0])) r.run();
		} finally {
			telling = outer;
		}
	}

	private static Art make(String k, Bitmap src) {
		float s = Math.min(1f, MAX / (float) Math.max(1, Math.max(src.getWidth(), src.getHeight())));
		Bitmap b = Bitmap.createScaledBitmap(src, Math.max(1, Math.round(src.getWidth() * s)),
				Math.max(1, Math.round(src.getHeight() * s)), true);
		if (b.getConfig() != Bitmap.Config.ARGB_8888) { // ekran kartındaki / 565 resimden renk okunamayabilir
			Bitmap c = b.copy(Bitmap.Config.ARGB_8888, false);
			if (c != null) b = c;
		}
		if (Math.abs(b.getWidth() * 3 - b.getHeight() * 4) <= 8) { // YouTube'un 4:3 resmi: geniş video üstte ve altta siyah bantla gelir
			int[] g = new int[16 * 24];
			Bitmap.createScaledBitmap(b, 16, 24, true).getPixels(g, 0, 16, 0, 0, 16, 24);
			int cut = Math.round(b.getHeight() * .125f);
			if (banded(g)) b = Bitmap.createBitmap(b, 0, cut, b.getWidth(), b.getHeight() - 2 * cut);
		}
		Bitmap tiny = Bitmap.createScaledBitmap(b, 12, 12, true);
		int[] px = new int[144];
		tiny.getPixels(px, 0, 12, 0, 0, 12, 12);
		int[] t = tints(px);
		return new Art(k, b, t[0], t[1]);
	}

	/** 16×24'e küçültülmüş resmin ilk ve son üç satırı bütünüyle siyah mı (bant). */
	static boolean banded(int[] px) {
		for (int i = 0; i < 48; i++) for (int c : new int[]{px[i], px[px.length - 1 - i]}) {
			if (Math.max((c >> 16) & 0xFF, Math.max((c >> 8) & 0xFF, c & 0xFF)) > 24) return false;
		}
		return true;
	}

	/** Küçültülmüş resmin üst ve alt yarısından birer canlı renk (gri kapakta nötr kalır). */
	static int[] tints(int[] px) {
		int half = px.length / 2;
		return new int[]{tint(px, 0, half), tint(px, half, px.length)};
	}

	private static int tint(int[] px, int from, int to) {
		float r = 0, g = 0, b = 0, sum = 0;
		for (int i = from; i < to; i++) {
			int pr = (px[i] >> 16) & 0xFF, pg = (px[i] >> 8) & 0xFF, pb = px[i] & 0xFF;
			float w = (Math.max(pr, Math.max(pg, pb)) - Math.min(pr, Math.min(pg, pb))) / 255f + 0.06f; // renkli yerler ağır basar
			r += pr * w;
			g += pg * w;
			b += pb * w;
			sum += w;
		}
		r /= sum;
		g /= sum;
		b /= sum;
		float mid = (r + g + b) / 3f;
		r = mid + (r - mid) * 1.3f;
		g = mid + (g - mid) * 1.3f;
		b = mid + (b - mid) * 1.3f;
		float max = Math.max(1f, Math.max(r, Math.max(g, b)));
		float k = Math.max(110f, Math.min(200f, max)) / max; // ne zifiri ne göz alan
		return 0xFF000000 | (ch(r * k) << 16) | (ch(g * k) << 8) | ch(b * k);
	}

	private static int ch(float v) {
		return Math.max(0, Math.min(255, Math.round(v)));
	}

	/** Testler için: dinleyici her duyuruda kapağın yeni bir kopyasını verirse kaç kez duyurulur (döngü olmamalı: 1). */
	public static int loopForTest(Bitmap b) {
		int[] n = {0};
		Runnable r = () -> {
			if (++n[0] < 50) offer(b.copy(Bitmap.Config.ARGB_8888, false));
		};
		listen(r);
		try {
			offer(b);
		} finally {
			unlisten(r);
			set(null, null);
		}
		return n[0];
	}

	/** Testler için: çalan kapağı elle koyar; {@code b} null ve {@code on} false: gerçek oturuma döner. */
	public static void forTest(@Nullable Bitmap b, boolean on) {
		test = (b != null) || on;
		playing = on;
		set(null, null);
		if (b != null) set("test", make("test", b));
	}
}
