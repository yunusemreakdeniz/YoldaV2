package me.aap.fermata.addon.web;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Outline;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.annotation.Nullable;

import me.aap.fermata.R;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.view.YoldaKit;
import me.aap.fermata.ui.view.YoldaSearchMic;
import me.aap.fermata.ui.view.YoldaStyle;

/**
 * Yolda tarayıcısının üst çubuğu (kullanıcı isteği 27 Ara: "tarayıcının kullanımı çok zor"): geri, ileri, adres,
 * yenile, yer imi ve başlangıç sayfası. Sayfanın üstüne binmez, sayfa çubuğun altından başlar: eskiden altta yüzen
 * kapsül, sitelerin çerez ve "Kabul et" düğmelerini örtüyordu.
 */
@SuppressLint("ViewConstructor")
final class YoldaUrlBar extends FrameLayout {
	static final int HEIGHT = 56, GAP = 8;
	private final FermataWebView web;
	private final WebBrowserFragment page;
	private final YoldaWebStart start;
	private final LinearLayout idle, typing;
	private final ImageView back, next, reload, star;
	private final TextView host;
	private final EditText edit;
	private final View progress;
	private final Runnable ticker = this::tick;
	private boolean bare, loading;
	@Nullable
	private String shown;

	static YoldaUrlBar attach(FrameLayout root, FermataWebView web, WebBrowserFragment page) {
		YoldaUrlBar b = new YoldaUrlBar(root.getContext(), web, page);
		int at = root.indexOfChild(web) + 1; // tam ekran video görünümü en üstte kalır
		root.addView(b.start, at, new LayoutParams(-1, -1));
		root.addView(b, at + 1, new LayoutParams(-1, b.dp(HEIGHT), Gravity.TOP));
		float r = b.dp(20);
		web.setClipToOutline(true);
		web.setOutlineProvider(new ViewOutlineProvider() {
			@Override
			public void getOutline(View v, Outline o) {
				o.setRoundRect(0, 0, v.getWidth(), v.getHeight(), b.bare ? 0 : r);
			}
		});
		b.place(YoldaStyle.webNoToolbar);
		return b;
	}

	private YoldaUrlBar(Context ctx, FermataWebView web, WebBrowserFragment page) {
		super(ctx);
		this.web = web;
		this.page = page;
		YoldaStyle.Theme t = YoldaStyle.current(ctx);
		setBackground(YoldaStyle.glass(ctx, t, 28));
		setClickable(true); // çubuğa dokunuş alttaki sayfaya geçmesin
		start = new YoldaWebStart(ctx, page);

		idle = YoldaKit.hbox(ctx);
		idle.setGravity(Gravity.CENTER_VERTICAL);
		idle.setPadding(dp(4), 0, dp(4), 0);
		back = button(R.drawable.yi_left, "Önceki sayfa", v -> page.onBackPressed());
		next = button(R.drawable.yi_right, "Sonraki sayfa", v -> {
			if (web.canGoForward()) web.goForward();
		});
		idle.addView(back, new LinearLayout.LayoutParams(dp(48), dp(48)));
		boolean wide = YoldaStyle.widthDp(ctx) >= 560;
		if (wide) idle.addView(next, new LinearLayout.LayoutParams(dp(48), dp(48)));

		LinearLayout box = YoldaKit.hbox(ctx); // adres kutusu
		box.setGravity(Gravity.CENTER_VERTICAL);
		box.setPadding(dp(14), 0, 0, 0);
		GradientDrawable g = new GradientDrawable();
		g.setCornerRadius(dp(22));
		g.setColor(0x24FFFFFF);
		box.setBackground(g);
		box.setClickable(true);
		box.setContentDescription("Ara ya da adres yaz");
		box.setOnClickListener(v -> startEdit());
		ImageView find = new ImageView(ctx);
		find.setImageResource(R.drawable.yi_search);
		find.setImageTintList(ColorStateList.valueOf(YoldaStyle.alpha(t.ink, .7f)));
		box.addView(find, new LinearLayout.LayoutParams(dp(20), dp(20)));
		host = YoldaKit.one(ctx, "Ara ya da adres yaz", 16, true, t.ink);
		host.setPadding(dp(10), 0, dp(4), 0);
		box.addView(host, new LinearLayout.LayoutParams(0, -2, 1f));
		reload = button(R.drawable.yi_refresh, "Yenile", v -> {
			if (loading) web.stopLoading();
			else web.reload();
		});
		box.addView(reload, new LinearLayout.LayoutParams(dp(48), dp(48)));
		LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(0, dp(48), 1f);
		bl.leftMargin = bl.rightMargin = dp(4);
		idle.addView(box, bl);
		star = button(R.drawable.yi_star_border, "Yer imi ekle", v -> toggleStar());
		idle.addView(star, new LinearLayout.LayoutParams(dp(48), dp(48)));
		idle.addView(button(R.drawable.yi_grid, "Başlangıç sayfası", v -> showStart(true)), new LinearLayout.LayoutParams(dp(48), dp(48)));
		addView(idle, new LayoutParams(-1, -1));

		typing = YoldaKit.hbox(ctx);
		typing.setGravity(Gravity.CENTER_VERTICAL);
		typing.setPadding(dp(4), 0, dp(4), 0);
		edit = MainActivityDelegate.get(ctx).createEditText(ctx);
		edit.setSingleLine();
		edit.setHint("Ara ya da adres yaz");
		edit.setTextColor(t.ink);
		edit.setHintTextColor(YoldaStyle.alpha(t.ink, .6f));
		edit.setTextSize(17 * YoldaStyle.textScale(ctx));
		edit.setBackground(null);
		edit.setPadding(dp(16), 0, dp(12), 0);
		edit.setGravity(Gravity.CENTER_VERTICAL);
		edit.setImeOptions(EditorInfo.IME_ACTION_GO | EditorInfo.IME_FLAG_NO_EXTRACT_UI | EditorInfo.IME_FLAG_NO_FULLSCREEN);
		edit.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_URI);
		edit.setSelectAllOnFocus(true);
		edit.setOnEditorActionListener((v, id, ev) -> {
			go(edit.getText().toString());
			return true;
		});
		typing.addView(edit, new LinearLayout.LayoutParams(0, -1, 1f));
		typing.addView(YoldaKit.pill(ctx, "Git", YoldaKit.Kind.PRIMARY, 0, v -> go(edit.getText().toString())), new LinearLayout.LayoutParams(-2, dp(48)));
		typing.addView(button(R.drawable.yi_close, "Vazgeç", v -> endEdit()), new LinearLayout.LayoutParams(dp(48), dp(48)));
		typing.setVisibility(GONE);
		addView(typing, new LayoutParams(-1, -1));

		progress = new View(ctx);
		GradientDrawable pg = new GradientDrawable();
		pg.setColor(YoldaKit.accent(ctx) | 0xFF000000);
		pg.setCornerRadius(dp(2));
		progress.setBackground(pg);
		progress.setPivotX(0);
		progress.setVisibility(INVISIBLE);
		LayoutParams plp = new LayoutParams(-1, dp(3), Gravity.BOTTOM);
		plp.setMargins(dp(26), 0, dp(26), 0);
		addView(progress, plp);
	}

	private ImageView button(@DrawableRes int icon, String desc, OnClickListener click) {
		ImageView b = new ImageView(getContext());
		b.setImageResource(icon);
		b.setImageTintList(ColorStateList.valueOf(YoldaStyle.current(getContext()).ink));
		b.setPadding(dp(13), dp(13), dp(13), dp(13));
		b.setContentDescription(desc);
		b.setClickable(true);
		b.setBackground(new android.graphics.drawable.RippleDrawable(ColorStateList.valueOf(0x40FFFFFF), null, null));
		b.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			click.onClick(v);
		});
		return b;
	}

	/** Çubuklu düzende sayfa çubuğun altından başlar; YouTube Music sayfası ve bölünmüş haritada çubuk yok. */
	private void place(boolean none) {
		bare = none;
		int top = none ? 0 : dp(HEIGHT + GAP);
		for (View v : new View[]{web, start}) {
			LayoutParams lp = (LayoutParams) v.getLayoutParams();
			lp.topMargin = top;
			v.setLayoutParams(lp);
		}
		web.invalidateOutline();
		setVisibility(none ? GONE : VISIBLE);
		if (none && isStart()) showStart(false);
	}

	boolean isStart() {
		return start.getVisibility() == VISIBLE;
	}

	/** Başlangıç sayfası: arama, kaldığın yer, sık kullanılanlar, yer imleri. Açıkken site bellekte durmaz. */
	void showStart(boolean on) {
		if (on == isStart()) return;
		if (on) {
			endEdit();
			start.fill();
			String u = web.getUrl();
			if ((u != null) && !u.startsWith("about:")) {
				web.yoldaFresh = true;
				web.stopLoading();
				web.loadUrl("about:blank");
			}
			WebBrowserFragment.openUrl = null;
			shown = u; // boş belge gelene dek eski adres yeni sayfa sanılmasın
			host.setText("Ara ya da adres yaz");
		}
		start.setVisibility(on ? VISIBLE : GONE);
		web.setVisibility(on ? INVISIBLE : VISIBLE);
		state();
	}

	private void state() {
		boolean s = isStart();
		back.setAlpha(s ? .35f : 1f);
		next.setAlpha(web.canGoForward() && !s ? 1f : .35f);
		reload.setVisibility(s ? GONE : VISIBLE);
		star.setVisibility(s ? GONE : VISIBLE);
	}

	private void toggleStar() {
		WebBrowserAddon a = web.getAddon();
		String u = web.getUrl(), n = web.getTitle();
		if ((a == null) || (u == null)) return;
		if (a.getBookmarks().containsKey(u)) a.removeBookmark(u);
		else {
			a.addBookmark(((n == null) || n.isBlank()) ? hostOf(u) : n, u);
			YoldaStyle.toast(getContext(), "Yer imlerine eklendi (başlangıç sayfasında)");
		}
		mark(u);
	}

	private void mark(String u) {
		WebBrowserAddon a = web.getAddon();
		boolean on = (a != null) && a.getBookmarks().containsKey(u);
		star.setImageResource(on ? R.drawable.yi_star : R.drawable.yi_star_border);
		star.setContentDescription(on ? "Yer imini sil" : "Yer imi ekle");
	}

	@Override
	protected void onAttachedToWindow() {
		super.onAttachedToWindow();
		post(ticker);
	}

	@Override
	protected void onDetachedFromWindow() {
		removeCallbacks(ticker);
		super.onDetachedFromWindow();
	}

	static String hostOf(String url) {
		String h = Uri.parse(url).getHost();
		if (h == null) return url;
		return h.startsWith("www.") ? h.substring(4) : h;
	}

	/** Site adı ve yükleme çizgisi (yalnız değişince çizilir). */
	private void tick() {
		removeCallbacks(ticker);
		if (!isAttachedToWindow()) return;
		if (bare != YoldaStyle.webNoToolbar) place(YoldaStyle.webNoToolbar);
		String url = web.getUrl();
		boolean real = (url != null) && !url.isEmpty() && !url.startsWith("about:");
		if (!real) shown = null;
		else if (!url.equals(shown)) {
			shown = url;
			WebBrowserFragment.openUrl = url;
			host.setText(url.startsWith("data:") ? "Sayfa" : hostOf(url));
			mark(url);
			if (isStart()) showStart(false);
		}
		int p = web.getProgress();
		boolean ld = (p > 0) && (p < 100) && !isStart();
		progress.setVisibility(ld ? VISIBLE : INVISIBLE);
		if (ld) progress.setScaleX(p / 100f);
		if (ld != loading) {
			loading = ld;
			reload.setImageResource(ld ? R.drawable.yi_close : R.drawable.yi_refresh);
			reload.setContentDescription(ld ? "Yüklemeyi durdur" : "Yenile");
		}
		state();
		postDelayed(ticker, ld ? 150 : 600);
	}

	/** Adres kutusunu yazmaya açar (telefonda klavye, araçta araç klavyesi). */
	void startEdit() {
		idle.setVisibility(GONE);
		typing.setVisibility(VISIBLE);
		String u = isStart() ? "" : web.getUrl();
		edit.setText(((u == null) || u.startsWith("about:") || u.startsWith("data:")) ? "" : u);
		edit.selectAll();
		edit.post(() -> YoldaSearchMic.activate(MainActivityDelegate.get(getContext()), edit));
	}

	boolean endEdit() {
		if (typing.getVisibility() != VISIBLE) return false;
		typing.setVisibility(GONE);
		idle.setVisibility(VISIBLE);
		me.aap.fermata.ui.view.YoldaCarKeyboard.hide();
		InputMethodManager im = (InputMethodManager) getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
		if (im != null) im.hideSoftInputFromWindow(edit.getWindowToken(), 0);
		return true;
	}

	private void go(String s) {
		endEdit();
		if (!s.isBlank()) page.loadUrl(address(s));
	}

	/** Adres gibi görünüyorsa o adres, değilse Google araması. */
	static String address(String s) {
		s = s.trim();
		if (s.matches("(?i)(https?|file|data|about):.+")) return s;
		if (!s.contains(" ") && s.matches(".+\\.[^.\\d/][^.]*.*")) return "https://" + s;
		return "https://www.google.com/search?hl=tr&q=" + Uri.encode(s);
	}

	private int dp(float v) {
		return Math.round(v * getResources().getDisplayMetrics().density);
	}
}
