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
	public static final int WIDTH_DP = 184, SLIM_DP = 164;
	/** Saat camının boyu: sağ üstteki düğme kapsülüyle aynı. */
	public static final int CLOCK_DP = 48;
	/**
	 * Ana sayfanın alt şeridi (Kişiler, Müzik, TV) ile "Merhaba Yolda" aynı yükseklikte ve aynı çizgide
	 * (kullanıcı isteği 25 Ara): düğme boyu, ekranın altından payı ve üstündeki kartlarla arası.
	 */
	public static final int STRIP_DP = 54, STRIP_BOTTOM_DP = 12, STRIP_GAP_DP = YoldaStyle.GAP;

	/** Sütun genişliği: araç ekranında ve yatay telefonda dar, orta alan ferah (kullanıcı isteği 28 Ara); tablette geniş. */
	public static int widthDp(Context ctx) {
		return (ctx.getResources().getConfiguration().screenWidthDp < 1100) ? SLIM_DP : WIDTH_DP;
	}
	private final MainActivityDelegate a;
	private final TextView clock, date, sign, speed, speedSub;
	private final LinearLayout menu;
	private final LinearLayout mini;
	private final TextView miniTitle, miniSub;
	private final ImageView miniPlay;
	/** Tek Cam: çalanın kapağı sol camda (ana sayfadan buraya uçar). */
	private final ImageView miniArt;
	private boolean wasHome = true;
	/** Testler: çalan şarkının adı (gerçek ses olmadan). */
	@Nullable
	public static volatile String songForTest;
	private final LinearLayout mic;
	private final TextView micSub;
	private final FrameLayout micDot;
	private final LinearLayout speedBox;
	/** Saatin altındaki her şey; taşıyıcı. */
	private final LinearLayout body;
	/** Hız, kısayollar ve mini oynatıcı: her görünümde tek cam, sağdaki kartlarla aynı üst ve alt çizgide (kullanıcı onayı 28 Ara). */
	private final LinearLayout upper;
	private final LinearLayout head;
	/** Sağdaki camda görünen satır sayısı: sol camın satırları onlarla aynı çizgide (kullanıcı onayı 27 Ara). */
	private int oneRows = 3;
	private boolean narrow;
	/** Ana ekran Tek Cam mı: kapak uçar, oynatıcı ortada, satırlar sağdakilerle aynı çizgide. */
	private boolean one;
	private String speedKey = "";
	private boolean shortRail; // alçak ekran
	private static final float SKY_DP = 17;
	private final Runnable radarListener = this::updateSpeed;
	private final Runnable tick = new Runnable() {
		@Override
		public void run() {
			if (++ticks % 30 == 0) lastClock = ""; // hava yazısı yarım dakikada bir yenilensin
			if ((ticks % 300 == 0) && isShown()) askWeather();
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
		one = YoldaOne.on(ctx, a.isCarActivity());
		setOrientation(VERTICAL);
		setClipChildren(false);
		setClickable(false);

		// saat ve hava (kullanıcı onayı 28 Ara: imza ve tarih yok): sağ üstteki düğme kapsülünün eşi olan cam (kullanıcı onayı 28 Ara), dokununca hava durumu
		LinearLayout tb = head = new LinearLayout(ctx);
		tb.setGravity(Gravity.CENTER_VERTICAL);
		tb.setClickable(true);
		tb.setContentDescription("Hava durumu");
		tb.setOnClickListener(v -> a.showFragment(R.id.yolda_weather_fragment));
		clock = text(ctx, "", 28, true, t.ink);
		clock.setIncludeFontPadding(false);
		clock.setLetterSpacing(-0.03f);
		clock.setSingleLine(true);
		tb.addView(clock, new LayoutParams(-2, -2)); // saat kendi genişliğinde (kesilmesin)
		date = text(ctx, "", SKY_DP, true, 0xF2FFFFFF); // "⛅ 7°"
		date.setTextSize(TypedValue.COMPLEX_UNIT_DIP, SKY_DP);
		date.setIncludeFontPadding(false);
		date.setSingleLine(true);
		date.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
		date.addOnLayoutChangeListener((v, l, t2, r, b, ol, ot, or, ob) -> {
			if ((r - l) != (or - ol)) post(this::weatherChanged); // yer belli olunca sığan en uzun biçim
		});
		LayoutParams dl = new LayoutParams(0, -2, 1f);
		dl.leftMargin = dp(6);
		tb.addView(date, dl);
		addView(tb);
		body = new LinearLayout(ctx);
		body.setOrientation(VERTICAL);
		body.setClipChildren(false);
		addView(body, new LayoutParams(-1, 0, 1f));
		upper = new LinearLayout(ctx);
		upper.setOrientation(VERTICAL);
		upper.setClipChildren(false);
		upper.addOnLayoutChangeListener((v, l, t2, r, b, ol, ot, or, ob) -> {
			if ((b - t2) != (ob - ot)) post(this::fitSpeed);
		});
		body.addView(upper, new LayoutParams(-1, 0, 1f));
		// hız: sütunun en büyük yazısı; sağında sınır levhası, altında km/s / radar uzaklığı
		LinearLayout sp = speedBox = new LinearLayout(ctx);
		sp.setGravity(Gravity.CENTER_VERTICAL);
		sp.setClickable(true);
		sp.setContentDescription("Hız sınırı ve radar"); // kabuktaki "Hız ve radar" göstergesiyle karışmasın
		sp.setOnClickListener(v -> a.showFragment(R.id.yolda_radar_fragment));
		sp.setPadding(dp(18), 0, dp(12), 0);
		LinearLayout sc = new LinearLayout(ctx);
		sc.setOrientation(VERTICAL);
		speed = text(ctx, "—", 54, true, t.ink);
		speed.setMaxLines(1);
		speed.setIncludeFontPadding(false);
		speed.setLetterSpacing(-0.04f);
		speed.setGravity(Gravity.CENTER_VERTICAL);
		androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(speed, 26, 54, 1,
				TypedValue.COMPLEX_UNIT_SP); // "127" de sığsın
		sc.addView(speed, new LayoutParams(-1, dp(58)));
		speedSub = text(ctx, "", 14, true, t.muted);
		YoldaKit.shrinkable(speedSub);
		sc.addView(speedSub);
		sp.addView(sc, new LayoutParams(0, -2, 1f));
		sign = text(ctx, "—", 21, true, 0xFF141014);
		sign.setGravity(Gravity.CENTER);
		GradientDrawable sg = new GradientDrawable();
		sg.setShape(GradientDrawable.OVAL);
		sg.setColor(0xFFFFFFFF);
		sg.setStroke(dp(6), 0xFFE53935);
		sign.setBackground(sg);
		LayoutParams sgl = new LayoutParams(dp(58), dp(58));
		sgl.leftMargin = dp(6);
		sp.addView(sign, sgl);
		LayoutParams spl = new LayoutParams(-1, dp(100));
		spl.topMargin = dp(10);
		upper.addView(sp, spl);

		// menü: kalan bütün yükseklik; kaç satır sığıyorsa o kadar (ölçülen yüksekliğe göre, taşma yok)
		menu = new LinearLayout(ctx);
		menu.setOrientation(VERTICAL);
		menu.setGravity(Gravity.BOTTOM); // son düğme sağdaki büyük kartla aynı çizgide biter
		LayoutParams mnl = new LayoutParams(-1, 0, 1f);
		mnl.topMargin = mnl.bottomMargin = dp(STRIP_GAP_DP);
		upper.addView(menu, mnl);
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
		miniArt = new ImageView(ctx);
		miniArt.setScaleType(ImageView.ScaleType.CENTER_CROP);
		miniArt.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
		miniArt.setClipToOutline(true);
		miniArt.setOutlineProvider(new android.view.ViewOutlineProvider() {
			@Override
			public void getOutline(View v, android.graphics.Outline o) {
				o.setRoundRect(0, 0, v.getWidth(), v.getHeight(), dp(10));
			}
		});
		miniArt.setVisibility(GONE);
		mini.addView(miniArt, new LayoutParams(dp(38), dp(38)));
		LayoutParams ml = new LayoutParams(0, -2, 1f);
		ml.leftMargin = dp(4);
		mini.addView(mt, ml);
		miniPlay = new ImageView(ctx);
		miniPlay.setImageResource(R.drawable.yi_pause);
		int pp = dp(9);
		miniPlay.setPadding(pp, pp, pp, pp);
		mini.addView(miniPlay, new LayoutParams(dp(40), dp(40))); // önce yerine: styleMini boyunu değiştirir (v2-412'de sütun bu yüzden hiç kurulmuyordu)
		styleMini();
		miniPlay.setContentDescription("Oynat / duraklat");
		miniPlay.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			YoldaNowPlaying.togglePlay(a);
			updateMini();
		});
		mini.setVisibility(GONE);
		LayoutParams mpl = new LayoutParams(-1, -2);
		mpl.topMargin = 0;
		mpl.bottomMargin = dp(STRIP_GAP_DP);
		upper.addView(mini, mpl);

		// geniş sesli komut düğmesi
		mic = new LinearLayout(ctx);
		mic.setGravity(Gravity.CENTER_VERTICAL);
		mic.setPadding(dp(8), 0, dp(14), 0);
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
		dot.addView(mi, new FrameLayout.LayoutParams(dp(23), dp(23), Gravity.CENTER));
		mic.addView(dot, new LayoutParams(dp(40), dp(40)));
		LinearLayout mtx = new LinearLayout(ctx);
		mtx.setOrientation(VERTICAL);
		mtx.setPadding(dp(8), 0, 0, 0);
		TextView m1 = micTitle = text(ctx, "Merhaba Yolda", 17, true, 0xFFF3D48F);
		m1.setMaxLines(1);
		m1.setGravity(Gravity.CENTER_VERTICAL); // küçülünce satırın üstünde kalmasın, düğmede ortalı dursun
		// "Merhaba Yolda" dar sütunda 16 sp ile sığmıyordu ("Merhaba Yo"): alana göre 11-16 sp küçülür
		androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(m1, 11, 17, 1,
				android.util.TypedValue.COMPLEX_UNIT_SP);
		mtx.addView(m1);
		TextView m2 = micSub = text(ctx, "Dokun ya da söyle", 11, false, 0x9EF3D48F);
		m2.setMaxLines(1);
		// dar şeritte "Dokun ya da söyl" diye kenarda kesiliyordu: başlık gibi alana göre 9-11 sp küçülür
		androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(m2, 9, 11, 1,
				android.util.TypedValue.COMPLEX_UNIT_SP);
		mtx.addView(m2);
		mic.addView(mtx, new LayoutParams(0, -2, 1f));
		body.addView(mic, new LayoutParams(-1, dp(STRIP_DP)));
		styleMic();
		join();
	}

	/** Saat camı ile altındaki tek camı temaya göre boyar ve yerleştirir. */
	private void join() {
		Context ctx = getContext();
		one = YoldaOne.on(ctx, a.isCarActivity());
		LayoutParams bl = (LayoutParams) body.getLayoutParams(), sl = (LayoutParams) speedBox.getLayoutParams(),
				ml = (LayoutParams) menu.getLayoutParams(), pl = (LayoutParams) mini.getLayoutParams(),
				cl = (LayoutParams) mic.getLayoutParams(), hl = (LayoutParams) head.getLayoutParams();
		// saat camı sağ üstteki düğme kapsülüyle aynı çizgide ve aynı boyda; altındaki cam sağdaki kartlarla birlikte başlar
		boolean car = a.isCarActivity();
		int edge = dp(YoldaStyle.TOP) - dp(4), all = edge + dp(YoldaStyle.TITLE_ROW) + dp(YoldaStyle.GAP); // sütunun üst payı kapsülünkinden 4 dp az
		hl.height = dp(CLOCK_DP);
		hl.topMargin = edge + (dp(YoldaStyle.TITLE_ROW) - hl.height) / 2;
		hl.bottomMargin = all - hl.topMargin - hl.height;
		head.setPadding(dp(16), 0, dp(16), 0);
		GradientDrawable g = YoldaOne.glass(ctx);
		g.setCornerRadius(dp(999));
		YoldaGlass.paint(head, g);
		YoldaOne.Sheen.on(head, 0, car);
		sizeClock();
		bl.topMargin = 0;
		cl.topMargin = dp(STRIP_GAP_DP);
		sl.topMargin = 0;
		ml.topMargin = ml.bottomMargin = 0;
		pl.bottomMargin = dp(2);
		YoldaOne.paint(upper, false);
		YoldaOne.Sheen.on(upper, 0, car);
		menu.setBackground(new YoldaOne.Lines(menu, true, true));
		if (call != null) call.look();
		body.requestLayout();
		head.requestLayout();
		fitSpeed();
	}

	/** Sağdaki camda kaç satır görünüyor (ana sayfa bildirir). */
	public void setRows(int n) {
		if ((n < 1) || (n == oneRows)) return;
		oneRows = n;
		fitSpeed();
	}

	private static int gaps(View v) {
		ViewGroup.MarginLayoutParams l = (ViewGroup.MarginLayoutParams) v.getLayoutParams();
		return l.topMargin + l.bottomMargin;
	}

	private int miniSpace() {
		return (mini.getVisibility() == GONE) ? 0 : (mini.getHeight() + gaps(mini));
	}

	/**
	 * Hız satırının boyu. Tek Cam'da sağdaki satırlarla aynı çizgilerde: son iki satır kısayolların, üstündekilerin hepsi
	 * hızın. Öteki görünümlerde, sağda tek satır varken ya da yarım satır parmağa dar gelince üçe bölünür; ana sayfada mini
	 * oynatıcı da varsa hız ona yer açar (dört kısayol kalsın).
	 */
	private void fitSpeed() {
		int all = upper.getHeight(), h;
		if (all <= 0) return; // yerleşince yeniden
		int rows = one ? oneRows : 3, each = all / rows;
		if (!wasHome) h = all - miniSpace() - Math.max(dp(56), Math.min(all / 3, dp(88))); // iç sayfa: altta tek simge satırı, kalanı hızın
		else h = (rows >= 3) ? each * (rows - 2) : ((rows == 2) && (each >= dp(96))) ? each : all / 3;
		if (wasHome && (mini.getVisibility() != GONE)) h = Math.min(h, Math.max(dp(64), all - miniSpace() - 2 * dp(50)));
		ViewGroup.LayoutParams l = speedBox.getLayoutParams();
		if (l.height == h) return;
		l.height = h;
		speedBox.setLayoutParams(l);
	}

	private void sizeClock() { // yeri sabit: çok büyük yazı ayarında da taşmaz
		clock.setTextSize(TypedValue.COMPLEX_UNIT_DIP, narrow ? 27 : 29);
	}

	/** Saatin yanındaki hava yazısı (testler). */
	public TextView getDateView() {
		return date;
	}

	/** Saat camı (testler). */
	public View getHead() {
		return head;
	}

	/** Hız ve kısayolların tek camı (testler). */
	public View getGlass() {
		return upper;
	}

	/** Ana ekran görünümü Tek Cam oldu mu ya da ondan çıkıldı mı: satırlar ve Merhaba Yolda hemen uyar. */
	public void viewChanged() {
		if (one != YoldaOne.on(getContext(), a.isCarActivity())) applyTheme();
	}

	private ImageView micIcon;
	private TextView micTitle;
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
		if (one) { // ışıltı yalnız dinlerken; öteki zamanlar alt şeridin kenarıyla aynı
			if (on) YoldaAiGlow.attach(mic, 0);
			else YoldaOne.Sheen.on(mic, 0, a.isCarActivity());
		}
		micTitle.setText(on ? "Dinliyorum…" : "Merhaba Yolda");
		micSub.setVisibility(GONE); // tasarım: yalnız ad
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

	/** Tema değişti: Merhaba Yolda ve kısayollar temanın vurgu renginde (önceden sabit altın kalıyordu). */
	public void applyTheme() {
		join();
		styleMic();
		styleMini();
		speedKey = "";
		menuKey = -1;
		updateSpeed();
		refresh();
	}

	/** Mini oynatıcı kutusu ve düğmesi (tema / cam görünümü değişince de). */
	private void styleMini() {
		Context ctx = getContext();
		mini.setBackground(null);
		sizeMini();
		miniPlay.setImageTintList(ColorStateList.valueOf(YoldaStyle.signal(ctx)));
		YoldaOne.flat(miniPlay, 24);
	}

	private void styleMic() {
		Context ctx = getContext();
		int s = YoldaStyle.signal(ctx);
		GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
				new int[]{YoldaStyle.alpha(s, 0.20f), YoldaStyle.alpha(s, 0.07f)});
		bg.setCornerRadius(dp(999));
		bg.setStroke(Math.max(1, dp(1.5f)), YoldaStyle.alpha(s, 0.75f));
		if (one) YoldaOne.paint(mic, false); // alt şeridin eşi: aynı boy, aynı çizgi
		else YoldaGlass.paint(mic, bg);
		GradientDrawable dg = new GradientDrawable();
		dg.setShape(GradientDrawable.OVAL);
		dg.setColors(YoldaStyle.signalDot(ctx));
		dg.setStroke(Math.max(1, dp(1)), YoldaStyle.alpha(s, 0.5f));
		YoldaGlass.paintSoft(micDot, dg);
		micDotIdle = dg;
		micIcon.setImageTintList(ColorStateList.valueOf(s));
		micTitle.setTextColor(s);
		micSub.setTextColor(YoldaStyle.alpha(s, 0.62f));
		if (!one) YoldaAiGlow.attach(mic, 0); // kenarda temanın renkleriyle dönen ışıltı
		updateListening();
	}

	private final YoldaMapShade shade = new YoldaMapShade(this);

	/** Arkasında bütün ekranı kaplayan harita var: camların altı koyulur. */
	public void setOnMap(boolean on) {
		shade.set(on);
	}

	@Override
	protected void dispatchDraw(@androidx.annotation.NonNull android.graphics.Canvas c) {
		boolean ring = (call != null) && call.ringing;
		shade.draw(c, dp(999), head, mic, ring ? null : call);
		shade.draw(c, dp(YoldaOne.RADIUS), upper, ring ? call : null);
		super.dispatchDraw(c);
	}

	/** Süren aramanın camı: gelen aramada ortadaki camın, görüşmede Merhaba Yolda'nın yerinde (kullanıcı onayı 29 Ara). */
	@Nullable
	private YoldaCallSide call;

	@Nullable
	YoldaCallSide getCall() {
		return call;
	}

	void setCall(@Nullable YoldaCallSide v) {
		if (call == v) return;
		YoldaCallSide old = call;
		call = v;
		if (old != null) body.removeView(old);
		boolean ring = (v != null) && v.ringing;
		upper.setVisibility(ring ? GONE : VISIBLE);
		mic.setVisibility(((v != null) && !ring) ? GONE : VISIBLE);
		if (v == null) return;
		if (ring) body.addView(v, 0, new LayoutParams(-1, 0, 1f));
		else {
			LayoutParams l = new LayoutParams(-1, dp(STRIP_DP));
			l.topMargin = dp(STRIP_GAP_DP);
			body.addView(v, l);
		}
		v.arrive();
	}

	/** Sesli komut düğmesi (testler ve "dinliyor" göstergesi için). */
	public View getMicButton() {
		return mic;
	}

	/** Menünün son satırı (hizalama testi için). */
	@Nullable
	public View getLastMenuRow() {
		return (menu.getChildCount() == 0) ? null : menu.getChildAt(menu.getChildCount() - 1);
	}

	/** Ölçüler yüksekliğe göre: hız kutusu ve mikrofon küçülür, kalan yer 2×2 kısayollara. */
	@Override
	protected void onSizeChanged(int w, int h, int ow, int oh) {
		super.onSizeChanged(w, h, ow, oh);
		float d = getResources().getDisplayMetrics().density;
		if (w > 0) { // dar sütun (araç): saat ve imza yan yana sığsın
			narrow = (w - getPaddingLeft()) / d < 176;
			// yerleşim sırasında istenen yeni yerleşim yutuluyordu: sütun bir sonraki dakikada 8 dp yukarı kayıyordu
			post(() -> {
				sizeClock();
				weatherChanged();
			});
		}
		boolean s = (h > 0) && (h / d < 440);
		if (s == shortRail) return;
		shortRail = s;
		post(() -> {
			fitSpeed();
			size(speed, -1, s ? 44 : 58);
			size(sign, s ? 50 : 58, s ? 50 : 58);
			sizeMini();
			miniSub.setVisibility(s ? GONE : VISIBLE);
			updateSpeed();
		});
	}

	/** Oynat düğmesi 48 dp ve simgesi yalın. */
	private void sizeMini() {
		int pp = dp(12), v = dp(2);
		size(miniPlay, 48, 48);
		miniPlay.setPadding(pp, pp, pp, pp);
		mini.setPadding(dp(12), v, dp(4), v);
	}

	private void size(View v, int wdp, int hdp) {
		ViewGroup.LayoutParams l = v.getLayoutParams();
		if (l == null) return; // henüz yerleştirilmedi
		l.width = (wdp < 0) ? -1 : dp(wdp);
		l.height = dp(hdp);
		v.setLayoutParams(l);
	}

	@Override
	protected void onAttachedToWindow() {
		super.onAttachedToWindow();
		YoldaRadar.addListener(radarListener);
		removeCallbacks(tick);
		post(tick);
		askWeather();
		updateSpeed();
		refresh();
	}

	@Override
	protected void onDetachedFromWindow() {
		YoldaRadar.removeListener(radarListener);
		removeCallbacks(tick);
		super.onDetachedFromWindow();
	}

	/** Sayfa değişti / ölçü değişti: menü öğelerini (Geri, Ana sayfa, kısayollar) yeniden kur. */
	public void refresh() {
		viewChanged();
		int id = a.getActiveFragmentId();
		// ana sayfa: kart içi (liste / seçici) açıkken değil; o zaman da Geri ve Ana sayfa görünür (çıkılamıyordu)
		boolean home = (id == R.id.home_fragment) && !a.yoldaHomeInner();
		if (home != wasHome) {
			wasHome = home;
			if (one) moveCover(home);
			menuKey = -1;
		}
		fitSpeed(); // iç sayfada düğmeler tek satır: yeri hıza kalır
		int avail = Math.round(menu.getHeight() / getResources().getDisplayMetrics().density);
		if (avail <= 0) avail = 160; // henüz ölçülmedi: yerleşimden sonra yeniden kurulur
		Context ctx = getContext();
		int key = (YoldaGlass.look(ctx) + YoldaStyle.current(ctx).name).hashCode() * 31 + (home ? 10_000 : 0) + avail * 2
				+ (a.isYoldaAreaFull() ? 1 : 0);
		if (key == menuKey) return;
		menuKey = key;
		menu.removeAllViews();
		boolean two = avail >= 2 * 48; // iki sıra sığıyor
		int h = two ? Math.min(400, avail / 2) : Math.max(36, Math.min(64, avail));
		if (!home) {
			Tile back = new Tile("Geri", "Geri", R.drawable.yi_left, v -> a.yoldaBack());
			Tile hm = new Tile("Ana sayfa", "Ana sayfa", R.drawable.yi_home_fill, v -> a.yoldaGoHome());
			Tile full = new Tile("Tam ekran", "Tam ekran", R.drawable.yi_full, v -> a.setYoldaAreaFull(true));
			row(ctx, Math.max(48, Math.min(64, avail)), true, back, hm, full); // üçü tek satırda, yalnız simge (kullanıcı isteği 27 Ara)
			return;
		}
		Tile eve = new Tile("Eve", "Eve git", R.drawable.yi_home_fill, v -> NavFragment.voiceGo(a, "home", null));
		Tile ise = new Tile("İşe", "İşe git", R.drawable.yi_work, v -> NavFragment.voiceGo(a, "work", null));
		Tile gas = new Tile("Benzin", "Benzinlik", R.drawable.yi_fuel, v -> NavFragment.navigateTo(ctx, "benzin istasyonu", false));
		Tile park = new Tile("Park", "Otopark", R.drawable.yi_parking, v -> NavFragment.navigateTo(ctx, "otopark", false));
		row(ctx, h, false, eve, ise);
		if (two) row(ctx, h, false, gas, park);
	}

	/** Sütundaki kare düğme: simge üstte, ad altta (alçaksa yan yana). */
	private record Tile(String label, String desc, int icon, OnClickListener click) {
	}

	private void row(Context ctx, int hdp, boolean iconOnly, Tile... tiles) {
		LinearLayout r = new LinearLayout(ctx);
		r.setClipChildren(false);
		for (Tile x : tiles) {
			LayoutParams l = new LayoutParams(0, -1, 1f);
			r.addView(tile(ctx, x, hdp, iconOnly, tiles.length == 1), l);
		}
		menu.addView(r, new LayoutParams(-1, 0, 1f)); // satırlar camı tam böler
	}

	private View tile(Context ctx, Tile x, int hdp, boolean iconOnly, boolean single) {
		LinearLayout r = new LinearLayout(ctx);
		boolean tall = (hdp >= 58) && !single;
		r.setOrientation(tall ? VERTICAL : HORIZONTAL);
		r.setGravity(Gravity.CENTER);
		// yan yana simge + ad: uzun ad ("Ana sayfa") düğmenin yuvarlak kenarına yapışmasın
		boolean side = !tall && !iconOnly && !single;
		boolean longName = side && (x.label().length() > 7); // "Ana sayfa": son harf kesiliyordu, yazıya daha çok yer
		int px = dp((side && !longName && (widthDp(ctx) >= WIDTH_DP)) ? 9 : longName ? 5 : 4);
		r.setPadding(px, 0, px, 0);
		boolean liquid = YoldaGlass.liquid(ctx);
		YoldaOne.flat(r, 18);
		r.setClickable(true);
		r.setFocusable(true);
		r.setContentDescription(x.desc());
		r.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			x.click().onClick(v);
		});
		ImageView ii = new ImageView(ctx);
		ii.setImageResource(x.icon());
		ii.setImageTintList(ColorStateList.valueOf((liquid && !YoldaMetal.on(ctx)) ? 0xFFFFFFFF : YoldaStyle.signal(ctx)));
		int is = dp(iconOnly ? 30 : tall ? 26 : longName ? 16 : side ? 17 : 19);
		r.addView(ii, new LayoutParams(is, is));
		if (iconOnly) return r;
		TextView tx = text(ctx, x.label(), 14, true, YoldaStyle.current(ctx).ink);
		YoldaKit.shrinkable(tx);
		tx.setIncludeFontPadding(false);
		tx.setGravity(Gravity.CENTER);
		LayoutParams tl = new LayoutParams(-2, -2);
		if (tall) tl.topMargin = dp((hdp >= 70) ? 7 : 4);
		else tl.leftMargin = dp(longName ? 3 : side ? 4 : 6);
		r.addView(tx, tl);
		return r;
	}

	@Nullable
	private YoldaArt.Art shownArt;
	private String lastClock = "";

	private void updateClock() {
		Date now = new Date();
		String c = new SimpleDateFormat("HH:mm", Locale.ROOT).format(now);
		if (c.equals(lastClock)) return;
		lastClock = c;
		clock.setText(c);
		YoldaWeather.Now w = (YoldaWeather.cachedNow() != null) ? YoldaWeather.cachedNow() : wx;
		if (w == null) {
			date.setText("");
			return;
		}
		String deg = w.temp() + "°", full = YoldaWeather.emojiNow(w.code()) + " " + deg;
		int room = date.getWidth();
		date.setText(((room > 0) && (date.getPaint().measureText(full) > room)) ? deg : full); // derece hiç kesilmez
	}

	/** Son alınan hava (internet yokken saklanan). */
	@Nullable
	private YoldaWeather.Now wx;

	/** Hava yalnız hava kartı açılınca isteniyordu: kart yokken tarihin yanında derece hiç çıkmıyordu. Taze ise istek yapılmaz. */
	private void askWeather() {
		YoldaWeather.get(getContext()).main().onSuccess(n -> {
			wx = n;
			if (isAttachedToWindow()) weatherChanged();
		});
	}

	/** Hava yeni geldi: hemen yaz (dakikayı beklemeden). */
	public void weatherChanged() {
		lastClock = "";
		updateClock();
	}

	private void updateSpeed() {
		YoldaRadarCore.Ahead ah = YoldaRadar.ahead;
		showSpeed(YoldaRadar.hasFix() ? YoldaRadar.speed : -1, YoldaRadar.limit, YoldaRadar.limitEstimated,
				(ah != null) ? ah.meters() : -1);
	}

	/** Göstergeyi seçilen biçime getirir; yalnız tema, görünüm ya da ölçü değişince yeniden kurulur. */
	private void styleSpeed() {
		Context ctx = getContext();
		String key = YoldaGlass.look(ctx) + YoldaStyle.current(ctx).name + shortRail;
		if (key.equals(speedKey)) return;
		speedKey = key;
		pickGauge(ctx);
		if (glow == null) speedBox.setBackground(glow = new YoldaSpeedGlow(new YoldaSpeedGlow.Source() {
			@Override
			public void halo(android.graphics.Canvas c, android.graphics.Paint q, float width) {
				if (gauge != null) {
					gauge.halo(c, q, width);
					return;
				}
				float w = width * getResources().getDisplayMetrics().density * .6f; // Sade: rakamın ve levhanın ardından
				View col = (View) speed.getParent();
				float l = col.getLeft() + speed.getLeft(), t = col.getTop() + speed.getTop();
				float tw = Math.min(speed.getWidth(), speed.getPaint().measureText(speed.getText().toString()));
				q.setStyle(android.graphics.Paint.Style.STROKE);
				q.setStrokeWidth(w);
				c.drawLine(l, t + speed.getHeight() * .96f, l + tw, t + speed.getHeight() * .96f, q);
				q.setStyle(android.graphics.Paint.Style.FILL);
				c.drawCircle(sign.getLeft() + sign.getWidth() / 2f, sign.getTop() + sign.getHeight() / 2f, sign.getWidth() / 2f + w / 2, q);
			}

			@Override
			public int shape() {
				return (gauge != null) ? gauge.shape() : (speed.length() * 31 + sign.getLeft()) * 31 + sign.getTop() + speed.getHeight();
			}
		}, getResources().getDisplayMetrics().density, YoldaOne.RADIUS));
	}

	/** Aşımın ve öndeki radarın ışığı: kutuyu boyamaz, göstergeden cama yayılır. */
	@Nullable
	private YoldaSpeedGlow glow;

	/** Testler için: ışığın gücü (0: yok). */
	public float glowPower() {
		return (glow == null) ? 0 : glow.power();
	}

	/** Hız ile sınırı tek gövdede gösteren biçim (Temalar); "Sade"de null. */
	@Nullable
	private YoldaGauge gauge;

	private void pickGauge(Context ctx) {
		String want = !YoldaMetal.gaugePicked(ctx) ? YoldaMetal.ARC : YoldaMetal.gauge(ctx);
		boolean plain = YoldaMetal.PLAIN.equals(want);
		if (plain ? (gauge == null) : ((gauge != null) && gauge.style().equals(want) && gauge.lit(ctx))) return;
		if (gauge != null) speedBox.removeView(gauge);
		gauge = plain ? null : new YoldaGauge(ctx, want, YoldaGlass.liquid(ctx) ? 34 : 24);
		for (int i = 0; i < speedBox.getChildCount(); i++) speedBox.getChildAt(i).setVisibility(plain ? VISIBLE : GONE);
		speedBox.setPadding(plain ? dp(18) : 0, 0, plain ? dp(12) : 0, 0);
		if (gauge != null) speedBox.addView(gauge, new LayoutParams(0, -1, 1f));
	}

	/** Testler için: gösterge (Sade'de null). */
	@Nullable
	public YoldaGauge gauge() {
		return gauge;
	}

	/** Göstergeyi verilen değerlerle yazar ({@code spd} &lt; 0: konum yok, {@code radar} &lt; 0: önde radar yok). Testler de kullanır. */
	public void showSpeed(int spd, int lim, boolean estimated, int radar) {
		Context ctx = getContext();
		sign.setText((lim > 0) ? String.valueOf(lim) : "—");
		sign.setTextSize(TypedValue.COMPLEX_UNIT_SP, (lim >= 100) ? (shortRail ? 17 : 20) : (shortRail ? 20 : 24));
		boolean fix = spd >= 0;
		speed.setText(fix ? String.valueOf(spd) : "—");
		boolean over = (lim > 0) && fix && YoldaRadarCore.overSpeed(spd, lim) && !estimated;
		int state = over ? 2 : (radar >= 0) ? 1 : 0;
		styleSpeed();
		if (glow != null) glow.set((state == 2) ? YoldaSpeedGlow.RED : YoldaSpeedGlow.AMBER,
				(state == 2) ? YoldaSpeedGlow.over(spd, lim) : (state == 1) ? YoldaSpeedGlow.radar(radar) : 0);
		speedSub.setTextColor((state > 0) ? 0xFFFFFFFF : YoldaStyle.current(ctx).muted);
		speedSub.setText(!YoldaRadar.isEnabled(ctx) ? "Radar kapalı" : (radar >= 0) ? ("Radar " + RadarFragment.meters(radar))
				: over ? "Hız aşımı" : ((lim > 0) && estimated) ? "km/s · tahmin" : "km/s");
		if (gauge != null) gauge.set(spd, lim, estimated, over, radar >= 0, speedSub.getText().toString());
	}

	/** Kapak ana sayfa ile sol cam arasında uçar. */
	private void moveCover(boolean toHome) {
		YoldaArt.Art art = YoldaArt.current();
		int[] from = toHome ? YoldaOne.rect(miniArt) : YoldaOne.coverRect();
		updateMini();
		if ((art == null) || (from == null)) return;
		View target = toHome ? YoldaOne.coverView() : miniArt;
		if (target != null) postDelayed(() -> { // yeni yerleşim otursun
			if (isAttachedToWindow() && one) YoldaOne.fly(getRootView().findViewById(R.id.main_activity), art.bmp(), from, target);
		}, 60);
	}

	/** Mini oynatıcı: çalan bir şey var ve görüntü alanda değil (yalnız ses / müzik / radyo). */
	private void updateMini() {
		MediaSessionCallback cb = a.getMediaSessionCallback();
		MediaLib.PlayableItem pi = a.getCurrentPlayable();
		BodyLayout b = a.getBody();
		boolean on = (pi != null) && (b != null) && b.isFrameMode() && (cb.isPlaying() || !YoldaNowPlaying.isStopped(cb));
		String fake = songForTest;
		if (fake != null) on = true;
		if (one && wasHome) on = false; // Tek Cam ana sayfasında oynatıcı zaten ortada: yer kısayollara
		YoldaArt.Art art = on ? YoldaArt.current() : null;
		if (art != shownArt) {
			shownArt = art;
			miniArt.setImageBitmap((art == null) ? null : art.bmp());
		}
		miniArt.setVisibility((art != null) ? VISIBLE : GONE);
		if (on && (pi == null)) miniTitle.setText(fake);
		else if (on) {
			String tt = YoldaNowPlaying.titleOf(cb);
			miniTitle.setText((tt != null) ? tt : pi.getName());
			miniSub.setText((pi.isVideo() && !YoldaNowPlaying.isMusic(cb)) ? "Yalnız ses · uzun bas: kapat" : "Çalıyor · uzun bas: kapat");
			miniPlay.setImageResource(cb.isPlaying() ? R.drawable.yi_pause : R.drawable.yi_play);
		}
		if (on) wrapMini();
		int vis = on ? VISIBLE : GONE;
		if (mini.getVisibility() != vis) {
			mini.setVisibility(vis);
			menuKey = -1; // menü satır sayısı mini oynatıcıya göre
			refresh();
		}
	}

	/**
	 * Alt yazı yokken (alçak araç ekranı) sığmayan ad iki satıra yayılır: "Youtube…" diye kalıyordu. Sütuna sığmayan
	 * sözcük varsa tek satır kalır, sözcük ortasından bölünmez.
	 */
	private void wrapMini() {
		int w = miniTitle.getWidth();
		if (w <= 0) {
			miniTitle.post(() -> {
				if (miniTitle.getWidth() > 0) wrapMini();
			});
			return;
		}
		String s = miniTitle.getText().toString();
		boolean two = (miniSub.getVisibility() == GONE) && (miniTitle.getPaint().measureText(s) > w);
		if (two) for (String x : s.split("\\s+")) if (miniTitle.getPaint().measureText(x) > w - dp(1)) two = false;
		if (two == (miniTitle.getMaxLines() == 2)) return;
		miniTitle.setSingleLine(!two);
		if (two) miniTitle.setMaxLines(2);
		miniTitle.setEllipsize(TextUtils.TruncateAt.END);
	}

	private TextView text(Context ctx, String s, float size, boolean bold, int color) {
		TextView v = YoldaKit.whole(new TextView(ctx));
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
