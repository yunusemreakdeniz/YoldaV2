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
 * Tasarım 15-17: zemin seçili temanın ışıkları, numara buzlu cam panelde, tuşlar cam ve altında harfler.
 */
public final class YoldaDialPad extends FrameLayout {
	private static final int TAG_KEY = 0x7f0b5e43;
	private static final int INK = 0xFFF4F1F6, GREEN = 0xFF4ADE80, GREEN_INK = 0xFF052E16, KEY = 0x1AFFFFFF;
	private static final int MAX = 16;
	private final MainActivityDelegate a;
	private final StringBuilder digits = new StringBuilder();
	private final TextView number, who, initial;
	private final LinearLayout whoRow;
	private final View call;
	private ImageView del;
	/** Sol panel dar (kısa küçük yatay alan): sıkı dolgu, küçük sil, numaranın sonu görünür. */
	private boolean tight;
	private final LinearLayout left;
	private final LinearLayout outer;
	private final GridLayout keys;
	/** Yerleşim: genişte (yatay) solda numara paneli, sağda tuşlar; dar / dikeyde alt alta. Ölçüye göre seçilir. */
	private boolean wide;
	private final LinearLayout root, head, numRow;

	public static void open(MainActivityDelegate a) {
		try {
			View host = a.findViewById(R.id.main_activity);
			if (!(host instanceof ConstraintLayout cl)) return;
			YoldaDialPad v = find(a);
			if (v == null) {
				v = new YoldaDialPad(a);
				v.setTag(TAG_KEY, Boolean.TRUE);
				ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(0, 0);
				int anchor = YoldaStyle.v5(a.getContext()) ? R.id.body_layout : ConstraintLayout.LayoutParams.PARENT_ID;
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

	/** Test: bir rakam tuşunun boyu ve eni (dp). */
	@VisibleForTesting
	public static int[] keySizeDpForTest(MainActivityDelegate a) {
		YoldaDialPad v = find(a);
		if ((v == null) || (v.keys.getChildCount() == 0)) return new int[]{0, 0, 0, 0, 0};
		View k = v.keys.getChildAt(4);
		float dn = v.getResources().getDisplayMetrics().density;
		return new int[]{Math.round(k.getHeight() / dn), Math.round(k.getWidth() / dn), Math.round(v.getWidth() / dn),
				Math.round(v.getHeight() / dn), v.wide ? 1 : 0,
				(inside(v, v.keys.getChildAt(10)) && inside(v, v.call)) ? 1 : 0};
	}

	/** Başlık yazısı (dar kipte kısalır: araçta "NU…" diye kesiliyordu). */
	private TextView cap;
	/** Kapat düğmesi ve yazısı: dar kipte yalnız ✕ (başlığa yer kalsın; ad erişilebilirlikte durur). */
	private LinearLayout closeBtn;
	private TextView closeText;

	private static final int HEAD = 48;
	/** Sol sütunun yanında (araç): kenarlar sütunun camlarıyla aynı çizgide. */
	private boolean grid;
	private int sideDp = 24, topDp = 16, bottomDp = 20;

	/** Dar sol panel kipi; değiştiyse true. */
	private boolean setTight(boolean t) {
		if (t == tight) return false;
		tight = t;
		int pad = dp(t ? 14 : (wide ? 28 : 18));
		left.setPadding(pad, dp(t ? 12 : (wide ? 24 : 12)), pad, dp(t ? 12 : (wide ? 24 : 12)));
		LinearLayout.LayoutParams dl = (LinearLayout.LayoutParams) del.getLayoutParams();
		dl.width = dl.height = dp(t ? 44 : 56);
		dl.leftMargin = dp(t ? 6 : 12);
		del.setPadding(dp(t ? 10 : 14), dp(t ? 10 : 14), dp(t ? 10 : 14), dp(t ? 10 : 14));
		// sığmazsa baş kısmı kısalır: son rakamlar (en son basılan) hep görünür
		if (cap != null) {
			cap.setText(t ? "TUŞLA" : "NUMARA TUŞLA");
			cap.setLetterSpacing(t ? 0.06f : 0.14f);
		}
		closeMode(t);
		// dar araç panelinde "0532 123 45 67" 14 sp'de sığmıyordu ("… 123 45 67"): 11 sp'ye dek küçülür
		androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(number, t ? 11 : 18,
				t ? 30 : (wide ? 42 : 34), 1, android.util.TypedValue.COMPLEX_UNIT_SP);
		number.setEllipsize(t ? TextUtils.TruncateAt.START : null);
		return true;
	}

	private void closeMode(boolean iconOnly) {
		if ((closeBtn == null) || (closeText == null)) return;
		closeText.setVisibility(iconOnly ? GONE : VISIBLE);
		closeBtn.setPadding(dp(iconOnly ? 13 : 16), 0, dp(iconOnly ? 13 : 18), 0);
		closeBtn.setMinimumWidth(dp(48));
	}

	/** Görünüm tuş takımının içinde mi (taşıp kesilmemiş). */
	private static boolean inside(View pad, View c) {
		if ((c == null) || !c.isShown() || (c.getWidth() == 0)) return false;
		int[] p = new int[2], q = new int[2];
		pad.getLocationInWindow(p);
		c.getLocationInWindow(q);
		return (q[0] >= p[0]) && (q[1] >= p[1]) && (q[0] + c.getWidth() <= p[0] + pad.getWidth())
				&& (q[1] + c.getHeight() <= p[1] + pad.getHeight());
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
		// Tasarım 15-17: zemin seçili temanın ışıkları (arama ekranıyla aynı), vurgu temanın rengi; siyah düz zemin yok
		YoldaStyle.Theme th = YoldaStyle.current(ctx);
		int accent = th.accent | 0xFF000000;
		addView(new YoldaTwin(ctx), new LayoutParams(-1, -1)); // zemin uygulamanın manzarası: ayrı levha yok
		// ilk tahmin: tuş takımının kaplayacağı alana göre; asıl karar ölçülünce (onMeasure), ekran dönerse yeniden kurulur
		Configuration cfg = getResources().getConfiguration();
		View area = a.findViewById(YoldaStyle.v5(a.getContext()) ? R.id.body_layout : R.id.main_activity);
		float dn = getResources().getDisplayMetrics().density;
		float aw = ((area != null) && (area.getWidth() > 0)) ? area.getWidth() / dn : cfg.screenWidthDp - (YoldaStyle.v5(a.getContext()) ? 200 : 0);
		float ah = ((area != null) && (area.getHeight() > 0)) ? area.getHeight() / dn : cfg.screenHeightDp;
		boolean wide0 = isWide(aw, ah);

		LinearLayout outer = new LinearLayout(ctx);
		outer.setOrientation(LinearLayout.VERTICAL);
		// sol sütun varken saat camı, sütunun camı ve Merhaba Yolda ile aynı çizgilerde
		grid = a.isYoldaRailVisible() && YoldaStyle.v5(ctx);
		if (grid) {
			sideDp = YoldaStyle.INSET;
			topDp = YoldaStyle.TOP + (YoldaStyle.TITLE_ROW - HEAD) / 2;
			bottomDp = YoldaRail.STRIP_BOTTOM_DP - YoldaStyle.BODY_BOTTOM;
		}
		outer.setPadding(dp(sideDp), dp(topDp), dp(sideDp), dp(bottomDp));
		outer.setClipChildren(false);
		addView(outer, new LayoutParams(-1, -1));

		// başlık: vurgu noktası, "NUMARA TUŞLA" temanın renginde, sağda cam Kapat
		LinearLayout head = new LinearLayout(ctx);
		this.head = head;
		head.setGravity(Gravity.CENTER_VERTICAL);
		View dot = new View(ctx);
		GradientDrawable dotg = new GradientDrawable();
		dotg.setShape(GradientDrawable.OVAL);
		dotg.setColor(accent);
		dot.setBackground(dotg);
		LinearLayout.LayoutParams dotl = new LinearLayout.LayoutParams(dp(8), dp(8));
		dotl.rightMargin = dp(10);
		head.addView(dot, dotl);
		TextView cap = this.cap = text(ctx, "NUMARA TUŞLA", 14, true, accent);
		cap.setLetterSpacing(0.14f);
		cap.setSingleLine(true);
		cap.setEllipsize(TextUtils.TruncateAt.END);
		head.addView(cap, new LinearLayout.LayoutParams(0, -2, 1f));
		LinearLayout closeB = closeBtn = new LinearLayout(ctx);
		closeB.setGravity(Gravity.CENTER);
		closeB.setPadding(dp(16), 0, dp(18), 0);
		ImageView xi = new ImageView(ctx);
		xi.setImageResource(R.drawable.yi_close);
		xi.setImageTintList(ColorStateList.valueOf(INK));
		xi.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
		closeB.addView(xi, new LinearLayout.LayoutParams(dp(18), dp(18)));
		TextView xt = closeText = text(ctx, "Kapat", 15, true, INK);
		xt.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
		LinearLayout.LayoutParams xtl = new LinearLayout.LayoutParams(-2, -2);
		xtl.leftMargin = dp(6);
		closeB.addView(xt, xtl);
		closeB.setBackground(glass(999));
		closeB.setContentDescription("Tuş takımını kapat");
		closeB.setClickable(true);
		closeB.setFocusable(true);
		closeB.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			close(a);
		});
		head.addView(closeB, new LinearLayout.LayoutParams(-2, dp(HEAD)));
		this.outer = outer;
		root = new LinearLayout(ctx);

		// numara paneli (buzlu cam): numara + sil, rehberdeki kişi; genişte altta Ara
		LinearLayout left = new LinearLayout(ctx);
		this.left = left;
		left.setOrientation(LinearLayout.VERTICAL);

		numRow = new LinearLayout(ctx);
		numRow.setGravity(Gravity.CENTER_VERTICAL);
		number = text(ctx, "", 34, true, INK);
		number.setMaxLines(1);
		number.setFontFeatureSettings("tnum");
		number.setHint("Numara");
		number.setHintTextColor(0x80F4F1F6);
		number.setAccessibilityLiveRegion(ACCESSIBILITY_LIVE_REGION_POLITE);
		numRow.addView(number, new LinearLayout.LayoutParams(0, dp(48), 1f));
		ImageView del = new ImageView(ctx);
		this.del = del;
		del.setImageResource(R.drawable.yi_backspace);
		del.setImageTintList(ColorStateList.valueOf(INK));
		del.setPadding(dp(14), dp(14), dp(14), dp(14));
		del.setBackground(glass(999));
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
		left.addView(numRow, new LinearLayout.LayoutParams(-1, -2));

		// rehberdeki kişi: temanın renginde baş harf, "Ad · rehberde"
		whoRow = new LinearLayout(ctx);
		initial = text(ctx, "", 15, true, INK);
		initial.setGravity(Gravity.CENTER);
		GradientDrawable ig = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
				new int[]{YoldaStyle.alpha(accent, 0.55f), YoldaStyle.alpha(accent, 0.15f)});
		ig.setShape(GradientDrawable.OVAL);
		YoldaGlass.paintSoft(initial, ig);
		initial.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
		whoRow.addView(initial, new LinearLayout.LayoutParams(dp(34), dp(34)));
		who = text(ctx, "", 17, true, 0xD9FFFFFF);
		who.setSingleLine(true);
		who.setEllipsize(TextUtils.TruncateAt.END);
		LinearLayout.LayoutParams wtl = new LinearLayout.LayoutParams(-2, -2);
		wtl.leftMargin = dp(10);
		whoRow.addView(who, wtl);
		LinearLayout.LayoutParams wl = new LinearLayout.LayoutParams(-1, -2);
		wl.topMargin = dp(10);
		left.addView(whoRow, wl);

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
		callB.setElevation(dp(6));
		callB.setContentDescription("Numarayı ara");
		callB.setClickable(true);
		callB.setFocusable(true);
		callB.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			dial();
		});
		call = callB;

		// tuşlar: cam, ince kenar; rakamın altında harfler (2 ABC…), 0 altında +
		GridLayout keys = new GridLayout(ctx);
		this.keys = keys;
		keys.setColumnCount(3);
		keys.setClipChildren(false);
		keys.setClipToPadding(false);
		String[] labels = {"1", "2", "3", "4", "5", "6", "7", "8", "9", "*", "0", "#"};
		int kh = dp(64), gap = dp(5);
		for (String k : labels) {
			LinearLayout b = new LinearLayout(ctx);
			b.setOrientation(LinearLayout.VERTICAL);
			b.setGravity(Gravity.CENTER);
			TextView dt = text(ctx, k, 28, true, INK);
			dt.setIncludeFontPadding(false);
			dt.setGravity(Gravity.CENTER);
			b.addView(dt, new LinearLayout.LayoutParams(-2, -2));
			String lt = letters(k.charAt(0));
			if (!lt.isEmpty()) {
				TextView ltv = text(ctx, lt, 11, true, 0x99FFFFFF);
				ltv.setLetterSpacing(0.16f);
				ltv.setIncludeFontPadding(false);
				ltv.setTag("letters");
				LinearLayout.LayoutParams ll = new LinearLayout.LayoutParams(-2, -2);
				ll.topMargin = dp(3);
				b.addView(ltv, ll);
			}
			b.setBackground(glass(20));
			b.setElevation(dp(2));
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
			// satırda ağırlık yok: tuş boyu onMeasure'dan (satırlar boş yeri doldurmak için uzayıp taşmasın)
			GridLayout.LayoutParams gl = new GridLayout.LayoutParams(GridLayout.spec(GridLayout.UNDEFINED),
					GridLayout.spec(GridLayout.UNDEFINED, 1f));
			gl.width = 0;
			gl.height = kh;
			gl.setMargins(gap, gap, gap, gap);
			keys.addView(b, gl);
		}

		arrange(wide0);
		update();
	}

	/**
	 * Yan yana yerleşim: geniş yatay alan ya da kısa yatay alan (araç ekranı; alt alta dizilince 0 ve Ara
	 * ekranın altında kalıyordu).
	 */
	static boolean isWide(float wDp, float hDp) {
		return (wDp > hDp * 1.15f) && ((wDp >= 520) || (hDp < 440));
	}

	/**
	 * Yan yana yerleşimde tuş boyu ve tuş sütununun eni (dp): tuşlar yüksekliği doldurur, sütun sol panele en az
	 * %40 (ve 160 dp) bırakır; dar kalırsa sol panel sıkı kipe geçer.
	 *
	 * @return {tuş boyu, sütun eni}
	 */
	static int[] wideSizes(float wDp, float hDp) {
		float gap = 5;
		float kh = (hDp - 36 - 8 * gap) / 4; // başlık sol sütunda: tuşlar bütün yüksekliği alır
		kh = Math.max(40, Math.min(112, kh));
		float inner = wDp - 48;
		float cap = Math.min(inner * 0.55f, inner - 24 - Math.max(160, inner * 0.4f));
		float colW = Math.min(3 * kh * 1.3f + 6 * gap, Math.max(120, cap));
		return new int[]{Math.round(kh), Math.round(colW)};
	}

	/** Parçaları seçilen yerleşime göre diz (kurulurken ve ölçü yerleşimi değiştirince). */
	private void arrange(boolean w) {
		wide = w;
		Context ctx = getContext();
		for (View v : new View[]{head, left, keys, call, root})
			if (v.getParent() instanceof ViewGroup g) g.removeView(v);
		root.removeAllViews();
		while (left.getChildCount() > 2) left.removeViewAt(2); // numara satırı ve kişi kalır
		outer.removeAllViews();
		left.setBackground(glass(w ? 32 : 24));
		left.setPadding(dp(w ? 28 : 18), dp(w ? 24 : 12), dp(w ? 28 : 14), dp(w ? 24 : 12));
		number.setGravity(Gravity.CENTER_VERTICAL | (w ? Gravity.START : Gravity.CENTER_HORIZONTAL));
		number.getLayoutParams().height = dp(w ? 56 : 48);
		// uzun numara kesilmesin: yazı sığana dek küçülür
		androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(number, 18, w ? 42 : 34, 1,
				android.util.TypedValue.COMPLEX_UNIT_SP);
		whoRow.setGravity(Gravity.CENTER_VERTICAL | (w ? Gravity.START : Gravity.CENTER_HORIZONTAL));
		root.setOrientation(w ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
		if (tight) { // yerleşim değişti: dar kip ölçüde yeniden seçilir
			tight = false;
			LinearLayout.LayoutParams dl = (LinearLayout.LayoutParams) del.getLayoutParams();
			dl.width = dl.height = dp(56);
			dl.leftMargin = dp(12);
			del.setPadding(dp(14), dp(14), dp(14), dp(14));
			number.setEllipsize(null);
			if (cap != null) {
				cap.setText("NUMARA TUŞLA");
				cap.setLetterSpacing(0.14f);
			}
			closeMode(false);
		}
		if (w) { // başlık sol sütunda: tuş sütunu bütün yüksekliği kullanır (araç ekranı kısa)
			left.addView(new View(ctx), new LinearLayout.LayoutParams(-1, 0, 1f));
			left.addView(call, new LinearLayout.LayoutParams(-1, dp(68)));
			LinearLayout leftCol = new LinearLayout(ctx);
			leftCol.setOrientation(LinearLayout.VERTICAL);
			leftCol.addView(head, new LinearLayout.LayoutParams(-1, -2));
			LinearLayout.LayoutParams pl = new LinearLayout.LayoutParams(-1, 0, 1f);
			pl.topMargin = dp(grid ? 12 : 14);
			leftCol.addView(left, pl);
			root.addView(leftCol, new LinearLayout.LayoutParams(0, -1, 1f));
			LinearLayout.LayoutParams kl = new LinearLayout.LayoutParams(dp(330), -2);
			kl.leftMargin = dp(grid ? YoldaStyle.GAP - 5 : 24);
			kl.gravity = Gravity.CENTER_VERTICAL;
			if (grid) kl.topMargin = kl.bottomMargin = kl.rightMargin = -dp(5); // tuşların kendi aralığı kenarda sayılmasın
			root.addView(keys, kl);
			outer.addView(root, new LinearLayout.LayoutParams(-1, 0, 1f));
		} else {
			outer.addView(head, new LinearLayout.LayoutParams(-1, -2));
			root.addView(left, new LinearLayout.LayoutParams(-1, -2));
			root.addView(new View(ctx), new LinearLayout.LayoutParams(-1, 0, 1f));
			LinearLayout.LayoutParams kl = new LinearLayout.LayoutParams(-1, -2);
			kl.topMargin = dp(8);
			root.addView(keys, kl);
			LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(-1, dp(64));
			cl.topMargin = dp(14);
			root.addView(call, cl);
			LinearLayout.LayoutParams rl = new LinearLayout.LayoutParams(-1, 0, 1f);
			rl.topMargin = dp(12);
			outer.addView(root, rl);
		}
	}

	/** Tuşun altındaki harfler (2 ABC … 9 WXYZ, 0 +). */
	static String letters(char k) {
		return switch (k) {
			case '2' -> "ABC";
			case '3' -> "DEF";
			case '4' -> "GHI";
			case '5' -> "JKL";
			case '6' -> "MNO";
			case '7' -> "PQRS";
			case '8' -> "TUV";
			case '9' -> "WXYZ";
			case '0' -> "+";
			default -> "";
		};
	}

	/** Buzlu cam zemin: hafif dolgu, ince açık kenar. */
	private android.graphics.drawable.Drawable glass(int radiusDp) {
		GradientDrawable g = new GradientDrawable();
		g.setCornerRadius(dp(radiusDp));
		g.setColor(YoldaGlass.pick(getContext(), KEY, 0x660A0608)); // manzaranın parlak yerinde rakam okunsun
		g.setStroke(Math.max(1, dp(1)), 0x29FFFFFF);
		return YoldaGlass.wrap(getContext(), g);
	}

	/**
	 * Tuşlar kalan alanı doldurur (sabit küçük tuş yok): genişte tuş sütunu yüksekliği doldurur, en çok alanın
	 * yarısı kadar genişler; dikeyde numara ve Ara dışında kalan yer dört sıraya bölünür. Kısa ekranda (araç)
	 * 0 ve Ara dışarıda kalmaz. Rakam tuşla birlikte büyür.
	 */
	@Override
	protected void onMeasure(int ws, int hs) {
		super.onMeasure(ws, hs);
		if ((MeasureSpec.getMode(hs) == MeasureSpec.UNSPECIFIED) || (MeasureSpec.getMode(ws) == MeasureSpec.UNSPECIFIED)) return;
		int h = MeasureSpec.getSize(hs), w = MeasureSpec.getSize(ws), gap = dp(5);
		float dn0 = getResources().getDisplayMetrics().density;
		boolean want = isWide(w / dn0, h / dn0);
		if (want != wide) { // ekran döndü / alan değişti: yerleşim yeniden
			arrange(want);
			super.onMeasure(ws, hs);
		}
		boolean changed = false;
		int kh;
		if (!wide) changed = setTight(false);
		if (wide) {
			int[] sz = grid ? wideSizes(w / dn0 + 32, h / dn0 + 24) : wideSizes(w / dn0, h / dn0);
			kh = dp(sz[0]);
			int colW = dp(sz[1]);
			changed |= setTight((w / dn0) - 2 * sideDp - (grid ? 0 : 24) - sz[1] < 270); // 243 dp'de numara ve başlık kesiliyordu
			LinearLayout.LayoutParams kl = (LinearLayout.LayoutParams) keys.getLayoutParams();
			if (kl.width != colW) {
				kl.width = colW;
				changed = true;
			}
		} else {
			LinearLayout.LayoutParams clp = (LinearLayout.LayoutParams) call.getLayoutParams();
			int fixed = dp(topDp + bottomDp + HEAD + 12 + 8) + left.getMeasuredHeight();
			int callH = dp(64), top = dp(14);
			kh = (h - fixed - top - callH - 8 * gap) / 4;
			if (kh < dp(56)) { // sıkışık: Ara ve aralık da küçülsün
				callH = dp(52);
				top = dp(8);
				kh = (h - fixed - top - callH - 8 * gap) / 4;
			}
			int byWidth = Math.round(((w - dp(2 * sideDp)) / 3f - 2 * gap) * 0.9f); // dar telefonda kare gibi
			kh = Math.max(dp(36), Math.min(Math.min(dp(96), byWidth), kh));
			changed = (clp.height != callH) || (clp.topMargin != top);
			clp.height = callH;
			clp.topMargin = top;
		}
		float dn = getResources().getDisplayMetrics().density;
		float digitSp = Math.max(24f, Math.min(42f, kh / dn * 0.42f));
		int letters = (kh >= dp(52)) ? VISIBLE : GONE; // kısa tuşta yalnız rakam
		for (int i = 0; i < keys.getChildCount(); i++) {
			View k = keys.getChildAt(i);
			ViewGroup.LayoutParams lp = k.getLayoutParams();
			if (lp.height != kh) {
				lp.height = kh;
				changed = true;
			}
			if ((k instanceof ViewGroup kg) && (kg.getChildAt(0) instanceof TextView dt)
					&& (Math.abs(dt.getTextSize() / dn - digitSp) > 0.5f)) {
				dt.setTextSize(android.util.TypedValue.COMPLEX_UNIT_DIP, digitSp); // tuşa göre: büyük yazı ayarında taşmasın
				changed = true;
			}
			View lt = k.findViewWithTag("letters");
			if ((lt != null) && (lt.getVisibility() != letters)) {
				lt.setVisibility(letters);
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
		who.setText((name != null) ? (name + " · rehberde") : "");
		initial.setText(((name != null) && !name.isEmpty()) ? name.substring(0, 1).toUpperCase(new java.util.Locale("tr")) : "");
		whoRow.setVisibility((name != null) ? VISIBLE : GONE); // boşken yer kaplamasın (kısa araç ekranı)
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

	private android.graphics.drawable.Drawable pillBg(int color) {
		GradientDrawable g = new GradientDrawable();
		g.setCornerRadius(dp(999));
		g.setColor(color);
		return YoldaGlass.wrap(getContext(), g);
	}

	private TextView text(Context ctx, String s, float size, boolean bold, int color) {
		TextView v = YoldaKit.whole(new TextView(ctx));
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
