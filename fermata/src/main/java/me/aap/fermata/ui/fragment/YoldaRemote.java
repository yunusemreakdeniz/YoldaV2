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
import me.aap.fermata.media.yt.YtOffline;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.view.YoldaDownloadButton;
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
 * görünümü" yalnız bu katmanı kaldırır. Oynatıcı yerinde sabit durur, yalnız liste kayar; yatay tutulunca oynatıcı
 * solda, arama ve liste sağda. Araç ekranı kısa süre kaybolursa (tema değişimi, yeniden bağlanma) kapanmaz, bekler.
 * Zemini her zaman opak (cam temada ortak zemin saydamdır; kumanda saydam
 * kalsaydı alttaki sayfa ya da boş ekran görünürdü).
 */
@SuppressLint("ViewConstructor")
public final class YoldaRemote extends FrameLayout {
	private static WeakReference<MainActivityDelegate> carRef = new WeakReference<>(null);
	private static WeakReference<MainActivityDelegate> phoneRef = new WeakReference<>(null);
	/** Kullanıcı "Telefon görünümü"ne geçti: araç yeniden bağlanana kadar kumanda kendiliğinden açılmaz. */
	private static boolean dismissed;
	/** Araç ekranı bu andan beri yok (0: var). Bu süre dolmadan kumanda kapanmaz: araç ekranı yeniden kurulurken kapanıp açılıyordu. */
	private static long lostAt;
	static final long GRACE_MS = 6000;
	/** Testler için: emülatörde ikinci (araç) etkinlik yok, hedef olarak bu kullanılır. */
	@VisibleForTesting
	static volatile MainActivityDelegate testCar;

	static final int TAB_MUSIC = 0, TAB_VIDEO = 1, TAB_TV = 2, TAB_NAV = 3, TAB_FAVS = 4;
	private static final String[] TABS = {"Müzik", "Video", "TV · Radyo", "Yol", "Favoriler"};
	/** Dar telefonda beş sekme tek satıra sığsın diye kısa adlar (kayan çiplerde Yol / Favoriler görünmüyordu). */
	private static final String[] TABS_SHORT = {"Müzik", "Video", "TV", "Yol", "Favori"};

	private final MainActivityDelegate phone;
	private final LinearLayout results;
	private final ScrollView list;
	private final FrameLayout tabsBox;
	private final EditText input;
	private final TextView nowTitle, nowSub, sentNote, status;
	private final ImageView playBtn, favBtn, cover, micBtn, clearBtn, queueBtn, loopBtn;
	private final LinearLayout times;
	private final View head, controls;
	private final YoldaSeekLine seek;
	private final TextView posTxt, durTxt;
	/** Kurulduğu ekran ve görünüm (yön, genişlik, tema, cam): değişince kumanda aynı yerinden yeniden kurulur. */
	private final String sig;
	private final boolean wide;
	/** Klavye açıkken (dik telefonda) oynatıcı küçülür, sonuçlara yer kalır. */
	private boolean typing;
	/** Son gösterilen şarkı / video sonuçları: ekran dönünce yeniden aranmaz. */
	@Nullable
	private List<YtMusic.Track> shown;
	private String shownTitle = "", shownQuery = "";
	private int shownTab = -1;
	/** Ses düğmesine basınca düzey kısa süre alt satırda yazar. */
	private String volShown = "";
	private long volUntil, iconHold;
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
				fit();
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
	private final Runnable hideNote = this::dropNote;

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
			long now = android.os.SystemClock.elapsedRealtime();
			if (alive) lostAt = 0;
			else if (lostAt == 0) lostAt = now;
			if (alive && !dismissed) {
				if (r == null) show(p);
				else if (!r.sig.equals(sig(p)) && (r.rec == null) && !r.seek.isDragging()) swap(p, r);
				else r.refreshNow();
				showPill(p, false);
			} else if (!alive && !dismissed && (r != null) && (now - lostAt < GRACE_MS)) {
				r.refreshNow(); // bekliyor: başlıkta yazar, araç dönünce kaldığı yerden
			} else {
				if (r != null) hide(p);
				showPill(p, alive); // telefon görünümünde: kumandaya dönmek için küçük düğme
			}
		} catch (Throwable ex) { // kumanda hiçbir durumda telefon ekranını bozmasın
			YoldaLog.add("Kumanda hatası: " + ex);
		}
	}

	/** Geri tuşu: önce dinleme, klavye, sıra ve arama kapanır; sonra uygulama arka plana (araçtaki yayın sürer). */
	public static boolean onBack(MainActivityDelegate p) {
		YoldaRemote r = find(p);
		if (r == null) return false;
		if (!r.back() && (p.getContext() instanceof android.app.Activity a)) a.moveTaskToBack(true);
		return true;
	}

	private boolean back() {
		if (rec != null) stopVoice();
		else if (input.hasFocus() && keyboardShown()) hideKeyboard();
		else if (queueMode) {
			queueMode = false;
			showTabs();
			search(false);
		} else if (input.length() > 0) {
			clearQuery();
		} else {
			return false;
		}
		return true;
	}

	private static String sig(MainActivityDelegate p) {
		Context c = p.getContext();
		android.content.res.Configuration f = c.getResources().getConfiguration();
		return f.orientation + "|" + f.screenWidthDp + "|" + f.fontScale + "|" + YoldaStyle.index(c) + "|" + me.aap.fermata.ui.view.YoldaGlass.look(c);
	}

	/** Ekran döndü ya da görünüm değişti: aynı sekme, yazı ve sonuçlarla yeniden kur. */
	private static void swap(MainActivityDelegate p, YoldaRemote r) {
		if (!(r.getParent() instanceof ViewGroup g)) return;
		r.hideKeyboard();
		int i = g.indexOfChild(r);
		ViewGroup.LayoutParams lp = r.getLayoutParams();
		YoldaRemote n = new YoldaRemote(p, r);
		n.setElevation(r.getElevation());
		g.removeView(r);
		g.addView(n, i, lp);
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
		YoldaRemote r = new YoldaRemote(p, null);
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

	/** Çalan şarkının indirme düğmesi (şarkı değilse gizli). */
	private YoldaDownloadButton nowDl;

	private YoldaRemote(MainActivityDelegate p, @Nullable YoldaRemote old) {
		super(p.getContext());
		phone = p;
		sig = sig(p);
		Context c = getContext();
		YoldaStyle.Theme t = YoldaKit.theme(c);
		android.content.res.Configuration cfg = c.getResources().getConfiguration();
		wide = (cfg.screenWidthDp >= 560) && (cfg.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE);
		setBackgroundColor(t.base | 0xFF000000); // her zaman opak
		// temanın duran zemini; klavye açılınca yeniden çizilmesin diye yüksekliği sabit
		addView(new YoldaStyle.Backdrop(c, t), new LayoutParams(-1, c.getResources().getDisplayMetrics().heightPixels));
		setClickable(true); // alttaki sayfaya dokunuş geçmesin
		setFocusable(true);
		setFocusableInTouchMode(true); // odak kutuda değil burada: klavye kendiliğinden açılmaz
		setDescendantFocusability(FOCUS_BEFORE_DESCENDANTS);

		LinearLayout page = wide ? YoldaKit.hbox(c) : YoldaKit.vbox(c);
		page.setGravity(Gravity.TOP);
		int side = YoldaKit.dp(c, 14), top = YoldaKit.dp(c, 10);
		page.setPadding(side, top, side, top);
		addView(page, new LayoutParams(-1, -1));
		LinearLayout player = page, find = page; // dik telefonda alt alta
		if (wide) {
			player = YoldaKit.vbox(c);
			find = YoldaKit.vbox(c);
			float share = (cfg.screenWidthDp < 720) ? 0.46f : 0.42f; // dar yatayda beş düğme kartın dışına taşıyordu
			page.addView(player, new LinearLayout.LayoutParams(0, -1, share));
			LinearLayout.LayoutParams fp = new LinearLayout.LayoutParams(0, -1, 1f - share);
			fp.leftMargin = YoldaKit.dp(c, 14);
			page.addView(find, fp);
		}

		// başlık: durum satırı araçta ne olduğunu söyler; sağda telefonun kendi görünümüne geçiş
		LinearLayout hd = YoldaKit.hbox(c);
		hd.setGravity(Gravity.CENTER_VERTICAL);
		LinearLayout ht = YoldaKit.vbox(c);
		ht.addView(YoldaKit.one(c, "Kumanda", 20, true, t.ink), new LinearLayout.LayoutParams(-1, -2));
		status = YoldaKit.one(c, "Araç ekranına bağlı", 13, false, t.muted);
		ht.addView(status, new LinearLayout.LayoutParams(-1, -2));
		hd.addView(ht, new LinearLayout.LayoutParams(0, -2, 1f));
		View game = YoldaKit.round(c, R.drawable.yi_game, "Oyun", YoldaKit.Kind.GHOST, 48, v -> YoldaGame.open(phone));
		LinearLayout.LayoutParams gp = new LinearLayout.LayoutParams(YoldaKit.dp(c, 48), YoldaKit.dp(c, 48));
		gp.rightMargin = YoldaKit.dp(c, 8);
		hd.addView(game, gp);
		TextView phoneView = YoldaKit.pill(c, "Telefon", YoldaKit.Kind.GHOST, R.drawable.yi_phone, v -> {
			dismissed = true;
			YoldaLog.add("Kumanda: telefon görünümüne geçildi");
			sync(phone);
		});
		phoneView.setContentDescription("Telefon görünümü");
		phoneView.setMinHeight(0);
		phoneView.setMinimumHeight(0);
		hd.addView(phoneView, new LinearLayout.LayoutParams(-2, YoldaKit.dp(c, 48)));
		head = hd;
		player.addView(hd, new LinearLayout.LayoutParams(-1, YoldaKit.dp(c, 50)));

		// araçta çalan: kapak, ad, favori, sıra; ilerleme; düğmeler
		boolean tight = wide && (cfg.screenWidthDp < 720);
		LinearLayout now = YoldaKit.card(c, tight ? 10 : 14, 20);
		now.setGravity(Gravity.CENTER_VERTICAL);
		LinearLayout info = YoldaKit.hbox(c);
		info.setGravity(Gravity.CENTER_VERTICAL);
		int cs = YoldaKit.dp(c, (wide && !tight) ? 72 : 56);
		cover = new ImageView(c);
		cover.setScaleType(ImageView.ScaleType.CENTER_CROP);
		cover.setBackground(YoldaKit.fill(c, 0x33FFFFFF, 14));
		cover.setClipToOutline(true);
		cover.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
		info.addView(cover, new LinearLayout.LayoutParams(cs, cs));
		LinearLayout names = YoldaKit.vbox(c);
		nowTitle = YoldaKit.text(c, "", 17, true, t.ink);
		nowTitle.setMaxLines(wide ? 2 : 1);
		nowTitle.setEllipsize(android.text.TextUtils.TruncateAt.END);
		names.addView(nowTitle, new LinearLayout.LayoutParams(-1, -2));
		nowSub = YoldaKit.one(c, "", 13, false, t.muted);
		LinearLayout.LayoutParams nsp = new LinearLayout.LayoutParams(-1, -2);
		nsp.topMargin = YoldaKit.dp(c, 2);
		names.addView(nowSub, nsp);
		LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(0, -2, 1f);
		np.leftMargin = YoldaKit.dp(c, 12);
		np.rightMargin = YoldaKit.dp(c, 6);
		info.addView(names, np);
		int b48 = YoldaKit.dp(c, 48);
		favBtn = YoldaKit.round(c, R.drawable.yi_star_border, "Favorilere ekle", YoldaKit.Kind.GHOST, 48, v -> toggleFav());
		info.addView(favBtn, new LinearLayout.LayoutParams(b48, b48));
		queueBtn = YoldaKit.round(c, R.drawable.yi_list, "Sıradakiler", YoldaKit.Kind.GHOST, 48, v -> {
			if (queueMode) back();
			else showQueue();
		});
		queueBtn.setVisibility(GONE);
		LinearLayout.LayoutParams qp = new LinearLayout.LayoutParams(b48, b48);
		qp.leftMargin = YoldaKit.dp(c, 6);
		info.addView(queueBtn, qp);
		now.addView(info, new LinearLayout.LayoutParams(-1, -2));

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
		LinearLayout.LayoutParams sk = new LinearLayout.LayoutParams(0, YoldaKit.dp(c, 48), 1f);
		sk.leftMargin = sk.rightMargin = YoldaKit.dp(c, 6);
		times.addView(seek, sk);
		times.addView(durTxt);
		loopBtn = YoldaKit.round(c, R.drawable.yi_repeat, "Döngü", YoldaKit.Kind.GHOST, 48, v -> loop());
		loopBtn.setVisibility(GONE);
		LinearLayout.LayoutParams rpl = new LinearLayout.LayoutParams(b48, b48);
		rpl.leftMargin = YoldaKit.dp(c, 6);
		times.addView(loopBtn, rpl);
		nowDl = new YoldaDownloadButton(c).ghost(); // çalan şarkıyı indir
		LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(b48, b48);
		dlp.leftMargin = YoldaKit.dp(c, 6);
		times.addView(nowDl, dlp);
		nowDl.bind(null);
		times.setVisibility(GONE);
		LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(-1, -2);
		tlp.topMargin = YoldaKit.dp(c, 6);
		now.addView(times, tlp);

		// tek sıra: sesi kıs, önceki, oynat, sonraki, sesi aç
		LinearLayout ctl = YoldaKit.hbox(c);
		ctl.setGravity(Gravity.CENTER_VERTICAL);
		playBtn = YoldaKit.round(c, R.drawable.yi_play, "Oynat", YoldaKit.Kind.PRIMARY, tight ? 54 : 60, v -> control(0));
		View[] bs = {volBtn(c, R.drawable.yi_minus, "Sesi kıs", -1),
				YoldaKit.round(c, R.drawable.yi_prev, "Önceki", YoldaKit.Kind.GHOST, tight ? 48 : 52, v -> control(-1)), playBtn,
				YoldaKit.round(c, R.drawable.yi_next, "Sonraki", YoldaKit.Kind.GHOST, tight ? 48 : 52, v -> control(1)),
				volBtn(c, R.drawable.yi_add, "Sesi aç", 1)};
		for (int i = 0; i < bs.length; i++) {
			if (i > 0) ctl.addView(new View(c), new LinearLayout.LayoutParams(0, 1, 1f));
			ctl.addView(bs[i]);
		}
		controls = ctl;
		LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2);
		cp.topMargin = YoldaKit.dp(c, wide ? 12 : 8);
		now.addView(ctl, cp);
		LinearLayout.LayoutParams nw = wide ? new LinearLayout.LayoutParams(-1, 0, 1f) : new LinearLayout.LayoutParams(-1, -2);
		nw.topMargin = YoldaKit.dp(c, 8);
		player.addView(now, nw);

		tabsBox = new FrameLayout(c);
		LinearLayout.LayoutParams tbp = new LinearLayout.LayoutParams(-1, -2);
		tbp.topMargin = wide ? 0 : YoldaKit.dp(c, 10);
		find.addView(tabsBox, tbp);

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
				clearBtn.setVisibility((s.length() > 0) ? VISIBLE : GONE);
				if (rec != null) return; // sesle aramada kutu boşaltılırken aranmasın
				postDelayed(debounce, ((tab == TAB_TV) || (tab == TAB_FAVS)) ? 150 : (tab == TAB_NAV) ? 450 : 700);
			}
		});
		LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(0, YoldaKit.dp(c, 52), 1f);
		ip.leftMargin = YoldaKit.dp(c, 8);
		box.addView(input, ip);
		clearBtn = plain(c, R.drawable.yi_close, "Aramayı temizle", v -> clearQuery());
		clearBtn.setVisibility(GONE);
		box.addView(clearBtn, new LinearLayout.LayoutParams(b48, b48));
		micBtn = plain(c, R.drawable.yi_mic, "Sesle ara", v -> toggleVoice());
		box.addView(micBtn, new LinearLayout.LayoutParams(b48, b48));
		LinearLayout.LayoutParams bxp = new LinearLayout.LayoutParams(-1, -2);
		bxp.topMargin = YoldaKit.dp(c, 8);
		find.addView(box, bxp);
		input.setOnFocusChangeListener((v, f) -> postDelayed(this::fit, 250));

		// yalnız burası kayar; bilgi satırı listenin üstünde belirir, listeyi itmez
		FrameLayout area = new FrameLayout(c);
		list = new ScrollView(c);
		list.setVerticalScrollBarEnabled(false);
		list.setFillViewport(true);
		list.setVerticalFadingEdgeEnabled(true); // liste altta sert bitmesin
		list.setFadingEdgeLength(YoldaKit.dp(c, 20));
		results = YoldaKit.vbox(c);
		results.setPadding(0, 0, 0, YoldaKit.dp(c, 12));
		list.addView(results, new ScrollView.LayoutParams(-1, -2));
		area.addView(list, new LayoutParams(-1, -1));
		sentNote = YoldaKit.text(c, "", 14, true, 0xFFFFFFFF);
		sentNote.setMaxLines(3);
		sentNote.setGravity(Gravity.CENTER);
		sentNote.setBackground(YoldaKit.fill(c, 0xF2202430, 18));
		sentNote.setPadding(YoldaKit.dp(c, 16), YoldaKit.dp(c, 12), YoldaKit.dp(c, 16), YoldaKit.dp(c, 12));
		sentNote.setElevation(YoldaKit.dp(c, 6));
		sentNote.setVisibility(GONE);
		sentNote.setOnClickListener(v -> v.setVisibility(GONE));
		LayoutParams np2 = new LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
		np2.bottomMargin = YoldaKit.dp(c, 8);
		area.addView(sentNote, np2);
		LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(-1, 0, 1f);
		ap.topMargin = YoldaKit.dp(c, 4);
		find.addView(area, ap);

		if (old != null) { // ekran döndü / görünüm değişti: kaldığı yerden
			tab = old.tab;
			channels = old.channels;
			channelNorm = old.channelNorm;
			input.setText(old.input.getText());
			removeCallbacks(debounce);
		}
		showTabs();
		refreshNow();
		if ((old != null) && old.queueMode) {
			showQueue();
		} else if ((old != null) && (old.shown != null) && (old.shownTab == tab) && old.shownQuery.equals(query())
				&& (query().length() >= 2)) {
			if (tab == TAB_VIDEO) showVideos(old.shown);
			else showSongs(old.shown, old.shownTitle);
		} else {
			search(false);
		}
	}

	private ImageView volBtn(Context c, int icon, String desc, int dir) {
		ImageView b = YoldaKit.round(c, icon, desc, YoldaKit.Kind.GHOST, 48, v -> volume(dir));
		android.os.Handler h = App.get().getHandler();
		Runnable[] rep = new Runnable[1];
		rep[0] = () -> { // basılı tutunca sürer
			if (!b.isPressed() || !b.isAttachedToWindow()) return;
			volume(dir);
			h.postDelayed(rep[0], 220);
		};
		b.setOnLongClickListener(v -> {
			rep[0].run();
			return true;
		});
		return b;
	}

	/** Arama kutusunun içindeki zeminsiz düğme. */
	private static ImageView plain(Context c, int icon, String desc, View.OnClickListener click) {
		ImageView b = YoldaKit.round(c, icon, desc, YoldaKit.Kind.GHOST, 48, click);
		b.setBackground(null);
		return b;
	}

	private String query() {
		return input.getText().toString().trim();
	}

	private void clearQuery() {
		input.setText("");
		removeCallbacks(debounce);
		search(false);
	}

	private boolean keyboardShown() {
		var in = androidx.core.view.ViewCompat.getRootWindowInsets(this);
		return (in != null) && in.isVisible(androidx.core.view.WindowInsetsCompat.Type.ime());
	}

	/** Dik telefonda yazarken oynatıcının düğmeleri ve başlık çekilir: klavyenin üstünde sonuçlara yer kalsın. */
	private void fit() {
		boolean on = !wide && input.hasFocus() && keyboardShown();
		if (on == typing) return;
		typing = on;
		head.setVisibility(on ? GONE : VISIBLE);
		controls.setVisibility(on ? GONE : VISIBLE);
		times.setVisibility((!on && (progDur > 0)) ? VISIBLE : GONE);
	}

	@Override
	protected void onSizeChanged(int w, int h, int ow, int oh) {
		super.onSizeChanged(w, h, ow, oh);
		post(this::fit);
		if ((ow > 0) && (w != ow)) post(() -> { // ekran döndü: 2 sn'lik denetimi bekleme
			if (isAttachedToWindow()) sync(phone);
		});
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
		boolean narrow = getResources().getConfiguration().screenWidthDp < (wide ? 880 : 520); // yatayda sekmeler yarım ekranda
		LinearLayout seg = YoldaKit.segmented(getContext(), narrow ? TABS_SHORT : TABS, queueMode ? -1 : tab, pick);
		for (int i = 0; i < seg.getChildCount(); i++) {
			if (!(seg.getChildAt(i) instanceof TextView tv)) continue;
			tv.getLayoutParams().height = YoldaKit.dp(getContext(), 48);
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
		removeCallbacks(debounce);
		removeCallbacks(hideNote);
		stopVoice();
		super.onDetachedFromWindow();
	}

	/** Araçta çalanı ve oynat / duraklat simgesini güncelle. */
	void refreshNow() {
		MainActivityDelegate c = car();
		if (c == null) {
			setStatus("Araç ekranı bekleniyor…");
			return;
		}
		String title = null, sub = null;
		YtMusic.Track song = null;
		boolean playing = false;
		String img = null;
		int icon = R.drawable.yi_music;
		try {
			MediaSessionCallback cb = c.getMediaSessionCallback();
			playing = cb.isPlaying();
			MediaLib.PlayableItem pi = c.getCurrentPlayable();
			YtMusic.Track tr = (YoldaMusicPlayer.playingViaYoutube() || (pi instanceof YtMusicItem)) ? YoldaMusicPlayer.current() : null;
			song = tr;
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
		setStatus((title == null) ? "Araç ekranına bağlı" : playing ? "Araçta çalıyor" : "Araçta duraklatıldı");
		if (title == null) {
			title = "Çalan yok"; // dar telefonda "Araçta bir şey…" diye kesiliyordu
			sub = "Bir şey seç"; // yatayda liste aşağıda değil yanda
		}
		if (!title.contentEquals(nowTitle.getText())) nowTitle.setText(title);
		long at = android.os.SystemClock.elapsedRealtime();
		if (at < volUntil) sub = volShown; // ses düğmesine az önce basıldı
		if (!sub.contentEquals(nowSub.getText())) nowSub.setText(sub);
		if (at >= iconHold) showPlayIcon(playing);
		showCover(c, img, icon, title);
		nowDl.bind(song);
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
		updateLoop(c);
	}

	@Nullable
	private YoldaLoop.Mode loopShown;

	private void updateLoop(MainActivityDelegate c) {
		YoldaLoop.Mode m;
		try {
			m = YoldaLoop.shown(c);
		} catch (Throwable ex) {
			m = null;
		}
		int vis = (m != null) ? VISIBLE : GONE;
		if (loopBtn.getVisibility() != vis) loopBtn.setVisibility(vis);
		if ((m == null) || (m == loopShown)) return;
		loopShown = m;
		loopBtn.setImageResource(YoldaLoop.icon(m));
		loopBtn.setContentDescription(YoldaLoop.label(m));
		boolean on = m != YoldaLoop.Mode.OFF;
		loopBtn.setImageTintList(android.content.res.ColorStateList.valueOf(on ? YoldaKit.accent(getContext()) : YoldaKit.theme(getContext()).ink));
		loopBtn.setAlpha(on ? 1f : .75f);
	}

	private void loop() {
		MainActivityDelegate c = car();
		if (c == null) {
			gone();
			return;
		}
		YoldaLoop.Mode m = YoldaLoop.apply(c, null);
		note((m != null) ? YoldaLoop.say(m) : "Bu içerik döngüye alınamıyor");
		updateLoop(c);
	}

	private void setStatus(String s) {
		if (!s.contentEquals(status.getText())) status.setText(s);
	}

	private void showPlayIcon(boolean playing) {
		int pIcon = playing ? R.drawable.yi_pause : R.drawable.yi_play;
		if (pIcon == playIcon) return;
		playIcon = pIcon;
		playBtn.setImageResource(pIcon);
		playBtn.setContentDescription(playing ? "Duraklat" : "Oynat");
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
		int vis = ((d > 0) && !typing) ? VISIBLE : GONE;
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
		volUntil = android.os.SystemClock.elapsedRealtime() + 1800;
		nowSub.setText(volShown);
		postDelayed(this::refreshNow, 1850);
	}

	private static int volumePct(AudioManager am) {
		int max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
		return (max <= 0) ? 0 : Math.round(100f * am.getStreamVolume(AudioManager.STREAM_MUSIC) / max);
	}

	private void updateVolume() {
		AudioManager am = audio();
		String s = (am == null) ? "" : ("Ses %" + volumePct(am));
		if (s.equals(volShown)) return;
		volShown = s;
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
			if (queueBtn.getVisibility() != GONE) queueBtn.setVisibility(GONE);
			return;
		}
		String s = "Sıradakiler, " + n + " şarkı";
		if (!s.contentEquals((queueBtn.getContentDescription() == null) ? "" : queueBtn.getContentDescription())) queueBtn.setContentDescription(s);
		if (queueBtn.getVisibility() != VISIBLE) queueBtn.setVisibility(VISIBLE);
	}

	/** Sonuç alanında sıra: dokun çal, ↑ ↓ ile yer değiştir, ✕ ile çıkar. */
	private void showQueue() {
		MainActivityDelegate c = car();
		if (c == null) {
			gone();
			return;
		}
		seq++;
		if (!queueMode) list.scrollTo(0, 0);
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
				if (wide && (i < l.size() - 1)) r.addView(qBtn(ctx, R.drawable.yi_down, "Aşağı al: " + tr.title(), v -> moveQueued(tr, k, 1)), qlp(ctx, r.getChildCount() > 0));
				r.addView(qBtn(ctx, R.drawable.yi_close, "Sıradan çıkar: " + tr.title(), v -> removeQueued(tr, k)), qlp(ctx, r.getChildCount() > 0));
				right = r;
				click = v -> playFromQueue(tr, k);
			}
			rows.add(YoldaKit.row(ctx, R.drawable.yi_music, YoldaKit.accent(ctx), tr.title(), songSub(tr), right, click));
			art(rows.get(rows.size() - 1), tr.thumb(), rows.size());
		}
		results.addView(YoldaKit.list(ctx, rows), new LinearLayout.LayoutParams(-1, -2));
	}

	private static ImageView qBtn(Context c, int icon, String desc, View.OnClickListener click) {
		return YoldaKit.round(c, icon, desc, YoldaKit.Kind.GHOST, 48, click);
	}

	private static LinearLayout.LayoutParams qlp(Context c, boolean gap) {
		LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(YoldaKit.dp(c, 48), YoldaKit.dp(c, 48));
		if (gap) lp.leftMargin = YoldaKit.dp(c, 4);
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
			YoldaLoop.keep(tr);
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
			YoldaLoop.keep(tr);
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
			if (dir == 0) { // simge parmağın altında hemen değişsin; gerçek durum az sonra okunur
				showPlayIcon(!cb.isPlaying());
				iconHold = android.os.SystemClock.elapsedRealtime() + 650;
			}
			if (dir < 0) cb.onSkipToPrevious();
			else if (dir > 0) cb.onSkipToNext();
			else if (cb.isPlaying()) cb.onPause();
			else if (YoldaMusicPlayer.playingViaYoutube()) YoldaMusicPlayer.toggleWeb(false);
			else cb.onPlay();
			YoldaLog.add("Kumanda: " + ((dir < 0) ? "önceki" : (dir > 0) ? "sonraki" : "oynat / duraklat"));
		} catch (Throwable ex) {
			YoldaLog.add("Kumanda: düğme çalışmadı: " + ex);
		}
		if (dir != 0) postDelayed(this::refreshNow, 150);
		postDelayed(this::refreshNow, 700);
		postDelayed(this::refreshNow, 2000);
	}

	// ---- arama ----

	private void search(boolean explicit) {
		removeCallbacks(debounce);
		String q = query();
		int my = ++seq;
		list.scrollTo(0, 0);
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
			List<YtMusic.Track> off = YtOffline.list();
			if (rec.isEmpty() && off.isEmpty()) {
				message("Şarkı ya da sanatçı adını yaz, araçta çalsın");
				return;
			}
			results.removeAllViews();
			if (!rec.isEmpty()) addSongs(rec.subList(0, Math.min(rec.size(), 12)), "Son dinlenenler");
			if (!off.isEmpty()) addSongs(off, "İndirilenler");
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
		for (YoldaSaved.Place p : YoldaSaved.list(c)) rows.add(placeRow(c, R.drawable.yi_star, p.name(), p.about().isEmpty() ? YoldaPlaceSuggest.SAVED : p.about(), p.dest()));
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
		box.addView(YoldaKit.round(c, R.drawable.yi_nav, "Araçta yol tarifi: " + title, YoldaKit.Kind.ACCENT, 48,
				v -> navigate(dest, title)), new LinearLayout.LayoutParams(YoldaKit.dp(c, 48), YoldaKit.dp(c, 48)));
		return YoldaKit.row(c, icon, YoldaKit.accent(c), title, sub, box, v -> navigate(dest, title));
	}

	/** Yazılan yer: önce yazının kendisi ve eşleşen kayıtlı yerler (ağsız), sonra internetten öneriler. */
	private void showPlaces(String q, int my, boolean explicit) {
		Context c = getContext();
		if (explicit) hideKeyboard();
		List<YoldaPlaceSuggest.Suggestion> loc = YoldaPlaceSuggest.local(q, NavFragment.recent(c),
				NavFragment.savedPlace(c, "nav_home"), NavFragment.savedPlace(c, "nav_work"), YoldaSaved.list(c));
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
			YoldaNowPlaying.keepScreen();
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
		removeCallbacks(hideNote);
		postDelayed(hideNote, 6000);
	}

	private void dropNote() {
		sentNote.setVisibility(GONE);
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

	private void keep(List<YtMusic.Track> l, String title) {
		shown = l;
		shownTitle = title;
		shownTab = tab;
		shownQuery = query();
	}

	/**
	 * Satırın simgesi yerine kapak: resimler satırlar kurulduktan sonra sırayla istenir (araç ekranı aynı ana iş
	 * parçacığında: toplu yükleme onu takmasın); satır bu arada değiştiyse vazgeçilir.
	 */
	private void art(View row, @Nullable String url, int order) {
		if ((url == null) || !(((ViewGroup) row).getChildAt(0) instanceof FrameLayout tile) || !(tile.getChildAt(0) instanceof ImageView iv)) return;
		postDelayed(() -> {
			MainActivityDelegate c = car();
			if (!row.isAttachedToWindow() || (c == null)) return;
			c.getLib().getBitmap(url, true, true).main().onCompletion((bmp, err) -> {
				if ((bmp == null) || !row.isAttachedToWindow()) return;
				iv.setImageTintList(null);
				iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
				iv.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
				iv.setImageBitmap(bmp);
				tile.setClipToOutline(true);
			});
		}, 60 + 45L * order);
	}

	private void showSongs(List<YtMusic.Track> list, String title) {
		results.removeAllViews();
		addSongs(list, title);
		keep(list, title);
	}

	private void addSongs(List<YtMusic.Track> list, String title) {
		Context c = getContext();
		List<YtMusic.Track> l = new ArrayList<>(list.subList(0, Math.min(list.size(), 20)));
		section(title);
		List<View> rows = new ArrayList<>();
		for (int i = 0; i < l.size(); i++) {
			int k = i;
			YtMusic.Track tr = l.get(i);
			LinearLayout right = YoldaKit.hbox(c); // satıra dokununca araçta çalar; sağda indir ve sıraya ekle
			YoldaDownloadButton dl = new YoldaDownloadButton(c).ghost();
			dl.bind(tr);
			right.addView(dl, new LinearLayout.LayoutParams(YoldaKit.dp(c, 48), YoldaKit.dp(c, 48)));
			LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(YoldaKit.dp(c, 48), YoldaKit.dp(c, 48));
			pp.leftMargin = YoldaKit.dp(c, 8);
			right.addView(YoldaKit.round(c, R.drawable.yi_add, "Sıraya ekle: " + tr.title(), YoldaKit.Kind.GHOST, 48,
					v -> enqueue(tr)), pp);
			rows.add(YoldaKit.row(c, R.drawable.yi_music, YoldaKit.accent(c), tr.title(), songSub(tr), right, v -> playSong(l, k)));
		}
		for (int i = 0; i < rows.size(); i++) art(rows.get(i), l.get(i).thumb(), i);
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
		boolean narrow = wide || (c.getResources().getConfiguration().screenWidthDp < 420);
		List<View> rows = new ArrayList<>();
		for (YtMusic.Track tr : list.subList(0, Math.min(list.size(), 20))) {
			// dar telefonda geniş "Araçta aç" düğmesi başlığı "The…" diye kesiyordu: orada şarkılardaki gibi yuvarlak düğme
			View open;
			if (narrow) {
				LinearLayout box = YoldaKit.hbox(c); // satır sağ öğeyi wrap_content ekler: yuvarlak düğme kutuda sabit ölçüde
				box.addView(YoldaKit.round(c, R.drawable.yi_play, "Araçta aç: " + tr.title(), YoldaKit.Kind.ACCENT, 48,
						v -> playVideo(tr)), new LinearLayout.LayoutParams(YoldaKit.dp(c, 48), YoldaKit.dp(c, 48)));
				open = box;
			} else {
				open = YoldaKit.pill(c, "Araçta aç", YoldaKit.Kind.ACCENT, R.drawable.yi_play, v -> playVideo(tr));
				open.setContentDescription("Araçta aç: " + tr.title());
			}
			View row = YoldaKit.row(c, R.drawable.yi_youtube, 0xFFFF4E45, tr.title(), songSub(tr), open, v -> playVideo(tr));
			art(row, tr.thumb(), rows.size());
			rows.add(row);
		}
		keep(list, "");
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
		YoldaNowPlaying.keepScreen(); // araçtaki sayfa değişmesin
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
			note("Video araçta açılamadı");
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
			if (!pi.isVideo()) YoldaNowPlaying.keepScreen();
			if (c.getBody() != null) c.getBody().playItem(pi);
			else c.getMediaSessionCallback().playItem(pi, 0);
			sent("“" + pi.getName() + "” araçta açılıyor", c, pi.getName());
		} catch (Throwable ex) {
			YoldaLog.add("Kumanda: kanal açılamadı: " + ex);
			note("Kanal araçta açılamadı");
		}
	}

	/** Gönderildi: telefonda onay satırı, araçta kısa bildirim. */
	private void sent(String phoneText, MainActivityDelegate c, String what) {
		note(phoneText);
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
		note("Araç ekranı şu an bağlı değil, bekleniyor");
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

	/** Şarkı satırlarındaki indirme düğmesi sayısı. */
	@VisibleForTesting
	int downloadsForTest() {
		return countDownloads(results);
	}

	private static int countDownloads(View v) {
		if (v instanceof YoldaDownloadButton) return (v.getVisibility() == VISIBLE) ? 1 : 0;
		int n = 0;
		if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) n += countDownloads(g.getChildAt(i));
		return n;
	}

	@VisibleForTesting
	CharSequence volumeForTest() {
		return volShown;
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
		lostAt = 0;
		testCar = null;
		dismissed = false;
	}

	@VisibleForTesting
	int tabNowForTest() {
		return tab;
	}

	@VisibleForTesting
	String queryForTest() {
		return query();
	}

	@VisibleForTesting
	CharSequence statusForTest() {
		return status.getText();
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
