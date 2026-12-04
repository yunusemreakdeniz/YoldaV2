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

	public YoldaPageBar(MainActivityDelegate a) {
		super(a.getContext());
		this.a = a;
		Context ctx = getContext();
		setGravity(Gravity.CENTER);
		setClickable(true); // arkadaki sayfaya dokunuş geçmesin
		addView(button(ctx, R.drawable.yi_left, "Geri", v -> a.yoldaBack()));
		addView(button(ctx, R.drawable.yi_home_fill, "Ana sayfa", v -> a.yoldaGoHome()));
		addView(new View(ctx));
		mic = button(ctx, R.drawable.yi_mic, "Sesli komut", v -> a.startVoiceAssistant());
		GradientDrawable mg = new GradientDrawable();
		mg.setShape(GradientDrawable.OVAL);
		mg.setColors(new int[]{0xFF4A3818, 0xFF231A0E});
		mg.setStroke(Math.max(1, dp(1.5f)), 0xBFE2B866);
		mic.setBackground(mg);
		((ImageView) mic.getChildAt(0)).setImageTintList(ColorStateList.valueOf(0xFFF0C978));
		addView(mic);
		// dikey ana sayfa: altta geniş "Hey Yolda" (tasarımdaki telefon düzeni; yüzen kabuk yok)
		wide = new LinearLayout(ctx);
		wide.setGravity(Gravity.CENTER_VERTICAL);
		wide.setPadding(dp(6), 0, dp(16), 0);
		GradientDrawable wb = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{0x55241A0E, 0x33241A0E});
		wb.setCornerRadius(dp(999));
		wb.setStroke(Math.max(1, dp(1.5f)), 0xBFE2B866);
		wide.setBackground(wb);
		wide.setClickable(true);
		wide.setFocusable(true);
		wide.setContentDescription("Sesli komut");
		wide.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			a.startVoiceAssistant();
		});
		FrameLayout dot = new FrameLayout(ctx);
		GradientDrawable dg = new GradientDrawable();
		dg.setShape(GradientDrawable.OVAL);
		dg.setColors(new int[]{0xFF4A3818, 0xFF231A0E});
		dg.setStroke(Math.max(1, dp(1)), 0x80F0C978);
		dot.setBackground(dg);
		ImageView mi = new ImageView(ctx);
		mi.setImageResource(R.drawable.yi_mic);
		mi.setImageTintList(ColorStateList.valueOf(0xFFF0C978));
		dot.addView(mi, new FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER));
		wide.addView(dot, new LayoutParams(dp(44), dp(44)));
		android.widget.TextView tx = new android.widget.TextView(ctx);
		tx.setText("Hey Yolda");
		tx.setTextSize(17);
		tx.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
		tx.setTextColor(0xFFF3D48F);
		tx.setPadding(dp(12), 0, 0, 0);
		wide.addView(tx, new LayoutParams(0, -2, 1f));
		wide.setVisibility(GONE);
		addView(wide);
		setVertical(true);
	}

	/** Tema değişti: düğmelerin camı yeni temayla. */
	public void applyTheme() {
		Context ctx = getContext();
		for (int i : new int[]{0, 1}) getChildAt(i).setBackground(YoldaStyle.glass(ctx, YoldaStyle.current(ctx), 999));
		GradientDrawable mg = new GradientDrawable();
		mg.setShape(GradientDrawable.OVAL);
		mg.setColors(new int[]{0xFF4A3818, 0xFF231A0E});
		mg.setStroke(Math.max(1, dp(1.5f)), 0xBFE2B866);
		mic.setBackground(mg);
		GradientDrawable wb = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{0x55241A0E, 0x33241A0E});
		wb.setCornerRadius(dp(999));
		wb.setStroke(Math.max(1, dp(1.5f)), 0xBFE2B866);
		wide.setBackground(wb);
	}

	/** Dikey ana sayfa kipi: yalnız altta geniş Hey Yolda (Geri / Ana sayfa yok). */
	public void setHome(boolean h) {
		if (home == h) return;
		home = h;
		for (int i = 0; i < 4; i++) getChildAt(i).setVisibility(h ? GONE : VISIBLE);
		wide.setVisibility(h ? VISIBLE : GONE);
		if (h) {
			setOrientation(HORIZONTAL);
			setPadding(0, 0, 0, 0);
			wide.setLayoutParams(new LayoutParams(0, -1, 1f));
		} else {
			setTag(null);
			setVertical(vertical);
		}
	}

	public View getMicButton() {
		return home ? wide : mic;
	}

	/** Yatay ekranda sütun (true), dikeyde üst şerit (false). */
	public void setVertical(boolean v) {
		if (home || ((vertical == v) && (getTag() != null))) {
			vertical = v;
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
