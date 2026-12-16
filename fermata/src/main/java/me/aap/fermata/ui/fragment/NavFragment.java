package me.aap.fermata.ui.fragment;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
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

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.List;

import me.aap.fermata.R;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.view.YoldaKit;
import me.aap.fermata.ui.view.YoldaStyle;
import me.aap.utils.log.Log;
import me.aap.utils.ui.UiUtils;

/**
 * Yolda navigasyon: hedef ara, Ev/İş, yakındakiler (benzinlik, otopark…), son gidilenler.
 * Yol tarifi Google Haritalar ya da Waze'de başlar; Android Auto aracın navigasyon ekranında onu açar
 * (harita çizimini Android Auto yalnız kendi navigasyon uygulamalarına bırakıyor).
 */
public class NavFragment extends MainActivityFragment {

	private static final String PREFS = YoldaStyle.PREFS;
	private static final String MAPS = "com.google.android.apps.maps";
	private static final String WAZE = "com.waze";

	private YoldaStyle.Theme t;
	private FrameLayout root;
	private EditText input;
	/** Karttaki "Hedef ara": sayfa açılınca hedef kutusu hazır (klavye / araç klavyesi / sesle yazma). */
	private static boolean pendingSearch;

	public static void openSearch(MainActivityDelegate a) {
		pendingSearch = true;
		if ((a.showFragment(R.id.yolda_nav_fragment) instanceof NavFragment f) && (f.input != null)) f.focusSearch();
	}

	private void focusSearch() {
		if (!pendingSearch || (input == null)) return;
		pendingSearch = false;
		EditText e = input;
		e.postDelayed(() -> {
			if (isAdded() && (getActivityDelegate() != null)) me.aap.fermata.ui.view.YoldaSearchMic.activate(getActivityDelegate(), e);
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

	@Nullable
	@Override
	public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
													 @Nullable Bundle savedInstanceState) {
		root = new FrameLayout(requireContext());
		render();
		return root;
	}

	private Boolean usedNarrow;

	private boolean narrowHeader(Context ctx) {
		int w = (root != null) ? root.getWidth() : 0;
		int dp = (w > 0) ? Math.round(w / ctx.getResources().getDisplayMetrics().density) : YoldaStyle.widthDp(ctx);
		return dp < 520;
	}

	@Override
	public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
		// ilk çizimde genişlik henüz bilinmez: yerleşince başlık düzeni değişiyorsa bir kez yeniden çiz
		root.addOnLayoutChangeListener((v, l, tp, r, b, ol, ot, or, ob) -> {
			if (((r - l) == (or - ol)) || (usedNarrow == null) || !isAdded() || (getContext() == null)) return;
			if (narrowHeader(requireContext()) != usedNarrow) root.post(this::render);
		});
		ViewGroup.LayoutParams lp = view.getLayoutParams();
		if (lp != null) {
			lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
			lp.height = ViewGroup.LayoutParams.MATCH_PARENT;
			view.setLayoutParams(lp);
		}
	}

	private SharedPreferences prefs() {
		return requireContext().getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
	}

	private boolean waze() {
		return prefs().getBoolean("nav_waze", false);
	}

	/** Döndürmede (dikey ↔ yatay) ölçüler yeni ekran genişliğine göre baştan hesaplansın. */
	@Override
	public void onConfigurationChanged(@NonNull android.content.res.Configuration newConfig) {
		super.onConfigurationChanged(newConfig);
		if (getView() != null) getView().post(this::render);
	}

	private void render() {
		if (!isAdded() || (getContext() == null) || (root == null)) return; // döndürmede sonraya bırakılan çizim sayfa kapandıktan sonra gelebilir
		Context ctx = requireContext();
		t = YoldaStyle.current(ctx);
		root.removeAllViews();
		MainActivityDelegate a = getActivityDelegate();

		LinearLayout col = YoldaKit.page(root, ctx);
		boolean wz = waze();
		// harita uygulaması seçimi başlık satırının sağında (ayrı satırda yer kaplıyordu; kullanıcı isteği, 13 Ara)
		// Ekran değil sayfanın kendi genişliği: araçta sol şerit yer kaplar, ekran geniş olsa da
		// "Google Haritalar" seçicisi başlığı "Navigas…" diye kesiyordu (araç ekran görüntüsü, 15 Ara).
		boolean narrow = narrowHeader(ctx);
		usedNarrow = narrow;
		LinearLayout app = YoldaKit.segmented(ctx, new String[]{narrow ? "Maps" : "Google Haritalar", "Waze"}, wz ? 1 : 0, i -> {
			prefs().edit().putBoolean("nav_waze", i == 1).apply();
			render();
		});
		app.setLayoutParams(new LinearLayout.LayoutParams(dp(narrow ? 168 : 280), dp(52)));
		// dar başlıkta "Yol tarifi Google Haritalar'da baş…" kesiliyordu: kısa biçim
		col.addView(YoldaKit.header(ctx, "Navigasyon", narrow ? ((wz ? "Waze" : "Google Haritalar") + " ile açılır")
				: ("Yol tarifi " + (wz ? "Waze" : "Google Haritalar") + "'da başlar"), app));

		// Araçta: harita Android Auto'nun navigasyonunda mı, Yolda'nın içinde mi; tek dokunuşla haritayı aç
		if (a.isCarActivityNotMirror()) {
			YoldaKit.add(col, YoldaKit.label(ctx, "Araçta harita"), 16);
			YoldaKit.add(col, YoldaKit.segmented(ctx, new String[]{"Android Auto", "Yolda içinde"}, inAppMap(ctx) ? 1 : 0, i -> {
				setInAppMap(ctx, i == 1);
				render();
			}), 8);
			YoldaKit.add(col, YoldaKit.pill(ctx, inAppMap(ctx) ? "Haritayı aç" : "Android Auto haritasını aç", YoldaKit.Kind.PRIMARY,
					R.drawable.yi_nav, v -> {
						if (inAppMap(ctx) || !carNav(a, null)) HomeFragment.openWeb(a, "https://www.google.com/maps");
					}), 10);
			col.addView(carNavStatus(ctx), new LinearLayout.LayoutParams(-1, -2));
		}

		// Arama
		LinearLayout search = new LinearLayout(ctx);
		search.setOrientation(LinearLayout.HORIZONTAL);
		search.setGravity(Gravity.CENTER_VERTICAL);
		search.setPadding(dp(22), 0, dp(8), 0);
		search.setBackground(YoldaStyle.searchField(ctx, t));
		search.addView(icon(ctx, R.drawable.yi_search, 0xC7FFFFFF), sq(24));
		EditText input = a.createEditText(ctx);
		this.input = input;
		input.setSingleLine();
		input.setHint(narrowHeader(ctx) ? "Nereye?" : "Nereye gidelim?"); // dar ekranda "Nereye gi" kesiliyordu
		input.setTextSize(19);
		input.setTextColor(0xFFFFFFFF);
		input.setHintTextColor(0xB3FFFFFF);
		input.setBackground(null);
		input.setImeOptions(EditorInfo.IME_ACTION_GO);
		input.setPadding(dp(14), dp(18), dp(14), dp(18));
		input.setOnEditorActionListener((v, actionId, ev) -> {
			boolean go = (actionId == EditorInfo.IME_ACTION_GO) ||
					((ev != null) && (ev.getKeyCode() == KeyEvent.KEYCODE_ENTER));
			if (go) navigate(ctx, input.getText().toString(), true);
			return go;
		});
		search.addView(input, new LinearLayout.LayoutParams(0, -2, 1f));
		focusSearch(); // karttaki "Hedef ara"dan gelindiyse kutu hazır
		TextView goBtn = text(ctx, "Yol tarifi", 16, true);
		goBtn.setGravity(Gravity.CENTER);
		goBtn.setPadding(dp(22), dp(14), dp(22), dp(14));
		goBtn.setBackground(YoldaStyle.selected(ctx, 999));
		goBtn.setClickable(true);
		goBtn.setOnClickListener(v -> navigate(ctx, input.getText().toString(), true));
		search.addView(goBtn);
		if (YoldaStyle.DECK) { // V2: arama altta, sesli düğmenin sağında; içerik üstünde kayar
			search.setElevation(dp(8));
			FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(-1, dp(YoldaStyle.VOICE_DP), Gravity.BOTTOM);
			flp.setMargins(dp(YoldaStyle.searchLeft(ctx)), 0, dp(22), dp(YoldaStyle.VOICE_BOTTOM_DP));
			root.addView(YoldaStyle.bottomScrim(ctx, t), YoldaStyle.bottomScrimLp(ctx));
			root.addView(search, flp);
			col.setPadding(col.getPaddingLeft(), col.getPaddingTop(), col.getPaddingRight(), dp(190));
			goBtn.setPadding(dp(18), dp(10), dp(18), dp(10));
			input.setPadding(dp(12), dp(8), dp(12), dp(8));
		} else {
			LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(-1, dp(72));
			slp.topMargin = dp(22);
			col.addView(search, slp);
		}
		attachSuggestions(ctx, input, col);

		// Ev, İş ve yakındakiler
		List<View> quick = new ArrayList<>();
		quick.add(place(ctx, R.drawable.yi_home_fill, "Ev", savedLabel("nav_home"), 0xFF60A5FA, 0xFF2563EB, "nav_home"));
		quick.add(place(ctx, R.drawable.yi_work, "İş", savedLabel("nav_work"), 0xFFA78BFA, 0xFF7C3AED, "nav_work"));
		quick.add(nearby(ctx, R.drawable.yi_fuel, "Benzinlik", "benzin istasyonu", 0xFFFBBF24, 0xFFD97706));
		quick.add(nearby(ctx, R.drawable.yi_parking, "Otopark", "otopark", 0xFF38BDF8, 0xFF0284C7));
		quick.add(nearby(ctx, R.drawable.yi_food, "Yemek", "restoran", 0xFFFB7185, 0xFFE11D48));
		quick.add(nearby(ctx, R.drawable.yi_pharmacy, "Eczane", "nöbetçi eczane", 0xFF4ADE80, 0xFF16A34A));
		quick.add(nearby(ctx, R.drawable.yi_ev, "Şarj", "elektrikli araç şarj istasyonu", 0xFF2DD4BF, 0xFF0D9488));
		quick.add(nearby(ctx, R.drawable.yi_coffee, "Kafe", "kafe", 0xFFD6A77A, 0xFF92643B));
		YoldaKit.add(col, YoldaKit.label(ctx, "Hızlı git"), 18);
		YoldaKit.add(col, new YoldaKit.AutoGrid(ctx, 96, 8, quick), 8);

		// Son gidilenler
		List<String> recent = recent();
		if (!recent.isEmpty()) {
			YoldaKit.add(col, YoldaKit.label(ctx, "Son gidilenler"), 18);
			List<View> rows = new ArrayList<>();
			for (String r : recent) rows.add(recentRow(ctx, r));
			YoldaKit.add(col, YoldaKit.list(ctx, rows), 8);
		}
		YoldaKit.add(col, YoldaKit.text(ctx, (wz ? "Waze" : "Google Haritalar")
				+ " yol tarifini başlatır; araç ekranında navigasyon açılır. Müzik ve yayın Yolda'da devam eder.", 13, false, t.muted), 16);
	}

	// ---- yazdıkça yer önerileri ----

	@Nullable
	private LinearLayout sugBox;
	private int sugSeq;
	private final Runnable[] sugPending = new Runnable[1];

	/**
	 * Arama kutusuna yazdıkça öneriler: kayıtlı ve son gidilen yerler anında, ardından OpenStreetMap (Photon)
	 * önerileri (350 ms bekleyip, en az 3 harf). Desteli görünümde arama altta: öneriler kutunun hemen üstünde.
	 */
	private void attachSuggestions(Context ctx, EditText input, LinearLayout col) {
		LinearLayout box = new LinearLayout(ctx);
		box.setOrientation(LinearLayout.VERTICAL);
		box.setPadding(dp(8), dp(8), dp(8), dp(8));
		// Opak koyu zemin ve belirgin kenar: öneriler haritanın / zeminin üstünde okunsun (önce %14 cam, okunmuyordu)
		android.graphics.drawable.GradientDrawable sbg = new android.graphics.drawable.GradientDrawable();
		sbg.setCornerRadius(dp(24));
		sbg.setColor((t.base & 0x00FFFFFF) | 0xF5000000);
		sbg.setStroke(Math.max(1, dp(1)), 0x4DFFFFFF);
		box.setBackground(sbg);
		box.setVisibility(View.GONE);
		sugBox = box;
		if (YoldaStyle.DECK) {
			box.setElevation(dp(10));
			FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM);
			flp.setMargins(dp(YoldaStyle.searchLeft(ctx)), 0, dp(22), dp(YoldaStyle.VOICE_BOTTOM_DP + YoldaStyle.VOICE_DP + 8));
			root.addView(box, flp);
		} else {
			LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
			lp.topMargin = dp(8);
			col.addView(box, col.indexOfChild((View) input.getParent()) + 1, lp);
		}
		input.addTextChangedListener(new android.text.TextWatcher() {
			@Override
			public void beforeTextChanged(CharSequence s, int st, int c, int a) {
			}

			@Override
			public void onTextChanged(CharSequence s, int st, int b, int c) {
			}

			@Override
			public void afterTextChanged(android.text.Editable e) {
				suggest(ctx, e.toString().trim());
			}
		});
	}

	private void suggest(Context ctx, String q) {
		LinearLayout box = sugBox;
		if (box == null) return;
		int seq = ++sugSeq;
		android.os.Handler h = me.aap.utils.app.App.get().getHandler();
		if (sugPending[0] != null) h.removeCallbacks(sugPending[0]);
		if (q.length() < 2) {
			box.removeAllViews();
			box.setVisibility(View.GONE);
			return;
		}
		List<YoldaPlaceSuggest.Suggestion> loc = YoldaPlaceSuggest.local(q, recent(), prefs().getString("nav_home", null),
				prefs().getString("nav_work", null));
		showSuggestions(ctx, loc, null);
		if (q.length() < 3) return;
		sugStatus(ctx, "Aranıyor…");
		double la = YoldaRadar.lat, lo = YoldaRadar.lon;
		Context app = ctx.getApplicationContext();
		sugPending[0] = () -> {
			me.aap.utils.function.CheckedSupplier<List<YoldaPlaceSuggest.Suggestion>, Throwable> job = () -> {
				List<YoldaPlaceSuggest.Suggestion> l = null;
				try {
					l = YoldaPlaceSuggest.fetch(q, la, lo);
				} catch (Throwable ex) {
					Log.d(ex, "Yer önerileri alınamadı (Photon)");
				}
				if ((l == null) || l.isEmpty()) l = geocoderSuggest(app, q, la, lo); // yedek: telefonun adres araması
				return l;
			};
			me.aap.utils.app.App.get().execute(job).onCompletion((l, err) -> h.post(() -> {
				if ((seq != sugSeq) || (sugBox == null) || !isAdded()) return; // daha yeni yazı var
				if (err != null) Log.d(err, "Yer önerileri alınamadı");
				showSuggestions(ctx, loc, l);
				if (((l == null) || l.isEmpty()) && loc.isEmpty()) sugStatus(ctx, "Sonuç yok · tam adresi yazıp ara");
			}));
		};
		h.postDelayed(sugPending[0], 350);
	}

	/** Öneri kutusunda durum satırı ("Aranıyor…", "Sonuç yok"). */
	private void sugStatus(Context ctx, String s) {
		LinearLayout box = sugBox;
		if (box == null) return;
		for (int i = box.getChildCount() - 1; i >= 0; i--) if ("sug_status".equals(box.getChildAt(i).getTag())) box.removeViewAt(i);
		TextView st = text(ctx, s, 15, false);
		st.setTextColor(me.aap.fermata.ui.view.YoldaStyle.TEXT_2);
		st.setTag("sug_status");
		st.setPadding(dp(12), dp(10), dp(12), dp(10));
		box.addView(st);
		box.setVisibility(View.VISIBLE);
	}

	/** Yedek öneriler: Android'in adres araması (Photon yanıt vermezse ya da boşsa). */
	private static List<YoldaPlaceSuggest.Suggestion> geocoderSuggest(Context ctx, String q, double la, double lo) {
		List<YoldaPlaceSuggest.Suggestion> out = new ArrayList<>();
		try {
			if (!android.location.Geocoder.isPresent()) return out;
			android.location.Geocoder g = new android.location.Geocoder(ctx, new java.util.Locale("tr", "TR"));
			@SuppressWarnings("deprecation")
			List<android.location.Address> as = YoldaPlaceSuggest.inTurkey(la, lo) || Double.isNaN(la)
					? g.getFromLocationName(q, 5, 35.7, 25.6, 42.2, 44.9) : g.getFromLocationName(q, 5);
			if (as == null) return out;
			for (android.location.Address ad : as) {
				String title = (ad.getFeatureName() != null) ? ad.getFeatureName() : ad.getAddressLine(0);
				if (title == null) continue;
				List<String> parts = new ArrayList<>();
				for (String s : new String[]{ad.getThoroughfare(), ad.getSubLocality(), ad.getLocality(), ad.getAdminArea()})
					if ((s != null) && !s.equals(title) && !parts.contains(s)) parts.add(s);
				String sub = String.join(", ", parts);
				int m = (!Double.isNaN(la) && ad.hasLatitude()) ? (int) YoldaRadarCore.dist(la, lo, ad.getLatitude(), ad.getLongitude()) : -1;
				String dest = (ad.getAddressLine(0) != null) ? ad.getAddressLine(0) : (sub.isEmpty() ? title : (title + ", " + sub));
				out.add(new YoldaPlaceSuggest.Suggestion(title, sub, dest, m));
			}
		} catch (Throwable ex) {
			Log.d(ex, "Adres araması başarısız");
		}
		return out;
	}

	private void showSuggestions(Context ctx, List<YoldaPlaceSuggest.Suggestion> loc,
															 @Nullable List<YoldaPlaceSuggest.Suggestion> net) {
		LinearLayout box = sugBox;
		if (box == null) return;
		box.removeAllViews();
		List<YoldaPlaceSuggest.Suggestion> all = new ArrayList<>(loc);
		if (net != null) for (YoldaPlaceSuggest.Suggestion s : net) {
			if (all.size() >= (YoldaStyle.DECK ? 5 : 7)) break;
			all.add(s);
		}
		for (YoldaPlaceSuggest.Suggestion s : all) box.addView(suggestionRow(ctx, s));
		box.setVisibility(all.isEmpty() ? View.GONE : View.VISIBLE);
	}

	private View suggestionRow(Context ctx, YoldaPlaceSuggest.Suggestion s) {
		LinearLayout r = new LinearLayout(ctx);
		r.setOrientation(LinearLayout.HORIZONTAL);
		r.setGravity(Gravity.CENTER_VERTICAL);
		r.setMinimumHeight(dp(56));
		r.setPadding(dp(12), dp(6), dp(12), dp(6));
		r.setClickable(true);
		r.setContentDescription(s.title() + (s.sub().isEmpty() ? "" : (", " + s.sub())));
		int ic = "Son gidilen".equals(s.sub()) ? R.drawable.yi_history
				: ("Ev".equals(s.title()) ? R.drawable.yi_home_fill : ("İş".equals(s.title()) ? R.drawable.yi_work : R.drawable.yi_nav));
		r.addView(icon(ctx, ic, 0xC7FFFFFF), sq(24));
		LinearLayout tx = new LinearLayout(ctx);
		tx.setOrientation(LinearLayout.VERTICAL);
		tx.setPadding(dp(14), 0, dp(8), 0);
		TextView n = text(ctx, s.title(), 17, true);
		n.setSingleLine(true);
		n.setEllipsize(android.text.TextUtils.TruncateAt.END);
		tx.addView(n);
		if (!s.sub().isEmpty()) {
			TextView sb = text(ctx, s.sub(), 13, false);
			sb.setTextColor(me.aap.fermata.ui.view.YoldaStyle.TEXT_2);
			sb.setSingleLine(true);
			sb.setEllipsize(android.text.TextUtils.TruncateAt.END);
			tx.addView(sb);
		}
		r.addView(tx, new LinearLayout.LayoutParams(0, -2, 1f));
		String d = YoldaPlaceSuggest.distance(s.meters());
		if (!d.isEmpty()) {
			TextView dv = text(ctx, d, 14, true);
			dv.setTextColor(me.aap.fermata.ui.view.YoldaStyle.TEXT_2);
			r.addView(dv);
		}
		r.setOnClickListener(v -> {
			if (sugBox != null) sugBox.setVisibility(View.GONE);
			navigate(ctx, s.dest(), true);
		});
		return r;
	}

	// ---- parçalar ----

	private View place(Context ctx, @DrawableRes int ic, String title, String sub, int c1, int c2, String key) {
		View card = card(ctx, ic, title, sub, c1, c2, v -> {
			String addr = prefs().getString(key, null);
			if (addr == null) setPlace(ctx, key, title);
			else navigate(ctx, addr, false);
		});
		card.setOnLongClickListener(v -> {
			setPlace(ctx, key, title);
			return true;
		});
		return card;
	}

	private void setPlace(Context ctx, String key, String title) {
		UiUtils.queryText(ctx, R.string.yolda_nav_dest, R.drawable.yi_nav).onSuccess(addr -> {
			if (addr == null || addr.trim().isEmpty()) return;
			prefs().edit().putString(key, addr.trim()).apply();
			UiUtils.showInfo(ctx, title + " kaydedildi: " + addr.trim());
			render();
		});
	}

	private String savedLabel(String key) {
		String s = prefs().getString(key, null);
		return (s == null) ? "Adres kaydet" : s;
	}

	private View nearby(Context ctx, @DrawableRes int ic, String title, String query, int c1, int c2) {
		return card(ctx, ic, title, "Yakındakiler", c1, c2, v -> showNearby(ctx, query));
	}

	@SuppressLint("ClickableViewAccessibility")
	private View card(Context ctx, @DrawableRes int ic, String title, String sub, int c1, int c2,
										View.OnClickListener click) {
		LinearLayout c = YoldaKit.card(ctx, 10, 20);
		c.setGravity(Gravity.CENTER_HORIZONTAL);
		c.setClickable(true);
		c.setFocusable(true);
		c.setContentDescription(title + ", " + sub);
		c.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			click.onClick(v);
		});
		c.setOnTouchListener((v, e) -> {
			int act = e.getActionMasked();
			if (act == MotionEvent.ACTION_DOWN) v.animate().scaleX(0.96f).scaleY(0.96f).setDuration(90).start();
			else if (act == MotionEvent.ACTION_UP || act == MotionEvent.ACTION_CANCEL)
				v.animate().scaleX(1f).scaleY(1f).setDuration(160).start();
			return false;
		});
		FrameLayout ib = new FrameLayout(ctx);
		ib.setBackground(YoldaStyle.appIcon(ctx, c1, c2, 16));
		ib.addView(icon(ctx, ic, 0xFFFFFFFF), new FrameLayout.LayoutParams(dp(28), dp(28), Gravity.CENTER));
		c.addView(ib, sq(52));
		TextView tt = YoldaKit.one(ctx, title, 15, true, t.ink);
		tt.setGravity(Gravity.CENTER);
		LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-1, -2);
		tp.topMargin = dp(8);
		c.addView(tt, tp);
		TextView st = YoldaKit.one(ctx, sub, 11, false, t.muted);
		st.setGravity(Gravity.CENTER);
		LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
		sp.topMargin = dp(2);
		c.addView(st, sp);
		return c;
	}

	private View recentRow(Context ctx, String dest) {
		return YoldaKit.row(ctx, R.drawable.yi_history, 0xFF94A3B8, dest, null,
				YoldaKit.round(ctx, R.drawable.yi_nav, "Yol tarifi: " + dest, YoldaKit.Kind.GHOST, 44, v -> navigate(ctx, dest, true)),
				v -> navigate(ctx, dest, true));
	}

	private View choice(Context ctx, String label, boolean on, View.OnClickListener click) {
		TextView c = text(ctx, label, 15, true);
		c.setSingleLine(true);
		c.setPadding(dp(18), dp(11), dp(18), dp(11));
		c.setBackground(on ? YoldaStyle.accentFill(ctx, 999) : YoldaStyle.glass(ctx, t, 999)); // tasarım: seçili açık dolgu
		if (on) {
			c.setTextColor(YoldaStyle.ON_ACCENT);
			c.setShadowLayer(0, 0, 0, 0);
		}
		c.setClickable(true);
		c.setOnClickListener(click);
		return c;
	}

	// ---- işler ----

	/** Yol tarifini başlat. */
	private void navigate(Context ctx, String dest, boolean remember) {
		String d = (dest == null) ? "" : dest.trim();
		if (d.isEmpty()) {
			UiUtils.showInfo(ctx, "Önce nereye gideceğini yaz");
			return;
		}
		if (remember) remember(d);
		Intent i = waze()
				? new Intent(Intent.ACTION_VIEW, Uri.parse("https://waze.com/ul?q=" + Uri.encode(d) + "&navigate=yes")).setPackage(WAZE)
				: new Intent(Intent.ACTION_VIEW, Uri.parse("google.navigation:q=" + Uri.encode(d))).setPackage(MAPS);
		if (!start(ctx, i)) {
			// Seçili uygulama yoksa telefondaki herhangi bir harita uygulaması
			start(ctx, new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=" + Uri.encode(d))));
		}
	}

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
				: new Intent(Intent.ACTION_VIEW, Uri.parse("google.navigation:q=" + Uri.encode(d))).setPackage(MAPS);
		if (launch(ctx, i)) return true;
		return launch(ctx, new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=" + Uri.encode(d))));
	}

	/** Kayıtlı Ev / İş adresi ("nav_home" / "nav_work"); yoksa null. */
	@Nullable
	static String savedPlace(Context ctx, String key) {
		String v = ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(key, null);
		return ((v == null) || v.trim().isEmpty()) ? null : v;
	}

	/** Yakındakileri haritada göster (en yakını seçmek kullanıcıda). */
	private void showNearby(Context ctx, String query) {
		Intent i = waze()
				? new Intent(Intent.ACTION_VIEW, Uri.parse("https://waze.com/ul?q=" + Uri.encode(query))).setPackage(WAZE)
				: new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=" + Uri.encode(query))).setPackage(MAPS);
		if (!start(ctx, i)) start(ctx, new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=" + Uri.encode(query))));
	}

	private boolean start(Context ctx, Intent i) {
		return launch(ctx, i);
	}

	/**
	 * Araçtaysa yol tarifini Android Auto'nun kendi harita uygulamasında açar (telefonda açmaya çalışmak
	 * araçta bir şey göstermiyordu: uygulama telefonda arka planda, Android engelliyor). Telefonda olağan yol.
	 */
	static boolean launch(Context ctx, Intent i) {
		try {
			MainActivityDelegate a = MainActivityDelegate.get(ctx);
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
		return l;
	}

	private List<String> recent() {
		List<String> l = new ArrayList<>();
		try {
			JSONArray a = new JSONArray(prefs().getString("nav_recent", "[]"));
			for (int i = 0; i < a.length(); i++) l.add(a.getString(i));
		} catch (Exception ignore) {
		}
		return l;
	}

	private void remember(String d) {
		List<String> l = recent();
		l.remove(d);
		l.add(0, d);
		JSONArray a = new JSONArray();
		for (int i = 0; i < l.size() && i < 6; i++) a.put(l.get(i));
		prefs().edit().putString("nav_recent", a.toString()).apply();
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
		}
		if ((dest == null) || dest.isEmpty()) {
			a.showFragment(R.id.yolda_nav_fragment);
			UiUtils.showInfo(ctx, "Önce Navigasyon ekranında Ev/İş adresini kaydet");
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
		String d = (which == null) ? dest : p.getString("nav_" + which, null);
		if ((d == null) || d.trim().isEmpty()) {
			a.showFragment(R.id.yolda_nav_fragment);
			return null;
		}
		if (a.isCarActivityNotMirror() && !inAppMap(ctx) && carNav(a, d)) return d;
		navigateTo(ctx, d, which == null);
		return d;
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
		if (has) YoldaMapsNav.onDestination(dest.trim()); // varış kartında hedefin adı
		if (has) YoldaRouteRadars.onDestination(ctx, dest.trim()); // rotanın resmi radarları (İçişleri Bakanlığı)
		if (has) YoldaRouteWeather.onDestination(ctx, dest.trim()); // rota boyunca hava
		Uri geo = Uri.parse(has ? ("geo:0,0?q=" + Uri.encode(dest.trim())) : "geo:0,0");
		List<Intent> tries = new ArrayList<>();
		tries.add(new Intent("androidx.car.app.action.NAVIGATE", geo));
		if (has) {
			tries.add(waze ? new Intent(Intent.ACTION_VIEW, Uri.parse("https://waze.com/ul?q=" + Uri.encode(dest.trim())
					+ "&navigate=yes")).setPackage(WAZE)
					: new Intent(Intent.ACTION_VIEW, Uri.parse("google.navigation:q=" + Uri.encode(dest.trim()))).setPackage(MAPS));
		}
		tries.add(new Intent(Intent.ACTION_VIEW, geo).setPackage(pkg));
		tries.add(new Intent(Intent.ACTION_VIEW, geo));
		// Hedef varsa rota telefondaki harita uygulamasında başlatılır: telefonda navigasyon başlayınca Android Auto
		// onu araç ekranında kendiliğinden gösterir (araç ekranından başka uygulama açmak bazı araçlarda sessizce
		// hiçbir şey yapmıyordu). Arkadan uygulama açmak "diğer uygulamaların üzerinde gösterme" izniyle mümkün.
		if (has) {
			try {
				Intent nav = (waze ? new Intent(Intent.ACTION_VIEW, Uri.parse("https://waze.com/ul?q=" + Uri.encode(dest.trim())
						+ "&navigate=yes")) : new Intent(Intent.ACTION_VIEW, Uri.parse("google.navigation:q=" + Uri.encode(dest.trim()))))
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
				: new Intent(Intent.ACTION_VIEW, Uri.parse("google.navigation:q=" + Uri.encode(d))).setPackage(MAPS);
		if (!startStatic(ctx, i)) startStatic(ctx, new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=" + Uri.encode(d))));
	}

	private static boolean startStatic(Context ctx, Intent i) {
		return launch(ctx, i);
	}

	// ---- yardımcılar ----

	private ImageView icon(Context ctx, @DrawableRes int res, int tint) {
		ImageView iv = new ImageView(ctx);
		iv.setImageResource(res);
		iv.setImageTintList(ColorStateList.valueOf(tint));
		return iv;
	}

	private TextView text(Context ctx, String s, float size, boolean bold) {
		TextView tv = new TextView(ctx);
		tv.setText(s);
		tv.setTextSize(me.aap.fermata.ui.view.YoldaStyle.type(size) * me.aap.fermata.ui.view.YoldaStyle.textScale(ctx)); // araçta küçük
		tv.setTextColor(0xFFFFFFFF);
		tv.setTypeface(bold ? Typeface.create("sans-serif-medium", Typeface.NORMAL) : Typeface.DEFAULT);
		if (bold && size >= 28) tv.setLetterSpacing(-0.02f);
		tv.setShadowLayer(dp(6), 0, dp(1), 0x40000000);
		return tv;
	}

	private LinearLayout.LayoutParams sq(int v) {
		return new LinearLayout.LayoutParams(dp(v), dp(v));
	}

	private int dp(int v) {
		return Math.round(v * requireContext().getResources().getDisplayMetrics().density);
	}
}
