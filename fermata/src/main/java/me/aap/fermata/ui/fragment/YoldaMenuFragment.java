package me.aap.fermata.ui.fragment;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Outline;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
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

import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.IntConsumer;

import me.aap.fermata.BuildConfig;
import me.aap.fermata.R;
import me.aap.fermata.addon.AddonManager;
import me.aap.fermata.ui.activity.MainActivity;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.activity.MainActivityPrefs;
import me.aap.fermata.ui.view.YoldaCarArt;
import me.aap.fermata.ui.view.YoldaIdleClock;
import me.aap.fermata.ui.view.YoldaKit;
import me.aap.fermata.ui.view.YoldaMotion;
import me.aap.fermata.ui.view.YoldaOne;
import me.aap.fermata.ui.view.YoldaOwnCar;
import me.aap.fermata.ui.view.YoldaPane;
import me.aap.fermata.ui.view.YoldaStyle;
import me.aap.fermata.ui.view.YoldaThemePicker;
import me.aap.fermata.util.Utils;
import me.aap.utils.ui.fragment.ActivityFragment;

/**
 * Ayarlar (kullanıcı onayı 27 Ara): kısayollar ve sekiz bölüm; bölümler aynı sayfanın içinde açılır, Geri bir üst
 * bölüme döner. Kurulum ve onarım eksikleri bulup düzeltir, Yenilikler sürüm notlarını, Hakkında gizlilik, lisans,
 * yedek ve tanı işlerini toplar.
 */
public class YoldaMenuFragment extends MainActivityFragment {
	/** Bölümler. */
	public static final String HOME = "", LOOK = "gorunum", VOICE = "ses", PLAY = "oynatma", CAR = "arac", ACCOUNTS = "hesaplar",
			REPAIR = "onarim", NEWS = "yenilikler", ABOUT = "hakkinda", PRIVACY = "gizlilik", LICENSES = "lisans", PICK = "secim", LOG = "gunluk", FORM = "giris", MYCAR = "arabam",
			CARLOOK = "araba_renk", CARPLACES = "araba_yer", OWNCAR = "araba_ekle";
	static final String SOURCE = "https://github.com/yunusemreakdeniz/YoldaV2";
	private static final int GOOD = 0xFF9BE3B0, WARN = 0xFFFFC46B;

	/** Dışarıdan istenen bölüm; sayfa gösterilince açılır. */
	@Nullable
	private static String wanted;
	/** Son bölüm: Temalar ya da Uzman ayarları gibi alt sayfadan dönünce aynı yerden sürer. */
	private static final ArrayDeque<String> last = new ArrayDeque<>();

	private final ArrayDeque<String> trail = new ArrayDeque<>();

	/**
	 * Seçim sayfası: seçenekler ayrı pencerede değil, sayfanın içinde. {@code arts}: seçeneklerin resimleri (yoksa null).
	 * {@code deeper}: dokununca yeni bir seçim açılır, buraya Geri ile dönülür.
	 */
	private record Choice(String title, @Nullable String note, String[] options, int sel, @Nullable int[] arts, boolean deeper, IntConsumer pick) {
	}

	/** Açık seçimler, en üstteki görünen; her çizimde baştan kurulur ki durumları güncel olsun. */
	private final ArrayDeque<java.util.function.Supplier<Choice>> picks = new ArrayDeque<>();

	/** Yazı girişi sayfası. {@code values} yazdıkça dolar ki ekran dönünce yazılan kaybolmasın; {@code site}: anahtarın alındığı adres. */
	private record Form(String title, String note, @Nullable String site, boolean code, String[] labels, String[] hints, String[] values, String button,
											java.util.function.Predicate<String[]> done, @Nullable Runnable remove) {
	}

	@Nullable
	private Form form;
	private String page = HOME;
	private boolean keep;
	private FrameLayout root;

	/** Ayarları verilen bölümde açar. */
	public static void open(MainActivityDelegate a, String page) {
		wanted = page;
		if ((a.getActiveFragment() instanceof YoldaMenuFragment f) && (f.root != null)) {
			f.arrive();
			f.render();
		} else a.showFragment(R.id.yolda_menu_fragment);
	}

	/** Açık bölüm (testler). */
	String page() {
		return page;
	}

	@Override
	public int getFragmentId() {
		return R.id.yolda_menu_fragment;
	}

	@Override
	public CharSequence getTitle() {
		return "Ayarlar";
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
	public void switchingFrom(@Nullable ActivityFragment from) {
		super.switchingFrom(from);
		int id = (from == null) ? 0 : from.getFragmentId();
		keep = (id == R.id.yolda_theme_fragment) || (id == R.id.settings_fragment) || (id == me.aap.utils.R.id.file_picker)
				|| (id == R.id.yolda_setup_fragment);
	}

	/** Hangi bölümle açılacağı: istenen, alt sayfadan dönülüyorsa kalınan, değilse baş sayfa. */
	private void arrive() {
		String w = wanted;
		wanted = null;
		trail.clear();
		picks.clear();
		if (w != null) {
			if (!HOME.equals(w)) trail.push(HOME);
			page = w;
			if (root != null) root.setTag(R.id.yolda_scroll, 0);
		} else if (keep && !last.isEmpty()) {
			trail.addAll(last);
			page = trail.pop();
		} else page = HOME;
		keep = false;
		leavePicks();
	}

	/** Seçim ve giriş sayfası ekranla birlikte kapanır (kurulurkenki ekranı tutar): ait olduğu bölüme dönülür. */
	private void leavePicks() {
		picks.clear();
		form = null;
		while (PICK.equals(page) || FORM.equals(page)) page = trail.isEmpty() ? HOME : trail.pop();
	}

	private void go(String to) {
		trail.push(page);
		turn(to);
	}

	private void turn(String to) {
		page = to;
		queue = null;
		root.setTag(R.id.yolda_scroll, 0); // yeni bölüm baştan başlar
		render();
		View v = root.getChildAt(0);
		if ((v == null) || YoldaMotion.reduced()) return;
		v.setAlpha(0f);
		v.animate().alpha(1f).setDuration(160).start();
	}

	@Override
	public boolean onBackPressed() {
		if (HOME.equals(page) || (root == null)) return super.onBackPressed();
		YoldaCarWorkshop w = OWNCAR.equals(page) ? YoldaCarWorkshop.find(root) : null;
		if ((w != null) && w.back()) return true;
		back();
		return true;
	}

	private void back() {
		if (PICK.equals(page) && !picks.isEmpty()) picks.pop();
		if (FORM.equals(page)) {
			hideKeyboard();
			form = null;
		}
		turn(trail.isEmpty() ? HOME : trail.pop());
	}

	private void ask(java.util.function.Supplier<Choice> c) {
		picks.push(c);
		go(PICK);
	}

	@Nullable
	@Override
	public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
													 @Nullable Bundle savedInstanceState) {
		root = new FrameLayout(requireContext());
		if (HOME.equals(page) || (wanted != null)) arrive(); // tema değişince aynı bölüm yeniden kurulur
		else leavePicks();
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

	@Override
	public void onHiddenChanged(boolean hidden) {
		super.onHiddenChanged(hidden);
		if (root == null) return;
		if (hidden) {
			last.clear();
			last.addAll(trail);
			last.push(page);
			queue = null;
			return;
		}
		arrive();
		render();
	}

	/** Sistem ayarından dönüldü: denetimler yenilenir, "Sırayla onar" sıradaki işe geçer. */
	@Override
	public void onResume() {
		super.onResume();
		if ((root == null) || isHidden() || !REPAIR.equals(page)) return;
		render();
		if ((queue != null) && queueScreen) root.postDelayed(this::repairNext, 500);
	}

	@Override
	public void onDestroyView() {
		queue = null;
		super.onDestroyView();
	}

	/** Döndürmede (dikey ↔ yatay) ölçüler yeni ekran genişliğine göre baştan hesaplansın. */
	@Override
	public void onConfigurationChanged(@NonNull android.content.res.Configuration newConfig) {
		super.onConfigurationChanged(newConfig);
		if (getView() != null) getView().post(this::render);
	}

	private void render() {
		if (!isAdded() || (getContext() == null) || (root == null)) return; // geç gelen çizim: sayfa kapanmışsa çökmesin
		Context ctx = requireContext();
		MainActivityDelegate a = getActivityDelegate();
		root.removeAllViews();
		switch (page) {
			case LOOK -> group(ctx, "Görünüm", look(ctx, a));
			case MYCAR -> myCar(ctx, a);
			case CARLOOK -> carLook(ctx, a);
			case CARPLACES -> carPlaces(ctx, a);
			case OWNCAR -> workshop(ctx);
			case VOICE -> group(ctx, "Ses ve asistan", voice(ctx, a));
			case PLAY -> group(ctx, "Oynatma", play(ctx, a));
			case CAR -> group(ctx, "Araç", car(ctx, a));
			case ACCOUNTS -> group(ctx, "Hesaplar", accounts(ctx, a));
			case REPAIR -> repair(ctx, a);
			case NEWS -> news(ctx, a);
			case ABOUT -> about(ctx, a);
			case PRIVACY -> privacy(ctx);
			case LICENSES -> licenses(ctx);
			case LOG -> log(ctx, a);
			case PICK -> choose(ctx);
			case FORM -> fill(ctx, a);
			default -> home(ctx, a);
		}
	}

	// ---- baş sayfa ----

	private void home(Context ctx, MainActivityDelegate a) {
		LinearLayout col = YoldaKit.page(root, ctx);
		col.addView(YoldaKit.header(ctx, "Ayarlar", null, YoldaKit.pill(ctx, "Çıkış", YoldaKit.Kind.GHOST, 0, v -> exit(ctx, a))));

		List<View> go = new ArrayList<>();
		go.add(shortcut(ctx, R.drawable.yi_star, "Favoriler", v -> a.showFragment(R.id.favorites_fragment)));
		go.add(shortcut(ctx, R.drawable.yi_history, "Çalan", v -> {
			if (a.hasCurrent()) a.goToCurrent();
			else YoldaStyle.toast(ctx, "Henüz bir şey çalmadın");
		}));
		go.add(shortcut(ctx, R.drawable.yi_movie, "Dosyalar", v -> a.showFragment(R.id.folders_fragment)));
		go.add(shortcut(ctx, R.drawable.yi_list, "Listeler", v -> a.showFragment(R.id.playlists_fragment)));
		if (AddonManager.get().hasAddon(R.id.web_browser_fragment))
			go.add(shortcut(ctx, R.drawable.yi_globe, "Tarayıcı", v -> a.showFragment(R.id.web_browser_fragment)));
		YoldaKit.add(col, new YoldaKit.AutoGrid(ctx, 96, 8, go).stretch(), 8);

		int bad = YoldaChecks.problems(YoldaChecks.all(ctx));
		int build = YoldaUpdate.buildNumber(BuildConfig.VERSION_NAME);
		String newer = YoldaUpdate.newer(ctx, build), v2 = (build > 0) ? ("v2-" + build) : "Deneme sürümü";
		int sleep = sleepLeft();
		List<View> cells = new ArrayList<>();
		cells.add(cell(ctx, R.drawable.yi_palette, "Görünüm", YoldaStyle.isAuto(ctx) ? "Gündüz ve gece otomatik"
				: (YoldaStyle.label(ctx) + (a.isCarActivity() ? "" : (" · " + YoldaDeckFragment.homeViewName(homeView(ctx))))), 0, LOOK));
		cells.add(cell(ctx, R.drawable.yi_mic, "Ses ve asistan", YoldaWake.isEnabled(ctx) ? "Adıyla uyanır" : "Uyanma kapalı", 0, VOICE));
		cells.add(cell(ctx, R.drawable.yi_play, "Oynatma", YoldaStyle.videoQualityLabel(YoldaStyle.videoQuality(ctx))
				+ ((sleep > 0) ? (" · uyku " + sleep + " dk") : " · uyku kapalı"), 0, PLAY));
		cells.add(cell(ctx, R.drawable.yi_car, "Araç", (YoldaCarOpen.isEnabled(ctx) && YoldaCarOpen.hasPermission(ctx))
				? "Kendisi açılır" : "Elle açılır", 0, CAR));
		cells.add(cell(ctx, R.drawable.yi_key, "Hesaplar", connected(ctx), 0, ACCOUNTS));
		cells.add(cell(ctx, R.drawable.yi_wrench, "Onarım", (bad == 0) ? "Her şey yolunda" : (bad + " eksik var"),
				(bad == 0) ? GOOD : WARN, REPAIR));
		cells.add(cell(ctx, R.drawable.yi_spark, "Yenilikler", (newer != null) ? (newer + " hazır") : (v2
				+ ((YoldaUpdate.checkedAt(ctx) > 0) ? " · güncel" : "")), (newer != null) ? WARN : GOOD, NEWS));
		cells.add(cell(ctx, R.drawable.yi_info, "Hakkında", "Sürüm, gizlilik", 0, ABOUT));
		int w = ctx.getResources().getConfiguration().screenWidthDp;
		YoldaKit.add(col, new YoldaKit.AutoGrid(ctx, Math.max(130, w / 7), 10, cells).even(), 12);
	}

	private View shortcut(Context ctx, @DrawableRes int icon, String name, View.OnClickListener click) {
		TextView b = YoldaKit.pill(ctx, name, YoldaKit.Kind.GHOST, icon, click);
		b.setTextSize(YoldaStyle.type(14) * YoldaStyle.textScale(ctx));
		boolean narrow = ctx.getResources().getConfiguration().screenWidthDp < 820; // ad küçülmeden sığsın
		int s = dp(narrow ? 16 : 18);
		b.setPadding(dp(narrow ? 8 : 10), 0, dp(narrow ? 8 : 10), 0);
		b.setCompoundDrawablePadding(dp(narrow ? 4 : 6));
		android.graphics.drawable.Drawable d = b.getCompoundDrawablesRelative()[0];
		if (d != null) {
			d.setBounds(0, 0, s, s);
			b.setCompoundDrawablesRelative(d, null, null, null);
		}
		return b;
	}

	/** Bölüm kutusu: yuvarlak simge, adı, o anki durumu. Uyarı varsa simgenin köşesinde nokta. */
	private View cell(Context ctx, @DrawableRes int icon, String name, String state, int color, String to) {
		LinearLayout b = YoldaKit.card(ctx, 10, 22);
		b.setGravity(Gravity.CENTER_HORIZONTAL); // üstten: durumu iki satır olan kutunun simgesi yukarı kaymasın
		b.setClickable(true);
		b.setFocusable(true);
		b.setContentDescription(name + ", " + state);
		b.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			go(to);
		});
		int h = ctx.getResources().getConfiguration().screenHeightDp;
		b.setMinimumHeight(dp(YoldaPane.wanted(ctx) ? Math.max(96, Math.min(160, (h - 164) / 2)) : 124));
		FrameLayout f = new FrameLayout(ctx);
		f.addView(roundIcon(ctx, icon, 0, 44), new FrameLayout.LayoutParams(dp(44), dp(44), Gravity.CENTER));
		if (color == WARN) {
			View dot = new View(ctx);
			dot.setBackground(YoldaKit.fill(ctx, WARN, 999));
			f.addView(dot, new FrameLayout.LayoutParams(dp(11), dp(11), Gravity.TOP | Gravity.END));
		}
		b.addView(f, new LinearLayout.LayoutParams(dp(48), dp(48)));
		TextView n = YoldaKit.text(ctx, name, 16, true, YoldaKit.theme(ctx).ink);
		n.setGravity(Gravity.CENTER);
		n.setMaxLines(2);
		n.setIncludeFontPadding(false);
		b.addView(n, top(6));
		TextView s = YoldaKit.text(ctx, state, 13, false, (color != 0) ? color : YoldaKit.theme(ctx).muted);
		s.setGravity(Gravity.CENTER);
		s.setMaxLines(2);
		s.setIncludeFontPadding(false);
		b.addView(s, top(4));
		return b;
	}

	private void exit(Context ctx, MainActivityDelegate a) {
		a.createDialogBuilder(ctx).setTitle("Yolda kapansın mı?")
				.setMessage("Çalan da durur.")
				.setPositiveButton("Kapat", (d, w) -> {
					a.getMediaSessionCallback().onStop();
					a.finish();
					if (a.isCarActivityNotMirror()) a.getHandler().postDelayed(() -> System.exit(0), 500);
				}).setNegativeButton("Vazgeç", null).show();
	}

	private static String connected(Context ctx) {
		if (YoldaTomTom.isEnabled(ctx) && YoldaTomTom.keyBad) return "TomTom anahtarı geçersiz"; // "bağlı" yazıp yanıltmasın
		List<String> l = new ArrayList<>();
		if (YoldaGemini.isEnabled(ctx)) l.add("Gemini");
		if (YoldaTomTom.isEnabled(ctx)) l.add("TomTom");
		return l.isEmpty() ? "Bağlı değil" : (l.size() > 1) ? "İkisi de bağlı" : (l.get(0) + " bağlı");
	}

	// ---- ortak parçalar ----

	private LinearLayout.LayoutParams top(int topDp) {
		LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
		lp.topMargin = dp(topDp);
		return lp;
	}

	/** Saydam yuvarlak zeminde simge; {@code color} 0: temanın yumuşak vurgusu. */
	private static View roundIcon(Context ctx, @DrawableRes int icon, int color, int sizeDp) {
		FrameLayout f = new FrameLayout(ctx);
		android.graphics.drawable.GradientDrawable g = (android.graphics.drawable.GradientDrawable) YoldaKit.fill(ctx, 0x1FFFFFFF, 999);
		g.setStroke(Math.max(1, YoldaKit.dp(ctx, 1)), 0x33FFFFFF);
		f.setBackground(g);
		ImageView iv = new ImageView(ctx);
		iv.setImageResource(icon);
		iv.setImageTintList(ColorStateList.valueOf((color != 0) ? color
				: YoldaKokpitPalette.blend(YoldaStyle.signal(ctx) | 0xFF000000, 0xFFFFFFFF, .35f)));
		int s = YoldaKit.dp(ctx, sizeDp * .54f);
		f.addView(iv, new FrameLayout.LayoutParams(s, s, Gravity.CENTER));
		f.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
		return f;
	}

	private static void lead(Context ctx, LinearLayout row, @DrawableRes int icon, int color) {
		LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(YoldaKit.dp(ctx, 40), YoldaKit.dp(ctx, 40));
		ip.rightMargin = YoldaKit.dp(ctx, 12);
		row.addView(roundIcon(ctx, icon, color, 40), 0, ip);
	}

	/** Ayar satırı: simge, ad ve altında değeri, sağda ok ya da verilen öğe. */
	private static LinearLayout line(Context ctx, @DrawableRes int icon, int color, String name, @Nullable String state,
																	 @Nullable View right, @Nullable View.OnClickListener click) {
		LinearLayout r = YoldaKit.row(ctx, 0, 0, name, state, (right != null) ? right : (click != null) ? YoldaKit.chevron(ctx) : null, click);
		lead(ctx, r, icon, color);
		if ((color != 0) && (r.getChildAt(1) instanceof ViewGroup tl) && (tl.getChildAt(1) instanceof TextView s)) s.setTextColor(color);
		return r;
	}

	/** Anahtarlı satır: bütün satır dokununca değişir. */
	private LinearLayout flip(Context ctx, @DrawableRes int icon, String name, String state, boolean on, Runnable toggle) {
		LinearLayout r = YoldaKit.switchRow(ctx, name, state, on, () -> {
			toggle.run();
			render();
		});
		lead(ctx, r, icon, 0);
		return r;
	}

	/** Seçenekli satır: dokununca seçenekler kendi sayfasında. */
	private View choice(Context ctx, @DrawableRes int icon, String name, String[] options, int sel, IntConsumer pick) {
		return choice(ctx, icon, name, options, sel, null, pick);
	}

	private View choice(Context ctx, @DrawableRes int icon, String name, String[] options, int sel, @Nullable int[] arts, IntConsumer pick) {
		return line(ctx, icon, 0, name, options[sel], null, v -> ask(() -> new Choice(name, null, options, sel, arts, false, pick)));
	}

	/** Seçim sayfası: seçili olanda onay işareti; seçince bir üst bölüme döner. */
	private void choose(Context ctx) {
		Choice c = picks.element().get();
		List<View> rows = new ArrayList<>();
		for (int i = 0; i < c.options().length; i++) {
			int n = i, k = c.options()[i].indexOf(": ");
			boolean on = i == c.sel();
			String name = (k < 0) ? c.options()[i] : c.options()[i].substring(0, k), sub = (k < 0) ? null : c.options()[i].substring(k + 2);
			View right = c.deeper() ? YoldaKit.chevron(ctx) : null;
			if (on && (c.arts() != null)) {
				right = roundIcon(ctx, R.drawable.yi_check, 0, 32);
				right.setLayoutParams(new LinearLayout.LayoutParams(dp(32), dp(32)));
			}
			LinearLayout r = YoldaKit.row(ctx, 0, 0, name, sub, right, v -> {
				YoldaStyle.haptic(v);
				c.pick().accept(n);
				if (!c.deeper() && isAdded() && PICK.equals(page)) back(); // seçim bir giriş sayfası açtıysa o kalır
			});
			if (c.arts() != null) {
				ImageView art = new ImageView(ctx);
				art.setImageResource(c.arts()[i]);
				LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(dp(44), dp(44));
				ap.rightMargin = dp(12);
				r.addView(art, 0, ap);
			} else if (!c.deeper()) lead(ctx, r, on ? R.drawable.yi_check : 0, 0);
			r.setContentDescription(name + ((sub != null) ? (", " + sub) : "") + (on ? ", seçili" : ""));
			rows.add(r);
		}
		group(ctx, c.title(), c.note(), rows);
	}

	private void write(Form f) {
		form = f;
		go(FORM);
	}

	/** Giriş sayfası: her alanın adı üstünde; telefonda kopyalanan metin tek dokunuşla yapışır. */
	private void fill(Context ctx, MainActivityDelegate a) {
		Form f = java.util.Objects.requireNonNull(form);
		YoldaStyle.Theme t = YoldaKit.theme(ctx);
		LinearLayout col = YoldaKit.page(root, ctx);
		col.addView(YoldaKit.header(ctx, f.title(), null));
		LinearLayout card = YoldaKit.card(ctx, 16, 20);
		TextView note = YoldaKit.text(ctx, f.note(), 14, false, t.muted);
		card.addView(note, new LinearLayout.LayoutParams(-1, -2));
		boolean phone = !a.isCarActivityNotMirror();
		Runnable save = () -> {
			if (!f.done().test(f.values())) return;
			if (isAdded() && (form == f)) back();
		};
		for (int i = 0; i < f.labels().length; i++) {
			int n = i;
			TextView lb = YoldaKit.text(ctx, f.labels()[i], 14, true, t.ink);
			LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
			lp.topMargin = dp(14);
			card.addView(lb, lp);
			android.widget.EditText in = a.createEditText(ctx);
			if (f.site() != null) me.aap.fermata.ui.view.YoldaSearchMic.skip(in); // anahtar sesle yazılmaz
			in.setTag("giris" + i);
			in.setSingleLine();
			in.setText(f.values()[i]);
			in.setHint(f.hints()[i]);
			in.setContentDescription(f.labels()[i]);
			in.setTextSize(16);
			in.setTextColor(t.ink);
			in.setHintTextColor(t.muted);
			in.setInputType(android.text.InputType.TYPE_CLASS_TEXT | (f.code() ? (android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
					| android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD) : android.text.InputType.TYPE_TEXT_FLAG_CAP_WORDS)); // anahtar ve şifre düzeltilmesin
			boolean lastOne = i == f.labels().length - 1;
			in.setImeOptions((lastOne ? android.view.inputmethod.EditorInfo.IME_ACTION_DONE : android.view.inputmethod.EditorInfo.IME_ACTION_NEXT)
					| android.view.inputmethod.EditorInfo.IME_FLAG_NO_EXTRACT_UI);
			in.setBackground(YoldaKit.fill(ctx, 0x1FFFFFFF, 16));
			in.setPadding(dp(16), 0, dp(12), 0);
			in.addTextChangedListener(new android.text.TextWatcher() {
				@Override
				public void beforeTextChanged(CharSequence c, int st, int b, int x) {
				}

				@Override
				public void onTextChanged(CharSequence c, int st, int b, int x) {
				}

				@Override
				public void afterTextChanged(android.text.Editable e) {
					f.values()[n] = e.toString();
				}
			});
			if (lastOne) in.setOnEditorActionListener((v, act, ev) -> {
				if ((ev != null) && (ev.getAction() != android.view.KeyEvent.ACTION_DOWN)) return true;
				save.run();
				return true;
			});
			LinearLayout line = YoldaKit.hbox(ctx);
			line.addView(in, new LinearLayout.LayoutParams(0, dp(52), 1f));
			if (phone && (f.site() != null)) {
				LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(-2, dp(52));
				pp.leftMargin = dp(8);
				line.addView(YoldaKit.pill(ctx, "Yapıştır", YoldaKit.Kind.GHOST, 0, v -> {
					android.content.ClipboardManager cm = (android.content.ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
					android.content.ClipData d = (cm == null) ? null : cm.getPrimaryClip();
					CharSequence c = ((d == null) || (d.getItemCount() == 0)) ? null : d.getItemAt(0).coerceToText(ctx);
					if ((c == null) || c.toString().trim().isEmpty()) YoldaStyle.toast(ctx, "Kopyalanmış bir metin yok");
					else in.setText(c.toString().trim());
				}), pp);
			}
			LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(-1, -2);
			ip.topMargin = dp(6);
			card.addView(line, ip);
		}
		List<View> b = new ArrayList<>();
		b.add(YoldaKit.pill(ctx, f.button(), YoldaKit.Kind.PRIMARY, 0, v -> save.run()));
		if (phone && (f.site() != null)) b.add(YoldaKit.pill(ctx, "Anahtar al", YoldaKit.Kind.GHOST, 0, v -> Utils.openUrl(ctx, f.site())));
		if (f.remove() != null) b.add(YoldaKit.pill(ctx, "Kaldır", YoldaKit.Kind.GHOST, 0, v -> {
			f.remove().run();
			if (isAdded() && (form == f)) back();
		}));
		LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1, -2);
		bp.topMargin = dp(16);
		card.addView(buttons(ctx, b), bp);
		YoldaKit.add(col, card, 14);
	}

	/** Yan yana eşit düğmeler; dar telefonda üçü de yazısı kesilmeden sığar. */
	private LinearLayout buttons(Context ctx, List<View> all) {
		LinearLayout bar = YoldaKit.hbox(ctx);
		for (View v : all) {
			v.setPadding(dp(6), 0, dp(6), 0);
			if (v instanceof TextView t) t.setTextSize(15);
			LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(52), 1f);
			if (bar.getChildCount() > 0) lp.leftMargin = dp(8);
			bar.addView(v, lp);
		}
		return bar;
	}

	private void hideKeyboard() {
		if (root == null) return;
		android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager)
				root.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
		me.aap.fermata.ui.view.YoldaCarKeyboard.hide();
		if (imm != null) imm.hideSoftInputFromWindow(root.getWindowToken(), 0);
		root.clearFocus();
	}

	/** Arkadan gelen sonuç yalnız kendi bölümü açıkken çizilir: başka sayfada yazılanı bozmasın. */
	private void refresh(String of) {
		if (isAdded() && !isHidden() && of.equals(page)) render();
	}

	/** Bölüm sayfası: genişse iki sütun, darsa alt alta. */
	private void group(Context ctx, String title, List<View> rows) {
		group(ctx, title, null, rows);
	}

	private void group(Context ctx, String title, @Nullable String note, List<View> rows) {
		LinearLayout col = YoldaKit.page(root, ctx);
		col.addView(YoldaKit.header(ctx, title, note));
		if ((ctx.getResources().getConfiguration().screenWidthDp < 780) || (rows.size() < 3)) YoldaKit.add(col, YoldaKit.list(ctx, rows), 14);
		else halves(ctx, col, rows);
	}

	private static void halves(Context ctx, LinearLayout col, List<View> rows) {
		int half = (rows.size() + 1) / 2;
		LinearLayout[] c = YoldaKit.columns(col, 1, 1, 480);
		c[0].addView(YoldaKit.list(ctx, rows.subList(0, half)));
		c[1].addView(YoldaKit.list(ctx, rows.subList(half, rows.size())));
	}

	private static SharedPreferences prefs(Context ctx) {
		return ctx.getApplicationContext().getSharedPreferences(YoldaStyle.PREFS, Context.MODE_PRIVATE);
	}

	// ---- Görünüm ----

	private static final String[] VIEWS = {"deck", "pano", YoldaOne.KEY, "grid", "dash"};

	private static String homeView(Context ctx) {
		SharedPreferences p = prefs(ctx);
		return p.getBoolean("dash_view", false) ? "dash" : p.getBoolean("grid_view", false) ? "grid" : YoldaOne.on(ctx, false) ? YoldaOne.KEY
				: p.getBoolean("pano_view", false) ? "pano" : "deck";
	}

	private List<View> look(Context ctx, MainActivityDelegate a) {
		List<View> l = new ArrayList<>();
		String theme = YoldaStyle.isAuto(ctx) ? ("Gündüz " + YoldaStyle.THEMES[YoldaStyle.dayTheme(ctx)].name + ", gece "
				+ YoldaStyle.THEMES[YoldaStyle.nightTheme(ctx)].name) : YoldaStyle.label(ctx);
		l.add(line(ctx, R.drawable.yi_palette, 0, "Tema", theme, null, v -> YoldaThemePicker.show(a)));
		if (!a.isCarActivity()) { // araçta ana ekrandaki görünüm düğmesiyle
			String cur = homeView(ctx);
			String[] names = new String[VIEWS.length];
			int sel = 0;
			for (int i = 0; i < VIEWS.length; i++) {
				names[i] = YoldaDeckFragment.homeViewName(VIEWS[i]);
				if (VIEWS[i].equals(cur)) sel = i;
			}
			int was = sel;
			l.add(choice(ctx, R.drawable.yi_grid, "Ana ekran", names, sel, w -> {
				if (w == was) return;
				String n = VIEWS[w];
				boolean one = YoldaOne.KEY.equals(n);
				prefs(ctx).edit().remove("phone_view").putBoolean(YoldaOne.PREF, one).putBoolean("pano_view", one || "pano".equals(n))
						.putBoolean("grid_view", "grid".equals(n)).putBoolean("dash_view", "dash".equals(n)).apply();
				a.showFragment(R.id.home_fragment); // seçilen görünüm hemen görünsün
			}));
		}
		if (!a.isCarActivity()) l.add(choice(ctx, R.drawable.yi_phone, "Telefondaki simge", me.aap.fermata.ui.view.YoldaIcon.options(),
				me.aap.fermata.ui.view.YoldaIcon.selected(ctx), me.aap.fermata.ui.view.YoldaIcon.arts(ctx), w -> {
					me.aap.fermata.ui.view.YoldaIcon.select(ctx, w);
					// elle seçim hemen uygulanır; araç bağlıyken Android Auto uygulamayı yeniden yüklemesin diye bekler
					YoldaStyle.toast(ctx, YoldaWake.inCar() ? "Simge, araç ayrılınca değişir" : me.aap.fermata.ui.view.YoldaIcon.apply(ctx)
							? "Ana ekrandaki simge değişti" : "Telefon simgeyi değiştirmeye izin vermedi");
				}));
		if (me.aap.fermata.ui.view.YoldaWorld.on(ctx))
			l.add(choice(ctx, R.drawable.yi_contrast, "Perde koyuluğu", me.aap.fermata.ui.view.YoldaWorld.veilNames(), me.aap.fermata.ui.view.YoldaWorld.veil(ctx), w -> {
				me.aap.fermata.ui.view.YoldaWorld.setVeil(ctx, w);
				YoldaStyle.invalidateBackdrop();
			}));
		boolean my = YoldaCarArt.isOn(ctx);
		l.add(line(ctx, R.drawable.yi_car, 0, "Arabam", my ? YoldaOwnCar.active(ctx) ? ("Açık · " + YoldaOwnCar.name(ctx)) : ("Açık · " + YoldaCarArt.COLORS[YoldaCarArt.color(ctx)].toLowerCase(new Locale("tr")) + " · " + YoldaCarArt.plate(ctx))
				: "Kapalı · araban ekranlarda görünsün", null, v -> go(MYCAR)));
		int idle = YoldaIdleClock.minutes(ctx);
		l.add(line(ctx, R.drawable.yi_clock, 0, "Bekleme saati", (idle == 0) ? "Kapalı" : (idle + " dakika dokunulmazsa · "
				+ (YoldaIdleClock.simpleFace(ctx) ? "sade" : "klasik")), null, v -> showClockDialog(ctx)));
		boolean calm = YoldaMotion.reduced();
		l.add(flip(ctx, R.drawable.yi_spark, "Animasyonları azalt", "Kapaklar ve ışık kalır, süs hareketleri durur", calm,
				() -> YoldaMotion.setReduced(ctx, !calm)));
		return l;
	}

	// ---- Arabam ----

	/** Hangi araba görünsün: hazır gelen Corolla ya da kullanıcının kendi modeli. Dokunulan seçilir. */
	private void myCar(Context ctx, MainActivityDelegate a) {
		boolean my = YoldaCarArt.isOn(ctx), has = YoldaOwnCar.has(ctx), own = YoldaOwnCar.active(ctx);
		FrameLayout sw = new FrameLayout(ctx); // anahtarın dokunma alanı 48 dp
		sw.addView(YoldaStyle.toggleSwitch(ctx, my, YoldaKit.accent(ctx)), new FrameLayout.LayoutParams(dp(52), dp(30), Gravity.CENTER));
		sw.setLayoutParams(new LinearLayout.LayoutParams(dp(64), dp(48)));
		sw.setFocusable(true);
		sw.setContentDescription("Arabam, " + (my ? "açık" : "kapalı"));
		sw.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			YoldaCarArt.set(ctx, !my);
			render();
			if (!my) a.playCarHello(); // açılınca karşılama hemen görülsün
		});
		LinearLayout col = YoldaKit.page(root, ctx);
		col.addView(YoldaKit.header(ctx, "Arabam", my ? "Hangi araba görünsün" : "Kapalı", sw));
		if (!my) YoldaKit.add(col, YoldaKit.text(ctx, "Açınca araban açılışta seni karşılar, ana ekranda sahnesinde durur, haritada ok yerine gider.", 15, false, YoldaKit.theme(ctx).muted), 6);
		LinearLayout two = YoldaKit.hbox(ctx);
		two.addView(carTile(ctx, "Toyota Corolla", "Hazır gelen", YoldaCarArt.thumb(ctx, false), !own, v -> choose(ctx, a, false)), new LinearLayout.LayoutParams(0, -1, 1f));
		LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(0, -1, 1f);
		rp.leftMargin = dp(12);
		two.addView(has ? carTile(ctx, YoldaOwnCar.name(ctx), "Kendi araban", YoldaCarArt.thumb(ctx, true), own, v -> choose(ctx, a, true)) : addTile(ctx, a), rp);
		YoldaKit.add(col, two, 10);
		if (carBad != null) YoldaKit.add(col, YoldaKit.text(ctx, carBad, 14, false, WARN), 10);
		LinearLayout go = YoldaKit.hbox(ctx);
		go.addView(wide(ctx, own ? "Renk ve model" : "Renk ve plaka", v -> go(CARLOOK)), new LinearLayout.LayoutParams(0, dp(52), 1f));
		LinearLayout.LayoutParams gp = new LinearLayout.LayoutParams(0, dp(52), 1f);
		gp.leftMargin = dp(12);
		go.addView(wide(ctx, "Nerede görünsün", v -> go(CARPLACES)), gp);
		YoldaKit.add(col, go, 14);
	}

	private TextView wide(Context ctx, String name, View.OnClickListener click) {
		TextView b = YoldaKit.pill(ctx, name, YoldaKit.Kind.GHOST, 0, click);
		b.setPadding(dp(8), 0, dp(8), 0);
		return b;
	}

	private void choose(Context ctx, MainActivityDelegate a, boolean own) {
		boolean was = YoldaCarArt.isOn(ctx);
		YoldaOwnCar.use(ctx, own);
		if (!was) YoldaCarArt.set(ctx, true);
		render();
		if (!was) a.playCarHello();
	}

	private int tileHeight(Context ctx) {
		android.content.res.Configuration g = ctx.getResources().getConfiguration();
		return dp((g.screenWidthDp < 600) ? 190 : Math.max(140, Math.min(300, g.screenHeightDp - (YoldaCarArt.isOn(ctx) ? 212 : 242)))); // alttaki iki düğme de görünsün
	}

	private LinearLayout tile(Context ctx, String name, String say, boolean on, View.OnClickListener click) {
		LinearLayout b = YoldaKit.vbox(ctx);
		b.setPadding(dp(14), dp(10), dp(14), dp(12));
		b.setMinimumHeight(tileHeight(ctx));
		android.graphics.drawable.GradientDrawable g = (android.graphics.drawable.GradientDrawable) YoldaKit.fill(ctx, on ? ((YoldaKit.accent(ctx) & 0xFFFFFF) | 0x2E000000) : 0x12FFFFFF, 22);
		if (on) g.setStroke(dp(2), YoldaKit.accent(ctx));
		else g.setStroke(dp(1), 0x33FFFFFF);
		b.setBackground(g);
		b.setClickable(true);
		b.setFocusable(true);
		b.setContentDescription(name + ", " + say + (on ? ", seçili" : ""));
		b.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			click.onClick(v);
		});
		return b;
	}

	private View carTile(Context ctx, String name, String say, @Nullable android.graphics.Bitmap art, boolean on, View.OnClickListener click) {
		LinearLayout b = tile(ctx, name, say, on, click);
		ImageView iv = new ImageView(ctx);
		iv.setImageBitmap(art);
		iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
		iv.setAlpha(on ? 1f : .72f);
		b.addView(iv, new LinearLayout.LayoutParams(-1, tileHeight(ctx) - dp(72))); // ağırlık verilince kutu dikey ekranda sayfa boyu uzuyordu
		TextView n = YoldaKit.text(ctx, name, 16, true, YoldaKit.theme(ctx).ink), s = YoldaKit.text(ctx, say, 13, false, YoldaKit.theme(ctx).muted);
		n.setMaxLines(2);
		b.addView(n, top(6));
		b.addView(s);
		return b;
	}

	/** Kesik çizgili boş yer: dokununca telefonun dosya seçicisi açılır. */
	private View addTile(Context ctx, MainActivityDelegate a) {
		LinearLayout b = tile(ctx, "Kendi arabanı ekle", "3B dosya seç", false, v -> pickCar(a));
		android.graphics.drawable.GradientDrawable g = (android.graphics.drawable.GradientDrawable) YoldaKit.fill(ctx, 0x0CFFFFFF, 22);
		g.setStroke(Math.max(2, dp(3) / 2), 0x73FFFFFF, dp(6), dp(5));
		b.setBackground(g);
		b.setGravity(Gravity.CENTER);
		b.addView(roundIcon(ctx, R.drawable.yi_add, 0, 52), new LinearLayout.LayoutParams(dp(52), dp(52)));
		TextView n = YoldaKit.text(ctx, "Kendi arabanı ekle", 16, true, YoldaKit.theme(ctx).ink), s = YoldaKit.text(ctx, picking ? "Model okunuyor…" : "3B dosya (GLB) seç, 40 MB'a kadar", 13, false, YoldaKit.theme(ctx).muted);
		n.setGravity(Gravity.CENTER);
		s.setGravity(Gravity.CENTER);
		b.addView(n, top(10));
		b.addView(s, top(2));
		return b;
	}

	private static boolean picking;
	/** Son seçilen dosya neden olmadı; sayfada yazar, yeni seçimde kalkar. */
	@Nullable
	private static String carBad;

	/** Telefonun dosya seçicisi; seçilen dosya arka planda kopyalanıp denetlenir, uygunsa hazırlama sayfası açılır. */
	private void pickCar(MainActivityDelegate a) {
		Context ctx = a.getContext();
		if (a.isCarActivity()) {
			YoldaStyle.toast(ctx, "Arabanı telefonda ekle: Ayarlar, Görünüm, Arabam");
			return;
		}
		if (picking) return;
		a.startActivityForResult(() -> new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*")).onCompletion((d, err) -> {
			android.net.Uri u = (d == null) ? null : d.getData();
			if (err != null) YoldaStyle.toast(ctx, "Dosya seçici açılmadı");
			if (u == null) return;
			picking = true;
			carBad = null;
			if (isAdded()) render();
			new Thread(() -> {
				String bad = YoldaOwnCar.pick(ctx.getApplicationContext(), u);
				a.getHandler().post(() -> {
					picking = false;
					if (bad != null) {
						YoldaLog.add("Kendi araban: dosya olmadı: " + bad);
						carBad = bad;
						if (isAdded() && (MYCAR.equals(page) || CARLOOK.equals(page))) {
							if (CARLOOK.equals(page)) back();
							else render();
						} else YoldaStyle.toast(ctx, bad);
					} else openWorkshop(a, false);
				});
			}, "yolda-araba-ekle").start();
		});
	}

	private static boolean carEdit;

	/** Hazırlama sayfası; {@code edit}: eklenmiş arabanın yönü ve ışıkları yeniden düzeltilir. */
	static void openWorkshop(MainActivityDelegate a, boolean edit) {
		carEdit = edit;
		YoldaCarWorkshop.forget();
		if ((a.getActiveFragment() instanceof YoldaMenuFragment f) && (f.root != null) && f.isAdded()) {
			if (OWNCAR.equals(f.page)) f.render();
			else f.go(OWNCAR);
		} else open(a, OWNCAR);
	}

	private void workshop(Context ctx) {
		YoldaStyle.applyScreenBackground(root, YoldaKit.theme(ctx));
		root.addView(new YoldaCarWorkshop(ctx, carEdit, () -> {
			if (!isAdded() || !OWNCAR.equals(page)) return;
			page = MYCAR;
			trail.clear();
			trail.push(HOME);
			trail.push(LOOK);
			turn(MYCAR);
		}), new FrameLayout.LayoutParams(-1, -1));
	}

	/** Solda önizleme ve boyalar; sağda Corolla'nın plakası ya da kendi modelinin işleri. */
	private void carLook(Context ctx, MainActivityDelegate a) {
		boolean own = YoldaOwnCar.active(ctx), paint = !own || YoldaOwnCar.paintable(ctx);
		LinearLayout[] p = YoldaKit.split(root, ctx, YoldaKit.header(ctx, own ? "Renk ve model" : "Renk ve plaka", own ? YoldaOwnCar.name(ctx) : "Toyota Corolla sedan"), .5f, .5f);
		LinearLayout l = p[0], r = p[1];
		int sh = ctx.getResources().getConfiguration().screenHeightDp;
		boolean side = YoldaPane.wanted(ctx) && (ctx.getResources().getConfiguration().screenWidthDp >= 720);
		l.addView(new me.aap.fermata.ui.view.YoldaCarPodium(ctx, true), new LinearLayout.LayoutParams(-1, dp(side ? Math.max(120, Math.min(300, sh - (paint ? 178 : 110))) : 190)));
		if (paint) {
			LinearLayout cs = YoldaKit.hbox(ctx);
			for (int i = own ? -1 : 0; i < YoldaCarArt.COLORS.length; i++) cs.addView(swatch(ctx, i, own), new LinearLayout.LayoutParams(0, -2, 1f));
			l.addView(cs, top(4));
		}
		if (!own) {
			YoldaKit.add(r, plateRow(ctx), 0);
			YoldaKit.add(r, YoldaKit.text(ctx, "Plaka oyundaki arabada da görünür. Yalnız bu telefonda durur.", 13, false, YoldaKit.theme(ctx).muted), 8);
			return;
		}
		List<View> rows = new ArrayList<>();
		rows.add(line(ctx, R.drawable.yi_edit, 0, "Adı", YoldaOwnCar.name(ctx), null, v -> write(new Form("Arabanın adı", "Ayarlarda ve oyunun garajında görünür.", null, false, new String[]{"Adı"},
				new String[]{"Örnek: Doblo"}, new String[]{YoldaOwnCar.name(ctx)}, "Kaydet", x -> {
			YoldaOwnCar.setName(ctx, x[0]);
			return !x[0].trim().isEmpty();
		}, null))));
		if (!a.isCarActivity()) {
			rows.add(line(ctx, R.drawable.yi_spark, 0, "Yönünü ve ışıklarını düzelt", "Önü, boyu, farları, stopları", null, v -> openWorkshop(a, true)));
			rows.add(line(ctx, R.drawable.yi_refresh, 0, "Başka model seç", "Yerine yenisi gelir", null, v -> pickCar(a)));
		}
		rows.add(line(ctx, R.drawable.yi_close, 0, "Modeli sil", "Corolla'ya dönülür", null, v -> a.createDialogBuilder(ctx).setTitle("Kendi araban silinsin mi?")
				.setMessage("Model ve resimleri bu telefondan silinir.").setPositiveButton("Sil", (d, w) -> {
					YoldaOwnCar.remove(ctx);
					if (isAdded() && CARLOOK.equals(page)) back();
				}).setNegativeButton("Vazgeç", null).show()));
		YoldaKit.add(r, YoldaKit.list(ctx, rows), 0);
		if (!paint) YoldaKit.add(r, YoldaKit.text(ctx, "Bu modelde boya ayrı durmuyor, kendi rengiyle görünür.", 13, false, YoldaKit.theme(ctx).muted), 8);
	}

	/** Arabanın görüneceği yerler ve karşılamanın örneği. */
	private void carPlaces(Context ctx, MainActivityDelegate a) {
		String[][] at = {{"Açılışta", "Kısa film, sonra ana ekran"}, {"Ana ekranda", "Tek Cam'da, bir şey çalmıyorken"}, {"Haritada", "Ok yerine araban gider"},
				{"Kartlarda", "Sürüş, Bakım, Yakıt, Park"}, {"Bekleme saatinde", "Gece yalnız farları seçilir"}};
		int[] ic = {R.drawable.yi_spark, R.drawable.yi_home_fill, R.drawable.yi_nav, R.drawable.yi_grid, R.drawable.yi_clock};
		LinearLayout col = YoldaKit.page(root, ctx);
		boolean slim = ctx.getResources().getConfiguration().screenWidthDp < 600; // dar ekranda başlık kesilmesin
		TextView film = YoldaKit.pill(ctx, slim ? "İzle" : "Karşılamayı izle", YoldaKit.Kind.GHOST, R.drawable.yi_play, v -> a.watchCarHello());
		film.setContentDescription("Karşılamayı izle");
		col.addView(YoldaKit.header(ctx, "Nerede görünsün", YoldaCarArt.isOn(ctx) ? null : "Arabam kapalı: açınca seçtiklerin görünür", film));
		List<View> rows = new ArrayList<>();
		for (int i = 0; i < at.length; i++) {
			int w = i;
			boolean v = YoldaCarArt.chosen(ctx, w);
			rows.add(flip(ctx, ic[i], at[i][0], at[i][1], v, () -> YoldaCarArt.set(ctx, w, !v)));
		}
		YoldaKit.add(col, YoldaKit.list(ctx, rows), 10);
	}

	/** Boya düğmesi: parlak yuvarlak ve adı; seçili olanın çevresinde halka. */
	private View swatch(Context ctx, int i, boolean own) {
		boolean on = i == (own ? YoldaOwnCar.color(ctx) : YoldaCarArt.color(ctx));
		String name = (i < 0) ? "Kendi" : YoldaCarArt.COLORS[i];
		LinearLayout b = YoldaKit.vbox(ctx);
		b.setGravity(Gravity.CENTER_HORIZONTAL);
		b.setPadding(0, dp(4), 0, dp(4));
		b.setMinimumHeight(dp(60));
		int ring = YoldaKit.accent(ctx), c = (i < 0) ? 0xFF9AA3AD : YoldaCarArt.SWATCH[i], light = YoldaKokpitPalette.blend(c, 0xFFFFFFFF, .55f), dark = YoldaKokpitPalette.blend(c, 0xFF000000, .35f);
		View dot = new View(ctx) {
			private final android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);

			@Override
			protected void onDraw(@NonNull android.graphics.Canvas cv) {
				float r = getWidth() / 2f, d = dp(1);
				p.setStyle(android.graphics.Paint.Style.FILL);
				if (i < 0) p.setShader(new android.graphics.SweepGradient(r, r, new int[]{0xFFE4E7E9, 0xFF1F4F86, 0xFF8F1420, 0xFF8B9298, 0xFFE4E7E9}, null)); // modelin kendi rengi
				else p.setShader(new android.graphics.RadialGradient(r * .72f, r * .62f, r * 1.2f, new int[]{light, c, dark}, new float[]{0, .45f, 1}, android.graphics.Shader.TileMode.CLAMP));
				cv.drawCircle(r, r, r - 5 * d, p);
				p.setShader(null);
				p.setStyle(android.graphics.Paint.Style.STROKE);
				p.setStrokeWidth(on ? (2 * d) : d);
				p.setColor(on ? ring : 0x40FFFFFF);
				cv.drawCircle(r, r, on ? (r - 1.5f * d) : (r - 5 * d), p);
			}
		};
		b.addView(dot, new LinearLayout.LayoutParams(dp(36), dp(36)));
		TextView n = YoldaKit.text(ctx, name, 12.5f, on, on ? YoldaKit.theme(ctx).ink : YoldaKit.theme(ctx).muted);
		LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(-2, -2);
		np.topMargin = dp(3);
		b.addView(n, np);
		b.setFocusable(true);
		b.setContentDescription(((i < 0) ? "Modelin kendi rengi" : name) + (on ? ", seçili" : ""));
		b.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			if (own) YoldaOwnCar.setColor(ctx, i);
			else YoldaCarArt.setColor(ctx, i);
			render();
		});
		return b;
	}

	/** Gerçek plaka görünümünde; dokununca yazılır. Oyunun garajıyla ortak. */
	private View plateRow(Context ctx) {
		String saved = YoldaCarArt.savedPlate(ctx), p = YoldaCarArt.plate(ctx);
		LinearLayout row = YoldaKit.hbox(ctx), pl = YoldaKit.hbox(ctx);
		row.setGravity(Gravity.CENTER_VERTICAL);
		row.setMinimumHeight(dp(52));
		android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable();
		g.setColor(0xFFF4F5F6);
		g.setCornerRadius(dp(6));
		g.setStroke(dp(2), 0xFF101418);
		pl.setBackground(g);
		pl.setClipToOutline(true);
		TextView tr = YoldaKit.one(ctx, "TR", 10, true, 0xFFFFFFFF), no = YoldaKit.one(ctx, p, 22, true, 0xFF101418);
		tr.setBackgroundColor(0xFF1B46A8);
		tr.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.BOTTOM);
		tr.setPadding(dp(4), 0, dp(3), dp(4));
		no.setPadding(dp(10), 0, dp(10), 0);
		no.setGravity(Gravity.CENTER);
		pl.addView(tr, new LinearLayout.LayoutParams(-2, -1));
		pl.addView(no, new LinearLayout.LayoutParams(-2, -1));
		row.addView(pl, new LinearLayout.LayoutParams(-2, dp(42)));
		int wd = ctx.getResources().getConfiguration().screenWidthDp;
		if (YoldaPane.wanted(ctx) && (wd >= 720) && (wd < 790)) { // yarım sütunda yanına sığmaz ("Plak-a" diye bölünüyordu): altına
			LinearLayout under = YoldaKit.hbox(ctx);
			under.setGravity(Gravity.CENTER_VERTICAL);
			under.addView(YoldaKit.one(ctx, "Plaka", 15, true, YoldaKit.theme(ctx).ink));
			LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(0, -2, 1f);
			cp.leftMargin = dp(8);
			under.addView(YoldaKit.one(ctx, "Değiştir", 13, false, YoldaKit.theme(ctx).muted), cp);
			under.addView(YoldaKit.chevron(ctx));
			row.setOrientation(LinearLayout.VERTICAL);
			row.setGravity(Gravity.START);
			row.addView(under, top(8));
		} else {
			LinearLayout tl = YoldaKit.vbox(ctx);
			tl.addView(YoldaKit.text(ctx, "Plaka", 15, true, YoldaKit.theme(ctx).ink));
			tl.addView(YoldaKit.text(ctx, "Değiştir", 13, false, YoldaKit.theme(ctx).muted));
			LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, -2, 1f);
			tp.leftMargin = dp(12);
			row.addView(tl, tp);
			row.addView(YoldaKit.chevron(ctx));
		}
		row.setFocusable(true);
		row.setContentDescription("Plaka, " + p);
		row.setOnClickListener(x -> write(new Form("Plaka", "Arabam'ın ve oyundaki arabanın plakası. Yalnız bu telefonda durur.", null, true, new String[]{"Plakan"},
				new String[]{"34 YLD 210"}, new String[]{saved}, "Kaydet", v -> {
			String s = me.aap.fermata.ui.view.YoldaPlate.clean(v[0]);
			if (s.isEmpty()) {
				YoldaStyle.toast(ctx, "Plakayı yaz, örnek 34 YLD 210");
				return false;
			}
			YoldaCarArt.setPlate(ctx, s);
			return true;
		}, null)));
		return row;
	}

	// ---- Ses ve asistan ----

	private List<View> voice(Context ctx, MainActivityDelegate a) {
		List<View> l = new ArrayList<>();
		boolean wake = YoldaWake.isEnabled(ctx);
		l.add(flip(ctx, R.drawable.yi_mic, "Merhaba Yolda", "Adını söyleyince dinler", wake, () -> YoldaWake.setEnabled(a, !wake)));
		if (wake) l.add(choice(ctx, R.drawable.yi_locate, "Duyarlılık", new String[]{"Sıkı: yanlışlıkla uyanmaz", "Normal: daha kolay duyar"},
				YoldaWake.isStrict(ctx) ? 0 : 1, w -> YoldaWake.setStrict(ctx, w == 0)));
		boolean speak = YoldaSpeak.isEnabled(ctx);
		l.add(flip(ctx, R.drawable.yi_volume, "Sesli yanıt", "Yanıtları konuşarak söyler", speak, () -> {
			YoldaSpeak.setEnabled(ctx, !speak);
			if (!speak) YoldaSpeak.say(ctx, "Sesli yanıt açık");
		}));
		if (speak) l.add(choice(ctx, R.drawable.yi_history, "Konuşma hızı", YoldaSpeak.PACE_NAMES, YoldaSpeak.pace(ctx), w -> {
			YoldaSpeak.setPace(ctx, w);
			YoldaSpeak.say(ctx, "Yolun açık olsun, bundan sonra bu hızda konuşacağım.");
		}));
		if (YoldaGemini.isEnabled(ctx)) {
			boolean gv = YoldaGeminiVoice.setting(ctx);
			l.add(flip(ctx, R.drawable.yi_spark, "Doğal ses", "Yanıtlar Gemini'nin sesiyle", gv, () -> {
				YoldaGeminiVoice.set(ctx, !gv);
				if (!gv) YoldaSpeak.say(ctx, "Merhaba, artık böyle konuşacağım.");
			}));
		}
		boolean mr = YoldaMessages.isEnabled(ctx);
		l.add(flip(ctx, R.drawable.yi_bell, "Mesajları sesli oku", mr ? "Gelen mesajlar araçta okunur" : "“Mesajı oku” deyince son mesaj okunur", mr,
				() -> YoldaMessages.setEnabled(ctx, !mr)));
		return l;
	}

	// ---- Oynatma ----

	private static int sleepLeft() {
		if (YoldaVoice.sleepAt == 0) return 0;
		return (int) ((Math.max(0, YoldaVoice.sleepAt - android.os.SystemClock.elapsedRealtime()) + 59_999) / 60_000);
	}

	private List<View> play(Context ctx, MainActivityDelegate a) {
		List<View> l = new ArrayList<>();
		String[] q = YoldaStyle.VIDEO_QUALITIES, qn = new String[q.length];
		String cur = YoldaStyle.videoQuality(ctx);
		int qs = 0;
		for (int i = 0; i < q.length; i++) {
			qn[i] = YoldaStyle.videoQualityLabel(q[i]);
			if (q[i].equals(cur)) qs = i;
		}
		l.add(choice(ctx, R.drawable.yi_tv, "Video kalitesi", qn, qs, w -> YoldaStyle.setVideoQuality(ctx, q[w])));
		int left = sleepLeft();
		int[] opts = {0, 15, 30, 45, 60, 90};
		String[] names = new String[opts.length];
		int sel = 0;
		for (int i = 0; i < opts.length; i++) {
			names[i] = (opts[i] == 0) ? "Kapalı" : (opts[i] + " dakika");
			if ((left > 0) && (opts[i] >= left) && (sel == 0)) sel = i;
		}
		int on = sel;
		l.add(line(ctx, R.drawable.yi_clock, 0, "Uyku zamanlayıcısı", (left > 0) ? (left + " dakika sonra durur") : "Kapalı", null,
				v -> ask(() -> new Choice("Uyku zamanlayıcısı", "Süre dolunca çalan durur", names, on, null, false, w -> {
					if (opts[w] == 0) YoldaVoice.cancelSleep();
					else YoldaVoice.sleep(a, opts[w]);
				}))));
		boolean ads = prefs(ctx).getBoolean("adblock", true);
		l.add(flip(ctx, R.drawable.yi_shield, "Reklam engelleyici", "Açık sayfalar yenilenince etkili olur", ads,
				() -> prefs(ctx).edit().putBoolean("adblock", !ads).apply()));
		return l;
	}

	// ---- Araç ----

	private List<View> car(Context ctx, MainActivityDelegate a) {
		List<View> l = new ArrayList<>();
		if (BuildConfig.AUTO) {
			boolean on = YoldaCarOpen.isEnabled(ctx) && YoldaCarOpen.hasPermission(ctx);
			l.add(flip(ctx, R.drawable.yi_play, "Araçta kendisi açılsın", (YoldaCarOpen.isEnabled(ctx) && !on) ? "Yakındaki cihazlar izni gerekli"
					: "Arabaya bağlanınca ekrana gelir", on, () -> YoldaCarOpen.toggle(a, () -> {
						if (isAdded()) render();
					})));
		}
		boolean co = YoldaCarOff.isOn(ctx);
		l.add(flip(ctx, R.drawable.yi_car, "Araçtan inince durdur", "Bağlantı kesilince telefondan çalmaz", co, () -> YoldaCarOff.set(ctx, !co)));
		boolean safe = me.aap.fermata.ui.view.YoldaSafe.isOn(ctx);
		l.add(flip(ctx, R.drawable.yi_shield, "Sürüş güvenliği", (safe && !YoldaRadar.hasPermission(ctx)) ? "Konum izni gerekli"
				: "Sürerken görüntü kapanır, ses sürer", safe, () -> me.aap.fermata.ui.view.YoldaSafe.set(ctx, !safe)));
		boolean paid = !YoldaRoute.avoid(ctx).toll();
		l.add(flip(ctx, R.drawable.yi_currency, "Ücretli yollar", paid ? "Yol tarifi kullanabilir" : "Yol tarifi ücretsiz yolu seçer", paid,
				() -> YoldaRoute.setAvoid(ctx, YoldaRoute.NO_TOLL, paid)));
		l.add(line(ctx, R.drawable.yi_grid, 0, "Direksiyon tuşları", "Önceki, sonraki ve oynat ne yapsın", null, v -> showKeys(ctx)));
		boolean wOn = YoldaWelcome.isOn(ctx);
		String wn = YoldaWelcome.name(ctx);
		l.add(line(ctx, R.drawable.yi_person, 0, "Sesli karşılama", wOn ? ((YoldaWelcome.once(ctx) ? "Günde bir kez" : "Her bağlanışta")
				+ (wn.isEmpty() ? "" : (" · " + wn))) : "Kapalı", null, v -> {
			ask(() -> {
				boolean named = !YoldaWelcome.name(ctx).isEmpty();
				String[] names = {"Kapalı", "Günde bir kez", "Her bağlanışta", (named ? "İsmi değiştir: " : "İsim ekle: ") + (named ? YoldaWelcome.name(ctx) : "Karşılarken adını söyler")};
				return new Choice("Sesli karşılama", "Arabaya bağlanınca selam verir", names, !YoldaWelcome.isOn(ctx) ? 0 : YoldaWelcome.once(ctx) ? 1 : 2, null, false, w -> {
					if (w < 3) YoldaWelcome.set(ctx, w != 0, null, w != 2);
					if ((w == 3) || ((w != 0) && !named)) askWelcomeName(ctx);
				});
			});
		}));
		int so = YoldaStyle.shellOffset(ctx), at = 0;
		for (int i = 0; i < YoldaStyle.SHELL_OFFSETS.length; i++) if (YoldaStyle.SHELL_OFFSETS[i] == so) at = i;
		l.add(choice(ctx, R.drawable.yi_left, "Sol düğmelerin yeri", new String[]{"Kenarda", "İçeride", "Daha içeride"}, at, w -> {
			prefs(ctx).edit().putInt(YoldaStyle.PREF_SHELL_OFFSET, YoldaStyle.SHELL_OFFSETS[w]).apply();
			a.updateYoldaShell();
		}));
		return l;
	}

	// ---- Hesaplar ----

	private List<View> accounts(Context ctx, MainActivityDelegate a) {
		List<View> l = new ArrayList<>();
		boolean gem = YoldaGemini.isEnabled(ctx);
		l.add(key(ctx, R.drawable.yi_spark, "Gemini", gem ? "Bağlı: sohbet ve bilgi soruları" : "Bağlı değil, anahtar gir", gem, false,
				"https://aistudio.google.com/apikey", "Sohbet ve bilgi soruları için. Google AI Studio'da ücretsiz anahtar oluştur, kopyala, buraya yapıştır.", k -> {
					YoldaGemini.setKey(ctx, k);
					if (k == null) return;
					YoldaStyle.toast(ctx, "Gemini deneniyor…");
					YoldaGemini.ask(ctx, "Tek kısa cümleyle merhaba de.", ans -> {
						YoldaStyle.toast(ctx, "Gemini bağlandı: " + ans);
						refresh(ACCOUNTS);
					}, err -> {
						YoldaStyle.toast(ctx, err);
						refresh(ACCOUNTS);
					});
				}));
		boolean tt = YoldaTomTom.isEnabled(ctx);
		// eskiden kalan "geçersiz" kaydı sayfa açılınca kendiliğinden yenilensin
		YoldaTomTom.check(ctx, false, () -> refresh(ACCOUNTS));
		l.add(key(ctx, R.drawable.yi_nav, "TomTom", tt ? YoldaTomTom.summary() : "Bağlı değil, anahtar gir", tt, tt && YoldaTomTom.trouble(),
				"https://developer.tomtom.com/user/me/apps", (tt && !YoldaTomTom.help().isEmpty()) ? YoldaTomTom.help().trim() // sorun varsa yalnız çözümü yazsın
						: "Canlı trafik ve hız sınırı için. developer.tomtom.com'da ücretsiz anahtar oluştur, tamamını kopyala, buraya yapıştır.", k -> {
					YoldaTomTom.setKey(ctx, k);
					if (k == null) return;
					YoldaStyle.toast(ctx, "TomTom deneniyor…");
					YoldaTomTom.check(ctx, true, () -> {
						YoldaStyle.toast(ctx, "TomTom · " + YoldaTomTom.summary());
						refresh(ACCOUNTS);
					});
				}));
		if (tt) { // anahtar geçerli mi, hangi hizmeti çalışıyor: tahmin ettirmeden yazar
			int[] ic = {R.drawable.yi_gauge, R.drawable.yi_routes, R.drawable.yi_traffic};
			for (int i = 0; i < ic.length; i++) {
				LinearLayout r = line(ctx, ic[i], YoldaTomTom.bad(i) ? WARN : 0, YoldaTomTom.title(i), YoldaTomTom.status(i), null, null);
				full(r);
				l.add(r);
			}
			LinearLayout r = line(ctx, R.drawable.yi_refresh, 0, "Anahtarı şimdi dene", YoldaTomTom.facts(ctx), null, v -> {
				YoldaStyle.toast(ctx, "TomTom deneniyor…");
				YoldaTomTom.check(ctx, true, () -> {
					YoldaStyle.toast(ctx, "TomTom · " + YoldaTomTom.summary());
					refresh(ACCOUNTS);
				});
			});
			full(r);
			l.add(r);
		}
		if (AddonManager.get().hasAddon(R.id.tv_fragment)) {
			l.add(line(ctx, R.drawable.yi_list, 0, "Kanal listesi", "M3U adresi ya da dosyası ekle", null, v -> {
				ChannelsFragment.bypassOnce();
				a.showFragment(R.id.tv_fragment);
			}));
			l.add(line(ctx, R.drawable.yi_tv, 0, "Xtream Codes", "Sunucu, kullanıcı adı ve şifreyle IPTV", null, v -> xtream(ctx, a)));
		}
		return l;
	}

	private void xtream(Context ctx, MainActivityDelegate a) {
		write(new Form("Xtream Codes", "IPTV sağlayıcının verdiği üç bilgi. Kanallar TV'ye eklenir.", null, true, new String[]{"Sunucu", "Kullanıcı adı", "Şifre"},
				new String[]{"iptv.ornek.com:8080", "", ""}, new String[]{"", "", ""}, "Ekle", v -> {
			for (int i = 0; i < 3; i++) {
				if (!v[i].trim().isEmpty()) continue;
				YoldaStyle.toast(ctx, new String[]{"Sunucu", "Kullanıcı adı", "Şifre"}[i] + " boş");
				return false;
			}
			return YoldaXtream.add(a, v[0], v[1], v[2]);
		}, null));
	}

	/** Anahtar satırı: giriş sayfasını açar; kayıtlı anahtar orada değiştirilir ya da kaldırılır. {@code set}: null gelirse silinir. */
	private View key(Context ctx, @DrawableRes int icon, String name, String state, boolean has, boolean bad, String site, String note,
									 java.util.function.Consumer<String> set) {
		return line(ctx, icon, bad ? WARN : 0, name, state, null, x -> write(new Form(name, note, site, true, new String[]{has ? "Yeni anahtar" : "Anahtar"},
				new String[]{"Yapıştır ya da yaz"}, new String[]{""}, "Kaydet", v -> {
			String k = v[0].trim();
			if (k.isEmpty()) {
				YoldaStyle.toast(ctx, "Önce anahtarı yapıştır");
				return false;
			}
			set.accept(k);
			return true;
		}, !has ? null : () -> {
			set.accept(null);
			YoldaStyle.toast(ctx, name + " bağlantısı kaldırıldı");
		})));
	}

	// ---- Kurulum ve onarım ----

	/** "Sırayla onar" sürerken bu turda denenen işler; sürmüyorsa null. */
	@Nullable
	private Set<String> queue;
	/** Sıradaki iş başka bir ekranda: dönünce sürer. */
	private boolean queueScreen;
	private static final String NOT_IN_CAR = "Arabadayken düzeltilemiyor: telefonda Ayarlar → Onarım";

	private void repairNext() {
		if ((queue == null) || !isAdded() || isHidden() || !REPAIR.equals(page)) return;
		List<YoldaChecks.Check> all = YoldaChecks.all(requireContext());
		YoldaChecks.Check c = YoldaChecks.next(all, queue);
		if (c == null) {
			queue = null;
			render();
			YoldaStyle.toast(requireContext(), (YoldaChecks.problems(all) == 0) ? "Her şey yolunda"
					: "Kalan konular listede; istediğin zaman onarabilirsin");
			return;
		}
		Set<String> q = queue;
		q.add(c.id());
		queueScreen = c.screen();
		YoldaChecks.repair(getActivityDelegate(), c, () -> root.postDelayed(() -> {
			if (!isAdded() || (queue != q)) return;
			render();
			repairNext();
		}, 300));
	}

	private void repair(Context ctx, MainActivityDelegate a) {
		List<YoldaChecks.Check> all = YoldaChecks.sorted(YoldaChecks.all(ctx));
		int bad = YoldaChecks.problems(all), ok = 0;
		for (YoldaChecks.Check c : all) if (c.level() == YoldaChecks.OK) ok++;
		LinearLayout[] p = YoldaKit.split(root, ctx, YoldaKit.header(ctx, "Kurulum ve onarım", null), .36f, .64f);
		LinearLayout l = p[0];
		l.setGravity(Gravity.CENTER_HORIZONTAL);
		LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(dp(96), dp(96));
		rp.topMargin = dp(8);
		l.addView(new Ring(ctx, ok, ok + bad), rp);
		l.addView(center(ctx, (bad == 0) ? "Her şey yolunda" : (bad + " konu ilgini istiyor"), 16, true, YoldaKit.theme(ctx).ink), top(12));
		l.addView(center(ctx, "Az önce denetlendi", 13, false, YoldaKit.theme(ctx).muted), top(3));
		spring(ctx, l);
		if (bad > 0) l.addView(wide(YoldaKit.pill(ctx, "Sırayla onar", YoldaKit.Kind.PRIMARY, R.drawable.yi_wrench, v -> {
			if (a.isCarActivity()) {
				YoldaStyle.toast(ctx, NOT_IN_CAR);
				return;
			}
			queue = new HashSet<>();
			repairNext();
		})), top(0));
		else l.addView(wide(YoldaKit.pill(ctx, "Yeniden denetle", YoldaKit.Kind.GHOST, R.drawable.yi_refresh, v -> {
			render();
			YoldaStyle.toast(ctx, "Denetlendi");
		})), top(0));
		l.addView(wide(YoldaKit.pill(ctx, "Telefonla kurulum", YoldaKit.Kind.GHOST, R.drawable.yi_phone, v -> YoldaSetupFragment.openWizard(a))), top(8));

		List<View> rows = new ArrayList<>();
		for (YoldaChecks.Check c : all) {
			boolean fix = c.level() == YoldaChecks.FIX;
			View right;
			if (c.level() == YoldaChecks.OK) {
				ImageView iv = new ImageView(ctx);
				iv.setImageResource(R.drawable.yi_check);
				iv.setImageTintList(ColorStateList.valueOf(0xFF0C2A16));
				iv.setPadding(dp(5), dp(5), dp(5), dp(5));
				iv.setBackground(YoldaKit.fill(ctx, GOOD, 999));
				iv.setLayoutParams(new LinearLayout.LayoutParams(dp(26), dp(26)));
				right = iv;
			} else {
				right = YoldaKit.pill(ctx, fix ? "Onar" : "Aç", fix ? YoldaKit.Kind.PRIMARY : YoldaKit.Kind.GHOST, 0, v -> {
					queue = null;
					YoldaChecks.repair(a, c, () -> {
						if (isAdded()) render();
					});
				});
				right.setContentDescription(c.name() + ": " + (fix ? "onar" : "aç"));
			}
			LinearLayout r = line(ctx, c.icon(), fix ? WARN : 0, c.name(), c.state(), right, null);
			if (c.level() == YoldaChecks.OK) r.setContentDescription(c.name() + ", tamam");
			rows.add(r);
		}
		p[1].addView(YoldaKit.list(ctx, rows));
	}

	private static TextView center(Context ctx, String s, float sp, boolean bold, int color) {
		TextView t = YoldaKit.text(ctx, s, sp, bold, color);
		t.setGravity(Gravity.CENTER);
		return t;
	}

	/** Araya giren boşluk: yan yana düzende altındaki düğmeleri sütunun dibine iter. */
	private void spring(Context ctx, LinearLayout l) {
		l.addView(new View(ctx), new LinearLayout.LayoutParams(1, dp(14)));
		l.addView(new View(ctx), new LinearLayout.LayoutParams(1, 0, 1f));
	}

	/** Sol sütunun düğmesi: bütün en, yazı sığmazsa küçülür. */
	private static TextView wide(TextView b) {
		int p = YoldaKit.dp(b.getContext(), 12);
		b.setPadding(p, 0, p, 0);
		YoldaKit.shrinkable(b);
		return b;
	}

	/** Tamamlanan / toplam halkası. */
	private static final class Ring extends View {
		private final int ok, all;
		private final android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
		private final android.graphics.RectF r = new android.graphics.RectF();

		Ring(Context ctx, int ok, int all) {
			super(ctx);
			this.ok = ok;
			this.all = Math.max(1, all);
			setContentDescription(all + " denetimden " + ok + " tanesi tamam");
		}

		@Override
		protected void onDraw(@NonNull android.graphics.Canvas c) {
			float w = getWidth(), h = getHeight(), sw = w * .062f;
			r.set(sw, sw, w - sw, h - sw);
			p.setStyle(android.graphics.Paint.Style.STROKE);
			p.setStrokeWidth(sw);
			p.setStrokeCap(android.graphics.Paint.Cap.ROUND);
			p.setColor(0x2BFFFFFF);
			c.drawOval(r, p);
			p.setColor(GOOD);
			c.drawArc(r, -90, 360f * ok / all, false, p);
			p.setStyle(android.graphics.Paint.Style.FILL);
			p.setColor(0xFFFFFFFF);
			p.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
			p.setTextAlign(android.graphics.Paint.Align.CENTER);
			p.setTextSize(w * .26f);
			android.graphics.Paint.FontMetrics fm = p.getFontMetrics();
			c.drawText(ok + "/" + all, w / 2, h / 2 - (fm.ascent + fm.descent) / 2, p);
		}
	}

	// ---- Yenilikler ----

	/** Güncelleme aranıyor (düğme beklerken yeniden basılmasın). */
	private boolean searching;

	private void news(Context ctx, MainActivityDelegate a) {
		int build = YoldaUpdate.buildNumber(BuildConfig.VERSION_NAME);
		String newer = YoldaUpdate.newer(ctx, build);
		long at = YoldaUpdate.checkedAt(ctx);
		LinearLayout[] p = YoldaKit.split(root, ctx, YoldaKit.header(ctx, "Yenilikler", null), .36f, .64f);
		LinearLayout l = p[0];
		l.setGravity(Gravity.CENTER_HORIZONTAL);
		TextView n = center(ctx, (build > 0) ? String.valueOf(build) : "2.0", 44, true, YoldaKit.theme(ctx).ink);
		n.setIncludeFontPadding(false);
		n.setLetterSpacing(-.03f);
		l.addView(n, top(6));
		l.addView(center(ctx, (build > 0) ? "Kurulu sürüm" : "Deneme sürümü", 13, false, YoldaKit.theme(ctx).muted), top(2));
		l.addView(center(ctx, (newer != null) ? (newer + (YoldaUpdate.ready(ctx, newer) ? " indirildi" : " hazır")) : (at > 0) ? "✓ Yolda güncel" : "Henüz bakılmadı", 16, true,
				(newer != null) ? WARN : (at > 0) ? GOOD : YoldaKit.theme(ctx).ink), top(12));
		if (at > 0) {
			Locale tr = new Locale("tr");
			String day = new SimpleDateFormat("d MMMM", tr).format(new Date(at)), today = new SimpleDateFormat("d MMMM", tr).format(new Date());
			l.addView(center(ctx, "Son bakış: " + (day.equals(today) ? "bugün" : day) + " " + new SimpleDateFormat("HH:mm", tr).format(new Date(at)),
					13, false, YoldaKit.theme(ctx).muted), top(3));
		}
		spring(ctx, l);
		l.addView(wide(YoldaKit.pill(ctx, searching ? "Aranıyor…" : YoldaUpdate.ready(ctx, newer) ? "Kur" : (newer != null) ? "Güncelle" : "Güncelleme ara",
				YoldaKit.Kind.PRIMARY,
				(newer != null) ? R.drawable.yi_download : R.drawable.yi_refresh, v -> search(ctx, a))), top(0));
		boolean auto = a.getPrefs().getBooleanPref(MainActivityPrefs.CHECK_UPDATES);
		l.addView(YoldaKit.switchRow(ctx, "Kendisi baksın", null, auto, () -> {
			a.getPrefs().applyBooleanPref(MainActivityPrefs.CHECK_UPDATES, !auto);
			render();
		}), top(4));

		List<View> rows = new ArrayList<>();
		for (YoldaNews.Note x : YoldaNews.forBuild(build)) {
			LinearLayout b = YoldaKit.vbox(ctx);
			b.setPadding(0, dp(10), 0, dp(12));
			LinearLayout h = YoldaKit.hbox(ctx);
			h.addView(YoldaKit.one(ctx, "v2-" + x.build(), 18, true, YoldaKit.theme(ctx).ink));
			if (!x.date().isEmpty()) {
				TextView d = YoldaKit.one(ctx, x.date(), 13, false, YoldaKit.theme(ctx).muted);
				d.setPadding(dp(10), 0, 0, 0);
				h.addView(d);
			}
			if (x.build() == build) {
				TextView k = YoldaKit.one(ctx, "Kurulu", 12, true, 0xFF0C2A16);
				k.setShadowLayer(0, 0, 0, 0);
				k.setBackground(YoldaKit.fill(ctx, GOOD, 999));
				k.setPadding(dp(9), dp(2), dp(9), dp(2));
				LinearLayout.LayoutParams kp = new LinearLayout.LayoutParams(-2, -2);
				kp.leftMargin = dp(10);
				h.addView(k, kp);
			}
			b.addView(h);
			for (String s : x.items()) {
				LinearLayout r = YoldaKit.hbox(ctx);
				r.setGravity(Gravity.TOP);
				View dot = new View(ctx);
				dot.setBackground(YoldaKit.fill(ctx, YoldaStyle.signal(ctx) | 0xFF000000, 999));
				LinearLayout.LayoutParams op = new LinearLayout.LayoutParams(dp(5), dp(5));
				op.topMargin = dp(8);
				op.rightMargin = dp(10);
				r.addView(dot, op);
				r.addView(YoldaKit.text(ctx, s, 14, false, YoldaKit.theme(ctx).ink), new LinearLayout.LayoutParams(0, -2, 1f));
				b.addView(r, top(5));
			}
			rows.add(b);
		}
		p[1].addView(YoldaKit.list(ctx, rows));
	}

	private void search(Context ctx, MainActivityDelegate a) {
		if (searching) return;
		MainActivity m = a.isCarActivityNotMirror() ? null : MainActivity.getActiveInstance();
		if (m == null) {
			YoldaStyle.toast(ctx, "Güncelleme telefonda aranır: telefonda Ayarlar → Yenilikler");
			return;
		}
		String got = YoldaUpdate.newer(ctx, YoldaUpdate.buildNumber(BuildConfig.VERSION_NAME));
		if (YoldaUpdate.ready(ctx, got)) { // indirilmiş: yeniden aramadan ve indirmeden kur
			m.installUpdate(got);
			return;
		}
		searching = true;
		java.lang.ref.WeakReference<YoldaMenuFragment> me = new java.lang.ref.WeakReference<>(this);
		Runnable end = () -> {
			YoldaMenuFragment f = me.get();
			if ((f == null) || !f.searching) return;
			f.searching = false;
			if (NEWS.equals(f.page) && !f.isHidden()) f.render();
		};
		YoldaUpdate.onChecked = end;
		root.postDelayed(end, 20_000); // yanıt hiç gelmezse düğme geri gelsin
		render();
		m.checkUpdates(true);
	}

	// ---- Hakkında ----

	private void about(Context ctx, MainActivityDelegate a) {
		int build = YoldaUpdate.buildNumber(BuildConfig.VERSION_NAME);
		LinearLayout[] p = YoldaKit.split(root, ctx, YoldaKit.header(ctx, "Hakkında", null), .36f, .64f);
		LinearLayout l = p[0];
		l.setGravity(Gravity.CENTER_HORIZONTAL);
		ImageView logo = new ImageView(ctx);
		logo.setImageDrawable(new me.aap.fermata.ui.view.YoldaLogo(me.aap.fermata.ui.view.YoldaLogo.colors(ctx))); // temanın renginde
		logo.setScaleType(ImageView.ScaleType.CENTER_CROP);
		logo.setClipToOutline(true);
		logo.setOutlineProvider(new android.view.ViewOutlineProvider() {
			@Override
			public void getOutline(View v, Outline o) {
				o.setRoundRect(0, 0, v.getWidth(), v.getHeight(), v.getWidth() * .24f);
			}
		});
		logo.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
		LinearLayout.LayoutParams gp = new LinearLayout.LayoutParams(dp(84), dp(84));
		gp.topMargin = dp(8);
		l.addView(logo, gp);
		l.addView(center(ctx, "Yolda", 24, true, YoldaKit.theme(ctx).ink), top(8));
		l.addView(center(ctx, "Müzik, yol ve ses tek ekranda", 13, false, YoldaKit.theme(ctx).muted), top(1));
		TextView sig = center(ctx, "Akdeniz", 26, false, 0xD9FFFFFF);
		try {
			sig.setTypeface(androidx.core.content.res.ResourcesCompat.getFont(ctx, R.font.yolda_signature));
		} catch (Throwable ignore) {
		}
		sig.setTag("yolda_signature");
		sig.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
		l.addView(sig, top(6));
		spring(ctx, l);
		boolean car = a.isCarActivityNotMirror();
		if (!car) l.addView(wide(YoldaKit.pill(ctx, "Yolda'yı paylaş", YoldaKit.Kind.GHOST, R.drawable.yi_send,
				v -> share(a, "Yolda: araç ekranında müzik, yol ve ses tek yerde\n" + SOURCE + "/releases"))), top(0));

		List<View> rows = new ArrayList<>();
		String date = (build > 0) ? YoldaNews.forBuild(build).get(0).date() : "";
		rows.add(line(ctx, R.drawable.yi_spark, 0, "Sürüm 2.0" + ((build > 0) ? (" · v2-" + build) : ""),
				date.isEmpty() ? "Yenilikleri gör" : (date + " · yenilikleri gör"), null, v -> go(NEWS)));
		rows.add(line(ctx, R.drawable.yi_shield, 0, "Gizlilik", "Neler telefonda kalır, neler internete gider", null, v -> go(PRIVACY)));
		rows.add(line(ctx, R.drawable.yi_code, 0, "Açık kaynak ve lisanslar", "GPLv3, kullanılan kitaplıklar", null, v -> go(LICENSES)));
		if (!car) rows.add(line(ctx, R.drawable.yi_save, 0, "Yedekle ve geri yükle", "Ayarların, favorilerin, kartların", null,
				v -> a.createDialogBuilder(ctx).setTitle("Yedekle ve geri yükle")
						.setMessage("Yedek tek bir dosyadır. Gemini ve TomTom anahtarların yedeğe girmez. Geri yükleyince Yolda yeniden açılır.")
						.setPositiveButton("Yedekle", (d, w) -> SettingsFragment.exportPrefs(a))
						.setNeutralButton("Geri yükle", (d, w) -> SettingsFragment.importPrefs(a))
						.setNegativeButton("Vazgeç", null).show()));
		rows.add(line(ctx, R.drawable.yi_send, 0, "Tanı günlüğü", "Sorun bildir: kopyala ya da gönder", null, v -> go(LOG)));
		rows.add(line(ctx, R.drawable.yi_settings, 0, "Uzman ayarları", "Ses motoru, gecikme, altyazı", null, v -> a.showFragment(R.id.settings_fragment)));
		p[1].addView(YoldaKit.list(ctx, rows));
	}

	private static void share(MainActivityDelegate a, String text) {
		try {
			a.startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text), "Gönder"));
		} catch (Exception ex) {
			YoldaStyle.toast(a.getContext(), "Paylaşma penceresi açılamadı");
		}
	}

	/** Bilgi sayfası satırı: ad ve altında bütün metni (kesilmez). */
	private static View info(Context ctx, @DrawableRes int icon, String name, String text) {
		LinearLayout r = line(ctx, icon, 0, name, text, null, null);
		full(r);
		return r;
	}

	/** Açıklama kaç satırsa o kadar yer alır (üç noktayla kesilmez). */
	private static void full(LinearLayout r) {
		if ((r.getChildAt(1) instanceof ViewGroup tl) && (tl.getChildAt(1) instanceof TextView s)) s.setMaxLines(Integer.MAX_VALUE);
	}

	private void privacy(Context ctx) {
		LinearLayout col = YoldaKit.page(root, ctx);
		col.addView(YoldaKit.header(ctx, "Gizlilik", "Yolda'nın kendi sunucusu yok, hesap açman gerekmez"));
		YoldaKit.add(col, YoldaKit.label(ctx, "Telefonda kalır"), 14);
		YoldaKit.add(col, YoldaKit.list(ctx,
				info(ctx, R.drawable.yi_mic, "Merhaba Yolda", "Uyandırma sözünü telefon kendisi dinler; bunun için ses hiçbir yere gönderilmez."),
				info(ctx, R.drawable.yi_person, "Rehber, mesajlar ve takvim", "Yalnız arama, sesli okuma ve Takvim kartı için bakılır."),
				info(ctx, R.drawable.yi_star, "Favoriler, notlar ve geçmiş", "Ayarların, Gemini ve TomTom anahtarların, tanı günlüğün de burada durur.")), 4);
		YoldaKit.add(col, YoldaKit.label(ctx, "İnternete gider"), 14);
		YoldaKit.add(col, YoldaKit.list(ctx,
				info(ctx, R.drawable.yi_locate, "Konumun", "Harita, yol tarifi, hava durumu, trafik ve yakındaki yerler için o hizmetlere sorulur."),
				info(ctx, R.drawable.yi_volume, "Sesli komutların", "Komutunu telefonun konuşma tanıma hizmeti (çoğu telefonda Google) yazıya çevirir."),
				info(ctx, R.drawable.yi_spark, "Gemini'ye sorduğun sorular", "Yalnız kendi anahtarını girdiysen Google'a gider."),
				info(ctx, R.drawable.yi_play, "İzlediklerin ve dinlediklerin", "YouTube, radyo ve TV yayınları kendi sitelerinden açılır; o sitelerin kuralları geçerlidir."),
				info(ctx, R.drawable.yi_refresh, "Güncelleme denetimi", "Yeni sürüm GitHub'a sorulur; kim olduğun gönderilmez.")), 4);
	}

	private void licenses(Context ctx) {
		LinearLayout col = YoldaKit.page(root, ctx);
		col.addView(YoldaKit.header(ctx, "Açık kaynak ve lisanslar", null));
		YoldaKit.add(col, YoldaKit.list(ctx, line(ctx, R.drawable.yi_code, 0, "Yolda", "GPLv3 · Andrey Pavlenko'nun açık kaynak çalışması üzerine kuruldu",
				null, v -> Utils.openUrl(ctx, SOURCE)), line(ctx, R.drawable.yi_info, 0, "GPLv3 metni", "Kullanma, değiştirme ve dağıtma koşulları", null,
				v -> Utils.openUrl(ctx, "https://www.gnu.org/licenses/gpl-3.0.html"))), 14);
		String[][] libs = {{"NewPipe Extractor", "Team NewPipe · GPLv3"}, {"libVLC", "VideoLAN · LGPL 2.1"},
				{"Vosk", "Alpha Cephei · Apache 2.0"}, {"Media3 ve AndroidX", "Google · Apache 2.0"},
				{"Material Components", "Google · Apache 2.0"}, {"Shizuku API", "RikkaApps · MIT"}, {"JNA", "Apache 2.0 / LGPL 2.1"}, {"Material Symbols (simgeler)", "Google · Apache 2.0"},
				{"smbj", "Apache 2.0"}, {"JSch", "BSD"}, {"Bouncy Castle", "MIT"},
				{"Harita ve adresler", "© OpenStreetMap katkıcıları (ODbL), OpenFreeMap © OpenMapTiles, Valhalla (FOSSGIS), OSRM, Photon"}, {"Hava durumu", "Open-Meteo (CC BY 4.0)"},
				{"Herr Von Muellerhoff", "İmza yazısı · SIL OFL 1.1"},
				{"Oyundaki araba", "\"2023 Toyota Corolla Hybrid\", tonielpro520 (Sketchfab) · CC BY 4.0, sadeleştirildi; önü ve farları yeniden çizildi"},
				{"Oyun: ağaç, zemin ve gökyüzü", "Poly Haven · CC0"}, {"three.js ve meshoptimizer", "MIT"}};
		List<View> rows = new ArrayList<>();
		for (String[] x : libs) {
			LinearLayout r = YoldaKit.row(ctx, 0, 0, x[0], x[1], null, null);
			if ((r.getChildAt(0) instanceof ViewGroup tl) && (tl.getChildAt(1) instanceof TextView s)) s.setMaxLines(Integer.MAX_VALUE);
			full(r);
			r.setMinimumHeight(dp(52));
			rows.add(r);
		}
		YoldaKit.add(col, YoldaKit.label(ctx, "Kullanılanlar"), 14);
		if (ctx.getResources().getConfiguration().screenWidthDp < 780) YoldaKit.add(col, YoldaKit.list(ctx, rows), 4);
		else halves(ctx, col, rows);
	}

	/** Tanı günlüğü: çökmeler ve açılışlar; kopyalanıp gönderilebilir. */
	private void log(Context ctx, MainActivityDelegate a) {
		String all = YoldaLog.read(ctx);
		boolean none = all.isEmpty();
		String text = none ? "Kayıt yok. Bir sorun yaşadıktan sonra burayı yeniden aç." : YoldaLog.digest(all);
		LinearLayout col = YoldaKit.page(root, ctx);
		col.addView(YoldaKit.header(ctx, "Tanı günlüğü", "Sorun yaşayınca kopyala ya da gönder"));
		if (!none) {
			List<View> b = new ArrayList<>();
			b.add(YoldaKit.pill(ctx, "Kopyala", YoldaKit.Kind.PRIMARY, 0, v -> {
				android.content.ClipboardManager cm = (android.content.ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
				if (cm != null) cm.setPrimaryClip(android.content.ClipData.newPlainText("Yolda günlüğü", text));
				YoldaStyle.toast(ctx, "Kopyalandı; mesaj olarak gönderebilirsin");
			}));
			if (!a.isCarActivityNotMirror()) b.add(YoldaKit.pill(ctx, "Gönder", YoldaKit.Kind.GHOST, 0, v -> share(a, text)));
			b.add(YoldaKit.pill(ctx, "Temizle", YoldaKit.Kind.GHOST, 0, v -> {
				YoldaLog.clear(ctx);
				render();
			}));
			YoldaKit.add(col, buttons(ctx, b), 12);
		}
		TextView t = YoldaKit.text(ctx, text, none ? 16 : 13, false, YoldaKit.theme(ctx).ink);
		t.setId(android.R.id.message);
		LinearLayout box = YoldaKit.card(ctx, 14, 20);
		box.addView(t, new LinearLayout.LayoutParams(-1, -2));
		YoldaKit.add(col, box, 12);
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

	static String actionName(Context ctx, me.aap.fermata.action.Action a) {
		return switch (a) {
			case PREV -> "Önceki";
			case NEXT -> "Sonraki";
			case PLAY_PAUSE -> "Oynat / duraklat";
			case PREV_FOLDER -> "Önceki liste";
			case NEXT_FOLDER -> "Sonraki liste";
			case RW -> "Geri sar";
			case FF -> "İleri sar";
			case VOLUME_UP -> "Sesi aç";
			case VOLUME_DOWN -> "Sesi kıs";
			case VOLUME_MUTE_UNMUTE -> "Sessiz";
			case ACTIVATE_VOICE_CTRL -> "Merhaba Yolda";
			case STOP -> "Durdur";
			case NONE -> "Boş";
			default -> ctx.getString(a.getName());
		};
	}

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
		String[] kinds = {"dokun", "çift dokun", "basılı tut"};
		ask(() -> {
			String[] rows = new String[WHEEL_KEYS.length * 3];
			for (int n = 0; n < rows.length; n++) {
				me.aap.fermata.action.Key k = WHEEL_KEYS[n / 3];
				me.aap.fermata.action.Action cur = wheel(k, n % 3);
				rows[n] = keyName(k) + " · " + kinds[n % 3] + ": " + ((cur != null) ? actionName(ctx, cur) : "Boş");
			}
			return new Choice("Direksiyon tuşları", "TV'de kanal, radyoda istasyon değiştirir", rows, -1, null, true, n -> {
				me.aap.fermata.action.Key k = WHEEL_KEYS[n / 3];
				int kind = n % 3;
				ask(() -> {
					String[] names = new String[WHEEL_ACTIONS.length];
					int sel = -1;
					for (int i = 0; i < names.length; i++) {
						names[i] = actionName(ctx, WHEEL_ACTIONS[i]);
						if (WHEEL_ACTIONS[i] == wheel(k, kind)) sel = i;
					}
					return new Choice(keyName(k), "Tuşa " + new String[]{"dokununca", "çift dokununca", "basılı tutunca"}[kind], names, sel, null, false, w -> {
						var pref = (kind == 0) ? k.getActionPref() : (kind == 1) ? k.getDblActionPref() : k.getLongActionPref();
						me.aap.fermata.action.Key.getPrefs().applyIntPref(pref, WHEEL_ACTIONS[w].ordinal());
						YoldaStyle.toast(ctx, keyName(k) + " · " + kinds[kind] + ": " + names[w]);
					});
				});
			});
		});
	}

	@Nullable
	private static me.aap.fermata.action.Action wheel(me.aap.fermata.action.Key k, int kind) {
		return (kind == 0) ? k.getClickAction() : (kind == 1) ? k.getDblClickAction() : k.getLongClickAction();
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

	/** Sesli karşılamada söylenecek ad ve isteğe bağlı doğum günü (o gün karşılamada kutlanır). */
	private void askWelcomeName(Context ctx) {
		write(new Form("Karşılama adı", "Arabaya bağlanınca seni bu adla selamlar. İkisini de boş bırakabilirsin.", null, false, new String[]{"Adın", "Doğum günün"},
				new String[]{"Adını yaz", "GG.AA, örnek 21.11"}, new String[]{YoldaWelcome.name(ctx), YoldaWelcome.birthday(ctx)}, "Kaydet", v -> {
			if (!v[1].trim().isEmpty() && YoldaWelcome.parseBirthday(v[1]).isEmpty()) {
				YoldaStyle.toast(ctx, "Doğum gününü gün.ay olarak yaz, örnek 21.11");
				return false;
			}
			YoldaWelcome.set(ctx, true, v[0], YoldaWelcome.once(ctx));
			YoldaWelcome.setBirthday(ctx, v[1]);
			YoldaStyle.toast(ctx, "Örnek: " + YoldaWelcome.text(9, YoldaWelcome.name(ctx), null));
			return true;
		}, null));
	}

	private int dp(int v) {
		return Math.round(v * YoldaKit.density(this));
	}
}
