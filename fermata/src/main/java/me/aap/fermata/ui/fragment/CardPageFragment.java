package me.aap.fermata.ui.fragment;

import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.function.Function;

import me.aap.fermata.R;
import me.aap.fermata.media.lib.MediaLib;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.view.YoldaGlass;
import me.aap.fermata.ui.view.YoldaKit;
import me.aap.fermata.ui.view.YoldaLive;
import me.aap.fermata.ui.view.YoldaScene;
import me.aap.fermata.ui.view.YoldaStyle;
import me.aap.utils.app.App;
import me.aap.utils.function.CheckedSupplier;

/**
 * Kartların iç sayfası (kullanıcı isteği 27 Ara: "popup gibi gelen kartlar var, onları da sayfa gibi yapalım"): Spor, Son
 * depremler, Araç bakımı, Hızlı mesaj, Podcast, Favoriler, Medya ve Takvim. Hangisi açılacağı {@link #mode}; ötekiler
 * gibi sol sütunun yanında durur, Geri bir önceki ekrana döner.
 */
public class CardPageFragment extends MainActivityFragment {
	/** Bu sayfada açılan kartlar. */
	static final List<String> MODES = List.of(YoldaDeck.SPORTS, YoldaDeck.QUAKE, YoldaDeck.CARCARE, YoldaDeck.QUICKMSG,
			YoldaDeck.PODCAST, YoldaDeck.FAVS, YoldaDeck.MEDIA, YoldaDeck.CALENDAR);
	/** Açılacak kart (sayfa açılmadan önce yazılır). */
	public static volatile String mode = YoldaDeck.SPORTS;
	@Nullable
	private static java.lang.ref.WeakReference<CardPageFragment> live;

	private FrameLayout root;
	private YoldaStyle.Theme t;
	private String drawn = "";
	private boolean loading, editing, queued;
	private long askedAt;
	private String askedFor = "";
	// deprem
	private double minMag;
	// bakım
	@Nullable
	private String careKey;
	private Calendar careDate;
	// podcast
	@Nullable
	private YoldaPodcast.Show show;
	private List<YoldaPodcast.Episode> episodes = new ArrayList<>();
	@Nullable
	private List<YoldaPodcast.Show> found;
	private String query = "", failed = "";
	// medya
	private boolean photos;
	@Nullable
	private String folder;
	/** Tam ekran bakılan fotoğraf (null: ızgara). */
	@Nullable
	private YoldaMedia.Item photo;
	private boolean bare;
	private int photoSeq;
	// takvim
	private List<YoldaCalendar.Event> events = new ArrayList<>();

	/** Kartın sayfasını açar. */
	public static void open(MainActivityDelegate a, String type) {
		boolean same = type.equals(mode);
		mode = type;
		if (a.showFragment(R.id.yolda_card_fragment) instanceof CardPageFragment p) {
			if (!same) p.reset();
			if (!type.equals(p.drawn)) {
				p.top();
				p.enter();
			}
		}
	}

	static void openEdit(MainActivityDelegate a, String type) {
		open(a, type);
		CardPageFragment p = (live == null) ? null : live.get();
		if ((p == null) || !p.isAdded() || p.isHidden()) return;
		p.editing = true;
		p.render();
	}

	/** Araç bakımında bir kalemin tarihi: sayfa o satırın düzenleyicisi açık gelir. */
	static void openCare(MainActivityDelegate a, String key) {
		open(a, YoldaDeck.CARCARE);
		CardPageFragment p = (live == null) ? null : live.get();
		if ((p == null) || !p.isAdded() || p.isHidden()) return;
		p.careKey = key;
		p.careDate = Calendar.getInstance();
		long due = YoldaCarCare.due(p.requireContext(), key);
		if (due >= 0) p.careDate.setTimeInMillis(due);
		p.render();
	}

	/** Fotoğraf uygulamanın içinde açılır (galeri uygulamasına gidilmez); Geri ızgaraya döner. */
	static void openPhoto(MainActivityDelegate a, YoldaMedia.Item it) {
		open(a, YoldaDeck.MEDIA);
		CardPageFragment p = (live == null) ? null : live.get();
		if ((p == null) || !p.isAdded() || p.isHidden()) return;
		p.photos = true;
		p.photo = it;
		p.bare = false;
		p.render();
	}

	/** Kartın verisi değişti (ekleme, silme, izin, yeni sonuç): sayfa açıksa yerinde yenilenir. */
	static void changed(String type) {
		CardPageFragment p = (live == null) ? null : live.get();
		if ((p == null) || !type.equals(mode) || (p.root == null) || !p.isAdded() || p.isHidden() || p.queued) return;
		p.queued = true;
		p.root.post(() -> {
			p.queued = false;
			if (p.isAdded() && !p.isHidden()) p.render();
		});
	}

	@Override
	public int getFragmentId() {
		return R.id.yolda_card_fragment;
	}

	@Override
	public CharSequence getTitle() {
		return title(mode);
	}

	static String title(String m) {
		return switch (m) {
			case YoldaDeck.QUAKE -> "Son depremler";
			case YoldaDeck.CARCARE -> "Araç bakımı";
			case YoldaDeck.QUICKMSG -> "Hızlı mesaj";
			case YoldaDeck.PODCAST -> "Podcast";
			case YoldaDeck.FAVS -> "Favoriler";
			case YoldaDeck.MEDIA -> "Medya";
			case YoldaDeck.CALENDAR -> "Takvim";
			default -> "Süper Lig";
		};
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
	public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
		root = new FrameLayout(requireContext());
		live = new java.lang.ref.WeakReference<>(this);
		enter();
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
	public void onConfigurationChanged(@NonNull android.content.res.Configuration c) {
		super.onConfigurationChanged(c);
		if (root != null) root.post(this::render);
	}

	@Override
	public void onHiddenChanged(boolean hidden) {
		super.onHiddenChanged(hidden);
		if (!hidden) {
			live = new java.lang.ref.WeakReference<>(this);
			enter();
			return;
		}
		YoldaDeckFragment d = deck();
		if (d != null) d.closeSheet(root); // sayfanın üstünde açık kalan yazı kutusu / liste de kapansın
		drawn = "";
		reset();
	}

	@Override
	public boolean onBackPressed() {
		YoldaDeckFragment d = deck();
		if ((d != null) && d.closeSheet(root)) return true;
		if (photo != null) {
			photo = null;
			render();
			return true;
		}
		if (editing || (careKey != null) || (show != null) || (found != null)) { // önce sayfanın kendi içinde geri
			if (show != null) show = null; // aramadan açıldıysa sonuçlara döner
			else reset();
			top();
			render();
			return true;
		}
		return super.onBackPressed();
	}

	/** Alt görünümler kapanır: sayfa hep baştan açılsın. */
	private void reset() {
		editing = false;
		careKey = null;
		show = null;
		found = null;
		query = failed = "";
		folder = null;
		photo = null;
	}

	/** Bölüm değişince sayfa baştan başlar (aynı yerde yeniden çizimde kaydırma korunur). */
	private void top() {
		if (root != null) root.setTag(R.id.yolda_scroll, 0);
	}

	@Nullable
	private YoldaDeckFragment deck() {
		try {
			return YoldaDeckFragment.of(getActivityDelegate());
		} catch (Throwable ex) {
			return null;
		}
	}

	/** Ana sayfanın yazı kutusu ve ekleme listeleri bu sayfanın üstünde açılır. */
	private void sheet(Consumer<YoldaDeckFragment> use) {
		YoldaDeckFragment d = deck();
		if (d == null) { // görünüm değişince gizli sayfalar bırakılıyor: ana sayfa arkada yeniden kurulsun
			MainActivityDelegate a = getActivityDelegate();
			a.showFragment(R.id.home_fragment);
			a.showFragment(R.id.yolda_card_fragment);
			d = deck();
		}
		if (d != null) d.sheetOn(root, use);
	}

	/** Sayfa açıldı: önce bellekteki veri, sonra arka planda yenisi. */
	private void enter() {
		if ((root == null) || !isAdded()) return;
		load(false);
		render();
	}

	private void load(boolean force) {
		Context app = requireContext().getApplicationContext();
		String m = mode;
		long now = android.os.SystemClock.elapsedRealtime();
		if (loading || (!force && m.equals(askedFor) && (now - askedAt < 60_000L))) return;
		if (YoldaDeck.QUAKE.equals(m)) {
			askedAt = now;
			askedFor = m;
			YoldaQuake.refresh(app, () -> changed(YoldaDeck.QUAKE));
			return;
		}
		Runnable job;
		if (YoldaDeck.SPORTS.equals(m)) job = () -> YoldaSports.matches(app, true);
		else if (YoldaDeck.CALENDAR.equals(m) && YoldaCalendar.hasPermission(app)) job = () -> {
			events = YoldaCalendar.upcoming(app, 8 * 24, 60);
		};
		else return;
		askedAt = now;
		askedFor = m;
		loading = true;
		CheckedSupplier<Boolean, Throwable> s = () -> {
			job.run();
			return true;
		};
		App.get().execute(s).onCompletion((r, err) -> App.get().getHandler().post(() -> {
			loading = false;
			if (!isAdded() || isHidden()) return;
			if (!m.equals(mode)) load(false); // bu arada başka kart açıldı
			render();
		}));
	}

	private void render() {
		if ((root == null) || !isAdded()) return;
		Context ctx = requireContext();
		t = YoldaStyle.current(ctx);
		YoldaDeckFragment d = deck();
		View keep = (d == null) ? null : d.sheetView(root); // açık yazı kutusu yenilemede kapanmasın
		root.removeAllViews();
		drawn = mode;
		if (YoldaDeck.MEDIA.equals(mode) && (photo != null)) {
			viewer(ctx, photo);
			return;
		}
		LinearLayout col = YoldaKit.page(root, ctx);
		switch (mode) {
			case YoldaDeck.QUAKE -> quakes(ctx, col);
			case YoldaDeck.CARCARE -> care(ctx, col);
			case YoldaDeck.QUICKMSG -> messages(ctx, col);
			case YoldaDeck.PODCAST -> podcasts(ctx, col);
			case YoldaDeck.FAVS -> favourites(ctx, col);
			case YoldaDeck.MEDIA -> media(ctx, col);
			case YoldaDeck.CALENDAR -> calendar(ctx, col);
			default -> sports(ctx, col);
		}
		if (keep != null) root.addView(keep, new FrameLayout.LayoutParams(-1, -1));
	}

	// ---- ortak parçalar ----

	/** Sayfanın öne çıkan kutusu: kartının rengi ve canlı göstergesiyle. */
	private LinearLayout hero(Context ctx, LinearLayout col, String label, CharSequence big, String l1, @Nullable String l2, int c2) {
		LinearLayout h = YoldaKit.card(ctx, 18, 22);
		h.addView(YoldaKit.one(ctx, label, 15, false, 0xE6FFFFFF), new LinearLayout.LayoutParams(-1, -2));
		TextView b = YoldaKit.one(ctx, big, 46, true, 0xFFFFFFFF);
		b.setIncludeFontPadding(false);
		b.setLetterSpacing(-0.02f);
		LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1, YoldaKit.dp(ctx, 58));
		b.setGravity(Gravity.CENTER_VERTICAL);
		h.addView(b, bp);
		TextView a = YoldaKit.text(ctx, l1, 18, true, 0xFFFFFFFF);
		a.setMaxLines(2);
		a.setEllipsize(TextUtils.TruncateAt.END);
		h.addView(a, new LinearLayout.LayoutParams(-1, -2));
		if ((l2 != null) && !l2.isEmpty()) {
			TextView s = YoldaKit.text(ctx, l2, 15, c2 != 0, (c2 != 0) ? c2 : 0xCCFFFFFF);
			s.setMaxLines(2);
			s.setEllipsize(TextUtils.TruncateAt.END);
			LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
			sp.topMargin = YoldaKit.dp(ctx, 3);
			h.addView(s, sp);
		}
		h.setContentDescription(label + ", " + big + ", " + l1 + ((l2 == null) ? "" : (", " + l2)));
		YoldaScene s = YoldaKit.scene(h, mode);
		YoldaLive.Data d = YoldaDeck.PODCAST.equals(mode) ? null : YoldaLiveData.of(ctx, mode, null, null, null, "");
		if ((s != null) && (d != null)) s.live(ctx, d, 0xFFFFFFFF);
		YoldaKit.add(col, h);
		return h;
	}

	/** Satırın sağındaki kısa değer. */
	private static TextView value(Context ctx, String s, int color) {
		TextView v = YoldaKit.one(ctx, s, 16, true, color);
		v.setGravity(Gravity.CENTER_VERTICAL | Gravity.END);
		return v;
	}

	private void empty(Context ctx, LinearLayout col, String text, @Nullable View action) {
		YoldaKit.add(col, YoldaKit.emptyScene(ctx, mode, text, action));
	}

	private void art(ImageView img, @Nullable ImageView ph, @Nullable String url) {
		if ((url == null) || url.isEmpty()) return;
		try {
			getActivityDelegate().getLib().getBitmap(url, true, true).main().onSuccess(b -> {
				if (b == null) return;
				img.setImageBitmap(b);
				if (ph != null) ph.setVisibility(View.INVISIBLE);
			});
		} catch (Throwable ignore) { // resim gelmezse simge kalır
		}
	}

	/** Resimli kutu: üstte kapak / logo, altta ad ve tür. */
	private View tile(Context ctx, String name, String sub, @Nullable String url, @Nullable String item, @DrawableRes int icon,
										boolean logo, Runnable click) {
		LinearLayout l = YoldaKit.vbox(ctx);
		l.setPadding(0, 0, 0, YoldaKit.dp(ctx, 4));
		FrameLayout f = new FrameLayout(ctx);
		GradientDrawable g = new GradientDrawable();
		g.setCornerRadius(YoldaKit.dp(ctx, 18));
		boolean plate = logo && (((url != null) && !url.isEmpty()) || (item != null));
		g.setColor(plate ? 0xF2FFFFFF : 0x24FFFFFF);
		f.setBackground(g);
		f.setClipToOutline(true);
		ImageView ph = new ImageView(ctx);
		ph.setImageResource(icon);
		ph.setImageTintList(android.content.res.ColorStateList.valueOf(plate ? 0x55000000 : 0xE6FFFFFF));
		f.addView(ph, new FrameLayout.LayoutParams(YoldaKit.dp(ctx, 36), YoldaKit.dp(ctx, 36), Gravity.CENTER));
		ImageView img = new ImageView(ctx);
		img.setScaleType(logo ? ImageView.ScaleType.FIT_CENTER : ImageView.ScaleType.CENTER_CROP);
		int p = logo ? YoldaKit.dp(ctx, 12) : 0;
		img.setPadding(p, p, p, p);
		f.addView(img, new FrameLayout.LayoutParams(-1, -1));
		if (item != null) {
			getActivityDelegate().getLib().getItem(item).main().onSuccess(i -> {
				if (i != null) i.getIconUri().main().onSuccess(u -> art(img, ph, (u == null) ? null : u.toString()));
			});
		} else art(img, ph, url);
		l.addView(f, new LinearLayout.LayoutParams(-1, YoldaKit.dp(ctx, logo ? 92 : 124)));
		TextView n = YoldaKit.one(ctx, name, 15, true, t.ink);
		LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(-1, -2);
		np.topMargin = YoldaKit.dp(ctx, 8);
		l.addView(n, np);
		if (!sub.isEmpty()) l.addView(YoldaKit.one(ctx, sub, 13, false, t.muted), new LinearLayout.LayoutParams(-1, -2));
		l.setClickable(true);
		l.setFocusable(true);
		l.setContentDescription(name + (sub.isEmpty() ? "" : (", " + sub)));
		l.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			click.run();
		});
		return l;
	}

	/** Bir satıra kaç kutu sığar: sayfanın gerçek eninden. */
	private int cols(Context ctx, int minDp) {
		float d = ctx.getResources().getDisplayMetrics().density;
		int w = (root.getWidth() > 0) ? Math.round(root.getWidth() / d) : YoldaStyle.widthDp(ctx);
		return Math.max(2, Math.min(6, (w - 2 * YoldaStyle.side(ctx)) / minDp));
	}

	/** Düzenleme listesi: ▲ ▼ ile sırala, ✕ ile kaldır, (varsa) ada dokunup değiştir. */
	private <T> void editList(Context ctx, LinearLayout col, List<T> work, Function<T, String> name, Consumer<List<T>> save,
														@Nullable Consumer<T> rename) {
		YoldaKit.add(col, YoldaKit.note(ctx, R.drawable.yi_edit, YoldaKit.accent(ctx),
				"▲ ▼ sırayı değiştirir, ✕ kaldırır" + ((rename != null) ? "; ada dokununca adı değişir." : ".")));
		List<View> rows = new ArrayList<>();
		for (int i = 0; i < work.size(); i++) {
			int k = i;
			T it = work.get(i);
			String n = name.apply(it);
			LinearLayout b = YoldaKit.hbox(ctx);
			ImageView up = YoldaKit.round(ctx, R.drawable.yi_up, "Yukarı: " + n, YoldaKit.Kind.GHOST, 48, v -> move(work, k, -1, save));
			ImageView dn = YoldaKit.round(ctx, R.drawable.yi_down, "Aşağı: " + n, YoldaKit.Kind.GHOST, 48, v -> move(work, k, 1, save));
			up.setAlpha((i == 0) ? 0.3f : 1f);
			dn.setAlpha((i == work.size() - 1) ? 0.3f : 1f);
			ImageView x = YoldaKit.round(ctx, R.drawable.yi_close, "Kaldır: " + n, YoldaKit.Kind.GHOST, 48, v -> {
				work.remove(k);
				save.accept(work);
				if (work.isEmpty()) editing = false;
				render();
			});
			for (ImageView v : new ImageView[]{up, dn, x}) {
				LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(YoldaKit.dp(ctx, 48), YoldaKit.dp(ctx, 48));
				if (b.getChildCount() > 0) lp.leftMargin = YoldaKit.dp(ctx, 6);
				b.addView(v, lp);
			}
			rows.add(YoldaKit.row(ctx, 0, 0, n, null, b, (rename == null) ? null : v -> rename.accept(it)));
		}
		YoldaKit.add(col, YoldaKit.list(ctx, rows));
	}

	private <T> void move(List<T> work, int i, int dir, Consumer<List<T>> save) {
		int to = i + dir;
		if ((to < 0) || (to >= work.size())) return;
		work.add(to, work.remove(i));
		save.accept(work);
		render();
	}

	private View editButton(Context ctx, String desc) {
		return editing ? YoldaKit.round(ctx, R.drawable.yi_check, "Bitti", YoldaKit.Kind.ACCENT, 52, v -> {
			editing = false;
			top();
			render();
		}) : YoldaKit.round(ctx, R.drawable.yi_edit, desc, YoldaKit.Kind.GHOST, 52, v -> {
			editing = true;
			top();
			render();
		});
	}

	// ---- spor ----

	private void sports(Context ctx, LinearLayout col) {
		List<YoldaSports.Match>[] ms = YoldaSports.matches(ctx, false);
		String team = YoldaSports.team(ctx);
		col.addView(YoldaKit.header(ctx, "Süper Lig", loading ? "Yenileniyor…" : "Sonuçlar ve fikstür · satıra dokun: sesli oku",
				YoldaKit.round(ctx, R.drawable.yi_refresh, "Yenile", YoldaKit.Kind.GHOST, 52, v -> refresh())));
		if (ms[0].isEmpty() && ms[1].isEmpty()) {
			empty(ctx, col, loading ? "Sonuçlar alınıyor…" : "Sonuçlar şu an alınamadı. İnternet gelince yeniden dene.",
					loading ? null : YoldaKit.pill(ctx, "Yeniden dene", YoldaKit.Kind.PRIMARY, R.drawable.yi_refresh, v -> refresh()));
			return;
		}
		// takım seçimi yazmadan: ligdeki takımlar
		TreeSet<String> all = new TreeSet<>(java.text.Collator.getInstance(new Locale("tr")));
		for (List<YoldaSports.Match> l : ms) for (YoldaSports.Match m : l) {
			all.add(m.home());
			all.add(m.away());
		}
		List<String> names = new ArrayList<>(all);
		String mine = null;
		if (team != null) for (String n : names) if (new YoldaSports.Match(n, "", -1, -1, "", "").has(team)) mine = n;
		if (mine != null) { // seçili takım hep görünsün
			names.remove(mine);
			names.add(0, mine);
		} else if (team != null) names.add(0, team);
		names.add(0, "Hepsi");
		YoldaKit.add(col, YoldaKit.chips(ctx, names.toArray(new String[0]), (team == null) ? 0 : 1, i -> {
			YoldaSports.setTeam(ctx, (i == 0) ? null : names.get(i));
			tell(YoldaDeck.SPORTS);
			top();
			render();
		}));
		LinearLayout[] cs = YoldaKit.columns(col, 1, 1.15f);
		boolean played = !ms[0].isEmpty();
		YoldaSports.Match m = played ? ms[0].get(0) : ms[1].get(0);
		String day = m.date().isEmpty() ? "" : (" · " + YoldaSports.Match.day(m.date()));
		hero(ctx, cs[0], (played ? "Son maç" : "Sıradaki maç") + day, played ? (m.hs() + " – " + m.as()) : m.time().isEmpty() ? "–" : m.time(),
				m.home() + " – " + m.away(), result(m, team), resultColor(m, team));
		YoldaSports.Match nx = played ? nextOf(ms[1], team) : null;
		if (nx != null) {
			YoldaKit.add(cs[0], YoldaKit.list(ctx, YoldaKit.row(ctx, R.drawable.yi_clock, YoldaKit.accent(ctx),
					nx.home() + " – " + nx.away(), "Sıradaki · " + when(nx), null, v -> YoldaSpeak.sayAlways(ctx, nx.line()))));
		}
		YoldaKit.add(cs[0], YoldaKit.actions(ctx, YoldaKit.pill(ctx, "Sonuçları oku", YoldaKit.Kind.PRIMARY, R.drawable.yi_volume, v -> {
			if (YoldaSpeak.isSpeaking()) {
				YoldaSpeak.stop();
				return;
			}
			StringBuilder b = new StringBuilder();
			for (int i = 0; i < Math.min(5, ms[0].size()); i++) b.append((i > 0) ? ". " : "").append(ms[0].get(i).line());
			YoldaSpeak.sayAlways(ctx, (b.length() == 0) ? m.line() : b.toString());
		})));
		matches(ctx, cs[1], "Sıradaki maçlar", ms[1], team);
		matches(ctx, cs[1], "Sonuçlar", ms[0], team);
	}

	private void refresh() {
		load(true);
		render();
	}

	/** Ana sayfadaki kart da yenilensin. */
	private void tell(String type) {
		YoldaDeckFragment d = deck();
		if (d != null) d.cardChanged(type);
	}

	private static String when(YoldaSports.Match m) {
		return YoldaSports.Match.day(m.date()) + (m.time().isEmpty() ? "" : (" " + m.time()));
	}

	@Nullable
	private static YoldaSports.Match nextOf(List<YoldaSports.Match> l, @Nullable String team) {
		if (team != null) for (YoldaSports.Match m : l) if (m.has(team)) return m;
		return l.isEmpty() ? null : l.get(0);
	}

	/** Tutulan takım için sonuç: 1 galibiyet, 0 beraberlik, -1 yenilgi; takımın maçı değilse null. */
	@Nullable
	static Integer outcome(YoldaSports.Match m, @Nullable String team) {
		if ((team == null) || !m.played() || !m.has(team)) return null;
		boolean home = new YoldaSports.Match(m.home(), "", -1, -1, "", "").has(team);
		return Integer.signum(home ? (m.hs() - m.as()) : (m.as() - m.hs()));
	}

	@Nullable
	private static String result(YoldaSports.Match m, @Nullable String team) {
		Integer o = outcome(m, team);
		return (o == null) ? null : (o > 0) ? "Galibiyet" : (o < 0) ? "Yenilgi" : "Beraberlik";
	}

	private static int resultColor(YoldaSports.Match m, @Nullable String team) {
		Integer o = outcome(m, team);
		return (o == null) ? 0 : (o > 0) ? YoldaKit.GOOD : (o < 0) ? YoldaKit.BAD : YoldaKit.WARN;
	}

	private void matches(Context ctx, LinearLayout col, String title, List<YoldaSports.Match> l, @Nullable String team) {
		if (l.isEmpty()) return;
		YoldaKit.add(col, YoldaKit.label(ctx, title), (col.getChildCount() == 0) ? 0 : 18);
		List<View> rows = new ArrayList<>();
		for (YoldaSports.Match m : l) {
			boolean own = (team != null) && m.has(team);
			int rc = resultColor(m, team);
			rows.add(YoldaKit.row(ctx, own ? R.drawable.yi_star : R.drawable.yi_star_border, own ? YoldaKit.WARN : t.muted,
					m.home() + " – " + m.away(), m.played() ? YoldaSports.Match.day(m.date()) : null,
					value(ctx, m.played() ? (m.hs() + " – " + m.as()) : when(m), (rc != 0) ? rc : t.ink),
					v -> YoldaSpeak.sayAlways(ctx, m.line())));
		}
		YoldaKit.add(col, YoldaKit.list(ctx, rows), 8);
	}

	// ---- son depremler ----

	private void quakes(Context ctx, LinearLayout col) {
		List<YoldaQuake.Quake> all = YoldaQuake.cached();
		long now = System.currentTimeMillis();
		col.addView(YoldaKit.header(ctx, "Son depremler", "300 km çevrende, 2,0 ve üzeri, son 24 saat · kaynak EMSC",
				YoldaKit.round(ctx, R.drawable.yi_refresh, "Yenile", YoldaKit.Kind.GHOST, 52, v -> refresh())));
		boolean on = YoldaQuake.voiceOn(ctx);
		View voice = YoldaKit.list(ctx, YoldaKit.switchRow(ctx, "Sesli uyarı", "5,0 ve üzeri yeni deprem sesli söylenir", on, () -> {
			YoldaQuake.setVoice(ctx, !on);
			render();
		}));
		if (all.isEmpty()) {
			empty(ctx, col, YoldaQuake.loaded() ? "Son 24 saatte çevrende 2,0 ve üzeri deprem yok." : "Son depremler alınıyor…", null);
			YoldaKit.add(col, voice);
			return;
		}
		LinearLayout[] cs = YoldaKit.columns(col, 1, 1.1f);
		YoldaQuake.Quake q = all.get(0), big = q, near = q;
		for (YoldaQuake.Quake x : all) {
			if (x.mag() > big.mag()) big = x;
			if (x.distKm() < near.distKm()) near = x;
		}
		hero(ctx, cs[0], "Son deprem · " + YoldaQuake.ago(q.timeMs(), now), YoldaQuake.mag(q), q.region(),
				Math.round(q.distKm()) + " km uzakta · " + Math.round(q.depthKm()) + " km derin", YoldaQuake.color(q));
		YoldaCardMap map = YoldaCardMap.of(ctx, YoldaDeck.QUAKE, null, false);
		if (map != null) {
			map.rounded(YoldaKit.dp(ctx, 20));
			map.setLayoutParams(new LinearLayout.LayoutParams(-1, YoldaKit.dp(ctx, 190)));
			YoldaKit.add(cs[0], map);
		}
		YoldaKit.add(cs[0], YoldaKit.grid(ctx, 10, YoldaKit.stat(ctx, 0, 0, "En büyük", YoldaQuake.mag(big), big.region()),
				YoldaKit.stat(ctx, 0, 0, "En yakın", Math.round(near.distKm()) + " km", near.region())));
		YoldaKit.add(cs[0], voice);

		double[] mins = {0, 3, 4};
		String[] names = new String[mins.length];
		int act = 0;
		for (int i = 0; i < mins.length; i++) {
			int n = 0;
			for (YoldaQuake.Quake x : all) if (x.mag() >= mins[i]) n++;
			names[i] = ((i == 0) ? "Hepsi" : (Math.round(mins[i]) + ",0 ve üzeri")) + " · " + n;
			if (mins[i] == minMag) act = i;
		}
		YoldaKit.add(cs[1], YoldaKit.chips(ctx, names, act, i -> {
			minMag = mins[i];
			render();
		}), 0);
		List<View> rows = new ArrayList<>();
		for (YoldaQuake.Quake x : all) {
			if (x.mag() < minMag) continue;
			LinearLayout r = YoldaKit.row(ctx, 0, 0, x.region(), Math.round(x.distKm()) + " km uzakta · " + Math.round(x.depthKm())
					+ " km derin · " + YoldaQuake.ago(x.timeMs(), now), null, v -> YoldaSpeak.sayAlways(ctx, YoldaQuake.mag(x)
					+ " büyüklüğünde, " + x.region() + ", " + Math.round(x.distKm()) + " kilometre uzakta"));
			TextView b = YoldaKit.one(ctx, YoldaQuake.mag(x), 17, true, YoldaQuake.color(x) | 0xFF000000);
			b.setGravity(Gravity.CENTER);
			b.setBackground(YoldaKit.fill(ctx, (YoldaQuake.color(x) & 0x00FFFFFF) | 0x2E000000, 14));
			LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(YoldaKit.dp(ctx, 52), YoldaKit.dp(ctx, 44));
			bp.rightMargin = YoldaKit.dp(ctx, 12);
			r.addView(b, 0, bp);
			rows.add(r);
		}
		if (rows.isEmpty()) YoldaKit.add(cs[1], YoldaKit.empty(ctx, "Bu büyüklükte deprem yok", null));
		else YoldaKit.add(cs[1], YoldaKit.list(ctx, rows));
	}

	// ---- araç bakımı ----

	private void care(Context ctx, LinearLayout col) {
		long now = System.currentTimeMillis();
		Object[] near = YoldaCarCare.nearest(ctx, now);
		col.addView(YoldaKit.header(ctx, "Araç bakımı", "Tarihe 7 gün kala hatırlatırım"));
		LinearLayout[] cs = YoldaKit.columns(col, 1, 1.25f);
		if (near == null) YoldaKit.add(cs[0], YoldaKit.emptyScene(ctx, mode, "Muayene, sigorta, kasko ve yağ değişimi: tarihini gir, zamanı gelince haber vereyim.", null));
		else {
			int d = (int) near[1];
			String what = "";
			for (String[] it : YoldaCarCare.ITEMS) if (it[1].equals(near[0])) what = YoldaCarCare.format(YoldaCarCare.due(ctx, it[0]));
			hero(ctx, cs[0], (d < 0) ? "Tarihi geçti" : "En yakın", YoldaCarCare.left(d), String.valueOf(near[0]), what, careColor(d));
		}
		List<View> rows = new ArrayList<>();
		for (String[] it : YoldaCarCare.ITEMS) {
			long due = YoldaCarCare.due(ctx, it[0]);
			int d = (due < 0) ? 0 : YoldaCarCare.daysLeft(due, now);
			LinearLayout box = YoldaKit.vbox(ctx);
			boolean open = it[0].equals(careKey);
			box.addView(YoldaKit.row(ctx, switch (it[0]) {
				case "yag" -> R.drawable.yi_fuel;
				case "muayene" -> R.drawable.yi_car;
				default -> R.drawable.yi_list;
			}, (due < 0) ? t.muted : careColor(d) | 0xFF000000, it[1], (due < 0) ? "Dokun, tarihini gir" : YoldaCarCare.format(due),
					(due < 0) ? YoldaKit.chevron(ctx) : value(ctx, YoldaCarCare.left(d), careColor(d)), v -> {
						careKey = open ? null : it[0];
						careDate = Calendar.getInstance();
						if (due >= 0) careDate.setTimeInMillis(due);
						render();
					}));
			if (open) box.addView(careEditor(ctx, it, due >= 0));
			rows.add(box);
		}
		YoldaKit.add(cs[1], YoldaKit.list(ctx, rows), 0);
	}

	private int careColor(int d) {
		return (d < 0) ? 0xFFF87171 : (d <= 7) ? 0xFFFB923C : (d <= 30) ? 0xFFFBBF24 : YoldaKit.GOOD;
	}

	/** Tarih, yazmadan: gün, ay ve yıl − / + ile; sık kullanılan süreler tek dokunuşla. */
	private View careEditor(Context ctx, String[] it, boolean has) {
		LinearLayout l = YoldaKit.vbox(ctx);
		l.setPadding(0, YoldaKit.dp(ctx, 4), 0, YoldaKit.dp(ctx, 14));
		TextView shown = YoldaKit.one(ctx, "", 20, true, t.ink);
		TextView[] vals = new TextView[3];
		int[] fields = {Calendar.DAY_OF_MONTH, Calendar.MONTH, Calendar.YEAR};
		String[] names = {"Gün", "Ay", "Yıl"};
		Runnable paint = () -> {
			Locale tr = new Locale("tr");
			shown.setText(new SimpleDateFormat("d MMMM yyyy EEEE", tr).format(careDate.getTime()));
			vals[0].setText(new SimpleDateFormat("d", tr).format(careDate.getTime()));
			vals[1].setText(new SimpleDateFormat("MMMM", tr).format(careDate.getTime()));
			vals[2].setText(new SimpleDateFormat("yyyy", tr).format(careDate.getTime()));
		};
		l.addView(shown, new LinearLayout.LayoutParams(-1, -2));
		for (int i = 0; i < 3; i++) {
			int f = fields[i];
			LinearLayout r = YoldaKit.hbox(ctx);
			r.addView(YoldaKit.one(ctx, names[i], 16, false, t.muted), new LinearLayout.LayoutParams(0, -2, 1f));
			r.addView(YoldaKit.round(ctx, R.drawable.yi_minus, names[i] + " azalt", YoldaKit.Kind.GHOST, 48, v -> {
				careDate.add(f, -1);
				paint.run();
			}));
			vals[i] = YoldaKit.one(ctx, "", 18, true, t.ink);
			vals[i].setGravity(Gravity.CENTER);
			r.addView(vals[i], new LinearLayout.LayoutParams(YoldaKit.dp(ctx, 104), -2));
			r.addView(YoldaKit.round(ctx, R.drawable.yi_add, names[i] + " artır", YoldaKit.Kind.GHOST, 48, v -> {
				careDate.add(f, 1);
				paint.run();
			}));
			LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, -2);
			rp.topMargin = YoldaKit.dp(ctx, 8);
			l.addView(r, rp);
		}
		LinearLayout quick = YoldaKit.grid(ctx, 8, quick(ctx, "6 ay sonra", 6, paint), quick(ctx, "1 yıl sonra", 12, paint),
				quick(ctx, "2 yıl sonra", 24, paint));
		LinearLayout.LayoutParams qp = new LinearLayout.LayoutParams(-1, -2);
		qp.topMargin = YoldaKit.dp(ctx, 12);
		l.addView(quick, qp);
		View save = YoldaKit.pill(ctx, "Kaydet", YoldaKit.Kind.PRIMARY, R.drawable.yi_check, v -> setCare(ctx, it, careDate.getTimeInMillis()));
		LinearLayout act = has ? YoldaKit.actions(ctx, save, YoldaKit.pill(ctx, "Sil", YoldaKit.Kind.DANGER, 0, v -> setCare(ctx, it, -1)))
				: YoldaKit.actions(ctx, save);
		LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(-1, -2);
		ap.topMargin = YoldaKit.dp(ctx, 10);
		l.addView(act, ap);
		paint.run();
		return l;
	}

	private View quick(Context ctx, String name, int months, Runnable paint) {
		return YoldaKit.pill(ctx, name, YoldaKit.Kind.GHOST, 0, v -> {
			careDate = Calendar.getInstance();
			careDate.add(Calendar.MONTH, months);
			paint.run();
		});
	}

	private void setCare(Context ctx, String[] it, long due) {
		if (due >= 0) { // gün başlangıcı: kalan gün sayısı saatten etkilenmesin
			Calendar c = Calendar.getInstance();
			c.setTimeInMillis(due);
			due = YoldaCarCare.parseDate(c.get(Calendar.DAY_OF_MONTH) + "." + (c.get(Calendar.MONTH) + 1) + "." + c.get(Calendar.YEAR));
		}
		YoldaCarCare.setDue(ctx, it[0], due);
		YoldaStyle.toast(ctx, (due < 0) ? (it[1] + " silindi") : (it[1] + ": " + YoldaCarCare.format(due)));
		careKey = null;
		tell(YoldaDeck.CARCARE);
		render();
	}

	// ---- hızlı mesaj ----

	private void messages(Context ctx, LinearLayout col) {
		List<String> all = YoldaQuickMsg.presets(ctx);
		YoldaMessages.Msg m = YoldaQuickMsg.replyTarget(YoldaMessages.last, System.currentTimeMillis());
		String to = (m == null) ? "Kişiyi gönderirken seçersin" : (m.sender() + " (" + m.app() + ") kişisine yanıt gider");
		col.addView(YoldaKit.header(ctx, editing ? "Hazır cevapları düzenle" : "Hızlı mesaj", to,
				YoldaKit.round(ctx, R.drawable.yi_add, "Hazır cevap ekle", YoldaKit.Kind.GHOST, 52, v -> sheet(d ->
						d.askText("Hazır cevap ekle", "Ör. 5 dakikaya oradayım", s -> {
							List<String> l = YoldaQuickMsg.presets(ctx);
							l.add(s);
							YoldaQuickMsg.savePresets(ctx, l);
							d.cardChanged(YoldaDeck.QUICKMSG);
						}))),
				all.isEmpty() ? null : editButton(ctx, "Hazır cevapları düzenle")));
		if (editing && !all.isEmpty()) {
			editList(ctx, col, all, s -> s, l -> {
				YoldaQuickMsg.savePresets(ctx, l);
				tell(YoldaDeck.QUICKMSG);
			}, null);
			return;
		}
		LinearLayout[] cs = YoldaKit.columns(col, 1, 1.25f);
		String who = YoldaQuickMsg.arrivalNotice(ctx);
		if (m != null) hero(ctx, cs[0], m.app() + " · son mesaj", m.sender(), m.text(), "Dokunduğun cevap buraya gider", 0);
		else YoldaKit.add(cs[0], YoldaKit.emptyScene(ctx, mode, "Bir cevaba dokun: mesaj hazır açılır, kişiyi sen seçersin.", null));
		YoldaKit.add(cs[0], YoldaKit.list(ctx, YoldaKit.switchRow(ctx, "Varınca haber ver",
				(who != null) ? ("Yolculuk bitince " + who + " için hatırlatırım") : "Yolculuk bitince bir kişiye yazmanı hatırlatırım", who != null, () -> {
					if (who != null) {
						YoldaQuickMsg.setArrivalNotice(ctx, null);
						tell(YoldaDeck.QUICKMSG);
						render();
					} else sheet(d -> d.askText("Varınca kime haber verilsin?", "Kişi (ör. Annem)", s -> {
						YoldaQuickMsg.setArrivalNotice(ctx, s);
						d.cardChanged(YoldaDeck.QUICKMSG);
					}));
				})));
		if (all.isEmpty()) {
			YoldaKit.add(cs[1], YoldaKit.empty(ctx, R.drawable.yi_chat, "Hazır cevap yok. ＋ ile ekleyebilirsin.", null), 0);
			return;
		}
		List<View> rows = new ArrayList<>();
		for (String s : all) rows.add(YoldaKit.row(ctx, R.drawable.yi_chat, YoldaKit.GOOD, s, null, YoldaKit.chevron(ctx),
				v -> YoldaStyle.toast(ctx, YoldaQuickMsg.send(ctx, s))));
		YoldaKit.add(cs[1], YoldaKit.list(ctx, rows), 0);
	}

	// ---- podcast ----

	private void podcasts(Context ctx, LinearLayout col) {
		if (show != null) {
			episodes(ctx, col, show);
			return;
		}
		List<YoldaPodcast.Show> subs = YoldaPodcast.subscriptions(ctx);
		col.addView(YoldaKit.header(ctx, editing ? "Abonelikleri düzenle" : "Podcast",
				subs.isEmpty() ? "Ara, abone ol; yeni bölümler burada" : (subs.size() + " abonelik · sesle: “… podcastini aç”"),
				subs.isEmpty() ? null : editButton(ctx, "Abonelikleri düzenle")));
		if (editing && !subs.isEmpty()) {
			editList(ctx, col, subs, YoldaPodcast.Show::name, l -> {
				YoldaPodcast.saveSubscriptions(ctx, l);
				tell(YoldaDeck.PODCAST);
			}, null);
			return;
		}
		YoldaKit.add(col, searchBar(ctx));
		if (!failed.isEmpty()) YoldaKit.add(col, YoldaKit.note(ctx, R.drawable.yi_search, YoldaKit.WARN, failed));
		if (found != null) {
			YoldaKit.add(col, YoldaKit.label(ctx, "Sonuçlar · " + found.size()), 18);
			List<View> rows = new ArrayList<>();
			for (YoldaPodcast.Show s : found) {
				boolean has = false;
				for (YoldaPodcast.Show x : subs) has |= x.feed().equals(s.feed());
				boolean in = has;
				View b = YoldaKit.pill(ctx, in ? "Abonesin" : "Abone ol", in ? YoldaKit.Kind.GHOST : YoldaKit.Kind.PRIMARY, 0, v -> {
					if (in) return;
					YoldaPodcast.subscribe(ctx, s);
					YoldaStyle.toast(ctx, "Abone olundu: " + s.name());
					tell(YoldaDeck.PODCAST);
					render();
				});
				rows.add(YoldaKit.row(ctx, R.drawable.yi_mic, YoldaKit.accent(ctx), s.name(), s.author(), b, v -> openShow(s)));
			}
			YoldaKit.add(col, YoldaKit.list(ctx, rows), 8);
			return;
		}
		if (subs.isEmpty()) {
			empty(ctx, col, "Henüz abonelik yok. Yukarıdan bir ad ya da konu ara.", null);
			return;
		}
		YoldaKit.add(col, YoldaKit.label(ctx, "Aboneliklerin"), 18);
		List<View> cells = new ArrayList<>();
		for (YoldaPodcast.Show s : subs) cells.add(tile(ctx, s.name(), s.author(), s.art(), null, R.drawable.yi_mic, false, () -> openShow(s)));
		YoldaKit.add(col, YoldaKit.gridN(ctx, cols(ctx, 150), 12, cells), 8);
	}

	private View searchBar(Context ctx) {
		LinearLayout r = YoldaKit.hbox(ctx);
		EditText in = getActivityDelegate().createEditText(ctx);
		in.setSingleLine();
		in.setHint("Podcast ara: ad ya da konu");
		in.setText(query);
		in.setTextColor(t.ink);
		in.setHintTextColor(t.muted);
		in.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
		in.setBackground(YoldaStyle.searchField(ctx, t));
		in.setPadding(YoldaKit.dp(ctx, 18), 0, YoldaKit.dp(ctx, 18), 0);
		Runnable go = () -> search(in.getText().toString().trim());
		in.setOnEditorActionListener((v, id, ev) -> {
			go.run();
			return true;
		});
		r.addView(in, new LinearLayout.LayoutParams(0, YoldaKit.dp(ctx, 52), 1f));
		LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(YoldaKit.dp(ctx, 52), YoldaKit.dp(ctx, 52));
		bl.leftMargin = YoldaKit.dp(ctx, 8);
		r.addView(YoldaKit.round(ctx, R.drawable.yi_search, "Ara", YoldaKit.Kind.ACCENT, 52, v -> go.run()), bl);
		return r;
	}

	private void search(String q) {
		if (q.isEmpty()) return;
		Context ctx = requireContext();
		query = q;
		failed = "";
		YoldaStyle.toast(ctx, "Aranıyor…");
		CheckedSupplier<List<YoldaPodcast.Show>, Throwable> job = () -> YoldaPodcast.search(q);
		App.get().execute(job).onCompletion((l, err) -> App.get().getHandler().post(() -> {
			if (!isAdded() || isHidden() || !YoldaDeck.PODCAST.equals(mode) || !q.equals(query)) return;
			found = ((l == null) || l.isEmpty()) ? null : l;
			failed = (found != null) ? "" : (err != null) ? "Podcast dizinine ulaşılamadı; internet gelince yeniden dene." : ("“" + q + "” için sonuç yok.");
			render();
		}));
	}

	private void openShow(YoldaPodcast.Show s) {
		show = s;
		episodes = new ArrayList<>();
		failed = "";
		top();
		render();
		CheckedSupplier<List<YoldaPodcast.Episode>, Throwable> job = () -> YoldaPodcast.episodes(s.feed());
		App.get().execute(job).onCompletion((l, err) -> App.get().getHandler().post(() -> {
			if (!isAdded() || isHidden() || (show != s)) return;
			if ((l == null) || l.isEmpty()) failed = "Bölümler alınamadı; internet gelince yeniden dene.";
			else episodes = l;
			render();
		}));
	}

	private void episodes(Context ctx, LinearLayout col, YoldaPodcast.Show s) {
		MainActivityDelegate a = getActivityDelegate();
		boolean in = false;
		for (YoldaPodcast.Show x : YoldaPodcast.subscriptions(ctx)) in |= x.feed().equals(s.feed());
		boolean sub = in;
		col.addView(YoldaKit.header(ctx, s.name(), s.author(),
				YoldaKit.round(ctx, sub ? R.drawable.yi_star : R.drawable.yi_star_border, sub ? "Abonelikten çık" : "Abone ol", YoldaKit.Kind.GHOST, 52, v -> {
					if (sub) {
						List<YoldaPodcast.Show> l = YoldaPodcast.subscriptions(ctx);
						l.removeIf(x -> x.feed().equals(s.feed()));
						YoldaPodcast.saveSubscriptions(ctx, l);
					} else YoldaPodcast.subscribe(ctx, s);
					YoldaStyle.toast(ctx, (sub ? "Abonelikten çıkıldı: " : "Abone olundu: ") + s.name());
					tell(YoldaDeck.PODCAST);
					render();
				})));
		if (episodes.isEmpty()) {
			empty(ctx, col, failed.isEmpty() ? "Bölümler alınıyor…" : failed, failed.isEmpty() ? null
					: YoldaKit.pill(ctx, "Yeniden dene", YoldaKit.Kind.PRIMARY, R.drawable.yi_refresh, v -> openShow(s)));
			return;
		}
		YoldaPodcast.Episode e0 = episodes.get(0);
		LinearLayout last = YoldaKit.card(ctx, 16, 22);
		last.setOrientation(LinearLayout.HORIZONTAL);
		last.setGravity(Gravity.CENTER_VERTICAL);
		FrameLayout cover = new FrameLayout(ctx);
		cover.setBackground(YoldaKit.fill(ctx, 0x33FFFFFF, 16));
		cover.setClipToOutline(true);
		ImageView img = new ImageView(ctx);
		img.setScaleType(ImageView.ScaleType.CENTER_CROP);
		cover.addView(img, new FrameLayout.LayoutParams(-1, -1));
		art(img, null, s.art());
		LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(YoldaKit.dp(ctx, 92), YoldaKit.dp(ctx, 92));
		cp.rightMargin = YoldaKit.dp(ctx, 14);
		last.addView(cover, cp);
		LinearLayout tx = YoldaKit.vbox(ctx);
		tx.addView(YoldaKit.one(ctx, "Son bölüm · " + e0.date(), 14, false, t.muted));
		TextView tt = YoldaKit.text(ctx, e0.title(), 18, true, t.ink);
		tt.setMaxLines(2);
		tt.setEllipsize(TextUtils.TruncateAt.END);
		tx.addView(tt);
		last.addView(tx, new LinearLayout.LayoutParams(0, -2, 1f));
		LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(YoldaKit.dp(ctx, 60), YoldaKit.dp(ctx, 60));
		pp.leftMargin = YoldaKit.dp(ctx, 10);
		last.addView(YoldaKit.round(ctx, R.drawable.yi_play, "Son bölümü çal", YoldaKit.Kind.PRIMARY, 60, v -> play(a, s, e0)), pp);
		YoldaKit.add(col, last);
		YoldaKit.add(col, YoldaKit.label(ctx, "Bölümler · " + episodes.size()), 18);
		List<View> rows = new ArrayList<>();
		for (YoldaPodcast.Episode e : episodes) {
			String dur = YoldaPodcast.durText(e.durSec());
			rows.add(YoldaKit.row(ctx, R.drawable.yi_play, YoldaKit.accent(ctx), e.title(), e.date() + (dur.isEmpty() ? "" : (" · " + dur)), null,
					v -> play(a, s, e)));
			if (rows.size() >= 60) break;
		}
		YoldaKit.add(col, YoldaKit.list(ctx, rows), 8);
	}

	private void play(MainActivityDelegate a, YoldaPodcast.Show s, YoldaPodcast.Episode e) {
		playItem(a, me.aap.fermata.media.radio.YoldaStreamItem.createFile(a.getLib(), e.audio(), e.title(), false, s.art(), s.name(), e.durSec() * 1000));
	}

	private void playItem(MainActivityDelegate a, MediaLib.PlayableItem pi) {
		YoldaDeckFragment d = deck();
		if (d != null) d.playItem(a, pi);
		else a.getMediaServiceBinder().playItem(pi);
	}

	// ---- favoriler ----

	private void favourites(Context ctx, LinearLayout col) {
		MainActivityDelegate a = getActivityDelegate();
		List<YoldaDeck.Card> all = YoldaFavs.load(ctx);
		if (all.isEmpty()) editing = false;
		col.addView(YoldaKit.header(ctx, editing ? "Favorileri düzenle" : "Favoriler",
				all.isEmpty() ? "Kanal, radyo, şarkı ve sayfaların bir arada" : (all.size() + " favori · dokun: aç"),
				YoldaKit.round(ctx, R.drawable.yi_add, "Favori ekle", YoldaKit.Kind.GHOST, 52, v -> sheet(YoldaDeckFragment::showFavAddMenu)),
				all.isEmpty() ? null : editButton(ctx, "Favorileri düzenle")));
		if (editing) {
			editList(ctx, col, all, YoldaDeck.Card::title, l -> {
				YoldaFavs.setAll(ctx, l);
				tell(YoldaDeck.FAVS);
			}, f -> sheet(d -> d.askText("Favorinin adı", f.title(), s -> {
				YoldaFavs.rename(ctx, f.key(), s);
				d.cardChanged(YoldaDeck.FAVS);
			})));
			return;
		}
		String[] cur = YoldaFavs.entryOf(a.getCurrentPlayable());
		if ((cur != null) && !YoldaFavs.contains(ctx, cur[0], cur[2])) {
			YoldaKit.add(col, YoldaKit.list(ctx, YoldaKit.row(ctx, R.drawable.yi_star, YoldaKit.WARN, cur[1], "Şu an çalıyor",
					YoldaKit.pill(ctx, "Ekle", YoldaKit.Kind.PRIMARY, R.drawable.yi_add, v -> {
						YoldaFavs.add(ctx, cur[0], cur[1], cur[2], cur[3]);
						YoldaStyle.toast(ctx, "★ Favorilere eklendi: " + cur[1]);
						tell(YoldaDeck.FAVS);
						render();
					}), null)));
		}
		if (all.isEmpty()) {
			empty(ctx, col, "Henüz favori yok. Sevdiğin kanalı, radyoyu, şarkıyı ya da sayfayı ekle.",
					YoldaKit.pill(ctx, "Favori ekle", YoldaKit.Kind.PRIMARY, R.drawable.yi_add, v -> sheet(YoldaDeckFragment::showFavAddMenu)));
			return;
		}
		List<View> cells = new ArrayList<>();
		for (YoldaDeck.Card f : all) {
			boolean ch = YoldaDeck.TV_CHANNEL.equals(f.type()) || YoldaDeck.RADIO_CHANNEL.equals(f.type());
			boolean song = YoldaFavs.SONG.equals(f.type());
			String pic = ((f.logo() != null) && !f.logo().isEmpty()) ? f.logo() : null;
			cells.add(tile(ctx, f.title(), YoldaDeckFragment.favKind(f.type()), pic, (pic == null) && ch ? f.data() : null,
					YoldaDeckFragment.favIcon(f.type()), !song, () -> {
						YoldaDeckFragment d = deck();
						if (d != null) d.open(f);
						else YoldaDeckFragment.openFavorite(a, f);
					}));
		}
		YoldaKit.add(col, YoldaKit.gridN(ctx, cols(ctx, 140), 12, cells));
	}

	// ---- medya ----

	private void media(Context ctx, LinearLayout col) {
		MainActivityDelegate a = getActivityDelegate();
		boolean ok = YoldaMedia.hasPermission(ctx);
		col.addView(YoldaKit.header(ctx, "Medya", ok ? "Telefonundaki videolar ve fotoğraflar" : "Videoları göstermem için izin gerekli"));
		if (!ok) {
			empty(ctx, col, "Telefonundaki videoları ve fotoğrafları burada açabilirsin.", YoldaKit.pill(ctx, "İzin ver", YoldaKit.Kind.PRIMARY,
					R.drawable.yi_movie, v -> {
						YoldaDeckFragment d = deck();
						if (d != null) d.askMediaPermission(a);
					}));
			return;
		}
		boolean had = photos ? YoldaMedia.PHOTOS.loaded() : YoldaMedia.VIDEOS.loaded();
		List<YoldaMedia.Item> all = photos ? YoldaMedia.photosCached(ctx, 120) : YoldaMedia.videosCached(ctx, 120);
		YoldaKit.add(col, YoldaKit.segmented(ctx, new String[]{"Videolar", "Fotoğraflar"}, photos ? 1 : 0, i -> {
			photos = i == 1;
			folder = null;
			top();
			render();
		}));
		if (all.isEmpty()) {
			empty(ctx, col, !had ? "Aranıyor…" : photos ? "Telefonda fotoğraf bulunamadı." : "Telefonda video bulunamadı.", null);
			if (!had) root.postDelayed(() -> changed(YoldaDeck.MEDIA), 1500); // boş sonuç haber vermez: "Aranıyor" takılı kalmasın
			return;
		}
		TreeSet<String> fs = new TreeSet<>(java.text.Collator.getInstance(new Locale("tr")));
		for (YoldaMedia.Item it : all) if (!it.folder().isEmpty()) fs.add(it.folder());
		if (fs.size() > 1) {
			List<String> names = new ArrayList<>(fs);
			names.add(0, "Hepsi");
			YoldaKit.add(col, YoldaKit.chips(ctx, names.toArray(new String[0]), Math.max(0, (folder == null) ? 0 : names.indexOf(folder)), i -> {
				folder = (i == 0) ? null : names.get(i);
				render();
			}));
		}
		List<View> cells = new ArrayList<>();
		for (YoldaMedia.Item it : all) {
			if ((folder != null) && !folder.equals(it.folder())) continue;
			cells.add(mediaTile(ctx, a, it));
		}
		YoldaKit.add(col, YoldaKit.gridN(ctx, cols(ctx, photos ? 130 : 170), 12, cells));
	}

	/** Fotoğraf: bütün sayfa; kaydırınca ya da oklarla öteki, dokununca düğmeler gizlenir / görünür. */
	@android.annotation.SuppressLint("ClickableViewAccessibility")
	private void viewer(Context ctx, YoldaMedia.Item it) {
		List<YoldaMedia.Item> l = new ArrayList<>();
		for (YoldaMedia.Item x : YoldaMedia.photosCached(ctx, 120)) if ((folder == null) || folder.equals(x.folder())) l.add(x);
		int at = -1;
		for (int i = 0; i < l.size(); i++) if (l.get(i).uri().equals(it.uri())) at = i;
		int k = at;
		int g = YoldaKit.dp(ctx, 12), b48 = YoldaKit.dp(ctx, 52);
		FrameLayout f = new FrameLayout(ctx);
		f.setBackground(YoldaKit.fill(ctx, 0xFF000000, YoldaStyle.v5Wanted(ctx) ? 24 : 0));
		f.setClipToOutline(true);
		ImageView img = new ImageView(ctx);
		img.setScaleType(ImageView.ScaleType.FIT_CENTER);
		img.setContentDescription("Fotoğraf: " + it.name());
		f.addView(img, new FrameLayout.LayoutParams(-1, -1));
		List<View> over = new ArrayList<>();
		TextView name = YoldaKit.one(ctx, it.name() + ((k >= 0) ? ("  ·  " + (k + 1) + " / " + l.size()) : ""), 15, true, 0xFFFFFFFF);
		name.setGravity(Gravity.CENTER);
		name.setPadding(YoldaKit.dp(ctx, 14), 0, YoldaKit.dp(ctx, 14), 0);
		name.setBackground(YoldaKit.fill(ctx, 0x99000000, 18));
		FrameLayout.LayoutParams np = new FrameLayout.LayoutParams(-2, YoldaKit.dp(ctx, 36), Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
		np.setMargins(g, 0, g, g);
		f.addView(name, np);
		over.add(name);
		int top = g + (YoldaStyle.v5Wanted(ctx) ? 0 : YoldaStyle.cutoutTop(ctx));
		View x = YoldaKit.round(ctx, R.drawable.yi_close, "Fotoğrafı kapat", YoldaKit.Kind.GHOST, 52, v -> onBackPressed());
		FrameLayout.LayoutParams xp = new FrameLayout.LayoutParams(b48, b48, Gravity.TOP | Gravity.END);
		xp.setMargins(0, top, g, 0);
		f.addView(x, xp);
		over.add(x);
		java.util.function.IntConsumer go = d -> {
			int to = k + d;
			if ((k < 0) || (to < 0) || (to >= l.size())) return;
			photo = l.get(to);
			render();
		};
		for (int d : new int[]{-1, 1}) {
			if ((k < 0) || (k + d < 0) || (k + d >= l.size())) continue;
			View b = YoldaKit.round(ctx, (d < 0) ? R.drawable.yi_left : R.drawable.yi_chevron, (d < 0) ? "Önceki fotoğraf" : "Sonraki fotoğraf",
					YoldaKit.Kind.GHOST, 52, v -> go.accept(d));
			FrameLayout.LayoutParams bp = new FrameLayout.LayoutParams(b48, b48, Gravity.CENTER_VERTICAL | ((d < 0) ? Gravity.START : Gravity.END));
			bp.setMargins(g, 0, g, 0);
			f.addView(b, bp);
			over.add(b);
		}
		for (View v : over) v.setVisibility(bare ? View.INVISIBLE : View.VISIBLE);
		float[] down = new float[2];
		f.setOnTouchListener((v, e) -> {
			if (e.getActionMasked() == android.view.MotionEvent.ACTION_DOWN) {
				down[0] = e.getX();
				down[1] = e.getY();
			} else if (e.getActionMasked() == android.view.MotionEvent.ACTION_UP) {
				float dx = e.getX() - down[0], dy = e.getY() - down[1];
				if ((Math.abs(dx) > YoldaKit.dp(ctx, 48)) && (Math.abs(dx) > Math.abs(dy) * 1.5f)) go.accept((dx < 0) ? 1 : -1);
				else if (Math.hypot(dx, dy) < YoldaKit.dp(ctx, 12)) {
					bare = !bare;
					for (View o : over) o.setVisibility(bare ? View.INVISIBLE : View.VISIBLE);
				}
			}
			return true;
		});
		root.addView(f, new FrameLayout.LayoutParams(-1, -1));
		int my = ++photoSeq, max = Math.max(720, Math.max(root.getWidth(), root.getHeight()));
		Context app = ctx.getApplicationContext();
		CheckedSupplier<android.graphics.Bitmap, Throwable> job = () -> YoldaMedia.photo(app, it.uri(), max);
		App.get().execute(job).onCompletion((bmp, err) -> App.get().getHandler().post(() -> {
			if ((my != photoSeq) || !isAdded()) return;
			if (bmp != null) img.setImageBitmap(bmp);
			else name.setText("Fotoğraf açılamadı");
		}));
	}

	private View mediaTile(Context ctx, MainActivityDelegate a, YoldaMedia.Item it) {
		String len = photos ? "" : YoldaMedia.dur(it.durMs());
		boolean photo = photos;
		LinearLayout l = (LinearLayout) tile(ctx, it.name(), it.folder(), null, null, photo ? R.drawable.yi_photo : R.drawable.yi_movie, false, () -> {
			if (photo) {
				openPhoto(a, it);
				return;
			}
			YoldaDeckFragment d = deck();
			if (d != null) d.playLocalVideo(a, it);
		});
		FrameLayout f = (FrameLayout) l.getChildAt(0);
		if (!len.isEmpty()) {
			TextView v = YoldaKit.one(ctx, len, 12, true, 0xFFFFFFFF);
			v.setPadding(YoldaKit.dp(ctx, 7), YoldaKit.dp(ctx, 3), YoldaKit.dp(ctx, 7), YoldaKit.dp(ctx, 3));
			v.setBackground(YoldaKit.fill(ctx, 0xB3000000, 9));
			FrameLayout.LayoutParams vp = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.END);
			vp.rightMargin = vp.bottomMargin = YoldaKit.dp(ctx, 8);
			f.addView(v, vp);
		}
		ImageView ph = (ImageView) f.getChildAt(0), img = (ImageView) f.getChildAt(1);
		Context app = ctx.getApplicationContext();
		CheckedSupplier<android.graphics.Bitmap, Throwable> job = () -> YoldaMedia.thumbnail(app, it.uri());
		App.get().execute(job).onSuccess(b -> App.get().getHandler().post(() -> {
			if (b == null) return;
			img.setImageBitmap(b);
			ph.setVisibility(View.INVISIBLE);
		}));
		return l;
	}

	// ---- takvim ----

	private void calendar(Context ctx, LinearLayout col) {
		boolean ok = YoldaCalendar.hasPermission(ctx);
		long now = System.currentTimeMillis();
		List<YoldaCalendar.Event> l = new ArrayList<>();
		if (ok) {
			for (YoldaCalendar.Event e : events) if (e.end() > now) l.add(e);
			if (l.isEmpty()) l.addAll(YoldaCalendar.upcomingCached(ctx)); // ilk açılışta kartın belleğindekiler
			if (events.isEmpty() && !loading && !YoldaDeck.CALENDAR.equals(askedFor)) load(false);
		}
		col.addView(YoldaKit.header(ctx, "Takvim", !ok ? "Etkinlikleri göstermem için izin gerekli" : loading ? "Yenileniyor…" : "Önümüzdeki 7 gün",
				!ok ? null : YoldaKit.round(ctx, R.drawable.yi_phone, "Telefonun takvimini aç", YoldaKit.Kind.GHOST, 52, v -> phoneCalendar(ctx)),
				!ok ? null : YoldaKit.round(ctx, R.drawable.yi_refresh, "Yenile", YoldaKit.Kind.GHOST, 52, v -> refresh())));
		if (!ok) {
			empty(ctx, col, "Etkinliklerin burada görünür; konumu olana tek dokunuşla yol tarifi alırsın.", YoldaKit.pill(ctx, "Takvim iznini ver",
					YoldaKit.Kind.PRIMARY, R.drawable.yi_check, v -> {
						askedFor = "";
						YoldaDeckFragment d = deck();
						if (d != null) d.askCalendarPermission(getActivityDelegate());
					}));
			return;
		}
		if (l.isEmpty()) {
			empty(ctx, col, loading ? "Etkinlikler alınıyor…" : "Önümüzdeki 7 günde etkinlik yok.", null);
			return;
		}
		LinearLayout[] cs = YoldaKit.columns(col, 1, 1.2f);
		YoldaCalendar.Event e = l.get(0);
		for (YoldaCalendar.Event x : l) if (!x.allDay()) { // saati belli olan önde
			e = x;
			break;
		}
		YoldaCalendar.Event nx = e;
		boolean soon = !nx.allDay() && (nx.begin() > now) && (nx.begin() - now < 24 * 3_600_000L);
		hero(ctx, cs[0], soon ? "Sıradaki etkinlik" : dayName(nx, now), soon ? (YoldaCardStats.elapsed(nx.begin() - now) + " sonra") : hours(nx, now),
				nx.title(), nx.location().isEmpty() ? (soon ? hours(nx, now) : null) : ((soon ? (hours(nx, now) + " · ") : "") + nx.location()), 0);
		View late = YoldaKit.pill(ctx, "Geç kalıyorum", YoldaKit.Kind.GHOST, 0, v -> YoldaStyle.toast(ctx, YoldaQuickMsg.send(ctx, "Biraz gecikeceğim, yoldayım")));
		YoldaKit.add(cs[0], nx.location().isEmpty()
				? YoldaKit.actions(ctx, YoldaKit.pill(ctx, "Sesli oku", YoldaKit.Kind.PRIMARY, R.drawable.yi_volume, v -> YoldaSpeak.sayAlways(ctx, YoldaCalendar.spoken(l, now))), late)
				: YoldaKit.actions(ctx, YoldaKit.pill(ctx, "Yol tarifi", YoldaKit.Kind.PRIMARY, R.drawable.yi_nav, v -> NavFragment.navigateTo(ctx, nx.location(), true)), late));
		String day = null;
		List<View> rows = new ArrayList<>();
		for (YoldaCalendar.Event x : l) {
			String d = dayName(x, now);
			if (!d.equals(day)) {
				addDay(ctx, cs[1], day, rows);
				rows = new ArrayList<>();
				day = d;
			}
			boolean loc = !x.location().isEmpty();
			rows.add(YoldaKit.row(ctx, loc ? R.drawable.yi_place : R.drawable.yi_clock, YoldaKit.accent(ctx), x.title(),
					hours(x, now) + (loc ? (" · " + x.location()) : ""), loc ? YoldaKit.round(ctx, R.drawable.yi_nav, "Yol tarifi: " + x.location(),
							YoldaKit.Kind.GHOST, 48, v -> NavFragment.navigateTo(ctx, x.location(), true)) : null,
					v -> YoldaSpeak.sayAlways(ctx, d + ", " + hours(x, now) + ", " + x.title())));
		}
		addDay(ctx, cs[1], day, rows);
	}

	private void addDay(Context ctx, LinearLayout col, @Nullable String day, List<View> rows) {
		if ((day == null) || rows.isEmpty()) return;
		YoldaKit.add(col, YoldaKit.label(ctx, day), (col.getChildCount() == 0) ? 0 : 18);
		YoldaKit.add(col, YoldaKit.list(ctx, rows), 8);
	}

	/** "Bugün", "Yarın", "29 Aralık Salı" (başlamış etkinlik bugün sayılır). */
	static String dayName(YoldaCalendar.Event e, long now) {
		long at = e.begin();
		if (e.allDay()) at -= java.util.TimeZone.getDefault().getOffset(at); // tüm gün olanlar UTC gece yarısı yazılır
		Calendar a = Calendar.getInstance(), b = Calendar.getInstance();
		a.setTimeInMillis(Math.max(at, now));
		b.setTimeInMillis(now);
		if (sameDay(a, b)) return "Bugün";
		b.add(Calendar.DAY_OF_YEAR, 1);
		return sameDay(a, b) ? "Yarın" : new SimpleDateFormat("d MMMM EEEE", new Locale("tr")).format(a.getTime());
	}

	private static boolean sameDay(Calendar a, Calendar b) {
		return (a.get(Calendar.YEAR) == b.get(Calendar.YEAR)) && (a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR));
	}

	private static String hours(YoldaCalendar.Event e, long now) {
		if (e.allDay()) return "Tüm gün";
		if (e.begin() <= now) return "Şimdi";
		return new SimpleDateFormat("HH:mm", Locale.ROOT).format(new Date(e.begin()));
	}

	private void phoneCalendar(Context ctx) {
		try {
			startActivity(new Intent(Intent.ACTION_VIEW, android.net.Uri.parse("content://com.android.calendar/time/" + System.currentTimeMillis()))
					.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
		} catch (Throwable ex) {
			YoldaStyle.toast(ctx, "Telefonda takvim uygulaması bulunamadı");
		}
	}
}
