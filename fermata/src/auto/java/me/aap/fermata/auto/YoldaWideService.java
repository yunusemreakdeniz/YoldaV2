package me.aap.fermata.auto;

import com.google.android.apps.auto.sdk.CarActivity;

/**
 * "Yolda Tam Ekran" (kullanıcı isteği 31 Ara): Android Auto 18.3 ile gelen tasarımda harita uygulamaları alt çubuğun
 * altına kadar uzanıyor. Bu giriş manifestte kapalı durur; Ayarlar, Araç'tan açılır, asıl giriş ({@link CarService}) değişmez.
 */
public class YoldaWideService extends CarService {
	@Override
	public Class<? extends CarActivity> getCarActivity() {
		return YoldaWideActivity.class;
	}

	/** Aynı giriş, hem olağan hem harita türüyle: hangisini Android Auto'nun tanıdığı ancak araçta görülür. */
	public static class Both extends YoldaWideService {
	}
}
