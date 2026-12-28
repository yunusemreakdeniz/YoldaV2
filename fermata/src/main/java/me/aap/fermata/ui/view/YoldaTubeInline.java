package me.aap.fermata.ui.view;

import android.view.ViewGroup;

import androidx.annotation.Nullable;

/**
 * YouTube görüntüsünü Pano'daki video alanında göstermek için köprü. YouTube eklentisi (ayrı modül, bu modüle
 * bağlı) kendini {@link #host} olarak kaydeder: görüntünün çizildiği görünümü (tam ekranda video yüzeyi, yoksa
 * sayfa) geçici olarak Pano'daki alana taşır, YouTube ekranı açılınca yerine geri koyar.
 */
public final class YoldaTubeInline {
	public interface Host {
		/** Görüntüyü {@code target} içine taşı; olmazsa false. */
		boolean moveTo(ViewGroup target);

		/** Taşınan görünümü kendi yerine geri koy (taşınmamışsa bir şey yapma). */
		void restore();

		/** Oynayan videonun {@code w×h} karesini ister: "en x boy:RRGGBB…" (okunamazsa boş), ana iş parçacığında. İstenemiyorsa false. */
		default boolean grab(int w, int h, java.util.function.Consumer<String> to) {
			return false;
		}

		/** YouTube sayfasının web görünümü (Pano'ya taşınmış olsa da). */
		@Nullable
		default android.view.View page() {
			return null;
		}
	}

	@Nullable
	public static volatile Host host;

	private YoldaTubeInline() {
	}

	public static boolean show(ViewGroup target) {
		Host h = host;
		try {
			return (h != null) && h.moveTo(target);
		} catch (Throwable ex) {
			me.aap.utils.log.Log.e(ex, "YouTube görüntüsü Pano'ya taşınamadı");
			return false;
		}
	}

	/**
	 * YouTube'un web görünümü, Pano'daki küçük ekrana taşınmış olsa da. Taşınınca sayfanın kendi görünüm
	 * ağacında bulunmuyor: Yolda Müzik onu "sayfa kapanmış" sanıp şarkıyı durmadan yeniden açıyordu.
	 */
	@Nullable
	public static android.webkit.WebView page() {
		Host h = host;
		try {
			// yalnız ekrana bağlı görünüm: ekran yeniden kurulunca (tema, dönme) eski sayfa ölü kalıyor, ona yazılan
			// komutlar boşa gidip müzik "null" dönüyordu
			return ((h != null) && (h.page() instanceof android.webkit.WebView w) && w.isAttachedToWindow()) ? w : null;
		} catch (Throwable ex) {
			return null;
		}
	}

	public static void restore() {
		Host h = host;
		if (h == null) return;
		try {
			h.restore();
		} catch (Throwable ex) {
			me.aap.utils.log.Log.e(ex, "YouTube görüntüsü yerine konamadı");
		}
	}
}
