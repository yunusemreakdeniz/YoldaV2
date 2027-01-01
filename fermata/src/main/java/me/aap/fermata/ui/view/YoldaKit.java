package me.aap.fermata.ui.view;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.annotation.Nullable;

import java.util.function.IntConsumer;

/**
 * İç sayfa tasarım kiti (tasarım tuvalindeki dil): başlık + tek satır özet + sağda ana eylem, büyük harfli bölüm
 * etiketleri, cam kartlar, tek ana düğme, açıklamalı anahtarlar. Telefonda tek sütun; geniş yatay ekranda ve araçta
 * {@link #columns} iki sütun yan yana. Geri düğmesi yok: geri zaten sol sütunda / sayfa çubuğunda.
 */
public final class YoldaKit {
	public static final int PRIMARY_BG = 0xFFF6F1F4, PRIMARY_INK = 0xFF3A1A2C;
	public static final int GOOD = 0xFF86EFAC, BAD = 0xFFFCA5A5, WARN = 0xFFFDBA74;

	public enum Kind {GHOST, PRIMARY, ACCENT, DANGER}

	private YoldaKit() {
	}

	public static int dp(Context c, float v) {
		return Math.round(v * c.getResources().getDisplayMetrics().density);
	}

	public static YoldaStyle.Theme theme(Context c) {
		return YoldaStyle.current(c);
	}

	/** Vurgu: temanın vurgusu (açık temalarda okunur kalsın diye doygun). */
	public static int accent(Context c) {
		return theme(c).accent | 0xFF000000;
	}

	/** Geniş yatay ekran (alt boşluk ve yoğunluk kararları için; sütun kararı {@link Adaptive}'te). */
	public static boolean wide(Context c) {
		int w = YoldaStyle.widthDp(c), h = YoldaStyle.heightDp(c);
		return w > h;
	}

	// ---- yazı ----

	public static TextView text(Context c, CharSequence s, float sp, boolean bold, int color) {
		TextView v = YoldaKit.whole(new TextView(c));
		v.setText(s);
		v.setTextSize(YoldaStyle.type(sp) * YoldaStyle.textScale(c));
		v.setTextColor(color);
		v.setIncludeFontPadding(false);
		v.setLineSpacing(0, 1.12f);
		if (bold) v.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
		return v;
	}

	public static TextView one(Context c, CharSequence s, float sp, boolean bold, int color) {
		TextView v = text(c, s, sp, bold, color);
		v.setSingleLine(true);
		v.setEllipsize(TextUtils.TruncateAt.END);
		return whole(v);
	}

	/**
	 * Son harfin ucu ölçülen enden bir iki piksel taşar ve yazının kutusunda kesilir ("Başlat", "Yolculuk", "Ara").
	 * Görünmez gölge kutunun çizim payını genişletir.
	 */
	public static TextView whole(TextView v) {
		if (v.getShadowRadius() == 0) v.setShadowLayer(2 * v.getResources().getDisplayMetrics().density, 0, 0, 0);
		return v;
	}

	/** Büyük harfli küçük bölüm etiketi. */
	public static TextView label(Context c, String s) {
		return label(c, s, theme(c).muted);
	}

	public static TextView label(Context c, String s, int color) {
		TextView v = one(c, s.toUpperCase(new java.util.Locale("tr")), 12, true, color);
		v.setLetterSpacing(0.1f);
		YoldaPane.kind(v, YoldaPane.LABEL);
		return v;
	}

	/** Çok büyük değer (hız, sıcaklık, fiyat) ve yanında küçük birim. */
	public static TextView big(Context c, String value, String unit, float sp) {
		android.text.SpannableStringBuilder b = new android.text.SpannableStringBuilder(value);
		if ((unit != null) && !unit.isEmpty()) {
			int s = b.length();
			b.append(' ').append(unit);
			b.setSpan(new android.text.style.RelativeSizeSpan(0.36f), s, b.length(), 0);
			b.setSpan(new android.text.style.ForegroundColorSpan(theme(c).muted), s, b.length(), 0);
		}
		TextView v = text(c, b, sp, true, theme(c).ink);
		v.setSingleLine(true);
		v.setLetterSpacing(-0.02f);
		return v;
	}

	// ---- kaplar ----

	public static LinearLayout vbox(Context c) {
		LinearLayout l = new LinearLayout(c);
		l.setOrientation(LinearLayout.VERTICAL);
		return l;
	}

	public static LinearLayout hbox(Context c) {
		LinearLayout l = new LinearLayout(c);
		l.setOrientation(LinearLayout.HORIZONTAL);
		l.setGravity(Gravity.CENTER_VERTICAL);
		return l;
	}

	/** Cam kart (dikey). */
	public static LinearLayout card(Context c) {
		return card(c, 16, 22);
	}

	public static LinearLayout card(Context c, int padDp, int radiusDp) {
		LinearLayout l = vbox(c);
		l.setBackground(YoldaStyle.glass(c, theme(c), radiusDp));
		l.setPadding(dp(c, padDp), dp(c, padDp), dp(c, padDp), dp(c, padDp));
		YoldaPane.kind(l, YoldaPane.CARD);
		return l;
	}

	/** Renkli ince kenarlı uyarı / vurgu kartı. */
	public static LinearLayout tinted(Context c, int color, int padDp) {
		LinearLayout l = vbox(c);
		GradientDrawable g = new GradientDrawable();
		g.setCornerRadius(dp(c, 22));
		g.setColor((color & 0x00FFFFFF) | 0x24000000);
		g.setStroke(Math.max(1, dp(c, 1)), (color & 0x00FFFFFF) | 0x80000000);
		YoldaGlass.paint(l, g);
		YoldaPane.kind(l, YoldaPane.HERO);
		l.setPadding(dp(c, padDp), dp(c, padDp), dp(c, padDp), dp(c, padDp));
		return l;
	}

	/** Seçili kutu: vurgu kenarlı. */
	public static void select(View v, boolean on) {
		Context c = v.getContext();
		YoldaPane.kind(v, on ? YoldaPane.SELECTED : YoldaPane.CARD);
		if (YoldaPane.flattened(v)) {
			YoldaPane.flat(v);
			return;
		}
		if (!on) {
			v.setBackground(YoldaStyle.glass(c, theme(c), 18));
			return;
		}
		int a = accent(c);
		GradientDrawable g = new GradientDrawable();
		g.setCornerRadius(dp(c, 18));
		g.setColor((a & 0x00FFFFFF) | 0x1F000000);
		g.setStroke(dp(c, 2), a);
		YoldaGlass.paint(v, g);
	}

	/** Sayfanın kart sütunu: sol sütunlu düzende öğe araları ortak ölçüde ({@link YoldaStyle#GAP}). */
	private static final class PageCol extends LinearLayout {
		PageCol(Context c) {
			super(c);
			setOrientation(VERTICAL);
		}

		@Override
		protected void onMeasure(int ws, int hs) {
			if (YoldaPane.wanted(getContext())) YoldaPane.fit(this);
			super.onMeasure(ws, hs);
		}
	}

	/** Sayfa aynı yerde yeniden çizilince (bir seçenek değişti) kaydırma başa atmaz; sayfa kapanınca baştan başlar. */
	private static final class PageScroll extends ScrollView {
		private final View root;
		private int keep;

		PageScroll(Context c, View root) {
			super(c);
			this.root = root;
			keep = (root.getTag(me.aap.fermata.R.id.yolda_scroll) instanceof Integer y) ? y : 0;
			setVerticalScrollBarEnabled(false);
			setClipToPadding(false);
			if (YoldaPane.wanted(c)) { // içerik camın kenarında kesilmesin, solsun
				setVerticalFadingEdgeEnabled(true);
				setFadingEdgeLength(dp(c, 18));
			}
		}

		@Override
		protected void onLayout(boolean changed, int l, int t, int r, int b) {
			super.onLayout(changed, l, t, r, b);
			if (keep <= 0) return;
			int y = keep;
			keep = 0;
			scrollTo(0, y);
		}

		@Override
		protected void onScrollChanged(int l, int t, int ol, int ot) {
			super.onScrollChanged(l, t, ol, ot);
			if (isAttachedToWindow()) root.setTag(me.aap.fermata.R.id.yolda_scroll, t);
		}

		@Override
		public void onVisibilityAggregated(boolean visible) {
			super.onVisibilityAggregated(visible);
			if (!visible && (root.getVisibility() != VISIBLE)) {
				root.setTag(me.aap.fermata.R.id.yolda_scroll, 0);
				scrollTo(0, 0);
			}
		}
	}

	/** Sayfanın başlık satırı. */
	private static final class HeadRow extends LinearLayout {
		HeadRow(Context c) {
			super(c);
			setGravity(Gravity.CENTER_VERTICAL);
		}
	}

	/** Ortak düzende araya konacak boşluk: başlıktan sonra ve kartlar arasında hep aynı; etiket kendi kartına yakın. */
	private static int pageGap(LinearLayout parent, int topDp) {
		if (!(parent instanceof PageCol) || !YoldaStyle.v5Wanted(parent.getContext())) return topDp;
		View prev = parent.getChildAt(parent.getChildCount() - 1);
		if (prev instanceof HeadRow) return YoldaStyle.GAP;
		boolean label = (prev instanceof TextView tv) && (tv.getBackground() == null);
		return ((topDp > 8) || ((topDp == 8) && !label)) ? YoldaStyle.GAP : topDp;
	}

	/** Kaydırılan sayfa: kenar boşlukları tutarlı, altta oynatıcıya yer. */
	public static LinearLayout page(FrameLayout root, Context c) {
		YoldaStyle.applyScreenBackground(root, theme(c));
		ScrollView sv = new PageScroll(c, root);
		LinearLayout col = new PageCol(c);
		boolean w = wide(c);
		col.setPadding(dp(c, YoldaStyle.side(c)), dp(c, YoldaStyle.top(c)), dp(c, YoldaStyle.side(c)), dp(c, YoldaStyle.edge(c, w ? 24 : 160)));
		sv.addView(col, new ScrollView.LayoutParams(-1, -2));
		root.addView(sv, new FrameLayout.LayoutParams(-1, -1));
		return col;
	}

	/**
	 * İki bölümlü sayfa: solda özet ve düğmeler (yerinde durur), sağda kayan liste. Dar ve dikey ekranda alt alta tek
	 * sütun. Döner: [sol, sağ].
	 */
	public static LinearLayout[] split(FrameLayout root, Context c, View head, float lw, float rw) {
		if (!YoldaPane.wanted(c) || (c.getResources().getConfiguration().screenWidthDp < 720)) {
			LinearLayout col = page(root, c), l = card(c, 16, 22), r = new PageCol(c);
			col.addView(head);
			add(col, l);
			add(col, r);
			return new LinearLayout[]{l, r};
		}
		YoldaStyle.applyScreenBackground(root, theme(c));
		int side = dp(c, YoldaStyle.side(c)), pad = dp(c, YoldaPane.SIDE), bottom = dp(c, 14);
		LinearLayout all = vbox(c), row = hbox(c);
		all.setPadding(0, dp(c, YoldaStyle.top(c)), 0, 0);
		LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, -2);
		hp.leftMargin = hp.rightMargin = side;
		all.addView(head, hp);
		ScrollView ls = new ScrollView(c);
		ls.setFillViewport(true); // boşluk düğmeleri sütunun dibine iter
		ls.setVerticalScrollBarEnabled(false);
		YoldaPane.soften(ls);
		LinearLayout l = vbox(c);
		l.setPadding(side, 0, pad, bottom);
		ls.addView(l, new ScrollView.LayoutParams(-1, -2));
		row.addView(ls, new LinearLayout.LayoutParams(0, -1, lw));
		YoldaPane.Rule rule = new YoldaPane.Rule(c);
		View line = new View(c) {
			@Override
			protected void onDraw(@androidx.annotation.NonNull android.graphics.Canvas cv) {
				rule.down(cv, getWidth() / 2f, 0, getHeight());
			}
		};
		row.addView(line, new LinearLayout.LayoutParams(dp(c, 2), -1));
		ScrollView rs = new PageScroll(c, root);
		LinearLayout r = new PageCol(c);
		r.setPadding(pad, 0, side, bottom);
		rs.addView(r, new ScrollView.LayoutParams(-1, -2));
		row.addView(rs, new LinearLayout.LayoutParams(0, -1, rw));
		LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, 0, 1f);
		rp.topMargin = dp(c, YoldaStyle.GAP);
		all.addView(row, rp);
		root.addView(all, new FrameLayout.LayoutParams(-1, -1));
		return new LinearLayout[]{l, r};
	}

	/** Başlık satırı: başlık + alt satır, sağda eylem(ler). */
	public static View header(Context c, String title, @Nullable String sub, @Nullable View... actions) {
		LinearLayout row = new HeadRow(c);
		boolean v5 = YoldaStyle.v5Wanted(c); // ortak düzen: başlık satırı her sayfada aynı yükseklikte
		LinearLayout tl = vbox(c);
		TextView tv = one(c, title, YoldaStyle.titleSp(c), true, theme(c).ink);
		// dar dikey ekranda, yanında düğme varken başlık "…" ile kesilmesin: 18 sp'ye dek küçülür
		int max = Math.round(YoldaStyle.type(YoldaStyle.titleSp(c)) * YoldaStyle.textScale(c));
		shrinkable(tv);
		androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(tv, (max > 20) ? 18 : 14, Math.max(16, max), 1, // en küçük = en büyük olursa sayfa hiç açılmıyordu
			
				android.util.TypedValue.COMPLEX_UNIT_SP);
		if (v5) tv.setIncludeFontPadding(false);
		tl.addView(tv, new LinearLayout.LayoutParams(-1, -2));
		if ((sub != null) && !sub.isEmpty()) {
			TextView sv = text(c, sub, v5 ? 13 : 14, false, YoldaGlass.liquid(c) ? 0xE6FFFFFF : theme(c).muted);
			sv.setMaxLines(2); // uzun durum satırı ("Alınamadı (internet …") iki satıra iner
			sv.setEllipsize(TextUtils.TruncateAt.END);
			LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
			lp.topMargin = dp(c, v5 ? 2 : 4);
			if (v5) sv.setIncludeFontPadding(false);
			tl.addView(sv, lp);
		}
		row.addView(tl, new LinearLayout.LayoutParams(0, -2, 1f));
		if (actions != null) for (View a : actions) {
			if (a == null) continue;
			ViewGroup.LayoutParams own = a.getLayoutParams();
			LinearLayout.LayoutParams lp = (own != null) ? new LinearLayout.LayoutParams(own.width, own.height)
					: new LinearLayout.LayoutParams(-2, -2);
			lp.leftMargin = dp(c, YoldaStyle.gap(c, 8));
			row.addView(a, lp);
		}
		row.setMinimumHeight(dp(c, v5 ? YoldaStyle.TITLE_ROW : 56));
		return row;
	}

	/** Dikey boşlukla ekler. */
	public static <V extends View> V add(LinearLayout parent, V v, int topDp) {
		ViewGroup.LayoutParams own = v.getLayoutParams();
		LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, ((own != null) && (own.height > 0)) ? own.height : -2);
		if (parent.getChildCount() > 0) lp.topMargin = dp(parent.getContext(), pageGap(parent, topDp));
		parent.addView(v, lp);
		return v;
	}

	public static <V extends View> V add(LinearLayout parent, V v) {
		return add(parent, v, 14);
	}

	/** Bölüm: etiket + içerik. */
	public static LinearLayout section(Context c, String title) {
		LinearLayout l = vbox(c);
		l.addView(label(c, title));
		return l;
	}

	/** İki sütun: kullanılabilir genişlik 560 dp'yi geçince yan yana, değilse alt alta. Döner: [sol, sağ]. */
	public static LinearLayout[] columns(LinearLayout parent, float leftWeight, float rightWeight) {
		return columns(parent, leftWeight, rightWeight, 560);
	}

	/** {@code minDp}: bu genişlikten sonra yan yana (kısa satırlı sayfalar araçta da iki sütun olabilir). */
	public static LinearLayout[] columns(LinearLayout parent, float leftWeight, float rightWeight, int minDp) {
		Context c = parent.getContext();
		Adaptive box = new Adaptive(c, leftWeight, rightWeight, minDp);
		LinearLayout l = new PageCol(c), r = new PageCol(c);
		box.addView(l);
		box.addView(r);
		add(parent, box);
		return new LinearLayout[]{l, r};
	}

	/** Genişliğe göre yönünü kendisi seçen iki sütunlu kutu (araçta sol sütunun yanındaki alan dar kalabilir). */
	public static final class Adaptive extends LinearLayout {
		private final float lw, rw;
		private final int minDp;
		/** Ortak camda: sütunların arasında boşluk değil ince çizgi. */
		private boolean joined;
		private YoldaPane.Rule rule;

		void join() {
			joined = true;
			rule = new YoldaPane.Rule(getContext());
			setClipChildren(false);
			setTag(null); // paylar yeniden hesaplansın
		}

		@Override
		protected void dispatchDraw(@androidx.annotation.NonNull android.graphics.Canvas c) {
			super.dispatchDraw(c);
			if (!joined || (getChildCount() != 2)) return;
			View a = getChildAt(0), b = getChildAt(1);
			if ((a.getHeight() == 0) || (b.getHeight() == 0)) return;
			int s = dp(getContext(), YoldaPane.SIDE);
			if (getOrientation() == HORIZONTAL) rule.down(c, (a.getRight() + b.getLeft()) / 2f, 0, getHeight());
			else rule.across(c, -s, getWidth() + s, b.getTop());
		}

		Adaptive(Context c, float lw, float rw, int minDp) {
			super(c);
			this.minDp = minDp;
			this.lw = lw;
			this.rw = rw;
		}

		@Override
		protected void onMeasure(int ws, int hs) {
			int w = MeasureSpec.getSize(ws);
			boolean side = (MeasureSpec.getMode(ws) != MeasureSpec.UNSPECIFIED) && (w >= dp(getContext(), minDp))
					&& (getChildCount() == 2) && !blank(getChildAt(0)) && !blank(getChildAt(1)); // tek dolu sütun bütün genişliği alır
			if ((getChildCount() == 2) && ((getOrientation() == HORIZONTAL) != side || (getTag() == null))) {
				setTag(Boolean.TRUE);
				setOrientation(side ? HORIZONTAL : VERTICAL);
				LayoutParams a = side ? new LayoutParams(0, -2, lw) : new LayoutParams(-1, -2);
				LayoutParams b = side ? new LayoutParams(0, -2, rw) : new LayoutParams(-1, -2);
				if (side) b.leftMargin = dp(getContext(), joined ? (2 * YoldaPane.SIDE) : YoldaStyle.gap(getContext(), 14));
				else b.topMargin = joined ? 0 : dp(getContext(), YoldaStyle.gap(getContext(), 14));
				getChildAt(0).setLayoutParams(a);
				getChildAt(1).setLayoutParams(b);
			}
			super.onMeasure(ws, hs);
		}
	}

	private static boolean blank(View v) {
		return (v instanceof ViewGroup g) && (g.getChildCount() == 0);
	}

	/** Kullanılabilir genişliğe göre sütun sayısı seçen ızgara (ör. kanal logoları). */
	public static final class AutoGrid extends LinearLayout {
		private final int minCellDp, gapDp;
		private final java.util.List<View> cells;
		private int cols = -1;
		/** Hepsi tek satıra sığıyorsa boş sütun bırakmadan satırı doldurur (az sayıda değer kutusu için). */
		private boolean fillRow;

		/** Satırlar eşit dolsun: 8 kutu 5 + 3 değil 4 + 4. */
		private boolean even;

		public AutoGrid even() {
			even = true;
			return this;
		}

		/** Son satırda artan kutular satırı doldurur (yanı boş kalmaz). */
		private boolean stretch;

		public AutoGrid stretch() {
			stretch = true;
			return this;
		}

		public AutoGrid fillRow() {
			fillRow = true;
			return this;
		}

		/** Ortak camda: hücreler ayrı kutu değil, ince çizgilerle bölünmüş tek tablo. */
		private final boolean joined;
		@Nullable
		private YoldaPane.Rule rule;

		boolean joined() {
			return joined;
		}

		public AutoGrid(Context c, int minCellDp, int gapDp, java.util.List<View> cells) {
			super(c);
			setOrientation(VERTICAL);
			this.minCellDp = minCellDp;
			this.cells = cells;
			joined = YoldaPane.wanted(c) && YoldaPane.allCards(cells);
			this.gapDp = joined ? 0 : YoldaStyle.gap(c, gapDp);
			if (!joined) return;
			rule = new YoldaPane.Rule(c);
			setClipChildren(false);
			int s = dp(c, YoldaPane.SIDE), t = dp(c, 12);
			for (View v : cells) {
				YoldaPane.flat(v);
				v.setPadding(s, Math.min(t, v.getPaddingTop()), Math.min(s, v.getPaddingRight()), Math.min(t, v.getPaddingBottom()));
			}
		}

		@Override
		protected void dispatchDraw(@androidx.annotation.NonNull android.graphics.Canvas c) {
			super.dispatchDraw(c);
			if (rule == null) return;
			for (int i = 0; i < getChildCount(); i++) {
				if (!(getChildAt(i) instanceof ViewGroup r)) continue;
				if (i > 0) rule.across(c, 0, getWidth(), r.getTop());
				for (int k = 1; k < r.getChildCount(); k++)
					if (r.getChildAt(k) instanceof ViewGroup) rule.down(c, r.getLeft() + r.getChildAt(k).getLeft(), r.getTop(), r.getBottom());
			}
		}

		@Override
		protected void onMeasure(int ws, int hs) {
			int w = MeasureSpec.getSize(ws);
			int n = Math.max(1, (w + dp(getContext(), gapDp)) / dp(getContext(), minCellDp + gapDp));
			if (fillRow && !cells.isEmpty()) n = Math.min(n, cells.size());
			if (even) for (int k = Math.min(n, cells.size()); k * 2 > n; k--)
				if ((k > 0) && (cells.size() % k == 0)) {
					n = k;
					break;
				}
			if (n != cols) {
				cols = n;
				removeAllViews();
				for (View v : cells) if (v.getParent() instanceof ViewGroup g) g.removeView(v);
				for (int i = 0; i < cells.size(); i += n) {
					View[] rc = new View[stretch ? Math.min(n, cells.size() - i) : n];
					for (int k = 0; k < rc.length; k++) rc[k] = (i + k < cells.size()) ? cells.get(i + k) : new android.widget.Space(getContext());
					LinearLayout row = joined ? cellRow(getContext(), rc) : grid(getContext(), gapDp, rc);
					LayoutParams lp = new LayoutParams(-1, -2);
					if (i > 0) lp.topMargin = dp(getContext(), gapDp);
					addView(row, lp);
				}
			}
			super.onMeasure(ws, hs);
		}
	}

	/** Çizgili tablonun satırı: hücreler bitişik ve aynı boyda. */
	private static LinearLayout cellRow(Context c, View... cells) {
		LinearLayout row = hbox(c);
		row.setGravity(Gravity.TOP);
		row.setClipChildren(false);
		// Boş yer de satır boyunda: biri bile farklı olunca satır öteki hücrelerin boyunu saymıyor, dolmayan satır 0 boya
		// iniyordu (Kişiler tam ekranda: iki kişi, üç sütun; adlar yok, daireler başlığın üstünde)
		for (View v : cells) row.addView(v, new LinearLayout.LayoutParams(0, -1, 1f));
		return row;
	}

	/** Eşit genişlikte yan yana ızgara satırı. */
	public static LinearLayout grid(Context c, int gapDp, View... cells) {
		LinearLayout row = hbox(c);
		row.setGravity(Gravity.TOP);
		for (View v : cells) fitText(v);
		for (int i = 0; i < cells.length; i++) {
			LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
			if (i > 0) lp.leftMargin = dp(c, YoldaStyle.gap(c, gapDp));
			row.addView(cells[i], lp);
		}
		evenText(row);
		return row;
	}

	/** Yan yana düğmelerden biri sığmayıp küçülünce ötekiler de aynı boya iner ("Uyarıyı dene" ile "Acil uyarı" eşit durur). */
	private static void evenText(LinearLayout row) {
		float px = 0;
		for (int i = 0; i < row.getChildCount(); i++) {
			if (!(row.getChildAt(i) instanceof TextView tv) || (tv.getMaxLines() != 1)) return; // yalnız düğme satırları
			if ((px != 0) && (Math.abs(px - tv.getTextSize()) > 0.5f)) return; // bilerek farklı boyda
			px = tv.getTextSize();
		}
		if (row.getChildCount() < 2) return;
		row.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
			float min = Float.MAX_VALUE, max = 0;
			for (int i = 0; i < row.getChildCount(); i++) {
				if (!(row.getChildAt(i) instanceof TextView tv)) return;
				min = Math.min(min, tv.getTextSize());
				max = Math.max(max, tv.getTextSize());
			}
			if (max - min <= 0.5f) return;
			float size = min;
			row.post(() -> { // yalnız küçültür: yerleşim döngüye giremez
				for (int i = 0; i < row.getChildCount(); i++) {
					if (!(row.getChildAt(i) instanceof TextView tv) || (tv.getTextSize() - size <= 0.5f)) continue;
					androidx.core.widget.TextViewCompat.setAutoSizeTextTypeWithDefaults(tv, TextView.AUTO_SIZE_TEXT_TYPE_NONE);
					tv.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, size);
				}
			});
		});
	}

	/** Hücreleri n sütunlu satırlara dizer; son satır boşlukla doldurulur. */
	public static LinearLayout gridN(Context c, int cols, int gapDp, java.util.List<View> cells) {
		LinearLayout col = vbox(c);
		for (int i = 0; i < cells.size(); i += cols) {
			View[] rowCells = new View[cols];
			for (int k = 0; k < cols; k++) rowCells[k] = (i + k < cells.size()) ? cells.get(i + k) : new View(c);
			add(col, grid(c, gapDp, rowCells), YoldaStyle.gap(c, gapDp));
		}
		return col;
	}

	/** Eşit genişlikli hücredeki tek satırlık düğme yazısı sığmazsa küçülür ("Uyarıyı dene" "Uyarıy…" olmasın). */
	private static void fitText(View v) {
		if (!(v instanceof TextView tv) || (tv.getMaxLines() != 1)) return;
		shrinkable(tv);
		float sp = tv.getTextSize() / v.getResources().getDisplayMetrics().scaledDensity;
		int max = Math.max(13, Math.round(sp));
		androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(tv, Math.min(12, max), max, 1,
				android.util.TypedValue.COMPLEX_UNIT_SP);
	}

	/**
	 * Tek satırlı yazıyı otomatik küçültmeye açar. setSingleLine yazıyı yatay kaydırılır yapar; Android o durumda
	 * genişliği sonsuz sayıp hiç küçültmüyor (başlık "…" ile kesiliyordu). Tek satır maxLines ile korunur.
	 */
	public static void shrinkable(TextView tv) {
		tv.setHorizontallyScrolling(false);
		tv.setMaxLines(1);
		tv.setEllipsize(TextUtils.TruncateAt.END);
		// Genişliği içeriğe göre olan yazıda (düğme etiketi, kart adı) Android'in otomatik boyutu çalışmıyor; yazı
		// "Kaldığı…", "YouT…" diye kesiliyordu. Kesikse sığan boyut TEK adımda hesaplanır (en çok %30 küçülür);
		// sığıyorsa hiçbir şey yapılmaz. Böylece yerleşim döngüye girmez (adım adım küçültme sık güncellenen yazıda
		// ana iş parçacığını meşgul tutup testlerde "boşta değil" zaman aşımına yol açıyordu). Yazı içeriği değişince
		// özgün boyuta döner.
		if (tv.getTag(R_SHRINK) != null) return;
		tv.setTag(R_SHRINK, tv.getTextSize());
		tv.addOnLayoutChangeListener((v, l, t, r, b2, ol, ot, or, ob) -> {
			android.text.Layout lay = tv.getLayout();
			if ((lay == null) || (lay.getLineCount() == 0)) return;
			CharSequence s = tv.getText();
			// satır sözcükten bölününce "…" konmuyor, gerisi sessizce kayboluyordu ("Henüz bir şey", "Şu an")
			if ((lay.getEllipsisCount(0) <= 0) && ((s == null) || (tv.getMaxLines() != 1) || (lay.getLineEnd(0) >= s.length()))) return;
			int avail = tv.getWidth() - tv.getTotalPaddingLeft() - tv.getTotalPaddingRight();
			if ((s == null) || (avail <= 0)) return;
			float cur = tv.getTextSize(), base = (float) tv.getTag(R_SHRINK);
			float min = base * 0.7f;
			float step = tv.getResources().getDisplayMetrics().scaledDensity;
			android.text.TextPaint p = new android.text.TextPaint(tv.getPaint());
			float size = cur;
			do {
				size -= step;
				p.setTextSize(size);
			} while ((size > min) && (p.measureText(s, 0, s.length()) > avail));
			float target = Math.max(min, size);
			String of = s.toString();
			if ((tv.getTag(R_LINES) instanceof Integer n) && (n > 1) && (size <= min)) { // tek satıra inmeyen ad ufalmak yerine alta geçer
				tv.post(() -> {
					if (!of.contentEquals(tv.getText()) || (tv.getMaxLines() != 1)) return;
					tv.setMaxLines(n);
					tv.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, base * 0.8f);
				});
				return;
			}
			// bu arada yazı değiştiyse eskisinin boyu verilmez (kısa yazı boşuna küçük kalıyordu)
			if (target < cur - 0.5f) tv.post(() -> {
				if (of.contentEquals(tv.getText())) tv.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, target);
			});
		});
		tv.addTextChangedListener(new android.text.TextWatcher() {
			private String last = String.valueOf(tv.getText());

			@Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
			@Override public void onTextChanged(CharSequence s, int st, int bf, int c) {}
			@Override public void afterTextChanged(android.text.Editable e) {
				String now = e.toString();
				if (now.equals(last)) return; // aynı yazı yeniden verildi: boyut korunur
				last = now;
				float base = (float) tv.getTag(R_SHRINK);
				if (tv.getMaxLines() != 1) tv.setMaxLines(1);
				if (tv.getTextSize() != base) tv.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, base);
			}
		});
	}

	/** {@link #shrinkable} yazının yeni özgün boyu ve en küçük boyda da sığmayınca inebileceği satır sayısı. */
	public static void shrinkBase(TextView tv, float sp, int lines) {
		tv.setMaxLines(1);
		tv.setTextSize(sp);
		tv.setTag(R_SHRINK, tv.getTextSize());
		tv.setTag(R_LINES, lines);
	}

	/**
	 * Yerleşim dinleyicisi, görünüm pencereden sökülünce kendiliğinden kalkar. Düz addOnGlobalLayoutListener pencereye
	 * bağlanır; Android ekranı yeniden kurarken pencereyi koruduğu için eski ekranın dinleyicisi yaşamaya (ve her
	 * yerleşimde çalışmaya) devam ediyor, ekranlar bellekte birikiyordu.
	 */
	public static void onGlobalLayout(View v, android.view.ViewTreeObserver.OnGlobalLayoutListener l) {
		v.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
			@Override
			public void onViewAttachedToWindow(View x) {
				x.getViewTreeObserver().removeOnGlobalLayoutListener(l); // iki kez eklenmesin
				x.getViewTreeObserver().addOnGlobalLayoutListener(l);
			}

			@Override
			public void onViewDetachedFromWindow(View x) {
				x.getViewTreeObserver().removeOnGlobalLayoutListener(l);
			}
		});
		if (v.isAttachedToWindow()) v.getViewTreeObserver().addOnGlobalLayoutListener(l);
	}

	/**
	 * Yer yoksa yarım gösterme: ilk sözcüğü bile sığmayan ikincil yazı ("Sa…", boş "…") görünmez olur, yer açılınca
	 * (genişlik ya da yazı değişince) yeniden görünür. Görünmez kalan yazı yerini korur, satır zıplamaz.
	 */
	public static void hideWhenCut(TextView tv) {
		tv.addOnLayoutChangeListener((v, l, t, r, b2, ol, ot, or, ob) -> {
			CharSequence s = tv.getText();
			if ((s == null) || (tv.getVisibility() == View.GONE)) return;
			String str = s.toString().trim();
			if (str.isEmpty()) return;
			String first = firstWord(str);
			int avail = tv.getWidth() - tv.getTotalPaddingLeft() - tv.getTotalPaddingRight();
			// Tamamı sığmıyorsa en az "ilk sözcük + boşluk + …" sığmalı; yoksa yarım sözcük
			// ("Sa…", "Salı…") göstermek yerine görünmez olur.
			android.text.TextPaint p = tv.getPaint();
			boolean fits = (p.measureText(str) <= avail) || (p.measureText(first + " \u2026") <= avail);
			int want = fits ? View.VISIBLE : View.INVISIBLE;
			if (tv.getVisibility() != want) tv.post(() -> {
				if (tv.getVisibility() != View.GONE) tv.setVisibility(want);
			});
		});
	}

	/** İlk okunur sözcüğe kadar olan bölüm: "⚠ Kuvvetli yağış" → "⚠ Kuvvetli" (yalnız simge sığınca "⚠…" kalıyordu). */
	public static String firstWord(String s) {
		int i = 0;
		while ((i < s.length()) && !Character.isLetterOrDigit(s.charAt(i))) i++;
		int sp = s.indexOf(' ', i);
		return ((sp > 0) && (i < s.length())) ? s.substring(0, sp) : s;
	}

	/** shrinkable'ın özgün yazı boyutu için etiket anahtarı (uygulamaya özgü kimlik). */
	private static final int R_SHRINK = me.aap.fermata.R.id.yolda_shrink_base;
	private static final int R_LINES = me.aap.fermata.R.id.yolda_shrink_lines;

	// ---- düğmeler ----

	private static volatile float lastDensity;

	/**
	 * Ekran yoğunluğu, sayfa ekrandan ayrıldıktan sonra da: kapanma canlandırması sürerken kartın gölgesi yeniden
	 * hesaplanınca {@code getResources()} "sayfa bağlı değil" diye uygulamayı çökertiyordu.
	 */
	public static float density(androidx.fragment.app.Fragment f) {
		Context c = f.getContext();
		if (c != null) return lastDensity = c.getResources().getDisplayMetrics().density;
		return (lastDensity > 0) ? lastDensity : android.content.res.Resources.getSystem().getDisplayMetrics().density;
	}

	public static Drawable fill(Context c, int color, float radiusDp) {
		GradientDrawable g = new GradientDrawable();
		g.setCornerRadius(dp(c, radiusDp));
		g.setColor(color);
		return g;
	}

	/** Ana düğme / seçili çip dolgusu: Klasik'te açık renk, Liquid'de temanın canlı rengi. */
	public static Drawable primaryFill(Context c, float radiusDp) {
		return YoldaGlass.wrap(c, (GradientDrawable) fill(c, YoldaGlass.primary(c, PRIMARY_BG), radiusDp));
	}

	private static int primaryInk(Context c) {
		return YoldaGlass.primaryInk(c, PRIMARY_INK);
	}

	/** Yuvarlak ikincil düğmenin zemini. */
	static void ghostBg(View v) {
		YoldaGlass.show(v, kindBg(v.getContext(), Kind.GHOST));
	}

	private static Drawable kindBg(Context c, Kind k) {
		return switch (k) {
			case PRIMARY -> primaryFill(c, 999);
			case ACCENT -> YoldaGlass.wrap(c, (GradientDrawable) fill(c, YoldaGlass.primary(c, accent(c)), 999));
			case DANGER -> {
				GradientDrawable g = (GradientDrawable) fill(c, 0x24F87171, 999);
				g.setStroke(Math.max(1, dp(c, 1)), 0x8CF87171);
				yield YoldaGlass.wrap(c, g);
			}
			default -> YoldaStyle.glass(c, theme(c), 999);
		};
	}

	private static int kindInk(Context c, Kind k) {
		if (k == Kind.PRIMARY) return primaryInk(c);
		if (k == Kind.ACCENT) {
			boolean light = androidx.core.graphics.ColorUtils.calculateLuminance(accent(c)) > 0.45;
			return YoldaGlass.primaryInk(c, light ? 0xFF2A1220 : 0xFFFFFFFF);
		}
		return theme(c).ink;
	}

	/** Hap düğme: yazı (ve isteğe bağlı simge); yükseklik 52 dp. */
	public static TextView pill(Context c, String text, Kind k, @DrawableRes int icon, View.OnClickListener click) {
		TextView b = one(c, text, 16, true, kindInk(c, k));
		b.setGravity(Gravity.CENTER);
		YoldaGlass.show(b, kindBg(c, k)); // ana düğmenin ışığı kendi satırında kesilmesin
		b.setPadding(dp(c, 20), 0, dp(c, 20), 0);
		b.setMinHeight(dp(c, 52));
		b.setMinimumHeight(dp(c, 52));
		if (icon != 0) {
			Drawable d = c.getDrawable(icon);
			if (d != null) {
				d = d.mutate();
				d.setTint(kindInk(c, k));
				d.setBounds(0, 0, dp(c, 20), dp(c, 20));
				b.setCompoundDrawablesRelative(d, null, null, null);
				b.setCompoundDrawablePadding(dp(c, 8));
			}
		}
		b.setClickable(true);
		b.setFocusable(true);
		b.setContentDescription(text);
		b.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			if (click != null) click.onClick(v);
		});
		return b;
	}

	/** Yuvarlak simge düğmesi. */
	public static ImageView round(Context c, @DrawableRes int icon, String desc, Kind k, int sizeDp, View.OnClickListener click) {
		ImageView b = new ImageView(c);
		b.setImageResource(icon);
		b.setImageTintList(ColorStateList.valueOf(kindInk(c, k)));
		b.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
		int p = Math.round(sizeDp * 0.27f);
		b.setPadding(dp(c, p), dp(c, p), dp(c, p), dp(c, p));
		YoldaGlass.show(b, kindBg(c, k)); // ana düğmenin ışığı kendi satırında kesilmesin
		b.setContentDescription(desc);
		b.setClickable(true);
		b.setFocusable(true);
		b.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			if (click != null) click.onClick(v);
		});
		b.setLayoutParams(new LinearLayout.LayoutParams(dp(c, sizeDp), dp(c, sizeDp)));
		return b;
	}

	/** Satır sonundaki küçük ok (dokunulabilir satır işareti). */
	public static ImageView chevron(Context c) {
		ImageView iv = new ImageView(c);
		iv.setImageResource(me.aap.fermata.R.drawable.yi_chevron);
		iv.setImageTintList(ColorStateList.valueOf(theme(c).muted));
		iv.setLayoutParams(new LinearLayout.LayoutParams(dp(c, 22), dp(c, 22)));
		iv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
		return iv;
	}

	/** Renkli kare simge kutusu. */
	public static FrameLayout iconTile(Context c, @DrawableRes int icon, int color, int sizeDp) {
		FrameLayout f = new FrameLayout(c);
		f.setBackground(fill(c, (color & 0x00FFFFFF) | 0x2E000000, sizeDp * 0.3f));
		ImageView iv = new ImageView(c);
		iv.setImageResource(icon);
		iv.setImageTintList(ColorStateList.valueOf(color | 0xFF000000));
		int s = Math.round(sizeDp * 0.55f);
		f.addView(iv, new FrameLayout.LayoutParams(dp(c, s), dp(c, s), Gravity.CENTER));
		f.setLayoutParams(new LinearLayout.LayoutParams(dp(c, sizeDp), dp(c, sizeDp)));
		f.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
		return f;
	}

	// ---- satırlar ----

	/** Liste satırı: simge, başlık + alt satır, sağda öğe. Tüm satır dokunulabilir (click varsa). */
	public static LinearLayout row(Context c, @DrawableRes int icon, int iconColor, String title, @Nullable CharSequence sub,
																 @Nullable View right, @Nullable View.OnClickListener click) {
		LinearLayout r = hbox(c);
		r.setMinimumHeight(dp(c, 60));
		r.setPadding(0, dp(c, 8), 0, dp(c, 8));
		if (icon != 0) {
			View it = iconTile(c, icon, iconColor, 40);
			LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(dp(c, 40), dp(c, 40));
			ip.rightMargin = dp(c, 12);
			r.addView(it, ip);
		}
		LinearLayout tl = vbox(c);
		// dar telefonda ad tek satıra sığmıyordu ("Radar ve sürüş yardımcıl…"): gerekirse iki satır
		TextView tt = text(c, title, 16, true, theme(c).ink);
		tt.setMaxLines(2);
		tt.setEllipsize(TextUtils.TruncateAt.END);
		tl.addView(tt);
		if ((sub != null) && (sub.length() > 0)) {
			TextView s = text(c, sub, 13, false, theme(c).muted);
			s.setMaxLines((icon == 0) ? 4 : 2); // anahtar satırının açıklaması bizim cümlemiz: dar telefonda kesilmesin
			s.setEllipsize(TextUtils.TruncateAt.END);
			LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-2, -2);
			sp.topMargin = dp(c, 3);
			tl.addView(s, sp);
		}
		r.addView(tl, new LinearLayout.LayoutParams(0, -2, 1f));
		if (right != null) {
			// verilen ölçü korunur: anahtar (52×30dp) wrap_content'e düşünce düğme kadar daralıp hilal gibi görünüyordu
			ViewGroup.LayoutParams given = right.getLayoutParams();
			LinearLayout.LayoutParams rp = (given != null) ? new LinearLayout.LayoutParams(given.width, given.height)
					: new LinearLayout.LayoutParams(-2, -2);
			rp.leftMargin = dp(c, 10);
			r.addView(right, rp);
		}
		if (click != null) {
			r.setClickable(true);
			r.setFocusable(true);
			r.setContentDescription(title + ((sub != null) ? (", " + sub) : ""));
			r.setOnClickListener(v -> {
				YoldaStyle.haptic(v);
				click.onClick(v);
			});
		}
		return r;
	}

	/** Satırları ince ayırıcılarla tek cam kartta toplar. */
	public static LinearLayout list(Context c, View... rows) {
		LinearLayout l = card(c, 0, 20);
		l.setPadding(dp(c, 14), dp(c, 2), dp(c, 14), dp(c, 2));
		for (int i = 0; i < rows.length; i++) {
			if (i > 0) {
				View sep = new View(c);
				if (YoldaPane.wanted(c)) sep.setBackground(new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{0, 0x38FFFFFF, 0x38FFFFFF, 0}));
				else sep.setBackgroundColor(0x14FFFFFF);
				l.addView(sep, new LinearLayout.LayoutParams(-1, Math.max(1, dp(c, 1))));
			}
			l.addView(rows[i], new LinearLayout.LayoutParams(-1, -2));
		}
		return l;
	}

	public static LinearLayout list(Context c, java.util.List<View> rows) {
		return list(c, rows.toArray(new View[0]));
	}

	/** Açıklamalı anahtar satırı (bütün satır dokununca değişir). */
	public static LinearLayout switchRow(Context c, String title, @Nullable String sub, boolean on, Runnable toggle) {
		View sw = YoldaStyle.toggleSwitch(c, on, accent(c));
		sw.setLayoutParams(new LinearLayout.LayoutParams(dp(c, 52), dp(c, 30)));
		LinearLayout r = row(c, 0, 0, title, sub, sw, v -> toggle.run());
		r.setContentDescription(title + ", " + (on ? "açık" : "kapalı"));
		r.setAccessibilityDelegate(new View.AccessibilityDelegate() {
			@Override
			public void onInitializeAccessibilityNodeInfo(View host, android.view.accessibility.AccessibilityNodeInfo info) {
				super.onInitializeAccessibilityNodeInfo(host, info);
				info.setCheckable(true);
				info.setChecked(on);
			}
		});
		return r;
	}

	/** Değer kutusu: başlık, büyük değer, alt satır. */
	public static LinearLayout stat(Context c, @DrawableRes int icon, int color, String title, String value, @Nullable String sub) {
		LinearLayout b = card(c, 12, 18);
		LinearLayout top = hbox(c);
		if (icon != 0) {
			View it = iconTile(c, icon, color, 32);
			LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(dp(c, 32), dp(c, 32));
			ip.rightMargin = dp(c, 8);
			top.addView(it, ip);
		}
		top.addView(one(c, title, 14, true, theme(c).muted), new LinearLayout.LayoutParams(0, -2, 1f));
		b.addView(top);
		TextView v = one(c, value, 24, true, theme(c).ink);
		// dar kutuda (araçta üç sütun) "%100" "%1…" olarak kesiliyordu: sığmazsa küçülür
		shrinkable(v);
		androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(v, 14, 24, 1,
				android.util.TypedValue.COMPLEX_UNIT_SP);
		LinearLayout.LayoutParams vp = new LinearLayout.LayoutParams(-1, dp(c, 32));
		vp.topMargin = dp(c, 8);
		b.addView(v, vp);
		if ((sub != null) && !sub.isEmpty()) {
			TextView s = text(c, sub, 13, false, theme(c).muted);
			s.setMaxLines(2); // dar kutuda "Veri sayılmıyor" kesilmesin, alt satıra insin
			s.setEllipsize(TextUtils.TruncateAt.END);
			LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-2, -2);
			sp.topMargin = dp(c, 4);
			b.addView(s, sp);
		}
		b.setContentDescription(title + " " + value + ((sub != null) ? (", " + sub) : ""));
		return b;
	}

	/** İlerleme çubuğu (0–100). */
	public static View bar(Context c, int pct, int color) {
		FrameLayout f = new FrameLayout(c);
		f.setBackground(fill(c, 0x24FFFFFF, 999));
		View v = new View(c);
		v.setBackground(fill(c, color | 0xFF000000, 999));
		f.addView(v, new FrameLayout.LayoutParams(0, -1));
		f.addOnLayoutChangeListener((vv, l, t, r, b, ol, ot, or, ob) -> {
			int w = Math.round((r - l) * Math.max(0, Math.min(100, pct)) / 100f);
			ViewGroup.LayoutParams lp = v.getLayoutParams();
			if (lp.width != w) {
				lp.width = w;
				v.post(() -> v.setLayoutParams(lp));
			}
		});
		f.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(c, 6)));
		f.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
		return f;
	}

	/** Yatay kayan çipler; seçili olan açık zeminli. */
	public static HorizontalScrollView chips(Context c, String[] items, int active, IntConsumer pick) {
		HorizontalScrollView hs = new HorizontalScrollView(c);
		hs.setHorizontalScrollBarEnabled(false);
		hs.setClipToPadding(false);
		YoldaStrip row = new YoldaStrip(c);
		YoldaStrip.soften(hs);
		for (int i = 0; i < items.length; i++) {
			int k = i;
			boolean on = i == active;
			TextView t = one(c, items[i], 15, true, on ? YoldaStrip.ink(c) : theme(c).ink);
			t.setClickable(true);
			t.setContentDescription(items[i] + (on ? ", seçili" : ""));
			t.setOnClickListener(v -> {
				YoldaStyle.haptic(v);
				pick.accept(k);
			});
			row.tab(t, on, 18);
		}
		hs.addView(row);
		return hs;
	}

	/** Parçalı seçici (eşit genişlikte, tek satır). */
	public static LinearLayout segmented(Context c, String[] items, int active, IntConsumer pick) {
		LinearLayout row = hbox(c);
		row.setPadding(dp(c, 4), dp(c, 4), dp(c, 4), dp(c, 4));
		row.setBackground(fill(c, 0x40000000, 16));
		for (int i = 0; i < items.length; i++) {
			int k = i;
			boolean on = i == active;
			TextView t = one(c, items[i], 15, true, on ? primaryInk(c) : theme(c).ink);
			t.setGravity(Gravity.CENTER);
			// seçili hapın kenarı yazıya yapışmasın ("Favori" dar telefonda hapı dolduruyordu); küçülen yazı
			// (autosize) bu boşluğun içinde ölçülür
			t.setPadding(dp(c, 6), 0, dp(c, 6), 0);
			t.setBackground(on ? primaryFill(c, 12) : null);
			t.setClickable(true);
			t.setContentDescription(items[i] + (on ? ", seçili" : ""));
			t.setOnClickListener(v -> {
				YoldaStyle.haptic(v);
				pick.accept(k);
			});
			LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(c, 44), 1f);
			if (i > 0) lp.leftMargin = dp(c, 4);
			row.addView(t, lp);
		}
		return row;
	}

	/** Bilgi notu (ör. "yalnız park hâlinde"). */
	public static LinearLayout note(Context c, @DrawableRes int icon, int color, String text) {
		LinearLayout l = tinted(c, color, 12);
		l.setOrientation(LinearLayout.HORIZONTAL);
		l.setGravity(Gravity.CENTER_VERTICAL);
		if (icon != 0) {
			ImageView iv = new ImageView(c);
			iv.setImageResource(icon);
			iv.setImageTintList(ColorStateList.valueOf(color | 0xFF000000));
			LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(dp(c, 22), dp(c, 22));
			ip.rightMargin = dp(c, 10);
			l.addView(iv, ip);
		}
		if (YoldaPane.wanted(c)) YoldaPane.kind(l, YoldaPane.CARD); // ortak camda ayrı kutu değil, bölüm
		l.addView(text(c, text, 14, false, theme(c).ink), new LinearLayout.LayoutParams(0, -2, 1f));
		return l;
	}

	/**
	 * Ortalanmış çok satırlı yazıda son sözcük tek başına alt satıra düşmesin ("…kontrol / et."): son iki sözcük
	 * bölünmez boşlukla bağlanır. İkisi birlikte uzunsa dokunulmaz: dar kutuda bu kez öncesi yalnız kalıyordu
	 * ("görünür; tek / dokunuşla aranır.").
	 */
	public static String keepLastWords(String text) {
		if (text == null) return null;
		// sayı ile birimi aynı satırda tut ("1 km'den" iki satıra bölünüyordu)
		text = text.replaceAll("(\\d) (km|m|sn|dk|sa|saat|MB|GB|L|TL|₺)(?=[\\s'’.,;:!?)]|$)", "$1\u00A0$2");
		int i = text.lastIndexOf(' ');
		if ((i <= 0) || (i == text.length() - 1) || (text.length() - i > 13)) return text;
		if (text.indexOf('\n', i) >= 0) return text;
		if (text.length() - Math.max(text.lastIndexOf(' ', i - 1), text.lastIndexOf('\n', i)) - 1 > 14) return text;
		return text.substring(0, i) + '\u00A0' + text.substring(i + 1);
	}

	/** Boş / yükleniyor durumu: ortalanmış kısa metin ve isteğe bağlı düğme. */
	public static LinearLayout empty(Context c, String text, @Nullable View action) {
		return empty(c, 0, text, action);
	}

	/** Kart türünün iki rengi: iç sayfa, kartıyla aynı renkte açılsın. */
	private static int[] tones(String kind) {
		return switch (kind) {
			case "resume" -> new int[]{0xFFFB923C, 0xFFBE123C};
			case "fuel" -> new int[]{0xFFFBBF24, 0xFFB45309};
			case "prayer" -> new int[]{0xFF5EEAD4, 0xFF115E59};
			case "news" -> new int[]{0xFFF87171, 0xFF7F1D1D};
			case "fx", "calls" -> new int[]{0xFF4ADE80, 0xFF166534};
			case "park" -> new int[]{0xFF34D399, 0xFF047857};
			case "trips" -> new int[]{0xFF818CF8, 0xFF3730A3};
			case "charger" -> new int[]{0xFF2DD4BF, 0xFF0D9488};
			case "traffic" -> new int[]{0xFFFCD34D, 0xFFB45309};
			case "notes" -> new int[]{0xFFFDE68A, 0xFFB45309};
			case "favs" -> new int[]{0xFFFACC15, 0xFFB45309};
			case "sports" -> new int[]{0xFF6EE7B7, 0xFF065F46};
			case "quake" -> new int[]{0xFFFDBA74, 0xFF9A3412};
			case "game" -> new int[]{0xFF7CC7F2, 0xFF1E3A8A};
			case "media" -> new int[]{0xFFF9A8D4, 0xFF9D174D};
			case "podcast" -> new int[]{0xFFC4B5FD, 0xFF5B21B6};
			case "calendar" -> new int[]{0xFF93C5FD, 0xFF1D4ED8};
			case "carcare" -> new int[]{0xFFFCA5A5, 0xFF991B1B};
			case "quickmsg" -> new int[]{0xFF86EFAC, 0xFF166534};
			default -> new int[]{0xFF38BDF8, 0xFF1E40AF};
		};
	}

	private static YoldaScene sceneOn(View v, String kind, int radiusDp) {
		int[] c = tones(kind);
		return YoldaScene.on(v, kind, c[0], c[1], radiusDp, false, true); // araç hızında çizim: sayfada tek sahne, yük az
	}

	/** İç sayfanın öne çıkan kutusuna kartının rengini ve sahnesini koyar; içindekiler eklendikten sonra çağrılır. */
	@Nullable
	public static YoldaScene scene(LinearLayout hero, String kind) {
		Context c = hero.getContext();
		boolean foot = false;
		for (int i = 0; i < hero.getChildCount(); i++) {
			View ch = hero.getChildAt(i);
			if (ch.isClickable()) {
				foot = true;
				break;
			}
			if (ch.getLayoutParams() instanceof LinearLayout.LayoutParams lp) { // yazılar sahnenin solunda kalır
				lp.rightMargin = dp(c, 96);
				ch.setLayoutParams(lp);
				if ((ch instanceof TextView tv) && (tv.getMaxLines() == 1)) shrinkable(tv); // dar kutuda saat "05:5" diye kesiliyordu
			}
		}
		YoldaPane.kind(hero, YoldaPane.HERO);
		YoldaScene s = sceneOn(hero, kind, 22);
		if (s != null) s.corner(foot ? dp(c, 80) : 0);
		return s;
	}

	/** Boş durum, kartının sahnesiyle: yazı solda, hareketli çizim sağda. */
	public static LinearLayout emptyScene(Context c, String kind, String text, @Nullable View action) {
		LinearLayout l = card(c, 18, 22);
		l.setOrientation(LinearLayout.HORIZONTAL);
		l.setGravity(Gravity.CENTER_VERTICAL);
		l.setMinimumHeight(dp(c, 132));
		LinearLayout tx = vbox(c);
		TextView say = text(c, keepLastWords(text), 17, true, theme(c).ink);
		say.setBreakStrategy(android.text.Layout.BREAK_STRATEGY_SIMPLE); // dengeli bölme "Henüz not / yok. Yaz ya da" yapıyordu
		tx.addView(say, new LinearLayout.LayoutParams(-1, -2));
		// dik telefonda düğme çizimin yanına sığmıyordu ("Yeniden…"): kendi satırında, kutunun eninde
		boolean below = (action != null) && (YoldaStyle.widthDp(c) < 480);
		if ((action != null) && !below) {
			LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(-2, -2);
			ap.topMargin = dp(c, 14);
			tx.addView(action, ap);
		}
		LinearLayout row = below ? hbox(c) : l;
		row.addView(tx, new LinearLayout.LayoutParams(0, -2, 1f - YoldaScene.CORNER));
		row.addView(new View(c), new LinearLayout.LayoutParams(0, 1, YoldaScene.CORNER));
		if (below) {
			l.setOrientation(LinearLayout.VERTICAL);
			l.setGravity(Gravity.NO_GRAVITY);
			row.setGravity(Gravity.CENTER_VERTICAL);
			row.setMinimumHeight(dp(c, 104));
			l.addView(row, new LinearLayout.LayoutParams(-1, -2));
			LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(-2, -2);
			ap.topMargin = dp(c, 12);
			l.addView(action, ap);
		}
		YoldaPane.kind(l, YoldaPane.HERO);
		YoldaScene s = sceneOn(l, kind, 22);
		if (s != null) s.corner(below ? dp(c, 80) : 0);
		return l;
	}

	/** Boş durum, üstte sayfanın simgesi: temanın renginde yuvarlak, çevresinde yumuşak ışık. */
	public static LinearLayout empty(Context c, @DrawableRes int icon, String text, @Nullable View action) {
		LinearLayout l = card(c, 20, 22);
		l.setGravity(Gravity.CENTER_HORIZONTAL);
		if (icon != 0) {
			int tint = YoldaGlass.primary(c, accent(c)) | 0xFF000000;
			android.widget.FrameLayout ring = new android.widget.FrameLayout(c);
			android.graphics.drawable.GradientDrawable glow = new android.graphics.drawable.GradientDrawable();
			glow.setShape(android.graphics.drawable.GradientDrawable.OVAL);
			glow.setGradientType(android.graphics.drawable.GradientDrawable.RADIAL_GRADIENT);
			glow.setGradientRadius(dp(c, 46));
			glow.setColors(new int[]{YoldaStyle.alpha(tint, 0.6f), YoldaStyle.alpha(tint, 0f)});
			ring.setBackground(glow);
			ImageView iv = new ImageView(c);
			iv.setImageResource(icon);
			iv.setImageTintList(ColorStateList.valueOf((androidx.core.graphics.ColorUtils.calculateLuminance(tint) > 0.4) ? 0xFF1C1420 : 0xFFFFFFFF));
			android.graphics.drawable.GradientDrawable disc = new android.graphics.drawable.GradientDrawable();
			disc.setShape(android.graphics.drawable.GradientDrawable.OVAL);
			disc.setColor(tint);
			iv.setBackground(disc);
			iv.setPadding(dp(c, 14), dp(c, 14), dp(c, 14), dp(c, 14));
			ring.addView(iv, new android.widget.FrameLayout.LayoutParams(dp(c, 56), dp(c, 56), Gravity.CENTER));
			LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(dp(c, 92), dp(c, 84));
			rp.bottomMargin = dp(c, 6);
			l.addView(ring, rp);
		}
		TextView t = text(c, keepLastWords(text), 16, false, theme(c).muted);
		t.setGravity(Gravity.CENTER);
		l.addView(t, new LinearLayout.LayoutParams(-1, -2));
		if (action != null) {
			LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(-2, -2);
			ap.topMargin = dp(c, 14);
			l.addView(action, ap);
		}
		return l;
	}

	/** Yan yana iki/üç düğme satırı: ilk düğme geniş. */
	public static LinearLayout actions(Context c, View... buttons) {
		LinearLayout row = hbox(c);
		for (int i = 0; i < buttons.length; i++) {
			View b = buttons[i];
			boolean fixed = b instanceof ImageView;
			if (!fixed) fitText(b);
			LinearLayout.LayoutParams lp = fixed ? new LinearLayout.LayoutParams(dp(c, 52), dp(c, 52))
					: new LinearLayout.LayoutParams(0, dp(c, 52), (i == 0) ? 2f : 1f);
			if (i > 0) lp.leftMargin = dp(c, 8);
			row.addView(b, lp);
		}
		return row;
	}
}
