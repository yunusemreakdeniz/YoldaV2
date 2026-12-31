package me.aap.fermata.ui.view;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.net.Uri;
import android.provider.OpenableColumns;

import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Locale;

/**
 * Kullanıcının kendi arabası: seçtiği GLB dosyasından atölyenin (assets/oyun/atolye.js) çıkardığı resimler, ışıkların
 * yerleri ve oyunun hafif kopyası. Yalnız bu telefonda, uygulamanın kendi klasöründe durur; yedeğe girmez, hiçbir yere
 * gönderilmez. Resimlerin adları {@link YoldaCarArt} görünümleriyle aynı sıradadır.
 */
public final class YoldaOwnCar {
	public static final long MAX_BYTES = 40L << 20;
	static final int MAX_TRIANGLES = 800_000;
	/** FRONT, SIDE, BACK, HERO, NIGHT, TOP, PROFILE. */
	private static final String[] FILES = {"on", "yan", "arka", "hero", "gece", "ust", "profil"};
	private static final String USE = "my_car_own", COLOR = "my_car_own_color", NAME = "my_car_own_name", DRAFT_NAME = "my_car_own_draft";

	/** @param far {@code far[görünüm]}: farların [x, y, güç] üçlüleri, resmin oranıyla */
	record Info(boolean paint, boolean wheels, float[][] far, float[][] stop) {
	}

	private static volatile Boolean use;
	@Nullable
	private static volatile Info info;
	private static volatile boolean read;

	private YoldaOwnCar() {
	}

	private static SharedPreferences prefs(Context ctx) {
		return ctx.getApplicationContext().getSharedPreferences(YoldaStyle.PREFS, Context.MODE_PRIVATE);
	}

	private static File root(Context ctx) {
		return new File(ctx.getApplicationContext().getNoBackupFilesDir(), "arabam");
	}

	private static File ready(Context ctx) {
		return new File(root(ctx), "hazir");
	}

	private static File work(Context ctx) {
		return new File(root(ctx), "yeni");
	}

	/** Atölyenin açtığı model. */
	public static File draft(Context ctx) {
		return new File(root(ctx), "yeni.glb");
	}

	/** Atölyenin açacağı dosya: yeni seçilen ya da eklenmiş arabanın kendi modeli (ışıkları ve yönü düzeltmek için durur). */
	public static File source(Context ctx, boolean edit) {
		return edit ? new File(ready(ctx), "model.glb") : draft(ctx);
	}

	/** Oyunun açtığı hafif kopya. */
	public static File game(Context ctx) {
		return new File(ready(ctx), "araba.bin");
	}

	@Nullable
	static Info info(Context ctx) {
		if (!read) {
			Info i = null;
			try {
				File f = new File(ready(ctx), "bilgi.json");
				if (f.isFile()) i = parse(new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8));
			} catch (Exception ignored) { // bozuk kayıt: Corolla görünür, yeniden eklenebilir
			}
			info = i;
			read = true;
		}
		return info;
	}

	static Info parse(String s) throws org.json.JSONException {
		JSONObject o = new JSONObject(s), r = o.getJSONObject("resim");
		float[][] far = new float[FILES.length][], stop = new float[FILES.length][];
		for (int i = 0; i < FILES.length; i++) {
			JSONObject v = r.optJSONObject((i == YoldaCarArt.NIGHT) ? "hero" : FILES[i]);
			far[i] = points(v, "far");
			stop[i] = points(v, "stop");
		}
		return new Info(o.optBoolean("boya"), o.optBoolean("teker"), far, stop);
	}

	private static float[] points(@Nullable JSONObject v, String k) {
		JSONArray a = (v == null) ? null : v.optJSONArray(k);
		if (a == null) return new float[0];
		float[] f = new float[a.length() * 3];
		for (int i = 0; i < a.length(); i++) for (int e = 0; e < 3; e++) f[i * 3 + e] = (float) a.optJSONArray(i).optDouble(e, 0);
		return f;
	}

	/** Eklenmiş bir araba var mı. */
	public static boolean has(Context ctx) {
		return info(ctx) != null;
	}

	/** Çizimlerde Corolla yerine kendi arabası mı (her karede sorulur). */
	public static boolean active(Context ctx) {
		Boolean u = use;
		if (u == null) use = u = prefs(ctx).getBoolean(USE, false);
		return u && has(ctx);
	}

	public static void use(Context ctx, boolean v) {
		use = v;
		prefs(ctx).edit().putBoolean(USE, v).apply();
		YoldaCarArt.drop();
	}

	/** Modelin boyası değiştirilebiliyor mu (ayrı boya malzemesi varsa). */
	public static boolean paintable(Context ctx) {
		Info i = info(ctx);
		return (i != null) && i.paint();
	}

	/** -1: modelin kendi rengi, değilse {@link YoldaCarArt#COLORS} sırası. */
	public static int color(Context ctx) {
		return paintable(ctx) ? Math.max(-1, Math.min(YoldaCarArt.COLORS.length - 1, prefs(ctx).getInt(COLOR, -1))) : -1;
	}

	public static void setColor(Context ctx, int c) {
		prefs(ctx).edit().putInt(COLOR, c).apply();
		YoldaCarArt.drop();
	}

	public static String name(Context ctx) {
		return prefs(ctx).getString(NAME, "Kendi arabam");
	}

	public static void setName(Context ctx, String s) {
		String t = s.trim();
		if (!t.isEmpty()) prefs(ctx).edit().putString(NAME, (t.length() > 24) ? t.substring(0, 24).trim() : t).apply();
	}

	public static String draftName(Context ctx) {
		return prefs(ctx).getString(DRAFT_NAME, "Kendi arabam");
	}

	// ---- resimler ----

	/** Bu görünümün resmi: seçili renkte; öndeki sahnenin kenar ışığı temanın renginde. */
	@Nullable
	static Bitmap bitmap(Context ctx, int view, int rim) {
		try {
			int c = color(ctx);
			if (view == YoldaCarArt.NIGHT) return tint(load(ctx, FILES[view]), rim);
			Bitmap b = (c < 0) ? null : load(ctx, FILES[view] + '_' + c);
			if (b == null) b = load(ctx, FILES[view]);
			if ((b == null) || (view != YoldaCarArt.HERO)) return b;
			Bitmap n = tint(load(ctx, FILES[YoldaCarArt.NIGHT]), rim);
			if (n == null) return b;
			Paint p = new Paint(Paint.FILTER_BITMAP_FLAG);
			p.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SCREEN));
			p.setAlpha(150);
			new Canvas(b).drawBitmap(n, null, new android.graphics.Rect(0, 0, b.getWidth(), b.getHeight()), p);
			n.recycle();
			return b;
		} catch (OutOfMemoryError | RuntimeException ex) {
			return null;
		}
	}

	@Nullable
	private static Bitmap tint(@Nullable Bitmap b, int rim) {
		if (b != null) new Canvas(b).drawColor(rim | 0xFF000000, PorterDuff.Mode.MULTIPLY);
		return b;
	}

	@Nullable
	private static Bitmap load(Context ctx, String name) {
		BitmapFactory.Options o = new BitmapFactory.Options();
		o.inMutable = true;
		return BitmapFactory.decodeFile(new File(ready(ctx), name + ".webp").getPath(), o);
	}

	// ---- ekleme ----

	/** Seçilen dosyayı uygulamanın klasörüne kopyalar ve denetler; sorun varsa kullanıcıya söylenecek cümle, yoksa null. */
	@Nullable
	public static String pick(Context ctx, Uri uri) {
		String name = "";
		long size = -1;
		try (android.database.Cursor c = ctx.getContentResolver().query(uri, new String[]{OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE}, null, null, null)) {
			if ((c != null) && c.moveToFirst()) {
				name = String.valueOf(c.getString(0));
				size = c.isNull(1) ? -1 : c.getLong(1);
			}
		} catch (RuntimeException ignored) { // adı okunamadı: model yine açılır
		}
		if (size > MAX_BYTES) return tooBig(size);
		try (InputStream in = ctx.getContentResolver().openInputStream(uri)) {
			if (in == null) return "Dosya açılamadı. Telefonun içine kopyalayıp yeniden dene.";
			String bad = take(ctx, in);
			if (bad == null) prefs(ctx).edit().putString(DRAFT_NAME, clean(name)).apply();
			return bad;
		} catch (IOException | SecurityException ex) {
			return "Dosya okunamadı. Telefonun içine kopyalayıp yeniden dene.";
		}
	}

	@VisibleForTesting
	@Nullable
	public static String take(Context ctx, InputStream in) throws IOException {
		File f = draft(ctx), tmp = new File(f.getPath() + ".tmp");
		if (!root(ctx).isDirectory() && !root(ctx).mkdirs()) throw new IOException("klasör");
		long n = 0;
		try (FileOutputStream out = new FileOutputStream(tmp)) {
			byte[] b = new byte[65536];
			for (int r; (r = in.read(b)) > 0; ) {
				if ((n += r) > MAX_BYTES) break;
				out.write(b, 0, r);
			}
		}
		String bad;
		if (n > MAX_BYTES) bad = tooBig(-1);
		else try (InputStream t = new java.io.BufferedInputStream(new FileInputStream(tmp))) {
			bad = check(t);
		}
		if (bad != null) {
			delete(tmp);
			return bad;
		}
		delete(f);
		if (!tmp.renameTo(f)) throw new IOException("taşınamadı");
		return null;
	}

	private static String tooBig(long size) {
		return ((size > 0) ? ("Dosya " + Math.round(size / 1048576f) + " MB. ") : "Dosya çok büyük. ") + "40 MB'a kadar olan modeller açılır.";
	}

	/** Dosya adından araba adı: "toyota_corolla-2023.glb" → "Toyota corolla 2023". */
	static String clean(String file) {
		String s = file.replaceAll("(?i)\\.(glb|gltf|bin)$", "").replaceAll("[_\\-+.]+", " ").replaceAll("\\s+", " ").trim();
		if (s.isEmpty()) return "Kendi arabam";
		s = s.substring(0, 1).toUpperCase(new Locale("tr")) + s.substring(1);
		return (s.length() > 24) ? s.substring(0, 24).trim() : s;
	}

	/** GLB mi, içinde telefonda açılamayacak bir şey var mı; varsa söylenecek cümle. */
	@Nullable
	static String check(InputStream in) throws IOException {
		String not = "Bu dosya GLB değil. Modeli GLB olarak indirip yeniden seç.";
		DataInputStream d = new DataInputStream(in);
		JSONObject o;
		try {
			if (d.readInt() != 0x676C5446) return not; // "glTF"
			if (Integer.reverseBytes(d.readInt()) != 2) return "Bu GLB eski sürümde (1.0). Yenisini indirip yeniden seç.";
			d.readInt();
			int n = Integer.reverseBytes(d.readInt());
			if ((Integer.reverseBytes(d.readInt()) != 0x4E4F534A) || (n <= 0) || (n > (24 << 20))) return not;
			byte[] b = new byte[n];
			d.readFully(b);
			o = new JSONObject(new String(b, StandardCharsets.UTF_8));
		} catch (java.io.EOFException | org.json.JSONException ex) {
			return "Dosya yarım inmiş ya da bozuk. Yeniden indirip dene.";
		}
		String need = String.valueOf(o.optJSONArray("extensionsRequired"));
		if (need.contains("draco")) return "Bu model Draco ile sıkıştırılmış, Yolda açamıyor. Sıkıştırılmamış GLB indir.";
		if (need.contains("basisu")) return "Bu modelin kaplamaları KTX2 biçiminde, Yolda açamıyor. Sıradan GLB indir.";
		for (String k : new String[]{"buffers", "images"}) {
			JSONArray a = o.optJSONArray(k);
			for (int i = 0; (a != null) && (i < a.length()); i++) {
				JSONObject q = a.optJSONObject(i);
				String u = (q == null) ? "" : q.optString("uri", "");
				if (!u.isEmpty() && !u.startsWith("data:")) return "Bu dosyanın parçaları ayrı. Modeli tek dosya (GLB) olarak indir.";
			}
		}
		long t = triangles(o);
		if (t == 0) return "Bu dosyada araba modeli bulunamadı.";
		if (t > MAX_TRIANGLES) return String.format(new Locale("tr"), "Model telefon için çok ayrıntılı (%.1f milyon üçgen). 800 bin üçgene kadar olanlar açılır.", t / 1e6);
		return null;
	}

	/** Sahnedeki üçgen sayısı (aynı parça birkaç yerde kullanılıyorsa hepsi). */
	private static long triangles(JSONObject o) {
		JSONArray m = o.optJSONArray("meshes"), a = o.optJSONArray("accessors"), nodes = o.optJSONArray("nodes");
		if ((m == null) || (a == null)) return 0;
		int[] used = new int[m.length()];
		for (int i = 0; (nodes != null) && (i < nodes.length()); i++) {
			int k = nodes.optJSONObject(i).optInt("mesh", -1);
			if ((k >= 0) && (k < used.length)) used[k]++;
		}
		long n = 0;
		for (int i = 0; i < used.length; i++) {
			JSONArray p = m.optJSONObject(i).optJSONArray("primitives");
			for (int j = 0; (p != null) && (j < p.length()); j++) {
				JSONObject q = p.optJSONObject(j);
				if (q.optInt("mode", 4) < 4) continue; // nokta ve çizgi
				JSONObject at = q.optJSONObject("attributes");
				JSONObject x = a.optJSONObject(q.has("indices") ? q.optInt("indices") : (at == null) ? -1 : at.optInt("POSITION", -1));
				if (x != null) n += (long) used[i] * x.optInt("count") / 3;
			}
		}
		return n;
	}

	/** Atölye işe başlıyor: eski yarım çıktılar silinir. */
	public static void begin(Context ctx) {
		File w = work(ctx);
		clear(w);
		w.mkdirs();
	}

	/** Atölyeden gelen dosya parçası (ad yalnız beklenenlerden). */
	public static void write(Context ctx, String name, byte[] part) throws IOException {
		if (!name.matches("[a-z]{2,8}(_[0-4])?\\.(webp|bin)")) throw new IOException("ad");
		File w = work(ctx);
		if (!w.isDirectory() && !w.mkdirs()) throw new IOException("klasör");
		try (FileOutputStream out = new FileOutputStream(new File(w, name), true)) {
			out.write(part);
		}
	}

	/** Bütün çıktılar geldiyse yeni araba eskisinin yerine geçer. */
	public static void finish(Context ctx, String json, String name, boolean edit) throws IOException {
		File w = work(ctx), r = ready(ctx), old = new File(root(ctx), "eski");
		try {
			parse(json);
		} catch (org.json.JSONException ex) {
			throw new IOException("bilgi");
		}
		for (String f : FILES) if (new File(w, f + ".webp").length() < 100) throw new IOException(f);
		if (new File(w, "araba.bin").length() < 100) throw new IOException("oyun");
		Files.write(new File(w, "bilgi.json").toPath(), json.getBytes(StandardCharsets.UTF_8));
		File src = source(ctx, edit), keep = new File(w, "model.glb");
		if (!src.renameTo(keep)) throw new IOException("model");
		clear(old);
		if (r.exists() && !r.renameTo(old)) throw new IOException("eski");
		if (!w.renameTo(r)) {
			old.renameTo(r);
			throw new IOException("yeni");
		}
		clear(old);
		read = false;
		setName(ctx, name);
		if (!edit) prefs(ctx).edit().putInt(COLOR, -1).apply();
		use(ctx, true);
	}

	public static void remove(Context ctx) {
		use(ctx, false);
		clear(root(ctx));
		info = null;
		read = false;
		prefs(ctx).edit().remove(USE).remove(COLOR).remove(NAME).remove(DRAFT_NAME).apply();
	}

	private static void clear(File d) {
		File[] l = d.listFiles();
		if (l != null) for (File f : l) clear(f);
		delete(d);
	}

	private static void delete(File f) {
		if (f.exists() && !f.delete()) f.deleteOnExit();
	}
}
