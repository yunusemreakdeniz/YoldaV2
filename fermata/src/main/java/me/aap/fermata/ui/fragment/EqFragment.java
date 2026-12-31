package me.aap.fermata.ui.fragment;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import me.aap.fermata.R;
import me.aap.fermata.media.engine.YoldaEq;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.view.YoldaKit;
import me.aap.fermata.ui.view.YoldaStyle;

/**
 * Ekolayzer sayfası (Ekolayzer kartına dokununca): hazır ayarlar iki sütunlu büyük kutucuklar (seçili vurgulu,
 * dokununca çalan yayına hemen uygulanır), her birinin kısa açıklaması; bir şey çalarken "Bant ayarları".
 */
public class EqFragment extends MainActivityFragment {
	private FrameLayout root;
	private YoldaStyle.Theme t;

	@Override
	public int getFragmentId() {
		return R.id.yolda_eq_fragment;
	}

	@Override
	public CharSequence getTitle() {
		return "Ekolayzer";
	}

	@Override
	public me.aap.utils.ui.view.ToolBarView.Mediator getToolBarMediator() {
		return YoldaFullScreen.instance;
	}

	@Override
	public me.aap.utils.ui.view.FloatingButton.Mediator getFloatingButtonMediator() {
		return YoldaNoFab.instance;
	}

	@Nullable
	@Override
	public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
		root = new FrameLayout(requireContext());
		render();
		return root;
	}

	@Override
	public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
		ViewGroup.LayoutParams lp = view.getLayoutParams();
		if (lp != null) {
			lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
			lp.height = ViewGroup.LayoutParams.MATCH_PARENT;
			view.setLayoutParams(lp);
		}
	}

	@Override
	public void onHiddenChanged(boolean hidden) {
		super.onHiddenChanged(hidden);
		if (!hidden) render();
	}

	static String hint(String preset) {
		return switch (preset) {
			case "Kapalı" -> "Ses olduğu gibi";
			case "Pop" -> "Vokal ve orta sesler önde";
			case "Rock" -> "Bas ve tiz güçlü";
			case "Konuşma" -> "Haber, podcast: sesler net";
			case "Bas" -> "Derin bas";
			case "Araç" -> "Yol uğultusuna karşı";
			case "Klasik" -> "Geniş, dengeli";
			case "Caz" -> "Sıcak, yumuşak";
			case "Özel" -> "Aşağıdaki bantlarla kendi ayarın";
			default -> "";
		};
	}

	private void render() {
		if ((root == null) || !isAdded()) return;
		Context ctx = requireContext();
		MainActivityDelegate a = getActivityDelegate();
		t = YoldaStyle.current(ctx);
		root.removeAllViews();
		LinearLayout col = YoldaKit.page(root, ctx);
		String cur = YoldaEq.current(ctx);
		var eng = a.getMediaSessionCallback().getEngine();
		boolean can = (eng != null) && (eng.getAudioEffects() != null);
		col.addView(YoldaKit.header(ctx, "Ekolayzer", "Şu an: " + cur + " · " + hint(cur),
				YoldaKit.round(ctx, R.drawable.yi_settings, can ? "Gelişmiş ayarlar" : "Gelişmiş ayarlar (önce bir şey çal)",
						YoldaKit.Kind.GHOST, 52, v -> {
							var e = a.getMediaSessionCallback().getEngine();
							if ((e != null) && (e.getAudioEffects() != null)) a.showFragment(R.id.audio_effects_fragment);
							else YoldaStyle.toast(ctx, "Bant ayarları için önce bir şey çal");
						})));
		LinearLayout[] cs = YoldaKit.columns(col, 1, 1.15f, 480);

		// Hazır ayarlar
		YoldaKit.add(cs[0], YoldaKit.label(ctx, "Hazır ayarlar"), 0);
		java.util.List<View> tiles = new java.util.ArrayList<>();
		boolean pane = me.aap.fermata.ui.view.YoldaPane.wanted(ctx); // ortak camda: adlar solda, bantlar sağda, hepsi tek ekranda
		for (String n : YoldaEq.names()) {
			boolean sel = n.equals(cur);
			LinearLayout b = YoldaKit.vbox(ctx);
			b.setGravity(Gravity.CENTER_VERTICAL);
			b.setPadding(dp(14), dp(10), dp(14), dp(10));
			b.setMinimumHeight(dp(pane ? 52 : 76));
			YoldaKit.select(b, sel);
			b.addView(YoldaKit.one(ctx, n, pane ? 17 : 18, true, t.ink));
			TextView h = YoldaKit.text(ctx, hint(n), 12, false, t.muted);
			h.setMaxLines(2);
			h.setEllipsize(android.text.TextUtils.TruncateAt.END);
			LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-2, -2);
			hp.topMargin = dp(3);
			if (!pane) b.addView(h, hp); // seçilenin açıklaması zaten başlıkta
			b.setClickable(true);
			b.setContentDescription("Ses ayarı " + n + (sel ? ", seçili" : ""));
			b.setOnClickListener(v -> {
				YoldaStyle.haptic(v);
				YoldaEq.setCurrent(ctx, n);
				a.getMediaSessionCallback().yoldaEqChanged();
				YoldaStyle.toast(ctx, "Ses ayarı: " + n);
				render();
			});
			tiles.add(b);
		}
		View presets = new YoldaKit.AutoGrid(ctx, pane ? 108 : 140, 8, tiles);
		if (pane) presets.setTag(R.id.yolda_fit, Boolean.TRUE); // seçilinin ışığı camın kenarına taşmasın, başlıkla aynı hizada başlasın
		YoldaKit.add(cs[0], presets, 8);
		YoldaKit.add(cs[0], YoldaKit.note(ctx, R.drawable.yi_mic, YoldaKit.accent(ctx),
				"Sesle: “rock ekolayzer”, “ses modunu konuşma yap”, “ekolayzeri kapat”"), 12);

		// Bantlar
		YoldaKit.add(cs[1], bandsPanel(ctx, a, cur), 0);
	}

	/**
	 * Bantlar: beş büyük dikey sürgü (60 Hz - 14 kHz, -10..+10 dB). Seçili hazır ayarın değerlerini gösterir;
	 * bir sürgü oynatılınca "Özel" seçilir, ses kısa aralıklarla ve bırakınca hemen uygulanır.
	 */
	private View bandsPanel(Context ctx, MainActivityDelegate a, String cur) {
		LinearLayout box = new LinearLayout(ctx);
		box.setOrientation(LinearLayout.VERTICAL);
		box.setPadding(dp(16), dp(16), dp(16), dp(12));
		boolean pane = me.aap.fermata.ui.view.YoldaPane.wanted(ctx);
		box.setBackground(YoldaStyle.glass(ctx, t, 24));
		if (pane) me.aap.fermata.ui.view.YoldaPane.kind(box, me.aap.fermata.ui.view.YoldaPane.CARD);
		LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(-1, -2);
		blp.topMargin = dp(16);
		box.setLayoutParams(blp);
		boolean custom = YoldaEq.CUSTOM.equals(cur);
		TextView reset = text(ctx, "Sıfırla", 15, true, t.ink);
		if (pane) { // başlık ve sıfırla tek satırda
			LinearLayout hr = YoldaKit.hbox(ctx);
			hr.addView(YoldaKit.label(ctx, "Bantlar · " + cur), new LinearLayout.LayoutParams(0, -2, 1f));
			reset.setPadding(dp(16), 0, dp(16), 0);
			hr.addView(reset, new LinearLayout.LayoutParams(-2, dp(48)));
			box.addView(hr);
		} else box.addView(text(ctx, custom ? "Bantlar · Özel" : ("Bantlar · " + cur + " (oynatınca Özel olur)"), 17, true, t.ink));
		int[] g = YoldaEq.gains(ctx, cur);
		// eğri (Mola'dan): bantların birlikte nasıl bir ses verdiği bir bakışta
		YoldaEqCurve curve = new YoldaEqCurve(ctx, me.aap.fermata.ui.view.YoldaMap.glow(ctx));
		curve.setGains(g);
		LinearLayout.LayoutParams cvl = new LinearLayout.LayoutParams(-1, dp(pane ? 44 : a.isCarActivity() ? 64 : 88));
		cvl.topMargin = dp(10);
		box.addView(curve, cvl);
		LinearLayout row = new LinearLayout(ctx);
		row.setOrientation(LinearLayout.HORIZONTAL);
		row.setPadding(0, dp(pane ? 4 : 12), 0, 0);
		boolean car = a.isCarActivity();
		int h = dp(pane ? Math.max(110, Math.min(260, YoldaStyle.heightDp(ctx) - 262)) : car ? 200 : 260);
		TextView[] vals = new TextView[g.length];
		long[] lastApply = {0};
		for (int i = 0; i < g.length; i++) {
			int bi = i;
			LinearLayout c = new LinearLayout(ctx);
			c.setOrientation(LinearLayout.VERTICAL);
			c.setGravity(Gravity.CENTER_HORIZONTAL);
			TextView v = text(ctx, YoldaEqBand.fmt(g[i]), 16, true, t.ink);
			v.setGravity(Gravity.CENTER);
			vals[i] = v;
			c.addView(v, new LinearLayout.LayoutParams(-1, -2));
			YoldaEqBand band = new YoldaEqBand(ctx, g[i], me.aap.fermata.ui.view.YoldaMap.glow(ctx));
			band.setContentDescription(YoldaEq.bandLabel(i) + " bandı, " + YoldaEqBand.fmt(g[i]) + " desibel");
			band.listener = (db, done) -> {
				g[bi] = db;
				curve.setGains(g);
				vals[bi].setText(YoldaEqBand.fmt(db));
				band.setContentDescription(YoldaEq.bandLabel(bi) + " bandı, " + YoldaEqBand.fmt(db) + " desibel");
				long now = System.currentTimeMillis();
				if (done || (now - lastApply[0] > 300)) { // ses kısa aralıklarla: sürüklerken de duyulsun
					lastApply[0] = now;
					YoldaEq.setCustom(ctx, g);
					a.getMediaSessionCallback().yoldaEqChanged();
				}
				if (done && !YoldaEq.CUSTOM.equals(cur)) render(); // başlık "Özel", kutucuk seçimi
			};
			LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(-1, h);
			bl.topMargin = dp(pane ? 2 : 8);
			c.addView(band, bl);
			TextView f = text(ctx, YoldaEq.bandLabel(i), 13, false, t.muted);
			f.setGravity(Gravity.CENTER);
			f.setPadding(0, dp(pane ? 2 : 8), 0, 0);
			c.addView(f, new LinearLayout.LayoutParams(-1, -2));
			row.addView(c, new LinearLayout.LayoutParams(0, -2, 1f));
		}
		box.addView(row);
		reset.setGravity(Gravity.CENTER);
		reset.setBackground(YoldaStyle.glass(ctx, t, 999));
		reset.setClickable(true);
		reset.setOnClickListener(v -> {
			YoldaEq.setCustom(ctx, new int[g.length]);
			a.getMediaSessionCallback().yoldaEqChanged();
			render();
		});
		if (pane) return box;
		LinearLayout.LayoutParams rl = new LinearLayout.LayoutParams(-1, dp(48));
		rl.topMargin = dp(12);
		box.addView(reset, rl);
		return box;
	}

	private static TextView text(Context ctx, String s, float size, boolean bold, int color) {
		TextView v = YoldaKit.whole(new TextView(ctx));
		v.setText(s);
		v.setTextSize(YoldaStyle.type(size) * YoldaStyle.textScale(ctx));
		v.setTextColor(color);
		if (bold) v.setTypeface(Typeface.DEFAULT_BOLD);
		return v;
	}

	private int dp(int v) {
		return Math.round(v * me.aap.fermata.ui.view.YoldaKit.density(this));
	}
}
