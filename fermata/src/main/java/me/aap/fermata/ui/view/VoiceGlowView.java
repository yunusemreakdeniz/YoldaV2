package me.aap.fermata.ui.view;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.style.CharacterStyle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;
import java.util.function.Consumer;

/**
 * Sesli asistan (tasarım 26 Ara, "Işık dalgası"): pencere ve kutu yok. Sayfa çekilir, zeminin üstünde sesinle kabaran
 * ışık dalgası ({@link YoldaVoiceWave}) akar; söylediğin kelimeler büyük yazıyla tek tek belirir. Araçta sol sütun
 * olduğu gibi kalır. Komut anlaşılınca dalga yatışır, söylenen küçülür ve ne yapıldığı çizilen onay halkasıyla yazılır.
 */
public class VoiceGlowView extends FrameLayout {
	private final Paint scrim = new Paint();
	private final float d;
	private final int accent;
	private final boolean land;
	private int leftInset;
	public final TextView status;
	/** İçeriğin tamamı (testler ekrana sığdığını ölçer). */
	public final LinearLayout pill;
	private final TextView transcript;
	private final LinearLayout resultRow;
	private final TextView result;
	private final Tick tick;
	private final YoldaVoiceWave wave;
	private final HorizontalScrollView chipsScroll;
	/** Açıkken çekilen sayfa; kapanınca geri gelir. */
	@Nullable
	private View page;
	/** Dikeyde altta duran "Merhaba Yolda" çubuğu: dinlerken çekilir. */
	@Nullable
	private View bar;
	/** Örnek komuta dokununca (komut olarak çalıştırılır). */
	@Nullable
	public Consumer<String> onSuggestion;
	/** Kapat düğmesi. */
	@Nullable
	public Runnable onCancel;

	public VoiceGlowView(Context ctx, YoldaStyle.Theme t, TextView transcript) {
		this(ctx, t, transcript, null);
	}

	public VoiceGlowView(Context ctx, YoldaStyle.Theme t, TextView transcript, @Nullable List<String> suggestions) {
		super(ctx);
		setWillNotDraw(false);
		setClickable(true);
		this.transcript = transcript;
		android.util.DisplayMetrics dm = getResources().getDisplayMetrics();
		d = dm.density;
		land = dm.widthPixels > dm.heightPixels;
		accent = YoldaMetal.on(ctx) ? YoldaMetal.tone(ctx).hi() : YoldaAiGlow.colors(t)[0];

		pill = new LinearLayout(ctx);
		pill.setOrientation(LinearLayout.VERTICAL);

		// Üst satır: durum noktası + durum + kapat
		LinearLayout top = new LinearLayout(ctx);
		top.setGravity(Gravity.CENTER_VERTICAL);
		View dot = new View(ctx);
		GradientDrawable sd = new GradientDrawable();
		sd.setShape(GradientDrawable.OVAL);
		sd.setColor(accent | 0xFF000000);
		dot.setBackground(sd);
		top.addView(dot, new LinearLayout.LayoutParams(dp(9), dp(9)));
		status = text(ctx, "Dinliyorum", 16, true);
		status.setTextColor(accent | 0xFF000000);
		status.setSingleLine(true);
		status.setEllipsize(TextUtils.TruncateAt.END);
		status.setPadding(dp(10), 0, dp(8), 0);
		top.addView(status, new LinearLayout.LayoutParams(0, -2, 1f));
		ImageView close = new ImageView(ctx);
		close.setImageResource(me.aap.fermata.R.drawable.yi_close);
		close.setImageTintList(ColorStateList.valueOf(0xFFFFFFFF));
		int cp = dp(15);
		close.setPadding(cp, cp, cp, cp);
		GradientDrawable cb = new GradientDrawable();
		cb.setCornerRadius(999 * d);
		cb.setColor(0x1FFFFFFF);
		cb.setStroke(Math.max(1, dp(1)), 0x38FFFFFF);
		YoldaGlass.paint(close, cb);
		close.setContentDescription("Sesli asistanı kapat");
		close.setOnClickListener(v -> {
			if (onCancel != null) onCancel.run();
		});
		top.addView(close, new LinearLayout.LayoutParams(dp(52), dp(52)));
		pill.addView(top);

		// Söylenen (canlı): yeni gelen kelimeler belirir
		if (transcript.getParent() instanceof ViewGroup g) g.removeView(transcript);
		transcript.setTextColor(0xFFFFFFFF);
		transcript.setTextSize(land ? 34 : 30);
		transcript.setGravity(Gravity.START);
		transcript.setMaxLines(land ? 2 : 4);
		transcript.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
		transcript.setLetterSpacing(-.015f);
		transcript.setLineSpacing(0f, 1.05f);
		transcript.setShadowLayer(8 * d, 0, d, 0x99000000);
		transcript.setPadding(0, dp(4), dp(8), 0);
		transcript.addTextChangedListener(new Reveal());
		pill.addView(transcript, new LinearLayout.LayoutParams(-1, -2));

		// Sonuç: çizilen halka ve onay + ne yapıldığı
		resultRow = new LinearLayout(ctx);
		resultRow.setGravity(Gravity.CENTER_VERTICAL);
		resultRow.setVisibility(GONE);
		tick = new Tick(ctx);
		resultRow.addView(tick, new LinearLayout.LayoutParams(dp(52), dp(52)));
		result = text(ctx, "", land ? 28 : 24, true);
		result.setMaxLines(land ? 2 : 4);
		result.setEllipsize(TextUtils.TruncateAt.END);
		result.setPadding(dp(16), 0, 0, 0);
		resultRow.addView(result, new LinearLayout.LayoutParams(0, -2, 1f));
		LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, -2);
		rlp.topMargin = dp(12);
		pill.addView(resultRow, rlp);

		wave = new YoldaVoiceWave(ctx);
		pill.addView(wave, new LinearLayout.LayoutParams(-1, 0, 1f));

		// Örnek komutlar
		LinearLayout chips = new LinearLayout(ctx);
		if (suggestions != null) for (String s : suggestions) {
			TextView c = text(ctx, s, 16, false);
			c.setGravity(Gravity.CENTER);
			c.setSingleLine(true);
			c.setPadding(dp(18), 0, dp(18), 0);
			GradientDrawable g = new GradientDrawable();
			g.setCornerRadius(999 * d);
			g.setColor(0x1FFFFFFF);
			g.setStroke(Math.max(1, dp(1)), 0x38FFFFFF);
			YoldaGlass.paint(c, g);
			c.setContentDescription("Söyle: " + s);
			c.setOnClickListener(v -> {
				YoldaStyle.haptic(v);
				if (onSuggestion != null) onSuggestion.accept(s);
			});
			LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, dp(50));
			lp.rightMargin = dp(10);
			chips.addView(c, lp);
		}
		chipsScroll = new HorizontalScrollView(ctx);
		chipsScroll.setHorizontalScrollBarEnabled(false);
		chipsScroll.addView(chips);
		if (chips.getChildCount() > 0) pill.addView(chipsScroll, new LinearLayout.LayoutParams(-1, -2));

		addView(pill, panelLp());
		setAlpha(0f);
		pill.setTranslationY(22 * d);
	}

	/** Araçta sol menünün sağ kenarı (px): menü kararmaz, asistan sağında kalır. 0: menü yok (telefon). */
	public void setLeftInset(int px) {
		px = Math.max(0, px);
		if (px == leftInset) return;
		leftInset = px;
		pill.setLayoutParams(panelLp());
		shade();
		invalidate();
	}

	private LayoutParams panelLp() {
		LayoutParams lp = new LayoutParams(-1, land ? -1 : Math.round(getResources().getDisplayMetrics().heightPixels * .62f), Gravity.BOTTOM);
		lp.leftMargin = leftInset + dp((leftInset > 0) ? 26 : 22);
		lp.rightMargin = dp(20);
		lp.topMargin = dp(18);
		lp.bottomMargin = dp(18);
		return lp;
	}

	@Override
	protected void onAttachedToWindow() {
		super.onAttachedToWindow();
		animate().alpha(1f).setDuration(220).start();
		pill.animate().translationY(0f).setDuration(420).setInterpolator(new DecelerateInterpolator(2.2f)).start();
		if (getParent() instanceof ViewGroup g) page = g.findViewById(me.aap.fermata.R.id.body_layout);
		if (page != null) page.animate().alpha(0f).setDuration(220).start(); // sayfa çekilir, zemin ve dalga kalır
		if ((leftInset == 0) && (getParent() instanceof ViewGroup g)) { // dikeyde alttaki "Dinliyorum…" çubuğu örnek komutların arkasından görünüyordu
			bar = bar(g);
			if (bar != null) bar.animate().alpha(0f).setDuration(160).start();
		}
		if (getParent() instanceof ViewGroup g) YoldaAnswerCard.handOver(g); // önceki yanıt yerini dinlemeye bırakır
	}

	@Override
	protected void onDetachedFromWindow() {
		super.onDetachedFromWindow();
		pageBack();
	}

	/** Sayfa geri gelir (kapanırken; görünüm kalksa da kaldırılsa da). */
	private void pageBack() {
		View l = bar;
		bar = null;
		if ((l != null) && !anotherBar(getParent())) bringBack(l);
		View b = page;
		page = null;
		if (b == null) return;
		if (held(getParent(), this)) return; // yerine yeni dinleme ya da yanıt açıldı: sayfa çekik kalır
		bringBack(b);
	}

	@Nullable
	private static View bar(ViewGroup g) {
		for (int i = 0; i < g.getChildCount(); i++) if (g.getChildAt(i) instanceof YoldaPageBar b) return b;
		return null;
	}

	/** Yerine açılan yeni dinleme çubuğu gizli tutuyor mu. */
	private boolean anotherBar(@Nullable android.view.ViewParent host) {
		if (host instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++)
			if ((g.getChildAt(i) instanceof VoiceGlowView v) && (v != this) && (v.bar != null)) return true;
		return false;
	}

	/** Sayfayı başka bir asistan sahnesi (dinleme ya da yanıt) çekili tutuyor mu. */
	static boolean held(@Nullable android.view.ViewParent host, @Nullable View except) {
		if (!(host instanceof ViewGroup g)) return false;
		for (int i = 0; i < g.getChildCount(); i++) {
			View c = g.getChildAt(i);
			if (c == except) continue;
			if ((c instanceof VoiceGlowView v) && (v.page != null)) return true;
			if ((c instanceof YoldaAnswerCard y) && y.holdsPage()) return true;
		}
		return false;
	}

	static void bringBack(View b) {
		b.animate().cancel();
		if (b.isAttachedToWindow() && ValueAnimator.areAnimatorsEnabled()) b.animate().alpha(1f).setDuration(200).start();
		else b.setAlpha(1f);
	}

	/** Sahnenin perdesi: sol sütunun yanında yumuşak başlar (düz bir çizgi görünüyordu), altta ve üstte koyulaşır. */
	static Shader veil(Context ctx, int left, int h) {
		int b = YoldaStyle.current(ctx).base & 0xFFFFFF;
		Shader v = new LinearGradient(0, 0, 0, h, new int[]{b | 0xB8000000, b | 0x94000000, b | 0xD9000000},
				new float[]{0f, .55f, 1f}, Shader.TileMode.CLAMP);
		if (left <= 0) return v;
		Shader m = new LinearGradient(left, 0, left + 56 * ctx.getResources().getDisplayMetrics().density, 0, 0x00000000, 0xFF000000,
				Shader.TileMode.CLAMP);
		return new android.graphics.ComposeShader(v, m, android.graphics.PorterDuff.Mode.DST_IN);
	}

	/** Süren sohbette asistanın son sözü durum satırının altında durur: neye yanıt verdiğin belli olsun. */
	public void setContext(@Nullable String said) {
		if ((said == null) || said.isBlank()) return;
		TextView v = text(getContext(), said.trim(), 17, false);
		v.setTextColor(0xB3FFFFFF);
		v.setMaxLines(2);
		v.setEllipsize(TextUtils.TruncateAt.START);
		v.setPadding(0, dp(2), dp(8), dp(6));
		pill.addView(v, 1, new LinearLayout.LayoutParams(-1, -2));
	}

	/** Kapanış: asistan solarken sayfa aynı anda geri gelir. */
	public void leave(Runnable end) {
		wave.setMode(YoldaVoiceWave.REST);
		pageBack();
		animate().alpha(0f).setDuration(220).withEndAction(end).start();
	}

	/** Anlaşılan komutun sonucu: "TRT Haber açılıyor" (örnek komutlar çekilir, dalga yatışır). */
	public void showResult(@Nullable String text) {
		wave.setMode(YoldaVoiceWave.REST);
		chipsScroll.animate().alpha(0f).setDuration(160).withEndAction(() -> chipsScroll.setVisibility(INVISIBLE)).start();
		boolean bad = (text != null) && (text.startsWith("Anlayamadım") || text.contains("anlaşılamadı"));
		status.setText(bad ? "Anlayamadım" : "Tamam");
		if ((text == null) || text.isEmpty()) return;
		CharSequence said = transcript.getText();
		if ((said != null) && (said.length() > 0)) { // söylenen küçülür, altında ne yapıldığı
			transcript.setText("“" + said.toString().trim() + "”");
			transcript.setTextSize(18);
			transcript.setTypeface(Typeface.DEFAULT);
			transcript.setTextColor(0xB3FFFFFF);
			transcript.setMaxLines(1);
			transcript.setLetterSpacing(0f);
		}
		result.setText(text);
		resultRow.setVisibility(VISIBLE);
		resultRow.setAlpha(0f);
		resultRow.setTranslationY(18 * d);
		resultRow.animate().alpha(1f).translationY(0f).setDuration(300).setInterpolator(new DecelerateInterpolator(2f)).start();
		tick.play(bad);
	}

	/** Testler için: gösterilen sonuç. */
	public CharSequence resultText() {
		return (resultRow.getVisibility() == VISIBLE) ? result.getText() : "";
	}

	public void setLevel(float l) {
		wave.setLevel(l);
	}

	public void setThinking(boolean t) {
		wave.setMode(t ? YoldaVoiceWave.THINK : YoldaVoiceWave.LISTEN);
		if (t) status.setText("Anlıyorum…");
	}

	@Override
	protected void onSizeChanged(int w, int h, int ow, int oh) {
		super.onSizeChanged(w, h, ow, oh);
		shade();
	}

	private void shade() {
		int w = getWidth(), h = getHeight();
		if ((w <= 0) || (h <= 0)) return;
		scrim.setShader(veil(getContext(), leftInset, h));
	}

	@Override
	protected void onDraw(@NonNull Canvas c) {
		super.onDraw(c);
		c.drawRect(Math.min(leftInset, getWidth()), 0, getWidth(), getHeight(), scrim);
	}

	private TextView text(Context ctx, String s, float sp, boolean bold) {
		TextView v = YoldaKit.whole(new TextView(ctx));
		v.setText(s);
		v.setTextSize(sp);
		v.setTextColor(0xFFFFFFFF);
		v.setShadowLayer(6 * d, 0, d, 0x80000000);
		if (bold) v.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
		return v;
	}

	private int dp(float v) {
		return Math.round(v * d);
	}

	/** Yeni duyulan kelimeler yumuşakça belirir; önceden yazılmış olanlar yerinde kalır. */
	private final class Reveal implements TextWatcher {
		private String old = "";
		@Nullable
		private ValueAnimator anim;

		@Override
		public void beforeTextChanged(CharSequence s, int st, int c, int a) {
		}

		@Override
		public void onTextChanged(CharSequence s, int st, int b, int c) {
		}

		@Override
		public void afterTextChanged(Editable e) {
			String now = e.toString();
			int same = 0, max = Math.min(old.length(), now.length());
			while ((same < max) && (old.charAt(same) == now.charAt(same))) same++;
			old = now;
			if ((same >= now.length()) || !ValueAnimator.areAnimatorsEnabled()) return;
			if (anim != null) anim.end();
			Fade f = new Fade();
			e.setSpan(f, same, now.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
			ValueAnimator va = ValueAnimator.ofFloat(0f, 1f).setDuration(260);
			va.addUpdateListener(x -> {
				f.a = (float) x.getAnimatedValue();
				int from = e.getSpanStart(f), to = e.getSpanEnd(f);
				if (from < 0) return;
				// düzenlenebilir yazının çizimi önbellekte: ek yeniden konmazsa ilk (saydam) hali kalıyor, kelimeler hiç görünmüyordu
				if (f.a < 1f) e.setSpan(f, from, to, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
				else e.removeSpan(f);
			});
			va.start();
			anim = va;
		}
	}

	private static final class Fade extends CharacterStyle implements android.text.style.UpdateAppearance {
		private float a;

		@Override
		public void updateDrawState(TextPaint tp) {
			tp.setAlpha(Math.round(tp.getAlpha() * a));
		}
	}

	/** Çizilen halka ve onay işareti (anlaşılamadıysa kırmızı çarpı). */
	private final class Tick extends View {
		private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
		private final Path mark = new Path(), part = new Path();
		private final PathMeasure pm = new PathMeasure();
		private float k = 1f;
		private boolean bad;

		Tick(Context ctx) {
			super(ctx);
			line.setStyle(Paint.Style.STROKE);
			line.setStrokeCap(Paint.Cap.ROUND);
			line.setStrokeJoin(Paint.Join.ROUND);
		}

		void play(boolean bad) {
			this.bad = bad;
			ValueAnimator va = ValueAnimator.ofFloat(0f, 1f).setDuration(620);
			va.addUpdateListener(x -> {
				k = (float) x.getAnimatedValue();
				invalidate();
			});
			va.start();
		}

		@Override
		protected void onDraw(@NonNull Canvas c) {
			float s = Math.min(getWidth(), getHeight()), m = s / 2f, r = m - 3 * d;
			int col = bad ? 0xFFF87171 : (accent | 0xFF000000);
			line.setStrokeWidth(3 * d);
			line.setColor((col & 0xFFFFFF) | 0x33000000);
			c.drawCircle(m, m, r, line);
			line.setColor(col);
			c.drawArc(m - r, m - r, m + r, m + r, -90, 360 * Math.min(1f, k * 1.7f), false, line);
			float q = Math.max(0f, (k - .45f) / .55f);
			if (q <= 0) return;
			line.setStrokeWidth(4 * d);
			for (int i = 0; i < (bad ? 2 : 1); i++) {
				mark.rewind();
				if (bad) {
					float a = s * .36f, b = s * .64f;
					mark.moveTo((i == 0) ? a : b, a);
					mark.lineTo((i == 0) ? b : a, b);
				} else {
					mark.moveTo(s * .31f, s * .52f);
					mark.lineTo(s * .45f, s * .65f);
					mark.lineTo(s * .70f, s * .37f);
				}
				pm.setPath(mark, false);
				part.rewind();
				pm.getSegment(0, pm.getLength() * q, part, true);
				c.drawPath(part, line);
			}
		}
	}
}
