package me.aap.fermata.ui.fragment;

import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.util.concurrent.Callable;

/**
 * Yolda internet sık takılır (tünel, baz istasyonu değişimi): zaman aşımı ya da kopan bağlantıda istek kısa bir
 * aradan sonra bir kez daha denenir. İnternet hiç yoksa (ad çözülemez), sunucu hata döndürdüyse ya da sertifika
 * sorunluysa yeniden denemenin yararı yok: hata hemen iletilir.
 */
final class YoldaNet {
	/** İki deneme arasındaki süre; testlerde kısaltılır. */
	static long pauseMs = 700;

	private YoldaNet() {
	}

	static <T> T retry(Callable<T> job) throws Exception {
		try {
			return job.call();
		} catch (SocketTimeoutException | SocketException ex) {
			Thread.sleep(pauseMs);
			return job.call();
		}
	}
}
