package me.aap.fermata.ui.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.SweepGradient;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.SystemClock;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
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
 * Sesli asistan (pencere değil, uygulamanın üstünde). Tasarım "Merhaba Yolda — sesli arama": sayfa hafifçe kararır
 * (görünür kalır; araçta sol menü hiç kararmaz), ekranın kenarında temanın iki rengiyle ince bir ışık döner
 * (sese göre parlar), altta tek cam panel: durum noktası + "DİNLİYORUM" + ses çubukları + kapat, söylenen cümle
 * (canlı), bulunduğun ekrana göre örnek komutlar. Komut anlaşılınca kenar ışığı söner, panel ne yapıldığını
 * tek satırda söyler ("✓ TRT Haber açılıyor").
 */
public class VoiceGlowView extends FrameLayout {
	private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Paint scrim = new Paint();
	private final Matrix m = new Matrix();
	private final RectF r = new RectF();
	private final long start = SystemClock.uptimeMillis();
	private final int c1, c2;
	private final float d;
	private SweepGradient shader;
	private float level, shown;
	private boolean thinking;
	/** Kenar ışığının görünürlüğü (sonuçta söner). */
	private float edge = 1f;
	private boolean done;
	private int leftInset;
	public final TextView status;
	public final LinearLayout pill;
	private final TextView transcript;
	private final LinearLayout resultRow;
	private final TextView result;
	private final GradientDrawable resultDot;
	private final ImageView resultIcon;
	private final Wave wave;
	private final HorizontalScrollView chipsScroll;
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
		int[] gc = YoldaAiGlow.colors(t); // Merhaba Yolda düğmelerindeki ışıltıyla aynı iki renk
		c1 = gc[0];
		c2 = gc[1];
		p.setStyle(Paint.Style.STROKE);
		scrim.setColor(0x61080408); // sayfa hafifçe kararır, görünür kalır
		d = getResources().getDisplayMetrics().density;

		pill = new LinearLayout(ctx);
		pill.setOrientation(LinearLayout.VERTICAL);
		pill.setClickable(true); // panele dokunmak kapatmasın
		pill.setPadding(dp(16), dp(14), dp(14), dp(16));
		GradientDrawable dark = new GradientDrawable();
		dark.setColor((mix(t.base, 0xFF1E121A) & 0x00FFFFFF) | 0xF7000000); // arkadaki düğme yazıları içinden görünmesin
		dark.setCornerRadius(28 * d);
		dark.setStroke(Math.max(1, dp(1)), 0x29FFFFFF);
		YoldaGlass.paint(pill, dark);
		pill.setElevation(8 * d);

		// Üst satır: durum noktası + DİNLİYORUM + ses çubukları + kapat
		LinearLayout top = new LinearLayout(ctx);
		top.setOrientation(LinearLayout.HORIZONTAL);
		top.setGravity(Gravity.CENTER_VERTICAL);
		View statusDot = new View(ctx);
		GradientDrawable sd = new GradientDrawable();
		sd.setShape(GradientDrawable.OVAL);
		sd.setColor(c1);
		statusDot.setBackground(sd);
		top.addView(statusDot, new LinearLayout.LayoutParams(dp(8), dp(8)));
		status = new TextView(ctx);
		status.setText("DİNLİYORUM");
		status.setTextSize(13);
		status.setLetterSpacing(0.08f);
		status.setTextColor(0xBFFFFFFF);
		status.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
		status.setSingleLine(true);
		status.setEllipsize(TextUtils.TruncateAt.END);
		status.setPadding(dp(10), 0, dp(8), 0);
		top.addView(status, new LinearLayout.LayoutParams(0, -2, 1f));
		wave = new Wave(ctx);
		top.addView(wave, new LinearLayout.LayoutParams(dp(36), dp(24)));
		ImageView close = new ImageView(ctx);
		close.setImageResource(me.aap.fermata.R.drawable.yi_close);
		close.setImageTintList(android.content.res.ColorStateList.valueOf(0xFFFFFFFF));
		int cp = dp(13);
		close.setPadding(cp, cp, cp, cp);
		GradientDrawable cb = new GradientDrawable();
		cb.setShape(GradientDrawable.OVAL);
		cb.setColor(0x0FFFFFFF);
		cb.setStroke(Math.max(1, dp(1)), 0x29FFFFFF);
		YoldaGlass.paint(close, cb);
		close.setContentDescription("Sesli asistanı kapat");
		close.setOnClickListener(v -> {
			if (onCancel != null) onCancel.run();
		});
		LinearLayout.LayoutParams clp0 = new LinearLayout.LayoutParams(dp(44), dp(44));
		clp0.leftMargin = dp(8);
		top.addView(close, clp0);
		pill.addView(top);

		// Söylenen (canlı)
		if (transcript.getParent() instanceof android.view.ViewGroup g) g.removeView(transcript);
		transcript.setTextColor(0xFFFFFFFF);
		transcript.setTextSize(24);
		transcript.setGravity(Gravity.START);
		transcript.setMaxLines(3);
		transcript.setEllipsize(TextUtils.TruncateAt.START);
		transcript.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
		transcript.setLineSpacing(0f, 1.1f);
		transcript.setPadding(dp(2), dp(12), dp(6), 0);
		pill.addView(transcript, new LinearLayout.LayoutParams(-1, -2));

		// Sonuç: renkli dairede ✓ (ya da ✕) + tek satır
		resultRow = new LinearLayout(ctx);
		resultRow.setOrientation(LinearLayout.HORIZONTAL);
		resultRow.setGravity(Gravity.CENTER_VERTICAL);
		resultRow.setVisibility(GONE);
		FrameLayout rd = new FrameLayout(ctx);
		resultDot = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{c1, c2});
		resultDot.setShape(GradientDrawable.OVAL);
		rd.setBackground(resultDot);
		resultIcon = new ImageView(ctx);
		resultIcon.setImageResource(me.aap.fermata.R.drawable.yi_check);
		resultIcon.setImageTintList(android.content.res.ColorStateList.valueOf(0xFFFFFFFF));
		rd.addView(resultIcon, new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER));
		resultRow.addView(rd, new LinearLayout.LayoutParams(dp(40), dp(40)));
		result = new TextView(ctx);
		result.setTextColor(0xFFFFFFFF);
		result.setTextSize(20);
		result.setTypeface(Typeface.DEFAULT_BOLD);
		result.setMaxLines(2);
		result.setEllipsize(TextUtils.TruncateAt.END);
		result.setPadding(dp(12), 0, 0, 0);
		resultRow.addView(result, new LinearLayout.LayoutParams(0, -2, 1f));
		LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, -2);
		rlp.topMargin = dp(12);
		pill.addView(resultRow, rlp);

		// Örnek komutlar
		LinearLayout chips = new LinearLayout(ctx);
		chips.setOrientation(LinearLayout.HORIZONTAL);
		if (suggestions != null) {
			for (String s : suggestions) {
				TextView c = new TextView(ctx);
				c.setText(s);
				c.setTextColor(0xFFFFFFFF);
				c.setTextSize(14);
				c.setGravity(Gravity.CENTER);
				c.setSingleLine(true);
				c.setPadding(dp(14), 0, dp(14), 0);
				GradientDrawable g = new GradientDrawable();
				g.setCornerRadius(999 * d);
				g.setColor(0x0FFFFFFF);
				g.setStroke(Math.max(1, dp(1)), 0x29FFFFFF);
				YoldaGlass.paint(c, g);
				c.setContentDescription("Söyle: " + s);
				c.setOnClickListener(v -> {
					if (onSuggestion != null) onSuggestion.accept(s);
				});
				LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, dp(44));
				lp.rightMargin = dp(8);
				chips.addView(c, lp);
			}
		}
		chipsScroll = new HorizontalScrollView(ctx);
		chipsScroll.setHorizontalScrollBarEnabled(false);
		chipsScroll.addView(chips);
		LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-1, -2);
		clp.topMargin = dp(14);
		if (chips.getChildCount() > 0) pill.addView(chipsScroll, clp);

		addView(pill, panelLp());
		pill.setAlpha(0f);
		pill.setTranslationY(24 * d);
		pill.animate().alpha(1f).translationY(0f).setDuration(280)
				.setInterpolator(new android.view.animation.DecelerateInterpolator(2f)).start();
	}

	/**
	 * Araçta sol menünün sağ kenarı (px): menü kararmaz, panel menünün sağında açılır. 0: menü yok (telefon).
	 */
	public void setLeftInset(int px) {
		px = Math.max(0, px);
		if (px == leftInset) return;
		leftInset = px;
		pill.setLayoutParams(panelLp());
		invalidate();
	}

	private LayoutParams panelLp() {
		int sw = getResources().getDisplayMetrics().widthPixels;
		LayoutParams lp;
		if (leftInset > 0) { // araç: sol menünün sağında, sayfanın altında
			lp = new LayoutParams(-1, -2, Gravity.BOTTOM | Gravity.START);
			lp.leftMargin = leftInset + dp(8);
			lp.rightMargin = dp(20);
			lp.bottomMargin = dp(16);
		} else { // telefon: altta, kenarlardan 12 dp (geniş ekranda en çok 640 dp, ortada)
			lp = new LayoutParams(Math.min(sw - dp(24), dp(640)), -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
			lp.bottomMargin = dp(12);
		}
		return lp;
	}

	/** Anlaşılan komutun sonucu: "✓ TRT Haber açılıyor" (örnek komutlar gizlenir, kenar ışığı söner). */
	public void showResult(@Nullable String text) {
		done = true;
		status.setText("TAMAM");
		wave.setDone(true);
		chipsScroll.setVisibility(GONE);
		invalidate();
		if ((text == null) || text.isEmpty()) return;
		boolean bad = text.startsWith("Anlayamadım") || text.contains("anlaşılamadı");
		// söylenen küçülür ve tırnak içinde soluk kalır; altında ne yapıldığı
		CharSequence said = transcript.getText();
		if ((said != null) && (said.length() > 0)) {
			transcript.setText("“" + said + "”");
			transcript.setTextSize(14);
			transcript.setTypeface(Typeface.DEFAULT);
			transcript.setTextColor(0x99FFFFFF);
			transcript.setMaxLines(1);
		}
		if (bad) {
			resultDot.setColors(new int[]{0xFFEF4444, 0xFFF87171});
			resultIcon.setImageResource(me.aap.fermata.R.drawable.yi_close);
		}
		result.setText(text);
		resultRow.setVisibility(VISIBLE);
		resultRow.setAlpha(0f);
		resultRow.animate().alpha(1f).setDuration(180).start();
	}

	/** Testler için: gösterilen sonuç. */
	public CharSequence resultText() {
		return (resultRow.getVisibility() == VISIBLE) ? result.getText() : "";
	}

	private static int mix(int a, int b) {
		int r = (((a >> 16) & 0xFF) + ((b >> 16) & 0xFF)) / 2;
		int g = (((a >> 8) & 0xFF) + ((b >> 8) & 0xFF)) / 2;
		int bl = ((a & 0xFF) + (b & 0xFF)) / 2;
		return 0xFF000000 | (r << 16) | (g << 8) | bl;
	}

	private int dp(float v) {
		return Math.round(v * d);
	}

	private static boolean motionOn() {
		return android.animation.ValueAnimator.areAnimatorsEnabled();
	}

	public void setLevel(float l) {
		level = Math.max(0f, Math.min(1f, l));
		wave.setLevel(level);
	}

	public void setThinking(boolean t) {
		thinking = t;
		if (t) {
			level = 0f;
			status.setText("ANLIYORUM…");
			wave.setLevel(0f);
		}
	}

	@Override
	protected void onSizeChanged(int w, int h, int ow, int oh) {
		super.onSizeChanged(w, h, ow, oh);
		int t1 = c1 & 0x00FFFFFF, t2 = c2 & 0x00FFFFFF;
		shader = new SweepGradient(w / 2f, h / 2f, new int[]{c1, t1, c2, t2, c1}, new float[]{0f, 0.3f, 0.5f, 0.7f, 1f});
		p.setShader(shader);
	}

	@Override
	protected void onDraw(@NonNull Canvas c) {
		super.onDraw(c);
		float w = getWidth(), h = getHeight();
		if (w <= 0) return;
		c.drawRect(Math.min(leftInset, w), 0, w, h, scrim);
		if (shader == null) return;
		if (done) edge = Math.max(0f, edge - 0.08f); // sonuç: kenar ışığı söner
		if (edge <= 0f) return;
		float t = (SystemClock.uptimeMillis() - start) / 1000f;
		shown += (level - shown) * 0.12f; // sese yumuşak tepki
		m.setRotate((t * (thinking ? 200 : 120)) % 360, w / 2f, h / 2f); // 3 sn'de bir tur
		shader.setLocalMatrix(m);
		float rad = 24 * d;
		float glow = 0.4f + 0.35f * shown;
		float[] widths = {16 * d, 7 * d, 2 * d};
		float[] alphas = {0.22f * glow, 0.5f * glow, 1f};
		for (int i = 0; i < 3; i++) {
			p.setAlpha(Math.round(255 * Math.min(1f, alphas[i]) * edge));
			p.setStrokeWidth(widths[i]);
			float in = widths[i] / 2f;
			r.set(in, in, w - in, h - in);
			c.drawRoundRect(r, rad, rad, p);
		}
		if (motionOn() || done) postInvalidateOnAnimation();
	}

	/** Ses çubukları: 5 beyaz çubuk, sese göre yükselir; sessizken hafif dalgalanır, bitince düz. */
	private static final class Wave extends View {
		private final Paint bar = new Paint(Paint.ANTI_ALIAS_FLAG);
		private final float[] h = new float[5];
		private float level;
		private boolean done;
		private final long start = SystemClock.uptimeMillis();

		Wave(Context ctx) {
			super(ctx);
			bar.setColor(0xE6FFFFFF);
			bar.setStrokeCap(Paint.Cap.ROUND);
		}

		void setLevel(float l) {
			level = l;
		}

		void setDone(boolean d) {
			done = d;
			invalidate();
		}

		@Override
		protected void onDraw(@NonNull Canvas c) {
			float w = getWidth(), hh = getHeight();
			if (w <= 0) return;
			float t = (SystemClock.uptimeMillis() - start) / 1000f;
			float step = w / h.length;
			bar.setStrokeWidth(Math.min(step * 0.5f, 3.5f * getResources().getDisplayMetrics().density));
			for (int i = 0; i < h.length; i++) {
				float target = done ? 0.12f : (0.2f + 0.8f * level * (0.55f + 0.45f * (float) Math.abs(Math.sin(t * 7 + i * 1.3))));
				if (!done && (level < 0.05f)) target = 0.2f + 0.14f * (float) Math.abs(Math.sin(t * 2.5 + i * 0.8));
				h[i] += (target - h[i]) * 0.3f;
				float x = step * (i + 0.5f), half = Math.max(step * 0.2f, hh * h[i] / 2f);
				c.drawLine(x, hh / 2f - half, x, hh / 2f + half, bar);
			}
			if (!done && motionOn()) postInvalidateOnAnimation();
		}
	}
}
