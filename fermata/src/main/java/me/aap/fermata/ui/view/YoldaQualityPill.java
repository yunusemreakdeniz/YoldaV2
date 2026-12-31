package me.aap.fermata.ui.view;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.constraintlayout.widget.ConstraintLayout;

import me.aap.fermata.R;
import me.aap.fermata.media.engine.MediaEngine;
import me.aap.fermata.ui.activity.MainActivityDelegate;

/**
 * Video izlerken sağ üstte kalite düğmesi ("480p ▾"): dokununca 360p · 480p · 720p · 1080p · Otomatik açılır,
 * seçilen kalite çalan videoya (TV ve YouTube) hemen uygulanır. Öteki video düğmeleri gibi yalnız ekrana dokununca
 * görünür; YouTube sayfasında (tam ekran değilken) durur ve soluklaşır. Video ekrandan kalkınca kendisi de kalkar.
 */
@SuppressLint("ViewConstructor")
public class YoldaQualityPill extends LinearLayout {
	private static final Object TAG = new Object();
	private final MainActivityDelegate a;
	private boolean open;
	private final Runnable dim = () -> animate().alpha(0.45f).setDuration(400).start();

	private YoldaQualityPill(MainActivityDelegate a) {
		super(a.getContext());
		this.a = a;
		setOrientation(HORIZONTAL);
		setGravity(Gravity.CENTER_VERTICAL);
		setTag(R.id.yolda_vq, TAG);
		setElevation(dp(40));
		render();
	}

	/** Video ekrandaysa düğmeyi göster, değilse kaldır (video modu ve YouTube ekranı değiştikçe çağrılır). */
	public static void update(MainActivityDelegate a) {
		View host = a.findViewById(R.id.main_activity);
		if (!(host instanceof ConstraintLayout cl)) return;
		YoldaQualityPill cur = find(cl);
		boolean want = a.yoldaVideoOnScreen() && !BodyLayout.yoldaInlineCard(a); // kart içi videoda yok (Pano düğmelerine biniyordu)
		if (want && me.aap.fermata.ui.fragment.YoldaRemote.isShown(a)) want = false; // telefon kumandası açıkken başlığına biniyordu
		if (want && !a.isVideoMode() && YoldaNowPlaying.isMusic(a.getMediaSessionCallback())) want = false; // şarkıda video kalitesi yok
		if (want && (a.getCurrentPlayable() instanceof me.aap.fermata.media.radio.YoldaStreamItem s) && s.isFile()) want = false; // telefondaki videonun kalitesi seçilmez
		if (want && YoldaNowPlaying.isShown(a)) want = false; // "Şimdi çalıyor" açıkken başlığına ve ★ düğmesine biniyordu
		if (want && (cur == null)) {
			YoldaQualityPill p = new YoldaQualityPill(a);
			cl.addView(p, p.params(cl));
			p.sync(false);
		} else if (!want && (cur != null)) {
			cl.removeView(cur);
		} else if (cur != null) { // düğmeler yer değiştirdi (tam ekran / alan): yine onların solunda
			ConstraintLayout.LayoutParams lp = cur.params(cl);
			ViewGroup.LayoutParams old = cur.getLayoutParams();
			if (!(old instanceof ConstraintLayout.LayoutParams o) || (o.endToStart != lp.endToStart) || (o.endToEnd != lp.endToEnd)
					|| (o.topMargin != lp.topMargin) || (o.rightMargin != lp.rightMargin)) cur.setLayoutParams(lp);
			cur.sync(true);
		}
	}

	/**
	 * Yer: sağ üstteki video düğmelerinin (⤢ tam ekran / ✕ kapat) hemen solunda, aynı hizada; üstlerine binmez
	 * (önceden kalite düğmesi küçült düğmesinin üstüne geliyordu).
	 */
	private ConstraintLayout.LayoutParams params(ConstraintLayout cl) {
		ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(-2, -2);
		View anchor = a.yoldaVideoTopRight();
		if ((anchor != null) && (anchor.getId() != View.NO_ID) && (anchor.getParent() == cl)) {
			lp.endToStart = anchor.getId();
			lp.topToTop = anchor.getId();
			lp.bottomToBottom = anchor.getId();
			lp.rightMargin = dp(10);
		} else {
			lp.topToTop = lp.endToEnd = ConstraintLayout.LayoutParams.PARENT_ID;
			lp.topMargin = YoldaStyle.cutoutTop(a.getContext()) + dp(16);
			lp.rightMargin = dp(16 + 56 + 10); // sağ üstte ✕ (videoyu kapat) var: onun solunda
		}
		return lp;
	}

	private static YoldaQualityPill find(ViewGroup g) {
		for (int i = 0; i < g.getChildCount(); i++) {
			if (g.getChildAt(i) instanceof YoldaQualityPill p) return p;
		}
		return null;
	}

	/** Son uygulanan durum: 1 tam ekranda görünür, 2 tam ekranda gizli, 3 YouTube sayfası. */
	private int state;

	private void sync(boolean anim) {
		int s = !a.isVideoMode() ? 3 : a.isYoldaVideoUi() ? 1 : 2;
		if (s == state) return;
		state = s;
		removeCallbacks(dim);
		if (s == 3) {
			animate().cancel();
			setVisibility(VISIBLE);
			poke();
			return;
		}
		if ((s == 2) && open) {
			open = false;
			render();
		}
		MainActivityDelegate.videoUi(this, s == 1, anim);
	}

	/** Görünür yap, birkaç saniye sonra soluklaştır. Tam ekranda: düğmelerin süresi uzar. */
	private void poke() {
		removeCallbacks(dim);
		if (a.isVideoMode()) {
			a.getControlPanel().keepVideoControls();
			return;
		}
		animate().alpha(1f).setDuration(150).start();
		postDelayed(dim, 4000);
	}

	private void render() {
		removeAllViews();
		Context ctx = getContext();
		String cur = YoldaStyle.videoQuality(ctx);
		if (!open) {
			TextView b = chip(ctx, "HD " + YoldaStyle.videoQualityLabel(cur) + "  ▾", false);
			b.setContentDescription("Video kalitesi: " + YoldaStyle.videoQualityLabel(cur) + ", değiştir");
			b.setOnClickListener(v -> {
				open = true;
				render();
				poke();
			});
			addView(b, new LayoutParams(-2, dp(48)));
			return;
		}
		for (String q : YoldaStyle.VIDEO_QUALITIES) {
			boolean sel = q.equals(cur);
			TextView b = chip(ctx, YoldaStyle.videoQualityLabel(q), sel);
			b.setContentDescription("Video kalitesi " + YoldaStyle.videoQualityLabel(q) + (sel ? ", seçili" : ""));
			b.setOnClickListener(v -> {
				YoldaStyle.setVideoQuality(ctx, q);
				MediaEngine eng = a.getMediaSessionCallback().getEngine();
				if (eng != null) eng.yoldaVideoQualityChanged();
				YoldaStyle.toast(ctx, "Video kalitesi: " + YoldaStyle.videoQualityLabel(q));
				open = false;
				render();
				poke();
			});
			LayoutParams lp = new LayoutParams(-2, dp(48));
			lp.leftMargin = dp(6);
			addView(b, lp);
		}
	}

	private TextView chip(Context ctx, String s, boolean sel) {
		TextView b = YoldaKit.whole(new TextView(ctx));
		b.setText(s);
		b.setTextSize(a.isCarActivity() ? 17 : 14);
		b.setTypeface(Typeface.DEFAULT_BOLD);
		b.setTextColor(sel ? YoldaGlass.primaryInk(ctx, 0xFF111827) : 0xFFFFFFFF);
		b.setIncludeFontPadding(false);
		b.setGravity(Gravity.CENTER);
		b.setPadding(dp(16), 0, dp(16), 0);
		b.setMinWidth(dp(56));
		if (sel) {
			GradientDrawable g = new GradientDrawable();
			g.setCornerRadius(dp(999));
			g.setColor(YoldaGlass.primary(ctx, 0xFFFFF4D6));
			YoldaGlass.paint(b, g);
		} else { // diğer video düğmeleriyle aynı cam (liquid)
			b.setBackground(YoldaStyle.glass(ctx, YoldaStyle.current(ctx), 999));
		}
		b.setClickable(true);
		return b;
	}

	int dp(int v) {
		return Math.round(v * getResources().getDisplayMetrics().density);
	}
}
