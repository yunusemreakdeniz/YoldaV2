package me.aap.fermata.ui.fragment;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import me.aap.fermata.R;
import me.aap.fermata.ui.view.YoldaMap;
import me.aap.fermata.ui.view.YoldaStyle;
import me.aap.utils.app.App;

/**
 * Kartların içindeki harita (kullanıcı isteği 27 Ara): Trafik kartında Ev / İş yolu, Park, Eczane ve Şarj kartında o yer.
 * Yolda'nın kendi haritası durur, dokunuşu kart alır. Yazının geldiği yan temanın koyusuna solar.
 */
@SuppressLint("ViewConstructor")
final class YoldaCardMap extends FrameLayout {
	private static final ExecutorService NET = Executors.newSingleThreadExecutor();
	private static final long FRESH = 10 * 60_000L, RETRY = 60_000L, TICK = 15_000L;

	/** Hedefe bilinen yol ve ne zaman, nereden alındığı. */
	private record Known(@Nullable YoldaRoute.Plan plan, long at, double lat, double lon) {
	}

	private static final Map<String, Known> routes = new ConcurrentHashMap<>();
	private static final java.util.Set<String> asking = ConcurrentHashMap.newKeySet();

	/** Yol seçenekleri değişti: yollar yeniden sorulsun. */
	static void forget() {
		routes.clear();
	}

	private final YoldaMap map;
	private final boolean chip;
	/** Yol hedefi; yer gösteriliyorsa null. */
	@Nullable
	private final String dest;
	private final List<YoldaNearby.Spot> spots;
	@DrawableRes
	private final int icon;
	private final float density;
	/** Alttaki düğmelerin (haritanın görünmeyen) payı, px. */
	private int footer;
	private static final float FOOT = 1.06f;
	@Nullable
	private YoldaRoute.Plan shown;
	private boolean placed;
	private final Paint shade = new Paint(), foot = new Paint();

	private YoldaCardMap(Context ctx, @Nullable String dest, List<YoldaNearby.Spot> spots, @DrawableRes int icon, boolean chip) {
		super(ctx);
		this.dest = dest;
		this.spots = spots;
		this.icon = icon;
		this.chip = chip;
		density = getResources().getDisplayMetrics().density;
		map = YoldaMap.still(ctx, chip);
		map.setTraffic(dest != null);
		if (!chip) map.setFitMin(56);
		addView(map, new LayoutParams(-1, -1));
		setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
	}

	/** Bu kartın haritası; gösterilecek yer bilinmiyorsa null. {@code dest}: Trafik kartında seçili hedef. */
	@Nullable
	static YoldaCardMap of(Context ctx, String type, @Nullable String dest, boolean chip) {
		List<YoldaNearby.Spot> l = new ArrayList<>();
		int ic = R.drawable.yi_f_place;
		switch (type) {
			case YoldaDeck.TRAFFIC -> {
				if ((dest == null) || (YoldaGuide.me() == null)) return null;
				return new YoldaCardMap(ctx, dest, l, ic, chip);
			}
			case YoldaDeck.PARK -> {
				double[] pk = YoldaRadar.park(ctx);
				if (pk == null) return null;
				ic = R.drawable.yi_f_parking;
				l.add(new YoldaNearby.Spot("Park yeri", pk[0], pk[1], 0, ""));
			}
			case YoldaDeck.PHARMACY -> {
				YoldaPharmacy.Near n = YoldaPharmacy.nearest(ctx);
				if (n == null) return null;
				ic = R.drawable.yi_f_pharmacy;
				l.add(new YoldaNearby.Spot(n.name(), n.lat(), n.lon(), 0, ""));
			}
			case YoldaDeck.CHARGER -> {
				List<YoldaNearby.Spot> all = NearbyFragment.lastChargers;
				if (all.isEmpty()) return null;
				ic = R.drawable.yi_f_ev;
				l.addAll(all.subList(0, Math.min(chip ? 1 : 5, all.size())));
			}
			case YoldaDeck.QUAKE -> { // küçük yerde sismograf kalır
				List<YoldaQuake.Quake> q = YoldaQuake.cached();
				if (chip || q.isEmpty()) return null;
				ic = R.drawable.yi_quake;
				l.add(new YoldaNearby.Spot(q.get(0).region(), q.get(0).lat(), q.get(0).lon(), 0, ""));
			}
			default -> {
				return null;
			}
		}
		YoldaCardMap m = new YoldaCardMap(ctx, null, l, ic, chip);
		if (YoldaDeck.QUAKE.equals(type)) m.map.setReach(6); // 300 km'ye dek: merkez ve sen birlikte
		return m;
	}

	YoldaCardMap rounded(float radiusPx) {
		setClipToOutline(true);
		setOutlineProvider(new ViewOutlineProvider() {
			@Override
			public void getOutline(View v, Outline o) {
				o.setRoundRect(0, 0, v.getWidth(), v.getHeight(), radiusPx);
			}
		});
		return this;
	}

	YoldaCardMap footer(int px) {
		footer = px;
		map.setCredit(0, px);
		return this;
	}

	/** Karttaki yolun bilinen planı (süre ondan yazılabilir); yoksa null. */
	@Nullable
	static YoldaRoute.Plan plan(String dest) {
		Known k = routes.get(dest);
		return (k == null) ? null : k.plan();
	}

	@VisibleForTesting
	static void routeForTest(String dest, @Nullable YoldaRoute.Plan p) {
		if (p == null) routes.remove(dest);
		else routes.put(dest, new Known(p, System.currentTimeMillis() + 3_600_000L, Double.NaN, Double.NaN));
	}

	private boolean wide() {
		return getWidth() >= 440 * density;
	}

	private final Runnable tick = this::update;

	@Override
	protected void onAttachedToWindow() {
		super.onAttachedToWindow();
		update();
	}

	@Override
	protected void onDetachedFromWindow() {
		removeCallbacks(tick);
		super.onDetachedFromWindow();
	}

	@Override
	protected void onSizeChanged(int w, int h, int ow, int oh) {
		super.onSizeChanged(w, h, ow, oh);
		int c = YoldaMap.glass(getContext());
		float[] at = wide() ? new float[]{0, .34f, .66f} : (dest == null) ? new float[]{0, .36f, .56f} : new float[]{0, .4f, .72f};
		int[] cl = {YoldaStyle.alpha(c, .94f), YoldaStyle.alpha(c, .74f), YoldaStyle.alpha(c, 0)};
		shade.setShader(wide() ? new LinearGradient(0, 0, w, 0, cl, at, Shader.TileMode.CLAMP) : new LinearGradient(0, 0, 0, h, cl, at, Shader.TileMode.CLAMP));
		float ft = Math.max(1, footer * FOOT); // kaynak yazısı düğmelerin hemen üstünde: karartma ona değmez
		foot.setShader(new LinearGradient(0, h - ft, 0, h, new int[]{YoldaStyle.alpha(c, 0), YoldaStyle.alpha(c, .84f), YoldaStyle.alpha(c, .92f)},
				new float[]{0, .16f, 1}, Shader.TileMode.CLAMP));
		placed = false;
		post(this::update);
	}

	@Override
	protected void dispatchDraw(@NonNull Canvas c) {
		super.dispatchDraw(c);
		if (chip) return;
		c.drawRect(0, 0, getWidth(), getHeight(), shade);
		if (footer > 0) c.drawRect(0, getHeight() - footer * FOOT, getWidth(), getHeight(), foot);
	}

	private int px(float dp) {
		return Math.round(dp * density);
	}

	private void update() {
		removeCallbacks(tick);
		if (!isAttachedToWindow() || (getWidth() <= 0)) return;
		postDelayed(tick, TICK);
		double[] me = YoldaGuide.me();
		if (me != null) map.setMe(me[0], me[1], me[2]);
		boolean w = wide();
		float l = chip ? px(9) : w ? getWidth() * .5f : px(36), r = px(chip ? 9 : 36), b = footer + px(chip ? 7 : 28), // konum noktası kaynak yazısına değmesin
				t = chip ? px(17) : w ? Math.max(px(56), Math.min(px(96), getHeight() - b - px(70))) : Math.max(px(56), (getHeight() - footer) * .52f);
		// işaretin ucu yeri gösterir, gövdesi yukarı uzanır: dar kartta yazının altında kalıyordu
		if (!chip && !w && (dest == null)) t = Math.max(t, Math.min(t + px(46), getHeight() - b - px(56)));
		if (dest == null) {
			if (placed) return;
			placed = true;
			Drawable d = getContext().getDrawable(icon);
			map.setSpots(spots, (d == null) ? null : d.mutate(), l, t, r, b);
			return;
		}
		Known k = routes.get(dest);
		YoldaRoute.Plan p = (k == null) ? null : k.plan();
		if ((p != null) && (!placed || (p != shown))) {
			placed = true;
			shown = p;
			map.setRoute(p, null, l, t, r, b);
		}
		if ((me != null) && stale(k, me)) ask(dest, me);
	}

	private static boolean stale(@Nullable Known k, double[] me) {
		if (k == null) return true;
		long age = System.currentTimeMillis() - k.at();
		if (k.plan() == null) return age > RETRY;
		return (age > FRESH) || ((age > RETRY) && !Double.isNaN(k.lat()) && (YoldaRadarCore.dist(k.lat(), k.lon(), me[0], me[1]) > 1500));
	}

	private void ask(String to, double[] me) {
		if (!asking.add(to)) return;
		Context app = getContext().getApplicationContext();
		NET.submit(() -> {
			YoldaRoute.Plan p = null;
			try {
				List<YoldaRoute.Plan> l = YoldaRoute.fetch(app, to, me[0], me[1]);
				if (!l.isEmpty()) p = l.get(0);
			} catch (Throwable ex) { // internet yok: harita bulunulan yeri gösterir, bir dakika sonra yeniden
				p = plan(to);
			} finally {
				routes.put(to, new Known(p, System.currentTimeMillis(), me[0], me[1]));
				asking.remove(to);
			}
			App.get().getHandler().post(this::update);
		});
	}
}
