package me.aap.fermata.ui.fragment;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Typeface;
import android.os.BatteryManager;
import android.os.Bundle;
import android.provider.Settings;
import android.telephony.SignalStrength;
import android.telephony.TelephonyManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import me.aap.fermata.R;
import me.aap.fermata.ui.view.YoldaKit;
import me.aap.fermata.ui.view.YoldaStyle;

/**
 * Telefon durumu sayfası (kartına dokununca): pil ve şarj, bağlantı (Wi-Fi / mobil) ve sinyal, bu ayki mobil
 * veri ve sınırı (Kapalı, 1, 2, 5, 10, 20 GB; aşıldıysa "Devam et"), hızlı ayarlar (Wi-Fi, İnternet, Bluetooth,
 * Ses, Rahatsız etmeyin, Pil tasarrufu). Android sistem ayarlarını yalnız kendi panelleriyle açar.
 */
public class StatusFragment extends MainActivityFragment {
	static final int[] LIMITS_MB = {0, 1024, 2048, 5120, 10240, 20480};
	private FrameLayout root;
	private YoldaStyle.Theme t;

	@Override
	public int getFragmentId() {
		return R.id.yolda_status_fragment;
	}

	@Override
	public CharSequence getTitle() {
		return "Telefon durumu";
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

	/** Pil yüzdesi (bilinmiyorsa -1) ve şarj oluyor mu. */
	static int[] battery(Context ctx) {
		try {
			Intent b = ctx.getApplicationContext().registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
			if (b == null) return new int[]{-1, 0};
			int lv = b.getIntExtra(BatteryManager.EXTRA_LEVEL, -1), sc = b.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
			int st = b.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
			boolean ch = (st == BatteryManager.BATTERY_STATUS_CHARGING) || (st == BatteryManager.BATTERY_STATUS_FULL);
			return new int[]{(lv < 0) ? -1 : (lv * 100 / Math.max(1, sc)), ch ? 1 : 0};
		} catch (Throwable ex) {
			return new int[]{-1, 0};
		}
	}

	/** Dar kutu için kısa ad: "Mobil veri" -> "Mobil", "Bağlantı yok" -> "Yok" (kutuda kesiliyordu). */
	static String shortNet(String net) {
		if ("Mobil veri".equals(net)) return "Mobil";
		if ("Bağlantı yok".equals(net)) return "Yok";
		return net;
	}

	/** "Wi-Fi", "Mobil veri", "Bağlantı yok". */
	static String network(Context ctx) {
		try {
			android.net.ConnectivityManager cm = ctx.getSystemService(android.net.ConnectivityManager.class);
			android.net.Network n = cm.getActiveNetwork();
			android.net.NetworkCapabilities c = (n != null) ? cm.getNetworkCapabilities(n) : null;
			if (c == null) return "Bağlantı yok";
			if (c.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI)) return "Wi-Fi";
			if (c.hasTransport(android.net.NetworkCapabilities.TRANSPORT_CELLULAR)) return "Mobil veri";
			return "Bağlı";
		} catch (Throwable ex) {
			return "Bilinmiyor";
		}
	}

	/** Sinyal 0-4 (bilinmiyorsa -1). */
	static int signal(Context ctx) {
		try {
			TelephonyManager tm = ctx.getSystemService(TelephonyManager.class);
			SignalStrength s = (android.os.Build.VERSION.SDK_INT >= 28) ? tm.getSignalStrength() : null;
			return (s != null) ? s.getLevel() : -1;
		} catch (Throwable ex) {
			return -1;
		}
	}

	/** Kartın ve sesli yanıtın kısa satırı. */
	static String line(Context ctx) {
		int[] b = battery(ctx);
		long used = YoldaData.usedThisMonth(ctx);
		int lim = YoldaData.limitMb(ctx);
		return ((b[0] >= 0) ? ("Pil %" + b[0] + ((b[1] == 1) ? " şarjda" : "")) : "Pil ?") + " · " + network(ctx) + " · Bu ay "
				+ YoldaData.size(used) + ((lim > 0) ? (" / " + YoldaData.size(lim * 1024L * 1024L)) : "");
	}

	private void render() {
		if ((root == null) || !isAdded()) return;
		Context ctx = requireContext();
		t = YoldaStyle.current(ctx);
		root.removeAllViews();
		LinearLayout col = YoldaKit.page(root, ctx);
		int[] b = battery(ctx);
		int sg = signal(ctx);
		String net = network(ctx);
		col.addView(YoldaKit.header(ctx, "Telefon durumu", ((b[0] >= 0) ? ("Pil %" + b[0]) : "Pil ?") + " · " + net,
				YoldaKit.round(ctx, R.drawable.yi_refresh, "Yenile", YoldaKit.Kind.GHOST, 52, v -> render())));

		// Üç kutu: pil, bağlantı, sinyal (dar alanda alt alta kayar)
		java.util.List<View> boxes = new java.util.ArrayList<>();
		boxes.add(YoldaKit.stat(ctx, 0, 0, "Pil", (b[0] >= 0) ? ("%" + b[0]) : "?", (b[1] == 1) ? "Şarj oluyor" : "Şarjda değil"));
		boxes.add(YoldaKit.stat(ctx, 0, 0, "Bağlantı", shortNet(net), YoldaData.onMobile(ctx) ? "Veri sayılıyor" : "Veri sayılmıyor"));
		boxes.add(YoldaKit.stat(ctx, 0, 0, "Sinyal", (sg >= 0) ? (sg + "/4") : "?", "Mobil şebeke"));
		YoldaKit.add(col, new YoldaKit.AutoGrid(ctx, 84, 8, boxes).fillRow(), 16); // araçta üç kutu satırı doldurur ("Veri sayılmıy…" kesiliyordu)

		LinearLayout[] cs = YoldaKit.columns(col, 1, 1, 480);
		// Mobil veri
		long used = YoldaData.usedThisMonth(ctx);
		int lim = YoldaData.limitMb(ctx);
		int pc = YoldaData.percent(used, lim);
		LinearLayout dc = YoldaKit.card(ctx);
		dc.addView(YoldaKit.label(ctx, "Bu ay mobil veri · Yolda"));
		TextView big = YoldaKit.big(ctx, YoldaData.size(used), (lim > 0) ? ("/ " + YoldaData.size(lim * 1024L * 1024L)) : "", 34);
		if (pc >= 100) big.setTextColor(0xFFF87171);
		YoldaKit.add(dc, big, 8);
		if (lim > 0) {
			YoldaKit.add(dc, YoldaKit.bar(ctx, Math.min(100, pc), (pc >= 80) ? 0xFFF87171 : YoldaKit.accent(ctx)), 10);
			YoldaKit.add(dc, YoldaKit.one(ctx, "%" + pc + " kullanıldı", 13, false, t.muted), 6);
		}
		YoldaKit.add(cs[0], dc, 0);
		YoldaKit.add(cs[0], YoldaKit.label(ctx, "Aylık sınır"), 16);
		YoldaKit.add(cs[0], YoldaKit.text(ctx, "%80'de ve sınırda sesli uyarır; sınırda video 360p'ye iner.", 13, false, t.muted), 6);
		String[] names = new String[LIMITS_MB.length];
		int act = 0;
		for (int i = 0; i < LIMITS_MB.length; i++) {
			names[i] = (LIMITS_MB[i] == 0) ? "Kapalı" : YoldaData.size(LIMITS_MB[i] * 1024L * 1024L);
			if (LIMITS_MB[i] == lim) act = i;
		}
		// sınır seçimi: dar alanda alt satıra iner (yatay kayan çipler sağdan taşıyordu)
		java.util.List<View> lims = new java.util.ArrayList<>();
		for (int i = 0; i < LIMITS_MB.length; i++) {
			int mb = LIMITS_MB[i];
			TextView c = YoldaKit.pill(ctx, names[i], (i == act) ? YoldaKit.Kind.PRIMARY : YoldaKit.Kind.GHOST, 0, v -> {
				YoldaData.setLimitMb(ctx, mb);
				YoldaStyle.toast(ctx, (mb == 0) ? "Veri sınırı kapalı" : ("Veri sınırı " + YoldaData.size(mb * 1024L * 1024L)));
				render();
			});
			c.setPadding(YoldaKit.dp(ctx, 8), 0, YoldaKit.dp(ctx, 8), 0);
			c.setMinHeight(YoldaKit.dp(ctx, 48));
			c.setContentDescription("Veri sınırı " + names[i] + ((i == act) ? ", seçili" : ""));
			lims.add(c);
		}
		YoldaKit.add(cs[0], new YoldaKit.AutoGrid(ctx, 84, 8, lims), 10);
		if ((pc >= 100) && !YoldaData.continued(ctx)) {
			YoldaKit.add(cs[0], YoldaKit.pill(ctx, "Devam et · bu ay yeniden uyarma", YoldaKit.Kind.DANGER, 0, v -> {
				YoldaData.continueAnyway(ctx);
				YoldaStyle.toast(ctx, "Tamam, ay sonuna kadar uyarmayacağım");
				render();
			}), 10);
		}

		// Hızlı ayarlar
		YoldaKit.add(cs[1], YoldaKit.label(ctx, "Hızlı ayarlar"), 0);
		Object[][] qs = {{"Wi-Fi", Settings.Panel.ACTION_WIFI, R.drawable.yi_wifi, "Ağ seç, aç/kapat"},
				{"İnternet", Settings.Panel.ACTION_INTERNET_CONNECTIVITY, R.drawable.yi_globe, "Mobil veri ve Wi-Fi"},
				{"Ses", Settings.Panel.ACTION_VOLUME, R.drawable.yi_volume, "Medya, arama, bildirim"},
				{"Bluetooth", Settings.ACTION_BLUETOOTH_SETTINGS, R.drawable.yi_car, "Araç ve kulaklık"},
				{"Rahatsız etmeyin", Settings.ACTION_ZEN_MODE_PRIORITY_SETTINGS, R.drawable.yi_close, "Sürerken bildirimleri sustur"},
				{"Pil tasarrufu", Settings.ACTION_BATTERY_SAVER_SETTINGS, R.drawable.yi_ev, "Pil azalınca"}};
		java.util.List<View> rows = new java.util.ArrayList<>();
		for (Object[] q : qs) {
			String name = (String) q[0];
			rows.add(YoldaKit.row(ctx, (Integer) q[2], YoldaKit.accent(ctx), name, (String) q[3],
					YoldaKit.chevron(ctx), v -> openSetting(ctx, name, (String) q[1])));
		}
		YoldaKit.add(cs[1], YoldaKit.list(ctx, rows), 8);
	}

	private void openSetting(Context ctx, String name, String act) {
		try {
			if ((android.os.Build.VERSION.SDK_INT < 29) && act.startsWith("android.settings.panel")) // Android 9: panel yok
				act = act.contains("VOLUME") ? Settings.ACTION_SOUND_SETTINGS : Settings.ACTION_WIRELESS_SETTINGS;
			startActivity(new Intent(act).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
		} catch (Throwable ex) {
			YoldaStyle.toast(ctx, name + " ayarı açılamadı");
		}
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
