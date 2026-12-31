package me.aap.fermata.ui.view;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import me.aap.fermata.R;
import me.aap.fermata.ui.activity.MainActivityDelegate;

/**
 * Temalar sayfası (kullanıcı isteği 27 Ara: "tema ekranını da düzenleyelim"): açılır pencere değil, ötekiler gibi bir
 * sayfa ({@link me.aap.fermata.ui.fragment.ThemeFragment}). Solda şu anki görünümün örneği, sağda dört bölüm: Görünüm,
 * Renk, Hız ve Hava. Seçim hemen uygulanır; sayfanın kendisi de seçilen görünüme geçer.
 */
public final class YoldaThemePicker extends FrameLayout {
	public static final int LOOK = 0, COLOR = 1, SPEED = 2, SKY = 3;
	private static final String[] TABS = {"Görünüm", "Renk", "Hız", "Hava"};
	/** Tema değişince sayfa yeniden kurulur: açık bölüm, gündüz / gece seçimi ve kaydırma yeri korunur. */
	private static int tab = LOOK, keptY;
	private static long keptAt;
	private static Boolean nightPick;
	private LinearLayout col;
	private int drawnW, optW;

	public static void show(MainActivityDelegate a) {
		a.showFragment(R.id.yolda_theme_fragment);
	}

	/** Bölümü açar (sayfa açıksa yerinde değişir). */
	public static void show(MainActivityDelegate a, int which) {
		tab = which;
		show(a);
		if (find(a.findViewById(R.id.main_activity)) instanceof YoldaThemePicker p) p.render();
	}

	/** Sayfa açıksa bir önceki ekrana döner. */
	public static boolean hide(MainActivityDelegate a) {
		if (a.getActiveFragmentId() != R.id.yolda_theme_fragment) return false;
		a.yoldaBack();
		return true;
	}

	private static View find(View v) {
		if ((v == null) || ((v instanceof YoldaThemePicker) && v.isShown())) return v;
		if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) {
			View f = find(g.getChildAt(i));
			if (f != null) return f;
		}
		return null;
	}

	public YoldaThemePicker(Context ctx) {
		super(ctx);
		if (android.os.SystemClock.elapsedRealtime() - keptAt < 6000) setTag(R.id.yolda_scroll, keptY);
		addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
			if ((r - l > 0) && (Math.abs(r - l - drawnW) > dp(8))) post(this::render); // sütun sayısı sayfanın gerçek eninden
		});
		render();
	}

	@Override
	protected void onDetachedFromWindow() {
		super.onDetachedFromWindow();
		keptY = (getTag(R.id.yolda_scroll) instanceof Integer y) ? y : 0;
		keptAt = android.os.SystemClock.elapsedRealtime();
	}

	/** Seçim yapıldı. Görünüm değiştiyse sayfa zaten yeniden kurulur; o zaman burada ikinci kez çizilmez. */
	private void done() {
		YoldaStyle.haptic(this);
		post(() -> {
			if (isAttachedToWindow()) render();
		});
	}

	public void render() {
		Context ctx = getContext();
		float d = getResources().getDisplayMetrics().density;
		drawnW = getWidth();
		int w = (drawnW > 0) ? Math.round(drawnW / d) : (YoldaStyle.widthDp(ctx) - (YoldaStyle.v5Wanted(ctx) ? 170 : 0));
		int in = w - 2 * YoldaStyle.side(ctx);
		boolean two = in >= 560;
		optW = two ? Math.round(in * 0.60f) - 14 : in;
		removeAllViews();
		LinearLayout page = YoldaKit.page(this, ctx);
		page.addView(YoldaKit.header(ctx, "Temalar", "Seçtiğin hemen uygulanır"));
		LinearLayout[] cs = YoldaKit.columns(page, 0.40f, 0.60f);
		preview(ctx, cs[0], two);
		col = cs[1];
		LinearLayout seg = YoldaKit.segmented(ctx, TABS, tab, i -> {
			tab = i;
			render();
		});
		for (int i = 0; i < seg.getChildCount(); i++) if (seg.getChildAt(i) instanceof TextView tv) { // dar telefonda "Görünüm" kesiliyordu
			tv.setPadding(dp(3), 0, dp(3), 0);
			YoldaKit.shrinkable(tv);
			androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(tv, 11, 15, 1, android.util.TypedValue.COMPLEX_UNIT_SP);
		}
		YoldaKit.add(col, seg, 0);
		switch (tab) {
			case COLOR -> colors(ctx);
			case SPEED -> gauges(ctx);
			case SKY -> sky(ctx);
			default -> look(ctx);
		}
	}

	/** Şu anki görünümün örneği: hız göstergesi, çalan kartı ve düğmeler gerçek parçalarla. */
	private void preview(Context ctx, LinearLayout to, boolean wide) {
		boolean metal = YoldaMetal.on(ctx);
		String look = lookName(YoldaGlass.style(ctx));
		String tone = metal ? YoldaMetal.tone(ctx).name() : YoldaStyle.THEMES[YoldaStyle.index(ctx)].name;
		LinearLayout box = YoldaKit.card(ctx, 16, 22);
		YoldaPane.kind(box, YoldaPane.HERO);
		LinearLayout top = YoldaKit.hbox(ctx);
		View g = gaugeSample(ctx, YoldaMetal.gauge(ctx));
		LinearLayout.LayoutParams gp = new LinearLayout.LayoutParams(dp(118), dp(104)); // daha küçüğünde "km/s" çerçeveye biniyordu
		gp.rightMargin = dp(14);
		top.addView(g, gp);
		LinearLayout tx = YoldaKit.vbox(ctx);
		tx.addView(YoldaKit.one(ctx, "Şu an", 14, false, 0xCCFFFFFF));
		TextView n = YoldaKit.text(ctx, look, 22, true, 0xFFFFFFFF);
		n.setMaxLines(2);
		tx.addView(n);
		TextView s = YoldaKit.text(ctx, tone + (YoldaGlass.CLASSIC.equals(YoldaGlass.style(ctx)) ? "" : (" · " + nameOf(YoldaWorld.KINDS, YoldaWorld.kind(ctx)))), 15, false, 0xE6FFFFFF);
		s.setMaxLines(2);
		tx.addView(s);
		top.addView(tx, new LinearLayout.LayoutParams(0, -2, 1f));
		box.addView(top);
		if (wide) {
			LinearLayout song = YoldaKit.hbox(ctx);
			song.setPadding(dp(10), dp(10), dp(10), dp(10));
			song.setBackground(YoldaStyle.glass(ctx, YoldaStyle.current(ctx), 18));
			song.setClipToPadding(false); // düğmenin altındaki ışık düz çizgiyle kesilmesin
			song.setClipChildren(false);
			LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(dp(44), dp(44));
			ip.rightMargin = dp(12);
			song.addView(YoldaKit.iconTile(ctx, R.drawable.yi_music, YoldaGlass.primary(ctx, YoldaKit.accent(ctx)) | 0xFF000000, 44), ip);
			LinearLayout st = YoldaKit.vbox(ctx);
			st.addView(YoldaKit.one(ctx, "Şarkı adı", 16, true, 0xFFFFFFFF));
			st.addView(YoldaKit.one(ctx, "Sanatçı", 14, false, 0xCCFFFFFF));
			song.addView(st, new LinearLayout.LayoutParams(0, -2, 1f));
			View play = YoldaKit.round(ctx, R.drawable.yi_play, "", YoldaKit.Kind.PRIMARY, 48, null);
			play.setClickable(false);
			play.setFocusable(false);
			play.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
			song.addView(play);
			LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
			sp.topMargin = dp(14);
			box.addView(song, sp);
		}
		YoldaKit.add(to, box);
	}

	private static String nameOf(String[][] all, String key) {
		for (String[] a : all) if (a[0].equals(key)) return a[1];
		return "";
	}

	private static final String[][] LOOKS = {{YoldaGlass.CLASSIC, "Klasik", "koyu, sade kartlar"}, {YoldaGlass.LIQUID, "Liquid", "ışıklı, renkli cam"},
			{YoldaGlass.LENS, "Mercekli Liquid", "kenarı ışığı büker"}, {YoldaGlass.METAL, "Liquid Metal", "sesle dalgalanan metal"}};

	private static String lookName(String style) {
		return nameOf(LOOKS, style);
	}

	// ---- bölümler ----

	/** Bölüm kutusu: başlık, seçenekler, altında kısa açıklama. */
	private LinearLayout box(Context ctx, String title) {
		LinearLayout b = YoldaKit.card(ctx, 16, 22);
		b.addView(YoldaKit.text(ctx, title, 17, true, 0xFFFFFFFF));
		YoldaKit.add(col, b);
		return b;
	}

	private void put(LinearLayout b, View v) {
		LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
		lp.topMargin = dp(10);
		b.addView(v, lp);
	}

	private void note(Context ctx, LinearLayout b, String s) {
		put(b, YoldaKit.text(ctx, s, 14, false, 0xCCFFFFFF));
	}

	/** Eşit kutulardan ızgara; son satır boşlukla dolar. */
	private void cells(Context ctx, LinearLayout b, java.util.List<View> all, int per, int hDp) {
		for (int i = 0; i < all.size(); i += per) {
			LinearLayout r = new LinearLayout(ctx);
			for (int k = 0; k < per; k++) {
				LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(0, dp(hDp), 1f);
				if (k > 0) l.leftMargin = dp(10);
				r.addView((i + k < all.size()) ? all.get(i + k) : new View(ctx), l);
			}
			put(b, r);
		}
	}

	/** Eşit genişlikte seçenek satırı; sığmazsa üçerli satırlar. */
	private void segs(Context ctx, LinearLayout b, String[][] all, String sel, String what, java.util.function.Consumer<String> pick) {
		java.util.List<View> l = new java.util.ArrayList<>();
		for (String[] a : all) {
			boolean on = a[0].equals(sel);
			TextView v = seg(ctx, a[1], on, () -> {
				pick.accept(a[0]);
				done();
			});
			v.setContentDescription(what + ": " + a[1] + (on ? " (seçili)" : ""));
			l.add(v);
		}
		cells(ctx, b, l, Math.min(all.length, 3), 48);
	}

	private void look(Context ctx) {
		String glass = YoldaGlass.style(ctx);
		boolean metal = YoldaMetal.on(ctx);
		LinearLayout b = box(ctx, "Cam görünümü");
		java.util.List<View> l = new java.util.ArrayList<>();
		for (String[] k : LOOKS) l.add(glassOption(ctx, k[1], k[2], k[0], k[0].equals(glass)));
		boolean four = optW >= 640;
		cells(ctx, b, l, four ? 4 : 2, 118);
		if (YoldaGlass.LENS.equals(glass) && !YoldaLens.supported())
			note(ctx, b, "Işığın bükülmesi Android 13 ister; bu telefonda saydam kart ve kalın kenar görünür.");
		if (metal) {
			String kind = YoldaMetal.kind(ctx);
			LinearLayout m = box(ctx, "Metalin camı");
			segs(ctx, m, YoldaMetal.KINDS, kind, "Metalin camı", k -> YoldaMetal.setKind(ctx, k));
			note(ctx, m, YoldaMetal.FLAT.equals(kind) ? "Kartlar dolu metal; dalgalar kartların arasından görünür."
					: !YoldaMetal.LENS.equals(kind) ? "Dalgalar kartların arkasından yumuşak geçer."
					: YoldaLens.supported() ? "Dalgalar kartların kenarında bükülür."
					: "Işığın bükülmesi Android 13 ister; bu telefonda saydam kart ve kalın kenar görünür.");
		}
		if (YoldaGlass.CLASSIC.equals(glass)) return;
		LinearLayout w = box(ctx, "Arka plan");
		segs(ctx, w, YoldaWorld.KINDS, YoldaWorld.kind(ctx), "Arka plan", k -> {
			YoldaWorld.setKind(ctx, k);
			YoldaStyle.invalidateBackdrop();
		});
		note(ctx, w, YoldaWorld.WAVES.equals(YoldaWorld.kind(ctx)) ? "Camın arkasında ışıklı dalgalar ağır ağır akar; rengi temadan ya da çalan kapaktan gelir."
				: YoldaWorld.on(ctx) ? "Camın arkasında gün batımı ve yol. Resim durur, üstünde dalgalar akar."
				: metal ? "Camın arkasında metal ışık." : "Camın arkasında temanın ışığı.");
		if (YoldaWorld.on(ctx)) {
			LinearLayout p = box(ctx, "Manzaranın önündeki perde");
			segs(ctx, p, YoldaWorld.VEILS, String.valueOf(YoldaWorld.veil(ctx)), "Manzaranın önündeki perde", k -> {
				YoldaWorld.setVeil(ctx, Integer.parseInt(k));
				YoldaStyle.invalidateBackdrop();
			});
			note(ctx, p, "Manzaranın kendi renginde saydam katman: arka plan sakinleşir, yazılar ve düğmeler öne çıkar.");
		}
		if (!YoldaWorld.backed(ctx)) return;
		LinearLayout v = box(ctx, "Dalgalar");
		segs(ctx, v, YoldaMetal.WAVES, YoldaMetal.waves(ctx), "Dalgalar", k -> YoldaMetal.setWaves(ctx, k));
		note(ctx, v, "Çalan sese göre kabarır. Radar uyarısında ve tam ekran görüntüde durur.");
	}

	private void colors(Context ctx) {
		if (YoldaMetal.on(ctx)) {
			LinearLayout b = box(ctx, "Metal tonu");
			java.util.List<View> l = new java.util.ArrayList<>();
			for (int i = 0; i < YoldaMetal.TONES.length; i++) l.add(tone(ctx, i, i == YoldaMetal.toneIndex(ctx)));
			cells(ctx, b, l, (optW >= 520) ? 4 : 2, 64);
			note(ctx, b, "Liquid Metal'de bütün kartlar bu tonda. Renkli temalar öteki cam görünümlerinde.");
			return;
		}
		boolean auto = YoldaStyle.isAuto(ctx);
		LinearLayout b = box(ctx, "Tema rengi");
		put(b, YoldaKit.segmented(ctx, new String[]{"Tek tema", "Gündüz ve gece"}, auto ? 1 : 0, i -> {
			YoldaStyle.setAuto(ctx, i == 1);
			nightPick = null;
			done();
		}));
		if (!auto) themes(ctx, b, YoldaStyle.index(ctx), i -> YoldaStyle.setTheme(ctx, i));
		else {
			boolean isNight = YoldaStyle.isNight(ctx), night = (nightPick != null) ? nightPick : isNight;
			note(ctx, b, "Telefonda gün doğumu ve batımına, araçta farlara göre değişir. Şu an " + (isNight ? "gece" : "gündüz") + ".");
			put(b, YoldaKit.segmented(ctx, new String[]{"☀ Gündüz teması", "🌙 Gece teması"}, night ? 1 : 0, i -> {
				nightPick = i == 1;
				render();
			}));
			themes(ctx, b, night ? YoldaStyle.nightTheme(ctx) : YoldaStyle.dayTheme(ctx), i -> {
				nightPick = night;
				if (night) YoldaStyle.setNightTheme(ctx, i);
				else YoldaStyle.setDayTheme(ctx, i);
			});
		}
		cardColors(ctx);
	}

	private void themes(Context ctx, LinearLayout b, int sel, java.util.function.IntConsumer pick) {
		java.util.List<View> l = new java.util.ArrayList<>();
		for (int i = 0; i < YoldaStyle.THEMES.length; i++) {
			int k = i;
			l.add(swatch(ctx, YoldaStyle.THEMES[i], i == sel, () -> {
				pick.accept(k);
				done();
			}));
		}
		cells(ctx, b, l, (optW >= 640) ? 4 : (optW >= 380) ? 3 : 2, 76);
	}

	private void sky(Context ctx) {
		String fx = YoldaSky.mode;
		LinearLayout b = box(ctx, "Hava efekti");
		segs(ctx, b, YoldaSky.MODES, fx, "Hava efekti", k -> {
			YoldaSky.setMode(ctx, k);
			YoldaStyle.invalidateBackdrop();
		});
		note(ctx, b, "auto".equals(fx) ? ("Havaya göre: şu an " + YoldaSky.label(YoldaSky.current()) + ". Araçta sahne sabit durur.")
				: ("off".equals(fx) ? "Kapalı: yalnız tema ışıltısı." : ("season".equals(fx) ? ("Mevsime göre: şu an " + YoldaSky.label(YoldaSky.current()) + ".")
				: (YoldaSky.modeLabel(fx) + ": hava ne olursa olsun her zaman; gece güneş yerine yıldızlı gök."))));
		if (YoldaMetal.on(ctx)) note(ctx, b, "Liquid Metal'de manzarada ve dalgalar kapalıyken görünür.");
	}

	/** Hız göstergesinin biçimi: her seçenek kendisi, 72 km/s ve 82 sınırıyla. */
	private void gauges(Context ctx) {
		LinearLayout b = box(ctx, "Hız göstergesi");
		String sel = YoldaMetal.gauge(ctx);
		java.util.List<View> l = new java.util.ArrayList<>();
		for (String[] k : YoldaMetal.GAUGES) {
			boolean on = k[0].equals(sel);
			LinearLayout v = YoldaKit.vbox(ctx);
			v.setGravity(Gravity.CENTER);
			v.setPadding(dp(8), dp(8), dp(8), dp(8));
			GradientDrawable g = new GradientDrawable();
			g.setCornerRadius(dp(18));
			g.setColor(0x1AFFFFFF);
			g.setStroke(dp(on ? 3 : 1), on ? 0xFFFFFFFF : 0x33FFFFFF);
			v.setBackground(g);
			v.setClickable(true);
			v.setContentDescription("Hız göstergesi: " + k[1] + (on ? " (seçili)" : ""));
			v.setOnClickListener(x -> {
				YoldaMetal.setGauge(ctx, k[0]);
				done();
			});
			v.addView(gaugeSample(ctx, k[0]), new LinearLayout.LayoutParams(dp(128), 0, 1f));
			TextView nm = YoldaKit.one(ctx, k[1], 15, true, 0xFFFFFFFF);
			nm.setGravity(Gravity.CENTER);
			nm.setPadding(0, dp(4), 0, 0);
			v.addView(nm, new LinearLayout.LayoutParams(-1, -2));
			l.add(checked(ctx, v, on));
		}
		cells(ctx, b, l, (optW >= 480) ? 3 : 2, 128);
		note(ctx, b, "Işık hızınla ilerler, tam sınırda tabelaya değer; sınırı aşınca kırmızıya döner. Bütün görünümlerde geçerli.");
	}

	private View gaugeSample(Context ctx, String kind) {
		if (!YoldaMetal.PLAIN.equals(kind)) return new YoldaGauge(ctx, kind, 24).preview(72, 82);
		LinearLayout pl = YoldaKit.hbox(ctx);
		pl.setGravity(Gravity.CENTER);
		pl.addView(text(ctx, "72", 32, true, 0xFFFFFFFF));
		TextView s = text(ctx, "82", 16, true, 0xFF15131A);
		s.setGravity(Gravity.CENTER);
		GradientDrawable sg = new GradientDrawable();
		sg.setShape(GradientDrawable.OVAL);
		sg.setColor(0xFFFFFFFF);
		sg.setStroke(dp(4), 0xFFE53935);
		s.setBackground(sg);
		LinearLayout.LayoutParams sl = new LinearLayout.LayoutParams(dp(42), dp(42));
		sl.leftMargin = dp(12);
		pl.addView(s, sl);
		return pl;
	}

	/** Kart renkleri: temaya göre, renk skalası (kartlar sırayla renk değiştirir) ya da tek renk. */
	private void cardColors(Context ctx) {
		LinearLayout b = box(ctx, "Kart renkleri");
		String mode = YoldaCardColors.mode(ctx), kind = YoldaCardColors.kind(mode);
		segs(ctx, b, new String[][]{{YoldaCardColors.THEME, "Temaya göre"}, {YoldaCardColors.SCALE, "Renk skalası"}, {YoldaCardColors.SINGLE, "Tek renk"}},
				kind, "Kart renkleri", k -> YoldaCardColors.set(ctx, YoldaCardColors.THEME.equals(k) ? k : (k + ":0")));
		java.util.List<View> l = new java.util.ArrayList<>();
		if (YoldaCardColors.SCALE.equals(kind)) {
			int sel = YoldaCardColors.index(mode, YoldaCardColors.SCALES.length);
			for (int i = 0; i < YoldaCardColors.SCALES.length; i++) {
				Object[] s = YoldaCardColors.SCALES[i];
				l.add(chip(ctx, (String) s[0], new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, (int[]) s[1]), i == sel,
						YoldaCardColors.SCALE + ":" + i));
			}
		} else if (YoldaCardColors.SINGLE.equals(kind)) {
			int sel = YoldaCardColors.index(mode, YoldaCardColors.SINGLES.length);
			for (int i = 0; i < YoldaCardColors.SINGLES.length; i++) {
				Object[] s = YoldaCardColors.SINGLES[i];
				l.add(chip(ctx, (String) s[0], new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{(int) s[1], (int) s[2]}), i == sel,
						YoldaCardColors.SINGLE + ":" + i));
			}
		}
		if (!l.isEmpty()) cells(ctx, b, l, (optW >= 520) ? 4 : (optW >= 380) ? 3 : 2, 52);
		note(ctx, b, YoldaCardColors.SCALE.equals(kind) ? "Kartlar sırayla skalanın bir ucundan öteki ucuna renk değiştirir."
				: YoldaCardColors.SINGLE.equals(kind) ? "Bütün kartlar aynı renk; kartın kendi seçtiğin rengi korunur." : "Kartlar türüne ve temaya göre renklenir.");
	}

	// ---- seçenek kutuları ----

	/** Seçili kutunun sağ üstünde beyaz yuvarlak içinde ✓ (adın önündeki ✓ adı alt satıra itiyordu). */
	private FrameLayout checked(Context ctx, View v, boolean on) {
		FrameLayout f = new FrameLayout(ctx);
		f.addView(v, new LayoutParams(-1, -1));
		if (!on) return f;
		android.widget.ImageView c = new android.widget.ImageView(ctx);
		c.setImageResource(R.drawable.yi_check);
		c.setImageTintList(android.content.res.ColorStateList.valueOf(0xFF15131A));
		c.setPadding(dp(4), dp(4), dp(4), dp(4));
		GradientDrawable g = new GradientDrawable();
		g.setShape(GradientDrawable.OVAL);
		g.setColor(0xFFFFFFFF);
		c.setBackground(g);
		c.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
		LayoutParams lp = new LayoutParams(dp(24), dp(24), Gravity.TOP | Gravity.END);
		lp.topMargin = lp.rightMargin = dp(8);
		f.addView(c, lp);
		return f;
	}

	private View tone(Context ctx, int i, boolean on) {
		YoldaMetal.Tone t = YoldaMetal.TONES[i];
		TextView b = text(ctx, t.name(), 16, true, t.ink());
		b.setGravity(Gravity.CENTER);
		GradientDrawable g = toneFill(t, 16);
		if (on) g.setStroke(dp(3), 0xFFFFFFFF);
		b.setBackground(g);
		b.setClickable(true);
		b.setContentDescription("Metal tonu: " + t.name() + (on ? " (seçili)" : ""));
		b.setOnClickListener(v -> {
			YoldaMetal.setTone(ctx, i);
			done();
		});
		return checked(ctx, b, on);
	}

	private View chip(Context ctx, String name, GradientDrawable g, boolean on, String value) {
		g.setCornerRadius(dp(14));
		if (on) g.setStroke(dp(3), 0xFFFFFFFF);
		TextView b = text(ctx, name, 14, true, 0xFFFFFFFF);
		b.setShadowLayer(dp(3), 0, dp(1), 0x99000000);
		b.setGravity(Gravity.CENTER);
		YoldaKit.shrinkable(b);
		b.setPadding(dp(8), 0, dp(8), 0);
		b.setAutoSizeTextTypeUniformWithConfiguration(10, 14, 1, android.util.TypedValue.COMPLEX_UNIT_SP);
		b.setBackground(g);
		b.setClickable(true);
		b.setContentDescription("Kart rengi: " + name + (on ? " (seçili)" : ""));
		b.setOnClickListener(v -> {
			YoldaCardColors.set(ctx, value);
			done();
		});
		return b;
	}

	/** Mercekli görünümün kıvrımlı zemini, seçenek kutusunun köşesinde kırpılmış. */
	private android.graphics.drawable.Drawable lensPreview(YoldaStyle.Theme t) {
		return picture(YoldaLens.preview(t, 240, 112));
	}

	private android.graphics.drawable.Drawable picture(android.graphics.Bitmap b) {
		return new android.graphics.drawable.Drawable() {
			private final android.graphics.Paint p = new android.graphics.Paint(3); // yumuşak kenar + süzgeç

			@Override
			protected void onBoundsChange(android.graphics.Rect r) {
				android.graphics.BitmapShader s = new android.graphics.BitmapShader(b, android.graphics.Shader.TileMode.CLAMP,
						android.graphics.Shader.TileMode.CLAMP);
				android.graphics.Matrix m = new android.graphics.Matrix();
				m.setScale(r.width() / 240f, r.height() / 112f);
				s.setLocalMatrix(m);
				p.setShader(s);
			}

			@Override
			public void draw(android.graphics.Canvas c) {
				c.drawRoundRect(new android.graphics.RectF(getBounds()), dp(18), dp(18), p);
			}

			@Override
			public void setAlpha(int a) {
			}

			@Override
			public void setColorFilter(android.graphics.ColorFilter f) {
			}

			@Override
			public int getOpacity() {
				return android.graphics.PixelFormat.TRANSLUCENT;
			}
		};
	}

	/** Cam görünümü seçeneği: temanın ışıkları üstünde küçük bir kart ve düğmeyle önizleme. */
	private View glassOption(Context ctx, String name, String hint, String style, boolean sel) {
		boolean liquid = !YoldaGlass.CLASSIC.equals(style), lens = YoldaGlass.LENS.equals(style), metal = YoldaGlass.METAL.equals(style);
		// her seçenek kendi rengiyle: metalde seçili ton, ötekilerde seçili tema
		YoldaStyle.Theme t = metal ? YoldaMetal.theme(ctx) : YoldaStyle.THEMES[YoldaStyle.index(ctx)];
		FrameLayout f = new FrameLayout(ctx);
		GradientDrawable base = new GradientDrawable();
		base.setColor(t.base | 0xFF000000);
		base.setCornerRadius(dp(18));
		float k = liquid ? 0.95f : 0.45f;
		GradientDrawable glow = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
				new int[]{YoldaStyle.alpha(YoldaGlass.light(t.blobs[0]), k), YoldaStyle.alpha(t.base, 0f),
						YoldaStyle.alpha(YoldaGlass.light(t.blobs[2]), k)});
		glow.setCornerRadius(dp(18));
		GradientDrawable edge = new GradientDrawable();
		edge.setCornerRadius(dp(18));
		edge.setColor(0);
		edge.setStroke(dp(sel ? 3 : 1), sel ? 0xFFFFFFFF : 0x33FFFFFF);
		f.setBackground(new LayerDrawable(new android.graphics.drawable.Drawable[]{
				metal ? picture(YoldaLens.previewMetal(YoldaMetal.tone(ctx), t, 240, 112)) : lens ? lensPreview(t) : base,
				(lens || metal) ? new GradientDrawable() : glow, edge}));
		f.setClickable(true);
		f.setContentDescription("Cam görünümü: " + name + (sel ? " (seçili)" : ""));
		f.setOnClickListener(v -> {
			if (YoldaGlass.style(ctx).equals(style)) return;
			YoldaGlass.setStyle(ctx, style);
			done();
		});
		LinearLayout card = new LinearLayout(ctx);
		card.setGravity(Gravity.CENTER_VERTICAL);
		card.setPadding(dp(8), 0, dp(8), 0);
		card.setBackground(YoldaGlass.sample(ctx, t, 14, false, liquid));
		View icon = new View(ctx);
		icon.setBackground(YoldaGlass.sample(ctx, t, 8, false, liquid));
		card.addView(icon, new LinearLayout.LayoutParams(dp(24), dp(24)));
		card.addView(new View(ctx), new LinearLayout.LayoutParams(0, 1, 1f));
		View go = new View(ctx);
		go.setBackground(metal ? toneFill(YoldaMetal.tone(ctx), 999) : YoldaGlass.sample(ctx, t, 999, true, liquid));
		if (metal) icon.setBackground(YoldaMetalArt.sample(YoldaMetal.tone(ctx)));
		card.addView(go, new LinearLayout.LayoutParams(dp(44), dp(22)));
		FrameLayout.LayoutParams cl = new FrameLayout.LayoutParams(-1, dp(40), Gravity.TOP);
		cl.leftMargin = cl.topMargin = dp(12);
		cl.rightMargin = dp(sel ? 40 : 12);
		f.addView(card, cl);
		LinearLayout tx = new LinearLayout(ctx);
		tx.setOrientation(LinearLayout.VERTICAL);
		TextView n = YoldaKit.one(ctx, name, 16, true, 0xFFFFFFFF);
		YoldaKit.shrinkable(n);
		n.setShadowLayer(dp(3), 0, dp(1), 0x80000000);
		tx.addView(n, new LinearLayout.LayoutParams(-1, -2));
		TextView h = YoldaKit.one(ctx, hint, 12, false, 0xE6FFFFFF);
		YoldaKit.shrinkable(h);
		h.setShadowLayer(dp(3), 0, dp(1), 0x80000000);
		tx.addView(h, new LinearLayout.LayoutParams(-1, -2));
		FrameLayout.LayoutParams tl = new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM);
		tl.leftMargin = tl.rightMargin = dp(12);
		tl.bottomMargin = dp(8);
		f.addView(tx, tl);
		return checked(ctx, f, sel);
	}

	private GradientDrawable toneFill(YoldaMetal.Tone t, int radiusDp) {
		GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{t.hi(), t.m(), t.lo()});
		g.setCornerRadius(dp(radiusDp));
		return g;
	}

	private View swatch(Context ctx, YoldaStyle.Theme t, boolean sel, Runnable click) {
		FrameLayout f = new FrameLayout(ctx);
		GradientDrawable base = new GradientDrawable();
		base.setColor(t.base);
		base.setCornerRadius(dp(18));
		GradientDrawable glow = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
				new int[]{YoldaStyle.alpha(t.blobs[0], 0.95f), YoldaStyle.alpha(t.blobs[1], 0.75f),
						YoldaStyle.alpha(t.blobs[2], 0.55f), YoldaStyle.alpha(t.base, 0f)});
		glow.setCornerRadius(dp(18));
		GradientDrawable edge = new GradientDrawable();
		edge.setCornerRadius(dp(18));
		edge.setColor(0);
		edge.setStroke(dp(sel ? 3 : 1), sel ? 0xFFFFFFFF : 0x33FFFFFF);
		f.setBackground(new LayerDrawable(new android.graphics.drawable.Drawable[]{base, glow, edge}));
		f.setClickable(true);
		f.setOnClickListener(v -> click.run());
		f.setContentDescription("Tema: " + t.name + (sel ? " (seçili)" : ""));
		TextView n = YoldaKit.one(ctx, t.name, 15, true, 0xFFFFFFFF);
		YoldaKit.shrinkable(n);
		n.setShadowLayer(dp(3), 0, dp(1), 0x80000000);
		LayoutParams nl = new LayoutParams(-1, -2, Gravity.BOTTOM | Gravity.START);
		nl.leftMargin = nl.rightMargin = dp(12);
		nl.bottomMargin = dp(9);
		f.addView(n, nl);
		View dot = new View(ctx); // vurgu rengi
		GradientDrawable dd = new GradientDrawable();
		dd.setShape(GradientDrawable.OVAL);
		dd.setColor(t.accent);
		dot.setBackground(dd);
		LayoutParams dl = new LayoutParams(dp(14), dp(14), Gravity.TOP | Gravity.START);
		dl.leftMargin = dl.topMargin = dp(12);
		f.addView(dot, dl);
		return checked(ctx, f, sel);
	}

	private TextView seg(Context ctx, String label, boolean on, Runnable click) {
		TextView b = text(ctx, label, 15, true, on ? YoldaGlass.primaryInk(ctx, 0xFF111111) : 0xFFFFFFFF);
		b.setGravity(Gravity.CENTER);
		// dar telefonda "Havaya göre" iki satıra bölünüp kesiliyor, "Yıldızlı gece" kenara yapışıyordu: tek satır, sığana dek küçülür
		YoldaKit.shrinkable(b); // setSingleLine olmaz: Android otomatik boyutu o durumda çalıştırmıyor ("Havaya g…")
		b.setPadding(dp(8), 0, dp(8), 0);
		b.setAutoSizeTextTypeUniformWithConfiguration(10, 15, 1, android.util.TypedValue.COMPLEX_UNIT_SP);
		GradientDrawable g = new GradientDrawable();
		g.setCornerRadius(dp(999));
		g.setColor(on ? YoldaGlass.primary(ctx, 0xFFFFFFFF) : 0x22FFFFFF);
		YoldaGlass.paint(b, g);
		b.setClickable(true);
		b.setOnClickListener(v -> click.run());
		return b;
	}

	private static TextView text(Context ctx, String s, float size, boolean bold, int color) {
		TextView v = YoldaKit.whole(new TextView(ctx));
		v.setText(s);
		v.setTextSize(size);
		v.setTextColor(color);
		if (bold) v.setTypeface(Typeface.DEFAULT_BOLD);
		return v;
	}

	private int dp(int v) {
		return Math.round(v * getResources().getDisplayMetrics().density);
	}
}
