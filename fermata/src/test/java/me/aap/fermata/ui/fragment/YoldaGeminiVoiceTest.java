package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Gemini doğal sesi: istek gövdesi ve yanıttan ses verisi. */
public class YoldaGeminiVoiceTest {
	@Test
	public void govde() throws Exception {
		String b = YoldaGeminiVoice.body("Merhaba");
		assertTrue(b, b.contains("\"responseModalities\":[\"AUDIO\"]"));
		assertTrue(b, b.contains("\"voiceName\":\"Kore\""));
		assertTrue(b, b.contains("\"text\":\"Merhaba\""));
	}

	@Test
	public void hataMesajiVeTalimat() {
		String err = "{\"error\":{\"code\":400,\"message\":\"Model tried to generate text,\\n but it should only be used for TTS.\",\"status\":\"INVALID_ARGUMENT\"}}";
		assertEquals("Model tried to generate text, but it should only be used for TTS.", YoldaGeminiVoice.errorMessage(err));
		assertEquals("", YoldaGeminiVoice.errorMessage(""));
		assertEquals("", YoldaGeminiVoice.errorMessage("<html>"));
		assertEquals("", YoldaGeminiVoice.errorMessage(null));
		String uzun = "{\"error\":{\"message\":\"" + "a".repeat(300) + "\"}}";
		assertEquals(161, YoldaGeminiVoice.errorMessage(uzun).length());
		String p = YoldaGeminiVoice.sayPrompt("Yarın hava güneşli.");
		assertTrue(p, p.endsWith("\nYarın hava güneşli."));
		assertTrue(p, p.contains("seslendir"));
	}

	/** Parçaların başındaki / sonundaki uzun sessizlik kırpılır (cümle aralarında duraksama olmasın), söz kesilmez. */
	@Test
	public void sessizlikKirpilir() {
		int r = YoldaGeminiVoice.RATE;
		byte[] pcm = new byte[r * 2 * 2]; // 2 sn: 0,5 sn boş + 1 sn ses + 0,5 sn boş
		for (int i = r / 2; i < r * 3 / 2; i++) {
			short v = (short) ((i % 2 == 0) ? -4000 : 4000);
			pcm[2 * i] = (byte) v;
			pcm[2 * i + 1] = (byte) (v >> 8);
		}
		byte[] t = YoldaGeminiVoice.trim(pcm);
		int ms = t.length / 2 * 1000 / r;
		assertEquals(1000 + YoldaGeminiVoice.HEAD_MS + YoldaGeminiVoice.TAIL_MS, ms, 2);
		assertEquals(0, t.length % 2);
		byte[] bos = new byte[800];
		assertEquals(800, YoldaGeminiVoice.trim(bos).length);
	}

	/** Okunuş düzeltmesi yazının uzunluğunu değiştirmez (okunan kelime doğru yerde parlasın). */
	@Test
	public void okunusAkici() {
		String s = "Hava 12 derece · rüzgâr hafif.\n**Yarın** yağmur";
		String f = YoldaSpeak.fluent(s);
		assertEquals(s.length(), f.length());
		assertEquals("Hava 12 derece , rüzgâr hafif.   Yarın   yağmur", f);
		for (int i = 0; i < YoldaSpeak.PACE_NAMES.length; i++)
			assertTrue(YoldaSpeak.PACE_TTS[i] >= 1f && YoldaSpeak.PACE_GEMINI[i] >= 1f);
	}

	@Test
	public void sesVerisi() throws Exception {
		String js = "{\"candidates\":[{\"content\":{\"parts\":[{\"inlineData\":{\"mimeType\":\"audio/L16;rate=24000\",\"data\":\"AAEC\"}}]}}]}";
		assertEquals("AAEC", YoldaGeminiVoice.audioBase64(js));
		assertNull(YoldaGeminiVoice.audioBase64("{\"candidates\":[]}"));
		assertNull(YoldaGeminiVoice.audioBase64("{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"x\"}]}}]}"));
	}

	/** Gemini sesi gelmeyince 3 dakika telefonun sesi okur, sonra Gemini yeniden denenir. */
	@Test
	public void gelmeyinceUcDakikaTelefonSesi() {
		long t = 5_000_000;
		YoldaGeminiVoice.hold(t);
		assertTrue(YoldaGeminiVoice.held(t));
		assertTrue(YoldaGeminiVoice.held(t + 179_000));
		assertTrue(!YoldaGeminiVoice.held(t + 180_000));
	}
}
