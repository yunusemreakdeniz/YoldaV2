package me.aap.fermata.ui.fragment;

import android.content.Context;
import android.content.SharedPreferences;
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

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import me.aap.fermata.R;
import me.aap.fermata.media.lib.MediaLib;
import me.aap.fermata.media.yt.YtMusic;
import me.aap.fermata.media.yt.YtMusicItem;
import me.aap.fermata.media.yt.YtOffline;
import me.aap.fermata.media.yt.YtPhoneCopy;
import me.aap.fermata.media.yt.YtPicks;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.view.YoldaDownloadButton;
import me.aap.fermata.ui.view.YoldaKit;
import me.aap.fermata.ui.view.YoldaNowPlaying;
import me.aap.fermata.ui.view.YoldaPane;
import me.aap.fermata.ui.view.YoldaStrip;
import me.aap.fermata.ui.view.YoldaStyle;
import me.aap.utils.log.Log;

/**
 * Yolda Müzik: üstte ruh hâli çipleri; ana sayfada son dinlenenler, sevilen sanatçılar, günün karışımı ve tür rafları
 * (seçim kuralları {@link YtPicks}); aramada ve ruh hâlinde kapaklı ızgara.
 * Şarkı önce doğrudan Yolda oynatıcısında açılır; YouTube akışı vermezse ya da çalmazsa YouTube oynatıcısına geçer.
 */
public class MusicFragment extends MainActivityFragment {
	private static final String HOME = "Senin için";
	/** İndirilen şarkılar: internet yokken de çalar. */
	private static final String OFFLINE = "İndirilenler";
	/** Bir raf: başlık ve şarkıları. */
	private record Shelf(String title, List<YtMusic.Track> list) {
	}

	/** Son kurulan öneriler: sayfaya dönünce beklenmez, üç saatte bir tazelenir. */
	private static List<Shelf> shelves = new ArrayList<>();
	private static long shelvesAt;
	private static final long FRESH_MS = 3 * 60 * 60 * 1000L;
	private static final String RECENT_KEY = "ytm_recent";

	private static String pendingPlay;

	private YoldaStyle.Theme t;
	private LinearLayout content;
	private YoldaStrip chips;
	private TextView status;
	private EditText search;
	private String chip = HOME;
	private int requestSeq;
	private final YoldaWaits waits = new YoldaWaits();
	/** Liste görünümündeki şarkılar (arama / ruh hâli). */
	private final List<YtMusic.Track> listTracks = new ArrayList<>();
	private String listTitle;
	private FrameLayout rootView;
	// Şimdi çalan (YouTube oynatıcısına geçilse de kapak, ad ve sıra bizde)
	private View nowView;
	private View miniBar;
	private static List<YtMusic.Track> pendingTracks;
	private static int pendingIndex;

	public static void playQuery(MainActivityDelegate a, String q) {
		pendingPlay = q;
		if (a.showFragment(R.id.yolda_music) instanceof MusicFragment f && (f.getView() != null)) f.consumePending();
	}

	/** Ana sayfadaki "Kaldığın yerden devam et": Müzik ekranını açıp listedeki şarkıyı çal. */
	public static void playTracks(MainActivityDelegate a, List<YtMusic.Track> list, int idx) {
		// Sayfa açılmadan doğrudan çalar (Şimdi çalıyor açılır); sıra sayfadan bağımsız sürer
		YoldaMusicPlayer.play(a, list, idx);
	}

	@Override
	public int getFragmentId() {
		return R.id.yolda_music;
	}

	@Override
	public CharSequence getTitle() {
		return "Müzik";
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
		Context ctx = requireContext();
		t = YoldaStyle.current(ctx);
		MainActivityDelegate a = getActivityDelegate();
		int side = YoldaStyle.edge(ctx, YoldaStyle.compact(ctx) ? 16 : 24);

		FrameLayout root = new FrameLayout(ctx);
		YoldaStyle.applyScreenBackground(root, t);
		LinearLayout col = new LinearLayout(ctx);
		col.setOrientation(LinearLayout.VERTICAL);
		col.setPadding(0, dp(YoldaStyle.v5Wanted(ctx) ? YoldaStyle.top(ctx) : 12), 0, 0);
		stage = new me.aap.fermata.ui.view.YoldaStage(ctx, me.aap.fermata.ui.view.YoldaStage.COVERS, "Çal");
		stage.setVisibility(View.GONE);
		stage.bind(i -> (i < stageTracks.size()) && stageTracks.get(i).id().equals(playingId()) && sounding(), () -> YoldaNowPlaying.togglePlay(a), null);
		root.addView(stage.back(), new FrameLayout.LayoutParams(-1, -1));
		root.addView(col, new FrameLayout.LayoutParams(-1, -1));

		// Üst çubuk: YouTube Music logosu + "Music", sağda durum
		LinearLayout top = new LinearLayout(ctx);
		top.setOrientation(LinearLayout.HORIZONTAL);
		top.setGravity(Gravity.CENTER_VERTICAL);
		top.setPadding(dp(side), 0, dp(side), 0);
		if (YoldaStyle.v5Wanted(ctx)) top.setMinimumHeight(dp(YoldaStyle.TITLE_ROW));
		ImageView logo = new ImageView(ctx);
		logo.setImageResource(R.drawable.yi_brand_ytmusic);
		top.addView(logo, new LinearLayout.LayoutParams(dp(34), dp(34)));
		TextView brand = text(ctx, "Müzik", 24, true, t.ink);
		brand.setLetterSpacing(-0.03f);
		brand.setPadding(dp(8), 0, 0, 0);
		top.addView(brand);
		status = text(ctx, "", 13, false, t.muted);
		status.setGravity(Gravity.END);
		status.setMaxLines(1);
		status.setEllipsize(TextUtils.TruncateAt.END);
		top.addView(status, new LinearLayout.LayoutParams(0, -2, 1f));
		boolean car = YoldaStyle.searchOnTop(ctx, a.isCarActivity()); // yatay telefonda da arama başlıkta: altta yüzen kutu listeyi kapatıyordu
		if (car) {
			TextView ara = text(ctx, "Ara", 15, true, t.ink);
			YoldaKit.whole(ara).setGravity(Gravity.CENTER);
			ara.setMinHeight(dp(48));
			ara.setPadding(dp(20), 0, dp(20), 0);
			ara.setBackground(YoldaStyle.glass(ctx, t, 999));
			ara.setOnClickListener(v -> toggleSearch());
			LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(-2, dp(48));
			alp.leftMargin = dp(10);
			top.addView(ara, alp);
		}
		TextView full = text(ctx, "Tam site", 14, true, t.ink);
		YoldaKit.whole(full).setGravity(Gravity.CENTER);
		full.setMinHeight(dp(48));
		full.setPadding(dp(14), 0, dp(14), 0);
		full.setBackground(YoldaStyle.glass(ctx, t, 999));
		full.setOnClickListener(v -> HomeFragment.openWeb(a, HomeFragment.MUSIC_URL));
		// Giriş gerekmez: YouTube Music girişsiz de çalar (isteyen "Tam site"ten hesabına girebilir)
		LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(-2, dp(48));
		flp.leftMargin = dp(10);
		top.addView(full, flp);
		col.addView(top);

		// Ruh hâli çipleri (YouTube Music'teki gibi kaydırılabilir)
		chips = new YoldaStrip(ctx);
		chips.setPadding(dp(side), 0, dp(side), 0);
		HorizontalScrollView hs = new HorizontalScrollView(ctx);
		hs.setHorizontalScrollBarEnabled(false);
		hs.addView(chips);
		YoldaStrip.soften(hs);
		LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(-1, -2);
		hlp.topMargin = dp(YoldaStyle.gap(ctx, 14));
		col.addView(hs, hlp);

		ScrollView sv = new ScrollView(ctx);
		YoldaPane.soften(sv);
		sv.setVerticalScrollBarEnabled(false);
		sv.setClipToPadding(false);
		content = new LinearLayout(ctx);
		content.setOrientation(LinearLayout.VERTICAL);
		content.setPadding(0, dp(6), 0, dp(190));
		LinearLayout page = new LinearLayout(ctx);
		page.setOrientation(LinearLayout.VERTICAL);
		page.addView(stage, new LinearLayout.LayoutParams(-1, dp(200)));
		page.addView(content, new LinearLayout.LayoutParams(-1, -2));
		stage.fit(sv);
		sv.addView(page);
		col.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1f));

		// Arama: altta, sesli asistan düğmesinin hemen sağında
		search = a.createEditText(ctx);
		search.setSingleLine();
		search.setHint("Şarkı, sanatçı ara");
		search.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
		android.graphics.drawable.Drawable sIcon = ctx.getDrawable(R.drawable.yi_search);
		if (sIcon != null) {
			sIcon = sIcon.mutate();
			sIcon.setTint(t.muted);
			sIcon.setBounds(0, 0, dp(24), dp(24));
			search.setCompoundDrawablesRelative(sIcon, null, null, null);
			search.setCompoundDrawablePadding(dp(12));
		}
		search.setTextSize(18);
		search.setTextColor(t.ink);
		search.setHintTextColor(t.muted);
		search.setPadding(dp(20), 0, dp(20), 0);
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
					showList("“" + q + "” için sonuçlar", q, false);
				}
				return true;
			}
			return false;
		});
		FrameLayout.LayoutParams slp = new FrameLayout.LayoutParams(-1, dp(YoldaStyle.DECK ? YoldaStyle.VOICE_DP : 56), Gravity.BOTTOM);
		slp.setMargins(dp(YoldaStyle.searchLeft(ctx)), 0, dp(YoldaStyle.edge(ctx, 22)), dp(YoldaStyle.edge(ctx, YoldaStyle.DECK ? YoldaStyle.VOICE_BOTTOM_DP : 14)));
		if (car) { // araç: arama başlığın altında, sağ üstteki düğmeyle açılır
			search.setVisibility(View.GONE);
			search.setElevation(0);
			LinearLayout.LayoutParams sl = new LinearLayout.LayoutParams(-1, dp(52));
			sl.setMargins(dp(side), dp(10), dp(side), 0);
			col.addView(search, 1, sl);
			content.setPadding(0, dp(YoldaStyle.v5Wanted(ctx) ? 0 : 6), 0, dp(YoldaStyle.edge(ctx, 20)));
		} else {
			if (YoldaStyle.endAbove(sv, YoldaStyle.VOICE_DP)) content.setPadding(0, 0, 0, 0);
			else root.addView(YoldaStyle.bottomScrim(ctx, t), YoldaStyle.bottomScrimLp(ctx));
			root.addView(search, slp);
		}

		showChips();
		if (pendingPlay == null) {
			if (OFFLINE.equals(chip)) showDownloads(); // ekran yeniden kurulunca aynı sekme
			else showHome();
		}
		rootView = root;
		// çalan şarkı uygulamanın oynatıcı çubuğunda görünür (ayrı küçük çubuk yok)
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
		YoldaMusicPlayer.setListener((txt, refresh) -> {
			if (!isAdded() || (status == null)) return;
			if (txt != null) status.setText(txt);
			if (refresh) refresh();
		});
		YtOffline.addListener(offlineListener);
		consumePending();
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

	private void consumePending() {
		if ((pendingTracks != null) && (content != null)) {
			List<YtMusic.Track> l = pendingTracks;
			pendingTracks = null;
			play(l, pendingIndex);
			return;
		}
		String q = pendingPlay;
		if ((q == null) || (content == null)) return;
		pendingPlay = null;
		chip = null;
		showChips();
		search.setText(q);
		showList("“" + q + "” için sonuçlar", q, true);
	}

	// ---- çipler ----

	private void showChips() {
		Context ctx = requireContext();
		chips.removeAllViews();
		List<String> all = new ArrayList<>();
		all.add(HOME);
		all.add(OFFLINE);
		all.addAll(YtPicks.MOOD.keySet());
		for (String g : all) {
			boolean sel = g.equals(chip);
			TextView c = text(ctx, g, 15, true, sel ? YoldaStrip.ink(ctx) : t.ink);
			c.setClickable(true);
			c.setOnClickListener(v -> selectChip(g));
			chips.tab(c, sel, 16);
		}
	}

	private void selectChip(String g) {
		boolean again = g.equals(chip);
		chip = g;
		showChips();
		if (HOME.equals(g)) {
			if (again) shelvesAt = 0; // seçili sekmeye yeniden dokunuş: tazele
			showHome();
			return;
		}
		if (OFFLINE.equals(g)) {
			YtOffline.copyMissing(); // eskiden inenler de telefonun Müzik/Yolda klasörüne
			showDownloads();
			return;
		}
		showMood(g);
	}

	private me.aap.fermata.ui.view.YoldaStage stage;
	private List<YtMusic.Track> stageTracks = new ArrayList<>();
	private String stageTag = "";

	private boolean sounding() {
		return getActivityDelegate().getMediaSessionCallback().isPlaying() || YoldaMusicPlayer.webPlaying();
	}

	/** Kapak akışı: listenin ilk şarkıları derinlikli kapaklar olarak; çalan ortada durur, sayfa kapağın renginde ışır. */
	private void fillStage(List<YtMusic.Track> list, int heard, String tag) {
		if (stage == null) return;
		List<YtMusic.Track> l = new ArrayList<>(list.subList(0, Math.min(14, list.size())));
		if (l.equals(stageTracks) && (stage.size() == l.size())) {
			stage.refresh();
			return;
		}
		// yeni raf gelince sahne yeniden dolar; bu arada kapakları kaydırdıysan başa atmaz
		if (HOME.equals(tag) && tag.equals(stageTag) && (stage.size() > 0) && stage.touched()) return;
		stageTag = tag;
		stageTracks = l;
		List<YtMusic.Track> queue = new ArrayList<>(list);
		List<me.aap.fermata.ui.view.YoldaStage.Item> out = new ArrayList<>();
		String now = playingId();
		int at = 0;
		for (int i = 0; i < l.size(); i++) {
			YtMusic.Track tr = l.get(i);
			int k = i;
			if (tr.id().equals(now)) at = i;
			out.add(new me.aap.fermata.ui.view.YoldaStage.Item(tr.title(), tr.artist(), (i < heard) ? "Son dinlediğin" : tag,
					(tr.thumb() == null) ? null : done -> getActivityDelegate().getLib().getBitmap(tr.thumb(), true, true).main().onCompletion((b, err) -> {
						if (b != null) done.accept(b);
					}), 0xFF8B5CF6, () -> play(queue, k)));
		}
		stage.set(out, at);
	}

	// ---- ana sayfa: raflar ----

	/**
	 * "Senin için": son dinlediklerin, sevdiğin sanatçılardan, her gün değişen karışık liste ve türler. Raflar geldikçe
	 * dolar; internet yoksa indirilenler açılır.
	 */
	private void showHome() {
		Context ctx = requireContext();
		again = this::showHome;
		int seq = ++requestSeq;
		listTracks.clear();
		listTitle = null;
		status.setText("");
		if (!shelves.isEmpty() && (System.currentTimeMillis() - shelvesAt < FRESH_MS)) {
			drawHome(ctx, shelves, false);
			return;
		}
		List<YtMusic.Track> recent = recent(ctx);
		drawHome(ctx, new ArrayList<>(), true);
		long day = System.currentTimeMillis() / 86_400_000L;
		List<String> names = new ArrayList<>();
		List<List<String>> asks = new ArrayList<>();
		List<String> fav = YtPicks.favorites(recent, 4);
		if (!fav.isEmpty()) {
			names.add("Sevdiğin sanatçılardan");
			asks.add(fav);
		}
		names.add("Bugün senin için");
		List<String> mix = new ArrayList<>();
		List<String> genres = YtPicks.pick(YtPicks.MUSIC.keySet().toArray(new String[0]), day, YtPicks.MUSIC.size());
		for (String g : genres) mix.addAll(YtPicks.pick(YtPicks.MUSIC.get(g), day, 1));
		asks.add(mix);
		for (String g : genres.subList(0, 4)) {
			names.add(g);
			asks.add(YtPicks.pick(YtPicks.MUSIC.get(g), day + 7, 3));
		}
		fillHome(ctx, seq, names, asks, new ArrayList<>(), 0);
	}

	/** Raflar sırayla istenir: hepsi birden istenince ağ ve YouTube zorlanıyordu. */
	private void fillHome(Context ctx, int seq, List<String> names, List<List<String>> asks, List<Shelf> got, int i) {
		if (i >= names.size()) {
			if (!got.isEmpty()) {
				shelves = got;
				shelvesAt = System.currentTimeMillis();
			} else if (!YtOffline.list().isEmpty()) { // internet yok: indirilenler gösterilir
				chip = OFFLINE;
				showChips();
				showDownloads();
				status.setText("İnternet yok, indirilenler");
			} else {
				drawHome(ctx, got, false);
				LinearLayout s = section(ctx, HOME, null);
				dropLoading(s);
				s.addView(errorText(ctx, new java.io.IOException()));
			}
			return;
		}
		List<me.aap.utils.async.FutureSupplier<List<YtMusic.Track>>> l = new ArrayList<>();
		for (String q : asks.get(i)) l.add(YtMusic.suggest(q));
		waits.gather(l, lists -> {
			if (!isAdded() || (seq != requestSeq)) return;
			java.util.Set<String> seen = new java.util.HashSet<>();
			for (YtMusic.Track t : recent(ctx)) seen.add(t.id()); // öneride bilmediğin de olsun
			for (Shelf s : got) for (YtMusic.Track t : s.list()) seen.add(t.id());
			List<YtMusic.Track> songs = YtPicks.songs(lists, seen, (lists.size() > 4) ? 2 : 4, 12);
			if (!songs.isEmpty()) {
				got.add(new Shelf(names.get(i), songs));
				if (got.size() == 1) drawHome(ctx, got, true);
				else fillShelf(ctx, section(ctx, names.get(i), null), songs, null); // yalnız yeni raf: her seferinde hepsi kurulunca ekran duraklıyordu
				if (got.size() == 2) homeStage(ctx, got);
			} else if (got.isEmpty() && (i > 0)) { // iki istek de boş: bağlantı yok, ötekiler beklenmez
				fillHome(ctx, seq, names, asks, got, names.size());
				return;
			}
			fillHome(ctx, seq, names, asks, got, i + 1);
		});
	}

	private void drawHome(Context ctx, List<Shelf> list, boolean loading) {
		content.removeAllViews();
		List<YtMusic.Track> recent = recent(ctx);
		if (!recent.isEmpty()) fillShelf(ctx, section(ctx, "Son dinlediklerin", null), recent, null);
		for (Shelf s : list) fillShelf(ctx, section(ctx, s.title(), null), s.list(), null);
		if (loading && list.isEmpty()) section(ctx, HOME, null); // "Yükleniyor…"
		homeStage(ctx, list);
	}

	private void homeStage(Context ctx, List<Shelf> list) {
		List<YtMusic.Track> recent = recent(ctx);
		List<YtMusic.Track> top = new ArrayList<>(recent.subList(0, Math.min(4, recent.size())));
		int heard = top.size();
		for (int i = 0; (i < 12) && (top.size() < 14); i++) // sahnede rafların başları sırayla
			for (Shelf s : list.subList(0, Math.min(2, list.size()))) if ((i < s.list().size()) && (top.size() < 14)) top.add(s.list().get(i));
		if (!top.isEmpty()) fillStage(top, heard, HOME);
	}

	/** Ruh hâli: o günün sanatçılarından karışık liste. */
	private void showMood(String mood) {
		String[] pool = YtPicks.MOOD.get(mood);
		if (pool == null) return;
		Context ctx = requireContext();
		again = () -> showMood(mood);
		int seq = ++requestSeq;
		content.removeAllViews();
		LinearLayout s = section(ctx, mood, null);
		status.setText("Aranıyor…");
		List<me.aap.utils.async.FutureSupplier<List<YtMusic.Track>>> l = new ArrayList<>();
		for (String q : YtPicks.pick(pool, System.currentTimeMillis() / 86_400_000L, 5)) l.add(YtMusic.suggest(q));
		waits.gather(l, lists -> {
			if (!isAdded() || (seq != requestSeq)) return;
			List<YtMusic.Track> songs = YtPicks.songs(lists, new java.util.HashSet<>(), 6, 24);
			fillList(ctx, s, mood, songs, songs.isEmpty() ? new java.io.IOException() : null, false);
		});
	}

	private void toggleSearch() {
		if (search == null) return;
		InputMethodManager imm = (InputMethodManager) search.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
		if (search.getVisibility() == View.VISIBLE) {
			search.setVisibility(View.GONE);
			me.aap.fermata.ui.view.YoldaCarKeyboard.hide();
			if (imm != null) imm.hideSoftInputFromWindow(search.getWindowToken(), 0);
		} else {
			search.setVisibility(View.VISIBLE);
			search.requestFocus();
			if (imm != null) imm.showSoftInput(search, 0);
		}
	}

	/** Kapaklı kart ızgarası: genişliğe göre 2–6 sütun (araçta 4–5, telefonda 2). */
	private View trackGrid(Context ctx, List<YtMusic.Track> q) {
		int side = YoldaStyle.edge(ctx, YoldaStyle.compact(ctx) ? 16 : 22);
		int cols = Math.max(2, Math.min(6, YoldaStyle.widthDp(ctx) / 190));
		LinearLayout grid = new LinearLayout(ctx);
		grid.setOrientation(LinearLayout.VERTICAL);
		grid.setPadding(dp(side), 0, dp(side), 0);
		LinearLayout row = null;
		for (int i = 0; i < q.size(); i++) {
			if (i % cols == 0) {
				row = new LinearLayout(ctx);
				row.setOrientation(LinearLayout.HORIZONTAL);
				LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, -2);
				rlp.bottomMargin = dp(YoldaStyle.gap(ctx, 16));
				grid.addView(row, rlp);
			}
			LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
			if (i % cols != 0) lp.leftMargin = dp(YoldaStyle.gap(ctx, 14));
			row.addView(card(ctx, q, i), lp);
		}
		if (row != null) {
			for (int i = q.size() % cols; (i > 0) && (i < cols); i++) {
				LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
				lp.leftMargin = dp(YoldaStyle.gap(ctx, 14));
				row.addView(new View(ctx), lp);
			}
		}
		return grid;
	}

	/** Başlıklı bölüm; içerik sonradan dolar. */
	private LinearLayout section(Context ctx, String title, @Nullable String sub) {
		int side = YoldaStyle.edge(ctx, YoldaStyle.compact(ctx) ? 16 : 24);
		LinearLayout s = new LinearLayout(ctx);
		s.setOrientation(LinearLayout.VERTICAL);
		if (sub != null) {
			TextView st = text(ctx, sub.toUpperCase(new java.util.Locale("tr")), 12, false, t.muted);
			st.setLetterSpacing(0.06f);
			st.setPadding(dp(side), dp(22), dp(side), 0);
			s.addView(st);
		}
		boolean pane = YoldaPane.wanted(ctx); // ortak camda raf adı küçük: kapak, ad ve sanatçı tek ekrana sığar
		TextView h = text(ctx, title, pane ? 17 : 24, true, t.ink);
		h.setLetterSpacing(-0.02f);
		h.setPadding(dp(side), dp(sub == null ? (pane ? 8 : YoldaStyle.gap(ctx, 24)) : 2), dp(side), dp(pane ? 8 : YoldaStyle.gap(ctx, 12)));
		s.addView(h);
		TextView loading = text(ctx, "Yükleniyor…", 14, false, t.muted);
		loading.setPadding(dp(side), 0, dp(side), dp(8));
		s.addView(loading);
		content.addView(s);
		return s;
	}

	private void dropLoading(LinearLayout s) {
		View last = s.getChildAt(s.getChildCount() - 1);
		if (last instanceof TextView tv && "Yükleniyor…".contentEquals(tv.getText())) s.removeView(last);
	}

	/** Kare kapaklı kartlar rafı, yana kayar. */
	private void fillShelf(Context ctx, LinearLayout s, List<YtMusic.Track> list, @Nullable Throwable err) {
		dropLoading(s);
		if (list.isEmpty()) {
			s.addView(errorText(ctx, err));
			return;
		}
		int side = YoldaStyle.edge(ctx, YoldaStyle.compact(ctx) ? 16 : 24);
		int w = YoldaStyle.compact(ctx) ? 150 : 180;
		LinearLayout r = new LinearLayout(ctx);
		r.setOrientation(LinearLayout.HORIZONTAL);
		r.setPadding(dp(side), 0, dp(side), 0);
		List<YtMusic.Track> q = new ArrayList<>(list.subList(0, Math.min(15, list.size())));
		for (int i = 0; i < q.size(); i++) {
			LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(w), -2);
			if (i > 0) lp.leftMargin = dp(YoldaStyle.gap(ctx, 14));
			r.addView(card(ctx, q, i), lp);
		}
		HorizontalScrollView hs = new HorizontalScrollView(ctx);
		hs.setHorizontalScrollBarEnabled(false);
		hs.addView(r);
		s.addView(hs);
	}

	// ---- liste görünümü (arama / ruh hâli) ----

	private void showList(String title, String query, boolean playFirst) {
		Context ctx = requireContext();
		again = () -> showList(title, query, playFirst);
		int seq = ++requestSeq;
		content.removeAllViews();
		LinearLayout s = section(ctx, title, null);
		status.setText("Aranıyor…");
		waits.on(YtMusic.search(query), (list, err) -> {
			if (isAdded() && (seq == requestSeq)) fillList(ctx, s, title, list, err, playFirst);
		});
	}

	private void fillList(Context ctx, LinearLayout s, String title, @Nullable List<YtMusic.Track> list, @Nullable Throwable err, boolean playFirst) {
		dropLoading(s);
		listTracks.clear();
		if (list != null) listTracks.addAll(list);
		listTitle = title;
		status.setText(listTracks.isEmpty() ? "" : (listTracks.size() + " şarkı"));
		if (listTracks.isEmpty()) {
			stage.set(new ArrayList<>(), 0);
			s.addView(errorText(ctx, err));
			return;
		}
		List<YtMusic.Track> q = new ArrayList<>(listTracks);
		s.addView(trackGrid(ctx, q));
		fillStage(q, 0, title);
		if (playFirst) play(q, 0);
	}

	// ---- indirilenler ----

	private final YtOffline.Listener offlineListener = (id, list) -> {
		if (list && isAdded() && (content != null) && OFFLINE.equals(chip)) showDownloads();
	};

	/** İnenler ve sırada bekleyenler; "Hepsini çal" internet istemez. */
	private void showDownloads() {
		Context ctx = requireContext();
		++requestSeq; // yoldaki arama sonucu bu listenin üstüne yazmasın
		listTracks.clear();
		listTitle = null;
		content.removeAllViews();
		List<YtMusic.Track> done = YtOffline.list();
		List<YtMusic.Track> wait = YtOffline.pending();
		LinearLayout s = section(ctx, OFFLINE, null);
		dropLoading(s);
		int side = YoldaStyle.edge(ctx, YoldaStyle.compact(ctx) ? 16 : 24);
		status.setText(done.isEmpty() ? "" : (done.size() + " şarkı · " + YtOffline.sizeText(YtOffline.totalBytes())));
		fillStage(done, 0, OFFLINE);
		s.addView(phoneRow(ctx), phoneLp(side));
		if (done.isEmpty() && wait.isEmpty()) {
			TextView e = text(ctx, "Henüz indirilen şarkı yok. Şarkının kapağındaki ya da çalan ekrandaki indirme "
					+ "düğmesine dokun; şarkı internet yokken de çalar.", 16, false, t.muted);
			e.setPadding(dp(side), 0, dp(side), dp(8));
			s.addView(e);
			return;
		}
		if (!done.isEmpty()) {
			TextView all = text(ctx, "Hepsini çal", 17, true, me.aap.fermata.ui.view.YoldaGlass.primaryInk(ctx, 0xFF0B0E2A));
			GradientDrawable w = new GradientDrawable();
			w.setColor(me.aap.fermata.ui.view.YoldaGlass.primary(ctx, 0xF2FFFFFF));
			w.setCornerRadius(dp(26));
			me.aap.fermata.ui.view.YoldaGlass.paint(all, w);
			all.setGravity(Gravity.CENTER);
			all.setMinHeight(dp(52));
			all.setPadding(dp(28), 0, dp(28), 0);
			all.setOnClickListener(v -> play(YtOffline.list(), 0));
			LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, dp(52));
			lp.setMargins(dp(side), 0, dp(side), dp(YoldaStyle.gap(ctx, 10)));
			s.addView(all, lp);
		}
		LinearLayout l = new LinearLayout(ctx);
		l.setOrientation(LinearLayout.VERTICAL);
		l.setPadding(dp(side - 6), 0, dp(side - 6), 0);
		for (int i = 0; i < wait.size(); i++) l.addView(downloadRow(ctx, wait, i));
		for (int i = 0; i < done.size(); i++) l.addView(downloadRow(ctx, done, i));
		s.addView(l);
	}

	/** Telefondaki kopya: inen şarkılar telefonun Müzik/Yolda klasöründe de durur, öteki uygulamalar da çalar. */
	private View phoneRow(Context ctx) {
		boolean on = YtPhoneCopy.enabled(), may = YtPhoneCopy.allowed();
		int n = YtPhoneCopy.count();
		String sub = !on ? "Şarkılar yalnız Yolda'da duruyor" : !may ? "Dokun: dosya izni gerekiyor"
				: (n == 0) ? (YtPhoneCopy.PLACE + " klasörüne iner") : (YtPhoneCopy.PLACE + " klasöründe " + n + " şarkı");
		return me.aap.fermata.ui.view.YoldaKit.switchRow(ctx, "Telefona da indir", sub, on && may, () -> {
			if (on && !may) {
				getActivityDelegate().getAppActivity().checkPermissions(android.Manifest.permission.WRITE_EXTERNAL_STORAGE).main().onCompletion((r, err) -> {
					YtOffline.copyMissing();
					if (isAdded() && OFFLINE.equals(chip)) showDownloads();
				});
				return;
			}
			YtPhoneCopy.setEnabled(!on);
			showDownloads();
		});
	}

	private LinearLayout.LayoutParams phoneLp(int side) {
		LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
		lp.setMargins(dp(side), 0, dp(side), dp(12));
		return lp;
	}

	private View downloadRow(Context ctx, List<YtMusic.Track> q, int i) {
		LinearLayout r = (LinearLayout) row(ctx, q, i, 52);
		YoldaDownloadButton b = new YoldaDownloadButton(ctx);
		b.setBackground(YoldaStyle.glass(ctx, t, 999));
		b.bind(q.get(i));
		r.addView(b, new LinearLayout.LayoutParams(dp(48), dp(48)));
		return r;
	}

	// ---- görünümler ----

	/** YouTube Music satırı: küçük kapak, ad, "Şarkı • sanatçı • süre". */
	private View row(Context ctx, List<YtMusic.Track> queue, int idx, int thumbDp) {
		YtMusic.Track tr = queue.get(idx);
		boolean playing = tr.id().equals(playingId());
		LinearLayout r = new LinearLayout(ctx);
		r.setOrientation(LinearLayout.HORIZONTAL);
		r.setGravity(Gravity.CENTER_VERTICAL);
		r.setPadding(dp(6), dp(7), dp(6), dp(7));
		r.setBackground(playing ? YoldaStyle.selected(ctx, 14) : rowBg(ctx));
		r.setTag(new Mark(tr.id(), on -> r.setBackground(on ? YoldaStyle.selected(ctx, 14) : rowBg(ctx))));
		r.setClickable(true);
		r.setOnClickListener(v -> play(queue, idx));

		FrameLayout th = thumb(ctx, tr, 8, playing);
		r.addView(th, new LinearLayout.LayoutParams(dp(thumbDp), dp(thumbDp)));

		LinearLayout txt = new LinearLayout(ctx);
		txt.setOrientation(LinearLayout.VERTICAL);
		txt.setPadding(dp(14), 0, dp(6), 0);
		TextView n = text(ctx, tr.title(), 16, true, t.ink);
		n.setMaxLines(1);
		n.setEllipsize(TextUtils.TruncateAt.END);
		txt.addView(n);
		TextView sub = text(ctx, subtitle(tr), 13, false, t.muted);
		sub.setMaxLines(1);
		sub.setEllipsize(TextUtils.TruncateAt.END);
		sub.setPadding(0, dp(3), 0, 0);
		txt.addView(sub);
		r.addView(txt, new LinearLayout.LayoutParams(0, -2, 1f));
		return r;
	}

	/** Raf kartı: kare kapak, altında ad ve sanatçı. */
	private View card(Context ctx, List<YtMusic.Track> queue, int idx) {
		YtMusic.Track tr = queue.get(idx);
		boolean playing = tr.id().equals(playingId());
		LinearLayout c = new LinearLayout(ctx);
		c.setOrientation(LinearLayout.VERTICAL);
		c.setClickable(true);
		c.setOnClickListener(v -> play(queue, idx));
		c.setOnTouchListener((v, e) -> {
			int act = e.getActionMasked();
			if (act == MotionEvent.ACTION_DOWN) v.animate().scaleX(0.96f).scaleY(0.96f).setDuration(90).start();
			else if ((act == MotionEvent.ACTION_UP) || (act == MotionEvent.ACTION_CANCEL))
				v.animate().scaleX(1f).scaleY(1f).setDuration(180).start();
			return false;
		});
		SquareFrame sq = new SquareFrame(ctx);
		sq.addView(thumb(ctx, tr, 12, playing), new FrameLayout.LayoutParams(-1, -1));
		YoldaDownloadButton down = new YoldaDownloadButton(ctx); // kapağın köşesinde: indir / iniyor / indi
		GradientDrawable round = new GradientDrawable();
		round.setShape(GradientDrawable.OVAL);
		round.setColor(0xA6140F1E);
		down.setBackground(new android.graphics.drawable.InsetDrawable(round, dp(4)));
		down.setPadding(dp(14), dp(14), dp(14), dp(14));
		down.bind(tr);
		sq.addView(down, new FrameLayout.LayoutParams(dp(48), dp(48), Gravity.BOTTOM | Gravity.END));
		c.addView(sq, new LinearLayout.LayoutParams(-1, -2));
		TextView n = text(ctx, tr.title(), 15, true, t.ink);
		n.setMaxLines(2);
		n.setEllipsize(TextUtils.TruncateAt.END);
		n.setPadding(0, dp(9), 0, 0);
		c.addView(n);
		TextView a = text(ctx, (tr.artist() != null) ? tr.artist() : "", 13, false, t.muted);
		a.setMaxLines(1);
		a.setEllipsize(TextUtils.TruncateAt.END);
		a.setPadding(0, dp(2), 0, 0);
		c.addView(a);
		return c;
	}

	/** Kapak görseli: yüklenene kadar renkli zemin ve nota; çalıyorsa üstünde oynat işareti. */
	private FrameLayout thumb(Context ctx, YtMusic.Track tr, int radiusDp, boolean playing) {
		FrameLayout f = new FrameLayout(ctx);
		GradientDrawable ph = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
				new int[]{0xFF8B5CF6, 0xFFEC4899});
		ph.setCornerRadius(dp(radiusDp));
		f.setBackground(ph);
		f.setClipToOutline(true);
		f.setOutlineProvider(new android.view.ViewOutlineProvider() {
			@Override
			public void getOutline(View v, android.graphics.Outline o) {
				o.setRoundRect(0, 0, v.getWidth(), v.getHeight(), dp(radiusDp));
			}
		});
		ImageView note = new ImageView(ctx);
		note.setImageResource(R.drawable.yi_music);
		note.setColorFilter(0xCCFFFFFF);
		note.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
		note.setPadding(dp(8), dp(8), dp(8), dp(8));
		f.addView(note, new FrameLayout.LayoutParams(-1, -1));
		ImageView img = new ImageView(ctx);
		img.setScaleType(ImageView.ScaleType.CENTER_CROP);
		img.setVisibility(View.GONE);
		f.addView(img, new FrameLayout.LayoutParams(-1, -1));
		ImageView p = new ImageView(ctx);
		p.setImageResource(R.drawable.yi_play);
		p.setColorFilter(0xFFFFFFFF);
		p.setBackgroundColor(0x66000000);
		p.setScaleType(ImageView.ScaleType.CENTER);
		p.setVisibility(playing ? View.VISIBLE : View.GONE);
		f.addView(p, new FrameLayout.LayoutParams(-1, -1));
		f.setTag(new Mark(tr.id(), on -> p.setVisibility(on ? View.VISIBLE : View.GONE)));
		if (tr.thumb() != null) {
			getActivityDelegate().getLib().getBitmap(tr.thumb(), true, true).main().onCompletion((bmp, err) -> {
				if (!isAdded() || (bmp == null)) return;
				img.setImageBitmap(bmp);
				img.setVisibility(View.VISIBLE);
			});
		}
		return f;
	}

	private android.graphics.drawable.Drawable rowBg(Context ctx) {
		android.graphics.drawable.StateListDrawable sl = new android.graphics.drawable.StateListDrawable();
		sl.addState(new int[]{android.R.attr.state_pressed}, YoldaStyle.selected(ctx, 14));
		sl.addState(new int[]{}, new android.graphics.drawable.ColorDrawable(0));
		return sl;
	}

	/** Boş kalan sayfayı yeniden ister ("Tekrar dene"). */
	@Nullable
	private Runnable again;

	private LinearLayout errorText(Context ctx, @Nullable Throwable err) {
		int side = YoldaStyle.edge(ctx, YoldaStyle.compact(ctx) ? 16 : 24);
		TextView e = text(ctx, (err != null) ? ("Yüklenemedi: " + reason(err)) : "Sonuç yok", 14, false, t.muted);
		LinearLayout l = me.aap.fermata.ui.view.YoldaKit.vbox(ctx);
		l.setPadding(dp(side), 0, dp(side), dp(8));
		l.addView(e);
		Runnable r = again;
		if ((err != null) && (r != null)) { // eskiden yalnız yazı kalıyordu: yeniden denemek için sayfadan çıkmak gerekiyordu
			LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, dp(52));
			lp.topMargin = dp(12);
			l.addView(me.aap.fermata.ui.view.YoldaKit.pill(ctx, "Tekrar dene", me.aap.fermata.ui.view.YoldaKit.Kind.GHOST, 0, v -> {
				if (isAdded()) r.run();
			}), lp);
		}
		return l;
	}

	static String subtitle(YtMusic.Track tr) {
		StringBuilder b = new StringBuilder("Şarkı");
		if (tr.artist() != null && !tr.artist().isEmpty()) b.append(" • ").append(tr.artist());
		if (tr.durationSec() > 0) b.append(" • ").append(fmt(tr.durationSec()));
		return b.toString();
	}

	// ---- çalma ----

	/** Şu an çalan / açılan şarkının kimliği (testler ve tanı için). */
	@Nullable
	public static String nowPlayingId() {
		return YoldaMusicPlayer.nowPlayingId();
	}

	public static boolean playingViaYoutube() {
		return YoldaMusicPlayer.playingViaYoutube();
	}

	/** YouTube'da müzik dışı bir video açıldı (haber vb.): Yolda Müzik arkadaki sayfayı bırakır. */
	public static void releaseYoutube() {
		YoldaMusicPlayer.releaseYoutube(true);
	}

	/** @param force false ise şarkı yeni başlatıldıysa (8 sn) bırakılmaz: sayfa kurulurken eski adresini açıyor. */
	public static void releaseYoutube(boolean force) {
		YoldaMusicPlayer.releaseYoutube(force);
	}

	/** Çalma sayfadan bağımsız denetleyicide: sayfa kapansa, ekran değişse de sıra sürer. */
	private void play(List<YtMusic.Track> list, int idx) {
		YoldaMusicPlayer.play(getActivityDelegate(), list, idx);
	}

	@Nullable
	static android.webkit.WebView findWeb(@Nullable View v) {
		if (v instanceof android.webkit.WebView w) return w;
		if (v instanceof ViewGroup g) {
			for (int i = 0; i < g.getChildCount(); i++) {
				android.webkit.WebView w = findWeb(g.getChildAt(i));
				if (w != null) return w;
			}
		}
		return null;
	}

	/** Doğrudan çalma (YouTube'un ses dosyası, Yolda'nın oynatıcısı) seçili mi; varsayılan YouTube Music. */
	static boolean directPreferred(Context ctx) {
		return prefs(ctx).getBoolean("music_direct", false);
	}

	/** YouTube / Google hesabıyla giriş yapılmış mı (YouTube Music sitesinin oturum çerezi). */
	public static boolean signedIn() {
		try {
			String c = android.webkit.CookieManager.getInstance().getCookie("https://music.youtube.com");
			return (c != null) && (c.contains("SAPISID") || c.contains("__Secure-3PAPISID"));
		} catch (Throwable ex) {
			return false;
		}
	}

	static final String LOGIN_URL = "https://accounts.google.com/ServiceLogin?service=youtube&hl=tr"
			+ "&continue=https%3A%2F%2Fmusic.youtube.com%2F";

	// ---- şimdi çalıyor ----

	@Nullable
	private YtMusic.Track nowTrack() {
		return YoldaMusicPlayer.current();
	}

	/** YouTube Music kapağını büyük boyutla iste (arama sonuçları küçük kapak verir). */
	@Nullable
	public static String bigThumb(@Nullable String u) {
		if (u == null) return null;
		if (u.contains("googleusercontent.com") || u.contains("ggpht.com"))
			return u.replaceAll("=w\\d+-h\\d+[^&]*$", "=w720-h720-l90-rj").replaceAll("=s\\d+[^&]*$", "=s720");
		return u.replace("/default.jpg", "/hqdefault.jpg").replace("/mqdefault.jpg", "/hqdefault.jpg");
	}

	@Override
	public void onDestroyView() {
		waits.close();
		YoldaMusicPlayer.setListener(null);
		YtOffline.removeListener(offlineListener);
		nowView = null;
		miniBar = null;
		rootView = null;
		super.onDestroyView();
	}

	private void refresh() {
		if (stage != null) stage.refresh();
		if (content == null) return;
		mark(content, playingId());
	}

	/** Kapağın / satırın "çalıyor" işareti. */
	private record Mark(String id, java.util.function.Consumer<Boolean> set) {
	}

	/**
	 * Çalan şarkı değişti: yalnız işaretler yer değiştirir. Önceden bütün sayfa yeniden kuruluyor, tam şarkı başlarken
	 * ekran ve ses duraklayabiliyordu.
	 */
	private static void mark(View v, @Nullable String id) {
		if (v.getTag() instanceof Mark m) m.set().accept(m.id().equals(id));
		if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) mark(g.getChildAt(i), id);
	}

	@Nullable
	private String playingId() {
		try {
			MediaLib.PlayableItem cur = getActivityDelegate().getCurrentPlayable();
			if (cur instanceof YtMusicItem m) return m.getTrack().id();
		} catch (Exception ignore) {
		}
		YtMusic.Track n = nowTrack(); // YouTube oynatıcısında çalan da işaretlensin
		return (n != null) ? n.id() : null;
	}

	public static String reason(@Nullable Throwable err) {
		if (err == null) return "bilinmeyen hata";
		String n = err.getClass().getSimpleName();
		if (n.contains("NotBot") || n.contains("SignIn")) return "YouTube doğrulama istedi";
		if (n.contains("ReCaptcha")) return "çok fazla istek";
		if ((err instanceof java.io.IOException) || n.contains("Timeout")) return "bağlantı sorunu";
		if (n.contains("ContentNotAvailable") || n.contains("Private")) return "şarkı erişilemez";
		String m = err.getMessage();
		if (m != null) {
			m = m.replaceAll("\\s+", " ").trim();
			if (m.length() > 70) m = m.substring(0, 70) + "…";
			return n + ": " + m;
		}
		return n;
	}

	// ---- son dinlenenler ----

	private static SharedPreferences prefs(Context ctx) {
		return ctx.getApplicationContext().getSharedPreferences(YoldaStyle.PREFS, Context.MODE_PRIVATE);
	}

	private static String recentRaw;
	private static List<YtMusic.Track> recentMemo;

	/** Son çalınanlar. Kayıt değişmedikçe JSON yeniden ayrıştırılmaz (Müzik ve Kaldığın yerden kartları sık çağırır). */
	static List<YtMusic.Track> recent(Context ctx) {
		String raw = prefs(ctx).getString(RECENT_KEY, "[]");
		synchronized (MusicFragment.class) {
			if ((recentMemo != null) && raw.equals(recentRaw)) return new ArrayList<>(recentMemo);
		}
		List<YtMusic.Track> l = recentParse(raw);
		synchronized (MusicFragment.class) {
			recentMemo = new ArrayList<>(l);
			recentRaw = raw;
		}
		return l;
	}

	/** Geçmişteki kimliğin ("ytm://…") şarkısı; son dinlenenlerde yoksa null. */
	@Nullable
	static YtMusic.Track recentOf(Context ctx, String id) {
		if (!id.startsWith("ytm://")) return null;
		for (YtMusic.Track t : recent(ctx)) if (id.equals("ytm://" + t.id())) return t;
		return null;
	}

	static List<YtMusic.Track> recentParse(String raw) {
		List<YtMusic.Track> l = new ArrayList<>();
		try {
			JSONArray a = new JSONArray(raw);
			for (int i = 0; i < a.length(); i++) {
				JSONObject o = a.getJSONObject(i);
				l.add(new YtMusic.Track(o.getString("u"), o.getString("t"), o.optString("a", null),
						o.optString("i", null), o.optLong("d", 0)));
			}
		} catch (Exception ignore) {
		}
		return l;
	}

	static void addRecent(Context ctx, YtMusic.Track tr) {
		List<YtMusic.Track> l = recent(ctx);
		l.removeIf(x -> x.id().equals(tr.id()));
		l.add(0, tr);
		prefs(ctx).edit().putString(RECENT_KEY, encode(l, 30)).apply();
	}

	/** Şarkı / video listesi saklanacak yazıya. */
	static String encode(List<YtMusic.Track> l, int max) {
		JSONArray a = new JSONArray();
		for (int i = 0; i < Math.min(max, l.size()); i++) {
			YtMusic.Track x = l.get(i);
			try {
				JSONObject o = new JSONObject();
				o.put("u", x.url());
				o.put("t", x.title());
				if (x.artist() != null) o.put("a", x.artist());
				if (x.thumb() != null) o.put("i", x.thumb());
				o.put("d", x.durationSec());
				a.put(o);
			} catch (Exception ignore) {
			}
		}
		return a.toString();
	}

	// ---- yardımcılar ----

	public static String fmt(long s) {
		if (s >= 3600) return String.format(java.util.Locale.ROOT, "%d:%02d:%02d", s / 3600, s / 60 % 60, s % 60); // "276:43" okunmuyordu
		return (s / 60) + ":" + ((s % 60 < 10) ? "0" : "") + (s % 60);
	}

	private void hideKeyboard(View v) {
		InputMethodManager imm = (InputMethodManager) v.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
		me.aap.fermata.ui.view.YoldaCarKeyboard.hide();
		if (imm != null) imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
	}

	private static TextView text(Context ctx, String s, float size, boolean bold, int color) {
		TextView tv = YoldaKit.whole(new TextView(ctx));
		tv.setText(s);
		tv.setTextSize(me.aap.fermata.ui.view.YoldaStyle.type(size) * me.aap.fermata.ui.view.YoldaStyle.textScale(ctx)); // araçta küçük
		tv.setTextColor(color);
		if (bold) tv.setTypeface(Typeface.DEFAULT_BOLD);
		return tv;
	}

	private int dp(int v) {
		return Math.round(v * requireContext().getResources().getDisplayMetrics().density);
	}

	/** Genişliği kadar yüksek kare. */
	private static final class SquareFrame extends FrameLayout {
		SquareFrame(Context ctx) {
			super(ctx);
		}

		@Override
		protected void onMeasure(int w, int h) {
			super.onMeasure(w, w);
		}
	}
}
