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
	private final YoldaSpeedRail speed, vspeed;
	private boolean active, landHome;
	private int edge;

	public YoldaPageBar(MainActivityDelegate a) {
		super(a.getContext());
		this.a = a;
		Context ctx = getContext();
		setGravity(Gravity.CENTER);
		setClickable(true); // arkadaki sayfaya dokunuş geçmesin
		addView(button(ctx, R.drawable.yi_left, "Geri", v -> a.yoldaBack()));
		addView(button(ctx, R.drawable.yi_home_fill, "Ana sayfa", v -> a.yoldaGoHome()));
		// ara boşluk: yatay sütunda hız / radar göstergesi üstte (kabuktaki sol kenar göstergesi yerine)
		FrameLayout gap = new FrameLayout(ctx);
		vspeed = new YoldaSpeedRail(ctx);
		vspeed.setPinned(true);
		vspeed.setAllowed(false);
		vspeed.setPadding(0, dp(4), 0, dp(4)); // 64 dp sütuna sığsın
		vspeed.setElevation(0);
		gap.addView(vspeed, new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.CENTER_HORIZONTAL));
		addView(gap);
		mic = button(ctx, R.drawable.yi_mic, "Sesli komut", v -> a.startVoiceAssistant());
		addView(mic);
		// dikey ana sayfa: altta geniş "Hey Yolda" (tasarımdaki telefon düzeni; yüzen kabuk yok)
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
		tx.setText("Hey Yolda");
		tx.setTextSize(17);
		tx.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
		wideText = tx;
		tx.setPadding(dp(12), 0, 0, 0);
		wide.addView(tx, new LayoutParams(0, -2, 1f));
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

	/** Tema değişti: düğmelerin camı yeni temayla. */
	public void applyTheme() {
		Context ctx = getContext();
		for (int i : new int[]{0, 1}) getChildAt(i).setBackground(YoldaStyle.glass(ctx, YoldaStyle.current(ctx), 999));
		int s = YoldaStyle.signal(ctx);
		GradientDrawable mg = new GradientDrawable();
		mg.setShape(GradientDrawable.OVAL);
		mg.setColors(YoldaStyle.signalDot(ctx));
		mg.setStroke(Math.max(1, dp(1.5f)), YoldaStyle.alpha(s, 0.75f));
		mic.setBackground(mg);
		((ImageView) mic.getChildAt(0)).setImageTintList(ColorStateList.valueOf(s));
		int[] d = YoldaStyle.signalDot(ctx);
		GradientDrawable wb = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
				new int[]{YoldaStyle.alpha(d[1], 0.55f), YoldaStyle.alpha(d[1], 0.33f)});
		wb.setCornerRadius(dp(999));
		wb.setStroke(Math.max(1, dp(1.5f)), YoldaStyle.alpha(s, 0.75f));
		wide.setBackground(wb);
		GradientDrawable dg = new GradientDrawable();
		dg.setShape(GradientDrawable.OVAL);
		dg.setColors(d);
		dg.setStroke(Math.max(1, dp(1)), YoldaStyle.alpha(s, 0.5f));
		wideDot.setBackground(dg);
		wideIcon.setImageTintList(ColorStateList.valueOf(s));
		wideText.setTextColor(s);
		wideBg2 = wb;
		edge = -1; // yeni zeminin kenarı da uyarı rengini alsın
		speedChanged();
	}

	private GradientDrawable wideBg2;

	private void speedChanged() {
		int c = speed.alertColor();
		if (c == edge) return;
		edge = c;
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

	/** Dikey ana sayfa kipi: yalnız altta geniş Hey Yolda (Geri / Ana sayfa yok). */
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

	/** Çubuk ekranda mı (gizli çubuktaki gösterge görünür sayılmasın). */
	public void setActive(boolean on) {
		active = on;
		syncSpeed();
	}

	/** Dar yatay ana sayfa: sütunda yalnız hız göstergesi ve mikrofon (Geri / Ana sayfa yok). */
	public void setLandHome(boolean h) {
		if (landHome == h) return;
		landHome = h;
		if (!home) for (int i : new int[]{0, 1}) getChildAt(i).setVisibility(h ? GONE : VISIBLE);
	}

	private void syncSpeed() {
		vspeed.setAllowed(active && vertical && !home);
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
			if (i == 2) l = v ? new LayoutParams(-1, 0, 1f) : new LayoutParams(0, 1, 1f); // ara boşluk (yatayda hız göstergesi)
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
