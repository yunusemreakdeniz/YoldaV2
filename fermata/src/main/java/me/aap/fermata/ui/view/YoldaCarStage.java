package me.aap.fermata.ui.view;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.RectF;
import android.os.SystemClock;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;

import me.aap.fermata.ui.fragment.YoldaRadar;

/**
 * Tek Cam'ın ortası, bir şey çalmıyorken ("Arabam" açıksa): üstte yolculuğun durumu ve son dinleneni sürdüren kapsül, altta
 * araba. Dururken önden, yola çıkınca arkadan görünür. Yalnız durum değişince çizilir; sürekli hareketi yok (pil).
 */
@SuppressLint("ViewConstructor")
public final class YoldaCarStage extends FrameLayout {
	/** Bu hızın üstünde araba arkasını döner (km/s); kırmızı ışıkta geri dönmesin diye önden görünmesi için uzun durmalı. */
	static final int GO = 8, REST = 3;
	static final long REST_MS = 90_000;

	private final TextView title, sub, name, note;
	private final LinearLayout cap, texts;
	private final View play;
	private final float d;
	private final RectF car = new RectF();
	/** Sayfa her saniye yazıları tazelesin. */
	@Nullable
	private Runnable feed;
	private boolean rear, held;
	private float turn, brake, wantBrake, flash = 1; // turn 0: önden, 1: arkadan
	private long last, restAt, brakeUntil, flashAt;
	private int speed = -1;

	public YoldaCarStage(Context ctx, View play, OnClickListener resume) {
		super(ctx);
		this.play = play;
		d = ctx.getResources().getDisplayMetrics().density;
		setWillNotDraw(false);
		setClipChildren(false);
		texts = YoldaKit.vbox(ctx);
		title = YoldaKit.one(ctx, "Yola hazır", 27, true, 0xFFFFFFFF);
		title.setShadowLayer(9 * d, 0, d, 0xF2000000);
		YoldaKit.shrinkable(title);
		sub = YoldaKit.one(ctx, "", 15, false, 0xFFE9E2DE);
		sub.setShadowLayer(7 * d, 0, d, 0xFF000000);
		YoldaKit.shrinkable(sub);
		texts.addView(title);
		texts.addView(sub);
		addView(texts, new LayoutParams(-2, -2, Gravity.TOP | Gravity.START));
		cap = YoldaKit.hbox(ctx);
		cap.setGravity(Gravity.CENTER_VERTICAL);
		cap.setPadding(px(6), px(5), px(16), px(5));
		android.graphics.drawable.GradientDrawable g = YoldaOne.glass(ctx);
		g.setCornerRadius(px(30));
		YoldaGlass.paint(cap, g);
		cap.addView(play, new LinearLayout.LayoutParams(px(48), px(48)));
		LinearLayout t = YoldaKit.vbox(ctx);
		name = YoldaKit.one(ctx, "", 15, true, 0xFFFFFFFF);
		note = YoldaKit.one(ctx, "Kaldığın yerden", 12, false, 0xFFE0D6D0);
		name.setEllipsize(TextUtils.TruncateAt.END);
		t.addView(name);
		t.addView(note);
		LinearLayout.LayoutParams tl = new LinearLayout.LayoutParams(-2, -2);
		tl.leftMargin = px(10);
		cap.addView(t, tl);
		cap.setOnClickListener(resume);
		cap.setFocusable(true);
		addView(cap, new LayoutParams(-2, -2, Gravity.TOP | Gravity.END));
		addOnLayoutChangeListener((v, l, t2, r, b, ol, ot, or, ob) -> {
			if ((r - l) != (or - ol)) post(this::fit);
		});
	}

	public void setFeed(@Nullable Runnable r) {
		feed = r;
	}

	/** @param song son dinlenen (null: hiç dinlenmemiş, kapsül yok) */
	public void set(String head, String line, @Nullable String song, String state) {
		put(title, head);
		put(sub, line);
		sub.setVisibility(line.isEmpty() ? GONE : VISIBLE);
		int cv = (song == null) ? GONE : VISIBLE;
		if (song != null) {
			put(name, song);
			put(note, state);
			String say = song + ", " + state.toLowerCase(new java.util.Locale("tr"));
			if (!say.contentEquals(String.valueOf(cap.getContentDescription()))) cap.setContentDescription(say);
		}
		if (cap.getVisibility() != cv) {
			cap.setVisibility(cv);
			fit();
		}
	}

	private static void put(TextView v, String s) {
		if (!s.contentEquals(v.getText())) v.setText(s);
	}

	/** Yan yana sığmıyorsa kapsülde yalnız oynat düğmesi kalır. */
	private void fit() {
		int w = getWidth();
		if (w <= 0) return;
		boolean slim = w < px(350);
		View t = (View) name.getParent();
		t.setVisibility(slim ? GONE : VISIBLE);
		cap.setPadding(px(slim ? 5 : 6), px(5), px(slim ? 5 : 16), px(5));
		name.setMaxWidth(Math.round(w * .30f));
		note.setMaxWidth(Math.round(w * .30f));
		int room = (cap.getVisibility() != VISIBLE) ? 0 : slim ? px(66) : (Math.round(w * .30f) + px(86));
		LayoutParams l = (LayoutParams) texts.getLayoutParams();
		title.setMaxWidth(w - room);
		sub.setMaxWidth(w - room);
		texts.setLayoutParams(l);
		invalidate();
	}

	/** Arabanın ekrandaki yeri (açılış arabayı buraya oturtur); henüz yerleşmediyse null. */
	@Nullable
	RectF place(View root) {
		if (!isShown() || (getWidth() <= 0) || rear) return null;
		measureCar(false);
		int[] a = new int[2], b = new int[2];
		getLocationInWindow(a);
		root.getLocationInWindow(b);
		RectF r = new RectF(car);
		r.offset(a[0] - b[0], a[1] - b[1]);
		return r;
	}

	/** Açılıştaki araba yerine oturana dek buradaki çizilmez. */
	void hold(boolean on) {
		if (held == on) return;
		held = on;
		invalidate();
	}

	@Nullable
	static YoldaCarStage find(@Nullable View v) {
		if (v instanceof YoldaCarStage s) return s.isShown() ? s : null;
		if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) {
			YoldaCarStage s = find(g.getChildAt(i));
			if (s != null) return s;
		}
		return null;
	}

	private void measureCar(boolean back) {
		float w = getWidth(), h = getHeight(), top = Math.max(texts.getBottom(), 0);
		int art = back ? YoldaCarArt.BACK : YoldaCarArt.HERO;
		float q = YoldaCarArt.ratio(getContext(), art), room = h - top - 2 * d;
		float cw = back ? Math.min(w * .52f, room * .84f / q) : Math.min(w * .94f, (room + px(8)) / q);
		float bottom = h - (back ? h * .035f : 0);
		if (!back) bottom = Math.min(bottom, top + (room + cw * q) / 2 + px(4)); // alan yüksekse ortada
		car.set((w - cw) / 2, bottom - cw * q, (w + cw) / 2, bottom);
	}

	/** Saniyede bir: hız değiştiyse duruş ve stop ışığı. */
	private final Runnable tick = new Runnable() {
		@Override
		public void run() {
			if (!isAttachedToWindow()) return;
			if (isShown()) look(YoldaRadar.speed, SystemClock.elapsedRealtime());
			if ((feed != null) && (getParent() instanceof View p) && p.isShown()) feed.run(); // gizliyken de: duraklatılan şarkının süresi dolunca araba gelir
			postDelayed(this, 1000);
		}
	};

	private void look(int sp, long now) {
		boolean was = rear;
		float bw = wantBrake;
		if (sp > GO) {
			rear = true;
			restAt = 0;
		} else if (rear && (sp <= REST)) {
			if (restAt == 0) restAt = now;
			else if (now - restAt >= REST_MS) rear = false;
		} else restAt = 0;
		if ((sp >= 0) && (speed >= 0) && (speed - sp >= 4)) brakeUntil = now + 1500;
		speed = sp;
		wantBrake = (rear && ((sp <= REST) || (now < brakeUntil))) ? 1 : 0;
		if ((was != rear) || (bw != wantBrake)) {
			last = SystemClock.uptimeMillis();
			invalidate();
		}
	}

	public boolean isRear() {
		return rear;
	}

	@Override
	protected void onAttachedToWindow() {
		super.onAttachedToWindow();
		removeCallbacks(tick);
		look(YoldaRadar.speed, SystemClock.elapsedRealtime());
		turn = rear ? 1 : 0;
		post(tick);
	}

	@Override
	protected void onDetachedFromWindow() {
		super.onDetachedFromWindow();
		removeCallbacks(tick);
	}

	/** Arabaya dokununca selektör yapar. */
	@SuppressLint("ClickableViewAccessibility")
	@Override
	public boolean onTouchEvent(MotionEvent e) {
		if (e.getActionMasked() == MotionEvent.ACTION_DOWN) return !rear && car.contains(e.getX(), e.getY());
		if (e.getActionMasked() == MotionEvent.ACTION_UP) {
			YoldaStyle.haptic(this);
			flashAt = SystemClock.uptimeMillis();
			invalidate();
		}
		return true;
	}

	@Override
	protected void onDraw(@NonNull Canvas c) {
		super.onDraw(c);
		if (held) return;
		long now = SystemClock.uptimeMillis();
		float dt = Math.min(.1f, (now - last) / 1000f);
		last = now;
		boolean still = YoldaMotion.still();
		turn = step(turn, rear ? 1 : 0, still ? 1 : dt / .55f);
		brake = step(brake, wantBrake, still ? 1 : dt / .22f);
		long f = now - flashAt;
		flash = ((flashAt == 0) || (f > 620)) ? 0 : (((f / 155) % 2) == 0) ? 1 : 0;
		Context ctx = getContext();
		if (turn < 1) {
			measureCar(false);
			float a = 1 - turn, cw = car.width() * (1 - .06f * turn);
			YoldaCarArt.draw(ctx, c, YoldaCarArt.HERO, car.centerX(), car.bottom, cw, a);
			YoldaCarArt.headlights(c, car.centerX(), car.bottom, cw, YoldaCarArt.ratio(ctx, YoldaCarArt.HERO), a * (.72f + .9f * flash));
		}
		if (turn > 0) {
			measureCar(true);
			float cw = car.width() * (1.10f - .10f * turn);
			YoldaCarArt.draw(ctx, c, YoldaCarArt.BACK, car.centerX(), car.bottom, cw, turn);
			YoldaCarArt.taillights(c, car.centerX(), car.bottom, cw, YoldaCarArt.ratio(ctx, YoldaCarArt.BACK), turn * (.62f + .55f * brake));
		}
		if ((turn != (rear ? 1 : 0)) || (brake != wantBrake)) postInvalidateOnAnimation();
		else if ((flashAt != 0) && (f <= 620)) postInvalidateDelayed(40);
	}

	private static float step(float v, float to, float by) {
		return (v < to) ? Math.min(to, v + by) : Math.max(to, v - by);
	}

	private int px(float v) {
		return Math.round(v * d);
	}

	@VisibleForTesting
	public String textForTest() {
		return title.getText() + " | " + sub.getText() + " | " + ((cap.getVisibility() == VISIBLE) ? (name.getText() + " | " + note.getText()) : "-");
	}
}
