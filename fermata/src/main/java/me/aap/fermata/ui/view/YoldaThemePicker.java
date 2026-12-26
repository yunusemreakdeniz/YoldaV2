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
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;

import me.aap.fermata.R;
import me.aap.fermata.ui.activity.MainActivityDelegate;

/**
 * Tema seçimi: renk örnekleriyle bütün temalar. Üstte kip: "Tek tema" ya da "Gündüz / gece otomatik"
 * (otomatikte gündüz ve gece için ayrı tema seçilir; telefonda gün batımına, araçta farlara göre değişir).
 * Seçim hemen uygulanır (bütün ekranlar tema dinleyicisiyle yenilenir).
 */
public final class YoldaThemePicker extends FrameLayout {
	private static final int TAG_KEY = 0x7f0b5e31;
	private final LinearLayout col;

	public static void show(MainActivityDelegate a) {
		View host = a.findViewById(R.id.main_activity);
		if (!(host instanceof ConstraintLayout cl) || (find(cl) != null)) return;
		YoldaThemePicker v = new YoldaThemePicker(cl.getContext());
		v.setTag(TAG_KEY, Boolean.TRUE);
		ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(0, 0);
		lp.startToStart = lp.endToEnd = lp.topToTop = lp.bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID;
		v.setElevation(v.dp(45));
		cl.addView(v, lp);
		v.setAlpha(0f);
		v.animate().alpha(1f).setDuration(180).start();
	}

	/** Açıksa kapatır (geri tuşu). */
	public static boolean hide(MainActivityDelegate a) {
		View host = a.findViewById(R.id.main_activity);
		if (!(host instanceof ViewGroup g)) return false;
		YoldaThemePicker v = find(g);
		if (v == null) return false;
		v.close();
		return true;
	}

	@Nullable
	private static YoldaThemePicker find(ViewGroup g) {
		for (int i = 0; i < g.getChildCount(); i++)
			if ((g.getChildAt(i) instanceof YoldaThemePicker v) && (v.getTag(TAG_KEY) != null)) return v;
		return null;
	}

	private YoldaThemePicker(Context ctx) {
		super(ctx);
		setClickable(true);
		setBackgroundColor(0xE6000000);
		setOnClickListener(v -> close());
		LinearLayout panel = new LinearLayout(ctx);
		panel.setOrientation(LinearLayout.VERTICAL);
		panel.setClickable(true);
		panel.setPadding(dp(20), dp(16), dp(20), dp(16));
		GradientDrawable bg = new GradientDrawable();
		bg.setColor(YoldaMetal.on(ctx) ? (0xF2000000 | (YoldaStyle.current(ctx).base & 0x00FFFFFF)) : 0xF2141821);
		bg.setCornerRadius(dp(28));
		bg.setStroke(dp(1), 0x33FFFFFF);
		YoldaGlass.paint(panel, bg);
		LayoutParams plp = new LayoutParams(Math.min(dp(720), Math.round(getResources().getDisplayMetrics().widthPixels * 0.94f)),
				-1, Gravity.CENTER);
		plp.topMargin = plp.bottomMargin = dp(24);
		addView(panel, plp);

		LinearLayout head = new LinearLayout(ctx);
		head.setGravity(Gravity.CENTER_VERTICAL);
		TextView title = text(ctx, "Temalar", 22, true, 0xFFFFFFFF);
		head.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));
		TextView x = text(ctx, "✕", 20, true, 0xFFFFFFFF);
		x.setGravity(Gravity.CENTER);
		x.setContentDescription("Kapat");
		x.setOnClickListener(v -> close());
		head.addView(x, new LinearLayout.LayoutParams(dp(48), dp(48)));
		panel.addView(head);

		ScrollView sv = new ScrollView(ctx);
		col = new LinearLayout(ctx);
		col.setOrientation(LinearLayout.VERTICAL);
		sv.addView(col);
		panel.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1f));
		render();
	}

	private void render() {
		Context ctx = getContext();
		col.removeAllViews();
		boolean auto = YoldaStyle.isAuto(ctx);

		// Kip: tek tema / gündüz-gece otomatik
		LinearLayout mode = new LinearLayout(ctx);
		mode.setPadding(0, dp(8), 0, dp(4));
		mode.addView(seg(ctx, "Tek tema", !auto, () -> {
			YoldaStyle.setAuto(ctx, false);
			render();
		}), new LinearLayout.LayoutParams(0, dp(48), 1f));
		LinearLayout.LayoutParams ml = new LinearLayout.LayoutParams(0, dp(48), 1f);
		ml.leftMargin = dp(10);
		mode.addView(seg(ctx, "☀ / 🌙 Otomatik", auto, () -> {
			YoldaStyle.setAuto(ctx, true);
			render();
		}), ml);
		boolean metal = YoldaMetal.on(ctx);
		if (!metal) col.addView(mode); // metalde renk tondan gelir

		// Cam görünümü: temadan ayrı seçim, bütün temalarda geçerli (tasarım onayı 24 Ara)
		String glass = YoldaGlass.style(ctx);
		col.addView(section(ctx, "Cam görünümü"));
		boolean one = getResources().getDisplayMetrics().widthPixels > dp(760); // dördü yan yana; dar ekranda ikişer
		String[][] looks = {{YoldaGlass.CLASSIC, "Klasik", "koyu, sade kartlar"}, {YoldaGlass.LIQUID, "Liquid", "ışıklı, renkli cam"},
				{YoldaGlass.LENS, "Mercekli Liquid", "kenarında ışığı büken cam"},
				{YoldaGlass.METAL, "Liquid Metal", "metal ışık, sesle dalgalanır"}};
		LinearLayout gr = null;
		for (int i = 0; i < looks.length; i++) {
			if ((i == 0) || (!one && (i == 2))) {
				gr = new LinearLayout(ctx);
				gr.setPadding(0, dp(8), 0, dp(2));
				col.addView(gr);
			}
			LinearLayout.LayoutParams gl = new LinearLayout.LayoutParams(0, dp(112), 1f);
			if (gr.getChildCount() > 0) gl.leftMargin = dp(10);
			gr.addView(glassOption(ctx, looks[i][1], looks[i][2], looks[i][0], looks[i][0].equals(glass)), gl);
		}
		if (!YoldaGlass.CLASSIC.equals(glass)) {
			col.addView(section(ctx, "Arka plan"));
			segRow(ctx, YoldaWorld.KINDS, YoldaWorld.kind(ctx), "Arka plan", k -> {
				YoldaWorld.setKind(ctx, k);
				YoldaStyle.invalidateBackdrop();
			});
			col.addView(note(ctx, YoldaWorld.WAVES.equals(YoldaWorld.kind(ctx)) ? "Camın arkasında ipek gibi akan dalgalar. Rengi temadan ya da çalan kapaktan gelir, sesle kabarır; radar uyarısında durur."
					: YoldaWorld.on(ctx) ? "Camın arkasında yol, gökyüzü ve ışık izleri. Rengi temadan ya da çalan kapaktan gelir, müzikle parlar, hızınla akar; radar uyarısında durur."
					: metal ? "Camın arkasında metal ışık." : "Camın arkasında temanın ışığı."));
		}
		if (metal) metalOptions(ctx);
		else col.addView(note(ctx, (YoldaGlass.LENS.equals(glass) && !YoldaLens.supported())
				? "Bütün temalarda geçerli. Işığın bükülmesi Android 13 ister; bu telefonda saydam kart ve kalın kenar görünür."
				: "Bütün temalarda geçerli; rengi seçtiğin temadan alır."));
		if (!metal && YoldaWorld.backed(ctx)) waves(ctx);

		gauges(ctx);

		// Hava efekti: Otomatik (havaya göre), Kapalı ya da her zaman seçilen efekt
		col.addView(section(ctx, "Hava efekti"));
		String fx = YoldaSky.mode;
		LinearLayout fr = null;
		for (int i = 0; i < YoldaSky.MODES.length; i++) {
			if (i % 3 == 0) {
				fr = new LinearLayout(ctx);
				fr.setPadding(0, dp(4), 0, dp(4));
				col.addView(fr);
			}
			String m = YoldaSky.MODES[i][0];
			LinearLayout.LayoutParams fl = new LinearLayout.LayoutParams(0, dp(48), 1f);
			if (i % 3 != 0) fl.leftMargin = dp(8);
			fr.addView(seg(ctx, YoldaSky.MODES[i][1], m.equals(fx), () -> {
				YoldaSky.setMode(ctx, m);
				YoldaStyle.invalidateBackdrop();
				render();
			}), fl);
		}
		col.addView(note(ctx, "auto".equals(fx) ? ("Havaya göre: şu an " + YoldaSky.label(YoldaSky.current())
				+ ". Araçta ve animasyonlar kapalıyken sahne sabit durur.")
				: ("off".equals(fx) ? "Kapalı: yalnız tema ışıltısı." : ("season".equals(fx) ? ("Mevsime göre: şu an " + YoldaSky.label(YoldaSky.current()) + ".")
						: (YoldaSky.modeLabel(fx) + ": hava ne olursa olsun her zaman; gece güneş yerine yıldızlı gök.")))));

		if (metal) {
			col.addView(note(ctx, "Hava efekti Liquid Metal'de canlı sahnede ve dalgalar kapalıyken görünür. Renk temaları öteki cam görünümlerinde seçilir."));
			return;
		}
		cardColors(ctx);

		if (!auto) {
			col.addView(note(ctx, "Seçtiğin tema her zaman kullanılır."));
			grid(ctx, YoldaStyle.index(ctx), i -> YoldaStyle.setTheme(ctx, i));
		} else {
			boolean night = YoldaStyle.isNight(ctx);
			col.addView(note(ctx, "Gündüz ve gece için ayrı tema seç. Telefonda gün doğumu / batımına göre, araçta "
					+ "farlara göre kendiliğinden değişir. Şu an: " + (night ? "🌙 gece" : "☀ gündüz") + "."));
			col.addView(section(ctx, "☀ Gündüz teması"));
			grid(ctx, YoldaStyle.dayTheme(ctx), i -> YoldaStyle.setDayTheme(ctx, i));
			col.addView(section(ctx, "🌙 Gece teması"));
			grid(ctx, YoldaStyle.nightTheme(ctx), i -> YoldaStyle.setNightTheme(ctx, i));
		}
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
			YoldaStyle.haptic(this);
			render();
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
		FrameLayout.LayoutParams cl = new FrameLayout.LayoutParams(-1, dp(42), Gravity.TOP);
		cl.leftMargin = cl.rightMargin = cl.topMargin = dp(12);
		f.addView(card, cl);
		LinearLayout tx = new LinearLayout(ctx);
		tx.setOrientation(LinearLayout.VERTICAL);
		TextView n = text(ctx, (sel ? "✓ " : "") + name, 16, true, 0xFFFFFFFF);
		n.setShadowLayer(dp(3), 0, dp(1), 0x80000000);
		tx.addView(n);
		TextView h = text(ctx, hint, 12, false, 0xE6FFFFFF);
		h.setSingleLine(true);
		h.setEllipsize(android.text.TextUtils.TruncateAt.END);
		h.setShadowLayer(dp(3), 0, dp(1), 0x80000000);
		tx.addView(h);
		FrameLayout.LayoutParams tl = new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM);
		tl.leftMargin = tl.rightMargin = dp(12);
		tl.bottomMargin = dp(8);
		f.addView(tx, tl);
		return f;
	}

	private GradientDrawable toneFill(YoldaMetal.Tone t, int radiusDp) {
		GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{t.hi(), t.m(), t.lo()});
		g.setCornerRadius(dp(radiusDp));
		return g;
	}

	/** Liquid Metal'in seçenekleri: ton, cam, dalgalar. */
	private void metalOptions(Context ctx) {
		col.addView(section(ctx, "Metal tonu"));
		int sel = YoldaMetal.toneIndex(ctx), per = (getResources().getDisplayMetrics().widthPixels > dp(560)) ? 4 : 2;
		LinearLayout row = null;
		for (int i = 0; i < YoldaMetal.TONES.length; i++) {
			if (i % per == 0) {
				row = new LinearLayout(ctx);
				row.setPadding(0, dp(4), 0, dp(4));
				col.addView(row);
			}
			YoldaMetal.Tone t = YoldaMetal.TONES[i];
			boolean on = i == sel;
			TextView b = text(ctx, (on ? "✓ " : "") + t.name(), 16, true, t.ink());
			b.setGravity(Gravity.CENTER);
			GradientDrawable g = toneFill(t, 16);
			if (on) g.setStroke(dp(3), 0xFFFFFFFF);
			b.setBackground(g);
			b.setClickable(true);
			b.setContentDescription("Metal tonu: " + t.name() + (on ? " (seçili)" : ""));
			int idx = i;
			b.setOnClickListener(v -> {
				YoldaMetal.setTone(ctx, idx);
				YoldaStyle.haptic(this);
				render();
			});
			LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(0, dp(60), 1f);
			if (i % per != 0) l.leftMargin = dp(8);
			row.addView(b, l);
		}
		col.addView(section(ctx, "Metalin camı"));
		String kind = YoldaMetal.kind(ctx);
		segRow(ctx, YoldaMetal.KINDS, kind, "Metalin camı", k -> YoldaMetal.setKind(ctx, k));
		col.addView(note(ctx, YoldaMetal.FLAT.equals(kind) ? "Kartlar dolu metal; dalgalar kartların arasından görünür."
				: !YoldaMetal.LENS.equals(kind) ? "Dalgalar kartların arkasından yumuşak geçer."
				: YoldaLens.supported() ? "Dalgalar kartların kenarında bükülür."
				: "Işığın bükülmesi Android 13 ister; bu telefonda saydam kart ve kalın kenar görünür."));
		if (YoldaWorld.backed(ctx)) waves(ctx);
	}

	/** Sese göre kabaran dalgalar: Liquid Metal'de ve canlı sahnede. */
	private void waves(Context ctx) {
		col.addView(section(ctx, "Dalgalar"));
		segRow(ctx, YoldaMetal.WAVES, YoldaMetal.waves(ctx), "Dalgalar", w -> YoldaMetal.setWaves(ctx, w));
		col.addView(note(ctx, "Çalan sese göre kabarır. Radar uyarısında ve tam ekran görüntüde durur."));
	}

	/** Eşit genişlikte seçenek satırı. */
	private void segRow(Context ctx, String[][] all, String sel, String what, java.util.function.Consumer<String> pick) {
		LinearLayout r = new LinearLayout(ctx);
		r.setPadding(0, dp(8), 0, dp(2));
		for (int i = 0; i < all.length; i++) {
			String k = all[i][0];
			boolean on = k.equals(sel);
			TextView b = seg(ctx, all[i][1], on, () -> {
				pick.accept(k);
				YoldaStyle.haptic(this);
				render();
			});
			b.setContentDescription(what + ": " + all[i][1] + (on ? " (seçili)" : ""));
			LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(0, dp(48), 1f);
			if (i > 0) l.leftMargin = dp(8);
			r.addView(b, l);
		}
		col.addView(r);
	}

	/** Hız göstergesinin biçimi: her seçenek kendisi, 72 km/s ve 82 sınırıyla. */
	private void gauges(Context ctx) {
		col.addView(section(ctx, "Hız göstergesi"));
		String sel = YoldaMetal.gauge(ctx);
		int sw = getResources().getDisplayMetrics().widthPixels, per = (sw > dp(760)) ? 5 : (sw > dp(560)) ? 3 : 2;
		LinearLayout row = null;
		int n = YoldaMetal.GAUGES.length;
		for (int i = 0; i < (n + per - 1) / per * per; i++) {
			if (i % per == 0) {
				row = new LinearLayout(ctx);
				row.setPadding(0, dp(8), 0, dp(2));
				col.addView(row);
			}
			LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(0, dp(124), 1f);
			if (i % per != 0) l.leftMargin = dp(8);
			if (i >= n) {
				row.addView(new View(ctx), l);
				continue;
			}
			String k = YoldaMetal.GAUGES[i][0], name = YoldaMetal.GAUGES[i][1];
			boolean on = k.equals(sel);
			LinearLayout b = new LinearLayout(ctx);
			b.setOrientation(LinearLayout.VERTICAL);
			b.setGravity(Gravity.CENTER);
			b.setPadding(dp(8), dp(8), dp(8), dp(6));
			GradientDrawable g = new GradientDrawable();
			g.setCornerRadius(dp(18));
			g.setColor(0x1AFFFFFF);
			g.setStroke(dp(on ? 3 : 1), on ? 0xFFFFFFFF : 0x33FFFFFF);
			b.setBackground(g);
			b.setClickable(true);
			b.setContentDescription("Hız göstergesi: " + name + (on ? " (seçili)" : ""));
			b.setOnClickListener(v -> {
				YoldaMetal.setGauge(ctx, k);
				YoldaStyle.haptic(this);
				render();
			});
			if (YoldaMetal.PLAIN.equals(k)) {
				LinearLayout pl = new LinearLayout(ctx);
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
				b.addView(pl, new LinearLayout.LayoutParams(-1, 0, 1f));
			} else b.addView(new YoldaGauge(ctx, k, 24).preview(72, 82), new LinearLayout.LayoutParams(dp(136), 0, 1f));
			TextView nm = text(ctx, (on ? "✓ " : "") + name, 15, true, 0xFFFFFFFF);
			nm.setGravity(Gravity.CENTER);
			nm.setPadding(0, dp(4), 0, 0);
			b.addView(nm, new LinearLayout.LayoutParams(-1, -2));
			row.addView(b, l);
		}
		col.addView(note(ctx, "Işık hızınla ilerler, tam sınırda tabelaya değer; sınırı aşınca kırmızıya döner. Bütün görünümlerde geçerli."));
	}

	/** Kart renkleri: temaya göre, renk skalası (kartlar sırayla renk değiştirir) ya da tek renk. */
	private void cardColors(Context ctx) {
		col.addView(section(ctx, "Kart renkleri"));
		String mode = YoldaCardColors.mode(ctx);
		String kind = YoldaCardColors.kind(mode);
		LinearLayout r = new LinearLayout(ctx);
		r.setPadding(0, dp(4), 0, dp(4));
		String[][] kinds = {{YoldaCardColors.THEME, "Temaya göre"}, {YoldaCardColors.SCALE, "Renk skalası"},
				{YoldaCardColors.SINGLE, "Tek renk"}};
		for (int i = 0; i < kinds.length; i++) {
			String k = kinds[i][0];
			LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(0, dp(48), 1f);
			if (i > 0) l.leftMargin = dp(8);
			r.addView(seg(ctx, kinds[i][1], k.equals(kind), () -> {
				YoldaCardColors.set(ctx, YoldaCardColors.THEME.equals(k) ? k : (k + ":0"));
				render();
			}), l);
		}
		col.addView(r);
		if (YoldaCardColors.SCALE.equals(kind)) {
			int sel = YoldaCardColors.index(mode, YoldaCardColors.SCALES.length);
			chips(ctx, YoldaCardColors.SCALES.length, sel, i -> {
				int[] st = (int[]) YoldaCardColors.SCALES[i][1];
				GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, st);
				return new Object[]{g, YoldaCardColors.SCALES[i][0]};
			}, i -> YoldaCardColors.set(ctx, YoldaCardColors.SCALE + ":" + i));
			col.addView(note(ctx, "Kartlar sırayla skalanın bir ucundan öteki ucuna renk değiştirir; her temada geçerli."));
		} else if (YoldaCardColors.SINGLE.equals(kind)) {
			int sel = YoldaCardColors.index(mode, YoldaCardColors.SINGLES.length);
			chips(ctx, YoldaCardColors.SINGLES.length, sel, i -> {
				Object[] c = YoldaCardColors.SINGLES[i];
				GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{(int) c[1], (int) c[2]});
				return new Object[]{g, c[0]};
			}, i -> YoldaCardColors.set(ctx, YoldaCardColors.SINGLE + ":" + i));
			col.addView(note(ctx, "Bütün kartlar aynı renk; kartın kendi seçtiğin rengi korunur."));
		} else {
			col.addView(note(ctx, "Kartlar türüne ve temaya göre renklenir."));
		}
	}

	/** Renk örnekleri (satırda 3-4): dokununca seçilir. */
	private void chips(Context ctx, int count, int sel, java.util.function.IntFunction<Object[]> look,
										 java.util.function.IntConsumer pick) {
		int per = (getResources().getDisplayMetrics().widthPixels > dp(560)) ? 4 : 3;
		LinearLayout row = null;
		for (int i = 0; i < count; i++) {
			if (i % per == 0) {
				row = new LinearLayout(ctx);
				row.setPadding(0, dp(4), 0, dp(4));
				col.addView(row);
			}
			Object[] lk = look.apply(i);
			GradientDrawable g = (GradientDrawable) lk[0];
			g.setCornerRadius(dp(14));
			if (i == sel) g.setStroke(dp(3), 0xFFFFFFFF);
			TextView b = text(ctx, (i == sel ? "✓ " : "") + lk[1], 14, true, 0xFFFFFFFF);
			b.setShadowLayer(dp(3), 0, dp(1), 0x99000000);
			b.setGravity(Gravity.CENTER);
			b.setBackground(g);
			b.setClickable(true);
			b.setContentDescription("Kart rengi: " + lk[1] + ((i == sel) ? " (seçili)" : ""));
			int idx = i;
			b.setOnClickListener(v -> {
				pick.accept(idx);
				YoldaStyle.haptic(this);
				render();
			});
			LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(0, dp(52), 1f);
			if (i % per != 0) l.leftMargin = dp(8);
			row.addView(b, l);
		}
		if ((row != null) && (count % per != 0)) {
			for (int k = count % per; k < per; k++) {
				LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(0, dp(52), 1f);
				l.leftMargin = dp(8);
				row.addView(new View(ctx), l);
			}
		}
	}

	/** Tema örnekleri ızgarası (satırda 2-4). */
	private void grid(Context ctx, int selected, java.util.function.IntConsumer pick) {
		int w = getResources().getDisplayMetrics().widthPixels;
		int per = (w > dp(900)) ? 4 : (w > dp(560)) ? 3 : 2;
		LinearLayout row = null;
		YoldaStyle.Theme[] all = YoldaStyle.THEMES;
		for (int i = 0; i < all.length; i++) {
			if (i % per == 0) {
				row = new LinearLayout(ctx);
				LinearLayout.LayoutParams rl = new LinearLayout.LayoutParams(-1, -2);
				rl.topMargin = dp(10);
				col.addView(row, rl);
			}
			int idx = i;
			LinearLayout.LayoutParams sl = new LinearLayout.LayoutParams(0, dp(96), 1f);
			if (i % per != 0) sl.leftMargin = dp(10);
			row.addView(swatch(ctx, all[i], i == selected, () -> {
				pick.accept(idx);
				YoldaStyle.haptic(this);
				render();
			}), sl);
		}
		// son satırı doldur (örnekler aynı genişlikte kalsın)
		if ((row != null) && (all.length % per != 0)) {
			for (int k = all.length % per; k < per; k++) {
				LinearLayout.LayoutParams sl = new LinearLayout.LayoutParams(0, dp(96), 1f);
				sl.leftMargin = dp(10);
				row.addView(new View(ctx), sl);
			}
		}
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
		TextView n = text(ctx, t.name, 16, true, 0xFFFFFFFF);
		n.setShadowLayer(dp(3), 0, dp(1), 0x80000000);
		FrameLayout.LayoutParams nl = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.START);
		nl.leftMargin = dp(12);
		nl.bottomMargin = dp(10);
		f.addView(n, nl);
		String kind = (t.cards == YoldaStyle.CARDS_NOBLE) ? "sade" : (t.cards == YoldaStyle.CARDS_SOFT) ? "yumuşak" : "canlı";
		TextView k = text(ctx, kind, 11, false, 0xCCFFFFFF);
		FrameLayout.LayoutParams kl = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.START);
		kl.leftMargin = dp(12);
		kl.topMargin = dp(8);
		f.addView(k, kl);
		View dot = new View(ctx); // vurgu rengi
		GradientDrawable dd = new GradientDrawable();
		dd.setShape(GradientDrawable.OVAL);
		dd.setColor(t.accent);
		dot.setBackground(dd);
		FrameLayout.LayoutParams dl = new FrameLayout.LayoutParams(dp(14), dp(14), Gravity.TOP | Gravity.END);
		dl.rightMargin = dl.topMargin = dp(10);
		f.addView(dot, dl);
		if (sel) {
			TextView ck = text(ctx, "✓", 22, true, 0xFFFFFFFF);
			ck.setShadowLayer(dp(3), 0, dp(1), 0x80000000);
			FrameLayout.LayoutParams cl = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.END);
			cl.rightMargin = dp(12);
			cl.bottomMargin = dp(6);
			f.addView(ck, cl);
		}
		return f;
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

	private TextView section(Context ctx, String s) {
		TextView t = text(ctx, s, 17, true, 0xFFFFFFFF);
		t.setPadding(0, dp(16), 0, 0);
		return t;
	}

	private TextView note(Context ctx, String s) {
		TextView t = text(ctx, s, 14, false, 0xCCFFFFFF);
		t.setPadding(0, dp(6), 0, dp(2));
		return t;
	}

	private static TextView text(Context ctx, String s, float size, boolean bold, int color) {
		TextView v = new TextView(ctx);
		v.setText(s);
		v.setTextSize(size);
		v.setTextColor(color);
		if (bold) v.setTypeface(Typeface.DEFAULT_BOLD);
		return v;
	}

	private void close() {
		if (getTag(TAG_KEY) == null) return;
		setTag(TAG_KEY, null);
		animate().alpha(0f).setDuration(160).withEndAction(() -> {
			if (getParent() instanceof ViewGroup g) g.removeView(this);
		}).start();
	}

	private int dp(int v) {
		return Math.round(v * getResources().getDisplayMetrics().density);
	}
}
