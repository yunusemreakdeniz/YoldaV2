package me.aap.fermata.ui.view;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Outline;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;
import java.util.function.Consumer;

import me.aap.fermata.media.lib.MediaLib;
import me.aap.fermata.media.lib.MediaLib.PlayableItem;
import me.aap.fermata.media.radio.YoldaStreamItem;

/**
 * Tek Cam ana sayfasında radyo çalarken orta alanın altındaki istasyon şeridi (kullanıcı onayı 28 Ara, B): beş istasyon
 * görünür, ötekiler yana kaydırınca; çalan çerçeveli. Dokununca o istasyona geçer.
 */
@SuppressLint("ViewConstructor")
public final class YoldaStationStrip extends HorizontalScrollView {
	private static final int SHOWN = 5, MIN_W = 68;
	private final LinearLayout row;
	private final Consumer<PlayableItem> click;
	private final int accent;
	@Nullable
	private List<PlayableItem> items;
	private String cur;

	public YoldaStationStrip(Context ctx, int accent, Consumer<PlayableItem> click) {
		super(ctx);
		this.accent = accent;
		this.click = click;
		setHorizontalScrollBarEnabled(false);
		setHorizontalFadingEdgeEnabled(true);
		setFadingEdgeLength(dp(18));
		setOverScrollMode(OVER_SCROLL_NEVER);
		row = new LinearLayout(ctx);
		row.setGravity(Gravity.CENTER_VERTICAL);
		addView(row, new LayoutParams(-2, -1));
		setContentDescription("İstasyonlar");
	}

	/** İstasyonları ve çalanı gösterir; değişmediyse hiçbir şey yapmaz. */
	public void show(MediaLib lib, List<PlayableItem> l, @Nullable String curId) {
		if (l != items) {
			items = l;
			cur = null;
			fill(lib, l);
		}
		if ((curId == null) || curId.equals(cur)) return;
		cur = curId;
		mark();
	}

	private void fill(MediaLib lib, List<PlayableItem> l) {
		row.removeAllViews();
		Context ctx = getContext();
		float ts = YoldaStyle.textScale(ctx);
		for (PlayableItem pi : l) {
			LinearLayout c = new LinearLayout(ctx);
			c.setOrientation(LinearLayout.VERTICAL);
			c.setGravity(Gravity.CENTER);
			c.setPadding(dp(5), dp(4), dp(5), dp(4));
			c.setTag(pi.getId());
			c.setContentDescription("İstasyon: " + pi.getName());
			c.setFocusable(true);
			c.setOnClickListener(v -> {
				YoldaStyle.haptic(v);
				cur = pi.getId();
				mark();
				click.accept(pi);
			});
			c.addView(new Badge(ctx, lib, pi, true), new LinearLayout.LayoutParams(dp(36), dp(36)));
			TextView n = new TextView(ctx);
			n.setText(pi.getName());
			n.setTextSize(13 * ts);
			n.setTextColor(0xFFFFFFFF);
			n.setGravity(Gravity.CENTER);
			n.setIncludeFontPadding(false);
			n.setShadowLayer(dp(5), 0, dp(1), 0xE6000000);
			YoldaKit.shrinkable(n);
			LinearLayout.LayoutParams nl = new LinearLayout.LayoutParams(-1, -2);
			nl.topMargin = dp(6);
			c.addView(n, nl);
			row.addView(c, new LinearLayout.LayoutParams(tileW(getWidth()), -1));
		}
	}

	private int tileW(int w) {
		int n = Math.max(1, Math.min(SHOWN, row.getChildCount() + 1));
		if (items != null) n = Math.max(1, Math.min(SHOWN, items.size()));
		return (w <= 0) ? dp(MIN_W) : Math.max(dp(MIN_W), w / Math.max(n, 3)); // az istasyon varsa karolar devleşmesin
	}

	@Override
	protected void onSizeChanged(int w, int h, int ow, int oh) {
		super.onSizeChanged(w, h, ow, oh);
		if (w == ow) return;
		post(() -> {
			int tw = tileW(getWidth());
			for (int i = 0; i < row.getChildCount(); i++) {
				View c = row.getChildAt(i);
				if (c.getLayoutParams().width == tw) continue;
				c.getLayoutParams().width = tw;
				c.requestLayout();
			}
			post(() -> reveal(false));
		});
	}

	private void mark() {
		for (int i = 0; i < row.getChildCount(); i++) {
			LinearLayout c = (LinearLayout) row.getChildAt(i);
			boolean on = c.getTag().equals(cur);
			c.setSelected(on);
			if (on) {
				GradientDrawable g = new GradientDrawable();
				g.setCornerRadius(dp(18));
				g.setColor(YoldaStyle.alpha(accent, .13f));
				g.setStroke(dp(2), accent);
				c.setBackground(g);
			} else c.setBackground(null);
			TextView n = (TextView) c.getChildAt(1);
			n.setTypeface(on ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
			n.setAlpha(on ? 1f : .82f);
		}
		post(() -> reveal(true));
	}

	/** Çalan istasyon ortada; önceki ve sonraki yanında görünür. */
	private void reveal(boolean smooth) {
		for (int i = 0; i < row.getChildCount(); i++) {
			View c = row.getChildAt(i);
			if (!c.isSelected()) continue;
			int x = Math.max(0, (c.getLeft() + c.getRight() - getWidth()) / 2);
			if (smooth && isShown()) smoothScrollTo(x, 0);
			else scrollTo(x, 0);
			return;
		}
	}

	private int dp(int v) {
		return Math.round(v * getResources().getDisplayMetrics().density);
	}

	/** İstasyonun logosu beyaz plakada; logosu yoksa adının kısaltması. */
	public static final class Badge extends FrameLayout {
		private final boolean round;
		private final TextView word;
		private final ImageView pic;

		public Badge(Context ctx, MediaLib lib, PlayableItem pi, boolean round) {
			super(ctx);
			this.round = round;
			GradientDrawable g = new GradientDrawable();
			g.setColor(0xFFF7F8FA);
			setBackground(g);
			setClipToOutline(true);
			setOutlineProvider(new ViewOutlineProvider() {
				@Override
				public void getOutline(View v, Outline o) {
					o.setRoundRect(0, 0, v.getWidth(), v.getHeight(), radius(v.getHeight()));
				}
			});
			word = new TextView(ctx);
			word.setText(round ? brief(pi.getName()) : pi.getName());
			word.setTextColor(0xFF1B1E26);
			word.setTypeface(Typeface.DEFAULT_BOLD);
			word.setGravity(Gravity.CENTER);
			word.setIncludeFontPadding(false);
			word.setMaxLines(round ? 1 : 3);
			androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(word, 8, round ? 14 : 20, 1, android.util.TypedValue.COMPLEX_UNIT_DIP);
			int m = dp(round ? 4 : 8);
			LayoutParams wl = new LayoutParams(-1, -1);
			wl.setMargins(m, m, m, m);
			addView(word, wl);
			pic = new ImageView(ctx);
			pic.setScaleType(ImageView.ScaleType.FIT_CENTER);
			int in = dp(round ? 5 : 10);
			pic.setPadding(in, in, in, in);
			addView(pic, new LayoutParams(-1, -1));
			if (pi instanceof YoldaStreamItem s) {
				if ((s.getLogo() != null) && !s.getLogo().isEmpty()) load(lib, s.getLogo());
			} else pi.getIconUri().main().onSuccess(u -> {
				if (u != null) load(lib, u.toString());
			});
		}

		private void load(MediaLib lib, String url) {
			try {
				lib.getBitmap(url, true, true).main().onSuccess(b -> {
					if (b == null) return;
					pic.setImageBitmap(b);
					word.setVisibility(GONE);
				});
			} catch (Throwable ex) {
				me.aap.utils.log.Log.d(ex, "İstasyon logosu alınamadı");
			}
		}

		private float radius(int h) {
			return round ? h / 2f : h * .26f;
		}

		@Override
		protected void onSizeChanged(int w, int h, int ow, int oh) {
			super.onSizeChanged(w, h, ow, oh);
			if (getBackground() instanceof GradientDrawable g) g.setCornerRadius(radius(h));
		}

		private int dp(int v) {
			return Math.round(v * getResources().getDisplayMetrics().density);
		}
	}

	/** "TRT Radyo 1" → "TR1", "Kral FM" → "KF", "Metropol" → "Met". */
	@NonNull
	static String brief(String name) {
		String[] w = name.trim().split("\\s+");
		if (w.length == 1) return (w[0].length() <= 4) ? w[0] : w[0].substring(0, 3);
		StringBuilder b = new StringBuilder();
		for (int i = 0; (i < w.length) && (i < 3); i++) if (!w[i].isEmpty()) b.append(w[i].charAt(0));
		return b.toString().toUpperCase(new java.util.Locale("tr", "TR"));
	}
}
