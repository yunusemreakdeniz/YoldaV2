package me.aap.fermata.ui.view;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

import me.aap.fermata.R;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.fragment.YoldaDeckFragment;
import me.aap.fermata.ui.fragment.YoldaDriveCore;
import me.aap.fermata.ui.fragment.YoldaMapsNav;
import me.aap.fermata.ui.fragment.YoldaRadar;
import me.aap.fermata.ui.fragment.YoldaRadarCore;

/**
 * Yol şeridi (tasarım 3: "Başka sayfadayken"): Maps arka planda yol tarif ederken Navigasyon kartının
 * görünmediği her sayfada bir şerit. Üç yer:
 * <ul>
 * <li>Sayfanın başlık yuvası varsa ({@link #titleSlot}, ör. Pano / Izgara) başlığın yerinde; içerik itilmez
 * (araç fotoğrafı, 13 Ara: üstte ayrı şerit 384 dp'lik ekranda kartları eziyordu).</li>
 * <li>Bekleme saati açıkken altta, saatin yazılarının yerinde (saatin kadranını örtmez).</li>
 * <li>Başka sayfada çalışma alanının üstünde; içeriği aşağı iter.</li>
 * </ul>
 * Solda dönüş oku, mesafe, ne yapılacağı ve varış; radar yakınsa turuncu hap. Dokununca Maps açılır.
 */
public final class YoldaNavStrip extends LinearLayout {
	private static final int TAG = 0x7f0b5e44; // arama ekranı 5e41, 5e42; tuş takımı 5e43
	/** Başlık yuvası işareti. */
	private static final int SLOT = 0x7f0b5e45;
	/** Şerit yüksekliği ve çevresindeki pay (dp). */
	public static final int H_DP = 64, GAP_DP = 8;
	private static final List<WeakReference<MainActivityDelegate>> acts = new ArrayList<>();
	private static final Runnable listener = YoldaNavStrip::syncAll;
	private static boolean listening;

	private final MainActivityDelegate a;
	/** Başlık yuvasında (küçük boy, kendi payı yok). */
	private final boolean inSlot;
	/** Sol sütun varken: saat kapsülüyle aynı çizgide ve aynı boyda. */
	private final boolean slim;
	/** Küçük yazılar ve ok (yuvada ya da saat boyunda). */
	private final boolean small;
	/** Bekleme saati açıkken altta. */
	private boolean atBottom;
	private final ImageView arrow;
	private final TextView dist, street, sub, radar;

	/** Etkinlik açılınca bir kez: yönlendirme değişince şerit kendiliğinden gelir / gider. */
	public static void install(MainActivityDelegate a) {
		synchronized (acts) {
			acts.removeIf(r -> (r.get() == null) || (r.get() == a));
			acts.add(new WeakReference<>(a));
		}
		if (!listening) {
			listening = true;
			YoldaMapsNav.addListener(listener);
			YoldaRadar.addListener(listener); // radar hapı
		}
		sync(a);
	}

	public static void uninstall(MainActivityDelegate a) {
		synchronized (acts) {
			acts.removeIf(r -> (r.get() == null) || (r.get() == a));
		}
		hide(a);
	}

	private static void syncAll() {
		List<MainActivityDelegate> l = new ArrayList<>();
		synchronized (acts) {
			acts.removeIf(r -> r.get() == null);
			for (WeakReference<MainActivityDelegate> r : acts) l.add(r.get());
		}
		for (MainActivityDelegate a : l) {
			try {
				sync(a);
			} catch (Throwable ex) {
				me.aap.fermata.ui.fragment.YoldaLog.add("Yol şeridi: " + ex.getClass().getSimpleName());
			}
		}
	}

	/** Şerit gerekli mi: yönlendirme / varış var, video tam ekran değil, sayfada Navigasyon kartı görünmüyor. */
	public static boolean wanted(MainActivityDelegate a) {
		if (!YoldaMapsNav.active() || a.isVideoMode()) return false;
		// Haritalar'dan gelen tarif de Yolda haritasında büyük kartta yazıyor: iki kez yazılmaz
		if (me.aap.fermata.ui.fragment.NavFragment.tellsMaps(a)) return false;
		// kendi yol tarifi haritanın üstünde zaten büyük yazıyor
		if (me.aap.fermata.ui.fragment.YoldaGuide.active() && (a.getActiveFragmentId() == R.id.yolda_nav_fragment)) return false;
		return !((a.getActiveFragmentId() == R.id.home_fragment)
				&& (a.getActiveFragment() instanceof YoldaDeckFragment d) && d.showsNavCard());
	}

	public static void sync(MainActivityDelegate a) {
		if (wanted(a)) show(a);
		else hide(a);
	}

	public static boolean isShown(MainActivityDelegate a) {
		return find(a) != null;
	}

	@Nullable
	private static YoldaNavStrip find(MainActivityDelegate a) {
		YoldaNavStrip s = overlay(a);
		if (s != null) return s;
		FrameLayout slot = findSlot(a);
		return (slot != null) ? inSlot(slot) : null;
	}

	/** Çalışma alanının üstündeki (ya da saat açıkken alttaki) şerit; yuvadaki sayılmaz. */
	@Nullable
	private static YoldaNavStrip overlay(MainActivityDelegate a) {
		View host = a.findViewById(R.id.main_activity);
		if (!(host instanceof ViewGroup g)) return null;
		for (int i = 0; i < g.getChildCount(); i++)
			if ((g.getChildAt(i) instanceof YoldaNavStrip s) && (s.getTag(TAG) != null)) return s;
		return null;
	}

	@Nullable
	private static YoldaNavStrip inSlot(FrameLayout slot) {
		for (int i = 0; i < slot.getChildCount(); i++)
			if ((slot.getChildAt(i) instanceof YoldaNavStrip s) && (s.getTag(TAG) != null)) return s;
		return null;
	}

	/** Etkin sayfadaki görünür başlık yuvası (yoksa null). */
	@Nullable
	private static FrameLayout findSlot(MainActivityDelegate a) {
		androidx.fragment.app.Fragment f = a.getActiveFragment();
		View root = (f != null) ? f.getView() : null;
		return (root != null) ? findSlot(root) : null;
	}

	@Nullable
	private static FrameLayout findSlot(View v) {
		if (v.getVisibility() != VISIBLE) return null;
		if ((v instanceof FrameLayout f) && (v.getTag(SLOT) != null)) return v.isAttachedToWindow() ? f : null;
		if (!(v instanceof ViewGroup g)) return null;
		for (int i = 0; i < g.getChildCount(); i++) {
			FrameLayout r = findSlot(g.getChildAt(i));
			if (r != null) return r;
		}
		return null;
	}

	/**
	 * Sayfa başlığını şerit yuvasına sarar: yol tarifi varken şerit başlığın yerine geçer (başlık gizlenir,
	 * içerik aşağı itilmez); tarif bitince başlık geri gelir. Yuva ekrana gelince şerit kendiliğinden yerleşir.
	 */
	public static FrameLayout titleSlot(MainActivityDelegate a, View title) {
		FrameLayout f = new FrameLayout(title.getContext());
		f.setTag(SLOT, Boolean.TRUE);
		f.addView(title, new FrameLayout.LayoutParams(-1, -2, Gravity.CENTER_VERTICAL));
		f.addOnAttachStateChangeListener(new OnAttachStateChangeListener() {
			@Override
			public void onViewAttachedToWindow(View v) {
				v.post(() -> {
					if (v.isAttachedToWindow()) sync(a);
				});
			}

			@Override
			public void onViewDetachedFromWindow(View v) {
			}
		});
		return f;
	}

	private static void titleVisible(FrameLayout slot, boolean on) {
		for (int i = 0; i < slot.getChildCount(); i++) {
			View c = slot.getChildAt(i);
			if (!(c instanceof YoldaNavStrip)) c.setVisibility(on ? VISIBLE : INVISIBLE);
		}
	}

	private static boolean clockShowing(MainActivityDelegate a) {
		return YoldaIdleClock.isShowing(a.findViewById(R.id.main_activity));
	}

	/** Sol sütun yanında mı: şerit saatin çizgisinde, altındaki sayfa sütunun ortadaki camıyla birlikte başlar. */
	private static boolean beside(MainActivityDelegate a) {
		return YoldaStyle.v5Wanted(a.getContext()) && (a.getYoldaRail() != null) && (a.getYoldaRail().getVisibility() == VISIBLE);
	}

	private static void show(MainActivityDelegate a) {
		View host = a.findViewById(R.id.main_activity);
		if (!(host instanceof ConstraintLayout cl)) return;
		boolean clock = clockShowing(a);
		FrameLayout slot = clock ? null : findSlot(a);
		YoldaNavStrip s = (slot != null) ? inSlot(slot) : overlay(a);
		// yer değişti (saat açıldı / kapandı, yuvalı sayfaya geçildi): eskisi kalkar
		if (slot != null) remove(overlay(a));
		else {
			FrameLayout old = findSlot(a);
			if (old != null) remove(inSlot(old));
		}
		boolean slim = (slot == null) && !clock && beside(a);
		if ((s != null) && (s.slim != slim)) { // sütun gizlendi / geldi, saat açıldı / kapandı: öteki boyda kurulur
			remove(s);
			s = null;
		}
		if (s == null) {
			s = new YoldaNavStrip(a, slot != null, slim);
			s.setTag(TAG, Boolean.TRUE);
			if (slot != null) {
				slot.addView(s, new FrameLayout.LayoutParams(-1, -1));
				titleVisible(slot, false);
			} else {
				ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(0, s.dp(slim ? YoldaRail.CLOCK_DP : H_DP));
				lp.startToStart = lp.endToEnd = lp.topToTop = R.id.body_layout;
				s.setElevation(s.dp(20)); // arama şeridi / ekranı (30) ve bekleme saati (12) üstünde kalır
				cl.addView(s, lp);
			}
			s.setAlpha(0f);
			s.animate().alpha(1f).setDuration(160).start();
		}
		// yuvada ya da saatin altında: sayfa payı yok (saat açıkken gövde zaten gizli, payı değiştirmeye gerek yok)
		if (slot != null) a.setYoldaNavStrip(0);
		else if (!clock) a.setYoldaNavStrip(s.dp(slim ? (YoldaStyle.TITLE_ROW + YoldaStyle.GAP) : (H_DP + 2 * GAP_DP)));
		s.atBottom = clock;
		s.place();
		s.render();
	}

	private static void remove(@Nullable YoldaNavStrip s) {
		if (s == null) return;
		s.setTag(TAG, null);
		if (s.getParent() instanceof FrameLayout f && (f.getTag(SLOT) != null)) {
			f.removeView(s);
			titleVisible(f, true);
		} else if (s.getParent() instanceof ViewGroup g) g.removeView(s);
	}

	private static void hide(MainActivityDelegate a) {
		remove(overlay(a));
		FrameLayout slot = findSlot(a);
		if (slot != null) remove(inSlot(slot));
		a.setYoldaNavStrip(0);
	}

	/** Bekleme saati: şerit altta mı (saat yazılarını ona göre bırakır). */
	public static boolean atBottom(MainActivityDelegate a) {
		YoldaNavStrip s = overlay(a);
		return (s != null) && s.atBottom;
	}

	/** Test: şerit başlık yuvasında mı. */
	public static boolean inTitleForTest(MainActivityDelegate a) {
		YoldaNavStrip s = find(a);
		return (s != null) && s.inSlot;
	}

	/** Test: şeride dokun. */
	public static boolean tapForTest(MainActivityDelegate a) {
		YoldaNavStrip s = find(a);
		if (s == null) return false;
		s.performClick();
		return true;
	}

	/** Test: şeritteki yazılar. */
	@Nullable
	public static String textForTest(MainActivityDelegate a) {
		YoldaNavStrip s = find(a);
		return (s == null) ? null : (s.dist.getText() + " | " + s.street.getText() + " | " + s.sub.getText());
	}

	private YoldaNavStrip(MainActivityDelegate a, boolean inSlot, boolean slim) {
		super(a.getContext());
		this.a = a;
		this.inSlot = inSlot;
		this.slim = slim;
		small = inSlot || slim;
		int big = inSlot ? 40 : slim ? 38 : 48; // yuvada (52 dp'lik başlık satırı) ve saat boyunda küçük
		Context ctx = getContext();
		YoldaStyle.Theme th = YoldaStyle.current(ctx);
		setOrientation(HORIZONTAL);
		setGravity(Gravity.CENTER_VERTICAL);
		setPadding(dp(8), 0, dp(10), 0);
		GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{
				androidx.core.graphics.ColorUtils.blendARGB(th.base | 0xFF000000, th.accent | 0xFF000000, 0.22f) & 0xC4FFFFFF,
				androidx.core.graphics.ColorUtils.blendARGB(th.base | 0xFF000000, 0xFFFFFFFF, 0.08f) & 0x9CFFFFFF});
		g.setCornerRadius(dp(999)); // yanındaki üst kapsül gibi tam yuvarlak cam
		g.setStroke(Math.max(1, dp(1)), 0x33FFFFFF);
		YoldaGlass.paint(this, g);
		setClickable(true);
		setFocusable(true);
		setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			if (YoldaMapsNav.guide() != null) YoldaMapsNav.openMaps(a);
			else YoldaMapsNav.dismissArrival(); // varış şeridi: dokununca kalkar
		});
		arrow = new ImageView(ctx);
		arrow.setScaleType(ImageView.ScaleType.FIT_CENTER);
		int ap = dp(8);
		arrow.setPadding(ap, ap, ap, ap);
		GradientDrawable ab = new GradientDrawable();
		ab.setCornerRadius(dp(999));
		ab.setColor(YoldaStyle.alpha(th.accent, 0.28f));
		YoldaGlass.paintSoft(arrow, ab);
		arrow.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
		addView(arrow, new LayoutParams(dp(big), dp(big)));
		dist = label(ctx, small ? 21 : 24, 0xFFFFFFFF);
		dist.setFontFeatureSettings("tnum");
		LayoutParams dl = new LayoutParams(-2, -2);
		dl.leftMargin = dp(12);
		addView(dist, dl);
		LinearLayout info = new LinearLayout(ctx);
		info.setOrientation(VERTICAL);
		info.setPadding(dp(12), 0, dp(8), 0);
		street = label(ctx, small ? 15 : 17, 0xFFFFFFFF);
		sub = label(ctx, small ? 12 : 13, 0xCCFFFFFF);
		sub.setFontFeatureSettings("tnum");
		info.addView(street);
		info.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
			if ((r - l) != (or - ol)) post(this::fitStreet);
		});
		info.addView(sub);
		addView(info, new LayoutParams(0, -2, 1f));
		radar = label(ctx, 14, 0xFF431407);
		radar.setPadding(dp(12), 0, dp(12), 0);
		radar.setGravity(Gravity.CENTER);
		GradientDrawable rb = new GradientDrawable();
		rb.setCornerRadius(dp(999));
		rb.setColor(0xFFFDBA74);
		radar.setBackground(rb);
		addView(radar, new LayoutParams(-2, dp(small ? 32 : 36)));
		if (small) setPadding(dp(5), 0, dp(10), 0);
	}

	/** Şerit sayfanın üst payının içinde (sayfa kendi payını alıyorsa onun altında). */
	private void place() {
		if (!(getLayoutParams() instanceof ConstraintLayout.LayoutParams lp)) return;
		View body = a.findViewById(R.id.body_layout);
		int left = ((body != null) ? body.getPaddingLeft() : 0) + dp(GAP_DP);
		int top = atBottom ? 0 : (a.yoldaBodyBaseTop() + dp(slim ? (YoldaStyle.TOP + (YoldaStyle.TITLE_ROW - YoldaRail.CLOCK_DP) / 2) : GAP_DP));
		int bottom = atBottom ? dp(GAP_DP) : 0;
		int tt = atBottom ? ConstraintLayout.LayoutParams.UNSET : R.id.body_layout;
		int bb = atBottom ? R.id.body_layout : ConstraintLayout.LayoutParams.UNSET;
		if ((lp.topMargin != top) || (lp.bottomMargin != bottom) || (lp.leftMargin != left) || (lp.rightMargin != dp(GAP_DP))
				|| (lp.topToTop != tt) || (lp.bottomToBottom != bb)) {
			lp.topToTop = tt;
			lp.bottomToBottom = bb;
			lp.topMargin = top;
			lp.bottomMargin = bottom;
			lp.leftMargin = left;
			lp.rightMargin = dp(GAP_DP);
			setLayoutParams(lp);
		}
	}

	private void render() {
		YoldaMapsNav.Guide g = YoldaMapsNav.guide();
		YoldaMapsNav.Arrival ar = (g == null) ? YoldaMapsNav.arrival() : null;
		if (g != null) {
			if (g.arrow() != null) {
				arrow.setImageBitmap(g.arrow());
				arrow.setImageTintList(null);
			} else {
				int t = YoldaMapsNav.turnOf(g.street());
				arrow.setImageResource((t > 0) ? R.drawable.yi_right : (t < 0) ? R.drawable.yi_left : R.drawable.yi_up);
				arrow.setImageTintList(ColorStateList.valueOf(0xFFFFFFFF));
			}
			String[] dp = YoldaMapsNav.distParts(g.dist());
			android.text.SpannableStringBuilder sb = new android.text.SpannableStringBuilder(dp[0]);
			if (!dp[1].isEmpty()) {
				int st = sb.length();
				sb.append(' ').append(dp[1]);
				sb.setSpan(new android.text.style.RelativeSizeSpan(0.6f), st, sb.length(), 0);
				sb.setSpan(new android.text.style.ForegroundColorSpan(0xCCFFFFFF), st, sb.length(), 0);
			}
			dist.setText(sb);
			dist.setVisibility(VISIBLE);
			way = g.street().isEmpty() ? "Yol tarifi" : g.street();
			street.setText(way);
			eta = (g.eta() != null) ? g.eta() : "dokun, haritayı aç";
			sub.setText(eta);
			setContentDescription("Yol tarifi: " + g.dist() + " sonra " + way + ". Dokun, haritayı aç");
		} else if (ar != null) {
			arrow.setImageResource(R.drawable.yi_check);
			arrow.setImageTintList(ColorStateList.valueOf(0xFFFFFFFF));
			dist.setVisibility(GONE);
			way = eta = null;
			street.setText((ar.where() != null) ? ("Vardın · " + ar.where()) : "Hedefe vardın");
			sub.setText(((ar.tookMs() >= 60_000) ? (me.aap.fermata.ui.fragment.YoldaCardStats.elapsed(ar.tookMs()) + " sürdü · ") : "")
					+ "dokun, kapat");
			setContentDescription(street.getText() + ". Dokun, kapat");
		}
		YoldaRadarCore.Ahead ah = YoldaRadar.ahead;
		if ((g != null) && (ah != null) && (ah.meters() <= 1500)) {
			radar.setText("Radar " + YoldaDriveCore.distText(ah.meters()));
			radar.setVisibility(VISIBLE);
		} else radar.setVisibility(GONE);
		fitStreet();
	}

	/** Tarifin ve varış satırının tam hali (dar yerde kısası yazılır). */
	private String way, eta;

	/** Sığan en uzun hali; dar şeritte "varış 20…" kesilmesin. */
	static String fitEta(String s, java.util.function.Predicate<String> fits) {
		if (fits.test(s)) return s;
		String t = s.replace("varış ", "");
		if (fits.test(t)) return t;
		String[] p = t.split(" · ");
		if (p.length > 2) {
			t = p[0] + " · " + p[p.length - 1];
			if (fits.test(t)) return t;
		}
		return p[p.length - 1];
	}

	/** Tarif tek satıra sığmıyorsa iki satır ("Atatürk Caddesi'ne sa…" diye kesiliyor, dönüş yönü okunmuyordu). */
	private void fitStreet() {
		View info = (View) street.getParent();
		int w = info.getWidth() - info.getPaddingLeft() - info.getPaddingRight();
		if (w <= 0) return; // ölçülünce yeniden bakılır
		float px = getResources().getDisplayMetrics().scaledDensity;
		float one = small ? 15 : 17;
		android.text.TextPaint p = new android.text.TextPaint(street.getPaint());
		if (eta != null) {
			String s = fitEta(eta, x -> sub.getPaint().measureText(x) <= w);
			if (!s.contentEquals(sub.getText())) sub.setText(s);
		}
		if (way != null) { // iki satıra da sığmayan tarifte yalnız yolun adı: yönü ok gösteriyor
			p.setTextSize((small ? 13 : 15) * px);
			int i = way.indexOf(" · ");
			String s = ((i > 0) && (p.measureText(way) > w * 1.6f)) ? way.substring(i + 3) : way;
			if (!s.contentEquals(street.getText())) street.setText(s);
		}
		p.setTextSize(one * px);
		boolean two = p.measureText(street.getText().toString()) > w;
		if (two == (street.getMaxLines() == 2)) return;
		street.setSingleLine(!two);
		street.setMaxLines(two ? 2 : 1);
		street.setEllipsize(TextUtils.TruncateAt.END);
		street.setTextSize(two ? (small ? 13 : 15) : one);
	}

	/** Test: tarif kesik mi. */
	public static boolean streetCutForTest(MainActivityDelegate a) {
		YoldaNavStrip s = find(a);
		if ((s == null) || (s.street.getLayout() == null)) return false;
		android.text.Layout l = s.street.getLayout();
		for (int i = 0; i < l.getLineCount(); i++) if (l.getEllipsisCount(i) > 0) return true;
		return (l.getHeight() > s.street.getHeight()) || (((View) s.street.getParent()).getHeight() > s.getHeight());
	}

	private TextView label(Context ctx, float size, int color) {
		TextView t = YoldaKit.whole(new TextView(ctx));
		t.setTextSize(size);
		t.setTextColor(color);
		t.setTypeface(Typeface.DEFAULT_BOLD);
		t.setSingleLine(true);
		t.setEllipsize(TextUtils.TruncateAt.END);
		t.setIncludeFontPadding(false);
		return t;
	}

	int dp(int v) {
		return Math.round(v * getResources().getDisplayMetrics().density);
	}
}
