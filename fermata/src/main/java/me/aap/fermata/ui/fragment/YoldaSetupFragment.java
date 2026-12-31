package me.aap.fermata.ui.fragment;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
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

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import me.aap.fermata.R;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.view.YoldaStyle;
import me.aap.utils.app.App;
import me.aap.utils.log.Log;
import me.aap.utils.ui.UiUtils;

/**
 * Araç modu kurulum ekranı (yalnız telefonda). Yolda'nın araçtaki kendi tasarımının açılması için
 * uygulamayı Play Store kaynağıyla yeniden kurar (gömülü Shizuku). Android Auto "Bilinmeyen kaynaklar"
 * adımını da buradan açtırır. Hazır olunca ya da kullanıcı atlayınca ana ekrana geçilir.
 */
public class YoldaSetupFragment extends MainActivityFragment {
	private Object shizukuListener;
	private FrameLayout root;
	private YoldaStyle.Theme t;

	@Override
	public int getFragmentId() {
		return R.id.yolda_setup_fragment;
	}

	@Override
	public CharSequence getTitle() {
		return "Araç modu kurulumu";
	}

	@Override
	public me.aap.utils.ui.view.ToolBarView.Mediator getToolBarMediator() {
		return YoldaFullScreen.instance;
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
		addShizukuListener();
	}

	@Override
	public void onHiddenChanged(boolean hidden) {
		super.onHiddenChanged(hidden);
		if (hidden) permsRequested = forceWizard = false; // bir dahaki girişte yine sihirbaz
		if (!hidden && root != null) render();
	}

	@Override
	public void onDestroyView() {
		if (root != null) root.removeCallbacks(stepPoll);
		removeShizukuListener();
		permsRequested = forceWizard = false;
		super.onDestroyView();
	}

	@SuppressWarnings("unchecked")
	private void addShizukuListener() {
		try {
			rikka.shizuku.Shizuku.OnRequestPermissionResultListener l = (code, result) -> {
				if (!isAdded()) return;
				if (prepareAfterGrant && (result == android.content.pm.PackageManager.PERMISSION_GRANTED)) {
					prepareAfterGrant = false;
					prepare(requireContext(), getActivityDelegate()); // "Arabaya hazırla" tek dokunuşta sürsün
				} else render();
			};
			rikka.shizuku.Shizuku.addRequestPermissionResultListener(l);
			shizukuListener = l;
		} catch (Throwable ignore) {
		}
	}

	private void removeShizukuListener() {
		try {
			if (shizukuListener != null)
				rikka.shizuku.Shizuku.removeRequestPermissionResultListener(
						(rikka.shizuku.Shizuku.OnRequestPermissionResultListener) shizukuListener);
		} catch (Throwable ignore) {
		}
		shizukuListener = null;
	}

	/** Döndürmede (dikey ↔ yatay) ölçüler yeni ekran genişliğine göre baştan hesaplansın. */
	@Override
	public void onConfigurationChanged(@NonNull android.content.res.Configuration newConfig) {
		super.onConfigurationChanged(newConfig);
		if (getView() != null) getView().post(this::render);
	}

	private void render() {
		if (!isAdded() || (getContext() == null)) return; // geç gelen çizim: sayfa kapanmışsa çökmesin
		Context ctx = requireContext();
		t = YoldaStyle.current(ctx);
		root.removeAllViews();
		YoldaStyle.applyScreenBackground(root, t);
		MainActivityDelegate a = getActivityDelegate();

		ScrollView scroll = new ScrollView(ctx);
		scroll.setVerticalScrollBarEnabled(false);
		LinearLayout col = new LinearLayout(ctx);
		col.setOrientation(LinearLayout.VERTICAL);
		col.setPadding(dp(me.aap.fermata.ui.view.YoldaStyle.side(ctx)), dp(me.aap.fermata.ui.view.YoldaStyle.top(ctx)), dp(me.aap.fermata.ui.view.YoldaStyle.side(ctx)), dp(me.aap.fermata.ui.view.YoldaStyle.bottom(ctx)));
		scroll.addView(col, new ScrollView.LayoutParams(-1, -2));
		root.addView(scroll, new FrameLayout.LayoutParams(-1, -1));

		boolean ready = YoldaInstaller.isCarReady(ctx);
		boolean seen = YoldaInstaller.seenInCar(ctx);
		if (permsRequested || (ready && seen && !forceWizard)) { // telefon izinleri (kartlardan gelindi) ya da her şey hazır
			col.addView(text(ctx, (ready && seen) ? "Araç modu hazır ✓" : "Telefon izinleri", 34, true));
			TextView intro = text(ctx, (ready && seen)
					? "Her şey tamam. Telefonu arabaya bağla; araç ekranında “Yolda”ya dokun, bu tasarım açılır."
					: "Araçta telefon ekranı ve kişiler için telefonda bir kez verilecek izinler.", 15, false);
			intro.setTextColor(0xD9FFFFFF);
			intro.setPadding(0, dp(8), 0, dp(20));
			col.addView(intro);
			phoneSteps(ctx, col);
			col.addView(bigButton(ctx, "Ana ekrana geç", true, v -> {
				MainActivityDelegate.skipSetupThisRun = true;
				a.showFragment(R.id.home_fragment);
			}));
			if (me.aap.fermata.ui.view.YoldaPane.wanted(ctx)) me.aap.fermata.ui.view.YoldaPane.fit(col);
			return;
		}
		// sihirbaz: düğmeler altta sabit (küçük ekranda içerik kayar, düğme hep görünür)
		root.removeView(scroll);
		LinearLayout page = new LinearLayout(ctx);
		page.setOrientation(LinearLayout.VERTICAL);
		page.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));
		LinearLayout foot = new LinearLayout(ctx);
		foot.setOrientation(LinearLayout.VERTICAL);
		int side = dp(YoldaStyle.side(ctx));
		foot.setPadding(side, dp(8), side, dp(Math.max(16, YoldaStyle.bottom(ctx))));
		page.addView(foot, new LinearLayout.LayoutParams(-1, -2));
		root.addView(page, new FrameLayout.LayoutParams(-1, -1));
		col.setPadding(col.getPaddingLeft(), col.getPaddingTop(), col.getPaddingRight(), dp(8));
		wizard(ctx, a, col, foot, ready);
		if (me.aap.fermata.ui.view.YoldaPane.wanted(ctx)) me.aap.fermata.ui.view.YoldaPane.fit(col);
	}

	// ---- ilk kurulum sihirbazı: her ekranda tek iş, tek düğme; biten adım kendiliğinden geçilir ----

	/** Telefon kartlarından gelindi: sihirbaz yerine telefon izinleri listesi (sayfa gizlenene dek). */
	private static boolean permsRequested;
	/** Bu çalışmada "Başla"ya basıldı (karşılama bir kez). */
	private static boolean started;
	/** "Arabaya hazırla"ya basıldı: Shizuku izni gelince kurulum kendiliğinden başlasın. */
	private boolean prepareAfterGrant;
	private int shownStep = -1;
	private static final String AA_DONE = "setup_aa_unknown_done";

	/** Telefon izinleri için kurulum ekranını aç (telefon / yansıtma kartları, Ayarlar). */
	public static void openPerms(MainActivityDelegate a) {
		permsRequested = true;
		a.showFragment(R.id.yolda_setup_fragment);
	}

	/** Araç kurulumunu (Ayarlar'dan) yeniden aç: hazır görünse de Android Auto adımları baştan gösterilir. */
	public static void openWizard(MainActivityDelegate a) {
		permsRequested = false;
		forceWizard = true;
		aaRefreshed = false;
		prefs(a.getContext()).edit().remove(AA_DONE).apply();
		a.showFragment(R.id.yolda_setup_fragment);
	}

	/** Ayarlar'dan açıldı: "hazır" özeti yerine sihirbaz. */
	private static boolean forceWizard;

	/** Sihirbazın şu anki adımı: 0 karşılama, 1 Shizuku'yu indir, 2 başlat, 3 hazırla, 4 Android Auto ayarı, 5 bağla. */
	static int wizardStep(boolean ready, boolean started, boolean installed, boolean running, boolean aaDone) {
		if (ready) return aaDone ? 5 : 4;
		if (!started) return 0;
		if (!installed) return 1;
		return running ? 3 : 2;
	}

	private int currentStep(Context ctx, boolean ready) {
		return wizardStep(ready, started, YoldaInstaller.shizukuInstalled(ctx), YoldaInstaller.shizukuRunning(),
				prefs(ctx).getBoolean(AA_DONE, false));
	}

	private static android.content.SharedPreferences prefs(Context ctx) {
		return YoldaInstaller.prefs(ctx);
	}

	/** Shizuku kurulunca / çalışınca ekran kendiliğinden ilerlesin (izin penceresi onResume tetiklemeyebilir). */
	private final Runnable stepPoll = new Runnable() {
		@Override
		public void run() {
			if ((root == null) || !isAdded() || isHidden() || permsRequested) return;
			Context ctx = requireContext();
			if (currentStep(ctx, YoldaInstaller.isCarReady(ctx)) != shownStep) render();
			else root.postDelayed(this, 1500);
		}
	};

	private void wizard(Context ctx, MainActivityDelegate a, LinearLayout col, LinearLayout foot, boolean ready) {
		int step = currentStep(ctx, ready);
		if (step != shownStep) YoldaLog.add("Kurulum sihirbazı: adım " + step);
		shownStep = step;
		root.removeCallbacks(stepPoll);
		if ((step >= 1) && (step <= 3)) root.postDelayed(stepPoll, 1500);
		if (step == 0) {
			col.addView(text(ctx, "Yolda'yı arabana çıkaralım", 32, true));
			col.addView(muted(ctx, "Bir kez yapılır, yaklaşık 5 dakika sürer. Her ekranda tek bir düğmeye basman yeterli."), topMargin(dp(12)));
			String[] names = {"Shizuku'yu indir", "Shizuku'yu başlat", "Yolda'yı arabaya hazırla", "Android Auto'da bir ayar", "Arabaya bağla"};
			LinearLayout list = vbox(ctx, 10);
			for (int i = 0; i < names.length; i++) list.addView(row(ctx, String.valueOf(i + 1), names[i], null, 0));
			col.addView(list, wideTop(dp(28)));
			foot.addView(primary(ctx, "Başla", true, v -> {
				started = true;
				render();
			}), fullWidth(0));
			foot.addView(link(ctx, "Şimdi değil, telefonda kullan", v -> {
				MainActivityDelegate.skipSetupThisRun = true;
				a.showFragment(R.id.home_fragment);
			}));
			return;
		}
		col.addView(progress(ctx, step));
		switch (step) {
			case 1 -> {
				header(ctx, col, "Shizuku'yu indir", "Yolda'nın kendini arabaya hazırlaması için gereken küçük, ücretsiz bir yardımcı. "
						+ "Play Store'da “Yükle”ye bas, sonra buraya dön.");
				status(ctx, foot, "Kurulunca Yolda kendiliğinden devam eder");
				foot.addView(primary(ctx, "Shizuku'yu indir", true, v -> openShizukuStore(ctx)), fullWidth(0));
				foot.addView(link(ctx, "Play Store yok mu? Doğrudan indir", v -> openUrl(ctx, "https://shizuku.rikka.app/download/")));
			}
			case 2 -> {
				boolean dev = devOptionsOn(ctx);
				header(ctx, col, "Shizuku'yu başlat", "Üç kısa iş. Biten satır kendiliğinden ✓ olur.");
				LinearLayout l = vbox(ctx, 10);
				l.addView(row(ctx, dev ? "✓" : "a", "Geliştirici seçeneklerini aç",
						"Ayarlar → Telefon hakkında → “Yapı numarası”na 7 kez dokun.", dev ? 2 : 1));
				l.addView(row(ctx, "b", "Shizuku'yu eşleştir",
						"Shizuku'da “Kablosuz hata ayıklama” → “Eşleştir”. Bildirimden gelen 6 haneli kodu yaz.", dev ? 1 : 0));
				l.addView(row(ctx, "c", "“Başlat”a bas", "Shizuku “çalışıyor” yazınca buraya dön.", 0));
				col.addView(l, wideTop(dp(24)));
				status(ctx, foot, "Shizuku çalışınca Yolda kendiliğinden devam eder");
				foot.addView(dev ? primary(ctx, "Shizuku'yu aç", true, v -> openApp(ctx, "moe.shizuku.privileged.api"))
						: primary(ctx, "Telefon hakkını aç", true, v -> start(ctx, new Intent(Settings.ACTION_DEVICE_INFO_SETTINGS))), fullWidth(0));
				foot.addView(link(ctx, "Takıldım: adım adım anlat", v -> UiUtils.showInfo(ctx, SHIZUKU_HELP)));
			}
			case 3 -> {
				header(ctx, col, "Yolda'yı arabaya hazırla", "Düğmeye bas. Shizuku izin soracak: “Her zaman izin ver”i seç. "
						+ "Sonra telefonun yükleyicisi açılır: “Güncelle”ye bas. Yolda kapanır; yeniden aç, kurulum devam eder.");
				status(ctx, foot, "Yolda yeniden açılınca kendiliğinden devam eder");
				foot.addView(primary(ctx, "Arabaya hazırla", true, v -> {
					if (YoldaInstaller.shizukuGranted()) prepare(ctx, a);
					else {
						prepareAfterGrant = true;
						YoldaInstaller.requestShizuku();
					}
				}), fullWidth(0));
			}
			case 4 -> {
				header(ctx, col, "Android Auto'da bir ayar", "Android Auto, Play Store dışından gelen uygulamaları bu ayar açılmadan göstermez.");
				LinearLayout l = vbox(ctx, 10);
				l.addView(row(ctx, "1", "En alttaki “Sürüm” satırına 10 kez dokun", null, 0));
				l.addView(row(ctx, "2", "Sağ üstte ⋮ → Geliştirici ayarları", null, 0));
				l.addView(row(ctx, "3", "“Bilinmeyen kaynaklar”ı aç", null, 0));
				col.addView(l, wideTop(dp(24)));
				foot.addView(primary(ctx, "Android Auto ayarlarını aç", true, v -> openAndroidAuto(ctx)), fullWidth(0));
				foot.addView(link(ctx, "Yaptım, devam et", v -> {
					prefs(ctx).edit().putBoolean(AA_DONE, true).apply();
					render();
				}));
			}
			default -> {
				if (!aaRefreshed) { // yeni kurulumdan sonra Android Auto eski listeyi tutmasın
					aaRefreshed = true;
					refreshAa(ctx, false);
				}
				header(ctx, col, "Arabaya bağla", "Telefonu arabaya tak (takılıysa çıkarıp yeniden tak). Araç ekranında “Yolda” simgesine dokun.");
				col.addView(muted(ctx, "“Yolda Liste” değil, “Yolda”. Simge yoksa: Android Auto ayarları → Başlatıcıyı özelleştir → "
						+ "Yolda'yı işaretle."), topMargin(dp(18)));
				status(ctx, foot, "Yolda araçta açılınca bu kurulum kendiliğinden kapanır");
				foot.addView(primary(ctx, "Telefonda Yolda'ya geç", true, v -> {
					MainActivityDelegate.skipSetupThisRun = true;
					a.showFragment(R.id.home_fragment);
				}), fullWidth(0));
				foot.addView(link(ctx, "Araçta Yolda yok mu?", v -> refreshAa(ctx, true)));
			}
		}
	}

	static final String SHIZUKU_HELP = "1) Ayarlar → Telefon hakkında → “Yapı numarası”na 7 kez dokun (Geliştirici seçenekleri açılır).\n"
			+ "2) Telefon Wi-Fi'ye bağlı olsun (internet gerekmez, herhangi bir ağ).\n"
			+ "3) Shizuku'yu aç → “Kablosuz hata ayıklama ile başlat” → “Eşleştirme”.\n"
			+ "4) Ayarlar → Geliştirici seçenekleri → Kablosuz hata ayıklama → aç → “Eşleştirme kodu ile cihaz eşleştir”.\n"
			+ "5) Çıkan 6 haneli kodu Shizuku'nun bildirimine yaz.\n"
			+ "6) Shizuku'ya dön → “Başlat”. “Shizuku çalışıyor” yazınca Yolda'ya dön.\n\n"
			+ "Telefon yeniden başlayınca Shizuku kapanır; yalnız 6. adımı yinelemen yeter.";

	private boolean devOptionsOn(Context ctx) {
		try {
			return Settings.Global.getInt(ctx.getContentResolver(), Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0) == 1;
		} catch (Throwable ex) {
			return false;
		}
	}

	private void openShizukuStore(Context ctx) {
		Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=moe.shizuku.privileged.api"));
		if (ctx.getPackageManager().resolveActivity(i, 0) != null) start(ctx, i);
		else openUrl(ctx, "https://play.google.com/store/apps/details?id=moe.shizuku.privileged.api");
	}

	/** Üstte "Adım N / 5" ve beş parçalı ilerleme çubuğu (biten yeşil, şimdiki beyaz). */
	private View progress(Context ctx, int step) {
		LinearLayout r = new LinearLayout(ctx);
		r.setOrientation(LinearLayout.HORIZONTAL);
		r.setGravity(Gravity.CENTER_VERTICAL);
		TextView n = text(ctx, "Adım " + step + " / 5", 14, true);
		n.setTextColor(0xFFC9C2D1);
		r.addView(n, new LinearLayout.LayoutParams(0, -2, 1f));
		for (int i = 1; i <= 5; i++) {
			View seg = new View(ctx);
			android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable();
			g.setCornerRadius(dp(3));
			g.setColor((i < step) ? 0xFF6EE7B7 : (i == step) ? 0xFFF6F1F4 : 0x29FFFFFF);
			seg.setBackground(g);
			LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(28), dp(6));
			lp.leftMargin = dp(6);
			r.addView(seg, lp);
		}
		r.setContentDescription("Adım " + step + " / 5");
		return r;
	}

	private void header(Context ctx, LinearLayout col, String title, String desc) {
		col.addView(text(ctx, title, 30, true), topMargin(dp(32)));
		col.addView(muted(ctx, desc), topMargin(dp(12)));
	}

	private TextView muted(Context ctx, String s) {
		TextView tv = text(ctx, s, 16, false);
		tv.setTextColor(0xFFC9C2D1);
		tv.setLineSpacing(0, 1.2f);
		return tv;
	}

	/** Liste satırı: rozet, başlık, isteğe bağlı açıklama; state 0 bekliyor, 1 şimdiki (çerçeveli), 2 bitti (yeşil). */
	private View row(Context ctx, String badge, String title, @Nullable String desc, int state) {
		LinearLayout r = new LinearLayout(ctx);
		r.setOrientation(LinearLayout.HORIZONTAL);
		r.setPadding(dp(16), dp(14), dp(16), dp(14));
		android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable();
		g.setCornerRadius(dp(18));
		g.setColor((state == 2) ? 0x1A6EE7B7 : (state == 1) ? 0x14FFFFFF : 0x0FFFFFFF);
		if (state == 1) g.setStroke(dp(2) * 3 / 4, 0x8CF6F1F4);
		me.aap.fermata.ui.view.YoldaGlass.paint(r, g);
		TextView b = text(ctx, badge, 14, true);
		b.setGravity(Gravity.CENTER);
		android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
		bg.setShape(android.graphics.drawable.GradientDrawable.OVAL);
		bg.setColor((state == 2) ? 0xFF6EE7B7 : (state == 1) ? 0xFFF6F1F4 : 0x1FFFFFFF);
		me.aap.fermata.ui.view.YoldaGlass.paintSoft(b, bg);
		b.setShadowLayer(0, 0, 0, 0);
		if (state >= 1) b.setTextColor((state == 2) ? 0xFF0F2E22 : 0xFF3A1A2C);
		r.addView(b, new LinearLayout.LayoutParams(dp(30), dp(30)));
		LinearLayout tx = new LinearLayout(ctx);
		tx.setOrientation(LinearLayout.VERTICAL);
		tx.addView(text(ctx, title, 16, true));
		if (desc != null) {
			TextView d = text(ctx, desc, 14, false);
			d.setTextColor(0xFFC9C2D1);
			tx.addView(d, topMargin(dp(4)));
		}
		LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, -2, 1f);
		tlp.leftMargin = dp(14);
		r.addView(tx, tlp);
		r.setContentDescription(title + ((state == 2) ? ", tamam" : ""));
		return r;
	}

	private LinearLayout vbox(Context ctx, int gapDp) {
		LinearLayout l = new LinearLayout(ctx);
		l.setOrientation(LinearLayout.VERTICAL);
		l.setShowDividers(LinearLayout.SHOW_DIVIDER_MIDDLE);
		android.graphics.drawable.GradientDrawable d = new android.graphics.drawable.GradientDrawable();
		d.setSize(1, dp(gapDp));
		l.setDividerDrawable(d);
		return l;
	}

	private void status(Context ctx, LinearLayout col, String s) {
		TextView tv = text(ctx, "●  " + s, 14, false);
		tv.setTextColor(0xFFC9C2D1);
		tv.setGravity(Gravity.CENTER);
		android.text.SpannableString sp = new android.text.SpannableString(tv.getText());
		sp.setSpan(new android.text.style.ForegroundColorSpan(0xFFFDE68A), 0, 1, 0);
		tv.setText(sp);
		LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
		lp.bottomMargin = dp(16);
		col.addView(tv, lp);
	}

	private View link(Context ctx, String s, View.OnClickListener click) {
		TextView tv = text(ctx, s, 15, true);
		tv.setTextColor(0xFFC9C2D1);
		tv.setGravity(Gravity.CENTER);
		tv.setMinHeight(dp(48));
		tv.setPadding(dp(12), dp(12), dp(12), dp(12));
		tv.setClickable(true);
		tv.setFocusable(true);
		tv.setOnClickListener(click);
		LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
		lp.topMargin = dp(6);
		tv.setLayoutParams(lp);
		return tv;
	}

	/** Sihirbazın ana düğmesi: dolu açık renk, koyu yazı (tasarımdaki gibi), 60 dp. */
	private View primary(Context ctx, String label, boolean enabled, View.OnClickListener click) {
		View b = bigButton(ctx, label, enabled, click);
		if (b instanceof TextView tv) {
			android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable();
			g.setCornerRadius(dp(999));
			g.setColor(me.aap.fermata.ui.view.YoldaGlass.primary(ctx, 0xFFF6F1F4));
			me.aap.fermata.ui.view.YoldaGlass.paint(tv, g);
			tv.setTextColor(me.aap.fermata.ui.view.YoldaGlass.primaryInk(ctx, 0xFF3A1A2C));
			tv.setShadowLayer(0, 0, 0, 0);
			tv.setTextSize(me.aap.fermata.ui.view.YoldaStyle.type(18) * me.aap.fermata.ui.view.YoldaStyle.textScale(ctx));
		}
		return b;
	}

	private LinearLayout.LayoutParams wideTop(int top) {
		LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
		lp.topMargin = top;
		return lp;
	}

	private LinearLayout.LayoutParams fullWidth(int top) {
		LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(60));
		lp.topMargin = top;
		return lp;
	}

	/** Telefon ekranı (Yolda Telefon / Ekran yansıtma) için telefonda bir kez verilecek izinler. */
	private void phoneSteps(Context ctx, LinearLayout col) {
		TextView h = text(ctx, "Telefon ekranı için izinler", 24, true);
		h.setPadding(0, dp(18), 0, dp(6));
		col.addView(h);
		TextView in = text(ctx, "Araçta telefonundaki uygulamaları kullanmak ve ekranı yansıtmak için bunları arabaya "
				+ "binmeden önce telefonda bir kez ver. Araç bağlıyken bu pencereler açılamıyor.", 14, false);
		in.setTextColor(0xCCFFFFFF);
		in.setPadding(0, 0, 0, dp(14));
		col.addView(in);
		boolean ov = YoldaPhonePerms.overlay(ctx), ws = YoldaPhonePerms.writeSettings(ctx),
				ac = YoldaPhonePerms.accessibility(ctx);
		col.addView(step(ctx, ov ? "✓" : "1", "Diğer uygulamaların üzerinde gösterme",
				"Telefondaki uygulama listesinin araçta açılabilmesi için.",
				ov ? null : "İzni ver", v -> YoldaPhonePerms.openOverlay(ctx), ov));
		col.addView(step(ctx, ws ? "✓" : "2", "Sistem ayarlarını değiştirme",
				"Yansıtmada ekran yönü ve parlaklık için.",
				ws ? null : "İzni ver", v -> YoldaPhonePerms.openWriteSettings(ctx), ws));
		col.addView(step(ctx, ac ? "✓" : "3", "Erişilebilirlik → Yolda V2",
				"Araç ekranından dokunabilmek için. Ayarlar → Erişilebilirlik → Yüklü uygulamalar → Yolda V2 → Aç.\n"
						+ "Anahtar soluk ve basılmıyorsa (Android 13+ “Kısıtlanmış ayar”): Uygulama bilgisi → sağ üstteki ⋮ "
						+ "→ “Kısıtlanmış ayarlara izin ver”, sonra yeniden dene.",
				ac ? null : "Erişilebilirliği aç", v -> YoldaPhonePerms.openAccessibility(ctx), ac));
		if (!ac) col.addView(step(ctx, "?", "Erişilebilirlik anahtarı basılmıyor mu?",
				"Uygulama bilgisini aç → sağ üstteki ⋮ → “Kısıtlanmış ayarlara izin ver”.",
				"Uygulama bilgisini aç", v -> YoldaPhonePerms.openAppInfo(ctx), false));
		boolean cp = (ctx.checkSelfPermission(android.Manifest.permission.CALL_PHONE) == android.content.pm.PackageManager.PERMISSION_GRANTED)
				&& (ctx.checkSelfPermission(android.Manifest.permission.READ_CONTACTS) == android.content.pm.PackageManager.PERMISSION_GRANTED)
				&& (ctx.checkSelfPermission(android.Manifest.permission.READ_PHONE_STATE) == android.content.pm.PackageManager.PERMISSION_GRANTED);
		col.addView(step(ctx, cp ? "✓" : "★", "Arama ve rehber",
				"Araçta Kişiler kartından ve sesle (\"Annemi ara\") arayabilmek için. Araçtayken bu izin istenemiyor.",
				cp ? null : "İzni ver", v -> MainActivityDelegate.get(ctx).getAppActivity()
						.checkPermissions(android.Manifest.permission.CALL_PHONE, android.Manifest.permission.READ_CONTACTS,
								android.Manifest.permission.READ_PHONE_STATE)
						.onCompletion((r, err) -> {
							me.aap.fermata.ui.view.YoldaCallScreen.start(MainActivityDelegate.get(ctx)); // arama ekranı dinlemeye başlasın
							if (isAdded()) render();
						}), cp));
		if (me.aap.fermata.BuildConfig.AUTO) {
			boolean bt = YoldaCarOpen.hasPermission(ctx);
			col.addView(step(ctx, bt ? "✓" : "★", "Araçta kendisi açılsın (yakındaki cihazlar)",
					"Arabaya bağlanınca Yolda araç ekranına kendisi gelir ve son dinlediğin sürer; uygulama kapalı olsa da. "
							+ "İzin yalnız arabanın Bluetooth'unu fark etmek için. Ayarlar → Araç bölümünden kapatılır.",
					bt ? null : "İzni ver", v -> YoldaCarOpen.askPermission(MainActivityDelegate.get(ctx), () -> {
						if (isAdded()) render();
					}), bt));
		}
		boolean mp = YoldaMedia.hasPermission(ctx);
		col.addView(step(ctx, mp ? "✓" : "★", "Videolar ve fotoğraflar",
				"Medya kartında telefondaki son videolar (Yolda'da oynar) ve fotoğraflar (yalnız telefonda). Yalnız okunur.",
				mp ? null : "İzni ver", v -> MainActivityDelegate.get(ctx).getAppActivity().checkPermissions(YoldaMedia.permissions())
						.onCompletion((r, err) -> {
							if (isAdded()) render();
						}), mp));
		boolean ca = YoldaCalendar.hasPermission(ctx);
		col.addView(step(ctx, ca ? "✓" : "★", "Takvim",
				"Takvim kartında bugünkü ve yarınki etkinlikler, sesle \"bugün ne var\". Yalnız okunur.",
				ca ? null : "İzni ver", v -> MainActivityDelegate.get(ctx).getAppActivity()
						.checkPermissions(android.Manifest.permission.READ_CALENDAR)
						.onCompletion((r, err) -> {
							if (isAdded()) render();
						}), ca));
		boolean ma = YoldaMessages.hasAccess(ctx);
		col.addView(step(ctx, ma ? "✓" : "★", "Mesajları sesli oku (WhatsApp, Telegram, SMS)",
				"Araçta gelen mesaj sesli okunur, \"Merhaba Yolda, yanıtla geliyorum\" diye sesle yanıtlanır. Ayarlar → "
						+ "Bildirimlere erişim → Yolda V2 → Aç.",
				ma ? null : "İzni ver", v -> {
					try {
						startActivity(YoldaMessages.accessSettings());
					} catch (Throwable ex) {
						me.aap.fermata.ui.view.YoldaStyle.toast(ctx, "Ayarlar açılamadı");
					}
				}, ma));
		col.addView(step(ctx, "4", "Ekran paylaşımı",
				"Araçta Telefon ya da Ekran yansıtma kartına ilk dokunduğunda telefonda “Paylaşımı / kaydı başlat” "
						+ "onayı çıkar; onayla. Android her oturumda bir kez sorar.", null, null, false));
	}

	@Override
	public void onResume() {
		super.onResume();
		if ((root != null) && isAdded()) render(); // ayarlardan dönünce ✓ durumları yenilensin
	}

	/** Bu çalışmada Android Auto bir kez yenilendi mi (son adım). */
	private static boolean aaRefreshed;

	/** Android Auto'yu Shizuku ile yeniden başlatır; yardım istendiyse kontrol listesini gösterir. */
	private void refreshAa(Context ctx, boolean help) {
		String src = YoldaInstaller.sourceSummary(ctx);
		boolean ok = YoldaInstaller.isCarReady(ctx);
		App.get().getExecutor().submit(() -> {
			String err = YoldaInstaller.refreshAndroidAuto();
			YoldaLog.add("Android Auto yenilendi: " + ((err == null) ? "tamam" : err) + " · kurulum kaynağı " + src);
			if (help) App.get().getHandler().post(() -> UiUtils.showInfo(ctx, carHelp(ok, src, err)));
		});
	}

	static String carHelp(boolean ready, String src, @Nullable String err) {
		return (ready ? "✓ Kurulum kaynağı uygun (" + src + ")\n"
				: "✗ Kurulum kaynağı uygun değil (" + src + "). Bu sayfada “Arabaya hazırla”ya bas.\n")
				+ ((err == null) ? "✓ Android Auto yenilendi\n" : "✗ Android Auto yenilenemedi (" + err + ")\n")
				+ "1) Telefonu arabadan çıkar, 5 saniye bekle, yeniden tak.\n"
				+ "2) Android Auto ayarları → Geliştirici ayarları → “Bilinmeyen kaynaklar” açık mı?\n"
				+ "3) Android Auto ayarları → Başlatıcıyı özelleştir → listede “Yolda”yı işaretle.\n"
				+ "4) Hâlâ yoksa: Ayarlar → Uygulamalar → Android Auto → Depolama → Önbelleği temizle, sonra yeniden tak.";
	}

	private void prepare(Context ctx, MainActivityDelegate a) {
		UiUtils.showInfo(ctx, "Yükleyici açılıyor… “Güncelle”ye bas.");
		YoldaInstaller.makeCarReady(ctx).main().onSuccess(err -> {
			if (err == null) YoldaLog.add("Araç modu: yükleyici Play Store kaynağıyla açıldı");
			else {
				YoldaLog.add("Araç modu hazırlanamadı: " + err);
				UiUtils.showAlert(ctx, err);
			}
			if (isAdded()) render();
		});
	}

	// ---- parçalar ----

	private View step(Context ctx, String no, String title, String desc, @Nullable String btn,
										@Nullable View.OnClickListener click, boolean done) {
		LinearLayout card = new LinearLayout(ctx);
		card.setOrientation(LinearLayout.VERTICAL);
		card.setPadding(dp(20), dp(18), dp(20), dp(18));
		card.setBackground(YoldaStyle.glass(ctx, t, 26));
		me.aap.fermata.ui.view.YoldaPane.kind(card, me.aap.fermata.ui.view.YoldaPane.CARD);
		LinearLayout head = new LinearLayout(ctx);
		head.setOrientation(LinearLayout.HORIZONTAL);
		head.setGravity(Gravity.CENTER_VERTICAL);
		TextView badge = text(ctx, no, 18, true);
		badge.setGravity(Gravity.CENTER);
		badge.setBackground(YoldaStyle.selected(ctx, 999));
		head.addView(badge, new LinearLayout.LayoutParams(dp(40), dp(40)));
		TextView tt = text(ctx, title, 20, true);
		tt.setPadding(dp(14), 0, 0, 0);
		head.addView(tt);
		card.addView(head);
		TextView d = text(ctx, desc, 14, false);
		d.setTextColor(0xCCFFFFFF);
		d.setPadding(0, dp(10), 0, 0);
		card.addView(d);
		if (btn != null) {
			card.addView(bigButton(ctx, btn, click != null, click), topMargin(dp(14)));
		}
		LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
		lp.bottomMargin = dp(16);
		card.setLayoutParams(lp);
		if (done) card.setAlpha(0.7f);
		return card;
	}

	@SuppressLint("ClickableViewAccessibility")
	private View bigButton(Context ctx, String label, boolean enabled, @Nullable View.OnClickListener click) {
		TextView b = text(ctx, label, 16, true);
		b.setGravity(Gravity.CENTER);
		b.setPadding(dp(22), dp(14), dp(22), dp(14));
		b.setBackground(enabled ? YoldaStyle.selected(ctx, 999) : YoldaStyle.glass(ctx, t, 999));
		b.setClickable(enabled);
		if (enabled && (click != null)) {
			b.setOnClickListener(click);
			b.setOnTouchListener((v, e) -> {
				int act = e.getActionMasked();
				if (act == MotionEvent.ACTION_DOWN) v.animate().scaleX(0.97f).scaleY(0.97f).setDuration(80).start();
				else if (act == MotionEvent.ACTION_UP || act == MotionEvent.ACTION_CANCEL)
					v.animate().scaleX(1f).scaleY(1f).setDuration(140).start();
				return false;
			});
		}
		return b;
	}

	/**
	 * Android Auto'nun ayar ekranı: yeni telefonlarda Android Auto'nun simgesi yok; ayar ekranını
	 * paketin dışa açık etkinlikleri arasından bulur, bulamazsa uygulama bilgisine gider.
	 */
	private void openAndroidAuto(Context ctx) {
		String aa = "com.google.android.projection.gearhead";
		android.content.pm.PackageManager pm = ctx.getPackageManager();
		Intent i = pm.getLaunchIntentForPackage(aa);
		if (i == null) {
			Intent pref = new Intent(Intent.ACTION_APPLICATION_PREFERENCES).setPackage(aa);
			if (!pm.queryIntentActivities(pref, 0).isEmpty()) i = pref;
		}
		if (i == null) {
			try {
				android.content.pm.PackageInfo pi = pm.getPackageInfo(aa, android.content.pm.PackageManager.GET_ACTIVITIES);
				android.content.pm.ActivityInfo best = null;
				if (pi.activities != null) {
					for (android.content.pm.ActivityInfo ai : pi.activities) {
						if (!ai.exported) continue;
						String n = ai.name.toLowerCase(java.util.Locale.ROOT);
						if (n.contains("settings") && (best == null || n.contains("companion"))) best = ai;
					}
				}
				if (best != null) i = new Intent().setClassName(aa, best.name);
			} catch (Exception ignore) {
			}
		}
		if (i == null) i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + aa));
		try {
			ctx.getApplicationContext().startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
		} catch (Exception ex) {
			start(ctx, new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + aa)));
		}
	}

	private void openApp(Context ctx, String pkg) {
		Intent i = ctx.getPackageManager().getLaunchIntentForPackage(pkg);
		if (i != null) start(ctx, i);
		else openUrl(ctx, "https://shizuku.rikka.app/");
	}

	private void openUrl(Context ctx, String url) {
		start(ctx, new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
	}

	private void start(Context ctx, Intent i) {
		try {
			ctx.getApplicationContext().startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
		} catch (Exception ex) {
			Log.e(ex, "Açılamadı: ", i);
		}
	}

	private TextView text(Context ctx, String s, float size, boolean bold) {
		TextView tv = me.aap.fermata.ui.view.YoldaKit.whole(new TextView(ctx));
		tv.setText(s);
		tv.setTextSize(me.aap.fermata.ui.view.YoldaStyle.type(size) * me.aap.fermata.ui.view.YoldaStyle.textScale(ctx)); // araçta küçük
		tv.setTextColor(0xFFFFFFFF);
		tv.setTypeface(bold ? Typeface.create("sans-serif-medium", Typeface.NORMAL) : Typeface.DEFAULT);
		tv.setShadowLayer(dp(6), 0, dp(1), 0x40000000);
		return tv;
	}

	private LinearLayout.LayoutParams topMargin(int px) {
		LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
		lp.topMargin = px;
		return lp;
	}

	private int dp(int v) {
		return Math.round(v * requireContext().getResources().getDisplayMetrics().density);
	}
}
