package me.aap.fermata.auto;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.support.car.Car;
import android.support.car.CarConnectionCallback;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.apps.auto.sdk.service.CarFirstPartyManager;

import me.aap.fermata.ui.fragment.YoldaCarOpen;
import me.aap.fermata.ui.fragment.YoldaLog;

/**
 * Süreç nasıl başlarsa başlasın (Android Auto, Bluetooth, bildirim) araç bağlantısını izlemeye başlar; veri sunmaz.
 * Araç ekranında açma isteği de burada: Android Auto'nun kendi "uygulamayı aç" çağrısı.
 */
public class YoldaCarStart extends ContentProvider {
	private static final long GIVE_UP = 4500;
	private static Car car;

	@Override
	public boolean onCreate() {
		Context ctx = getContext();
		if (ctx == null) return false;
		// Sağlayıcılar Application.onCreate'ten önce çalışır: uygulama hazır olunca
		new Handler(Looper.getMainLooper()).post(() -> {
			try {
				YoldaCarOpen.init(ctx, YoldaCarStart::open);
			} catch (Throwable ex) {
				YoldaLog.add("Araç bağlantısı izlenemiyor: " + ex);
			}
		});
		return true;
	}

	private static void open(Context ctx) {
		close();
		Handler h = new Handler(Looper.getMainLooper());
		car = Car.createCar(ctx, new CarConnectionCallback() {
			@Override
			public void onConnected(Car c) {
				try {
					Object m = c.getCarManager(CarFirstPartyManager.SERVICE_NAME);
					if (m instanceof CarFirstPartyManager fp) {
						Intent i = new Intent(Intent.ACTION_MAIN);
						i.addCategory("com.google.android.gms.car.category.CATEGORY_PROJECTION");
						i.setClassName(ctx.getPackageName(), CarService.class.getName());
						fp.startCarActivity(i);
					} else {
						YoldaLog.add("Araç ekranı: Android Auto açma isteğini tanımadı");
					}
				} catch (Throwable ex) {
					YoldaLog.add("Araç ekranı: Android Auto isteği kabul etmedi: " + ex);
				}
			}

			@Override
			public void onDisconnected(Car c) {
			}
		}, h);
		if (car == null) {
			YoldaLog.add("Araç ekranı: Android Auto hizmeti yok");
			return;
		}
		Car mine = car;
		car.connect();
		h.postDelayed(() -> {
			if (car == mine) close();
		}, GIVE_UP);
	}

	private static void close() {
		Car c = car;
		car = null;
		if (c == null) return;
		try {
			c.disconnect();
		} catch (Throwable ignore) { // bağlanmamış olabilir
		}
	}

	@Nullable
	@Override
	public Cursor query(@NonNull Uri uri, @Nullable String[] p, @Nullable String s, @Nullable String[] a, @Nullable String o) {
		return null;
	}

	@Nullable
	@Override
	public String getType(@NonNull Uri uri) {
		return null;
	}

	@Nullable
	@Override
	public Uri insert(@NonNull Uri uri, @Nullable ContentValues v) {
		return null;
	}

	@Override
	public int delete(@NonNull Uri uri, @Nullable String s, @Nullable String[] a) {
		return 0;
	}

	@Override
	public int update(@NonNull Uri uri, @Nullable ContentValues v, @Nullable String s, @Nullable String[] a) {
		return 0;
	}
}
