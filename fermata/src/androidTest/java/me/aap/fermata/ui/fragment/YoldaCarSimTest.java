package me.aap.fermata.ui.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import android.app.UiAutomation;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.graphics.Rect;
import android.os.ParcelFileDescriptor;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import me.aap.fermata.FermataApplication;
import me.aap.fermata.R;
import me.aap.fermata.ui.activity.MainActivity;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.media.yt.YtMusic;
import me.aap.fermata.ui.view.YoldaStyle;

/**
 * Android Auto taklidi: uygulamanın yansıtma kipi açılır (araç ekranıyla aynı kod yolu: isCarActivity() true, araç
 * teması, araç görünüm ayarları) ve ekran araç boyutuna (800×480, yoğunluk 1.0) getirilir. Soğuk açılışta ana sayfa
 * kartlarla dolu görünmeli, sol sütun görünür, yüzen kabuk gizli olmalı (araçta boş ekran + kabuk kalıyordu).
 * Her görünümde (Deste, Pano, Izgara, Panel) ayrı denetlenir; durum, tanı günlüğü ve ekran görüntüsü kaydedilir.
 */
@RunWith(AndroidJUnit4.class)
public class YoldaCarSimTest {
	private static final String TAG = "YoldaTest";
	private static final String SHOT_DIR = "/data/local/tmp/yolda-ui";
	private static final String[] CAR_VIEWS = {"deck", "pano", "tek", "grid", "dash"};

	private ActivityScenario<MainActivity> scenario;

	@org.junit.Rule
	public final org.junit.rules.Timeout timeout = org.junit.rules.Timeout.seconds(720);

	@Before
	public void start() throws Exception {
		YoldaIdle.owner = Thread.currentThread();
		MainActivityDelegate.skipSetupThisRun = true;
		MainActivityDelegate.yoldaPageError = null;
		String pkg = ctx().getPackageName();
		for (String p : new String[]{"android.permission.READ_EXTERNAL_STORAGE", "android.permission.READ_MEDIA_AUDIO",
				"android.permission.READ_MEDIA_VIDEO", "android.permission.READ_MEDIA_IMAGES", "android.permission.RECORD_AUDIO",
				"android.permission.POST_NOTIFICATIONS", "android.permission.ACCESS_FINE_LOCATION"}) {
			try {
				ui().grantRuntimePermission(pkg, p);
			} catch (Exception ignore) {
			}
		}
		prefs().edit().putBoolean("wake_enabled", false).commit();
		setMirroring(1); // yatay yansıtma: araç ekranı
		carSize("800x480");
		Thread.sleep(1500);
	}

	/**
	 * Araç ekranı dp olarak (yatay "GENxBOY"). "wm size" doğal (dikey) yönde verilir ve emülatör 640×1280 px'ten büyüğünü
	 * kırpar: "800x480" doğrudan yazılınca testler 640×480 dp'de koşuyordu (26 Ara). Yatayı etkinlik kendisi ister.
	 */
	private static void carSize(String dp) {
		int w = Integer.parseInt(dp.substring(0, dp.indexOf('x'))), h = Integer.parseInt(dp.substring(dp.indexOf('x') + 1));
		int dpi = (int) Math.floor(160 * Math.min(1280f / w, 640f / h));
		shell("wm size " + Math.round(h * dpi / 160f) + "x" + Math.round(w * dpi / 160f));
		shell("wm density " + dpi);
	}

	/** Ekran istenen ölçüde değilse neden (ölçü tutmadan geçen test bir şey göstermez), yoksa "". */
	private String wrongSize(String dp) {
		return onMain(a -> {
			android.util.DisplayMetrics m = new android.util.DisplayMetrics();
			((android.app.Activity) a.getContext()).getWindowManager().getDefaultDisplay().getRealMetrics(m);
			int w = Math.round(m.widthPixels / m.density);
			return (Math.abs(w - Integer.parseInt(dp.substring(0, dp.indexOf('x')))) <= 8) ? "" : ("ekran " + w + " dp geniş, istenen " + dp + "; ");
		});
	}

	@After
	public void stop() throws Exception {
		if (YoldaIdle.stale()) return; // süresi dolmuş test: sonraki testin ekranına dokunma
		YoldaIdle.owner = null;
		if (scenario != null) scenario.close();
		scenario = null;
		setMirroring(0);
		shell("settings put global animator_duration_scale 0"); // açık kalırsa sonraki testin performans ölçümü şişiyordu
		shell("wm size reset");
		shell("wm density reset");
		prefs().edit().remove(YoldaDeckFragment.PREF_CAR_PANO).remove(YoldaDeckFragment.PREF_CAR_GRID)
				.remove(YoldaDeckFragment.PREF_CAR_DASH).commit();
		org.junit.Assert.assertNull("Açılamayan sayfa", MainActivityDelegate.yoldaPageError);
	}

	/** Araç bağlanıp koptukça (ekran açılıp kapandıkça) eski araç ekranı bellekte kalmamalı. */
	@Test
	public void aracBaglanipKopuncaBellekSizmaz() throws Exception {
		List<java.lang.ref.WeakReference<Object>> old = new ArrayList<>();
		int[] pages = {R.id.yolda_music, R.id.yolda_channels_fragment, R.id.yolda_radar_fragment, R.id.yolda_nav_fragment};
		for (int i = 0; i < 8; i++) {
			setCarView(CAR_VIEWS[i % CAR_VIEWS.length]);
			scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
			YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
			waitIdle(3000);
			int page = pages[i % pages.length];
			onMain(a -> {
				old.add(new java.lang.ref.WeakReference<>(a)); // araçta bellek tutan asıl nesne: ekranın yöneticisi
				a.showFragment(page);
				return true;
			});
			waitIdle(2000);
			scenario.close();
			scenario = null;
			waitIdle(1500);
			for (int k = 0; k < 3; k++) {
				Runtime.getRuntime().gc();
				System.runFinalization();
				Thread.sleep(300);
			}
			StringBuilder who = new StringBuilder();
			for (int n = 0; n < old.size(); n++) if (old.get(n).get() != null) who.append(n + 1).append(' ');
			Log.i(TAG, "PERF araç bağlan/kop " + (i + 1) + ": yaşayan eski ekran [" + who.toString().trim() + "]");
		}
		int alive = 0;
		for (java.lang.ref.WeakReference<Object> r : old) if (r.get() != null) alive++;
		if (alive > 2) { // kimin tuttuğunu bulmak için
			String dump = ctx().getExternalFilesDir(null) + "/arac_sizinti.hprof";
			android.os.Debug.dumpHprofData(dump);
			shell("mkdir -p " + SHOT_DIR);
			shell("cp " + dump + " " + SHOT_DIR + "/arac_sizinti.hprof");
		}
		assertTrue("Kapanan araç ekranları bırakılmalı, yaşayan: " + alive, alive <= 2);
	}

	/**
	 * Pano ve Izgara hizası (kullanıcı isteği 25 Ara): "Merhaba Yolda" ile alt şerit aynı çizgide ve boyda, dört düğme
	 * eşit; kart sütunu ve sol menü büyük oynatıcı kartıyla aynı çizgide başlar / biter. Üç ekran boyunda ölçülür.
	 */
	@Test
	public void panoHizasi() {
		List<String> fails = new ArrayList<>();
		for (String size : new String[]{"800x480", "800x384", "870x402", "1280x720", "640x480"}) {
			carSize(size);
			for (String view : new String[]{"pano", "grid"}) {
				setCarView(view);
				scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
				waitIdle(6000);
				String why = wrongSize(size) + onMain(a -> alignment(a, "pano".equals(view)));
				shot("arac_hiza_" + view + "_" + size);
				onMain(a -> { // aşağıdaki kartlar (uzun adlar)
					View st = findStrip(a.getBody());
					if (st == null) return null;
					ViewGroup o = (ViewGroup) st.getParent();
					ViewGroup rw = (ViewGroup) o.getChildAt(o.indexOfChild(st) - 1);
					((ViewGroup) rw.getChildAt(rw.getChildCount() - 1)).getChildAt(0).scrollTo(0, 1100);
					return null;
				});
				waitIdle(700);
				shot("arac_hiza_" + view + "_" + size + "_alt");
				if (!why.isEmpty()) fails.add(size + " " + view + ": " + why);
				scenario.close();
				scenario = null;
				waitIdle(1000);
			}
		}
		assertTrue("Hiza: " + fails, fails.isEmpty());
	}

	/**
	 * Ortak boşluk düzeni (kullanıcı onayı 25 Ara): sütun → içerik 16 dp, sağ kenar 24 dp, kart araları 10 dp, ilk kart her
	 * sayfada aynı yükseklikte, Pano / Izgara / Deste alt çizgisi "Merhaba Yolda" ile aynı.
	 */
	@Test
	public void boslukDuzeni() {
		List<String> fails = new ArrayList<>();
		for (String size : new String[]{"800x480", "1280x720"}) {
			carSize(size);
			for (String view : new String[]{"pano", "grid", "dash", "deck"}) {
				setCarView(view);
				scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
				waitIdle(6000);
				String why = wrongSize(size) + onMain(a -> spacing(a, "deck".equals(view), "pano".equals(view) || "grid".equals(view)));
				shot("arac_bosluk_" + view + "_" + size);
				if (!why.isEmpty()) fails.add(size + " " + view + ": " + why);
				if ("deck".equals(view)) for (int id : CAR_PAGES) {
					String name = ctx().getResources().getResourceEntryName(id).replace("_fragment", "").replace("yolda_", "");
					onMain(a -> {
						a.showFragment(id);
						return null;
					});
					waitIdle(2500);
					String w = onMain(a -> spacing(a, false, false));
					shot("arac_bosluk_ic_" + name + "_" + size);
					if (!w.isEmpty()) fails.add(size + " " + name + ": " + w);
				}
				scenario.close();
				scenario = null;
				waitIdle(1000);
			}
		}
		Log.i(TAG, "Boşluk düzeni: " + (fails.isEmpty() ? "TAMAM" : String.join(" | ", fails)));
		assertTrue("Boşluk: " + fails, fails.isEmpty());
	}

	/** Görünen yüzeylerin (kart, düğme) kenarları; yana kayan şeritlerin içi sayılmaz. */
	private static void surfaces(View v, int bodyW, List<int[]> out) {
		if (!v.isShown() || (v.getAlpha() < 0.9f) || (v.getWidth() == 0) || (v.getHeight() == 0)) return;
		boolean leaf = !(v instanceof android.view.ViewGroup g) || (g.getChildCount() == 0);
		boolean text = (v instanceof TextView t) && (t.length() > 0);
		if (((v.getBackground() != null) || text || (v instanceof android.widget.ImageView)) && (v.getWidth() < bodyW - 2)) {
			int[] p = new int[2];
			v.getLocationOnScreen(p);
			out.add(new int[]{p[0], p[1], p[0] + v.getWidth(), p[1] + v.getHeight(), (v.getBackground() != null) ? 1 : 0});
		}
		if (v instanceof android.widget.HorizontalScrollView) { // içi yana kayar: yalnız üst çizgisi sayılır
			int[] p = new int[2];
			v.getLocationOnScreen(p);
			out.add(new int[]{p[0], p[1], p[0] + v.getWidth(), p[1] + v.getHeight(), 0});
			return;
		}
		if (leaf) return;
		android.view.ViewGroup vg = (android.view.ViewGroup) v;
		for (int i = 0; i < vg.getChildCount(); i++) surfaces(vg.getChildAt(i), bodyW, out);
	}

	private static String spacing(MainActivityDelegate a, boolean bottom, boolean home) {
		StringBuilder out = new StringBuilder();
		me.aap.fermata.ui.view.YoldaRail rail = a.getYoldaRail();
		if ((rail == null) || !rail.isShown()) return "sol sütun yok";
		float d = rail.getResources().getDisplayMetrics().density;
		View mic = rail.getMicButton();
		int[] mp = new int[2], bp = new int[2], root = new int[2];
		mic.getLocationOnScreen(mp);
		View body = a.getBody(), dec = mic.getRootView();
		body.getLocationOnScreen(bp);
		dec.getLocationOnScreen(root);
		List<int[]> s = new ArrayList<>();
		surfaces(a.getActiveFragment().getView(), body.getWidth(), s);
		if (s.isEmpty()) return "sayfa boş";
		int l = Integer.MAX_VALUE, r = 0, b = 0, first = Integer.MAX_VALUE;
		for (int[] x : s) {
			if (x[4] == 1) {
				l = Math.min(l, x[0]);
				r = Math.max(r, x[2]);
				b = Math.max(b, x[3]);
			}
			if (x[1] >= bp[1] + 66 * d) first = Math.min(first, x[1]);
		}
		near(out, "sütun → içerik", (l - mp[0] - mic.getWidth()) / d, 16);
		near(out, "sağ kenar", (root[0] + dec.getWidth() - r) / d, 24);
		// eczane: il seçilmemişken açılan il listesi sayfayı örter, ilk kart ölçülemez
		// iç sayfalar ortak camda: başlık + ayraç 78 dp, süzgeçli ve resimli olanlar 80 dp; navigasyonda harita kenardan kenara, başlık yok
		int id = a.getActiveFragmentId();
		boolean own = id == R.id.home_fragment;
		if ((id != R.id.yolda_pharmacy_fragment) && (id != R.id.yolda_nav_fragment)) near(out, "ilk kart", (first - bp[1]) / d, own ? 74 : 79);
		if (bottom) near(out, "alt çizgi", (mp[1] + mic.getHeight() - b) / d, 0);
		View strip = home ? findStrip(body) : null;
		if (strip != null) {
			android.view.ViewGroup st = (android.view.ViewGroup) strip, outer = (android.view.ViewGroup) strip.getParent();
			for (int i = 1; i < st.getChildCount(); i++) near(out, "şerit arası", (st.getChildAt(i).getLeft() - st.getChildAt(i - 1).getRight()) / d, 10);
			android.view.ViewGroup row = (android.view.ViewGroup) outer.getChildAt(outer.indexOfChild(strip) - 1);
			near(out, "kart → şerit", (strip.getTop() - row.getBottom()) / d, 10);
			android.view.ViewGroup right = (android.view.ViewGroup) row.getChildAt(row.getChildCount() - 1);
			android.view.ViewGroup grid = (android.view.ViewGroup) ((android.view.ViewGroup) right.getChildAt(0)).getChildAt(0);
			near(out, "satır arası", (grid.getChildAt(1).getTop() - grid.getChildAt(0).getBottom()) / d, 10);
			if (row.getChildCount() > 1) near(out, "oynatıcı → kart", (right.getLeft() + right.getPaddingLeft() - row.getChildAt(0).getRight()) / d, 10);
		}
		return out.toString();
	}

	private static void near(StringBuilder out, String what, float is, float want) {
		if (Math.abs(is - want) > 1.6f) out.append(what).append(' ').append(Math.round(is)).append(" (").append(Math.round(want)).append(" olmalı); ");
	}

	/** Kart düzenleme penceresi taşırken (▼ ve sürükleme) açık kalmalı, sıra kaydedilmeli, kapatınca ana ekran dönmeli. */
	@Test
	public void duzenlerkenPencereKapanmaz() {
		StringBuilder fails = new StringBuilder();
		for (String view : new String[]{"pano", "grid", "dash"}) {
			setCarView(view);
			if (scenario != null) scenario.close();
			scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
			YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
			waitIdle(5000);
			onMain(a -> {
				((YoldaDeckFragment) a.getActiveFragment()).startEditing();
				return null;
			});
			waitIdle(1000);
			String before = rows();
			if (before.isEmpty()) {
				fails.append(view).append(": pencere açılmadı; ");
				continue;
			}
			for (int i = 0; i < 3; i++) {
				boolean ok = onMain(a -> {
					View b = descStart(a.getActiveFragment().getView(), "Aşağı: ");
					return (b != null) && b.performClick();
				});
				waitIdle(1200); // ana ekran bu arada yeniden kurulur
				if (!ok || rows().isEmpty()) {
					fails.append(view).append(": ").append(i + 1).append(". taşımada kapandı; ");
					break;
				}
			}
			String moved = rows();
			String cut = onMain(a -> cutRow(a.getActiveFragment().getView()));
			if (cut != null) fails.append(view).append(": kesik ad ").append(cut).append("; ");
			if (moved.split("\\|").length > 1 && !before.split("\\|")[0].equals(moved.split("\\|")[1]))
				fails.append(view).append(": taşırken liste kaydı (").append(before).append(" → ").append(moved).append("); ");
			if (moved.equals(before)) fails.append(view).append(": ▼ sırayı değiştirmedi; ");
			int[] p = onMain(a -> {
				View g = descStart(a.getActiveFragment().getView(), "Sürükle: ");
				if (g == null) return null;
				int[] q = new int[2];
				g.getLocationOnScreen(q);
				return new int[]{q[0] + g.getWidth() / 2, q[1] + g.getHeight() / 2, ((View) g.getParent()).getHeight()};
			});
			if (p != null) {
				shell("input swipe " + p[0] + " " + p[1] + " " + p[0] + " " + (p[1] + Math.round(p[2] * 1.3f)) + " 1200");
				waitIdle(1500);
				String dragged = rows();
				if (dragged.isEmpty()) fails.append(view).append(": sürükleyince kapandı; ");
				else if (dragged.equals(moved)) fails.append(view).append(": sürükleme sırayı değiştirmedi; ");
			}
			shot("duzenle_acik_" + view);
			onMain(a -> {
				((YoldaDeckFragment) a.getActiveFragment()).closeInner();
				return null;
			});
			waitIdle(1200);
			if (!rows().isEmpty()) fails.append(view).append(": kapatınca kapanmadı; ");
			if (onMain(MainActivityDelegate::yoldaHomeInner)) fails.append(view).append(": sütun iç sayfada kaldı; ");
			shot("duzenle_kapali_" + view);
		}
		assertTrue(fails.toString(), fails.length() == 0);
	}

	/** Deste'de düzenlerken kart taşımak ya da ekranın yeniden kurulması düzenleme kipini kapatmamalı. */
	@Test
	public void destedeDuzenlemeSurer() {
		setCarView("deck");
		scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
		YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
		waitIdle(5000);
		onMain(a -> {
			((YoldaDeckFragment) a.getActiveFragment()).startEditing();
			return null;
		});
		waitIdle(1000);
		for (int i = 0; i < 2; i++) {
			assertTrue("Sağa taşı düğmesi yok", onMain(a -> {
				View b = descStart(a.getActiveFragment().getView(), "Sağa taşı");
				return (b != null) && b.performClick();
			}));
			waitIdle(1200);
			assertTrue((i + 1) + ". taşımada düzenleme kapandı", onMain(a -> ((YoldaDeckFragment) a.getActiveFragment()).hasInner()));
		}
		onMain(a -> {
			((YoldaDeckFragment) a.getActiveFragment()).forceRebuild();
			return null;
		});
		waitIdle(2500);
		assertTrue("Yeniden kurulumda düzenleme kapandı", onMain(a -> ((YoldaDeckFragment) a.getActiveFragment()).hasInner()));
		shot("duzenle_acik_deck");
		onMain(a -> {
			((YoldaDeckFragment) a.getActiveFragment()).stopEditing();
			return null;
		});
	}

	/** Düzenleme satırında (sürükleme tutamağının yanında) üç noktayla kesilen ad. */
	@androidx.annotation.Nullable
	private static String cutRow(@androidx.annotation.Nullable View v) {
		if ((v == null) || !v.isShown()) return null;
		CharSequence d = v.getContentDescription();
		if ((d != null) && d.toString().startsWith("Sürükle: ") && (v.getParent() instanceof ViewGroup r)
				&& (r.getChildAt(1) instanceof TextView n) && (n.getLayout() != null)) {
			for (int i = 0; i < n.getLayout().getLineCount(); i++) if (n.getLayout().getEllipsisCount(i) > 0) return n.getText().toString();
		}
		if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) {
			String s = cutRow(g.getChildAt(i));
			if (s != null) return s;
		}
		return null;
	}

	/** Düzenleme penceresinde görünen satırlar, ekrandaki sırayla (pencere kapalıysa boş). */
	private String rows() {
		return onMain(a -> {
			java.util.TreeMap<Integer, String> m = new java.util.TreeMap<>();
			collectRows(a.getActiveFragment().getView(), m);
			return String.join("|", m.values());
		});
	}

	private static void collectRows(@androidx.annotation.Nullable View v, java.util.Map<Integer, String> out) {
		if ((v == null) || !v.isShown()) return;
		CharSequence d = v.getContentDescription();
		if ((d != null) && d.toString().startsWith("Sürükle: ")) {
			int[] p = new int[2];
			v.getLocationOnScreen(p);
			out.put(p[1], d.toString().substring(9));
		}
		if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) collectRows(g.getChildAt(i), out);
	}

	@androidx.annotation.Nullable
	private static View descStart(@androidx.annotation.Nullable View v, String start) {
		if ((v == null) || !v.isShown()) return null;
		CharSequence d = v.getContentDescription();
		if ((d != null) && d.toString().startsWith(start)) return v;
		if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) {
			View r = descStart(g.getChildAt(i), start);
			if (r != null) return r;
		}
		return null;
	}

	/** Panel açıkken ekran yeniden kurulunca sütun ana sayfa düğmelerini göstermeli (Geri / Ana sayfa takılı kalıyordu). */
	@Test
	public void panelAcikkenYenidenKurulum() {
		setCarView("pano");
		scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
		YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
		waitIdle(5000);
		for (String m : new String[]{"rebuildPhone", "rebuildHome"}) {
			onMain(a -> {
				YoldaDeckFragment d = (YoldaDeckFragment) a.getActiveFragment();
				try {
					java.lang.reflect.Method ed = YoldaDeckFragment.class.getDeclaredMethod("showPhoneCardsEditor", Context.class);
					ed.setAccessible(true);
					ed.invoke(d, d.requireContext());
					java.lang.reflect.Field o = YoldaDeckFragment.class.getDeclaredField("overlay");
					o.setAccessible(true);
					if (o.get(d) == null) o.set(d, new View(d.requireContext()));
					java.lang.reflect.Method r = YoldaDeckFragment.class.getDeclaredMethod(m);
					r.setAccessible(true);
					r.invoke(d);
				} catch (ReflectiveOperationException ex) {
					throw new AssertionError(ex);
				}
				return null;
			});
			waitIdle(2500);
			if (m.equals("rebuildPhone")) { // pencere artık yerinde kalır; kapatınca sütun ana sayfaya dönmeli
				assertTrue("Yeniden kurulumda pencere kapandı", onMain(MainActivityDelegate::yoldaHomeInner));
				onMain(a -> {
					((YoldaDeckFragment) a.getActiveFragment()).closeInner();
					return null;
				});
				waitIdle(1000);
			}
			String st = onMain(a -> (a.yoldaHomeInner() ? "iç sayfa açık sanılıyor; " : "")
					+ ((byStart(a.getYoldaRail(), "Eve") == null) ? "Eve düğmesi yok; " : "")
					+ ((byStart(a.getYoldaRail(), "Geri") != null) ? "Geri düğmesi kaldı" : ""));
			assertTrue(m + ": " + st, st.isEmpty());
		}
	}

	private static int[] span(View v) {
		int[] p = new int[2];
		v.getLocationOnScreen(p);
		return new int[]{p[1], p[1] + v.getHeight()};
	}

	private static View byDesc(View v, String d) {
		if (!v.isShown()) return null;
		if ((v.getContentDescription() != null) && d.contentEquals(v.getContentDescription())) return v;
		if (v instanceof android.view.ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) {
			View r = byDesc(g.getChildAt(i), d);
			if (r != null) return r;
		}
		return null;
	}

	private static void same(StringBuilder out, String what, int a, int b) {
		if (Math.abs(a - b) > 1) out.append(what).append(' ').append(a).append(" / ").append(b).append("; ");
	}

	private static String alignment(MainActivityDelegate a, boolean pano) {
		StringBuilder out = new StringBuilder();
		me.aap.fermata.ui.view.YoldaRail rail = a.getYoldaRail();
		if ((rail == null) || !rail.isShown()) return "sol sütun yok";
		int[] mic = span(rail.getMicButton());
		View strip = findStrip(a.getBody());
		if (strip == null) return "alt şerit yok";
		int w = -1;
		for (String n : new String[]{"Kişiler", "Müzik", "TV"}) {
			View c = byDesc(strip, n);
			if (c == null) return "şeritte " + n + " yok";
			int[] s = span(c);
			same(out, n + " üst", s[0], mic[0]);
			same(out, n + " alt", s[1], mic[1]);
			if (w >= 0) same(out, n + " genişlik", c.getWidth(), w);
			w = c.getWidth();
			android.widget.TextView tt = byStart(c, n);
			if ((tt == null) || (tt.getLayout() == null) || (tt.getLayout().getEllipsisCount(0) > 0)) out.append(n).append(" yazısı kesik; ");
		}
		// kart sütunu: şeridin üstündeki satır
		android.view.ViewGroup outer = (android.view.ViewGroup) strip.getParent();
		android.view.ViewGroup row = (android.view.ViewGroup) outer.getChildAt(outer.indexOfChild(strip) - 1);
		int[] area = span(row);
		android.view.ViewGroup right = (android.view.ViewGroup) row.getChildAt(row.getChildCount() - 1);
		android.view.ViewGroup sv = (android.view.ViewGroup) right.getChildAt(0);
		android.view.ViewGroup grid = (android.view.ViewGroup) sv.getChildAt(0);
		if (pano) {
			int[] now = span(row.getChildAt(0));
			same(out, "oynatıcı üst", now[0], area[0]);
			same(out, "oynatıcı alt", now[1], area[1]);
		}
		same(out, "ilk kart üst", span(grid.getChildAt(0))[0], area[0]);
		boolean end = false;
		for (int i = 0; i < grid.getChildCount(); i++) if (Math.abs(span(grid.getChildAt(i))[1] - area[1]) <= 1) end = true;
		if (!end) out.append("kart altı oynatıcı altıyla aynı değil (").append(area[1]).append("); ");
		for (int i = 0; i < grid.getChildCount(); i++) { // kart yazıları kartın dışına taşıp yarım kalmasın
			android.view.ViewGroup r = (android.view.ViewGroup) grid.getChildAt(i);
			for (int j = 0; j < r.getChildCount(); j++) if (r.getChildAt(j) instanceof android.view.ViewGroup card)
				for (int k = 0; k < card.getChildCount(); k++) {
					View x = card.getChildAt(k);
					if ((x instanceof TextView tx) && x.isShown() && (tx.length() > 0) && (tx.getLayout() != null)
							&& ((x.getBottom() > card.getHeight()) || (tx.getLayout().getHeight() + tx.getPaddingTop() + tx.getPaddingBottom() > tx.getHeight() + 1)))
						out.append("kart yazısı yarım: ").append(tx.getText()).append("; ");
				}
		}
		View last = rail.getLastMenuRow();
		if (last == null) out.append("sol menü boş; ");
		else same(out, "sol menü alt", span(last)[1], area[1]);
		return out.toString();
	}

	/** Üç düğmeli alt şerit (Kişiler ile başlayan satır). */
	private static View findStrip(View v) {
		if (!(v instanceof android.view.ViewGroup g) || !v.isShown()) return null;
		if ((g.getChildCount() == 3) && (g.getChildAt(0).getContentDescription() != null)
				&& "Kişiler".contentEquals(g.getChildAt(0).getContentDescription())) return g;
		for (int i = g.getChildCount() - 1; i >= 0; i--) {
			View r = findStrip(g.getChildAt(i));
			if (r != null) return r;
		}
		return null;
	}

	/** Her araç görünümünde soğuk açılış: ana sayfa dolu, sol sütun görünür, kabuk gizli. */
	@Test
	public void aracAcilisiDoluVeKabuksuz() {
		List<String> fails = new ArrayList<>();
		for (String view : CAR_VIEWS) {
			setCarView(view);
			YoldaLog.clear(ctx());
			scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
			YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
			// açılıştan hemen sonra (bekçiden önce) ve bekçiden sonra iki kez bak
			waitIdle(1500);
			String early = state();
			shot("arac_" + view + "_1sn");
			waitIdle(5000);
			String late = state();
			shot("arac_" + view + "_6sn");
			Log.i(TAG, "Araç taklidi " + view + " · 1,5 sn: " + early);
			Log.i(TAG, "Araç taklidi " + view + " · 6,5 sn: " + late);
			for (String l : YoldaLog.read(ctx()).split("\n")) if (!l.isEmpty()) Log.i(TAG, "Araç taklidi " + view + " günlük: " + l);
			Boolean ok = onMain(a -> {
				boolean car = a.isCarActivity();
				View rail = a.getYoldaRail();
				boolean railOn = (rail != null) && rail.isShown() && (rail.getWidth() > 0);
				boolean shellHidden = !shellVisible(a);
				boolean home = a.getActiveFragmentId() == R.id.home_fragment;
				int texts = visibleTexts(a);
				// cam temada sağ alanın (gövde ve sayfa kapsayıcısı) zemini saydam: gerçek araçta simsiyah görünüyordu
				View bodyV = a.getBody();
				View frameV = (bodyV != null) ? bodyV.findViewById(R.id.frame_layout) : null;
				String opaque = (opaqueBg(bodyV) ? "gövde zemini opak; " : "") + (opaqueBg(frameV) ? "sayfa kapsayıcısı zemini opak; " : "");
				String why = opaque + (car ? "" : "araç değil; ") + (railOn ? "" : "sol sütun yok; ") + (shellHidden ? "" : "kabuk görünür; ")
						+ (home ? "" : "ana sayfa değil; ") + ((texts >= 3) ? "" : ("ana sayfa boş (" + texts + " yazı); "));
				// oynatıcı ve kart yazıları sözcükten yarım kalmasın ("Henüz bir şey", "Bir kaynak seç ya da", "Kaldığın")
				for (String s : new String[]{"Henüz bir şey", "Bir kaynak seç", "Kaldığın yer", "Çalan yok", "Kaynak seç"}) {
					android.widget.TextView nt = byStart(bodyV, s);
					if ((nt != null) && (nt.getLayout() != null) && (nt.getMaxLines() == 1) && ((nt.getLayout().getLineEnd(0) < nt.length())
							|| (nt.getLayout().getEllipsisCount(0) > 0))) why += "\"" + s + "\" kesik; ";
				}
				if ("dash".equals(view)) { // Panel şeridinin son düğmesi yarım kalmasın
					android.widget.TextView tv = byStart(bodyV, "TV");
					android.graphics.Rect vis = new android.graphics.Rect();
					if ((tv == null) || !tv.getGlobalVisibleRect(vis) || (vis.width() < tv.getWidth())) why += "Panel şeridinde TV kesik; ";
				}
				if (!why.isEmpty()) fails.add(view + ": " + why);
				return why.isEmpty();
			});
			Log.i(TAG, "Araç taklidi " + view + ": " + (Boolean.TRUE.equals(ok) ? "TAMAM" : "SORUN"));
			scenario.close();
			scenario = null;
			waitIdle(1500);
		}
		assertTrue("Araç açılışı: " + fails, fails.isEmpty());
	}

	/** {@code start} ile başlayan ilk görünür yazı. */
	@androidx.annotation.Nullable
	private static android.widget.TextView byStart(@androidx.annotation.Nullable View v, String start) {
		if ((v == null) || !v.isShown()) return null;
		if ((v instanceof android.widget.TextView t) && t.getText().toString().startsWith(start)) return t;
		if (v instanceof android.view.ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) {
			android.widget.TextView t = byStart(g.getChildAt(i), start);
			if (t != null) return t;
		}
		return null;
	}

	/** Görünümün zemini temadan gelen opak düz renk mi. */
	private static boolean opaqueBg(@androidx.annotation.Nullable View v) {
		return (v != null) && (v.getBackground() instanceof android.graphics.drawable.ColorDrawable cd) && ((cd.getColor() >>> 24) != 0);
	}

	/** Araçta ana sayfadan iç sayfaya gidip ⌂ ile dönünce de dolu ve kabuksuz. */
	/**
	 * Tasarım "Hey Yolda — sesli arama": dinlerken Hey Yolda düğmesi ve sesli asistan paneli (dinliyor, sonuç).
	 * Emülatörde mikrofon olmadığı için panel elle kurulur; panel ekrana sığmalı, sonuç satırı görünmeli.
	 */
	@Test
	public void sesliAsistanTasarimi() {
		setCarView("deck");
		scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
		YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
		waitIdle(6000);
		onMain(a -> { // sol menülü düzen: iç sayfa
			a.showFragment(R.id.yolda_music);
			return null;
		});
		waitIdle(1500);
		onMain(a -> {
			me.aap.fermata.ui.view.YoldaAiGlow.setListening(true);
			return null;
		});
		waitIdle(1000);
		shot("arac_hey_yolda_dinliyor");
		me.aap.fermata.ui.view.VoiceGlowView[] g = new me.aap.fermata.ui.view.VoiceGlowView[1];
		onMain(a -> {
			android.widget.TextView said = new android.widget.TextView(a.getContext());
			said.setText("TRT Haber'i aç");
			g[0] = new me.aap.fermata.ui.view.VoiceGlowView(a.getContext(), me.aap.fermata.ui.view.YoldaStyle.current(a.getContext()),
					said, java.util.List.of("Kral FM'i aç", "Eve yol tarifi", "Sesi kıs", "Yakında eczane"));
			a.addVoicePanel((androidx.constraintlayout.widget.ConstraintLayout) a.findViewById(R.id.main_activity), g[0]);
			return null;
		});
		waitIdle(1200);
		shot("arac_sesli_panel_dinliyor");
		int[] pr = onMain(a -> {
			int[] p = new int[2];
			g[0].pill.getLocationOnScreen(p);
			android.util.DisplayMetrics dm = a.getContext().getResources().getDisplayMetrics();
			return new int[]{p[0], p[1], p[0] + g[0].pill.getWidth(), p[1] + g[0].pill.getHeight(), dm.widthPixels, dm.heightPixels,
					g[0].pill.isShown() ? 1 : 0};
		});
		Log.i(TAG, "Sesli panel: " + java.util.Arrays.toString(pr));
		int railRight = onMain(a -> {
			View r = a.getYoldaRail();
			if ((r == null) || !r.isShown()) return 0;
			int[] p = new int[2];
			r.getLocationOnScreen(p);
			return p[0] + r.getWidth();
		});
		assertTrue("Araçta panel sol menünün üstüne binmemeli (menü sağı " + railRight + ", panel solu " + pr[0] + ")",
				pr[0] >= railRight);
		assertTrue("Sesli panel görünmeli", pr[6] == 1);
		assertTrue("Sesli panel ekrana sığmalı: " + java.util.Arrays.toString(pr),
				(pr[0] >= 0) && (pr[1] >= 0) && (pr[2] <= pr[4]) && (pr[3] <= pr[5]) && (pr[2] - pr[0] > 0));
		onMain(a -> {
			g[0].showResult("TRT Haber açılıyor");
			return null;
		});
		waitIdle(1200);
		shot("arac_sesli_panel_sonuc");
		Object rt = onMain(a -> g[0].resultText());
		assertEquals("TRT Haber açılıyor", String.valueOf(rt));
		onMain(a -> {
			if (g[0].getParent() instanceof ViewGroup p) p.removeView(g[0]);
			me.aap.fermata.ui.view.YoldaAiGlow.setListening(false);
			return null;
		});
		waitIdle(500);
		assertTrue("Dinleme bitince düğmeler eski hâline dönmeli", !onMain(a -> me.aap.fermata.ui.view.YoldaAiGlow.isListening()));
		assertEquals("Asistan kapanınca sayfa geri gelmeli", 1f, onMain(a -> a.getBody().getAlpha()), .01f);
	}

	@Test
	public void aractaIcSayfadanDonus() {
		setCarView("deck");
		scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
		YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
		waitIdle(6000);
		onMain(a -> {
			a.showFragment(R.id.yolda_menu_fragment);
			return null;
		});
		waitIdle(2500);
		shot("arac_menu");
		Log.i(TAG, "Araç taklidi menü: " + state());
		onMain(a -> {
			a.yoldaGoHome();
			return null;
		});
		waitIdle(2500);
		shot("arac_menu_sonra_ev");
		String st = state();
		Log.i(TAG, "Araç taklidi ⌂ sonrası: " + st);
		assertEquals("⌂ sonrası ana sayfa", Integer.valueOf(R.id.home_fragment), onMain(MainActivityDelegate::getActiveFragmentId));
		assertTrue("⌂ sonrası ana sayfa dolu: " + st, onMain(YoldaCarSimTest::visibleTexts) >= 3);
		assertTrue("⌂ sonrası kabuk gizli: " + st, !onMain(YoldaCarSimTest::shellVisible));
	}

	private static final int[] CAR_PAGES = {R.id.yolda_channels_fragment, R.id.yolda_youtube, R.id.yolda_nav_fragment,
			R.id.yolda_menu_fragment, R.id.yolda_music, R.id.yolda_pharmacy_fragment, R.id.yolda_radar_fragment, R.id.yolda_park_fragment,
			R.id.yolda_fuel_fragment, R.id.yolda_history_fragment, R.id.yolda_eq_fragment, R.id.yolda_info_fragment, R.id.yolda_status_fragment,
			R.id.yolda_nearby_fragment, R.id.yolda_notes_fragment, R.id.yolda_trip_fragment, R.id.yolda_contacts_fragment,
			R.id.yolda_weather_fragment, R.id.yolda_card_fragment, R.id.yolda_theme_fragment};

	/**
	 * Gerçek araç kipinde (isCarActivity true) her iç sayfa: açılır, boş değil, sol sütun görünür, kabuk gizli. Kesik yazılar
	 * ve ekran dışına taşan dokunma öğeleri günlüğe yazılır (tasarım turu için); ekran görüntüsü arac_ic_* olarak kaydedilir.
	 */
	@Test
	public void aractaIcSayfalar() {
		setCarView("deck");
		scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
		YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
		waitIdle(6000);
		List<String> fails = new ArrayList<>();
		for (int id : CAR_PAGES) {
			String name = ctx().getResources().getResourceEntryName(id).replace("_fragment", "").replace("yolda_", "");
			onMain(a -> {
				a.showFragment(id);
				return null;
			});
			waitIdle(2500);
			shot("arac_ic_" + name);
			String why = onMain(a -> {
				StringBuilder w = new StringBuilder();
				if (!a.isCarActivity()) w.append("araç değil; ");
				if (a.getActiveFragmentId() != id) w.append("sayfa açılmadı; ");
				View rail = a.getYoldaRail();
				if ((rail == null) || !rail.isShown()) w.append("sol sütun yok; ");
				if (shellVisible(a)) w.append("kabuk görünür; ");
				if (visibleTexts(a) < 2) w.append("boş; ");
				return w.toString();
			});
			String notes = onMain(YoldaCarSimTest::layoutNotes);
			Log.i(TAG, "Araç iç sayfa " + name + ": " + (why.isEmpty() ? "TAMAM" : why) + (notes.isEmpty() ? "" : " · " + notes));
			if (!why.isEmpty()) fails.add(name + ": " + why);
			String cut = onMain(YoldaCarSimTest::firstWordCuts);
			if (!cut.isEmpty()) fails.add(name + ": ilk sözcük bile sığmıyor " + cut);
			String broken = onMain(a -> brokenWords((a.getActiveFragment() == null) ? null : a.getActiveFragment().getView()));
			if (!broken.isEmpty()) fails.add(name + ": " + broken);
		}
		assertTrue("Araç iç sayfaları: " + fails, fails.isEmpty());
	}

	/**
	 * Araç destesinde her kart sırayla ortaya getirilir (gerçek aracın 800×384 ölçüsünde Klasik ve Liquid Metal ile de):
	 * ekran görüntüsü arac_kart_*; kesik ya da yarım yazı ve karttan taşan düğme testi düşürür.
	 */
	@Test
	public void aracDesteKartlari() {
		cardsOf("800x480", me.aap.fermata.ui.view.YoldaGlass.CLASSIC, "");
	}

	// Dört görünüm tek testken 25 dk sınırında hep kesiliyor, sonucu hiç görünmüyordu (28 Ara): her biri ayrı test
	@Test
	public void aracDesteKartlariAlcak() {
		cardsOf("800x384", me.aap.fermata.ui.view.YoldaGlass.CLASSIC, "384_");
	}

	@Test
	public void aracDesteKartlariLiquid() {
		cardsOf("800x384", me.aap.fermata.ui.view.YoldaGlass.LIQUID, "384_liquid_");
	}

	@Test
	public void aracDesteKartlariMetal() {
		cardsOf("800x384", me.aap.fermata.ui.view.YoldaGlass.METAL, "384_metal_");
	}

	/** Kareye yakın ekran: çizim yazının arkasında değil, altındaki boşlukta durmalı (31 Ara: Park ve Trafik yazısı okunmuyordu). */
	@Test
	public void aracDesteKartlariKare() {
		cardsOf("640x480", me.aap.fermata.ui.view.YoldaGlass.METAL, "640_metal_");
	}

	private static boolean dotsClear(android.view.View v) {
		if (v instanceof me.aap.fermata.ui.view.YoldaStage s) return s.dotsClearForTest();
		if (v instanceof android.view.ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) if (!dotsClear(g.getChildAt(i))) return false;
		return true;
	}

	private void cardsOf(String... one) {
		String[][] runs = {one};
		List<String> fails = new ArrayList<>();
		String was = me.aap.fermata.ui.view.YoldaGlass.look(ctx());
		try {
			for (String[] run : runs) {
				carSize(run[0]);
				me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), run[1]);
				setCarView("deck");
				if (scenario != null) scenario.close();
				scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
				waitIdle(8000);
				String size = wrongSize(run[0]);
				if (!size.isEmpty()) fails.add(size);
				int n = onMain(a -> (a.getActiveFragment() instanceof YoldaDeckFragment d) ? d.getDeck().size() : 0);
				assertTrue("araç destesinde kart yok", n > 0);
				for (int i = 0; i < n; i++) {
					int pos = i;
					onMain(a -> {
						if (a.getActiveFragment() instanceof YoldaDeckFragment d) d.scrollToCard(pos);
						return null;
					});
					waitIdle(1200);
					String key = onMain(a -> (a.getActiveFragment() instanceof YoldaDeckFragment d) ? d.getDeck().get(pos).type() : "?");
					shot("arac_kart_" + run[2] + pos + "_" + key);
					String notes = onMain(YoldaCarSimTest::layoutNotes);
					String half = onMain(a -> (a.getActiveFragment() instanceof YoldaDeckFragment d) ? (halfShown(d.cardView(pos)) + brokenWords(d.cardView(pos))) : "deste yok");
					Log.i(TAG, "Araç kartı " + run[2] + pos + " " + key + ((notes + half).isEmpty() ? ": TAMAM" : (": " + notes + " " + half)));
					if (!half.isEmpty()) fails.add(run[0] + " " + run[1] + " " + key + ": " + half);
					if (!onMain(a -> !(a.getActiveFragment() instanceof YoldaDeckFragment d) || dotsClear(d.cardView(pos)))) // 1 Oca: 640x480'de YouTube
						fails.add(run[0] + " " + run[1] + " " + key + ": sayfa noktaları adın üstünde");
				}
			}
		} finally {
			me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), was);
		}
		assertTrue("Araç destesi: " + fails, fails.isEmpty());
	}

	/** YouTube kartı: üstünde yazı olan resim adın, sayfa noktalarının ve düğmelerin arkasında okunmaz; yüzün olduğu yer net kalır. */
	@Test
	public void youtubeKartiBuzu() {
		List<String> fails = new ArrayList<>();
		String was = me.aap.fermata.ui.view.YoldaGlass.look(ctx());
		var st = YoutubeHomeFragment.store(ctx());
		String picks = st.getString("yt_picks", null), recent = st.getString("yt_recent", null);
		long at = st.getLong("yt_picks_at", 0);
		android.graphics.Bitmap pic = android.graphics.Bitmap.createBitmap(1280, 720, android.graphics.Bitmap.Config.ARGB_8888);
		android.graphics.Canvas pc = new android.graphics.Canvas(pic);
		pc.drawColor(0xFF6B5A4A);
		android.graphics.Paint pp = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
		pp.setColor(0xFFFFFFFF);
		pp.setTextSize(84);
		pp.setFakeBoldText(true);
		for (int y = 80; y < 720; y += 90) pc.drawText("HİÇ BU KADAR GÜLMEMİŞTİM HİÇ", 10, y, pp);
		List<me.aap.fermata.media.yt.YtMusic.Track> l = new ArrayList<>();
		for (int i = 0; i < 6; i++) l.add(new me.aap.fermata.media.yt.YtMusic.Track("https://m.youtube.com/watch?v=deneme" + i, "Uzun sohbet: “Hiç bu kadar gülmemiştim” ve daha birçok konu " + i, "Örnek Kanal", null, 600));
		try {
			YoutubeHomeFragment.pictureForTest = pic;
			st.edit().putString("yt_picks", MusicFragment.encode(l, 8)).putLong("yt_picks_at", System.currentTimeMillis()).remove("yt_recent").commit();
			for (String[] k : new String[][]{{"800x384", me.aap.fermata.ui.view.YoldaGlass.METAL}, {"800x480", me.aap.fermata.ui.view.YoldaGlass.LIQUID}, {"640x480", me.aap.fermata.ui.view.YoldaGlass.METAL}}) {
				carSize(k[0]);
				me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), k[1]);
				setCarView("deck");
				if (scenario != null) scenario.close();
				scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
				waitIdle(6000);
				onMain(a -> {
					if (a.getActiveFragment() instanceof YoldaDeckFragment d)
						for (int i = 0; i < d.getDeck().size(); i++) if (YoldaDeck.YOUTUBE.equals(d.getDeck().get(i).type())) d.scrollToCard(i);
					return null;
				});
				waitIdle(2500);
				String nm = "youtube_karti_" + k[0];
				shot(nm);
				String why = onMain(a -> {
					me.aap.fermata.ui.view.YoldaStage s = stageShown(a.findViewById(R.id.main_activity));
					if (s == null) return "sahne yok";
					View v = s.back();
					int w = v.getWidth(), h = v.getHeight();
					android.graphics.Bitmap b = android.graphics.Bitmap.createBitmap(w, h, android.graphics.Bitmap.Config.ARGB_8888);
					v.draw(new android.graphics.Canvas(b));
					float[] f = s.frostForTest();
					if (w < h * 1.2f) { // dar kart: buz adın üstünden başlar
						int up = edge(b, 0, 0, w, f[2] * .6f), down = edge(b, 0, f[2] + 2, w, h);
						Log.i(TAG, nm + ": net " + up + " yazı " + down + " buz " + f[2] + " / " + w + "x" + h);
						return (up < 30) ? ("resim net değil (" + up + ")") : (down * 4 > up) ? ("yazı adın arkasında okunuyor " + down + "/" + up) : "";
					}
					int clear = edge(b, w * .84f, 0, w, h * .4f);
					int words = edge(b, 0, 0, Math.min(f[0], w * .6f), h), low = edge(b, 0, f[1] + h * .04f, w, h);
					Log.i(TAG, nm + ": net " + clear + " ad " + words + " alt " + low + " buz " + f[0] + "," + f[1] + " / " + w + "x" + h);
					if (clear < 40) return "resim net değil (" + clear + ")";
					if (f[1] > h * .95f) return "alt buz yok (" + f[1] + "/" + h + ")";
					return ((words * 4 > clear) ? ("yazı adın arkasında okunuyor " + words + "/" + clear + " ") : "") + ((low * 4 > clear) ? ("yazı düğmelerin arkasında okunuyor " + low + "/" + clear) : "");
				});
				if (!why.isEmpty()) fails.add(nm + ": " + why);
			}
		} finally {
			YoutubeHomeFragment.pictureForTest = null;
			st.edit().putString("yt_picks", picks).putString("yt_recent", recent).putLong("yt_picks_at", at).commit();
			me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), was);
		}
		assertTrue("YouTube kartı: " + fails, fails.isEmpty());
	}

	/** Alandaki en keskin kenar: 4 px arayla en büyük parlaklık farkı. */
	private static int edge(android.graphics.Bitmap b, float l, float t, float r, float bot) {
		int max = 0;
		for (int y = Math.max(0, (int) t); y < Math.min(b.getHeight(), (int) bot); y += 3)
			for (int x = Math.max(0, (int) l); x + 4 < Math.min(b.getWidth(), (int) r); x += 2)
				max = Math.max(max, Math.abs(android.graphics.Color.green(b.getPixel(x, y)) - android.graphics.Color.green(b.getPixel(x + 4, y))));
		return max;
	}

	/** Haritadaki işarete dokunur: bilgi baloncuğu çıkar, düğmelere binmez. İşaret ekranda değilse geçilir. */
	private void signTap(String nm, String mode, float[] at, List<String> fails) {
		if (at == null) {
			Log.i(TAG, nm + ": ekranda dokunulacak işaret yok");
			return;
		}
		onMain(a -> {
			nav(a).signForTest = null;
			nav(a).mapForTest().holdNoteForTest(true); // sürüşte harita hep canlı: test ana iş parçacığını ancak 4-5 sn sonra buluyor
			View m = nav(a).mapForTest();
			long t0 = android.os.SystemClock.uptimeMillis();
			for (int act : new int[]{android.view.MotionEvent.ACTION_DOWN, android.view.MotionEvent.ACTION_UP}) {
				android.view.MotionEvent e = android.view.MotionEvent.obtain(t0, t0 + 40, act, at[0], at[1], 0);
				m.dispatchTouchEvent(e);
				e.recycle();
			}
			return null;
		});
		android.os.SystemClock.sleep(700);
		String said = onMain(a -> nav(a).signForTest);
		if ((said == null) || !said.contains("sonra")) fails.add(nm + ": işarete dokununca bilgi çıkmadı (" + said + ")");
		String where = onMain(a -> nav(a).mapForTest().noteForTest());
		if (!where.isEmpty()) fails.add(nm + ": işaret bilgisi: " + where);
		Log.i(TAG, nm + ": " + said);
		navShot(nm, mode, fails);
		onMain(a -> {
			nav(a).mapForTest().holdNoteForTest(false);
			return null;
		});
		android.os.SystemClock.sleep(300);
	}

	/** Pano ve Izgara kutularının hepsi (canlı sahneler) kullanıcının ekranında: yazı yarım kalmaz. */
	@Test
	public void kutuSahneleri() {
		List<String> fails = new ArrayList<>();
		String was = me.aap.fermata.ui.view.YoldaGlass.look(ctx());
		try {
			for (String look : new String[]{me.aap.fermata.ui.view.YoldaGlass.CLASSIC, me.aap.fermata.ui.view.YoldaGlass.LIQUID, me.aap.fermata.ui.view.YoldaGlass.METAL}) {
				carSize("800x384");
				me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), look);
				for (String view : new String[]{"pano", "grid", "dash"}) {
					setCarView(view);
					if (scenario != null) scenario.close();
					scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
					YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
					waitIdle(7000);
					String size = wrongSize("800x384");
					if (!size.isEmpty()) fails.add(size);
					for (int page = 0; page < (view.equals("pano") ? 9 : 5); page++) {
						int p = page;
						boolean more = onMain(a -> {
							android.widget.ScrollView sv = tallest(a.getBody());
							if (sv == null) return false;
							int y = p * Math.round(sv.getHeight() * 0.9f), max = sv.getChildAt(0).getHeight() - sv.getHeight();
							sv.scrollTo(0, Math.min(y, max));
							return y < max;
						});
						waitIdle(900);
						shot("kutu_" + look + "_" + view + "_" + page);
						String cut = onMain(a -> cutTiles(tallest(a.getBody())));
						if (!cut.isEmpty()) fails.add(look + " " + view + " " + page + ": " + cut);
						if (!more) break;
					}
				}
			}
		} finally {
			me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), was);
		}
		assertTrue("Kutular: " + fails, fails.isEmpty());
	}

	private static final String[] ALL_LOOKS = {me.aap.fermata.ui.view.YoldaGlass.CLASSIC, me.aap.fermata.ui.view.YoldaGlass.LIQUID,
			me.aap.fermata.ui.view.YoldaGlass.LENS, me.aap.fermata.ui.view.YoldaGlass.METAL};
	private boolean clockShown() {
		return onMain(a -> me.aap.fermata.ui.view.YoldaIdleClock.isShowing(a.findViewById(R.id.main_activity)));
	}

	/** Canlı sahne: Liquid görünümlerinde gündüz, gece, yağmur, radar uyarısı ve çalan şarkıyla; camlar yeni sahneyi gösterir. */
	@Test
	public void canliSahne() {
		sahne(me.aap.fermata.ui.view.YoldaWorld.LIVE, new String[][]{{"metal", "gunduz"}, {"metal", "gece"}, {"metal", "sarki"}, {"liquid", "gunduz"}, {"liquid", "gece"},
				{"liquid", "sarki"}, {"liquid", "yagmur"}, {"liquid", "radar"}, {"lens", "gunduz"}, {"lens", "gece"}});
	}

	/** Kullanıcı isteği (26 Ara): arkada hareketli yol değil ipek dalga; üç Liquid görünümünde sessiz, çalarken ve radar uyarısında. */
	@Test
	public void ipekDalga() {
		sahne(me.aap.fermata.ui.view.YoldaWorld.WAVES, new String[][]{{"metal", "gunduz"}, {"metal", "sarki"}, {"metal", "radar"},
				{"liquid", "gunduz"}, {"liquid", "sarki"}, {"liquid", "yagmur"}, {"liquid", "radar"}, {"lens", "gunduz"}, {"lens", "sarki"}});
	}

	private void sahne(String kind, String[][] all) {
		List<String> fails = new ArrayList<>();
		android.graphics.Bitmap bm = android.graphics.Bitmap.createBitmap(300, 300, android.graphics.Bitmap.Config.ARGB_8888);
		android.graphics.Canvas cv = new android.graphics.Canvas(bm);
		cv.drawColor(0xFF7A1F5C);
		android.graphics.Paint pt = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
		pt.setColor(0xFFF59E0B);
		cv.drawCircle(190, 110, 70, pt);
		pt.setColor(0xFF1B0B2E);
		cv.drawRect(0, 210, 300, 300, pt);
		try {
			shell("settings put global animator_duration_scale 1"); // test cihazında animasyonlar kapalı: izler aksın
			me.aap.fermata.ui.view.YoldaPulse.stopsForTest(List.of("15:30|Randevu|" + YoldaDeck.CALENDAR, "17:00|Yağmur|" + YoldaDeck.WEATHER, "17:03|Akşam|prayer"));
			carSize("800x384");
			me.aap.fermata.ui.view.YoldaWorld.setKind(ctx(), kind);
			String at = "";
			for (String[] k : all) {
				me.aap.fermata.ui.view.YoldaWorld.nightForTest = k[1].equals("gece");
				me.aap.fermata.ui.view.YoldaSky.forced = k[1].equals("yagmur") ? me.aap.fermata.ui.view.YoldaSky.RAIN : me.aap.fermata.ui.view.YoldaSky.NONE;
				if (!at.equals(k[0])) {
					at = k[0];
					me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), at);
					setCarView("pano");
					if (scenario != null) scenario.close();
					scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
					YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
					waitIdle(4000);
				}
				onMain(a -> {
					if (k[1].equals("sarki")) me.aap.fermata.ui.view.YoldaArt.forTest(bm, true);
					me.aap.fermata.ui.view.YoldaGlow g = me.aap.fermata.ui.view.YoldaGlow.of(a.findViewById(me.aap.fermata.R.id.main_activity));
					// saniyelik güncelleme uyarıyı kaldırmasın
					YoldaRadar.ahead = k[1].equals("radar") ? new YoldaRadarCore.Ahead(new YoldaRadarCore.Cam(1, 41, 29, 50, 0, 'r'), 420) : null;
					g.setAlert(k[1].equals("radar") ? 0xFFE08A12 : 0);
					g.invalidateSelf();
					return null;
				});
				android.os.SystemClock.sleep(700);
				boolean ok = false;
				for (int i = 0; (i < 40) && !ok; i++) { // resim arka planda çizilir; öykünücü yavaş
					android.os.SystemClock.sleep(500);
					ok = onMain(a -> me.aap.fermata.ui.view.YoldaGlow.of(a.findViewById(me.aap.fermata.R.id.main_activity)).settled());
				}
				if (!ok) fails.add(k[0] + "/" + k[1] + ": sahne gelmedi");
				int stops = onMain(a -> {
					List<View> in = new ArrayList<>();
					collectAll(a.getBody(), in);
					for (View v : in) if (v instanceof me.aap.fermata.ui.view.YoldaPulse u) return u.arcForTest();
					return -1;
				});
				if (stops != 3) fails.add(k[0] + "/" + k[1] + ": yayda durak " + stops);
				android.os.SystemClock.sleep(600);
				shot((kind.equals(me.aap.fermata.ui.view.YoldaWorld.LIVE) ? "sahne_" : "dalga_") + k[0] + "_" + k[1]);
				int old = onMain(a -> me.aap.fermata.ui.view.YoldaLens.stale());
				if (old > 0) fails.add(k[0] + "/" + k[1] + ": eski sahnede kalan cam " + old);
				boolean flow = onMain(a -> me.aap.fermata.ui.view.YoldaGlow.of(a.findViewById(me.aap.fermata.R.id.main_activity)).flowing());
				if (!onMain(a -> me.aap.fermata.ui.view.YoldaGlow.of(a.findViewById(me.aap.fermata.R.id.main_activity)).waving())) fails.add(k[0] + "/" + k[1] + ": dalgalar yok");
				if (flow == k[1].equals("radar")) fails.add(k[0] + "/" + k[1] + (flow ? ": boşuna kare harcıyor" : ": sahne akmıyor"));
				onMain(a -> {
					me.aap.fermata.ui.view.YoldaArt.forTest(null, false);
					return null;
				});
			}
		} finally {
			me.aap.fermata.ui.view.YoldaWorld.nightForTest = null;
			me.aap.fermata.ui.view.YoldaWorld.setKind(ctx(), me.aap.fermata.ui.view.YoldaWorld.LIVE);
			me.aap.fermata.ui.view.YoldaPulse.stopsForTest(null);
			YoldaRadar.ahead = null;
			shell("settings put global animator_duration_scale 0");
			me.aap.fermata.ui.view.YoldaSky.forced = -1;
			me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), me.aap.fermata.ui.view.YoldaGlass.CLASSIC);
		}
		assertTrue("Canlı sahne: " + fails, fails.isEmpty());
	}

	/**
	 * Kullanıcı bildirimi (27 Ara): bekleme saatinde gündüz moduna alıp dokununca ana ekran gelmedi. Saniyelik denetim tam
	 * kapanış anına denk gelince ana ekranı yeniden gizliyordu. Denetim kapanışla aynı anda çalıştırılır.
	 */
	@Test
	public void saatUyaninca() {
		List<String> fails = new ArrayList<>();
		android.content.SharedPreferences p = prefs();
		try {
			shell("settings put global animator_duration_scale 1");
			for (String view : new String[]{"tek", "pano"}) for (boolean flip : new boolean[]{true, false}) {
				String nm = view + (flip ? " gündüz düğmesiyle" : "");
				carSize("859x396");
				me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), "metal");
				setCarView(view);
				if (scenario != null) scenario.close();
				scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
				waitIdle(5000);
				me.aap.fermata.ui.view.YoldaIdleClock.setNightMode(ctx(), "on");
				p.edit().putInt("idle_clock_min", 1).commit();
				me.aap.fermata.ui.view.YoldaIdleClock.expireForTest();
				if (!waitFor(8000, this::clockShown)) {
					fails.add(nm + ": saat gelmedi");
					continue;
				}
				android.os.SystemClock.sleep(1500);
				if (flip) {
					onMain(a -> me.aap.fermata.ui.view.YoldaIdleClock.tapNightForTest(a.findViewById(R.id.main_activity)));
					android.os.SystemClock.sleep(1200);
				}
				onMain(a -> me.aap.fermata.ui.view.YoldaIdleClock.wakeForTest(a.findViewById(R.id.main_activity)));
				android.os.SystemClock.sleep(1800);
				shot("uyan_" + view + (flip ? "_gunduz" : "_gece"));
				if (clockShown()) fails.add(nm + ": saat kapanmadı");
				String st = onMain(a -> {
					View b = a.getBody();
					float rail = (a.getYoldaRail() == null) ? 1f : a.getYoldaRail().getAlpha();
					return ((b.getVisibility() == View.VISIBLE) ? "" : "ana ekran gizli kaldı ") + ((b.getAlpha() > .95f) ? "" : "ana ekran saydam " + b.getAlpha())
							+ ((rail > .95f) ? "" : " sol sütun loş " + rail);
				});
				if (!st.isEmpty()) fails.add(nm + ": " + st);
				p.edit().putInt("idle_clock_min", 0).commit();
			}
		} finally {
			p.edit().putInt("idle_clock_min", 0).remove("idle_clock_night_mode").commit();
			shell("settings put global animator_duration_scale 0");
		}
		assertTrue("Saatten uyanma: " + fails, fails.isEmpty());
	}

	/** Navigasyon sayfasının ekrandaki hâli: yeri, haritanın yeri, camın kırptığı alan, saydamlık ve kayma. */
	private static String navState(MainActivityDelegate a) {
		if (!(a.getActiveFragment() instanceof NavFragment f) || (f.getView() == null)) return "navigasyon açık değil";
		View v = f.getView(), body = a.getBody(), frame = body.findViewById(R.id.frame_layout);
		android.graphics.Rect o = new android.graphics.Rect();
		StringBuilder b = new StringBuilder();
		for (View x : new View[]{body, frame, v, ((ViewGroup) v).getChildAt(0)}) {
			if (x == null) {
				b.append("yok ");
				continue;
			}
			x.getGlobalVisibleRect(o);
			b.append(o.toShortString()).append(x.isShown() ? "" : "gizli").append((x.getAlpha() > .98f) ? "" : ("saydam" + x.getAlpha()))
					.append(((x.getTranslationX() == 0) && (x.getTranslationY() == 0) && (x.getScaleX() == 1f)) ? "" : "kaymış").append(' ');
		}
		if ((frame != null) && frame.getClipToOutline()) {
			android.graphics.Outline ol = new android.graphics.Outline();
			frame.getOutlineProvider().getOutline(frame, ol);
			b.append("cam ").append(ol.getRect(o) ? o.toShortString() : "boş");
		}
		return b.append(a.getBody().isFrameMode() ? "" : " kip " + a.getBody().getMode()).toString();
	}

	/**
	 * Kullanıcı bildirimi (27 Ara): bekleme saatinden uyandırıp navigasyona dokununca sayfa yarım açıldı. Saat olmadan
	 * açılan sayfa ölçü alınır; uyandırdıktan hemen, az ve epey sonra, saat dururken ve TV oynarken aynı olmalı.
	 */
	@Test
	public void uyanincaNavigasyon() throws Exception {
		List<String> fails = new ArrayList<>();
		android.content.SharedPreferences p = prefs();
		try {
			shell("settings put global animator_duration_scale 1");
			for (String[] k : new String[][]{{"tek", "metal", ""}, {"pano", "liquid", ""}, {"tek", "liquid", "tv"}}) {
				carSize("859x396");
				me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), k[1]);
				setCarView(k[0]);
				if (scenario != null) scenario.close();
				scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
				waitIdle(5000);
				Runnable open = () -> onMain(a -> {
					me.aap.fermata.ui.view.YoldaOne.flowFrom(a.getYoldaRail(), 0);
					a.showFragment(R.id.yolda_nav_fragment);
					return null;
				});
				Runnable home = () -> onMain(a -> {
					a.showFragment(R.id.home_fragment);
					return null;
				});
				open.run();
				android.os.SystemClock.sleep(2500);
				String want = onMain(YoldaCarSimTest::navState);
				Log.i(TAG, "Navigasyon ölçüsü " + String.join(" ", k) + ": " + want);
				shot("uyan_nav_" + k[0] + "_" + k[1] + k[2] + "_olcu");
				home.run();
				android.os.SystemClock.sleep(2000);
				if (!k[2].isEmpty()) {
					me.aap.fermata.media.lib.MediaLib.PlayableItem tv = null;
					me.aap.utils.async.FutureSupplier<List<me.aap.fermata.media.lib.MediaLib.PlayableItem>> f = onMain(a -> a.getLib().getItem("TV")
							.then(root -> ((me.aap.fermata.media.lib.MediaLib.BrowsableItem) root).getPlayableChildren(true)));
					for (me.aap.fermata.media.lib.MediaLib.PlayableItem pi : f.get(null, 30, java.util.concurrent.TimeUnit.SECONDS))
						if ("TRT 1".equals(pi.getName())) tv = pi;
					me.aap.fermata.media.lib.MediaLib.PlayableItem ch = tv;
					if (ch != null) onMain(a -> {
						a.getBody().playItem(ch);
						return null;
					});
					waitFor(20_000, () -> onMain(a -> a.getMediaSessionCallback().isPlaying()));
					android.os.SystemClock.sleep(2500);
					onMain(a -> { // görüntü varken saat açılmaz: duraklatılır
						a.getMediaSessionCallback().onPause();
						a.getBody().setMode(me.aap.fermata.ui.view.BodyLayout.Mode.FRAME);
						return null;
					});
				}
				for (int wait : new int[]{-1, 0, 120, 450, 1500}) {
					String nm = String.join(" ", k) + ((wait < 0) ? " saat dururken" : (" uyandıktan " + wait + " ms sonra"));
					p.edit().putInt("idle_clock_min", 1).commit();
					me.aap.fermata.ui.view.YoldaIdleClock.expireForTest();
					if (!waitFor(9000, this::clockShown)) {
						fails.add(nm + ": saat gelmedi");
						p.edit().putInt("idle_clock_min", 0).commit();
						continue;
					}
					android.os.SystemClock.sleep(1600);
					if (wait >= 0) {
						onMain(a -> me.aap.fermata.ui.view.YoldaIdleClock.wakeForTest(a.findViewById(R.id.main_activity)));
						android.os.SystemClock.sleep(wait);
					}
					open.run();
					android.os.SystemClock.sleep(3000);
					String got = onMain(YoldaCarSimTest::navState);
					shot("uyan_nav_" + k[0] + "_" + k[1] + k[2] + "_" + wait);
					if (clockShown()) fails.add(nm + ": saat kapanmadı");
					if (!got.equals(want)) fails.add(nm + ": " + got + " (olması gereken " + want + ")");
					p.edit().putInt("idle_clock_min", 0).commit();
					home.run();
					android.os.SystemClock.sleep(2000);
				}
			}
		} finally {
			p.edit().putInt("idle_clock_min", 0).commit();
			shell("settings put global animator_duration_scale 0");
		}
		assertTrue("Uyanınca navigasyon: " + fails, fails.isEmpty());
	}

	/** Test kapağı: düz renk değil, gerçek kapak gibi ışıklı ve karanlık yerleri olan resim. */
	private static android.graphics.Bitmap testCover() {
		android.graphics.Bitmap bm = android.graphics.Bitmap.createBitmap(480, 480, android.graphics.Bitmap.Config.ARGB_8888);
		android.graphics.Canvas c = new android.graphics.Canvas(bm);
		android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
		p.setShader(new android.graphics.LinearGradient(0, 0, 480, 480, new int[]{0xFF1B1440, 0xFFB4452F, 0xFFF2B04A}, null, android.graphics.Shader.TileMode.CLAMP));
		c.drawRect(0, 0, 480, 480, p);
		p.setShader(null);
		p.setColor(0xCC160E2E);
		c.drawCircle(150, 330, 130, p);
		p.setColor(0xE6FFE7B0);
		c.drawCircle(340, 140, 62, p);
		return bm;
	}

	/** Kullanıcı isteği (27 Ara): "Şimdi çalıyor" ekranı baştan. Her görünümde sığar, yazı kesilmez, düğmeler 48 dp. */
	@Test
	public void simdiCaliyor() throws Exception {
		List<String> fails = new ArrayList<>();
		try {
			shell("settings put global animator_duration_scale 1");
			for (String[] k : new String[][]{{"859x396", "metal"}, {"800x480", "liquid"}, {"640x480", "lens"}, {"800x384", "classic"}, {"397x858", "metal"}}) {
				String nm = k[0] + "_" + k[1];
				boolean tall = k[0].startsWith("397");
				if (tall) {
					setMirroring(0); // dik ekran telefondur: araç kipinde oynatıcı çubuğu yok
					shell("wm size 592x1280");
					shell("wm density 239");
				} else carSize(k[0]);
				me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), k[1]);
				if (!tall) setCarView("tek");
				if (scenario != null) scenario.close();
				shell("settings put global animator_duration_scale 0"); // açılış ekranın durmasını bekler: akan ana sayfada yavaş emülatörde 12 dakika bitmedi
				scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(tall ? ActivityInfo.SCREEN_ORIENTATION_PORTRAIT : ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
				waitIdle(5000);
				shell("settings put global animator_duration_scale 1");
				for (int q = 0; q < 2; q++) {
					boolean queue = q == 1;
					onMain(a -> {
						me.aap.fermata.ui.view.YoldaArt.forTest(testCover(), true);
						if (!queue) me.aap.fermata.ui.view.YoldaNowPlaying.show(a);
						else me.aap.fermata.ui.view.YoldaNowPlaying.fillQueueForTest(a);
						return null;
					});
					android.os.SystemClock.sleep(2500);
					shot("calan_" + nm + (queue ? "_sirali" : ""));
					String why = onMain(a -> {
						ViewGroup g = a.findViewById(R.id.main_activity);
						for (int i = 0; i < g.getChildCount(); i++)
							if (g.getChildAt(i) instanceof me.aap.fermata.ui.view.YoldaNowPlaying n) return small(n);
						return "ekran açılmadı";
					});
					if (!why.isEmpty()) fails.add(nm + (queue ? " sıralı: " : ": ") + why);
				}
				onMain(a -> me.aap.fermata.ui.view.YoldaNowPlaying.hide(a));
				android.os.SystemClock.sleep(900);
				if (onMain(a -> a.getBody().getVisibility()) != View.VISIBLE) fails.add(nm + ": kapanınca sayfa gelmedi");
				if (tall) fails.addAll(uprightBar());
			}
		} finally {
			onMain(a -> {
				me.aap.fermata.ui.view.YoldaArt.forTest(null, false);
				return null;
			});
			shell("settings put global animator_duration_scale 0");
		}
		assertTrue("Şimdi çalıyor: " + fails, fails.isEmpty());
	}

	/** Dikeyde küçük oynatıcı: ekranın dibinde, iki yanı eşit; listenin son satırı çubuğun üstüne çıkabiliyor (27 Ara). */
	private List<String> uprightBar() {
		List<String> fails = new ArrayList<>();
		for (int page : new int[]{R.id.yolda_menu_fragment, R.id.yolda_music}) {
			onMain(a -> {
				a.showFragment(page);
				a.getControlPanel().setVisibility(View.VISIBLE);
				return null;
			});
			android.os.SystemClock.sleep(3000);
			onMain(a -> { // sayfa açılırken oturum "duruyor" bildirip çubuğu gizleyebiliyor: çalan yok, burada yalnız yeri denetlenir
				a.getControlPanel().setVisibility(View.VISIBLE);
				return null;
			});
			android.os.SystemClock.sleep(700);
			shot("cubuk_dikey_" + ((page == R.id.yolda_music) ? "muzik" : "menu"));
			String s = onMain(a -> {
				View bar = a.getControlPanel().getYoldaBar();
				if ((bar == null) || !bar.isShown()) return "çubuk görünmüyor (panel " + a.getControlPanel().getVisibility() + ", içeride " + a.getControlPanel().yoldaDockedNow()
						+ ", araç " + a.isCarActivity() + ", sayfa " + (a.getActiveFragmentId() == page) + ")";
				int[] p = new int[2];
				bar.getLocationOnScreen(p);
				android.util.DisplayMetrics m = new android.util.DisplayMetrics();
				((android.app.Activity) a.getContext()).getWindowManager().getDefaultDisplay().getRealMetrics(m);
				float d = m.density;
				int l = Math.round(p[0] / d), r = Math.round((m.widthPixels - p[0] - bar.getWidth()) / d);
				View host = a.findViewById(R.id.main_activity);
				int b = Math.round((host.getHeight() - host.getPaddingBottom() - p[1] - bar.getHeight()) / d);
				return ((Math.abs(l - r) <= 1) ? "" : "yanlar eşit değil " + l + "/" + r + " ") + ((b <= 24) || (page == R.id.yolda_music) ? "" : "altta boşluk " + b + " dp");
			});
			if (!s.isEmpty()) fails.add("dikey çubuk: " + s);
		}
		return fails;
	}

	/** Çalan yokken oynatıcı kartı son dinleneni adıyla gösterir, ▶ onu açar (yeniden açılışta ▶ hiçbir şey yapmıyordu, 27 Ara). */
	@Test
	public void bostaSonCalan() {
		List<String> fails = new ArrayList<>();
		Context c = ctx();
		me.aap.fermata.media.yt.YtMusic.Track tr = new me.aap.fermata.media.yt.YtMusic.Track("https://music.youtube.com/watch?v=dQw4w9WgXcQ", "Never Gonna Give You Up",
				"Rick Astley", "https://i.ytimg.com/vi/dQw4w9WgXcQ/hqdefault.jpg", 213);
		try {
			for (String[] k : new String[][]{{"tek", "metal"}, {"pano", "liquid"}, {"dash", "metal"}}) {
				String nm = k[0] + "_" + k[1];
				YoldaPlayHistory.clear(c);
				MusicFragment.addRecent(c, tr);
				YoldaPlayHistory.add(c, "ytm://" + tr.id(), tr.title(), "Müzik", null, 0, 213_000);
				me.aap.fermata.ui.view.YoldaNowPlaying.clearExpected();
				carSize("859x396");
				me.aap.fermata.ui.view.YoldaGlass.setStyle(c, k[1]);
				setCarView(k[0]);
				if (scenario != null) scenario.close();
				scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
				waitIdle(8000);
				shot("bosta_" + nm);
				if (onMain(a -> hasView(a.findViewById(R.id.main_activity), me.aap.fermata.ui.view.YoldaQualityPill.class))) fails.add(nm + ": video düğmeleri ana sayfanın üstünde");
				if (!onMain(a -> hasText(a.getBody(), tr.title()))) fails.add(nm + ": son dinlenen kartta yazmıyor");
				String why = onMain(a -> {
					View p = byDesc(a.getBody(), "Oynat / duraklat");
					if (p == null) return "▶ yok";
					p.performClick();
					return "";
				});
				if (!why.isEmpty()) fails.add(nm + ": " + why);
				else if (!waitFor(12000, () -> onMain(a -> me.aap.fermata.ui.view.YoldaNowPlaying.isShown(a) || a.getMediaSessionCallback().isPlaying()
						|| YoldaMusicPlayer.webPlaying() || YoldaMusicPlayer.opening()))) fails.add(nm + ": ▶ son şarkıyı açmadı"); // test ağında YouTube videoyu vermiyor
				onMain(a -> {
					a.yoldaClosePlayer();
					return null;
				});
			}
		} finally {
			me.aap.fermata.ui.view.YoldaNowPlaying.clearExpected();
			YoldaPlayHistory.clear(c);
		}
		assertTrue("Boşta son çalan: " + fails, fails.isEmpty());
	}

	/**
	 * Sayfada iki video varken (şarkı durgun, reklam ayrı videoda sesli) reklam "çalan" sayılır, duraklatılınca yine o
	 * bulunur; reklam bitince şarkıya dönülür.
	 */
	@Test
	public void sayfadaCalanVideo() {
		android.webkit.WebView[] w = new android.webkit.WebView[1];
		java.util.concurrent.CountDownLatch ready = new java.util.concurrent.CountDownLatch(1);
		androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
			w[0] = new android.webkit.WebView(ctx());
			w[0].getSettings().setJavaScriptEnabled(true);
			w[0].setWebViewClient(new android.webkit.WebViewClient() {
				@Override
				public void onPageFinished(android.webkit.WebView v, String url) {
					ready.countDown();
				}
			});
			w[0].loadDataWithBaseURL("https://example.invalid/", "<div id='p' class='ad-showing'><video id='sarki'></video><video id='reklam'></video></div>"
					+ "<script>function set(id,p){var e=document.getElementById(id);Object.defineProperty(e,'paused',{value:p,configurable:true});}"
					+ "set('sarki',true);set('reklam',false);</script>", "text/html", "utf-8", null);
		});
		try {
			assertTrue("sayfa yüklenmedi", ready.await(20, java.util.concurrent.TimeUnit.SECONDS));
			String pick = "(function(){" + YoldaMusicPlayer.PICK_JS + "return v?v.id:'yok';})()";
			assertEquals("reklam çalıyor", "\"reklam\"", eval(w[0], pick));
			assertEquals("reklam duraklatıldı", "\"reklam\"", eval(w[0], "set('reklam',true);" + pick));
			assertEquals("reklam bitti", "\"sarki\"", eval(w[0], "document.getElementById('p').className='';" + pick));
			assertEquals("şarkı çalıyor", "\"sarki\"", eval(w[0], "set('sarki',false);" + pick));
		} catch (InterruptedException ex) {
			throw new AssertionError(ex);
		} finally {
			androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().runOnMainSync(w[0]::destroy);
		}
	}

	private static String eval(android.webkit.WebView w, String js) throws InterruptedException {
		String[] r = {null};
		java.util.concurrent.CountDownLatch l = new java.util.concurrent.CountDownLatch(1);
		androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> w.evaluateJavascript(js, x -> {
			r[0] = x;
			l.countDown();
		}));
		assertTrue("sayfa yanıt vermedi", l.await(10, java.util.concurrent.TimeUnit.SECONDS));
		return r[0];
	}

	/**
	 * ✕ ile kapatılan müzik geri gelmez: sayfa daha yüklenirken ve şarkıdan önceki reklam çalarken kapatılıp ekran yeniden
	 * kuruluyor. Önceden şarkı kendiliğinden yeniden başlıyordu (emülatör günlüğü, 27 Ara).
	 */
	@Test
	public void kapatilanMuzikGeriGelmez() {
		List<String> fails = new ArrayList<>();
		me.aap.fermata.media.yt.YtMusic.Track tr = new me.aap.fermata.media.yt.YtMusic.Track("https://music.youtube.com/watch?v=dQw4w9WgXcQ", "Never Gonna Give You Up",
				"Rick Astley", "https://i.ytimg.com/vi/dQw4w9WgXcQ/hqdefault.jpg", 213);
		carSize("859x396");
		setCarView("tek");
		for (int wait : new int[]{700, 6500}) {
			String nm = wait + " ms sonra ✕";
			if (scenario != null) scenario.close();
			scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
			YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
			waitIdle(5000);
			onMain(a -> {
				MusicFragment.playTracks(a, List.of(tr), 0);
				return null;
			});
			android.os.SystemClock.sleep(wait);
			onMain(a -> {
				a.yoldaClosePlayer();
				return null;
			});
			if (waitFor(12_000, YoldaCarSimTest.this::musicKeepsOn)) fails.add(nm + ": müzik geri geldi");
			scenario.close();
			scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
			YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
			waitIdle(4000);
			if (waitFor(15_000, YoldaCarSimTest.this::musicKeepsOn))
				fails.add(nm + ": ekran yeniden kurulunca müzik kendi başladı");
		}
		assertTrue("Kapatılan müzik: " + fails, fails.isEmpty());
	}

	/** Müzik çalıyor ve birkaç saniye sonra da sürüyor (sayfanın bir anlık başlaması sayılmaz). */
	private boolean musicKeepsOn() {
		for (int i = 0; i < 2; i++) {
			if (!onMain(a -> a.getMediaSessionCallback().isPlaying() || YoldaMusicPlayer.webPlaying())) return false;
			if (i == 0) android.os.SystemClock.sleep(3000);
		}
		return true;
	}

	/** Yeni kurulumda sonradan gelen kartlar destenin başına ekleniyor: sınanan kartlar ilk sayfalarda dursun. */
	private static boolean hasView(View v, Class<?> k) {
		if (k.isInstance(v) && v.isShown()) return true;
		if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) if (hasView(g.getChildAt(i), k)) return true;
		return false;
	}

	/** Manzaralı kartlar (28 Ara): radar yaklaşırken yol, namazda günün göğü, yakıtta istasyon; yazı kesilmez, düğmeler büyük. */
	@Test
	public void manzaraKartlari() {
		List<String> fails = new ArrayList<>();
		android.content.SharedPreferences sp = prefs();
		String deck = sp.getString(YoldaDeckFragment.PREF_DECK, null), look = me.aap.fermata.ui.view.YoldaGlass.style(ctx());
		try {
			String[] types = {YoldaDeck.RADAR, YoldaDeck.PRAYER, YoldaDeck.FUEL};
			YoldaDeck d = new YoldaDeck();
			List<YoldaDeck.Card> l = new ArrayList<>();
			for (String t : types) l.add(YoldaDeck.builtIn(t));
			d.setOrder(l);
			onlyTheseCards();
			sp.edit().putString(YoldaDeckFragment.PREF_DECK, d.encode()).commit();
			for (String[] k : new String[][]{{"859x396", "metal"}, {"800x480", "liquid"}, {"800x384", "classic"}, {"640x480", "lens"}}) {
				String nm = "manzara_" + k[0] + "_" + k[1];
				carSize(k[0]);
				me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), k[1]);
				setCarView("deck");
				if (scenario != null) scenario.close();
				scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
				waitIdle(3000);
				onMain(a -> { // deste kaldığı kartta açılıyor
					((YoldaDeckFragment) a.getActiveFragment()).scrollToCard(0);
					return null;
				});
				waitIdle(800);
				for (int m : new int[]{900, 180}) {
					onMain(a -> {
						YoldaRadar.ahead = new YoldaRadarCore.Ahead(new YoldaRadarCore.Cam(1, 41, 29, 50, 0, 'r'), m);
						((YoldaDeckFragment) a.getActiveFragment()).radarChangedForTest();
						return null;
					});
					android.os.SystemClock.sleep(1200);
					shot(nm + "_0radar" + m);
				}
				for (int page = 0; page < 3; page++) {
					if (page > 0) {
						int pg = page;
						onMain(a -> {
							List<View> in = new ArrayList<>();
							collectAll(a.getBody(), in);
							for (View x : in) if ((x instanceof androidx.recyclerview.widget.RecyclerView r) && r.isShown() && (r.getHeight() > 200)) r.smoothScrollToPosition(pg);
							return null;
						});
						android.os.SystemClock.sleep(2500);
						shot(nm + "_" + page + types[page]);
					}
					String why = onMain(a -> cutText(a.getBody()) + small(a.getBody()));
					if (!why.isEmpty()) fails.add(nm + "/" + types[page] + ": " + why);
					if ((page == 0) && !k[0].startsWith("640") && !onMain(a -> hasView(a.getBody(), me.aap.fermata.ui.view.YoldaScenery.class))) fails.add(nm + ": radar kartında yol yok");
				}
				YoldaRadar.ahead = null;
			}
		} finally {
			YoldaRadar.ahead = null;
			sp.edit().putString(YoldaDeckFragment.PREF_DECK, deck).commit();
			me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), look);
		}
		assertTrue(String.join("\n", fails), fails.isEmpty());
	}

	/** Hava (metalde gök), spor (stadyum) ve deprem (harita) kartları: yazı kesilmez, düğmeler büyük, sahne kurulur. */
	@Test
	public void manzaraKartlari2() {
		List<String> fails = new ArrayList<>();
		android.content.SharedPreferences sp = prefs(), ss = ctx().getSharedPreferences("yolda_sports", android.content.Context.MODE_PRIVATE);
		String deck = sp.getString(YoldaDeckFragment.PREF_DECK, null), look = me.aap.fermata.ui.view.YoldaGlass.style(ctx());
		String past = ss.getString("past", null), next = ss.getString("next", null);
		long at = ss.getLong("at", 0);
		List<YoldaQuake.Quake> qs = YoldaQuake.cached();
		double la = YoldaRadar.lat, lo = YoldaRadar.lon;
		boolean gps = YoldaRadar.ignoreGps;
		try {
			YoldaRadar.ignoreGps = true;
			String[] types = {YoldaDeck.WEATHER, YoldaDeck.SPORTS, YoldaDeck.QUAKE};
			YoldaDeck d = new YoldaDeck();
			List<YoldaDeck.Card> l = new ArrayList<>();
			for (String t : types) l.add(YoldaDeck.builtIn(t));
			d.setOrder(l);
			onlyTheseCards();
			sp.edit().putString(YoldaDeckFragment.PREF_DECK, d.encode()).commit();
			ss.edit().putString("past", "{\"events\":[{\"strHomeTeam\":\"Trabzonspor\",\"strAwayTeam\":\"Fatih Karagümrük\",\"intHomeScore\":\"3\",\"intAwayScore\":\"1\",\"dateEvent\":\"2026-12-21\"}]}")
					.putString("next", "{\"events\":[{\"strHomeTeam\":\"Gaziantep\",\"strAwayTeam\":\"Galatasaray\",\"dateEvent\":\"2027-01-15\",\"strTime\":\"17:00:00\"}]}")
					.putLong("at", System.currentTimeMillis()).commit();
			int[] codes = {0, 2, 63, 75, 95, 45};
			int turn = 0;
			for (String[] k : new String[][]{{"859x396", "metal"}, {"800x480", "liquid"}, {"800x384", "metal"}, {"800x384", "classic"}, {"640x480", "lens"}}) {
				String nm = "manzara2_" + k[0] + "_" + k[1];
				carSize(k[0]);
				me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), k[1]);
				setCarView("deck");
				if (scenario != null) scenario.close();
				scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
				waitIdle(3000);
				onMain(a -> {
					((YoldaDeckFragment) a.getActiveFragment()).scrollToCard(0);
					return null;
				});
				waitIdle(800);
				for (int j = 0; j < (("metal".equals(k[1])) ? 3 : 1); j++) { // metalde havanın üç hali
					int code = codes[turn++ % codes.length];
					YoldaWeather.nightForTest = (turn % 2) == 0; // gündüz ve gece
					onMain(a -> {
						YoldaRadar.lat = 41.01;
						YoldaRadar.lon = 28.98;
						YoldaQuake.setForTest(List.of(new YoldaQuake.Quake("deneme", 4.6, 40.12, 27.90, 11, System.currentTimeMillis() - 5 * 60_000L, "Marmara Denizi", 134)));
						List<YoldaWeather.Hour> hs = new ArrayList<>();
						for (int i = 0; i < 8; i++) hs.add(new YoldaWeather.Hour(String.format(java.util.Locale.ROOT, "%02d:00", 10 + i), 14 - i, code));
						((YoldaDeckFragment) a.getActiveFragment()).sceneryForTest(new YoldaWeather.Now(14, code, 9, "Kadıköy", hs));
						return null;
					});
					android.os.SystemClock.sleep(2500);
					shot(nm + "_0weather" + code);
				}
				for (int page = 0; page < 3; page++) {
					if (page > 0) {
						int pg = page;
						onMain(a -> {
							List<View> in = new ArrayList<>();
							collectAll(a.getBody(), in);
							for (View x : in) if ((x instanceof androidx.recyclerview.widget.RecyclerView r) && r.isShown() && (r.getHeight() > 200)) r.smoothScrollToPosition(pg);
							return null;
						});
						android.os.SystemClock.sleep((page == 2) ? 6000 : 2500); // harita karoları insin
						shot(nm + "_" + page + types[page]);
					}
					String why = onMain(a -> cutText(a.getBody()) + small(a.getBody()));
					if (!why.isEmpty()) fails.add(nm + "/" + types[page] + ": " + why);
					if ((page == 1) && !onMain(a -> hasView(a.getBody(), me.aap.fermata.ui.view.YoldaScenery.class))) fails.add(nm + ": spor kartında stadyum yok");
					if ((page == 2) && !onMain(a -> hasView(a.getBody(), YoldaCardMap.class))) fails.add(nm + ": deprem kartında harita yok");
				}
			}
		} finally {
			YoldaRadar.lat = la;
			YoldaRadar.lon = lo;
			YoldaRadar.ignoreGps = gps;
			YoldaWeather.nightForTest = null;
			YoldaQuake.setForTest(qs);
			ss.edit().putString("past", past).putString("next", next).putLong("at", at).commit();
			sp.edit().putString(YoldaDeckFragment.PREF_DECK, deck).commit();
			me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), look);
		}
		assertTrue(String.join("\n", fails), fails.isEmpty());
	}

	private static void onlyTheseCards() {
		android.content.SharedPreferences.Editor e = prefs().edit().putBoolean("deck_has_mirror", true).putBoolean("deck_has_nav", true);
		for (String t : YoldaDeckFragment.LATE) e.putBoolean("deck_has_" + t, true);
		e.commit();
	}

	private static boolean hasText(View v, String s) {
		if ((v instanceof android.widget.TextView t) && t.isShown() && s.contentEquals(t.getText())) return true;
		if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) if (hasText(g.getChildAt(i), s)) return true;
		return false;
	}

	/** Yeni sesli asistan ve uyarı görünümü (26 Ara): araçta ve telefonda ekrana sığar, sol sütunu örtmez, sayfa geri gelir. */
	@Test
	public void asistanVeUyari() {
		List<String> fails = new ArrayList<>();
		boolean gps = YoldaRadar.ignoreGps;
		try {
			shell("settings put global animator_duration_scale 1");
			YoldaRadar.ignoreGps = true;
			for (String[] k : new String[][]{{"800x384", "metal"}, {"870x402", "liquid"}, {"640x480", "lens"}, {"800x384", "classic"}, {"360x740", "metal"}}) {
				String nm = k[0] + "_" + k[1];
				boolean tall = k[0].startsWith("360");
				if (tall) {
					shell("wm size 720x1480");
					shell("wm density 320");
				} else carSize(k[0]);
				me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), k[1]);
				if (!tall) setCarView("tek");
				if (scenario != null) scenario.close();
				scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(tall ? ActivityInfo.SCREEN_ORIENTATION_PORTRAIT : ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
				waitIdle(6000);
				// uyarı: uzakta turuncu ve canlı, yakında kırmızı, geçince yeşil; mesafesiz cümle
				alertShot(nm, "uzak", new YoldaRadarCore.Ahead(new YoldaRadarCore.Cam(7, 41, 29, 70, 0, 'r'), 420), 96, "500 metre sonra radar, hız sınırı 70", false, 'r', fails);
				alertShot(nm, "yakin", new YoldaRadarCore.Ahead(new YoldaRadarCore.Cam(7, 41, 29, 70, 0, 'r'), 90), 68, "Dikkat, radar, hız sınırı 70", true, 'r', fails);
				YoldaRadar.ahead = null;
				android.os.SystemClock.sleep(900);
				shot("uyari_" + nm + "_gecti");
				if (!waitFor(6000, () -> !onMain(me.aap.fermata.ui.view.YoldaAlertOverlay::isShown))) fails.add(nm + ": radar geçilince uyarı kapanmadı");
				alertShot(nm, "yazi", null, 50, "2 saattir ara vermeden sürüyorsun. Bir mola iyi gelir", false, 'f', fails);
				alertShot(nm, "koridor", null, 80, "Ortalama hız denetimi başladı, sınır 82. Yaklaşık 12 kilometre sürüyor", false, 'a', fails);
				onMain(a -> {
					if (alertView(a) != null) alertView(a).dismiss(); // yavaş öykünücüde süresi dolup kendiliğinden kapanmış olabilir
					return null;
				});
				android.os.SystemClock.sleep(700);
				// asistan: dinliyor, sonuç, yanıt kartı
				me.aap.fermata.ui.view.VoiceGlowView[] g = new me.aap.fermata.ui.view.VoiceGlowView[1];
				android.widget.TextView said = onMain(a -> new android.widget.TextView(a.getContext()));
				onMain(a -> {
					g[0] = new me.aap.fermata.ui.view.VoiceGlowView(a.getContext(), me.aap.fermata.ui.view.YoldaStyle.current(a.getContext()), said,
							java.util.List.of("Eve götür", "Benzin nerede ucuz?", "Sesi kıs", "Hava nasıl?"));
					a.addVoicePanel((androidx.constraintlayout.widget.ConstraintLayout) a.findViewById(R.id.main_activity), g[0]);
					said.setText("Eve ne kadar");
					g[0].setLevel(.9f);
					return null;
				});
				android.os.SystemClock.sleep(900);
				shot("asistan_" + nm + "_dinliyor");
				int white = brightIn(onMain(a -> { // söylenen söz gerçekten görünüyor mu (saydam kalıyordu)
					android.graphics.Rect r = new android.graphics.Rect();
					said.getGlobalVisibleRect(r);
					return r;
				}));
				if (white < 60) fails.add(nm + " asistan: söylenen söz görünmüyor " + white);
				String why = onMain(a -> inside(g[0].pill, a.getYoldaRail()));
				if (!why.isEmpty()) fails.add(nm + " asistan: " + why);
				onMain(a -> {
					g[0].showResult("Eve yol tarifi başlatılıyor");
					return null;
				});
				android.os.SystemClock.sleep(1100);
				shot("asistan_" + nm + "_sonuc");
				onMain(a -> {
					g[0].leave(() -> ((ViewGroup) g[0].getParent()).removeView(g[0]));
					return null;
				});
				android.os.SystemClock.sleep(900);
				if (onMain(a -> a.getBody().getAlpha()) < 1f) fails.add(nm + ": asistan kapandı, sayfa geri gelmedi");
				onMain(a -> {
					me.aap.fermata.ui.view.YoldaAnswerCard.show(a, "Eve ne kadar sürer?", null);
					me.aap.fermata.ui.view.YoldaAnswerCard.show(a, null, "Trafik açık, 24 dakikada evdesin. Yolda iki radar var, Kızıltoprak'ta hafif yağmur başlıyor.");
					return null;
				});
				android.os.SystemClock.sleep(900);
				shot("asistan_" + nm + "_yanit");
				if (onMain(a -> a.getBody().getAlpha()) > .05f) fails.add(nm + ": yanıtın arkasında sayfa görünüyor");
				onMain(a -> {
					me.aap.fermata.ui.view.YoldaAnswerCard.hide(a);
					return null;
				});
				android.os.SystemClock.sleep(900);
				if (onMain(a -> a.getBody().getAlpha()) < 1f) fails.add(nm + ": yanıt kapandı, sayfa geri gelmedi");
			}
		} finally {
			YoldaRadar.ahead = null;
			YoldaRadar.speed = -1;
			YoldaRadar.ignoreGps = gps;
			shell("settings put global animator_duration_scale 0");
			shell("wm size reset");
			shell("wm density reset");
		}
		assertTrue(String.join(" | ", fails), fails.isEmpty());
	}

	/** Kullanıcı isteği (26 Ara): bütün kartlar canlı. Verili kartlar gerçek göstergesini her görünümde çizer, yazılar kesilmez. */
	@Test
	public void canliKartlar() {
		List<String> fails = new ArrayList<>();
		String[] types = {YoldaDeck.WEATHER, YoldaDeck.TRAFFIC, YoldaDeck.RADAR, YoldaDeck.PRAYER, YoldaDeck.PARK, YoldaDeck.TRIPS, YoldaDeck.FUEL, YoldaDeck.FX,
				YoldaDeck.CALENDAR, YoldaDeck.STATUS, YoldaDeck.QUAKE, YoldaDeck.CARCARE, YoldaDeck.SPORTS, YoldaDeck.EQ, YoldaDeck.NOTES, YoldaDeck.RESUME};
		java.util.Map<String, me.aap.fermata.ui.view.YoldaLive.Data> m = new java.util.HashMap<>();
		m.put(YoldaDeck.WEATHER, new me.aap.fermata.ui.view.YoldaLive.Data(1, new float[]{11, 13, 15, 16, 14, 12, 10, 9}, 0, 0, "11°|13°|15°|16°|14°|12°|10°|9°"));
		m.put(YoldaDeck.TRAFFIC, YoldaLiveData.traffic(new YoldaTraffic.Eta(31, 18, 7, true), new YoldaTraffic.Eta(22, 12, 0, true)));
		m.put(YoldaDeck.RADAR, new me.aap.fermata.ui.view.YoldaLive.Data(6, new float[]{12, .3f, 310, .6f, 95, .8f, 200, .5f}));
		m.put(YoldaDeck.PRAYER, YoldaLiveData.prayer(List.of(new YoldaInfo.Prayer("İmsak", "06:49"), new YoldaInfo.Prayer("Güneş", "08:20"), new YoldaInfo.Prayer("Öğle", "13:09"),
				new YoldaInfo.Prayer("İkindi", "15:28"), new YoldaInfo.Prayer("Akşam", "17:48"), new YoldaInfo.Prayer("Yatsı", "19:13")), 14 * 60));
		m.put(YoldaDeck.PARK, new me.aap.fermata.ui.view.YoldaLive.Data(5, new float[]{48, .9f}));
		m.put(YoldaDeck.TRIPS, new me.aap.fermata.ui.view.YoldaLive.Data(2, new float[]{42, 18, 66, 0, 31, 54, 0}, 5, 0, "Pt|Sa|Ça|Pe|Cu|Ct|Pz"));
		m.put(YoldaDeck.FUEL, new me.aap.fermata.ui.view.YoldaLive.Data(2, new float[]{53.4f, 55.1f, 28.2f}, 0, 0, "B|M|L"));
		m.put(YoldaDeck.FX, YoldaLiveData.fxLine("20261220:42.71,20261221:42.75,20261222:42.73,20261223:42.80,20261224:42.86,20261225:42.84,20261226:42.93"));
		m.put(YoldaDeck.CALENDAR, new me.aap.fermata.ui.view.YoldaLive.Data(10, new float[]{.12f, .2f, .45f, .62f}));
		m.put(YoldaDeck.STATUS, YoldaLiveData.battery(new int[]{78, 0}));
		m.put(YoldaDeck.QUAKE, new me.aap.fermata.ui.view.YoldaLive.Data(7, new float[]{2.1f, 3.4f, 2.6f, 4.2f}, -1, 0xFFFBBF24, ""));
		m.put(YoldaDeck.CARCARE, YoldaLiveData.careRing(23));
		m.put(YoldaDeck.SPORTS, new me.aap.fermata.ui.view.YoldaLive.Data(11, new float[]{1, 0, 1, -1, 1}));
		m.put(YoldaDeck.EQ, YoldaLiveData.eq(new int[]{6, 3, -1, 2, 5}));
		m.put(YoldaDeck.NOTES, new me.aap.fermata.ui.view.YoldaLive.Data(3, new float[]{.4f}, -1, 0, "24"));
		m.put(YoldaDeck.RESUME, new me.aap.fermata.ui.view.YoldaLive.Data(3, new float[]{.43f}, -1, 0, "%43"));
		String deck = prefs().getString(YoldaDeckFragment.PREF_DECK, null), order = prefs().getString("phone_order", null);
		int size = prefs().getInt(YoldaDeckFragment.PREF_PANO_SIZE, 1);
		try {
			YoldaDeck d = new YoldaDeck();
			List<YoldaDeck.Card> l = new ArrayList<>();
			for (String t : types) l.add(YoldaDeck.builtIn(t));
			d.setOrder(l);
			org.json.JSONArray keys = new org.json.JSONArray(java.util.Arrays.asList(types));
			onlyTheseCards();
			prefs().edit().putString(YoldaDeckFragment.PREF_DECK, d.encode()).putString("phone_order", keys.toString()).commit();
			YoldaLiveData.forTest = m;
			shell("settings put global animator_duration_scale 1");
			me.aap.fermata.ui.view.YoldaSky.forced = me.aap.fermata.ui.view.YoldaSky.NONE;
			for (String[] k : new String[][]{{"800x384", "metal", "pano", "0"}, {"870x402", "metal", "pano", "1"}, {"870x402", "metal", "tek", "2"}, {"800x384", "liquid", "tek", "1"},
					{"800x384", "liquid", "pano", "1"}, {"800x384", "classic", "dash", "1"}, {"870x402", "metal", "deck", "1"}}) {
				String nm = k[2] + k[3] + "_" + k[0] + "_" + k[1];
				carSize(k[0]);
				prefs().edit().putInt(YoldaDeckFragment.PREF_PANO_SIZE, Integer.parseInt(k[3])).commit();
				me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), k[1]);
				setCarView(k[2]);
				if (scenario != null) scenario.close();
				scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
				waitIdle(6000);
				for (int page = 0; page < (k[2].equals("deck") ? 4 : 3); page++) {
					android.os.SystemClock.sleep(1800); // açılış canlandırması bitsin
					shot("canli_" + nm + "_" + page);
					String why = onMain(a -> cutText(a.getBody()));
					if (!why.isEmpty()) fails.add(nm + "/" + page + ": " + why);
					int pg = page;
					onMain(a -> {
						List<View> in = new ArrayList<>();
						collectAll(a.getBody(), in);
						View best = null; // kartların kaydığı alan: en büyüğü
						for (View v : in) {
							if (!((v instanceof android.widget.ScrollView) || (v instanceof androidx.core.widget.NestedScrollView) || (v instanceof androidx.recyclerview.widget.RecyclerView)) || !v.isShown()) continue;
							if ((best == null) || (v.getWidth() * v.getHeight() > best.getWidth() * best.getHeight())) best = v;
						}
						if (best instanceof androidx.recyclerview.widget.RecyclerView r) r.scrollToPosition(pg * 2 + 2);
						else if (best != null) best.scrollBy(0, best.getHeight() - 20);
						return null;
					});
				}
			}
		} catch (Exception ex) {
			throw new RuntimeException(ex);
		} finally {
			YoldaLiveData.forTest = null;
			prefs().edit().putString(YoldaDeckFragment.PREF_DECK, deck).putString("phone_order", order).putInt(YoldaDeckFragment.PREF_PANO_SIZE, size).commit();
			shell("settings put global animator_duration_scale 0");
			me.aap.fermata.ui.view.YoldaSky.forced = -1;
			me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), me.aap.fermata.ui.view.YoldaGlass.CLASSIC);
		}
		assertTrue("Canlı kartlar: " + fails, fails.isEmpty());
	}

	private static android.widget.EditText firstEdit(View v) {
		if (v instanceof android.widget.EditText e) return e;
		if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) {
			android.widget.EditText r = firstEdit(g.getChildAt(i));
			if (r != null) return r;
		}
		return null;
	}

	private static View byText(View v, String s) {
		if (!v.isShown()) return null;
		if ((v instanceof TextView t) && s.contentEquals(t.getText())) return v;
		if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) {
			View r = byText(g.getChildAt(i), s);
			if (r != null) return r;
		}
		return null;
	}

	/** İki duraklı yolculuk: durak paneli, yazınca öneriler, haritadan seçme; ikinci durağa sırayla geçilir. */
	private void stopPanel(String nm, YoldaRoute.Plan two, YoldaRoute.Plan p, List<String> fails) {
		onMain(a -> {
			YoldaGuide.start(a.getContext(), two, "Ev");
			YoldaGuide.feed(a.getContext(), YoldaRoute.at(p, 903)[0], YoldaRoute.at(p, 903)[1], 14, -1);
			nav(a).alongForTest(List.of());
			return null;
		});
		android.os.SystemClock.sleep(1500);
		navShot(nm + "_4durakpanel", "DRIVE", fails);
		if (!onMain(a -> byDesc(nav(a).overForTest(), "Shell: durağı kaldır") != null)) fails.add(nm + ": eklenen durak panelde yok");
		if (!onMain(a -> YoldaGuide.tell("stop")).contains("ıradaki")) fails.add(nm + ": sonraki durak söylenmedi: " + onMain(a -> YoldaGuide.tell("stop")));
		if ((YoldaGuide.pendings().size() > 1) != onMain(a -> byText(nav(a).overForTest(), "En kısa sıraya diz") != null)) fails.add(nm + ": durakları sıralama satırı, " + YoldaGuide.pendings().size() + " durak");
		onMain(a -> {
			nav(a).typeForTest("Kadı");
			return null;
		});
		android.os.SystemClock.sleep(700);
		if (!onMain(a -> byDesc(nav(a).overForTest(), "Kadıköy Rıhtım, Son gidilen") != null)) fails.add(nm + ": durak yazınca öneri gelmedi");
		shot(nm + "_4durakyaz");
		onMain(a -> {
			a.yoldaBack(); // yazılan silinir, panel kalır
			return null;
		});
		android.os.SystemClock.sleep(300);
		if (!onMain(a -> {
			View v = byText(nav(a).overForTest(), "Haritadan seç");
			while ((v != null) && !v.isClickable()) v = (View) v.getParent();
			return (v != null) && v.performClick();
		})) fails.add(nm + ": Haritadan seç yok");
		android.os.SystemClock.sleep(1600);
		navShot(nm + "_4duraksec", "DRIVE", fails);
		onMain(a -> { // haritanın boş yerine dokun
			View m = nav(a).mapForTest();
			boolean tall = m.getHeight() > m.getWidth();
			float x = m.getWidth() * (tall ? .5f : .3f), y = m.getHeight() * (tall ? .45f : .7f);
			long t = android.os.SystemClock.uptimeMillis();
			for (int act : new int[]{android.view.MotionEvent.ACTION_DOWN, android.view.MotionEvent.ACTION_UP}) {
				android.view.MotionEvent e = android.view.MotionEvent.obtain(t, t + 40, act, x, y, 0);
				m.dispatchTouchEvent(e);
				e.recycle();
			}
			return null;
		});
		android.os.SystemClock.sleep(2500);
		if (onMain(a -> nav(a).pickedForTest()).isEmpty()) fails.add(nm + ": dokunulan yer seçilmedi");
		navShot(nm + "_4duraksecildi", "DRIVE", fails);
		String why = onMain(a -> {
			View b = byText(nav(a).overForTest(), "Durak ekle");
			if (b == null) return "seçilen yerde Durak ekle düğmesi yok";
			b.performClick();
			if (!"kapalı".equals(nav(a).pickedForTest())) return "seçme kapanmadı";
			if (!YoldaGuide.looking()) return "seçilen durak için yol sorulmadı";
			YoldaGuide.start(a.getContext(), two, "Ev"); // ağ yanıtı sınamaya karışmasın
			double[] q = YoldaRoute.at(two, 2392), r = YoldaRoute.at(two, 4592);
			YoldaGuide.feed(a.getContext(), YoldaRoute.at(two, 2300)[0], YoldaRoute.at(two, 2300)[1], 14, -1);
			YoldaGuide.feed(a.getContext(), q[0], q[1], 2, -1);
			if ((YoldaGuide.pending() == null) || !YoldaGuide.pending().name().startsWith("Üsküdar")) return "ilk duraktan sonra ikincisi sıraya girmedi";
			YoldaGuide.feed(a.getContext(), r[0], r[1], 2, -1);
			if (YoldaGuide.pending() != null) return "ikinci durakta bitmedi";
			if (!YoldaGuide.active()) return "ikinci durakta tarif kesildi";
			YoldaGuide.start(a.getContext(), p, "Ev");
			YoldaGuide.feed(a.getContext(), YoldaRoute.at(p, 904)[0], YoldaRoute.at(p, 904)[1], 14, -1);
			return "";
		});
		if (!why.isEmpty()) fails.add(nm + ": " + why);
	}

	/** Sol sütun gizlenince (tam ekran) hız ve sınır haritaya geçer; sütun dönünce kalkar. Dikey telefonda hep haritada. */
	private void speedCheck(String nm, boolean tall, YoldaRoute.Plan p, List<String> fails) {
		NavFragment.speedForTest = new int[]{92, 70, 0};
		try {
			onMain(a -> {
				a.setYoldaAreaFull(!tall);
				return null;
			});
			android.os.SystemClock.sleep(1500);
			onMain(a -> {
				YoldaGuide.feed(a.getContext(), YoldaRoute.at(p, 898)[0], YoldaRoute.at(p, 898)[1], 14, -1);
				return null;
			});
			android.os.SystemClock.sleep(900);
			YoldaLimits.Drop low = new YoldaLimits.Drop(1040, 50, YoldaRoute.at(p, 1040)[0], YoldaRoute.at(p, 1040)[1]);
			onMain(a -> { // sınırın düştüğü yerin levhası
				YoldaLimits.pin(low);
				nav(a).mapForTest().invalidate();
				return null;
			});
			android.os.SystemClock.sleep(600);
			navShot(nm + "_4tamekran", "DRIVE", fails);
			if (YoldaLimits.next() != low) fails.add(nm + ": sınır levhası kayboldu");
			if (!onMain(a -> byDesc(nav(a).overForTest(), "Hız 92, sınır 70") != null)) fails.add(nm + ": tam ekranda hız sınırı yok");
			NavFragment.avgForTest = new int[]{96, 70}; // ortalama hız denetimi: ortalama hızın yanında
			onMain(a -> {
				YoldaGuide.feed(a.getContext(), YoldaRoute.at(p, 898.5)[0], YoldaRoute.at(p, 898.5)[1], 14, -1);
				return null;
			});
			android.os.SystemClock.sleep(900);
			navShot(nm + "_4ortalama", "DRIVE", fails);
			if (!onMain(a -> byDesc(nav(a).overForTest(), "Hız 92, sınır 70, ortalama 96") != null)) fails.add(nm + ": denetimde ortalama yok");
			NavFragment.avgForTest = null;
			if (tall) return;
			onMain(a -> {
				a.setYoldaAreaFull(false);
				return null;
			});
			android.os.SystemClock.sleep(1500);
			onMain(a -> {
				YoldaGuide.feed(a.getContext(), YoldaRoute.at(p, 899)[0], YoldaRoute.at(p, 899)[1], 14, -1);
				return null;
			});
			if (onMain(a -> byDesc(nav(a).overForTest(), "Hız 92, sınır 70") != null)) fails.add(nm + ": sütun varken hız iki yerde");
		} finally {
			NavFragment.speedForTest = null;
			NavFragment.avgForTest = null;
			YoldaLimits.pin(null);
		}
	}

	/** Yolun ortasına yakınlaşınca çizgi görünür ve ekran kartına sığar. */
	/**
	 * Tünel: konum kesilince araç yolda ilerlemeyi sürdürür, sıradaki dönüşü geçmez, kart yerin yaklaşık olduğunu yazar;
	 * konum gelince ölçülen yere döner.
	 */
	@Test
	public void tunelde() throws Exception {
		List<String> fails = new ArrayList<>();
		String js;
		try (java.io.InputStream in = InstrumentationRegistry.getInstrumentation().getContext().getAssets().open("rota_test.json")) {
			js = new java.util.Scanner(in, "UTF-8").useDelimiter("\\A").next();
		}
		YoldaRoute.Plan q = YoldaRoute.parseOsrm(js, "Ev").get(0);
		List<YoldaRoute.Step> far = new ArrayList<>(); // dönüşü uzakta olan yol
		for (YoldaRoute.Step s : q.steps()) if (s.at() > 1500) far.add(s);
		YoldaRoute.Plan p = new YoldaRoute.Plan("Ev", q.pts(), q.cum(), q.meters(), 1440, 0, false, far, List.of(), List.of(), 0, "O-1");
		boolean gps = YoldaRadar.ignoreGps;
		try {
			YoldaRadar.ignoreGps = true;
			for (String[] k : new String[][]{{"870x402", "liquid"}, {"640x480", "lens"}, {"360x740", "metal"}}) {
				String nm = "tunel_" + k[0] + "_" + k[1];
				boolean tall = k[0].startsWith("360");
				if (tall) {
					shell("wm size 720x1480");
					shell("wm density 320");
				} else carSize(k[0]);
				me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), k[1]);
				if (!tall) setCarView("tek");
				if (scenario != null) scenario.close();
				scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(tall ? ActivityInfo.SCREEN_ORIENTATION_PORTRAIT : ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
				waitIdle(5000);
				onMain(a -> {
					YoldaGuide.start(a.getContext(), p, "Ev");
					double[] m = YoldaRoute.at(p, 900);
					YoldaGuide.feed(a.getContext(), m[0], m[1], 20, m[2]);
					YoldaGuide.blindForTest = true;
					a.showFragment(R.id.yolda_nav_fragment);
					return null;
				});
				android.os.SystemClock.sleep(10_000);
				int at = onMain(a -> YoldaGuide.progress());
				double[] car = onMain(a -> YoldaGuide.position(android.os.SystemClock.uptimeMillis()));
				if (!onMain(a -> YoldaGuide.lost()) || (at < 1050) || (car[3] < 1000)) fails.add(nm + ": tünelde ilerlemedi " + at + " / " + Math.round(car[3]));
				navShot(nm, "DRIVE", fails);
				if (!onMain(a -> allText(nav(a).overForTest())).contains("Konum yok")) fails.add(nm + ": konumun olmadığı yazmıyor");
				int turn = far.get(0).at();
				android.os.SystemClock.sleep(Math.max(0, (turn - at) * 1000L / 20) + 4000);
				int near = onMain(a -> YoldaGuide.progress());
				if (near >= turn) fails.add(nm + ": dönüş konumsuz geçildi " + near + " / " + turn);
				onMain(a -> {
					double[] m = YoldaRoute.at(p, 1300);
					YoldaGuide.feed(a.getContext(), m[0], m[1], 5, m[2]);
					return null;
				});
				int back = onMain(a -> YoldaGuide.progress());
				if (Math.abs(back - 1300) > 15) fails.add(nm + ": konum gelince yerine dönmedi " + back);
				onMain(a -> {
					YoldaGuide.blindForTest = false;
					YoldaGuide.forget();
					return null;
				});
			}
		} finally {
			YoldaGuide.blindForTest = false;
			onMain(a -> {
				YoldaGuide.forget();
				return null;
			});
			YoldaRadar.ignoreGps = gps;
			me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), "classic");
		}
		assertTrue(String.join("\n", fails), fails.isEmpty());
	}

	/** Hedef yolun kenarındaysa varırken yanı yazar, haritada yolun sonundan hedefe noktalı çizgi iner. */
	@Test
	public void varisTarafi() throws Exception {
		List<String> fails = new ArrayList<>();
		String js;
		try (java.io.InputStream in = InstrumentationRegistry.getInstrumentation().getContext().getAssets().open("rota_test.json")) {
			js = new java.util.Scanner(in, "UTF-8").useDelimiter("\\A").next();
		}
		YoldaRoute.Plan q = YoldaRoute.parseOsrm(js, "Ev").get(0);
		double[] e = YoldaRoute.at(q, q.meters());
		double b = Math.toRadians(e[2] + 90), la = e[0] + Math.cos(b) * 70 / 111_320, lo = e[1] + Math.sin(b) * 70 / (111_320 * Math.cos(Math.toRadians(e[0])));
		YoldaRoute.Plan p = new YoldaRoute.Plan(String.format(java.util.Locale.ROOT, "%.6f,%.6f", la, lo), q.pts(), q.cum(), q.meters(), q.seconds(), 0, false, q.steps(), List.of(), List.of(), 0, "O-1");
		boolean gps = YoldaRadar.ignoreGps;
		try {
			YoldaRadar.ignoreGps = true;
			for (String[] k : new String[][]{{"870x402", "liquid"}, {"640x480", "metal"}}) {
				String nm = "varis_" + k[0] + "_" + k[1];
				carSize(k[0]);
				me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), k[1]);
				setCarView("tek");
				if (scenario != null) scenario.close();
				scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
				waitIdle(5000);
				onMain(a -> {
					YoldaGuide.start(a.getContext(), p, "Ev");
					double[] m = YoldaRoute.at(p, p.meters() - 140);
					YoldaGuide.feed(a.getContext(), m[0], m[1], 6, m[2]);
					a.showFragment(R.id.yolda_nav_fragment);
					return null;
				});
				android.os.SystemClock.sleep(9000);
				navShot(nm, "DRIVE", fails);
				String text = onMain(a -> allText(nav(a).overForTest()));
				if (!text.contains("Ardından hedefin sağ tarafta")) fails.add(nm + ": dönüşün ardındaki hedefin yanı yazmıyor: " + text);
				onMain(a -> {
					double[] m = YoldaRoute.at(p, p.meters() - 45);
					YoldaGuide.feed(a.getContext(), m[0], m[1], 6, m[2]);
					return null;
				});
				android.os.SystemClock.sleep(2500);
				navShot(nm + "_son", "DRIVE", fails);
				text = onMain(a -> allText(nav(a).overForTest()));
				if (!text.contains("Hedefin sağ tarafta")) fails.add(nm + ": hedefin yanı yazmıyor: " + text);
				onMain(a -> {
					YoldaGuide.forget();
					return null;
				});
			}
		} finally {
			onMain(a -> {
				YoldaGuide.forget();
				return null;
			});
			YoldaRadar.ignoreGps = gps;
			me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), "classic");
		}
		assertTrue(String.join("\n", fails), fails.isEmpty());
	}

	/**
	 * Sürerken gelen arama (kullanıcının fotoğrafı, 29 Ara): küçültülmüş şerit dönüş kartının ve düğmelerin üstüne binmez, arama
	 * bitince her şey yerine döner; Haritalar'ın bildirimi görüşmede kalksa da tarif kesilmez.
	 */
	@Test
	public void aramadaNavigasyon() throws Exception {
		List<String> fails = new ArrayList<>();
		String js;
		try (java.io.InputStream in = InstrumentationRegistry.getInstrumentation().getContext().getAssets().open("rota_test.json")) {
			js = new java.util.Scanner(in, "UTF-8").useDelimiter("\\A").next();
		}
		YoldaRoute.Plan p = YoldaRoute.parseOsrm(js, "Ev").get(0);
		boolean gps = YoldaRadar.ignoreGps;
		String[] who = {me.aap.fermata.ui.view.YoldaCallScreen.lastName, me.aap.fermata.ui.view.YoldaCallScreen.lastNumber};
		try {
			YoldaRadar.ignoreGps = true;
			me.aap.fermata.ui.view.YoldaCallScreen.lastName = "Cihan Yılmazoğlu";
			me.aap.fermata.ui.view.YoldaCallScreen.lastNumber = "05321234567";
			for (String[] k : new String[][]{{"800x384", "metal"}, {"870x402", "liquid"}, {"640x480", "lens"}, {"360x740", "liquid"}}) {
				String nm = "aramada_" + k[0] + "_" + k[1];
				boolean tall = k[0].startsWith("360");
				if (tall) {
					shell("wm size 720x1480");
					shell("wm density 320");
				} else carSize(k[0]);
				me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), k[1]);
				if (!tall) setCarView("tek");
				if (scenario != null) scenario.close();
				scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(tall ? ActivityInfo.SCREEN_ORIENTATION_PORTRAIT : ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
				waitIdle(5000);
				onMain(a -> {
					YoldaGuide.follow(a.getContext(), p, "Ev");
					double[] m = YoldaRoute.at(p, 700);
					YoldaGuide.feed(a.getContext(), m[0], m[1], 12, m[2]);
					a.showFragment(R.id.yolda_nav_fragment);
					return null;
				});
				android.os.SystemClock.sleep(5000);
				int before = onMain(a -> top(byDesc(nav(a).overForTest(), "Sesli tarifi kapat")));
				String was = onMain(a -> places(a));
				int[] glass = tall ? null : onMain(a -> box(a.getYoldaRail().getGlass())), mic = tall ? null : onMain(a -> box(a.getYoldaRail().getMicButton()));
				onMain(a -> {
					me.aap.fermata.ui.view.YoldaCallScreen.simulate(a, android.telephony.TelephonyManager.CALL_STATE_RINGING, "05321234567");
					return null;
				});
				android.os.SystemClock.sleep(2000);
				shot(nm + "_1gelen");
				if (!tall) callSide(nm + " gelen", glass, was, fails);
				onMain(a -> {
					me.aap.fermata.ui.view.YoldaCallScreen.simulate(a, android.telephony.TelephonyManager.CALL_STATE_OFFHOOK, "05321234567");
					return null;
				});
				android.os.SystemClock.sleep(2500);
				if (!tall) callSide(nm + " görüşme", mic, was, fails);
				onMain(a -> { // Haritalar'ın bildirimi kalktı: tarif Yolda'nın, düğmeleri hemen tamamlanır
					YoldaGuide.keep(a.getContext());
					return null;
				});
				android.os.SystemClock.sleep(1500);
				shot(nm);
				if (!onMain(a -> byDesc(nav(a).overForTest(), "Yol üstünde ara, durak ekle") != null)) fails.add(nm + ": tarif Yolda'ya geçince durak ekleme düğmesi gelmedi");
				if (!tall) {
					was = onMain(a -> places(a));
					onMain(a -> { // sütun gizli: küçük kapsül dönüş kartının ve düğmelerin arasında
						a.setYoldaAreaFull(true);
						return null;
					});
					for (int st : new int[]{android.telephony.TelephonyManager.CALL_STATE_OFFHOOK, android.telephony.TelephonyManager.CALL_STATE_RINGING}) {
						onMain(a -> {
							me.aap.fermata.ui.view.YoldaCallScreen.simulate(a, st, "05321234567");
							return null;
						});
						android.os.SystemClock.sleep(2500);
						shot(nm + "_tam" + st);
						String over = onMain(YoldaCarSimTest::callOver);
						if (!over.isEmpty()) fails.add(nm + " tam ekran " + st + ": " + over);
					}
					onMain(a -> {
						me.aap.fermata.ui.view.YoldaCallScreen.simulate(a, android.telephony.TelephonyManager.CALL_STATE_OFFHOOK, "05321234567");
						a.setYoldaAreaFull(false);
						return null;
					});
					android.os.SystemClock.sleep(2500);
					callSide(nm + " sütun geri geldi", mic, was, fails);
				}
				String why = !tall ? "" : onMain(a -> {
					StringBuilder b = new StringBuilder();
					ViewGroup h = a.findViewById(R.id.main_activity);
					View s = null;
					for (int i = 0; i < h.getChildCount(); i++) if (String.valueOf(h.getChildAt(i).getContentDescription()).startsWith("Arama ekranını aç")) s = h.getChildAt(i);
					if (s == null) return "arama şeridi yok";
					int low = span(s)[1];
					ViewGroup o = (ViewGroup) nav(a).overForTest();
					for (int i = 0; i < o.getChildCount(); i++) if (o.getChildAt(i).isShown() && (span(o.getChildAt(i))[0] < low)) b.append(i).append(". parça şeridin altında kalıyor ").append(span(o.getChildAt(i))[0]).append('/').append(low).append("; ");
					b.append(cutText(s));
					float d = s.getResources().getDisplayMetrics().density;
					for (String x : new String[]{"Sessiz", "Kapat"}) if ((byDesc(s, x) == null) || (byDesc(s, x).getWidth() < 48 * d - 1)) b.append(x).append(" düğmesi yok ya da küçük; ");
					return b.toString();
				});
				if (!why.isEmpty()) fails.add(nm + ": " + why);
				if (!YoldaGuide.active() || YoldaGuide.following()) fails.add(nm + ": Haritalar'ın bildirimi kalkınca tarif sürmedi");
				onMain(a -> {
					me.aap.fermata.ui.view.YoldaCallScreen.simulate(a, android.telephony.TelephonyManager.CALL_STATE_IDLE, null);
					me.aap.fermata.ui.view.YoldaCallScreen.hide(a);
					return null;
				});
				android.os.SystemClock.sleep(2500);
				int after = onMain(a -> top(byDesc(nav(a).overForTest(), "Sesli tarifi kapat")));
				if (before != after) fails.add(nm + ": arama bitince düğmeler yerine dönmedi " + before + "/" + after);
				if (!YoldaGuide.active() || !"DRIVE".equals(onMain(a -> nav(a).modeForTest()))) fails.add(nm + ": arama bitince tarif kapandı");
				onMain(a -> {
					YoldaGuide.forget();
					return null;
				});
			}
		} finally {
			me.aap.fermata.ui.view.YoldaCallScreen.lastName = who[0];
			me.aap.fermata.ui.view.YoldaCallScreen.lastNumber = who[1];
			onMain(a -> {
				YoldaGuide.forget();
				return null;
			});
			YoldaRadar.ignoreGps = gps;
			me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), "classic");
		}
		assertTrue(String.join("\n", fails), fails.isEmpty());
	}

	private static int[] box(View v) {
		int[] p = new int[2];
		v.getLocationInWindow(p);
		return new int[]{p[0], p[1], p[0] + v.getWidth(), p[1] + v.getHeight()};
	}

	/** Navigasyon sayfasındaki parçaların yerleri. */
	private static String places(MainActivityDelegate a) {
		ViewGroup o = (ViewGroup) nav(a).overForTest();
		StringBuilder b = new StringBuilder();
		for (int i = 0; i < o.getChildCount(); i++) if (o.getChildAt(i).isShown()) b.append(i).append(':').append(box(o.getChildAt(i))[0]).append(',').append(box(o.getChildAt(i))[1]).append(' ');
		return b.toString();
	}

	/** Arama bildirimi sol sütunda verilen camın yerinde; sayfanın hiçbir parçası yer değiştirmedi. */
	private void callSide(String nm, int[] at, String was, List<String> fails) {
		String why = onMain(a -> {
			View s = me.aap.fermata.ui.view.YoldaCallScreen.smallForTest(a);
			if ((s == null) || !s.isShown()) return "arama bildirimi yok";
			int[] b = box(s);
			StringBuilder o = new StringBuilder(cutText(s)).append(small(s));
			for (int i = 0; i < 4; i++) if (Math.abs(b[i] - at[i]) > 2) {
				o.append("sütundaki yerinde değil ").append(java.util.Arrays.toString(b)).append('/').append(java.util.Arrays.toString(at)).append("; ");
				break;
			}
			if ((was != null) && !was.equals(places(a))) o.append("sayfa kaydı ").append(was).append("-> ").append(places(a));
			if (me.aap.fermata.ui.view.YoldaCallScreen.isShown(a)) o.append("büyük arama ekranı açık; ");
			return o.toString();
		});
		if (!why.isEmpty()) fails.add(nm + ": " + why);
	}

	/** Tam ekran haritada üstteki arama kapsülü sayfanın hiçbir parçasına binmez. */
	private static String callOver(MainActivityDelegate a) {
		View s = me.aap.fermata.ui.view.YoldaCallScreen.smallForTest(a);
		if ((s == null) || !s.isShown()) return "arama kapsülü yok";
		int[] b = box(s);
		StringBuilder o = new StringBuilder(cutText(s)).append(small(s));
		ViewGroup g = (ViewGroup) nav(a).overForTest();
		for (int i = 0; i < g.getChildCount(); i++) {
			View v = g.getChildAt(i);
			if (!v.isShown()) continue;
			int[] c = box(v);
			if ((c[0] < b[2]) && (b[0] < c[2]) && (c[1] < b[3]) && (b[1] < c[3])) o.append(i).append(". parçaya biniyor ").append(java.util.Arrays.toString(b)).append('/').append(java.util.Arrays.toString(c)).append("; ");
		}
		return o.toString();
	}

	/**
	 * Arama ekrandan önce başladı (kullanıcı 29 Ara: araca binmeden başlayan görüşme araçta hiç görünmüyordu): ekran açılınca
	 * bildirim gelir, süresi bilinmiyorsa uydurulmaz, kişi bilinmiyorsa son aranan sanılmaz; ekran yeniden kurulunca sürer.
	 */
	@Test
	public void aramaOncedenBaslamis() throws Exception {
		List<String> fails = new ArrayList<>();
		String[] who = {me.aap.fermata.ui.view.YoldaCallScreen.lastName, me.aap.fermata.ui.view.YoldaCallScreen.lastNumber};
		int talk = android.telephony.TelephonyManager.CALL_STATE_OFFHOOK, idle = android.telephony.TelephonyManager.CALL_STATE_IDLE;
		try {
			me.aap.fermata.ui.view.YoldaCallScreen.lastName = "Cihan";
			me.aap.fermata.ui.view.YoldaCallScreen.lastNumber = "05321234567";
			YoldaCalls.callStartedAt = 0;
			carSize("800x384");
			for (int turn = 0; turn < 4; turn++) {
				int t = turn; // 0: yalnız dinleme kurulsun, 1: ne zamandan beri bilinmiyor, 2: numara belli, 3: ekran yeniden kuruldu
				if (scenario != null) scenario.close();
				if ((t == 1) || (t == 2)) InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
					me.aap.fermata.ui.view.YoldaCallScreen.simulateBefore(idle, null, false);
					me.aap.fermata.ui.view.YoldaCallScreen.simulateBefore(talk, (t == 2) ? "05321234567" : null, t == 1);
				});
				scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
				waitIdle(5000);
				if (t == 0) continue;
				shot("arama_onceden_" + t);
				String why = onMain(a -> {
					View s = me.aap.fermata.ui.view.YoldaCallScreen.smallForTest(a);
					if ((s == null) || !s.isShown()) return "bildirim yok";
					ArrayList<View> named = new ArrayList<>(), time = new ArrayList<>();
					s.findViewsWithText(named, "Cihan", View.FIND_VIEWS_WITH_TEXT);
					s.findViewsWithText(time, ":", View.FIND_VIEWS_WITH_TEXT);
					if (named.isEmpty() != (t == 1)) return "kişi yanlış: " + s.getContentDescription();
					if (time.isEmpty() != (t == 1)) return (t == 1) ? "süre uyduruldu" : "süre yok";
					return cutText(s) + small(s);
				});
				if (!why.isEmpty()) fails.add(t + ": " + why);
			}
		} finally {
			InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> me.aap.fermata.ui.view.YoldaCallScreen.simulateBefore(idle, null, false));
			me.aap.fermata.ui.view.YoldaCallScreen.lastName = who[0];
			me.aap.fermata.ui.view.YoldaCallScreen.lastNumber = who[1];
		}
		assertTrue(String.join("\n", fails), fails.isEmpty());
	}

	/** Yazıyla kayıtlı İş adresinin bulunan yeri yola çıkmadan görünür; dokununca bulunulan yerle düzeltilir (kullanıcı 29 Ara: yol yanlış yereydi). */
	@Test
	public void adresDogruMu() throws Exception {
		List<String> fails = new ArrayList<>();
		String js, job = ctx().getSharedPreferences(me.aap.fermata.ui.view.YoldaStyle.PREFS, android.content.Context.MODE_PRIVATE).getString("nav_work", null), adres = "Örnek Mah. Uzun Çınarlı Sk. No:12, Üsküdar";
		try (java.io.InputStream in = InstrumentationRegistry.getInstrumentation().getContext().getAssets().open("rota_test.json")) {
			js = new java.util.Scanner(in, "UTF-8").useDelimiter("\\A").next();
		}
		List<YoldaRoute.Plan> plans = YoldaRoute.parseOsrm(js, adres);
		double[] s0 = YoldaRoute.at(plans.get(0), 0);
		boolean gps = YoldaRadar.ignoreGps;
		try {
			YoldaRadar.ignoreGps = true;
			for (String[] k : new String[][]{{"640x480", "lens"}, {"870x402", "liquid"}, {"360x740", "liquid"}}) {
				String nm = "adres_" + k[0];
				boolean tall = k[0].startsWith("360");
				ctx().getSharedPreferences(me.aap.fermata.ui.view.YoldaStyle.PREFS, android.content.Context.MODE_PRIVATE).edit().putString("nav_work", adres).remove("nav_points").commit();
				YoldaPlaces.forget();
				YoldaPlaces.putForTest(adres, new YoldaPlaces.Found(new YoldaPlaces.Spot("Çınarlı Sokak", "Çınarlı Sokak, Ünalan, Üsküdar, İstanbul", s0[0], s0[1], false, false), tall ? .9 : .5));
				if (tall) {
					shell("wm size 720x1480");
					shell("wm density 320");
				} else carSize(k[0]);
				me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), k[1]);
				if (scenario != null) scenario.close();
				scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(tall ? ActivityInfo.SCREEN_ORIENTATION_PORTRAIT : ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
				waitIdle(5000);
				onMain(a -> {
					YoldaGuide.feed(a.getContext(), s0[0], s0[1], 0, -1);
					a.showFragment(R.id.yolda_nav_fragment);
					return null;
				});
				android.os.SystemClock.sleep(3500);
				onMain(a -> {
					nav(a).previewForTest(adres, "İş", plans);
					return null;
				});
				android.os.SystemClock.sleep(2500);
				String why = onMain(a -> {
					View r = nav(a).overForTest().findViewWithTag("yer_dogru_mu");
					if (r == null) return "bulunan yer yazmıyor";
					if (!tall) { // yeri tahmini olan adresin uyarısı kaydırmadan, tam görünmeli
						android.graphics.Rect seen = new android.graphics.Rect();
						if (!r.getGlobalVisibleRect(seen) || (seen.height() < r.getHeight())) return "adres uyarısı kaydırmadan görünmüyor: " + seen.height() + "/" + r.getHeight();
						return cutText(r);
					}
					r.getParent().requestChildFocus(r, r);
					r.requestRectangleOnScreen(new android.graphics.Rect(0, 0, r.getWidth(), r.getHeight()), true);
					return cutText(r);
				});
				android.os.SystemClock.sleep(700);
				shot(nm + "_1yer");
				if (!why.isEmpty()) fails.add(nm + ": " + why);
				else {
					onMain(a -> nav(a).overForTest().findViewWithTag("yer_dogru_mu").performClick());
					android.os.SystemClock.sleep(1800);
					shot(nm + "_2duzelt");
					onMain(a -> { // adres yazılıp kaydedilince yeri sorulur
						ArrayList<View> l = new ArrayList<>();
						View o = nav(a).overForTest();
						android.widget.EditText e = edit(o);
						e.setText(adres);
						o.findViewsWithText(l, "Adresi kaydet", View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION);
						return !l.isEmpty() && l.get(0).performClick();
					});
					android.os.SystemClock.sleep(3500);
					shot(nm + "_3onay");
					String ask = onMain(a -> {
						View r = nav(a).overForTest().findViewWithTag("yer_onay");
						if (r == null) return "kaydedilen adresin yeri sorulmuyor";
						String cut = me.aap.fermata.ui.view.YoldaCarKeyboard.isOpen() ? "klavye açık kaldı, düğmeleri örtüyor" : cutText(r);
						if (k[0].startsWith("640")) { // sorunun altında süre yarım kesilmez: tek satır ve bütünüyle görünür
							View z = nav(a).overForTest().findViewWithTag("yer_ozet");
							android.graphics.Rect g = new android.graphics.Rect();
							if (z == null) cut += " süre satırı yok";
							else if (!z.getGlobalVisibleRect(g) || (g.height() < z.getHeight())) cut += " süre satırı kesik " + g.height() + "/" + z.getHeight();
						}
						ArrayList<View> l = new ArrayList<>();
						r.findViewsWithText(l, "Değiştir", View.FIND_VIEWS_WITH_TEXT);
						return (l.isEmpty() || !l.get(0).performClick()) ? "Değiştir düğmesi yok" : cut;
					});
					if (!ask.isEmpty()) fails.add(nm + ": " + ask);
					android.os.SystemClock.sleep(1800);
					boolean ok = onMain(a -> {
						ArrayList<View> l = new ArrayList<>();
						nav(a).overForTest().findViewsWithText(l, "Şu anki konumum", View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION);
						return !l.isEmpty() && l.get(0).isShown() && cutText(l.get(0)).isEmpty() && l.get(0).performClick();
					});
					android.os.SystemClock.sleep(700);
					if (!ok) fails.add(nm + ": şu anki konumum satırı yok");
					else if (YoldaRouteRadars.parseLatLon(String.valueOf(ctx().getSharedPreferences(me.aap.fermata.ui.view.YoldaStyle.PREFS, android.content.Context.MODE_PRIVATE).getString("nav_work", ""))) == null) fails.add(nm + ": konum kaydedilmedi " + ctx().getSharedPreferences(me.aap.fermata.ui.view.YoldaStyle.PREFS, android.content.Context.MODE_PRIVATE).getString("nav_work", ""));
				}
			}
		} finally {
			ctx().getSharedPreferences(me.aap.fermata.ui.view.YoldaStyle.PREFS, android.content.Context.MODE_PRIVATE).edit().putString("nav_work", job).remove("nav_points").commit();
			YoldaPlaces.forget();
			YoldaRadar.ignoreGps = gps;
			onMain(a -> {
				YoldaGuide.forget();
				return null;
			});
			me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), "classic");
		}
		assertTrue(String.join("\n", fails), fails.isEmpty());
	}

	/** Tarif sürerken uygulama kapandıysa açılınca kendiliğinden sürer; bitirilmişse sürmez. */
	@Test
	public void yolculukKendiligindenSurer() throws Exception {
		boolean gps = YoldaRadar.ignoreGps;
		try {
			YoldaRadar.ignoreGps = YoldaGuide.restoreForTest = true;
			if (scenario != null) scenario.close();
			scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
			waitIdle(5000);
			onMain(a -> {
				YoldaGuide.forget();
				YoldaGuide.feed(a.getContext(), 40.985, 29.027, 0, 0);
				YoldaTrip.putForTest(ctx(), new YoldaTrip("Üsküdar Meydanı", 41.0266, 29.0152, List.of(), System.currentTimeMillis() - 40 * 60_000L));
				YoldaGuide.restoreAgainForTest(a.getContext());
				return null;
			});
			android.os.SystemClock.sleep(6000);
			assertTrue("eski yolculuk sorulmadan başladı", !YoldaGuide.active());
			onMain(a -> {
				YoldaTrip.putForTest(ctx(), new YoldaTrip("Üsküdar Meydanı", 41.0266, 29.0152, List.of(), System.currentTimeMillis() - 3 * 60_000L));
				YoldaGuide.restoreAgainForTest(a.getContext());
				return null;
			});
			boolean on = waitFor(90_000, () -> onMain(a -> YoldaGuide.active()));
			org.junit.Assume.assumeTrue("yol servisine ulaşılamadı", on || !YoldaLog.read(ctx()).contains("sürdürülecek yol alınamadı"));
			assertTrue("yarım kalan yolculuk kendiliğinden sürmedi", on);
			assertTrue("adı kayboldu", "Üsküdar Meydanı".equals(YoldaGuide.label()));
			onMain(a -> {
				YoldaGuide.stop();
				YoldaGuide.restoreAgainForTest(a.getContext());
				return null;
			});
			android.os.SystemClock.sleep(6000);
			assertTrue("bitirilen yolculuk yeniden başladı", !YoldaGuide.active());
		} finally {
			YoldaGuide.restoreForTest = false;
			YoldaTrip.putForTest(ctx(), null);
			onMain(a -> {
				YoldaGuide.forget();
				return null;
			});
			YoldaRadar.ignoreGps = gps;
		}
	}

	private static int top(View v) {
		return (v == null) ? -1 : span(v)[0];
	}

	private void lineCheck(String nm, YoldaRoute.Plan p, int at, List<String> fails) {
		double[] q = YoldaRoute.at(p, at);
		for (double z : new double[]{13, 16, 18}) {
			String why = onMain(a -> {
				me.aap.fermata.ui.view.YoldaMap m = nav(a).mapForTest();
				m.lookForTest(q[0], q[1], z);
				android.graphics.RectF r = m.lineForTest();
				if (Math.max(r.width(), r.height()) < 40) return "çizgi yok";
				return (Math.max(r.width(), r.height()) > 6 * Math.max(m.getWidth(), m.getHeight())) ? "çizgi kırpılmadı " + r : "";
			});
			if (!why.isEmpty()) fails.add(nm + " z" + z + ": " + why);
			android.os.SystemClock.sleep(1200);
			int under = onMain(a -> nav(a).mapForTest().tagsUnderCardsForTest());
			if (under > 0) fails.add(nm + " z" + z + ": " + under + " süre baloncuğu kartın arkasında");
			if (z == 18) shot(nm);
		}
	}

	/**
	 * Kullanıcı isteği (26 Ara): navigasyon baştan. Keşif, yerler, önizleme ve sürüş ekranları her ölçüde sığar, yazılar
	 * kesilmez; Geri önizlemeyi kapatır; sayfadan çıkınca tarif şeritte sürer; varınca biter. Yol gerçek (Kadıköy - Üsküdar).
	 */
	@Test
	public void navigasyonTasarimi() throws Exception {
		navigasyon(new String[][]{{"800x384", "metal"}, {"870x402", "liquid"}, {"640x480", "lens"}});
	}

	/** Öteki görünümler: beşi tek testte 12 dakikalık sınırı aşıyordu. */
	@Test
	public void navigasyonTasarimi2() throws Exception {
		navigasyon(new String[][]{{"800x384", "classic"}, {"360x740", "metal"}});
	}

	private void navigasyon(String[][] looks) throws Exception {
		List<String> fails = new ArrayList<>();
		boolean gps = YoldaRadar.ignoreGps;
		String js;
		try (java.io.InputStream in = InstrumentationRegistry.getInstrumentation().getContext().getAssets().open("rota_test.json")) {
			js = new java.util.Scanner(in, "UTF-8").useDelimiter("\\A").next(); // readAllBytes Android 13 ister
		}
		List<YoldaRoute.Plan> plans = new ArrayList<>();
		for (YoldaRoute.Plan p : YoldaRoute.parseOsrm(js, "Ev")) {
			double[] a = YoldaRoute.at(p, 1700), b = YoldaRoute.at(p, 5200);
			List<YoldaRoute.Step> st = new ArrayList<>(); // levhalı ve şeritli kavşak
			for (YoldaRoute.Step q : p.steps()) st.add(q.arrive() ? q : new YoldaRoute.Step(q.at(), q.angle(), q.exit(), q.road(), false, "K-15",
					List.of(YoldaRoute.LANE_LEFT, YoldaRoute.LANE_LEFT | YoldaRoute.LANE_THROUGH, YoldaRoute.LANE_THROUGH | YoldaRoute.LANE_GO, YoldaRoute.LANE_SLIGHT_RIGHT | YoldaRoute.LANE_GO)));
			plans.add(new YoldaRoute.Plan("Ev", p.pts(), p.cum(), p.meters(), 1440, 130, true, st,
					List.of(new YoldaRoute.Jam(1250, 1900, 1, 60, ""), new YoldaRoute.Jam(1900, 2300, 2, 180, YoldaRoute.WORK)),
					List.of(new YoldaRoute.Cam(new YoldaRadarCore.Cam(1, a[0], a[1], 50, -1, 'r'), 1700),
							new YoldaRoute.Cam(new YoldaRadarCore.Cam(2, b[0], b[1], 70, -1, 'r'), 5200)), 4200, "O-1"));
		}
		// ücretsiz seçenek: aynı yolun uzun süreli hâli (varsa ikinci yol)
		YoldaRoute.Plan fr = plans.get(plans.size() - 1);
		plans.add(new YoldaRoute.Plan("Ev", fr.pts(), fr.cum(), fr.meters(), 4320, 0, true, fr.steps(), List.of(), List.of(), 0, "Harem Sahil Yolu"));
		YoldaRoute.Plan p = plans.get(0);
		List<YoldaRoute.Step> far = new ArrayList<>(); // dönüşü uzakta olan yol
		for (YoldaRoute.Step q : p.steps()) if (q.at() > 1500) far.add(q);
		YoldaRoute.Plan thin = new YoldaRoute.Plan("Ev", p.pts(), p.cum(), p.meters(), 1440, 240, true, far, p.jams(), p.cams(), 0, "O-1");
		double[] s0 = YoldaRoute.at(p, 0);
		List<YoldaNearby.Spot> spots = new ArrayList<>();
		for (int i = 0; i < 7; i++) spots.add(new YoldaNearby.Spot(new String[]{"Opet", "Shell", "Petrol Ofisi", "BP Kadıköy", "Total", "Aytemiz", "Lukoil"}[i],
				s0[0] + .006 * Math.cos(i * 1.7), s0[1] + .009 * Math.sin(i * 1.7), 420 + i * 260, (i % 2 == 0) ? "24 saat açık" : "Kadıköy", (i % 2 == 0) ? null : (i == 1) ? "Mo-Su 00:01-23:58" : "Mo-Su off", "0216 000 00 00", (i == 6) ? -1 : (120 + i * 95)));
		List<YoldaNearby.Spot> ahead = new ArrayList<>();
		for (int i = 0; i < 6; i++) {
			double[] q = YoldaRoute.at(p, 1500 + i * 900);
			ahead.add(new YoldaNearby.Spot(new String[]{"Opet", "Shell", "Petrol Ofisi", "BP Kadıköy", "Total", "Aytemiz"}[i], q[0], q[1], 600 + i * 900,
					(i % 2 == 0) ? "sağda · 24 saat açık" : "solda", (i % 2 == 0) ? null : "Mo-Su off", null));
		}
		double[] hq = YoldaRoute.at(p, 2400);
		List<YoldaRoute.Step> hs = new ArrayList<>(p.steps());
		int hk = 0;
		while (hs.get(hk).at() <= 2400) hk++;
		hs.add(hk, new YoldaRoute.Step(2400, YoldaRoute.STOP, 0, "Shell", false));
		YoldaRoute.Plan halted = new YoldaRoute.Plan("Ev", p.pts(), p.cum(), p.meters(), 1700, 130, true, hs, p.jams(), p.cams(), 4200, "O-1",
				List.of(new YoldaRoute.Stop("Shell", hq[0], hq[1], 2400)));
		double[] tq = YoldaRoute.at(p, 4600);
		List<YoldaRoute.Step> ts = new ArrayList<>(hs);
		int tk = 0;
		while (ts.get(tk).at() <= 4600) tk++;
		ts.add(tk, new YoldaRoute.Step(4600, YoldaRoute.STOP, 0, "Üsküdar Devlet Hastanesi", false));
		YoldaRoute.Plan twice = new YoldaRoute.Plan("Ev", p.pts(), p.cum(), p.meters(), 1900, 130, true, ts, p.jams(), p.cams(), 4200, "O-1",
				List.of(halted.stop(), new YoldaRoute.Stop("Üsküdar Devlet Hastanesi", tq[0], tq[1], 4600)));
		android.content.SharedPreferences np = ctx().getSharedPreferences(me.aap.fermata.ui.view.YoldaStyle.PREFS, Context.MODE_PRIVATE);
		String rec = np.getString("nav_recent", null), job = np.getString("nav_work", null);
		try {
			np.edit().putString("nav_recent", "[\"Kadıköy Rıhtım\",\"Sabiha Gökçen Havalimanı\"]").commit();
			shell("settings put global animator_duration_scale 1");
			YoldaRadar.ignoreGps = true;
			for (String[] k : looks) {
				String nm = "navi_" + k[0] + "_" + k[1];
				boolean tall = k[0].startsWith("360");
				if (tall) {
					shell("wm size 720x1480");
					shell("wm density 320");
				} else carSize(k[0]);
				// kayıtlı yer haritada iğneyle: açık haritada, alçak ekranda ve kuzey yukarı bakışta da görülsün
				if (tall) np.edit().remove("nav_work").commit();
				else np.edit().putString("nav_work", String.format(java.util.Locale.ROOT, "%.6f,%.6f", s0[0] + .0035, s0[1] - .004)).commit();
				me.aap.fermata.ui.view.YoldaMap.setAngle(ctx(), "lens".equals(k[1]) ? 2 : "classic".equals(k[1]) ? 1 : 0);
				me.aap.fermata.ui.view.YoldaMap.setTone(ctx(), "liquid".equals(k[1]) ? 1 : 0); // biri açık renkli haritayla
				me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), k[1]);
				if (!tall) setCarView("tek");
				if (scenario != null) scenario.close();
				scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(tall ? ActivityInfo.SCREEN_ORIENTATION_PORTRAIT : ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
				waitIdle(5000);
				prefs().edit().remove("nav_saved").commit();
				YoldaFuelLocal.setManual(ctx(), YoldaFuel.type(ctx()), 60);
				double[] zl = YoldaRoute.at(p, p.meters());
				YoldaTrip.putForTest(ctx(), new YoldaTrip("Üsküdar Meydanı", zl[0], zl[1], List.of(halted.stop()), System.currentTimeMillis() - 1_800_000L)); // araç kapanınca yarım kalan yol
				onMain(a -> {
					YoldaGuide.feed(a.getContext(), s0[0], s0[1], 0, -1);
					a.showFragment(R.id.yolda_nav_fragment);
					return null;
				});
				android.os.SystemClock.sleep(6000); // kareler insin
				navShot(nm + "_1kesif", "EXPLORE", fails);
				if (!onMain(a -> { // yarım kalan yolculuk durağıyla açılır, geri dönünce kart yerinde
					View c = byDesc(nav(a).overForTest(), "Üsküdar Meydanı, Yarım kaldı");
					if (c == null) return false;
					c.performClick();
					boolean ok = "PREVIEW".equals(nav(a).modeForTest()) && (nav(a).viaForTest() == 1);
					a.onBackPressed();
					return ok && (byDesc(nav(a).overForTest(), "Üsküdar Meydanı, Yarım kaldı") != null);
				})) fails.add(nm + ": yarım kalan yolculuk açılmadı");
				onMain(a -> { // konum kesin değil: noktanın çevresinde yanılma payı
					nav(a).mapForTest().setAccuracy(220);
					return null;
				});
				android.os.SystemClock.sleep(500);
				navShot(nm + "_1yanilma", "EXPLORE", fails);
				onMain(a -> { // indirilen haritalar: bölge sınırı haritada
					nav(a).offline();
					return null;
				});
				android.os.SystemClock.sleep(2500);
				navShot(nm + "_1cevre", "LIST", fails);
				onMain(a -> { // aranan şehir seçilince o çevre gelir
					nav(a).areaForTest("39.7767,30.5206", "Eskişehir");
					return null;
				});
				android.os.SystemClock.sleep(3000);
				navShot(nm + "_1bolge", "LIST", fails);
				if (onMain(a -> byText(nav(a).overForTest(), "Eskişehir")) == null) fails.add(nm + ": seçilen bölge görünmüyor");
				mapCheck(nm + "_1kesif", false, fails);
				onMain(a -> {
					nav(a).spotsForTest(0, spots);
					return null;
				});
				android.os.SystemClock.sleep(3500);
				navShot(nm + "_2yerler", "LIST", fails);
				onMain(a -> {
					nav(a).spotForTest = spots.get(nm.contains("_360x") ? 1 : 3); // biri açık, biri kapalı
					nav(a).previewForTest("Ev", plans);
					nav(a).spotForTest = null;
					return null;
				});
				android.os.SystemClock.sleep(4500);
				navShot(nm + "_3onizleme", "PREVIEW", fails);
				signTap(nm + "_3isaret", "PREVIEW", onMain(a -> nav(a).mapForTest().camForTest()), fails); // radara dokununca ne olduğu yazar
				signTap(nm + "_3calisma", "PREVIEW", onMain(a -> nav(a).mapForTest().jamForTest()), fails);
				String tag = onMain(a -> { // her yolun süresi haritada, üst üste binmeden; dokununca o yol seçilir
					me.aap.fermata.ui.view.YoldaMap m = nav(a).mapForTest();
					List<float[]> g = new ArrayList<>(m.tagsForTest());
					if (g.size() != plans.size()) return "süre baloncuğu " + g.size() + ", yol " + plans.size();
					if (m.hiddenCamsForTest() > 0) return "süre baloncuğu radarı örtüyor";
					if (m.tagsUnderCardsForTest() > 0) return "süre baloncuğu kartın arkasında";
					for (int i = 0; i < g.size(); i++) {
						float[] r = g.get(i);
						if ((r[0] < 0) || (r[1] < 0) || (r[2] > m.getWidth()) || (r[3] > m.getHeight())) return "baloncuk ekrandan taşıyor";
						for (int j = 0; j < i; j++) {
							float[] o = g.get(j);
							if ((r[0] < o[2]) && (r[2] > o[0]) && (r[1] < o[3]) && (r[3] > o[1])) return "baloncuklar üst üste";
						}
					}
					return "";
				});
				if (!tag.isEmpty()) fails.add(nm + "_3onizleme: " + tag);
				// yakınlaşınca yol çizgisi kaybolmaz: çizilen parça ekrana göre kırpılır (sığmayan çizgiyi ekran kartı çizmiyordu)
				lineCheck(nm + "_3yakin", p, 3200, fails);
				onMain(a -> {
					nav(a).previewForTest("Ev", plans);
					return null;
				});
				android.os.SystemClock.sleep(1500);
				onMain(a -> { // haritada dokunulan yerin bilgisi yol hesaplandıktan sonra gelir
					nav(a).knownForTest(new YoldaNearby.Spot("Ev", 41, 29, 12, "Eczane · Çınar Sokağı 4", "Mo-Su 00:01-23:58", "0216 000 00 00"));
					return null;
				});
				android.os.SystemClock.sleep(500);
				navShot(nm + "_3yer", "PREVIEW", fails);
				// yıldız: yer adıyla saklanır, başlık yeni adı gösterir; liste ve silme
				onMain(a -> byDesc(nav(a).overForTest(), "Bu yeri kaydet").performClick());
				android.os.SystemClock.sleep(700);
				navShot(nm + "_3kaydet", "PREVIEW", fails);
				onMain(a -> {
					firstEdit(nav(a).overForTest()).setText("Annem");
					return byText(nav(a).overForTest(), "Kaydet").performClick();
				});
				android.os.SystemClock.sleep(500);
				if (onMain(a -> byDesc(nav(a).overForTest(), "Annem: kayıtlı, düzenle")) == null) fails.add(nm + ": kaydedilen yerin yıldızı dolmadı");
				if (YoldaSaved.list(ctx()).size() != 1) fails.add(nm + ": yer kaydedilmedi");
				onMain(a -> {
					nav(a).savedForTest();
					return null;
				});
				android.os.SystemClock.sleep(700);
				navShot(nm + "_1kayitli", "LIST", fails);
				onMain(a -> {
					a.yoldaBack();
					return null;
				});
				android.os.SystemClock.sleep(900);
				navShot(nm + "_1yildiz", "EXPLORE", fails);
				if (onMain(a -> byDesc(nav(a).overForTest(), "Kayıtlı, 1 yer")) == null) fails.add(nm + ": Kayıtlı kartı yok");
				prefs().edit().remove("nav_saved").commit();
				onMain(a -> {
					nav(a).previewForTest("Ev", plans);
					return null;
				});
				android.os.SystemClock.sleep(900);
				if (!onMain(a -> allText(nav(a).overForTest())).contains("Yakıt yaklaşık")) fails.add(nm + ": yakıt tutarı yazmıyor");
				onMain(a -> {
					nav(a).tuneForTest(true);
					return null;
				});
				android.os.SystemClock.sleep(700);
				navShot(nm + "_3secenek", "PREVIEW", fails);
				onMain(a -> {
					nav(a).tuneForTest(false);
					return null;
				});
				int rows = onMain(a -> nav(a).stepsForTest(0)); // adımlar: dokunulan dönüş haritada ortada
				if (rows != p.steps().size()) fails.add(nm + ": adım satırı " + rows + ", dönüş " + p.steps().size());
				android.os.SystemClock.sleep(2500);
				navShot(nm + "_3adimlar", "PREVIEW", fails);
				String near = onMain(a -> {
					me.aap.fermata.ui.view.YoldaMap m = nav(a).mapForTest();
					double[] q = YoldaRoute.at(p, p.steps().get(0).at());
					float[] at = m.onScreen(q[0], q[1]);
					a.yoldaBack();
					if (!"PREVIEW".equals(nav(a).modeForTest())) return "Geri adımlardan önizlemeye dönmedi";
					return ((at == null) || (at[0] < 0) || (at[1] < 0) || (at[0] > m.aw()) || (at[1] > m.ah())) ? "dönüş haritada görünmüyor" : "";
				});
				if (!near.isEmpty()) fails.add(nm + "_3adimlar: " + near);
				onMain(a -> {
					nav(a).leaveForTest(true);
					return null;
				});
				android.os.SystemClock.sleep(700);
				navShot(nm + "_3cikis", "PREVIEW", fails);
				String leave = onMain(a -> {
					View b = findPrefix(nav(a).overForTest(), "Vaktinde haber ver");
					if (b == null) return "haber düğmesi yok: " + allText(nav(a).overForTest());
					b.performClick();
					String s = "";
					if (YoldaNotes.reminders(ctx()).stream().noneMatch(r -> r.text().contains("varış") && YoldaAlarm.isSet(ctx(), r.due(), r.text()))) s = "hatırlatma telefona kurulmadı";
					YoldaAnswers.cancelReminders(ctx());
					a.yoldaBack();
					return s + ("PREVIEW".equals(nav(a).modeForTest()) ? "" : " Geri çıkıştan önizlemeye dönmedi");
				});
				if (!leave.isEmpty()) fails.add(nm + "_3cikis: " + leave);
				onMain(a -> {
					nav(a).tuneForTest(false);
					nav(a).alongForTest(ahead);
					return null;
				});
				android.os.SystemClock.sleep(700);
				navShot(nm + "_3yolustu", "PREVIEW", fails);
				onMain(a -> {
					a.yoldaBack();
					return null;
				});
				if (!"PREVIEW".equals(onMain(a -> nav(a).modeForTest()))) fails.add(nm + ": Geri yol üstü panelinden önizlemeye dönmedi");
				onMain(a -> {
					a.yoldaBack();
					return null;
				});
				android.os.SystemClock.sleep(600);
				if (!"EXPLORE".equals(onMain(a -> nav(a).modeForTest()))) fails.add(nm + ": Geri önizlemeyi kapatmadı");
				onMain(a -> {
					nav(a).previewForTest("Ev", plans);
					nav(a).startForTest();
					return null;
				});
				for (int m = 820; m <= 900; m += 14) {
					double[] q = YoldaRoute.at(p, m);
					onMain(a -> {
						YoldaGuide.feed(a.getContext(), q[0], q[1], 14, q[2]);
						return null;
					});
					android.os.SystemClock.sleep(1000);
				}
				navShot(nm + "_4surus", "DRIVE", fails);
				signTap(nm + "_4isaret", "DRIVE", onMain(a -> nav(a).mapForTest().camForTest()), fails);
				signTap(nm + "_4calisma", "DRIVE", onMain(a -> nav(a).mapForTest().jamForTest()), fails);
				onMain(a -> byDesc(nav(a).overForTest(), "Varışını paylaş").performClick());
				android.os.SystemClock.sleep(1500); // araç yeni yerine kayar
				navShot(nm + "_4paylas", "DRIVE", fails);
				if (onMain(a -> {
					View x = byDesc(nav(a).overForTest(), "Paylaşma");
					if ((x == null) || !x.isShown()) return true;
					x.performClick();
					return x.isShown();
				})) fails.add(nm + ": paylaşım kartı açılıp kapanmadı");
				mapCheck(nm + "_4surus", true, fails);
				if (onMain(a -> {
					View b = nav(a).overForTest().findViewWithTag("trafik_seridi");
					return (b == null) || !b.isShown() || (b.getWidth() < 90 * b.getResources().getDisplayMetrics().density) || (b.getHeight() < 4);
				})) fails.add(nm + ": varış camında trafik şeridi yok");
				speedCheck(nm, tall, p, fails);
				lineCheck(nm + "_4yakin", p, 4000, fails);
				onMain(a -> byDesc(nav(a).overForTest(), "Ortala").performClick());
				android.os.SystemClock.sleep(1400);
				String view = onMain(a -> { // haritaya sesle bakış
					if (!YoldaVoice.handle(a, List.of("yolun tamamını göster"))) return "yolun tamamını göster anlaşılmadı";
					if (!nav(a).wholeForTest()) return "sesle yolun tamamı gelmedi";
					if (!YoldaVoice.handle(a, List.of("haritayı ortala"))) return "haritayı ortala anlaşılmadı";
					if (nav(a).wholeForTest()) return "sesle araca dönmedi";
					if (!YoldaVoice.handle(a, List.of("haritayı yakınlaştır")) || (byDesc(nav(a).overForTest(), "Ortala") == null)) return "sesle yakınlaşmadı";
					YoldaVoice.handle(a, List.of("haritayı ortala"));
					return (byDesc(nav(a).overForTest(), "Ortala") != null) ? "yakınlaştırmadan araca dönmedi" : "";
				});
				if (!view.isEmpty()) fails.add(nm + ": " + view);
				android.os.SystemClock.sleep(1400);
				// yol üstünde ara: panel açıkken harita aracı izler; seçilen yer durak olur, uzattığı süre yazar
				onMain(a -> {
					nav(a).alongForTest(ahead);
					return null;
				});
				android.os.SystemClock.sleep(1500);
				navShot(nm + "_4yolustu", "DRIVE", fails);
				onMain(a -> {
					nav(a).alongForTest(null);
					YoldaGuide.restopped(a.getContext(), halted, 1, halted.stop(), "");
					YoldaGuide.feed(a.getContext(), YoldaRoute.at(p, 901)[0], YoldaRoute.at(p, 901)[1], 14, -1);
					return null;
				});
				android.os.SystemClock.sleep(900);
				if ((YoldaGuide.offer() == null) || !YoldaGuide.offer().stop()) fails.add(nm + ": durak önerilmedi");
				navShot(nm + "_4durak", "DRIVE", fails);
				String st = onMain(a -> {
					YoldaGuide.accept(a.getContext());
					if (YoldaGuide.pending() == null) return "durak eklenmedi";
					double[] q = YoldaRoute.at(halted, halted.stop().at() - 10);
					YoldaGuide.feed(a.getContext(), q[0], q[1], 2, -1);
					if (YoldaGuide.pending() != null) return "durağa varılınca bitmedi";
					if (!YoldaGuide.active()) return "durakta yol tarifi kesildi";
					YoldaGuide.start(a.getContext(), p, "Ev");
					YoldaGuide.feed(a.getContext(), YoldaRoute.at(p, 902)[0], YoldaRoute.at(p, 902)[1], 14, -1);
					return "";
				});
				if (!st.isEmpty()) fails.add(nm + ": " + st);
				stopPanel(nm, twice, p, fails);
				// trafik yoklaması: ikinci yol 6 dakika kısa çıktı; kart sığar, kabul edilince yol değişir
				YoldaRoute.Plan quick = new YoldaRoute.Plan("Ev", fr.pts(), fr.cum(), fr.meters(), 1000, 0, true, fr.steps(), List.of(), List.of(), 0, "Harem Sahil Yolu");
				onMain(a -> {
					YoldaGuide.found(a.getContext(), List.of(p, quick), 0, 1440, false);
					YoldaGuide.feed(a.getContext(), YoldaRoute.at(p, 905)[0], YoldaRoute.at(p, 905)[1], 14, -1);
					return null;
				});
				android.os.SystemClock.sleep(900);
				if (YoldaGuide.offer() == null) fails.add(nm + ": hızlı yol önerilmedi");
				onMain(a -> {
					me.aap.fermata.ui.view.YoldaStyle.toast(a.getContext(), "Yoğurtçu Şükrü Sokağı için yol hesaplanıyor", 4000);
					return null;
				});
				android.os.SystemClock.sleep(1500);
				navShot(nm + "_4oneri", "DRIVE", fails);
				String hid = onMain(a -> { // bilgi yazısı yeni yol sorusunun düğmelerine biniyordu
					View box = a.findViewById(R.id.main_activity).findViewWithTag("yolda_toast"), ask = a.findViewById(R.id.main_activity).findViewWithTag(me.aap.fermata.ui.view.YoldaStyle.KEEP_BESIDE);
					if ((box == null) || (ask == null) || !ask.isShown()) return "";
					android.graphics.Rect boxAt = new android.graphics.Rect(), askAt = new android.graphics.Rect();
					box.getGlobalVisibleRect(boxAt);
					ask.getGlobalVisibleRect(askAt);
					if (android.graphics.Rect.intersects(boxAt, askAt)) return "bilgi yazısı soruyu kapatıyor " + boxAt + " " + askAt;
					View map = nav(a).mapForTest();
					float[] car = nav(a).mapForTest().carAt();
					if (car == null) return "";
					int[] m = box(map);
					int r = Math.round(12 * a.getContext().getResources().getDisplayMetrics().density), x = m[0] + Math.round(car[0]), y = m[1] + Math.round(car[1]);
					android.graphics.Rect carAt = new android.graphics.Rect(x - r, y - r, x + r, y + r);
					return android.graphics.Rect.intersects(boxAt, carAt) ? ("bilgi yazısı araç okunun üstünde " + boxAt + " " + carAt) : "";
				});
				if (!hid.isEmpty()) fails.add(nm + ": " + hid);
				// trafik arttı, başka yol yok: varışın geciktiği yazılır
				onMain(a -> {
					YoldaGuide.start(a.getContext(), p, "Ev");
					YoldaGuide.feed(a.getContext(), YoldaRoute.at(p, 902)[0], YoldaRoute.at(p, 902)[1], 14, -1);
					YoldaGuide.found(a.getContext(), List.of(p), 0, p.seconds() - 480, false);
					YoldaGuide.feed(a.getContext(), YoldaRoute.at(p, 905)[0], YoldaRoute.at(p, 905)[1], 14, -1);
					return null;
				});
				android.os.SystemClock.sleep(700);
				if (!me.aap.fermata.ui.view.YoldaStyle.lastToast.contains("varış 8 dk geç")) fails.add(nm + ": gecikme yazılmadı: " + me.aap.fermata.ui.view.YoldaStyle.lastToast);
				String bar = onMain(a -> YoldaGuide.arrival());
				String said = me.aap.fermata.ui.view.YoldaStyle.lastToast.replaceAll(".*, ", "");
				if (!bar.equals(said)) fails.add(nm + ": uyarı " + said + " diyor, çubukta " + bar);
				if (!onMain(a -> painted(nav(a).overForTest(), bar, 0xFFFFC46B))) fails.add(nm + ": varış saati sarı değil");
				navShot(nm + "_4gecikme", "DRIVE", fails);
				onMain(a -> {
					YoldaGuide.found(a.getContext(), List.of(p, quick), 0, 1440, false);
					return null;
				});
				String told = onMain(a -> { // aynı öneri sesle de kabul edilir, sorular yanıtlanır
					if (!YoldaGuide.tell("eta").contains("kaldı. Varış ")) return "ne kadar kaldı: " + YoldaGuide.tell("eta");
					if (!YoldaVoice.handle(a, List.of("yola geç"))) return "yola geç anlaşılmadı";
					if ((YoldaGuide.offer() != null) || (YoldaGuide.plan() != quick)) return "yola geç yolu değiştirmedi";
					YoldaGuide.start(a.getContext(), p, "Ev");
					YoldaGuide.feed(a.getContext(), YoldaRoute.at(p, 902)[0], YoldaRoute.at(p, 902)[1], 14, -1);
					YoldaGuide.found(a.getContext(), List.of(p, quick), 0, 1440, false);
					return (YoldaGuide.offer() == null) ? "yeniden önerilmedi" : "";
				});
				if (!told.isEmpty()) fails.add(nm + ": " + told);
				onMain(a -> {
					YoldaGuide.refuse();
					YoldaGuide.found(a.getContext(), List.of(p, quick), 0, 1440, false);
					return null;
				});
				if (YoldaGuide.offer() != null) fails.add(nm + ": geri çevrilen yol hemen yeniden önerildi");
				android.os.SystemClock.sleep(400);
				onMain(a -> {
					me.aap.fermata.ui.view.YoldaStyle.toast(a.getContext(), "Bilgi yazısı radar mesafesini kapatmasın", 4000);
					return null;
				});
				android.os.SystemClock.sleep(700);
				String over = onMain(a -> { // dar ekranda "810 m" yazısının üstüne düşüyordu
					View root = a.findViewById(R.id.main_activity);
					View box = root.findViewWithTag("yolda_toast"), pill = root.findViewWithTag(me.aap.fermata.ui.view.YoldaStyle.KEEP_CLEAR);
					if (box == null) return "bilgi yazısı çıkmadı";
					float[] car = nav(a).mapForTest().carAt();
					if (car != null) { // 1 Oca: dik telefonda "Trafik arttı" yazısı araç okunun üstündeydi
						int[] b = box(box), m = box(nav(a).mapForTest());
						float x = m[0] + car[0], y = m[1] + car[1], r = 12 * a.getContext().getResources().getDisplayMetrics().density;
						if ((x + r > b[0]) && (x - r < b[2]) && (y + r > b[1]) && (y - r < b[3])) return "bilgi yazısı araç okunun üstünde " + Math.round(y) + java.util.Arrays.toString(b);
					}
					if ((pill == null) || !pill.isShown()) return "";
					android.graphics.Rect boxAt = new android.graphics.Rect(), farAt = new android.graphics.Rect();
					box.getGlobalVisibleRect(boxAt);
					pill.getGlobalVisibleRect(farAt);
					return android.graphics.Rect.intersects(boxAt, farAt) ? ("bilgi yazısı radar mesafesini kapatıyor " + boxAt + " " + farAt) : "";
				});
				if (!over.isEmpty()) fails.add(nm + ": " + over);
				navShot(nm + "_4bilgi", "DRIVE", fails);
				boolean moved = onMain(a -> {
					YoldaGuide.found(a.getContext(), List.of(p, quick), 0, 1440, true);
					YoldaGuide.accept(a.getContext());
					boolean ok = YoldaGuide.plan() == quick;
					YoldaGuide.start(a.getContext(), p, "Ev"); // sınamanın kalanı ilk yolda
					YoldaGuide.feed(a.getContext(), YoldaRoute.at(p, 890)[0], YoldaRoute.at(p, 890)[1], 14, -1);
					return ok;
				});
				if (!moved) fails.add(nm + ": önerilen yola geçilmedi");
				// otopark: yolun başı 150 m ötede, yaklaşırken yeniden hesaplanmaz; yola noktalı çizgi çizilir
				for (int i = 0; i < 5; i++) {
					double[] q = YoldaRoute.at(p, 890);
					double side = Math.toRadians(q[2] + 90), m = 150 - i * 8;
					boolean first = i == 0;
					onMain(a -> {
						if (first) { // önceki yolculuktan kalan bayat konum yolun başını bozmasın (tam koşuda düşmüştü)
							YoldaRadar.lat = 41.01;
							YoldaRadar.lon = 28.98;
							YoldaRadar.fixAt = 0;
							YoldaGuide.start(a.getContext(), p, "Ev");
						}
						YoldaGuide.feed(a.getContext(), q[0] + m * Math.cos(side) / 111_320, q[1] + m * Math.sin(side) / (111_320 * Math.cos(Math.toRadians(q[0]))), 2, q[2]);
						return null;
					});
					android.os.SystemClock.sleep(700);
				}
				if (YoldaGuide.apart() <= 0) fails.add(nm + ": yola çıkış uzaklığı yok");
				if (YoldaGuide.rerouting()) fails.add(nm + ": otoparkta yol yeniden hesaplandı");
				navShot(nm + "_4otopark", "DRIVE", fails);
				onMain(a -> {
					YoldaGuide.feed(a.getContext(), YoldaRoute.at(p, 890)[0], YoldaRoute.at(p, 890)[1], 14, -1);
					return null;
				});
				// öndeki yoğunluk: dönüş kartının altında tam yazılır
				onMain(a -> {
					YoldaGuide.start(a.getContext(), thin, "Ev");
					YoldaGuide.feed(a.getContext(), YoldaRoute.at(p, 890)[0], YoldaRoute.at(p, 890)[1], 14, -1);
					return null;
				});
				android.os.SystemClock.sleep(900);
				if (!onMain(a -> {
					List<TextView> tv = new ArrayList<>();
					collect(a.getActiveFragment().getView(), tv);
					for (TextView t : tv) if (t.isShown() && t.getText().toString().replace('\u00a0', ' ').endsWith("sonra yol çalışması, +4 dk")) return true;
					return false;
				})) fails.add(nm + ": öndeki yoğunluk yazmıyor");
				navShot(nm + "_4trafik", "DRIVE", fails);
				// varış saatine dokununca kalan yol bütünüyle, kartların dışında; yeniden dokununca araca döner
				onMain(a -> byDesc(nav(a).overForTest(), "Kalan yolun tamamını göster").performClick());
				android.os.SystemClock.sleep(1600);
				String whole = onMain(a -> {
					me.aap.fermata.ui.view.YoldaMap m = nav(a).mapForTest();
					if (m.isFollowing()) return "harita aracı izlemeyi sürdürdü";
					double[] z = YoldaRoute.at(p, p.meters()), y = YoldaRoute.at(p, 890);
					ViewGroup g = (ViewGroup) nav(a).overForTest();
					StringBuilder b = new StringBuilder();
					float[] c0 = m.onScreen(z[0], z[1]), c1 = m.onScreen(y[0], y[1]);
					if (Math.max(Math.abs(c0[0] - c1[0]) / m.aw(), Math.abs(c0[1] - c1[1]) / m.ah()) < .4f) b.append("yol küçücük ");
					for (float[] q : new float[][]{m.onScreen(z[0], z[1]), m.onScreen(y[0], y[1])}) {
						if ((q[0] < 0) || (q[1] < 0) || (q[0] > m.aw()) || (q[1] > m.ah())) b.append("yolun ucu ekran dışında ");
						for (int i = 0; i < g.getChildCount(); i++) {
							View v = g.getChildAt(i);
							if (v.isShown() && (q[0] > v.getLeft()) && (q[0] < v.getRight()) && (q[1] > v.getTop()) && (q[1] < v.getBottom())) b.append("yolun ucu ").append(i).append(". kartın altında ");
						}
					}
					return b.toString();
				});
				if (!whole.isEmpty()) fails.add(nm + " bütün yol: " + whole);
				navShot(nm + "_4butunyol", "DRIVE", fails);
				if (!onMain(a -> {
					if (!nav(a).mapForTest().isFollowing()) byDesc(nav(a).overForTest(), "Kalan yolun tamamını göster").performClick();
					return nav(a).mapForTest().isFollowing() && byDesc(nav(a).overForTest(), "Başka yollar").isShown();
				})) fails.add(nm + ": bütün yoldan araca dönülmedi");
				onMain(a -> {
					YoldaGuide.start(a.getContext(), p, "Ev");
					YoldaGuide.feed(a.getContext(), YoldaRoute.at(p, 890)[0], YoldaRoute.at(p, 890)[1], 14, -1);
					return null;
				});
				if (YoldaGuide.apart() != 0) fails.add(nm + ": yola çıkınca noktalı çizgi kalktı sayılmadı");
				if (!onMain(a -> YoldaGuide.active() && (Math.abs(YoldaGuide.progress() - 890) < 40))) fails.add(nm + ": konum yola oturmadı " + YoldaGuide.progress());
				onMain(a -> a.showFragment(R.id.home_fragment));
				android.os.SystemClock.sleep(1800);
				shot(nm + "_5serit");
				if (YoldaMapsNav.guide() == null) fails.add(nm + ": sayfadan çıkınca tarif kesildi");
				onMain(a -> a.showFragment(R.id.yolda_nav_fragment));
				android.os.SystemClock.sleep(900);
				if (!"DRIVE".equals(onMain(a -> nav(a).modeForTest()))) fails.add(nm + ": dönünce sürüş ekranı yok");
				double[] e = YoldaRoute.at(p, p.meters());
				onMain(a -> {
					YoldaGuide.feed(a.getContext(), e[0], e[1], 1, 0);
					return null;
				});
				android.os.SystemClock.sleep(900);
				if (!YoldaGuide.there()) fails.add(nm + ": varış sayılmadı");
				if (!"DRIVE".equals(onMain(a -> nav(a).modeForTest()))) fails.add(nm + ": varınca tarif kendiliğinden kapandı");
				navShot(nm + "_6vardin", "DRIVE", fails);
				if (!onMain(a -> (byDesc(nav(a).overForTest(), "Yakındaki otoparklar") != null) && (byDesc(nav(a).overForTest(), "Başka yollar") == null))) fails.add(nm + ": varınca düğmeler değişmedi");
				onMain(a -> { // vardıktan sonra uzaklaşınca da kapanmaz, yeni yol aramaz
					double[] q0 = YoldaRoute.at(p, p.meters() - 900);
					YoldaGuide.feed(a.getContext(), q0[0], q0[1], 12, 0);
					return null;
				});
				if (!YoldaGuide.there() || YoldaGuide.rerouting()) fails.add(nm + ": varıştan sonra uzaklaşınca tarif değişti");
				onMain(a -> byDesc(nav(a).overForTest(), "Yol tarifini bitir").performClick());
				android.os.SystemClock.sleep(700);
				if (YoldaGuide.active()) fails.add(nm + ": bitir düğmesi bitirmedi");
				if (!"EXPLORE".equals(onMain(a -> nav(a).modeForTest()))) fails.add(nm + ": bitirince keşfe dönmedi");
				onMain(a -> {
					YoldaMapsNav.reset();
					return null;
				});
			}
		} finally {
			me.aap.fermata.ui.view.YoldaMap.setAngle(ctx(), 0);
			YoldaTrip.putForTest(ctx(), null);
			np.edit().putString("nav_work", job).commit();
			me.aap.fermata.ui.view.YoldaMap.setTone(ctx(), 0);
			np.edit().putString("nav_recent", rec).commit();
			onMain(a -> {
				YoldaGuide.forget();
				YoldaMapsNav.reset();
				return null;
			});
			YoldaRadar.ignoreGps = gps;
			shell("settings put global animator_duration_scale 0");
			shell("wm size reset");
			shell("wm density reset");
			me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), "classic");
		}
		assertTrue(String.join("\n", fails), fails.isEmpty());
	}

	/** Harita kendi motorumuzdan mı çiziliyor: yazıları var, sürerken yakındaki binalar yükseliyor, yazılar yerinde. */
	private void mapCheck(String nm, boolean drive, List<String> fails) {
		String r = "";
		for (int i = 0; i < 12; i++) { // yavaş ağda veri gecikebilir
			r = onMain(a -> {
				me.aap.fermata.ui.view.YoldaMap m = nav(a).mapForTest();
				if (m == null) return "harita yok";
				android.util.Log.i("HARITA", nm + " yazi=" + m.shownLabels() + " bina=" + m.shownBlocks() + " fark=" + m.projectionError());
				if (m.projectionError() > 1.5f) return "yazılar haritadan kayık: " + m.projectionError() + " px";
				if (m.shownLabels().isEmpty()) return "haritada yazı yok";
				boolean lean = me.aap.fermata.ui.view.YoldaMap.angle(ctx()) == 0; // düz bakışta bina yükselmez
				return (drive && lean && (m.shownBlocks() == 0)) ? "binalar yükselmedi" : "";
			});
			if (r.isEmpty()) return;
			android.os.SystemClock.sleep(1000);
		}
		fails.add(nm + ": " + r);
	}

	/**
	 * Kullanıcı isteği (27 Ara): Radyo, TV, YouTube ve Müzik de navigasyon kartı gibi. Sahne sığar, düğmeler 48 dp, TV ve
	 * Radyo'da ad kesilmez; "Sonraki öneri" gerçekten ilerletir; arama kutusunun üstünde dönen halka kalmaz.
	 */
	@Test
	public void sahneler() {
		List<String> fails = new ArrayList<>();
		Object[][] pages = {{"radyo", R.id.yolda_channels_fragment}, {"tv", R.id.yolda_channels_fragment}, {"youtube", R.id.yolda_youtube}, {"muzik", R.id.yolda_music}};
		try {
			shell("settings put global animator_duration_scale 1");
			for (String[] k : new String[][]{{"859x396", "metal"}, {"800x480", "liquid"}, {"640x480", "lens"}, {"360x740", "metal"}}) {
				boolean tall = k[0].startsWith("360");
				if (tall) {
					shell("wm size 720x1480");
					shell("wm density 320");
				} else carSize(k[0]);
				me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), k[1]);
				if (!tall) setCarView("tek");
				if (scenario != null) scenario.close();
				scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(tall ? ActivityInfo.SCREEN_ORIENTATION_PORTRAIT : ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
				waitIdle(5000);
				for (Object[] pg : pages) {
					String nm = "sahne_" + k[0] + "_" + k[1] + "_" + pg[0];
					boolean ch = (int) pg[1] == R.id.yolda_channels_fragment;
					onMain(a -> {
						if (ch) ChannelsFragment.openSegment(a, "radyo".equals(pg[0]));
						else a.showFragment((int) pg[1]);
						return null;
					});
					boolean ok = waitFor(15_000, () -> onMain(a -> {
						me.aap.fermata.ui.view.YoldaStage s = stage(a);
						return (s != null) && s.isShown() && s.readyForTest();
					}));
					android.os.SystemClock.sleep(1500);
					shot(nm);
					if (!ok) { // ağdan liste gelmediyse yalnız kanal sayfaları hata (onların listesi cihazda)
						if (ch) fails.add(nm + ": sahne yok");
						continue;
					}
					String why = onMain(a -> {
						me.aap.fermata.ui.view.YoldaStage s = stage(a);
						StringBuilder b = new StringBuilder(inside(s, a.getYoldaRail())).append(small(s));
						if (ch) b.append(cutText(s));
						b.append(seams(s)).append(clipped(s)).append(brokenWords(a.getActiveFragment().getView()));
						if ((s.coverForTest() >= 0) && (s.coverForTest() < 80)) b.append("kapak küçük: ").append(s.coverForTest()).append(" dp ");
						if (spinning(a.findViewById(R.id.main_activity))) b.append("dönen halka görünüyor ");
						return b.toString();
					});
					if (!why.isEmpty()) fails.add(nm + ": " + why);
					int was = onMain(a -> stage(a).index()), size = onMain(a -> stage(a).size());
					onMain(a -> {
						stage(a).step(1);
						return null;
					});
					android.os.SystemClock.sleep(250);
					shot(nm + "_gecis");
					android.os.SystemClock.sleep(2500);
					int now = onMain(a -> stage(a).index());
					if ((size > 1) && (now != (was + 1) % size)) fails.add(nm + ": ilerlemedi " + was + " → " + now + "/" + size);
					shot(nm + "_sonraki");
				}
			}
		} finally {
			shell("settings put global animator_duration_scale 0");
			shell("wm size reset");
			shell("wm density reset");
			me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), "classic");
		}
		assertTrue(String.join("\n", fails), fails.isEmpty());
	}

	/** Yol tarifi şeridi alanı daraltınca da sahnenin düğmesi tam görünür, arama kutusunun altında kalmaz (27 Ara). */
	@Test
	public void sahneYolSeridiyle() {
		List<String> fails = new ArrayList<>();
		try {
			for (String[] k : new String[][]{{"800x384", "metal"}, {"859x396", "liquid"}}) {
				carSize(k[0]);
				me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), k[1]);
				setCarView("tek");
				if (scenario != null) scenario.close();
				scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
				waitIdle(5000);
				onMain(a -> {
					YoldaMapsNav.simulate("300 m", "Atatürk Caddesi'ne sağa dönün", "18 dk · 12 km · Varış 14:32");
					return null;
				});
				for (int pg = 0; pg < 4; pg++) {
					int page = pg;
					String nm = "sahne_serit_" + k[0] + "_" + new String[]{"radyo", "tv", "youtube", "muzik"}[pg];
					onMain(a -> {
						if (page < 2) ChannelsFragment.openSegment(a, page == 0);
						else a.showFragment((page == 2) ? R.id.yolda_youtube : R.id.yolda_music);
						return null;
					});
					boolean ok = waitFor(15_000, () -> onMain(a -> {
						me.aap.fermata.ui.view.YoldaStage s = stage(a);
						return (s != null) && s.isShown() && s.readyForTest();
					}));
					android.os.SystemClock.sleep(1500);
					shot(nm);
					if (!ok) {
						if (page < 2) fails.add(nm + ": sahne yok");
						continue;
					}
					String why = onMain(a -> {
						if (!me.aap.fermata.ui.view.YoldaNavStrip.isShown(a)) return "yol şeridi yok";
						View b = byDesc(stage(a), (page == 0) ? "Dinle" : (page == 3) ? "Çal" : "İzle");
						if ((b == null) && (page == 3)) b = byDesc(stage(a), "Durdur"); // önceki testin şarkısı çalıyor olabilir
						if (b == null) return "düğme yok";
						android.graphics.Rect r = new android.graphics.Rect();
						if (!b.getGlobalVisibleRect(r) || (r.height() < b.getHeight() - 2)) return "düğme kesik " + r.height() + "/" + b.getHeight();
						List<View> all = new ArrayList<>();
						collectAll(a.getActiveFragment().getView(), all);
						for (View v : all) {
							if (!(v instanceof android.widget.EditText) || !v.isShown()) continue;
							android.graphics.Rect q = new android.graphics.Rect();
							if (v.getGlobalVisibleRect(q) && android.graphics.Rect.intersects(r, q)) return "düğme arama kutusunun altında";
						}
						return "";
					});
					if (!why.isEmpty()) fails.add(nm + ": " + why);
				}
			}
		} finally {
			onMain(a -> {
				YoldaMapsNav.reset();
				return null;
			});
			me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), "classic");
		}
		assertTrue(String.join("\n", fails), fails.isEmpty());
	}

	/** Ana ekrandaki TV, Radyo, YouTube ve Müzik kartları: destede sahne, Pano ve Tek Cam'da kendi resimleri; yazılar kesilmez. */
	@Test
	public void medyaKartlari() {
		List<String> fails = new ArrayList<>();
		String[] types = {YoldaDeck.TV, YoldaDeck.RADIO, YoldaDeck.YOUTUBE, YoldaDeck.MUSIC, YoldaDeck.WEATHER, YoldaDeck.RADAR};
		android.content.SharedPreferences sp = prefs();
		String[] keep = {YoldaDeckFragment.PREF_DECK, "phone_order", "ytm_recent", "yt_recent", "yt_picks"};
		java.util.Map<String, String> old = new java.util.HashMap<>();
		for (String k : keep) old.put(k, sp.getString(k, null));
		int size = sp.getInt(YoldaDeckFragment.PREF_PANO_SIZE, 1);
		try {
			YoldaDeck d = new YoldaDeck();
			List<YoldaDeck.Card> l = new ArrayList<>();
			for (String t : types) l.add(YoldaDeck.builtIn(t));
			d.setOrder(l);
			List<YtMusic.Track> tr = new ArrayList<>();
			String[][] v = {{"dQw4w9WgXcQ", "Never Gonna Give You Up", "Rick Astley"}, {"9bZkp7q19f0", "Gangnam Style", "PSY"}, {"kJQP7kiw5Fk", "Despacito", "Luis Fonsi"},
					{"jNQXAC9IVRw", "Me at the zoo", "jawed"}};
			for (String[] x : v) tr.add(new YtMusic.Track("https://www.youtube.com/watch?v=" + x[0], x[1], x[2], "https://i.ytimg.com/vi/" + x[0] + "/hqdefault.jpg", 212));
			String js = MusicFragment.encode(tr, 9);
			onlyTheseCards();
			sp.edit().putString(YoldaDeckFragment.PREF_DECK, d.encode()).putString("phone_order", new org.json.JSONArray(java.util.Arrays.asList(types)).toString())
					.putString("ytm_recent", js).putString("yt_recent", MusicFragment.encode(tr.subList(1, 3), 9)).putString("yt_picks", js)
					.putLong("yt_picks_at", System.currentTimeMillis()).commit(); // arkada tazelenmesin
			carSize("859x396");
			if (scenario == null) scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
			waitIdle(3000);
			java.util.concurrent.atomic.AtomicBoolean ready = new java.util.concurrent.atomic.AtomicBoolean();
			onMain(a -> { // son izlenen ve dinlenenler: listedeki gerçek kanallar
				a.getLib().getItem("TV").main().onCompletion((r, e) -> {
					if (r instanceof me.aap.fermata.media.lib.MediaLib.BrowsableItem b) b.getPlayableChildren(true).main().onCompletion((c, e2) -> {
						int tv = 0, rd = 0;
						if (c != null) for (me.aap.fermata.media.lib.MediaLib.PlayableItem pi : c) {
							boolean radio = "Radyo".equals(ChannelsFragment.groupOf(pi));
							if (radio ? (rd++ >= 4) : (tv++ >= 4)) continue;
							YoldaPlayHistory.add(a.getContext(), pi.getId(), pi.getName(), radio ? "Radyo" : "TV", null, 0, 0);
						}
						ready.set(true);
					});
				});
				return null;
			});
			if (!waitFor(20_000, ready::get)) fails.add("kanal listesi gelmedi");
			shell("settings put global animator_duration_scale 1");
			for (String[] k : new String[][]{{"859x396", "metal", "tek", "2"}, {"859x396", "metal", "tek", "1"}, {"800x480", "liquid", "pano", "1"}, {"859x396", "metal", "deck", "1"}, {"800x480", "liquid", "deck", "1"}}) {
				String nm = k[2] + k[3] + "_" + k[0] + "_" + k[1];
				carSize(k[0]);
				sp.edit().putInt(YoldaDeckFragment.PREF_PANO_SIZE, Integer.parseInt(k[3])).commit();
				me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), k[1]);
				setCarView(k[2]);
				if (scenario != null) scenario.close();
				scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
				waitIdle(6000);
				boolean deck = k[2].equals("deck");
				if (deck) onMain(a -> { // deste kaldığı kartta açılıyor
					((YoldaDeckFragment) a.getActiveFragment()).scrollToCard(0);
					return null;
				});
				for (int page = 0; page < (deck ? 4 : 2); page++) {
					android.os.SystemClock.sleep(3500);
					shot("medya_" + nm + "_" + page);
					if (deck && (page < 3)) {
						boolean has = onMain(a -> stageShown(a.getBody()) != null);
						if (!has) fails.add(nm + "/" + page + ": kartta sahne yok");
						else {
							onMain(a -> {
								stageShown(a.getBody()).step(1);
								return null;
							});
							android.os.SystemClock.sleep(2500);
							shot("medya_" + nm + "_" + page + "_sonraki");
						}
					}
					int pg = page;
					onMain(a -> {
						List<View> in = new ArrayList<>();
						collectAll(a.getBody(), in);
						View best = null;
						for (View x : in) {
							if (!((x instanceof android.widget.ScrollView) || (x instanceof androidx.core.widget.NestedScrollView) || (x instanceof androidx.recyclerview.widget.RecyclerView)) || !x.isShown()) continue;
							if ((best == null) || (x.getWidth() * x.getHeight() > best.getWidth() * best.getHeight())) best = x;
						}
						if (best instanceof androidx.recyclerview.widget.RecyclerView r) r.smoothScrollToPosition(pg + 1);
						else if (best != null) best.scrollBy(0, best.getHeight() - 20);
						return null;
					});
				}
			}
		} finally {
			android.content.SharedPreferences.Editor e = sp.edit();
			for (String k : keep) e.putString(k, old.get(k));
			e.putInt(YoldaDeckFragment.PREF_PANO_SIZE, size).commit();
			shell("settings put global animator_duration_scale 0");
			shell("wm size reset");
			shell("wm density reset");
			me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), "classic");
		}
		assertTrue(String.join("\n", fails), fails.isEmpty());
	}

	/**
	 * Kullanıcı istekleri (27 Ara): Trafik, Park, Eczane ve Şarj kartında Yolda'nın haritası; navigasyonda ve kartlarda
	 * "Yolda / Google" seçimi. Google seçilince sayfada Google haritası açılır, Yolda'ya dönünce kendi haritamız gelir.
	 */
	@Test
	public void haritaSecimi() throws Exception {
		List<String> fails = new ArrayList<>();
		boolean gps = YoldaRadar.ignoreGps;
		String js;
		try (java.io.InputStream in = InstrumentationRegistry.getInstrumentation().getContext().getAssets().open("rota_test.json")) {
			js = new java.util.Scanner(in, "UTF-8").useDelimiter("\\A").next();
		}
		String ev = "Deneme Mahallesi";
		YoldaRoute.Plan r0 = YoldaRoute.parseOsrm(js, ev).get(0);
		YoldaRoute.Plan p = new YoldaRoute.Plan(ev, r0.pts(), r0.cum(), r0.meters(), 1440, 360, true, r0.steps(),
				List.of(new YoldaRoute.Jam(1250, 1900, 1), new YoldaRoute.Jam(1900, 2300, 2)), List.of());
		double[] s0 = YoldaRoute.at(p, 0);
		String[] types = {YoldaDeck.TRAFFIC, YoldaDeck.PARK, YoldaDeck.CHARGER, YoldaDeck.WEATHER};
		android.content.SharedPreferences np = ctx().getSharedPreferences(me.aap.fermata.ui.view.YoldaStyle.PREFS, Context.MODE_PRIVATE), sp = prefs();
		String home = np.getString("nav_home", null), work = np.getString("nav_work", null), deck = sp.getString(YoldaDeckFragment.PREF_DECK, null),
				order = sp.getString("phone_order", null);
		int size = sp.getInt(YoldaDeckFragment.PREF_PANO_SIZE, 1);
		List<YoldaNearby.Spot> chargers = NearbyFragment.lastChargers;
		java.lang.reflect.Field ef = YoldaDeckFragment.class.getDeclaredField("trafficEta"), af = YoldaDeckFragment.class.getDeclaredField("trafficAskedAt");
		ef.setAccessible(true);
		af.setAccessible(true);
		@SuppressWarnings("unchecked") java.util.Map<String, YoldaTraffic.Eta> eta = (java.util.Map<String, YoldaTraffic.Eta>) ef.get(null);
		try {
			YoldaDeck d = new YoldaDeck();
			List<YoldaDeck.Card> l = new ArrayList<>();
			for (String t : types) l.add(YoldaDeck.builtIn(t));
			d.setOrder(l);
			onlyTheseCards();
			sp.edit().putString(YoldaDeckFragment.PREF_DECK, d.encode()).putString("phone_order", new org.json.JSONArray(java.util.Arrays.asList(types)).toString()).commit();
			np.edit().putString("nav_home", ev).remove("nav_work").remove("nav_own").remove("nav_waze").commit();
			af.setLong(null, System.currentTimeMillis()); // gerçek süre sorgusu denemeyi ezmesin
			eta.put(ev, new YoldaTraffic.Eta(24, 9.6, 6, true));
			YoldaCardMap.routeForTest(ev, p);
			YoldaRadar.ignoreGps = true;
			List<YoldaNearby.Spot> sl = new ArrayList<>();
			for (int i = 0; i < 5; i++) sl.add(new YoldaNearby.Spot(new String[]{"ZES Kadıköy", "Eşarj", "Trugo", "Voltrun", "Sharz"}[i],
					s0[0] + .006 * Math.cos(i * 1.7), s0[1] + .009 * Math.sin(i * 1.7), 640 + i * 300, "120 kW"));
			NearbyFragment.lastChargers = sl;
			NearbyFragment.lastChargersAt = System.currentTimeMillis();
			shell("settings put global animator_duration_scale 1");
			for (String[] k : new String[][]{{"859x396", "metal", "deck", "1"}, {"800x480", "liquid", "deck", "1"}, {"640x480", "lens", "deck", "1"}, {"859x396", "metal", "tek", "2"}, {"859x396", "liquid", "tek", "1"}}) {
				String nm = "harita_" + k[2] + k[3] + "_" + k[0] + "_" + k[1];
				carSize(k[0]);
				sp.edit().putInt(YoldaDeckFragment.PREF_PANO_SIZE, Integer.parseInt(k[3])).commit();
				me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), k[1]);
				setCarView(k[2]);
				if (scenario != null) scenario.close();
				scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
				waitIdle(3000);
				onMain(a -> {
					YoldaGuide.feed(a.getContext(), s0[0], s0[1], 0, -1);
					double[] pk = YoldaRoute.at(p, 900);
					double la = YoldaRadar.lat, lo = YoldaRadar.lon;
					YoldaRadar.lat = pk[0];
					YoldaRadar.lon = pk[1];
					YoldaRadar.savePark(a.getContext());
					YoldaRadar.lat = s0[0];
					YoldaRadar.lon = s0[1];
					((YoldaDeckFragment) a.getActiveFragment()).setHomeView(k[2]); // kartlar konumla yeniden kurulsun
					return null;
				});
				boolean deckView = k[2].equals("deck");
				for (int page = 0; page < (deckView ? 3 : 1); page++) {
					android.os.SystemClock.sleep(5000); // kareler insin
					shot(nm + "_" + page);
					String why = onMain(a -> cutText(a.getBody()) + small(a.getBody()));
					if (!why.isEmpty()) fails.add(nm + "/" + page + ": " + why);
					if (!onMain(a -> cardMap(a.getBody()))) fails.add(nm + "/" + page + ": kartta harita yok");
					int pg = page;
					onMain(a -> {
						List<View> in = new ArrayList<>();
						collectAll(a.getBody(), in);
						for (View x : in) if ((x instanceof androidx.recyclerview.widget.RecyclerView r) && r.isShown() && (r.getHeight() > 200)) r.smoothScrollToPosition(pg + 1);
						return null;
					});
				}
			}
			for (String[] k : new String[][]{{"859x396", "metal"}, {"640x480", "lens"}, {"360x740", "metal"}}) {
				String nm = "google_" + k[0] + "_" + k[1];
				boolean tall = k[0].startsWith("360");
				if (tall) {
					shell("wm size 720x1480");
					shell("wm density 320");
				} else carSize(k[0]);
				me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), k[1]);
				if (scenario != null) scenario.close();
				scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(tall ? ActivityInfo.SCREEN_ORIENTATION_PORTRAIT : ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
				waitIdle(4000);
				onMain(a -> {
					YoldaGuide.feed(a.getContext(), s0[0], s0[1], 0, -1);
					NavFragment.openTraffic(a, null);
					return null;
				});
				android.os.SystemClock.sleep(4000);
				navShot(nm + "_1yolda", "EXPLORE", fails);
				String[] real = new String[1]; // Google'ın kendisi de açılır (kullanıcı isteği 27 Ara); testte yalnız çağrı sayılır
				NavFragment.realForTest = x -> real[0] = x;
				pickMap("Google");
				if (real[0] == null) fails.add(nm + ": Google'a dokununca Google Haritalar açılmadı");
				android.os.SystemClock.sleep(9000);
				navShot(nm + "_2google", "EXPLORE", fails);
				String u = onMain(a -> nav(a).googleForTest());
				if (!u.startsWith("https://www.google.com/maps/@")) fails.add(nm + ": Google haritası açılmadı [" + u + "]");
				onMain(a -> {
					NavFragment.openTraffic(a, ev);
					return null;
				});
				android.os.SystemClock.sleep(6000);
				navShot(nm + "_3yol", "EXPLORE", fails);
				u = onMain(a -> nav(a).googleForTest());
				if (!u.contains("/maps/dir/")) fails.add(nm + ": Google'da yol açılmadı [" + u + "]");
				onMain(a -> a.showFragment(R.id.home_fragment));
				android.os.SystemClock.sleep(1500);
				onMain(a -> a.showFragment(R.id.yolda_nav_fragment));
				android.os.SystemClock.sleep(2500);
				if (!onMain(a -> nav(a).googleForTest()).contains("/maps/dir/")) fails.add(nm + ": dönünce Google'daki yol kayboldu");
				pickMap("Yolda");
				android.os.SystemClock.sleep(2500);
				if (!onMain(a -> nav(a).googleForTest()).isEmpty()) fails.add(nm + ": Yolda'ya dönülmedi");
				navShot(nm + "_4geri", "EXPLORE", fails);
			}
		} finally {
			NavFragment.realForTest = null;
			NearbyFragment.lastChargers = chargers;
			YoldaCardMap.routeForTest(ev, null);
			eta.remove(ev);
			YoldaRadar.ignoreGps = gps;
			np.edit().putString("nav_home", home).putString("nav_work", work).remove("nav_own").remove("parks").commit();
			sp.edit().putString(YoldaDeckFragment.PREF_DECK, deck).putString("phone_order", order).putInt(YoldaDeckFragment.PREF_PANO_SIZE, size).commit();
			onMain(a -> {
				YoldaGuide.forget();
				return null;
			});
			shell("settings put global animator_duration_scale 0");
			shell("wm size reset");
			shell("wm density reset");
			me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), me.aap.fermata.ui.view.YoldaGlass.CLASSIC);
		}
		assertTrue(String.join("\n", fails), fails.isEmpty());
	}

	private void pickMap(String name) {
		onMain(a -> {
			View s = nav(a).overForTest().findViewWithTag("harita_secimi");
			List<View> in = new ArrayList<>();
			collectAll(s, in);
			for (View v : in) if ((v instanceof TextView t) && name.contentEquals(t.getText())) v.performClick();
			return null;
		});
	}

	/** Ekranda görünen bir kart haritası var mı. */
	private static boolean cardMap(View root) {
		List<View> in = new ArrayList<>();
		collectAll(root, in);
		Rect r = new Rect();
		for (View v : in) if ((v instanceof YoldaCardMap) && v.isShown() && v.getGlobalVisibleRect(r)) return true;
		return false;
	}

	/** Kullanıcı isteği (27 Ara): ana ekrandaki ilerleme çizgisinden sarma; çalanın kapağına dokununca oynatıcı açılır. */
	@Test
	public void anaEkrandaSarma() {
		List<String> fails = new ArrayList<>();
		int size = prefs().getInt(YoldaDeckFragment.PREF_PANO_SIZE, 1);
		try {
			for (String[] k : new String[][]{{"859x396", "metal", "tek", "2"}, {"800x384", "liquid", "tek", "1"}, {"859x396", "metal", "pano", "1"}, {"640x480", "lens", "tek", "1"}}) {
				String nm = "sarma_" + k[2] + k[3] + "_" + k[0] + "_" + k[1];
				carSize(k[0]);
				prefs().edit().putInt(YoldaDeckFragment.PREF_PANO_SIZE, Integer.parseInt(k[3])).commit();
				me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), k[1]);
				setCarView(k[2]);
				YoldaDeckFragment.songForTest = new String[]{"Gesi Bağları", "Barış Manço"};
				if (scenario != null) scenario.close();
				scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
				waitIdle(4000);
				onMain(a -> {
					me.aap.fermata.ui.view.YoldaArt.forTest(testCover(), true);
					return null;
				});
				android.os.SystemClock.sleep(3500);
				YoldaDeckFragment.lastSeek = -1;
				String why = onMain(a -> {
					me.aap.fermata.ui.view.YoldaSeekLine s = seekLine(a.getBody());
					if (s == null) return "ilerleme çizgisi yok";
					float dn = s.getResources().getDisplayMetrics().density;
					if (s.getHeight() < 43.5f * dn) return "çizginin dokunma alanı " + Math.round(s.getHeight() / dn) + " dp";
					touchSeek(s, android.view.MotionEvent.ACTION_DOWN, .3f);
					touchSeek(s, android.view.MotionEvent.ACTION_MOVE, .75f);
					return "";
				});
				if (!why.isEmpty()) fails.add(nm + ": " + why);
				else {
					shot(nm + "_cekerken");
					onMain(a -> {
						touchSeek(seekLine(a.getBody()), android.view.MotionEvent.ACTION_UP, .75f);
						return null;
					});
					if (Math.abs(YoldaDeckFragment.lastSeek - .75f) > .05f) fails.add(nm + ": sarma " + YoldaDeckFragment.lastSeek);
				}
				shot(nm);
				why = onMain(a -> {
					View c = byDesc(a.getBody(), "Çalanın kapağı: oynatıcıyı aç");
					if (c == null) return "kapağa dokunulmuyor";
					c.performClick();
					return "";
				});
				android.os.SystemClock.sleep(1200);
				if (!why.isEmpty()) fails.add(nm + ": " + why);
				else if (!onMain(me.aap.fermata.ui.view.YoldaNowPlaying::isShown)) fails.add(nm + ": kapağa dokununca oynatıcı açılmadı");
			}
		} finally {
			YoldaDeckFragment.songForTest = null;
			prefs().edit().putInt(YoldaDeckFragment.PREF_PANO_SIZE, size).commit();
			onMain(a -> {
				me.aap.fermata.ui.view.YoldaArt.forTest(null, false);
				me.aap.fermata.ui.view.YoldaNowPlaying.hide(a);
				return null;
			});
			me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), me.aap.fermata.ui.view.YoldaGlass.CLASSIC);
			setCarView("deck");
		}
		assertTrue(String.join("\n", fails), fails.isEmpty());
	}

	private static me.aap.fermata.ui.view.YoldaSeekLine seekLine(View root) {
		List<View> in = new ArrayList<>();
		collectAll(root, in);
		for (View v : in) if ((v instanceof me.aap.fermata.ui.view.YoldaSeekLine s) && s.isShown() && (s.getWidth() > 0)) return s;
		return null;
	}

	private static void touchSeek(View v, int act, float f) {
		long t = android.os.SystemClock.uptimeMillis();
		android.view.MotionEvent e = android.view.MotionEvent.obtain(t, t, act, v.getWidth() * f, v.getHeight() / 2f, 0);
		v.dispatchTouchEvent(e);
		e.recycle();
	}

	/** Sözcüğün ortasından alt satıra bölünen yazılar ("Yolculu / k", "TRT F / M"). */
	private static String brokenWords(@androidx.annotation.Nullable View root) {
		if (root == null) return "";
		StringBuilder b = new StringBuilder();
		List<View> in = new ArrayList<>();
		collectAll(root, in);
		for (View v : in) if ((v instanceof TextView t) && t.isShown() && (t.getLayout() != null)) {
			CharSequence s = t.getLayout().getText();
			int n = Math.min(t.getLayout().getLineCount(), Math.max(1, t.getMaxLines()));
			for (int i = 0; i < n - 1; i++) {
				int e = t.getLayout().getLineEnd(i);
				if ((e > 0) && (e < s.length()) && Character.isLetter(s.charAt(e - 1)) && Character.isLetter(s.charAt(e))) {
					b.append("bölünen sözcük: ").append(s).append(' ');
					break;
				}
			}
		}
		return b.toString();
	}

	private static boolean reelFades(me.aap.fermata.ui.view.YoldaStage s) {
		return s.findViewWithTag("sahne").isHorizontalFadingEdgeEnabled();
	}

	/** Sahnenin yazıları kendi kutusunda kesik mi, sayfa başlığındaki düğmeler ekrana sığıyor mu. */
	private static String clipped(me.aap.fermata.ui.view.YoldaStage s) {
		StringBuilder b = new StringBuilder();
		List<View> in = new ArrayList<>();
		collectAll(s, in);
		for (View v : in) if ((v instanceof TextView t) && t.isShown() && (t.getLayout() != null) && (t.length() > 0) && (t.getParent() instanceof View p)
				&& ((t.getHeight() < t.getLayout().getLineBottom(Math.min(t.getLayout().getLineCount(), Math.max(1, t.getMaxLines())) - 1) - 1) || (t.getBottom() > p.getHeight() + 1) || (t.getTop() < -1)))
			b.append("kesik yazı: ").append(t.getText()).append(' ');
		in.clear();
		collectAll(s.getRootView(), in);
		for (View v : in) if ((v instanceof TextView t) && t.isShown() && "Tam site".contentEquals(t.getText())) {
			android.graphics.Rect r = new android.graphics.Rect();
			if (!t.getGlobalVisibleRect(r) || (r.width() < t.getWidth() - 1)) b.append("başlıkta kesik düğme: ").append(t.getText()).append(' ');
			if (t.getLayout().getLineCount() > 1) b.append("iki satır düğme: ").append(t.getText()).append(' ');
		}
		return b.toString();
	}

	/** Sahne sayfanın camına karışır: zemini opak değil, ışığında ve resimlerinde birden kesilen kenar yok (27 Ara). */
	private static String seams(me.aap.fermata.ui.view.YoldaStage s) {
		StringBuilder b = new StringBuilder();
		View back = s.back();
		int w = back.getWidth(), h = back.getHeight();
		if ((w <= 0) || (h <= 0)) return "zemin ölçülmedi ";
		android.graphics.Bitmap bm = android.graphics.Bitmap.createBitmap(w, h, android.graphics.Bitmap.Config.ARGB_8888);
		try {
			back.draw(new android.graphics.Canvas(bm));
		} catch (IllegalArgumentException ex) { // resim ekran kartı belleğinde: yazılımla çizilemez
			android.util.Log.i("SAHNE", "zemin ölçülemedi: " + ex.getMessage());
			return "";
		}
		int[] px = new int[w * h];
		bm.getPixels(px, 0, w, 0, 0, w, h);
		bm.recycle();
		long sum = 0;
		int jump = 0, jx = 0, jy = 0, low = 0;
		for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
			int a = px[y * w + x] >>> 24;
			sum += a;
			if (y == h - 1) low = Math.max(low, a);
			int d = Math.max((x > 0) ? Math.abs(a - (px[y * w + x - 1] >>> 24)) : 0, (y > 0) ? Math.abs(a - (px[(y - 1) * w + x] >>> 24)) : 0);
			if (d > jump) {
				jump = d;
				jx = x;
				jy = y;
			}
		}
		long mean = sum / px.length;
		boolean film = (h > w) && !reelFades(s); // dar sayfada sinema resmi: içeriğin kendisi
		if (mean > (film ? 215 : 190)) b.append("zemin opak (").append(mean).append(") ");
		if (low > 190) b.append("altta opak (").append(low).append(") ");
		if (jump > 12) b.append("zeminde kesik kenar ").append(jump).append(" @").append(jx).append(',').append(jy).append(' ');
		View reel = s.findViewWithTag("sahne");
		if (reel.isHorizontalFadingEdgeEnabled() && (reel.getWidth() > 0) && (reel.getHeight() > 0)) {
			w = reel.getWidth();
			h = reel.getHeight();
			bm = android.graphics.Bitmap.createBitmap(w, h, android.graphics.Bitmap.Config.ARGB_8888);
			reel.draw(new android.graphics.Canvas(bm));
			int side = 0, end = 0;
			for (int y = 0; y < h; y++) side = Math.max(side, Math.max(bm.getPixel(0, y) >>> 24, bm.getPixel(w - 1, y) >>> 24));
			for (int x = 0; x < w; x++) end = Math.max(end, bm.getPixel(x, h - 1) >>> 24);
			bm.recycle();
			if (side > 24) b.append("yandaki resim kesik (").append(side).append(") ");
			if (end > 40) b.append("yansıma altta kesik (").append(end).append(") ");
		}
		return b.toString();
	}

	/** Ekranın ortasındaki karttaki sahne. */
	private static me.aap.fermata.ui.view.YoldaStage stageShown(View root) {
		List<View> in = new ArrayList<>();
		collectAll(root, in);
		int mid = root.getResources().getDisplayMetrics().widthPixels / 2;
		for (View v : in) {
			if (!(v instanceof me.aap.fermata.ui.view.YoldaStage s) || !v.isShown()) continue;
			int[] p = new int[2];
			v.getLocationOnScreen(p);
			if ((p[0] < mid) && (p[0] + v.getWidth() > mid)) return s;
		}
		return null;
	}

	private static me.aap.fermata.ui.view.YoldaStage stage(MainActivityDelegate a) {
		androidx.fragment.app.Fragment f = a.getActiveFragment();
		return ((f == null) || (f.getView() == null)) ? null : stageIn(f.getView());
	}

	private static me.aap.fermata.ui.view.YoldaStage stageIn(View v) {
		if (v instanceof me.aap.fermata.ui.view.YoldaStage s) return s;
		if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) {
			me.aap.fermata.ui.view.YoldaStage s = stageIn(g.getChildAt(i));
			if (s != null) return s;
		}
		return null;
	}

	private static boolean spinning(View v) {
		if ((v instanceof androidx.core.widget.ContentLoadingProgressBar) && v.isShown()) return true;
		if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) if (spinning(g.getChildAt(i))) return true;
		return false;
	}

	/**
	 * Kullanıcı isteği (27 Ara): soldaki Eve ve Benzin Yolda'nın kendi navigasyonunu açar; Google Haritalar'da başlayan
	 * yolculuk (hedefi bilinmese de) Yolda'nın haritasında da başlar, bitince keşfe döner.
	 */
	@Test
	public void haritalarEslesir() {
		List<String> fails = new ArrayList<>();
		android.content.SharedPreferences np = ctx().getSharedPreferences(me.aap.fermata.ui.view.YoldaStyle.PREFS, Context.MODE_PRIVATE);
		String home = np.getString("nav_home", null), rec = np.getString("nav_recent", null);
		boolean gps = YoldaRadar.ignoreGps;
		try {
			shell("settings put global animator_duration_scale 1");
			YoldaRadar.ignoreGps = true;
			np.edit().remove("nav_own").remove("nav_waze").putString("nav_home", "40.990000,29.020000").putString("nav_recent", "[]").commit();
			for (String[] k : new String[][]{{"859x396", "metal"}, {"640x480", "liquid"}}) {
				String nm = "esle_" + k[0] + "_" + k[1];
				carSize(k[0]);
				me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), k[1]);
				setCarView("tek");
				if (scenario != null) scenario.close();
				scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
				waitIdle(5000);
				onMain(a -> {
					YoldaMapsNav.reset();
					YoldaGuide.feed(a.getContext(), 41.02, 29.01, 0, -1);
					NavFragment.voiceGo(a, "home", null);
					return null;
				});
				android.os.SystemClock.sleep(2500);
				if (onMain(MainActivityDelegate::getActiveFragmentId) != R.id.yolda_nav_fragment) fails.add(nm + ": Eve, Yolda'nın navigasyonunu açmadı");
				onMain(a -> {
					a.showFragment(R.id.home_fragment);
					NavFragment.navigateTo(a.getContext(), "benzin istasyonu", false);
					return null;
				});
				android.os.SystemClock.sleep(2500);
				if (onMain(MainActivityDelegate::getActiveFragmentId) != R.id.yolda_nav_fragment) fails.add(nm + ": Benzin, Yolda'nın navigasyonunu açmadı");
				onMain(a -> {
					a.yoldaBack(); // yer listesi kapansın
					a.showFragment(R.id.home_fragment);
					YoldaMapsNav.reset();
					np.edit().remove("nav_home").commit(); // hedef tanınmasın: harita aracı izler
					YoldaMapsNav.simulate("300 m", "Atatürk Caddesi yönünde sağa dönün", "21 dk · 6,7 km · varış 21:04");
					a.showFragment(R.id.yolda_nav_fragment);
					return null;
				});
				android.os.SystemClock.sleep(1200);
				for (int i = 0; i < 4; i++) {
					double la = 41.02 + i * .00013;
					onMain(a -> {
						YoldaGuide.feed(a.getContext(), la, 29.01, 14, 0);
						return null;
					});
					android.os.SystemClock.sleep(1000);
				}
				navShot(nm + "_haritalar", "MIRROR", fails);
				onMain(a -> {
					YoldaMapsNav.reset();
					return null;
				});
				android.os.SystemClock.sleep(900);
				if (!"EXPLORE".equals(onMain(a -> nav(a).modeForTest()))) fails.add(nm + ": tarif bitince keşfe dönmedi, " + onMain(a -> nav(a).modeForTest()));
				np.edit().putString("nav_home", "40.990000,29.020000").commit();
			}
		} finally {
			np.edit().putString("nav_home", home).putString("nav_recent", rec).commit();
			onMain(a -> {
				YoldaGuide.forget();
				YoldaMapsNav.reset();
				return null;
			});
			YoldaRadar.ignoreGps = gps;
			shell("settings put global animator_duration_scale 0");
			shell("wm size reset");
			shell("wm density reset");
			me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), "classic");
		}
		assertTrue(String.join("\n", fails), fails.isEmpty());
	}

	/** Bu yazı ekranda bu renkte mi. */
	private static boolean painted(View v, String text, int color) {
		if ((v == null) || (v.getVisibility() != View.VISIBLE)) return false;
		if ((v instanceof android.widget.TextView t) && text.contentEquals(t.getText())) return t.getCurrentTextColor() == color;
		if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) if (painted(g.getChildAt(i), text, color)) return true;
		return false;
	}

	private static NavFragment nav(MainActivityDelegate a) {
		return (NavFragment) a.getActiveFragment();
	}

	private void navShot(String nm, String mode, List<String> fails) {
		String why = onMain(a -> {
			NavFragment f = nav(a);
			if (!mode.equals(f.modeForTest())) return "ekran " + f.modeForTest();
			StringBuilder b = new StringBuilder();
			ViewGroup g = (ViewGroup) f.overForTest();
			for (int i = 0; i < g.getChildCount(); i++) {
				View v = g.getChildAt(i);
				if (v.getVisibility() != View.VISIBLE) continue;
				b.append(inside(v, a.getYoldaRail())).append(cutText(v)).append(small(v));
				for (int j = i + 1; j < g.getChildCount(); j++) {
					View w = g.getChildAt(j);
					if ((w.getVisibility() == View.VISIBLE) && (w.getWidth() > 0) && (v.getLeft() < w.getRight()) && (w.getLeft() < v.getRight())
							&& (v.getTop() < w.getBottom()) && (w.getTop() < v.getBottom())) b.append("üst üste: ").append(i).append('/').append(j).append(' ');
				}
			}
			return b.append(navLines(a, g, mode)).toString();
		});
		if (!why.isEmpty()) fails.add(nm + ": " + why);
		shot(nm);
	}

	/**
	 * Sürüşte (kullanıcı isteği 31 Ara): düğmeler altta yan yana, radar mesafesi sağ üstte. Genişte düğmeler varış çubuğuyla
	 * aynı satırda (Merhaba Yolda çizgisi), dar ekranda hemen üstünde; hiçbir parça ötekine binmez, sağ kenar tek.
	 */
	private static String driveLines(MainActivityDelegate a, ViewGroup over, int[] clock, int[] mic) {
		StringBuilder o = new StringBuilder();
		View cam = findPrefix(over, "Sıradaki radar"), mute = byDesc(over, "Sesli tarifi kapat"), last = byDesc(over, "Varışını paylaş"), all = byDesc(over, "Kalan yolun tamamını göster");
		if (mute == null) mute = byDesc(over, "Sesli tarifi aç");
		boolean tail = (last != null) && (mute != null) && (last.getParent() == mute.getParent());
		if (!tail) last = byDesc(over, "Yol üstünde ara, durak ekle");
		if ((mute != null) && mute.isShown() && (last != null) && last.isShown()) {
			int[] m = box(mute), l = box(last);
			same(o, "düğmeler aynı satırda", m[1], l[1]);
			if (m[0] >= l[0]) o.append("düğmeler yan yana değil; ");
			if (tail) {
				if ((all != null) && (l[3] > box(all)[1])) o.append("düğmeler varış çubuğuna biniyor; ");
				if ((over.getRootView().getHeight() > over.getRootView().getWidth()) && (over.getHeight() - nav(a).mapForTest().creditForTest() > m[1] - span(over)[0] + 2)) o.append("kaynak yazısı düğmelerin altında; ");
			} else {
				same(o, "düğmeler / Merhaba Yolda üstü", span(mute)[0], mic[0]);
				same(o, "düğmeler / Merhaba Yolda altı", span(mute)[1], mic[1]);
				if (nav(a).mapForTest().creditForTest() < mute.getHeight()) o.append("kaynak yazısı düğmelerin altında; ");
			}
			if ((cam != null) && cam.isShown()) {
				same(o, "radar / düğmeler sağ kenarı", box(cam)[2], l[2]);
				if (box(cam)[3] > m[1]) o.append("radar yukarıda değil; ");
				if (!tail) same(o, "radar / saat üstü", span(cam)[0], clock[0]);
			}
		}
		for (int i = 0; i < over.getChildCount(); i++) for (int j = i + 1; j < over.getChildCount(); j++) {
			View x = over.getChildAt(i), y = over.getChildAt(j);
			if (!x.isShown() || !y.isShown()) continue;
			int[] b = box(x), c = box(y);
			if ((c[0] < b[2] - 1) && (b[0] < c[2] - 1) && (c[1] < b[3] - 1) && (b[1] < c[3] - 1)) o.append(i).append(" ve ").append(j).append(". parça üst üste ").append(java.util.Arrays.toString(b)).append(java.util.Arrays.toString(c)).append("; ");
		}
		float[] car = nav(a).mapForTest().carAt(); // 1 Oca: 640x480'de ok ses düğmesinin altında kalıyordu
		if (car != null) {
			int[] m = box(nav(a).mapForTest());
			float d = a.getContext().getResources().getDisplayMetrics().density, x = m[0] + car[0], y = m[1] + car[1];
			for (int i = 0; i < over.getChildCount(); i++) {
				View v = over.getChildAt(i);
				if (!v.isShown() || (v.getAlpha() < .1f) || ((v.getBackground() == null) && (v instanceof ViewGroup g) && (g.getChildCount() == 0))) continue;
				int[] b = box(v);
				if ((b[2] - b[0] > over.getWidth() * .8f) && (b[3] - b[1] > over.getHeight() * .9f)) continue; // boydan boya saydam kap
				if ((x + 14 * d > b[0]) && (x - 14 * d < b[2]) && (y + 18 * d > b[1]) && (y - 18 * d < b[3])) o.append("araç ").append(i).append(". parçanın altında ").append(Math.round(x)).append(",").append(Math.round(y)).append(java.util.Arrays.toString(b)).append("; ");
			}
		}
		return o.toString();
	}

	/**
	 * Haritadaki kutular sol sütunun çizgilerinde (kullanıcı bildirimi 28 Ara: "yerleşimde düzensizlikler var"): üst satır
	 * saatle, alt satır Merhaba Yolda ile aynı boyda, aradakiler ortadaki camın çizgilerinde; sağ kenar tek.
	 */
	private static String navLines(MainActivityDelegate a, ViewGroup over, String mode) {
		me.aap.fermata.ui.view.YoldaRail r = a.getYoldaRail();
		StringBuilder o = new StringBuilder();
		View note = a.findViewById(R.id.main_activity).findViewWithTag("yolda_toast");
		if ((note != null) && (note.getWidth() > 0) && (r != null) && r.isShown() && (r.getGlass() != null)) {
			int[] p = new int[2], q = new int[2];
			note.getLocationOnScreen(p);
			r.getGlass().getLocationOnScreen(q);
			if (p[0] < q[0] + r.getGlass().getWidth()) o.append("bilgi yazısı sol sütunun üstünde; ");
		}
		if (!me.aap.fermata.ui.view.YoldaStyle.v5Wanted(a.getContext()) || (r == null) || !r.isShown() || (r.getGlass() == null) || (r.getHead() == null)) return "";
		int[] clock = span(r.getHead()), glass = span(r.getGlass()), mic = span(r.getMicButton());
		int right = -1;
		for (String d : new String[]{"Navigasyon seçenekleri", "Yakınlaş", "Bulunduğum yer", "Sesli tarifi kapat", "Sesli tarifi aç", "Başka yollar", "Hedef ara"}) {
			View v = byDesc(over, d);
			if ((v == null) || !v.isShown() || mode.equals("DRIVE")) continue; // sürüşte düğmeler altta: driveLines
			int[] p = new int[2];
			v.getLocationOnScreen(p);
			if (right < 0) right = p[0] + v.getWidth();
			same(o, d + " sağ kenarı", p[0] + v.getWidth(), right);
			if (d.equals("Yakınlaş")) same(o, d + " / orta cam üstü", span(v)[0], glass[0]);
			else if (d.equals("Bulunduğum yer")) same(o, d + " / orta cam altı", span(v)[1], glass[1]);
			else if (!d.equals("Başka yollar")) {
				same(o, d + " / saat üstü", span(v)[0], clock[0]);
				same(o, d + " / saat altı", span(v)[1], clock[1]);
			}
		}
		if (mode.equals("DRIVE")) o.append(driveLines(a, over, clock, mic));
		for (int i = 0; i < over.getChildCount(); i++) {
			View v = over.getChildAt(i);
			if (!v.isShown() || !(v.getLayoutParams() instanceof android.widget.FrameLayout.LayoutParams lp)) continue;
			boolean low = (lp.gravity & android.view.Gravity.VERTICAL_GRAVITY_MASK) == android.view.Gravity.BOTTOM;
			if (low && (lp.gravity & android.view.Gravity.HORIZONTAL_GRAVITY_MASK) != (android.view.Gravity.END & android.view.Gravity.HORIZONTAL_GRAVITY_MASK)
					&& !mode.equals("PREVIEW") && !mode.equals("LIST") && (v.getHeight() < 80 * v.getResources().getDisplayMetrics().density) && (lp.bottomMargin == 0)) {
				same(o, "alt satır altı / Merhaba Yolda", span(v)[1], mic[1]);
				same(o, "alt satır üstü / Merhaba Yolda", span(v)[0], mic[0]);
			}
			if (low && (v instanceof android.widget.HorizontalScrollView hs) && (right > 0) && (over.getWidth() > over.getHeight() * 1.3f)) {
				ViewGroup row = (ViewGroup) hs.getChildAt(0);
				int near = 9999;
				for (int j = 0; j < row.getChildCount(); j++) {
					int[] p = new int[2];
					row.getChildAt(j).getLocationOnScreen(p);
					near = Math.min(near, Math.abs(p[0] + row.getChildAt(j).getWidth() - right));
				}
				if (near > 6) o.append("alt sırada sağ çizgide biten kart yok (").append(near).append("); ");
			}
			if (!low && (lp.topMargin < 30 * v.getResources().getDisplayMetrics().density)) same(o, "üst satır / saat üstü", span(v)[0], clock[0]);
			if (lp.leftMargin == 0 && (lp.gravity & android.view.Gravity.RELATIVE_HORIZONTAL_GRAVITY_MASK) == android.view.Gravity.START) {
				int[] p = new int[2], q = new int[2];
				v.getLocationOnScreen(p);
				r.getGlass().getLocationOnScreen(q);
				int g = Math.round((p[0] - q[0] - r.getGlass().getWidth()) / v.getResources().getDisplayMetrics().density);
				if ((g < 8) || (g > 18)) o.append("sütunla arası ").append(g).append(" dp; ");
			}
		}
		return o.toString();
	}

	/**
	 * Arama ekranı ve tuş takımı uygulamanın manzarasında (araç fotoğrafı 28 Ara: manzaranın ortasında mavi levha): cam
	 * sütunla aynı alt çizgide biter, yazı kesilmez, düğme küçük değil.
	 */
	@Test
	public void aramaTasarimi() throws Exception {
		List<String> fails = new ArrayList<>();
		String[] who = {me.aap.fermata.ui.view.YoldaCallScreen.lastName, me.aap.fermata.ui.view.YoldaCallScreen.lastNumber};
		int idle = android.telephony.TelephonyManager.CALL_STATE_IDLE, ring = android.telephony.TelephonyManager.CALL_STATE_RINGING,
				talk = android.telephony.TelephonyManager.CALL_STATE_OFFHOOK;
		try {
			me.aap.fermata.ui.view.YoldaCallScreen.lastName = "Cihan";
			me.aap.fermata.ui.view.YoldaCallScreen.lastNumber = "05321234567";
			for (String[] k : new String[][]{{"870x402", "liquid"}, {"800x384", "metal"}, {"640x480", "lens"}, {"800x384", "classic"}, {"360x740", "liquid"}}) {
				String nm = "arama_" + k[0] + "_" + k[1];
				boolean tall = k[0].startsWith("360");
				if (tall) {
					shell("wm size 720x1480");
					shell("wm density 320");
				} else carSize(k[0]);
				me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), k[1]);
				if (!tall) setCarView("tek");
				if (scenario != null) scenario.close();
				scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(tall ? ActivityInfo.SCREEN_ORIENTATION_PORTRAIT : ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
				waitIdle(5000);
				int[] glass = tall ? null : onMain(a -> box(a.getYoldaRail().getGlass())), mic = tall ? null : onMain(a -> box(a.getYoldaRail().getMicButton()));
				onMain(a -> {
					me.aap.fermata.ui.view.YoldaCallScreen.simulate(a, ring, "05321234567");
					return null;
				});
				android.os.SystemClock.sleep(1300);
				shot(nm + "_0bildirim");
				if (!tall) callSide(nm + " bildirim", glass, null, fails);
				else {
					String top = onMain(a -> {
						View s = me.aap.fermata.ui.view.YoldaCallScreen.smallForTest(a);
						return ((s == null) || !s.isShown()) ? "arama kapsülü yok" : (cutText(s) + small(s));
					});
					if (!top.isEmpty()) fails.add(nm + " bildirim: " + top);
				}
				onMain(a -> {
					me.aap.fermata.ui.view.YoldaCallScreen.tapStripForTest(a);
					return null;
				});
				callShot(nm + "_1gelen", ring, false, fails);
				callShot(nm + "_2gorusme", talk, false, fails);
				callShot(nm + "_3sessiz", talk, true, fails);
				onMain(a -> { // küçültülen görüşme: ana sayfada ve bekleme saatinin üstünde
					me.aap.fermata.ui.view.YoldaCallScreen.setMutedForTest(a, false);
					me.aap.fermata.ui.view.YoldaCallScreen.minimizeForTest(a);
					return null;
				});
				android.os.SystemClock.sleep(900);
				shot(nm + "_6serit");
				if (!tall) {
					callSide(nm + " kapsül", mic, null, fails);
					android.content.SharedPreferences ip = ctx().getSharedPreferences(me.aap.fermata.ui.view.YoldaStyle.PREFS, Context.MODE_PRIVATE);
					ip.edit().putInt("idle_clock_min", 1).commit();
					me.aap.fermata.ui.view.YoldaIdleClock.expireForTest();
					waitFor(8000, this::clockShown);
					android.os.SystemClock.sleep(1500);
					shot(nm + "_7saat");
					String over = onMain(a -> {
						ViewGroup h = a.findViewById(R.id.main_activity);
						View bar = me.aap.fermata.ui.view.YoldaCallScreen.smallForTest(a), clock = null;
						for (int i = 0; i < h.getChildCount(); i++) if (h.getChildAt(i) instanceof me.aap.fermata.ui.view.YoldaIdleClock c) clock = c;
						if ((bar == null) || !bar.isShown() || (clock == null) || !clock.isShown()) return "arama kapsülü ya da saat yok";
						return ((box(bar)[2] > box(clock)[0] + 2) ? "kapsül saatin üstüne biniyor " : "") + cutText(bar) + small(bar);
					});
					if (!over.isEmpty()) fails.add(nm + ": " + over);
					ip.edit().remove("idle_clock_min").commit(); // ölçüden sonra: ayar kalkınca saat kapanıyor
					onMain(a -> {
						me.aap.fermata.ui.view.YoldaIdleClock.wakeForTest(a.findViewById(R.id.main_activity));
						return null;
					});
					android.os.SystemClock.sleep(900);
				}
				onMain(a -> {
					me.aap.fermata.ui.view.YoldaCallScreen.tapStripForTest(a);
					me.aap.fermata.ui.view.YoldaCallScreen.simulate(a, idle, null);
					return null;
				});
				android.os.SystemClock.sleep(900);
				shot(nm + "_4bitti");
				onMain(a -> {
					me.aap.fermata.ui.view.YoldaCallScreen.hide(a);
					me.aap.fermata.ui.view.YoldaDialPad.open(a);
					me.aap.fermata.ui.view.YoldaDialPad.typeForTest(a, "05321234567");
					return null;
				});
				android.os.SystemClock.sleep(900);
				shot(nm + "_5tuslar");
				String pad = onMain(a -> { // numara ve başlık tam görünür, tuşlar içeride
					ViewGroup h = a.findViewById(R.id.main_activity);
					for (int i = 0; i < h.getChildCount(); i++)
						if (h.getChildAt(i) instanceof me.aap.fermata.ui.view.YoldaDialPad d) return cutText(d) + small(d);
					return "tuş takımı yok";
				});
				if (!pad.isEmpty()) fails.add(nm + "_5tuslar: " + pad);
				onMain(a -> {
					me.aap.fermata.ui.view.YoldaDialPad.close(a);
					return null;
				});
			}
		} finally {
			me.aap.fermata.ui.view.YoldaCallScreen.lastName = who[0];
			me.aap.fermata.ui.view.YoldaCallScreen.lastNumber = who[1];
		}
		assertTrue(String.join("\n", fails), fails.isEmpty());
	}

	/**
	 * Tam ekran video ana sayfadaki küçük ekrandayken tam ekran biterse, dönünce sayfanın üstünde boş bir katman
	 * kalıyor ve YouTube'da hiçbir yere tıklanmıyordu (kullanıcı 28 Ara). Sayfa dokunmayı almalı.
	 */
	@Test
	public void youtubeDokunma() throws Exception {
		carSize("870x402");
		scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
		waitIdle(4000);
		for (boolean endInside : new boolean[]{true, false}) {
			onMain(a -> a.showFragment(R.id.youtube_fragment));
			waitIdle(3000);
			waitFor(12_000, () -> onMain(a -> !"sayfa görünmüyor".equals(tubeTouch(a)))); // yüklü emülatörde sayfa geç kuruluyor
			assertEquals("açılışta", "", onMain(YoldaCarSimTest::tubeTouch));
			onMain(a -> {
				android.webkit.WebView w = tubeView(a, "ytWebView");
				android.webkit.WebChromeClient c = w.getWebChromeClient();
				c.onShowCustomView(new android.widget.FrameLayout(w.getContext()), () -> {
				});
				a.showFragment(R.id.home_fragment);
				android.widget.FrameLayout box = new android.widget.FrameLayout(w.getContext());
				assertTrue("küçük ekrana taşınmalı", me.aap.fermata.ui.view.YoldaTubeInline.show(box));
				if (a.isVideoMode()) a.setVideoMode(false, null); // ana sayfa böyle yapıyor
				if (endInside) c.onHideCustomView();
				return null;
			});
			waitIdle(800);
			onMain(a -> a.showFragment(R.id.youtube_fragment));
			waitIdle(1500);
			shot("youtube_dokunma_" + (endInside ? "bitti" : "yarim"));
			assertEquals(endInside ? "tam ekran küçük ekranda bitti" : "tam ekran yarım kaldı", "", onMain(YoldaCarSimTest::tubeTouch));
		}
	}

	/** YouTube adresinde, videosu tarayıcıda üretilen deneme sayfası: test ağında gerçek video oynamıyor. */
	private static final String FAKE_TUBE = """
			<!doctype html><html><head><meta name="viewport" content="width=device-width"></head><body style="background:#fff">
			<h1 id="baslik">Uygulamayı Aç</h1><div style="transform:scale(1);overflow:hidden;height:180px"><video id="v" loop playsinline style="width:320px"></video></div>
			<script>
			var c = document.createElement('canvas'); c.width = 320; c.height = 180;
			var x = c.getContext('2d'), n = 0, t = setInterval(function() { x.fillStyle = 'hsl(' + (n += 9) + ',90%,50%)'; x.fillRect(0, 0, 320, 180); }, 40);
			var r = new MediaRecorder(c.captureStream(25)), b = [];
			r.ondataavailable = function(e) { b.push(e.data); };
			r.onstop = function() { clearInterval(t); var v = document.getElementById('v'); v.src = URL.createObjectURL(new Blob(b, {type: r.mimeType})); v.play(); };
			r.start(); setTimeout(function() { r.stop(); }, 4000);
			var gizli = 0, dur = 0, vv = document.getElementById('v'); // YouTube gibi: gizlenince ve küçülünce durur
			document.addEventListener('visibilitychange', function() { if (document.hidden) { gizli++; vv.pause(); } });
			setInterval(function() { if (!vv.paused && ((innerHeight < 235) || (innerWidth < 400))) { dur++; vv.pause(); } }, 250); // gerçek YouTube: oynatıcı küçükse sürekli durdurur
			</script></body></html>""";

	private String tubeJs(String js) throws Exception {
		java.util.concurrent.CompletableFuture<String> f = new java.util.concurrent.CompletableFuture<>();
		onMain(a -> {
			android.webkit.WebView w = me.aap.fermata.ui.view.YoldaTubeInline.page();
			if (w == null) f.complete("sayfa yok");
			else w.evaluateJavascript(js, f::complete);
			return null;
		});
		return f.get(15, java.util.concurrent.TimeUnit.SECONDS);
	}

	/**
	 * Ana sayfaya geçince YouTube videosu küçük ekranda durmuş kalıyor, üstünde sayfanın başlığı görünüyordu (araç
	 * fotoğrafı 28 Ara 19:00). Video sürmeli, küçük ekranda yalnız video görünmeli, dönünce sayfa eski hâline gelmeli.
	 */
	@Test
	public void youtubeKucukEkrandaSurer() throws Exception {
		carSize("870x402");
		setCarView("tek");
		if (scenario != null) scenario.close();
		scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
		YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
		waitIdle(4000);
		onMain(a -> a.showFragment(R.id.youtube_fragment));
		waitIdle(6000);
		onMain(a -> {
			android.webkit.WebView w = tubeView(a, "ytWebView");
			if (w == null) throw new AssertionError("YouTube sayfası kurulmadı: " + a.getActiveFragment());
			String u = "https://m.youtube.com/watch?v=yolda_test1";
			w.stopLoading();
			w.loadDataWithBaseURL(u, FAKE_TUBE, "text/html", "utf-8", u);
			return null;
		});
		boolean on = waitFor(30_000, () -> onMain(a -> a.getMediaSessionCallback().isPlaying()));
		org.junit.Assume.assumeTrue("Deneme videosu bu emülatörde oynamadı: " + tubeJs("document.querySelector('video') ? document.querySelector('video').currentSrc : 'video yok'"), on);
		List<String> fails = new ArrayList<>();
		// sayfa küçük ekrana pencereden kopmadan geçmeli: kopunca tarayıcı motoru videoyu durduruyor (telefon, 28 Ara)
		int[] torn = {0};
		onMain(a -> {
			for (String id : new String[]{"ytWebView", "ytVideoView"}) ((View) tubeView(a, id)).addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
				@Override
				public void onViewAttachedToWindow(View v) {
				}

				@Override
				public void onViewDetachedFromWindow(View v) {
					torn[0]++;
				}
			});
			return null;
		});
		onMain(a -> a.showFragment(R.id.home_fragment));
		android.os.SystemClock.sleep(3000);
		shot("youtube_kucuk_dugmeler"); // ad ve düğmeler videonun üstünde, birazdan kaybolur
		String over = onMain(a -> {
			View v = byDesc(a.getActiveFragment().getView(), "YouTube'u tam ekran aç"), p = byDesc(a.getActiveFragment().getView(), "Oynat / duraklat");
			if ((v == null) || !v.isShown() || (p == null)) return "küçük ekran yok";
			int[] q = new int[2], r = new int[2];
			v.getLocationInWindow(q);
			p.getLocationInWindow(r);
			return (r[1] + p.getHeight() <= q[1] + v.getHeight()) ? "" : "düğmeler videonun altında ayrı satırda";
		});
		if (!over.isEmpty()) fails.add(over);
		android.os.SystemClock.sleep(5000);
		String t1 = tubeJs("document.querySelector('video').currentTime + ' ' + document.querySelector('video').paused");
		shot("youtube_kucuk");
		android.os.SystemClock.sleep(700);
		String t2 = tubeJs("document.querySelector('video').currentTime + ' ' + document.querySelector('video').paused");
		if (t1.contains("true") || t1.equals(t2)) fails.add("küçük ekranda video duruyor: " + t1 + " → " + t2);
		if (!onMain(a -> a.getMediaSessionCallback().isPlaying())) fails.add("oturum duraklamış");
		YoldaLog.add("deneme sayfası: " + tubeJs("'gizli ' + gizli + ', durdu ' + dur"));
		String look = tubeJs("getComputedStyle(document.getElementById('baslik')).visibility + ' ' + Math.round(document.querySelector('video').getBoundingClientRect().width - innerWidth)");
		boolean whole = onMain(a -> tubeView(a, "ytVideoView").isShown()); // tam ekrandan geçtiyse taşınan zaten yalnız video
		if (!whole && !look.contains("hidden 0")) fails.add("küçük ekranda yalnız video görünmüyor: " + look);
		if (onMain(a -> a.getControlPanel().isShown())) fails.add("ana sayfada eski oynatıcı çubuğu açık");
		if (onMain(me.aap.fermata.ui.view.YoldaAmbient::levelForTest) > 0) fails.add("küçük ekranda video ışığı yanıyor");
		onMain(a -> a.showFragment(R.id.youtube_fragment));
		android.os.SystemClock.sleep(4000);
		shot("youtube_kucukten_donus");
		look = tubeJs("getComputedStyle(document.getElementById('baslik')).visibility + ' ' + document.querySelector('video').paused");
		if (torn[0] > 0) fails.add("görüntü taşınırken pencereden koptu: " + torn[0]);
		if (!look.contains("visible false")) fails.add("dönünce sayfa eski hâline gelmedi ya da video durdu: " + look);
		if (onMain(a -> tubeView(a, "ytVideoView").isShown())) { // tam ekrandaysa kenar ışığı yanar
			boolean lit = waitFor(12_000, () -> onMain(me.aap.fermata.ui.view.YoldaAmbient::levelForTest) > .9f);
			shot("youtube_tam_isik");
			if (!lit) fails.add("tam ekran YouTube'da kenar ışığı yanmadı: " + onMain(me.aap.fermata.ui.view.YoldaAmbient::stateForTest));
		}
		onMain(a -> { // kullanıcının durdurduğu video ekran değişince kendiliğinden başlamaz
			a.getMediaSessionCallback().onPause();
			a.showFragment(R.id.home_fragment);
			return null;
		});
		android.os.SystemClock.sleep(5000);
		if (onMain(a -> a.getMediaSessionCallback().isPlaying())) fails.add("durdurulan video ekran değişince kendiliğinden başladı");
		onMain(a -> {
			a.getMediaSessionCallback().onStop();
			return null;
		});
		assertTrue(String.join("\n", fails), fails.isEmpty());
	}

	/**
	 * Tek Cam'da radyo: ortada istasyon ve altında istasyon şeridi, önceki / sonraki düğmeleriyle (kullanıcı onayı 28 Ara). İnternet
	 * istemez: istasyon "kaldığın yer" olarak durur, "sonraki" şeritteki komşusunu açmaya başlar.
	 */
	@Test
	public void radyoSeridi() {
		var hist = YoldaPlayHistory.prefsForTest(ctx());
		String old = hist.getString("l", null);
		List<YoldaDeck.Card> favs = YoldaFavs.load(ctx());
		List<String> fails = new ArrayList<>();
		String[] names = {"TRT FM", "Radyo Voyage", "Süper FM", "Joy Türk", "Power Türk", "Virgin Radio Türkiye"};
		try {
			YoldaFavs.setAll(ctx(), new ArrayList<>());
			for (int i = names.length - 1; i >= 0; i--) YoldaFavs.add(ctx(), YoldaDeck.RADIO_STREAM, names[i], "https://yolda.invalid/radyo" + i, null);
			me.aap.fermata.ui.view.YoldaSky.forced = me.aap.fermata.ui.view.YoldaSky.NONE;
			for (String[] k : new String[][]{{"800x384", "metal"}, {"870x402", "liquid"}, {"800x384", "lens"}, {"640x480", "metal"}, {"1280x720", "liquid"}}) {
				String nm = k[0] + "_" + k[1];
				YoldaPlayHistory.add(ctx(), "yolda:test:radyo", names[1], "Radyo", "https://yolda.invalid/radyo1", 0, 0);
				carSize(k[0]);
				me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), k[1]);
				setCarView("tek");
				if (scenario != null) scenario.close();
				scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
				waitIdle(7000);
				shot("radyo_" + nm);
				String why = onMain(a -> {
					View r = a.getActiveFragment().getView();
					float d = r.getResources().getDisplayMetrics().density;
					View play = byDesc(r, "Oynat / duraklat"), prev = byDesc(r, "Önceki"), next = byDesc(r, "Sonraki"), strip = byDesc(r, "İstasyonlar");
					StringBuilder b = new StringBuilder();
					for (View v : new View[]{prev, play, next})
						if (v == null) b.append("önceki / oynat / sonraki eksik; ");
						else if ((v.getWidth() < 48 * d - 1) || (v.getHeight() < 48 * d - 1)) b.append("küçük düğme ").append(v.getContentDescription()).append("; ");
					if (strip == null) return b.append("istasyon şeridi yok").toString();
					for (int i = 0; i < ((ViewGroup) strip).getChildCount(); i++) { // telefonda "dinam / o.fm" diye bölünüyordu
						View c = ((ViewGroup) strip).getChildAt(i);
						if (!c.isShown() || !(((ViewGroup) c).getChildAt(0) instanceof android.widget.TextView t) || (t.getLayout() == null)) continue;
						String s = t.getLayout().getText().toString();
						for (int j = 0; j < t.getLayout().getLineCount() - 1; j++) {
							int e = t.getLayout().getLineEnd(j);
							if ((e > 0) && (e < s.length()) && !Character.isWhitespace(s.charAt(e - 1)) && s.contains(" ") && (s.split("\\s+")[0].length() <= 12)) b.append("bölünen sözcük ").append(s).append("; ");
						}
					}
					int seen = 0;
					android.graphics.Rect o = new android.graphics.Rect();
					float mid = strip.getWidth() / 2f, bold = 0;
					String on = "";
					for (int i = 0; i < ((ViewGroup) strip).getChildCount(); i++) {
						View c = ((ViewGroup) strip).getChildAt(i);
						if (!c.isShown()) continue;
						if (c.getGlobalVisibleRect(o) && (o.width() > c.getWidth() * .6f)) seen++;
						if ((c.getHeight() < 48 * d - 1) || (c.getWidth() < 48 * d)) b.append("küçük dokunma alanı; ");
						float half = ((ViewGroup) c).getChildAt(0) instanceof android.widget.TextView t ? t.getPaint().measureText(t.getText().toString()) / 2f : 0;
						float at = c.getTranslationX() + c.getWidth() / 2f;
						if ((Math.abs(at - mid) < mid * .72f) && ((at - half < -d) || (at + half > strip.getWidth() + d))) b.append("yarım ad ").append(c.getContentDescription()).append("; ");
						if (!c.isSelected()) continue;
						on = String.valueOf(c.getContentDescription());
						bold = c.getTranslationX() + c.getWidth() / 2f;
						ViewGroup g = (ViewGroup) c;
						View last = g.getChildAt(g.getChildCount() - 1);
						if (last.getAlpha() < .5f) last = g.getChildAt(0);
						if (c.getPivotY() + (last.getBottom() - c.getPivotY()) * c.getScaleY() > c.getHeight() + 1) b.append("ad ya da tür alttan kesik; ");
					}
					if (!on.equals("İstasyon: " + names[1])) b.append("ibrenin altında ").append(on).append("; ");
					if (Math.abs(bold - mid) > 2 * d) b.append("seçili ibrenin altında değil; ");
					if (strip.getClipBounds() == null) b.append("şerit yana taşar; ");
					if (seen < 3) b.append("görünen istasyon ").append(seen).append("; ");
					int[] s = span(strip);
					if (play != null) {
						int[] p = span(play);
						if ((p[0] < s[1] - 1) && (s[0] < p[1] - 1)) b.append("düğmeler şeride biniyor; ");
					}
					return b.toString();
				});
				if (!why.isEmpty()) fails.add(nm + ": " + why);
			}
			onMain(a -> {
				View n = byDesc(a.getActiveFragment().getView(), "Sonraki");
				if (n != null) n.performClick();
				return null;
			});
			String[] got = {""};
			boolean ok = waitFor(8000, () -> onMain(a -> {
				var pi = me.aap.fermata.media.service.MediaSessionCallback.yoldaOpeningItem();
				if (pi == null) pi = a.getCurrentPlayable();
				if (pi != null) got[0] = pi.getName();
				return names[2].equals(got[0]);
			}));
			if (!ok) fails.add("sonraki: " + names[2] + " yerine " + got[0]);
			onMain(a -> {
				a.getMediaSessionCallback().onStop();
				return null;
			});
			// kanal listesi yenilenince kimlik değişiyor: ortada yine son dinlenen durur (29 Ara: "TRT Türkü" yazarken ibre TRT FM'deydi)
			String old1 = onMain(a -> {
				var l = YoldaStations.ring(a.getContext(), a.getLib(), null);
				String n = l.get(l.size() - 1).getName();
				return java.util.Arrays.asList(names).contains(n) ? null : n;
			});
			if (old1 != null) {
				YoldaPlayHistory.add(ctx(), "yolda:eski:kimlik", old1, "Radyo", null, 0, 0);
				carSize("800x384");
				if (scenario != null) scenario.close();
				scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
				waitIdle(7000);
				shot("radyo_eskikimlik");
				String on = onMain(a -> {
					ViewGroup s = (ViewGroup) byDesc(a.getActiveFragment().getView(), "İstasyonlar");
					if (s != null) for (int i = 0; i < s.getChildCount(); i++) if (s.getChildAt(i).isSelected() && s.getChildAt(i).isShown()) return String.valueOf(s.getChildAt(i).getContentDescription());
					return "yok";
				});
				String split = onMain(a -> { // rozette sözcük ortasından bölünmez, çizgide ad kesilmez
					StringBuilder b = new StringBuilder();
					List<View> all = new ArrayList<>();
					collectAll(a.getActiveFragment().getView(), all);
					for (View v : all) {
						if (!(v instanceof android.widget.TextView t) || !v.isShown() || (t.getLayout() == null)) continue;
						android.text.Layout l = t.getLayout();
						String s = l.getText().toString();
						if (v.getParent() instanceof me.aap.fermata.ui.view.YoldaStationStrip.Badge) for (int i = 0; i < l.getLineCount() - 1; i++) {
							int e = l.getLineEnd(i);
							if ((e > 0) && (e < s.length()) && !Character.isWhitespace(s.charAt(e - 1))) b.append("rozette bölünen sözcük ").append(s.replace('\n', ' ')).append("; ");
						}
						if ((v.getParent() instanceof View p) && p.isSelected() && String.valueOf(p.getContentDescription()).startsWith("İstasyon: ") && (l.getEllipsisCount(l.getLineCount() - 1) > 0))
							b.append("ibredeki ad kesik ").append(s).append("; ");
					}
					return b.toString();
				});
				if (!split.isEmpty()) fails.add("eski kimlikli: " + split);
				if (!on.equals("İstasyon: " + old1)) fails.add("eski kimlikli " + old1 + " yerine ibrede " + on);
			}
		} finally {
			YoldaFavs.setAll(ctx(), favs);
			hist.edit().putString("l", old).commit();
			me.aap.fermata.ui.view.YoldaSky.forced = -1;
			try {
				onMain(a -> {
					a.getMediaSessionCallback().onStop();
					return null;
				});
			} catch (Throwable ignore) {
			}
		}
		assertTrue(String.join("\n", fails), fails.isEmpty());
	}

	/**
	 * Duran harita kendi kendine değişmez (kullanıcı 28 Ara: "haritalarda parlama gidip gelme"). Yüksek çözünürlüklü telefonda
	 * ekrandaki kareler belleğe sığmıyordu: silinen kare yeniden çizilip soluklaşarak geliyor, bu hiç bitmiyordu. Trafik renkleri
	 * de yakınlık değişince ya da sunucu susunca kaybolup geliyordu.
	 */
	@Test
	public void haritaTitremez() {
		List<String> fails = new ArrayList<>();
		android.graphics.Bitmap fake = android.graphics.Bitmap.createBitmap(256, 256, android.graphics.Bitmap.Config.ARGB_8888);
		new android.graphics.Canvas(fake).drawLine(0, 128, 256, 128, new android.graphics.Paint() {{
			setColor(0xFF22CC55);
			setStrokeWidth(8);
		}});
		try {
			me.aap.fermata.ui.view.YoldaSky.forced = me.aap.fermata.ui.view.YoldaSky.NONE;
			me.aap.fermata.ui.view.YoldaMapTiles.flowForTest = fake;
			shell("wm density 520");
			if (scenario != null) scenario.close();
			scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
			YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
			waitIdle(5000);
			onMain(a -> {
				YoldaGuide.feed(a.getContext(), 40.9825, 29.0265, 0, -1);
				a.showFragment(R.id.yolda_nav_fragment);
				return null;
			});
			android.os.SystemClock.sleep(3000);
			// emülatörün ekranı 640x1280 px, wm size büyüğünü kırpıyor: test hatanın çıktığı ölçüyü hiç görmüyordu (2 Oca).
			// Haritanın kendisi telefonun gerçek piksel ölçüsüne getirilir
			onMain(a -> {
				View m = nav(a).mapForTest();
				android.view.ViewGroup.LayoutParams lp = m.getLayoutParams();
				lp.width = 2772;
				lp.height = 1280;
				m.setLayoutParams(lp);
				return null;
			});
			android.os.SystemClock.sleep(1500);
			String size = onMain(a -> nav(a).mapForTest().getWidth() + "x" + nav(a).mapForTest().getHeight());
			if (!size.equals("2772x1280")) fails.add("harita 2772x1280 olmadı: " + size);
			for (double z : new double[]{14.5, 12.5, 16.5}) {
				onMain(a -> {
					nav(a).mapForTest().lookForTest(40.9905, 29.0405, z);
					return null;
				});
				int was = -1, now = me.aap.fermata.ui.view.YoldaMapTiles.madeForTest(); // kareler gelsin: 4 sn yeni kare yoksa oturdu
				for (int i = 0; (i < 12) && (was != now); i++) {
					android.os.SystemClock.sleep(4000);
					was = now;
					now = me.aap.fermata.ui.view.YoldaMapTiles.madeForTest();
				}
				shot("harita_titreme_" + z);
				int shown = onMain(a -> nav(a).mapForTest().flowShownForTest());
				if (was != now) {
					onMain(a -> {
						nav(a).mapForTest().invalidate();
						return null;
					});
					android.os.SystemClock.sleep(6000);
					fails.add("z" + z + ": duran harita yeniden yeniden çiziliyor, 6 sn'de " + (me.aap.fermata.ui.view.YoldaMapTiles.madeForTest() - now) + " kare");
				}
				if (shown < 6) fails.add("z" + z + ": trafik " + shown + " karede");
			}
			me.aap.fermata.ui.view.YoldaMapTiles.flowDown = true; // sunucu sustu: gelmiş renkler kalır, yakınlaşınca da kaybolmaz
			for (double z : new double[]{16.5, 17.2}) {
				onMain(a -> {
					nav(a).mapForTest().lookForTest(40.9905, 29.0405, z);
					return null;
				});
				android.os.SystemClock.sleep(1500);
				int shown = onMain(a -> nav(a).mapForTest().flowShownForTest());
				if (shown < 3) fails.add("sunucu susunca z" + z + ": trafik " + shown + " karede");
			}
		} finally {
			me.aap.fermata.ui.view.YoldaMapTiles.flowForTest = null;
			me.aap.fermata.ui.view.YoldaMapTiles.flowDown = false;
			me.aap.fermata.ui.view.YoldaSky.forced = -1;
			shell("wm density reset");
		}
		assertTrue(String.join("\n", fails), fails.isEmpty());
	}

	/** Harita ekranın bütün kenarlarına ulaşıyor mu; ulaşmıyorsa ya da bir kap kesiyorsa neden. */
	private String fullMap(boolean want) {
		return onMain(a -> {
			View host = a.findViewById(R.id.main_activity), m = nav(a).mapForTest();
			int[] h = new int[2], p = new int[2];
			host.getLocationOnScreen(h);
			m.getLocationOnScreen(p);
			boolean all = (p[0] <= h[0]) && (p[1] <= h[1]) && (p[0] + m.getWidth() >= h[0] + host.getWidth()) && (p[1] + m.getHeight() >= h[1] + host.getHeight());
			if (!want) return "";
			if (!all) return "harita ekranı kaplamıyor " + p[0] + "," + p[1] + " " + m.getWidth() + "x" + m.getHeight() + " / " + host.getWidth() + "x" + host.getHeight() + "; ";
			for (View v = (View) m.getParent(); v != host; v = (View) v.getParent()) {
				if (v.getClipToOutline()) return "kap haritayı kesiyor: " + v.getClass().getSimpleName() + "; ";
				if (((ViewGroup) v.getParent()).getClipChildren()) return "kap haritayı kesiyor (çocuk): " + v.getParent().getClass().getSimpleName() + "; ";
			}
			return "";
		});
	}

	/**
	 * Tam sayfa harita ve geçişleri (kullanıcı onayı 28 Ara): harita ekranın kenarlarına dek uzanır, açılış ve "Yola çık"
	 * akar, Yolda ile Google arasında gidip gelinir, çıkınca kaplar eski hâline döner ve geride resim kalmaz.
	 */
	@Test
	public void haritaTamEkran() {
		List<String> fails = new ArrayList<>();
		boolean gps = YoldaRadar.ignoreGps;
		try {
			shell("settings put global animator_duration_scale 1");
			YoldaRadar.ignoreGps = true;
			NavFragment.realForTest = x -> {
			};
			for (String[] k : new String[][]{{"800x384", "metal"}, {"870x402", "liquid"}, {"800x384", "lens"}, {"640x480", "classic"}, {"360x740", "liquid"}}) {
				String nm = "tamharita_" + k[0] + "_" + k[1];
				boolean tall = k[0].startsWith("360");
				if (tall) {
					shell("wm size 720x1480");
					shell("wm density 320");
				} else carSize(k[0]);
				me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), k[1]);
				if (!tall) setCarView("tek");
				if (scenario != null) scenario.close();
				scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(tall ? ActivityInfo.SCREEN_ORIENTATION_PORTRAIT : ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
				waitIdle(5000);
				for (int i = 0; i < 2; i++) { // ikincide kareler hazır: geçişin gerçek görünüşü
					onMain(a -> {
						YoldaGuide.feed(a.getContext(), 40.9905, 29.0405, 0, -1);
						a.showFragment(R.id.yolda_nav_fragment);
						return null;
					});
					if (i == 1) {
						shot(nm + "_1acilis");
						shot(nm + "_2acilis");
					}
					android.os.SystemClock.sleep((i == 0) ? 7000 : 2500);
					String w = fullMap(true);
					if (!w.isEmpty()) fails.add(nm + ": " + w);
					double[] e = onMain(a -> nav(a).mapForTest().eye());
					if ((e[4] > .5) || (Math.abs(e[3]) > .5)) fails.add(nm + ": açılıştan sonra harita eğik kaldı " + e[3] + "/" + e[4]);
					if ((Math.abs(e[0] - 40.9905) > .002) || (Math.abs(e[1] - 29.0405) > .002)) fails.add(nm + ": açılıştan sonra yer ortada değil " + e[0] + "," + e[1]);
					if (i == 1) navShot(nm + "_3harita", "EXPLORE", fails);
					if (i == 0) {
						onMain(a -> a.showFragment(R.id.home_fragment));
						android.os.SystemClock.sleep(1500);
						String left = onMain(a -> {
							ViewGroup host = a.findViewById(R.id.main_activity);
							if (host.getChildAt(0) instanceof android.widget.ImageView) return "çıkışta resim kaldı";
							if (!host.getClipChildren()) return "kaplar eski hâline dönmedi";
							View f = a.getActiveFragment().getView();
							return (f.isShown() && (f.getAlpha() > .99f) && (Math.abs(f.getScaleX() - 1) < .01f)) ? "" : "ana sayfa yarım kaldı";
						});
						if (!left.isEmpty()) fails.add(nm + ": " + left);
						shot(nm + "_0ana");
					}
				}
				onMain(a -> { // Google'a geç
					((ViewGroup) nav(a).overForTest().findViewWithTag("harita_secimi")).getChildAt(1).performClick();
					return null;
				});
				shot(nm + "_4gecis");
				android.os.SystemClock.sleep(1500);
				if (onMain(a -> nav(a).mapForTest().getVisibility()) == View.VISIBLE) fails.add(nm + ": Google'da harita altta kaldı");
				shot(nm + "_5google");
				onMain(a -> {
					((ViewGroup) nav(a).overForTest().findViewWithTag("harita_secimi")).getChildAt(0).performClick();
					return null;
				});
				android.os.SystemClock.sleep(1500);
				String w = fullMap(true);
				if (!w.isEmpty()) fails.add(nm + " Google'dan dönünce: " + w);
				navShot(nm + "_6yolda", "EXPLORE", fails);
				if (!tall) { // sütun gizlenince de kenardan kenara
					onMain(a -> {
						a.setYoldaAreaFull(true);
						return null;
					});
					android.os.SystemClock.sleep(1500);
					w = fullMap(true);
					if (!w.isEmpty()) fails.add(nm + " tam ekran: " + w);
					shot(nm + "_7tam");
					onMain(a -> {
						a.setYoldaAreaFull(false);
						return null;
					});
					android.os.SystemClock.sleep(700);
				}
				onMain(a -> { // başka bir iç sayfa: ortak cam geri gelir
					a.showFragment(R.id.yolda_weather_fragment);
					return null;
				});
				android.os.SystemClock.sleep(1500);
				shot(nm + "_8hava");
			}
		} catch (Exception ex) {
			fails.add(String.valueOf(ex));
		} finally {
			NavFragment.realForTest = null;
			YoldaRadar.ignoreGps = gps;
			NavFragment.prefs(ctx()).edit().putBoolean("nav_own", true).commit();
			me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), "classic");
			shell("wm size reset");
			shell("wm density reset");
		}
		assertTrue(String.join("\n", fails), fails.isEmpty());
	}

	@SuppressWarnings("unchecked")
	private static <T extends View> T tubeView(MainActivityDelegate a, String id) {
		List<View> all = new ArrayList<>(); // web eklentisinin kaynakları ayrı pakette: getIdentifier uygulamanın paketinde bulamıyordu
		collectAll(a.findViewById(R.id.main_activity), all);
		for (View v : all) {
			if (v.getId() == View.NO_ID) continue;
			try {
				if (id.equals(v.getResources().getResourceEntryName(v.getId()))) return (T) v;
			} catch (android.content.res.Resources.NotFoundException ignore) {
			}
		}
		return null;
	}

	/** YouTube sayfasının ortasına pencereden gerçek dokunma: sayfaya ulaşıyorsa "", yoksa neden. */
	static String tubeTouch(MainActivityDelegate a) {
		android.webkit.WebView w = tubeView(a, "ytWebView");
		View video = tubeView(a, "ytVideoView");
		if ((w == null) || (video == null)) return "sayfa kurulmamış";
		if (!w.isShown()) return "sayfa görünmüyor";
		if (video.getVisibility() == View.VISIBLE) return "video katmanı sayfanın üstünde";
		int[] at = new int[2];
		w.getLocationInWindow(at);
		boolean[] got = {false};
		w.setOnTouchListener((v, e) -> {
			got[0] = true;
			return true; // sayfada bir bağlantı açılmasın
		});
		long t = android.os.SystemClock.uptimeMillis();
		for (int act : new int[]{android.view.MotionEvent.ACTION_DOWN, android.view.MotionEvent.ACTION_CANCEL}) {
			android.view.MotionEvent e = android.view.MotionEvent.obtain(t, t, act, at[0] + w.getWidth() / 2f, at[1] + w.getHeight() / 2f, 0);
			w.getRootView().dispatchTouchEvent(e);
			e.recycle();
		}
		w.setOnTouchListener(null);
		return got[0] ? "" : "dokunma sayfaya ulaşmadı";
	}

	private void callShot(String nm, int state, boolean mute, List<String> fails) {
		onMain(a -> {
			me.aap.fermata.ui.view.YoldaCallScreen.simulate(a, state, "05321234567");
			me.aap.fermata.ui.view.YoldaCallScreen.setMutedForTest(a, mute);
			return null;
		});
		android.os.SystemClock.sleep(1300);
		String why = onMain(a -> {
			ViewGroup h = a.findViewById(R.id.main_activity);
			View s = null;
			for (int i = 0; i < h.getChildCount(); i++) if (h.getChildAt(i) instanceof me.aap.fermata.ui.view.YoldaCallScreen v) s = v;
			if (s == null) return "arama ekranı yok";
			StringBuilder b = new StringBuilder(cutText(s)).append(small(s));
			View glass = s.findViewWithTag("arama_cami"), rail = a.getYoldaRail();
			if ((rail != null) && rail.isShown()) {
				int[] p = new int[2], q = new int[2];
				View mic = a.getYoldaRail().getMicButton();
				glass.getLocationOnScreen(p);
				mic.getLocationOnScreen(q);
				int off = Math.abs(p[1] + glass.getHeight() - q[1] - mic.getHeight());
				if (off > 3 * s.getResources().getDisplayMetrics().density) b.append("cam Merhaba Yolda ile aynı çizgide bitmiyor (").append(off).append(" px) ");
			}
			return b.toString();
		});
		if (!why.isEmpty()) fails.add(nm + ": " + why);
		shot(nm);
	}

	/** 48 dp'den küçük dokunma alanı. */
	private static String small(View v) {
		if (v.getVisibility() != View.VISIBLE) return "";
		float d = v.getResources().getDisplayMetrics().density;
		StringBuilder b = new StringBuilder();
		if (v.isClickable() && (v.getWidth() > 0) && ((v.getWidth() < 43.5f * d) || (v.getHeight() < 43.5f * d)))
			b.append("küçük dokunma: ").append(v.getContentDescription()).append(' ').append(Math.round(v.getHeight() / d)).append(" dp ");
		if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) b.append(small(g.getChildAt(i)));
		return b.toString();
	}

	private static String alertState(MainActivityDelegate a) {
		me.aap.fermata.ui.view.YoldaAlertOverlay o = alertView(a);
		return ((o == null) || !me.aap.fermata.ui.view.YoldaAlertOverlay.isShown(a)) ? "" : o.stateForTest();
	}

	private static int[] alertBox(MainActivityDelegate a) {
		View c = alertView(a).getChildAt(0);
		return new int[]{c.getLeft(), c.getTop(), c.getWidth(), c.getHeight()};
	}

	/** Boyu ya da eni 0 kalmış ama içinde görünen parça olan kaplar: satır çökmüş demektir. */
	private static String collapsed(View v) {
		if ((v.getVisibility() != View.VISIBLE) || !(v instanceof ViewGroup g)) return "";
		StringBuilder b = new StringBuilder();
		boolean flat = (g.getHeight() == 0) && (g.getWidth() > 0);
		for (int i = 0; i < g.getChildCount(); i++) {
			View c = g.getChildAt(i);
			if (flat && (c instanceof ViewGroup x) && (x.getVisibility() == View.VISIBLE) && (x.getChildCount() > 0)) {
				b.append("çökmüş satır: ").append(c.getContentDescription()).append("; ");
				break;
			}
			b.append(collapsed(c));
		}
		return b.toString();
	}

	/**
	 * Sayfalar sütunlu hâlde ve tam ekranda (kullanıcı 27 Ara): Kişiler tam ekranda üç sütuna geçince dolmayan satır 0 boya
	 * iniyor, daireler başlığın üstüne biniyordu. İç sayfada soldaki düğmeler yalnız simge, üçü yan yana.
	 */
	@Test
	public void tamEkranSayfalar() {
		List<String> fails = new ArrayList<>();
		List<YoldaCalls.Contact> had = YoldaCalls.favorites(ctx());
		try {
			for (String[] k : new String[][]{{"859x396", "metal", "tek"}, {"859x396", "liquid", "pano"}, {"640x360", "classic", "deck"}}) {
				carSize(k[0]);
				me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), k[1]);
				setCarView(k[2]);
				YoldaCalls.setFavorites(ctx(), List.of(new YoldaCalls.Contact("Hayat ♥", "05550000001", null),
						new YoldaCalls.Contact("Ayşe Su", "05550000002", null)));
				if (scenario != null) scenario.close();
				scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
				waitIdle(5000);
				for (int id : new int[]{R.id.yolda_contacts_fragment, R.id.yolda_nearby_fragment, R.id.yolda_radar_fragment,
						R.id.yolda_channels_fragment, R.id.yolda_theme_fragment, R.id.yolda_menu_fragment, R.id.yolda_card_fragment}) {
					String nm = k[0] + "_" + k[1] + "_" + ctx().getResources().getResourceEntryName(id);
					onMain(a -> {
						a.showFragment(id);
						return null;
					});
					waitIdle(1800);
					for (boolean full : new boolean[]{false, true}) {
						onMain(a -> {
							a.setYoldaAreaFull(full);
							return null;
						});
						waitIdle(1000);
						String why = onMain(a -> {
							StringBuilder o = new StringBuilder(collapsed(a.getBody()));
							View tab = byDesc(a.findViewById(R.id.main_activity), "Sütunu göster");
							if (a.getYoldaRail().getVisibility() == View.VISIBLE) {
								o.append(railHas(a, "Geri", "Ana sayfa", "Tam ekran"));
								int y = -1;
								for (String n : new String[]{"Geri", "Ana sayfa", "Tam ekran"}) {
									View v = byDesc(a.getYoldaRail(), n);
									if (v == null) continue;
									int[] p = new int[2];
									v.getLocationInWindow(p);
									if ((y >= 0) && (y != p[1])) o.append(n).append(" aynı satırda değil; ");
									y = p[1];
									if (hasText(v)) o.append(n).append(" yazılı; ");
								}
							} else if (full && me.aap.fermata.ui.view.YoldaStyle.v5(a.getContext())) {
								if ((tab == null) || !tab.isShown()) o.append("sütunu geri getiren dil yok; ");
								else o.append(small(tab));
							}
							return o.toString();
						});
						if (!why.isEmpty()) fails.add(nm + (full ? " tam: " : ": ") + why);
						if (full || (id == R.id.yolda_contacts_fragment)) shot("sayfa_" + (full ? "tam_" : "") + nm);
					}
					onMain(a -> {
						a.setYoldaAreaFull(false);
						return null;
					});
				}
			}
		} finally {
			YoldaCalls.setFavorites(ctx(), had);
			me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), me.aap.fermata.ui.view.YoldaGlass.CLASSIC);
			setCarView("deck");
		}
		assertTrue(String.join("\n", fails), fails.isEmpty());
	}

	/** Yazı içeriğe göre kesik mi, 48 dp altı dokunma var mı, satır çökmüş mü. */
	private static String faults(MainActivityDelegate a) {
		View v = a.getActiveFragment().getView();
		return collapsed(v) + small(v) + cutText(v);
	}

	/**
	 * Yeni Ayarlar (kullanıcı onayı 27 Ara): bütün bölümler her biçimde ve ölçüde açılır, kesik yazı ve küçük dokunma yok;
	 * Geri önce Ayarlar'ın başına, sonra sayfadan çıkar; alt sayfadan dönünce aynı bölümde kalınır; onarım listesi dolu.
	 */
	@Test
	public void ayarlarSayfalari() {
		List<String> fails = new ArrayList<>();
		YoldaTomTom.setKey(ctx(), "deneme-anahtari"); // Hesaplar: anahtar durumu satırları da görünsün
		me.aap.fermata.ui.view.YoldaCarArt.set(ctx(), true); // Görünüm: Arabam'ın alt satırları ve plaka da görünsün
		String[] pages = {YoldaMenuFragment.HOME, YoldaMenuFragment.LOOK, YoldaMenuFragment.VOICE, YoldaMenuFragment.PLAY, YoldaMenuFragment.CAR,
				YoldaMenuFragment.ACCOUNTS, YoldaMenuFragment.REPAIR, YoldaMenuFragment.NEWS, YoldaMenuFragment.ABOUT, YoldaMenuFragment.PRIVACY,
				YoldaMenuFragment.LICENSES, YoldaMenuFragment.MYCAR, YoldaMenuFragment.CARLOOK, YoldaMenuFragment.CARPLACES};
		try {
			for (String[] k : new String[][]{{"859x396", "metal", "tek"}, {"800x384", "liquid", "pano"}, {"640x360", "classic", "deck"}, {"360x740", "metal", "deck"}}) {
				boolean land = !k[0].startsWith("360");
				carSize(k[0]);
				me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), k[1]);
				setCarView(k[2]);
				if (scenario != null) scenario.close();
				scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(land ? ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE : ActivityInfo.SCREEN_ORIENTATION_PORTRAIT));
				waitIdle(5000);
				YoldaLog.clear(ctx()); // önceki testin ve ekran boyu değişirkenki ara ölçülerin kaydı sayılmasın: sayfa asıl boyunda yeniden kurulur
				scenario.recreate();
				waitIdle(3500);
				for (String x : YoldaLog.read(ctx()).split("\n")) if (x.contains("Deste: ") && x.contains(" taştı")) fails.add("ana " + k[0] + ": " + x);
				YoldaLog.clear(ctx());
				shot("ana_" + k[0] + "_" + k[1]);
				for (String p : pages) {
					String nm = k[0] + "_" + k[1] + "_" + (p.isEmpty() ? "bas" : p);
					onMain(a -> {
						YoldaMenuFragment.open(a, p);
						return null;
					});
					waitIdle(1500);
					if (!p.equals(onMain(a -> (a.getActiveFragment() instanceof YoldaMenuFragment f) ? f.page() : "sayfa açılmadı"))) fails.add(nm + ": bölüm açılmadı");
					String why = onMain(YoldaCarSimTest::faults);
					if (!why.isEmpty()) fails.add(nm + ": " + why);
					shot("ayar_" + nm);
				}
				// seçimler ayrı pencerede değil sayfada açılır; Geri aynı bölüme döner
				for (String[] q : new String[][]{{YoldaMenuFragment.PLAY, "Uyku zamanlayıcısı", YoldaMenuFragment.PICK}, {YoldaMenuFragment.LOOK, "Arabam", YoldaMenuFragment.MYCAR}, {YoldaMenuFragment.CARLOOK, "Plaka", YoldaMenuFragment.FORM},
						{YoldaMenuFragment.MYCAR, "Renk ve plaka", YoldaMenuFragment.CARLOOK}, {YoldaMenuFragment.MYCAR, "Nerede görünsün", YoldaMenuFragment.CARPLACES},
						{YoldaMenuFragment.CAR, "Direksiyon tuşları", YoldaMenuFragment.PICK}, {YoldaMenuFragment.CAR, "Sesli karşılama", YoldaMenuFragment.PICK},
						{YoldaMenuFragment.ACCOUNTS, "TomTom", YoldaMenuFragment.FORM}, {YoldaMenuFragment.ACCOUNTS, "Gemini", YoldaMenuFragment.FORM},
						{YoldaMenuFragment.ACCOUNTS, "Xtream Codes", YoldaMenuFragment.FORM}, {YoldaMenuFragment.ABOUT, "Tanı günlüğü", YoldaMenuFragment.LOG}}) {
					String nm = k[0] + "_" + k[1] + "_" + q[1];
					onMain(a -> {
						YoldaMenuFragment.open(a, q[0]);
						return null;
					});
					waitIdle(900);
					String at = onMain(a -> {
						YoldaMenuFragment f = (YoldaMenuFragment) a.getActiveFragment();
						View row = byLabel(f.getView(), q[1]);
						if (row == null) return "satır yok";
						row.performClick();
						return f.page();
					});
					waitIdle(900);
					if (!q[2].equals(at)) {
						fails.add(nm + ": sayfa açılmadı (" + at + ")");
						continue;
					}
					String why = onMain(YoldaCarSimTest::faults);
					if (!why.isEmpty()) fails.add(nm + ": " + why);
					shot("ayar_" + k[0] + "_" + k[1] + "_sec_" + q[1].substring(0, 4).trim().toLowerCase(java.util.Locale.ROOT).replace('ı', 'i'));
					at = onMain(a -> {
						a.yoldaBack();
						return ((YoldaMenuFragment) a.getActiveFragment()).page();
					});
					if (!q[0].equals(at)) fails.add(nm + ": Geri bölüme dönmedi (" + at + ")");
				}
			}
			String slept = onMain(a -> { // seçince uygulanır ve bölüme döner; tuşlarda iki basamak
				YoldaMenuFragment.open(a, YoldaMenuFragment.PLAY);
				YoldaMenuFragment f = (YoldaMenuFragment) a.getActiveFragment();
				byLabel(f.getView(), "Uyku zamanlayıcısı").performClick();
				byLabel(f.getView(), "15 dakika").performClick();
				String r = f.page() + ((YoldaVoice.sleepAt > 0) ? "" : " (uyku kurulmadı)");
				YoldaVoice.cancelSleep();
				YoldaMenuFragment.open(a, YoldaMenuFragment.CAR);
				byLabel(f.getView(), "Direksiyon tuşları").performClick();
				byLabel(f.getView(), "Sonraki tuşu · dokun").performClick();
				if (byLabel(f.getView(), "Merhaba Yolda") == null) r += " (eylem adları Türkçe değil)";
				r += "," + f.page();
				a.yoldaBack();
				r += (byLabel(f.getView(), "Sonraki tuşu · dokun") != null) ? ",liste" : ",liste yok";
				a.yoldaBack();
				return r + "," + f.page();
			});
			if (!"oynatma,secim,liste,arac".equals(slept)) fails.add("seçim: " + slept);
			String form = onMain(a -> { // boş kaydedilmez; yazılan yeniden çizimde durur; Kaldır anahtarı siler
				YoldaMenuFragment.open(a, YoldaMenuFragment.ACCOUNTS);
				YoldaMenuFragment f = (YoldaMenuFragment) a.getActiveFragment();
				byLabel(f.getView(), "TomTom").performClick();
				byLabel(f.getView(), "Kaydet").performClick();
				String r = f.page();
				((android.widget.TextView) f.getView().findViewWithTag("giris0")).setText("abc");
				f.onConfigurationChanged(a.getContext().getResources().getConfiguration());
				return r;
			});
			waitIdle(700);
			form += onMain(a -> {
				YoldaMenuFragment f = (YoldaMenuFragment) a.getActiveFragment();
				android.widget.TextView in = f.getView().findViewWithTag("giris0");
				String r = "," + ((in == null) ? "kutu yok" : in.getText());
				byLabel(f.getView(), "Kaldır").performClick();
				return r + "," + f.page() + "," + YoldaTomTom.isEnabled(ctx());
			});
			if (!"giris,abc,hesaplar,false".equals(form)) fails.add("giriş: " + form);
			// Geri ve kalınan yer
			onMain(a -> {
				YoldaMenuFragment.open(a, YoldaMenuFragment.HOME);
				return null;
			});
			waitIdle(1500); // kutular ilk ölçümde yerleşir
			String s = onMain(a -> {
				YoldaMenuFragment f = (YoldaMenuFragment) a.getActiveFragment();
				byDesc(f.getView(), "Hakkında, Sürüm, gizlilik").performClick();
				String r = f.page();
				byLabel(f.getView(), "Gizlilik").performClick();
				r += "," + f.page();
				a.yoldaBack();
				r += "," + f.page();
				a.showFragment(R.id.settings_fragment);
				return r;
			});
			if (!"hakkinda,gizlilik,hakkinda".equals(s)) fails.add("gezinme: " + s);
			waitIdle(1500);
			shot("ayar_uzman");
			onMain(a -> {
				a.yoldaBack();
				return null;
			});
			waitIdle(1500);
			s = onMain(a -> (a.getActiveFragment() instanceof YoldaMenuFragment f) ? f.page() : String.valueOf(a.getActiveFragment()));
			if (!"hakkinda".equals(s)) fails.add("Uzman ayarlarından dönünce Hakkında'da kalmalı: " + s);
			s = onMain(a -> {
				a.yoldaBack();
				return (a.getActiveFragment() instanceof YoldaMenuFragment f) ? ("bölüm:" + f.page()) : "çıktı";
			});
			if (!"bölüm:".equals(s)) fails.add("Geri Ayarlar'ın başına dönmeli: " + s);
			s = onMain(a -> {
				a.yoldaBack();
				return "";
			});
			if (!waitFor(3000, () -> onMain(a -> a.getActiveFragmentId() != R.id.yolda_menu_fragment))) fails.add("başta Geri sayfadan çıkmalı");
		} finally {
			me.aap.fermata.ui.view.YoldaCarArt.resetForTest(ctx());
			YoldaTomTom.setKey(ctx(), null);
			me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), me.aap.fermata.ui.view.YoldaGlass.CLASSIC);
			setCarView("deck");
		}
		assertTrue(String.join("\n", fails), fails.isEmpty());
	}

	/**
	 * Ana sayfanın ilk çizimi (27 Ara: 859 dp genişlikte emülatörde 7-10 sn sürüyordu, 800'de 2 sn): ana iş parçacığı
	 * 50 ms'de bir örneklenir, takılmanın yeri günlüğe yazılır; aynı ekran ikinci kez açılırken uzun takılma olmamalı.
	 */
	@Test
	public void anaSayfaIlkCizim() {
		List<String> fails = new ArrayList<>();
		try {
			me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), "metal");
			setCarView("tek");
			for (String k : new String[]{"859x396", "800x384", "859x396", "870x402"}) {
				carSize(k);
				if (scenario != null) scenario.close();
				boolean first = scenario == null;
				Sampler smp = new Sampler();
				smp.start();
				scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
				waitIdle(6000);
				long block = smp.end(k + (first ? " ilk" : ""));
				if (!first && (block > 3000)) fails.add(k + ": tek takılma " + block + " ms");
			}
		} finally {
			me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), me.aap.fermata.ui.view.YoldaGlass.CLASSIC);
			setCarView("deck");
		}
		assertTrue(String.join("\n", fails), fails.isEmpty());
	}

	/** Ana iş parçacığını örnekler: en uzun takılma ve o sırada en çok görülen yerler. */
	private static final class Sampler extends Thread {
		private final java.util.Map<String, Integer> top = new java.util.HashMap<>(), deep = new java.util.HashMap<>();
		private final android.os.Handler main = new android.os.Handler(android.os.Looper.getMainLooper());
		private volatile long beat = android.os.SystemClock.uptimeMillis();
		private volatile boolean stop;
		private long worst;
		private int n;

		@Override
		public void run() {
			Runnable tick = () -> beat = android.os.SystemClock.uptimeMillis();
			while (!stop) {
				main.postAtFrontOfQueue(tick);
				try {
					Thread.sleep(50);
				} catch (InterruptedException ex) {
					return;
				}
				long busy = android.os.SystemClock.uptimeMillis() - beat;
				worst = Math.max(worst, busy);
				if (busy < 150) continue;
				n++;
				StackTraceElement[] st = android.os.Looper.getMainLooper().getThread().getStackTrace();
				java.util.Set<String> seen = new java.util.HashSet<>();
				boolean near = true;
				for (StackTraceElement e : st) {
					if (!e.getClassName().startsWith("me.aap.")) continue;
					String at = e.getClassName().substring(e.getClassName().lastIndexOf('.') + 1) + "." + e.getMethodName() + ":" + e.getLineNumber();
					if (near) top.merge(at + " ← " + st[0].getMethodName(), 1, Integer::sum);
					near = false;
					if (seen.add(at)) deep.merge(at, 1, Integer::sum);
				}
				if (near) top.merge("(Android) " + st[0].getClassName() + "." + st[0].getMethodName() + (st.length > 12 ? (" ← " + st[12].getClassName() + "." + st[12].getMethodName()) : ""), 1, Integer::sum);
			}
		}

		long end(String name) {
			stop = true;
			try {
				join(2000);
			} catch (InterruptedException ignore) {
			}
			android.util.Log.i("Yolda", "ÖRNEK " + name + ": en uzun takılma " + worst + " ms, " + n + " meşgul örnek");
			for (java.util.Map<String, Integer> m : List.of(top, deep)) {
				List<java.util.Map.Entry<String, Integer>> l = new ArrayList<>(m.entrySet());
				l.sort((x, y) -> y.getValue() - x.getValue());
				for (int i = 0; i < Math.min(28, l.size()); i++) android.util.Log.i("Yolda", "ÖRNEK " + name + ((m == top) ? " uç " : " geçen ") + l.get(i).getValue() + " " + l.get(i).getKey());
			}
			return worst;
		}
	}

	/**
	 * Sürüş güvenliği (kullanıcı isteği 27 Ara): varsayılan kapalı, kapalıyken sürüşte hiçbir şey değişmez. Açıkken araç
	 * hareket edince video ve site örtülür, klavye kapanır, ses sürer; araç durunca açılır.
	 */
	@Test
	public void surusGuvenligi() throws Exception {
		List<String> fails = new ArrayList<>();
		boolean gps = YoldaRadar.ignoreGps;
		YoldaRadar.ignoreGps = true;
		prefs().edit().remove(me.aap.fermata.ui.view.YoldaSafe.PREF).commit();
		try {
			carSize("859x396");
			me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), "metal");
			setCarView("tek");
			if (scenario != null) scenario.close();
			scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
			YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
			waitIdle(6000);
			me.aap.utils.async.FutureSupplier<List<me.aap.fermata.media.lib.MediaLib.PlayableItem>> f = onMain(a -> a.getLib().getItem("TV")
					.then(root -> ((me.aap.fermata.media.lib.MediaLib.BrowsableItem) root).getPlayableChildren(true)));
			me.aap.fermata.media.lib.MediaLib.PlayableItem tv = null;
			for (me.aap.fermata.media.lib.MediaLib.PlayableItem pi : f.get(null, 30, java.util.concurrent.TimeUnit.SECONDS))
				if ("TRT 1".equals(pi.getName())) tv = pi;
			me.aap.fermata.media.lib.MediaLib.PlayableItem ch = tv;
			if (ch != null) onMain(a -> {
				a.getBody().playItem(ch);
				return null;
			});
			boolean plays = waitFor(20_000, () -> onMain(a -> a.getMediaSessionCallback().isPlaying()));
			waitIdle(3000);
			if (onMain(a -> me.aap.fermata.ui.view.YoldaSafe.isOn(a.getContext()))) fails.add("varsayılan kapalı olmalı");
			drive(60, 2);
			if (me.aap.fermata.ui.view.YoldaSafe.hiding()) fails.add("kapalıyken görüntü örtüldü");
			shot("guvenlik_kapali");
			onMain(a -> {
				me.aap.fermata.ui.view.YoldaSafe.set(a.getContext(), true);
				return null;
			});
			drive(60, 3);
			if (!me.aap.fermata.ui.view.YoldaSafe.hiding()) fails.add("sürüşte örtülmedi");
			shot("guvenlik_tam");
			if (plays) {
				if (!onMain(a -> a.getMediaSessionCallback().isPlaying())) fails.add("ses sürmeli");
				int[] r = onMain(a -> {
					View v = a.getBody().getVideoView();
					if ((v == null) || !v.isShown()) return null;
					int[] p = new int[2];
					v.getLocationOnScreen(p);
					return new int[]{p[0], p[1], v.getWidth(), v.getHeight()};
				});
				if (r == null) fails.add("video ekranda değil");
				else {
					int light = light(r);
					if (light > 20) fails.add("video örtünün altından görünüyor: açık nokta %" + light);
				}
			}
			onMain(a -> {
				a.showFragment(R.id.home_fragment);
				return null;
			});
			drive(60, 3);
			shot("guvenlik_ana");
			onMain(a -> {
				a.showFragment(R.id.web_browser_fragment);
				return null;
			});
			drive(60, 4);
			shot("guvenlik_site");
			drive(0, 5);
			if (me.aap.fermata.ui.view.YoldaSafe.hiding()) fails.add("durunca açılmadı");
			shot("guvenlik_durdu");
		} finally {
			onMain(a -> {
				me.aap.fermata.ui.view.YoldaSafe.set(a.getContext(), false);
				a.getControlPanel().closePlayer();
				return null;
			});
			prefs().edit().remove(me.aap.fermata.ui.view.YoldaSafe.PREF).commit();
			YoldaRadar.ignoreGps = gps;
			me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), me.aap.fermata.ui.view.YoldaGlass.CLASSIC);
			setCarView("deck");
		}
		assertTrue(String.join("\n", fails), fails.isEmpty());
	}

	/** Verilen hızda {@code sec} saniye konum akışı. */
	private void drive(int kmh, int sec) {
		for (int i = 0; i <= sec; i++) {
			onMain(a -> {
				YoldaRadar.feed(41.01, 29.0, kmh, -1);
				return null;
			});
			waitIdle(1000);
		}
	}

	/** Ekranın bu bölümünde açık renkli noktaların yüzdesi (sol, üst, en, boy). */
	private static int light(int[] r) {
		android.graphics.Bitmap b = ui().takeScreenshot();
		if (b == null) return 0;
		android.graphics.Bitmap s = b.copy(android.graphics.Bitmap.Config.ARGB_8888, false);
		int n = 0, all = 0;
		for (int y = r[1] + r[3] / 10; y < Math.min(s.getHeight(), r[1] + r[3] * 9 / 10); y += 6)
			for (int x = r[0] + r[2] / 10; x < Math.min(s.getWidth(), r[0] + r[2] * 9 / 10); x += 6) {
				int c = s.getPixel(x, y);
				all++;
				if (android.graphics.Color.red(c) + android.graphics.Color.green(c) + android.graphics.Color.blue(c) > 210) n++;
			}
		return (all == 0) ? 0 : (n * 100 / all);
	}

	/** Satırın yazısından dokunulabilir satıra. */
	private static View byLabel(View v, String text) {
		if ((v instanceof android.widget.TextView t) && text.contentEquals(t.getText())) {
			View c = v;
			while ((c != null) && !c.isClickable()) c = (c.getParent() instanceof View p) ? p : null;
			return c;
		}
		if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) {
			View r = byLabel(g.getChildAt(i), text);
			if (r != null) return r;
		}
		return null;
	}

	private static boolean hasText(View v) {
		if (v instanceof android.widget.TextView t) return t.length() > 0;
		if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) if (hasText(g.getChildAt(i))) return true;
		return false;
	}

	/**
	 * Üst üste gelen uyarılar (kullanıcı 27 Ara): aynı camda sırayla okunur, önemli olan öne geçer; cam ana sayfada ve
	 * sütunun gizli olduğu tam alanda aynı yerde ve aynı boyda. Yol tarifi şeridi hap biçiminde.
	 */
	@Test
	public void uyarilarSirayla() {
		List<String> fails = new ArrayList<>();
		boolean gps = YoldaRadar.ignoreGps;
		try {
			shell("settings put global animator_duration_scale 1");
			YoldaRadar.ignoreGps = true;
			for (String[] k : new String[][]{{"870x402", "liquid"}, {"800x384", "metal"}}) {
				String nm = k[0] + "_" + k[1];
				carSize(k[0]);
				me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), k[1]);
				setCarView("tek");
				if (scenario != null) scenario.close();
				scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
				waitIdle(6000);
				String mola = "2 saattir ara vermeden sürüyorsun. Bir mola iyi gelir", hava = "Yağmur başladı, yol kaygan olabilir. Takip mesafeni artır ve hızını düşür",
						radar = "500 metre sonra radar, hız sınırı 70";
				String[] st = onMain(a -> {
					YoldaRadar.ahead = null;
					YoldaRadar.speed = 60;
					String[] r = new String[3];
					me.aap.fermata.ui.view.YoldaAlertOverlay.show(a, mola, false, 'f');
					me.aap.fermata.ui.view.YoldaAlertOverlay.show(a, hava, false, 'w');
					r[0] = alertState(a);
					me.aap.fermata.ui.view.YoldaAlertOverlay.show(a, radar, false, 'r');
					r[1] = alertState(a);
					int n = 0;
					ViewGroup g = a.findViewById(R.id.main_activity);
					for (int i = 0; i < g.getChildCount(); i++) if (g.getChildAt(i) instanceof me.aap.fermata.ui.view.YoldaAlertOverlay) n++;
					r[2] = String.valueOf(n);
					return r;
				});
				if (!st[0].equals(mola + " +1")) fails.add(nm + ": hava uyarısı molanın sırasını beklemeli: " + st[0]);
				if (!st[1].equals(radar + " +2")) fails.add(nm + ": radar öne geçmeli, ikisi beklemeli: " + st[1]);
				if (!"1".equals(st[2])) fails.add(nm + ": ekranda tek uyarı camı olmalı: " + st[2]);
				android.os.SystemClock.sleep(900);
				int[] w0 = onMain(YoldaCarSimTest::alertBox);
				if (!waitFor(9000, () -> onMain(YoldaCarSimTest::alertState).startsWith(mola))) fails.add(nm + ": kesilen mola uyarısı geri gelmedi: " + onMain(YoldaCarSimTest::alertState));
				if (!waitFor(9000, () -> onMain(YoldaCarSimTest::alertState).startsWith(hava))) fails.add(nm + ": hava uyarısı sırası gelince çıkmadı: " + onMain(YoldaCarSimTest::alertState));
				android.os.SystemClock.sleep(600);
				int[] w1 = onMain(a -> (alertView(a) == null) ? null : alertBox(a));
				shot("uyari_sira_" + nm);
				if (w1 != null) {
					if (!java.util.Arrays.equals(w0, w1)) fails.add(nm + ": uyarı camı aynı boyda kalmalı " + java.util.Arrays.toString(w0) + " / " + java.util.Arrays.toString(w1));
					String cut = onMain(a -> (alertView(a) == null) ? "" : cutText(alertView(a)));
					if (!cut.isEmpty()) fails.add(nm + ": " + cut);
				}
				if (!waitFor(12_000, () -> onMain(YoldaCarSimTest::alertState).isEmpty())) fails.add(nm + ": uyarılar bitince cam kapanmalı");
				// tam alan: sol sütun gizli, uyarı yine aynı yerde
				onMain(a -> {
					a.showFragment(R.id.yolda_radar_fragment);
					return null;
				});
				waitIdle(2000);
				onMain(a -> {
					a.setYoldaAreaFull(true);
					return null;
				});
				waitIdle(1200);
				onMain(a -> {
					me.aap.fermata.ui.view.YoldaAlertOverlay.show(a, radar, false, 'r');
					return null;
				});
				android.os.SystemClock.sleep(900);
				int[] w2 = onMain(a -> (alertView(a) == null) ? null : alertBox(a));
				shot("uyari_tam_alan_" + nm);
				if ((w2 != null) && !java.util.Arrays.equals(w0, w2)) fails.add(nm + ": tam alanda uyarı başka boyda " + java.util.Arrays.toString(w0) + " / " + java.util.Arrays.toString(w2));
				onMain(a -> {
					if (alertView(a) != null) alertView(a).dismiss();
					a.setYoldaAreaFull(false);
					a.showFragment(R.id.home_fragment);
					YoldaMapsNav.simulate("350 m", "Sola dön · Kuşdili Caddesi", "21 dk · 6,7 km · varış 14:24");
					return null;
				});
				waitIdle(2500);
				shot("yol_hap_" + nm);
				onMain(a -> {
					a.showFragment(R.id.yolda_radar_fragment);
					return null;
				});
				waitIdle(2500);
				shot("yol_hap_sayfa_" + nm);
				onMain(a -> {
					YoldaMapsNav.reset();
					YoldaMapsNav.simulateRemoved();
					return null;
				});
			}
		} finally {
			YoldaRadar.ignoreGps = gps;
			YoldaRadar.ahead = null;
			YoldaRadar.speed = -1;
		}
		assertTrue(String.join("\n", fails), fails.isEmpty());
	}

	private void alertShot(String nm, String tag, YoldaRadarCore.Ahead ah, int speed, String text, boolean urgent, char kind, List<String> fails) {
		onMain(a -> {
			YoldaRadar.ahead = ah;
			YoldaRadar.speed = speed;
			YoldaRadar.alertKind = kind;
			me.aap.fermata.ui.view.YoldaAlertOverlay.show(a, text, urgent);
			return null;
		});
		android.os.SystemClock.sleep(900);
		String why = onMain(a -> {
			me.aap.fermata.ui.view.YoldaAlertOverlay o = alertView(a);
			if (o == null) return "uyarı yok";
			return inside(o.getChildAt(0), a.getYoldaRail()) + cutText(o);
		});
		if (!why.isEmpty()) fails.add(nm + " " + tag + ": " + why);
		shot("uyari_" + nm + "_" + tag);
	}

	/** Ekranın bu yerinde kaç parlak (yazı renginde) nokta var. */
	private static int brightIn(android.graphics.Rect r) {
		android.graphics.Bitmap b = InstrumentationRegistry.getInstrumentation().getUiAutomation().takeScreenshot();
		if (b == null) return Integer.MAX_VALUE;
		int n = 0;
		for (int y = Math.max(0, r.top); y < Math.min(b.getHeight(), r.bottom); y += 2)
			for (int x = Math.max(0, r.left); x < Math.min(b.getWidth(), r.right); x += 2) {
				int c = b.getPixel(x, y);
				if (((c >> 16 & 0xFF) > 215) && ((c >> 8 & 0xFF) > 215) && ((c & 0xFF) > 215)) n++;
			}
		return n;
	}

	private static boolean waitFor(long ms, java.util.function.BooleanSupplier cond) {
		long end = android.os.SystemClock.uptimeMillis() + ms;
		while (android.os.SystemClock.uptimeMillis() < end) {
			if (cond.getAsBoolean()) return true;
			android.os.SystemClock.sleep(200);
		}
		return cond.getAsBoolean();
	}

	private static me.aap.fermata.ui.view.YoldaAlertOverlay alertView(MainActivityDelegate a) {
		ViewGroup g = a.findViewById(R.id.main_activity);
		for (int i = 0; i < g.getChildCount(); i++) if (g.getChildAt(i) instanceof me.aap.fermata.ui.view.YoldaAlertOverlay o) return o;
		return null;
	}

	/** Görünüm ekranda ve sol sütunun sağında mı. */
	private static String inside(View v, View rail) {
		int[] p = new int[2], r = new int[2];
		v.getLocationOnScreen(p);
		android.util.DisplayMetrics dm = v.getResources().getDisplayMetrics();
		if ((p[0] < 0) || (p[1] < 0) || (p[0] + v.getWidth() > dm.widthPixels) || (p[1] + v.getHeight() > dm.heightPixels + 2))
			return "ekrana sığmıyor " + p[0] + "," + p[1] + " " + v.getWidth() + "x" + v.getHeight();
		if ((rail == null) || !rail.isShown()) return "";
		rail.getLocationOnScreen(r);
		return (p[0] < r[0] + rail.getWidth()) ? "sol sütunun üstüne biniyor" : "";
	}

	/** Sayfadaki ilk yazı kutusu. */
	private static android.widget.EditText edit(View v) {
		if (v instanceof android.widget.EditText e) return e;
		if (v instanceof android.view.ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) {
			android.widget.EditText e = edit(g.getChildAt(i));
			if (e != null) return e;
		}
		return null;
	}

	private static String cutText(View v) {
		if (v.getVisibility() != View.VISIBLE) return "";
		if ((v instanceof android.widget.TextView t) && (t.getLayout() != null)) {
			for (int i = 0; i < t.getLayout().getLineCount(); i++) if (t.getLayout().getEllipsisCount(i) > 0) return "kesik yazı: " + t.getText();
			if ((t.getMaxLines() == 1) && (t.getLayout().getLineCount() > 1)) return "tek satıra sığmıyor: " + t.getText(); // üç noktasız kesilen
			String split = YoldaUiUxTest.splitWord(t);
			if (!split.isEmpty()) return split;
		}
		StringBuilder b = new StringBuilder();
		if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) b.append(cutText(g.getChildAt(i)));
		return b.toString();
	}

	/**
	 * Kullanıcı isteği (26 Ara): Tek Cam görünümü. Sol sütun tek cam, kartlar tek camın satırları, şerit tek parça; yazılar
	 * kesik değil, dokunma alanları en az 48 dp; Müzik'e gidip dönünce ekran eksiksiz ve öteki görünüme geçince kutular ayrı.
	 */
	@Test
	public void tekCam() {
		tekCamDene();
	}

	/** Oyun sayfasında betik çalıştırıp yanıtını bekler. */
	private String oyunJs(String js) {
		java.util.concurrent.atomic.AtomicReference<String> out = new java.util.concurrent.atomic.AtomicReference<>();
		onMain(a -> {
			YoldaGame g = YoldaGame.find(a);
			android.webkit.WebView w = (g == null) ? null : g.webForTest();
			if (w != null) w.evaluateJavascript(js, out::set);
			return null;
		});
		waitFor(20_000, () -> out.get() != null);
		return String.valueOf(out.get());
	}

	private boolean oyunBekle(String ekran, long ms) {
		return waitFor(ms, () -> oyunJs("window.yolda?yolda.durum():''").contains("\\\"e\\\":\\\"" + ekran + "\\\""));
	}

	/**
	 * Oyun: garaj açılır, yarış başlar; araba hareket edince araç ekranında sakin sahneye döner, geri tuşuyla kapanır.
	 * Araç bağlıyken telefonda "Araç ekranında" seçilince direksiyon ekranı gelir, düğmeleri en az 48 dp.
	 */
	@Test
	public void oyun() {
		try {
			carSize("800x384");
			setCarView("tek");
			if (scenario != null) scenario.close();
			scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
			YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
			waitIdle(6000);
			YoldaGame.rolForTest = "arac";
			onMain(a -> {
				YoldaGame.open(a);
				return null;
			});
			assertTrue("Oyun açılmadı: " + YoldaGame.stateForTest(), waitFor(60_000, () -> "hazır".equals(YoldaGame.stateForTest())));
			boolean garaj = oyunBekle("garaj", 120_000);
			assertTrue("Oyunun ilk karesi gelmedi", waitFor(60_000, () -> onMain(a -> (YoldaGame.find(a) != null) && YoldaGame.find(a).drawnForTest())));
			android.os.SystemClock.sleep(4000);
			shot("oyun_garaj");
			assertTrue("Garaj gelmedi: " + oyunJs("document.body.innerText"), garaj);
			String kucuk = oyunJs("[...document.querySelectorAll('#ui button')].map(b=>[b.getAttribute('aria-label')||b.innerText,b.getBoundingClientRect()]).filter(x=>x[1].height<47.5&&x[1].width>0).map(x=>x[0]).join()");
			String tasan = oyunJs("[...document.querySelectorAll('.mod')].filter(m=>[...m.querySelectorAll('b,span')].some(s=>{const r=document.createRange();r.selectNodeContents(s);return r.getBoundingClientRect().right>m.getBoundingClientRect().right-8})).map(m=>m.innerText).join()");
			assertEquals("Kart yazısı kenardan taşıyor", "\"\"", tasan);
			// parmakla çevirme: gerçek dokunuş, kartlar arası kaydırmaya kapılmadan arabaya ulaşır
			String yaw = "JSON.parse(yolda.durum()).yaw";
			double y0 = Double.parseDouble(oyunJs(yaw));
			long bas = android.os.SystemClock.uptimeMillis();
			for (int i = 0; i <= 14; i++) {
				int adim = i;
				onMain(a -> {
					android.view.View w = YoldaGame.find(a).webForTest(), kok = w.getRootView();
					int[] at = new int[2];
					w.getLocationInWindow(at);
					int act = (adim == 0) ? android.view.MotionEvent.ACTION_DOWN : (adim == 14) ? android.view.MotionEvent.ACTION_UP : android.view.MotionEvent.ACTION_MOVE;
					android.view.MotionEvent ev = android.view.MotionEvent.obtain(bas, android.os.SystemClock.uptimeMillis(), act,
							at[0] + w.getWidth() * (.55f + Math.min(adim, 13) * .028f), at[1] + w.getHeight() * .45f, 0);
					ev.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);
					kok.dispatchTouchEvent(ev);
					ev.recycle();
					return null;
				});
				android.os.SystemClock.sleep(40);
			}
			android.os.SystemClock.sleep(1500);
			double y1 = Double.parseDouble(oyunJs(yaw));
			shot("oyun_garaj_cevrildi");
			assertTrue("Araba parmakla dönmedi: " + y0 + " → " + y1, Math.abs(y1 - y0) > .8);
			// plaka oyunun kendi tuşlarıyla değişir (sistem klavyesi ekranı yeniden kurup yazmayı kapatıyordu)
			oyunJs("document.querySelector('[data-a=plaka]').click()");
			for (int i = 0; i < 11; i++) oyunJs("document.querySelector('[data-p=\"<\"]').click()");
			for (char c : "35 ABC 77".toCharArray()) oyunJs("document.querySelector('[data-p=\"" + c + "\"]').click()");
			android.os.SystemClock.sleep(1500);
			shot("oyun_plaka");
			oyunJs("document.querySelector('[data-a=plkal]').click()");
			String plaka = oyunJs("document.querySelector('.plk b').textContent");
			for (String s : new String[]{"ayar", "gorev"}) {
				oyunJs("document.querySelector('[data-a=" + s + "]').click()");
				android.os.SystemClock.sleep(1500);
				shot("oyun_" + s);
				oyunJs("document.querySelector('[data-a=" + (s.equals("ayar") ? "kapa" : "garaj") + "]').click()");
			}
			assertEquals("Plaka değişmedi", "\"35 ABC 77\"", plaka);
			oyunJs("yolda.komut('basla','')");
			boolean sur = oyunBekle("oyun", 240_000);
			android.os.SystemClock.sleep(6000);
			shot("oyun_yaris");
			assertTrue("Yarış başlamadı", sur);
			// yeni harita, yağmur: silecekler ve damlalar; korna ve selektör hata vermez
			oyunJs("yolda.komut('basla',JSON.stringify({harita:'yayla',hava:'yagmur',saat:'gunduz',mod:'surus',yol:'tek'}))");
			android.os.SystemClock.sleep(1500);
			boolean yayla = oyunBekle("oyun", 240_000);
			oyunJs("yolda.komut('selek','')");
			oyunJs("yolda.komut('korna','1')");
			android.os.SystemClock.sleep(5000);
			oyunJs("yolda.komut('korna','0')");
			shot("oyun_yayla");
			assertTrue("Yeni harita açılmadı", yayla);
			YoldaGame.speedForTest = 60;
			boolean canli = oyunBekle("canli", 240_000);
			android.os.SystemClock.sleep(6000);
			shot("oyun_canli");
			assertTrue("Araba giderken sakin sahneye geçmedi", canli);
			assertTrue("Gösterge arabanın hızını göstermeli: " + oyunJs("document.getElementById('hz').textContent"),
					waitFor(60_000, () -> oyunJs("document.getElementById('hz').textContent").matches("\"(5[7-9]|6[0-2])\"")));
			// araba sağa dönüyor: oyundaki yol da sağa kıvrılır, direksiyon döner
			YoldaGame.turnForTest = 9;
			android.os.SystemClock.sleep(6000);
			shot("oyun_canli_donus");
			YoldaGame.turnForTest = 0;
			// yolcu telefondan başlatır: araba giderken de istediği gibi oynar; bırakınca ekran yine arabayı izler
			oyunJs("window.dt=setInterval(()=>yolda.gir(0,0,1,0),200);yolda.komut('basla','')");
			boolean yolcu = oyunBekle("oyun", 240_000);
			android.os.SystemClock.sleep(8000);
			String hal = oyunJs("yolda.durum()");
			shot("oyun_yolcu");
			oyunJs("clearInterval(window.dt)");
			assertTrue("Yolcu araba giderken oynayamadı", yolcu);
			assertTrue("Yolcu oynarken oyun arabayı izlemeye döndü: " + hal, hal.contains("oyun"));
			assertTrue("Yolcu bırakınca ekran arabayı izlemeli", oyunBekle("canli", 240_000));
			onMain(a -> {
				a.onBackPressed();
				return null;
			});
			assertTrue("Geri tuşu oyunu kapatmadı", waitFor(10_000, () -> onMain(a -> YoldaGame.find(a) == null)));
			YoldaGame.speedForTest = 0;
			YoldaGame.rolForTest = "yolcu";
			onMain(a -> {
				YoldaGame.open(a);
				return null;
			});
			assertTrue("Yolcu ekranı gelmedi", oyunBekle("garaj", 120_000));
			oyunJs("document.querySelector('[data-s=\"yer:arac\"]').click()");
			oyunJs("document.querySelector('[data-a=sec]').click()");
			android.os.SystemClock.sleep(2500);
			shot("oyun_harita");
			// iki telefonla yarış: karekod çıkar, adresteki sayfa oyunun kendisidir; anahtarı bilmeyene kapalı
			oyunJs("document.querySelector('[data-mod=yaris]')||yolda.geri()");
			android.os.SystemClock.sleep(800);
			oyunJs("document.querySelector('[data-mod=yaris]').click()");
			oyunJs("document.querySelector('[data-a=sec]').click()");
			oyunJs("document.querySelector('[data-a=ikiAc]').click()");
			android.os.SystemClock.sleep(2500);
			shot("oyun_iki");
			YoldaLan lan = YoldaGame.lanForTest();
			assertNotNull("İki kişi bağlantısı açılmadı", lan);
			String kok = "http://127.0.0.1:" + lan.port();
			try {
				java.net.HttpURLConnection h = (java.net.HttpURLConnection) new java.net.URL(kok + lan.path() + "?k").openConnection();
				assertEquals(200, h.getResponseCode());
				h = (java.net.HttpURLConnection) new java.net.URL(kok + "/index.html").openConnection();
				assertEquals(404, h.getResponseCode());
			} catch (java.io.IOException ex) {
				throw new AssertionError(ex);
			}
			oyunJs("document.querySelector('[data-a=ikiKapat]').click()");
			assertNull("Vazgeçince bağlantı kapanmalı", YoldaGame.lanForTest());
			oyunJs("document.querySelector('[data-a=basla]').click()");
			boolean kum = oyunBekle("kumanda", 20_000);
			android.os.SystemClock.sleep(1500);
			shot("oyun_kumanda");
			assertTrue("Direksiyon ekranı gelmedi", kum);
			oyunJs("document.querySelector('[data-a=kapat]').click()");
			assertTrue("Yolda düğmesi uygulamaya döndürmedi", waitFor(10_000, () -> onMain(x -> YoldaGame.find(x) == null)));
			assertEquals("48 dp altı düğme", "\"\"", kucuk);
		} finally {
			YoldaGame.rolForTest = null;
			YoldaGame.speedForTest = -1;
			YoldaIdle.run(scenario, a -> a.getActivityDelegate().onSuccess(d -> {
				YoldaGame g = YoldaGame.find(d);
				if (g != null) g.close();
			}));
			shell("wm size reset");
			shell("wm density reset");
		}
	}

	@androidx.annotation.Nullable
	private static TextView textOf(View v, String s) {
		if ((v instanceof TextView t) && t.isShown() && s.contentEquals(t.getText())) return t;
		if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) {
			TextView t = textOf(g.getChildAt(i), s);
			if (t != null) return t;
		}
		return null;
	}

	private static void rowNameSizes(View v, java.util.Set<Integer> s) {
		if ((v instanceof me.aap.fermata.ui.view.YoldaFitText t) && "ad".equals(t.getTag())) {
			s.add(Math.round(t.getTextSize()));
		}
		else if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) rowNameSizes(g.getChildAt(i), s);
	}

	private void tekCamDene() {
		List<String> fails = new ArrayList<>();
		android.graphics.Bitmap bm = android.graphics.Bitmap.createBitmap(300, 300, android.graphics.Bitmap.Config.ARGB_8888);
		new android.graphics.Canvas(bm).drawColor(0xFFB4452F);
		try {
			shell("settings put global animator_duration_scale 1");
			me.aap.fermata.ui.view.YoldaSky.forced = me.aap.fermata.ui.view.YoldaSky.NONE;
			String[][] all = {{"800x384", "metal"}, {"800x384", "liquid"}, {"800x384", "lens"}, {"800x384", "classic"}, {"1280x720", "liquid"}, {"640x480", "liquid"},
					{"870x402", "liquid", "2"}}; // sonuncusu: oynatıcı büyük (v2-413'te kart adları "Yol ta…" kalıyordu)
			for (String[] k : all) {
				String nm = k[0] + "_" + k[1];
				carSize(k[0]);
				prefs().edit().putInt(YoldaDeckFragment.PREF_PANO_SIZE, (k.length > 2) ? 2 : 1).commit();
				me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), k[1]);
				setCarView("tek");
				if (scenario != null) scenario.close();
				scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
				waitIdle(6000);
				for (int i = 0; i < 40; i++) {
					if (onMain(a -> me.aap.fermata.ui.view.YoldaGlow.of(a.findViewById(R.id.main_activity)).settled())) break;
					android.os.SystemClock.sleep(500);
				}
				shot("tek_" + nm);
				String why = wrongSize(k[0]) + onMain(YoldaCarSimTest::oneGlass);
				if (!why.isEmpty()) fails.add(nm + ": " + why);
				if (k[0].equals("640x480")) { // uzun şarkı adı sessizce yarım kalıyordu (1 Oca)
					YoldaDeckFragment.songForTest = new String[]{"Never Gonna Give You Up", "Rick Astley"};
					onMain(a -> {
						me.aap.fermata.ui.view.YoldaArt.forTest(bm, true);
						return null;
					});
					android.os.SystemClock.sleep(5000);
					shot("tek_" + nm + "_sarki");
					why = onMain(a -> {
						TextView t = textOf(a.getActiveFragment().getView(), "Never Gonna Give You Up");
						if ((t == null) || (t.getLayout() == null)) return "şarkı adı yok";
						int n = t.getLayout().getLineCount();
						return ((t.getLayout().getLineEnd(n - 1) < t.length()) || (t.getLayout().getEllipsisCount(n - 1) > 0)) ? "şarkı adı yarım" : "";
					}) + onMain(a -> {
						java.util.TreeSet<Integer> s = new java.util.TreeSet<>();
						rowNameSizes(a.getActiveFragment().getView(), s);
						return (!s.isEmpty() && (s.last() > s.first() * 1.14f)) ? (" sağ camda kart adları farklı boyda: " + s) : "";
					});
					if (!why.isEmpty()) fails.add(nm + " uzun ad: " + why);
					YoldaDeckFragment.songForTest = null;
				}
				if (!k[0].equals("800x384")) continue;
				YoldaDeckFragment.songForTest = new String[]{"Gesi Bağları", "Barış Manço"};
				me.aap.fermata.ui.view.YoldaRail.songForTest = "Gesi Bağları (Canlı kayıt)"; // uzun ad iki satıra yayılır
				onMain(a -> {
					me.aap.fermata.ui.view.YoldaArt.forTest(bm, true);
					me.aap.fermata.ui.view.YoldaGlow.of(a.findViewById(R.id.main_activity)).invalidateSelf();
					return null;
				});
				android.os.SystemClock.sleep(5000);
				shot("tek_" + nm + "_sarki");
				why = onMain(YoldaCarSimTest::oneGlass);
				if (!why.isEmpty()) fails.add(nm + " şarkı: " + why);
				why = onMain(a -> { // üç nokta: menü sağ camda açılır, ayrı pencere yok
					View dots = byDesc(a.getActiveFragment().getView(), "Diğer seçenekler");
					if (dots == null) return "üç nokta düğmesi yok";
					dots.performClick();
					return "";
				});
				android.os.SystemClock.sleep(900);
				shot("tek_" + nm + "_menu");
				if (why.isEmpty()) why = onMain(a -> {
					float d = a.getContext().getResources().getDisplayMetrics().density;
					View fv = a.getActiveFragment().getView(), x = byDesc(fv, "Menüyü kapat"), set = byDesc(fv, "Ayarlar"), ed = byDesc(fv, "Düzenle: Kartların yeri");
					if ((x == null) || (set == null) || (ed == null)) return "menü açılmadı";
					StringBuilder o = new StringBuilder();
					ViewGroup m = (ViewGroup) set.getParent();
					int[] ms = span(m), rg = span(a.getYoldaRail().getGlass());
					same(o, "menü camı üstü / sol cam üstü", ms[0], rg[0]);
					same(o, "menü camı altı / sol cam altı", ms[1], rg[1]);
					for (int i = 0; i < m.getChildCount(); i++) if (m.getChildAt(i).getHeight() < 48 * d - 1) o.append("menü satırı küçük; ");
					x.performClick();
					if (byDesc(fv, "Diğer seçenekler") == null) o.append("✕ menüyü kapatmıyor; ");
					return o.toString();
				});
				if (!why.isEmpty()) fails.add(nm + " menü: " + why);
				android.os.SystemClock.sleep(500);
				onMain(a -> { // şeritten Müzik'e: cam akar
					View st = findStrip(a.getBody());
					if (st != null) byDesc(st, "Müzik").performClick();
					return null;
				});
				android.os.SystemClock.sleep(200);
				shot("tek_" + nm + "_akis");
				waitIdle(3500);
				shot("tek_" + nm + "_muzik");
				float al = onMain(a -> (a.getActiveFragment() == null) ? -1f : alpha(a.getActiveFragment().getView()));
				if (al < 1f) fails.add(nm + ": açılan sayfa saydam kaldı " + al);
				onMain(a -> {
					a.yoldaGoHome();
					return null;
				});
				waitIdle(3500);
				shot("tek_" + nm + "_donus");
				why = onMain(YoldaCarSimTest::oneGlass);
				if (!why.isEmpty()) fails.add(nm + " dönüş: " + why);
				YoldaDeckFragment.songForTest = null;
				me.aap.fermata.ui.view.YoldaRail.songForTest = null;
				onMain(a -> {
					me.aap.fermata.ui.view.YoldaArt.forTest(null, false);
					((YoldaDeckFragment) a.getActiveFragment()).setHomeView("pano");
					return null;
				});
				waitIdle(2500);
				String side = onMain(YoldaCarSimTest::sideGlass);
				if (!side.isEmpty()) fails.add(nm + ": Pano'da " + side);
			}
		} finally {
			YoldaDeckFragment.songForTest = null;
			me.aap.fermata.ui.view.YoldaRail.songForTest = null;
			shell("settings put global animator_duration_scale 0");
			me.aap.fermata.ui.view.YoldaSky.forced = -1;
			me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), me.aap.fermata.ui.view.YoldaGlass.CLASSIC);
			prefs().edit().remove(YoldaDeckFragment.PREF_PANO_SIZE).commit();
			setCarView("deck");
		}
		assertTrue("Tek Cam: " + fails, fails.isEmpty());
	}

	/**
	 * v2-412'de sol sütun kurulurken hata verip hiç görünmedi (kullanıcı: "Soldaki menü kayboldu"). Her cam görünümünde ve
	 * her ana ekran düzeninde sütun, dört kısayolu, Merhaba Yolda ve iç sayfada Geri / Ana sayfa ekranda; kurulum hatasız.
	 */
	@Test
	public void solSutunHepVar() {
		List<String> fails = new ArrayList<>();
		YoldaLog.clear(ctx());
		try {
			for (String look : ALL_LOOKS) {
				carSize("800x384");
				me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), look);
				setCarView("tek");
				if (scenario != null) scenario.close();
				scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
				waitIdle(4000);
				for (String view : new String[]{"tek", "pano", "grid", "dash", "deck"}) {
					onMain(a -> {
						((YoldaDeckFragment) a.getActiveFragment()).setHomeView(view);
						return null;
					});
					waitIdle(1800);
					String why = onMain(a -> railHas(a, "Eve git", "İşe git", "Benzinlik", "Otopark"));
					why += onMain(a -> { // saat camı her görünümde: yazısı tam, kapsülün içinde
						ViewGroup h = (ViewGroup) a.getYoldaRail().getChildAt(0);
						return cutText(h) + ((h.getHeight() < 47 * a.getContext().getResources().getDisplayMetrics().density) ? "saat camı alçak " + h.getHeight() : "");
					});
					why += onMain(YoldaCarSimTest::sideGlass);
					shot("saat_" + look + "_" + view);
					why += onMain(a -> { // müzik başlayınca oynatıcı böyle yapar (v2-413: ana sayfada içi boş yuvarlak)
						a.getFloatingButton().setVisibility(View.VISIBLE);
						a.getFloatingButton().setScale(1f);
						return a.getFloatingButton().isShown() ? "yüzen boş düğme" : "";
					});
					if (!why.isEmpty()) {
						fails.add(look + "/" + view + ": " + why);
						shot("sutun_" + look + "_" + view);
					}
				}
				onMain(a -> {
					a.showFragment(R.id.yolda_weather_fragment);
					return null;
				});
				waitIdle(1800);
				String why = onMain(a -> railHas(a, "Geri", "Ana sayfa", "Tam ekran") + sideGlass(a));
				shot("saat_" + look + "_ic");
				if (!why.isEmpty()) fails.add(look + "/iç sayfa: " + why);
			}
			for (String s : YoldaLog.read(ctx()).split("\n")) if (s.contains("Kurulum hatası")) fails.add(s);
		} finally {
			me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), me.aap.fermata.ui.view.YoldaGlass.CLASSIC);
			setCarView("deck");
		}
		assertTrue("Sol sütun: " + fails, fails.isEmpty());
	}

	private static String railHas(MainActivityDelegate a, String... names) {
		me.aap.fermata.ui.view.YoldaRail r = a.getYoldaRail();
		if (r == null) return "sütun kurulmadı";
		if (!r.isShown()) return "sütun gizli";
		StringBuilder out = new StringBuilder();
		float d = a.getContext().getResources().getDisplayMetrics().density;
		if (!r.getMicButton().isShown()) out.append("Merhaba Yolda yok; ");
		for (String n : names) {
			View v = byDesc(r, n);
			if ((v == null) || !v.isShown() || (v.getHeight() < 40 * d) || (v.getWidth() < 48 * d)) out.append(n).append((v == null) ? " yok; " : " küçük; ");
		}
		return out.toString();
	}

	/** Sol sütunun camı (her görünümde tek): kutular birbirine ve kenarlara bitişik, ayrı zeminleri yok, yazılar tam. */
	private static String sideGlass(MainActivityDelegate a) {
		ViewGroup g = (ViewGroup) a.getYoldaRail().getGlass();
		StringBuilder out = new StringBuilder(cutText(g));
		if (g.getBackground() == null) out.append("sol camın zemini yok; ");
		int at = span(g)[0], end = span(g)[1];
		for (int i = 0; i < g.getChildCount(); i++) {
			View c = g.getChildAt(i);
			if (!c.isShown()) continue;
			int[] s = span(c);
			if (Math.abs(s[0] - at) > 3) out.append("sol camda ").append(s[0] - at).append(" px boşluk; ");
			at = s[1];
		}
		if (Math.abs(at - end) > 8) out.append("sol camın altı ").append(end - at).append(" px boş; ");
		return out.toString();
	}

	private static boolean on(View v) {
		return (v != null) && v.isShown();
	}

	/** Tek Cam ekranının eksikleri (boşsa sorun yok). */
	private static String oneGlass(MainActivityDelegate a) {
		StringBuilder out = new StringBuilder();
		float d = a.getContext().getResources().getDisplayMetrics().density;
		me.aap.fermata.ui.view.YoldaRail rail = a.getYoldaRail();
		View strip = findStrip(a.getBody());
		if (strip == null) return "alt şerit yok";
		if ((rail == null) || !rail.isShown()) return "sol sütun yok";
		if ((strip instanceof me.aap.fermata.ui.view.YoldaOne.Dock dk) && (dk.marked() >= 0)) out.append("ana sayfada işaretli düğme ").append(dk.marked()).append("; ");
		if (alpha(strip) < 1f) out.append("şerit saydam; ");
		if ((rail != null) && rail.isShown()) {
			View g = rail.getGlass();
			if (g == null) return "sol cam yok";
			if (alpha(g) < 1f) out.append("sol cam saydam; ");
			int[] s = span(strip);
			same(out, "Merhaba Yolda altı / şerit altı", span(rail.getMicButton())[1], s[1]);
			same(out, "Merhaba Yolda üstü / şerit üstü", span(rail.getMicButton())[0], s[0]);
		}
		ViewGroup outer = (ViewGroup) strip.getParent(), row = (ViewGroup) outer.getChildAt(outer.indexOfChild(strip) - 1);
		ViewGroup sv = (ViewGroup) ((ViewGroup) row.getChildAt(row.getChildCount() - 1)).getChildAt(0), grid = (ViewGroup) sv.getChildAt(0);
		if (alpha(sv) < 1f) out.append("sağ cam saydam; ");
		same(out, "sağ cam üst", span(sv)[0], span(row)[0]);
		same(out, "sağ cam alt", span(sv)[1], span(row)[1]);
		if (grid.getChildCount() == 0) return out + "satır yok";
		if (rail.getGlass() != null) { // kullanıcı onayı 27 Ara: sol, orta ve sağ aynı çizgilerde
			int[] g = span(rail.getGlass()), sr = span(sv);
			same(out, "sol cam üst / sağ cam üst", g[0], sr[0]);
			same(out, "sol cam alt / sağ cam alt", g[1], sr[1]);
			int n = 0;
			for (int i = 0; i < grid.getChildCount(); i++) if (span(grid.getChildAt(i))[0] < sr[1] - 2) n++;
			ViewGroup menu = (ViewGroup) rail.getLastMenuRow().getParent();
			if ((n >= 3) && (menu.getChildCount() == 2)) for (int i = 0; i < 2; i++)
				same(out, (i + 1) + ". kısayol satırı / sağdaki satır", span(menu.getChildAt(i))[0], span(grid.getChildAt(n - 2 + i))[0]);
			View play = byDesc(row, "Oynat / duraklat"), cover = byDesc(row, "Çalanın kapağı: oynatıcıyı aç"), date = rail.getDateView();
			if (span(rail.getChildAt(0))[1] > g[0] - 4 * d) out.append("saat camı sol cama yapışık; ");
			if ((YoldaWeather.cachedNow() != null) && !((TextView) date).getText().toString().contains("°")) out.append("saatin yanında derece yok; ");
			View pen = byDesc(a.getActiveFragment().getView(), "Görünüm seç");
			if ((pen != null) && !(((View) pen.getParent()).getForeground() instanceof me.aap.fermata.ui.view.YoldaOne.Sheen))
				throw new AssertionError("Görünüm camının kenarı müzikle parlamıyor");
			if (pen == null) out.append("üst kapsül yok; ");
			else if (sv.getWidth() >= 176 * d) { // kullanıcı isteği 27 Ara: üst kapsül altındaki camla aynı genişlikte
				View cap = (View) pen.getParent();
				same(out, "saat camı üstü / düğme kapsülü üstü", span(rail.getChildAt(0))[0], span(cap)[0]);
				same(out, "saat camı altı / düğme kapsülü altı", span(rail.getChildAt(0))[1], span(cap)[1]);
				int[] c = new int[2], q = new int[2];
				cap.getLocationOnScreen(c);
				sv.getLocationOnScreen(q);
				same(out, "üst kapsül solu / sağ cam solu", c[0], q[0]);
				same(out, "üst kapsül sağı / sağ cam sağı", c[0] + cap.getWidth(), q[0] + sv.getWidth());
			}
			boolean side = (a.getActiveFragment() instanceof YoldaDeckFragment df) && df.oneSide;
			if (side && (play != null) && play.isShown()) { // eriyen kapak: ad, düğmeler ve ilerleme birbirine binmeden sığar
				View title = byDesc(row, "Şimdi çalıyor: oynatıcıyı aç"), seek = byDesc(row, "İlerleme: sarmak için kaydır"), next = byDesc(row, "Sonraki"), prev = byDesc(row, "Önceki");
				boolean radio = (seek == null); // son çalan radyo: ilerlemenin yerinde istasyon çizgisi
				if (radio) seek = byDesc(row, "İstasyonlar");
				if (seek == null) return out + "ne ilerleme ne istasyon çizgisi var";
				int[] p = span(play), t = span(title), s = span(seek), c = new int[2], q = new int[2];
				if (t[0] < g[0] - 1) out.append("şarkı adı kapağın üstünden taşıyor; ");
				if (p[0] < t[1] - 1) out.append("düğmeler ada biniyor; ");
				if (p[1] > s[0] + 8 * d) out.append("düğmeler ilerlemeye biniyor; ");
				if (!radio && (Math.abs(s[1] - g[1]) > 1)) out.append("ilerleme alanı camlarla aynı çizgide bitmiyor ").append(s[1]).append('/').append(g[1]).append("; ");
				next.getLocationOnScreen(c);
				sv.getLocationOnScreen(q);
				if (c[0] + next.getWidth() > q[0]) out.append("sonraki düğmesi sağ cama biniyor; ");
				for (View b : new View[]{prev, play, next}) if ((b.getWidth() < 48 * d - 1) || (b.getHeight() < 48 * d - 1)) out.append("küçük düğme: ").append(b.getContentDescription()).append("; ");
			} else if ((play != null) && play.isShown() && !on(byDesc(row, "İstasyonlar"))) { // radyoda düğmelerin altında istasyonlar var
				int[] p = span(play), l = span(grid.getChildAt(n - 1));
				if (Math.abs(p[0] + p[1] - l[0] - l[1]) > 6) out.append("oynat düğmesi son satırın ortasında değil; ");
			}
			if ((YoldaDeckFragment.songForTest != null) && (cover != null) && cover.isShown() && (Math.abs(span(cover)[0] - g[0]) > 1))
				out.append("kapak camlarla aynı çizgide başlamıyor ").append(span(cover)[0]).append('/').append(g[0]).append("; ");
		}
		for (int i = 0; i < grid.getChildCount(); i++) if (alpha(grid.getChildAt(i)) < 1f) out.append(i).append(". satır saydam; ");
		List<View> in = new ArrayList<>();
		collectAll(strip, in);
		collectAll(sv, in);
		if ((rail != null) && rail.isShown()) collectAll(rail, in);
		for (View v : in) {
			if (!v.isShown() || (v.getWidth() == 0)) continue;
			if (v.isClickable() && ((v.getWidth() < 48 * d - 1) || (v.getHeight() < 47 * d)))
				out.append("küçük dokunma: ").append(v.getContentDescription()).append(' ').append(Math.round(v.getWidth() / d)).append('x').append(Math.round(v.getHeight() / d)).append("; ");
			if ((v instanceof TextView tx) && (tx.length() > 0) && (tx.getLayout() != null) && ((tx.getLayout().getEllipsisCount(tx.getLayout().getLineCount() - 1) > 0)
					|| (tx.getLayout().getHeight() + tx.getPaddingTop() + tx.getPaddingBottom() > tx.getHeight() + 2)))
				out.append("kesik yazı: ").append(tx.getText()).append("; ");
		}
		return out.toString();
	}

	/** Kullanıcı isteği (26 Ara): bekleme saati Liquid'le uyumlu, gece modu belli. Dört görünüm, gündüz ve gece; düğme gerçekten değiştirir. */
	@Test
	public void bekleSaatiCam() {
		List<String> fails = new ArrayList<>();
		String was = me.aap.fermata.ui.view.YoldaGlass.look(ctx());
		android.content.SharedPreferences p = ctx().getSharedPreferences(me.aap.fermata.ui.view.YoldaStyle.PREFS, android.content.Context.MODE_PRIVATE);
		try {
			carSize("800x384");
			for (String look : ALL_LOOKS) {
				me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), look);
				setCarView("pano");
				if (scenario != null) scenario.close();
				scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
				waitIdle(5000);
				me.aap.fermata.ui.view.YoldaIdleClock.setNightMode(ctx(), "off");
				p.edit().putInt("idle_clock_min", 1).commit();
				me.aap.fermata.ui.view.YoldaIdleClock.expireForTest();
				waitIdle(4000);
				if (!clockShown()) {
					fails.add(look + ": saat gelmedi");
					continue;
				}
				shot("saat_" + look + "_gunduz");
				if (!onMain(a -> me.aap.fermata.ui.view.YoldaIdleClock.tapNightForTest(a.findViewById(R.id.main_activity))))
					fails.add(look + ": gece düğmesi yok");
				waitIdle(2500);
				shot("saat_" + look + "_gece");
				if (!me.aap.fermata.ui.view.YoldaIdleClock.night(ctx())) fails.add(look + ": düğme gece modunu açmadı");
				if (!clockShown()) fails.add(look + ": düğme saati kapattı");
				float rail = onMain(a -> (a.getYoldaRail() == null) ? -1f : a.getYoldaRail().getAlpha());
				if (rail > 0.7f) fails.add(look + ": gece sol sütun kararmadı " + rail);
				if (look.equals(me.aap.fermata.ui.view.YoldaGlass.LIQUID)) for (String mode : new String[]{"strip", "ring", "side"}) {
					p.edit().putString("idle_clock_media", mode).commit();
					me.aap.fermata.ui.view.YoldaIdleClock.mediaForTest("Gesi Bağları", "Barış Manço");
					waitIdle(1500);
					shot("saat_liquid_gece_" + mode);
				}
				me.aap.fermata.ui.view.YoldaIdleClock.mediaForTest(null, null);
				p.edit().putInt("idle_clock_min", 0).commit();
				waitIdle(2500);
				rail = onMain(a -> (a.getYoldaRail() == null) ? 1f : a.getYoldaRail().getAlpha());
				if (rail < 1f) fails.add(look + ": saat kapanınca sol sütun loş kaldı");
			}
		} finally {
			me.aap.fermata.ui.view.YoldaIdleClock.mediaForTest(null, null);
			p.edit().putInt("idle_clock_min", 0).remove("idle_clock_media").remove("idle_clock_night_mode").commit();
			me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), was);
		}
		assertTrue("Bekleme saati: " + fails, fails.isEmpty());
	}

	private static final String[] STRIP = {"Kişiler", "Müzik", "TV"};

	/** Şerit düğmelerinin yeri: "sol-en-yükseklik" (dp), görünümler arasında karşılaştırılır. */
	private static String strip(MainActivityDelegate a) {
		List<View> all = new ArrayList<>();
		collectAll(a.getBody(), all);
		float d = a.getBody().getResources().getDisplayMetrics().density;
		StringBuilder b = new StringBuilder();
		for (String nm : STRIP) {
			for (View v : all) {
				if (!v.isShown() || !v.isClickable() || !nm.contentEquals(String.valueOf(v.getContentDescription())) || (v.getHeight() > 60 * d)) continue;
				int[] at = new int[2];
				v.getLocationOnScreen(at);
				b.append(nm).append(' ').append(Math.round(at[0] / d)).append('-').append(Math.round(v.getWidth() / d)).append('-')
						.append(Math.round(v.getHeight() / d)).append("; ");
				break;
			}
		}
		return b.toString();
	}

	/** Kullanıcı isteği (26 Ara): görünümler birbirine uysun. Pano, Izgara ve Panel'de aynı şerit aynı yerde, sahne ve başlık var. */
	@Test
	public void gorunumlerUyumlu() {
		matchingLooks("800x384", ALL_LOOKS);
	}

	/** Aynısı kareye yakın araç ekranında. */
	@Test
	public void gorunumlerUyumluKare() {
		matchingLooks("640x480", me.aap.fermata.ui.view.YoldaGlass.CLASSIC, me.aap.fermata.ui.view.YoldaGlass.LIQUID);
	}

	private void matchingLooks(String size, String... looks) {
		List<String> fails = new ArrayList<>();
		String was = me.aap.fermata.ui.view.YoldaGlass.look(ctx());
		try {
			carSize(size);
			{
				String first = null;
				for (String look : looks) {
					me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), look);
					for (String view : new String[]{"pano", "grid", "dash"}) {
						setCarView(view);
						if (scenario != null) scenario.close();
						scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
						YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
						waitIdle(6000);
						String where = size + " " + look + " " + view;
						String bad = wrongSize(size);
						if (!bad.isEmpty()) fails.add(where + ": " + bad);
						shot("uyum_" + size + "_" + look + "_" + view);
						String s = onMain(a -> strip(a));
						if (s.split(";").length < 4) fails.add(where + " şerit eksik: " + s); // Kişiler, Müzik, TV (Favoriler v2-447'de kalktı)
						else if (first == null) first = s;
						else if (!first.equals(s)) fails.add(where + " şerit farklı: " + s + " / " + first);
						String cut = onMain(a -> cutTiles(tallest(a.getBody())));
						if (!cut.isEmpty()) fails.add(where + ": " + cut);
						boolean named = onMain(a -> {
							List<View> all = new ArrayList<>();
							collectAll(a.getBody(), all);
							for (View v : all) if ((v instanceof me.aap.fermata.ui.view.YoldaPulse u) && u.isShown() && (u.getHeight() >= 47) && (u.textForTest().length() > 3)) return true;
							return false;
						});
						if (!named) fails.add(where + ": başlıkta günün şeridi yok");
						if (!view.equals("pano") || !look.equals(looks[0])) continue;
						YoldaDeckFragment.songForTest = new String[]{"Never Gonna Give You Up", "Rick Astley"};
						android.os.SystemClock.sleep(4000);
						shot("uyum_" + size + "_" + look + "_pano_sarki");
						String half = onMain(a -> {
							TextView t = textOf(a.getActiveFragment().getView(), "Never Gonna Give You Up");
							if ((t == null) || (t.getLayout() == null)) return "şarkı adı yok";
							int n = t.getLayout().getLineCount();
							return ((t.getLayout().getLineEnd(n - 1) < t.length()) || (t.getLayout().getEllipsisCount(n - 1) > 0)) ? "uzun şarkı adı yarım" : "";
						});
						YoldaDeckFragment.songForTest = null;
						if (!half.isEmpty()) fails.add(where + ": " + half);
					}
				}
			}
		} finally {
			me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), was);
		}
		assertTrue("Uyum: " + fails, fails.isEmpty());
	}

	/** Bütün iç sayfalar Liquid'de (Klasik ve metal UiUx / Metal testlerinde): başlık solda ve üstte, aynı yükseklikte. */
	@Test
	public void icSayfalarLiquid() {
		innerPages(me.aap.fermata.ui.view.YoldaGlass.LIQUID);
	}

	/** Aynı sayfalar Mercekli'de (camın bükülmesi Android 13 ve üstünde). */
	@Test
	public void icSayfalarMercekli() {
		innerPages(me.aap.fermata.ui.view.YoldaGlass.LENS);
	}

	/** Kart sahneli iç sayfalar: namaz, haberler ve (sürüş puanı olan) yolculuk; görüntüler ic_sahne_*. */
	@Test
	public void icSayfaSahneleri() {
		android.content.SharedPreferences rp = ctx().getSharedPreferences(YoldaRadar.PREFS, Context.MODE_PRIVATE);
		String old = rp.getString("trips", null), was = me.aap.fermata.ui.view.YoldaGlass.look(ctx()), mode = InfoFragment.mode;
		android.content.SharedPreferences fx = ctx().getSharedPreferences("yolda_info", Context.MODE_PRIVATE);
		try {
			org.json.JSONArray j = new org.json.JSONArray();
			j.put(trip(System.currentTimeMillis() - 60_000L, 28_000, 91, 1, 0, 40_000));
			rp.edit().putString("trips", j.toString()).commit();
			carSize("800x384");
			setCarView("pano");
			for (String look : new String[]{me.aap.fermata.ui.view.YoldaGlass.CLASSIC, me.aap.fermata.ui.view.YoldaGlass.LIQUID, me.aap.fermata.ui.view.YoldaGlass.METAL}) {
				me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), look);
				if (scenario != null) scenario.close();
				scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
				waitIdle(6000);
				for (String p : new String[]{"prayer", "news", "trip"}) {
					onMain(a -> {
						a.showFragment(R.id.home_fragment);
						return null;
					});
					waitIdle(800);
					onMain(a -> {
						if (!p.equals("trip")) InfoFragment.mode = p.equals("prayer") ? InfoFragment.PRAYER : InfoFragment.NEWS;
						a.showFragment(p.equals("trip") ? R.id.yolda_trip_fragment : R.id.yolda_info_fragment);
						return null;
					});
					waitIdle(2500);
					shot("ic_sahne_" + look + "_" + p);
					String cut = onMain(a -> cutNumbers(a.getWindow().getDecorView()));
					assertEquals(look + " " + p + ": kesik saat ya da sayı", "", cut);
				}
				// altın alınamadı: sayfa bunu yazar (31 Ara'da başlık "Döviz ve altın", altın sessizce yoktu)
				fx.edit().putString("fx_tcmb", "<Tarih_Date><Currency CrossOrder=\"0\" Kod=\"USD\" CurrencyCode=\"USD\"><Unit>1</Unit><Isim>ABD DOLARI</Isim>"
						+ "<CurrencyName>US DOLLAR</CurrencyName><ForexBuying>51.61</ForexBuying><ForexSelling>51.70</ForexSelling></Currency></Tarih_Date>")
						.putBoolean("fx_tcmb_ok", true).remove("fx_gold").putLong("fx_at", System.currentTimeMillis()).commit();
				onMain(a -> {
					a.showFragment(R.id.home_fragment);
					return null;
				});
				waitIdle(800);
				onMain(a -> {
					InfoFragment.mode = InfoFragment.FX;
					a.showFragment(R.id.yolda_info_fragment);
					return null;
				});
				waitIdle(2500);
				shot("ic_sahne_" + look + "_altinsiz");
				assertTrue(look + ": altının alınamadığı yazmıyor", onMain(a -> hasText(a.getWindow().getDecorView(), "Altın fiyatları şu an alınamadı. Sağ üstteki düğmeyle yeniden dene.")));
			}
		} catch (Exception ex) {
			throw new AssertionError(ex);
		} finally {
			InfoFragment.mode = mode;
			fx.edit().remove("fx_tcmb").remove("fx_at").commit();
			me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), was);
			android.content.SharedPreferences.Editor e = rp.edit();
			if (old == null) e.remove("trips");
			else e.putString("trips", old);
			e.commit();
		}
	}

	/** Tek satırlık saat ve sayı yazılarından kutusuna sığmayanlar ("05:55" yerine "05:5" görünüyordu). */
	private static String cutNumbers(View root) {
		StringBuilder b = new StringBuilder();
		java.util.ArrayDeque<View> q = new java.util.ArrayDeque<>();
		q.add(root);
		while (!q.isEmpty()) {
			View v = q.poll();
			if (v.getVisibility() != View.VISIBLE) continue;
			if ((v instanceof android.widget.TextView tv) && (tv.getLayout() != null) && (tv.getLayout().getLineCount() > 0)
					&& tv.getText().toString().matches("[0-9:.,]{3,}( km)?")) {
				float room = tv.getWidth() - tv.getTotalPaddingLeft() - tv.getTotalPaddingRight();
				if ((tv.getLayout().getLineWidth(0) > room + 2) || (tv.getLayout().getEllipsisCount(0) > 0)
						|| (tv.getLayout().getLineEnd(0) < tv.getText().length())) b.append(tv.getText()).append(' ');
			}
			if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) q.add(g.getChildAt(i));
		}
		return b.toString();
	}

	private void innerPages(String look) {
		List<String> fails = new ArrayList<>();
		String was = me.aap.fermata.ui.view.YoldaGlass.look(ctx());
		try {
			carSize("800x384");
			me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), look);
			setCarView("pano");
			scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
			YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
			waitIdle(6000);
			int[] pages = java.util.Arrays.copyOf(CAR_PAGES, CAR_PAGES.length + 4);
			pages[CAR_PAGES.length] = R.id.favorites_fragment;
			pages[CAR_PAGES.length + 1] = R.id.folders_fragment;
			pages[CAR_PAGES.length + 2] = R.id.playlists_fragment;
			pages[CAR_PAGES.length + 3] = R.id.settings_fragment;
			List<YoldaCalls.Contact> kisi = new ArrayList<>();
			for (String n : new String[]{"Annem", "Ayşe Yılmazoğlu", "Mehmet", "Babam", "Servis"}) kisi.add(new YoldaCalls.Contact(n, "0555 000 00 0" + kisi.size(), null));
			YoldaCalls.setFavorites(ctx(), kisi);
			YoldaPharmacy.select(ctx(), new YoldaPharmacy.Place("ankara", "Ankara"), null); // il seçici değil, liste görünsün
			for (int id : pages) {
				String name = ctx().getResources().getResourceEntryName(id).replace("_fragment", "").replace("yolda_", "");
				onMain(a -> {
					a.showFragment(id);
					return null;
				});
				waitIdle(2500);
				shot("ic_" + look + "_" + name);
				String pane = onMain(a -> { // sayfanın arkasında tek ve kalıcı cam; içindeki yazılar "…" ile kesilmez
					View f = a.findViewById(R.id.frame_layout);
					if (id == R.id.yolda_nav_fragment) return f.getClipToOutline() ? "tam sayfa harita kesiliyor" : ""; // harita camın içinde değil
					if (!f.getClipToOutline() || (f.getBackground() == null)) return "ortak cam yok";
					List<View> all = new ArrayList<>();
					View page = a.getActiveFragment().getView();
					if (page != null) collectAll(page, all);
					android.graphics.Rect r = new android.graphics.Rect();
					for (View x : all) if ((x instanceof TextView t) && t.isShown() && (t.getLayout() != null) && t.getGlobalVisibleRect(r)) {
						int n = t.getLayout().getLineCount();
						if ((n > 0) && (t.getLayout().getEllipsisCount(n - 1) > 0)) android.util.Log.i("ICSAYFA", look + " " + name + " kesik: " + t.getText());
						if (t.isClickable() && (t.getHeight() < 44 * t.getResources().getDisplayMetrics().density))
							android.util.Log.i("ICSAYFA", look + " " + name + " alçak düğme: " + t.getText());
					}
					return "";
				});
				if (!pane.isEmpty()) fails.add(name + ": " + pane);
				boolean list = (id == R.id.favorites_fragment) || (id == R.id.folders_fragment) || (id == R.id.playlists_fragment);
				if (!list) continue;
				String out = onMain(a -> { // alttaki düğmeler ve ekleme düğmesi camın kenarını aşmaz
					android.graphics.Rect p = new android.graphics.Rect(), q = new android.graphics.Rect();
					if (!a.findViewById(R.id.frame_layout).getGlobalVisibleRect(p)) return "cam görünmüyor";
					View tb = a.findViewById(R.id.tool_bar), fab = a.findViewById(R.id.floating_button);
					me.aap.fermata.ui.view.MediaItemListView ml = ((MediaLibFragment) a.getActiveFragment()).list();
					if ((ml != null) && (ml.getAdapter().getItemCount() == 0) && tb.isShown()) return "boş listede alt düğmeler duruyor";
					if ((ml != null) && (ml.getAdapter().getItemCount() > 0) && !tb.isShown()) return "dolu listede alt düğmeler yok";
					if (tb.isShown() && tb.getGlobalVisibleRect(q)) {
						if (tb.getBackground() == null) return "alt düğmelerin camı yok";
						if (Math.abs(q.right - p.right) > 3) return "alt şerit camla hizasız: " + q + " / " + p;
						if (Math.abs(q.left - p.left) > 6) return "alt şerit solda hizasız: " + q + " / " + p;
						if (q.top < p.bottom) return "alt şerit camın üstünde: " + q + " / " + p;
					}
					if (fab.isShown() && fab.getGlobalVisibleRect(q) && ((q.right > p.right) || (q.bottom > p.bottom))) return "düğme camdan taşıyor: " + q + " / " + p;
					return "";
				});
				if (!out.isEmpty()) fails.add(name + ": " + out);
				String w = onMain(a -> {
					View v = a.getActiveFragment().getView();
					if (!(v instanceof ViewGroup g) || (g.getChildCount() < 2)) return "başlık yok";
					List<View> all = new ArrayList<>();
					collectAll(g.getChildAt(0), all);
					for (View x : all) if ((x instanceof TextView t) && t.isShown() && (t.length() > 0)) {
						int[] at = new int[2];
						t.getLocationOnScreen(at);
						View tt = a.getToolBar().findViewById(me.aap.utils.R.id.tool_bar_title);
						if ((tt != null) && (tt.getAlpha() > 0)) return "ad altta da yazıyor";
						me.aap.fermata.ui.view.MediaItemListView l = v.findViewById(R.id.media_items_list_view);
						if ((l != null) && (l.getAdapter() != null) && (l.getAdapter().getItemCount() == 0) && (l.getShownEmptyHint() == null))
							return "boş listede ipucu yok";
						return (at[1] < 80 * t.getResources().getDisplayMetrics().density) ? "" : ("başlık aşağıda " + at[1]);
					}
					return "başlık boş";
				});
				if (!w.isEmpty()) fails.add(name + ": " + w);
			}
		} finally {
			YoldaCalls.setFavorites(ctx(), new ArrayList<>());
			me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), was);
		}
		assertTrue("İç sayfalar: " + fails, fails.isEmpty());
	}

	/** Kutularda "…" ile yarım kalan yazılar (geniş kartın büyük adı sayılmaz: şarkı adı iki satırı aşabilir). */
	private static String cutTiles(@androidx.annotation.Nullable View grid) {
		if (grid == null) return "";
		List<View> all = new ArrayList<>();
		collectAll(grid, all);
		StringBuilder b = new StringBuilder();
		for (View v : all) {
			if (!(v instanceof me.aap.fermata.ui.view.YoldaFitText t) || !t.isShown() || (t.getLayout() == null) || (t.length() == 0) || (t.getMaxLines() > 1)) continue;
			if (t.getLayout().getEllipsisCount(0) > 0) b.append("yarım \"").append(t.getText()).append("\" ");
		}
		return b.toString().trim();
	}

	/** En çok kayan dikey alan (kart kutuları). */
	private static android.widget.ScrollView tallest(View root) {
		List<View> all = new ArrayList<>();
		collectAll(root, all);
		android.widget.ScrollView best = null;
		int most = 0;
		for (View v : all) {
			if (!(v instanceof android.widget.ScrollView s) || !s.isShown() || (s.getChildCount() == 0)) continue;
			int over = s.getChildAt(0).getHeight() - s.getHeight();
			if (over > most) {
				most = over;
				best = s;
			}
		}
		return best;
	}

	/** Canlı yol: Pano oynatıcısı ve Navigasyon kartı; gündüz, akşam, gece, dönüş, radar; Klasik ve metal. */
	@Test
	public void canliYol() throws Exception {
		List<String> fails = new ArrayList<>();
		String was = me.aap.fermata.ui.view.YoldaGlass.look(ctx());
		android.graphics.Bitmap bm = android.graphics.Bitmap.createBitmap(300, 300, android.graphics.Bitmap.Config.ARGB_8888);
		android.graphics.Canvas cv = new android.graphics.Canvas(bm);
		cv.drawColor(0xFFFF6A3D);
		android.graphics.Paint pt = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
		pt.setColor(0xFF5A1F8A);
		cv.drawCircle(200, 190, 120, pt);
		try {
			for (String look : new String[]{me.aap.fermata.ui.view.YoldaGlass.CLASSIC, me.aap.fermata.ui.view.YoldaGlass.LIQUID, me.aap.fermata.ui.view.YoldaGlass.METAL}) {
				carSize("800x384");
				me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), look);
				for (String view : new String[]{"pano", "deck"}) {
					YoldaMapsNav.reset();
					setCarView(view);
					if (scenario != null) scenario.close();
					scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
					YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
					waitIdle(8000);
					String size = wrongSize("800x384");
					if (!size.isEmpty()) fails.add(size);
					for (String hal : new String[]{"gece", "aksam", "donus", "yakin"}) {
						me.aap.fermata.ui.view.YoldaRoad.sunForTest = hal.equals("gece") ? -30 : hal.equals("aksam") ? 0 : hal.equals("donus") ? 35 : -12;
						onMain(a -> {
							me.aap.fermata.ui.view.YoldaArt.forTest(hal.equals("aksam") ? null : bm, !hal.equals("aksam"));
							YoldaDeckFragment.songForTest = hal.equals("aksam") ? null : new String[]{"Kaçın Kurası", "Sezen Aksu"};
							if (hal.equals("donus")) YoldaMapsNav.simulate("300 m", "Atatürk Caddesi'ne sağa dönün", "18 dk · 12 km · Varış 14:32");
							else if (hal.equals("yakin")) YoldaMapsNav.simulate("60 m", "İnönü Caddesi'ne sola dönün", "9 dk · 4 km · Varış 14:32");
							YoldaRadar.ahead = hal.equals("donus") ? new YoldaRadarCore.Ahead(new YoldaRadarCore.Cam(1, 41, 29, 50, 0, 'r'), 420) : null;
							if (a.getActiveFragment() instanceof YoldaDeckFragment d) {
								int i = d.getDeck().indexOf(YoldaDeck.NAV);
								if (view.equals("deck") && (i >= 0)) d.scrollToCard(i);
								d.radarChangedForTest();
							}
							return null;
						});
						waitIdle(2500);
						shot("yol_" + look + "_" + view + "_" + hal);
						if (view.equals("deck")) {
							String half = onMain(a -> (a.getActiveFragment() instanceof YoldaDeckFragment d) ? halfShown(d.cardView(d.getDeck().indexOf(YoldaDeck.NAV))) : "deste yok");
							if (!half.isEmpty()) fails.add(look + " " + hal + ": " + half);
						}
					}
				}
			}
		} finally {
			me.aap.fermata.ui.view.YoldaRoad.sunForTest = Float.NaN;
			YoldaDeckFragment.songForTest = null;
			YoldaRadar.ahead = null;
			onMain(a -> {
				me.aap.fermata.ui.view.YoldaArt.forTest(null, false);
				YoldaMapsNav.reset();
				return null;
			});
			me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), was);
		}
		assertTrue("Canlı yol: " + fails, fails.isEmpty());
	}

	/** Üst satırdaki günün şeridi: bilgiler sırayla gelir, yazılar kesilmez, dokununca sayfası açılır. */
	@Test
	public void gununSeridi() {
		List<String> fails = new ArrayList<>();
		String was = me.aap.fermata.ui.view.YoldaGlass.look(ctx());
		var facts = new ArrayList<me.aap.fermata.ui.view.YoldaPulse.Fact>();
		facts.add(new me.aap.fermata.ui.view.YoldaPulse.Fact("alert", me.aap.fermata.R.drawable.yi_rain, 0xFFFDBA74, "Kuvvetli yağış", "17:00'de · dikkatli sür", ""));
		facts.add(new me.aap.fermata.ui.view.YoldaPulse.Fact("news", me.aap.fermata.R.drawable.yi_news, 0xFFF9A8D4, "Kuzey Marmara Otoyolu'nda hafta sonu bakım çalışması yapılacak", "", ""));
		facts.add(new me.aap.fermata.ui.view.YoldaPulse.Fact("prayer", me.aap.fermata.R.drawable.yi_clock, 0xFF86EFAC, "İkindi 15:32", "1 sa 12 dk kaldı", ""));
		try {
			for (String look : ALL_LOOKS) for (int i = 0; i < facts.size(); i++) {
				if ((i > 0) && !look.equals(me.aap.fermata.ui.view.YoldaGlass.METAL)) break;
				var f = facts.get(i);
				me.aap.fermata.ui.view.YoldaPulse.forTest(List.of(f));
				carSize("800x384");
				me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), look);
				setCarView("pano");
				if (scenario != null) scenario.close();
				scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
				waitIdle(6000);
				shot("serit_" + look + "_" + f.type());
				String bad = onMain(a -> {
					List<View> all = new ArrayList<>();
					collectAll(a.getBody(), all);
					for (View v : all) if ((v instanceof me.aap.fermata.ui.view.YoldaPulse u) && u.isShown()) {
						if (!u.textForTest().startsWith(f.title())) return "yazı: " + u.textForTest();
						List<View> in = new ArrayList<>();
						collectAll(u, in);
						for (View w : in) if ((w instanceof TextView t) && t.isShown() && (t.getLayout() != null)
								&& (t.getLayout().getEllipsisCount(t.getLayout().getLineCount() - 1) > 0)) return "kesik: " + t.getText();
						u.performClick();
						return "";
					}
					return "şerit yok";
				});
				waitIdle(1500);
				if (!bad.isEmpty()) fails.add(look + " " + f.type() + " " + bad);
				else {
					int id = onMain(a -> a.getActiveFragmentId());
					int want = f.type().equals("alert") ? me.aap.fermata.R.id.yolda_weather_fragment : me.aap.fermata.R.id.yolda_info_fragment;
					if (id != want) fails.add(look + " " + f.type() + ": dokununca sayfa açılmadı");
				}
			}
		} finally {
			me.aap.fermata.ui.view.YoldaPulse.forTest(null);
			me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), was);
		}
		assertTrue("Günün şeridi: " + fails, fails.isEmpty());
	}

	/** Video ışıması: görüntünün kenar renkleri zemine yayılır, radar uyarısında söner, görüntü bitince kapanır. */
	@Test
	public void videoIsimasi() throws Exception {
		List<String> fails = new ArrayList<>();
		String was = me.aap.fermata.ui.view.YoldaGlass.look(ctx());
		android.graphics.Bitmap bm = android.graphics.Bitmap.createBitmap(320, 180, android.graphics.Bitmap.Config.ARGB_8888);
		android.graphics.Canvas cv = new android.graphics.Canvas(bm);
		android.graphics.Paint pt = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
		pt.setShader(new android.graphics.LinearGradient(0, 0, 320, 180, new int[]{0xFFFF7A1A, 0xFFE0245E, 0xFF1D9BF0}, null, android.graphics.Shader.TileMode.CLAMP));
		cv.drawRect(0, 0, 320, 180, pt);
		try {
			for (String look : new String[]{me.aap.fermata.ui.view.YoldaGlass.CLASSIC, me.aap.fermata.ui.view.YoldaGlass.LIQUID, me.aap.fermata.ui.view.YoldaGlass.METAL}) {
				carSize("800x384");
				me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), look);
				setCarView("pano");
				if (scenario != null) scenario.close();
				scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
				waitIdle(7000);
				boolean ok = onMain(a -> {
					android.widget.FrameLayout art = (a.getActiveFragment() instanceof YoldaDeckFragment d) ? d.artForTest() : null;
					if (art == null) return false;
					android.widget.ImageView iv = new android.widget.ImageView(art.getContext());
					iv.setScaleType(android.widget.ImageView.ScaleType.FIT_XY);
					iv.setImageBitmap(bm);
					art.addView(iv, new android.widget.FrameLayout.LayoutParams(-1, -1));
					me.aap.fermata.ui.view.YoldaAmbient.forTest(bm, art);
					me.aap.fermata.ui.view.YoldaAmbient.poke(a);
					return true;
				});
				if (!ok) {
					fails.add(look + ": oynatıcı alanı yok");
					continue;
				}
				waitIdle(4000);
				float on = onMain(me.aap.fermata.ui.view.YoldaAmbient::levelForTest);
				if (on < 0.9f) fails.add(look + ": ışık yanmadı " + on);
				shot("isima_" + look);
				if (!onMain(a -> (a.getActiveFragment() instanceof YoldaDeckFragment d) && d.videoClearForTest()))
					fails.add(look + ": video oynarken önünde zemin var");
				onMain(a -> {
					YoldaRadar.ahead = new YoldaRadarCore.Ahead(new YoldaRadarCore.Cam(1, 41, 29, 50, 0, 'r'), 420);
					if (a.getActiveFragment() instanceof YoldaDeckFragment d) d.radarChangedForTest();
					return null;
				});
				waitIdle(4000);
				float radar = onMain(me.aap.fermata.ui.view.YoldaAmbient::levelForTest);
				if (radar > 0.05f) fails.add(look + ": radar uyarısında ışık sönmedi " + radar);
				YoldaRadar.ahead = null;
				me.aap.fermata.ui.view.YoldaAmbient.forTest(null, null);
				waitIdle(3000);
				float off = onMain(me.aap.fermata.ui.view.YoldaAmbient::levelForTest);
				if (off > 0.05f) fails.add(look + ": görüntü bitince ışık sönmedi " + off);
			}
		} finally {
			YoldaRadar.ahead = null;
			me.aap.fermata.ui.view.YoldaAmbient.forTest(null, null);
			me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), was);
		}
		assertTrue("Video ışıması: " + fails, fails.isEmpty());
	}

	/** Kartta kutusuna sığmayan (altı kesik) yazılar ve karttan aşağı taşan düğmeler; kayan alanların içi sayılmaz. */
	private static String halfShown(@androidx.annotation.Nullable View card) {
		if (card == null) return "kart yok";
		List<View> all = new ArrayList<>();
		collectAll(card, all);
		StringBuilder b = new StringBuilder();
		Rect r = new Rect();
		for (View v : all) {
			if (!v.isShown() || (alpha(v) < 0.2f) || (v.getHeight() == 0) || inScroller(v, card)) continue;
			boolean text = (v instanceof TextView t) && (t.getLayout() != null) && (t.length() > 0);
			if (!text && !v.isClickable()) continue;
			String nm = text ? ((TextView) v).getText().toString() : String.valueOf(v.getContentDescription());
			if (text && (((TextView) v).getLayout().getHeight() + v.getPaddingTop() + v.getPaddingBottom() > v.getHeight() + 1))
				b.append("yarım \"").append(nm).append("\" ");
			else if ((v != card) && v.getGlobalVisibleRect(r) && (r.height() < v.getHeight() - 2)) b.append("altı kesik \"").append(nm).append("\" ");
		}
		return b.toString().trim();
	}

	private static boolean inScroller(View v, View stop) {
		for (android.view.ViewParent p = v.getParent(); (p instanceof View pv) && (pv != stop); p = pv.getParent())
			if ((pv instanceof android.widget.ScrollView) || (pv instanceof android.widget.HorizontalScrollView)
					|| (pv instanceof androidx.recyclerview.widget.RecyclerView)) return true;
		return false;
	}

	/** Ayarlardaki "Arabam" kapalı gelir; açılınca Sürüş, Yolculuklar ve Oyun kartlarında gri araba görünür. */
	@Test
	public void arabamAyari() throws Exception {
		assertFalse("Arabam kapalı gelmeli", me.aap.fermata.ui.view.YoldaCarArt.isOn(ctx()));
		String[] types = {YoldaDeck.RADAR, YoldaDeck.TRIPS, YoldaDeck.GAME, YoldaDeck.CARCARE, YoldaDeck.FUEL, YoldaDeck.NAV, YoldaDeck.TRAFFIC, YoldaDeck.PARK};
		List<String> fails = new ArrayList<>();
		android.content.SharedPreferences rp = ctx().getSharedPreferences(YoldaRadar.PREFS, Context.MODE_PRIVATE);
		String trips = rp.getString("trips", null), deck = prefs().getString(YoldaDeckFragment.PREF_DECK, null), order = prefs().getString("phone_order", null);
		long now = System.currentTimeMillis(), day = 86_400_000L;
		try {
			YoldaDeck d = new YoldaDeck();
			List<YoldaDeck.Card> l = new ArrayList<>();
			for (String t : types) l.add(YoldaDeck.builtIn(t));
			d.setOrder(l);
			onlyTheseCards();
			prefs().edit().putString(YoldaDeckFragment.PREF_DECK, d.encode()).putString("phone_order", new org.json.JSONArray(java.util.Arrays.asList(types)).toString()).commit();
			// ekran, görünüm, düzen, Arabam açık mı, kartlar dolu mu
			for (String[] k : new String[][]{{"800x384", "liquid", "deck", "kapali", "bos"}, {"800x384", "liquid", "deck", "acik", "bos"}, {"870x402", "liquid", "deck", "acik", "dolu"},
					{"640x480", "metal", "deck", "acik", "dolu"}, {"870x402", "metal", "pano", "acik", "dolu"}}) {
				String nm = "arabamkart_" + String.join("_", k);
				boolean full = k[4].equals("dolu");
				me.aap.fermata.ui.view.YoldaCarArt.set(ctx(), k[3].equals("acik"));
				int i = 0;
				for (String[] it : YoldaCarCare.ITEMS) YoldaCarCare.setDue(ctx(), it[0], full ? (now + (6 + 40L * i++) * day) : -1);
				org.json.JSONArray tr = new org.json.JSONArray();
				if (full) for (int q = 5; q >= 0; q--) tr.put(trip(now - q * day - 7_200_000L, 9_000 + 4_300 * q, 88, 1, 0, 0));
				rp.edit().putString("trips", tr.toString()).commit();
				carSize(k[0]);
				me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), k[1]);
				setCarView(k[2]);
				if (scenario != null) scenario.close();
				scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
				YoldaIdle.run(scenario, x -> x.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
				waitIdle(6000);
				if (k[2].equals("deck")) for (String t : types) {
					boolean ok = onMain(x -> {
						if (!(x.getActiveFragment() instanceof YoldaDeckFragment f)) return false;
						for (int n = 0; n < f.getDeck().size(); n++) {
							if (!t.equals(f.getDeck().get(n).type())) continue;
							f.scrollToCard(n);
							return true;
						}
						return false;
					});
					if (!ok) {
						fails.add(nm + ": destede " + t + " yok");
						continue;
					}
					waitIdle(1500);
					shot(nm + "_" + t);
					String cut = onMain(x -> cutText(x.getBody()));
					if (!cut.isEmpty()) fails.add(nm + " " + t + ": " + cut);
				}
				else shot(nm + "_ana");
				onMain(x -> {
					CardPageFragment.open(x, YoldaDeck.CARCARE);
					return null;
				});
				waitIdle(1800);
				shot(nm + "_sayfa");
				String cut = onMain(x -> cutText(x.getBody()));
				if (!cut.isEmpty()) fails.add(nm + " bakım sayfası: " + cut);
			}
			assertTrue(me.aap.fermata.ui.view.YoldaCarArt.isOn(ctx()));
		} finally {
			for (String[] it : YoldaCarCare.ITEMS) YoldaCarCare.setDue(ctx(), it[0], -1);
			rp.edit().putString("trips", trips).commit();
			prefs().edit().putString(YoldaDeckFragment.PREF_DECK, deck).putString("phone_order", order).commit();
			me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), me.aap.fermata.ui.view.YoldaGlass.CLASSIC);
			me.aap.fermata.ui.view.YoldaCarArt.resetForTest(ctx());
		}
		assertTrue(String.join("\n", fails), fails.isEmpty());
	}

	/** Kullanıcı (31 Ara): karşılama çıkmıyordu. Uygulama bellekteyken yeniden açılınca, uzun aradan dönünce ve ayar açılınca çıkmalı; dönmede ve kısa arada çıkmamalı. */
	@Test
	public void arabamKarsilama() throws Exception {
		List<String> fails = new ArrayList<>();
		try {
			shell("settings put global animator_duration_scale 1");
			me.aap.fermata.ui.view.YoldaCarArt.resetForTest(ctx());
			me.aap.fermata.ui.view.YoldaCarArt.set(ctx(), true);
			me.aap.fermata.ui.view.YoldaCarIntro.freezeForTest = 2350; // kalkmasın, bakabilelim
			setCarView("tek");
			setMirroring(0); // telefon
			for (int i = 0; i < 2; i++) { // ikincisinde uygulama bellekte
				if (scenario != null) scenario.close();
				scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
				if (!waitFor(15_000, () -> intro(false))) fails.add((i + 1) + ". açılışta karşılama yok");
				shot("arabam_karsilama_" + i);
			}
			onMain(a -> intro(a, true));
			scenario.recreate();
			android.os.SystemClock.sleep(4000);
			if (intro(false)) fails.add("ekran yeniden kurulunca karşılama çıktı");
			scenario.moveToState(androidx.lifecycle.Lifecycle.State.STARTED);
			scenario.moveToState(androidx.lifecycle.Lifecycle.State.RESUMED);
			android.os.SystemClock.sleep(1500);
			if (intro(false)) fails.add("kısa arada karşılama çıktı");
			scenario.moveToState(androidx.lifecycle.Lifecycle.State.STARTED);
			onMain(a -> {
				a.awayForTest(6 * 60_000L);
				return null;
			});
			scenario.moveToState(androidx.lifecycle.Lifecycle.State.RESUMED);
			if (!waitFor(5000, () -> intro(false))) fails.add("uzun aradan dönünce karşılama yok");
			onMain(a -> intro(a, true));
			// araç: aynı ekran yeniden kullanılır; her bağlantıda bir kez
			setMirroring(1);
			me.aap.fermata.ui.activity.MainActivityDelegate.carLeft();
			for (int i = 0; i < 2; i++) {
				scenario.moveToState(androidx.lifecycle.Lifecycle.State.STARTED);
				onMain(a -> {
					a.awayForTest(60_000);
					return null;
				});
				scenario.moveToState(androidx.lifecycle.Lifecycle.State.RESUMED);
				boolean seen = waitFor(5000, () -> intro(false));
				if (i == 0) shot("arabam_karsilama_arac");
				if (seen != (i == 0)) fails.add((i == 0) ? "araç yeniden bağlanınca karşılama yok" : "aynı bağlantıda haritadan dönünce karşılama çıktı");
				onMain(a -> intro(a, true));
			}
			me.aap.fermata.ui.view.YoldaCarArt.set(ctx(), me.aap.fermata.ui.view.YoldaCarArt.OPEN, false);
			onMain(a -> {
				a.playCarHello();
				return null;
			});
			if (intro(false)) fails.add("Açılışta kapalıyken karşılama çıktı");
			me.aap.fermata.ui.view.YoldaCarArt.set(ctx(), me.aap.fermata.ui.view.YoldaCarArt.OPEN, true);
			me.aap.fermata.ui.view.YoldaCarIntro.freezeForTest = -1;
			onMain(a -> {
				a.playCarHello();
				return null;
			});
			if (!intro(false)) fails.add("ayar açılınca örnek oynamadı");
			android.os.SystemClock.sleep(10_500);
			if (intro(false)) fails.add("karşılama kalkmadı");
		} finally {
			me.aap.fermata.ui.view.YoldaCarIntro.freezeForTest = -1;
			me.aap.fermata.ui.view.YoldaCarArt.resetForTest(ctx());
			shell("settings put global animator_duration_scale 0");
		}
		assertTrue(String.join("\n", fails), fails.isEmpty());
	}

	private String atolye() {
		return onMain(a -> {
			YoldaCarWorkshop w = YoldaCarWorkshop.find(a.getActiveFragment().getView());
			return (w == null) ? "yok" : w.stateForTest();
		});
	}

	private String arabaDugmesi(String text) {
		return onMain(a -> {
			View b = byLabel(a.getActiveFragment().getView(), text);
			if (b == null) return text + " yok";
			b.performClick();
			return "";
		});
	}

	/** Kendi arabanı ekle (kullanıcı onayı 31 Ara): dosya denetlenir, üç adımda hazırlanır, sonra her yerde ve oyunda o araba görünür. */
	@Test
	public void kendiArabam() throws Exception {
		List<String> fails = new ArrayList<>();
		boolean gps = YoldaRadar.ignoreGps;
		try {
			shell("settings put global animator_duration_scale 1");
			me.aap.fermata.ui.view.YoldaCarArt.resetForTest(ctx());
			YoldaRadar.ignoreGps = true;
			YoldaRadar.speed = 0;
			assertTrue("Bozuk dosya alınmamalı", String.valueOf(me.aap.fermata.ui.view.YoldaOwnCar.take(ctx(), new java.io.ByteArrayInputStream(new byte[400]))).contains("GLB"));
			assertFalse(me.aap.fermata.ui.view.YoldaOwnCar.has(ctx()));
			for (String[] k : new String[][]{{"360x740", "metal", "deck"}, {"640x360", "classic", "deck"}, {"870x402", "liquid", "tek"}}) {
				String nm = "kendi_" + k[0];
				boolean land = !k[0].startsWith("360"), last = k[0].startsWith("870");
				try (java.io.InputStream in = InstrumentationRegistry.getInstrumentation().getContext().getAssets().open("araba_test.glb")) {
					assertEquals("Sağlam model alınmalı", "null", String.valueOf(me.aap.fermata.ui.view.YoldaOwnCar.take(ctx(), in)));
				}
				carSize(k[0]);
				me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), k[1]);
				setCarView(k[2]);
				if (scenario != null) scenario.close();
				scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(land ? ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE : ActivityInfo.SCREEN_ORIENTATION_PORTRAIT));
				waitIdle(5000);
				onMain(a -> {
					YoldaMenuFragment.open(a, YoldaMenuFragment.MYCAR);
					return null;
				});
				waitIdle(1500);
				shot(nm + "_0sayfa");
				String why = onMain(YoldaCarSimTest::faults);
				if (!why.isEmpty()) fails.add(nm + " sayfa: " + why);
				if (!onMain(a -> byLabel(a.getActiveFragment().getView(), "Kendi arabanı ekle") != null)) fails.add(nm + ": ekleme kutusu yok");
				onMain(a -> {
					YoldaMenuFragment.openWorkshop(a, false);
					return null;
				});
				if (!waitFor(90_000, () -> atolye().startsWith("hazır"))) {
					fails.add(nm + ": model açılmadı: " + atolye());
					shot(nm + "_acilmadi");
					continue;
				}
				if (!atolye().startsWith("hazır 1 2/2")) fails.add(nm + ": ışıklar kendiliğinden bulunmadı: " + atolye());
				String[] step = {"Devam", "Devam", "Hazırla"};
				for (int i = 0; i < 3; i++) {
					android.os.SystemClock.sleep(3500);
					shot(nm + "_" + (i + 1) + "adim");
					why = onMain(YoldaCarSimTest::faults);
					if (!why.isEmpty()) fails.add(nm + " adım " + (i + 1) + ": " + why);
					if (i == 1) { // ekran yeniden kurulunca aynı adımdan sürer
						onMain(a -> {
							((YoldaMenuFragment) a.getActiveFragment()).onConfigurationChanged(a.getContext().getResources().getConfiguration());
							return null;
						});
						android.os.SystemClock.sleep(1500);
						if (!waitFor(90_000, () -> atolye().startsWith("hazır 2 2/2"))) fails.add(nm + ": dönünce adım kayboldu: " + atolye());
					}
					if ((i == 2) && !last) break; // çekim bir kez denenir
					why = arabaDugmesi(step[i]);
					if (!why.isEmpty()) fails.add(nm + ": " + why);
				}
				if (!last) {
					onMain(a -> {
						a.yoldaBack(); // stoplardan farlara
						return null;
					});
					if (!atolye().startsWith("hazır 2")) fails.add(nm + ": Geri önceki adıma dönmedi: " + atolye());
					continue;
				}
				android.os.SystemClock.sleep(1500);
				shot(nm + "_4cekim");
				if (!waitFor(240_000, () -> me.aap.fermata.ui.view.YoldaOwnCar.has(ctx()))) {
					fails.add(nm + ": hazırlanamadı: " + atolye());
					shot(nm + "_olmadi");
					break;
				}
				waitIdle(1500);
				if (!me.aap.fermata.ui.view.YoldaOwnCar.active(ctx()) || !me.aap.fermata.ui.view.YoldaCarArt.isOn(ctx())) fails.add("Eklenen araba seçili değil");
				if (!YoldaMenuFragment.MYCAR.equals(onMain(a -> ((YoldaMenuFragment) a.getActiveFragment()).page()))) fails.add("Bitince Arabam sayfasına dönmedi");
				shot(nm + "_5sayfa");
				why = onMain(YoldaCarSimTest::faults);
				if (!why.isEmpty()) fails.add(nm + " eklenmiş sayfa: " + why);
				if (!me.aap.fermata.ui.view.YoldaOwnCar.paintable(ctx())) fails.add("Boya bulunmadı");
				for (int c : new int[]{4, -1}) {
					me.aap.fermata.ui.view.YoldaOwnCar.setColor(ctx(), c);
					onMain(a -> {
						YoldaMenuFragment.open(a, YoldaMenuFragment.CARLOOK);
						return null;
					});
					waitIdle(1500);
					shot(nm + "_6renk" + c);
					why = onMain(YoldaCarSimTest::faults);
					if (!why.isEmpty()) fails.add(nm + " renk sayfası: " + why);
				}
				for (int ms : new int[]{500, 1035, 2300}) {
					me.aap.fermata.ui.view.YoldaCarIntro.freezeForTest = ms;
					onMain(a -> {
						a.watchCarHello();
						return null;
					});
					android.os.SystemClock.sleep(2500);
					shot(nm + "_7film" + ms);
					onMain(a -> intro(a, true));
				}
				me.aap.fermata.ui.view.YoldaCarIntro.freezeForTest = -1;
				onMain(a -> a.showFragment(R.id.home_fragment));
				android.os.SystemClock.sleep(3500);
				shot(nm + "_8ev");
				if (onMain(a -> stage(a.getActiveFragment().getView())) == null) fails.add("Ana ekranda kendi arabası yok");
				YoldaRadar.speed = 48;
				android.os.SystemClock.sleep(2500);
				shot(nm + "_8yolda");
				YoldaRadar.speed = 0;
				onMain(a -> a.showFragment(R.id.yolda_nav_fragment));
				android.os.SystemClock.sleep(5000);
				shot(nm + "_9harita");
				for (String t : new String[]{YoldaDeck.CARCARE}) { // ötekilerin kendi sayfası var
					onMain(a -> {
						CardPageFragment.open(a, t);
						return null;
					});
					android.os.SystemClock.sleep(1800);
					shot(nm + "_kart_" + t);
				}
				onMain(a -> {
					YoldaGame.open(a);
					return null;
				});
				if (!waitFor(60_000, () -> "hazır".equals(YoldaGame.stateForTest())) || !oyunBekle("garaj", 120_000)) fails.add("Oyun açılmadı");
				android.os.SystemClock.sleep(5000);
				shot(nm + "_oyun");
				String txt = oyunJs("document.body.innerText");
				if (!txt.contains("Kendi araban")) fails.add("Oyunda kendi arabası yok: " + txt);
				onMain(a -> {
					YoldaGame.find(a).close();
					return null;
				});
				me.aap.fermata.ui.view.YoldaOwnCar.use(ctx(), false);
				if (me.aap.fermata.ui.view.YoldaCarArt.own(ctx()) || !me.aap.fermata.ui.view.YoldaOwnCar.has(ctx())) fails.add("Corolla'ya dönünce model durmalı, seçim kalkmalı");
				me.aap.fermata.ui.view.YoldaOwnCar.use(ctx(), true);
				me.aap.fermata.ui.view.YoldaOwnCar.remove(ctx());
				if (me.aap.fermata.ui.view.YoldaOwnCar.has(ctx()) || me.aap.fermata.ui.view.YoldaCarArt.own(ctx())) fails.add("Silinen model duruyor");
			}
		} finally {
			me.aap.fermata.ui.view.YoldaCarIntro.freezeForTest = -1;
			YoldaRadar.ignoreGps = gps;
			YoldaRadar.speed = -1;
			me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), me.aap.fermata.ui.view.YoldaGlass.CLASSIC);
			me.aap.fermata.ui.view.YoldaCarArt.resetForTest(ctx());
			shell("settings put global animator_duration_scale 0");
		}
		assertTrue(String.join("\n", fails), fails.isEmpty());
	}

	private boolean intro(boolean remove) {
		return onMain(a -> intro(a, remove));
	}

	private static boolean intro(me.aap.fermata.ui.activity.MainActivityDelegate a, boolean remove) {
		ViewGroup h = a.findViewById(R.id.main_activity);
		if (h == null) return false;
		for (int i = h.getChildCount() - 1; i >= 0; i--) if (h.getChildAt(i) instanceof me.aap.fermata.ui.view.YoldaCarIntro c) {
			if (remove) h.removeView(c);
			return true;
		}
		return false;
	}

	/** "Arabam" açıkken her yer: açılış, ana ekran (dururken, yolda, frende, çalarken), harita, varış, park, bekleme saati, ayarlar. */
	@Test
	public void arabamHerYerde() throws Exception {
		List<String> fails = new ArrayList<>();
		boolean gps = YoldaRadar.ignoreGps;
		android.content.SharedPreferences rp = ctx().getSharedPreferences(YoldaRadar.PREFS, Context.MODE_PRIVATE);
		android.content.SharedPreferences ip = ctx().getSharedPreferences(me.aap.fermata.ui.view.YoldaStyle.PREFS, Context.MODE_PRIVATE);
		String trips = rp.getString("trips", null);
		String js;
		try (java.io.InputStream in = InstrumentationRegistry.getInstrumentation().getContext().getAssets().open("rota_test.json")) {
			js = new java.util.Scanner(in, "UTF-8").useDelimiter("\\A").next();
		}
		YoldaRoute.Plan r = YoldaRoute.parseOsrm(js, "Ev").get(0);
		YoldaRoute.Plan p = new YoldaRoute.Plan("Ev", r.pts(), r.cum(), r.meters(), 1440, 0, true, r.steps(), List.of(), List.of());
		try {
			shell("settings put global animator_duration_scale 1");
			me.aap.fermata.ui.view.YoldaCarArt.resetForTest(ctx());
			assertFalse(me.aap.fermata.ui.view.YoldaCarArt.isOn(ctx(), me.aap.fermata.ui.view.YoldaCarArt.HOME));
			me.aap.fermata.ui.view.YoldaCarArt.set(ctx(), true);
			YoldaRadar.ignoreGps = true;
			rp.edit().putString("trips", new org.json.JSONArray().put(trip(System.currentTimeMillis() - 7_200_000L, 14_200, 91, 0, 0, 0)).toString()).commit();
			YoldaPlayHistory.add(ctx(), "yolda:test:radyo", "Kral Pop", "Radyo", "https://yolda.invalid/radyo1", 0, 0);
			int paint = 0;
			for (String[] k : new String[][]{{"870x402", "liquid"}, {"800x384", "metal"}, {"1280x720", "lens"}, {"640x480", "classic"}, {"1024x600", "liquid"}}) {
				String nm = "arabam_" + k[0] + "_" + k[1];
				me.aap.fermata.ui.view.YoldaCarArt.setColor(ctx(), paint++ % me.aap.fermata.ui.view.YoldaCarArt.COLORS.length); // her ekranda başka boya
				YoldaCarCare.setDue(ctx(), "muayene", System.currentTimeMillis() + 7 * 86_400_000L);
				carSize(k[0]);
				me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), k[1]);
				setCarView("tek");
				YoldaRadar.speed = 0;
				if (scenario != null) scenario.close();
				scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
				waitIdle(6000);
				String size = wrongSize(k[0]);
				if (!size.isEmpty()) fails.add(nm + ": " + size);
				if (k[1].equals("liquid") || k[1].equals("classic")) {
					for (int ms : new int[]{400, 880, 1250, 2350, 3020}) {
						me.aap.fermata.ui.view.YoldaCarIntro.freezeForTest = ms;
						onMain(a -> {
							a.splashForTest();
							return null;
						});
						android.os.SystemClock.sleep(2600);
						shot(nm + "_0acilis" + ms);
						onMain(a -> {
							ViewGroup h = a.findViewById(R.id.main_activity);
							for (int i = h.getChildCount() - 1; i >= 0; i--) if (h.getChildAt(i) instanceof me.aap.fermata.ui.view.YoldaCarIntro c) h.removeView(c);
							return null;
						});
					}
					me.aap.fermata.ui.view.YoldaCarIntro.freezeForTest = -1;
					onMain(a -> {
						a.splashForTest();
						return null;
					});
					android.os.SystemClock.sleep(10_500);
					if (onMain(a -> {
						ViewGroup h = a.findViewById(R.id.main_activity);
						for (int i = 0; i < h.getChildCount(); i++) if (h.getChildAt(i) instanceof me.aap.fermata.ui.view.YoldaCarIntro) return true;
						return false;
					})) fails.add(nm + ": açılış kalkmadı");
				}
				android.os.SystemClock.sleep(1500);
				shot(nm + "_1hazir");
				me.aap.fermata.ui.view.YoldaCarStage s = onMain(a -> stage(a.getActiveFragment().getView()));
				if (s == null) {
					fails.add(nm + ": ana ekranda araba yok");
					continue;
				}
				String say = onMain(a -> s.textForTest());
				if (!say.startsWith("Yola hazır | Son yolculuk 14,2 km · 30 dk | Kral Pop") || (!nm.contains("640x") && (!say.contains("muayene") || !say.contains("bu hafta")))) fails.add(nm + ": yazı " + say);
				String cut = onMain(a -> cutText(s) + small(s));
				if (!cut.isEmpty()) fails.add(nm + " dururken: " + cut);
				YoldaRadar.speed = 48;
				onMain(a -> {
					YoldaGuide.start(a.getContext(), p, "Ev");
					YoldaGuide.feed(a.getContext(), YoldaRoute.at(p, 890)[0], YoldaRoute.at(p, 890)[1], 13, -1);
					YoldaRadar.speed = 48;
					return null;
				});
				android.os.SystemClock.sleep(3200);
				YoldaRadar.speed = 92;
				android.os.SystemClock.sleep(3200);
				shot(nm + "_2yolda");
				float go = onMain(a -> s.flowForTest());
				if (go < .7f) fails.add(nm + ": giderken hareket izi yok (" + go + ")");
				int f0 = onMain(a -> s.framesForTest());
				android.os.SystemClock.sleep(3000);
				float fps = (onMain(a -> s.framesForTest()) - f0) / 3f;
				if ((fps < 4) || (fps > 45)) fails.add(nm + ": hareket saniyede " + fps + " kare");
				if (!onMain(a -> s.isRear())) fails.add(nm + ": yolda araba arkasını dönmedi");
				say = onMain(a -> s.textForTest());
				if (!say.startsWith("Eve ")) fails.add(nm + ": yoldaki yazı " + say);
				cut = onMain(a -> cutText(s) + small(s));
				if (!cut.isEmpty()) fails.add(nm + " yolda: " + cut);
				YoldaRadar.speed = 0;
				android.os.SystemClock.sleep(7000);
				shot(nm + "_3fren");
				int f1 = onMain(a -> s.framesForTest());
				android.os.SystemClock.sleep(2000);
				int idle = onMain(a -> s.framesForTest()) - f1;
				if ((onMain(a -> s.flowForTest()) != 0) || (idle > 4)) fails.add(nm + ": dururken hareket kapanmadı, " + idle + " kare");
				if (!onMain(a -> s.isRear())) fails.add(nm + ": kırmızı ışıkta araba önünü döndü");
				onMain(a -> a.showFragment(R.id.yolda_nav_fragment));
				android.os.SystemClock.sleep(6000);
				shot(nm + "_4harita");
				double[] e = YoldaRoute.at(p, p.meters());
				onMain(a -> {
					YoldaGuide.feed(a.getContext(), e[0], e[1], 1, 0);
					return null;
				});
				android.os.SystemClock.sleep(1800);
				shot(nm + "_5vardin");
				String there = onMain(a -> {
					View v = findPrefix(nav(a).overForTest(), "Vardın: ");
					return (v == null) ? "varış özeti yok" : cutText(v);
				});
				if (!there.isEmpty()) fails.add(nm + ": " + there);
				onMain(a -> {
					YoldaGuide.forget();
					YoldaMapsNav.reset();
					YoldaRadar.savePark(a.getContext());
					a.showFragment(R.id.yolda_park_fragment);
					return null;
				});
				android.os.SystemClock.sleep(1800);
				shot(nm + "_6park");
				onMain(a -> a.showFragment(R.id.home_fragment));
				android.os.SystemClock.sleep(1200);
				for (String night : new String[]{"on", "off"}) {
					me.aap.fermata.ui.view.YoldaIdleClock.setNightMode(ctx(), night);
					ip.edit().putInt("idle_clock_min", 1).commit();
					me.aap.fermata.ui.view.YoldaIdleClock.expireForTest();
					if (!waitFor(9000, this::clockShown)) fails.add(nm + ": saat gelmedi");
					android.os.SystemClock.sleep(1800);
					shot(nm + "_7saat_" + night);
				}
				ip.edit().remove("idle_clock_min").commit();
				android.os.SystemClock.sleep(2500);
				onMain(a -> {
					YoldaDeckFragment.songForTest = new String[]{"Gesi Bağları", "Barış Manço"};
					return null;
				});
				android.os.SystemClock.sleep(2500);
				shot(nm + "_8calarken");
				if (onMain(a -> stage(a.getActiveFragment().getView())) != null) fails.add(nm + ": şarkı çalarken araba duruyor");
				YoldaDeckFragment.songForTest = null;
				// alt anahtar kapanınca araba o yerden kalkar
				me.aap.fermata.ui.view.YoldaCarArt.set(ctx(), me.aap.fermata.ui.view.YoldaCarArt.HOME, false);
				onMain(a -> a.showFragment(R.id.yolda_park_fragment));
				android.os.SystemClock.sleep(900);
				onMain(a -> a.showFragment(R.id.home_fragment));
				android.os.SystemClock.sleep(2500);
				if (onMain(a -> stage(a.getActiveFragment().getView())) != null) fails.add(nm + ": Ana ekranda kapatıldı, araba duruyor");
				me.aap.fermata.ui.view.YoldaCarArt.set(ctx(), me.aap.fermata.ui.view.YoldaCarArt.HOME, true);
			}
		} finally {
			me.aap.fermata.ui.view.YoldaCarIntro.freezeForTest = -1;
			YoldaDeckFragment.songForTest = null;
			ip.edit().remove("idle_clock_min").commit();
			me.aap.fermata.ui.view.YoldaIdleClock.setNightMode(ctx(), "auto");
			me.aap.fermata.ui.view.YoldaCarArt.resetForTest(ctx());
			YoldaCarCare.setDue(ctx(), "muayene", -1);
			rp.edit().putString("trips", trips).commit();
			YoldaRadar.ignoreGps = gps;
			YoldaRadar.speed = -1;
			YoldaPlayHistory.clear(ctx());
			onMain(a -> {
				YoldaGuide.forget();
				YoldaMapsNav.reset();
				return null;
			});
		}
		assertTrue(String.join("\n", fails), fails.isEmpty());
	}

	@androidx.annotation.Nullable
	private static me.aap.fermata.ui.view.YoldaCarStage stage(View v) {
		if (v instanceof me.aap.fermata.ui.view.YoldaCarStage s) return s.isShown() ? s : null;
		if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) {
			me.aap.fermata.ui.view.YoldaCarStage s = stage(g.getChildAt(i));
			if (s != null) return s;
		}
		return null;
	}

	@androidx.annotation.Nullable
	private static View findPrefix(View v, String prefix) {
		if (!v.isShown()) return null;
		if (String.valueOf(v.getContentDescription()).startsWith(prefix)) return v;
		if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) {
			View f = findPrefix(g.getChildAt(i), prefix);
			if (f != null) return f;
		}
		return null;
	}

	/** Yolculuklar kartı sürüş puanıyla: bu haftanın puanlı yolculukları varken halka ve olay hapları görünür. */
	@Test
	public void yolculukKartiPuan() throws Exception {
		android.content.SharedPreferences rp = ctx().getSharedPreferences(YoldaRadar.PREFS, Context.MODE_PRIVATE);
		String old = rp.getString("trips", null);
		long now = System.currentTimeMillis();
		org.json.JSONArray a = new org.json.JSONArray();
		a.put(trip(now - 60_000L, 28_000, 91, 1, 0, 40_000));
		a.put(trip(now - 120_000L, 14_000, 78, 1, 1, 120_000));
		a.put(trip(now - 7L * 24 * 3_600_000L, 30_000, 80, 2, 0, 0)); // geçen hafta
		rp.edit().putString("trips", a.toString()).commit();
		try {
			setCarView("deck");
			scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
			YoldaIdle.run(scenario, x -> x.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
			waitIdle(8000);
			int pos = onMain(x -> {
				if (!(x.getActiveFragment() instanceof YoldaDeckFragment d)) return -1;
				for (int i = 0; i < d.getDeck().size(); i++) if (YoldaDeck.TRIPS.equals(d.getDeck().get(i).type())) return i;
				return -1;
			});
			assertTrue("destede Yolculuklar kartı yok", pos >= 0);
			onMain(x -> {
				if (x.getActiveFragment() instanceof YoldaDeckFragment d) d.scrollToCard(pos);
				return null;
			});
			waitIdle(1500);
			shot("arac_kart_yolculuk_puan");
			// yalnız ortadaki kart görünür (tazelenince komşu kart arkada ince şerit olarak kalıyordu)
			String side = onMain(x -> {
				View k = ((YoldaDeckFragment) x.getActiveFragment()).cardView(pos);
				View item = k;
				while ((item != null) && !(item.getParent() instanceof androidx.recyclerview.widget.RecyclerView))
					item = (item.getParent() instanceof View p) ? p : null;
				if (item == null) return "kart yok";
				android.view.ViewGroup rv = (android.view.ViewGroup) item.getParent();
				StringBuilder b = new StringBuilder();
				for (int i = 0; i < rv.getChildCount(); i++) {
					View c = rv.getChildAt(i);
					if ((c != item) && (c.getAlpha() > 0.05f)) b.append(i).append(": ").append(c.getAlpha()).append("; ");
				}
				return b.toString();
			});
			assertEquals("Komşu kart görünmemeli", "", side);
			// sütun kendi kendine kaymaz: saatin kutusu yazısı kadar olmalı
			String rail = onMain(x -> {
				View r = x.getYoldaRail();
				if ((r == null) || !r.isShown()) return "";
				View box = findView(r, "Hız sınırı ve radar");
				int before = box.getTop();
				forceAll(r);
				r.measure(View.MeasureSpec.makeMeasureSpec(r.getWidth(), View.MeasureSpec.EXACTLY),
						View.MeasureSpec.makeMeasureSpec(r.getHeight(), View.MeasureSpec.EXACTLY));
				r.layout(r.getLeft(), r.getTop(), r.getRight(), r.getBottom());
				return (Math.abs(box.getTop() - before) <= 1) ? "" : ("hız kutusu " + before + " → " + box.getTop());
			});
			assertEquals("Sütun yeniden yerleşince kaymamalı", "", rail);
			String found = onMain(x -> findDesc(x.findViewById(R.id.main_activity), "Sürüş puanı"));
			Log.i(TAG, "Yolculuk kartı puan: " + found);
			assertTrue("Yolculuklar kartında sürüş puanı görünmeli", found != null);
			assertTrue("Haftalık puan mesafe ağırlıklı olmalı (87): " + found, found.startsWith("Sürüş puanı 87 / 100"));
		} finally {
			if (old == null) rp.edit().remove("trips").commit();
			else rp.edit().putString("trips", old).commit();
		}
	}

	/**
	 * Araç performans ölçümü (düzeltmeleri ölçerek yapmak için): her görünümde boşta 15 sn ana iş parçacığının
	 * meşgul süresi ve en çok zaman alan iletiler, süreç CPU'su (sesli uyanma kapalı / açık) ve deste kaydırılırken
	 * takılan kareler. Sonuçlar "PERF" satırlarıyla günlüğe yazılır; boşta ana iş parçacığı %25'ten çok meşgulse düşer.
	 */
	@Test
	public void aracPerformans() throws Exception {
		List<String> fails = new ArrayList<>();
		String pkg = ctx().getPackageName();
		for (String view : CAR_VIEWS) {
			setCarView(view);
			scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
			YoldaIdle.run(scenario, x -> x.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
			waitIdle(10_000); // açılış, ağ, ilk çizimler otursun
			java.util.Map<String, long[]> by = new java.util.HashMap<>();
			long[] tot = new long[2];
			long[] st = new long[1];
			String[] cur = new String[1];
			android.util.Printer pr = s -> {
				if (s.startsWith(">>>>> Dispatching")) {
					st[0] = android.os.SystemClock.uptimeMillis();
					cur[0] = s.replaceAll("@[0-9a-f]+", "").replaceAll("\\{[0-9a-f]+\\}", "").replaceFirst(">>>>> Dispatching to ", "");
				} else if (s.startsWith("<<<<< Finished") && (cur[0] != null)) {
					long d = android.os.SystemClock.uptimeMillis() - st[0];
					tot[0] += d;
					tot[1]++;
					long[] e = by.computeIfAbsent(cur[0], k -> new long[2]);
					e[0] += d;
					e[1]++;
					cur[0] = null;
				}
			};
			long cpu0 = procCpuMs();
			long t0 = android.os.SystemClock.uptimeMillis();
			onMain(x -> {
				android.os.Looper.getMainLooper().setMessageLogging(pr);
				return null;
			});
			Thread.sleep(15_000);
			onMain(x -> {
				android.os.Looper.getMainLooper().setMessageLogging(null);
				return null;
			});
			long wall = android.os.SystemClock.uptimeMillis() - t0;
			long cpu = procCpuMs() - cpu0;
			List<java.util.Map.Entry<String, long[]>> top = new ArrayList<>(by.entrySet());
			top.sort((a, b) -> Long.compare(b.getValue()[0], a.getValue()[0]));
			int busy = (int) (tot[0] * 100 / Math.max(1, wall));
			Log.i(TAG, "PERF " + view + " boşta: ana iş parçacığı %" + busy + " (" + tot[0] + " ms / " + tot[1] + " ileti), süreç CPU %" + (cpu * 100 / Math.max(1, wall)));
			for (int i = 0; i < Math.min(8, top.size()); i++)
				Log.i(TAG, "PERF " + view + "   " + top.get(i).getValue()[0] + " ms · " + top.get(i).getValue()[1] + "× · " + top.get(i).getKey());
			android.os.Debug.MemoryInfo mi = new android.os.Debug.MemoryInfo();
			android.os.Debug.getMemoryInfo(mi);
			Log.i(TAG, "PERF " + shotPrefix + view + " bellek: toplam " + (mi.getTotalPss() / 1024) + " MB, grafik "
					+ mi.getMemoryStat("summary.graphics") + " KB, yerel " + mi.getMemoryStat("summary.native-heap") + " KB, java "
					+ mi.getMemoryStat("summary.java-heap") + " KB");
			if (busy > 25) fails.add(view + " boşta ana iş parçacığı %" + busy);

			// kaydırma: takılan kareler
			shell("dumpsys gfxinfo " + pkg + " reset");
			int n = onMain(x -> (x.getActiveFragment() instanceof YoldaDeckFragment d) ? d.getDeck().size() : 0);
			for (int i = 0; i < Math.min(n, 12); i++) {
				int k = i;
				onMain(x -> {
					if (x.getActiveFragment() instanceof YoldaDeckFragment d) d.scrollToCard(k);
					return null;
				});
				Thread.sleep(450);
			}
			String gfx = shellOut("dumpsys gfxinfo " + pkg);
			StringBuilder g = new StringBuilder();
			for (String l : gfx.split("\n")) {
				String s = l.trim();
				if (s.startsWith("Total frames rendered") || s.startsWith("Janky frames") || s.startsWith("50th percentile")
						|| s.startsWith("90th percentile") || s.startsWith("99th percentile") || s.startsWith("Number Slow UI thread")
						|| s.startsWith("Number Slow bitmap uploads") || s.startsWith("Number Slow issue draw commands"))
					if (g.indexOf(s) < 0) g.append(s).append(" | ");
			}
			Log.i(TAG, "PERF " + view + " kaydırma (" + Math.min(n, 12) + " kart): " + g);

			// sayfa ↔ ana ekran geçişleri: her geçişin ilk kareye dek süresi ve en çok zaman alan iletiler
			by.clear();
			onMain(x -> {
				android.os.Looper.getMainLooper().setMessageLogging(pr);
				return null;
			});
			int[] pages = {R.id.yolda_weather_fragment, R.id.yolda_radar_fragment, R.id.yolda_channels_fragment};
			StringBuilder tr = new StringBuilder();
			for (int pg : pages) {
				for (int target : new int[]{pg, R.id.home_fragment}) {
					long[] done = new long[1];
					long s0 = android.os.SystemClock.uptimeMillis();
					onMain(x -> {
						x.showFragment(target);
						android.view.Choreographer.getInstance().postFrameCallback(ft -> done[0] = android.os.SystemClock.uptimeMillis());
						return null;
					});
					long until = s0 + 5000;
					while ((done[0] == 0) && (android.os.SystemClock.uptimeMillis() < until)) Thread.sleep(10);
					tr.append(ctx().getResources().getResourceEntryName(target).replace("_fragment", "").replace("yolda_", ""))
							.append(' ').append((done[0] > 0) ? (done[0] - s0) : -1).append(" ms · ");
					Thread.sleep(1500);
				}
			}
			onMain(x -> {
				android.os.Looper.getMainLooper().setMessageLogging(null);
				return null;
			});
			Log.i(TAG, "PERF " + view + " geçişler: " + tr);
			List<java.util.Map.Entry<String, long[]>> tt = new ArrayList<>(by.entrySet());
			tt.sort((a, b) -> Long.compare(b.getValue()[0], a.getValue()[0]));
			for (int i = 0; i < Math.min(10, tt.size()); i++)
				Log.i(TAG, "PERF " + view + " geçiş   " + tt.get(i).getValue()[0] + " ms · " + tt.get(i).getValue()[1] + "× · " + tt.get(i).getKey());
			for (String l : YoldaLog.read(ctx()).split("\n"))
				if (l.contains("Kurulum ·")) Log.i(TAG, "PERF " + view + " " + l);
			YoldaLog.clear(ctx());
			scenario.close();
			scenario = null;
		}
		// sesli uyanma açıkken süreç CPU'su (araçta hep açık)
		prefs().edit().putBoolean("wake_enabled", true).commit();
		setCarView("deck");
		try {
			scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
			waitIdle(12_000);
			long c0 = procCpuMs();
			long w0 = android.os.SystemClock.uptimeMillis();
			Thread.sleep(15_000);
			long c = procCpuMs() - c0;
			long w = android.os.SystemClock.uptimeMillis() - w0;
			Log.i(TAG, "PERF sesli uyanma açık, boşta süreç CPU %" + (c * 100 / Math.max(1, w)));
		} finally {
			prefs().edit().putBoolean("wake_enabled", false).commit();
		}
		assertTrue("Araçta boşta ana iş parçacığı fazla meşgul: " + fails, fails.isEmpty());
	}

	/**
	 * Gerçek araçta animasyonlar açık: boşta manzara ve dalga akarken ekran her karede yeniden çizilmemeli. Saniyedeki kare
	 * sayısı ve bir karenin ana iş parçacığındaki süresi günlüğe yazılır.
	 */
	@Test
	public void hareketliBostaKare() throws Exception {
		List<String> fails = new ArrayList<>();
		shell("settings put global animator_duration_scale 1");
		android.graphics.Bitmap cover = android.graphics.Bitmap.createBitmap(300, 300, android.graphics.Bitmap.Config.ARGB_8888);
		new android.graphics.Canvas(cover).drawColor(0xFFB4452F);
		for (String view : new String[]{"pano", "tek", "deck", "pano çalarken", "tek çalarken"}) {
			boolean song = view.endsWith("çalarken");
			setCarView(view.split(" ")[0]);
			if (scenario != null) scenario.close();
			scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
			YoldaIdle.run(scenario, x -> x.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
			Thread.sleep(10_000);
			if (song) {
				onMain(x -> {
					me.aap.fermata.ui.view.YoldaArt.forTest(cover, true);
					return null;
				});
				Thread.sleep(3000);
			}
			long[] st = new long[3];
			java.util.Map<String, Integer> who = new java.util.TreeMap<>();
			java.util.Map<Long, Integer> gaps = new java.util.TreeMap<>();
			long[] seen = new long[2]; // son ve ilk kare
			android.view.ViewTreeObserver.OnPreDrawListener spy = () -> {
				long now = android.os.SystemClock.uptimeMillis();
				if (seen[1] == 0) seen[1] = now;
				if (seen[0] != 0) gaps.merge((now - seen[0]) / 8 * 8, 1, Integer::sum);
				seen[0] = now;
				StringBuilder b = new StringBuilder();
				dirty(spied, b);
				who.merge((b.length() == 0) ? "(yok)" : b.toString(), 1, Integer::sum);
				return true;
			};
			onMain(x -> {
				spied = x.getWindow().getDecorView();
				spied.getViewTreeObserver().addOnPreDrawListener(spy);
				android.os.Looper.getMainLooper().setMessageLogging(s -> {
					if (s.startsWith(">>>>> Dispatching") && s.contains("FrameDisplayEventReceiver")) st[0] = android.os.SystemClock.uptimeMillis();
					else if (s.startsWith("<<<<< Finished") && (st[0] != 0)) {
						st[1] += android.os.SystemClock.uptimeMillis() - st[0];
						st[2]++;
						st[0] = 0;
					}
				});
				return null;
			});
			Thread.sleep(10_000);
			onMain(x -> {
				android.os.Looper.getMainLooper().setMessageLogging(null);
				spied.getViewTreeObserver().removeOnPreDrawListener(spy);
				spied = null;
				return null;
			});
			int n = 0; // çizilen kareler: Android, süs kendi karesinde çizim isteyince ardından bir de boş kare uyandırır (onlar sayılmaz)
			for (int v : who.values()) n += v;
			// geçen gerçek süre: yavaş emülatörde ölçüm 10 yerine 12 saniye sürüyor, 31 kare 37 sayılıyordu (1 Oca)
			float sec = Math.max(5, (seen[0] - seen[1]) / 1000f), fps = n / sec;
			Log.i(TAG, "PERF aralık " + view + ": " + gaps);
			who.entrySet().stream().sorted((p, q) -> q.getValue() - p.getValue()).limit(8)
					.forEach(e -> Log.i(TAG, "PERF çizen " + view + ": " + e.getValue() + " x " + e.getKey()));
			Log.i(TAG, "PERF hareketli " + view + " boşta: saniyede " + fps + " kare (" + n + " kare, " + sec + " sn), kare başına " + (st[1] / Math.max(1, n)) + " ms");
			// ortak ritim saniyede 30 kare; emülatörün tazelemesi tam 60 Hz değil (31 Ara: 33 ölçüldü). Ritim bozulursa 60'a çıkar
			if (fps > 36) fails.add(view + " boşta saniyede " + fps + " kare");
			if (song) onMain(x -> {
				me.aap.fermata.ui.view.YoldaArt.forTest(null, false);
				return null;
			});
		}
		assertTrue("Boşta gereksiz çizim: " + fails, fails.isEmpty());
	}

	private static View spied;

	/** Görünümün içindeki bütün yazılar. */
	private static String allText(View v) {
		if (v == null) return "";
		StringBuilder b = new StringBuilder();
		if (v instanceof android.widget.TextView t) b.append(t.getText()).append(' ');
		if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) b.append(allText(g.getChildAt(i)));
		return b.toString();
	}

	/** Bu karede kendisi yeniden çizilecek görünümler (en içtekiler). */
	private static boolean dirty(View v, StringBuilder b) {
		if ((v.getVisibility() != View.VISIBLE) || !v.isDirty() || (v.getWidth() == 0) || (v.getHeight() == 0)) return false;
		boolean in = false;
		if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) in |= dirty(g.getChildAt(i), b);
		if (!in) {
			String n = v.getClass().getName();
			b.append(n.substring(n.lastIndexOf('.') + 1)).append('@').append(v.getWidth()).append('x').append(v.getHeight()).append(' ');
		}
		return true;
	}

	/**
	 * Tam sayfa harita, üstünden arama şeridi ya da bekleme saati geçince sütunun kenarında kesilmez; Haritalar'dan gelen
	 * tarif haritada bir kez yazar, başka sayfada şerit saatle aynı çizgide ve sayfa ortadaki camla birlikte başlar.
	 */
	@Test
	public void haritaKesilmez() {
		List<String> fails = new ArrayList<>();
		boolean gps = YoldaRadar.ignoreGps;
		String[] who = {me.aap.fermata.ui.view.YoldaCallScreen.lastName, me.aap.fermata.ui.view.YoldaCallScreen.lastNumber};
		try {
			YoldaRadar.ignoreGps = true;
			me.aap.fermata.ui.view.YoldaCallScreen.lastName = "Cihan";
			me.aap.fermata.ui.view.YoldaCallScreen.lastNumber = "05321234567";
			for (String[] k : new String[][]{{"870x402", "liquid"}, {"800x384", "metal"}, {"640x480", "classic"}}) {
				String nm = "kesilmez_" + k[0] + "_" + k[1];
				carSize(k[0]);
				me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), k[1]);
				setCarView("tek");
				if (scenario != null) scenario.close();
				scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
				YoldaIdle.run(scenario, a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
				waitIdle(5000);
				onMain(a -> {
					YoldaMapsNav.reset();
					a.showFragment(R.id.yolda_nav_fragment);
					return null;
				});
				android.os.SystemClock.sleep(2500);
				String want = onMain(YoldaCarSimTest::navState);
				onMain(a -> {
					me.aap.fermata.ui.view.YoldaCallScreen.simulate(a, android.telephony.TelephonyManager.CALL_STATE_OFFHOOK, "05321234567");
					me.aap.fermata.ui.view.YoldaCallScreen.minimizeForTest(a);
					return null;
				});
				android.os.SystemClock.sleep(1200);
				onMain(a -> {
					me.aap.fermata.ui.view.YoldaCallScreen.simulate(a, android.telephony.TelephonyManager.CALL_STATE_IDLE, null);
					me.aap.fermata.ui.view.YoldaCallScreen.hide(a);
					return null;
				});
				android.os.SystemClock.sleep(4000);
				shot(nm + "_1arama_sonrasi");
				String got = onMain(YoldaCarSimTest::navState);
				if (!want.equals(got)) fails.add(nm + " arama bitince: " + got + " (olması gereken " + want + ")");
				onMain(a -> {
					YoldaGuide.feed(a.getContext(), 41.02, 29.01, 14, 0);
					YoldaMapsNav.simulate("300 m", "Atatürk Caddesi yönünde sağa dönün", "21 dk · 6,7 km · varış 21:04");
					return null;
				});
				android.os.SystemClock.sleep(2500);
				shot(nm + "_2tarif");
				if (onMain(me.aap.fermata.ui.view.YoldaNavStrip::isShown)) fails.add(nm + ": tarif haritada iki kez yazıyor");
				for (int page : new int[]{R.id.yolda_radar_fragment, R.id.yolda_music}) {
					onMain(a -> {
						a.showFragment(page);
						return null;
					});
					android.os.SystemClock.sleep(2500);
					shot(nm + ((page == R.id.yolda_music) ? "_4muzik" : "_3radar"));
					String why = onMain(a -> {
						ViewGroup h = a.findViewById(R.id.main_activity);
						View s = null;
						for (int i = 0; i < h.getChildCount(); i++) if (h.getChildAt(i) instanceof me.aap.fermata.ui.view.YoldaNavStrip x) s = x;
						if (s == null) return "yol şeridi yok";
						StringBuilder o = new StringBuilder();
						int[] c = span(a.getYoldaRail().getHead()), g = span(a.getYoldaRail().getGlass()), p = span(a.findViewById(R.id.frame_layout)), t = span(s);
						same(o, "şerit / saat üstü", t[0], c[0]);
						same(o, "şerit / saat altı", t[1], c[1]);
						same(o, "sayfa / orta cam üstü", p[0], g[0]);
						if (me.aap.fermata.ui.view.YoldaNavStrip.streetCutForTest(a)) o.append("tarif kesik; ");
						return o.append(cutText(s)).toString();
					});
					if (!why.isEmpty()) fails.add(nm + " " + page + ": " + why);
				}
				onMain(a -> {
					YoldaMapsNav.reset();
					return null;
				});
			}
		} finally {
			me.aap.fermata.ui.view.YoldaCallScreen.lastName = who[0];
			me.aap.fermata.ui.view.YoldaCallScreen.lastNumber = who[1];
			onMain(a -> {
				YoldaGuide.forget();
				YoldaMapsNav.reset();
				return null;
			});
			YoldaRadar.ignoreGps = gps;
			me.aap.fermata.ui.view.YoldaGlass.setStyle(ctx(), "classic");
		}
		assertTrue(String.join("\n", fails), fails.isEmpty());
	}

	/** Bu sürecin toplam CPU süresi (kullanıcı + çekirdek), ms. */
	private static long procCpuMs() {
		try {
			String s = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("/proc/self/stat")));
			String[] f = s.substring(s.lastIndexOf(')') + 2).split(" ");
			long ticks = Long.parseLong(f[11]) + Long.parseLong(f[12]); // utime, stime
			return ticks * 1000 / android.system.Os.sysconf(android.system.OsConstants._SC_CLK_TCK);
		} catch (Exception ex) {
			return 0;
		}
	}

	private static String shellOut(String cmd) {
		StringBuilder b = new StringBuilder();
		try (ParcelFileDescriptor pfd = ui().executeShellCommand(cmd);
				 FileInputStream in = new FileInputStream(pfd.getFileDescriptor())) {
			byte[] buf = new byte[4096];
			int n;
			while ((n = in.read(buf)) > 0) b.append(new String(buf, 0, n));
		} catch (Exception ex) {
			Log.w(TAG, "shell: " + cmd, ex);
		}
		return b.toString();
	}

	/** Alçak araç ekranında (800×400) akaryakıt kartı: benzin, motorin ve LPG üçü de görünür. */
	@Test
	public void akaryakitAlcakEkran() {
		carSize("800x400");
		setCarView("deck");
		scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
		YoldaIdle.run(scenario, x -> x.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
		waitIdle(8000);
		int pos = onMain(x -> {
			if (!(x.getActiveFragment() instanceof YoldaDeckFragment d)) return -1;
			for (int i = 0; i < d.getDeck().size(); i++) if (YoldaDeck.FUEL.equals(d.getDeck().get(i).type())) return i;
			return -1;
		});
		assertTrue("destede akaryakıt kartı yok", pos >= 0);
		onMain(x -> {
			if (x.getActiveFragment() instanceof YoldaDeckFragment d) d.scrollToCard(pos);
			return null;
		});
		waitIdle(4000); // fiyatlar ağdan gelir
		shot("arac_kart_akaryakit_alcak");
		String g = onMain(x -> findDesc(x.findViewById(R.id.main_activity), "● Benzin"));
		if (g == null) g = onMain(x -> findDesc(x.findViewById(R.id.main_activity), "Benzin"));
		String m = onMain(x -> findDesc(x.findViewById(R.id.main_activity), "Motorin"));
		if (m == null) m = onMain(x -> findDesc(x.findViewById(R.id.main_activity), "● Motorin"));
		String l = onMain(x -> findDesc(x.findViewById(R.id.main_activity), "LPG"));
		if (l == null) l = onMain(x -> findDesc(x.findViewById(R.id.main_activity), "● LPG"));
		Log.i(TAG, "Alçak ekranda akaryakıt: " + g + " | " + m + " | " + l);
		if ((g != null) || (m != null) || (l != null)) // fiyatlar geldiyse üçü birden görünmeli
			assertTrue("Alçak ekranda üç yakıt da görünmeli: " + g + " | " + m + " | " + l, (g != null) && (m != null) && (l != null));
		String cut = onMain(x -> cutPrice(x.findViewById(R.id.main_activity)));
		assertNull("Alçak ekranda fiyat kesik görünüyor: " + cut, cut);
	}

	/** "₺" içeren ve sonu … ile kesilmiş görünür yazı (yoksa null). */
	private static String cutPrice(View v) {
		if ((v == null) || !v.isShown()) return null;
		if (v instanceof android.widget.TextView tv && tv.getText().toString().contains("₺")) {
			android.text.Layout lay = tv.getLayout();
			if ((lay != null) && (lay.getLineCount() > 0) && (lay.getEllipsisCount(lay.getLineCount() - 1) > 0)) return tv.getText().toString();
		}
		if (v instanceof android.view.ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) {
			String r = cutPrice(g.getChildAt(i));
			if (r != null) return r;
		}
		return null;
	}

	/** "Düşünüyorum…" derken kapatılan ya da yeniden dinlemeye geçilen sorunun geç gelen yanıtı söylenmez. */
	@Test
	public void kapatilanSorununYanitiGelmez() {
		scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
		waitIdle(4000);
		for (String btn : new String[]{"Yanıtı kapat"}) {
			String[] got = new String[1];
			@SuppressWarnings("unchecked") java.util.function.Consumer<String>[] late = new java.util.function.Consumer[1];
			onMain(x -> {
				me.aap.fermata.ui.view.YoldaAnswerCard.show(x, "Eve ne kadar sürer?", null);
				late[0] = YoldaVoice.fresh(t -> got[0] = t);
				return null;
			});
			waitIdle(700);
			View b = onMain(x -> byDesc(x.findViewById(R.id.main_activity), btn));
			assertTrue("Düşünürken " + btn + " düğmesi yok", b != null);
			onMain(x -> b.performClick());
			waitIdle(700);
			onMain(x -> {
				late[0].accept("24 dakika");
				return null;
			});
			assertNull(btn + ": kapatılan sorunun yanıtı söylendi", got[0]);
			assertNull(btn + ": kart kapanmadı", onMain(x -> byDesc(x.findViewById(R.id.main_activity), "Yanıtı kapat")));
		}
		String[] ok = new String[1]; // kapatılmayan soru yanıtlanır
		onMain(x -> {
			java.util.function.Consumer<String> c = YoldaVoice.fresh(t -> ok[0] = t);
			c.accept("tamam");
			return null;
		});
		assertEquals("tamam", ok[0]);
	}

	/** İptal edilen yolun geç gelen havası karta yazılmaz; "benzin istasyonu" araması bir varış yeri sayılmaz. */
	@Test
	public void iptalEdilenYolunHavasiGelmez() {
		scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
		waitIdle(4000);
		onMain(x -> {
			YoldaRadar.lat = 39.9208; // Ankara'dan İstanbul'a: gerçekten sorgulanacak uzunlukta yol
			YoldaRadar.lon = 32.8541;
			YoldaRouteWeather.onDestination(x.getContext(), "41.0082,28.9784");
			return null;
		});
		waitIdle(300); // sorgu yola çıktı
		onMain(x -> {
			YoldaRouteWeather.clear();
			YoldaRouteWeather.onDestination(x.getContext(), "benzin istasyonu");
			return null;
		});
		for (int i = 0; i < 10; i++) {
			waitIdle(1500);
			assertNull("İptal edilen yolun havası geri geldi", YoldaRouteWeather.current());
		}
	}

	/** Hava kartında rota boyunca hava: tehlikeli durak kutuda; Rota havası düğmesi sayfada rota bölümünü açar. */
	@Test
	public void rotaHavasiKarti() {
		long now = System.currentTimeMillis();
		java.util.List<YoldaRouteWeather.Stop> st = java.util.Arrays.asList(
				new YoldaRouteWeather.Stop("Çankaya", now, 0, 1, 7), new YoldaRouteWeather.Stop("Kızılcahamam", now + 3_300_000L, 80, 3, 4),
				new YoldaRouteWeather.Stop("Bolu", now + 7_800_000L, 185, 73, -1), new YoldaRouteWeather.Stop("Sakarya", now + 12_000_000L, 300, 61, 8),
				new YoldaRouteWeather.Stop("İstanbul", now + 16_800_000L, 453, 61, 9));
		YoldaRouteWeather.setForTest(new YoldaRouteWeather.Route("İstanbul", 16_800_000L, 453_000, st, now));
		try {
			setCarView("deck");
			scenario = ActivityScenario.launch(me.aap.fermata.ui.activity.YoldaActivity.TYPE);
			YoldaIdle.run(scenario, x -> x.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
			waitIdle(8000);
			int pos = onMain(x -> {
				if (!(x.getActiveFragment() instanceof YoldaDeckFragment d)) return -1;
				for (int i = 0; i < d.getDeck().size(); i++) if (YoldaDeck.WEATHER.equals(d.getDeck().get(i).type())) return i;
				return -1;
			});
			assertTrue("destede hava kartı yok", pos >= 0);
			onMain(x -> {
				if (x.getActiveFragment() instanceof YoldaDeckFragment d) d.scrollToCard(pos);
				return null;
			});
			waitIdle(1500);
			shot("arac_kart_rota_havasi");
			String kutu = onMain(x -> {
				View r = x.findViewById(R.id.main_activity).findViewWithTag("rota_kutusu");
				if (!(r instanceof ViewGroup g)) return "rota kutusu yok";
				for (int i = 0; i < g.getChildCount(); i++) if ((g.getChildAt(i) instanceof android.widget.TextView t) && (t.getLayout() != null) && (t.getHeight() < t.getLayout().getHeight())) return "satır kesik: " + t.getText();
				return "";
			});
			assertEquals("", kutu);
			String box = onMain(x -> findDesc(x.findViewById(R.id.main_activity), "Rota boyunca hava"));
			String btn = onMain(x -> findDesc(x.findViewById(R.id.main_activity), "Rota boyunca hava: İstanbul"));
			Log.i(TAG, "Rota havası kartı: kutu " + box + " · düğme " + btn);
			assertTrue("Hava kartında Rota havası düğmesi olmalı", btn != null);
			onMain(x -> {
				WeatherFragment.showRoute = true;
				x.showFragment(R.id.yolda_weather_fragment);
				return null;
			});
			waitIdle(3000);
			shot("arac_rota_havasi_sayfa");
			String row = onMain(x -> findDesc(x.findViewById(R.id.main_activity), "Saat "));
			Log.i(TAG, "Rota havası sayfası: " + row);
		} finally {
			YoldaRouteWeather.setForTest(null);
		}
	}

	private static org.json.JSONObject trip(long start, int meters, int score, int brakes, int accels, long overMs) throws Exception {
		return new org.json.JSONObject().put("s", start).put("e", start + 1_800_000L).put("m", meters).put("mv", 1_600_000L)
				.put("mx", 95).put("r", 0).put("sc", score).put("hb", brakes).put("ha", accels).put("om", overMs).put("ox", 12);
	}

	/** Görünür ve açıklaması prefix ile başlayan ilk görünümün açıklaması (yoksa null). */
	@androidx.annotation.Nullable
	private static String findDesc(View v, String prefix) {
		if ((v == null) || !v.isShown()) return null;
		CharSequence d = v.getContentDescription();
		if ((d != null) && d.toString().startsWith(prefix)) return d.toString();
		if (v instanceof android.view.ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) {
			String r = findDesc(g.getChildAt(i), prefix);
			if (r != null) return r;
		}
		return null;
	}

	/** Etkin sayfada kesik yazılar (… ile) ve ekranın sağına/altına taşan tıklanabilir öğeler. */
	/**
	 * Uzun şarkı adının sonunun "…" olması olağan; ama görünen kısımda tek sözcük bile tam değilse ("Navigas…",
	 * "Google Ha…") başlık okunmaz. Araç iç sayfalarında bu kusur testi düşürür (UiUx'teki kuralın aynısı).
	 */
	private static String firstWordCuts(MainActivityDelegate a) {
		Fragment f = a.getActiveFragment();
		View root = (f != null) ? f.getView() : null;
		if (root == null) return "";
		List<View> all = new ArrayList<>();
		collectAll(root, all);
		StringBuilder b = new StringBuilder();
		for (View v : all) {
			if (!v.isShown() || (alpha(v) < 0.2f) || (v instanceof android.widget.EditText)) continue;
			if (!(v instanceof TextView t) || (t.getLayout() == null)) continue;
			String s = t.getText().toString();
			android.text.Layout l = t.getLayout();
			for (int i = 0; i < l.getLineCount(); i++) {
				if (l.getEllipsisCount(i) <= 0) continue;
				int st = l.getLineStart(i), end = Math.min(s.length(), st + l.getEllipsisStart(i));
				String vis = (end > st) ? s.substring(st, end).trim() : "";
				if ((vis.indexOf(' ') < 0) && (vis.length() < s.trim().length()))
					b.append('"').append(vis).append("…\" (").append(s.replace('\n', ' ')).append(") ");
				break;
			}
		}
		return b.toString().trim();
	}

	private static String layoutNotes(MainActivityDelegate a) {
		Fragment f = a.getActiveFragment();
		View root = (f != null) ? f.getView() : null;
		if (root == null) return "";
		List<View> all = new ArrayList<>();
		collectAll(root, all);
		android.util.DisplayMetrics dm = a.getContext().getResources().getDisplayMetrics();
		StringBuilder b = new StringBuilder();
		int cut = 0, out = 0;
		Rect r = new Rect();
		int[] xy = new int[2];
		for (View v : all) {
			if (!v.isShown() || (alpha(v) < 0.2f)) continue;
			if ((v instanceof TextView t) && (t.getLayout() != null) && (t.getText().length() > 0)) {
				android.text.Layout l = t.getLayout();
				for (int i = 0; i < l.getLineCount(); i++) {
					if (l.getEllipsisCount(i) > 0) {
						if (cut++ < 6) b.append("kesik \"").append(t.getText().toString().replace('\n', ' '), 0,
								Math.min(30, t.getText().length())).append("\" ");
						break;
					}
				}
			}
			if (v.isClickable() && (v.getWidth() > 0) && v.getGlobalVisibleRect(r)) {
				v.getLocationOnScreen(xy);
				if ((xy[0] + v.getWidth() > dm.widthPixels + 2) && (r.width() < v.getWidth() * 0.6f) && (out++ < 4))
					b.append("taşan ").append(v.getClass().getSimpleName()).append(' ').append(v.getContentDescription()).append(' ');
				// kabı tarafından yatayda kırpılan düğme (ör. notlarda "＋ Ekle" sağ kenarda yarım); kayan şeritler hariç
				int clip = v.getWidth() - r.width();
				if ((xy[0] + v.getWidth() <= dm.widthPixels + 2) && (clip > 4 * dm.density) && (r.width() > v.getWidth() * 0.3f)
						&& !inHorizontalScroller(v) && (out++ < 4)) {
					View par = (View) v.getParent();
					int[] pxy = new int[2];
					par.getLocationOnScreen(pxy);
					b.append("kırpık ").append(v.getClass().getSimpleName()).append(' ').append(v.getContentDescription())
							.append(" (").append(Math.round(clip / dm.density)).append(" dp; düğme x ")
							.append(Math.round(xy[0] / dm.density)).append('+').append(Math.round(v.getWidth() / dm.density))
							.append(", kabı x ").append(Math.round(pxy[0] / dm.density)).append('+')
							.append(Math.round(par.getWidth() / dm.density)).append(") ");
				}
			}
		}
		if (cut > 6) b.append("(+").append(cut - 6).append(" kesik)");
		return b.toString().trim();
	}

	private static boolean inHorizontalScroller(View v) {
		for (android.view.ViewParent p = v.getParent(); p instanceof View pv; p = pv.getParent()) {
			if (pv instanceof android.widget.HorizontalScrollView) return true;
			if ((pv instanceof androidx.recyclerview.widget.RecyclerView rv) && (rv.getLayoutManager() != null)
					&& rv.getLayoutManager().canScrollHorizontally()) return true;
		}
		return false;
	}

	private static void collectAll(View v, List<View> out) {
		out.add(v);
		if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) collectAll(g.getChildAt(i), out);
	}

	// ---- durum ----

	private String state() {
		return onMain(a -> {
			StringBuilder b = new StringBuilder();
			android.content.res.Configuration c = a.getContext().getResources().getConfiguration();
			b.append("ekran ").append(c.screenWidthDp).append('x').append(c.screenHeightDp).append(" dp");
			b.append(" · araç ").append(a.isCarActivity());
			b.append(" · cam ").append(YoldaStyle.glassActive).append(" · v5 ").append(YoldaStyle.v5(a.getContext()));
			View rail = a.getYoldaRail();
			b.append(" · sütun ").append((rail == null) ? "yok" : (rail.isShown() ? ("görünür " + rail.getWidth() + "px") : "gizli"));
			b.append(" · kabuk ").append(shellVisible(a) ? "görünür" : "gizli");
			Fragment f = a.getActiveFragment();
			b.append(" · sayfa ").append((f == null) ? "yok" : f.getClass().getSimpleName());
			if (f != null) {
				View v = f.getView();
				b.append((v == null) ? " görünümsüz" : (" " + v.getWidth() + "x" + v.getHeight() + (v.isShown() ? "" : " gizli")
						+ " alfa " + alpha(v)));
				if (f instanceof YoldaDeckFragment d) b.append(" · görünüm ").append(d.homeView()).append(d.looksEmpty() ? " BOŞ" : "");
			}
			View body = a.getBody();
			if (body != null) b.append(" · gövde ").append(body.isShown() ? "görünür" : "gizli").append(' ')
					.append(body.getWidth()).append('x').append(body.getHeight());
			b.append(" · yazı ").append(visibleTexts(a));
			return b.toString();
		});
	}

	/** Yüzen kabuk (sesli düğme, geri, park, kapsül) ekranda mı. */
	private static boolean shellVisible(MainActivityDelegate a) {
		View root = a.getAppActivity().findViewById(R.id.main_activity);
		if (!(root instanceof ViewGroup g)) return false;
		for (int i = 0; i < g.getChildCount(); i++) {
			View v = g.getChildAt(i);
			CharSequence d = v.getContentDescription();
			if ((d != null) && "Sesli komut".contentEquals(d) && v.isShown()) return true;
		}
		View dock = a.getDeckBackButton();
		return (dock != null) && (dock.getParent() == root) && dock.isShown();
	}

	/** Ana sayfada ekranda gerçekten görünen (görünür, saydam değil, ekranın içinde) yazı sayısı. */
	private static int visibleTexts(MainActivityDelegate a) {
		Fragment f = a.getActiveFragment();
		View v = (f != null) ? f.getView() : null;
		if (v == null) return 0;
		List<TextView> out = new ArrayList<>();
		collect(v, out);
		int n = 0;
		Rect r = new Rect();
		for (TextView t : out) {
			if (!t.isShown() || (t.getText().length() == 0) || (alpha(t) < 0.2f) || !t.getGlobalVisibleRect(r)) continue;
			if ((r.width() < 4) || (r.height() < 4)) continue;
			n++;
		}
		return n;
	}

	private static void collect(View v, List<TextView> out) {
		if (v instanceof TextView t) out.add(t);
		if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) collect(g.getChildAt(i), out);
	}

	/** Görünümün ekrandaki gerçek saydamlığı (üst görünümlerinkiyle çarpılmış). */
	private static float alpha(View v) {
		float a = 1f;
		for (Object p = v; p instanceof View pv; p = pv.getParent()) a *= pv.getAlpha();
		return a;
	}

	// ---- yardımcılar ----

	private static void setCarView(String view) {
		prefs().edit().putBoolean(me.aap.fermata.ui.view.YoldaOne.PREF_CAR, "tek".equals(view)).putBoolean(YoldaDeckFragment.PREF_CAR_PANO, "pano".equals(view) || "tek".equals(view))
				.putBoolean(YoldaDeckFragment.PREF_CAR_GRID, "grid".equals(view))
				.putBoolean(YoldaDeckFragment.PREF_CAR_DASH, "dash".equals(view)).commit();
	}

	/** Yansıtma kipi doğrudan alana yazılır (setMirroringMode emülatörde olmayan Xposed hizmetine bağlanıyor). */
	private static void setMirroring(int mode) throws Exception {
		java.lang.reflect.Field fd = FermataApplication.class.getDeclaredField("mirroringMode");
		fd.setAccessible(true);
		fd.setInt(FermataApplication.get(), mode);
	}

	private static android.content.SharedPreferences prefs() {
		return ctx().getSharedPreferences(YoldaStyle.PREFS, Context.MODE_PRIVATE);
	}

	private interface Fn<T> {
		T apply(MainActivityDelegate a);
	}

	private <T> T onMain(Fn<T> fn) {
		AtomicReference<T> ref = new AtomicReference<>();
		AtomicReference<RuntimeException> fail = new AtomicReference<>();
		YoldaIdle.run(scenario, act -> {
			try {
				ref.set(fn.apply(MainActivityDelegate.get(act)));
			} catch (RuntimeException ex) {
				fail.set(ex);
			}
		});
		if (fail.get() != null) throw fail.get();
		return ref.get();
	}

	/** Görüntü adının önü (aynı testleri Liquid görünümde koşan sınıf). */
	static String shotPrefix = "";

	private static void shot(String name0) {
		String name = shotPrefix + name0;
		shell("mkdir -p " + SHOT_DIR);
		shell("screencap -p " + SHOT_DIR + "/" + name + ".png");
	}

	private static void shell(String cmd) {
		try (ParcelFileDescriptor pfd = ui().executeShellCommand(cmd);
				 FileInputStream in = new FileInputStream(pfd.getFileDescriptor())) {
			byte[] buf = new byte[1024];
			//noinspection StatementWithEmptyBody
			while (in.read(buf) > 0) ;
		} catch (Exception ex) {
			Log.w(TAG, "Kabuk komutu: " + cmd, ex);
		}
	}

	private static UiAutomation ui() {
		return InstrumentationRegistry.getInstrumentation().getUiAutomation();
	}

	static Context ctx() {
		return InstrumentationRegistry.getInstrumentation().getTargetContext();
	}

	private static void waitIdle(long ms) {
		YoldaIdle.idle();
		try {
			Thread.sleep(ms);
		} catch (InterruptedException ignore) {
		}
		YoldaIdle.idle();
	}

	private static void forceAll(View v) {
		v.forceLayout();
		if (v instanceof android.view.ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) forceAll(g.getChildAt(i));
	}

	private static View findView(View v, String desc) {
		if ((v.getContentDescription() != null) && desc.contentEquals(v.getContentDescription())) return v;
		if (v instanceof android.view.ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) {
			View f = findView(g.getChildAt(i), desc);
			if (f != null) return f;
		}
		return null;
	}
}
