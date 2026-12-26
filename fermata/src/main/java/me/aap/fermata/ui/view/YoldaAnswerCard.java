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
 * Merhaba Yolda yanıt kartı: sorduğun ("Sen: …") ve Gemini'nin yanıtı çalışma alanının üstünde cam kartta. Kısa
 * bildirim (toast) gibi kaybolmaz: yanıt okunurken durur, okuma bitince birkaç saniye sonra kendiliğinden kapanır.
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
	private final Runnable tick = new Runnable() {
		@Override
		public void run() {
			if (getParent() == null) return;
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

	private YoldaAnswerCard(MainActivityDelegate a) {
		super(a.getContext());
		this.a = a;
		Context ctx = getContext();
		setOrientation(VERTICAL);
		setPadding(dp(20), dp(10), dp(12), dp(8));
		setBackground(YoldaStyle.menuPanel(ctx));
		setElevation(dp(45));
		setClickable(true); // arkasına dokunuş geçmesin
		setContentDescription("Merhaba Yolda yanıtı");

		LinearLayout head = new LinearLayout(ctx);
		head.setGravity(Gravity.CENTER_VERTICAL);
		ImageView mic = new ImageView(ctx);
		mic.setImageResource(R.drawable.yi_mic);
		mic.setImageTintList(ColorStateList.valueOf(YoldaStyle.signal(getContext())));
		head.addView(mic, new LayoutParams(dp(18), dp(18)));
		question = text(ctx, 16, false, 0xCCFFFFFF);
		question.setMaxLines(2); // dik telefonda soru yarım kalıyordu
		question.setEllipsize(TextUtils.TruncateAt.END);
		question.setPadding(dp(8), 0, dp(8), 0);
		head.addView(question, new LayoutParams(0, -2, 1f));
		stop = button(ctx, R.drawable.stop, "Okumayı durdur", v -> YoldaSpeak.stop());
		head.addView(stop, new LayoutParams(dp(50), dp(50)));
		head.addView(button(ctx, R.drawable.yi_mic, "Devam et: yeniden sor", v -> {
			close();
			a.startVoiceAssistant();
		}), new LayoutParams(dp(50), dp(50)));
		head.addView(button(ctx, R.drawable.yi_close, "Yanıtı kapat", v -> {
			YoldaSpeak.stop();
			close();
		}), new LayoutParams(dp(50), dp(50)));
		addView(head);

		ScrollView sv = new ScrollView(ctx);
		sv.setVerticalScrollBarEnabled(false);
		answer = text(ctx, 21, false, 0xFFFFFFFF);
		answer.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
		answer.setLineSpacing(0, 1.12f);
		answer.setPadding(dp(2), dp(4), dp(6), 0);
		sv.addView(answer);
		addView(sv, new LayoutParams(-1, -2, 1f)); // uzun yanıt kayar, dalga hep altta kalır
		scroll = sv;
		wave = new YoldaVoiceWave(ctx);
		wave.setMode(YoldaVoiceWave.THINK);
		addView(wave, new LayoutParams(-1, dp(46)));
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
			c = new YoldaAnswerCard(a);
			cl.addView(c, c.params(cl));
			c.setAlpha(0f);
			c.setTranslationY(-c.dp(40));
			c.animate().alpha(1f).translationY(0f).setDuration(320).setInterpolator(new android.view.animation.DecelerateInterpolator(2f)).start();
		}
		if (q != null) c.question.setText("Sen: “" + q + "”");
		c.answered = (ans != null);
		c.answer.setText((ans != null) ? ans : "Düşünüyorum…");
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

	private void close() {
		if (YoldaSpeak.wordListener == words) YoldaSpeak.wordListener = null;
		removeCallbacks(tick);
		animate().alpha(0f).setDuration(160).withEndAction(() -> {
			if (getParent() instanceof ViewGroup g) g.removeView(this);
		}).start();
	}

	/** v5'te çalışma alanının üstünde (sütunun üstüne binmez); değilse ekranın üstünde ortada. */
	private ConstraintLayout.LayoutParams params(ConstraintLayout cl) {
		ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT);
		lp.matchConstraintMaxWidth = dp(640);
		lp.matchConstraintMaxHeight = Math.round(cl.getHeight() * 0.6f);
		View body = cl.findViewById(R.id.body_layout);
		if (YoldaStyle.v5 && (body != null)) {
			lp.startToStart = lp.endToEnd = lp.topToTop = R.id.body_layout;
			lp.topMargin = dp(14);
		} else {
			lp.startToStart = lp.endToEnd = lp.topToTop = ConstraintLayout.LayoutParams.PARENT_ID;
			lp.topMargin = YoldaStyle.cutoutTop(getContext()) + dp(14);
		}
		lp.leftMargin = lp.rightMargin = dp(16);
		return lp;
	}

	private ImageView button(Context ctx, int icon, String desc, OnClickListener click) {
		ImageView b = new ImageView(ctx);
		b.setImageResource(icon);
		b.setImageTintList(ColorStateList.valueOf(0xFFFFFFFF));
		b.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
		int p = dp(14);
		b.setPadding(p, p, p, p);
		b.setContentDescription(desc);
		TypedValue tv = new TypedValue();
		ctx.getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, tv, true);
		b.setBackgroundResource(tv.resourceId);
		b.setClickable(true);
		b.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			click.onClick(v);
		});
		return b;
	}

	private TextView text(Context ctx, float sp, boolean bold, int color) {
		TextView v = new TextView(ctx);
		v.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
		v.setTextColor(color);
		if (bold) v.setTypeface(Typeface.DEFAULT_BOLD);
		return v;
	}

	private int dp(float v) {
		return Math.round(v * getResources().getDisplayMetrics().density);
	}
}
