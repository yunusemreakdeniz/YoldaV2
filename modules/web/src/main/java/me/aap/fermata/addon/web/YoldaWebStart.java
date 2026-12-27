package me.aap.fermata.addon.web;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import me.aap.fermata.R;
import me.aap.fermata.ui.view.YoldaKit;
import me.aap.fermata.ui.view.YoldaStyle;

/** Tarayıcının başlangıç sayfası: büyük arama kutusu, kaldığın yer, sık kullanılan siteler ve yer imleri. */
@SuppressLint("ViewConstructor")
final class YoldaWebStart extends ScrollView {
	/** Ad, adres, renk. */
	private static final Object[][] SITES = {
			{"Google", "https://www.google.com/?hl=tr", 0xFF4285F4}, {"YouTube", "https://m.youtube.com/", 0xFFFF0033},
			{"Haberler", "https://news.google.com/?hl=tr&gl=TR&ceid=TR:tr", 0xFF0F9D58}, {"Hava durumu", "https://www.mgm.gov.tr", 0xFF0EA5E9},
			{"Vikipedi", "https://tr.m.wikipedia.org", 0xFF64748B}, {"ChatGPT", "https://chatgpt.com", 0xFF10A37F},
			{"e-Devlet", "https://www.turkiye.gov.tr", 0xFFE11D48}, {"Sahibinden", "https://www.sahibinden.com", 0xFFF5B800},
			{"Trendyol", "https://www.trendyol.com", 0xFFF27A1A}, {"Instagram", "https://www.instagram.com", 0xFFC13584},
			{"X", "https://x.com", 0xFF334155}, {"Ekşi Sözlük", "https://eksisozluk.com", 0xFF5B9A2F}};

	private final WebBrowserFragment page;
	private final LinearLayout col;

	YoldaWebStart(Context ctx, WebBrowserFragment page) {
		super(ctx);
		this.page = page;
		setVisibility(GONE);
		setFillViewport(true);
		setVerticalScrollBarEnabled(false);
		setBackground(YoldaStyle.glass(ctx, YoldaStyle.current(ctx), 24));
		setClipToOutline(true);
		col = YoldaKit.vbox(ctx);
		int p = YoldaKit.dp(ctx, 16);
		col.setPadding(p, p, p, p);
		addView(col, new LayoutParams(-1, -2));
	}

	void fill() {
		Context ctx = getContext();
		WebBrowserAddon addon = page.getAddon();
		col.removeAllViews();
		scrollTo(0, 0);
		YoldaStyle.Theme t = YoldaStyle.current(ctx);
		LinearLayout s = YoldaKit.hbox(ctx);
		s.setGravity(Gravity.CENTER_VERTICAL);
		s.setPadding(YoldaKit.dp(ctx, 20), 0, YoldaKit.dp(ctx, 4), 0);
		s.setBackground(YoldaStyle.searchField(ctx, t));
		s.setClickable(true);
		s.setContentDescription("İnternette ara");
		s.setOnClickListener(v -> page.yoldaSearch());
		s.addView(YoldaKit.one(ctx, "İnternette ara ya da adres yaz", 18, false, YoldaStyle.alpha(t.ink, .75f)), new LinearLayout.LayoutParams(0, -2, 1f));
		s.addView(YoldaKit.round(ctx, R.drawable.yi_mic, "Sesle ara", YoldaKit.Kind.GHOST, 48, v -> page.yoldaVoice()));
		col.addView(s, new LinearLayout.LayoutParams(-1, YoldaKit.dp(ctx, 56)));

		String last = (addon == null) ? null : addon.getLastUrl();
		if ((last != null) && last.startsWith("http") && !last.matches("https?://(www\\.)?google\\.com/?.{0,6}"))
			YoldaKit.add(col, YoldaKit.row(ctx, R.drawable.yi_history, YoldaKit.accent(ctx), "Kaldığın sayfa", YoldaUrlBar.hostOf(last), null,
					v -> page.loadUrl(last)), 10);

		if (addon != null) {
			Map<String, String> marks = addon.getBookmarks();
			if (!marks.isEmpty()) {
				YoldaKit.add(col, YoldaKit.label(ctx, "Yer imlerin"), 14);
				List<View> l = new ArrayList<>();
				for (Map.Entry<String, String> e : marks.entrySet()) {
					View v = tile(ctx, e.getValue(), YoldaUrlBar.hostOf(e.getKey()), YoldaKit.accent(ctx), x -> page.loadUrl(e.getKey()));
					v.setOnLongClickListener(x -> {
						addon.removeBookmark(e.getKey());
						YoldaStyle.toast(ctx, "Yer imi silindi: " + e.getValue());
						fill();
						return true;
					});
					l.add(v);
				}
				YoldaKit.add(col, new YoldaKit.AutoGrid(ctx, 180, 10, l), 6);
			}
		}
		YoldaKit.add(col, YoldaKit.label(ctx, "Siteler"), 14);
		List<View> l = new ArrayList<>();
		for (Object[] x : SITES) l.add(tile(ctx, (String) x[0], null, (int) x[2], v -> page.loadUrl((String) x[1])));
		YoldaKit.add(col, new YoldaKit.AutoGrid(ctx, 150, 10, l), 6);
	}

	/** Site kutusu: renkli baş harf, ad. */
	private static View tile(Context ctx, String name, String sub, int color, OnClickListener click) {
		LinearLayout c = YoldaKit.hbox(ctx);
		c.setGravity(Gravity.CENTER_VERTICAL);
		int p = YoldaKit.dp(ctx, 10);
		c.setPadding(p, p, p, p);
		c.setMinimumHeight(YoldaKit.dp(ctx, 64));
		GradientDrawable g = new GradientDrawable();
		g.setCornerRadius(YoldaKit.dp(ctx, 18));
		g.setColor(0x1FFFFFFF);
		c.setBackground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(0x40FFFFFF), g, null));
		c.setClickable(true);
		c.setContentDescription(name);
		c.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			click.onClick(v);
		});
		TextView i = YoldaKit.one(ctx, name.substring(0, 1).toUpperCase(new java.util.Locale("tr")), 19, true, 0xFFFFFFFF);
		i.setGravity(Gravity.CENTER);
		GradientDrawable o = new GradientDrawable();
		o.setCornerRadius(YoldaKit.dp(ctx, 13));
		o.setColor(color | 0xFF000000);
		i.setBackground(o);
		c.addView(i, new LinearLayout.LayoutParams(YoldaKit.dp(ctx, 42), YoldaKit.dp(ctx, 42)));
		LinearLayout tx = YoldaKit.vbox(ctx);
		tx.setPadding(p, 0, 0, 0);
		tx.addView(YoldaKit.one(ctx, name, 16, true, YoldaStyle.current(ctx).ink));
		if (sub != null) tx.addView(YoldaKit.one(ctx, sub, 13, false, YoldaStyle.current(ctx).muted));
		c.addView(tx, new LinearLayout.LayoutParams(0, -2, 1f));
		return c;
	}
}
