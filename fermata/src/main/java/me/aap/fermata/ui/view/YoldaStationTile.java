package me.aap.fermata.ui.view;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.view.Gravity;
import android.view.MotionEvent;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * TV kanalı / radyo istasyonu karosu (Kanallar ve Radyo sayfası, videonun altındaki kanal şeridi). Zemin yayının kendi
 * renginde koyu; logosu varsa ortada küçük plakada logo ve altında adı, yoksa adı büyük yazıyla logonun yerinde
 * (önceden baş harfler boş beyaz kutuda duruyordu). Radyoda altta frekans çizgisi vardır.
 */
@SuppressLint("ViewConstructor")
public final class YoldaStationTile extends FrameLayout {
	/** Logodan çıkarılan renk; logo açık renkliyse plakasız durur. */
	private record Look(int tone, boolean bare) {
	}

	private static final Map<String, Look> LOOKS = new ConcurrentHashMap<>();
	private static final int DARK = 0xFF12141A;
	private final String name;
	private final boolean radio, small;
	private final int color;
	private final FrameLayout plate;
	private final ImageView logo;
	private final TextView word, label, tag;
	private final GradientDrawable back = new GradientDrawable();
	private final Paint tick = new Paint(Paint.ANTI_ALIAS_FLAG);
	private boolean playing;

	public YoldaStationTile(Context ctx, String name, int color, boolean radio, boolean small) {
		super(ctx);
		this.name = glue(name);
		this.radio = radio;
		this.small = small;
		this.color = color;
		setClickable(true);
		setFocusable(true);
		setContentDescription(name);
		back.setOrientation(GradientDrawable.Orientation.TL_BR);
		back.setCornerRadius(dp(small ? 18 : 22));
		setBackground(back);
		setClipToOutline(true);

		LinearLayout col = new LinearLayout(ctx);
		col.setOrientation(LinearLayout.VERTICAL);
		col.setGravity(Gravity.CENTER);
		int side = dp(small ? 8 : 12);
		col.setPadding(side, dp(small ? 8 : 12), side, dp(small ? 6 : 10));
		plate = new FrameLayout(ctx);
		logo = new ImageView(ctx);
		logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
		plate.addView(logo, new LayoutParams(-1, -1));
		plate.setVisibility(GONE);
		col.addView(plate, new LinearLayout.LayoutParams(-1, 0, 1f));
		label = text(ctx, small ? 12 : 14);
		YoldaKit.shrinkable(label);
		label.setPadding(0, dp(small ? 4 : 7), 0, 0);
		label.setVisibility(GONE);
		col.addView(label, new LinearLayout.LayoutParams(-1, -2));
		addView(col, new LayoutParams(-1, -1));

		word = text(ctx, small ? 15 : 19);
		word.setLetterSpacing(-0.02f);
		word.setMaxLines(2);
		LayoutParams wl = new LayoutParams(-1, -1);
		wl.setMargins(side, dp(6), side, dp(radio ? 16 : 6));
		addView(word, wl);

		tag = text(ctx, 11);
		tag.setText("Oynatılıyor");
		tag.setPadding(dp(8), dp(3), dp(8), dp(3));
		GradientDrawable tb = new GradientDrawable();
		tb.setCornerRadius(dp(999));
		tb.setColor(0xD90A0D18);
		tag.setBackground(tb);
		tag.setVisibility(GONE);
		LayoutParams tl = new LayoutParams(-2, -2, Gravity.TOP | Gravity.START);
		tl.setMargins(dp(8), dp(8), 0, 0);
		addView(tag, tl);
		paintBack();
		press();
	}

	/** "TRT Radyo / 1" değil "TRT / Radyo 1"; son iki sözcük birlikte uzunsa ("DamarTurk FM") bağlanmaz: sözcük bölünüyordu. */
	static String glue(String name) {
		return name.replaceAll("(?<!\\S)(\\S{1,7}) (\\S{1,2})$", "$1\u00A0$2");
	}

	private TextView text(Context ctx, float sp) {
		TextView v = YoldaKit.whole(new TextView(ctx));
		v.setText(name);
		v.setTextSize(sp * YoldaStyle.textScale(ctx));
		v.setTextColor(0xFFFFFFFF);
		v.setTypeface(Typeface.DEFAULT_BOLD);
		v.setIncludeFontPadding(false);
		v.setGravity(Gravity.CENTER);
		return v;
	}

	@SuppressLint("ClickableViewAccessibility")
	private void press() {
		setOnTouchListener((v, e) -> {
			int act = e.getActionMasked();
			if (act == MotionEvent.ACTION_DOWN) v.animate().scaleX(.95f).scaleY(.95f).setDuration(80).start();
			else if ((act == MotionEvent.ACTION_UP) || (act == MotionEvent.ACTION_CANCEL)) v.animate().scaleX(1f).scaleY(1f).setDuration(140).start();
			return false;
		});
	}

	private void paintBack() {
		Look l = LOOKS.get(name);
		int c = (l != null) ? l.tone() : color;
		back.setColors(new int[]{me.aap.fermata.ui.fragment.YoldaKokpitPalette.blend(c, DARK, .48f), me.aap.fermata.ui.fragment.YoldaKokpitPalette.blend(c, DARK, .84f)});
		back.setStroke(dp(playing ? 3 : 1), playing ? (YoldaMetal.on(getContext()) ? YoldaMetal.tone(getContext()).m() : 0xF2FFFFFF) : 0x2EFFFFFF);
	}

	public void setPlaying(boolean on) {
		if (playing == on) return;
		playing = on;
		setSelected(on);
		tag.setVisibility((on && !small) ? VISIBLE : GONE);
		paintBack();
	}

	/** Yayının logosu geldi: adı alta iner, zemin logonun renginden alınır. */
	public void setLogo(@NonNull Bitmap b) {
		Look l = LOOKS.computeIfAbsent(name, k -> look(b));
		logo.setImageBitmap(b);
		if (l.bare()) {
			plate.setBackground(null);
			plate.setPadding(0, 0, 0, 0);
		} else {
			GradientDrawable p = new GradientDrawable();
			p.setColor(0xFFF7F8FA);
			p.setCornerRadius(dp(small ? 11 : 14));
			plate.setBackground(p);
			int in = dp(small ? 5 : 8);
			plate.setPadding(in + dp(3), in, in + dp(3), in);
		}
		plate.setVisibility(VISIBLE);
		label.setVisibility(VISIBLE);
		word.setVisibility(GONE);
		paintBack();
	}

	private Look look(Bitmap src) {
		try {
			Bitmap b = Bitmap.createScaledBitmap((src.getConfig() == Bitmap.Config.ARGB_8888) ? src : src.copy(Bitmap.Config.ARGB_8888, false), 24, 24, true);
			int[] px = new int[24 * 24];
			b.getPixels(px, 0, 24, 0, 0, 24, 24);
			return look(px, color);
		} catch (Throwable ex) {
			return new Look(color, false);
		}
	}

	private static Look look(int[] px, int def) {
		float r = 0, g = 0, b = 0, w = 0, light = 0, solid = 0;
		float[] hsv = new float[3];
		for (int p : px) {
			float a = Color.alpha(p) / 255f;
			if (a < .4f) continue;
			Color.colorToHSV(p, hsv);
			solid += a;
			if ((hsv[1] < .18f) && (hsv[2] > .8f)) light += a;
			float k = a * hsv[1] * hsv[1] * hsv[2];
			r += Color.red(p) * k;
			g += Color.green(p) * k;
			b += Color.blue(p) * k;
			w += k;
		}
		boolean clear = solid < px.length * .85f; // zemini saydam logo
		boolean bare = clear && (solid > 0) && (light / solid > .7f);
		if (w < solid * .04f) return new Look(0xFF6B7280, bare); // renksiz logo: gri zemin
		return new Look(Color.rgb(Math.round(r / w), Math.round(g / w), Math.round(b / w)) | 0xFF000000, bare);
	}

	/** Testler için: logosu olmayan yayının adı logonun yerinde mi. */
	public boolean isWordmark() {
		return word.getVisibility() == VISIBLE;
	}

	@Override
	protected void onLayout(boolean changed, int l, int t, int r, int b) {
		super.onLayout(changed, l, t, r, b);
		if (changed) post(this::fitWord);
	}

	/** Ad, sözcük ortasından bölünmeden en çok iki satıra sığan en büyük boyda. */
	private void fitWord() {
		int w = word.getWidth() - dp(4), h = word.getHeight(); // pay: ölçüye tam sığan "TRT FM" ekranda "TRT F / M" bölünüyordu
		if ((w <= 0) || (h <= 0)) return;
		float d = getResources().getDisplayMetrics().scaledDensity, max = small ? 16 : 23;
		TextPaint p = new TextPaint(word.getPaint());
		for (float sp = max; ; sp -= 1) {
			p.setTextSize(sp * d);
			boolean ok = true;
			for (String s : name.split(" ")) // Android'de \\s bölünmez boşluğu da ayırıyor: "TRT FM" iki sözcük sayılıp "TRT F / M" bölünüyordu
				 ok &= p.measureText(s) <= w;
			if (ok) {
				StaticLayout sl = StaticLayout.Builder.obtain(name, 0, name.length(), p, w).setAlignment(Layout.Alignment.ALIGN_CENTER).setIncludePad(false).build();
				ok = (sl.getLineCount() <= 2) && (sl.getHeight() <= h);
			}
			if (ok || (sp <= 11)) {
				if (Math.abs(word.getTextSize() - sp * d) > .5f) word.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, sp * d);
				return;
			}
		}
	}

	@Override
	protected void dispatchDraw(@NonNull Canvas c) {
		if (radio && isWordmark()) { // frekans çizgisi ve ibresi
			float d = getResources().getDisplayMetrics().density, y = getHeight() - 7 * d, x0 = 14 * d, x1 = getWidth() - 14 * d;
			int n = Math.max(6, Math.round((x1 - x0) / (6 * d))), at = Math.floorMod(name.hashCode(), n - 2) + 1;
			for (int i = 0; i <= n; i++) {
				float x = x0 + (x1 - x0) * i / n;
				boolean on = i == at;
				tick.setStrokeWidth((on ? 2.4f : 1.2f) * d);
				tick.setStrokeCap(Paint.Cap.ROUND);
				tick.setColor(on ? 0xFFFFFFFF : 0x4DFFFFFF);
				c.drawLine(x, y, x, y - (on ? 9 : (i % 4 == 0) ? 6 : 3.5f) * d, tick);
			}
		}
		super.dispatchDraw(c);
	}

	private int dp(int v) {
		return Math.round(v * getResources().getDisplayMetrics().density);
	}
}
