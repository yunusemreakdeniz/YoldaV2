package me.aap.fermata.ui.view;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;

public class YoldaOwnCarTest {
	private static String check(String json) throws IOException {
		byte[] j = json.getBytes(StandardCharsets.UTF_8);
		ByteBuffer b = ByteBuffer.allocate(20 + j.length).order(ByteOrder.LITTLE_ENDIAN);
		b.putInt(0x46546C67).putInt(2).putInt(20 + j.length).putInt(j.length).putInt(0x4E4F534A).put(j);
		return YoldaOwnCar.check(new ByteArrayInputStream(b.array()));
	}

	private static String model(int indices, String more) {
		return "{\"nodes\":[{\"mesh\":0}],\"meshes\":[{\"primitives\":[{\"attributes\":{\"POSITION\":0},\"indices\":1}]}],\"accessors\":[{\"count\":9},{\"count\":" + indices + "}]" + more + "}";
	}

	@Test
	public void saglamModelGecer() throws IOException {
		try (InputStream in = new FileInputStream(new File("src/androidTest/assets/araba_test.glb"))) {
			assertNull(YoldaOwnCar.check(in));
		}
		assertNull(check(model(30_000, "")));
	}

	@Test
	public void olmayanDosyaNedeniniSoyler() throws IOException {
		assertTrue(YoldaOwnCar.check(new ByteArrayInputStream("<html>giriş yap</html>".getBytes(StandardCharsets.UTF_8))).contains("GLB değil"));
		assertTrue(YoldaOwnCar.check(new ByteArrayInputStream(new byte[3])).contains("bozuk"));
		assertTrue(check(model(30_000, ",\"extensionsRequired\":[\"KHR_draco_mesh_compression\"]")).contains("Draco"));
		assertTrue(check(model(30_000, ",\"extensionsRequired\":[\"KHR_texture_basisu\"]")).contains("KTX2"));
		assertTrue(check(model(30_000, ",\"buffers\":[{\"uri\":\"scene.bin\"}]")).contains("parçaları ayrı"));
		assertTrue(check(model(3_600_000, "")).contains("1,2 milyon"));
		assertTrue(check("{\"nodes\":[]}").contains("bulunamadı"));
	}

	@Test
	public void adDosyadanGelir() {
		assertEquals("Toyota corolla 2023", YoldaOwnCar.clean("toyota_corolla-2023.glb"));
		assertEquals("İkarus", YoldaOwnCar.clean("ikarus.GLB"));
		assertEquals("Kendi arabam", YoldaOwnCar.clean(".glb"));
		assertTrue(YoldaOwnCar.clean("free_low_poly_2019_fiat_doblo_cargo_maxi_vehicle.glb").length() <= 24);
	}

	@Test
	public void isiklarinYeriResimdenGelir() throws Exception {
		YoldaOwnCar.Info i = YoldaOwnCar.parse("{\"boya\":true,\"resim\":{\"hero\":{\"far\":[[0.9,0.4,0.8],[0.5,0.45,1]],\"stop\":[]},\"arka\":{\"far\":[],\"stop\":[[0.1,0.6,1]]}}}");
		assertTrue(i.paint());
		assertArrayEquals(new float[]{.9f, .4f, .8f, .5f, .45f, 1}, i.far()[YoldaCarArt.HERO], 1e-4f);
		assertArrayEquals("Gece aynı resmin kenar ışığı", i.far()[YoldaCarArt.HERO], i.far()[YoldaCarArt.NIGHT], 0);
		assertEquals(3, i.stop()[YoldaCarArt.BACK].length);
		assertEquals(0, i.far()[YoldaCarArt.TOP].length);
	}

	@Test
	public void yuksekArabaYerindenTasmaz() {
		for (int v = 0; v <= YoldaCarArt.PROFILE; v++) {
			assertEquals("Alçak araba verilen eni kullanır", 1, YoldaCarArt.fit(v, .28f), 0);
			float tall = .9f * ((v == YoldaCarArt.TOP) ? 3 : 1), f = YoldaCarArt.fit(v, tall);
			assertTrue("Boyu Corolla'nınkini az geçer: " + v, f * tall <= 1.13f * YoldaCarArt.fit(v, 1e-3f) * ((v == YoldaCarArt.TOP) ? 1.95f : .72f));
		}
	}
}
