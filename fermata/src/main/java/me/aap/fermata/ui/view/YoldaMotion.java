package me.aap.fermata.ui.view;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.StateListAnimator;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import androidx.annotation.Nullable;

/**
 * Ölçülü animasyonlar: ekran açılışı (kısa soluklaşma ve hafif yükselme), kart / düğme basışı (hafif küçülme).
 * Sistem animasyonları kapalıysa hiçbiri çalışmaz; araçta yalnız kısa soluklaşma (yükselme yok, sürücüyü
 * oyalamasın). Dokunma dinleyicisi kullanılmaz: basış durum animatörüyle olur, kaydırma ve tıklama bozulmaz.
 */
public final class YoldaMotion {
	private YoldaMotion() {
	}

	public static boolean motionOn() {
		if (android.os.Build.VERSION.SDK_INT < 26) return true;
		return android.animation.ValueAnimator.areAnimatorsEnabled();
	}

	/** Ayar: "Animasyonları azalt" (kapaklar ve ışık kalır, süs hareketleri durur). */
	public static final String PREF_REDUCED = "reduce_motion";
	private static volatile boolean reduced;

	public static void load(android.content.Context ctx) {
		reduced = YoldaStyle.prefs(ctx).getBoolean(PREF_REDUCED, false);
	}

	public static boolean reduced() {
		return reduced;
	}

	public static void setReduced(android.content.Context ctx, boolean on) {
		YoldaStyle.prefs(ctx).edit().putBoolean(PREF_REDUCED, on).apply();
		reduced = on;
	}

	/** Ortak ritim: manzara iki ya da üç tazelemede bir çizilir (60 Hz ekranda saniyede 30 ya da 20). */
	private static final float TICK = 16.667f;
	private static volatile long base, step = 28;

	/** Manzara bir kare ilerledi: öteki süsler onunla aynı karede çizilir. */
	static void lead(long now, long gap) {
		long f = frame(now);
		step = gap;
		if ((f - base >= 22) || (f < base)) base = f;
	}

	/**
	 * Çizilmekte olan karenin başladığı an. Çizimin sırası yoğunken 10-20 ms gecikebiliyor; ritim çizim anından sayılınca
	 * manzara bir tazeleme geriye düşüyor, süslerle ayrı karelerde çiziliyordu (31 Ara: boşta 37 kare).
	 */
	static long frame(long now) {
		return frame(android.view.animation.AnimationUtils.currentAnimationTimeMillis(), now);
	}

	/** Hesabın kendisi: kare dışında çizilirse ({@code f} eski ya da ileride) şimdiki an geçer. */
	public static long frame(long f, long now) {
		return ((f <= now) && (now - f < 60)) ? f : now;
	}

	/**
	 * Süslerin bir sonraki karesi (uptime, ms): {@code delay} kadar sonrası, manzaranın kareleriyle aynı ana denk getirilmiş.
	 * Her süs kendi sayacıyla çizince kareler araya düşüyor, ekran iki kat sık çiziliyordu (araçta takılma hissi).
	 */
	public static long next(long now, long delay) {
		if ((now - base > 200) || (now < base)) { // manzara durgun: ilk çizilen ritmi verir
			base = frame(now);
			step = 28;
		}
		return beat(base, now, delay, step);
	}

	/** Hesabın kendisi: {@code base} üstüne tam vuruşlar, ilki manzaranın kendi aralığı ({@code gap}) kadar sonra. */
	public static long beat(long base, long now, long delay, long gap) {
		float beat = Math.max(2, (float) Math.ceil((gap - .5f) / TICK)) * TICK, early = beat - gap;
		int k = Math.max(1, Math.round((now - base + delay - 8) / beat));
		long t = base + Math.round(k * beat - early);
		return (t >= now + 6) ? t : (base + Math.round((k + 1) * beat - early));
	}

	/** {@link #next} görünümler için: şimdiden sonraki bekleme (ms). */
	static long pause(long delay) {
		long now = android.os.SystemClock.uptimeMillis();
		return next(now, delay) - now;
	}

	/** Süs hareketi hiç olmasın mı (ayar ya da sistem animasyonları kapalı). */
	public static boolean still() {
		return reduced || !motionOn();
	}

	/**
	 * Süs hareketi şu an olabilir mi: radar yaklaşırken her şey durur, göz yolda ve uyarıda kalsın; pil azken (ya da pil
	 * tasarrufu açıkken) de manzara ve dalgalar durur.
	 */
	static boolean calm() {
		if (still() || me.aap.fermata.ui.fragment.YoldaPower.saving()) return false;
		int m = me.aap.fermata.ui.fragment.YoldaRadar.aheadMeters();
		return (m < 0) || (m > 1500);
	}

	/** Müzikle ilgili hareket (kapağın süzülmesi, dalga): yalnız ses çıkarken. */
	static boolean music() {
		return YoldaArt.playing() && calm();
	}

	private static final int[] tapped = new int[2];
	private static long tappedAt;

	/** Açılacak sayfa dokunulan karttan büyüsün: kart açılmadan hemen önce çağrılır. */
	public static void from(View v) {
		v.getLocationOnScreen(tapped);
		tapped[0] += v.getWidth() / 2;
		tapped[1] += v.getHeight() / 2;
		tappedAt = android.os.SystemClock.uptimeMillis();
	}

	/** Ekran açılış süresi (ms); 0: animasyon yok. */
	public static long enterMs(boolean car, boolean motion) {
		if (!motion) return 0;
		return car ? 140 : 220;
	}

	/** Açılışta yükselme (dp); araçta yok. */
	public static float enterRiseDp(boolean car) {
		return car ? 0f : 12f;
	}

	/** Ana sayfa, yerine açılan haritanın önünde kısa bir an öne doğru dağılır (harita arkasından yayılır). */
	public static void recede(View v, java.util.function.BooleanSupplier hidden) {
		if (still()) return;
		v.animate().cancel();
		v.setVisibility(View.VISIBLE);
		v.setPivotX(v.getWidth() / 2f);
		v.setPivotY(v.getHeight() / 2f);
		v.setAlpha(1f);
		v.animate().alpha(0f).scaleX(1.07f).scaleY(1.07f).setStartDelay(0).setDuration(340).setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator())
				.withEndAction(() -> {
					if (hidden.getAsBoolean()) v.setVisibility(View.GONE); // bu arada geri dönülmediyse
					settle(v);
				}).start();
	}

	/** Yeni açılan ekranı yumuşakça getir. */
	public static void enter(@Nullable View v, boolean car) {
		if (v == null) return;
		long ms = enterMs(car, motionOn());
		v.animate().cancel();
		if (ms == 0) {
			settle(v);
			return;
		}
		if (YoldaOne.flow(v)) { // Tek Cam: dokunulan cam sayfaya akar
			tappedAt = 0;
			return;
		}
		float d = v.getResources().getDisplayMetrics().density;
		if ((v.getParent() instanceof View f) && YoldaPane.is(f)) { // cam yerinde durur, içindeki değişir
			tappedAt = 0;
			v.setScaleX(1f);
			v.setScaleY(1f);
			v.setAlpha(0f);
			v.setTranslationY(reduced ? 0f : 10 * d);
			v.animate().alpha(1f).translationY(0f).setDuration(ms + 60).setInterpolator(new DecelerateInterpolator(1.8f))
					.withEndAction(() -> settle(v)).start();
			return;
		}
		if (!reduced && (android.os.SystemClock.uptimeMillis() - tappedAt < 900) && (v.getWidth() > 0)) {
			tappedAt = 0;
			int[] at = new int[2];
			v.setTranslationY(0f);
			v.getLocationOnScreen(at);
			v.setPivotX(Math.max(0, Math.min(v.getWidth(), tapped[0] - at[0])));
			v.setPivotY(Math.max(0, Math.min(v.getHeight(), tapped[1] - at[1])));
			v.setAlpha(0f);
			v.setScaleX(0.86f);
			v.setScaleY(0.86f);
			v.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(ms + 60).setInterpolator(new DecelerateInterpolator(1.8f))
					.withEndAction(() -> settle(v)).start();
			return;
		}
		tappedAt = 0;
		v.setScaleX(1f);
		v.setScaleY(1f);
		v.setAlpha(0f);
		v.setTranslationY(enterRiseDp(car) * d);
		v.animate().alpha(1f).translationY(0f).setDuration(ms).setInterpolator(new DecelerateInterpolator(1.6f))
				.withEndAction(() -> settle(v)).start();
	}

	private static void settle(View v) {
		v.setAlpha(1f);
		v.setTranslationY(0f);
		v.setScaleX(1f);
		v.setScaleY(1f);
	}

	/** Basınca %3 küçülüp bırakınca geri gelen kart / düğme. */
	public static void press(@Nullable View v) {
		if ((v == null) || !motionOn()) return;
		StateListAnimator s = new StateListAnimator();
		s.addState(new int[]{android.R.attr.state_pressed}, scale(v, 0.97f, 90));
		s.addState(new int[]{}, scale(v, 1f, 160));
		v.setStateListAnimator(s);
	}

	private static AnimatorSet scale(View v, float to, long ms) {
		AnimatorSet a = new AnimatorSet();
		a.playTogether(ObjectAnimator.ofFloat(v, View.SCALE_X, to), ObjectAnimator.ofFloat(v, View.SCALE_Y, to));
		a.setDuration(ms);
		a.setInterpolator(new DecelerateInterpolator());
		return a;
	}
}
