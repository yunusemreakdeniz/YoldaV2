package me.aap.fermata.ui.view;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import me.aap.fermata.R;
import me.aap.fermata.media.lib.MediaLib;
import me.aap.fermata.media.service.MediaSessionCallback;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.fragment.NavFragment;
import me.aap.fermata.ui.fragment.RadarFragment;
import me.aap.fermata.ui.fragment.YoldaRadar;
import me.aap.fermata.ui.fragment.YoldaRadarCore;
import me.aap.fermata.ui.fragment.YoldaWeather;

/**
 * v5 sabit sol sütun (yatay, en az 720 dp; araç ekranı): saat ve yanında imza, tarih, hava, hız sınırı / anlık hız /
 * radar, menü öğeleri (ana sayfada kısayollar; diğer sayfalarda ‹ Geri ve ⌂ Ana sayfa), yalnız ses halinde mini
 * oynatıcı ve en altta geniş "Merhaba Yolda" düğmesi. Sağda tek çalışma alanı: bütün sayfalar, video ve arama orada
 * açılır. Kabuk (yüzen düğmeler) bu düzende yoktur.
 */
public final class YoldaRail extends LinearLayout {
	public static final int WIDTH_DP = 184;

	/** Sütun genişliği: dar araç ekranında (720 dp altı) biraz dar, çalışma alanına yer kalsın. */
	public static int widthDp(Context ctx) {
		return (ctx.getResources().getConfiguration().screenWidthDp < 720) ? 164 : WIDTH_DP;
	}
	private final MainActivityDelegate a;
	private final TextView clock, date, wx, sign, speed, speedSub;
	private final LinearLayout menu;
	private final LinearLayout mini;
	private final TextView miniTitle, miniSub;
	private final ImageView miniPlay;
	private final LinearLayout mic;
	private final View hr;
	private final TextView micSub;
	private final FrameLayout micDot;
	private final TextView sig;
	private final LinearLayout speedBox;
	private String speedKey = "";
	private boolean shortRail;
	private final Runnable radarListener = this::updateSpeed;
	private final Runnable tick = new Runnable() {
		@Override
		public void run() {
			if (++ticks % 30 == 0) lastClock = ""; // hava yazısı yarım dakikada bir yenilensin
			updateClock();
			updateMini();
			refresh(); // sayfa değişimi kaçırılsa da (kart içi açıldı / kapandı) menü doğru kalsın; değişmediyse iş yok
			postDelayed(this, 1000);
		}
	};
	private int menuKey = -1;
	private int ticks;

	public YoldaRail(MainActivityDelegate a) {
		super(a.getContext());
		this.a = a;
		Context ctx = getContext();
		YoldaStyle.Theme t = YoldaStyle.current(ctx);
		setOrientation(VERTICAL);
		setClipChildren(false);
		setClickable(false);

		// saat, tarih, hava: tek dokunma alanı (hava durumu); imza her ekranda saatin sağında, sabit
		LinearLayout tb = new LinearLayout(ctx);
		tb.setOrientation(VERTICAL);
		tb.setClickable(true);
		tb.setContentDescription("Hava durumu");
		tb.setOnClickListener(v -> a.showFragment(R.id.yolda_weather_fragment));
		LinearLayout top = new LinearLayout(ctx);
		top.setGravity(Gravity.BOTTOM);
		top.setBaselineAligned(false); // taban çizgisi hizası saati satırın dışına itiyordu (6 dp)
		clock = text(ctx, "", 38, true, t.ink);
		clock.setIncludeFontPadding(false);
		clock.setLetterSpacing(-0.03f);
		clock.setSingleLine(true);
		top.addView(clock, new LayoutParams(-2, -2)); // saat kendi genişliğinde (kesilmesin), imza sağda
		top.addView(new View(ctx), new LayoutParams(0, 1, 1f));
		TextView sig = this.sig = new TextView(ctx);
		sig.setText("Akdeniz");
		try {
			sig.setTypeface(androidx.core.content.res.ResourcesCompat.getFont(ctx, R.font.yolda_signature));
		} catch (Throwable ignore) {
		}
		sig.setTextSize(19);
		sig.setTextColor(0x80F5F2F6);
		sig.setRotation(-5f);
		sig.setIncludeFontPadding(false);
		sig.setSingleLine(true);
		sig.setTag("yolda_signature");
		sig.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
		LayoutParams sl = new LayoutParams(-2, -2);
		sl.bottomMargin = dp(5);
		top.addView(sig, sl);
		tb.addView(top);
		date = text(ctx, "", 13, false, t.muted);
		date.setSingleLine(true);
		date.setEllipsize(TextUtils.TruncateAt.END);
		date.setPadding(0, dp(6), 0, 0);
		tb.addView(date);
		wx = text(ctx, "", 13, false, t.muted);
		wx.setSingleLine(true);
		wx.setEllipsize(TextUtils.TruncateAt.END);
		wx.setPadding(0, dp(3), 0, 0);
		tb.addView(wx);
		addView(tb);
		hr = new View(ctx);
		hr.setBackgroundColor(0x14FFFFFF);
		LayoutParams hl = new LayoutParams(-1, Math.max(1, dp(1)));
		hl.topMargin = hl.bottomMargin = dp(12);
		addView(hr, hl);

		// hız: levha (sınır) 52, anlık hız 30, altında radar / sınır
		LinearLayout sp = speedBox = new LinearLayout(ctx);
		sp.setGravity(Gravity.CENTER_VERTICAL);
		sp.setClickable(true);
		sp.setContentDescription("Hız sınırı ve radar"); // kabuktaki "Hız ve radar" göstergesiyle karışmasın
		sp.setMinimumHeight(dp(52));
		sp.setOnClickListener(v -> a.showFragment(R.id.yolda_radar_fragment));
		sign = text(ctx, "—", 20, true, 0xFF141014);
		sign.setGravity(Gravity.CENTER);
		GradientDrawable sg = new GradientDrawable();
		sg.setShape(GradientDrawable.OVAL);
		sg.setColor(0xFFFFFFFF);
		sg.setStroke(dp(6), 0xFFE53935);
		sign.setBackground(sg);
		sp.addView(sign, new LayoutParams(dp(52), dp(52)));
		LinearLayout sc = new LinearLayout(ctx);
		sc.setOrientation(VERTICAL);
		sc.setPadding(dp(12), 0, 0, 0);
		speed = text(ctx, "—", 30, true, t.ink);
		speed.setSingleLine(true);
		speed.setIncludeFontPadding(false);
		sc.addView(speed);
		speedSub = text(ctx, "", 12, false, t.muted);
		YoldaKit.shrinkable(speedSub); // dar sütunda ("Sınır 110 · aşıyor") kesilmesin
		speedSub.setPadding(0, dp(4), 0, 0);
		sc.addView(speedSub);
		sp.addView(sc, new LayoutParams(0, -2, 1f));
		addView(sp);

		// menü: kalan bütün yükseklik; kaç satır sığıyorsa o kadar (ölçülen yüksekliğe göre, taşma yok)
		menu = new LinearLayout(ctx);
		menu.setOrientation(VERTICAL);
		menu.setGravity(Gravity.CENTER_VERTICAL);
		LayoutParams mnl = new LayoutParams(-1, 0, 1f);
		mnl.topMargin = mnl.bottomMargin = dp(8);
		addView(menu, mnl);
		menu.addOnLayoutChangeListener((v, l, t2, r, b, ol, ot, or, ob) -> {
			if ((b - t2) != (ob - ot)) {
				menuKey = -1;
				post(this::refresh);
			}
		});

		// yalnız ses: mini oynatıcı (dokun: alana / çalana dön, ▶❚❚, uzun bas: kapat)
		mini = new LinearLayout(ctx);
		mini.setGravity(Gravity.CENTER_VERTICAL);
		mini.setPadding(dp(8), dp(8), dp(8), dp(8));
		GradientDrawable mg = new GradientDrawable();
		mg.setCornerRadius(dp(16));
		mg.setColor(0x22FFFFFF);
		mg.setStroke(Math.max(1, dp(1)), YoldaStyle.alpha(YoldaStyle.signal(ctx), 0.35f));
		miniBg = mg;
		mini.setClickable(true);
		mini.setContentDescription("Çalan");
		mini.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			YoldaNowPlaying.open(a);
		});
		mini.setOnLongClickListener(v -> {
			YoldaStyle.haptic(v);
			a.yoldaClosePlayer();
			updateMini();
			return true;
		});
		LinearLayout mt = new LinearLayout(ctx);
		mt.setOrientation(VERTICAL);
		miniTitle = text(ctx, "", 12.5f, true, t.ink);
		miniTitle.setSingleLine(true);
		miniTitle.setEllipsize(TextUtils.TruncateAt.END);
		mt.addView(miniTitle);
		miniSub = text(ctx, "Yalnız ses · uzun bas: kapat", 10.5f, false, t.muted);
		miniSub.setSingleLine(true);
		miniSub.setEllipsize(TextUtils.TruncateAt.END);
		mt.addView(miniSub);
		LayoutParams ml = new LayoutParams(0, -2, 1f);
		ml.leftMargin = dp(4);
		mini.addView(mt, ml);
		miniPlay = new ImageView(ctx);
		miniPlay.setImageResource(R.drawable.yi_pause);
		int pp = dp(9);
		miniPlay.setPadding(pp, pp, pp, pp);
		styleMini();
		miniPlay.setContentDescription("Oynat / duraklat");
		miniPlay.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			YoldaNowPlaying.togglePlay(a);
			updateMini();
		});
		mini.addView(miniPlay, new LayoutParams(dp(40), dp(40)));
		mini.setVisibility(GONE);
		LayoutParams mpl = new LayoutParams(-1, -2);
		mpl.topMargin = 0;
		mpl.bottomMargin = dp(10);
		addView(mini, mpl);

		// geniş sesli komut düğmesi
		mic = new LinearLayout(ctx);
		mic.setGravity(Gravity.CENTER_VERTICAL);
		mic.setPadding(dp(6), 0, dp(14), 0);
		mic.setClickable(true);
		mic.setFocusable(true);
		mic.setContentDescription("Sesli komut");
		mic.setOnClickListener(v -> {
			v.animate().scaleX(0.96f).scaleY(0.96f).setDuration(80)
					.withEndAction(() -> v.animate().scaleX(1f).scaleY(1f).setDuration(140).start()).start();
			a.startVoiceAssistant();
		});
		FrameLayout dot = micDot = new FrameLayout(ctx);
		ImageView mi = micIcon = new ImageView(ctx);
		mi.setImageResource(R.drawable.yi_mic);
		dot.addView(mi, new FrameLayout.LayoutParams(dp(21), dp(21), Gravity.CENTER));
		mic.addView(dot, new LayoutParams(dp(46), dp(46)));
		LinearLayout mtx = new LinearLayout(ctx);
		mtx.setOrientation(VERTICAL);
		mtx.setPadding(dp(12), 0, 0, 0);
		TextView m1 = micTitle = text(ctx, "Merhaba Yolda", 16, true, 0xFFF3D48F);
		m1.setMaxLines(1);
		// "Merhaba Yolda" dar sütunda 16 sp ile sığmıyordu ("Merhaba Yo"): alana göre 11-16 sp küçülür
		androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(m1, 11, 16, 1,
				android.util.TypedValue.COMPLEX_UNIT_SP);
		mtx.addView(m1);
		TextView m2 = micSub = text(ctx, "Dokun ya da söyle", 11, false, 0x9EF3D48F);
		m2.setMaxLines(1);
		// dar şeritte "Dokun ya da söyl" diye kenarda kesiliyordu: başlık gibi alana göre 9-11 sp küçülür
		androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(m2, 9, 11, 1,
				android.util.TypedValue.COMPLEX_UNIT_SP);
		mtx.addView(m2);
		mic.addView(mtx, new LayoutParams(0, -2, 1f));
		addView(mic, new LayoutParams(-1, dp(58)));
		styleMic();
	}

	private ImageView micIcon;
	private TextView micTitle;
	private GradientDrawable miniBg;
	private GradientDrawable micDotIdle;
	/** Sesli asistan dinlemeye başlayınca / bitince (alan: zayıf tutulan dinleyici yaşasın). */
	private final Runnable listenChanged = this::updateListening;

	{
		YoldaAiGlow.addListener(listenChanged);
	}

	/** Dinlerken: kapsül "Dinliyorum…" der, mikrofon dairesi temanın renklerini alır (tasarım: Merhaba Yolda ışıltısı). */
	private void updateListening() {
		if (micTitle == null) return;
		boolean on = YoldaAiGlow.isListening();
		micTitle.setText(on ? "Dinliyorum…" : "Merhaba Yolda");
		boolean small = micSubHidden;
		micSub.setVisibility((on || small) ? GONE : VISIBLE);
		if (on) {
			GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
					YoldaAiGlow.colors(YoldaStyle.current(getContext())));
			g.setShape(GradientDrawable.OVAL);
			YoldaGlass.paintSoft(micDot, g);
			micIcon.setImageTintList(ColorStateList.valueOf(0xFFFFFFFF));
		} else if (micDotIdle != null) {
			YoldaGlass.paintSoft(micDot, micDotIdle);
			micIcon.setImageTintList(ColorStateList.valueOf(YoldaStyle.signal(getContext())));
		}
	}

	/** Alçak ekranda alt yazı gizli (onSizeChanged). */
	private boolean micSubHidden;

	/** Tema değişti: Merhaba Yolda ve kısayollar temanın vurgu renginde (önceden sabit altın kalıyordu). */
	public void applyTheme() {
		styleMic();
		styleMini();
		speedKey = "";
		updateSpeed();
		refresh();
	}

	/** Mini oynatıcı kutusu ve düğmesi (tema / cam görünümü değişince de). */
	private void styleMini() {
		Context ctx = getContext();
		miniBg.setStroke(Math.max(1, dp(1)), YoldaStyle.alpha(YoldaStyle.signal(ctx), 0.35f));
		miniBg.setCornerRadius(dp(YoldaGlass.liquid(ctx) ? 24 : 16));
		YoldaGlass.paint(mini, miniBg);
		miniPlay.setImageTintList(ColorStateList.valueOf(YoldaGlass.primaryInk(ctx, 0xFF24151F)));
		GradientDrawable pg = new GradientDrawable();
		pg.setShape(GradientDrawable.OVAL);
		pg.setColor(YoldaGlass.primary(ctx, 0xFFF5F2F6));
		YoldaGlass.paint(miniPlay, pg);
	}

	private void styleMic() {
		Context ctx = getContext();
		int s = YoldaStyle.signal(ctx);
		GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
				new int[]{YoldaStyle.alpha(s, 0.20f), YoldaStyle.alpha(s, 0.07f)});
		bg.setCornerRadius(dp(999));
		bg.setStroke(Math.max(1, dp(1.5f)), YoldaStyle.alpha(s, 0.75f));
		YoldaGlass.paint(mic, bg);
		GradientDrawable dg = new GradientDrawable();
		dg.setShape(GradientDrawable.OVAL);
		dg.setColors(YoldaStyle.signalDot(ctx));
		dg.setStroke(Math.max(1, dp(1)), YoldaStyle.alpha(s, 0.5f));
		YoldaGlass.paintSoft(micDot, dg);
		micDotIdle = dg;
		micIcon.setImageTintList(ColorStateList.valueOf(s));
		micTitle.setTextColor(s);
		micSub.setTextColor(YoldaStyle.alpha(s, 0.62f));
		if (miniBg != null) miniBg.setStroke(Math.max(1, dp(1)), YoldaStyle.alpha(s, 0.35f));
		YoldaAiGlow.attach(mic, 0); // kenarda temanın renkleriyle dönen ışıltı
		updateListening();
	}

	/** Sesli komut düğmesi (testler ve "dinliyor" göstergesi için). */
	public View getMicButton() {
		return mic;
	}

	/** Alçak ekran (yatay telefon): mini oynatıcı ve mikrofon küçülür, çizgi gizlenir; menüye yer kalsın. */
	@Override
	protected void onSizeChanged(int w, int h, int ow, int oh) {
		super.onSizeChanged(w, h, ow, oh);
		if (w > 0) { // dar sütun (araç): saat ve imza sığsın
			boolean narrow = w / getResources().getDisplayMetrics().density < 200;
			clock.setTextSize(TypedValue.COMPLEX_UNIT_SP, narrow ? 32 : 38);
			sig.setTextSize(TypedValue.COMPLEX_UNIT_SP, narrow ? 16 : 19);
		}
		boolean s = (h > 0) && (h / getResources().getDisplayMetrics().density < 420);
		if (s == shortRail) return;
		shortRail = s;
		post(() -> {
			ViewGroup.LayoutParams ml = mic.getLayoutParams();
			ml.height = dp(s ? 48 : 58);
			mic.setLayoutParams(ml);
			ViewGroup.LayoutParams dl = micDot.getLayoutParams(); // daire düğmenin içinde kalsın (kenara taşmasın)
			dl.width = dl.height = dp(s ? 38 : 46);
			micDot.setLayoutParams(dl);
			mic.setPadding(dp(s ? 5 : 6), 0, dp(14), 0);
			micSubHidden = s;
			micSub.setVisibility((s || YoldaAiGlow.isListening()) ? GONE : VISIBLE);
			if (hr.getLayoutParams() instanceof LayoutParams hl) {
				hl.topMargin = hl.bottomMargin = dp(s ? 8 : 12);
				hr.setLayoutParams(hl);
			}
			mini.setPadding(dp(8), dp(s ? 4 : 8), dp(6), dp(s ? 4 : 8));
			ViewGroup.LayoutParams pl = miniPlay.getLayoutParams();
			pl.width = pl.height = dp(s ? 34 : 40);
			miniPlay.setLayoutParams(pl);
			miniSub.setVisibility(s ? GONE : VISIBLE);
			updateSpeed();
			if (mini.getLayoutParams() instanceof LayoutParams mpl) {
				mpl.bottomMargin = dp(s ? 6 : 10);
				mini.setLayoutParams(mpl);
			}
		});
	}

	@Override
	protected void onAttachedToWindow() {
		super.onAttachedToWindow();
		YoldaRadar.addListener(radarListener);
		removeCallbacks(tick);
		post(tick);
		updateSpeed();
		refresh();
	}

	@Override
	protected void onDetachedFromWindow() {
		YoldaRadar.removeListener(radarListener);
		removeCallbacks(tick);
		super.onDetachedFromWindow();
	}

	/** Liquid'de sütundaki her düğme tam oval (Merhaba Yolda ve hız göstergesiyle bir bütün); Klasik'te eski köşe. */
	private float round(Context ctx, int classicDp) {
		return dp(YoldaGlass.liquid(ctx) ? 999 : classicDp);
	}

	/** Sayfa değişti / ölçü değişti: menü öğelerini (Geri, Ana sayfa, kısayollar) yeniden kur. */
	public void refresh() {
		int id = a.getActiveFragmentId();
		// ana sayfa: kart içi (liste / seçici) açıkken değil; o zaman da Geri ve Ana sayfa görünür (çıkılamıyordu)
		boolean home = (id == R.id.home_fragment) && !a.yoldaHomeInner();
		int avail = Math.round(menu.getHeight() / getResources().getDisplayMetrics().density);
		if (avail <= 0) avail = 160; // henüz ölçülmedi: yerleşimden sonra yeniden kurulur
		int rows = Math.min(4, (avail + 8) / 54); // satır 46 + aralık 8
		int key = YoldaGlass.style(getContext()).hashCode() * 31 + (home ? 1000 : 0) + rows * 10 + (a.isYoldaAreaFull() ? 1 : 0);
		if (key == menuKey) return;
		menuKey = key;
		menu.removeAllViews();
		Context ctx = getContext();
		int n = 0;
		if (!home) {
			if (rows >= 3) {
				addRow(ctx, "Geri", R.drawable.yi_left, 0xFFF5F2F6, v -> a.yoldaBack(), n++);
				addRow(ctx, "Ana sayfa", R.drawable.yi_home_fill, 0xFFF5F2F6, v -> a.yoldaGoHome(), n++);
				addRow(ctx, "Tam ekran", R.drawable.expand, 0xFFF5F2F6, v -> a.setYoldaAreaFull(true), n++);
			} else { // yer dar: üçü tek satırda, yalnız simge
				navBar(ctx, Math.max(36, Math.min(46, avail)));
			}
			return;
		}
		int sg = YoldaStyle.signal(ctx), sg2 = YoldaStyle.calm(sg, 1.1f, 0.85f); // temanın vurgusu
		Object[][] q = {{"Eve git", R.drawable.yi_home_fill, sg}, {"İşe git", R.drawable.yi_work, sg2},
				{"Benzinlik", R.drawable.yi_fuel, sg}, {"Otopark", R.drawable.yi_parking, sg2}};
		for (int i = 0; (i < q.length) && (n < rows); i++) {
			String nm = (String) q[i][0];
			addRow(ctx, nm, (int) q[i][1], (int) q[i][2], v -> {
				switch (nm) {
					case "Eve git" -> NavFragment.voiceGo(a, "home", null);
					case "İşe git" -> NavFragment.voiceGo(a, "work", null);
					case "Benzinlik" -> NavFragment.navigateTo(ctx, "benzin istasyonu", false);
					default -> NavFragment.navigateTo(ctx, "otopark", false);
				}
			}, n++);
		}
	}

	/** Dar sütunda Geri · Ana sayfa · Tam ekran tek satırda (yalnız simge, eşit genişlik). */
	private void navBar(Context ctx, int hdp) {
		LinearLayout row = new LinearLayout(ctx);
		row.setGravity(Gravity.CENTER_VERTICAL);
		Object[][] b = {{"Geri", R.drawable.yi_left}, {"Ana sayfa", R.drawable.yi_home_fill}, {"Tam ekran", R.drawable.expand}};
		for (int i = 0; i < b.length; i++) {
			String nm = (String) b[i][0];
			FrameLayout f = new FrameLayout(ctx);
			GradientDrawable rb = new GradientDrawable();
			rb.setCornerRadius(round(ctx, 14));
			rb.setColor(0x14FFFFFF);
			rb.setStroke(Math.max(1, dp(1)), 0x17FFFFFF);
			YoldaGlass.paint(f, rb);
			f.setClickable(true);
			f.setFocusable(true);
			f.setContentDescription(nm);
			f.setOnClickListener(v -> {
				YoldaStyle.haptic(v);
				switch (nm) {
					case "Geri" -> a.yoldaBack();
					case "Ana sayfa" -> a.yoldaGoHome();
					default -> a.setYoldaAreaFull(true);
				}
			});
			ImageView ii = new ImageView(ctx);
			ii.setImageResource((int) b[i][1]);
			ii.setImageTintList(ColorStateList.valueOf(0xFFF5F2F6));
			f.addView(ii, new FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER));
			LayoutParams l = new LayoutParams(0, -1, 1f);
			if (i > 0) l.leftMargin = dp(8);
			row.addView(f, l);
		}
		menu.addView(row, new LayoutParams(-1, dp(hdp)));
	}

	private void addRow(Context ctx, String name, int icon, int col, OnClickListener click, int index) {
		LinearLayout r = new LinearLayout(ctx);
		r.setGravity(Gravity.CENTER_VERTICAL);
		r.setPadding(dp(7), 0, dp(12), 0);
		GradientDrawable rb = new GradientDrawable();
		rb.setCornerRadius(round(ctx, 14));
		rb.setColor(0x14FFFFFF);
		rb.setStroke(Math.max(1, dp(1)), 0x17FFFFFF);
		YoldaGlass.paint(r, rb);
		r.setClickable(true);
		r.setFocusable(true);
		r.setContentDescription(name);
		r.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			click.onClick(v);
		});
		FrameLayout ib = new FrameLayout(ctx);
		GradientDrawable ig = new GradientDrawable();
		ig.setCornerRadius(round(ctx, 9));
		ig.setColor(YoldaStyle.alpha(col, 0.16f));
		ig.setStroke(Math.max(1, dp(1)), YoldaStyle.alpha(col, 0.30f));
		YoldaGlass.paintSoft(ib, ig);
		ImageView ii = new ImageView(ctx);
		ii.setImageResource(icon);
		ii.setImageTintList(ColorStateList.valueOf(col));
		ib.addView(ii, new FrameLayout.LayoutParams(dp(15), dp(15), Gravity.CENTER));
		r.addView(ib, new LayoutParams(dp(28), dp(28)));
		TextView tx = text(ctx, name, 14, true, YoldaStyle.current(ctx).ink);
		tx.setSingleLine(true);
		tx.setEllipsize(TextUtils.TruncateAt.END);
		tx.setPadding(dp(10), 0, 0, 0);
		r.addView(tx, new LayoutParams(0, -2, 1f));
		r.addView(text(ctx, "›", 18, false, 0x66FFFFFF));
		LayoutParams rl = new LayoutParams(-1, dp(46));
		if (index > 0) rl.topMargin = dp(8);
		menu.addView(r, rl);
	}

	private String lastClock = "";

	private void updateClock() {
		Date now = new Date();
		String c = new SimpleDateFormat("HH:mm", Locale.ROOT).format(now);
		if (c.equals(lastClock)) return;
		lastClock = c;
		clock.setText(c);
		String d = new SimpleDateFormat("EEEE, d MMMM", new Locale("tr")).format(now);
		date.setText(d.isEmpty() ? d : (Character.toUpperCase(d.charAt(0)) + d.substring(1)));
		YoldaWeather.Now w = YoldaWeather.cachedNow();
		wx.setText((w == null) ? "" : (YoldaWeather.emojiNow(w.code()) + " " + w.temp() + "° · " + shortCond(w.code())));
		wx.setVisibility((w == null) ? GONE : VISIBLE);
	}

	/** Hava yeni geldi: hemen yaz (dakikayı beklemeden). */
	public void weatherChanged() {
		lastClock = "";
		updateClock();
	}

	private static String shortCond(int code) {
		String s = YoldaWeather.text(code);
		return s.startsWith("Parçalı") ? "Parçalı" : s;
	}

	private void updateSpeed() {
		YoldaRadarCore.Ahead ah = YoldaRadar.ahead;
		showSpeed(YoldaRadar.hasFix() ? YoldaRadar.speed : -1, YoldaRadar.limit, YoldaRadar.limitEstimated,
				(ah != null) ? ah.meters() : -1);
	}

	/**
	 * Hız göstergesinin yüzeyi (tasarım 24 Ara). Liquid: levha ve hız tek camda, radar yakınken turuncu, aşımda kırmızı.
	 * Klasik: eskisi gibi kartsız, üstünde ince çizgi. Yalnız durum değişince yeniden kurulur (her konumda değil).
	 */
	private void styleSpeed(int state) {
		Context ctx = getContext();
		String key = YoldaGlass.style(ctx) + YoldaStyle.current(ctx).name + state + shortRail;
		if (key.equals(speedKey)) return;
		speedKey = key;
		boolean liquid = YoldaGlass.liquid(ctx);
		hr.setVisibility(liquid ? GONE : VISIBLE);
		if (liquid) {
			GradientDrawable g = new GradientDrawable();
			g.setCornerRadius(dp(999));
			g.setColor((state == 2) ? 0xB8C82024 : (state == 1) ? 0xA8C45C14 : 0x14FFFFFF);
			YoldaGlass.paint(speedBox, g);
		} else {
			speedBox.setBackground(null);
		}
		int v = liquid ? dp(3) : 0;
		speedBox.setPadding(liquid ? dp(7) : 0, v, liquid ? dp(10) : 0, v);
		int size = dp(liquid ? 46 : 52);
		if (sign.getLayoutParams().width != size) sign.setLayoutParams(new LayoutParams(size, size));
		((View) speed.getParent()).setPadding(dp(liquid ? 9 : 12), 0, 0, 0);
		LayoutParams l = (LayoutParams) speedBox.getLayoutParams();
		l.topMargin = liquid ? dp(shortRail ? 6 : 8) : 0;
		speedBox.setLayoutParams(l);
	}

	/** Göstergeyi verilen değerlerle yazar ({@code spd} &lt; 0: konum yok, {@code radar} &lt; 0: önde radar yok). Testler de kullanır. */
	public void showSpeed(int spd, int lim, boolean estimated, int radar) {
		Context ctx = getContext();
		sign.setText((lim > 0) ? String.valueOf(lim) : "—");
		sign.setTextSize(TypedValue.COMPLEX_UNIT_SP, (YoldaGlass.liquid(ctx) && (lim >= 100)) ? 16 : 20); // cam içinde levha biraz küçük
		boolean fix = spd >= 0;
		speed.setText(fix ? String.valueOf(spd) : "—");
		boolean over = (lim > 0) && fix && YoldaRadarCore.overSpeed(spd, lim) && !estimated;
		boolean liquid = YoldaGlass.liquid(ctx);
		styleSpeed(over ? 2 : (radar >= 0) ? 1 : 0);
		speed.setTextColor((over && !liquid) ? 0xFFFF6B6B : YoldaStyle.current(ctx).ink);
		speedSub.setTextColor(liquid ? 0xF2FFFFFF : (radar >= 0) ? 0xFFFDBA74 : YoldaStyle.current(ctx).muted);
		speedSub.setText(!YoldaRadar.isEnabled(ctx) ? "Radar kapalı" : (radar >= 0) ? ("Radar " + RadarFragment.meters(radar))
				: (over && liquid) ? ("Sınır " + lim + " · aşıyor")
				: (lim > 0) ? ("km/s · Sınır " + lim + (estimated ? " ~" : "")) : "km/s"); // sınır yoksa levha "–" gösteriyor; uzun yazı dar sütunda kesiliyordu
	}

	/** Mini oynatıcı: çalan bir şey var ve görüntü alanda değil (yalnız ses / müzik / radyo). */
	private void updateMini() {
		MediaSessionCallback cb = a.getMediaSessionCallback();
		MediaLib.PlayableItem pi = a.getCurrentPlayable();
		BodyLayout b = a.getBody();
		boolean on = (pi != null) && (b != null) && b.isFrameMode() && (cb.isPlaying() || !YoldaNowPlaying.isStopped(cb));
		if (on) {
			String tt = YoldaNowPlaying.titleOf(cb);
			miniTitle.setText((tt != null) ? tt : pi.getName());
			miniSub.setText(pi.isVideo() ? "Yalnız ses · uzun bas: kapat" : "Çalıyor · uzun bas: kapat");
			miniPlay.setImageResource(cb.isPlaying() ? R.drawable.yi_pause : R.drawable.yi_play);
		}
		int vis = on ? VISIBLE : GONE;
		if (mini.getVisibility() != vis) {
			mini.setVisibility(vis);
			menuKey = -1; // menü satır sayısı mini oynatıcıya göre
			refresh();
		}
	}

	private TextView text(Context ctx, String s, float size, boolean bold, int color) {
		TextView v = new TextView(ctx);
		v.setText(s);
		v.setTextSize(TypedValue.COMPLEX_UNIT_SP, size);
		v.setTextColor(color);
		if (bold) v.setTypeface(Typeface.DEFAULT_BOLD);
		v.setShadowLayer(dp(2), 0, dp(1), 0x40000000);
		return v;
	}

	private int dp(float v) {
		return Math.round(v * getResources().getDisplayMetrics().density);
	}

	@Nullable
	public static YoldaRail find(@Nullable View host) {
		if (!(host instanceof android.view.ViewGroup g)) return null;
		for (int i = 0; i < g.getChildCount(); i++) if (g.getChildAt(i) instanceof YoldaRail r) return r;
		return null;
	}
}
