package me.aap.fermata.addon.web;

import android.content.Context;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Reklam engelleyicinin çekirdeği: geniş reklam / izleyici sunucu listesi (StevenBlack/hosts, MIT; uygulamayla gelir,
 * haftada bir arka planda tazelenir), hiç engellenmeyecek kritik adresler ve engellenen betiğin yerine dönen zararsız
 * sahte betikler. Sahte betik önemli: boş yanıt alan site reklam / analiz betiğini bekleyip donuyor, düğmeler
 * (ör. "gönder" sonrası analiz geri çağrısı) hiç çalışmıyordu.
 */
public final class AdBlock {
	/** Liste tam eşleşmeyle kullanılır (hosts dosyası öyle yazılmış): alt alanlara genişletmek meşru siteleri bozar. */
	private static volatile Set<String> list = Collections.emptySet();
	private static final AtomicBoolean loading = new AtomicBoolean();
	/** Bu sayfada engellenen istek sayısı (günlük için; adres yazılmaz). */
	static final AtomicInteger blocked = new AtomicInteger();

	static final String FILE = "yolda_adhosts.txt";
	static final String SOURCE = "https://raw.githubusercontent.com/StevenBlack/hosts/master/hosts";
	static final long UPDATE_MS = 7L * 24 * 3600_000L;
	/** İndirilen liste bundan kısaysa bozuk sayılır, eskisi kalır. */
	static final int MIN_ENTRIES = 30_000;
	private static final int MAX_BYTES = 8 << 20;

	/**
	 * Hiç engellenmeyen adresler (sonek): giriş, doğrulama, video / resim akışı, yazı tipleri, ortak kütüphaneler,
	 * TRT yayınları. Liste ileride bunlardan birini eklese de site bozulmaz.
	 */
	private static final String[] ALLOW = {
			"accounts.google.com", "www.google.com", "google.com.tr", "www.gstatic.com", "fonts.gstatic.com",
			"fonts.googleapis.com", "ajax.googleapis.com", "maps.googleapis.com", "recaptcha.net", "hcaptcha.com",
			"challenges.cloudflare.com", "youtube.com", "youtube-nocookie.com", "googlevideo.com", "ytimg.com",
			"ggpht.com", "googleusercontent.com", "trt.com.tr", "cdnjs.cloudflare.com", "jsdelivr.net", "unpkg.com",
			"jquery.com", "bootstrapcdn.com", "paypal.com", "iyzipay.com", "stripe.com", "apple.com", "icloud.com",
			"microsoft.com", "live.com", "akamaihd.net", "fastly.net"};

	private AdBlock() {
	}

	/** Uygulamayla gelen listeyi (ve varsa indirilmiş yenisini) arka planda bir kez yükler; gerekirse tazeler. */
	public static void load(Context ctx) {
		if (!loading.compareAndSet(false, true)) return;
		Context app = ctx.getApplicationContext();
		Thread t = new Thread(() -> {
			try {
				File f = new File(app.getFilesDir(), FILE);
				Set<String> s = null;
				if (f.isFile()) {
					try (Reader r = new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8)) {
						s = parse(new BufferedReader(r));
					} catch (Throwable ex) {
						s = null;
					}
					if ((s != null) && (s.size() < MIN_ENTRIES)) s = null;
				}
				if (s == null) {
					try (InputStream in = app.getResources().openRawResource(R.raw.yolda_adhosts)) {
						s = parse(new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8)));
					}
				}
				list = s;
				log("Reklam engelleyici: " + s.size() + " sunucu yüklendi");
				if (!f.isFile() || (System.currentTimeMillis() - f.lastModified() > UPDATE_MS)) update(f);
			} catch (Throwable ex) {
				log("Reklam engelleyici listesi yüklenemedi: " + ex);
			}
		}, "Yolda-AdBlock");
		t.setPriority(Thread.MIN_PRIORITY);
		t.setDaemon(true);
		t.start();
	}

	/** Listeyi kaynağından indirir; geçerliyse dosyaya yazar ve kullanır. Hata olursa eski liste kalır. */
	private static void update(File f) {
		HttpURLConnection c = null;
		try {
			c = (HttpURLConnection) new URL(SOURCE).openConnection();
			c.setConnectTimeout(15_000);
			c.setReadTimeout(30_000);
			c.setRequestProperty("User-Agent", "Yolda");
			if (c.getResponseCode() != 200) return;
			Set<String> s;
			try (InputStream in = new LimitedStream(c.getInputStream(), MAX_BYTES)) {
				s = parse(new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8)));
			}
			if (s.size() < MIN_ENTRIES) {
				log("Reklam engelleyici: indirilen liste kısa (" + s.size() + "), eskisi kaldı");
				return;
			}
			File tmp = new File(f.getPath() + ".tmp");
			try (Writer w = new OutputStreamWriter(new FileOutputStream(tmp), StandardCharsets.UTF_8)) {
				for (String d : s) w.write(d + "\n");
			}
			if (!tmp.renameTo(f)) {
				//noinspection ResultOfMethodCallIgnored
				tmp.delete();
				return;
			}
			list = s;
			log("Reklam engelleyici: liste tazelendi (" + s.size() + " sunucu)");
		} catch (Throwable ex) {
			log("Reklam engelleyici: liste tazelenemedi (" + ex.getClass().getSimpleName() + ")");
		} finally {
			if (c != null) c.disconnect();
		}
	}

	/**
	 * Hosts biçimi ("0.0.0.0 alan") ya da düz alan listesi okunur. Yorum, yerel adres ve geçersiz satır atlanır.
	 */
	static Set<String> parse(BufferedReader r) throws IOException {
		Set<String> s = new HashSet<>(131072);
		for (String line; (line = r.readLine()) != null; ) {
			int h = line.indexOf('#');
			if (h >= 0) line = line.substring(0, h);
			line = line.trim();
			if (line.isEmpty()) continue;
			String d = line;
			int sp = line.indexOf(' ');
			if (sp < 0) sp = line.indexOf('\t');
			if (sp > 0) {
				String ip = line.substring(0, sp);
				if (!ip.equals("0.0.0.0") && !ip.equals("127.0.0.1")) continue;
				d = line.substring(sp + 1).trim();
			}
			d = d.toLowerCase(Locale.ROOT);
			if (d.endsWith(".")) d = d.substring(0, d.length() - 1);
			if (valid(d)) s.add(d);
		}
		return s;
	}

	private static boolean valid(String d) {
		if ((d.length() < 4) || (d.indexOf('.') < 1) || d.equals("0.0.0.0") || d.startsWith("localhost")) return false;
		for (int i = 0; i < d.length(); i++) {
			char ch = d.charAt(i);
			if (!(((ch >= 'a') && (ch <= 'z')) || ((ch >= '0') && (ch <= '9')) || (ch == '.') || (ch == '-') || (ch == '_')))
				return false;
		}
		return true;
	}

	/** Birim testleri için. */
	static void setList(Set<String> s) {
		list = s;
	}

	/** Listede mi (tam ad; kritik adresler hiçbir zaman). */
	static boolean listed(String host) {
		if (host == null) return false;
		return list.contains(host) && !allowed(host);
	}

	/** Kritik adres mi (sonek eşleşmesi: "accounts.google.com" ve altı). */
	static boolean allowed(String host) {
		for (String a : ALLOW) {
			if (host.equals(a) || host.endsWith("." + a)) return true;
		}
		return false;
	}

	/** Engellenen isteğin türü: yerine ne döneceği buna göre. */
	enum Kind {SCRIPT, IMAGE, OTHER}

	static Kind kind(String path, String accept) {
		String p = (path == null) ? "" : path.toLowerCase(Locale.ROOT);
		if (p.endsWith(".js") || ((accept != null) && accept.contains("javascript"))) return Kind.SCRIPT;
		if (p.endsWith(".gif") || p.endsWith(".png") || p.endsWith(".jpg") || p.endsWith(".webp")
				|| ((accept != null) && accept.startsWith("image/"))) return Kind.IMAGE;
		return Kind.OTHER;
	}

	/**
	 * Engellenen betiğin yerine dönen zararsız betik. Google etiket yöneticisi / analiz / yayıncı etiketi (GPT)
	 * çağrılarını boşa çıkarır ama sitenin beklediği geri çağrıları (eventCallback, hitCallback, cmd.push) çalıştırır.
	 */
	static String stub(String host, String path) {
		String h = (host == null) ? "" : host;
		String p = (path == null) ? "" : path;
		if (h.endsWith("googletagmanager.com") || p.endsWith("/gtag/js") || p.endsWith("gtm.js")) return GTAG;
		if (h.endsWith("google-analytics.com")) return GTAG + GA;
		if (p.contains("gpt") || p.contains("pubads_impl") || h.endsWith("googletagservices.com")) return GPT;
		return "";
	}

	/** dataLayer / gtag: olay geri çağrısı hemen çalışır (form gönderimi, sayfa geçişi beklemesin). */
	static final String GTAG = "(function(){var w=window;w.dataLayer=w.dataLayer||[];"
			+ "function cb(o){try{if(o&&typeof o.eventCallback==='function')setTimeout(o.eventCallback,0)}catch(e){}}"
			+ "var push=w.dataLayer.push;w.dataLayer.push=function(){for(var i=0;i<arguments.length;i++)cb(arguments[i]);"
			+ "return push.apply(this,arguments)};"
			+ "w.gtag=w.gtag||function(){var a=arguments[arguments.length-1];"
			+ "try{if(a&&typeof a.event_callback==='function')setTimeout(a.event_callback,0)}catch(e){}};})();";

	/** analytics.js (ga): hitCallback hemen çalışır. */
	static final String GA = "(function(){var w=window;function ga(){var a=arguments[arguments.length-1];"
			+ "try{if(a&&typeof a.hitCallback==='function')setTimeout(a.hitCallback,0)}catch(e){}}"
			+ "ga.create=function(){return {get:function(){},set:function(){},send:function(){}}};"
			+ "ga.getByName=function(){return null};ga.getAll=function(){return []};ga.loaded=true;"
			+ "if(w.ga&&w.ga.q){var q=w.ga.q;w.ga=ga;q.forEach(function(x){ga.apply(null,x)})}else w.ga=ga;})();";

	/** Yayıncı etiketi (googletag): reklam alanı tanımları boşa çıkar, cmd kuyruğu çalışır. */
	static final String GPT = "(function(){var w=window;var g=w.googletag=w.googletag||{};"
			+ "function self(){return this}var slot={addService:self,defineSizeMapping:self,setTargeting:self,"
			+ "setCollapseEmptyDiv:self,setForceSafeFrame:self,getSlotElementId:function(){return ''},"
			+ "getTargeting:function(){return []},clearTargeting:self};"
			+ "var pa={addEventListener:self,removeEventListener:self,enableSingleRequest:self,collapseEmptyDivs:self,"
			+ "disableInitialLoad:self,enableLazyLoad:self,refresh:function(){},setTargeting:self,clear:function(){},"
			+ "setPrivacySettings:self,setRequestNonPersonalizedAds:self,getSlots:function(){return []},"
			+ "setCentering:self,getTargeting:function(){return []},clearTargeting:self,updateCorrelator:self};"
			+ "g.apiReady=true;g.pubadsReady=true;g.pubads=function(){return pa};"
			+ "g.defineSlot=function(){return slot};g.defineOutOfPageSlot=function(){return slot};"
			+ "g.destroySlots=function(){return true};g.display=function(){};g.enableServices=function(){};"
			+ "g.companionAds=function(){return pa};g.content=function(){return pa};g.sizeMapping=function(){"
			+ "var m={addSize:function(){return m},build:function(){return []}};return m};"
			+ "var q=g.cmd||[];g.cmd={push:function(f){try{f()}catch(e){}return 1}};"
			+ "if(Array.isArray(q))q.forEach(function(f){try{f()}catch(e){}});})();";

	private static void log(String m) {
		try {
			me.aap.fermata.ui.fragment.YoldaLog.add(m);
		} catch (Throwable ignore) {
		}
	}

	/** İndirilen yanıtın boyutunu sınırlar (bozuk / kötü yanıt belleği doldurmasın). */
	private static final class LimitedStream extends java.io.FilterInputStream {
		private long left;

		LimitedStream(InputStream in, long max) {
			super(in);
			left = max;
		}

		@Override
		public int read() throws IOException {
			if (left <= 0) throw new IOException("çok büyük");
			int b = super.read();
			if (b >= 0) left--;
			return b;
		}

		@Override
		public int read(byte[] b, int off, int len) throws IOException {
			if (left <= 0) throw new IOException("çok büyük");
			int n = super.read(b, off, (int) Math.min(len, left));
			if (n > 0) left -= n;
			return n;
		}
	}
}
