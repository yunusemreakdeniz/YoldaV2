package me.aap.fermata.ui.fragment;

import android.content.Intent;
import android.net.Uri;

import androidx.annotation.Nullable;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import me.aap.fermata.R;
import me.aap.fermata.media.lib.IntentPlayable;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.view.YoldaStyle;

/**
 * Telefondan araca gönder (Mola'dan uyarlandı): başka bir uygulamada "Paylaş → Yolda" denince paylaşılan şey Yolda'da
 * açılır; Android Auto bağlıysa araçta çalar. YouTube bağlantısı oynatıcıda, yayın adresi (m3u8, mp3, aac…)
 * doğrudan, başka sayfa tarayıcıda; bağlantısız yazı YouTube'da aranır.
 */
public final class YoldaShare {
	private static final Pattern URL = Pattern.compile("https?://[^\\s\"'<>]+");
	private static final Pattern YT_ID = Pattern.compile(
			"(?:youtu\\.be/|[?&]v=|/shorts/|/live/|/embed/)([A-Za-z0-9_-]{11})");

	private YoldaShare() {
	}

	/** Yazıdaki ilk bağlantı (sondaki noktalama atılır); yoksa null. */
	@Nullable
	static String firstUrl(@Nullable String text) {
		if (text == null) return null;
		Matcher m = URL.matcher(text);
		if (!m.find()) return null;
		return m.group().replaceAll("[.,;:!?)\\]]+$", "");
	}

	/** YouTube video kimliği (11 karakter); değilse null. */
	@Nullable
	static String youtubeId(String url) {
		String l = url.toLowerCase(Locale.ROOT);
		if (!l.contains("youtube.com") && !l.contains("youtu.be")) return null;
		Matcher m = YT_ID.matcher(url);
		return m.find() ? m.group(1) : null;
	}

	/** Doğrudan çalınacak yayın adresi mi (radyo / TV akışı, ses dosyası). */
	static boolean isStream(String url) {
		String l = url.replaceAll("[?#].*$", "").toLowerCase(Locale.ROOT); // sorgu kısmı atılır
		return l.endsWith(".m3u8") || l.endsWith(".m3u") || l.endsWith(".pls") || l.endsWith(".mp3") || l.endsWith(".aac")
				|| l.endsWith(".ogg") || l.endsWith(".opus") || l.endsWith(".mp4") || l.endsWith(".ts") || l.contains("/stream")
				|| l.contains("/listen") || l.contains("/live.");
	}

	/** Paylaşım ise açar ve true döner. */
	public static boolean handle(MainActivityDelegate a, Intent intent) {
		if (Intent.ACTION_VIEW.equals(intent.getAction()) && (intent.getData() != null)
				&& ("geo".equals(intent.getData().getScheme()) || "google.navigation".equals(intent.getData().getScheme()))) {
			String to = geoDest(intent.getData().toString()); // başka uygulamadaki konum: "Yolda ile aç"
			intent.setAction(Intent.ACTION_MAIN).setData(null);
			if (to != null) me.aap.utils.app.App.get().getHandler().postDelayed(() -> NavFragment.openShared(a, to, null), 300);
			return true;
		}
		if (!Intent.ACTION_SEND.equals(intent.getAction())) return false;
		CharSequence cs = intent.getCharSequenceExtra(Intent.EXTRA_TEXT);
		String text = (cs != null) ? cs.toString().trim() : "";
		if (text.isEmpty()) return false;
		intent.setAction(Intent.ACTION_MAIN); // döndürmede / yeniden açılışta tekrar çalışmasın
		String url = firstUrl(text);
		YoldaLog.add("Paylaşıldı: " + ((url != null) ? url : text));
		me.aap.utils.app.App.get().getHandler().postDelayed(() -> open(a, text, url), 300);
		return true;
	}

	/** "geo:39.9,32.8?q=Kızılay" → "Kızılay"; "geo:39.9,32.8" → "39.9,32.8"; yer yoksa null. */
	@Nullable
	static String geoDest(String uri) {
		String s = uri.replaceFirst("^[a-z.]+:(//)?", "");
		Matcher m = Pattern.compile("(?:^|[?&])q=([^&]+)").matcher(s);
		String q = null;
		try {
			if (m.find()) q = java.net.URLDecoder.decode(m.group(1), "UTF-8").trim();
		} catch (Exception ignore) {
		}
		if ((q != null) && !q.isEmpty()) {
			Matcher ll = Pattern.compile("^(-?\\d+\\.\\d+,\\s*-?\\d+\\.\\d+)\\s*(\\(.*\\))?$").matcher(q);
			return ll.find() ? ll.group(1) : q;
		}
		String ll = s.replaceAll("[?;].*$", "").trim();
		return (ll.matches("-?\\d+(\\.\\d+)?,-?\\d+(\\.\\d+)?") && !ll.matches("0(\\.0+)?,0(\\.0+)?")) ? ll : null;
	}

	private static void open(MainActivityDelegate a, String text, @Nullable String url) {
		if (YoldaMapsSync.isMap(url)) {
			YoldaStyle.toast(a.getContext(), "Yer açılıyor");
			YoldaMapsSync.resolve(url, text, to -> {
				if (to == null) YoldaStyle.toast(a.getContext(), "Paylaşılan yer anlaşılamadı");
				else NavFragment.openShared(a, to, YoldaMapsSync.nameOf(text));
			});
			return;
		}
		if (url == null) { // bağlantı yok: YouTube'da ara
			YoldaStyle.toast(a.getContext(), "YouTube'da aranıyor: " + text);
			YoutubeHomeFragment.searchFor(a, text);
			return;
		}
		String id = youtubeId(url);
		if (id != null) {
			YoldaStyle.toast(a.getContext(), "Yolda'da açılıyor");
			MusicFragment.releaseYoutube();
			Object f = a.showFragment(R.id.youtube_fragment);
			if (f != null) try {
				f.getClass().getMethod("loadVideo", String.class).invoke(f, "https://m.youtube.com/watch?v=" + id);
			} catch (Throwable ex) {
				YoldaLog.add("Paylaşılan video açılamadı: " + ex.getClass().getSimpleName());
			}
			return;
		}
		if (isStream(url)) {
			YoldaStyle.toast(a.getContext(), "Yayın çalınıyor");
			a.getMediaServiceBinder().playItem(new IntentPlayable(a, Uri.parse(url)));
			return;
		}
		YoldaStyle.toast(a.getContext(), "Tarayıcıda açılıyor");
		HomeFragment.openWeb(a, url);
	}
}
