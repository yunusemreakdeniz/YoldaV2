package me.aap.fermata.ui.view;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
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
 * görünmediği her sayfada çalışma alanının üstünde ince bir şerit. Sayfayı örtmez, içeriği aşağı iter.
 * Solda dönüş oku, mesafe, ne yapılacağı ve varış; radar yakınsa turuncu hap. Dokununca Maps açılır.
 */
public final class YoldaNavStrip extends LinearLayout {
	private static final int TAG = 0x7f0b5e44; // arama ekranı 5e41, 5e42; tuş takımı 5e43
	/** Şerit yüksekliği ve çevresindeki pay (dp). */
	public static final int H_DP = 64, GAP_DP = 8;
	private static final List<WeakReference<MainActivityDelegate>> acts = new ArrayList<>();
	private static final Runnable listener = YoldaNavStrip::syncAll;
	private static boolean listening;

	private final MainActivityDelegate a;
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
		View host = a.findViewById(R.id.main_activity);
		if (!(host instanceof ViewGroup g)) return null;
		for (int i = 0; i < g.getChildCount(); i++)
			if ((g.getChildAt(i) instanceof YoldaNavStrip s) && (s.getTag(TAG) != null)) return s;
		return null;
	}

	private static void show(MainActivityDelegate a) {
		View host = a.findViewById(R.id.main_activity);
		if (!(host instanceof ConstraintLayout cl)) return;
		YoldaNavStrip s = find(a);
		if (s == null) {
			s = new YoldaNavStrip(a);
			s.setTag(TAG, Boolean.TRUE);
			ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(0, s.dp(H_DP));
			lp.startToStart = lp.endToEnd = lp.topToTop = R.id.body_layout;
			s.setElevation(s.dp(20)); // arama şeridi / ekranı (30) üstünde kalır
			cl.addView(s, lp);
			s.setAlpha(0f);
			s.animate().alpha(1f).setDuration(160).start();
			a.setYoldaNavStrip(s.dp(H_DP + 2 * GAP_DP));
		}
		s.place();
		s.render();
	}

	private static void hide(MainActivityDelegate a) {
		YoldaNavStrip s = find(a);
		if (s != null) {
			s.setTag(TAG, null);
			if (s.getParent() instanceof ViewGroup g) g.removeView(s);
		}
		a.setYoldaNavStrip(0);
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

	private YoldaNavStrip(MainActivityDelegate a) {
		super(a.getContext());
		this.a = a;
		Context ctx = getContext();
		YoldaStyle.Theme th = YoldaStyle.current(ctx);
		setOrientation(HORIZONTAL);
		setGravity(Gravity.CENTER_VERTICAL);
		setPadding(dp(8), 0, dp(10), 0);
		GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{
				androidx.core.graphics.ColorUtils.blendARGB(th.base | 0xFF000000, th.accent | 0xFF000000, 0.16f) & 0xF2FFFFFF,
				androidx.core.graphics.ColorUtils.blendARGB(th.base | 0xFF000000, 0xFFFFFFFF, 0.06f) & 0xF2FFFFFF});
		g.setCornerRadius(dp(20));
		g.setStroke(Math.max(1, dp(1)), 0x33FFFFFF);
		setBackground(g);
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
		ab.setCornerRadius(dp(14));
		ab.setColor(YoldaStyle.alpha(th.accent, 0.28f));
		arrow.setBackground(ab);
		arrow.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
		addView(arrow, new LayoutParams(dp(48), dp(48)));
		dist = label(ctx, 24, 0xFFFFFFFF);
		dist.setFontFeatureSettings("tnum");
		LayoutParams dl = new LayoutParams(-2, -2);
		dl.leftMargin = dp(12);
		addView(dist, dl);
		LinearLayout info = new LinearLayout(ctx);
		info.setOrientation(VERTICAL);
		info.setPadding(dp(12), 0, dp(8), 0);
		street = label(ctx, 17, 0xFFFFFFFF);
		sub = label(ctx, 13, 0xCCFFFFFF);
		sub.setFontFeatureSettings("tnum");
		info.addView(street);
		info.addView(sub);
		addView(info, new LayoutParams(0, -2, 1f));
		radar = label(ctx, 14, 0xFF431407);
		radar.setPadding(dp(12), 0, dp(12), 0);
		radar.setGravity(Gravity.CENTER);
		GradientDrawable rb = new GradientDrawable();
		rb.setCornerRadius(dp(999));
		rb.setColor(0xFFFDBA74);
		radar.setBackground(rb);
		addView(radar, new LayoutParams(-2, dp(36)));
	}

	/** Şerit sayfanın üst payının içinde (sayfa kendi payını alıyorsa onun altında). */
	private void place() {
		if (!(getLayoutParams() instanceof ConstraintLayout.LayoutParams lp)) return;
		int top = a.yoldaBodyBaseTop() + dp(GAP_DP);
		View body = a.findViewById(R.id.body_layout);
		int left = ((body != null) ? body.getPaddingLeft() : 0) + dp(GAP_DP);
		if ((lp.topMargin != top) || (lp.leftMargin != left) || (lp.rightMargin != dp(GAP_DP))) {
			lp.topMargin = top;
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
			street.setText(g.street().isEmpty() ? "Yol tarifi" : g.street());
			sub.setText((g.eta() != null) ? g.eta() : "Google Maps · dokun, aç");
			setContentDescription("Yol tarifi: " + g.dist() + " sonra " + street.getText() + ". Dokun, haritayı aç");
		} else if (ar != null) {
			arrow.setImageResource(R.drawable.yi_check);
			arrow.setImageTintList(ColorStateList.valueOf(0xFFFFFFFF));
			dist.setVisibility(GONE);
			street.setText((ar.where() != null) ? ("Vardınız · " + ar.where()) : "Hedefe vardınız");
			sub.setText(((ar.tookMs() >= 60_000) ? (me.aap.fermata.ui.fragment.YoldaCardStats.elapsed(ar.tookMs()) + " sürdü · ") : "")
					+ "dokun, kapat");
			setContentDescription(street.getText() + ". Dokun, kapat");
		}
		YoldaRadarCore.Ahead ah = YoldaRadar.ahead;
		if ((g != null) && (ah != null) && (ah.meters() <= 1500)) {
			radar.setText("Radar " + YoldaDriveCore.distText(ah.meters()));
			radar.setVisibility(VISIBLE);
		} else radar.setVisibility(GONE);
	}

	private TextView label(Context ctx, float size, int color) {
		TextView t = new TextView(ctx);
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
