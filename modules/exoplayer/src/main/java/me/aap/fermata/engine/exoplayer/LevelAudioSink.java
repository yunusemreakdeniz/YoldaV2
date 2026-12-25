package me.aap.fermata.engine.exoplayer;

import androidx.annotation.NonNull;
import androidx.annotation.OptIn;
import androidx.media3.common.C;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.exoplayer.audio.AudioSink;
import androidx.media3.exoplayer.audio.ForwardingAudioSink;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

import me.aap.fermata.ui.view.YoldaSound;

/**
 * Sese dokunmadan yalnız düzeyini ölçer: her parçanın ne kadar yüksek olduğu ve ne zaman duyulacağı ekrandaki dalgaya
 * bildirilir. Parçanın yaklaşık her sekizinci örneğine bakılır; ses iş parçacığına yükü yok denecek kadar azdır.
 */
@OptIn(markerClass = UnstableApi.class)
final class LevelAudioSink extends ForwardingAudioSink {
	private boolean pcm16;
	private long lastUs = Long.MIN_VALUE;

	LevelAudioSink(AudioSink sink) {
		super(sink);
	}

	@Override
	public void configure(@NonNull AudioSinkConfig config) throws ConfigurationException {
		pcm16 = config.format.pcmEncoding == C.ENCODING_PCM_16BIT;
		// hep aynı kanala denk gelen, en az 8 örnek aralıklı adım; süzgeçler bu seyrek hıza göre
		int ch = Math.max(1, config.format.channelCount);
		step = ((8 + ch - 1) / ch) * ch;
		float rate = Math.max(8000, config.format.sampleRate) * (float) ch / step;
		kLow = 1f - (float) Math.exp(-2 * Math.PI * 160 / rate);
		kMid = 1f - (float) Math.exp(-2 * Math.PI * 1800 / rate);
		super.configure(config);
	}

	@Override
	public boolean handleBuffer(@NonNull ByteBuffer b, long timeUs, int count) throws InitializationException, WriteException {
		if (pcm16 && (timeUs != lastUs)) { // tamamı alınamayan parça aynı zamanla yeniden gelir: bir kez ölçülür
			lastUs = timeUs;
			measure(b, timeUs);
		}
		return super.handleBuffer(b, timeUs, count);
	}

	@Override
	public long getCurrentPositionUs(boolean sourceEnded) {
		long p = super.getCurrentPositionUs(sourceEnded);
		if (p != CURRENT_POSITION_NOT_SET) YoldaSound.position(p);
		return p;
	}

	@Override
	public void flush() {
		lastUs = Long.MIN_VALUE;
		YoldaSound.clear();
		super.flush();
	}

	private int step = 8;
	private float kLow = 0.08f, kMid = 0.6f, low, mid;

	/** Düzey ile bas / orta / tiz gücü: iki basit süzgeç, ek bellek yok. */
	private void measure(ByteBuffer b, long timeUs) {
		ByteBuffer d = b.duplicate().order(ByteOrder.nativeOrder());
		float sum = 0, sl = 0, sm = 0, sh = 0;
		int n = 0;
		for (int i = d.position(), e = d.limit() - 1; i < e; i += 2 * step) {
			float v = d.getShort(i) / 32768f;
			low += (v - low) * kLow;
			mid += (v - mid) * kMid;
			float m = mid - low, h = v - mid;
			sum += v * v;
			sl += low * low;
			sm += m * m;
			sh += h * h;
			n++;
		}
		if (n == 0) return;
		YoldaSound.feed(timeUs, root(sum / n), root(sl / n), root(sm / n), root(sh / n));
	}

	private static float root(float v) {
		return (float) Math.sqrt(v);
	}
}
