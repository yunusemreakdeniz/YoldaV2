package me.aap.fermata.addon.web;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Reklam filtresi: reklam sunucuları kesilir, video akışı ve sayfalar kesilmez. */
public class AdFilterTest {

	@Test
	public void reklamSunuculariEngellenir() {
		assertTrue(FermataWebClient.isAd("googleads.g.doubleclick.net", "/pagead/id", null));
		assertTrue(FermataWebClient.isAd("pagead2.googlesyndication.com", "/x.js", null));
		assertTrue(FermataWebClient.isAd("www.googleadservices.com", "/", null));
		assertTrue(FermataWebClient.isAd("imasdk.googleapis.com", "/js/sdkloader/ima3.js", null));
		assertTrue(FermataWebClient.isAd("AD.DOUBLECLICK.NET", "/", null));
	}

	@Test
	public void youtubeReklamUclariEngellenir() {
		assertTrue(FermataWebClient.isAd("www.youtube.com", "/pagead/viewthroughconversion/1", null));
		assertTrue(FermataWebClient.isAd("m.youtube.com", "/api/stats/ads", "ver=2"));
		assertTrue(FermataWebClient.isAd("www.youtube.com", "/get_midroll_info", "ei=1"));
	}

	@Test
	public void reklamDosyalariHerSitedeEngellenir() {
		assertTrue(FermataWebClient.isAd("www.haber-sitesi.com.tr", "/static/js/prebid8.12.0.js", null));
		assertTrue(FermataWebClient.isAd("cdn.example.com", "/pagead/js/adsbygoogle.js", "client=ca-pub-1"));
		assertTrue(FermataWebClient.isAd("cdn.example.com", "/gampad/pubads_impl_2026.js", null));
		assertTrue(FermataWebClient.isAd("adservice.google.com.tr", "/adsid/integrator.js", null));
		assertTrue(FermataWebClient.isAd("s0.2mdn.net", "/videoplayback/x.mp4", null));
		// "ads" geçen sıradan dosyalar ve sayfalar kesilmez
		assertFalse(FermataWebClient.isAd("www.example.com", "/uploads/headset.js", null));
		assertFalse(FermataWebClient.isAd("www.example.com", "/roads/map.js", null));
		assertFalse(FermataWebClient.isAd("www.example.com", "/downloads/", null));
	}

	@Test
	public void gorselTemizlikGecerliCss() {
		// tırnak karışmasın (betik içine gömülüyor) ve her kural gizlemeyle bitsin
		assertFalse(FermataWebClient.COSMETIC_CSS.contains("\""));
		assertTrue(FermataWebClient.COSMETIC_CSS.endsWith("{display:none!important;height:0!important;min-height:0!important}"));
		assertTrue(FermataWebClient.COSMETIC_JS.contains("__yoldaCss"));
	}

	@Test
	public void icerikEngellenmez() {
		assertFalse(FermataWebClient.isAd("m.youtube.com", "/watch", "v=abc"));
		assertFalse(FermataWebClient.isAd("music.youtube.com", "/", null));
		assertFalse(FermataWebClient.isAd("rr3---sn-abc.googlevideo.com", "/videoplayback", "itag=140"));
		assertFalse(FermataWebClient.isAd("i.ytimg.com", "/vi/x/hqdefault.jpg", null));
		assertFalse(FermataWebClient.isAd("www.youtube.com", "/youtubei/v1/player", null));
		assertFalse(FermataWebClient.isAd("tv-trt1.medya.trt.com.tr", "/master.m3u8", null));
		assertFalse(FermataWebClient.isAd(null, "/", null));
	}

	/** Uygulamayla gelen geniş liste: okunur, büyüktür, kritik adresleri içermez. */
	private static java.util.Set<String> bundled() throws Exception {
		java.io.File f = new java.io.File("src/main/res/raw/yolda_adhosts.txt");
		try (java.io.BufferedReader r = new java.io.BufferedReader(new java.io.InputStreamReader(
				new java.io.FileInputStream(f), java.nio.charset.StandardCharsets.UTF_8))) {
			return AdBlock.parse(r);
		}
	}

	@Test
	public void genisListeYuklenir() throws Exception {
		java.util.Set<String> s = bundled();
		assertTrue("liste çok kısa: " + s.size(), s.size() >= AdBlock.MIN_ENTRIES);
		assertTrue(s.contains("www.googletagmanager.com"));
		assertTrue(s.contains("securepubads.g.doubleclick.net"));
	}

	@Test
	public void genisListeKritikAdresleriKesmez() throws Exception {
		AdBlock.setList(bundled());
		try {
			assertTrue(FermataWebClient.isAd("www.google-analytics.com", "/collect", null));
			for (String h : new String[]{"accounts.google.com", "www.google.com", "www.gstatic.com", "fonts.googleapis.com",
					"i.ytimg.com", "www.youtube.com", "music.youtube.com", "rr1---sn-x.googlevideo.com", "www.recaptcha.net",
					"tv-trt1.medya.trt.com.tr", "cdnjs.cloudflare.com", "cdn.jsdelivr.net", "www.paypal.com",
					"www.hurriyet.com.tr", "www.sozcu.com.tr", "www.eczaneler.gen.tr"}) {
				assertFalse(h + " kesilmemeli", FermataWebClient.isAd(h, "/", null));
			}
		} finally {
			AdBlock.setList(java.util.Collections.emptySet());
		}
	}

	@Test
	public void listedeOlsaKritikAdresKesilmez() {
		AdBlock.setList(java.util.Set.of("accounts.google.com", "tracker.example.com", "csi.gstatic.com"));
		try {
			assertFalse(FermataWebClient.isAd("accounts.google.com", "/", null));
			assertTrue(FermataWebClient.isAd("tracker.example.com", "/p.gif", null));
			assertTrue(FermataWebClient.isAd("csi.gstatic.com", "/csi", null)); // gstatic'in yalnız www / fonts'u kritik
			assertFalse(FermataWebClient.isAd("sub.tracker.example.com", "/", null)); // tam eşleşme
		} finally {
			AdBlock.setList(java.util.Collections.emptySet());
		}
	}

	@Test
	public void hostsBicimiOkunur() throws Exception {
		String txt = "# yorum\n0.0.0.0 ads.example.com\n127.0.0.1 t.example.net # iz\n0.0.0.0 0.0.0.0\n"
				+ "0.0.0.0 localhost\n192.168.1.1 router.example.com\nplain.example.org\nKÖTÜ alan\n\n";
		java.util.Set<String> s = AdBlock.parse(new java.io.BufferedReader(new java.io.StringReader(txt)));
		assertTrue(s.contains("ads.example.com"));
		assertTrue(s.contains("t.example.net"));
		assertTrue(s.contains("plain.example.org"));
		assertFalse(s.contains("router.example.com"));
		assertFalse(s.contains("localhost"));
		assertFalse(s.contains("0.0.0.0"));
		org.junit.Assert.assertEquals(3, s.size());
	}

	@Test
	public void engellenenBetikYerineSahteBetik() {
		org.junit.Assert.assertEquals(AdBlock.Kind.SCRIPT, AdBlock.kind("/tag/js/gpt.js", null));
		org.junit.Assert.assertEquals(AdBlock.Kind.SCRIPT, AdBlock.kind("/gtag/js", "application/javascript, */*"));
		org.junit.Assert.assertEquals(AdBlock.Kind.IMAGE, AdBlock.kind("/pixel.GIF", null));
		org.junit.Assert.assertEquals(AdBlock.Kind.OTHER, AdBlock.kind("/collect", "*/*"));
		assertTrue(AdBlock.stub("www.googletagmanager.com", "/gtm.js").contains("eventCallback"));
		assertTrue(AdBlock.stub("www.google-analytics.com", "/analytics.js").contains("hitCallback"));
		assertTrue(AdBlock.stub("securepubads.g.doubleclick.net", "/tag/js/gpt.js").contains("googletag"));
		org.junit.Assert.assertEquals("", AdBlock.stub("ads.example.com", "/x.js"));
	}

	@Test
	public void sahteBetiklerDengeli() {
		for (String js : new String[]{AdBlock.GTAG, AdBlock.GA, AdBlock.GPT}) {
			int par = 0, br = 0;
			for (char ch : js.toCharArray()) {
				if (ch == '(') par++;
				if (ch == ')') par--;
				if (ch == '{') br++;
				if (ch == '}') br--;
			}
			org.junit.Assert.assertEquals("parantez", 0, par);
			org.junit.Assert.assertEquals("süslü parantez", 0, br);
		}
	}

	@Test
	public void benzerAdliSunucuKarismaz() {
		// "notdoubleclick.net" doubleclick.net'in alt alanı değil
		assertFalse(FermataWebClient.isAd("notdoubleclick.net", "/", null));
	}
}
