package me.aap.fermata.media.yt;

import android.Manifest;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import me.aap.utils.app.App;
import me.aap.utils.log.Log;

/**
 * İnen şarkının telefondaki kopyası (kullanıcı isteği 27 Ara: "müzikler telefona da insin"): Müzik/Yolda klasörü.
 * Telefonun müzik uygulamaları ve dosya yöneticisi görür, Yolda silinse de kalır. Yolda kendi kopyasından çalar.
 */
public final class YtPhoneCopy {
	/** Kullanıcıya gösterilen yer. */
	public static final String PLACE = "Müzik/Yolda";
	private static final String FOLDER = "Yolda", OFF = "kapali";

	private YtPhoneCopy() {
	}

	private static SharedPreferences prefs() {
		return App.get().getSharedPreferences("muzik_telefon", Context.MODE_PRIVATE);
	}

	public static boolean enabled() {
		return !prefs().getBoolean(OFF, false);
	}

	public static void setEnabled(boolean on) {
		prefs().edit().putBoolean(OFF, !on).apply();
		if (on) YtOffline.copyMissing();
	}

	public static boolean has(@NonNull String id) {
		return prefs().contains("k_" + id);
	}

	/** Telefondaki kopya sayısı. */
	public static int count() {
		int n = 0;
		for (String k : prefs().getAll().keySet()) if (k.startsWith("k_")) n++;
		return n;
	}

	/** Kopyayı yazabilir miyiz: Android 9'da depolama izni gerekir, sonrakilerde izin istemez. */
	public static boolean allowed() {
		return (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
				|| (App.get().checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED);
	}

	/** Kopya yerinde duruyor mu (kullanıcı dosya yöneticisinden silmiş olabilir). */
	private static boolean alive(String id) {
		String at = prefs().getString("k_" + id, null);
		if (at == null) return false;
		if (!at.startsWith("content:")) return new File(at).isFile();
		try (android.os.ParcelFileDescriptor p = App.get().getContentResolver().openFileDescriptor(Uri.parse(at), "r")) {
			return p != null;
		} catch (Exception ex) {
			return false;
		}
	}

	/** Kopyalar; zaten varsa ya da kapalıysa bir şey yapmaz. Arka planda çağrılır. */
	static void copy(YtMusic.Track t, File from) {
		if (!enabled() || !allowed() || !from.isFile() || alive(t.id())) return;
		try {
			String[] kind = kind(from);
			String name = name(t) + kind[0];
			String at = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) ? store(t, from, name, kind[1]) : write(from, name);
			prefs().edit().putString("k_" + t.id(), at).apply();
		} catch (Exception ex) {
			Log.e(ex, "Şarkı telefonun müzik klasörüne kopyalanamadı");
			me.aap.fermata.ui.fragment.YoldaLog.add("Müzik klasörüne kopyalanamadı: " + ex.getClass().getSimpleName());
		}
	}

	@androidx.annotation.RequiresApi(Build.VERSION_CODES.Q)
	private static String store(YtMusic.Track t, File from, String name, String mime) throws IOException {
		ContentResolver r = App.get().getContentResolver();
		ContentValues v = new ContentValues();
		v.put(MediaStore.Audio.Media.DISPLAY_NAME, name);
		v.put(MediaStore.Audio.Media.MIME_TYPE, mime);
		v.put(MediaStore.Audio.Media.RELATIVE_PATH, Environment.DIRECTORY_MUSIC + "/" + FOLDER);
		v.put(MediaStore.Audio.Media.TITLE, t.title());
		if (t.artist() != null) v.put(MediaStore.Audio.Media.ARTIST, t.artist());
		v.put(MediaStore.Audio.Media.IS_MUSIC, 1);
		v.put(MediaStore.Audio.Media.IS_PENDING, 1);
		Uri u = r.insert(MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY), v);
		if (u == null) throw new IOException("Kayıt açılamadı");
		try (OutputStream out = r.openOutputStream(u)) {
			if (out == null) throw new IOException("Dosya açılamadı");
			pour(from, out);
		} catch (IOException | RuntimeException ex) {
			r.delete(u, null, null); // yarım dosya kalmasın
			throw ex;
		}
		ContentValues done = new ContentValues();
		done.put(MediaStore.Audio.Media.IS_PENDING, 0);
		r.update(u, done, null, null);
		return u.toString();
	}

	private static String write(File from, String name) throws IOException {
		File d = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC), FOLDER);
		if (!d.isDirectory() && !d.mkdirs()) throw new IOException("Klasör açılamadı");
		File f = new File(d, name);
		try (OutputStream out = new FileOutputStream(f)) {
			pour(from, out);
		}
		MediaScannerConnection.scanFile(App.get(), new String[]{f.getPath()}, null, null);
		return f.getPath();
	}

	private static void pour(File from, OutputStream out) throws IOException {
		try (InputStream in = new FileInputStream(from)) {
			byte[] b = new byte[64 * 1024];
			for (int n; (n = in.read(b)) > 0; ) out.write(b, 0, n);
		}
	}

	/** Yarıda vazgeçilen şarkının kopyasını siler (testler de kullanır). */
	@VisibleForTesting
	public static void delete(String id) {
		String at = prefs().getString("k_" + id, null);
		if (at == null) return;
		prefs().edit().remove("k_" + id).apply();
		try {
			if (at.startsWith("content:")) App.get().getContentResolver().delete(Uri.parse(at), null, null);
			else if (new File(at).delete()) MediaScannerConnection.scanFile(App.get(), new String[]{at}, null, null);
		} catch (Exception ex) { // kullanıcı kendisi silmiş olabilir
			Log.w("Telefondaki kopya silinemedi: ", ex);
		}
	}

	/** Test: kopyanın yeri. */
	@Nullable
	@VisibleForTesting
	public static String placeOf(String id) {
		return prefs().getString("k_" + id, null);
	}

	/** "Sanatçı - Şarkı": dosya adında olamayan harfler çıkar. */
	@VisibleForTesting
	static String name(YtMusic.Track t) {
		String a = (t.artist() == null) ? "" : t.artist().replaceFirst(" - (Topic|Konu)$", "").trim(), n = t.title().trim();
		String s = (a.isEmpty() || n.toLowerCase(java.util.Locale.ROOT).startsWith(a.toLowerCase(java.util.Locale.ROOT))) ? n : (a + " - " + n);
		s = s.replaceAll("[\\\\/:*?\"<>|\\p{Cntrl}]", " ").replaceAll("\\s+", " ").replaceAll("^[. ]+|[. ]+$", "");
		if (s.length() > 90) s = s.substring(0, 90).trim();
		return s.isEmpty() ? t.id() : s;
	}

	/** Dosyanın içine bakarak uzantı ve tür (YouTube m4a ya da webm verir). */
	private static String[] kind(File f) throws IOException {
		byte[] b = new byte[12];
		try (InputStream in = new FileInputStream(f)) {
			int n = in.read(b);
			return kind(b, n);
		}
	}

	@VisibleForTesting
	static String[] kind(byte[] b, int n) {
		if ((n >= 4) && ((b[0] & 0xFF) == 0x1A) && ((b[1] & 0xFF) == 0x45)) return new String[]{".webm", "audio/webm"};
		if ((n >= 3) && (b[0] == 'I') && (b[1] == 'D') && (b[2] == '3')) return new String[]{".mp3", "audio/mpeg"};
		return new String[]{".m4a", "audio/mp4"};
	}
}
