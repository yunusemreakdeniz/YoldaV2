package me.aap.fermata.ui.view;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ComposeShader;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

import me.aap.fermata.media.lib.MediaLib.PlayableItem;

/**
 * Tek Cam ana sayfasında radyo çalarken orta alanın altındaki frekans çizgisi (kullanıcı onayı 28 Ara, "C bence daha
 * güzel"): kutu ve logo yok; ibre ortada durur, istasyonlar altında kayar, yanlara doğru solar. Dokununca o istasyona,
 * sürükleyip bırakınca ibrenin altındakine geçer.
 */
@SuppressLint("ViewConstructor")
public final class YoldaStationStrip extends ViewGroup {
	/** Aynı anda çizilen ad sayısı: beşi görünür, ötekiler kayarken kenardan girer. */
	private static final int SLOTS = 7, TICKS = 10;
	private final Slot[] slots = new Slot[SLOTS];
	private final Consumer<PlayableItem> click;
	private final Function<PlayableItem, String> genre;
	private final int accent, slop;
	private final Paint tick = new Paint(Paint.ANTI_ALIAS_FLAG), glow = new Paint(Paint.ANTI_ALIAS_FLAG), shade = new Paint();
	private final Rect clip = new Rect();
	private final Paint measure = new Paint(Paint.ANTI_ALIAS_FLAG);
	@Nullable
	private List<PlayableItem> items;
	private String cur;
	/** İbrenin altındaki yer (istasyon sırası; ara değerde kayıyor). Uçsuz listede sınırı yoktur. */
	private float pos;
	private float per, downX, downPos;
	private boolean drag;
	@Nullable
	private VelocityTracker speed;
	@Nullable
	private ValueAnimator anim;

	/** Bir istasyonun yazısı. */
	/** İbrenin altındaki ad bu kadar büyür. */
	private static final float GROW = 1.16f;

	private static final class Slot extends LinearLayout {
		final TextView name, kind;
		int at = Integer.MIN_VALUE;

		Slot(Context ctx) {
			super(ctx);
			setOrientation(VERTICAL);
			setGravity(Gravity.CENTER_HORIZONTAL | Gravity.TOP);
			setFocusable(true);
			name = text(ctx, 14.5f, 0xFFFFFFFF);
			name.setMaxLines(2);
			name.setEllipsize(TextUtils.TruncateAt.END);
			kind = text(ctx, 12f, 0xFFD6C9C0);
			kind.setSingleLine(true);
			addView(name, new LayoutParams(-1, -2));
			LayoutParams l = new LayoutParams(-1, -2);
			l.topMargin = Math.round(3 * getResources().getDisplayMetrics().density);
			addView(kind, l);
		}

		private static TextView text(Context ctx, float sp, int color) {
			TextView t = YoldaKit.whole(new TextView(ctx));
			t.setTextSize(sp * YoldaStyle.textScale(ctx));
			t.setTextColor(color);
			t.setGravity(Gravity.CENTER_HORIZONTAL);
			t.setIncludeFontPadding(false);
			t.setShadowLayer(5 * ctx.getResources().getDisplayMetrics().density, 0, ctx.getResources().getDisplayMetrics().density, 0xE6000000);
			return t;
		}
	}

	public YoldaStationStrip(Context ctx, int accent, Function<PlayableItem, String> genre, Consumer<PlayableItem> click) {
		super(ctx);
		this.accent = accent;
		this.genre = genre;
		this.click = click;
		slop = ViewConfiguration.get(ctx).getScaledTouchSlop();
		setWillNotDraw(false);
		setContentDescription("İstasyonlar");
		setHorizontalFadingEdgeEnabled(true);
		setFadingEdgeLength(dp(16));
		for (int i = 0; i < SLOTS; i++) {
			Slot s = slots[i] = new Slot(ctx);
			s.setOnClickListener(v -> {
				YoldaStyle.haptic(v);
				tune(s.at);
			});
			addView(s);
		}
	}

	/** İstasyonları ve çalanı gösterir; değişmediyse hiçbir şey yapmaz. */
	public void show(List<PlayableItem> l, @Nullable String curId) {
		if (l != items) {
			items = l;
			cur = null;
			for (Slot s : slots) s.at = Integer.MIN_VALUE;
		}
		if ((curId == null) && (cur == null) && !drag) { // çalan bilinmiyor: istasyonlar görünür, ibre iki adın arasında
			stop();
			move(l.isEmpty() ? 0 : -.5f);
			return;
		}
		if ((curId == null) || curId.equals(cur) || drag) return;
		boolean first = (cur == null);
		cur = curId;
		for (int i = 0; i < l.size(); i++) {
			if (!curId.equals(l.get(i).getId())) continue;
			int to = nearest(i, pos, l.size(), wraps());
			if (first || !isShown()) {
				stop();
				move(to);
			} else glide(to, null);
			return;
		}
		move(pos);
	}

	/** Az istasyonda uçlar kapalıdır: aynı ad iki yanda birden görünmesin. */
	private boolean wraps() {
		return (items != null) && (items.size() >= SLOTS - 1);
	}

	/** Uçsuz listede {@code i}. istasyonun {@code from}'a en yakın yeri. */
	static int nearest(int i, float from, int n, boolean wraps) {
		return wraps ? (i + n * Math.round((from - i) / n)) : i;
	}

	private void tune(int at) {
		if ((items == null) || items.isEmpty()) return;
		PlayableItem pi = items.get(Math.floorMod(at, items.size()));
		glide(at, () -> {
			if (pi.getId().equals(cur)) return;
			cur = pi.getId();
			click.accept(pi);
		});
	}

	private void glide(float to, @Nullable Runnable then) {
		stop();
		if (Math.abs(to - pos) < .01f) {
			move(to);
			if (then != null) then.run();
			return;
		}
		boolean[] cut = {false};
		ValueAnimator a = anim = ValueAnimator.ofFloat(pos, to);
		a.setDuration(Math.round(180 + 110 * Math.min(3, Math.abs(to - pos))));
		a.setInterpolator(new DecelerateInterpolator(1.6f));
		a.addUpdateListener(x -> move((float) x.getAnimatedValue()));
		a.addListener(new android.animation.AnimatorListenerAdapter() {
			@Override
			public void onAnimationCancel(android.animation.Animator x) {
				cut[0] = true;
			}

			@Override
			public void onAnimationEnd(android.animation.Animator x) {
				if (anim == a) anim = null;
				if (!cut[0] && (then != null)) then.run();
			}
		});
		a.start();
	}

	private void stop() {
		ValueAnimator a = anim;
		anim = null;
		if (a != null) a.cancel();
	}

	@Override
	protected void onDetachedFromWindow() {
		super.onDetachedFromWindow();
		stop();
	}

	/** Yazıları ibreye göre yerleştirir: ortadaki büyük ve parlak, uzaklaştıkça solar. */
	private void move(float to) {
		pos = to;
		int n = (items == null) ? 0 : items.size(), mid = Math.round(pos);
		for (int i = 0; i < SLOTS; i++) {
			int at = mid - SLOTS / 2 + i;
			Slot s = slots[Math.floorMod(at, SLOTS)];
			float d = at - pos, far = Math.abs(d);
			boolean there = (n > 0) && (wraps() || ((at >= 0) && (at < n))) && (far * per - per * .3f < getWidth() / 2f);
			s.setVisibility(there ? VISIBLE : INVISIBLE);
			if (!there) continue;
			if (s.at != at) {
				s.at = at;
				PlayableItem pi = items.get(Math.floorMod(at, n));
				s.name.setText(pretty(pi.getName()));
				fit(s);
				String g = genre.apply(pi);
				s.kind.setText((g == null) ? "" : g);
				s.setContentDescription("İstasyon: " + pi.getName());
			}
			float k = Math.max(0f, 1f - far);
			boolean on = far < .5f;
			if (s.isSelected() != on) {
				s.setSelected(on);
				s.name.setTypeface(on ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
			}
			float py = s.getPaddingTop() + s.name.getTextSize() * .6f, grow = GROW;
			int foot = ((s.kind.getAlpha() > 0f) ? s.kind : s.name).getBottom();
			if ((s.getHeight() > 0) && (foot > py)) grow = Math.max(1f, Math.min(GROW, (s.getHeight() - py) / (foot - py))); // iki satırlı ad alttan taşmasın
			float z = 1f + (grow - 1f) * k;
			s.setPivotX(s.getWidth() / 2f);
			s.setPivotY(py); // büyürken satırı kaymasın
			s.setScaleX(z);
			s.setScaleY(z);
			s.setAlpha(Math.max(0f, Math.min(1f, 1.06f - .17f * far - .12f * Math.max(0f, far - 1f))));
			s.setTranslationX(getWidth() / 2f + d * per - s.getWidth() / 2f);
		}
		invalidate();
	}

	@Override
	protected void onMeasure(int ws, int hs) {
		int w = MeasureSpec.getSize(ws), h = MeasureSpec.getSize(hs);
		setMeasuredDimension(w, h);
		per = perOf(w, getResources().getDisplayMetrics().density * YoldaStyle.textScale(getContext()));
		int top = scaleH(h), sw = MeasureSpec.makeMeasureSpec(Math.round(per * .94f), MeasureSpec.EXACTLY);
		boolean tight = h - top < dp(50); // iki satır ad ve tür sığmaz
		for (Slot s : slots) {
			if (s.name.getMaxLines() != (tight ? 1 : 2)) s.name.setMaxLines(tight ? 1 : 2);
			fit(s);
			// ad iki satıra inince tür altta yarım kalıyordu (640×480, "TRT Türkü"): sığmıyorsa hiç yazılmaz
			s.measure(sw, MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
			float all = s.name.getMeasuredHeight() + dp(3) + s.kind.getMeasuredHeight();
			s.kind.setAlpha((top + all * GROW > h) ? 0f : 1f);
			s.measure(sw, MeasureSpec.makeMeasureSpec(h, MeasureSpec.EXACTLY));
		}
	}

	/** Sığmayan uzun ad kesilmez, sözcük ortasından bölünmez: biraz küçülür. */
	private void fit(Slot s) {
		float base = 14.5f * YoldaStyle.textScale(getContext()) * getResources().getDisplayMetrics().scaledDensity, size = base, room = per * .92f;
		if (room > 0) { // iki satırda en uzun sözcük, tek satırda bütün ad sığar
			measure.setTypeface(Typeface.DEFAULT_BOLD);
			measure.setTextSize(base);
			String text = s.name.getText().toString();
			float w = 0;
			for (String x : (s.name.getMaxLines() == 1) ? new String[]{text} : text.split("\\s+")) w = Math.max(w, measure.measureText(x));
			if (w > room) size = base * Math.max(.72f, room / w);
		}
		if (Math.abs(s.name.getTextSize() - size) > .5f) s.name.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, size);
	}

	/** İki istasyonun arası: beş ad rahat sığıyorsa beş, dar yerde üç (kenarda yarım ad kalmasın). */
	static float perOf(int w, float density) {
		return (w >= 460 * density) // 410'da "TRT Radyo / 3" ikiye bölünüp yandakine değiyordu
				 ? (w / 5f) : Math.max(72 * density, w / 3.1f);
	}

	/** Kayan adlar kenarda kesilmez, solar. */
	@Override
	protected float getLeftFadingEdgeStrength() {
		return 1f;
	}

	@Override
	protected float getRightFadingEdgeStrength() {
		return 1f;
	}

	/** Çizginin payı; altında adlar. */
	private int scaleH(int h) {
		return Math.max(dp(26), Math.min(dp(38), Math.round(h * .4f)));
	}

	@Override
	protected void onLayout(boolean changed, int l, int t, int r, int b) {
		int top = scaleH(b - t);
		for (Slot s : slots) { // dokunma alanı bütün boy; yazı çizginin altında başlar
			if (s.getPaddingTop() != top) s.setPadding(0, top, 0, 0);
			s.layout(0, 0, s.getMeasuredWidth(), s.getMeasuredHeight());
		}
		move(pos);
	}

	@Override
	protected void onSizeChanged(int w, int h, int ow, int oh) {
		super.onSizeChanged(w, h, ow, oh);
		clip.set(0, 0, w, h); // üstteki kutular çocuklarını kırpmıyor: kayan adlar sağdaki camın altına taşıyordu (kullanıcı 28 Ara)
		setClipBounds(clip);
		if ((w == 0) || (h == 0)) return;
		// adların arkasında yumuşak karartma: yol ışıklarının üstünde okunsun
		shade.setShader(new ComposeShader(new LinearGradient(0, 0, 0, h, new int[]{0, 0x73000000, 0x73000000, 0}, new float[]{.12f, .5f, .8f, 1f}, Shader.TileMode.CLAMP),
				new LinearGradient(0, 0, w, 0, new int[]{0, 0xFF000000, 0xFF000000, 0}, new float[]{0, .22f, .78f, 1f}, Shader.TileMode.CLAMP), PorterDuff.Mode.DST_IN));
		float cy = scaleH(h) * .5f; // ışık çizginin payına sığan bir elips: üstü düz kesilmesin
		RadialGradient g = new RadialGradient(0, 0, dp(38), YoldaStyle.alpha(accent, .42f), YoldaStyle.alpha(accent, 0f), Shader.TileMode.CLAMP);
		android.graphics.Matrix m = new android.graphics.Matrix();
		m.setScale(1f, cy / dp(38));
		m.postTranslate(w / 2f, cy);
		g.setLocalMatrix(m);
		glow.setShader(g);
	}

	@Override
	protected void onDraw(@NonNull Canvas c) {
		int w = getWidth(), h = getHeight(), top = scaleH(h);
		if ((items == null) || items.isEmpty() || (per <= 0)) return;
		c.drawRect(0, 0, w, h, shade);
		float mid = w / 2f, step = per / TICKS, base = top - dp(8), d1 = dp(1);
		int from = (int) Math.floor((pos - mid / per) * TICKS), to = (int) Math.ceil((pos + mid / per) * TICKS);
		boolean wraps = wraps();
		int last = (items.size() - 1) * TICKS;
		for (int i = from; i <= to; i++) {
			if (!wraps && ((i < -TICKS / 2) || (i > last + TICKS / 2))) continue;
			float x = mid + (i - pos * TICKS) * step, edge = 1f - Math.abs(x - mid) / mid;
			boolean big = Math.floorMod(i, TICKS) == 0;
			float a = Math.min(1f, Math.max(0f, edge) * 2.6f) * (big ? .85f : .38f);
			if (a <= .01f) continue;
			tick.setColor(YoldaStyle.alpha(accent, a));
			float len = big ? (base - dp(4)) : (base - dp(4)) * .56f;
			c.drawRoundRect(x - d1 * .6f, base - len, x + d1 * .6f, base, d1, d1, tick);
		}
		c.drawRect(mid - dp(38), 0, mid + dp(38), top, glow);
		tick.setColor(accent);
		c.drawRoundRect(mid - dp(3) / 2f, dp(1), mid + dp(3) / 2f, base + dp(4), dp(2), dp(2), tick);
	}

	@Override
	public boolean onInterceptTouchEvent(MotionEvent e) {
		switch (e.getActionMasked()) {
			case MotionEvent.ACTION_DOWN -> begin(e);
			case MotionEvent.ACTION_MOVE -> {
				if (Math.abs(e.getX() - downX) > slop) return grab(e);
			}
		}
		return drag;
	}

	private void begin(MotionEvent e) {
		downX = e.getX();
		drag = false;
		if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true); // ana sayfa sayfa değiştirmesin
	}

	private boolean grab(MotionEvent e) {
		if ((items == null) || (items.size() < 2)) return false;
		stop();
		drag = true;
		downX = e.getX();
		downPos = pos;
		speed = VelocityTracker.obtain();
		return true;
	}

	@SuppressLint("ClickableViewAccessibility")
	@Override
	public boolean onTouchEvent(MotionEvent e) {
		switch (e.getActionMasked()) {
			case MotionEvent.ACTION_DOWN -> begin(e);
			case MotionEvent.ACTION_MOVE -> {
				if (!drag && (Math.abs(e.getX() - downX) <= slop)) return true;
				if (!drag && !grab(e)) return true;
				if (speed != null) speed.addMovement(e);
				move(bound(downPos - (e.getX() - downX) / per, .35f));
			}
			case MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
				if (!drag) return true;
				drag = false;
				float v = 0;
				if (speed != null) {
					speed.computeCurrentVelocity(1000);
					v = speed.getXVelocity();
					speed.recycle();
					speed = null;
				}
				if (e.getActionMasked() == MotionEvent.ACTION_CANCEL) {
					String c = cur;
					cur = "";
					show(items, c); // çalana geri dön
					return true;
				}
				float fling = Math.max(-3f, Math.min(3f, -v / per * .16f));
				YoldaStyle.haptic(this);
				tune(Math.round(bound(pos + fling, 0)));
			}
		}
		return true;
	}

	private float bound(float p, float extra) {
		return wraps() ? p : Math.max(-extra, Math.min(items.size() - 1 + extra, p));
	}

	private int dp(int v) {
		return Math.round(v * getResources().getDisplayMetrics().density);
	}

	/** Büyük oynatıcıda istasyonun adı, camın üstünde (beyaz logo kutusu ekranın tonunu bozuyordu; kullanıcı onayı 28 Ara). */
	public static final class Badge extends FrameLayout {
		private final TextView word;

		/** En uzun sözcük bir satıra sığsın: "dina / mo.fm" diye ortasından bölünüyordu. */
		@Override
		protected void onSizeChanged(int w, int h, int ow, int oh) {
			super.onSizeChanged(w, h, ow, oh);
			float d = getResources().getDisplayMetrics().density, room = w - 20 * d;
			if (room <= 0) return;
			Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
			p.setTypeface(Typeface.DEFAULT_BOLD);
			p.setTextSize(22 * d);
			float longest = 1;
			for (String s : word.getText().toString().split("\\s+")) longest = Math.max(longest, p.measureText(s));
			int max = Math.max(9, Math.min(22, (int) (22 * room / longest)));
			post(() -> androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(word, 8, max, 1, android.util.TypedValue.COMPLEX_UNIT_DIP));
		}

		public Badge(Context ctx, PlayableItem pi) {
			super(ctx);
			GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{0x3DFFFFFF, 0x1FFFFFFF});
			g.setCornerRadius(24 * getResources().getDisplayMetrics().density);
			g.setStroke(Math.max(1, Math.round(getResources().getDisplayMetrics().density)), 0x66FFFFFF);
			YoldaGlass.paint(this, g);
			word = YoldaKit.whole(new TextView(ctx));
			String n = pretty(pi.getName());
			word.setText((n.length() <= 14) ? n.replace(' ', '\n') : n);
			word.setTextColor(0xFFFFFFFF);
			word.setTypeface(Typeface.DEFAULT_BOLD);
			word.setGravity(Gravity.CENTER);
			word.setIncludeFontPadding(false);
			word.setMaxLines(3);
			androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(word, 8, 22, 1, android.util.TypedValue.COMPLEX_UNIT_DIP);
			int m = Math.round(9 * getResources().getDisplayMetrics().density);
			LayoutParams wl = new LayoutParams(-1, -1);
			wl.setMargins(m, m, m, m);
			addView(word, wl);
		}
	}

	private static final java.util.Locale TR = new java.util.Locale("tr", "TR");

	/** Dizindeki adlar gelişigüzel yazılı: "JOY TÜRK TURKEY" → "Joy Türk", "DamarTurk FM" → "Damar Turk FM", "KRAL FM (128k)" → "Kral FM". */
	@NonNull
	public static String pretty(@Nullable String name) {
		if (name == null) return "";
		String s = name.replaceAll("[(\\[].*?[)\\]]", " ").replaceAll("(?i)\\b\\d+\\s*k(bps|bit/s)?\\b", " ")
				.replaceAll("(?<=\\p{Ll}{2})(?=\\p{Lu}\\p{Ll}{2})", " ").replaceAll("[\\s_]+", " ").trim();
		String cut = s.replaceAll("(?iu)[\\s\\-,|]+(turkey|türkiye|turkiye)$", "").trim();
		if (!cut.isEmpty() && !cut.equalsIgnoreCase("radio") && !cut.equalsIgnoreCase("radyo") && !cut.equalsIgnoreCase("virgin radio")) s = cut;
		StringBuilder b = new StringBuilder();
		for (String w : s.split(" ")) {
			if (b.length() > 0) b.append(' ');
			b.append(word(w));
		}
		return (b.length() == 0) ? name : b.toString();
	}

	/** Bütünü büyük harfle yazılmış sözcük küçültülür; kısaltmalar (FM, TRT, NTV) kalır. */
	private static String word(String w) {
		if ((w.length() < 3) || !w.equals(w.toUpperCase(TR)) && !w.equals(w.toUpperCase(java.util.Locale.ROOT))) return w;
		if (!w.matches("(?u).*[AEIİOÖUÜ].*") || !w.matches("\\p{L}+")) return w;
		boolean tr = w.matches("(?u).*[İŞĞÜÖÇ].*");
		return w.charAt(0) + w.substring(1).toLowerCase(tr ? TR : java.util.Locale.ROOT);
	}
}
