package me.aap.fermata.ui.view;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Camera;
import android.graphics.Canvas;
import android.graphics.ComposeShader;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.text.TextPaint;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;

import me.aap.fermata.R;

/**
 * Sayfanın üst sahnesi (kullanıcı isteği 27 Ara: "navigasyon kartı çok iyi olmuş, Radyo, TV, YouTube, Müzik de böyle").
 * Navigasyondaki harita gibi içerik sayfayı kenardan kenara doldurur ({@link #back()}), yazı ve düğmeler üstünde yüzer:
 * Müzik'te derinlikli kapak akışı, TV'de yansıması olan ekranlar, YouTube'da sinema perdesi, Radyo'da çevrilen kadran.
 * Parmakla kaydırılır; ortadakine dokununca açılır. Dururken hiçbir şey çizmez (yalnız çalan radyonun dalgası oynar).
 */
@SuppressLint("ViewConstructor")
public final class YoldaStage extends FrameLayout {
	public static final int COVERS = 0, SCREENS = 1, CINEMA = 2, DIAL = 3;

	/** Resmi getirir (bulamazsa çağırmaz). */
	public interface Pic {
		void load(Consumer<Bitmap> done);
	}

	/** Sahnedeki bir parça; {@code color} resim gelene kadarki ışığın rengi. */
	public record Item(String title, @Nullable String sub, @Nullable String tag, @Nullable Pic pic, int color, Runnable open) {
	}

	private final int kind;
	private final String action;
	private final Reel reel;
	private final Back back;
	private final LinearLayout words, texts, buttons;
	private final TextView tag, title, sub, go;
	private final List<Item> items = new ArrayList<>();
	private Face[] faces = new Face[0];
	/** Ortadaki yer; kaydırırken kesirli, sınırsız (liste başa sarar). */
	private float pos;
	private int shown = -1, gen;
	private boolean wide, playing;
	@Nullable
	private IntPredicate on;
	@Nullable
	private Runnable toggle;
	@Nullable
	private IntConsumer settled;

	private static final class Face {
		@Nullable
		Bitmap pic, card, blur;
		@Nullable
		BitmapShader shader;
		int c1, c2;
		boolean asked;
	}

	public YoldaStage(Context ctx, int kind, String action) {
		super(ctx);
		this.kind = kind;
		this.action = action;
		setClipChildren(false);
		back = new Back(ctx);
		reel = new Reel(ctx);
		reel.setTag("sahne");
		addView(reel, new LayoutParams(-1, -1));
		words = new LinearLayout(ctx);
		words.setOrientation(LinearLayout.VERTICAL);
		words.setClickable(false);
		texts = YoldaKit.vbox(ctx);
		tag = YoldaKit.one(ctx, "", 12, true, 0xE6FFFFFF);
		tag.setLetterSpacing(0.08f);
		title = YoldaKit.text(ctx, "", 28, true, 0xFFFFFFFF);
		title.setLetterSpacing(-0.02f);
		title.setEllipsize(TextUtils.TruncateAt.END);
		sub = YoldaKit.one(ctx, "", 15, false, 0xD9FFFFFF);
		for (TextView t : new TextView[]{tag, title, sub}) t.setShadowLayer(dp(6), 0, dp(1), 0x99000000);
		texts.addView(tag);
		texts.addView(title);
		texts.addView(sub);
		buttons = YoldaKit.hbox(ctx);
		go = YoldaKit.pill(ctx, action, YoldaKit.Kind.ACCENT, R.drawable.yi_play, v -> press());
		ImageView prev = YoldaKit.round(ctx, R.drawable.yi_prev, "Önceki öneri", YoldaKit.Kind.GHOST, 52, v -> step(-1));
		ImageView next = YoldaKit.round(ctx, R.drawable.yi_next, "Sonraki öneri", YoldaKit.Kind.GHOST, 52, v -> step(1));
		if (kind == DIAL) buttons.addView(prev);
		buttons.addView(go, new LinearLayout.LayoutParams(-2, dp(52)));
		((LinearLayout.LayoutParams) next.getLayoutParams()).leftMargin = dp(10);
		if (kind == DIAL) ((LinearLayout.LayoutParams) go.getLayoutParams()).leftMargin = dp(10);
		buttons.addView(next);
		words.addView(texts, new LinearLayout.LayoutParams(-1, -2));
		words.addView(buttons, new LinearLayout.LayoutParams(-2, -2));
		addView(words, new LayoutParams(-1, -1));
	}

	/** Sahnenin arkası: sayfanın köküne, içeriğin altına eklenir. */
	public View back() {
		return back;
	}

	/** Çalan parça hangisi ve durdurma; kadranda çevirince istasyon değişsin diye {@code settled}. */
	public void bind(@Nullable IntPredicate on, @Nullable Runnable toggle, @Nullable IntConsumer settled) {
		this.on = on;
		this.toggle = toggle;
		this.settled = settled;
	}

	/** Boyu kaydırılan alanın boyuna göre ayarlar (altta listenin ucu görünür) ve kaydırınca arkayı karartır. */
	public void fit(ScrollView sv) {
		sv.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
			int h = height(r - l, b - t);
			if ((getLayoutParams() != null) && (getLayoutParams().height != h)) post(() -> {
				if (getLayoutParams() == null) return;
				getLayoutParams().height = h;
				requestLayout();
			});
		});
		sv.setOnScrollChangeListener((v, x, y, ox, oy) -> {
			back.dim(Math.min(1f, y / (float) Math.max(1, getHeight())));
			reel.awake();
		});
	}

	private int height(int w, int h) {
		boolean land = w >= dp(440);
		// yol şeridi alanı daraltınca sahne sığmıyor, "Çal" arama kutusunun altında kalıyordu: alan kadar olur
		if (land) return (h < dp(180)) ? Math.max(dp(96), Math.min(dp(150), h)) : Math.min(dp(330), h - dp(30));
		return Math.max(dp(230), Math.min(Math.round(w * 1.12f), Math.round(h * .68f))); // dikey telefonda kapak adın üstünde küçücük kalıyordu
	}

	public void set(List<Item> list, int at) {
		gen++;
		touchAt = -1;
		items.clear();
		items.addAll(list);
		for (Face f : faces) drop(f);
		faces = new Face[list.size()];
		for (int i = 0; i < faces.length; i++) {
			faces[i] = new Face();
			int c = list.get(i).color();
			faces[i].c1 = c;
			faces[i].c2 = androidx.core.graphics.ColorUtils.blendARGB(c, 0xFF05070F, .5f);
		}
		reel.stop();
		pos = Math.max(0, Math.min(list.size() - 1, at));
		shown = -1;
		setVisibility(list.isEmpty() ? GONE : VISIBLE);
		back.setVisibility(list.isEmpty() ? GONE : VISIBLE);
		moved();
	}

	/** Çalan değişti: düğme "Durdur" olur, kadranda dalga başlar. */
	public void refresh() {
		if (items.isEmpty()) return;
		boolean p = (on != null) && on.test(index());
		if (p != playing) {
			playing = p;
			go.setText(p ? "Durdur" : action);
			go.setContentDescription(go.getText());
			android.graphics.drawable.Drawable d = getContext().getDrawable(p ? R.drawable.yi_pause : R.drawable.yi_play);
			if (d != null) {
				d = d.mutate();
				d.setTint(go.getCurrentTextColor());
				d.setBounds(0, 0, dp(20), dp(20));
				go.setCompoundDrawablesRelative(d, null, null, null);
			}
		}
		reel.awake();
	}

	public int index() {
		return items.isEmpty() ? 0 : Math.floorMod(Math.round(pos), items.size());
	}

	public int size() {
		return items.size();
	}

	/** Testler için: ortadaki parça hazır mı (resmi olanın resmi geldi mi). */
	public boolean readyForTest() {
		return !items.isEmpty() && ((items.get(index()).pic() == null) || (kind == DIAL) || (faces[index()].pic != null));
	}

	private long touchAt = -1;

	/** Az önce (bir dakika içinde) elle kaydırıldı. */
	public boolean touched() {
		return (touchAt >= 0) && (android.os.SystemClock.uptimeMillis() - touchAt < 60_000);
	}

	public void step(int by) {
		if (items.size() < 2) return;
		touchAt = android.os.SystemClock.uptimeMillis();
		reel.to(Math.round(reel.moving() ? reel.goal : pos) + by, true);
	}

	private boolean bare;

	/** Ana sayfadaki kart: düğmeler kartın kendi satırında; kaydırma kartlarınkine karışmasın diye parmak almaz. */
	public YoldaStage bare() {
		bare = true;
		buttons.setVisibility(GONE);
		reel.setClickable(false);
		reel.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
		return this;
	}

	/** Ortadakini açar (çalıyorsa durdurur). */
	public void press() {
		if (items.isEmpty()) return;
		if (playing && (toggle != null)) {
			toggle.run();
			postDelayed(this::refresh, 400);
		} else {
			items.get(index()).open().run();
			postDelayed(this::refresh, 900);
		}
	}

	private int dp(float v) {
		return Math.round(v * getResources().getDisplayMetrics().density);
	}

	private static void drop(Face f) {
		f.pic = f.card = f.blur = null; // resimler kitaplığın önbelleğinde ortak: recycle edilmez
		f.shader = null;
	}

	// ---- yerleşim ----

	@Override
	protected void onSizeChanged(int w, int h, int ow, int oh) {
		super.onSizeChanged(w, h, ow, oh);
		// kareye yakın araç ekranı (640x480): alçak sahnede kapak adın üstünde küçücük kalıyordu, o da yan yana
		wide = (w >= dp(440)) || ((w >= dp(380)) && (h < dp(260)) && ((kind == COVERS) || (kind == SCREENS)));
		for (Face f : faces) {
			f.card = null;
			f.shader = null;
		}
		boolean dial = kind == DIAL;
		boolean low = h < dp(190); // araç ve yatay telefon: ad tek satır, düğme altında
		LayoutParams lp = (LayoutParams) words.getLayoutParams();
		lp.width = (wide && !dial) ? Math.round(w * ((kind == CINEMA) ? .6f : .38f)) : -1;
		lp.leftMargin = lp.rightMargin = dp(YoldaStyle.edge(getContext(), YoldaStyle.compact(getContext()) ? 18 : 24));
		if (wide && !dial) lp.rightMargin = 0;
		if (wide && ((kind == COVERS) || (kind == SCREENS))) { // ad soldaki kapağın başladığı yerde biter (800x480'de üstüne biniyordu)
			float ar = (kind == SCREENS) ? 1.5f : 1f, cw = Math.min(h * .8f, w * beside(w) / ar) * ar;
			lp.width = Math.max(dp(170), Math.min(lp.width, Math.round(w * center(w) - cw * 1.02f) - lp.leftMargin - dp(8)));
		}
		lp.topMargin = lp.bottomMargin = dp(low ? 2 : 10);
		boolean mid = dial || !wide;
		words.setGravity((dial ? Gravity.TOP : wide && (kind != CINEMA) ? Gravity.CENTER_VERTICAL : Gravity.BOTTOM)
				| (mid && (kind != CINEMA) ? Gravity.CENTER_HORIZONTAL : Gravity.START));
		int g = (mid && (kind != CINEMA)) ? Gravity.CENTER_HORIZONTAL : Gravity.START;
		texts.setGravity(g);
		for (TextView t : new TextView[]{tag, title, sub}) t.setGravity(g);
		crowded = (!wide && (kind == COVERS) && (h < dp(260))) || (dial && !bare && (h < dp(175))); // iki satırlık ad etiketi kapağın üstüne itiyordu (640x480)
		tiny = wide && !bare && (h < dp(138)); // çok alçak: yalnız ad ve düğmeler
		labels();
		title.setMaxLines(((low && ((kind != CINEMA) || (h < dp(130)))) || dial) ? 1 : 2); // filmde üstü resim: uzun ad ikinci satıra iner, "Hapishan…" diye kesilmez
		titleSp = YoldaStyle.type(low ? 22 : dial ? 30 : (!wide && !bare && (kind != CINEMA)) ? 23 : 27) * YoldaStyle.textScale(getContext());
		titleW = ((lp.width > 0) ? lp.width : w - lp.leftMargin) - lp.rightMargin;
		fitTitle();
		((LinearLayout.LayoutParams) title.getLayoutParams()).topMargin = dp(low ? 3 : 6);
		((LinearLayout.LayoutParams) sub.getLayoutParams()).topMargin = dp(low ? 3 : 5);
		LinearLayout.LayoutParams tl = (LinearLayout.LayoutParams) texts.getLayoutParams(), bl = (LinearLayout.LayoutParams) buttons.getLayoutParams();
		tl.height = dial ? 0 : -2;
		tl.weight = dial ? 1 : 0; // kadranda ad üstte, düğmeler altta; arası kadranın
		bl.topMargin = dp(low ? 8 : 14);
		post(() -> {
			relayout();
			moved();
		});
	}

	/** Yan yana düzende kapağın eni (sahnenin payı): dar sahnede düğmelere yer kalsın. */
	private float beside(float w) {
		return (w < dp(440)) ? .31f : .36f;
	}

	/** Yan yana düzende kapağın ortası. */
	private float center(float w) {
		return (w < dp(440)) ? .75f : .71f;
	}

	/** Test: ortadaki resmin boyu (dp); kadranda ve filmde -1. */
	public int coverForTest() {
		return ((kind == COVERS) || (kind == SCREENS)) ? Math.round(reel.cardH() / getResources().getDisplayMetrics().density) : -1;
	}

	/** Etiket satırının ortası; etiket yoksa ya da yazısı {@code right}'tan sağa uzanıyorsa -1. */
	private float tagRow(float right) {
		if ((tag.getVisibility() != VISIBLE) || (tag.getLayout() == null) || (tag.getHeight() == 0)) return -1;
		android.graphics.Rect r = new android.graphics.Rect(0, 0, tag.getWidth(), tag.getHeight());
		offsetDescendantRectToMyCoords(tag, r);
		return (r.left + tag.getPaddingLeft() + tag.getLayout().getLineMax(0) > right) ? -1 : r.exactCenterY() - reel.getTop();
	}

	/** Buzlu bölüm adın bittiği yere kadar tam, sonra söner; resmin yüz kısmı açık kalsın diye enin yarısını pek geçmez. */
	static float frostEnd(float words, float w) {
		return Math.max(w * .42f, Math.min(words, w * .62f));
	}

	/** Adın kartta bittiği yer (kartın solundan, px: zemin sahneden geniştir); henüz yerleşmediyse 0. */
	private float wordsEnd() {
		if ((titleW <= 0) || (title.getWidth() <= 0)) return 0;
		return inBack(title, true) + Math.min(titleW, title.getWidth());
	}

	/**
	 * Kartta adın altında kalan yer: düğmeler sahnenin dışında, kartın altındadır. Sayfa noktaları da buzun içinde kalır
	 * (kartın üstünden, px; yer yoksa çok büyük).
	 */
	private float underWords() {
		if (!bare || (texts.getHeight() <= 0)) return Float.MAX_VALUE;
		float y = inBack(texts, false) + texts.getHeight() + dp(4);
		if (dotY >= 0) y = Math.min(y, inBack(reel, false) + dotY - dp(12));
		return y;
	}

	/** Dar kartta yazıların başladığı yer (kartın üstünden, px). */
	private float wordsTop(int fh) {
		return (texts.getHeight() <= 0) ? (fh * .58f) : Math.max(fh * .3f, Math.min(inBack(texts, false) - dp(2), fh * .8f));
	}

	private int inBack(View v, boolean x) {
		int[] a = new int[2], b = new int[2];
		v.getLocationInWindow(a);
		back.getLocationInWindow(b);
		return x ? (a[0] - b[0]) : (a[1] - b[1]);
	}

	/** Test: adın bittiği yer ve alttaki buzun başladığı yer (zeminde px). */
	public float[] frostForTest() {
		return new float[]{wordsEnd(), underWords(), wordsTop(back.getHeight())};
	}

	private float dotX = -1, dotY = -1;

	/** Test: çizilen sayfa noktaları adın ya da alt yazının üstüne binmiyor. */
	public boolean dotsClearForTest() {
		if ((kind != CINEMA) || (dotY < 0)) return true;
		for (TextView t : new TextView[]{title, sub}) {
			if ((t.getVisibility() != VISIBLE) || (t.getLayout() == null)) continue;
			android.graphics.Rect r = new android.graphics.Rect(0, 0, t.getWidth(), t.getHeight());
			offsetDescendantRectToMyCoords(t, r);
			for (int i = 0; i < t.getLineCount(); i++) {
				float top = r.top + t.getPaddingTop() + t.getLayout().getLineTop(i), end = r.left + t.getPaddingLeft() + t.getLayout().getLineMax(i);
				if ((dotX < end) && (dotY > top) && (dotY < top + t.getLineHeight())) return false;
			}
		}
		return true;
	}

	/** Yerleşim sürerken değişen yazılar eski ölçüsünde kalıyor, sanatçı adı kesiliyordu (dikey, ilk açılış). */
	private void relayout() {
		for (View v : new View[]{tag, title, sub, texts}) v.forceLayout();
		words.requestLayout();
	}

	@Override
	protected void onAttachedToWindow() {
		super.onAttachedToWindow();
		if (!bare && (getParent() instanceof android.view.ViewGroup g)) g.setClipChildren(false); // düğmenin ışığı sahnenin altında düz çizgiyle kesiliyordu
	}

	@Override
	protected void onDetachedFromWindow() {
		super.onDetachedFromWindow();
		removeCallbacks(watch);
		reel.stop();
	}

	private boolean tiny, crowded;

	private void labels() {
		tag.setVisibility((tiny || crowded || (tag.length() == 0)) ? GONE : VISIBLE);
		sub.setVisibility((tiny || (sub.length() == 0)) ? GONE : VISIBLE);
	}

	private float titleSp;
	private int titleW;

	/** Uzun ad kesilmesin: satırlarına sığana dek küçülür (en az 18 sp; yine sığmazsa sonu üç nokta olur). */
	private void fitTitle() {
		if ((titleW <= 0) || (titleSp <= 0)) return;
		CharSequence s = title.getText();
		int max = title.getMaxLines();
		TextPaint p = new TextPaint(title.getPaint());
		float sd = getResources().getDisplayMetrics().scaledDensity, sp = titleSp;
		float least = (titleW < dp(200)) ? 14.5f : 18; // dar yerde ad kesilmesin, küçülsün
		for (; sp > least; sp -= 1) {
			p.setTextSize(sp * sd);
			if (android.text.StaticLayout.Builder.obtain(s, 0, s.length(), p, titleW).setIncludePad(false).build().getLineCount() <= max) break;
		}
		title.setTextSize(Math.max(sp, Math.min(least, titleSp)));
	}

	/** Video adlarının sonundaki #etiketler okunan yeri dolduruyordu. */
	static String tidy(String s) {
		if ((s == null) || (s.indexOf('#') < 0)) return (s == null) ? "" : s;
		String r = s.replaceAll("(^|\\s)#[\\p{L}\\p{N}_]*\\p{L}[\\p{L}\\p{N}_]*", " ").replaceAll("\\s+", " ").trim();
		return r.isEmpty() ? s : r;
	}

	/** Yer değişti: yazı, resimler ve arka plan ona uyar. */
	private void moved() {
		int n = items.size();
		if (n == 0) return;
		int i = index();
		if (i != shown) {
			shown = i;
			Item it = items.get(i);
			tag.setText((it.tag() == null) ? "" : it.tag().toUpperCase(new Locale("tr")));
			title.setText(tidy(it.title()));
			fitTitle();
			boolean none = (it.sub() == null) || it.sub().isEmpty();
			sub.setText(none ? "" : it.sub());
			labels();
			reel.setContentDescription("Öne çıkan: " + it.title());
			post(this::relayout);
			refresh();
		}
		float f = pos - Math.round(pos);
		float a = Math.max(0f, 1f - Math.abs(f) * 2.4f);
		texts.setAlpha(a);
		if (kind != DIAL) texts.setTranslationX(-f * dp(46));
		if (kind != DIAL) {
			int c = Math.round(pos);
			int near = (kind == CINEMA) ? 1 : 3; // sinema resmi büyük (~3,6 MB): yalnız yanındakiler bellekte
			for (int o = 0; o <= near; o++) {
				ask(c + o);
				if (o > 0) ask(c - o);
			}
			for (int k = 0; k < n; k++) { // uzaktakilerin resmi bırakılır
				int d = Math.floorMod(k - c, n);
				if ((Math.min(d, n - d) > near + ((kind == CINEMA) ? 0 : 1)) && ((faces[k].pic != null) || (faces[k].card != null))) {
					drop(faces[k]);
					faces[k].asked = false;
				}
			}
		}
		reel.invalidate();
		back.invalidate();
	}

	private void ask(int at) {
		int i = Math.floorMod(at, items.size());
		Face f = faces[i];
		Pic p = items.get(i).pic();
		if (f.asked || (p == null)) return;
		f.asked = true;
		int g = gen;
		java.lang.ref.WeakReference<YoldaStage> me = new java.lang.ref.WeakReference<>(this); // yavaş inen resim kapanan ekranı tutmasın
		try {
			p.load(b -> {
				YoldaStage s = me.get();
				if (s != null) s.arrived(g, f, b);
			});
		} catch (IllegalStateException ex) { // sayfa bu arada kapandı
			f.asked = false;
		}
	}

	private void arrived(int g, Face f, @Nullable Bitmap b) {
		if ((g != gen) || (b == null) || b.isRecycled()) return;
		if (!f.asked) return; // bu arada uzağa kaydırıldı
		f.pic = b;
		f.card = null;
		f.shader = null;
		try {
			Bitmap s = Bitmap.createScaledBitmap(b, 12, 12, true);
			if (s.getConfig() != Bitmap.Config.ARGB_8888) s = s.copy(Bitmap.Config.ARGB_8888, false);
			int[] px = new int[144];
			s.getPixels(px, 0, 12, 0, 0, 12, 12);
			int[] t = YoldaArt.tints(px);
			f.c1 = t[0];
			f.c2 = t[1];
			if ((kind == COVERS) || (kind == CINEMA)) f.blur = Bitmap.createScaledBitmap(s, 72, 72, true); // iki kez yumuşar: ucuz bulanıklık
			if (kind == CINEMA) f.blur = Bitmap.createScaledBitmap(f.blur, 288, 288, true); // birleşik boyada büyütülünce kare kare görünüyordu
		} catch (Throwable ignore) { // renk okunamazsa kendi rengi kalır
		}
		reel.invalidate();
		back.invalidate();
	}

	/** Başka yerden (şerit, direksiyon) başlatılan ya da durdurulan yayında düğme de değişsin. */
	private final Runnable watch = new Runnable() {
		@Override
		public void run() {
			removeCallbacks(this);
			if (!isAttachedToWindow() || !isShown()) return;
			if (!items.isEmpty() && (on != null) && (on.test(index()) != playing)) refresh();
			postDelayed(this, 1500);
		}
	};

	@Override
	public void onVisibilityAggregated(boolean isVisible) {
		super.onVisibilityAggregated(isVisible);
		if (watch == null) return; // üst sınıfın kurucusundan
		removeCallbacks(watch);
		if (isVisible) postDelayed(watch, 1500);
	}

	// ---- arka plan ----

	/** Sayfayı dolduran ışık ya da sinema resmi; liste yukarı kayınca kararır. */
	private final class Back extends View {
		private final Paint p = new Paint(Paint.FILTER_BITMAP_FLAG);
		private final Paint veil = new Paint();
		private final Matrix m = new Matrix();
		private float dim;
		private int veilW, veilH;
		private boolean veilWide;
		private Shader top, left;

		Back(Context c) {
			super(c);
			setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
			if (!YoldaPane.wanted(c)) { // dikey: üstteki düğme satırının altında düz bir çizgiyle başlamasın
				setVerticalFadingEdgeEnabled(true);
				setFadingEdgeLength(YoldaStage.this.dp(72));
			}
		}

		@Override
		protected float getTopFadingEdgeStrength() {
			return bare ? 0 : 1;
		}

		@Override
		protected float getBottomFadingEdgeStrength() {
			return 0;
		}

		void dim(float d) {
			if (Math.abs(d - dim) < .01f) return;
			dim = d;
			setAlpha(1f - .72f * d);
		}

		@Override
		public boolean hasOverlappingRendering() {
			return false;
		}

		@Override
		protected void onDraw(@NonNull Canvas c) {
			int w = getWidth(), h = getHeight(), n = items.size();
			if ((n == 0) || (w <= 0) || (h <= 0)) return;
			int i0 = (int) Math.floor(pos);
			float f = pos - i0;
			if (!bare) { // sayfa: ortak cam ve manzara görünür kalır, sahne ona yalnız ışık düşürür
				Face a = faces[Math.floorMod(i0, n)], b = faces[Math.floorMod(i0 + 1, n)];
				place();
				if ((kind != CINEMA) || (a.pic == null)) light(c, a, 1 - f, w, h);
				if ((f > .001f) && ((kind != CINEMA) || (b.pic == null))) light(c, b, f, w, h);
				if ((kind == CINEMA) && wide) {
					if ((a.pic != null) && (f < .999f)) screen(c, a, -f, w, h);
					if ((b.pic != null) && (f > .001f)) screen(c, b, 1 - f, w, h);
				} else if (kind == CINEMA) {
					if ((a.pic != null) && (f < .999f)) poster(c, a, -f, w, h);
					if ((b.pic != null) && (f > .001f)) poster(c, b, 1 - f, w, h);
				}
				shade(c, w, h);
				return;
			}
			if (kind == CINEMA) {
				if (f < .999f) film(c, faces[Math.floorMod(i0, n)], -f, w, h);
				if (f > .001f) film(c, faces[Math.floorMod(i0 + 1, n)], 1 - f, w, h);
			} else {
				Face a = faces[Math.floorMod(i0, n)], b = faces[Math.floorMod(i0 + 1, n)];
				glow(c, a, 1f, w, h);
				if (f > .001f) glow(c, b, f, w, h);
			}
			veil(c, w, h);
		}

		/** Ortadaki resmin sayfadaki yeri (sayfa kaymamışken). */
		private float cx, cy;

		private void place() {
			cx = reel.centerX();
			cy = reel.centerY();
			for (View v = reel; (v != null) && (v != getParent()); v = (v.getParent() instanceof View x) ? x : null) {
				cx += v.getLeft();
				cy += v.getTop();
			}
		}

		/**
		 * Ortadaki resmin rengi, ondan çevreye sönen ışık olarak cama düşer (kullanıcı isteği 27 Ara: "arka planla uyumlu
		 * olsun, geçiş kötü"). Zemin opaktı: manzara kayboluyor, ışık da kaydırılan alanın kenarında kesiliyordu.
		 */
		private void light(Canvas c, Face a, float k, int w, int h) {
			if (k <= .001f) return;
			float big = Math.max(w, h);
			p.setDither(true);
			p.setAlpha(255);
			p.setShader(new RadialGradient(w * .04f, h * 1.02f, big * .62f, alpha(a.c2, Math.round(105 * k)), alpha(a.c2, 0), Shader.TileMode.CLAMP));
			c.drawRect(0, 0, w, h, p);
			p.setShader(spot(a.c1, big * .7f, k));
			c.drawRect(0, 0, w, h, p);
			p.setShader(null);
		}

		private RadialGradient spot(int color, float r, float k) {
			return new RadialGradient(cx, cy, r, new int[]{alpha(color, Math.round(190 * k)), alpha(color, Math.round(112 * k)), alpha(color, Math.round(38 * k)), alpha(color, 0)},
					new float[]{0f, .34f, .7f, 1f}, Shader.TileMode.CLAMP);
		}

		/** Sinema, camın içinde: resim sağda durur, sola ve alta doğru sönüp cama karışır; adın altında yalnız renkleri kalır. */
		private void screen(Canvas c, Face a, float d, int w, int h) {
			float x = d * w, s = Math.max(w * 1.02f / a.pic.getWidth(), h / (float) a.pic.getHeight());
			c.save();
			c.clipRect(Math.max(0, x), 0, Math.min(w, x + w), h);
			p.setDither(true);
			p.setAlpha(255);
			m.setScale(s, s);
			m.postTranslate(x + (w - a.pic.getWidth() * s) / 2 - d * w * .35f, (h - a.pic.getHeight() * s) * .3f);
			Shader down = new LinearGradient(0, h * .5f, 0, h * .97f, 0xFF000000, 0, Shader.TileMode.CLAMP);
			if (a.blur != null) {
				BitmapShader soft = new BitmapShader(a.blur, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
				Matrix mb = new Matrix();
				mb.setScale(a.pic.getWidth() / (float) a.blur.getWidth(), a.pic.getHeight() / (float) a.blur.getHeight());
				mb.postConcat(m);
				soft.setLocalMatrix(mb);
				Shader across = new LinearGradient(0, 0, w * .74f, 0, new int[]{0x26000000, 0xB3000000, 0}, new float[]{0f, .6f, 1f}, Shader.TileMode.CLAMP);
				p.setShader(new ComposeShader(soft, new ComposeShader(across, down, PorterDuff.Mode.DST_IN), PorterDuff.Mode.DST_IN));
				c.drawRect(x, 0, x + w, h, p);
			}
			BitmapShader bs = new BitmapShader(a.pic, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
			bs.setLocalMatrix(m);
			p.setShader(new ComposeShader(bs, new ComposeShader(right(w), down, PorterDuff.Mode.DST_IN), PorterDuff.Mode.DST_IN));
			c.drawRect(x, 0, x + w, h, p);
			p.setShader(null);
			c.restore();
		}

		/** Dar sayfada sinema: resim üstte net, adın arkasında yalnız renkleri kalır, altta cama karışır. */
		private void poster(Canvas c, Face a, float d, int w, int h) {
			int fh = Math.min(h, reel.bottomIn(this) + dp(30));
			if (fh <= 0) return;
			float x = d * w, s = Math.max(w * 1.02f / a.pic.getWidth(), fh / (float) a.pic.getHeight());
			c.save();
			c.clipRect(Math.max(0, x), 0, Math.min(w, x + w), fh);
			p.setDither(true);
			p.setAlpha(255);
			m.setScale(s, s);
			m.postTranslate(x + (w - a.pic.getWidth() * s) / 2 - d * w * .35f, (fh - a.pic.getHeight() * s) * .3f);
			if (a.blur != null) {
				BitmapShader soft = new BitmapShader(a.blur, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
				Matrix mb = new Matrix();
				mb.setScale(a.pic.getWidth() / (float) a.blur.getWidth(), a.pic.getHeight() / (float) a.blur.getHeight());
				mb.postConcat(m);
				soft.setLocalMatrix(mb);
				p.setShader(new ComposeShader(soft, new LinearGradient(0, 0, 0, fh, new int[]{0xFF000000, 0xD9000000, 0}, new float[]{0f, .55f, 1f}, Shader.TileMode.CLAMP), PorterDuff.Mode.DST_IN));
				c.drawRect(x, 0, x + w, fh, p);
			}
			BitmapShader bs = new BitmapShader(a.pic, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
			bs.setLocalMatrix(m);
			p.setShader(new ComposeShader(bs, new LinearGradient(0, fh * .36f, 0, fh * .62f, 0xFF000000, 0, Shader.TileMode.CLAMP), PorterDuff.Mode.DST_IN));
			c.drawRect(x, 0, x + w, fh, p);
			p.setShader(null);
			c.restore();
		}

		/** Sinema resminin göründüğü sağ bölge. */
		private Shader right(int w) {
			return new LinearGradient(w * .4f, 0, w * .76f, 0, 0, 0xFF000000, Shader.TileMode.CLAMP);
		}

		/** Sayfadaki karartı: camın kendisi zaten koyu; yalnız adın ve (sinemada) resmin üstündeki başlığın altı. */
		private void shade(Canvas c, int w, int h) {
			if ((veilW != w) || (veilH != h) || (veilWide != wide)) {
				veilWide = wide;
				veilW = w;
				veilH = h;
				boolean film = kind == CINEMA;
				if (!wide) top = new LinearGradient(0, 0, 0, h, film ? new int[]{0xB3000000, 0x80000000, 0x8C000000, 0x4D000000} : new int[]{0x66000000, 0x4D000000, 0x59000000, 0x80000000},
						new float[]{0f, .3f, .55f, 1f}, Shader.TileMode.CLAMP);
				else top = film ? new ComposeShader(new LinearGradient(0, 0, 0, h * .62f, new int[]{0xB3000000, 0x80000000, 0}, new float[]{0f, .45f, 1f}, Shader.TileMode.CLAMP),
						new LinearGradient(w * .1f, 0, w * .6f, 0, 0x40000000, 0xFF000000, Shader.TileMode.CLAMP), PorterDuff.Mode.DST_IN) : null;
				left = new LinearGradient(0, 0, w * .66f, 0, film ? 0x73000000 : 0x4D000000, 0, Shader.TileMode.CLAMP);
			}
			veil.setDither(true);
			if (top != null) {
				veil.setShader(top);
				c.drawRect(0, 0, w, h, veil);
			}
			if (!wide || (kind == DIAL)) return;
			veil.setShader(left);
			c.drawRect(0, 0, w, h, veil);
		}

		private void glow(Canvas c, Face a, float alpha, int w, int h) {
			int al = Math.round(alpha * 255);
			if (a.blur != null) {
				m.reset();
				float s = Math.max(w * 1.15f / a.blur.getWidth(), h * 1.15f / a.blur.getHeight());
				m.setScale(s, s);
				m.postTranslate((w - a.blur.getWidth() * s) / 2, (h - a.blur.getHeight() * s) / 2);
				p.setShader(null);
				p.setAlpha(al);
				c.drawBitmap(a.blur, m, p);
				return;
			}
			p.setAlpha(255);
			p.setShader(new LinearGradient(0, 0, w * .6f, h, mix(a.c1, .62f, al), mix(a.c2, .86f, al), Shader.TileMode.CLAMP));
			c.drawRect(0, 0, w, h, p);
			p.setShader(new RadialGradient(wide ? w * .72f : w * .5f, h * .34f, Math.max(w, h) * .55f,
					new int[]{alpha(a.c1, Math.round(al * .62f)), alpha(a.c1, 0)}, null, Shader.TileMode.CLAMP));
			c.drawRect(0, 0, w, h, p);
			p.setShader(null);
		}

		/** Sinema: resim sahnenin altına kadar iner, altı sönerek duvar kâğıdına karışır; kayarken geriden gelir. */
		private void film(Canvas c, Face a, float d, int w, int h) {
			int fh = wide ? h : Math.min(h, reel.bottomIn(this) + dp(30));
			float x = d * w;
			c.save();
			c.clipRect(Math.max(0, x), 0, Math.min(w, x + w), fh);
			p.setAlpha(255);
			if (a.pic == null) {
				p.setShader(new LinearGradient(x, 0, x + w, fh, mix(a.c1, .5f, 255), mix(a.c2, .8f, 255), Shader.TileMode.CLAMP));
				c.drawRect(x, 0, x + w, fh, p);
			} else {
				float s = Math.max(w * 1.02f / a.pic.getWidth(), fh / (float) a.pic.getHeight());
				BitmapShader bs = new BitmapShader(a.pic, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
				m.reset();
				m.setScale(s, s);
				m.postTranslate(x + (w - a.pic.getWidth() * s) / 2 - d * w * .35f, (fh - a.pic.getHeight() * s) * .3f);
				bs.setLocalMatrix(m);
				float t = wordsTop(fh); // dar kart: keskin resim adın üstünde biter, altında yalnız buzlusu sürer (sönerken altından yazısı sızıyordu)
				p.setShader(wide ? bs : new ComposeShader(bs, (a.blur != null) ? new LinearGradient(0, t - dp(18), 0, t, 0xFF000000, 0, Shader.TileMode.CLAMP)
						: new LinearGradient(0, fh * .62f, 0, fh, 0xFF000000, 0, Shader.TileMode.CLAMP), PorterDuff.Mode.DST_IN));
				c.drawRect(x, 0, x + w, fh, p);
				if (a.blur != null) { // resmin kendi yazıları başlığın arkasından okunuyordu: adın durduğu yer buzlanır
					BitmapShader soft = new BitmapShader(a.blur, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
					Matrix mb = new Matrix();
					mb.setScale(a.pic.getWidth() / (float) a.blur.getWidth(), a.pic.getHeight() / (float) a.blur.getHeight());
					mb.postConcat(m);
					soft.setLocalMatrix(mb);
					float e = frostEnd(wordsEnd(), w);
					Shader mask = wide ? new LinearGradient(x + e, 0, x + e + w * .2f, 0, 0xFF000000, 0, Shader.TileMode.CLAMP)
							: new LinearGradient(0, t - dp(44), 0, t - dp(18), 0, 0xFF000000, Shader.TileMode.CLAMP);
					if (!wide) mask = new ComposeShader(mask, new LinearGradient(0, fh * .62f, 0, fh, 0xFF000000, 0, Shader.TileMode.CLAMP), PorterDuff.Mode.DST_IN);
					p.setShader(new ComposeShader(soft, mask, PorterDuff.Mode.DST_IN));
					c.drawRect(x, 0, x + w, fh, p);
					float b = underWords();
					if (wide && (b > fh * .4f) && (b < fh)) { // düğmelerin arkası da: resmin alt yazısı simgelere karışıyordu
						p.setShader(new ComposeShader(soft, new LinearGradient(0, b - dp(14), 0, b + dp(6), 0, 0xFF000000, Shader.TileMode.CLAMP), PorterDuff.Mode.DST_IN));
						c.drawRect(x, b - dp(14), x + w, fh, p);
					}
				}
			}
			p.setShader(null);
			c.restore();
		}

		/** Yazılar okunsun: üstte başlık, solda ad, altta liste için yumuşak karartı. */
		private void veil(Canvas c, int w, int h) {
			if ((veilW != w) || (veilH != h) || (veilWide != wide)) {
				veilWide = wide;
				veilW = w;
				veilH = h;
				boolean film = kind == CINEMA;
				top = new LinearGradient(0, 0, 0, h, film ? new int[]{0xCC000000, 0x8C000000, wide ? 0x33000000 : 0x8C000000, wide ? 0xD9000000 : 0xE6000000} : new int[]{0x73000000, 0x40000000, 0x66000000, 0xBF000000},
						film ? new float[]{0f, .3f, .55f, 1f} : new float[]{0f, .3f, .5f, 1f}, Shader.TileMode.CLAMP);
				left = new LinearGradient(0, 0, w * .75f, 0, film ? 0xCC000000 : 0x59000000, 0, Shader.TileMode.CLAMP);
			}
			veil.setShader(top);
			c.drawRect(0, 0, w, h, veil);
			if (!wide || (kind == DIAL)) return;
			veil.setShader(left);
			c.drawRect(0, 0, w, h, veil);
		}
	}

	private static int alpha(int c, int a) {
		return (c & 0xFFFFFF) | (Math.max(0, Math.min(255, a)) << 24);
	}

	private static int mix(int c, float dark, int a) {
		return alpha(androidx.core.graphics.ColorUtils.blendARGB(c | 0xFF000000, 0xFF06070E, dark), a);
	}

	// ---- kaydırılan sıra ----

	private final class Reel extends View {
		private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
		private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
		private final TextPaint tp = new TextPaint(Paint.ANTI_ALIAS_FLAG);
		private final Camera cam = new Camera();
		private final Matrix m = new Matrix();
		private final RectF r = new RectF();
		private final Path path = new Path();
		private final int slop = ViewConfiguration.get(getContext()).getScaledTouchSlop();
		private float downX, downY, downPos, goal, speed;
		private boolean drag, run, user;
		private long last;
		@Nullable
		private VelocityTracker vt;
		private final int accent = YoldaKit.accent(getContext()) | 0xFF000000;

		Reel(Context c) {
			super(c);
			setClickable(true);
			tp.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
			tp.setTextAlign(Paint.Align.CENTER);
			line.setStrokeCap(Paint.Cap.ROUND);
			if ((kind == COVERS) || (kind == SCREENS)) { // yandaki resimler kenarda kesilmez, solar
				setHorizontalFadingEdgeEnabled(true);
				setFadingEdgeLength(dp(34));
			}
		}

		@Override
		protected float getLeftFadingEdgeStrength() {
			return bare ? 0 : 1;
		}

		@Override
		protected float getRightFadingEdgeStrength() {
			return bare ? 0 : 1;
		}

		int bottomIn(View other) {
			int[] a = new int[2], b = new int[2];
			getLocationInWindow(a);
			other.getLocationInWindow(b);
			return a[1] - b[1] + getHeight();
		}

		boolean moving() {
			return run;
		}

		/** Çalan radyonun dalgası ya da süren kayma varsa yeniden çizer. */
		void awake() {
			invalidate();
		}

		void stop() {
			run = drag = false;
			removeCallbacks(tell);
		}

		void to(int at, boolean byUser) {
			goal = at;
			user = byUser;
			if (!YoldaMotion.motionOn() || !isAttachedToWindow()) {
				pos = at;
				run = false;
				speed = 0;
				moved();
				done();
				return;
			}
			run = true;
			last = 0;
			postInvalidateOnAnimation();
		}

		private void done() {
			int n = items.size();
			if (n > 0) pos = Math.floorMod(Math.round(pos), n);
			if (user && (settled != null)) {
				removeCallbacks(tell);
				postDelayed(tell, 650); // kadran birkaç istasyon geçerken her birini açmasın
			}
			user = false;
		}

		private final Runnable tell = () -> {
			if ((settled != null) && !items.isEmpty() && !drag && !run) settled.accept(index());
		};

		/** Yay gibi yerine oturur: kare süresinden bağımsız, sekmeden. */
		private void tick() {
			long now = android.os.SystemClock.uptimeMillis();
			float dt = (last == 0) ? .016f : Math.min(.04f, (now - last) / 1000f);
			last = now;
			float k = 11f, x = pos - goal, t = (speed + k * x) * dt, e = (float) Math.exp(-k * dt);
			pos = goal + (x + t) * e;
			speed = (speed - k * t) * e;
			if ((Math.abs(pos - goal) < .002f) && (Math.abs(speed) < .02f)) {
				pos = goal;
				speed = 0;
				run = false;
				moved();
				done();
			} else {
				moved();
				postInvalidateOnAnimation();
			}
		}

		private float stepPx() {
			return (kind == DIAL) ? dp(104) : (kind == CINEMA) ? Math.max(1, getWidth()) : cardW() * .78f;
		}

		@Override
		public boolean onTouchEvent(MotionEvent e) {
			int n = items.size();
			if ((n == 0) || bare) return false;
			switch (e.getActionMasked()) {
				case MotionEvent.ACTION_DOWN -> {
					downX = e.getX();
					downY = e.getY();
					downPos = pos;
					drag = false;
					run = false;
					removeCallbacks(tell);
					if (vt != null) vt.recycle();
					vt = VelocityTracker.obtain();
					vt.addMovement(e);
				}
				case MotionEvent.ACTION_MOVE -> {
					if (vt != null) vt.addMovement(e);
					float dx = e.getX() - downX;
					if (!drag && (n > 1) && (Math.abs(dx) > slop) && (Math.abs(dx) > Math.abs(e.getY() - downY))) {
						drag = true;
						touchAt = android.os.SystemClock.uptimeMillis();
						downX = e.getX();
						downPos = pos;
						dx = 0;
						if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
					}
					if (drag) {
						int was = Math.round(pos);
						pos = downPos - dx / stepPx();
						if ((kind == DIAL) && (Math.round(pos) != was)) YoldaStyle.haptic(this); // kadranın tık sesi gibi
						moved();
					}
				}
				case MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
					float v = 0;
					if (vt != null) {
						vt.addMovement(e);
						vt.computeCurrentVelocity(1000);
						v = -vt.getXVelocity() / stepPx();
						vt.recycle();
						vt = null;
					}
					boolean up = e.getActionMasked() == MotionEvent.ACTION_UP;
					if (drag) {
						drag = false;
						float far = (kind == DIAL) ? 9 : (kind == CINEMA) ? 1 : 3;
						float to = pos + Math.max(-far, Math.min(far, v * ((kind == DIAL) ? .22f : .16f)));
						if ((kind == CINEMA) && (Math.abs(v) > 1.2f)) to = (v > 0) ? (float) Math.ceil(pos) : (float) Math.floor(pos);
						speed = v;
						to(Math.round(to), true);
					} else if (up && (Math.abs(e.getX() - downX) <= slop) && (Math.abs(e.getY() - downY) <= slop)) {
						if (pos != Math.round(pos)) to(Math.round(pos), true);
						performClick();
						tap(e.getX());
					} else if (pos != Math.round(pos)) to(Math.round(pos), false);
				}
				default -> {
				}
			}
			return true;
		}

		@Override
		public boolean performClick() {
			super.performClick();
			return true;
		}

		private void tap(float x) {
			float d = x - centerX();
			if (kind == DIAL) {
				int by = Math.round(d / stepPx());
				if (by != 0) to(Math.round(pos) + by, true);
				else press();
			} else if ((kind != CINEMA) && (Math.abs(d) > cardW() / 2) && (items.size() > 1)) to(Math.round(pos) + ((d > 0) ? 1 : -1), true);
			else if (!playing) press(); // resme dokunmak durdurmaz, yalnız açar
		}

		// ---- çizim ----

		private float centerX() {
			return (!wide || (kind == DIAL) || (kind == CINEMA)) ? getWidth() / 2f : getWidth() * center(getWidth());
		}

		float centerY() {
			return (kind == DIAL) ? getHeight() * .55f : wide ? getHeight() * .47f : dp(8) + cardH() / 2;
		}

		private float cardH() {
			float h = getHeight();
			float byH = wide ? h * .8f : Math.min(h * .5f, above);
			float ar = (kind == SCREENS) ? 1.5f : 1f;
			return Math.min(byH, getWidth() * (wide ? beside(getWidth()) : .62f) / ar);
		}

		private float cardW() {
			return Math.max(1, cardH() * ((kind == SCREENS) ? 1.5f : 1f));
		}

		@Override
		protected void onDraw(@NonNull Canvas c) {
			if (run) tick();
			int n = items.size();
			if ((n == 0) || (getWidth() <= 0)) return;
			c.save();
			if (!bare) c.clipRect(0, 0, getWidth(), getHeight()); // sayfa artık kesmiyor
			if (kind == DIAL) dial(c, n);
			else if (kind != CINEMA) flow(c, n);
			else dots(c, n);
			c.restore();
		}

		/** Dar yerleşimde resme kalan yer: yazının üstü. Ad en uzun hâliyle hesaplanır (resimler kaydırırken titremesin). */
		private float above = Float.MAX_VALUE;

		private void fitAbove() {
			if (wide || (texts.getHeight() <= 0)) return;
			float full = titleSp * getResources().getDisplayMetrics().scaledDensity / Math.max(1, title.getTextSize()); // küçülen adda resim büyümesin
			int text = tag.getHeight() + Math.round(title.getLineHeight() * full) * title.getMaxLines() + sub.getLineHeight() + buttons.getHeight() + dp(8 + 14 + 11);
			float a = Math.max(dp(48), words.getBottom() - text - dp(8 + 6));
			if (Math.abs(a - above) < 2) return;
			above = a;
			for (Face f : faces) {
				f.card = null;
				f.shader = null;
			}
		}

		private void flow(Canvas c, int n) {
			fitAbove();
			float ch = cardH(), cw = cardW(), cx = centerX(), cy = centerY();
			int mid = Math.round(pos), span = Math.min(3, (n - 1 + 1) / 2);
			for (int o = span; o >= 0; o--) { // uzaktan yakına
				if (o > 0) one(c, mid - o, n, cx, cy, cw, ch);
				if ((o > 0) && ((mid + o) - (mid - o) < n)) one(c, mid + o, n, cx, cy, cw, ch);
				if (o == 0) one(c, mid, n, cx, cy, cw, ch);
			}
		}

		private void one(Canvas c, int at, int n, float cx, float cy, float cw, float ch) {
			float d = at - pos, ad = Math.abs(d), side = Math.max(-1, Math.min(1, d));
			float fade = Math.max(0, Math.min(1, 3.2f - ad));
			if (fade <= 0) return;
			int i = Math.floorMod(at, n);
			Face f = faces[i];
			card(f, items.get(i), Math.round(cw), Math.round(ch));
			if (f.shader == null) return;
			float s = 1f - .2f * Math.min(1, ad) - .07f * Math.max(0, ad - 1);
			float x = cx + side * cw * .66f + (d - side) * cw * .4f;
			if (wide && (d < -.5f)) { // soldakiler adın üstüne binmesin: yazıya girdikçe solar
				float over = words.getRight() - (x - s * cw * .44f);
				fade *= Math.max(0, Math.min(1, 1.35f - .75f * Math.max(0, Math.min(1, ad - 1)) - over / (cw * .3f))); // ikincisi yazının arkasında hiç kalmaz
				if (fade <= .01f) return;
			}
			c.save();
			c.translate(x, cy);
			c.scale(s, s);
			cam.save();
			cam.setLocation(0, 0, -8 * getResources().getDisplayMetrics().density);
			cam.rotateY(-side * 34);
			cam.getMatrix(m);
			cam.restore();
			c.concat(m);
			float w2 = cw / 2, h2 = ch / 2, q = dp(16);
			if (bare && (ad < .6f)) { // ortadakinin altında kendi renginde ışık (sayfada bunu Back çizer: burada kenarda kesiliyordu)
				float g = 1 - ad / .6f;
				p.setShader(new RadialGradient(0, h2 * .35f, cw * .95f, new int[]{alpha(f.c1, Math.round(150 * g)), alpha(f.c1, 0)}, null, Shader.TileMode.CLAMP));
				c.drawCircle(0, h2 * .35f, cw * .95f, p);
			}
			f.shader.setLocalMatrix(null);
			m.setTranslate(-w2, -h2);
			f.shader.setLocalMatrix(m);
			r.set(-w2, -h2, w2, h2);
			p.setShader(f.shader);
			p.setAlpha(Math.round(255 * fade));
			c.drawRoundRect(r, q, q, p);
			// yansıma: aynı resim ters, uçta kaybolur
			float rh = Math.max(dp(4), Math.min(ch * .26f, (getHeight() - cy) / s - h2)); // sahnenin altında kesilmeden biter
			m.setScale(1, -1);
			m.postTranslate(-w2, h2 + ch + dp(3));
			f.shader.setLocalMatrix(m);
			p.setShader(new ComposeShader(f.shader, new LinearGradient(0, h2 + dp(3), 0, h2 + rh, 0x55000000, 0, Shader.TileMode.CLAMP), PorterDuff.Mode.DST_IN));
			c.drawRect(-w2, h2 + dp(3), w2, h2 + rh, p);
			p.setShader(null);
			p.setAlpha(255);
			if (ad > .02f) { // yandakiler geride: koyulaşır
				p.setColor(alpha(0xFF000000, Math.round(Math.min(1, ad) * 110 * fade)));
				c.drawRoundRect(r, q, q, p);
				p.setColor(0xFF000000);
			}
			line.setStyle(Paint.Style.STROKE);
			line.setStrokeWidth(Math.max(1, dp(1)));
			line.setColor(alpha(0xFFFFFFFF, Math.round((90 - 50 * Math.min(1, ad)) * fade)));
			c.drawRoundRect(r, q, q, line);
			c.restore();
		}

		/** Kartın hazır resmi: kapak kırpılır; logo beyaz ekranda ortalanır, logo yoksa adı yazılır. */
		private void card(Face f, Item it, int w, int h) {
			if ((f.shader != null) || (w <= 0) || (h <= 0)) return;
			float k = Math.min(1f, 480f / Math.max(w, h)); // bellek: kart resmi en çok ~0,9 MB
			int bw = Math.max(1, Math.round(w * k)), bh = Math.max(1, Math.round(h * k));
			try {
				if (f.card == null) {
					Bitmap b = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888);
					Canvas c = new Canvas(b);
					Paint q = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
					boolean logo = kind == SCREENS;
					if (logo) c.drawColor(0xFFF7F8FA);
					else {
						q.setShader(new LinearGradient(0, 0, bw, bh, f.c1, f.c2, Shader.TileMode.CLAMP));
						c.drawRect(0, 0, bw, bh, q);
						q.setShader(null);
					}
					Bitmap src = f.pic;
					if ((src != null) && (src.getConfig() == Bitmap.Config.HARDWARE)) src = src.copy(Bitmap.Config.ARGB_8888, false);
					if (src != null) {
						float in = logo ? .16f * bh : 0, sx = (bw - 2 * in) / src.getWidth(), sy = (bh - 2 * in) / src.getHeight();
						float s = logo ? Math.min(sx, sy) : Math.max(sx, sy);
						float iw = src.getWidth() * s, ih = src.getHeight() * s;
						c.drawBitmap(src, null, new RectF((bw - iw) / 2, (bh - ih) / 2, (bw + iw) / 2, (bh + ih) / 2), q);
					} else {
						TextPaint t = new TextPaint(Paint.ANTI_ALIAS_FLAG);
						t.setTypeface(Typeface.DEFAULT_BOLD);
						t.setTextAlign(Paint.Align.CENTER);
						t.setColor(logo ? it.color() | 0xFF000000 : 0xE6FFFFFF);
						t.setTextSize(bh * .3f);
						String s = initials(it.title());
						float tw = t.measureText(s);
						if (tw > bw * .8f) t.setTextSize(bh * .3f * bw * .8f / tw);
						c.drawText(s, bw / 2f, bh / 2f - (t.ascent() + t.descent()) / 2, t);
					}
					f.card = b;
				}
				Bitmap b = f.card;
				if ((b.getWidth() != w) || (b.getHeight() != h)) { // gölgelendirici yerel ölçekte çalışsın diye kart boyuna büyütülür
					f.card = b = Bitmap.createScaledBitmap(b, w, h, true);
				}
				f.shader = new BitmapShader(b, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
			} catch (Throwable ex) { // bellek darsa kart çizilmez, sayfa çalışır
				f.card = null;
			}
		}

		/** Sinemada kaçıncı resimde olduğumuz: sağ altta küçük noktalar. */
		private void dots(Canvas c, int n) {
			int k = Math.min(n, 8);
			if (k < 2) return;
			float x = getWidth() - dp(22) - (k - 1) * dp(11), y = getHeight() - dp(36);
			if (!wide) { // dar kartta ad boydan boya: noktalar iki satırlık adın üstüne biniyordu, etiketin satırına çıkar
				y = tagRow(x - dp(10));
				if (y < 0) {
					dotY = -1;
					return;
				}
			}
			if (bare && (dotY != y)) back.invalidate(); // buz noktaların yerini de kapsar
			dotX = x;
			dotY = y;
			line.setStyle(Paint.Style.FILL);
			for (int i = 0; i < k; i++) {
				float d = Math.abs(i - pos);
				d = Math.min(1, Math.min(d, Math.abs(n - d)));
				line.setColor(alpha(0xFFFFFFFF, Math.round(255 - 150 * d)));
				c.drawCircle(x + i * dp(11), y, dp(2.4f) + dp(1.6f) * (1 - d), line);
			}
		}

		/** Radyo kadranı: büyük bir tekerleğin üst kenarı; istasyonlar çentik, ortada ışıklı ibre. */
		private void dial(Canvas c, int n) {
			if (tiny) return; // kadrana yer yok: ad ve ‹ Dinle ›
			float w = getWidth(), h = getHeight(), cx = w / 2, st = stepPx();
			float below = buttons.getHeight() + dp(12), above = Math.min(h * .45f, title.getBottom() + dp(8));
			if (sub.getVisibility() == VISIBLE) above = Math.min(h * .5f, sub.getBottom() + dp(6));
			float room = Math.max(dp(bare ? 40 : 24), h - below - above), y0 = above + Math.min(room * .3f, dp(26));
			float rad = w * 1.35f, tall = Math.min(dp(30), room * .34f);
			boolean anim = playing && YoldaMotion.motionOn() && isShown();
			if (playing) { // ibreden yayılan yayın dalgası
				float ph = anim ? (android.os.SystemClock.uptimeMillis() % 2600) / 2600f : .4f;
				line.setStyle(Paint.Style.STROKE);
				line.setStrokeWidth(dp(2));
				float far = bare ? w * .3f : Math.max(dp(40), Math.min(w * .3f, Math.min(y0 + tall / 2, h - y0 - tall / 2) - dp(18))); // sahnenin kenarında kesilmesin
				for (int i = 0; i < 4; i++) {
					float q = (ph + i / 4f) % 1f;
					line.setColor(alpha(accent, Math.round(120 * (1 - q) * Math.min(1, q * 5))));
					c.drawCircle(cx, y0 + tall / 2, dp(16) + q * far, line);
				}
			}
			line.setStyle(Paint.Style.STROKE);
			int i0 = (int) Math.floor(pos - cx / st) - 1, i1 = (int) Math.ceil(pos + cx / st) + 1;
			float ts = 13 * getResources().getDisplayMetrics().scaledDensity * YoldaStyle.textScale(getContext());
			tp.setTextSize(Math.max(ts, 12 * getResources().getDisplayMetrics().scaledDensity));
			float nameY = tall + tp.getTextSize() * 1.35f;
			boolean names = room >= tall + tp.getTextSize() * 1.8f;
			for (int i = i0; i <= i1; i++) {
				for (int k = 0; k < 5; k++) {
					float dx = (i + k / 5f - pos) * st, ad = Math.abs(dx);
					if (ad > cx) continue;
					float drop = rad - (float) Math.sqrt(rad * rad - dx * dx), fade = 1 - (float) Math.pow(ad / cx, 2.2);
					boolean big = k == 0;
					float hot = Math.max(0, 1 - ad / (st * .6f));
					line.setStrokeWidth(big ? dp(3) : Math.max(1, dp(1.5f)));
					line.setColor(alpha(androidx.core.graphics.ColorUtils.blendARGB(0xFFFFFFFF, accent, big ? hot : hot * .5f), Math.round((big ? 235 : 110) * fade)));
					float len = big ? tall : tall * .5f;
					c.drawLine(cx + dx, y0 + drop, cx + dx, y0 + drop + len, line);
					if (!big || !names) continue;
					String s = items.get(Math.floorMod(i, n)).title();
					CharSequence t = TextUtils.ellipsize(s, tp, st - dp(10), TextUtils.TruncateAt.END);
					tp.setColor(alpha(0xFFFFFFFF, Math.round((255 - 90 * (1 - hot)) * fade)));
					c.drawText(t, 0, t.length(), cx + dx, y0 + drop + nameY, tp);
				}
			}
			// ibre
			p.setShader(new RadialGradient(cx, y0 + tall / 2, tall * 1.6f, new int[]{alpha(accent, 130), alpha(accent, 0)}, null, Shader.TileMode.CLAMP));
			c.drawCircle(cx, y0 + tall / 2, tall * 1.6f, p);
			p.setShader(null);
			p.setColor(accent);
			c.drawRoundRect(cx - dp(2), y0 - dp(10), cx + dp(2), y0 + tall + dp(2), dp(2), dp(2), p);
			path.rewind();
			path.moveTo(cx - dp(7), y0 - dp(14));
			path.lineTo(cx + dp(7), y0 - dp(14));
			path.lineTo(cx, y0 - dp(5));
			path.close();
			c.drawPath(path, p);
			p.setColor(0xFF000000);
			if (anim && !run) postInvalidateDelayed(YoldaMotion.pause(40));
		}
	}

	/** Logosu olmayan kanalın kısa adı. */
	static String initials(String name) {
		StringBuilder b = new StringBuilder();
		for (String w : name.trim().split("\\s+")) if (!w.isEmpty() && (b.length() < 4)) b.appendCodePoint(w.codePointAt(0));
		return b.toString().toUpperCase(new Locale("tr"));
	}
}
