package me.aap.fermata.ui.view;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.database.Cursor;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Build;
import android.os.SystemClock;
import android.provider.ContactsContract;
import android.telecom.TelecomManager;
import android.telephony.PhoneStateListener;
import android.telephony.TelephonyCallback;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;
import androidx.constraintlayout.widget.ConstraintLayout;

import me.aap.fermata.R;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.fragment.YoldaCalls;
import me.aap.fermata.ui.fragment.YoldaLog;

/**
 * Uygulama içi arama ekranı (tasarım "Yolda · araçta arama ekranları"): telefondan (Yolda'dan ya da telefonun arama
 * uygulamasından) arama yapılınca / arama gelince çalışma alanında açılır.
 * <ul>
 * <li>Gelen arama: büyük ad, Reddet · Cevapla.</li>
 * <li>Görüşmede: süre, Sessiz · Hoparlör (araçta "Telefon") · Kapat. Sessizdeyken üstte turuncu şerit.</li>
 * <li>Küçült: ekran kapanır, kartların üstünde ince şerit kalır (sessiz / aç / kapat).</li>
 * <li>Bitince: kısa "Görüşme bitti" / "Cevapsız arama" ekranı (Geri ara), 5 sn sonra kendiliğinden kapanır.</li>
 * </ul>
 * Kapat / Cevapla Android'in arama hizmetiyle (ANSWER_PHONE_CALLS izni) yapılır. Arama bitince mikrofon ve hoparlör
 * her durumda eski haline döner (sessizde kapanan arama mikrofonu kapalı bırakmasın).
 */
public final class YoldaCallScreen extends FrameLayout {
	private static final int TAG_KEY = 0x7f0b5e41;
	private static final int TAG_STRIP = 0x7f0b5e42;
	private static final long ENDED_MS = 5000;
	private static final int INK = 0xFFF4F1F6, MUTED = 0xFFC9C2D1, DIM = 0xFFA99FB4, LIGHT = 0xFFF6F1F4, PLUM = 0xFF3A1A2C,
			RED = 0xFFD93F45, GREEN = 0xFF4ADE80, GREEN_INK = 0xFF052E16, GHOST = 0x1FFFFFFF;
	/** Yolda'dan aranan son kişi (giden aramada ad bilinsin). */
	@Nullable
	public static volatile String lastName, lastNumber;
	private static Object listener;
	private static int state = TelephonyManager.CALL_STATE_IDLE;
	@Nullable
	private static String number;
	private static long since;
	/** Küçültüldü: tam ekran yerine şerit. */
	private static boolean minimized;
	private static boolean muted, speaker;
	/** Arama bitti ekranı: ne zaman bitti, cevapsız mı, kaç saniye sürdü, kim. */
	private static long endedAt;
	private static boolean endedMissed;
	private static long endedSecs;
	@Nullable
	private static String endedNumber, endedName;

	private final MainActivityDelegate a;
	private final TextView cap, name, sub, timer, banner, hint;
	private final View minBtn;
	private final ImageView avatarIcon;
	private final TextView avatar;
	private final LinearLayout actions;
	private final boolean wide;
	private final Runnable tick = new Runnable() {
		@Override
		public void run() {
			updateTimer();
			postDelayed(this, 1000);
		}
	};
	private final Runnable autoClose = new Runnable() {
		@Override
		public void run() {
			if (state == TelephonyManager.CALL_STATE_IDLE) {
				endedAt = 0;
				hide(a);
			}
		}
	};

	/** Arama durumunu dinlemeye başla (telefon durumu izni varsa). */
	@SuppressLint("MissingPermission")
	public static void start(MainActivityDelegate a) {
		cur = new java.lang.ref.WeakReference<>(a); // etkinlik yeniden kurulunca en yenisi
		Context ctx = a.getContext().getApplicationContext();
		if (listener != null) return;
		if (ctx.checkSelfPermission(Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) return;
		TelephonyManager tm = ctx.getSystemService(TelephonyManager.class);
		if (tm == null) return;
		try {
			if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
				class Cb extends TelephonyCallback implements TelephonyCallback.CallStateListener {
					@Override
					public void onCallStateChanged(int st) {
						changed(st, null);
					}
				}
				Cb cb = new Cb();
				tm.registerTelephonyCallback(ctx.getMainExecutor(), cb);
				listener = cb;
			} else {
				PhoneStateListener l = new PhoneStateListener() {
					@Override
					public void onCallStateChanged(int st, String phone) {
						changed(st, phone);
					}
				};
				tm.listen(l, PhoneStateListener.LISTEN_CALL_STATE);
				listener = l;
			}
		} catch (Throwable ex) {
			YoldaLog.add("Arama durumu dinlenemedi: " + ex);
		}
	}

	private static java.lang.ref.WeakReference<MainActivityDelegate> cur = new java.lang.ref.WeakReference<>(null);

	/** Test: telefon durumu değişmiş gibi (emülatörde gerçek arama yok). */
	@VisibleForTesting
	public static void simulate(MainActivityDelegate a, int st, @Nullable String phone) {
		cur = new java.lang.ref.WeakReference<>(a);
		changed(st, phone);
	}

	@VisibleForTesting
	public static void minimizeForTest(MainActivityDelegate a) {
		minimize(a);
	}

	@VisibleForTesting
	public static void setMutedForTest(MainActivityDelegate a, boolean m) {
		muted = m;
		refresh(a);
	}

	private static void changed(int st, @Nullable String phone) {
		try {
			changedSafe(st, phone);
		} catch (Throwable ex) { // arama ekranı hiçbir durumda uygulamayı düşürmesin
			YoldaLog.add("Arama ekranı hatası: " + ex);
		}
	}

	private static void changedSafe(int st, @Nullable String phone) {
		MainActivityDelegate a = cur.get();
		int prev = state;
		state = st;
		if ((phone != null) && !phone.isEmpty()) number = phone;
		if (st == TelephonyManager.CALL_STATE_IDLE) {
			if (prev == TelephonyManager.CALL_STATE_IDLE) return;
			boolean wasMin = minimized;
			endedMissed = (prev == TelephonyManager.CALL_STATE_RINGING) && (since == 0);
			endedSecs = (since > 0) ? (SystemClock.elapsedRealtime() - since) / 1000 : 0;
			endedNumber = (number != null) ? number : lastNumber;
			endedName = (a != null) ? displayName(a.getContext(), endedNumber, false) : null;
			YoldaLog.add("Arama bitti: " + (endedMissed ? "cevapsız" : (endedSecs + " sn")));
			restoreAudio((a != null) ? a.getContext() : null);
			number = null;
			since = 0;
			minimized = false;
			if (a == null) return;
			hideStrip(a);
			if (wasMin) { // küçültülmüştü: bitti ekranıyla yeniden araya girme
				endedAt = 0;
				hide(a);
				return;
			}
			endedAt = SystemClock.elapsedRealtime();
			show(a);
			return;
		}
		endedAt = 0;
		if ((st == TelephonyManager.CALL_STATE_OFFHOOK) && (prev != TelephonyManager.CALL_STATE_OFFHOOK)) since = SystemClock.elapsedRealtime();
		if (st == TelephonyManager.CALL_STATE_RINGING) {
			since = 0;
			minimized = false;
		}
		if (prev == TelephonyManager.CALL_STATE_IDLE && st == TelephonyManager.CALL_STATE_OFFHOOK && (number == null))
			number = lastNumber; // giden arama: Yolda'dan arandıysa numara bilinir
		YoldaLog.add("Arama: " + ((st == TelephonyManager.CALL_STATE_RINGING) ? "gelen" : "görüşme"));
		if (a == null) return;
		if (minimized) showStrip(a);
		else show(a);
	}

	/** Arama bitti: kapattığımız mikrofonu aç, açtığımız hoparlörü bırak. */
	@SuppressWarnings("deprecation")
	private static void restoreAudio(@Nullable Context ctx) {
		boolean m = muted, s = speaker;
		muted = false;
		speaker = false;
		if ((ctx == null) || (!m && !s)) return;
		AudioManager am = ctx.getSystemService(AudioManager.class);
		if (am == null) return;
		try {
			if (m) am.setMicrophoneMute(false);
			if (s) {
				if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) am.clearCommunicationDevice();
				else am.setSpeakerphoneOn(false);
			}
		} catch (Throwable ex) {
			YoldaLog.add("Arama sonrası ses ayarı geri alınamadı: " + ex);
		}
	}

	public static boolean isShown(MainActivityDelegate a) {
		return find(a) != null;
	}

	public static boolean isStripShown(MainActivityDelegate a) {
		return findStrip(a) != null;
	}

	private static void show(MainActivityDelegate a) {
		View host = a.findViewById(R.id.main_activity);
		if (!(host instanceof ConstraintLayout cl)) return;
		hideStrip(a);
		YoldaCallScreen v = find(a);
		if (v == null) {
			v = new YoldaCallScreen(a);
			v.setTag(TAG_KEY, Boolean.TRUE);
			ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(0, 0);
			// v5: çalışma alanında; değilse tam ekran
			int anchor = YoldaStyle.v5 ? R.id.body_layout : ConstraintLayout.LayoutParams.PARENT_ID;
			lp.startToStart = lp.endToEnd = lp.topToTop = lp.bottomToBottom = anchor;
			v.setElevation(v.dp(30));
			cl.addView(v, lp);
			v.setAlpha(0f);
			v.animate().alpha(1f).setDuration(180).start();
		}
		v.render();
	}

	public static void hide(MainActivityDelegate a) {
		YoldaCallScreen v = find(a);
		if (v == null) return;
		v.setTag(TAG_KEY, null);
		v.removeCallbacks(v.tick);
		v.removeCallbacks(v.autoClose);
		if (v.getParent() instanceof ViewGroup g) g.removeView(v);
	}

	/** Tam ekranı ya da şeridi güncel durumla yeniden çiz. */
	private static void refresh(MainActivityDelegate a) {
		YoldaCallScreen v = find(a);
		if (v != null) v.render();
		Strip s = findStrip(a);
		if (s != null) s.render();
	}

	private static void minimize(MainActivityDelegate a) {
		if (state == TelephonyManager.CALL_STATE_IDLE) {
			endedAt = 0;
			hide(a);
			return;
		}
		minimized = true;
		hide(a);
		showStrip(a);
	}

	@Nullable
	private static YoldaCallScreen find(MainActivityDelegate a) {
		View host = a.findViewById(R.id.main_activity);
		if (!(host instanceof ViewGroup g)) return null;
		for (int i = 0; i < g.getChildCount(); i++)
			if ((g.getChildAt(i) instanceof YoldaCallScreen v) && (v.getTag(TAG_KEY) != null)) return v;
		return null;
	}

	// ---- tam ekran ----

	private YoldaCallScreen(MainActivityDelegate a) {
		super(a.getContext());
		this.a = a;
		Context ctx = getContext();
		setClickable(true); // alttaki sayfaya dokunulmasın
		GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{0xFF1A1320, 0xFF120D17});
		bg.setCornerRadius(YoldaStyle.v5 ? dp(24) : 0);
		setBackground(bg);
		Configuration cfg = getResources().getConfiguration();
		// geniş yatay (araç): solda kim, sağda düğmeler; dar / dikey: düğmeler adın altında
		int effW = cfg.screenWidthDp - (YoldaStyle.v5 ? 200 : 0);
		wide = (cfg.screenWidthDp > cfg.screenHeightDp) && (effW >= 600);
		LinearLayout col = new LinearLayout(ctx);
		col.setOrientation(LinearLayout.VERTICAL);
		col.setPadding(dp(24), dp(16), dp(24), dp(16));
		addView(col, new LayoutParams(-1, -1));

		LinearLayout head = new LinearLayout(ctx);
		head.setGravity(Gravity.CENTER_VERTICAL);
		cap = text(ctx, "", 13, true, DIM);
		cap.setLetterSpacing(0.12f);
		head.addView(cap, new LinearLayout.LayoutParams(0, -2, 1f));
		timer = text(ctx, "", 16, true, GREEN);
		timer.setFontFeatureSettings("tnum");
		head.addView(timer);
		minBtn = pill(ctx, R.drawable.yi_down, "Küçült", v -> minimize(a));
		minBtn.setContentDescription("Arama ekranını küçült");
		LinearLayout.LayoutParams hl = new LinearLayout.LayoutParams(-2, dp(44));
		hl.leftMargin = dp(12);
		head.addView(minBtn, hl);
		col.addView(head, new LinearLayout.LayoutParams(-1, -2));

		banner = text(ctx, "Mikrofon kapalı · seni duymuyor", 16, true, 0xFF431407);
		banner.setGravity(Gravity.CENTER_VERTICAL);
		banner.setPadding(dp(16), 0, dp(16), 0);
		banner.setSingleLine(true);
		banner.setEllipsize(TextUtils.TruncateAt.END);
		GradientDrawable bb = new GradientDrawable();
		bb.setCornerRadius(dp(14));
		bb.setColor(0xFFFDBA74);
		banner.setBackground(bb);
		banner.setVisibility(GONE);
		banner.setAccessibilityLiveRegion(ACCESSIBILITY_LIVE_REGION_POLITE);
		LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(-1, dp(48));
		bl.topMargin = dp(10);
		col.addView(banner, bl);

		LinearLayout mid = new LinearLayout(ctx);
		mid.setOrientation(wide ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
		mid.setGravity(Gravity.CENTER);
		LinearLayout who = new LinearLayout(ctx);
		who.setGravity(Gravity.CENTER_VERTICAL);
		FrameLayout av = new FrameLayout(ctx);
		GradientDrawable ag = new GradientDrawable();
		ag.setShape(GradientDrawable.OVAL);
		ag.setColor(0xFF4B3B63);
		av.setBackground(ag);
		avatar = text(ctx, "", wide ? 40 : 32, true, INK);
		avatar.setGravity(Gravity.CENTER);
		av.addView(avatar, new LayoutParams(-1, -1));
		avatarIcon = new ImageView(ctx);
		avatarIcon.setImageResource(R.drawable.yi_call);
		avatarIcon.setImageTintList(ColorStateList.valueOf(INK));
		avatarIcon.setPadding(dp(26), dp(26), dp(26), dp(26));
		av.addView(avatarIcon, new LayoutParams(-1, -1));
		av.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
		int as = dp(wide ? 112 : 88);
		who.addView(av, new LinearLayout.LayoutParams(as, as));
		LinearLayout info = new LinearLayout(ctx);
		info.setOrientation(LinearLayout.VERTICAL);
		LinearLayout.LayoutParams il = new LinearLayout.LayoutParams(0, -2, 1f);
		il.leftMargin = dp(wide ? 24 : 18);
		name = text(ctx, "", wide ? 36 : 28, true, INK);
		name.setSingleLine(true);
		name.setEllipsize(TextUtils.TruncateAt.END);
		info.addView(name);
		sub = text(ctx, "", wide ? 18 : 16, false, MUTED);
		sub.setSingleLine(true);
		sub.setEllipsize(TextUtils.TruncateAt.END);
		sub.setPadding(0, dp(4), 0, 0);
		info.addView(sub);
		who.addView(info, il);
		actions = new LinearLayout(ctx);
		actions.setGravity(Gravity.CENTER);
		if (wide) {
			mid.addView(who, new LinearLayout.LayoutParams(0, -2, 1f));
			LinearLayout.LayoutParams al = new LinearLayout.LayoutParams(-2, -2);
			al.leftMargin = dp(24);
			mid.addView(actions, al);
		} else {
			mid.addView(who, new LinearLayout.LayoutParams(-1, -2));
			LinearLayout.LayoutParams al = new LinearLayout.LayoutParams(-1, -2);
			al.topMargin = dp(28);
			mid.addView(actions, al);
		}
		col.addView(mid, new LinearLayout.LayoutParams(-1, 0, 1f));

		hint = text(ctx, "", 14, false, DIM);
		hint.setSingleLine(true);
		hint.setEllipsize(TextUtils.TruncateAt.END);
		col.addView(hint, new LinearLayout.LayoutParams(-1, -2));
		post(tick);
	}

	private void render() {
		boolean ended = (state == TelephonyManager.CALL_STATE_IDLE) && (endedAt > 0);
		boolean ringing = state == TelephonyManager.CALL_STATE_RINGING;
		Context ctx = getContext();
		String num = ended ? ((endedNumber != null) ? endedNumber : "") : ((number != null) ? number : "");
		String nm = ended ? endedName : displayName(ctx, num, ringing);
		name.setText((nm != null) ? nm : (!num.isEmpty() ? prettyNumber(num) : (ringing ? "Gelen arama" : ended ? "Arama" : "Görüşme")));
		// numara addan uzun: küçük yazılır ki kesilmesin
		name.setTextSize(((nm == null) && !num.isEmpty()) ? (wide ? 28 : 22) : (wide ? 36 : 28));
		String s = (nm != null) ? nm.trim() : "";
		boolean letter = !s.isEmpty() && Character.isLetter(s.charAt(0));
		avatar.setText(letter ? s.substring(0, 1).toUpperCase(new java.util.Locale("tr")) : "");
		avatarIcon.setVisibility(letter ? GONE : VISIBLE);
		String numLine = ((nm != null) && !num.isEmpty()) ? prettyNumber(num) : "";
		removeCallbacks(autoClose);
		actions.removeAllViews();
		int big = dp(wide ? 96 : 76), mid = dp(wide ? 80 : 68);
		if (ended) {
			cap.setText(endedMissed ? "CEVAPSIZ ARAMA" : "GÖRÜŞME BİTTİ");
			cap.setTextColor(endedMissed ? 0xFFFDBA74 : DIM);
			sub.setText(endedMissed ? (numLine.isEmpty() ? "Cevapsız" : numLine) : duration(endedSecs) + " konuşuldu");
			hint.setText("Birazdan kendiliğinden kapanır");
			minBtn.setVisibility(GONE);
			if ((endedNumber != null) && !endedNumber.isEmpty())
				actions.addView(button("Geri ara", R.drawable.yi_call, GREEN, GREEN_INK, false, mid, v -> callBack()));
			actions.addView(button("Kapat", R.drawable.yi_close, GHOST, INK, false, mid, v -> {
				endedAt = 0;
				hide(a);
			}));
			postDelayed(autoClose, Math.max(500, ENDED_MS - (SystemClock.elapsedRealtime() - endedAt)));
		} else if (ringing) {
			cap.setText("GELEN ARAMA");
			cap.setTextColor(GREEN);
			sub.setText(numLine.isEmpty() ? "Arıyor…" : numLine);
			hint.setText("");
			minBtn.setVisibility(VISIBLE);
			actions.addView(button("Reddet", R.drawable.yi_call, RED, 0xFFFFFFFF, true, big, v -> end()));
			actions.addView(button("Cevapla", R.drawable.yi_call, GREEN, GREEN_INK, false, big, v -> answer()));
		} else {
			cap.setText("ARAMA");
			cap.setTextColor(DIM);
			boolean car = a.isCarActivity();
			sub.setText(!numLine.isEmpty() ? numLine : (speaker ? "Telefon hoparlöründen" : (car ? "Araç hoparlöründen" : "Görüşmede")));
			hint.setText("");
			minBtn.setVisibility(VISIBLE);
			actions.addView(button(muted ? "Sesi aç" : "Sessiz", R.drawable.yi_mic, muted ? LIGHT : GHOST, muted ? PLUM : INK,
					false, mid, v -> toggleMute(a)));
			actions.addView(button(car ? (speaker ? "Araca al" : "Telefon") : (speaker ? "Hoparlör açık" : "Hoparlör"),
					R.drawable.yi_volume, speaker ? LIGHT : GHOST, speaker ? PLUM : INK, false, mid, v -> toggleSpeaker(a)));
			actions.addView(button("Kapat", R.drawable.yi_call, RED, 0xFFFFFFFF, true, mid, v -> end()));
		}
		banner.setVisibility((muted && !ended && !ringing) ? VISIBLE : GONE);
		updateTimer();
	}

	private void updateTimer() {
		if ((state == TelephonyManager.CALL_STATE_OFFHOOK) && (since > 0)) {
			timer.setText("● " + clock((SystemClock.elapsedRealtime() - since) / 1000));
			timer.setTextColor(GREEN);
		} else {
			timer.setText("");
		}
	}

	private void callBack() {
		String n = endedNumber;
		if ((n == null) || n.isEmpty()) return;
		String nm = (endedName != null) ? endedName : n;
		endedAt = 0;
		hide(a);
		YoldaCalls.call(a, new YoldaCalls.Contact(nm, n, null));
	}

	static String clock(long s) {
		return String.format(java.util.Locale.ROOT, "%02d:%02d", s / 60, s % 60);
	}

	/** "4 dk 12 sn", "45 sn". */
	static String duration(long s) {
		if (s < 60) return s + " sn";
		return (s / 60) + " dk" + ((s % 60 > 0) ? (" " + (s % 60) + " sn") : "");
	}

	// ---- küçük şerit ----

	@Nullable
	private static Strip findStrip(MainActivityDelegate a) {
		View host = a.findViewById(R.id.main_activity);
		if (!(host instanceof ViewGroup g)) return null;
		for (int i = 0; i < g.getChildCount(); i++)
			if ((g.getChildAt(i) instanceof Strip s) && (s.getTag(TAG_STRIP) != null)) return s;
		return null;
	}

	private static void showStrip(MainActivityDelegate a) {
		View host = a.findViewById(R.id.main_activity);
		if (!(host instanceof ConstraintLayout cl)) return;
		Strip s = findStrip(a);
		if (s == null) {
			s = new Strip(a);
			s.setTag(TAG_STRIP, Boolean.TRUE);
			ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT);
			int anchor = YoldaStyle.v5 ? R.id.body_layout : ConstraintLayout.LayoutParams.PARENT_ID;
			lp.startToStart = lp.endToEnd = lp.topToTop = anchor;
			int m = s.dp(10);
			lp.leftMargin = lp.rightMargin = lp.topMargin = m;
			s.setElevation(s.dp(30));
			cl.addView(s, lp);
		}
		s.render();
	}

	private static void hideStrip(MainActivityDelegate a) {
		Strip s = findStrip(a);
		if (s == null) return;
		s.setTag(TAG_STRIP, null);
		s.removeCallbacks(s.tick);
		if (s.getParent() instanceof ViewGroup g) g.removeView(s);
	}

	/** Küçültülmüş arama: kartların üstünde tek satır (kim, süre, sessiz, aç, kapat / reddet, cevapla). */
	private static final class Strip extends LinearLayout {
		private final MainActivityDelegate a;
		private final TextView name, time;
		private final LinearLayout btns;
		private final Runnable tick = new Runnable() {
			@Override
			public void run() {
				updateTime();
				postDelayed(this, 1000);
			}
		};

		Strip(MainActivityDelegate a) {
			super(a.getContext());
			this.a = a;
			Context ctx = getContext();
			setGravity(Gravity.CENTER_VERTICAL);
			setPadding(dp(16), dp(8), dp(8), dp(8));
			setClickable(true);
			GradientDrawable g = new GradientDrawable();
			g.setCornerRadius(dp(999));
			g.setColor(0xF2202B1F);
			g.setStroke(Math.max(1, dp(1)), 0x734ADE80);
			setBackground(g);
			LinearLayout info = new LinearLayout(ctx);
			info.setOrientation(VERTICAL);
			name = label(ctx, 16, true, INK);
			time = label(ctx, 14, true, GREEN);
			time.setFontFeatureSettings("tnum");
			info.addView(name);
			info.addView(time);
			addView(info, new LayoutParams(0, -2, 1f));
			btns = new LinearLayout(ctx);
			btns.setGravity(Gravity.CENTER_VERTICAL);
			addView(btns, new LayoutParams(-2, -2));
			post(tick);
		}

		private TextView label(Context ctx, float size, boolean bold, int color) {
			TextView t = new TextView(ctx);
			t.setTextSize(size);
			t.setTextColor(color);
			if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
			t.setSingleLine(true);
			t.setEllipsize(TextUtils.TruncateAt.END);
			return t;
		}

		void render() {
			boolean ringing = state == TelephonyManager.CALL_STATE_RINGING;
			String num = (number != null) ? number : "";
			String nm = displayName(getContext(), num, ringing);
			name.setText((nm != null) ? nm : (!num.isEmpty() ? prettyNumber(num) : (ringing ? "Gelen arama" : "Görüşme")));
			btns.removeAllViews();
			if (ringing) {
				btns.addView(round(R.drawable.yi_call, RED, 0xFFFFFFFF, true, "Reddet", v -> endCall(a)));
				btns.addView(round(R.drawable.yi_call, GREEN, GREEN_INK, false, "Cevapla", v -> answerCall(a)));
			} else {
				btns.addView(round(R.drawable.yi_mic, muted ? LIGHT : GHOST, muted ? PLUM : INK, false,
						muted ? "Sesi aç" : "Sessiz", v -> toggleMute(a)));
				btns.addView(textBtn("Aç", v -> {
					minimized = false;
					show(a);
				}));
				btns.addView(round(R.drawable.yi_call, RED, 0xFFFFFFFF, true, "Kapat", v -> endCall(a)));
			}
			updateTime();
		}

		private void updateTime() {
			if (state == TelephonyManager.CALL_STATE_RINGING) {
				time.setText("Arıyor…");
				time.setTextColor(GREEN);
			} else if ((state == TelephonyManager.CALL_STATE_OFFHOOK) && (since > 0)) {
				time.setText("● " + clock((SystemClock.elapsedRealtime() - since) / 1000) + (muted ? " · sessiz" : ""));
				time.setTextColor(muted ? 0xFFFDBA74 : GREEN);
			} else {
				time.setText("");
			}
		}

		private View round(int icon, int bg, int fg, boolean hang, String label, OnClickListener click) {
			ImageView b = new ImageView(getContext());
			b.setImageDrawable(YoldaCallScreen.icon(getContext(), icon, hang));
			b.setImageTintList(ColorStateList.valueOf(fg));
			int p = dp(12);
			b.setPadding(p, p, p, p);
			GradientDrawable g = new GradientDrawable();
			g.setShape(GradientDrawable.OVAL);
			g.setColor(bg);
			b.setBackground(g);
			b.setContentDescription(label);
			b.setClickable(true);
			b.setFocusable(true);
			b.setOnClickListener(v -> {
				YoldaStyle.haptic(v);
				click.onClick(v);
			});
			LayoutParams l = new LayoutParams(dp(48), dp(48));
			l.leftMargin = dp(6);
			b.setLayoutParams(l);
			return b;
		}

		private View textBtn(String label, OnClickListener click) {
			TextView t = label(getContext(), 16, true, INK);
			t.setText(label);
			t.setGravity(Gravity.CENTER);
			t.setPadding(dp(14), 0, dp(14), 0);
			GradientDrawable g = new GradientDrawable();
			g.setCornerRadius(dp(999));
			g.setColor(GHOST);
			t.setBackground(g);
			t.setContentDescription("Arama ekranını aç");
			t.setClickable(true);
			t.setFocusable(true);
			t.setOnClickListener(v -> {
				YoldaStyle.haptic(v);
				click.onClick(v);
			});
			LayoutParams l = new LayoutParams(-2, dp(48));
			l.leftMargin = dp(6);
			t.setLayoutParams(l);
			return t;
		}

		int dp(float v) {
			return Math.round(v * getResources().getDisplayMetrics().density);
		}
	}

	// ---- düğmeler ----

	/**
	 * Simge; "kapat / reddet" için ahize aşağı (135°). Görünüm değil çizim döndürülür: döndürülmüş görünümün
	 * sınırları ekrandan taşmış gibi ölçülüyordu.
	 */
	static android.graphics.drawable.Drawable icon(Context ctx, int res, boolean hang) {
		android.graphics.drawable.Drawable d = androidx.core.content.ContextCompat.getDrawable(ctx, res);
		if (!hang || (d == null)) return d;
		android.graphics.drawable.RotateDrawable r = new android.graphics.drawable.RotateDrawable();
		r.setDrawable(d.mutate());
		r.setFromDegrees(135);
		r.setToDegrees(135);
		r.setLevel(10000);
		return r;
	}

	/** Numara okunaklı: "0532 123 45 67"; çözülemezse olduğu gibi. */
	public static String prettyNumber(String n) {
		String d = n.replaceAll("[^0-9+]", "");
		if (d.matches("0\\d{10}")) return d.substring(0, 4) + " " + d.substring(4, 7) + " " + d.substring(7, 9) + " " + d.substring(9);
		if (d.matches("\\+90\\d{10}")) return "+90 " + d.substring(3, 6) + " " + d.substring(6, 9) + " " + d.substring(9, 11) + " " + d.substring(11);
		return n;
	}

	private View pill(Context ctx, int icon, String label, OnClickListener click) {
		TextView t = text(ctx, label, 15, true, INK);
		t.setGravity(Gravity.CENTER);
		t.setPadding(dp(14), 0, dp(18), 0);
		android.graphics.drawable.Drawable d = androidx.core.content.ContextCompat.getDrawable(ctx, icon);
		if (d != null) {
			d = d.mutate();
			d.setTint(INK);
			d.setBounds(0, 0, dp(18), dp(18));
			t.setCompoundDrawables(d, null, null, null);
			t.setCompoundDrawablePadding(dp(6));
		}
		GradientDrawable g = new GradientDrawable();
		g.setCornerRadius(dp(999));
		g.setColor(GHOST);
		t.setBackground(g);
		t.setClickable(true);
		t.setFocusable(true);
		t.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			click.onClick(v);
		});
		return t;
	}

	private View button(String label, int icon, int color, int fg, boolean hang, int size, OnClickListener click) {
		Context ctx = getContext();
		LinearLayout b = new LinearLayout(ctx);
		b.setOrientation(LinearLayout.VERTICAL);
		b.setGravity(Gravity.CENTER_HORIZONTAL);
		b.setClickable(true);
		b.setFocusable(true);
		b.setContentDescription(label);
		b.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			click.onClick(v);
		});
		ImageView c = new ImageView(ctx);
		c.setImageDrawable(icon(ctx, icon, hang));
		c.setImageTintList(ColorStateList.valueOf(fg));
		int p = Math.round(size * 0.3f);
		c.setPadding(p, p, p, p);
		GradientDrawable g = new GradientDrawable();
		g.setShape(GradientDrawable.OVAL);
		g.setColor(color);
		c.setBackground(g);
		c.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
		b.addView(c, new LinearLayout.LayoutParams(size, size));
		TextView t = text(ctx, label, 14, true, MUTED);
		t.setPadding(0, dp(8), 0, 0);
		t.setGravity(Gravity.CENTER_HORIZONTAL);
		t.setSingleLine(true);
		t.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
		// yazı dairenin tam altında ortalı (dikey LinearLayout varsayılanı tam genişlik + sola hizalıydı)
		LinearLayout.LayoutParams tl = new LinearLayout.LayoutParams(-2, -2);
		tl.gravity = Gravity.CENTER_HORIZONTAL;
		b.addView(t, tl);
		LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(-2, -2);
		l.leftMargin = l.rightMargin = dp(wide ? 10 : 8);
		b.setLayoutParams(l);
		return b;
	}

	// ---- işlemler (tam ekran ve şerit ortak) ----

	private static void toggleMute(MainActivityDelegate a) {
		AudioManager am = a.getContext().getSystemService(AudioManager.class);
		if (am == null) return;
		boolean want = !muted;
		try {
			am.setMicrophoneMute(want);
			muted = want;
			YoldaLog.add("Arama: mikrofon " + (want ? "kapatıldı" : "açıldı"));
		} catch (Throwable ex) {
			YoldaLog.add("Mikrofon değiştirilemedi: " + ex);
			YoldaStyle.toast(a.getContext(), "Mikrofon buradan değiştirilemedi");
		}
		refresh(a);
	}

	@SuppressWarnings("deprecation")
	private static void toggleSpeaker(MainActivityDelegate a) {
		AudioManager am = a.getContext().getSystemService(AudioManager.class);
		if (am == null) return;
		boolean want = !speaker;
		try {
			if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
				if (want) {
					boolean set = false;
					for (AudioDeviceInfo d : am.getAvailableCommunicationDevices())
						if (d.getType() == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER) set = am.setCommunicationDevice(d);
					if (!set) {
						YoldaStyle.toast(a.getContext(), "Ses telefona alınamadı");
						return;
					}
				} else {
					am.clearCommunicationDevice();
				}
			} else {
				am.setSpeakerphoneOn(want);
			}
			speaker = want;
		} catch (Throwable ex) {
			YoldaLog.add("Hoparlör değiştirilemedi: " + ex);
		}
		refresh(a);
	}

	private void end() {
		endCall(a);
	}

	private void answer() {
		answerCall(a);
	}

	@SuppressLint("MissingPermission")
	private static void endCall(MainActivityDelegate a) {
		if (!callPermission(a)) return;
		try {
			TelecomManager tm = a.getContext().getSystemService(TelecomManager.class);
			if ((tm != null) && tm.endCall()) return;
		} catch (Throwable ex) {
			YoldaLog.add("Arama kapatılamadı: " + ex);
		}
		YoldaStyle.toast(a.getContext(), "Arama buradan kapatılamadı; telefondan kapat");
	}

	@SuppressLint("MissingPermission")
	private static void answerCall(MainActivityDelegate a) {
		if (!callPermission(a)) return;
		try {
			TelecomManager tm = a.getContext().getSystemService(TelecomManager.class);
			if (tm != null) tm.acceptRingingCall();
		} catch (Throwable ex) {
			YoldaLog.add("Arama cevaplanamadı: " + ex);
			YoldaStyle.toast(a.getContext(), "Arama buradan cevaplanamadı");
		}
	}

	/** Kapat / Cevapla izni: yoksa iste (araçta izin penceresi açılamaz: telefonda ver). */
	private static boolean callPermission(MainActivityDelegate a) {
		Context ctx = a.getContext();
		if (ctx.checkSelfPermission(Manifest.permission.ANSWER_PHONE_CALLS) == PackageManager.PERMISSION_GRANTED) return true;
		if (a.isCarActivity()) {
			YoldaStyle.toast(ctx, "Arama denetimi izni yok: telefonda Yolda'yı açıp izni ver");
			return false;
		}
		a.getAppActivity().checkPermissions(Manifest.permission.ANSWER_PHONE_CALLS);
		return false;
	}

	/** Rehberdeki ad; yoksa Yolda'dan aranan son kişinin adı. */
	@Nullable
	private static String displayName(Context ctx, @Nullable String num, boolean ringing) {
		String n = (num != null) ? num : "";
		String nm = lookup(ctx, n);
		if ((nm == null) && (lastNumber != null) && same(lastNumber, n)) nm = lastName;
		if ((nm == null) && !ringing && (lastName != null) && n.isEmpty()) nm = lastName;
		return nm;
	}

	@Nullable
	private static String lookup(Context ctx, String num) {
		if (num.isEmpty() || (ctx.checkSelfPermission(Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED))
			return null;
		Uri u = Uri.withAppendedPath(ContactsContract.PhoneLookup.CONTENT_FILTER_URI, Uri.encode(num));
		try (Cursor c = ctx.getContentResolver().query(u, new String[]{ContactsContract.PhoneLookup.DISPLAY_NAME}, null, null, null)) {
			if ((c != null) && c.moveToFirst()) return c.getString(0);
		} catch (Throwable ignore) {
		}
		return null;
	}

	static boolean same(String a, String b) {
		String x = a.replaceAll("[^0-9]", ""), y = b.replaceAll("[^0-9]", "");
		if (x.isEmpty() || y.isEmpty()) return false;
		int n = Math.min(10, Math.min(x.length(), y.length()));
		return x.substring(x.length() - n).equals(y.substring(y.length() - n));
	}

	private TextView text(Context ctx, String s, float size, boolean bold, int color) {
		TextView v = new TextView(ctx);
		v.setText(s);
		v.setTextSize(size);
		v.setTextColor(color);
		if (bold) v.setTypeface(Typeface.DEFAULT_BOLD);
		return v;
	}

	int dp(float v) {
		return Math.round(v * getResources().getDisplayMetrics().density);
	}
}
