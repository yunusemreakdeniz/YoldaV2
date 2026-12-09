package me.aap.fermata.ui.view;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;
import androidx.constraintlayout.widget.ConstraintLayout;

import me.aap.fermata.R;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.fragment.YoldaCalls;
import me.aap.fermata.ui.fragment.YoldaLog;

/**
 * Numara tuşla (tasarım "Yolda · araçta arama ekranları" 8): yazılan numara büyük, rehberde varsa kişinin adı,
 * büyük rakam tuşları, silme (basılı tut: hepsini sil), "0" basılı tut: "+", yeşil Ara. Kişiler sayfasından açılır.
 * Geniş yatayda (araç) solda numara ve Ara, sağda tuşlar; dar / dikeyde numara üstte, tuşlar altında.
 */
public final class YoldaDialPad extends FrameLayout {
	private static final int TAG_KEY = 0x7f0b5e43;
	private static final int INK = 0xFFF4F1F6, MUTED = 0xFFC9C2D1, DIM = 0xFFA99FB4, GREEN = 0xFF4ADE80,
			GREEN_INK = 0xFF052E16, KEY = 0x1AFFFFFF, GHOST = 0x1FFFFFFF;
	private static final int MAX = 16;
	private final MainActivityDelegate a;
	private final StringBuilder digits = new StringBuilder();
	private final TextView number, who;
	private final View call;
	private final View left;
	private final GridLayout keys;
	private final boolean wide;

	public static void open(MainActivityDelegate a) {
		try {
			View host = a.findViewById(R.id.main_activity);
			if (!(host instanceof ConstraintLayout cl)) return;
			YoldaDialPad v = find(a);
			if (v == null) {
				v = new YoldaDialPad(a);
				v.setTag(TAG_KEY, Boolean.TRUE);
				ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(0, 0);
				int anchor = YoldaStyle.v5 ? R.id.body_layout : ConstraintLayout.LayoutParams.PARENT_ID;
				lp.startToStart = lp.endToEnd = lp.topToTop = lp.bottomToBottom = anchor;
				v.setElevation(v.dp(28)); // arama ekranının (30) altında: arama gelirse o üstte görünür
				cl.addView(v, lp);
			}
			v.requestFocus();
		} catch (Throwable ex) {
			YoldaLog.add("Tuş takımı açılamadı: " + ex);
		}
	}

	public static void close(MainActivityDelegate a) {
		YoldaDialPad v = find(a);
		if (v == null) return;
		v.setTag(TAG_KEY, null);
		if (v.getParent() instanceof ViewGroup g) g.removeView(v);
	}

	public static boolean isShown(MainActivityDelegate a) {
		return find(a) != null;
	}

	@VisibleForTesting
	public static void typeForTest(MainActivityDelegate a, String s) {
		YoldaDialPad v = find(a);
		if (v == null) return;
		for (char c : s.toCharArray()) v.press(c);
	}

	@Nullable
	private static YoldaDialPad find(MainActivityDelegate a) {
		View host = a.findViewById(R.id.main_activity);
		if (!(host instanceof ViewGroup g)) return null;
		for (int i = 0; i < g.getChildCount(); i++)
			if ((g.getChildAt(i) instanceof YoldaDialPad v) && (v.getTag(TAG_KEY) != null)) return v;
		return null;
	}

	private YoldaDialPad(MainActivityDelegate a) {
		super(a.getContext());
		this.a = a;
		Context ctx = getContext();
		setClickable(true);
		setFocusable(true);
		setFocusableInTouchMode(true);
		GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{0xFF1A1320, 0xFF120D17});
		bg.setCornerRadius(YoldaStyle.v5 ? dp(24) : 0);
		setBackground(bg);
		Configuration cfg = getResources().getConfiguration();
		int effW = cfg.screenWidthDp - (YoldaStyle.v5 ? 200 : 0);
		wide = (cfg.screenWidthDp > cfg.screenHeightDp) && (effW >= 560);

		LinearLayout root = new LinearLayout(ctx);
		root.setOrientation(wide ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
		root.setPadding(dp(24), dp(16), dp(24), dp(20));
		addView(root, new LayoutParams(-1, -1));

		// sol / üst: başlık, numara + sil, kişi, Ara
		LinearLayout left = new LinearLayout(ctx);
		this.left = left;
		left.setOrientation(LinearLayout.VERTICAL);
		LinearLayout head = new LinearLayout(ctx);
		head.setGravity(Gravity.CENTER_VERTICAL);
		TextView cap = text(ctx, "NUMARA TUŞLA", 13, true, DIM);
		cap.setLetterSpacing(0.12f);
		head.addView(cap, new LinearLayout.LayoutParams(0, -2, 1f));
		TextView closeB = text(ctx, "Kapat", 15, true, INK);
		closeB.setGravity(Gravity.CENTER);
		closeB.setPadding(dp(18), 0, dp(18), 0);
		closeB.setBackground(pillBg(GHOST));
		closeB.setContentDescription("Tuş takımını kapat");
		closeB.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			close(a);
		});
		head.addView(closeB, new LinearLayout.LayoutParams(-2, dp(44)));
		left.addView(head, new LinearLayout.LayoutParams(-1, -2));

		LinearLayout numRow = new LinearLayout(ctx);
		numRow.setGravity(Gravity.CENTER_VERTICAL);
		number = text(ctx, "", wide ? 38 : 34, true, INK);
		number.setMaxLines(1);
		// uzun numara kesilmesin: yazı sığana dek küçülür
		androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(number, 18, wide ? 38 : 34, 1,
				android.util.TypedValue.COMPLEX_UNIT_SP);
		number.setFontFeatureSettings("tnum");
		number.setHint("Numara");
		number.setHintTextColor(0x66F4F1F6);
		number.setAccessibilityLiveRegion(ACCESSIBILITY_LIVE_REGION_POLITE);
		if (!wide) number.setGravity(Gravity.CENTER_HORIZONTAL);
		numRow.addView(number, new LinearLayout.LayoutParams(0, dp(wide ? 54 : 48), 1f));
		ImageView del = new ImageView(ctx);
		del.setImageResource(R.drawable.yi_backspace);
		del.setImageTintList(ColorStateList.valueOf(INK));
		del.setPadding(dp(14), dp(14), dp(14), dp(14));
		GradientDrawable dg = new GradientDrawable();
		dg.setShape(GradientDrawable.OVAL);
		dg.setColor(GHOST);
		del.setBackground(dg);
		del.setContentDescription("Sil (basılı tut: hepsini sil)");
		del.setClickable(true);
		del.setFocusable(true);
		del.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			if (digits.length() > 0) digits.setLength(digits.length() - 1);
			update();
		});
		del.setOnLongClickListener(v -> {
			YoldaStyle.haptic(v);
			digits.setLength(0);
			update();
			return true;
		});
		LinearLayout.LayoutParams dl = new LinearLayout.LayoutParams(dp(56), dp(56));
		dl.leftMargin = dp(12);
		numRow.addView(del, dl);
		LinearLayout.LayoutParams nl = new LinearLayout.LayoutParams(-1, -2);
		nl.topMargin = dp(wide ? 18 : 12);
		left.addView(numRow, nl);

		who = text(ctx, "", 17, true, MUTED);
		who.setSingleLine(true);
		who.setEllipsize(TextUtils.TruncateAt.END);
		if (!wide) who.setGravity(Gravity.CENTER_HORIZONTAL);
		LinearLayout.LayoutParams wl = new LinearLayout.LayoutParams(-1, -2);
		wl.topMargin = dp(6);
		left.addView(who, wl);

		// ikon + yazı birlikte ortada (ikon kenara yapışmasın)
		LinearLayout callB = new LinearLayout(ctx);
		callB.setGravity(Gravity.CENTER);
		ImageView ci = new ImageView(ctx);
		ci.setImageResource(R.drawable.yi_call);
		ci.setImageTintList(ColorStateList.valueOf(GREEN_INK));
		ci.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
		callB.addView(ci, new LinearLayout.LayoutParams(dp(26), dp(26)));
		TextView ct = text(ctx, "Ara", 22, true, GREEN_INK);
		ct.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
		LinearLayout.LayoutParams ctl = new LinearLayout.LayoutParams(-2, -2);
		ctl.leftMargin = dp(10);
		callB.addView(ct, ctl);
		callB.setBackground(pillBg(GREEN));
		callB.setContentDescription("Numarayı ara");
		callB.setClickable(true);
		callB.setFocusable(true);
		callB.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			dial();
		});
		call = callB;

		// tuşlar
		GridLayout keys = new GridLayout(ctx);
		this.keys = keys;
		keys.setColumnCount(3);
		String[] labels = {"1", "2", "3", "4", "5", "6", "7", "8", "9", "*", "0", "#"};
		int kh = dp(wide ? 60 : 64), gap = dp(5);
		for (String k : labels) {
			TextView b = text(ctx, k, 28, true, INK);
			b.setGravity(Gravity.CENTER);
			GradientDrawable kg = new GradientDrawable();
			kg.setCornerRadius(dp(18));
			kg.setColor(KEY);
			b.setBackground(kg);
			b.setContentDescription(k.equals("0") ? "0 (basılı tut: +)" : k);
			b.setClickable(true);
			b.setFocusable(true);
			char ch = k.charAt(0);
			b.setOnClickListener(v -> {
				YoldaStyle.haptic(v);
				press(ch);
			});
			if (ch == '0') b.setOnLongClickListener(v -> {
				YoldaStyle.haptic(v);
				press('+');
				return true;
			});
			GridLayout.LayoutParams gl = new GridLayout.LayoutParams(GridLayout.spec(GridLayout.UNDEFINED, 1f),
					GridLayout.spec(GridLayout.UNDEFINED, 1f));
			gl.width = 0;
			gl.height = kh;
			gl.setMargins(gap, gap, gap, gap);
			keys.addView(b, gl);
		}

		if (wide) {
			View spacer = new View(ctx);
			left.addView(spacer, new LinearLayout.LayoutParams(-1, 0, 1f));
			left.addView(callB, new LinearLayout.LayoutParams(-1, dp(68)));
			root.addView(left, new LinearLayout.LayoutParams(0, -1, 1f));
			LinearLayout.LayoutParams kl = new LinearLayout.LayoutParams(dp(320), -2);
			kl.leftMargin = dp(28);
			kl.gravity = Gravity.CENTER_VERTICAL;
			root.addView(keys, kl);
		} else {
			root.addView(left, new LinearLayout.LayoutParams(-1, -2));
			View spacer = new View(ctx);
			root.addView(spacer, new LinearLayout.LayoutParams(-1, 0, 1f));
			LinearLayout.LayoutParams kl = new LinearLayout.LayoutParams(-1, -2);
			root.addView(keys, kl);
			LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(-1, dp(64));
			cl.topMargin = dp(14);
			root.addView(callB, cl);
		}
		update();
	}

	/** Dikeyde tuş yüksekliği kalan alana göre: kısa ekranda (araç) 0 ve Ara dışarıda kalmasın. */
	@Override
	protected void onMeasure(int ws, int hs) {
		super.onMeasure(ws, hs);
		if (wide || (MeasureSpec.getMode(hs) == MeasureSpec.UNSPECIFIED)) return;
		int h = MeasureSpec.getSize(hs);
		LinearLayout.LayoutParams clp = (LinearLayout.LayoutParams) call.getLayoutParams();
		int fixed = dp(16 + 20) + left.getMeasuredHeight(), gap = dp(5);
		int callH = dp(64), top = dp(14);
		int kh = (h - fixed - top - callH - 8 * gap) / 4;
		if (kh < dp(56)) { // sıkışık: Ara ve aralık da küçülsün
			callH = dp(52);
			top = dp(8);
			kh = (h - fixed - top - callH - 8 * gap) / 4;
		}
		kh = Math.max(dp(36), Math.min(dp(64), kh));
		boolean changed = (clp.height != callH) || (clp.topMargin != top);
		clp.height = callH;
		clp.topMargin = top;
		for (int i = 0; i < keys.getChildCount(); i++) {
			ViewGroup.LayoutParams lp = keys.getChildAt(i).getLayoutParams();
			if (lp.height != kh) {
				lp.height = kh;
				changed = true;
			}
		}
		if (changed) super.onMeasure(ws, hs);
	}

	private void press(char c) {
		if (digits.length() >= MAX) return;
		if ((c == '+') && (digits.length() > 0)) return; // + yalnız başta
		digits.append(c);
		update();
	}

	private void update() {
		String d = digits.toString();
		number.setText(d.isEmpty() ? "" : group(d));
		String name = null;
		String plain = d.replaceAll("[^0-9]", "");
		if (plain.length() >= 7) {
			try {
				name = YoldaCalls.nameFor(getContext(), d);
			} catch (Throwable ignore) {
			}
		}
		who.setText((name != null) ? name : "");
		who.setVisibility((name != null) ? VISIBLE : GONE); // boşken yer kaplamasın (kısa araç ekranı)
		call.setAlpha(plain.length() >= 3 ? 1f : 0.45f);
	}

	private void dial() {
		String d = digits.toString();
		if (d.replaceAll("[^0-9]", "").length() < 3) {
			YoldaStyle.toast(getContext(), "Önce numarayı tuşla");
			return;
		}
		YoldaLog.add("Tuş takımından arama");
		close(a);
		YoldaCalls.dial(a, d);
	}

	/** Yazarken gruplu: 0532 123 45 67 (0 ile başlayan Türkiye numarası), değilse olduğu gibi. */
	static String group(String d) {
		if (!d.startsWith("0") || !d.matches("[0-9]+")) return d;
		int[] cuts = {4, 7, 9};
		StringBuilder b = new StringBuilder();
		for (int i = 0; i < d.length(); i++) {
			for (int c : cuts) if (i == c) b.append(' ');
			b.append(d.charAt(i));
		}
		return b.toString();
	}

	/** Donanım / araç klavyesi: rakamlar, sil, Enter = Ara, geri = kapat. */
	@Override
	public boolean onKeyDown(int code, KeyEvent e) {
		if ((code >= KeyEvent.KEYCODE_0) && (code <= KeyEvent.KEYCODE_9)) {
			press((char) ('0' + (code - KeyEvent.KEYCODE_0)));
			return true;
		}
		if (code == KeyEvent.KEYCODE_DEL) {
			if (digits.length() > 0) digits.setLength(digits.length() - 1);
			update();
			return true;
		}
		if ((code == KeyEvent.KEYCODE_ENTER) || (code == KeyEvent.KEYCODE_CALL)) {
			dial();
			return true;
		}
		if (code == KeyEvent.KEYCODE_BACK) {
			close(a);
			return true;
		}
		return super.onKeyDown(code, e);
	}

	private GradientDrawable pillBg(int color) {
		GradientDrawable g = new GradientDrawable();
		g.setCornerRadius(dp(999));
		g.setColor(color);
		return g;
	}

	private TextView text(Context ctx, String s, float size, boolean bold, int color) {
		TextView v = new TextView(ctx);
		v.setText(s);
		v.setTextSize(size);
		v.setTextColor(color);
		if (bold) v.setTypeface(Typeface.DEFAULT_BOLD);
		return v;
	}

	int dp(float v) {
		return Math.round(v * getResources().getDisplayMetrics().density);
	}
}
