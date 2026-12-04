package me.aap.fermata.ui.view;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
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
import androidx.constraintlayout.widget.ConstraintLayout;

import me.aap.fermata.R;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.fragment.YoldaLog;

/**
 * Uygulama içi arama ekranı: telefondan (Yolda'dan ya da telefonun arama uygulamasından) arama yapılınca / arama
 * gelince çalışma alanında kişi, süre ve Sessiz · Hoparlör · Kapat (gelen aramada Reddet · Cevapla). Arama bitince
 * kendiliğinden kapanır. Kapat / Cevapla Android'in arama hizmetiyle (ANSWER_PHONE_CALLS izni) yapılır.
 */
public final class YoldaCallScreen extends FrameLayout {
	private static final int TAG_KEY = 0x7f0b5e41;
	/** Yolda'dan aranan son kişi (giden aramada ad bilinsin). */
	@Nullable
	public static volatile String lastName, lastNumber;
	private static Object listener;
	private static int state = TelephonyManager.CALL_STATE_IDLE;
	@Nullable
	private static String number;
	private static long since;
	private static boolean hidden;

	private final MainActivityDelegate a;
	private final TextView name, sub, timer;
	private final LinearLayout actions;
	private boolean muted, speaker;
	private final Runnable tick = new Runnable() {
		@Override
		public void run() {
			updateTimer();
			postDelayed(this, 1000);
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

	private static void changed(int st, @Nullable String phone) {
		MainActivityDelegate a = cur.get();
		int prev = state;
		state = st;
		if ((phone != null) && !phone.isEmpty()) number = phone;
		if (st == TelephonyManager.CALL_STATE_IDLE) {
			number = null;
			hidden = false;
			if (a != null) hide(a);
			return;
		}
		if ((st == TelephonyManager.CALL_STATE_OFFHOOK) && (prev != TelephonyManager.CALL_STATE_OFFHOOK)) since = SystemClock.elapsedRealtime();
		if (st == TelephonyManager.CALL_STATE_RINGING) {
			since = 0;
			hidden = false;
		}
		if (prev == TelephonyManager.CALL_STATE_IDLE && st == TelephonyManager.CALL_STATE_OFFHOOK && (number == null))
			number = lastNumber; // giden arama: Yolda'dan arandıysa numara bilinir
		YoldaLog.add("Arama: " + ((st == TelephonyManager.CALL_STATE_RINGING) ? "gelen" : "görüşme"));
		if (!hidden && (a != null)) show(a);
	}

	public static boolean isShown(MainActivityDelegate a) {
		return find(a) != null;
	}

	private static void show(MainActivityDelegate a) {
		View host = a.findViewById(R.id.main_activity);
		if (!(host instanceof ConstraintLayout cl)) return;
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
		if (v.getParent() instanceof ViewGroup g) g.removeView(v);
	}

	@Nullable
	private static YoldaCallScreen find(MainActivityDelegate a) {
		View host = a.findViewById(R.id.main_activity);
		if (!(host instanceof ViewGroup g)) return null;
		for (int i = 0; i < g.getChildCount(); i++)
			if ((g.getChildAt(i) instanceof YoldaCallScreen v) && (v.getTag(TAG_KEY) != null)) return v;
		return null;
	}

	private YoldaCallScreen(MainActivityDelegate a) {
		super(a.getContext());
		this.a = a;
		Context ctx = getContext();
		setClickable(true); // alttaki sayfaya dokunulmasın
		GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{0xF21A1320, 0xF2120D17});
		bg.setCornerRadius(YoldaStyle.v5 ? dp(24) : 0);
		setBackground(bg);
		LinearLayout col = new LinearLayout(ctx);
		col.setOrientation(LinearLayout.VERTICAL);
		col.setPadding(dp(22), dp(16), dp(22), dp(18));
		addView(col, new LayoutParams(-1, -1));
		LinearLayout head = new LinearLayout(ctx);
		head.setGravity(Gravity.CENTER_VERTICAL);
		TextView cap = text(ctx, "ARAMA", 11, true, 0x8CF5F2F6);
		cap.setLetterSpacing(0.12f);
		head.addView(cap, new LinearLayout.LayoutParams(0, -2, 1f));
		timer = text(ctx, "", 13, false, 0xB3F5F2F6);
		head.addView(timer);
		TextView hideBtn = text(ctx, "Gizle", 14, true, 0xFFF5F2F6);
		hideBtn.setGravity(Gravity.CENTER);
		hideBtn.setPadding(dp(16), 0, dp(16), 0);
		GradientDrawable hb = new GradientDrawable();
		hb.setCornerRadius(dp(999));
		hb.setColor(0x1FFFFFFF);
		hideBtn.setBackground(hb);
		hideBtn.setContentDescription("Arama ekranını gizle");
		hideBtn.setOnClickListener(v -> {
			hidden = true;
			hide(a);
		});
		LinearLayout.LayoutParams hl = new LinearLayout.LayoutParams(-2, dp(44));
		hl.leftMargin = dp(12);
		head.addView(hideBtn, hl);
		col.addView(head, new LinearLayout.LayoutParams(-1, -2));

		boolean land = getResources().getConfiguration().screenWidthDp > getResources().getConfiguration().screenHeightDp;
		LinearLayout mid = new LinearLayout(ctx);
		mid.setOrientation(land ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
		mid.setGravity(Gravity.CENTER);
		TextView av = text(ctx, "", 40, true, 0xFFFFFFFF);
		av.setGravity(Gravity.CENTER);
		GradientDrawable ag = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{0xFF5B8DEF, 0xFF7C3AED});
		ag.setShape(GradientDrawable.OVAL);
		av.setBackground(ag);
		av.setTag("avatar");
		mid.addView(av, new LinearLayout.LayoutParams(dp(land ? 104 : 120), dp(land ? 104 : 120)));
		LinearLayout info = new LinearLayout(ctx);
		info.setOrientation(LinearLayout.VERTICAL);
		info.setGravity(land ? Gravity.START : Gravity.CENTER_HORIZONTAL);
		LinearLayout.LayoutParams il = new LinearLayout.LayoutParams(land ? 0 : -1, -2, land ? 1f : 0f);
		if (land) il.leftMargin = dp(28);
		else il.topMargin = dp(18);
		name = text(ctx, "", 28, true, 0xFFFFFFFF);
		name.setSingleLine(true);
		name.setEllipsize(TextUtils.TruncateAt.END);
		if (!land) name.setGravity(Gravity.CENTER);
		info.addView(name);
		sub = text(ctx, "", 14, false, 0x94F5F2F6);
		sub.setSingleLine(true);
		sub.setPadding(0, dp(4), 0, 0);
		if (!land) sub.setGravity(Gravity.CENTER);
		info.addView(sub);
		actions = new LinearLayout(ctx);
		actions.setGravity(land ? Gravity.START | Gravity.CENTER_VERTICAL : Gravity.CENTER);
		LinearLayout.LayoutParams al = new LinearLayout.LayoutParams(-1, -2);
		al.topMargin = dp(20);
		info.addView(actions, al);
		mid.addView(info, il);
		col.addView(mid, new LinearLayout.LayoutParams(-1, 0, 1f));
		post(tick);
	}

	private void render() {
		boolean ringing = state == TelephonyManager.CALL_STATE_RINGING;
		String num = (number != null) ? number : "";
		String nm = lookup(getContext(), num);
		if ((nm == null) && (lastNumber != null) && same(lastNumber, num)) nm = lastName;
		if ((nm == null) && !ringing && (lastName != null) && num.isEmpty()) nm = lastName;
		name.setText((nm != null) ? nm : (!num.isEmpty() ? num : (ringing ? "Gelen arama" : "Görüşme")));
		sub.setText(ringing ? (num.isEmpty() ? "Arıyor…" : (num + " · arıyor…")) : (num.isEmpty() ? "Görüşmede" : num));
		View av = findViewWithTag("avatar");
		if (av instanceof TextView t) {
			String s = (nm != null) ? nm.trim() : "";
			t.setText(s.isEmpty() ? "☎" : s.substring(0, 1).toUpperCase(new java.util.Locale("tr")));
		}
		actions.removeAllViews();
		if (ringing) {
			actions.addView(button("Reddet", R.drawable.yi_close, 0xFFE5484D, v -> end()), btnLp());
			actions.addView(button("Cevapla", R.drawable.yi_call, 0xFF22C55E, v -> answer()), btnLp());
		} else {
			actions.addView(button(muted ? "Sesi aç" : "Sessiz", R.drawable.yi_mic, muted ? 0xFFF5F2F6 : 0x1FFFFFFF, v -> toggleMute()), btnLp());
			actions.addView(button(speaker ? "Hoparlör açık" : "Hoparlör", R.drawable.yi_volume, speaker ? 0xFFF5F2F6 : 0x1FFFFFFF,
					v -> toggleSpeaker()), btnLp());
			actions.addView(button("Kapat", R.drawable.yi_close, 0xFFE5484D, v -> end()), btnLp());
		}
		updateTimer();
	}

	private void updateTimer() {
		if ((state == TelephonyManager.CALL_STATE_OFFHOOK) && (since > 0)) {
			long s = (SystemClock.elapsedRealtime() - since) / 1000;
			timer.setText("● Görüşme · " + String.format(java.util.Locale.ROOT, "%02d:%02d", s / 60, s % 60));
			timer.setTextColor(0xFF4ADE80);
		} else {
			timer.setText((state == TelephonyManager.CALL_STATE_RINGING) ? "Gelen arama" : "");
		}
	}

	private LinearLayout.LayoutParams btnLp() {
		LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(-2, -2);
		l.rightMargin = dp(18);
		return l;
	}

	private View button(String label, int icon, int color, OnClickListener click) {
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
		c.setImageResource(icon);
		boolean light = (color == 0xFFF5F2F6);
		c.setImageTintList(ColorStateList.valueOf(light ? 0xFF24151F : 0xFFFFFFFF));
		int p = dp(17);
		c.setPadding(p, p, p, p);
		GradientDrawable g = new GradientDrawable();
		g.setShape(GradientDrawable.OVAL);
		g.setColor(color);
		c.setBackground(g);
		b.addView(c, new LinearLayout.LayoutParams(dp(60), dp(60)));
		TextView t = text(ctx, label, 12, false, 0xB3F5F2F6);
		t.setPadding(0, dp(6), 0, 0);
		b.addView(t);
		return b;
	}

	private void toggleMute() {
		AudioManager am = getContext().getSystemService(AudioManager.class);
		if (am == null) return;
		muted = !muted;
		try {
			am.setMicrophoneMute(muted);
		} catch (Throwable ex) {
			YoldaLog.add("Mikrofon kapatılamadı: " + ex);
		}
		render();
	}

	@SuppressWarnings("deprecation")
	private void toggleSpeaker() {
		AudioManager am = getContext().getSystemService(AudioManager.class);
		if (am == null) return;
		speaker = !speaker;
		try {
			if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
				if (speaker) {
					for (AudioDeviceInfo d : am.getAvailableCommunicationDevices())
						if (d.getType() == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER) am.setCommunicationDevice(d);
				} else {
					am.clearCommunicationDevice();
				}
			} else {
				am.setSpeakerphoneOn(speaker);
			}
		} catch (Throwable ex) {
			YoldaLog.add("Hoparlör değiştirilemedi: " + ex);
		}
		render();
	}

	@SuppressLint("MissingPermission")
	private void end() {
		if (!callPermission()) return;
		try {
			TelecomManager tm = getContext().getSystemService(TelecomManager.class);
			if ((tm != null) && tm.endCall()) return;
		} catch (Throwable ex) {
			YoldaLog.add("Arama kapatılamadı: " + ex);
		}
		YoldaStyle.toast(getContext(), "Arama buradan kapatılamadı; telefondan kapat");
	}

	@SuppressLint("MissingPermission")
	private void answer() {
		if (!callPermission()) return;
		try {
			TelecomManager tm = getContext().getSystemService(TelecomManager.class);
			if (tm != null) tm.acceptRingingCall();
		} catch (Throwable ex) {
			YoldaLog.add("Arama cevaplanamadı: " + ex);
			YoldaStyle.toast(getContext(), "Arama buradan cevaplanamadı");
		}
	}

	/** Kapat / Cevapla izni: yoksa iste (araçta izin penceresi açılamaz: telefonda ver). */
	private boolean callPermission() {
		Context ctx = getContext();
		if (ctx.checkSelfPermission(Manifest.permission.ANSWER_PHONE_CALLS) == PackageManager.PERMISSION_GRANTED) return true;
		if (a.isCarActivity()) {
			YoldaStyle.toast(ctx, "Arama denetimi izni yok: telefonda Yolda'yı açıp izni ver");
			return false;
		}
		a.getAppActivity().checkPermissions(Manifest.permission.ANSWER_PHONE_CALLS);
		return false;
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
