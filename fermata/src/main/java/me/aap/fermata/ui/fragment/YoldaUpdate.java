package me.aap.fermata.ui.fragment;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Uygulama içi güncelleme (Mola'daki GitHub güncelleyicisinden uyarlandı): Yolda sürümleri GitHub'da
 * yunusemreakdeniz/YoldaV2 deposunda ön sürüm olarak "v2-N" etiketiyle yayınlanır; uygulamanın sürüm adı
 * "2.0.2-yolda.N". Daha büyük N'li ve APK'sı olan en yeni sürüm önerilir. Ağ isteği MainActivity'de.
 */
public final class YoldaUpdate {
	public static final String RELEASES = "https://api.github.com/repos/yunusemreakdeniz/YoldaV2/releases?per_page=10";

	/** Denetim bitince (Yenilikler sayfası açıkken) ana iş parçacığında çağrılır. */
	@Nullable
	static volatile Runnable onChecked;

	private YoldaUpdate() {
	}

	private static android.content.SharedPreferences prefs(android.content.Context ctx) {
		return ctx.getApplicationContext().getSharedPreferences(me.aap.fermata.ui.view.YoldaStyle.PREFS, android.content.Context.MODE_PRIVATE);
	}

	// ---- indirilen dosya: kurulana dek saklanır ----

	/** Sürümün dosyası (uygulamanın kendi klasöründe; önbellekteyken telefon silebiliyordu). */
	public static java.io.File file(android.content.Context ctx, String tag) {
		return new java.io.File(new java.io.File(ctx.getApplicationContext().getFilesDir(), "updates"), "Yolda-" + tag + ".apk");
	}

	/** Dosya tam ve bozulmamış mı; öyleyse hazır diye işaretlenir, değilse silinir. Arka planda çağır. */
	public static boolean verify(android.content.Context ctx, String tag, long size, String sha256) {
		java.io.File f = file(ctx, tag);
		boolean ok = whole(f, size, sha256);
		if (!ok && f.exists()) {
			YoldaLog.add("Güncelleme dosyası eksik ya da bozuk (" + f.length() + " / " + size + "), silindi");
			//noinspection ResultOfMethodCallIgnored
			f.delete();
		}
		android.content.SharedPreferences.Editor e = prefs(ctx).edit();
		if (ok) e.putString("update_ready", tag);
		else e.remove("update_ready");
		e.apply();
		return ok;
	}

	static boolean whole(java.io.File f, long size, String sha256) {
		if (!f.isFile() || (size <= 0) || (f.length() != size)) return false;
		if (sha256.isEmpty()) return true;
		try (java.io.InputStream in = new java.io.FileInputStream(f)) {
			java.security.MessageDigest d = java.security.MessageDigest.getInstance("SHA-256");
			byte[] b = new byte[1 << 16];
			for (int n; (n = in.read(b)) > 0; ) d.update(b, 0, n);
			StringBuilder s = new StringBuilder();
			for (byte x : d.digest()) s.append(String.format("%02x", x));
			return s.toString().equalsIgnoreCase(sha256);
		} catch (Exception ex) {
			return false;
		}
	}

	/** Bu sürüm indirilmiş, kurulmayı mı bekliyor. */
	static boolean ready(android.content.Context ctx, @Nullable String tag) {
		return (tag != null) && tag.equals(prefs(ctx).getString("update_ready", null)) && file(ctx, tag).isFile();
	}

	/** Kurulmuş ve eskimiş sürümlerin dosyaları silinir; {@code keep}: en yeni sürüm (null: yalnız kurulmuş olanlar). */
	public static void clean(android.content.Context ctx, @Nullable String keep) {
		java.io.File[] l = new java.io.File(ctx.getApplicationContext().getFilesDir(), "updates").listFiles();
		if (l == null) return;
		int cur = buildNumber(me.aap.fermata.BuildConfig.VERSION_NAME);
		//noinspection ResultOfMethodCallIgnored
		for (java.io.File f : l) if (stale(f.getName(), cur, keep) || (f.getName().endsWith(".incomplete") // bir günü geçmiş yarım indirme
				&& (System.currentTimeMillis() - f.lastModified() > 86_400_000L))) f.delete();
	}

	static boolean stale(String name, int current, @Nullable String keep) {
		if (!name.startsWith("Yolda-") || !name.endsWith(".apk")) return false; // süren indirmenin geçici dosyasına dokunulmaz
		String tag = name.substring(6, name.length() - 4);
		return (tagNumber(tag) <= current) || ((keep != null) && !tag.equals(keep));
	}

	/** Denetim tamamlandı; {@code tag}: bulunan yeni sürüm, yoksa null. */
	public static void checked(android.content.Context ctx, @Nullable String tag) {
		prefs(ctx).edit().putLong("update_at", System.currentTimeMillis()).putString("update_tag", tag).apply();
		finished();
	}

	/** Denetim bitti (ulaşılamadıysa kayıt değişmez). */
	public static void finished() {
		Runnable r = onChecked;
		onChecked = null;
		if (r != null) me.aap.utils.app.App.get().run(r);
	}

	/** Son başarılı denetim; hiç yoksa 0. */
	static long checkedAt(android.content.Context ctx) {
		return prefs(ctx).getLong("update_at", 0);
	}

	/** Son denetimde bulunan, kuruludan yeni sürüm ("v2-430"); yoksa null. */
	@Nullable
	static String newer(android.content.Context ctx, int build) {
		return newer(prefs(ctx).getString("update_tag", null), build);
	}

	@Nullable
	static String newer(@Nullable String tag, int build) {
		return ((build > 0) && (tagNumber(tag) > build)) ? tag : null;
	}

	/** "2.0.2-yolda.224" → 224; Yolda derlemesi değilse 0. */
	public static int buildNumber(@Nullable String versionName) {
		if (versionName == null) return 0;
		int i = versionName.lastIndexOf("-yolda.");
		if (i < 0) return 0;
		try {
			return Integer.parseInt(versionName.substring(i + 7).trim());
		} catch (NumberFormatException ex) {
			return 0;
		}
	}

	/** Açılışta kendiliğinden denetlensin mi: yalnız sürüm numarası bilinen (CI'da derlenen) Yolda'da. */
	public static boolean autoCheck(int current) {
		return current > 0;
	}

	/** "v2-224" → 224; değilse -1. */
	static int tagNumber(String tag) {
		if ((tag == null) || !tag.startsWith("v2-")) return -1;
		try {
			return Integer.parseInt(tag.substring(3));
		} catch (NumberFormatException ex) {
			return -1;
		}
	}

	/**
	 * Sürüm listesinden önerilecek güncelleme: {etiket, APK adresi, boyut (MB), boyut (bayt), sha256 ya da ""}; yoksa null. Taslaklar ve APK'sı
	 * olmayanlar atlanır.
	 */
	@Nullable
	public static String[] pick(String releasesJson, int current) throws Exception {
		JSONArray a = new JSONArray(releasesJson);
		String[] best = null;
		int bestN = current;
		for (int i = 0; i < a.length(); i++) {
			JSONObject r = a.getJSONObject(i);
			if (r.optBoolean("draft")) continue;
			int n = tagNumber(r.optString("tag_name"));
			if (n <= bestN) continue;
			JSONArray as = r.optJSONArray("assets");
			if (as == null) continue;
			for (int k = 0; k < as.length(); k++) {
				JSONObject x = as.getJSONObject(k);
				String url = x.optString("browser_download_url");
				if (!x.optString("name").endsWith(".apk") || !url.startsWith("https://")) continue;
				best = new String[]{r.optString("tag_name"), url, String.valueOf(Math.round(x.optLong("size") / 1048576.0)),
						String.valueOf(x.optLong("size")), x.optString("digest").startsWith("sha256:") ? x.optString("digest").substring(7) : ""};
				bestN = n;
				break;
			}
		}
		return best;
	}
}
