package me.aap.fermata.ui.fragment;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

import me.aap.fermata.R;
import me.aap.fermata.media.yt.YtMusic;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.view.YoldaPane;
import me.aap.fermata.ui.view.YoldaStrip;
import me.aap.fermata.ui.view.YoldaStyle;
import me.aap.utils.log.Log;

/**
 * Yolda'nın YouTube ekranı: araç ekranına uygun büyük video kartları, kategori çipleri ve arama.
 * Mobil YouTube sitesi araçta kullanışsız olduğundan liste Yolda'da çizilir; dokunulan video
 * YouTube oynatıcısında (Fermata YouTube eklentisi) açılır.
 */
public class YoutubeHomeFragment extends MainActivityFragment {
	private static final String[][] CATS = {
			{"Senin için", "türkiye gündem"}, {"Haber", "haber son dakika"}, {"Müzik", "türkçe müzik klip"},
			{"Spor", "maç özetleri"}, {"Komedi", "komedi skeç"}, {"Belgesel", "belgesel türkçe"},
			{"Çocuk", "çocuk çizgi film"}, {"Yemek", "yemek tarifleri"}, {"Otomobil", "otomobil inceleme"}};

	private static String pendingQuery;

	private YoldaStyle.Theme t;
	private YoldaStrip chips;
	private LinearLayout grid;
	private TextView status;
	private EditText search;
	private String chip = CATS[0][0];
	private int seq;

	/** Karttaki "Ara": sayfa açılınca arama kutusu hazır (klavye / araç klavyesi / sesle yazma). */
	private static boolean pendingSearch;

	public static void openSearch(MainActivityDelegate a) {
		pendingSearch = true;
		if (a.showFragment(R.id.yolda_youtube) instanceof YoutubeHomeFragment f && (f.grid != null)) f.consume();
	}

	/** Sesli komut: "<şey> youtube'da ara" gibi istekler. */
	public static void searchFor(MainActivityDelegate a, String q) {
		pendingQuery = q;
		if (a.showFragment(R.id.yolda_youtube) instanceof YoutubeHomeFragment f && (f.grid != null)) f.consume();
	}

	@Override
	public int getFragmentId() {
		return R.id.yolda_youtube;
	}

	@Override
	public CharSequence getTitle() {
		return "YouTube";
	}

	@Override
	public me.aap.utils.ui.view.ToolBarView.Mediator getToolBarMediator() {
		return YoldaFullScreen.instance;
	}

	@Override
	public me.aap.utils.ui.view.FloatingButton.Mediator getFloatingButtonMediator() {
		return YoldaNoFab.instance;
	}

	@Nullable
	@Override
	public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
													 @Nullable Bundle savedInstanceState) {
		Context ctx = requireContext();
		t = YoldaStyle.current(ctx);
		MainActivityDelegate a = getActivityDelegate();
		int side = YoldaStyle.edge(ctx, YoldaStyle.compact(ctx) ? 16 : 22);

		FrameLayout root = new FrameLayout(ctx);
		YoldaStyle.applyScreenBackground(root, t);
		LinearLayout col = new LinearLayout(ctx);
		col.setOrientation(LinearLayout.VERTICAL);
		col.setPadding(0, dp(YoldaStyle.v5Wanted(ctx) ? YoldaStyle.top(ctx) : 10), 0, 0);
		stage = new me.aap.fermata.ui.view.YoldaStage(ctx, me.aap.fermata.ui.view.YoldaStage.CINEMA, "İzle");
		stage.setVisibility(View.GONE);
		root.addView(stage.back(), new FrameLayout.LayoutParams(-1, -1));
		root.addView(col, new FrameLayout.LayoutParams(-1, -1));

		// Üst: logo, durum, "YouTube'u aç" (tam site gerekirse)
		LinearLayout top = new LinearLayout(ctx);
		top.setOrientation(LinearLayout.HORIZONTAL);
		top.setGravity(Gravity.CENTER_VERTICAL);
		top.setPadding(dp(side), 0, dp(side), 0);
		if (YoldaStyle.v5Wanted(ctx)) top.setMinimumHeight(dp(YoldaStyle.TITLE_ROW));
		ImageView logo = new ImageView(ctx);
		logo.setImageResource(R.drawable.yi_brand_youtube);
		top.addView(logo, new LinearLayout.LayoutParams(dp(34), dp(26)));
		TextView brand = text(ctx, "YouTube", 22, true, t.ink);
		brand.setPadding(dp(8), 0, 0, 0);
		top.addView(brand);
		status = text(ctx, "", 13, false, t.muted);
		status.setGravity(Gravity.END);
		status.setMaxLines(1);
		status.setEllipsize(TextUtils.TruncateAt.END);
		status.setPadding(dp(8), 0, dp(10), 0);
		top.addView(status, new LinearLayout.LayoutParams(0, -2, 1f));
		TextView full = text(ctx, "Tam site", 14, true, t.ink);
		full.setPadding(dp(14), dp(8), dp(14), dp(8));
		full.setBackground(YoldaStyle.glass(ctx, t, 999));
		full.setOnClickListener(v -> a.showFragment(R.id.youtube_fragment));
		boolean car = a.isCarActivity();
		if (car) { // araç: arama sağ üstte (içeriğin üstüne binen yüzen kutu yok)
			TextView ara = text(ctx, "Ara", 15, true, t.ink);
			ara.setGravity(Gravity.CENTER);
			ara.setMinHeight(dp(48));
			ara.setPadding(dp(20), 0, dp(20), 0);
			ara.setBackground(YoldaStyle.glass(ctx, t, 999));
			ara.setOnClickListener(v -> toggleSearch());
			LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(-2, dp(48));
			alp.rightMargin = dp(10);
			top.addView(ara, alp);
		}
		full.setMinHeight(dp(48));
		full.setGravity(Gravity.CENTER);
		top.addView(full);
		col.addView(top);

		chips = new YoldaStrip(ctx);
		chips.setPadding(dp(side), 0, dp(side), 0);
		HorizontalScrollView hs = new HorizontalScrollView(ctx);
		hs.setHorizontalScrollBarEnabled(false);
		hs.addView(chips);
		YoldaStrip.soften(hs);
		LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(-1, -2);
		hlp.topMargin = dp(10);
		col.addView(hs, hlp);

		ScrollView sv = new ScrollView(ctx);
		YoldaPane.soften(sv);
		sv.setVerticalScrollBarEnabled(false);
		sv.setClipToPadding(false);
		grid = new LinearLayout(ctx);
		grid.setOrientation(LinearLayout.VERTICAL);
		grid.setPadding(dp(side), dp(12), dp(side), dp(190));
		LinearLayout page = new LinearLayout(ctx);
		page.setOrientation(LinearLayout.VERTICAL);
		page.addView(stage, new LinearLayout.LayoutParams(-1, dp(200)));
		page.addView(grid, new LinearLayout.LayoutParams(-1, -2));
		stage.fit(sv);
		sv.addView(page);
		col.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1f));

		search = a.createEditText(ctx);
		search.setSingleLine();
		search.setHint("YouTube'da ara");
		search.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
		android.graphics.drawable.Drawable sIcon = ctx.getDrawable(R.drawable.yi_search);
		if (sIcon != null) {
			sIcon = sIcon.mutate();
			sIcon.setTint(t.muted);
			sIcon.setBounds(0, 0, dp(22), dp(22));
			search.setCompoundDrawablesRelative(sIcon, null, null, null);
			search.setCompoundDrawablePadding(dp(10));
		}
		search.setTextSize(17 * YoldaStyle.textScale(ctx));
		search.setTextColor(t.ink);
		search.setHintTextColor(t.muted);
		search.setPadding(dp(18), 0, dp(18), 0);
		search.setGravity(Gravity.CENTER_VERTICAL);
		search.setBackground(YoldaStyle.searchField(ctx, t));
		search.setElevation(dp(8));
		search.setOnEditorActionListener((v, id, ev) -> {
			boolean enter = (ev != null) && (ev.getKeyCode() == KeyEvent.KEYCODE_ENTER)
					&& (ev.getAction() == KeyEvent.ACTION_DOWN);
			if ((id == EditorInfo.IME_ACTION_SEARCH) || (id == EditorInfo.IME_ACTION_DONE) || enter) {
				String q = v.getText().toString().trim();
				if (!q.isEmpty()) {
					hideKeyboard(v);
					chip = null;
					showChips();
					load("“" + q + "”", q);
				}
				return true;
			}
			return false;
		});
		FrameLayout.LayoutParams slp = new FrameLayout.LayoutParams(-1, dp(YoldaStyle.DECK ? YoldaStyle.VOICE_DP : 52), Gravity.BOTTOM);
		slp.setMargins(dp(YoldaStyle.searchLeft(ctx)), 0, dp(YoldaStyle.edge(ctx, 22)), dp(YoldaStyle.edge(ctx, YoldaStyle.DECK ? YoldaStyle.VOICE_BOTTOM_DP : 14)));
		if (car) {
			search.setVisibility(View.GONE);
			search.setElevation(0);
			LinearLayout.LayoutParams sl = new LinearLayout.LayoutParams(-1, dp(52));
			sl.setMargins(dp(side), dp(10), dp(side), 0);
			col.addView(search, 1, sl);
			grid.setPadding(dp(side), dp(YoldaStyle.gap(ctx, 12)), dp(side), dp(YoldaStyle.edge(ctx, 20)));
		} else if (YoldaStyle.v5) { // v5 (tasarım): arama üst satırda, durum yazısının yerinde; altta kartların üstüne binmez
			search.setElevation(0);
			search.setTextSize(15 * YoldaStyle.textScale(ctx));
			status.setLayoutParams(new LinearLayout.LayoutParams(-2, -2)); // durum (Yükleniyor…) kısa, yer aramada
			status.setMaxWidth(dp(140));
			int at = top.indexOfChild(status);
			LinearLayout.LayoutParams sl = new LinearLayout.LayoutParams(0, dp(48), 1f);
			sl.leftMargin = dp(14);
			sl.rightMargin = dp(10);
			top.addView(search, at + 1, sl);
			grid.setPadding(dp(side), dp(YoldaStyle.gap(ctx, 12)), dp(side), dp(YoldaStyle.edge(ctx, 20)));
		} else {
			root.addView(YoldaStyle.bottomScrim(ctx, t), YoldaStyle.bottomScrimLp(ctx));
			root.addView(search, slp);
		}

		showChips();
		if (pendingQuery == null) load(CATS[0][0], CATS[0][1]);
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
		consume();
	}

	@Override
	public void onConfigurationChanged(@NonNull android.content.res.Configuration newConfig) {
		super.onConfigurationChanged(newConfig);
		View v = getView();
		if (v != null) v.post(() -> {
			if (!isAdded() || isStateSaved()) return;
			androidx.fragment.app.FragmentManager fm = getParentFragmentManager();
			fm.beginTransaction().detach(this).commitNow();
			fm.beginTransaction().attach(this).commitNow();
		});
	}

	private void toggleSearch() {
		if (search == null) return;
		InputMethodManager imm = (InputMethodManager) search.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
		if (search.getVisibility() == View.VISIBLE) {
			search.setVisibility(View.GONE);
			if (imm != null) imm.hideSoftInputFromWindow(search.getWindowToken(), 0);
		} else {
			search.setVisibility(View.VISIBLE);
			search.requestFocus();
			if (imm != null) imm.showSoftInput(search, 0);
		}
	}

	private void consume() {
		if (pendingSearch && (search != null)) {
			pendingSearch = false;
			EditText s = search;
			s.setVisibility(View.VISIBLE);
			s.postDelayed(() -> {
				if (isAdded() && (getActivityDelegate() != null)) me.aap.fermata.ui.view.YoldaSearchMic.activate(getActivityDelegate(), s);
			}, 250);
		}
		String q = pendingQuery;
		if ((q == null) || (grid == null)) return;
		pendingQuery = null;
		chip = null;
		showChips();
		search.setText(q);
		load("“" + q + "”", q);
	}

	private void showChips() {
		Context ctx = requireContext();
		chips.removeAllViews();
		for (String[] c : CATS) {
			boolean sel = c[0].equals(chip);
			TextView v = text(ctx, c[0], 15, true, sel ? YoldaStrip.ink(ctx) : t.ink);
			v.setOnClickListener(x -> {
				chip = c[0];
				showChips();
				load(c[0], c[1]);
			});
			chips.tab(v, sel, 15);
		}
	}

	private void load(String title, String query) {
		int s = ++seq;
		Context ctx = requireContext();
		grid.removeAllViews();
		status.setText("Yükleniyor…");
		// yüklenirken yer tutucu kartlar (sayfa boş görünmesin)
		showCards(ctx, null);
		YtMusic.searchVideos(query).main().onCompletion((list, err) -> {
			if (!isAdded() || (s != seq)) return;
			if ((err != null) || (list == null) || list.isEmpty()) {
				grid.removeAllViews();
				stage.set(new ArrayList<>(), 0);
				status.setText((err != null) ? "Bağlantı sorunu" : "Sonuç yok");
				if (err != null) {
					Log.e(err, "YouTube listesi yüklenemedi");
					YoldaLog.add("YouTube listesi: " + err);
				}
				return;
			}
			boolean isCat = false; // seçili konu zaten çipte görünüyor: iki kez yazmasın; aramada aranan görünür
			for (String[] c : CATS) isCat |= c[0].equals(title);
			status.setText(isCat ? "" : title);
			fillStage(list, isCat ? "Öne çıkan" : "Aradığın");
			showCards(ctx, list);
		});
	}

	private me.aap.fermata.ui.view.YoldaStage stage;

	/** Videonun büyük resmi; yoksa (eski video) küçüğü. */
	static me.aap.fermata.ui.view.YoldaStage.Pic picture(me.aap.fermata.media.lib.MediaLib lib, YtMusic.Track tr) {
		return done -> lib.getBitmap("https://i.ytimg.com/vi/" + tr.id() + "/hq720.jpg", true, false).main().onCompletion((b, err) -> {
			if (b != null) done.accept(b);
			else if (tr.thumb() != null) lib.getBitmap(tr.thumb(), true, true).main().onCompletion((s, e2) -> {
				if (s != null) done.accept(s);
			});
		});
	}

	/** Sinema perdesi: listenin ilk videoları sayfayı dolduran büyük resimle, kaydırarak gezilir. */
	private void fillStage(List<YtMusic.Track> list, String tag) {
		List<me.aap.fermata.ui.view.YoldaStage.Item> out = new ArrayList<>();
		if ("Öne çıkan".equals(tag) && !list.isEmpty() && (getContext() != null))
			store(getContext()).edit().putString("yt_picks", MusicFragment.encode(list, 8)).apply();
		for (YtMusic.Track tr : list.subList(0, Math.min(8, list.size()))) {
			out.add(new me.aap.fermata.ui.view.YoldaStage.Item(tr.title(), tr.artist(),
					(tr.durationSec() > 0) ? (tag + " · " + MusicFragment.fmt(tr.durationSec())) : tag, picture(getActivityDelegate().getLib(), tr), 0xFFB91C1C, () -> play(tr)));
		}
		stage.set(out, 0);
	}

	/**
	 * Kartlar: kullanılabilir genişliğe göre sütun (her kart en az 200 dp): telefonda tek büyük kart, araçta ve
	 * geniş ekranda iki-dört sütun (ekran genişliğine bakınca araçta sol sütunun yanında tek dev kart kalıyordu).
	 */
	private void showCards(Context ctx, @Nullable List<YtMusic.Track> list) {
		grid.removeAllViews();
		int n = (list == null) ? 4 : list.size();
		List<View> cells = new java.util.ArrayList<>();
		for (int i = 0; i < n; i++) cells.add((list == null) ? placeholder(ctx) : card(ctx, list.get(i)));
		int min = (YoldaStyle.widthDp(ctx) < 600) && !getActivityDelegate().isCarActivity() ? 320 : 200;
		grid.addView(new me.aap.fermata.ui.view.YoldaKit.AutoGrid(ctx, min, 14, cells), new LinearLayout.LayoutParams(-1, -2));
	}

	private View card(Context ctx, YtMusic.Track tr) {
		LinearLayout c = new LinearLayout(ctx);
		c.setOrientation(LinearLayout.VERTICAL);
		c.setClickable(true);
		c.setOnClickListener(v -> play(tr));
		c.setOnTouchListener((v, e) -> {
			int act = e.getActionMasked();
			if (act == MotionEvent.ACTION_DOWN) v.animate().scaleX(0.97f).scaleY(0.97f).setDuration(90).start();
			else if ((act == MotionEvent.ACTION_UP) || (act == MotionEvent.ACTION_CANCEL))
				v.animate().scaleX(1f).scaleY(1f).setDuration(180).start();
			return false;
		});

		// 16:9 kapak, köşede süre
		WideFrame th = new WideFrame(ctx);
		GradientDrawable ph = new GradientDrawable();
		ph.setColor(0x33FFFFFF);
		ph.setCornerRadius(dp(14));
		th.setBackground(ph);
		th.setClipToOutline(true);
		th.setOutlineProvider(new android.view.ViewOutlineProvider() {
			@Override
			public void getOutline(View v, android.graphics.Outline o) {
				o.setRoundRect(0, 0, v.getWidth(), v.getHeight(), dp(14));
			}
		});
		ImageView img = new ImageView(ctx);
		img.setScaleType(ImageView.ScaleType.CENTER_CROP);
		img.setAlpha(0f);
		th.addView(img, new FrameLayout.LayoutParams(-1, -1));
		if (tr.durationSec() > 0) {
			TextView d = text(ctx, MusicFragment.fmt(tr.durationSec()), 12, true, 0xFFFFFFFF);
			d.setPadding(dp(6), dp(2), dp(6), dp(2));
			GradientDrawable db = new GradientDrawable();
			db.setColor(0xCC000000);
			db.setCornerRadius(dp(6));
			d.setBackground(db);
			FrameLayout.LayoutParams dlp = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.END);
			dlp.setMargins(0, 0, dp(8), dp(8));
			th.addView(d, dlp);
		}
		c.addView(th, new LinearLayout.LayoutParams(-1, -2));
		if (tr.thumb() != null) {
			getActivityDelegate().getLib().getBitmap(tr.thumb(), true, true).main().onCompletion((bmp, err) -> {
				if (!isAdded() || (bmp == null)) return;
				img.setImageBitmap(bmp);
				img.animate().alpha(1f).setDuration(200).start(); // kapak yumuşakça belirir
			});
		}

		TextView title = text(ctx, tr.title(), 15, true, t.ink);
		title.setMaxLines(2);
		title.setEllipsize(TextUtils.TruncateAt.END);
		title.setPadding(dp(2), dp(8), dp(2), 0);
		c.addView(title);
		TextView ch = text(ctx, (tr.artist() != null) ? tr.artist() : "", 13, false, t.muted);
		ch.setMaxLines(1);
		ch.setEllipsize(TextUtils.TruncateAt.END);
		ch.setPadding(dp(2), dp(2), dp(2), 0);
		c.addView(ch);
		return c;
	}

	private View placeholder(Context ctx) {
		LinearLayout c = new LinearLayout(ctx);
		c.setOrientation(LinearLayout.VERTICAL);
		WideFrame th = new WideFrame(ctx);
		GradientDrawable ph = new GradientDrawable();
		ph.setColor(0x26FFFFFF);
		ph.setCornerRadius(dp(14));
		th.setBackground(ph);
		c.addView(th, new LinearLayout.LayoutParams(-1, -2));
		View l1 = new View(ctx);
		GradientDrawable lb = new GradientDrawable();
		lb.setColor(0x1FFFFFFF);
		lb.setCornerRadius(dp(6));
		l1.setBackground(lb);
		LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(-1, dp(14));
		llp.topMargin = dp(10);
		llp.rightMargin = dp(30);
		c.addView(l1, llp);
		c.setAlpha(0.5f);
		c.animate().alpha(1f).setDuration(600).withEndAction(() -> c.animate().alpha(0.5f).setDuration(600).start()).start();
		return c;
	}

	/** Videoyu YouTube oynatıcısında aç. */
	private static android.content.SharedPreferences store(Context ctx) {
		return ctx.getApplicationContext().getSharedPreferences(me.aap.fermata.ui.view.YoldaStyle.PREFS, Context.MODE_PRIVATE);
	}

	/** Buradan açılan son videolar. */
	static List<YtMusic.Track> watched(Context ctx) {
		return MusicFragment.recentParse(store(ctx).getString("yt_recent", "[]"));
	}

	/** Ana sayfadaki YouTube kartı için: son izlenenler, ardından sayfanın son önerileri (ağ isteği yok). */
	static List<YtMusic.Track> picks(Context ctx) {
		List<YtMusic.Track> l = watched(ctx);
		if (l.size() > 4) l = new ArrayList<>(l.subList(0, 4));
		for (YtMusic.Track t : MusicFragment.recentParse(store(ctx).getString("yt_picks", "[]"))) {
			if (l.size() >= 8) break;
			boolean dup = false;
			for (YtMusic.Track x : l) dup |= x.id().equals(t.id());
			if (!dup) l.add(t);
		}
		return l;
	}

	private void play(YtMusic.Track tr) {
		List<YtMusic.Track> w = watched(requireContext());
		w.removeIf(x -> x.id().equals(tr.id()));
		w.add(0, tr);
		store(requireContext()).edit().putString("yt_recent", MusicFragment.encode(w, 10)).apply();
		open(getActivityDelegate(), tr);
	}

	static void open(MainActivityDelegate a, YtMusic.Track tr) {
		MusicFragment.releaseYoutube(); // haber / video: müzik oynatıcısı karışmasın
		String url = "https://m.youtube.com/watch?v=" + tr.id();
		Object f = a.showFragment(R.id.youtube_fragment);
		if (f == null) return;
		try { // doğrudan tam ekran (yoksa sayfa olarak)
			f.getClass().getMethod("loadVideo", String.class).invoke(f, url);
		} catch (NoSuchMethodException nm) {
			try {
				f.getClass().getMethod("loadUrl", String.class).invoke(f, url);
			} catch (Exception ex) {
				Log.e(ex, "Video açılamadı");
			}
		} catch (Exception ex) {
			Log.e(ex, "Video açılamadı");
		}
	}

	private void hideKeyboard(View v) {
		InputMethodManager imm = (InputMethodManager) v.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
		if (imm != null) imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
	}

	private static TextView text(Context ctx, String s, float size, boolean bold, int color) {
		TextView tv = new TextView(ctx);
		tv.setText(s);
		tv.setTextSize(YoldaStyle.type(size) * YoldaStyle.textScale(ctx));
		tv.setTextColor(color);
		if (bold) tv.setTypeface(Typeface.DEFAULT_BOLD);
		return tv;
	}

	private int dp(int v) {
		return Math.round(v * requireContext().getResources().getDisplayMetrics().density);
	}

	/** 16:9 oranlı çerçeve. */
	private static final class WideFrame extends FrameLayout {
		WideFrame(Context ctx) {
			super(ctx);
		}

		@Override
		protected void onMeasure(int w, int h) {
			int width = MeasureSpec.getSize(w);
			super.onMeasure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
					MeasureSpec.makeMeasureSpec(width * 9 / 16, MeasureSpec.EXACTLY));
		}
	}
}
