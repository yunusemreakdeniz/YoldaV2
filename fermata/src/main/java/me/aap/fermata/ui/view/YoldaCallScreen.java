package me.aap.fermata.ui.view;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.database.Cursor;
import android.graphics.Color;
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
 * <li>Arama gelince ve sürerken önce küçük bildirim (tasarım B, 29 Ara): sol sütun varsa orada ({@link YoldaCallSide}), yoksa
 * üstte kapsül. Sayfa ve yol tarifi açık kalır; bildirime dokununca bu ekran açılır.</li>
 * <li>Gelen arama: büyük ad, Reddet · Cevapla.</li>
 * <li>Görüşmede: süre, Sessiz · Hoparlör (araçta "Telefon") · Kapat. Sessizdeyken üstte turuncu şerit.</li>
 * <li>Küçült: ekran kapanır, kartların üstünde ince şerit kalır (sessiz / kapat); şeride dokununca yeniden açılır.</li>
 * <li>Bitince: kısa "Görüşme bitti" / "Cevapsız arama" ekranı (Geri ara), 5 sn sonra kendiliğinden kapanır.</li>
 * </ul>
 * Kapat / Cevapla Android'in arama hizmetiyle (ANSWER_PHONE_CALLS izni) yapılır. Arama bitince mikrofon ve hoparlör
 * her durumda eski haline döner (sessizde kapanan arama mikrofonu kapalı bırakmasın).
 */
public final class YoldaCallScreen extends FrameLayout {
	private static final int TAG_KEY = 0x7f0b5e41;
	private static final int TAG_STRIP = 0x7f0b5e42;
	private static final long ENDED_MS = 5000;
	private static final int INK = 0xFFF4F1F6, MUTED = 0xFFC9C2D1, DIM = 0xFFA99FB4, LIGHT = 0xFFF6F1F4, PLUM = 0xFF3A1A2C, GHOST = 0x1FFFFFFF;
	static final int RED = 0xFFD93F45, GREEN = 0xFF4ADE80, GREEN_INK = 0xFF052E16;
	/** Yolda'dan aranan son kişi (giden aramada ad bilinsin). */
	@Nullable
	public static volatile String lastName, lastNumber;
	private static Object listener;
	private static int state = TelephonyManager.CALL_STATE_IDLE;
	@Nullable
	private static String number;
	private static long since;
	/** Süre bilinmiyor: görüşme Yolda dinlemeye başlamadan önce başlamış (araç sonradan bağlandı). */
	private static boolean early;
	/** Dinleme yeni kuruldu: ilk bildirilen durum yeni bir arama değil, o an süren arama olabilir. */
	private static boolean first;
	/** Bu arama Yolda'dan başlatıldı: kişi bilinir. */
	private static boolean ours;
	/** Telefonun arama bildirimindeki ad (Android 12'den beri arayanın numarası uygulamalara verilmiyor). */
	@Nullable
	private static String heard;
	/** Büyük arama ekranı açık (bildirime dokunuldu); değilse küçük bildirim. */
	private static boolean open;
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
	/** Temanın vurgusu ve tabanı (açık düğme dolgusu, halka, çubuk). */
	private final int accent, base;
	private final View dot, bar;
	private final FrameLayout avFrame;
	private final View[] rings = new View[2];
	private final android.animation.Animator[] pulses = new android.animation.Animator[2];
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
		if (a.isCarActivity()) car = new java.lang.ref.WeakReference<>(a);
		else phone = new java.lang.ref.WeakReference<>(a);
		// arama bu ekrandan önce başladı ya da sütun gelip gitti: bildirim doğru yerine (kullanıcı 29 Ara: araca binmeden
		// başlayan görüşme araçta hiç görünmüyordu)
		gone();
		Context ctx = a.getContext().getApplicationContext();
		if (listener != null) return;
		if (ctx.checkSelfPermission(Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) return;
		TelephonyManager tm = ctx.getSystemService(TelephonyManager.class);
		if (tm == null) return;
		first = true;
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
	/** Araç ekranı: bağlıyken arama ekranı orada açılır. */
	private static java.lang.ref.WeakReference<MainActivityDelegate> car = new java.lang.ref.WeakReference<>(null);
	/** Telefondaki ekran: araç ayrılınca bildirim oraya döner. */
	private static java.lang.ref.WeakReference<MainActivityDelegate> phone = new java.lang.ref.WeakReference<>(null);

	/**
	 * Arama ekranının açılacağı etkinlik: araç ekranı bağlıysa o, değilse en son açılan. Önceden hep en son açılan
	 * kullanılıyordu: araçtayken telefonda uygulama açılınca arama ekranı araçta çıkmadı (araç günlüğü 11 Ara).
	 */
	@Nullable
	private static MainActivityDelegate target() {
		MainActivityDelegate c = car.get(), p = phone.get();
		return live(c) ? c : live(p) ? p : cur.get();
	}

	private static boolean live(@Nullable MainActivityDelegate a) {
		try {
			View host = (a != null) ? a.findViewById(R.id.main_activity) : null;
			return (host != null) && host.isAttachedToWindow();
		} catch (Throwable ex) {
			return false;
		}
	}

	private static final Runnable SETTLE = () -> {
		try {
			settle();
		} catch (Throwable ex) {
			YoldaLog.add("Arama bildirimi yerleşemedi: " + ex);
		}
	};

	/** Bildirimin durduğu ekran ya da sütun değişti: sıradaki adımda yeniden yerleştir. */
	static void gone() {
		if (state == TelephonyManager.CALL_STATE_IDLE) return;
		android.os.Handler h = me.aap.utils.app.App.get().getHandler();
		h.removeCallbacks(SETTLE);
		h.post(SETTLE);
	}

	/** Süren arama yalnız bir ekranda (araç varsa araçta) ve doğru yerinde durur. Yerindeyse hiçbir şey değişmez. */
	private static void settle() {
		if (state == TelephonyManager.CALL_STATE_IDLE) return;
		MainActivityDelegate a = target();
		if (a == null) return;
		for (MainActivityDelegate o : new MainActivityDelegate[]{car.get(), phone.get(), cur.get()}) {
			if ((o == null) || (o == a)) continue;
			try {
				hideSmall(o);
				hide(o);
			} catch (Throwable ignore) { // kapanmış ekran
			}
		}
		if (!open) showSmall(a);
		else if (find(a) == null) show(a);
	}

	/** Bildirime dokunuldu: büyük arama ekranı. */
	static void open(MainActivityDelegate a) {
		open = true;
		show(a);
	}

	/** Arayan / aranan: ad, yoksa okunaklı numara, o da yoksa boş. */
	static String who(Context ctx) {
		String num = (number != null) ? number : "", nm = displayName(ctx, num);
		return (nm != null) ? nm.trim() : prettyNumber(num);
	}

	static boolean isMuted() {
		return muted;
	}

	/** Görüşme süresi; bilinmiyorsa boş. */
	static String elapsed() {
		return ((state == TelephonyManager.CALL_STATE_OFFHOOK) && (since > 0) && !early) ? clock((SystemClock.elapsedRealtime() - since) / 1000) : "";
	}

	/** Telefonun arama bildiriminden: kişinin adı ya da numarası. */
	public static void named(String s) {
		String t = s.trim();
		if (t.isEmpty() || (state == TelephonyManager.CALL_STATE_IDLE)) return;
		if (t.matches("[+0-9 ()\\-]{5,}")) {
			if (number != null) return;
			number = t;
		} else {
			if (t.length() > 60) t = t.substring(0, 60);
			if (t.equals(heard)) return;
			heard = t;
		}
		MainActivityDelegate a = target();
		if (a != null) refresh(a);
	}

	/** Test: telefon durumu değişmiş gibi (emülatörde gerçek arama yok). */
	@VisibleForTesting
	public static void simulate(MainActivityDelegate a, int st, @Nullable String phone) {
		cur = new java.lang.ref.WeakReference<>(a);
		car = new java.lang.ref.WeakReference<>(a.isCarActivity() ? a : null); // test hangi ekrandaysa orada
		if (!a.isCarActivity()) YoldaCallScreen.phone = cur;
		changed(st, phone);
	}

	/** Test: arama hiçbir ekran açık değilken değişti. {@code unknown}: Yolda dinlemeye başlamadan önce başlamış. */
	@VisibleForTesting
	public static void simulateBefore(int st, @Nullable String num, boolean unknown) {
		cur = new java.lang.ref.WeakReference<>(null);
		car = new java.lang.ref.WeakReference<>(null);
		phone = new java.lang.ref.WeakReference<>(null);
		first = unknown;
		changed(st, num);
	}

	/** Test: sütundaki bildirim ya da üstteki kapsül. */
	@Nullable
	@VisibleForTesting
	public static View smallForTest(MainActivityDelegate a) {
		YoldaRail r = a.getYoldaRail();
		return ((r != null) && (r.getCall() != null)) ? r.getCall() : findStrip(a);
	}

	@VisibleForTesting
	public static void minimizeForTest(MainActivityDelegate a) {
		minimize(a);
	}

	/** Test: şeride dokun (tamamı dokunulabilir, "Aç" düğmesi yok). */
	@VisibleForTesting
	public static void tapStripForTest(MainActivityDelegate a) {
		View s = smallForTest(a);
		if (s != null) s.performClick();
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
		MainActivityDelegate a = target();
		int prev = state;
		boolean old = first && (st == TelephonyManager.CALL_STATE_OFFHOOK);
		first = false;
		state = st;
		if ((phone != null) && !phone.isEmpty()) number = phone;
		if (st == TelephonyManager.CALL_STATE_IDLE) {
			if (prev == TelephonyManager.CALL_STATE_IDLE) return;
			boolean big = open;
			endedMissed = (prev == TelephonyManager.CALL_STATE_RINGING) && (since == 0);
			endedSecs = ((since > 0) && !early) ? (SystemClock.elapsedRealtime() - since) / 1000 : 0;
			endedNumber = number; // bilinmiyorsa boş: "Geri ara" son aranan başka kişiyi arıyordu
			endedName = (a != null) ? displayName(a.getContext(), number) : null;
			YoldaLog.add("Arama bitti: " + (endedMissed ? "cevapsız" : (endedSecs + " sn")));
			restoreAudio((a != null) ? a.getContext() : null);
			number = heard = askedFor = asked = null;
			since = 0;
			open = early = ours = false;
			if (a == null) return;
			hideSmall(a);
			if (!big) { // küçük bildirimdi: bitti ekranıyla araya girme
				endedAt = 0;
				hide(a);
				if (endedMissed) YoldaStyle.toast(a.getContext(), "Cevapsız arama" + ((endedName != null) ? (" · " + endedName) : ""));
				return;
			}
			endedAt = SystemClock.elapsedRealtime();
			show(a);
			return;
		}
		endedAt = 0;
		if ((st == TelephonyManager.CALL_STATE_OFFHOOK) && (prev != TelephonyManager.CALL_STATE_OFFHOOK)) {
			since = SystemClock.elapsedRealtime();
			early = old;
		}
		if ((st == TelephonyManager.CALL_STATE_RINGING) && (prev != st)) {
			since = 0;
			open = early = false;
		}
		if (prev == TelephonyManager.CALL_STATE_IDLE) {
			long at = YoldaCalls.callStartedAt;
			// giden arama: az önce Yolda'dan arandıysa kişi bilinir; telefondan arandıysa son aranan başka biri olabilir
			ours = (st == TelephonyManager.CALL_STATE_OFFHOOK) && (at > 0) && (SystemClock.elapsedRealtime() - at < 60_000);
			if (ours && (number == null)) number = lastNumber;
		}
		if (prev != st) {
			YoldaLog.add("Arama: " + ((st == TelephonyManager.CALL_STATE_RINGING) ? "gelen" : "görüşme") + (old ? " (önceden başlamış)" : "")
					+ ((a == null) ? " · açık ekran yok" : a.isCarActivity() ? " · araçta" : " · telefonda"));
			android.os.Handler h = me.aap.utils.app.App.get().getHandler(); // telefonun bildirimi durumdan biraz sonra gelebilir
			for (int ms : new int[]{300, 2000}) h.postDelayed(me.aap.fermata.ui.fragment.YoldaMessages::findCall, ms);
		}
		if (a == null) return;
		if (open) show(a);
		else showSmall(a);
	}

	/** Küçük bildirim: sol sütun görünüyorsa sütunda, yoksa üstte kapsül. */
	private static void showSmall(MainActivityDelegate a) {
		hide(a);
		YoldaRail r = a.getYoldaRail();
		if ((r == null) || (r.getVisibility() != VISIBLE) || (r.getParent() == null)) {
			if (r != null) r.setCall(null);
			showStrip(a);
			return;
		}
		hideStrip(a);
		boolean ringing = state == TelephonyManager.CALL_STATE_RINGING;
		YoldaCallSide s = r.getCall();
		if ((s != null) && (s.ringing == ringing)) s.update();
		else r.setCall(new YoldaCallSide(a, ringing));
	}

	private static void hideSmall(MainActivityDelegate a) {
		hideStrip(a);
		YoldaRail r = a.getYoldaRail();
		if (r != null) r.setCall(null);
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
		return smallForTest(a) != null;
	}

	private static void show(MainActivityDelegate a) {
		View host = a.findViewById(R.id.main_activity);
		if (!(host instanceof ConstraintLayout cl)) return;
		hideSmall(a);
		YoldaCallScreen v = find(a);
		if (v == null) {
			v = new YoldaCallScreen(a);
			v.setTag(TAG_KEY, Boolean.TRUE);
			ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(0, 0);
			// v5: çalışma alanında; değilse tam ekran
			int anchor = YoldaStyle.v5(a.getContext()) ? R.id.body_layout : ConstraintLayout.LayoutParams.PARENT_ID;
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
		YoldaRail r = a.getYoldaRail();
		if ((r != null) && (r.getCall() != null)) r.getCall().update();
	}

	private static void minimize(MainActivityDelegate a) {
		if (state == TelephonyManager.CALL_STATE_IDLE) {
			endedAt = 0;
			hide(a);
			return;
		}
		open = false;
		showSmall(a);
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
		// Tasarım 9-14: zemin seçili temanın ışıkları (ana ekranla aynı, opak), vurgu temanın rengi
		YoldaStyle.Theme th = YoldaStyle.current(ctx);
		accent = th.accent | 0xFF000000;
		base = th.base | 0xFF000000;
		addView(new YoldaTwin(ctx), new LayoutParams(-1, -1)); // zemin uygulamanın manzarası: ayrı levha yok
		Configuration cfg = getResources().getConfiguration();
		// geniş yatay (araç): avatar solda büyük, sağda ad ve altında düğmeler; dar / dikey: hepsi ortada alt alta
		// karar, arama ekranının gerçekten kaplayacağı alana göre (araçta v5 çalışma alanı dikeye yakın olabiliyor)
		View area = a.findViewById(YoldaStyle.v5(a.getContext()) ? R.id.body_layout : R.id.main_activity);
		float dn = getResources().getDisplayMetrics().density;
		float aw = ((area != null) && (area.getWidth() > 0)) ? area.getWidth() / dn : cfg.screenWidthDp - (YoldaStyle.v5(a.getContext()) ? 200 : 0);
		float ah = ((area != null) && (area.getHeight() > 0)) ? area.getHeight() / dn : cfg.screenHeightDp;
		wide = (aw > ah * 1.15f) && (aw >= 520);
		LinearLayout col = new LinearLayout(ctx);
		col.setOrientation(LinearLayout.VERTICAL);
		// sol sütun varken saat camı, kartlar ve Merhaba Yolda ile aynı çizgilerde
		boolean grid = a.isYoldaRailVisible() && YoldaStyle.v5(ctx);
		if (grid) col.setPadding(dp(YoldaStyle.INSET), dp(YoldaStyle.TOP + (YoldaStyle.TITLE_ROW - HEAD) / 2), dp(YoldaStyle.INSET), dp(YoldaRail.STRIP_BOTTOM_DP - YoldaStyle.BODY_BOTTOM)); // gövdenin kendi payı düşülür
		else col.setPadding(dp(16), dp(16), dp(16), dp(14));
		col.setClipChildren(false);
		col.setClipToPadding(false); // uyarı camının ışığı kenarda köşeli kesilmesin
		addView(col, new LayoutParams(-1, -1));

		LinearLayout head = new LinearLayout(ctx);
		head.setGravity(Gravity.CENTER_VERTICAL);
		dot = new View(ctx);
		GradientDrawable dg = new GradientDrawable();
		dg.setShape(GradientDrawable.OVAL);
		dg.setColor(accent);
		dot.setBackground(dg);
		LinearLayout.LayoutParams dl = new LinearLayout.LayoutParams(dp(8), dp(8));
		dl.rightMargin = dp(10);
		LinearLayout state = new LinearLayout(ctx); // durum ve süre tek kapsülde: saat camının eşi
		state.setGravity(Gravity.CENTER_VERTICAL);
		state.setPadding(dp(18), 0, dp(18), 0);
		state.setBackground(capsule());
		state.setTag("arama_baslik");
		state.addView(dot, dl);
		cap = text(ctx, "", 13, true, accent);
		cap.setLetterSpacing(0.14f);
		cap.setSingleLine(true);
		cap.setEllipsize(TextUtils.TruncateAt.END);
		state.addView(cap, new LinearLayout.LayoutParams(-2, -2, 1f)); // sığmazsa süre değil durum kısalır
		timer = text(ctx, "", 18, true, INK);
		timer.setFontFeatureSettings("tnum");
		timer.setSingleLine(true);
		timer.setGravity(Gravity.CENTER);
		timer.setPadding(dp(12), 0, 0, 0);
		state.addView(timer, new LinearLayout.LayoutParams(-2, -2));
		FrameLayout left = new FrameLayout(ctx);
		left.addView(state, new FrameLayout.LayoutParams(-2, dp(HEAD)));
		head.addView(left, new LinearLayout.LayoutParams(0, -2, 1f));
		minBtn = pill(ctx, R.drawable.yi_down, "Küçült", v -> minimize(a));
		minBtn.setContentDescription("Arama ekranını küçült");
		LinearLayout.LayoutParams hl = new LinearLayout.LayoutParams(-2, dp(HEAD));
		hl.leftMargin = dp(12);
		head.addView(minBtn, hl);
		col.addView(head, new LinearLayout.LayoutParams(-1, -2));

		banner = text(ctx, "Mikrofon kapalı · seni duymuyor", 16, true, INK);
		banner.setGravity(Gravity.CENTER_VERTICAL);
		banner.setPadding(dp(16), 0, dp(16), 0);
		banner.setSingleLine(true);
		banner.setEllipsize(TextUtils.TruncateAt.END);
		banner.setBackground(new YoldaFrost(ctx, 0xFFFDBA74, 23, 1f)); // renk kutuyu boyamaz: ışıkta ve kenarda
		banner.setVisibility(GONE);
		banner.setAccessibilityLiveRegion(ACCESSIBILITY_LIVE_REGION_POLITE);
		LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(-1, dp(46));
		bl.topMargin = dp(12);
		col.addView(banner, bl);

		// buzlu cam panel: kişi ve düğmeler
		LinearLayout panel = new LinearLayout(ctx);
		panel.setOrientation(wide ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
		panel.setGravity(wide ? Gravity.CENTER_VERTICAL : Gravity.CENTER);
		panel.setPadding(dp(wide ? 28 : 20), dp(18), dp(wide ? 28 : 20), dp(18));
		YoldaGlass.paint(panel, YoldaOne.page(ctx)); // iç sayfaların camı: manzara bulanık geçer, yazı okunur
		panel.setTag("arama_cami");
		panel.setClipChildren(false);
		int as = wide ? dp(Math.max(96, Math.min(168, (cfg.screenHeightDp - 190) * 0.75f))) : dp(116);
		FrameLayout av = new FrameLayout(ctx);
		avFrame = av;
		av.setClipChildren(false);
		for (int i = 0; i < 2; i++) { // gelen aramada avatarın çevresinden yayılan halka
			View r = new View(ctx);
			r.setBackground(ringShape((accent & 0x00FFFFFF) | 0x99000000));
			r.setVisibility(INVISIBLE);
			r.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
			av.addView(r, new LayoutParams(-1, -1));
			rings[i] = r;
		}
		GradientDrawable ag = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
				new int[]{mix(.52f), mix(.20f)}); // dolu: manzaranın yolu harfin arkasından geçmesin
		ag.setShape(GradientDrawable.OVAL);
		ag.setStroke(dp(3), (accent & 0x00FFFFFF) | 0x59000000);
		FrameLayout circle = new FrameLayout(ctx);
		YoldaGlass.paintSoft(circle, ag);
		avatar = text(ctx, "", wide ? 48 : 40, true, INK);
		avatar.setGravity(Gravity.CENTER);
		circle.addView(avatar, new LayoutParams(-1, -1));
		avatarIcon = new ImageView(ctx);
		avatarIcon.setImageResource(R.drawable.yi_call);
		avatarIcon.setImageTintList(ColorStateList.valueOf(INK));
		int ip = Math.round(as * 0.3f);
		avatarIcon.setPadding(ip, ip, ip, ip);
		circle.addView(avatarIcon, new LayoutParams(-1, -1));
		av.addView(circle, new LayoutParams(-1, -1));
		av.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
		panel.addView(av, new LinearLayout.LayoutParams(as, as));

		LinearLayout info = new LinearLayout(ctx);
		info.setOrientation(LinearLayout.VERTICAL);
		info.setGravity(wide ? Gravity.START : Gravity.CENTER_HORIZONTAL);
		name = text(ctx, "", wide ? 36 : 30, true, INK);
		name.setSingleLine(true);
		name.setEllipsize(TextUtils.TruncateAt.END);
		if (!wide) name.setGravity(Gravity.CENTER_HORIZONTAL);
		info.addView(name, new LinearLayout.LayoutParams(-1, -2));
		sub = text(ctx, "", wide ? 18 : 16, false, 0xC7FFFFFF);
		sub.setSingleLine(true);
		sub.setEllipsize(TextUtils.TruncateAt.END);
		sub.setPadding(0, dp(4), 0, 0);
		if (!wide) sub.setGravity(Gravity.CENTER_HORIZONTAL);
		info.addView(sub, new LinearLayout.LayoutParams(-1, -2));
		actions = new LinearLayout(ctx);
		actions.setGravity(wide ? Gravity.START : Gravity.CENTER_HORIZONTAL);
		LinearLayout.LayoutParams al = new LinearLayout.LayoutParams(-1, -2);
		al.topMargin = dp(wide ? 16 : 22);
		info.addView(actions, al);
		LinearLayout.LayoutParams il = wide ? new LinearLayout.LayoutParams(0, -2, 1f) : new LinearLayout.LayoutParams(-1, -2);
		if (wide) il.leftMargin = dp(32);
		else il.topMargin = dp(18);
		panel.addView(info, il);
		LinearLayout.LayoutParams pl = new LinearLayout.LayoutParams(-1, 0, 1f);
		pl.topMargin = dp(12);
		col.addView(panel, pl);

		// bitti ekranında kalan süre çubuğu (temanın renginde)
		bar = new View(ctx);
		bar.setBackground(fill(accent, 0, 3));
		bar.setPivotX(0);
		bar.setVisibility(GONE);
		LinearLayout.LayoutParams brl = new LinearLayout.LayoutParams(-1, dp(5));
		brl.topMargin = dp(10);
		col.addView(bar, brl);

		hint = text(ctx, "", 14, false, 0xB3FFFFFF);
		hint.setSingleLine(true);
		hint.setEllipsize(TextUtils.TruncateAt.END);
		hint.setPadding(0, dp(6), 0, 0);
		col.addView(hint, new LinearLayout.LayoutParams(-1, -2));
		post(tick);
	}

	/** Üst satırın boyu: saat camıyla aynı. */
	private static final int HEAD = 48;

	/** Temanın tabanından vurgusuna {@code k} kadar. */
	private int mix(float k) {
		return me.aap.fermata.ui.fragment.YoldaKokpitPalette.blend(base, accent, k) | 0xFF000000;
	}

	/** Üst satırın kapsülü: saat camının eşi. */
	private android.graphics.drawable.Drawable capsule() {
		GradientDrawable g = YoldaOne.page(getContext());
		g.setCornerRadius(dp(999));
		return YoldaGlass.wrap(getContext(), g);
	}

	/** Dolgu / çerçeve: köşe yarıçapı dp (999: hap / daire). */
	private android.graphics.drawable.Drawable fill(int color, int stroke, int radiusDp) {
		return fill(color, stroke, radiusDp, 1);
	}

	private android.graphics.drawable.Drawable fill(int color, int stroke, int radiusDp, int strokeDp) {
		GradientDrawable g = new GradientDrawable();
		if (radiusDp >= 999) g.setShape(GradientDrawable.OVAL);
		else g.setCornerRadius(dp(radiusDp));
		g.setColor(color);
		if (stroke != 0) g.setStroke(Math.max(1, dp(strokeDp)), stroke);
		return (radiusDp < 10) ? g : YoldaGlass.wrap(getContext(), g); // ince çubuk düz kalır
	}

	/** Yalnız çerçeve: gelen arama halkası. */
	private GradientDrawable ringShape(int color) {
		GradientDrawable g = new GradientDrawable();
		g.setShape(GradientDrawable.OVAL);
		g.setColor(0);
		g.setStroke(Math.max(1, dp(2)), color);
		return g;
	}

	/** Gelen aramada halka dalgası; başka durumda durur. */
	private void pulse(boolean on) {
		for (int i = 0; i < rings.length; i++) {
			View r = rings[i];
			if (pulses[i] != null) {
				pulses[i].cancel();
				pulses[i] = null;
			}
			r.setVisibility(on ? VISIBLE : INVISIBLE);
			if (!on) continue;
			android.animation.ObjectAnimator an = android.animation.ObjectAnimator.ofPropertyValuesHolder(r,
					android.animation.PropertyValuesHolder.ofFloat(SCALE_X, 1f, 1.45f),
					android.animation.PropertyValuesHolder.ofFloat(SCALE_Y, 1f, 1.45f),
					android.animation.PropertyValuesHolder.ofFloat(ALPHA, 0.7f, 0f));
			an.setDuration(2400);
			an.setStartDelay(i * 1200L);
			an.setRepeatCount(android.animation.ValueAnimator.INFINITE);
			an.start();
			pulses[i] = an;
		}
	}

	@Override
	protected void onDetachedFromWindow() {
		super.onDetachedFromWindow();
		pulse(false);
		gone();
	}

	private void render() {
		boolean ended = (state == TelephonyManager.CALL_STATE_IDLE) && (endedAt > 0);
		boolean ringing = state == TelephonyManager.CALL_STATE_RINGING;
		Context ctx = getContext();
		String num = ended ? ((endedNumber != null) ? endedNumber : "") : ((number != null) ? number : "");
		String nm = ended ? endedName : displayName(ctx, num);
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
		int n = ended ? (((endedNumber != null) && !endedNumber.isEmpty()) ? 2 : 1) : (ringing ? 2 : 3);
		int[] fit = fit(n, ringing, muted && !ended && !ringing, ended);
		int big = fit[0], mid = fit[0];
		pulse(ringing);
		bar.animate().cancel();
		bar.setVisibility(ended ? VISIBLE : GONE);
		if (ended) {
			cap.setText(endedMissed ? "CEVAPSIZ ARAMA" : "GÖRÜŞME BİTTİ");
			cap.setTextColor(endedMissed ? 0xFFFDBA74 : accent);
			long left = Math.max(500, ENDED_MS - (SystemClock.elapsedRealtime() - endedAt));
			bar.setScaleX(left / (float) ENDED_MS);
			bar.animate().scaleX(0f).setDuration(left).setInterpolator(new android.view.animation.LinearInterpolator()).start();
			sub.setText(endedMissed ? (numLine.isEmpty() ? "Cevapsız" : numLine) : spoken(endedSecs));
			hint.setText("Birazdan kendiliğinden kapanır");
			hint.setVisibility(VISIBLE);
			dot.setVisibility(GONE);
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
			cap.setTextColor(accent);
			dot.setVisibility(VISIBLE);
			sub.setText(numLine.isEmpty() ? "Arıyor…" : numLine);
			hint.setVisibility(GONE); // boş satır camı aşağıdaki çizgiden yukarıda bitiriyordu
			minBtn.setVisibility(VISIBLE);
			actions.addView(button("Reddet", R.drawable.yi_call, RED, 0xFFFFFFFF, true, big, v -> end()));
			actions.addView(button("Cevapla", R.drawable.yi_call, GREEN, GREEN_INK, false, big, v -> answer()));
		} else {
			cap.setText("GÖRÜŞMEDE");
			cap.setTextColor(accent);
			dot.setVisibility(VISIBLE);
			boolean car = a.isCarActivity();
			sub.setText(!numLine.isEmpty() ? numLine : (speaker ? "Telefon hoparlöründen" : (car ? "Araç hoparlöründen" : "Görüşmede")));
			hint.setVisibility(GONE); // boş satır camı aşağıdaki çizgiden yukarıda bitiriyordu
			minBtn.setVisibility(VISIBLE);
			actions.addView(button(muted ? "Sesi aç" : "Sessiz", R.drawable.yi_mic, muted ? accent : GHOST, muted ? base : INK,
					false, mid, v -> toggleMute(a)));
			actions.addView(button(car ? (speaker ? "Araca al" : "Telefon") : "Hoparlör",
					R.drawable.yi_volume, speaker ? accent : GHOST, speaker ? base : INK, false, mid, v -> toggleSpeaker(a)));
			actions.addView(button("Kapat", R.drawable.yi_call, RED, 0xFFFFFFFF, true, mid, v -> end()));
		}
		banner.setVisibility((muted && !ended && !ringing) ? VISIBLE : GONE);
		updateTimer();
	}

	/**
	 * Düğme ve avatar boyutu kalan alana göre (px): {düğme, avatar; avatar 0 ise gizli}. Araçta kısa / dar çalışma
	 * alanında da düğmeler panelden taşmasın.
	 */
	private int[] fit(int n, boolean big, boolean banner, boolean ended) {
		float d = getResources().getDisplayMetrics().density;
		int w = getWidth(), h = getHeight();
		if ((w <= 0) || (h <= 0)) {
			View area = a.findViewById(YoldaStyle.v5(a.getContext()) ? R.id.body_layout : R.id.main_activity);
			if (area != null) {
				w = area.getWidth();
				h = area.getHeight();
			}
		}
		if ((w <= 0) || (h <= 0)) return new int[]{dp(big ? 76 : 68), dp(wide ? 140 : 104)};
		float W = w / d - 48 - (wide ? 56 : 40); // panelin iç genişliği
		float H = h / d - 30 - HEAD - 12 - 36 - (banner ? 58 : 0) - (ended ? 43 : 0); // panelin iç yüksekliği
		float base = wide ? (big ? 88 : 72) : (big ? 76 : 68);
		float b, av;
		if (wide) {
			av = Math.max(72, Math.min(168, H));
			b = Math.min(base, (W - av - 32) / n - 22);
			b = Math.min(b, H - 72 - 16 - 30); // ad + alt yazı, aralık, düğme yazısı
		} else {
			b = Math.min(base, W / n - 20);
			b = Math.min(b, Math.max(48, H - 72 - 22 - 30 - 18 - 56));
			av = Math.min(116, H - 72 - 22 - (b + 30) - 18);
			if (av < 56) av = 0; // yer yok: avatar gizlenir, ad ve düğmeler kalır
		}
		b = Math.max(48, b); // araçta en küçük dokunma alanı
		int avPx = Math.round(av * d);
		avFrame.setVisibility((avPx > 0) ? VISIBLE : GONE);
		if (avPx > 0) {
			ViewGroup.LayoutParams lp = avFrame.getLayoutParams();
			if ((lp != null) && (lp.width != avPx)) {
				lp.width = lp.height = avPx;
				avFrame.setLayoutParams(lp);
				avatar.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, avPx * 0.4f);
				int ip = Math.round(avPx * 0.3f);
				avatarIcon.setPadding(ip, ip, ip, ip);
			}
		}
		// dar başlıkta "Küçült" yalnız simge: etiket ve süre sığsın
		if (minBtn instanceof TextView mt) {
			boolean narrow = w / d < 420;
			mt.setText(narrow ? "" : "Küçült");
			mt.setPadding(dp(narrow ? 15 : 14), 0, dp(narrow ? 15 : 18), 0);
			mt.setCompoundDrawablePadding(narrow ? 0 : dp(6));
		}
		return new int[]{Math.round(b * d), avPx};
	}

	@Override
	protected void onSizeChanged(int w, int h, int ow, int oh) {
		super.onSizeChanged(w, h, ow, oh);
		if ((w != ow) || (h != oh)) post(this::render); // ilk yerleşimde gerçek boyutla yeniden ölç
	}

	private void updateTimer() {
		String t = elapsed();
		if (!t.isEmpty()) {
			timer.setText(t);
			timer.setVisibility(VISIBLE);
		} else {
			timer.setText("");
			timer.setVisibility(GONE);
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

	/** Süresi bilinmeyen (araca binmeden başlamış) görüşmede süre uydurulmaz. */
	private static String spoken(long s) {
		return (s > 0) ? (duration(s) + " konuşuldu") : "Görüşme kapandı";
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

	/** Üstte kapsül var mı (sütundaki bildirim sayılmaz: yer kaplamaz). */
	public static boolean stripShown(MainActivityDelegate a) {
		return findStrip(a) != null;
	}

	private static void showStrip(MainActivityDelegate a) {
		View host = a.findViewById(R.id.main_activity);
		if (!(host instanceof ConstraintLayout cl)) return;
		Strip s = findStrip(a);
		if (s == null) {
			s = new Strip(a);
			s.setTag(TAG_STRIP, Boolean.TRUE);
			ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT);
			int anchor = YoldaStyle.v5(a.getContext()) ? R.id.body_layout : ConstraintLayout.LayoutParams.PARENT_ID;
			lp.startToStart = lp.endToEnd = lp.topToTop = anchor;
			if (s.flat) aside(a, s, lp); // geniş ekran, sütun gizli: sayfanın üstünde küçük kapsül
			else {
				// v5: ana sayfanın düğme çubuğunu kenarlarıyla birlikte örter (sağdan ucu görünüyordu), karta değmez
				lp.leftMargin = lp.rightMargin = s.dp(YoldaStyle.v5(a.getContext()) ? 6 : 10);
				lp.topMargin = s.dp(YoldaStyle.v5(a.getContext()) ? 5 : 10); // altındaki başlık camının tepesi görünüyordu
			}
			s.setElevation(s.dp(30));
			cl.addView(s, lp);
			cl.setClipChildren(false); // yeşil ışık kutu biçiminde kesiliyordu
			YoldaIdleClock.setTopSpace(cl, s.dp(s.flat ? (YoldaStyle.TOP + YoldaStyle.TITLE_ROW + YoldaStyle.GAP) : 76)); // şerit kadranın tepesini kesiyordu
			me.aap.fermata.ui.fragment.NavFragment.callChanged(a);
			s.arrive();
		} else moved(a);
		s.render();
	}

	private static final int SMALL_DP = 270;

	/** Küçük kapsülün yeri: yol tarifi sürerken dönüş kartı ile sağdaki düğmelerin arası, başka sayfada üstte ortada. */
	private static boolean aside(MainActivityDelegate a, Strip s, ConstraintLayout.LayoutParams lp) {
		int[] g = me.aap.fermata.ui.fragment.NavFragment.callGap(a);
		View body = a.findViewById(R.id.body_layout);
		int all = (body != null) ? body.getWidth() : 0;
		int l = (g != null) ? g[0] : s.dp(YoldaStyle.INSET), r = (g != null) ? g[1] : l,
				t = (g != null) ? (g[2] - s.dp(1)) : s.dp(YoldaStyle.TOP + (YoldaStyle.TITLE_ROW - HEAD) / 2f - 1);
		int want = s.dp((state == TelephonyManager.CALL_STATE_RINGING) ? 300 : SMALL_DP); // iki geniş düğme
		int w = (all > 0) ? Math.min(want, all - l - r) : want, h = s.dp(HEAD + 2);
		if ((lp.width == w) && (lp.height == h) && (lp.leftMargin == l) && (lp.rightMargin == r) && (lp.topMargin == t)) return false;
		lp.width = w;
		lp.height = h;
		lp.leftMargin = l;
		lp.rightMargin = r;
		lp.topMargin = t;
		return true;
	}

	/** Sayfanın düzeni değişti (yol tarifi başladı, bitti): kapsül boş yere kayar. */
	public static void moved(MainActivityDelegate a) {
		Strip s = findStrip(a);
		if ((s != null) && s.flat && (s.getLayoutParams() instanceof ConstraintLayout.LayoutParams lp) && aside(a, s, lp)) s.setLayoutParams(lp);
	}

	private static void hideStrip(MainActivityDelegate a) {
		Strip s = findStrip(a);
		if (s == null) return;
		s.setTag(TAG_STRIP, null);
		s.removeCallbacks(s.tick);
		if (s.getParent() instanceof ViewGroup g) {
			g.removeView(s);
			YoldaIdleClock.setTopSpace(g, 0);
			YoldaIdleClock.clipHost(a);
			me.aap.fermata.ui.fragment.NavFragment.callChanged(a);
		}
	}

	/** Konuşma sürüyor: süre yazısının solunda usulca oynayan dört çizgi (sessizken düz). */
	static final class Talk extends View {
		private final android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
		private final float d = getResources().getDisplayMetrics().density;
		boolean quiet;

		Talk(Context ctx) {
			super(ctx);
			p.setStrokeCap(android.graphics.Paint.Cap.ROUND);
			p.setStrokeWidth(2.4f * d);
			setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
		}

		@Override
		protected void onDraw(@androidx.annotation.NonNull android.graphics.Canvas c) {
			float step = 4.6f * d, x = 2 * d, m = getHeight() / 2f, t = (SystemClock.uptimeMillis() % 1_000_000) / 1000f;
			boolean go = !quiet && !YoldaMotion.still();
			p.setColor(quiet ? 0xFFFDBA74 : GREEN);
			for (int i = 0; i < 4; i++, x += step) {
				float k = quiet ? 0 : go ? (float) Math.abs(Math.sin(t * (2.3f + i * .7f) + i * 1.9f)) : (.3f + .2f * (i % 2));
				float h = (1.2f + 4.2f * k) * d;
				c.drawLine(x, m - h, x, m + h, p);
			}
			if (go && isShown()) postInvalidateDelayed(YoldaMotion.pause(66));
		}
	}

	/** Küçültülmüş arama: kartların üstünde tek satır (kim, süre, sessiz, kapat / reddet, cevapla); dokununca açılır. */
	private static final class Strip extends LinearLayout {
		private final MainActivityDelegate a;
		private final TextView name, time;
		private final LinearLayout btns;
		private final View ring;
		private final TextView letter;
		private final View phone;
		private final Talk talk;
		/** Sol sütunun yanında: tek satır, saat camıyla aynı boy. */
		private final boolean flat;
		@Nullable
		private android.animation.Animator beat;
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
			flat = YoldaStyle.v5(ctx) && a.isYoldaRailVisible();
			if (flat) setPadding(dp(4), 0, dp(4), 0);
			else setPadding(dp(8), dp(8), dp(8), dp(8));
			// Tasarım 12: şeridin tamamı dokunulabilir → arama ekranı ("Aç" düğmesi yok)
			setClickable(true);
			setFocusable(true);
			setOnClickListener(v -> {
				YoldaStyle.haptic(v);
				open(a);
			});
			setBackground(new YoldaFrost(ctx, GREEN, 40, 0)); // saat camının eşi: yeşil yalnız avatarda ve ses çizgilerinde (kullanıcı 29 Ara: daha güzel olsun)
			setClipChildren(false);
			// solda atan yeşil telefon: arama sürüyor
			FrameLayout ph = new FrameLayout(ctx);
			ph.setClipChildren(false);
			ring = new View(ctx);
			GradientDrawable rg = new GradientDrawable();
			rg.setShape(GradientDrawable.OVAL);
			rg.setStroke(dp(2), 0x994ADE80);
			ring.setBackground(rg);
			ph.addView(ring, new FrameLayout.LayoutParams(-1, -1));
			ImageView pi = new ImageView(ctx);
			pi.setImageResource(R.drawable.yi_call);
			pi.setImageTintList(ColorStateList.valueOf(GREEN_INK));
			int pp = dp(flat ? 10 : 12);
			pi.setPadding(pp, pp, pp, pp);
			GradientDrawable pg = new GradientDrawable();
			pg.setShape(GradientDrawable.OVAL);
			pg.setColor(GREEN);
			pi.setBackground(pg);
			ph.addView(pi, new FrameLayout.LayoutParams(-1, -1));
			phone = pi;
			letter = label(ctx, flat ? 18 : 21, true, GREEN_INK);
			letter.setGravity(Gravity.CENTER);
			letter.setIncludeFontPadding(false);
			ph.addView(letter, new FrameLayout.LayoutParams(-1, -1));
			ph.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
			LayoutParams phl = new LayoutParams(dp(flat ? 40 : 48), dp(flat ? 40 : 48));
			addView(ph, phl);
			LinearLayout info = new LinearLayout(ctx);
			info.setOrientation(VERTICAL);
			info.setPadding(dp(12), 0, dp(6), 0);
			name = label(ctx, 17, true, INK);
			name.setSingleLine(false);
			name.setMaxLines(1);
			// araç şeridinde numara "0532 123 4…" diye kesiliyordu (numaranın yarısı işe yaramaz): 11-17 sp küçülür
			androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(name, 11, 17, 1,
					android.util.TypedValue.COMPLEX_UNIT_SP);
			time = label(ctx, 14, true, 0xCCFFFFFF);
			time.setFontFeatureSettings("tnum");
			if (flat) { // ad ve altında süre: uzun ad kesilmesin
				time.setTextSize(13);
				time.setIncludeFontPadding(false);
				name.setIncludeFontPadding(false);
				name.setGravity(Gravity.CENTER_VERTICAL);
				info.addView(name, new LayoutParams(-1, dp(23)));
			} else info.addView(name);
			LinearLayout low = new LinearLayout(ctx);
			low.setGravity(Gravity.CENTER_VERTICAL);
			talk = new Talk(ctx);
			LayoutParams wl = new LayoutParams(dp(18), dp(14));
			wl.rightMargin = dp(6);
			low.addView(talk, wl);
			low.addView(time);
			info.addView(low);
			addView(info, new LayoutParams(0, -2, 1f));
			btns = new LinearLayout(ctx);
			btns.setGravity(Gravity.CENTER_VERTICAL);
			addView(btns, new LayoutParams(-2, -2));
			post(tick);
		}

		@Override
		protected void onAttachedToWindow() {
			super.onAttachedToWindow();
			android.animation.ObjectAnimator an = android.animation.ObjectAnimator.ofPropertyValuesHolder(ring,
					android.animation.PropertyValuesHolder.ofFloat(SCALE_X, 1f, 1.5f),
					android.animation.PropertyValuesHolder.ofFloat(SCALE_Y, 1f, 1.5f),
					android.animation.PropertyValuesHolder.ofFloat(ALPHA, 0.8f, 0f));
			an.setDuration(2000);
			an.setRepeatCount(android.animation.ValueAnimator.INFINITE);
			an.start();
			beat = an;
		}

		@Override
		protected void onDetachedFromWindow() {
			super.onDetachedFromWindow();
			if (beat != null) beat.cancel();
			beat = null;
			gone();
		}

		/** Üstten yumuşakça iner. */
		void arrive() {
			if (YoldaMotion.still()) return;
			setAlpha(0f);
			setTranslationY(-dp(18));
			animate().alpha(1f).translationY(0f).setDuration(260).setInterpolator(new android.view.animation.DecelerateInterpolator(1.8f)).start();
		}

		private TextView label(Context ctx, float size, boolean bold, int color) {
			TextView t = YoldaKit.whole(new TextView(ctx));
			t.setTextSize(size);
			t.setTextColor(color);
			if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
			t.setSingleLine(true);
			t.setEllipsize(TextUtils.TruncateAt.END);
			return t;
		}

		/** Dikey telefon: kapsülde ada ve süreye az yer kalır (sessizliği yanan mikrofon düğmesi gösterir). */
		private boolean slim() {
			return getResources().getConfiguration().screenWidthDp < 480;
		}

		void render() {
			boolean ringing = state == TelephonyManager.CALL_STATE_RINGING;
			String init = who(getContext()), shown = !init.isEmpty() ? init : (ringing ? "Gelen arama" : "Görüşme");
			int sp = init.indexOf(' ');
			boolean first = (flat || slim()) && (sp > 1) && (init.length() > (flat ? 10 : 13)) && Character.isLetter(init.charAt(0)); // küçük kapsülde yalnız ilk ad
			name.setText(first ? init.substring(0, sp) : shown);
			boolean known = !init.isEmpty() && Character.isLetter(init.charAt(0));
			letter.setText(known ? init.substring(0, 1).toUpperCase(new java.util.Locale("tr")) : "");
			phone.setVisibility(VISIBLE);
			((ImageView) phone).setImageAlpha(known ? 0 : 255);
			talk.setVisibility(ringing ? GONE : VISIBLE);
			talk.quiet = muted;
			talk.invalidate();
			setContentDescription("Arama ekranını aç: " + shown);
			btns.removeAllViews();
			if (ringing) {
				btns.addView(round(R.drawable.yi_call, RED, 0xFFFFFFFF, true, "Reddet", v -> endCall(a)));
				btns.addView(round(R.drawable.yi_call, GREEN, GREEN_INK, false, "Cevapla", v -> answerCall(a)));
			} else {
				btns.addView(round(R.drawable.yi_mic, muted ? LIGHT : 0x24FFFFFF, muted ? PLUM : INK, false,
						muted ? "Sesi aç" : "Sessiz", v -> toggleMute(a)));
				btns.addView(round(R.drawable.yi_call, RED, 0xFFFFFFFF, true, "Kapat", v -> endCall(a)));
			}
			updateTime();
		}

		private void updateTime() {
			if (state == TelephonyManager.CALL_STATE_RINGING) {
				time.setText("Seni arıyor");
				time.setTextColor(0xCCFFFFFF);
			} else {
				String t = elapsed();
				time.setText(t.isEmpty() ? (muted ? "Sessiz" : "Görüşmede") : (t + ((muted && !flat && !slim()) ? " · sessiz" : "")));
				time.setTextColor(muted ? 0xFFFDBA74 : 0xCCFFFFFF);
			}
		}

		private View round(int icon, int bg, int fg, boolean hang, String label, OnClickListener click) {
			ImageView b = new ImageView(getContext());
			b.setImageDrawable(YoldaCallScreen.icon(getContext(), icon, hang));
			b.setImageTintList(ColorStateList.valueOf(fg));
			int p = dp(12);
			b.setPadding(p, p, p, p);
			GradientDrawable g = new GradientDrawable();
			boolean wide = (bg == RED) || (bg == GREEN); // kapat ve cevapla daha geniş: sürerken kolay bulunsun
			if (wide) g.setCornerRadius(dp(40));
			else g.setShape(GradientDrawable.OVAL);
			g.setColor(bg);
			if (Color.alpha(bg) < 0x80) g.setStroke(Math.max(1, dp(1)), 0x4DFFFFFF);
			// dokunma alanı 48 dp, görünen daire şeridin içinde kalır (kenarına biniyordu)
			b.setBackground(flat ? new android.graphics.drawable.InsetDrawable(g, dp(4)) : g);
			b.setPadding(p, p, p, p);
			b.setContentDescription(label);
			b.setClickable(true);
			b.setFocusable(true);
			b.setOnClickListener(v -> {
				YoldaStyle.haptic(v);
				click.onClick(v);
			});
			LayoutParams l = new LayoutParams(dp(wide ? 64 : 48), dp(48));
			l.leftMargin = dp(flat ? 2 : 6);
			b.setLayoutParams(l);
			return b;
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
		t.setBackground(capsule());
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
		c.setBackground(fill(color, (color == GHOST) ? 0x29FFFFFF : 0, 999)); // boş düğme buzlu cam, çerçeveli
		c.setElevation((color == GHOST) ? 0 : dp(6));
		c.setOutlineProvider(android.view.ViewOutlineProvider.BACKGROUND);
		c.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
		LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(size, size);
		cl.gravity = Gravity.CENTER_HORIZONTAL;
		b.addView(c, cl);
		TextView t = text(ctx, label, 14, true, 0xD9FFFFFF);
		t.setPadding(0, dp(8), 0, 0);
		t.setGravity(Gravity.CENTER_HORIZONTAL);
		t.setSingleLine(true);
		t.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
		// yazı dairenin tam altında ortalı (dikey LinearLayout varsayılanı tam genişlik + sola hizalıydı)
		LinearLayout.LayoutParams tl = new LinearLayout.LayoutParams(-2, -2);
		tl.gravity = Gravity.CENTER_HORIZONTAL;
		b.addView(t, tl);
		LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(-2, -2);
		if (wide) l.rightMargin = dp(22); // sola hizalı sıra: ilk düğme adla aynı hizada
		else l.leftMargin = l.rightMargin = dp(8);
		b.setMinimumWidth(size);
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
	static void endCall(MainActivityDelegate a) {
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
	static void answerCall(MainActivityDelegate a) {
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

	/** Rehberdeki ad; yoksa telefonun arama bildirimindeki ad; yoksa az önce Yolda'dan aranan kişinin adı. */
	@Nullable
	private static String displayName(Context ctx, @Nullable String num) {
		String n = (num != null) ? num : "";
		if (!n.equals(askedFor)) { // rehbere her çizimde yeniden bakılmasın
			asked = lookup(ctx, n);
			askedFor = n;
		}
		String nm = asked;
		if ((nm == null) && (lastNumber != null) && same(lastNumber, n)) nm = lastName;
		if (nm == null) nm = heard;
		if ((nm == null) && ours && n.isEmpty()) nm = lastName;
		return nm;
	}

	@Nullable
	private static String askedFor, asked;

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
		TextView v = YoldaKit.whole(new TextView(ctx));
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
