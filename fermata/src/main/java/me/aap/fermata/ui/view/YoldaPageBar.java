package me.aap.fermata.ui.view;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;

import me.aap.fermata.R;
import me.aap.fermata.ui.activity.MainActivityDelegate;

/**
 * Dar ekranda (v5 sütununun sığmadığı: dikey telefon, 720 dp'den dar araç) iç sayfaların sabit çubuğu: yüzen
 * kabuğun yerine. Yatayda solda ince sütun, dikeyde üstte şerit: ‹ Geri · ⌂ Ana sayfa · 🎤 Sesli komut. İçerik
 * çubuğun yanında / altında başlar, üstüne binmez.
 */
public final class YoldaPageBar extends LinearLayout {
	public static final int SIZE_DP = 64;
	private final MainActivityDelegate a;
	private final FrameLayout mic;
	private final LinearLayout wide;
	private boolean vertical, home;
	private final YoldaSpeedRail speed;
	private boolean landHome;
	private int edge;

	public YoldaPageBar(MainActivityDelegate a) {
		super(a.getContext());
		this.a = a;
		Context ctx = getContext();
		setGravity(Gravity.CENTER);
		setClickable(true); // arkadaki sayfaya dokunuş geçmesin
		addView(button(ctx, R.drawable.yi_left, "Geri", v -> a.yoldaBack()));
		addView(button(ctx, R.drawable.yi_home_fill, "Ana sayfa", v -> a.yoldaGoHome()));
		addView(new View(ctx)); // ara boşluk (hız ana sayfanın üst satırında; sütunda yer yok, mikrofonu aşağı itiyordu)
		mic = button(ctx, R.drawable.yi_mic, "Sesli komut", v -> a.startVoiceAssistant());
		addView(mic);
		// dikey ana sayfa: altta geniş "Merhaba Yolda" (tasarımdaki telefon düzeni; yüzen kabuk yok)
		wide = new LinearLayout(ctx);
		wide.setGravity(Gravity.CENTER_VERTICAL);
		wide.setPadding(dp(6), 0, dp(16), 0);
		wide.setClickable(true);
		wide.setFocusable(true);
		wide.setContentDescription("Sesli komut");
		wide.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			a.startVoiceAssistant();
		});
		FrameLayout dot = wideDot = new FrameLayout(ctx);
		ImageView mi = wideIcon = new ImageView(ctx);
		mi.setImageResource(R.drawable.yi_mic);
		dot.addView(mi, new FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER));
		wide.addView(dot, new LayoutParams(dp(44), dp(44)));
		android.widget.TextView tx = new android.widget.TextView(ctx);
		tx.setText("Merhaba Yolda");
		tx.setTextSize(17);
		tx.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
		tx.setMaxLines(1);
		androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(tx, 11, 17, 1,
				android.util.TypedValue.COMPLEX_UNIT_SP);
		wideText = tx;
		tx.setPadding(dp(12), 0, 0, 0);
		wide.addView(tx, new LayoutParams(0, -2, 1f));
		// dinlerken sağda küçük ses çubukları (tasarım: Merhaba Yolda ışıltısı)
		bars = new YoldaAiGlow.Bars(ctx);
		bars.setVisibility(GONE);
		LayoutParams blp = new LayoutParams(dp(20), dp(18));
		blp.rightMargin = dp(8);
		wide.addView(bars, blp);
		// hız / radar: kabuktaki sol kenar göstergesi yerine çubuğun sağında; uyarıda çubuğun kenarı uyarı renginde
		speed = new YoldaSpeedRail(ctx);
		speed.setHorizontal();
		speed.setVideo(true); // yalnız önemli anda (radar yakın, aşım, bölge): hız zaten destenin üst satırında
		speed.setAllowed(false); // yalnız ana sayfa kipinde (gizli çubukta görünür sayılmasın)
		speed.onChange = this::speedChanged;
		wide.addView(speed, new LayoutParams(-2, -1));
		wide.setVisibility(GONE);
		addView(wide);
		setVertical(true);
		applyTheme();
	}

	private FrameLayout wideDot;
	private ImageView wideIcon;
	private android.widget.TextView wideText;
	private View bars;
	private YoldaAiGlow glow;
	private GradientDrawable dotIdle;
	/** Sesli asistan dinlemeye başlayınca / bitince (alan: zayıf tutulan dinleyici yaşasın). */
	private final Runnable listenChanged = this::updateListening;

	{
		YoldaAiGlow.addListener(listenChanged);
	}

	/** Dinlerken: yazı "Dinliyorum…", mikrofon dairesi temanın renklerinde, sağda ses çubukları. */
	private void updateListening() {
		if (wideText == null) return;
		boolean on = YoldaAiGlow.isListening();
		wideText.setText(on ? "Dinliyorum…" : "Merhaba Yolda");
		bars.setVisibility(on ? VISIBLE : GONE);
		label();
		if (on) {
			int[] gc = YoldaAiGlow.colors(YoldaStyle.current(getContext()));
			GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, gc);
			g.setShape(GradientDrawable.OVAL);
			YoldaGlass.paintSoft(wideDot, g);
			wideIcon.setImageTintList(ColorStateList.valueOf(0xFFFFFFFF));
		} else if (dotIdle != null) {
			YoldaGlass.paintSoft(wideDot, dotIdle);
			wideIcon.setImageTintList(ColorStateList.valueOf(YoldaStyle.signal(getContext())));
		}
	}

	/** Tema değişti: düğmelerin camı yeni temayla. */
	public void applyTheme() {
		Context ctx = getContext();
		for (int i : new int[]{0, 1}) getChildAt(i).setBackground(YoldaStyle.glass(ctx, YoldaStyle.current(ctx), 999));
		int s = YoldaStyle.signal(ctx);
		GradientDrawable mg = new GradientDrawable();
		mg.setShape(GradientDrawable.OVAL);
		mg.setColors(YoldaStyle.signalDot(ctx));
		mg.setStroke(Math.max(1, dp(1.5f)), YoldaStyle.alpha(s, 0.75f));
		YoldaGlass.paint(mic, mg);
		((ImageView) mic.getChildAt(0)).setImageTintList(ColorStateList.valueOf(s));
		int[] d = YoldaStyle.signalDot(ctx);
		GradientDrawable wb = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
				new int[]{YoldaStyle.alpha(d[1], 0.55f), YoldaStyle.alpha(d[1], 0.33f)});
		wb.setCornerRadius(dp(999));
		wb.setStroke(Math.max(1, dp(1.5f)), YoldaStyle.alpha(s, 0.75f));
		YoldaGlass.paint(wide, wb);
		GradientDrawable dg = new GradientDrawable();
		dg.setShape(GradientDrawable.OVAL);
		dg.setColors(d);
		dg.setStroke(Math.max(1, dp(1)), YoldaStyle.alpha(s, 0.5f));
		YoldaGlass.paintSoft(wideDot, dg);
		dotIdle = dg;
		wideIcon.setImageTintList(ColorStateList.valueOf(s));
		wideText.setTextColor(s);
		wideBg2 = wb;
		glow = YoldaAiGlow.attach(wide, 0); // kenarda temanın renkleriyle dönen ışıltı
		edge = -1; // yeni zeminin kenarı da uyarı rengini alsın
		speedChanged();
		updateListening();
	}

	private GradientDrawable wideBg2;

	/** Dar telefonda hız ve radar gelince ad yarım kalıyordu ("Merhaba"): mikrofon yeter, yer uyarının. */
	private void label() {
		android.util.DisplayMetrics m = getResources().getDisplayMetrics();
		boolean tight = (m.widthPixels / m.density) < 480;
		wideText.setVisibility((tight && (speed.getVisibility() == VISIBLE) && !YoldaAiGlow.isListening()) ? INVISIBLE : VISIBLE);
	}

	private void speedChanged() {
		if (wideText != null) label();
		int c = speed.alertColor();
		if (c == edge) return;
		edge = c;
		if (glow != null) glow.setAlert(c);
		GradientDrawable g = wideBg2;
		if (g == null) return;
		g.setStroke(Math.max(1, dp((c != 0) ? 2.5f : 1.5f)), (c != 0) ? c : YoldaStyle.alpha(YoldaStyle.signal(getContext()), 0.75f));
	}

	/** Testler için: çubuğun kenarındaki uyarı rengi (yoksa 0). */
	public int alertColor() {
		return edge;
	}

	/** Testler için: çubuktaki hız / radar göstergesi. */
	public YoldaSpeedRail getSpeedRail() {
		return speed;
	}

	/** Dikey ana sayfa kipi: yalnız altta geniş Merhaba Yolda (Geri / Ana sayfa yok). */
	public void setHome(boolean h) {
		if (home == h) return;
		home = h;
		for (int i = 0; i < 4; i++) getChildAt(i).setVisibility((h || (landHome && (i < 2))) ? GONE : VISIBLE);
		wide.setVisibility(h ? VISIBLE : GONE);
		speed.setAllowed(h);
		syncSpeed();
		if (h) {
			setOrientation(HORIZONTAL);
			setPadding(0, 0, 0, 0);
			wide.setLayoutParams(new LayoutParams(0, -1, 1f));
		} else {
			setTag(null);
			setVertical(vertical);
		}
	}

	private final YoldaMapShade shade = new YoldaMapShade(this);

	/** Arkasında bütün ekranı kaplayan harita var: düğmelerin altı koyulur. */
	public void setOnMap(boolean on) {
		shade.set(on);
	}

	@Override
	protected void dispatchDraw(@androidx.annotation.NonNull android.graphics.Canvas c) {
		shade.draw(c, dp(999), getChildAt(0), getChildAt(1), mic);
		super.dispatchDraw(c);
	}

	/** Çubuk ekranda mı (gizli çubuktaki gösterge görünür sayılmasın). */
	public void setActive(boolean on) {
	}

	/** Dar yatay ana sayfa: sütunda yalnız hız göstergesi ve mikrofon (Geri / Ana sayfa yok). */
	public void setLandHome(boolean h) {
		if (landHome == h) return;
		landHome = h;
		if (!home) for (int i : new int[]{0, 1}) getChildAt(i).setVisibility(h ? GONE : VISIBLE);
	}

	private void syncSpeed() {
	}

	public View getMicButton() {
		return home ? wide : mic;
	}

	/** Yatay ekranda sütun (true), dikeyde üst şerit (false). */
	public void setVertical(boolean v) {
		if (home || ((vertical == v) && (getTag() != null))) {
			vertical = v;
			syncSpeed();
			return;
		}
		setTag(Boolean.TRUE);
		vertical = v;
		setOrientation(v ? VERTICAL : HORIZONTAL);
		int s = dp(52);
		for (int i = 0; i < 4; i++) {
			View c = getChildAt(i);
			LayoutParams l;
			if (i == 2) l = v ? new LayoutParams(1, 0, 1f) : new LayoutParams(0, 1, 1f); // ara boşluk
			else {
				l = new LayoutParams(s, s);
				if ((i == 1) || (i == 3)) {
					if (v) l.topMargin = dp(10);
					else l.leftMargin = dp(10);
				}
			}
			c.setLayoutParams(l);
		}
		setPadding(dp(v ? 6 : 12), dp(v ? 12 : 6), dp(v ? 6 : 12), dp(v ? 12 : 6));
		syncSpeed();
	}

	private FrameLayout button(Context ctx, int icon, String desc, OnClickListener click) {
		FrameLayout f = new FrameLayout(ctx);
		f.setBackground(YoldaStyle.glass(ctx, YoldaStyle.current(ctx), 999));
		f.setClickable(true);
		f.setFocusable(true);
		f.setContentDescription(desc);
		f.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			click.onClick(v);
		});
		ImageView ii = new ImageView(ctx);
		ii.setImageResource(icon);
		ii.setImageTintList(ColorStateList.valueOf(0xFFFFFFFF));
		f.addView(ii, new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER));
		return f;
	}

	private int dp(float v) {
		return Math.round(v * getResources().getDisplayMetrics().density);
	}
}
