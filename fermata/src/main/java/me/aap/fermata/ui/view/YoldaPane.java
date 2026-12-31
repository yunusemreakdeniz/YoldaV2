package me.aap.fermata.ui.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import me.aap.fermata.R;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.fragment.NavFragment;
import me.aap.fermata.ui.fragment.YoldaKokpitPalette;

/**
 * İç sayfaların ortak camı (kullanıcı isteği 26 Ara: "iç sayfaları da düzenle", "her şey parça parça gözüküyor").
 * Yatay düzende sol sütunun yanında tek büyük cam durur; sayfa değişince cam yerinde kalır, yalnız içindeki değişir.
 * Sayfanın kutuları bu camda ayrı kutu değil bölümdür: zeminleri kalkar, aralarına uçları kaybolan ince çizgi gelir.
 * Seçili olanın altında ışıklı bir leke vardır.
 */
public final class YoldaPane {
	/** Camın içindeki yan boşluk (dp); bölümler ve çizgiler kenardan kenara uzanır. */
	public static final int SIDE = 14;
	/** {@link YoldaKit} parçalarının türü ({@code R.id.yolda_kind}). */
	public static final String CARD = "card";
	static final String SELECTED = "sel", LABEL = "label", HERO = "hero";

	private YoldaPane() {
	}

	public static boolean wanted(Context c) {
		return YoldaStyle.v5Wanted(c);
	}

	/** Bu sayfa camın içinde mi gösterilir: ana sayfa, tarayıcı, YouTube'un kendi sitesi ve altyazı değil. */
	private static boolean page(MainActivityDelegate a) {
		int id = a.getActiveFragmentId();
		if ((id == R.id.favorites_fragment) || (id == R.id.folders_fragment) || (id == R.id.playlists_fragment)
				|| (id == R.id.settings_fragment) || (id == R.id.audio_effects_fragment) || (id == R.id.tv_fragment)) return true;
		try {
			return a.getContext().getResources().getResourceEntryName(id).startsWith("yolda_");
		} catch (Exception ex) {
			return false; // sayfa yok
		}
	}

	/** Sayfa, ekran ya da görünüm değişince: iç sayfada kap tek cam olur, ötekilerde eski hâline döner. */
	static void apply(MainActivityDelegate a, BodyLayout body) {
		View frame = body.findViewById(R.id.frame_layout), host = body.findViewById(R.id.swiperefresh);
		if ((frame == null) || (host == null)) return;
		Context ctx = a.getContext();
		boolean on = wanted(ctx) && page(a), map = NavFragment.here(a);
		boolean car = a.isCarActivity();
		String key = on ? (YoldaGlass.look(ctx) + '|' + YoldaStyle.index(ctx) + '|' + YoldaOne.on(ctx, car) + (map ? "|harita" : "")) : "";
		Object was = frame.getTag(R.id.yolda_pane);
		if (key.equals((was == null) ? "" : was)) return;
		frame.setTag(R.id.yolda_pane, key);
		float d = ctx.getResources().getDisplayMetrics().density;
		int s = on ? Math.round(YoldaStyle.INSET * d) : 0;
		host.setPadding(s, on ? Math.round(YoldaStyle.TOP * d) : 0, s, s);
		bar(a, on, d);
		if (!on || map) { // tam ekran harita camın içinde değil, camların arkasında
			frame.setBackground(null);
			frame.setForeground(null);
			frame.setClipToOutline(false);
			frame.setOutlineProvider(ViewOutlineProvider.BACKGROUND);
			return;
		}
		YoldaGlass.paint(frame, YoldaOne.page(ctx));
		reveal(frame, null);
		frame.setClipToOutline(true);
		if (YoldaOne.on(ctx, car)) YoldaOne.Sheen.on(frame, 0, car);
	}

	/**
	 * Liste sayfalarının (Favoriler, Klasörler, Listeler) alttaki düğmeleri: camın altında, onunla aynı hizada ince cam
	 * şerit. Düğmeler manzaranın üstünde çıplak duruyor, ekleme düğmesi camın kenarından taşıyordu.
	 */
	private static void bar(MainActivityDelegate a, boolean on, float d) {
		View tb = a.findViewById(R.id.tool_bar), fab = a.findViewById(R.id.floating_button);
		int side = Math.round((YoldaStyle.BODY_RIGHT + YoldaStyle.INSET) * d);
		if ((tb != null) && (on || (tb.getTag(R.id.yolda_pane) != null))) {
			int l = tb.getPaddingLeft(), t = tb.getPaddingTop(), r = tb.getPaddingRight(), b = tb.getPaddingBottom();
			if (on) {
				if (tb.getTag(R.id.yolda_pane) == null) tb.setTag(R.id.yolda_pane, (tb.getBackground() == null) ? Boolean.TRUE : tb.getBackground());
				GradientDrawable g = YoldaOne.page(a.getContext());
				g.setCornerRadius(24 * d);
				YoldaGlass.paint(tb, g);
			} else {
				tb.setBackground((tb.getTag(R.id.yolda_pane) instanceof Drawable old) ? old : null);
				tb.setTag(R.id.yolda_pane, null);
			}
			tb.setPadding(l, t, r, b);
			if (tb.getLayoutParams() instanceof ViewGroup.MarginLayoutParams m) {
				m.setMarginEnd(on ? side : 0);
				m.rightMargin = on ? side : 0;
				tb.setLayoutParams(m);
			}
		}
		if ((fab != null) && (on || (fab.getTag(R.id.yolda_pane) != null)) && (fab.getLayoutParams() instanceof ViewGroup.MarginLayoutParams m)) {
			fab.setTag(R.id.yolda_pane, on ? Boolean.TRUE : null);
			int e = on ? (side + Math.round(12 * d)) : Math.round(15 * d);
			m.setMarginEnd(e);
			m.rightMargin = e;
			m.bottomMargin = Math.round((on ? (YoldaStyle.INSET + 12) : 12) * d);
			fab.setLayoutParams(m);
		}
	}

	/** Bu görünüm sayfaların camı mı. */
	static boolean is(@Nullable View frame) {
		return (frame != null) && (frame.getTag(R.id.yolda_pane) instanceof String s) && !s.isEmpty() && !s.endsWith("|harita");
	}

	/** Camın görünen bölümü ({@code r}: kabın içinde, px); null: tamamı. Ana sayfadaki cam buradan büyür. */
	static void reveal(View frame, @Nullable Rect r) {
		float q = YoldaOne.RADIUS * frame.getResources().getDisplayMetrics().density;
		frame.setOutlineProvider(new ViewOutlineProvider() {
			@Override
			public void getOutline(View v, Outline o) {
				if (r == null) o.setRoundRect(0, 0, v.getWidth(), v.getHeight(), q);
				else o.setRoundRect(r, q);
			}
		});
	}

	/** Camın içindeki kaydırılan alan: içerik kenarda kesilmesin, solsun. */
	public static void soften(ScrollView sv) {
		if (!wanted(sv.getContext())) return;
		sv.setVerticalFadingEdgeEnabled(true);
		sv.setFadingEdgeLength(dp(sv, 18));
	}

	/** Liste (ayarlar, klasörler): her satır ayrı kutu değil, camın içinde ince çizgiyle ayrılan satır. */
	public static void rows(RecyclerView list) {
		list.addOnChildAttachStateChangeListener(new RecyclerView.OnChildAttachStateChangeListener() {
			@Override
			public void onChildViewAttachedToWindow(@NonNull View v) {
				boolean on = wanted(v.getContext()), was = v.getTag(R.id.yolda_flat) != null;
				if (on == was) return;
				int l = v.getPaddingLeft(), t = v.getPaddingTop(), r = v.getPaddingRight(), b = v.getPaddingBottom();
				if (on) {
					v.setTag(R.id.yolda_flat, (v.getBackground() == null) ? Boolean.TRUE : v.getBackground());
					YoldaOne.flat(v, 14);
				} else { // dikey düzene dönüldü: kendi kutusu geri gelir
					v.setBackground((v.getTag(R.id.yolda_flat) instanceof Drawable d) ? d : null);
					v.setTag(R.id.yolda_flat, null);
				}
				v.setPadding(l, t, r, b);
			}

			@Override
			public void onChildViewDetachedFromWindow(@NonNull View v) {
			}
		});
		Rule rule = new Rule(list.getContext());
		list.addItemDecoration(new RecyclerView.ItemDecoration() {
			@Override
			public void onDraw(@NonNull Canvas c, @NonNull RecyclerView p, @NonNull RecyclerView.State s) {
				if ((p.getLayoutManager() instanceof GridLayoutManager) || !wanted(p.getContext())) return;
				for (int i = 0; i < p.getChildCount(); i++) {
					View v = p.getChildAt(i);
					if (p.getChildAdapterPosition(v) <= 0) continue;
					rule.across(c, p.getPaddingLeft(), p.getWidth() - p.getPaddingRight(), v.getTop() + v.getTranslationY());
				}
			}
		});
		if (!wanted(list.getContext())) return;
		list.setVerticalFadingEdgeEnabled(true);
		list.setFadingEdgeLength(dp(list, 18));
	}

	// ---- bölümler ----

	public static void kind(View v, String k) {
		v.setTag(R.id.yolda_kind, k);
	}

	static boolean flattened(View v) {
		return v.getTag(R.id.yolda_flat) != null;
	}

	private static boolean cardLike(View v) {
		Object k = v.getTag(R.id.yolda_kind);
		return CARD.equals(k) || SELECTED.equals(k);
	}

	private static int dp(View v, float x) {
		return Math.round(x * v.getResources().getDisplayMetrics().density);
	}

	/** Seçili olanın altındaki ışık. */
	static Drawable blob(Context ctx) {
		float d = ctx.getResources().getDisplayMetrics().density;
		int c = YoldaKokpitPalette.blend(YoldaGlass.primary(ctx, YoldaKit.accent(ctx)) | 0xFF000000, 0xFFFFFFFF, .25f);
		GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{YoldaStyle.alpha(c, .52f), YoldaStyle.alpha(c, .22f)});
		g.setCornerRadius(16 * d);
		g.setStroke(Math.max(1, Math.round(d)), YoldaStyle.alpha(YoldaKokpitPalette.blend(c, 0xFFFFFFFF, .5f), .75f));
		return new InsetDrawable(g, Math.round(4 * d));
	}

	/** Kutunun kendi zeminini kaldırır; dokunulanda basınca ışık, seçilide leke kalır. */
	static void flat(View v) {
		int l = v.getPaddingLeft(), t = v.getPaddingTop(), r = v.getPaddingRight(), b = v.getPaddingBottom();
		v.setTag(R.id.yolda_flat, Boolean.TRUE);
		if (SELECTED.equals(v.getTag(R.id.yolda_kind))) v.setBackground(blob(v.getContext()));
		else if (v.isClickable()) YoldaOne.flat(v, 16);
		else v.setBackground(null);
		v.setElevation(0);
		v.setPadding(l, t, r, b);
	}

	static boolean allCards(java.util.List<View> cells) {
		for (View v : cells) if (!cardLike(v)) return false;
		return !cells.isEmpty();
	}

	/** Çizgiyle ayrılan bir bölüm mü (içinde bölüm olan sade kap da sayılır). */
	private static boolean section(View v) {
		if (cardLike(v) || (v instanceof YoldaKit.Adaptive) || ((v instanceof YoldaKit.AutoGrid g) && g.joined())) return true;
		if (!plain(v)) return false;
		LinearLayout g = (LinearLayout) v;
		for (int i = 0; i < g.getChildCount(); i++) if (section(g.getChildAt(i))) return true;
		return false;
	}

	/** Kendi zemini ve türü olmayan kap. */
	private static boolean plain(View v) {
		return (v instanceof LinearLayout) && !(v instanceof YoldaKit.AutoGrid) && !(v instanceof YoldaKit.Adaptive)
				&& (v.getTag(R.id.yolda_kind) == null) && (v.getBackground() == null) && !v.isClickable();
	}

	/** Sütunun kutularını bölüme çevirir. Her ölçümden önce çağrılabilir: işlenen görünüm yeniden işlenmez. */
	public static void fit(LinearLayout col) {
		col.setClipChildren(false);
		col.setClipToPadding(false);
		int side = dp(col, SIDE);
		View prev = null;
		boolean ps = false;
		for (int i = 0; i < col.getChildCount(); i++) {
			View v = col.getChildAt(i);
			if (v.getVisibility() == View.GONE) continue;
			boolean s = section(v);
			if (v.getTag(R.id.yolda_fit) == null) {
				v.setTag(R.id.yolda_fit, Boolean.TRUE);
				LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) v.getLayoutParams();
				if (cardLike(v)) {
					int in = Math.min(v.getPaddingTop(), dp(col, 12)), ib = Math.min(v.getPaddingBottom(), dp(col, 12));
					flat(v);
					v.setPadding(side, label(prev) ? Math.min(in, dp(col, 6)) : in, side, ib);
					bleed(lp, side);
				} else if (v instanceof YoldaKit.AutoGrid g) {
					if (g.joined()) bleed(lp, side);
				} else if (v instanceof YoldaKit.Adaptive a) {
					a.join();
				} else if (plain(v)) {
					LinearLayout g = (LinearLayout) v;
					if (g.getOrientation() == LinearLayout.VERTICAL) fit(g);
				} else if (v instanceof ViewGroup g) scrap(g);
				if ((prev == null) && label(v) && (col.getParent() instanceof YoldaKit.Adaptive)) lp.topMargin = dp(col, 10); // üstünde çizgi var: bölüm adı ona yapışmasın
				if (prev != null) lp.topMargin = (s && (ps || label(prev))) ? 0 : (s || ps) ? dp(col, 8) : lp.topMargin;
				v.setLayoutParams(lp);
			}
			prev = v;
			ps = s;
		}
		if ((prev != null) && (col.getChildCount() == 2) && HERO.equals(prev.getTag(R.id.yolda_kind)) && (col.getParent() instanceof ScrollView)) {
			int min = Math.round(col.getResources().getConfiguration().screenHeightDp * .56f * col.getResources().getDisplayMetrics().density);
			if (prev.getMinimumHeight() < min) prev.setMinimumHeight(min);
		}
		if (!(col.getForeground() instanceof Rules)) col.setForeground(new Rules(col, side));
	}

	private static void bleed(LinearLayout.LayoutParams lp, int side) {
		lp.leftMargin = lp.rightMargin = -side;
	}

	/** Yatay kayan şeritteki küçük kutular (saatlik hava): zeminleri kalkar. */
	private static void scrap(ViewGroup g) {
		for (int i = 0; i < g.getChildCount(); i++) {
			View v = g.getChildAt(i);
			if (cardLike(v)) flat(v);
			else if (!HERO.equals(v.getTag(R.id.yolda_kind)) && (v instanceof ViewGroup x)) scrap(x);
		}
	}

	private static boolean label(@Nullable View v) {
		return (v != null) && LABEL.equals(v.getTag(R.id.yolda_kind));
	}

	/** Uçları kaybolan ince çizgi (bölümlerin, ızgara hücrelerinin ve iki sütunun arası). */
	static final class Rule {
		private final Paint p = new Paint();
		private final Matrix m = new Matrix();
		private final float t;
		private final Shader across, down;

		Rule(Context c) {
			t = Math.max(1f, c.getResources().getDisplayMetrics().density * .8f);
			int a = 0x3DFFFFFF, no = 0x00FFFFFF;
			across = new LinearGradient(0, 0, 1, 0, new int[]{no, a, a, no}, new float[]{0f, .1f, .9f, 1f}, Shader.TileMode.CLAMP);
			down = new LinearGradient(0, 0, 0, 1, new int[]{no, a, a, no}, new float[]{0f, .16f, .84f, 1f}, Shader.TileMode.CLAMP);
		}

		void across(Canvas c, float x0, float x1, float y) {
			m.setScale(x1 - x0, 1);
			m.postTranslate(x0, 0);
			across.setLocalMatrix(m);
			p.setShader(across);
			c.drawRect(x0, y - t / 2, x1, y + t / 2, p);
		}

		void down(Canvas c, float x, float y0, float y1) {
			m.setScale(1, y1 - y0);
			m.postTranslate(0, y0);
			down.setLocalMatrix(m);
			p.setShader(down);
			c.drawRect(x - t / 2, y0, x + t / 2, y1, p);
		}
	}

	private static final class Rules extends Drawable {
		private final LinearLayout of;
		private final int side;
		private final Rule rule;

		Rules(LinearLayout of, int side) {
			this.of = of;
			this.side = side;
			rule = new Rule(of.getContext());
		}

		@Override
		public void draw(@NonNull Canvas c) {
			View prev = null;
			boolean ps = false;
			float x0 = of.getPaddingLeft() - side, x1 = of.getWidth() - of.getPaddingRight() + side;
			for (int i = 0; i < of.getChildCount(); i++) {
				View v = of.getChildAt(i);
				if ((v.getVisibility() == View.GONE) || (v.getHeight() == 0)) continue;
				boolean s = section(v);
				if ((prev != null) && (s || ps) && !label(prev)) rule.across(c, x0, x1, s ? v.getTop() : (prev.getBottom() + v.getTop()) / 2f);
				prev = v;
				ps = s;
			}
		}

		@Override
		public void setAlpha(int a) {
		}

		@Override
		public void setColorFilter(@Nullable ColorFilter cf) {
		}

		@Override
		public int getOpacity() {
			return PixelFormat.TRANSLUCENT;
		}
	}
}
