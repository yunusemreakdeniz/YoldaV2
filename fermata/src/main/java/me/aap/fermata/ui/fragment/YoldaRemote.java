package me.aap.fermata.ui.fragment;

import android.annotation.SuppressLint;
import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;
import androidx.constraintlayout.widget.ConstraintLayout;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import me.aap.fermata.R;
import me.aap.fermata.media.lib.MediaLib;
import me.aap.fermata.media.service.MediaSessionCallback;
import me.aap.fermata.media.yt.YtMusic;
import me.aap.fermata.media.yt.YtMusicItem;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.view.YoldaKit;
import me.aap.fermata.ui.view.YoldaStyle;
import me.aap.utils.app.App;
import me.aap.utils.log.Log;

/**
 * Telefondan araç kumandası: araç ekranı bağlıyken telefonda Yolda açılınca gelir. Yolcu telefondan şarkı, video ya da
 * kanal arar; seçilen ARAÇ ekranında açılır (aynı uygulama, aynı süreç: araç etkinliğine doğrudan verilir).
 * <p>
 * Telefonun kendi sayfa düzenine dokunmaz: etkinliğin kökünün üstüne ayrı bir katman olarak eklenir, "Telefon
 * görünümü" yalnız bu katmanı kaldırır. Zemini her zaman opak (cam temada ortak zemin saydamdır; kumanda saydam
 * kalsaydı alttaki sayfa ya da boş ekran görünürdü).
 */
@SuppressLint("ViewConstructor")
public final class YoldaRemote extends FrameLayout {
	private static WeakReference<MainActivityDelegate> carRef = new WeakReference<>(null);
	private static WeakReference<MainActivityDelegate> phoneRef = new WeakReference<>(null);
	/** Kullanıcı "Telefon görünümü"ne geçti: araç yeniden bağlanana kadar kumanda kendiliğinden açılmaz. */
	private static boolean dismissed;
	/** Testler için: emülatörde ikinci (araç) etkinlik yok, hedef olarak bu kullanılır. */
	@VisibleForTesting
	static volatile MainActivityDelegate testCar;

	private static final int TAB_MUSIC = 0, TAB_VIDEO = 1, TAB_TV = 2;
	private static final String[] TABS = {"Müzik", "Video", "TV · Radyo"};

	private final MainActivityDelegate phone;
	private final LinearLayout col, results;
	private final FrameLayout tabsBox;
	private final EditText input;
	private final TextView nowTitle, nowSub, sentNote;
	private final ImageView playBtn;
	private int tab = TAB_MUSIC;
	private int seq;
	@Nullable
	private List<MediaLib.PlayableItem> channels;
	private final Runnable debounce = () -> search(false);

	// ---- bağlama ----

	/** Her etkinlik açılışında (MainActivityDelegate): araç ekranı mı telefon mu kaydedilir. */
	public static void attach(MainActivityDelegate a) {
		if (a.isCarActivity()) {
			carRef = new WeakReference<>(a);
			dismissed = false; // araç yeniden bağlandı: kumanda yeniden gelsin
			MainActivityDelegate p = phoneRef.get();
			if (p != null) App.get().getHandler().postDelayed(() -> sync(p), 800);
			return;
		}
		if (phoneRef.get() == a) return; // aynı etkinlik: döngü zaten kurulu
		phoneRef = new WeakReference<>(a);
		View host = a.findViewById(R.id.main_activity);
		if (host == null) return;
		// araç bağlanınca / kopunca kendiliğinden açılıp kapansın: 2 sn'de bir bakılır (yalnız ekrana bağlıyken çalışır)
		host.postDelayed(new Runnable() {
			@Override
			public void run() {
				if (phoneRef.get() != a) return; // yeni etkinlik kuruldu: onunki sürer
				sync(a);
				host.postDelayed(this, 2000);
			}
		}, 1200);
	}

	/** Bağlı araç ekranı (yoksa null). */
	@Nullable
	static MainActivityDelegate car() {
		MainActivityDelegate t = testCar;
		if (t != null) return t;
		MainActivityDelegate c = carRef.get();
		if (c == null) return null;
		try {
			View h = c.findViewById(R.id.main_activity);
			return ((h != null) && h.isAttachedToWindow()) ? c : null;
		} catch (Throwable ex) {
			return null;
		}
	}

	/** Kumanda açık mı olmalı: açar, kapatır ya da yeniler. */
	static void sync(MainActivityDelegate p) {
		try {
			if (p.isCarActivity()) return;
			boolean alive = car() != null;
			YoldaRemote r = find(p);
			if (alive && !dismissed) {
				if (r == null) show(p);
				else r.refreshNow();
				showPill(p, false);
			} else {
				if (r != null) hide(p);
				showPill(p, alive); // telefon görünümünde: kumandaya dönmek için küçük düğme
			}
		} catch (Throwable ex) { // kumanda hiçbir durumda telefon ekranını bozmasın
			YoldaLog.add("Kumanda hatası: " + ex);
		}
	}

	@Nullable
	static YoldaRemote find(MainActivityDelegate p) {
		View host = p.findViewById(R.id.main_activity);
		if (!(host instanceof ViewGroup g)) return null;
		for (int i = 0; i < g.getChildCount(); i++) {
			if (g.getChildAt(i) instanceof YoldaRemote r) return r;
		}
		return null;
	}

	private static void show(MainActivityDelegate p) {
		View host = p.findViewById(R.id.main_activity);
		if (!(host instanceof ConstraintLayout cl)) return;
		YoldaRemote r = new YoldaRemote(p);
		ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(0, 0);
		lp.startToStart = lp.endToEnd = lp.topToTop = lp.bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID;
		r.setElevation(YoldaKit.dp(p.getContext(), 40));
		cl.addView(r, lp);
		YoldaLog.add("Telefon kumandası açıldı (araç ekranı bağlı)");
	}

	private static void hide(MainActivityDelegate p) {
		YoldaRemote r = find(p);
		if (r == null) return;
		r.hideKeyboard();
		if (r.getParent() instanceof ViewGroup g) g.removeView(r);
		YoldaLog.add("Telefon kumandası kapandı" + ((car() == null) ? " (araç ekranı yok)" : " (telefon görünümü)"));
	}

	/** Telefon görünümündeyken "Araç kumandası" düğmesi (sağ altta). */
	private static void showPill(MainActivityDelegate p, boolean want) {
		View host = p.findViewById(R.id.main_activity);
		if (!(host instanceof ConstraintLayout cl)) return;
		View old = null;
		for (int i = 0; i < cl.getChildCount(); i++) {
			if ("yolda_remote_pill".equals(cl.getChildAt(i).getTag())) old = cl.getChildAt(i);
		}
		if (!want) {
			if (old != null) cl.removeView(old);
			return;
		}
		if (old != null) return;
		Context ctx = p.getContext();
		TextView pill = YoldaKit.pill(ctx, "Araç kumandası", YoldaKit.Kind.ACCENT, R.drawable.yi_car, v -> {
			dismissed = false;
			YoldaLog.add("Kumanda: telefon görünümünden kumandaya dönüldü");
			sync(p);
		});
		pill.setTag("yolda_remote_pill");
		pill.setElevation(YoldaKit.dp(ctx, 40));
		ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(-2, YoldaKit.dp(ctx, 48));
		lp.endToEnd = lp.topToTop = ConstraintLayout.LayoutParams.PARENT_ID;
		lp.topMargin = YoldaKit.dp(ctx, 12);
		lp.rightMargin = YoldaKit.dp(ctx, 12);
		cl.addView(pill, lp);
	}

	// ---- görünüm ----

	private YoldaRemote(MainActivityDelegate p) {
		super(p.getContext());
		phone = p;
		Context c = getContext();
		YoldaStyle.Theme t = YoldaKit.theme(c);
		setBackgroundColor(t.base | 0xFF000000); // her zaman opak
		setClickable(true); // alttaki sayfaya dokunuş geçmesin
		setFocusable(true);

		ScrollView sv = new ScrollView(c);
		sv.setVerticalScrollBarEnabled(false);
		sv.setFillViewport(true);
		col = YoldaKit.vbox(c);
		int side = YoldaKit.dp(c, 18);
		col.setPadding(side, YoldaKit.dp(c, 20), side, YoldaKit.dp(c, 40));
		sv.addView(col, new ScrollView.LayoutParams(-1, -2));
		addView(sv, new LayoutParams(-1, -1));

		// dar telefonda uzun etiket başlığı "Araç k…" diye kesiyordu: orada kısa etiket
		boolean narrow = c.getResources().getConfiguration().screenWidthDp < 420;
		View phoneView = YoldaKit.pill(c, narrow ? "Telefon" : "Telefon görünümü", YoldaKit.Kind.GHOST, R.drawable.yi_phone, v -> {
			dismissed = true;
			YoldaLog.add("Kumanda: telefon görünümüne geçildi");
			sync(phone);
		});
		col.addView(YoldaKit.header(c, "Araç kumandası", "Araç ekranına bağlı", phoneView));

		// araçta çalan
		LinearLayout now = YoldaKit.card(c, 14, 20);
		now.addView(YoldaKit.label(c, "Araçta çalıyor"));
		nowTitle = YoldaKit.one(c, "", 18, true, t.ink);
		LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-1, -2);
		tp.topMargin = YoldaKit.dp(c, 8);
		now.addView(nowTitle, tp);
		nowSub = YoldaKit.one(c, "", 13, false, t.muted);
		now.addView(nowSub, new LinearLayout.LayoutParams(-1, -2));
		LinearLayout ctl = YoldaKit.hbox(c);
		ctl.setGravity(Gravity.CENTER);
		ImageView prev = YoldaKit.round(c, R.drawable.yi_prev, "Önceki", YoldaKit.Kind.GHOST, 52, v -> control(-1));
		playBtn = YoldaKit.round(c, R.drawable.yi_play, "Oynat", YoldaKit.Kind.PRIMARY, 56, v -> control(0));
		ImageView next = YoldaKit.round(c, R.drawable.yi_next, "Sonraki", YoldaKit.Kind.GHOST, 52, v -> control(1));
		ctl.addView(prev);
		LinearLayout.LayoutParams mp = new LinearLayout.LayoutParams(YoldaKit.dp(c, 56), YoldaKit.dp(c, 56));
		mp.leftMargin = mp.rightMargin = YoldaKit.dp(c, 18);
		ctl.addView(playBtn, mp);
		ctl.addView(next);
		LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2);
		cp.topMargin = YoldaKit.dp(c, 12);
		now.addView(ctl, cp);
		add(now, 16);

		tabsBox = new FrameLayout(c);
		add(tabsBox, 16);

		// arama kutusu
		LinearLayout box = YoldaKit.hbox(c);
		box.setGravity(Gravity.CENTER_VERTICAL);
		box.setBackground(YoldaKit.fill(c, 0x40000000, 26));
		box.setPadding(YoldaKit.dp(c, 16), 0, YoldaKit.dp(c, 6), 0);
		ImageView si = new ImageView(c);
		si.setImageResource(R.drawable.yi_search);
		si.setImageTintList(android.content.res.ColorStateList.valueOf(t.muted));
		si.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
		box.addView(si, new LinearLayout.LayoutParams(YoldaKit.dp(c, 20), YoldaKit.dp(c, 20)));
		input = new EditText(c);
		input.setSingleLine(true);
		input.setBackground(null);
		input.setTextColor(t.ink);
		input.setHintTextColor(t.muted);
		input.setTextSize(16);
		input.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
		input.setOnEditorActionListener((v, id, e) -> {
			if ((id == EditorInfo.IME_ACTION_SEARCH) || ((e != null) && (e.getKeyCode() == KeyEvent.KEYCODE_ENTER))) {
				search(true);
				return true;
			}
			return false;
		});
		input.addTextChangedListener(new TextWatcher() {
			@Override
			public void beforeTextChanged(CharSequence s, int st, int n, int a) {
			}

			@Override
			public void onTextChanged(CharSequence s, int st, int b, int n) {
			}

			@Override
			public void afterTextChanged(Editable s) {
				removeCallbacks(debounce);
				postDelayed(debounce, (tab == TAB_TV) ? 150 : 900);
			}
		});
		LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(0, YoldaKit.dp(c, 52), 1f);
		ip.leftMargin = YoldaKit.dp(c, 8);
		box.addView(input, ip);
		box.addView(YoldaKit.pill(c, "Ara", YoldaKit.Kind.PRIMARY, 0, v -> search(true)),
				new LinearLayout.LayoutParams(-2, YoldaKit.dp(c, 44)));
		add(box, 12);

		sentNote = YoldaKit.text(c, "", 14, true, YoldaKit.accent(c));
		sentNote.setVisibility(GONE);
		add(sentNote, 10);

		results = YoldaKit.vbox(c);
		add(results, 8);

		showTabs();
		refreshNow();
		showDefault();
	}

	private void add(View v, int topDp) {
		LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
		lp.topMargin = YoldaKit.dp(getContext(), topDp);
		col.addView(v, lp);
	}

	private void showTabs() {
		tabsBox.removeAllViews();
		tabsBox.addView(YoldaKit.segmented(getContext(), TABS, tab, k -> {
			if (k == tab) return;
			tab = k;
			showTabs();
			search(false);
		}), new LayoutParams(-1, -2));
		input.setHint((tab == TAB_MUSIC) ? "Şarkı, sanatçı ara" : (tab == TAB_VIDEO) ? "YouTube'da video ara" : "Kanal ya da radyo ara");
	}

	/** Araçta çalanı ve oynat / duraklat simgesini güncelle. */
	void refreshNow() {
		MainActivityDelegate c = car();
		if (c == null) return;
		String title = null, sub = null;
		boolean playing = false;
		try {
			MediaSessionCallback cb = c.getMediaSessionCallback();
			playing = cb.isPlaying();
			MediaLib.PlayableItem pi = c.getCurrentPlayable();
			YtMusic.Track tr = (YoldaMusicPlayer.playingViaYoutube() || (pi instanceof YtMusicItem)) ? YoldaMusicPlayer.current() : null;
			if (tr != null) {
				title = tr.title();
				sub = (tr.artist() != null) ? tr.artist() : "Müzik";
			} else if (pi != null) {
				title = pi.getName();
				if ((title == null) || title.startsWith("http")) title = "YouTube";
				sub = pi.isVideo() ? (pi.isStream() ? "Canlı yayın" : "Video") : (pi.isStream() ? "Radyo" : "Ses");
			}
		} catch (Throwable ex) {
			Log.w("Kumanda: çalan okunamadı: ", ex);
		}
		if (title == null) {
			title = "Araçta bir şey çalmıyor";
			sub = "Aşağıdan şarkı, video ya da kanal seç";
		}
		if (!title.contentEquals(nowTitle.getText())) nowTitle.setText(title);
		if (!sub.contentEquals(nowSub.getText())) nowSub.setText(sub);
		playBtn.setImageResource(playing ? R.drawable.yi_pause : R.drawable.yi_play);
		playBtn.setContentDescription(playing ? "Duraklat" : "Oynat");
	}

	/** -1 önceki, 0 oynat / duraklat, 1 sonraki: araçtaki oynatıcıda. */
	private void control(int dir) {
		MainActivityDelegate c = car();
		if (c == null) {
			gone();
			return;
		}
		MediaSessionCallback cb = c.getMediaSessionCallback();
		try {
			if (dir < 0) cb.onSkipToPrevious();
			else if (dir > 0) cb.onSkipToNext();
			else if (cb.isPlaying()) cb.onPause();
			else if (YoldaMusicPlayer.playingViaYoutube()) YoldaMusicPlayer.toggleWeb(false);
			else cb.onPlay();
			YoldaLog.add("Kumanda: " + ((dir < 0) ? "önceki" : (dir > 0) ? "sonraki" : "oynat / duraklat"));
		} catch (Throwable ex) {
			YoldaLog.add("Kumanda: düğme çalışmadı: " + ex);
		}
		postDelayed(this::refreshNow, 700);
		postDelayed(this::refreshNow, 2000);
	}

	// ---- arama ----

	private void search(boolean explicit) {
		removeCallbacks(debounce);
		String q = input.getText().toString().trim();
		int my = ++seq;
		if (tab == TAB_TV) {
			showChannels(q, my);
			return;
		}
		if (q.length() < 2) {
			showDefault();
			return;
		}
		if (explicit) hideKeyboard();
		message("Aranıyor…");
		int t = tab;
		(t == TAB_MUSIC ? YtMusic.search(q) : YtMusic.searchVideos(q)).main().onCompletion((list, err) -> {
			if ((my != seq) || !isAttachedToWindow()) return;
			if (err != null) {
				YoldaLog.add("Kumanda: arama yapılamadı: " + err);
				message("Arama yapılamadı. İnternet bağlantısını kontrol edip yeniden dene.");
				return;
			}
			if ((list == null) || list.isEmpty()) {
				message("Sonuç bulunamadı");
				return;
			}
			if (t == TAB_MUSIC) showSongs(list, "Şarkılar");
			else showVideos(list);
		});
	}

	private void showDefault() {
		seq++;
		if (tab == TAB_MUSIC) {
			List<YtMusic.Track> rec = MusicFragment.recent(getContext());
			if (rec.isEmpty()) message("Şarkı ya da sanatçı adını yaz, araçta çalsın");
			else showSongs(rec.subList(0, Math.min(rec.size(), 12)), "Son dinlenenler");
		} else if (tab == TAB_VIDEO) {
			message("YouTube'da aramak istediğin videoyu yaz; seçtiğin video araç ekranında açılır");
		} else {
			showChannels("", seq);
		}
	}

	private void message(String text) {
		results.removeAllViews();
		results.addView(YoldaKit.empty(getContext(), text, null), new LinearLayout.LayoutParams(-1, -2));
	}

	private void section(String title) {
		TextView l = YoldaKit.label(getContext(), title);
		LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
		lp.topMargin = YoldaKit.dp(getContext(), 8);
		lp.bottomMargin = YoldaKit.dp(getContext(), 6);
		results.addView(l, lp);
	}

	private void showSongs(List<YtMusic.Track> list, String title) {
		Context c = getContext();
		List<YtMusic.Track> l = new ArrayList<>(list.subList(0, Math.min(list.size(), 20)));
		results.removeAllViews();
		section(title);
		List<View> rows = new ArrayList<>();
		for (int i = 0; i < l.size(); i++) {
			int k = i;
			YtMusic.Track tr = l.get(i);
			LinearLayout right = YoldaKit.hbox(c);
			right.addView(YoldaKit.round(c, R.drawable.yi_add, "Sıraya ekle: " + tr.title(), YoldaKit.Kind.GHOST, 44,
					v -> enqueue(tr)));
			LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(YoldaKit.dp(c, 44), YoldaKit.dp(c, 44));
			pp.leftMargin = YoldaKit.dp(c, 8);
			right.addView(YoldaKit.round(c, R.drawable.yi_play, "Araçta çal: " + tr.title(), YoldaKit.Kind.ACCENT, 44,
					v -> playSong(l, k)), pp);
			rows.add(YoldaKit.row(c, R.drawable.yi_music, YoldaKit.accent(c), tr.title(), songSub(tr), right, v -> playSong(l, k)));
		}
		results.addView(YoldaKit.list(c, rows), new LinearLayout.LayoutParams(-1, -2));
	}

	static String songSub(YtMusic.Track tr) {
		String a = (tr.artist() != null) ? tr.artist() : "";
		long d = tr.durationSec();
		String dur = (d > 0) ? String.format(Locale.ROOT, "%d:%02d", d / 60, d % 60) : "";
		if (a.isEmpty()) return dur;
		return dur.isEmpty() ? a : (a + " · " + dur);
	}

	private void showVideos(List<YtMusic.Track> list) {
		Context c = getContext();
		results.removeAllViews();
		section("Videolar");
		boolean narrow = c.getResources().getConfiguration().screenWidthDp < 420;
		List<View> rows = new ArrayList<>();
		for (YtMusic.Track tr : list.subList(0, Math.min(list.size(), 20))) {
			// dar telefonda geniş "Araçta aç" düğmesi başlığı "The…" diye kesiyordu: orada şarkılardaki gibi yuvarlak düğme
			View open;
			if (narrow) {
				LinearLayout box = YoldaKit.hbox(c); // satır sağ öğeyi wrap_content ekler: yuvarlak düğme kutuda sabit ölçüde
				box.addView(YoldaKit.round(c, R.drawable.yi_play, "Araçta aç: " + tr.title(), YoldaKit.Kind.ACCENT, 44,
						v -> playVideo(tr)), new LinearLayout.LayoutParams(YoldaKit.dp(c, 44), YoldaKit.dp(c, 44)));
				open = box;
			} else {
				open = YoldaKit.pill(c, "Araçta aç", YoldaKit.Kind.ACCENT, R.drawable.yi_play, v -> playVideo(tr));
				open.setContentDescription("Araçta aç: " + tr.title());
			}
			rows.add(YoldaKit.row(c, R.drawable.yi_youtube, 0xFFFF4E45, tr.title(), songSub(tr), open, v -> playVideo(tr)));
		}
		results.addView(YoldaKit.list(c, rows), new LinearLayout.LayoutParams(-1, -2));
	}

	private void showChannels(String q, int my) {
		if (channels == null) {
			message("Kanallar yükleniyor…");
			MainActivityDelegate c = car();
			MediaLib lib = ((c != null) ? c : phone).getLib();
			lib.getItem("TV").main().onCompletion((root, err) -> {
				if (!(root instanceof MediaLib.BrowsableItem b)) {
					channels = new ArrayList<>();
					if (my == seq) showChannels(q, my);
					return;
				}
				b.getPlayableChildren(true).main().onCompletion((l, e2) -> {
					channels = (l != null) ? new ArrayList<>(l) : new ArrayList<>();
					if (my == seq) showChannels(q, my);
				});
			});
			return;
		}
		Context c = getContext();
		String nq = norm(q);
		List<View> tv = new ArrayList<>(), radio = new ArrayList<>();
		for (MediaLib.PlayableItem pi : channels) {
			String name = pi.getName();
			if ((name == null) || (!nq.isEmpty() && !norm(name).contains(nq))) continue;
			boolean r = isRadio(pi);
			List<View> to = r ? radio : tv;
			if (to.size() >= 60) continue;
			to.add(YoldaKit.row(c, r ? R.drawable.yi_volume : R.drawable.yi_tv, YoldaKit.accent(c), name, r ? "Radyo" : "TV",
					YoldaKit.chevron(c), v -> playChannel(pi)));
		}
		results.removeAllViews();
		if (tv.isEmpty() && radio.isEmpty()) {
			message(channels.isEmpty() ? "Kanal bulunamadı. Ayarlar → Eklentiler → TV açık olmalı." : "Bu adla kanal yok");
			return;
		}
		if (!tv.isEmpty()) {
			section("TV");
			results.addView(YoldaKit.list(c, tv), new LinearLayout.LayoutParams(-1, -2));
		}
		if (!radio.isEmpty()) {
			section("Radyo");
			results.addView(YoldaKit.list(c, radio), new LinearLayout.LayoutParams(-1, -2));
		}
	}

	private static boolean isRadio(MediaLib.PlayableItem pi) {
		MediaLib.BrowsableItem p = pi.getParent();
		return (p != null) && "Radyo".equals(p.getName());
	}

	static String norm(String s) {
		return s.toLowerCase(new Locale("tr")).replace('ı', 'i').replace('ş', 's').replace('ğ', 'g')
				.replace('ü', 'u').replace('ö', 'o').replace('ç', 'c').trim();
	}

	// ---- araçta açma ----

	private void playSong(List<YtMusic.Track> list, int idx) {
		MainActivityDelegate c = car();
		if (c == null) {
			gone();
			return;
		}
		YtMusic.Track tr = list.get(idx);
		YoldaLog.add("Kumanda: şarkı araçta açılıyor: " + tr.title());
		MusicFragment.playTracks(c, list, idx);
		sent("“" + tr.title() + "” araçta çalıyor", c, tr.title());
	}

	private void enqueue(YtMusic.Track tr) {
		MainActivityDelegate c = car();
		if (c == null) {
			gone();
			return;
		}
		if (YoldaMusicPlayer.enqueue(c, tr)) {
			YoldaLog.add("Kumanda: sıraya eklendi: " + tr.title());
			sent("“" + tr.title() + "” sıraya eklendi, çalan bitince gelecek", c, "Sıraya eklendi: " + tr.title());
		} else {
			playSong(Collections.singletonList(tr), 0); // çalan müzik yok: hemen çal
		}
	}

	private void playVideo(YtMusic.Track tr) {
		MainActivityDelegate c = car();
		if (c == null) {
			gone();
			return;
		}
		YoldaLog.add("Kumanda: video araçta açılıyor: " + tr.title());
		MusicFragment.releaseYoutube(); // müzik bu sayfayı bıraksın
		String url = "https://m.youtube.com/watch?v=" + tr.id();
		try {
			Object f = c.showFragment(R.id.youtube_fragment);
			if (f == null) throw new IllegalStateException("YouTube sayfası açılamadı");
			try {
				f.getClass().getMethod("loadVideo", String.class).invoke(f, url);
			} catch (NoSuchMethodException nm) {
				f.getClass().getMethod("loadUrl", String.class).invoke(f, url);
			}
			sent("“" + tr.title() + "” araçta açılıyor", c, tr.title());
		} catch (Throwable ex) {
			YoldaLog.add("Kumanda: video açılamadı: " + ex);
			sentNote.setText("Video araçta açılamadı");
			sentNote.setVisibility(VISIBLE);
		}
	}

	private void playChannel(MediaLib.PlayableItem pi) {
		MainActivityDelegate c = car();
		if (c == null) {
			gone();
			return;
		}
		YoldaLog.add("Kumanda: kanal araçta açılıyor: " + pi.getName());
		try {
			if (c.getBody() != null) c.getBody().playItem(pi);
			else c.getMediaSessionCallback().playItem(pi, 0);
			sent("“" + pi.getName() + "” araçta açılıyor", c, pi.getName());
		} catch (Throwable ex) {
			YoldaLog.add("Kumanda: kanal açılamadı: " + ex);
			sentNote.setText("Kanal araçta açılamadı");
			sentNote.setVisibility(VISIBLE);
		}
	}

	/** Gönderildi: telefonda onay satırı, araçta kısa bildirim. */
	private void sent(String phoneText, MainActivityDelegate c, String what) {
		sentNote.setText(phoneText);
		sentNote.setVisibility(VISIBLE);
		try {
			YoldaStyle.toast(c.getContext(), "Telefondan: " + what);
		} catch (Throwable ignore) {
		}
		postDelayed(this::refreshNow, 1000);
		postDelayed(this::refreshNow, 3000);
	}

	/** Araç ekranı bu arada kapandı. */
	private void gone() {
		YoldaLog.add("Kumanda: araç ekranı bağlı değil");
		sync(phone);
	}

	private void hideKeyboard() {
		try {
			InputMethodManager imm = (InputMethodManager) getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
			if (imm != null) imm.hideSoftInputFromWindow(input.getWindowToken(), 0);
			input.clearFocus();
		} catch (Throwable ignore) {
		}
	}

	// ---- testler ----

	@VisibleForTesting
	void searchForTest(int tab, String q) {
		if (this.tab != tab) {
			this.tab = tab;
			showTabs();
		}
		input.setText(q);
		search(true);
	}

	/** Sonuç satırı sayısı (dokunulabilir satırlar). */
	@VisibleForTesting
	int rowsForTest() {
		return countRows(results);
	}

	private static int countRows(View v) {
		if (v instanceof LinearLayout l && l.isClickable() && (l.getContentDescription() != null)) return 1;
		if (!(v instanceof ViewGroup g)) return 0;
		int n = 0;
		for (int i = 0; i < g.getChildCount(); i++) n += countRows(g.getChildAt(i));
		return n;
	}

	/** İlk sonuç satırına dokun. */
	@VisibleForTesting
	boolean clickFirstForTest() {
		View r = firstRow(results);
		return (r != null) && r.performClick();
	}

	@Nullable
	private static View firstRow(View v) {
		if (v instanceof LinearLayout l && l.isClickable() && (l.getContentDescription() != null)) return l;
		if (!(v instanceof ViewGroup g)) return null;
		for (int i = 0; i < g.getChildCount(); i++) {
			View r = firstRow(g.getChildAt(i));
			if (r != null) return r;
		}
		return null;
	}

	@VisibleForTesting
	CharSequence nowTitleForTest() {
		return nowTitle.getText();
	}

	@VisibleForTesting
	CharSequence sentForTest() {
		return (sentNote.getVisibility() == VISIBLE) ? sentNote.getText() : "";
	}

	@VisibleForTesting
	static void resetForTest() {
		testCar = null;
		dismissed = false;
	}

	@VisibleForTesting
	static void dismissForTest(MainActivityDelegate p) {
		dismissed = true;
		sync(p);
	}

	@VisibleForTesting
	static boolean pillShownForTest(MainActivityDelegate p) {
		View host = p.findViewById(R.id.main_activity);
		if (!(host instanceof ViewGroup g)) return false;
		for (int i = 0; i < g.getChildCount(); i++) {
			if ("yolda_remote_pill".equals(g.getChildAt(i).getTag())) return true;
		}
		return false;
	}

	@VisibleForTesting
	static boolean clickPillForTest(MainActivityDelegate p) {
		View host = p.findViewById(R.id.main_activity);
		if (!(host instanceof ViewGroup g)) return false;
		for (int i = 0; i < g.getChildCount(); i++) {
			if ("yolda_remote_pill".equals(g.getChildAt(i).getTag())) return g.getChildAt(i).performClick();
		}
		return false;
	}
}
