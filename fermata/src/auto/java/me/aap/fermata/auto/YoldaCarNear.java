package me.aap.fermata.auto;

import android.bluetooth.BluetoothClass;
import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import androidx.annotation.Nullable;

import me.aap.fermata.ui.fragment.YoldaCarOpen;
import me.aap.fermata.ui.fragment.YoldaLog;

/**
 * Arabanın Bluetooth'u bağlanınca (uygulama kapalı olsa da) çalışır ve Android Auto bağlanana kadar beklemeyi başlatır.
 * Kulaklık, hoparlör ve saat arabadan sayılmaz.
 */
public class YoldaCarNear extends BroadcastReceiver {
	@Override
	public void onReceive(Context ctx, Intent intent) {
		if (BluetoothDevice.ACTION_ACL_DISCONNECTED.equals(intent.getAction())) {
			gone(ctx, intent);
			return;
		}
		if (!BluetoothDevice.ACTION_ACL_CONNECTED.equals(intent.getAction())) return;
		try {
			if (!YoldaCarOpen.hasPermission(ctx) || !YoldaCarWait.isWanted(ctx)) return;
			@SuppressWarnings("deprecation")
			BluetoothDevice dev = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
			if (dev == null) return;
			BluetoothClass cls = dev.getBluetoothClass();
			if (!isCar((cls == null) ? null : cls.getDeviceClass())) return;
			YoldaLog.add("Arabanın Bluetooth'u bağlandı: Android Auto bekleniyor");
			YoldaCarOpen.carNear(ctx);
			YoldaCarWait.start(ctx);
		} catch (Throwable ex) { // izin o anda geri alınmış olabilir
			YoldaLog.add("Arabanın Bluetooth'u okunamadı: " + ex);
		}
	}

	/**
	 * Arabanın Bluetooth'u kesildi: aracın yeri kaydedilir. Yalnız kendini araba diye tanıtan cihaz sayılır (kulaklık çıkınca
	 * park yeri yazılmasın). Android Auto da kesiliyorsa önce onun kaydı düşsün diye biraz beklenir.
	 */
	private void gone(Context ctx, Intent intent) {
		try {
			if (!YoldaCarOpen.hasPermission(ctx)) return;
			@SuppressWarnings("deprecation")
			BluetoothDevice dev = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
			BluetoothClass cls = (dev == null) ? null : dev.getBluetoothClass();
			if ((cls == null) || (cls.getDeviceClass() != BluetoothClass.Device.AUDIO_VIDEO_CAR_AUDIO)) return;
			PendingResult wait = goAsync();
			new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
				try {
					me.aap.fermata.ui.fragment.YoldaPark.bluetoothGone(ctx.getApplicationContext());
				} catch (Throwable ex) {
					YoldaLog.add("Park yeri kaydedilemedi: " + ex);
				} finally {
					if (wait != null) wait.finish();
				}
			}, 4000);
		} catch (Throwable ex) {
			YoldaLog.add("Arabanın Bluetooth'u okunamadı: " + ex);
		}
	}

	/** Araç seti ya da araç ses sistemi; türünü bildirmeyen ses cihazı da araba olabilir (yalnız kısa süre beklenir). */
	public static boolean isCar(@Nullable Integer cls) {
		if (cls == null) return true;
		return (cls == BluetoothClass.Device.AUDIO_VIDEO_HANDSFREE) || (cls == BluetoothClass.Device.AUDIO_VIDEO_CAR_AUDIO)
				|| (cls == BluetoothClass.Device.AUDIO_VIDEO_UNCATEGORIZED);
	}
}
