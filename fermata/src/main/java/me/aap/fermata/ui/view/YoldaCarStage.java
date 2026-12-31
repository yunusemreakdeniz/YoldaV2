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
 * araba. Dururken ışıklı sahnesinde önden görünür, iki yanında haftanın yolu ve yaklaşan bakım; yola çıkınca arkasını döner.
 * Dururken yalnız durum değişince çizilir (pil); giderken stopların ışığı arkada uzar, altındaki asfalt kayar ({@link YoldaCarTrail}).
 */
@SuppressLint("ViewConstructor")
public final class YoldaCarStage extends FrameLayout {
	/** Bu hızın üstünde araba arkasını döner (km/s); kırmızı ışıkta geri dönmesin diye önden görünmesi için uzun durmalı. */
	static final int GO = 8, REST = 3;
	static final long REST_MS = 90_000;

	private final TextView title, sub, name, note;
	private final LinearLayout cap, texts;
	private final LinearLayout[] facts = new LinearLayout[2]; // sol ve sağ altta: sayı, altında ne olduğu
	private final View play;
	private final float d;
	private final RectF car = new RectF();
	/** Sayfa her saniye yazıları tazelesin. */
	@Nullable
	private Runnable feed;
	private boolean rear;
	private float turn, brake, wantBrake, flash = 1; // turn 0: önden, 1: arkadan
	private long last, restAt, brakeUntil, flashAt;
	private int speed = -1;
	private final YoldaCarTrail trail = new YoldaCarTrail();
	private final float[] lamps = new float[4];
	private float flow, wantFlow, phase; // hareketin gücü (hızla), akışın yeri (0-1, başa sarar)
	private int frames;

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
		for (int i = 0; i < 2; i++) {
			LinearLayout f = facts[i] = YoldaKit.vbox(ctx);
			for (int k = 0; k < 2; k++) {
				TextView v = YoldaKit.one(ctx, "", (k == 0) ? 18 : 13, k == 0, (k == 0) ? 0xFFFFFFFF : 0xFFE0D6D0);
				v.setGravity((i == 0) ? Gravity.START : Gravity.END);
				v.setShadowLayer(6 * d, 0, d, 0xF2000000);
				f.addView(v, side(i));
			}
			f.setVisibility(GONE);
			addView(f, new LayoutParams(-2, -2, Gravity.BOTTOM | ((i == 0) ? Gravity.START : Gravity.END)));
		}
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

	private static LinearLayout.LayoutParams side(int i) {
		LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2);
		p.gravity = (i == 0) ? Gravity.START : Gravity.END;
		return p;
	}

	/** Arabanın iki yanındaki bilgiler (boş olan görünmez); yolda gizlenir. */
	public void setFacts(String a, String aName, String b, String bName) {
		String[][] t = {{a, aName}, {b, bName}};
		for (int i = 0; i < 2; i++) {
			put((TextView) facts[i].getChildAt(0), t[i][0]);
			put((TextView) facts[i].getChildAt(1), t[i][1]);
			facts[i].setTag(t[i][0].isEmpty() ? null : t[i][0]);
		}
		showFacts();
	}

	private void showFacts() {
		for (LinearLayout f : facts) {
			int v = (rear || (f.getTag() == null) || (getWidth() < px(300))) ? GONE : VISIBLE;
			if (f.getVisibility() != v) {
				f.setVisibility(v);
				invalidate();
			}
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
		showFacts();
		invalidate();
	}

	private void measureCar(boolean back) {
		float w = getWidth(), h = getHeight(), top = Math.max(texts.getBottom(), 0);
		int art = back ? YoldaCarArt.BACK : YoldaCarArt.HERO;
		float q = YoldaCarArt.ratio(getContext(), art), room = h - top - 2 * d;
		float foot = 1 + YoldaCarArt.FOOT, cw = back ? Math.min(w * ((w < px(300)) ? .50f : .42f), room * .68f / q) : Math.min(w * ((w < px(300)) ? .84f : .66f), (room + px(12)) / (q * foot)); // iki yanda bilgilere yer
		float bottom = h - (back ? h * .05f : (cw * q * YoldaCarArt.FOOT + d));
		if (!back) bottom = Math.min(bottom, top + (room + cw * q * foot) / 2 - cw * q * YoldaCarArt.FOOT); // alan yüksekse ortada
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
		float wf = wantFlow;
		wantFlow = (rear && YoldaMotion.calm()) ? YoldaCarTrail.power(sp) : 0; // radar yaklaşırken, pil azken ya da animasyonlar azaltılmışken hareket yok
		if ((wantFlow != wf) && ((wantFlow > 0) || (flow > 0)) && (SystemClock.uptimeMillis() - last > 200)) {
			last = SystemClock.uptimeMillis();
			invalidate();
		}
		if ((was != rear) || (bw != wantBrake)) {
			last = SystemClock.uptimeMillis();
			showFacts();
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
		flow = 0;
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
		long now = SystemClock.uptimeMillis();
		float dt = Math.min(.1f, (now - last) / 1000f);
		last = now;
		boolean still = YoldaMotion.still();
		turn = step(turn, rear ? 1 : 0, still ? 1 : dt / .55f);
		brake = step(brake, wantBrake, still ? 1 : dt / .22f);
		flow = still ? 0 : (flow + (wantFlow - flow) * Math.min(1, dt / .7f));
		if ((wantFlow == 0) && (flow < .02f)) flow = 0;
		phase += YoldaCarTrail.pace(flow) * dt;
		phase -= (float) Math.floor(phase);
		frames++;
		long f = now - flashAt;
		flash = ((flashAt == 0) || (f > 620)) ? 0 : (((f / 155) % 2) == 0) ? 1 : 0;
		Context ctx = getContext();
		if (turn < 1) {
			measureCar(false);
			YoldaCarArt.podium(ctx, c, car.centerX(), car.bottom, car.width() * (1 - .06f * turn), 1 - turn, .72f + .9f * flash);
		}
		if (turn > 0) {
			measureCar(true);
			float cw = car.width() * (1.10f - .10f * turn);
			float x = car.centerX(), floor = getHeight();
			trail.ground(c, x, car.bottom, cw, floor, phase, flow, turn);
			rear(ctx, c, x, cw);
			YoldaCarArt.taillights(ctx, c, x, car.bottom, cw, turn * (.62f + .55f * brake));
			if (flow > 0) trail.tails(c, YoldaCarArt.tailSpots(ctx, x, car.bottom, cw, lamps), cw, floor, phase, flow, turn);
		}
		if ((turn != (rear ? 1 : 0)) || (brake != wantBrake)) postInvalidateOnAnimation();
		else if (flow > 0) postInvalidateDelayed(YoldaMotion.pause(28)); // ekranın ortak ritmi: saniyede 30
		else if ((flashAt != 0) && (f <= 620)) postInvalidateDelayed(40);
	}

	/** Giderken gövde hafifçe yaylanır, lastikler yerinde kalır. */
	private void rear(Context ctx, Canvas c, float x, float cw) {
		double t = phase * Math.PI * 2;
		float sway = (float) (Math.sin(t * 2) * .75 + Math.sin(t * 3 + 1) * .35) * flow * cw / 289;
		if (Math.abs(sway) < .05f) {
			YoldaCarArt.draw(ctx, c, YoldaCarArt.BACK, x, car.bottom, cw, turn);
			return;
		}
		float cut = car.bottom - car.height() * .125f;
		c.save();
		c.clipRect(0, cut, getWidth(), getHeight());
		YoldaCarArt.draw(ctx, c, YoldaCarArt.BACK, x, car.bottom, cw, turn);
		c.restore();
		c.save();
		c.clipRect(0, 0, getWidth(), cut);
		c.translate(0, sway);
		YoldaCarArt.draw(ctx, c, YoldaCarArt.BACK, x, car.bottom, cw, turn);
		c.restore();
	}

	@VisibleForTesting
	public float flowForTest() {
		return flow;
	}

	@VisibleForTesting
	public int framesForTest() {
		return frames;
	}

	private static float step(float v, float to, float by) {
		return (v < to) ? Math.min(to, v + by) : Math.max(to, v - by);
	}

	private int px(float v) {
		return Math.round(v * d);
	}

	@VisibleForTesting
	public String textForTest() {
		return title.getText() + " | " + sub.getText() + " | " + ((cap.getVisibility() == VISIBLE) ? (name.getText() + " | " + note.getText()) : "-") + fact(0) + fact(1);
	}

	private String fact(int i) {
		return (facts[i].getVisibility() != VISIBLE) ? "" : (" | " + ((TextView) facts[i].getChildAt(0)).getText() + " " + ((TextView) facts[i].getChildAt(1)).getText());
	}
}
