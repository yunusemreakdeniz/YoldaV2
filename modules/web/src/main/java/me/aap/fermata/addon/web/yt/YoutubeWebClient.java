package me.aap.fermata.addon.web.yt;

import android.webkit.WebResourceRequest;
import android.webkit.WebView;

import androidx.annotation.NonNull;

import me.aap.fermata.addon.web.FermataWebClient;
import me.aap.fermata.addon.web.WebBrowserFragment;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.utils.log.Log;

/**
 * @author Andrey Pavlenko
 */
public class YoutubeWebClient extends FermataWebClient {

	@Override
	public boolean shouldOverrideUrlLoading(@NonNull WebView view, @NonNull WebResourceRequest request) {
		if (isAppLink(request.getUrl())) return openAppLink(view, request); // intent:// vb. hata sayfası açmasın
		// Yolda Müzik: YouTube Music sayfası bu (arkadaki) YouTube sayfasında çalar; tarayıcıya taşınmasın
		String h = request.getUrl().getHost();
		if ((h != null) && h.endsWith("music.youtube.com")) return false;
		if (!isYoutubeUri(request.getUrl())) {
			if (!request.hasGesture()) return !own(h); // dokunmadan: sayfanın kendi yönlendirmesi
			MainActivityDelegate a = MainActivityDelegate.get(view.getContext());

			try {
				if (!(a.showFragment(
						me.aap.fermata.R.id.web_browser_fragment) instanceof WebBrowserFragment f))
					return false;
				f.loadUrl(request.getUrl().toString());
				return true;
			} catch (IllegalArgumentException ex) {
				Log.d(ex);
			}
		}

		return false;
	}

	/**
	 * Dokunmadan gelen yönlendirme: YouTube, girişsiz açılışta kısa bir Google hesap / izin denetimine gidip döner.
	 * Tarayıcı sayfasına taşınınca şarkının yüklemesi iptal oluyor, müzik hiç başlamıyor, tarayıcı da kendiliğinden
	 * açılıyordu (emülatör günlüğü, 27 Ara). Google'ınki sayfada sürer; başka yere giden (reklam) yok sayılır.
	 */
	private static boolean own(@androidx.annotation.Nullable String host) {
		boolean ok = google(host);
		me.aap.fermata.ui.fragment.YoldaLog.add("YouTube: sayfa kendisi " + host + " adresine yöneldi, " + (ok ? "sayfada sürüyor" : "yok sayıldı"));
		return ok;
	}

	static boolean google(@androidx.annotation.Nullable String host) {
		return (host != null) && host.toLowerCase(java.util.Locale.ROOT).matches("(.+\\.)?google\\.[a-z]{2,3}(\\.[a-z]{2})?");
	}
}
