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

	/** Uyandırması gereken sentetik kayıtlar (CI'da espeak-ng). */
	private static final String[] WAKE_WAVS = {"merhaba_yolda.wav", "merhaba_yolda_2.wav", "merhaba_yolda_3.wav"};
	/** Uyandırmaması gerekenler: eski ifade, gündelik "yolda"/"yola"/"merhaba" cümleleri (sohbet, radyo). */
	private static final String[] NO_WAKE_WAVS = {"hey_yolda.wav", "yolda.wav", "yanlis_1.wav", "yanlis_2.wav",
			"yanlis_3.wav", "yanlis_4.wav", "yanlis_5.wav", "yanlis_6.wav", "yanlis_7.wav", "yanlis_8.wav"};

	@Test
	public void sentetikMerhabaYoldaTaninir() throws Exception {
		Model m = model();
		int tried = 0, woke = 0;
		for (String f : WAKE_WAVS) {
			Boolean w = wakes(m, f);
			if (w == null) continue;
			tried++;
			if (w) woke++;
		}
		Assume.assumeTrue("Sentetik ses dosyası yok", tried > 0);
		assertTrue("Sentetik “merhaba yolda” kayıtlarının çoğu tanınmalı: " + woke + "/" + tried, woke * 2 > tried);
	}

	/** Yanlış uyanma: gündelik cümlelerin hiçbiri asistanı açmamalı (önceden "yolda" geçen her söz açıyordu). */
	@Test
	public void gundelikKonusmaUyandirmaz() throws Exception {
		Model m = model();
		int tried = 0;
		java.util.List<String> bad = new java.util.ArrayList<>();
		for (String f : NO_WAKE_WAVS) {
			Boolean w = wakes(m, f);
			if (w == null) continue;
			tried++;
			if (w) bad.add(f);
		}
		Assume.assumeTrue("Sentetik ses dosyası yok", tried > 0);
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
		try (Recognizer r = new Recognizer(m, 16000.0f, YoldaWake.GRAMMAR)) {
			r.setWords(true); // uygulamadaki gibi (sözcük güveni)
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
}
