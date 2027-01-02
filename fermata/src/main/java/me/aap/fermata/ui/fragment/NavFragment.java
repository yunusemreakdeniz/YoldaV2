package me.aap.fermata.ui.fragment;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.function.Supplier;
import java.util.concurrent.Executors;

import me.aap.fermata.R;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.view.YoldaGlass;
import me.aap.fermata.ui.view.YoldaKit;
import me.aap.fermata.ui.view.YoldaMap;
import me.aap.fermata.ui.view.YoldaMapArea;
import me.aap.fermata.ui.view.YoldaMotion;
import me.aap.fermata.ui.view.YoldaRail;
import me.aap.fermata.ui.view.YoldaStyle;
import me.aap.fermata.ui.view.YoldaTurn;
import me.aap.utils.app.App;
import me.aap.utils.log.Log;

/**
 * Yolda navigasyon (baştan yenilendi, tasarım onayı 26 Ara): harita sayfanın tamamı, düğmeler üstünde yüzer.
 * Keşif: arama, Ev / İş süreleri, yakındaki yerler. Önizleme: süre, varış, trafik, yoldaki radarlar, ikinci yol.
 * Sürüş: eğik harita, dönüş, kalan süre ({@link YoldaGuide}). Google Haritalar / Waze'e geçiş her adımda duruyor;
 * hızlı düğmeler (Eve, İşe, Benzin) hangisini açacak, seçeneklerden seçilir.
 */
public class NavFragment extends MainActivityFragment {

	private static final String PREFS = YoldaStyle.PREFS;
	private static final String MAPS = "com.google.android.apps.maps";
	private static final String WAZE = "com.waze";
	private static final ExecutorService NET = Executors.newFixedThreadPool(2);

	/** Yakındaki yer türü: başlık, simge, OpenStreetMap etiketi, haritada aranacak söz, yarıçap (m). */
	private record Kind(String title, @DrawableRes int icon, String amenity, String query, int radius) {
	}

	private static final Kind[] KINDS = {
			new Kind("Benzin", R.drawable.yi_fuel, "fuel", "benzin istasyonu", 10_000),
			new Kind("Otopark", R.drawable.yi_parking, "parking", "otopark", 2500),
			new Kind("Şarj", R.drawable.yi_ev, "charging_station", "elektrikli araç şarj istasyonu", 15_000),
			new Kind("Yemek", R.drawable.yi_food, "restaurant|fast_food", "restoran", 2500),
			new Kind("Kafe", R.drawable.yi_coffee, "cafe", "kafe", 2500)};

	/** Haritadaki küçük iğnede çizgi simge seçilmiyor: dolgun hali. */
	private static int pinIcon(int icon) {
		return (icon == R.drawable.yi_fuel) ? R.drawable.yi_f_fuel : (icon == R.drawable.yi_parking) ? R.drawable.yi_f_parking
				: (icon == R.drawable.yi_ev) ? R.drawable.yi_f_ev : (icon == R.drawable.yi_food) ? R.drawable.yi_f_food : R.drawable.yi_f_coffee;
	}

	/** MIRROR: tarifi Google Haritalar veriyor, hedef bilinmiyor; harita aracı izler. */
	private enum Mode {EXPLORE, LIST, PREVIEW, DRIVE, MIRROR}

	private FrameLayout root, over;
	@Nullable
	private YoldaMap map;
	private Mode mode = Mode.EXPLORE;
	private int builtW;
	private boolean live;
	@Nullable
	private EditText input;
	@Nullable
	private View cards;
	private String typed = "";
	/** Karttaki "Hedef ara": sayfa açılınca hedef kutusu hazır (klavye / araç klavyesi / sesle yazma). */
	private static boolean pendingSearch;
	/** Başka ekrandan istenen hedef: {gidilecek yer, görünen adı}. */
	@Nullable
	private static String[] pendingGo;

	// önizleme
	private String target = "", targetName = "";
	/** Önizlenen yer listeden seçildiyse saatleri ve telefonu bilinir. */
	@Nullable
	private YoldaNearby.Spot spot;
	@Nullable
	private List<YoldaRoute.Plan> plans;
	private int sel, seq;
	@Nullable
	private String error;
	private boolean waiting;
	/** Liste ya da yol kabaca bilinen yerden hesaplandı: tam konum başka yeri gösterirse bir kez yenilenir. */
	@Nullable
	private double[] roughFrom;

	/** Eskimiş yer beklenir ama sonsuza dek değil: kapalı otoparkta son bilinen yerle sürülür. */
	private final Runnable giveUp = this::giveUp;

	private void giveUp() {
		if (!waiting || !isAdded() || (YoldaGuide.me() == null)) return;
		waiting = false;
		if (mode == Mode.PREVIEW) request(true);
		else if ((mode == Mode.LIST) && (kind != null)) nearby(kind, true);
	}

	/** Yer bilinmiyor ya da eskimiş: önce konum. */
	private boolean await(@Nullable double[] me, boolean anyway) {
		if (root != null) root.removeCallbacks(giveUp);
		if ((me != null) && (anyway || !YoldaGuide.old())) {
			roughFrom = YoldaGuide.rough() ? me : null;
			return false;
		}
		roughFrom = null;
		if ((me != null) && (root != null)) root.postDelayed(giveUp, 7000);
		return true;
	}
	@Nullable
	private LinearLayout panel;
	// yerler
	@Nullable
	private Kind kind;
	@Nullable
	private List<YoldaNearby.Spot> spots;
	// yol üstü: sürerken ya da önizlemede açık panel, sonuçları ve (önizlemede) seçilen durak
	private boolean along;
	/** Seçili tür; -1: tür seçilmedi (duraklar, haritadan seçme, kayıtlı ve son gidilen yerler). */
	private int alongKind = -1, alongSeq;
	@Nullable
	private List<YoldaNearby.Spot> alongSpots;
	@Nullable
	private String alongError;
	/** Önizlemede seçilen duraklar, sırayla. */
	private List<YoldaRoute.Stop> via = new ArrayList<>();
	/** Durak haritadan seçiliyor; seçilen yer (henüz yoksa null) ve panelden mi gelindi. */
	private boolean picking, pickFrom;
	@Nullable
	private YoldaRoute.Stop picked;
	private int pickSeq;
	/** Sesle istenen durak: {yer, görünen adı}. */
	@Nullable
	private static String[] pendingStop;
	/** Yol üstünde aranan türler ({@link #KINDS} sırası; otopark hedefte aranır). */
	private static final int[] ALONG = {0, 2, 3, 4};
	// sürüş
	@Nullable
	private ImageView turnIcon;
	/** "Ardından …" (iki dönüş arka arkaya değilse null). */
	@Nullable
	private String thenText;
	private TextView turnDist, turnRoad, turnThen, eta, left, camPill;
	/** Varış camındaki trafik şeridi (yalnız kendi tarifimizde). */
	@Nullable
	private Bar restBar;
	/** Otoyol çıkışının numarası ("K-9") ve gidilecek şeritler (sürüşte). */
	@Nullable
	private TextView turnGate;
	@Nullable
	private me.aap.fermata.ui.view.YoldaLanes lanes;
	@Nullable
	private LinearLayout offerBox;
	@Nullable
	private View routesBtn;
	@Nullable
	private YoldaGuide.Offer shownOffer;
	private View recenter;
	@Nullable
	private YoldaRoute.Step shownStep;

	public static void openSearch(MainActivityDelegate a) {
		pendingSearch = true;
		if (a.showFragment(R.id.yolda_nav_fragment) instanceof NavFragment f) f.takePending();
	}

	/** Yolda'nın tarifi sürerken yol üstünde aranacak tür (değilse -1): {@code query} "benzin istasyonu", "kafe"… */
	private static int alongOf(String query) {
		if (!YoldaGuide.active() || YoldaGuide.following() || YoldaGuide.there()) return -1;
		for (int i = 0; i < ALONG.length; i++) if (KINDS[ALONG[i]].query().equals(query)) return i;
		return -1;
	}

	/** Bu arama yolun üstünde mi yapılacak (sesli yanıt için). */
	static boolean searchesAlong(Context ctx, String query) {
		return own(ctx) && (alongOf(query) >= 0);
	}

	/** Hedefi Yolda'nın kendi haritasında aç. */
	private static void openOwn(MainActivityDelegate a, String dest, @Nullable String name) {
		pendingGo = new String[]{dest.trim(), (name == null) ? nameOf(a.getContext(), dest.trim()) : name};
		if (a.showFragment(R.id.yolda_nav_fragment) instanceof NavFragment f) f.takePending();
	}

	/** Trafik haritası (Trafik kartı): hedef verilirse yolu, yoksa bulunulan yerin trafiği; seçili haritada açılır. */
	static void openTraffic(MainActivityDelegate a, @Nullable String dest) {
		if (dest != null) {
			openOwn(a, dest, null);
			return;
		}
		pendingTraffic = true;
		if (a.showFragment(R.id.yolda_nav_fragment) instanceof NavFragment f) f.takePending();
		Context ctx = a.getContext();
		if (!own(ctx) || YoldaTomTom.isEnabled(ctx) || keyTold) return;
		keyTold = true;
		me.aap.fermata.ui.view.YoldaStyle.toast(ctx, "Trafik renkleri için Ayarlar'a TomTom anahtarı ekle ya da Google'a geç");
	}

	private static boolean pendingTraffic, keyTold;

	/** Harita seçimi hapı: Yolda / Google (Waze seçiliyse Waze). Bütün kartlar ve navigasyon aynı seçimi kullanır. */
	static View mapSwitch(Context ctx, Supplier<String> dest, Runnable changed) {
		boolean own = own(ctx);
		LinearLayout l = YoldaKit.segmented(ctx, new String[]{"Yolda", waze(ctx) ? "Waze" : "Google"}, own ? 0 : 1, i -> {
			String to = dest.get();
			if ((i == 0) != own(ctx)) {
				prefs(ctx).edit().putBoolean("nav_own", i == 0).apply();
				changed.run();
			}
			if (i == 1) openReal(ctx, to);
		});
		GradientDrawable g = new GradientDrawable();
		g.setCornerRadius(16 * ctx.getResources().getDisplayMetrics().density);
		g.setColor(YoldaMap.glass(ctx));
		l.setBackground(g);
		l.setTag("harita_secimi");
		return l;
	}

	/** Test: gerçek uygulama açılmaz, istenen hedef ("" hedefsiz) buraya yazılır. */
	@Nullable
	@VisibleForTesting
	static java.util.function.Consumer<String> realForTest;

	/**
	 * Google Haritalar'ın (Waze seçiliyse onun) kendisini açar (kullanıcı isteği 27 Ara): araçta Android Auto'nun
	 * haritası, telefonda uygulama. Hedef verilirse yol tarifi başlar.
	 */
	static void openReal(Context ctx, @Nullable String dest) {
		if (realForTest != null) {
			realForTest.accept((dest == null) ? "" : dest);
			return;
		}
		MainActivityDelegate a = MainActivityDelegate.get(ctx);
		if (a.isCarActivityNotMirror()) {
			if (!carNav(a, dest)) YoldaStyle.toast(ctx, "Android Auto haritayı açmadı: alttaki çubuktan harita düğmesine dokun");
			return;
		}
		boolean waze = waze(ctx), has = (dest != null) && !dest.isBlank();
		Intent i = has ? (waze ? new Intent(Intent.ACTION_VIEW, Uri.parse("https://waze.com/ul?q=" + Uri.encode(dest) + "&navigate=yes")).setPackage(WAZE)
				: new Intent(Intent.ACTION_VIEW, googleNav(ctx, dest)).setPackage(MAPS))
				: ctx.getPackageManager().getLaunchIntentForPackage(waze ? WAZE : MAPS);
		try {
			if (i == null) throw new android.content.ActivityNotFoundException();
			if (has) YoldaMapsNav.onDestination(dest);
			ctx.getApplicationContext().startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
		} catch (Exception ex) {
			YoldaStyle.toast(ctx, (waze ? "Waze" : "Google Haritalar") + " bu telefonda açılamadı");
		}
	}

	/** Hazır yer araması mı ("benzin istasyonu", "otopark"…). */
	static boolean isKind(@Nullable String dest) {
		for (Kind k : KINDS) if (k.query().equals(dest)) return true;
		return false;
	}

	static String nameOf(Context ctx, String dest) {
		if (dest.equals(savedPlace(ctx, "nav_home"))) return "Ev";
		if (dest.equals(savedPlace(ctx, "nav_work"))) return "İş";
		YoldaSaved.Place sv = YoldaSaved.of(ctx, dest);
		if (sv != null) return sv.name();
		return (YoldaRouteRadars.parseLatLon(dest) != null) ? "Seçilen yer" : dest;
	}

	/** Bir noktayı seçili haritada göster (radar, yolculuk ucu…): uygulamadan çıkılmaz. */
	static void openPlace(MainActivityDelegate a, double lat, double lon, String name) {
		openOwn(a, String.format(java.util.Locale.ROOT, "%.6f,%.6f", lat, lon), name);
	}

	/** Paylaşılan yer (Haritalar → Paylaş → Yolda). */
	static void openShared(MainActivityDelegate a, String dest, @Nullable String name) {
		sharedGo = dest.trim();
		openOwn(a, dest, name);
	}

	/** Paylaşılan hedef: Haritalar'da yolculuk sürüyorsa yol gelince Yolda'da da hemen başlar. */
	@Nullable
	private static String sharedGo;

	private void takePending() {
		if ((map == null) || !live) return; // sayfa kurulunca alınır
		if (pendingView != null) {
			String w = pendingView;
			pendingView = null;
			root.postDelayed(() -> look(w), 1400); // harita araca indikten sonra
		}
		if (pendingTraffic) {
			pendingTraffic = false;
			if ((mode == Mode.LIST) || (mode == Mode.PREVIEW)) close();
			if (google()) {
				webTarget = "";
				loadWeb(YoldaGoogleMap.trafficUrl(YoldaGuide.me(), waze(requireContext())));
			}
			return;
		}
		if (pendingGo != null) {
			String[] g = pendingGo;
			pendingGo = null;
			for (Kind k : KINDS) {
				if (!k.query().equals(g[0])) continue;
				int al = alongOf(g[0]);
				if (al >= 0) { // tarif sürerken geridekiler değil, önümüzdeki yolun üstündekiler
					mode = Mode.DRIVE;
					alongOpen(al);
					return;
				}
				nearby(k);
				return;
			}
			go(g[0], g[1], false);
			return;
		}
		if (pendingShare) {
			pendingShare = false;
			if (!YoldaGuide.active()) return;
			if (mode != Mode.DRIVE) show(Mode.DRIVE);
			share(true);
			return;
		}
		if (pendingTrip) {
			pendingTrip = false;
			YoldaTrip t = YoldaTrip.pending(requireContext());
			if (t != null) resume(t);
			return;
		}
		if (pendingStop != null) {
			String[] s = pendingStop;
			pendingStop = null;
			if (YoldaGuide.active()) mode = Mode.DRIVE;
			if (s[0].isEmpty()) alongOpen(-1);
			else stopTo(s[0], s[1]);
			return;
		}
		if (!pendingSearch) return;
		if (mode != Mode.EXPLORE) {
			if (mode == Mode.MIRROR) mirrorOff = true;
			if (mode == Mode.DRIVE) { // tarif sürüyor: aranan yer durak olur
				pendingSearch = false;
				if (YoldaGuide.following()) return;
				alongOpen(-1);
				activate(input);
				return;
			}
			show(Mode.EXPLORE);
		}
		pendingSearch = false;
		activate(input);
	}

	/** Kutu yazmaya hazır: klavye (araçta kendi klavyemiz) açılır. */
	private void activate(@Nullable EditText e) {
		if (e != null) e.postDelayed(() -> {
			if (isAdded() && (getActivityDelegate() != null) && e.isAttachedToWindow())
				me.aap.fermata.ui.view.YoldaSearchMic.activate(getActivityDelegate(), e);
		}, 250);
	}

	@Override
	public int getFragmentId() {
		return R.id.yolda_nav_fragment;
	}

	@Override
	public CharSequence getTitle() {
		return "Navigasyon";
	}

	@Override
	public me.aap.utils.ui.view.ToolBarView.Mediator getToolBarMediator() {
		return YoldaFullScreen.instance; // tam ekran: başlık çubuğu yok
	}

	@Override
	public me.aap.utils.ui.view.FloatingButton.Mediator getFloatingButtonMediator() {
		return YoldaNoFab.instance; // yüzen ≡ düğmesi yok
	}

	@Override
	public boolean canScrollUp() {
		return true; // haritayı aşağı kaydırmak sayfayı yenilemesin
	}

	@Override
	public boolean onBackPressed() {
		if (map != null) {
			if (picking) {
				pickEnd();
				return true;
			}
			if ((sugBox != null) && (sugBox.getVisibility() == View.VISIBLE) && (input != null)) {
				typed = "";
				if (along) { // yazılan silinir, panel kalır
					input.setText("");
					hideKeyboard();
					return true;
				}
				savingEnd();
				return true;
			}
			if (saving != null) {
				savingEnd();
				return true;
			}
			if (isOffline()) {
				options();
				return true;
			}
			if (along) {
				alongClose();
				return true;
			}
			if (naming != null) {
				nameEnd();
				return true;
			}
			if (savedOn && (mode == Mode.LIST)) {
				close();
				return true;
			}
			if (stepping && (mode == Mode.PREVIEW)) {
				stepsEnd();
				return true;
			}
			if (leaving && (mode == Mode.PREVIEW)) {
				leaveEnd();
				return true;
			}
			if ((mode == Mode.PREVIEW) || (mode == Mode.LIST)) {
				close();
				return true;
			}
			if (google() && (web != null) && web.back()) return true;
		}
		return super.onBackPressed();
	}

	@Nullable
	@Override
	public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
													 @Nullable Bundle savedInstanceState) {
		root = new FrameLayout(requireContext());
		return root;
	}

	@Override
	public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
		// düğmelerin yeri sayfanın gerçek genişliğine göre: genişlik belli olunca (ve ekran dönünce) kurulur
		root.addOnLayoutChangeListener((v, l, tp, r, b, ol, ot, or, ob) -> {
			if (live && ((r - l) != builtW) && (r > l)) root.post(this::build);
			else if (live) root.post(this::spread);
		});
		ViewGroup.LayoutParams lp = view.getLayoutParams();
		if (lp != null) {
			lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
			lp.height = ViewGroup.LayoutParams.MATCH_PARENT;
			view.setLayoutParams(lp);
		}
	}

	@Override
	public void onStart() {
		super.onStart();
		live(!isHidden());
	}

	@Override
	public void onStop() {
		live(false);
		super.onStop();
	}

	@Override
	public void onDestroyView() {
		live(false);
		super.onDestroyView();
	}

	@Override
	public void onHiddenChanged(boolean hidden) {
		super.onHiddenChanged(hidden);
		if (hidden) fadeAway();
		live(!hidden && isAdded());
	}

	private final Runnable radar = this::fillSpeed, guide = this::onGuide, weather = this::refreshPreview, maps = this::onMaps;

	/** Sayfa görünür / görünmez: görünmezken harita, konum ve dinleyiciler bırakılır. */
	private void live(boolean on) {
		if ((live == on) || (root == null)) return;
		live = on;
		saving = null;
		if (on) {
			YoldaGuide.addListener(guide);
			YoldaMapsNav.addListener(maps);
			YoldaRadar.addListener(radar);
			mirrorOff = false;
			YoldaRouteWeather.addListener(weather);
			YoldaGuide.watch(root.getContext(), true);
			entering = true;
			if (root.getWidth() > 0) build();
			return;
		}
		YoldaGuide.removeListener(guide);
		YoldaMapsNav.removeListener(maps);
		YoldaRadar.removeListener(radar);
		YoldaRouteWeather.removeListener(weather);
		YoldaGuide.watch(root.getContext(), false);
		root.removeCallbacks(follow);
		root.setKeepScreenOn(false);
		wide(false);
		root.removeAllViews();
		dropWeb();
		map = null;
		over = null;
		input = null;
		sugBox = null;
		cards = null;
		panel = null;
		turnIcon = null;
		restBar = null;
		builtW = 0;
	}

	private SharedPreferences prefs() {
		return prefs(requireContext());
	}

	static SharedPreferences prefs(Context ctx) {
		return ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
	}

	// ---- tam ekran harita (kullanıcı onayı 28 Ara): bütün ekranı kaplar, saat, sol sütun ve kartlar üstünde yüzer ----

	private boolean entering;
	/** Harita şu an alandan taşıyor mu; taşarken kesmesi kapatılan kaplar (eski hâlleriyle). */
	private boolean wideOn;
	private final List<Object[]> opened = new ArrayList<>();
	@Nullable
	private View host;
	private final Runnable coverUp = () -> {
		if (wideOn && (host != null)) YoldaStyle.coverBackdrop(host, true);
	};

	/** Ekrandaki sayfa tam ekran harita mı (Google'ın sayfası kendi kutusunda durur: onun arama satırı ve düğmeleri var). */
	public static boolean wide(MainActivityDelegate a) {
		return (a.getActiveFragment() instanceof NavFragment f) && f.isAdded() && !f.google();
	}

	/** Navigasyon sayfası açık: parçaları ortak camın içinde değil, sütunun camlarıyla aynı çizgilerde kendi camlarında. */
	public static boolean here(MainActivityDelegate a) {
		return a.getActiveFragment() instanceof NavFragment;
	}

	/** Harita şu an kapların dışına yayılmış mı (ekranın kökü onu kesmesin). */
	public static boolean spreads(MainActivityDelegate a) {
		return (a.getActiveFragment() instanceof NavFragment f) && f.wideOn;
	}

	/** Google Haritalar'dan gelen tarif bu sayfanın kendi kartında mı yazıyor (üstteki yol şeridi gerekmez). */
	public static boolean tellsMaps(MainActivityDelegate a) {
		return (a.getActiveFragment() instanceof NavFragment f) && f.isAdded() && f.live && (f.mode == Mode.MIRROR);
	}

	/** Haritayı kapların dışına taşır ya da içine alır. */
	private void wide(boolean on) {
		if (wideOn == on) return;
		if (on) {
			host = getActivityDelegate().findViewById(R.id.main_activity);
			if (host == null) return;
			for (View v = root; v.getParent() instanceof ViewGroup g; v = g) {
				opened.add(new Object[]{g, g.getClipChildren(), g.getClipToPadding()});
				g.setClipChildren(false);
				g.setClipToPadding(false);
				if (g == host) break;
			}
		} else {
			for (Object[] o : opened) {
				((ViewGroup) o[0]).setClipChildren((boolean) o[1]);
				((ViewGroup) o[0]).setClipToPadding((boolean) o[2]);
			}
			opened.clear();
		}
		wideOn = on;
		root.removeCallbacks(coverUp);
		if (on) root.postDelayed(coverUp, 900); // önce manzaranın üstüne yayılır
		else if (host != null) YoldaStyle.coverBackdrop(host, false);
		if (!isAdded()) return;
		MainActivityDelegate a = getActivityDelegate();
		if (!on) me.aap.fermata.ui.view.YoldaIdleClock.clipHost(a);
		if (a.getYoldaRail() != null) a.getYoldaRail().setOnMap(on);
		if (a.getYoldaPageBarView() != null) a.getYoldaPageBarView().setOnMap(on);
		if (live) { // Yolda / Google geçişi: sayfanın camı da değişir
			if (a.getBody() != null) a.getBody().pane();
			a.applyYoldaRail();
		}
		spread();
	}

	/** Haritanın kenarları ekranın kenarına: alan yer değiştirdikçe yeniden ölçülür. */
	private void spread() {
		if ((map == null) || !(map.getLayoutParams() instanceof FrameLayout.LayoutParams lp)) return;
		int l = 0, t = 0, r = 0, b = 0;
		if (wideOn && (host != null)) {
			int x = 0, y = 0;
			for (View v = root; v != host; v = (View) v.getParent()) {
				x += v.getLeft();
				y += v.getTop();
				if (!(v.getParent() instanceof View)) return; // sayfa kaldırılıyor
			}
			l = Math.max(0, x);
			t = Math.max(0, y);
			r = Math.max(0, host.getWidth() - x - root.getWidth());
			b = Math.max(0, host.getHeight() - y - root.getHeight());
		}
		map.setBleed(l, t, r, b);
		if ((cards != null) && (cards.getLayoutParams() instanceof FrameLayout.LayoutParams cl) && (cl.rightMargin != -r)) { // kayan kartlar ekranın kenarına dek
			cl.rightMargin = -r;
			cards.setLayoutParams(cl);
			cards.setPadding(cards.getPaddingLeft(), 0, edge() + r, 0);
		}
		if ((lp.leftMargin == -l) && (lp.topMargin == -t) && (lp.rightMargin == -r) && (lp.bottomMargin == -b)) return;
		lp.setMargins(-l, -t, -r, -b);
		map.setLayoutParams(lp);
	}

	/** Sayfadan çıkılıyor: haritanın son görüntüsü ana sayfanın arkasında kısa sürede solar. */
	private void fadeAway() {
		if (!wideOn || (map == null) || !isResumed() || me.aap.fermata.ui.view.YoldaMotion.still()
				|| !(host instanceof androidx.constraintlayout.widget.ConstraintLayout h)) return;
		android.graphics.Bitmap b = map.shot(.35f);
		if (b == null) return;
		ImageView v = new ImageView(h.getContext());
		v.setImageBitmap(b);
		v.setScaleType(ImageView.ScaleType.FIT_XY);
		v.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
		androidx.constraintlayout.widget.ConstraintLayout.LayoutParams lp = new androidx.constraintlayout.widget.ConstraintLayout.LayoutParams(0, 0);
		lp.startToStart = lp.endToEnd = lp.topToTop = lp.bottomToBottom = androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.PARENT_ID;
		h.addView(v, 0, lp);
		v.animate().alpha(0f).setDuration(320).withEndAction(() -> h.removeView(v)).start();
		h.postDelayed(() -> { // hareket kesilse de resim kalmasın
			if (v.getParent() == h) h.removeView(v);
		}, 700);
	}

	// ---- kurulum ----

	private void build() {
		if (!live || !isAdded() || (getContext() == null) || (root == null) || (root.getWidth() <= 0)) return;
		Context ctx = requireContext();
		if (input != null) typed = input.getText().toString();
		builtW = root.getWidth();
		root.removeAllViews();
		map = new YoldaMap(ctx, new YoldaMap.Events() {
			@Override
			public void onUserMove() {
				moved();
			}

			@Override
			public void onSpot(YoldaNearby.Spot s) {
				if (along) alongPick(s);
				else pick(s);
			}

			private boolean stops() {
				return (mode == Mode.PREVIEW) || ((mode == Mode.DRIVE) && !YoldaGuide.following());
			}

			@Override
			public void onHold(double lat, double lon) {
				if ((mode == Mode.EXPLORE) || (mode == Mode.LIST)) held(lat, lon);
				else if (picking || stops()) pickAt("Seçilen yer", lat, lon, true);
			}

			@Override
			public void onPlace(String name, double lat, double lon) {
				if ((mode == Mode.EXPLORE) || (mode == Mode.LIST)) tapped(new YoldaNearby.Spot(name, lat, lon, 0, ""));
				else if (picking) pickAt(name, lat, lon, false);
			}

			@Override
			public void onMark(YoldaMap.Mark k) {
				if ((mode == Mode.EXPLORE) || (mode == Mode.LIST)) go(k.dest(), k.name(), false);
				else if (picking) pickAt(k.name(), k.lat(), k.lon(), false);
			}

			@Override
			public void onRoute(YoldaRoute.Plan p) {
				if ((mode == Mode.PREVIEW) && (plans != null) && plans.contains(p)) choose(plans.indexOf(p));
			}

			@Override
			public void onSign(String about) {
				signForTest = about; // yazı işaretin yanında, haritada çizilir
				if (map != null) map.announceForAccessibility(about);
			}
		});
		map.setTag(YoldaStyle.DRIVE_MAP);
		root.addView(map, new FrameLayout.LayoutParams(-1, -1, Gravity.TOP | Gravity.LEFT));
		if ((web != null) && (web.getParent() instanceof ViewGroup g)) g.removeView(web); // ekran döndü: aynı sayfa sürer
		over = new FrameLayout(ctx);
		root.addView(over, new FrameLayout.LayoutParams(-1, -1));
		map.setCover(over);
		double[] me = YoldaGuide.me();
		map.setAccuracy(YoldaGuide.accuracy());
		if (me != null) map.setMe(me[0], me[1], me[2]);
		if (YoldaGuide.active()) mode = Mode.DRIVE;
		else if (mirrors() && (mode != Mode.PREVIEW) && (mode != Mode.LIST)) mode = Mode.MIRROR;
		else if ((mode == Mode.DRIVE) || (mode == Mode.MIRROR)) mode = Mode.EXPLORE;
		if (entering && !google()) map.rise();
		show(mode);
		entering = false;
		takePending();
	}

	private boolean wide() {
		return (root.getWidth() > root.getHeight()) && (root.getWidth() >= dp(480));
	}

	/**
	 * Sol sütunlu düzende sayfanın parçaları sütunun camlarıyla aynı çizgilerde (kullanıcı isteği 28 Ara): üst satır saatle,
	 * alt satır Merhaba Yolda ile aynı boyda ve hizada, aradakiler ortadaki camın üst ve alt çizgisinde; kenar boşlukları ana
	 * sayfadaki gibi. Dar ekranda sütun yok: eski ölçüler.
	 */
	private boolean grid() {
		return YoldaStyle.v5Wanted(requireContext());
	}

	/** Sayfanın yan payı; sütunlu düzende kapların kendi payı yeter. */
	private int edge() {
		return grid() ? 0 : dp(12);
	}

	private int gap() {
		return dp(grid() ? YoldaStyle.GAP : 8);
	}

	/** Üst satırın boyu (saat camı) ve alt satırın boyu (Merhaba Yolda). */
	private int topH(int other) {
		return dp(grid() ? YoldaRail.CLOCK_DP : other);
	}

	private int lowH(int other) {
		return dp(grid() ? YoldaRail.STRIP_DP : other);
	}

	/** Sağdaki düğmelerin arası: ikincisi ortadaki camın üst çizgisine gelir. */
	private int step() {
		return grid() ? (second() - header() - dp(YoldaRail.CLOCK_DP)) : dp(8);
	}

	/** Üst satırın altındaki çizgi: sütunun ortadaki camı buradan başlar. */
	private int second() {
		return grid() ? (dp(YoldaStyle.TITLE_ROW + YoldaStyle.GAP) + callRoom()) : (header() + dp(64));
	}

	/**
	 * Küçültülmüş arama şeridi üst satırdayken sayfanın parçaları onun altından başlar (kullanıcı 29 Ara: şerit dönüş
	 * kartının üstüne biniyordu): sütunlu düzende ilk kart ortadaki camın üst çizgisine iner.
	 */
	private int callRoom() {
		if (!isAdded()) return 0;
		MainActivityDelegate a = getActivityDelegate();
		if ((a == null) || !me.aap.fermata.ui.view.YoldaCallScreen.stripShown(a) || (callGap() != null)) return 0; // sol sütunda ya da boş yerde: hiçbir şey kaymaz
		return grid() ? (dp(YoldaStyle.TITLE_ROW + YoldaStyle.GAP) - dp((YoldaStyle.TITLE_ROW - YoldaRail.CLOCK_DP) / 2)) : Math.max(0, dp(56) - underHead(a));
	}

	/** Dönüş kartının eni. */
	private int turnW() {
		int w = root.getWidth() - edge() * 2 - dp(12);
		boolean drive = mode == Mode.DRIVE; // sürerken sağ üstte radar mesafesi durur, düğmeler altta
		return wide() ? Math.min(dp(380), w - ((drive && along) ? panelW() : dp(drive ? 116 : 52))) : drive ? (w + dp(12)) : (w - dp(52));
	}

	/**
	 * Tarif sürerken dönüş kartı ile sağdaki düğmelerin arasında arama kapsülüne yer varsa: {soldan, sağdan, üstten uzaklık},
	 * gövdeye göre px. Yoksa null.
	 */
	@Nullable
	private int[] callGap() {
		if ((root == null) || (root.getWidth() == 0) || !wide() || along || picking || ((mode != Mode.DRIVE) && (mode != Mode.MIRROR))) return null;
		View body = getActivityDelegate().findViewById(R.id.body_layout);
		if (body == null) return null;
		int[] x = new int[2], y = new int[2];
		body.getLocationInWindow(x);
		root.getLocationInWindow(y);
		int g = dp(8), l = y[0] - x[0] + edge() + turnW() + g, r = x[0] + body.getWidth() - y[0] - root.getWidth() + edge() + dp((mode == Mode.DRIVE) ? 118 : grid() ? YoldaRail.CLOCK_DP : 52) + g;
		if (body.getWidth() - l - r < dp(236)) return null; // ad ve düğmeler sığmaz: kart kapsülün altına iner
		return new int[]{l, r, y[1] - x[1] + dp(grid() ? (YoldaStyle.TITLE_ROW - YoldaRail.CLOCK_DP) / 2 : 16)};
	}

	@Nullable
	public static int[] callGap(MainActivityDelegate a) {
		return ((a.getActiveFragment() instanceof NavFragment f) && f.isAdded() && f.live) ? f.callGap() : null;
	}

	/** Parçalar dizilirken arama kapsülü için bırakılan yer. */
	private int roomed;

	/** Sayfa ekranın tepesinden ne kadar aşağıda başlıyor (dik telefonda üstte başlık var, şerit onu örter; haritada yer açmaya gerek kalmaz). */
	private int underHead(MainActivityDelegate a) {
		View body = a.findViewById(R.id.body_layout);
		if ((body == null) || (root == null)) return 0;
		int[] x = new int[2], y = new int[2];
		body.getLocationInWindow(x);
		root.getLocationInWindow(y);
		return Math.max(0, y[1] - x[1]);
	}

	/** Arama şeridi geldi ya da gitti: parçalar yeniden dizilir. */
	public static void callChanged(MainActivityDelegate a) {
		if (!(a.getActiveFragment() instanceof NavFragment f) || !f.isAdded() || !f.live || (f.map == null)) return;
		if ((f.input != null) && f.input.hasFocus()) return; // yazarken klavye kapanmasın
		if (f.roomed != f.callRoom()) f.show(f.mode);
	}

	/** Altta yüzen düğmeler (dikey telefon) varken onların üstü. */
	private int footer() {
		if (grid()) return 0;
		return dp((YoldaStyle.v5(requireContext()) || YoldaStyle.pageBar(requireContext())) ? 12 : (YoldaStyle.VOICE_BOTTOM_DP + YoldaStyle.VOICE_DP + 12));
	}

	private int header() {
		return dp(grid() ? (YoldaStyle.TITLE_ROW - YoldaRail.CLOCK_DP) / 2 : 16) + callRoom();
	}

	private void show(Mode m) {
		if ((over == null) || (map == null)) return;
		Context ctx = requireContext();
		mode = m;
		offline = savedOn = false;
		if (m == Mode.EXPLORE) naming = null;
		map.setRings(null, false, 0, 0, 0, 0);
		roomed = callRoom();
		if (m != Mode.EXPLORE) saving = null;
		if ((m != Mode.DRIVE) && (m != Mode.PREVIEW)) {
			if (along) typed = "";
			along = picking = false;
		}
		map.setPicking(picking);
		speedPill = null;
		stopBody = null;
		stopList = null;
		stopTiles = null;
		over.removeAllViews();
		input = null;
		sugBox = null;
		cards = null;
		panel = null;
		turnIcon = null;
		restBar = null;
		shownStep = null;
		root.removeCallbacks(follow);
		root.setKeepScreenOn((m == Mode.DRIVE) || (m == Mode.MIRROR));
		if (own(ctx)) dropWeb();
		if (swapX >= 0) swap(); // Yolda / Google: daire hapın basılan yanından açılır
		else {
			map.setVisibility(google() ? View.INVISIBLE : View.VISIBLE);
			wide(!google());
		}
		map.setTraffic((m == Mode.EXPLORE) || (m == Mode.PREVIEW) || (m == Mode.MIRROR) || (m == Mode.DRIVE));
		switch (m) {
			case EXPLORE -> explore(ctx);
			case LIST -> {
				panel(ctx);
				fillSpots();
			}
			case PREVIEW -> {
				if (picking) pickBar(ctx);
				else panel(ctx);
				refreshPreview();
				route();
			}
			case DRIVE -> {
				drive(ctx);
				if (picking) {
					pickBar(ctx);
					int g = dp(44);
					map.rest(g, wide() ? dp(84) : (header() + dp(150)), wide() ? (panelW() + g) : g, wide() ? (footer() + dp(80)) : (footer() + dp(190)));
				} else if (along) {
					panel(ctx);
					fillAlong();
				}
			}
			case MIRROR -> mirror(ctx);
		}
		addSpeed(ctx);
		spread();
		me.aap.fermata.ui.view.YoldaCallScreen.moved(getActivityDelegate());
		me.aap.fermata.ui.view.YoldaNavStrip.sync(getActivityDelegate()); // tarif bu sayfada yazınca üstteki şerit kalkar
		if (!YoldaMotion.motionOn()) return;
		for (int i = 0; i < over.getChildCount(); i++) { // parçalar ardı ardına yerine süzülür
			View v = over.getChildAt(i);
			if (v == web) continue;
			boolean top = (((FrameLayout.LayoutParams) v.getLayoutParams()).gravity & Gravity.BOTTOM) != Gravity.BOTTOM;
			v.setAlpha(0);
			v.setTranslationY(dp(top ? -14 : 18));
			v.animate().alpha(1).translationY(0).setStartDelay(40L * i + (entering ? 380 : 0)) // açılışta önce harita.setDuration(320)
					.setInterpolator(new android.view.animation.DecelerateInterpolator(1.8f)).start();
		}
	}

	/** Hız ve sınır: sol sütun yokken (tam ekran, dikey telefon) haritanın üstünde. */
	@Nullable
	private me.aap.fermata.ui.view.YoldaMapSpeed speedPill;
	/** Test: {hız, sınır, tahmin mi}. */
	@VisibleForTesting
	@Nullable
	static int[] speedForTest;
	/** Test: {ortalama hız, denetimin sınırı}. */
	@VisibleForTesting
	@Nullable
	static int[] avgForTest;

	/** Sürüşte alttaki düğmelerin boyu (dp): genişte varış çubuğuyla aynı satırda, onun boyunda. */
	private int sideSize() {
		return wide() ? (grid() ? YoldaRail.STRIP_DP : 56) : (grid() ? YoldaRail.CLOCK_DP : 52);
	}

	/** Alttaki sıraya düğme ekler. */
	private ImageView sideAdd(Context ctx, LinearLayout side, @DrawableRes int icon, String desc, View.OnClickListener click) {
		ImageView b = round(ctx, icon, desc, sideSize(), click);
		if (side.getChildCount() > 0) ((LinearLayout.LayoutParams) b.getLayoutParams()).leftMargin = dp(8);
		side.addView(b);
		return b;
	}

	private void addSpeed(Context ctx) {
		if (google() || ((mode != Mode.EXPLORE) && (mode != Mode.DRIVE) && (mode != Mode.MIRROR))) return;
		speedPill = new me.aap.fermata.ui.view.YoldaMapSpeed(ctx);
		speedPill.setTag("harita_hizi");
		glass(speedPill, 30);
		int m = edge(), up = footer() + (grid() ? (lowH(0) + gap()) : dp((mode == Mode.EXPLORE) ? 80 : 68));
		if ((mode == Mode.DRIVE) && !wide()) up += dp(sideSize()) + gap(); // dar ekranda düğmeler varış çubuğunun üstünde: hız onların üstünde
		over.addView(speedPill, at(-2, -2, Gravity.BOTTOM | Gravity.START, m, 0, m, up));
		fillSpeed();
	}

	private void fillSpeed() {
		me.aap.fermata.ui.view.YoldaMapSpeed v = speedPill;
		if ((v == null) || !live || !isAdded()) return;
		View rail = getActivityDelegate().getYoldaRail();
		boolean railOn = (rail != null) && (rail.getVisibility() == View.VISIBLE) && rail.isAttachedToWindow();
		int[] t = speedForTest;
		int lim = (t != null) ? t[1] : (YoldaRadar.hasFix() ? YoldaRadar.limit : 0), spd = (t != null) ? t[0] : YoldaRadar.hasFix() ? YoldaRadar.speed : YoldaGuide.kmh();
		boolean guess = (t != null) ? (t[2] > 0) : YoldaRadar.limitEstimated;
		v.set(spd, lim, guess, (lim > 0) && (spd >= 0) && !guess && YoldaRadarCore.overSpeed(spd, lim));
		int[] at = avgForTest;
		boolean zone = (at != null) || (YoldaRadar.avg.isActive() && YoldaRadar.feature(v.getContext(), "avg"));
		int av = (at != null) ? at[0] : YoldaRadar.avg.average(), al = (at != null) ? at[1] : (YoldaRadar.avg.limit() > 0) ? YoldaRadar.avg.limit() : lim;
		v.average(zone ? av : -2, zone && YoldaRadarCore.overSpeed(av, al));
		boolean busy = whole || (along && !wide()) || ((mode == Mode.DRIVE) && (shownOffer != null) && wide())
				|| ((mode == Mode.EXPLORE) && (sugBox != null) && (sugBox.getVisibility() == View.VISIBLE));
		v.setVisibility((railOn || busy || ((spd < 0) && (lim <= 0))) ? View.GONE : View.VISIBLE);
	}

	/** Haritanın üstündeki cam: arkası harita olduğu için koyu ve neredeyse dolu. */
	private void glass(View v, float radiusDp) {
		GradientDrawable g = new GradientDrawable();
		g.setCornerRadius(dp(radiusDp));
		g.setColor(YoldaMap.glass(v.getContext()));
		if (!YoldaGlass.liquid(v.getContext())) g.setStroke(Math.max(1, dp(1)), 0x33FFFFFF);
		YoldaGlass.paint(v, g);
	}

	private ImageView round(Context ctx, @DrawableRes int icon, String desc, View.OnClickListener click) {
		return round(ctx, icon, desc, grid() ? YoldaRail.CLOCK_DP : 52, click);
	}

	private ImageView round(Context ctx, @DrawableRes int icon, String desc, int size, View.OnClickListener click) {
		ImageView b = YoldaKit.round(ctx, icon, desc, YoldaKit.Kind.GHOST, size, click);
		glass(b, 26);
		return b;
	}

	private static FrameLayout.LayoutParams at(int w, int h, int gravity, int l, int t, int r, int b) {
		FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(w, h, gravity);
		lp.setMargins(l, t, r, b);
		return lp;
	}

	/** İçeride kapanacak bir basamak var (yol, liste, adres girişi): Geri sayfadan çıkmaz. */
	public boolean nested() {
		return (mode == Mode.PREVIEW) || (mode == Mode.LIST) || along || picking || (saving != null);
	}

	private void close() {
		seq++;
		plans = null;
		spots = null;
		kind = null;
		waiting = false;
		along = picking = stepping = leaving = false;
		naming = null;
		via = new ArrayList<>();
		if (map == null) return;
		if (!YoldaMapsNav.active()) YoldaRouteWeather.clear();
		map.setRoute(null, null, 0, 0, 0, 0);
		map.setSpots(new ArrayList<>(), null, 0, 0, 0, 0);
		show(Mode.EXPLORE);
		map.center(true);
	}

	// ---- keşif ----

	/** Google (ya da Waze) seçili ve keşifteyiz: haritanın yerinde onların sayfası. */
	private boolean google() {
		return (mode == Mode.EXPLORE) && (getContext() != null) && !own(requireContext());
	}

	@Nullable
	private YoldaGoogleMap web;
	/** Google sayfasında yolu gösterilen hedef; yoksa boş. */
	private String webTarget = "";
	/** Sayfadan çıkıp dönünce kaldığı yer. */
	private static String webUrl = "";
	private static String webDest = "";

	private void dropWeb() {
		if (web == null) return;
		webUrl = web.url();
		webDest = webTarget;
		if (web.getParent() instanceof ViewGroup g) g.removeView(web);
		web.destroy();
		web = null;
	}

	private void loadWeb(String url) {
		if (web != null) web.load(url);
		if (startPill != null) startPill.setVisibility(webTarget.isEmpty() ? View.GONE : View.VISIBLE);
		placeWeb();
	}

	@Nullable
	private TextView startPill;

	/** Google sayfasının yeri: üstteki satır(lar)ın altı; hedef varken "Başlat" düğmesinin üstü. */
	private void placeWeb() {
		if ((web == null) || !(web.getLayoutParams() instanceof FrameLayout.LayoutParams lp)) return;
		int b = footer() + (webTarget.isEmpty() ? 0 : (lowH(52) + gap()));
		if (lp.bottomMargin == b) return;
		lp.bottomMargin = b;
		web.setLayoutParams(lp);
	}

	private void googlePane(Context ctx, int top) {
		int m = edge(), bot = footer();
		boolean fresh = web == null;
		if (fresh) web = new YoldaGoogleMap(ctx, dp(24), () -> {
			if (!webTarget.isEmpty() && isAdded()) navigateTo(requireContext(), webTarget, false);
		});
		else if (web.getParent() instanceof ViewGroup g) g.removeView(web);
		over.addView(web, 0, at(-1, -1, Gravity.TOP, m, top, m, bot));
		startPill = YoldaKit.pill(ctx, (waze(ctx) ? "Waze" : "Google Haritalar") + "'da başlat", YoldaKit.Kind.PRIMARY, R.drawable.yi_nav,
				v -> navigateTo(ctx, webTarget, false));
		over.addView(startPill, at(wide() ? dp(320) : -1, lowH(52), Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, m, 0, m, bot));
		if (fresh) {
			webTarget = webDest;
			loadWeb(webUrl.isEmpty() ? YoldaGoogleMap.trafficUrl(YoldaGuide.me(), waze(ctx)) : webUrl);
		} else {
			startPill.setVisibility(webTarget.isEmpty() ? View.GONE : View.VISIBLE);
			placeWeb();
		}
	}

	/** Hedefe giden yolu Google sayfasında göster. Waze'in sayfası yol çizmez: doğrudan uygulaması başlar. */
	private void webGo(Context ctx, String dest) {
		if (waze(ctx)) {
			navigateTo(ctx, dest, false);
			return;
		}
		webTarget = dest;
		loadWeb(YoldaTraffic.mapsUrl(dest));
		// araçta Google seçiliyken hedef seçilince yol Android Auto'nun haritasında başlar
		if (getActivityDelegate().isCarActivityNotMirror() && !inAppMap(ctx)) openReal(ctx, dest);
	}

	/** Yolda / Google geçişinin başladığı nokta (kartların alanında, px); -1: geçiş yok. */
	private float swapX = -1, swapY;

	private void swap() {
		float x = swapX, y = swapY;
		swapX = -1;
		map.setVisibility(View.VISIBLE);
		if (!google()) {
			wide(true);
			map.open(x, y);
			return;
		}
		root.post(() -> { // Google'ın sayfası yerleşince haritanın üstüne açılır
			if (!live || !google() || (web == null) || !web.isAttachedToWindow() || (web.getWidth() == 0)) return;
			float cx = x - web.getLeft(), cy = y - web.getTop();
			android.animation.Animator an = android.view.ViewAnimationUtils.createCircularReveal(web, Math.round(cx), Math.round(cy), 0,
					(float) Math.hypot(Math.max(cx, web.getWidth() - cx), Math.max(cy, web.getHeight() - cy)));
			an.setDuration(480);
			an.setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator());
			an.start();
		});
		root.postDelayed(() -> {
			if (!live || !google() || (map == null)) return;
			map.setVisibility(View.INVISIBLE);
			wide(false);
		}, 540);
	}

	private void switched() {
		if (!live || !isAdded()) return;
		if (!me.aap.fermata.ui.view.YoldaMotion.still() && (mapPill != null) && (mapPill.getWidth() > 0)) {
			swapX = mapPill.getLeft() + mapPill.getWidth() * (own(requireContext()) ? .25f : .75f);
			swapY = mapPill.getTop() + mapPill.getHeight() / 2f;
		}
		if (own(requireContext())) dropWeb();
		webUrl = webDest = webTarget = ""; // öteki harita bulunulan yerden başlar
		show(Mode.EXPLORE);
	}

	/** Ev, İş ve park edilen araç haritada. Yazıyla kayıtlı adresin yeri bir kez aranır, sonra saklanır. */
	private void marks(Context ctx) {
		List<YoldaMap.Mark> l = new ArrayList<>();
		for (int i = 0; i < 2; i++) {
			String key = (i == 0) ? "nav_home" : "nav_work", dest = savedPlace(ctx, key);
			if (dest == null) continue;
			double[] at = YoldaRouteRadars.parseLatLon(dest);
			if (at == null) {
				at = YoldaPlaces.known(ctx, dest);
				if (at == null) locate(ctx.getApplicationContext(), key, dest);
			}
			if (at != null) l.add(mark(ctx, (i == 0) ? "Ev" : "İş", dest, at, (i == 0) ? R.drawable.yi_home_fill : R.drawable.yi_work, (i == 0) ? 0xFF1A73E8 : 0xFF7C5CD6));
		}
		for (YoldaSaved.Place s : YoldaSaved.list(ctx)) {
			double[] at = YoldaPlaces.known(ctx, s.dest());
			if (at == null) locate(ctx.getApplicationContext(), "nav_saved", s.dest());
			else l.add(mark(ctx, s.name(), s.dest(), at, R.drawable.yi_star, 0xFFE8930C));
		}
		double[] p = YoldaRadar.park(ctx);
		if (p != null) l.add(mark(ctx, "Aracım", String.format(Locale.ROOT, "%.6f,%.6f", p[0], p[1]), p, R.drawable.yi_parking, 0xFF0F9D58));
		map.setMarks(l);
	}

	private static YoldaMap.Mark mark(Context ctx, String name, String dest, double[] at, int icon, int color) {
		return new YoldaMap.Mark(name, dest, at[0], at[1], java.util.Objects.requireNonNull(ctx.getDrawable(icon)).mutate(), color);
	}

	/** Bu oturumda aranan adresler: bulunamayan her açılışta yeniden sorulmasın. */
	private static final java.util.Set<String> asked = java.util.concurrent.ConcurrentHashMap.newKeySet();

	private void locate(Context app, String key, String dest) {
		if (!asked.add(key + dest)) return;
		double[] me = YoldaGuide.me();
		java.lang.ref.WeakReference<NavFragment> self = new java.lang.ref.WeakReference<>(this);
		App.get().getExecutor().submit(() -> {
			double[] at = null;
			try {
				at = YoldaNearby.geocode(dest, (me == null) ? Double.NaN : me[0], (me == null) ? Double.NaN : me[1]);
			} catch (Exception ex) { // iğne ek bilgi: ağ yoksa bir dahaki açılışta
				asked.remove(key + dest);
			}
			if (at == null) return;
			App.get().getHandler().post(() -> {
				NavFragment f = self.get();
				if ((f != null) && f.isAdded() && (f.map != null)) f.marks(f.requireContext());
			});
		});
	}

	private void explore(Context ctx) {
		marks(ctx);
		int m = edge(), top = header(), bot = footer(), w = root.getWidth(), g8 = gap(), pw = dp(164), hs = topH(56), hb = topH(52), low = lowH(68);
		boolean wide = wide(), goog = !own(ctx);
		// geniş ekranda harita seçimi aramanın yanında, dar ekranda altında
		int free = w - m * 2 - g8 - hb;
		boolean beside = wide && (free - g8 - pw >= dp(230));
		int sw = beside ? (grid() ? (free - g8 - pw) : Math.min(dp(460), free - g8 - pw)) : (wide && !grid()) ? Math.min(dp(460), free) : free;
		int places = (goog && beside && (free - pw - g8 - 2 * (hb + g8) >= dp(230))) ? 2 : 0; // kartlar yok: Ev ve İş üst satırda
		if (places > 0) sw = Math.min(sw, free - pw - g8 - 2 * (hb + g8));
		int under = second() - (grid() ? 0 : dp(8) - g8); // arama satırının altı
		if (goog) googlePane(ctx, under + (beside ? 0 : (hb + g8)));
		mapPill = mapSwitch(ctx, () -> webTarget.isEmpty() ? null : webTarget, this::switched);
		capsule(ctx, (LinearLayout) mapPill, hb);
		over.addView(mapPill, at(pw, hb, Gravity.TOP | Gravity.START, beside ? (m + sw + g8) : m, beside ? (top + (hs - hb) / 2) : under, 0, 0));
		for (int i = 0; i < places; i++) {
			String key = (i == 0) ? "nav_home" : "nav_work", name = (i == 0) ? "Ev" : "İş";
			over.addView(round(ctx, (i == 0) ? R.drawable.yi_home_fill : R.drawable.yi_work, name + ": yol tarifi", v -> {
				String to = savedPlace(ctx, key);
				if (to == null) setPlace(ctx, key, name);
				else go(to, name, false);
			}), at(hb, hb, Gravity.TOP | Gravity.START, m + sw + g8 * 2 + pw + i * (hb + g8), top + (hs - hb) / 2, 0, 0));
		}
		over.addView(searchBox(ctx), at(sw, hs, Gravity.TOP | Gravity.START, m, top, 0, 0));
		over.addView(round(ctx, R.drawable.yi_settings, "Navigasyon seçenekleri", v -> options()),
				at(hb, hb, Gravity.TOP | Gravity.END, 0, top + (hs - hb) / 2, m, 0));
		if (goog) {
			addSuggestions(ctx, at(Math.max(sw, dp(300)), -2, Gravity.TOP | Gravity.START, m, under, 0, m));
			restoreTyped();
			return;
		}
		cards = cards(ctx, wide);
		over.addView(cards, at(-1, low, Gravity.BOTTOM, 0, 0, 0, bot));
		LinearLayout side = YoldaKit.vbox(ctx);
		// üstteki ayar düğmesine değmeden sığan en büyük boy (yatay telefonda "+" ayar düğmesine yapışıktı)
		int roomH = grid() ? (root.getHeight() - second() - low - g8) : (root.getHeight() - top - dp(54 + 10) - bot - dp(68 + 26));
		int bs = grid() ? YoldaRail.CLOCK_DP : (roomH >= dp(52 * 3 + 16)) ? 52 : 48, bg = grid() ? step() : dp((bs == 52) ? 8 : 6);
		if (roomH >= dp(48 * 3 + 12)) {
			side.addView(round(ctx, R.drawable.yi_add, "Yakınlaş", bs, v -> zoom(1)));
			side.addView(round(ctx, R.drawable.yi_minus, "Uzaklaş", bs, v -> zoom(-1)));
			((LinearLayout.LayoutParams) side.getChildAt(1).getLayoutParams()).topMargin = bg;
		}
		recenter = round(ctx, R.drawable.yi_locate, "Bulunduğum yer", (side.getChildCount() > 0) ? bs : 52, v -> {
			if (map != null) map.center(true);
			if (YoldaGuide.me() == null) me.aap.fermata.ui.view.YoldaStyle.toast(ctx, YoldaRadar.hasPermission(ctx) ? "Konum bekleniyor" : "Konum izni kapalı: Radar sayfasından aç");
		});
		if (grid()) { // yakınlaştırma ortadaki camın üst çizgisinden, konum düğmesi alt çizgisinden
			if (side.getChildCount() > 0) over.addView(side, at(-2, -2, Gravity.TOP | Gravity.END, 0, second(), 0, 0));
			over.addView(recenter, at(dp(bs), dp(bs), Gravity.BOTTOM | Gravity.END, 0, 0, 0, low + g8));
		} else {
			if (side.getChildCount() > 0) ((LinearLayout.LayoutParams) recenter.getLayoutParams()).topMargin = bg;
			side.addView(recenter);
			over.addView(side, at(-2, -2, Gravity.BOTTOM | Gravity.END, 0, 0, m, bot + dp(68 + 26)));
		}
		addSuggestions(ctx, at(sw, -2, Gravity.TOP | Gravity.START, m, under, 0, m));
		if (map != null) map.setCredit(grid() ? (dp(bs - 12) + g8) : 0, bot + low); // sütunluda konum düğmesinin solunda
		restoreTyped();
	}

	@Nullable
	private View mapPill;

	/** Harita seçimi, yanındaki arama kutusu ve düğmelerle aynı camdan kapsül; dokunma alanı kapsülün tamamı. */
	private void capsule(Context ctx, LinearLayout l, int h) {
		glass(l, 28);
		l.setPadding(0, 0, 0, 0);
		for (int i = 0; i < l.getChildCount(); i++) {
			View v = l.getChildAt(i);
			LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) v.getLayoutParams();
			lp.height = h;
			lp.leftMargin = 0;
			v.setLayoutParams(lp);
			if (v.getBackground() == null) continue;
			int pl = v.getPaddingLeft(), pr = v.getPaddingRight();
			v.setBackground(new android.graphics.drawable.InsetDrawable(YoldaKit.primaryFill(ctx, 24), dp(4)));
			v.setPadding(pl, 0, pr, 0);
		}
	}

	private void restoreTyped() {
		if (!typed.isEmpty() && (input != null)) {
			input.setText(typed);
			input.setSelection(typed.length());
		}
	}

	private void zoom(int by) {
		if (map != null) map.zoom(by);
	}

	private View searchBox(Context ctx) {
		return searchBox(ctx, false);
	}

	/** {@code stop}: durak panelindeki dar kutu. */
	private View searchBox(Context ctx, boolean stop) {
		LinearLayout s = YoldaKit.hbox(ctx);
		s.setPadding(dp(stop ? 14 : 18), 0, dp(stop ? 2 : 6), 0);
		if (stop) {
			GradientDrawable g = new GradientDrawable();
			g.setCornerRadius(dp(26));
			g.setColor(0x24FFFFFF);
			s.setBackground(g);
		} else glass(s, 28);
		s.addView(icon(ctx, stop ? R.drawable.yi_add_location : (saving == null) ? R.drawable.yi_search : "nav_home".equals(saving[0]) ? R.drawable.yi_home_fill : NavOffline.KEY.equals(saving[0]) ? R.drawable.yi_download : R.drawable.yi_work,
				0xE6FFFFFF), new LinearLayout.LayoutParams(dp(24), dp(24)));
		EditText e = getActivityDelegate().createEditText(ctx);
		input = e;
		e.setSingleLine();
		e.setHint(stop ? "Durak ara" : (saving == null) ? "Nereye gidelim?" : placeHint(saving[1]));
		e.setTextSize(stop ? 17 : 18);
		e.setTextColor(0xFFFFFFFF);
		e.setHintTextColor(0xCCFFFFFF);
		e.setBackground(null);
		e.setImeOptions(EditorInfo.IME_ACTION_GO | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
		e.setPadding(dp(stop ? 8 : 12), 0, dp(stop ? 6 : 12), 0);
		e.setOnEditorActionListener((v, act, ev) -> {
			boolean go = (act == EditorInfo.IME_ACTION_GO) || ((ev != null) && (ev.getKeyCode() == KeyEvent.KEYCODE_ENTER));
			if (go) typedGo();
			return go;
		});
		s.addView(e, new LinearLayout.LayoutParams(0, -1, 1f));
		ImageView go = YoldaKit.round(ctx, stop ? R.drawable.yi_check : (saving == null) ? R.drawable.yi_nav : R.drawable.yi_check, stop ? "Bu yeri durak yap" : (saving == null) ? "Yol tarifi" : NavOffline.KEY.equals(saving[0]) ? "Bu yeri seç" : "Adresi kaydet",
				YoldaKit.Kind.PRIMARY, 48, v -> typedGo());
		go.setVisibility(View.GONE);
		s.addView(go);
		if (saving != null) s.addView(YoldaKit.round(ctx, R.drawable.yi_close, "Vazgeç", YoldaKit.Kind.GHOST, 48, v -> {
			hideKeyboard();
			savingEnd();
		}));
		e.setOnFocusChangeListener((v, on) -> {
			if (stop) lift(on);
			else if (on && (e.length() < 2)) suggest(ctx, "");
		});
		e.addTextChangedListener(new android.text.TextWatcher() {
			@Override
			public void beforeTextChanged(CharSequence c, int st, int n, int a) {
			}

			@Override
			public void onTextChanged(CharSequence c, int st, int b, int n) {
			}

			@Override
			public void afterTextChanged(android.text.Editable c) {
				go.setVisibility((c.length() > 1) ? View.VISIBLE : View.GONE);
				typed = c.toString();
				suggest(ctx, typed.trim());
			}
		});
		return s;
	}

	private void typedGo() {
		if (input == null) return;
		String d = input.getText().toString().trim();
		if (d.isEmpty()) {
			me.aap.fermata.ui.view.YoldaStyle.toast(requireContext(), along ? "Önce durağın adını ya da adresini yaz" : (saving == null) ? "Önce nereye gideceğini yaz" : "Önce adresi yaz");
			return;
		}
		hideKeyboard();
		picked(d, d);
	}

	private void hideKeyboard() {
		me.aap.fermata.ui.view.YoldaCarKeyboard.hide(); // araç klavyesi açık kalıp yolu ve düğmeleri örtüyordu
		if (input == null) return;
		android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager)
				requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
		if (imm != null) imm.hideSoftInputFromWindow(input.getWindowToken(), 0);
		input.clearFocus();
	}

	/** Alttaki kartlar: Ev, İş (canlı süreleriyle) ve yakındaki yerler. */
	private View cards(Context ctx, boolean wide) {
		HorizontalScrollView sv = new HorizontalScrollView(ctx);
		sv.setHorizontalScrollBarEnabled(false);
		sv.setClipToPadding(false);
		sv.setPadding(edge(), 0, edge(), 0);
		LinearLayout row = YoldaKit.hbox(ctx);
		int gap = gap(), room = root.getWidth() - 2 * edge();
		int n = wide ? Math.max(3, Math.min(6, (room + gap) / (dp(140) + gap))) : 2; // tam sığan kart sayısı
		int cw = (room - gap * (n - 1) - (wide ? 0 : dp(34))) / n; // dikeyde üçüncünün ucu görünür: kaydırılır
		if (!wide) cw = Math.max(cw, dp(152)); // dar telefonda "Adres ka…" kesiliyordu
		List<View> l = new ArrayList<>();
		l.add(place(ctx, R.drawable.yi_home_fill, "Ev", "nav_home"));
		l.add(place(ctx, R.drawable.yi_work, "İş", "nav_work"));
		for (Kind k : KINDS) l.add(card(ctx, k.icon(), k.title(), "Yakındakiler", v -> nearby(k)));
		l.add(card(ctx, R.drawable.yi_pharmacy, "Eczane", "Nöbetçiler", v -> getActivityDelegate().showFragment(R.id.yolda_pharmacy_fragment)));
		YoldaTrip trip = YoldaTrip.pending(ctx);
		int kept = YoldaSaved.list(ctx).size();
		if (kept > 0) l.add(2, card(ctx, R.drawable.yi_star, "Kayıtlı", kept + " yer", v -> savedList()));
		if (!recent(ctx).isEmpty()) l.add((kept > 0) ? 3 : 2, card(ctx, R.drawable.yi_history, "Son", "Gidilenler", v -> recents()));
		if (trip != null) l.add(0, card(ctx, R.drawable.yi_nav, trip.name(), "Yarım kaldı", v -> resume(trip)));
		int tw = Math.max(cw, dp(210));
		if (grid() && wide && (trip != null)) { // geniş ilk karttan sonra da son görünen kart sağ çizgide biter
			int k = Math.max(1, (room - tw) / (dp(140) + gap));
			cw = (room - tw - gap * k) / k;
		}
		for (int i = 0; i < l.size(); i++) {
			boolean trek = (trip != null) && (i == 0); // yarım kalan yolun adı uzun: kesilmesin
			LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(trek ? tw : cw, lowH(68));
			if (i > 0) lp.leftMargin = gap;
			row.addView(l.get(i), lp);
		}
		sv.addView(row);
		if (!grid()) return sv;
		// sıradaki kartın ince kenarı boşlukta kesik durmasın: kaydırdıkça belirir
		Runnable peek = () -> {
			int end = sv.getScrollX() + room;
			for (int i = 0; i < row.getChildCount(); i++) {
				View c = row.getChildAt(i);
				if (c.getWidth() > 0) c.setAlpha(Math.max(0, Math.min(1, (end - c.getLeft()) / (c.getWidth() * .4f))));
			}
		};
		sv.setOnScrollChangeListener((v, x, y, ox, oy) -> peek.run());
		row.addOnLayoutChangeListener((v, a, b, c, d, e, f, g, h) -> peek.run());
		return sv;
	}

	private LinearLayout card(Context ctx, @DrawableRes int ic, String title, String sub, View.OnClickListener click) {
		LinearLayout c = YoldaKit.hbox(ctx);
		c.setPadding(dp(14), 0, dp(10), 0);
		glass(c, grid() ? 27 : 22);
		c.setClickable(true);
		c.setFocusable(true);
		c.setContentDescription(title + ", " + sub);
		c.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			click.onClick(v);
		});
		c.addView(icon(ctx, ic, accent(ctx)), new LinearLayout.LayoutParams(dp(24), dp(24)));
		LinearLayout tx = YoldaKit.vbox(ctx);
		TextView a = YoldaKit.one(ctx, title, 16, true, 0xFFFFFFFF), b = YoldaKit.one(ctx, sub, 13, false, 0xD9FFFFFF);
		b.setTag("sub");
		tx.addView(a);
		tx.addView(b);
		LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
		lp.leftMargin = dp(10);
		c.addView(tx, lp);
		return c;
	}

	private View place(Context ctx, @DrawableRes int ic, String title, String key) {
		String dest = savedPlace(ctx, key);
		LinearLayout c = card(ctx, ic, title, (dest == null) ? "Adres kaydet" : "Yol tarifi", v -> {
			String d = savedPlace(ctx, key);
			if (d == null) setPlace(ctx, key, title);
			else go(d, title, false);
		});
		c.setOnLongClickListener(v -> {
			setPlace(ctx, key, title);
			return true;
		});
		if (dest == null) return c;
		NET.submit(() -> {
			try {
				YoldaTraffic.Eta e = YoldaTraffic.eta(dest);
				if (e == null) return;
				String s = YoldaRoute.time(e.minutes() * 60) + (!e.live() ? "" : (e.delayMin() < 1) ? " · açık" : (" · +" + e.delayMin()));
				App.get().getHandler().post(() -> {
					TextView t = c.findViewWithTag("sub");
					if (t != null) t.setText(s);
					c.setContentDescription(title + ", " + s);
				});
			} catch (Throwable ex) {
				Log.d(ex, "Süre alınamadı");
			}
		});
		return c;
	}

	/** Ev / İş adresi giriliyor: {anahtar, ad}; sayfanın kendi arama kutusu ve önerileri kullanılır, pencere açılmaz. */
	@Nullable
	private String[] saving;

	private void setPlace(Context ctx, String key, String title) {
		saving = new String[]{key, title};
		typed = "";
		show(Mode.EXPLORE);
		activate(input);
	}

	/** Yazılan ya da önerilerden seçilen yer: adres giriliyorsa kaydedilir, değilse yol tarifi başlar. */
	private void picked(String dest, String name) {
		if (along) {
			keep(requireContext(), dest);
			stopTo(dest, name);
			return;
		}
		String[] s = saving;
		if (s == null) {
			go(dest, name, true);
			return;
		}
		saving = null;
		typed = "";
		if (NavOffline.KEY.equals(s[0])) {
			areas.choose(dest, name);
			return;
		}
		Context ctx = requireContext();
		prefs(ctx).edit().putString(s[0], dest).apply();
		if (!google() && (YoldaRouteRadars.parseLatLon(dest) == null)) { // yazıyla girildi: yanlış yere çözüldüyse baştan görünsün
			checking = dest;
			go(dest, s[1], false);
			return;
		}
		me.aap.fermata.ui.view.YoldaStyle.toast(ctx, s[1] + " adresi kaydedildi: " + name);
		show(Mode.EXPLORE);
	}

	/** Yeni kaydedilen Ev / İş adresi: haritadaki yeri onaylanana dek önizlemede sorulur (kullanıcı 31 Ara: iş adresi yanlış yerdeydi). */
	@Nullable
	private String checking;

	/** "İş burası mı?": bulunan yer, altında onay ve değiştirme. */
	private void checkRow(Context ctx, LinearLayout info) {
		String key = target.equals(savedPlace(ctx, "nav_home")) ? "nav_home" : "nav_work", n = "nav_home".equals(key) ? "Ev" : "İş";
		YoldaPlaces.Found f = YoldaPlaces.foundOf(target);
		LinearLayout b = YoldaKit.vbox(ctx);
		b.setTag("yer_onay");
		LinearLayout r = YoldaKit.row(ctx, R.drawable.yi_place, ((f == null) || f.sure()) ? accent(ctx) : YoldaKit.WARN, n + " burası mı?",
				((f == null) ? target : f.spot().about()) + " · haritadaki iğneye bak", null, null);
		if ((r.getChildCount() > 1) && (r.getChildAt(1) instanceof ViewGroup t)) for (int i = 0; i < t.getChildCount(); i++) if (t.getChildAt(i) instanceof TextView x) x.setMaxLines(4);
		b.addView(r);
		LinearLayout h = YoldaKit.hbox(ctx);
		TextView yes = YoldaKit.pill(ctx, "Evet, burası", YoldaKit.Kind.PRIMARY, 0, v -> {
			YoldaPlaces.confirm(ctx, target);
			checking = null;
			YoldaStyle.toast(ctx, n + " adresi kaydedildi");
			close();
		}), no = YoldaKit.pill(ctx, "Değiştir", YoldaKit.Kind.GHOST, 0, v -> {
			checking = null;
			close();
			setPlace(ctx, key, n);
		});
		yes.setPadding(dp(8), 0, dp(8), 0);
		no.setPadding(dp(8), 0, dp(8), 0);
		h.addView(yes, new LinearLayout.LayoutParams(0, dp(48), 1f));
		LinearLayout.LayoutParams nl = new LinearLayout.LayoutParams(0, dp(48), 1f);
		nl.leftMargin = dp(8);
		h.addView(no, nl);
		LinearLayout.LayoutParams hl = new LinearLayout.LayoutParams(-1, dp(48));
		hl.topMargin = dp(4);
		hl.bottomMargin = dp(10);
		b.addView(h, hl);
		info.addView(b);
	}

	/** Kayıtlı Ev / İş satırının altı: adres ve bulunulan yere uzaklığı; yanlış kayıt tek bakışta belli olur. */
	private static String savedAbout(Context ctx, String dest) {
		String s = (YoldaRouteRadars.parseLatLon(dest) == null) ? dest : "Haritada seçilen yer";
		double[] at = YoldaPlaces.known(ctx, dest), me = YoldaGuide.me();
		if ((at == null) || (me == null)) return s;
		int m = (int) YoldaRadarCore.dist(me[0], me[1], at[0], at[1]);
		return s + ((m < 200) ? " · şu an buradasın" : (" · kuş uçuşu " + YoldaPlaceSuggest.distance(m) + " uzakta"));
	}

	private static String placeHint(String title) {
		return "Harita".equals(title) ? "Şehir, ilçe ya da yer yaz" : (title + " adresini yaz");
	}

	// ---- yazdıkça yer önerileri ----

	@Nullable
	private LinearLayout sugBox;
	private int sugSeq;
	private final Runnable[] sugPending = new Runnable[1];

	/**
	 * Arama kutusuna yazdıkça öneriler: kayıtlı ve son gidilen yerler anında, ardından OpenStreetMap (Photon)
	 * önerileri (350 ms bekleyip, en az 3 harf). Kutu boşken son gidilenler.
	 */
	private void addSuggestions(Context ctx, FrameLayout.LayoutParams lp) {
		ScrollView sv = new ScrollView(ctx);
		LinearLayout box = YoldaKit.vbox(ctx);
		box.setPadding(dp(8), dp(8), dp(8), dp(8));
		glass(sv, 24);
		sv.setClipToOutline(true);
		sv.addView(box);
		sv.setVisibility(View.GONE);
		sugBox = box;
		box.setVisibility(View.GONE);
		over.addView(sv, lp);
	}

	private void sugVisible(boolean on) {
		if (sugBox == null) return;
		int v = on ? View.VISIBLE : View.GONE;
		sugBox.setVisibility(v);
		((View) sugBox.getParent()).setVisibility(v);
		if (speedPill != null) speedPill.post(this::fillSpeed);
		if (stopBody != null) stopBody.setVisibility(on ? View.INVISIBLE : View.VISIBLE);
		if (stopTiles != null) stopTiles.setVisibility(on ? View.GONE : View.VISIBLE);
		if (cards != null) cards.setVisibility(on ? View.INVISIBLE : View.VISIBLE); // öneriler kartların üstüne binmesin
		if ((mapPill != null) && (((FrameLayout.LayoutParams) mapPill.getLayoutParams()).leftMargin == edge())) mapPill.setVisibility(v == View.VISIBLE ? View.INVISIBLE : View.VISIBLE);
	}

	private void suggest(Context ctx, String q) {
		LinearLayout box = sugBox;
		if (box == null) return;
		int sq = ++sugSeq;
		android.os.Handler h = App.get().getHandler();
		if (sugPending[0] != null) h.removeCallbacks(sugPending[0]);
		if (q.length() < 2) {
			List<YoldaPlaceSuggest.Suggestion> l = new ArrayList<>();
			double[] here = (saving == null) ? null : YoldaGuide.me();
			if (here != null) l.add(new YoldaPlaceSuggest.Suggestion("Şu anki konumum", (NavOffline.KEY.equals(saving[0]) ? "Çevresinin haritası iner" : ("Bulunduğun yer " + saving[1] + " olur")) + " · ya da haritaya basılı tut", String.format(Locale.ROOT, "%.6f,%.6f", here[0], here[1]), -1));
			if (!along && (input != null) && input.hasFocus()) for (String r : recent(ctx)) l.add(new YoldaPlaceSuggest.Suggestion(r, "Son gidilen", r, -1));
			showSuggestions(ctx, l, null);
			return;
		}
		List<YoldaPlaceSuggest.Suggestion> loc = YoldaPlaceSuggest.local(q, recent(ctx), prefs().getString("nav_home", null),
				prefs().getString("nav_work", null), YoldaSaved.list(ctx));
		showSuggestions(ctx, loc, null);
		if (q.length() < 3) return;
		sugStatus(ctx, "Aranıyor…");
		double[] me = YoldaGuide.me();
		double la = (me == null) ? Double.NaN : me[0], lo = (me == null) ? Double.NaN : me[1];
		Context app = ctx.getApplicationContext();
		sugPending[0] = () -> NET.submit(() -> {
			List<YoldaPlaceSuggest.Suggestion> l = null;
			try {
				l = YoldaPlaceSuggest.fetch(q, la, lo);
			} catch (Throwable ex) {
				Log.d(ex, "Yer önerileri alınamadı (Photon)");
			}
			if ((l == null) || l.isEmpty()) l = YoldaPlaceSuggest.geocoderSuggest(app, q, la, lo); // yedek: telefonun adres araması
			List<YoldaPlaceSuggest.Suggestion> net = l;
			h.post(() -> {
				if ((sq != sugSeq) || (sugBox == null) || !isAdded()) return; // daha yeni yazı var
				showSuggestions(ctx, loc, net);
				if (((net == null) || net.isEmpty()) && loc.isEmpty()) sugStatus(ctx, "Sonuç yok · tam adresi yazıp ara");
			});
		});
		h.postDelayed(sugPending[0], 350);
	}

	/** Öneri kutusunda durum satırı ("Aranıyor…", "Sonuç yok"). */
	private void sugStatus(Context ctx, String s) {
		LinearLayout box = sugBox;
		if (box == null) return;
		for (int i = box.getChildCount() - 1; i >= 0; i--) if ("sug_status".equals(box.getChildAt(i).getTag())) box.removeViewAt(i);
		TextView st = YoldaKit.text(ctx, s, 15, false, YoldaStyle.TEXT_2);
		st.setTag("sug_status");
		st.setPadding(dp(12), dp(10), dp(12), dp(10));
		box.addView(st);
		sugVisible(true);
	}

	private void showSuggestions(Context ctx, List<YoldaPlaceSuggest.Suggestion> loc,
															 @Nullable List<YoldaPlaceSuggest.Suggestion> net) {
		LinearLayout box = sugBox;
		if (box == null) return;
		box.removeAllViews();
		List<YoldaPlaceSuggest.Suggestion> all = new ArrayList<>(loc);
		if (net != null) for (YoldaPlaceSuggest.Suggestion s : net) {
			if (all.size() >= 8) break;
			all.add(s);
		}
		for (YoldaPlaceSuggest.Suggestion s : all) box.addView(suggestionRow(ctx, s));
		sugVisible(!all.isEmpty());
	}

	private View suggestionRow(Context ctx, YoldaPlaceSuggest.Suggestion s) {
		LinearLayout r = YoldaKit.hbox(ctx);
		r.setMinimumHeight(dp(56));
		r.setPadding(dp(12), dp(6), dp(12), dp(6));
		r.setClickable(true);
		me.aap.fermata.ui.view.YoldaOne.flat(r, 16);
		r.setContentDescription(s.title() + (s.sub().isEmpty() ? "" : (", " + s.sub())));
		int ic = YoldaPlaceSuggest.SAVED.equals(s.sub()) ? R.drawable.yi_star : "Son gidilen".equals(s.sub()) ? R.drawable.yi_history
				: ("Ev".equals(s.title()) ? R.drawable.yi_home_fill : ("İş".equals(s.title()) ? R.drawable.yi_work : R.drawable.yi_place));
		r.addView(icon(ctx, ic, accent(ctx)), new LinearLayout.LayoutParams(dp(24), dp(24)));
		LinearLayout tx = YoldaKit.vbox(ctx);
		tx.setPadding(dp(14), 0, dp(8), 0);
		TextView nm = YoldaKit.text(ctx, s.title(), 17, true, 0xFFFFFFFF), sb = YoldaKit.text(ctx, s.sub(), 13, false, YoldaStyle.TEXT_2);
		for (TextView t : new TextView[]{nm, sb}) { // dar telefonda "Şu anki konumu…" diye kesiliyordu
			t.setMaxLines(2);
			t.setEllipsize(android.text.TextUtils.TruncateAt.END);
		}
		tx.addView(nm);
		if (!s.sub().isEmpty()) tx.addView(sb);
		r.addView(tx, new LinearLayout.LayoutParams(0, -2, 1f));
		String d = YoldaPlaceSuggest.distance(s.meters());
		if (!d.isEmpty()) r.addView(YoldaKit.one(ctx, d, 14, true, YoldaStyle.TEXT_2));
		r.setOnClickListener(v -> {
			hideKeyboard();
			if (!Double.isNaN(s.lat())) YoldaPlaces.remember(ctx, s.dest(), s.lat(), s.lon());
			picked(s.dest(), s.title());
		});
		return r;
	}

	// ---- sağdaki cam (dikeyde alttaki) ----

	private int panelW() {
		return wide() ? Math.min(dp(330), Math.round(root.getWidth() * .47f)) : (root.getWidth() - 2 * edge());
	}

	private int panelH() {
		return wide() ? (grid() ? (root.getHeight() - header()) : (root.getHeight() - dp(24))) : Math.min(dp(404), Math.round(root.getHeight() * (((mode != Mode.DRIVE) && (root.getHeight() < dp(560))) ? .67f : .6f))); // kare araç ekranında uzaklık satırı sığsın
	}

	private void panel(Context ctx) {
		LinearLayout p = YoldaKit.vbox(ctx);
		p.setPadding(dp(16), dp(10), dp(16), dp(14));
		glass(p, 24);
		p.setClickable(true); // dokunuş haritaya geçmesin
		panel = p;
		boolean wide = wide();
		int m = edge(), v = grid() ? header() : m;
		over.addView(p, wide ? at(panelW(), -1, Gravity.END | Gravity.TOP, 0, v, m, m)
				: at(-1, panelH(), Gravity.BOTTOM, m, 0, m, footer()));
		if (map != null) map.setCredit(wide ? (panelW() + m) : 0, wide ? 0 : (panelH() + footer()));
	}

	/** Panelin başlık satırı: ad ve kapat. */
	private LinearLayout head(Context ctx, String title) {
		return head(ctx, title, this::close);
	}

	private LinearLayout head(Context ctx, String title, Runnable shut) {
		LinearLayout h = YoldaKit.hbox(ctx);
		TextView t = YoldaKit.text(ctx, title, 18, true, 0xFFFFFFFF);
		t.setMaxLines(2);
		t.setEllipsize(TextUtils.TruncateAt.END);
		h.addView(t, new LinearLayout.LayoutParams(0, -2, 1f));
		h.addView(YoldaKit.round(ctx, R.drawable.yi_close, "Kapat", YoldaKit.Kind.GHOST, 48, v -> shut.run()));
		return h;
	}

	private me.aap.fermata.ui.view.YoldaRowScroll scroll(Context ctx, View content) {
		me.aap.fermata.ui.view.YoldaRowScroll sv = new me.aap.fermata.ui.view.YoldaRowScroll(ctx); // liste satırı yarım kalmasın
		sv.setSide(false); // sağda mesafeler ve düğmeler var
		sv.setEnough(84); // adın altındaki yazı da yarım kalmasın
		sv.addView(content);
		return sv;
	}

	// ---- yakındaki yerler ----

	private void nearby(Kind k) {
		nearby(k, false);
	}

	private void nearby(Kind k, boolean anyway) {
		int n = ++seq;
		kind = k;
		spots = null;
		error = null;
		if (map != null) map.setRoute(null, null, 0, 0, 0, 0);
		show(Mode.LIST);
		double[] me = YoldaGuide.here(requireContext());
		if (await(me, anyway)) {
			waiting = true;
			fillSpots();
			return;
		}
		waiting = false;
		double head = YoldaGuide.heading();
		YoldaRoute.Avoid av = YoldaRoute.avoid(requireContext());
		NET.submit(() -> {
			List<YoldaNearby.Spot> l = null;
			String err = null;
			try {
				l = YoldaFar.byRoad(me[0], me[1], head, av, YoldaNearby.amenity(me[0], me[1], k.amenity(), k.title(), k.radius(), 25));
				if (l.isEmpty()) err = "Yakında bulunamadı";
			} catch (Throwable ex) {
				err = "Yerler alınamadı";
				YoldaLog.add("Yakındakiler (" + k.title() + "): " + ex.getMessage());
			}
			List<YoldaNearby.Spot> res = l;
			String e = err;
			App.get().getHandler().post(() -> {
				if ((n != seq) || !isAdded() || (map == null)) return;
				spots = res;
				error = e;
				fillSpots();
				if ((res == null) || res.isEmpty()) return;
				Drawable d = requireContext().getDrawable(k.icon());
				boolean wide = wide();
				map.setSpots(res, (d == null) ? null : d.mutate(), dp(48), header() + dp(56), wide ? (panelW() + dp(60)) : dp(48),
						wide ? dp(40) : (panelH() + footer() + dp(24)));
			});
		});
	}

	private void fillSpots() {
		LinearLayout p = panel;
		if ((p == null) || (mode != Mode.LIST) || (getContext() == null)) return;
		Context ctx = requireContext();
		Kind k = kind;
		p.removeAllViews();
		if (k == null) { // son gidilenler
			p.addView(head(ctx, "Son gidilenler"));
			LinearLayout l = YoldaKit.vbox(ctx);
			for (String r : recent(ctx)) l.addView(YoldaKit.row(ctx, R.drawable.yi_history, accent(ctx), r, null, null, v -> go(r, r, true)));
			p.addView(scroll(ctx, l), new LinearLayout.LayoutParams(-1, 0, 1f));
			return;
		}
		p.addView(head(ctx, k.title() + " · yakında"));
		if ((spots == null) || spots.isEmpty()) {
			TextView s = YoldaKit.text(ctx, (error != null) ? error : waiting ? "Konum bekleniyor…" : "Aranıyor…", 16, false, 0xE6FFFFFF);
			p.addView(s, new LinearLayout.LayoutParams(-1, 0, 1f));
			if ((error != null) || waiting) p.addView(YoldaKit.pill(ctx, (waze(ctx) ? "Waze" : "Google Haritalar") + "'da ara",
					YoldaKit.Kind.GHOST, R.drawable.yi_search, v -> searchOutside(ctx, k.query())), new LinearLayout.LayoutParams(-1, dp(52)));
			return;
		}
		LinearLayout l = YoldaKit.vbox(ctx);
		for (YoldaNearby.Spot s : spots) {
			CharSequence more = about(s, Math.max(0, s.seconds()));
			l.addView(YoldaKit.row(ctx, 0, 0, s.name(), (more == null) ? YoldaFar.how(s) : android.text.TextUtils.concat(YoldaFar.how(s), " · ", more),
					YoldaKit.one(ctx, YoldaPlaceSuggest.distance(s.meters()), 15, true, accent(ctx)), v -> pick(s)));
		}
		p.addView(scroll(ctx, l), new LinearLayout.LayoutParams(-1, 0, 1f));
	}

	private void pick(YoldaNearby.Spot s) {
		if (saving != null) { // Ev / İş haritadan seçildi
			hideKeyboard();
			picked(String.format(Locale.ROOT, "%.6f,%.6f", s.lat(), s.lon()), s.name());
			return;
		}
		if (map != null) map.choose(s);
		go(String.format(Locale.ROOT, "%.6f,%.6f", s.lat(), s.lon()), s.name(), false);
		spot = s;
	}

	/** Haritadaki bir ada dokunuldu: yol hesaplanırken türü, saatleri ve telefonu da bulunur. */
	private void tapped(YoldaNearby.Spot s) {
		boolean save = saving != null;
		pick(s);
		if (save || google()) return;
		String d = target;
		NET.submit(() -> {
			try {
				YoldaNearby.Spot f = YoldaNearby.place(s);
				if (f != null) App.get().getHandler().post(() -> known(d, f, null));
			} catch (Throwable ex) {
				Log.d(ex, "Yerin bilgileri alınamadı");
			}
		});
	}

	/** Haritaya basılı tutuldu: adı sokağı olur. */
	private void held(double lat, double lon) {
		if (saving != null) {
			hideKeyboard();
			picked(String.format(Locale.ROOT, "%.6f,%.6f", lat, lon), "haritada seçilen yer");
			return;
		}
		go(String.format(Locale.ROOT, "%.6f,%.6f", lat, lon), "Seçilen yer", false);
		if (google()) return;
		String d = target;
		NET.submit(() -> {
			try {
				String ad = YoldaNearby.address(lat, lon);
				if (ad != null) App.get().getHandler().post(() -> known(d, null, ad));
			} catch (Throwable ex) {
				Log.d(ex, "Adres alınamadı");
			}
		});
	}

	/** Seçili yerin ayrıntısı geldi; bu arada başka yer seçildiyse atılır. */
	private void known(String dest, @Nullable YoldaNearby.Spot s, @Nullable String name) {
		if (!isAdded() || (mode != Mode.PREVIEW) || !dest.equals(target)) return;
		if (s != null) spot = s;
		if (name != null) targetName = name;
		if (!tuning && !along && !stepping && !leaving && (naming == null)) refreshPreview();
	}

	@VisibleForTesting
	void knownForTest(YoldaNearby.Spot s) {
		known(target, s, null);
	}

	/** Bilgi satırı: önce açık mı ({@code after} saniye sonra oraya varınca), sonra bilinenler. */
	@Nullable
	private static CharSequence about(YoldaNearby.Spot s, int after) {
		YoldaHours.State h = YoldaHours.at(s.hours(), java.time.LocalDateTime.now(), after);
		if (h == null) return s.info().isEmpty() ? null : s.info();
		android.text.SpannableStringBuilder b = new android.text.SpannableStringBuilder(h.text());
		b.setSpan(new android.text.style.ForegroundColorSpan(tone(h)), 0, b.length(), 0);
		if (!s.info().isEmpty()) b.append(" · ").append(s.info());
		return b;
	}

	/** Açık yeşil, yarım saatten az kaldıysa sarı, kapalı kırmızı. */
	private static int tone(YoldaHours.State h) {
		return !h.open() ? 0xFFFF8A80 : ((h.left() >= 0) && (h.left() < 30)) ? 0xFFFFC44D : 0xFF4ADE80;
	}

	/** Varınca açık mı: adın hemen altında (alçak ekranda ayrıntılar kaydırmanın altında kalıyordu). */
	private void headState(Context ctx, LinearLayout head) {
		headFull = false;
		if ((spot == null) || (plans == null) || plans.isEmpty()) return;
		YoldaHours.State h = YoldaHours.at(spot.hours(), java.time.LocalDateTime.now(), plans.get(sel).seconds());
		if ((h == null) && spot.info().isEmpty()) return;
		TextView st = YoldaKit.one(ctx, "", 14, true, 0xD9FFFFFF);
		String state = (h == null) ? "" : h.text().split(" · ")[0], info = spot.info(), s = state;
		int room = (wide() ? panelW() : (root.getWidth() - dp(24))) - dp(32) - dp(60 + 56);
		for (String i = info; !i.isEmpty(); i = i.contains(" · ") ? i.substring(0, i.lastIndexOf(" · ")) : "") { // sığan kadarı; tamamı aşağıdaki satırda
			String t = state.isEmpty() ? i : (state + " · " + i);
			if (st.getPaint().measureText(t) > room) continue;
			s = t;
			headFull = i.equals(info);
			break;
		}
		if (s.isEmpty()) return;
		android.text.SpannableString line = new android.text.SpannableString(s);
		if (h != null) line.setSpan(new android.text.style.ForegroundColorSpan(tone(h)), 0, state.length(), 0);
		TextView name = (TextView) head.getChildAt(0);
		head.removeViewAt(0);
		name.setMaxLines(1);
		LinearLayout box = YoldaKit.vbox(ctx);
		box.addView(name, new LinearLayout.LayoutParams(-1, -2));
		st.setText(line);
		box.addView(st, new LinearLayout.LayoutParams(-1, -2));
		head.addView(box, 0, new LinearLayout.LayoutParams(0, -2, 1f));
	}

	/** Yerin bilgisi adının altına tam sığdı: aşağıda yinelenmez. */
	private boolean headFull;

	/** Önizlenen yerin saatleri ve telefonu. */
	private void placeFacts(Context ctx, LinearLayout info, int after) {
		if (spot == null) return;
		if (!headFull && !spot.info().isEmpty()) fact(ctx, info, R.drawable.yi_place, accent(ctx), spot.info());
		YoldaHours.State h = YoldaHours.at(spot.hours(), java.time.LocalDateTime.now(), after);
		int rest = (h == null) ? -1 : h.text().indexOf(" · "); // ilk bölümü adın altında yazıyor
		if (rest > 0) fact(ctx, info, R.drawable.yi_clock, tone(h), h.text().substring(rest + 3, rest + 4).toUpperCase(new Locale("tr")) + h.text().substring(rest + 4));
		String no = spot.phone(), name = spot.name();
		if (no != null) info.addView(YoldaKit.row(ctx, R.drawable.yi_call, accent(ctx), "Ara", no, null,
				v -> YoldaCalls.call(getActivityDelegate(), new YoldaCalls.Contact(name, no.replaceAll("[^0-9+]", ""), null))));
	}

	private void recents() {
		seq++;
		kind = null;
		spots = null;
		show(Mode.LIST);
	}

	// ---- yol üstünde ----

	/** Durak paneli: yazarak, haritadan, kayıtlı ve son gidilenlerden ya da türüne göre yol üstünden. {@code k}: tür (-1 yok). */
	private void alongOpen(int k) {
		along = true;
		typed = "";
		alongKind = k;
		alongSpots = null;
		alongError = null;
		if (mode == Mode.DRIVE) show(Mode.DRIVE);
		if (k >= 0) alongFind(k);
		else {
			alongSeq++;
			fillAlong();
		}
	}

	private void alongClose() {
		boolean bar = picking;
		if (input != null) hideKeyboard();
		along = picking = false;
		pickSeq++;
		picked = null;
		typed = "";
		alongSeq++;
		alongSpots = null;
		alongError = null;
		if (map != null) map.setAhead(new ArrayList<>(), null);
		if ((mode == Mode.DRIVE) || bar) show(mode);
		else {
			input = null;
			sugBox = null;
			stopBody = null;
			stopTiles = null;
			lift(false);
			refreshPreview();
		}
	}

	@Nullable
	private YoldaRoute.Plan alongPlan() {
		if (mode == Mode.DRIVE) return YoldaGuide.plan();
		return ((plans == null) || plans.isEmpty()) ? null : plans.get(sel);
	}

	private void alongFind(int k) {
		int n = ++alongSeq;
		alongKind = k;
		alongSpots = null;
		alongError = null;
		fillAlong();
		YoldaRoute.Plan p = alongPlan();
		if (p == null) return;
		int from = (mode == Mode.DRIVE) ? YoldaGuide.progress() : 0;
		Kind kd = KINDS[ALONG[k]];
		NET.submit(() -> {
			List<YoldaNearby.Spot> l = null;
			String err = null;
			try {
				l = YoldaNearby.along(p, from, kd.amenity(), kd.title());
				if (l.isEmpty()) err = (p.meters() - from > YoldaNearby.AHEAD) ? "Önündeki 60 km'de yol üstünde bulunamadı" : "Yol üstünde bulunamadı";
			} catch (Throwable ex) {
				err = "Yerler alınamadı · internetini kontrol et";
				YoldaLog.add("Yol üstünde (" + kd.title() + "): " + ex.getMessage());
			}
			List<YoldaNearby.Spot> res = l;
			String e = err;
			App.get().getHandler().post(() -> {
				if ((n != alongSeq) || !along || !isAdded() || (map == null)) return;
				alongSpots = res;
				alongError = e;
				fillAlong();
			});
		});
	}

	/** Türler, durak listesi ve bütün gövde: yazarken kutu yerinde kalsın diye çerçeve bir kez kurulur. */
	@Nullable
	private LinearLayout stopTiles, stopList;
	@Nullable
	private View stopBody;

	private void fillAlong() {
		LinearLayout p = panel;
		if ((p == null) || !along || picking || (getContext() == null)) return;
		Context ctx = requireContext();
		if (stopList == null) stopFrame(ctx, p);
		stopTiles.removeAllViews();
		for (int i = 0; i < ALONG.length; i++) { // simge üstte, adı altta: dar panelde yazı kesilmesin
			int k = i;
			boolean on = i == alongKind;
			Kind kd = KINDS[ALONG[i]];
			LinearLayout t = YoldaKit.vbox(ctx);
			t.setGravity(Gravity.CENTER);
			GradientDrawable g = new GradientDrawable();
			g.setCornerRadius(dp(16));
			g.setColor(on ? YoldaStyle.alpha(accent(ctx), .30f) : 0x1FFFFFFF);
			if (on) g.setStroke(dp(2), accent(ctx));
			t.setBackground(g);
			t.addView(icon(ctx, kd.icon(), on ? accent(ctx) : 0xFFFFFFFF), new LinearLayout.LayoutParams(dp(24), dp(24)));
			TextView nm = YoldaKit.one(ctx, kd.title(), 13, true, 0xFFFFFFFF);
			nm.setGravity(Gravity.CENTER);
			t.addView(nm, new LinearLayout.LayoutParams(-1, -2));
			t.setContentDescription(kd.title() + (on ? ", seçili" : ""));
			t.setClickable(true);
			t.setOnClickListener(v -> {
				YoldaStyle.haptic(v);
				if (on) alongOpen(-1); // yeniden dokununca bütün seçenekler
				else alongFind(k);
			});
			LinearLayout.LayoutParams tl = new LinearLayout.LayoutParams(0, dp(56), 1f);
			if (i > 0) tl.leftMargin = dp(6);
			stopTiles.addView(t, tl);
		}
		LinearLayout l = stopList;
		l.removeAllViews();
		if (alongKind < 0) stopHome(ctx, l);
		else if ((alongSpots == null) || alongSpots.isEmpty())
			YoldaKit.add(l, YoldaKit.text(ctx, (alongError != null) ? alongError : "Aranıyor…", 16, false, 0xE6FFFFFF), 8);
		else for (YoldaNearby.Spot s : alongSpots) {
			l.addView(YoldaKit.row(ctx, 0, 0, s.name(), about(s, reach(s.meters())),
					YoldaKit.one(ctx, YoldaPlaceSuggest.distance(s.meters()), 15, true, accent(ctx)), v -> alongPick(s)));
		}
		alongPins();
	}

	/** Panelin durmayan bölümü: arama kutusu, kapat, türler; altında liste ile öneriler aynı yerde. */
	private void stopFrame(Context ctx, LinearLayout p) {
		p.removeAllViews();
		View box = searchBox(ctx, true);
		if (narrow() || (panelH() >= dp(400))) { // yer var: başlık ayrı satırda
			p.addView(head(ctx, "Durak ekle", this::alongClose));
			LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(-1, dp(52));
			bl.topMargin = dp(4);
			p.addView(box, bl);
		} else {
			LinearLayout h = YoldaKit.hbox(ctx);
			h.addView(box, new LinearLayout.LayoutParams(0, dp(52), 1f));
			ImageView x = YoldaKit.round(ctx, R.drawable.yi_close, "Kapat", YoldaKit.Kind.GHOST, 48, v -> alongClose());
			((LinearLayout.LayoutParams) x.getLayoutParams()).leftMargin = dp(8);
			h.addView(x);
			p.addView(h);
		}
		stopTiles = YoldaKit.hbox(ctx);
		LinearLayout.LayoutParams sl = new LinearLayout.LayoutParams(-1, -2);
		sl.topMargin = dp(8);
		sl.bottomMargin = dp(6);
		p.addView(stopTiles, sl);
		FrameLayout area = new FrameLayout(ctx);
		stopList = YoldaKit.vbox(ctx);
		stopBody = scroll(ctx, stopList);
		area.addView(stopBody, new FrameLayout.LayoutParams(-1, -1));
		LinearLayout sug = YoldaKit.vbox(ctx);
		ScrollView sv = scroll(ctx, sug);
		sv.setVisibility(View.GONE);
		sug.setVisibility(View.GONE);
		area.addView(sv, new FrameLayout.LayoutParams(-1, -1));
		sugBox = sug;
		p.addView(area, new LinearLayout.LayoutParams(-1, 0, 1f));
		restoreTyped();
	}

	/** Dar panel (kare araç ekranı): satırda ikinci düğmeye yer yok. */
	private boolean narrow() {
		return panelW() < dp(280);
	}

	/** Dikey telefonda panel altta: yazarken klavyenin arkasında kalmasın diye yukarı alınır. */
	private void lift(boolean up) {
		LinearLayout p = panel;
		if (wide() || (p == null) || !(p.getLayoutParams() instanceof FrameLayout.LayoutParams lp)) return;
		lp.gravity = up ? Gravity.TOP : Gravity.BOTTOM;
		lp.topMargin = up ? header() : 0;
		lp.bottomMargin = up ? 0 : footer();
		lp.height = up ? Math.min(panelH(), Math.round(root.getHeight() * .5f)) : panelH();
		p.setLayoutParams(lp);
	}

	/** Tür seçilmemişken: eklenmiş duraklar, haritadan seçme, Ev, İş ve son gidilenler. */
	private void stopHome(Context ctx, LinearLayout l) {
		boolean dr = mode == Mode.DRIVE;
		YoldaRoute.Plan p = alongPlan();
		List<YoldaRoute.Stop> now = dr ? YoldaGuide.pendings() : via;
		int from = dr ? YoldaGuide.progress() : 0;
		l.addView(YoldaKit.row(ctx, R.drawable.yi_place, accent(ctx), "Haritadan seç", "İstediğin noktaya dokun", null, v -> pickOpen()));
		for (int i = 0; i < now.size(); i++) {
			int k = i;
			YoldaRoute.Stop s = now.get(i);
			int at = dr ? s.at() : ((p != null) && (p.stops().size() == now.size())) ? p.stops().get(i).at() : 0;
			LinearLayout b = YoldaKit.hbox(ctx);
			if ((i > 0) && !narrow()) b.addView(YoldaKit.round(ctx, R.drawable.yi_up, s.name() + ": bir öne al", YoldaKit.Kind.GHOST, 48, v -> {
				if (dr) {
					alongClose();
					YoldaGuide.raiseStop(ctx, k);
				} else {
					java.util.Collections.swap(via, k, k - 1);
					stopsChanged();
				}
			}));
			b.addView(YoldaKit.round(ctx, R.drawable.yi_close, s.name() + ": durağı kaldır", YoldaKit.Kind.GHOST, 48, v -> {
				if (dr) {
					alongClose();
					YoldaGuide.dropStop(ctx, k);
				} else {
					via.remove(k);
					stopsChanged();
				}
			}));
			LinearLayout r = YoldaKit.row(ctx, (narrow() || (now.size() > 1)) ? 0 : R.drawable.yi_pause, YoldaKit.WARN, (now.size() > 1) ? ((i + 1) + ". " + s.name()) : s.name(),
					((p == null) || (at <= from)) ? "Durak" : (YoldaRoute.time(YoldaRoute.seconds(p, from, at)) + " · " + YoldaRoute.dist(at - from)), b, null);
			for (int c = 0; c < r.getChildCount(); c++) // uzun ad iki düğmenin yanında kesilmesin
				if ((r.getChildAt(c) != b) && (r.getChildAt(c) instanceof LinearLayout t) && (t.getChildCount() > 0) && (t.getChildAt(0) instanceof TextView n)) n.setMaxLines(4);
			l.addView(r);
		}
		if (now.size() > 1) l.addView(YoldaKit.row(ctx, R.drawable.yi_routes, accent(ctx), "En kısa sıraya diz", "Durakların sırasını süreye göre seçer", null, v -> sortStops()));
		String[][] saved = {{"nav_home", "Ev"}, {"nav_work", "İş"}};
		for (String[] s : saved) {
			String d = savedPlace(ctx, s[0]);
			if ((d == null) || d.equals(target) && !dr) continue;
			l.addView(YoldaKit.row(ctx, "Ev".equals(s[1]) ? R.drawable.yi_home_fill : R.drawable.yi_work, accent(ctx), s[1], (YoldaRouteRadars.parseLatLon(d) == null) ? d : null, null, v -> stopTo(d, s[1])));
		}
		for (YoldaSaved.Place s : YoldaSaved.list(ctx)) {
			if (s.dest().equals(target) && !dr) continue;
			l.addView(YoldaKit.row(ctx, R.drawable.yi_star, accent(ctx), s.name(), s.about().isEmpty() ? null : s.about(), null, v -> stopTo(s.dest(), s.name())));
		}
		for (String r : recent(ctx)) {
			if (r.equals(target) && !dr) continue;
			l.addView(YoldaKit.row(ctx, R.drawable.yi_history, accent(ctx), r, null, null, v -> stopTo(r, r)));
		}
	}

	/** Durakları en kısa sıraya diz: yolda süren tarifi, önizlemede seçilen yolu değiştirir. */
	private void sortStops() {
		Context ctx = requireContext();
		YoldaStyle.toast(ctx, "En kısa sıra aranıyor…");
		if (mode == Mode.DRIVE) {
			alongClose();
			YoldaGuide.sortStops(ctx, s -> YoldaStyle.toast(ctx, s));
			return;
		}
		double[] me = YoldaGuide.here(ctx), to = YoldaRouteRadars.parseLatLon(target);
		if ((plans != null) && !plans.isEmpty()) {
			double[] q = plans.get(0).pts();
			to = new double[]{q[q.length - 2], q[q.length - 1]};
		}
		if ((me == null) || (to == null)) {
			YoldaStyle.toast(ctx, "Yol hazır olunca yeniden dene");
			return;
		}
		double[] end = to;
		List<YoldaRoute.Stop> now = List.copyOf(via);
		YoldaRoute.Avoid av = YoldaRoute.avoid(ctx);
		NET.submit(() -> {
			YoldaStopOrder.Found f = YoldaStopOrder.find(me, -1, av, now, end);
			App.get().getHandler().post(() -> {
				if (!isAdded() || (mode != Mode.PREVIEW) || !now.equals(via)) return;
				YoldaStyle.toast(ctx, YoldaStopOrder.say(f));
				if ((f == null) || f.stops().equals(now)) return;
				via = new ArrayList<>(f.stops());
				stopsChanged();
			});
		});
	}

	/** Yazılan, kayıtlı ya da söylenen yer durak olur; adresse yeri aranır. */
	private void stopTo(String dest, String name) {
		Context ctx = requireContext();
		double[] q = YoldaRouteRadars.parseLatLon(dest), me = YoldaGuide.me();
		if (along) alongClose();
		if (q != null) {
			stopAdd(new YoldaRoute.Stop(name, q[0], q[1], 0));
			return;
		}
		YoldaStyle.toast(ctx, name + " aranıyor…");
		String to = target;
		Mode was = mode;
		NET.submit(() -> {
			double[] f = null;
			boolean net = true;
			try {
				f = YoldaNearby.geocode(dest, (me == null) ? Double.NaN : me[0], (me == null) ? Double.NaN : me[1]);
			} catch (Throwable ex) {
				net = false;
				YoldaLog.add("Durak aranamadı: " + ex.getClass().getSimpleName());
			}
			double[] at = f;
			boolean ok = net;
			App.get().getHandler().post(() -> {
				if (!isAdded() || (map == null) || (mode != was) || !to.equals(target)) return; // bu arada başka hedefe geçildi
				if (at != null) stopAdd(new YoldaRoute.Stop(name, at[0], at[1], 0));
				else YoldaStyle.toast(ctx, ok ? ("Bulunamadı: " + name) : "Yer aranamadı · internetini kontrol et");
			});
		});
	}

	private void stopAdd(YoldaRoute.Stop s) {
		Context ctx = requireContext();
		if (mode == Mode.DRIVE) {
			if (along) alongClose();
			YoldaGuide.addStop(ctx, s.name(), s.lat(), s.lon());
			if (YoldaGuide.looking()) YoldaStyle.toast(ctx, s.name() + " için yol hesaplanıyor…");
			return;
		}
		if (mode != Mode.PREVIEW) return;
		if (via.size() >= YoldaRoute.STOPS) {
			YoldaStyle.toast(ctx, "En çok " + YoldaRoute.STOPS + " durak eklenir · önce birini kaldır");
			return;
		}
		double[] me = YoldaGuide.me(), to = YoldaRouteRadars.parseLatLon(target);
		if ((plans != null) && !plans.isEmpty()) {
			double[] q = plans.get(0).pts();
			to = new double[]{q[q.length - 2], q[q.length - 1]};
		}
		if ((me != null) && (to != null)) via = YoldaRoute.insert(via, s, me, to);
		else via.add(s);
		stopsChanged();
	}

	// ---- durağı haritadan seçme ----

	private void pickOpen() {
		pickFrom = along;
		along = picking = true; // sürüş ekranı panel açıkmış gibi yerleşir
		picked = null;
		typed = "";
		alongSpots = null;
		show(mode);
	}

	private void pickEnd() {
		picking = false;
		pickSeq++;
		picked = null;
		map.setAhead(new ArrayList<>(), null);
		if (pickFrom) {
			alongKind = -1;
			show(mode);
		} else alongClose();
	}

	/** Haritada bir yere dokunuldu ({@code bare}: adı yok, sokağı bulunur). */
	private void pickAt(String name, double lat, double lon, boolean bare) {
		if (!picking) {
			pickOpen();
			pickFrom = false; // basılı tutarak gelindi: vazgeçince panel açılmaz
		}
		Context ctx = requireContext();
		int n = ++pickSeq;
		picked = new YoldaRoute.Stop(name, lat, lon, 0);
		Drawable d = ctx.getDrawable(R.drawable.yi_f_place);
		map.setAhead(new ArrayList<>(), (d == null) ? null : d.mutate());
		map.choose(new YoldaNearby.Spot(name, lat, lon, 0, ""));
		fillPick(ctx);
		if (!bare) return;
		NET.submit(() -> {
			try {
				String ad = YoldaNearby.address(lat, lon);
				if (ad != null) App.get().getHandler().post(() -> {
					if ((n != pickSeq) || !picking || !isAdded()) return;
					picked = new YoldaRoute.Stop(ad, lat, lon, 0);
					fillPick(requireContext());
				});
			} catch (Throwable ex) {
				Log.d(ex, "Adres alınamadı");
			}
		});
	}

	@Nullable
	private LinearLayout pickBox;

	private void pickBar(Context ctx) {
		LinearLayout p = YoldaKit.vbox(ctx);
		p.setPadding(dp(16), dp(10), dp(16), dp(14));
		glass(p, 24);
		p.setClickable(true);
		pickBox = p;
		boolean wide = wide();
		over.addView(p, wide ? at(panelW(), -2, Gravity.END | Gravity.TOP, 0, grid() ? header() : dp(12), edge(), 0) : at(-1, -2, Gravity.BOTTOM, edge(), 0, edge(), footer()));
		if (map != null) map.setCredit(wide ? (panelW() + edge()) : 0, wide ? 0 : (dp(150) + footer()));
		fillPick(ctx);
	}

	private void fillPick(Context ctx) {
		LinearLayout p = pickBox;
		YoldaRoute.Stop s = picked;
		if (p == null) return;
		p.removeAllViews();
		p.addView(head(ctx, (s == null) ? "Haritaya dokun" : s.name(), this::pickEnd));
		double[] me = YoldaGuide.me();
		p.addView(YoldaKit.text(ctx, (s == null) ? "Durak olacak yere ya da bir yerin adına dokun. Haritayı kaydırıp yakınlaştırabilirsin."
				: ((me == null) ? "" : (YoldaRoute.dist((int) YoldaRadarCore.dist(me[0], me[1], s.lat(), s.lon())) + " uzakta · ")) + "başka yer için yeniden dokun", 15, false, 0xE6FFFFFF));
		if (s == null) return;
		LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(52));
		lp.topMargin = dp(10);
		p.addView(YoldaKit.pill(ctx, "Durak ekle", YoldaKit.Kind.PRIMARY, narrow() ? 0 : R.drawable.yi_add_location, v -> {
			YoldaRoute.Stop q = picked;
			if (q == null) return;
			alongClose();
			stopAdd(q);
		}), lp);
	}

	/** Yol üstündeki yere kaç saniyede varılır (yolun ortalama hızıyla). */
	private int reach(int meters) {
		YoldaRoute.Plan p = alongPlan();
		return ((p == null) || (p.meters() <= 0)) ? 0 : (int) ((long) meters * p.seconds() / p.meters());
	}

	private void alongPins() {
		if ((map == null) || (getContext() == null) || picking) return;
		Drawable d = (alongKind < 0) ? null : requireContext().getDrawable(pinIcon(KINDS[ALONG[alongKind]].icon()));
		map.setAhead(((alongSpots == null) || (alongKind < 0)) ? new ArrayList<>() : alongSpots, (d == null) ? null : d.mutate());
	}

	private void alongPick(YoldaNearby.Spot s) {
		if (picking) return;
		stopAdd(new YoldaRoute.Stop(s.name(), s.lat(), s.lon(), 0));
	}

	/** Önizlemede duraklar değişti: yollar yeniden sorulur. */
	private void stopsChanged() {
		plans = null;
		alongClose();
		if (map != null) map.setRoute(null, null, 0, 0, 0, 0);
		request();
	}

	/** Durak satırı: ekli değilse ekler, ekliyse adlarını yazar. */
	private View stopRow(Context ctx) {
		StringBuilder b = new StringBuilder();
		for (YoldaRoute.Stop s : via) b.append((b.length() == 0) ? "" : " · ").append(s.name());
		return YoldaKit.row(ctx, R.drawable.yi_add_location, accent(ctx), via.isEmpty() ? "Durak ekle" : (via.size() == 1) ? via.get(0).name() : (via.size() + " durak"),
				via.isEmpty() ? "Adres, haritadan yer, benzin, yemek" : (via.size() == 1) ? "Durak · ekle, değiştir ya da kaldır" : b, null, v -> {
					tuning = false;
					alongOpen(-1);
				});
	}

	// ---- önizleme ----

	/** Hedefe giden yolları göster. */
	/** Yarım kalan yolculuğu kalan duraklarıyla aç: yol bulunulan yerden yeniden hesaplanır. */
	private void resume(YoldaTrip t) {
		YoldaLog.add("Yol tarifi: yarım kalan yolculuk açıldı, " + t.stops().size() + " durak");
		carry = t.stops();
		go(t.dest(), t.name(), false);
	}

	/** {@link #go} ile açılan yola baştan eklenecek duraklar. */
	@Nullable
	private List<YoldaRoute.Stop> carry;

	private void go(String dest, String name, boolean remember) {
		List<YoldaRoute.Stop> with = (carry != null) ? carry : List.of();
		carry = null;
		Context ctx = requireContext();
		if (remember) keep(ctx, dest);
		YoldaSaved.Place own = YoldaSaved.of(ctx, dest);
		if (own != null) name = own.name();
		typed = "";
		naming = null;
		if (google()) {
			hideKeyboard();
			if (input != null) input.setText("");
			sugVisible(false);
			webGo(ctx, dest);
			return;
		}
		target = dest;
		targetName = name;
		spot = null;
		plans = null;
		sel = 0;
		tuning = stepping = leaving = false;
		along = picking = false;
		via = new ArrayList<>(with);
		error = null;
		if (map != null) {
			map.setSpots(new ArrayList<>(), null, 0, 0, 0, 0);
			map.setRoute(null, null, 0, 0, 0, 0);
		}
		if (!YoldaMapsNav.active()) YoldaRouteWeather.onDestination(ctx, dest);
		if (map != null) map.setSpots(new ArrayList<>(), null, 0, 0, 0, 0);
		show(Mode.PREVIEW);
		request();
	}

	private void request() {
		request(false);
	}

	private void request(boolean anyway) {
		int n = ++seq;
		double[] me = YoldaGuide.here(requireContext());
		error = null;
		waiting = await(me, anyway);
		refreshPreview();
		if (waiting) return; // konum gelince yeniden (onGuide)
		Context app = requireContext().getApplicationContext();
		String d = target;
		List<YoldaRoute.Stop> stops = List.copyOf(via);
		NET.submit(() -> {
			List<YoldaRoute.Plan> l = null;
			String err = null;
			try {
				l = YoldaRoute.options(app, d, me[0], me[1], stops);
			} catch (java.io.FileNotFoundException ex) {
				err = ex.getMessage();
			} catch (Throwable ex) {
				err = "Yol alınamadı · internetini kontrol et";
				YoldaLog.add("Rota alınamadı: " + ex.getClass().getSimpleName() + " " + ex.getMessage());
			}
			List<YoldaRoute.Plan> res = l;
			String e = err;
			App.get().getHandler().post(() -> {
				if ((n != seq) || !isAdded() || (mode != Mode.PREVIEW)) return;
				setPlans(res, e);
			});
		});
	}

	private void setPlans(@Nullable List<YoldaRoute.Plan> l, @Nullable String err) {
		plans = l;
		error = err;
		sel = 0;
		stepping = leaving = false;
		waiting = false;
		boolean go = target.equals(sharedGo);
		if ((l != null) || (err != null)) sharedGo = null;
		if (go && (l != null) && !l.isEmpty() && YoldaMapsNav.fromMaps()) { // Haritalar'da zaten yoldayız: burada da başla
			start(l.get(0));
			return;
		}
		refreshPreview();
		route();
	}

	private void route() {
		if ((map == null) || (plans == null) || plans.isEmpty()) return;
		boolean wide = wide();
		List<YoldaRoute.Plan> rest = new ArrayList<>(plans);
		rest.remove(sel);
		map.setRoute(plans.get(sel), rest, dp(44), header() + dp(48), wide ? (panelW() + dp(56)) : dp(44),
				wide ? dp(40) : (panelH() + footer() + dp(36)));
	}

	/** Hedefin yeri tahmini: uyarısı yoldan önce, kaydırmadan görünür (kare araç ekranında altta kalıyordu). */
	private boolean doubt(Context ctx) {
		if ((target == null) || target.equals(checking) || YoldaPlaces.kept(ctx, target)) return false;
		YoldaPlaces.Found f = YoldaPlaces.foundOf(target);
		return (f != null) && !f.sure();
	}

	/** Yazıyla kayıtlı hedefin nereye çözüldüğü: yanlışsa yola çıkmadan görülür ve düzeltilir. */
	private void whereRow(Context ctx, LinearLayout info) {
		if ((target == null) || target.equals(checking) || YoldaPlaces.kept(ctx, target)) return;
		YoldaPlaces.Found f = YoldaPlaces.foundOf(target);
		if (f == null) return;
		String key = target.equals(savedPlace(ctx, "nav_home")) ? "nav_home" : target.equals(savedPlace(ctx, "nav_work")) ? "nav_work" : null;
		if ((key == null) && f.sure()) return;
		LinearLayout r = YoldaKit.row(ctx, R.drawable.yi_place, f.sure() ? accent(ctx) : YoldaKit.WARN, f.sure() ? (targetName + " burası mı?") : "Adres tam bulunamadı",
				f.spot().about() + ((key != null) ? " · yanlışsa dokun, düzelt" : " · haritadaki iğneye bak"), null, (key == null) ? null : v -> {
					String n = "nav_home".equals(key) ? "Ev" : "İş";
					close();
					setPlace(ctx, key, n);
				});
		r.setTag("yer_dogru_mu");
		if ((r.getChildCount() > 1) && (r.getChildAt(1) instanceof ViewGroup t)) for (int i = 0; i < t.getChildCount(); i++) if (t.getChildAt(i) instanceof TextView x) x.setMaxLines(4);
		info.addView(r);
	}

	private void refreshPreview() {
		LinearLayout p = panel;
		if ((p == null) || (mode != Mode.PREVIEW) || !isAdded()) return;
		Context ctx = requireContext();
		if (along) { // hava bilgisi gelince yerler listesi bozulmasın
			fillAlong();
			return;
		}
		if (naming != null) { // yazılan ad silinmesin
			if (p.findViewWithTag(NAMING) == null) nameView(ctx, p);
			return;
		}
		if (stepping && (plans != null) && !plans.isEmpty()) { // hava bilgisi gelince liste başa sarmasın
			if (p.findViewWithTag(STEPS) == null) steps(ctx, p);
			return;
		}
		if (leaving && (plans != null) && !plans.isEmpty()) {
			leave(ctx, p);
			return;
		}
		p.removeAllViews();
		stopList = null;
		if (tuning) {
			tune(ctx, p);
			return;
		}
		LinearLayout hd = head(ctx, targetName);
		starTo(ctx, hd);
		p.addView(hd);
		headState(ctx, hd);
		LinearLayout info = YoldaKit.vbox(ctx);
		me.aap.fermata.ui.view.YoldaRowScroll facts = new me.aap.fermata.ui.view.YoldaRowScroll(ctx); // son satır ortadan kesik görünmesin
		facts.addView(info);
		p.addView(facts, new LinearLayout.LayoutParams(-1, 0, 1f));
		boolean ok = (plans != null) && !plans.isEmpty();
		if ((checking != null) && checking.equals(target)) checkRow(ctx, info);
		if (!ok) {
			info.addView(YoldaKit.text(ctx, (error != null) ? error : waiting ? (YoldaRadar.hasPermission(ctx) ? "Konum bekleniyor…"
					: "Konum izni kapalı. Radar sayfasından açabilirsin.") : "Yol hesaplanıyor…", 16, false, 0xE6FFFFFF));
			if (error != null) p.addView(YoldaKit.pill(ctx, "Yeniden dene", YoldaKit.Kind.PRIMARY, R.drawable.yi_refresh, v -> request()),
					new LinearLayout.LayoutParams(-1, dp(52)));
			LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(52));
			lp.topMargin = dp(8);
			p.addView(YoldaKit.pill(ctx, (waze(ctx) ? "Waze" : "Google Haritalar") + "'da aç", YoldaKit.Kind.GHOST, 0, v -> outside(ctx)), lp);
			return;
		}
		YoldaRoute.Plan a = plans.get(sel);
		LinearLayout r = YoldaKit.hbox(ctx);
		String[] tm = split(YoldaRoute.time(a.seconds()));
		boolean low = root.getHeight() < dp(420); // alçak araç ekranı: radar ve yol çalışması kaydırmadan görünsün
		TextView big = YoldaKit.big(ctx, tm[0], tm[1], low ? 38 : 44);
		big.setSingleLine(true);
		r.addView(big, new LinearLayout.LayoutParams(0, -2, 1f));
		LinearLayout ar = YoldaKit.vbox(ctx);
		TextView at = YoldaKit.one(ctx, "Varış", 13, false, 0xCCFFFFFF), av = YoldaKit.one(ctx, YoldaRoute.arrive(a.seconds()), 22, true, 0xFFFFFFFF);
		at.setGravity(Gravity.END);
		av.setGravity(Gravity.END);
		ar.addView(at);
		ar.addView(av);
		r.addView(ar);
		boolean doubt = doubt(ctx);
		if (doubt) whereRow(ctx, info);
		boolean brief = (doubt || target.equals(checking)) && !wide() && (root.getHeight() < dp(560)); // kare araç ekranı: soru yer kaplıyor, büyük süre yarım kesiliyordu
		if (brief) {
			TextView sum = YoldaKit.one(ctx, tm[0] + " " + tm[1] + " · " + YoldaRoute.dist(a.meters()) + " · varış " + YoldaRoute.arrive(a.seconds()), 15, true, 0xFFFFFFFF);
			sum.setTag("yer_ozet");
			LinearLayout.LayoutParams sl = new LinearLayout.LayoutParams(-1, -2);
			sl.bottomMargin = dp(20); // sıradaki satır ucundan görünmesin
			info.addView(sum, sl);
		} else info.addView(r);
		LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(-1, dp(7));
		bl.topMargin = bl.bottomMargin = dp(low ? 5 : 8);
		if (!brief) info.addView(new Bar(ctx, a, accent(ctx)), bl);
		if (!brief) info.addView(YoldaKit.text(ctx, YoldaRoute.dist(a.meters()) + (a.via().isEmpty() ? "" : (" · " + a.via())) + (!a.live() ? " · trafik hariç" : (a.delay() < 60) ? " · trafik açık"
				: (" · trafik +" + YoldaRoute.time(a.delay()))), 15, false, 0xE6FFFFFF));
		if (!doubt) whereRow(ctx, info);
		String paid = toll(a, YoldaRoute.avoid(ctx).toll());
		boolean onTiles = (plans.size() > 1) && (tileNote(plans, sel).startsWith("Ücret") || tileNote(plans, sel).startsWith("₺")); // kutuda zaten yazıyor
		if ((paid != null) && !onTiles) fact(ctx, info, R.drawable.yi_currency, a.paid() ? 0xFFFFC44D : 0xFF4ADE80, paid);
		int n = a.cams().size();
		fact(ctx, info, R.drawable.yi_camera, (n > 0) ? 0xFFFF6B5E : 0xFF4ADE80, (n == 0) ? "Yolda radar yok" : (n + " radar · ilki " + YoldaRoute.dist(a.cams().get(0).at())));
		YoldaRoute.Slow z = YoldaRoute.slow(a, 0);
		if ((z != null) && !z.why().isEmpty()) fact(ctx, info, R.drawable.yi_traffic, 0xFFFFC02E, low ? YoldaRoute.slowShort(z) : YoldaRoute.slowText(z, 0));
		if (low) for (int i = 0; i < info.getChildCount(); i++) if (info.getChildAt(i).getTag() == FACT) ((LinearLayout.LayoutParams) info.getChildAt(i).getLayoutParams()).topMargin = dp(5);
		String w = weatherOf();
		if (w != null) fact(ctx, info, R.drawable.yi_rain, 0xFF8EC5FF, w);
		fuelFact(ctx, info, a.meters(), low);
		placeFacts(ctx, info, a.seconds());
		info.addView(stopRow(ctx));
		if (!a.steps().isEmpty()) info.addView(stepsRow(ctx, a));
		info.addView(YoldaKit.row(ctx, R.drawable.yi_clock, accent(ctx), "Ne zaman çıkayım?", "Varış saatini seç, çıkışını söyleyeyim", null, v -> leaveOpen()));
		LinearLayout go = YoldaKit.hbox(ctx);
		boolean slim = panelW() < dp(280); // yanında iki yuvarlak düğme var: yazı kesilmesin
		TextView st = YoldaKit.pill(ctx, "Yola çık", YoldaKit.Kind.PRIMARY, slim ? 0 : R.drawable.yi_nav, v -> start(a));
		if (slim) st.setPadding(dp(8), 0, dp(8), 0);
		go.addView(st, new LinearLayout.LayoutParams(0, dp(56), 1f));
		ImageView g = YoldaKit.round(ctx, R.drawable.yi_globe, (waze(ctx) ? "Waze" : "Google Haritalar") + "'da aç", YoldaKit.Kind.GHOST, 56, v -> outside(ctx));
		((LinearLayout.LayoutParams) g.getLayoutParams()).leftMargin = dp(8);
		go.addView(g);
		ImageView tn = YoldaKit.round(ctx, R.drawable.yi_settings, "Yol seçenekleri", YoldaKit.Kind.GHOST, 56, v -> {
			tuning = true;
			refreshPreview();
		});
		((LinearLayout.LayoutParams) tn.getLayoutParams()).leftMargin = dp(8);
		go.addView(tn);
		LinearLayout.LayoutParams gl = new LinearLayout.LayoutParams(-1, dp(56));
		gl.topMargin = dp(8);
		if (plans.size() > 1) p.addView(tiles(ctx), new LinearLayout.LayoutParams(-1, dp(60)));
		p.addView(go, gl);
	}

	/** Bu oturumda yakıt fiyatı bir kez istenir; ağ yoksa satır görünmez. */
	private static boolean fuelAsked;

	/** Seçili yolun yaklaşık yakıt tutarı: Yakıt kartındaki fiyat ve tüketimle. Kısa yolda yazılmaz. */
	private void fuelFact(Context ctx, LinearLayout info, int meters, boolean low) {
		if (meters < 5000) return;
		String ty = YoldaFuel.type(ctx);
		double per = YoldaFuel.consumption(ctx), price = (double) YoldaFuelLocal.price(ctx, ty, YoldaFuel.cached(ctx))[0];
		String s = YoldaFuel.trip(meters, per, price);
		if (!s.isEmpty()) {
			fact(ctx, info, R.drawable.yi_fuel, 0xFFF59E6B, low ? ("Yakıt yaklaşık " + s) : ("Yakıt yaklaşık " + s + " · 100 km'de " + String.format(new Locale("tr"), (per == Math.rint(per)) ? "%.0f L" : "%.1f L", per)));
			return;
		}
		if (fuelAsked) return;
		fuelAsked = true;
		Context app = ctx.getApplicationContext();
		NET.submit(() -> {
			try {
				if (YoldaFuel.refresh(app, false) != null) App.get().getHandler().post(() -> {
					if (isAdded() && (mode == Mode.PREVIEW) && !tuning && !along && !stepping && !leaving && (naming == null)) refreshPreview();
				});
			} catch (Throwable ex) {
				Log.d(ex, "Yakıt fiyatı alınamadı");
			}
		});
	}

	/** Ücret satırı; bilinmiyorsa null. {@code free}: ücretsizse de yazılsın (kullanıcı ücretli yolu kapatmış). */
	@Nullable
	static String toll(YoldaRoute.Plan p, boolean free) {
		if (p.toll() < 0) return null;
		if (p.paid()) return (free ? "Ücretsizi yok · " : "Ücretli yol · ") + YoldaRoute.dist(p.toll());
		return free ? "Ücretsiz yol" : null;
	}

	/** Yol seçenekleri yan yana: süresi ve kısa notu (ücretli / ücretsiz ya da en hızlıya farkı). */
	private View tiles(Context ctx) {
		LinearLayout r = YoldaKit.hbox(ctx);
		for (int i = 0; i < plans.size(); i++) {
			int k = i;
			boolean on = i == sel;
			String tm = YoldaRoute.time(plans.get(i).seconds()), nt = tileNote(plans, i); // "₺ O-4"
			LinearLayout t = YoldaKit.vbox(ctx);
			t.setGravity(Gravity.CENTER);
			t.setPadding(dp(3), 0, dp(3), 0);
			GradientDrawable g = new GradientDrawable();
			g.setCornerRadius(dp(16));
			g.setColor(on ? YoldaStyle.alpha(accent(ctx), .30f) : 0x1FFFFFFF);
			if (on) g.setStroke(dp(2), accent(ctx));
			t.setBackground(g);
			TextView a = YoldaKit.one(ctx, tileTime(plans.get(i).seconds()), 17, true, 0xFFFFFFFF), b = YoldaKit.one(ctx, nt.replaceFirst(" sa (\\d+) dk$", " sa $1"), 14, false, 0xE6FFFFFF);
			a.setGravity(Gravity.CENTER);
			b.setGravity(Gravity.CENTER);
			t.addView(a, new LinearLayout.LayoutParams(-1, -2));
			t.addView(b, new LinearLayout.LayoutParams(-1, -2));
			t.setContentDescription((i + 1) + ". yol, " + tm + ", " + nt.replace("₺", "ücretli,") + (on ? ", seçili" : ""));
			t.setClickable(true);
			t.setOnClickListener(v -> {
				YoldaStyle.haptic(v);
				choose(k);
			});
			LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(56), 1f);
			if (i > 0) lp.leftMargin = dp(8);
			r.addView(t, lp);
		}
		return r;
	}

	/** Dar kutuda süre: "24 dk", "1 sa 12". Tamamı erişilebilirlik adında. */
	static String tileTime(int sec) {
		String s = YoldaRoute.time(sec);
		return s.contains(" sa ") ? s.substring(0, s.length() - 3) : s;
	}

	static String tileNote(List<YoldaRoute.Plan> l, int i) {
		boolean paid = false, free = false;
		for (YoldaRoute.Plan p : l) {
			paid |= p.paid();
			free |= !p.paid() && (p.toll() >= 0);
		}
		if (paid && free) {
			if (!l.get(i).paid()) return "Ücretsiz";
			String via = l.get(i).via(); // birden çok ücretli yol: hangisi olduğu ana yolunun koduyla ayrılır
			String km = YoldaRoute.dist(l.get(i).meters());
			int same = 0, twin = 0, equal = 0;
			for (YoldaRoute.Plan p : l) {
				if (!p.paid()) continue;
				same++;
				if (via.equals(p.via())) twin++;
				if (km.equals(YoldaRoute.dist(p.meters()))) equal++;
			}
			if ((same > 1) && (twin == 1) && !via.isEmpty() && (via.length() <= 6)) return "₺ " + via;
			return ((same > 1) && (equal == 1)) ? ("₺ " + km) : "Ücretli"; // ikisi de aynı ana yoldan: "24 dk Ücretli" iki kez yazıyordu
		}
		int min = Integer.MAX_VALUE;
		for (YoldaRoute.Plan p : l) min = Math.min(min, p.seconds());
		int d = Math.round((l.get(i).seconds() - min) / 60f);
		if ((i == 0) && (d > 0)) { // bkz. YoldaRoute.tidy
			int least = Integer.MAX_VALUE;
			for (YoldaRoute.Plan p : l) least = Math.min(least, p.meters());
			if (l.get(0).meters() == least) return "En kısa";
		}
		if (d != 0) return "+" + YoldaRoute.time(d * 60);
		for (int k = 0; k < i; k++) // süresi eşit ikinci yol: "En hızlı" iki kez yazılmaz, uzunluğu ayırır
			if (Math.round((l.get(k).seconds() - min) / 60f) == 0) return YoldaRoute.dist(l.get(i).meters());
		return "En hızlı";
	}

	private void choose(int i) {
		if ((plans == null) || (i < 0) || (i >= plans.size()) || (i == sel)) return;
		sel = i;
		refreshPreview();
		route();
	}

	/** Önizlemede yolun adımları açık mı. */
	private boolean stepping;
	private static final String STEPS = "yol_adimlari";
	/** Çok uzun yolda liste bu kadarla sınırlı: yüzlerce satır panelin açılışını geciktirir. */
	private static final int STEPS_MAX = 80;

	private View stepsRow(Context ctx, YoldaRoute.Plan a) {
		int n = 0;
		for (YoldaRoute.Step s : a.steps()) if (!s.arrive() && !s.stop()) n++;
		return YoldaKit.row(ctx, R.drawable.yi_list, accent(ctx), "Adımlar", (n == 0) ? "Dönüş yok" : (n + " dönüş · dokun, haritada gör"), null, v -> {
			stepping = true;
			refreshPreview();
		});
	}

	/** Yolun dönüşleri sırayla; dokunulan dönüşe haritada yakından bakılır. */
	private void steps(Context ctx, LinearLayout p) {
		p.removeAllViews();
		stopList = null;
		p.addView(head(ctx, "Adımlar", this::stepsEnd));
		LinearLayout l = YoldaKit.vbox(ctx);
		l.setTag(STEPS);
		p.addView(scroll(ctx, l), new LinearLayout.LayoutParams(-1, 0, 1f));
		List<YoldaRoute.Step> st = plans.get(sel).steps();
		int from = 0, glow = YoldaMap.glow(ctx);
		for (int i = 0; i < Math.min(STEPS_MAX, st.size()); i++) {
			YoldaRoute.Step s = st.get(i);
			String[] t = YoldaRoute.line(s, from);
			from = s.at();
			LinearLayout r = YoldaKit.row(ctx, 0, 0, (s.arrive() && !targetName.isEmpty()) ? targetName : t[0], t[1], null, v -> {
				for (int k = 0; k < l.getChildCount(); k++) l.getChildAt(k).setSelected(l.getChildAt(k) == v);
				if (map == null) return;
				boolean wide = wide();
				map.peek(s, dp(44), header() + dp(48), wide ? (panelW() + dp(56)) : dp(44), wide ? dp(40) : (panelH() + footer() + dp(36)));
			});
			GradientDrawable on = new GradientDrawable();
			on.setCornerRadius(dp(16));
			on.setColor(0x29FFFFFF);
			android.graphics.drawable.StateListDrawable bg = new android.graphics.drawable.StateListDrawable();
			bg.addState(new int[]{android.R.attr.state_selected}, on);
			bg.addState(new int[0], new android.graphics.drawable.ColorDrawable(0));
			r.setBackground(bg);
			r.setPadding(dp(8), dp(8), dp(8), dp(8));
			ImageView ic = new ImageView(ctx);
			ic.setImageDrawable(new YoldaTurn(s, glow));
			LinearLayout.LayoutParams il = new LinearLayout.LayoutParams(dp(36), dp(36));
			il.rightMargin = dp(12);
			r.addView(ic, 0, il);
			l.addView(r);
		}
		if (st.size() > STEPS_MAX) l.addView(YoldaKit.text(ctx, "ve " + (st.size() - STEPS_MAX) + " adım daha", 14, false, 0xCCFFFFFF));
	}

	private void stepsEnd() {
		stepping = false;
		refreshPreview();
		route(); // yolun tamamına dön
	}

	// ---- ne zaman çıkayım ----

	/** Önizlemede çıkış saati açık mı; seçilen varış ve o saat için yolun süresi (0: henüz bilinmiyor). */
	private boolean leaving;
	private long arriveAt;
	private int leaveSec, leaveSeq;
	private static final String LEAVE = "yol_cikis";

	private void leaveOpen() {
		if ((plans == null) || plans.isEmpty()) return;
		leaving = true;
		int sec = plans.get(sel).seconds();
		long now = System.currentTimeMillis();
		if (arriveAt < YoldaLeave.earliest(now, sec)) arriveAt = YoldaLeave.earliest(now, sec) + YoldaLeave.QUARTER;
		leaveMove(0);
	}

	private void leaveEnd() {
		leaving = false;
		refreshPreview();
	}

	/** Varış saatini kaydır; o saatteki olağan trafik parmak durunca sorulur. */
	private void leaveMove(long by) {
		if ((plans == null) || plans.isEmpty()) return;
		YoldaRoute.Plan a = plans.get(sel);
		arriveAt = YoldaLeave.clamp(arriveAt + by, System.currentTimeMillis(), a.seconds());
		leaveSec = 0;
		int n = ++leaveSeq;
		refreshPreview();
		double[] me = YoldaGuide.here(requireContext());
		if ((me == null) || (root == null)) return;
		Context app = requireContext().getApplicationContext();
		long at = arriveAt;
		root.postDelayed(() -> {
			if ((n != leaveSeq) || !leaving || !isAdded()) return;
			NET.submit(() -> {
				int s = YoldaLeave.ask(app, me, a, a.stops(), at);
				if (s > 0) App.get().getHandler().post(() -> {
					if ((n != leaveSeq) || !leaving || !isAdded() || (mode != Mode.PREVIEW)) return;
					leaveSec = s;
					refreshPreview();
				});
			});
		}, 700);
	}

	private void leave(Context ctx, LinearLayout p) {
		p.removeAllViews();
		stopList = null;
		YoldaRoute.Plan a = plans.get(sel);
		long now = System.currentTimeMillis();
		int sec = (leaveSec > 0) ? leaveSec : a.seconds();
		long out = YoldaLeave.depart(arriveAt, sec);
		p.addView(head(ctx, "Ne zaman çıkayım?", this::leaveEnd));
		LinearLayout l = YoldaKit.vbox(ctx);
		l.setTag(LEAVE);
		p.addView(scroll(ctx, l), new LinearLayout.LayoutParams(-1, 0, 1f));
		LinearLayout two = YoldaKit.hbox(ctx);
		boolean late = out <= now;
		String[][] t = {{"Varış" + day(arriveAt), YoldaLeave.clock(arriveAt)}, {"Çıkış" + (late ? "" : day(out)), late ? "Şimdi" : YoldaLeave.clock(out)}};
		for (int i = 0; i < 2; i++) {
			LinearLayout c = YoldaKit.vbox(ctx);
			c.addView(YoldaKit.one(ctx, t[i][0], 14, false, 0xCCFFFFFF));
			c.addView(YoldaKit.one(ctx, t[i][1], 32, true, (i == 0) ? 0xFFFFFFFF : accent(ctx)));
			two.addView(c, new LinearLayout.LayoutParams(0, -2, 1f));
		}
		l.addView(two);
		LinearLayout r = YoldaKit.hbox(ctx);
		String[][] b = {{"−1 sa", "Bir saat erken var"}, {"−15 dk", "15 dakika erken var"}, {"+15 dk", "15 dakika geç var"}, {"+1 sa", "Bir saat geç var"}};
		long[] by = {-4 * YoldaLeave.QUARTER, -YoldaLeave.QUARTER, YoldaLeave.QUARTER, 4 * YoldaLeave.QUARTER};
		for (int i = 0; i < 4; i++) {
			long d = by[i];
			TextView v = YoldaKit.pill(ctx, b[i][0], YoldaKit.Kind.GHOST, 0, x -> leaveMove(d));
			v.setTextSize(15);
			v.setPadding(dp(2), 0, dp(2), 0);
			v.setContentDescription(b[i][1]);
			LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(52), 1f);
			if (i > 0) lp.leftMargin = dp(6);
			r.addView(v, lp);
		}
		LinearLayout.LayoutParams rl = new LinearLayout.LayoutParams(-1, dp(52));
		rl.topMargin = dp(10);
		l.addView(r, rl);
		TextView note = YoldaKit.text(ctx, "Yol " + YoldaRoute.time(sec) + ((leaveSec > 0) ? " · o saatteki olağan trafikle" : a.live() ? " · şu anki trafikle" : " · trafik hariç"), 15, false, 0xE6FFFFFF);
		LinearLayout.LayoutParams nl = new LinearLayout.LayoutParams(-1, -2);
		nl.topMargin = dp(10);
		l.addView(note, nl);
		LinearLayout.LayoutParams gl = new LinearLayout.LayoutParams(-1, dp(56));
		gl.topMargin = dp(8);
		if (late) {
			p.addView(YoldaKit.pill(ctx, "Yola çık", YoldaKit.Kind.PRIMARY, R.drawable.yi_nav, v -> start(a)), gl);
			return;
		}
		long when = YoldaLeave.remindAt(out, now);
		String mark = targetLabel() + ", varış " + YoldaLeave.clock(arriveAt); // çıkış yeniden hesaplansa da aynı hatırlatma
		YoldaNotes.Reminder on = null;
		for (YoldaNotes.Reminder x : YoldaNotes.reminders(ctx)) if (x.text().endsWith(mark)) on = x;
		YoldaNotes.Reminder set = on;
		p.addView(YoldaKit.pill(ctx, (set == null) ? "Vaktinde haber ver" : (YoldaLeave.clock(set.due()) + " · haberi iptal et"), (set == null) ? YoldaKit.Kind.PRIMARY : YoldaKit.Kind.GHOST, R.drawable.yi_bell, v -> {
			if (set != null) YoldaAnswers.cancelReminder(ctx, set.due(), set.text());
			else YoldaAnswers.remindAt(ctx, when, YoldaLeave.message(targetLabel(), out, arriveAt, when));
			refreshPreview();
		}), gl);
	}

	/** Bugün değilse " · yarın". */
	private static String day(long t) {
		return (java.time.Instant.ofEpochMilli(t).atZone(java.time.ZoneId.systemDefault()).toLocalDate().equals(java.time.LocalDate.now())) ? "" : " · yarın";
	}

	/** Test: çıkış saati paneli; */
	@VisibleForTesting
	void leaveForTest(boolean on) {
		if (on) leaveOpen();
		else leaveEnd();
	}

	/** Test: adımlar açık, {@code i}. adıma dokunulmuş (-1 kapat). */
	@VisibleForTesting
	int stepsForTest(int i) {
		if (i < 0) {
			stepsEnd();
			return 0;
		}
		stepping = true;
		refreshPreview();
		LinearLayout l = panel.findViewWithTag(STEPS);
		l.getChildAt(i).performClick();
		return l.getChildCount();
	}

	/** Önizlemede yol seçenekleri açık mı. */
	private boolean tuning;

	private void tune(Context ctx, LinearLayout p) {
		p.addView(head(ctx, "Yol seçenekleri"));
		LinearLayout l = YoldaKit.vbox(ctx);
		p.addView(scroll(ctx, l), new LinearLayout.LayoutParams(-1, 0, 1f));
		if ((plans != null) && !plans.isEmpty()) l.addView(stopRow(ctx));
		avoidRows(ctx, l, this::refreshPreview);
		LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(56));
		lp.topMargin = dp(8);
		p.addView(YoldaKit.pill(ctx, "Yolları göster", YoldaKit.Kind.PRIMARY, R.drawable.yi_routes, v -> {
			tuning = false;
			plans = null;
			request();
		}), lp);
	}

	/** Ücretli yol, otoyol ve feribot açık / kapalı: kendi yolumuz, kartlar ve Google Haritalar'a gönderilen hedef uyar. */
	private static void avoidRows(Context ctx, LinearLayout l, Runnable redraw) {
		YoldaRoute.Avoid av = YoldaRoute.avoid(ctx);
		String[][] rows = {{YoldaRoute.NO_TOLL, "Ücretli yollar", "Otoyol, köprü ve tünel ücreti"}, {YoldaRoute.NO_MOTORWAY, "Otoyollar", "Kapalıysa şehir içi ve devlet yolu"},
				{YoldaRoute.NO_FERRY, "Feribot", "Arabalı vapur"}};
		boolean[] off = {av.toll(), av.motorway(), av.ferry()};
		for (int i = 0; i < rows.length; i++) {
			int k = i;
			YoldaKit.add(l, YoldaKit.switchRow(ctx, rows[i][1], rows[i][2], !off[i], () -> {
				YoldaRoute.setAvoid(ctx, rows[k][0], !off[k]);
				redraw.run();
			}), (i == 0) ? 4 : 8);
		}
	}

	/** Google Haritalar'da yol tarifi (kapatılan yollarla). */
	public static Uri googleNav(Context ctx, String dest) {
		String s = YoldaRoute.avoid(ctx).letters();
		return Uri.parse("google.navigation:q=" + Uri.encode(dest) + (s.isEmpty() ? "" : ("&avoid=" + s)));
	}

	/** "1 sa 10 dk" → {"1 sa 10", "dk"}. */
	private static String[] split(String s) {
		int i = s.lastIndexOf(' ');
		return new String[]{s.substring(0, i), s.substring(i + 1)};
	}

	private void fact(Context ctx, LinearLayout to, @DrawableRes int ic, int color, String s) {
		LinearLayout r = YoldaKit.hbox(ctx);
		r.addView(icon(ctx, ic, color), new LinearLayout.LayoutParams(dp(22), dp(22)));
		TextView t = YoldaKit.text(ctx, s, 16, true, 0xFFFFFFFF);
		LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
		lp.leftMargin = dp(10);
		r.addView(t, lp);
		LinearLayout.LayoutParams rl = new LinearLayout.LayoutParams(-1, -2);
		rl.topMargin = dp(8);
		r.setTag(FACT);
		to.addView(r, rl);
	}

	private static final Object FACT = "yolda_fact";

	/** Yolda ilk yağışlı durak ("Bolu'da yağmur · 14:20"); yoksa null. */
	@Nullable
	private String weatherOf() {
		YoldaRouteWeather.Route r = YoldaRouteWeather.current();
		if (r == null) return null;
		for (YoldaRouteWeather.Stop s : r.stops()) {
			int c = s.code();
			if (c < 45) continue;
			String what = (c <= 48) ? "sis" : (c <= 67) ? "yağmur" : (c <= 77) ? "kar" : (c <= 82) ? "sağanak" : (c <= 86) ? "kar" : "fırtına";
			return s.place() + ": " + what + " · " + new java.text.SimpleDateFormat("HH:mm", Locale.ROOT).format(new java.util.Date(s.etaMs()));
		}
		return null;
	}

	/** Yolun sıkışıklığı baştan sona, duraklar beyaz nokta (canlı trafik yoksa tek renk). Sürerken yalnız kalan yol. */
	private static final class Bar extends View {
		private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
		private final int accent;
		private YoldaRoute.Plan plan;
		private int from;

		Bar(Context c, YoldaRoute.Plan plan, int accent) {
			super(c);
			this.accent = accent;
			this.plan = plan;
			setClipToOutline(true);
			setOutlineProvider(new android.view.ViewOutlineProvider() {
				@Override
				public void getOutline(View v, android.graphics.Outline o) {
					o.setRoundRect(0, 0, v.getWidth(), v.getHeight(), v.getHeight() / 2f);
				}
			});
		}

		/** Sürüşte: cam yazıların boyunda kalır, şerit ona uyar (varış camını ekran boyuna uzatıyordu). */
		private boolean snug;

		@Override
		protected void onMeasure(int w, int h) {
			boolean free = snug && (MeasureSpec.getMode(w) != MeasureSpec.EXACTLY);
			setMeasuredDimension(free ? 0 : MeasureSpec.getSize(w), MeasureSpec.getSize(h));
		}

		/** Kalan yol: {@code at} metreden sona. Yarım nokta bile kaymadıysa yeniden çizilmez. */
		void set(YoldaRoute.Plan plan, int at) {
			int left = Math.max(1, plan.meters() - at);
			if ((plan == this.plan) && ((long) Math.abs(at - from) * getWidth() < left / 2)) return;
			this.plan = plan;
			from = at;
			invalidate();
		}

		@Override
		protected void onDraw(@NonNull Canvas c) {
			float w = getWidth(), h = getHeight(), k = w / Math.max(1, plan.meters() - from);
			c.drawColor(plan.live() ? 0xFF4ADE80 : accent);
			for (YoldaRoute.Jam j : plan.jams()) {
				if (j.to() <= from) continue;
				float l = Math.max(0, (j.from() - from) * k);
				p.setColor(YoldaMap.jam(j.level()));
				c.drawRect(l, 0, Math.max(l + h, (j.to() - from) * k), h, p);
			}
			for (YoldaRoute.Stop s : plan.stops()) {
				if (s.at() <= from) continue;
				float x = Math.min(w - h, Math.max(h, (s.at() - from) * k));
				p.setColor(0xFF15151A);
				c.drawRect(x - h, 0, x + h, h, p);
				p.setColor(0xFFFFFFFF);
				c.drawCircle(x, h / 2, h / 2, p);
			}
		}
	}

	// ---- sürüş ----

	private void start(YoldaRoute.Plan p) {
		Context ctx = requireContext();
		if (YoldaRouteRadars.parseLatLon(target) == null) YoldaRouteRadars.onDestination(ctx, target); // rotanın resmi radarları
		along = picking = false;
		via = new ArrayList<>();
		mode = Mode.DRIVE; // başlarken gelen ilk bilgi sürüş ekranına
		if (YoldaMapsNav.fromMaps()) YoldaGuide.follow(ctx, p, targetName); // Haritalar da konuşuyor: iki ses olmasın
		else YoldaGuide.start(ctx, p, targetName);
		show(YoldaGuide.active() ? Mode.DRIVE : Mode.EXPLORE);
	}

	/** Sürüş sayfası Haritalar'ın yolculuğu için mi kuruldu (düğmeleri azdır). */
	private boolean asMaps;
	/** Sayfa varış için mi kuruldu: yolla ilgili düğmelerin yerinde otopark. */
	private boolean asThere;

	private void drive(Context ctx) {
		asMaps = YoldaGuide.following();
		asThere = YoldaGuide.there();
		YoldaRoute.Plan p = YoldaGuide.plan();
		if ((p == null) || (map == null)) return;
		int m = edge(), top = header(), bot = footer(), w = root.getWidth();
		boolean wide = wide();
		LinearLayout col = YoldaKit.vbox(ctx);
		LinearLayout turn = YoldaKit.hbox(ctx);
		turn.setPadding(dp(14), dp(10), dp(18), dp(10));
		turn.setMinimumHeight(dp(84));
		glass(turn, 24);
		int tw = turnW();
		boolean slim = tw < dp(310); // çıkış numarası mesafenin yanına sığmaz: okun altına
		turnIcon = new ImageView(ctx);
		LinearLayout ic = YoldaKit.vbox(ctx);
		ic.setGravity(Gravity.CENTER_HORIZONTAL);
		ic.addView(turnIcon, new LinearLayout.LayoutParams(dp(56), dp(56)));
		turn.addView(ic, new LinearLayout.LayoutParams(-2, -2));
		LinearLayout tx = YoldaKit.vbox(ctx);
		turnDist = YoldaKit.one(ctx, "", 34, true, 0xFFFFFFFF);
		turnDist.setFontFeatureSettings("tnum");
		turnRoad = YoldaKit.text(ctx, "", 17, true, 0xE6FFFFFF);
		turnRoad.setMaxLines(2);
		turnRoad.setEllipsize(TextUtils.TruncateAt.END);
		LinearLayout dr = YoldaKit.hbox(ctx);
		dr.addView(turnDist);
		turnGate = YoldaKit.one(ctx, "", slim ? 15 : 17, true, 0xFFFFFFFF);
		turnGate.setPadding(dp(slim ? 7 : 10), dp(3), dp(slim ? 7 : 10), dp(3));
		GradientDrawable gg = new GradientDrawable();
		gg.setCornerRadius(dp(9));
		gg.setColor(0xFF12804A); // otoyol levhasının yeşili
		gg.setStroke(Math.max(1, dp(1)), 0xB3FFFFFF);
		turnGate.setBackground(gg);
		turnGate.setVisibility(View.GONE);
		LinearLayout.LayoutParams gtl = new LinearLayout.LayoutParams(-2, -2);
		if (slim) {
			gtl.topMargin = dp(4);
			ic.addView(turnGate, gtl);
		} else {
			gtl.leftMargin = dp(12);
			dr.addView(turnGate, gtl);
		}
		tx.addView(dr);
		tx.addView(turnRoad);
		LinearLayout.LayoutParams tl = new LinearLayout.LayoutParams(0, -2, 1f);
		tl.leftMargin = dp(12);
		turn.addView(tx, tl);
		lanes = new me.aap.fermata.ui.view.YoldaLanes(ctx, YoldaMap.glow(ctx));
		lanes.setVisibility(View.GONE);
		LinearLayout.LayoutParams lnl = new LinearLayout.LayoutParams(-1, dp(38));
		lnl.topMargin = dp(6);
		tx.addView(lanes, lnl);
		col.addView(turn, new LinearLayout.LayoutParams(-1, -2));
		turnBox = turn;
		thereBox = null;
		turnThen = YoldaKit.text(ctx, "", 14, true, 0xFFFFFFFF);
		turnThen.setMaxLines(2); // dikey telefonda yoğunluğun dakikası kesiliyordu
		turnThen.setPadding(dp(16), dp(8), dp(16), dp(8));
		glass(turnThen, 18);
		LinearLayout.LayoutParams hl = new LinearLayout.LayoutParams(-2, -2);
		hl.topMargin = dp(6);
		LinearLayout thenRow = null; // dar ekranda radar mesafesi dönüş kartının altında, sağda
		if (wide || along) col.addView(turnThen, hl);
		else {
			thenRow = YoldaKit.hbox(ctx);
			FrameLayout hold = new FrameLayout(ctx);
			hold.addView(turnThen, new FrameLayout.LayoutParams(-2, -2));
			thenRow.addView(hold, new LinearLayout.LayoutParams(0, -2, 1f));
			LinearLayout.LayoutParams rw = new LinearLayout.LayoutParams(-1, -2);
			rw.topMargin = dp(6);
			col.addView(thenRow, rw);
		}
		over.addView(col, at(tw, -2, Gravity.TOP | Gravity.START, m, top, 0, 0));

		// düğmeler altta yan yana: genişte varış çubuğunun sağında, dar ekranda üstünde (kullanıcı isteği 31 Ara)
		LinearLayout side = YoldaKit.hbox(ctx);
		boolean mute = YoldaGuide.muted(ctx);
		if (!asThere) sideAdd(ctx, side, mute ? R.drawable.yi_volume_off : R.drawable.yi_volume, mute ? "Sesli tarifi aç" : "Sesli tarifi kapat", v -> {
			YoldaGuide.mute(ctx, !YoldaGuide.muted(ctx));
			boolean off = YoldaGuide.muted(ctx);
			((ImageView) v).setImageResource(off ? R.drawable.yi_volume_off : R.drawable.yi_volume);
			v.setContentDescription(off ? "Sesli tarifi aç" : "Sesli tarifi kapat");
		});
		if (asThere) {
			routesBtn = null;
			if (!targetLabel().toLowerCase(new Locale("tr")).contains("otopark")) sideAdd(ctx, side, R.drawable.yi_parking, "Yakındaki otoparklar", v -> {
				if (YoldaGuide.following()) YoldaMapsSync.userStopped();
				YoldaGuide.stop();
				nearby(KINDS[1]);
			});
		} else if (!YoldaGuide.following()) {
			routesBtn = sideAdd(ctx, side, R.drawable.yi_routes, "Başka yollar", v -> YoldaGuide.others(ctx));
			sideAdd(ctx, side, R.drawable.yi_add_location, "Yol üstünde ara, durak ekle", v -> alongOpen(-1));
		} else routesBtn = null;
		recenter = round(ctx, R.drawable.yi_locate, "Ortala", v -> follow.run());
		if (!along) {
			if (wide) over.addView(recenter, at(-2, -2, Gravity.TOP | Gravity.END, 0, second(), m, 0)); // radar mesafesinin altında
			over.addView(side, at(-2, -2, Gravity.BOTTOM | Gravity.END, 0, 0, m, bot + (wide ? 0 : (lowH(56) + gap()))));
			if (!wide) side.setTag(YoldaStyle.KEEP_CLEAR);
		}
		recenter.setVisibility(View.GONE);
		turnCol = col;
		col.setTag(YoldaStyle.DRIVE_CARD);
		col.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
			if ((b != ob) || (r != or)) v.post(this::carRoom);
		});
		sideBox = side;
		whole = false;
		offerBox = YoldaKit.vbox(ctx);
		offerBox.setPadding(dp(16), dp(12), dp(12), dp(12));
		offerBox.setClickable(true);
		offerBox.setVisibility(View.GONE);
		offerBox.setTag(YoldaStyle.KEEP_BESIDE);
		glass(offerBox, 24);
		shownOffer = null;
		LinearLayout.LayoutParams ofl = new LinearLayout.LayoutParams(-1, -2);
		ofl.topMargin = dp(6);
		col.addView(offerBox, ofl);

		shareBox = YoldaKit.vbox(ctx);
		shareBox.setPadding(dp(16), dp(12), dp(12), dp(12));
		shareBox.setClickable(true);
		shareBox.setVisibility(View.GONE);
		glass(shareBox, 24);
		LinearLayout.LayoutParams shl = new LinearLayout.LayoutParams(-1, -2);
		shl.topMargin = dp(6);
		col.addView(shareBox, shl);

		LinearLayout pill = YoldaKit.hbox(ctx);
		pill.setPadding(dp(20), 0, dp(4), 0);
		glass(pill, 28);
		pill.setClickable(true);
		pill.setContentDescription("Kalan yolun tamamını göster");
		restPill = pill;
		pill.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			if (YoldaGuide.there()) {
				if (YoldaGuide.following()) YoldaMapsSync.userStopped();
				YoldaGuide.stop();
			} else if (!map.isFollowing()) follow.run();
			else rest(pill);
		});
		eta = YoldaKit.one(ctx, "", 20, true, 0xFFFFFFFF);
		left = YoldaKit.one(ctx, "", 16, true, 0xE6FFFFFF);
		eta.setFontFeatureSettings("tnum");
		left.setFontFeatureSettings("tnum");
		LinearLayout sum = YoldaKit.vbox(ctx), nums = YoldaKit.hbox(ctx);
		nums.addView(eta);
		LinearLayout.LayoutParams ll = new LinearLayout.LayoutParams(-2, -2);
		ll.leftMargin = dp(14);
		nums.addView(left, ll);
		sum.addView(nums);
		restBar = new Bar(ctx, p, accent(ctx));
		restBar.setTag("trafik_seridi");
		restBar.snug = true;
		LinearLayout.LayoutParams rl = new LinearLayout.LayoutParams(-1, dp(5));
		rl.topMargin = dp(4);
		sum.addView(restBar, rl);
		LinearLayout.LayoutParams sl = new LinearLayout.LayoutParams(0, -2, 1f); // uzun yolda sıkışınca düğme değil yazı küçülür
		sl.rightMargin = dp(8);
		YoldaKit.shrinkable(left);
		pill.addView(sum, sl);
		if (!YoldaGuide.following() && !along) { // dar ekranda kapsüle sığmaz: üstündeki sıraya; panel açıkken yer yok
			View.OnClickListener sh = v -> share(shareBox.getVisibility() != View.VISIBLE);
			if (wide) pill.addView(YoldaKit.round(ctx, R.drawable.yi_send, "Varışını paylaş", YoldaKit.Kind.GHOST, 48, sh));
			else sideAdd(ctx, side, R.drawable.yi_send, "Varışını paylaş", sh);
		}
		if (!wide && !along) { // dar ekranda sıranın başında: sağdaki düğmeler yerinden oynamaz
			side.addView(recenter, 0);
			((LinearLayout.LayoutParams) recenter.getLayoutParams()).rightMargin = dp(8);
		}
		pill.addView(YoldaKit.round(ctx, R.drawable.yi_close, "Yol tarifini bitir", YoldaKit.Kind.GHOST, 48, v -> {
			if (YoldaGuide.following()) YoldaMapsSync.userStopped();
			mirrorOff = false;
			YoldaGuide.stop();
		}));
		if (!along || wide) over.addView(pill, at(-2, lowH(56), Gravity.BOTTOM | Gravity.START, m, 0,
				(wide && !along) ? (m + side.getChildCount() * dp(sideSize() + 8) + dp(2)) : 0, bot));

		camPill = YoldaKit.one(ctx, "", 16, true, 0xFFFFFFFF);
		camPill.setGravity(Gravity.CENTER);
		camPill.setPadding(dp(16), 0, dp(18), 0);
		GradientDrawable cg = new GradientDrawable();
		cg.setCornerRadius(dp(26));
		cg.setColor(0xF0B3261E);
		YoldaGlass.paint(camPill, cg);
		Drawable cd = ctx.getDrawable(R.drawable.yi_camera);
		if (cd != null) {
			cd = cd.mutate();
			cd.setTint(0xFFFFFFFF);
			cd.setBounds(0, 0, dp(22), dp(22));
			camPill.setCompoundDrawablesRelative(cd, null, null, null);
			camPill.setCompoundDrawablePadding(dp(8));
		}
		if (thenRow != null) {
			LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(-2, topH(48));
			cl.leftMargin = dp(8);
			thenRow.addView(camPill, cl);
		} else if (!along) {
			camPill.setTag(YoldaStyle.KEEP_CLEAR);
			over.addView(camPill, at(-2, topH(52), Gravity.TOP | Gravity.END, 0, top, m, 0));
		}
		map.setCredit(grid() ? -dp(12) : 0, bot - dp(grid() ? 4 : 8));
		map.setCover(0);
		map.drive(p, YoldaGuide::position);
		fillDrive();
	}

	// ---- Google Haritalar'ın tarifi (hedef bilinmiyor) ----

	/** Kullanıcı aramaya geçti: bu ziyarette harita görünümüne kendiliğinden dönülmez. */
	private boolean mirrorOff;
	@Nullable
	private android.graphics.Bitmap mirrorArrow;

	private boolean mirrors() {
		return YoldaMapsNav.fromMaps() && !mirrorOff;
	}

	private void mirror(Context ctx) {
		int m = edge(), top = header(), bot = footer(), w = root.getWidth();
		boolean wide = wide();
		LinearLayout turn = YoldaKit.hbox(ctx);
		turn.setPadding(dp(14), dp(10), dp(18), dp(10));
		turn.setMinimumHeight(dp(84));
		glass(turn, 24);
		turnIcon = new ImageView(ctx);
		turnIcon.setScaleType(ImageView.ScaleType.FIT_CENTER);
		turn.addView(turnIcon, new LinearLayout.LayoutParams(dp(56), dp(56)));
		LinearLayout tx = YoldaKit.vbox(ctx);
		turnDist = YoldaKit.one(ctx, "", 34, true, 0xFFFFFFFF);
		turnRoad = YoldaKit.text(ctx, "", 17, true, 0xE6FFFFFF);
		turnRoad.setMaxLines(2);
		turnRoad.setEllipsize(TextUtils.TruncateAt.END);
		tx.addView(turnDist);
		tx.addView(turnRoad);
		LinearLayout.LayoutParams tl = new LinearLayout.LayoutParams(0, -2, 1f);
		tl.leftMargin = dp(12);
		turn.addView(tx, tl);
		int tw = turnW();
		over.addView(turn, at(tw, -2, Gravity.TOP | Gravity.START, m, top, 0, 0));
		LinearLayout side = YoldaKit.vbox(ctx);
		side.addView(round(ctx, R.drawable.yi_search, "Hedef ara", v -> {
			mirrorOff = true;
			show(Mode.EXPLORE);
			if (map != null) map.center(true);
		}));
		recenter = round(ctx, R.drawable.yi_locate, "Ortala", v -> follow.run());
		((LinearLayout.LayoutParams) recenter.getLayoutParams()).topMargin = step();
		recenter.setVisibility(View.GONE);
		side.addView(recenter);
		over.addView(side, at(-2, -2, Gravity.TOP | Gravity.END, 0, top, m, 0));
		LinearLayout pill = YoldaKit.hbox(ctx);
		pill.setPadding(dp(20), dp(grid() ? 4 : 8), dp(20), dp(grid() ? 4 : 8));
		glass(pill, 28);
		LinearLayout two = YoldaKit.vbox(ctx);
		eta = YoldaKit.one(ctx, "", 18, true, 0xFFFFFFFF);
		left = YoldaKit.one(ctx, "Tarif Google Haritalar'dan", 13, false, 0xD9FFFFFF);
		two.addView(eta);
		two.addView(left);
		pill.addView(two);
		over.addView(pill, at(-2, lowH(60), Gravity.BOTTOM | Gravity.START, m, 0, m, bot));
		if (map != null) {
			map.setCredit(grid() ? -dp(12) : 0, bot - dp(grid() ? 4 : 8));
			map.roam(YoldaGuide::roam);
		}
		fillMirror();
	}

	private void fillMirror() {
		YoldaMapsNav.Guide g = YoldaMapsNav.guide();
		if ((g == null) || (turnIcon == null) || (mode != Mode.MIRROR)) return;
		int t = YoldaMapsNav.turnOf(g.street());
		if (g.arrow() != null) {
			if (g.arrow() != mirrorArrow) turnIcon.setImageBitmap(g.arrow());
		} else turnIcon.setImageDrawable(new YoldaTurn(new YoldaRoute.Step(g.meters(), t * 90, 0, "", false), YoldaMap.glow(requireContext())));
		mirrorArrow = g.arrow();
		turnDist.setText(g.dist());
		turnRoad.setText(g.street());
		turnRoad.setVisibility(g.street().isEmpty() ? View.GONE : View.VISIBLE);
		eta.setText((g.eta() == null) ? "Yoldasın" : g.eta());
	}

	/** Haritalar'ın tarifi başladı, değişti ya da bitti. */
	private void onMaps() {
		if (!live || (map == null) || !isAdded()) return;
		if (YoldaMapsNav.guide() == null) mirrorOff = false;
		if (mode == Mode.MIRROR) {
			if (YoldaMapsNav.fromMaps()) fillMirror();
			else if (!YoldaGuide.active()) {
				map.center(true);
				show(Mode.EXPLORE);
			}
		} else if ((mode == Mode.EXPLORE) && mirrors() && typed.isEmpty() && ((input == null) || !input.hasFocus())) show(Mode.MIRROR);
	}

	/** Şeritler dönüşe bu kadar kala görünür (m). */
	private static final int LANES_FROM = 1500;

	private void fillDrive() {
		YoldaRoute.Plan p = YoldaGuide.plan();
		if ((turnIcon == null) || (p == null) || (map == null)) return;
		Context ctx = requireContext();
		if (whole && restOver()) follow.run();
		YoldaRoute.Step s = YoldaGuide.next();
		int at = YoldaGuide.progress();
		fillOffer(ctx);
		thereCard(ctx, YoldaGuide.there());
		if (YoldaGuide.there()) {
			fillThere(ctx, p);
			return;
		}
		if (YoldaGuide.rerouting()) {
			turnDist.setText("Yeni yol");
			turnRoad.setText("Yoldan çıktın, yeniden hesaplanıyor");
			turnThen.setVisibility(View.GONE);
			if (turnGate != null) turnGate.setVisibility(View.GONE);
			if (lanes != null) lanes.setVisibility(View.GONE);
			return;
		}
		if (lanes != null) { // şeritler dönüşe yaklaşınca
			boolean on = (s != null) && !s.lanes().isEmpty() && (s.at() - at < LANES_FROM);
			if (on) lanes.set(s.lanes());
			lanes.setVisibility(on ? View.VISIBLE : View.GONE);
		}
		if ((s != null) && (turnGate != null)) {
			turnGate.setText(s.gate());
			turnGate.setContentDescription("Çıkış " + s.gate());
			turnGate.setVisibility((s.gate().isEmpty() || (s.at() - at > 3000)) ? View.GONE : View.VISIBLE);
		}
		if ((s != null) && (s != shownStep)) {
			shownStep = s;
			turnIcon.setImageDrawable(new YoldaTurn(s, YoldaMap.glow(ctx)));
			turnRoad.setText(s.arrive() ? targetLabel() : s.stop() ? ("Durak · " + s.road()) : s.road().isEmpty() ? YoldaRoute.verb(s) : s.road());
			turnIcon.setContentDescription(YoldaRoute.verb(s));
			map.setTurn(s);
			YoldaRoute.Step t = YoldaRoute.next(p, s.at());
			boolean soon = (t != null) && (t.at() - s.at() < 350) && !s.arrive() && (!along || wide()); // dar ekranda yeri panelin
			thenText = null;
			if (soon) {
				String v = YoldaRoute.verb(t);
				thenText = "Ardından " + (t.arrive() ? (YoldaRoute.side(p).isEmpty() ? "hedefindesin" : ("hedefin " + YoldaRoute.side(p))) : (v.substring(0, 1).toLowerCase(new Locale("tr")) + v.substring(1)));
			} else if (s.arrive() && (!along || wide()) && !YoldaRoute.side(p).isEmpty()) thenText = "Hedefin " + YoldaRoute.side(p);
		}
		// dönüş yakın değilse öndeki yoğunluk, yakınsa ardındaki dönüş
		YoldaRoute.Slow z = (along && !wide()) ? null : YoldaRoute.slow(p, at);
		String jam = ((z != null) && (z.from() - at <= 3000)) ? YoldaRoute.slowText(z, at).replace(" dk", "\u00a0dk") : null; // satır sayıyla birimi arasından bölünmesin
		String then = ((jam != null) && ((thenText == null) || ((s != null) && (s.at() - at > 400)))) ? jam : thenText;
		if (YoldaGuide.lost()) then = "Konum yok · yaklaşık yer"; // tünel
		turnThen.setTag(then != null);
		if ((then != null) && !then.contentEquals(turnThen.getText())) turnThen.setText(then);
		turnThen.setVisibility(((then != null) && (shownOffer == null) && ((shareBox == null) || (shareBox.getVisibility() != View.VISIBLE))) ? View.VISIBLE : View.GONE);
		turnDist.setText(YoldaRoute.dist((s == null) ? YoldaGuide.left() : (s.at() - at)));
		int apart = YoldaGuide.apart();
		if (apart > 0) { // otopark, site içi: yolun başına noktalı çizgi götürür
			shownStep = null;
			turnDist.setText(YoldaRoute.dist(apart));
			turnRoad.setText("Önce yola çık");
			turnThen.setVisibility(View.GONE);
			if (turnGate != null) turnGate.setVisibility(View.GONE);
			if (lanes != null) lanes.setVisibility(View.GONE);
		}
		fillSpeed();
		eta.setText(YoldaGuide.arrival());
		eta.setTextColor(YoldaGuide.delayed() ? 0xFFFFC46B : 0xFFFFFFFF);
		left.setText(YoldaRoute.time(YoldaGuide.seconds()) + "   " + YoldaRoute.dist(YoldaGuide.left()));
		if (restBar != null) {
			restBar.setVisibility((p.live() || !p.jams().isEmpty()) ? View.VISIBLE : View.GONE); // trafik bilinmiyorken düz çizgi bir şey söylemez
			restBar.set(p, at);
		}
		YoldaRoute.Cam c = YoldaGuide.cam();
		int cm = (c == null) ? Integer.MAX_VALUE : (c.at() - at);
		camPill.setVisibility(((cm <= 10_000) && !whole) ? View.VISIBLE : View.GONE);
		driveCredit();
		if (cm <= 10_000) {
			camPill.setText(YoldaRoute.dist(cm));
			camPill.setContentDescription("Sıradaki radar " + YoldaRoute.dist(cm));
		}
	}

	/** Varıldı: kart durur, kullanıcı kapatana dek tarif bitmez. */
	private void fillThere(Context ctx, YoldaRoute.Plan p) {
		if (!"Hedefe vardın".contentEquals(String.valueOf(turnIcon.getContentDescription()))) {
			turnIcon.setImageDrawable(new YoldaTurn(new YoldaRoute.Step(p.meters(), 0, 0, "", true), YoldaMap.glow(ctx)));
			turnIcon.setContentDescription("Hedefe vardın");
			shownStep = null;
			map.setTurn(null);
		}
		int m = YoldaGuide.left();
		String side = YoldaRoute.side(p);
		turnDist.setText("Vardın");
		turnRoad.setText(targetLabel());
		String then = (m > 150) ? ("Hedefin " + YoldaRoute.dist(m) + " uzakta") : side.isEmpty() ? null : ("Hedefin " + side);
		turnThen.setTag(then != null);
		if (then != null) turnThen.setText(then);
		turnThen.setVisibility((then != null) ? View.VISIBLE : View.GONE);
		if (turnGate != null) turnGate.setVisibility(View.GONE);
		if (lanes != null) lanes.setVisibility(View.GONE);
		camPill.setVisibility(View.GONE);
		restBar.setVisibility(View.GONE);
		eta.setText("Yolculuğu bitir");
		eta.setTextColor(0xFFFFFFFF);
		left.setText("");
		fillSpeed();
		driveCredit();
	}

	private View turnBox;
	/** "Arabam" açıkken varınca dönüş kartının yerine gelen özet. */
	@Nullable
	private View thereBox;

	private void thereCard(Context ctx, boolean on) {
		if ((turnBox == null) || !(turnBox.getParent() instanceof LinearLayout col)) return;
		YoldaGuide.Summary s = on ? YoldaGuide.summary() : null;
		int w = (col.getWidth() > 0) ? col.getWidth() : col.getLayoutParams().width, room = root.getHeight() - header() - footer() - lowH(60) - gap() * 2 - (wide() ? 0 : (dp(sideSize()) + gap()));
		if ((s == null) || (w < dp(230)) || (room < dp(150)) || !me.aap.fermata.ui.view.YoldaCarArt.isOn(ctx, me.aap.fermata.ui.view.YoldaCarArt.CARDS)) {
			if (thereBox != null) col.removeView(thereBox);
			thereBox = null;
			turnBox.setVisibility(View.VISIBLE);
			return;
		}
		turnBox.setVisibility(View.GONE);
		if (thereBox != null) return;
		LinearLayout b = YoldaKit.vbox(ctx);
		b.setPadding(dp(18), dp(12), dp(14), dp(12));
		glass(b, 24);
		FrameLayout top = new FrameLayout(ctx);
		int ch = Math.max(dp(74), Math.min(Math.round((w - dp(32)) * .55f * .57f), room - dp(96)));
		int cw = Math.min(Math.round(ch / .57f), Math.round((w - dp(32)) * .64f));
		top.addView(new me.aap.fermata.ui.view.YoldaCarView(ctx, me.aap.fermata.ui.view.YoldaCarArt.HERO, true, true), new FrameLayout.LayoutParams(cw, ch, Gravity.END | Gravity.BOTTOM));
		LinearLayout t = YoldaKit.vbox(ctx);
		t.addView(YoldaKit.one(ctx, "Vardın", 28, true, 0xFFFFFFFF));
		t.addView(YoldaKit.one(ctx, targetLabel(), 16, true, 0xE6FFFFFF));
		t.addView(YoldaKit.one(ctx, new java.text.SimpleDateFormat("HH:mm", Locale.ROOT).format(new java.util.Date(s.at())), 15, false, 0xCCFFFFFF));
		top.addView(t, new FrameLayout.LayoutParams(Math.max(dp(110), w - dp(32) - cw + dp(18)), -2, Gravity.TOP | Gravity.START));
		b.addView(top, new LinearLayout.LayoutParams(-1, -2));
		LinearLayout r = YoldaKit.hbox(ctx);
		stat(ctx, r, YoldaDriveCore.distText(s.meters()), "yol");
		if (s.ms() >= 60_000) stat(ctx, r, YoldaCardStats.elapsed(s.ms()), "süre");
		String ty = YoldaFuel.type(ctx);
		double lira = YoldaFuel.cost(s.meters(), YoldaFuel.consumption(ctx), (double) YoldaFuelLocal.price(ctx, ty, YoldaFuel.cached(ctx))[0]);
		if (!Double.isNaN(lira) && (lira >= 1)) stat(ctx, r, "≈ " + Math.round(lira) + " TL", "yakıt");
		if (s.score() >= 0) stat(ctx, r, String.valueOf(s.score()), "puan");
		LinearLayout.LayoutParams rl = new LinearLayout.LayoutParams(-1, -2);
		rl.topMargin = dp(8);
		b.addView(r, rl);
		b.setContentDescription("Vardın: " + targetLabel() + ", " + YoldaDriveCore.distText(s.meters()));
		thereBox = b;
		col.addView(b, 0, new LinearLayout.LayoutParams(-1, -2));
	}

	private static void stat(Context ctx, LinearLayout r, String big, String small) {
		LinearLayout c = YoldaKit.vbox(ctx);
		TextView b = YoldaKit.one(ctx, big, 18, true, 0xFFFFFFFF);
		YoldaKit.shrinkable(b);
		c.addView(b);
		c.addView(YoldaKit.one(ctx, small, 13, false, 0xCCFFFFFF));
		LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(0, -2, 1f);
		if (r.getChildCount() > 0) l.leftMargin = Math.round(6 * ctx.getResources().getDisplayMetrics().density);
		r.addView(c, l);
	}

	/** Varışını paylaş kartı; seçim yapılmazsa kendiliğinden kapanır. */
	@Nullable
	private LinearLayout shareBox;
	private final Runnable shareEnd = () -> share(false);

	private void share(boolean on) {
		LinearLayout b = shareBox;
		if ((b == null) || (root == null) || !isAdded()) return;
		root.removeCallbacks(shareEnd);
		if (!on) {
			if (b.getVisibility() == View.GONE) return;
			b.setVisibility(View.GONE);
			if (turnThen != null) turnThen.setVisibility((Boolean.TRUE.equals(turnThen.getTag()) && (shownOffer == null)) ? View.VISIBLE : View.GONE);
			return;
		}
		if (YoldaGuide.plan() == null) return;
		if (whole) follow.run(); // kart yol görünümünde gizli
		Context ctx = requireContext();
		String s = YoldaArrive.text(targetLabel(), YoldaGuide.arrival(), YoldaRoute.dist(YoldaGuide.left()), YoldaGuide.there());
		boolean car = getActivityDelegate().isCarActivityNotMirror();
		YoldaMessages.Msg m = YoldaQuickMsg.replyTarget(YoldaMessages.last, System.currentTimeMillis());
		b.removeAllViews();
		b.addView(YoldaKit.text(ctx, s.replaceAll("(\\d) (km|m)\\b", "$1\u00a0$2"), 16, true, 0xFFFFFFFF)); // sayı birimiyle aynı satırda
		LinearLayout r = YoldaKit.hbox(ctx);
		TextView any = YoldaKit.pill(ctx, car ? "Telefonda seç" : "Kişi seç", (m == null) ? YoldaKit.Kind.PRIMARY : YoldaKit.Kind.GHOST, 0, v -> {
			share(false);
			boolean ok = car ? YoldaArrive.toPhone(ctx, s) : YoldaArrive.pick(ctx, s);
			if (car || !ok) YoldaStyle.toast(ctx, !ok ? (car ? "Telefonda bildirim izni kapalı" : "Paylaşım açılamadı") : "Telefonuna bildirim geldi: dokun, kişiyi seç");
		});
		any.setPadding(dp(10), 0, dp(10), 0);
		if (m != null) {
			TextView to = YoldaKit.pill(ctx, "Yanıtla: " + m.sender(), YoldaKit.Kind.PRIMARY, 0, v -> {
				share(false);
				YoldaStyle.toast(ctx, YoldaMessages.reply(ctx, s));
			});
			to.setPadding(dp(10), 0, dp(10), 0);
			r.addView(to, new LinearLayout.LayoutParams(0, dp(52), 1.3f));
		}
		LinearLayout.LayoutParams al = new LinearLayout.LayoutParams(0, dp(52), 1f);
		if (m != null) al.leftMargin = dp(8);
		r.addView(any, al);
		LinearLayout.LayoutParams xl = new LinearLayout.LayoutParams(dp(48), dp(48));
		xl.leftMargin = dp(4);
		r.addView(YoldaKit.round(ctx, R.drawable.yi_close, "Paylaşma", YoldaKit.Kind.GHOST, 48, v -> share(false)), xl);
		LinearLayout.LayoutParams rl = new LinearLayout.LayoutParams(-1, dp(52));
		rl.topMargin = dp(10);
		b.addView(r, rl);
		turnThen.setVisibility(View.GONE);
		b.setVisibility(View.VISIBLE);
		root.postDelayed(shareEnd, 20_000);
	}

	@VisibleForTesting
	void shareForTest() {
		share(true);
	}

	/** Sürerken önerilen yol: kartta farkı ve iki düğmesi, haritada yeşil çizgisi. */
	private void fillOffer(Context ctx) {
		if ((offerBox == null) || (map == null)) return;
		if (routesBtn != null) routesBtn.setAlpha(YoldaGuide.looking() ? .45f : 1);
		YoldaGuide.Offer o = YoldaGuide.offer();
		map.setOffer((o == null) ? null : o.plan());
		if (o == shownOffer) return;
		shownOffer = o;
		if (o != null) share(false); // önerinin süresi var: yeri onun
		offerBox.removeAllViews();
		offerBox.setVisibility((o == null) ? View.GONE : View.VISIBLE);
		if (o == null) {
			turnThen.setVisibility(Boolean.TRUE.equals(turnThen.getTag()) ? View.VISIBLE : View.GONE);
			return;
		}
		turnThen.setVisibility(View.GONE); // ikisi birden küçük ekrana sığmaz
		YoldaRoute.Plan p = o.plan();
		YoldaRoute.Stop added = o.added(); // en öne girmemiş olabilir
		boolean stop = added != null, shut = !stop && !o.asked() && (YoldaGuide.plan() != null) && YoldaRoute.closed(YoldaGuide.plan(), YoldaGuide.progress());
		offerBox.addView(YoldaKit.text(ctx, stop ? longer(o.gain()) : shut ? ("Önün kapalı · " + difference(o.gain())) : difference(o.gain()), shut ? 17 : 19, true, 0xFFFFFFFF));
		String paid = toll(p, true);
		if (stop) offerBox.addView(YoldaKit.text(ctx, added.name() + (wide() ? " · " : "\n") + YoldaRoute.dist(added.at()) + " sonra · varış " + YoldaRoute.arrive(p.seconds()),
				15, false, 0xE6FFFFFF));
		else offerBox.addView(YoldaKit.text(ctx, (p.via().isEmpty() ? "" : (p.via() + (wide() ? " · " : "\n"))) + (wide() ? (YoldaRoute.dist(p.meters()) + " · ") : "") + "varış " + YoldaRoute.arrive(p.seconds())
				+ ((paid == null) ? "" : p.paid() ? " · ücretli" : " · ücretsiz"), 15, false, 0xE6FFFFFF));
		LinearLayout b = YoldaKit.hbox(ctx);
		TextView yes = YoldaKit.pill(ctx, stop ? "Ekle" : "Bu yola geç", YoldaKit.Kind.PRIMARY, 0, v -> YoldaGuide.accept(ctx));
		yes.setPadding(dp(10), 0, dp(10), 0);
		b.addView(yes, new LinearLayout.LayoutParams(0, dp(52), stop ? 1 : 1.5f));
		LinearLayout.LayoutParams kl = new LinearLayout.LayoutParams(0, dp(52), 1f);
		kl.leftMargin = dp(8);
		b.addView(YoldaKit.pill(ctx, stop ? "Vazgeç" : "Kal", YoldaKit.Kind.GHOST, 0, v -> YoldaGuide.refuse()), kl);
		LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(-1, dp(52));
		bl.topMargin = dp(10);
		offerBox.addView(b, bl);
		if (YoldaMotion.motionOn()) {
			offerBox.setAlpha(0);
			offerBox.animate().alpha(1).setDuration(260).start();
		}
	}

	/** Durağın yolu ne kadar uzattığı. */
	static String longer(int gain) {
		int m = Math.round(-gain / 60f);
		return (m <= 0) ? "Yolu uzatmaz" : (YoldaRoute.time(m * 60) + " uzatır");
	}

	/** Kalan yolun tamamı gösteriliyor: yalnız varış çubuğu kalır, harita bütün ekranda. */
	private boolean whole;
	@Nullable
	private YoldaRoute.Step wholeAt;
	@Nullable
	private View turnCol, sideBox, restPill;
	/** Dönüşe bu kadar kala (m) kart kendiliğinden geri gelir. */
	private static final int WHOLE_TO = 200;

	/** Haritanın kaynak yazısı alttaki düğmelerin arkasında kalmaz: onların üstünde. */
	private void driveCredit() {
		if (map == null) return;
		if (picking) return; // yer seçerken alttaki kart kendi payını verdi
		if (along && (mode == Mode.DRIVE)) { // durak paneli: araç oku da kaynak yazısı da panelin arkasında kalıyordu
			int low = footer() + (wide() ? lowH(56) : panelH());
			map.setFloor(low);
			map.setCredit(wide() ? (panelW() + edge()) : 0, low);
			return;
		}
		boolean up = (sideBox != null) && (sideBox.getParent() != null) && (sideBox.getVisibility() == View.VISIBLE);
		map.setFloor(footer() + lowH(56) + ((up && !wide()) ? (gap() + dp(sideSize())) : 0));
		if (!grid() && !wide()) { // dikey telefon: düğmelerin üstünde; ortalama hız kutuyu genişletince onun da üstünde
			boolean far = (speedPill != null) && (speedPill.getVisibility() == View.VISIBLE) && speedPill.isLong();
			map.setCredit(0, footer() + lowH(56) + (up ? (gap() + dp(sideSize())) : 0) + (far ? (gap() + dp(60)) : 0));
			return;
		}
		up &= wide();
		map.setCredit(grid() ? -dp(12) : 0, up ? (footer() + lowH(56)) : (footer() - dp(grid() ? 4 : 8)));
	}

	/**
	 * Yeni yol sorusu ya da paylaşım kartı açıkken araç oku onların altında kalmaz: genişte yanındaki boşluğa kayar, kareye
	 * yakın ekranda kartla varış çubuğunun arasına iner (düğmeler o sırada çekilir).
	 */
	private void carRoom() {
		if ((map == null) || (root == null) || !isAdded() || (turnCol == null) || !turnCol.isAttachedToWindow()) return;
		View ask = null;
		for (View v : new View[]{offerBox, shareBox}) if ((v != null) && (v.getVisibility() == View.VISIBLE) && (v.getHeight() > 0)) ask = v;
		float cover = edge() + dp(12) + Math.min(dp(380), root.getWidth() - 2 * edge() - dp(64));
		boolean beside = wide() && (root.getWidth() - cover >= dp(110));
		boolean stop = along && (mode == Mode.DRIVE); // durak paneli açık: ok dönüş kartının altındaki boşlukta
		map.setCover(((ask == null) || !beside || stop) ? 0 : cover);
		map.setRoof(stop ? turnCol.getBottom() : ((ask == null) || beside) ? 0 : (turnCol.getTop() + ask.getBottom()));
		if ((sideBox != null) && !whole && grid() && !wide()) sideBox.setVisibility((ask != null) ? View.INVISIBLE : View.VISIBLE);
		driveCredit();
	}

	private void rest(View pill) {
		int g = dp(32);
		map.rest(g, g + dp(40), g, map.ah() - pill.getTop() + g); // hedef iğnesi noktanın üstünde: üstte pay
		whole = true;
		YoldaRoute.Step s = YoldaGuide.next();
		wholeAt = ((s != null) && (s.at() - YoldaGuide.progress() < WHOLE_TO)) ? s : null; // zaten yakındı: kullanıcı yine de bakmak istedi
		for (View v : new View[]{turnCol, sideBox}) if (v != null) v.setVisibility(View.INVISIBLE);
		camPill.setVisibility(View.GONE);
		driveCredit();
		fillSpeed();
	}

	private void restDone() {
		if (!whole) return;
		whole = false;
		for (View v : new View[]{turnCol, sideBox}) if (v != null) v.setVisibility(View.VISIBLE);
	}

	/** Kart gerekli: dönüş yaklaştı, yeni yol önerildi ya da yoldan çıkıldı. */
	private boolean restOver() {
		YoldaRoute.Step s = YoldaGuide.next();
		return YoldaGuide.rerouting() || (YoldaGuide.offer() != shownOffer) || ((s != null) && (s != wholeAt) && (s.at() - YoldaGuide.progress() < WHOLE_TO));
	}

	/** "6 dk daha hızlı yol" / "4 dk daha uzun yol" / "Aynı sürede başka yol". */
	static String difference(int gain) {
		int m = Math.round(Math.abs(gain) / 60f);
		return (m == 0) ? "Aynı sürede başka yol" : (YoldaRoute.time(m * 60) + ((gain > 0) ? " daha hızlı yol" : " daha uzun yol"));
	}

	private static String targetLabel() {
		return YoldaGuide.label().isEmpty() ? "Hedef" : YoldaGuide.label();
	}

	/** Harita elle kaydırıldı: sürüşte 8 sn sonra araca geri döner. */
	private void moved() {
		if (((mode != Mode.DRIVE) && (mode != Mode.MIRROR)) || (recenter == null) || picking) return; // yer seçerken harita kaçmasın
		if (whole) { // elle kaydırınca düğmeler geri gelsin
			restDone();
			fillDrive();
		}
		recenter.setVisibility(View.VISIBLE);
		root.removeCallbacks(follow);
		root.postDelayed(follow, 8000);
	}

	private final Runnable follow = () -> {
		if ((mode == Mode.MIRROR) && (map != null)) {
			map.roam(YoldaGuide::roam);
			if (recenter != null) recenter.setVisibility(View.GONE);
			return;
		}
		YoldaRoute.Plan p = YoldaGuide.plan();
		if ((mode != Mode.DRIVE) || (map == null) || (p == null) || picking) return;
		boolean was = whole;
		restDone();
		map.drive(p, YoldaGuide::position);
		if (along) alongPins();
		if (recenter != null) recenter.setVisibility(View.GONE);
		if (was) fillDrive();
	};

	/** Konum ya da yol tarifi değişti. */
	private void onGuide() {
		if (!live || (map == null) || !isAdded()) return;
		double[] me = YoldaGuide.me();
		if (mode == Mode.DRIVE) {
			YoldaRoute.Plan p = YoldaGuide.plan();
			if (p == null) { // varıldı ya da bitirildi
				if (along) typed = "";
				along = picking = false;
				map.setRoute(null, null, 0, 0, 0, 0);
				show(Mode.EXPLORE);
				map.center(true);
				return;
			}
			if (((asMaps != YoldaGuide.following()) || (asThere != YoldaGuide.there())) && !along && !picking) { // anlatan değişti (Haritalar'ınki kesildi) ya da varıldı: düğmeler de değişir
				show(Mode.DRIVE);
				return;
			}
			if (map.isFollowing()) map.drive(p);
			fillDrive();
			return;
		}
		if (YoldaGuide.active() && ((mode == Mode.MIRROR) || (mode == Mode.EXPLORE))) { // Haritalar'daki yolculuğun yolu bulundu
			show(Mode.DRIVE);
			return;
		}
		if (mode == Mode.MIRROR) {
			fillSpeed();
			map.invalidate();
			return;
		}
		if (me == null) return;
		map.setAccuracy(YoldaGuide.accuracy());
		map.setMe(me[0], me[1], me[2]);
		fillSpeed();
		double[] r = roughFrom;
		if (!waiting && (r != null) && !YoldaGuide.rough()) { // tam konum geldi: hesap başka yerden yapıldıysa yenilenir
			roughFrom = null;
			waiting = YoldaRadarCore.dist(r[0], r[1], me[0], me[1]) > 300;
			if (waiting) YoldaLog.add("Navigasyon: konum tazelendi, uzaklıklar yeniden hesaplanıyor");
		}
		if (!waiting || YoldaGuide.old()) return;
		waiting = false;
		if (mode == Mode.PREVIEW) request();
		else if ((mode == Mode.LIST) && (kind != null)) nearby(kind);
	}

	// ---- seçenekler ----

	private void options() {
		Context ctx = requireContext();
		seq++;
		kind = null;
		show(Mode.LIST);
		LinearLayout p = panel;
		if (p == null) return;
		p.removeAllViews();
		p.addView(head(ctx, "Seçenekler"));
		LinearLayout l = YoldaKit.vbox(ctx);
		p.addView(scroll(ctx, l), new LinearLayout.LayoutParams(-1, 0, 1f));
		l.addView(YoldaKit.text(ctx, "Eve, İşe, Benzin düğmeleri ve sesli komut neyle açılsın", 14, false, 0xE6FFFFFF));
		boolean own = own(ctx);
		YoldaKit.add(l, YoldaKit.segmented(ctx, new String[]{"Yolda", "Google", "Waze"}, own ? 0 : waze(ctx) ? 2 : 1, i -> {
			SharedPreferences.Editor e = prefs().edit().putBoolean("nav_own", i == 0);
			if (i > 0) e.putBoolean("nav_waze", i == 2);
			e.apply();
			options();
		}), 8);
		boolean car = getActivityDelegate().isCarActivityNotMirror();
		if (car && !own) { // harita Android Auto'nun navigasyonunda mı, Yolda'nın içinde mi
			YoldaKit.add(l, YoldaKit.text(ctx, "Araçta nerede açılsın", 14, false, 0xE6FFFFFF), 14);
			YoldaKit.add(l, YoldaKit.segmented(ctx, new String[]{"Android Auto", "Web haritası"}, inAppMap(ctx) ? 1 : 0, i -> {
				setInAppMap(ctx, i == 1);
				options();
			}), 8);
			if (!inAppMap(ctx)) l.addView(carNavStatus(ctx), new LinearLayout.LayoutParams(-1, -2));
		}
		YoldaKit.add(l, YoldaKit.switchRow(ctx, "Sesli yol tarifi", "Dönüşler söylensin", !YoldaGuide.muted(ctx), () -> {
			YoldaGuide.mute(ctx, !YoldaGuide.muted(ctx));
			options();
		}), 10);
		avoidRows(ctx, l, this::options);
		YoldaKit.add(l, YoldaKit.switchRow(ctx, "Daha hızlı yolu öner", YoldaTomTom.isEnabled(ctx) ? "Sürerken trafik 5 dakikada bir sorulur"
				: "TomTom anahtarı gerekir (Ayarlar → Hesaplar)", YoldaGuide.suggests(ctx) && YoldaTomTom.isEnabled(ctx), () -> {
			if (!YoldaTomTom.isEnabled(ctx)) YoldaStyle.toast(ctx, "Canlı trafik için Ayarlar → Hesaplar'dan TomTom anahtarı ekle");
			else YoldaGuide.suggest(ctx, !YoldaGuide.suggests(ctx));
			options();
		}), 8);
		YoldaKit.add(l, YoldaKit.text(ctx, "Haritanın rengi", 14, false, 0xE6FFFFFF), 14);
		YoldaKit.add(l, YoldaKit.segmented(ctx, new String[]{"Koyu", "Açık", "Oto"}, YoldaMap.tone(ctx), i -> {
			YoldaMap.setTone(ctx, i);
			build();
			options();
		}), 8);
		YoldaKit.add(l, YoldaKit.text(ctx, "Sürerken bakış", 14, false, 0xE6FFFFFF), 14);
		YoldaKit.add(l, YoldaKit.segmented(ctx, new String[]{"Eğik", "Düz", "Kuzey"}, YoldaMap.angle(ctx), i -> {
			YoldaMap.setAngle(ctx, i);
			build();
			options();
		}), 8);
		YoldaKit.add(l, YoldaKit.switchRow(ctx, "Üç boyutlu binalar", "Eğik bakışta yakındaki binalar yükselir", YoldaMap.tall(ctx), () -> {
			YoldaMap.setTall(ctx, !YoldaMap.tall(ctx));
			build();
			options();
		}), 10);
		areaRows(ctx, l);
		int kept = YoldaSaved.list(ctx).size();
		l.addView(YoldaKit.row(ctx, R.drawable.yi_star, accent(ctx), "Kayıtlı yerlerim", (kept == 0) ? "Annem, yazlık, okul… adıyla sakla" : (kept + " yer"), YoldaKit.chevron(ctx), v -> savedList()));
		for (String[] k : new String[][]{{"nav_home", "Ev"}, {"nav_work", "İş"}}) {
			String s = savedPlace(ctx, k[0]);
			l.addView(YoldaKit.row(ctx, "Ev".equals(k[1]) ? R.drawable.yi_home_fill : R.drawable.yi_work, accent(ctx), k[1] + " adresi",
					(s == null) ? "Kaydet" : savedAbout(ctx, s), null, v -> setPlace(ctx, k[0], k[1])));
		}
		YoldaKit.add(l, YoldaKit.text(ctx, "Yolda'nın yol tarifi OpenStreetMap ile çizilir. Ayarlarda TomTom anahtarın varsa canlı trafik de hesaba katılır.",
				13, false, 0xCCFFFFFF), 8);
	}

	// ---- kayıtlı yerlerim ----

	/** Adı yazılan yer: önizlemedeki hedef ya da listeden düzenlenen kayıt. */
	@Nullable
	private YoldaSaved.Place naming;
	private boolean savedOn;
	private static final String NAMING = "yer_adi";

	/** Önizlemenin başlığına yıldız: bu yeri adıyla sakla; kayıtlıysa adını düzenle ya da sil. */
	private void starTo(Context ctx, LinearLayout hd) {
		if ((target == null) || isKind(target) || target.equals(savedPlace(ctx, "nav_home")) || target.equals(savedPlace(ctx, "nav_work"))) return;
		YoldaSaved.Place at = YoldaSaved.of(ctx, target);
		ImageView b = YoldaKit.round(ctx, (at != null) ? R.drawable.yi_star : R.drawable.yi_star_border, (at != null) ? (at.name() + ": kayıtlı, düzenle") : "Bu yeri kaydet",
				YoldaKit.Kind.GHOST, 48, v -> {
					if (at != null) naming = at;
					else {
						double[] q = YoldaPlaces.known(ctx, target);
						String d = (q == null) ? target : String.format(Locale.ROOT, "%.6f,%.6f", q[0], q[1]);
						boolean plain = "Seçilen yer".equals(targetName);
						naming = new YoldaSaved.Place(plain ? "" : targetName, d, plain ? "Haritada seçilen yer" : targetName);
					}
					stepping = tuning = leaving = false;
					refreshPreview();
				});
		if (at != null) b.setImageTintList(android.content.res.ColorStateList.valueOf(0xFFFFC44D));
		hd.addView(b, hd.getChildCount() - 1);
		((LinearLayout.LayoutParams) b.getLayoutParams()).rightMargin = dp(8);
	}

	/** Yerin adı: yazılır ya da Ev / İş seçilir; kayıtlıysa silinebilir. Pencere açılmaz. */
	private void nameView(Context ctx, LinearLayout p) {
		YoldaSaved.Place s = naming;
		if (s == null) return;
		boolean had = YoldaSaved.of(ctx, s.dest()) != null;
		p.removeAllViews();
		stopList = null;
		p.addView(head(ctx, had ? "Yeri düzenle" : "Yeri kaydet", this::nameEnd));
		LinearLayout l = YoldaKit.vbox(ctx);
		l.setTag(NAMING);
		EditText e = getActivityDelegate().createEditText(ctx);
		input = e;
		e.setSingleLine();
		e.setHint("Adı (Annem, Yazlık…)");
		e.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(YoldaSaved.NAME_MAX)});
		e.setText(s.name());
		e.setSelectAllOnFocus(true);
		e.setTextSize(18);
		e.setTextColor(0xFFFFFFFF);
		e.setHintTextColor(0xCCFFFFFF);
		e.setImeOptions(EditorInfo.IME_ACTION_DONE | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
		e.setPadding(dp(18), 0, dp(18), 0);
		GradientDrawable g = new GradientDrawable();
		g.setCornerRadius(dp(26));
		g.setColor(0x24FFFFFF);
		e.setBackground(g);
		Runnable save = () -> {
			String n = e.getText().toString().trim();
			if (n.isEmpty()) {
				YoldaStyle.toast(ctx, "Önce yerin adını yaz");
				activate(e);
				return;
			}
			if (YoldaPlaceSuggest.fold(n).equals("ev") || YoldaPlaceSuggest.fold(n).equals("is")) {
				fixed(ctx, YoldaPlaceSuggest.fold(n).equals("ev") ? "nav_home" : "nav_work", s);
				return;
			}
			YoldaSaved.add(ctx, new YoldaSaved.Place(n, s.dest(), s.about().equals(n) ? "" : s.about()));
			YoldaStyle.toast(ctx, n + " kaydedildi");
			if (mode == Mode.PREVIEW) { // yazıyla aranan yer artık noktasıyla kayıtlı
				target = s.dest();
				targetName = n;
			}
			marks(ctx);
			nameEnd();
		};
		e.setOnEditorActionListener((v, act, ev) -> {
			boolean ok = (act == EditorInfo.IME_ACTION_DONE) || ((ev != null) && (ev.getKeyCode() == KeyEvent.KEYCODE_ENTER));
			if (ok) save.run();
			return ok;
		});
		e.setOnFocusChangeListener((v, on) -> lift(on));
		l.addView(e, new LinearLayout.LayoutParams(-1, dp(52)));
		if (!had) {
			l.addView(YoldaKit.row(ctx, R.drawable.yi_home_fill, accent(ctx), "Evim burası", (savedPlace(ctx, "nav_home") == null) ? null : "Kayıtlı ev adresinin yerine geçer", null, v -> fixed(ctx, "nav_home", s)));
			l.addView(YoldaKit.row(ctx, R.drawable.yi_work, accent(ctx), "İşim burası", (savedPlace(ctx, "nav_work") == null) ? null : "Kayıtlı iş adresinin yerine geçer", null, v -> fixed(ctx, "nav_work", s)));
		} else l.addView(YoldaKit.row(ctx, R.drawable.yi_close, YoldaKit.WARN, "Kaydı sil", s.about().isEmpty() ? null : s.about(), null, v -> {
			YoldaSaved.remove(ctx, s.dest());
			YoldaStyle.toast(ctx, s.name() + " silindi");
			marks(ctx);
			nameEnd();
		}));
		p.addView(scroll(ctx, l), new LinearLayout.LayoutParams(-1, 0, 1f));
		LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(56));
		lp.topMargin = dp(8);
		p.addView(YoldaKit.pill(ctx, "Kaydet", YoldaKit.Kind.PRIMARY, R.drawable.yi_check, v -> save.run()), lp);
		if (s.name().isEmpty()) activate(e);
	}

	private void fixed(Context ctx, String key, YoldaSaved.Place s) {
		prefs(ctx).edit().putString(key, s.dest()).apply();
		String n = "nav_home".equals(key) ? "Ev" : "İş";
		YoldaStyle.toast(ctx, n + " adresi kaydedildi");
		if (mode == Mode.PREVIEW) {
			target = s.dest();
			targetName = n;
		}
		marks(ctx);
		nameEnd();
	}

	/** Ad ekranından geldiği yere: önizleme ya da liste. */
	private void nameEnd() {
		boolean list = mode == Mode.LIST;
		if (input != null) hideKeyboard();
		input = null;
		naming = null;
		if (list) savedList();
		else {
			lift(false);
			refreshPreview();
		}
	}

	/** Kayıtlı yerler: dokununca yol tarifi, kalemle ad düzenleme ve silme. */
	private void savedList() {
		if (!isAdded() || (map == null)) return;
		Context ctx = requireContext();
		seq++;
		kind = null;
		show(Mode.LIST);
		savedOn = true;
		LinearLayout p = panel;
		if (p == null) return;
		p.removeAllViews();
		p.addView(head(ctx, "Kayıtlı yerlerim"));
		LinearLayout l = YoldaKit.vbox(ctx);
		p.addView(scroll(ctx, l), new LinearLayout.LayoutParams(-1, 0, 1f));
		List<YoldaSaved.Place> all = YoldaSaved.list(ctx);
		if (all.isEmpty()) l.addView(YoldaKit.text(ctx, "Bir yer ara ya da haritaya basılı tut, açılan yolun başlığındaki yıldıza dokun. Sonra \"annemlere git\" demen de yeter.", 16, false, 0xE6FFFFFF));
		for (YoldaSaved.Place s : all) {
			LinearLayout b = YoldaKit.hbox(ctx); // satır sağ öğeyi wrap_content ekler
			b.addView(YoldaKit.round(ctx, R.drawable.yi_edit, s.name() + ": düzenle", YoldaKit.Kind.GHOST, 48, v -> {
				naming = s;
				nameView(ctx, p);
			}), new LinearLayout.LayoutParams(dp(48), dp(48)));
			l.addView(YoldaKit.row(ctx, R.drawable.yi_star, 0xFFFFC44D, s.name(), s.about().isEmpty() ? null : s.about(), b, v -> go(s.dest(), s.name(), false)));
		}
	}

	@VisibleForTesting
	void savedForTest() {
		savedList();
	}

	/** İndirilen haritaların bölümü: kaç bölge var, inen varsa yüzdesi. */
	private void areaRows(Context ctx, LinearLayout l) {
		List<YoldaMapArea.Area> all = YoldaMapArea.list(ctx);
		String s = all.isEmpty() ? "İnternet çekmeyen yerde de harita açılır" : (all.size() == 1) ? (all.get(0).name() + " · " + YoldaMapArea.note(all.get(0))) : (all.size() + " bölge telefonda");
		l.addView(YoldaKit.row(ctx, R.drawable.yi_download, accent(ctx), "İndirilen haritalar", s, YoldaKit.chevron(ctx), v -> offline()));
	}

	private final NavOffline areas = new NavOffline(this);
	private boolean offline;

	boolean isOffline() {
		return offline && (mode == Mode.LIST);
	}

	/** İndirilen haritalar sayfası; açıkken yalnız içi yenilenir (kaydırma yeri kalır). */
	void offline() {
		if (!isAdded() || (map == null)) return;
		Context ctx = requireContext();
		boolean again = isOffline() && (panel != null);
		int y = 0;
		if (again) {
			for (int i = 0; i < panel.getChildCount(); i++) if (panel.getChildAt(i) instanceof ScrollView s) y = s.getScrollY();
		} else {
			seq++;
			kind = null;
			show(Mode.LIST);
			offline = true;
		}
		LinearLayout p = panel;
		if (p == null) return;
		p.removeAllViews();
		p.addView(head(ctx, "İndirilen haritalar", this::options));
		LinearLayout l = YoldaKit.vbox(ctx);
		ScrollView s = scroll(ctx, l);
		p.addView(s, new LinearLayout.LayoutParams(-1, 0, 1f));
		areas.fill(ctx, l, p); // "İndir" kaymaz, hep altta
		int to = y;
		if (to > 0) s.post(() -> s.scrollTo(0, to));
		boolean wide = wide();
		areas.rings(ctx, map, true, dp(28), header() + dp(16), wide ? (panelW() + dp(40)) : dp(28), wide ? dp(28) : (panelH() + footer() + dp(16)));
	}

	void pickArea() {
		setPlace(requireContext(), NavOffline.KEY, "Harita");
	}

	/** Ev / İş ya da indirilecek bölge seçmekten vazgeçildi. */
	private void savingEnd() {
		boolean area = (saving != null) && NavOffline.KEY.equals(saving[0]);
		saving = null;
		typed = "";
		if (area) offline();
		else show(Mode.EXPLORE);
	}

	private static int accent(Context ctx) {
		return YoldaMap.glow(ctx);
	}

	/** Bu hedefi Google Haritalar / Waze'de aç (kendi haritamız seçili olsa da). */
	private void outside(Context ctx) {
		String d = target;
		close();
		forceOutside = true;
		try {
			navigateTo(ctx, d, false);
		} finally {
			forceOutside = false;
		}
	}

	private void searchOutside(Context ctx, String query) {
		forceOutside = true;
		try {
			Intent i = waze(ctx)
					? new Intent(Intent.ACTION_VIEW, Uri.parse("https://waze.com/ul?q=" + Uri.encode(query))).setPackage(WAZE)
					: new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=" + Uri.encode(query))).setPackage(MAPS);
			if (!launch(ctx, i)) launch(ctx, new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=" + Uri.encode(query))));
		} finally {
			forceOutside = false;
		}
	}

	private static boolean waze(Context ctx) {
		return prefs(ctx).getBoolean("nav_waze", false);
	}

	private static boolean forceOutside;

	/** Hızlı düğmeler ve sesli komut Yolda'nın kendi haritasını mı açsın. */
	static boolean own(Context ctx) {
		// seçim yapılmadıysa Yolda (kullanıcı isteği 27 Ara); eskiden Waze seçen onda kalır
		return !forceOutside && prefs(ctx).getBoolean("nav_own", !prefs(ctx).getBoolean("nav_waze", false));
	}

	/** Son gidilenlere yaz (en yenisi başta, en çok 6). */
	private static void keep(Context ctx, String d) {
		if (YoldaSaved.of(ctx, d) != null) return; // kayıtlı yer zaten listede, adresi noktadır
		List<String> l = recent(ctx);
		l.remove(d);
		l.add(0, d);
		JSONArray a = new JSONArray();
		for (int i = 0; (i < l.size()) && (i < 6); i++) a.put(l.get(i));
		prefs(ctx).edit().putString("nav_recent", a.toString()).apply();
	}

	// ---- testler ----

	/** Test: Google sayfası açık mı, adresi ne; Yolda haritası görünürken boş. */
	@VisibleForTesting
	String googleForTest() {
		return ((web == null) || !web.isAttachedToWindow()) ? "" : web.url();
	}

	/** Test: önizlenen yerin saatleri ve telefonu. */
	@VisibleForTesting
	@Nullable
	YoldaNearby.Spot spotForTest;

	/** Test: hazır yollarla önizleme (ağ yok). */
	@VisibleForTesting
	void previewForTest(String name, List<YoldaRoute.Plan> l) {
		previewForTest(name, name, l);
	}

	@VisibleForTesting
	void previewForTest(String dest, String name, List<YoldaRoute.Plan> l) {
		seq++;
		target = dest;
		targetName = name;
		spot = spotForTest;
		mode = Mode.PREVIEW;
		plans = l;
		sel = 0;
		error = null;
		waiting = false;
		if (map != null) map.setSpots(new ArrayList<>(), null, 0, 0, 0, 0);
		show(Mode.PREVIEW);
	}

	/** Test: seçenekler, bu açıklamalı satır görünecek kadar kaydırılmış. */
	@VisibleForTesting
	void optionsForTest(String desc) {
		options();
		root.post(() -> {
			ArrayList<View> l = new ArrayList<>();
			root.findViewsWithText(l, desc, View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION);
			if (!l.isEmpty()) l.get(0).requestRectangleOnScreen(new android.graphics.Rect(0, -dp(30), 10, dp(190)), true);
		});
	}

	@VisibleForTesting
	void areaForTest(String dest, String name) {
		areas.choose(dest, name);
	}

	@VisibleForTesting
	void tuneForTest(boolean on) {
		tuning = on;
		refreshPreview();
	}

	/** Test: durak kutusuna yaz (öneriler görünsün); boşsa sil. */
	@VisibleForTesting
	void typeForTest(String s) {
		if (input != null) input.setText(s);
	}

	/** Test: haritadan durak seçme; seçilen yerin adı (yoksa ""). */
	@VisibleForTesting
	String pickedForTest() {
		return !picking ? "kapalı" : (picked == null) ? "" : picked.name();
	}

	/** Test: yol üstü paneli hazır yerlerle (ağ yok); boş liste: durak seçenekleri. */
	@VisibleForTesting
	void alongForTest(@Nullable List<YoldaNearby.Spot> l) {
		if (l == null) {
			alongClose();
			return;
		}
		along = true;
		if (mode == Mode.DRIVE) show(Mode.DRIVE);
		alongSeq++;
		alongKind = l.isEmpty() ? -1 : 0;
		alongSpots = l;
		alongError = null;
		if (mode == Mode.DRIVE) fillAlong();
		else refreshPreview();
	}

	@VisibleForTesting
	void startForTest() {
		if (plans != null) start(plans.get(sel));
	}

	@VisibleForTesting
	void spotsForTest(int k, List<YoldaNearby.Spot> l) {
		seq++;
		kind = KINDS[k];
		spots = l;
		show(Mode.LIST);
		if (map != null) map.setSpots(l, requireContext().getDrawable(pinIcon(KINDS[k].icon())).mutate(), dp(48), dp(60), wide() ? (panelW() + dp(60)) : dp(48),
				wide() ? dp(40) : (panelH() + footer() + dp(24)));
	}

	@VisibleForTesting
	@Nullable
	YoldaMap mapForTest() {
		return map;
	}

	@VisibleForTesting
	int viaForTest() {
		return via.size();
	}

	@VisibleForTesting
	String modeForTest() {
		return (map == null) ? "" : mode.name();
	}

	@VisibleForTesting
	View overForTest() {
		return over;
	}

	private ImageView icon(Context ctx, @DrawableRes int res, int tint) {
		ImageView iv = new ImageView(ctx);
		iv.setImageResource(res);
		iv.setImageTintList(ColorStateList.valueOf(tint));
		return iv;
	}

	private TextView text(Context ctx, String s, float size, boolean bold) {
		return YoldaKit.text(ctx, s, size, bold, 0xFFFFFFFF);
	}

	private int dp(float v) {
		return Math.round(v * root.getResources().getDisplayMetrics().density);
	}

	// ---- işler (öteki ekranlar da kullanır) ----

	/**
	 * Yol tarifini başka bir ekrandan başlat (telefon kumandası): {@code ctx} araç etkinliğininse araçtaki
	 * haritada açılır. Son gidilenlere de yazılır. @return açılabildiyse true.
	 */
	static boolean navigateFrom(Context ctx, String dest) {
		String d = (dest == null) ? "" : dest.trim();
		if (d.isEmpty()) return false;
		android.content.SharedPreferences p = ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
		List<String> l = recent(ctx);
		l.remove(d);
		l.add(0, d);
		JSONArray a = new JSONArray();
		for (int i = 0; i < l.size() && i < 6; i++) a.put(l.get(i));
		p.edit().putString("nav_recent", a.toString()).apply();
		Intent i = p.getBoolean("nav_waze", false)
				? new Intent(Intent.ACTION_VIEW, Uri.parse("https://waze.com/ul?q=" + Uri.encode(d) + "&navigate=yes")).setPackage(WAZE)
				: new Intent(Intent.ACTION_VIEW, googleNav(ctx, d)).setPackage(MAPS);
		if (launch(ctx, i)) return true;
		return launch(ctx, new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=" + Uri.encode(d))));
	}

	/** Kayıtlı Ev / İş adresi ("nav_home" / "nav_work"); yoksa null. */
	@Nullable
	static String savedPlace(Context ctx, String key) {
		String v = ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(key, null);
		return ((v == null) || v.trim().isEmpty()) ? null : v;
	}

	/**
	 * Araçtaysa yol tarifini Android Auto'nun kendi harita uygulamasında açar (telefonda açmaya çalışmak
	 * araçta bir şey göstermiyordu: uygulama telefonda arka planda, Android engelliyor). Telefonda olağan yol.
	 */
	static boolean launch(Context ctx, Intent i) {
		try {
			MainActivityDelegate a = MainActivityDelegate.get(ctx);
			String to = own(ctx) ? destOf(i) : null;
			if (to != null) { // kullanıcı Yolda'nın kendi haritasını seçti
				openOwn(a, to, null);
				return true;
			}
			if (a.isCarActivityNotMirror()) {
				// Araçta: Android Auto'nun kendi navigasyonu (Google Haritalar / Waze); kullanıcı "Yolda içinde"
				// seçtiyse ya da araç açamadıysa harita Yolda'nın içinde
				if (!inAppMap(ctx) && carNav(a, destOf(i))) return true;
				String web = webMapUrl(i);
				if (web != null) {
					HomeFragment.openWeb(a, web);
					YoldaLog.add("Harita Yolda içinde açıldı: " + web);
					return true;
				}
				Object act = a.getAppActivity();
				java.lang.reflect.Method m = act.getClass().getMethod("startCarActivity", Intent.class);
				try {
					m.invoke(act, new Intent(i));
				} catch (Exception first) { // paket belirtilmeden (araçtaki varsayılan harita)
					m.invoke(act, new Intent(i).setPackage(null));
				}
				YoldaLog.add("Navigasyon araçta açıldı: " + i.getData());
				return true;
			}
		} catch (Throwable ex) {
			YoldaLog.add("Navigasyon araçta açılamadı: " + ex);
		}
		try {
			ctx.getApplicationContext().startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
			return true;
		} catch (Exception ex) {
			Log.d("Navigasyon açılamadı: ", i);
			return false;
		}
	}

	/** Navigasyon / harita isteğini Google Haritalar web adresine çevirir. */
	@androidx.annotation.Nullable
	public static String webMapUrl(Intent i) {
		Uri u = i.getData();
		if (u == null) return null;
		String s = u.toString();
		if (s.startsWith("google.navigation:")) {
			String q = u.getEncodedSchemeSpecificPart();
			if (q.startsWith("q=")) q = q.substring(2);
			if (q.indexOf('&') >= 0) q = q.substring(0, q.indexOf('&')); // yol seçenekleri web adresinde yok
			return "https://www.google.com/maps/dir/?api=1&travelmode=driving&destination=" + q;
		}
		if (s.startsWith("geo:")) { // geo:0,0?q=… opak adres: getQueryParameter çöker
			String q = query(u.getEncodedSchemeSpecificPart(), "q");
			if (q == null) {
				String ll = u.getEncodedSchemeSpecificPart();
				int k = ll.indexOf('?');
				q = (k >= 0) ? ll.substring(0, k) : ll;
			}
			return "https://www.google.com/maps/search/?api=1&query=" + Uri.encode((q != null) ? q : "");
		}
		if (s.contains("waze.com")) {
			String q = u.isHierarchical() ? u.getQueryParameter("q") : null;
			return "https://www.google.com/maps/dir/?api=1&travelmode=driving&destination=" + Uri.encode((q != null) ? q : "");
		}
		return null;
	}

	/** "a,b?q=Ankara&z=10" içinden bir parametre (çözülmüş). */
	@androidx.annotation.Nullable
	private static String query(String ssp, String key) {
		if (ssp == null) return null;
		int k = ssp.indexOf('?');
		if (k < 0) return null;
		for (String p : ssp.substring(k + 1).split("&")) {
			int e = p.indexOf('=');
			if ((e > 0) && p.substring(0, e).equals(key)) return Uri.decode(p.substring(e + 1).replace('+', ' '));
		}
		return null;
	}

	/** Son gidilen yerler (en yenisi başta). */
	/** Son gidilenlerden yalnız bunları bırak (sırası değişmez). */
	public static void keepRecent(Context ctx, List<String> keep) {
		JSONArray arr = new JSONArray();
		for (String d : recent(ctx)) if (keep.contains(d)) arr.put(d);
		ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
				.putString("nav_recent", arr.toString()).apply();
	}

	public static List<String> recent(Context ctx) {
		List<String> l = new ArrayList<>();
		try {
			JSONArray arr = new JSONArray(ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE)
					.getString("nav_recent", "[]"));
			for (int i = 0; i < arr.length(); i++) l.add(arr.getString(i));
		} catch (Exception ignore) {
		}
		List<YoldaSaved.Place> kept = YoldaSaved.list(ctx); // adıyla kayıtlı yer son gidilenlerde çıplak konum olarak görünmesin
		if (!kept.isEmpty()) l.removeIf(d -> YoldaSaved.find(kept, d) != null);
		return l;
	}

	// ---- sesli komut: "eve git", "işe git", "Taksim'e git", "Ankara'ya yol tarifi" ----

	private static final java.util.regex.Pattern V_HOME = java.util.regex.Pattern.compile("^(eve|evime) (git|götür|gidelim|yol tarifi)$");
	private static final java.util.regex.Pattern V_WORK = java.util.regex.Pattern.compile("^(işe|işyerine|iş yerine|ofise) (git|götür|gidelim|yol tarifi)$");
	private static final java.util.regex.Pattern V_DEST = java.util.regex.Pattern.compile(
			"^(.+?)(?:['’]?(?:ye|ya|e|a|ne|na))? (git|götür|gidelim|yol tarifi( ver)?|navigasyon( başlat)?)$");

	/** @return true komut navigasyon komutuysa (yol tarifi başlatıldı ya da adres istendi). */
	public static boolean handleVoice(MainActivityDelegate a, String cmd) {
		if (cmd == null) return false;
		String c = cmd.trim().toLowerCase(new java.util.Locale("tr"));
		Context ctx = a.getContext();
		SharedPreferences p = ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
		String dest;
		if (V_HOME.matcher(c).matches()) dest = p.getString("nav_home", null);
		else if (V_WORK.matcher(c).matches()) dest = p.getString("nav_work", null);
		else {
			java.util.regex.Matcher m = V_DEST.matcher(c);
			if (!m.matches()) return false;
			dest = m.group(1).replaceAll("['’]$", "").trim();
			YoldaSaved.Place s = YoldaSaved.said(YoldaSaved.list(ctx), dest);
			if (s != null) dest = s.dest();
		}
		if ((dest == null) || dest.isEmpty()) {
			a.showFragment(R.id.yolda_nav_fragment);
			me.aap.fermata.ui.view.YoldaStyle.toast(ctx, "Önce Navigasyon ekranında Ev/İş adresini kaydet");
			return true;
		}
		navigateTo(ctx, dest, true);
		return true;
	}

	/**
	 * Merhaba Yolda: hedefe rota (araçta Android Auto'nun haritası, telefonda harita uygulaması).
	 *
	 * @param which "home" / "work" (kayıtlı adres) ya da null (dest kullanılır)
	 * @return rota başlatılan hedef; kayıtlı adres yoksa null (Navigasyon ekranı açılır)
	 */
	public static String voiceGo(MainActivityDelegate a, @androidx.annotation.Nullable String which,
															 @androidx.annotation.Nullable String dest) {
		Context ctx = a.getContext();
		SharedPreferences p = ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
		YoldaSaved.Place sv = (which == null) ? YoldaSaved.said(YoldaSaved.list(ctx), dest) : null;
		String d = (sv != null) ? sv.dest() : (which == null) ? dest : p.getString("nav_" + which, null);
		if ((d == null) || d.trim().isEmpty()) {
			a.showFragment(R.id.yolda_nav_fragment);
			return null;
		}
		if (own(ctx)) {
			openOwn(a, d, "home".equals(which) ? "Ev" : "work".equals(which) ? "İş" : (sv != null) ? sv.name() : null);
			return d;
		}
		if (a.isCarActivityNotMirror() && !inAppMap(ctx) && carNav(a, d)) return d;
		navigateTo(ctx, d, which == null);
		return d;
	}

	/** "Migros'a uğra": tarif sürerken durak, sürmüyorsa hedef. Söylenecek yanıtı döndürür. */
	static String voiceStop(MainActivityDelegate a, String place) {
		Context ctx = a.getContext();
		boolean on = own(ctx) && YoldaGuide.active() && !YoldaGuide.following();
		if (!on && place.isEmpty()) return "Önce yol tarifi başlat, sonra durak ekleyelim";
		String kind = YoldaIntents.nearbyQuery(place);
		if (isKind(kind)) {
			voiceGo(a, null, kind);
			return (on ? "Yolunun üstünde " : "En yakın ") + kind + " aranıyor";
		}
		YoldaSaved.Place sv = YoldaSaved.said(YoldaSaved.list(ctx), place);
		String saved = place.equals("ev") ? savedPlace(ctx, "nav_home") : place.equals("iş") ? savedPlace(ctx, "nav_work") : (sv != null) ? sv.dest() : null;
		String to = (saved != null) ? saved : place;
		if (!on) {
			voiceGo(a, null, to);
			return place + " için rota başlatılıyor";
		}
		StringBuilder name = new StringBuilder(); // söylenen küçük harfle gelir
		for (String w : place.split(" ")) if (!w.isEmpty()) name.append((name.length() == 0) ? "" : " ").append(w.substring(0, 1).toUpperCase(new Locale("tr"))).append(w.substring(1));
		pendingStop = new String[]{to, name.toString()};
		if (a.showFragment(R.id.yolda_nav_fragment) instanceof NavFragment f) f.takePending();
		return place.isEmpty() ? "Nereye uğrayalım? Durağı seç ya da yaz" : (name + " durak olarak aranıyor");
	}

	private static boolean pendingShare;

	/** Test: dokunulan son işaretin yazısı. */
	String signForTest;

	/** "Varışımı paylaş": mesaj hazırlanır, kime gideceğini kullanıcı ekrandan seçer. Söylenecek yanıtı döndürür. */
	static String voiceShare(MainActivityDelegate a) {
		if (!YoldaGuide.active() || YoldaGuide.following()) return "Önce Yolda'nın yol tarifini başlat, sonra varışını paylaşalım";
		pendingShare = true;
		if (a.showFragment(R.id.yolda_nav_fragment) instanceof NavFragment f) f.takePending();
		return "Varışın " + YoldaGuide.arrival() + ". Kime gideceğini ekrandan seç";
	}

	/** Sayfa açılınca haritada yapılacak ("all", "in"…). */
	@Nullable
	private static String pendingView;

	/** "Haritayı yakınlaştır / uzaklaştır / yolun tamamını göster / haritayı ortala": söylenecek yanıt. */
	static String voiceView(MainActivityDelegate a, String what) {
		if (!own(a.getContext())) return "Bunu yalnız Yolda haritasında yapabiliyorum";
		if ("all".equals(what)) {
			if (YoldaGuide.there()) return YoldaGuide.tell("eta");
			if (!YoldaGuide.active()) return (YoldaMapsNav.guide() != null) ? "Yolu Google Haritalar gösteriyor, tamamı onda" : "Şu an yol tarifi yok";
		}
		if ((a.getActiveFragment() instanceof NavFragment f) && f.live && (f.map != null)) {
			if (!f.look(what)) return "Önce açık olan aramayı kapat";
		} else {
			pendingView = what;
			if (a.showFragment(R.id.yolda_nav_fragment) instanceof NavFragment f) f.takePending();
		}
		return switch (what) {
			case "in" -> "Yakınlaştırdım";
			case "out" -> "Uzaklaştırdım";
			case "all" -> "Kalan yolun tamamı ekranda. " + YoldaGuide.tell("eta");
			default -> "Haritayı sana ortaladım";
		};
	}

	/** Haritaya bakışı değiştirir; panel açıkken harita ona göre durduğu için dokunmaz. Sürüşte 8 saniye sonra araca döner. */
	private boolean look(String what) {
		if (along || picking) return false;
		if (!live || (map == null)) return true;
		boolean ride = (mode == Mode.DRIVE) || (mode == Mode.MIRROR);
		switch (what) {
			case "in" -> zoom(1);
			case "out" -> zoom(-1);
			case "all" -> {
				if ((mode == Mode.DRIVE) && (restPill != null) && !whole) rest(restPill);
			}
			default -> {
				if (ride) follow.run();
				else map.center(true);
			}
		}
		return true;
	}

	/** Test: kalan yolun tamamı mı gösteriliyor. */
	@VisibleForTesting
	boolean wholeForTest() {
		return whole;
	}

	private static boolean pendingTrip;

	/** "Yola devam et": yarım kalan yolculuk. Söylenecek yanıtı döndürür. */
	static String voiceResume(MainActivityDelegate a) {
		Context ctx = a.getContext();
		if (YoldaGuide.active()) return "Yol tarifi zaten sürüyor";
		YoldaTrip t = YoldaTrip.pending(ctx);
		if (t == null) return "Yarım kalan yolculuk yok";
		if (!own(ctx)) {
			voiceGo(a, null, t.dest());
			return t.name() + " için rota başlatılıyor";
		}
		pendingTrip = true;
		if (a.showFragment(R.id.yolda_nav_fragment) instanceof NavFragment f) f.takePending();
		return t.name() + " yolu yeniden hesaplanıyor";
	}

	/** Araçta haritayı Yolda'nın içinde mi açalım (Android Auto navigasyonu bu araçta açılmıyorsa). */
	public static boolean inAppMap(Context ctx) {
		return ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean("nav_in_app", false);
	}

	public static void setInAppMap(Context ctx, boolean on) {
		ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean("nav_in_app", on).apply();
	}

	/** Navigasyon isteğinden hedef ("Taksim", "39.9,32.8"); hedef yoksa null. */
	@androidx.annotation.Nullable
	static String destOf(Intent i) {
		Uri u = i.getData();
		if (u == null) return null;
		String s = u.toString();
		if (s.startsWith("google.navigation:")) {
			String q = u.getEncodedSchemeSpecificPart();
			if (q.startsWith("q=")) q = q.substring(2);
			int amp = q.indexOf('&');
			return Uri.decode(((amp >= 0) ? q.substring(0, amp) : q).replace('+', ' '));
		}
		if (s.startsWith("geo:")) return query(u.getEncodedSchemeSpecificPart(), "q");
		if (s.contains("waze.com") && u.isHierarchical()) return u.getQueryParameter("q");
		return null;
	}

	/**
	 * Android Auto'nun navigasyon uygulamasını açar (hedef verilirse rota başlar, verilmezse harita açılır).
	 * Araçlar farklı istekleri tanıyor: önce Android Auto'nun navigasyon isteği, sonra seçili harita
	 * uygulamasının (Google Haritalar / Waze) kendi adresi, en son araçtaki varsayılan harita.
	 */
	/**
	 * Araçta rota nasıl başlar: telefondaki harita uygulamasında başlatılır, Android Auto haritayı kendisi
	 * öne getirir. Bunun için telefonda "Diğer uygulamaların üzerinde göster" izni gerekir (yoksa Android
	 * arka plandan uygulama açmayı engelliyor); izin yoksa uyarı ve izin düğmesi.
	 */
	private View carNavStatus(Context ctx) {
		LinearLayout box = new LinearLayout(ctx);
		box.setOrientation(LinearLayout.VERTICAL);
		box.setPadding(dp(4), dp(10), dp(4), 0);
		boolean ok = YoldaPhonePerms.overlay(ctx);
		TextView info = text(ctx, ok ? "Hedefi seç: rota telefondaki haritada başlar, harita birkaç saniyede araç ekranına gelir. "
				+ "Gelmezse alttaki çubuktan harita düğmesine dokun."
				: "⚠ Rota başlatılamıyor: telefonda “Diğer uygulamaların üzerinde göster” izni kapalı. "
				+ "Araç dururken telefonda Yolda'yı açıp izni ver.", 15, !ok);
		info.setTextColor(ok ? 0xC7FFFFFF : 0xFFFFD166);
		box.addView(info);
		if (!ok) {
			TextView btn = text(ctx, "İzni aç (telefonda)", 16, true);
			btn.setGravity(Gravity.CENTER);
			btn.setPadding(dp(22), 0, dp(22), 0);
			btn.setBackground(YoldaStyle.selected(ctx, 999));
			btn.setClickable(true);
			btn.setOnClickListener(v -> {
				YoldaPhonePerms.openOverlay(ctx.getApplicationContext());
				YoldaStyle.toast(ctx, "İzin ekranı telefonda açılıyor; açılmazsa telefonda Yolda → Kurulum");
			});
			LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(-2, dp(52));
			bl.topMargin = dp(8);
			box.addView(btn, bl);
		}
		return box;
	}

	public static boolean carNav(MainActivityDelegate a, @androidx.annotation.Nullable String dest) {
		Context ctx = a.getContext();
		boolean waze = ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE)
				.getBoolean("nav_waze", false);
		String pkg = waze ? WAZE : MAPS;
		boolean has = (dest != null) && !dest.trim().isEmpty();
		if (has && own(ctx)) {
			openOwn(a, dest, null);
			return true;
		}
		if (has) YoldaMapsNav.onDestination(dest.trim()); // varış kartında hedefin adı
		if (has) YoldaRouteRadars.onDestination(ctx, dest.trim()); // rotanın resmi radarları (İçişleri Bakanlığı)
		if (has) YoldaRouteWeather.onDestination(ctx, dest.trim()); // rota boyunca hava
		Uri geo = Uri.parse(has ? ("geo:0,0?q=" + Uri.encode(dest.trim())) : "geo:0,0");
		List<Intent> tries = new ArrayList<>();
		tries.add(new Intent("androidx.car.app.action.NAVIGATE", geo));
		if (has) {
			tries.add(waze ? new Intent(Intent.ACTION_VIEW, Uri.parse("https://waze.com/ul?q=" + Uri.encode(dest.trim())
					+ "&navigate=yes")).setPackage(WAZE)
					: new Intent(Intent.ACTION_VIEW, googleNav(ctx, dest.trim())).setPackage(MAPS));
		}
		tries.add(new Intent(Intent.ACTION_VIEW, geo).setPackage(pkg));
		tries.add(new Intent(Intent.ACTION_VIEW, geo));
		// Hedef varsa rota telefondaki harita uygulamasında başlatılır: telefonda navigasyon başlayınca Android Auto
		// onu araç ekranında kendiliğinden gösterir (araç ekranından başka uygulama açmak bazı araçlarda sessizce
		// hiçbir şey yapmıyordu). Arkadan uygulama açmak "diğer uygulamaların üzerinde gösterme" izniyle mümkün.
		if (has) {
			try {
				Intent nav = (waze ? new Intent(Intent.ACTION_VIEW, Uri.parse("https://waze.com/ul?q=" + Uri.encode(dest.trim())
						+ "&navigate=yes")) : new Intent(Intent.ACTION_VIEW, googleNav(ctx, dest.trim())))
						.setPackage(pkg).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
				ctx.getApplicationContext().startActivity(nav);
				boolean overlay = android.provider.Settings.canDrawOverlays(ctx);
				YoldaLog.add("Navigasyon telefonda başlatıldı (" + pkg + ")" + (overlay ? "" : " · üstte gösterme izni yok, açılmayabilir"));
				YoldaStyle.toast(ctx, overlay ? ("Rota başlatıldı: " + dest.trim() + " · harita gelmezse alttaki harita düğmesine dokun")
						: "Rota başlatılamayabilir: telefonda “üstte göster” izni kapalı (Navigasyon ekranından aç)");
			} catch (Exception ex) {
				YoldaLog.add("Navigasyon telefonda başlatılamadı: " + ex);
			}
		} else {
			try { // hedef yok: harita uygulaması telefonda öne gelir (Android Auto navigasyon alanında gösterir)
				Intent open = ctx.getPackageManager().getLaunchIntentForPackage(pkg);
				if (open != null) {
					ctx.getApplicationContext().startActivity(open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
					YoldaLog.add("Harita uygulaması telefonda açıldı (" + pkg + ")");
				}
			} catch (Exception ex) {
				YoldaLog.add("Harita uygulaması açılamadı: " + ex);
			}
		}
		try {
			Object act = a.getAppActivity();
			java.lang.reflect.Method m = act.getClass().getMethod("startCarActivity", Intent.class);
			for (Intent i : tries) {
				try {
					m.invoke(act, i);
					YoldaLog.add("Navigasyon Android Auto'da açıldı: " + i.getAction() + " " + i.getData()
							+ ((i.getPackage() != null) ? (" · " + i.getPackage()) : ""));
					return true;
				} catch (Exception ex) {
					YoldaLog.add("Navigasyon isteği reddedildi (" + i.getAction() + " " + i.getData() + "): " + ex.getCause());
				}
			}
		} catch (Throwable ex) {
			YoldaLog.add("Android Auto navigasyonu açılamadı: " + ex);
		}
		return false;
	}

	/** Yol tarifini başlat (ekrandan ve sesli komuttan). */
	public static void navigateTo(Context ctx, String dest, boolean remember) {
		SharedPreferences p = ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
		String d = dest.trim();
		YoldaMapsNav.onDestination(d); // varış kartında hedefin adı
		YoldaRouteRadars.onDestination(ctx, d); // rotanın resmi radarları (İçişleri Bakanlığı)
		YoldaRouteWeather.onDestination(ctx, d); // rota boyunca hava
		if (remember) {
			List<String> l = new ArrayList<>();
			try {
				JSONArray arr = new JSONArray(p.getString("nav_recent", "[]"));
				for (int i = 0; i < arr.length(); i++) l.add(arr.getString(i));
			} catch (Exception ignore) {
			}
			l.remove(d);
			l.add(0, d);
			JSONArray arr = new JSONArray();
			for (int i = 0; i < l.size() && i < 6; i++) arr.put(l.get(i));
			p.edit().putString("nav_recent", arr.toString()).apply();
		}
		boolean waze = p.getBoolean("nav_waze", false);
		Intent i = waze
				? new Intent(Intent.ACTION_VIEW, Uri.parse("https://waze.com/ul?q=" + Uri.encode(d) + "&navigate=yes")).setPackage(WAZE)
				: new Intent(Intent.ACTION_VIEW, googleNav(ctx, d)).setPackage(MAPS);
		if (!startStatic(ctx, i)) startStatic(ctx, new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=" + Uri.encode(d))));
	}

	private static boolean startStatic(Context ctx, Intent i) {
		return launch(ctx, i);
	}
}
