package me.aap.fermata.ui.fragment;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.AudioManager;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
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
import androidx.core.content.ContextCompat;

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
import me.aap.fermata.ui.view.YoldaNowPlaying;
import me.aap.fermata.ui.view.YoldaSeekLine;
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

	static final int TAB_MUSIC = 0, TAB_VIDEO = 1, TAB_TV = 2, TAB_NAV = 3, TAB_FAVS = 4;
	private static final String[] TABS = {"Müzik", "Video", "TV · Radyo", "Yol", "Favoriler"};
	/** Dar telefonda beş sekme tek satıra sığsın diye kısa adlar (kayan çiplerde Yol / Favoriler görünmüyordu). */
	private static final String[] TABS_SHORT = {"Müzik", "Video", "TV", "Yol", "Favori"};

	private final MainActivityDelegate phone;
	private final LinearLayout col, results;
	private final FrameLayout tabsBox;
	private final EditText input;
	private final TextView nowTitle, nowSub, sentNote;
	private final ImageView playBtn, favBtn, cover, micBtn;
	private final LinearLayout times;
	private final YoldaSeekLine seek;
	private final TextView posTxt, durTxt, volTxt, queueRow;
	private int tab = TAB_MUSIC;
	private int seq;
	/** Sonuç alanında sıra gösteriliyor (sekmeden bağımsız). */
	private boolean queueMode;
	/** İlerleme çubuğu: süre (ms) ve sitede mi çalıyor. */
	private long progDur;
	/** Son çizilen durum: değişmeyen simge / yazı yeniden kurulmaz (2 sn'de bir yenilenir, araç günlüğü 13 Ara). */
	private int playIcon, favIconShown, favVis = -1;
	@Nullable
	private String favKey, posShown, durShown;
	private boolean favCached;
	private long favAt;
	/** Kanal adlarının aramaya hazır (küçük harf, Türkçe harfsiz) hâli: her harfte yeniden hesaplanmaz. */
	@Nullable
	private String[] channelNorm;
	private boolean progWeb;
	@Nullable
	private String coverKey, guideKey;
	@Nullable
	private SpeechRecognizer rec;
	private final Runnable tick = new Runnable() {
		@Override
		public void run() {
			if (!isAttachedToWindow()) return;
			try {
				MainActivityDelegate c = car();
				if (c != null) updateProgress(c);
				if ((tab == TAB_NAV) && !queueMode && (rec == null) && input.getText().toString().trim().isEmpty()) {
					String k = guideKey(YoldaMapsNav.guide());
					if (!k.equals(guideKey)) showDefault();
				}
			} catch (Throwable ex) {
				Log.w("Kumanda: ilerleme: ", ex);
			}
			postDelayed(this, 1000);
		}
	};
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

	/** Son açılan telefon ekranı (kapandıysa null). */
	@Nullable
	static MainActivityDelegate phone() {
		MainActivityDelegate p = phoneRef.get();
		return YoldaMusicPlayer.alive(p) ? p : null;
	}

	/** Bağlı araç ekranı (yoksa null). */
	@Nullable
	static MainActivityDelegate car() {
		MainActivityDelegate t = testCar;
		if (t != null) return t;
		MainActivityDelegate c = carRef.get();
		return YoldaMusicPlayer.alive(c) ? c : null;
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

	/** Telefon kumandası ekranı kaplıyor mu (video kalite düğmesi gibi üst katmanlar o sırada gösterilmez). */
	public static boolean isShown(MainActivityDelegate p) {
		return find(p) != null;
	}

	private static void show(MainActivityDelegate p) {
		View host = p.findViewById(R.id.main_activity);
		if (!(host instanceof ConstraintLayout cl)) return;
		YoldaRemote r = new YoldaRemote(p);
		ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(0, 0);
		lp.startToStart = lp.endToEnd = lp.topToTop = lp.bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID;
		r.setElevation(YoldaKit.dp(p.getContext(), 40));
		cl.addView(r, lp);
		me.aap.fermata.ui.view.YoldaQualityPill.update(p); // "HD 480p ▾" kumanda başlığına binmesin
		YoldaLog.add("Telefon kumandası açıldı (araç ekranı bağlı)");
	}

	private static void hide(MainActivityDelegate p) {
		YoldaRemote r = find(p);
		if (r == null) return;
		r.hideKeyboard();
		if (r.getParent() instanceof ViewGroup g) g.removeView(r);
		me.aap.fermata.ui.view.YoldaQualityPill.update(p);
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

		// araçta çalan: kapak, ad, favori; ilerleme; düğmeler; ses; sıra
		LinearLayout now = YoldaKit.card(c, 14, 20);
		now.addView(YoldaKit.label(c, "Araçta çalıyor"));
		LinearLayout info = YoldaKit.hbox(c);
		info.setGravity(Gravity.CENTER_VERTICAL);
		cover = new ImageView(c);
		cover.setScaleType(ImageView.ScaleType.CENTER_CROP);
		cover.setBackground(YoldaKit.fill(c, 0x33FFFFFF, 14));
		cover.setClipToOutline(true);
		cover.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
		info.addView(cover, new LinearLayout.LayoutParams(YoldaKit.dp(c, 56), YoldaKit.dp(c, 56)));
		LinearLayout names = YoldaKit.vbox(c);
		nowTitle = YoldaKit.one(c, "", 18, true, t.ink);
		names.addView(nowTitle, new LinearLayout.LayoutParams(-1, -2));
		nowSub = YoldaKit.one(c, "", 13, false, t.muted);
		names.addView(nowSub, new LinearLayout.LayoutParams(-1, -2));
		LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(0, -2, 1f);
		np.leftMargin = np.rightMargin = YoldaKit.dp(c, 12);
		info.addView(names, np);
		favBtn = YoldaKit.round(c, R.drawable.yi_star_border, "Favorilere ekle", YoldaKit.Kind.GHOST, 44, v -> toggleFav());
		info.addView(favBtn, new LinearLayout.LayoutParams(YoldaKit.dp(c, 44), YoldaKit.dp(c, 44)));
		LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(-1, -2);
		ilp.topMargin = YoldaKit.dp(c, 10);
		now.addView(info, ilp);

		times = YoldaKit.hbox(c);
		times.setGravity(Gravity.CENTER_VERTICAL);
		posTxt = YoldaKit.one(c, "0:00", 12, false, t.muted);
		durTxt = YoldaKit.one(c, "0:00", 12, false, t.muted);
		seek = new YoldaSeekLine(c);
		seek.setContentDescription("İlerleme: sürükleyerek araçta sar");
		seek.setListener(new YoldaSeekLine.Listener() {
			@Override
			public void onDrag(float f) {
				if (progDur > 0) posTxt.setText(MusicFragment.fmt((long) (progDur * f) / 1000));
			}

			@Override
			public void onSeek(float f) {
				seekTo(f);
			}
		});
		times.addView(posTxt);
		LinearLayout.LayoutParams sk = new LinearLayout.LayoutParams(0, YoldaKit.dp(c, 40), 1f);
		sk.leftMargin = sk.rightMargin = YoldaKit.dp(c, 6);
		times.addView(seek, sk);
		times.addView(durTxt);
		times.setVisibility(GONE);
		LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(-1, -2);
		tlp.topMargin = YoldaKit.dp(c, 6);
		now.addView(times, tlp);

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
		cp.topMargin = YoldaKit.dp(c, 8);
		now.addView(ctl, cp);

		// araç sesi
		LinearLayout vol = YoldaKit.hbox(c);
		vol.setGravity(Gravity.CENTER_VERTICAL);
		View down = YoldaKit.pill(c, "−", YoldaKit.Kind.GHOST, R.drawable.yi_volume, v -> volume(-1));
		down.setContentDescription("Sesi kıs");
		vol.addView(down, new LinearLayout.LayoutParams(-2, YoldaKit.dp(c, 44)));
		volTxt = YoldaKit.one(c, "", 13, true, t.muted);
		volTxt.setGravity(Gravity.CENTER);
		vol.addView(volTxt, new LinearLayout.LayoutParams(0, -2, 1f));
		View up = YoldaKit.pill(c, "+", YoldaKit.Kind.GHOST, R.drawable.yi_volume, v -> volume(1));
		up.setContentDescription("Sesi aç");
		vol.addView(up, new LinearLayout.LayoutParams(-2, YoldaKit.dp(c, 44)));
		LinearLayout.LayoutParams vp = new LinearLayout.LayoutParams(-1, -2);
		vp.topMargin = YoldaKit.dp(c, 12);
		now.addView(vol, vp);

		// sıradakiler
		queueRow = YoldaKit.one(c, "", 14, true, t.ink);
		queueRow.setBackground(YoldaKit.fill(c, 0x1FFFFFFF, 14));
		queueRow.setPadding(YoldaKit.dp(c, 14), 0, YoldaKit.dp(c, 14), 0);
		queueRow.setGravity(Gravity.CENTER_VERTICAL);
		queueRow.setClickable(true);
		queueRow.setFocusable(true);
		queueRow.setOnClickListener(v -> showQueue());
		queueRow.setVisibility(GONE);
		LinearLayout.LayoutParams qp = new LinearLayout.LayoutParams(-1, YoldaKit.dp(c, 44));
		qp.topMargin = YoldaKit.dp(c, 10);
		now.addView(queueRow, qp);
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
				if (rec != null) return; // sesle aramada kutu boşaltılırken aranmasın
				postDelayed(debounce, ((tab == TAB_TV) || (tab == TAB_FAVS)) ? 150 : (tab == TAB_NAV) ? 450 : 900);
			}
		});
		LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(0, YoldaKit.dp(c, 52), 1f);
		ip.leftMargin = YoldaKit.dp(c, 8);
		box.addView(input, ip);
		micBtn = YoldaKit.round(c, R.drawable.yi_mic, "Sesle ara", YoldaKit.Kind.GHOST, 40, v -> toggleVoice());
		LinearLayout.LayoutParams mcp = new LinearLayout.LayoutParams(YoldaKit.dp(c, 40), YoldaKit.dp(c, 40));
		mcp.rightMargin = YoldaKit.dp(c, 6);
		box.addView(micBtn, mcp);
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
		java.util.function.IntConsumer pick = k -> {
			if ((k == tab) && !queueMode) return;
			tab = k;
			queueMode = false;
			showTabs();
			search(false);
		};
		// beş sekme hep görünür: dar telefonda kısa adlar ve sığmazsa küçülen yazı
		boolean narrow = getResources().getConfiguration().screenWidthDp < 520;
		LinearLayout seg = YoldaKit.segmented(getContext(), narrow ? TABS_SHORT : TABS, queueMode ? -1 : tab, pick);
		for (int i = 0; i < seg.getChildCount(); i++) {
			if (!(seg.getChildAt(i) instanceof TextView tv)) continue;
			YoldaKit.shrinkable(tv); // tek satır ama yatay kaymaz: otomatik küçülme çalışsın
			androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(tv, 11, 15, 1,
					android.util.TypedValue.COMPLEX_UNIT_SP);
		}
		tabsBox.addView(seg, new LayoutParams(-1, -2));
		if (rec == null) input.setHint(hint());
	}

	private String hint() {
		return switch (tab) {
			case TAB_VIDEO -> "Video ara"; // kumanda arama kutusu ~16 harf alıyor; uzun ipuçları kesiliyordu
			case TAB_TV -> "Kanal, radyo ara";
			case TAB_NAV -> "Nereye gidelim?";
			case TAB_FAVS -> "Favorilerde ara";
			default -> "Şarkı, sanatçı";
		};
	}

	@Override
	protected void onAttachedToWindow() {
		super.onAttachedToWindow();
		removeCallbacks(tick);
		postDelayed(tick, 1000);
	}

	@Override
	protected void onDetachedFromWindow() {
		removeCallbacks(tick);
		stopVoice();
		super.onDetachedFromWindow();
	}

	/** Araçta çalanı ve oynat / duraklat simgesini güncelle. */
	void refreshNow() {
		MainActivityDelegate c = car();
		if (c == null) return;
		String title = null, sub = null;
		boolean playing = false;
		String img = null;
		int icon = R.drawable.yi_music;
		try {
			MediaSessionCallback cb = c.getMediaSessionCallback();
			playing = cb.isPlaying();
			MediaLib.PlayableItem pi = c.getCurrentPlayable();
			YtMusic.Track tr = (YoldaMusicPlayer.playingViaYoutube() || (pi instanceof YtMusicItem)) ? YoldaMusicPlayer.current() : null;
			if (tr != null) {
				title = tr.title();
				sub = (tr.artist() != null) ? tr.artist() : "Müzik";
				img = tr.thumb();
			} else if (pi != null) {
				icon = pi.isVideo() ? R.drawable.yi_tv : pi.isStream() ? R.drawable.yi_live : R.drawable.yi_music;
				title = pi.getName();
				if ((title == null) || title.startsWith("http")) title = "YouTube";
				sub = pi.isVideo() ? (pi.isStream() ? "Canlı yayın" : "Video") : (pi.isStream() ? "Radyo" : "Ses");
			}
		} catch (Throwable ex) {
			Log.w("Kumanda: çalan okunamadı: ", ex);
		}
		if (title == null) {
			title = "Çalan yok"; // dar telefonda "Araçta bir şey…" diye kesiliyordu
			sub = "Aşağıdan bir şey seç";
		}
		if (!title.contentEquals(nowTitle.getText())) nowTitle.setText(title);
		if (!sub.contentEquals(nowSub.getText())) nowSub.setText(sub);
		int pIcon = playing ? R.drawable.yi_pause : R.drawable.yi_play;
		if (pIcon != playIcon) {
			playIcon = pIcon;
			playBtn.setImageResource(pIcon);
			playBtn.setContentDescription(playing ? "Duraklat" : "Oynat");
		}
		showCover(c, img, icon, title);
		String[] fe = favEntry(c);
		// favoriler kayıttan yalnız çalan değişince (ya da ★ basılınca) okunur
		String fk = (fe != null) ? (fe[0] + '\n' + fe[2]) : null;
		long now = android.os.SystemClock.elapsedRealtime();
		if (((favKey == null) ? (fk != null) : !favKey.equals(fk)) || (now - favAt > 10_000)) { // başka yerde değişmiş olabilir
			favKey = fk;
			favAt = now;
			favCached = (fe != null) && YoldaFavs.contains(getContext(), fe[0], fe[2]);
		}
		boolean fav = favCached;
		int fv = (fe != null) ? VISIBLE : INVISIBLE;
		if (fv != favVis) {
			favVis = fv;
			favBtn.setVisibility(fv);
		}
		int fi = fav ? R.drawable.yi_star : R.drawable.yi_star_border;
		if (fi != favIconShown) {
			favIconShown = fi;
			favBtn.setImageResource(fi);
			favBtn.setContentDescription(fav ? "Favorilerden çıkar" : "Favorilere ekle");
		}
		updateVolume();
		updateQueueRow(c);
		updateProgress(c);
	}

	/** Kapak (şarkıda) ya da tür simgesi (kanal, radyo, boşta). */
	private void showCover(MainActivityDelegate c, @Nullable String img, int icon, String title) {
		String key = (img != null) ? img : ("i" + icon + title);
		if (key.equals(coverKey)) return;
		coverKey = key;
		int pad = YoldaKit.dp(getContext(), 14);
		cover.setPadding(pad, pad, pad, pad);
		cover.setImageResource(icon);
		cover.setImageTintList(android.content.res.ColorStateList.valueOf(YoldaKit.accent(getContext())));
		if (img == null) return;
		c.getLib().getBitmap(img, true, true).main().onCompletion((bmp, err) -> {
			if ((bmp == null) || !key.equals(coverKey)) return;
			cover.setPadding(0, 0, 0, 0);
			cover.setImageTintList(null);
			cover.setImageBitmap(bmp);
		});
	}

	/** İlerleme: sitede çalan şarkıda sayfadan, oynatıcıda motordan; canlı yayında gizli. */
	private void updateProgress(MainActivityDelegate c) {
		long p = 0, d = 0;
		boolean web = false;
		try {
			double[] wp = YoldaMusicPlayer.webProgress();
			if (wp != null) {
				web = true;
				p = (long) (wp[0] * 1000);
				d = (long) (wp[1] * 1000);
			} else if (!YoldaMusicPlayer.playingViaYoutube()) {
				MediaSessionCallback cb = c.getMediaSessionCallback();
				MediaLib.PlayableItem pi = c.getCurrentPlayable();
				var eng = cb.getEngine();
				if ((pi != null) && (eng != null) && eng.canSeek()) {
					d = YoldaNowPlaying.durationOf(pi);
					p = YoldaNowPlaying.positionOf(cb);
				}
			}
		} catch (Throwable ex) {
			d = 0;
		}
		progDur = d;
		progWeb = web;
		int vis = (d > 0) ? VISIBLE : GONE;
		if (times.getVisibility() != vis) times.setVisibility(vis);
		if ((d <= 0) || seek.isDragging()) return;
		seek.setProgress(Math.min(1f, p / (float) d));
		String ps = MusicFragment.fmt(p / 1000), ds = MusicFragment.fmt(d / 1000);
		if (!ps.equals(posShown)) {
			posShown = ps;
			posTxt.setText(ps);
		}
		if (!ds.equals(durShown)) {
			durShown = ds;
			durTxt.setText(ds);
		}
	}

	private void seekTo(float f) {
		MainActivityDelegate c = car();
		long d = progDur;
		if ((c == null) || (d <= 0)) return;
		long to = (long) (d * Math.max(0f, Math.min(1f, f)));
		try {
			if (progWeb) YoldaMusicPlayer.seekWeb(to / 1000.0);
			else c.getMediaSessionCallback().onSeekTo(to);
			YoldaLog.add("Kumanda: " + MusicFragment.fmt(to / 1000) + " konumuna sarıldı");
		} catch (Throwable ex) {
			YoldaLog.add("Kumanda: sarılamadı: " + ex);
		}
		postDelayed(() -> {
			MainActivityDelegate cc = car();
			if (cc != null) updateProgress(cc);
		}, 600);
	}

	// ---- ses ----

	@Nullable
	private AudioManager audio() {
		return (AudioManager) getContext().getApplicationContext().getSystemService(Context.AUDIO_SERVICE);
	}

	/** Araçta çalan ses (aynı telefon, aynı müzik akışı): -1 kıs, 1 aç. */
	private void volume(int dir) {
		AudioManager am = audio();
		if (am == null) return;
		try {
			am.adjustStreamVolume(AudioManager.STREAM_MUSIC, (dir > 0) ? AudioManager.ADJUST_RAISE : AudioManager.ADJUST_LOWER, 0);
			YoldaLog.add("Kumanda: ses " + ((dir > 0) ? "açıldı" : "kısıldı") + " (%" + volumePct(am) + ")");
		} catch (Throwable ex) { // "Rahatsız etme" açıkken sesi değiştirmek yasak olabilir
			YoldaLog.add("Kumanda: ses değiştirilemedi: " + ex);
		}
		updateVolume();
	}

	private static int volumePct(AudioManager am) {
		int max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
		return (max <= 0) ? 0 : Math.round(100f * am.getStreamVolume(AudioManager.STREAM_MUSIC) / max);
	}

	private void updateVolume() {
		AudioManager am = audio();
		String s = (am == null) ? "" : ("Ses %" + volumePct(am));
		if (!s.contentEquals(volTxt.getText())) volTxt.setText(s);
	}

	// ---- favori ----

	/** Çalanın favori karşılığı (tür, ad, veri, logo); eklenemeyen içerikte null. */
	@Nullable
	private static String[] favEntry(MainActivityDelegate c) {
		try {
			YtMusic.Track tr = YoldaMusicPlayer.playingViaYoutube() ? YoldaMusicPlayer.current() : null;
			if (tr != null) {
				return new String[]{YoldaFavs.SONG, tr.title() + ((tr.artist() != null) ? " · " + tr.artist() : ""),
						YoldaFavs.songData(tr), tr.thumb()};
			}
			MediaLib.PlayableItem op = MediaSessionCallback.yoldaOpeningItem();
			return YoldaFavs.entryOf((op != null) ? op : c.getCurrentPlayable());
		} catch (Throwable ex) {
			return null;
		}
	}

	private void toggleFav() {
		MainActivityDelegate c = car();
		if (c == null) {
			gone();
			return;
		}
		String[] e = favEntry(c);
		if (e == null) return;
		Context ctx = getContext();
		if (YoldaFavs.contains(ctx, e[0], e[2])) {
			YoldaFavs.remove(ctx, e[0], e[2]);
			note("“" + e[1] + "” favorilerden çıkarıldı");
		} else {
			YoldaFavs.add(ctx, e[0], e[1], e[2], e[3]);
			note("★ “" + e[1] + "” favorilere eklendi");
		}
		favKey = null; // yeniden okunsun
		YoldaLog.add("Kumanda: favori değişti: " + e[1]);
		refreshNow();
		if ((tab == TAB_FAVS) && !queueMode) search(false);
	}

	// ---- sıra ----

	private void updateQueueRow(MainActivityDelegate c) {
		YoldaMusicPlayer.Queue q = YoldaMusicPlayer.queueOf(c);
		int n = (q == null) ? 0 : (q.list().size() - q.index() - 1);
		if ((n <= 0) || (q.index() < 0)) {
			if (queueRow.getVisibility() != GONE) queueRow.setVisibility(GONE);
			return;
		}
		StringBuilder sb = new StringBuilder("Sırada ").append(n).append(" şarkı · ");
		for (int i = q.index() + 1; (i < q.list().size()) && (i <= q.index() + 2); i++) {
			if (i > q.index() + 1) sb.append(", ");
			sb.append(q.list().get(i).title());
		}
		String s = sb.append("  ›").toString();
		if (!s.contentEquals(queueRow.getText())) queueRow.setText(s);
		if (queueRow.getVisibility() != VISIBLE) queueRow.setVisibility(VISIBLE);
	}

	/** Sonuç alanında sıra: dokun çal, ↑ ↓ ile yer değiştir, ✕ ile çıkar. */
	private void showQueue() {
		MainActivityDelegate c = car();
		if (c == null) {
			gone();
			return;
		}
		seq++;
		queueMode = true;
		showTabs();
		hideKeyboard();
		YoldaMusicPlayer.Queue q = YoldaMusicPlayer.queueOf(c);
		if ((q == null) || (q.index() < 0) || (q.index() >= q.list().size())) {
			message("Sıra yok: araçta şarkı çalınca burada görünür");
			return;
		}
		Context ctx = getContext();
		List<YtMusic.Track> l = q.list();
		results.removeAllViews();
		section("Sıra");
		List<View> rows = new ArrayList<>();
		int end = Math.min(l.size(), q.index() + 31);
		for (int i = q.index(); i < end; i++) {
			int k = i;
			YtMusic.Track tr = l.get(i);
			View right;
			View.OnClickListener click = null;
			if (i == q.index()) {
				right = YoldaKit.one(ctx, "Çalıyor", 13, true, YoldaKit.accent(ctx));
			} else {
				LinearLayout r = YoldaKit.hbox(ctx);
				if (i > q.index() + 1) r.addView(qBtn(ctx, R.drawable.yi_up, "Yukarı al: " + tr.title(), v -> moveQueued(tr, k, -1)), qlp(ctx, false));
				if (i < l.size() - 1) r.addView(qBtn(ctx, R.drawable.yi_down, "Aşağı al: " + tr.title(), v -> moveQueued(tr, k, 1)), qlp(ctx, r.getChildCount() > 0));
				r.addView(qBtn(ctx, R.drawable.yi_close, "Sıradan çıkar: " + tr.title(), v -> removeQueued(tr, k)), qlp(ctx, r.getChildCount() > 0));
				right = r;
				click = v -> playFromQueue(tr, k);
			}
			rows.add(YoldaKit.row(ctx, R.drawable.yi_music, YoldaKit.accent(ctx), tr.title(), songSub(tr), right, click));
		}
		results.addView(YoldaKit.list(ctx, rows), new LinearLayout.LayoutParams(-1, -2));
	}

	private static ImageView qBtn(Context c, int icon, String desc, View.OnClickListener click) {
		return YoldaKit.round(c, icon, desc, YoldaKit.Kind.GHOST, 38, click);
	}

	private static LinearLayout.LayoutParams qlp(Context c, boolean gap) {
		LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(YoldaKit.dp(c, 38), YoldaKit.dp(c, 38));
		if (gap) lp.leftMargin = YoldaKit.dp(c, 6);
		return lp;
	}

	/** Sıra bu arada ilerlediyse (şarkı bitti) dokunulan satır başka şarkıya denk gelebilir: kimliğiyle doğrulanır. */
	@Nullable
	private YoldaMusicPlayer.Queue checkedQueue(YtMusic.Track tr, int k) {
		MainActivityDelegate c = car();
		if (c == null) {
			gone();
			return null;
		}
		YoldaMusicPlayer.Queue q = YoldaMusicPlayer.queueOf(c);
		if ((q == null) || (k <= q.index()) || (k >= q.list().size()) || !q.list().get(k).id().equals(tr.id())) {
			showQueue(); // sıra değişmiş: güncelini göster
			return null;
		}
		return q;
	}

	private void moveQueued(YtMusic.Track tr, int k, int dir) {
		YoldaMusicPlayer.Queue q = checkedQueue(tr, k);
		if (q == null) return;
		int to = k + dir;
		if ((to <= q.index()) || (to >= q.list().size())) return;
		try {
			Collections.swap(q.list(), k, to);
			YoldaLog.add("Kumanda: sırada yer değişti: " + tr.title());
		} catch (Throwable ex) {
			note("Sıra değiştirilemedi");
		}
		showQueue();
		refreshNow();
	}

	private void removeQueued(YtMusic.Track tr, int k) {
		YoldaMusicPlayer.Queue q = checkedQueue(tr, k);
		if (q == null) return;
		try {
			q.list().remove(k);
			YoldaLog.add("Kumanda: sıradan çıkarıldı: " + tr.title());
			note("“" + tr.title() + "” sıradan çıkarıldı");
		} catch (Throwable ex) {
			note("Sıra değiştirilemedi");
		}
		showQueue();
		refreshNow();
	}

	private void playFromQueue(YtMusic.Track tr, int k) {
		YoldaMusicPlayer.Queue q = checkedQueue(tr, k);
		if (q == null) return;
		playSong(new ArrayList<>(q.list()), k);
		postDelayed(() -> {
			if (queueMode && isAttachedToWindow()) showQueue();
		}, 1500);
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
		queueMode = false;
		if (tab == TAB_TV) {
			showChannels(q, my);
			return;
		}
		if (tab == TAB_FAVS) {
			showFavs(q);
			return;
		}
		if (tab == TAB_NAV) {
			if (q.length() < 2) showDefault();
			else showPlaces(q, my, explicit);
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
		} else if (tab == TAB_NAV) {
			showNavHome();
		} else if (tab == TAB_FAVS) {
			showFavs("");
		} else {
			showChannels("", seq);
		}
	}

	// ---- yol ----

	private static String guideKey(@Nullable YoldaMapsNav.Guide g) {
		return (g == null) ? "" : (g.dist() + "|" + g.street() + "|" + g.eta());
	}

	/** Yol sekmesi boşken: araçtaki rota (varsa), Ev / İş ve son gidilenler. */
	private void showNavHome() {
		Context c = getContext();
		results.removeAllViews();
		YoldaMapsNav.Guide g = YoldaMapsNav.guide();
		guideKey = guideKey(g);
		if (g != null) {
			LinearLayout card = YoldaKit.card(c, 14, 20);
			card.addView(YoldaKit.label(c, "Araçta rota"));
			LinearLayout r = YoldaKit.hbox(c);
			r.setGravity(Gravity.CENTER_VERTICAL);
			if (g.arrow() != null) {
				ImageView a = new ImageView(c);
				a.setImageBitmap(g.arrow());
				a.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
				LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(YoldaKit.dp(c, 48), YoldaKit.dp(c, 48));
				ap.rightMargin = YoldaKit.dp(c, 12);
				r.addView(a, ap);
			}
			LinearLayout tx = YoldaKit.vbox(c);
			tx.addView(YoldaKit.one(c, g.dist(), 22, true, YoldaKit.theme(c).ink));
			if ((g.street() != null) && !g.street().isEmpty())
				tx.addView(YoldaKit.text(c, g.street(), 14, false, YoldaKit.theme(c).muted));
			r.addView(tx, new LinearLayout.LayoutParams(0, -2, 1f));
			LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, -2);
			rp.topMargin = YoldaKit.dp(c, 8);
			card.addView(r, rp);
			if (g.eta() != null) {
				LinearLayout.LayoutParams ep = new LinearLayout.LayoutParams(-1, -2);
				ep.topMargin = YoldaKit.dp(c, 8);
				card.addView(YoldaKit.text(c, g.eta(), 14, true, YoldaKit.theme(c).ink), ep);
			}
			results.addView(card, new LinearLayout.LayoutParams(-1, -2));
		}
		List<View> rows = new ArrayList<>();
		String home = NavFragment.savedPlace(c, "nav_home"), work = NavFragment.savedPlace(c, "nav_work");
		if (home != null) rows.add(placeRow(c, R.drawable.yi_home_fill, "Ev", home, home));
		if (work != null) rows.add(placeRow(c, R.drawable.yi_work, "İş", work, work));
		for (String r : NavFragment.recent(c)) {
			if (r.equals(home) || r.equals(work)) continue;
			rows.add(placeRow(c, R.drawable.yi_history, r, "Son gidilen", r));
		}
		if (rows.isEmpty()) {
			if (g == null) message("Gidilecek yeri yaz ya da söyle; yol tarifi araç ekranında açılır");
			return;
		}
		section("Yerler");
		results.addView(YoldaKit.list(c, rows), new LinearLayout.LayoutParams(-1, -2));
	}

	private View placeRow(Context c, int icon, String title, @Nullable String sub, String dest) {
		LinearLayout box = YoldaKit.hbox(c); // satır sağ öğeyi wrap_content ekler: yuvarlak düğme kutuda sabit ölçüde
		box.addView(YoldaKit.round(c, R.drawable.yi_nav, "Araçta yol tarifi: " + title, YoldaKit.Kind.ACCENT, 44,
				v -> navigate(dest, title)), new LinearLayout.LayoutParams(YoldaKit.dp(c, 44), YoldaKit.dp(c, 44)));
		return YoldaKit.row(c, icon, YoldaKit.accent(c), title, sub, box, v -> navigate(dest, title));
	}

	/** Yazılan yer: önce yazının kendisi ve eşleşen kayıtlı yerler (ağsız), sonra internetten öneriler. */
	private void showPlaces(String q, int my, boolean explicit) {
		Context c = getContext();
		if (explicit) hideKeyboard();
		List<YoldaPlaceSuggest.Suggestion> loc = YoldaPlaceSuggest.local(q, NavFragment.recent(c),
				NavFragment.savedPlace(c, "nav_home"), NavFragment.savedPlace(c, "nav_work"));
		renderPlaces(q, loc, null, q.length() >= 3);
		if (q.length() < 3) return;
		double la = YoldaRadar.lat, lo = YoldaRadar.lon;
		me.aap.utils.function.CheckedSupplier<List<YoldaPlaceSuggest.Suggestion>, Throwable> job = () -> {
			List<YoldaPlaceSuggest.Suggestion> l = null;
			try {
				l = YoldaPlaceSuggest.fetch(q, la, lo);
			} catch (Throwable ex) {
				Log.d(ex, "Kumanda: yer önerileri alınamadı (Photon)");
			}
			return ((l == null) || l.isEmpty()) ? YoldaPlaceSuggest.geocoderSuggest(c, q, la, lo) : l; // yedek: telefonun adres araması
		};
		App.get().execute(job).main().onCompletion((l, err) -> {
			if ((my != seq) || !isAttachedToWindow()) return;
			if (err != null) Log.d(err, "Kumanda: yer önerileri alınamadı");
			renderPlaces(q, loc, (l != null) ? l : Collections.emptyList(), false);
		});
	}

	private void renderPlaces(String q, List<YoldaPlaceSuggest.Suggestion> loc,
														@Nullable List<YoldaPlaceSuggest.Suggestion> net, boolean loading) {
		Context c = getContext();
		results.removeAllViews();
		List<View> rows = new ArrayList<>();
		rows.add(placeRow(c, R.drawable.yi_search, "“" + q + "”", "Yazdığına yol tarifi", q));
		for (YoldaPlaceSuggest.Suggestion s : loc) {
			int icon = "Ev".equals(s.title()) ? R.drawable.yi_home_fill : "İş".equals(s.title()) ? R.drawable.yi_work : R.drawable.yi_history;
			rows.add(placeRow(c, icon, s.title(), s.sub(), s.dest()));
		}
		if (net != null) {
			for (YoldaPlaceSuggest.Suggestion s : net) {
				if (rows.size() >= 12) break;
				String d = YoldaPlaceSuggest.distance(s.meters());
				String sub = (s.sub() == null) ? "" : s.sub();
				sub = d.isEmpty() ? sub : (sub.isEmpty() ? d : (d + " · " + sub));
				rows.add(placeRow(c, R.drawable.yi_place, s.title(), sub, s.dest()));
			}
		}
		section("Yerler");
		results.addView(YoldaKit.list(c, rows), new LinearLayout.LayoutParams(-1, -2));
		if (loading) {
			LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
			lp.topMargin = YoldaKit.dp(c, 8);
			results.addView(YoldaKit.text(c, "Yakındaki yerler aranıyor…", 13, false, YoldaKit.theme(c).muted), lp);
		}
	}

	private void navigate(String dest, String title) {
		MainActivityDelegate c = car();
		if (c == null) {
			gone();
			return;
		}
		hideKeyboard();
		YoldaLog.add("Kumanda: yol tarifi araçta açılıyor: " + dest);
		boolean ok;
		try {
			ok = NavFragment.navigateFrom(c.getContext(), dest);
		} catch (Throwable ex) {
			YoldaLog.add("Kumanda: yol tarifi açılamadı: " + ex);
			ok = false;
		}
		if (ok) sent("“" + title + "” için yol tarifi araçta açıldı", c, "Yol tarifi: " + title);
		else note("Yol tarifi araçta açılamadı");
	}

	// ---- favoriler ----

	private void showFavs(String q) {
		Context c = getContext();
		String nq = norm(q);
		List<View> rows = new ArrayList<>();
		for (YoldaDeck.Card f : YoldaFavs.load(c)) {
			if (!nq.isEmpty() && !norm(f.title()).contains(nq)) continue;
			rows.add(YoldaKit.row(c, favIcon(f.type()), YoldaKit.accent(c), f.title(), favKind(f.type()), YoldaKit.chevron(c),
					v -> openFav(f)));
		}
		results.removeAllViews();
		if (rows.isEmpty()) {
			message(nq.isEmpty() ? "Henüz favori yok. Araçta çalarken yukarıdaki ☆ ile ekleyebilirsin" : "Bu adla favori yok");
			return;
		}
		section("Favoriler");
		results.addView(YoldaKit.list(c, rows), new LinearLayout.LayoutParams(-1, -2));
	}

	private static int favIcon(String type) {
		return switch (type) {
			case YoldaDeck.TV_CHANNEL -> R.drawable.yi_tv;
			case YoldaDeck.RADIO_CHANNEL, YoldaDeck.RADIO_STREAM -> R.drawable.yi_live;
			case YoldaDeck.YT_CHANNEL -> R.drawable.yi_youtube;
			case YoldaFavs.SONG, YoldaFavs.MUSIC_QUERY -> R.drawable.yi_music;
			default -> R.drawable.yi_globe;
		};
	}

	private static String favKind(String type) {
		return switch (type) {
			case YoldaDeck.TV_CHANNEL -> "TV kanalı";
			case YoldaDeck.RADIO_CHANNEL, YoldaDeck.RADIO_STREAM -> "Radyo";
			case YoldaDeck.YT_CHANNEL -> "YouTube kanalı";
			case YoldaFavs.SONG -> "Şarkı";
			case YoldaFavs.MUSIC_QUERY -> "Müzik";
			default -> "Web sayfası";
		};
	}

	private void openFav(YoldaDeck.Card f) {
		MainActivityDelegate c = car();
		if (c == null) {
			gone();
			return;
		}
		YoldaLog.add("Kumanda: favori araçta açılıyor: " + f.title());
		boolean ok;
		try {
			ok = YoldaDeckFragment.openFavorite(c, f);
		} catch (Throwable ex) {
			YoldaLog.add("Kumanda: favori açılamadı: " + ex);
			ok = false;
		}
		if (ok) sent("“" + f.title() + "” araçta açılıyor", c, f.title());
		else note("Bu favori araçta açılamıyor");
	}

	// ---- sesle arama ----

	/** Telefonun mikrofonuyla dinler; susunca yazıyı arama kutusuna koyup arar. Merhaba Yolda bu sırada susar. */
	private void toggleVoice() {
		if (rec != null) {
			stopVoice();
			note("Dinleme durduruldu");
			return;
		}
		Context ctx = getContext();
		if (ContextCompat.checkSelfPermission(ctx, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
			note("Mikrofon izni yok: Ayarlar → Uygulamalar → Yolda → İzinler → Mikrofon");
			return;
		}
		if (!SpeechRecognizer.isRecognitionAvailable(ctx)) {
			note("Bu telefonda ses tanıma yok");
			return;
		}
		hideKeyboard();
		SpeechRecognizer r;
		try {
			r = SpeechRecognizer.createSpeechRecognizer(ctx);
		} catch (Throwable ex) {
			YoldaLog.add("Kumanda: ses tanıma açılamadı: " + ex);
			note("Ses tanıma açılamadı");
			return;
		}
		rec = r;
		YoldaWake.assistantBusy = true; // "Merhaba Yolda" mikrofonu almasın
		YoldaWake.pause();
		r.setRecognitionListener(new RecognitionListener() {
			@Override
			public void onReadyForSpeech(Bundle b) {
			}

			@Override
			public void onBeginningOfSpeech() {
			}

			@Override
			public void onRmsChanged(float v) {
			}

			@Override
			public void onBufferReceived(byte[] b) {
			}

			@Override
			public void onEndOfSpeech() {
			}

			@Override
			public void onError(int e) {
				if (rec != r) return;
				stopVoice();
				YoldaLog.add("Kumanda: sesle arama anlaşılamadı (" + e + ")");
				note((e == SpeechRecognizer.ERROR_NO_MATCH) || (e == SpeechRecognizer.ERROR_SPEECH_TIMEOUT)
						? "Anlaşılamadı, yeniden dene" : "Ses tanıma çalışmadı (" + e + ")");
			}

			@Override
			public void onResults(Bundle b) {
				if (rec != r) return;
				ArrayList<String> l = b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
				String s = ((l != null) && !l.isEmpty()) ? l.get(0) : null;
				stopVoice();
				if ((s == null) || s.trim().isEmpty()) {
					note("Anlaşılamadı, yeniden dene");
					return;
				}
				YoldaLog.add("Kumanda: sesle arama: " + s);
				voiceResult(s.trim());
			}

			@Override
			public void onPartialResults(Bundle b) {
				if (rec != r) return;
				ArrayList<String> l = b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
				if ((l != null) && !l.isEmpty() && !l.get(0).isEmpty()) input.setHint(l.get(0) + "…");
			}

			@Override
			public void onEvent(int t, Bundle b) {
			}
		});
		Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
		i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
		i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "tr-TR");
		i.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);
		i.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1);
		input.setText("");
		input.setHint("Dinliyorum… konuş");
		micBtn.setImageResource(R.drawable.yi_close);
		micBtn.setContentDescription("Dinlemeyi durdur");
		message("Dinliyorum… Söylediğin " + ((tab == TAB_NAV) ? "yer" : "şey") + " aranacak");
		try {
			r.startListening(i);
			YoldaLog.add("Kumanda: sesle arama dinliyor");
		} catch (Throwable ex) {
			stopVoice();
			note("Ses tanıma başlamadı");
		}
	}

	/** Duyulan: arama kutusuna yazılır ve aranır. */
	@VisibleForTesting
	void voiceResult(String s) {
		input.setText(s);
		input.setSelection(s.length());
		search(true);
	}

	private void stopVoice() {
		SpeechRecognizer r = rec;
		if (r == null) return;
		rec = null;
		try {
			r.cancel();
			r.destroy();
		} catch (Throwable ignore) {
		}
		YoldaWake.assistantBusy = false;
		YoldaWake.resumeSoon();
		input.setHint(hint());
		micBtn.setImageResource(R.drawable.yi_mic);
		micBtn.setContentDescription("Sesle ara");
		if (isAttachedToWindow() && input.getText().toString().trim().isEmpty() && !queueMode) showDefault();
	}

	/** Kısa bilgi satırı (gönderildi / hata). */
	private void note(String s) {
		sentNote.setText(s);
		sentNote.setVisibility(VISIBLE);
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
					channelNorm = new String[0];
					if (my == seq) showChannels(q, my);
					return;
				}
				b.getPlayableChildren(true).main().onCompletion((l, e2) -> {
					List<MediaLib.PlayableItem> cl = (l != null) ? new ArrayList<>(l) : new ArrayList<>();
					String[] nn = new String[cl.size()];
					for (int i = 0; i < nn.length; i++) {
						String n = cl.get(i).getName();
						nn[i] = (n != null) ? norm(n) : null;
					}
					channelNorm = nn;
					channels = cl;
					if (my == seq) showChannels(q, my);
				});
			});
			return;
		}
		Context c = getContext();
		String nq = norm(q);
		List<View> tv = new ArrayList<>(), radio = new ArrayList<>();
		String[] nn = channelNorm;
		for (int i = 0; i < channels.size(); i++) {
			MediaLib.PlayableItem pi = channels.get(i);
			String name = pi.getName();
			String nname = ((nn != null) && (i < nn.length)) ? nn[i] : ((name != null) ? norm(name) : null);
			if ((name == null) || (nname == null) || (!nq.isEmpty() && !nname.contains(nq))) continue;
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

	private static final Locale TR = new Locale("tr");

	static String norm(String s) {
		return s.toLowerCase(TR).replace('ı', 'i').replace('ş', 's').replace('ğ', 'g')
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
	void tabForTest(int t) {
		tab = t;
		queueMode = false;
		showTabs();
		input.setText("");
		search(false);
	}

	@VisibleForTesting
	void showQueueForTest() {
		showQueue();
	}

	@VisibleForTesting
	boolean queueShownForTest() {
		return queueMode;
	}

	@VisibleForTesting
	boolean progressShownForTest() {
		return times.getVisibility() == VISIBLE;
	}

	@VisibleForTesting
	boolean favShownForTest() {
		return favBtn.getVisibility() == VISIBLE;
	}

	@VisibleForTesting
	void toggleFavForTest() {
		toggleFav();
	}

	@VisibleForTesting
	CharSequence volumeForTest() {
		return volTxt.getText();
	}

	@VisibleForTesting
	void volumeStepForTest(int dir) {
		volume(dir);
	}

	@VisibleForTesting
	boolean resultsHaveTextForTest(String s) {
		return hasText(results, s);
	}

	private static boolean hasText(View v, String s) {
		if ((v instanceof TextView t) && t.getText().toString().contains(s)) return true;
		if (!(v instanceof ViewGroup g)) return false;
		for (int i = 0; i < g.getChildCount(); i++) if (hasText(g.getChildAt(i), s)) return true;
		return false;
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
