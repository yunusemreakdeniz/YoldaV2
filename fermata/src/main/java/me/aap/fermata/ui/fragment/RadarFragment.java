package me.aap.fermata.ui.fragment;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import me.aap.fermata.R;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.fragment.YoldaRadarCore.Ahead;
import me.aap.fermata.ui.view.YoldaKit;
import me.aap.fermata.ui.view.YoldaStyle;

/**
 * Radar ve hız: açık / kapalı, sesli uyarı, hız aşımı uyarısı; anlık hız ve yolun sınırı; öndeki ve yakındaki
 * radarlar (uzaklık, tür, sınır); bulunduğun yere radar ekleme; listeyi güncelleme.
 */
public class RadarFragment extends MainActivityFragment {
	private FrameLayout root;
	private YoldaStyle.Theme t;
	private final Runnable listener = this::onRadar;
	private long renderedAt;

	@Override
	public int getFragmentId() {
		return R.id.yolda_radar_fragment;
	}

	@Override
	public CharSequence getTitle() {
		return "Sürüş";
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
	public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
													 @Nullable Bundle savedInstanceState) {
		root = new FrameLayout(requireContext());
		render();
		YoldaRadar.addListener(listener);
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
	public void onDestroyView() {
		YoldaRadar.removeListener(listener);
		super.onDestroyView();
	}

	@Override
	public void onHiddenChanged(boolean hidden) {
		super.onHiddenChanged(hidden);
		if (!hidden) render();
	}

	/**
	 * Konum her saniye gelir: ekran yeniden kurulmaz (kurulunca içindeyken sürekli kıpırdıyordu); yalnız üstteki
	 * hız / sınır / önde radar satırları yerinde güncellenir. Listeler ekran açılınca ve bir ayar değişince yenilenir.
	 */
	private void onRadar() {
		if (isHidden() || (root == null) || (liveSpeed == null)) return;
		Context ctx = getContext();
		if (ctx == null) return;
		setIf(liveSign, (YoldaRadar.limit > 0) ? String.valueOf(YoldaRadar.limit) : "–");
		setIf(liveSpeed, speedNum(ctx));
		setIf(liveUnit, speedUnit(ctx));
		setIf(liveLimit, limLine());
	}

	@Nullable
	private TextView liveSign, liveSpeed, liveUnit, liveLimit;

	/** Büyük hız rakamı ("48") ya da durum yokken "–". */
	private static String speedNum(Context ctx) {
		if (!YoldaRadar.isEnabled(ctx) || !YoldaRadar.hasPermission(ctx) || !YoldaRadar.hasFix() || (YoldaRadar.speed < 0)) return "–";
		return String.valueOf(YoldaRadar.speed);
	}

	/** Rakamın yanındaki birim ya da durum ("km/s", "GPS bekleniyor…"). */
	private String speedUnit(Context ctx) {
		String l = speedLine(ctx);
		return l.endsWith(" km/s") ? "km/s" : l;
	}

	private static void setIf(@Nullable TextView t, String s) {
		if ((t != null) && !android.text.TextUtils.equals(t.getText(), s)) t.setText(s);
	}

	private String speedLine(Context ctx) {
		if (!YoldaRadar.isEnabled(ctx)) return "Radar uyarıları kapalı";
		if (!YoldaRadar.hasPermission(ctx)) return "Konum izni gerekli";
		if (!YoldaRadar.hasFix()) return "GPS bekleniyor…"; // kısa: araçta büyük yazıda üç satıra bölünüyordu
		return (YoldaRadar.speed >= 0) ? (YoldaRadar.speed + " km/s") : "Hız bilinmiyor";
	}

	private String limLine() {
		int lim = YoldaRadar.limit;
		String l = (lim > 0) ? ("Hız sınırı " + lim + (YoldaRadar.limitEstimated ? " (yol türüne göre tahmini)" : ""))
				: "Bu yolun hız sınırı bilinmiyor";
		Ahead ah = YoldaRadar.ahead;
		if (ah != null) l += "\nÖnde " + ah.cam().label().toLowerCase(new Locale("tr")) + ": " + meters(ah.meters());
		return l;
	}

	private void render() {
		if ((root == null) || !isAdded()) return;
		renderedAt = System.currentTimeMillis();
		Context ctx = requireContext();
		MainActivityDelegate a = getActivityDelegate();
		t = YoldaStyle.current(ctx);
		int scrollY = 0;
		if ((root.getChildCount() > 0) && (root.getChildAt(0) instanceof ScrollView sv)) scrollY = sv.getScrollY();
		root.removeAllViews();
		LinearLayout col = YoldaKit.page(root, ctx);
		ScrollView scroll = (ScrollView) root.getChildAt(root.getChildCount() - 1);
		int sy = scrollY;
		scroll.post(() -> scroll.scrollTo(0, sy));

		boolean on = YoldaRadar.isEnabled(ctx);
		boolean perm = YoldaRadar.hasPermission(ctx);
		// GPS durumu burada yazmaz: başlık canlı değil, konum gelince de "bekleniyor" kalıyordu; hızın yanında canlı yazar
		col.addView(YoldaKit.header(ctx, "Sürüş ve radar", "Hızın, hız sınırı ve önündeki radarlar",
				YoldaKit.round(ctx, R.drawable.yi_volume, "Radar uyarısını dinle", YoldaKit.Kind.GHOST, 48, v -> YoldaRadar.testAlert(ctx, false))));
		if (on && !perm) YoldaKit.add(col, YoldaKit.note(ctx, R.drawable.yi_radar, YoldaKit.WARN,
				"Radar uyarıları için konum izni gerekiyor. Dokun: izin ver."), 12).setOnClickListener(v -> askPermission(a));

		LinearLayout[] cs = YoldaKit.columns(col, 1.1f, 1f);
		LinearLayout left = cs[0], right = cs[1];

		// Anlık: büyük hız, sağda hız sınırı levhası, altında önde radar
		LinearLayout now = YoldaKit.card(ctx, 18, 24);
		LinearLayout nr = YoldaKit.hbox(ctx);
		LinearLayout info = YoldaKit.vbox(ctx);
		info.addView(YoldaKit.label(ctx, "Hızın"));
		LinearLayout sp = YoldaKit.hbox(ctx);
		sp.setGravity(Gravity.BOTTOM);
		liveSpeed = YoldaKit.one(ctx, speedNum(ctx), 64, true, t.ink);
		liveSpeed.setLetterSpacing(-0.03f);
		sp.addView(liveSpeed);
		liveUnit = YoldaKit.one(ctx, speedUnit(ctx), 16, true, t.muted);
		YoldaKit.shrinkable(liveUnit); // dar telefonda "GPS bekleniy…" diye kesiliyordu
		LinearLayout.LayoutParams ul = new LinearLayout.LayoutParams(-2, -2);
		ul.leftMargin = dp(6);
		ul.bottomMargin = dp(8);
		sp.addView(liveUnit, ul);
		info.addView(sp);
		LinearLayout.LayoutParams il = new LinearLayout.LayoutParams(0, -2, 1f);
		il.rightMargin = dp(12); // "GPS bekleniyor…" dar telefonda levhaya değiyordu
		nr.addView(info, il);
		int lim = YoldaRadar.limit;
		TextView sign = YoldaKit.one(ctx, (lim > 0) ? String.valueOf(lim) : "–", 30, true, 0xFF111111);
		sign.setGravity(Gravity.CENTER);
		GradientDrawable sd = new GradientDrawable();
		sd.setShape(GradientDrawable.OVAL);
		sd.setColor(0xFFFFFFFF);
		sd.setStroke(dp(9), 0xFFE53935);
		sign.setBackground(sd);
		sign.setContentDescription("Hız sınırı");
		nr.addView(sign, new LinearLayout.LayoutParams(dp(92), dp(92)));
		liveSign = sign;
		now.addView(nr);
		liveLimit = YoldaKit.text(ctx, limLine(), 14, false, t.muted);
		liveLimit.setMinLines(2); // önde radar satırı gelip gidince ekran kaymasın
		YoldaKit.add(now, liveLimit, 10);
		left.addView(now);

		// Dene: gerçek uyarının aynısı (kırmızı kart, bip, sesli uyarı, sol kenar)
		LinearLayout tests = YoldaKit.section(ctx, "Dene");
		YoldaKit.add(tests, YoldaKit.grid(ctx, 8,
				YoldaKit.pill(ctx, "Uyarıyı dene", YoldaKit.Kind.GHOST, R.drawable.yi_volume, v -> YoldaRadar.testAlert(ctx, false)),
				YoldaKit.pill(ctx, "Acil uyarı", YoldaKit.Kind.DANGER, R.drawable.yi_radar, v -> YoldaRadar.testAlert(ctx, true))), 8);
		YoldaKit.add(left, tests, 16);

		// Uyarılar
		LinearLayout al = YoldaKit.section(ctx, "Uyarılar");
		boolean voice = YoldaRadar.voice(ctx);
		boolean over = YoldaRadar.overspeedWarn(ctx);
		String rs = YoldaRouteRadars.status;
		YoldaKit.add(al, YoldaKit.list(ctx,
				YoldaKit.switchRow(ctx, "Radar ve sürüş yardımcıları", on ? "Açık · aşağıdakiler tek tek kapatılabilir"
						: "Hepsi kapalı · konum izlenmiyor", on, () -> {
					if (!on && !YoldaRadar.hasPermission(ctx)) askPermission(a);
					YoldaRadar.setEnabled(ctx, !on);
					YoldaStyle.toast(ctx, on ? "Radar uyarıları kapatıldı" : "Radar uyarıları açıldı");
					render();
				}),
				feature(ctx, "cams", "Radar uyarısı", "Radara 1000 / 500 / 150 m kala bip ve uyarı"),
				YoldaKit.switchRow(ctx, "Sesli uyarı", voice ? "“500 metre sonra radar, hız sınırı 70”" : "Yalnız bip ve yazı", voice, () -> {
					YoldaRadar.setVoice(ctx, !voice);
					render();
				}),
				YoldaKit.switchRow(ctx, "Hız aşımı uyarısı", over ? "Sınırın %10'u aşılınca çift bip, levha yanıp söner" : "Kapalı", over, () -> {
					YoldaRadar.setOverspeedWarn(ctx, !over);
					render();
				}),
				feature(ctx, "official", "Rotadaki resmi radarlar",
						"Hedef girince İçişleri Bakanlığı'ndan · " + ((rs != null) ? rs : "hedef yok: OpenStreetMap radarları")),
				feature(ctx, YoldaWeatherWatch.FEATURE, "Hava uyarıları", "Yağmur, kar, sis, buzlanma ve düzelme söylenir")), 8);
		YoldaKit.add(left, al, 16);

		// Yol yardımcıları
		LinearLayout hl = YoldaKit.section(ctx, "Yol yardımcıları");
		List<View> help = new ArrayList<>();
		help.add(feature(ctx, "avg", "Ortalama hız koridoru", YoldaRadar.avg.isActive()
				? ("Koridordasın · ortalaman " + Math.max(0, YoldaRadar.avg.average()) + " km/s · " + meters(YoldaRadar.avg.meters()))
				: "Denetim noktasından geçince ortalamanı gösterir"));
		help.add(feature(ctx, "zones", "Okul ve hastane bölgesi", "Yaklaşınca uyarır (okullar hafta içi 07:00-18:30)"));
		for (char k : YoldaHazards.KINDS.toCharArray()) help.add(feature(ctx, YoldaHazards.feature(k), YoldaHazards.label(k), YoldaHazards.hint(k)));
		help.add(feature(ctx, "stops", "Yol üstü mola yerleri", "Önündeki akaryakıt ve dinlenme tesisleri"));
		help.add(feature(ctx, "fatigue", "Mola hatırlatıcısı", "2 saat ara vermeden sürünce · şu an "
				+ YoldaDriveCore.duration(YoldaRadar.fatigue.drivingMs())));
		help.add(feature(ctx, "bg", "Arka planda da çalış", "Haritaya geçince, telefon kilitliyken de sesli uyarır"
				+ (YoldaDriveService.running ? " · çalışıyor" : "")));
		YoldaKit.add(hl, YoldaKit.list(ctx, help), 8);
		right.addView(hl);

		// Önündeki mola yerleri
		if (on && YoldaRadar.feature(ctx, "stops")) {
			List<YoldaDriveCore.Stop> st = YoldaRadar.stops;
			LinearLayout ss = YoldaKit.section(ctx, st.isEmpty() ? "Önünde mola yeri yok (30 km)" : "Önündeki mola yerleri");
			if (!st.isEmpty()) {
				List<View> rows = new ArrayList<>();
				for (YoldaDriveCore.Stop s : st) rows.add(stopRow(ctx, a, s));
				YoldaKit.add(ss, YoldaKit.list(ctx, rows), 8);
			}
			YoldaKit.add(right, ss, 16);
		}

		// Yakındaki radarlar
		List<Ahead> near = Double.isNaN(YoldaRadar.lat) ? java.util.Collections.emptyList()
				: YoldaRadarCore.nearby(YoldaRadar.lat, YoldaRadar.lon, YoldaRadar.cams(), 30_000, 20);
		LinearLayout ns = YoldaKit.section(ctx, near.isEmpty() ? "Yakında radar yok (30 km)" : "Yakındaki radarlar");
		if (!near.isEmpty()) {
			List<View> rows = new ArrayList<>();
			for (Ahead n : near) rows.add(camRow(ctx, n));
			YoldaKit.add(ns, YoldaKit.list(ctx, rows), 8);
		}
		YoldaKit.add(ns, YoldaKit.grid(ctx, 8,
				YoldaKit.pill(ctx, "Buraya radar ekle", YoldaKit.Kind.GHOST, R.drawable.yi_add, v -> {
					if (YoldaRadar.addHere(ctx)) YoldaStyle.toast(ctx, "Radar eklendi; buradan geçerken uyaracak");
					else YoldaStyle.toast(ctx, "Konum henüz bilinmiyor");
					render();
				}),
				YoldaKit.pill(ctx, "Listeyi güncelle", YoldaKit.Kind.GHOST, R.drawable.yi_refresh, v -> {
					YoldaStyle.toast(ctx, "Radar listesi güncelleniyor…");
					YoldaRadar.update(ctx, r -> {
						YoldaStyle.toast(ctx, r);
						render();
					});
				})), 10);
		YoldaKit.add(right, ns, 16);

		// Uyarı geçmişi
		List<YoldaAlertLog.Entry> hist = YoldaAlertLog.all(ctx);
		LinearLayout hs = YoldaKit.section(ctx, hist.isEmpty() ? "Uyarı geçmişi boş" : ("Son uyarılar (" + hist.size() + ")"));
		int showN = histAll ? Math.min(100, hist.size()) : Math.min(8, hist.size());
		for (int i = 0; i < showN; i++) YoldaKit.add(hs, alertRow(ctx, t, hist.get(i)), (i == 0) ? 8 : 0);
		if (!hist.isEmpty()) {
			List<View> btn = new ArrayList<>();
			if (hist.size() > 8) btn.add(YoldaKit.pill(ctx, histAll ? "Daha az göster" : "Tümünü göster", YoldaKit.Kind.GHOST, 0, v -> {
				histAll = !histAll;
				render();
			}));
			boolean sure = System.currentTimeMillis() - histClearAt < 4000;
			btn.add(YoldaKit.pill(ctx, sure ? "Emin misin? Tekrar dokun" : "Geçmişi temizle", YoldaKit.Kind.DANGER, 0, v -> {
				if (System.currentTimeMillis() - histClearAt < 4000) {
					histClearAt = 0;
					YoldaAlertLog.clear(ctx);
					YoldaStyle.toast(ctx, "Uyarı geçmişi temizlendi");
				} else {
					histClearAt = System.currentTimeMillis();
				}
				render();
			}));
			YoldaKit.add(hs, YoldaKit.grid(ctx, 8, btn.toArray(new View[0])), 4);
		}
		YoldaKit.add(col, hs, 16);

		long up = YoldaRadar.updatedAt(ctx);
		String src = "Türkiye'de " + YoldaRadar.cams().size() + " radar · kaynak: OpenStreetMap katkıcıları"
				+ ((up > 0) ? (" · güncelleme " + new java.text.SimpleDateFormat("d MMM", new Locale("tr")).format(new java.util.Date(up)))
				: " · uygulamayla gelen liste")
				+ ". Radar yerleri eksik ya da eski olabilir; her zaman trafik işaretlerine uy.";
		YoldaKit.add(col, YoldaKit.text(ctx, src, 12, false, t.muted), 18);
	}

	private void askPermission(MainActivityDelegate a) {
		a.getAppActivity().checkPermissions(android.Manifest.permission.ACCESS_COARSE_LOCATION,
				android.Manifest.permission.ACCESS_FINE_LOCATION).onCompletion((r, err) -> {
			YoldaRadar.permissionChanged(a.getContext());
			if (isAdded()) render();
		});
	}

	private View camRow(Context ctx, Ahead n) {
		LinearLayout row = new LinearLayout(ctx);
		row.setOrientation(LinearLayout.HORIZONTAL);
		row.setGravity(Gravity.CENTER_VERTICAL);
		row.setMinimumHeight(dp(56));
		row.setPadding(0, dp(8), 0, dp(8));
		TextView d = text(ctx, meters(n.meters()), 16, true, t.ink);
		d.setMinWidth(dp(72));
		row.addView(d);
		String what = n.cam().label() + ((n.cam().limit() > 0) ? (" · sınır " + n.cam().limit()) : "");
		TextView w = text(ctx, what, 15, false, t.ink);
		w.setSingleLine(true);
		w.setEllipsize(TextUtils.TruncateAt.END);
		row.addView(w, new LinearLayout.LayoutParams(0, -2, 1f));
		if (n.cam().kind() == 'u') {
			row.addView(button(ctx, "Sil", v -> {
				YoldaRadar.removeUser(ctx, n.cam().id());
				render();
			}), new LinearLayout.LayoutParams(-2, dp(42)));
		}
		row.setContentDescription(what + ", " + meters(n.meters()) + ". Haritada göstermek için dokun");
		row.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			NavFragment.openPlace(getActivityDelegate(), n.cam().lat(), n.cam().lon(), what);
		});
		return row;
	}


	private boolean histAll;
	private long histClearAt;

	private TextView histPill(Context ctx, String s) {
		TextView b = YoldaKit.whole(new TextView(ctx));
		b.setText(s);
		b.setTextSize(16);
		b.setTypeface(Typeface.DEFAULT_BOLD);
		b.setTextColor(t.ink);
		b.setGravity(Gravity.CENTER);
		b.setBackground(YoldaStyle.glass(ctx, t, 999));
		b.setClickable(true);
		b.setContentDescription(s);
		return b;
	}

	/** Uyarı geçmişi satırı: saat · tür, metin; yer biliniyorsa dokununca haritada açılır. Yolculuklar da kullanır. */
	static View alertRow(Context ctx, YoldaStyle.Theme t, YoldaAlertLog.Entry e) {
		float d = ctx.getResources().getDisplayMetrics().density;
		LinearLayout row = new LinearLayout(ctx);
		row.setOrientation(LinearLayout.VERTICAL);
		row.setBackground(YoldaStyle.glass(ctx, t, 16));
		row.setPadding((int) (16 * d), (int) (10 * d), (int) (16 * d), (int) (10 * d));
		row.setMinimumHeight((int) (56 * d));
		row.setGravity(Gravity.CENTER_VERTICAL);
		Locale tr = new Locale("tr");
		boolean today = android.text.format.DateUtils.isToday(e.at());
		String when = new java.text.SimpleDateFormat(today ? "HH:mm" : "d MMM HH:mm", tr).format(new java.util.Date(e.at()));
		TextView top = YoldaKit.whole(new TextView(ctx));
		top.setText(when + " · " + e.kindLabel() + (e.hasPlace() ? "  ›" : ""));
		top.setTextSize(13);
		top.setTextColor(t.muted);
		row.addView(top);
		TextView tx = YoldaKit.whole(new TextView(ctx));
		tx.setText(e.text());
		tx.setTextSize(16);
		tx.setTypeface(Typeface.DEFAULT_BOLD);
		tx.setTextColor(t.ink);
		tx.setMaxLines(2);
		tx.setEllipsize(TextUtils.TruncateAt.END);
		row.addView(tx);
		row.setContentDescription(when + ", " + e.kindLabel() + ": " + e.text());
		if (e.hasPlace()) {
			row.setClickable(true);
			row.setOnClickListener(v -> {
				YoldaStyle.haptic(v);
				NavFragment.openPlace(me.aap.fermata.ui.activity.MainActivityDelegate.get(v.getContext()), e.lat(), e.lon(), e.kindLabel() + " · " + when);
			});
		}
		if (me.aap.fermata.ui.view.YoldaPane.wanted(ctx)) { // ortak camda satırlar ince çizgiyle ayrılır
			me.aap.fermata.ui.view.YoldaPane.kind(row, me.aap.fermata.ui.view.YoldaPane.CARD);
			return row;
		}
		LinearLayout wrap = new LinearLayout(ctx);
		wrap.setPadding(0, 0, 0, (int) (8 * d));
		wrap.addView(row, new LinearLayout.LayoutParams(-1, -2));
		return wrap;
	}

	private View feature(Context ctx, String key, String label, String sub) {
		boolean f = YoldaRadar.feature(ctx, key);
		return YoldaKit.switchRow(ctx, label, f ? sub : "Kapalı", f, () -> {
			YoldaRadar.setFeature(ctx, key, !f);
			YoldaStyle.toast(ctx, label + (f ? " kapatıldı" : " açıldı"));
			render();
		});
	}

	private View stopRow(Context ctx, MainActivityDelegate a, YoldaDriveCore.Stop s) {
		LinearLayout row = new LinearLayout(ctx);
		row.setOrientation(LinearLayout.HORIZONTAL);
		row.setGravity(Gravity.CENTER_VERTICAL);
		row.setMinimumHeight(dp(56));
		row.setPadding(0, dp(8), 0, dp(8));
		TextView d = text(ctx, meters(s.meters()), 16, true, t.ink);
		d.setMinWidth(dp(72));
		row.addView(d);
		String name = s.place().name().isEmpty() ? s.place().label() : (s.place().name() + " · " + s.place().label());
		TextView w = text(ctx, name, 15, false, t.ink);
		w.setSingleLine(true);
		w.setEllipsize(TextUtils.TruncateAt.END);
		row.addView(w, new LinearLayout.LayoutParams(0, -2, 1f));
		boolean on = YoldaGuide.active() && !YoldaGuide.following(); // yol tarifi sürerken yolculuk silinmesin: durak olur
		row.addView(button(ctx, on ? "Uğra" : "Git", v -> {
			if (YoldaGuide.active() && !YoldaGuide.following()) {
				YoldaGuide.addStop(ctx, s.place().name().isEmpty() ? s.place().label() : s.place().name(), s.place().lat(), s.place().lon());
				a.showFragment(me.aap.fermata.R.id.yolda_nav_fragment);
			} else NavFragment.voiceGo(a, null, String.format(Locale.ROOT, "%.6f,%.6f", s.place().lat(), s.place().lon()));
		}), new LinearLayout.LayoutParams(-2, dp(48)));
		row.setContentDescription(name + ", " + meters(s.meters()) + " ileride");
		return row;
	}

	public static String meters(int m) {
		return (m >= 1000) ? String.format(new Locale("tr"), "%.1f km", m / 1000f) : (m + " m");
	}

	private View toggle(Context ctx, String label, String sub, boolean on, View.OnClickListener click) {
		LinearLayout row = new LinearLayout(ctx);
		row.setOrientation(LinearLayout.HORIZONTAL);
		row.setGravity(Gravity.CENTER_VERTICAL);
		row.setBackground(YoldaStyle.glass(ctx, t, 18));
		row.setPadding(dp(16), dp(12), dp(14), dp(12));
		LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
		lp.topMargin = dp(10);
		row.setLayoutParams(lp);
		LinearLayout tx = new LinearLayout(ctx);
		tx.setOrientation(LinearLayout.VERTICAL);
		tx.addView(text(ctx, label, 17, true, t.ink));
		TextView s = text(ctx, sub, 13, false, t.muted);
		s.setMaxLines(2);
		tx.addView(s);
		row.addView(tx, new LinearLayout.LayoutParams(0, -2, 1f));
		row.addView(YoldaStyle.toggleSwitch(ctx, on, t.accent), new LinearLayout.LayoutParams(dp(56), dp(32)));
		row.setContentDescription(label + ": " + (on ? "açık" : "kapalı"));
		row.setClickable(true);
		row.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			click.onClick(v);
		});
		return row;
	}

	private TextView button(Context ctx, String label, View.OnClickListener click) {
		TextView b = text(ctx, label, 15, true, t.ink);
		YoldaKit.whole(b).setGravity(Gravity.CENTER);
		b.setSingleLine(true);
		b.setEllipsize(TextUtils.TruncateAt.END);
		b.setBackground(YoldaStyle.glass(ctx, t, 999));
		b.setPadding(dp(14), 0, dp(14), 0);
		b.setClickable(true);
		b.setOnClickListener(click);
		b.setContentDescription(label);
		return b;
	}

	private TextView text(Context ctx, String s, float size, boolean bold, int color) {
		TextView v = YoldaKit.whole(new TextView(ctx));
		v.setText(s);
		v.setTextSize(size);
		v.setTextColor(color);
		if (bold) v.setTypeface(Typeface.DEFAULT_BOLD);
		return v;
	}

	private int dp(int v) {
		return Math.round(v * me.aap.fermata.ui.view.YoldaKit.density(this));
	}
}
