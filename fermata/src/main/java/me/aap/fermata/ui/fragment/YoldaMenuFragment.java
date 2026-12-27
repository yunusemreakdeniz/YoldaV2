package me.aap.fermata.ui.fragment;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import me.aap.fermata.R;
import me.aap.fermata.addon.AddonManager;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.view.YoldaIdleClock;
import me.aap.fermata.ui.view.YoldaKit;
import me.aap.fermata.ui.view.YoldaStyle;
import me.aap.utils.ui.UiUtils;

/**
 * Yolda menüsü (alt menüdeki "Menü"): Fermata'nın uzun açılır listesi yerine üç cam grup —
 * Kitaplık · Bağlantılar · Ayarlar. Fermata'nın eski menüsü "Diğer seçenekler"de duruyor.
 */
public class YoldaMenuFragment extends MainActivityFragment {

	private YoldaStyle.Theme t;
	private FrameLayout root;

	@Override
	public int getFragmentId() {
		return R.id.yolda_menu_fragment;
	}

	@Override
	public CharSequence getTitle() {
		return "Menü";
	}

	@Override
	public me.aap.utils.ui.view.ToolBarView.Mediator getToolBarMediator() {
		return YoldaFullScreen.instance; // tam ekran: başlık çubuğu yok
	}

	@Override
	public me.aap.utils.ui.view.FloatingButton.Mediator getFloatingButtonMediator() {
		return YoldaNoFab.instance; // yüzen ≡ düğmesi yok
	}

	@Nullable
	@Override
	public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
													 @Nullable Bundle savedInstanceState) {
		root = new FrameLayout(requireContext());
		render();
		return root;
	}

	@Override
	public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
		ViewGroup.LayoutParams lp = view.getLayoutParams();
		if (lp != null) {
			lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
			lp.height = ViewGroup.LayoutParams.MATCH_PARENT;
			view.setLayoutParams(lp);
		}
	}

	/** Döndürmede (dikey ↔ yatay) ölçüler yeni ekran genişliğine göre baştan hesaplansın. */
	@Override
	public void onConfigurationChanged(@NonNull android.content.res.Configuration newConfig) {
		super.onConfigurationChanged(newConfig);
		if (getView() != null) getView().post(this::render);
	}

	/** Son kurulan kaydırma alanı: ayar değişince ekran baştan kurulurken yer korunur (başa atıyordu). */
	private ScrollView lastScroll;

	private void render() {
		if (!isAdded() || (getContext() == null)) return; // geç gelen çizim: sayfa kapanmışsa çökmesin
		Context ctx = requireContext();
		t = YoldaStyle.current(ctx);
		int keepY = (lastScroll != null) ? lastScroll.getScrollY() : 0;
		root.removeAllViews();
		YoldaStyle.applyScreenBackground(root, t);
		MainActivityDelegate a = getActivityDelegate();
		AddonManager am = AddonManager.get();
		if (me.aap.fermata.ui.view.YoldaPane.wanted(ctx)) {
			root.removeAllViews();
			lastScroll = null;
			paneMenu(ctx, a, am);
			return;
		}

		ScrollView scroll = new ScrollView(ctx);
		scroll.setVerticalScrollBarEnabled(false);
		LinearLayout col = new LinearLayout(ctx);
		col.setOrientation(LinearLayout.VERTICAL);
		col.setPadding(dp(me.aap.fermata.ui.view.YoldaStyle.side(ctx)), dp(me.aap.fermata.ui.view.YoldaStyle.top(ctx)), dp(me.aap.fermata.ui.view.YoldaStyle.side(ctx)), dp(me.aap.fermata.ui.view.YoldaStyle.bottom(ctx)));
		scroll.addView(col, new ScrollView.LayoutParams(-1, -2));
		root.addView(scroll, new FrameLayout.LayoutParams(-1, -1));
		lastScroll = scroll;
		if (keepY > 0) scroll.post(() -> scroll.scrollTo(0, keepY));

		TextView title = text(ctx, "Menü", me.aap.fermata.ui.view.YoldaStyle.titleSp(ctx), true);
		title.setLetterSpacing(-0.025f);
		if (YoldaStyle.v5Wanted(ctx)) { // başlık satırı bütün sayfalarda aynı yükseklikte
			title.setMinHeight(dp(YoldaStyle.TITLE_ROW));
			title.setGravity(Gravity.CENTER_VERTICAL);
		}
		col.addView(title);

		boolean wide = ctx.getResources().getConfiguration().screenWidthDp >= 900;
		LinearLayout groups = new LinearLayout(ctx);
		groups.setOrientation(wide ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);

		// araç ekranı ve yatay telefon: kitaplık ve bağlantılar renkli kutular (düz listede yalnız dört satır görünüyordu)
		tiled = !wide && (ctx.getResources().getConfiguration().screenWidthDp >= 600);
		LinearLayout lib = libraryGroup(ctx, a), links = linksGroup(ctx, a, am);
		if (tiled) {
			tileRows(ctx, lib);
			tileRows(ctx, links);
		}
		tiled = false;
		LinearLayout[] gs = {lib, links, settingsGroup(ctx, a)};
		for (int i = 0; i < gs.length; i++) {
			LinearLayout.LayoutParams lp = wide ? new LinearLayout.LayoutParams(0, -2, 1f) : new LinearLayout.LayoutParams(-1, -2);
			if (i > 0) {
				if (wide) lp.leftMargin = dp(YoldaStyle.gap(ctx, 16));
				else lp.topMargin = dp(YoldaStyle.gap(ctx, 16));
			}
			groups.addView(gs[i], lp);
		}
		LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(-1, -2);
		glp.topMargin = dp(YoldaStyle.gap(ctx, (lib.getBackground() == null) ? 8 : 22));
		col.addView(groups, glp);

		addCarStatus(ctx, a, col);
	}

	/** Yatay düzende menü: tek cam, bölümler ince çizgilerle ayrılan sıkı hücreler (kitaplık ve bağlantılar tek ekrana sığar). */
	private void paneMenu(Context ctx, MainActivityDelegate a, AddonManager am) {
		cells = true;
		try {
			LinearLayout col = YoldaKit.page(root, ctx);
			boolean ready = YoldaInstaller.isCarReady(ctx) && YoldaInstaller.seenInCar(ctx);
			col.addView(YoldaKit.header(ctx, "Menü", ready ? "Araç modu hazır" : null));
			if (!ready) addCarStatus(ctx, a, col);
			section(ctx, col, libraryGroup(ctx, a), 160);
			section(ctx, col, linksGroup(ctx, a, am), 160);
			section(ctx, col, settingsGroup(ctx, a), 240);
			if (ready) addCarStatus(ctx, a, col);
		} finally {
			cells = false;
		}
	}

	private static void section(Context ctx, LinearLayout col, LinearLayout g, int minCell) {
		String title = String.valueOf(((TextView) g.getChildAt(0)).getText());
		java.util.List<View> all = new java.util.ArrayList<>();
		for (int i = 1; i < g.getChildCount(); i++) all.add(g.getChildAt(i));
		g.removeAllViews();
		for (View v : all) me.aap.fermata.ui.view.YoldaPane.kind(v, me.aap.fermata.ui.view.YoldaPane.CARD);
		YoldaKit.add(col, YoldaKit.label(ctx, title), 14);
		YoldaKit.add(col, new YoldaKit.AutoGrid(ctx, minCell, 0, all), 4);
	}

	/** Satır yerine ortak camın hücresi üretilsin. */
	private boolean cells;

	/** Hücre: solda simge, sağda ad ve altında değeri. */
	private View cell(Context ctx, @DrawableRes int ic, String label, int c1, int c2, View.OnClickListener click) {
		LinearLayout r = YoldaKit.hbox(ctx);
		r.setMinimumHeight(dp(54));
		r.setPadding(dp(14), dp(5), dp(8), dp(5));
		r.setClickable(true);
		r.setFocusable(true);
		r.setContentDescription(label);
		r.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			click.onClick(v);
		});
		FrameLayout d = new FrameLayout(ctx);
		d.setBackground(YoldaStyle.appIcon(ctx, c1, c2, 11));
		ImageView iv = new ImageView(ctx);
		iv.setImageResource(ic);
		iv.setImageTintList(ColorStateList.valueOf(0xFFFFFFFF));
		d.addView(iv, new FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER));
		r.addView(d, new LinearLayout.LayoutParams(dp(36), dp(36)));
		String s = label.replace(" · dokun: değiştir", "").replace(" · değiştir", "");
		int cut = s.indexOf(": "), par = s.indexOf(" (");
		boolean dot = false;
		if (cut < 0) {
			cut = s.indexOf(" · ");
			dot = cut > 0;
		}
		if ((par > 0) && ((cut < 0) || (par < cut))) { // "Sesli yanıt (Merhaba Yolda konuşsun): Açık": ayraç içi yer kaplamasın
			int end = s.indexOf(')', par);
			if (end > 0) {
				s = s.substring(0, par) + s.substring(end + 1);
				if (cut > 0) cut -= end + 1 - par;
			}
		}
		LinearLayout tx = YoldaKit.vbox(ctx);
		tx.setPadding(dp(10), 0, 0, 0);
		TextView n = text(ctx, (cut > 0) ? s.substring(0, cut) : s, 15, true);
		n.setMaxLines(2);
		n.setEllipsize(android.text.TextUtils.TruncateAt.END);
		n.setIncludeFontPadding(false);
		tx.addView(n);
		if (cut > 0) {
			TextView v = text(ctx, s.substring(cut + (dot ? 3 : 2)), 13, false);
			v.setTextColor(0xCCFFFFFF);
			v.setMaxLines(2);
			v.setEllipsize(android.text.TextUtils.TruncateAt.END);
			v.setIncludeFontPadding(false);
			LinearLayout.LayoutParams vp = new LinearLayout.LayoutParams(-2, -2);
			vp.topMargin = dp(2);
			tx.addView(v, vp);
		}
		r.addView(tx, new LinearLayout.LayoutParams(0, -2, 1f));
		return r;
	}

	/** Grup kurulurken satır yerine kutu üretilsin. */
	private boolean tiled;

	/** Grubun kutularını üçerli sıralar; son sırada kalanlar satırı doldurur, grubun kendi camı kalkar. */
	private void tileRows(Context ctx, LinearLayout g) {
		java.util.List<View> tiles = new java.util.ArrayList<>();
		while (g.getChildCount() > 1) {
			tiles.add(g.getChildAt(1));
			g.removeViewAt(1);
		}
		g.setBackground(null);
		g.setPadding(0, 0, 0, 0);
		g.getChildAt(0).setPadding(dp(2), 0, dp(10), dp(8));
		LinearLayout row = null;
		for (int i = 0; i < tiles.size(); i++) {
			if (i % 3 == 0) {
				row = new LinearLayout(ctx);
				LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, -2);
				if (i > 0) rp.topMargin = dp(10);
				g.addView(row, rp);
			}
			LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(96), 1f);
			if (i % 3 != 0) lp.leftMargin = dp(10);
			row.addView(tiles.get(i), lp);
		}
	}

	/** Renkli cam kutu: üstte simge, altta ad. */
	private View tile(Context ctx, @DrawableRes int ic, String label, int c1, int c2, View.OnClickListener click) {
		LinearLayout r = new LinearLayout(ctx);
		r.setOrientation(LinearLayout.VERTICAL);
		r.setGravity(Gravity.CENTER_VERTICAL);
		r.setPadding(dp(14), 0, dp(12), 0);
		android.graphics.drawable.Drawable glass = YoldaStyle.glass(ctx, t, 22);
		if (me.aap.fermata.ui.view.YoldaMetal.on(ctx)) r.setBackground(glass); // metalde tek ton
		else {
			android.graphics.drawable.GradientDrawable tint = new android.graphics.drawable.GradientDrawable(
					android.graphics.drawable.GradientDrawable.Orientation.TL_BR, new int[]{YoldaStyle.alpha(c2, 0.46f), YoldaStyle.alpha(c2, 0.10f)});
			tint.setCornerRadius(dp(22));
			r.setBackground(new android.graphics.drawable.LayerDrawable(new android.graphics.drawable.Drawable[]{tint, glass}));
			r.setPadding(dp(14), 0, dp(12), 0);
		}
		r.setClickable(true);
		r.setContentDescription(label);
		r.setOnClickListener(click);
		me.aap.fermata.ui.view.YoldaMotion.press(r);
		FrameLayout d = new FrameLayout(ctx);
		d.setBackground(YoldaStyle.appIcon(ctx, c1, c2, 12));
		ImageView iv = new ImageView(ctx);
		iv.setImageResource(ic);
		iv.setImageTintList(ColorStateList.valueOf(0xFFFFFFFF));
		d.addView(iv, new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER));
		r.addView(d, new LinearLayout.LayoutParams(dp(40), dp(40)));
		int par = label.indexOf(" (");
		TextView l = text(ctx, (par > 0) ? label.substring(0, par) : label, 16, true);
		me.aap.fermata.ui.view.YoldaKit.shrinkable(l);
		LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
		lp.topMargin = dp(8);
		r.addView(l, lp);
		return r;
	}

	/** KİTAPLIK grubu: favoriler, kaldığın yerden, videolar, çalma listeleri, sesli kitaplar. */
	private LinearLayout libraryGroup(Context ctx, MainActivityDelegate a) {
		LinearLayout lib = group(ctx, "KİTAPLIK");
		lib.addView(item(ctx, R.drawable.yi_star, "Favoriler", 0xFFFCD34D, 0xFFF59E0B,
				v -> a.showFragment(R.id.favorites_fragment)));
		lib.addView(item(ctx, R.drawable.yi_history, "Kaldığın yerden devam", 0xFFC4B5FD, 0xFF8B5CF6, v -> {
			if (a.hasCurrent()) a.goToCurrent();
			else me.aap.fermata.ui.view.YoldaStyle.toast(ctx, "Henüz bir şey izlemedin");
		}));
		lib.addView(item(ctx, R.drawable.yi_movie, "Videolar", 0xFFA5B4FC, 0xFF6366F1,
				v -> a.showFragment(R.id.folders_fragment)));
		lib.addView(item(ctx, R.drawable.yi_list, "Çalma listeleri", 0xFFF9A8D4, 0xFFEC4899,
				v -> a.showFragment(R.id.playlists_fragment)));
		// Sesli kitap (Mola'dan): telefondaki ses kitabı klasörleri; kaldığı yerden sürer, Şimdi çalıyor'da hız,
		// 15 / 30 sn sarma ve uyku zamanlayıcısı
		lib.addView(item(ctx, R.drawable.yi_music, "Sesli kitaplar" /* uzun açıklama dar ekranda "Sesli kitaplar ·" diye kesiliyordu */, 0xFFFDE68A, 0xFFB45309, v -> {
			YoldaStyle.toast(ctx, "Kitabın klasörünü seç; kaldığın yerden sürer. Hız ve uyku Şimdi çalıyor'da");
			a.showFragment(R.id.folders_fragment);
		}));
		return lib;
	}

	/** BAĞLANTILAR grubu: navigasyon, yol çalışmaları, telefon, tarayıcı, kanal listesi ve Xtream Codes. */
	private LinearLayout linksGroup(Context ctx, MainActivityDelegate a, AddonManager am) {
		LinearLayout links = group(ctx, "BAĞLANTILAR");
		links.addView(item(ctx, R.drawable.yi_nav, "Navigasyon", 0xFF5EEAD4, 0xFF0D9488,
				v -> a.showFragment(R.id.yolda_nav_fragment)));
		links.addView(item(ctx, R.drawable.yi_car, "Yol çalışmaları (yakında, 30 km)", 0xFFFDE68A, 0xFFD97706, v -> {
			NearbyFragment.mode = NearbyFragment.ROADWORKS;
			a.showFragment(R.id.yolda_nearby_fragment);
		}));
		links.addView(item(ctx, R.drawable.yi_phone, "Telefonu kullan", 0xFF86EFAC, 0xFF16A34A,
				v -> HomeFragment.phone(ctx)));
		if (am.hasAddon(R.id.web_browser_fragment))
			links.addView(item(ctx, R.drawable.yi_globe, "Tarayıcı", 0xFF93C5FD, 0xFF2563EB,
					v -> a.showFragment(R.id.web_browser_fragment)));
		if (am.hasAddon(R.id.tv_fragment))
			links.addView(item(ctx, R.drawable.yi_add, "Kanal listesi ekle", 0xFFFDA4AF, 0xFFE11D48, v -> {
				ChannelsFragment.bypassOnce();
				a.showFragment(R.id.tv_fragment);
			}));
		if (am.hasAddon(R.id.tv_fragment)) // Xtream Codes (Mola'dan): sunucu + kullanıcı + şifre
			links.addView(item(ctx, R.drawable.yi_tv, "Xtream Codes ekle (IPTV)", 0xFFC4B5FD, 0xFF7C3AED,
					v -> YoldaXtream.ask(a)));
		return links;
	}

	/** AYARLAR grubu: görünüm, bağlantı anahtarları, oynatma, ses ve tanı ayarları. */
	private LinearLayout settingsGroup(Context ctx, MainActivityDelegate a) {
		LinearLayout set = group(ctx, "AYARLAR");
		addDisplaySettings(ctx, a, set);
		addApiKeySettings(ctx, set);
		// Uygulama içi güncelleme (Mola'dan): GitHub'daki daha yeni Yolda APK'sını bulur, onaylanınca indirip kurar
		int build = YoldaUpdate.buildNumber(me.aap.fermata.BuildConfig.VERSION_NAME);
		set.addView(item(ctx, R.drawable.yi_refresh, "Güncellemeleri denetle" + ((build > 0) ? (" · şu an v2-" + build) : ""),
				0xFFBBF7D0, 0xFF16A34A, v -> {
					YoldaStyle.toast(ctx, "Yeni sürüm aranıyor…");
					me.aap.fermata.ui.activity.MainActivity m = me.aap.fermata.ui.activity.MainActivity.getActiveInstance();
					if (m != null) m.checkUpdates(true);
				}));
		// Direksiyon tuşları (Mola'dan): önceki / sonraki / oynat tuşlarının dokunma, çift dokunma, uzun basma eylemi
		set.addView(item(ctx, R.drawable.yi_car, "Direksiyon tuşları · önceki, sonraki, oynat", 0xFFFED7AA, 0xFFEA580C,
				v -> showKeys(ctx)));
		addPlaybackSettings(ctx, a, set);
		if (me.aap.fermata.BuildConfig.AUTO) {
			set.addView(item(ctx, R.drawable.yi_car, YoldaCarOpen.label(ctx), 0xFFBBF7D0, 0xFF16A34A,
					v -> YoldaCarOpen.toggle(a, this::render)));
		}
		// Temalar: renk örnekleriyle seçim; tek tema ya da gündüz / gece otomatik (araçta farlara, telefonda gün batımına göre)
		boolean autoTheme = YoldaStyle.isAuto(ctx);
		String tl = autoTheme ? ("Tema: ☀ " + YoldaStyle.THEMES[YoldaStyle.dayTheme(ctx)].name + " / 🌙 "
				+ YoldaStyle.THEMES[YoldaStyle.nightTheme(ctx)].name) : ("Tema: " + YoldaStyle.label(ctx));
		set.addView(item(ctx, R.drawable.yi_palette, tl, 0xFFDDD6FE, 0xFF7C3AED,
				v -> me.aap.fermata.ui.view.YoldaThemePicker.show(a)));
		boolean calm = me.aap.fermata.ui.view.YoldaMotion.reduced();
		set.addView(item(ctx, R.drawable.yi_music, "Animasyonları azalt: " + (calm ? "Açık" : "Kapalı"), 0xFFA5F3FC, 0xFF0E7490, v -> {
			me.aap.fermata.ui.view.YoldaMotion.setReduced(ctx, !calm); // kapaklar ve ışık kalır, süs hareketleri durur
			render();
		}));
		// Bekleme saati: ana ekranda bir süre dokunulmazsa çalışma alanında analog saat (varsayılan kapalı)
		// tek satır; süre, saat yüzü ve gece kısık tek pencerede (önceden üç satır, her dokunuş bir sonrakine)
		int idle = me.aap.fermata.ui.view.YoldaIdleClock.minutes(ctx);
		set.addView(item(ctx, R.drawable.timer, "Bekleme saati: " + ((idle == 0) ? "Kapalı" : (idle + " dk dokunulmazsa · "
						+ (me.aap.fermata.ui.view.YoldaIdleClock.simpleFace(ctx) ? "sade" : "klasik"))),
				0xFFFDE68A, 0xFFB45309, v -> showClockDialog(ctx)));
		addVoiceSettings(ctx, a, set);
		set.addView(item(ctx, R.drawable.yi_history, "Tanı günlüğü", 0xFFFECACA, 0xFFDC2626, v -> showLog(ctx, a)));
		set.addView(item(ctx, R.drawable.yi_settings, "Gelişmiş ayarlar · ayarları yedekle / geri yükle", 0xFFE2E8F0, 0xFF64748B,
				v -> a.showFragment(R.id.settings_fragment)));
		set.addView(item(ctx, R.drawable.yi_grid, "Diğer seçenekler", 0xFFBAE6FD, 0xFF0284C7,
				v -> getNavBarMediator().showMenu(a)));
		return set;
	}

	/** Video kalitesi, ana ekran görünümü (yalnız telefonda) ve sol düğmelerin yeri. */
	private void addDisplaySettings(Context ctx, MainActivityDelegate a, LinearLayout set) {
		// Video kalitesi (veri kullanımı): dokundukça 360 → 480 → 720 → 1080 → Otomatik
		set.addView(item(ctx, R.drawable.yi_tv, "Video kalitesi: " + YoldaStyle.videoQualityLabel(YoldaStyle.videoQuality(ctx))
				+ " · değiştir", 0xFFFECACA, 0xFFDC2626, v -> {
			YoldaStyle.nextVideoQuality(ctx);
			render();
		}));
		// Görünüm: ana ekranda deste, Pano, Izgara ya da Panel (araçta görünüm düğmesiyle)
		if (!a.isCarActivity()) {
			android.content.SharedPreferences hp = ctx.getApplicationContext().getSharedPreferences(YoldaStyle.PREFS, Context.MODE_PRIVATE);
			boolean panoV = hp.getBoolean("pano_view", false), gridV = hp.getBoolean("grid_view", false),
					dashV = hp.getBoolean("dash_view", false);
			String curV = dashV ? "dash" : gridV ? "grid" : me.aap.fermata.ui.view.YoldaOne.on(ctx, false) ? me.aap.fermata.ui.view.YoldaOne.KEY : panoV ? "pano" : "deck";
			set.addView(item(ctx, R.drawable.yi_grid, "Görünüm: " + YoldaDeckFragment.homeViewName(curV)
							+ " · değiştir (Deste → Pano → Tek Cam → Izgara → Panel)", 0xFFBAE6FD, 0xFF0284C7, v -> {
						String nx = YoldaDeckFragment.nextHomeView(curV, false);
						boolean one = me.aap.fermata.ui.view.YoldaOne.KEY.equals(nx);
						hp.edit().remove("phone_view").putBoolean(me.aap.fermata.ui.view.YoldaOne.PREF, one).putBoolean("pano_view", one || "pano".equals(nx)).putBoolean("grid_view", "grid".equals(nx))
								.putBoolean("dash_view", "dash".equals(nx)).apply();
						a.showFragment(R.id.home_fragment);
					}));
		}
		// Sol düğmelerin (geri, ana sayfa, mikrofon) yeri: araç ekranında solda başka bir uygulamanın şeridi varsa içeri al
		int so = YoldaStyle.shellOffset(ctx);
		set.addView(item(ctx, R.drawable.yi_left, "Sol düğmelerin yeri: " + ((so == 0) ? "Kenarda" : (so == 40) ? "İçeride" : "Daha içeride")
						+ " · dokun: değiştir", 0xFFE2E8F0, 0xFF475569, v -> {
					int n = YoldaStyle.nextShellOffset(so);
					ctx.getApplicationContext().getSharedPreferences(YoldaStyle.PREFS, Context.MODE_PRIVATE).edit()
							.putInt(YoldaStyle.PREF_SHELL_OFFSET, n).apply();
					a.updateYoldaShell();
					render();
				}));
	}

	/**
	 * İsteğe bağlı servis anahtarları: Gemini (ve doğal sesi), TomTom hız sınırı. Basılı tutunca bağlantı
	 * kaldırılır.
	 */
	private void addApiKeySettings(Context ctx, LinearLayout set) {
		// Gemini: Yolda'nın anlamadığı sorular, sohbet ve bilgi soruları (anahtar yalnız bu telefonda saklanır)
		boolean gem = YoldaGemini.isEnabled(ctx);
		Runnable gemEnter = () -> me.aap.utils.ui.UiUtils.queryText(ctx, R.string.yolda_gemini_key, R.drawable.yi_edit)
						.onSuccess(k -> {
							if ((k == null) || k.trim().isEmpty()) return;
							YoldaGemini.setKey(ctx, k);
							YoldaStyle.toast(ctx, "Gemini deneniyor…");
							YoldaGemini.ask(ctx, "Tek kısa cümleyle merhaba de.", ans -> {
								YoldaStyle.toast(ctx, "Gemini bağlandı: " + ans);
								if (isAdded()) render();
							}, err -> {
								YoldaStyle.toast(ctx, err);
								if (isAdded()) render();
							});
						});
		Runnable gemRemove = () -> {
			YoldaGemini.setKey(ctx, null);
			YoldaStyle.toast(ctx, "Gemini bağlantısı kaldırıldı");
			if (isAdded()) render();
		};
		set.addView(keyItem(ctx, R.drawable.yi_mic, "Gemini yapay zekâ", gem ? "Bağlı · dokun: değiştir ya da kaldır" : "Bağlı değil — anahtar gir",
				0xFFBFDBFE, 0xFF2563EB, gem, gemEnter, gemRemove));
		if (gem) { // Gemini doğal sesi (Mola'dan): Merhaba Yolda yanıtları Gemini'nin sesiyle
			boolean gv = YoldaGeminiVoice.setting(ctx);
			set.addView(item(ctx, R.drawable.yi_mic, "Doğal ses (Gemini): " + (gv ? "Açık" : "Kapalı") + " · dokun: değiştir",
					0xFFE9D5FF, 0xFF9333EA, v -> {
						YoldaGeminiVoice.set(ctx, !gv);
						YoldaStyle.toast(ctx, gv ? "Yanıtlar telefonun sesiyle okunacak" : "Yanıtlar Gemini'nin doğal sesiyle okunacak");
						if (!gv) YoldaSpeak.say(ctx, "Merhaba, artık böyle konuşacağım.");
						render();
					}));
		}
		// TomTom: haritada sınırı yazılı olmayan yollarda hız sınırı (isteğe bağlı, kullanıcının ücretsiz anahtarı)
		boolean tt = YoldaTomTom.isEnabled(ctx);
		Runnable ttEnter = () -> me.aap.utils.ui.UiUtils.queryText(ctx, R.string.yolda_tomtom_key, R.drawable.yi_edit)
				.onSuccess(k -> {
					if ((k == null) || k.trim().isEmpty()) return;
					YoldaTomTom.setKey(ctx, k);
					YoldaStyle.toast(ctx, "TomTom anahtarı kaydedildi: sınırı yazılı olmayan yollarda kullanılacak");
					if (isAdded()) render();
				});
		Runnable ttRemove = () -> {
			YoldaTomTom.setKey(ctx, null);
			YoldaStyle.toast(ctx, "TomTom bağlantısı kaldırıldı");
			if (isAdded()) render();
		};
		set.addView(keyItem(ctx, R.drawable.yi_radar, "TomTom hız sınırı", tt ? (YoldaTomTom.keyBad ? "Anahtar geçersiz — dokun: değiştir ya da kaldır"
				: "Bağlı · dokun: değiştir ya da kaldır") : "Bağlı değil — anahtar gir", 0xFFFDE68A, 0xFFD97706, tt, ttEnter, ttRemove));
	}

	/**
	 * Anahtar satırı. Anahtar yokken dokununca girilir; varken dokunmak da basılı tutmak da önce sorar
	 * (Değiştir / Kaldır / Vazgeç): anahtar yanlışlıkla silinmesin.
	 */
	private View keyItem(Context ctx, @DrawableRes int icon, String name, String state, int fg, int bg, boolean has,
											 Runnable enter, Runnable remove) {
		Runnable ask = () -> getActivityDelegate().createDialogBuilder(ctx).setTitle(name)
				.setMessage("Bu telefonda kayıtlı " + name.split(" ")[0] + " anahtarı ne yapılsın?")
				.setPositiveButton("Değiştir", (d, w) -> enter.run())
				.setNeutralButton("Kaldır", (d, w) -> remove.run())
				.setNegativeButton("Vazgeç", null).show();
		View v = item(ctx, icon, name + ": " + state, fg, bg, x -> (has ? ask : enter).run());
		if (has) v.setOnLongClickListener(x -> {
			ask.run();
			return true;
		});
		return v;
	}

	/** Uyku zamanlayıcısı, mesajları sesli okuma, araçtan inince durdurma ve sesli karşılama. */
	private void addPlaybackSettings(Context ctx, MainActivityDelegate a, LinearLayout set) {
		// Uyku zamanlayıcısı (Mola'dan): dokun Kapalı → 15 → 30 → 60 dk → Kapalı; kuruluyken kalan süre
		long left = (YoldaVoice.sleepAt == 0) ? 0 : Math.max(0, YoldaVoice.sleepAt - android.os.SystemClock.elapsedRealtime());
		int leftMin = (int) ((left + 59_999) / 60_000);
		set.addView(item(ctx, R.drawable.yi_history, "Uyku zamanlayıcısı: " + ((leftMin > 0) ? (leftMin + " dk kaldı") : "Kapalı"),
				0xFFC7D2FE, 0xFF4F46E5, v -> { // tek seferde seç (önceden her dokunuş bir sonrakine geçiyordu)
					int[] opts = {0, 15, 30, 45, 60, 90};
					String[] names = new String[opts.length];
					int sel = 0;
					for (int i = 0; i < opts.length; i++) {
						names[i] = (opts[i] == 0) ? "Kapalı" : (opts[i] + " dakika");
						if ((leftMin > 0) && (opts[i] >= leftMin) && (sel == 0)) sel = i;
					}
					getActivityDelegate().createDialogBuilder(ctx).setTitle("Uyku zamanlayıcısı")
							.setSingleChoiceItems(names, sel, (d, w) -> {
								d.dismiss();
								if (opts[w] == 0) {
									YoldaVoice.cancelSleep();
									YoldaStyle.toast(ctx, "Uyku zamanlayıcısı kapatıldı");
								} else {
									YoldaVoice.sleep(a, opts[w]);
									YoldaStyle.toast(ctx, opts[w] + " dakika sonra oynatma duracak");
								}
								if (isAdded()) render();
							}).setNegativeButton("Vazgeç", null).show();
				}));
		// Gelen mesajları araçta sesli okuma: aç / kapat (önceden her mesaj okunuyordu, kapatılamıyordu)
		boolean mr = YoldaMessages.isEnabled(ctx);
		set.addView(item(ctx, R.drawable.yi_phone, "Mesajları sesli oku: " + (mr ? "Açık" : "Kapalı") + " · dokun: değiştir",
				0xFFBBF7D0, 0xFF15803D, v -> {
					YoldaMessages.setEnabled(ctx, !mr);
					YoldaStyle.toast(ctx, mr ? "Mesajlar okunmayacak (\"mesajı oku\" deyince son mesaj okunur)" : "Gelen mesajlar araçta okunacak");
					render();
				}));
		// Araçtan inince durdur (Mola'dan): bağlantı kesilince telefonun hoparlöründen çalmaya devam etmesin
		boolean co = YoldaCarOff.isOn(ctx);
		set.addView(item(ctx, R.drawable.yi_car, "Araçtan inince durdur: " + (co ? "Açık" : "Kapalı") + " · dokun: değiştir",
				0xFFBAE6FD, 0xFF0369A1, v -> {
					YoldaCarOff.set(ctx, !co);
					YoldaStyle.toast(ctx, co ? "Bağlantı kesilince çalmaya devam eder" : "Android Auto bağlantısı kesilince oynatma durur");
					render();
				}));
		// Sesli karşılama (Mola'dan): araca bağlanınca selam; dokun aç / kapat, basılı tut: isim ve günde bir kez
		boolean wOn = YoldaWelcome.isOn(ctx);
		String wn = YoldaWelcome.name(ctx);
		View wi = item(ctx, R.drawable.yi_mic, "Sesli karşılama: " + (wOn ? ("Açık" + (wn.isEmpty() ? "" : (" · " + wn))
						+ (YoldaWelcome.once(ctx) ? " · günde bir" : " · her bağlanışta")) : "Kapalı"),
				0xFFFBCFE8, 0xFFDB2777, v -> { // tek seferde seç; isim de aynı pencereden
					String[] names = {"Kapalı", "Günde bir kez", "Her bağlanışta"};
					int sel = !wOn ? 0 : YoldaWelcome.once(ctx) ? 1 : 2;
					getActivityDelegate().createDialogBuilder(ctx).setTitle("Sesli karşılama")
							.setSingleChoiceItems(names, sel, (d, w) -> {
								d.dismiss();
								YoldaWelcome.set(ctx, w != 0, null, w != 2);
								YoldaStyle.toast(ctx, (w == 0) ? "Sesli karşılama kapatıldı" : (w == 1)
										? "Araca bağlanınca günde bir kez karşılanacaksın" : "Her bağlanışta karşılanacaksın");
								if ((w != 0) && YoldaWelcome.name(ctx).isEmpty()) askWelcomeName(ctx);
								if (isAdded()) render();
							})
							.setNeutralButton(wn.isEmpty() ? "İsim ekle" : "İsmi değiştir", (d, w) -> askWelcomeName(ctx))
							.setNegativeButton("Vazgeç", null).show();
				});
		wi.setOnLongClickListener(v -> {
			askWelcomeName(ctx);
			return true;
		});
		set.addView(wi);
	}

	/** Sesli komut, reklam engelleyici, "Merhaba Yolda" uyandırma ve hassasiyeti, sesli yanıt. */
	private void addVoiceSettings(Context ctx, MainActivityDelegate a, LinearLayout set) {
		set.addView(item(ctx, R.drawable.yi_mic, "Sesli komut", 0xFFA7F3D0, 0xFF059669, v -> a.startVoiceAssistant()));
		android.content.SharedPreferences yp = ctx.getApplicationContext()
				.getSharedPreferences(YoldaStyle.PREFS, Context.MODE_PRIVATE);
		boolean ads = yp.getBoolean("adblock", true);
		set.addView(item(ctx, R.drawable.yi_close, "Reklam engelleyici: " + (ads ? "Açık" : "Kapalı"),
				0xFFFDE68A, 0xFFD97706, v -> {
					yp.edit().putBoolean("adblock", !ads).apply();
					me.aap.fermata.ui.view.YoldaStyle.toast(ctx, ads ? "Reklam engelleyici kapatıldı"
							: "Reklam engelleyici açıldı; açık sayfalar yenilenince etkili olur");
					render();
				}));
		boolean wake = YoldaWake.isEnabled(ctx);
		set.addView(item(ctx, R.drawable.yi_mic, "“Merhaba Yolda” ile uyandır: " + (wake ? "Açık" : "Kapalı"),
				0xFFBBF7D0, 0xFF16A34A, v -> {
					YoldaWake.setEnabled(a, !wake);
					render();
				}));
		if (wake) { // yanlış uyanma çoksa sıkı (varsayılan), uyanmıyorsa normal
			boolean strict = YoldaWake.isStrict(ctx);
			set.addView(item(ctx, R.drawable.yi_mic, "“Merhaba Yolda” hassasiyeti: " + (strict ? "Sıkı (yanlış uyanmaz)" : "Normal (daha duyarlı)"),
					0xFFBBF7D0, 0xFF16A34A, v -> {
						YoldaWake.setStrict(ctx, !strict);
						render();
					}));
		}
		boolean speak = YoldaSpeak.isEnabled(ctx);
		set.addView(item(ctx, R.drawable.yi_mic, "Sesli yanıt (Merhaba Yolda konuşsun): " + (speak ? "Açık" : "Kapalı"),
				0xFFDDD6FE, 0xFF7C3AED, v -> {
					YoldaSpeak.setEnabled(ctx, !speak);
					if (!speak) YoldaSpeak.say(ctx, "Sesli yanıt açık");
					render();
				}));
		if (speak) set.addView(item(ctx, R.drawable.yi_mic, "Konuşma hızı: " + YoldaSpeak.PACE_NAMES[YoldaSpeak.pace(ctx)] + " · dokun: değiştir",
				0xFFDDD6FE, 0xFF7C3AED, v -> {
					YoldaSpeak.setPace(ctx, (YoldaSpeak.pace(ctx) + 1) % YoldaSpeak.PACE_NAMES.length);
					YoldaSpeak.say(ctx, "Yolun açık olsun, bundan sonra bu hızda konuşacağım.");
					render();
				}));
	}

	/** Araç modu durumu kutusu (hazır / Android Auto adımları kaldı / kurulu değil); dokununca kurulum ekranı. */
	private void addCarStatus(Context ctx, MainActivityDelegate a, LinearLayout col) {
		boolean ok = YoldaInstaller.isCarReady(ctx) && YoldaInstaller.seenInCar(ctx);
		LinearLayout st = new LinearLayout(ctx);
		st.setOrientation(LinearLayout.HORIZONTAL);
		st.setGravity(Gravity.CENTER_VERTICAL);
		st.setPadding(dp(18), dp(16), dp(18), dp(16));
		st.setBackground(YoldaStyle.glass(ctx, t, 22));
		me.aap.fermata.ui.view.YoldaPane.kind(st, me.aap.fermata.ui.view.YoldaPane.CARD);
		st.setClickable(true);
		st.setOnClickListener(v -> YoldaSetupFragment.openWizard(a));
		TextView stt = text(ctx, ok
				? "Araç modu hazır ✓  Araçta Yolda kendi tasarımıyla açılır."
				: (YoldaInstaller.isCarReady(ctx)
				? "Kurulum tamam; Android Auto adımları kaldı. Dokun: kontrol listesi."
				: "Araç modu kurulu değil — araçta düz liste çıkar. Dokun: araç modunu kur."), 15, true);
		stt.setTextColor(ok ? 0xFFB9F6CA : 0xFFFFD180);
		st.addView(stt, new LinearLayout.LayoutParams(0, -2, 1f));
		ImageView chev = new ImageView(ctx);
		chev.setImageResource(R.drawable.yi_chevron);
		chev.setImageTintList(android.content.res.ColorStateList.valueOf(0x99FFFFFF));
		st.addView(chev, new LinearLayout.LayoutParams(dp(22), dp(22)));
		LinearLayout.LayoutParams stlp = new LinearLayout.LayoutParams(-1, -2);
		stlp.topMargin = dp(16);
		col.addView(st, stlp);
	}

	private LinearLayout group(Context ctx, String title) {
		LinearLayout g = new LinearLayout(ctx);
		g.setOrientation(LinearLayout.VERTICAL);
		g.setPadding(dp(12), dp(12), dp(12), dp(12));
		g.setBackground(YoldaStyle.glass(ctx, t, 28));
		TextView tt = text(ctx, title, 12, true);
		tt.setTextColor(me.aap.fermata.ui.view.YoldaStyle.TEXT_2);
		tt.setLetterSpacing(0.1f);
		tt.setPadding(dp(10), dp(6), dp(10), dp(8));
		g.addView(tt);
		return g;
	}

	@SuppressLint("ClickableViewAccessibility")
	/** Tanı günlüğü: çökmeler ve açılışlar; kopyalanıp gönderilebilir. */
	private void showLog(Context ctx, MainActivityDelegate a) {
		String log = YoldaLog.read(ctx);
		if (log.isEmpty()) log = "Kayıt yok. Bir sorun yaşadıktan sonra burayı yeniden aç.";
		else if (log.length() > 6000) log = "…" + log.substring(log.length() - 6000);
		String text = log;
		a.createDialogBuilder(ctx)
				.setTitle("Tanı günlüğü")
				.setMessage(text)
				.setButtonsOnTop() // uzun günlükte Kopyala en altta kalıyordu
				.setPositiveButton("Kopyala", (d, w) -> {
					android.content.ClipboardManager cm =
							(android.content.ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
					if (cm != null) cm.setPrimaryClip(android.content.ClipData.newPlainText("Yolda günlüğü", text));
					me.aap.fermata.ui.view.YoldaStyle.toast(ctx, "Kopyalandı; mesaj olarak gönderebilirsin");
				})
				.setNegativeButton("Temizle", (d, w) -> YoldaLog.clear(ctx))
				.show();
	}

	/** Direksiyondaki / kulaklıktaki medya tuşları ve Yolda'da en çok işe yarayan eylemler. */
	static final me.aap.fermata.action.Key[] WHEEL_KEYS = {me.aap.fermata.action.Key.MEDIA_PREVIOUS,
			me.aap.fermata.action.Key.MEDIA_NEXT, me.aap.fermata.action.Key.MEDIA_PLAY_PAUSE, me.aap.fermata.action.Key.HEADSETHOOK};
	static final me.aap.fermata.action.Action[] WHEEL_ACTIONS = {me.aap.fermata.action.Action.PREV,
			me.aap.fermata.action.Action.NEXT, me.aap.fermata.action.Action.PLAY_PAUSE, me.aap.fermata.action.Action.PREV_FOLDER,
			me.aap.fermata.action.Action.NEXT_FOLDER, me.aap.fermata.action.Action.RW, me.aap.fermata.action.Action.FF,
			me.aap.fermata.action.Action.VOLUME_UP, me.aap.fermata.action.Action.VOLUME_DOWN,
			me.aap.fermata.action.Action.VOLUME_MUTE_UNMUTE, me.aap.fermata.action.Action.ACTIVATE_VOICE_CTRL,
			me.aap.fermata.action.Action.STOP, me.aap.fermata.action.Action.NONE};

	static String keyName(me.aap.fermata.action.Key k) {
		return switch (k) {
			case MEDIA_PREVIOUS -> "Önceki tuşu";
			case MEDIA_NEXT -> "Sonraki tuşu";
			case MEDIA_PLAY_PAUSE -> "Oynat / duraklat tuşu";
			case HEADSETHOOK -> "Kulaklık / tek tuş";
			default -> k.name();
		};
	}

	/** Direksiyon tuşları: her tuş ve basış türü için seçilen eylem; dokununca eylem listesi. */
	private void showKeys(Context ctx) {
		var prefs = me.aap.fermata.action.Key.getPrefs();
		java.util.List<String> rows = new java.util.ArrayList<>();
		java.util.List<Object[]> refs = new java.util.ArrayList<>();
		String[] kinds = {"dokun", "çift dokun", "basılı tut"};
		for (me.aap.fermata.action.Key k : WHEEL_KEYS) {
			me.aap.fermata.action.Action[] cur = {k.getClickAction(), k.getDblClickAction(), k.getLongClickAction()};
			for (int i = 0; i < 3; i++) {
				rows.add(keyName(k) + " · " + kinds[i] + ": " + ((cur[i] != null) ? ctx.getString(cur[i].getName()) : "—"));
				refs.add(new Object[]{k, i});
			}
		}
		getActivityDelegate().createDialogBuilder(ctx).setTitle("Direksiyon tuşları (TV'de kanal, radyoda istasyon)")
				.setSingleChoiceItems(rows.toArray(new String[0]), -1, (d, w) -> {
					d.dismiss();
					me.aap.fermata.action.Key k = (me.aap.fermata.action.Key) refs.get(w)[0];
					int kind = (int) refs.get(w)[1];
					String[] names = new String[WHEEL_ACTIONS.length];
					for (int i = 0; i < names.length; i++) names[i] = ctx.getString(WHEEL_ACTIONS[i].getName());
					getActivityDelegate().createDialogBuilder(ctx).setTitle(rows.get(w).substring(0, rows.get(w).indexOf(':')))
							.setSingleChoiceItems(names, -1, (d2, w2) -> {
								d2.dismiss();
								var pref = (kind == 0) ? k.getActionPref() : (kind == 1) ? k.getDblActionPref() : k.getLongActionPref();
								prefs.applyIntPref(pref, WHEEL_ACTIONS[w2].ordinal());
								YoldaStyle.toast(ctx, keyName(k) + " · " + kinds[kind] + ": " + names[w2]);
								showKeys(ctx);
							}).setNegativeButton("Geri", (d2, w2) -> showKeys(ctx)).show();
				}).setNegativeButton("Kapat", null).show();
	}

	/**
	 * Bekleme saati ayarı: alttan açılan panel. Üstte saatin canlı önizlemesi, süre için tek satır seçici, iki büyük
	 * saat yüzü kartı, gece kısık anahtarı; altta "Şimdi göster" ve "Tamam". Her seçim hemen kaydedilir.
	 */
	private void showClockDialog(Context ctx) {
		MainActivityDelegate ad = getActivityDelegate();
		if ((ad != null) && ad.isCarActivity()) { // araçta sistem penceresi (Dialog) araç oturumunu yıkıp Yolda'yı yeniden başlatıyordu
			me.aap.utils.ui.menu.OverlayMenu m = ad.getContextMenu();
			FrameLayout host = new FrameLayout(ctx);
			Runnable close = () -> {
				m.hide();
				if (isAdded()) render();
			};
			Runnable[] draw = new Runnable[1];
			draw[0] = () -> {
				host.removeAllViews();
				host.addView(clockSheet(ctx, close, draw[0]), new FrameLayout.LayoutParams(-1, -2));
			};
			draw[0].run();
			m.show(b -> b.setView(host));
			return;
		}
		android.app.Dialog d = new android.app.Dialog(ctx);
		d.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
		FrameLayout host = new FrameLayout(ctx);
		d.setContentView(host);
		Runnable[] draw = new Runnable[1];
		draw[0] = () -> {
			host.removeAllViews();
			host.addView(clockSheet(ctx, d::dismiss, draw[0]), new FrameLayout.LayoutParams(-1, -2));
		};
		draw[0].run();
		android.view.Window w = d.getWindow();
		if (w != null) {
			w.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(0));
			w.setGravity(Gravity.BOTTOM);
			int sw = getResources().getDisplayMetrics().widthPixels;
			w.setLayout(Math.min(sw, dp(560)), ViewGroup.LayoutParams.WRAP_CONTENT);
			w.setDimAmount(0.55f);
		}
		d.setOnDismissListener(x -> {
			if (isAdded()) render();
		});
		d.show();
	}

	private View clockSheet(Context c, Runnable dismiss, Runnable redraw) {
		YoldaStyle.Theme th = YoldaStyle.current(c);
		LinearLayout box = YoldaKit.vbox(c);
		android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable(
				android.graphics.drawable.GradientDrawable.Orientation.TL_BR,
				new int[]{androidx.core.graphics.ColorUtils.blendARGB(th.base | 0xFF000000, th.hero1 | 0xFF000000, 0.35f), th.base | 0xFF000000});
		float r = dp(28);
		bg.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
		bg.setStroke(Math.max(1, dp(1)), 0x33FFFFFF);
		me.aap.fermata.ui.view.YoldaGlass.paint(box, bg);
		box.setPadding(dp(20), dp(10), dp(20), dp(20));
		ScrollView sv = new ScrollView(c);
		sv.addView(box);

		// tutamaç
		View grip = new View(c);
		grip.setBackground(YoldaKit.fill(c, 0x40FFFFFF, 999));
		LinearLayout.LayoutParams gp = new LinearLayout.LayoutParams(dp(40), dp(5));
		gp.gravity = Gravity.CENTER_HORIZONTAL;
		gp.bottomMargin = dp(12);
		box.addView(grip, gp);

		int min = YoldaIdleClock.minutes(c);
		boolean simple = YoldaIdleClock.simpleFace(c);
		boolean road = YoldaIdleClock.roadScene(c);
		box.addView(YoldaKit.header(c, "Bekleme saati", (min == 0) ? "Kapalı" : ("Ana ekranda " + min + " dk dokunulmazsa açılır")));

		YoldaKit.add(box, clockPreview(c, simple), 12);

		// sürüşte göz almasın: hangi kipte olduğu saatin sağ üstünde de yazar
		YoldaKit.add(box, YoldaKit.label(c, "Gece modu"), 18);
		String nm = YoldaIdleClock.nightMode(c);
		int na = 0;
		for (int i = 0; i < YoldaIdleClock.NIGHT_MODES.length; i++) if (YoldaIdleClock.NIGHT_MODES[i].equals(nm)) na = i;
		YoldaKit.add(box, YoldaKit.segmented(c, YoldaIdleClock.NIGHT_NAMES, na, i -> {
			YoldaIdleClock.setNightMode(c, YoldaIdleClock.NIGHT_MODES[i]);
			redraw.run();
		}), 8);
		String[] nd = {"Hava kararınca ekran kendiliğinden kararır", "Saat her zaman karanlık zeminde", "Saat gece de aydınlık kalır"};
		YoldaKit.add(box, YoldaKit.text(c, nd[na], 13, false, YoldaKit.theme(c).muted), 6);

		YoldaKit.add(box, YoldaKit.label(c, "Görünüm"), 18);
		YoldaKit.add(box, YoldaKit.segmented(c, new String[]{"Cam", "Canlı yol"}, road ? 1 : 0, i -> {
			YoldaIdleClock.setRoadScene(c, i == 1);
			redraw.run();
		}), 8);

		YoldaKit.add(box, YoldaKit.label(c, "Ne zaman açılsın"), 18);
		int[] opts = YoldaIdleClock.minuteOptions();
		String[] names = new String[opts.length];
		int act = 0;
		for (int i = 0; i < opts.length; i++) {
			names[i] = (opts[i] == 0) ? "Kapalı" : (opts[i] + " dk");
			if (opts[i] == min) act = i;
		}
		YoldaKit.add(box, YoldaKit.segmented(c, names, act, i -> {
			YoldaIdleClock.setMinutes(c, opts[i]);
			redraw.run();
		}), 8);

		YoldaKit.add(box, YoldaKit.label(c, "Saat yüzü"), 18);
		View classic = faceCard(c, "Klasik", "On iki rakam", false, !simple, () -> {
			YoldaIdleClock.setSimpleFace(c, false);
			redraw.run();
		});
		View sade = faceCard(c, "Sade", "Rakamsız, çalan parçayla", true, simple, () -> {
			YoldaIdleClock.setSimpleFace(c, true);
			redraw.run();
		});
		YoldaKit.add(box, YoldaKit.grid(c, 10, classic, sade), 8);

		// müzik çalarken saatte önceki / oynat-duraklat / sonraki: düzen kullanıcının seçimi (tasarım A, B, C)
		YoldaKit.add(box, YoldaKit.label(c, "Müzik çalarken"), 18);
		String mm = YoldaIdleClock.mediaMode(c);
		int ma = 0;
		for (int i = 0; i < YoldaIdleClock.MEDIA_MODES.length; i++) if (YoldaIdleClock.MEDIA_MODES[i].equals(mm)) ma = i;
		YoldaKit.add(box, YoldaKit.segmented(c, YoldaIdleClock.MEDIA_NAMES, ma, i -> {
			YoldaIdleClock.setMediaMode(c, YoldaIdleClock.MEDIA_MODES[i]);
			redraw.run();
		}), 8);
		String[] mdesc = {"Yalnız çalan parçanın adı (sade yüzde)", "Kadranın altında kapak, ad ve düğmeler",
				"İlerleme kadranın çevresinde, düğmeler altta", "Solda saat, sağda büyük kapak ve düğmeler"};
		TextView mdv = YoldaKit.text(c, mdesc[ma], 13, false, YoldaKit.theme(c).muted);
		YoldaKit.add(box, mdv, 6);

		View show = YoldaKit.pill(c, "Şimdi göster", YoldaKit.Kind.GHOST, 0, v -> {
			if (YoldaIdleClock.minutes(c) == 0) YoldaIdleClock.setMinutes(c, 5);
			YoldaIdleClock.showSoon();
			dismiss.run();
			MainActivityDelegate a = getActivityDelegate();
			if (a != null) a.yoldaGoHome();
		});
		View ok = YoldaKit.pill(c, "Tamam", YoldaKit.Kind.PRIMARY, 0, v -> dismiss.run());
		YoldaKit.add(box, YoldaKit.grid(c, 10, show, ok), 18);
		return sv;
	}

	/** Seçili yüzün ve gece modunun önizlemesi: saatteki kadranın aynısı. */
	private View clockPreview(Context c, boolean simple) {
		LinearLayout p = YoldaKit.vbox(c);
		p.setGravity(Gravity.CENTER);
		boolean dim = YoldaIdleClock.night(c);
		p.setBackground(YoldaKit.fill(c, dim ? 0xFF050406 : 0x33000000, 22));
		p.setPadding(dp(16), dp(12), dp(16), dp(12));
		p.addView(YoldaIdleClock.preview(c, simple, dim), new LinearLayout.LayoutParams(-1, dp(190)));
		TextView s = YoldaKit.one(c, dim ? "Şu an: gece modu" : "Şu an: gündüz modu", 14, true, dim ? 0xFFE8C9A0 : 0xFFFFFFFF);
		s.setGravity(Gravity.CENTER);
		LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-2, -2);
		sp.topMargin = dp(6);
		p.addView(s, sp);
		p.setContentDescription("Önizleme: " + (simple ? "sade" : "klasik") + " yüz, " + (dim ? "gece modu" : "gündüz modu"));
		return p;
	}

	private View faceCard(Context c, String title, String sub, boolean simple, boolean on, Runnable pick) {
		LinearLayout b = YoldaKit.vbox(c);
		b.setPadding(dp(12), dp(12), dp(12), dp(12));
		YoldaKit.select(b, on);
		b.addView(YoldaIdleClock.preview(c, simple, false), new LinearLayout.LayoutParams(-1, dp(92)));
		TextView t = YoldaKit.one(c, title, 16, true, 0xFFFFFFFF);
		LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-2, -2);
		tp.topMargin = dp(10);
		b.addView(t, tp);
		TextView s = YoldaKit.text(c, sub, 13, false, YoldaStyle.current(c).muted);
		LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-2, -2);
		sp.topMargin = dp(2);
		b.addView(s, sp);
		b.setClickable(true);
		b.setContentDescription(title + " saat yüzü, " + sub + (on ? ", seçili" : ""));
		b.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			pick.run();
		});
		return b;
	}

	/** Sesli karşılamada söylenecek isim; ardından günde bir kez mi her bağlanışta mı. */
	private void askWelcomeName(Context ctx) {
		me.aap.utils.ui.UiUtils.queryText(ctx, R.string.yolda_welcome_name, R.drawable.yi_edit).onSuccess(n -> {
			if (n == null) return;
			YoldaWelcome.set(ctx, true, n, YoldaWelcome.once(ctx));
			// ardından isteğe bağlı doğum günü (o gün karşılamada kutlanır)
			me.aap.utils.ui.UiUtils.queryText(ctx, R.string.yolda_welcome_birthday, R.drawable.yi_edit).onSuccess(b -> {
				YoldaWelcome.setBirthday(ctx, b);
				YoldaStyle.toast(ctx, "Örnek: " + YoldaWelcome.text(9, YoldaWelcome.name(ctx), null));
				if (isAdded()) render();
			});
		});
	}

	private View item(Context ctx, @DrawableRes int ic, String label, int c1, int c2, View.OnClickListener click) {
		if (cells) return cell(ctx, ic, label, c1, c2, click);
		if (tiled) return tile(ctx, ic, label, c1, c2, click);
		LinearLayout r = new LinearLayout(ctx);
		r.setOrientation(LinearLayout.HORIZONTAL);
		r.setGravity(Gravity.CENTER_VERTICAL);
		r.setPadding(dp(10), 0, dp(10), 0);
		r.setClickable(true);
		r.setOnClickListener(click);
		r.setOnTouchListener((v, e) -> {
			int act = e.getActionMasked();
			if (act == MotionEvent.ACTION_DOWN) v.setBackground(YoldaStyle.selected(ctx, 18));
			else if (act == MotionEvent.ACTION_UP || act == MotionEvent.ACTION_CANCEL) v.setBackground(null);
			return false;
		});
		FrameLayout d = new FrameLayout(ctx);
		d.setBackground(YoldaStyle.appIcon(ctx, c1, c2, 12));
		ImageView iv = new ImageView(ctx);
		iv.setImageResource(ic);
		iv.setImageTintList(ColorStateList.valueOf(0xFFFFFFFF));
		d.addView(iv, new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER));
		r.addView(d, new LinearLayout.LayoutParams(dp(40), dp(40)));
		TextView l = text(ctx, label, 16, true);
		l.setPadding(dp(14), 0, 0, 0);
		int cut = label.indexOf(": ");
		if (cut < 0) cut = label.indexOf(" · ");
		if (cut > 0) { // "Tema: Gece": ad üstte, değeri altında soluk (uzun satır yarıda kalıyordu)
			boolean dot = label.startsWith(" · ", cut);
			android.text.SpannableStringBuilder sb = new android.text.SpannableStringBuilder(label.substring(0, dot ? cut : (cut + 1)));
			int st = sb.length();
			sb.append('\n').append(label.substring(cut + (dot ? 3 : 2)));
			sb.setSpan(new android.text.style.RelativeSizeSpan(0.82f), st, sb.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
			sb.setSpan(new android.text.style.ForegroundColorSpan(0xB3FFFFFF), st, sb.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
			l.setText(sb);
			l.setMaxLines(2);
			l.setEllipsize(android.text.TextUtils.TruncateAt.END);
			l.setIncludeFontPadding(false);
			r.setContentDescription(label);
		} else l.setMaxLines(1);
		r.addView(l, new LinearLayout.LayoutParams(0, -2, 1f));
		ImageView ch = new ImageView(ctx);
		ch.setImageResource(R.drawable.yi_chevron);
		ch.setImageTintList(ColorStateList.valueOf(0x99FFFFFF));
		r.addView(ch, new LinearLayout.LayoutParams(dp(20), dp(20)));
		r.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(58)));
		return r;
	}

	private TextView text(Context ctx, String s, float size, boolean bold) {
		TextView tv = new TextView(ctx);
		tv.setText(s);
		tv.setTextSize(me.aap.fermata.ui.view.YoldaStyle.type(size) * me.aap.fermata.ui.view.YoldaStyle.textScale(ctx)); // araçta küçük
		tv.setTextColor(0xFFFFFFFF);
		tv.setTypeface(bold ? Typeface.create("sans-serif-medium", Typeface.NORMAL) : Typeface.DEFAULT);
		tv.setShadowLayer(dp(6), 0, dp(1), 0x40000000);
		return tv;
	}

	private int dp(int v) {
		return Math.round(v * requireContext().getResources().getDisplayMetrics().density);
	}
}
