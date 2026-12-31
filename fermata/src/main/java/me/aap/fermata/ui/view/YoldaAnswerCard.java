package me.aap.fermata.ui.view;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;

import me.aap.fermata.R;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.fragment.YoldaSpeak;

/**
 * Merhaba Yolda yanıtı: dinleme sahnesinin ({@link VoiceGlowView}) devamı. Sayfa çekik kalır, yanıt büyük yazıyla aynı
 * dalganın üstünde okunur; kutu yok (yüzen kutunun arkasından kartların kenarı görünüyordu, telefon görüntüsü 27 Ara).
 * Harita ya da video açıkken ekran kapanmasın diye üstte dolu, küçük bir kart olur.
 * Kısa bildirim gibi kaybolmaz: yanıt okunurken durur, okuma bitince birkaç saniye sonra kendiliğinden kapanır.
 * Düğmeler: 🎤 Devam et (yeniden sor), ■ Durdur (okumayı kes), ✕ Kapat.
 */
public final class YoldaAnswerCard extends LinearLayout {
	private static final long STAY_MS = 9000;
	private final MainActivityDelegate a;
	private final TextView question, answer;
	private final ImageView stop;
	private final YoldaVoiceWave wave;
	private final ScrollView scroll;
	private int lit = Integer.MAX_VALUE;
	private final java.util.function.IntConsumer words = this::word;
	private long idleSince, shownAt;
	private boolean answered;
	/** Dinlemenin devamı olan kutusuz sahne mi (değilse üstte küçük kart). */
	private final boolean scene;
	private final int inset, pageId;
	/** Sahne açıkken çekilen sayfa. */
	@Nullable
	private View page;
	private final android.graphics.Paint veil = new android.graphics.Paint();
	private final Runnable tick = new Runnable() {
		@Override
		public void run() {
			if (getParent() == null) return;
			if (scene && (a.getActiveFragmentId() != pageId)) { // sol sütundan başka sayfa açıldı: sayfa görünsün
				close();
				return;
			}
			boolean sp = YoldaSpeak.isSpeaking();
			stop.setVisibility(sp ? VISIBLE : GONE);
			wave.setMode(!answered ? YoldaVoiceWave.THINK : (sp ? YoldaVoiceWave.SPEAK : YoldaVoiceWave.REST));
			if (answered && !sp && (lit != Integer.MAX_VALUE)) light(Integer.MAX_VALUE); // okuma bitti: hepsi parlak
			long now = android.os.SystemClock.elapsedRealtime();
			if (!answered && (now - shownAt > 30_000)) { // yanıt hiç gelmedi: takılı kalmasın
				close();
				return;
			}
			if (!answered || sp) idleSince = now;
			else if (now - idleSince > STAY_MS) {
				close();
				return;
			}
			postDelayed(this, 300);
		}
	};

	private YoldaAnswerCard(MainActivityDelegate a, ConstraintLayout host) {
		super(a.getContext());
		this.a = a;
		Context ctx = getContext();
		android.util.DisplayMetrics dm = getResources().getDisplayMetrics();
		boolean land = dm.widthPixels > dm.heightPixels;
		pageId = a.getActiveFragmentId();
		scene = asScene(a);
		inset = scene ? a.voiceInset(host) : 0;
		setOrientation(VERTICAL);
		setWillNotDraw(false);
		if (scene) setPadding(inset + dp((inset > 0) ? 26 : 22), land ? dp(18) : Math.round(dm.heightPixels * .3f), dp(20), dp(18));
		else {
			setPadding(dp(20), dp(10), dp(12), dp(8));
			setBackground(plate());
			setElevation(dp(45));
		}
		if (scene) setElevation(dp(40));
		setClickable(true); // arkasına dokunuş geçmesin
		setContentDescription("Merhaba Yolda yanıtı");

		LinearLayout head = new LinearLayout(ctx);
		head.setGravity(Gravity.CENTER_VERTICAL);
		View dot = new View(ctx); // dinlemedeki durum noktası; mikrofon simgesi yandaki düğmeyle karışıyordu
		android.graphics.drawable.GradientDrawable od = new android.graphics.drawable.GradientDrawable();
		od.setShape(android.graphics.drawable.GradientDrawable.OVAL);
		od.setColor((YoldaMetal.on(ctx) ? YoldaMetal.tone(ctx).hi() : YoldaAiGlow.colors(YoldaStyle.current(ctx))[0]) | 0xFF000000);
		dot.setBackground(od);
		head.addView(dot, new LayoutParams(dp(9), dp(9)));
		question = text(ctx, 16, false, 0xCCFFFFFF);
		question.setMaxLines(2); // dik telefonda soru yarım kalıyordu
		question.setEllipsize(TextUtils.TruncateAt.END);
		question.setPadding(dp(10), 0, dp(8), 0);
		head.addView(question, new LayoutParams(0, -2, 1f));
		stop = button(ctx, R.drawable.stop, "Okumayı durdur", v -> YoldaSpeak.stop());
		head.addView(stop, disc());
		head.addView(button(ctx, R.drawable.yi_mic, "Devam et: yeniden sor", v -> {
			close();
			a.startVoiceAssistant();
		}), disc());
		head.addView(button(ctx, R.drawable.yi_close, "Yanıtı kapat", v -> {
			YoldaSpeak.stop();
			me.aap.fermata.ui.fragment.YoldaVoice.dropPending(); // "Düşünüyorum…" derken kapatılınca yanıt gelip kartı yeniden açıyordu
			close();
		}), disc());
		addView(head);

		ScrollView sv = new ScrollView(ctx) {
			@Override
			protected void onMeasure(int w, int h) { // uzun yanıt kayar; dalgaya hep yer kalır
				if (scene) h = MeasureSpec.makeMeasureSpec(Math.round(MeasureSpec.getSize(h) * .7f), MeasureSpec.AT_MOST);
				super.onMeasure(w, h);
			}
		};
		sv.setVerticalScrollBarEnabled(false);
		answer = text(ctx, 21, false, 0xFFFFFFFF);
		answer.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
		answer.setLineSpacing(0, 1.12f);
		answer.setPadding(scene ? 0 : dp(2), dp(4), dp(6), 0);
		if (scene) {
			answer.setLineSpacing(0, 1.08f);
			answer.setShadowLayer(dp(8), 0, dp(1), 0x99000000);
		}
		sv.addView(answer);
		addView(sv, scene ? new LayoutParams(-1, -2) : new LayoutParams(-1, -2, 1f));
		scroll = sv;
		wave = new YoldaVoiceWave(ctx);
		wave.setMode(YoldaVoiceWave.THINK);
		addView(wave, scene ? new LayoutParams(-1, 0, 1f) : new LayoutParams(-1, dp(46)));
		sv.setOnTouchListener((v, e) -> {
			idleSince = android.os.SystemClock.elapsedRealtime(); // okurken kapanmasın
			return false;
		});
	}

	/** Soru sorulunca (yanıt null: "Düşünüyorum…") ve yanıt gelince çağrılır. */
	public static void show(MainActivityDelegate a, @Nullable String q, @Nullable String ans) {
		View host = a.findViewById(R.id.main_activity);
		if (!(host instanceof ConstraintLayout cl)) return;
		YoldaAnswerCard c = find(cl);
		if (c == null) {
			c = new YoldaAnswerCard(a, cl);
			cl.addView(c, c.params(cl));
			c.setAlpha(0f);
			c.setTranslationY(c.scene ? 0 : -c.dp(40));
			c.animate().alpha(1f).translationY(0f).setDuration(320).setInterpolator(new android.view.animation.DecelerateInterpolator(2f)).start();
		}
		if (q != null) c.question.setText("Sen: “" + q + "”");
		c.answered = (ans != null);
		String was = c.answer.getText().toString();
		c.answer.setText((ans != null) ? ans : "Düşünüyorum…");
		if (c.scene) c.answer.setTextSize(c.sizeFor(c.answer.length()));
		if ((ans != null) && !ans.equals(was) && YoldaMotion.motionOn()) { // yanıt yumuşakça yükselir
			c.answer.setAlpha(0f);
			c.answer.setTranslationY(c.dp(16));
			c.answer.animate().alpha(1f).translationY(0f).setDuration(360).setInterpolator(new android.view.animation.DecelerateInterpolator(2f)).start();
		} else {
			c.answer.setAlpha(1f);
			c.answer.setTranslationY(0f);
		}
		c.scroll.scrollTo(0, 0);
		c.answer.setTextColor((ans != null) ? 0xFFFFFFFF : 0x99FFFFFF);
		c.lit = Integer.MAX_VALUE;
		c.wave.setMode((ans != null) ? YoldaVoiceWave.SPEAK : YoldaVoiceWave.THINK);
		YoldaSpeak.wordListener = c.words;
		c.idleSince = android.os.SystemClock.elapsedRealtime();
		if (q != null) c.shownAt = c.idleSince;
		c.removeCallbacks(c.tick);
		c.post(c.tick);
	}

	public static void hide(MainActivityDelegate a) {
		View host = a.findViewById(R.id.main_activity);
		if (host instanceof ConstraintLayout cl) {
			YoldaAnswerCard c = find(cl);
			if (c != null) c.close();
		}
	}

	/** Yeniden dinleniyor: yanıtını bekleyen kart kapanır (yanıtlanmış kart durur). */
	public static void hideWaiting(MainActivityDelegate a) {
		View host = a.findViewById(R.id.main_activity);
		if (!(host instanceof ConstraintLayout cl)) return;
		YoldaAnswerCard c = find(cl);
		if ((c != null) && !c.answered) c.close();
	}

	@Nullable
	private static YoldaAnswerCard find(ViewGroup g) {
		for (int i = 0; i < g.getChildCount(); i++) if (g.getChildAt(i) instanceof YoldaAnswerCard c) return c;
		return null;
	}

	/** Okunan kelimeye kadar parlak, sonrası soluk; okunan satır görünür kalır. */
	private void word(int end) {
		CharSequence t = answer.getText();
		if (!answered || (getParent() == null) || !t.toString().equals(YoldaSpeak.spokenText)) return;
		light(Math.min(end, t.length()));
		android.text.Layout l = answer.getLayout();
		if (l == null) return;
		int line = l.getLineForOffset(Math.max(0, Math.min(end, t.length()) - 1)), y = l.getLineBottom(line) + answer.getPaddingTop();
		if (y > scroll.getScrollY() + scroll.getHeight() - dp(6)) scroll.smoothScrollTo(0, l.getLineTop(line));
	}

	private void light(int end) {
		lit = end;
		String s = answer.getText().toString();
		if (end >= s.length()) {
			answer.setText(s);
			return;
		}
		android.text.SpannableString sp = new android.text.SpannableString(s);
		sp.setSpan(new android.text.style.ForegroundColorSpan(0x8CFFFFFF), end, s.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
		answer.setText(sp);
	}

	/** Harita, video ve büyük oynatıcı yanıt yüzünden kapanmaz: orada küçük kart. */
	private static boolean asScene(MainActivityDelegate a) {
		if (!YoldaStyle.glassActive || (a.getActiveFragmentId() == R.id.yolda_nav_fragment)) return false;
		BodyLayout b = a.getBody();
		return (b != null) && b.isFrameMode() && !YoldaNowPlaying.isShown(a);
	}

	/** Kısa yanıt büyük, uzun yanıt okunur ama sığacak boyda. */
	private float sizeFor(int len) {
		android.util.DisplayMetrics dm = getResources().getDisplayMetrics();
		boolean land = dm.widthPixels > dm.heightPixels;
		if (len <= 110) return land ? 28 : 25;
		return (len <= 220) ? (land ? 24 : 22) : 20;
	}

	/** Küçük kartın dolu zemini: arkasındaki yazı ve duvar kâğıdı karışmasın. */
	private android.graphics.drawable.Drawable plate() {
		int b = YoldaStyle.current(getContext()).base;
		android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable(
				android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
				new int[]{androidx.core.graphics.ColorUtils.blendARGB(b, 0xFFFFFFFF, .12f) | 0xFF000000, b | 0xFF000000});
		g.setCornerRadius(dp(28));
		g.setStroke(Math.max(1, dp(1)), 0x47FFFFFF);
		return g;
	}

	boolean holdsPage() {
		return page != null;
	}

	@Override
	protected void onAttachedToWindow() {
		super.onAttachedToWindow();
		if (!scene) return;
		page = a.getBody();
		if (page != null) page.animate().alpha(0f).setDuration(200).start();
	}

	@Override
	protected void onDetachedFromWindow() {
		super.onDetachedFromWindow();
		removeCallbacks(tick);
		if (YoldaSpeak.wordListener == words) YoldaSpeak.wordListener = null;
		pageBack();
	}

	private void pageBack() {
		View b = page;
		page = null;
		if ((b != null) && !VoiceGlowView.held(getParent(), this)) VoiceGlowView.bringBack(b);
	}

	/** Sohbet sürüyor, yeni dinleme açıldı: yanıt çekilir, sayfa çekik kalır. */
	static void handOver(ViewGroup host) {
		YoldaAnswerCard c = find(host);
		if ((c != null) && c.scene) c.close();
	}

	@Override
	protected void onSizeChanged(int w, int h, int ow, int oh) {
		super.onSizeChanged(w, h, ow, oh);
		if (scene && (h > 0)) veil.setShader(VoiceGlowView.veil(getContext(), inset, h));
	}

	@Override
	protected void onDraw(@androidx.annotation.NonNull android.graphics.Canvas c) {
		super.onDraw(c);
		if (scene) c.drawRect(inset, 0, getWidth(), getHeight(), veil);
	}

	private LayoutParams disc() {
		LayoutParams lp = new LayoutParams(dp(scene ? 52 : 50), dp(scene ? 52 : 50));
		if (scene) lp.leftMargin = dp(10);
		return lp;
	}

	private void close() {
		if (YoldaSpeak.wordListener == words) YoldaSpeak.wordListener = null;
		removeCallbacks(tick);
		pageBack();
		animate().alpha(0f).setDuration(160).withEndAction(() -> {
			if (getParent() instanceof ViewGroup g) g.removeView(this);
		}).start();
	}

	/** v5'te çalışma alanının üstünde (sütunun üstüne binmez); değilse ekranın üstünde ortada. */
	private ConstraintLayout.LayoutParams params(ConstraintLayout cl) {
		if (scene) {
			ConstraintLayout.LayoutParams f = new ConstraintLayout.LayoutParams(0, 0);
			f.startToStart = f.endToEnd = f.topToTop = f.bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID;
			return f;
		}
		ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT);
		lp.matchConstraintMaxWidth = dp(760);
		lp.matchConstraintMaxHeight = Math.round(cl.getHeight() * 0.6f);
		View body = cl.findViewById(R.id.body_layout);
		if (YoldaStyle.v5(getContext()) && (body != null)) {
			lp.startToStart = lp.endToEnd = lp.topToTop = R.id.body_layout;
			lp.topMargin = dp(14);
		} else {
			lp.startToStart = lp.endToEnd = lp.topToTop = ConstraintLayout.LayoutParams.PARENT_ID;
			lp.topMargin = YoldaStyle.cutoutTop(getContext()) + dp(14);
		}
		lp.leftMargin = lp.rightMargin = dp(8); // alt çubuk ve kartlarla aynı hiza
		return lp;
	}

	private ImageView button(Context ctx, int icon, String desc, OnClickListener click) {
		ImageView b = new ImageView(ctx);
		b.setImageResource(icon);
		b.setImageTintList(ColorStateList.valueOf(0xFFFFFFFF));
		b.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
		int p = dp(15);
		b.setPadding(p, p, p, p);
		b.setContentDescription(desc);
		TypedValue tv = new TypedValue();
		ctx.getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, tv, true);
		if (scene) {
			android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable();
			g.setCornerRadius(dp(99));
			g.setColor(0x1FFFFFFF);
			g.setStroke(Math.max(1, dp(1)), 0x38FFFFFF);
			YoldaGlass.paint(b, g);
		} else b.setBackgroundResource(tv.resourceId);
		b.setClickable(true);
		b.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			click.onClick(v);
		});
		return b;
	}

	private TextView text(Context ctx, float sp, boolean bold, int color) {
		TextView v = YoldaKit.whole(new TextView(ctx));
		v.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
		v.setTextColor(color);
		if (bold) v.setTypeface(Typeface.DEFAULT_BOLD);
		return v;
	}

	private int dp(float v) {
		return Math.round(v * getResources().getDisplayMetrics().density);
	}
}
