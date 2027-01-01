package me.aap.fermata.ui.view;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.SystemClock;
import android.support.v4.media.MediaMetadataCompat;
import android.support.v4.media.session.PlaybackStateCompat;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;

import java.util.List;

import me.aap.fermata.R;
import me.aap.fermata.media.lib.MediaLib;
import me.aap.fermata.media.service.MediaSessionCallback;
import me.aap.fermata.media.yt.YtMusic;
import me.aap.fermata.media.yt.YtMusicItem;
import me.aap.fermata.ui.fragment.YoldaLoop;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.fragment.MusicFragment;

/**
 * Yolda "Şimdi çalıyor": uygulamanın her yerinde tek, tam ekran oynatıcı. Müzik (büyük kapak, ilerleme,
 * sıradakiler), radyo ve canlı yayın (logo, CANLI) aynı ekranı kullanır. Oynatıcı çubuğuna dokununca açılır;
 * aşağı ok, geri tuşu ya da yeniden çubuk ile kapanır. Bilgiler doğrudan oynatıcıdan okunur, böylece
 * direksiyon tuşuyla şarkı değişse de ekran hep doğru şarkıyı gösterir.
 */
public final class YoldaNowPlaying extends FrameLayout implements MediaSessionCallback.Listener {
	private static final int TAG_KEY = 0x7f0b5e11;

	// ---- dokunulan ama henüz çalmaya başlamamış içerik (ör. şarkı akışı aranıyor) ----

	private static final class Pending {
		final String title;
		final String sub;
		@Nullable
		final String thumb;
		final long at = SystemClock.elapsedRealtime();

		Pending(String title, String sub, @Nullable String thumb) {
			this.title = title;
			this.sub = sub;
			this.thumb = thumb;
		}
	}

	@Nullable
	private static volatile Pending pending;

	/** Bir şarkıya dokunuldu: akış bulunana kadar çubuk ve bu ekran o şarkıyı "Bağlanıyor…" ile gösterir. */
	public static void expect(String title, @Nullable String sub, @Nullable String thumb) {
		pending = new Pending(title, (sub != null) ? sub : "", thumb);
	}

	public static void clearExpected() {
		pending = null;
	}

	/** Bekleyen içerik (çalma başladı, hata verdi ya da 25 sn geçtiyse yok sayılır). */
	@Nullable
	static Pending pending(MediaSessionCallback cb) {
		Pending p = pending;
		if (p == null) return null;
		long now = SystemClock.elapsedRealtime();
		PlaybackStateCompat st = cb.getPlaybackState();
		boolean settled = (st != null) && (st.getLastPositionUpdateTime() > p.at + 300)
				&& ((st.getState() == PlaybackStateCompat.STATE_PLAYING) || (st.getState() == PlaybackStateCompat.STATE_ERROR));
		if (settled || (now - p.at > 25_000)) {
			if (pending == p) pending = null;
			return null;
		}
		return p;
	}

	@Nullable
	static String pendingTitle(MediaSessionCallback cb) {
		Pending p = pending(cb);
		return (p != null) ? p.title : null;
	}

	@Nullable
	static String pendingSub(MediaSessionCallback cb) {
		Pending p = pending(cb);
		return (p != null) ? p.sub : null;
	}

	@Nullable
	static String pendingThumb(MediaSessionCallback cb) {
		Pending p = pending(cb);
		return (p != null) ? p.thumb : null;
	}

	// ---- YouTube oynatıcısı yedeğiyle çalan Yolda Müzik şarkısı ----

	/**
	 * Müzik doğrudan çalınamayınca şarkılar gizli YouTube oynatıcısında çalar; o zaman oynatıcı tüm şarkılar
	 * için aynı "YouTube" öğesini görür ve ad / resim değişmiyordu. Müzik ekranı çalan şarkıyı buraya bildirir;
	 * çubuk ve bu ekran YouTube motoru çalarken bu bilgiyi gösterir.
	 */
	public record External(YtMusic.Track track, List<YtMusic.Track> queue, int index) {
	}

	@Nullable
	private static volatile External external;

	public static void setExternal(@Nullable External e) {
		external = e;
	}

	/** Çalan şeyin görünen adı (YouTube yedeğinde şarkı adı, yoksa oturum başlığı); bilinmiyorsa null. */
	@Nullable
	public static String titleOf(MediaSessionCallback cb) {
		External e = external(cb);
		if (e != null) return e.track().title();
		return metaTitle(cb.getYoldaMetadata());
	}

	/** Çalanın alt satırı (sanatçı); bilinmiyorsa null. */
	@Nullable
	public static String subOf(MediaSessionCallback cb) {
		External e = external(cb);
		if (e != null) return e.track().artist();
		return metaSub(cb.getYoldaMetadata());
	}

	/** Çalan şarkının adı bu mu (Müzik kartı kendi şarkısını tanısın). */
	public static boolean isSong(String playing, String title) {
		return sameSong(playing, title);
	}

	/** Çalan şarkının kapak adresi; bilinmiyorsa null. */
	@Nullable
	public static String artOf(MediaSessionCallback cb) {
		External e = external(cb);
		if (e != null) return e.track().thumb();
		String p = pendingThumb(cb);
		return (p != null) ? p : metaArtUri(cb.getYoldaMetadata());
	}

	/** İki ad aynı şarkı mı (büyük / küçük harf, Türkçe karakter, ek bilgi "(Official Video)" farkı gözetmez). */
	static boolean sameSong(String a, String b) {
		String x = fold(a), y = fold(b);
		return !x.isEmpty() && !y.isEmpty() && (x.contains(y) || y.contains(x));
	}

	private static String fold(String s) {
		String t = s.toLowerCase(new java.util.Locale("tr", "TR")).replace('ı', 'i');
		t = java.text.Normalizer.normalize(t, java.text.Normalizer.Form.NFD).replaceAll("\\p{M}", "");
		return t.replaceAll("\\(.*?\\)|\\[.*?\\]", "").replaceAll("[^a-z0-9]", "");
	}

	/**
	 * YouTube sayfasında çalan şey şarkı mı (Yolda Müzik ya da YouTube Music sitesi). Sayfanın öğesi hep "video"
	 * olduğundan şarkı da video sayılıyor, ana ekranda büyük pencere, dokununca da site açılıyordu (kullanıcı, 27 Ara).
	 */
	public static boolean isMusic(MediaSessionCallback cb) {
		if (external(cb) != null) return true;
		if (!YoldaPlayerBar.isYoutube(cb)) return false;
		if (me.aap.fermata.ui.fragment.YoldaMusicPlayer.playingViaYoutube()) return true;
		try {
			var src = cb.getEngine().getSource();
			return (src != null) && String.valueOf(src.getLocation()).contains("music.youtube.com");
		} catch (Throwable ex) {
			return false;
		}
	}

	/** YouTube motoru çalıyorsa bildirilen şarkı; değilse null. */
	@Nullable
	public static External external(MediaSessionCallback cb) {
		External e = external;
		if (e == null) return null;
		var eng = cb.getEngine();
		// YouTube oynatıcısı henüz başlamadıysa (ilk şarkı) da göster; başka bir şey çalıyorsa gösterme
		if (eng == null) return e;
		if (!eng.getClass().getName().contains("Youtube")) return null;
		// YouTube'da başka bir video açıldıysa (şarkı değil) eski şarkı bilgisi gösterilmesin
		try {
			var src = eng.getSource();
			String loc = (src != null) ? String.valueOf(src.getLocation()) : "";
			if ((src == null) || loc.contains(e.track().id()) || loc.contains("youtube.com/next")) return e;
			// Adres değişmiş olabilir (YouTube yönlendirmesi, sonraki): şarkı adı tutuyorsa yine o şarkı
			String t = metaTitle(cb.getYoldaMetadata());
			if ((t != null) && sameSong(t, e.track().title())) return e;
			return null;
		} catch (Throwable ignore) {
		}
		return e;
	}

	// ---- oturumun güncel bilgisi: aynı öğede yayın / şarkı / program değişince de ad ve resim yenilenir ----

	@Nullable
	static String metaSig(@Nullable MediaMetadataCompat md) {
		if (md == null) return null;
		return metaTitle(md) + "|" + metaSub(md) + "|" + metaArtUri(md) + "|" + (metaBitmap(md) != null);
	}

	@Nullable
	static String metaTitle(@Nullable MediaMetadataCompat md) {
		if (md == null) return null;
		String s = md.getString(MediaMetadataCompat.METADATA_KEY_DISPLAY_TITLE);
		return urlName(TextUtils.isEmpty(s) ? md.getString(MediaMetadataCompat.METADATA_KEY_TITLE) : s);
	}

	/**
	 * Adı olmayan yayında başlık tam adres oluyordu ("https://test-streams.mux.dev/x36xhzz/x36xhzz.…"): adresin
	 * son parçası uzantısız gösterilir ("x36xhzz"), o da yoksa sunucu adı. Adres değilse olduğu gibi.
	 */
	@Nullable
	static String urlName(@Nullable String s) {
		if ((s == null) || !(s.startsWith("http://") || s.startsWith("https://"))) return s;
		try {
			android.net.Uri u = android.net.Uri.parse(s);
			String last = u.getLastPathSegment();
			if (!TextUtils.isEmpty(last)) {
				int dot = last.lastIndexOf('.');
				if (dot > 0) last = last.substring(0, dot);
				if (!last.isEmpty()) return last;
			}
			String host = u.getHost();
			return TextUtils.isEmpty(host) ? s : host;
		} catch (Throwable ex) {
			return s;
		}
	}

	@Nullable
	static String metaSub(@Nullable MediaMetadataCompat md) {
		if (md == null) return null;
		for (String k : new String[]{MediaMetadataCompat.METADATA_KEY_DISPLAY_SUBTITLE,
				MediaMetadataCompat.METADATA_KEY_ARTIST, MediaMetadataCompat.METADATA_KEY_ALBUM}) {
			String s = md.getString(k);
			if (!TextUtils.isEmpty(s)) { // adres alt yazıda: yalnız sunucu adı ("test-streams.mux.dev")
				if (s.startsWith("http://") || s.startsWith("https://")) {
					try {
						String h = android.net.Uri.parse(s).getHost();
						if (!TextUtils.isEmpty(h)) return h;
					} catch (Throwable ignore) {
					}
				}
				return s;
			}
		}
		return null;
	}

	@Nullable
	static String metaArtUri(@Nullable MediaMetadataCompat md) {
		if (md == null) return null;
		for (String k : new String[]{MediaMetadataCompat.METADATA_KEY_DISPLAY_ICON_URI,
				MediaMetadataCompat.METADATA_KEY_ALBUM_ART_URI, MediaMetadataCompat.METADATA_KEY_ART_URI}) {
			String s = md.getString(k);
			if (!TextUtils.isEmpty(s)) return s;
		}
		return null;
	}

	@Nullable
	static Bitmap metaBitmap(@Nullable MediaMetadataCompat md) {
		if (md == null) return null;
		for (String k : new String[]{MediaMetadataCompat.METADATA_KEY_ALBUM_ART,
				MediaMetadataCompat.METADATA_KEY_ART, MediaMetadataCompat.METADATA_KEY_DISPLAY_ICON}) {
			Bitmap b = md.getBitmap(k);
			if (b != null) return b;
		}
		return null;
	}

	// ---- ortak eylemler (çubuk ve bu ekran) ----

	/** Açılırken yazılan durum; internet kesikse nedeni. */
	static String busyText() {
		return MediaSessionCallback.yoldaNetWaiting() ? "İnternet bekleniyor…" : "Bağlanıyor…";
	}

	/** Oynatıcı kapatıldı ama son çalanın adı oturumda kaldı: "çalan" sayılmaz. */
	public static boolean isLeftover(MediaSessionCallback cb) {
		return !cb.isPlaying() && isStopped(cb) && !isBusy(cb) && (external(cb) == null);
	}

	/** Yayın açılıyor mu (bağlanıyor / tamponluyor ya da dokunulan şarkı aranıyor). */
	static boolean isBusy(MediaSessionCallback cb) {
		if (pending(cb) != null) return true;
		PlaybackStateCompat st = cb.getPlaybackState();
		int s = (st != null) ? st.getState() : PlaybackStateCompat.STATE_NONE;
		if ((s == PlaybackStateCompat.STATE_BUFFERING) || (s == PlaybackStateCompat.STATE_CONNECTING)) return true;
		long since = MediaSessionCallback.yoldaOpeningSince();
		return (since > 0) && (SystemClock.elapsedRealtime() - since < 30_000) && (s != PlaybackStateCompat.STATE_ERROR);
	}

	static boolean isError(MediaSessionCallback cb) {
		PlaybackStateCompat st = cb.getPlaybackState();
		return (st != null) && (st.getState() == PlaybackStateCompat.STATE_ERROR) && (pending(cb) == null);
	}

	public static boolean isStopped(MediaSessionCallback cb) {
		PlaybackStateCompat st = cb.getPlaybackState();
		int s = (st != null) ? st.getState() : PlaybackStateCompat.STATE_NONE;
		return (s == PlaybackStateCompat.STATE_STOPPED) || (s == PlaybackStateCompat.STATE_NONE)
				|| (s == PlaybackStateCompat.STATE_ERROR);
	}

	/**
	 * Oynat / duraklat. Hata ya da durdurulmuş durumda aynı içeriği yeniden açar (Fermata'nın varsayılanı
	 * "son çalınan" başka bir kanalı açabiliyordu); şarkının akış adresi süresi dolmuş olabilir, yeniden aranır.
	 */
	/** ✕ ile kapatılan öğe: oynatıcı unutsa da ▶ onu yeniden açar (30 dk içinde). */
	@Nullable
	private static volatile MediaLib.PlayableItem closedItem;
	private static volatile long closedAt;

	public static void rememberClosed(@Nullable MediaLib.PlayableItem pi) {
		if (pi == null) return;
		closedItem = pi;
		closedAt = SystemClock.elapsedRealtime();
	}

	/**
	 * Merhaba Yolda "devam et": çalıyorsa (ses kısık kaldıysa açar) dokunmaz; duraklatılmış / kapatılmış bir şey varsa
	 * sürdürür. @return false sürdürülecek bir şey yoksa.
	 */
	public static boolean togglePlayIfStopped(MainActivityDelegate a) {
		MediaSessionCallback cb = a.getMediaSessionCallback();
		if (cb.isPlaying()) {
			cb.yoldaUnmute("sesli komut");
			return true;
		}
		boolean closed = (closedItem != null) && (SystemClock.elapsedRealtime() - closedAt < 30 * 60_000L);
		if ((a.getCurrentPlayable() == null) && !closed) return false;
		togglePlay(a);
		return true;
	}

	public static void togglePlay(MainActivityDelegate a) {
		MediaSessionCallback cb = a.getMediaSessionCallback();
		if (MediaSessionCallback.yoldaNetWaiting()) { // tünelde beklerken dokunuldu: vazgeç
			cb.onStop();
			return;
		}
		// Ses kısa süreli odak kaybıyla kapalı kaldıysa ilk dokunuş sesi geri getirir (duraklatmaz)
		if (cb.isPlaying() && cb.yoldaUnmute("oynatıcı düğmesi")) return;
		if (cb.isPlaying()) {
			if (!a.isVideoMode() || !cb.yoldaHoldLive()) cb.onPause(); // ekrandaki canlı TV kapanmaz, son karede bekler
			return;
		}
		if (me.aap.fermata.ui.fragment.YoldaMusicPlayer.playingViaYoutube()) { // şarkı YouTube Music sitesinde
			me.aap.fermata.ui.fragment.YoldaMusicPlayer.toggleWeb(false);
			return;
		}
		MediaLib.PlayableItem pi = a.getCurrentPlayable();
		if ((pi == null) && isStopped(cb) && (closedItem != null) && (SystemClock.elapsedRealtime() - closedAt < 30 * 60_000L)) {
			pi = closedItem;
			closedItem = null;
		}
		if (isStopped(cb) && (pi != null)) {
			if (pi instanceof YtMusicItem m) {
				YtMusic.Track tr = m.getTrack();
				if (isError(cb)) YtMusic.forget(tr); // akış adresinin süresi dolmuş olabilir: yeniden ara
				expect(tr.title(), tr.artist(), tr.thumb());
				YtMusicItem.create(a.getLib(), m.getQueue(), m.getIndex()).main().onCompletion((item, err) -> {
					if (item != null) a.getMediaServiceBinder().playItem(item);
					else MusicFragment.playTracks(a, m.getQueue(), m.getIndex()); // olmazsa YouTube Music sitesinde
				});
			} else {
				a.getMediaServiceBinder().playItem(pi);
			}
			return;
		}
		// Çalan / bekleyen bir şey yokken ▶ "son çalınanı" (ör. radyo) kendiliğinden açmasın
		if (isStopped(cb) && (pi == null)) return;
		cb.onPlay();
	}

	/**
	 * Çubuğa dokununca çalan içeriğe git: video oynuyorsa tam ekran video (YouTube ise YouTube sayfası),
	 * değilse bu ekran.
	 */
	public static void open(MainActivityDelegate a) {
		if (isMusic(a.getMediaSessionCallback())) { // şarkı arkadaki sayfada çalsa da kendi oynatıcımız açılır
			show(a);
			return;
		}
		MediaLib.PlayableItem pi = a.getCurrentPlayable();
		boolean pend = pending(a.getMediaSessionCallback()) != null;
		var eng0 = a.getMediaSessionCallback().getEngine();
		boolean hasPicture = (eng0 != null) && ((eng0.getVideoWidth() > 0)
				|| eng0.getClass().getName().contains("Youtube"));
		if ((pi != null) && !pend && pi.isVideo() && (hasPicture || isBusy(a.getMediaSessionCallback()))) {
			var eng = eng0;
			if ((eng != null) && eng.getClass().getName().contains("Youtube")) {
				a.showFragment(R.id.youtube_fragment);
				return;
			}
			BodyLayout b = a.getBody();
			if (b != null) {
				b.enlarge();
				return;
			}
		}
		BodyLayout inline = a.getBody();
		if ((inline != null) && inline.isBothMode() && (pi != null) && pi.isVideo()) { // ana ekranda oynayan videonun ilk karesi gelmeden dokunuldu
			inline.enlarge();
			return;
		}
		show(a);
	}

	private static volatile long keepUntil;

	/** Telefon kumandasından açılan içerik: araçtaki sayfa olduğu gibi kalsın, büyük oynatıcı kendiliğinden açılmasın. */
	public static void keepScreen() {
		keepUntil = android.os.SystemClock.elapsedRealtime() + 2500;
	}

	public static void show(MainActivityDelegate a) {
		// tam ekran video varken müzik açıldıysa ekranda duran görüntü kalırdı: o durumda oynatıcı gelir
		if ((android.os.SystemClock.elapsedRealtime() < keepUntil) && !a.yoldaVideoOnScreen()) return;
		View host = a.findViewById(R.id.main_activity);
		if (!(host instanceof ConstraintLayout cl)) return;
		if (find(cl) != null) return;
		YoldaNowPlaying v = new YoldaNowPlaying(a.getContext());
		v.setTag(TAG_KEY, Boolean.TRUE);
		ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(0, 0);
		lp.startToStart = ConstraintLayout.LayoutParams.PARENT_ID;
		lp.endToEnd = ConstraintLayout.LayoutParams.PARENT_ID;
		lp.topToTop = ConstraintLayout.LayoutParams.PARENT_ID;
		lp.bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID;
		v.setElevation(v.dp(30));
		cl.addView(v, lp);
		View nb = a.getNavBar();
		if ((nb != null) && !YoldaStyle.DECK) nb.setVisibility(INVISIBLE); // sesli düğme menüyle birlikte gizlenir
		View body = a.getBody();
		if (body != null) v.postDelayed(() -> {
			if ((v.getTag(TAG_KEY) == null) || !v.isAttachedToWindow()) return;
			body.setVisibility(INVISIBLE);
			a.applyYoldaRail(); // sol sütun da tamamen örtüldü: arkada boşuna çizilmesin
		}, 300);
		v.setAlpha(0f);
		v.setTranslationY(v.dp(48));
		v.animate().alpha(1f).translationY(0).setInterpolator(new DecelerateInterpolator(2f)).setDuration(260).start();
		a.applyYoldaRail(); // sayfa çubuğu çalan ekranının üstüne binmesin
		YoldaQualityPill.update(a); // video kalite düğmesi bu ekranın üstünde kalmasın
	}

	/** Kullanıcı kapattı (Geri, aşağı ok): arkada YouTube sitesi varsa site yerine Müzik sayfası görünür. */
	public static boolean close(MainActivityDelegate a) {
		if (!hide(a)) return false;
		a.yoldaLeaveSite();
		return true;
	}

	/** Açıksa kapatır; kapattıysa true (geri tuşu için). */
	public static boolean hide(MainActivityDelegate a) {
		View host = a.findViewById(R.id.main_activity);
		if (!(host instanceof ViewGroup g)) return false;
		YoldaNowPlaying v = find(g);
		if (v == null) return false;
		v.setTag(TAG_KEY, null);
		v.spill(false);
		View body = a.getBody();
		if (body != null) body.setVisibility(VISIBLE);
		a.applyYoldaRail(); // sütun kapanış boyunca arkada hazır dursun
		v.animate().alpha(0f).translationY(v.dp(48)).setDuration(180).withEndAction(() -> {
			g.removeView(v);
			YoldaIdleClock.overlayClosed(a); // bekleme saati açıksa gövde gizli kalsın (siyah şerit)
			a.applyYoldaRail(); // sayfa çubuğu geri
			YoldaQualityPill.update(a); // video hâlâ ekrandaysa kalite düğmesi geri gelir
		}).start();
		View nb = a.getNavBar();
		if ((nb != null) && !a.isBarsHidden() && !YoldaStyle.DECK) nb.setVisibility(VISIBLE);
		return true;
	}

	/** Testler için: "Sıradaki" alanını örnek şarkılarla doldurur (açık değilse bir şey yapmaz). */
	public static void fillQueueForTest(MainActivityDelegate a) {
		View host = a.findViewById(R.id.main_activity);
		YoldaNowPlaying v = (host instanceof ViewGroup g) ? find(g) : null;
		if (v == null) return;
		List<YtMusic.Track> q = new java.util.ArrayList<>();
		q.add(new YtMusic.Track("https://music.youtube.com/watch?v=a", "Ayrılmam", "Serdar Ortaç", null, 224));
		q.add(new YtMusic.Track("https://music.youtube.com/watch?v=b", "Yeniden de Sevebiliriz", "Ayna", null, 250));
		q.add(new YtMusic.Track("https://music.youtube.com/watch?v=c", "Eskisi Gibi Değilim", "Arya Music Lab", null, 200));
		v.testLoop = YoldaLoop.Mode.ALL;
		v.showInfo("Ayrılmam", "Serdar Ortaç", false);
		if (YoldaArt.current() != null) v.setCover(YoldaArt.current().bmp(), false);
		v.fillQueue(a, q, 0, true);
	}

	/** Testler için: {sıradaki ilk kartın alt kenarı, ekranın alt kenarı} (ekran px); alan yoksa null. */
	@Nullable
	public static int[] queueBottomForTest(MainActivityDelegate a) {
		View host = a.findViewById(R.id.main_activity);
		YoldaNowPlaying v = (host instanceof ViewGroup g) ? find(g) : null;
		if ((v == null) || (v.queueBox.getVisibility() != VISIBLE) || (v.queueRow.getChildCount() == 0)) return null;
		int[] c = new int[2], s = new int[2];
		View card = v.queueRow.getChildAt(0);
		card.getLocationOnScreen(c);
		v.getLocationOnScreen(s);
		return new int[]{c[1] + card.getHeight(), s[1] + v.getHeight()};
	}

	/** Testler için: ad, süreler ve denetimler kendi alanından kaç dp taşıyor (0: sığıyor, -1: ekran açık değil). */
	public static int overflowForTest(MainActivityDelegate a) {
		View host = a.findViewById(R.id.main_activity);
		YoldaNowPlaying v = (host instanceof ViewGroup g) ? find(g) : null;
		if ((v == null) || (v.info.getHeight() == 0)) return -1;
		int need = 0;
		for (int i = 0; i < v.info.getChildCount(); i++) {
			View c = v.info.getChildAt(i);
			if (c.getVisibility() == GONE) continue;
			c.measure(MeasureSpec.makeMeasureSpec(v.info.getWidth(), MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
			need += c.getMeasuredHeight() + ((LinearLayout.LayoutParams) c.getLayoutParams()).topMargin;
		}
		return Math.max(0, Math.round((need - v.info.getHeight()) / v.getResources().getDisplayMetrics().density));
	}

	public static boolean isShown(MainActivityDelegate a) {
		View host = a.findViewById(R.id.main_activity);
		return (host instanceof ViewGroup g) && (find(g) != null);
	}

	@Nullable
	private static YoldaNowPlaying find(ViewGroup g) {
		for (int i = 0; i < g.getChildCount(); i++) {
			if ((g.getChildAt(i) instanceof YoldaNowPlaying v) && (v.getTag(TAG_KEY) != null)) return v;
		}
		return null;
	}

	// ---- görünüm ----

	private final YoldaStyle.Theme t;
	private final boolean wide;
	private final YoldaAura aura;
	private final YoldaAura.Vinyl vinyl;
	/** Kapak ve arkasındaki plak. */
	private final FrameLayout stand;
	private final FrameLayout art;
	private final ImageView cover;
	private final ImageView coverPh;
	private final TextView label;
	private final TextView title;
	private final TextView sub;
	private final TextView live;
	private final YoldaSeekLine seek;
	private final LinearLayout times;
	private final TextView pos;
	private final TextView dur;
	private final ImageView play;
	/** ★ Favorilere ekle / çıkar (şarkı, radyo, kanal). */
	private ImageView favBtn;
	private YoldaDownloadButton downBtn;

	/** Dar ekranda üst satırda dört düğme var: "ŞİMDİ Ç…" diye kesilmesin, kısası yazılır. */
	private String nowText(boolean playing) {
		boolean narrow = YoldaStyle.widthDp(getContext()) < 480;
		return wide ? "" : playing ? (narrow ? "ÇALIYOR" : "ŞİMDİ ÇALIYOR") : narrow ? "DURDU" : "DURAKLATILDI"; // yatayda yeri düğmelerin; kapak ve ad zaten söylüyor
	}
	private final ImageView listBtn;
	private final BusyRing ring;
	private final LinearLayout body;
	private final LinearLayout info;
	private final LinearLayout queueBox;
	private final LinearLayout queueRow;
	/** Alçak ekran (araç): denetimler ve aralıklar sıkı. */
	private boolean compact;
	private final Runnable ticker = this::tick;
	private String itemKey;
	private final long shownAt = SystemClock.elapsedRealtime();
	@Nullable
	private String metaKey;
	private boolean dragging;
	private boolean logo;

	/** Sola / sağa kaydırınca sonraki / önceki şarkı ya da kanal (ilerleme çubuğundaki sürükleme hariç). */
	private YoldaSwipe swipe;

	@Override
	public boolean dispatchTouchEvent(MotionEvent e) {
		if (swipe == null) swipe = new YoldaSwipe(getContext());
		if (me.aap.fermata.BuildConfig.DEBUG && (e.getActionMasked() != MotionEvent.ACTION_MOVE))
			android.util.Log.i("Yolda", "Şimdi çalıyor dokunuş " + e.getActionMasked() + " @" + Math.round(e.getRawX()) + ","
					+ Math.round(e.getRawY()));
		if ((e.getActionMasked() == MotionEvent.ACTION_DOWN)
				&& YoldaSwipe.onHorizontalControl(this, e.getRawX(), e.getRawY())) {
			swipe.feed(e);
			swipe.cancel();
			me.aap.fermata.ui.fragment.YoldaLog.add("Kaydırma: yatay öğe üzerinde başladı, sayılmadı");
		} else {
			int dir = swipe.feed(e);
			if (dir != 0) {
				YoldaStyle.haptic(this);
				YoldaSwipe.skip(MainActivityDelegate.get(getContext()), dir, this);
				MotionEvent c = MotionEvent.obtain(e);
				c.setAction(MotionEvent.ACTION_CANCEL); // kaydırmanın bittiği düğme tıklanmış sayılmasın
				super.dispatchTouchEvent(c);
				c.recycle();
				return true;
			}
		}
		return super.dispatchTouchEvent(e);
	}

	private YoldaNowPlaying(Context ctx) {
		super(ctx);
		t = YoldaStyle.current(ctx);
		wide = YoldaStyle.widthDp(ctx) > YoldaStyle.heightDp(ctx) * 1.15f;
		float ts = YoldaStyle.textScale(ctx);
		setClickable(true); // alttaki ekrana dokunuş geçmesin
		setBackgroundColor(t.base | 0xFF000000);

		// Zemin: kapağın renkleri, dalgalar, basla ışıyan hale (kullanıcı isteği 27 Ara: bu ekran da elden geçsin)
		setClipChildren(false);
		aura = new YoldaAura(ctx, t, MainActivityDelegate.get(ctx).isCarActivity());
		addView(aura, new LayoutParams(-1, -1));

		int cut = YoldaStyle.cutoutTop(ctx);
		LinearLayout col = new LinearLayout(ctx);
		col.setOrientation(LinearLayout.VERTICAL);
		col.setPadding(dp(wide ? 20 : 20), cut + dp(wide ? 14 : 8), dp(20), dp(wide ? 16 : 24));
		col.setClipChildren(false);
		addView(col, new LayoutParams(-1, -1));

		// Üst satır: aşağı ok · etiket
		LinearLayout top = new LinearLayout(ctx);
		top.setOrientation(LinearLayout.HORIZONTAL);
		top.setGravity(Gravity.CENTER_VERTICAL);
		ImageView down = iconButton(ctx, wide ? R.drawable.yi_down : R.drawable.yi_left, "Geri");
		down.setBackground(pane(999));
		down.setOnClickListener(v -> {
			close(MainActivityDelegate.get(getContext()));
		});
		if (!wide) top.addView(down, new LinearLayout.LayoutParams(dp(48), dp(48)));
		// indirme düğmesi geri okunun yanında: sağdaki ★ ve ✕ ile dengeli, yazı ortada kalır
		downBtn = new YoldaDownloadButton(ctx);
		downBtn.setBackground(pane(999));
		downBtn.setVisibility(GONE);
		LinearLayout.LayoutParams dll = new LinearLayout.LayoutParams(dp(48), dp(48));
		dll.leftMargin = dp(8);
		if (!wide) top.addView(downBtn, dll);
		label = text(ctx, nowText(true), 12 * ts, true, t.muted);
		label.setLetterSpacing(0.14f);
		label.setGravity(wide ? Gravity.START : Gravity.CENTER);
		label.setSingleLine(true);
		label.setEllipsize(TextUtils.TruncateAt.END);
		top.addView(label, new LinearLayout.LayoutParams(0, -2, 1f));
		listBtn = iconButton(ctx, R.drawable.yi_list, "Müzik sayfası");
		listBtn.setBackground(pane(999));
		listBtn.setVisibility(GONE);
		listBtn.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			MainActivityDelegate a = MainActivityDelegate.get(getContext());
			hide(a);
			a.yoldaMusicPage();
		});
		LinearLayout.LayoutParams lil = new LinearLayout.LayoutParams(dp(48), dp(48));
		lil.rightMargin = dp(8);
		top.addView(listBtn, lil);
		// ★ sağ üstte (geri düğmesinin karşısında); kontrol satırına sığmıyordu
		favBtn = iconButton(ctx, R.drawable.yi_star_border, "Favorilere ekle");
		favBtn.setBackground(pane(999));
		favBtn.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			toggleFav();
		});
		if (wide) { // yatayda bütün düğmeler sağ üstte: kapak ekranın boyunu kullanır
			LinearLayout.LayoutParams wl = new LinearLayout.LayoutParams(dp(48), dp(48));
			wl.rightMargin = dp(8);
			top.addView(downBtn, wl);
		}
		top.addView(favBtn, new LinearLayout.LayoutParams(dp(48), dp(48)));
		if (wide) {
			LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(dp(48), dp(48));
			bl.leftMargin = dp(8);
			top.addView(down, bl);
		}
		// ✕: çalanı tamamen kapat (durdur, video / Şimdi çalıyor kapanır)
		ImageView close = iconButton(ctx, R.drawable.yi_close, "Oynatıcıyı kapat");
		close.setBackground(pane(999));
		close.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			MainActivityDelegate.get(getContext()).yoldaClosePlayer();
		});
		LinearLayout.LayoutParams cll = new LinearLayout.LayoutParams(dp(48), dp(48));
		cll.leftMargin = dp(8);
		top.addView(close, cll);
		if (!wide) col.addView(top, new LinearLayout.LayoutParams(-1, -2));

		// Gövde: kapak + bilgiler (yatayda yan yana, dikeyde alt alta)
		body = new LinearLayout(ctx);
		body.setOrientation(wide ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
		body.setGravity(Gravity.CENTER);
		col.addView(body, new LinearLayout.LayoutParams(-1, 0, 1f));

		art = new FrameLayout(ctx);
		art.setClipToOutline(true);
		art.setOutlineProvider(new android.view.ViewOutlineProvider() {
			@Override
			public void getOutline(View v, android.graphics.Outline o) {
				o.setRoundRect(0, 0, v.getWidth(), v.getHeight(), dp(22));
			}
		});
		art.setElevation(dp(14));
		art.setBackground(plain()); // boş ve saydamken gölge içeride kare gibi, nota plağın üstünde duruyordu
		coverPh = new ImageView(ctx);
		coverPh.setImageResource(R.drawable.yi_music);
		coverPh.setColorFilter(0xE6FFFFFF);
		coverPh.setScaleType(ImageView.ScaleType.FIT_CENTER);
		art.addView(coverPh, new LayoutParams(-1, -1));
		cover = new ImageView(ctx);
		cover.setAlpha(0f);
		art.addView(cover, new LayoutParams(-1, -1));
		stand = new FrameLayout(ctx);
		stand.setClipChildren(false);
		vinyl = new YoldaAura.Vinyl(ctx);
		vinyl.setVisibility(GONE);
		stand.addView(vinyl, new LayoutParams(dp(160), dp(160), Gravity.CENTER_VERTICAL));
		stand.addView(art, new LayoutParams(dp(180), dp(180), Gravity.CENTER_VERTICAL));
		body.addView(stand, new LinearLayout.LayoutParams(dp(180), dp(180)));

		info = new LinearLayout(ctx);
		info.setOrientation(LinearLayout.VERTICAL);
		info.setGravity(wide ? Gravity.START | Gravity.CENTER_VERTICAL : Gravity.CENTER_HORIZONTAL);
		title = text(ctx, "", (wide ? 29 : 26) * ts, true, 0xFFFFFFFF);
		title.setLetterSpacing(-0.015f);
		title.setMaxLines(2);
		title.setEllipsize(TextUtils.TruncateAt.END);
		title.setGravity(wide ? Gravity.START : Gravity.CENTER);
		info.addView(title, new LinearLayout.LayoutParams(-1, -2));

		LinearLayout subRow = new LinearLayout(ctx);
		subRow.setOrientation(LinearLayout.HORIZONTAL);
		subRow.setGravity((wide ? Gravity.START : Gravity.CENTER_HORIZONTAL) | Gravity.CENTER_VERTICAL);
		subRow.setPadding(0, dp(4), 0, dp(10));
		live = text(ctx, "CANLI", 11 * ts, true, 0xFFFFFFFF);
		live.setLetterSpacing(0.1f);
		live.setPadding(dp(8), dp(2), dp(8), dp(2));
		GradientDrawable lb = new GradientDrawable();
		lb.setColor(YoldaStyle.LIVE);
		lb.setCornerRadius(dp(5));
		live.setBackground(lb);
		live.setVisibility(GONE);
		LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(-2, -2);
		llp.rightMargin = dp(8);
		subRow.addView(live, llp);
		sub = text(ctx, "", 17 * ts, false, 0xD9FFFFFF);
		sub.setSingleLine(true);
		sub.setEllipsize(TextUtils.TruncateAt.END);
		subRow.addView(sub, new LinearLayout.LayoutParams(-2, -2));
		info.addView(subRow, new LinearLayout.LayoutParams(-1, -2));

		// İlerleme: ses çıkarken dalgalanan çizgi, altında süreler; geniş dokunma alanı
		times = new LinearLayout(ctx);
		times.setOrientation(LinearLayout.VERTICAL);
		pos = text(ctx, "0:00", 13 * ts, true, 0xF2FFFFFF);
		dur = text(ctx, "", 13 * ts, true, 0xBFFFFFFF);
		dur.setGravity(Gravity.END);
		seek = new YoldaSeekLine(ctx);
		seek.setWave(true);
		seek.setLine(.5f, dp(2), dp(5)); // çizgi adla ve sürelerle aynı hizada başlar, biter
		times.addView(seek, new LinearLayout.LayoutParams(-1, dp(44)));
		LinearLayout tr = new LinearLayout(ctx); // süreler çizginin altında, iki ucunda
		for (TextView x : new TextView[]{pos, dur}) {
			x.setIncludeFontPadding(false);
			tr.addView(x, new LinearLayout.LayoutParams(0, -2, 1f));
		}
		LinearLayout.LayoutParams trl = new LinearLayout.LayoutParams(-1, -2);
		trl.topMargin = -dp(8);
		times.addView(tr, trl);
		LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(-1, -2);
		tlp.topMargin = dp(6);
		info.addView(times, tlp);

		// Kontroller: önceki · oynat/duraklat (bağlanırken dönen halka) · sonraki
		LinearLayout ctl = new LinearLayout(ctx);
		ctl.setOrientation(LinearLayout.HORIZONTAL);
		ctl.setGravity(Gravity.CENTER);
		ctl.setPadding(0, dp(8), 0, 0);
		prev = iconButton(ctx, R.drawable.yi_prev, "Önceki");
		prev.setBackground(pane(999));
		prev.setOnClickListener(v -> cb().onSkipToPrevious());
		next = iconButton(ctx, R.drawable.yi_next, "Sonraki");
		next.setBackground(pane(999));
		next.setOnClickListener(v -> cb().onSkipToNext());
		pf = new FrameLayout(ctx);
		ring = new BusyRing(ctx);
		pf.addView(ring, new LayoutParams(-1, -1));
		play = iconButton(ctx, R.drawable.yi_pause, "Oynat / duraklat");
		play.setColorFilter(YoldaStyle.onAccent(ctx));
		GradientDrawable pc = new GradientDrawable();
		pc.setShape(GradientDrawable.OVAL);
		pc.setColor(YoldaGlass.primary(ctx, 0xFFFFFFFF));
		play.setBackground(pc); // düz: mercekli cam altındaki duvar kâğıdını gösteriyor, kapağın önünde leke gibi duruyordu
		play.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			togglePlay(MainActivityDelegate.get(getContext()));
			play.animate().scaleX(0.88f).scaleY(0.88f).setDuration(80)
					.withEndAction(() -> play.animate().scaleX(1f).scaleY(1f).setDuration(160).start()).start();
			post(ticker);
		});
		pf.addView(play, new LayoutParams(dp(80), dp(80), Gravity.CENTER));
		shuffleBtn = iconButton(ctx, R.drawable.yi_shuffle, "Sıradakileri karıştır");
		shuffleBtn.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			YoldaStyle.toast(getContext(), YoldaLoop.sayShuffle(YoldaLoop.shuffle(MainActivityDelegate.get(getContext()))));
			post(ticker);
		});
		loopBtn = iconButton(ctx, R.drawable.yi_repeat, "Döngü");
		loopBtn.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			YoldaLoop.Mode m = YoldaLoop.apply(MainActivityDelegate.get(getContext()), null);
			YoldaStyle.toast(getContext(), (m != null) ? YoldaLoop.say(m) : "Şarkı başlayınca yeniden dokun");
			post(ticker);
		});
		for (View b : new View[]{shuffleBtn, prev, pf, next, loopBtn}) ctl.addView(b, new LinearLayout.LayoutParams(dp(48), dp(48)));
		shuffleBtn.setVisibility(GONE);
		loopBtn.setVisibility(GONE);
		info.addView(ctl, new LinearLayout.LayoutParams(-1, -2));

		// İşlem satırı (Mola'daki tam oynatıcıdan): 15 sn geri · 30 sn ileri · hız · uyku · ses
		ops = new LinearLayout(ctx);
		ops.setOrientation(LinearLayout.HORIZONTAL);
		ops.setGravity(Gravity.CENTER);
		ops.setPadding(0, dp(wide ? 2 : 12), 0, 0); // araçta (yatay) alan dar: satır alttan taşıyordu
		back15 = opChip(ctx, "↺ 15", "15 saniye geri", v -> me.aap.fermata.ui.fragment.YoldaPlayerOps.skip(MainActivityDelegate.get(getContext()), false));
		fwd30 = opChip(ctx, "30 ↻", "30 saniye ileri", v -> me.aap.fermata.ui.fragment.YoldaPlayerOps.skip(MainActivityDelegate.get(getContext()), true));
		speedChip = opChip(ctx, "1×", "Oynatma hızı", v -> {
			float n = me.aap.fermata.ui.fragment.YoldaPlayerOps.cycleSpeed(MainActivityDelegate.get(getContext()));
			((TextView) v).setText(me.aap.fermata.ui.fragment.YoldaPlayerOps.speedLabel(n));
		});
		sleepChip = opChip(ctx, "Uyku", "Uyku zamanlayıcısı", v -> {
			int n = me.aap.fermata.ui.fragment.YoldaPlayerOps.cycleSleep(MainActivityDelegate.get(getContext()));
			((TextView) v).setText(me.aap.fermata.ui.fragment.YoldaPlayerOps.sleepLabel(n));
			YoldaStyle.toast(getContext(), (n == 0) ? "Uyku zamanlayıcısı kapatıldı" : (n + " dakika sonra oynatma duracak"));
		});
		// ses ayarı ana ekrandaki "Ses" düğmesinde; burada yer araçta yetmiyordu (5 düğme taşıyordu)
		for (TextView c : new TextView[]{back15, fwd30, speedChip, sleepChip}) {
			LinearLayout.LayoutParams ol = new LinearLayout.LayoutParams(0, dp(48), 1f);
			ol.leftMargin = ol.rightMargin = dp(3);
			ops.addView(c, ol);
		}
		info.addView(ops, new LinearLayout.LayoutParams(-1, -2));
		// alçak ekranda (araç, küçük yatay) sığmıyor, alttan taşıyordu: orada satır yok (uyku menüde de var)
		android.util.DisplayMetrics dm = getResources().getDisplayMetrics();
		if ((dm.heightPixels / dm.density) < 480) {
			// araçta (800x384) "Sıradaki" kartlarının altı yine kesiliyordu (araç fotoğrafı, 20 Ara): denetim satırı
			// ve aralıklar sıkılaştırılır; dokunma alanları 56 dp ve üstü kalır
			ctl.setPadding(0, dp(2), 0, 0);
			subRow.setPadding(0, dp(2), 0, dp(4));
			tlp.topMargin = 0;
			times.setLayoutParams(tlp);
			compact = true;
		}
		sizeCtl();

		// Sıradakiler (Yolda Müzik listesi)
		queueBox = new LinearLayout(ctx);
		queueBox.setOrientation(LinearLayout.VERTICAL);
		queueBox.setPadding(0, dp(compact ? 6 : 14), 0, 0);
		queueBox.setVisibility(GONE);
		TextView qt = text(ctx, "SIRADAKİ", 12 * ts, true, t.muted);
		qt.setLetterSpacing(0.14f);
		qt.setPadding(0, 0, 0, dp(compact ? 4 : 8));
		queueBox.addView(qt);
		HorizontalScrollView hs = new HorizontalScrollView(ctx);
		hs.setHorizontalScrollBarEnabled(false);
		queueRow = new LinearLayout(ctx);
		queueRow.setOrientation(LinearLayout.HORIZONTAL);
		hs.addView(queueRow);
		queueBox.addView(hs, new LinearLayout.LayoutParams(-1, -2));
		info.addView(queueBox, new LinearLayout.LayoutParams(-1, -2));

		LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(-1, -2);
		if (!wide) ilp.topMargin = dp(20);
		body.setClipChildren(false); // "Sıradaki" yokken oynat düğmesinin ışığı sütunun altında düz çizgiyle kesiliyordu
		if (wide) {
			LinearLayout side = new LinearLayout(ctx);
			side.setOrientation(LinearLayout.VERTICAL);
			side.setClipChildren(false);
			side.addView(top, new LinearLayout.LayoutParams(-1, -2));
			side.addView(info, new LinearLayout.LayoutParams(-1, 0, 1f)); // düğmelerin altında kalan boyun ortasında
			LinearLayout.LayoutParams sl = new LinearLayout.LayoutParams(0, -1, 1f);
			sl.leftMargin = dp(28);
			body.addView(side, sl);
		} else body.addView(info, ilp);
		fits();

		seek.setListener(new YoldaSeekLine.Listener() {
			@Override
			public void onDrag(float f) {
				dragging = true;
				long d = durationNow();
				if (d > 0) pos.setText(MusicFragment.fmt((long) (d * f) / 1000)); // gidilecek yer
			}

			@Override
			public void onSeek(float f) {
				dragging = false;
				long d = durationNow();
				if (d > 0) cb().onSeekTo((long) (d * f));
			}
		});
		body.addOnLayoutChangeListener((v, l, tp, r, b, ol, ot, or, ob) -> {
			if ((r - l != or - ol) || (b - tp != ob - ot)) post(this::fitCover);
		});
	}

	// ---- yaşam döngüsü ----

	@Override
	protected void onAttachedToWindow() {
		super.onAttachedToWindow();
		try {
			MediaSessionCallback c = cb();
			if ((listening != null) && (listening != c)) listening.removeBroadcastListener(this);
			c.addBroadcastListener(this);
			listening = c;
		} catch (Throwable ignore) {
		}
		post(ticker);
		spill(true);
	}

	private ImageView prev, next, shuffleBtn, loopBtn;
	private FrameLayout pf;
	private int ctlKey;
	/** Testler için: çalan bir şey yokken döngü düğmesi bu durumda görünsün. */
	@Nullable
	private YoldaLoop.Mode testLoop;
	@Nullable
	private YoldaLoop.Mode loopShown;

	/**
	 * Denetim satırı: karıştır · önceki · oynat · sonraki · döngü. Beşi birden dar sütuna (320 dp telefon, 640x320 araç)
	 * sığsın diye düğmeler ve aralıklar genişliğe göre seçilir; hiçbiri 48 dp altına inmez.
	 */
	private void sizeCtl() {
		boolean five = loopBtn.getVisibility() != GONE;
		float w = (info.getWidth() > 0) ? info.getWidth() / getResources().getDisplayMetrics().density : 999;
		int key = (five ? 10_000 : 20_000) + Math.min(999, (int) w);
		if (key == ctlKey) return;
		ctlKey = key;
		int[][] sizes = {{64, 96, 80}, {56, 80, 72}, {52, 76, 68}, {48, 72, 66}}; // önceki / sonraki, oynat kutusu (halkasıyla), oynat
		int k = compact ? 1 : 0, side = five ? 96 : 0, gaps = five ? 4 : 2;
		while ((k < sizes.length - 1) && (w - side - 2 * sizes[k][0] - sizes[k][1] < gaps * (five ? 5 : 8))) k++;
		int s = sizes[k][0], p = sizes[k][1], c = sizes[k][2];
		int gap = Math.max(0, Math.min(five ? 16 : 22, (int) ((w - side - 2 * s - p) / gaps)));
		for (ImageView b : new ImageView[]{prev, next}) {
			LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(s), dp(s));
			b.setLayoutParams(lp);
			int pad = dp(Math.round(s * .28f));
			b.setPadding(pad, pad, pad, pad);
		}
		LinearLayout.LayoutParams pl = new LinearLayout.LayoutParams(dp(p), dp(p));
		pl.setMargins(dp(gap), 0, dp(gap), 0);
		pf.setLayoutParams(pl);
		play.setLayoutParams(new LayoutParams(dp(c), dp(c), Gravity.CENTER));
		int pp = dp(Math.round(c * .3f));
		play.setPadding(pp, pp, pp, pp);
		LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(dp(48), dp(48)), r = new LinearLayout.LayoutParams(dp(48), dp(48));
		l.rightMargin = r.leftMargin = dp(gap);
		shuffleBtn.setLayoutParams(l);
		loopBtn.setLayoutParams(r);
	}

	/** Döngü ve karıştır: yalnız şarkıda (radyo, TV, videoda yok). */
	private void updateLoop(MainActivityDelegate a, boolean pend) {
		YoldaLoop.Mode m = YoldaLoop.shown(a);
		if ((m == null) && pend) m = YoldaLoop.all() ? YoldaLoop.Mode.ALL : YoldaLoop.Mode.OFF; // şarkı aranırken de yerinde: başlayınca satır kaymasın
		if (m == null) m = testLoop;
		boolean mix = (testLoop != null) || (pend ? (shuffleBtn.getVisibility() == VISIBLE)
				: (me.aap.fermata.ui.fragment.YoldaMusicPlayer.queueOf(a) != null));
		int lv = (m != null) ? VISIBLE : GONE, sv = (m == null) ? GONE : mix ? VISIBLE : INVISIBLE;
		if (loopBtn.getVisibility() != lv) loopBtn.setVisibility(lv);
		if (shuffleBtn.getVisibility() != sv) shuffleBtn.setVisibility(sv);
		sizeCtl();
		if (m == loopShown) return;
		loopShown = m;
		if (m == null) return;
		boolean on = m != YoldaLoop.Mode.OFF;
		loopBtn.setImageResource(YoldaLoop.icon(m));
		loopBtn.setContentDescription(YoldaLoop.label(m));
		GradientDrawable g = null;
		if (on) {
			g = new GradientDrawable();
			g.setShape(GradientDrawable.OVAL);
			g.setColor(YoldaGlass.primary(getContext(), 0xFFFFFFFF));
		}
		loopBtn.setBackground(g);
		loopBtn.setImageTintList(ColorStateList.valueOf(on ? YoldaStyle.onAccent(getContext()) : 0xFFFFFFFF));
	}

	/** Gösterilen "Sıradaki" listesinin özeti: kumandadan ekleme, karıştırma, döngü değişince alan yenilenir. */
	private String queueSig = "";

	private static String sig(List<YtMusic.Track> q, int idx) {
		StringBuilder b = new StringBuilder();
		for (int i : YoldaLoop.upcoming(q, idx, 12)) b.append(q.get(i).id()).append(' ');
		return b.toString();
	}

	private void syncQueue(MainActivityDelegate a) {
		var q = me.aap.fermata.ui.fragment.YoldaMusicPlayer.queueOf(a);
		if ((q == null) || (q.index() < 0) || (q.index() >= q.list().size()) || sig(q.list(), q.index()).equals(queueSig)) return;
		fillQueue(a, q.list(), q.index(), true);
	}

	/** Alçak yatay ekranda üst düğmelerin altında ada ve denetimlere kalan boy (dp); yer darlığı yoksa ya da ölçülmediyse bol. */
	private float room() {
		return (compact && wide && (body.getHeight() > 0)) ? (body.getHeight() / getResources().getDisplayMetrics().density - 48) : 999;
	}

	/**
	 * Alçak ekranda "Sıradaki" ile sarma / hız satırı birlikte sığmaz: sıradaki varsa o, yoksa öteki. Çok alçakta
	 * (640x320, yan çevrilmiş küçük telefon) sırayla ad küçülür, tek satıra iner, sığmayan satır gizlenir.
	 */
	private void fits() {
		float room = room(), ts = YoldaStyle.textScale(getContext());
		float used = 108 + ((times.getVisibility() == VISIBLE) ? 52 : 0), opsH = 50, small = 23 * ts, line = small * 1.2f; // sanatçı ve düğmeler, süreler
		if ((queueBox.getVisibility() == VISIBLE) && (used + line + 90 > room)) queueBox.setVisibility(GONE);
		boolean q = queueBox.getVisibility() == VISIBLE, two = compact && q;
		boolean o = !two && (used + line + opsH <= room);
		float rest = room - used - (o ? opsH : 0) - (two ? 90 : 0);
		int v = o ? VISIBLE : GONE, lines = (!two && (rest >= 2 * line)) ? 2 : 1;
		float full = (wide ? 29 : 26) * ts, size = titleSize((rest >= lines * full * 1.2f) ? full : small, lines, ts);
		if (Math.abs(title.getTextSize() / getResources().getDisplayMetrics().scaledDensity - size) > .5f) title.setTextSize(size);
		if (ops.getVisibility() != v) ops.setVisibility(v);
		if (title.getMaxLines() != lines) title.setMaxLines(lines);
		// üst etiket düğmelerin yanına sığmıyorsa yarım yazılmaz ("BAĞLANIY…"); bağlanırken oynat düğmesinin halkası döner
		int slot = label.getWidth();
		String say = label.getText().toString();
		if (say.startsWith("AÇILAMADI")) say = "AÇILAMADI…"; // hata uzun: baş sözcüğü sığıyorsa görünsün
		// dar telefonda ("ÇALIYOR", dört düğmenin arasında) harf arası kapanır: yazı yıldıza değmesin
		float em = label.getTextSize(), bare = label.getPaint().measureText(say) - say.length() * em * label.getLetterSpacing();
		float air = labelAir(bare, say.length() * em, slot, dp(16));
		if ((slot > 0) && (Math.abs(label.getLetterSpacing() - air) > .001f)) label.setLetterSpacing(air);
		int lv = ((slot > 0) && (bare + say.length() * em * air > slot - dp(3))) ? INVISIBLE : VISIBLE;
		if (label.getVisibility() != lv) label.setVisibility(lv);
	}

	/** Üst etiketin harf arası: iki yanında toplam {@code free} boşluk kalıyorsa geniş, kalmıyorsa dar. */
	static float labelAir(float bare, float ems, float slot, float free) {
		return (bare + ems * .14f + free <= slot) ? .14f : (bare + ems * .02f + free * .4f <= slot) ? .02f : -.03f;
	}

	private String fitKey = "";
	private float fitSize;

	/** Ad {@code lines} satıra sığmıyorsa yazı bir iki basamak küçülür ("… Gitsem …" diye yarım kalmasın); 18'in altına inmez. */
	private float titleSize(float size, int lines, float ts) {
		int w = title.getWidth() - title.getPaddingLeft() - title.getPaddingRight();
		CharSequence s = title.getText();
		if ((w <= 0) || (s.length() == 0)) return size;
		String key = s + "|" + w + "|" + lines + "|" + size;
		if (key.equals(fitKey)) return fitSize;
		android.text.TextPaint p = new android.text.TextPaint(title.getPaint());
		float sd = getResources().getDisplayMetrics().scaledDensity, got = size;
		for (float k : new float[]{size, 23 * ts, 20 * ts, 18 * ts}) {
			if (k > got) continue;
			got = k;
			p.setTextSize(k * sd);
			if (android.text.StaticLayout.Builder.obtain(s, 0, s.length(), p, w).build().getLineCount() <= lines) break;
		}
		fitKey = key;
		return fitSize = got;
	}

	/** Zemin kamera çentiğinin ve hareket çubuğunun altına kadar iner (solda duvar kâğıdından bir şerit kalıyordu). */
	private void spill(boolean on) {
		if (!(getParent() instanceof ViewGroup g)) return;
		g.setClipToPadding(!on);
		g.setClipChildren(!on);
		if (on && (aura.getLayoutParams() instanceof LayoutParams lp)) {
			int l = -g.getPaddingLeft(), tp = -g.getPaddingTop(), r = -g.getPaddingRight(), b = -g.getPaddingBottom();
			if ((lp.leftMargin == l) && (lp.topMargin == tp) && (lp.rightMargin == r) && (lp.bottomMargin == b)) return;
			lp.setMargins(l, tp, r, b);
			aura.setLayoutParams(lp);
		}
	}

	/** Bu ekranın düğme camı: duvar kâğıdını değil arkasındaki kapak ışığını gösterir. */
	private GradientDrawable pane(float radiusDp) {
		GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{0x33FFFFFF, 0x1AFFFFFF});
		g.setCornerRadius(dp((int) radiusDp));
		g.setStroke(Math.max(1, dp(1)), 0x3DFFFFFF);
		return g;
	}

	@Override
	protected void onDetachedFromWindow() {
		removeCallbacks(ticker);
		if (getTag(TAG_KEY) != null) { // hide() çağrılmadan kaldırıldı: arkadaki ekran boş kalmasın
			setTag(TAG_KEY, null);
			try {
				View b = MainActivityDelegate.get(getContext()).getBody();
				if (b != null) b.setVisibility(VISIBLE);
				View r = MainActivityDelegate.get(getContext()).getYoldaRail();
				if ((r != null) && (r.getVisibility() == INVISIBLE)) r.setVisibility(VISIBLE);
			} catch (Throwable ignore) {
			}
		}
		ring.setBusy(false);
		// kaydolunan nesneden çıkılır: ekran kapanırken cb() başka (ya da hiç) dönebiliyordu, görünüm servise
		// takılı kalıp eski ekranı bellekte tutuyordu (testte yüzlerce sızan çubuk)
		MediaSessionCallback c = listening;
		listening = null;
		if (c != null) {
			try {
				c.removeBroadcastListener(this);
			} catch (Throwable ignore) {
			}
		}
		super.onDetachedFromWindow();
	}

	@Override
	public void onPlaybackStateChanged(MediaSessionCallback cb, PlaybackStateCompat state) {
		post(ticker);
	}

	private void tick() {
		removeCallbacks(ticker);
		if (!isAttachedToWindow()) return;
		try {
			update();
		} catch (Throwable ignore) {
		}
		postDelayed(ticker, 300);
	}

	/** Çalanın favori karşılığı: YouTube yedeğiyle çalan şarkı dahil. */
	@androidx.annotation.Nullable
	public static String[] songEntry(MainActivityDelegate a) {
		String[] e = favEntry(a, a.getMediaSessionCallback());
		return ((e != null) && me.aap.fermata.ui.fragment.YoldaFavs.SONG.equals(e[0])) ? e : null;
	}

	@androidx.annotation.Nullable
	private static String[] favEntry(MainActivityDelegate a, MediaSessionCallback cb) {
		External ex = external(cb);
		if (ex != null) {
			YtMusic.Track tr = ex.track();
			return new String[]{me.aap.fermata.ui.fragment.YoldaFavs.SONG,
					tr.title() + ((tr.artist() != null) ? " · " + tr.artist() : ""),
					me.aap.fermata.ui.fragment.YoldaFavs.songData(tr), tr.thumb()};
		}
		MediaLib.PlayableItem opening = MediaSessionCallback.yoldaOpeningItem();
		return me.aap.fermata.ui.fragment.YoldaFavs.entryOf((opening != null) ? opening : a.getCurrentPlayable());
	}

	private void toggleFav() {
		MainActivityDelegate a = MainActivityDelegate.get(getContext());
		String[] e = favEntry(a, a.getMediaSessionCallback());
		if (e == null) {
			me.aap.fermata.ui.view.YoldaStyle.toast(getContext(), "Bu içerik favorilere eklenemiyor");
			return;
		}
		Context ctx = getContext();
		if (me.aap.fermata.ui.fragment.YoldaFavs.contains(ctx, e[0], e[2])) {
			me.aap.fermata.ui.fragment.YoldaFavs.remove(ctx, e[0], e[2]);
			me.aap.fermata.ui.view.YoldaStyle.toast(ctx, "Favorilerden çıkarıldı");
		} else {
			me.aap.fermata.ui.fragment.YoldaFavs.add(ctx, e[0], e[1], e[2], e[3]);
			me.aap.fermata.ui.view.YoldaStyle.toast(ctx, "★ Favorilere eklendi");
		}
		updateFav(a, a.getMediaSessionCallback());
	}

	/** Şarkı çalarken Müzik sayfasına tek dokunuşla dönülür (dar dikey ekranda yeri yok). */
	private void updateList(MainActivityDelegate a, MediaSessionCallback cb) {
		boolean on = (wide || (YoldaStyle.widthDp(getContext()) >= 380))
				&& ((pending(cb) != null) || (a.getCurrentPlayable() instanceof YtMusicItem) || isMusic(cb));
		int v = on ? VISIBLE : GONE;
		if (listBtn.getVisibility() != v) listBtn.setVisibility(v);
	}

	private void updateFav(MainActivityDelegate a, MediaSessionCallback cb) {
		if (favBtn == null) return;
		String[] e = favEntry(a, cb);
		if (downBtn != null) downBtn.bind(((e != null) && me.aap.fermata.ui.fragment.YoldaFavs.SONG.equals(e[0]))
				? me.aap.fermata.ui.fragment.YoldaFavs.songOf(e[2]) : null);
		boolean on = (e != null) && me.aap.fermata.ui.fragment.YoldaFavs.contains(getContext(), e[0], e[2]);
		favBtn.setImageResource(on ? R.drawable.yi_star : R.drawable.yi_star_border);
		favBtn.setImageTintList(ColorStateList.valueOf(on ? 0xFFFACC15 : 0xFFFFFFFF));
		favBtn.setContentDescription(on ? "Favorilerden çıkar" : "Favorilere ekle");
		favBtn.setAlpha((e != null) ? 1f : 0.35f);
	}

	private void update() {
		fits();
		spill(true);
		disc();
		MainActivityDelegate a = MainActivityDelegate.get(getContext());
		MediaSessionCallback cb = a.getMediaSessionCallback();
		updateFav(a, cb);
		updateList(a, cb);
		updateOps(cb);
		updateLoop(a, pending(cb) != null);
		boolean busy = isBusy(cb);
		ring.setBusy(busy);
		play.setImageResource(cb.isPlaying() ? R.drawable.yi_pause : R.drawable.yi_play);

		Pending pd = pending(cb);
		MediaLib.PlayableItem opening = MediaSessionCallback.yoldaOpeningItem();
		MediaLib.PlayableItem pi = (opening != null) ? opening : a.getCurrentPlayable();
		if (pd != null) {
			String key = "pending:" + pd.title + pd.at;
			if (!key.equals(itemKey)) {
				itemKey = key;
				showInfo(pd.title, pd.sub, false);
				loadCover(a, MusicFragment.bigThumb(pd.thumb), key, false);
				queueBox.setVisibility(GONE);
			}
			label.setText(busyText().toUpperCase(new java.util.Locale("tr")));
			setProgress(0, 0, false);
			return;
		}
		External ex = external(cb);
		if (ex != null) { // YouTube yedeğiyle çalan şarkı: kendi adı, kapağı, sıradakileri
			String k = "ext:" + ex.index() + ":" + ex.track().id();
			if (!k.equals(itemKey)) {
				itemKey = k;
				logo = false;
				YtMusic.Track tr = ex.track();
				showInfo(tr.title(), (tr.artist() != null) ? tr.artist() : "", false);
				loadCover(a, MusicFragment.bigThumb(tr.thumb()), k, false);
				fillQueue(a, ex.queue(), ex.index(), true);
			}
			live.setVisibility(GONE);
			label.setText(busy ? busyText().toUpperCase(new java.util.Locale("tr")) : nowText(cb.isPlaying()));
			long d = Math.max(0, ex.track().durationSec()) * 1000;
			setProgress(position(cb), d, true);
			syncQueue(a);
			return;
		}
		if (pi == null) {
			// Yeni açıldıysa hemen kapanma: çalma birkaç saniye içinde başlar (ilk şarkıda ekran kapanıyordu)
			if (SystemClock.elapsedRealtime() - shownAt > 15_000) hide(a);
			else label.setText(busyText().toUpperCase(new java.util.Locale("tr")));
			return;
		}
		String key = YoldaPlayerBar.itemKey(pi);
		if (!key.equals(itemKey)) {
			itemKey = key;
			metaKey = metaSig(cb.getYoldaMetadata());
			loadItem(a, pi, key);
		}
		if ((opening == null) && YoldaPlayerBar.isYoutube(cb)) {
			applyMeta(a, cb.getYoldaMetadata(), pi, key);
			suggest(a, String.valueOf(title.getText()), key);
		}
		long d = duration();
		boolean isLive = (d <= 0) && pi.isStream() && !(pi instanceof YtMusicItem);
		live.setVisibility(isLive ? VISIBLE : GONE);
		label.setText(isError(cb) ? "AÇILAMADI · TEKRAR DENEMEK İÇİN ▶" : busy ? busyText().toUpperCase(new java.util.Locale("tr"))
				: isLive ? "CANLI YAYIN" : nowText(cb.isPlaying()));
		setProgress(position(cb), d, !isLive);
		syncQueue(a);
	}

	/** Plak: şarkı çalarken kapağın arkasından çıkar, durunca içeri girer. */
	private void disc() {
		YoldaArt.refresh(MainActivityDelegate.get(getContext())); // dalga çalarken oynar, durunca söner
		boolean on = YoldaArt.playing();
		if (on) {
			aura.poke();
			if (times.getVisibility() == VISIBLE) seek.invalidate();
		}
		if (vinyl.getVisibility() != VISIBLE) return;
		vinyl.tint(aura.tint());
		float to = on ? art.getWidth() * .27f : art.getWidth() * .05f;
		if (Math.abs(((vinyl.getTag() instanceof Float f) ? f : -1f) - to) < 1) return;
		vinyl.setTag(to);
		if (YoldaMotion.motionOn()) vinyl.animate().translationX(to).setInterpolator(new DecelerateInterpolator(1.6f)).setDuration(700).start();
		else vinyl.setTranslationX(to);
	}

	private long lastDur;

	/** Sürükleme sırasında kullanılan süre (YouTube yedeğindeki şarkıda öğe süresi yok). */
	private long durationNow() {
		long d = duration();
		return (d > 0) ? d : lastDur;
	}

	private void setProgress(long p, long d, boolean show) {
		int vis = (show && (d > 0)) ? VISIBLE : GONE;
		if (times.getVisibility() != vis) post(this::fitCover); // kapak kalan alana göre yeniden boyutlansın
		times.setVisibility(vis);
		if (d > 0) lastDur = d;
		if ((d <= 0) || dragging) return;
		seek.setProgress(Math.min(1f, p / (float) d));
		pos.setText(MusicFragment.fmt(p / 1000));
		dur.setText(MusicFragment.fmt(d / 1000));
	}

	/** En son öneri aranan ad (aynı şarkı için tekrar aranmasın). */
	@Nullable
	private String suggestKey;

	/**
	 * YouTube'da çalan şarkının bilgisi yoksa (ör. "Kaldığın yerden" ile açıldı): adıyla YouTube Music'te aranır;
	 * kapak ve sanatçı oradan, aynı aramanın diğer şarkıları "Sıradaki" öneriler olarak gösterilir.
	 */
	private void suggest(MainActivityDelegate a, String name, String key) {
		if (TextUtils.isEmpty(name) || name.equals(suggestKey)) return;
		suggestKey = name;
		YtMusic.search(name).main().onSuccess(l -> {
			if (!key.equals(itemKey) || (l == null) || l.isEmpty()) return;
			YtMusic.Track best = l.get(0);
			if (sameSong(name, best.title())) {
				if (cover.getAlpha() < 0.5f) loadCover(a, MusicFragment.bigThumb(best.thumb()), key, false);
				CharSequence st = sub.getText();
				if ((best.artist() != null) && (TextUtils.isEmpty(st) || "YouTube".contentEquals(st))) sub.setText(best.artist());
			}
			List<YtMusic.Track> rest = new java.util.ArrayList<>();
			for (YtMusic.Track tr : l) if (!sameSong(name, tr.title())) rest.add(tr);
			if (!rest.isEmpty()) fillQueue(a, rest, -1, true);
		});
	}

	private void loadItem(MainActivityDelegate a, MediaLib.PlayableItem pi, String key) {
		boolean music = pi instanceof YtMusicItem;
		logo = !music && pi.isStream(); // TV / radyo: kanal logosu beyaz plaka üzerinde
		showInfo(pi.getName(), "", logo);
		if (logo && !pi.isVideo()) coverPh.setImageResource(R.drawable.yi_live); // logosuz radyoda TV simgesi çıkıyordu
		pi.getMediaDescription().main().onSuccess(md -> {
			if (!key.equals(itemKey) || (md == null)) return;
			title.setText(YoldaPlayerBar.displayName(pi, md)); // açıklama başlığı sıra numarası içerebiliyor ("1. TRT 1")
			CharSequence s = md.getSubtitle();
			if (TextUtils.isEmpty(s)) {
				MediaLib.BrowsableItem p = pi.getParent();
				s = (p != null) ? p.getName() : "";
			}
			sub.setText(s);
		});
		if (music) {
			YtMusicItem m = (YtMusicItem) pi;
			loadCover(a, MusicFragment.bigThumb(m.getTrack().thumb()), key, false);
			fillQueue(a, m.getQueue(), m.getIndex(), false);
		} else {
			queueBox.setVisibility(GONE);
			pi.getIconUri().main().onCompletion((u, err) -> {
				if (key.equals(itemKey)) loadCover(a, (u != null) ? u.toString() : null, key, logo);
			});
		}
	}

	/** Oturum bilgisi değiştiyse (YouTube'da yeni video, TV'de yeni program) adı, alt bilgiyi, resmi yenile. */
	private void applyMeta(MainActivityDelegate a, @Nullable MediaMetadataCompat md, MediaLib.PlayableItem pi,
												 String key) {
		String sig = metaSig(md);
		if ((sig == null) || sig.equals(metaKey)) return;
		metaKey = sig;
		String tt = metaTitle(md);
		if (!TextUtils.isEmpty(tt)) title.setText(tt);
		String st = metaSub(md);
		if (!TextUtils.isEmpty(st)) sub.setText(st);
		Bitmap bm = metaBitmap(md);
		if (bm != null) {
			setCover(bm, logo);
			return;
		}
		String u = metaArtUri(md);
		if (u == null) return;
		if (pi instanceof YtMusicItem) u = MusicFragment.bigThumb(u);
		loadCover(a, u, key, logo);
	}

	/** Kapak gelene dek kutunun zemini: temanın iki rengi, hep opak. */
	private GradientDrawable plain() {
		return new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{t.blobs[0] | 0xFF000000, t.blobs[2] | 0xFF000000});
	}

	private void showInfo(String name, String subtitle, boolean logoMode) {
		title.setText(name);
		sub.setText(subtitle);
		cover.animate().alpha(0f).setDuration(120).start();
		if (logoMode) aura.set(null); // şarkıda eskisi, yeni kapak gelene dek kalır
		GradientDrawable ab;
		if (logoMode) {
			ab = new GradientDrawable();
			ab.setColor(androidx.core.graphics.ColorUtils.blendARGB(t.base | 0xFF000000, 0xFFFFFFFF, 0.18f)); // logo gelene dek koyu plaka (opak: saydamda gölge içeride kare gibi görünüyordu): logosuz yayında koskoca beyaz kare kalıyordu
		} else {
			ab = plain();
		}
		art.setBackground(ab);
		coverPh.setImageResource(logoMode ? R.drawable.yi_tv : R.drawable.yi_music);
		coverPh.setColorFilter(0xE6FFFFFF);
		cover.setScaleType(logoMode ? ImageView.ScaleType.FIT_CENTER : ImageView.ScaleType.CENTER_CROP);
		fitCover();
	}

	private void loadCover(MainActivityDelegate a, @Nullable String url, String key, boolean logoMode) {
		if (url == null) return;
		a.getLib().getBitmap(url, true, true).main().onCompletion((bmp, err) -> {
			if ((bmp == null) || !key.equals(itemKey)) return;
			setCover(bmp, logoMode);
		});
	}

	private void setCover(Bitmap bmp, boolean logoMode) {
		if (logoMode && (art.getBackground() instanceof GradientDrawable g)) {
			g.setColor(0xF0FFFFFF); // koyu logolar okunsun
			coverPh.setImageDrawable(null);
		}
		cover.setImageBitmap(bmp);
		cover.animate().alpha(1f).setDuration(260).start();
		if (!logoMode) aura.set(bmp);
	}

	/** Kapak: ad + ilerleme + düğmeler sığacak en büyük kare; logo ise iç boşluklu. */
	private void fitCover() {
		int bw = body.getWidth();
		int bh = body.getHeight();
		if ((bw <= 0) || (bh <= 0)) return;
		sizeCtl();
		fits();
		int c;
		boolean disc = wide && !logo && (bw >= dp(560)); // plağa yer var
		if (wide) {
			c = Math.min(bh, (int) (bw * (disc ? 0.40f : 0.42f)));
		} else {
			info.measure(MeasureSpec.makeMeasureSpec(bw, MeasureSpec.EXACTLY),
					MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
			c = Math.min(bw - dp(24), bh - info.getMeasuredHeight() - dp(28));
		}
		c = Math.max(dp(96), Math.min(dp(440), c));
		int sw = c + (disc ? Math.round(c * .20f) : 0), vs = Math.round(c * .92f);
		ViewGroup.LayoutParams st = stand.getLayoutParams(), lp = art.getLayoutParams(), vl = vinyl.getLayoutParams();
		if ((lp.width != c) || (st.width != sw)) {
			lp.width = lp.height = c;
			art.setLayoutParams(lp);
			st.width = sw;
			st.height = c;
			stand.setLayoutParams(st);
			vl.width = vl.height = vs;
			vinyl.setLayoutParams(vl);
		}
		int dv = disc ? VISIBLE : GONE;
		if (vinyl.getVisibility() != dv) vinyl.setVisibility(dv);
		int size = c;
		stand.post(() -> { // ışık kapağın tam arkasında
			int[] x = new int[2], y = new int[2];
			art.getLocationInWindow(x);
			aura.getLocationInWindow(y);
			aura.cover(x[0] - y[0] + size / 2f, x[1] - y[1] + size / 2f, size);
		});
		int pad = logo ? c / 6 : Math.round(c * .3f);
		coverPh.setPadding(pad, pad, pad, pad);
		int cp = logo ? c / 8 : 0;
		cover.setPadding(cp, cp, cp, cp);
	}

	private void fillQueue(MainActivityDelegate a, List<YtMusic.Track> q, int current, boolean viaYoutube) {
		queueRow.removeAllViews();
		List<Integer> order = new java.util.ArrayList<>();
		if (current < 0) for (int i = 0; i < Math.min(12, q.size()); i++) order.add(i); // öneriler: sıra değil
		else order = YoldaLoop.upcoming(q, current, 12);
		queueSig = (current < 0) ? "" : sig(q, current);
		if (order.isEmpty()) {
			queueBox.setVisibility(GONE);
			return;
		}
		Context ctx = getContext();
		for (int idx : order) {
			YtMusic.Track tr = q.get(idx);
			LinearLayout card = new LinearLayout(ctx);
			card.setOrientation(LinearLayout.HORIZONTAL);
			card.setGravity(Gravity.CENTER_VERTICAL);
			card.setPadding(dp(6), dp(6), dp(12), dp(6));
			card.setBackground(pane(16));
			card.setClickable(true);
			card.setOnClickListener(v -> {
				// Müzik denetleyicisi çalar: doğrudan olmazsa YouTube Music sitesine kendisi geçer
				MusicFragment.playTracks(a, q, idx);
				post(ticker);
			});
			ImageView th = new ImageView(ctx);
			th.setScaleType(ImageView.ScaleType.CENTER_CROP);
			th.setClipToOutline(true);
			th.setOutlineProvider(new android.view.ViewOutlineProvider() {
				@Override
				public void getOutline(View v, android.graphics.Outline o) {
					o.setRoundRect(0, 0, v.getWidth(), v.getHeight(), dp(10));
				}
			});
			GradientDrawable ph = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{t.blobs[0], t.blobs[2]});
			th.setBackground(ph);
			card.addView(th, new LinearLayout.LayoutParams(dp(44), dp(44)));
			if (tr.thumb() != null) {
				a.getLib().getBitmap(tr.thumb(), true, true).main().onCompletion((bmp, err) -> {
					if (bmp != null) th.setImageBitmap(bmp);
				});
			}
			LinearLayout tx = new LinearLayout(ctx);
			tx.setOrientation(LinearLayout.VERTICAL);
			tx.setPadding(dp(10), 0, 0, 0);
			TextView n = text(ctx, tr.title(), 14, true, t.ink);
			n.setSingleLine(true);
			n.setEllipsize(TextUtils.TruncateAt.END);
			n.setMaxWidth(dp(160));
			tx.addView(n);
			TextView s = text(ctx, (tr.artist() != null) ? tr.artist() : "", 12, false, t.muted);
			s.setSingleLine(true);
			s.setEllipsize(TextUtils.TruncateAt.END);
			s.setMaxWidth(dp(160));
			tx.addView(s);
			card.addView(tx);
			LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, dp(56));
			lp.rightMargin = dp(10);
			queueRow.addView(card, lp);
		}
		queueBox.setVisibility(VISIBLE);
		post(this::fitCover);
	}

	// ---- yardımcılar ----

	@androidx.annotation.Nullable
	private MediaSessionCallback listening;

	private MediaSessionCallback cb() {
		return MainActivityDelegate.get(getContext()).getMediaSessionCallback();
	}

	private long duration() {
		MediaLib.PlayableItem pi = MainActivityDelegate.get(getContext()).getCurrentPlayable();
		if (pi == null) return 0;
		return YoldaPlayerBar.durationOf(pi);
	}

	/** Çalanın süresi (bilinmiyorsa / canlıysa 0). */
	public static long durationOf(@androidx.annotation.Nullable MediaLib.PlayableItem pi) {
		long d = (pi == null) ? 0 : YoldaPlayerBar.durationOf(pi);
		External e = external;
		if ((d <= 0) && (e != null) && (pi != null) && YoldaPlayerBar.isYoutubeItem(pi)) d = Math.max(0, e.track().durationSec()) * 1000L;
		return d;
	}

	public static long positionOf(MediaSessionCallback cb) {
		return position(cb);
	}

	static long position(MediaSessionCallback cb) {
		PlaybackStateCompat st = cb.getPlaybackState();
		if (st == null) return 0;
		long p = st.getPosition();
		if (st.getState() == PlaybackStateCompat.STATE_PLAYING) {
			long dt = SystemClock.elapsedRealtime() - st.getLastPositionUpdateTime();
			if (dt > 0) p += (long) (dt * Math.max(0.1f, st.getPlaybackSpeed()));
		}
		return Math.max(0, p);
	}

	private LinearLayout ops;
	private TextView back15, fwd30, speedChip, sleepChip;

	private TextView opChip(Context ctx, String label, String desc, View.OnClickListener click) {
		TextView c = text(ctx, label, 13, true, 0xFFFFFFFF);
		c.setGravity(Gravity.CENTER);
		c.setSingleLine(true);
		c.setIncludeFontPadding(false);
		c.setPadding(0, 0, 0, 0);
		c.setBackground(pane(999));
		c.setContentDescription(desc);
		c.setClickable(true);
		c.setFocusable(true);
		c.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			click.onClick(v);
		});
		return c;
	}

	/** İşlem satırı: sarma ve hız yalnız sarılabilen içerikte (canlı yayında yok); uyku kalan süreyi gösterir. */
	private void updateOps(MediaSessionCallback cb) {
		if ((ops == null) || (ops.getVisibility() != VISIBLE)) return;
		var eng = cb.getEngine();
		boolean seek = (eng != null) && eng.canSeek();
		int v = seek ? VISIBLE : GONE;
		if (back15.getVisibility() != v) {
			back15.setVisibility(v);
			fwd30.setVisibility(v);
			speedChip.setVisibility(v);
		}
		String sl = me.aap.fermata.ui.fragment.YoldaPlayerOps.sleepLabel(me.aap.fermata.ui.fragment.YoldaPlayerOps.sleepLeftMin());
		if (!sl.contentEquals(sleepChip.getText())) sleepChip.setText(sl);
		var cur = MainActivityDelegate.get(getContext()).getCurrentPlayable();
		String sp = me.aap.fermata.ui.fragment.YoldaPlayerOps.speedLabel(
				me.aap.fermata.ui.fragment.YoldaPlayerOps.speed((cur != null) ? cur.getId() : null));
		if (!sp.contentEquals(speedChip.getText())) speedChip.setText(sp);
	}

	private ImageView iconButton(Context ctx, int icon, String desc) {
		ImageView b = new ImageView(ctx);
		b.setImageResource(icon);
		b.setImageTintList(ColorStateList.valueOf(0xFFFFFFFF));
		b.setScaleType(ImageView.ScaleType.FIT_CENTER);
		b.setPadding(dp(12), dp(12), dp(12), dp(12));
		b.setContentDescription(desc);
		b.setClickable(true);
		b.setFocusable(true);
		return b;
	}

	private static TextView text(Context ctx, String s, float size, boolean bold, int color) {
		TextView v = YoldaKit.whole(new TextView(ctx));
		v.setText(s);
		v.setTextSize(size);
		v.setTextColor(color);
		if (bold) v.setTypeface(Typeface.DEFAULT_BOLD);
		return v;
	}

	int dp(int v) {
		return Math.round(v * getResources().getDisplayMetrics().density);
	}

	/**
	 * Oynat düğmesinin çevresinde dönen ince halka: yayın bağlanırken / tamponlarken. Animatör yerine kare
	 * kare çizilir; cihazda animasyonlar kapalıysa (erişilebilirlik) halka döndürülmeden sabit çizilir
	 * (sonsuz animatör animasyonlar kapalıyken ana iş parçacığını durmadan meşgul ediyordu).
	 */
	static final class BusyRing extends View {
		private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
		private final RectF r = new RectF();
		private boolean busy;

		BusyRing(Context ctx) {
			super(ctx);
			p.setStyle(Paint.Style.STROKE);
			p.setStrokeCap(Paint.Cap.ROUND);
			p.setColor(0xFFFFFFFF);
			setVisibility(INVISIBLE);
		}

		void setBusy(boolean b) {
			if (busy == b) return;
			busy = b;
			setVisibility(b ? VISIBLE : INVISIBLE);
			invalidate();
		}

		private static boolean animate(Context ctx) {
			if (Build.VERSION.SDK_INT >= 26) return ValueAnimator.areAnimatorsEnabled();
			try {
				return android.provider.Settings.Global.getFloat(ctx.getContentResolver(),
						android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f;
			} catch (Throwable ex) {
				return true;
			}
		}

		@Override
		protected void onDraw(@NonNull Canvas c) {
			if (!busy) return;
			float w = Math.max(2f, getWidth() * 0.035f);
			p.setStrokeWidth(w);
			r.set(w, w, getWidth() - w, getHeight() - w);
			boolean anim = animate(getContext());
			float angle = anim ? (SystemClock.uptimeMillis() % 900) * 360f / 900f : -90f;
			c.drawArc(r, angle, anim ? 100 : 300, false, p);
			if (anim && isAttachedToWindow()) postInvalidateOnAnimation();
		}
	}
}
