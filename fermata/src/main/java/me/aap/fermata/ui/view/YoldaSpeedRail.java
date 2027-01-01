package me.aap.fermata.ui.view;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import me.aap.fermata.R;
import me.aap.fermata.ui.fragment.YoldaRadar;
import me.aap.fermata.ui.fragment.YoldaRadarCore;

/**
 * Sol kenar: hız sınırı levhası (kırmızı çember), anlık hız ve öndeki radarın uzaklığı. Yalnız radar
 * uyarıları açıkken ve konum tazeyken görünür; dokununca Radar ekranı açılır.
 */
@SuppressLint("ViewConstructor")
public class YoldaSpeedRail extends LinearLayout {
	private final TextView sign;
	private final TextView speed;
	private final LinearLayout radar;
	private final TextView radarText;
	private final Runnable listener = this::update;
	private boolean allowed = true;

	public YoldaSpeedRail(Context ctx) {
		super(ctx);
		setOrientation(VERTICAL);
		setGravity(Gravity.CENTER_HORIZONTAL);
		int p = dp(6);
		setPadding(p, dp(8), p, dp(8));
		setContentDescription("Hız ve radar");
		setClickable(true);
		setElevation(dp(12));

		sign = YoldaKit.whole(new TextView(ctx));
		YoldaSign.on(sign);
		addView(sign, new LayoutParams(dp(46), dp(46)));

		speed = YoldaKit.whole(new TextView(ctx));
		speed.setGravity(Gravity.CENTER);
		speed.setTypeface(Typeface.DEFAULT_BOLD);
		speed.setIncludeFontPadding(false);
		speed.setTextColor(0xFFFFFFFF);
		LayoutParams slp = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
		slp.topMargin = dp(8);
		addView(speed, slp);

		radar = new LinearLayout(ctx);
		radar.setOrientation(VERTICAL);
		radar.setGravity(Gravity.CENTER);
		radar.setPadding(dp(4), dp(6), dp(4), dp(6));
		GradientDrawable rd = new GradientDrawable();
		rd.setCornerRadius(dp(14));
		rd.setColor(0xFFF97316);
		radar.setBackground(rd);
		ImageView ic = new ImageView(ctx);
		ic.setImageResource(R.drawable.yi_radar);
		ic.setImageTintList(ColorStateList.valueOf(0xFFFFFFFF));
		radar.addView(ic, new LayoutParams(dp(22), dp(22)));
		radarText = YoldaKit.whole(new TextView(ctx));
		radarText.setTextColor(0xFFFFFFFF);
		radarText.setTypeface(Typeface.DEFAULT_BOLD);
		radarText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
		radarText.setIncludeFontPadding(false);
		radarText.setGravity(Gravity.CENTER);
		radar.addView(radarText, new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));
		LayoutParams rlp = new LayoutParams(dp(48), LayoutParams.WRAP_CONTENT);
		rlp.topMargin = dp(8);
		addView(radar, rlp);
		avgText = badge(ctx, 0xFF2563EB);
		zoneText = badge(ctx, 0xFFEAB308);
		zoneText.setTextColor(0xFF111111);
		setVisibility(GONE);
	}

	private final TextView avgText;
	private final TextView zoneText;

	private TextView badge(Context ctx, int color) {
		TextView v = YoldaKit.whole(new TextView(ctx));
		v.setGravity(Gravity.CENTER);
		v.setTypeface(Typeface.DEFAULT_BOLD);
		v.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
		v.setTextColor(0xFFFFFFFF);
		v.setPadding(dp(2), dp(5), dp(2), dp(5));
		GradientDrawable g = new GradientDrawable();
		g.setCornerRadius(dp(12));
		g.setColor(color);
		v.setBackground(g);
		v.setVisibility(GONE);
		LayoutParams lp = new LayoutParams(dp(48), LayoutParams.WRAP_CONTENT);
		lp.topMargin = dp(8);
		addView(v, lp);
		return v;
	}

	@Override
	protected void onAttachedToWindow() {
		super.onAttachedToWindow();
		YoldaRadar.addListener(listener);
		update();
	}

	@Override
	protected void onDetachedFromWindow() {
		YoldaRadar.removeListener(listener);
		if (overAnim != null) {
			overAnim.cancel();
			overAnim = null;
		}
		super.onDetachedFromWindow();
	}

	/**
	 * Yatay kip: dikey ana sayfada altta geniş Merhaba Yolda çubuğunun sağında (yüzen kabuk yok). Levha, hız ve radar
	 * yan yana; zemin yok, yükseklik çubuğa sığar.
	 */
	public void setHorizontal() {
		setOrientation(HORIZONTAL);
		setGravity(Gravity.CENTER_VERTICAL);
		setPadding(0, 0, 0, 0);
		setElevation(0);
		radar.setOrientation(HORIZONTAL);
		radar.setPadding(dp(8), dp(2), dp(10), dp(2));
		((LayoutParams) radarText.getLayoutParams()).leftMargin = dp(5);
		for (int i = 0; i < getChildCount(); i++) {
			android.view.View c = getChildAt(i);
			LayoutParams l = (LayoutParams) c.getLayoutParams();
			LayoutParams n = (c == sign) ? new LayoutParams(dp(38), dp(38)) : new LayoutParams(LayoutParams.WRAP_CONTENT,
					(c == speed) ? LayoutParams.WRAP_CONTENT : dp(38));
			if (i > 0) n.leftMargin = dp(8);
			if (c != speed) c.setMinimumWidth(dp(38));
			c.setLayoutParams(n);
		}
		horizontal = true;
		update();
	}

	private boolean horizontal;
	private boolean video;

	/**
	 * Video (tam ekran / YouTube) oynarken: gösterge yalnız önemli anda görünür — radar 1 km içinde, hız
	 * aşımı, okul / hastane bölgesi, ortalama hız koridoru. Düz hız göstergesi videoyu kapatmasın.
	 */
	public void setVideo(boolean video) {
		if (this.video == video) return;
		this.video = video;
		update();
	}

	public boolean isVideo() {
		return video;
	}

	private boolean pin;

	/** Deste (yığın) ana ekranında levha hep görünür (sabit); başka ekranlarda yalnız bilgi varken. */
	public void setPinned(boolean pin) {
		if (this.pin == pin) return;
		this.pin = pin;
		update();
	}

	/** Küçük pencere, oynatıcı ekranı gibi durumlarda gizli kalsın. */
	public void setAllowed(boolean allowed) {
		if (this.allowed == allowed) return;
		this.allowed = allowed;
		update();
	}

	public void update() {
		Context ctx = getContext();
		YoldaStyle.Theme t = YoldaStyle.current(ctx);
		setBackground(null); // cam: sol alttaki ortak kapsül (YoldaDock)
		boolean on = allowed && YoldaRadar.isEnabled(ctx) && YoldaRadar.hasFix();
		// Video dışında hız levhası hep yerinde (sabit): sınır bilinmiyorsa / konum yoksa soluk "—"
		boolean pinned = pin && allowed && !video && YoldaRadar.isEnabled(ctx);
		YoldaRadarCore.Ahead a = YoldaRadar.ahead;
		int lim = YoldaRadar.limit;
		int sp = YoldaRadar.speed;
		boolean avgOn = YoldaRadar.avg.isActive() && YoldaRadar.feature(ctx, "avg");
		me.aap.fermata.ui.fragment.YoldaDriveCore.Place z = YoldaRadar.zone;
		boolean show = pinned || (on && ((lim > 0) || (sp >= 3) || (a != null) || avgOn || (z != null)));
		if (video) {
			boolean overV = YoldaRadarCore.overSpeed(sp, lim) && !YoldaRadar.limitEstimated;
			show = show && (((a != null) && (a.meters() <= 1000)) || overV || avgOn || (z != null));
		}
		if (show) {
			int av = YoldaRadar.avg.average();
			if (avgOn) {
				avgText.setVisibility(VISIBLE);
				setIf(avgText, "ORT\n" + ((av > 0) ? av : "…"));
				int al = (YoldaRadar.avg.limit() > 0) ? YoldaRadar.avg.limit() : lim;
				((GradientDrawable) avgText.getBackground()).setColor(((av > 0) && YoldaRadarCore.overSpeed(av, al))
						? 0xFFDC2626 : 0xFF2563EB);
			} else {
				avgText.setVisibility(GONE);
			}
			if (z != null) {
				zoneText.setVisibility(VISIBLE);
				setIf(zoneText, (z.kind() == 's') ? "OKUL" : "HAST.");
			} else {
				zoneText.setVisibility(GONE);
			}
		}
		if (!show) {
			if (overAnim != null) {
				overAnim.cancel();
				overAnim = null;
			}
			if (getVisibility() != GONE) setVisibility(GONE);
			alertColor = 0;
			if (onChange != null) onChange.run();
			return;
		}
		if (lim > 0) {
			sign.setVisibility(VISIBLE);
			setIf(sign, String.valueOf(lim));
			YoldaSign.fit(sign);
			if (overAnim == null) sign.setAlpha(YoldaRadar.limitEstimated ? 0.75f : 1f); // tahmini sınır (etiketsiz yol) soluk
		} else if (pinned) {
			sign.setVisibility(VISIBLE);
			setIf(sign, "—");
			YoldaSign.fit(sign);
			if (overAnim == null) sign.setAlpha(0.6f); // sınır bilinmiyor
		} else {
			sign.setVisibility(GONE);
		}
		boolean over = (lim > 0) && (sp > lim);
		// Kısa ekranda (araç) levha ve radar yetsin: hız aracın göstergesinde zaten var (aşımda yine görünür)
		android.view.View parent = (android.view.View) getParent();
		boolean compact = !horizontal && (parent != null) && (parent.getHeight() > 0) && (parent.getHeight() < dp(470));
		if ((sp >= 0) && YoldaRadar.hasFix() && ((!compact && !video) || (lim == 0) || over)) {
			speed.setVisibility(VISIBLE);
			setIf(speed, amount(String.valueOf(sp), "km/s"));
			speed.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
			speed.setTextColor(YoldaRadarCore.overSpeed(sp, lim) ? 0xFFEF4444 : over ? 0xFFFBBF24 : t.ink);
		} else {
			speed.setVisibility(GONE);
		}
		if (a != null) {
			radar.setVisibility(VISIBLE);
			setIf(radarText, (a.meters() >= 1000) ? amount(String.format(new java.util.Locale("tr"), "%.1f", a.meters() / 1000f), "km")
					: amount(String.valueOf(a.meters()), "m"));
			((GradientDrawable) radar.getBackground()).setColor((a.meters() <= 300) ? 0xFFDC2626 : 0xFFF97316);
		} else {
			radar.setVisibility(GONE);
		}
		// Hız aşımı: aşım sürdükçe levha (yoksa hız) yanıp söner
		boolean overNow = YoldaRadarCore.overSpeed(sp, lim) && !YoldaRadar.limitEstimated;
		android.view.View overTarget = (sign.getVisibility() == VISIBLE) ? sign : speed;
		if (overNow && (overAnim == null)) overAnim = blink(overTarget, -1);
		else if (!overNow && (overAnim != null)) {
			overAnim.cancel();
			overAnim = null;
		}
		// Yeni uyarı: ilgili gösterge birkaç kez yanıp söner
		long at = YoldaRadar.alertAt;
		if (at != seenAlertAt) {
			seenAlertAt = at;
			if (android.os.SystemClock.elapsedRealtime() - at < 3000) {
				android.view.View v = switch (YoldaRadar.alertKind) {
					case 'r' -> radar;
					case 'a' -> avgText;
					case 'z' -> zoneText;
					case 'f' -> this;
					default -> null; // 'o': yukarıda sürekli
				};
				if ((v != null) && (v.getVisibility() == VISIBLE)) {
					blink(v, 5);
					blinkCount++;
				}
			}
		}
		StringBuilder d = new StringBuilder("Hız ve radar");
		if (lim > 0) d.append(", sınır ").append(lim);
		if (sp >= 0) d.append(", hız ").append(sp);
		if (a != null) d.append(", radar ").append(a.meters()).append(" metre");
		if (avgOn) d.append(", ortalama hız ").append(YoldaRadar.avg.average());
		if (z != null) d.append((z.kind() == 's') ? ", okul bölgesi" : ", hastane bölgesi");
		setContentDescription(d);
		if (getVisibility() != VISIBLE) setVisibility(VISIBLE);
		int ac = 0;
		if (overNow || ((a != null) && (a.meters() <= 300))) ac = 0xFFEF4444;
		else if (a != null) ac = 0xFFF97316;
		else if (z != null) ac = 0xFFEAB308;
		else if (avgOn) {
			int av = YoldaRadar.avg.average(), al = (YoldaRadar.avg.limit() > 0) ? YoldaRadar.avg.limit() : lim;
			ac = ((av > 0) && YoldaRadarCore.overSpeed(av, al)) ? 0xFFEF4444 : 0xFF3B82F6;
		}
		alertColor = ac;
		if (onChange != null) onChange.run();
	}

	private int alertColor;
	/** Durum değişince (kapsülün kenar rengi için). */
	@androidx.annotation.Nullable
	public Runnable onChange;

	/** Uyarının rengi (kırmızı: hız aşımı / radar çok yakın, turuncu: radar, sarı: bölge, mavi: ortalama); yoksa 0. */
	public int alertColor() {
		return alertColor;
	}

	/** Testler: levhada okunur rakam yoksa nedeni (1 Oca: beyaz üstüne beyaz yazılmıştı). */
	public String signForTest() {
		if (sign.getVisibility() != VISIBLE) return "levha yok";
		if (android.graphics.Color.luminance(sign.getCurrentTextColor()) > .1f) return "rakam rengi açık";
		if ((sign.length() == 0) || (sign.getLayout() == null) || (sign.getLayout().getLineCount() != 1)) return "rakam yok ya da bölünmüş: " + sign.getText();
		float w = sign.getPaint().measureText(sign.getText().toString()) / sign.getWidth();
		return ((w < .15f) || (w > .75f)) ? ("rakamın oranı " + w) : "";
	}

	private android.animation.ObjectAnimator overAnim;
	private long seenAlertAt;
	/** Testler için: kaç uyarıda yanıp söndü. */
	public int blinkCount;

	public boolean isOverBlinking() {
		return overAnim != null;
	}

	/** times &lt; 0: durdurulana kadar. */
	private android.animation.ObjectAnimator blink(android.view.View v, int times) {
		android.animation.ObjectAnimator an = android.animation.ObjectAnimator.ofFloat(v, android.view.View.ALPHA, 1f, 0.15f);
		an.setDuration(230);
		an.setRepeatMode(android.animation.ValueAnimator.REVERSE);
		an.setRepeatCount((times < 0) ? android.animation.ValueAnimator.INFINITE : (times * 2 - 1));
		an.addListener(new android.animation.AnimatorListenerAdapter() {
			@Override
			public void onAnimationEnd(android.animation.Animator animation) {
				v.setAlpha(1f);
			}
		});
		an.start();
		return an;
	}

	/** Sayı büyük, birim küçük: dar sütunda alt alta, alttaki çubukta tek satır ("100 km/s", "151 m"). */
	private CharSequence amount(String num, String unit) {
		android.text.SpannableString s = new android.text.SpannableString(num + (horizontal ? " " : "\n") + unit);
		s.setSpan(new android.text.style.RelativeSizeSpan(.7f), num.length() + 1, s.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
		return s;
	}

	/** Metin değiştiyse yaz (aynı metni yazmak bile yeniden yerleşime yol açıyor). */
	private static void setIf(TextView t, CharSequence s) {
		if (!android.text.TextUtils.equals(t.getText(), s)) t.setText(s);
	}

	private int dp(int v) {
		return Math.round(v * getResources().getDisplayMetrics().density);
	}
}
