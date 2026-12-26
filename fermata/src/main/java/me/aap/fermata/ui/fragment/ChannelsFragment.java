package me.aap.fermata.ui.fragment;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import me.aap.fermata.R;
import me.aap.fermata.media.lib.MediaLib;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.view.YoldaJank;
import me.aap.fermata.ui.view.YoldaPane;
import me.aap.fermata.ui.view.YoldaStrip;
import me.aap.fermata.ui.view.YoldaStyle;
import me.aap.utils.log.Log;

/**
 * Yolda kanallar ekranı: üstte arama, altında grup çipleri ve logolu kanal kartları.
 * Kanallar Fermata'nın TV kütüphanesinden okunur (Yolda Kanalları + kullanıcının eklediği listeler),
 * böylece oynatma, favoriler ve "kaldığın yerden devam" Fermata'nın kendi düzeniyle çalışır.
 */
public class ChannelsFragment extends MainActivityFragment {

	private static final String TV_ROOT = "TV";
	private static final String ALL = "Tümü";
	private static final String FAV = "Favoriler";

	private final List<MediaLib.PlayableItem> items = new ArrayList<>();
	private final List<String> groups = new ArrayList<>();
	private YoldaStyle.Theme t;
	private LinearLayout grid;
	private YoldaStrip chips;
	private TextView status;
	private String group = ALL;
	/** TV | Radyo segmenti (şartname 3.2). */
	private static boolean radio;
	private static final String RADIO_GROUP = "Radyo";

	/** Ana sayfadaki "Radyo" kutusu: kanal ekranını radyo segmentinde aç. */
	public static void openSegment(MainActivityDelegate a, boolean radioSegment) {
		radio = radioSegment;
		if (a.showFragment(R.id.yolda_channels_fragment) instanceof ChannelsFragment f && (f.grid != null)) {
			f.group = ALL;
			f.rebuildView();
		}
	}
	private String query = "";

	@Override
	public int getFragmentId() {
		return R.id.yolda_channels_fragment;
	}

	@Override
	public CharSequence getTitle() {
		return "Kanallar";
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
	public boolean isVideoModeSupported() {
		return true;
	}

	@Nullable
	@Override
	public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
													 @Nullable Bundle savedInstanceState) {
		Context ctx = requireContext();
		t = YoldaStyle.current(ctx);

		FrameLayout root = new FrameLayout(ctx);
		YoldaStyle.applyScreenBackground(root, t);
		LinearLayout col = new LinearLayout(ctx);
		col.setOrientation(LinearLayout.VERTICAL);
		MainActivityDelegate a = getActivityDelegate();
		boolean carUi = a.isCarActivity();
		col.setPadding(dp(YoldaStyle.edge(ctx, 18)), dp(YoldaStyle.v5Wanted(ctx) ? YoldaStyle.top(ctx) : carUi ? 8 : 14), dp(YoldaStyle.edge(ctx, 18)), 0);
		stage = new me.aap.fermata.ui.view.YoldaStage(ctx, radio ? me.aap.fermata.ui.view.YoldaStage.DIAL : me.aap.fermata.ui.view.YoldaStage.SCREENS,
				radio ? "Dinle" : "İzle");
		stageSig = "";
		root.addView(stage.back(), new FrameLayout.LayoutParams(-1, -1));
		root.addView(col, new FrameLayout.LayoutParams(-1, -1));

		// Başlık: "Kanallar" · sayı · Gelişmiş (Fermata'nın liste ekleme/düzenleme ekranı)
		LinearLayout head = new LinearLayout(ctx);
		head.setOrientation(LinearLayout.HORIZONTAL);
		head.setGravity(Gravity.CENTER_VERTICAL);
		LinearLayout titles = new LinearLayout(ctx);
		titles.setOrientation(LinearLayout.VERTICAL);
		LinearLayout titleRow = new LinearLayout(ctx);
		titleRow.setOrientation(LinearLayout.HORIZONTAL);
		titleRow.setGravity(Gravity.CENTER_VERTICAL);
		TextView big = text(ctx, radio ? "Radyo" : "Canlı yayın", YoldaStyle.titleSp(ctx), true, t.ink);
		big.setLetterSpacing(-0.025f);
		big.setSingleLine(true);
		me.aap.fermata.ui.view.YoldaKit.shrinkable(big);
		// araçta yanındaki düğmelerle sıkışınca kesilmesin: 16 sp'ye dek küçülür
		androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(big, 16,
				Math.max(17, Math.round(YoldaStyle.titleSp(ctx))), 1, android.util.TypedValue.COMPLEX_UNIT_SP);
		titleRow.addView(big, new LinearLayout.LayoutParams(0, -2, 1f));
		// TV ve Radyo ayrı kartlardan açılır: üstte TV | Radyo seçicisi yok (boşa yer kaplıyordu)
		titles.addView(titleRow);
		LinearLayout segRow = null;
		status = text(ctx, "Kanallar yükleniyor…", 14, false, t.muted);
		status.setSingleLine(true);
		status.setEllipsize(android.text.TextUtils.TruncateAt.END);
		titles.addView(status);
		if (carUi) status.setVisibility(View.GONE);
		head.addView(titles, new LinearLayout.LayoutParams(0, -2, 1f));
		// Son açılanlar · Kanal ekle · Düzenle: tek cam kapsülde, yalnız simge (üst menüyle aynı yapı)
		LinearLayout cap = new LinearLayout(ctx);
		cap.setOrientation(LinearLayout.HORIZONTAL);
		cap.setGravity(Gravity.CENTER_VERTICAL);
		cap.setPadding(dp(3), 0, dp(3), 0);
		cap.setBackground(YoldaStyle.glass(ctx, t, 999));
		ImageView rec = capButton(ctx, R.drawable.yi_history, "Son açılanlar");
		rec.setOnClickListener(v -> showRecentMenu(v, a));
		cap.addView(rec, new LinearLayout.LayoutParams(dp(48), dp(48)));
		ImageView adv = capButton(ctx, R.drawable.yi_add, "Kanal listesi ekle");
		adv.setOnClickListener(v -> {
			bypassOnce();
			a.showFragment(R.id.tv_fragment);
		});
		boolean car = a.isCarActivity();
		if (car) { // araçta ara: kapsülde simge (yazılı düğme ikinci satırı taşırıyor, düzenle kırpılıyordu)
			ImageView ara = capButton(ctx, R.drawable.yi_search, "Kanal ara");
			ara.setOnClickListener(v -> toggleSearch());
			cap.addView(ara, 0, new LinearLayout.LayoutParams(dp(48), dp(48)));
		}
		LinearLayout actions = (segRow != null) ? segRow : head;
		cap.addView(adv, new LinearLayout.LayoutParams(dp(48), dp(48)));
		ImageView edit = capButton(ctx, R.drawable.yi_edit, "");
		edit.setContentDescription(radio ? "Radyoları düzenle: sırala, favori, gizle" : "Kanalları düzenle: sırala, favori, gizle");
		edit.setOnClickListener(v -> { // tek düzenleyici (TV / Radyo kartındakiyle aynı): sırala, favori, gizle
			List<MediaLib.PlayableItem> mine = new ArrayList<>();
			for (MediaLib.PlayableItem pi : items) if (radio == RADIO_GROUP.equals(groupOf(pi))) mine.add(pi);
			YoldaChannelEditor.show(a, radio, mine, this::showGrid);
		});
		cap.addView(edit, new LinearLayout.LayoutParams(dp(48), dp(48)));
		LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(-2, dp(52));
		elp.leftMargin = dp(YoldaStyle.gap(ctx, 8));
		actions.addView(cap, elp);
		col.addView(head, new LinearLayout.LayoutParams(-1, -2));

		// Arama: altta sabit, cam görünümlü (kartların üstünde süzülür)
		EditText search = a.createEditText(ctx);
		search.setSingleLine();
		search.setHint("Kanal ya da radyo ara");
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
		android.graphics.drawable.GradientDrawable sbg = new android.graphics.drawable.GradientDrawable(
				android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
				new int[]{(t.base & 0x00FFFFFF) | 0xCC000000, (t.base & 0x00FFFFFF) | 0xE6000000});
		sbg.setCornerRadius(dp(999));
		sbg.setStroke(Math.max(1, dp(1)), t.edge);
		search.setBackground(YoldaStyle.searchField(ctx, t)); // Navigasyon aramasıyla aynı cam
		search.setElevation(dp(8));
		// Sesli asistan düğmesiyle aynı hizada, hemen sağında (düğme: solda 22dp, 56dp, alttan 14dp)
		FrameLayout.LayoutParams slp = new FrameLayout.LayoutParams(-1, dp(YoldaStyle.DECK ? YoldaStyle.VOICE_DP : 56), Gravity.BOTTOM);
		slp.setMargins(dp(YoldaStyle.searchLeft(ctx)), 0, dp(YoldaStyle.edge(ctx, 22)), dp(YoldaStyle.edge(ctx, YoldaStyle.DECK ? YoldaStyle.VOICE_BOTTOM_DP : 14)));
		search.addTextChangedListener(new TextWatcher() {
			@Override
			public void beforeTextChanged(CharSequence s, int st, int c, int a1) {
			}

			@Override
			public void onTextChanged(CharSequence s, int st, int b, int c) {
			}

			@Override
			public void afterTextChanged(Editable s) {
				query = norm(s.toString());
				showGrid();
			}
		});
		// Grup çipleri
		chips = new YoldaStrip(ctx);
		HorizontalScrollView hs = new HorizontalScrollView(ctx);
		hs.setHorizontalScrollBarEnabled(false);
		hs.addView(chips);
		YoldaStrip.soften(hs);
		LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(-1, -2);
		hlp.topMargin = dp(YoldaStyle.gap(ctx, carUi ? 8 : 12));
		col.addView(hs, hlp);

		// Son açılanlar artık üstteki kapsülde menü (↺): şerit kanallara yer bırakır

		ScrollView scroll = new ScrollView(ctx);
		YoldaPane.soften(scroll);
		scroll.setClipToPadding(false);
		grid = new LinearLayout(ctx);
		grid.setOrientation(LinearLayout.VERTICAL);
		int in = dp(YoldaStyle.edge(ctx, 18)); // sahne kenardan kenara, liste içeride
		grid.setPadding(in, dp(YoldaStyle.gap(ctx, car ? 10 : 14)), in, car ? dp(YoldaStyle.edge(ctx, 20)) : dp(190)); // telefonda altta arama + sesli asistan ve üstünde yüzen oynatıcı
		LinearLayout page = new LinearLayout(ctx);
		page.setOrientation(LinearLayout.VERTICAL);
		stage.setVisibility(View.GONE);
		page.addView(stage, new LinearLayout.LayoutParams(-1, dp(200)));
		page.addView(grid, new LinearLayout.LayoutParams(-1, -2));
		stage.fit(scroll);
		scroll.addView(page, new ScrollView.LayoutParams(-1, -2));
		if (car) { // araç: arama başlığın altında, "Kanal ara" ile açılır
			search.setVisibility(View.GONE);
			search.setElevation(0);
			LinearLayout.LayoutParams sl = new LinearLayout.LayoutParams(-1, dp(52));
			sl.topMargin = dp(10);
			col.addView(search, 1, sl);
			searchView = search;
		}
		LinearLayout.LayoutParams scl = new LinearLayout.LayoutParams(-1, 0, 1f);
		scl.leftMargin = scl.rightMargin = -in;
		col.addView(scroll, scl);

		if (!car) {
			if (YoldaStyle.endAbove(scroll, YoldaStyle.VOICE_DP)) grid.setPadding(in, grid.getPaddingTop(), in, 0);
			else root.addView(YoldaStyle.bottomScrim(ctx, t), YoldaStyle.bottomScrimLp(ctx));
			root.addView(search, slp);
		}
		load(a);
		return root;
	}

	// ---- Fermata TV ekranına geçiş (TV her açıldığında buraya yönlendirilir) ----

	private static volatile boolean bypass;

	/** Bir sonraki TV açılışında Fermata'nın kendi TV ekranı gelsin (sesli arama, liste ekleme). */
	public static void bypassOnce() {
		bypass = true;
	}

	public static boolean consumeBypass() {
		boolean b = bypass;
		bypass = false;
		return b;
	}

	/** Döndürmede kartlar, sütun sayısı ve arama kutusu yeni ekrana göre yeniden kurulsun. */
	@Override
	public void onConfigurationChanged(@NonNull android.content.res.Configuration newConfig) {
		super.onConfigurationChanged(newConfig);
		View v = getView();
		if (v != null) v.post(this::rebuildView);
	}

	private void rebuildView() {
		if (!isAdded() || isStateSaved()) return;
		androidx.fragment.app.FragmentManager fm = getParentFragmentManager();
		fm.beginTransaction().detach(this).commitNow();
		fm.beginTransaction().attach(this).commitNow();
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

	private EditText searchView;

	/** Ekrana dönünce "Oynatılıyor" işareti çalan kanala göre yenilensin. */
	@Override
	public void onHiddenChanged(boolean hidden) {
		super.onHiddenChanged(hidden);
		if (grid == null) return;
		if (gridRest != null) grid.removeCallbacks(gridRest); // yarım kalan kurulum gizliyken durur
		if (hidden) return;
		// Her dönüşte 95 kanalı yeniden kurmak yerine: yalnız çalan ya da sıra değiştiyse yeniden kur
		if ((grid.getChildCount() == 0) || !gridSig(requireContext()).equals(builtSig)) showGrid();
		else if (gridRest != null) grid.postDelayed(gridRest, 300);
	}

	/** Izgarayı etkileyen durum: çalan kanal ve kullanıcının sırası. */
	private String builtSig = "";

	private String gridSig(Context ctx) {
		MediaLib.PlayableItem cur = getActivityDelegate().getCurrentPlayable();
		return ((cur != null) ? cur.getId() : "") + "|" + YoldaChannelOrder.order(ctx);
	}

	/** "Kanal ara": arama satırını aç/kapat; kapanınca filtre temizlenir. */
	private void toggleSearch() {
		EditText s = searchView;
		if (s == null) return;
		android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager)
				s.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
		if (s.getVisibility() == View.VISIBLE) {
			s.setText("");
			s.setVisibility(View.GONE);
			if (imm != null) imm.hideSoftInputFromWindow(s.getWindowToken(), 0);
		} else {
			s.setVisibility(View.VISIBLE);
			s.setAlpha(0f);
			s.animate().alpha(1f).setDuration(160).start();
			s.requestFocus();
			if (imm != null) imm.showSoftInput(s, 0);
		}
	}

	// ---- veri ----

	private void load(MainActivityDelegate a) {
		a.getLib().getItem(TV_ROOT).main().onCompletion((root, err) -> {
			if (!isAdded()) return;
			if (!(root instanceof MediaLib.BrowsableItem)) {
				status.setText("TV eklentisi kapalı. Ayarlar → Eklentiler → TV'yi aç.");
				if (err != null) Log.e(err, "TV kökü bulunamadı");
				return;
			}
			((MediaLib.BrowsableItem) root).getPlayableChildren(true).main().onCompletion((list, err2) -> {
				if (!isAdded()) return;
				items.clear();
				if (list != null) items.addAll(list);
				Set<String> g = new LinkedHashSet<>();
				for (MediaLib.PlayableItem pi : items) g.add(groupOf(pi));
				groups.clear();
				groups.add(ALL);
				groups.add(FAV);
				groups.addAll(g);
				if (err2 != null) Log.e(err2, "Kanallar okunamadı");
				showChips();
				showGrid();
			});
		});
	}

	private static String groupOf(MediaLib.PlayableItem pi) {
		MediaLib.BrowsableItem p = pi.getParent();
		return (p != null) ? p.getName() : "Diğer";
	}

	// ---- çizim ----

	private void showChips() {
		Context ctx = requireContext();
		chips.removeAllViews();
		for (String g : groups) {
			if (RADIO_GROUP.equals(g)) continue; // Radyo ayrı segmentte
			if (radio && !ALL.equals(g) && !FAV.equals(g)) continue;
			boolean on = g.equals(group);
			TextView c = text(ctx, g, 15, true, on ? YoldaStrip.ink(ctx) : 0xFFFFFFFF);
			c.setClickable(true);
			c.setOnClickListener(v -> {
				group = g;
				showChips();
				showGrid();
			});
			chips.tab(c, on, 18);
		}
	}

	/** Kapsül düğmesi: zemin kapsülde, basınca dalga, 48dp. */
	private ImageView capButton(Context ctx, int icon, String desc) {
		ImageView b = new ImageView(ctx);
		b.setImageResource(icon);
		b.setColorFilter(t.ink);
		b.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
		b.setPadding(dp(12), dp(12), dp(12), dp(12));
		b.setContentDescription(desc);
		android.util.TypedValue tv = new android.util.TypedValue();
		ctx.getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, tv, true);
		b.setBackgroundResource(tv.resourceId);
		b.setClickable(true);
		b.setFocusable(true);
		return b;
	}

	/** ↺ Son açılanlar: o türde (TV / radyo) son açtığın kanallar, düğmenin altında cam menüde. */
	private void showRecentMenu(View anchor, MainActivityDelegate a) {
		Context ctx = anchor.getContext();
		List<String> ids = YoldaPlayHistory.recentIds(YoldaPlayHistory.all(ctx), radio ? "Radyo" : "TV", 8);
		LinearLayout box = new LinearLayout(ctx);
		box.setOrientation(LinearLayout.VERTICAL);
		box.setPadding(dp(8), dp(8), dp(8), dp(8));
		box.setBackground(YoldaStyle.menuPanel(ctx));
		TextView h = text(ctx, "Son açılanlar", 13, true, YoldaStyle.TEXT_2);
		h.setPadding(dp(12), dp(4), dp(12), dp(6));
		box.addView(h);
		android.widget.PopupWindow pw = new android.widget.PopupWindow(box, dp(280), ViewGroup.LayoutParams.WRAP_CONTENT, true);
		for (String id : ids) {
			MediaLib.PlayableItem pi = null;
			for (MediaLib.PlayableItem x : items) if (x.getId().equals(id)) pi = x;
			if (pi == null) continue;
			MediaLib.PlayableItem fp = pi;
			TextView c = text(ctx, pi.getName(), 16, true, t.ink);
			c.setSingleLine(true);
			c.setEllipsize(android.text.TextUtils.TruncateAt.END);
			c.setGravity(Gravity.CENTER_VERTICAL);
			c.setPadding(dp(12), 0, dp(12), 0);
			c.setMinHeight(dp(48));
			android.util.TypedValue tv = new android.util.TypedValue();
			ctx.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, tv, true);
			c.setBackgroundResource(tv.resourceId);
			c.setClickable(true);
			c.setContentDescription("Son açılan: " + pi.getName());
			c.setOnClickListener(v -> {
				pw.dismiss();
				a.getBody().playItem(fp);
			});
			box.addView(c, new LinearLayout.LayoutParams(-1, dp(48)));
		}
		if (box.getChildCount() == 1) {
			TextView e = text(ctx, "Henüz açılan " + (radio ? "radyo" : "kanal") + " yok", 15, false, t.muted);
			e.setPadding(dp(12), dp(8), dp(12), dp(12));
			box.addView(e);
		}
		pw.setElevation(dp(16));
		pw.setOutsideTouchable(true);
		pw.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(0));
		pw.showAsDropDown(anchor, -dp(120), dp(6));
	}

	private me.aap.fermata.ui.view.YoldaStage stage;
	private String stageSig = "";
	private List<MediaLib.PlayableItem> stageItems = new ArrayList<>();

	/**
	 * Üstteki sahne: TV'de son izlenen ve listedeki kanallar yansımalı ekranlar olarak, Radyo'da bütün istasyonlar
	 * çevrilen kadran olarak. Aramada ve düzenlemede gizli.
	 */
	private void fillStage(Context ctx, MainActivityDelegate a, List<MediaLib.PlayableItem> shown) {
		if (stage == null) return;
		List<MediaLib.PlayableItem> l = new ArrayList<>();
		String last = null;
		if (query.isEmpty() && !editing) {
			List<String> ids = YoldaPlayHistory.recentIds(YoldaPlayHistory.all(ctx), radio ? "Radyo" : "TV", 5);
			if (!ids.isEmpty()) last = ids.get(0);
			if (!radio && ALL.equals(group)) for (String id : ids) for (MediaLib.PlayableItem x : shown) if (x.getId().equals(id)) l.add(x);
			for (MediaLib.PlayableItem x : shown) if ((radio || (l.size() < 18)) && !l.contains(x)) l.add(x);
		}
		StringBuilder sig = new StringBuilder(group);
		for (MediaLib.PlayableItem x : l) sig.append('|').append(x.getId());
		if (sig.toString().equals(stageSig)) {
			stage.refresh();
			return;
		}
		stageSig = sig.toString();
		stageItems = l;
		MediaLib.PlayableItem cur = a.getCurrentPlayable();
		List<me.aap.fermata.ui.view.YoldaStage.Item> out = new ArrayList<>();
		int at = 0;
		for (int i = 0; i < l.size(); i++) {
			MediaLib.PlayableItem pi = l.get(i);
			String id = pi.getId();
			if (radio && (id.equals((cur != null) && RADIO_GROUP.equals(groupOf(cur)) ? cur.getId() : last))) at = i;
			out.add(new me.aap.fermata.ui.view.YoldaStage.Item(pi.getName(), radio ? null : groupOf(pi),
					radio ? (id.equals(last) ? "Son dinlediğin" : (l.size() + " istasyon")) : id.equals(last) ? "Kaldığın yerden" : "Canlı",
					radio ? null : done -> pi.getIconUri().main().onCompletion((u, err) -> {
						if (u != null) a.getLib().getBitmap(u.toString(), true, true).main().onCompletion((b, e2) -> {
							if (b != null) done.accept(b);
						});
					}), color(pi.getName()), () -> a.getBody().playItem(pi)));
		}
		stage.bind(i -> {
			MediaLib.PlayableItem c = a.getCurrentPlayable();
			return (c != null) && (i < stageItems.size()) && c.getId().equals(stageItems.get(i).getId()) && a.getMediaSessionCallback().isPlaying();
		}, () -> a.getMediaSessionCallback().onPause(), !radio ? null : i -> { // radyo çalarken kadran çevrildi: yeni istasyona geç
			MediaLib.PlayableItem c = a.getCurrentPlayable();
			if (!isAdded() || isHidden() || (c == null) || !RADIO_GROUP.equals(groupOf(c)) || !a.getMediaSessionCallback().isPlaying()) return;
			MediaLib.PlayableItem to = stageItems.get(i);
			if (!to.getId().equals(c.getId())) a.getBody().playItem(to);
		});
		stage.set(out, at);
	}

	/** Izgara kurulum sırası: yeni arama / sekme gelince yarım kalan kademeli kurulum durur. */
	private int gridGen;

	private void showGrid() {
		if (grid == null || !isAdded()) return;
		long t0 = android.os.SystemClock.uptimeMillis();
		Context ctx = requireContext();
		// Kullanıcının sırası (TV / Radyo kartındaki "Sırala")
		YoldaChannelOrder.sort(items, YoldaChannelOrder.order(ctx), MediaLib.PlayableItem::getId);
		MainActivityDelegate a = getActivityDelegate();
		MediaLib.Favorites favs = a.getLib().getFavorites();
		List<MediaLib.PlayableItem> shown = new ArrayList<>();
		for (MediaLib.PlayableItem pi : items) {
			if (radio != RADIO_GROUP.equals(groupOf(pi))) continue; // TV | Radyo segmenti
			if (FAV.equals(group)) {
				if (!favs.isFavoriteItem(pi)) continue;
			} else if (!ALL.equals(group) && !group.equals(groupOf(pi))) continue;
			if (!query.isEmpty() && !norm(pi.getName()).contains(query)) continue;
			if (!editing && isHidden(ctx, pi.getName())) continue; // gizlenenler yalnız düzenlerken görünür
			shown.add(pi);
		}
		status.setText(items.isEmpty() ? "Kanal bulunamadı" : editing
				? "Düzenleme: ★ favori yap · ✕ gizle · + geri getir"
				: (shown.size() + (ctx.getResources().getConfiguration().screenWidthDp < 480 ? " yayın" : " yayın · resmi adresler"))); // dar ekranda başlık düğmeleri yer kaplıyor, ek açıklama kesiliyordu
		grid.removeAllViews();
		builtSig = gridSig(ctx);
		fillStage(ctx, a, shown);

		boolean car = a.isCarActivity();
		int cols = car ? Math.max(3, Math.min(5, YoldaStyle.widthDp(ctx) / 190))
				: Math.max(2, Math.min(6, ctx.getResources().getConfiguration().screenWidthDp / 170));
		MediaLib.PlayableItem cur = a.getCurrentPlayable();
		playingId = (cur != null) ? cur.getId() : null;
		// Kademeli kurulum: ekranı dolduran ilk satırlar hemen, kalanı aralıklarla birer satır (95 kanalı tek
		// seferde kurmak açılışta ve aramada donmaya yol açıyordu). Yeni arama gelirse eski kurulum durur.
		// Araç ölçümü: her karede üç satır kurmak sayfayı ve geri dönülen ana ekranı donduruyordu (kanallar → ana
		// ekran 797 ms); artık satır arası nefes payı var ve sayfa gizliyken kurulum bekler.
		int gen = ++gridGen;
		int first = Math.min(shown.size(), cols * (car ? 3 : 5));
		addCards(ctx, a, shown, cols, car, 0, first);
		YoldaJank.took("Kanallar ızgarası (ilk " + first + ")", t0, shown.size());
		gridRest = null;
		if (first < shown.size()) {
			gridRest = new Runnable() {
				int at = first;

				@Override
				public void run() {
					if ((gen != gridGen) || (grid == null) || !isAdded()) return;
					if (isHidden()) return; // gizliyken bekle: görününce onHiddenChanged sürdürür
					int end = Math.min(shown.size(), at + cols);
					addCards(ctx, a, shown, cols, car, at, end);
					at = end;
					if (at < shown.size()) grid.postDelayed(this, GRID_STEP_MS);
					else gridRest = null;
				}
			};
			grid.postDelayed(gridRest, GRID_STEP_MS);
		}
	}

	/** Kademeli kurulumun sıradaki adımı (bitti ya da yoksa null). */
	@Nullable
	private Runnable gridRest;
	/** Kanal satırları arasındaki bekleme: kareler kurulumla dolmasın, dokunuş ve kaydırma akıcı kalsın. */
	private static final long GRID_STEP_MS = 48;

	/** [from, to) arasındaki kanal kartlarını satırlara ekler (from, cols'un katı); sonda son satırı doldurur. */
	private void addCards(Context ctx, MainActivityDelegate a, List<MediaLib.PlayableItem> shown, int cols, boolean car, int from, int to) {
		LinearLayout row = null;
		for (int i = from; i < to; i++) {
			if (i % cols == 0) {
				row = new LinearLayout(ctx);
				row.setOrientation(LinearLayout.HORIZONTAL);
				LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, dp(car ? 150 : 168));
				rlp.bottomMargin = dp(12);
				grid.addView(row, rlp);
			}
			LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -1, 1f);
			if (i % cols != 0) lp.leftMargin = dp(YoldaStyle.gap(ctx, 12));
			row.addView(card(ctx, a, shown.get(i), i + 1), lp);
		}
		// Son satırı boşlukla doldur ki kartlar eşit genişlikte kalsın
		if ((row != null) && (to == shown.size())) {
			for (int i = shown.size() % cols; (i > 0) && (i < cols); i++) {
				LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -1, 1f);
				lp.leftMargin = dp(YoldaStyle.gap(ctx, 12));
				row.addView(new View(ctx), lp);
			}
		}
	}

	@SuppressLint("ClickableViewAccessibility")
	private String playingId;

	private View card(Context ctx, MainActivityDelegate a, MediaLib.PlayableItem pi, int no) {
		// Taslaktaki gibi: beyaz plaka üzerinde logo, altında kanal adı ve grubu
		LinearLayout f = new LinearLayout(ctx);
		f.setOrientation(LinearLayout.VERTICAL);
		f.setClickable(true);
		f.setOnClickListener(v -> {
			if (!editing) a.getBody().playItem(pi);
		});
		f.setOnTouchListener((v, e) -> {
			int act = e.getActionMasked();
			if (act == MotionEvent.ACTION_DOWN) v.animate().scaleX(0.95f).scaleY(0.95f).setDuration(80).start();
			else if (act == MotionEvent.ACTION_UP || act == MotionEvent.ACTION_CANCEL)
				v.animate().scaleX(1f).scaleY(1f).setDuration(140).start();
			return false;
		});

		FrameLayout plate = new FrameLayout(ctx);
		GradientDrawable pb = new GradientDrawable();
		pb.setColor(0xEBFFFFFF);
		pb.setCornerRadius(dp(22));
		boolean playing = pi.getId().equals(playingId);
		pb.setStroke(playing ? dp(3) : Math.max(1, dp(1)), playing ? (me.aap.fermata.ui.view.YoldaMetal.on(ctx) ? me.aap.fermata.ui.view.YoldaMetal.tone(ctx).m() : 0xFF4FD1C5) : 0xFFFFFFFF);
		plate.setBackground(pb);
		plate.setElevation(dp(4));
		TextView initials = text(ctx, initials(pi.getName()), 22, true, color(pi.getName()));
		initials.setShadowLayer(0, 0, 0, 0);
		initials.setGravity(Gravity.CENTER);
		plate.addView(initials, new FrameLayout.LayoutParams(-1, -1));
		ImageView logo = new ImageView(ctx);
		logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
		logo.setPadding(dp(14), dp(12), dp(14), dp(12));
		logo.setVisibility(View.GONE);
		plate.addView(logo, new FrameLayout.LayoutParams(-1, -1));
		TextView num = text(ctx, String.valueOf(no), 12, true, 0x99000000);
		num.setShadowLayer(0, 0, 0, 0);
		FrameLayout.LayoutParams nlp = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.START);
		nlp.setMargins(dp(10), dp(6), 0, 0);
		plate.addView(num, nlp);
		if (playing) {
			TextView on = text(ctx, "Oynatılıyor", 11, true, 0xFFFFFFFF);
			on.setShadowLayer(0, 0, 0, 0);
			on.setPadding(dp(8), dp(3), dp(8), dp(3));
			GradientDrawable ob = new GradientDrawable();
			ob.setColor(0xE60A0D18);
			ob.setCornerRadius(dp(999));
			me.aap.fermata.ui.view.YoldaGlass.paintSoft(on, ob);
			FrameLayout.LayoutParams olp = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.START);
			olp.setMargins(dp(8), 0, 0, dp(8));
			plate.addView(on, olp);
		}
		f.addView(plate, new LinearLayout.LayoutParams(-1, 0, 1f));
		if (editing) {
			boolean hidden = isHidden(ctx, pi.getName());
			MediaLib.Favorites favs = a.getLib().getFavorites();
			boolean fav = favs.isFavoriteItem(pi);
			if (hidden) f.setAlpha(0.4f);
			LinearLayout bar = new LinearLayout(ctx);
			bar.setOrientation(LinearLayout.HORIZONTAL);
			bar.addView(mini(ctx, fav ? R.drawable.yi_star : R.drawable.yi_star_border, v -> {
				String[] e = YoldaFavs.entryOf(pi); // Yolda favorileri (Favoriler kartı) de güncellenir
				if (favs.isFavoriteItem(pi)) {
					favs.removeItem(pi);
					if (e != null) YoldaFavs.remove(ctx, e[0], e[2]);
				} else {
					favs.addItem(pi);
					if (e != null) YoldaFavs.add(ctx, e[0], e[1], e[2], e[3]);
				}
				grid.postDelayed(this::showGrid, 150);
			}));
			bar.addView(mini(ctx, hidden ? R.drawable.yi_add : R.drawable.yi_close, v -> {
				setHidden(ctx, pi.getName(), !hidden);
				showGrid();
			}));
			plate.addView(bar, new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.END));
		}

		pi.getIconUri().main().onCompletion((u, err) -> {
			if (u == null) return;
			a.getLib().getBitmap(u.toString(), true, true).main().onCompletion((bmp, e2) -> {
				if (bmp == null) return;
				logo.setImageBitmap(bmp);
				logo.setVisibility(View.VISIBLE);
				initials.setText("");
			});
		});

		TextView name = text(ctx, pi.getName(), 14, true, 0xFFFFFFFF);
		name.setMaxLines(1); // uzun ad ("TRT Diyanet Çocuk") kesilmesin: sığana kadar küçülür
		androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(name, 10, 14, 1,
				android.util.TypedValue.COMPLEX_UNIT_SP);
		name.setPadding(dp(4), dp(10), dp(4), 0);
		name.setGravity(Gravity.CENTER_HORIZONTAL);
		f.addView(name, new LinearLayout.LayoutParams(-1, -2));
		TextView grp = text(ctx, groupOf(pi), 12, false, me.aap.fermata.ui.view.YoldaStyle.TEXT_2);
		grp.setMaxLines(1);
		grp.setEllipsize(android.text.TextUtils.TruncateAt.END);
		grp.setGravity(Gravity.CENTER_HORIZONTAL);
		grp.setPadding(dp(4), dp(2), dp(4), 0);
		f.addView(grp, new LinearLayout.LayoutParams(-1, -2));
		return f;
	}

	// ---- düzenleme: kanal gizleme (ana ekrandaki raf da buna uyar) ----

	private boolean editing;

	static boolean isHidden(Context ctx, String name) {
		return YoldaChannelOrder.isHidden(ctx, name);
	}

	private static void setHidden(Context ctx, String name, boolean hide) {
		YoldaChannelOrder.setHidden(ctx, name, hide);
	}

	private View mini(Context ctx, int res, View.OnClickListener click) {
		FrameLayout b = new FrameLayout(ctx);
		GradientDrawable bg = new GradientDrawable();
		bg.setShape(GradientDrawable.OVAL);
		bg.setColor(0xE61C1A2B);
		me.aap.fermata.ui.view.YoldaGlass.paint(b, bg);
		b.setClickable(true);
		b.setOnClickListener(click);
		ImageView iv = new ImageView(ctx);
		iv.setImageResource(res);
		iv.setImageTintList(android.content.res.ColorStateList.valueOf(0xFFFFFFFF));
		b.addView(iv, new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER));
		LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(48), dp(48)); // en az 48dp dokunma
		lp.setMargins(dp(4), dp(6), dp(4), 0);
		b.setLayoutParams(lp);
		return b;
	}

	// ---- yardımcılar ----

	private static String norm(String s) {
		if (s == null) return "";
		String l = s.toLowerCase(new Locale("tr")).replace('ı', 'i');
		return Normalizer.normalize(l, Normalizer.Form.NFD).replaceAll("\\p{Mn}+", "")
				.replaceAll("[^a-z0-9]", "");
	}

	private static String initials(String name) {
		StringBuilder b = new StringBuilder();
		for (String w : name.trim().split("\\s+")) {
			if (!w.isEmpty() && b.length() < 3) b.appendCodePoint(w.codePointAt(0));
		}
		return b.toString().toUpperCase(new Locale("tr"));
	}

	private static int color(String name) {
		int[] c = {0xFFEF4444, 0xFF8B5CF6, 0xFF0EA5E9, 0xFF10B981, 0xFFF59E0B, 0xFFEC4899, 0xFF6366F1};
		return c[Math.floorMod(name.hashCode(), c.length)];
	}

	private static TextView text(Context ctx, String s, float size, boolean bold, int color) {
		TextView tv = new TextView(ctx);
		tv.setText(s);
		tv.setTextSize(me.aap.fermata.ui.view.YoldaStyle.type(size) * me.aap.fermata.ui.view.YoldaStyle.textScale(ctx)); // araçta küçük
		tv.setTextColor(color);
		if (bold) tv.setTypeface(Typeface.DEFAULT_BOLD);
		return tv;
	}

	private int dp(int v) {
		return Math.round(v * requireContext().getResources().getDisplayMetrics().density);
	}
}
