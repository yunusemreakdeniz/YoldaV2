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

import me.aap.fermata.R;
import me.aap.fermata.ui.activity.MainActivityDelegate;

/**
 * Sol sütundaki arama bildirimi (kullanıcı onayı 29 Ara, tasarım B): arama gelince sütunun ortadaki camı arayan kişiye döner,
 * görüşme sürerken "Merhaba Yolda"nın yerinde küçük kapsül durur. Sayfadaki hiçbir parça yer değiştirmez, üstüne bir şey binmez.
 * Dokununca büyük arama ekranı açılır. Yazılar dp ile: çok büyük yazı ayarında da dar sütundan taşmaz.
 */
final class YoldaCallSide extends LinearLayout {
	private static final int INK = 0xFFFFFFFF, SOFT = 0xCCFFFFFF, WARN = 0xFFFDBA74;
	private static final int PAD = 12, BTN = 60, ROW = 54;
	/** Gelen arama camı mı, görüşme kapsülü mü. */
	final boolean ringing;
	private final FrameLayout face;
	private final TextView letter, name, line;
	private final ImageView phone;
	private final YoldaCallScreen.Talk talk;
	private final View[] rings;
	private final android.animation.Animator[] beats;
	private final Runnable tick = new Runnable() {
		@Override
		public void run() {
			time();
			postDelayed(this, 1000);
		}
	};

	YoldaCallSide(MainActivityDelegate a, boolean ringing) {
		super(a.getContext());
		this.ringing = ringing;
		Context ctx = getContext();
		setClickable(true);
		setFocusable(true);
		setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			YoldaCallScreen.open(a);
		});
		face = new FrameLayout(ctx);
		face.setClipChildren(false);
		face.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
		rings = new View[ringing ? 2 : 0];
		beats = new android.animation.Animator[rings.length];
		for (int i = 0; i < rings.length; i++) {
			View r = rings[i] = new View(ctx);
			r.setBackground(oval(0x334ADE80));
			face.addView(r, new FrameLayout.LayoutParams(-1, -1));
		}
		phone = new ImageView(ctx);
		phone.setImageResource(R.drawable.yi_call);
		phone.setImageTintList(ColorStateList.valueOf(YoldaCallScreen.GREEN_INK));
		GradientDrawable fg = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{0xFF63E892, 0xFF34C76A});
		fg.setShape(GradientDrawable.OVAL);
		phone.setBackground(fg);
		face.addView(phone, new FrameLayout.LayoutParams(-1, -1));
		letter = text(ctx, 18, YoldaCallScreen.GREEN_INK);
		letter.setGravity(Gravity.CENTER);
		face.addView(letter, new FrameLayout.LayoutParams(-1, -1));
		name = text(ctx, ringing ? 19 : 15, INK);
		name.setEllipsize(TextUtils.TruncateAt.END);
		line = text(ctx, ringing ? 13.5f : 13, SOFT);
		talk = new YoldaCallScreen.Talk(ctx);
		if (ringing) {
			setOrientation(VERTICAL);
			setGravity(Gravity.CENTER_HORIZONTAL);
			setPadding(dp(PAD), dp(PAD), dp(PAD), dp(PAD));
			setClipChildren(false);
			addView(new View(ctx), new LayoutParams(1, 0, 1f)); // kalan yer yukarıda ve düğmelerin üstünde eşit
			addView(face, new LayoutParams(dp(72), dp(72)));
			name.setGravity(Gravity.CENTER);
			LayoutParams nl = new LayoutParams(-1, dp(26));
			nl.topMargin = dp(10);
			addView(name, nl);
			line.setText("Seni arıyor");
			line.setGravity(Gravity.CENTER);
			addView(line, new LayoutParams(-1, dp(18)));
			addView(new View(ctx), new LayoutParams(1, 0, 1f));
			LinearLayout row = new LinearLayout(ctx);
			row.setGravity(Gravity.CENTER);
			row.setPadding(dp(4), 0, dp(4), 0);
			row.addView(button(YoldaCallScreen.RED, 0xFFFFFFFF, true, "Reddet", BTN, 0, v -> YoldaCallScreen.endCall(a)));
			row.addView(new View(ctx), new LayoutParams(0, 1, 1f));
			row.addView(button(YoldaCallScreen.GREEN, YoldaCallScreen.GREEN_INK, false, "Cevapla", BTN, 0, v -> YoldaCallScreen.answerCall(a)));
			addView(row, new LayoutParams(-1, -2));
		} else {
			setGravity(Gravity.CENTER_VERTICAL);
			setPadding(dp(8), 0, 0, 0);
			addView(face, new LayoutParams(dp(38), dp(38)));
			LinearLayout two = new LinearLayout(ctx);
			two.setOrientation(VERTICAL);
			name.setGravity(Gravity.CENTER_VERTICAL);
			two.addView(name, new LayoutParams(-1, dp(20)));
			LinearLayout low = new LinearLayout(ctx);
			low.setGravity(Gravity.CENTER_VERTICAL);
			LayoutParams tl = new LayoutParams(dp(17), dp(14));
			tl.rightMargin = dp(4);
			low.addView(talk, tl);
			line.setFontFeatureSettings("tnum");
			low.addView(line);
			two.addView(low, new LayoutParams(-1, dp(17)));
			LayoutParams twl = new LayoutParams(0, -2, 1f);
			twl.leftMargin = dp(7);
			addView(two, twl);
			addView(button(YoldaCallScreen.RED, 0xFFFFFFFF, true, "Kapat", ROW, 6, v -> YoldaCallScreen.endCall(a)));
		}
		look();
		update();
	}

	/** Cam: gelen aramada ortadaki camın, görüşmede saat kapsülünün eşi (tema değişince de). */
	void look() {
		Context ctx = getContext();
		GradientDrawable g = YoldaOne.glass(ctx), rim = new GradientDrawable();
		float r = ringing ? dp(YoldaOne.RADIUS) : dp(999);
		g.setCornerRadius(r);
		int l = getPaddingLeft(), t = getPaddingTop(), e = getPaddingRight(), b = getPaddingBottom();
		YoldaGlass.paint(this, g);
		setPadding(l, t, e, b);
		rim.setCornerRadius(r);
		rim.setStroke(Math.max(1, dp(1.3f)), ringing ? 0x994ADE80 : 0x4D4ADE80);
		setForeground(rim);
	}

	/** Ad, baş harf, süre ve sessiz hali. */
	void update() {
		String nm = YoldaCallScreen.who(getContext());
		boolean known = !nm.isEmpty() && Character.isLetter(nm.charAt(0));
		String full = !nm.isEmpty() ? nm : (ringing ? "Gelen arama" : "Görüşme"), s = full;
		letter.setText(known ? nm.substring(0, 1).toUpperCase(new java.util.Locale("tr")) : "");
		phone.setImageAlpha(known ? 0 : 255);
		setContentDescription("Arama ekranını aç: " + full);
		if (!ringing) { // dar kapsül: yalnız ilk ad; numara sığmaz, büyük ekranda yazar
			int sp = nm.indexOf(' ');
			s = !known ? "Görüşme" : (sp > 1) ? nm.substring(0, sp) : nm;
		}
		boolean two = ringing && (s.length() > 18) && (s.indexOf(' ') > 0); // uzun ad iki satır
		name.setMaxLines(two ? 2 : 1);
		ViewGroup.LayoutParams l = name.getLayoutParams();
		int h = dp(ringing ? (two ? 40 : 26) : 20);
		if (l.height != h) {
			l.height = h;
			name.setLayoutParams(l);
		}
		androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(name, ringing ? 12 : 10, ringing ? (two ? 16 : 19) : 15, 1,
				TypedValue.COMPLEX_UNIT_DIP);
		if (!s.contentEquals(name.getText())) name.setText(s);
		time();
	}

	private void time() {
		if (ringing) return;
		boolean mute = YoldaCallScreen.isMuted();
		String t = YoldaCallScreen.elapsed();
		if (!t.contentEquals(line.getText())) line.setText(t);
		line.setVisibility(t.isEmpty() ? GONE : VISIBLE);
		line.setTextColor(mute ? WARN : SOFT);
		if (talk.quiet != mute) {
			talk.quiet = mute;
			talk.invalidate();
		}
	}

	/** Yüz, kalan yere göre: alçak ekranda küçülür, düğmeler hep tam boy. */
	@Override
	protected void onSizeChanged(int w, int h, int ow, int oh) {
		super.onSizeChanged(w, h, ow, oh);
		int px = ringing ? Math.max(dp(40), Math.min(dp(96), h - dp(2 * PAD + BTN + 26 + 18 + 10 + 34))) : dp(38);
		letter.setTextSize(TypedValue.COMPLEX_UNIT_PX, px * .42f);
		int p = Math.round(px * .27f);
		phone.setPadding(p, p, p, p);
		ViewGroup.LayoutParams l = face.getLayoutParams();
		if (l.width == px) return;
		post(() -> {
			l.width = l.height = px;
			face.setLayoutParams(l);
		});
	}

	/** Usulca belirir. */
	void arrive() {
		if (YoldaMotion.still()) return;
		setAlpha(0f);
		setScaleX(.95f);
		setScaleY(.95f);
		animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(260).setInterpolator(new android.view.animation.DecelerateInterpolator(1.8f)).start();
	}

	@Override
	protected void onAttachedToWindow() {
		super.onAttachedToWindow();
		removeCallbacks(tick);
		post(tick);
		for (int i = 0; i < rings.length; i++) {
			if (YoldaMotion.still()) {
				rings[i].setScaleX(1.18f + .16f * i);
				rings[i].setScaleY(1.18f + .16f * i);
				continue;
			}
			android.animation.ObjectAnimator an = android.animation.ObjectAnimator.ofPropertyValuesHolder(rings[i],
					android.animation.PropertyValuesHolder.ofFloat(SCALE_X, 1f, 1.42f), android.animation.PropertyValuesHolder.ofFloat(SCALE_Y, 1f, 1.42f),
					android.animation.PropertyValuesHolder.ofFloat(ALPHA, 1f, 0f));
			an.setDuration(2200);
			an.setStartDelay(i * 1100L);
			an.setRepeatCount(android.animation.ValueAnimator.INFINITE);
			an.start();
			beats[i] = an;
		}
	}

	@Override
	protected void onDetachedFromWindow() {
		super.onDetachedFromWindow();
		removeCallbacks(tick);
		for (int i = 0; i < beats.length; i++) {
			if (beats[i] != null) beats[i].cancel();
			beats[i] = null;
		}
		YoldaCallScreen.gone();
	}

	private static GradientDrawable oval(int c) {
		GradientDrawable g = new GradientDrawable();
		g.setShape(GradientDrawable.OVAL);
		g.setColor(c);
		return g;
	}

	/** {@code inset}: dokunma alanının içinde görünen dairenin payı (dp). */
	private View button(int bg, int fg, boolean hang, String label, int size, int inset, OnClickListener click) {
		ImageView b = new ImageView(getContext());
		b.setImageDrawable(YoldaCallScreen.icon(getContext(), R.drawable.yi_call, hang));
		b.setImageTintList(ColorStateList.valueOf(fg));
		b.setBackground((inset > 0) ? new android.graphics.drawable.InsetDrawable(oval(bg), dp(inset)) : oval(bg));
		int p = dp(inset + (size - 2 * inset) * .27f);
		b.setPadding(p, p, p, p);
		b.setContentDescription(label);
		b.setClickable(true);
		b.setFocusable(true);
		b.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			click.onClick(v);
		});
		b.setLayoutParams(new LayoutParams(dp(size), dp(size)));
		return b;
	}

	private static TextView text(Context ctx, float dp, int color) {
		TextView t = YoldaKit.whole(new TextView(ctx));
		t.setTextSize(TypedValue.COMPLEX_UNIT_DIP, dp);
		t.setTextColor(color);
		t.setTypeface(Typeface.DEFAULT_BOLD);
		t.setIncludeFontPadding(false);
		t.setMaxLines(1);
		return t;
	}

	private int dp(float v) {
		return Math.round(v * getResources().getDisplayMetrics().density);
	}
}
