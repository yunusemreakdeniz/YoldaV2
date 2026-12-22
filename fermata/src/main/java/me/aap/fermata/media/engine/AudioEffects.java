package me.aap.fermata.media.engine;

import static android.os.Build.VERSION.SDK_INT;
import static android.os.Build.VERSION_CODES.VANILLA_ICE_CREAM;

import android.media.audiofx.AudioEffect;
import android.media.audiofx.BassBoost;
import android.media.audiofx.Equalizer;
import android.media.audiofx.LoudnessEnhancer;
import android.media.audiofx.Virtualizer;
import android.os.Build;

import androidx.annotation.Nullable;

import me.aap.utils.log.Log;

/**
 * @author Andrey Pavlenko
 */
public class AudioEffects {
	private static final byte EQUALIZER = 1;
	private static final byte VIRTUALIZER = 2;
	private static final byte BASS_BOOST = 4;
	private static final byte LOUDNESS_ENHANCER = 8;
	private static volatile int supported = -1;
	private final Equalizer equalizer;
	private final Virtualizer virtualizer;
	private final BassBoost bassBoost;
	private final LoudnessEnhancer loudnessEnhancer;
	private final int session;
	private boolean released;
	/**
	 * Oturum başına canlı efektler. VLC motorları aynı ses oturumunu paylaşıyor: hızlı kanal geçişinde yeni motorun
	 * efektleri kontrolü alırken eskisi bırakılıyordu; Android'in bırakılmakta olan efekte gönderdiği "kontrol değişti"
	 * geri çağrısı süreci yerel olarak düşürüyordu (JNI: invalid global reference, libaudioeffect_jni effectCallback;
	 * emülatör testi 22 Ara). Yeni efektler kurulmadan önce aynı oturumun eskileri bırakılır.
	 */
	private static final java.util.Map<Integer, AudioEffects> live = new java.util.HashMap<>();

	/**
	 * Desteklenen efektler. Ses sunucusu o an çökmüş / yeniden başlıyorsa queryEffects() null döner: eskiden sınıf
	 * yüklenirken çöküyordu (kanal açılınca uygulama kapanıyordu). Şimdi o seferlik efektsiz, sonra yeniden sorulur.
	 */
	private static int supported() {
		int v = supported;
		if (v >= 0) return v;
		AudioEffect.Descriptor[] all;
		try {
			all = AudioEffect.queryEffects();
		} catch (Throwable ex) {
			all = null;
		}
		if (all == null) {
			me.aap.fermata.ui.fragment.YoldaLog.add("Ses efektleri sorulamadı (ses sunucusu hazır değil): bu çalışta efektsiz");
			return 0;
		}
		int s = 0;
		for (AudioEffect.Descriptor d : all) {
			if (d == null) continue;
			if (AudioEffect.EFFECT_TYPE_EQUALIZER.equals(d.type)) s |= EQUALIZER;
			else if (AudioEffect.EFFECT_TYPE_VIRTUALIZER.equals(d.type)) s |= VIRTUALIZER;
			else if (AudioEffect.EFFECT_TYPE_BASS_BOOST.equals(d.type)) s |= BASS_BOOST;
			else if (AudioEffect.EFFECT_TYPE_LOUDNESS_ENHANCER.equals(d.type)) s |= LOUDNESS_ENHANCER;
		}
		supported = s;
		return s;
	}

	private AudioEffects(int priority, int audioSessionId) {
		session = audioSessionId;
		// biri kurulamazsa öncekiler bırakılır: bırakılmadan çöpe giden efekt yerelde geri çağrı almaya devam ediyordu
		Equalizer eq = null;
		Virtualizer vi = null;
		BassBoost bb = null;
		try {
			eq = supported(EQUALIZER) ? new Equalizer(priority, audioSessionId) : null;
			vi = SDK_INT < VANILLA_ICE_CREAM && supported(VIRTUALIZER) ? new Virtualizer(priority, audioSessionId) : null;
			bb = supported(BASS_BOOST) ? new BassBoost(priority, audioSessionId) : null;
			loudnessEnhancer = supported(LOUDNESS_ENHANCER) ? new LoudnessEnhancer(audioSessionId) : null;
		} catch (RuntimeException ex) {
			quietRelease(eq);
			quietRelease(vi);
			quietRelease(bb);
			throw ex;
		}
		equalizer = eq;
		virtualizer = vi;
		bassBoost = bb;
	}

	private static void quietRelease(@Nullable AudioEffect e) {
		if (e == null) return;
		try {
			e.release();
		} catch (Throwable ignore) {
		}
	}

	private static boolean supported(byte type) {
		return (supported() & type) != 0;
	}

	@Nullable
	public static AudioEffects create(int priority, int audioSessionId) {
		if (supported() == 0) return null;
		synchronized (live) {
			AudioEffects old = live.remove(audioSessionId);
			if (old != null) old.release();
		}

		try {
			return register(new AudioEffects(priority, audioSessionId));
		} catch (Exception ex) {
			// Sometimes it fails with RuntimeException: AudioEffect: set/get parameter error
			Log.w("Failed to create AudioEffects - retrying...");

			try {
				Thread.sleep(300);
				return register(new AudioEffects(priority, audioSessionId));
			} catch (Exception ex1) {
				Log.e(ex1, "Failed to create AudioEffects");
				return null;
			}
		}
	}

	@Nullable
	public Equalizer getEqualizer() {
		return equalizer;
	}

	@Nullable
	public Virtualizer getVirtualizer() {
		return virtualizer;
	}

	@Nullable
	public BassBoost getBassBoost() {
		return bassBoost;
	}

	@Nullable
	public LoudnessEnhancer getLoudnessEnhancer() {
		return loudnessEnhancer;
	}

	private static AudioEffects register(AudioEffects e) {
		synchronized (live) {
			live.put(e.session, e);
		}
		return e;
	}

	/** Birden çok kez çağrılabilir; biri hata verse de diğerleri bırakılır. */
	public void release() {
		synchronized (live) {
			if (released) return;
			released = true;
			if (live.get(session) == this) live.remove(session);
		}
		quietRelease(equalizer);
		quietRelease(virtualizer);
		quietRelease(bassBoost);
		quietRelease(loudnessEnhancer);
	}
}
