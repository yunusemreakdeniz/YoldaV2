package me.aap.fermata.engine.exoplayer;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.OptIn;
import androidx.media3.common.C;
import androidx.media3.common.Format;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.exoplayer.audio.AudioSink;
import androidx.media3.exoplayer.audio.ForwardingAudioSink;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

import me.aap.fermata.ui.view.YoldaSound;

/**
 * Sese dokunmadan yalnız düzeyini ölçer: her parçanın ne kadar yüksek olduğu ve ne zaman duyulacağı ekrandaki dalgaya
 * bildirilir. Parçanın her sekizinci örneğine bakılır; ses iş parçacığına yükü yok denecek kadar azdır.
 */
@OptIn(markerClass = UnstableApi.class)
final class LevelAudioSink extends ForwardingAudioSink {
	private boolean pcm16;
	private long lastUs = Long.MIN_VALUE;

	LevelAudioSink(AudioSink sink) {
		super(sink);
	}

	@Override
	public void configure(@NonNull Format f, int bufferSize, @Nullable int[] outputChannels) throws ConfigurationException {
		pcm16 = f.pcmEncoding == C.ENCODING_PCM_16BIT;
		super.configure(f, bufferSize, outputChannels);
	}

	@Override
	public boolean handleBuffer(@NonNull ByteBuffer b, long timeUs, int count) throws InitializationException, WriteException {
		if (pcm16 && (timeUs != lastUs)) { // tamamı alınamayan parça aynı zamanla yeniden gelir: bir kez ölçülür
			lastUs = timeUs;
			YoldaSound.feed(timeUs, rms(b));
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

	private static float rms(ByteBuffer b) {
		ByteBuffer d = b.duplicate().order(ByteOrder.nativeOrder());
		double sum = 0;
		int n = 0;
		for (int i = d.position(), e = d.limit() - 1; i < e; i += 16) {
			double v = d.getShort(i) / 32768.0;
			sum += v * v;
			n++;
		}
		return (n == 0) ? 0f : (float) Math.sqrt(sum / n);
	}
}
