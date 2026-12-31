package me.aap.fermata.ui.view;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.SystemClock;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;
import androidx.constraintlayout.widget.ConstraintLayout;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import me.aap.fermata.R;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.fragment.YoldaRadar;
import me.aap.fermata.ui.fragment.YoldaRadarCore;

/**
 * Sürüş uyarısı (her ekranda, videonun da üstünde; tasarım 26 Ara): üstten süzülen koyu buzlu cam ({@link YoldaFrost}). Solda sınır tabelası ya
 * da uyarının simgesi, büyük yazıyla kalan yol (radarda canlı azalır), sağda kaç km/s yavaşlanacağı, altta radara
 * yaklaşan nokta. Uzakta turuncu, yakında kırmızı, geçince yeşil, bilgi mavi: renk yalnız ışıkta,
 * kenarda ve çizgide; ekranın kenarları da aynı renkte hafifçe ışır. Kendiliğinden
 * kapanır; ✕ ya da cama dokunuş kapatır. Camın dışına dokunuş alttaki ekrana geçer.
 */
public final class YoldaAlertOverlay extends FrameLayout {
	private static final int TAG_KEY = 0x7f0b5e21;
	public static final long SHOW_MS = 6000;
	/** Radarın dibinde uyarı radar geçilene dek kalır, ama en çok bu kadar. */
	private static final long NEAR_MAX_MS = 16_000;
	private static final int AMBER = 0, RED = 1, GREEN = 2, BLUE = 3;
	private static final int[] LIGHT = {0xFFFFB24D, 0xFFFF5C4D, 0xFF5BE08F, 0xFF7DB8FF};

	/** Sırada bekleyen uyarı varken okunan uyarının ekranda kaldığı en az süre. */
	private static final long READ_MS = 3500;

	/** Bir uyarı: cümlesi, acil mi, türü ({@link YoldaRadar#alertKind}; w hava, d veri) ve geldiği an. */
	record Note(String text, boolean urgent, char kind, long at) {
		/** Önem: 3 acil, 2 yol (radar, ortalama hız, bölge, tehlike), 1 bilgi (mola, hava, veri). */
		int rank() {
			return urgent ? 3 : switch (kind) {
				case 'f', 'w', 'd' -> 1;
				default -> 2;
			};
		}

		/** Bekleyen uyarı hâlâ anlamlı mı: "500 metre sonra" birkaç saniyede geçer, bilgi bir dakika bekleyebilir. */
		boolean fresh(long now) {
			return now - at < ((rank() == 1) ? 60_000 : 5_000);
		}
	}

	/** Yeni uyarı ekrandakinin yerine hemen geçsin mi (yoksa sıraya girer): daha önemliyse ya da ikisi de radarsa. */
	@VisibleForTesting
	static boolean interrupts(Note now, Note next) {
		return (next.rank() > now.rank()) || ((next.kind() == 'r') && (now.kind() == 'r'));
	}

	/** Uyarı cümlesinin parçaları: kalan yol (-1 bilinmiyor), ne olduğu, sınır (0 yok). */
	record Parts(int meters, String what, int limit) {
	}

	private static final Pattern DIST = Pattern.compile("^(\\d+) (metre|kilometre) sonra (.+)$");
	private static final Pattern LIMIT = Pattern.compile(",? ?(?:hız sınırı|sınır) (\\d+)");

	/** "500 metre sonra radar, hız sınırı 70" → 500, "Radar", 70. */
	@VisibleForTesting
	static Parts parse(String text) {
		String s = text.replace("⚠", "").trim();
		int m = -1, lim = 0;
		Matcher d = DIST.matcher(s);
		if (d.matches()) {
			m = Integer.parseInt(d.group(1)) * ("kilometre".equals(d.group(2)) ? 1000 : 1);
			s = d.group(3);
		} else if (s.startsWith("Dikkat, ")) s = s.substring(8);
		Matcher l = LIMIT.matcher(s);
		if (l.find()) {
			lim = Integer.parseInt(l.group(1));
			s = (s.substring(0, l.start()) + s.substring(l.end())).trim();
		}
		if (!s.isEmpty()) s = s.substring(0, 1).toUpperCase(new Locale("tr")) + s.substring(1);
		return new Parts(m, s, lim);
	}

	private final Paint edge = new Paint(), rim = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final float d;
	private final LinearLayout card;
	private final FrameLayout badge;
	private final TextView sign, big, small, slow;
	private final ImageView icon;
	private final Road road;
	private final YoldaFrost bg;
	private final GradientDrawable slowBg = new GradientDrawable(), iconBg = new GradientDrawable();
	private final Runnable close = this::timeUp;
	private int light = LIGHT[AMBER], tone = -1;
	private float glow = 1f;
	@Nullable
	private ValueAnimator recolor;
	private Shader top, bottom, left, right;
	private int shaded;
	private Parts parts;
	private Note note;
	/** Ekrandaki okunurken gelenler: aynı camda sırayla gösterilir, üst üste binmez. */
	private final java.util.ArrayDeque<Note> waiting = new java.util.ArrayDeque<>();
	private boolean passed;
	private long shownAt;
	/** Canlı izlenen radar (yoksa Long.MIN_VALUE) ve gösterilen kalan yol. */
	private long cam = Long.MIN_VALUE;
	private float meters;
	private int from;
	private final Runnable live = new Runnable() {
		@Override
		public void run() {
			if (getTag(TAG_KEY) == null) return;
			follow();
			postDelayed(this, 120);
		}
	};

	/** Video ekrandaysa uyarıyı göster (yoksa bir şey yapmaz). @return gösterildiyse true */
	public static boolean showOnVideo(MainActivityDelegate a, String text, boolean urgent) {
		if (!a.yoldaVideoOnScreen()) return false;
		return show(a, text, urgent);
	}

	public static boolean show(MainActivityDelegate a, String text, boolean urgent) {
		return show(a, text, urgent, YoldaRadar.alertKind);
	}

	public static boolean show(MainActivityDelegate a, String text, boolean urgent, char kind) {
		Note n = new Note(text, urgent, kind, SystemClock.uptimeMillis());
		View host = a.findViewById(R.id.main_activity);
		if (!(host instanceof ConstraintLayout cl)) return false;
		YoldaAlertOverlay old = find(cl);
		if (old != null) {
			old.offer(n);
			return true;
		}
		YoldaAlertOverlay v = new YoldaAlertOverlay(a, cl);
		v.setTag(TAG_KEY, Boolean.TRUE);
		v.bind(n);
		ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(0, 0);
		lp.startToStart = lp.endToEnd = lp.topToTop = lp.bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID;
		v.setElevation(v.dp(50)); // videonun ve kapsülün üstünde
		cl.addView(v, lp);
		v.enter();
		return true;
	}

	/** Ekranda bir uyarı varken gelen: önemliyse hemen yerine geçer, değilse sırasını bekler. */
	private void offer(Note n) {
		long now = SystemClock.uptimeMillis(), seen = now - shownAt;
		if (n.text().equals(note.text())) { // aynı uyarı: süresi yeniden başlar
			bind(n);
			return;
		}
		for (Note w : waiting) if (w.text().equals(n.text())) return;
		boolean over = interrupts(note, n);
		if (over || passed || ((seen >= READ_MS) && waiting.isEmpty() && !near())) {
			if (over && (note.rank() == 1) && (seen < READ_MS)) waiting.addFirst(note); // okunamadan kesildi: sonra yine
			bind(n);
			return;
		}
		waiting.addLast(n);
		while (waiting.size() > 3) waiting.removeFirst();
		removeCallbacks(close);
		postDelayed(close, Math.max(0, READ_MS - seen));
	}

	/** Sıradaki geçerli uyarı; yoksa cam kapanır. */
	private void finish() {
		long now = SystemClock.uptimeMillis();
		for (Note n = waiting.pollFirst(); n != null; n = waiting.pollFirst()) {
			if (!n.fresh(now)) continue;
			bind(n);
			return;
		}
		dismiss();
	}

	/** Test: ekrandaki uyarı ve bekleyen sayısı. */
	@VisibleForTesting
	public String stateForTest() {
		return note.text() + " +" + waiting.size();
	}

	/**
	 * Araçta sol sütunun sağ kenarı (px): hız ve sınır göstergesi örtülmez. Sütun gizliyken de (tam ekran video, tam
	 * alan) aynı yer bırakılır: uyarı bir geniş bir dar çıkıyordu, artık her ekranda aynı yerde ve aynı boyda.
	 */
	private static int leftOf(MainActivityDelegate a, View host) {
		View r = a.getYoldaRail();
		if ((r == null) || (r.getWidth() <= 0) || !(r.isShown() || YoldaStyle.v5Wanted(host.getContext()))) return 0;
		int[] h = new int[2], l = new int[2];
		host.getLocationInWindow(h);
		r.getLocationInWindow(l);
		int right = l[0] - h[0] + r.getWidth();
		return ((right > 0) && (right < host.getWidth() / 2)) ? right : 0;
	}

	@Nullable
	private static YoldaAlertOverlay find(ViewGroup g) {
		for (int i = 0; i < g.getChildCount(); i++)
			if ((g.getChildAt(i) instanceof YoldaAlertOverlay v) && (v.getTag(TAG_KEY) != null)) return v;
		return null;
	}

	public static boolean isShown(MainActivityDelegate a) {
		View host = a.findViewById(R.id.main_activity);
		return (host instanceof ViewGroup g) && (find(g) != null);
	}

	private final MainActivityDelegate act;

	private YoldaAlertOverlay(MainActivityDelegate a, View host) {
		super(host.getContext());
		Context ctx = getContext();
		act = a;
		d = getResources().getDisplayMetrics().density;
		setWillNotDraw(false);
		setClickable(false); // camın dışına dokunuş alttaki ekrana geçer (sürerken düğmeler kilitlenmesin)
		// ekranın değil kabın genişliği: kamera boşluğu olan telefonda kap ekrandan dar
		int hostW = (host.getWidth() > 0) ? host.getWidth() : getResources().getDisplayMetrics().widthPixels;
		int avail = hostW - leftOf(a, host);
		boolean roomy = avail >= dp(460);
		int box = dp(roomy ? 76 : 60);

		card = new LinearLayout(ctx);
		card.setOrientation(LinearLayout.VERTICAL);
		card.setClickable(true);
		card.setOnClickListener(v -> finish());
		card.setGravity(Gravity.CENTER_VERTICAL);
		if (roomy) card.setMinimumHeight(box + dp(12) * 2 + dp(6) + dp(26)); // aşağıdaki paylarla aynı yuvarlanır: // yol çizgisi olan ve olmayan uyarı aynı boyda
		card.setPadding(dp(16), dp(12), dp(8), dp(12));
		bg = new YoldaFrost(ctx, light, 34, 1f);
		setClipChildren(false); // camın çevresine düşen ışık kesilmesin
		card.setBackground(bg);
		card.setElevation(dp(14));

		LinearLayout row = new LinearLayout(ctx);
		row.setGravity(Gravity.CENTER_VERTICAL);
		badge = new FrameLayout(ctx);
		sign = text(ctx, roomy ? 28 : 22);
		sign.setTextColor(0xFF111111);
		sign.setShadowLayer(0, 0, 0, 0);
		sign.setGravity(Gravity.CENTER);
		GradientDrawable sg = new GradientDrawable();
		sg.setShape(GradientDrawable.OVAL);
		sg.setColor(0xFFFFFFFF);
		sg.setStroke(dp(roomy ? 8 : 6), 0xFFE5322D);
		sign.setBackground(sg);
		badge.addView(sign, new LayoutParams(-1, -1));
		icon = new ImageView(ctx);
		iconBg.setShape(GradientDrawable.OVAL);
		icon.setBackground(iconBg);
		int ip = box / 4;
		icon.setPadding(ip, ip, ip, ip);
		badge.addView(icon, new LayoutParams(-1, -1));
		row.addView(badge, new LinearLayout.LayoutParams(box, box));

		LinearLayout tx = new LinearLayout(ctx);
		tx.setOrientation(LinearLayout.VERTICAL);
		tx.setPadding(dp(16), 0, dp(8), 0);
		big = text(ctx, roomy ? 40 : 32);
		big.setIncludeFontPadding(false);
		big.setFontFeatureSettings("tnum"); // rakamlar değişirken yazı oynamasın
		big.setEllipsize(TextUtils.TruncateAt.END);
		tx.addView(big);
		small = text(ctx, 18);
		small.setMaxLines(2);
		small.setEllipsize(TextUtils.TruncateAt.END);
		tx.addView(small);
		row.addView(tx, new LinearLayout.LayoutParams(0, -2, 1f));
		slow = text(ctx, 21);
		slow.setGravity(Gravity.CENTER);
		slow.setIncludeFontPadding(false);
		slow.setPadding(dp(16), dp(7), dp(16), dp(8));
		slowBg.setCornerRadius(dp(999));
		slow.setBackground(slowBg);
		slow.setFontFeatureSettings("tnum");
		slow.setMaxLines(2);
		LinearLayout.LayoutParams wl = new LinearLayout.LayoutParams(-2, -2);
		wl.rightMargin = dp(4);
		if (roomy) row.addView(slow, wl);

		ImageView x = new ImageView(ctx);
		x.setImageResource(R.drawable.yi_close);
		x.setImageTintList(ColorStateList.valueOf(0xE6FFFFFF));
		GradientDrawable xg = new GradientDrawable();
		xg.setShape(GradientDrawable.OVAL);
		xg.setColor(0x1FFFFFFF);
		xg.setStroke(Math.max(1, dp(1)), 0x40FFFFFF);
		x.setBackground(new android.graphics.drawable.InsetDrawable(xg, dp(4)));
		x.setPadding(dp(16), dp(16), dp(16), dp(16));
		x.setContentDescription("Uyarıyı kapat");
		x.setOnClickListener(v -> finish());
		row.addView(x, new LinearLayout.LayoutParams(dp(52), dp(52)));
		card.addView(row, new LinearLayout.LayoutParams(-1, -2));

		road = new Road(ctx);
		LinearLayout.LayoutParams rl = new LinearLayout.LayoutParams(-1, dp(26));
		rl.topMargin = dp(6);
		rl.rightMargin = dp(8);
		card.addView(road, rl);

		LayoutParams lp = new LayoutParams(-2, -2, Gravity.TOP | Gravity.LEFT);
		lp.topMargin = YoldaStyle.cutoutTop(ctx) + dp(12);
		addView(card, lp);
		rim.setStyle(Paint.Style.STROKE);
		rim.setStrokeWidth(dp(3));
	}

	/** Cam, sol sütundan kalan alanın ortasında; ölçü gerçek alandan (telefonda sağdan taşıyordu, 27 Ara). */
	@Override
	protected void onMeasure(int w, int h) {
		int all = MeasureSpec.getSize(w);
		if ((all > 0) && (getParent() instanceof View host)) {
			int left = leftOf(act, host), room = all - left;
			LayoutParams lp = (LayoutParams) card.getLayoutParams();
			lp.width = Math.min(room - dp(24), dp(680));
			lp.leftMargin = left + (room - lp.width) / 2;
		}
		super.onMeasure(w, h);
	}

	private void enter() {
		shownAt = SystemClock.uptimeMillis();
		setAlpha(0f);
		card.setTranslationY(-dp(150));
		card.setScaleX(.86f);
		animate().alpha(1f).setDuration(160).start();
		card.animate().translationY(0f).scaleX(1f).setDuration(440).setInterpolator(new OvershootInterpolator(.9f)).start();
		post(live);
	}

	private void bind(Note n) {
		boolean change = (note != null) && !n.text().equals(note.text());
		note = n;
		String text = n.text();
		boolean urgent = n.urgent();
		passed = false;
		parts = parse(text);
		char kind = n.kind();
		if (change) { // yazı yumuşakça değişsin
			card.getChildAt(0).setAlpha(.2f);
			card.getChildAt(0).animate().alpha(1f).setDuration(220).start();
		}
		YoldaRadarCore.Ahead ah = (kind == 'r') ? YoldaRadar.ahead : null;
		cam = (ah != null) ? ah.cam().id() : Long.MIN_VALUE;
		meters = (ah != null) ? ah.meters() : parts.meters();
		from = Math.max(Math.round(meters), urgent ? 200 : 500);
		int lim = parts.limit();
		sign.setVisibility((lim > 0) ? VISIBLE : GONE);
		icon.setVisibility((lim > 0) ? GONE : VISIBLE);
		if (lim > 0) sign.setText(String.valueOf(lim));
		else icon.setImageResource(switch (kind) {
			case 'r', 'a' -> R.drawable.yi_radar;
			case 'f' -> R.drawable.yi_coffee;
			case 'z' -> R.drawable.yi_person;
			case 'w' -> R.drawable.yi_rain;
			case 'd' -> R.drawable.yi_globe;
			default -> R.drawable.yi_car;
		});
		card.setContentDescription("Uyarı: " + text.replace("⚠", "").trim());
		paintTone((n.rank() == 1) ? BLUE : (urgent ? RED : AMBER), shownAt != 0);
		words();
		invalidate(); // kenar ışığı bilgi yazısından sonra gelen radarda yeniden başlasın
		shownAt = SystemClock.uptimeMillis();
		removeCallbacks(close);
		postDelayed(close, waiting.isEmpty() ? SHOW_MS : READ_MS);
	}

	private void words() {
		boolean dist = meters >= 0;
		String what = parts.what();
		if (passed) {
			big.setText("Geçtin");
			small.setText((parts.limit() > 0) ? ("Hız sınırı " + parts.limit()) : what);
		} else if (dist) {
			int m = Math.round(meters);
			m = (m >= 100) ? (Math.round(m / 10f) * 10) : Math.max(0, Math.round(m / 5f) * 5);
			big.setText((m >= 1000) ? (String.format(new Locale("tr"), "%.1f", m / 1000f) + " km") : (m + " m"));
			small.setText(what);
		} else { // mesafesi olmayan uyarı: cümlenin kendisi büyük
			big.setText(what);
			small.setText("");
		}
		boolean phrase = !passed && !dist;
		boolean slim = slow.getParent() == null;
		int len = what.length(), step = (len <= 56) ? 0 : (len <= 105) ? 1 : 2; // uzun cümle kesilmesin: küçülür, satırı artar
		big.setMaxLines(!phrase ? 1 : slim ? (4 + step * 2) : (2 + step));
		big.setTextSize(!phrase ? (slim ? 32 : 40) : slim ? (19 - step * 2) : (24 - step * 3.5f));
		small.setVisibility((small.length() > 0) ? VISIBLE : GONE);
		road.setVisibility((dist && !passed) ? VISIBLE : GONE);
		road.set(1f - meters / Math.max(1f, from));
		int sp = YoldaRadar.speed, over = (parts.limit() > 0) && (sp >= 0) ? (sp - parts.limit()) : Integer.MIN_VALUE;
		if ((sp <= 0) && (over <= 0)) over = Integer.MIN_VALUE; // hız bilinmiyor ya da araç duruyor: "Hızın uygun" denmesin
		if (speedOk != (over <= 0)) {
			speedOk = over <= 0;
			paintSlow();
		}
		slow.setVisibility((passed || (over == Integer.MIN_VALUE)) ? GONE : VISIBLE);
		if (over > 0) {
			String top = "−" + over + " km/s";
			android.text.SpannableString s = new android.text.SpannableString(top + "\nyavaşla");
			s.setSpan(new android.text.style.RelativeSizeSpan(.70f), top.length(), s.length(), 0);
			slow.setText(s);
		} else if (over != Integer.MIN_VALUE) {
			android.text.SpannableString s = new android.text.SpannableString("Hızın\nuygun");
			s.setSpan(new android.text.style.RelativeSizeSpan(.80f), 0, s.length(), 0);
			slow.setText(s);
		}
	}

	/** Radara yaklaşırken: kalan yol canlı azalır, 200 m'den sonra kırmızı; radar arkada kalınca "Geçtin". */
	private void follow() {
		if (passed || (cam == Long.MIN_VALUE)) return;
		YoldaRadarCore.Ahead ah = YoldaRadar.ahead;
		if ((ah == null) || (ah.cam().id() != cam)) {
			if (meters > 150) { // yol değişti, radar artık önde değil
				cam = Long.MIN_VALUE;
				finish();
				return;
			}
			passed = true;
			paintTone(GREEN, true);
			words();
			removeCallbacks(close);
			postDelayed(close, 1500);
			return;
		}
		// iki konum arasında hızla ilerlet, yeni konum gelince yumuşakça ona otur
		float est = meters - Math.max(0, YoldaRadar.speed) / 3.6f * .12f;
		meters = Math.max(0f, est + (ah.meters() - est) * .12f);
		if ((meters <= 200) && (tone == AMBER)) paintTone(RED, true);
		words();
	}

	/** Radarın dibinde: uyarı radar geçilene dek yerini bırakmaz. */
	private boolean near() {
		return !passed && (cam != Long.MIN_VALUE) && (meters <= 200) && (SystemClock.uptimeMillis() - shownAt < NEAR_MAX_MS);
	}

	private void timeUp() {
		if (near()) postDelayed(close, 400);
		else finish();
	}

	private void paintTone(int t, boolean anim) {
		if (tone == t) return;
		tone = t;
		if (recolor != null) recolor.cancel();
		int l0 = light, l1 = LIGHT[t];
		if (!anim || !ValueAnimator.areAnimatorsEnabled()) {
			light = l1;
			repaintCard();
			return;
		}
		android.animation.ArgbEvaluator ev = new android.animation.ArgbEvaluator();
		ValueAnimator va = ValueAnimator.ofFloat(0f, 1f).setDuration(320);
		va.addUpdateListener(x -> {
			float k = (float) x.getAnimatedValue();
			light = (int) ev.evaluate(k, l0, l1);
			repaintCard();
		});
		va.start();
		recolor = va;
	}

	/** Hız uygunsa kutusu, uyarı kırmızı da olsa yeşil. */
	private boolean speedOk;

	private void paintSlow() {
		int c = speedOk ? LIGHT[GREEN] : light;
		slowBg.setColor(YoldaStyle.alpha(c, .20f));
		slowBg.setStroke(Math.max(1, dp(1)), YoldaStyle.alpha(c, .55f));
	}

	private void repaintCard() {
		bg.setTone(light);
		iconBg.setColor(YoldaStyle.alpha(light, .18f));
		iconBg.setStroke(Math.max(1, dp(1)), YoldaStyle.alpha(light, .60f));
		icon.setImageTintList(ColorStateList.valueOf(light));
		paintSlow();
		road.tone(light);
		shaded = 0;
		invalidate();
	}

	public void dismiss() {
		if (getTag(TAG_KEY) == null) return;
		setTag(TAG_KEY, null);
		waiting.clear();
		removeCallbacks(close);
		removeCallbacks(live);
		card.animate().translationY(-dp(150)).scaleX(.9f).setDuration(240).setInterpolator(new DecelerateInterpolator()).start();
		animate().alpha(0f).setDuration(240).withEndAction(() -> {
			if (getParent() instanceof ViewGroup g) g.removeView(this);
		}).start();
	}

	@Override
	protected void onDetachedFromWindow() {
		super.onDetachedFromWindow();
		removeCallbacks(close);
		removeCallbacks(live);
	}

	/** Ekranın kenarlarında uyarı renginde ışık (nabız gibi). */
	@Override
	protected void onDraw(@NonNull Canvas c) {
		super.onDraw(c);
		int w = getWidth(), h = getHeight();
		if ((w <= 0) || (h <= 0) || (note == null) || (note.rank() == 1)) return; // bilgi yazısı bütün ekranı ışıtmaz
		float s = Math.min(dp(64), Math.min(w, h) * .16f);
		int key = light ^ (w * 31 + h);
		if ((top == null) || (shaded != key)) {
			shaded = key;
			int a = (light & 0xFFFFFF) | ((tone == RED) ? 0x80000000 : 0x54000000), z = light & 0xFFFFFF;
			top = new LinearGradient(0, 0, 0, s, a, z, Shader.TileMode.CLAMP);
			bottom = new LinearGradient(0, h, 0, h - s, a, z, Shader.TileMode.CLAMP);
			left = new LinearGradient(0, 0, s, 0, a, z, Shader.TileMode.CLAMP);
			right = new LinearGradient(w, 0, w - s, 0, a, z, Shader.TileMode.CLAMP);
		}
		float t = SystemClock.uptimeMillis() % 1_000_000 / 1000f;
		glow = .62f + .38f * (float) Math.sin(t * ((tone == RED) ? 7.5f : 4f));
		edge.setAlpha(Math.round(255 * (.35f + .65f * glow)));
		edge.setShader(top);
		c.drawRect(0, 0, w, s, edge);
		edge.setShader(bottom);
		c.drawRect(0, h - s, w, h, edge);
		edge.setShader(left);
		c.drawRect(0, 0, s, h, edge);
		edge.setShader(right);
		c.drawRect(w - s, 0, w, h, edge);
		rim.setColor(light);
		rim.setAlpha(Math.round(40 + 60 * glow));
		c.drawRect(dp(1.5f), dp(1.5f), w - dp(1.5f), h - dp(1.5f), rim);
		if (ValueAnimator.areAnimatorsEnabled()) postInvalidateDelayed(24);
	}

	private TextView text(Context ctx, float sp) {
		TextView v = YoldaKit.whole(new TextView(ctx));
		v.setTextSize(sp);
		v.setTextColor(0xFFFFFFFF);
		v.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
		v.setShadowLayer(4 * d, 0, d, 0x66000000);
		return v;
	}

	private int dp(float v) {
		return Math.round(v * d);
	}

	/** Radara giden yol: uyarının renginde dolan çizgi, ilerleyen beyaz nokta, uçta radarın yeri. */
	private final class Road extends View {
		private final Paint q = new Paint(Paint.ANTI_ALIAS_FLAG);
		private float at;
		private int tone = LIGHT[AMBER];
		@Nullable
		private Shader run;
		private float runTo;

		Road(Context ctx) {
			super(ctx);
			q.setStrokeCap(Paint.Cap.ROUND);
		}

		void tone(int c) {
			if (c == tone) return;
			tone = c;
			run = null;
			invalidate();
		}

		void set(float k) {
			k = Math.max(0f, Math.min(1f, k));
			if (Math.abs(k - at) < .001f) return;
			at = k;
			invalidate();
		}

		@Override
		protected void onDraw(@NonNull Canvas c) {
			float h = getHeight(), y = h / 2f, r = 6 * d, x0 = 12 * d, x1 = getWidth() - 12 * d, x = x0 + (x1 - x0) * at;
			q.setShader(null);
			q.setStrokeWidth(4.5f * d);
			q.setColor(0x30FFFFFF);
			c.drawLine(x0, y, x1, y, q);
			if ((run == null) || (Math.abs(runTo - x) > 2 * d)) {
				runTo = x;
				run = new LinearGradient(x0, 0, Math.max(x0 + 1, x), 0, YoldaStyle.alpha(tone, .20f), tone, Shader.TileMode.CLAMP);
			}
			q.setColor(0xFFFFFFFF);
			q.setShader(run);
			c.drawLine(x0, y, x, y, q);
			q.setShader(null);
			q.setColor(YoldaStyle.alpha(tone, .30f));
			c.drawCircle(x1, y, r * 1.55f, q);
			c.drawCircle(x, y, r * 1.8f, q);
			q.setColor(tone);
			c.drawCircle(x1, y, r * .9f, q);
			q.setColor(0xFFFFFFFF);
			c.drawCircle(x, y, r, q);
		}
	}
}
