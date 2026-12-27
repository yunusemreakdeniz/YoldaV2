package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertTrue;

import android.content.Context;

import androidx.annotation.Nullable;
import android.util.Log;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Assume;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.vosk.Model;
import org.vosk.Recognizer;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;

/**
 * "Merhaba Yolda": APK'daki Türkçe ses modeli açılır, uyandırma sözcükleri modelin sözlüğünde vardır ve
 * sentetik "merhaba yolda" sesi (CI'da espeak-ng ile üretilir) uyandırma olarak tanınır.
 */
@RunWith(AndroidJUnit4.class)
public class YoldaWakeTest {
	private static final String TAG = "YoldaTest";
	private static Model model;

	@org.junit.Rule
	public final org.junit.rules.Timeout timeout = org.junit.rules.Timeout.seconds(240);

	private static Context ctx() {
		return InstrumentationRegistry.getInstrumentation().getTargetContext();
	}

	private static synchronized Model model() throws Exception {
		Assume.assumeTrue("APK'da ses modeli yok", YoldaWake.hasBundledModel(ctx()));
		if (model == null) {
			File dir = YoldaWake.prepareModelSync(ctx());
			assertTrue("Model açılmalı: " + java.util.Arrays.toString(dir.list()), YoldaWake.isModelReady(ctx()));
			model = new Model(dir.getAbsolutePath());
		}
		return model;
	}

	@Test
	public void varsayilanAcik() {
		ctx().getSharedPreferences(me.aap.fermata.ui.view.YoldaStyle.PREFS, Context.MODE_PRIVATE).edit()
				.remove("wake_enabled").commit();
		assertTrue("Merhaba Yolda varsayılan açık olmalı", YoldaWake.isEnabled(ctx()));
	}

	@Test
	public void uyandirmaSozcukleriSozlukte() throws Exception {
		Model m = model();
		int found = 0;
		for (String w : new String[]{"yolda", "yola", "hey", "ey"}) {
			int id;
			try {
				id = (int) Model.class.getMethod("findWord", String.class).invoke(m, w);
			} catch (NoSuchMethodException ex) {
				Assume.assumeNoException(ex);
				return;
			}
			Log.i(TAG, "Vosk sözlüğü: " + w + " → " + id);
			if ((id >= 0) && (w.startsWith("yol"))) found++;
		}
		assertTrue("“yolda” ya da “yola” modelin sözlüğünde olmalı", found > 0);
	}

	/**
	 * Doğal Türkçe sesli kayıtlar (androidTest/assets/wake, Microsoft sinir ağı sesleri, erkek ve kadın):
	 * uyandir_* asistanı açmalı, uyandirma_* açmamalı (eski "hey yolda", "yoldayım geliyorum", "merhaba yoldayız",
	 * "merhaba yoldaş", "herkese merhaba yolda trafik var"...).
	 */
	private static String[] wavs(String prefix) throws Exception {
		java.util.List<String> l = new java.util.ArrayList<>();
		String[] all = InstrumentationRegistry.getInstrumentation().getContext().getAssets().list("wake");
		if (all != null) for (String f : all) if (f.startsWith(prefix)) l.add("wake/" + f);
		return l.toArray(new String[0]);
	}

	@Test
	public void sentetikMerhabaYoldaTaninir() throws Exception {
		Model m = model();
		int tried = 0, woke = 0;
		for (String f : wavs("uyandir_")) {
			Boolean w = wakes(m, f);
			if (w == null) continue;
			tried++;
			if (w) woke++;
		}
		assertTrue("Ses kayıtları (assets/wake) bulunamadı", tried > 0);
		assertTrue("“Merhaba Yolda” kayıtlarının hepsi tanınmalı: " + woke + "/" + tried, woke == tried);
	}

	/** Yanlış uyanma: gündelik cümlelerin hiçbiri asistanı açmamalı (önceden "yolda" geçen her söz açıyordu). */
	@Test
	public void gundelikKonusmaUyandirmaz() throws Exception {
		Model m = model();
		int tried = 0;
		java.util.List<String> bad = new java.util.ArrayList<>();
		for (String f : wavs("uyandirma_")) {
			Boolean w = wakes(m, f);
			if (w == null) continue;
			tried++;
			if (w) bad.add(f);
		}
		assertTrue("Ses kayıtları (assets/wake) bulunamadı", tried > 0);
		assertTrue("Bunlar asistanı açmamalıydı: " + bad, bad.isEmpty());
	}

	/** Kaydı uygulamadaki gibi parça parça tanıyıcıya verir; dosya yoksa null. */
	@Nullable
	private static Boolean wakes(Model m, String f) throws Exception {
		Context tctx = InstrumentationRegistry.getInstrumentation().getContext();
		byte[] wav;
		try (InputStream in = tctx.getAssets().open(f)) {
			wav = read(in);
		} catch (Exception ex) {
			return null;
		}
		try (Recognizer r = YoldaWake.newRecognizer(m)) { // uygulamadaki gibi (serbest tanıma, sözcük güveni)
			StringBuilder all = new StringBuilder();
			boolean w = false;
			int off = 44; // WAV başlığı
			while (off < wav.length) {
				int n = Math.min(3200, wav.length - off);
				byte[] chunk = new byte[n];
				System.arraycopy(wav, off, chunk, 0, n);
				String res = r.acceptWaveForm(chunk, n) ? r.getResult() : r.getPartialResult();
				all.append(res);
				w |= YoldaWake.isWake(res); // uygulama her sonucu ayrı denetler
				off += n;
			}
			String fin = r.getFinalResult();
			all.append(fin);
			w |= YoldaWake.isWake(fin);
			Log.i(TAG, "Vosk " + f + ": " + all.toString().replaceAll("\\s+", " ") + " → uyandırma=" + w);
			return w;
		}
	}

	private static byte[] read(InputStream in) throws Exception {
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		byte[] b = new byte[16384];
		for (int n; (n = in.read(b)) > 0; ) out.write(b, 0, n);
		return out.toByteArray();
	}

	/**
	 * Dakikalarca süren konuşma ve müzikte tanıyıcı yerel belleği büyütmemeli: telefonda ana ekran açıkken 4 dakikada
	 * 200 → 357 MB'a çıktı ve ekran kapanınca sistem uygulamayı kapattı (27 Ara günlüğü).
	 */
	@Test
	public void tanimaBellegiBuyumez() throws Exception {
		Model m = model();
		java.util.List<byte[]> talk = new java.util.ArrayList<>();
		Context tctx = InstrumentationRegistry.getInstrumentation().getContext();
		for (String f : wavs("uyandirma_")) try (InputStream in = tctx.getAssets().open(f)) {
			talk.add(read(in));
		}
		assertTrue("Ses kayıtları (assets/wake) bulunamadı", !talk.isEmpty());
		java.util.Random rnd = new java.util.Random(7);
		long start = nativeMb(), high = start;
		int secs = 0, fed = 0;
		StringBuilder log = new StringBuilder();
		long until = android.os.SystemClock.elapsedRealtime() + 150_000;
		Recognizer r = YoldaWake.newRecognizer(m);
		try {
			YoldaWake.fresh();
			while ((secs < 600) && (android.os.SystemClock.elapsedRealtime() < until)) {
				byte[] wav = talk.get(rnd.nextInt(talk.size()));
				float gain = 0.5f + rnd.nextFloat() * 0.5f;
				int hiss = 200 + rnd.nextInt(1500);
				for (int off = 44; off + 3200 <= wav.length; off += 3200) {
					byte[] chunk = new byte[3200];
					for (int i = 0; i < 3200; i += 2) { // araçtaki gibi: gürültülü ses
						int v = (short) ((wav[off + i] & 0xFF) | (wav[off + i + 1] << 8));
						v = Math.max(-32768, Math.min(32767, Math.round(v * gain) + rnd.nextInt(2 * hiss) - hiss));
						chunk[i] = (byte) v;
						chunk[i + 1] = (byte) (v >> 8);
					}
					if (r.acceptWaveForm(chunk, 3200)) {
						r.getResult();
						if (YoldaWake.stale()) { // uygulamadaki gibi: büyüyen tanıyıcı yenilenir
							r.close();
							r = YoldaWake.newRecognizer(m);
							YoldaWake.fresh();
							log.append(" yenilendi");
						}
					} else r.getPartialResult();
					fed++;
				}
				if (fed / 10 >= secs + 20) {
					secs = fed / 10;
					long now = nativeMb();
					high = Math.max(high, now);
					log.append(' ').append(secs).append("sn=").append(now);
				}
			}
		} finally {
			r.close();
		}
		Log.i(TAG, "PERF tanıma belleği: başta " + start + " MB," + log + " · kapanınca " + nativeMb() + " MB");
		assertTrue("Tanıma yerel belleği büyütmemeli: " + start + " → " + high + " MB," + log, high - start < 90);
	}

	private static long nativeMb() {
		return android.os.Debug.getNativeHeapAllocatedSize() >> 20;
	}
}
