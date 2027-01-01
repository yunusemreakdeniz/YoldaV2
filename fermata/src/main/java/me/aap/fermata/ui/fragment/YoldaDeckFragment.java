package me.aap.fermata.ui.fragment;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextClock;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.PagerSnapHelper;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import me.aap.fermata.R;
import me.aap.fermata.media.lib.MediaLib;
import me.aap.fermata.media.radio.RadioBrowser;
import me.aap.fermata.media.radio.YoldaStreamItem;
import me.aap.fermata.media.yt.YtMusic;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.view.YoldaChipScroll;
import me.aap.fermata.ui.view.YoldaFlowRow;
import me.aap.fermata.ui.view.YoldaGlow;
import me.aap.fermata.ui.view.YoldaGauge;
import me.aap.fermata.ui.view.YoldaMetal;
import me.aap.fermata.ui.view.YoldaMetalArt;
import me.aap.fermata.ui.view.YoldaOne;
import me.aap.fermata.ui.view.YoldaRoad;
import me.aap.fermata.ui.view.YoldaScene;
import me.aap.fermata.ui.view.YoldaRecord;
import me.aap.fermata.ui.view.YoldaKit;
import me.aap.fermata.ui.view.YoldaNowPlaying;
import me.aap.fermata.ui.view.YoldaScoreRing;
import me.aap.fermata.ui.view.YoldaSignatureDrawable;
import me.aap.fermata.ui.view.YoldaArt;
import me.aap.fermata.ui.view.YoldaCover;
import me.aap.fermata.ui.view.YoldaGlass;
import me.aap.fermata.ui.view.YoldaSkyCard;
import me.aap.fermata.ui.view.YoldaWave;
import me.aap.fermata.ui.view.YoldaStyle;
import me.aap.utils.log.Log;
import me.aap.utils.ui.UiUtils;

/**
 * Yolda V2 ana ekranı: yığılmış kart destesi. Ortadaki kart büyük ve öndedir, yanındakiler küçülüp
 * arkasına dizilir; kaydırınca kartlar yerine oturur. Karta dokununca içine girilir, sol alttaki geri
 * düğmesiyle desteye dönülür. Kartlar: YouTube, Müzik, TV, Radyo, Telefon, Tarayıcı, Ayarlar, Ekle ve
 * kullanıcının eklediği TV / radyo / YouTube kanalı ve web sayfası kartları. Düzenle kipinde kartlar
 * sıralanır ve kaldırılır.
 */
public class YoldaDeckFragment extends MainActivityFragment {
	static final String PREF_DECK = "deck_v2";
	static final String PREF_POS = "deck_pos";
	private static final String RADIO_GROUP = "Radyo";

	private YoldaStyle.Theme t;
	private YoldaDeck deck;
	private FrameLayout root;
	private RecyclerView list;
	private LinearLayout dots;
	private ImageView editBtn;
	private LinearLayout topRow;
	@Nullable
	private TextView nowPill;
	private boolean pillIconOnly;
	private TextClock clockView;
	/** Alçak ekran (yatay telefon): üst satır ve noktalar sıkışık, kartlara daha çok yer kalır. */
	private boolean shortScreen;

	/**
	 * Kartın içi kart yüksekliğine göre ölçülür: başlık, alt yazı, kutucuklar ve "Aç" düğmesi her zaman kartın içine
	 * sığar (yatay telefonda kart alçakken alt kısım kesiliyordu). Tüm ölçüler dp, yazılar sp.
	 */
	private record Fit(boolean small, boolean compact, int pad, int chip, int title, int subLines, int tile, int logo,
										 int btn, int chipH, int big, boolean row) {
	}

	/**
	 * Ölçüm payı (dp): kart çizildikten sonra içerik yine de taşarsa (yazı tipi, ekran yoğunluğu, tahmin hatası)
	 * taşan kadar artar ve kartlar daha sıkı düzenle yeniden kurulur. Kart boyu değişince sıfırlanır.
	 */
	private int fitSlackDp;
	/** Pay arttığında ne çalıyordu: çalan değişince (TV kapandı) pay sıfırlanır, kartlar eski boyuna döner. */
	@Nullable
	private String slackKey;

	private String playKey() {
		try {
			var cb = getActivityDelegate().getMediaSessionCallback();
			var eng = cb.getEngine();
			var src = (eng != null) ? eng.getSource() : null;
			return (cb.isPlaying() && (src != null)) ? src.getId() : "";
		} catch (Throwable ex) {
			return "";
		}
	}

	/** TV / video bitince taşma payı kalmasın: kartlar küçük kalıyordu. @return sıfırlandıysa true */
	private boolean resetStaleSlack() {
		if ((fitSlackDp == 0) || (adapter == null) || (list == null)) return false;
		if (java.util.Objects.equals(slackKey, playKey())) return false;
		YoldaLog.add("Deste: çalan değişti, taşma payı " + fitSlackDp + " dp sıfırlandı");
		fitSlackDp = 0;
		lastOverAdd = 0;
		slackKey = null;
		rebuildReason = "çalan değişti";
		adapter.notifyDataSetChanged();
		list.post(this::transform);
		return true;
	}

	private final Runnable slackTick = new Runnable() {
		@Override
		public void run() {
			if ((list == null) || !isAdded() || phoneBuilt) return;
			if (!isHidden()) {
				resetStaleSlack();
				getActivityDelegate().yoldaFixHomeGap(root);
			}
			list.postDelayed(this, 2000);
		}
	};

	/** Kartın içeriği kartın içine sığıyor mu: sığmıyorsa payı artırıp desteyi yeniden kur. */
	private void watchOverflow(LinearLayout v, String type) {
		int base = fitSlackDp; // bu kart kurulurkenki pay: birden çok kart aynı anda taşarsa paylar toplanmasın
		v.addOnLayoutChangeListener((x, l, tp, r, b, ol, ot, or, ob) -> {
			if ((v.getChildCount() == 0) || (v.getHeight() <= 0)) return;
			View last = v.getChildAt(v.getChildCount() - 1);
			int over = last.getBottom() - (v.getHeight() - v.getPaddingBottom());
			View culprit = last;
			// satır sığsa da içindeki öğe satırdan uzun olabilir (ör. "Aç" düğmesi): o da taşmadır
			for (int i = 0; i < v.getChildCount(); i++) {
				if (!(v.getChildAt(i) instanceof ViewGroup g) || (g.getVisibility() != View.VISIBLE)) continue;
				// kaydırılan içerik (dikeyde alt alta sarılan çipler) kendi alanından uzun olabilir: taşma değil.
				// Sayılınca pay 240 dp'ye dek büyüyüp bütün kartlar tek satıra iniyordu (Telefon kartında uygulamalar yoktu)
				if (scrolls(g)) continue;
				for (int k = 0; k < g.getChildCount(); k++) {
					View cc = g.getChildAt(k);
					if ((cc.getVisibility() != View.VISIBLE) || scrolls(cc)) continue;
					int o = Math.max(cc.getBottom() - g.getHeight(), -cc.getTop());
					if (o > over) {
						over = o;
						culprit = cc;
					}
				}
			}
			if (over <= dp(1)) return;
			int add = Math.round(over / getResources().getDisplayMetrics().density) + 2;
			int want = base + add;
			if ((want <= fitSlackDp) || (want > 240)) return;
			// pay büyüdü ama taşma hiç azalmadı: içerik payla küçülmüyor; büyütmeyi sürdürmek bütün kartları
			// tek satıra indiriyordu. Durdur
			if ((base > 0) && (add >= lastOverAdd) && (lastOverAdd > 0)) {
				YoldaLog.add("Deste: " + type + " kartında taşma payla azalmıyor (" + add + " dp, " + desc(culprit) + "): pay " + base + " dp'de kaldı");
				return;
			}
			lastOverAdd = add;
			float dn = getResources().getDisplayMetrics().density;
			YoldaLog.add("Deste: " + type + " kartının içeriği " + add + " dp taştı [" + desc(culprit) + "] (kart " + Math.round(cardH / dn) + " dp, iç "
					+ Math.round(v.getHeight() / dn) + " dp, pay " + base + "→" + want + ")");
			fitSlackDp = want;
			slackKey = playKey();
			rebuildReason = "içerik taştı " + add + " dp";
			if (list != null) list.post(() -> {
				if (adapter != null) adapter.notifyDataSetChanged();
			});
		});
	}

	private Fit fit() {
		android.content.res.Resources r = getResources();
		float dens = r.getDisplayMetrics().density;
		float fs = Math.max(1f, r.getConfiguration().fontScale);
		int h = Math.round(cardH / dens) - fitSlackDp;
		boolean small = h < 330;
		boolean compact = h < 260;
		int pad = compact ? 14 : small ? 18 : 24;
		int chip = compact ? 48 : small ? 52 : 60; // en az 48dp: kolay dokunulur
		int title = compact ? 22 : small ? 26 : 32;
		if (wideCard() && !small) { // geniş kart: ince başlık, yer asıl bilgiye
			chip = 46;
			title = 27;
		}
		// başlık: simge kutusu (chip + 8) ile etiket + başlık bloğunun büyüğü; asil temada altında 9dp vurgu çizgisi
		int head = Math.max(chip + 8, Math.round((12 * 1.35f + title * 1.22f) * fs)) + (noble() ? 9 : 0);
		int avail = h - 2 * pad - head;
		int line = Math.round((lowFx ? 17 : 15) * 1.33f * fs); // araçta alt yazı 17 sp
		// Erişim düğmeleri (kanal kutucukları, çipler, Aç) en az 56dp, araçta 64dp: yer yoksa önce alt yazı kısalır
		int minTap = lowFx ? 64 : 56;
		int subLines = (avail - 10 - 2 * line >= 84) ? 2 : (avail - 10 - line >= 52) ? 1 : 0;
		int bottom = avail - ((subLines == 0) ? 0 : (10 + subLines * line)) - 2;
		while ((subLines > 0) && (bottom < minTap)) {
			subLines--;
			bottom = avail - ((subLines == 0) ? 0 : (10 + subLines * line)) - 2;
		}
		int tile = Math.max(minTap, Math.min(small ? 80 : 104, bottom)); // kanal / kapak kutucukları: yer varsa büyük
		int logo = Math.max(minTap, Math.min(small ? 92 : 120, bottom));
		int btn = Math.max(minTap, Math.min(lowFx ? 72 : 64, bottom));
		int chipH = Math.max(minTap, Math.min(wideCard() ? 68 : lowFx ? 80 : 72, bottom)); // çipler: yer varsa büyük (en az 56 / araçta 64)
		int big = compact ? 32 : small ? 40 : 52;
		// Çok alçak kart (yatay telefon, çubuk açık): tek satır — simge, ad, "Aç" yan yana; içerik şeridi yok
		if (h < (v5() ? 118 : 150)) { // v5: alan daha alçak; içerik ancak çok alçakta gizlenir (kart boş görünüyordu)
			int rp = (h < 90) ? 8 : 12;
			int inner = Math.max(36, h - 2 * rp);
			return new Fit(true, true, rp, Math.min(44, inner), (h < 90) ? 18 : 22, 0, 0, 0, Math.min(48, inner),
					Math.min(44, inner), 28, true);
		}
		return new Fit(small, compact, pad, chip, title, subLines, tile, logo, btn, chipH, big, false);
	}
	/** Kurulan kartın orta alanı (içerik buraya yerleşir); kart kurulurken geçici. */
	@Nullable
	private FrameLayout midSpace;
	private DeckAdapter adapter;
	private PagerSnapHelper snap;
	private boolean editing;
	/** Araç ekranı: gölge ve sürekli animasyon yok. */
	private boolean lowFx;
	private int cardW;
	private int cardH;
	private final List<MediaLib.PlayableItem> tvChannels = new ArrayList<>();
	private final List<MediaLib.PlayableItem> radioChannels = new ArrayList<>();
	@Nullable
	private View overlay;
	@Nullable
	private MediaLib.PlayableItem lastItem;
	private final List<MediaLib.PlayableItem> favItems = new ArrayList<>();
	@Nullable
	private YoldaWeather.Now weather;


	@Override
	public int getFragmentId() {
		return R.id.home_fragment;
	}

	@Override
	public CharSequence getTitle() {
		return "Yolda";
	}

	@Override
	public me.aap.utils.ui.view.ToolBarView.Mediator getToolBarMediator() {
		return YoldaFullScreen.instance;
	}

	@Override
	public me.aap.utils.ui.view.FloatingButton.Mediator getFloatingButtonMediator() {
		return YoldaNoFab.instance;
	}

	@Override
	public boolean isRootPage() {
		return true;
	}

	@Override
	public boolean onBackPressed() {
		if (overlay != null) {
			closeOverlay();
			return true;
		}
		if (oneMenu != null) {
			showOneMenu(false);
			return true;
		}
		if (editing) {
			setEditing(false);
			return true;
		}
		return super.onBackPressed();
	}

	/** v5 sütunu: kart içi açıldı / kapandı, menü (Geri · Ana sayfa) hemen güncellensin. */
	private void railRefresh() {
		try {
			me.aap.fermata.ui.view.YoldaRail r = getActivityDelegate().getYoldaRail();
			if (r != null) r.refresh();
		} catch (Throwable ignore) {
		}
	}

	/** Sayfa noktaları kendiliğinden gizlenir: kaydırınca / dokununca görünür, 2,5 sn sonra solar (yer tutar). */
	private final Runnable hideDots = () -> {
		if ((dots != null) && !editing && (this.deckSide == null)) dots.animate().alpha(0f).setDuration(450).start();
	};

	private void showDots() {
		LinearLayout d = dots;
		if (d == null) return;
		d.removeCallbacks(hideDots);
		if (d.getAlpha() < 1f) d.animate().alpha(1f).setDuration(150).start();
		d.postDelayed(hideDots, 2500);
	}

	/** Testler için: destedeki kartlar. */
	public YoldaDeck getDeck() {
		return deck;
	}

	/** Testler için: üstteki "çalan" düğmesi görünüyor mu. */
	public boolean nowPlayingShown() {
		updateNowPill();
		return (nowPill != null) && (nowPill.getVisibility() == View.VISIBLE);
	}

	/** Testler için: kartı ortaya getirir. */
	// ---- ana kart ----

	/** Ana kartın destedeki yeri; seçilmediyse -1. */
	public int homeCardIndex() {
		if ((deck == null) || (getContext() == null)) return -1;
		String k = prefs(getContext()).getString("home_card", null);
		return (k == null) ? -1 : deck.indexOf(k);
	}

	/** Üst kapsülde ⌂ "Ana karta dön": ana kart (seçilmediyse ilk kart) ortada değilken görünür. */
	@Nullable
	private ImageView homeCardBtn;

	private int homeTarget() {
		int hc = homeCardIndex();
		return (hc >= 0) ? hc : 0;
	}

	private void updateHomeCardBtn() {
		if ((homeCardBtn == null) || (list == null)) return;
		int c = centerPosition();
		int vis = ((c >= 0) && (c != homeTarget()) && !editing) ? View.VISIBLE : View.GONE;
		if (homeCardBtn.getVisibility() != vis) homeCardBtn.setVisibility(vis);
	}

	/** Son kaymanın sırası; parmakla kaydırılınca ya da yeni hedef gelince eski denetim boşa düşer. */
	private int glide;

	/**
	 * Karta kayarak git. Uzaktaki karta önce yakınına atlanır: kayma çok kartı birden geçince hedefi aşıp başka kartta
	 * duruyordu (12 yerine 19. kart, 28 Ara). Yine de varamadıysa doğrudan gidilir.
	 */
	private void glideTo(int to) {
		androidx.recyclerview.widget.RecyclerView l = list;
		if ((l == null) || (to < 0)) return;
		int seq = ++glide;
		int from = centerPosition();
		if ((from >= 0) && (Math.abs(to - from) > 2) && (l.getLayoutManager() instanceof LinearLayoutManager m)) {
			m.scrollToPositionWithOffset((to > from) ? (to - 1) : (to + 1), 0);
			l.post(() -> {
				if (list == l) l.smoothScrollToPosition(to);
			});
		} else l.smoothScrollToPosition(to);
		l.postDelayed(() -> {
			if ((glide == seq) && (list == l) && isAdded() && (l.getScrollState() == androidx.recyclerview.widget.RecyclerView.SCROLL_STATE_IDLE) && (centerPosition() != to))
				scrollToCard(to);
		}, 1200);
	}

	/** Ana karta (seçilmediyse ilk karta) kayarak dön. */
	public void goHomeTarget() {
		if ((list == null) || (deck == null) || (deck.size() == 0)) return;
		glideTo(Math.min(homeTarget(), deck.size() - 1));
	}

	/** Ortadaki kart ana kart değilse (ve ana kart seçildiyse) true: kapsülde ⌂ görünsün. */
	public boolean awayFromHomeCard() {
		int hc = homeCardIndex();
		return (hc >= 0) && (list != null) && (centerPosition() != hc);
	}

	/**
	 * Ana ekranın sağ altında el yazısıyla "Akdeniz" imzası: soluk, hafif eğik, dokunuşları geçirir
	 * (yazı tipi Herr Von Muellerhoff, SIL Open Font License; lisans assets/licenses içinde).
	 */
	private TextView signature(Context ctx) {
		TextView s = YoldaKit.whole(new TextView(ctx));
		s.setText("Akdeniz");
		try {
			s.setTypeface(androidx.core.content.res.ResourcesCompat.getFont(ctx, R.font.yolda_signature));
		} catch (Throwable ignore) {
		}
		s.setTextSize(38);
		s.setTextColor(me.aap.fermata.ui.view.YoldaStyle.TEXT_2);
		s.setShadowLayer(dp(3), 0, dp(1), 0x40000000);
		s.setRotation(-6f);
		s.setIncludeFontPadding(false);
		s.setClickable(false);
		s.setFocusable(false);
		s.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
		if (v5()) s.setVisibility(View.GONE); // v5: imza tek yerde, sol sütunda saatin yanında
		return s;
	}

	/** Izgarada imzanın oturduğu kart (son kart, sağ alt köşe); panoCard her ızgara kartında günceller. */
	@Nullable
	private View sigCard;

	/**
	 * İmza her görünümde sabit bir yerde (içeriğe göre yer değiştirmez):
	 * Deste: sağ alt · yatay Izgara: son kartın sağ alt köşesi · dikey Pano / Panel / Izgara: başlıkta (kendi yapılırken eklenir) ·
	 * yatay Pano / Panel: oynatıcı alanının sağ alt köşesi (kendi yapılırken eklenir).
	 */
	private void addSignature(Context ctx) {
		if (root == null) return;
		if (!phoneBuilt) { // Deste: dikeyde hız kapsülünün sağında (orada eklenir), yatayda sol altta mikrofonun yanında
			if (narrowHeader) return;
			TextView sig = signature(ctx);
			sig.setTag("yolda_signature");
			FrameLayout.LayoutParams lp = signatureLp();
			{ // yatay: sol altta mikrofonun yanında (sağ altta kartın kenarına biniyordu)
				boolean tiny = (deckSide == null) && (YoldaStyle.widthDp(ctx) < 480); // dar araç ekranı: noktalara binmesin
				sig.setTextSize((deckSide != null) ? 30 : tiny ? 18 : 22);
				lp = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.START);
				lp.leftMargin = dp((deckSide != null) ? 92 : 74); // mikrofonun sağında, sayfa noktalarının solunda
				lp.bottomMargin = dp((deckSide != null) ? 26 : 4);
			}
			root.addView(sig, lp);
			return;
		}
		if (gridBuilt && !railBuilt && wideScreen()) { // yerleşimden sonra (satırlar sığdırılınca da): ekranda tam görünen son kart
			root.post(() -> placeGridSignature(ctx));
			root.postDelayed(() -> placeGridSignature(ctx), 600);
			// satırlar geç sığdırılınca (600 ms'den sonra) alt satır sonradan tam görünür oluyordu; imza üst satırda
			// kalıp yeniden kurulunca yer değiştiriyordu: her yerleşim değişikliğinde yeniden seç
			if (gridSigWatched != root) {
				gridSigWatched = root;
				root.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> v.post(() -> placeGridSignature(ctx)));
			}
		}
	}

	/** Izgara imzası için yerleşim dinleyicisi eklenmiş kök (iki kez eklenmesin). */
	@Nullable
	private View gridSigWatched;

	/** Izgara: imza, ekranda tamamen görünen kartların en altta / en sağdakinde (kaydırılmadan görünen son kart). */
	private void placeGridSignature(Context ctx) {
		if (!isAdded() || !gridBuilt || (root == null) || v5()) return; // ekran kapandıysa (gecikmeli çağrı); v5: imza sütunda
		View best = null;
		int bb = -1, br = -1;
		android.graphics.Rect r = new android.graphics.Rect();
		for (View v : phoneTileViews.values()) {
			if ((v == null) || !v.isShown() || !v.getGlobalVisibleRect(r)) continue;
			if ((r.height() < v.getHeight() - 1) || (r.width() < v.getWidth() - 1)) continue; // kısmen görünen sayılmaz
			if ((r.bottom > bb + 4) || ((Math.abs(r.bottom - bb) <= 4) && (r.right > br))) {
				best = v;
				bb = r.bottom;
				br = r.right;
			}
		}
		if (best == null) best = sigCard;
		if (best == null) return;
		for (View v : phoneTileViews.values()) {
			if ((v != null) && (v != best) && Boolean.TRUE.equals(v.getTag(R.id.yolda_signature_card))) {
				v.setForeground(null);
				v.setTag(R.id.yolda_signature_card, null);
				signedSub(v, false);
			}
		}
		if (!Boolean.TRUE.equals(best.getTag(R.id.yolda_signature_card))) {
			best.setForeground(new YoldaSignatureDrawable(ctx, dp(10)));
			best.setTag(R.id.yolda_signature_card, Boolean.TRUE);
		}
		signedSub(best, true);
	}

	/** İmzayı taşıyan kartın alt yazısına sağdan yer bırakılır: dar (dikey) kartta imza "95 kanal · HD"nin üstüne biniyordu. */
	private static void signedSub(View card, boolean signed) {
		if (!(card instanceof LinearLayout l) || (l.getChildCount() < 4) || !(l.getChildAt(3) instanceof TextView t)) return;
		int pad = 0;
		if (signed && (card.getForeground() instanceof YoldaSignatureDrawable s))
			pad = Math.max(0, s.widthFor(card.getWidth(), card.getHeight()) - card.getPaddingRight() + Math.round(4 * t.getResources().getDisplayMetrics().density));
		if (t.getPaddingRight() != pad) t.setPadding(t.getPaddingLeft(), t.getPaddingTop(), pad, t.getPaddingBottom());
		// yine sığmıyorsa "95 ka…" yerine yalnız ilk parça ("95 kanal"); imza başka karta geçince yazının tamamı döner
		if (signed) {
			String s = t.getText().toString();
			int dot = s.indexOf(" · ");
			if ((dot > 0) && (card.getWidth() > 0) && (t.getPaint().measureText(s) > card.getWidth() - card.getPaddingLeft()
					- card.getPaddingRight() - pad)) {
				t.setTag(s);
				t.setText(s.substring(0, dot));
			}
		} else if (t.getTag() instanceof String s) {
			t.setTag(null);
			t.setText(s);
		}
	}

	/** Başlık / oynatıcı içine konan küçük imza. */
	private TextView inlineSignature(Context ctx, float size) {
		TextView sig = signature(ctx);
		sig.setTextSize(size);
		sig.setTag("yolda_signature");
		return sig;
	}

	/** Tek satırlık yazı sığmayıp kısaltılıyorsa yarım görünmez, gizlenir (yer kaplamaya devam eder). */
	private static void hideIfCut(TextView tv) {
		tv.addOnLayoutChangeListener((v, l, t0, r, b, ol, ot, or, ob) -> {
			android.text.Layout ly = tv.getLayout();
			int vis = ((ly != null) && (ly.getLineCount() > 0) && (ly.getEllipsisCount(0) > 0)) ? View.INVISIBLE : View.VISIBLE;
			if (tv.getVisibility() != vis) tv.post(() -> tv.setVisibility(vis));
		});
	}

	/**
	 * Tek satırlık etiket sığmıyorsa yarım bırakılmaz: " · " ile ayrılmış son parça atılır ("RADAR · PARK · YOLCULUK"
	 * → "RADAR · PARK" → "RADAR"); tek parça kaldıysa baştaki sözcük atılır ("SIRADAKİ İMSAK 05:49" → "İMSAK 05:49").
	 * Yazı sonradan değişirse (şablon etiketi) yeniden o yazıdan başlar.
	 */
	static void fitSegments(TextView tv) {
		tv.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
			private String mine;

			@Override
			public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
				android.text.Layout ly = tv.getLayout();
				if ((ly == null) || (ly.getLineCount() == 0)) return;
				if (ly.getEllipsisCount(0) == 0) {
					if (tv.getVisibility() == View.INVISIBLE) tv.post(() -> tv.setVisibility(View.VISIBLE));
					return;
				}
				String cur = tv.getText().toString();
				String nx = shorterTag(cur);
				if (nx == null) { // kısaltacak parça kalmadı ("GOOGLE…"): yarım etiket yerine hiç
					if (tv.getVisibility() == View.VISIBLE) tv.post(() -> tv.setVisibility(View.INVISIBLE));
					return;
				}
				if (nx.equals(mine)) return;
				mine = nx;
				tv.post(() -> {
					if (cur.equals(tv.getText().toString())) tv.setText(nx);
				});
			}
		});
	}

	@Nullable
	static String shorterTag(String s) {
		int i = s.lastIndexOf(" · ");
		if (i > 0) return s.substring(0, i);
		if (s.startsWith("GOOGLE ")) return s.substring(7); // dar araç kartında "GOOGLE…" yerine "MAPS"
		String[] w = s.trim().split(" ");
		if (w.length < 3) return null;
		return s.trim().substring(w[0].length() + 1);
	}

	private FrameLayout.LayoutParams signatureLp() {
		FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.END);
		lp.rightMargin = dp(22);
		lp.bottomMargin = gridBuilt ? dp(64) : dp(10); // ızgarada alt şeridin üstünde (Otopark'a binmesin)
		return lp;
	}

	// ---- Deste dışı görünümler (Pano, Izgara, Panel). Ayrı "Telefon" görünümü kaldırıldı: dikeyde de deste ----

	/** Deste dışı bir görünüm (Pano, Izgara, Panel) seçili mi; seçili değilse deste. */
	private boolean phoneMode() {
		Context ctx = getContext();
		if (ctx == null) return false;
		if (getActivityDelegate().isCarActivity()) // araçta: Deste, Pano, Izgara ya da Panel
			return prefs(ctx).getBoolean(PREF_CAR_PANO, false) || prefs(ctx).getBoolean(PREF_CAR_GRID, false)
					|| prefs(ctx).getBoolean(PREF_CAR_DASH, false);
		return prefs(ctx).getBoolean(PREF_PANO, false) || prefs(ctx).getBoolean(PREF_GRID, false)
				|| prefs(ctx).getBoolean(PREF_DASH, false);
	}

	/** Izgara görünümü (Mola'daki "ızgara"): bütün kartlar ekrana sığan sütunlarda; araçta da seçilir. */
	static final String PREF_GRID = "grid_view";
	static final String PREF_CAR_GRID = "car_grid_view";

	/** Panel (Mola'nın ilk görünümü): geniş Şimdi çalıyor kartı + son açılanlar, altında yatay kutular. */
	static final String PREF_DASH = "dash_view";
	static final String PREF_CAR_DASH = "car_dash_view";

	private boolean dashMode() {
		Context ctx = getContext();
		if (ctx == null) return false;
		if (getActivityDelegate().isCarActivity()) return prefs(ctx).getBoolean(PREF_CAR_DASH, false);
		return phoneMode() && prefs(ctx).getBoolean(PREF_DASH, false);
	}

	/** Panel kurulu mu; yatay Panel'de video kartın önizleme alanında oynar mı. */
	private boolean dashBuilt, dashInline;

	private boolean gridMode() {
		Context ctx = getContext();
		if (ctx == null) return false;
		if (dashMode()) return false;
		if (getActivityDelegate().isCarActivity()) return prefs(ctx).getBoolean(PREF_CAR_GRID, false);
		return phoneMode() && prefs(ctx).getBoolean(PREF_GRID, false);
	}

	/** Izgara kurulu mu (Pano'nun başlık / alt şeridiyle, sol video alanı olmadan). */
	private boolean gridBuilt;

	/** Izgarada sütun sayısı: kart en az ~170 dp genişlikte, 2 ile 5 arası. */
	static int gridCols(int widthDp) {
		return Math.max(2, Math.min(5, widthDp / 170));
	}

	/** Araçta (Android Auto) Pano seçili mi; telefondaki seçimden ayrı saklanır. */
	static final String PREF_CAR_PANO = "car_pano_view";

	/** Telefon görünümünün Pano biçimi (Mola tarzı: üstte geniş Şimdi çalıyor + son açılanlar, altında yatay kartlar). */
	static final String PREF_PANO = "pano_view";

	private boolean panoMode() {
		Context ctx = getContext();
		if (ctx == null) return false;
		if (gridMode() || dashMode()) return false;
		if (getActivityDelegate().isCarActivity()) return prefs(ctx).getBoolean(PREF_CAR_PANO, false);
		return phoneMode() && prefs(ctx).getBoolean(PREF_PANO, false);
	}

	/** Tek Cam: iskeleti Pano, yüzeyleri birleşik ({@link YoldaOne}). */
	private boolean oneMode() {
		Context ctx = getContext();
		return (ctx != null) && panoMode() && YoldaOne.on(ctx, getActivityDelegate().isCarActivity());
	}

	/** Tek Cam kurulu mu (yatay). */
	private boolean oneBuilt;
	/** Tek Cam dik telefonda: aynı birleşik camlar alt alta. */
	private boolean oneTall;

	/** Şu an seçili görünüm: "deck", "pano", "tek", "grid" ya da "dash". */
	String homeView() {
		return dashMode() ? "dash" : gridMode() ? "grid" : oneMode() ? YoldaOne.KEY : panoMode() ? "pano" : "deck";
	}

	/**
	 * Görünüm seçici: Deste (kayan büyük kartlar), Izgara (telefonda iki sütun karo), Pano (Mola tarzı: geniş Şimdi
	 * çalıyor + son açılanlar + yatay kartlar). Araçta Izgara yok.
	 */
	private void showViewPicker(Context ctx) {
		// Pencere açmadan: her dokunuş sıradaki görünüme geçer (Deste → Pano → Tek Cam → Izgara → Panel → Deste)
		boolean car = getActivityDelegate().isCarActivity();
		String next = nextHomeView(homeView(), car);
		YoldaStyle.toast(ctx, "Görünüm: " + homeViewName(next));
		setHomeView(next);
	}

	/** Sıradaki görünüm (telefonda ve araçta aynı): Deste → Pano → Tek Cam → Izgara → Panel → Deste. */
	static String nextHomeView(String cur, boolean car) {
		return switch (cur) {
			case "deck" -> "pano";
			case "pano" -> YoldaOne.KEY;
			case YoldaOne.KEY -> "grid";
			case "grid" -> "dash";
			default -> "deck";
		};
	}

	static String homeViewName(String v) {
		return switch (v) {
			case "pano" -> "Pano";
			case YoldaOne.KEY -> YoldaOne.NAME;
			case "grid" -> "Izgara";
			case "dash" -> "Panel";
			default -> "Deste";
		};
	}


	/** Görünüm seç: "deck" deste, "pano" Pano, "tek" Tek Cam, "grid" Izgara, "dash" Panel (bilinmeyen / eski "phone": deste). */
	public void setHomeView(String mode) {
		Context ctx = getContext();
		if (ctx == null) return;
		boolean one = YoldaOne.KEY.equals(mode);
		if (getActivityDelegate().isCarActivity()) {
			prefs(ctx).edit().putBoolean(YoldaOne.PREF_CAR, one).putBoolean(PREF_CAR_PANO, one || "pano".equals(mode)).putBoolean(PREF_CAR_GRID, "grid".equals(mode))
					.putBoolean(PREF_CAR_DASH, "dash".equals(mode)).apply();
			railView();
			rebuildHome();
			return;
		}
		prefs(ctx).edit().putBoolean(YoldaOne.PREF, one).putBoolean(PREF_PANO, one || "pano".equals(mode)).putBoolean(PREF_GRID, "grid".equals(mode))
				.putBoolean(PREF_DASH, "dash".equals(mode)).apply();
		railView();
		rebuildHome();
	}

	/** Sol sütun da yeni görünüme geçsin (Tek Cam'da kutuları birleşir). */
	private void railView() {
		me.aap.fermata.ui.view.YoldaRail r = getActivityDelegate().getYoldaRail();
		if (r != null) r.viewChanged();
	}

	/** Tek Cam: camlar sırayla yerine oturur, kartlar camın içine kayar. */
	private void enterOne(boolean first) {
		if (!oneBuilt || (oneNow == null) || !isAdded() || isHidden()) return;
		me.aap.fermata.ui.view.YoldaRail r = first ? getActivityDelegate().getYoldaRail() : null;
		List<View> v = new ArrayList<>();
		List<float[]> f = new ArrayList<>();
		if ((r != null) && (r.getGlass() != null)) {
			v.add(r.getGlass());
			f.add(new float[]{0, 26, 0});
			v.add(r.getMicButton());
			f.add(new float[]{0, 34, 120});
		}
		v.add((oneMid != null) ? oneMid : oneNow);
		f.add(new float[]{0, 22, 60});
		v.add(oneRight);
		f.add(new float[]{34, 0, 110});
		v.add(oneDock);
		f.add(new float[]{0, 34, 170});
		if ((oneRight instanceof ViewGroup sv) && (sv.getChildAt(0) instanceof ViewGroup rows))
			for (int i = 0; i < Math.min(4, rows.getChildCount()); i++) {
				v.add(rows.getChildAt(i));
				f.add(new float[]{46, 0, 230 + i * 70});
			}
		YoldaOne.enter(v.toArray(new View[0]), f.toArray(new float[0][]));
	}

	@Nullable
	private View oneNow, oneRight, oneDock, oneMenu;
	/** "Arabam" açıkken oynatıcı ile arabanın ortak yeri ve araba (yalnız Tek Cam). */
	@Nullable
	private View oneMid;
	@Nullable
	private me.aap.fermata.ui.view.YoldaCarStage carStage;
	private boolean carBuilt;
	private long pausedAt, lastTripAt;
	private String lastTripText = "";
	@Nullable
	private ImageView oneDots;
	private static final long ONE_MENU_MS = 12_000;
	private final Runnable oneMenuHide = () -> showOneMenu(false);

	/**
	 * Tek Cam'ın üç nokta menüsü (kullanıcı onayı 28 Ara): sağdaki cam kartlar yerine Düzenle, Tema, Perde ve Ayarlar'ı
	 * gösterir; ayrı pencere yok. ✕, geri, başka yere dokunma ya da bekleme kapatır.
	 */
	private void showOneMenu(boolean open) {
		if (root != null) root.removeCallbacks(oneMenuHide);
		if (!oneBuilt || (oneRight == null) || !(oneRight.getParent() instanceof LinearLayout right) || !isAdded()) return;
		if (!open && (oneMenu == null)) return;
		if (open && (oneMenu == null)) {
			oneMenu = oneMenuView(right.getContext());
			right.addView(oneMenu, new LinearLayout.LayoutParams(-1, 0, 1f));
		}
		View in = open ? oneMenu : oneRight;
		(open ? oneRight : oneMenu).setVisibility(View.GONE);
		in.setVisibility(View.VISIBLE);
		if (!open) { // Perde ve Tema yazıları bir dahaki açılışta güncel olsun
			right.removeView(oneMenu);
			oneMenu = null;
		}
		if (!me.aap.fermata.ui.view.YoldaMotion.still()) {
			in.setAlpha(0.2f);
			in.animate().alpha(1f).setDuration(180).start();
		} else in.setAlpha(1f);
		if (oneDots != null) {
			oneDots.setImageResource(open ? R.drawable.yi_close : R.drawable.yi_more);
			oneDots.setContentDescription(open ? "Menüyü kapat" : "Diğer seçenekler");
		}
		if (open && (root != null)) root.postDelayed(oneMenuHide, ONE_MENU_MS);
	}

	private View oneMenuView(Context ctx) {
		MainActivityDelegate a = getActivityDelegate();
		LinearLayout m = new LinearLayout(ctx);
		m.setOrientation(LinearLayout.VERTICAL);
		YoldaOne.paint(m, true);
		m.setForeground(new YoldaOne.Lines(m, false, false));
		oneMenuRow(ctx, m, R.drawable.yi_edit, "Düzenle", "Kartların yeri", v -> {
			showOneMenu(false);
			showPhoneCardsEditor(ctx);
		});
		oneMenuRow(ctx, m, R.drawable.yi_palette, "Tema", YoldaStyle.label(ctx), v -> {
			showOneMenu(false);
			me.aap.fermata.ui.view.YoldaThemePicker.show(a);
		});
		if (me.aap.fermata.ui.view.YoldaWorld.on(ctx)) {
			String[] nm = me.aap.fermata.ui.view.YoldaWorld.veilNames();
			oneMenuRow(ctx, m, R.drawable.yi_contrast, "Perde", nm[me.aap.fermata.ui.view.YoldaWorld.veil(ctx)], v -> { // her dokunuşta bir sonraki güç, arkada hemen görünür
				int n = (me.aap.fermata.ui.view.YoldaWorld.veil(ctx) + 1) % nm.length;
				me.aap.fermata.ui.view.YoldaWorld.setVeil(ctx, n);
				YoldaStyle.invalidateBackdrop();
				if (v.findViewWithTag("sub") instanceof TextView s) s.setText(nm[n]);
				v.setContentDescription("Perde: " + nm[n]);
				if (root != null) {
					root.removeCallbacks(oneMenuHide);
					root.postDelayed(oneMenuHide, ONE_MENU_MS);
				}
			});
		}
		oneMenuRow(ctx, m, R.drawable.yi_settings, "Ayarlar", null, v -> {
			showOneMenu(false);
			a.showFragment(R.id.yolda_menu_fragment);
		});
		return m;
	}

	private void oneMenuRow(Context ctx, LinearLayout to, @DrawableRes int icon, String name, @Nullable String sub, View.OnClickListener click) {
		LinearLayout r = hrow(ctx);
		r.setGravity(Gravity.CENTER_VERTICAL);
		r.setPadding(dp(18), 0, dp(10), 0);
		YoldaOne.flat(r, 22);
		r.setClickable(true);
		r.setFocusable(true);
		r.setContentDescription((sub == null) ? name : (name + ": " + sub));
		r.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			click.onClick(v);
		});
		ImageView ic = new ImageView(ctx);
		ic.setImageResource(icon);
		ic.setImageTintList(ColorStateList.valueOf((YoldaGlass.liquid(ctx) && !YoldaMetal.on(ctx)) ? 0xFFFFFFFF : YoldaStyle.signal(ctx)));
		r.addView(ic, new LinearLayout.LayoutParams(dp(26), dp(26)));
		LinearLayout tx = new LinearLayout(ctx);
		tx.setOrientation(LinearLayout.VERTICAL);
		TextView ti = fitText(ctx, 18, 14, 1, true, K_TEXT, name);
		ti.setIncludeFontPadding(false);
		legible(ti);
		tx.addView(ti, new LinearLayout.LayoutParams(-1, -2));
		if (sub != null) {
			TextView s = text(ctx, sub, 13, false, K_SUB);
			s.setIncludeFontPadding(false);
			s.setSingleLine(true);
			s.setEllipsize(android.text.TextUtils.TruncateAt.END);
			s.setTag("sub");
			legible(s);
			LinearLayout.LayoutParams sl = new LinearLayout.LayoutParams(-1, -2);
			sl.topMargin = dp(2);
			tx.addView(s, sl);
		}
		LinearLayout.LayoutParams tl = new LinearLayout.LayoutParams(0, -2, 1f);
		tl.leftMargin = dp(14);
		r.addView(tx, tl);
		to.addView(r, new LinearLayout.LayoutParams(-1, 0, 1f));
	}

	/** Menü açıkken sayfanın başka bir yerine dokunuldu: kapanır (dokunma yine yerine gider). */
	private void oneMenuTouch(android.view.MotionEvent e) {
		if ((oneMenu == null) || (e.getActionMasked() != android.view.MotionEvent.ACTION_DOWN)) return;
		int x = Math.round(e.getRawX()), y = Math.round(e.getRawY());
		for (View v : new View[]{oneMenu, oneDots}) {
			if (v == null) continue;
			int[] at = new int[2];
			v.getLocationOnScreen(at);
			if ((x >= at[0]) && (x < at[0] + v.getWidth()) && (y >= at[1]) && (y < at[1] + v.getHeight())) return;
		}
		root.post(oneMenuHide);
	}

	private void rebuildHome() {
		try {
			getParentFragmentManager().beginTransaction().detach(this).commitNow();
			getParentFragmentManager().beginTransaction().attach(this).commitNow();
		} catch (Throwable ex) {
			YoldaLog.add("Görünüm değiştirilemedi: " + ex);
		}
	}
	/** Ekranda şu an telefon görünümü mü kurulu (ayar değil, gerçekte kurulan): yenilemeler buna göre. */
	private boolean phoneBuilt;

	/** Telefon / Pano görünümü kurulu mu (değilse Deste). */
	public boolean isPhoneView() {
		return phoneBuilt;
	}

	@Nullable
	private TextView phWeatherCond;
	/** Uzun tarih biçimi kesildiği için kısa biçim kullanılan tarih yazısı (başlık yeniden kurulunca sıfırlanır). */
	@androidx.annotation.Nullable
	private static final String NOTHING = "Şu an çalan yok", NOTHING_SHORT = "Çalan yok";

	/** Pano'da boş oynatıcının başlığı: dar araç ekranında "Şu an" diye yarım kalmasın, kısa söylenir. */
	private String nothingText() {
		int w = phNowTitle.getWidth();
		if (w <= 0) return NOTHING;
		android.text.TextPaint p = new android.text.TextPaint(phNowTitle.getPaint());
		p.setTextSize(20 * getResources().getDisplayMetrics().scaledDensity * 0.75f); // en çok bu kadar küçülür
		return (p.measureText(NOTHING) <= w) ? NOTHING : NOTHING_SHORT;
	}

	/** Boş oynatıcının alt yazısı: dar ekranda "Bir kaynak seç ya da" diye yarım kalmasın. */
	private String pickText() {
		String full = "Bir kaynak seç ya da sesli komut ver";
		int w = phNowTag.getWidth() - phNowTag.getTotalPaddingLeft() - phNowTag.getTotalPaddingRight();
		android.text.TextPaint p = new android.text.TextPaint(phNowTag.getPaint());
		// en çok bu kadar küçülür; Tek Cam'da yazı yolun ışıklarının üstünde: orada küçültmek yerine kısası yazılır
		p.setTextSize(14 * getResources().getDisplayMetrics().scaledDensity * (oneBuilt ? 0.92f : 0.72f));
		if ((w <= 0) || (p.measureText(full) <= w)) return full;
		return (p.measureText("Bir kaynak seç") <= w) ? "Bir kaynak seç" : "Kaynak seç";
	}

	private TextView phDateShort;
	private static final String[] DATE_FMTS = {"EEEE, d MMMM", "EEE d MMM", "d MMM"};

	/** Tarih, {@code level} kadar kısaltılmış; hiçbiri sığmıyorsa boş (yarım yazı kalmasın). */
	private static String dateText(int level, java.util.Date d) {
		return (level >= DATE_FMTS.length) ? "" : new java.text.SimpleDateFormat(DATE_FMTS[level], new java.util.Locale("tr")).format(d);
	}

	private int phDateLevel;
	private TextView phNowTitle, phNowTag, phLimit, phRadar, phPark, phClock, phDate, phWeather, phWeatherPlace, phWeatherIcon,
			phLimitSign;
	/** Şimdi çalıyor şeridindeki tür simgesi (radyo / TV / müzik / video) ve renkli kutusu. */
	private ImageView phNowIcon;
	private FrameLayout phNowPlate;
	/** Pano oynatıcısı: küçük kapak; çalan varken ad satırı ({@link #songRow}). */
	@Nullable
	private ImageView phNowThumb;
	@Nullable
	private Object phNowThumbKey;
	@Nullable
	private LinearLayout phSongRow, phNowRow, phNowTexts;
	/** Tek Cam oynatıcısı genişse: kutusuz eriyen kapak solda, ad ve düğmeler onun sağında, dalga demeti altta. */
	@Nullable
	private me.aap.fermata.ui.view.YoldaMelt phMelt;
	@Nullable
	private LinearLayout oneCol;
	boolean oneSide;
	private static final int ONE_SIDE_DP = 330;
	@Nullable
	private FrameLayout phLineSlot;
	@Nullable
	private ImageView phPlay;
	/** Panel: çalanın ilerleme çubuğu (dolgu). */
	@Nullable
	private me.aap.fermata.ui.view.YoldaSeekLine phProgress;

	/** Son sarılan yer (test). */
	static volatile float lastSeek = -1;

	/** Ana ekrandaki ilerleme çizgisi: sürükleyince ya da dokununca oraya sarar (kullanıcı isteği 27 Ara). */
	private me.aap.fermata.ui.view.YoldaSeekLine homeSeek(Context ctx, MainActivityDelegate a) {
		me.aap.fermata.ui.view.YoldaSeekLine l = new me.aap.fermata.ui.view.YoldaSeekLine(ctx);
		l.setWave(true);
		l.setLine(.5f, dp(oneBuilt ? 2 : 6), dp(4)); // Tek Cam: çizgi kapakla aynı yerde başlar
		l.setContentDescription("İlerleme: sarmak için kaydır");
		java.util.function.LongSupplier dur = () -> (songForTest != null) ? 213_000 : YoldaNowPlaying.durationOf(a.getCurrentPlayable());
		l.setBubble(dur);
		l.setListener(new me.aap.fermata.ui.view.YoldaSeekLine.Listener() {
			@Override
			public void onDrag(float f) {
			}

			@Override
			public void onSeek(float f) {
				if (playShownLast(a)) return; // duran şarkı baştan başlar
				long d = dur.getAsLong();
				if (d <= 0) return;
				lastSeek = f;
				YoldaStyle.haptic(l);
				a.getMediaSessionCallback().onSeekTo((long) (d * f));
			}
		});
		return l;
	}

	/** Çalanın kapağına ya da adına dokununca büyük oynatıcı; çalan yoksa kartta yazan son yayın. */
	private void opensPlayer(MainActivityDelegate a, View v, String desc) {
		v.setClickable(true);
		v.setContentDescription(desc);
		v.setOnClickListener(x -> {
			YoldaStyle.haptic(x);
			if (!playShownLast(a)) YoldaNowPlaying.open(a);
		});
	}
	/** Yatay Pano: çalan yokken hızlı başlat (dikey liste / yatay sıra), canlı rozeti, önceki / sonraki. */
	@Nullable
	private View phQuickTall, phQuickWide, phLiveBadge, phPrev, phNext, phResize;
	@Nullable
	private ImageView phArtCover;
	@Nullable
	private FrameLayout phTubeBox;
	/** Pano'nun oynatıcı alanı ve kendi zemini: kapak bütün kartı doldururken alanın zemini kalkar. */
	@Nullable
	private FrameLayout phArt;
	@Nullable
	private android.graphics.drawable.Drawable phArtBg;
	@Nullable
	private String phArtCoverKey;
	@Nullable
	private View phNow;
	private final Runnable phTick = new Runnable() {
		@Override
		public void run() {
			if ((root == null) || !isAdded() || !phoneBuilt) return;
			updatePhoneLive();
			if (!isHidden()) getActivityDelegate().yoldaFixHomeGap(root); // TV'den sonra altta boşluk kalmasın
			root.postDelayed(this, 1500);
		}
	};

	/**
	 * Son depremler: ekran açıkken dakikada bir (liste 5 dk saklanır) yoklanır; yakında yeni 4,0 ve üzeri deprem
	 * varsa deste bir kez o karta kayar (kart destede ve kullanıcı kaydırmıyorsa) ve kısa bildirim çıkar.
	 */
	private final Runnable quakeTick = new Runnable() {
		@Override
		public void run() {
			android.os.Handler h = me.aap.utils.app.App.get().getHandler();
			h.removeCallbacks(this);
			if (!isAdded() || !isResumed() || isHidden() || (getContext() == null)) return;
			Context ctx = requireContext();
			if (deck.indexOf(YoldaDeck.QUAKE) >= 0) YoldaQuake.refresh(ctx, () -> {
				if (!isAdded()) return;
				refreshCard(YoldaDeck.QUAKE);
				YoldaQuake.Quake q = YoldaQuake.takeSurface(ctx);
				if (q == null) return;
				YoldaStyle.toast(ctx, "Yakında deprem: " + YoldaQuake.line(q, System.currentTimeMillis()));
				int i = deck.indexOf(YoldaDeck.QUAKE);
				if (!phoneBuilt && !editing && (list != null) && (list.getScrollState() == RecyclerView.SCROLL_STATE_IDLE))
					glideTo(i);
			});
			minuteCards(ctx);
			h.postDelayed(this, 60_000L);
		}
	};

	static final String PRAYER_WARN = "prayer_warn";
	private static String prayerWarned = "";

	/** Dakikada bir: süre gösteren kartlar (park, namaz) güncellenir; açıksa vakte 10 dk kala sesli uyarı. */
	private void minuteCards(Context ctx) {
		if (YoldaRadar.park(ctx) != null) refreshCard(YoldaDeck.PARK);
		if (deck.indexOf(YoldaDeck.PRAYER) < 0) return;
		refreshCard(YoldaDeck.PRAYER);
		if (!prefs(ctx).getBoolean(PRAYER_WARN, false)) return;
		java.util.Calendar cal = java.util.Calendar.getInstance();
		int now = cal.get(java.util.Calendar.HOUR_OF_DAY) * 60 + cal.get(java.util.Calendar.MINUTE);
		YoldaInfo.Prayer nx = YoldaInfo.next(YoldaInfo.prayers(ctx, false), now);
		if ((nx == null) || (nx.minute() < 0) || !YoldaCardStats.prayerWarnNow(YoldaCardStats.minutesLeft(nx.minute(), now))) return;
		String key = cal.get(java.util.Calendar.DAY_OF_YEAR) + nx.name();
		if (key.equals(prayerWarned)) return;
		prayerWarned = key;
		YoldaSpeak.sayAlways(ctx, nx.name() + " vaktine 10 dakika kaldı");
	}

	/** Yatay ekranda (araç, yatay telefon / tablet) Pano iki sütunlu kurulur; tek kart yenilemesi buna göre. */
	private boolean panoWideBuilt;

	/** Sol alttaki yüzen Merhaba Yolda düğmesini göster / gizle. */
	private void showVoiceOrb(boolean show) {
		try {
			getActivityDelegate().setVoiceOrbHidden(!show);
		} catch (Throwable ignore) {
		}
	}

	/**
	 * Açılışta son video geri yüklenirken ana ekran henüz kurulmamış oluyordu: gövde tam ekran video kipinde
	 * kalıyor, kartlar görünmüyordu (boş ekran + kabuk; ana ekran düğmesine basınca geliyordu). Ana ekran
	 * kurulunca: video gerçekten oynuyorsa yatay Pano'da küçük pencere, değilse sayfa görünür.
	 */
	private void fixBodyMode() {
		try {
			if (!isAdded() || isHidden()) return;
			MainActivityDelegate a = getActivityDelegate();
			if (a.getActiveFragment() != this) return;
			me.aap.fermata.ui.view.BodyLayout b = a.getBody();
			if (b == null) return;
			// kullanıcı videoyu büyüttü: küçük pencereye geri alma (TV büyütülünce hemen küçülüyordu)
			if (b.isVideoMode() && a.yoldaUserFull) return;
			var eng = a.getMediaSessionCallback().getEngine();
			var src = (eng != null) ? eng.getSource() : null;
			// yatay Pano: çalan (ya da duraklatılmış) video varsa kartın alanında görünür; kanal ekranından dönünce
			// gövde liste kipinde kalıyor, video kartta çıkmıyordu (TV, araç ekranı)
			boolean inlineable = (src != null) && src.isVideo() && eng.isSplitModeSupported()
					&& (a.getMediaSessionCallback().getVideoView() == b.getVideoView());
			if ((panoWideBuilt || dashInline) && inlineable) {
				if (!b.isBothMode()) b.setMode(me.aap.fermata.ui.view.BodyLayout.Mode.BOTH);
				return;
			}
			if (b.isFrameMode()) return;
			boolean video = (src != null) && src.isVideo() && a.getMediaSessionCallback().isPlaying();
			if (video && (panoWideBuilt || dashInline)) return;
			if (!video || b.isVideoMode() || b.isBothMode()) { // destede bölünmüş (sağda dar video) kalmasın
				YoldaLog.add("Açılış: gövde " + b.getMode() + " kipindeydi, ana ekran gösterildi");
				b.setMode(me.aap.fermata.ui.view.BodyLayout.Mode.FRAME);
			}
		} catch (Throwable ex) {
			YoldaLog.add("Açılış gövde kipi: " + ex);
		}
	}

	/** Bu ekranda (telefon ve araç ayrı) video ana ekrandaki kartın alanında mı oynasın. */
	private void inlineVideo(boolean on) {
		try {
			getActivityDelegate().yoldaInlineVideo = on;
		} catch (Throwable ex) {
			YoldaLog.add("Video kartı ayarı: " + ex);
		}
	}

	private boolean wideScreen() {
		android.content.res.Configuration c = getResources().getConfiguration(); // dönüşte güncel boyut
		return (c.screenWidthDp > c.screenHeightDp) && (c.screenWidthDp >= 560);
	}

	private View phoneHome(Context ctx) {
		long t0 = android.os.SystemClock.uptimeMillis();
		dashBuilt = dashMode();
		gridBuilt = !dashBuilt && gridMode();
		panoWideBuilt = !gridBuilt && !dashBuilt && panoMode() && wideScreen();
		oneBuilt = panoWideBuilt && oneMode();
		oneTall = !panoWideBuilt && !gridBuilt && !dashBuilt && oneMode();
		YoldaOne.cover(null);
		oneNow = oneRight = oneDock = oneMenu = oneMid = null;
		carStage = null;
		carBuilt = me.aap.fermata.ui.view.YoldaCarArt.isOn(ctx, me.aap.fermata.ui.view.YoldaCarArt.HOME);
		oneDots = null;
		oneRows = oneLast = 0;
		dashInline = dashBuilt && wideScreen(); // yatay Panel: Şimdi çalıyor kartında canlı önizleme
		// ana ekranda video küçük pencerede (Pano / yatay Panel); ızgarada tam ekran
		inlineVideo(panoWideBuilt || dashInline);
		if (gridBuilt || dashBuilt) { // önceki görünümden kalan alanlar burada yok
			phNowTitle = phNowTag = phPark = phWeatherPlace = null;
			phNowIcon = null;
			phNowPlate = null;
			phOverlay = null;
			phPlay = null;
			phNow = null;
		}
		railBuilt = false;
		railShortcuts = 0;
		View v = dashBuilt ? dashHome(ctx) : (panoWideBuilt || gridBuilt) ? panoWide(ctx) : phoneHomeBuild(ctx);
		showVoiceOrb(!(panoWideBuilt || gridBuilt || dashBuilt)); // üst şeritte mikrofon var: yüzen düğme düğmelerin üstüne biniyordu
		me.aap.fermata.ui.view.YoldaJank.took("Telefon görünümü", t0, 0);
		return v;
	}

	private View phoneHomeBuild(Context ctx) {
		MainActivityDelegate a = getActivityDelegate();
		ScrollView sv = new ScrollView(ctx);
		sv.setOnScrollChangeListener((v, x, y, ox, oy) -> me.aap.fermata.ui.view.YoldaGlow.hold(250)); // kaydırırken zemin beklesin
		sv.setVerticalScrollBarEnabled(false);
		sv.setClipToPadding(false);
		LinearLayout col = new LinearLayout(ctx);
		col.setOrientation(LinearLayout.VERTICAL);
		int side = dp(16); // 8dp ızgarası: kenar 16, aralık 8, bölüm 24
		col.setPadding(side, YoldaStyle.cutoutTop(ctx) + dp(16), side, dp(160));
		sv.addView(col, new ScrollView.LayoutParams(-1, -2));
		boolean pano = panoMode(); // Pano: geniş Şimdi çalıyor kartı + son açılanlar
		addPhoneTopRow(ctx, a, col);
		addPhoneHero(ctx, a, col);
		addPhoneNowCard(ctx, a, col, pano);
		if (oneTall) joinPhoneRows(ctx, a, col);
		else {
			addPhoneDriveRow(ctx, a, col);
			addPhoneQuickRow(ctx, a, col);
		}
		addPhoneCardsHeader(ctx, col);
		if (oneTall) addPhoneRows(ctx, col);
		else addPhoneCardTiles(ctx, col, pano);
		updatePhoneLive();
		loadPhoneWeather(ctx);
		return sv;
	}

	/** Dik Tek Cam: hız, radar ve yol kısayolları tek camda; oynatıcı da aynı camdan. */
	private void joinPhoneRows(Context ctx, MainActivityDelegate a, LinearLayout col) {
		View top = col.getChildAt(col.getChildCount() - 1); // geniş oynatıcı
		YoldaOne.paint(top, true);
		YoldaOne.Sheen.on(top, 0, false);
		LinearLayout g = new LinearLayout(ctx);
		g.setOrientation(LinearLayout.VERTICAL);
		addPhoneDriveRow(ctx, a, g);
		addPhoneQuickRow(ctx, a, g);
		YoldaOne.join(g, false);
		LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(-1, -2);
		l.topMargin = dp(12);
		col.addView(g, l);
	}

	/** Dik Tek Cam: bütün kartlar tek camın satırları; sonda ＋ Kart ekle. */
	private void addPhoneRows(Context ctx, LinearLayout col) {
		LinearLayout g = new LinearLayout(ctx);
		g.setOrientation(LinearLayout.VERTICAL);
		phoneGen++;
		phoneTileViews.clear();
		for (YoldaDeck.Card c : phoneCards(ctx)) {
			LinearLayout row = hrow(ctx);
			View t = phoneTile(ctx, c);
			phoneTileViews.put(c.type(), t);
			row.addView(t, new LinearLayout.LayoutParams(0, -1, 1f));
			g.addView(row, new LinearLayout.LayoutParams(-1, dp(74)));
		}
		View add = addTile(ctx);
		YoldaOne.flat(add, 22);
		g.addView(add, new LinearLayout.LayoutParams(-1, dp(64)));
		YoldaOne.paint(g, true);
		g.setForeground(new YoldaOne.Lines(g, false, false));
		col.addView(g, new LinearLayout.LayoutParams(-1, -2));
	}

	/** Telefon görünümünün üst satırı: Yolda, görünüm seç, tema, ayarlar. */
	private void addPhoneTopRow(Context ctx, MainActivityDelegate a, LinearLayout col) {
		LinearLayout top = hrow(ctx);
		top.setGravity(Gravity.CENTER_VERTICAL);
		TextView brand = text(ctx, "Yolda", 22, true, 0xFFFFFFFF);
		brand.setMaxLines(1);
		androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(brand, 14, 22, 1,
				android.util.TypedValue.COMPLEX_UNIT_SP);
		top.addView(brand, new LinearLayout.LayoutParams(0, dp(32), 1f));
		// öbür görünümlerdeki kapsülün aynısı (burada üç ayrı yuvarlak düğme duruyordu)
		top.addView(headCapsule(ctx, a, v -> showPhoneCardsEditor(ctx)), new LinearLayout.LayoutParams(-2, dp(SEG_DP)));
		col.addView(top);
	}

	/** Selam, büyük saat ve tarih; sağda hava kutusu (simge, sıcaklık, yer) ve üstünde imza. */
	private void addPhoneHero(Context ctx, MainActivityDelegate a, LinearLayout col) {
		LinearLayout hero = hrow(ctx);
		hero.setGravity(Gravity.BOTTOM);
		hero.setPadding(0, dp(24), 0, dp(16));
		LinearLayout when = new LinearLayout(ctx);
		when.setOrientation(LinearLayout.VERTICAL);
		int hr = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY);
		when.addView(text(ctx, (hr < 5) ? "İyi geceler" : (hr < 12) ? "Günaydın" : (hr < 18) ? "İyi günler" : "İyi akşamlar",
				14, false, 0xFFC5CBD8));
		phClock = text(ctx, "", 46, true, 0xFFFFFFFF);
		phClock.setLetterSpacing(-0.02f);
		phClock.setMaxLines(1); // yanında uzun yer adı varken "20:0 / 8" diye bölünüyordu
		phClock.setGravity(Gravity.CENTER_VERTICAL);
		androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(phClock, 26, 46, 1, android.util.TypedValue.COMPLEX_UNIT_SP);
		when.addView(phClock, new LinearLayout.LayoutParams(-1, dp(58)));
		phDate = text(ctx, "", 14, false, 0xFFC5CBD8);
		when.addView(phDate);
		LinearLayout.LayoutParams whl = new LinearLayout.LayoutParams(0, -2, 1f);
		whl.rightMargin = dp(12); // saat hava kutusuna değmesin
		hero.addView(when, whl);
		// Hava: simge, büyük sıcaklık, altında yer (tasarım taslağındaki gibi)
		LinearLayout wpill = hrow(ctx);
		wpill.setGravity(Gravity.CENTER_VERTICAL);
		wpill.setPadding(dp(12), dp(8), dp(16), dp(8));
		wpill.setBackground(phoneSurface(ctx, 16));
		wpill.setClickable(true);
		wpill.setContentDescription("Hava durumu");
		wpill.setOnClickListener(v -> a.showFragment(R.id.yolda_weather_fragment));
		pressEffect(wpill);
		phWeatherIcon = text(ctx, "☁", 24, false, 0xFFFFC857);
		phWeatherIcon.setPadding(0, 0, dp(10), 0);
		wpill.addView(phWeatherIcon);
		LinearLayout wt = new LinearLayout(ctx);
		wt.setOrientation(LinearLayout.VERTICAL);
		phWeather = text(ctx, "—", 18, true, 0xFFFFFFFF);
		wt.addView(phWeather);
		phWeatherPlace = text(ctx, "Hava", 12, false, 0xFFC5CBD8);
		phWeatherPlace.setMaxLines(1);
		phWeatherPlace.setEllipsize(TextUtils.TruncateAt.END);
		phWeatherPlace.setMaxWidth(dp((YoldaStyle.widthDp(ctx) < 390) ? 100 : 120));
		wt.addView(phWeatherPlace);
		wpill.addView(wt);
		LinearLayout wcol = new LinearLayout(ctx); // imza: hava kutusunun üstünde, sabit
		wcol.setOrientation(LinearLayout.VERTICAL);
		wcol.setGravity(Gravity.END);
		LinearLayout.LayoutParams sgl = new LinearLayout.LayoutParams(-2, -2);
		sgl.bottomMargin = dp(4);
		sgl.rightMargin = dp(6);
		wcol.addView(inlineSignature(ctx, 26), sgl);
		wcol.addView(wpill, new LinearLayout.LayoutParams(-2, dp(64)));
		hero.addView(wcol, new LinearLayout.LayoutParams(-2, -2));
		col.addView(hero);
	}

	/** Şimdi çalıyor kartı (türün renkli kutusu, ad, oynat / sonraki); Pano kipinde yerine geniş Pano üst kartı. */
	private void addPhoneNowCard(Context ctx, MainActivityDelegate a, LinearLayout col, boolean pano) {
		LinearLayout now = hrow(ctx);
		now.setGravity(Gravity.CENTER_VERTICAL);
		now.setPadding(dp(12), dp(12), dp(8), dp(12));
		now.setBackground(phoneSurface(ctx, 20));
		coverOn(now, 20, YoldaCover.ROW);
		now.setClickable(true);
		now.setOnClickListener(v -> YoldaNowPlaying.open(a));
		phNowPlate = new FrameLayout(ctx); // türün renkli kutusu: radyo turuncu, TV mavi, müzik mor, video kırmızı
		phNowIcon = new ImageView(ctx);
		phNowIcon.setImageResource(R.drawable.yi_live);
		phNowIcon.setImageTintList(ColorStateList.valueOf(0xFF1A1206));
		phNowPlate.addView(phNowIcon, new FrameLayout.LayoutParams(dp(28), dp(28), Gravity.CENTER));
		now.addView(phNowPlate, new LinearLayout.LayoutParams(dp(52), dp(52)));
		LinearLayout nt = new LinearLayout(ctx);
		nt.setOrientation(LinearLayout.VERTICAL);
		nt.setPadding(dp(12), 0, dp(8), 0);
		phNowTag = text(ctx, "", 11, true, t.accent | 0xFF000000);
		phNowTag.setLetterSpacing(0.1f);
		nt.addView(phNowTag);
		phNowTitle = text(ctx, "", 16, true, 0xFFFFFFFF);
		phNowTitle.setSingleLine(true);
		phNowTitle.setEllipsize(TextUtils.TruncateAt.END);
		nt.addView(phNowTitle);
		now.addView(nt, new LinearLayout.LayoutParams(0, -2, 1f));
		phPlay = roundButton(ctx, R.drawable.yi_play, "Oynat / duraklat", v -> {
			var cb = a.getMediaSessionCallback();
			if (cb.isPlaying()) cb.onPause();
			else if (!playShownLast(a)) YoldaNowPlaying.togglePlay(a);
			root.postDelayed(this::updatePhoneLive, 300);
		});
		now.addView(phPlay, new LinearLayout.LayoutParams(dp(48), dp(48)));
		ImageView nx = roundButton(ctx, R.drawable.yi_next, "Sonraki", v -> a.getMediaSessionCallback().onSkipToNext());
		LinearLayout.LayoutParams nl = new LinearLayout.LayoutParams(dp(48), dp(48));
		nl.leftMargin = dp(6);
		now.addView(nx, nl);
		if (!pano) {
			phNow = now;
			col.addView(now, new LinearLayout.LayoutParams(-1, -2));
		} else col.addView(panoTop(ctx, a), new LinearLayout.LayoutParams(-1, -2)); // alanları en son o atar
	}

	/** Sürüş satırı: hız sınırı levhası ve anlık hız, radar, aracım (park yeri). */
	private void addPhoneDriveRow(Context ctx, MainActivityDelegate a, LinearLayout col) {
		LinearLayout drive = hrow(ctx);
		LinearLayout.LayoutParams dl = new LinearLayout.LayoutParams(-1, dp(64));
		dl.topMargin = dp(8);
		// levha = hız sınırı, yanında anlık hız (önceden "Sınır / Yok" tekrar ediyordu)
		phLimit = statBox(ctx, drive, "Hız", v -> a.showFragment(R.id.yolda_radar_fragment), false);
		// Hız sınırı levhası: beyaz zemin, kırmızı halka, sayı (tasarım taslağı); kutunun solunda
		phLimitSign = text(ctx, "—", 13, true, 0xFF111111);
		phLimitSign.setGravity(Gravity.CENTER);
		GradientDrawable sg = new GradientDrawable();
		sg.setShape(GradientDrawable.OVAL);
		sg.setColor(0xFFFFFFFF);
		sg.setStroke(dp(4), 0xFFE53935);
		phLimitSign.setBackground(sg);
		LinearLayout lbox = (LinearLayout) phLimit.getParent();
		lbox.setOrientation(LinearLayout.HORIZONTAL);
		lbox.setGravity(Gravity.CENTER_VERTICAL);
		lbox.setPadding(dp(10), 0, dp(10), 0);
		LinearLayout ltx = new LinearLayout(ctx);
		ltx.setOrientation(LinearLayout.VERTICAL);
		while (lbox.getChildCount() > 0) {
			View ch = lbox.getChildAt(0);
			lbox.removeViewAt(0);
			ltx.addView(ch);
		}
		lbox.addView(phLimitSign, new LinearLayout.LayoutParams(dp(40), dp(40)));
		LinearLayout.LayoutParams ltl = new LinearLayout.LayoutParams(0, -2, 1f);
		ltl.leftMargin = dp(8);
		lbox.addView(ltx, ltl);
		if (YoldaStyle.widthDp(ctx) >= 380) gaugeInto(ctx, lbox, 52, phLimitSign, ltx);
		phRadar = statBox(ctx, drive, "Radar", v -> a.showFragment(R.id.yolda_radar_fragment), true);
		phPark = statBox(ctx, drive, "🅿 Aracım", v -> YoldaRadar.walkToPark(ctx), true);
		if (lbox.getLayoutParams() instanceof LinearLayout.LayoutParams hl) hl.weight = 1.5f; // hız kutusu geniş: "Sınır" kesilmesin
		col.addView(drive, dl); // Pano'da da: hız sınırı, radar, aracım
	}

	/** Hızlı erişim satırı: Ev, İş, Rota, Benzinlik. */
	private void addPhoneQuickRow(Context ctx, MainActivityDelegate a, LinearLayout col) {
		LinearLayout quick = hrow(ctx);
		LinearLayout.LayoutParams ql = new LinearLayout.LayoutParams(-1, dp(64));
		ql.topMargin = dp(8);
		quickBtn(ctx, quick, R.drawable.yi_home_fill, "Ev", v -> NavFragment.voiceGo(a, "home", null), false, 0xFF7DD3FC);
		quickBtn(ctx, quick, R.drawable.yi_work, "İş", v -> NavFragment.voiceGo(a, "work", null), true, 0xFFA5B4FC);
		quickBtn(ctx, quick, R.drawable.yi_nav, "Rota", v -> a.showFragment(R.id.yolda_nav_fragment), true, 0xFF86EFAC);
		// "Merhaba Yolda" yüzen mikrofonla aynıydı: yerine benzinlik
		quickBtn(ctx, quick, R.drawable.yi_fuel, "Benzinlik", v -> NavFragment.navigateTo(ctx, "benzin istasyonu", false), true, 0xFFFCD34D);
		col.addView(quick, ql);
	}

	/** "Kartlar" başlığı ve yanında Düzenle. */
	private void addPhoneCardsHeader(Context ctx, LinearLayout col) {
		LinearLayout kh = hrow(ctx);
		kh.setGravity(Gravity.CENTER_VERTICAL);
		kh.setPadding(0, dp(24), 0, dp(8));
		kh.addView(text(ctx, "Kartlar", 17, true, 0xFFFFFFFF), new LinearLayout.LayoutParams(0, -2, 1f));
		TextView ed = text(ctx, "Düzenle", 14, true, t.accent | 0xFF000000);
		ed.setGravity(Gravity.CENTER);
		ed.setPadding(dp(10), 0, dp(4), 0);
		ed.setClickable(true);
		ed.setOnClickListener(v -> showPhoneCardsEditor(ctx));
		kh.addView(ed, new LinearLayout.LayoutParams(-2, dp(44)));
		col.addView(kh);
	}

	/**
	 * Telefon kartları (telefonun kendi sırası, sonda ＋ Kart ekle): ilk 8 kart hemen, kalanı her karede 4 kart
	 * kurulur; görünüm yeniden kurulursa yarım kalan kurulum durur.
	 */
	private void addPhoneCardTiles(Context ctx, LinearLayout col, boolean pano) {
		int w = getResources().getDisplayMetrics().widthPixels;
		float wdp = w / getResources().getDisplayMetrics().density;
		int per = (wdp > 600) ? (pano ? 3 : 4) : 2;
		List<YoldaDeck.Card> cs = new ArrayList<>(phoneCards(ctx)); // telefonun kendi sırası (araçtaki desteden ayrı)
		cs.add(null); // sonda "＋ Kart ekle"
		// Kademeli kurulum: ekranı dolduran ilk 8 kart hemen, kalanı her karede 4 kart (32 kartı tek seferde kurmak
		// açılışı geciktiriyordu); görünüm yeniden kurulursa yarım kalan kurulum durur.
		int gen = ++phoneGen;
		phoneTileViews.clear();
		int first = Math.min(cs.size(), 8);
		addPhoneTiles(ctx, col, cs, per, 0, first);
		if (first < cs.size()) col.postOnAnimation(new Runnable() {
			int at = first;

			@Override
			public void run() {
				if ((gen != phoneGen) || !isAdded()) return;
				int end = Math.min(cs.size(), at + 4);
				addPhoneTiles(ctx, col, cs, per, at, end);
				at = end;
				if (at < cs.size()) col.postOnAnimation(this);
			}
		});
	}

	/** Hava durumu gelince telefon görünümündeki hava kutusu ve sahne güncellenir. */
	private void loadPhoneWeather(Context ctx) {
		YoldaWeather.get(ctx).main().onSuccess(wn -> {
			weather = wn;
			YoldaStyle.invalidateBackdrop();
			if (phWeather != null) phWeather.setText(wn.temp() + "°");
			if (phWeatherIcon != null) phWeatherIcon.setText(YoldaWeather.emojiNow(wn.code()));
			if (phWeatherPlace != null) phWeatherPlace.setText(wn.place());
			if (phWeatherCond != null) phWeatherCond.setText(shortCond(wn.code()));
		});
	}

	/** Telefon görünümü kurulum sırası (yeniden kurulunca eski kademeli kurulum durur). */
	private int phoneGen;
	/** Telefon görünümündeki karolar (kart türü → karo): tek kart yenilenirken bütün görünüm kurulmasın. */
	private final java.util.Map<String, View> phoneTileViews = new java.util.HashMap<>();

	/**
	 * Telefon görünümünde tek kartı yenile: karosu yerinde yeniden kurulur (önceden her veri gelişinde bütün
	 * görünüm, 32 kart, yeniden kuruluyordu: açılışta art arda takılma). Karo henüz kurulmadıysa (kademeli
	 * kurulum sürüyor) bir şey yapılmaz: kurulunca güncel veriyle gelir.
	 */
	private void refreshPhoneTile(String type) {
		if (!isAdded() || (getContext() == null)) return;
		View old = phoneTileViews.get(type);
		if ((old == null) || !(old.getParent() instanceof ViewGroup g)) return;
		YoldaDeck.Card card = null;
		for (YoldaDeck.Card c : deck.cards()) if (c.type().equals(type)) card = c;
		if (card == null) return;
		int idx = g.indexOfChild(old);
		ViewGroup.LayoutParams lp = old.getLayoutParams();
		View nv = phoneTile(requireContext(), card);
		g.removeViewAt(idx);
		g.addView(nv, idx, lp);
		phoneTileViews.put(type, nv);
	}

	/** [from, to) kartlarını satırlara ekler (from, per'in katı); sonda son satırı eş genişlikte doldurur. */
	private void addPhoneTiles(Context ctx, LinearLayout col, List<YoldaDeck.Card> cs, int per, int from, int to) {
		LinearLayout row = null;
		for (int n = from; n < to; n++) {
			YoldaDeck.Card c = cs.get(n);
			if ((n % per == 0) || (row == null)) {
				row = hrow(ctx);
				LinearLayout.LayoutParams rl = new LinearLayout.LayoutParams(-1, dp(112)); // tek bakış değeri sığsın
				rl.topMargin = dp(8);
				col.addView(row, rl);
			}
			LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(0, -1, 1f);
			if (n % per != 0) cl.leftMargin = dp(8);
			View tile = (c == null) ? addTile(ctx) : phoneTile(ctx, c);
			if (c != null) phoneTileViews.put(c.type(), tile);
			row.addView(tile, cl);
		}
		if ((row != null) && (to == cs.size())) {
			for (int n = to; n % per != 0; n++) { // son satır: eş genişlik
				LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(0, -1, 1f);
				cl.leftMargin = dp(8);
				row.addView(new View(ctx), cl);
			}
		}
	}

	/** Telefon görünümündeki yüzey: koyu cam, ince kenar. */
	private android.graphics.drawable.Drawable phoneSurface(Context ctx, int radius) {
		GradientDrawable g = new GradientDrawable();
		g.setCornerRadius(dp(radius));
		boolean liquid = YoldaGlass.liquid(ctx);
		g.setColor((mix(t.base | 0xFF000000, 0xFFFFFFFF, 0.07f) & 0x00FFFFFF) | (YoldaGlass.lens(ctx) ? 0x57000000 : liquid ? 0x80000000 : 0xE6000000));
		if (!liquid) g.setStroke(Math.max(1, dp(1)), 0x29FFFFFF);
		return YoldaGlass.wrap(ctx, g);
	}

	private TextView statBox(Context ctx, LinearLayout parent, String label, View.OnClickListener click, boolean gap) {
		LinearLayout b = new LinearLayout(ctx);
		b.setOrientation(LinearLayout.VERTICAL);
		b.setGravity(Gravity.CENTER_VERTICAL);
		b.setPadding(dp(12), 0, dp(12), 0);
		b.setBackground(phoneSurface(ctx, 16));
		b.setClickable(true);
		b.setOnClickListener(click);
		TextView lb = text(ctx, label, 12, false, 0xFFC5CBD8);
		lb.setIncludeFontPadding(false);
		lb.setMaxLines(1);
		lb.setEllipsize(TextUtils.TruncateAt.END);
		b.addView(lb);
		TextView v = text(ctx, "—", 15, true, 0xFFFFFFFF);
		v.setIncludeFontPadding(false);
		v.setMaxLines(1);
		androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(v, 11, 15, 1,
				android.util.TypedValue.COMPLEX_UNIT_SP);
		v.setEllipsize(TextUtils.TruncateAt.END);
		v.setPadding(0, dp(4), 0, 0);
		b.addView(v, new LinearLayout.LayoutParams(-1, dp(22)));
		LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -1, 1f);
		if (gap) lp.leftMargin = dp(8);
		parent.addView(b, lp);
		return v;
	}

	private void quickBtn(Context ctx, LinearLayout parent, int icon, String label, View.OnClickListener click, boolean gap,
												int tint) {
		LinearLayout b = new LinearLayout(ctx);
		b.setOrientation(LinearLayout.VERTICAL);
		b.setGravity(Gravity.CENTER);
		b.setBackground(phoneSurface(ctx, 16));
		b.setClickable(true);
		b.setContentDescription(label);
		b.setOnClickListener(click);
		pressEffect(b);
		ImageView iv = new ImageView(ctx);
		iv.setImageResource(icon);
		iv.setImageTintList(ColorStateList.valueOf(tint)); // her düğmenin kendi rengi (taslaktaki gibi)
		iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
		b.addView(iv, new LinearLayout.LayoutParams(dp(24), dp(24)));
		// Yazı: tek satır, tam genişlikte ortalı, üst yazı tipi boşluğu yok ("İş"teki İ noktası satırı aşağı itmesin);
		// büyük yazı boyutunda sığmazsa küçülür (iki satıra kırılıp simgeleri kaydırmasın)
		TextView tv = text(ctx, "Benzinlik".equals(label) ? "Benzin" : label, 12, true, 0xFFFFFFFF); // sol sütundaki gibi: uzunu köşeye dayanıyordu
		tv.setIncludeFontPadding(false);
		tv.setGravity(Gravity.CENTER);
		tv.setMaxLines(1);
		androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(tv, 9,
				Math.max(10, Math.round(tv.getTextSize() / getResources().getDisplayMetrics().scaledDensity)), 1,
				android.util.TypedValue.COMPLEX_UNIT_SP);
		LinearLayout.LayoutParams tvl = new LinearLayout.LayoutParams(-1, dp(16));
		tvl.topMargin = dp(6);
		tvl.leftMargin = tvl.rightMargin = dp(4);
		b.addView(tv, tvl);
		LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -1, 1f);
		if (gap) lp.leftMargin = dp(8);
		parent.addView(b, lp);
	}

	/** Izgaradaki kart: renkli simge kutusu, ad, tek satır bilgi; dokun → kartın sayfası. */
	private View phoneTile(Context ctx, YoldaDeck.Card c) {
		if (dashBuilt) return dashTile(ctx, c);
		if (oneBuilt || oneTall) return oneRow(ctx, c);
		if (panoWideBuilt || gridBuilt) {
			if (panoWideBuilt && wideTiles.contains(c.key())) return panoWideCard(ctx, c);
			View p = panoCard(ctx, c);
			// veri gelince yenilenen kart (Namaz, Akaryakıt, Hava) da satırın sıkı düzeninde kurulur; yarım yazı kalıyordu
			if (panoRowH > 0) {
				if (panoRowH < dp(118)) panoCardTight(p, panoRowH);
				hideShortSub(p);
			}
			return p;
		}
		if (panoMode()) return dashTile(ctx, c); // Izgara ve Panel'le aynı kutu (simge yuvası sahnenin üstüne biniyordu)
		Look lk = look(c);
		LinearLayout f = new LinearLayout(ctx);
		f.setOrientation(LinearLayout.VERTICAL);
		f.setPadding(dp(12), dp(12), dp(12), dp(12));
		// Koyu cam üstüne kartın renginde sol üstten hafif ışıltı: karolar birbirinden ayırt edilir
		GradientDrawable glow = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
				new int[]{YoldaStyle.alpha(lk.c1, 0.34f), YoldaStyle.alpha(lk.c2, 0.10f), 0x00000000});
		glow.setCornerRadius(dp(18));
		f.setBackground(new android.graphics.drawable.LayerDrawable(new android.graphics.drawable.Drawable[]{phoneSurface(ctx, 18), glow}));
		f.setClickable(true);
		f.setContentDescription(c.title());
		dressTile(f, c, 18, 0.4f);
		f.setOnLongClickListener(v -> {
			showPhoneCardsEditor(ctx);
			return true;
		});
		pressEffect(f);
		LinearLayout head = hrow(ctx);
		head.setGravity(Gravity.CENTER_VERTICAL);
		FrameLayout chip = new FrameLayout(ctx);
		GradientDrawable cb = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{lk.c1, lk.c2});
		cb.setCornerRadius(dp(10));
		YoldaGlass.paintSoft(chip, cb);
		ImageView ic = new ImageView(ctx);
		ic.setImageResource(lk.icon);
		ic.setImageTintList(ColorStateList.valueOf(0xFFFFFFFF));
		chip.addView(ic, new FrameLayout.LayoutParams(dp(28), dp(28), Gravity.CENTER)); // kutunun %70'i
		artChip(ctx, c, chip, ic, 40);
		head.addView(chip, new LinearLayout.LayoutParams(dp(40), dp(40)));
		Glance gl = glance(ctx, c.type());
		if (gl != null) { // tek bakış: simge küçük, değer büyük, altında renkli kısa not
			head.getChildAt(0).setLayoutParams(new LinearLayout.LayoutParams(dp(28), dp(28)));
			ic.setLayoutParams(new FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER));
		}
		TextView ti = text(ctx, c.title(), (gl != null) ? 14 : 15, true, 0xFFFFFFFF);
		ti.setSingleLine(true);
		ti.setEllipsize(TextUtils.TruncateAt.END);
		ti.setPadding(dp(10), 0, 0, 0);
		head.addView(ti, new LinearLayout.LayoutParams(0, -2, 1f));
		f.addView(head);
		f.addView(new View(ctx), new LinearLayout.LayoutParams(-1, 0, 1f));
		if (gl != null) {
			TextView val = text(ctx, "", 28, true, 0xFFFFFFFF);
			val.setText(gl.big());
			val.setSingleLine(true);
			val.setEllipsize(TextUtils.TruncateAt.END);
			me.aap.fermata.ui.view.YoldaLive.Data ld = liveOf(ctx, c.type());
			if ((ld != null) && (gl.big().length() <= 9)) { // değerin sağında küçük göstergesi
				LinearLayout vr = hrow(ctx);
				vr.setGravity(Gravity.CENTER_VERTICAL);
				vr.addView(val, new LinearLayout.LayoutParams(0, -2, 1f));
				vr.addView(liveView(ctx, ld, lk), new LinearLayout.LayoutParams(dp(ld.round() ? 36 : 54), dp(ld.round() ? 36 : 30)));
				f.addView(vr);
			} else f.addView(val);
			String nt = gl.l2().isEmpty() ? gl.l1() : gl.l2();
			TextView note = text(ctx, nt, 13, true, gl.l2().isEmpty() ? 0xFFC5CBD8 : gl.color());
			note.setSingleLine(true);
			note.setEllipsize(TextUtils.TruncateAt.END);
			f.addView(note);
			return f;
		}
		TextView sub = text(ctx, lk.sub, 12, false, 0xFFC5CBD8);
		sub.setSingleLine(true);
		sub.setEllipsize(TextUtils.TruncateAt.END);
		f.addView(sub);
		// yenilenen kart (ör. Medya, videolar yüklenince): alçak satırda sıkı düzen; yoksa ad alttan kesiliyordu
		if ((panoRowH > 0) && (panoRowH < dp(112))) panoCardTight(f, panoRowH);
		return f;
	}

	/** Pano / ızgara satır yüksekliği (ölçülünce). */
	private int panoRowH;

	/**
	 * Yatay Pano (araç ekranı): solda boydan Şimdi çalıyor kartı (büyük oynat, ad, Ses / Favoriler / Aç), sağda
	 * selam + saat + ayar / görünüm / mikrofon, altında 3 sütun renkli kartlar (kayar), en altta Ev · İş ·
	 * Benzinlik · Otopark.
	 */
	/** Pano'da Şimdi çalıyor / video alanının boyu: 0 küçük, 1 orta, 2 büyük (kartlar 3 / 2 / 1 sütun). */
	static final String PREF_PANO_SIZE = "pano_now_size";
	static final float[] PANO_NOW = {0.36f, 0.5f, 0.70f}; // büyükte video daha geniş
	static final int[] PANO_COLS = {3, 2, 1};
	/** Tek Cam: sağdaki cam tek sütun, oynatıcı biraz daha geniş. */
	private static final float[] ONE_NOW = {0.42f, 0.54f, 0.64f}, ONE_SLIM = {0.47f, 0.59f, 0.68f}; // büyükte de kart adları kesilmesin

	/** Tek Cam'da oynatıcının payı: araç ekranında ve yatay telefonda sağdaki cam da soldaki kadar dar (kullanıcı isteği 28 Ara). */
	private static float oneNow(Context ctx, int size) {
		int w = YoldaStyle.widthDp(ctx);
		return ((w >= 720) && (w < 1100)) ? ONE_SLIM[size] : ONE_NOW[size];
	}

	private int panoSize() {
		Context ctx = getContext();
		int v = (ctx == null) ? 1 : prefs(ctx).getInt(PREF_PANO_SIZE, 1); // varsayılan orta: video yarım, kartlar 2 sütun
		return ((v < 0) || (v >= PANO_NOW.length)) ? 0 : v;
	}

	/** Yatay Pano kurulurken video küçük pencerede oynuyor muydu (sol Şimdi çalıyor kartı yerine video). */
	private boolean panoBuiltWithVideo;

	/** Videoyu Şimdi çalıyor kartının alanına yerleştir (alan null: video eski yerine). */
	@Nullable
	private View phOverlay;
	private final Runnable hideOverlay = () -> {
		View o = phOverlay;
		if ((o == null) || !o.isAttachedToWindow()) return;
		o.animate().alpha(0f).setDuration(300).start();
		View z = phResize; // büyüt / küçült de onlarla gider: videonun köşesinde hep duruyordu
		if (z == null) return;
		z.animate().alpha(0f).setDuration(300).start();
		z.setClickable(false); // görünmezken dokunma videoya geçsin
	};

	/** Pano videosu: üstteki ad / düğme şeridini göster, 5 sn sonra gizle (videoyu kapatmasın). */
	private void showVideoOverlay() {
		View o = phOverlay;
		if (o == null) return;
		o.animate().cancel();
		o.setAlpha(1f);
		showResize();
		o.removeCallbacks(hideOverlay);
		o.postDelayed(hideOverlay, 5000);
	}

	/** "● Canlı yayın": noktası yalnız çalarken kırmızı. */
	private static CharSequence liveDot(boolean playing) {
		android.text.SpannableString s = new android.text.SpannableString("●  Canlı yayın");
		s.setSpan(new android.text.style.ForegroundColorSpan(playing ? 0xFFFF6B5E : 0x80FFFFFF), 0, 1, 0);
		s.setSpan(new android.text.style.RelativeSizeSpan(.72f), 0, 1, 0);
		return s;
	}

	private void showResize() {
		View z = phResize;
		if (z == null) return;
		z.animate().cancel();
		z.setAlpha(1f);
		z.setClickable(true);
	}

	/**
	 * YouTube videosu da TV gibi oynatıcının bütün alanını doldurur: ad ve düğmeler videonun altında ayrı satır değil
	 * (kullanıcı 28 Ara), üstünde durur ve birkaç saniye sonra kaybolur. Video duruyorken kaybolmazlar.
	 */
	private void tubeOver(boolean on, boolean playing) {
		LinearLayout nr = phNowRow;
		FrameLayout art = phArt;
		if (gridBuilt || (nr == null) || (art == null)) return;
		boolean is = tubeRowHome != null;
		if (on && !is) {
			if (!(nr.getParent() instanceof LinearLayout from)) return;
			tubeRowHome = from;
			tubeRowLp = nr.getLayoutParams();
			tubeRowPad = new int[]{nr.getPaddingLeft(), nr.getPaddingTop(), nr.getPaddingRight(), nr.getPaddingBottom()};
			from.removeView(nr);
			nr.setPadding(dp(14), dp(18), dp(12), dp(10));
			GradientDrawable sc = new GradientDrawable(GradientDrawable.Orientation.BOTTOM_TOP, new int[]{0xB3000000, 0x00000000});
			float rr = dp(22);
			sc.setCornerRadii(new float[]{0, 0, 0, 0, rr, rr, rr, rr});
			phOverlay = overVideo(getContext(), getActivityDelegate(), art, nr, sc);
			showVideoOverlay();
		} else if (!on && is) {
			View box = (View) nr.getParent();
			box.removeCallbacks(hideOverlay);
			box.animate().cancel();
			((ViewGroup) box).removeView(nr);
			art.removeView(box);
			phVideoLine = null;
			nr.setPadding(tubeRowPad[0], tubeRowPad[1], tubeRowPad[2], tubeRowPad[3]);
			tubeRowHome.addView(nr, tubeRowLp);
			tubeRowHome = null;
			phOverlay = null;
			showResize();
		} else if (on && !playing) showVideoOverlay();
	}

	/** Videonun üstündeki alt şerit: ilerleme çizgisi (süresi olan videoda; sürükleyince sarar), altında ad ve düğmeler. */
	private View overVideo(Context ctx, MainActivityDelegate a, FrameLayout art, LinearLayout nr, GradientDrawable shade) {
		LinearLayout box = new LinearLayout(ctx) {
			@Override
			public boolean dispatchTouchEvent(android.view.MotionEvent e) { // sararken düğmeler kaybolmasın
				if (e.getActionMasked() == android.view.MotionEvent.ACTION_DOWN) wake = getAlpha() < .2f;
				if (phOverlay == this) showVideoOverlay();
				return wake || super.dispatchTouchEvent(e); // görünmezken ilk dokunuş yalnız gösterir
			}

			private boolean wake;
		};
		box.setOrientation(LinearLayout.VERTICAL);
		box.setBackground(shade);
		me.aap.fermata.ui.view.YoldaSeekLine line = homeSeek(ctx, a);
		line.setWave(false);
		line.setLine(.62f, dp(16), dp(4));
		line.setColors(0x59FFFFFF, YoldaMetal.on(ctx) ? YoldaMetal.tone(ctx).hi() : YoldaKokpitPalette.blend(YoldaStyle.signal(ctx) | 0xFF000000, 0xFFFFFFFF, .45f));
		line.setVisibility(View.GONE);
		phVideoLine = line;
		LinearLayout.LayoutParams ll = new LinearLayout.LayoutParams(-1, dp(44));
		ll.bottomMargin = -dp(22); // satırın üst payıyla örtüşür: düğmeler çizgiden uzaklaşmasın
		box.addView(line, ll);
		box.addView(nr, new LinearLayout.LayoutParams(-1, -2));
		art.addView(box, new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM));
		return box;
	}

	/** Videonun üstündeki ilerleme çizgisi; süresi bilinmeyen ve canlı videoda görünmez. */
	@Nullable
	private me.aap.fermata.ui.view.YoldaSeekLine phVideoLine;

	/** Ad ve düğme satırının video dışındaki yeri. */
	@Nullable
	private LinearLayout tubeRowHome;
	private ViewGroup.LayoutParams tubeRowLp;
	private int[] tubeRowPad;

	private void placeInlineVideo(@Nullable View area) {
		try {
			me.aap.fermata.ui.view.BodyLayout body = getActivityDelegate().getBody();
			if ((area == null) || (area.getWidth() == 0)) {
				body.setYoldaInlineRect(null);
				return;
			}
			int[] p = new int[2], q = new int[2];
			area.getLocationInWindow(p);
			body.getLocationInWindow(q);
			int x = p[0] - q[0], y = p[1] - q[1];
			body.setYoldaInlineRect(new android.graphics.Rect(x, y, x + area.getWidth(), y + area.getHeight()));
			if (root != null) for (int i = 0; i < root.getChildCount(); i++) { // sayfanın kendi zemini varsa saydam
				View ch = root.getChildAt(i);
				if (ch.getClass().getSimpleName().contains("Backdrop")) ch.setVisibility(View.INVISIBLE);
			}
		} catch (Throwable ex) {
			YoldaLog.add("Video karta yerleştirilemedi: " + ex.getClass().getSimpleName());
		}
	}

	/** Kullanıcı videoyu tam ekran yaptı mı (ana ekran arkada kalır, yeniden kurulmaz). */
	private boolean userFullVideo() {
		try {
			me.aap.fermata.ui.view.BodyLayout b = getActivityDelegate().getBody();
			return (b != null) && b.isVideoMode() && getActivityDelegate().yoldaUserFull;
		} catch (Throwable ex) {
			return false;
		}
	}

	private boolean inlineVideoShown() {
		try {
			return getActivityDelegate().getBody().isBothMode();
		} catch (Throwable ex) {
			return false;
		}
	}

	private View panoWide(Context ctx) {
		MainActivityDelegate a = getActivityDelegate();
		panoBuiltWithVideo = inlineVideoShown();
		phVideoLine = null;
		tubeRowHome = null;
		phStrip = null;
		phStation = null;
		phStationId = null;
		oneRadio = nowRadio = false;
		panoRowH = 0;
		phProgress = null;
		phSongRow = phNowRow = oneCol = null;
		phMelt = null;
		phLineSlot = null;
		phNowThumb = null;
		android.util.DisplayMetrics dm = getResources().getDisplayMetrics();
		// Üstte solda video / Şimdi çalıyor, sağda kartlar; altta tam genişlikte kısayol şeridi
		// (Ses, Favoriler, Aç, Ev, İş, Benzinlik, Otopark)
		LinearLayout outer = new LinearLayout(ctx);
		outer.setOrientation(LinearLayout.VERTICAL);
		// sol sütun varken alt şerit "Merhaba Yolda" ile aynı çizgide biter
		boolean withRail = v5() && a.isYoldaRailVisible();
		int side = dp(withRail ? YoldaStyle.INSET : 16);
		outer.setPadding(side, dp(withRail ? YoldaStyle.TOP : 8), side, dp(8)); // yatayda üstte durum çubuğu payı gereksiz (boşluk kalıyordu)
		LinearLayout rootRow = hrow(ctx);
		rootRow.setGravity(Gravity.TOP);
		outer.addView(rootRow, new LinearLayout.LayoutParams(-1, 0, 1f));
		LinearLayout bar = oneBuilt ? new YoldaOne.Dock(ctx, a.isCarActivity()) : hrow(ctx);
		if (oneBuilt) oneDock = bar;
		bar.setGravity(Gravity.CENTER_VERTICAL);

		// ---- Sol: Şimdi çalıyor (oynatıcı) ----
		// kartlarla aynı cam zemin; üstte oynatıcı alanı (video burada oynar), altta ne çaldığı ve düğmeler
		LinearLayout now = new LinearLayout(ctx);
		now.setOrientation(LinearLayout.VERTICAL);
		now.setPadding(dp(12), dp(12), dp(12), dp(10));
		YoldaKokpitPalette nk = kp();
		GradientDrawable nb = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
				new int[]{nk.well(), nk.wellEnd()});
		nb.setCornerRadius(dp(YoldaGlass.liquid(ctx) ? 32 : 26));
		nb.setStroke(Math.max(1, dp(1)), nk.line());
		YoldaGlass.paint(now, nb);
		phRoad = null;
		if (!panoBuiltWithVideo && !gridBuilt && !oneBuilt && me.aap.fermata.ui.view.YoldaWorld.on(ctx)) // yalnız "Hareketli yol" seçiliyken: çalan şarkının kapağı ufukta, yazı ve düğmeler altta
			phRoad = YoldaRoad.player(now, YoldaGlass.liquid(ctx) ? 32 : 26, 76, skyCalm(), a.isCarActivity());
		if (oneBuilt) {
			oneNow = now;
			now.setBackground(phMelt = new me.aap.fermata.ui.view.YoldaMelt(ctx)); // oynatıcının kutusu yok; geniş yerde yalnız eriyen kapak
			oneSide = false;
			oneCol = new LinearLayout(ctx);
			oneCol.setOrientation(LinearLayout.VERTICAL);
			oneCol.setGravity(Gravity.CENTER_VERTICAL);
			oneCol.setClipChildren(false);
			now.addOnLayoutChangeListener((v, l, t2, r, b, ol, ot, orr, ob) -> {
				if ((r - l) != (orr - ol)) v.post(() -> {
					if (isAdded() && (oneNow == v) && (phSongRow != null)) songRow(phSongRow.getVisibility() == View.VISIBLE);
				});
			});
			now.setPadding(0, 0, dp(6), 0); // kapak ve video yan camlarla aynı çizgide başlar
		}
		FrameLayout art = new FrameLayout(ctx);
		GradientDrawable ag = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
				new int[]{YoldaStyle.alpha(YoldaGlass.primary(ctx, t.accent | 0xFF000000), 0.34f), YoldaStyle.alpha(nk.deep(), 0.9f)});
		ag.setCornerRadius(dp(22));
		YoldaGlass.paintSoft(art, ag);
		phArt = art;
		if (phRoad != null) art.setBackground(null); // sahne bütün kartta
		phArtBg = art.getBackground();
		art.setClickable(true);
		art.setOnClickListener(v -> { // çalan yoksa kartta yazan son yayını aç (müzik çalar ekranı değil)
			if (!playShownLast(a)) YoldaNowPlaying.open(a);
		});
		addArtLayers(ctx, a, art);
		addQuickStart(ctx, a, art);
		createLiveBadge(ctx);
		// "Akdeniz" imzası: oynatıcı alanının sağ alt köşesinde, sabit
		TextView sig = signature(ctx);
		sig.setTextSize(26);
		sig.setTag("yolda_signature");
		FrameLayout.LayoutParams sgl = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.END);
		sgl.rightMargin = dp(12);
		sgl.bottomMargin = dp(4);
		if (panoBuiltWithVideo) sig.setVisibility(View.GONE); // düğmeler videonun üstünde: imza "sonraki"ye biniyordu
		art.addView(sig, sgl);
		now.addView(art, new LinearLayout.LayoutParams(-1, 0, 1f));
		LinearLayout nr = panoNowRow(ctx, a);
		// video oynarken ad ve düğmeler videonun üstünde (altta ayrı satır videoyu küçültüyordu): aşağıda yerleşir
		if (!panoBuiltWithVideo) {
			me.aap.fermata.ui.view.YoldaSeekLine line = homeSeek(ctx, a); // şarkının neresinde; canlıda ve süre bilinmeyince görünmez
			line.setVisibility(View.GONE);
			phProgress = line;
			// çalan varken iki satır: üstte kapak, ad ve sanatçı (kartın tam eninde); altta ilerleme ve düğmeler
			LinearLayout song = hrow(ctx);
			song.setGravity(Gravity.CENTER_VERTICAL);
			song.setVisibility(View.GONE);
			phSongRow = song;
			now.addView(song, oneBuilt ? new LinearLayout.LayoutParams(-1, 0, 1f) : new LinearLayout.LayoutParams(-1, -2));
			if (oneBuilt) song.addOnLayoutChangeListener((v, l, t2, r, b, ol, ot, orr, ob) -> v.post(this::sizeOneCover));
			FrameLayout slot = new FrameLayout(ctx);
			slot.setPadding(0, 0, dp(8), 0);
			slot.setVisibility(View.GONE);
			slot.addView(line, new FrameLayout.LayoutParams(-1, -1));
			phLineSlot = slot;
			if (oneBuilt) { // ilerleme bütün ende, düğmeler ortada
				line.setBundle(true);
				line.setColors(0x47FFFFFF, YoldaMetal.on(ctx) ? YoldaMetal.tone(ctx).hi() : YoldaKokpitPalette.blend(YoldaStyle.signal(ctx) | 0xFF000000, 0xFFFFFFFF, .45f)); // tek ton
				song.setClipChildren(false);
				for (ViewGroup g : new ViewGroup[]{nr, now, rootRow, outer}) g.setClipChildren(false); // oynat düğmesinin ışığı altta düz kesiliyordu
				slot.setPadding(0, 0, 0, 0);
				LinearLayout.LayoutParams sll = new LinearLayout.LayoutParams(-1, dp(46)); // yer 22 dp, dokunma alanı 46
				sll.topMargin = -dp(12);
				sll.bottomMargin = -dp(23); // çizginin ortası son satırın üst kenarında (yan camlardaki çizgiyle aynı)
				slot.setClipChildren(false); // sararken süre yazısı çizginin üstüne taşar
				phStrip = new me.aap.fermata.ui.view.YoldaStationStrip(ctx, oneTone(ctx), YoldaStations::genre, pi -> {
					YoldaLog.add("İstasyon şeridi: " + pi.getName());
					a.getBody().playItem(pi);
					root.postDelayed(this::updatePhoneLive, 300);
				});
				phStrip.setVisibility(View.GONE);
				slot.addView(phStrip, new FrameLayout.LayoutParams(-1, -1));
				now.addView(slot, sll);
				nr.setGravity(Gravity.CENTER);
				nr.setPadding(0, 0, 0, 0);
			} else nr.addView(slot, 0, new LinearLayout.LayoutParams(0, -1, 1f));
			phNowRow = nr;
			now.addView(nr, new LinearLayout.LayoutParams(-1, -2));
			phOverlay = null;
		}
		addPanoPlayerChips(ctx, a, bar);
		int size = panoSize();
		float nw = oneBuilt ? oneNow(ctx, size) : PANO_NOW[size];
		if (!gridBuilt) rootRow.addView((oneBuilt && carBuilt && !panoBuiltWithVideo) ? carMid(ctx, a, now) : now, new LinearLayout.LayoutParams(0, -1, nw)); // ızgarada sol video alanı yok
		addPanoResizeButton(ctx, art, size);
		placePanoVideo(ctx, a, outer, now, art, nr);

		// ---- Sağ: selam + saat, kartlar, hızlı erişim ----
		LinearLayout right = new LinearLayout(ctx);
		right.setOrientation(LinearLayout.VERTICAL);
		right.setPadding(gridBuilt ? 0 : dp(YoldaStyle.GAP), 0, 0, 0);
		boolean rail = railWanted(ctx); // v3: geniş yatayda sol sütun (başlık şeridi yerine)
		if (!rail) {
			LinearLayout head = wideHeader(ctx, a, dm);
			// başlık şeridi: ekranın tam genişliğinde, video ve kartların üstünde
			LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(-1, dp(withRail ? YoldaStyle.TITLE_ROW : 56));
			hlp.bottomMargin = dp(withRail ? YoldaStyle.GAP : 8);
			outer.addView(head, 0, hlp);
			if (gridBuilt) addDashPortraitHeader(ctx, Math.round(dm.widthPixels / dm.density), outer); // dikeyde saat ve imza Panel'deki satırda
		} else {
			outer.setPadding(0, 0, 0, 0);
			sig.setVisibility(View.GONE); // imza sol sütunda
		}

		addPanoCards(ctx, dm, right);

		addPanoNavChips(ctx, a, bar);
		LinearLayout.LayoutParams ql = new LinearLayout.LayoutParams(-1, -2);
		ql.topMargin = dp(YoldaStyle.GAP);
		rootRow.addView(right, new LinearLayout.LayoutParams(0, -1, gridBuilt ? 1f : (1f - nw)));
		if (rail) { // v3: sol sütun; kısayolların hepsi sütuna sığdıysa alttaki şerit yok
			View w = railWrap(ctx, a, outer);
			if (v5() && a.isYoldaRailVisible()) { // Ev, İş, Benzin, Park sol sütunda: şeritte Kişiler, Müzik, TV
				dropBarChips(bar, java.util.Arrays.asList("Ev", "İş", "Benzinlik", "Otopark"));
				outer.addView(bar, ql);
			} else if (railShortcuts < 4) { // şeritte yalnız sol sütuna sığmayan kısayollar: tekrar ve kesik ad yok
				dropBarChips(bar, java.util.Arrays.asList("Ev", "İş", "Benzinlik", "Otopark").subList(0, railShortcuts));
				outer.addView(barScroll(ctx, bar), ql);
			}
			updatePhoneLive();
			return w;
		}
		// v5 sol sütunda Ev / İş / Benzinlik / Otopark zaten var: şeritte tekrarı altı düğmeyi sıkıştırıp adları
		// "S…", "B…" diye kesiyordu
		if (v5() && a.isYoldaRailVisible()) {
			dropBarChips(bar, java.util.Arrays.asList("Ev", "İş", "Benzinlik", "Otopark"));
			outer.addView(bar, ql);
		} else if (wideScreen()) outer.addView(barScroll(ctx, bar), ql);
		else {
			ql.height = dp(64);
			outer.addView(quickRow(ctx, a), ql);
		}
		updatePhoneLive();
		return outer;
	}

	/** Oynatıcının yerinde, bir şey çalmıyorken araba durur (Ayarlar: Arabam). */
	private View carMid(Context ctx, MainActivityDelegate a, View now) {
		FrameLayout mid = new FrameLayout(ctx);
		mid.setClipChildren(false);
		mid.addView(now, new FrameLayout.LayoutParams(-1, -1));
		View.OnClickListener go = v -> {
			YoldaStyle.haptic(v);
			var cb = a.getMediaSessionCallback();
			if (!cb.isPlaying() && !playShownLast(a)) YoldaNowPlaying.togglePlay(a);
			root.postDelayed(this::updatePhoneLive, 300);
		};
		ImageView play = roundButton(ctx, R.drawable.yi_play, "Oynat", go);
		GradientDrawable pb = new GradientDrawable();
		pb.setShape(GradientDrawable.OVAL);
		paintMain(ctx, play, pb, 0xFFF6F1F4);
		play.setImageTintList(ColorStateList.valueOf(mainInk(ctx, 0xFF2A1C33)));
		play.setPadding(dp(12), dp(12), dp(12), dp(12));
		carStage = new me.aap.fermata.ui.view.YoldaCarStage(ctx, play, go);
		carStage.setVisibility(View.GONE);
		lastTripAt = 0;
		carStage.setFeed(this::fillStage);
		mid.addView(carStage, new FrameLayout.LayoutParams(-1, -1));
		return oneMid = mid;
	}

	/** Duraklatılan şarkı bu kadar durunca yerine araba gelir; kapsül şarkıyı sürdürür. */
	private static final long PAUSED_MS = 90_000;

	/** Araba mı oynatıcı mı görünsün; arabanın üstündeki yazılar. */
	private void fillStage() {
		me.aap.fermata.ui.view.YoldaCarStage s = carStage;
		Context ctx = getContext();
		if ((s == null) || (ctx == null) || !isAdded() || (oneNow == null)) return;
		MainActivityDelegate a = getActivityDelegate();
		var cb = a.getMediaSessionCallback();
		MediaLib.PlayableItem pi = a.getCurrentPlayable();
		boolean playing = cb.isPlaying() || YoldaMusicPlayer.webPlaying();
		long now = android.os.SystemClock.elapsedRealtime();
		if (playing || (pi == null)) pausedAt = 0;
		else if (pausedAt == 0) pausedAt = now;
		String title = (restNow != null) ? restNow.name() : YoldaNowPlaying.titleOf(cb);
		if ((title == null) && (pi != null)) title = pi.getName();
		boolean tube = (phTubeBox != null) && (phTubeBox.getVisibility() == View.VISIBLE);
		boolean car = (songForTest == null) && !playing && !tube
				&& ((pi == null) ? ((restNow != null) || (title == null)) : (!pi.isVideo() && (now - pausedAt >= PAUSED_MS)));
		if (car != (s.getVisibility() == View.VISIBLE)) {
			View in = car ? s : oneNow;
			s.setVisibility(car ? View.VISIBLE : View.GONE);
			oneNow.setVisibility(car ? View.INVISIBLE : View.VISIBLE);
			in.animate().cancel();
			in.setAlpha(me.aap.fermata.ui.view.YoldaMotion.still() ? 1f : 0f);
			in.animate().alpha(1f).setDuration(280).start();
		}
		if (!car) return;
		String head, line;
		YoldaRoute.Plan p = YoldaGuide.plan();
		if ((p != null) && YoldaGuide.there()) {
			head = "Vardın";
			line = YoldaGuide.label();
		} else if (p != null) {
			String to = YoldaGuide.label();
			head = (to.isEmpty() ? "Hedefe" : to.equals("Ev") ? "Eve" : to.equals("İş") ? "İşe" : to) + " " + YoldaRoute.time(YoldaGuide.seconds());
			YoldaRoute.Slow z = YoldaRoute.slow(p, YoldaGuide.progress());
			line = YoldaRoute.dist(YoldaGuide.left()) + ((p.live() && (z == null)) ? " · yol açık" : (" · varış " + YoldaGuide.arrival()));
		} else if (s.isRear()) {
			head = "İyi yolculuklar";
			int m = YoldaRadar.tripMeters();
			line = (m < 100) ? "" : (YoldaDriveCore.distText(m) + " · " + YoldaCardStats.elapsed(System.currentTimeMillis() - YoldaRadar.trip.startedAt()));
		} else {
			head = "Yola hazır";
			if ((lastTripAt == 0) || (now - lastTripAt > 60_000)) { // kayıtlar diskte: dakikada bir okunur
				lastTripAt = now;
				List<YoldaRadar.TripItem> l = YoldaRadar.tripItems(ctx);
				List<YoldaDriveCore.TripRec> recs = new ArrayList<>();
				for (YoldaRadar.TripItem x : l) recs.add(x.rec());
				int week = YoldaCardStats.week(recs, System.currentTimeMillis()).meters();
				Object[] care = YoldaCarCare.nearest(ctx, System.currentTimeMillis()); // iki aydan yakınsa
				boolean soon = (care != null) && ((int) care[1] <= 60);
				s.setFacts((week < 1000) ? "" : YoldaDriveCore.distText(week), "bu hafta", soon ? YoldaCarCare.left((int) care[1]) : "", soon ? YoldaCarCare.brief((String) care[0]) : "");
				lastTripText = l.isEmpty() ? "" : ("Son yolculuk " + YoldaDriveCore.distText(l.get(0).rec().meters()) + " · " + YoldaCardStats.elapsed(l.get(0).rec().durationMs()));
			}
			line = lastTripText;
		}
		s.set(head, line, (title == null) ? null : YoldaPlayHistory.cleanTitle(title), "Kaldığın yerden");
	}

	/** Alt şeritten adı verilen düğmeleri kaldırır (sol sütunda zaten olanlar); ilk düğmenin sol boşluğu sıfırlanır. */
	private static void dropBarChips(LinearLayout bar, List<String> names) {
		for (int i = bar.getChildCount() - 1; i >= 0; i--) {
			CharSequence d = bar.getChildAt(i).getContentDescription();
			if ((d != null) && names.contains(d.toString())) bar.removeViewAt(i);
		}
		if (bar.getChildCount() > 0) {
			ViewGroup.LayoutParams l0 = bar.getChildAt(0).getLayoutParams();
			if (l0 instanceof LinearLayout.LayoutParams ll) ll.leftMargin = 0;
		}
	}

	/**
	 * Oynatıcı alanının katmanları: kartta oynatılamayan video için kapak resmi ve YouTube web oynatıcısının
	 * taşındığı kutu (dokununca tam ekran).
	 */
	private void addArtLayers(Context ctx, MainActivityDelegate a, FrameLayout art) {
		phArtCover = new ImageView(ctx);
		phArtCover.setScaleType(ImageView.ScaleType.CENTER_CROP);
		phArtCover.setVisibility(View.GONE);
		phArtCover.setClipToOutline(true);
		phArtCover.setOutlineProvider(new android.view.ViewOutlineProvider() {
			@Override
			public void getOutline(View v, android.graphics.Outline o) {
				o.setRoundRect(0, 0, v.getWidth(), v.getHeight(), dp(22));
			}
		});
		art.addView(phArtCover, new FrameLayout.LayoutParams(-1, -1));
		addRecord(ctx, art);
		phArtCoverKey = null;
		// YouTube görüntüsü (web oynatıcısı) buraya taşınır; üstündeki saydam katman dokununca tam ekran açar
		phTubeBox = me.aap.fermata.ui.view.YoldaPerch.mini(ctx); // YouTube sayfası buraya pencereden ayrılmadan geçer
		phTubeBox.setVisibility(View.GONE);
		phTubeBox.setClipToOutline(true);
		phTubeBox.setOutlineProvider(new android.view.ViewOutlineProvider() {
			@Override
			public void getOutline(View v, android.graphics.Outline o) {
				o.setRoundRect(0, 0, v.getWidth(), v.getHeight(), dp(22));
			}
		});
		View tubeTap = new View(ctx);
		tubeTap.setClickable(true);
		tubeTap.setContentDescription("YouTube'u tam ekran aç");
		tubeTap.setOnClickListener(v -> {
			me.aap.fermata.ui.view.YoldaTubeInline.restore();
			YoldaNowPlaying.open(a);
		});
		tubeTap.setOnTouchListener((v, e) -> {
			if (e.getActionMasked() == android.view.MotionEvent.ACTION_DOWN) showVideoOverlay();
			return false;
		});
		phTubeBox.addView(tubeTap, new FrameLayout.LayoutParams(-1, -1));
		art.addView(phTubeBox, new FrameLayout.LayoutParams(-1, -1));
	}

	/**
	 * Çalan yokken oynatıcı alanında hızlı başlat (Müzik · TV · YouTube): alan yüksekse etiketli dikey liste,
	 * değilse yan yana.
	 */
	private void addQuickStart(Context ctx, MainActivityDelegate a, FrameLayout art) {
		phQuickTall = quickStart(ctx, a, true);
		FrameLayout.LayoutParams qtl = new FrameLayout.LayoutParams(-1, -1); // üç düğme alanı eşit doldurur
		qtl.setMargins(dp(14), dp(12), dp(14), dp(12));
		art.addView(phQuickTall, qtl);
		phQuickWide = quickStart(ctx, a, false);
		// yan yana düğmeler boş alanın ortasında (sol üstte sıkışık duruyordu)
		FrameLayout.LayoutParams qwl = new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER);
		art.addView(phQuickWide, qwl);
		phQuickTall.setVisibility(View.GONE);
		phQuickWide.setVisibility(View.GONE);
		art.addOnLayoutChangeListener((v, l, t2, r, b, ol, ot, orr, ob) -> {
			if ((b - t2) != (ob - ot)) v.post(this::updateQuickStart);
		});
	}

	/** Canlı yayında video oynarken sol üstte görünen "● CANLI" rozeti. */
	private void createLiveBadge(Context ctx) {
		TextView lb = text(ctx, "", 11, true, 0xFFFFFFFF);
		lb.setText(liveTag());
		lb.setLetterSpacing(0.08f);
		lb.setGravity(Gravity.CENTER_VERTICAL);
		lb.setPadding(dp(10), 0, dp(10), 0);
		GradientDrawable lbg = new GradientDrawable();
		lbg.setCornerRadius(dp(999));
		lbg.setColor(0x8C0E0812);
		lb.setBackground(lbg);
		lb.setVisibility(View.GONE);
		phLiveBadge = lb;
	}

	/** Şimdi çalıyor satırı: kaynak simgesi, ad ve durum; önceki · oynat / duraklat · sonraki. */
	private LinearLayout panoNowRow(Context ctx, MainActivityDelegate a) {
		LinearLayout nr = hrow(ctx);
		nr.setGravity(Gravity.CENTER_VERTICAL);
		nr.setPadding(0, dp(10), 0, 0);
		phNowPlate = new FrameLayout(ctx);
		phNowIcon = new ImageView(ctx);
		phNowIcon.setImageResource(R.drawable.yi_live);
		phNowPlate.addView(phNowIcon, new FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER));
		phNowThumb = new ImageView(ctx) { // çalan şarkının küçük kapağı (radyoda istasyonun resmi)
			@Override
			public void setAlpha(float a) { // kapak oynatıcıdan dönerken uçar: eriyen resim de onunla görünür
				super.setAlpha(a);
				if (phMelt != null) phMelt.setAlpha(Math.round(255 * a));
			}
		};
		if (oneBuilt) YoldaOne.cover(phNowThumb);
		phNowThumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
		phNowThumb.setContentDescription("Çalanın kapağı");
		phNowThumb.setVisibility(View.GONE);
		phNowThumb.setClipToOutline(true);
		phNowThumb.setOutlineProvider(new android.view.ViewOutlineProvider() {
			@Override
			public void getOutline(View v, android.graphics.Outline o) {
				o.setRoundRect(0, 0, v.getWidth(), v.getHeight(), dp(oneBuilt ? 24 : 14));
			}
		});
		GradientDrawable edge = new GradientDrawable();
		edge.setCornerRadius(dp(oneBuilt ? 24 : 14));
		edge.setStroke(Math.max(1, dp(1)), 0x59FFFFFF);
		phNowThumb.setForeground(edge);
		phNowPlate.addView(phNowThumb, new FrameLayout.LayoutParams(-1, -1));
		phNowThumbKey = null;
		LinearLayout.LayoutParams npl = new LinearLayout.LayoutParams(dp(40), dp(40));
		npl.rightMargin = dp(10);
		nr.addView(phNowPlate, npl);
		LinearLayout nt = new LinearLayout(ctx);
		nt.setOrientation(LinearLayout.VERTICAL);
		phNowTexts = nt;
		phNowTitle = new me.aap.fermata.ui.view.YoldaSongTitle(ctx, NOTHING, text(ctx, "", 20, true, 0xFFFFFFFF).getTextSize(), 0xFFFFFFFF);
		// kareye yakın ekranda Pano'nun oynatıcısı dar ama yüksek: uzun ad ikinci satıra iner
		if (!oneBuilt && (YoldaStyle.heightDp(ctx) >= 440)) ((me.aap.fermata.ui.view.YoldaSongTitle) phNowTitle).wrap(2);
		nt.addView(phNowTitle);
		phNowTag = text(ctx, "", 14, false, 0xFFD8DDE6);
		YoldaKit.shrinkable(phNowTag);
		nt.addView(phNowTag);
		if (oneBuilt) { // yazının kutusu yok, güneşin ve yolun üstünde durur: koyu gölge her zeminde okutur
			phNowTitle.setShadowLayer(dp(9), 0, dp(1), 0xF2000000);
			phNowTag.setShadowLayer(dp(7), 0, dp(1), 0xFF000000);
			phNowTag.setTextColor(0xFFF3F4F8);
			nt.setPadding(0, dp(6), 0, dp(6));
			nt.setBackground(new me.aap.fermata.ui.view.YoldaScrim(0x66000000));
		}
		nr.addView(nt, new LinearLayout.LayoutParams(0, -2, 1f));
		opensPlayer(a, phNowPlate, "Çalanın kapağı: oynatıcıyı aç");
		opensPlayer(a, nt, "Şimdi çalıyor: oynatıcıyı aç");
		phPrev = nowCtl(ctx, R.drawable.yi_prev, "Önceki", v -> skipShown(a, -1));
		nr.addView(phPrev, new LinearLayout.LayoutParams(dp(48), dp(48)));
		phPlay = roundButton(ctx, R.drawable.yi_play, "Oynat / duraklat", v -> {
			var cb = a.getMediaSessionCallback();
			if (cb.isPlaying()) cb.onPause();
			else if (!playShownLast(a)) YoldaNowPlaying.togglePlay(a);
			root.postDelayed(this::updatePhoneLive, 300);
		});
		GradientDrawable pb = new GradientDrawable();
		pb.setShape(GradientDrawable.OVAL);
		paintMain(ctx, phPlay, pb, 0xFFF6F1F4); // ana eylem: açık dolgu, koyu simge
		phPlay.setImageTintList(ColorStateList.valueOf(mainInk(ctx, 0xFF2A1C33)));
		phPlay.setPadding(dp(16), dp(16), dp(16), dp(16));
		LinearLayout.LayoutParams ppl = new LinearLayout.LayoutParams(dp(oneBuilt ? 66 : 60), dp(oneBuilt ? 66 : 60));
		ppl.leftMargin = ppl.rightMargin = dp(oneBuilt ? 18 : 6);
		nr.addView(phPlay, ppl);
		phNext = nowCtl(ctx, R.drawable.yi_next, "Sonraki", v -> skipShown(a, 1));
		nr.addView(phNext, new LinearLayout.LayoutParams(dp(48), dp(48)));
		return nr;
	}

	/** Alt şeridin (Pano, Izgara) ve Panel çiplerinin üç düğmesi (kullanıcı isteği 28 Ara; Favoriler kartta, seste ve Ayarlar'da): ad, simge, renk; hepsi eşit genişlikte. */
	private static final Object[][] QUICK = {{"Kişiler", R.drawable.yi_person, 0xFF4ADE80},
			{"Müzik", R.drawable.yi_music, 0xFFC084FC}, {"TV", R.drawable.yi_tv, 0xFF60A5FA}};

	private void openQuick(MainActivityDelegate a, String name) {
		switch (name) {
			case "Kişiler" -> a.showFragment(R.id.yolda_contacts_fragment);
			case "TV" -> ChannelsFragment.openSegment(a, false);
			default -> a.showFragment(R.id.yolda_music);
		}
	}

	private void addPanoPlayerChips(Context ctx, MainActivityDelegate a, LinearLayout bar) {
		for (Object[] q : QUICK) {
			String nm = (String) q[0];
			bar.addView(barChip(ctx, nm, (int) q[1], (int) q[2], v -> openQuick(a, nm)), barLp(bar.getChildCount() > 0));
		}
	}

	/** Sol sütun yokken şeritte yol kısayolları da var: sığmayan düğmeler yana kayar, adlar kesilmez. */
	private View barScroll(Context ctx, LinearLayout bar) {
		for (int i = 0; i < bar.getChildCount(); i++) {
			LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) bar.getChildAt(i).getLayoutParams();
			lp.width = -2;
			bar.getChildAt(i).setMinimumWidth(dp(84));
		}
		HorizontalScrollView sc = new HorizontalScrollView(ctx);
		sc.setHorizontalScrollBarEnabled(false);
		sc.setFillViewport(true);
		sc.addView(bar, new FrameLayout.LayoutParams(-2, -2));
		return sc;
	}

	/** Video alanını büyüt / küçült düğmesi (Küçük → Orta → Büyük; kartlar 3 → 2 → 1 sütun). */
	private void addPanoResizeButton(Context ctx, FrameLayout art, int size) {
		TextView rs = text(ctx, (size == 2) ? "−" : "+", 24, true, 0xFFFFFFFF);
		rs.setGravity(Gravity.CENTER);
		GradientDrawable rsb = new GradientDrawable();
		rsb.setShape(GradientDrawable.OVAL);
		rsb.setColor(0x55000000);
		YoldaGlass.paint(rs, rsb);
		rs.setContentDescription((size == 2) ? "Video alanını küçült" : "Video alanını büyüt");
		rs.setOnClickListener(v -> {
			prefs(ctx).edit().putInt(PREF_PANO_SIZE, (size + 1) % PANO_NOW.length).apply();
			rebuildPhone();
		});
		// alçak ekranda solda imza ve kaynak simgesi var: düğme üstlerine biniyordu, orada sağda durur
		boolean left = (phRoad != null) && (getResources().getConfiguration().screenHeightDp >= 352);
		FrameLayout.LayoutParams rsl = new FrameLayout.LayoutParams(dp(48), dp(48), Gravity.TOP | (left ? Gravity.START : Gravity.END)); // sahnede sağ üst güneşin / kapağın yeri
		rsl.topMargin = dp(8);
		rsl.setMarginStart(left ? 0 : dp(8));
		rsl.setMarginEnd(dp(8));
		art.addView(rs, rsl);
		phResize = rs;
	}

	/**
	 * Video kartın oynatıcı alanında oynarken: zemin kalkar, köşeler boyanır, ✕ ve CANLI rozeti eklenir; ad ve
	 * düğmeler videonun üstüne biner ve birkaç saniye sonra kaybolur.
	 */
	private void placePanoVideo(Context ctx, MainActivityDelegate a, LinearLayout outer, LinearLayout now, FrameLayout art, LinearLayout nr) {
		if (panoBuiltWithVideo) { // video bu kartın oynatıcı alanında oynar; altta ne çaldığı ve düğmeler kalır
			// video yüzeyi sayfanın arkasında çizilir: kartın ve sayfanın yarı saydam zemini videonun önünde siyah
			// perde gibi duruyordu; video oynarken zemin yok (Panel'de de böyle)
			now.setBackground(null);
			outer.setBackground(null);
			GradientDrawable vf = new GradientDrawable();
			vf.setCornerRadius(dp(16));
			vf.setStroke(Math.max(1, dp(1)), 0x33FFFFFF);
			art.setBackground(vf);
			// video ayrı yüzeyde çizildiği için kırpılamıyor: köşeler arkadaki zeminle boyanır (oval köşe)
			art.addView(new me.aap.fermata.ui.view.YoldaVideoCorners(ctx, dp(16), 0x33FFFFFF), 0,
					new FrameLayout.LayoutParams(-1, -1));
			// ✕ sol üstte: videoyu doğrudan kapat
			ImageView cx = roundButton(ctx, R.drawable.yi_close, "Videoyu kapat", v -> {
				YoldaStyle.haptic(v);
				a.yoldaClosePlayer();
			});
			GradientDrawable cxb = new GradientDrawable();
			cxb.setShape(GradientDrawable.OVAL);
			cxb.setColor(0x55000000);
			YoldaGlass.paint(cx, cxb);
			FrameLayout.LayoutParams cxl = new FrameLayout.LayoutParams(dp(48), dp(48), Gravity.TOP | Gravity.START);
			cxl.topMargin = cxl.leftMargin = dp(8);
			art.addView(cx, cxl);
			FrameLayout.LayoutParams lbl = new FrameLayout.LayoutParams(-2, dp(26), Gravity.TOP | Gravity.START);
			lbl.topMargin = dp(19);
			lbl.leftMargin = dp(62);
			art.addView(phLiveBadge, lbl);
			// alt şerit videonun üstünde: koyu geçişli zemin, birkaç saniye sonra kaybolur, dokununca geri gelir
			nr.setPadding(dp(12), dp(18), dp(12), dp(10));
			GradientDrawable sc = new GradientDrawable(GradientDrawable.Orientation.BOTTOM_TOP, new int[]{0xB3000000, 0x00000000});
			float rr = dp(16);
			sc.setCornerRadii(new float[]{0, 0, 0, 0, rr, rr, rr, rr});
			phNowPlate.setVisibility(View.GONE); // simge videoda gereksiz: ad için yer
			phPlay.setPadding(dp(12), dp(12), dp(12), dp(12));
			phOverlay = overVideo(ctx, a, art, nr, sc);
			showVideoOverlay();
			art.setOnTouchListener((v, e) -> {
				if (e.getActionMasked() == android.view.MotionEvent.ACTION_DOWN) showVideoOverlay();
				return false;
			});
			art.post(() -> placeInlineVideo(art));
			art.addOnLayoutChangeListener((v, l, t2, r, b, ol, ot, orr, ob) -> { // ölçü değişince yeniden yerleştir
				if (((r - l) != (orr - ol)) || ((b - t2) != (ob - ot)) || (l != ol) || (t2 != ot)) v.post(() -> placeInlineVideo(art));
			});
		} else if (!gridBuilt) art.post(() -> placeInlineVideo(null));
	}

	/**
	 * Pano'nun sağındaki kart ızgarası: sütun sayısı Pano boyuna göre; satırlar gerçek alana sığdırılır (alan
	 * değişince yeniden).
	 */
	private void addPanoCards(Context ctx, android.util.DisplayMetrics dm, LinearLayout right) {
		LinearLayout grid = new LinearLayout(ctx);
		int cols = gridBuilt ? gridCols(Math.round(dm.widthPixels / dm.density)) : oneBuilt ? 1 : PANO_COLS[panoSize()];
		// satır boyu daha ölçülürken kurulur: tahminle çizilip sonra düzelince alt satır bir an kesik görünüyordu
		ScrollView sv = new ScrollView(ctx) {
			@Override
			protected void onMeasure(int ws, int hs) {
				if (isAdded() && (MeasureSpec.getMode(hs) == MeasureSpec.EXACTLY)) panoRows(grid, MeasureSpec.getSize(hs), cols);
				super.onMeasure(ws, hs);
			}

			private int last = -1;
			private final Runnable settle = new Runnable() { // kaydırma bitince satır başına oturur: kart ortadan kesik kalmaz
				@Override
				public void run() {
					int y = getScrollY();
					if (y != last) {
						last = y;
						postDelayed(this, 80);
						return;
					}
					last = -1;
					int max = Math.max(0, grid.getHeight() - getHeight()), to = y, best = Integer.MAX_VALUE;
					for (int i = 0; i < grid.getChildCount(); i++) {
						int t = Math.min(max, grid.getChildAt(i).getTop());
						if (Math.abs(t - y) < best) {
							best = Math.abs(t - y);
							to = t;
						}
					}
					if (to != y) smoothScrollTo(0, to);
				}
			};

			@SuppressLint("ClickableViewAccessibility")
			@Override
			public boolean onTouchEvent(android.view.MotionEvent e) {
				boolean r = super.onTouchEvent(e);
				int m = e.getActionMasked();
				removeCallbacks(settle);
				if ((m == android.view.MotionEvent.ACTION_UP) || (m == android.view.MotionEvent.ACTION_CANCEL)) postDelayed(settle, 60);
				return r;
			}
		};
		sv.setVerticalScrollBarEnabled(false);
		sv.setOnScrollChangeListener((v, x, y, ox, oy) -> me.aap.fermata.ui.view.YoldaGlow.hold(250));
		grid.setOrientation(LinearLayout.VERTICAL);
		sv.addView(grid, new ScrollView.LayoutParams(-1, -2));
		int avail = dm.heightPixels - YoldaStyle.cutoutTop(ctx) - dp(12 + 12 + 56 + 8 + 56 + 8);
		int rowH = Math.max(dp(112), (avail - dp(YoldaStyle.GAP)) / 2);
		List<YoldaDeck.Card> cs = new ArrayList<>(phoneCards(ctx));
		phoneTileViews.clear();
		panoRowH = 0; // önceki düzenin satır boyu yeni kartlara bulaşmasın; yerleşince ölçülür
		wideTiles.clear();
		int at = 0;
		for (int[] spans : gridBuilt ? evenRows(cs.size(), cols) : bentoRows(cs.size(), cols)) {
			LinearLayout row = hrow(ctx);
			LinearLayout.LayoutParams rl = new LinearLayout.LayoutParams(-1, rowH);
			if ((at > 0) && !oneBuilt) rl.topMargin = dp(YoldaStyle.GAP); // ilk satır büyük oynatıcı kartıyla aynı çizgide başlar
			grid.addView(row, rl);
			int used = 0;
			for (int span : spans) {
				YoldaDeck.Card c = cs.get(at++);
				if (!gridBuilt && ((span > 1) || (cols == 1))) wideTiles.add(c.key());
				// geniş kart aradaki boşluğu da kaplar: altındaki iki kartla aynı kenarlarda biter
				LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams((span - 1) * dp(YoldaStyle.GAP), -1, span);
				if (used > 0) cl.leftMargin = dp(YoldaStyle.GAP);
				used += span;
				View tile = phoneTile(ctx, c);
				phoneTileViews.put(c.type(), tile);
				row.addView(tile, cl);
			}
			for (; used < cols; used++) {
				LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(0, -1, 1f);
				cl.leftMargin = dp(YoldaStyle.GAP);
				row.addView(new View(ctx), cl);
			}
		}
		if (oneBuilt) { // kartlar tek camın satırları
			YoldaOne.paint(sv, true);
			grid.setBackground(new YoldaOne.Lines(grid, false, false));
			YoldaOne.Sheen.on(right, dp(YoldaStyle.GAP), isCar());
			oneRight = sv;
		}
		right.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1f));
		Runnable fitRows = () -> { // satır boyu gerçek alana göre: iki satır tam sığsın (tahminle hesaplanınca ikinci satır kesiliyordu)
			if (!isAdded()) return; // ekran kapandıktan sonra gelen gecikmeli çağrı
			int h = sv.getHeight();
			if (h <= 0) return;
			int rh = panoRows(grid, h, cols);
			boolean tight = rh < dp(118); // alçak ekran: simge küçük, alt yazı yok (ad kesiliyordu)
			if (oneBuilt) return;
			panoRowH = rh; // sonradan yenilenen kart da aynı sıkı düzende kurulsun
			for (int i = 0; i < grid.getChildCount(); i++) {
				View r = grid.getChildAt(i);
				if (r instanceof ViewGroup rg) for (int j = 0; j < rg.getChildCount(); j++) {
					if (tight) panoCardTight(rg.getChildAt(j), rh);
					hideShortSub(rg.getChildAt(j));
				}
			}
		};
		sv.post(fitRows);
		// alan sonradan değişince (TV'den dönüş, araç çubuğu, alt boşluk düzeltmesi) kartlar yeniden sığdırılır:
		// bir kez hesaplanınca alt kart kesik kalıyordu
		sv.addOnLayoutChangeListener((v, l, t2, r, b, ol, ot, orr, ob) -> {
			if ((b - t2) != (ob - ot)) v.post(fitRows);
		});
	}

	/** Tek Cam'ın sağ camında görünen satır sayısı ve son satırın boyu (px). */
	private int oneRows, oneLast;

	/** Tek Cam: sol camın satırları ve ortadaki düğmeler sağdaki satırlarla aynı çizgide (kullanıcı onayı 27 Ara). */
	private void alignOne() {
		if (!oneBuilt || !isAdded() || (oneRows == 0)) return;
		me.aap.fermata.ui.view.YoldaRail r = getActivityDelegate().getYoldaRail();
		if (r != null) r.setRows(oneRows);
		if ((phNowRow == null) || (phNowRow.getParent() != oneNow)) return; // video kartta: düğmeler videonun üstünde
		ViewGroup.LayoutParams l = phNowRow.getLayoutParams();
		int h = Math.max(oneLast, dp(66));
		if (l.height == h) return;
		l.height = h;
		phNowRow.setLayoutParams(l);
	}

	/** Pano/Izgara satırlarını [h] boyundaki alana tam sığdırır; satır boyunu döndürür. */
	private int panoRows(LinearLayout grid, int h, int cols) {
		// ızgarada alan yetiyorsa 3 satır görünür (kart en az 112 dp)
		// tek sütunda (büyük video) kartlar 3 satır (sığıyorsa; çok alçak ekranda 2): iki satırda tek kart dar ve uzun kalıyordu
		if (oneBuilt) { // satırlar camı tam doldurur
			int n = Math.max(1, Math.min(Math.max(1, grid.getChildCount()), Math.min(4, Math.max(2, h / dp(68))))), each = h / n;
			for (int i = 0; i < grid.getChildCount(); i++) {
				View r = grid.getChildAt(i);
				ViewGroup.LayoutParams lp = r.getLayoutParams();
				int want = each + ((i == n - 1) ? (h - each * n) : 0);
				if (lp.height != want) {
					lp.height = want;
					r.setLayoutParams(lp);
				}
			}
			int last = h - each * (n - 1);
			if ((root != null) && ((n != oneRows) || (last != oneLast))) {
				oneRows = n;
				oneLast = last;
				root.post(this::alignOne);
			}
			return each;
		}
		int rh3 = (h - 2 * dp(YoldaStyle.GAP)) / 3;
		int rows = ((gridBuilt && (rh3 >= dp(112))) || ((cols == 1) && (rh3 >= dp(84)))) ? 3 : 2; // alçak ekranda (yatay telefon) karo adı kesilmesin
		// satırlar alana tam sığar: alttaki kart ortadan kesilmez (alt sınır yalnız çok alçak ekranda)
		int room = h - (rows - 1) * dp(YoldaStyle.GAP);
		int rh = Math.max(dp(48), room / rows);
		int rest = Math.max(0, room - rh * rows); // bölünmeden kalan piksel: son görünen satır oynatıcıyla aynı çizgide bitsin
		for (int i = 0; i < grid.getChildCount(); i++) {
			View r = grid.getChildAt(i);
			ViewGroup.LayoutParams lp = r.getLayoutParams();
			int want = rh + ((i == rows - 1) ? rest : 0);
			if (lp.height != want) {
				lp.height = want;
				r.setLayoutParams(lp);
			}
		}
		return rh;
	}

	/** Pano alt şeridindeki yol kısayolları: Ev, İş, Benzinlik, Otopark. */
	private void addPanoNavChips(Context ctx, MainActivityDelegate a, LinearLayout bar) {
		LinearLayout quick = bar;
		Object[][] q = {{"Ev", R.drawable.yi_home_fill}, {"İş", R.drawable.yi_work},
				{"Benzinlik", R.drawable.yi_fuel}, {"Otopark", R.drawable.yi_parking}};
		for (Object[] o : q) {
			String nm = (String) o[0];
			quick.addView(barChip(ctx, nm, (int) o[1], YoldaStyle.signal(ctx), v -> {
				switch (nm) {
					case "Ev" -> NavFragment.voiceGo(a, "home", null);
					case "İş" -> NavFragment.voiceGo(a, "work", null);
					case "Benzinlik" -> NavFragment.navigateTo(ctx, "benzin istasyonu", false);
					default -> NavFragment.navigateTo(ctx, "otopark", false);
				}
			}), barLp(true));
		}
	}

	/**
	 * Yatay Pano kartı: kartın renginde koyu geçişli yüzey, sol üstte renkli simge kutusu, sağ üstte ok, altta ad ve
	 * kısa açıklama (ya da tek bakış değeri), arkada silik büyük simge (kartın içinde, kesik değil).
	 */
	/** Pano alt şerit düğmesi: renkli yuvarlak simge + ad, hepsi aynı biçimde. */
	private View barChip(Context ctx, String name, @DrawableRes int icon, int color, View.OnClickListener click) {
		LinearLayout b = hrow(ctx);
		if (YoldaMetal.on(ctx)) color = YoldaMetal.tone(ctx).m();
		b.setGravity(Gravity.CENTER);
		b.setPadding(dp(6), 0, dp(8), 0);
		if (oneBuilt) YoldaOne.flat(b, 24);
		else b.setBackground(headPill());
		b.setClickable(true);
		b.setContentDescription(name);
		b.setOnClickListener(!oneBuilt ? click : v -> {
			YoldaOne.flowFrom(v, 0);
			click.onClick(v);
		});
		pressEffect(b);
		FrameLayout dot = new FrameLayout(ctx);
		GradientDrawable dg = new GradientDrawable();
		dg.setShape(GradientDrawable.OVAL);
		// kartlarla aynı dil: dolgulu parlak daire yerine hafif renkli halka, simge açık tonda
		dg.setColor(YoldaStyle.alpha(color, 0.20f));
		dg.setStroke(Math.max(1, dp(1)), YoldaStyle.alpha(color, 0.45f));
		YoldaGlass.paintSoft(dot, dg);
		ImageView ic = new ImageView(ctx);
		ic.setImageResource(icon);
		boolean brand = icon == R.drawable.yi_brand_ytmusic; // kendi renginde
		if (!brand) ic.setImageTintList(ColorStateList.valueOf(YoldaKokpitPalette.blend(color | 0xFF000000, 0xFFFFFFFF, 0.3f)));
		dot.addView(ic, new FrameLayout.LayoutParams(dp(brand ? 20 : 16), dp(brand ? 20 : 16), Gravity.CENTER));
		boolean narrow = YoldaStyle.widthDp(ctx) < 760; // dar yatay ekranda sıkı: "Favoriler", "Benzinlik" kesilmesin
		b.setPadding(dp(narrow ? 4 : 6), 0, dp(narrow ? 4 : 8), 0);
		b.addView(dot, new LinearLayout.LayoutParams(dp(narrow ? 24 : 30), dp(narrow ? 24 : 30)));
		TextView bt = text(ctx, name, narrow ? 13 : 15, true, 0xFFFFFFFF);
		bt.setPadding(dp(narrow ? 5 : 8), 0, 0, 0);
		YoldaKit.shrinkable(bt);
		b.addView(bt);
		return b;
	}

	private LinearLayout.LayoutParams barLp(boolean gap) {
		LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(me.aap.fermata.ui.view.YoldaRail.STRIP_DP), 1f);
		if (gap && !oneBuilt) lp.leftMargin = dp(YoldaStyle.GAP);
		return lp;
	}

	/**
	 * Panel — Mola 4.8.5'teki "Kokpit" ana ekranının diliyle: kömür siyahı düz zemin, koyu "kuyu" yüzeyler, ince gri
	 * çerçeve, altın vurgu (tema deseni Gümüş / Buz / Kırmızı ise onun rengi). Üstte başlık şeridi; büyük Şimdi
	 * çalıyor kartı (yatayda solda canlı video önizlemesi, kapak ya da simge; tür etiketi, ad, yuvarlak oynatıcı
	 * düğmeleri, sağda son açılanlar); altında Son açılanlar / Kişiler / Müzik / TV çipleri ve
	 * 120 dp'lik kutular (sol üstte simge, sağ üstte altın etiket, altta ad + açıklama).
	 */
	private View dashHome(Context ctx) {
		MainActivityDelegate a = getActivityDelegate();
		android.util.DisplayMetrics dm = getResources().getDisplayMetrics();
		int wdp = Math.round(dm.widthPixels / dm.density);
		if (YoldaStyle.homePageBar(ctx)) wdp -= me.aap.fermata.ui.view.YoldaPageBar.SIZE_DP; // solda sütun
		boolean wide = wdp >= 560;
		int accent = kokpitAccent();
		panoBuiltWithVideo = dashInline && inlineVideoShown();
		LinearLayout outer = new LinearLayout(ctx);
		outer.setOrientation(LinearLayout.VERTICAL);
		// zemin yok: arkada hava durumu ve mevsim sahnesi (Pano gibi) görünsün; kartlar kendi koyu yüzeyinde okunur
		boolean withRail = v5() && a.isYoldaRailVisible(); // sol sütunlu düzen: ortak boşluklar
		if (withRail) outer.setPadding(dp(YoldaStyle.INSET), dp(YoldaStyle.TOP), dp(YoldaStyle.INSET), 0);
		else outer.setPadding(dp(16), YoldaStyle.cutoutTop(ctx) + dp(8), dp(16), 0);
		LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(-1, dp(withRail ? YoldaStyle.TITLE_ROW : 56));
		hlp.bottomMargin = dp(withRail ? YoldaStyle.GAP : 8);
		boolean rail = railWanted(ctx); // v3: geniş yatayda sol sütun (başlık şeridi yerine)
		if (rail) outer.setPadding(0, 0, 0, 0);
		else outer.addView(wideHeader(ctx, a, dm), hlp);
		addDashPortraitHeader(ctx, wdp, outer);

		ScrollView sv = new ScrollView(ctx);
		sv.setVerticalScrollBarEnabled(false);
		LinearLayout col = new LinearLayout(ctx);
		col.setOrientation(LinearLayout.VERTICAL);
		col.setPadding(0, 0, 0, dp(withRail ? YoldaStyle.INSET : wide ? 16 : 88)); // dikeyde alttaki mikrofonun üstünde boşluk
		sv.addView(col, new ScrollView.LayoutParams(-1, -2));
		outer.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1f));

		// ---- Şimdi çalıyor ----
		LinearLayout now = hrow(ctx);
		now.setGravity(Gravity.CENTER_VERTICAL);
		now.setPadding(dp(14), dp(14), dp(16), dp(14));
		now.setBackground(kWell(YoldaGlass.liquid(ctx) ? 32 : 24, true, accent));
		if (!panoBuiltWithVideo) coverOn(now, YoldaGlass.liquid(ctx) ? 32 : 24, YoldaCover.ROW);
		now.setClickable(true);
		now.setContentDescription("Şimdi çalıyor");
		now.setOnClickListener(v -> YoldaNowPlaying.open(a));
		// önizleme: yatayda 16:9 alan (TV / video canlı oynar, YouTube görüntüsü taşınır), dikeyde kare simge
		FrameLayout art = new FrameLayout(ctx);
		GradientDrawable ag = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
				new int[]{YoldaStyle.alpha(YoldaKokpitPalette.blend(0xFF0E1014, accent, 0.10f), 0.72f), kp().deep()}); // boşken de bilinçli çerçeve; yarı saydam (zeminle uyumlu)
		ag.setCornerRadius(dp(16));
		ag.setStroke(Math.max(1, dp(1)), YoldaStyle.alpha(accent, 0.22f));
		YoldaGlass.paintSoft(art, ag);
		art.setClipToOutline(true);
		art.setOutlineProvider(new android.view.ViewOutlineProvider() {
			@Override
			public void getOutline(View v, android.graphics.Outline o) {
				o.setRoundRect(0, 0, v.getWidth(), v.getHeight(), dp(16));
			}
		});
		dashRoad = null;
		// Pano'daki canlı yol burada da: çalan yokken boş kutuda yalnız nota duruyordu
		if (wide && !panoBuiltWithVideo && me.aap.fermata.ui.view.YoldaWorld.on(ctx)) dashRoad = YoldaRoad.on(art, 16, YoldaRoad.PLAYER, 0, skyCalm(), a.isCarActivity());
		addDashArtLayers(ctx, a, wide, art);
		if (wide && !railWanted(ctx)) { // imza: oynatıcı alanının sağ alt köşesinde (v3'te sol sütunda)
			FrameLayout.LayoutParams sgl = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.END);
			sgl.rightMargin = dp(10);
			sgl.bottomMargin = dp(2);
			art.addView(inlineSignature(ctx, 24), sgl);
		}
		// dikeyde küçük kare: yanında üç düğme (48 + 56 + 48) kesilmeden sığsın
		int effW = railWanted(ctx) ? (wdp - 230) : wdp; // sol sütun varsa içerik alanı daha dar
		// v5 sabit sol sütun (araç): içerik alanı sütun kadar dar; yoksa "Son açılanlar" sığmayıp harf harf kırılıyordu
		if (!railWanted(ctx) && v5() && getActivityDelegate().isYoldaRailVisible()) effW = wdp - 210;
		// sol sütunda TV önizlemesi küçük kalıyordu (içerik alanının dörtte biri): %40'a, en çok 380 dp'ye büyür
		int artWdp = wide ? Math.min(railWanted(ctx) ? 380 : 300, Math.round(effW * (railWanted(ctx) ? 0.40f : 0.30f))) : 56;
		int artW = dp(artWdp);
		int artH = wide ? Math.round(artW * 9f / 16f) : dp(56);
		now.addView(art, new LinearLayout.LayoutParams(artW, artH));
		LinearLayout info = new LinearLayout(ctx);
		info.setOrientation(LinearLayout.VERTICAL);
		info.setPadding(dp(wide ? 16 : 12), 0, dp(wide ? 8 : 0), 0);
		phNowTag = text(ctx, "", 12, true, accent);
		phNowTag.setLetterSpacing(0.1f);
		phNowTag.setSingleLine(true);
		info.addView(phNowTag);
		phNowTitle = text(ctx, "", wide ? 22 : 18, true, K_TEXT);
		YoldaKit.shrinkable(phNowTitle); // araçta "Henüz bir şey çal…" kalıyordu: önce küçülür
		phNowTitle.setPadding(0, dp(2), 0, 0);
		info.addView(phNowTitle);
		phProgress = null;
		addDashProgress(ctx, wide, accent, info);
		addDashTransport(ctx, a, wdp, accent, info);
		now.addView(info, new LinearLayout.LayoutParams(0, -2, 1.3f));
		addDashRecent(ctx, a, wide, accent, now, effW, artWdp);
		if (panoBuiltWithVideo) { // video kartta oynarken kart sabit (kaydırılan alanın üstünde): içindeki canlı video kaydırınca yerinde kalıp
			// sayfanın üstüne biniyordu; video yüzeyi kaydırmayı izleyemez
			LinearLayout.LayoutParams nl = new LinearLayout.LayoutParams(-1, -2);
			nl.bottomMargin = dp(10);
			outer.addView(now, outer.indexOfChild(sv), nl);
		} else {
			col.addView(now, new LinearLayout.LayoutParams(-1, -2));
		}
		phNow = null; // kart her zaman görünür ("Henüz bir şey çalmadı")
		placeDashVideo(ctx, outer, now, art);

		addDashChips(ctx, a, accent, col);

		addDashTiles(ctx, wdp, wide, col);
		if (rail) {
			View w = railWrap(ctx, a, outer);
			updatePhoneLive();
			return w;
		}
		updatePhoneLive();
		return outer;
	}

	/** Dar (dikey) ekranda saat, selam ve tarih kendi satırında en üstte; başlık şeridinde yalnız düğmeler sığıyor. */
	private void addDashPortraitHeader(Context ctx, int wdp, LinearLayout outer) {
		if (wdp < 480) { // dikey: başlık şeridinde yalnız düğmeler sığıyor; saat ve selam üstte kendi satırında
			LinearLayout hr = hrow(ctx);
			hr.setGravity(Gravity.CENTER_VERTICAL);
			phClock = text(ctx, "", 30, true, 0xFFFFFFFF);
			phClock.setSingleLine(true);
			phClock.setIncludeFontPadding(false);
			hr.addView(phClock);
			LinearLayout hc = new LinearLayout(ctx);
			hc.setOrientation(LinearLayout.VERTICAL);
			hc.setPadding(dp(12), 0, 0, 0);
			int h = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY);
			TextView hi = text(ctx, (h < 5) ? "İyi geceler" : (h < 12) ? "Günaydın" : (h < 18) ? "İyi günler" : "İyi akşamlar",
					17, true, 0xFFFFFFFF);
			hi.setSingleLine(true);
			hc.addView(hi);
			phDate = text(ctx, "", 12, false, 0xFFE5E7EB);
			phDate.setSingleLine(true);
			phDate.setEllipsize(TextUtils.TruncateAt.END);
			hc.addView(phDate);
			hr.addView(hc, new LinearLayout.LayoutParams(0, -2, 1f));
			hr.addView(inlineSignature(ctx, 24)); // imza: başlık satırının sağında, sabit
			for (TextView tv : new TextView[]{phClock, hi, phDate}) legible(tv);
			LinearLayout.LayoutParams hrl = new LinearLayout.LayoutParams(-1, -2);
			hrl.bottomMargin = dp(6);
			outer.addView(hr, 0, hrl);
		}
	}

	/**
	 * Panel önizleme alanının katmanları: kapak resmi, YouTube web oynatıcısı kutusu (dokununca tam ekran) ve kaynak
	 * simgesi.
	 */
	private void addDashArtLayers(Context ctx, MainActivityDelegate a, boolean wide, FrameLayout art) {
		phArtCover = new ImageView(ctx);
		phArtCover.setScaleType(ImageView.ScaleType.CENTER_CROP);
		phArtCover.setVisibility(View.GONE);
		art.addView(phArtCover, new FrameLayout.LayoutParams(-1, -1));
		phRecord = null;
		if (wide) addRecord(ctx, art);
		phArtCoverKey = null;
		phTubeBox = me.aap.fermata.ui.view.YoldaPerch.mini(ctx); // YouTube sayfası buraya pencereden ayrılmadan geçer
		phTubeBox.setVisibility(View.GONE);
		View tubeTap = new View(ctx);
		tubeTap.setClickable(true);
		tubeTap.setContentDescription("YouTube'u tam ekran aç");
		tubeTap.setOnClickListener(v -> {
			me.aap.fermata.ui.view.YoldaTubeInline.restore();
			YoldaNowPlaying.open(a);
		});
		phTubeBox.addView(tubeTap, new FrameLayout.LayoutParams(-1, -1));
		art.addView(phTubeBox, new FrameLayout.LayoutParams(-1, -1));
		phNowPlate = new FrameLayout(ctx);
		phNowIcon = new ImageView(ctx);
		phNowIcon.setImageResource(R.drawable.yi_music);
		phNowPlate.addView(phNowIcon, new FrameLayout.LayoutParams(dp(wide ? 48 : 30), dp(wide ? 48 : 30), Gravity.CENTER));
		art.addView(phNowPlate, new FrameLayout.LayoutParams(-1, -1));
	}

	/** Geniş ekranda ilerleme çubuğu: çalarken nerede olduğun görünür (canlıda boş). */
	private void addDashProgress(Context ctx, boolean wide, int accent, LinearLayout info) {
		if (wide) { // ilerleme çubuğu: çalarken nerede olduğun görünür (canlıda boş)
			me.aap.fermata.ui.view.YoldaSeekLine line = homeSeek(ctx, getActivityDelegate());
			line.setColors(0x2EFFFFFF, YoldaKokpitPalette.blend(accent, 0xFFFFFFFF, 0.25f));
			phProgress = line;
			LinearLayout.LayoutParams ll = topLp(-1, dp(44), -dp(9)); // yer 21 dp, dokunma alanı 44
			ll.bottomMargin = -dp(14);
			info.addView(line, ll);
		}
	}

	/** Panel oynatıcı düğmeleri: önceki · oynat / duraklat · sonraki; geniş ekranda ✕ kapat. */
	private void addDashTransport(Context ctx, MainActivityDelegate a, int wdp, int accent, LinearLayout info) {
		LinearLayout tr = hrow(ctx);
		tr.setGravity(Gravity.CENTER_VERTICAL);
		tr.setPadding(0, dp(12), 0, 0);
		tr.addView(kRound(ctx, R.drawable.yi_prev, "Önceki", false, accent, v -> a.getMediaSessionCallback().onSkipToPrevious()),
				kRoundLp(48, false));
		phPlay = kRound(ctx, R.drawable.yi_play, "Oynat / duraklat", true, 0xFFF6F1F4, v -> { // Pano'daki ana düğmeyle aynı renk
			var cb = a.getMediaSessionCallback();
			if (cb.isPlaying()) cb.onPause();
			else if (!playShownLast(a)) YoldaNowPlaying.togglePlay(a);
			root.postDelayed(this::updatePhoneLive, 300);
		});
		tr.addView(phPlay, kRoundLp(62, true));
		tr.addView(kRound(ctx, R.drawable.yi_next, "Sonraki", false, accent, v -> a.getMediaSessionCallback().onSkipToNext()),
				kRoundLp(48, true));
		if (wdp >= 760) // ✕ yalnız geniş ekranda (dar kartta sığmıyor; Şimdi çalıyor'da da var)
			tr.addView(kRound(ctx, R.drawable.yi_close, "Oynatıcıyı kapat", false, accent, v -> a.yoldaClosePlayer()),
					kRoundLp(48, true));
		info.addView(tr);
	}

	/**
	 * Şimdi çalıyor kartının sağında son açılan üç öğe (dokun: kaldığı yerden); yalnız yer yetiyorsa (başlık ve ad
	 * kesilmesin).
	 */
	private void addDashRecent(Context ctx, MainActivityDelegate a, boolean wide, int accent, LinearLayout now, int effW, int artWdp) {
		if (wide && (effW >= 600) && (effW - artWdp >= 440)) { // son açılanlar: dokun → kaldığı yerden (yer yoksa yok: başlık ve sözcük kesilmesin)
			View div = new View(ctx);
			div.setBackgroundColor(kp().line());
			LinearLayout.LayoutParams dl = new LinearLayout.LayoutParams(Math.max(1, dp(1)), -1);
			dl.leftMargin = dl.rightMargin = dp(14);
			now.addView(div, dl);
			LinearLayout rec = new LinearLayout(ctx);
			rec.setOrientation(LinearLayout.VERTICAL);
			TextView rh = text(ctx, "SON AÇILANLAR", 11, true, accent);
			rh.setLetterSpacing(0.1f);
			rec.addView(rh);
			List<YoldaPlayHistory.Entry> hist = YoldaPlayHistory.all(ctx);
			if (hist.isEmpty()) rec.addView(text(ctx, "Henüz bir şey açılmadı", 13, false, K_SUB));
			long nowMs = System.currentTimeMillis();
			for (int i = 0; i < Math.min(3, hist.size()); i++) {
				YoldaPlayHistory.Entry e = hist.get(i);
				LinearLayout r = hrow(ctx);
				r.setGravity(Gravity.CENTER_VERTICAL);
				r.setClickable(true);
				r.setContentDescription("Kaldığın yerden: " + e.name());
				r.setOnClickListener(v -> resumeEntry(a, e));
				pressEffect(r);
				int kc = kindColor(e.kind());
				FrameLayout kb = new FrameLayout(ctx);
				GradientDrawable kg = new GradientDrawable();
				kg.setCornerRadius(dp(9));
				kg.setColor(YoldaStyle.alpha(kc, 0.20f));
				kg.setStroke(Math.max(1, dp(1)), YoldaStyle.alpha(kc, 0.40f));
				YoldaGlass.paintSoft(kb, kg);
				ImageView ki = new ImageView(ctx);
				ki.setImageResource(kindIcon(e.kind()));
				ki.setImageTintList(ColorStateList.valueOf(YoldaKokpitPalette.blend(kc | 0xFF000000, 0xFFFFFFFF, 0.28f)));
				kb.addView(ki, new FrameLayout.LayoutParams(dp(15), dp(15), Gravity.CENTER));
				r.addView(kb, new LinearLayout.LayoutParams(dp(30), dp(30)));
				LinearLayout rt = new LinearLayout(ctx);
				rt.setOrientation(LinearLayout.VERTICAL);
				rt.setPadding(dp(10), 0, 0, 0);
				TextView rn = text(ctx, e.name(), 13, true, K_TEXT);
				rn.setSingleLine(true);
				rn.setEllipsize(TextUtils.TruncateAt.END);
				rt.addView(rn);
				TextView rs2 = text(ctx, e.kind() + " · " + YoldaPlayHistory.ago(e.at(), nowMs), 11, false, K_SUB);
				rs2.setSingleLine(true);
				rs2.setEllipsize(TextUtils.TruncateAt.END);
				rt.addView(rs2);
				r.addView(rt, new LinearLayout.LayoutParams(0, -2, 1f));
				LinearLayout.LayoutParams rl2 = new LinearLayout.LayoutParams(-1, dp(44));
				if (i > 0) rl2.topMargin = dp(2);
				rec.addView(r, rl2);
			}
			now.addView(rec, new LinearLayout.LayoutParams(0, -2, 0.8f));
		}
	}

	/**
	 * Video Panel kartının önizleme alanında oynarken zeminler kalkar ve köşeler boyanır; yoksa video küçük alandan
	 * çıkarılır.
	 */
	private void placeDashVideo(Context ctx, LinearLayout outer, LinearLayout now, FrameLayout art) {
		if (panoBuiltWithVideo) { // video bu kartın önizleme alanında oynar
			outer.setBackground(null); // opak zemin arkadaki video yüzeyini örtmesin
			now.setBackground(null);
			art.setBackground(null);
			phNowPlate.setVisibility(View.GONE);
			art.setClipToOutline(false); // köşe katmanı kırpılmasın
			art.addView(new me.aap.fermata.ui.view.YoldaVideoCorners(ctx, dp(16), 0x33FFFFFF), 0,
					new FrameLayout.LayoutParams(-1, -1)); // oval köşe (video yüzeyi kırpılamıyor)
			art.post(() -> placeInlineVideo(art));
			art.addOnLayoutChangeListener((v, l, t2, r, b, ol, ot, orr, ob) -> {
				if (((r - l) != (orr - ol)) || ((b - t2) != (ob - ot)) || (l != ol) || (t2 != ot)) v.post(() -> placeInlineVideo(art));
			});
		} else art.post(() -> placeInlineVideo(null));
	}

	/** Panel çipleri (yatay kayar): Kişiler, Müzik, TV. */
	private void addDashChips(Context ctx, MainActivityDelegate a, int accent, LinearLayout col) {
		if (wideScreen()) { // yatayda Pano ve Izgara şeridiyle aynı: eş genişlikte, renkli halkalı düğmeler
			LinearLayout bar = hrow(ctx);
			bar.setGravity(Gravity.CENTER_VERTICAL);
			addPanoPlayerChips(ctx, a, bar);
			LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(-1, -2);
			bl.topMargin = dp(YoldaStyle.GAP);
			col.addView(bar, bl);
			return;
		}
		LinearLayout.LayoutParams sl = new LinearLayout.LayoutParams(-1, dp(64));
		sl.topMargin = dp(YoldaStyle.GAP);
		col.addView(quickRow(ctx, a), sl);
	}

	/** Dikeyde üç kısayol: simge üstte, ad altta, eş genişlikte (yana kayan şeritte "TV" ekrandan taşıyordu). */
	private LinearLayout quickRow(Context ctx, MainActivityDelegate a) {
		LinearLayout row = hrow(ctx);
		for (Object[] q : QUICK) {
			String nm = (String) q[0];
			quickBtn(ctx, row, (int) q[1], nm, v -> openQuick(a, nm), row.getChildCount() > 0, (int) q[2]);
		}
		return row;
	}

	/**
	 * Panel kutuları: genişliğe göre 2–4 sütun, 120 dp (dikeyde 112 dp) yükseklikte; son satır boş kutularla
	 * tamamlanır.
	 */
	private void addDashTiles(Context ctx, int wdp, boolean wide, LinearLayout col) {
		int cols = wide ? Math.max(2, Math.min(4, wdp / 230)) : 2;
		List<YoldaDeck.Card> cs = new ArrayList<>(phoneCards(ctx));
		phoneTileViews.clear();
		LinearLayout row = null;
		for (int n = 0; n < cs.size(); n++) {
			if (n % cols == 0) {
				row = hrow(ctx);
				LinearLayout.LayoutParams rl = new LinearLayout.LayoutParams(-1, dp(wide ? 120 : 112));
				rl.topMargin = dp(YoldaStyle.GAP);
				col.addView(row, rl);
			}
			LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(0, -1, 1f);
			if (n % cols != 0) cl.leftMargin = dp(YoldaStyle.GAP);
			View tile = dashTile(ctx, cs.get(n));
			phoneTileViews.put(cs.get(n).type(), tile);
			row.addView(tile, cl);
		}
		if (row != null) for (int n = cs.size(); n % cols != 0; n++) {
			LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(0, -1, 1f);
			cl.leftMargin = dp(YoldaStyle.GAP);
			row.addView(new View(ctx), cl);
		}
	}

	/** Kokpit renkleri (Mola 4.8.5). */
	static final int K_BG = 0xFF0B0C0E, K_TEXT = 0xFFF4F4F5, K_SUB = 0xFFA9ADB4, K_GOLD = YoldaKokpitPalette.GOLD;

	/** Kokpit vurgusu: temanın en canlı rengi (renksiz temada altın). */
	private int kokpitAccent() {
		return kp().accent();
	}

	/** Sayfa kapanırken gelen gecikmiş kart yenilemesi de çökmesin: ekran yoksa uygulama bağlamı. */
	private Context safeCtx() {
		Context c = getContext();
		return (c != null) ? c : me.aap.fermata.FermataApplication.get();
	}

	/** Panel kart renkleri seçili temadan (tema değişince yeniden kurulur). */
	private YoldaKokpitPalette kp() {
		String gs = YoldaGlass.look(safeCtx());
		boolean liquid = YoldaGlass.liquid(safeCtx()), lens = YoldaGlass.lens(safeCtx());
		if ((kpCache == null) || (kpTheme != t) || !gs.equals(kpLiquid)) {
			kpTheme = t;
			kpLiquid = gs;
			YoldaKokpitPalette p = (t == null) ? YoldaKokpitPalette.of(K_GOLD, new int[0], YoldaKokpitPalette.NOBLE)
					: YoldaKokpitPalette.of(t.accent, t.blobs, t.cards);
			// Yüzeyler nötr koyu cam (yarı saydam): zemin (tema + hava efekti) kartların arkasından görünür. Temanın
			// ışık renginden üretilen opak yüzeyler zeminle çatışıyordu (mavi gökyüzünde bordo kartlar). Renk yalnız vurguda.
			kpCache = new YoldaKokpitPalette(p.accent(), 0xB8181A20, 0xB8121419, 0xC70E1014, 0x2EFFFFFF);
			if (liquid && (t != null)) { // Liquid: daha saydam, temanın koyu tonunda; kenarı ışık verir
				int b = t.base | 0xFF000000;
				kpCache = new YoldaKokpitPalette(p.accent(), YoldaStyle.alpha(mix(b, 0xFFFFFFFF, 0.06f), lens ? 0.34f : 0.50f),
						YoldaStyle.alpha(b, lens ? 0.40f : 0.44f), YoldaStyle.alpha(b, lens ? 0.50f : 0.60f), 0x00FFFFFF);
				if (YoldaMetal.on(safeCtx())) { // metal: sol üst ışığın geldiği yer, sağ alt gölge; düz metalde arkası görünmez
					YoldaMetal.Tone m = YoldaMetal.tone(safeCtx());
					float k = lens ? 1f : 2.1f;
					kpCache = new YoldaKokpitPalette(m.m(), YoldaStyle.alpha(mix(b, m.lo(), lens ? 0.30f : 0.42f), 0.46f * k),
							YoldaStyle.alpha(b, 0.45f * k), YoldaStyle.alpha(b, Math.min(1f, 0.58f * k)), 0x00FFFFFF);
				}
			}
		}
		return kpCache;
	}

	@Nullable
	private YoldaKokpitPalette kpCache;
	@Nullable
	private Object kpTheme;
	private String kpLiquid;

	/** Kokpit kuyusu: temanın renginde koyu yüzey (canlı temada hafif geçiş), ince çerçeve (öne çıkan kart vurguda). */
	private android.graphics.drawable.Drawable kWell(int radiusDp, boolean hero, int accent) {
		YoldaKokpitPalette k = kp();
		GradientDrawable g = hero ? new GradientDrawable() : new GradientDrawable(GradientDrawable.Orientation.TL_BR,
				new int[]{k.well(), k.wellEnd()});
		g.setCornerRadius(dp(radiusDp));
		if (hero) g.setColor(k.deep());
		g.setStroke(Math.max(1, dp(1)), hero ? YoldaStyle.alpha(accent, 0.45f) : k.line());
		return YoldaGlass.wrap(safeCtx(), g);
	}

	/** Kokpit yuvarlak düğme: koyu daire; ana düğme vurgu renginde dolu. */
	private ImageView kRound(Context ctx, @DrawableRes int icon, String desc, boolean main, int accent, View.OnClickListener click) {
		ImageView b = new ImageView(ctx);
		b.setImageResource(icon);
		b.setImageTintList(ColorStateList.valueOf(main ? mainInk(ctx, K_BG) : K_TEXT));
		int p = dp(main ? 15 : 13);
		b.setPadding(p, p, p, p);
		GradientDrawable g = new GradientDrawable();
		g.setShape(GradientDrawable.OVAL);
		if (main) paintMain(ctx, b, g, accent);
		else {
			g.setColor(kp().well());
			g.setStroke(Math.max(1, dp(1)), kp().line());
			YoldaGlass.paint(b, g);
		}
		b.setContentDescription(desc);
		b.setClickable(true);
		b.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			click.onClick(v);
		});
		pressEffect(b);
		return b;
	}

	private LinearLayout.LayoutParams kRoundLp(int sizeDp, boolean gap) {
		LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp));
		if (gap) lp.leftMargin = dp(10);
		return lp;
	}

	/** Kokpit kutusu (120 dp): sol üstte simge, sağ üstte altın etiket, altta ad ve açıklama. */
	private View dashTile(Context ctx, YoldaDeck.Card c) {
		Look lk = look(c);
		int accent = kokpitAccent();
		FrameLayout f = new FrameLayout(ctx) {
			@Override
			protected void onMeasure(int ws, int hs) { // dar kutuda (kareye yakın ekran) kenar payı az: ad sığsın
				int side = dp((MeasureSpec.getSize(ws) < dp(112)) ? 10 : 16);
				if (getPaddingLeft() != side) setPadding(side, getPaddingTop(), side, getPaddingBottom());
				super.onMeasure(ws, hs);
			}
		};
		f.setPadding(dp(16), dp(14), dp(16), dp(14));
		f.setBackground(kWell(YoldaGlass.liquid(ctx) ? 28 : 20, false, accent));
		f.setClickable(true);
		f.setContentDescription(c.title());
		dressTile(f, c, YoldaGlass.liquid(ctx) ? 28 : 20, 1f);
		boolean metal = pictured(ctx, c);
		f.setOnLongClickListener(v -> {
			showPhoneCardsEditor(ctx);
			return true;
		});
		pressEffect(f);
		ImageView ic = new ImageView(ctx);
		ic.setImageResource(lk.icon);
		if (lk.tint()) ic.setImageTintList(ColorStateList.valueOf(accent)); // marka simgesi (YouTube) kendi renginde
		f.addView(ic, new FrameLayout.LayoutParams(dp(36), dp(36), Gravity.TOP | Gravity.START));
		if (metal) ic.setVisibility(View.INVISIBLE);
		String tg = metal ? "" : tagText(lk.tag, c.title());
		if (!tg.isEmpty()) {
			TextView tag = text(ctx, tg, 11, true, accent);
			tag.setLetterSpacing(0.08f);
			tag.setSingleLine(true);
			tag.setEllipsize(TextUtils.TruncateAt.END);
			tag.setGravity(Gravity.END);
			FrameLayout.LayoutParams tl = new FrameLayout.LayoutParams(-1, -2, Gravity.TOP | Gravity.END);
			tl.leftMargin = dp(44); // dar kutuda simgenin üstüne binmesin
			f.addView(tag, tl);
			hideIfCut(tag); // "DEVAM…" diye kesik kalmasın: sığmazsa gizli
		}
		LinearLayout tx = new LinearLayout(ctx);
		tx.setOrientation(LinearLayout.VERTICAL);
		TextView ti = fitText(ctx, 17, 10.5f, 1, true, K_TEXT, c.title(), YoldaDeck.shortName(c)); // 640×480'de kutu 92 dp
		ti.setIncludeFontPadding(false);
		ti.setGravity(Gravity.CENTER_VERTICAL);
		tx.addView(ti, new LinearLayout.LayoutParams(-1, Math.round(ti.getTextSize() * 1.3f)));
		TextView sub = tileSub(ctx, c, lk, 13);
		tx.addView(sub, new LinearLayout.LayoutParams(-1, Math.round(sub.getTextSize() * 1.45f)));
		f.addView(tx, new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM));
		return f;
	}

	/** Yatay Pano ve Izgara başlık şeridi: saat, selam / tarih, hava, sabit hız, görünüm, tema, ayarlar, mikrofon. */
	private LinearLayout wideHeader(Context ctx, MainActivityDelegate a, android.util.DisplayMetrics dm) {
		LinearLayout head = hrow(ctx);
		head.setGravity(Gravity.CENTER_VERTICAL);
		LinearLayout hello = new LinearLayout(ctx);
		hello.setOrientation(LinearLayout.VERTICAL);
		int hr = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY);
		TextView hi = text(ctx, (hr < 5) ? "İyi geceler" : (hr < 12) ? "Günaydın" : (hr < 18) ? "İyi günler" : "İyi akşamlar",
				22, true, 0xFFFFFFFF);
		// dar ekranda iki satıra bölünmesin (ellipsize olmadan maxLines alt satırı 30dp kutuda yarım çiziyordu), küçülsün
		hi.setMaxLines(1);
		hi.setEllipsize(TextUtils.TruncateAt.END);
		androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(hi, 13, 22, 1,
				android.util.TypedValue.COMPLEX_UNIT_SP);
		// en küçük boyda bile sığmazsa "İ…" kalmasın: selamı gizle, tarih tek başına dursun
		hi.addOnLayoutChangeListener((hv, h1, h2, h3, h4, h5, h6, h7, h8) -> {
			android.text.Layout lay = hi.getLayout();
			if ((lay != null) && (lay.getLineCount() > 0) && (lay.getEllipsisCount(0) > 0)
					&& (hi.getVisibility() == View.VISIBLE)) hi.post(() -> hi.setVisibility(View.GONE));
		});
		hello.addView(hi, new LinearLayout.LayoutParams(-1, dp(30)));
		LinearLayout dl = hrow(ctx);
		phDate = text(ctx, "", 12, false, 0xFFC5CBD8);
		phDate.setSingleLine(true);
		dl.addView(phDate);
		phDate.setEllipsize(TextUtils.TruncateAt.END);
		hello.addView(dl);
		// yol tarifi varken şerit selamın yerinde (içerik aşağı itilmez)
		LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(0, -2, 1f);
		hlp.rightMargin = dp(8);
		// solda sütun varken selam, tarih ve hava orada: burada günün şeridi (görünümün adı bir şey söylemiyordu)
		head.addView(me.aap.fermata.ui.view.YoldaNavStrip.titleSlot(a,
				(v5() && a.isYoldaRailVisible()) ? pulse(ctx, a) : hello), hlp);
		// başlık artık tam genişlikte (video + kartların üstünde tek şerit): selam her zaman sığar
		boolean narrowRight = (dm.widthPixels / dm.density) < 560;

		// hava: küçük hap (simge + derece); dokun: hava durumu
		LinearLayout wp = hrow(ctx);
		wp.setGravity(Gravity.CENTER_VERTICAL);
		wp.setPadding(dp(12), 0, dp(14), 0);
		wp.setBackground(headPill());
		wp.setClickable(true);
		wp.setContentDescription("Hava durumu");
		wp.setOnClickListener(v -> a.showFragment(R.id.yolda_weather_fragment));
		phWeatherIcon = text(ctx, (weather != null) ? YoldaWeather.emojiNow(weather.code()) : "☁", 18, false, 0xFFFFC857);
		wp.addView(phWeatherIcon);
		phWeather = text(ctx, (weather != null) ? (weather.temp() + "°") : "—", 16, true, 0xFFFFFFFF);
		phWeather.setPadding(dp(6), 0, 0, 0);
		wp.addView(phWeather);
		phWeatherCond = text(ctx, (weather != null) ? shortCond(weather.code()) : "", 11, false, 0xFFC5CBD8);
		phWeatherCond.setSingleLine(true);
		phWeatherCond.setPadding(dp(6), 0, 0, 0);
		if (!narrowRight) wp.addView(phWeatherCond); // dar başlıkta yalnız simge + derece
		phWeatherPlace = null;
		LinearLayout.LayoutParams wpl = new LinearLayout.LayoutParams(-2, dp(48));
		wpl.rightMargin = dp(8);
		head.addView(wp, wpl);
		if (weather == null) wp.setVisibility(View.GONE); // bilgi yokken boş "☁ –" hapı durmasın

		// Hız sınırı levhası ve radar uzaklığı (dokun: Sürüş ekranı); radar uyarısı ayrıca her ekranda kırmızı kartla
		LinearLayout spd = hrow(ctx);
		spd.setGravity(Gravity.CENTER_VERTICAL);
		spd.setClickable(true);
		spd.setContentDescription("Hız ve radar");
		spd.setOnClickListener(v -> a.showFragment(R.id.yolda_radar_fragment));
		spd.setPadding(dp(4), 0, 0, 0);
		spd.setBackground(headPill()); // hız sınırı hep aynı yerde, sabit
		phLimitSign = text(ctx, "—", 16, true, 0xFF111111);
		phLimitSign.setGravity(Gravity.CENTER);
		GradientDrawable sg = new GradientDrawable();
		sg.setShape(GradientDrawable.OVAL);
		sg.setColor(0xFFFFFFFF);
		sg.setStroke(dp(5), 0xFFE53935);
		phLimitSign.setBackground(sg);
		spd.addView(phLimitSign, new LinearLayout.LayoutParams(dp(44), dp(44)));
		LinearLayout spt = new LinearLayout(ctx);
		spt.setOrientation(LinearLayout.VERTICAL);
		spt.setGravity(Gravity.CENTER_VERTICAL);
		spt.setPadding(dp(10), 0, dp(16), 0);
		phRadar = text(ctx, "", 20, true, 0xFFFFFFFF); // anlık hız (büyük)
		phRadar.setSingleLine(true);
		spt.addView(phRadar);
		phLimit = text(ctx, "", 11, false, 0xFFC5CBD8); // sınır / önde radar (küçük)
		phLimit.setSingleLine(true);
		spt.addView(phLimit);
		spd.addView(spt);
		if ((dm.widthPixels / dm.density) >= 480) gaugeInto(ctx, spd, 50, phLimitSign, spt);

		head.addView(spd, new LinearLayout.LayoutParams(-2, dp(52)));
		phClock = text(ctx, "", narrowRight ? 28 : 34, true, 0xFFFFFFFF);
		phClock.setSingleLine(true);
		phClock.setIncludeFontPadding(false);
		phClock.setPadding(0, 0, 0, 0);
		head.addView(phClock, 0); // saat en solda (ortada boşlukta duruyordu), yanında selam / tarih
		for (TextView tv : new TextView[]{phClock, hi, phDate, phRadar, phLimit, phWeather}) if (tv != null) legible(tv);
		phDate.setTextColor(0xFFE5E7EB);
		hello.setPadding(dp(((v5() && a.isYoldaRailVisible()) || (YoldaStyle.widthDp(ctx) < 360)) ? 0 : 14), 0, 0, 0);
		// sağ sütun çok darsa (video büyük) saat gizli: saat aracın durum çubuğunda zaten var, düğmeler sığsın
		if ((dm.widthPixels / dm.density) < 480) { // dikey telefon (ızgara): başlık sığsın, yalnız levha ve düğmeler
			phClock.setVisibility(View.GONE);
			wp.setVisibility(View.GONE);
			phLimit.setVisibility(View.GONE); // levha ve hız solda, düğmeler sağda
			phRadar.setTextSize(16);
			head.removeView(spd);
			boolean tiny = YoldaStyle.widthDp(ctx) < 360; // 320 dp'de düğme kapsülü sağdan taşıyordu: hız kalan yere sığar
			head.addView(spd, 0, tiny ? new LinearLayout.LayoutParams(0, dp(52), 1f) : new LinearLayout.LayoutParams(-2, dp(52)));
			if (tiny) {
				hlp.weight = 0;
				hlp.rightMargin = dp(4);
				spt.setPadding(dp(5), 0, dp(6), 0);
				YoldaKit.shrinkable(phRadar);
			}
			hello.setVisibility(View.INVISIBLE); // "Gü / 26 K" diye kesiliyordu; yer tutar, düğmeler sağda kalır
		}
		// solda sütun varken saat ve hız orada: başlıkta ikinci kez gösterilmez (araçta iki saat, iki hız vardı)
		if (v5() && a.isYoldaRailVisible()) {
			phClock.setVisibility(View.GONE);
			spd.setVisibility(View.GONE);
			wp.setVisibility(View.GONE);
		}
		// Görünüm · Tema · Ayarlar tek kapsülde (üç ayrı yuvarlak yerine); mikrofon ayrı ve belirgin
		LinearLayout seg = headCapsule(ctx, a, v -> showPhoneCardsEditor(ctx));
		LinearLayout.LayoutParams sgp = new LinearLayout.LayoutParams(-2, dp(SEG_DP));
		sgp.leftMargin = dp(narrowRight ? 4 : 8);
		if (!matchCapsule(ctx, a, head, hlp, seg)) head.addView(seg, sgp);
		ImageView mic = roundButton(ctx, R.drawable.yi_mic, "Merhaba Yolda", v -> a.startVoiceAssistant());
		GradientDrawable mg = new GradientDrawable();
		mg.setShape(GradientDrawable.OVAL);
		mg.setColor(0x33000000);
		mg.setStroke(dp(2), YoldaStyle.signal(ctx));
		YoldaGlass.paint(mic, mg);
		mic.setImageTintList(ColorStateList.valueOf(YoldaStyle.signal(ctx)));
		LinearLayout.LayoutParams mb = new LinearLayout.LayoutParams(dp(52), dp(52));
		mb.leftMargin = dp(narrowRight ? 4 : 8);
		boolean pill = getResources().getConfiguration().screenHeightDp > getResources().getConfiguration().screenWidthDp; // dikeyde altta geniş "Merhaba Yolda" var
		if (!pill && !YoldaStyle.homePageBar(ctx) && !(v5() && a.isYoldaRailVisible())) head.addView(mic, mb); // solda sütun varsa mikrofon orada (iki mikrofon olmasın)
		return head;
	}

	/**
	 * v3 sol sütunun ortası: kısayollar alt alta (Eve git, İşe git, Benzinlik, Otopark); kaç tanesi sığıyorsa.
	 * Altta mikrofon (yüzen düğme) ve imza için yer kalır.
	 */
	private int addRailShortcuts(Context ctx, LinearLayout side, boolean reserve) {
		MainActivityDelegate a = getActivityDelegate();
		int hdp = YoldaStyle.heightDp(ctx);
		// sütunun sabit kısmı: üst blok (saat, tarih, hava, çizgi, hız) + alt (mikrofon ve imza) + boşluklar ≈ 250 dp
		// (Destede yüzen mikrofon payı 20 dp daha); her kısayol 48 + 8 dp
		int n = Math.max(0, Math.min(4, (hdp - (reserve ? 262 : 242)) / 56));
		side.addView(new View(ctx), new LinearLayout.LayoutParams(-1, 0, 1f));
		Object[][] q = {{"Eve git", R.drawable.yi_home_fill, 0xFFF59E6B}, {"İşe git", R.drawable.yi_work, 0xFFF2C14E},
				{"Benzinlik", R.drawable.yi_fuel, 0xFFF59E6B}, {"Otopark", R.drawable.yi_parking, 0xFFF2C14E}};
		for (int i = 0; i < n; i++) {
			String nm = (String) q[i][0];
			int col = (int) q[i][2];
			LinearLayout r = hrow(ctx);
			r.setGravity(Gravity.CENTER_VERTICAL);
			r.setPadding(dp(8), 0, dp(12), 0);
			GradientDrawable rb = new GradientDrawable();
			rb.setCornerRadius(dp(14));
			rb.setColor(0x14FFFFFF);
			rb.setStroke(Math.max(1, dp(1)), 0x17FFFFFF);
			YoldaGlass.paint(r, rb);
			r.setClickable(true);
			r.setContentDescription(nm);
			r.setOnClickListener(v -> {
				YoldaStyle.haptic(v);
				switch (nm) {
					case "Eve git" -> NavFragment.voiceGo(a, "home", null);
					case "İşe git" -> NavFragment.voiceGo(a, "work", null);
					case "Benzinlik" -> NavFragment.navigateTo(ctx, "benzin istasyonu", false);
					default -> NavFragment.navigateTo(ctx, "otopark", false);
				}
			});
			pressEffect(r);
			FrameLayout ib = new FrameLayout(ctx);
			GradientDrawable ig = new GradientDrawable();
			ig.setCornerRadius(dp(9));
			ig.setColor(YoldaStyle.alpha(col, 0.16f));
			ig.setStroke(Math.max(1, dp(1)), YoldaStyle.alpha(col, 0.30f));
			YoldaGlass.paintSoft(ib, ig);
			ImageView ii = new ImageView(ctx);
			ii.setImageResource((int) q[i][1]);
			ii.setImageTintList(ColorStateList.valueOf(col));
			ib.addView(ii, new FrameLayout.LayoutParams(dp(15), dp(15), Gravity.CENTER));
			r.addView(ib, new LinearLayout.LayoutParams(dp(28), dp(28)));
			TextView tx = text(ctx, nm, 14, true, t.ink);
			tx.setSingleLine(true);
			tx.setPadding(dp(10), 0, 0, 0);
			r.addView(tx, new LinearLayout.LayoutParams(0, -2, 1f));
			TextView ch = text(ctx, "›", 18, false, 0x66FFFFFF);
			r.addView(ch);
			LinearLayout.LayoutParams rl = new LinearLayout.LayoutParams(-1, dp(48));
			if (i > 0) rl.topMargin = dp(8);
			side.addView(r, rl);
		}
		side.addView(new View(ctx), new LinearLayout.LayoutParams(-1, 0, 1f));
		if (reserve) side.addView(new View(ctx), new LinearLayout.LayoutParams(-1, dp(80))); // mikrofon ve imza payı
		return n;
	}

	/**
	 * Pano / Izgara / Panel sol sütunla mı kurulsun: yatay ve en az 720 dp (araç ekranı gibi). Daha dar yatay
	 * ekranda içerik (oynatıcı, kartlar) sol sütunla sıkışıyordu: orada başlık şeridi kalır.
	 */
	private boolean railWanted(Context ctx) {
		return deckSideWanted(ctx) && (YoldaStyle.widthDp(ctx) >= 720);
	}

	/** v3 yatay düzen kuruldu mu (sol sütun); kaç kısayol sütunda (4 değilse altta şerit kalır). */
	private boolean railBuilt;
	private int railShortcuts;

	/**
	 * v3 yatay iskelet (Pano, Izgara, Panel): solda sabit sütun — saat, tarih, hava, hız, kısayollar, mikrofon ve
	 * imza; sağda başlık + düğme kapsülü ve içerik. Destenin sol sütunuyla aynı ölçüler.
	 */
	private View railWrap(Context ctx, MainActivityDelegate a, View body) {
		boolean car = a.isCarActivity();
		LinearLayout wrap = hrow(ctx);
		wrap.setPadding(dp(20), YoldaStyle.cutoutTop(ctx) + dp(car ? 12 : 16), dp(16), dp(12));
		LinearLayout side = new LinearLayout(ctx);
		side.setOrientation(LinearLayout.VERTICAL);
		// saat, tarih, hava: tek dokunma alanı (hava durumu)
		LinearLayout tb = new LinearLayout(ctx);
		tb.setOrientation(LinearLayout.VERTICAL);
		tb.setClickable(true);
		tb.setContentDescription("Hava durumu");
		tb.setOnClickListener(v -> a.showFragment(R.id.yolda_weather_fragment));
		tb.setMinimumHeight(dp(48));
		phClock = text(ctx, "", 40, true, t.ink);
		phClock.setSingleLine(true);
		phClock.setIncludeFontPadding(false);
		phClock.setLetterSpacing(-0.03f);
		tb.addView(phClock);
		phDate = text(ctx, "", 13, false, t.muted);
		phDate.setSingleLine(true);
		phDate.setEllipsize(TextUtils.TruncateAt.END);
		phDate.setPadding(0, dp(6), 0, 0);
		tb.addView(phDate);
		LinearLayout wl = hrow(ctx);
		wl.setGravity(Gravity.CENTER_VERTICAL);
		wl.setPadding(0, dp(3), 0, 0);
		phWeatherIcon = text(ctx, (weather != null) ? YoldaWeather.emojiNow(weather.code()) : "", 13, false, t.muted);
		wl.addView(phWeatherIcon);
		phWeather = text(ctx, (weather != null) ? (" " + weather.temp() + "°") : "", 13, false, t.muted);
		wl.addView(phWeather);
		phWeatherCond = text(ctx, (weather != null) ? shortCond(weather.code()) : "", 13, false, t.muted);
		phWeatherCond.setPadding(dp(6), 0, 0, 0);
		phWeatherCond.setSingleLine(true);
		wl.addView(phWeatherCond);
		phWeatherPlace = null;
		tb.addView(wl);
		side.addView(tb);
		View hr = new View(ctx);
		hr.setBackgroundColor(0x14FFFFFF);
		LinearLayout.LayoutParams hl = new LinearLayout.LayoutParams(-1, Math.max(1, dp(1)));
		hl.topMargin = hl.bottomMargin = dp(14);
		side.addView(hr, hl);
		// hız: levha 52, anlık hız 30, altında radar / sınır
		LinearLayout sp = hrow(ctx);
		sp.setGravity(Gravity.CENTER_VERTICAL);
		sp.setClickable(true);
		sp.setContentDescription("Hız ve radar");
		sp.setMinimumHeight(dp(52));
		sp.setOnClickListener(v -> a.showFragment(R.id.yolda_radar_fragment));
		phLimitSign = text(ctx, "—", 20, true, 0xFF141014);
		phLimitSign.setGravity(Gravity.CENTER);
		GradientDrawable sg = new GradientDrawable();
		sg.setShape(GradientDrawable.OVAL);
		sg.setColor(0xFFFFFFFF);
		sg.setStroke(dp(6), 0xFFE53935);
		phLimitSign.setBackground(sg);
		sp.addView(phLimitSign, new LinearLayout.LayoutParams(dp(52), dp(52)));
		LinearLayout sc = new LinearLayout(ctx);
		sc.setOrientation(LinearLayout.VERTICAL);
		sc.setPadding(dp(12), 0, 0, 0);
		phRadar = text(ctx, "", 30, true, t.ink);
		phRadar.setSingleLine(true);
		phRadar.setIncludeFontPadding(false);
		sc.addView(phRadar);
		phLimit = text(ctx, "", 12, false, t.muted);
		phLimit.setSingleLine(true);
		phLimit.setPadding(0, dp(4), 0, 0);
		sc.addView(phLimit);
		sp.addView(sc);
		gaugeInto(ctx, sp, 84, phLimitSign, sc);
		side.addView(sp);
		for (TextView tv : new TextView[]{phClock, phDate, phWeather, phWeatherCond, phRadar, phLimit}) legible(tv);
		railShortcuts = addRailShortcuts(ctx, side, false);
		// altta: mikrofon (altın) ve imza
		LinearLayout mr = hrow(ctx);
		mr.setGravity(Gravity.CENTER_VERTICAL);
		ImageView mic = roundButton(ctx, R.drawable.yi_mic, "Merhaba Yolda", v -> a.startVoiceAssistant());
		GradientDrawable mg = new GradientDrawable();
		mg.setShape(GradientDrawable.OVAL);
		mg.setColor(0x33000000);
		mg.setStroke(dp(2), YoldaStyle.signal(ctx));
		YoldaGlass.paint(mic, mg);
		mic.setImageTintList(ColorStateList.valueOf(YoldaStyle.signal(ctx)));
		mr.addView(mic, new LinearLayout.LayoutParams(dp(52), dp(52)));
		TextView sig = inlineSignature(ctx, 24);
		LinearLayout.LayoutParams sl = new LinearLayout.LayoutParams(-2, -2);
		sl.leftMargin = dp(12);
		mr.addView(sig, sl);
		side.addView(mr);
		wrap.addView(side, new LinearLayout.LayoutParams(dp(car ? 176 : 196), -1));
		if (v5()) { // v5: sütun etkinlikte; alanın kendi kenar payı
			side.setVisibility(View.GONE);
			wrap.setPadding(dp(YoldaStyle.INSET), dp(YoldaStyle.TOP), dp(YoldaStyle.INSET), dp(YoldaStyle.INSET));
		}
		// sağ: başlık + tek düğme kapsülü, altında içerik
		LinearLayout main = new LinearLayout(ctx);
		main.setOrientation(LinearLayout.VERTICAL);
		LinearLayout top = hrow(ctx);
		top.setGravity(Gravity.CENTER_VERTICAL);
		// günün şeridi; yol tarifi varken yerini yol şeridi alır (üstte ayrı şerit kartları aşağı itiyordu; araç, 13 Ara)
		LinearLayout.LayoutParams slotLp = new LinearLayout.LayoutParams(0, -1, 1f);
		slotLp.rightMargin = dp(10);
		top.addView(me.aap.fermata.ui.view.YoldaNavStrip.titleSlot(a, pulse(ctx, a)), slotLp);
		LinearLayout seg = headCapsule(ctx, a, v -> showPhoneCardsEditor(ctx));
		if (!matchCapsule(ctx, a, top, slotLp, seg)) top.addView(seg, new LinearLayout.LayoutParams(-2, dp(SEG_DP)));
		LinearLayout.LayoutParams tl = new LinearLayout.LayoutParams(-1, dp(52));
		tl.bottomMargin = dp(10);
		main.addView(top, tl);
		main.addView(body, new LinearLayout.LayoutParams(-1, 0, 1f));
		LinearLayout.LayoutParams ml = new LinearLayout.LayoutParams(0, -1, 1f);
		ml.leftMargin = v5() ? 0 : dp(18);
		wrap.addView(main, ml);
		railBuilt = true;
		return wrap;
	}

	/** Üst satırdaki günün şeridi; kartı ekranda olan bilgiler tekrar edilmez. */
	private View pulse(Context ctx, MainActivityDelegate a) {
		java.util.Set<String> on = new java.util.HashSet<>();
		for (YoldaDeck.Card c : phoneCards(ctx)) on.add(c.type());
		return new me.aap.fermata.ui.view.YoldaPulse(ctx, a, on);
	}

	/** "Düzenle" yazısı (kart düzenleme) ve hapın kendisi. */
	@Nullable
	private TextView editLabel;
	@Nullable
	private View editPillView;

	/**
	 * Üst menü: her görünümde ve her temada aynı tek cam (liquid) kapsül, yalnız simgeler:
	 * ✎ Düzenle · Görünüm · Tema · Ayarlar.
	 */
	private LinearLayout headCapsule(Context ctx, MainActivityDelegate a, View.OnClickListener edit) {
		LinearLayout seg = capsule(ctx);
		seg.addView(segButton(ctx, R.drawable.yi_edit, "Kartları düzenle", edit), new LinearLayout.LayoutParams(dp(SEG_W), dp(SEG_DP)));
		seg.addView(segButton(ctx, R.drawable.yi_grid, "Görünüm seç", v -> showViewPicker(ctx)), new LinearLayout.LayoutParams(dp(SEG_W), dp(SEG_DP)));
		seg.addView(segButton(ctx, R.drawable.yi_palette, "Tema: " + YoldaStyle.label(ctx),
				v -> me.aap.fermata.ui.view.YoldaThemePicker.show(a)), new LinearLayout.LayoutParams(dp(SEG_W), dp(SEG_DP)));
		seg.addView(segButton(ctx, R.drawable.yi_settings, "Ayarlar", v -> a.showFragment(R.id.yolda_menu_fragment)),
				new LinearLayout.LayoutParams(dp(SEG_W), dp(SEG_DP)));
		return seg;
	}

	/**
	 * Tek Cam: üst kapsül altındaki kart camıyla aynı genişlikte (kullanıcı isteği 27 Ara). {@code title}: satırdaki başlık
	 * yuvasının yeri. Cam çok darsa (düğme parmağa küçük kalır) dokunulmaz, false döner.
	 */
	private boolean matchCapsule(Context ctx, MainActivityDelegate a, LinearLayout row, LinearLayout.LayoutParams title, LinearLayout seg) {
		if (!oneBuilt || !v5() || !a.isYoldaRailVisible()) return false;
		float now = oneNow(ctx, panoSize());
		float glass = (1 - now) * (YoldaStyle.widthDp(ctx) - me.aap.fermata.ui.view.YoldaRail.widthDp(ctx) - 22
				- YoldaStyle.BODY_LEFT - YoldaStyle.BODY_RIGHT - 2 * YoldaStyle.INSET) - YoldaStyle.GAP;
		if (glass < 4 * 42 + 4) return false;
		seg.removeAllViews(); // sade kapsül (kullanıcı onayı 28 Ara): Görünüm ve üç nokta; ötekiler sağ camda açılan menüde
		LinearLayout look = hrow(ctx);
		look.setGravity(Gravity.CENTER_VERTICAL);
		look.setPadding(dp(13), 0, dp(4), 0);
		YoldaOne.flat(look, 22);
		look.setClickable(true);
		look.setFocusable(true);
		look.setContentDescription("Görünüm seç");
		look.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			showViewPicker(ctx);
		});
		ImageView gi = new ImageView(ctx);
		gi.setImageResource(R.drawable.yi_grid);
		gi.setImageTintList(ColorStateList.valueOf(K_TEXT));
		look.addView(gi, new LinearLayout.LayoutParams(dp(20), dp(20)));
		TextView gt = fitText(ctx, 16, 12, 1, true, K_TEXT, "Görünüm");
		gt.setIncludeFontPadding(false);
		LinearLayout.LayoutParams gl = new LinearLayout.LayoutParams(0, -2, 1f);
		gl.leftMargin = dp(8);
		look.addView(gt, gl);
		seg.addView(look, new LinearLayout.LayoutParams(0, dp(SEG_DP), 1f));
		View bar = new View(ctx);
		bar.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{0x00FFFFFF, 0x59FFFFFF, 0x59FFFFFF, 0x00FFFFFF}));
		seg.addView(bar, new LinearLayout.LayoutParams(Math.max(1, dp(1)), dp(28)));
		oneDots = segButton(ctx, R.drawable.yi_more, "Diğer seçenekler", v -> showOneMenu(oneMenu == null));
		oneDots.setPadding(dp(13), dp(12), dp(13), dp(12));
		seg.addView(oneDots, new LinearLayout.LayoutParams(dp(50), dp(SEG_DP)));
		YoldaOne.Sheen.on(seg, 0, a.isCarActivity()); // öteki camlar gibi kenarı çalan sesle parlar (kullanıcı 28 Ara)
		FrameLayout over = new FrameLayout(ctx); // payı kart sütununkiyle aynı
		over.setClipChildren(false);
		over.setPadding(dp(YoldaStyle.GAP), 0, 0, 0);
		over.addView(seg, new FrameLayout.LayoutParams(-1, dp(SEG_DP)));
		title.weight = now;
		title.rightMargin = 0;
		row.addView(over, new LinearLayout.LayoutParams(0, dp(SEG_DP), 1 - now));
		return true;
	}

	/** Boş üst menü kapsülü: temanın camı (her temada aynı yapı). */
	private LinearLayout capsule(Context ctx) {
		LinearLayout seg = hrow(ctx);
		seg.setGravity(Gravity.CENTER_VERTICAL);
		seg.setPadding(dp(2), 0, dp(2), 0);
		seg.setBackground(YoldaStyle.glass(ctx, t, 999));
		return seg;
	}

	/**
	 * Üst kapsüldeki düğme: dokunma alanı 48 dp (araçta parmakla basılır), simge küçük (20 dp) ve kapsül ince:
	 * görünüş sade, basılan alan küçülmez.
	 */
	private static final int SEG_DP = 48;
	/** Kapsülde düğmeler sık (⌂ de görünce dar ekranda üst satır taşıyordu). */
	private static final int SEG_W = 44, SEG_WIDE = 48;

	/** Destenin üst satırı: Görünüm · Tema · Ayarlar · Düzenle tek kapsülde (çalan ve ↺ ayrı kalır). */
	private void groupHeaderButtons(Context ctx, LinearLayout top) {
		List<View> pick = new ArrayList<>();
		for (int i = 0; i < top.getChildCount(); i++) {
			View v = top.getChildAt(i);
			CharSequence d = v.getContentDescription();
			if (!(v instanceof ImageView) || (d == null)) continue;
			String ds = d.toString();
			if (ds.equals("Görünüm seç") || ds.startsWith("Tema:") || ds.equals("Ayarlar")) pick.add(v);
		}
		if (pick.size() < 2) return;
		// geçmiş (kaldırılan kartlar) ve düzenle de aynı kapsülde, başta (yalnız simge)
		if ((editBtn != null) && (editBtn.getParent() == top)) pick.add(0, editBtn);
		if ((restoreBtn != null) && (restoreBtn.getParent() == top)) pick.add(0, restoreBtn);
		if ((homeCardBtn != null) && (homeCardBtn.getParent() == top)) pick.add(0, homeCardBtn);
		LinearLayout seg = capsule(ctx);
		android.util.TypedValue tv = new android.util.TypedValue();
		ctx.getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, tv, true);
		for (View v : pick) {
			top.removeView(v);
			v.setBackgroundResource(tv.resourceId);
			v.setPadding(dp(11), dp(14), dp(11), dp(14));
			seg.addView(v, new LinearLayout.LayoutParams(dp((railDeck() && (YoldaStyle.widthDp(ctx) >= 700)) ? SEG_WIDE : SEG_W), dp(SEG_DP)));
		}
		top.addView(seg, new LinearLayout.LayoutParams(-2, dp(SEG_DP)));
	}

	/** Kapsül içindeki düğme: kendi zemini yok (kapsülün zemini), 48dp dokunma alanı. */
	private ImageView segButton(Context ctx, @DrawableRes int icon, String desc, View.OnClickListener click) {
		ImageView b = roundButton(ctx, icon, desc, click);
		android.util.TypedValue tv = new android.util.TypedValue();
		ctx.getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, tv, true);
		b.setBackgroundResource(tv.resourceId); // basınca dalga, zemin kapsülde
		b.setPadding(dp(11), dp(14), dp(11), dp(14)); // simge 20 dp
		return b;
	}

	/**
	 * Çalan yokken oynatıcı alanında hızlı başlat: Müzik · TV · YouTube. Dikey (alan yüksekse): "HIZLI BAŞLAT"
	 * etiketi ve alt alta kapsüller; yatay (alçak alan): yan yana yuvarlak düğmeler ve altında ad.
	 */
	private View quickStart(Context ctx, MainActivityDelegate a, boolean tall) {
		LinearLayout box = new LinearLayout(ctx);
		box.setOrientation(tall ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
		if (tall) {
			TextView tg = text(ctx, "HIZLI BAŞLAT", 10, true, YoldaStyle.alpha(K_SUB, 0.85f));
			tg.setLetterSpacing(0.1f);
			tg.setPadding(dp(2), 0, 0, dp(8));
			box.addView(tg);
		}
		Object[][] qs = {{"Müzik", R.drawable.yi_music, 0xFFC084FC, YoldaDeck.MUSIC},
				{"TV", R.drawable.yi_tv, 0xFF60A5FA, YoldaDeck.TV},
				{"YouTube", R.drawable.yi_brand_youtube, 0xFFFF4D4D, YoldaDeck.YOUTUBE}};
		for (int n = 0; n < qs.length; n++) {
			String name = (String) qs[n][0];
			int icon = (int) qs[n][1], color = YoldaMetal.on(ctx) ? YoldaMetal.tone(ctx).m() : (int) qs[n][2];
			String type = (String) qs[n][3];
			View.OnClickListener go = v -> {
				YoldaStyle.haptic(v);
				if (YoldaDeck.MUSIC.equals(type)) a.showFragment(R.id.yolda_music);
				else if (YoldaDeck.TV.equals(type)) ChannelsFragment.openSegment(a, false);
				else a.showFragment(R.id.yolda_youtube);
			};
			FrameLayout dot = new FrameLayout(ctx);
			GradientDrawable dg = new GradientDrawable();
			dg.setCornerRadius(dp(10));
			dg.setColor(YoldaStyle.alpha(color, 0.20f));
			dg.setStroke(Math.max(1, dp(1)), YoldaStyle.alpha(color, 0.42f));
			YoldaGlass.paintSoft(dot, dg);
			ImageView ic = new ImageView(ctx);
			ic.setImageResource(icon);
			if (!YoldaDeck.YOUTUBE.equals(type))
				ic.setImageTintList(ColorStateList.valueOf(YoldaKokpitPalette.blend(color | 0xFF000000, 0xFFFFFFFF, 0.28f)));
			TextView tx = text(ctx, name, tall ? 17 : 11, true, 0xFFFFFFFF);
			tx.setSingleLine(true);
			if (tall) { // kapsül: simge kutusu + ad
				LinearLayout pill = hrow(ctx);
				pill.setGravity(Gravity.CENTER_VERTICAL);
				pill.setPadding(dp(8), 0, dp(14), 0);
				pill.setBackground(headPill());
				pill.setClickable(true);
				pill.setContentDescription("Başlat: " + name);
				pill.setOnClickListener(go);
				pressEffect(pill);
				dot.addView(ic, new FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER));
				pill.addView(dot, new LinearLayout.LayoutParams(dp(34), dp(34)));
				tx.setPadding(dp(10), 0, 0, 0);
				pill.addView(tx);
				LinearLayout.LayoutParams pl2 = new LinearLayout.LayoutParams(-1, 0, 1f);
				if (n > 0) pl2.topMargin = dp(8);
				box.addView(pill, pl2);
			} else { // yuvarlak düğme, altında ad
				LinearLayout it = new LinearLayout(ctx);
				it.setOrientation(LinearLayout.VERTICAL);
				it.setGravity(Gravity.CENTER_HORIZONTAL);
				it.setClickable(true);
				it.setContentDescription("Başlat: " + name);
				it.setOnClickListener(go);
				pressEffect(it);
				dg.setCornerRadius(dp(999));
				dot.addView(ic, new FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER));
				it.addView(dot, new LinearLayout.LayoutParams(dp(48), dp(48)));
				tx.setPadding(0, dp(4), 0, 0);
				tx.setGravity(Gravity.CENTER_HORIZONTAL); // ad dairenin tam altında (sola yaslanıyordu, araçta görüldü)
				it.addView(tx, new LinearLayout.LayoutParams(-1, -2));
				LinearLayout.LayoutParams il = new LinearLayout.LayoutParams(dp(60), -2);
				box.addView(it, il);
			}
		}
		return box;
	}

	/** Çalan yokken hızlı başlat: alan yüksekliğine göre dikey ya da yatay biçim; çalan varsa gizli. */
	private void updateQuickStart() {
		if (!isAdded() || (phQuickTall == null) || (phQuickWide == null)) return;
		// canlı yolda manzara açık kalır: aynı kaynaklar alt şeritte ve kutularda var
		boolean empty = (phRoad == null) && (phNowTitle != null) && (NOTHING.contentEquals(phNowTitle.getText()) || NOTHING_SHORT.contentEquals(phNowTitle.getText())
				|| ((restNow != null) && restNow.isVideo() && !panoBuiltWithVideo)) // son izlenen video: alanda görüntü yok, kaynaklar durur
				&& ((phRecord == null) || (phRecord.getVisibility() != View.VISIBLE)); // plak varken düğmeler üstüne binmesin
		View art = (View) phQuickTall.getParent();
		boolean tall = (art != null) && (art.getHeight() >= dp(208));
		int vt = (empty && tall) ? View.VISIBLE : View.GONE, vw = (empty && !tall) ? View.VISIBLE : View.GONE;
		if ((art != null) && (phQuickWide instanceof ViewGroup qg) && (qg.getChildCount() == 3)) {
			// yan yana üç düğme: sağ üstteki büyüt düğmesine (56 dp) ve kenara yer bırakarak sığdır
			// boşken büyüt düğmesi gizli: alanın tamamı; geniş alanda düğmeler biraz büyür (en çok 76 dp sütun, 56 dp daire)
			int itemW = Math.min(dp(76), (art.getWidth() - dp(20)) / 3);
			boolean labels = itemW >= dp(52);
			for (int i = 0; i < 3; i++) {
				View it = qg.getChildAt(i);
				ViewGroup.LayoutParams lp = it.getLayoutParams();
				int w = Math.max(dp(44), itemW);
				if (lp.width != w) {
					lp.width = w;
					it.setLayoutParams(lp);
				}
				if ((it instanceof ViewGroup ig) && (ig.getChildCount() > 1)) ig.getChildAt(1).setVisibility(labels ? View.VISIBLE : View.GONE);
				if ((it instanceof ViewGroup ig2) && (ig2.getChildCount() > 0)) {
					ViewGroup.LayoutParams dl = ig2.getChildAt(0).getLayoutParams();
					// 60 dp sütunda 48 dp (eskisi gibi), 76 dp'de 56 dp; alçak alanda adla birlikte sığacak kadar
					int ds = Math.min(dp(56), Math.max(Math.min(w, dp(44)), w - dp(12)));
					ds = Math.min(ds, Math.max(dp(36), art.getHeight() - dp(40)));
					if (dl.width != ds) {
						dl.width = dl.height = ds;
						ig2.getChildAt(0).setLayoutParams(dl);
					}
				}
			}
		}
		if (phResize != null) phResize.setVisibility(empty ? View.GONE : View.VISIBLE); // çalan yokken büyütecek bir şey yok
		if (phQuickTall.getVisibility() != vt) phQuickTall.setVisibility(vt);
		if (phQuickWide.getVisibility() != vw) phQuickWide.setVisibility(vw);
		// yan yana düğmeler alanın ortasında: sağ alttaki imza son düğmenin adının ("YouTube") üstüne biniyordu.
		// Düğmeler görünürken imza saklanır (GONE = imza başka yerde, ona dokunulmaz)
		if (art instanceof ViewGroup ag) {
			View sig = ag.findViewWithTag("yolda_signature");
			if ((sig != null) && (sig.getVisibility() != View.GONE)) {
				// alçak alanda (yatay telefon) imza sağ üstteki büyütme düğmesine biniyordu: sola geçer
				int side = Gravity.BOTTOM | ((art.getHeight() < dp(112)) ? Gravity.START : Gravity.END);
				if ((sig.getLayoutParams() instanceof FrameLayout.LayoutParams fl) && (fl.gravity != side)) {
					fl.gravity = side;
					fl.leftMargin = dp(12);
					sig.setLayoutParams(fl);
				}
				int sv = (vw == View.VISIBLE) ? View.INVISIBLE : View.VISIBLE;
				if (sig.getVisibility() != sv) sig.setVisibility(sv);
			}
		}
	}

	/** Yatay Pano oynatıcısının önceki / sonraki düğmesi: hafif cam halka. */
	private ImageView nowCtl(Context ctx, @DrawableRes int icon, String desc, View.OnClickListener click) {
		ImageView b = roundButton(ctx, icon, desc, click);
		GradientDrawable g = new GradientDrawable();
		g.setShape(GradientDrawable.OVAL);
		g.setColor(0x14FFFFFF);
		g.setStroke(Math.max(1, dp(1)), 0x1FFFFFFF);
		YoldaGlass.paint(b, g);
		b.setPadding(dp(14), dp(14), dp(14), dp(14));
		return b;
	}

	/** Geçmiş kaydının türüne göre renk / simge (TV, Radyo, Video, Müzik). */
	private static int kindColor(String kind) {
		return switch (String.valueOf(kind)) {
			case "TV" -> 0xFF60A5FA;
			case "Radyo" -> 0xFFF59E0B;
			case "Video" -> 0xFFF472B6;
			default -> 0xFFC084FC;
		};
	}

	@DrawableRes
	private static int kindIcon(String kind) {
		return switch (String.valueOf(kind)) {
			case "TV" -> R.drawable.yi_tv;
			case "Radyo" -> R.drawable.yi_live;
			case "Video" -> R.drawable.yi_movie;
			default -> R.drawable.yi_music;
		};
	}

	/** Kartın tam yazılı ana düğmesi (tasarım): yoksa null. */
	@Nullable
	private View primaryAction(Context ctx, YoldaDeck.Card c) {
		if (editing) return null;
		MainActivityDelegate a = getActivityDelegate();
		String type = c.type();
		if (YoldaDeck.CALLS.equals(type)) return fit().row() ? null : callsPrimary(ctx, a);
		if (YoldaDeck.TV.equals(type) || YoldaDeck.RADIO.equals(type)) {
			if (!fit().row()) return null; // kartın içinde son izlenen satırı ve ▶ var
			String kind = YoldaDeck.TV.equals(type) ? "TV" : "Radyo";
			for (YoldaPlayHistory.Entry e : YoldaPlayHistory.all(ctx))
				if (kind.equals(e.kind())) return primaryPill(ctx, "▶  " + e.name(), "Aç: " + e.name(), v -> resumeEntry(a, e));
			return null;
		}
		if (YoldaDeck.MUSIC.equals(type)) {
			List<YtMusic.Track> rec = MusicFragment.recent(ctx);
			if (rec.isEmpty()) return null;
			return primaryPill(ctx, "⤮  Karışık çal", "Karışık çal", v -> {
				List<YtMusic.Track> sh = new ArrayList<>(rec);
				java.util.Collections.shuffle(sh);
				MusicFragment.playTracks(a, sh, 0);
			});
		}
		if (YoldaDeck.FUEL.equals(type))
			return primaryPill(ctx, "En yakın istasyon", "En yakın benzin istasyonu",
					v -> NavFragment.navigateTo(ctx, "benzin istasyonu", false));
		return null;
	}

	/** Alçak Kaldığın yerden kartı için "▶ Devam et" (hiç çalınmadıysa null). */
	@Nullable
	private View resumePill(Context ctx) {
		YoldaPlayHistory.Entry e = resumeTarget(ctx);
		if (e == null) return null;
		MainActivityDelegate a = getActivityDelegate();
		MediaLib.PlayableItem li = lastItem;
		return primaryPill(ctx, "▶  Devam et", "Devam et: " + e.name(), v -> {
			if ((li != null) && li.getId().equals(e.id())) playItem(a, li);
			else resumeEntry(a, e);
		});
	}

	/** Açık dolgulu, tam yazılı ana düğme (Devam et ile aynı biçim). */
	private TextView primaryPill(Context ctx, String label, String desc, View.OnClickListener click) {
		TextView go = text(ctx, label, lowFx ? 18 : 16, true, mainInk(ctx, 0xFF3A1A2C));
		go.setGravity(Gravity.CENTER);
		go.setSingleLine(true);
		go.setEllipsize(TextUtils.TruncateAt.END);
		go.setPadding(dp(16), 0, dp(16), 0);
		go.setIncludeFontPadding(false);
		// büyük yazıda (%130) alçak kartın başlık satırında düğme satırdan taşıyordu: büyüme %15'te tutulur
		float fs = ctx.getResources().getConfiguration().fontScale;
		if (fs > 1.15f) go.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, (lowFx ? 18 : 16) * 1.15f / fs);
		GradientDrawable gg = new GradientDrawable();
		gg.setCornerRadius(dp(999));
		paintMain(ctx, go, gg, 0xFFF6F1F4);
		go.setClickable(true);
		go.setContentDescription(desc);
		go.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			click.onClick(v);
		});
		pressEffect(go);
		return go;
	}

	/** Kartın altındaki ana düğmenin yüksekliği; büyük yazıda (%115+) 48 dp (üstteki şerit uzayıp düğme karttan taşıyordu). */
	private int primaryH(Context ctx, Fit fz) {
		float fs = ctx.getResources().getConfiguration().fontScale;
		return (fs > 1.15f) ? dp(48) : Math.max(dp(48), dp(fz.chipH()));
	}

	/** Kaldığın yerden kartının hedefi: en son çalınan (geçmişteki kaydıyla); hiç yoksa null. */
	@Nullable
	private YoldaPlayHistory.Entry resumeTarget(Context ctx) {
		List<YoldaPlayHistory.Entry> l = YoldaPlayHistory.all(ctx);
		if (!l.isEmpty()) return l.get(0); // kitaplığın "son çalınan"ı YouTube Music şarkısını bilmez, eski radyoyu gösteriyordu
		if (lastItem != null) {
			return new YoldaPlayHistory.Entry(lastItem.getId(), lastItem.getName(),
					lastItem.isStream() ? (lastItem.isVideo() ? "TV" : "Radyo") : (lastItem.isVideo() ? "Video" : "Müzik"),
					null, 0, 0, System.currentTimeMillis());
		}
		return null;
	}

	/** Çalan yokken oynatıcı kartında duran son dinlenen; çalan varken ya da geçmiş boşken null. */
	@Nullable
	private YoldaPlayHistory.Entry restNow;
	/** Onun kapağı (yalnız şarkıda) ve adresi. */
	@Nullable
	private YoldaArt.Art restArt;
	@Nullable
	private String restArtKey;

	/** Karttaki kapak: çalanın kapağı; duran / kapatılan şarkıda onun son bilinen kapağı. */
	@Nullable
	private YoldaArt.Art shownArt() {
		YoldaArt.Art now = (restNow != null) ? null : YoldaArt.current();
		return (now != null) ? now : restArt;
	}

	private void restCover(MainActivityDelegate a, @Nullable String title, @Nullable MediaLib.PlayableItem pi, boolean music) {
		String u = null;
		if ((restNow != null) && !restNow.isVideo() && !restNow.isLive()) {
			YtMusic.Track tr = MusicFragment.recentOf(a.getContext(), restNow.id());
			if (tr != null) u = MusicFragment.bigThumb(tr.thumb());
		} else if ((restNow == null) && (title != null) && (songForTest == null) && (YoldaArt.current() == null)
				&& ((pi == null) || music || (!pi.isStream() && !pi.isVideo()))) { // durdurulan şarkının kapağı kartta kalsın
			for (YtMusic.Track tr : MusicFragment.recent(a.getContext())) if (YoldaNowPlaying.isSong(title, tr.title())) {
				u = MusicFragment.bigThumb(tr.thumb());
				break;
			}
		}
		if (java.util.Objects.equals(u, restArtKey)) return;
		String k = restArtKey = u;
		restArt = null;
		if (k == null) return;
		YoldaArt.load(a, k, art -> {
			if ((art == null) || !k.equals(restArtKey)) return;
			restArt = art;
			if (root != null) root.post(() -> {
				if (isAdded() && k.equals(restArtKey)) updatePhoneLive();
			});
		});
	}

	/** Kaldığın yerden kartının ortası: kaynak simgesi, ad, "TV · az önce · %38", ilerleme çubuğu. */
	private View resumeBox(Context ctx, int room) {
		YoldaPlayHistory.Entry e = resumeTarget(ctx);
		LinearLayout box = new LinearLayout(ctx);
		box.setOrientation(LinearLayout.VERTICAL);
		box.setPadding(dp(14), dp(12), dp(14), dp(12));
		GradientDrawable bg = new GradientDrawable();
		bg.setCornerRadius(dp(18));
		bg.setColor(0x29000000);
		bg.setStroke(Math.max(1, dp(1)), 0x14FFFFFF);
		YoldaGlass.paint(box, bg);
		if (e == null) return box;
		LinearLayout r = hrow(ctx);
		r.setGravity(Gravity.CENTER_VERTICAL);
		int kc = kindColor(e.kind());
		FrameLayout kb = new FrameLayout(ctx);
		GradientDrawable kg = new GradientDrawable();
		kg.setCornerRadius(dp(12));
		kg.setColor(YoldaStyle.alpha(kc, 0.20f));
		kg.setStroke(Math.max(1, dp(1)), YoldaStyle.alpha(kc, 0.42f));
		YoldaGlass.paintSoft(kb, kg);
		ImageView ki = new ImageView(ctx);
		ki.setImageResource(kindIcon(e.kind()));
		ki.setImageTintList(ColorStateList.valueOf(YoldaKokpitPalette.blend(kc | 0xFF000000, 0xFFFFFFFF, 0.28f)));
		kb.addView(ki, new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER));
		boolean xl = bigCard(), low = xl && (room < 100); // alçak kartta yazı ve pay küçülür: düğmeler karttan taşıyordu
		if (low) box.setPadding(dp(14), dp(6), dp(14), dp(6));
		// geniş kartta simge yere göre: alçak kartta kutu sığmayıp ilerleme çubuğu kesiliyordu
		int side = xl ? Math.max(44, Math.min(84, room - (low ? 12 : 24) - ((e.percent() >= 1) ? 18 : 0))) : 44;
		r.addView(kb, new LinearLayout.LayoutParams(dp(side), dp(side)));
		if (xl) {
			kg.setCornerRadius(dp(Math.min(24, side * .29f)));
			ki.setLayoutParams(new FrameLayout.LayoutParams(dp(side * .52f), dp(side * .52f), Gravity.CENTER));
			bg.setCornerRadius(dp(28));
		}
		LinearLayout tx = new LinearLayout(ctx);
		tx.setOrientation(LinearLayout.VERTICAL);
		tx.setPadding(dp(xl ? 18 : 12), 0, 0, 0);
		TextView n = text(ctx, e.name(), low ? 21 : xl ? 27 : lowFx ? 17 : 15, true, 0xFFFFFFFF);
		n.setSingleLine(true);
		n.setEllipsize(TextUtils.TruncateAt.END);
		tx.addView(n);
		int pc = e.percent();
		if (pc < 1) pc = -1; // "%0" yazma, boş çubuk gösterme
		TextView m = text(ctx, e.kind() + " · " + YoldaPlayHistory.ago(e.at(), System.currentTimeMillis()) + ((pc >= 0) ? (" · %" + pc) : ""),
				low ? 14 : xl ? 17 : lowFx ? 14 : 12, false, 0xCCFFFFFF);
		m.setSingleLine(true);
		m.setEllipsize(TextUtils.TruncateAt.END);
		tx.addView(m);
		r.addView(tx, new LinearLayout.LayoutParams(0, -2, 1f));
		box.addView(r);
		if (pc >= 0) { // ilerleme
			FrameLayout track = new FrameLayout(ctx);
			GradientDrawable tg = new GradientDrawable();
			tg.setCornerRadius(dp(2));
			tg.setColor(0x1FFFFFFF);
			track.setBackground(tg);
			View fill = new View(ctx);
			GradientDrawable fg = new GradientDrawable();
			fg.setCornerRadius(dp(2));
			fg.setColor(YoldaStyle.signal(ctx));
			fill.setBackground(fg);
			fill.setPivotX(0);
			fill.setScaleX(pc / 100f);
			track.addView(fill, new FrameLayout.LayoutParams(-1, -1));
			LinearLayout.LayoutParams tl = new LinearLayout.LayoutParams(-1, dp(xl ? 6 : 4));
			tl.topMargin = dp(12);
			box.addView(track, tl);
		}
		return box;
	}

	/** Kaldığın yerden kartının alt satırı: tam yazılı "▶ Devam et" ve "Tümünü gör"; hiç çalınmadıysa null. */
	@Nullable
	private View resumeActions(Context ctx, MainActivityDelegate a) {
		YoldaPlayHistory.Entry e = resumeTarget(ctx);
		if (e == null) return null;
		MediaLib.PlayableItem li = lastItem;
		LinearLayout row = hrow(ctx);
		row.setGravity(Gravity.CENTER_VERTICAL);
		int ch = Math.max(dp(48), (cardH > 0) ? dp(fit().chipH()) : dp(52));
		TextView go = text(ctx, "▶  Devam et", lowFx ? 18 : 16, true, mainInk(ctx, 0xFF3A1A2C));
		go.setGravity(Gravity.CENTER);
		go.setSingleLine(true);
		GradientDrawable gg = new GradientDrawable();
		gg.setCornerRadius(dp(999));
		paintMain(ctx, go, gg, 0xFFF6F1F4);
		go.setClickable(true);
		go.setContentDescription("Devam et: " + e.name());
		go.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			if ((li != null) && li.getId().equals(e.id())) playItem(a, li);
			else resumeEntry(a, e);
		});
		pressEffect(go);
		row.addView(go, new LinearLayout.LayoutParams(0, ch, 1f));
		TextView all = chipBtn(ctx, "Geçmiş", v -> a.showFragment(R.id.yolda_history_fragment));
		all.setContentDescription("Geçmiş: son çalınanların tamamı");
		LinearLayout.LayoutParams al = new LinearLayout.LayoutParams(-2, ch);
		al.leftMargin = dp(10);
		if (!narrowHeader) row.addView(all, al); // dar telefonda yalnız "Devam et" ve › (sığsın)
		return row;
	}

	/** TV kartı etiketi: kırmızı nokta + "CANLI". */
	private static CharSequence liveTag() {
		android.text.SpannableString sp = new android.text.SpannableString("●  CANLI");
		sp.setSpan(new android.text.style.ForegroundColorSpan(0xFFFF5A5F), 0, 1, 0);
		return sp;
	}

	/** "48 km/s": sayı büyük, birim küçük ve soluk. */
	private static CharSequence speedText(String num) {
		android.text.SpannableString sp = new android.text.SpannableString(num + " km/s");
		int i = num.length();
		sp.setSpan(new android.text.style.RelativeSizeSpan(0.6f), i, sp.length(), 0);
		sp.setSpan(new android.text.style.ForegroundColorSpan(0xB3FFFFFF), i, sp.length(), 0);
		return sp;
	}

	/** Başlıktaki hava kapsülü için kısa durum ("Parçalı bulutlu" → "Parçalı"). */
	static String shortCond(int code) {
		String s = YoldaWeather.text(code);
		return s.startsWith("Parçalı") ? "Parçalı" : s;
	}

	/** Pano başlık şeridindeki hap zemini: yarı saydam, çerçevesiz (camlı kabuk değil). */
	private android.graphics.drawable.Drawable headPill() {
		GradientDrawable g = new GradientDrawable();
		g.setCornerRadius(dp(999));
		g.setColor(0x47000000); // koyu yarı saydam: açık (bulutlu / gündüz) zeminde de yazı okunur
		g.setStroke(Math.max(1, dp(1)), 0x1FFFFFFF);
		return YoldaGlass.wrap(safeCtx(), g);
	}

	/** Açık zeminde okunsun: yazıya hafif gölge. */
	private static void legible(TextView v) {
		v.setShadowLayer(6f, 0f, 1.5f, 0xB3000000);
	}

	/** Pano kartının kısa alt yazısı: kartın uzun talimat cümlesi ("Dokun, ara · basılı tut…") yerine kısa tanım. */
	static String panoSub(YoldaDeck.Card c, String sub) {
		switch (c.type()) {
			case YoldaDeck.CALLS -> {
				return "Sık aradıkların";
			}
			case YoldaDeck.PHONE -> {
				return "Telefon uygulamaları";
			}
			case YoldaDeck.NAV -> {
				return "Yol tarifi · ev · iş";
			}
			default -> {
			}
		}
		int cut = sub.indexOf(" · sesle");
		if (cut > 0) sub = sub.substring(0, cut);
		return sub;
	}

	/** Alçak satırda Pano kartı: simge yuvası ve boşluk küçülür, satır çok alçaksa alt yazı gizlenir. */
	private void panoCardTight(View card, int rh) {
		if (!(card instanceof LinearLayout f) || (f.getChildCount() < 4)) return;
		int side = Math.min(f.getPaddingLeft(), dp(12)); // dar kartta ad için daha da daralmış olabilir
		f.setPadding(side, dp(10), side, dp(8));
		View first = f.getChildAt(0);
		// Pano kartında simge yuvası üst satırın içinde; telefon karosunda doğrudan ilk öğe
		View box = ((first instanceof LinearLayout head) && (head.getChildCount() > 0)) ? head.getChildAt(0) : first;
		ViewGroup.LayoutParams bl = box.getLayoutParams();
		bl.width = bl.height = dp(34);
		box.setLayoutParams(bl);
		if ((box instanceof FrameLayout bf) && (bf.getChildCount() > 0)) {
			ViewGroup.LayoutParams il = bf.getChildAt(0).getLayoutParams();
			il.width = il.height = dp(26);
			bf.getChildAt(0).setLayoutParams(il);
		}
		if (rh < dp(84)) f.getChildAt(3).setVisibility(View.GONE);
	}

	/** Kartın alt yazısı karta tam sığmıyorsa yarım görünmesin (satırlar yerleştikten sonra bakılır). */
	private static void hideShortSub(View card) {
		if (!(card instanceof LinearLayout f) || (f.getChildCount() < 4) || !(f.getChildAt(3) instanceof TextView st)) return;
		Runnable check = () -> {
			// yer yetmeyince Android yazının kutusunu kısaltıyor (taşma ölçülmüyor): satır kutuya sığıyor mu bakılır
			if ((f.getHeight() > 0) && (st.getVisibility() != View.GONE) && (halfText(f, st)
					|| ((f.getChildAt(2) instanceof TextView ti) && halfText(f, ti)))) st.setVisibility(View.GONE);
		};
		f.post(check);
		if (f.getTag(R.id.yolda_shrink_base) != null) return;
		f.setTag(R.id.yolda_shrink_base, Boolean.TRUE);
		// ad iki satıra bölününce ya da değer sonradan gelince de bakılır ("56 dk · kaldı" araçta yarım kalıyordu, 26 Ara)
		View.OnLayoutChangeListener again = (v, l, t, r, b, ol, ot, or, ob) -> {
			if ((r - l == or - ol) && (b - t == ob - ot) && (t == ot)) return;
			f.removeCallbacks(check);
			f.post(check);
		};
		st.addOnLayoutChangeListener(again);
		f.getChildAt(2).addOnLayoutChangeListener(again);
	}

	/** Yazının satırları kendi kutusuna ya da karta sığmıyor. */
	private static boolean halfText(View card, TextView x) {
		return (x.getLayout() != null) && ((x.getBottom() > card.getHeight())
				|| (x.getLayout().getHeight() + x.getPaddingTop() + x.getPaddingBottom() > x.getHeight() + 1));
	}

	/**
	 * Pano / Izgara kartı (Panel ile aynı dil): temanın renginde koyu cam yüzey ve ince çizgi; kartın kendi rengi
	 * yalnız simge yuvasında (açık tonda simge, hafif renkli yuva); sağ üstte ince büyük harfli etiket, altta ad ve
	 * gri alt yazı (ya da tek bakış değeri). Önceden kartın tamamı kendi renginde parlıyordu (karışık, amatör).
	 */
	/** En dar kartta 12 sp'de bile sığmayan "Kaldığın yerden" yarım kalmasın ("Kaldığın", "Kaldığın yer…"): kısa adı yazılır. */
	private static void shortResume(TextView ti, YoldaDeck.Card c, String shortName) {
		if (!YoldaDeck.RESUME.equals(c.type())) return;
		ti.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
			android.text.TextPaint p = new android.text.TextPaint(ti.getPaint());
			p.setTextSize(12 * ti.getResources().getDisplayMetrics().scaledDensity);
			if ((r > l) && (p.measureText(c.title()) > r - l - 2) && !shortName.contentEquals(ti.getText()))
				ti.post(() -> ti.setText(shortName));
		});
	}

	/** Liquid Metal: simge kutusu kalkar, yerine kartın kendi çizimi gelir. */
	private void artChip(Context ctx, YoldaDeck.Card c, FrameLayout box, ImageView ic, int sizeDp) {
		android.graphics.drawable.Drawable d = YoldaMetalArt.of(ctx, c.type());
		if (d == null) return;
		box.setBackground(null);
		ic.setImageTintList(null);
		ic.setScaleType(ImageView.ScaleType.FIT_XY); // çizim kendi oranını korur
		ic.setImageDrawable(d);
		ViewGroup.LayoutParams l = ic.getLayoutParams();
		l.width = l.height = dp(sizeDp);
	}

	/** Yerine sığan yazı ({@link me.aap.fermata.ui.view.YoldaFitText}); boylar temanın ve kullanıcının yazı ölçüsüyle. */
	private TextView fitText(Context ctx, float size, float min, int lines, boolean bold, int color, CharSequence... opts) {
		float px = text(ctx, "", size, bold, color).getTextSize(), sp = getResources().getDisplayMetrics().scaledDensity;
		TextView v = new me.aap.fermata.ui.view.YoldaFitText(ctx, px, min * sp, lines, opts);
		v.setTextColor(color);
		if (bold) v.setTypeface(Typeface.DEFAULT_BOLD);
		return v;
	}

	/** Kutunun alt satırı: tek bakış değeri varsa o, yoksa kısa tanım; sığmayan yarım bırakılmaz, kısası yazılır. */
	private TextView tileSub(Context ctx, YoldaDeck.Card c, Look lk, float size) {
		Glance g = liveGlance(ctx, c.type());
		String note = YoldaDeck.shortNote(c.type()), sub = panoSub(c, lk.sub);
		int dot = sub.indexOf(" · ");
		String head = (dot > 0) ? sub.substring(0, dot) : "";
		if (head.equals(YoldaDeck.shortName(c))) head = ""; // dar kutuda "Yol tarifi / Yol tarifi" yazıyordu
		boolean alert = (g != null) && !g.l2().isEmpty();
		TextView v = (g != null) ? fitText(ctx, size, 11, 1, false, alert ? g.color() : K_SUB, g.big() + " · " + (alert ? g.l2() : g.l1()),
				g.big().toString(), note, YoldaDeck.tinyNote(c.type()), "") : fitText(ctx, size, 11, 1, false, K_SUB, sub, head, note, YoldaDeck.tinyNote(c.type()), ""); // hiçbiri sığmazsa "Telefon ek…" yerine boş
		v.setIncludeFontPadding(false);
		v.setGravity(Gravity.CENTER_VERTICAL);
		return v;
	}

	/** Pano'da geniş duran kartlar (anahtarları): yerinde yenilenince de geniş kurulsun. */
	private final java.util.Set<String> wideTiles = new java.util.HashSet<>();

	/** Eş kutular: her satırda {@code cols} kart. */
	static List<int[]> evenRows(int n, int cols) {
		List<int[]> l = new ArrayList<>();
		for (; n > 0; n -= cols) {
			int[] r = new int[Math.min(n, cols)];
			java.util.Arrays.fill(r, 1);
			l.add(r);
		}
		return l;
	}

	/**
	 * Pano'nun dizilişi (satır satır kart enleri): bir geniş kart, altında iki sıra küçük kart, yeniden geniş. Üç
	 * sütunda geniş kart bir solda bir sağda durur. Son satırda boşluk kalmaz: kalan kart genişler.
	 */
	static List<int[]> bentoRows(int n, int cols) {
		if (cols == 1) return evenRows(n, 1);
		List<int[]> l = new ArrayList<>();
		for (int i = 0; n > 0; i++) {
			int[] r;
			if (n == 1) r = new int[]{cols};
			else if (cols == 2) r = (i % 3 == 0) ? new int[]{2} : new int[]{1, 1};
			else if ((i % 3 == 0) || (n == 2)) r = (i % 6 == 3) ? new int[]{1, 2} : new int[]{2, 1};
			else r = new int[]{1, 1, 1};
			l.add(r);
			n -= r.length;
		}
		return l;
	}

	/** Geniş kartta büyük yazılacak değer: son çalınan, hava, namaz…; bilinmiyorsa kartın adı ve tanımı. */
	private Glance wideGlance(Context ctx, YoldaDeck.Card c, Look lk) {
		if (YoldaDeck.RESUME.equals(c.type())) {
			YoldaPlayHistory.Entry e = resumeTarget(ctx);
			if (e != null) return new Glance(e.name(), e.kind() + " · " + YoldaPlayHistory.ago(e.at(), System.currentTimeMillis()), "", K_SUB);
		}
		return liveGlance(ctx, c.type());
	}

	/**
	 * Pano'nun geniş kartı: solda üstte küçük ad, ortada büyük değer, altta kısa not; sağda kartın sahnesi boydan boya.
	 */
	private View panoWideCard(Context ctx, YoldaDeck.Card c) {
		Look lk = look(c);
		YoldaKokpitPalette k = kp();
		LinearLayout f = hrow(ctx);
		f.setGravity(Gravity.CENTER_VERTICAL);
		f.setPadding(dp(16), dp(8), dp(12), dp(8));
		GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{k.well(), k.wellEnd()});
		int rad = YoldaGlass.liquid(ctx) ? 28 : 22;
		bg.setCornerRadius(dp(rad));
		bg.setStroke(Math.max(1, dp(1)), k.line());
		YoldaGlass.paint(f, bg);
		f.setClickable(true);
		f.setContentDescription(c.title());
		dressTile(f, c, rad, 1f, true);
		f.setOnLongClickListener(v -> {
			showPhoneCardsEditor(ctx);
			return true;
		});
		pressEffect(f);
		Glance g = wideGlance(ctx, c, lk);
		LinearLayout tx = new LinearLayout(ctx);
		tx.setOrientation(LinearLayout.VERTICAL);
		if (g != null) {
			TextView nm = fitText(ctx, 13, 11, 1, true, YoldaKokpitPalette.blend(YoldaMetal.on(ctx) ? YoldaMetal.tone(ctx).m() : (lk.c1 | 0xFF000000), 0xFFFFFFFF, 0.45f),
					c.title(), YoldaDeck.shortName(c));
			nm.setIncludeFontPadding(false);
			tx.addView(nm);
		}
		TextView big = (g != null) ? fitText(ctx, 25, 16, 2, true, K_TEXT, g.big()) : fitText(ctx, 22, 15, 1, true, K_TEXT, c.title(), YoldaDeck.shortName(c));
		big.setIncludeFontPadding(false);
		big.setPadding(0, dp(3), 0, dp(3));
		tx.addView(big);
		boolean alert = (g != null) && !g.l2().isEmpty();
		TextView note = (g != null) ? fitText(ctx, 13, 11, 1, false, alert ? g.color() : K_SUB, alert ? new CharSequence[]{g.l1() + " · " + g.l2(), g.l2(), g.l1(), ""}
				: new CharSequence[]{g.l1(), YoldaDeck.shortNote(c.type()), ""}) : tileSub(ctx, c, lk, 13);
		note.setIncludeFontPadding(false);
		tx.addView(note);
		// iki satıra çıkan uzun ad alçak kartta notu yarım bırakmasın: o zaman not gizlenir
		tx.addOnLayoutChangeListener((v, l, t2, r, b, ol, ot, or, ob) -> {
			int need = tx.getPaddingTop() + tx.getPaddingBottom();
			for (int i = 0; i < tx.getChildCount(); i++) {
				View x = tx.getChildAt(i);
				need += (x instanceof TextView y) && (y.getLayout() != null) ? (y.getLayout().getHeight() + y.getPaddingTop() + y.getPaddingBottom()) : x.getHeight();
			}
			if ((note.getVisibility() == View.VISIBLE) && (need > f.getHeight() - f.getPaddingTop() - f.getPaddingBottom() + 1))
				tx.post(() -> note.setVisibility(View.GONE));
		});
		f.addView(tx, new LinearLayout.LayoutParams(0, -2, 58f));
		View side = new View(ctx); // sahnenin yeri
		me.aap.fermata.ui.view.YoldaLive.Data ld = (YoldaDeck.WEATHER.equals(c.type()) && !YoldaMetal.on(ctx)) ? liveOf(ctx, c.type()) : null;
		if (ld != null) side.setBackground(me.aap.fermata.ui.view.YoldaLive.drawable(ctx, ld, 0xFFFFFFFF, isCar())); // gökyüzünün üstünde günün eğrisi
		View mini = miniMap(ctx, c.type(), 18);
		if (mini != null) f.addView(mini, new LinearLayout.LayoutParams(0, -1, 42f));
		else f.addView(side, new LinearLayout.LayoutParams(0, (ld != null) ? dp(74) : 1, 42f));
		return f;
	}

	/** Tek Cam'ın satırı: solda çizim, ortada ad ve kısa bilgi, sağda ok; kendi kutusu yok. */
	private View oneRow(Context ctx, YoldaDeck.Card c) {
		Look lk = look(c);
		LinearLayout f = hrow(ctx);
		boolean slim = oneBuilt && (panoSize() == 2); // oynatıcı büyük: cam dar, ok yok, yer adın
		f.setPadding(dp(slim ? 12 : 16), 0, dp(slim ? 6 : 10), 0);
		YoldaOne.flat(f, 22);
		f.setClickable(true);
		f.setContentDescription(c.title());
		f.setOnClickListener(v -> {
			YoldaOne.flowFrom((oneRight != null) ? oneRight : v, 0);
			open(c);
		});
		f.setOnLongClickListener(v -> {
			showPhoneCardsEditor(ctx);
			return true;
		});
		pressEffect(f);
		FrameLayout box = new FrameLayout(ctx);
		GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TL_BR, lk.tint() ? new int[]{lk.c1 | 0xFF000000, lk.c2 | 0xFF000000}
				: new int[]{0xFF2A2026, 0xFF120D11}); // marka simgesi kendi renginde, koyu yuvada
		bg.setCornerRadius(dp(14));
		YoldaGlass.paintSoft(box, bg);
		ImageView ic = new ImageView(ctx);
		ic.setImageResource(lk.icon);
		if (lk.tint()) ic.setImageTintList(ColorStateList.valueOf(0xFFFFFFFF));
		box.addView(ic, new FrameLayout.LayoutParams(dp(28), dp(28), Gravity.CENTER));
		artChip(ctx, c, box, ic, 46);
		me.aap.fermata.ui.view.YoldaLive.Data ld = liveOf(ctx, c.type());
		if ((ld != null) && ld.pictures() && (slim || (YoldaStyle.widthDp(ctx) < 760))) ld = null; // dar yerde tek resim (rowPic)
		boolean inChip = slim || (YoldaStyle.widthDp(ctx) < 760); // dar ekranda da yazıya yer kalsın ("Akaryakıt" kesiliyordu)
		if ((ld != null) && inChip) { // dar cam: gösterge simgenin yerinde, yazının yeri daralmaz
			ic.setVisibility(View.GONE);
			box.setBackground(null);
			box.addView(liveView(ctx, ld, lk), new FrameLayout.LayoutParams(-1, ld.round() ? -1 : dp(38), Gravity.CENTER));
		}
		View mini = inChip ? miniMap(ctx, c.type(), 14) : null; // yeri bilinen kart: simgenin yerinde kendi haritası
		if (mini != null) {
			box.removeAllViews();
			box.setBackground(null);
			box.addView(mini, new FrameLayout.LayoutParams(-1, -1));
		}
		View pic = ((mini != null) || ((ld != null) && (inChip || ld.pictures()))) ? null : rowPic(ctx, c.type());
		if (pic != null) { // simge yerine son çalanın kendi resmi
			ic.setVisibility(View.GONE);
			box.setBackground(null);
			box.addView(pic, new FrameLayout.LayoutParams(-1, -1));
		}
		f.addView(box, new LinearLayout.LayoutParams(dp(46), dp(46)));
		LinearLayout tx = new LinearLayout(ctx);
		tx.setOrientation(LinearLayout.VERTICAL);
		tx.setPadding(dp(13), 0, dp(6), 0);
		TextView ti = fitText(ctx, 18, 13, 1, true, K_TEXT, c.title(), YoldaDeck.shortName(c));
		ti.setIncludeFontPadding(false);
		legible(ti);
		ti.setTag("ad");
		ti.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> { // sığmayan ad küçülünce yanındakilerle boyu tutmuyordu
			if ((r - l) != (or - ol)) v.post(this::evenRowNames);
		});
		tx.addView(ti, new LinearLayout.LayoutParams(-1, Math.round(ti.getTextSize() * 1.35f)));
		Glance g = YoldaDeck.RESUME.equals(c.type()) ? wideGlance(ctx, c, lk) : null;
		TextView sub = (g != null) ? fitText(ctx, 13.5f, 11, 1, false, K_SUB, g.big(), g.l1(), "") : tileSub(ctx, c, lk, 13.5f);
		sub.setIncludeFontPadding(false);
		legible(sub);
		sub.setTag("alt");
		tx.addView(sub, new LinearLayout.LayoutParams(-1, Math.round(sub.getTextSize() * 1.45f)));
		f.addView(tx, new LinearLayout.LayoutParams(0, -2, 1f));
		if (slim) return f;
		View side = inChip ? null : miniMap(ctx, c.type(), 14);
		if (side != null) {
			f.addView(side, new LinearLayout.LayoutParams(dp(78), dp(48)));
			return f;
		}
		if ((ld != null) && !inChip) { // sağda ok yerine kartın canlı göstergesi
			f.addView(liveView(ctx, ld, lk), new LinearLayout.LayoutParams(dp(ld.round() ? 46 : 78), dp(ld.round() ? 46 : 38)));
			return f;
		}
		ImageView go = new ImageView(ctx);
		go.setImageResource(R.drawable.yi_chevron);
		go.setImageTintList(ColorStateList.valueOf(0x99FFFFFF));
		f.addView(go, new LinearLayout.LayoutParams(dp(20), dp(20)));
		return f;
	}

	/** Sağ camın satırları: adlar bir boyda, alt yazılar bir boyda. */
	private void evenRowNames() {
		if ((oneRight == null) || !isAdded()) return;
		// uzun bir ad ötekileri okunmaz etmesin: en çok %12 küçülürler, o satır kendi boyunda kalır
		me.aap.fermata.ui.view.YoldaFitText.even(oneRight, "ad", .88f);
		me.aap.fermata.ui.view.YoldaFitText.even(oneRight, "alt", .88f);
	}

	/** Satırın resmi: son şarkının kapağı, son kanalın logosu, ilk podcastin kapağı (yoksa null: kartın simgesi). */
	@Nullable
	private View rowPic(Context ctx, String type) {
		String url = null, id = null;
		try {
			switch (type) {
				case YoldaDeck.MUSIC -> {
					List<YtMusic.Track> l = MusicFragment.recent(ctx);
					if (!l.isEmpty()) url = l.get(0).thumb();
				}
				case YoldaDeck.PODCAST -> {
					List<YoldaPodcast.Show> l = YoldaPodcast.subscriptions(ctx);
					if (!l.isEmpty()) url = l.get(0).art();
				}
				case YoldaDeck.TV, YoldaDeck.RADIO -> {
					YoldaPlayHistory.Entry e = lastOf(ctx, YoldaDeck.TV.equals(type) ? "TV" : "Radyo");
					if ((e != null) && (e.url() == null)) id = e.id();
				}
				case YoldaDeck.YOUTUBE -> {
					List<YtMusic.Track> l = YoutubeHomeFragment.watched(ctx);
					if (!l.isEmpty()) url = l.get(0).thumb();
				}
				default -> {
				}
			}
		} catch (Throwable ignore) { // resim satırı bozmasın
		}
		if (((url == null) || url.isEmpty()) && (id == null)) return null;
		View v = imageTile(ctx, (id == null) ? url : null, id, dp(46), id != null, null, null);
		v.setClickable(false); // dokunuş satırın
		if (YoldaDeck.RADIO.equals(type) && (v instanceof ViewGroup g) && (g.getChildAt(0) instanceof ImageView ph))
			ph.setImageResource(R.drawable.yi_live); // logosu olmayan istasyonda televizyon simgesi duruyordu
		v.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
		return v;
	}

	private View liveView(Context ctx, me.aap.fermata.ui.view.YoldaLive.Data d, Look lk) {
		View v = new View(ctx);
		v.setBackground(me.aap.fermata.ui.view.YoldaLive.drawable(ctx, d, lk.c1, isCar()));
		v.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
		return v;
	}

	private View panoCard(Context ctx, YoldaDeck.Card c) {
		Look lk = look(c);
		YoldaKokpitPalette k = kp();
		LinearLayout f = new LinearLayout(ctx);
		f.setOrientation(LinearLayout.VERTICAL);
		f.setPadding(dp(16), dp(14), dp(16), dp(12));
		GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
				new int[]{k.well(), k.wellEnd()});
		bg.setCornerRadius(dp(YoldaGlass.liquid(ctx) ? 28 : 22));
		bg.setStroke(Math.max(1, dp(1)), k.line());
		YoldaGlass.paint(f, bg);
		f.setClickable(true);
		f.setContentDescription(c.title());
		dressTile(f, c, YoldaGlass.liquid(ctx) ? 28 : 22, 1f);
		boolean metal = pictured(ctx, c);
		f.setOnLongClickListener(v -> {
			showPhoneCardsEditor(ctx);
			return true;
		});
		pressEffect(f);
		// üst satır: simge yuvası, sağda etiket
		LinearLayout head = hrow(ctx);
		head.setGravity(Gravity.TOP);
		int tone = YoldaKokpitPalette.blend(lk.c1 | 0xFF000000, 0xFFFFFFFF, 0.28f); // koyu zeminde okunur açık ton
		FrameLayout box = new FrameLayout(ctx);
		ImageView ic = new ImageView(ctx);
		ic.setImageResource(lk.icon);
		if (lk.tint()) ic.setImageTintList(ColorStateList.valueOf(tone)); // marka simgesi (YouTube) kendi renginde
		box.addView(ic, new FrameLayout.LayoutParams(dp(34), dp(34), Gravity.START | Gravity.CENTER_VERTICAL));
		head.addView(box, new LinearLayout.LayoutParams(dp(42), dp(42)));
		if (metal) box.setVisibility(View.GONE); // yerinde büyük çizim
		String tg = metal ? "" : tagText(lk.tag, c.title());
		if (!tg.isEmpty()) {
			TextView tag = text(ctx, tg, 10, true, YoldaStyle.alpha(K_SUB, 0.85f)); // renk yalnız simge kutusunda: etiketler tek tonda
			if (YoldaDeck.TV.equals(c.type())) tag.setText(liveTag()); // TV: kırmızı noktalı "● CANLI"
			tag.setLetterSpacing(0.1f);
			tag.setSingleLine(true);
			tag.setEllipsize(TextUtils.TruncateAt.END);
			tag.setPadding(dp(6), dp(2), 0, 0);
			head.addView(tag, new LinearLayout.LayoutParams(0, -2, 1f));
			tag.setGravity(Gravity.END);
			hideIfCut(tag); // "CANLI YA…" diye kesik kalmasın
		}
		f.addView(head, new LinearLayout.LayoutParams(-1, -2));
		f.addView(new View(ctx), new LinearLayout.LayoutParams(-1, 0, 1f));
		// ad ve alt yazı her kartta aynı boyda, aynı çizgide: sığmayan ad kısa adıyla, sığmayan bilgi kısa haliyle yazılır
		TextView ti = fitText(ctx, 17, 10.5f, 1, true, K_TEXT, c.title(), YoldaDeck.shortName(c)); // 640×480'de kutu 92 dp
		ti.setIncludeFontPadding(false);
		ti.setGravity(Gravity.CENTER_VERTICAL);
		f.addView(ti, new LinearLayout.LayoutParams(-1, Math.round(ti.getTextSize() * 1.3f)));
		TextView sub = tileSub(ctx, c, lk, 13);
		f.addView(sub, new LinearLayout.LayoutParams(-1, Math.round(sub.getTextSize() * 1.45f)));
		if (gridBuilt) sigCard = f; // son ızgara kartı imzayı taşır
		return f;
	}


	/**
	 * Pano'nun üst kartı (Mola SmartTop'tan uyarlandı): solda büyük tür kutusu, ad ve geri / oynat / ileri;
	 * sağda (dar ekranda altta) son açılan üç içerik, dokununca kaldığı yerden.
	 */
	private View panoTop(Context ctx, MainActivityDelegate a) {
		float wdp = getResources().getDisplayMetrics().widthPixels / getResources().getDisplayMetrics().density;
		boolean wide = wdp > 600;
		LinearLayout card = new LinearLayout(ctx);
		card.setOrientation(wide ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
		card.setPadding(dp(16), dp(16), dp(16), dp(16));
		GradientDrawable glow = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
				new int[]{YoldaStyle.alpha(t.accent | 0xFF000000, 0.28f), 0x00000000});
		glow.setCornerRadius(dp(24));
		card.setBackground(new android.graphics.drawable.LayerDrawable(new android.graphics.drawable.Drawable[]{phoneSurface(ctx, 24), glow}));
		coverOn(card, 24, YoldaCover.ROW);
		LinearLayout left = new LinearLayout(ctx);
		left.setOrientation(LinearLayout.VERTICAL);
		LinearLayout head = hrow(ctx);
		head.setGravity(Gravity.CENTER_VERTICAL);
		head.setClickable(true);
		head.setOnClickListener(v -> YoldaNowPlaying.open(a));
		phNowPlate = new FrameLayout(ctx);
		phNowIcon = new ImageView(ctx);
		phNowIcon.setImageResource(R.drawable.yi_live);
		phNowPlate.addView(phNowIcon, new FrameLayout.LayoutParams(dp(36), dp(36), Gravity.CENTER));
		head.addView(phNowPlate, new LinearLayout.LayoutParams(dp(72), dp(72)));
		LinearLayout nt = new LinearLayout(ctx);
		nt.setOrientation(LinearLayout.VERTICAL);
		nt.setPadding(dp(14), 0, 0, 0);
		phNowTag = text(ctx, "", 12, true, t.accent | 0xFF000000);
		phNowTag.setLetterSpacing(0.1f);
		nt.addView(phNowTag);
		phNowTitle = text(ctx, "Henüz bir şey çalmadı", 20, true, 0xFFFFFFFF);
		phNowTitle.setMaxLines(2);
		phNowTitle.setEllipsize(TextUtils.TruncateAt.END);
		nt.addView(phNowTitle);
		head.addView(nt, new LinearLayout.LayoutParams(0, -2, 1f));
		left.addView(head);
		LinearLayout ctl = hrow(ctx);
		ctl.setPadding(0, dp(12), 0, 0);
		LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(dp(56), dp(56));
		bl.rightMargin = dp(8);
		ctl.addView(roundButton(ctx, R.drawable.yi_prev, "Önceki", v -> a.getMediaSessionCallback().onSkipToPrevious()), bl);
		phPlay = roundButton(ctx, R.drawable.yi_play, "Oynat / duraklat", v -> {
			var cb = a.getMediaSessionCallback();
			if (cb.isPlaying()) cb.onPause();
			else if (!playShownLast(a)) YoldaNowPlaying.togglePlay(a);
			root.postDelayed(this::updatePhoneLive, 300);
		});
		GradientDrawable pb = new GradientDrawable();
		pb.setShape(GradientDrawable.OVAL);
		pb.setColor(YoldaGlass.primary(ctx, t.accent | 0xFF000000));
		YoldaGlass.paint(phPlay, pb);
		phPlay.setImageTintList(ColorStateList.valueOf(YoldaGlass.primaryInk(ctx, 0xFF0B1020)));
		ctl.addView(phPlay, bl);
		ctl.addView(roundButton(ctx, R.drawable.yi_next, "Sonraki", v -> a.getMediaSessionCallback().onSkipToNext()), bl);
		ctl.addView(roundButton(ctx, R.drawable.yi_list, "Şimdi çalıyor", v -> YoldaNowPlaying.open(a)), bl);
		left.addView(ctl);
		card.addView(left, wide ? new LinearLayout.LayoutParams(0, -2, 1.2f) : new LinearLayout.LayoutParams(-1, -2));
		// Son açılanlar
		List<YoldaPlayHistory.Entry> hist = YoldaPlayHistory.all(ctx);
		if (!hist.isEmpty()) {
			LinearLayout rec = new LinearLayout(ctx);
			rec.setOrientation(LinearLayout.VERTICAL);
			if (wide) rec.setPadding(dp(20), 0, 0, 0);
			else rec.setPadding(0, dp(16), 0, 0);
			rec.addView(text(ctx, "Son açılanlar", 14, true, 0xFFFFFFFF));
			long nowMs = System.currentTimeMillis();
			for (int i = 0; i < Math.min(3, hist.size()); i++) {
				YoldaPlayHistory.Entry e = hist.get(i);
				LinearLayout r = hrow(ctx);
				r.setGravity(Gravity.CENTER_VERTICAL);
				r.setClickable(true);
				r.setOnClickListener(v -> resumeEntry(a, e));
				r.setContentDescription("Kaldığı yerden: " + e.name());
				pressEffect(r);
				TextView nm = text(ctx, e.name(), 15, false, 0xFFE5E7EB);
				nm.setSingleLine(true);
				nm.setEllipsize(TextUtils.TruncateAt.END);
				r.addView(nm, new LinearLayout.LayoutParams(0, -2, 1f));
				r.addView(text(ctx, YoldaPlayHistory.ago(e.at(), nowMs), 12, false, 0xFF9CA3AF));
				rec.addView(r, new LinearLayout.LayoutParams(-1, dp(48)));
			}
			card.addView(rec, wide ? new LinearLayout.LayoutParams(0, -2, 1f) : new LinearLayout.LayoutParams(-1, -2));
		}
		return card;
	}

	private View addTile(Context ctx) {
		LinearLayout f = new LinearLayout(ctx);
		f.setOrientation(LinearLayout.VERTICAL);
		f.setGravity(Gravity.CENTER);
		GradientDrawable g = new GradientDrawable();
		g.setCornerRadius(dp(18));
		g.setStroke(Math.max(1, dp(1)), 0x4DFFFFFF, dp(6), dp(5));
		f.setBackground(g);
		f.setClickable(true);
		f.setContentDescription("Kart ekle");
		f.setOnClickListener(v -> showAddMenu());
		ImageView iv = new ImageView(ctx);
		iv.setImageResource(R.drawable.yi_add);
		iv.setImageTintList(ColorStateList.valueOf(0xCCFFFFFF));
		f.addView(iv, new LinearLayout.LayoutParams(dp(26), dp(26)));
		return f;
	}

	/** Telefon görünümü: kartları sırala / kaldır (sürükle, ▲ ▼, ✕). */
	private static final String PREF_PHONE_ORDER = "phone_order", PREF_PHONE_HIDDEN = "phone_hidden";

	/** Telefon görünümünün kartları: araçtaki desteden ayrı sıra ve gizleme (ilk açılışta destenin sırasıyla başlar). */
	private List<YoldaDeck.Card> phoneCards(Context ctx) {
		android.content.SharedPreferences p = prefs(ctx);
		List<String> order = new ArrayList<>();
		String js = p.getString(PREF_PHONE_ORDER, null);
		if (js == null) { // ilk kez: bugünkü sıradan başla, bundan sonra ayrı
			for (YoldaDeck.Card c : deck.cards()) if (!YoldaDeck.ADD.equals(c.type())) order.add(c.key());
			savePhoneOrder(ctx, order, new java.util.HashSet<>());
		} else {
			try {
				org.json.JSONArray a = new org.json.JSONArray(js);
				for (int i = 0; i < a.length(); i++) order.add(a.getString(i));
			} catch (Exception ignore) {
			}
		}
		return YoldaDeck.phoneCards(deck.cards(), order, p.getStringSet(PREF_PHONE_HIDDEN, java.util.Collections.emptySet()));
	}

	private void savePhoneOrder(Context ctx, List<String> order, java.util.Set<String> hidden) {
		org.json.JSONArray a = new org.json.JSONArray();
		for (String k : order) a.put(k);
		prefs(ctx).edit().putString(PREF_PHONE_ORDER, a.toString()).putStringSet(PREF_PHONE_HIDDEN, hidden).apply();
	}

	/** Telefonda gizlenmiş kartlar ("＋ Kart ekle"de geri getirilir). */
	private List<YoldaDeck.Card> phoneHiddenCards(Context ctx) {
		java.util.Set<String> h = prefs(ctx).getStringSet(PREF_PHONE_HIDDEN, java.util.Collections.emptySet());
		List<YoldaDeck.Card> out = new ArrayList<>();
		for (YoldaDeck.Card c : deck.cards()) if (h.contains(c.key())) out.add(c);
		return out;
	}

	private void unhidePhoneCard(Context ctx, YoldaDeck.Card c) {
		java.util.Set<String> h = new java.util.HashSet<>(prefs(ctx).getStringSet(PREF_PHONE_HIDDEN, java.util.Collections.emptySet()));
		h.remove(c.key());
		List<String> order = new ArrayList<>();
		for (YoldaDeck.Card x : phoneCards(ctx)) order.add(x.key());
		order.add(c.key()); // geri gelen sona
		savePhoneOrder(ctx, order, h);
		rebuildPhone();
	}

	/** Telefon görünümü: kartları sırala / kaldır (sürükle, ▲ ▼, ✕); araçtaki desteye dokunmaz. */
	private void showPhoneCardsEditor(Context ctx) {
		List<YoldaDeck.Card> work = new ArrayList<>(phoneCards(ctx));
		orderEditor(ctx, "Kartları düzenle", "Pano, Izgara ve Panel bu sırayı kullanır · Deste ayrı", work,
				YoldaDeck.Card::title, l -> {
					List<String> order = new ArrayList<>();
					for (YoldaDeck.Card c : l) order.add(c.key());
					java.util.Set<String> hidden = new java.util.HashSet<>();
					for (YoldaDeck.Card c : deck.cards()) if (!YoldaDeck.ADD.equals(c.type()) && !order.contains(c.key())) hidden.add(c.key());
					savePhoneOrder(ctx, order, hidden);
					if (root == null) return;
					root.removeCallbacks(phoneLater); // art arda taşırken her adımda değil, durunca bir kez yenilensin
					root.postDelayed(phoneLater, 350);
				}, c -> true);
	}

	/**
	 * Ekran dönünce (uygulama yön değişikliğini kendisi karşılar, yeniden kurulmaz): Pano dikey ↔ yatay düzen
	 * değiştiyse ana ekran yeniden kurulur.
	 */
	@Override
	public void onConfigurationChanged(@NonNull android.content.res.Configuration nc) {
		super.onConfigurationChanged(nc);
		if (root != null) root.post(() -> checkStale("ekran döndü"));
	}

	@Override
	public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
		super.onViewCreated(view, savedInstanceState);
		// Araç ekranı bağlanınca ilk kurulum telefonun ölçüsüyle yapılabiliyor (Pano / Panel yerine dikey düzen
		// geliyordu, görünüm düğmesine basınca düzeliyordu): gerçek ölçü gelince seçilen görünüm doğru mu bak
		view.addOnLayoutChangeListener((v, l, tp, r, b, ol, ot, or, ob) -> {
			if ((r - l != or - ol) || (b - tp != ob - ot)) {
				v.removeCallbacks(sizeCheck);
				v.postDelayed(sizeCheck, 350); // ölçü otursun (geçişte birkaç kez değişir)
			}
		});
	}

	/** Kartların kurulduğu alan ölçüsü (px); 0: henüz ölçülmedi. */
	private int builtW, builtH;

	/**
	 * Alan ölçüsü değişince: görünüm türü / yön değiştiyse yeniden kur; değişmediyse de kartlar eski ölçüde kalmasın
	 * (alan küçülüp büyüyünce kartlar küçük kalıyordu, ekranı yeniden boyutlandırmak gerekiyordu).
	 */
	private final Runnable sizeCheck = () -> {
		View v = getView();
		if ((v == null) || !isAdded()) return;
		int w = v.getWidth(), h = v.getHeight();
		if ((w <= 0) || (h <= 0)) return;
		if (viewStale()) {
			checkStale("ekran ölçüsü " + w + "×" + h);
		} else if ((builtW > 0) && ((Math.abs(w - builtW) > dp(24)) || (Math.abs(h - builtH) > dp(24))) && !isHidden()) {
			YoldaLog.add("Alan ölçüsü değişti (" + builtW + "×" + builtH + " → " + w + "×" + h + "): kartlar yeniden kuruldu");
			builtW = w;
			builtH = h;
			if (phoneBuilt) rebuildPhone();
			else {
				reattach("Kartlar yeniden kurulamadı: ");
			}
			return;
		}
		builtW = w;
		builtH = h;
	};

	/** Kurulu görünüm seçilenle / ekran yönüyle uyuşmuyor mu (Deste ↔ Pano / Izgara / Panel, dikey ↔ yatay). */
	/** Deste sol sütunlu yatay düzende mi kurulmalı: yatay ekran ve yeterince geniş. */
	private boolean deckSideWanted(Context ctx) {
		android.util.DisplayMetrics m = getResources().getDisplayMetrics();
		boolean land = (getResources().getConfiguration().orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE)
				|| (m.widthPixels > m.heightPixels);
		return land && (YoldaStyle.widthDp(ctx) >= 560);
	}

	/** v5 düzenini kurulmadan önce belirle (etkinlikteki sütunla aynı karar) ve kurulduğu hali hatırla. */
	private void syncV5(Context ctx) {
		builtV5 = YoldaStyle.v5(ctx);
		builtRail = builtV5 && getActivityDelegate().isYoldaRailVisible();
	}

	/** Etkinlik v5 düzenini açtı / kapattı: görünüm uymuyorsa yeniden kur. */
	/** Açılış bekçisi: görünüm kurulmuş ama boş mu (ölçüsüz, çocuksuz ya da destede kart yok). */
	public boolean looksEmpty() {
		View v = getView();
		if ((v == null) || (root == null) || isHidden()) return false; // gizli / kurulmamış: başka denetim
		if ((root.getWidth() == 0) || (root.getHeight() == 0) || (root.getChildCount() == 0)) return true;
		return !phoneBuilt && (list != null) && ((list.getAdapter() == null) || (list.getAdapter().getItemCount() == 0)
				|| (list.getChildCount() == 0));
	}

	/** Görünümü baştan kur. */
	public void forceRebuild() {
		reattach("Ana sayfa yeniden kurulamadı: ");
	}

	/** Sayfayı baştan kur; Deste'de kart düzenleniyorsa düzenleme kipi kapanmasın. */
	private void reattach(String fail) {
		boolean was = editing;
		try {
			getParentFragmentManager().beginTransaction().detach(this).commitNow();
			getParentFragmentManager().beginTransaction().attach(this).commitNow();
		} catch (Throwable ex) {
			YoldaLog.add(fail + ex);
		}
		if (was && !phoneBuilt && (root != null)) root.post(() -> {
			if (isAdded() && !phoneBuilt && !editing) setEditing(true);
		});
	}

	public void v5Changed() {
		if (root != null) root.post(() -> checkStale("v5 düzeni " + (v5() ? "açıldı" : "kapandı")));
	}

	/** Bu ekranda v5 düzeni açık mı (sayfa ekrandan ayrıldıysa kurulduğundaki). */
	private boolean v5() {
		Context c = getContext();
		return (c == null) ? builtV5 : YoldaStyle.v5(c);
	}

	/** Kurulduğunda v5 düzeni açık mıydı (açılıp kapanınca yeniden kurulur). */
	private boolean builtV5;
	/** Kurulduğunda v5 sol sütun görünür müydü (saat, hız ve kısayollar orada: üstte ikinci kopyası olmasın). */
	private boolean builtRail;

	boolean viewStale() {
		if ((getContext() == null) || (root == null)) return false;
		if (builtV5 != v5()) return true;
		// sütun sonradan göründü / kalktı (araç ekranı açılırken sayfa sütundan önce kuruluyordu: Pano'da ikinci
		// saat ve hız, Izgara'da kesik kısayollar kalıyordu)
		if (builtRail != (v5() && getActivityDelegate().isYoldaRailVisible())) return true;
		if (phoneMode() != phoneBuilt) return true;
		if (!phoneBuilt) { // Deste: yön değişince sol sütun / üst satır düzeni
			Context c = getContext();
			boolean side = deckSideWanted(c);
			if ((deckSide != null) && ((deckSide.getVisibility() == View.GONE)
					!= (v5() && getActivityDelegate().isYoldaRailVisible()))) return true; // sütun etkinliğe geçti / kalktı
			boolean portrait = getResources().getConfiguration().orientation != android.content.res.Configuration.ORIENTATION_LANDSCAPE;
			boolean narrow = !getActivityDelegate().isCarActivity() && !side && portrait && (YoldaStyle.widthDp(c) < 600);
			return (side != (deckSide != null)) || (narrow != narrowHeader);
		}
		boolean dash = dashMode(), grid = !dash && gridMode();
		boolean wide = wideScreen();
		boolean pw = !grid && !dash && panoMode() && wide;
		if (pw && oneMode() && (carBuilt != me.aap.fermata.ui.view.YoldaCarArt.isOn(requireContext(), me.aap.fermata.ui.view.YoldaCarArt.HOME))) return true;
		return (dash != dashBuilt) || (grid != gridBuilt) || (pw != panoWideBuilt) || ((pw && oneMode()) != oneBuilt) || ((!pw && !grid && !dash && oneMode()) != oneTall) || (dash && (wide != dashInline));
	}

	private void checkStale(String why) {
		if (!isAdded() || isHidden() || !viewStale()) return;
		YoldaLog.add("Görünüm yeniden kuruldu (" + why + ")");
		if ((phoneMode() != phoneBuilt) || !phoneBuilt) {
			reattach("Görünüm değiştirilemedi: "); // görünüm türü (Deste ↔ diğerleri) ya da Destenin yönü değişti
		} else {
			rebuildPhone();
		}
	}

	private void rebuildPhone() {
		if ((root == null) || !isAdded() || !phoneBuilt) return;
		root.removeCallbacks(phoneLater);
		me.aap.fermata.ui.view.YoldaTubeInline.restore(); // eski Pano ile birlikte kopmasın
		Context ctx = requireContext();
		syncV5(ctx);
		// Açık pencere (kart düzenleme, seçici…) yerinde kalır, yalnız altındaki ana ekran yenilenir: düzenlerken her
		// taşımada pencere kapanıyordu (25 Ara)
		View open = ((overlay != null) && (overlay.getParent() == root)) ? overlay : null;
		if (open == null) {
			root.removeAllViews();
			forgetInner();
		} else {
			for (int i = root.getChildCount() - 1; i >= 0; i--) if (root.getChildAt(i) != open) root.removeViewAt(i);
			sizePanel(open);
		}
		YoldaStyle.applyScreenBackground(root, t);
		root.addView(phoneHome(ctx), new FrameLayout.LayoutParams(-1, -1));
		addSignature(ctx); // her görünümde sabit yerinde
		if (open != null) open.bringToFront();
	}

	private final Runnable phoneLater = this::rebuildPhone;

	/** Açık pencerenin boyu ekrana göre (ekran küçülünce / dönünce taşmasın). */
	private void sizePanel(View ov) {
		if (!(ov instanceof ViewGroup g) || (g.getChildCount() == 0)) return;
		View p = g.getChildAt(0);
		int w = Math.min(root.getWidth() - dp(32), dp(560)), h = Math.round(root.getHeight() * 0.86f);
		ViewGroup.LayoutParams lp = p.getLayoutParams();
		if ((w <= 0) || (h <= 0) || ((lp.width == w) && (lp.height == h))) return;
		lp.width = w;
		lp.height = h;
		p.setLayoutParams(lp);
	}

	/** Çalan şarkının kapak adresi (canlı yayın ve videoda yok). */
	@Nullable
	private String songArt(me.aap.fermata.media.service.MediaSessionCallback cb, @Nullable MediaLib.PlayableItem pi, boolean live, boolean vid) {
		if ((pi == null) || live || vid || !(panoWideBuilt || dashBuilt)) return null;
		String u = YoldaNowPlaying.artOf(cb);
		return ((u == null) || u.isEmpty()) ? null : MusicFragment.bigThumb(u);
	}

	/** Liquid Metal: oynatıcı alanında dönen plak (Pano, Panel). */
	@Nullable
	private YoldaRecord phRecord;

	private void addRecord(Context ctx, FrameLayout art) {
		phRecord = null;
		if (!YoldaMetal.on(ctx) || oneBuilt || ((phRoad != null) && panoWideBuilt && !dashBuilt)) return; // yolda plak ufukta doğar
		phRecord = new YoldaRecord(ctx, getActivityDelegate().isCarActivity());
		phRecord.setVisibility(View.GONE);
		FrameLayout.LayoutParams rl = new FrameLayout.LayoutParams(-1, -1);
		if (panoWideBuilt && !dashBuilt) rl.rightMargin = dp(44); // plağın kolu sağ üstteki düğmenin üstüne binmesin
		art.addView(phRecord, rl);
	}

	/** Şarkı ve radyoda plak görünür; videoda ve çalan yokken gizli. */
	private void updateRecord(YoldaRecord rec, boolean any, boolean vid) {
		boolean on = any && !vid && !panoBuiltWithVideo && ((phTubeBox == null) || (phTubeBox.getVisibility() != View.VISIBLE));
		if (on) {
			rec.set(shownArt());
			if (phArtCover != null) phArtCover.setVisibility(View.GONE);
		}
		if (dashBuilt && (phNowPlate != null) && ((phTubeBox == null) || (phTubeBox.getVisibility() != View.VISIBLE)))
			phNowPlate.setVisibility(on ? View.GONE : View.VISIBLE);
		int vis = on ? View.VISIBLE : View.GONE;
		if (rec.getVisibility() != vis) rec.setVisibility(vis);
		// video yüzeyi sayfanın arkasında: buraya konan cam zemin görüntünün önünde beyaz perde oluyordu (metal görünüm)
		if (panoWideBuilt && !dashBuilt && !panoBuiltWithVideo && (phArt != null)) {
			android.graphics.drawable.Drawable want = on ? null : phArtBg;
			if (phArt.getBackground() != want) phArt.setBackground(want);
		}
	}

	/**
	 * Pano oynatıcısı: şarkı ya da radyo varken ad satırı ayrı durur (solda küçük kapak, yanında ad ve sanatçı), düğmeler
	 * ilerlemeyle altta; çalan yokken ve videoda tek satır.
	 */
	private void songRow(boolean song) {
		if ((phSongRow == null) || (phNowRow == null) || (phNowTexts == null) || (phLineSlot == null) || (phNowPlate == null)) return;
		YoldaArt.Art art = !song ? null : shownArt();
		if (phNowThumb != null) {
			if (art != phNowThumbKey) {
				phNowThumbKey = art;
				phNowThumb.setImageBitmap((art == null) ? null : art.bmp());
			}
			phNowThumb.setVisibility((art != null) ? View.VISIBLE : View.GONE);
		}
		if (oneBuilt) {
			oneSong(song, (art == null) ? null : art.bmp());
			return;
		}
		if (song == (phSongRow.getVisibility() == View.VISIBLE)) return;
		if ((phArt != null) && (phArt.getParent() instanceof LinearLayout card)) {
			// alçak telefon ekranı: iki satırdan artan yer ince bir şeritti, imza ve düğmeler içinde kesiliyordu
			boolean low = song && (getResources().getConfiguration().screenHeightDp < 350);
			phArt.setVisibility(low ? View.GONE : View.VISIBLE);
			card.setGravity(low ? Gravity.CENTER_VERTICAL : Gravity.TOP);
		}
		LinearLayout to = song ? phSongRow : phNowRow;
		((ViewGroup) phNowPlate.getParent()).removeView(phNowPlate);
		((ViewGroup) phNowTexts.getParent()).removeView(phNowTexts);
		LinearLayout.LayoutParams pl = new LinearLayout.LayoutParams(dp(song ? 52 : 40), dp(song ? 52 : 40));
		pl.rightMargin = dp(song ? 12 : 10);
		to.addView(phNowPlate, 0, pl);
		to.addView(phNowTexts, 1, new LinearLayout.LayoutParams(0, -2, 1f));
		phSongRow.setVisibility(song ? View.VISIBLE : View.GONE);
		phLineSlot.setVisibility(song ? View.VISIBLE : View.GONE);
		phNowRow.setPadding(0, dp(song ? 4 : 10), 0, 0);
		if (phRoad != null) phRoad.foot(song ? 122 : 76);
	}

	/**
	 * Tek Cam oynatıcısının üç düzeni: çalan yok (tek satır), dar yer (kare kapak, düğmeler altta) ve geniş yer (eriyen
	 * kapak; ad ve düğmeler sağında, ilerleme en altta süreleriyle).
	 */
	private void oneSong(boolean song, @Nullable android.graphics.Bitmap pic) {
		if (!(oneNow instanceof LinearLayout now) || (oneCol == null) || (phLineSlot == null)) return;
		boolean side = song && (now.getWidth() >= dp(ONE_SIDE_DP));
		boolean radio = song && nowRadio && (side || (now.getHeight() >= dp(290))); // dar ama uzun alanda (640×480) da şerit sığar
		if (phMelt != null) {
			phMelt.set((side && !radio) ? pic : null);
			if (!radio) phMelt.radio(0, 0, 0, 0);
		}
		if (phNowThumb != null) { // eriyen kapağın kendisi arkada: burada yalnız dokunulan yer kalır
			boolean clear = side && (pic != null);
			phNowThumb.setImageAlpha(clear ? 0 : 255);
			if (phNowThumb.getForeground() != null) phNowThumb.getForeground().setAlpha(clear ? 0 : 255);
			if (phNowIcon != null) phNowIcon.setAlpha(((pic != null) || radio) ? 0f : 1f);
		}
		if ((song == (phSongRow.getVisibility() == View.VISIBLE)) && (side == oneSide) && (radio == oneRadio)) return;
		oneSide = side;
		oneRadio = radio;
		if (phStrip != null) phStrip.setVisibility(radio ? View.VISIBLE : View.GONE);
		if (!radio && (phStation != null)) {
			((ViewGroup) phStation.getParent()).removeView(phStation);
			phStation = null;
			phStationId = null;
		}
		if (radio) { // düz beyaz logo plakası: simge kutusunun zemini kalkar
			phNowPlate.setBackground(null);
			phNowPlate.setForeground(null);
		}
		phNowTexts.removeView(phNowTag); // radyoda "Canlı yayın" adın üstünde
		phNowTexts.addView(phNowTag, radio ? 0 : phNowTexts.getChildCount());
		if (phArt != null) phArt.setVisibility(song ? View.GONE : View.VISIBLE); // yer büyük kapağın
		for (View v : new View[]{phNowPlate, phNowTexts, phNowRow, oneCol}) if (v.getParent() instanceof ViewGroup g) g.removeView(v);
		LinearLayout.LayoutParams pl = new LinearLayout.LayoutParams(dp(song ? 52 : 40), dp(song ? 52 : 40));
		pl.rightMargin = side ? 0 : dp(song ? 12 : 10);
		(song ? phSongRow : phNowRow).addView(phNowPlate, 0, pl);
		LinearLayout.LayoutParams play = (phPlay.getLayoutParams() instanceof LinearLayout.LayoutParams x) ? x : null;
		int gap = dp(18);
		if (side) {
			oneCol.addView(phNowTexts, new LinearLayout.LayoutParams(-1, -2));
			LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(-1, dp(68));
			cl.topMargin = dp(8);
			oneCol.addView(phNowRow, cl);
			phSongRow.addView(oneCol, 1, new LinearLayout.LayoutParams(0, -1, 1f));
			float room = now.getWidth() * (1 - oneShare(now)) - now.getPaddingRight();
			gap = Math.max(dp(3), Math.min(dp(18), Math.round((room - dp(48 + 66 + 48)) / 2) - dp(4)));
		} else {
			(song ? phSongRow : phNowRow).addView(phNowTexts, 1, new LinearLayout.LayoutParams(0, -2, 1f));
			// radyoda önce düğmeler, en altta istasyonlar
			now.addView(phNowRow, radio ? now.indexOfChild(phLineSlot) : -1, new LinearLayout.LayoutParams(-1, -2));
		}
		if (play != null) {
			play.leftMargin = play.rightMargin = gap;
			phPlay.setLayoutParams(play);
		}
		phNowRow.setGravity(side ? (Gravity.START | Gravity.CENTER_VERTICAL) : Gravity.CENTER);
		phSongRow.setVisibility(song ? View.VISIBLE : View.GONE);
		phLineSlot.setVisibility(song ? View.VISIBLE : View.GONE);
		LinearLayout.LayoutParams sl = (LinearLayout.LayoutParams) phLineSlot.getLayoutParams();
		sl.height = radio ? stripH(now.getHeight()) : dp(side ? 64 : 46);
		sl.topMargin = radio ? dp(side ? 0 : 6) : side ? 0 : -dp(12);
		sl.bottomMargin = (side || radio) ? 0 : -dp(23);
		phLineSlot.setLayoutParams(sl);
		if (phProgress != null) {
			phProgress.setTimes(side);
			phProgress.setLine(side ? .36f : .5f, dp(side ? 16 : 2), dp(4));
		}
		// kapağın yanında yer dar, altı boş: uzun ad "Never Gonna" diye bitmesin, ikinci satıra iner
		if (phNowTitle instanceof me.aap.fermata.ui.view.YoldaSongTitle t) t.fit(song ? 25 : 20, (song && !side) ? 2 : 1);
		else phNowTitle.setTextSize(song ? 25 : 20);
		phNowTag.setTextSize(song ? 17 : 14);
		phNowTexts.setPadding(dp((song && !side) ? 6 : 0), dp(6), 0, dp(6));
		root.post(this::sizeOneCover);
		root.post(this::alignOne);
	}

	/** Tek Cam'ın tek vurgu tonu (ilerleme, istasyon şeridi). */
	private static int oneTone(Context ctx) {
		return YoldaMetal.on(ctx) ? YoldaMetal.tone(ctx).hi() : YoldaKokpitPalette.blend(YoldaStyle.signal(ctx) | 0xFF000000, 0xFFFFFFFF, .45f);
	}

	/** Radyo (çalan ya da son dinlenen) oynatıcıda: kapak yerinde yayın halkalarıyla logo, ilerlemenin yerinde istasyonlar. */
	private boolean nowRadio, oneRadio;
	@Nullable
	private me.aap.fermata.ui.view.YoldaStationStrip phStrip;
	@Nullable
	private View phStation;
	@Nullable
	private String phStationId;

	/** Şeritteki istasyonlar ve büyük logo; {@code id} çalanın (yoksa son dinlenenin) kimliği. */
	private void showStations(MainActivityDelegate a, @Nullable MediaLib.PlayableItem pi) {
		if (!oneRadio || (phStrip == null)) return;
		MediaLib.PlayableItem cur = shownStation(a, pi);
		List<MediaLib.PlayableItem> l = YoldaStations.ring(a.getContext(), a.getLib(), cur);
		String id = (cur != null) ? cur.getId() : null;
		phStrip.show(l, id);
		if ((phStation == null) && (phNowIcon != null)) phNowIcon.setAlpha(1f); // istasyon listede bulunamazsa simge durur
		if ((id == null) || id.equals(phStationId) || (phNowPlate == null)) return;
		FrameLayout plate = phNowPlate;
		for (MediaLib.PlayableItem p : l) {
			if (!p.getId().equals(id)) continue;
			phStationId = id;
			if (phStation != null) plate.removeView(phStation);
			phStation = new me.aap.fermata.ui.view.YoldaStationStrip.Badge(a.getContext(), p);
			plate.addView(phStation, new FrameLayout.LayoutParams(dp(72), dp(72), Gravity.CENTER));
			if (phNowIcon != null) phNowIcon.setAlpha(0f);
			sizeOneCover();
			return;
		}
	}

	private int stripH(int nowH) {
		return Math.max(dp(66), Math.min(dp(96), nowH - dp(152)));
	}

	/** Oynatıcıda görünen istasyon: çalan, yoksa son dinlenen. */
	@Nullable
	private MediaLib.PlayableItem shownStation(MainActivityDelegate a, @Nullable MediaLib.PlayableItem pi) {
		MediaLib.PlayableItem cur = pi;
		YoldaPlayHistory.Entry e = restNow;
		if ((cur == null) && (e != null)) { // duran radyo: listedekiyse kendisi, internetten açıldıysa adresiyle
			if (e.url() != null) cur = YoldaStreamItem.create(a.getLib(), e.url(), e.name(), null, null);
			else {
				cur = findChannel(radioChannels, e);
				if (cur == null) cur = findChannel(YoldaStations.ring(a.getContext(), a.getLib(), null), e);
			}
		}
		return cur;
	}

	/** Geniş düzende kapağın oynatıcıdaki payı; dar araç ekranında düğmelere yer kalsın diye biraz az. */
	private float oneShare(View now) {
		return (now.getWidth() < dp(385)) ? .455f : .49f;
	}

	/** Tek Cam: kapak satırın boyunda bir kare (en çok enin %46'sı); simge de onunla büyür. */
	private void sizeOneCover() {
		if (!oneBuilt || (phSongRow == null) || (phNowPlate == null) || (phNowPlate.getParent() != phSongRow)) return;
		if (oneSide && (oneNow != null)) { // eriyen kapağın net yarısı: ad bunun bittiği yerde başlar
			boolean pic = oneRadio || ((phNowThumb != null) && (phNowThumb.getVisibility() == View.VISIBLE));
			int w = Math.round(oneNow.getWidth() * oneShare(oneNow)), box = Math.min(phSongRow.getHeight(), w - dp(16));
			LinearLayout.LayoutParams l = (LinearLayout.LayoutParams) phNowPlate.getLayoutParams();
			int pw = pic ? w : box, ph = pic ? -1 : box, m = pic ? 0 : (w - box);
			if (oneRadio) {
				int sh = stripH(oneNow.getHeight());
				if (phLineSlot.getLayoutParams().height != sh) {
					phLineSlot.getLayoutParams().height = sh;
					phLineSlot.requestLayout();
				}
				int rh = phSongRow.getHeight(), s = Math.max(dp(56), Math.min(dp(124), Math.round(Math.min(rh * .56f, w * .52f))));
				if (phStation != null) {
					ViewGroup.LayoutParams sl = phStation.getLayoutParams();
					if (sl.width != s) {
						sl.width = sl.height = s;
						phStation.setLayoutParams(sl);
					}
				}
				if ((phMelt != null) && (rh > 0)) phMelt.radio(oneTone(oneNow.getContext()), w / 2f, rh / 2f, rh);
			}
			if ((box < dp(48)) || ((l.width == pw) && (l.height == ph) && (l.rightMargin == m))) return;
			l.width = pw;
			l.height = ph;
			l.rightMargin = m;
			l.gravity = Gravity.TOP;
			phNowPlate.setLayoutParams(l);
			if (phNowIcon != null) {
				ViewGroup.LayoutParams il = phNowIcon.getLayoutParams();
				il.width = il.height = Math.round(box * .42f);
				phNowIcon.setLayoutParams(il);
			}
			return;
		}
		int s = Math.min(phSongRow.getHeight(), Math.round(phSongRow.getWidth() * .46f));
		if (s < dp(48)) return;
		if (oneRadio && (phStation != null) && (phStation.getLayoutParams().width != s)) {
			phStation.getLayoutParams().width = phStation.getLayoutParams().height = s;
			phStation.requestLayout();
		}
		LinearLayout.LayoutParams l = (LinearLayout.LayoutParams) phNowPlate.getLayoutParams();
		// satırdan az kısaysa üstü yan camlarla aynı çizgide; çok kısaysa (uzun ekran) ortada
		int g = (s > phSongRow.getHeight() * .8f) ? Gravity.TOP : Gravity.CENTER_VERTICAL;
		if ((l.width == s) && (l.gravity == g)) return;
		l.width = l.height = s;
		l.gravity = g;
		phNowPlate.setLayoutParams(l);
		if (phNowIcon != null) {
			ViewGroup.LayoutParams il = phNowIcon.getLayoutParams();
			il.width = il.height = Math.round(s * .42f);
			phNowIcon.setLayoutParams(il);
		}
	}

	private void updatePhoneLive() {
		Context ctx = getContext();
		if ((ctx == null) || (phClock == null)) return;
		boolean inl = (panoWideBuilt || dashInline) && !userFullVideo(); // büyütülmüş videoya dokunma
		if (inl && !panoBuiltWithVideo) fixBodyMode(); // video çalıyor ama kartta değilse yerleştir
		if (inl && (inlineVideoShown() != panoBuiltWithVideo) && (root != null)) { // video küçük pencere açıldı / kapandı
			root.post(this::rebuildPhone);
			return;
		}
		java.util.Date d = new java.util.Date();
		phClock.setText(new java.text.SimpleDateFormat("HH:mm", new java.util.Locale("tr")).format(d));
		if (phDate != null) { // dar telefonda saat ve hava yanında "Pazartesi,…" diye kesiliyordu: kısa biçim
			// yatay kısa panoda uzun biçim "Çarşam…", kısa biçim "Per 17…" diye kesiliyordu: kesilince eldeki ene sığan
			// en uzun biçime hemen geçilir (saat güncellemesi beklenmez); başlık yeniden kurulunca sıfırlanır
			if (phDate != phDateShort) {
				TextView pd = phDateShort = phDate;
				phDateLevel = (YoldaStyle.widthDp(pd.getContext()) < 360) ? 1 : 0;
				pd.addOnLayoutChangeListener((v, l, t0, r, b, ol, ot, or, ob) -> {
					android.text.Layout lay = pd.getLayout();
					if ((pd != phDate) || (lay == null) || (lay.getLineCount() == 0) || (lay.getEllipsisCount(0) <= 0)) return;
					int room = pd.getWidth() - pd.getPaddingLeft() - pd.getPaddingRight(), lv = phDateLevel;
					java.util.Date now = new java.util.Date();
					do lv++;
					while ((lv < DATE_FMTS.length) && (pd.getPaint().measureText(dateText(lv, now)) > room));
					phDateLevel = lv;
					pd.post(() -> {
						if (pd == phDate) pd.setText(dateText(phDateLevel, new java.util.Date()));
					});
				});
			}
			phDate.setText(dateText(phDateLevel, d));
		}
		MainActivityDelegate a = getActivityDelegate();
		YoldaArt.refresh(a);
		applyLight();
		var cb = a.getMediaSessionCallback();
		String title = YoldaNowPlaying.titleOf(cb);
		MediaLib.PlayableItem pi = a.getCurrentPlayable();
		if ((title == null) && (pi != null)) title = pi.getName();
		// kapatılan yayının adı oturumda kalıyordu: ortada o, yanındaki kartta daha yeni dinlenen yazıyordu
		if ((title != null) && (pi == null) && YoldaNowPlaying.isLeftover(cb) && (resumeTarget(ctx) != null)) title = null;
		// çalan yok: kartta son dinlenen, kapağıyla durur; ▶ onu sürdürür
		restNow = ((title == null) && (pi == null) && (songForTest == null)) ? resumeTarget(ctx) : null;
		if (restNow != null) title = restNow.name();
		boolean music = YoldaNowPlaying.isMusic(cb); // YouTube sayfasında çalan şarkı: video penceresi değil, küçük kapak ve ad
		// şarkının sayfası tam ekran kipini açık bırakabiliyor: ‹, HD ve ✕ ana sayfanın üstüne binmesin
		if (music && a.isVideoMode() && isResumed() && !isHidden() && (a.getBody() != null) && a.getBody().isFrameMode()) a.setVideoMode(false, null);
		restCover(a, title, pi, music);
		String[] fake = songForTest;
		if (fake != null) title = fake[0];
		if ((restNow == null) && (pi != null) && pi.isStream()) title = YoldaStations.noNumber(title, pi.getName());
		title = YoldaPlayHistory.cleanTitle(title); // "x36xhzz.m3u8" → "x36xhzz", adres → okunur ad
		boolean playing = cb.isPlaying();
		liveTick(ctx);
		nowType(pi, playing, songArt(cb, pi, (pi != null) && pi.isStream(), (pi != null) && pi.isVideo() && !music) != null || music);
		if (phNow != null) phNow.setVisibility((title == null) ? View.GONE : View.VISIBLE);
		if (phNowTitle != null) phNowTitle.setText((title != null) ? title : panoWideBuilt ? nothingText()
				: (phNow == null) ? "Henüz bir şey çalmadı" : "");
		MediaLib.PlayableItem src = (pi != null) ? pi : lastItem;
		boolean live = (restNow != null) ? restNow.isLive() : (src != null) && src.isStream();
		boolean vid = (restNow != null) ? restNow.isVideo() : (src != null) && src.isVideo() && !music;
		boolean ownFile = (restNow == null) && (src instanceof YoldaStreamItem sf) && sf.isFile(); // telefondaki video, podcast
		nowRadio = live && !vid && (title != null) && (songForTest == null);
		if (phArtCover != null) { // Pano: kartta oynatılamayan videonun (YouTube) kapağı
			boolean show = (panoWideBuilt || dashBuilt) && !panoBuiltWithVideo && vid && (pi != null) && !live;
			var eng0 = cb.getEngine();
			boolean tube = show && (eng0 != null) && eng0.getClass().getName().contains("Youtube") && isResumed() && !isHidden();
			boolean firstMove = tube && (phTubeBox != null) && (phTubeBox.getChildCount() <= 1);
			if (tube && (phTubeBox != null) && me.aap.fermata.ui.view.YoldaTubeInline.show(phTubeBox)) { // gerçek görüntü
				// bekleme saati açıksa gövde gizli: sayfa orada durmasın (araç günlüğü 20 Ara)
				me.aap.fermata.ui.view.YoldaIdleClock.pageMoved(a.findViewById(R.id.main_activity));
				// ekran yeniden kurulurken şarkının sayfası tam ekran kipini açık bırakabiliyor: ‹, HD ve ✕ ana sayfanın üstüne biniyordu
				if (a.isVideoMode()) a.setVideoMode(false, null);
				// taşınırken duran videoyu motorun kendisi sürdürür (YoutubeMediaEngine.moving): buradan yeniden başlatmak,
				// kullanıcının az önce durdurduğu videoyu da oynatıyordu (emülatör testi 28 Ara)
				if (firstMove) YoldaLog.add("YouTube küçük ekrana taşındı, çalıyor: " + playing);
				if (phTubeBox.getVisibility() != View.VISIBLE) phTubeBox.setVisibility(View.VISIBLE);
				phArtCover.setVisibility(View.GONE);
				if (!panoWideBuilt && (phPlay != null)) phPlay.setVisibility(View.INVISIBLE);
				if (!panoWideBuilt && (phNowPlate != null)) phNowPlate.setVisibility(View.GONE);
				phArtCoverKey = pi.getId();
			} else if (!show && (songArt(cb, pi, live, vid) != null) && !panoBuiltWithVideo) { // şarkı: büyük kapak
				String u = songArt(cb, pi, live, vid);
				if ((phTubeBox != null) && (phTubeBox.getVisibility() != View.GONE)) {
					me.aap.fermata.ui.view.YoldaTubeInline.restore();
					phTubeBox.setVisibility(View.GONE);
					if (phPlay != null) phPlay.setVisibility(View.VISIBLE);
				}
				if (!u.equals(phArtCoverKey)) {
					phArtCoverKey = u;
					phArtCover.setImageDrawable(null);
					phArtCover.setAlpha(1f);
					loadUrl(phArtCover, null, u);
				}
				phArtCover.setVisibility(View.VISIBLE);
			} else if (!show) {
				if ((phTubeBox != null) && (phTubeBox.getVisibility() != View.GONE)) {
					me.aap.fermata.ui.view.YoldaTubeInline.restore();
					phTubeBox.setVisibility(View.GONE);
					if (phPlay != null) phPlay.setVisibility(View.VISIBLE);
				}
				if (phArtCover.getVisibility() != View.GONE) phArtCover.setVisibility(View.GONE);
				phArtCoverKey = null;
			} else if (!pi.getId().equals(phArtCoverKey)) {
				phArtCoverKey = pi.getId();
				phArtCover.setImageDrawable(null);
				phArtCover.setVisibility(View.VISIBLE);
				phArtCover.setAlpha(0.85f);
				loadItemIcon(phArtCover, null, pi);
			}
		}
		if (phRoad != null) phRoad.refresh();
		if (phRecord != null) updateRecord(phRecord, (title != null) || (YoldaArt.current() != null), vid);
		else if (panoWideBuilt && !gridBuilt && !panoBuiltWithVideo && (phArt != null)) { // kapak bütün kartta: içerideki kutu kalkar
			boolean full = (YoldaArt.current() != null);
			boolean song = (songArt(cb, pi, live, vid) != null);
			if (full && song && (phArtCover != null)) phArtCover.setVisibility(View.GONE);
			android.graphics.drawable.Drawable want = (full && song) ? null : phArtBg;
			if (phArt.getBackground() != want) phArt.setBackground(want);
		}
		if (panoWideBuilt && (phNowTag != null)) { // yatay Pano oynatıcısı: sade durum satırı
			boolean any = title != null;
			boolean tubeOn = (phTubeBox != null) && (phTubeBox.getVisibility() == View.VISIBLE);
			if (!tubeOn) tubeOver(false, playing); // önce satır yerine dönsün
			songRow(any && !vid && !tubeOn && !gridBuilt && !panoBuiltWithVideo);
			if (tubeOn) tubeOver(true, playing);
			showStations(a, (restNow != null) ? null : src);
			String by = (fake != null) ? fake[1] : (any && !vid && !live) ? YoldaNowPlaying.subOf(cb) : null; // sanatçı
			YtMusic.Track rest = restTrack(ctx);
			phNowTag.setText(!any ? pickText() : (rest != null) && (rest.artist() != null) && !rest.artist().isEmpty() ? rest.artist()
					: (restNow != null) ? (restNow.kind() + " · " + YoldaPlayHistory.ago(restNow.at(), System.currentTimeMillis()))
					: (live && oneRadio) ? liveDot(playing) : live ? ((vid ? "TV" : "Radyo") + " · canlı yayın") : ((by != null) && !by.isEmpty()) ? by : playing ? "Şimdi çalıyor" : "Kaldığın yer");
			phNowTag.setTextColor(0xFFC5CBD8);
			long vd = (vid && any && !live && (restNow == null)) ? YoldaNowPlaying.durationOf(pi) : 0;
			if (phVideoLine != null) { // videonun neresinde: çizgi ve "0:42 / 3:15"
				phVideoLine.setVisibility((vd > 0) ? View.VISIBLE : View.GONE);
				phVideoLine.setSeekable(vd > 0);
				if (vd > 0) phVideoLine.setProgress(Math.max(0f, Math.min(1f, YoldaNowPlaying.positionOf(cb) / (float) vd)));
			}
			if (vd > 0) phNowTag.setText(YoldaMedia.dur(Math.max(0, Math.min(vd, YoldaNowPlaying.positionOf(cb)))) + " / " + YoldaMedia.dur(vd));
			int cv = any ? View.VISIBLE : View.GONE;
			// canlı yayında önceki / sonraki yer tutmaz (ada yer kalsın): görünmez ama yer tutan iki düğme dar alanda
			// kanal adını "TRT…" diye kesiyordu
			// radyoda düğmeler kendi satırında, geniş videoda ad yine sığar: orada görünürler (kullanıcı 28 Ara)
			boolean fits = !vid || ((phArt != null) && (phArt.getWidth() >= dp(320)));
			boolean restSkips = (rest != null) || nowRadio;
			int skip = ((live && !fits) || ((restNow != null) && !restSkips)) ? View.GONE : cv; // duran şarkıda da dururlar: orta kısım çalarkenki gibi kalır
			if (phPrev != null) phPrev.setVisibility(skip);
			if (phNext != null) phNext.setVisibility(skip);
			if (phNowPlate != null) phNowPlate.setVisibility((panoBuiltWithVideo || tubeOn) ? View.GONE : cv);
			if (phLiveBadge != null) phLiveBadge.setVisibility((panoBuiltWithVideo && live && playing) ? View.VISIBLE : View.GONE);
			updateQuickStart();
		} else if ((phNowTag != null) && (title == null) && (phNow == null)) { // Pano, boş: ne yapılacağını söyle
			phNowTag.setText(panoWideBuilt ? "Sağdan bir kaynak seç" : "KAYNAK SEÇ"); // uzun etiket iki satıra bölünüp başlığı sıkıştırıyordu
			phNowTag.setTextColor(t.accent | 0xFF000000);
		} else if (phNowTag != null) {
			phNowTag.setText((playing && live) ? ("● CANLI · " + (vid ? "TV" : "RADYO")) : playing ? "ŞİMDİ ÇALIYOR" : "KALDIĞIN YER");
			phNowTag.setTextColor((playing && live) ? 0xFFFF8A8A : (t.accent | 0xFF000000));
		}
		if (dashBuilt && (phNowPlate != null) && (phNowIcon != null)) { // Kokpit: koyu kuyu, altın simge
			phNowIcon.setImageResource(live ? (vid ? R.drawable.yi_tv : R.drawable.yi_live)
					: (vid ? (ownFile ? R.drawable.yi_movie : R.drawable.yi_youtube) : R.drawable.yi_music));
			phNowIcon.setImageTintList(ColorStateList.valueOf(kokpitAccent()));
			if (phNowPlate.getBackground() == null) {
				GradientDrawable kg = new GradientDrawable();
				kg.setCornerRadius(dp(16));
				kg.setColor(kp().well());
				YoldaGlass.paintSoft(phNowPlate, kg);
			}
			if (dashRoad != null) { // yolun üstünde simge kutusu durmaz
				phNowPlate.setVisibility(View.GONE);
				dashRoad.refresh();
			}
		} else if ((phNowPlate != null) && (phNowIcon != null)) {
			int pc = YoldaMetal.on(ctx) ? YoldaMetal.tone(ctx).lo() : live ? (vid ? 0xFF3B82F6 : 0xFFF59E0B) : (vid ? 0xFFEF4444 : 0xFFA855F7);
			phNowIcon.setImageResource(live ? (vid ? R.drawable.yi_tv : R.drawable.yi_live)
					: (vid ? (ownFile ? R.drawable.yi_movie : R.drawable.yi_youtube) : R.drawable.yi_music));
			GradientDrawable pg = new GradientDrawable();
			pg.setCornerRadius(dp(14));
			if (panoWideBuilt || gridBuilt) { // Pano kartlarıyla aynı dil: hafif renkli yuva, açık ton simge
				phNowIcon.setImageTintList(ColorStateList.valueOf(YoldaKokpitPalette.blend(pc, 0xFFFFFFFF, 0.28f)));
				pg.setColor(YoldaStyle.alpha(pc, 0.18f));
				pg.setStroke(Math.max(1, dp(1)), YoldaStyle.alpha(pc, 0.38f));
			} else {
				phNowIcon.setImageTintList(ColorStateList.valueOf((live && !vid) ? 0xFF1A1206 : 0xFFFFFFFF));
				pg.setColor(pc);
			}
			if (oneBuilt && (oneRadio || ((phNowThumb != null) && (phNowThumb.getVisibility() == View.VISIBLE)))) { // kapağın köşelerinden kutusu taşıyordu
				phNowPlate.setBackground(null);
				phNowPlate.setForeground(null);
			} else YoldaGlass.paintSoft(phNowPlate, pg);
		}
		if (phPlay != null) phPlay.setImageResource(playing ? R.drawable.yi_pause : R.drawable.yi_play);
		if (phProgress != null) { // Panel: ilerleme (canlıda / süre bilinmiyorsa boş)
			YtMusic.Track rest = restTrack(ctx); // duran şarkı: çizgi baştan, dokununca çalmaya başlar
			long dur = (fake != null) ? 213_000 : live ? 0 : (rest != null) ? Math.max(rest.durationSec() * 1000, 1) : YoldaNowPlaying.durationOf(pi);
			float f = (fake != null) ? .4f : ((dur > 0) && (rest == null)) ? Math.max(0f, Math.min(1f, YoldaNowPlaying.positionOf(cb) / (float) dur)) : 0f;
			phProgress.setSeekable(dur > 0);
			phProgress.setProgress(f);
			if (!dashBuilt) phProgress.setVisibility((dur > 0) ? View.VISIBLE : View.GONE);
		}
		feedGauges();
		if (phLimitSign != null) phLimitSign.setText((YoldaRadar.limit > 0) ? String.valueOf(YoldaRadar.limit) : "—");
		if (phLimit != null) phLimit.setText((YoldaRadar.limit > 0) ? ("km/s" + (YoldaRadar.limitEstimated ? " ~" : ""))
				: (YoldaRadar.isEnabled(ctx) ? "Yok" : "Kapalı")); // sayı levhada; dar kutuda kısa yazı
		if (phRadar != null) {
			YoldaRadarCore.Ahead ah = YoldaRadar.ahead;
			phRadar.setText((ah != null) ? RadarFragment.meters(ah.meters()) : (YoldaRadar.isEnabled(ctx) ? "Yok" : "Kapalı"));
		}
		if ((panoWideBuilt || gridBuilt || dashBuilt) && (phLimit != null) && (phRadar != null)) { // dar başlıkta "Yok / Yok" yer kaplamasın
			boolean lim = YoldaRadar.limit > 0;
			boolean rad = YoldaRadar.ahead != null;
			// levha hep görünür (sabit yer); yanında anlık hız, altında önde radar ya da sınır durumu
			phRadar.setText(speedText(YoldaRadar.hasFix() && (YoldaRadar.speed >= 0) ? String.valueOf(YoldaRadar.speed) : "—"));
			YoldaRadarCore.Ahead ah2 = YoldaRadar.ahead;
			phLimit.setTextColor(rad ? 0xFFFDBA74 : 0xFFC5CBD8);
			phLimit.setText(!YoldaRadar.isEnabled(ctx) ? "Radar kapalı" : (ah2 != null) ? ("Radar " + RadarFragment.meters(ah2.meters()))
					: lim ? ("Sınır " + YoldaRadar.limit + (YoldaRadar.limitEstimated ? " ~" : "")) : "Sınır bilinmiyor");
			boolean over = lim && (YoldaRadar.speed > YoldaRadar.limit);
			phRadar.setTextColor(over ? 0xFFFF6B6B : 0xFFFFFFFF); // sınır aşılınca kırmızı
		}
		if (!panoWideBuilt && !gridBuilt && !dashBuilt && (phLimit != null)) // dikey: levha sınırı, kutu anlık hızı gösterir
			phLimit.setText(!YoldaRadar.isEnabled(ctx) ? "Kapalı"
					: (YoldaRadar.hasFix() && (YoldaRadar.speed >= 0)) ? (YoldaRadar.speed + " km/s") : "— km/s");
		if (phPark != null) {
			double[] pk = YoldaRadar.park(ctx);
			if (phPark.getParent() instanceof View pb) pb.setVisibility((pk == null) ? View.GONE : View.VISIBLE); // kayıt yokken boş "Kayıt yok" kutusu yok
			phPark.setText((pk == null) ? "Kayıt yok" : Double.isNaN(YoldaRadar.lat) ? "Kayıtlı"
					: YoldaDriveCore.distText(YoldaRadarCore.dist(YoldaRadar.lat, YoldaRadar.lon, pk[0], pk[1])));
		}
		fillStage();
	}

	/** Sesle: sonraki (1) / önceki (-1) karta geç. @return yeni kartın başlığı; uçtaysa null. */
	@Nullable
	public String stepCard(int dir) {
		if ((deck == null) || (list == null)) return null;
		int i = centerPosition() + dir;
		if ((i < 0) || (i >= deck.size())) return null;
		glideTo(i);
		return deck.get(i).title();
	}

	/** Sesle: karta geç ve aç ("radyo kartını aç"). @return kartın başlığı; bulunamadıysa null. */
	@Nullable
	public String openCardByName(String spoken) {
		if ((deck == null) || (list == null)) return null;
		int i = deck.find(spoken);
		if (i < 0) return null;
		YoldaDeck.Card c = deck.get(i);
		glideTo(i);
		list.postDelayed(() -> {
			if (isAdded()) open(c);
		}, 450);
		return c.title();
	}

	/** Aracın tuşlarıyla: ortadaki kartı aç. */
	public void openCenterCard() {
		if ((deck == null) || (list == null)) return;
		int i = centerPosition();
		if ((i >= 0) && (i < deck.size())) open(deck.get(i));
	}

	/** Sesle: "kartları düzenle". */
	public void startEditing() {
		if (!editing) setEditing(true);
	}

	/** Düzenle kipinden çık (testler). */
	public void stopEditing() {
		if (editing) setEditing(false);
	}

	/** Sesle: söylenen adı taşıyan karta kayarak geç. @return kartın başlığı; bulunamadıysa null. */
	@Nullable
	public String goToCard(String spoken) {
		if ((deck == null) || (list == null)) return null;
		int i = deck.find(spoken);
		if (i < 0) return null;
		glideTo(i);
		return deck.get(i).title();
	}

	/**
	 * Sesle / Gemini ile kart gizle: telefon görünümünde yalnız telefondan gizler (araç destesi değişmez), araçta
	 * desteden kaldırır (sabit kart sonra geri getirilebilir). @return kartın adı, bulunamazsa ya da kaldırılamazsa null.
	 */
	@Nullable
	public String hideCardByName(String spoken) {
		Context ctx = getContext();
		if ((deck == null) || (ctx == null)) return null;
		int i = deck.find(spoken);
		if (i < 0) return null;
		YoldaDeck.Card c = deck.get(i);
		if (YoldaDeck.ADD.equals(c.type())) return null;
		if (phoneMode()) {
			java.util.Set<String> h = new java.util.HashSet<>(prefs(ctx).getStringSet(PREF_PHONE_HIDDEN, java.util.Collections.emptySet()));
			h.add(c.key());
			List<String> order = new ArrayList<>();
			for (YoldaDeck.Card x : phoneCards(ctx)) if (!x.key().equals(c.key())) order.add(x.key());
			savePhoneOrder(ctx, order, h);
			rebuildPhone();
			return c.title();
		}
		if (!deck.remove(i)) return null;
		if (!c.isBuiltIn()) stashRemoved(c);
		afterChange(Math.max(0, i - 1));
		updateRestoreBtn();
		return c.title();
	}

	/** Gizlenen / kaldırılan kartı geri getir. @return kartın adı, bulunamazsa null. */
	@Nullable
	public String showCardByName(String spoken) {
		Context ctx = getContext();
		if ((deck == null) || (ctx == null)) return null;
		if (phoneMode()) {
			for (YoldaDeck.Card hc : phoneHiddenCards(ctx)) {
				if (deck.find(spoken) == deck.cards().indexOf(hc)) { // söylenen ad bu gizli karta uyuyor
					unhidePhoneCard(ctx, hc);
					return hc.title();
				}
			}
		}
		String type = YoldaDeck.builtInOfSpoken(spoken);
		if (type == null) return null;
		int at = deck.indexOf(type);
		if (at >= 0) { // zaten destede: telefonda gizliyse yukarıda açıldı; değilse oraya git
			goToCard(spoken);
			return deck.get(at).title();
		}
		at = deck.restore(type);
		afterChange(at);
		updateRestoreBtn();
		return deck.get(at).title();
	}

	/** Kartı taşı: where = first / last / before / after (other: yanına konacak kartın adı). @return yeni sıra açıklaması ya da null. */
	@Nullable
	public String moveCardByName(String spoken, String where, @Nullable String other) {
		Context ctx = getContext();
		if ((deck == null) || (ctx == null)) return null;
		int i = deck.find(spoken);
		if ((i < 0) || YoldaDeck.ADD.equals(deck.get(i).type())) return null;
		int o = (other != null) ? deck.find(other) : -1;
		if ((other != null) && (o < 0)) return null;
		YoldaDeck.Card c = deck.get(i);
		if (phoneMode()) {
			List<String> order = new ArrayList<>();
			for (YoldaDeck.Card x : phoneCards(ctx)) order.add(x.key());
			int from = order.indexOf(c.key());
			if (from < 0) return null;
			int oi = (o >= 0) ? order.indexOf(deck.get(o).key()) : -1;
			int to = YoldaDeck.targetIndex(from, where, oi, order.size());
			order.add(to, order.remove(from));
			savePhoneOrder(ctx, order, new java.util.HashSet<>(prefs(ctx).getStringSet(PREF_PHONE_HIDDEN, java.util.Collections.emptySet())));
			rebuildPhone();
			return c.title();
		}
		int movable = deck.size() - ((deck.indexOf(YoldaDeck.ADD) >= 0) ? 1 : 0);
		int to = YoldaDeck.targetIndex(i, where, o, movable);
		int p = i;
		while (p != to) {
			int np = deck.move(p, (to > p) ? 1 : -1);
			if (np == p) break;
			p = np;
		}
		afterChange(p);
		return c.title();
	}

	/** Kartın içi (liste, seçici, düzenleyici) açık mı: sütunda Geri / Ana sayfa görünsün (çıkış her zaman var). */
	public boolean hasInner() {
		return (overlay != null) || editing;
	}

	/**
	 * Ekran yeniden kurulunca açık panel de gider: açık sanılırsa ana ekranda sütun Eve / İşe yerine Geri / Ana sayfa
	 * gösteriyordu (telefon, 25 Ara).
	 */
	private void forgetInner() {
		boolean was = hasInner();
		overlay = null;
		pickerRows = null;
		editing = false;
		if (was) railRefresh();
	}

	/** Ana sayfa: açık kart içini ve düzenleme kipini kapat. */
	public void closeInner() {
		if (overlay != null) closeOverlay();
		if (editing) setEditing(false);
	}

	/** Ana karta kayarak dön. @return ana kart varsa true. */
	public boolean goHomeCard() {
		int hc = homeCardIndex();
		if ((hc < 0) || (list == null)) return false;
		glideTo(hc);
		return true;
	}

	/** Ana kart yap: destenin ortasına alınır (sağında da solunda da kart olsun, iki yöne kaydırılsın). */
	private void setHomeCard(YoldaDeck.Card c, int pos) {
		prefs(requireContext()).edit().putString("home_card", c.key()).apply();
		int target = Math.max(0, (deck.size() - 1) / 2);
		int p = pos;
		while (p != target) {
			int np = deck.move(p, (target > p) ? 1 : -1);
			if (np == p) break;
			p = np;
		}
		afterChange(p);
		YoldaStyle.toast(requireContext(), "Ana kart: " + c.title() + " · ⌂ ile hep buraya dönersin");
	}

	public void scrollToCard(int pos) {
		if ((list == null) || (pos < 0) || (pos >= deck.size())) return;
		((LinearLayoutManager) list.getLayoutManager()).scrollToPositionWithOffset(pos, 0);
		list.post(() -> {
			transform();
			updateDots();
			updateHomeCardBtn(); // kaydırma olayı olmadan atlandı: kapsüldeki ⌂ da güncellensin
		});
	}

	/** Testler için: kartı açar (dokunmakla aynı). */
	public void openCard(String key) {
		int i = deck.indexOf(key);
		if (i >= 0) open(deck.get(i));
	}

	// ---- kurulum ----

	@Nullable
	@Override
	public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
													 @Nullable Bundle savedInstanceState) {
		listenForBackgroundLoads();
		Context ctx = requireContext();
		syncV5(ctx);
		t = YoldaStyle.current(ctx);
		deck = YoldaDeck.decode(prefs(ctx).getString(PREF_DECK, null));
		addLateCards(ctx);
		boolean car = getActivityDelegate().isCarActivity();
		phoneBuilt = phoneMode();
		YoldaArt.listen(artListener);
		covers.clear();
		if (root != null) root.post(this::applyLight);
		if (phoneBuilt) { // telefon görünümü: düzenli ızgara (araçta her zaman deste)
			buildPhoneRoot(ctx, car);
			return root;
		}

		LinearLayout col = createDeckRoot(ctx, car);
		addDeckColumn(ctx, car, col);
		buildTopRow(ctx, car, col);
		setUpDeckList(ctx, car, col);
		return root;
	}

	/** Arka plan sorguları (takvim, medya) bitince ilgili kart yenilensin. */
	private void listenForBackgroundLoads() {
		YoldaCalendar.CACHE.onLoaded = () -> {
			if (isAdded()) refreshCard(YoldaDeck.CALENDAR);
		};
		Runnable media = () -> {
			if (isAdded()) refreshCard(YoldaDeck.MEDIA);
		};
		YoldaMedia.VIDEOS.onLoaded = media;
		YoldaMedia.PHOTOS.onLoaded = media;
	}

	static final String[] LATE = {YoldaDeck.RESUME, YoldaDeck.FAVS, YoldaDeck.WEATHER, YoldaDeck.PHARMACY,
			YoldaDeck.RADAR, YoldaDeck.CALLS, YoldaDeck.TRIPS, YoldaDeck.PARK, YoldaDeck.FUEL, YoldaDeck.EQ, YoldaDeck.FX, YoldaDeck.PRAYER, YoldaDeck.NEWS, YoldaDeck.STATUS, YoldaDeck.CHARGER, YoldaDeck.NOTES, YoldaDeck.QUICKMSG, YoldaDeck.CALENDAR, YoldaDeck.CARCARE, YoldaDeck.PODCAST, YoldaDeck.MEDIA, YoldaDeck.TRAFFIC, YoldaDeck.SPORTS, YoldaDeck.QUAKE, YoldaDeck.GAME};

	/** Sonradan eklenen sabit kartlar (Navigasyon, Yansıtma…) eski kurulumların destesine bir kez eklenir. */
	private void addLateCards(Context ctx) {
		for (String nt : LATE) {
			if (prefs(ctx).getBoolean("deck_has_" + nt, false)) continue;
			deck.restore(nt);
			prefs(ctx).edit().putBoolean("deck_has_" + nt, true).putString(PREF_DECK, deck.encode()).apply();
		}
		if (!prefs(ctx).getBoolean("deck_has_mirror", false)) {
			deck.restore(YoldaDeck.MIRROR);
			prefs(ctx).edit().putBoolean("deck_has_mirror", true).putString(PREF_DECK, deck.encode()).apply();
		}
		if (!prefs(ctx).getBoolean("deck_has_nav", false)) {
			deck.restore(YoldaDeck.NAV);
			prefs(ctx).edit().putBoolean("deck_has_nav", true).putString(PREF_DECK, deck.encode()).apply();
		}
		if (deck.retitle(YoldaDeck.RADAR, "Radar ve hız", YoldaDeck.titleOf(YoldaDeck.RADAR)))
			prefs(ctx).edit().putString(PREF_DECK, deck.encode()).apply();
	}

	/** Telefon görünümü: kartlar düzenli ızgarada (araçta her zaman deste). */
	private void buildPhoneRoot(Context ctx, boolean car) {
		root = new FrameLayout(ctx) {
			@Override
			public boolean dispatchTouchEvent(android.view.MotionEvent e) {
				oneMenuTouch(e);
				return super.dispatchTouchEvent(e);
			}
		};
		YoldaStyle.applyScreenBackground(root, t);
		root.addView(phoneHome(ctx), new FrameLayout.LayoutParams(-1, -1));
		addSignature(ctx); // her görünümde sabit yerinde
		root.postDelayed(phTick, 1500);
		if (oneBuilt) root.post(() -> enterOne(true));
		root.post(this::fixBodyMode);
		root.postDelayed(this::fixBodyMode, 1500); // geri yükleme biraz sonra da gelebiliyor
		YoldaGlow pg = rootGlow(); // ızgara / Pano: efektler canlı, araçta ≈15 kare
		if (pg != null) {
			pg.setColors(0, 0); // Deste'den kalan kart rengi: zemin de ana düğmeler gibi temanın renginde
			pg.setDrift(true);
			pg.setMinFrameMs(car ? 66 : 0);
		}
		YoldaVoice.preload(getActivityDelegate());
	}

	/** Deste görünümünün kökünü ve zeminini kurar (tam ekran video, ışıltılar); kartların dikey sütununu döndürür. */
	private LinearLayout createDeckRoot(Context ctx, boolean car) {
		root = new FrameLayout(ctx);
		YoldaStyle.applyScreenBackground(root, t);
		// Deste (yığın): video her zaman tam ekran; Pano'dan kalan "küçük pencere" anahtarı kapatılır
		// (açık kalınca video ekranın sağında dar şeritte açılıyordu)
		inlineVideo(false);
		panoWideBuilt = oneBuilt = oneTall = false;
		showVoiceOrb(true);
		root.post(this::fixBodyMode);
		root.postDelayed(this::fixBodyMode, 1500);
		// Ortadaki kartın renginde ışıltılar: uygulamanın en dış zemininde (tüm ekran, kenarlar dahil)
		YoldaGlow g = rootGlow();
		if (g != null) { // araçta da canlı (hava / mevsim efektleri), ama ≈15 kare: araca giden görüntü ağırlaşmasın
			g.setDrift(true);
			g.setMinFrameMs(car ? 66 : 0);
		}
		LinearLayout col = new LinearLayout(ctx);
		col.setOrientation(LinearLayout.VERTICAL);
		deckSide = null;
		editPillView = null;
		editLabel = null;
		wxHidden = false;
		deckBigSign = false;
		android.util.Log.i("Yolda", "Deste düzeni: sol sütun " + deckSideWanted(ctx) + " · " + YoldaStyle.widthDp(ctx) + "x"
				+ YoldaStyle.heightDp(ctx) + " dp · yön " + getResources().getConfiguration().orientation);
		return col;
	}

	/** Kart sütununu köke ekler; yatay ve geniş ekranda solda sürüş bilgisi sütunuyla birlikte. */
	private void addDeckColumn(Context ctx, boolean car, LinearLayout col) {
		if (deckSideWanted(ctx)) { // yatay ve yeterince geniş: solda sürüş bilgisi sütunu, sağda kartlar
			LinearLayout wrap = hrow(ctx);
			LinearLayout side = new LinearLayout(ctx);
			side.setOrientation(LinearLayout.VERTICAL);
			side.setPadding(dp(20), YoldaStyle.cutoutTop(ctx) + dp(car ? 12 : 18), dp(4), 0);
			wrap.addView(side, new LinearLayout.LayoutParams(dp(car ? 176 : 196), -1));
			// v5: sabit sütun etkinlikte (tek yerde); ama yalnız BU etkinlikte sütun varsa (v5 telefonla ortak)
			if (v5() && getActivityDelegate().isYoldaRailVisible()) side.setVisibility(View.GONE);
			wrap.addView(col, new LinearLayout.LayoutParams(0, -1, 1f));
			col.setClipChildren(true); // kartlar sol sütunun altına taşmasın (solda mavi şerit görünüyordu)
			col.setClipToPadding(true);
			root.addView(wrap, new FrameLayout.LayoutParams(-1, -1));
			deckSide = side;
		} else {
			root.addView(col, new FrameLayout.LayoutParams(-1, -1));
		}
	}

	/** Deste, sabit sol sütunun yanında mı (ortak boşluklar uygulanır). */
	private boolean railDeck() {
		return v5() && getActivityDelegate().isYoldaRailVisible();
	}

	/**
	 * Destenin üst satırı: saat ve tarih, hava rozeti, hız hapı, çalan şey ve sağda düğmeler (tema, ayarlar, ana
	 * kart, kaldırılanlar, düzenle).
	 */
	private void buildTopRow(Context ctx, boolean car, LinearLayout col) {
		LinearLayout top = new LinearLayout(ctx);
		topRow = top;
		top.setOrientation(LinearLayout.HORIZONTAL);
		top.setGravity(Gravity.CENTER_VERTICAL);
		if (railDeck()) { // sol sütunlu düzen: başlık satırı bütün sayfalarla aynı yerde
			top.setPadding(dp(YoldaStyle.INSET), dp(YoldaStyle.TOP), dp(YoldaStyle.INSET), 0);
			top.setMinimumHeight(dp(YoldaStyle.TOP + YoldaStyle.TITLE_ROW));
		} else top.setPadding(dp(22), YoldaStyle.cutoutTop(ctx) + dp(car ? 8 : 12), dp(18), 0);
		TextClock clock = new TextClock(ctx);
		clockView = clock;
		clock.setFormat24Hour("HH:mm");
		clock.setFormat12Hour("HH:mm");
		clock.setTextSize(car ? 24 : 28);
		clock.setSingleLine(true); // dar satırda iki satıra kırılıp başlığı (ve kartları) büyütmesin
		clock.setTypeface(Typeface.DEFAULT_BOLD);
		clock.setTextColor(t.ink);
		// çok dar telefonda (<360 dp) hava yanında "Sa…" diye kesiliyordu: kısa biçim ("Sal 15 Ara")
		TextView date = (YoldaStyle.widthDp(ctx) < 360) ? YoldaStyle.turkishDate(ctx, "EEE d MMM", "d MMM")
				: YoldaStyle.turkishDate(ctx, "EEEE, d MMMM", "EEE d MMM", "d MMM");
		date.setTextColor(t.muted);
		date.setSingleLine(true);
		date.setEllipsize(TextUtils.TruncateAt.END);
		// Dar telefon (dikey): tarih ve hava saatin altında ikinci satırda; üst satırda düğmelere yer kalsın
		boolean portrait = getResources().getConfiguration().orientation != android.content.res.Configuration.ORIENTATION_LANDSCAPE;
		// dikey telefon düzeni (iki satırlık üst kısım) yalnız dikeyde; alçak yatay ekranda tek satır, kartlar büyük
		narrowHeader = !car && (deckSide == null) && portrait && (YoldaStyle.widthDp(ctx) < 600);
		if (narrowHeader) {
			LinearLayout clockCol = new LinearLayout(ctx);
			clockCol.setOrientation(LinearLayout.VERTICAL);
			clockCol.addView(clock);
			dateLine = new LinearLayout(ctx);
			dateLine.setOrientation(LinearLayout.HORIZONTAL);
			dateLine.setGravity(Gravity.CENTER_VERTICAL);
			date.setTextSize(12);
			// hideWhenCut yok: turkishDate sığmayanı kendisi gizler; ikisi birlikte birbirini eziyordu ("19…" görünür kalıyordu)
			dateLine.addView(date, new LinearLayout.LayoutParams(0, -2, 1f));
			clockCol.addView(dateLine, new LinearLayout.LayoutParams(-1, -2));
			top.addView(clockCol, new LinearLayout.LayoutParams(0, -2, 1f));
			// Dokunma alanı: saat + tarih + hava bloğunun tamamı (küçük hava yazısı tek başına zor basılır)
			clockCol.setOnClickListener(v -> {
				if (weather == null) return;
				YoldaStyle.haptic(v);
				getActivityDelegate().showFragment(R.id.yolda_weather_fragment);
			});
		} else if (deckSide != null) { // v3: sol sütunda saat 40, tarih 13; sağda başlık ve düğme kapsülü
			clock.setTextSize(40);
			clock.setIncludeFontPadding(false);
			clock.setLetterSpacing(-0.03f);
			deckClockRow = null;
			deckSide.addView(clock);
			date.setTextSize(13);
			date.setPadding(0, dp(6), 0, 0);
			deckSide.addView(date, new LinearLayout.LayoutParams(-1, -2));
			deckSide.setClickable(false);
		} else {
			LinearLayout.LayoutParams ckl = new LinearLayout.LayoutParams(-2, -2);
			ckl.rightMargin = dp(8); // tarih gizlenince saat hız levhasına yapışıyordu
			top.addView(clock, ckl);
			date.setTextSize(14);
			date.setPadding(dp(12), dp(4), 0, 0);
			// hava, hız ve düğmeler yeri alınca tarih sıfır genişliğe iniyordu (boş "…"): sığmazsa görünmez
			// hideWhenCut yok: turkishDate sığmayanı kendisi gizler; ikisi birlikte birbirini eziyordu ("19…" görünür kalıyordu)
			top.addView(date, new LinearLayout.LayoutParams(0, -2, 1f));
		}
		addWeatherChip(ctx, top);
		LinearLayout sp = addSpeedPill(ctx, top);
		int hg = (narrowHeader || (YoldaStyle.widthDp(ctx) < 700)) ? dp(6) : dp(10); // dar ekranda düğme aralığı daralır: tema düğmesi de sığsın
		addNowPlayingPill(ctx, car, top, hg);
		addHeaderButtons(ctx, top, hg);
		groupHeaderButtons(ctx, top); // Görünüm · Tema · Ayarlar · Düzenle tek kapsülde
		deckSpeedDropped = false;
		// v5 sol sütun görünürken (araçta Pano / Izgara) saat, tarih, hava ve hız zaten sütunda: üst satırda
		// ikinci kopyası yer kaplayıp kartları (Kaynak kutusu) eziyordu
		if ((deckSide == null) && !narrowHeader && v5() && getActivityDelegate().isYoldaRailVisible()) {
			clock.setVisibility(View.GONE);
			date.setVisibility(View.GONE);
			wxHidden = true;
			if (wxChip != null) wxChip.setVisibility(View.GONE);
			deckSpeedDropped = true;
			sp.setVisibility(View.GONE);
		}
		// tek satırlık üst kısım sığmazsa (yatayda solda sayfa çubuğu, dar araç ekranı) önce hava, sonra hız gizlenir:
		// düğme kapsülü ekranın sağından taşıyordu
		if ((deckSide == null) && !narrowHeader)
			top.addOnLayoutChangeListener((v, l, tp, r, b, ol, ot, or, ob) -> fitTopRow(top));
		col.addView(top);
		addPortraitSpeedRow(ctx, col, sp);
		if (narrowHeader) fitClock(clock, 28, 16); // düğmeler çoksa (çalan + tema + telefon + ayarlar) saat sığacak kadar küçülür
	}

	/** Hava rozeti (☀ 18°): geniş ekranda üst satırda kapsül, dar ekranda ve sol sütunda tarihin yanında sade yazı. */
	private void addWeatherChip(Context ctx, LinearLayout top) {
		wxChip = text(ctx, "", 15, true, t.ink);
		wxChip.setSingleLine(true);
		wxChip.setGravity(Gravity.CENTER);
		wxChip.setPadding(dp(12), 0, dp(12), 0);
		wxChip.setBackground(YoldaStyle.glass(ctx, t, 999));
		wxChip.setVisibility(View.GONE);
		wxChip.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			getActivityDelegate().showFragment(R.id.yolda_weather_fragment);
		});
		if (narrowHeader && (dateLine != null)) { // tarihin yanında sade yazı (dokunma: tüm saat bloğu)
			wxChip.setOnClickListener(null);
			wxChip.setClickable(false);
			wxChip.setBackground(null);
			wxChip.setTextSize(12);
			wxChip.setTextColor(t.muted);
			wxChip.setPadding(dp(6), 0, dp(6), 0); // "10°Çarşamba" bitişik görünüyordu
			dateLine.addView(wxChip, 0, new LinearLayout.LayoutParams(-2, -2));
		} else if (deckSide != null) { // sol sütun: tarihin altında sade yazı (kapsül değil; alçak ekranda hız mikrofona inmesin)
			wxChip.setOnClickListener(null); // küçük yazı: 48dp altı dokunma alanı olmasın
			wxChip.setClickable(false);
			wxChip.setBackground(null);
			wxChip.setTextSize(13);
			wxChip.setTextColor(t.muted);
			wxChip.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
			wxChip.setPadding(0, dp(3), 0, 0);
			deckSide.addView(wxChip, new LinearLayout.LayoutParams(-2, -2));
		} else {
			LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(-2, dp(44));
			wlp.rightMargin = dp(10);
			top.addView(wxChip, wlp);
			wxHidden = YoldaStyle.widthDp(ctx) < 480; // çok dar yatay üst satır: hava kapsülüne yer yok
		}
		updateWeatherChip();
	}

	/**
	 * Hız hapı: hız sınırı levhası ve anlık hız (altında radar / sınır); dokununca radar sayfası. Yeri görünüme göre
	 * değişir.
	 */
	private LinearLayout addSpeedPill(Context ctx, LinearLayout top) {
		LinearLayout sp = hrow(ctx);
		sp.setGravity(Gravity.CENTER_VERTICAL);
		sp.setPadding(0, 0, dp(6), 0);
		sp.setBackground(null); // kapsül yok: levha ve hız doğrudan zeminde (saatin yanında / altında)
		sp.setMinimumHeight(dp(48));
		sp.setClickable(true);
		sp.setContentDescription("Hız sınırı göstergesi"); // kabuktaki "Hız ve radar" ile karışmasın
		sp.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			getActivityDelegate().showFragment(R.id.yolda_radar_fragment);
		});
		deckSign = text(ctx, "—", 14, true, 0xFF111111);
		deckSign.setGravity(Gravity.CENTER);
		GradientDrawable dsg = new GradientDrawable();
		dsg.setShape(GradientDrawable.OVAL);
		dsg.setColor(0xFFFFFFFF);
		dsg.setStroke(dp(4), 0xFFE53935);
		deckSign.setBackground(dsg);
		boolean inDate = false; // hız sınırı küçük kalmasın
		dsg.setStroke(dp(5), 0xFFE53935);
		int ss = 42;
		sp.addView(deckSign, new LinearLayout.LayoutParams(dp(ss), dp(ss)));
		LinearLayout sc = new LinearLayout(ctx); // anlık hız büyük, altında radar / sınır
		sc.setOrientation(LinearLayout.VERTICAL);
		sc.setPadding(dp(6), 0, 0, 0);
		deckSpeed = text(ctx, "", 21, true, t.ink);
		deckSpeed.setSingleLine(true);
		deckSpeed.setIncludeFontPadding(false);
		// içerik genişliğinde: "—" iken ölçülüp "100 km/s" olunca yeniden ölçülmüyordu (sağdan kesiliyordu)
		sc.addView(deckSpeed, new LinearLayout.LayoutParams(-2, -2));
		deckRadar = text(ctx, "", 11, false, t.muted);
		deckRadar.setSingleLine(true);
		deckRadar.setPadding(0, dp(2), 0, 0);
		sc.addView(deckRadar, new LinearLayout.LayoutParams(-2, -2));
		sp.addView(sc);
		legible(deckSpeed);
		legible(deckRadar);
		gaugeInto(ctx, sp, ((deckSide != null) && (deckClockRow == null)) ? 84 : 52, deckSign, sc);
		if (inDate) {
			sp.setOnClickListener(null); // küçük: dokunma alanı 48dp altı olmasın, tüm saat bloğu dokunulur
			sp.setClickable(false);
			sp.setBackground(null);
			sp.setPadding(0, 0, dp(8), 0);
			deckSign.setTextSize(10);
			GradientDrawable small = new GradientDrawable();
			small.setShape(GradientDrawable.OVAL);
			small.setColor(0xFFFFFFFF);
			small.setStroke(dp(3), 0xFFE53935);
			deckSign.setBackground(small);
			dateLine.addView(sp, 0, new LinearLayout.LayoutParams(-2, dp(28)));
		} else if ((deckSide != null) && (deckClockRow != null)) { // geniş yatay: saatin yanında
			LinearLayout.LayoutParams spl = new LinearLayout.LayoutParams(-2, -2);
			spl.leftMargin = dp(12);
			deckClockRow.addView(sp, spl);
		} else if (deckSide != null) { // v3 sol sütun: ince çizgi, büyük hız bloğu, kısayollar, mikrofon payı
			View hr = new View(ctx);
			hr.setBackgroundColor(0x14FFFFFF);
			LinearLayout.LayoutParams hl = new LinearLayout.LayoutParams(-1, Math.max(1, dp(1)));
			hl.topMargin = hl.bottomMargin = dp(14);
			deckSide.addView(hr, hl);
			ViewGroup.LayoutParams slp = deckSign.getLayoutParams();
			slp.width = slp.height = dp(52);
			deckSign.setLayoutParams(slp);
			dsg.setStroke(dp(6), 0xFFE53935);
			deckSpeed.setTextSize(30);
			deckRadar.setTextSize(12);
			deckBigSign = true;
			deckSide.addView(sp, new LinearLayout.LayoutParams(-2, -2));
			addRailShortcuts(ctx, deckSide, true);
		} else if (!narrowHeader) {
			LinearLayout.LayoutParams spl = new LinearLayout.LayoutParams(-2, -2);
			spl.rightMargin = dp(12);
			top.addView(sp, spl);
		} // dikey: saatin altında kendi satırı (aşağıda, üst satır eklenince)
		deckSpeedBox = sp;
		deckSpeedSmall = inDate;
		deckSpeedWide = true; // her yerde görünür (yığın görünümünde hız sınırı sabit)
		updateDeckSpeed();
		return sp;
	}

	/**
	 * Çalan hapı: destede oynatıcı çubuğu yok; çalan şeyin adı burada, dokununca Şimdi çalıyor / video. 1,5 sn'de
	 * bir yenilenir.
	 */
	private void addNowPlayingPill(Context ctx, boolean car, LinearLayout top, int hg) {
		TextView playing = text(ctx, "", 15, true, 0xFFFFFFFF);
		playing.setSingleLine(true);
		playing.setEllipsize(TextUtils.TruncateAt.END);
		playing.setGravity(Gravity.CENTER_VERTICAL);
		playing.setPadding(dp(16), 0, dp(18), 0);
		// dar ekranda ve araçta (hız hapı da var) yalnız simge: üst satır taşmasın (ayarlar düğmesi kesiliyordu)
		pillIconOnly = car || v5() || (YoldaStyle.widthDp(ctx) < ((deckSide != null) ? 840 : 600)); // sol sütun varsa satır dar: uzun ad Tema ve Ayarlar'ı taşırıyordu
		playing.setMaxWidth(dp(car ? 340 : 260));
		if (pillIconOnly) {
			playing.setPadding(0, 0, 0, 0);
			playing.setGravity(Gravity.CENTER);
			playing.setTextSize(18);
		}
		playing.setBackground(YoldaStyle.glass(ctx, t, 999));
		playing.setVisibility(View.GONE);
		playing.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			YoldaNowPlaying.open(getActivityDelegate());
		});
		LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(pillIconOnly ? dp(44) : -2, dp(44));
		plp.rightMargin = hg;
		if (narrowHeader) plp.leftMargin = dp(8); // dar telefonda saat düğmeye değiyordu
		top.addView(playing, plp);
		nowPill = playing;
		Runnable tick = new Runnable() {
			@Override
			public void run() {
				if (!isAdded() || (nowPill == null)) return;
				updateNowPill();
				updateDeckSpeed();
				nowPill.postDelayed(this, 1500);
			}
		};
		playing.post(tick);
	}

	/**
	 * Üst satırın sağındaki düğmeler: görünüm, tema (basılı tut: sıradaki tema), ayarlar, ana karta dön, kaldırılan
	 * kartlar, düzenle.
	 */
	private void addHeaderButtons(Context ctx, LinearLayout top, int hg) {
		ImageView themeBtn = themeBtnView = roundButton(ctx, R.drawable.yi_palette, "Tema: " + YoldaStyle.label(ctx), v -> {
			YoldaStyle.haptic(v);
			me.aap.fermata.ui.view.YoldaThemePicker.show(getActivityDelegate());
		});
		themeBtn.setOnLongClickListener(v -> {
			YoldaStyle.haptic(v);
			YoldaStyle.next(ctx); // tüm ekranlar dinleyiciyle yenilenir
			YoldaStyle.toast(ctx, "Tema: " + YoldaStyle.label(ctx));
			return true;
		});
		LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(dp(48), dp(48));
		tlp.rightMargin = hg;
		top.addView(themeBtn, tlp);
		{ // görünüm seçici (Deste / Izgara / Pano; araçta Deste / Pano): her zaman, dar ekranda da
			ImageView pv = roundButton(ctx, R.drawable.yi_grid, "Görünüm seç", v -> {
				YoldaStyle.haptic(v);
				showViewPicker(ctx);
			});
			LinearLayout.LayoutParams pvl = new LinearLayout.LayoutParams(dp(48), dp(48));
			pvl.rightMargin = hg; // tema düğmesi kalır (önceden dar ekranda kaldırılıyordu); sığması için saat küçülür
			top.addView(pv, top.indexOfChild(themeBtn), pvl);
		}
		// Ayarlar: tema düğmesinin yanında (menü / ayarlar ekranı)
		ImageView setBtn = setBtnView = roundButton(ctx, R.drawable.yi_settings, "Ayarlar", v -> {
			YoldaStyle.haptic(v);
			getActivityDelegate().showFragment(R.id.yolda_menu_fragment);
		});
		LinearLayout.LayoutParams slp2 = new LinearLayout.LayoutParams(dp(48), dp(48));
		slp2.rightMargin = hg;
		top.addView(setBtn, slp2);
		homeCardBtn = roundButton(ctx, R.drawable.yi_home_fill, "Ana karta dön", v -> {
			YoldaStyle.haptic(v);
			goHomeTarget();
		});
		top.addView(homeCardBtn, new LinearLayout.LayoutParams(dp(48), dp(48)));
		homeCardBtn.setVisibility(View.GONE);
		restoreBtn = roundButton(ctx, R.drawable.yi_history, "Kaldırılan kartlar", v -> {
			YoldaStyle.haptic(v);
			showRestoreMenu();
		});
		LinearLayout.LayoutParams rlp2 = new LinearLayout.LayoutParams(dp(48), dp(48));
		rlp2.rightMargin = hg;
		top.addView(restoreBtn, rlp2);
		restoreBtn.setVisibility(View.GONE);
		editBtn = roundButton(ctx, R.drawable.yi_edit, "Düzenle", v -> setEditing(!editing));
		top.addView(editBtn, new LinearLayout.LayoutParams(dp(48), dp(48)));
	}

	/** Dikey telefonda hız kapsülü saatin altında kendi satırında, büyük; sağında imza. */
	private void addPortraitSpeedRow(Context ctx, LinearLayout col, LinearLayout sp) {
		if (narrowHeader && (sp.getParent() == null)) { // dikey: hız kapsülü saatin altında, büyük; sağında imza
			LinearLayout sr = hrow(ctx);
			sr.setGravity(Gravity.CENTER_VERTICAL);
			GradientDrawable sg = new GradientDrawable();
			sg.setCornerRadius(dp(30));
			sg.setColor(YoldaGlass.liquid(ctx) ? 0x1FFFFFFF : 0xA6181A20);
			if (!YoldaGlass.liquid(ctx)) sg.setStroke(Math.max(1, dp(1)), 0x24FFFFFF);
			boolean plain = YoldaMetal.PLAIN.equals(YoldaMetal.gauge(ctx));
			if (plain) YoldaGlass.paint(sp, sg);
			sp.setPadding(plain ? dp(8) : 0, 0, plain ? dp(18) : 0, 0); // göstergenin kendi çerçevesi var
			deckSpeed.setTextSize(26);
			sr.addView(sp, new LinearLayout.LayoutParams(-2, dp(60)));
			sr.addView(new View(ctx), new LinearLayout.LayoutParams(0, 1, 1f));
			TextView sig = signature(ctx);
			sig.setTextSize(28);
			sig.setTag("yolda_signature");
			sr.addView(sig);
			LinearLayout.LayoutParams srl = new LinearLayout.LayoutParams(-1, -2);
			srl.leftMargin = dp(18);
			srl.rightMargin = dp(22);
			srl.topMargin = dp(8);
			col.addView(sr, srl);
		}
	}

	/** Deste listesi: yatay kaydırılan kartlar, yerine oturma, sayfa noktaları ve kart geçişi dinleyicileri. */
	private void setUpDeckList(Context ctx, boolean car, LinearLayout col) {
		list = new RecyclerView(ctx);
		list.setClipToPadding(false);
		list.setClipChildren(false);
		list.setOverScrollMode(View.OVER_SCROLL_NEVER);
		list.setLayoutManager(new LinearLayoutManager(ctx, LinearLayoutManager.HORIZONTAL, false));
		list.setHasFixedSize(true);
		list.setItemViewCacheSize(16); // kaydırırken kartlar yeniden kurulmasın
		lowFx = car;
		adapter = new DeckAdapter();
		list.setAdapter(adapter);
		// tazelenen kart yeniden eklenince saydamlığı kaydırılana dek ayarlanmıyordu: komşular kenarda levha gibi kalıyordu
		list.addOnChildAttachStateChangeListener(new RecyclerView.OnChildAttachStateChangeListener() {
			@Override
			public void onChildViewAttachedToWindow(@NonNull View v) {
				if (list == null) return;
				list.removeCallbacks(attachTransform);
				list.post(attachTransform);
			}

			@Override
			public void onChildViewDetachedFromWindow(@NonNull View v) {
			}
		});
		list.addItemDecoration(new RecyclerView.ItemDecoration() { // kartın gölgesi ve altına sızan kendi rengi
			private final android.graphics.RectF r = new android.graphics.RectF();

			@Override
			public void onDraw(@NonNull android.graphics.Canvas c, @NonNull RecyclerView rv, @NonNull RecyclerView.State st) {
				if ((getContext() == null) || !YoldaGlass.liquid(rv.getContext())) return; // sayfa ayrılırken son kez çizilebilir: çöküyordu
				float d = rv.getResources().getDisplayMetrics().density;
				for (int i = 0; i < rv.getChildCount(); i++) {
					View ch = rv.getChildAt(i);
					int pos = rv.getChildAdapterPosition(ch);
					if ((pos < 0) || (pos >= deck.size()) || !(ch instanceof ViewGroup g) || (g.getChildCount() == 0)) continue;
					View k = g.getChildAt(0);
					float cx = ch.getLeft() + ch.getTranslationX() + ch.getWidth() / 2f, cy = ch.getTop() + ch.getHeight() / 2f, s = ch.getScaleX();
					r.set(cx + (k.getLeft() - ch.getWidth() / 2f) * s, cy + (k.getTop() - ch.getHeight() / 2f) * s,
							cx + (k.getRight() - ch.getWidth() / 2f) * s, cy + (k.getBottom() - ch.getHeight() / 2f) * s);
					YoldaGlass.under(c, r, look(deck.get(pos)).c1(), ch.getAlpha() * ch.getAlpha(), d);
				}
			}
		});
		// ekleme / kayma canlandırması bitince görünümün saydamlığını 1 yapıyor: gizli komşu kart ortadakinin arkasından
		// ince şerit olarak görünüyordu; canlandırma bitince saydamlık yeniden hesaplanır
		list.setItemAnimator(new androidx.recyclerview.widget.DefaultItemAnimator() {
			@Override
			public void onAnimationFinished(@NonNull RecyclerView.ViewHolder vh) {
				super.onAnimationFinished(vh);
				if (list == null) return;
				list.removeCallbacks(attachTransform);
				list.post(attachTransform);
			}
		});
		if (list.getItemAnimator() instanceof androidx.recyclerview.widget.SimpleItemAnimator sa)
			sa.setSupportsChangeAnimations(false); // kart güncellenince soluklaşıp yeniden belirmesin (titreme)
		snap = new PagerSnapHelper();
		snap.attachToRecyclerView(list);
		dragHelper = new androidx.recyclerview.widget.ItemTouchHelper(new DragCallback());
		dragHelper.attachToRecyclerView(list);
		list.setChildDrawingOrderCallback(this::drawingOrder);
		list.addOnScrollListener(new RecyclerView.OnScrollListener() {
			@Override
			public void onScrolled(@NonNull RecyclerView rv, int dx, int dy) {
				me.aap.fermata.ui.view.YoldaGlow.hold(250); // kaydırırken zemin beklesin
				transform();
			}

			@Override
			public void onScrollStateChanged(@NonNull RecyclerView rv, int state) {
				// Kaydırma süresince kartlar donanım katmanında: ölçek / saydamlık / dönüş değişimi her karede
				// kartın yeniden çizilmesini gerektirmesin (karmaşık kartlarda takılmanın başlıca nedeni)
				int lt = (state == RecyclerView.SCROLL_STATE_IDLE) ? View.LAYER_TYPE_NONE : View.LAYER_TYPE_HARDWARE;
				for (int i = 0; i < rv.getChildCount(); i++) {
					View ch = rv.getChildAt(i);
					if (ch.getLayerType() != lt) ch.setLayerType(lt, null);
				}
				if (state != RecyclerView.SCROLL_STATE_IDLE) {
					me.aap.fermata.ui.view.YoldaGlow.hold(400);
					showDots();
				}
				if (state == RecyclerView.SCROLL_STATE_DRAGGING) glide++;
				if (state == RecyclerView.SCROLL_STATE_IDLE) {
					int p = centerPosition();
					if (p >= 0) prefs(rv.getContext()).edit().putInt(PREF_POS, p).apply();
					updateDots();
					updateHomeCardBtn();
					showDots(); // kaydırma bitti: birkaç saniye görünür, sonra kendiliğinden gizlenir
					try {
						getActivityDelegate().yoldaDockChanged(); // ⌂ düğmesi: ana karttan uzaktaysa görünür
					} catch (Throwable ignore) {
					}
				}
			}
		});
		list.addOnLayoutChangeListener((v, l, tp, r, b, ol, ot, or, ob) -> {
			if ((r - l != or - ol) || (b - tp != ob - ot)) v.post(this::resize);
			else v.post(this::transform); // her yerleşimden sonra ortadaki kart tam boy (eski küçültme kalmasın)
		});
		list.addOnChildAttachStateChangeListener(new RecyclerView.OnChildAttachStateChangeListener() {
			@Override
			public void onChildViewAttachedToWindow(@NonNull View view) {
				list.post(YoldaDeckFragment.this::transform);
			}

			@Override
			public void onChildViewDetachedFromWindow(@NonNull View view) {
			}
		});
		LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(-1, 0, 1f);
		llp.topMargin = dp(railDeck() ? YoldaStyle.GAP : car ? 4 : 10);
		if (railDeck()) llp.bottomMargin = dp(YoldaStyle.INSET); // kart "Merhaba Yolda" ile aynı çizgide biter
		col.addView(list, llp);

		dots = new LinearLayout(ctx);
		dots.setOrientation(LinearLayout.HORIZONTAL);
		dots.setGravity(Gravity.CENTER);
		dots.setPadding(0, dp(6), 0, dp(car ? 8 : 14));
		dots.setMinimumHeight(dp(36)); // parmakla kolay basılsın
		dots.setContentDescription("Kartlar arasında hızlı geçiş: basılı tutup kaydır");
		dots.setOnTouchListener((v, e) -> {
			showDots();
			return onJumpTouch(e);
		});
		if ((deckSide != null) && (topRow != null)) { // yatay / araç: noktalar başlığın solunda, hep görünür
			dots.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
			dots.setPadding(dp(6), 0, 0, 0);
			topRow.addView(dots, 0, new LinearLayout.LayoutParams(0, dp(48), 1f));
			dots.addOnLayoutChangeListener((v, l, t, rr, b, ol, ot, orr, ob) -> { // ev düğmesi çıkınca yer daralır
				if ((rr - l) != (orr - ol)) v.post(this::updateDots);
			});
		} else {
			col.addView(dots, new LinearLayout.LayoutParams(-1, -2));
			dots.postDelayed(hideDots, 3000);
		}

		addSignature(ctx); // sağ alt, sabit
		list.removeCallbacks(slackTick);
		list.postDelayed(slackTick, 2000);

		loadChannels();
		loadExtras(car);
		YoldaVoice.preload(getActivityDelegate()); // sesli komutta kanal adları hazır olsun ("TRT Haber aç")
		YoldaRadar.addListener(radarListener);
		applyLight();
		YoldaRouteWeather.addListener(routeWeatherListener);
		YoldaMapsNav.addListener(mapsListener);
		guideSeen = (YoldaMapsNav.guide() != null);
	}

	/** Taşma payı artarken son taşma (dp): payla azalmıyorsa büyütme durur. */
	private int lastOverAdd;

	private static String desc(View v) {
		CharSequence d = v.getContentDescription();
		String t = (v instanceof TextView tv) ? (" \"" + tv.getText() + "\"") : "";
		if (v instanceof ViewGroup g) { // hangi satır olduğu anlaşılsın: içindeki ilk yazı ve boyu
			java.util.ArrayDeque<View> q = new java.util.ArrayDeque<>();
			q.add(g);
			while (!q.isEmpty() && t.isEmpty()) {
				View x = q.poll();
				if ((x instanceof TextView tv) && (tv.getText().length() > 0)) t = " \"" + tv.getText() + "\"";
				else if (x instanceof ViewGroup xg) for (int i = 0; i < xg.getChildCount(); i++) q.add(xg.getChildAt(i));
			}
			t += " " + Math.round(g.getHeight() / g.getResources().getDisplayMetrics().density) + " dp";
		}
		return v.getClass().getSimpleName() + ((d != null) ? (" (" + d + ")") : "") + t;
	}

	private static boolean scrolls(View v) {
		return (v instanceof android.widget.ScrollView) || (v instanceof HorizontalScrollView);
	}

	private SharedPreferences prefs(Context ctx) {
		return ctx.getApplicationContext().getSharedPreferences(YoldaStyle.PREFS, Context.MODE_PRIVATE);
	}

	private void save() {
		if (getContext() != null) prefs(requireContext()).edit().putString(PREF_DECK, deck.encode()).apply();
	}

	/** Kart boyu destenin alanına göre: yatayda geniş, dikeyde ekranın çoğu; yanlarda komşular görünür. */
	private void resize() {
		if ((list == null) || !isAdded() || (getContext() == null)) return; // geç gelen çağrı: sayfa kapanmışsa çökmesin
		int w = list.getWidth();
		int h = list.getHeight();
		if ((w <= 0) || (h <= 0)) return;
		boolean car = getActivityDelegate().isCarActivity();
		compactChrome(car);
		// Kart boyu oynatıcı çubuğundan bağımsız: çubuğun yeri her zaman ayrılır; çubuk açılıp kapanınca kartlar
		// küçülüp büyümez (önceden bir şey çalınca kartlar küçülüyordu)
		h = stableHeight(h, car);
		if (h <= 0) return;
		boolean wide = w > h * 1.2f;
		// Araçta kartlar büyük: yüksekliğin neredeyse tamamı, genişliğin üçte ikisi
		// Yatayda kartlar geniş (yanlarda komşu kartların ucu görünür kalır)
		// Araçta da telefonun yatay görünümüyle aynı ölçüler (araç ekranı yatay telefon gibi)
		int nw = Math.min(Math.round(w * (wide ? 0.74f : 0.8f)), dp(wide ? 820 : 620));
		if (soloDeck()) // yan kartlar gizli: kart alanı doldurur (sağa sıkışık kalmasın)
			nw = Math.min(w - dp(20), dp(860));
		int nh = Math.min(h - dp(18), wide ? dp(460) : dp(620)); // altta kartın gölgesine pay
		if (railDeck() && soloDeck()) { // sol sütunlu düzen: kart alanı tam doldurur (sol 16, sağ 24, alt çizgi ortak)
			nw = w - 2 * dp(YoldaStyle.INSET);
			nh = h;
		}
		if (v5() && !soloDeck()) { // v5: kart biraz küçük, sağda ve solda komşu kartlar az görünür
			// dar çalışma alanında (araç, <560 dp) kart alanın çoğu: %68'de başlık kesiliyordu ("DEVAM…", "Kaldığın y…")
			nw = Math.min(Math.round(w * ((w < dp(560)) ? 0.86f : 0.68f)), dp(460));
			nh = Math.min(h - dp(6), dp(526)); // alanın neredeyse tamamı: kart alttaki göstergeye yakın (arada boşluk kalmasın)
		}
		if (car && (nw != cardW)) {
			View rv = root;
			me.aap.fermata.ui.fragment.YoldaLog.add("Araç destesi: liste " + Math.round(w / getResources().getDisplayMetrics().density)
					+ "×" + Math.round(h / getResources().getDisplayMetrics().density) + " dp, kök "
					+ ((rv != null) ? Math.round(rv.getHeight() / getResources().getDisplayMetrics().density) : 0)
					+ " dp, üst pay " + YoldaStyle.cutoutTop(requireContext()) + " px, yoğunluk "
					+ getResources().getDisplayMetrics().density);
		}
		boolean changed = (nw != cardW) || (nh != cardH);
		if (changed) {
			fitSlackDp = 0;
			lastOverAdd = 0;
			rebuildReason = "kart boyu " + cardW + "×" + cardH + " → " + nw + "×" + nh;
		}
		cardW = nw;
		cardH = nh;
		int pad = (w - cardW) / 2;
		// sayfa aynı ölçüyle yeniden kurulunca kart boyu değişmemiş sayılıyor, liste ilk yerleşimdeki (boşluksuz) yerinde
		// kalıyordu: kart kenar boşluğu kadar solda ve soluk duruyordu
		boolean padded = (list.getPaddingLeft() != pad) || (list.getPaddingRight() != pad);
		int keep = padded ? centerPosition() : -1;
		list.setPadding(pad, 0, pad, 0);
		if (!changed && padded && (keep >= 0)) scrollToCard(keep);
		if (changed) {
			adapter.notifyDataSetChanged();
			int hc = homeCardIndex();
			int pos = (hc >= 0) ? hc : Math.max(0, Math.min(deck.size() - 1, prefs(requireContext()).getInt(PREF_POS, 0)));
			((LinearLayoutManager) list.getLayoutManager()).scrollToPositionWithOffset(pos, 0);
			list.post(() -> {
				transform();
				updateDots();
			});
		}
	}

	/** Üstteki "♪ çalan" düğmesi: çalan / açılan bir şey varsa adı, yoksa gizli. */
	private void updateNowPill() {
		TextView p = nowPill;
		if (p == null) return;
		MainActivityDelegate a = getActivityDelegate();
		var cb = a.getMediaSessionCallback();
		MediaLib.PlayableItem pi = me.aap.fermata.media.service.MediaSessionCallback.yoldaOpeningItem();
		if (pi == null) pi = a.getCurrentPlayable();
		boolean on = (pi != null) && (cb.isPlaying() || (me.aap.fermata.media.service.MediaSessionCallback.yoldaOpeningItem() != null));
		String name = null;
		if (on) {
			// YouTube'da sayfanın başlığı (şarkı / video adı), TV ve radyoda kanalın adı
			String mt = me.aap.fermata.ui.view.YoldaPlayerBar.isYoutube(cb) ? YoldaNowPlaying.titleOf(cb) : null;
			name = YoldaPlayHistory.cleanTitle(((mt != null) && !mt.isEmpty()) ? mt : pi.getName()); // adres → okunur ad
		}
		boolean film = on && pi.isVideo() && !YoldaNowPlaying.isMusic(cb);
		String txt = on ? (pillIconOnly ? (film ? "▶" : "♪") : ((film ? "▶  " : "♪  ") + name)) : "";
		if (!txt.contentEquals(p.getText())) {
			p.setText(txt);
			p.setContentDescription(on ? ("Çalıyor: " + name) : null);
		}
		int v = on ? View.VISIBLE : View.GONE;
		if (p.getVisibility() != v) p.setVisibility(v);
	}

	/** Yatay telefonda (alçak ekran) saat satırı ve sayfa noktaları daha az yer kaplar; kartlar büyür. */
	private void compactChrome(boolean car) {
		if ((root == null) || (topRow == null)) return;
		int hdp = Math.round(root.getHeight() / getResources().getDisplayMetrics().density);
		boolean sh = (hdp > 0) && (hdp < 520); // alçak ekran (yatay telefon ve araç): üst satır sıkı
		if (sh == shortScreen) return;
		shortScreen = sh;
		Context ctx = requireContext();
		boolean railed = railDeck();
		if (!railed) topRow.setPadding((deckSide != null) ? dp(8) : dp(22), YoldaStyle.cutoutTop(ctx) + dp(sh ? 2 : 12), dp(18), 0);
		if (clockView != null) clockView.setTextSize((deckSide != null) ? (sh ? 34 : 40) : (sh ? 22 : 28));
		if ((dots != null) && (deckSide == null)) dots.setPadding(0, dp((sh || v5()) ? 0 : 6), 0, dp(sh ? 4 : 14));
		if (list != null) {
			ViewGroup.LayoutParams lp = list.getLayoutParams();
			if (lp instanceof LinearLayout.LayoutParams llp) {
				llp.topMargin = dp(railed ? YoldaStyle.GAP : sh ? 6 : 10);
				list.setLayoutParams(llp);
			}
		}
	}

	/** Park kartının alt yazısı: aracın ne kadar uzakta, ne zaman bırakıldı. */
	private static final java.util.Map<String, Long> infoAskedAt = new java.util.HashMap<>();

	/** Bilgi kartının alt satırı (önbellekten); 10 dakikada bir arka planda yeniler, değişince kartı tazeler. */
	private String infoLine(String type) {
		Context ctx = requireContext();
		long now = System.currentTimeMillis();
		Long at = infoAskedAt.get(type);
		if ((at == null) || (now - at > 10 * 60_000L)) {
			infoAskedAt.put(type, now);
			Context app = ctx.getApplicationContext();
			me.aap.utils.app.App.get().execute(() -> {
				switch (type) {
					case YoldaDeck.PRAYER -> YoldaInfo.prayers(app, true);
					case YoldaDeck.NEWS -> YoldaInfo.news(app, true);
					default -> YoldaInfo.rates(app, true);
				}
			}).onSuccess(v -> me.aap.utils.app.App.get().getHandler().post(() -> {
				if (isAdded()) refreshCard(type);
			}));
		}
		switch (type) {
			case YoldaDeck.PRAYER -> {
				java.util.Calendar cal = java.util.Calendar.getInstance();
				int m = cal.get(java.util.Calendar.HOUR_OF_DAY) * 60 + cal.get(java.util.Calendar.MINUTE);
				YoldaInfo.Prayer nx = YoldaInfo.next(YoldaInfo.prayers(ctx, false), m);
				return (nx == null) ? "Bulunduğun yere göre vakitler alınıyor…"
						: ("Sıradaki: " + nx.name() + " " + nx.time() + " · " + YoldaInfo.left(nx, m) + " kaldı");
			}
			case YoldaDeck.NEWS -> {
				List<YoldaInfo.News> nl = YoldaInfo.news(ctx, false);
				return nl.isEmpty() ? "Son dakika haberleri alınıyor…" : nl.get(0).title();
			}
			default -> {
				StringBuilder b = new StringBuilder();
				for (YoldaInfo.Rate r : YoldaInfo.rates(ctx, false)) {
					if (b.length() > 60) break;
					b.append((b.length() > 0) ? " · " : "").append(r.name()).append(' ').append(YoldaInfo.money(r.sell()));
				}
				return (b.length() == 0) ? "Dolar, euro ve altın alınıyor…" : b.toString();
			}
		}
	}

	// ---- Trafik ve spor ----

	private static final java.util.Map<String, YoldaTraffic.Eta> trafficEta = new java.util.HashMap<>();
	private static long trafficAskedAt, sportsAskedAt;

	@Nullable
	private String trafficDest(Context ctx, String key) {
		String s = prefs(ctx).getString(key, null);
		return ((s == null) || s.trim().isEmpty()) ? null : s.trim();
	}

	private String trafficLine() {
		Context ctx = requireContext();
		String h = trafficDest(ctx, "nav_home"), w = trafficDest(ctx, "nav_work");
		if ((h == null) && (w == null)) return "Navigasyon'da Ev ve İş adresini kaydet; süre burada görünür";
		long now = System.currentTimeMillis();
		if (!Double.isNaN(YoldaRadar.lat) && (now - trafficAskedAt > 10 * 60_000L)) {
			trafficAskedAt = now;
			me.aap.utils.app.App.get().execute(() -> {
				for (String d : new String[]{h, w}) {
					if (d == null) continue;
					try {
						YoldaTraffic.Eta e = YoldaTraffic.eta(d);
						if (e != null) synchronized (trafficEta) {
							trafficEta.put(d, e);
						}
					} catch (Throwable ignore) {
					}
				}
			}).onSuccess(v -> me.aap.utils.app.App.get().getHandler().post(() -> {
				if (!isAdded()) return;
				refreshCard(YoldaDeck.TRAFFIC);
				refreshCard(YoldaDeck.NAV); // süre gelince Yol kartı da dolar
			}));
		}
		YoldaTraffic.Eta e = (h != null) ? trafficEta.get(h) : null;
		return (e != null) ? ("Eve " + YoldaTraffic.text(e) + " · " + YoldaTraffic.note(e))
				: (YoldaTomTom.isEnabled(ctx) ? "Eve / işe süre hesaplanıyor (canlı trafik)" : "Eve / işe süre hesaplanıyor (trafik hariç)");
	}

	private String sportsLine() {
		Context ctx = requireContext();
		long now = System.currentTimeMillis();
		if (now - sportsAskedAt > 30 * 60_000L) {
			sportsAskedAt = now;
			Context app = ctx.getApplicationContext();
			me.aap.utils.app.App.get().execute(() -> {
				YoldaSports.matches(app, true);
			}).onSuccess(v -> me.aap.utils.app.App.get().getHandler().post(() -> {
				if (isAdded()) refreshCard(YoldaDeck.SPORTS);
			}));
		}
		List<YoldaSports.Match>[] ms = YoldaSports.matches(ctx, false);
		if (!ms[0].isEmpty()) return "Son: " + ms[0].get(0).line();
		return ms[1].isEmpty() ? "Süper Lig sonuçları alınıyor…" : ("Sıradaki: " + ms[1].get(0).line());
	}

	// ---- Son depremler ----

	private String quakeLine() {
		Context ctx = requireContext();
		YoldaQuake.refresh(ctx, () -> {
			if (isAdded()) refreshCard(YoldaDeck.QUAKE);
		});
		List<YoldaQuake.Quake> qs = YoldaQuake.cached();
		if (!YoldaQuake.loaded()) return "Son depremler alınıyor…";
		if (qs.isEmpty()) return "Son 24 saatte 300 km içinde 2,0 ve üzeri deprem yok";
		YoldaQuake.Quake big = qs.get(0);
		for (YoldaQuake.Quake q : qs) if (q.mag() > big.mag()) big = q;
		return "Son: " + YoldaQuake.line(qs.get(0), System.currentTimeMillis())
				+ ((big != qs.get(0)) ? (" · en büyük " + YoldaQuake.mag(big)) : "");
	}

	// ---- Medya ----

	private String mediaLine() {
		Context ctx = requireContext();
		if (!YoldaMedia.hasPermission(ctx)) return "Telefondaki videolar ve fotoğraflar · izin gerekli";
		List<YoldaMedia.Item> v = YoldaMedia.videosCached(ctx, 1); // arka planda sorgulanır (kart kurulumu beklemez)
		return v.isEmpty() ? "Telefonda video yok" : ("Son video: " + v.get(0).name() + (v.get(0).folder().isEmpty() ? "" : (" · " + v.get(0).folder())));
	}

	void askMediaPermission(MainActivityDelegate a) {
		a.getAppActivity().checkPermissions(YoldaMedia.permissions()).onCompletion((r, err) -> {
			YoldaMedia.VIDEOS.invalidate();
			YoldaMedia.PHOTOS.invalidate();
			if (isAdded()) refreshCard(YoldaDeck.MEDIA);
		});
	}

	/** Kutucuk: küçük resim arka planda yüklenir; videoda ▶ ve süre, fotoğrafta yalnız resim. */
	private View mediaTile(Context ctx, YoldaMedia.Item it, int size, boolean video, View.OnClickListener click) {
		FrameLayout f = new FrameLayout(ctx);
		GradientDrawable bg = new GradientDrawable();
		bg.setCornerRadius(dp(14));
		bg.setColor(0x33FFFFFF);
		YoldaGlass.paint(f, bg);
		f.setClipToOutline(true);
		ImageView iv = new ImageView(ctx);
		iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
		f.addView(iv, new FrameLayout.LayoutParams(-1, -1));
		if (video) {
			TextView d = text(ctx, "▶ " + YoldaMedia.dur(it.durMs()), 12, true, 0xFFFFFFFF);
			d.setPadding(dp(6), dp(2), dp(6), dp(2));
			GradientDrawable db = new GradientDrawable();
			db.setCornerRadius(dp(8));
			db.setColor(0x99000000);
			d.setBackground(db);
			FrameLayout.LayoutParams dl = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.START);
			dl.leftMargin = dl.bottomMargin = dp(6);
			f.addView(d, dl);
		}
		f.setClickable(true);
		f.setContentDescription((video ? "Video: " : "Fotoğraf: ") + it.name());
		f.setOnClickListener(click);
		Context app = ctx.getApplicationContext();
		me.aap.utils.function.CheckedSupplier<android.graphics.Bitmap, Throwable> job = () -> YoldaMedia.thumbnail(app, it.uri());
		me.aap.utils.app.App.get().execute(job).onSuccess(b -> me.aap.utils.app.App.get().getHandler().post(() -> {
			if (b != null) iv.setImageBitmap(b);
		}));
		return f;
	}

	/** Telefondaki videoyu Yolda'nın oynatıcısında aç. */
	void playLocalVideo(MainActivityDelegate a, YoldaMedia.Item it) {
		playItem(a, YoldaStations.video(a.getLib(), it));
	}

	void openPhoto(YoldaMedia.Item it) {
		CardPageFragment.openPhoto(getActivityDelegate(), it);
	}

	// ---- Podcast ----

	private String podcastLine() {
		List<YoldaPodcast.Show> s = YoldaPodcast.subscriptions(requireContext());
		return s.isEmpty() ? "Podcast ara, abone ol; son bölüm tek dokunuşla · sesle “X podcastini aç”"
				: (s.size() + " abonelik · " + s.get(0).name());
	}

	/** Podcast'in son bölümünü çal (bölümler RSS'ten, arka planda). */
	void playLatestEpisode(MainActivityDelegate a, YoldaPodcast.Show s) {
		YoldaStyle.toast(a.getContext(), s.name() + " · son bölüm açılıyor…");
		me.aap.utils.function.CheckedSupplier<List<YoldaPodcast.Episode>, Throwable> job = () -> YoldaPodcast.episodes(s.feed());
		me.aap.utils.app.App.get().execute(job).onCompletion((l, err) -> me.aap.utils.app.App.get().getHandler().post(() -> {
			if ((l == null) || l.isEmpty()) {
				YoldaStyle.toast(a.getContext(), s.name() + " bölümleri alınamadı");
				return;
			}
			playEpisode(a, s, l.get(0));
		}));
	}

	private void playEpisode(MainActivityDelegate a, YoldaPodcast.Show s, YoldaPodcast.Episode e) {
		playItem(a, YoldaStreamItem.createFile(a.getLib(), e.audio(), e.title(), false, s.art(), s.name(), e.durSec() * 1000));
	}

	/** Takvim izni (bir kez); verilince kart yenilenir. */
	void askCalendarPermission(MainActivityDelegate a) {
		a.getAppActivity().checkPermissions(android.Manifest.permission.READ_CALENDAR).onCompletion((r, err) -> {
			YoldaCalendar.CACHE.invalidate(); // izinle birlikte yeniden sorgula
			if (isAdded()) refreshCard(YoldaDeck.CALENDAR);
		});
	}

	private String calendarLine() {
		Context ctx = requireContext();
		if (!YoldaCalendar.hasPermission(ctx)) return "Bugünkü etkinlikler · izin gerekli";
		if (!YoldaCalendar.CACHE.loaded()) { // ilk açılış: sorgu arka planda
			YoldaCalendar.upcomingCached(ctx);
			return "Takvim yükleniyor…";
		}
		List<YoldaCalendar.Event> l = YoldaCalendar.upcomingCached(ctx);
		if (l.isEmpty()) return "Bugün ve yarın etkinlik yok";
		YoldaCalendar.Event e = l.get(0);
		return "Sıradaki: " + YoldaCalendar.when(e, System.currentTimeMillis()) + " " + e.title()
				+ (e.location().isEmpty() ? "" : (" · " + e.location()));
	}

	private String carCareLine() {
		Object[] n = YoldaCarCare.nearest(requireContext(), System.currentTimeMillis());
		return (n == null) ? "Muayene, sigorta, kasko, yağ değişimi tarihlerini gir; 7 gün kala hatırlatır"
				: ("En yakın: " + n[0] + " · " + YoldaCarCare.left((int) n[1]));
	}

	/** Hızlı mesaj kartının alt satırı: kime yanıt gider. */
	private String quickMsgLine() {
		YoldaMessages.Msg m = YoldaQuickMsg.replyTarget(YoldaMessages.last, System.currentTimeMillis());
		if (m != null) return "Dokununca " + m.sender() + " (" + m.app() + ") kişisine yanıt";
		String who = YoldaQuickMsg.arrivalNotice(requireContext());
		return (who != null) ? ("Varınca " + who + " için hatırlatacağım") : "Hazır cevap seç; kişiyi gönderirken seçersin";
	}

	/** Notlar kartının alt satırı: sıradaki hatırlatma ve not sayısı. */
	private String notesLine() {
		Context ctx = requireContext();
		List<YoldaNotes.Reminder> rl = YoldaNotes.reminders(ctx);
		int n = YoldaNotes.notes(ctx).size();
		String r = rl.isEmpty() ? "" : ("Sıradaki hatırlatma " + YoldaNotes.left(rl.get(0).due(), System.currentTimeMillis()) + " · ");
		return r + ((n == 0) ? "Sesle: “not al: lastikleri kontrol et”" : (n + " not"));
	}

	/** Şarj kartının alt satırı; konum biliniyorsa 30 dakikada bir arka planda en yakınları bulur. */
	private String chargerLine() {
		List<YoldaNearby.Spot> sl = NearbyFragment.lastChargers;
		double la = YoldaRadar.lat, lo = YoldaRadar.lon;
		if (!Double.isNaN(la) && (System.currentTimeMillis() - NearbyFragment.lastChargersAt > 30 * 60_000L)) {
			NearbyFragment.lastChargersAt = System.currentTimeMillis();
			double head = YoldaGuide.heading();
			YoldaRoute.Avoid av = YoldaRoute.avoid(requireContext());
			me.aap.utils.function.CheckedSupplier<List<YoldaNearby.Spot>, Throwable> job = () -> YoldaFar.byRoad(la, lo, head, av, YoldaNearby.find(la, lo, true, 10_000, 30));
			me.aap.utils.app.App.get().execute(job).onSuccess(l -> me.aap.utils.app.App.get().getHandler().post(() -> {
				NearbyFragment.lastChargers = l;
				if (isAdded()) refreshCard(YoldaDeck.CHARGER);
			}));
		}
		if (sl.isEmpty()) return Double.isNaN(la) ? "Konum bekleniyor · yakındaki istasyonlar" : "Yakındaki istasyonlar aranıyor…";
		YoldaNearby.Spot s = sl.get(0);
		return "En yakın: " + s.name() + " · " + YoldaPlaceSuggest.distance(s.meters()) + (s.info().isEmpty() ? "" : (" · " + s.info()));
	}

	private static long fuelAskedAt;

	/** Akaryakıt kartının alt satırı: seçili yakıtın fiyatı ve 100 km maliyeti; gerekirse arka planda yeniler. */
	private String fuelLine() {
		Context ctx = requireContext();
		long now = System.currentTimeMillis();
		if (now - fuelAskedAt > 10 * 60_000L) { // en fazla 10 dakikada bir sor (önbellek 6 saat)
			fuelAskedAt = now;
			Context app = ctx.getApplicationContext();
			YoldaFuel.Prices before = YoldaFuel.cached(app);
			YoldaFuelLocal.Local lb = YoldaFuelLocal.cached(app);
			me.aap.utils.function.CheckedSupplier<YoldaFuel.Prices, Throwable> job = () -> {
				YoldaFuelLocal.refresh(app, false); // bulunduğun il / ilçe
				return YoldaFuel.refresh(app, false);
			};
			me.aap.utils.app.App.get().execute(job).onSuccess(p -> {
				if ((p != null) && ((p != before) || !java.util.Objects.equals(lb, YoldaFuelLocal.cached(app)))) me.aap.utils.app.App.get().getHandler().post(() -> {
					if (isAdded()) refreshCard(YoldaDeck.FUEL);
				});
			});
		}
		YoldaFuel.Prices p = YoldaFuel.cached(ctx);
		if (p == null) return "Benzin, motorin ve LPG fiyatları alınıyor…";
		String ty = YoldaFuel.type(ctx);
		Object[] cur = YoldaFuelLocal.price(ctx, ty, p);
		YoldaFuelLocal.Local loc = YoldaFuelLocal.cached(ctx);
		return YoldaFuel.label(ty) + " " + YoldaFuel.money((double) cur[0]) + ((loc != null) ? (" · " + loc.province()) : "")
				+ " · 100 km ≈ " + YoldaFuel.money(YoldaFuel.cost(100_000, YoldaFuel.consumption(ctx), (double) cur[0]));
	}

	private String parkLine() {
		Context ctx = getContext();
		if (ctx == null) return "";
		double[] pk = YoldaRadar.park(ctx);
		if (pk == null) return "Kayıtlı park yeri yok · araçtan inince kendiliğinden kaydedilir";
		String when = new java.text.SimpleDateFormat("d MMM HH:mm", new java.util.Locale("tr")).format(new java.util.Date((long) pk[2]));
		return (Double.isNaN(YoldaRadar.lat) ? "Aracın kayıtlı" : ("Aracın " + YoldaDriveCore.distText(
				YoldaRadarCore.dist(YoldaRadar.lat, YoldaRadar.lon, pk[0], pk[1])) + " uzakta")) + " · " + when;
	}

	/** Eczane kartının alt yazısı: seçili il / ilçe. */
	private String radarSubtitle() {
		Context ctx = getContext();
		if (ctx == null) return "";
		if (!YoldaRadar.isEnabled(ctx)) return "Kapalı · radar ve hız uyarıları, park yeri, yolculuk geçmişi";
		if (!YoldaRadar.hasPermission(ctx)) return "Açık · konum izni gerekli";
		YoldaRadarCore.Ahead a = YoldaRadar.ahead;
		if (a != null) return "Önde " + a.cam().label().toLowerCase(new java.util.Locale("tr")) + ": "
				+ RadarFragment.meters(a.meters()) + ((YoldaRadar.limit > 0) ? (" · sınır\u00A0" + YoldaRadar.limit) : "");
		if (YoldaRadar.trip.isActive()) return "Bu yolculuk: " + YoldaDriveCore.distText(YoldaRadar.trip.meters())
				+ ((YoldaRadar.limit > 0) ? (" · sınır\u00A0" + YoldaRadar.limit) : "");
		if (!YoldaRadar.hasFix()) return "Açık · konum bekleniyor";
		int n = Double.isNaN(YoldaRadar.lat) ? 0
				: YoldaRadarCore.nearby(YoldaRadar.lat, YoldaRadar.lon, YoldaRadar.cams(), 10_000, 99).size();
		return "Açık · 10 km içinde " + n + " radar" + ((YoldaRadar.limit > 0) ? (" · sınır\u00A0" + YoldaRadar.limit) : "");
	}

	private String lastRadarSub;
	private long lastRadarRefresh;
	/** Radar durumu değişince kart yazısı (en çok 3 sn'de bir; yazı aynıysa hiç) yenilenir. */
	/** Rota havası geldi / değişti: hava kartı yeniden kurulur. */
	private final Runnable routeWeatherListener = () -> {
		if (isAdded()) refreshCard(YoldaDeck.WEATHER);
	};

	private final Runnable radarListener = () -> {
		if (!isAdded()) return;
		applyLight();
		if (isHidden()) return;
		boolean ahead = YoldaRadar.isEnabled(requireContext()) && (YoldaRadar.aheadMeters() >= 0);
		if (!phoneBuilt && (deck != null) && !editing && (ahead != this.aheadShown) && (deck.indexOf(YoldaDeck.RADAR) >= 0)) {
			this.aheadShown = ahead; // radar göründü / geçildi: kartın yüzü değişir
			refreshCard(YoldaDeck.RADAR);
		} else if (ahead) fillAhead();
		String s = radarSubtitle();
		long now = android.os.SystemClock.elapsedRealtime();
		if (s.equals(lastRadarSub) || (now - lastRadarRefresh < 2000)) return;
		lastRadarSub = s;
		lastRadarRefresh = now;
		// Kart yeniden kurulmaz (kurulunca titriyordu): yalnız alt yazı yerinde değişir
		java.lang.ref.WeakReference<TextView> w = this.radarSubView;
		TextView tv = (w != null) ? w.get() : null;
		// alçak kartta alt yazı gizli: yazmak bile kartı yeniden yerleştiriyordu
		if ((tv != null) && tv.isAttachedToWindow() && (tv.getVisibility() == View.VISIBLE)
				&& !android.text.TextUtils.equals(tv.getText(), s)) tv.setText(s);
	};

	@androidx.annotation.Nullable
	private java.lang.ref.WeakReference<TextView> radarSubView;
	@androidx.annotation.Nullable
	private java.lang.ref.WeakReference<View> radarUpdateView;

	/** Açık / Kapalı anahtarı (kartın içinde, başlığın sağında). */
	private View radarSwitch(Context ctx) {
		boolean on = YoldaRadar.isEnabled(ctx);
		View sw = YoldaStyle.toggleSwitch(ctx, on, 0xFFFFFFFF);
		// anahtar 60×34 görünür, dokunma alanı 60×48 (en az 48dp)
		FrameLayout hit = new FrameLayout(ctx);
		hit.addView(sw, new FrameLayout.LayoutParams(dp(60), dp(34), Gravity.CENTER));
		hit.setContentDescription("Radar uyarıları: " + (on ? "açık, kapatmak için dokun" : "kapalı, açmak için dokun"));
		hit.setClickable(true);
		hit.setOnClickListener(x -> {
			YoldaStyle.haptic(x);
			toggleRadar(ctx);
		});
		return hit;
	}

	private LinearLayout.LayoutParams switchLp() {
		LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(60), dp(48));
		lp.leftMargin = dp(10);
		return lp;
	}

	// ---- Kişiler kartı ----

	// ---- Navigasyon: Ev / İş ----

	/**
	 * Ev / İş düğmesi: kayıtlıysa ya da tahmin edildiyse dokun → rota; basılı tut → bulunduğun yeri kaydet.
	 * Hiç yoksa "Ev ekle": dokununca Navigasyon ekranı (adres yaz), basılı tutunca bulunduğun yer.
	 */
	private TextView placeChip(Context ctx, MainActivityDelegate a, String label, String key, @Nullable String dest, boolean guessed) {
		String text = (dest == null) ? (label + " ekle") : (guessed ? (label + " · tahmin") : label);
		TextView c = chipBtn(ctx, text, v -> {
			if (dest == null) {
				YoldaStyle.toast(ctx, "Adresi yaz ya da bulunduğun yerdeyken düğmeyi basılı tut");
				a.showFragment(R.id.yolda_nav_fragment);
			} else if (a.isCarActivityNotMirror() && !NavFragment.inAppMap(ctx)) {
				NavFragment.carNav(a, dest);
			} else {
				NavFragment.navigateTo(ctx, dest, false);
			}
		});
		c.setOnLongClickListener(v -> {
			if (Double.isNaN(YoldaRadar.lat)) {
				YoldaStyle.toast(ctx, "Konum henüz bilinmiyor");
				return true;
			}
			String here = String.format(java.util.Locale.ROOT, "%.6f,%.6f", YoldaRadar.lat, YoldaRadar.lon);
			prefs(ctx).edit().putString(key, here).apply();
			YoldaStyle.toast(ctx, label.replace("⌂ ", "") + " olarak kaydedildi: bulunduğun yer");
			refreshCard(YoldaDeck.NAV);
			return true;
		});
		c.setContentDescription(label.replace("⌂ ", "") + ((dest == null) ? ": kayıtlı değil" : guessed ? ": tahmin" : "")
				+ ". Basılı tut: bulunduğun yeri kaydet");
		return c;
	}

	// ---- YouTube kartı: izlediğin kanallar ----

	private List<String> ytChannels(Context ctx) {
		List<String> l = new ArrayList<>();
		String s = prefs(ctx).getString("yt_channels", "");
		for (String x : s.split("\u001E")) if (!x.trim().isEmpty()) l.add(x.trim());
		return l;
	}

	private void saveYtChannels(Context ctx, List<String> l) {
		prefs(ctx).edit().putString("yt_channels", String.join("\u001E", l)).apply();
	}

	// ---- TV / Radyo: kanal sırası ----

	/** Kanal şeridinin sonunda "Sırala" düğmesi. */
	private View withOrderButton(Context ctx, @Nullable View row, boolean radio) {
		return withActions(ctx, row, null, null, radio ? "Radyoları düzenle" : "Kanalları düzenle",
				() -> showOrderEditor(ctx, radio));
	}

	/** Sıralama: her satırda ▲ ▼; sıra kaydedilir, kart ve Kanallar ekranı bu sırayla gösterir. */
	private void showOrderEditor(Context ctx, boolean radio) {
		// Tek düzenleyici: Kanallar sayfasındaki "Düzenle" ile aynı pencere (sırala, favori, gizle)
		List<MediaLib.PlayableItem> target = radio ? radioChannels : tvChannels;
		if (target.isEmpty()) {
			YoldaStyle.toast(ctx, "Kanal listesi henüz yüklenmedi");
			return;
		}
		closeOverlay();
		overlay = YoldaChannelEditor.show(getActivityDelegate(), root, radio, target, () -> {
			YoldaChannelOrder.sort(target, YoldaChannelOrder.order(ctx), MediaLib.PlayableItem::getId);
			refreshCard(radio ? YoldaDeck.RADIO : YoldaDeck.TV);
		}, this::closeOverlay);
		railRefresh();
	}

	/**
	 * Sıralama penceresi (kanallar, kişiler, navigasyon kısayolları): ≡ tutup ya da satıra basılı tutup sürükle,
	 * ▲ ▼ ile taşı; isteğe bağlı 🗑 ile sil. Her değişiklikte {@code save} yeni sırayla çağrılır.
	 *
	 * @param canDelete null değilse: o öğe silinebilir mi (silinince listeden çıkar, save çağrılır)
	 */
	private <T> void orderEditor(Context ctx, String title, String hintTail, List<T> work,
															 java.util.function.Function<T, String> name, java.util.function.Consumer<List<T>> save,
															 @Nullable java.util.function.Predicate<T> canDelete) {
		orderEditor(ctx, title, hintTail, work, name, save, canDelete, null);
	}

	/**
	 * @param onName null değilse ada dokununca çağrılır (ör. adını değiştir); ikinci bağımsız değişkenle öğenin
	 *               yeni hali listeye konur.
	 */
	private <T> void orderEditor(Context ctx, String title, String hintTail, List<T> work,
															 java.util.function.Function<T, String> name, java.util.function.Consumer<List<T>> save,
															 @Nullable java.util.function.Predicate<T> canDelete,
															 @Nullable java.util.function.BiConsumer<T, java.util.function.Consumer<T>> onName) {
		FrameLayout panel = openOverlay(ctx, title, true);
		LinearLayout box = (LinearLayout) panel.getChildAt(0);
		TextView hint = text(ctx, "≡ tutup sürükle ya da ▲ ▼ ile taşı"
				+ ((canDelete != null) ? " · ✕ kaldırır" : "") + " · " + hintTail, 14, false, t.muted);
		hint.setPadding(dp(4), dp(4), 0, dp(6));
		box.addView(hint);
		RecyclerView rv = new RecyclerView(ctx);
		rv.setLayoutManager(new LinearLayoutManager(ctx));
		rv.setOverScrollMode(View.OVER_SCROLL_NEVER);
		box.addView(rv, new LinearLayout.LayoutParams(-1, 0, 1f));
		androidx.recyclerview.widget.ItemTouchHelper[] th = new androidx.recyclerview.widget.ItemTouchHelper[1];
		RecyclerView.Adapter<RecyclerView.ViewHolder> ad = new RecyclerView.Adapter<>() {
			@NonNull
			@Override
			public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
				LinearLayout r = new LinearLayout(ctx);
				r.setOrientation(LinearLayout.HORIZONTAL);
				r.setGravity(Gravity.CENTER_VERTICAL);
				r.setPadding(dp(4), dp(6), dp(6), dp(6));
				r.setLayoutParams(new RecyclerView.LayoutParams(-1, -2));
				return new RecyclerView.ViewHolder(r) {
				};
			}

			@android.annotation.SuppressLint("ClickableViewAccessibility")
			@Override
			public void onBindViewHolder(@NonNull RecyclerView.ViewHolder h, int i) {
				LinearLayout r = (LinearLayout) h.itemView;
				r.removeAllViews();
				T it = work.get(i);
				String nm = name.apply(it);
				// ≡ tutamak: basınca sürükleme başlar
				TextView grip = text(ctx, "≡", 26, true, t.muted);
				grip.setGravity(Gravity.CENTER);
				grip.setContentDescription("Sürükle: " + nm);
				grip.setOnTouchListener((v, e) -> {
					if (e.getActionMasked() == MotionEvent.ACTION_DOWN) th[0].startDrag(h);
					return false;
				});
				r.addView(grip, new LinearLayout.LayoutParams(dp(48), dp(48)));
				TextView n = text(ctx, (i + 1) + ".  " + nm, 16, i < 8, t.ink);
				n.setMaxLines(2); // dar ekranda "Kaldığın yer…" diye kesiliyordu
				n.setEllipsize(TextUtils.TruncateAt.END);
				if (onName != null) {
					n.setMinHeight(dp(48));
					n.setGravity(Gravity.CENTER_VERTICAL);
					n.setContentDescription("Adını değiştir: " + nm);
					n.setOnClickListener(v -> onName.accept(it, nw -> {
						int idx = h.getBindingAdapterPosition();
						if ((idx < 0) || (idx >= work.size())) return;
						work.set(idx, nw);
						notifyItemChanged(idx);
					}));
				}
				r.addView(n, new LinearLayout.LayoutParams(0, -2, 1f));
				LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(dp(48), dp(48));
				bl.leftMargin = dp(6);
				ImageView up = roundButton(ctx, R.drawable.yi_up, "Yukarı: " + nm, v -> {
					int idx = h.getBindingAdapterPosition();
					if (idx <= 0) return;
					YoldaChannelOrder.move(work, idx, -1);
					save.accept(work);
					keepScroll(rv);
					notifyItemMoved(idx, idx - 1);
					notifyItemRangeChanged(idx - 1, 2);
				});
				up.setAlpha((i == 0) ? 0.3f : 1f);
				r.addView(up, bl);
				ImageView dn = roundButton(ctx, R.drawable.yi_down, "Aşağı: " + nm, v -> {
					int idx = h.getBindingAdapterPosition();
					if ((idx < 0) || (idx >= work.size() - 1)) return;
					YoldaChannelOrder.move(work, idx, 1);
					save.accept(work);
					keepScroll(rv);
					notifyItemMoved(idx, idx + 1);
					notifyItemRangeChanged(idx, 2);
				});
				dn.setAlpha((i == work.size() - 1) ? 0.3f : 1f);
				r.addView(dn, bl);
				if (canDelete != null) {
					ImageView del = roundButton(ctx, R.drawable.yi_close, "Kaldır: " + nm, v -> {
						int idx = h.getBindingAdapterPosition();
						if ((idx < 0) || (idx >= work.size())) return;
						work.remove(idx);
						save.accept(work);
						notifyItemRemoved(idx);
						notifyItemRangeChanged(idx, work.size() - idx);
					});
					boolean ok = canDelete.test(it);
					del.setEnabled(ok);
					del.setAlpha(ok ? 1f : 0.15f);
					r.addView(del, bl);
				}
			}

			@Override
			public int getItemCount() {
				return work.size();
			}
		};
		rv.setAdapter(ad);
		th[0] = new androidx.recyclerview.widget.ItemTouchHelper(new androidx.recyclerview.widget.ItemTouchHelper.SimpleCallback(
				androidx.recyclerview.widget.ItemTouchHelper.UP | androidx.recyclerview.widget.ItemTouchHelper.DOWN, 0) {
			boolean moved;

			@Override
			public boolean onMove(@NonNull RecyclerView r, @NonNull RecyclerView.ViewHolder a, @NonNull RecyclerView.ViewHolder b) {
				int from = a.getBindingAdapterPosition(), to = b.getBindingAdapterPosition();
				if ((from < 0) || (to < 0)) return false;
				work.add(to, work.remove(from));
				ad.notifyItemMoved(from, to);
				moved = true;
				return true;
			}

			@Override
			public void onSwiped(@NonNull RecyclerView.ViewHolder vh, int dir) {
			}

			@Override
			public boolean isLongPressDragEnabled() {
				return true; // satıra basılı tutmak da sürükler
			}

			@Override
			public void onSelectedChanged(@Nullable RecyclerView.ViewHolder vh, int state) {
				super.onSelectedChanged(vh, state);
				if ((vh != null) && (state == androidx.recyclerview.widget.ItemTouchHelper.ACTION_STATE_DRAG)) {
					vh.itemView.setBackground(YoldaStyle.glass(ctx, t, 14));
					YoldaStyle.haptic(vh.itemView);
				}
			}

			@Override
			public void clearView(@NonNull RecyclerView r, @NonNull RecyclerView.ViewHolder vh) {
				super.clearView(r, vh);
				vh.itemView.setBackground(null);
				if (moved) {
					moved = false;
					save.accept(work);
					r.post(ad::notifyDataSetChanged); // sıra numaraları yenilensin
				}
			}
		});
		th[0].attachToRecyclerView(rv);
	}

	/** Satır taşınırken liste yerinde kalsın (en üstteki satır taşınınca liste onunla kayıyor, ilk satırlar kayboluyordu). */
	private static void keepScroll(RecyclerView rv) {
		if (!(rv.getLayoutManager() instanceof LinearLayoutManager lm)) return;
		int first = lm.findFirstVisibleItemPosition();
		View v = (first < 0) ? null : lm.findViewByPosition(first);
		if (v != null) lm.scrollToPositionWithOffset(first, lm.getDecoratedTop(v) - rv.getPaddingTop());
	}

	/** Kartın içeriği + sağında düzenle (✎) düğmesi. */
	private View withEditButton(Context ctx, View row, String desc, Runnable edit) {
		return withActions(ctx, row, null, null, desc, edit);
	}

	/**
	 * Kart kurulurken içerikten gelen eylemler: ekle (＋) ve düzenle (✎) başlık satırının sağında simge; Düzenle
	 * kipinde (karta basılı tutunca) ✎ sağ üstteki ✕'in altında.
	 */
	@Nullable
	private Runnable cardEdit, cardAdd;
	@Nullable
	private String cardEditDesc, cardAddDesc;

	/**
	 * Bütün kartlarda aynı: ekle (＋) ve düzenle (✎) başlık satırının sağında yazısız yuvarlak simge (kart
	 * kurulurken {@link #cardAdd} / {@link #cardEdit} ile iletilir).
	 */
	@Nullable
	private View withActions(Context ctx, @Nullable View row, @Nullable String addDesc, @Nullable Runnable add,
													 @Nullable String editDesc, @Nullable Runnable edit) {
		if (edit != null) {
			cardEdit = edit;
			cardEditDesc = editDesc;
		}
		if (add != null) {
			cardAdd = add;
			cardAddDesc = addDesc;
		}
		return row;
	}

	// ---- Tasarımı ayrı çizilen kartlar (tasarım: "Yolda · Yığın kartları") ----

	/** Bu kartlarda ortada tek bakış değeri yok: içerik kendi düzeninde (TV, Radyo, Hava, Navigasyon, Kişiler). */
	private static boolean designed(String type) {
		return YoldaDeck.TV.equals(type) || YoldaDeck.RADIO.equals(type) || YoldaDeck.WEATHER.equals(type)
				|| YoldaDeck.NAV.equals(type) || YoldaDeck.CALLS.equals(type);
	}

	/** Kartın içeriğine kalan yükseklik (dp): kart boyu − dolgu − başlık − (varsa) alt düğme satırı. */
	private int contentRoomDp(boolean bottomRow) {
		Fit fz = fit();
		android.content.res.Resources r = getResources();
		float fs = Math.max(1f, r.getConfiguration().fontScale);
		int h = Math.round(cardH / r.getDisplayMetrics().density) - fitSlackDp;
		int head = Math.max(fz.chip() + 8, Math.round((12 * 1.35f + fz.title() * 1.22f) * fs));
		bottomRow = bottomRow || specFooter; // şablonda alt düğme satırı
		if (noble()) head += 9; // vurgu çizgisi (sayılmıyordu: alçak kartta yol adı yarım kesiliyordu)
		return h - 2 * fz.pad() - head - 12 - (bottomRow ? (Math.max(48, fz.chipH()) + 12) : 0);
	}

	private LinearLayout vbox(Context ctx) {
		LinearLayout l = new LinearLayout(ctx);
		l.setOrientation(LinearLayout.VERTICAL);
		return l;
	}

	/** Kart içi yumuşak yüzey (satır, saat kutusu). */
	private android.graphics.drawable.Drawable softBg(int radiusDp) {
		GradientDrawable g = new GradientDrawable();
		g.setCornerRadius(dp(radiusDp));
		g.setColor(0x14FFFFFF);
		return YoldaGlass.wrapSoft(safeCtx(), g);
	}

	private static LinearLayout.LayoutParams topLp(int w, int h, int top) {
		LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(w, h);
		lp.topMargin = top;
		return lp;
	}

	/** Yuvarlak ▶ düğmesi: ana (açık dolgu) ya da ikincil (yarı saydam). */
	private TextView playDot(Context ctx, boolean main, int sizeDp, String desc, View.OnClickListener click) {
		TextView b = text(ctx, "▶", Math.max(12, Math.round(sizeDp * 0.32f)), true, main ? YoldaGlass.primaryInk(ctx, 0xFF1D1522) : 0xFFFFFFFF);
		b.setGravity(Gravity.CENTER);
		b.setIncludeFontPadding(false);
		b.setPadding(dp(3), 0, 0, 0);
		GradientDrawable g = new GradientDrawable();
		g.setShape(GradientDrawable.OVAL);
		g.setColor(main ? YoldaGlass.primary(ctx, 0xFFF5F2F6) : 0x1FFFFFFF);
		YoldaGlass.paint(b, g);
		b.setClickable(true);
		b.setContentDescription(desc);
		b.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			click.onClick(v);
		});
		pressEffect(b);
		return b;
	}

	@Nullable
	private static YoldaPlayHistory.Entry lastOf(Context ctx, String kind) {
		for (YoldaPlayHistory.Entry e : YoldaPlayHistory.all(ctx)) if (kind.equals(e.kind())) return e;
		return null;
	}

	@Nullable
	private static MediaLib.PlayableItem findChannel(List<MediaLib.PlayableItem> l, YoldaPlayHistory.Entry e) {
		for (MediaLib.PlayableItem pi : l) if (pi.getId().equals(e.id())) return pi;
		return YoldaStations.named(l, e.name(), MediaLib.PlayableItem::getName);
	}

	/** Kanal logosu kutusu (beyaz plaka); radyoda logo gelene dek radyo simgesi. */
	private View channelLogo(Context ctx, MediaLib.PlayableItem pi, int sizePx, boolean radio, View.OnClickListener click) {
		FrameLayout plate = (FrameLayout) imageTile(ctx, null, null, sizePx, true, pi.getName(), click);
		ImageView ph = (ImageView) plate.getChildAt(0);
		if (radio) ph.setImageResource(R.drawable.yi_live);
		loadItemIcon((ImageView) plate.getChildAt(1), ph, pi);
		return plate;
	}

	private void playChannel(MainActivityDelegate a, MediaLib.PlayableItem pi) {
		a.getBody().playItem(pi);
		if (!pi.isVideo()) YoldaNowPlaying.show(a);
	}

	/** Son izlenen / dinlenen: logo, ad, "Son izlenen · 4 dk önce", ▶. */
	private View lastChannelRow(Context ctx, MainActivityDelegate a, YoldaPlayHistory.Entry e,
															@Nullable MediaLib.PlayableItem pi, boolean radio) {
		LinearLayout r = hrow(ctx);
		r.setGravity(Gravity.CENTER_VERTICAL);
		r.setPadding(dp(12), dp(10), dp(12), dp(10));
		r.setBackground(softBg(16));
		View.OnClickListener go = v -> resumeEntry(a, e);
		int lh = radio ? 48 : 54, lw = radio ? 48 : 82;
		View logo = (pi != null) ? channelLogo(ctx, pi, dp(lh), radio, go)
				: imageTile(ctx, null, null, dp(lh), true, e.name(), go);
		r.addView(logo, new LinearLayout.LayoutParams(dp(lw), dp(lh)));
		LinearLayout t = vbox(ctx);
		t.setPadding(dp(12), 0, dp(8), 0);
		TextView nm = text(ctx, e.name(), lowFx ? 18 : 16, true, 0xFFFFFFFF);
		YoldaKit.shrinkable(nm);
		t.addView(nm);
		TextView sb = text(ctx, (radio ? "Son dinlenen · " : "Son izlenen · ")
				+ YoldaPlayHistory.ago(e.at(), System.currentTimeMillis()), lowFx ? 14 : 12, false, 0xA6FFFFFF);
		YoldaKit.shrinkable(sb);
		t.addView(sb);
		r.addView(t, new LinearLayout.LayoutParams(0, -2, 1f));
		r.addView(playDot(ctx, true, 48, "Aç: " + e.name(), go), new LinearLayout.LayoutParams(dp(48), dp(48)));
		r.setClickable(true);
		r.setOnClickListener(go);
		r.setContentDescription((radio ? "Son dinlenen: " : "Son izlenen: ") + e.name());
		pressEffect(r);
		return r;
	}

	/** TV kartı: son izlenen satırı, altında dört kanal logosu. */
	@Nullable
	private View tvCardContent(Context ctx, MainActivityDelegate a) {
		List<MediaLib.PlayableItem> picks = pickChannels(tvChannels);
		if (picks.isEmpty()) return null;
		int room = contentRoomDp(false);
		LinearLayout col = vbox(ctx);
		YoldaPlayHistory.Entry last = lastOf(ctx, "TV");
		MediaLib.PlayableItem lastPi = (last != null) ? findChannel(tvChannels, last) : null;
		boolean showLast = (last != null) && (room >= 150);
		if (showLast) col.addView(lastChannelRow(ctx, a, last, lastPi, false), new LinearLayout.LayoutParams(-1, -2));
		int gh = Math.max(48, Math.min(lowFx ? 64 : 56, room - (showLast ? 92 : 0) - 24));
		LinearLayout grid = hrow(ctx);
		int n = 0;
		for (MediaLib.PlayableItem pi : picks) {
			if (n >= 4) break;
			if (showLast && (pi == lastPi)) continue;
			LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(gh), 1f);
			if (n > 0) lp.leftMargin = dp(8);
			grid.addView(channelLogo(ctx, pi, dp(gh), false, v -> playChannel(a, pi)), lp);
			n++;
		}
		for (; n < 4; n++) { // az kanal: kutular yine dörtte bir genişlikte
			LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(gh), 1f);
			lp.leftMargin = dp(8);
			grid.addView(new View(ctx), lp);
		}
		col.addView(grid, topLp(-1, -2, showLast ? dp(10) : 0));
		if (room >= (showLast ? 92 : 0) + gh + 40) {
			TextView cap = text(ctx, "Sık izlenenler · dokun, aç", lowFx ? 14 : 12, false, 0x8CFFFFFF);
			col.addView(cap, topLp(-1, -2, dp(8)));
		}
		return col;
	}

	/** Radyo kartı: istasyon satırları (logo, ad, ▶); ilki son dinlenen. */
	@Nullable
	private View radioCardContent(Context ctx, MainActivityDelegate a) {
		List<MediaLib.PlayableItem> picks = pickChannels(radioChannels);
		if (picks.isEmpty()) return null;
		YoldaPlayHistory.Entry last = lastOf(ctx, "Radyo");
		MediaLib.PlayableItem lastPi = (last != null) ? findChannel(radioChannels, last) : null;
		List<MediaLib.PlayableItem> rows = new ArrayList<>();
		if (lastPi != null) rows.add(lastPi);
		for (MediaLib.PlayableItem pi : picks) if (!rows.contains(pi)) rows.add(pi);
		int rowH = lowFx ? 56 : 52;
		int max = Math.max(1, Math.min(4, (contentRoomDp(false) + 8) / (rowH + 8)));
		LinearLayout col = vbox(ctx);
		for (int i = 0; i < Math.min(max, rows.size()); i++) {
			MediaLib.PlayableItem pi = rows.get(i);
			View.OnClickListener play = v -> playChannel(a, pi);
			LinearLayout r = hrow(ctx);
			r.setGravity(Gravity.CENTER_VERTICAL);
			r.setPadding(dp(8), 0, dp(6), 0);
			r.setBackground(softBg(14));
			r.addView(channelLogo(ctx, pi, dp(40), true, play), new LinearLayout.LayoutParams(dp(40), dp(40)));
			TextView nm = text(ctx, pi.getName(), lowFx ? 17 : 15, true, 0xFFFFFFFF);
			YoldaKit.shrinkable(nm);
			nm.setPadding(dp(12), 0, dp(8), 0);
			r.addView(nm, new LinearLayout.LayoutParams(0, -2, 1f));
			r.addView(playDot(ctx, i == 0, 44, "Çal: " + pi.getName(), play), new LinearLayout.LayoutParams(dp(44), dp(44)));
			r.setClickable(true);
			r.setOnClickListener(play);
			r.setContentDescription(pi.getName() + ((i == 0) && (lastPi != null) ? ", son dinlenen" : ""));
			pressEffect(r);
			col.addView(r, topLp(-1, dp(rowH), (i > 0) ? dp(8) : 0));
		}
		return col;
	}

	/** Bugünün en yüksek / en düşük sıcaklığı: ayrıntılı tahmin varsa ondan, yoksa saatlik tahminden. */
	private static int[] hiLo(YoldaWeather.Now w) {
		YoldaWeather.Detail d = YoldaWeather.detailNow();
		if ((d != null) && !d.days().isEmpty()) return new int[]{d.days().get(0).max(), d.days().get(0).min()};
		int hi = w.temp(), lo = w.temp();
		for (YoldaWeather.Hour h : w.hours()) {
			hi = Math.max(hi, h.temp());
			lo = Math.min(lo, h.temp());
		}
		return new int[]{hi, lo};
	}

	/** Hava kartı: büyük sıcaklık, durum, en yüksek / en düşük; beş saatlik kutu; sürüş uyarısı. */
	@Nullable
	private View weatherCardContent(Context ctx, YoldaDeck.Card c) {
		YoldaWeather.Now w = weather;
		if (w == null) return null;
		int room = contentRoomDp(false);
		LinearLayout col = vbox(ctx);
		LinearLayout top = hrow(ctx);
		top.setGravity(Gravity.BOTTOM);
		TextView big = text(ctx, w.temp() + "°", (room >= 170) ? (lowFx ? 60 : 56) : 44, true, 0xFFFFFFFF);
		big.setIncludeFontPadding(false);
		big.setLetterSpacing(-0.04f);
		top.addView(big);
		LinearLayout side = vbox(ctx);
		side.setPadding(dp(14), 0, 0, dp(4));
		TextView cond = text(ctx, YoldaWeather.emojiNow(w.code()) + "  " + YoldaWeather.text(w.code()), lowFx ? 18 : 16, true, 0xFFFFFFFF);
		YoldaKit.shrinkable(cond);
		side.addView(cond);
		int[] hl = hiLo(w);
		TextView hlv = text(ctx, "En yüksek " + hl[0] + "° · en düşük " + hl[1] + "°", lowFx ? 14 : 13, false, 0xA6FFFFFF);
		YoldaKit.shrinkable(hlv);
		side.addView(hlv);
		top.addView(side, new LinearLayout.LayoutParams(0, -2, 1f));
		col.addView(top);
		int used = 70;
		if ((room >= 150) && (w.hours().size() > 1)) {
			LinearLayout hours = hrow(ctx);
			int n = 0;
			for (int i = 1; (i < w.hours().size()) && (n < 5); i++, n++) {
				YoldaWeather.Hour h = w.hours().get(i);
				LinearLayout b = vbox(ctx);
				b.setGravity(Gravity.CENTER);
				b.setPadding(0, dp(8), 0, dp(8));
				b.setBackground(softBg(14));
				TextView tm = text(ctx, h.time(), lowFx ? 13 : 12, false, 0xA6FFFFFF);
				tm.setGravity(Gravity.CENTER);
				YoldaKit.shrinkable(tm);
				b.addView(tm, new LinearLayout.LayoutParams(-1, -2));
				TextView tv = text(ctx, h.temp() + "°", lowFx ? 18 : 16, true, 0xFFFFFFFF);
				tv.setGravity(Gravity.CENTER);
				b.addView(tv, topLp(-1, -2, dp(2)));
				b.setContentDescription("Saat " + h.time() + ", " + h.temp() + " derece, " + YoldaWeather.text(h.code()));
				LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
				if (n > 0) lp.leftMargin = dp(6);
				hours.addView(b, lp);
			}
			col.addView(hours, topLp(-1, -2, dp(12)));
			used += 76;
		}
		String al = YoldaWeather.driveAlert(w);
		int aqi = YoldaWeather.aqiNow();
		TextView note = null;
		if (!al.isEmpty()) note = text(ctx, "⚠ " + al + " · dikkatli sür", lowFx ? 14 : 12, true, 0xFFFDBA74);
		else if (aqi >= 0) {
			note = text(ctx, "● Hava kalitesi " + YoldaWeather.aqiText(aqi).toLowerCase(new java.util.Locale("tr")) + " · " + aqi,
					lowFx ? 14 : 12, true, YoldaWeather.aqiColor(aqi));
		}
		if ((note != null) && (room >= used + 24)) {
			YoldaKit.shrinkable(note);
			col.addView(note, topLp(-1, -2, dp(10)));
		}
		col.setClickable(true);
		col.setOnClickListener(v -> open(c));
		return col;
	}

	/** Navigasyon kartı: Eve git / İşe git satırları (varsa süre ve trafik), kısayollar, "Nereye gidiyoruz?". */
	private View navCardContent(Context ctx, MainActivityDelegate a) {
		android.content.SharedPreferences np = prefs(ctx);
		String home = np.getString("nav_home", null), work = np.getString("nav_work", null);
		double[] g = ((home == null) || (work == null)) ? YoldaDriveCore.guessHomeWork(YoldaRadar.stopPoints(ctx),
				java.util.TimeZone.getDefault()) : null;
		String homeQ = (home != null) ? home : ((g != null) && !Double.isNaN(g[0])) ? String.format(java.util.Locale.ROOT,
				"%.6f,%.6f", g[0], g[1]) : null;
		String workQ = (work != null) ? work : ((g != null) && !Double.isNaN(g[2])) ? String.format(java.util.Locale.ROOT,
				"%.6f,%.6f", g[2], g[3]) : null;
		int room = contentRoomDp(false);
		// çok alçak ekranda 48 dp'lik satır karta sığmayıp düğmelerin altına taşıyordu: hedef alttaki düğmelerden seçilir
		if (specFooter && (room < 46)) return textBody(ctx, "Nereye gidiyoruz?", null, 0xFFFFFFFF, room);
		// büyük yazıda / alçak ekranda tek satıra bile 54 dp kalmıyordu (6 dp taşıyordu): en az 48 dp'ye iner
		int rowH = Math.min(lowFx ? 58 : 54, Math.max(48, room));
		if (bigCard()) rowH = Math.max(rowH, Math.min(72, (room + 8) / 2 - 8));
		boolean search = !specFooter && (room >= 2 * (rowH + 8) + 54); // şablonda arama altta düğme
		int fitRows = Math.max(1, (room - (search ? 58 : 0) + 8) / (rowH + 8));
		LinearLayout col = vbox(ctx);
		for (NavItem n : navItems(ctx)) {
			if (col.getChildCount() >= fitRows) break;
			String k = n.key();
			View r;
			if (k.equals("home")) r = navRow(ctx, a, "Eve git", "⌂ Ev", "nav_home", homeQ, (home == null) && (homeQ != null));
			else if (k.equals("work")) r = navRow(ctx, a, "İşe git", "İş", "nav_work", workQ, (work == null) && (workQ != null));
			else if (k.equals("park")) r = navRow(ctx, "🅿 Aracım", null, v -> YoldaRadar.walkToPark(ctx));
			else if (k.equals("search")) continue; // aşağıdaki arama satırı
			else {
				String d = n.label();
				r = navRow(ctx, d, null, v -> NavFragment.navigateTo(ctx, d, true));
			}
			col.addView(r, topLp(-1, dp(rowH), (col.getChildCount() > 0) ? dp(8) : 0));
		}
		if (search) {
			LinearLayout s = hrow(ctx);
			s.setGravity(Gravity.CENTER_VERTICAL);
			s.setPadding(dp(16), 0, dp(4), 0);
			GradientDrawable sg = new GradientDrawable();
			sg.setCornerRadius(dp(999));
			sg.setColor(0x14FFFFFF);
			sg.setStroke(Math.max(1, dp(1)), 0x24FFFFFF);
			YoldaGlass.paint(s, sg);
			ImageView si = new ImageView(ctx);
			si.setImageResource(R.drawable.yi_search);
			si.setImageTintList(ColorStateList.valueOf(0xB3FFFFFF));
			s.addView(si, new LinearLayout.LayoutParams(dp(20), dp(20)));
			TextView st = text(ctx, "Nereye gidiyoruz?", lowFx ? 16 : 14, false, 0xB3FFFFFF);
			YoldaKit.shrinkable(st);
			st.setPadding(dp(10), 0, dp(8), 0);
			s.addView(st, new LinearLayout.LayoutParams(0, -2, 1f));
			ImageView mic = new ImageView(ctx);
			mic.setImageResource(R.drawable.yi_mic);
			mic.setImageTintList(ColorStateList.valueOf(0xE6FFFFFF));
			int mp = dp(13);
			mic.setPadding(mp, mp, mp, mp);
			mic.setClickable(true);
			mic.setContentDescription("Sesle hedef söyle");
			mic.setOnClickListener(v -> {
				YoldaStyle.haptic(v);
				a.startVoiceAssistant();
			});
			pressEffect(mic);
			s.addView(mic, new LinearLayout.LayoutParams(dp(48), dp(48)));
			s.setClickable(true);
			s.setContentDescription("Hedef ara: nereye gidiyoruz?");
			s.setOnClickListener(v -> NavFragment.openSearch(a));
			pressEffect(s);
			col.addView(s, topLp(-1, dp(50), dp(12)));
		}
		return col;
	}

	/** Ev / İş satırı: kayıtlıysa "Eve git" (trafik notu ve süre), değilse "Ev ekle"; basılı tut: bulunduğun yeri kaydet. */
	private View navRow(Context ctx, MainActivityDelegate a, String go, String label, String key, @Nullable String dest,
											boolean guessed) {
		TextView chip = placeChip(ctx, a, label, key, dest, guessed); // tıklama ve basılı tutma davranışı aynı
		String title = (dest == null) ? (label.replace("⌂ ", "") + " ekle") : (guessed ? (go + " · tahmin") : go);
		YoldaTraffic.Eta e = ((dest != null) && !guessed) ? trafficEta.get(dest.trim()) : null;
		LinearLayout r = (LinearLayout) navRow(ctx, title, e, null);
		r.setOnClickListener(v -> chip.performClick());
		r.setOnLongClickListener(v -> chip.performLongClick());
		r.setContentDescription(chip.getContentDescription());
		return r;
	}

	private View navRow(Context ctx, String title, @Nullable YoldaTraffic.Eta e, @Nullable View.OnClickListener click) {
		LinearLayout r = hrow(ctx);
		r.setGravity(Gravity.CENTER_VERTICAL);
		r.setPadding(dp(14), 0, dp(14), 0);
		r.setBackground(softBg(14));
		TextView t = text(ctx, title, lowFx ? 17 : 15, true, 0xFFFFFFFF);
		YoldaKit.shrinkable(t);
		r.addView(t, new LinearLayout.LayoutParams(0, -2, 1f));
		if (e != null) {
			TextView nt = text(ctx, YoldaTraffic.note(e), lowFx ? 14 : 12, true, YoldaTraffic.noteColor(e));
			nt.setSingleLine(true);
			nt.setPadding(dp(8), 0, dp(10), 0);
			r.addView(nt);
			r.addView(text(ctx, e.minutes() + " dk", lowFx ? 22 : 20, true, 0xFFFFFFFF));
		}
		r.setClickable(true);
		if (click != null) r.setOnClickListener(click);
		r.setContentDescription(title);
		pressEffect(r);
		return r;
	}

	/** Kişiler kartı: en çok dört kişi yan yana (renkli yuvarlak, ad). */
	@Nullable
	private View callsCardContent(Context ctx, MainActivityDelegate a) {
		List<YoldaCalls.Contact> fav = YoldaCalls.favorites(ctx);
		if (fav.isEmpty()) return null;
		int room = contentRoomDp(true);
		int ts = Math.max(44, Math.min(wideCard() ? 92 : lowFx ? 56 : 52, room - (wideCard() ? 52 : 40)));
		LinearLayout grid = hrow(ctx);
		grid.setGravity(Gravity.TOP);
		for (int i = 0; i < 4; i++) {
			LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
			if (i > 0) lp.leftMargin = dp(8);
			if (i >= fav.size()) {
				grid.addView(new View(ctx), lp);
				continue;
			}
			View cell = contactTile(ctx, a, fav.get(i), dp(ts));
			cell.setPadding(dp(4), dp(10), dp(4), dp(10));
			cell.setBackground(softBg(wideCard() ? 26 : 16));
			grid.addView(cell, lp);
		}
		return grid;
	}

	/** Kişiler kartının ana düğmesi: son aranan (yoksa ilk) kişiyi ara; yanında "Tümü". */
	@Nullable
	private View callsPrimary(Context ctx, MainActivityDelegate a) {
		List<YoldaCalls.Contact> fav = YoldaCalls.favorites(ctx);
		if (fav.isEmpty()) return null;
		YoldaCalls.Contact who = YoldaCalls.lastFavorite(ctx);
		if (who == null) who = fav.get(0);
		YoldaCalls.Contact w = who;
		LinearLayout row = hrow(ctx);
		row.setGravity(Gravity.CENTER_VERTICAL);
		TextView go = primaryPill(ctx, "📞  Ara · " + w.name().split("\\s+")[0], w.name() + " ara", v -> {
			YoldaStyle.toast(ctx, w.name() + " aranıyor");
			YoldaCalls.call(a, w);
		});
		row.addView(go, new LinearLayout.LayoutParams(0, -1, 1f));
		TextView all = chipBtn(ctx, "Tümü", v -> a.showFragment(R.id.yolda_contacts_fragment));
		all.setContentDescription("Bütün kişiler");
		LinearLayout.LayoutParams al = new LinearLayout.LayoutParams(-2, -1);
		al.leftMargin = dp(8);
		row.addView(all, al);
		return row;
	}

	// ---- Kart şablonu (tasarım: "Yolda iç sayfa tasarımları" · Yığın 01–33) ----
	// Her kart aynı iskelette: başlıkta etiket (canlı bilgi) ve ad, sağda ＋ / ✎ ya da ›; ortada kartın asıl
	// bilgisi; altta en çok iki tam yazılı düğme (ana: açık dolgu, ikincil: cam).

	/** Kartın alt düğmesi: ana (açık dolgu) ya da ikincil (cam); label null: yalnız simge. */
	private record Act(@Nullable String label, @DrawableRes int icon, boolean main, String desc, View.OnClickListener click) {
	}

	/** Kartın yüzü: etiket, gövde, alt düğmeler. */
	private static final class Spec {
		@Nullable
		CharSequence tag;
		@Nullable
		View body;
		final List<Act> acts = new ArrayList<>();
		/** Başlıksız, bütün kartı dolduran gövde. */
		boolean hero;
		/** Kartın zeminini değiştirir (kapak, gökyüzü). */
		@Nullable
		java.util.function.Consumer<FrameLayout> dress;

		Spec(@Nullable CharSequence tag) {
			this.tag = tag;
		}

		Spec act(@Nullable String label, @DrawableRes int icon, boolean main, String desc, View.OnClickListener click) {
			if (acts.size() < 3) acts.add(new Act(label, icon, main, desc, click));
			return this;
		}
	}

	/** Şablon kurulurken alt düğme satırı var mı (gövdeye kalan yer buna göre hesaplanır). */
	private boolean specFooter;

	/** Gövdeye kalan yükseklik (dp); alt düğmeler gövdeden önce eklenmiş olmalı. */
	private int room(Spec s) {
		specFooter = !s.acts.isEmpty();
		return contentRoomDp(specFooter);
	}

	private static String up(String s) {
		return s.toUpperCase(new java.util.Locale("tr"));
	}

	private static String mmss(long ms) {
		long s = Math.max(0, ms / 1000);
		return (s >= 3600) ? String.format(java.util.Locale.ROOT, "%d:%02d:%02d", s / 3600, (s / 60) % 60, s % 60)
				: String.format(java.util.Locale.ROOT, "%d:%02d", s / 60, s % 60);
	}

	private static String geo(double lat, double lon) {
		return String.format(java.util.Locale.ROOT, "%.6f,%.6f", lat, lon);
	}

	// ---- dolu kartlar (tasarım "Yolda Mercekli Liquid 2"): başlık yok, asıl bilgi bütün kartı doldurur ----

	/** Kart geniş mi (araç / yatay): büyük yazılar ve yan yana düzen. */
	private boolean wideCard() {
		return cardW >= dp(440);
	}

	/** Yazılar ve satırlar büyüyebilir mi: yatayda (araç) dar çalışma alanındaki kart da sayılır. */
	private boolean bigCard() {
		return wideCard() || (soloDeck() && (cardW >= dp(370)));
	}

	/** Kurulan kartın kendi rengi (ana düğmesi bu renkte); 0: temanın rengi. */
	private int cardTone;

	/** Kartın ana düğme rengi: iki renginin arası; asil ve soluk temada temanın rengi kalır. */
	private int toneOf(Look lk) {
		if (noble() || !YoldaGlass.liquid(safeCtx())) return 0;
		return mix(lk.c1(), lk.c2(), 0.42f);
	}

	private void paintMain(Context ctx, View v, GradientDrawable g, int classic) {
		if ((cardTone != 0) && YoldaGlass.liquid(ctx)) {
			YoldaGlass.paintMain(v, g, cardTone);
			return;
		}
		g.setColor(YoldaGlass.primary(ctx, classic));
		YoldaGlass.paint(v, g);
	}

	private int mainInk(Context ctx, int classic) {
		return ((cardTone != 0) && YoldaGlass.liquid(ctx)) ? 0xFFFFFFFF : YoldaGlass.primaryInk(ctx, classic);
	}

	/** Dolu kartta gövdeye kalan yükseklik (dp): başlık yok, yalnız dolgu ve (varsa) alt düğmeler. */
	private int heroRoom(boolean footer) {
		Fit fz = fit();
		int h = Math.round(cardH / getResources().getDisplayMetrics().density) - fitSlackDp;
		return h - 2 * fz.pad() - (footer ? (Math.max(48, fz.chipH()) + 10) : 0) - 2;
	}

	/** Yuvarlak oynatıcı düğmesi; ana olan kartın renginde ve daha geniş. */
	private ImageView heroCtl(Context ctx, @DrawableRes int icon, String desc, boolean main, int hdp, View.OnClickListener click) {
		ImageView b = new ImageView(ctx);
		b.setImageResource(icon);
		b.setImageTintList(ColorStateList.valueOf(main ? mainInk(ctx, 0xFF3A1A2C) : 0xFFFFFFFF));
		b.setScaleType(ImageView.ScaleType.FIT_CENTER);
		int p = Math.round(dp(hdp) * (main ? 0.28f : 0.31f));
		b.setPadding(p, p, p, p);
		GradientDrawable g = new GradientDrawable();
		g.setCornerRadius(dp(999));
		if (main) paintMain(ctx, b, g, 0xFFF6F1F4);
		else {
			g.setColor(onPicture ? 0x2EFFFFFF : 0x1FFFFFFF);
			g.setStroke(Math.max(1, dp(1)), onPicture ? 0x3DFFFFFF : 0x2EFFFFFF);
			if (onPicture) b.setBackground(g);
			else YoldaGlass.paint(b, g);
		}
		b.setContentDescription(desc);
		b.setClickable(true);
		b.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			click.onClick(v);
		});
		pressEffect(b);
		return b;
	}

	private static final String[][] MUSIC_MOODS = {{"Türkçe pop", "türkçe pop"}, {"Yolculuk", "yolculuk şarkıları"},
			{"Akustik", "akustik türkçe"}, {"Rock", "türkçe rock"}};

	/** Müzik kartındaki şarkının kapağı (zemin ışığı da bu renkte); kapak yoksa null. */
	@Nullable
	private YoldaArt.Art heroArt;
	/** Kapak / gökyüzü üstündeki düğme: cam değil düz yarı saydam (mercekli cam, kartın değil ekranın zeminini gösterir). */
	private boolean onPicture;

	/**
	 * Müzik kartı: kapak bütün kartı doldurur; altta ad, sanatçı, sesle dalgalanan ilerleme çizgisi ve geri / çal / ileri.
	 * Çalan şarkı varsa onu izler (saniyede bir, kart yeniden kurulmadan); yoksa son çalanı, o da yoksa tür seçimini gösterir.
	 */
	private Spec heroMusic(Context ctx, MainActivityDelegate a, int room) {
		List<YtMusic.Track> rec = MusicFragment.recent(ctx);
		boolean wide = wideCard();
		boolean chips = room >= (rec.isEmpty() ? (wide ? 236 : 320) : (wide ? 320 : 460)); // çalan varken yer kapağın
		int chipDp = 54, left = room - (chips ? (chipDp + 14) : 0);
		float ts = Math.max(1f, YoldaStyle.textScale(ctx) * ctx.getResources().getConfiguration().fontScale);
		boolean label = left >= 190;
		int texts = Math.round((label ? 22 : 0) * ts + 40 + 25 * ts + 30);
		int ctl = wide ? Math.max(48, Math.min(66, (left - texts - 26))) : 60;
		int bottom = texts + ctl + 14 + 10; // yazılar ve düğmeler
		int free = left - bottom;

		TextView src = text(ctx, "YouTube Music", 15, false, 0xE6FFFFFF);
		YoldaKit.shrinkable(src);
		if (!label) src.setVisibility(View.GONE);
		TextView title = text(ctx, "", wide ? 32 : 28, true, 0xFFFFFFFF);
		title.setMaxLines(1);
		title.setEllipsize(TextUtils.TruncateAt.END);
		title.setIncludeFontPadding(false);
		title.setGravity(Gravity.CENTER_VERTICAL);
		androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(title, 17, wide ? 32 : 28, 1,
				android.util.TypedValue.COMPLEX_UNIT_SP);
		TextView artist = text(ctx, "", 17, false, 0xE6FFFFFF);
		artist.setSingleLine(true);
		artist.setEllipsize(TextUtils.TruncateAt.END);
		me.aap.fermata.ui.view.YoldaSeekLine track = homeSeek(ctx, a);
		track.setBubble(null); // süre iki ucunda yazıyor
		LinearLayout times = hrow(ctx);
		times.setGravity(Gravity.CENTER_VERTICAL);
		TextView t0 = text(ctx, "", 13, false, 0xE6FFFFFF), t1 = text(ctx, "", 13, false, 0xE6FFFFFF);
		times.addView(t0);
		LinearLayout.LayoutParams wl = new LinearLayout.LayoutParams(0, -1, 1f);
		wl.leftMargin = wl.rightMargin = dp(4);
		times.addView(track, wl);
		times.addView(t1);
		ImageView note = new ImageView(ctx); // kapak yokken
		note.setImageResource(R.drawable.yi_music);
		note.setImageTintList(ColorStateList.valueOf(0x8CFFFFFF));
		note.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);

		var cb = a.getMediaSessionCallback();
		int[] cur = {-1}; // çalan şarkının listedeki yeri; -1: kartın şarkısı çalmıyor
		onPicture = true;
		ImageView play = heroCtl(ctx, R.drawable.yi_play, "Çal", true, ctl + 14, v -> {
			if (cur[0] >= 0) {
				if (cb.isPlaying()) cb.onPause();
				else YoldaNowPlaying.togglePlay(a);
			} else if (rec.isEmpty()) MusicFragment.playQuery(a, MUSIC_MOODS[0][1]);
			else MusicFragment.playTracks(a, rec, 0);
		});
		LinearLayout ctls = hrow(ctx);
		ctls.setGravity(Gravity.CENTER);
		ctls.setClipChildren(false);
		ctls.addView(heroCtl(ctx, R.drawable.yi_prev, "Önceki şarkı", false, ctl, v -> {
			if (cur[0] >= 0) cb.onSkipToPrevious();
			else if (!rec.isEmpty()) MusicFragment.playTracks(a, rec, rec.size() - 1);
		}), new LinearLayout.LayoutParams(dp(ctl), dp(ctl)));
		LinearLayout.LayoutParams pl = new LinearLayout.LayoutParams(dp((ctl + 14) * 1.22f), dp(ctl + 14));
		pl.leftMargin = pl.rightMargin = dp(wide ? 22 : 14);
		ctls.addView(play, pl);
		ctls.addView(heroCtl(ctx, R.drawable.yi_next, "Sonraki şarkı", false, ctl, v -> {
			if (cur[0] >= 0) cb.onSkipToNext();
			else if (!rec.isEmpty()) MusicFragment.playTracks(a, rec, Math.min(1, rec.size() - 1));
		}), new LinearLayout.LayoutParams(dp(ctl), dp(ctl)));
		onPicture = false;

		YoldaCover[] back = {null};
		String[] shown = {null};
		heroArt = null;
		YoldaRecord disc = YoldaMetal.on(ctx) ? new YoldaRecord(ctx, a.isCarActivity()) : null; // metal: kapak plağın ortasında
		java.util.function.Consumer<YoldaArt.Art> show = art -> {
			heroArt = art;
			if (disc != null) {
				disc.set(art);
				note.setVisibility(View.GONE);
			} else note.setVisibility((art == null) ? View.VISIBLE : View.INVISIBLE);
			if (back[0] != null) back[0].set(art);
			if (list != null) updateGlow();
		};
		Runnable fillIn = () -> {
			YoldaArt.refresh(a);
			String now = YoldaNowPlaying.isStopped(cb) ? null : YoldaNowPlaying.titleOf(cb);
			int at = -1;
			for (int i = 0; (now != null) && (i < rec.size()); i++) if (YoldaNowPlaying.isSong(now, rec.get(i).title())) {
				at = i;
				break;
			}
			cur[0] = at;
			YtMusic.Track tr = rec.isEmpty() ? null : rec.get(Math.max(0, at));
			String id = (tr == null) ? "" : tr.url();
			if (!id.equals(shown[0])) {
				shown[0] = id;
				title.setText((tr == null) ? "Müzik" : tr.title());
				artist.setText((tr == null) ? "Bir tür seç, hemen çalsın" : tr.artist());
				if ((tr == null) || (tr.thumb() == null) || tr.thumb().isEmpty()) show.accept(null);
				else YoldaArt.load(a, String.valueOf(MusicFragment.bigThumb(tr.thumb())), art -> { // eskisi yenisine karışır
					if (isAdded() && id.equals(shown[0])) show.accept(art);
				});
			}
			boolean on = (at >= 0) && cb.isPlaying();
			src.setText((at >= 0) ? "Şimdi çalıyor" : (tr != null) ? "Son çalan" : "YouTube Music");
			play.setImageResource(on ? R.drawable.yi_pause : R.drawable.yi_play);
			play.setContentDescription(on ? "Duraklat" : "Çal");
			if (disc != null) disc.setLive(on);
			long dur = (tr == null) ? 0 : tr.durationSec() * 1000L, pos = (at >= 0) ? YoldaNowPlaying.positionOf(cb) : 0;
			times.setVisibility((tr == null) ? View.INVISIBLE : View.VISIBLE);
			track.setSeekable((at >= 0) && (dur > 0));
			track.setProgress((dur > 0) ? Math.min(1f, pos / (float) dur) : 0f);
			t0.setText((tr == null) ? "" : mmss((dur > 0) ? Math.min(pos, dur) : pos));
			t1.setText((dur > 0) ? mmss(dur) : "");
		};
		fillIn.run();
		Runnable tick = new Runnable() {
			@Override
			public void run() {
				if (!isAdded() || !track.isAttachedToWindow()) return;
				if (!isHidden() && track.isShown()) fillIn.run();
				track.postDelayed(this, 1000);
			}
		};
		track.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
			@Override
			public void onViewAttachedToWindow(@NonNull View v) {
				v.removeCallbacks(tick);
				v.post(tick);
			}

			@Override
			public void onViewDetachedFromWindow(@NonNull View v) {
				v.removeCallbacks(tick);
			}
		});

		LinearLayout col = vbox(ctx);
		col.setClipChildren(false);
		FrameLayout top = new FrameLayout(ctx); // kapağın göründüğü yer; dokununca Müzik sayfası
		if (free >= 64) {
			top.addView(note, new FrameLayout.LayoutParams(dp(Math.min(120, free - 16)), dp(Math.min(120, free - 16)), Gravity.CENTER));
			top.setClickable(true);
			top.setContentDescription("Çalanın kapağı");
			top.setOnClickListener(v -> { // çalan şarkının kapağı oynatıcıyı, yoksa Müzik sayfasını açar
				if (cur[0] >= 0) YoldaNowPlaying.open(a);
				else a.showFragment(R.id.yolda_music);
			});
			if ((disc != null) && !wide) top.addView(disc, new FrameLayout.LayoutParams(-1, -1));
		}
		col.addView(top, new LinearLayout.LayoutParams(-1, 0, 1f));
		col.addView(src);
		col.addView(title, topLp(-1, dp(38), dp(2)));
		col.addView(artist);
		LinearLayout.LayoutParams tmr = topLp(-1, dp(44), -dp(8)); // yer 20 dp, dokunma alanı 44
		tmr.bottomMargin = -dp(12);
		col.addView(times, tmr);
		col.addView(ctls, topLp(-1, dp(ctl + 14), dp(8)));
		if (chips) {
			LinearLayout cr = hrow(ctx);
			onPicture = true;
			for (int i = 0; i < 3; i++) {
				String q = MUSIC_MOODS[i][1];
				LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -1, 1f);
				if (i > 0) lp.leftMargin = dp(8);
				View cell = chipCell(ctx, (i > 0) ? MUSIC_MOODS[i][0] : "Pop", false, v -> MusicFragment.playQuery(a, q));
				if (cell instanceof TextView ct) { // araçta plağın yanında dar kalınca "Yolculu / k" diye bölünüyordu
					ct.setPadding(dp(4), 0, dp(4), 0);
					YoldaKit.shrinkable(ct);
				}
				cr.addView(cell, lp);
			}
			onPicture = false;
			col.addView(cr, topLp(-1, dp(chipDp), dp(14)));
		}
		Spec s = new Spec(null);
		s.hero = true;
		s.body = col;
		int pad = fit().pad();
		if (disc != null) {
			if (wide) { // geniş kart: yazılar ve düğmeler solda, plak sağda
				LinearLayout two = hrow(ctx);
				two.setClipChildren(false);
				two.setGravity(Gravity.CENTER_VERTICAL);
				two.addView(col, new LinearLayout.LayoutParams(0, -1, 1f));
				int side = Math.min(dp(room), Math.round(cardW * 0.44f));
				two.addView(disc, new LinearLayout.LayoutParams(side, side));
				s.body = two;
			}
			return s;
		}
		s.dress = f -> {
			back[0] = YoldaCover.on(f, YoldaGlass.liquid(ctx) ? YoldaGlass.CARD_RADIUS : 26, YoldaCover.HERO)
					.textFrom((pad + free - 6) / (float) (room + 2 * pad));
			back[0].set(heroArt);
		};
		return s;
	}

	/** Yol kartı (Ev / İş süresi biliniyorsa): dakika, varış saati, yol çizgisi, km ve trafik, "Yola çık". */
	@Nullable
	private Spec heroNav(Context ctx, MainActivityDelegate a) {
		trafficLine(); // süre bayatsa arka planda tazelenir
		String hd = trafficDest(ctx, "nav_home"), wd = trafficDest(ctx, "nav_work");
		YoldaTraffic.Eta he = (hd != null) ? trafficEta.get(hd) : null, we = (wd != null) ? trafficEta.get(wd) : null;
		int hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY);
		boolean work = (we != null) && ((he == null) || (hour < 12)); // sabah işe, sonra eve
		YoldaTraffic.Eta e = work ? we : he;
		String dest = work ? wd : hd;
		int room = heroRoom(true);
		if ((e == null) || (room < 150)) return null;
		Spec s = new Spec(null);
		s.hero = true;
		s.act("Yola çık", R.drawable.yi_nav, true, work ? "İşe yol tarifi" : "Eve yol tarifi", v -> NavFragment.navigateTo(ctx, dest, false));
		s.act(null, R.drawable.yi_mic, false, "Sesle hedef söyle", v -> a.startVoiceAssistant());
		s.act(null, R.drawable.yi_search, false, "Hedef ara: nereye gidiyoruz?", v -> NavFragment.openSearch(a));
		String arrive = new java.text.SimpleDateFormat("HH:mm", java.util.Locale.ROOT)
				.format(new java.util.Date(System.currentTimeMillis() + e.minutes() * 60_000L));
		boolean wide = wideCard();
		LinearLayout col = vbox(ctx);
		LinearLayout top = hrow(ctx);
		top.setGravity(Gravity.TOP);
		LinearLayout l = vbox(ctx);
		l.addView(text(ctx, work ? "İşe yol" : "Eve yol", 17, false, 0xD9FFFFFF));
		LinearLayout mr = hrow(ctx);
		mr.setGravity(Gravity.BOTTOM);
		int bs = (wide && (room >= 210)) ? 78 : 58;
		boolean hours = e.minutes() >= 60; // "1:35 saat"
		TextView m = text(ctx, hours ? String.format(java.util.Locale.ROOT, "%d:%02d", e.minutes() / 60, e.minutes() % 60)
				: String.valueOf(e.minutes()), bs, true, 0xFFFFFFFF);
		m.setIncludeFontPadding(false);
		m.setLetterSpacing(-0.04f);
		m.setSingleLine(true);
		mr.addView(m);
		TextView u = text(ctx, hours ? (wide ? "saat" : "sa") : wide ? "dakika" : "dk", wide ? 24 : 20, true, 0xFFFFFFFF);
		u.setIncludeFontPadding(false);
		u.setSingleLine(true);
		u.setPadding(dp(10), 0, 0, dp(bs * 0.14f));
		mr.addView(u);
		l.addView(mr);
		top.addView(l, new LinearLayout.LayoutParams(0, -2, 1f));
		LinearLayout r = vbox(ctx);
		TextView vl = text(ctx, "Varış", 16, false, 0xD9FFFFFF), vt = text(ctx, arrive, wide ? 34 : 26, true, 0xFFFFFFFF);
		vl.setGravity(Gravity.END);
		vt.setGravity(Gravity.END);
		vt.setIncludeFontPadding(false);
		r.addView(vl, new LinearLayout.LayoutParams(-1, -2));
		r.addView(vt, new LinearLayout.LayoutParams(-2, -2));
		top.addView(r);
		col.addView(top);
		View rb = new View(ctx); // yolun göründüğü yer
		col.addView(rb, new LinearLayout.LayoutParams(-1, 0, 1f));
		LinearLayout b = hrow(ctx);
		String note = YoldaTraffic.note(e);
		TextView km = text(ctx, "", 17, false, 0xE6FFFFFF);
		km.setText(withTail(String.format(new java.util.Locale("tr"), (e.km() < 10) ? "%.1f km" : "%.0f km", e.km()), note, YoldaTraffic.noteColor(e)));
		YoldaKit.shrinkable(km);
		b.addView(km, new LinearLayout.LayoutParams(0, -2, 1f));
		String rt = radarAheadText();
		if (rt != null) {
			TextView rd = text(ctx, rt, 17, true, 0xFFFDBA74);
			rd.setSingleLine(true);
			b.addView(rd);
		}
		col.addView(b);
		s.dress = roadDress(ctx, a, true, 0);
		col.setContentDescription((work ? "İşe " : "Eve ") + e.minutes() + " dakika, varış " + arrive + ", " + note);
		s.body = col;
		return s;
	}

	/** Hava kartı: çok büyük sıcaklık, hava resmi (dokun: sesli), altta saatler. Rota havası varken eski düzen. */
	@Nullable
	private Spec heroWeather(Context ctx, YoldaDeck.Card c, YoldaWeather.Now w) {
		int room = heroRoom(false);
		if (room < 200) return null;
		boolean wide = wideCard(), night = YoldaWeather.nightNow();
		int n = Math.min(wide ? 6 : 4, w.hours().size() - 1);
		int hh = (n >= 3) ? Math.max(92, Math.min(138, Math.round(room * 0.42f))) : 0;
		int top = room - ((hh > 0) ? (hh + 14) : 0);
		// büyük yazı ayarında satırlar da büyür: uyarı satırı alttaki saatlerin üstünde yarım kesiliyordu
		int fit = Math.round(top / Math.max(1f, getResources().getConfiguration().fontScale * YoldaStyle.textScale(ctx)));
		int[] hl = hiLo(w);
		String al = YoldaWeather.driveAlert(w);
		LinearLayout col = vbox(ctx);
		LinearLayout tr = hrow(ctx);
		LinearLayout l = vbox(ctx);
		l.setGravity(Gravity.CENTER_VERTICAL);
		if (!w.place().isEmpty() && (fit >= 116)) {
			TextView pl = text(ctx, w.place(), 17, false, 0xE6FFFFFF);
			pl.setSingleLine(true);
			pl.setEllipsize(TextUtils.TruncateAt.END);
			l.addView(pl);
		}
		TextView big = text(ctx, w.temp() + "°", (fit >= 162) ? 92 : (fit >= 142) ? 72 : (fit >= 92) ? 54 : 40, false, 0xFFFFFFFF);
		big.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
		big.setIncludeFontPadding(false);
		big.setSingleLine(true);
		l.addView(big);
		String cond = al.isEmpty() ? (YoldaWeather.text(w.code()) + " · " + hl[0] + "° / " + hl[1] + "°") : ("⚠ " + al);
		TextView cv = text(ctx, cond, wide ? 19 : 17, true, al.isEmpty() ? 0xFFFFFFFF : 0xFFFDBA74);
		YoldaKit.shrinkable(cv);
		l.addView(cv, topLp(-1, -2, dp(4)));
		tr.addView(l, new LinearLayout.LayoutParams(0, -1, 1f));
		FrameLayout ab = new FrameLayout(ctx); // güneş / bulut kartın zemininde; burası dokununca sesli okur
		ab.setClickable(true);
		ab.setContentDescription("Hava durumunu sesli söyle");
		ab.setOnClickListener(v -> YoldaSpeak.sayAlways(ctx, w.place() + ", " + w.temp() + " derece, " + YoldaWeather.text(w.code())
				+ ". En yüksek " + hl[0] + ", en düşük " + hl[1] + " derece." + (al.isEmpty() ? "" : (" Dikkat: " + al))));
		pressEffect(ab);
		boolean metal = YoldaMetal.on(ctx); // metal kartta gökyüzü zemini yok: resim buraya
		// yağışlı / sisli gökyüzünde yalnız damlalar var, kartın sağı boş kalıyordu: bulut resmi orada da
		boolean land = metal && wide; // geniş metal kartta gök, güneş / ay ve sırtlar kenardan kenara
		if (!land && (metal || me.aap.fermata.ui.view.YoldaHeroArt.wet(w.code()))) ab.addView(new me.aap.fermata.ui.view.YoldaHeroArt.Weather(ctx, w.code(), night), new FrameLayout.LayoutParams(-1, -1));
		LinearLayout.LayoutParams al2 = new LinearLayout.LayoutParams(dp(wide ? Math.min(212, Math.round(top * 1.2f)) : 104), -1);
		al2.leftMargin = dp(12);
		tr.addView(ab, al2);
		col.addView(tr, new LinearLayout.LayoutParams(-1, 0, 1f));
		if (hh > 0) {
			LinearLayout hr = hrow(ctx);
			for (int i = 1; i <= n; i++) {
				YoldaWeather.Hour h = w.hours().get(i);
				LinearLayout b = vbox(ctx);
				b.setGravity(Gravity.CENTER_HORIZONTAL);
				b.setPadding(dp(2), dp(10), dp(2), dp(10));
				GradientDrawable g = new GradientDrawable();
				g.setCornerRadius(dp(26));
				g.setColor(0x1FFFFFFF);
				g.setStroke(Math.max(1, dp(1)), 0x2EFFFFFF);
				b.setBackground(g); // gökyüzünün üstünde düz cam (mercekli cam ekranın zeminini gösterirdi)
				TextView tm = text(ctx, h.time(), 14, true, 0xE6FFFFFF);
				tm.setGravity(Gravity.CENTER);
				YoldaKit.shrinkable(tm);
				b.addView(tm, new LinearLayout.LayoutParams(-1, -2));
				b.addView(new me.aap.fermata.ui.view.YoldaHeroArt.Weather(ctx, h.code(), nightHour(h.time())),
						new LinearLayout.LayoutParams(-1, 0, 1f));
				((LinearLayout.LayoutParams) b.getChildAt(1).getLayoutParams()).setMargins(dp(4), dp(6), dp(4), dp(6));
				TextView tv = text(ctx, h.temp() + "°", 19, true, 0xFFFFFFFF);
				tv.setGravity(Gravity.CENTER);
				tv.setIncludeFontPadding(false);
				b.addView(tv, new LinearLayout.LayoutParams(-1, -2));
				b.setContentDescription("Saat " + h.time() + ", " + h.temp() + " derece, " + YoldaWeather.text(h.code()));
				LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -1, 1f);
				if (i > 1) lp.leftMargin = dp(8);
				hr.addView(b, lp);
			}
			col.addView(hr, topLp(-1, dp(hh), dp(14)));
		}
		Spec s = new Spec(null);
		s.hero = true;
		s.body = col;
		if (land) {
			me.aap.fermata.ui.view.YoldaScenery sc = new me.aap.fermata.ui.view.YoldaScenery(ctx, me.aap.fermata.ui.view.YoldaScenery.WEATHER, night ? 1 : 0, w.code());
			scenery(ctx, s, c, sc.footer(dp(((hh > 0) ? (hh + 14) : 0) + fit().pad())));
		} else if (!metal) s.dress = f -> YoldaSkyCard.on(f, w.code(), night, YoldaGlass.liquid(ctx) ? YoldaGlass.CARD_RADIUS : 26, true, skyCalm());
		return s;
	}

	private static boolean nightHour(String t) {
		try {
			int h = Integer.parseInt(t.substring(0, t.indexOf(':')).trim());
			return (h < 7) || (h >= 19);
		} catch (Exception ex) {
			return false;
		}
	}

	private YoldaDeck.Card cardOf(String type) {
		for (YoldaDeck.Card c : deck.cards()) if (type.equals(c.type())) return c;
		return deck.get(0);
	}

	/** Izgara hücresi büyüdüyse içindeki yazılar da büyür (yer varken küçük yazı ortada kaybolmasın). */
	private void growCell(View cell, int hdp) {
		if ((hdp < 64) || !bigCard()) return;
		if (cell instanceof TextView t) {
			// uzun hazır cevap ("Trafikteyim, biraz gecikeceğim") iki satıra sığsın
			t.setTextSize(((t.length() > 14) ? 16 : 20) * YoldaStyle.textScale(cell.getContext()));
			return;
		}
		if (!(cell instanceof LinearLayout l)) return;
		if ((l.getOrientation() == LinearLayout.VERTICAL) && (l.getChildCount() == 2) && (l.getChildAt(0) instanceof TextView a)
				&& (l.getChildAt(1) instanceof TextView b)) { // ad + değer
			a.setTextSize(15);
			b.setMaxLines(1);
			b.setIncludeFontPadding(false);
			b.setGravity(Gravity.CENTER_VERTICAL);
			b.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(Math.min(40, hdp - 34))));
			androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(b, 13, (hdp >= 80) ? 30 : 24, 1,
					android.util.TypedValue.COMPLEX_UNIT_SP);
		} else if ((l.getOrientation() == LinearLayout.HORIZONTAL) && (l.getChildCount() == 2)
				&& (l.getChildAt(1) instanceof LinearLayout tx)) { // simge + ad
			for (int i = 0; i < tx.getChildCount(); i++)
				if (tx.getChildAt(i) instanceof TextView t) t.setTextSize((i == 0) ? 19 : 14);
		}
	}

	/** Sahneli kartta en son hangi parçada durulduğu (kart yenilenince başa dönmesin). */
	private final java.util.Map<String, String> stageAt = new java.util.HashMap<>();

	private Spec stageOr(Context ctx, MainActivityDelegate a, String type, java.util.function.Supplier<Spec> plain) {
		Spec s = null;
		try {
			s = stageSpec(ctx, a, type);
		} catch (Throwable ex) { // sahne kurulamazsa eski düzen
			YoldaLog.add("Sahneli kart kurulamadı (" + type + "): " + ex);
		}
		return (s != null) ? s : plain.get();
	}

	/** TV, Radyo ve YouTube kartı: sayfalarındaki sahnenin aynısı kartı kenardan kenara doldurur, düğmeler altta. */
	@Nullable
	private Spec stageSpec(Context ctx, MainActivityDelegate a, String type) {
		if (heroRoom(true) < 140) return null;
		boolean tv = YoldaDeck.TV.equals(type), radio = YoldaDeck.RADIO.equals(type);
		List<me.aap.fermata.ui.view.YoldaStage.Item> l = new ArrayList<>();
		List<String> ids = new ArrayList<>();
		int tone = YoldaMetal.on(ctx) ? YoldaMetal.tone(ctx).m() : 0;
		if (tv || radio) {
			List<MediaLib.PlayableItem> all = tv ? tvChannels : radioChannels, show = new ArrayList<>();
			List<String> last = YoldaPlayHistory.recentIds(YoldaPlayHistory.all(ctx), tv ? "TV" : "Radyo", 4);
			if (tv) for (String id : last) for (MediaLib.PlayableItem pi : all) if (pi.getId().equals(id)) show.add(pi);
			for (MediaLib.PlayableItem pi : tv ? pickChannels(all) : all) {
				if (show.contains(pi) || YoldaChannelOrder.isHidden(ctx, pi.getName())) continue;
				if (radio || (show.size() < 12)) show.add(pi);
			}
			MediaLib lib = a.getLib();
			for (MediaLib.PlayableItem pi : show) {
				boolean was = !last.isEmpty() && pi.getId().equals(last.get(0));
				if (was && !stageAt.containsKey(type)) stageAt.put(type, pi.getId());
				ids.add(pi.getId());
				l.add(new me.aap.fermata.ui.view.YoldaStage.Item(pi.getName(), null, tv ? (was ? "TV · kaldığın yerden" : "TV · canlı")
						: was ? "Radyo · son dinlediğin" : ("Radyo · " + show.size() + " istasyon"),
						radio ? null : done -> pi.getIconUri().main().onCompletion((u, err) -> {
							if (u != null) lib.getBitmap(u.toString(), true, true).main().onCompletion((b, e2) -> {
								if (b != null) done.accept(b);
							});
						}), (tone != 0) ? tone : ChannelsFragment.color(pi.getName()), () -> playChannel(a, pi)));
			}
		} else {
			int seen = Math.min(4, YoutubeHomeFragment.watched(ctx).size());
			for (YtMusic.Track tr : YoutubeHomeFragment.picks(ctx)) {
				l.add(new me.aap.fermata.ui.view.YoldaStage.Item(tr.title(), tr.artist(), (l.size() < seen) ? "YouTube · son izlenen" : "YouTube · öne çıkan",
						YoutubeHomeFragment.picture(a.getLib(), tr), 0xFFB91C1C, () -> YoutubeHomeFragment.open(a, tr)));
				ids.add(tr.id());
			}
		}
		if (l.isEmpty()) return null;
		me.aap.fermata.ui.view.YoldaStage stage = new me.aap.fermata.ui.view.YoldaStage(ctx, radio ? me.aap.fermata.ui.view.YoldaStage.DIAL
				: tv ? me.aap.fermata.ui.view.YoldaStage.SCREENS : me.aap.fermata.ui.view.YoldaStage.CINEMA, "").bare();
		stage.bind((tv || radio) ? i -> {
			MediaLib.PlayableItem cur = a.getCurrentPlayable();
			return (cur != null) && cur.getId().equals(ids.get(i)) && a.getMediaSessionCallback().isPlaying();
		} : null, () -> a.getMediaSessionCallback().onPause(), i -> stageAt.put(type, ids.get(i)));
		stage.set(l, Math.max(0, ids.indexOf(stageAt.get(type))));
		Spec s = new Spec(null);
		s.hero = true;
		s.act(radio ? "Dinle" : "İzle", R.drawable.yi_play, true, radio ? "Bu istasyonu dinle" : tv ? "Bu kanalı izle" : "Bu videoyu izle", v -> stage.press());
		if (l.size() > 1) s.act(null, R.drawable.yi_next, false, "Sonraki öneri", v -> stage.step(1));
		if (tv || radio) s.act(null, R.drawable.yi_grid, false, radio ? "Bütün istasyonlar" : "Bütün kanallar", v -> ChannelsFragment.openSegment(a, radio));
		else s.act(null, R.drawable.yi_search, false, "YouTube'da ara", v -> YoutubeHomeFragment.openSearch(a));
		s.body = stage;
		s.dress = f -> {
			int c1 = look(cardOf(type)).c1();
			applyCardBackground(look(cardOf(type)), noble(), noble() ? YoldaStyle.nobleAccent(c1) : 0xFFFFFFFF, f); // altta kalan süs çizimi boşa dönmesin
			View b = stage.back();
			int rad = dp(YoldaGlass.liquid(ctx) ? YoldaGlass.CARD_RADIUS : 26);
			b.setClipToOutline(true);
			b.setOutlineProvider(new android.view.ViewOutlineProvider() {
				@Override
				public void getOutline(View x, android.graphics.Outline o) {
					o.setRoundRect(0, 0, x.getWidth(), x.getHeight(), rad);
				}
			});
			f.addView(b, 0, new FrameLayout.LayoutParams(-1, -1));
		};
		return s;
	}

	/** Trafik kartında gösterilen yol: elle seçilmediyse öğleden önce iş, sonra ev. */
	@Nullable
	private String trafficPick;

	@Nullable
	private String trafficTo(Context ctx) {
		String hd = trafficDest(ctx, "nav_home"), wd = trafficDest(ctx, "nav_work");
		if ((hd == null) || (wd == null)) return (hd != null) ? hd : wd;
		if (trafficPick != null) return trafficPick.equals("nav_work") ? wd : hd;
		boolean work = (trafficEta.get(wd) != null) && ((trafficEta.get(hd) == null) || (java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY) < 12));
		return work ? wd : hd;
	}

	/** Kartın küçük haritası (satırda, kutuda); gösterilecek yer yoksa null. */
	@Nullable
	private View miniMap(Context ctx, String type, float radiusDp) {
		try {
			YoldaCardMap m = YoldaCardMap.of(ctx, type, YoldaDeck.TRAFFIC.equals(type) ? trafficTo(ctx) : null, true);
			return (m == null) ? null : m.rounded(dp(radiusDp));
		} catch (Throwable ex) { // harita satırı bozmasın
			YoldaLog.add("Kart haritası kurulamadı (" + type + "): " + ex);
			return null;
		}
	}

	/** Harita seçimi hapı: Yolda'nın haritası / Google (ya da Waze); navigasyonla ortak ayar. */
	private View mapSwitch(Context ctx, String type) {
		return NavFragment.mapSwitch(ctx, () -> mapDest(ctx, type), () -> {
			for (String ty : new String[]{YoldaDeck.TRAFFIC, YoldaDeck.PARK, YoldaDeck.PHARMACY, YoldaDeck.CHARGER}) refreshCard(ty);
		});
	}

	/** Haritalı karttaki yer: "Google" seçilince yol oraya. */
	@Nullable
	private String mapDest(Context ctx, String type) {
		double[] at = null;
		switch (type) {
			case YoldaDeck.TRAFFIC -> {
				return trafficTo(ctx);
			}
			case YoldaDeck.PARK -> at = YoldaRadar.park(ctx);
			case YoldaDeck.PHARMACY -> {
				YoldaPharmacy.Near n = YoldaPharmacy.nearest(ctx);
				if (n != null) at = new double[]{n.lat(), n.lon()};
			}
			case YoldaDeck.CHARGER -> {
				List<YoldaNearby.Spot> l = NearbyFragment.lastChargers;
				if (!l.isEmpty()) at = new double[]{l.get(0).lat(), l.get(0).lon()};
			}
			default -> {
			}
		}
		return (at == null) ? null : String.format(java.util.Locale.ROOT, "%.6f,%.6f", at[0], at[1]);
	}

	private Spec mapOr(Context ctx, MainActivityDelegate a, YoldaDeck.Card c, java.util.function.Supplier<Spec> plain) {
		Spec s = null;
		try {
			s = mapSpec(ctx, a, c);
		} catch (Throwable ex) { // harita kurulamazsa eski düzen
			YoldaLog.add("Haritalı kart kurulamadı (" + c.type() + "): " + ex);
		}
		return (s != null) ? s : plain.get();
	}

	/** Haritalı kart: Trafik (Ev / İş yolu), Park, Eczane, Şarj. Harita kartı doldurur, yazı solda, düğmeler altta. */
	@Nullable
	private Spec mapSpec(Context ctx, MainActivityDelegate a, YoldaDeck.Card c) {
		int room = heroRoom(true);
		if (room < 140) return null;
		String type = c.type(), label, l1, l2 = null, dest = null;
		CharSequence big;
		int c2 = 0xE6FFFFFF;
		Spec s = new Spec(null);
		s.hero = true;
		switch (type) {
			case YoldaDeck.TRAFFIC -> {
				trafficLine(); // süre bayatsa arka planda tazelenir
				String to = trafficTo(ctx), hd = trafficDest(ctx, "nav_home"), wd = trafficDest(ctx, "nav_work");
				YoldaTraffic.Eta e = (to != null) ? trafficEta.get(to) : null;
				if (e == null) return null;
				dest = to;
				boolean work = to.equals(wd) && !to.equals(hd);
				label = work ? "İşe yol" : "Eve yol";
				big = spanUnits((e.minutes() >= 60) ? String.format(java.util.Locale.ROOT, "%d:%02d sa", e.minutes() / 60, e.minutes() % 60) : (e.minutes() + " dk"));
				l1 = "Varış " + new java.text.SimpleDateFormat("HH:mm", java.util.Locale.ROOT).format(new java.util.Date(System.currentTimeMillis() + e.minutes() * 60_000L))
						+ " · " + String.format(new java.util.Locale("tr"), (e.km() < 10) ? "%.1f km" : "%.0f km", e.km());
				l2 = YoldaTraffic.note(e);
				c2 = YoldaTraffic.noteColor(e);
				s.act("Yola çık", R.drawable.yi_nav, true, work ? "İşe yol tarifi" : "Eve yol tarifi", v -> NavFragment.navigateTo(ctx, to, false));
				s.act(null, R.drawable.yi_globe, false, "Haritada aç", v -> NavFragment.openTraffic(a, to));
				if ((hd != null) && (wd != null)) s.act(null, work ? R.drawable.yi_home_fill : R.drawable.yi_work, false, work ? "Ev yolunu göster" : "İş yolunu göster", v -> {
					trafficPick = work ? "nav_home" : "nav_work";
					refreshCard(YoldaDeck.TRAFFIC);
				});
			}
			case YoldaDeck.PARK -> {
				double[] pk = YoldaRadar.park(ctx);
				if (pk == null) return null;
				long now = System.currentTimeMillis();
				String ago = YoldaCardStats.elapsed(now - (long) pk[2]);
				label = "Aracın burada";
				if (!Double.isNaN(YoldaRadar.lat)) {
					double m = YoldaRadarCore.dist(YoldaRadar.lat, YoldaRadar.lon, pk[0], pk[1]);
					big = (m < 30) ? "Yanında" : spanUnits(YoldaDriveCore.distText(m)); // "0 m · Yürüyerek 1 dk" yazıyordu
					l1 = ((m > 8000) || (m < 30)) ? (YoldaCardStats.ago(now - (long) pk[2]) + " park ettin") : ("Yürüyerek " + YoldaCardStats.walkMin(m) + " dk · " + YoldaCardStats.ago(now - (long) pk[2])); // başka şehirdeyken "133252 dk" yazıyordu
				} else {
					big = spanUnits(ago);
					l1 = "park edeli";
				}
				for (YoldaNotes.Reminder r : YoldaNotes.reminders(ctx)) {
					if (!r.text().equals(YoldaAnswers.PARK_MSG)) continue;
					l2 = "Süresi " + YoldaNotes.left(r.due(), now) + " sonra doluyor";
					c2 = 0xFFFDE68A;
				}
				s.act("Yürüyerek git", R.drawable.yi_nav, true, "Aracıma yürüyerek git", v -> YoldaRadar.walkToPark(ctx));
				s.act("Park ettim", R.drawable.yi_parking, false, "Buraya park ettim", v -> {
					YoldaStyle.toast(ctx, YoldaRadar.savePark(ctx) ? "Park yeri kaydedildi" : "Konum henüz bilinmiyor");
					refreshCard(YoldaDeck.PARK);
				});
			}
			case YoldaDeck.PHARMACY -> {
				YoldaPharmacy.Near pn = YoldaPharmacy.nearest(ctx);
				if (pn == null) return null;
				label = "Nöbetçi eczane";
				big = Double.isNaN(YoldaRadar.lat) ? "Nöbetçi" : spanUnits(YoldaPlaceSuggest.distance(YoldaFar.meters(YoldaRadar.lat, YoldaRadar.lon, pn.lat(), pn.lon())));
				l1 = pn.name();
				l2 = ((pn.day() != null) && !pn.day().isEmpty()) ? pn.day() : "En yakın nöbetçi";
				s.act("Yol tarifi", R.drawable.yi_nav, true, "Yol tarifi: " + pn.name(), v -> NavFragment.navigateTo(ctx, geo(pn.lat(), pn.lon()), false));
				if ((pn.phone() != null) && !pn.phone().trim().isEmpty()) s.act("Ara", R.drawable.yi_call, false, "Ara: " + pn.name(), v -> {
					try {
						ctx.getApplicationContext().startActivity(new Intent(Intent.ACTION_DIAL, android.net.Uri.parse("tel:" + pn.phone().replaceAll("[^0-9+]", "")))
								.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
					} catch (Exception ex) {
						YoldaStyle.toast(ctx, "Arama açılamadı: " + pn.phone());
					}
				});
				s.act(null, R.drawable.yi_list, false, "Nöbetçi eczaneler", v -> open(c));
			}
			case YoldaDeck.CHARGER -> {
				List<YoldaNearby.Spot> sl = NearbyFragment.lastChargers;
				if (sl.isEmpty()) return null;
				YoldaNearby.Spot s0 = sl.get(0);
				label = "En yakın şarj";
				big = spanUnits(YoldaPlaceSuggest.distance(s0.meters()));
				l1 = s0.name();
				l2 = s0.info();
				s.act("Git", R.drawable.yi_nav, true, "Yol tarifi: " + s0.name(), v -> NavFragment.navigateTo(ctx, geo(s0.lat(), s0.lon()), false));
				s.act("Liste", R.drawable.yi_list, false, "Yakındaki şarj istasyonları", v -> open(c));
			}
			case YoldaDeck.QUAKE -> { // merkez üssü ve sen aynı haritada
				List<YoldaQuake.Quake> qs = YoldaQuake.cached();
				if (qs.isEmpty()) return null;
				YoldaQuake.Quake q = qs.get(0);
				long now = System.currentTimeMillis();
				label = "Son deprem · " + YoldaQuake.ago(q.timeMs(), now);
				big = YoldaQuake.mag(q);
				l1 = q.region();
				l2 = Math.round(q.distKm()) + " km uzakta · " + Math.round(q.depthKm()) + " km derin";
				c2 = YoldaQuake.color(q);
				s.act("Liste", R.drawable.yi_list, true, "Son depremlerin listesi", v -> page(YoldaDeck.QUAKE));
				s.act("Dinle", R.drawable.yi_volume, false, "Son depremi sesli söyle", v -> YoldaSpeak.sayAlways(ctx, YoldaQuake.mag(q)
						+ " büyüklüğünde, " + q.region() + ", " + Math.round(q.distKm()) + " kilometre uzakta, "
						+ YoldaQuake.ago(q.timeMs(), System.currentTimeMillis())));
			}
			default -> {
				return null;
			}
		}
		YoldaCardMap map = YoldaCardMap.of(ctx, type, dest, false);
		if (map == null) return null;
		boolean wide = wideCard();
		// büyük yazı ayarında satırlar da büyür: sığmayan satır yarım kalmasın diye hiç yazılmaz
		int fit = Math.round(room / Math.max(1f, getResources().getConfiguration().fontScale * YoldaStyle.textScale(ctx)));
		LinearLayout col = vbox(ctx);
		col.setGravity(wide ? Gravity.CENTER_VERTICAL : Gravity.TOP);
		TextView tl = text(ctx, label, 17, false, 0xE6FFFFFF);
		tl.setSingleLine(true);
		col.addView(tl);
		TextView bt = text(ctx, "", !wide ? 46 : (fit >= 190) ? 66 : 52, true, 0xFFFFFFFF);
		bt.setText(big);
		bt.setIncludeFontPadding(false);
		bt.setLetterSpacing(-0.03f);
		YoldaKit.shrinkable(bt);
		col.addView(bt, topLp(-1, -2, dp(2)));
		TextView t1 = text(ctx, l1, wide ? 19 : 17, true, 0xFFFFFFFF);
		t1.setSingleLine(true);
		t1.setEllipsize(TextUtils.TruncateAt.END);
		if (YoldaDeck.TRAFFIC.equals(type) || YoldaDeck.PARK.equals(type) || YoldaDeck.QUAKE.equals(type)) YoldaKit.shrinkable(t1);
		col.addView(t1, topLp(-1, -2, dp(4)));
		if ((l2 != null) && !l2.isEmpty() && (fit >= (wide ? 150 : 170))) {
			TextView t2 = text(ctx, l2, 16, true, c2);
			t2.setSingleLine(true);
			t2.setEllipsize(TextUtils.TruncateAt.END);
			if (YoldaDeck.QUAKE.equals(type)) YoldaKit.shrinkable(t2);
			col.addView(t2, topLp(-1, -2, dp(2)));
		}
		col.setContentDescription(label + ", " + big + ", " + l1 + (((l2 == null) || l2.isEmpty()) ? "" : (", " + l2)));
		if (wide) { // yazı solda; sağ üstte harita seçimi
			FrameLayout two = new FrameLayout(ctx);
			two.addView(col, new FrameLayout.LayoutParams(Math.round(cardW * 0.44f), -1, Gravity.START));
			if (!YoldaDeck.QUAKE.equals(type)) two.addView(mapSwitch(ctx, type), new FrameLayout.LayoutParams(dp(164), dp(52), Gravity.END | Gravity.TOP));
			s.body = two;
		} else s.body = col;
		s.dress = f -> {
			int c1 = look(c).c1();
			applyCardBackground(look(c), noble(), noble() ? YoldaStyle.nobleAccent(c1) : 0xFFFFFFFF, f); // altta kalan süs çizimi boşa dönmesin
			map.rounded(dp(YoldaGlass.liquid(ctx) ? YoldaGlass.CARD_RADIUS : 26));
			map.footer(fit().pad() + dp(Math.max(48, fit().chipH()) + 6));
			f.addView(map, 0, new FrameLayout.LayoutParams(-1, -1));
		};
		return s;
	}

	/** Kart türünün şablonu; şablonu olmayan (Sürüş, Ekle, kanal kartları) null: eski düzen. */
	@Nullable
	private Spec spec(Context ctx, YoldaDeck.Card c) {
		MainActivityDelegate a = getActivityDelegate();
		return switch (c.type()) {
			case YoldaDeck.RESUME -> specResume(ctx, a);
			case YoldaDeck.YOUTUBE -> stageOr(ctx, a, c.type(), () -> specYoutube(ctx, a));
			case YoldaDeck.MUSIC -> {
				int hr = heroRoom(false);
				yield (hr >= (wideCard() ? 168 : 212)) ? heroMusic(ctx, a, hr) : specMusic(ctx, a);
			}
			case YoldaDeck.PODCAST -> specPodcast(ctx, a);
			case YoldaDeck.MEDIA -> specMedia(ctx, a, c);
			case YoldaDeck.TV -> stageOr(ctx, a, c.type(), () -> specChannels(ctx, a, false));
			case YoldaDeck.RADIO -> stageOr(ctx, a, c.type(), () -> specChannels(ctx, a, true));
			case YoldaDeck.FAVS -> specFavs(ctx, a);
			case YoldaDeck.NAV -> specNav(ctx, a);
			case YoldaDeck.PARK -> mapOr(ctx, a, c, () -> specPark(ctx, c));
			case YoldaDeck.TRIPS -> specTrips(ctx, a);
			case YoldaDeck.WEATHER -> specWeather(ctx, c);
			case YoldaDeck.PHARMACY -> mapOr(ctx, a, c, () -> specPharmacy(ctx, c));
			case YoldaDeck.FUEL -> specFuel(ctx, c);
			case YoldaDeck.FX -> specFx(ctx, c);
			case YoldaDeck.PRAYER -> specPrayer(ctx, c);
			case YoldaDeck.NEWS -> specNews(ctx, c);
			case YoldaDeck.STATUS -> specStatus(ctx, c);
			case YoldaDeck.CHARGER -> mapOr(ctx, a, c, () -> specCharger(ctx, c));
			case YoldaDeck.NOTES -> specNotes(ctx, a, c);
			case YoldaDeck.QUICKMSG -> specQuickMsg(ctx);
			case YoldaDeck.CALENDAR -> specCalendar(ctx, a, c);
			case YoldaDeck.CARCARE -> specCarCare(ctx);
			case YoldaDeck.TRAFFIC -> mapOr(ctx, a, c, () -> specTraffic(ctx, a));
			case YoldaDeck.SPORTS -> sportsOr(ctx, c);
			case YoldaDeck.QUAKE -> mapOr(ctx, a, c, () -> specQuake(ctx));
			case YoldaDeck.GAME -> specGame(a);
			case YoldaDeck.PHONE -> specPhone(ctx, a);
			case YoldaDeck.CALLS -> specCalls(ctx, a);
			case YoldaDeck.MIRROR -> specMirror(ctx, a, c);
			case YoldaDeck.WEB -> specWeb(ctx, a, c);
			case YoldaDeck.EQ -> specEq(ctx, a);
			case YoldaDeck.RADAR -> specRadarAhead(ctx);
			case YoldaDeck.SETTINGS -> specSettings(ctx, a, c);
			default -> null;
		};
	}

	/** Şablonu kartın içine yerleştir: etiket, gövde (üste yaslı), alt düğmeler, başlıkta ＋ / ✎ ya da ›. */
	private void buildSpec(Context ctx, YoldaDeck.Card c, Spec sp, LinearLayout v, LinearLayout head, TextView tag,
												 View tagRow, TextView sub, Fit fz, boolean noble, int accent, List<View> fade, boolean homeCard, Look lk) {
		if ((sp.tag != null) && (sp.tag.length() > 0)) {
			android.text.SpannableStringBuilder tb = new android.text.SpannableStringBuilder(homeCard ? "⌂ ANA KART · " : "");
			String own = tagText(sp.tag.toString(), c.title()); // "AKARYAKIT" + "Akaryakıt" üst üste yazılmasın
			tb.append(own.isEmpty() ? "" : sp.tag.toString().endsWith(own) ? sp.tag.subSequence(sp.tag.length() - own.length(), sp.tag.length()) : own);
			tag.setText(tb);
			tagRow.setVisibility((tb.length() == 0) ? View.GONE : View.VISIBLE);
			if (!noble) tag.setTextColor(YoldaKokpitPalette.blend(lk.c1() | 0xFF000000, 0xFFFFFFFF, 0.35f));
		}
		FrameLayout mid = new FrameLayout(ctx);
		mid.setClipChildren(false);
		v.setClipChildren(false); // düğmelerin ışığı satırda kesilmesin (kart kendi köşesinde keser)
		v.setClipToPadding(false);
		if (sp.hero) for (int i = 0; i < v.getChildCount(); i++) v.getChildAt(i).setVisibility(View.GONE); // başlık, çizgi, açıklama
		if (sp.body != null) {
			sub.setVisibility(View.GONE); // açıklama yerine kartın canlı bilgisi
			// geniş kartta kısa gövde ortada durur (altı boş kalmasın), uzun gövde zaten doldurur
			// kısa yazılı gövde her kartta başlıkla düğmelerin tam ortasında durur (kimi üste yapışıktı, kimi ortadaydı)
			bodyOnTop = false;
			int bodyW = sceneBody(c, sp, sub, fz, ctx);
			boolean centred = !bodyOnTop && (bigCard() || (sp.body == sideBody));
			FrameLayout.LayoutParams bl = new FrameLayout.LayoutParams(bodyW, sp.hero ? -1 : -2, centred ? Gravity.CENTER_VERTICAL : Gravity.TOP);
			if (!sp.hero && !((sp.body == sideBody) && wideCard())) {
				// ortalanan gövdede pay iki yana bölünür: yalnız üstte olunca dolu gövde aşağı kayıp taşıyor, taşma
				// payı da bütün kartları bir kez daha kurduruyordu
				bl.topMargin = dp(centred ? 8 : 12);
				bl.bottomMargin = centred ? dp(4) : 0;
			}
			mid.addView(sp.body, bl);
			fade.add(sp.body);
		} else if ((cardScene != null) && !wideCard()) sceneBody(c, sp, sub, fz, ctx); // dar kart: yatıkta yazı çizimin solunda, kareye yakında üstünde
		boolean told = (sp.body == null) && (sub.getVisibility() == View.VISIBLE) && (cardScene != null) && wideCard();
		if (told) { // yalnız açıklaması olan kart da aynı hizada: yazı başlıkla düğmelerin ortasında
			sub.setPadding(0, 0, 0, 0);
			sub.setGravity(Gravity.CENTER_VERTICAL);
			sub.setTextColor(0xFFFFFFFF); // metalde soluk bakır yazı okunmuyordu
			sub.setLayoutParams(new LinearLayout.LayoutParams(sub.getLayoutParams().width, 0, 1f));
		}
		v.addView(mid, new LinearLayout.LayoutParams(-1, 0, told ? 0f : 1f));
		if ((sp.dress != null) && (v.getParent() instanceof FrameLayout card)) sp.dress.accept(card);
		if (!sp.acts.isEmpty()) {
			LinearLayout bar = hrow(ctx);
			bar.setGravity(Gravity.CENTER_VERTICAL);
			bar.setClipChildren(false);
			int h = primaryH(ctx, fz);
			for (Act ac : sp.acts) {
				LinearLayout.LayoutParams lp = (ac.label() == null) ? new LinearLayout.LayoutParams(h + dp(10), h)
						: new LinearLayout.LayoutParams(0, h, 1f);
				if (bar.getChildCount() > 0) lp.leftMargin = dp(8);
				bar.addView(actPill(ctx, ac), lp);
			}
			LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(-1, -2);
			blp.topMargin = dp(10);
			if (tallScene(sp)) { // tek düğme yazının altında biter: çizim kartın sağını baştan aşağı doldurur
				blp.width = sceneTextW(fz);
				cardScene.tall(dp(fz.pad() + fz.chip() - 4));
			}
			v.addView(bar, blp);
			fade.add(bar);
		}
		Runnable ad = cardAdd, ed = cardEdit;
		String adDesc = cardAddDesc, edDesc = cardEditDesc;
		cardEdit = cardAdd = null;
		if (sp.hero) return;
		if (ad != null) head.addView(roundButton(ctx, R.drawable.yi_add, adDesc, x -> ad.run()), headIconLp());
		if (ed != null) head.addView(roundButton(ctx, R.drawable.yi_edit, edDesc, x -> ed.run()), headIconLp());
		if ((ad == null) && (ed == null)) head.addView(openButton(ctx, c, noble, accent, fz), openLp(fz));
	}

	/** Alt düğme: simge + kısa yazı; ana düğme açık dolgulu, ikincil cam. */
	private View actPill(Context ctx, Act ac) {
		LinearLayout p = hrow(ctx);
		p.setGravity(Gravity.CENTER);
		p.setPadding(dp(ac.label() == null ? 0 : 14), 0, dp(ac.label() == null ? 0 : 14), 0);
		GradientDrawable g = new GradientDrawable();
		g.setCornerRadius(dp(999));
		int fg;
		if (ac.main()) {
			paintMain(ctx, p, g, 0xFFF6F1F4);
			fg = mainInk(ctx, 0xFF3A1A2C);
		} else {
			g.setColor(0x14FFFFFF);
			g.setStroke(Math.max(1, dp(1)), 0x38FFFFFF);
			YoldaGlass.paint(p, g);
			fg = 0xFFFFFFFF;
		}
		ImageView ic = null;
		if (ac.icon() != 0) {
			ic = new ImageView(ctx);
			ic.setImageResource(ac.icon());
			ic.setImageTintList(ColorStateList.valueOf(fg));
			p.addView(ic, new LinearLayout.LayoutParams(dp((ac.label() == null) ? 26 : lowFx ? 24 : 20), dp((ac.label() == null) ? 26 : lowFx ? 24 : 20)));
		}
		if (ac.label() != null) {
			TextView t = text(ctx, ac.label(), wideCard() ? 20 : lowFx ? 17 : 15, true, fg);
			float fs = ctx.getResources().getConfiguration().fontScale;
			if (fs > 1.15f) t.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, (wideCard() ? 20 : lowFx ? 17 : 15) * 1.15f / fs);
			float baseSize = t.getTextSize();
			YoldaKit.shrinkable(t);
			t.setIncludeFontPadding(false);
			t.setPadding((ac.icon() != 0) ? dp(8) : 0, 0, 0, 0);
			p.addView(t, new LinearLayout.LayoutParams(-2, -2));
			// dar kartta simge + boşluk yazının yerini yiyip "Devam et"i komşusundan çok küçük bırakıyordu:
			// yazı küçülmek ya da kesilmek zorunda kalırsa simge gizlenir, yazı özgün boyutuna döner
			ImageView icon = ic;
			if (icon != null) t.addOnLayoutChangeListener((tv0, q1, q2, q3, q4, q5, q6, q7, q8) -> {
				if (icon.getVisibility() != View.VISIBLE) return;
				android.text.Layout lay = t.getLayout();
				boolean cut = (lay != null) && (lay.getLineCount() > 0) && (lay.getEllipsisCount(0) > 0);
				if (!cut && (t.getTextSize() >= baseSize * 0.95f)) return;
				t.post(() -> {
					icon.setVisibility(View.GONE);
					t.setPadding(0, 0, 0, 0);
					t.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, baseSize);
				});
			});
		}
		p.setClickable(true);
		p.setContentDescription(ac.desc());
		p.setOnClickListener(x -> {
			YoldaStyle.haptic(x);
			ac.click().onClick(x);
		});
		pressEffect(p);
		return p;
	}

	// ---- şablon gövdeleri ----

	/** Büyük değer (yanında isteğe bağlı simge kutusu), altında bir kalın ve bir soluk satır; yer kadar. */
	private View bigBody(Context ctx, @Nullable View lead, CharSequence big, int bigColor, @Nullable CharSequence l1,
											 @Nullable CharSequence l2, int l2Color, int room) {
		LinearLayout col = vbox(ctx);
		boolean xl = bigCard() && (room >= 150);
		int bs = xl ? ((room >= 176) ? 72 : 64) : (room >= 150) ? (lowFx ? 52 : 48) : (room >= 110) ? (lowFx ? 44 : 40) : 32;
		TextView b = text(ctx, "", bs, true, bigColor);
		b.setText(big);
		b.setIncludeFontPadding(false);
		b.setLetterSpacing(-0.02f);
		YoldaKit.shrinkable(b);
		if (lead != null) {
			LinearLayout r = hrow(ctx);
			r.setGravity(Gravity.CENTER_VERTICAL);
			r.addView(lead, new LinearLayout.LayoutParams(dp(bs + 8), dp(bs + 8)));
			LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, -2, 1f);
			blp.leftMargin = dp(14);
			r.addView(b, blp);
			col.addView(r);
		} else col.addView(b);
		int used = Math.round(bs * 1.15f) + ((lead != null) ? 8 : 0);
		if ((l1 != null) && (l1.length() > 0) && (room >= used + 26)) {
			TextView t = text(ctx, "", xl ? 23 : lowFx ? 18 : 16, true, 0xF2FFFFFF);
			t.setText(l1);
			t.setMaxLines((!xl && (room >= used + 80)) ? 2 : 1);
			t.setEllipsize(TextUtils.TruncateAt.END);
			if (xl) YoldaKit.shrinkable(t);
			col.addView(t, topLp(-1, -2, dp(8)));
			used += xl ? 40 : (room >= used + 80) ? 52 : 30;
		}
		if ((l2 != null) && (l2.length() > 0) && (room >= used + 22)) {
			TextView t = text(ctx, "", xl ? 17 : lowFx ? 15 : 13, true, l2Color);
			t.setText(l2);
			YoldaKit.shrinkable(t);
			col.addView(t, topLp(-1, -2, dp(4)));
		}
		sideBody = col;
		return col;
	}

	/** Uzun yazı (haber başlığı, not, etkinlik) kalın; altında soluk bir satır. */
	private View textBody(Context ctx, String main, @Nullable CharSequence l2, int l2Color, int room) {
		LinearLayout col = vbox(ctx);
		boolean xl = bigCard() && (room >= 140);
		int ts = xl ? 29 : lowFx ? 21 : 19, under = (l2 != null) ? 32 : 0;
		// uzun başlık tek satırda "kurum ve k…" diye kesilmesin: iki satır sığana dek yazı küçülür
		if ((main.length() > 38) && (l2 != null) && (room - under < 2 * 19 * 1.3f) && (room >= 2 * 19 * 1.3f)) { // alçak kart: başlığın tamamı alt satırdan önemli
			l2 = null;
			under = 0;
		}
		if ((main.length() > 32) && (room - under >= 2 * 19 * 1.3f)) while ((ts > 19) && (2 * ts * 1.3f > room - under)) ts--;
		TextView t = text(ctx, main, ts, true, 0xFFFFFFFF);
		int two = (2 * ts * 1.3f <= room - under) ? 2 : 1;
		int lines = Math.max(two, Math.min(3, (room - ((l2 != null) ? 24 : 0)) / Math.round(ts * 1.4f)));
		t.setMaxLines(lines);
		t.setEllipsize(TextUtils.TruncateAt.END);
		col.addView(t);
		if ((l2 != null) && (l2.length() > 0) && (room >= Math.round(ts * 1.4f) + 24)) {
			TextView s = text(ctx, "", xl ? 18 : lowFx ? 15 : 13, true, l2Color);
			s.setText(l2);
			YoldaKit.shrinkable(s);
			col.addView(s, topLp(-1, -2, dp(8)));
		}
		sideBody = (main.length() <= (((l2 != null) && (l2.length() > 0)) ? 26 : 45)) ? col : null;
		return col;
	}

	/** Satır: solda ad, sağda değer (renkli); dokununca iş. */
	private record Kv(String label, CharSequence value, int color, @Nullable View.OnClickListener click) {
	}

	private View kvRows(Context ctx, List<Kv> rows, int room) {
		int rowH = lowFx ? 50 : 46;
		if (rows.size() * (rowH + 8) > room + 8) rowH = Math.max(40, (room + 8) / rows.size() - 8); // hepsi sığsın
		boolean xl = bigCard() && !rows.isEmpty();
		if (xl) rowH = Math.max(rowH, Math.min(70, (room + 8) / Math.max(2, rows.size()) - 8)); // yer varsa satırlar büyür
		int max = Math.max(1, (room + 8) / (rowH + 8));
		int up = (xl && (rowH >= 54)) ? 3 : 0;
		LinearLayout col = vbox(ctx);
		for (Kv k : rows) {
			if (col.getChildCount() >= max) break;
			LinearLayout r = hrow(ctx);
			r.setGravity(Gravity.CENTER_VERTICAL);
			r.setPadding(dp(14), 0, dp(14), 0);
			r.setBackground(softBg(xl ? 22 : 14));
			TextView l = text(ctx, k.label(), (lowFx ? 17 : 15) + up, true, 0xE6FFFFFF);
			YoldaKit.shrinkable(l);
			r.addView(l, new LinearLayout.LayoutParams(0, -2, 1f));
			TextView val = text(ctx, "", (lowFx ? 18 : 16) + 2 * up, true, k.color());
			val.setText(k.value());
			val.setSingleLine(true);
			val.setPadding(dp(10), 0, 0, 0);
			r.addView(val);
			r.setContentDescription(k.label() + ": " + k.value());
			if (k.click() != null) {
				r.setClickable(true);
				r.setOnClickListener(k.click());
				pressEffect(r);
			}
			col.addView(r, topLp(-1, dp(rowH), (col.getChildCount() > 0) ? dp(8) : 0));
		}
		return col;
	}

	/** Hücreleri cols sütunlu ızgaraya diz; sığmayan satırlar gösterilmez, eksik hücre boş kalır. */
	private View grid(Context ctx, List<View> cells, int cols, int cellHdp, int room) {
		LinearLayout col = vbox(ctx);
		int rows = Math.max(1, Math.min((cells.size() + cols - 1) / cols, (room + 8) / (cellHdp + 8)));
		if (bigCard()) { // yer varsa hücreler büyür: kartın ortası boş kalmasın
			int big = Math.min(104, (room + 8) / rows - 8);
			if (big > cellHdp) cellHdp = big;
			for (View cell : cells) growCell(cell, cellHdp);
		}
		// alçak hücrede uzun yazı tek satıra insin: iki satır düğmenin kenarına dayanıyordu
		if (cellHdp < 60) for (View cell : cells)
			if ((cell instanceof TextView t) && (t.length() > 14)) t.setTextSize(15 * YoldaStyle.textScale(ctx));
		for (int r = 0; r < rows; r++) {
			LinearLayout row = hrow(ctx);
			for (int i = 0; i < cols; i++) {
				int k = r * cols + i;
				LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -1, 1f);
				if (i > 0) lp.leftMargin = dp(8);
				row.addView((k < cells.size()) ? cells.get(k) : new View(ctx), lp);
			}
			// ağırlık: yer hesaptan birkaç dp az çıkarsa bütün satırlar eşit kısalır, son satırın altı kesilmez
			LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, dp(cellHdp), 1f);
			rp.topMargin = (r > 0) ? dp(8) : 0;
			col.addView(row, rp);
		}
		return col;
	}

	/** Izgara hücresi: renkli simge kutusu, ad, altında soluk satır. */
	private View tileCell(Context ctx, @Nullable View icon, int iconRes, int color, String name,
												@Nullable String sub, @Nullable View.OnClickListener click) {
		LinearLayout r = hrow(ctx);
		r.setGravity(Gravity.CENTER_VERTICAL);
		r.setPadding(dp(10), 0, dp(10), 0);
		r.setBackground(softBg(bigCard() ? 24 : 16));
		if (icon == null) {
			FrameLayout box = new FrameLayout(ctx);
			GradientDrawable bg = new GradientDrawable();
			bg.setCornerRadius(dp(11));
			bg.setColor(YoldaStyle.alpha(color, 0.20f));
			YoldaGlass.paintSoft(box, bg);
			ImageView iv = new ImageView(ctx);
			iv.setImageResource(iconRes);
			iv.setImageTintList(ColorStateList.valueOf(YoldaKokpitPalette.blend(color | 0xFF000000, 0xFFFFFFFF, 0.3f)));
			box.addView(iv, new FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER));
			icon = box;
		}
		r.addView(icon, new LinearLayout.LayoutParams(dp(36), dp(36)));
		LinearLayout t = vbox(ctx);
		t.setPadding(dp(10), 0, 0, 0);
		TextView n = text(ctx, name, lowFx ? 16 : 14, true, 0xFFFFFFFF);
		YoldaKit.shrinkable(n);
		t.addView(n);
		if ((sub != null) && !sub.isEmpty()) {
			TextView s = text(ctx, sub, lowFx ? 13 : 12, false, 0xA6FFFFFF);
			YoldaKit.shrinkable(s);
			t.addView(s);
		}
		r.addView(t, new LinearLayout.LayoutParams(0, -2, 1f));
		r.setContentDescription(name + (((sub != null) && !sub.isEmpty()) ? (", " + sub) : ""));
		if (click != null) {
			r.setClickable(true);
			r.setOnClickListener(click);
			pressEffect(r);
		}
		return r;
	}

	/** Izgara hücresi: üstte soluk ad, altında büyük değer (kur, pil, veri). */
	private View valueCell(Context ctx, String label, CharSequence value, int color, @Nullable View.OnClickListener click) {
		LinearLayout b = vbox(ctx);
		b.setGravity(Gravity.CENTER_VERTICAL);
		b.setPadding(dp(bigCard() ? 18 : 12), 0, dp(10), 0);
		b.setBackground(softBg(bigCard() ? 24 : 16));
		TextView l = text(ctx, label, lowFx ? 13 : 12, true, 0xA6FFFFFF);
		YoldaKit.shrinkable(l);
		b.addView(l);
		TextView v = text(ctx, "", lowFx ? 20 : 18, true, color);
		v.setText(value);
		YoldaKit.shrinkable(v);
		b.addView(v);
		b.setContentDescription(label + ": " + value);
		if (click != null) {
			b.setClickable(true);
			b.setOnClickListener(click);
			pressEffect(b);
		}
		return b;
	}

	/** Izgara hücresi: ortalı yazılı düğme (hazır cevap, ses ayarı); seçili olan açık dolgulu. */
	private View chipCell(Context ctx, String label, boolean selected, View.OnClickListener click) {
		TextView t = text(ctx, label, wideCard() ? 18 : lowFx ? 16 : 14, true, selected ? mainInk(ctx, 0xFF3A1A2C) : 0xFFFFFFFF);
		t.setGravity(Gravity.CENTER);
		t.setMaxLines(2);
		t.setEllipsize(TextUtils.TruncateAt.END);
		t.setPadding(dp(10), 0, dp(10), 0);
		GradientDrawable g = new GradientDrawable();
		g.setCornerRadius(dp(16));
		if (YoldaGlass.liquid(ctx)) g.setCornerRadius(dp(26));
		if (selected) paintMain(ctx, t, g, 0xFFF6F1F4);
		else {
			g.setColor(onPicture ? 0x29FFFFFF : 0x14FFFFFF);
			g.setStroke(Math.max(1, dp(1)), onPicture ? 0x38FFFFFF : 0x24FFFFFF);
			if (onPicture) t.setBackground(g);
			else YoldaGlass.paint(t, g);
		}
		t.setClickable(true);
		t.setContentDescription(label + (selected ? ", seçili" : ""));
		t.setOnClickListener(x -> {
			YoldaStyle.haptic(x);
			click.onClick(x);
		});
		pressEffect(t);
		return t;
	}

	/** Kapak / logo, yanında ad ve soluk satır (şarkı, podcast, video). */
	private View mediaRow(Context ctx, @Nullable View art, int artDp, String title, @Nullable String sub, int titleLines,
												@Nullable View.OnClickListener click) {
		LinearLayout r = hrow(ctx);
		r.setGravity(Gravity.CENTER_VERTICAL);
		if (art != null) r.addView(art, new LinearLayout.LayoutParams(dp(artDp), dp(artDp)));
		LinearLayout t = vbox(ctx);
		t.setPadding((art != null) ? dp(14) : 0, 0, dp(4), 0);
		TextView n = text(ctx, title, (wideCard() && (artDp >= 64)) ? 24 : lowFx ? 19 : 17, true, 0xFFFFFFFF);
		n.setMaxLines(titleLines);
		n.setEllipsize(TextUtils.TruncateAt.END);
		t.addView(n);
		if ((sub != null) && !sub.isEmpty()) {
			TextView s = text(ctx, sub, (wideCard() && (artDp >= 64)) ? 17 : lowFx ? 15 : 13, false, 0xB3FFFFFF);
			YoldaKit.shrinkable(s);
			t.addView(s, topLp(-1, -2, dp(2)));
		}
		r.addView(t, new LinearLayout.LayoutParams(0, -2, 1f));
		r.setContentDescription(title + (((sub != null) && !sub.isEmpty()) ? (", " + sub) : ""));
		if (click != null) {
			r.setClickable(true);
			r.setOnClickListener(click);
			pressEffect(r);
		}
		return r;
	}

	/** Renkli yuvarlak köşeli simge kutusu (büyük değerin yanında). */
	private View iconBox(Context ctx, @DrawableRes int icon, int color) {
		FrameLayout box = new FrameLayout(ctx);
		GradientDrawable bg = new GradientDrawable();
		bg.setCornerRadius(dp(16));
		bg.setColor(YoldaStyle.alpha(color, 0.20f));
		YoldaGlass.paintSoft(box, bg);
		ImageView iv = new ImageView(ctx);
		iv.setImageResource(icon);
		iv.setImageTintList(ColorStateList.valueOf(YoldaKokpitPalette.blend(color | 0xFF000000, 0xFFFFFFFF, 0.25f)));
		box.addView(iv, new FrameLayout.LayoutParams(-1, -1));
		int p = dp(10);
		iv.setPadding(p, p, p, p);
		return box;
	}

	/** Emoji kutusu (hava durumu simgesi). */
	private View emojiBox(Context ctx, String emoji) {
		TextView t = text(ctx, emoji, lowFx ? 30 : 28, false, 0xFFFFFFFF);
		t.setGravity(Gravity.CENTER);
		t.setIncludeFontPadding(false);
		t.setBackground(softBg(16));
		return t;
	}

	// ---- kart şablonları (tür başına) ----

	private Spec specResume(Context ctx, MainActivityDelegate a) {
		Spec s = new Spec("DEVAM ET");
		YoldaPlayHistory.Entry e = resumeTarget(ctx);
		if (e == null) { // henüz bir şey çalmadı: başlamak için kısa yollar
			s.act("Radyo", R.drawable.yi_live, true, "Radyo aç", v -> ChannelsFragment.openSegment(a, true));
			s.act("YouTube", R.drawable.yi_youtube, false, "YouTube aç", v -> a.showFragment(R.id.yolda_youtube));
			return s;
		}
		MediaLib.PlayableItem li = lastItem;
		s.act("Devam et", R.drawable.yi_play, true, "Devam et: " + e.name(), v -> {
			if ((li != null) && li.getId().equals(e.id())) playItem(a, li);
			else resumeEntry(a, e);
		});
		s.act("Geçmiş", R.drawable.yi_history, false, "Geçmiş: son çalınanların tamamı",
				v -> a.showFragment(R.id.yolda_history_fragment));
		int room = room(s);
		if (room >= 64) s.body = resumeBox(ctx, room);
		return s;
	}

	private static final String[][] YT_QUICK = {{"Haber", "haber canlı"}, {"Canlı yayın", "canlı yayın türkiye"},
			{"Müzik", "türkçe pop"}, {"Spor", "spor özet"}};

	private Spec specYoutube(Context ctx, MainActivityDelegate a) {
		Spec s = new Spec("VİDEO · SES");
		boolean anyYt = !ytChannels(ctx).isEmpty();
		withActions(ctx, null, "YouTube kanalı ekle", () -> addYtChannel(ctx),
				anyYt ? "YouTube kanallarımı düzenle" : null, anyYt ? () -> showYtChannelsEditor(ctx) : null);
		YoldaPlayHistory.Entry e = lastOf(ctx, "Video");
		if (e != null) s.act("Devam et", R.drawable.yi_play, true, "Devam et: " + e.name(), v -> resumeEntry(a, e));
		s.act("Ara", R.drawable.yi_search, e == null, "YouTube'da ara", v -> YoutubeHomeFragment.openSearch(a));
		int room = room(s);
		if (e != null) {
			int pc = e.percent();
			if ((pc > 0) && (pc < 100)) s.tag = "KALDIĞIN YER · %" + pc;
			s.body = textBody(ctx, e.name(), "Video · " + YoldaPlayHistory.ago(e.at(), System.currentTimeMillis()), 0xA6FFFFFF, room);
			return s;
		}
		List<View> cells = new ArrayList<>();
		for (String ch : ytChannels(ctx))
			if (cells.size() < 4) cells.add(chipCell(ctx, "▶ " + ch, false, v -> YoutubeHomeFragment.searchFor(a, ch)));
		for (String[] q : YT_QUICK)
			if (cells.size() < 4) cells.add(chipCell(ctx, q[0], false, v -> YoutubeHomeFragment.searchFor(a, q[1])));
		s.body = grid(ctx, cells, 2, lowFx ? 52 : 48, room);
		return s;
	}

	private Spec specMusic(Context ctx, MainActivityDelegate a) {
		List<YtMusic.Track> rec = MusicFragment.recent(ctx);
		if (rec.isEmpty()) { // ilk açılış: tek dokunuşla çalınacak dört seçenek
			Spec s = new Spec("YOUTUBE MUSIC");
			s.act("Müziği aç", R.drawable.yi_music, true, "Müzik sayfası", v -> a.showFragment(R.id.yolda_music));
			int room = room(s);
			List<View> cells = new ArrayList<>();
			for (String[] q : new String[][]{{"Türkçe pop", "türkçe pop"}, {"Yolculuk", "yolculuk şarkıları"},
					{"Akustik", "akustik türkçe"}, {"Rock", "türkçe rock"}})
				cells.add(chipCell(ctx, "▶ " + q[0], false, v -> MusicFragment.playQuery(a, q[1])));
			s.body = grid(ctx, cells, 2, lowFx ? 52 : 48, room);
			return s;
		}
		YtMusic.Track t0 = rec.get(0);
		Spec s = new Spec("SON ÇALAN");
		s.act("Çal", R.drawable.yi_play, true, "Çal: " + t0.title(), v -> MusicFragment.playTracks(a, rec, 0));
		s.act("Karışık", R.drawable.yi_refresh, false, "Karışık çal", v -> {
			List<YtMusic.Track> sh = new ArrayList<>(rec);
			java.util.Collections.shuffle(sh);
			MusicFragment.playTracks(a, sh, 0);
		});
		int room = room(s);
		int art = Math.max(48, Math.min(lowFx ? 84 : 76, room - 8));
		View.OnClickListener play = v -> MusicFragment.playTracks(a, rec, 0);
		LinearLayout col = vbox(ctx);
		col.addView(mediaRow(ctx, imageTile(ctx, t0.thumb(), null, dp(art), false, t0.title(), play), art, t0.title(),
				t0.artist(), (art >= 70) ? 2 : 1, play));
		int small = lowFx ? 48 : 44;
		if ((rec.size() > 1) && (room >= art + small + 12)) { // sonraki şarkılar küçük kapak
			LinearLayout more = hrow(ctx);
			for (int i = 1; i < Math.min(6, rec.size()); i++) {
				int idx = i;
				LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(small), dp(small));
				lp.rightMargin = dp(8);
				more.addView(imageTile(ctx, rec.get(i).thumb(), null, dp(small), false, rec.get(i).title(),
						v -> MusicFragment.playTracks(a, rec, idx)), lp);
			}
			col.addView(more, topLp(-1, -2, dp(12)));
		}
		s.body = col;
		return s;
	}

	private Spec specPodcast(Context ctx, MainActivityDelegate a) {
		List<YoldaPodcast.Show> subs = YoldaPodcast.subscriptions(ctx);
		Spec s = new Spec(subs.isEmpty() ? "PODCAST" : (subs.size() + " ABONELİK"));
		withActions(ctx, null, "Podcast ara", () -> page(YoldaDeck.PODCAST), subs.isEmpty() ? null : "Abonelikleri düzenle",
				subs.isEmpty() ? null : () -> edit(YoldaDeck.PODCAST));
		if (subs.isEmpty()) {
			s.act("Podcast ara", R.drawable.yi_search, true, "Podcast ara", v -> page(YoldaDeck.PODCAST));
			return s;
		}
		YoldaPodcast.Show s0 = subs.get(0);
		s.act("Son bölüm", R.drawable.yi_play, true, "Son bölümü çal: " + s0.name(), v -> playLatestEpisode(a, s0));
		s.act("Tümü", R.drawable.yi_list, false, "Podcastlerim", v -> page(YoldaDeck.PODCAST));
		int room = room(s);
		int rowH = lowFx ? 56 : 52;
		if (wideCard()) rowH = Math.max(rowH, Math.min(96, (room + 8) / Math.min(2, subs.size()) - 8));
		LinearLayout col = vbox(ctx);
		for (YoldaPodcast.Show sh : subs) {
			if ((col.getChildCount() + 1) * (rowH + 8) > room + 8) break;
			View.OnClickListener play = v -> playLatestEpisode(a, sh);
			View row = mediaRow(ctx, imageTile(ctx, sh.art(), null, dp(rowH - 8), false, sh.name(), play), rowH - 8, sh.name(),
					sh.author(), 1, play);
			col.addView(row, topLp(-1, dp(rowH), (col.getChildCount() > 0) ? dp(8) : 0));
		}
		s.body = col;
		return s;
	}

	private Spec specMedia(Context ctx, MainActivityDelegate a, YoldaDeck.Card c) {
		Spec s = new Spec("TELEFONDA");
		if (!YoldaMedia.hasPermission(ctx)) {
			s.act("Videolara erişim izni ver", R.drawable.yi_movie, true, "Videolara erişim izni ver", v -> askMediaPermission(a));
			return s;
		}
		List<YoldaMedia.Item> vids = YoldaMedia.videosCached(ctx, 8);
		if (vids.isEmpty()) {
			s.act("Medyayı aç", R.drawable.yi_movie, true, "Medya", v -> open(c));
			return s;
		}
		YoldaMedia.Item v0 = vids.get(0);
		s.act("Son ekleneni oynat", R.drawable.yi_play, true, "Oynat: " + v0.name(), v -> playLocalVideo(a, v0));
		int room = room(s);
		LinearLayout col = vbox(ctx);
		int ts = Math.max(48, Math.min(wideCard() ? 112 : lowFx ? 76 : 72, room - 30));
		LinearLayout row = hrow(ctx);
		for (YoldaMedia.Item it : vids) {
			if (row.getChildCount() >= 4) break;
			LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(ts), 1f);
			if (row.getChildCount() > 0) lp.leftMargin = dp(8);
			row.addView(mediaTile(ctx, it, dp(ts), true, v -> playLocalVideo(a, it)), lp);
		}
		for (int i = row.getChildCount(); i < 4; i++) {
			LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(ts), 1f);
			lp.leftMargin = dp(8);
			row.addView(new View(ctx), lp);
		}
		col.addView(row);
		if (room >= ts + 28) {
			TextView last = text(ctx, "Son: " + v0.name() + ((v0.durMs() > 0) ? (" · " + mmss(v0.durMs())) : ""), lowFx ? 15 : 13,
					true, 0xA6FFFFFF);
			YoldaKit.shrinkable(last);
			col.addView(last, topLp(-1, -2, dp(8)));
		}
		s.body = col;
		return s;
	}

	private Spec specChannels(Context ctx, MainActivityDelegate a, boolean radio) {
		List<MediaLib.PlayableItem> all = radio ? radioChannels : tvChannels;
		Spec s = new Spec(all.isEmpty() ? (radio ? "RADYO" : "CANLI YAYIN")
				: (all.size() + (radio ? " İSTASYON" : " KANAL"))); // TV'de kırmızı nokta "canlı"yı söyler
		withOrderButton(ctx, null, radio);
		YoldaPlayHistory.Entry last = lastOf(ctx, radio ? "Radyo" : "TV");
		if (last != null) s.act(last.name(), R.drawable.yi_play, true, (radio ? "Son dinlenen: " : "Son izlenen: ") + last.name(),
				v -> resumeEntry(a, last));
		s.act(radio ? "İstasyonlar" : "Kanallar", R.drawable.yi_grid, last == null, radio ? "Bütün istasyonlar" : "Bütün kanallar",
				v -> ChannelsFragment.openSegment(a, radio));
		int room = room(s);
		List<MediaLib.PlayableItem> picks = pickChannels(all);
		if (picks.isEmpty()) return s;
		boolean names = true; // ad hep görünür: logosu gelmeyen istasyon / kanal ancak adıyla tanınır
		// alçak ekranda büyük yazıyla oda 56 dp'nin altına iniyor: logo 22 dp'ye dek küçülür, hücre taşmaz
		// (dokunma alanı logo + ad birlikte, yine 46 dp'nin üstünde)
		int lh = Math.max(22, Math.min(wideCard() ? 104 : lowFx ? 68 : 60, room - 24));
		List<View> cells = new ArrayList<>();
		for (MediaLib.PlayableItem pi : picks) {
			if (cells.size() >= 4) break;
			LinearLayout cell = vbox(ctx);
			cell.setGravity(Gravity.CENTER_HORIZONTAL);
			View.OnClickListener play = v -> playChannel(a, pi);
			// dokunma alanı logo + ad birlikte (büyük yazıda logo 32 dp'ye iniyor, tek başına küçük kalıyordu)
			View logo = channelLogo(ctx, pi, dp(lh), radio, null);
			logo.setClickable(false);
			cell.addView(logo, new LinearLayout.LayoutParams(-1, dp(lh)));
			if (names) {
				TextView n = text(ctx, pi.getName(), lowFx ? 15 : 12, true, 0xE6FFFFFF);
				n.setGravity(Gravity.CENTER);
				n.setMaxLines(1);
				androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(n, 9, lowFx ? 14 : 12, 1,
						android.util.TypedValue.COMPLEX_UNIT_SP); // "TRT Radyo 1" kesilmesin
				cell.addView(n, topLp(-1, dp(18), dp(4)));
			}
			cell.setContentDescription((radio ? "Çal: " : "Aç: ") + pi.getName());
			cell.setClickable(true);
			cell.setOnClickListener(play);
			pressEffect(cell);
			cells.add(cell);
		}
		int gh = lh + (names ? 24 : 0);
		View g = grid(ctx, cells, 4, gh, room);
		s.body = g;
		if (radio && (room >= gh + 92)) { // çalan (yoksa son dinlenen) istasyon büyük, altında ince ayar çizgisi
			MediaLib.PlayableItem pi = a.getCurrentPlayable();
			String nm = ((pi != null) && pi.isStream() && !pi.isVideo()) ? pi.getName() : (last != null) ? last.name() : picks.get(0).getName();
			int at = 0;
			for (int i = 0; i < all.size(); i++) if (nm.equals(all.get(i).getName())) {
				at = i;
				break;
			}
			LinearLayout col = vbox(ctx);
			TextView big = text(ctx, nm, wideCard() ? 40 : 32, false, 0xFFFFFFFF);
			big.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
			big.setMaxLines(1);
			big.setIncludeFontPadding(false);
			big.setGravity(Gravity.CENTER_VERTICAL);
			androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(big, 16, wideCard() ? 40 : 32, 1,
					android.util.TypedValue.COMPLEX_UNIT_SP);
			col.addView(big, new LinearLayout.LayoutParams(-1, dp(46)));
			col.addView(new me.aap.fermata.ui.view.YoldaTuner(ctx, (at + 0.5f) / Math.max(1, all.size()),
					YoldaKokpitPalette.blend(look(cardOf(YoldaDeck.RADIO)).c1() | 0xFF000000, 0xFFFFFFFF, 0.2f)), topLp(-1, dp(26), dp(4)));
			col.addView(g, topLp(-1, -2, dp(14)));
			s.body = col;
		}
		return s;
	}

	private Spec specFavs(Context ctx, MainActivityDelegate a) {
		List<YoldaDeck.Card> fl = YoldaFavs.load(ctx);
		Spec s = new Spec(fl.isEmpty() ? "FAVORİLER" : (fl.size() + " FAVORİ"));
		withActions(ctx, null, "Favori ekle", this::showFavAddMenu, fl.isEmpty() ? null : "Favorileri düzenle",
				fl.isEmpty() ? null : () -> edit(YoldaDeck.FAVS));
		if (fl.isEmpty()) {
			s.act("Favori ekle", R.drawable.yi_star, true, "Favori ekle", v -> showFavAddMenu());
			return s;
		}
		int room = room(s);
		int cellH = lowFx ? 64 : 60;
		List<View> cells = new ArrayList<>();
		for (YoldaDeck.Card f : fl) {
			if (cells.size() >= 6) break;
			boolean ch = YoldaDeck.TV_CHANNEL.equals(f.type()) || YoldaDeck.RADIO_CHANNEL.equals(f.type());
			String pic = ((f.logo() != null) && !f.logo().isEmpty()) ? f.logo() : null;
			View.OnClickListener go = v -> open(f);
			FrameLayout plate = (FrameLayout) imageTile(ctx, pic, ch ? f.data() : null, dp(36), ch, favKind(f.type()) + ": " + f.title(), go);
			((ImageView) plate.getChildAt(0)).setImageResource(favIcon(f.type()));
			View cell = tileCell(ctx, plate, 0, 0, f.title(), favKind(f.type()), go);
			cell.setOnLongClickListener(v -> {
				YoldaFavs.remove(ctx, f.key());
				me.aap.fermata.ui.view.YoldaStyle.toast(ctx, "Favorilerden çıkarıldı: " + f.title());
				refreshCard(YoldaDeck.FAVS);
				return true;
			});
			cells.add(cell);
		}
		s.body = grid(ctx, cells, 2, cellH, room);
		return s;
	}

	private Spec specNav(Context ctx, MainActivityDelegate a) {
		YoldaMapsNav.Guide gd = YoldaMapsNav.guide();
		if (gd != null) return specGuide(ctx, gd);
		YoldaMapsNav.Arrival ar = YoldaMapsNav.arrival();
		if (ar != null) return specArrival(ctx, ar);
		guideViews = null;
		Spec hero = heroNav(ctx, a);
		if (hero != null) return hero;
		if (heroRoom(true) >= 130) return navIdle(ctx, a);
		Spec s = new Spec("YOL TARİFİ");
		withEditButton(ctx, null, "Navigasyon kısayollarını düzenle", () -> showNavEditor(ctx));
		s.act("Hedef ara", R.drawable.yi_search, true, "Hedef ara: nereye gidiyoruz?", v -> NavFragment.openSearch(a));
		s.act("Sesle", R.drawable.yi_mic, false, "Sesle hedef söyle", v -> a.startVoiceAssistant());
		room(s);
		s.body = navCardContent(ctx, a); // specFooter: arama satırı yok, altta düğme olarak
		return s;
	}

	/** Yol sahnesi zemini (Navigasyon kartının üç hâli); {@code footer}: altta düğme satırı var. */
	private java.util.function.Consumer<FrameLayout> roadDress(Context ctx, MainActivityDelegate a, boolean footer, int moreDp) {
		Fit fz = fit();
		int foot = (footer ? (Math.max(48, fz.chipH()) + 10 + fz.pad()) : 0) + moreDp;
		return f -> YoldaRoad.on(f, YoldaGlass.liquid(ctx) ? YoldaGlass.CARD_RADIUS : 26, YoldaRoad.GUIDE, foot, skyCalm(), a.isCarActivity());
	}

	/** Yol tarifi yokken: yolun üstünde "Nereye gidiyoruz?", kayıtlı yerler yan yana, altta arama ve ses. */
	private Spec navIdle(Context ctx, MainActivityDelegate a) {
		Spec s = new Spec(null);
		s.hero = true;
		s.act("Hedef ara", R.drawable.yi_search, true, "Hedef ara: nereye gidiyoruz?", v -> NavFragment.openSearch(a));
		s.act("Sesle", R.drawable.yi_mic, false, "Sesle hedef söyle", v -> a.startVoiceAssistant());
		int room = heroRoom(true);
		withEditButton(ctx, null, "Navigasyon kısayollarını düzenle", () -> showNavEditor(ctx));
		LinearLayout col = vbox(ctx);
		LinearLayout top = hrow(ctx);
		top.setGravity(Gravity.CENTER_VERTICAL);
		TextView q = text(ctx, "Nereye gidiyoruz?", wideCard() ? 30 : 22, true, 0xFFFFFFFF);
		YoldaKit.shrinkable(q);
		top.addView(q, new LinearLayout.LayoutParams(0, -2, 1f));
		ImageView ed = roundButton(ctx, R.drawable.yi_edit, "Navigasyon kısayollarını düzenle", v -> showNavEditor(ctx));
		top.addView(ed, new LinearLayout.LayoutParams(dp(48), dp(48)));
		col.addView(top);
		col.addView(new View(ctx), new LinearLayout.LayoutParams(-1, 0, 1f));
		android.content.SharedPreferences np = prefs(ctx);
		String home = np.getString("nav_home", null), work = np.getString("nav_work", null);
		LinearLayout row = hrow(ctx);
		int most = wideCard() ? 3 : 2;
		for (NavItem n : navItems(ctx)) {
			if (row.getChildCount() >= most) break;
			String k = n.key();
			View r;
			if (k.equals("home")) r = navRow(ctx, a, "Eve git", "⌂ Ev", "nav_home", home, false);
			else if (k.equals("work")) r = navRow(ctx, a, "İşe git", "İş", "nav_work", work, false);
			else if (k.equals("park")) r = navRow(ctx, "Aracım", null, v -> YoldaRadar.walkToPark(ctx));
			else if (k.equals("search")) continue;
			else {
				String d = n.label();
				r = navRow(ctx, d, null, v -> NavFragment.navigateTo(ctx, d, true));
			}
			GradientDrawable g = new GradientDrawable();
			g.setCornerRadius(dp(999));
			g.setColor(0x52101218);
			g.setStroke(Math.max(1, dp(1)), 0x2EFFFFFF);
			YoldaGlass.paint(r, g);
			LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -1, 1f);
			if (row.getChildCount() > 0) lp.leftMargin = dp(8);
			row.addView(r, lp);
		}
		if (row.getChildCount() > 0) col.addView(row, new LinearLayout.LayoutParams(-1, dp((room >= 190) ? 56 : 48)));
		s.body = col;
		s.dress = roadDress(ctx, a, true, (row.getChildCount() > 0) ? ((room >= 190) ? 56 : 48) : 0); // araba yer düğmelerinin üstünde
		return s;
	}

	// ---- Maps yol tarifi (tasarım: "Yolda · araçta Maps dönüş kartı") ----

	/** Yönlendirme kartının değişen yazıları: Maps her bildirimde kartı yeniden kurmadan yerinde günceller. */
	private static final class GuideViews {
		final String key;
		final ImageView arrow;
		final TextView num, unit, street;
		@Nullable
		final TextView eta, radar;
		@Nullable
		final View fill, rest;

		GuideViews(String key, ImageView arrow, TextView num, TextView unit, TextView street, @Nullable TextView eta,
							 @Nullable TextView radar, @Nullable View fill, @Nullable View rest) {
			this.key = key;
			this.arrow = arrow;
			this.num = num;
			this.unit = unit;
			this.street = street;
			this.eta = eta;
			this.radar = radar;
			this.fill = fill;
			this.rest = rest;
		}
	}

	@Nullable
	private GuideViews guideViews;
	/** Bu sayfada yönlendirme görüldü mü (başlayınca deste bir kez Navigasyon kartına kayar). */
	private boolean guideSeen;

	/** Yer ve duruma göre kartın düzeni: değişmedikçe yazılar yerinde güncellenir. */
	private static String guideKey(YoldaMapsNav.Guide g, int room) {
		return room + "|" + g.near() + "|" + (g.eta() != null) + "|" + (g.arrow() != null) + "|" + (radarAheadText() != null)
				+ "|" + (g.stepStart() > 0);
	}

	@Nullable
	private static String radarAheadText() {
		YoldaRadarCore.Ahead ah = YoldaRadar.ahead;
		return ((ah != null) && (ah.meters() <= 1500)) ? ("Radar " + YoldaDriveCore.distText(ah.meters())) : null;
	}

	private Spec specGuide(Context ctx, YoldaMapsNav.Guide g) {
		int full = heroRoom(false);
		if (full >= 150) { // kartın tamamı yolun kendisi: şerit dönüşü gösterir
			Spec h = new Spec(null);
			h.hero = true;
			h.body = guideBody(ctx, g, full, true);
			h.dress = roadDress(ctx, getActivityDelegate(), false, 0);
			return h;
		}
		Spec s = new Spec("GOOGLE MAPS · YOL TARİFİ");
		int room = room(s); // alt düğme yok: kartın tamamı Maps'i açar
		s.body = guideBody(ctx, g, room, false);
		return s;
	}

	/** {@code road}: arkada yol sahnesi var; yazılar üstte, varış altta, ortası yola kalır. */
	private View guideBody(Context ctx, YoldaMapsNav.Guide g, int room, boolean road) {
		int accent = YoldaStyle.current(ctx).accent | 0xFF000000;
		boolean near = g.near();
		LinearLayout col = vbox(ctx);
		int pad = (near && !road) ? 12 : 0;
		int inner = room - 2 * pad;
		if (near && !road) { // son 100 m: temanın vurgusuyla dolar
			col.setPadding(dp(pad), dp(pad), dp(pad), dp(pad));
			GradientDrawable bg = new GradientDrawable();
			bg.setCornerRadius(dp(20));
			bg.setColor(YoldaStyle.alpha(accent, 0.18f));
			bg.setStroke(dp(2), accent);
			YoldaGlass.paint(col, bg);
		}
		boolean showEta = (g.eta() != null) && (inner >= 120);
		boolean showBar = (g.stepStart() > 0) && (inner >= 110); // dönüşe yaklaştıkça dolar
		int under = (showEta ? 30 : 0) + (showBar ? 20 : 0);
		// kartın eni: dar kartta (dikey telefon) ok ve mesafe bir satırda, sokak altında tam enle (yazı bölünmesin)
		float dn = getResources().getDisplayMetrics().density;
		int widthDp = Math.round(cardW / dn) - 40 - 2 * pad;
		boolean stacked = (widthDp > 0) && (widthDp < 340);
		int box = stacked ? Math.max(52, Math.min(76, Math.round(widthDp * 0.3f)))
				: Math.max(52, Math.min(lowFx ? 128 : 120, inner - under));
		// sokak satırının boyu: ok kutusu ona yer bırakır (alçak kartta yol adı yarım kesiliyordu)
		float line = (lowFx ? 22 : 20) * 1.3f * getResources().getConfiguration().fontScale * YoldaStyle.textScale(ctx);
		if (stacked) box = Math.max(40, Math.min(box, Math.round(inner - under - 12 - line)));
		if (road) box = Math.min(box, Math.max(56, Math.round(inner * 0.34f)));
		int bs = ((box >= 110) && (widthDp >= 420)) ? 76 : (box >= 110) ? (lowFx ? 64 : 60) : (box >= 80) ? (lowFx ? 52 : 48) : (stacked ? 44 : 36);
		if (stacked) { // sayı satıra sığsın ("1,4 km", "300 m")
			int textW = widthDp - box - 14;
			int chars = Math.max(1, YoldaMapsNav.distParts(g.dist())[0].length() + 2);
			bs = Math.max(26, Math.min(Math.min(bs, Math.round(box * 0.8f)), Math.round(textW / (chars * 0.62f))));
		}
		LinearLayout row = hrow(ctx);
		row.setGravity(Gravity.CENTER_VERTICAL);
		ImageView arrow = new ImageView(ctx);
		arrow.setScaleType(ImageView.ScaleType.FIT_CENTER);
		int ap = Math.round(box * 0.16f);
		arrow.setPadding(dp(ap), dp(ap), dp(ap), dp(ap));
		GradientDrawable ab = new GradientDrawable();
		ab.setCornerRadius(dp(Math.max(14, box / 5)));
		ab.setColor(near ? accent : YoldaStyle.alpha(accent, 0.24f));
		YoldaGlass.paintSoft(arrow, ab);
		arrow.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
		row.addView(arrow, new LinearLayout.LayoutParams(dp(box), dp(box)));
		LinearLayout info = vbox(ctx);
		LinearLayout dr = hrow(ctx);
		dr.setGravity(Gravity.BOTTOM);
		TextView num = text(ctx, "", bs, true, 0xFFFFFFFF);
		num.setIncludeFontPadding(false);
		num.setLetterSpacing(-0.03f);
		num.setFontFeatureSettings("tnum");
		num.setSingleLine(true);
		dr.addView(num);
		TextView unit = text(ctx, "", Math.round(bs * 0.42f), true, 0xCCFFFFFF);
		unit.setIncludeFontPadding(false);
		unit.setPadding(dp(6), 0, 0, dp(Math.round(bs * 0.08f)));
		dr.addView(unit);
		info.addView(dr);
		TextView street = text(ctx, "", lowFx ? 22 : 20, true, 0xFFFFFFFF);
		street.setMaxLines((stacked || (box >= 90)) ? 2 : 1);
		street.setEllipsize(TextUtils.TruncateAt.END);
		street.setBreakStrategy(android.text.Layout.BREAK_STRATEGY_SIMPLE);
		street.setHyphenationFrequency(android.text.Layout.HYPHENATION_FREQUENCY_NONE); // sözcük ortadan bölünmesin
		if (!stacked) info.addView(street, topLp(-1, -2, dp(6)));
		LinearLayout.LayoutParams il = new LinearLayout.LayoutParams(0, -2, 1f);
		il.leftMargin = dp(stacked ? 14 : 16);
		row.addView(info, il);
		col.addView(row, new LinearLayout.LayoutParams(-1, -2));
		if (stacked) {
			// alçak kartta ikinci satır yarım kesiliyordu ("…sağa / dönün"): yer yoksa tek satır, sığmazsa küçülür
			if (inner - under - box - 10 < 2 * line) YoldaKit.shrinkable(street);
			col.addView(street, topLp(-1, -2, dp(10)));
		}
		if (road) col.addView(new View(ctx), new LinearLayout.LayoutParams(-1, 0, 1f));
		View fill = null, rest = null;
		if (showBar) {
			LinearLayout bar = hrow(ctx);
			GradientDrawable tb = new GradientDrawable();
			tb.setCornerRadius(dp(4));
			tb.setColor(0x24FFFFFF);
			bar.setBackground(tb);
			fill = new View(ctx);
			GradientDrawable fb = new GradientDrawable();
			fb.setCornerRadius(dp(4));
			fb.setColor(accent);
			fill.setBackground(fb);
			bar.addView(fill, new LinearLayout.LayoutParams(0, -1, 0f));
			rest = new View(ctx);
			bar.addView(rest, new LinearLayout.LayoutParams(0, -1, 1f));
			col.addView(bar, topLp(-1, dp(5), dp(14)));
		}
		TextView eta = null, radar = null;
		String rt = radarAheadText();
		if (showEta || (rt != null)) {
			LinearLayout er = hrow(ctx);
			er.setGravity(Gravity.CENTER_VERTICAL);
			eta = text(ctx, "", lowFx ? 18 : 16, true, 0xD9FFFFFF);
			eta.setFontFeatureSettings("tnum");
			YoldaKit.shrinkable(eta);
			er.addView(eta, new LinearLayout.LayoutParams(0, -2, 1f));
			if (rt != null) {
				radar = text(ctx, "", lowFx ? 15 : 14, true, 0xFF431407);
				radar.setSingleLine(true);
				radar.setGravity(Gravity.CENTER);
				radar.setPadding(dp(12), 0, dp(12), 0);
				GradientDrawable rb = new GradientDrawable();
				rb.setCornerRadius(dp(999));
				rb.setColor(0xFFFDBA74);
				radar.setBackground(rb);
				LinearLayout.LayoutParams rl = new LinearLayout.LayoutParams(-2, dp(34));
				rl.leftMargin = dp(8);
				er.addView(radar, rl);
			}
			col.addView(er, topLp(-1, -2, dp(10)));
		}
		guideViews = new GuideViews(guideKey(g, room), arrow, num, unit, street, eta, radar, fill, rest);
		fillGuide(g, guideViews);
		return col;
	}

	/** Değişen yazıları yerleştir (kart kurulurken ve her Maps güncellemesinde). */
	private void fillGuide(YoldaMapsNav.Guide g, GuideViews v) {
		if (g.arrow() != null) {
			v.arrow.setImageBitmap(g.arrow());
			v.arrow.setImageTintList(null);
		} else {
			int t = YoldaMapsNav.turnOf(g.street());
			v.arrow.setImageResource((t > 0) ? R.drawable.yi_right : (t < 0) ? R.drawable.yi_left : R.drawable.yi_up);
			v.arrow.setImageTintList(ColorStateList.valueOf(g.near() ? (YoldaStyle.current(v.arrow.getContext()).base | 0xFF000000)
					: 0xFFFFFFFF));
		}
		String[] dp = YoldaMapsNav.distParts(g.dist());
		v.num.setText(dp[0]);
		v.unit.setText(dp[1]);
		v.street.setText(g.street().isEmpty() ? "Yol tarifi sürüyor" : g.street());
		if (v.eta != null) v.eta.setText((g.eta() != null) ? g.eta() : "");
		String rt = radarAheadText();
		if ((v.radar != null) && (rt != null)) v.radar.setText(rt);
		if ((v.fill != null) && (v.rest != null)) {
			float p = g.progress();
			((LinearLayout.LayoutParams) v.fill.getLayoutParams()).weight = p;
			((LinearLayout.LayoutParams) v.rest.getLayoutParams()).weight = 1f - p;
			v.fill.requestLayout();
		}
		v.num.setContentDescription(g.dist() + " sonra"); // ekran okuyucu: "300 m sonra", ardından sokak
	}

	/** Radar kartının değişen yazıları (önde radar varken); kart yeniden kurulmadan güncellenir. */
	private record AheadViews(TextView num, TextView unit, TextView note, YoldaWave bar) {
	}

	@Nullable
	private AheadViews aheadViews;

	/** Radar kartının arkasındaki yol (manzaralı kartta). */
	@Nullable
	private me.aap.fermata.ui.view.YoldaScenery aheadScene;
	private boolean aheadShown;

	/** Önde radar varken kart: kalan yol çok büyük, altında yaklaştıkça dolan ince çizgi. Radar yokken eski düzen (null). */
	@Nullable
	private Spec specRadarAhead(Context ctx) {
		aheadViews = null;
		aheadShown = YoldaRadar.isEnabled(ctx) && (YoldaRadar.aheadMeters() >= 0);
		if (!aheadShown) return null;
		Spec s = new Spec("RADAR ÖNDE");
		s.act("Radar listesi", R.drawable.yi_radar, false, "Radarları aç", v -> getActivityDelegate().showFragment(R.id.yolda_radar_fragment));
		boolean scene = wideCard() && (heroRoom(true) >= 130); // arkada yol, kameranın direği gerçek uzaklığında
		int room = scene ? heroRoom(true) : room(s);
		LinearLayout col = vbox(ctx);
		LinearLayout r = hrow(ctx);
		r.setGravity(Gravity.BOTTOM);
		int bs = Math.max(40, Math.min(bigCard() ? 92 : 72, Math.round((room - 70) * 0.72f)));
		TextView num = text(ctx, "", bs, true, 0xFFFFFFFF);
		num.setIncludeFontPadding(false);
		num.setLetterSpacing(-0.03f);
		num.setFontFeatureSettings("tnum");
		num.setSingleLine(true);
		r.addView(num);
		TextView unit = text(ctx, "", Math.round(bs * 0.38f), true, 0xD9FFFFFF);
		unit.setIncludeFontPadding(false);
		unit.setPadding(dp(8), 0, 0, dp(bs * 0.09f));
		r.addView(unit);
		col.addView(r);
		YoldaWave bar = new YoldaWave(ctx, 5);
		col.addView(bar, topLp(-1, dp(14), dp(8)));
		TextView note = text(ctx, "", lowFx ? 19 : 17, true, 0xE6FFFFFF);
		YoldaKit.shrinkable(note);
		col.addView(note, topLp(-1, -2, dp(6)));
		s.body = col;
		aheadScene = null;
		if (scene) {
			s.body = sceneryText(ctx, col, null, 0);
			aheadScene = new me.aap.fermata.ui.view.YoldaScenery(ctx, me.aap.fermata.ui.view.YoldaScenery.RADAR, 1500, 0, 0);
			scenery(ctx, s, cardOf(YoldaDeck.RADAR), aheadScene);
		}
		aheadViews = new AheadViews(num, unit, note, bar);
		fillAhead();
		return s;
	}

	private void fillAhead() {
		AheadViews v = aheadViews;
		YoldaRadarCore.Ahead ah = YoldaRadar.ahead;
		if ((v == null) || (ah == null)) return;
		String[] d = YoldaMapsNav.distParts(YoldaDriveCore.distText(ah.meters()));
		boolean over = YoldaRadar.over();
		v.num().setText(d[0]);
		v.unit().setText(d[1]);
		v.num().setTextColor(over ? 0xFFFF8A8A : 0xFFFFFFFF);
		int lim = (ah.cam().limit() > 0) ? ah.cam().limit() : YoldaRadar.limit;
		String tx = ah.cam().label() + ((lim > 0) ? (" · sınır " + lim) : "") + ((YoldaRadar.speed >= 0) ? (" · hızın " + YoldaRadar.speed) : "");
		if (!TextUtils.equals(v.note().getText(), tx)) v.note().setText(tx);
		v.bar().setColors(0x38FFFFFF, over ? 0xFFFF6B6B : 0xFFFDBA74);
		v.bar().setProgress(1f - Math.min(1500, ah.meters()) / 1500f);
		if (aheadScene != null) aheadScene.set(Math.round(ah.meters() / 10f) * 10, lim, over ? 1 : 0);
	}

	/** Zemin ışığı: radar yaklaşınca amber, sınır aşılınca kırmızı; Pano / Panel / Izgara'da çalan kapağın rengi. */
	private void applyLight() {
		me.aap.fermata.ui.view.YoldaGlow g = rootGlow();
		if (g == null) return;
		int m = YoldaRadar.aheadMeters();
		g.setAlert(YoldaRadar.over() ? 0xFFD9383F : ((m >= 0) && (m <= 800)) ? 0xFFE08A12 : 0);
		g.setCover(phoneBuilt ? YoldaArt.current() : null);
	}

	/** Kapak zeminli kartlar (Şimdi çalıyor, Müzik kutusu): kapak değişince hepsi birlikte değişir. */
	private final java.util.Set<YoldaCover> covers = java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());

	private final Runnable artListener = () -> {
		if (!isAdded() || (root == null)) return;
		for (YoldaCover c : covers.toArray(new YoldaCover[0])) c.set(YoldaArt.current());
		applyLight();
		if (phoneBuilt) updatePhoneLive();
	};

	/** Pano oynatıcısının zemini. */
	@Nullable
	private YoldaRoad phRoad;

	/** Panel oynatıcısının önizleme alanındaki canlı yol. */
	@Nullable
	private YoldaRoad dashRoad;

	/** Testler için: kapağı görünen kart sayısı (destede müzik kartı da sayılır). */
	int coversForTest() {
		int n = ((heroArt != null) && !phoneBuilt) ? 1 : 0;
		for (YoldaCover c : covers) if (c.shown()) n++;
		if ((phRecord != null) && phRecord.isShown() && (YoldaArt.current() != null)) n++;
		if ((phRoad != null) && panoWideBuilt && !gridBuilt && !dashBuilt && phRoad.coverShown()) n++;
		return n;
	}

	/** Testler için: oynatıcının görüntü alanı. */
	@Nullable
	FrameLayout artForTest() {
		return phArt;
	}

	/** Testler için: bu ad ve sanatçı çalıyormuş gibi (null: gerçek). */
	@Nullable
	static volatile String[] songForTest;

	/** Testler için: radar durumunun değiştiğini bildir. */
	/** Testler: video kartın içinde oynarken önüne zemin konmuyor mu. */
	boolean videoClearForTest() {
		boolean was = panoBuiltWithVideo;
		android.graphics.drawable.Drawable bg = phArt.getBackground();
		try {
			panoBuiltWithVideo = true;
			phArt.setBackground(null);
			updateRecord((phRecord != null) ? phRecord : new YoldaRecord(requireContext(), true), true, true);
			return phArt.getBackground() == null;
		} finally {
			panoBuiltWithVideo = was;
			phArt.setBackground(bg);
		}
	}

	void radarChangedForTest() {
		radarListener.run();
	}

	/** Hava, spor ve deprem kartlarını eldeki (denemede verilen) bilgiyle yeniler. */
	@androidx.annotation.VisibleForTesting
	void sceneryForTest(@Nullable YoldaWeather.Now w) {
		if (w != null) weather = w;
		for (String t : new String[]{YoldaDeck.WEATHER, YoldaDeck.SPORTS, YoldaDeck.QUAKE}) refreshCard(t);
	}

	private YoldaCover coverOn(View v, int radiusDp, int kind) {
		YoldaCover c = YoldaCover.on(v, radiusDp, kind);
		if (YoldaMetal.on(v.getContext())) return c; // metalde kapak kartı doldurmaz, plağın ortasında döner
		c.set(YoldaArt.current());
		covers.add(c);
		return c;
	}

	/** Pano / Panel / Izgara / telefon kutusu: hava kutusu gökyüzü, müzik kutusu çalan kapak olur; sayfası dokunulan yerden büyür. */
	private void dressTile(View f, YoldaDeck.Card c, int radiusDp, float scene) {
		dressTile(f, c, radiusDp, scene, false);
	}

	/** {@code wide}: sahne sağ yarıda boydan boya (Pano'nun geniş kartı). */
	private void dressTile(View f, YoldaDeck.Card c, int radiusDp, float scene, boolean wide) {
		f.setOnClickListener(v -> {
			me.aap.fermata.ui.view.YoldaMotion.from(v);
			open(c);
		});
		boolean metal = YoldaMetal.on(f.getContext()); // sahneler metalin tonunda; gökyüzü ve kapak kutuyu doldurmaz
		if (YoldaDeck.NAV.equals(c.type())) YoldaRoad.on(f, radiusDp, YoldaRoad.TILE, 0, skyCalm(), false);
		if (!metal && YoldaDeck.WEATHER.equals(c.type()) && (weather != null))
			YoldaSkyCard.on(f, weather.code(), YoldaWeather.nightNow(), radiusDp, false, skyCalm());
		else if (!YoldaDeck.NAV.equals(c.type())) {
			Look lk = look(c);
			YoldaScene s = YoldaScene.on(f, c.type(), lk.c1(), lk.c2(), radiusDp, true, isCar());
			if (s != null) s.power(scene);
			if ((s != null) && (scene >= 1f)) s.live(f.getContext(), liveOf(f.getContext(), c.type()), lk.c1()); // veri varsa süs yerine o
			if ((s != null) && wide) s.wide();
			if (!metal && YoldaDeck.MUSIC.equals(c.type())) coverOn(f, radiusDp, YoldaCover.ROW).still(); // çalınca kapak plağın üstüne gelir
		}
	}

	/** Kartın canlı göstergesi (bilgi yoksa null: kart süs çizimini gösterir). */
	@Nullable
	private me.aap.fermata.ui.view.YoldaLive.Data liveOf(Context ctx, String type) {
		MediaLib lib = getActivityDelegate().getLib();
		me.aap.fermata.ui.view.YoldaLive.loader = (key, done) -> {
			if (!key.startsWith("i:")) {
				lib.getBitmap(key, true, true).main().onCompletion((b, err) -> done.accept(b));
				return;
			}
			lib.getItem(key.substring(2)).main().onCompletion((it, err) -> {
				if (it == null) done.accept(null);
				else it.getIconUri().main().onCompletion((u, e2) -> {
					if (u == null) done.accept(null);
					else lib.getBitmap(u.toString(), true, true).main().onCompletion((b, e3) -> done.accept(b));
				});
			});
		};
		String hd = trafficDest(ctx, "nav_home"), wd = trafficDest(ctx, "nav_work");
		return YoldaLiveData.of(ctx, type, weather, (hd != null) ? trafficEta.get(hd) : null, (wd != null) ? trafficEta.get(wd) : null, nowType);
	}

	private static final String[] LIVE_TILES = {YoldaDeck.RADAR, YoldaDeck.PARK, YoldaDeck.PHARMACY, YoldaDeck.CHARGER, YoldaDeck.PRAYER, YoldaDeck.CALENDAR,
			YoldaDeck.NOTES, YoldaDeck.STATUS, YoldaDeck.QUAKE, YoldaDeck.FUEL, YoldaDeck.FX, YoldaDeck.TRIPS, YoldaDeck.SPORTS, YoldaDeck.CARCARE,
			YoldaDeck.MUSIC, YoldaDeck.TV, YoldaDeck.RADIO, YoldaDeck.YOUTUBE};
	private final java.util.Map<String, Integer> liveSeen = new java.util.HashMap<>();
	private long liveTickAt;

	/** Göstergeler ekranda dururken de güncel kalır: verisi değişen kutu yerinde tazelenir (basılıyken dokunulmaz). */
	private void liveTick(Context ctx) {
		long now = android.os.SystemClock.elapsedRealtime();
		if ((now - liveTickAt < 15_000) || isHidden() || (root == null)) return;
		liveTickAt = now;
		for (String ty : LIVE_TILES) {
			View old = phoneTileViews.get(ty);
			if ((old == null) || !old.isAttachedToWindow() || old.isPressed()) continue;
			var d = liveOf(ctx, ty);
			int h = (d == null) ? 0 : d.hash();
			Integer was = liveSeen.put(ty, h);
			if ((was == null) || (was == h)) continue;
			me.aap.fermata.ui.view.YoldaLive.quiet = true;
			try {
				refreshPhoneTile(ty);
			} finally {
				me.aap.fermata.ui.view.YoldaLive.quiet = false;
			}
		}
	}

	/** Şu an çalan kartın türü (ses çıkmıyorsa boş): o kartın göstergesi sesle oynar. */
	private String nowType = "";

	private void nowType(@Nullable MediaLib.PlayableItem pi, boolean playing, boolean song) {
		String ty = !playing || (pi == null) ? "" : pi.isStream() ? (pi.isVideo() ? YoldaDeck.TV : YoldaDeck.RADIO)
				: (pi instanceof YoldaStreamItem) ? (pi.isVideo() ? YoldaDeck.MEDIA : YoldaDeck.PODCAST)
				: (song || !pi.isVideo()) ? YoldaDeck.MUSIC : YoldaDeck.YOUTUBE;
		if (ty.equals(nowType)) return;
		String old = nowType;
		nowType = ty;
		if (root == null) return;
		root.post(() -> {
			for (String k : new String[]{old, ty}) if (!k.isEmpty()) refreshPhoneTile(k);
		});
	}

	/** Pano kutusu, geniş kart ve Tek Cam satırı için: tek bakış değeri, yoksa kartın bildiği son şey. */
	@Nullable
	private Glance liveGlance(Context ctx, String type) {
		Glance g = glance(ctx, type);
		if (g != null) return g;
		try {
			switch (type) {
				case YoldaDeck.STATUS -> {
					int[] b = StatusFragment.battery(ctx);
					return (b[0] < 0) ? null : new Glance("%" + b[0], (b[1] == 1) ? "Şarj oluyor" : "Pil", "", K_SUB);
				}
				case YoldaDeck.RADAR -> {
					int m = YoldaRadar.aheadMeters();
					if (m >= 0) return new Glance(YoldaDriveCore.distText(m), "sıradaki radar", "", K_SUB);
					int n = YoldaLiveData.around(liveOf(ctx, type));
					return (n == 0) ? null : new Glance(n + " radar", "5 km içinde", "", K_SUB);
				}
				case YoldaDeck.NAV -> { // Ev ya da İş süresi biliniyorsa o
					for (String k : new String[]{"nav_home", "nav_work"}) {
						String to = trafficDest(ctx, k);
						YoldaTraffic.Eta e = (to != null) ? trafficEta.get(to) : null;
						if (e != null) return new Glance((k.equals("nav_home") ? "Eve " : "İşe ") + e.minutes() + " dk", "", YoldaTraffic.note(e), YoldaTraffic.noteColor(e));
					}
				}
				case YoldaDeck.EQ -> {
					return new Glance(me.aap.fermata.media.engine.YoldaEq.current(ctx), "Ses ayarı", "", K_SUB);
				}
				case YoldaDeck.CALLS -> {
					YoldaCalls.Contact p = YoldaCalls.lastFavorite(ctx);
					return (p == null) ? null : new Glance(p.name(), "Son aranan", "", K_SUB);
				}
				case YoldaDeck.NEWS -> {
					List<YoldaInfo.News> l = YoldaInfo.news(ctx, false);
					return l.isEmpty() ? null : new Glance(YoldaCardStats.headline(l.get(0).title(), 40), "Son dakika", "", K_SUB);
				}
				case YoldaDeck.YOUTUBE -> {
					for (YoldaPlayHistory.Entry e : YoldaPlayHistory.all(ctx)) {
						if (!type.equals(YoldaLiveData.cardOf(e.kind()))) continue;
						return new Glance(YoldaCardStats.headline(e.name(), 40), "Son izlenen", YoldaPlayHistory.ago(e.at(), System.currentTimeMillis()), K_SUB);
					}
				}
				default -> {
				}
			}
		} catch (Throwable ignore) { // kısa bilgi kartı asla bozmasın
		}
		return null;
	}

	/** Kutunun sağ üstünde sahnesi var mı: küçük simge ve etiket onun yerinde durmaz. */
	private boolean pictured(Context ctx, YoldaDeck.Card c) {
		if (YoldaDeck.WEATHER.equals(c.type()) && (weather != null)) return YoldaMetal.on(ctx);
		return YoldaMetal.on(ctx) || YoldaScene.has(c.type());
	}

	/** Gökyüzü renginin sadeleşmesi: asil ve yumuşak temada daha koyu ve soluk. */
	private float skyCalm() {
		return noble() ? 0.45f : ((t != null) && (t.cards == YoldaStyle.CARDS_SOFT)) ? 0.25f : 0f;
	}

	private Spec specArrival(Context ctx, YoldaMapsNav.Arrival ar) {
		guideViews = null;
		Spec s = new Spec("VARDIN");
		s.act("Park yeri", R.drawable.yi_parking, true, "Park yerini kaydet", v -> {
			YoldaStyle.toast(ctx, YoldaRadar.savePark(ctx) ? "Park yeri kaydedildi" : "Konum henüz bilinmiyor");
			YoldaMapsNav.dismissArrival();
		});
		s.act("Kapat", R.drawable.yi_close, false, "Varış kartını kapat", v -> YoldaMapsNav.dismissArrival());
		int room = room(s);
		int accent = YoldaStyle.current(ctx).accent | 0xFF000000;
		// etiket "VARDIN"; gövdede hedefin adı (yer kadar satır, kesilmez), altında süre
		String where = (ar.where() != null) ? ar.where() : "Hedefe vardın";
		String took = (ar.tookMs() >= 60_000) ? (YoldaCardStats.elapsed(ar.tookMs()) + " sürdü") : null;
		s.body = textBody(ctx, where, took, YoldaKokpitPalette.blend(accent, 0xFFFFFFFF, 0.3f), room);
		return s;
	}

	/** Navigasyon kartı destede görünüyor mu (görünmüyorsa başka sayfalardaki gibi yol şeridi çıkar). */
	public boolean showsNavCard() {
		return !phoneBuilt && (deck != null) && (deck.indexOf(YoldaDeck.NAV) >= 0) && isAdded() && !isHidden();
	}

	/** Maps yönlendirmesi değişti: düzen aynıysa yazılar yerinde, değilse kart yeniden kurulur. */
	private final Runnable mapsListener = () -> {
		if (!isAdded()) return;
		YoldaMapsNav.Guide g = YoldaMapsNav.guide();
		boolean started = (g != null) && !guideSeen;
		guideSeen = (g != null);
		if (phoneBuilt || (deck == null)) return;
		int i = deck.indexOf(YoldaDeck.NAV);
		if (i < 0) return;
		GuideViews v = guideViews;
		if ((g != null) && (v != null) && v.num.isAttachedToWindow()) {
			String key = guideKey(g, Integer.parseInt(v.key.substring(0, v.key.indexOf('|'))));
			if (key.equals(v.key)) {
				fillGuide(g, v);
				if (started && !isHidden()) scrollToCard(i);
				return;
			}
		}
		refreshCard(YoldaDeck.NAV);
		if (started && !isHidden()) scrollToCard(i); // yol tarifi başladı: kart öne
	};

	private Spec specPark(Context ctx, YoldaDeck.Card c) {
		double[] pk = YoldaRadar.park(ctx);
		Spec s = new Spec((pk != null) ? "ARACIN BURADA" : "PARK YERİ");
		View.OnClickListener save = v -> {
			YoldaStyle.toast(ctx, YoldaRadar.savePark(ctx) ? "Park yeri kaydedildi" : "Konum henüz bilinmiyor");
			refreshCard(YoldaDeck.PARK);
		};
		if (pk == null) {
			s.act("Buraya park ettim", R.drawable.yi_parking, true, "Buraya park ettim", save);
			return s;
		}
		s.act("Yürüyerek git", R.drawable.yi_nav, true, "Aracıma yürüyerek git", v -> YoldaRadar.walkToPark(ctx));
		s.act("Park ettim", R.drawable.yi_parking, false, "Buraya park ettim", save);
		int room = room(s);
		long now = System.currentTimeMillis();
		String ago = YoldaCardStats.elapsed(now - (long) pk[2]);
		CharSequence big;
		String l1;
		if (!Double.isNaN(YoldaRadar.lat)) {
			double m = YoldaRadarCore.dist(YoldaRadar.lat, YoldaRadar.lon, pk[0], pk[1]);
			big = (m < 30) ? "Yanında" : spanUnits(YoldaDriveCore.distText(m));
			l1 = ((m > 8000) || (m < 30)) ? (YoldaCardStats.ago(now - (long) pk[2]) + " park ettin") : ("Yürüyerek " + YoldaCardStats.walkMin(m) + " dk · " + YoldaCardStats.ago(now - (long) pk[2])); // başka şehirdeyken "133252 dk" yazıyordu
		} else {
			big = spanUnits(ago);
			l1 = "park edeli";
		}
		YoldaNotes.Reminder pr = null;
		for (YoldaNotes.Reminder r : YoldaNotes.reminders(ctx)) if (r.text().equals(YoldaAnswers.PARK_MSG)) pr = r;
		String l2 = (pr != null) ? ("⏰ Park süresi " + YoldaNotes.left(pr.due(), now) + " sonra doluyor") : null;
		s.body = bigBody(ctx, iconBox(ctx, R.drawable.yi_parking, 0xFF34D399), big, 0xFFFFFFFF, l1, l2, 0xFFFDE68A, room);
		return s;
	}

	private Spec specTrips(Context ctx, MainActivityDelegate a) {
		Spec s = new Spec("BU HAFTA");
		List<YoldaRadar.TripItem> tl = YoldaRadar.tripItems(ctx);
		s.act("Ayrıntılar", R.drawable.yi_list, true, "Yolculuk geçmişi", v -> {
			TripFragment.showIndex = 0;
			a.showFragment(R.id.yolda_trip_fragment);
		});
		if (!a.isCarActivity()) { // telefonda elle başlat / bitir (araçta bağlanınca kendiliğinden)
			boolean on = YoldaRadar.tripActive();
			s.act(on ? "Bitir" : "Başlat", on ? R.drawable.yi_close : R.drawable.yi_play, false,
					on ? "Yolculuğu bitir" : "Yolculuğu başlat", v -> {
						YoldaStyle.toast(ctx, on ? YoldaRadar.stopTripByHand(ctx) : YoldaRadar.startTripByHand(ctx));
						refreshCard(YoldaDeck.TRIPS);
					});
		}
		int room = room(s);
		List<YoldaDriveCore.TripRec> recs = new ArrayList<>();
		for (YoldaRadar.TripItem ti : tl) recs.add(ti.rec());
		YoldaCardStats.Week wk = YoldaCardStats.week(recs, System.currentTimeMillis());
		if (wk.count() == 0) return s;
		java.util.Locale tr = new java.util.Locale("tr");
		int todayM = ((wk.today() >= 0) && (wk.today() < wk.dayMeters().length)) ? wk.dayMeters()[wk.today()] : 0;
		// sürüş puanı (Yolculuklar kartıyla birleşik): sağda puan halkası, yer varsa altta olay hapları
		List<YoldaDriveCore.DriveScore> scs = new ArrayList<>();
		for (YoldaRadar.TripItem ti : tl) scs.add(ti.score());
		YoldaCardStats.DriveWeek dw = YoldaCardStats.driveWeek(recs, scs, System.currentTimeMillis());
		boolean ring = (dw.score() >= 0) && (room >= 96);
		boolean pills = ring && (room >= 170);
		View km = bigBody(ctx, null, spanUnits(String.format(tr, "%.0f km", wk.meters() / 1000f)), 0xFFFFFFFF,
				((ring && !wideCard()) ? "" : (YoldaCardStats.elapsed(wk.ms()) + " · ")) + wk.count() + " yolculuk", // dar kartta halka yanında süre sığmıyor
				(todayM > 0) ? String.format(tr, "Bugün %.0f km", todayM / 1000f) : ("ort. " + YoldaCardStats.avgKmh(wk) + " km/s"),
				0xFFA5B4FC, pills ? (room - 56) : room);
		if (!ring) {
			s.body = km;
			return s;
		}
		LinearLayout col = vbox(ctx);
		LinearLayout row = hrow(ctx);
		row.setGravity(Gravity.CENTER_VERTICAL);
		row.addView(km, new LinearLayout.LayoutParams(0, -2, 1f));
		LinearLayout.LayoutParams sbl = new LinearLayout.LayoutParams(-2, -2);
		sbl.leftMargin = dp(12); // "2 yolculuk" kutuya yapışıyordu
		row.addView(scoreBox(ctx, dw), sbl);
		col.addView(row, new LinearLayout.LayoutParams(-1, -2));
		if (pills) {
			LinearLayout pr = hrow(ctx);
			pr.addView(eventPill(ctx, "Ani fren", String.valueOf(dw.brakes()), 0xFFFFFFFF), weightLp(0));
			pr.addView(eventPill(ctx, "Sert kalkış", String.valueOf(dw.accels()), 0xFFFFFFFF), weightLp(8));
			long om = dw.overMs();
			String ov = (om < 60_000) ? ((om / 1000) + " sn") : ((om / 60_000) + " dk");
			pr.addView(eventPill(ctx, "Hız aşımı", ov, (om > 0) ? 0xFFFDBA74 : 0xFFFFFFFF), weightLp(8));
			col.addView(pr, topLp(-1, dp(44), dp(12)));
		}
		s.body = col;
		return s;
	}

	private LinearLayout.LayoutParams weightLp(int leftDp) {
		LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -1, 1f);
		lp.leftMargin = dp(leftDp);
		return lp;
	}

	/** Sürüş puanı kutusu: halka (puan ortada) ve geçen haftayla fark. */
	private View scoreBox(Context ctx, YoldaCardStats.DriveWeek dw) {
		LinearLayout b = hrow(ctx);
		b.setGravity(Gravity.CENTER_VERTICAL);
		b.setBackground(softBg(22));
		b.setPadding(dp(10), dp(10), dp(14), dp(10));
		int sz = lowFx ? 80 : 72;
		b.addView(new YoldaScoreRing(ctx, dw.score(), lowFx ? 26 : 24), new LinearLayout.LayoutParams(dp(sz), dp(sz)));
		LinearLayout t = vbox(ctx);
		t.addView(text(ctx, "Sürüş puanı", lowFx ? 13 : 12, false, 0xBFFFFFFF));
		int diff = (dw.prevScore() >= 0) ? (dw.score() - dw.prevScore()) : 0;
		String d = (dw.prevScore() < 0) ? "bu hafta" : (diff > 0) ? ("▲ " + diff + " puan iyi") : (diff < 0) ? ("▼ " + (-diff) + " puan düşük") : "geçen haftayla aynı";
		t.addView(text(ctx, d, lowFx ? 15 : 14, true, (diff < 0) ? 0xFFFDBA74 : 0xFF6EE7B7));
		LinearLayout.LayoutParams tl = new LinearLayout.LayoutParams(-2, -2);
		tl.leftMargin = dp(12);
		b.addView(t, tl);
		b.setContentDescription("Sürüş puanı " + dw.score() + " / 100, " + d);
		return b;
	}

	/** Olay hapı: soluk ad, kalın değer ("Ani fren 2"). */
	private View eventPill(Context ctx, String label, String value, int valueColor) {
		TextView t = text(ctx, "", lowFx ? 15 : 14, false, 0xBFFFFFFF);
		android.text.SpannableStringBuilder sb = new android.text.SpannableStringBuilder(label + "  ");
		int st = sb.length();
		sb.append(value);
		sb.setSpan(new android.text.style.StyleSpan(Typeface.BOLD), st, sb.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
		sb.setSpan(new android.text.style.ForegroundColorSpan(valueColor), st, sb.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
		t.setText(sb);
		t.setGravity(Gravity.CENTER);
		t.setSingleLine(true);
		YoldaKit.shrinkable(t);
		t.setBackground(softBg(999));
		return t;
	}

	private Spec specWeather(Context ctx, YoldaDeck.Card c) {
		YoldaWeather.Now w = weather;
		Spec s = new Spec((w == null) ? "HAVA DURUMU" : up(shortCond(w.code()) + (w.place().isEmpty() ? "" : (" · " + w.place())))); // uzun yer adı kesilirse durum görünsün
		YoldaRouteWeather.Route rw = YoldaRouteWeather.current();
		if ((w != null) && (rw == null)) {
			Spec hero = heroWeather(ctx, c, w);
			if (hero != null) return hero;
		}
		if (rw != null) s.act("Rota havası", R.drawable.yi_nav, true, "Rota boyunca hava: " + rw.to(), v -> {
			WeatherFragment.showRoute = true;
			open(c);
		});
		else s.act("Saatlik", R.drawable.yi_history, true, "Saatlik ve 7 günlük tahmin", v -> open(c));
		if (w != null) s.act("Dinle", R.drawable.yi_volume, false, "Hava durumunu sesli söyle", v -> {
			int[] hl = hiLo(w);
			String al = YoldaWeather.driveAlert(w);
			YoldaSpeak.sayAlways(ctx, w.place() + ", " + w.temp() + " derece, " + YoldaWeather.text(w.code()) + ". En yüksek "
					+ hl[0] + ", en düşük " + hl[1] + " derece." + (al.isEmpty() ? "" : (" Dikkat: " + al)) + routeSpoken(rw));
		});
		int room = room(s);
		if (w == null) return s;
		int[] hl = hiLo(w);
		String al = YoldaWeather.driveAlert(w);
		String l2;
		int l2c;
		if (!al.isEmpty()) {
			l2 = "⚠ " + al;
			l2c = 0xFFFDBA74;
		} else if (!YoldaWeather.changeHint(w).isEmpty()) {
			l2 = YoldaWeather.changeHint(w);
			l2c = 0xFF7DD3FC;
		} else {
			l2 = "Rüzgâr " + w.wind() + " km/s";
			l2c = 0xA6FFFFFF;
		}
		// rota boyunca hava: yer varsa gövdenin altında kutu; yoksa ikinci satırda en önemli durak
		boolean box = (rw != null) && (room >= 190);
		if ((rw != null) && !box) {
			YoldaRouteWeather.Stop ws = YoldaRouteWeather.worst(rw.stops());
			YoldaRouteWeather.Stop show = (ws != null) ? ws : rw.stops().get(rw.stops().size() - 1);
			l2 = "Rotada " + show.place() + " " + YoldaRouteWeather.hhmm(show.etaMs()) + " · " + YoldaRouteWeather.cond(show.code(), show.temp());
			l2c = (ws != null) ? 0xFFFDBA74 : 0xFF7DD3FC;
		}
		View route = box ? routeBox(ctx, rw, false) : null;
		int boxDp = 0;
		if (route != null) {
			route.measure(0, 0);
			boxDp = Math.round(route.getMeasuredHeight() / ctx.getResources().getDisplayMetrics().density);
		}
		View main = bigBody(ctx, emojiBox(ctx, YoldaWeather.emojiNow(w.code())), w.temp() + "°", 0xFFFFFFFF,
				YoldaWeather.text(w.code()) + " · En yüksek " + hl[0] + "° · En düşük " + hl[1] + "°", l2, l2c,
				box ? (room - boxDp - 10) : room);
		if (!box) {
			s.body = main;
			return s;
		}
		LinearLayout col = vbox(ctx);
		col.addView(main);
		main.measure(View.MeasureSpec.makeMeasureSpec(Math.max(dp(200), cardW - dp(40)), View.MeasureSpec.EXACTLY), 0);
		if (main.getMeasuredHeight() + dp(10 + boxDp) > dp(room)) route = routeBox(ctx, rw, true); // varış satırı kutunun dibinde kesiliyordu
		col.addView(route, topLp(-1, -2, dp(10)));
		s.body = col;
		return s;
	}

	/** Sesli hava durumuna rota: en önemli durak ve varış. */
	private static String routeSpoken(@Nullable YoldaRouteWeather.Route rw) {
		if (rw == null) return "";
		YoldaRouteWeather.Stop ws = YoldaRouteWeather.worst(rw.stops());
		YoldaRouteWeather.Stop end = rw.stops().get(rw.stops().size() - 1);
		String s = "";
		if (ws != null) s += " Rotada dikkat: " + ws.place() + ", saat " + YoldaRouteWeather.hhmm(ws.etaMs()) + " civarı "
				+ YoldaWeather.text(ws.code()) + ", " + ws.temp() + " derece.";
		return s + " Varışta " + end.place() + " " + YoldaWeather.text(end.code()) + ", " + end.temp() + " derece.";
	}

	/** Hava kartında rota kutusu: "ROTADA · ANKARA'YA 4 SA 40 DK", en önemli durak, varış. */
	private View routeBox(Context ctx, YoldaRouteWeather.Route rw, boolean brief) {
		YoldaRouteWeather.Stop ws = YoldaRouteWeather.worst(rw.stops());
		YoldaRouteWeather.Stop end = rw.stops().get(rw.stops().size() - 1);
		boolean warn = (ws != null) && (YoldaRouteWeather.hazard(ws.code(), ws.temp()) >= 2);
		int ac = warn ? 0xFFFDBA74 : 0xFF7DD3FC;
		LinearLayout b = vbox(ctx);
		GradientDrawable g = new GradientDrawable();
		g.setCornerRadius(dp(18));
		g.setColor((ac & 0x00FFFFFF) | 0x1F000000);
		g.setStroke(Math.max(1, dp(1)), (ac & 0x00FFFFFF) | 0x59000000);
		YoldaGlass.paint(b, g);
		b.setTag("rota_kutusu");
		b.setPadding(dp(14), dp(brief ? 7 : 10), dp(14), dp(brief ? 7 : 10));
		TextView l = text(ctx, up("Rotada · " + rw.to() + " · " + YoldaDriveCore.duration(rw.durationMs())), lowFx ? 13 : 12, true, ac);
		l.setLetterSpacing(0.08f);
		l.setSingleLine(true);
		l.setEllipsize(TextUtils.TruncateAt.END);
		b.addView(l);
		YoldaRouteWeather.Stop key = (ws != null) ? ws : end;
		TextView m = text(ctx, key.place() + " · " + YoldaRouteWeather.hhmm(key.etaMs()) + "  " + YoldaRouteWeather.cond(key.code(), key.temp()),
				lowFx ? 17 : 16, true, (ws != null) ? ac : 0xFFFFFFFF);
		m.setSingleLine(true);
		m.setEllipsize(TextUtils.TruncateAt.END);
		b.addView(m, topLp(-1, -2, dp(4)));
		if ((key != end) && !brief) {
			TextView e = text(ctx, "Varış " + end.place() + " " + YoldaRouteWeather.hhmm(end.etaMs()) + " · "
					+ YoldaRouteWeather.cond(end.code(), end.temp()), lowFx ? 14 : 13, false, 0xCCFFFFFF);
			e.setSingleLine(true);
			e.setEllipsize(TextUtils.TruncateAt.END);
			b.addView(e, topLp(-1, -2, dp(2)));
		}
		b.setContentDescription("Rota boyunca hava. " + key.place() + " saat " + YoldaRouteWeather.hhmm(key.etaMs()) + " "
				+ YoldaRouteWeather.cond(key.code(), key.temp()) + ". Varış " + end.place() + " " + YoldaRouteWeather.cond(end.code(), end.temp()));
		return b;
	}

	private Spec specPharmacy(Context ctx, YoldaDeck.Card c) {
		Spec s = new Spec("NÖBETÇİ ECZANE");
		boolean anyStar = !YoldaPharmacy.stars(ctx, "ilce").isEmpty() || !YoldaPharmacy.stars(ctx, "il").isEmpty();
		withActions(ctx, null, "Eczane yeri ekle (il / ilçe seç, yıldızla)", () -> open(c),
				anyStar ? "Yıldızlı eczane yerlerini düzenle" : null, anyStar ? () -> editPharmacyStars(ctx) : null);
		YoldaPharmacy.Near pn = YoldaPharmacy.nearest(ctx);
		if (pn != null) {
			s.act("Yol tarifi", R.drawable.yi_nav, true, "Yol tarifi: " + pn.name(),
					v -> NavFragment.navigateTo(ctx, geo(pn.lat(), pn.lon()), false));
			if ((pn.phone() != null) && !pn.phone().trim().isEmpty()) s.act("Ara", R.drawable.yi_call, false, "Ara: " + pn.name(), v -> {
				String num = pn.phone().replaceAll("[^0-9+]", "");
				try {
					ctx.getApplicationContext().startActivity(new Intent(Intent.ACTION_DIAL, android.net.Uri.parse("tel:" + num))
							.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
				} catch (Exception ex) {
					YoldaStyle.toast(ctx, "Arama açılamadı: " + pn.phone());
				}
			});
			int room = room(s);
			CharSequence big = Double.isNaN(YoldaRadar.lat) ? "Nöbetçi"
					: spanUnits(YoldaPlaceSuggest.distance(YoldaFar.meters(YoldaRadar.lat, YoldaRadar.lon, pn.lat(), pn.lon())));
			s.body = bigBody(ctx, iconBox(ctx, R.drawable.yi_pharmacy, 0xFFF87171), big, 0xFFFFFFFF, pn.name(),
					((pn.day() != null) && !pn.day().isEmpty()) ? pn.day() : "En yakın nöbetçi", 0xFFFCA5A5, room);
			return s;
		}
		s.act("Yakınımdaki nöbetçiler", R.drawable.yi_pharmacy, true, "Yakınımdaki nöbetçi eczaneler", v -> open(c));
		int room = room(s);
		List<View> cells = new ArrayList<>();
		for (String st : YoldaPharmacy.stars(ctx, "ilce")) {
			int bar = st.indexOf('|'), sl = st.indexOf('/');
			if ((bar < 0) || (sl < 0) || (sl > bar) || (cells.size() >= 4)) continue;
			String ilSlug = st.substring(0, sl);
			YoldaPharmacy.Place ilce = new YoldaPharmacy.Place(st.substring(sl + 1, bar), st.substring(bar + 1));
			cells.add(chipCell(ctx, "★ " + ilce.name(), false, v -> {
				YoldaPharmacy.Place il = YoldaPharmacy.selectedIl(ctx);
				if ((il == null) || !il.slug().equals(ilSlug)) il = new YoldaPharmacy.Place(ilSlug, YoldaPharmacy.title(ilSlug));
				for (String x : YoldaPharmacy.stars(ctx, "il")) {
					YoldaPharmacy.Place p = YoldaPharmacy.Place.decode(x);
					if ((p != null) && p.slug().equals(ilSlug)) il = p;
				}
				YoldaPharmacy.select(ctx, il, ilce);
				open(c);
			}));
		}
		for (String st : YoldaPharmacy.stars(ctx, "il")) {
			YoldaPharmacy.Place il = YoldaPharmacy.Place.decode(st);
			if ((il == null) || (cells.size() >= 4)) continue;
			cells.add(chipCell(ctx, "★ " + il.name(), false, v -> {
				YoldaPharmacy.select(ctx, il, null);
				open(c);
			}));
		}
		if (!cells.isEmpty()) s.body = grid(ctx, cells, 2, lowFx ? 52 : 48, room);
		return s;
	}

	/** Kartın arkasına manzara koyar: kart kenardan kenara dolar, başlık yerine gövdenin kendi yazıları görünür. */
	private Spec scenery(Context ctx, Spec s, YoldaDeck.Card c, me.aap.fermata.ui.view.YoldaScenery sc) {
		s.hero = true;
		s.dress = f -> {
			applyCardBackground(look(c), noble(), noble() ? YoldaStyle.nobleAccent(look(c).c1()) : 0xFFFFFFFF, f); // altta kalan süs çizimi boşa dönmesin
			sc.rounded(dp(YoldaGlass.liquid(ctx) ? YoldaGlass.CARD_RADIUS : 26));
			if (!s.acts.isEmpty()) sc.footer(fit().pad() + dp(Math.max(48, fit().chipH()) + 6));
			f.addView(sc, 0, new FrameLayout.LayoutParams(-1, -1));
		};
		return s;
	}

	/** Manzaralı kartta yazılar solda, dikeyde ortada; sağı manzaranın. */
	private View sceneryText(Context ctx, View text, @Nullable View right, int rightDp) {
		LinearLayout r = hrow(ctx);
		r.setGravity(Gravity.CENTER_VERTICAL);
		r.addView(text, new LinearLayout.LayoutParams(Math.round(cardW * 0.45f), -2));
		r.addView(new View(ctx), new LinearLayout.LayoutParams(0, 1, 1f));
		if (right != null) r.addView(right, new LinearLayout.LayoutParams(dp(rightDp), -2));
		return r;
	}

	/** Akaryakıt kartı: arkada istasyon, solda seçili yakıtın fiyatı, sağda üç yakıtın tabelası (dokun: seç). */
	@Nullable
	private Spec fuelScene(Context ctx, YoldaDeck.Card c, YoldaFuel.Prices fp, @Nullable YoldaFuelLocal.Local loc, Spec s) {
		int room = heroRoom(true), row = Math.min(58, (room - 12) / 3);
		if (!wideCard() || (row < 44)) return null;
		String sel = YoldaFuel.type(ctx);
		LinearLayout board = vbox(ctx);
		GradientDrawable bg = new GradientDrawable();
		bg.setCornerRadius(dp(18));
		bg.setColor(0xD90C0E16);
		bg.setStroke(Math.max(1, dp(1)), 0x40FFFFFF);
		board.setBackground(bg);
		board.setPadding(dp(6), dp(6), dp(6), dp(6));
		int hot = YoldaMetal.on(ctx) ? YoldaMetal.tone(ctx).m() : 0xFFFDBA74;
		for (String ty : new String[]{"gasoline", "diesel", "lpg"}) {
			boolean on = ty.equals(sel);
			String price = YoldaFuel.money((double) YoldaFuelLocal.price(ctx, ty, fp)[0]);
			LinearLayout r = hrow(ctx);
			r.setGravity(Gravity.CENTER_VERTICAL);
			r.setPadding(dp(12), 0, dp(12), 0);
			TextView n = text(ctx, YoldaFuel.label(ty), 15, true, on ? 0xFF14161C : 0xE6FFFFFF);
			YoldaKit.shrinkable(n);
			r.addView(n, new LinearLayout.LayoutParams(0, -2, 1f));
			TextView v = text(ctx, price, 18, true, on ? 0xFF14161C : 0xFFFFFFFF);
			v.setFontFeatureSettings("tnum");
			v.setSingleLine(true);
			r.addView(v);
			if (on) {
				GradientDrawable g = new GradientDrawable();
				g.setCornerRadius(dp(13));
				g.setColor(hot);
				r.setBackground(g);
			}
			r.setClickable(true);
			r.setContentDescription(YoldaFuel.label(ty) + " " + price + (on ? ", seçili" : ""));
			r.setOnClickListener(x -> {
				YoldaFuel.setType(ctx, ty);
				refreshCard(YoldaDeck.FUEL);
			});
			board.addView(r, new LinearLayout.LayoutParams(-1, dp(row)));
		}
		String ch = YoldaFuel.change(YoldaFuelLocal.change(ctx, sel, fp));
		View t = bigBody(ctx, null, YoldaFuel.money((double) YoldaFuelLocal.price(ctx, sel, fp)[0]), 0xFFFFFFFF,
				YoldaFuel.label(sel) + ((loc != null) ? (" · " + loc.province()) : ""), ch.isEmpty() ? "Litre fiyatı" : ("Son değişim " + ch + " ₺"),
				ch.isEmpty() ? 0xCCFFFFFF : (YoldaFuelLocal.change(ctx, sel, fp) > 0) ? 0xFFFCA5A5 : 0xFF86EFAC, room);
		s.body = sceneryText(ctx, t, board, 186);
		return scenery(ctx, s, c, new me.aap.fermata.ui.view.YoldaScenery(ctx, me.aap.fermata.ui.view.YoldaScenery.FUEL, YoldaWeather.nightNow() ? 1 : 0,
				fit().pad() + 186)); // sağdaki tabelanın kapladığı en
	}

	private Spec specFuel(Context ctx, YoldaDeck.Card c) {
		YoldaFuel.Prices fp = YoldaFuel.cached(ctx);
		YoldaFuelLocal.Local loc = YoldaFuelLocal.cached(ctx);
		Spec s = new Spec("AKARYAKIT" + ((loc != null) ? (" · " + up(loc.province())) : ""));
		s.act("En yakın istasyon", R.drawable.yi_fuel, true, "En yakın benzin istasyonu",
				v -> NavFragment.navigateTo(ctx, "benzin istasyonu", false));
		if (fp != null) {
			Spec sc = fuelScene(ctx, c, fp, loc, s);
			if (sc != null) return sc;
		}
		int room = room(s);
		if (fp == null) return s;
		String sel = YoldaFuel.type(ctx);
		// üç satır sığmıyorsa (alçak araç ekranı) üç yakıt yan yana kutularda: önceden yalnız ilk satır (benzin)
		// görünüyor, motorin / LPG kullanan fiyatını göremiyordu
		boolean side = room < 3 * ((lowFx ? 44 : 40) + 8) - 8;
		List<Kv> rows = new ArrayList<>();
		List<View> cells = new ArrayList<>();
		for (String ty : new String[]{"gasoline", "diesel", "lpg"}) {
			double pr = (double) YoldaFuelLocal.price(ctx, ty, fp)[0];
			double d = YoldaFuelLocal.change(ctx, ty, fp);
			String ch = YoldaFuel.change(d);
			CharSequence val = withTail(YoldaFuel.money(pr), ch.isEmpty() ? "—" : ch,
					ch.isEmpty() ? 0x80FFFFFF : ((d > 0) ? 0xFFFCA5A5 : 0xFF86EFAC));
			// yan yana kutuda değişim oku sığmıyor, fiyat "72,62 ₺…" diye kesiliyordu: kutuda yalnız fiyat
			CharSequence cellVal = YoldaFuel.money(pr);
			String lb = (ty.equals(sel) ? "● " : "") + YoldaFuel.label(ty);
			View.OnClickListener pick = v -> {
				YoldaFuel.setType(ctx, ty);
				refreshCard(YoldaDeck.FUEL);
			};
			rows.add(new Kv(lb, val, 0xFFFFFFFF, pick));
			View cell = valueCell(ctx, lb, cellVal, 0xFFFFFFFF, pick);
			if (cell instanceof ViewGroup cg && (cg.getChildAt(1) instanceof TextView pv))
				androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(pv, 12, lowFx ? 20 : 18, 1,
						android.util.TypedValue.COMPLEX_UNIT_SP);
			cells.add(cell);
		}
		s.body = side ? grid(ctx, cells, 3, Math.max(52, Math.min(lowFx ? 72 : 66, room)), room) : kvRows(ctx, rows, room);
		return s;
	}

	private Spec specFx(Context ctx, YoldaDeck.Card c) {
		Spec s = new Spec("SERBEST PİYASA");
		int room = room(s);
		String day = new java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.ROOT).format(new java.util.Date());
		SharedPreferences fp = prefs(ctx);
		SharedPreferences.Editor fe = null;
		List<View> cells = new ArrayList<>();
		for (YoldaInfo.Rate r : YoldaInfo.rates(ctx, false)) {
			String key = "fx_d_" + r.code(), old = fp.getString(key, null), cur = YoldaCardStats.fxRoll(old, day, r.sell());
			if (!cur.equals(old)) fe = ((fe == null) ? fp.edit() : fe).putString(key, cur);
			if (cells.size() >= 4) continue;
			double pct = YoldaCardStats.fxChange(cur, r.sell());
			String t = YoldaCardStats.fxText(pct);
			cells.add(valueCell(ctx, r.name(), withTail(YoldaInfo.money(r.sell()), t, YoldaCardStats.fxColor(pct)), 0xFFFFFFFF,
					v -> open(c)));
		}
		if (fe != null) fe.apply();
		if (!cells.isEmpty()) s.body = grid(ctx, cells, 2, Math.max(52, Math.min(lowFx ? 72 : 66, (room - 8) / 2)), room);
		return s;
	}

	private Spec specPrayer(Context ctx, YoldaDeck.Card c) {
		java.util.Calendar cal = java.util.Calendar.getInstance();
		int now = cal.get(java.util.Calendar.HOUR_OF_DAY) * 60 + cal.get(java.util.Calendar.MINUTE);
		List<YoldaInfo.Prayer> pl = YoldaInfo.prayers(ctx, false);
		YoldaInfo.Prayer nx = YoldaInfo.next(pl, now);
		boolean ok = (nx != null) && (nx.minute() >= 0);
		Spec s = new Spec(ok ? ("SIRADAKİ " + up(nx.name()) + " " + nx.time()) : "NAMAZ VAKİTLERİ");
		s.act("Vakitler", R.drawable.yi_list, true, "Bugünün bütün vakitleri", v -> open(c));
		boolean warn = prefs(ctx).getBoolean(PRAYER_WARN, false);
		s.act(warn ? "Uyarı açık" : "10 dk kala", R.drawable.yi_volume, false,
				warn ? "Vakit uyarısı açık, kapatmak için dokun" : "Vakte 10 dakika kala sesli söyle", v -> {
					prefs(ctx).edit().putBoolean(PRAYER_WARN, !warn).apply();
					YoldaStyle.toast(ctx, warn ? "Vakit uyarısı kapatıldı" : "Vakte 10 dakika kala sesli söylenecek");
					refreshCard(YoldaDeck.PRAYER);
				});
		int room = room(s);
		if (!ok) return s;
		int k = pl.indexOf(nx);
		StringBuilder l1 = new StringBuilder();
		for (int j = 1; j <= 2; j++) {
			YoldaInfo.Prayer p = pl.get((k + j) % pl.size());
			if (l1.length() > 0) l1.append(" · ");
			l1.append(p.name()).append(' ').append(p.time());
		}
		if (wideCard() && (pl.size() == 6) && (heroRoom(true) >= 130)) { // günün göğü: güneş / ay gerçek yerinde
			float[] m = new float[7];
			m[0] = now;
			boolean all = true;
			for (int j = 0; j < 6; j++) all &= ((m[j + 1] = pl.get(j).minute()) >= 0) && ((j == 0) || (m[j + 1] > m[j]) || (j == 5));
			if (all) {
				s.body = sceneryText(ctx, bigBody(ctx, null, spanUnits(YoldaInfo.left(nx, now)), 0xFFFFFFFF, nx.name() + " vaktine · " + nx.time(),
						l1.toString(), 0xD9FFFFFF, heroRoom(true)), null, 0);
				return scenery(ctx, s, c, new me.aap.fermata.ui.view.YoldaScenery(ctx, me.aap.fermata.ui.view.YoldaScenery.PRAYER, m));
			}
		}
		s.body = bigBody(ctx, null, spanUnits(YoldaInfo.left(nx, now)), 0xFFFFFFFF, nx.name() + " vaktine kaldı", l1.toString(),
				0xA6FFFFFF, room);
		return s;
	}

	private Spec specNews(Context ctx, YoldaDeck.Card c) {
		List<YoldaInfo.News> nl = YoldaInfo.news(ctx, false);
		Spec s = new Spec("SON DAKİKA");
		if (!nl.isEmpty()) s.act("Sesli oku", R.drawable.yi_volume, true, "Başlıkları sesli oku ya da durdur", v -> {
			if (YoldaSpeak.isSpeaking()) YoldaSpeak.stop();
			else YoldaSpeak.sayAlways(ctx, YoldaInfo.newsSpoken(nl, 5));
		});
		s.act("Tümü", R.drawable.yi_list, nl.isEmpty(), "Bütün haberler", v -> open(c));
		int room = room(s);
		if (nl.isEmpty()) return s;
		YoldaInfo.News n0 = nl.get(0);
		View b = textBody(ctx, n0.title(), (nl.size() > 1) ? ((nl.size() - 1) + " haber daha") : null, 0xA6FFFFFF, room);
		if (room >= 44) { // başlığa dokununca sesli oku: alan en az 44 dp (büyük yazıda tek satır 27 dp kalıyordu)
			b.setMinimumHeight(dp(44));
			b.setClickable(true);
			b.setContentDescription("Haber: " + n0.title() + ". Dinlemek için dokun");
			b.setOnClickListener(v -> {
				if (YoldaSpeak.isSpeaking()) YoldaSpeak.stop();
				else YoldaSpeak.sayAlways(ctx, n0.title());
			});
		}
		s.body = b;
		return s;
	}

	private Spec specStatus(Context ctx, YoldaDeck.Card c) {
		Spec s = new Spec("TELEFON");
		s.act("Hızlı ayarlar", R.drawable.yi_settings, true, "Telefon durumu ve hızlı ayarlar", v -> open(c));
		int room = room(s);
		int[] bt = StatusFragment.battery(ctx);
		long used = YoldaData.usedThisMonth(ctx);
		int lim = YoldaData.limitMb(ctx);
		List<View> cells = new ArrayList<>();
		View.OnClickListener go = v -> open(c);
		cells.add(valueCell(ctx, (bt[1] == 1) ? "Pil ⚡" : "Pil", (bt[0] >= 0) ? ("%" + bt[0]) : "?",
				((bt[0] >= 0) && (bt[0] <= 15) && (bt[1] != 1)) ? 0xFFFCA5A5 : 0xFFFFFFFF, go));
		cells.add(valueCell(ctx, "Veri", YoldaData.size(used) + ((lim > 0) ? (" · %" + YoldaData.percent(used, lim)) : ""), 0xFFFFFFFF, go));
		cells.add(valueCell(ctx, "Bağlantı", StatusFragment.network(ctx), 0xFFFFFFFF, go));
		int cellH = Math.max(52, Math.min(lowFx ? 70 : 64, room));
		LinearLayout col = vbox(ctx);
		col.addView(grid(ctx, cells, 3, cellH, room));
		if ((bt[0] >= 0) && (room >= cellH + 22)) { // pil çubuğu
			FrameLayout track = new FrameLayout(ctx);
			GradientDrawable tg = new GradientDrawable();
			tg.setCornerRadius(dp(3));
			tg.setColor(0x1FFFFFFF);
			track.setBackground(tg);
			View fill = new View(ctx);
			GradientDrawable fg = new GradientDrawable();
			fg.setCornerRadius(dp(3));
			fg.setColor((bt[0] <= 15) ? 0xFFF87171 : 0xFF4ADE80);
			fill.setBackground(fg);
			fill.setPivotX(0);
			fill.setScaleX(Math.max(0.02f, bt[0] / 100f));
			track.addView(fill, new FrameLayout.LayoutParams(-1, -1));
			col.addView(track, topLp(-1, dp(6), dp(12)));
		}
		s.body = col;
		return s;
	}

	private Spec specCharger(Context ctx, YoldaDeck.Card c) {
		List<YoldaNearby.Spot> sl = NearbyFragment.lastChargers;
		Spec s = new Spec(sl.isEmpty() ? "YAKINDA" : "EN YAKIN ŞARJ");
		if (sl.isEmpty()) {
			s.act("Yakındaki istasyonlar", R.drawable.yi_ev, true, "Yakındaki şarj istasyonları", v -> open(c));
			return s;
		}
		YoldaNearby.Spot s0 = sl.get(0);
		s.act("Git", R.drawable.yi_nav, true, "Yol tarifi: " + s0.name(), v -> NavFragment.navigateTo(ctx, geo(s0.lat(), s0.lon()), false));
		s.act("Liste", R.drawable.yi_list, false, "Yakındaki şarj istasyonları", v -> open(c));
		int room = room(s);
		s.body = bigBody(ctx, iconBox(ctx, R.drawable.yi_ev, 0xFF2DD4BF), spanUnits(YoldaPlaceSuggest.distance(s0.meters())),
				0xFFFFFFFF, s0.name(), s0.info(), 0xFF5EEAD4, room);
		return s;
	}

	private Spec specNotes(Context ctx, MainActivityDelegate a, YoldaDeck.Card c) {
		long now = System.currentTimeMillis();
		List<YoldaNotes.Reminder> rems = YoldaNotes.reminders(ctx);
		List<YoldaNotes.Note> nl = YoldaNotes.notes(ctx);
		String tag = "NOTLAR";
		String main = null;
		if (!rems.isEmpty()) {
			YoldaNotes.Reminder r = rems.get(0);
			tag = "⏰ " + new java.text.SimpleDateFormat("HH:mm", java.util.Locale.ROOT).format(new java.util.Date(r.due()))
					+ " · " + up(YoldaNotes.left(r.due(), now));
			main = r.text().replace("Hatırlatma: ", "");
		} else if (!nl.isEmpty()) main = nl.get(0).text();
		Spec s = new Spec(tag);
		s.act("Sesle not al", R.drawable.yi_mic, true, "Sesli not ekle", v -> a.startVoiceAssistant());
		String say = main;
		if (say != null) s.act("Dinle", R.drawable.yi_volume, false, "Notu sesli oku", v -> YoldaSpeak.sayAlways(ctx, say));
		int room = room(s);
		if (main == null) return s;
		int more = rems.size() + nl.size() - 1;
		s.body = textBody(ctx, main, (more > 0) ? (more + " not daha") : null, 0xA6FFFFFF, room);
		return s;
	}

	private Spec specQuickMsg(Context ctx) {
		String who = YoldaQuickMsg.arrivalNotice(ctx);
		Spec s = new Spec((who != null) ? ("VARINCA: " + up(who)) : (YoldaQuickMsg.presets(ctx).size() + " CEVAP"));
		withActions(ctx, null, "Hazır cevap ekle", () -> askText("Hazır cevap ekle", "Ör. 5 dakikaya oradayım", t -> {
			List<String> l = YoldaQuickMsg.presets(ctx);
			l.add(t);
			YoldaQuickMsg.savePresets(ctx, l);
			refreshCard(YoldaDeck.QUICKMSG);
		}), "Hazır cevapları düzenle", () -> edit(YoldaDeck.QUICKMSG));
		s.act((who == null) ? "Varınca haber ver" : "Varınca haberi kapat", R.drawable.yi_nav, false,
				(who == null) ? "Varınca haber ver" : ("Varınca " + who + " için hatırlatmayı kapat"), v -> {
					if (YoldaQuickMsg.arrivalNotice(ctx) != null) {
						YoldaQuickMsg.setArrivalNotice(ctx, null);
						refreshCard(YoldaDeck.QUICKMSG);
					} else askText("Varınca kime haber verilsin?", "Kişi (ör. Annem)", t -> {
						YoldaQuickMsg.setArrivalNotice(ctx, t);
						YoldaStyle.toast(ctx, "Yolculuk bitince " + t + " için hatırlatacağım");
						refreshCard(YoldaDeck.QUICKMSG);
					});
				});
		int room = room(s);
		List<View> cells = new ArrayList<>();
		for (String m : YoldaQuickMsg.presets(ctx)) {
			if (cells.size() >= 4) break;
			cells.add(chipCell(ctx, m, false, v -> YoldaStyle.toast(ctx, YoldaQuickMsg.send(ctx, m))));
		}
		if (!cells.isEmpty()) s.body = grid(ctx, cells, 2, Math.max(48, Math.min(lowFx ? 60 : 56, (room - 8) / 2)), room);
		return s;
	}

	private Spec specCalendar(Context ctx, MainActivityDelegate a, YoldaDeck.Card c) {
		Spec s = new Spec("TAKVİM");
		if (!YoldaCalendar.hasPermission(ctx)) {
			s.act("Takvim iznini ver", R.drawable.yi_list, true, "Takvim iznini ver", v -> askCalendarPermission(a));
			return s;
		}
		long now = System.currentTimeMillis();
		List<YoldaCalendar.Event> evs = YoldaCalendar.upcomingCached(ctx);
		if (evs.isEmpty()) {
			s.act("Takvim", R.drawable.yi_list, true, "Takvim", v -> open(c));
			return s;
		}
		YoldaCalendar.Event e = evs.get(0);
		boolean soon = !e.allDay() && (e.begin() > now) && (e.begin() - now < 24 * 3_600_000L);
		s.tag = soon ? (up(YoldaCardStats.elapsed(e.begin() - now)) + " SONRA · "
				+ new java.text.SimpleDateFormat("HH:mm", java.util.Locale.ROOT).format(new java.util.Date(e.begin())))
				: up(YoldaCalendar.when(e, now));
		if (!e.location().isEmpty()) s.act("Yol tarifi", R.drawable.yi_nav, true, "Yol tarifi: " + e.location(),
				v -> NavFragment.navigateTo(ctx, e.location(), true));
		s.act("Geç kalıyorum", R.drawable.yi_chat, e.location().isEmpty(), "Geç kalacağını haber ver",
				v -> YoldaStyle.toast(ctx, YoldaQuickMsg.send(ctx, "Biraz gecikeceğim, yoldayım")));
		int room = room(s);
		String l2 = e.location().isEmpty() ? ((evs.size() > 1) ? ((evs.size() - 1) + " etkinlik daha") : null) : ("📍 " + e.location());
		s.body = textBody(ctx, e.title(), l2, 0xA6FFFFFF, room);
		return s;
	}

	private Spec specCarCare(Context ctx) {
		long now = System.currentTimeMillis();
		String[] best = null;
		int bd = Integer.MAX_VALUE;
		for (String[] it : YoldaCarCare.ITEMS) {
			long due = YoldaCarCare.due(ctx, it[0]);
			if (due < 0) continue;
			int d = YoldaCarCare.daysLeft(due, now);
			if (d < bd) {
				bd = d;
				best = it;
			}
		}
		Spec s = new Spec((best == null) ? "ARAÇ BAKIMI" : (bd < 0) ? ("⚠ " + up(best[1]) + " GEÇTİ")
				: up(best[1] + " · " + YoldaCarCare.left(bd)));
		int room = room(s);
		java.text.SimpleDateFormat df = new java.text.SimpleDateFormat("d MMMM", new java.util.Locale("tr"));
		List<String[]> items = new ArrayList<>(java.util.Arrays.asList(YoldaCarCare.ITEMS));
		items.sort((x, y) -> Integer.compare(careDays(ctx, x, now), careDays(ctx, y, now))); // en yakın tarih önde
		List<Kv> rows = new ArrayList<>();
		for (String[] it : items) {
			long due = YoldaCarCare.due(ctx, it[0]);
			int d = careDays(ctx, it, now);
			String val = (due < 0) ? "tarih gir" : (YoldaCarCare.left(d) + " · " + df.format(new java.util.Date(due)));
			rows.add(new Kv(it[1], val, (due < 0) ? 0x80FFFFFF : (d < 0) ? 0xFFF87171 : (d <= 7) ? 0xFFFDBA74 : 0xFFFFFFFF,
					v -> CardPageFragment.openCare(getActivityDelegate(), it[0])));
		}
		s.body = kvRows(ctx, rows, room);
		return s;
	}

	/** Bakım kalemine kalan gün; tarihi girilmemişse en sona. */
	private static int careDays(Context ctx, String[] it, long now) {
		long due = YoldaCarCare.due(ctx, it[0]);
		return (due < 0) ? Integer.MAX_VALUE : YoldaCarCare.daysLeft(due, now);
	}

	private Spec specTraffic(Context ctx, MainActivityDelegate a) {
		String hd = trafficDest(ctx, "nav_home"), wd = trafficDest(ctx, "nav_work");
		YoldaTraffic.Eta he = (hd != null) ? trafficEta.get(hd) : null, we = (wd != null) ? trafficEta.get(wd) : null;
		boolean live = ((he != null) && he.live()) || ((we != null) && we.live());
		Spec s = new Spec(live ? "CANLI" : "TRAFİK");
		if (hd != null) s.act("Eve git", R.drawable.yi_home_fill, true, "Eve yol tarifi", v -> NavFragment.navigateTo(ctx, hd, false));
		else if (wd != null) s.act("İşe git", R.drawable.yi_work, true, "İşe yol tarifi", v -> NavFragment.navigateTo(ctx, wd, false));
		s.act("Harita", R.drawable.yi_globe, (hd == null) && (wd == null), "Canlı trafik haritası",
				v -> NavFragment.openTraffic(a, null));
		int room = room(s);
		List<Kv> rows = new ArrayList<>();
		if (hd != null) rows.add(new Kv("Eve", (he != null) ? withTail(he.minutes() + " dk", YoldaTraffic.note(he), YoldaTraffic.noteColor(he))
				: "hesaplanıyor…", 0xFFFFFFFF, v -> NavFragment.navigateTo(ctx, hd, false)));
		if (wd != null) rows.add(new Kv("İşe", (we != null) ? withTail(we.minutes() + " dk", YoldaTraffic.note(we), YoldaTraffic.noteColor(we))
				: "hesaplanıyor…", 0xFFFFFFFF, v -> NavFragment.navigateTo(ctx, wd, false)));
		if (rows.isEmpty()) return s;
		s.body = kvRows(ctx, rows, room);
		return s;
	}

	private Spec sportsOr(Context ctx, YoldaDeck.Card c) {
		Spec s = null;
		try {
			s = stadium(ctx, c);
		} catch (Throwable ex) { // sahne kurulamazsa eski düzen
			YoldaLog.add("Stadyumlu kart kurulamadı: " + ex);
		}
		return (s != null) ? s : specSports(ctx, c);
	}

	/** Spor kartı: arkada gece maçı, ortada skor tabelası (dokun: sesli), altında öbür maç. */
	@Nullable
	private Spec stadium(Context ctx, YoldaDeck.Card c) {
		int room = heroRoom(true);
		if ((cardW < dp(300)) || (room < 130)) return null;
		List<YoldaSports.Match>[] ms = YoldaSports.matches(ctx, false);
		boolean played = !ms[0].isEmpty();
		YoldaSports.Match m = played ? ms[0].get(0) : !ms[1].isEmpty() ? ms[1].get(0) : null;
		if (m == null) return null;
		int fit = Math.round(room / Math.max(1f, getResources().getConfiguration().fontScale * YoldaStyle.textScale(ctx)));
		Spec s = new Spec(null);
		s.act("Tüm maçlar", R.drawable.yi_list, true, "Sonuçlar ve fikstür", v -> open(c));
		String tm = YoldaSports.team(ctx);
		s.act("Takımım", R.drawable.yi_star, false, (tm == null) ? "Takımını seç" : ("Takım: " + tm + " · değiştir"), v -> page(YoldaDeck.SPORTS));
		LinearLayout col = vbox(ctx);
		col.setGravity(Gravity.CENTER);
		TextView tl = text(ctx, "Süper Lig · " + (played ? "son maç" : "sıradaki") + (m.date().isEmpty() ? "" : (" · " + dayLabel(m.date()))), 16, false, 0xE6FFFFFF);
		tl.setGravity(Gravity.CENTER);
		YoldaKit.shrinkable(tl);
		col.addView(tl, new LinearLayout.LayoutParams(-1, -2));
		LinearLayout sc = new ScoreRow(ctx);
		int bh = Math.max(56, Math.min(84, Math.round(fit * .46f)));
		sc.addView(teamText(ctx, m.home(), Gravity.END | Gravity.CENTER_VERTICAL), new LinearLayout.LayoutParams(0, dp(bh), 1f));
		TextView mid = text(ctx, played ? (m.hs() + " – " + m.as()) : (m.time().isEmpty() ? "–" : m.time()), Math.round(bh * .56f), true, 0xFFFFFFFF);
		mid.setSingleLine(true);
		mid.setGravity(Gravity.CENTER);
		mid.setIncludeFontPadding(false);
		mid.setFontFeatureSettings("tnum");
		mid.setPadding(dp(wideCard() ? 20 : 14), 0, dp(wideCard() ? 20 : 14), 0);
		GradientDrawable bg = new GradientDrawable();
		bg.setCornerRadius(dp(20));
		bg.setColor(0xD90C0E16);
		bg.setStroke(Math.max(1, dp(1)), 0x40FFFFFF);
		mid.setBackground(bg);
		LinearLayout.LayoutParams ml = new LinearLayout.LayoutParams(-2, dp(bh));
		ml.leftMargin = ml.rightMargin = dp(wideCard() ? 16 : 10);
		sc.addView(mid, ml);
		sc.addView(teamText(ctx, m.away(), Gravity.START | Gravity.CENTER_VERTICAL), new LinearLayout.LayoutParams(0, dp(bh), 1f));
		col.addView(sc, topLp(-1, -2, dp(8)));
		YoldaSports.Match other = YoldaSports.second(ms);
		if ((other != null) && (fit >= bh + 64)) {
			TextView ot = text(ctx, other.line(), 16, true, 0xE6FFFFFF);
			ot.setGravity(Gravity.CENTER);
			YoldaKit.shrinkable(ot);
			col.addView(ot, topLp(-1, -2, dp(10)));
		}
		col.setContentDescription(m.line());
		col.setClickable(true);
		col.setOnClickListener(v -> YoldaSpeak.sayAlways(ctx, m.line()));
		s.body = col;
		return scenery(ctx, s, c, new me.aap.fermata.ui.view.YoldaScenery(ctx, me.aap.fermata.ui.view.YoldaScenery.SPORTS));
	}

	private Spec specSports(Context ctx, YoldaDeck.Card c) {
		List<YoldaSports.Match>[] ms = YoldaSports.matches(ctx, false);
		String tm = YoldaSports.team(ctx);
		withActions(ctx, null, null, null, (tm == null) ? "Takımını seç" : ("Takım: " + tm + " · değiştir"),
				() -> page(YoldaDeck.SPORTS));
		boolean played = !ms[0].isEmpty();
		YoldaSports.Match m = played ? ms[0].get(0) : !ms[1].isEmpty() ? ms[1].get(0) : null;
		Spec s = new Spec((m == null) ? "SPOR · SÜPER LİG" : played ? ("SON MAÇ · " + up(dayLabel(m.date()))) : ("SIRADAKİ · " + up(dayLabel(m.date()))));
		s.act("Tüm maçlar", R.drawable.yi_list, true, "Sonuçlar ve fikstür", v -> open(c));
		int room = room(s);
		if (m == null) return s;
		LinearLayout col = vbox(ctx);
		LinearLayout sc = new ScoreRow(ctx);
		TextView h = teamText(ctx, m.home(), Gravity.END | Gravity.CENTER_VERTICAL);
		sc.addView(h, new LinearLayout.LayoutParams(0, dp((wideCard() && (room >= 140)) ? 72 : 44), 1f));
		TextView mid = text(ctx, played ? (m.hs() + " – " + m.as()) : (m.time().isEmpty() ? "–" : m.time()),
				(wideCard() && (room >= 140)) ? 58 : (room >= 110) ? (lowFx ? 34 : 32) : 26, true, 0xFFFFFFFF);
		mid.setPadding(dp(10), 0, dp(10), 0);
		mid.setIncludeFontPadding(false);
		sc.addView(mid);
		TextView aw = teamText(ctx, m.away(), Gravity.START | Gravity.CENTER_VERTICAL);
		sc.addView(aw, new LinearLayout.LayoutParams(0, dp((wideCard() && (room >= 140)) ? 72 : 44), 1f));
		col.addView(sc);
		YoldaSports.Match other = YoldaSports.second(ms);
		if ((other != null) && (room >= 90)) {
			TextView o = text(ctx, other.line(), bigCard() ? 18 : lowFx ? 15 : 13, true, 0xA6FFFFFF);
			o.setGravity(Gravity.CENTER);
			YoldaKit.shrinkable(o);
			col.addView(o, topLp(-1, -2, dp(12)));
		}
		col.setContentDescription(m.line());
		col.setClickable(true);
		col.setOnClickListener(v -> YoldaSpeak.sayAlways(ctx, m.line()));
		s.body = col;
		return s;
	}

	/**
	 * Skor satırı: iki takımın adı aynı boyda, en uzun sözcük ve iki satır sığacak kadar küçülür. Android'in otomatik
	 * boyutu sözcüğün bölünmesine bakmıyor: dar kartta "Trabzonsp / or" yazıyordu.
	 */
	private static final class ScoreRow extends LinearLayout {
		private int last = -1;

		ScoreRow(Context ctx) {
			super(ctx);
			setGravity(Gravity.CENTER_VERTICAL);
		}

		@Override
		protected void onMeasure(int ws, int hs) {
			int w = MeasureSpec.getSize(ws);
			if ((getChildCount() == 3) && (w > 0) && (MeasureSpec.getMode(ws) != MeasureSpec.UNSPECIFIED) && (w != last)) {
				last = w;
				View mid = getChildAt(1);
				int free = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED);
				mid.measure(free, free);
				int side = w - getPaddingLeft() - getPaddingRight() - mid.getMeasuredWidth();
				if (mid.getLayoutParams() instanceof MarginLayoutParams ml) side -= ml.leftMargin + ml.rightMargin;
				side /= 2;
				if ((side > 0) && (getChildAt(0) instanceof TextView a) && (getChildAt(2) instanceof TextView b)) {
					float step = getResources().getDisplayMetrics().scaledDensity;
					if (!(a.getTag() instanceof Float)) a.setTag(a.getTextSize());
					float size = (Float) a.getTag();
					while ((size > 10 * step) && !(fits(a, size, side) && fits(b, size, side))) size -= step;
					a.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, size);
					b.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, size);
				}
			}
			super.onMeasure(ws, hs);
		}

		private static boolean fits(TextView t, float size, int w) {
			android.text.TextPaint p = new android.text.TextPaint(t.getPaint());
			p.setTextSize(size);
			String s = t.getText().toString();
			for (String word : s.split(" ")) if (p.measureText(word) > w - 1) return false;
			android.text.StaticLayout l = android.text.StaticLayout.Builder.obtain(s, 0, s.length(), p, w).build();
			int h = t.getLayoutParams().height;
			return (l.getLineCount() <= 2) && ((h <= 0) || (l.getHeight() <= h));
		}
	}

	/** Takım adı: iki satıra dek; boyunu {@link ScoreRow} verir. */
	private TextView teamText(Context ctx, String name, int gravity) {
		TextView t = text(ctx, name, wideCard() ? 23 : lowFx ? 17 : 15, true, 0xFFFFFFFF);
		t.setGravity(gravity);
		t.setMaxLines(2);
		t.setBreakStrategy(android.text.Layout.BREAK_STRATEGY_SIMPLE);
		return t;
	}

	/** "2026-12-05" → "5 Ara"; başka biçimse olduğu gibi. */
	private static String dayLabel(String d) {
		try {
			java.util.Date dt = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.ROOT).parse(d);
			return (dt == null) ? d : new java.text.SimpleDateFormat("d MMM", new java.util.Locale("tr")).format(dt);
		} catch (Exception ex) {
			return d;
		}
	}

	private Spec specGame(MainActivityDelegate a) {
		Spec s = new Spec("OYUN");
		s.act("Oyna", R.drawable.yi_play, true, "Oyunu aç", v -> YoldaGame.open(a));
		return s;
	}

	private Spec specQuake(Context ctx) {
		List<YoldaQuake.Quake> qs = YoldaQuake.cached();
		Spec s = new Spec(qs.isEmpty() ? "SON DEPREMLER" : "SON DEPREM · 300 KM");
		s.act("Liste", R.drawable.yi_list, true, "Son depremlerin listesi", v -> page(YoldaDeck.QUAKE));
		if (qs.isEmpty()) return s;
		YoldaQuake.Quake q = qs.get(0);
		long now = System.currentTimeMillis();
		s.act("Dinle", R.drawable.yi_volume, false, "Son depremi sesli söyle", v -> YoldaSpeak.sayAlways(ctx, YoldaQuake.mag(q)
				+ " büyüklüğünde, " + q.region() + ", " + Math.round(q.distKm()) + " kilometre uzakta, "
				+ YoldaQuake.ago(q.timeMs(), System.currentTimeMillis())));
		int room = room(s);
		String hm = new java.text.SimpleDateFormat("HH:mm", java.util.Locale.ROOT).format(new java.util.Date(q.timeMs()));
		s.body = bigBody(ctx, null, YoldaQuake.mag(q), YoldaQuake.color(q), q.region(),
				hm + " · " + Math.round(q.depthKm()) + " km derinlik · " + Math.round(q.distKm()) + " km uzakta · "
						+ YoldaQuake.ago(q.timeMs(), now), 0xA6FFFFFF, room);
		return s;
	}

	private Spec specPhone(Context ctx, MainActivityDelegate a) {
		Spec s = new Spec("UYGULAMALAR");
		boolean anyApp = !phoneApps(ctx).isEmpty();
		withActions(ctx, null, "Uygulama ekle", this::pickPhoneApp, anyApp ? "Uygulamaları düzenle" : null,
				anyApp ? this::editPhoneApps : null);
		List<String> miss = YoldaPhonePerms.missing(ctx);
		if (!miss.isEmpty()) s.act("Kurulum", R.drawable.yi_settings, false, miss.size() + " izin eksik: kurulum",
				v -> YoldaSetupFragment.openPerms(a));
		if (!anyApp) s.act("Ekle", R.drawable.yi_add, true, "Uygulama ekle", v -> pickPhoneApp());
		int room = room(s);
		int at = Math.max(44, Math.min(wideCard() ? 88 : lowFx ? 60 : 56, room - 24));
		android.content.pm.PackageManager pm = ctx.getPackageManager();
		List<View> cells = new ArrayList<>();
		for (String pkg : phoneApps(ctx)) {
			if (cells.size() >= 4) break;
			CharSequence label;
			android.graphics.drawable.Drawable icon;
			try {
				android.content.pm.ApplicationInfo ai = pm.getApplicationInfo(pkg, 0);
				label = pm.getApplicationLabel(ai);
				icon = pm.getApplicationIcon(ai);
			} catch (Exception ex) {
				continue; // kaldırılmış uygulama
			}
			LinearLayout cell = vbox(ctx);
			cell.setGravity(Gravity.CENTER_HORIZONTAL);
			ImageView iv = new ImageView(ctx);
			iv.setImageDrawable(icon);
			cell.addView(iv, new LinearLayout.LayoutParams(dp(at), dp(at)));
			TextView name = text(ctx, String.valueOf(label), lowFx ? 14 : 12, true, 0xE6FFFFFF);
			name.setGravity(Gravity.CENTER);
			YoldaKit.shrinkable(name);
			cell.addView(name, topLp(-1, -2, dp(4)));
			cell.setClickable(true);
			cell.setContentDescription(label);
			cell.setOnClickListener(v -> openPhoneApp(a, ctx, pkg, label));
			pressEffect(cell);
			cells.add(cell);
		}
		if (!cells.isEmpty()) s.body = grid(ctx, cells, 4, at + 24, room);
		return s;
	}

	private Spec specCalls(Context ctx, MainActivityDelegate a) {
		List<YoldaCalls.Contact> fav = YoldaCalls.favorites(ctx);
		Spec s = new Spec(fav.isEmpty() ? "ARAMA" : (fav.size() + " KİŞİ"));
		withActions(ctx, null, "Kişi ekle", () -> pickContact(ctx), fav.isEmpty() ? null : "Kişileri düzenle",
				fav.isEmpty() ? null : () -> showContactsEditor(ctx));
		if (fav.isEmpty()) {
			s.act("Kişiler", R.drawable.yi_person, true, "Bütün kişiler", v -> a.showFragment(R.id.yolda_contacts_fragment));
			return s;
		}
		YoldaCalls.Contact who = YoldaCalls.lastFavorite(ctx);
		if (who == null) who = fav.get(0);
		YoldaCalls.Contact w = who;
		s.act("Ara · " + w.name().split("\\s+")[0], R.drawable.yi_call, true, w.name() + " ara", v -> {
			YoldaStyle.toast(ctx, w.name() + " aranıyor");
			YoldaCalls.call(a, w);
		});
		s.act("Tümü", R.drawable.yi_list, false, "Bütün kişiler", v -> a.showFragment(R.id.yolda_contacts_fragment));
		room(s);
		s.body = callsCardContent(ctx, a);
		return s;
	}

	private Spec specMirror(Context ctx, MainActivityDelegate a, YoldaDeck.Card c) {
		Spec s = new Spec(a.isCarActivity() ? "PARKTA" : "EKRAN YANSITMA");
		s.act("Başlat", R.drawable.yi_tv, true, "Ekran yansıtmayı başlat", v -> open(c));
		List<String> miss = YoldaPhonePerms.missing(ctx);
		if (!miss.isEmpty()) s.act("Kurulum", R.drawable.yi_settings, false, "Eksik izinler: kurulum",
				v -> YoldaSetupFragment.openPerms(a));
		int room = room(s);
		s.body = textBody(ctx, "Telefon ekranını araç ekranında kullan", miss.isEmpty() ? "Ses de aktarılır"
				: ("⚠ " + miss.size() + " izin eksik"), miss.isEmpty() ? 0xA6FFFFFF : 0xFFFDBA74, room);
		return s;
	}

	private Spec specWeb(Context ctx, MainActivityDelegate a, YoldaDeck.Card c) {
		Spec s = new Spec("REKLAMSIZ");
		int room = room(s);
		LinearLayout col = vbox(ctx);
		LinearLayout p = hrow(ctx);
		p.setGravity(Gravity.CENTER_VERTICAL);
		p.setPadding(dp(16), 0, dp(4), 0);
		GradientDrawable sg = new GradientDrawable();
		sg.setCornerRadius(dp(999));
		sg.setColor(0x14FFFFFF);
		sg.setStroke(Math.max(1, dp(1)), 0x24FFFFFF);
		YoldaGlass.paint(p, sg);
		ImageView si = new ImageView(ctx);
		si.setImageResource(R.drawable.yi_search);
		si.setImageTintList(ColorStateList.valueOf(0xB3FFFFFF));
		p.addView(si, new LinearLayout.LayoutParams(dp(20), dp(20)));
		TextView st = text(ctx, "Ara veya adres yaz", lowFx ? 16 : 14, false, 0xB3FFFFFF);
		YoldaKit.shrinkable(st);
		st.setPadding(dp(10), 0, dp(8), 0);
		p.addView(st, new LinearLayout.LayoutParams(0, -2, 1f));
		ImageView mic = new ImageView(ctx);
		mic.setImageResource(R.drawable.yi_mic);
		mic.setImageTintList(ColorStateList.valueOf(0xE6FFFFFF));
		int mp = dp(13);
		mic.setPadding(mp, mp, mp, mp);
		mic.setClickable(true);
		mic.setContentDescription("Sesle ara");
		mic.setOnClickListener(v -> {
			YoldaStyle.haptic(v);
			a.startVoiceAssistant();
		});
		pressEffect(mic);
		p.addView(mic, new LinearLayout.LayoutParams(dp(48), dp(48)));
		p.setClickable(true);
		p.setContentDescription("Tarayıcı: ara veya adres yaz");
		p.setOnClickListener(v -> openWebSearch(a));
		pressEffect(p);
		col.addView(p, new LinearLayout.LayoutParams(-1, dp(52)) /* arama */);
		int cellH = lowFx ? 50 : 46;
		if (room >= 52 + 12 + cellH) {
			List<View> cells = new ArrayList<>();
			for (String[] w : new String[][]{{"Google", "https://www.google.com"}, {"Hava durumu", "https://www.mgm.gov.tr"},
					{"Haberler", "https://news.google.com/?hl=tr&gl=TR&ceid=TR:tr"}, {"Vikipedi", "https://tr.m.wikipedia.org"}})
				cells.add(chipCell(ctx, w[0], false, v -> HomeFragment.openWeb(a, w[1])));
			col.addView(grid(ctx, cells, 2, cellH, room - 64), topLp(-1, -2, dp(12)));
		}
		s.body = col;
		return s;
	}

	private Spec specEq(Context ctx, MainActivityDelegate a) {
		String cur = me.aap.fermata.media.engine.YoldaEq.current(ctx);
		Spec s = new Spec("ÖN AYAR: " + up(cur));
		int room = room(s);
		String[] names = me.aap.fermata.media.engine.YoldaEq.names();
		int cols = (names.length <= 4) ? 2 : (names.length <= 9) ? 3 : 4; // "Konuşma" ikiye bölünmesin
		List<View> cells = new ArrayList<>();
		for (String n : names) cells.add(chipCell(ctx, n, n.equals(cur), v -> {
			me.aap.fermata.media.engine.YoldaEq.setCurrent(ctx, n);
			a.getMediaSessionCallback().yoldaEqChanged();
			YoldaStyle.toast(ctx, "Ses ayarı: " + n);
			refreshCard(YoldaDeck.EQ);
		}));
		s.body = grid(ctx, cells, cols, Math.max(44, Math.min(lowFx ? 56 : 52, (room - 8) / 2)), room);
		return s;
	}

	private Spec specSettings(Context ctx, MainActivityDelegate a, YoldaDeck.Card c) {
		Spec s = new Spec("YOLDA " + me.aap.fermata.BuildConfig.VERSION_NAME);
		s.act("Tüm ayarlar", R.drawable.yi_settings, true, "Bütün ayarlar", v -> open(c));
		int room = room(s);
		List<Kv> rows = new ArrayList<>();
		rows.add(new Kv("Tema", YoldaStyle.label(ctx), 0xFFFFFFFF,
				v -> me.aap.fermata.ui.view.YoldaThemePicker.show(getActivityDelegate())));
		boolean wake = YoldaWake.isEnabled(ctx);
		rows.add(new Kv("Merhaba Yolda", wake ? "Açık" : "Kapalı", wake ? 0xFF86EFAC : 0x99FFFFFF, v -> {
			YoldaWake.setEnabled(a, !wake);
			adapter.notifyDataSetChanged();
		}));
		boolean ads = prefs(ctx).getBoolean("adblock", true);
		rows.add(new Kv("Reklam engel", ads ? "Açık" : "Kapalı", ads ? 0xFF86EFAC : 0x99FFFFFF, v -> {
			prefs(ctx).edit().putBoolean("adblock", !ads).apply();
			adapter.notifyDataSetChanged();
		}));
		s.body = kvRows(ctx, rows, room);
		return s;
	}

	// ---- Eczane: yıldızlı yerler ----

	/** Yıldızlı il ve ilçeler tek listede: sırala, kaldır. Her öğe "tür	anahtar|ad". */
	private void editPharmacyStars(Context ctx) {
		List<String> work = new ArrayList<>();
		for (String k : new String[]{"ilce", "il"}) for (String x : YoldaPharmacy.stars(ctx, k)) work.add(k + "\t" + x);
		orderEditor(ctx, "Yıldızlı eczane yerleri", "kart bu sırayla gösterir", work, it -> {
			String e = it.substring(it.indexOf('\t') + 1);
			int b = e.indexOf('|');
			return ((b >= 0) ? e.substring(b + 1) : e) + (it.startsWith("il\t") ? " (il)" : "");
		}, l -> {
			List<String> il = new ArrayList<>(), ilce = new ArrayList<>();
			for (String it : l) (it.startsWith("il\t") ? il : ilce).add(it.substring(it.indexOf('\t') + 1));
			YoldaPharmacy.setStars(ctx, "il", il);
			YoldaPharmacy.setStars(ctx, "ilce", ilce);
			refreshCard(YoldaDeck.PHARMACY);
		}, it -> true);
	}

	// ---- YouTube kanallarım ----

	private void addYtChannel(Context ctx) {
		askText("YouTube kanalı ekle", "Kanal adı (ör. Habertürk, Yahya Bostan)", s -> {
			List<String> l = ytChannels(ctx);
			if (!l.contains(s)) l.add(s);
			saveYtChannels(ctx, l);
			YoldaStyle.toast(ctx, "Eklendi: " + s);
			refreshCard(YoldaDeck.YOUTUBE);
		});
	}

	private void showYtChannelsEditor(Context ctx) {
		List<String> work = ytChannels(ctx);
		orderEditor(ctx, "YouTube kanallarım", "kartta bu sırayla", work, x -> x, l -> {
			saveYtChannels(ctx, new ArrayList<>(l));
			refreshCard(YoldaDeck.YOUTUBE);
		}, x -> true);
	}

	// ---- Kişiler kartı sırası ----

	private void showContactsEditor(Context ctx) {
		List<YoldaCalls.Contact> work = YoldaCalls.favorites(ctx);
		if (work.isEmpty()) {
			YoldaStyle.toast(ctx, "Önce kişi ekle");
			return;
		}
		orderEditor(ctx, "Kişileri düzenle", "kartta bu sırayla", work, YoldaCalls.Contact::name, l -> {
			YoldaCalls.setFavorites(ctx, l);
			refreshCard(YoldaDeck.CALLS);
		}, x -> true);
	}

	// ---- Navigasyon kartı sırası ----

	/** Navigasyon kartındaki kısayol: anahtar (sıra için) ve ad. */
	private record NavItem(String key, String label) {
	}

	private static final String NAV_ORDER = "nav_order";

	/** Kartta gösterilecek kısayollar, kayıtlı sırayla: Ev, İş, Hedef ara, Aracım, son gidilenler. */
	private List<NavItem> navItems(Context ctx) {
		List<NavItem> l = new ArrayList<>();
		l.add(new NavItem("home", "⌂ Ev"));
		l.add(new NavItem("work", "İş"));
		l.add(new NavItem("search", "Hedef ara"));
		if (YoldaRadar.feature(ctx, "park") && (YoldaRadar.park(ctx) != null)) l.add(new NavItem("park", "🅿 Aracım"));
		for (String d : NavFragment.recent(ctx)) l.add(new NavItem("r:" + d, d));
		List<String> order = new ArrayList<>();
		try {
			org.json.JSONArray a = new org.json.JSONArray(prefs(ctx).getString(NAV_ORDER, "[]"));
			for (int i = 0; i < a.length(); i++) order.add(a.getString(i));
		} catch (Throwable ignore) {
		}
		YoldaChannelOrder.sort(l, order, NavItem::key);
		return l;
	}

	private void showNavEditor(Context ctx) {
		List<NavItem> work = navItems(ctx);
		orderEditor(ctx, "Navigasyon kısayolları", "kartta bu sırayla", work, NavItem::label, l -> {
			org.json.JSONArray a = new org.json.JSONArray();
			for (NavItem n : l) a.put(n.key());
			prefs(ctx).edit().putString(NAV_ORDER, a.toString()).apply();
			// son gidilenlerden kaldırılanlar listeden de silinir
			List<String> keep = new ArrayList<>();
			for (NavItem n : l) if (n.key().startsWith("r:")) keep.add(n.key().substring(2));
			NavFragment.keepRecent(ctx, keep);
			refreshCard(YoldaDeck.NAV);
		}, n -> n.key().startsWith("r:")); // yalnız son gidilenler silinir
	}

	/**
	 * Telefonun kişi seçicisi (rehber izni gerekmez; yalnız seçilen kişi okunur). Uygulamanın kendi sonuç
	 * yolu kullanılır: alan olarak registerForActivityResult araç ekranında (CarActivity bir ComponentActivity
	 * değil) deste açılırken uygulamayı çökertiyordu. Araçta seçici yok: telefondan eklenir.
	 */
	private void pickContact(Context ctx) {
		YoldaCalls.pick(getActivityDelegate(), ok -> {
			if (ok) refreshCard(YoldaDeck.CALLS);
		});
	}

	/** Kişi kutucuğu: renkli yuvarlakta baş harfler (ya da fotoğraf), altında ad. c null: "+ Ekle". */
	private View contactTile(Context ctx, MainActivityDelegate a, @Nullable YoldaCalls.Contact c, int ts) {
		LinearLayout col = new LinearLayout(ctx);
		col.setOrientation(LinearLayout.VERTICAL);
		col.setGravity(Gravity.CENTER_HORIZONTAL);
		FrameLayout circle = new FrameLayout(ctx);
		GradientDrawable g = new GradientDrawable();
		g.setShape(GradientDrawable.OVAL);
		g.setColor((c == null) ? 0x33FFFFFF : YoldaStyle.avatar(ctx, c.name())); // temanın tonlarında
		g.setStroke(Math.max(1, dp(2)), 0x66FFFFFF);
		YoldaGlass.paintSoft(circle, g);
		circle.setClipToOutline(true);
		circle.setOutlineProvider(new android.view.ViewOutlineProvider() {
			@Override
			public void getOutline(View v, android.graphics.Outline o) {
				o.setOval(0, 0, v.getWidth(), v.getHeight());
			}
		});
		if ((c != null) && (c.photo() != null)) {
			ImageView iv = new ImageView(ctx);
			iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
			try {
				iv.setImageURI(android.net.Uri.parse(c.photo()));
			} catch (Throwable ignore) {
			}
			circle.addView(iv, new FrameLayout.LayoutParams(-1, -1));
		}
		TextView in = text(ctx, (c == null) ? "+" : c.initials(), (c == null) ? 30 : 22, true, 0xFFFFFFFF);
		in.setGravity(Gravity.CENTER);
		if ((c == null) || (c.photo() == null)) circle.addView(in, new FrameLayout.LayoutParams(-1, -1));
		col.addView(circle, new LinearLayout.LayoutParams(ts, ts));
		TextView nm = text(ctx, (c == null) ? "Kişi ekle" : c.name().split("\\s+")[0], 13, true, 0xFFFFFFFF);
		nm.setSingleLine(true);
		nm.setEllipsize(TextUtils.TruncateAt.END);
		nm.setGravity(Gravity.CENTER);
		nm.setPadding(0, dp(4), 0, 0);
		col.addView(nm, new LinearLayout.LayoutParams(-1, -2));
		col.setClickable(true);
		pressEffect(col);
		if (c == null) {
			col.setContentDescription("Kişi ekle");
			col.setOnClickListener(v -> {
				pickContact(ctx);
			});
		} else {
			col.setContentDescription(c.name() + " ara");
			col.setOnClickListener(v -> {
				YoldaStyle.haptic(v);
				YoldaStyle.toast(ctx, c.name() + " aranıyor");
				YoldaCalls.call(a, c);
			});
			col.setOnLongClickListener(v -> {
				YoldaCalls.removeFavorite(ctx, c.number());
				YoldaStyle.toast(ctx, "Kaldırıldı: " + c.name());
				refreshCard(YoldaDeck.CALLS);
				return true;
			});
		}
		return col;
	}

	/** Sürüş kartının alt düğmeleri: Güncelle, Radar ekle, Park ettim (yazılı, eşit genişlikte). */
	private View radarPills(Context ctx) {
		LinearLayout bar = hrow(ctx);
		bar.setClipChildren(false);
		int h = primaryH(ctx, fit());
		View[] up = new View[1];
		List<Act> l = new ArrayList<>();
		l.add(new Act("Radar ekle", R.drawable.yi_add_location, true, "Buraya radar ekle", v -> YoldaStyle.toast(ctx,
				YoldaRadar.addHere(ctx) ? "Radar eklendi; buradan geçerken uyaracak" : "Konum henüz bilinmiyor")));
		l.add(new Act("Güncelle", R.drawable.yi_refresh, false, "Radar listesini güncelle", v -> {
			if (radarUpdating) return;
			radarUpdating = true;
			spin(up[0]);
			YoldaStyle.toast(ctx, "Radar listesi güncelleniyor…");
			YoldaRadar.update(ctx, r -> {
				radarUpdating = false;
				up[0].animate().cancel();
				up[0].setRotation(0);
				YoldaStyle.toast(ctx, r);
			});
		}));
		for (Act ac : l) {
			View p = actPill(ctx, ac);
			LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, h, 1f);
			if (bar.getChildCount() > 0) lp.leftMargin = dp(8);
			bar.addView(p, lp);
			up[0] = ((ViewGroup) p).getChildAt(0);
		}
		if (radarUpdating) spin(up[0]);
		radarUpdateView = new java.lang.ref.WeakReference<>(up[0]);
		return bar;
	}

	private static void spin(View v) {
		v.animate().rotationBy(360 * 20).setDuration(20_000).setInterpolator(new android.view.animation.LinearInterpolator()).start();
	}

	/** Kartın simge düğmeleri (yazısız, diğer düğmeler kadar büyük): güncelle, park et, radar ekle. */
	private LinearLayout radarActions(Context ctx, Fit fz) {
		LinearLayout row = hrow(ctx);
		row.setGravity(Gravity.CENTER_VERTICAL);
		int s = Math.max(48, fz.btn());
		ImageView up = iconAction(ctx, R.drawable.yi_refresh, "Radar listesini güncelle", s, v -> {
			if (radarUpdating) return;
			radarUpdating = true;
			v.animate().rotationBy(360 * 20).setDuration(20_000).setInterpolator(new android.view.animation.LinearInterpolator()).start();
			YoldaStyle.toast(ctx, "Radar listesi güncelleniyor…");
			YoldaRadar.update(ctx, r -> {
				radarUpdating = false;
				v.animate().cancel();
				v.setRotation(0);
				YoldaStyle.toast(ctx, r);
			});
		});
		if (radarUpdating) up.animate().rotationBy(360 * 20).setDuration(20_000)
				.setInterpolator(new android.view.animation.LinearInterpolator()).start();
		radarUpdateView = new java.lang.ref.WeakReference<>(up);
		row.addView(up, actionLp(s, false));
		row.addView(iconAction(ctx, R.drawable.yi_add_location, "Buraya radar ekle", s, v -> {
			YoldaStyle.haptic(v);
			YoldaStyle.toast(ctx, YoldaRadar.addHere(ctx) ? "Radar eklendi; buradan geçerken uyaracak" : "Konum henüz bilinmiyor");
		}), actionLp(s, true));
		return row;
	}

	private LinearLayout.LayoutParams actionLp(int s, boolean gap) {
		LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(s), dp(s));
		lp.leftMargin = dp(gap ? 10 : 8);
		return lp;
	}

	/** Yuvarlak, yazısız simge düğmesi (kartın cam düğmeleriyle aynı görünüm). */
	private ImageView iconAction(Context ctx, @DrawableRes int icon, String desc, int sizeDp, View.OnClickListener click) {
		ImageView b = new ImageView(ctx);
		b.setImageResource(icon);
		b.setImageTintList(ColorStateList.valueOf(0xFFFFFFFF));
		int p = Math.round(dp(sizeDp) * 0.26f);
		b.setPadding(p, p, p, p);
		GradientDrawable g = new GradientDrawable();
		g.setShape(GradientDrawable.OVAL);
		g.setColor(0x33FFFFFF);
		g.setStroke(Math.max(1, dp(1)), 0x55FFFFFF);
		YoldaGlass.paint(b, g);
		b.setContentDescription(desc);
		b.setClickable(true);
		b.setFocusable(true);
		b.setOnClickListener(click);
		pressEffect(b);
		return b;
	}

	private boolean radarUpdating;

	/** Karttan aç / kapat (izin yoksa önce sorulur). */
	private void toggleRadar(Context ctx) {
		boolean on = !YoldaRadar.isEnabled(ctx);
		if (on && !YoldaRadar.hasPermission(ctx)) {
			getActivityDelegate().getAppActivity().checkPermissions(android.Manifest.permission.ACCESS_COARSE_LOCATION,
					android.Manifest.permission.ACCESS_FINE_LOCATION).onCompletion((r, err) -> YoldaRadar.permissionChanged(ctx));
		}
		YoldaRadar.setEnabled(ctx, on);
		YoldaStyle.toast(ctx, on ? "Radar uyarıları açıldı" : "Radar uyarıları kapatıldı");
		lastRadarSub = null;
		refreshCard(YoldaDeck.RADAR);
	}

	private String pharmacySubtitle() {
		Context ctx = getContext();
		if (ctx == null) return "";
		YoldaPharmacy.Place il = YoldaPharmacy.selectedIl(ctx);
		YoldaPharmacy.Place ilce = YoldaPharmacy.selectedIlce(ctx);
		if (il == null) return "Bugünün nöbetçi eczaneleri, en yakını önce";
		return il.name() + ((ilce != null) ? (" · " + ilce.name()) : " · tüm ilçeler") + " · bugünün nöbetçileri";
	}

	/** Son görülen oynatıcı çubuğu yüksekliği (çubuk gizliyken de bu kadar yer ayrılır). */
	private int barReserve = -1;

	private int stableHeight(int h, boolean car) {
		if (YoldaStyle.DECK) return h; // destede çubuk hiç gösterilmez: kartlar tüm yüksekliği kullanır
		View cp = getActivityDelegate().getControlPanel();
		boolean shown = (cp != null) && (cp.getVisibility() == View.VISIBLE);
		if (shown && (cp.getHeight() > 0)) barReserve = cp.getHeight();
		if (barReserve < 0) barReserve = dp(me.aap.fermata.ui.view.YoldaPlayerBar.heightDp(requireContext()) + 12);
		return shown ? h : (h - barReserve);
	}

	@Override
	public void onResume() {
		super.onResume();
		if (root != null) root.post(() -> checkStale("açılış"));
		if (list != null) list.post(this::resize);
		me.aap.utils.app.App.get().getHandler().postDelayed(quakeTick, 4000);
	}

	@Override
	public void onHiddenChanged(boolean hidden) {
		super.onHiddenChanged(hidden);
		if (hidden) showOneMenu(false);
		if (!hidden && (oneBuilt || oneTall)) YoldaOne.homecoming();
		if (!hidden && oneBuilt && (root != null)) root.post(() -> enterOne(false));
		if (hidden) me.aap.fermata.ui.view.YoldaTubeInline.restore(); // Pano'daki YouTube görüntüsü yerine dönsün
		showVoiceOrb(hidden || !(panoWideBuilt || gridBuilt || dashBuilt)); // başka sayfada yüzen mikrofon görünür; Izgara / Panel'in kendi mikrofonu var
		if (!hidden) me.aap.utils.app.App.get().getHandler().postDelayed(quakeTick, 4000);
		if (!hidden && (getView() != null)) getView().postDelayed(sizeCheck, 400); // gizliyken alan ölçüsü değiştiyse
		boolean carFlip = oneBuilt && (getContext() != null) && (carBuilt != me.aap.fermata.ui.view.YoldaCarArt.isOn(requireContext(), me.aap.fermata.ui.view.YoldaCarArt.HOME)); // Ayarlar'da "Arabam" değişti
		if (!hidden && (root != null) && (carFlip || (phoneMode() != phoneBuilt))) { // Menü'den görünüm değişti: yeniden kur
			root.post(this::rebuildHome);
			return;
		}
		if (!hidden && (list != null)) list.post(() -> {
			if (!phoneBuilt) fixBodyMode(); // TV'den dönünce gövde bölünmüş kalmasın
			resetStaleSlack();
			resize();
			transform();
		});
	}

	// ---- yığılmış görünüm ----

	/** Ortadaki kart tam boy ve önde; uzaklaştıkça küçülür, solar, merkeze doğru çekilip arkasına yığılır. */
	// ---- Düzenle kipinde sürükle bırak ----

	private androidx.recyclerview.widget.ItemTouchHelper dragHelper;
	/** Sürüklenen kart (yığılmış görünüm onu kaydırmasın). */
	@Nullable
	private View dragging;
	private int dragFrom = -1, dragTo = -1;

	/** Düzenle kipinde karta basılı tutup sağa / sola sürükleyerek sıralama. */
	private final class DragCallback extends androidx.recyclerview.widget.ItemTouchHelper.Callback {
		@Override
		public int getMovementFlags(@NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder vh) {
			return editing ? makeMovementFlags(androidx.recyclerview.widget.ItemTouchHelper.LEFT
					| androidx.recyclerview.widget.ItemTouchHelper.RIGHT, 0) : 0;
		}

		@Override
		public boolean isLongPressDragEnabled() {
			return false; // kartın kendi basılı tutması başlatır (startDrag)
		}

		@Override
		public boolean isItemViewSwipeEnabled() {
			return false;
		}

		@Override
		public boolean onMove(@NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder from, @NonNull RecyclerView.ViewHolder to) {
			int a = from.getBindingAdapterPosition(), b = to.getBindingAdapterPosition();
			if ((a < 0) || (b < 0) || (Math.abs(a - b) != 1)) return false;
			if (deck.move(a, b - a) != b) return false;
			adapter.notifyItemMoved(a, b);
			dragTo = b;
			YoldaStyle.haptic(rv);
			return true;
		}

		@Override
		public void onSwiped(@NonNull RecyclerView.ViewHolder vh, int dir) {
		}

		@Override
		public void onSelectedChanged(@Nullable RecyclerView.ViewHolder vh, int state) {
			super.onSelectedChanged(vh, state);
			if ((state == androidx.recyclerview.widget.ItemTouchHelper.ACTION_STATE_DRAG) && (vh != null)) {
				dragging = vh.itemView;
				dragFrom = dragTo = vh.getBindingAdapterPosition();
				vh.itemView.animate().scaleX(1.04f).scaleY(1.04f).setDuration(120).start();
				vh.itemView.setTranslationZ(dp(24));
			}
		}

		@Override
		public void clearView(@NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder vh) {
			super.clearView(rv, vh);
			dragging = null;
			int to = dragTo;
			boolean moved = (to >= 0) && (to != dragFrom);
			dragFrom = dragTo = -1;
			if (moved) {
				YoldaLog.add("Deste: kart sürüklenerek " + (to + 1) + ". sıraya taşındı");
				afterChange(to); // kartlardaki konumlar (düğmeler) yenilensin
			} else {
				rv.post(YoldaDeckFragment.this::transform);
			}
		}
	}

	/** Düzenle kipinde basılı tutulan kartı sürüklemeye başlat. */
	private void startDrag(View card) {
		if ((dragHelper == null) || (list == null)) return;
		RecyclerView.ViewHolder vh = list.findContainingViewHolder(card);
		if (vh != null) dragHelper.startDrag(vh);
	}

	private final Runnable attachTransform = this::transform;

	private void transform() {
		if ((list == null) || !isAdded() || (getContext() == null)) return;
		float center = list.getWidth() / 2f;
		for (int i = 0; i < list.getChildCount(); i++) {
			View c = list.getChildAt(i);
			if (c == dragging) continue;
			float cc = (c.getLeft() + c.getRight()) / 2f;
			float d = (cc - center) / Math.max(1f, cardW);
			float ad = Math.min(Math.abs(d), 2f);
			float s = 1f - 0.14f * Math.min(ad, 1.5f);
			c.setScaleX(s);
			c.setScaleY(s);
			c.setTranslationX(-d * cardW * 0.30f); // komşular merkeze çekilip ortadakinin arkasında kalır
			// yan kartlar tamamen söner (içi boş levha ve kenar çizgisi gibi duruyordu; dikey telefonda da);
			// kaydırırken yumuşakça belirir, yerlerini sayfa noktaları gösterir
			c.setAlpha(Math.max(0f, 1f - ad * 1.8f));
			c.setRotationY(-Math.max(-1f, Math.min(1f, d)) * 6f);
			c.setCameraDistance(cardW * 12f);
			if (!lowFx) c.setTranslationZ(dp(12) * (1f - Math.min(ad, 1f)));
			// yan kart: yazılar solar (yalnız kartın rengi ve simgesi görünür; kesik yazı yok)
			if (peekFade(c) instanceof List<?> fl) {
				float fa = Math.max(0f, 1f - Math.min(ad, 1f) * 1.6f);
				for (Object o : fl) if (o instanceof View fv) fv.setAlpha(fa);
			}
		}
		list.invalidate();
		updateGlow();
	}

	/** Yatay / araç Destesi: tek kart (yan kartlar gizli, kart geniş). */
	private boolean soloDeck() {
		return (deckSide != null) || lowFx
				|| (getResources().getConfiguration().orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE);
	}

	/** Kartın solan yazı listesi: kartın kendisinde ya da onu saran kabın içinde (iki kat derine kadar). */
	@Nullable
	private static Object peekFade(View c) {
		Object o = c.getTag(R.id.yolda_peek_fade);
		if (o != null) return o;
		if (c instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) {
			View ch = g.getChildAt(i);
			o = ch.getTag(R.id.yolda_peek_fade);
			if (o != null) return o;
			if (ch instanceof ViewGroup g2) for (int j = 0; j < g2.getChildCount(); j++) {
				o = g2.getChildAt(j).getTag(R.id.yolda_peek_fade);
				if (o != null) return o;
			}
		}
		return null;
	}

	/** Görünen kartların renklerini ortaya yakınlıklarına göre karıştırıp arka plan ışıklarına verir. */
	@Nullable
	private YoldaGlow rootGlow() {
		try {
			return YoldaGlow.of(getActivityDelegate().findViewById(R.id.main_activity));
		} catch (Throwable ex) {
			return null;
		}
	}

	private void updateGlow() {
		YoldaGlow glow = rootGlow();
		if ((glow == null) || (list == null) || (cardW <= 0)) return;
		float center = list.getWidth() / 2f;
		float[] a = new float[4], b = new float[4];
		float sum = 0;
		for (int i = 0; i < list.getChildCount(); i++) {
			View c = list.getChildAt(i);
			int pos = list.getChildAdapterPosition(c);
			if ((pos < 0) || (pos >= deck.size())) continue;
			float d = Math.abs((c.getLeft() + c.getRight()) / 2f - center) / cardW;
			float w = Math.max(0f, 1f - d);
			if (w <= 0) continue;
			Look lk = look(deck.get(pos));
			YoldaArt.Art ha = heroArt;
			if ((ha != null) && YoldaDeck.MUSIC.equals(deck.get(pos).type())) // müzik kartı ortadayken ışık kapağın renginde
				lk = new Look(ha.c1(), ha.c2(), lk.icon(), lk.tint(), lk.tag(), lk.sub());
			if (noble()) { // asil: zemin yalnız hafifçe kartın tonunu alır
				int ac = YoldaStyle.nobleAccent(lk.c1);
				add(a, YoldaStyle.calm(ac, 0.6f, 0.30f), w);
				add(b, YoldaStyle.calm(ac, 0.4f, 0.20f), w);
			} else {
				add(a, lk.c1, w);
				add(b, lk.c2, w);
			}
			sum += w;
		}
		if (sum <= 0) return;
		glow.setColors(mix(a, sum), mix(b, sum));
	}

	private static void add(float[] acc, int c, float w) {
		acc[0] += ((c >> 16) & 0xFF) * w;
		acc[1] += ((c >> 8) & 0xFF) * w;
		acc[2] += (c & 0xFF) * w;
	}

	private static int mix(float[] acc, float sum) {
		return 0xFF000000 | (Math.round(acc[0] / sum) << 16) | (Math.round(acc[1] / sum) << 8) | Math.round(acc[2] / sum);
	}

	/** Ortaya en yakın kart en son (en üstte) çizilir. */
	private int drawingOrder(int count, int i) {
		// kaydırma/silme animasyonunda sayılan çocuk o an listede olmayabilir (getChildAt null): çökme yerine sırasıyla
		if ((list == null) || (count != list.getChildCount())) return i;
		float center = list.getWidth() / 2f;
		Integer[] idx = new Integer[count];
		float[] dist = new float[count];
		for (int k = 0; k < count; k++) {
			idx[k] = k;
			View v = list.getChildAt(k);
			dist[k] = (v != null) ? Math.abs((v.getLeft() + v.getRight()) / 2f - center) : Float.MAX_VALUE;
		}
		java.util.Arrays.sort(idx, (a, b) -> Float.compare(dist[b], dist[a]));
		return idx[i];
	}

	private int centerPosition() {
		if ((list == null) || (snap == null)) return -1; // telefon görünümünde deste listesi yok
		View v = snap.findSnapView(list.getLayoutManager());
		return (v != null) ? list.getChildAdapterPosition(v) : -1;
	}

	static final int DOTS_MAX = 11;

	/** Görünen nokta penceresi [baş, son): {@code cur} mümkünse ortada, en çok {@code max} nokta. */
	static int[] dotWindow(int size, int cur, int max) {
		if (size <= max) return new int[]{0, Math.max(0, size)};
		int c = Math.max(0, Math.min(size - 1, cur));
		int st = Math.max(0, Math.min(size - max, c - max / 2));
		return new int[]{st, st + max};
	}

	private void updateDots() {
		if ((dots == null) || !isAdded() || (getContext() == null)) return;
		Context ctx = requireContext();
		dots.removeAllViews();
		int cur = centerPosition();
		int home = homeCardIndex();
		// Kart çoksa (34 kart) bütün noktalar bir şerit gibi ekranı kaplıyordu, sesli komut düğmesine değiyordu:
		// en çok 11 nokta, çalan kart ortada kayan pencere; pencerenin ucunda devamı olduğu küçük noktayla belli
		int[] w = dotWindow(deck.size(), cur, DOTS_MAX);
		int n = Math.max(1, w[1] - w[0]);
		int avail = Math.max(dp(120), ((dots.getWidth() > 0) ? dots.getWidth() : getResources().getDisplayMetrics().widthPixels) - dp(32));
		int per = (avail - dp(15)) / n; // ortadaki uzun nokta için pay
		int mg = Math.max(1, Math.min(dp((deckSide != null) ? 4 : 3), per / 4));
		int sz = Math.max(dp(3), Math.min(dp((deckSide != null) ? 9 : 7), per - 2 * mg));
		int curW = Math.min(dp((deckSide != null) ? 26 : 22), sz * 3);
		for (int i = w[0]; i < w[1]; i++) {
			boolean edge = ((i == w[0]) && (w[0] > 0)) || ((i == w[1] - 1) && (w[1] < deck.size()));
			if ((i == home) && !edge) { // ana kart: nokta yerine ev simgesi (ortadaysa parlak, değilse soluk)
				android.widget.ImageView hv = new android.widget.ImageView(ctx);
				hv.setImageResource(R.drawable.yi_home_fill);
				hv.setImageTintList(android.content.res.ColorStateList.valueOf((i == cur) ? 0xFFFFFFFF : 0x99FFFFFF));
				hv.setContentDescription("Ana kart");
				int hs = Math.max(sz + dp(4), Math.min(dp((i == cur) ? 15 : 12), sz * 2));
				LinearLayout.LayoutParams hl = new LinearLayout.LayoutParams(hs, hs);
				hl.leftMargin = hl.rightMargin = mg;
				hl.gravity = Gravity.CENTER_VERTICAL;
				dots.addView(hv, hl);
				continue;
			}
			View d = new View(ctx);
			GradientDrawable g = new GradientDrawable();
			g.setCornerRadius(dp(4));
			g.setColor((i == cur) ? 0xFFFFFFFF : 0x55FFFFFF);
			d.setBackground(g);
			int ds = edge ? Math.max(dp(3), sz / 2) : sz; // devamı var
			LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams((i == cur) ? curW : ds, ds);
			lp.leftMargin = lp.rightMargin = mg;
			lp.gravity = Gravity.CENTER_VERTICAL;
			dots.addView(d, lp);
		}
	}

	// ---- hızlı geçiş: sayfa noktalarına basınca mini kart şeridi ----

	@Nullable
	private LinearLayout jumpStrip;
	private int jumpSel = -1;
	private final Runnable hideJump = this::hideJumpStrip;

	/** Noktalara / şeride dokunuş: basınca şerit açılır, parmak gezdikçe deste o karta geçer, bırakınca kalır. */
	private boolean onJumpTouch(MotionEvent e) {
		switch (e.getActionMasked()) {
			case MotionEvent.ACTION_DOWN -> {
				if (editing) return false;
				showJumpStrip();
				jumpTo(e.getRawX(), false);
			}
			case MotionEvent.ACTION_MOVE -> jumpTo(e.getRawX(), false);
			case MotionEvent.ACTION_UP -> {
				jumpTo(e.getRawX(), true);
				if (root != null) {
					root.removeCallbacks(hideJump);
					root.postDelayed(hideJump, 1400);
				}
			}
			case MotionEvent.ACTION_CANCEL -> {
				if (root != null) root.postDelayed(hideJump, 600);
			}
			default -> {
			}
		}
		return true;
	}

	/** Şeridi kurar (her açılışta güncel deste ve tema) ve gösterir. */
	private void showJumpStrip() {
		if ((root == null) || (getContext() == null)) return;
		Context ctx = requireContext();
		root.removeCallbacks(hideJump);
		if (jumpStrip != null) root.removeView(jumpStrip);
		LinearLayout s = new LinearLayout(ctx);
		s.setOrientation(LinearLayout.HORIZONTAL);
		s.setGravity(Gravity.CENTER_VERTICAL);
		s.setPadding(dp(8), dp(6), dp(8), dp(6));
		s.setBackground(YoldaStyle.glass(ctx, t, 16));
		s.setElevation(dp(24));
		s.setOnTouchListener((v, e) -> onJumpTouch(e)); // şerit üzerinde de kaydırılır / dokunulur
		int n = Math.max(1, deck.size());
		// Bütün mini kartlar ekrana sığmalı (yoksa sağdakiler taşar, sağ uca kaydırınca son karta varılmaz):
		// kart çoksa aralık ve genişlik daralır; simgeye yer kalmazsa yalnız renk
		int gap = (n > 24) ? dp(2) : dp(4);
		int avail = root.getWidth() - dp(40) - (n - 1) * gap;
		int w = Math.max(dp(6), Math.min(dp(48), avail / n));
		int h = dp(36);
		boolean noble = noble();
		for (int i = 0; i < deck.size(); i++) {
			YoldaDeck.Card c = deck.get(i);
			Look lk = look(c);
			FrameLayout m = new FrameLayout(ctx);
			GradientDrawable g = noble
					? new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{0xFF22252F, 0xFF16181F})
					: new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{lk.c1(), lk.c2()});
			g.setCornerRadius(dp(9));
			if (noble) g.setStroke(Math.max(1, dp(1)), YoldaStyle.alpha(YoldaStyle.nobleAccent(lk.c1()), 0.6f));
			YoldaGlass.paintSoft(m, g);
			m.setContentDescription(c.title());
			ImageView ic = new ImageView(ctx);
			ic.setImageResource(lk.icon());
			if (lk.tint()) ic.setImageTintList(ColorStateList.valueOf(noble ? YoldaStyle.nobleAccent(lk.c1()) : 0xFFFFFFFF));
			int is = Math.min(dp(18), w - dp(6));
			if (is >= dp(10)) m.addView(ic, new FrameLayout.LayoutParams(is, is, Gravity.CENTER));
			LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(w, h);
			if (i > 0) lp.leftMargin = gap;
			s.addView(m, lp);
		}
		FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
		if (deckSide != null) { // noktalar başlıkta: şerit hemen altında
			flp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
			flp.topMargin = ((topRow != null) ? topRow.getBottom() : dp(56)) + dp(4);
		} else flp.bottomMargin = ((dots != null) ? dots.getHeight() : dp(30)) + dp(2);
		root.addView(s, flp);
		jumpStrip = s;
		jumpSel = -1;
		s.setAlpha(0f);
		s.setTranslationY(dp(10));
		s.animate().alpha(1f).translationY(0).setDuration(140).start();
		highlightJump(centerPosition());
	}

	/** Parmağın altındaki mini kart (yoksa en yakını); değiştiyse deste hemen o karta geçer. */
	private void jumpTo(float rawX, boolean done) {
		LinearLayout s = jumpStrip;
		if ((s == null) || (s.getChildCount() == 0) || !isAdded()) return;
		int best = 0;
		float bd = Float.MAX_VALUE;
		int[] l = new int[2];
		for (int i = 0; i < s.getChildCount(); i++) {
			View c = s.getChildAt(i);
			c.getLocationOnScreen(l);
			float cx = l[0] + c.getWidth() / 2f;
			float d = Math.abs(rawX - cx);
			if (d < bd) {
				bd = d;
				best = i;
			}
		}
		if (best != jumpSel) {
			highlightJump(best);
			YoldaStyle.haptic(s);
			scrollToCard(best);
			prefs(requireContext()).edit().putInt(PREF_POS, best).apply();
		} else if (done) {
			scrollToCard(best);
		}
	}

	private void highlightJump(int sel) {
		LinearLayout s = jumpStrip;
		if (s == null) return;
		jumpSel = sel;
		for (int i = 0; i < s.getChildCount(); i++) {
			View c = s.getChildAt(i);
			boolean on = (i == sel);
			c.animate().scaleX(on ? 1.22f : 1f).scaleY(on ? 1.22f : 1f).alpha(on ? 1f : 0.7f).setDuration(90).start();
			c.setElevation(on ? dp(6) : 0);
		}
	}

	private void hideJumpStrip() {
		LinearLayout s = jumpStrip;
		jumpStrip = null;
		if (s == null) return;
		// Gecikmeli çağrı: bu arada sayfa kapanmış olabilir (önceden burada çöküyordu)
		android.view.ViewParent par = s.getParent();
		if (!isAdded() || (getContext() == null) || (root == null)) {
			if (par instanceof ViewGroup g) g.removeView(s);
			return;
		}
		float d = s.getResources().getDisplayMetrics().density;
		s.animate().alpha(0f).translationY(10 * d).setDuration(160).withEndAction(() -> {
			if (s.getParent() instanceof ViewGroup g) g.removeView(s);
		}).start();
	}

	@Override
	public void onDestroyView() {
		me.aap.fermata.ui.view.YoldaTubeInline.restore();
		showVoiceOrb(true);
		placeInlineVideo(null);
		inlineVideo(false);
		if (root != null) root.removeCallbacks(phoneLater);
		if (root != null) root.removeCallbacks(hideJump); // sayfa kapanırken bekleyen şerit kapatma çalışmasın
		me.aap.utils.app.App.get().getHandler().removeCallbacks(quakeTick); // kapanan ekranı bir dakika daha tutmasın
		YoldaRadar.removeListener(radarListener);
		YoldaArt.unlisten(artListener);
		covers.clear();
		YoldaRouteWeather.removeListener(routeWeatherListener);
		YoldaMapsNav.removeListener(mapsListener);
		guideViews = null;
		jumpStrip = null;
		nowPill = null;
		overlay = null; // görünümle birlikte gitti
		pickerRows = null;
		editing = false;
		super.onDestroyView();
	}

	/** Testler için: ortadaki kartın sırası. */
	String scrollForTest() {
		return "kaydırma " + ((list == null) ? "liste yok" : (list.getScrollState() + ", kart " + ((deck == null) ? 0 : deck.size()) + ", düzenleme " + editing));
	}

	public int currentCard() {
		return centerPosition();
	}

	/** Testler için: hızlı geçiş şeridi açık mı ve kaç mini kart var. */
	public int jumpStripSize() {
		return (jumpStrip != null) ? jumpStrip.getChildCount() : 0;
	}

	@androidx.annotation.Nullable
	private ImageView restoreBtn;
	@androidx.annotation.Nullable
	private TextView wxChip;

	/** Çok dar yatay Destede (araç) hava kapsülü gösterilmez: üst satır taşmasın. */
	private boolean wxHidden;

	private void updateWeatherChip() {
		TextView c = wxChip;
		if (c == null) return;
		if ((weather == null) || wxHidden) { // çok dar üst satırda yer yok
			c.setVisibility(View.GONE);
			return;
		}
		c.setText(YoldaWeather.emojiNow(weather.code()) + " " + weather.temp() + "°");
		c.setContentDescription("Hava: " + weather.temp() + " derece, " + YoldaWeather.text(weather.code()) + ". Ayrıntı için dokun");
		c.setVisibility(View.VISIBLE);
	}

	@Nullable
	private TextView deckSign, deckSpeed;
	@Nullable
	private View deckSpeedBox;
	private boolean deckSpeedWide, deckSpeedSmall, deckBigSign;

	/** Üst satır sığmadığı için hız hapı kaldırıldı (bu kurulumda). */
	private boolean deckSpeedDropped;

	/** Tek satırlık üst kısım sığmıyorsa sırayla hava ve hız gizlenir (son öğe satırın sağından taşıyordu). */
	private void fitTopRow(LinearLayout top) {
		if (top != topRow) return;
		View last = null;
		for (int i = top.getChildCount() - 1; i >= 0; i--) {
			View c = top.getChildAt(i);
			if (c.getVisibility() == View.VISIBLE) {
				last = c;
				break;
			}
		}
		if ((last == null) || ((last.getRight() <= top.getWidth() - top.getPaddingRight() + dp(1)) && !squeezed(last))) return;
		if ((wxChip != null) && (wxChip.getParent() == top) && !wxHidden) {
			wxHidden = true;
			YoldaLog.add("Deste: üst satır sığmadı, hava gizlendi");
			top.post(this::updateWeatherChip);
		} else if ((deckSpeedBox != null) && (deckSpeedBox.getParent() == top) && !deckSpeedDropped) {
			deckSpeedDropped = true;
			YoldaLog.add("Deste: üst satır sığmadı, hız gizlendi");
			View sp = deckSpeedBox;
			top.post(() -> sp.setVisibility(View.GONE));
		}
	}

	@androidx.annotation.VisibleForTesting
	public boolean headerCutForTest() {
		LinearLayout top = topRow;
		if ((top == null) || !top.isShown()) return false;
		for (int i = 0; i < top.getChildCount(); i++) if (top.getChildAt(i).isShown() && squeezed(top.getChildAt(i))) return true;
		return false;
	}

	/** Satırın sonuna sıkışıp içindekiler taşıyor mu (ana sayfa düğmesi gelince kapsülün sağ ucu düz kesiliyordu). */
	private static boolean squeezed(View v) {
		if (!(v instanceof ViewGroup g)) return false;
		for (int i = 0; i < g.getChildCount(); i++) {
			View c = g.getChildAt(i);
			if ((c.getVisibility() != View.GONE) && (c.getRight() > g.getWidth() - g.getPaddingRight() + 1)) return true;
		}
		return false;
	}

	/** Üst satır ve başlıklardaki küçük hız göstergeleri (Temalar'da "Sade" dışındaki biçimler). */
	private final java.util.Set<YoldaGauge> gauges = java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());

	/** Levha ve yazının yerine seçilen gösterge; "Sade"de dokunmaz. */
	private void gaugeInto(Context ctx, LinearLayout box, int hDp, View... instead) {
		String g = YoldaMetal.gauge(ctx);
		if (YoldaMetal.PLAIN.equals(g)) return;
		for (View v : instead) v.setVisibility(View.GONE);
		YoldaGauge v = new YoldaGauge(ctx, g, hDp * 0.32f);
		box.addView(v, new LinearLayout.LayoutParams(dp(hDp * 182 / 96), dp(hDp)));
		gauges.add(v);
		feedGauges();
	}

	private void feedGauges() {
		for (YoldaGauge g : gauges) {
			int spd = YoldaRadar.hasFix() ? YoldaRadar.speed : -1;
			g.set(spd, YoldaRadar.limit, YoldaRadar.limitEstimated, (spd >= 0) && YoldaRadar.over(), YoldaRadar.ahead != null, "km/s");
		}
	}

	/** Deste üst satırındaki hız hapı: levha sınırı, yanında anlık hız; radar kapalıysa gizli. */
	private void updateDeckSpeed() {
		feedGauges();
		Context ctx = getContext();
		if ((ctx == null) || (deckSign == null) || (deckSpeed == null) || (deckSpeedBox == null)) return;
		if (deckSpeedDropped) {
			if (deckSpeedBox.getVisibility() != View.GONE) deckSpeedBox.setVisibility(View.GONE);
			return;
		}
		boolean on = deckSpeedWide && YoldaRadar.isEnabled(ctx);
		// kapalıyken yer tutar (INVISIBLE): üst satırın boyu değişip deste yeniden dizilmesin, kart kaymasın
		int vis = on ? View.VISIBLE : View.INVISIBLE;
		if (deckSpeedBox.getVisibility() != vis) deckSpeedBox.setVisibility(vis);
		if (!on) return;
		int lim = YoldaRadar.limit;
		String ls = (lim > 0) ? String.valueOf(lim) : "—";
		if (!ls.contentEquals(deckSign.getText())) deckSign.setText(ls);
		deckSign.setTextSize(deckSpeedSmall ? ((lim >= 100) ? 8 : 10) : deckBigSign ? ((lim >= 100) ? 17 : 20) : ((lim >= 100) ? 14 : 16));
		deckSign.setAlpha((lim > 0) && !YoldaRadar.limitEstimated ? 1f : 0.7f);
		int spd = YoldaRadar.speed;
		boolean fix = YoldaRadar.hasFix() && (spd >= 0);
		String num = fix ? String.valueOf(spd) : "—";
		CharSequence ss = deckSpeedSmall ? num : speedText(num); // dar satırda yalnız sayı; kapsülde "48 km/s"
		if (!ss.toString().contentEquals(deckSpeed.getText())) deckSpeed.setText(ss);
		deckSpeed.setTextColor(fix && (lim > 0) && (spd > lim) ? 0xFFFF6B6B : t.ink);
		if (deckRadar != null) {
			YoldaRadarCore.Ahead ah = YoldaRadar.ahead;
			String r = (ah != null) ? ("Radar " + RadarFragment.meters(ah.meters()))
					: (lim > 0) ? ("Sınır " + lim + (YoldaRadar.limitEstimated ? " ~" : "")) : "Radar yok";
			if (!r.contentEquals(deckRadar.getText())) deckRadar.setText(r);
			deckRadar.setTextColor((ah != null) ? 0xFFFDBA74 : t.muted);
		}
	}

	/** Testler için: destedeki kartın görünümü (bağlıysa). */
	@androidx.annotation.Nullable
	public View cardView(int pos) {
		RecyclerView.ViewHolder h = (list != null) ? list.findViewHolderForAdapterPosition(pos) : null;
		return (h != null) ? h.itemView : null;
	}

	public boolean isEditing() {
		return editing;
	}

	/** Testler için. */
	public String weatherChipText() {
		return ((wxChip != null) && (wxChip.getVisibility() == View.VISIBLE)) ? wxChip.getText().toString() : null;
	}

	private List<YoldaDeck.Card> removedCards() {
		return YoldaDeck.decodeCards(prefs(requireContext()).getString("deck_removed", ""));
	}

	private void saveRemoved(List<YoldaDeck.Card> l) {
		prefs(requireContext()).edit().putString("deck_removed", YoldaDeck.encodeCards(l)).apply();
	}

	private void stashRemoved(YoldaDeck.Card c) {
		List<YoldaDeck.Card> l = removedCards();
		l.removeIf(x -> x.type().equals(c.type()) && x.data().equals(c.data()));
		l.add(0, c);
		while (l.size() > 30) l.remove(l.size() - 1);
		saveRemoved(l);
	}

	/** Kaldırılan sabit ve kullanıcı kartı sayısı. */
	public int removedCount() {
		return deck.missingBuiltIns().size() + removedCards().size();
	}

	private boolean narrowHeader;
	/** Geniş yatay Deste: saat ile hız sınırının yan yana durduğu satır. */
	@Nullable
	private LinearLayout deckClockRow;
	@Nullable
	private TextView deckRadar;
	/** Yatay Deste: solda saat, tarih, hava ve hız sütunu (yoksa null). */
	@Nullable
	private LinearLayout deckSide;

	/**
	 * Saat yazısını kendine kalan genişliğe sığdırır (en çok maxSp, en az minSp): "88:88" ölçülür, saat değişince
	 * boyut oynamaz. Dar başlıkta düğmeler kesilmesin, saat iki satıra kırılmasın.
	 */
	private static void fitClock(TextView clock, float maxSp, float minSp) {
		// Satır yüksekliği en büyük boya göre sabit: yazı küçülse de başlık (ve deste) boyu değişmez. Önceden
		// Düzenle kipinde tema / ayarlar gizlenince saat büyüyor, başlık uzuyor, deste yeniden boyutlanıp başka
		// karta kayıyordu (düzenlenmek istenen kartın ✎'i kayboluyordu).
		float d0 = clock.getResources().getDisplayMetrics().scaledDensity;
		android.graphics.Paint p0 = new android.graphics.Paint(clock.getPaint());
		p0.setTextSize(maxSp * d0);
		android.graphics.Paint.FontMetrics fm = p0.getFontMetrics();
		clock.setMinHeight((int) Math.ceil(fm.bottom - fm.top));
		clock.setGravity(Gravity.CENTER_VERTICAL);
		clock.addOnLayoutChangeListener((v, l, t0, r, b, ol, ot, or, ob) -> {
			int avail = v.getWidth() - v.getPaddingLeft() - v.getPaddingRight();
			if (avail <= 0) return;
			float d = v.getResources().getDisplayMetrics().scaledDensity;
			android.graphics.Paint pt = new android.graphics.Paint(((TextView) v).getPaint());
			float cur = ((TextView) v).getTextSize() / d;
			float sp = Math.min(maxSp, cur); // yalnız küçülür, geri büyümez (düzenleme kipinde düğme gizlenince de)
			while (sp > minSp) {
				pt.setTextSize(sp * d);
				if (pt.measureText("88:88") <= avail) break;
				sp -= 1f;
			}
			if (cur - sp >= 0.5f) {
				float fs = sp;
				v.post(() -> ((TextView) v).setTextSize(fs));
			}
		});
	}
	@androidx.annotation.Nullable
	private LinearLayout dateLine;
	@androidx.annotation.Nullable
	private ImageView themeBtnView, setBtnView;

	private void updateRestoreBtn() {
		boolean show = editing && (removedCount() > 0);
		if (restoreBtn != null) restoreBtn.setVisibility(show ? View.VISIBLE : View.GONE);
		// Dar ekranda düzenlerken tema / ayarlar yerine ↺ (üst satır taşmasın)
		int tv = (narrowHeader && editing) ? View.GONE : View.VISIBLE;
		if (themeBtnView != null) themeBtnView.setVisibility(tv);
		if (setBtnView != null) setBtnView.setVisibility(tv);
	}

	/** Kaldırılan kartlar: dokununca destedeki eski yerine (sabit kart) ya da "Ekle"nin önüne geri gelir. */
	private void showRestoreMenu() {
		List<Row> rows = new ArrayList<>();
		addRestoreRows(rows);
		if (rows.isEmpty()) {
			YoldaStyle.toast(requireContext(), "Kaldırılmış kart yok");
			return;
		}
		showPicker("Kaldırılan kartlar", rows, null);
	}

	private void addRestoreRows(List<Row> rows) {
		for (String type : deck.missingBuiltIns()) {
			rows.add(new Row(YoldaDeck.titleOf(type) + " kartı", "Kaldırılmış kart · dokun, geri gelsin", null, R.drawable.yi_history,
					() -> {
						afterChange(deck.restore(type));
						YoldaStyle.toast(requireContext(), "Geri geldi: " + YoldaDeck.titleOf(type));
						updateRestoreBtn();
					}));
		}
		for (YoldaDeck.Card c : removedCards()) {
			rows.add(new Row(c.title(), "Kaldırdığın kart · dokun, geri gelsin", c.logo(), R.drawable.yi_history, () -> {
				int at = deck.add(c.type(), c.title(), c.data(), c.logo());
				List<YoldaDeck.Card> l = removedCards();
				l.removeIf(x -> x.type().equals(c.type()) && x.data().equals(c.data()));
				saveRemoved(l);
				afterChange(at);
				YoldaStyle.toast(requireContext(), "Geri geldi: " + c.title());
				updateRestoreBtn();
			}));
		}
	}

	private void setEditing(boolean on) {
		if ((list == null) || (adapter == null) || (editBtn == null)) { // telefon görünümü: deste yok, kendi düzenleyicisi
			if (on && (getContext() != null)) showPhoneCardsEditor(requireContext());
			return;
		}
		int keep = centerPosition(); // düzenleme kipine girip çıkarken ortadaki kart değişmesin
		editing = on;
		railRefresh();
		updateHomeCardBtn();
		updateRestoreBtn();
		editBtn.setImageResource(on ? R.drawable.yi_check : R.drawable.yi_edit);
		if ((editPillView != null) && (editBtn.getParent() == editPillView)) {
			editPillView.setContentDescription(on ? "Bitti" : "Düzenle");
		} else {
			editBtn.setContentDescription(on ? "Bitti" : "Düzenle");
		}
		if (editLabel != null) editLabel.setText(on ? "Bitti" : "Düzenle");
		adapter.notifyDataSetChanged();
		list.post(() -> {
			if (!isAdded()) return;
			if ((keep >= 0) && (centerPosition() != keep)) scrollToCard(keep);
			transform();
		});
		if (on) YoldaStyle.toast(requireContext(), "Düzenle: kartı basılı tutup sürükle ya da ◀ ▶ ile sırala · sağ üstteki ✕ kaldırır");
	}

	// ---- kart görünümü ----

	private final class Holder extends RecyclerView.ViewHolder {
		final FrameLayout box;

		Holder(FrameLayout box) {
			super(box);
			this.box = box;
		}
	}

	private final class DeckAdapter extends RecyclerView.Adapter<Holder> {
		@NonNull
		@Override
		public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
			FrameLayout box = new FrameLayout(parent.getContext());
			box.setClipChildren(false);
			box.setLayoutParams(new RecyclerView.LayoutParams(Math.max(1, cardW), -1));
			return new Holder(box);
		}

		@Override
		public void onBindViewHolder(@NonNull Holder h, int pos) {
			if ((pos >= 0) && (pos < deck.size()) && YoldaDeck.RADAR.equals(deck.get(pos).type())) {
				radarBinds++;
				if (radarBinds > 1) YoldaLog.add("Deste: Sürüş kartı yeniden kuruldu (" + rebuildReason + ")");
			}
			ViewGroup.LayoutParams lp = h.box.getLayoutParams();
			lp.width = Math.max(1, cardW);
			h.box.setLayoutParams(lp);
			h.box.removeAllViews();
			if (cardW <= 0) return;
			// Yatay telefonda kart üstte: oynatıcı çubuğu için ayrılan yer kartın altında kalır (üstte boşluk olmaz)
			boolean top = (getContext() != null) && (list != null) && (list.getWidth() > list.getHeight() * 1.2f);
			long t0 = android.os.SystemClock.uptimeMillis();
			View cv = card(h.box.getContext(), deck.get(pos), pos);
			me.aap.fermata.ui.view.YoldaJank.took("Kart " + deck.get(pos).type(), t0, 0); // yavaş kuran kartı bul
			h.box.addView(cv,
					new FrameLayout.LayoutParams(-1, cardH, top ? Gravity.TOP : Gravity.CENTER_VERTICAL));
		}

		@Override
		public int getItemCount() {
			return deck.size();
		}
	}

	/** Kartın renkleri, simgesi, etiketi ve açıklaması türüne göre. */
	private record Look(int c1, int c2, @DrawableRes int icon, boolean tint, String tag, String sub) {
	}

	/** İki rengi k oranında karıştır (0: a, 1: b). */
	private static int mix(int a, int b, float k) {
		int r = Math.round(((a >> 16) & 0xFF) + (((b >> 16) & 0xFF) - ((a >> 16) & 0xFF)) * k);
		int g = Math.round(((a >> 8) & 0xFF) + (((b >> 8) & 0xFF) - ((a >> 8) & 0xFF)) * k);
		int bl = Math.round((a & 0xFF) + ((b & 0xFF) - (a & 0xFF)) * k);
		return 0xFF000000 | (r << 16) | (g << 8) | bl;
	}

	/** Kartın görünümü: kullanıcı renk seçtiyse o renkler, yoksa türünün renkleri. */
	private Look look(YoldaDeck.Card c) {
		Look lk = baseLook(c);
		int[] cc = customColors(c.key());
		if ((cc == null) && (getContext() != null) && YoldaMetal.on(getContext())) { // bütün kartlar aynı metalden
			YoldaMetal.Tone m = YoldaMetal.tone(getContext());
			return new Look(mix(m.lo(), m.m(), 0.45f), mix(m.lo(), m.deep(), 0.35f), lk.icon(), lk.tint(), lk.tag(), lk.sub());
		}
		if ((cc == null) && (deck != null) && (getContext() != null)) { // tema seçicideki "Kart renkleri": skala ya da tek renk
			java.util.List<YoldaDeck.Card> all = deck.cards();
			int n = 0, pos = 0;
			for (YoldaDeck.Card x : all) {
				if (YoldaDeck.ADD.equals(x.type())) continue;
				if (x == c) pos = n;
				n++;
			}
			cc = me.aap.fermata.ui.view.YoldaCardColors.colors(me.aap.fermata.ui.view.YoldaCardColors.mode(requireContext()), pos, n);
		}
		if (cc != null) lk = new Look(cc[0], cc[1], lk.icon(), lk.tint(), lk.tag(), lk.sub());
		// Canlı temalarda kart renkleri temanın renklerine doğru kayar: her tema destede gerçekten farklı görünür
		// (önceden yalnız arka plan ışıkları değişiyordu, kartlar hep aynı renkteydi). Kendi seçtiğin renk korunur.
		if ((t != null) && (t.cards == YoldaStyle.CARDS_VIVID) && (cc == null)) {
			lk = new Look(mix(lk.c1, t.blobs[0], 0.42f), mix(lk.c2, t.blobs[1], 0.5f), lk.icon(), lk.tint(), lk.tag(),
					lk.sub());
		}
		// Yumuşak tema: kartın renkleri yarı doygun ve biraz koyu
		if ((t != null) && (t.cards == YoldaStyle.CARDS_SOFT)) {
			lk = new Look(YoldaStyle.calm(lk.c1, 0.5f, 0.62f), YoldaStyle.calm(lk.c2, 0.5f, 0.55f), lk.icon(), lk.tint(),
					lk.tag(), lk.sub());
		}
		return lk;
	}

	private boolean noble() {
		return (t != null) && (t.cards == YoldaStyle.CARDS_NOBLE);
	}

	// ---- kart renkleri (kullanıcı seçer) ----

	/** Hazır renk geçişleri: ad, üst renk, alt renk. */
	private static final Object[][] PALETTE = {
			{"Kırmızı", 0xFFFF4D4D, 0xFF9F0019}, {"Mercan", 0xFFFF7A59, 0xFFC2410C}, {"Turuncu", 0xFFFBBF24, 0xFFC2410C},
			{"Altın", 0xFFFDE68A, 0xFFB45309}, {"Yeşil", 0xFF34D399, 0xFF047857}, {"Nane", 0xFF5EEAD4, 0xFF0F766E},
			{"Turkuaz", 0xFF22D3EE, 0xFF0E7490}, {"Mavi", 0xFF3B82F6, 0xFF1E3A8A}, {"Gece", 0xFF6366F1, 0xFF1E1B4B},
			{"Mor", 0xFFA78BFA, 0xFF5B21B6}, {"Pembe", 0xFFFF5F9E, 0xFF6D28D9}, {"Gül", 0xFFF472B6, 0xFF9D174D},
			{"Gri", 0xFF94A3B8, 0xFF334155}, {"Grafit", 0xFF64748B, 0xFF0F172A}, {"Gün batımı", 0xFFFB923C, 0xFF7C3AED},
			{"Okyanus", 0xFF38BDF8, 0xFF4338CA}};

	@Nullable
	private int[] customColors(String key) {
		if (getContext() == null) return null;
		String s = prefs(requireContext()).getString("card_color_" + key, null);
		if (s == null) return null;
		try {
			String[] p = s.split(",");
			return new int[]{(int) Long.parseLong(p[0], 16), (int) Long.parseLong(p[1], 16)};
		} catch (Exception ex) {
			return null;
		}
	}

	private void setCustomColors(String key, @Nullable int[] c) {
		SharedPreferences.Editor e = prefs(requireContext()).edit();
		if (c == null) e.remove("card_color_" + key);
		else e.putString("card_color_" + key, Integer.toHexString(c[0]) + "," + Integer.toHexString(c[1]));
		e.apply();
	}

	/** Renk seçici: hazır geçişler ve "Varsayılan". */
	private void pickColor(YoldaDeck.Card c, int pos) {
		Context ctx = requireContext();
		FrameLayout panel = openOverlay(ctx, "Kart rengi: " + c.title());
		LinearLayout box = (LinearLayout) panel.getChildAt(0);
		ScrollView sv = new ScrollView(ctx);
		LinearLayout grid = new LinearLayout(ctx);
		grid.setOrientation(LinearLayout.VERTICAL);
		grid.setPadding(0, dp(8), 0, dp(8));
		sv.addView(grid);
		box.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1f));
		int cols = Math.max(3, Math.min(6, (Math.min(root.getWidth() - dp(32), dp(560)) - dp(36)) / dp(84)));
		LinearLayout row = null;
		int[] cur = customColors(c.key());
		for (int i = 0; i < PALETTE.length; i++) {
			if (i % cols == 0) {
				row = hrow(ctx);
				row.setPadding(0, 0, 0, dp(14));
				grid.addView(row, new LinearLayout.LayoutParams(-1, -2));
			}
			Object[] p = PALETTE[i];
			int a = (int) p[1], b = (int) p[2];
			LinearLayout cell = new LinearLayout(ctx);
			cell.setOrientation(LinearLayout.VERTICAL);
			cell.setGravity(Gravity.CENTER_HORIZONTAL);
			View sw = new View(ctx);
			GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{a, b});
			g.setShape(GradientDrawable.OVAL);
			boolean on = (cur != null) && (cur[0] == a) && (cur[1] == b);
			g.setStroke(dp(on ? 4 : 1), on ? 0xFFFFFFFF : 0x66FFFFFF);
			sw.setBackground(g);
			sw.setContentDescription((String) p[0]);
			sw.setClickable(true);
			sw.setOnClickListener(v -> {
				setCustomColors(c.key(), new int[]{a, b});
				closeOverlay();
				afterChange(pos);
			});
			pressEffect(sw);
			cell.addView(sw, new LinearLayout.LayoutParams(dp(60), dp(60)));
			TextView n = text(ctx, (String) p[0], 12, false, t.muted);
			n.setPadding(0, dp(4), 0, 0);
			cell.addView(n);
			row.addView(cell, new LinearLayout.LayoutParams(0, -2, 1f));
		}
		if (row != null) for (int i = PALETTE.length % cols; (i > 0) && (i < cols); i++)
			row.addView(new View(ctx), new LinearLayout.LayoutParams(0, 1, 1f));
		LinearLayout btns = hrow(ctx);
		btns.setGravity(Gravity.END);
		btns.addView(chipBtn(ctx, "Varsayılan renk", v -> {
			setCustomColors(c.key(), null);
			closeOverlay();
			afterChange(pos);
		}), chipLp());
		box.addView(btns, new LinearLayout.LayoutParams(-1, -2));
	}

	private Look baseLook(YoldaDeck.Card c) {
		return switch (c.type()) {
			case YoldaDeck.YOUTUBE -> new Look(0xFFFF4D4D, 0xFF9F0019, R.drawable.yi_brand_youtube, false, "VİDEO",
					"Videolar, canlı yayınlar ve kanallar — reklamsız");
			case YoldaDeck.MUSIC -> new Look(0xFFFF5F9E, 0xFF6D28D9, R.drawable.yi_music, true, "MÜZİK",
					"YouTube Music şarkıları, reklamsız");
			case YoldaDeck.TV -> new Look(0xFF3B82F6, 0xFF1E3A8A, R.drawable.yi_tv, true, "CANLI YAYIN",
					tvChannels.isEmpty() ? "Ulusal, haber, spor kanalları" : tvChannels.size() + " kanal · HD");
			case YoldaDeck.RADIO -> new Look(0xFFFBBF24, 0xFFC2410C, R.drawable.yi_live, true, "RADYO",
					"Türkiye'nin radyoları ve dünyadan istasyonlar");
			case YoldaDeck.RESUME -> new Look(0xFFFB923C, 0xFFBE123C, R.drawable.yi_history, true, "DEVAM ET",
					resumeText());
			case YoldaDeck.FAVS -> new Look(0xFFFACC15, 0xFFB45309, R.drawable.yi_star, true, "FAVORİLER",
					favSubtitle());
			case YoldaDeck.WEATHER -> new Look(0xFF38BDF8, 0xFF1E40AF, R.drawable.yi_weather, true,
					((weather != null) && !weather.place().isEmpty()) ? weather.place().toUpperCase(new java.util.Locale("tr")) : "HAVA DURUMU",
					(weather == null) ? "Hava durumu alınıyor…"
							: !YoldaWeather.driveAlert(weather).isEmpty() ? ("⚠ " + YoldaWeather.driveAlert(weather) + " · " + weather.place())
							: weather.place() + " · " + YoldaWeather.text(weather.code()) + " · "
							+ (YoldaWeather.changeHint(weather).isEmpty() ? ("rüzgâr " + weather.wind() + " km/s")
							: YoldaWeather.changeHint(weather)));
			case YoldaDeck.PHARMACY -> new Look(0xFFF87171, 0xFFB91C1C, R.drawable.yi_pharmacy, true, "NÖBETÇİ ECZANE",
					pharmacySubtitle());
			case YoldaDeck.RADAR -> new Look(0xFFFB923C, 0xFFC2410C, R.drawable.yi_radar, true, "RADAR · PARK · YOLCULUK",
					radarSubtitle());
			case YoldaDeck.TRAFFIC -> new Look(0xFFFCD34D, 0xFFB45309, R.drawable.yi_traffic, true, "TRAFİK", trafficLine());
			case YoldaDeck.SPORTS -> new Look(0xFF6EE7B7, 0xFF065F46, R.drawable.yi_star, true, "SPOR · SÜPER LİG", sportsLine());
			case YoldaDeck.QUAKE -> new Look(0xFFFDBA74, 0xFF9A3412, R.drawable.yi_quake, true, "SON DEPREMLER · 300 KM", quakeLine());
			case YoldaDeck.GAME -> new Look(0xFF7CC7F2, 0xFF1E3A8A, R.drawable.yi_game, true, "OYUN", "Yarış ya da sakin sürüş · Tokyo, orman, sahil, kar");
			case YoldaDeck.MEDIA -> new Look(0xFFF9A8D4, 0xFF9D174D, R.drawable.yi_movie, true, "MEDYA", mediaLine());
			case YoldaDeck.PODCAST -> new Look(0xFFC4B5FD, 0xFF5B21B6, R.drawable.yi_mic, true, "PODCAST", podcastLine());
			case YoldaDeck.CALENDAR -> new Look(0xFF93C5FD, 0xFF1D4ED8, R.drawable.yi_list, true, "TAKVİM", calendarLine());
			case YoldaDeck.CARCARE -> new Look(0xFFFCA5A5, 0xFF991B1B, R.drawable.yi_settings, true, "ARAÇ BAKIMI", carCareLine());
			case YoldaDeck.QUICKMSG -> new Look(0xFF86EFAC, 0xFF166534, R.drawable.yi_chat, true, "HIZLI MESAJ", quickMsgLine());
			case YoldaDeck.NOTES -> new Look(0xFFFDE68A, 0xFFB45309, R.drawable.yi_edit, true, "NOTLAR · HATIRLATMA", notesLine());
			case YoldaDeck.CHARGER -> new Look(0xFF2DD4BF, 0xFF0D9488, R.drawable.yi_ev, true, "ŞARJ İSTASYONLARI", chargerLine());
			case YoldaDeck.STATUS -> new Look(0xFF93C5FD, 0xFF1E3A8A, R.drawable.yi_phone, true, "TELEFON DURUMU",
					StatusFragment.line(requireContext()));
			case YoldaDeck.FX -> new Look(0xFF4ADE80, 0xFF166534, R.drawable.yi_currency, true, "DÖVİZ · ALTIN", infoLine(YoldaDeck.FX));
			case YoldaDeck.PRAYER -> new Look(0xFF5EEAD4, 0xFF115E59, R.drawable.yi_history, true, "NAMAZ VAKİTLERİ",
					infoLine(YoldaDeck.PRAYER));
			case YoldaDeck.NEWS -> new Look(0xFFF87171, 0xFF7F1D1D, R.drawable.yi_news, true, "SON DAKİKA", infoLine(YoldaDeck.NEWS));
			case YoldaDeck.EQ -> new Look(0xFFC084FC, 0xFF6B21A8, R.drawable.equalizer, true, "SES",
					"Ses ayarı: " + me.aap.fermata.media.engine.YoldaEq.current(requireContext()) + " · sesle: “rock ekolayzer”");
			case YoldaDeck.FUEL -> new Look(0xFFFBBF24, 0xFFB45309, R.drawable.yi_fuel, true, "AKARYAKIT", fuelLine());
			case YoldaDeck.PARK -> new Look(0xFF34D399, 0xFF047857, R.drawable.yi_parking, true, "PARK YERİ", parkLine());
			case YoldaDeck.TRIPS -> new Look(0xFF818CF8, 0xFF3730A3, R.drawable.yi_nav, true, "SÜRÜŞ GEÇMİŞİ",
					TripFragment.monthLine(requireContext()));
			case YoldaDeck.NAV -> new Look(0xFF2DD4BF, 0xFF0F766E, R.drawable.yi_nav, true, "NAVİGASYON",
					"Yol tarifi, ev, iş ve son gidilen yerler");
			case YoldaDeck.CALLS -> new Look(0xFF4ADE80, 0xFF15803D, R.drawable.yi_call, true, "ARAMA", // ahize: "Telefon" kartından ayrı
					YoldaCalls.favorites(requireContext()).isEmpty() ? "Sık aradıklarını ekle · sesle: “Annemi ara”"
							: (YoldaCalls.lastCallLine(requireContext()) != null) ? YoldaCalls.lastCallLine(requireContext())
							: "Dokun, ara · basılı tut: kaldır · sesle: “Annemi ara”");
			case YoldaDeck.PHONE -> new Look(0xFF34D399, 0xFF047857, R.drawable.yi_grid, true, "TELEFON", // uygulamalar
					"Telefondaki uygulamaları araçta kullan");
			case YoldaDeck.MIRROR -> new Look(0xFF818CF8, 0xFF3730A3, R.drawable.yi_tv, true, "EKRAN YANSITMA",
					"Telefonun ekranını araca olduğu gibi yansıt");
			case YoldaDeck.WEB -> new Look(0xFF60A5FA, 0xFF1D4ED8, R.drawable.yi_globe, true, "TARAYICI",
					"İnternette gez, reklamsız");
			case YoldaDeck.SETTINGS -> new Look(0xFF94A3B8, 0xFF334155, R.drawable.yi_settings, true, "AYARLAR",
					"Tema, Merhaba Yolda, reklam engelleyici ve dahası");
			case YoldaDeck.ADD -> new Look(0xFFA78BFA, 0xFF5B21B6, R.drawable.yi_add, true, "EKLE",
					"TV, radyo, YouTube kanalı ya da web sayfası kartı ekle" + ((removedCount() > 0)
							? (" · kaldırılan " + removedCount() + " kart da burada") : ""));
			case YoldaDeck.TV_CHANNEL -> new Look(0xFF2563EB, 0xFF172554, R.drawable.yi_tv, true, "TV KANALI",
					"Dokun, hemen açılsın");
			case YoldaDeck.RADIO_CHANNEL, YoldaDeck.RADIO_STREAM -> new Look(0xFFF59E0B, 0xFF9A3412, R.drawable.yi_live,
					true, "RADYO", "Dokun, hemen çalsın");
			case YoldaDeck.YT_CHANNEL -> new Look(0xFFEF4444, 0xFF7F1D1D, R.drawable.yi_brand_youtube, false,
					"YOUTUBE", "Videoları göster");
			default -> new Look(0xFF38BDF8, 0xFF0C4A6E, R.drawable.yi_globe, true, "WEB", c.data());
		};
	}

	@SuppressLint("ClickableViewAccessibility")
	/**
	 * Kart yazılarının ek ölçeği: araçta kart üstündeki veriler sıkışıyordu (araç yazı ölçeği 1,1); kart kurulurken
	 * yazılar biraz küçülür, sol sütun ve başlık aynı kalır.
	 */
	private static float cardTextScale = 1f;

	private View card(Context ctx, YoldaDeck.Card c, int pos) {
		cardTextScale = (lowFx && !wideCard()) ? 0.88f : 1f;
		cardTone = toneOf(look(c));
		try {
			return buildCard(ctx, c, pos);
		} finally {
			cardTextScale = 1f;
			cardTone = 0;
		}
	}

	/** Kurulan kartın canlı sahnesi (gökyüzü, yol ve metal plakta null: onların kendi büyük resmi var). */
	@Nullable
	private YoldaScene cardScene;

	private boolean isCar() {
		try {
			return getActivityDelegate().isCarActivity();
		} catch (Throwable ex) {
			return false;
		}
	}

	/** Gövdeyi sahnenin soluna sığdırır; sığmayan (çok sütunlu) gövdede sahne arkada kısık kalır. */
	private int sceneBody(YoldaDeck.Card c, Spec sp, TextView sub, Fit fz, Context ctx) {
		YoldaScene s = cardScene;
		if (s == null) return -1;
		s.between(sp.hero ? 0 : dp(fz.pad() + fz.chip() - 4), sp.acts.isEmpty() ? 0 : (primaryH(ctx, fz) + dp(fz.pad() + 6)));
		if (!wideCard()) {
			s.live(ctx, null, 0); // dar kartta çizim yazının arkasında: veri orada okunmaz
			boolean flat = cardW > cardH * 1.35f;
			// kısa açıklama çizimin solunda durur; uzunu üç satıra ancak kart yeterince boyluysa sığar
			if ((sp.body == null) && flat && (sub.length() <= ((cardH >= dp(215)) ? 74 : 46))) {
				s.power(0.9f);
				sub.setMaxLines(3);
				sub.setLayoutParams(new LinearLayout.LayoutParams(sceneTextW(fz), -2));
				shrinkSub(sub, sceneTextW(fz), cardH - dp(2 * fz.pad() + fz.chip() + 8 + 16) - (sp.acts.isEmpty() ? 0 : (primaryH(ctx, fz) + dp(10))));
			} else if (flat || !sceneUnder(sp.body, !sp.acts.isEmpty(), sub, fz, ctx)) s.power(0.12f); // satırlar ve kutular bütün eni kullanır: çizim yazıların arkasında karışıklık yapıyordu
			return -1;
		}
		s.power(1f);
		if (sp.hero) { // müzik: yazı solda, düğmeler altta
			s.between(0, dp(fz.pad() + 84));
			return -1;
		}
		if ((sp.body != null) && (sp.body != sideBody)) { // satırlar, ızgara, uzun başlık bütün eni kullanır: sahne başlıkta
			s.head(dp(fz.pad() + fz.chip() + 14), dp(fz.pad() + ((cardAdd != null) && (cardEdit != null) ? 112 : 58)));
			return -1;
		}
		if (sp.body == null) sceneSub(sub, fz);
		return sceneTextW(fz);
	}

	/** Kareye yakın kart: yazının altıyla düğmelerin üstü arasında yer varsa çizim oraya oturur; yoksa false. */
	private boolean sceneUnder(@Nullable View body, boolean buttons, TextView sub, Fit fz, Context ctx) {
		View text = (body != null) ? body : sub;
		cardScene.under(0);
		if (text.getVisibility() != View.VISIBLE) return false;
		if (body == null) sub.setTextColor(0xFFFFFFFF); // çizim arkada değil: soluk yazıya gerek yok
		text.measure(View.MeasureSpec.makeMeasureSpec(Math.max(1, cardW - dp(2 * fz.pad())), View.MeasureSpec.EXACTLY), View.MeasureSpec.UNSPECIFIED);
		int top = dp(fz.pad() + fz.chip() + 8 + (noble() ? 9 : 0) + ((body != null) ? 12 : 0)) + text.getMeasuredHeight() + dp(6);
		int foot = !buttons ? dp(fz.pad()) : (primaryH(ctx, fz) + dp(fz.pad() + 14));
		if (cardH - top - foot < dp(72)) return false;
		cardScene.between(0, foot).under(top).power(.9f);
		bodyOnTop = true;
		return true;
	}

	/** Gövdenin altında sahne var: gövde ortalanmaz, başlığın altında durur. */
	private boolean bodyOnTop;

	/** Kısa yazılı, bir ya da iki kısa düğmeli geniş kart: düğme bütün eni kaplamaz, sahne büyür. */
	private boolean tallScene(Spec sp) {
		if ((cardScene == null) || !wideCard() || sp.hero || ((sp.body != null) && (sp.body != sideBody))) return false;
		int named = 0, chars = 0;
		for (Act a : sp.acts) if (a.label() != null) {
			named++;
			chars += a.label().length();
		}
		return (named == 1) || ((named == 2) && (sp.acts.size() == 2) && (chars <= 19)); // iki kısa düğme de yazının altına sığar
	}

	/** Sahnenin solunda yazıya kalan genişlik (px). */
	private int sceneTextW(Fit fz) {
		return Math.round(cardW * (1 - YoldaScene.SIDE)) - dp(fz.pad() + 6);
	}

	/** Açıklama başlıkla düğmelerin arasına sığana dek küçülür: büyük yazı üç satıra çıkıp düğmeleri kartın dışına itiyordu. */
	private static void shrinkSub(TextView sub, int width, int height) {
		float dens = sub.getResources().getDisplayMetrics().scaledDensity;
		for (int i = 0; (i < 12) && (sub.getTextSize() > 14 * dens); i++) {
			android.text.StaticLayout l = android.text.StaticLayout.Builder.obtain(sub.getText(), 0, sub.length(), sub.getPaint(), Math.max(1, width))
					.setLineSpacing(sub.getLineSpacingExtra(), sub.getLineSpacingMultiplier()).setIncludePad(sub.getIncludeFontPadding()).build();
			if ((l.getHeight() + sub.getPaddingTop() + sub.getPaddingBottom() <= height) && (l.getLineCount() <= 3)) return;
			sub.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, sub.getTextSize() - dens);
		}
	}

	/** Açıklama sahnenin solunda durur, gerekirse bir satır daha alır. */
	private void sceneSub(TextView sub, Fit fz) {
		sub.setTextSize(21 * YoldaStyle.textScale(sub.getContext()));
		sub.setMaxLines(4);
		sub.setLayoutParams(new LinearLayout.LayoutParams(sceneTextW(fz), -2));
	}

	/** Son kurulan kısa yazılı gövde: yanına sahne sığar. */
	@Nullable
	private View sideBody;

	private View buildCard(Context ctx, YoldaDeck.Card c, int pos) {
		Look lk = look(c);
		boolean noble = noble();
		// Asil: kart koyu cam, renk yalnız vurguda (simge, ince çizgi, kenar, etiket, Aç düğmesi)
		int accent = noble ? YoldaStyle.nobleAccent(lk.c1) : 0xFFFFFFFF;
		FrameLayout f = new FrameLayout(ctx);
		List<View> fade = new ArrayList<>(); // ortadan uzaklaştıkça solan yazılar (yan kartta kesik yazı görünmesin)
		f.setTag(R.id.yolda_peek_fade, fade);
		applyCardBackground(lk, noble, accent, f);
		// müzik, hava ve yolun kendi büyük resmi var
		boolean own = (YoldaDeck.WEATHER.equals(c.type()) && (weather != null)) || (YoldaMetal.on(ctx) && YoldaDeck.MUSIC.equals(c.type()));
		cardScene = own ? null : YoldaScene.on(f, c.type(), lk.c1, lk.c2, YoldaGlass.liquid(ctx) ? YoldaGlass.CARD_RADIUS : 26, false, isCar());
		// gövdesinde aynı bilgi çizili olan kartlar (haftanın sütunları, bantlar) süs çiziminde kalır
		if ((cardScene != null) && !editing && !YoldaDeck.TRIPS.equals(c.type()) && !YoldaDeck.EQ.equals(c.type())) cardScene.live(ctx, liveOf(ctx, c.type()), lk.c1);
		if (cardScene != null) cardScene.power(editing ? 0.35f : fit().row() ? 0.45f : 0.6f); // şablon yer ayırınca açılır
		f.setElevation(lowFx ? 0 : dp(10));
		f.setClickable(true);
		f.setContentDescription(c.title());
		f.setOnClickListener(v -> {
			if (editing) return;
			if (centerPosition() != pos) { // yandaki karta dokununca önce ortaya gelir
				glideTo(pos);
				return;
			}
			open(c);
		});
		f.setOnLongClickListener(v -> {
			if (editing) startDrag(v); // düzenlerken: basılı tut ve sürükle
			else setEditing(true);
			return true;
		});
		addCardEditButton(ctx, c, f);
		addCardRemoveButton(ctx, c, pos, f);

		Fit fz = fit();
		LinearLayout v = new LinearLayout(ctx);
		v.setOrientation(LinearLayout.VERTICAL);
		int p = dp(fz.pad());
		v.setPadding(p, p, p, p);
		if (fz.row()) v.setPadding(dp(18), p, dp(18), p);
		if (editing && c.isRemovable()) // sağ üstteki ✕ başlığın / düğmelerin üstüne binmesin
			v.setPadding(v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingRight() + dp(fz.row() ? 54 : 44), v.getPaddingBottom());
		watchOverflow(v, c.type());
		f.addView(v, new FrameLayout.LayoutParams(-1, -1));

		// Üst satır: simge, etiket + ad, "Aç"
		LinearLayout head = new LinearLayout(ctx);
		head.setOrientation(LinearLayout.HORIZONTAL);
		head.setGravity(Gravity.CENTER_VERTICAL);
		FrameLayout chip = new FrameLayout(ctx);
		GradientDrawable cb = new GradientDrawable();
		cb.setCornerRadius(dp(16));
		cb.setColor(noble ? YoldaStyle.alpha(accent, 0.16f) : (lk.tint ? YoldaStyle.alpha(lk.c1, 0.16f) : 0xF2FFFFFF));
		if (!noble && lk.tint) cb.setStroke(Math.max(1, dp(1)), YoldaStyle.alpha(lk.c1, 0.32f)); // v3: kartın renginde kutu
		YoldaGlass.paintSoft(chip, cb);
		ImageView ic = new ImageView(ctx);
		ic.setImageResource(lk.icon);
		if (lk.tint) ic.setImageTintList(ColorStateList.valueOf(noble ? accent
				: YoldaKokpitPalette.blend(lk.c1 | 0xFF000000, 0xFFFFFFFF, 0.25f))); // v3: simge kartın renginde
		// Simge kutusu etiket + başlık bloğuyla aynı yükseklikte ve dikeyde onunla ortalı (tek satırlı alçak kartta
		// olağan boy); simge kutuyu daha çok doldurur (renkli simge %72, marka logosu %66)
		int chipDp = fz.row() ? fz.chip() : (fz.chip() + 8);
		// dar telefon (dikey, <380 dp): simge kutusu küçülür, ad iki satıra inebilir ("Kaldı…" diye kesiliyordu)
		boolean narrowCard = !v5() && (YoldaStyle.widthDp(ctx) < 380);
		if (narrowCard) chipDp = Math.min(chipDp, 48);
		int icn = Math.round(chipDp * (lk.tint ? 0.72f : 0.66f));
		chip.addView(ic, new FrameLayout.LayoutParams(dp(icn), dp(icn), Gravity.CENTER));
		artChip(ctx, c, chip, ic, chipDp);
		head.addView(chip, new LinearLayout.LayoutParams(dp(chipDp), dp(chipDp)));
		LinearLayout names = new LinearLayout(ctx);
		names.setOrientation(LinearLayout.VERTICAL);
		names.setPadding(dp(14), 0, dp(8), 0);
		// çok dar telefonda (<360 dp) simge kutusu ile › arasında ad "Kaldığın …" diye kesiliyordu: süs olan kutu
		// gizlenir, yer ada kalır (kartın rengi türünü zaten gösterir)
		if (!fz.row() && (YoldaStyle.widthDp(ctx) < 360)) {
			chip.setVisibility(View.GONE);
			names.setPadding(0, 0, dp(8), 0);
		}
		LinearLayout tagRow = new LinearLayout(ctx);
		tagRow.setOrientation(LinearLayout.HORIZONTAL);
		tagRow.setGravity(Gravity.CENTER_VERTICAL);
		if (YoldaDeck.TV.equals(c.type()) || YoldaDeck.TV_CHANNEL.equals(c.type())) {
			View dot = new View(ctx);
			GradientDrawable dd = new GradientDrawable();
			dd.setShape(GradientDrawable.OVAL);
			dd.setColor(0xFFFF4D4D);
			dot.setBackground(dd);
			LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(8), dp(8));
			dlp.rightMargin = dp(6);
			tagRow.addView(dot, dlp);
		}
		boolean homeCard = c.key().equals(prefs(ctx).getString("home_card", null));
		TextView tag = text(ctx, (homeCard ? "⌂ ANA KART · " : "") + tagText(lk.tag, c.title()), lowFx ? 14 : 12, true, noble ? accent : 0xB8FFFFFF);
		if (tag.getText().length() == 0) tagRow.setVisibility(View.GONE); // etiket adın aynısıysa yalnız ad
		tag.setLetterSpacing(narrowCard ? 0.08f : 0.14f);
		tag.setSingleLine(true); // "DEVAM / ET" diye ikiye bölünmesin
		tag.setEllipsize(TextUtils.TruncateAt.END);
		fitSegments(tag); // "RADAR · P…", "SIRADAKİ İMSAK 05…" diye yarım kalmasın
		tagRow.addView(tag);
		names.addView(tagRow);
		TextView title = text(ctx, c.title(), fz.title(), true, 0xFFFFFFFF);
		// tek satır: başlık satırının boyu sabit, iki satırlık ad satırdan taşıyor ve taşma payı durmadan büyüyüp
		// bütün kartları tek satıra indiriyordu. Dar kartta ad 14 sp'ye dek küçülür
		title.setMaxLines(1);
		title.setEllipsize(TextUtils.TruncateAt.END);
		// en küçük 12 sp: araçtaki dar kartta 16 sp ile "Naviga…" diye kalıyordu (sığan kartta boy değişmez)
		androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(title, 12,
				Math.max(narrowCard ? 14 : 16, Math.round((narrowCard ? Math.min(22, fz.title()) : fz.title()) * cardTextScale)), 1, android.util.TypedValue.COMPLEX_UNIT_SP);
		shortResume(title, c, "Son çalan"); // üst etiketi zaten "DEVAM ET"
		names.addView(title, new LinearLayout.LayoutParams(-1, -2));
		LinearLayout.LayoutParams namesLp = new LinearLayout.LayoutParams(0, -2, 1f);
		// büyük yazıda ad sağdaki › düğmesine değiyordu ("Şarj istasyonları"); yalnız orada boşluk: küçük kartta
		// (araçta arama şeridi açıkken) ilk sözcük bile sığmıyordu ("Kaldığın…")
		if (ctx.getResources().getConfiguration().fontScale > 1.1f) namesLp.rightMargin = dp(8);
		head.addView(names, namesLp);
		fade.add(names);
		v.addView(head);
		if (noble) { // başlığın altında ince vurgu çizgisi: ad bloğunun dışında (simge başlıkla hizalı kalsın)
			View line = new View(ctx);
			GradientDrawable ld = new GradientDrawable();
			ld.setCornerRadius(dp(2));
			ld.setColor(accent);
			line.setBackground(ld);
			LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(dp(40), dp(3));
			llp.topMargin = dp(6);
			llp.leftMargin = dp(chipDp + 14); // başlığın altına
			v.addView(line, llp);
		}

		TextView sub = text(ctx, lk.sub, lowFx ? 17 : 15, lowFx, YoldaMetal.on(ctx) ? YoldaStyle.alpha(YoldaMetal.tone(ctx).hi(), 0.74f)
				: noble ? 0xFFA3A8B5 : (lowFx ? 0xF2FFFFFF : 0xD9FFFFFF));
		sub.setMaxLines(Math.max(bigCard() ? 3 : 1, fz.subLines()));
		sub.setEllipsize(TextUtils.TruncateAt.END);
		if (bigCard() && !fz.row()) sub.setTextSize(24 * YoldaStyle.textScale(ctx)); // geniş kart: ortası boş kalmasın
		sub.setPadding(0, dp(10), 0, 0);
		if (fz.subLines() == 0) sub.setVisibility(View.GONE); // çok alçak kartta alt yazı yerine içerik
		v.addView(sub);
		if ((cardScene != null) && wideCard() && !fz.row() && !editing) { // şablonu olmayan kart (Sürüş, Ekle, kanal)
			sceneSub(sub, fz);
			if (YoldaDeck.ADD.equals(c.type())) { // altında düğme yok: yazı öbür kartlardaki gibi ortada (altındaki boş alanı alır)
				((LinearLayout.LayoutParams) sub.getLayoutParams()).height = 0;
				((LinearLayout.LayoutParams) sub.getLayoutParams()).weight = 100f;
				sub.setPadding(0, 0, 0, 0);
				sub.setGravity(Gravity.CENTER_VERTICAL);
			}
			cardScene.power(1f).between(dp(fz.pad() + fz.chip() - 4), YoldaDeck.ADD.equals(c.type()) ? 0 : (primaryH(ctx, fz) + dp(fz.pad() + 6)));
		}
		fade.add(sub);
		if (YoldaDeck.RADAR.equals(c.type())) {
			// Satır sayısı sabit: yazı uzayıp kısalınca kart boyu değişmesin (değişince deste yeniden kurulup titriyordu)
			if (fz.subLines() > 0) sub.setLines(fz.subLines());
			radarSubView = new java.lang.ref.WeakReference<>(sub);
			if (!editing) head.addView(radarSwitch(ctx), switchLp()); // Açık / Kapalı: kartın içinde, başlığın sağında
		}
		if ((cardScene != null) && !wideCard() && !fz.row() && !editing && (cardW <= cardH * 1.35f) && (YoldaDeck.RADAR.equals(c.type()) || YoldaDeck.ADD.equals(c.type()))
				&& !sceneUnder(null, YoldaDeck.RADAR.equals(c.type()), sub, fz, ctx)) cardScene.power(.12f); // şablonsuz kartlar
		if (fz.row()) { // tek satır: düğme(ler) başlığın sağında, dikeyde ortada
			v.setGravity(Gravity.CENTER_VERTICAL);
			if (editing) {
				// Düzenleme düğmeleri adın yanına sığmıyordu (ad sıkışıp harf harf alt alta diziliyordu): yer varsa
				// adın altında ayrı satırda; çok alçak kartta yanında, ama etiket gizli ve ad tek satır
				int hdp = Math.round(cardH / getResources().getDisplayMetrics().density) - fitSlackDp;
				title.setSingleLine(true);
				tag.setSingleLine(true);
				tag.setEllipsize(TextUtils.TruncateAt.END);
				if (hdp >= 112) {
					LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(-1, -2);
					elp.topMargin = dp(8);
					v.addView(editBar(ctx, c, pos), elp);
				} else {
					tagRow.setVisibility(View.GONE);
					LinearLayout.LayoutParams nlp = (LinearLayout.LayoutParams) names.getLayoutParams();
					nlp.width = dp(110); // ad en az bu kadar yer tutar; düğmeler kalanı paylaşır
					nlp.weight = 0;
					names.setLayoutParams(nlp);
					head.addView(editBar(ctx, c, pos), new LinearLayout.LayoutParams(0, -2, 1f));
				}
				return f;
			}
			// Sürüş: alçak kartta simge düğmeleri başlığın sağında (anahtarın önünde); kartın tamamı açar, "Aç" yok
			if (YoldaDeck.RADAR.equals(c.type())) {
				LinearLayout acts = radarActions(ctx, fz);
				head.addView(acts, head.getChildCount() - 1, new LinearLayout.LayoutParams(-2, -2));
				if (cardScene != null) cardScene.live(ctx, null, lk.c1).power(0); // düğmeler çizimin üstüne biniyordu
				return f;
			}
			lowRow = true;
			View gv = glanceRow(ctx, c.type(), x -> open(c)); // alçak kartta da kartın değeri adın yanında
			lowRow = false;
			if (gv != null) {
				// adla yeri paylaşır: uzun değer (eczane adı) "Aç" düğmesini karttan dışarı itmesin
				LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(0, -2, 1f);
				ViewGroup.LayoutParams nlp = (head.getChildCount() > 1) ? head.getChildAt(1).getLayoutParams() : null;
				if ((nlp instanceof LinearLayout.LayoutParams nl) && (nl.weight > 0)) nl.weight = 1.4f; // ad kesilmesin, değer kısalsın
				glp.leftMargin = dp(8);
				head.addView(gv, glp);
			}
			// alçak kartta da tasarımın ana düğmesi (son kanal, karışık çal, devam et, en yakın istasyon)
			View rp = (gv != null) ? null // değer (fiyat, sıcaklık) varken yer ona: düğme değeri sıkıştırmasın
					: YoldaDeck.RESUME.equals(c.type()) ? resumePill(ctx) : primaryAction(ctx, c);
			if (rp != null) {
				if (rp instanceof TextView rt) rt.setMaxWidth(dp(220));
				LinearLayout.LayoutParams rpl = new LinearLayout.LayoutParams(-2, Math.max(dp(48), Math.min(dp(56), dp(fz.btn()))));
				rpl.leftMargin = dp(10);
				rpl.gravity = Gravity.CENTER_VERTICAL;
				head.addView(rp, rpl);
				fade.add(rp);
			}
			LinearLayout.LayoutParams opl = openLp(fz);
			head.addView(openButton(ctx, c, noble, accent, fz), opl);
			if (cardScene != null) { // › çizimin, sayı da çizimin üstüne biniyordu
				if ((gv != null) || (rp != null)) cardScene.live(ctx, null, lk.c1).power(0); // çizime yer yok
				else cardScene.end(dp(18) + opl.width + opl.leftMargin);
			}
			return f;
		}
		if (!editing) { // tasarım şablonu (Yığın 01–33): etiket, gövde, alt düğmeler; ＋ / ✎ başlıkta
			Spec sp = null;
			cardEdit = cardAdd = null;
			try {
				sp = spec(ctx, c);
			} catch (Throwable ex) { // şablon kartı bozmasın: eski düzen, nedeni tanı günlüğüne
				Log.e(ex, "Kart şablonu kurulamadı: ", c.type());
				YoldaLog.add("Kart şablonu kurulamadı (" + c.type() + "): " + ex);
			} finally {
				specFooter = false;
			}
			if (sp != null) {
				buildSpec(ctx, c, sp, v, head, tag, tagRow, sub, fz, noble, accent, fade, homeCard, lk);
				return f;
			}
			cardEdit = cardAdd = null;
		}
		// Kartın ortası boş kalmasın: tek bakış değeri (14°, 31 dk, 69,31…) burada büyük; alttaki şeritte tekrar edilmez
		midSpace = null; // önceki kartın orta alanı kalmasın
		Glance hero = (editing || designed(c.type())) ? null : glance(ctx, c.type());
		addCardMiddle(ctx, c, fade, fz, v, sub, hero);

		if (editing) {
			v.addView(editBar(ctx, c, pos), new LinearLayout.LayoutParams(-1, -2));
			return f;
		}
		LinearLayout bottom = hrow(ctx);
		bottom.setGravity(Gravity.BOTTOM);
		cardEdit = cardAdd = null;
		heroShown = (hero != null); // şeritteki büyük değer ortada gösterildi: şeritte tekrar etme
		View content;
		try {
			content = content(ctx, c);
		} finally {
			heroShown = false;
		}
		if (lowFx && (content != null)) carSimplify(content); // araçta kısa şerit, kısa yazı
		if (content == null) content = glanceRow(ctx, c.type(), v2 -> open(c)); // şerit yoksa: kartın değeri büyük
		View primary = primaryAction(ctx, c);
		FrameLayout mid = midSpace;
		midSpace = null;
		if ((mid != null) && (content != null)) { // içerik kartın ortasında, dikeyde ortalı; altta ana düğme ve ›
			mid.addView(content, new FrameLayout.LayoutParams(-1, -2, YoldaDeck.RADAR.equals(c.type()) ? Gravity.BOTTOM : Gravity.CENTER_VERTICAL));
			// orta alan en az içeriğin boyu (kalan yer de onun): kısa kartta çipler kırpılıyordu
			LinearLayout.LayoutParams midLp = (LinearLayout.LayoutParams) mid.getLayoutParams();
			midLp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
			mid.setLayoutParams(midLp);
			fade.add(content);
			if (primary != null) bottom.addView(primary, new LinearLayout.LayoutParams(0, primaryH(ctx, fz), 1f));
			else headOnly = true; // ana düğme yok: › başlığın sağında, alt satır yok (kısa kartta içerik taşıyordu)
		} else if ((primary != null) && (content != null)) { // tasarım: içerik (logolar / kapaklar) ortada, altta ana düğme
			LinearLayout.LayoutParams ml = new LinearLayout.LayoutParams(-1, -2);
			ml.bottomMargin = dp(12);
			v.addView(content, v.indexOfChild(bottom) < 0 ? v.getChildCount() : v.indexOfChild(bottom), ml);
			fade.add(content);
			bottom.addView(primary, new LinearLayout.LayoutParams(0, primaryH(ctx, fz), 1f));
		} else if (primary != null) {
			bottom.addView(primary, new LinearLayout.LayoutParams(0, primaryH(ctx, fz), 1f));
		} else if (content != null) bottom.addView(content, new LinearLayout.LayoutParams(0, -2, 1f));
		else bottom.addView(new View(ctx), new LinearLayout.LayoutParams(0, 1, 1f));
		if ((primary != null) || (hero != null) || (designed(c.type()) && (content != null)))
			sub.setVisibility(View.GONE); // açıklama yerine canlı bilgi (tasarımı çizilen kartlarda içerik kendini anlatır)
		// ＋ ekle ve ✎ düzenle: başlık satırının sağında simge (altta kalınca asıl içeriğin yerini alıyordu)
		Runnable ad = cardAdd, ed = cardEdit;
		String adDesc = cardAddDesc, edDesc = cardEditDesc;
		cardEdit = cardAdd = null;
		if (ad != null) head.addView(roundButton(ctx, R.drawable.yi_add, adDesc, x -> ad.run()), headIconLp());
		if (ed != null) head.addView(roundButton(ctx, R.drawable.yi_edit, edDesc, x -> ed.run()), headIconLp());
		if (headOnly) { // ＋ ve › başlık satırının sağında
			headOnly = false;
			for (int i = 0; i < bottom.getChildCount(); ) {
				View ch = bottom.getChildAt(i);
				bottom.removeViewAt(i);
				head.addView(ch);
			}
			// ＋ / ✎ varken › yok (tasarım): ad sığsın; kartın tamamı zaten açar
			if ((ad == null) && (ed == null)) head.addView(openButton(ctx, c, noble, accent, fz), openLp(fz));
			return f;
		}
		bottom.addView(openButton(ctx, c, noble, accent, fz), openLp(fz));
		v.addView(bottom, new LinearLayout.LayoutParams(-1, -2));
		fade.add(bottom);
		return f;
	}

	/** Kartın zemini: koyu cam, kartın renginde köşe ışıltısı, parlaklık ve ince kenar; yuvarlak köşeli kırpma. */
	private void applyCardBackground(Look lk, boolean noble, int accent, FrameLayout f) {
		if (YoldaGlass.liquid(f.getContext())) { // Liquid: kartın rengi camdan süzülür, kenarı ışık alır
			f.setBackground(YoldaGlass.card(f.getContext(), t.base, lk.c1, lk.c2, noble));
			cardOutline(f, YoldaGlass.CARD_RADIUS);
			return;
		}
		GradientDrawable bg = noble
				? new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{0xFF1B1E28, 0xFF13151C})
				: new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{
				(mix(lk.c2, 0xFF17111C, 0.80f) & 0x00FFFFFF) | 0xEB000000, (mix(lk.c2, 0xFF120D16, 0.88f) & 0x00FFFFFF) | 0xF0000000});
		bg.setCornerRadius(dp(26)); // v3: koyu cam, kartın rengi yalnız köşe ışıltısında
		GradientDrawable sheen = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
				noble ? new int[]{0x0FFFFFFF, 0x00FFFFFF, 0x00FFFFFF} : new int[]{0x14FFFFFF, 0x05FFFFFF, 0x00FFFFFF});
		sheen.setCornerRadius(dp(26));
		GradientDrawable glowC = new GradientDrawable(); // sol üst köşede kartın renginde ışıltı
		glowC.setGradientType(GradientDrawable.RADIAL_GRADIENT);
		glowC.setGradientCenter(0f, 0f);
		glowC.setGradientRadius(dp(300));
		glowC.setColors(new int[]{noble ? 0x00000000 : YoldaStyle.alpha(lk.c1, 0.30f), 0x00000000});
		glowC.setCornerRadius(dp(26));
		GradientDrawable rim = new GradientDrawable();
		rim.setCornerRadius(dp(26));
		rim.setStroke(Math.max(1, dp(1)), noble ? YoldaStyle.alpha(accent, 0.30f) : 0x1FFFFFFF);
		f.setBackground(new android.graphics.drawable.LayerDrawable(new android.graphics.drawable.Drawable[]{bg, glowC, sheen, rim}));
		cardOutline(f, 26);
	}

	private void cardOutline(FrameLayout f, int radiusDp) {
		f.setClipToOutline(true);
		f.setOutlineProvider(new android.view.ViewOutlineProvider() {
			@Override
			public void getOutline(View v, android.graphics.Outline o) {
				o.setRoundRect(0, 0, v.getWidth(), v.getHeight(), dp(radiusDp));
			}
		});
	}

	/** Düzenle kipinde kartın içeriğini düzenleme düğmesi (✎): ✕'in altında, ✕ yoksa köşede. */
	private void addCardEditButton(Context ctx, YoldaDeck.Card c, FrameLayout f) {
		if (editing && !YoldaDeck.ADD.equals(c.type())) { // ✎ içeriği düzenle: ✕'in altında (✕ yoksa köşede)
			cardEdit = cardAdd = null;
			try {
				content(ctx, c); // yalnız kartın eylemlerini öğrenmek için
			} catch (Throwable ex) { // ✎ sessizce kaybolmasın: nedeni tanı günlüğüne
				Log.e(ex, "Kart içeriği (düzenleme) kurulamadı: ", c.type());
				YoldaLog.add("Kart düzenleme içeriği kurulamadı (" + c.type() + "): " + ex);
			}
			Runnable ed = cardEdit;
			cardEdit = cardAdd = null;
			if (ed != null) {
				ImageView eb = roundButton(ctx, R.drawable.yi_edit, cardEditDesc, x -> ed.run());
				GradientDrawable ebg = new GradientDrawable();
				ebg.setShape(GradientDrawable.OVAL);
				ebg.setColor(0xE6FFFFFF);
				eb.setBackground(ebg);
				eb.setImageTintList(ColorStateList.valueOf(0xFF111827));
				eb.setTranslationZ(dp(20));
				FrameLayout.LayoutParams el = new FrameLayout.LayoutParams(dp(48), dp(48), Gravity.TOP | Gravity.END);
				el.topMargin = c.isRemovable() ? dp(66) : dp(10); // ✕ (48dp) ve 8dp boşluğun altında
				el.rightMargin = dp(10);
				f.addView(eb, el);
			}
		}
	}

	/** Düzenle kipinde kartın sağ üst köşesindeki ✕ kaldır düğmesi. */
	private void addCardRemoveButton(Context ctx, YoldaDeck.Card c, int pos, FrameLayout f) {
		if (editing && c.isRemovable()) { // kaldır: kartın sağ üst köşesinde
			ImageView rm = roundButton(ctx, R.drawable.yi_close, "Kaldır", x -> removeCard(c, pos));
			GradientDrawable rb = new GradientDrawable();
			rb.setShape(GradientDrawable.OVAL);
			rb.setColor(0xE6E53935);
			rb.setStroke(dp(2), 0xFFFFFFFF);
			rm.setBackground(rb);
			rm.setImageTintList(ColorStateList.valueOf(0xFFFFFFFF));
			rm.setElevation(dp(6));
			FrameLayout.LayoutParams rl = new FrameLayout.LayoutParams(dp(48), dp(48), Gravity.TOP | Gravity.END);
			rl.topMargin = rl.rightMargin = dp(10);
			rm.setTranslationZ(dp(20)); // içeriğin üstünde çizilir ve dokunuşu önce alır
			f.addView(rm, rl);
		}
	}

	/**
	 * Kartın orta alanı: tek bakış değeri büyük (14°, 31 dk…), Kaldığın yerden kutusu ya da sonradan içeriğin
	 * yerleşeceği boş alan (midSpace).
	 */
	private void addCardMiddle(Context ctx, YoldaDeck.Card c, List<View> fade, Fit fz, LinearLayout v, TextView sub, Glance hero) {
		if (hero != null) {
			LinearLayout hv = new LinearLayout(ctx);
			hv.setOrientation(LinearLayout.VERTICAL);
			hv.setGravity(Gravity.CENTER_VERTICAL);
			TextView hb = text(ctx, "", Math.round(fz.big() * 1.15f), true, 0xFFFFFFFF);
			hb.setText(hero.big());
			hb.setMaxLines(1);
			androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(hb, 24, Math.max(25, Math.round(fz.big() * 1.15f * cardTextScale)), 2,
					android.util.TypedValue.COMPLEX_UNIT_SP);
			hv.addView(hb, new LinearLayout.LayoutParams(-1, dp(Math.round(fz.big() * 1.3f))));
			String hl = hero.l1() + (hero.l2().isEmpty() ? "" : "  ·  ");
			TextView hs = text(ctx, "", lowFx ? 18 : 16, true, 0xE6FFFFFF);
			android.text.SpannableStringBuilder sb = new android.text.SpannableStringBuilder(hl);
			if (!hero.l2().isEmpty()) {
				int st = sb.length();
				sb.append(hero.l2());
				sb.setSpan(new android.text.style.ForegroundColorSpan(hero.color()), st, sb.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
			}
			hs.setText(sb);
			hs.setMaxLines(1);
			hs.setEllipsize(TextUtils.TruncateAt.END);
			hv.addView(hs);
			v.addView(hv, new LinearLayout.LayoutParams(-1, 0, 1f));
			fade.add(hv);
		} else if (!editing && YoldaDeck.RESUME.equals(c.type()) && (resumeTarget(ctx) != null)) {
			// Kaldığın yerden: ortada ne kaldığı (kaynak simgesi, ad, tür · ne zaman, ilerleme)
			FrameLayout mid = new FrameLayout(ctx);
			FrameLayout.LayoutParams bl = new FrameLayout.LayoutParams(-1, -2, Gravity.TOP);
			bl.topMargin = dp(12);
			View rbox = resumeBox(ctx, 200);
			mid.addView(rbox, bl);
			mid.addOnLayoutChangeListener((mv, l2, t2, r2, b2, ol2, ot2, or2, ob2) -> { // alçak kartta kesik görünmesin
				rbox.measure(View.MeasureSpec.makeMeasureSpec(Math.max(1, r2 - l2), View.MeasureSpec.EXACTLY),
						View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)); // kırpılmamış gerçek boy
				int vis = ((b2 - t2) >= rbox.getMeasuredHeight() + dp(12)) ? View.VISIBLE : View.INVISIBLE;
				if (rbox.getVisibility() != vis) mv.post(() -> {
					rbox.setVisibility(vis);
					if ((vis != View.VISIBLE) && (fz.subLines() > 0)) sub.setVisibility(View.VISIBLE); // kutu yoksa açıklama
				});
			});
			v.addView(mid, new LinearLayout.LayoutParams(-1, 0, 1f));
			fade.add(mid);
			sub.setVisibility(View.GONE); // açıklama yerine kutu
		} else {
			midSpace = new FrameLayout(ctx); // kartın ortası: içerik (kişiler, kanallar, saatler) buraya; boş kalmaz
			v.addView(midSpace, new LinearLayout.LayoutParams(-1, 0, 1f));
		}
	}

	/** Başlık satırının sağındaki ＋ / ✎ simge düğmesi (48 dp dokunma alanı). */
	private LinearLayout.LayoutParams headIconLp() {
		LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(48), dp(48));
		lp.gravity = Gravity.CENTER_VERTICAL;
		lp.leftMargin = dp(6);
		return lp;
	}

	/** Kurulan kartta alt satır yok (› başlıkta). */
	private boolean headOnly;

	private LinearLayout.LayoutParams openLp(Fit fz) {
		int ob = Math.max(48, Math.min(fz.btn(), 56)); // yuvarlak simge düğmesi: alçak satırda taşmasın (en az 48dp)
		LinearLayout.LayoutParams olp = new LinearLayout.LayoutParams(dp(ob), dp(ob));
		olp.gravity = Gravity.CENTER_VERTICAL;
		olp.leftMargin = dp(10);
		return olp;
	}

	/**
	 * Kart etiketi adın tekrarıysa sadeleştir: "HAVA DURUMU" + "Hava durumu" → boş; "SON DEPREMLER · 300 KM" +
	 * "Son depremler" → "300 KM". Farklıysa olduğu gibi.
	 */
	static String tagText(String tag, String title) {
		java.util.Locale tr = new java.util.Locale("tr");
		String t = tag.trim(), n = title.trim().toLowerCase(tr);
		int k = t.indexOf(" · ");
		String head = ((k >= 0) ? t.substring(0, k) : t).toLowerCase(tr);
		if (!head.equals(n)) return t;
		return (k >= 0) ? t.substring(k + 3).trim() : "";
	}

	/** Kartın "Aç" düğmesi. */
	private TextView openButton(Context ctx, YoldaDeck.Card c, boolean noble, int accent, Fit fz) {
		TextView openBtn = text(ctx, "›", 26, true, 0xFFFFFFFF); // yalnız simge
		openBtn.setSingleLine(true);
		openBtn.setGravity(Gravity.CENTER);
		openBtn.setIncludeFontPadding(false);
		openBtn.setPadding(dp(2), 0, 0, dp(3));
		GradientDrawable ob = new GradientDrawable();
		ob.setShape(GradientDrawable.OVAL);
		if (noble) {
			ob.setColor(YoldaStyle.alpha(accent, 0.16f));
			ob.setStroke(Math.max(1, dp(1)), YoldaStyle.alpha(accent, 0.7f));
		} else { // kartın camına uyan yarı saydam düğme (önceki krem dolgu bilginin önüne geçiyordu)
			ob.setColor(0x33FFFFFF);
			ob.setStroke(Math.max(1, dp(1)), 0x66FFFFFF);
		}
		YoldaGlass.paint(openBtn, ob);
		openBtn.setContentDescription("Aç: " + c.title());
		openBtn.setOnClickListener(x -> open(c));
		return openBtn;
	}

	/** Kartın alt kısmı: kanal logoları, son şarkılar, hızlı ayarlar, ekleme seçenekleri… */
	@Nullable
	private View content(Context ctx, YoldaDeck.Card c) {
		MainActivityDelegate a = getActivityDelegate();
		Fit fz = fit();
		int tile = dp(fz.tile());
		return switch (c.type()) {
			// son izlenen + dört logo; kutucuğun altında kanal adı (logosu olmayan kanal da tanınsın)
			case YoldaDeck.TV -> withOrderButton(ctx, tvCardContent(ctx, a), false);
			case YoldaDeck.RADIO -> withOrderButton(ctx, radioCardContent(ctx, a), true); // istasyon satırları
			case YoldaDeck.MUSIC -> musicCardContent(ctx, a, tile);
			case YoldaDeck.YOUTUBE -> youtubeCardContent(ctx, a);
			case YoldaDeck.WEB -> webCardContent(ctx, a);
			case YoldaDeck.RESUME -> resumeCardContent(ctx, a, tile);
			case YoldaDeck.FAVS -> // kutucuğun altında ad satırı var
					favRow(ctx, a, Math.max(dp(48), tile - dp(Math.round(17 * Math.max(1f,
							getResources().getConfiguration().fontScale)))));
			case YoldaDeck.TRAFFIC -> trafficCardContent(ctx, a, fz);
			case YoldaDeck.QUAKE -> quakeCardContent(ctx);
			case YoldaDeck.GAME -> gameCardContent(ctx, a);
			case YoldaDeck.SPORTS -> sportsCardContent(ctx, c);
			case YoldaDeck.MEDIA -> mediaCardContent(ctx, a, tile);
			case YoldaDeck.PODCAST -> podcastCardContent(ctx, a, tile);
			case YoldaDeck.CALENDAR -> calendarCardContent(ctx, a);
			case YoldaDeck.CARCARE -> carCareCardContent(ctx, c);
			case YoldaDeck.QUICKMSG -> quickMsgCardContent(ctx);
			case YoldaDeck.NOTES -> notesCardContent(ctx, a);
			case YoldaDeck.CHARGER -> chargerCardContent(ctx);
			case YoldaDeck.STATUS -> statusCardContent(ctx, c);
			case YoldaDeck.FX -> fxCardContent(ctx, c);
			case YoldaDeck.PRAYER -> prayerCardContent(ctx, c);
			case YoldaDeck.NEWS -> newsCardContent(ctx);
			case YoldaDeck.EQ -> eqCardContent(ctx, a);
			case YoldaDeck.FUEL -> fuelCardContent(ctx, c);
			case YoldaDeck.PARK -> parkCardContent(ctx);
			case YoldaDeck.TRIPS -> tripsCardContent(ctx, a);
			case YoldaDeck.WEATHER -> weatherCardContent(ctx, c);
			case YoldaDeck.RADAR -> radarPills(ctx);
			case YoldaDeck.CALLS -> { // seçilen kişiler: büyük yuvarlak, adı altında; sonda "+"
				boolean any = !YoldaCalls.favorites(ctx).isEmpty();
				yield withActions(ctx, callsCardContent(ctx, a), "Kişi ekle", () -> pickContact(ctx),
						any ? "Kişileri düzenle" : null, any ? () -> showContactsEditor(ctx) : null);
			}
			case YoldaDeck.PHARMACY -> pharmacyCardContent(ctx, c);
			case YoldaDeck.NAV ->
					withEditButton(ctx, navCardContent(ctx, a), "Navigasyon kısayollarını düzenle", () -> showNavEditor(ctx));
			case YoldaDeck.PHONE, YoldaDeck.MIRROR -> phoneCardContent(ctx, c, a, tile);
			case YoldaDeck.SETTINGS -> settingsCardContent(ctx, a);
			case YoldaDeck.ADD ->
					withActions(ctx, hrow(ctx), "Kart ekle", this::showAddMenu, "Kartları düzenle", () -> setEditing(true));
			case YoldaDeck.TV_CHANNEL, YoldaDeck.RADIO_CHANNEL, YoldaDeck.RADIO_STREAM -> channelCardContent(ctx, c, fz);
			default -> null;
		};
	}

	/** Müzik kartı: son çalınan şarkıların kapakları; boşsa hazır çalma seçenekleri. */
	private View musicCardContent(Context ctx, MainActivityDelegate a, int tile) {
		List<YtMusic.Track> rec = MusicFragment.recent(ctx);
		if (rec.isEmpty()) { // ilk açılışta da kartın yüzünde tek dokunuşla çalınacak üç seçenek
			LinearLayout row = hrow(ctx);
			for (String[] q : new String[][]{{"▶ Türkçe pop", "türkçe pop"}, {"▶ Yolculuk şarkıları", "yolculuk şarkıları"},
					{"▶ Akustik", "akustik türkçe"}})
				row.addView(chipBtn(ctx, q[0], v -> MusicFragment.playQuery(a, q[1])), chipLp());
			return scroll(ctx, row);
		}
		LinearLayout row = hrow(ctx);
		for (int i = 0; i < Math.min(8, rec.size()); i++) {
			YtMusic.Track tr = rec.get(i);
			int idx = i;
			View cover = imageTile(ctx, tr.thumb(), null, tile, false, tr.title(),
					v -> MusicFragment.playTracks(a, rec, idx));
			row.addView(cover, tileLp(tile));
		}
		return scroll(ctx, row);
	}

	/** YouTube kartı: izlediğin kanallar ve hazır arama çipleri. */
	private View youtubeCardContent(Context ctx, MainActivityDelegate a) {
		LinearLayout row = hrow(ctx);
		// İzlediğin kanallar: dokun aç, basılı tut kaldır; sonra "+ Kanal"
		for (String ch : ytChannels(ctx)) {
			TextView cb = chipBtn(ctx, "▶ " + ch, v -> YoutubeHomeFragment.searchFor(a, ch));
			cb.setContentDescription("YouTube kanalı: " + ch);
			cb.setOnLongClickListener(v -> {
				List<String> l = ytChannels(ctx);
				l.remove(ch);
				saveYtChannels(ctx, l);
				YoldaStyle.toast(ctx, "Kaldırıldı: " + ch);
				refreshCard(YoldaDeck.YOUTUBE);
				return true;
			});
			row.addView(cb, chipLp());
		}
		for (String[] q : new String[][]{{"Haber", "haber canlı"}, {"Canlı yayın", "canlı yayın türkiye"},
				{"Müzik", "türkçe pop"}, {"Spor", "spor özet"}, {"Belgesel", "belgesel türkçe"}}) {
			row.addView(chipBtn(ctx, q[0], v -> YoutubeHomeFragment.searchFor(a, q[1])), chipLp());
		}
		boolean anyYt = !ytChannels(ctx).isEmpty();
		return withActions(ctx, scroll(ctx, row), "YouTube kanalı ekle", () -> addYtChannel(ctx),
				anyYt ? "YouTube kanallarımı düzenle" : null, anyYt ? () -> showYtChannelsEditor(ctx) : null);
	}

	/** Tarayıcı kartı: sık açılan sayfaların çipleri. */
	private View webCardContent(Context ctx, MainActivityDelegate a) {
		LinearLayout row = hrow(ctx);
		for (String[] s : new String[][]{{"Google", "https://www.google.com"}, {"Hava durumu", "https://www.mgm.gov.tr"},
				{"Haberler", "https://news.google.com/?hl=tr&gl=TR&ceid=TR:tr"}, {"Vikipedi", "https://tr.m.wikipedia.org"}}) {
			row.addView(chipBtn(ctx, s[0], v -> HomeFragment.openWeb(a, s[1])), chipLp());
		}
		return scroll(ctx, row);
	}

	/** Kaldığın yerden kartı. */
	private View resumeCardContent(Context ctx, MainActivityDelegate a, int tile) {
		View act = resumeActions(ctx, a); // "▶ Devam et" + "Tümünü gör" (içerik kutusu kartın ortasında)
		if (act != null) return act;
		LinearLayout row = hrow(ctx);
		if (lastItem != null) {
			MediaLib.PlayableItem li = lastItem;
			FrameLayout plate = (FrameLayout) imageTile(ctx, null, null, tile, true, li.getName(), v -> playItem(a, li));
			loadItemIcon((ImageView) plate.getChildAt(1), (ImageView) plate.getChildAt(0), li);
			row.addView(plate, tileLp(tile));
		}
		List<YtMusic.Track> rec = MusicFragment.recent(ctx);
		if (!rec.isEmpty()) {
			row.addView(imageTile(ctx, rec.get(0).thumb(), null, tile, false, rec.get(0).title(),
					v -> MusicFragment.playTracks(a, rec, 0)), tileLp(tile));
		}
		// Geçmiş: son çalınanlar, ne zaman ve ne kadarı dinlendi; dokununca kaldığı yerden
		long now = System.currentTimeMillis();
		int added = 0;
		for (YoldaPlayHistory.Entry e : YoldaPlayHistory.all(ctx)) {
			if (added >= 5) break;
			if ((lastItem != null) && e.id().equals(lastItem.getId())) continue; // kutucukta zaten var
			int pc = e.percent();
			String label = "▶ " + e.name() + ((pc >= 0) ? (" · %" + pc) : "") + " · " + YoldaPlayHistory.ago(e.at(), now);
			TextView ch = chipBtn(ctx, label, v -> resumeEntry(a, e));
			ch.setContentDescription(e.kind() + ": " + e.name() + ", " + YoldaPlayHistory.ago(e.at(), now));
			row.addView(ch, chipLp());
			added++;
		}
		if (!YoldaPlayHistory.all(ctx).isEmpty()) // kendi sayfası: geçmişin tamamı, ilerleme, temizle
			row.addView(chipBtn(ctx, "Tümünü gör ›", v -> a.showFragment(R.id.yolda_history_fragment)), chipLp());
		if (row.getChildCount() == 0) { // henüz bir şey çalmadı: kart boş kalmasın, başlamak için kısa yollar
			row.addView(chipBtn(ctx, "📻 Radyo", v -> ChannelsFragment.openSegment(a, true)), chipLp());
			row.addView(chipBtn(ctx, "▶ YouTube", v -> a.showFragment(R.id.yolda_youtube)), chipLp());
			row.addView(chipBtn(ctx, "♪ Müzik", v -> a.showFragment(R.id.yolda_music)), chipLp());
			row.addView(chipBtn(ctx, "📺 TV", v -> ChannelsFragment.openSegment(a, false)), chipLp());
		}
		return scroll(ctx, row);
	}

	/** Trafik kartı: eve / işe süre (dokun: yol tarifi), canlı trafik haritada */
	private View trafficCardContent(Context ctx, MainActivityDelegate a, Fit fz) {
		LinearLayout row = hrow(ctx);
		String hd = trafficDest(ctx, "nav_home"), wd = trafficDest(ctx, "nav_work");
		String bigDest = (hd != null) ? hd : wd; // büyük yazılan: ev, yoksa iş
		YoldaTraffic.Eta be = (bigDest != null) ? trafficEta.get(bigDest) : null;
		if (be != null) {
			LinearLayout bigBox = hrow(ctx);
			bigBox.addView(text(ctx, String.valueOf(be.minutes()), fz.big(), true, 0xFFFFFFFF));
			LinearLayout side = new LinearLayout(ctx);
			side.setOrientation(LinearLayout.VERTICAL);
			side.setPadding(dp(8), 0, dp(14), 0);
			side.addView(text(ctx, "dk · " + ((bigDest.equals(hd)) ? "Eve" : "İşe") + " "
					+ YoldaTraffic.text(be).substring(YoldaTraffic.text(be).indexOf('·') + 2), 15, true, 0xFFFFFFFF));
			side.addView(text(ctx, YoldaTraffic.note(be), 15, true, YoldaTraffic.noteColor(be)));
			bigBox.addView(side);
			bigBox.setMinimumHeight(dp(48));
			bigBox.setOnClickListener(v -> NavFragment.navigateTo(ctx, bigDest, false));
			bigBox.setContentDescription(((bigDest.equals(hd)) ? "Eve " : "İşe ") + YoldaTraffic.text(be) + ", "
					+ YoldaTraffic.note(be) + ". Yol tarifi için dokun");
			row.addView(bigBox);
		}
		LinearLayout chips = hrow(ctx);
		for (String[] k : new String[][]{{"nav_home", "🏠 Ev"}, {"nav_work", "💼 İş"}}) {
			String d = trafficDest(ctx, k[0]);
			if ((d == null) || ((be != null) && d.equals(bigDest))) continue; // büyük yazılanı çipte tekrarlama
			YoldaTraffic.Eta e = trafficEta.get(d);
			chips.addView(chipBtn(ctx, k[1] + ((e != null) ? (" · " + e.minutes() + " dk") : ""),
					v -> NavFragment.navigateTo(ctx, d, false)), chipLp());
		}
		chips.addView(chipBtn(ctx, "🚦 Canlı trafik", v -> NavFragment.openTraffic(a, null)), chipLp());
		row.addView(scroll(ctx, chips), new LinearLayout.LayoutParams(0, -2, 1f));
		return row;
	}

	/** Son depremler kartı: son depremler: büyüklük renkli çip (dokun: söyle), sonda tam liste */
	private View quakeCardContent(Context ctx) {
		LinearLayout row = hrow(ctx);
		long now = System.currentTimeMillis();
		List<YoldaQuake.Quake> qs = YoldaQuake.cached();
		for (int i = 0; i < Math.min(4, qs.size()); i++) {
			YoldaQuake.Quake q = qs.get(i);
			TextView ch = chipBtn(ctx, YoldaQuake.mag(q) + " · " + Math.round(q.distKm()) + " km · "
					+ YoldaQuake.ago(q.timeMs(), now).replace(" önce", ""), v -> YoldaSpeak.sayAlways(ctx,
					YoldaQuake.mag(q) + " büyüklüğünde, " + q.region() + ", " + Math.round(q.distKm()) + " kilometre uzakta, "
							+ YoldaQuake.ago(q.timeMs(), System.currentTimeMillis())));
			ch.setTextColor(YoldaQuake.color(q));
			ch.setContentDescription("Deprem " + YoldaQuake.line(q, now));
			row.addView(ch, chipLp());
		}
		row.addView(chipBtn(ctx, "Tüm liste", v -> page(YoldaDeck.QUAKE)), chipLp());
		return scroll(ctx, row);
	}

	/** Spor kartı: son sonuçlar ve sıradaki maçlar; takımını seç */
	private View sportsCardContent(Context ctx, YoldaDeck.Card c) {
		LinearLayout row = hrow(ctx);
		List<YoldaSports.Match>[] ms = YoldaSports.matches(ctx, false);
		View gs = glanceRow(ctx, YoldaDeck.SPORTS, v -> open(c)); // son skor (yoksa sıradaki maç) büyük
		if (gs != null) row.addView(gs);
		for (int i = (gs != null) && !ms[0].isEmpty() ? 1 : 0; i < Math.min(3, ms[0].size()); i++) {
			YoldaSports.Match m = ms[0].get(i);
			row.addView(chipBtn(ctx, "⚽ " + m.line(), v -> YoldaSpeak.sayAlways(ctx, m.line())), chipLp());
		}
		for (int i = 0; i < Math.min(2, ms[1].size()); i++) {
			YoldaSports.Match m = ms[1].get(i);
			row.addView(chipBtn(ctx, "📅 " + m.line(), v -> YoldaSpeak.sayAlways(ctx, m.line())), chipLp());
		}
		String tm = YoldaSports.team(ctx);
		row.addView(chipBtn(ctx, (tm == null) ? "Takımını seç" : ("Takım: " + tm), v -> askText("Tuttuğun takım", "Ör. Galatasaray (boş: hepsi)", s -> {
			YoldaSports.setTeam(ctx, s);
			refreshCard(YoldaDeck.SPORTS);
		})), chipLp());
		return scroll(ctx, row);
	}

	/** Medya kartı: son videolar (▶ oynatıcıda), telefonda son fotoğraflar */
	private View mediaCardContent(Context ctx, MainActivityDelegate a, int tile) {
		LinearLayout row = hrow(ctx);
		if (!YoldaMedia.hasPermission(ctx)) {
			row.addView(chipBtn(ctx, "🎬 Videolara erişim izni ver", v -> askMediaPermission(a)), chipLp());
			return row;
		}
		for (YoldaMedia.Item it : YoldaMedia.videosCached(ctx, 6)) row.addView(mediaTile(ctx, it, tile, true, v -> playLocalVideo(a, it)), tileLp(tile));
		if (!a.isCarActivity()) for (YoldaMedia.Item it : YoldaMedia.photosCached(ctx, 6))
			row.addView(mediaTile(ctx, it, tile, false, v -> openPhoto(it)), tileLp(tile));
		return (row.getChildCount() == 0) ? null : scroll(ctx, row);
	}

	/** Podcast kartı: aboneliklerin son bölümü tek dokunuşla; ＋ podcast ara, ✎ abonelikleri düzenle */
	private View podcastCardContent(Context ctx, MainActivityDelegate a, int tile) {
		LinearLayout row = hrow(ctx);
		List<YoldaPodcast.Show> subs = YoldaPodcast.subscriptions(ctx);
		for (YoldaPodcast.Show s : subs) {
			if (row.getChildCount() >= 6) break;
			row.addView(imageTile(ctx, s.art(), null, tile, false, s.name(), v -> playLatestEpisode(a, s)), tileLp(tile));
		}
		return withActions(ctx, (row.getChildCount() == 0) ? null : scroll(ctx, row), "Podcast ara", () -> page(YoldaDeck.PODCAST),
				subs.isEmpty() ? null : "Abonelikleri düzenle", subs.isEmpty() ? null : () -> edit(YoldaDeck.PODCAST));
	}

	/** Takvim kartı: sıradaki etkinlikler: dokun → konumu varsa yol tarifi, yoksa okunur */
	private View calendarCardContent(Context ctx, MainActivityDelegate a) {
		LinearLayout row = hrow(ctx);
		if (!YoldaCalendar.hasPermission(ctx)) {
			row.addView(chipBtn(ctx, "📅 Takvim iznini ver", v -> askCalendarPermission(a)), chipLp());
			return row;
		}
		long now = System.currentTimeMillis();
		List<YoldaCalendar.Event> evs = YoldaCalendar.upcomingCached(ctx);
		if (!evs.isEmpty()) { // sıradaki etkinliğe kalan süre büyük (dokun: yol tarifi ya da okunur)
			YoldaCalendar.Event e0 = evs.get(0);
			View gc = glanceRow(ctx, YoldaDeck.CALENDAR, v -> {
				if (!e0.location().isEmpty()) NavFragment.navigateTo(ctx, e0.location(), true);
				else YoldaSpeak.sayAlways(ctx, YoldaCalendar.when(e0, System.currentTimeMillis()) + ", " + e0.title());
			});
			if (gc != null) row.addView(gc);
		}
		for (YoldaCalendar.Event e : evs) {
			if ((row.getChildCount() > 0) && (e == evs.get(0))) continue; // büyük yazılanı çipte tekrarlama
			if (row.getChildCount() >= 4) break;
			String tt = YoldaCalendar.when(e, now) + " · " + ((e.title().length() > 28) ? (e.title().substring(0, 28) + "…") : e.title());
			row.addView(chipBtn(ctx, (e.location().isEmpty() ? "" : "📍 ") + tt, v -> {
				if (!e.location().isEmpty()) NavFragment.navigateTo(ctx, e.location(), true);
				else YoldaSpeak.sayAlways(ctx, YoldaCalendar.when(e, System.currentTimeMillis()) + ", " + e.title());
			}), chipLp());
		}
		return (row.getChildCount() == 0) ? null : scroll(ctx, row);
	}

	/** Araç bakım kartı: her kalem: kalan gün (7 gün kala vurgulu), dokun → tarihi gir */
	/** Oyun kartı: tek düğme, oyun kendi ekranında açılır. */
	private View gameCardContent(Context ctx, MainActivityDelegate a) {
		LinearLayout row = hrow(ctx);
		row.addView(chipBtn(ctx, "Oyna", v -> YoldaGame.open(a)), chipLp());
		return scroll(ctx, row);
	}

	private View carCareCardContent(Context ctx, YoldaDeck.Card c) {
		LinearLayout row = hrow(ctx);
		long now = System.currentTimeMillis();
		View gcc = glanceRow(ctx, YoldaDeck.CARCARE, v -> open(c)); // en yakın kalem büyük
		if (gcc != null) row.addView(gcc);
		for (String[] it : YoldaCarCare.ITEMS) {
			long due = YoldaCarCare.due(ctx, it[0]);
			String lbl = it[1] + " · " + ((due < 0) ? "tarih gir" : YoldaCarCare.left(YoldaCarCare.daysLeft(due, now)));
			TextView ch = chipBtn(ctx, lbl, v -> CardPageFragment.openCare(getActivityDelegate(), it[0]));
			if ((due >= 0) && (YoldaCarCare.daysLeft(due, now) <= 7)) {
				GradientDrawable wb = new GradientDrawable();
				wb.setCornerRadius(dp(999));
				wb.setColor(YoldaGlass.primary(ctx, 0xFFFFF4D6));
				YoldaGlass.paint(ch, wb);
				ch.setTextColor(YoldaGlass.primaryInk(ctx, 0xFF111827));
			}
			row.addView(ch, chipLp());
		}
		return scroll(ctx, row);
	}

	/** Hızlı mesaj kartı: hazır cevaplar: dokun → son mesaja yanıt ya da paylaş; varınca haber ver */
	private View quickMsgCardContent(Context ctx) {
		LinearLayout row = hrow(ctx);
		String who = YoldaQuickMsg.arrivalNotice(ctx);
		row.addView(chipBtn(ctx, (who == null) ? "📍 Varınca haber ver" : ("📍 Varınca: " + who + " · kapat"), v -> {
			if (YoldaQuickMsg.arrivalNotice(ctx) != null) {
				YoldaQuickMsg.setArrivalNotice(ctx, null);
				refreshCard(YoldaDeck.QUICKMSG);
			} else {
				askText("Varınca kime haber verilsin?", "Kişi (ör. Annem)", s -> {
					YoldaQuickMsg.setArrivalNotice(ctx, s);
					YoldaStyle.toast(ctx, "Yolculuk bitince " + s + " için hatırlatacağım");
					refreshCard(YoldaDeck.QUICKMSG);
				});
			}
		}), chipLp());
		for (String m : YoldaQuickMsg.presets(ctx))
			row.addView(chipBtn(ctx, m, v -> YoldaStyle.toast(ctx, YoldaQuickMsg.send(ctx, m))), chipLp());
		return withActions(ctx, scroll(ctx, row), "Hazır cevap ekle", () -> askText("Hazır cevap ekle", "Ör. 5 dakikaya oradayım", s -> {
			List<String> l = YoldaQuickMsg.presets(ctx);
			l.add(s);
			YoldaQuickMsg.savePresets(ctx, l);
			refreshCard(YoldaDeck.QUICKMSG);
		}), "Hazır cevapları düzenle", () -> edit(YoldaDeck.QUICKMSG));
	}

	/** Notlar kartı: sıradaki hatırlatmalar ve son notlar (dokun: okunur), sesli not ekle */
	private View notesCardContent(Context ctx, MainActivityDelegate a) {
		LinearLayout row = hrow(ctx);
		long now = System.currentTimeMillis();
		List<YoldaNotes.Reminder> rems = YoldaNotes.reminders(ctx);
		View gn = rems.isEmpty() ? null : glanceRow(ctx, YoldaDeck.NOTES, v -> YoldaSpeak.sayAlways(ctx, rems.get(0).text()));
		if (gn != null) row.addView(gn); // sıradaki hatırlatmaya kalan süre büyük
		for (YoldaNotes.Reminder r : rems) {
			if ((gn != null) && (r == rems.get(0))) continue;
			if (row.getChildCount() >= 3) break;
			row.addView(chipBtn(ctx, "⏰ " + YoldaNotes.left(r.due(), now), v -> YoldaSpeak.sayAlways(ctx, r.text())), chipLp());
		}
		List<YoldaNotes.Note> nl = YoldaNotes.notes(ctx);
		for (int i = 0; i < Math.min(3, nl.size()); i++) {
			YoldaNotes.Note n = nl.get(i);
			String tt = (n.text().length() > 32) ? (n.text().substring(0, 32) + "…") : n.text();
			row.addView(chipBtn(ctx, tt, v -> YoldaSpeak.sayAlways(ctx, n.text())), chipLp());
		}
		return withActions(ctx, scroll(ctx, row), "Sesli not ekle", () -> a.startVoiceAssistant(), null, null);
	}

	/** Şarj istasyonları kartı: en yakın üç istasyon: dokun → yol tarifi */
	@Nullable
	private View chargerCardContent(Context ctx) {
		List<YoldaNearby.Spot> sl = NearbyFragment.lastChargers;
		if (sl.isEmpty()) return null;
		LinearLayout row = hrow(ctx);
		YoldaNearby.Spot s0 = sl.get(0);
		View gch = glanceRow(ctx, YoldaDeck.CHARGER, v -> NavFragment.navigateTo(ctx,
				String.format(java.util.Locale.ROOT, "%.6f,%.6f", s0.lat(), s0.lon()), false)); // en yakını büyük
		if (gch != null) row.addView(gch);
		for (int i = (gch != null) ? 1 : 0; i < Math.min(3, sl.size()); i++) {
			YoldaNearby.Spot s = sl.get(i);
			row.addView(chipBtn(ctx, "⚡ " + s.name() + " · " + YoldaPlaceSuggest.distance(s.meters()), v -> NavFragment.navigateTo(ctx,
					String.format(java.util.Locale.ROOT, "%.6f,%.6f", s.lat(), s.lon()), false)), chipLp());
		}
		return scroll(ctx, row);
	}

	/** Telefon durumu kartı: pil, bağlantı, veri; dokun → sayfa */
	private View statusCardContent(Context ctx, YoldaDeck.Card c) {
		LinearLayout row = hrow(ctx);
		int[] bt = StatusFragment.battery(ctx);
		row.addView(chipBtn(ctx, "🔋 " + ((bt[0] >= 0) ? ("%" + bt[0]) : "?") + ((bt[1] == 1) ? " ⚡" : ""), v -> open(c)), chipLp());
		row.addView(chipBtn(ctx, "📶 " + StatusFragment.network(ctx), v -> open(c)), chipLp());
		int lim = YoldaData.limitMb(ctx);
		long used = YoldaData.usedThisMonth(ctx);
		row.addView(chipBtn(ctx, "Veri " + YoldaData.size(used) + ((lim > 0) ? (" · %" + YoldaData.percent(used, lim)) : ""),
				v -> open(c)), chipLp());
		return scroll(ctx, row);
	}

	/** Döviz / altın kartı: kurlar ve altın çipleri */
	private View fxCardContent(Context ctx, YoldaDeck.Card c) {
		LinearLayout row = hrow(ctx);
		String day = new java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.ROOT).format(new java.util.Date());
		SharedPreferences fp = prefs(ctx);
		SharedPreferences.Editor fe = null;
		for (YoldaInfo.Rate r : YoldaInfo.rates(ctx, false)) {
			String key = "fx_d_" + r.code(), old = fp.getString(key, null), cur = YoldaCardStats.fxRoll(old, day, r.sell());
			if (!cur.equals(old)) fe = ((fe == null) ? fp.edit() : fe).putString(key, cur);
			double pct = YoldaCardStats.fxChange(cur, r.sell());
			if (row.getChildCount() == 0) { // ilk kur (dolar) büyük
				String t = YoldaCardStats.fxText(pct);
				row.addView(bigRow(ctx, YoldaInfo.money(r.sell()).replace(" ₺", ""), r.name(), t.isEmpty() ? "" : (t + " dünden"),
						YoldaCardStats.fxColor(pct), v -> open(c)));
				continue;
			}
			TextView ch = chipBtn(ctx, "", v -> open(c));
			ch.setText(withTail(r.name() + " " + YoldaInfo.money(r.sell()), YoldaCardStats.fxText(pct), YoldaCardStats.fxColor(pct)));
			row.addView(ch, chipLp());
		}
		if (fe != null) fe.apply();
		return (row.getChildCount() == 0) ? null : scroll(ctx, row);
	}

	/** Namaz vakitleri kartı: altı vakit, sıradaki vurgulu */
	private View prayerCardContent(Context ctx, YoldaDeck.Card c) {
		LinearLayout row = hrow(ctx);
		java.util.Calendar cal = java.util.Calendar.getInstance();
		int now = cal.get(java.util.Calendar.HOUR_OF_DAY) * 60 + cal.get(java.util.Calendar.MINUTE);
		List<YoldaInfo.Prayer> pl = YoldaInfo.prayers(ctx, false);
		YoldaInfo.Prayer nx = YoldaInfo.next(pl, now);
		if ((nx != null) && (nx.minute() >= 0)) { // sıradaki vakte kalan süre büyük; sonraki iki vakit ve uyarı çipi
			row.addView(bigRow(ctx, spanUnits(YoldaInfo.left(nx, now)), nx.name() + " " + nx.time(), "kaldı", 0xDDFFFFFF,
					v -> open(c)));
			int k = pl.indexOf(nx);
			for (int j = 1; j <= 2; j++) {
				YoldaInfo.Prayer p = pl.get((k + j) % pl.size());
				row.addView(chipBtn(ctx, p.name() + " " + p.time(), v -> open(c)), chipLp());
			}
			boolean warn = prefs(ctx).getBoolean(PRAYER_WARN, false);
			row.addView(chipBtn(ctx, warn ? "🔔 10 dk kala söyler" : "🔕 10 dk kala söyle", v -> {
				prefs(ctx).edit().putBoolean(PRAYER_WARN, !warn).apply();
				YoldaStyle.toast(ctx, warn ? "Vakit uyarısı kapatıldı" : "Vakte 10 dakika kala sesli söylenecek");
				refreshCard(YoldaDeck.PRAYER);
			}), chipLp());
			return scroll(ctx, row);
		}
		for (YoldaInfo.Prayer p : pl) {
			TextView ch = chipBtn(ctx, p.name() + " " + p.time(), v -> open(c));
			if ((nx != null) && p.name().equals(nx.name())) {
				GradientDrawable sb = new GradientDrawable();
				sb.setCornerRadius(dp(999));
				sb.setColor(YoldaGlass.primary(ctx, 0xFFFFF4D6));
				YoldaGlass.paint(ch, sb);
				ch.setTextColor(YoldaGlass.primaryInk(ctx, 0xFF111827));
			}
			row.addView(ch, chipLp());
		}
		return (row.getChildCount() == 0) ? null : scroll(ctx, row);
	}

	/** Haberler kartı: oku + ilk başlıklar (dokun: okunur) */
	@Nullable
	private View newsCardContent(Context ctx) {
		List<YoldaInfo.News> nl = YoldaInfo.news(ctx, false);
		if (nl.isEmpty()) return null;
		LinearLayout row = hrow(ctx);
		row.addView(chipBtn(ctx, "🔊 Başlıkları oku / ⏹", v -> {
			if (YoldaSpeak.isSpeaking()) YoldaSpeak.stop();
			else YoldaSpeak.sayAlways(ctx, YoldaInfo.newsSpoken(nl, 5));
		}), chipLp());
		for (int i = 0; i < Math.min(4, nl.size()); i++) {
			YoldaInfo.News n = nl.get(i);
			String tt = (n.title().length() > 42) ? (n.title().substring(0, 42) + "…") : n.title();
			row.addView(chipBtn(ctx, tt, v -> {
				if (YoldaSpeak.isSpeaking()) YoldaSpeak.stop();
				else YoldaSpeak.sayAlways(ctx, n.title());
			}), chipLp());
		}
		return scroll(ctx, row);
	}

	/** Ekolayzer kartı: hazır ayar çipleri: seçili olan vurgulu, dokununca çalan yayına hemen uygulanır */
	private View eqCardContent(Context ctx, MainActivityDelegate a) {
		LinearLayout row = hrow(ctx);
		String cur = me.aap.fermata.media.engine.YoldaEq.current(ctx);
		for (String n : me.aap.fermata.media.engine.YoldaEq.names()) {
			TextView ch = chipBtn(ctx, n, v -> {
				me.aap.fermata.media.engine.YoldaEq.setCurrent(ctx, n);
				a.getMediaSessionCallback().yoldaEqChanged();
				YoldaStyle.toast(ctx, "Ses ayarı: " + n);
				refreshCard(YoldaDeck.EQ);
			});
			if (n.equals(cur)) {
				GradientDrawable sb = new GradientDrawable();
				sb.setCornerRadius(dp(999));
				sb.setColor(YoldaGlass.primary(ctx, 0xFFFFF4D6));
				YoldaGlass.paint(ch, sb);
				ch.setTextColor(YoldaGlass.primaryInk(ctx, 0xFF111827));
			}
			ch.setContentDescription("Ses ayarı " + n + (n.equals(cur) ? ", seçili" : ""));
			row.addView(ch, chipLp());
		}
		return scroll(ctx, row);
	}

	/** Akaryakıt kartı: üç fiyat çipi (dokun: o yakıtı seç) ve en yakın benzinlik */
	private View fuelCardContent(Context ctx, YoldaDeck.Card c) {
		YoldaFuel.Prices fp = YoldaFuel.cached(ctx);
		LinearLayout row = hrow(ctx);
		View gfu = glanceRow(ctx, YoldaDeck.FUEL, v -> open(c)); // seçili yakıt fiyatı büyük
		if (gfu != null) row.addView(gfu);
		if (fp != null) for (String ty : new String[]{"gasoline", "diesel", "lpg"}) {
			String ch = YoldaFuel.change(YoldaFuelLocal.change(ctx, ty, fp));
			row.addView(chipBtn(ctx, YoldaFuel.label(ty) + " " + YoldaFuel.money((double) YoldaFuelLocal.price(ctx, ty, fp)[0])
					+ (ch.isEmpty() ? "" : ("  " + ch)), v -> {
				YoldaFuel.setType(ctx, ty);
				refreshCard(YoldaDeck.FUEL);
			}), chipLp());
		}
		row.addView(chipBtn(ctx, "⛽ En yakın benzinlik", v -> NavFragment.navigateTo(ctx, "benzin istasyonu", false)), chipLp());
		return scroll(ctx, row);
	}

	/** Park kartı: buraya park ettim · aracıma git */
	private View parkCardContent(Context ctx) {
		LinearLayout row = hrow(ctx);
		double[] pk = YoldaRadar.park(ctx);
		long now = System.currentTimeMillis();
		if (pk != null) {
			String l2 = "";
			if (!Double.isNaN(YoldaRadar.lat)) {
				double m = YoldaRadarCore.dist(YoldaRadar.lat, YoldaRadar.lon, pk[0], pk[1]);
				l2 = YoldaDriveCore.distText(m) + " · yürüyerek " + YoldaCardStats.walkMin(m) + " dk";
			}
			row.addView(bigRow(ctx, spanUnits(YoldaCardStats.elapsed(now - (long) pk[2])), "park edeli", l2, 0xDDFFFFFF,
					v -> YoldaRadar.walkToPark(ctx)));
			YoldaNotes.Reminder pr = null;
			for (YoldaNotes.Reminder r : YoldaNotes.reminders(ctx))
				if (r.text().equals(YoldaAnswers.PARK_MSG)) pr = r;
			if (pr != null) { // kurulu: saatini göster, dokun → iptal
				String hm = new java.text.SimpleDateFormat("HH:mm", java.util.Locale.ROOT).format(new java.util.Date(pr.due()));
				TextView rc = chipBtn(ctx, "⏰ " + hm + " · iptal", v -> {
					YoldaAnswers.cancelReminder(ctx, YoldaAnswers.PARK_MSG);
					YoldaStyle.toast(ctx, "Park hatırlatması iptal edildi");
					refreshCard(YoldaDeck.PARK);
				});
				rc.setContentDescription("Park hatırlatması " + hm + ". İptal için dokun");
				row.addView(rc, chipLp());
			} else {
				for (int mn : new int[]{60, 120}) row.addView(chipBtn(ctx, "⏰ " + (mn / 60) + " sa sonra hatırlat", v -> {
					YoldaAnswers.remind(ctx, mn, "Park süren doluyor");
					YoldaStyle.toast(ctx, (mn / 60) + " saat sonra hatırlatılacak");
					refreshCard(YoldaDeck.PARK);
				}), chipLp());
			}
			row.addView(chipBtn(ctx, "Aracıma git", v -> YoldaRadar.walkToPark(ctx)), chipLp());
		}
		row.addView(chipBtn(ctx, "🅿 Buraya park ettim", v -> {
			YoldaStyle.toast(ctx, YoldaRadar.savePark(ctx) ? "Park yeri kaydedildi" : "Konum henüz bilinmiyor");
			refreshCard(YoldaDeck.PARK);
		}), chipLp());
		return scroll(ctx, row);
	}

	/** Yolculuklar kartı: son yolculuklar: dokun → o yolculuğun ayrıntısı */
	private View tripsCardContent(Context ctx, MainActivityDelegate a) {
		List<YoldaRadar.TripItem> tl = YoldaRadar.tripItems(ctx);
		LinearLayout row = hrow(ctx);
		if (!a.isCarActivity()) { // telefonda elle: Yolculuğu başlat / bitir (araçta bağlanınca kendiliğinden)
			boolean on = YoldaRadar.tripActive();
			row.addView(chipBtn(ctx, on ? String.format(new java.util.Locale("tr"), "■ Yolculuğu bitir · %.1f km",
					YoldaRadar.tripMeters() / 1000f) : "▶ Yolculuğu başlat", v -> {
				YoldaStyle.toast(ctx, on ? YoldaRadar.stopTripByHand(ctx) : YoldaRadar.startTripByHand(ctx));
				refreshCard(YoldaDeck.TRIPS);
			}), chipLp());
		}
		if (tl.isEmpty()) return (row.getChildCount() == 0) ? null : scroll(ctx, row);
		List<YoldaDriveCore.TripRec> recs = new ArrayList<>();
		for (YoldaRadar.TripItem ti : tl) recs.add(ti.rec());
		YoldaCardStats.Week wk = YoldaCardStats.week(recs, System.currentTimeMillis());
		if (wk.count() > 0) { // bu hafta: toplam büyük, yanında günlük çubuklar (dokun: geçmiş)
			View.OnClickListener all = v -> a.showFragment(R.id.yolda_trip_fragment);
			row.addView(bigRow(ctx, spanUnits(String.format(new java.util.Locale("tr"), "%.0f km", wk.meters() / 1000f)),
					"bu hafta · " + wk.count() + " yolculuk", YoldaCardStats.elapsed(wk.ms()) + " · ort. "
							+ YoldaCardStats.avgKmh(wk) + " km/s", 0xDDFFFFFF, all), 0);
			View bars = YoldaCardStats.weekBars(ctx, wk.dayMeters(), wk.today(), 0xFFA5B4FC);
			bars.setContentDescription("Haftalık sürüş çubukları");
			bars.setOnClickListener(all);
			LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(dp(140), dp(Math.min(56, fit().chipH())));
			blp.rightMargin = dp(16);
			row.addView(bars, 1, blp);
		}
		java.text.SimpleDateFormat df = new java.text.SimpleDateFormat("d MMM", new java.util.Locale("tr"));
		for (int i = 0; i < Math.min(wk.count() > 0 ? 2 : 4, tl.size()); i++) {
			YoldaRadar.TripItem ti = tl.get(i);
			int idx = i;
			String name = ti.route().isEmpty() ? df.format(new java.util.Date(ti.rec().startWall())) : ti.route();
			row.addView(chipBtn(ctx, name + " · " + String.format(new java.util.Locale("tr"), "%.0f km",
					ti.rec().meters() / 1000f), v -> {
				TripFragment.showIndex = idx;
				a.showFragment(R.id.yolda_trip_fragment);
			}), chipLp());
		}
		return scroll(ctx, row);
	}

	/** Eczane kartı: yıldızlı ilçe / iller: tek dokunuşla o yerin nöbetçileri */
	private View pharmacyCardContent(Context ctx, YoldaDeck.Card c) {
		LinearLayout row = hrow(ctx);
		YoldaPharmacy.Near pn = YoldaPharmacy.nearest(ctx); // son bakılan listenin en yakını (dokun: yol tarifi)
		View gph = (pn == null) ? null : glanceRow(ctx, YoldaDeck.PHARMACY, v -> NavFragment.navigateTo(ctx,
				String.format(java.util.Locale.ROOT, "%.6f,%.6f", pn.lat(), pn.lon()), false));
		if (gph != null) row.addView(gph);
		for (String s : YoldaPharmacy.stars(ctx, "ilce")) {
			int bar = s.indexOf('|'), sl = s.indexOf('/');
			if ((bar < 0) || (sl < 0) || (sl > bar) || (row.getChildCount() >= 5)) continue;
			String ilSlug = s.substring(0, sl);
			YoldaPharmacy.Place ilce = new YoldaPharmacy.Place(s.substring(sl + 1, bar), s.substring(bar + 1));
			row.addView(chipBtn(ctx, "★ " + ilce.name(), v -> {
				YoldaPharmacy.Place il = YoldaPharmacy.selectedIl(ctx);
				if ((il == null) || !il.slug().equals(ilSlug)) il = new YoldaPharmacy.Place(ilSlug,
						YoldaPharmacy.title(ilSlug));
				for (String x : YoldaPharmacy.stars(ctx, "il")) {
					YoldaPharmacy.Place p = YoldaPharmacy.Place.decode(x);
					if ((p != null) && p.slug().equals(ilSlug)) il = p;
				}
				YoldaPharmacy.select(ctx, il, ilce);
				open(c);
			}), chipLp());
		}
		for (String s : YoldaPharmacy.stars(ctx, "il")) {
			YoldaPharmacy.Place il = YoldaPharmacy.Place.decode(s);
			if ((il == null) || (row.getChildCount() >= 6)) continue;
			row.addView(chipBtn(ctx, "★ " + il.name(), v -> {
				YoldaPharmacy.select(ctx, il, null);
				open(c);
			}), chipLp());
		}
		if (row.getChildCount() == ((gph != null) ? 1 : 0)) row.addView(chipBtn(ctx, "Yakınımdaki nöbetçiler", v -> open(c)), chipLp());
		boolean anyStar = !YoldaPharmacy.stars(ctx, "ilce").isEmpty() || !YoldaPharmacy.stars(ctx, "il").isEmpty();
		return withActions(ctx, scroll(ctx, row), "Eczane yeri ekle (il / ilçe seç, yıldızla)", () -> open(c),
				anyStar ? "Yıldızlı eczane yerlerini düzenle" : null, anyStar ? () -> editPharmacyStars(ctx) : null);
	}

	/** Telefon / ekran yansıtma kartı. */
	private View phoneCardContent(Context ctx, YoldaDeck.Card c, MainActivityDelegate a, int tile) {
		LinearLayout row = hrow(ctx);
		java.util.List<String> miss = YoldaPhonePerms.missing(ctx);
		if (!miss.isEmpty()) {
			row.addView(chipBtn(ctx, "⚠ " + miss.size() + " izin eksik — kurulum", v ->
					YoldaSetupFragment.openPerms(a)), chipLp());
		}
		if (YoldaDeck.PHONE.equals(c.type())) { // telefondaki uygulamalar: ekle, düzenle, aç
			int at = labeledTile(tile);
			row.setGravity(Gravity.TOP);
			android.content.pm.PackageManager pm = ctx.getPackageManager();
			for (String pkg : phoneApps(ctx)) {
				CharSequence label;
				android.graphics.drawable.Drawable icon;
				try {
					android.content.pm.ApplicationInfo ai = pm.getApplicationInfo(pkg, 0);
					label = pm.getApplicationLabel(ai);
					icon = pm.getApplicationIcon(ai);
				} catch (Exception ex) {
					continue; // kaldırılmış uygulama
				}
				LinearLayout cell = new LinearLayout(ctx);
				cell.setOrientation(LinearLayout.VERTICAL);
				cell.setGravity(Gravity.CENTER_HORIZONTAL);
				ImageView iv = new ImageView(ctx);
				iv.setImageDrawable(icon);
				iv.setContentDescription(label);
				iv.setClickable(true);
				iv.setOnClickListener(v -> openPhoneApp(a, ctx, pkg, label));
				pressEffect(iv);
				cell.addView(iv, new LinearLayout.LayoutParams(at, at));
				TextView name = text(ctx, String.valueOf(label), 12, false, 0xE6FFFFFF);
				name.setSingleLine(true);
				name.setEllipsize(TextUtils.TruncateAt.END);
				name.setGravity(Gravity.CENTER);
				name.setMaxWidth(at + dp(12));
				cell.addView(name, new LinearLayout.LayoutParams(-2, -2));
				LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-2, -2);
				clp.rightMargin = dp(10);
				row.addView(cell, clp);
			}
			boolean anyApp = !phoneApps(ctx).isEmpty();
			return withActions(ctx, scroll(ctx, row), "Uygulama ekle", this::pickPhoneApp,
					anyApp ? "Uygulamaları düzenle" : null, anyApp ? this::editPhoneApps : null);
		}
		return row;
	}

	/** Ayarlar kartı. */
	private View settingsCardContent(Context ctx, MainActivityDelegate a) {
		LinearLayout row = hrow(ctx);
		row.addView(chipBtn(ctx, "Tema: " + YoldaStyle.label(ctx),
				v -> me.aap.fermata.ui.view.YoldaThemePicker.show(getActivityDelegate())), chipLp());
		boolean autoTheme = YoldaStyle.isAuto(ctx);
		row.addView(chipBtn(ctx, "Otomatik tema: " + (autoTheme ? "Açık" : "Kapalı"), v -> {
			YoldaStyle.setAuto(ctx, !autoTheme);
			adapter.notifyDataSetChanged();
		}), chipLp());
		boolean wake = YoldaWake.isEnabled(ctx);
		row.addView(chipBtn(ctx, "Merhaba Yolda: " + (wake ? "Açık" : "Kapalı"), v -> {
			YoldaWake.setEnabled(a, !wake);
			adapter.notifyDataSetChanged();
		}), chipLp());
		row.addView(chipBtn(ctx, "Telefon izinleri", v -> YoldaSetupFragment.openPerms(a)), chipLp());
		row.addView(chipBtn(ctx, "Video kalitesi: " + YoldaStyle.videoQualityLabel(YoldaStyle.videoQuality(ctx)), v -> {
			String q = YoldaStyle.nextVideoQuality(ctx);
			YoldaStyle.toast(ctx, "Video kalitesi: " + YoldaStyle.videoQualityLabel(q)
					+ ("auto".equals(q) ? " (mobil veride en çok 720p)" : ""));
			refreshCard(YoldaDeck.SETTINGS);
		}), chipLp());
		boolean auto = prefs(ctx).getBoolean("car_autoplay", true);
		row.addView(chipBtn(ctx, "Araçta otomatik çal: " + (auto ? "Açık" : "Kapalı"), v -> {
			prefs(ctx).edit().putBoolean("car_autoplay", !auto).apply();
			adapter.notifyDataSetChanged();
		}), chipLp());
		if (me.aap.fermata.BuildConfig.AUTO) {
			row.addView(chipBtn(ctx, YoldaCarOpen.label(ctx),
					v -> YoldaCarOpen.toggle(a, () -> refreshCard(YoldaDeck.SETTINGS))), chipLp());
		}
		boolean ads = prefs(ctx).getBoolean("adblock", true);
		row.addView(chipBtn(ctx, "Reklam engel: " + (ads ? "Açık" : "Kapalı"), v -> {
			prefs(ctx).edit().putBoolean("adblock", !ads).apply();
			adapter.notifyDataSetChanged();
		}), chipLp());
		return scroll(ctx, row);
	}

	/** Tek kanal kartı (kullanıcının eklediği TV / radyo kanalı): büyük logo. */
	private View channelCardContent(Context ctx, YoldaDeck.Card c, Fit fz) {
		LinearLayout row = hrow(ctx);
		row.setGravity(Gravity.START | Gravity.BOTTOM);
		View logo = imageTile(ctx, c.logo(), YoldaDeck.RADIO_STREAM.equals(c.type()) ? null : c.data(),
				dp(fz.logo()), true, null, v -> open(c));
		row.addView(logo, new LinearLayout.LayoutParams(dp(fz.logo()), dp(fz.logo())));
		return row;
	}

	/** Düzenle kipinde kartın altı: ◀ ▶ sırala, ✕ kaldır. */
	private View editBar(Context ctx, YoldaDeck.Card c, int pos) {
		// Ölçülürken eldeki genişliğe göre düğmeler küçülür: kartın iç genişliği tahminle bulunamıyor (dikey telefonda
		// sıra ~168 dp'ye sığmalı, 200 dp idi; "‹" solda, ev düğmesi sağda yarım kalıyordu)
		LinearLayout row = new LinearLayout(ctx) {
			@Override
			protected void onMeasure(int ws, int hs) {
				int n = getChildCount();
				if ((n > 0) && (MeasureSpec.getMode(ws) != MeasureSpec.UNSPECIFIED)) {
					int avail = MeasureSpec.getSize(ws) - getPaddingLeft() - getPaddingRight();
					int maxSz = 0, gaps = 0;
					for (int i = 0; i < n; i++) {
						LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) getChildAt(i).getLayoutParams();
						Object want = getChildAt(i).getTag(R.id.yolda_shrink_base);
						int w = (want instanceof Integer x) ? x : lp.width;
						if (!(want instanceof Integer)) getChildAt(i).setTag(R.id.yolda_shrink_base, w);
						maxSz = Math.max(maxSz, w);
						gaps += lp.leftMargin + lp.rightMargin;
					}
					if (((avail - gaps) / n) < dp(36)) { // çok dar: önce aralar daralır
						gaps = 0;
						for (int i = 0; i < n; i++) {
							LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) getChildAt(i).getLayoutParams();
							if (lp.leftMargin > 0) lp.leftMargin = dp(4);
							if (lp.rightMargin > 0) lp.rightMargin = dp(4);
							gaps += lp.leftMargin + lp.rightMargin;
						}
					}
					int sz = Math.max(dp(36), Math.min(maxSz, (avail - gaps) / n)); // 36 dp: en küçük dokunma alanı
					for (int i = 0; i < n; i++) {
						LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) getChildAt(i).getLayoutParams();
						lp.width = lp.height = sz;
					}
				}
				super.onMeasure(ws, hs);
			}
		};
		row.setOrientation(LinearLayout.HORIZONTAL);
		row.setGravity(Gravity.CENTER_VERTICAL);
		int eb = (cardH > 0) && fit().row() ? Math.min(44, fit().btn()) : 56;
		// dar kart (dikey telefon): 4 × 56 dp + aralar ≈ 266 dp, kartın içi ~216 dp; son düğme kesiliyordu
		if ((cardW > 0) && (Math.round(cardW / getResources().getDisplayMetrics().density) < 300)) eb = Math.min(eb, 44);
		// kart genişliği henüz bilinmiyorsa ekran genişliğinden: dört düğme + üç ara kartın içine sığsın (dikeyde
		// "‹" sol kenarda yarım kalıyordu)
		float dens = getResources().getDisplayMetrics().density;
		int wDp = (cardW > 0) ? Math.round(cardW / dens) : (YoldaStyle.widthDp(ctx) - 64);
		int inner = wDp - 48; // kartın iç boşlukları
		eb = Math.max(36, Math.min(eb, (inner - 3 * 8) / 4));
		row.setGravity(Gravity.CENTER);
		row.addView(roundButton(ctx, R.drawable.yi_left, "Sola taşı", v -> {
			int j = deck.move(pos, -1);
			afterChange(j);
		}), new LinearLayout.LayoutParams(dp(eb), dp(eb)));
		LinearLayout.LayoutParams mid = new LinearLayout.LayoutParams(dp(eb), dp(eb));
		mid.leftMargin = mid.rightMargin = dp((eb < 56) ? 8 : 14);
		row.addView(roundButton(ctx, R.drawable.yi_right, "Sağa taşı", v -> {
			int j = deck.move(pos, 1);
			afterChange(j);
		}), mid);
		LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(dp(eb), dp(eb));
		clp.rightMargin = dp((eb < 56) ? 8 : 14);
		row.addView(roundButton(ctx, R.drawable.yi_palette, "Rengi değiştir", v -> pickColor(c, pos)), clp);
		boolean isHome = c.key().equals(prefs(ctx).getString("home_card", null));
		ImageView hb = roundButton(ctx, R.drawable.yi_home_fill, isHome ? "Ana kart (kaldırmak için dokun)" : "Ana kart yap", v -> {
			if (isHome) {
				prefs(ctx).edit().remove("home_card").apply();
				YoldaStyle.toast(ctx, "Ana kart kaldırıldı");
				afterChange(pos);
			} else {
				setHomeCard(c, pos);
			}
		});
		hb.setAlpha(isHome ? 1f : 0.6f);
		LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(dp(eb), dp(eb)); // son düğme: sağ pay yok (ortalama kaymasın)
		row.addView(hb, hlp);
		return row;
	}

	/** Kartı kaldır (sağ üstteki ✕). */
	private void removeCard(YoldaDeck.Card c, int pos) {
		Context ctx = getContext();
		if ((ctx == null) || !deck.remove(pos)) return;
		if (!c.isBuiltIn()) stashRemoved(c); // kendi eklediğin kart da geri getirilebilsin
		YoldaStyle.toast(ctx, "Kaldırıldı: " + c.title() + " · ↺ ile geri getirebilirsin");
		afterChange(Math.max(0, pos - 1));
		updateRestoreBtn();
	}

	private void afterChange(int focus) {
		if (!isAdded() || (getContext() == null)) return;
		save();
		if ((adapter == null) || (list == null)) { // telefon görünümü: ızgarayı yeniden kur
			if (phoneBuilt) rebuildPhone();
			return;
		}
		adapter.notifyDataSetChanged();
		list.post(() -> {
			if (!isAdded()) return;
			((LinearLayoutManager) list.getLayoutManager()).scrollToPositionWithOffset(focus, 0);
			prefs(requireContext()).edit().putInt(PREF_POS, focus).apply();
			list.post(() -> {
				transform();
				updateDots();
			});
		});
	}

	// ---- kartı açma ----

	void open(YoldaDeck.Card c) {
		YoldaStyle.haptic(list);
		MainActivityDelegate a = getActivityDelegate();
		Context ctx = requireContext();
		switch (c.type()) {
			case YoldaDeck.YOUTUBE -> a.showFragment(R.id.yolda_youtube);
			case YoldaDeck.MUSIC -> a.showFragment(R.id.yolda_music);
			case YoldaDeck.TV -> ChannelsFragment.openSegment(a, false);
			case YoldaDeck.RADIO -> ChannelsFragment.openSegment(a, true);
			case YoldaDeck.NAV -> {
				if (YoldaMapsNav.guide() != null) { // yol tarifi sürüyor: kart Maps'in kısayolu
					YoldaMapsNav.openMaps(a);
					return;
				}
				// Araçta: doğrudan Android Auto'nun haritası (Yolda içinde seçildiyse ya da açılamazsa navigasyon ekranı)
				// Her zaman önce Yolda'nın navigasyon ekranı: araç başka uygulamaya geçişi sessizce yok sayabiliyor
				// (önceden "açıldı" sanılıp hiçbir şey görünmüyordu). Rota oradan telefondaki haritada başlar.
				a.showFragment(R.id.yolda_nav_fragment);
			}
			case YoldaDeck.RESUME -> { // karta dokununca kaldığı yerden çalar; geçmişin tamamı karttaki "Tümünü gör"de
				if (lastItem != null) playItem(a, lastItem);
				else {
					List<YtMusic.Track> rec = MusicFragment.recent(ctx);
					if (!rec.isEmpty()) MusicFragment.playTracks(a, rec, 0);
					else a.showFragment(R.id.yolda_history_fragment);
				}
			}
			case YoldaDeck.FAVS, YoldaDeck.QUICKMSG, YoldaDeck.CARCARE, YoldaDeck.PODCAST, YoldaDeck.SPORTS, YoldaDeck.QUAKE,
					 YoldaDeck.MEDIA, YoldaDeck.CALENDAR -> page(c.type()); // açılır pencere değil, kendi sayfası
			case YoldaDeck.PHARMACY -> a.showFragment(R.id.yolda_pharmacy_fragment);
			case YoldaDeck.CALLS -> {
				a.showFragment(R.id.yolda_contacts_fragment); // kendi sayfası: kişiler, ekle, düzenle
			}
			case YoldaDeck.RADAR -> a.showFragment(R.id.yolda_radar_fragment);
			case YoldaDeck.PARK -> a.showFragment(R.id.yolda_park_fragment);
			case YoldaDeck.GAME -> YoldaGame.open(a);
			case YoldaDeck.FUEL -> a.showFragment(R.id.yolda_fuel_fragment);
			case YoldaDeck.EQ -> a.showFragment(R.id.yolda_eq_fragment); // kendi sayfası: hazır ayarlar ve bant ayarları
			case YoldaDeck.STATUS -> a.showFragment(R.id.yolda_status_fragment);
			case YoldaDeck.NOTES -> a.showFragment(R.id.yolda_notes_fragment);
			case YoldaDeck.TRAFFIC -> NavFragment.openTraffic(a, trafficTo(ctx)); // seçili harita: Yolda ya da Google
			case YoldaDeck.CHARGER -> {
				NearbyFragment.mode = NearbyFragment.CHARGER;
				a.showFragment(R.id.yolda_nearby_fragment);
			}
			case YoldaDeck.FX, YoldaDeck.PRAYER, YoldaDeck.NEWS -> {
				InfoFragment.mode = c.type(); // fx / prayer / news
				a.showFragment(R.id.yolda_info_fragment);
			}
			case YoldaDeck.TRIPS -> {
				TripFragment.showIndex = 0;
				a.showFragment(R.id.yolda_trip_fragment);
			}
			case YoldaDeck.WEATHER -> a.showFragment(R.id.yolda_weather_fragment); // uygulama içi ekran
			case YoldaDeck.PHONE, YoldaDeck.MIRROR -> openPhoneScreen(a, ctx);
			case YoldaDeck.WEB -> {
				YoldaStyle.webNoToolbar = false; // genel tarayıcı: adres çubuğu görünsün
				a.showFragment(R.id.web_browser_fragment);
				a.postBroadcastEvent(me.aap.utils.ui.activity.ActivityListener.FRAGMENT_CHANGED);
			}
			case YoldaDeck.SETTINGS -> a.showFragment(R.id.yolda_menu_fragment);
			case YoldaDeck.ADD -> showAddMenu();
			default -> openFavorite(a, c);
		}
	}

	/**
	 * Tarayıcı kartının arama çubuğu: tarayıcıyı açar, adres kutusu hemen yazmaya hazır gelir (klavye açık,
	 * eski adres seçili); yazılan adres ya da aranan söz Git / Ara ile açılır.
	 */
	static void openWebSearch(MainActivityDelegate a) {
		YoldaStyle.webNoToolbar = false;
		Object f = a.showFragment(R.id.web_browser_fragment);
		a.postBroadcastEvent(me.aap.utils.ui.activity.ActivityListener.FRAGMENT_CHANGED);
		if (f != null) me.aap.utils.app.App.get().getHandler().postDelayed(() -> {
			try {
				f.getClass().getMethod("yoldaSearch").invoke(f);
			} catch (Throwable ex) {
				Log.e(ex, "Tarayıcı adres kutusu");
			}
		}, 250);
	}

	/** Favori / kanal kartını aç (Merhaba Yolda "favorilerimden … aç" da kullanır). @return açılabilen türdeyse true. */
	public static boolean openFavorite(MainActivityDelegate a, YoldaDeck.Card c) {
		Context ctx = a.getContext();
		switch (c.type()) {
			case YoldaDeck.TV_CHANNEL, YoldaDeck.RADIO_CHANNEL -> a.getLib().getItem(c.data()).main().onCompletion((i, err) -> {
				if (i instanceof MediaLib.PlayableItem pi) {
					a.getBody().playItem(pi);
					if (!pi.isVideo()) YoldaNowPlaying.show(a);
				} else {
					me.aap.fermata.ui.view.YoldaStyle.toast(ctx, "Kanal bulunamadı: " + c.title());
				}
			});
			case YoldaDeck.RADIO_STREAM -> {
				a.getMediaServiceBinder().playItem(YoldaStreamItem.create(a.getLib(), c.data(), c.title(), c.logo(), "Radyo"));
				YoldaNowPlaying.show(a);
			}
			case YoldaDeck.YT_CHANNEL -> YoutubeHomeFragment.searchFor(a, c.data());
			case YoldaDeck.URL -> HomeFragment.openWeb(a, c.data());
			case YoldaFavs.SONG -> {
				YtMusic.Track tr = YoldaFavs.songOf(c.data());
				if (tr != null) MusicFragment.playTracks(a, List.of(tr), 0);
				else me.aap.fermata.ui.view.YoldaStyle.toast(ctx, "Şarkı açılamadı");
			}
			case YoldaFavs.MUSIC_QUERY -> MusicFragment.playQuery(a, c.data());
			default -> {
				return false;
			}
		}
		return true;
	}

	// ---- favoriler: kanal, radyo, YouTube kanalı, şarkı, web sayfası bir arada ----

	private String favSubtitle() {
		int n = (getContext() != null) ? YoldaFavs.load(requireContext()).size() : 0;
		return (n == 0) ? "Kanal, radyo, YouTube kanalı, şarkı ya da web sayfası ekle"
				: n + " favori · basılı tutarak çıkar";
	}

	/** Kart ekleme akışları favorilere mi ekliyor (yoksa desteye kart mı). */
	private boolean addToFavs;

	/** Ekleme akışlarının ortak sonu: desteye kart ya da favori. */
	private void addEntry(String type, String title, String data, @Nullable String logo) {
		if (addToFavs) {
			addToFavs = false;
			boolean fresh = YoldaFavs.add(requireContext(), type, title, data, logo);
			me.aap.fermata.ui.view.YoldaStyle.toast(requireContext(), fresh ? "★ Favorilere eklendi: " + title : "Zaten favorilerde: " + title);
			refreshCard(YoldaDeck.FAVS);
		} else {
			afterChange(deck.add(type, title, data, logo));
		}
	}

	@DrawableRes
	static int favIcon(String type) {
		return switch (type) {
			case YoldaDeck.TV_CHANNEL -> R.drawable.yi_tv;
			case YoldaDeck.RADIO_CHANNEL, YoldaDeck.RADIO_STREAM -> R.drawable.yi_live;
			case YoldaDeck.YT_CHANNEL -> R.drawable.yi_youtube;
			case YoldaFavs.SONG, YoldaFavs.MUSIC_QUERY -> R.drawable.yi_music;
			default -> R.drawable.yi_globe;
		};
	}

	static String favKind(String type) {
		return switch (type) {
			case YoldaDeck.TV_CHANNEL -> "TV kanalı";
			case YoldaDeck.RADIO_CHANNEL, YoldaDeck.RADIO_STREAM -> "Radyo";
			case YoldaDeck.YT_CHANNEL -> "YouTube kanalı";
			case YoldaFavs.SONG -> "Şarkı";
			case YoldaFavs.MUSIC_QUERY -> "Müzik";
			default -> "Web sayfası";
		};
	}

	/** Kartın altı: favori kutucukları (dokun: çal / aç, basılı tut: çıkar) ve sonda "Ekle". */
	private View favRow(Context ctx, MainActivityDelegate a, int tile) {
		LinearLayout row = hrow(ctx);
		for (YoldaDeck.Card f : YoldaFavs.load(ctx)) {
			boolean ch = YoldaDeck.TV_CHANNEL.equals(f.type()) || YoldaDeck.RADIO_CHANNEL.equals(f.type());
			String pic = ((f.logo() != null) && !f.logo().isEmpty()) ? f.logo() : null;
			FrameLayout plate = (FrameLayout) imageTile(ctx, pic, ch ? f.data() : null, tile, ch,
					favKind(f.type()) + ": " + f.title(), v -> open(f));
			ImageView ph = (ImageView) plate.getChildAt(0);
			ph.setImageResource(favIcon(f.type())); // logo gelene kadar türünün simgesi
			plate.setOnLongClickListener(v -> {
				YoldaFavs.remove(ctx, f.key());
				YoldaStyle.toast(ctx, "Favorilerden çıkarıldı: " + f.title());
				refreshCard(YoldaDeck.FAVS);
				return true;
			});
			LinearLayout cell = new LinearLayout(ctx);
			cell.setOrientation(LinearLayout.VERTICAL);
			cell.setGravity(Gravity.CENTER_HORIZONTAL);
			cell.addView(plate, new LinearLayout.LayoutParams(tile, tile));
			TextView name = text(ctx, f.title(), 12, false, 0xE6FFFFFF);
			name.setSingleLine(true);
			name.setEllipsize(TextUtils.TruncateAt.END);
			name.setGravity(Gravity.CENTER);
			name.setMaxWidth(tile + dp(8));
			cell.addView(name, new LinearLayout.LayoutParams(-2, -2));
			LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-2, -2);
			clp.rightMargin = dp(10);
			row.addView(cell, clp);
		}
		boolean any = !YoldaFavs.load(ctx).isEmpty();
		return withActions(ctx, scroll(ctx, row), "Favori ekle", this::showFavAddMenu,
				any ? "Favorileri düzenle" : null, any ? () -> edit(YoldaDeck.FAVS) : null);
	}

	/** Merhaba Yolda "favorileri aç". */
	public void openFavorites() {
		if (isAdded()) page(YoldaDeck.FAVS);
	}

	/** Panel başlığındaki yuvarlak simge (＋ ✎ ✕): hepsi 48 dp, aralarında eşit 8 dp (✕'te pay yoktu, aralık eşit değildi). */
	private LinearLayout.LayoutParams overlayHeadLp() {
		LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(48), dp(48));
		lp.leftMargin = dp(8);
		return lp;
	}

	/** Favoriye ne eklenecek: çalan, TV, radyo, YouTube kanalı, şarkı / sanatçı, web sayfası. */
	void showFavAddMenu() {
		MainActivityDelegate a = getActivityDelegate();
		List<Row> rows = new ArrayList<>();
		MediaLib.PlayableItem cur = a.getCurrentPlayable();
		String[] e = YoldaFavs.entryOf(cur);
		if (e != null) {
			rows.add(new Row("Şu an çalanı ekle", e[1], e[3], favIcon(e[0]), () -> {
				addToFavs = true;
				addEntry(e[0], e[1], e[2], e[3]);
			}));
		}
		rows.add(new Row("TV kanalı", "Listeden seç", null, R.drawable.yi_tv, () -> {
			addToFavs = true;
			addTvChannel();
		}));
		rows.add(new Row("Radyo", "Listeden seç ya da internette ara", null, R.drawable.yi_live, () -> {
			addToFavs = true;
			addRadio();
		}));
		rows.add(new Row("YouTube kanalı", "Kanal ya da konu adı", null, R.drawable.yi_youtube, () -> {
			addToFavs = true;
			addYoutube();
		}));
		rows.add(new Row("Şarkı ya da sanatçı", "Adını yaz ya da söyle", null, R.drawable.yi_music, () -> {
			addToFavs = true;
			askText("Favori müzik", "Şarkı ya da sanatçı (ör. Sezen Aksu)", s -> addEntry(YoldaFavs.MUSIC_QUERY, s, s, null));
		}));
		rows.add(new Row("Web sayfası", "Bir adres", null, R.drawable.yi_globe, () -> {
			addToFavs = true;
			addWeb();
		}));
		showPicker("Favori ekle", rows, null);
	}

	/**
	 * Telefon ekranını araçta aç. İzin eksikse sessizce takılmasın: telefondaysa kurulum ekranı, araçtaysa
	 * hangi iznin nereden verileceği söylenir.
	 */
	private void openPhoneScreen(MainActivityDelegate a, Context ctx) {
		java.util.List<String> miss = YoldaPhonePerms.missing(ctx);
		if (!miss.isEmpty()) {
			YoldaLog.add("Telefon ekranı: eksik izinler " + miss);
			if (a.isCarActivity()) {
				UiUtils.showAlert(ctx, "Telefon ekranı için telefonda şu izinler gerekiyor:\n• " + String.join("\n• ", miss)
						+ "\n\nTelefonda Yolda V2'yi aç → Ayarlar kartı → Telefon izinleri. Araç bağlıyken bu pencereler açılamıyor.");
			} else {
				YoldaSetupFragment.openPerms(a);
			}
			return;
		}
		HomeFragment.phone(ctx);
	}

	// ---- telefon kartı: telefondaki uygulamalar ----

	private static final String PREF_PHONE_APPS = "phone_apps";

	static List<String> phoneApps(Context ctx) {
		String s = ctx.getApplicationContext().getSharedPreferences(YoldaStyle.PREFS, Context.MODE_PRIVATE)
				.getString(PREF_PHONE_APPS, "");
		List<String> l = new ArrayList<>();
		for (String p : s.split(",")) if (!p.trim().isEmpty()) l.add(p.trim());
		return l;
	}

	static void savePhoneApps(Context ctx, List<String> l) {
		ctx.getApplicationContext().getSharedPreferences(YoldaStyle.PREFS, Context.MODE_PRIVATE).edit()
				.putString(PREF_PHONE_APPS, String.join(",", l)).apply();
	}

	/**
	 * Uygulamayı telefonda açar; araçtaysa telefon ekranı da Yolda'da açılır (uygulama araçta kullanılır).
	 * Araçta sıra önemli: Yolda telefonda arka planda olduğundan Android başka uygulamayı açmayı ancak
	 * "Diğer uygulamaların üzerinde göster" izniyle bırakır (yoksa WhatsApp vb. sessizce açılmıyordu). Önce izinler
	 * denetlenir, sonra telefon ekranı açılır, en son uygulama (yansıtma başlamışken öne gelsin).
	 */
	private void openPhoneApp(MainActivityDelegate a, Context ctx, String pkg, CharSequence label) {
		YoldaStyle.haptic(list);
		Intent i = ctx.getPackageManager().getLaunchIntentForPackage(pkg);
		if (i == null) {
			YoldaStyle.toast(ctx, label + " açılamadı (telefonda kurulu değil ya da açılış ekranı yok)");
			return;
		}
		if (a.isCarActivity()) {
			java.util.List<String> miss = YoldaPhonePerms.missing(ctx);
			if (!miss.isEmpty()) { // izin yoksa Android uygulamayı açtırmaz: nedenini söyle
				YoldaLog.add("Telefon uygulaması açılamaz (" + label + "): eksik izinler " + miss);
				openPhoneScreen(a, ctx);
				return;
			}
			openPhoneScreen(a, ctx); // önce telefon ekranı araçta
			me.aap.utils.app.App.get().getHandler().postDelayed(() -> launch(ctx, i, label), 900);
			return;
		}
		launch(ctx, i, label);
	}

	private static void launch(Context ctx, Intent i, CharSequence label) {
		try {
			ctx.getApplicationContext().startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
					| Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED));
			YoldaLog.add("Telefon uygulaması açıldı: " + label + (YoldaPhonePerms.overlay(ctx) ? "" : " (üstte gösterme izni yok)"));
		} catch (Exception ex) {
			YoldaLog.add("Telefon uygulaması açılamadı: " + label + " · " + ex);
			YoldaStyle.toast(ctx, label + " açılamadı");
		}
	}

	/** Telefondaki uygulamalardan seç (eklenmiş olanlar listede yok). */
	private void pickPhoneApp() {
		Context ctx = requireContext();
		FrameLayout panel = openOverlay(ctx, "Uygulama ekle");
		LinearLayout box = (LinearLayout) panel.getChildAt(0);
		ScrollView sv = new ScrollView(ctx);
		LinearLayout lst = new LinearLayout(ctx);
		lst.setOrientation(LinearLayout.VERTICAL);
		sv.addView(lst, new ScrollView.LayoutParams(-1, -2));
		LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(-1, 0, 1f);
		slp.topMargin = dp(8);
		box.addView(sv, slp);
		android.content.pm.PackageManager pm = ctx.getPackageManager();
		Intent main = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
		List<android.content.pm.ResolveInfo> apps = new ArrayList<>(pm.queryIntentActivities(main, 0));
		apps.sort((x, y) -> String.valueOf(x.loadLabel(pm)).compareToIgnoreCase(String.valueOf(y.loadLabel(pm))));
		List<String> have = phoneApps(ctx);
		java.util.Set<String> seen = new java.util.HashSet<>();
		for (android.content.pm.ResolveInfo ri : apps) {
			String pkg = ri.activityInfo.packageName;
			if (pkg.equals(ctx.getPackageName()) || have.contains(pkg) || !seen.add(pkg)) continue;
			LinearLayout r = hrow(ctx);
			r.setPadding(dp(6), dp(6), dp(6), dp(6));
			r.setMinimumHeight(dp(56));
			r.setClickable(true);
			ImageView iv = new ImageView(ctx);
			iv.setImageDrawable(ri.loadIcon(pm));
			r.addView(iv, new LinearLayout.LayoutParams(dp(40), dp(40)));
			TextView n = text(ctx, String.valueOf(ri.loadLabel(pm)), 17, true, t.ink);
			n.setSingleLine(true);
			n.setEllipsize(TextUtils.TruncateAt.END);
			n.setPadding(dp(14), 0, 0, 0);
			r.addView(n, new LinearLayout.LayoutParams(0, -2, 1f));
			r.setContentDescription("Ekle: " + ri.loadLabel(pm));
			r.setOnClickListener(v -> {
				List<String> l = phoneApps(ctx);
				if (!l.contains(pkg)) l.add(pkg);
				savePhoneApps(ctx, l);
				closeOverlay();
				refreshCard(YoldaDeck.PHONE);
				YoldaStyle.toast(ctx, "Telefon kartına eklendi: " + ri.loadLabel(pm));
			});
			lst.addView(r, new LinearLayout.LayoutParams(-1, -2));
		}
	}

	/** Telefon kartındaki uygulamaları düzenle: sürükle ya da ▲ ▼ ile sırala, ✕ kaldır. */
	private void editPhoneApps() {
		Context ctx = requireContext();
		List<String> work = phoneApps(ctx);
		if (work.isEmpty()) return;
		android.content.pm.PackageManager pm = ctx.getPackageManager();
		java.util.function.Function<String, String> label = pkg -> {
			try {
				return String.valueOf(pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)));
			} catch (Exception ex) {
				return pkg;
			}
		};
		orderEditor(ctx, "Uygulamaları düzenle", "kartta bu sırayla", work, label, l -> {
			savePhoneApps(ctx, new ArrayList<>(l));
			refreshCard(YoldaDeck.PHONE);
		}, x -> true);
	}

	// ---- ekleme ----

	private void showAddMenu() {
		addToFavs = false;
		List<Row> rows = new ArrayList<>();
		rows.add(new Row("TV kanalı", "Listeden bir kanal seç", null, R.drawable.yi_tv, this::addTvChannel));
		rows.add(new Row("Radyo kanalı", "Listeden seç ya da internette ara", null, R.drawable.yi_live, this::addRadio));
		rows.add(new Row("YouTube kanalı", "Kanal ya da konu adı", null, R.drawable.yi_youtube, this::addYoutube));
		rows.add(new Row("Web sayfası", "Bir adres", null, R.drawable.yi_globe, this::addWeb));
		addRestoreRows(rows);
		if (phoneBuilt) for (YoldaDeck.Card hc : phoneHiddenCards(requireContext())) // telefonda gizlenenler
			rows.add(new Row(hc.title(), "Telefonda gizli · geri getir", null, R.drawable.yi_add,
					() -> unhidePhoneCard(requireContext(), hc)));
		rows.add(new Row("Kartları düzenle", "Sırala ya da kaldır", null, R.drawable.yi_edit, () -> setEditing(true)));
		rows.add(new Row("Desteyi varsayılana döndür", "Eklenen kartlar silinir", null, R.drawable.yi_close, () -> {
			deck.reset();
			afterChange(0);
		}));
		showPicker("Kart ekle", rows, null);
	}

	private void addTvChannel() {
		List<Row> rows = new ArrayList<>();
		for (MediaLib.PlayableItem pi : tvChannels) {
			rows.add(new Row(pi.getName(), groupOf(pi), null, R.drawable.yi_tv,
					() -> addEntry(YoldaDeck.TV_CHANNEL, pi.getName(), pi.getId(), null), pi));
		}
		if (rows.isEmpty()) me.aap.fermata.ui.view.YoldaStyle.toast(requireContext(), "Kanal listesi henüz yüklenmedi");
		else showPicker("TV kanalı ekle", rows, null);
	}

	private void addRadio() {
		List<Row> rows = new ArrayList<>();
		for (MediaLib.PlayableItem pi : radioChannels) {
			rows.add(new Row(pi.getName(), "Yolda listesi", null, R.drawable.yi_live,
					() -> addEntry(YoldaDeck.RADIO_CHANNEL, pi.getName(), pi.getId(), null), pi));
		}
		showPicker("Radyo ekle", rows, q -> RadioBrowser.search(q));
		// Türkiye'deki tüm çalışan istasyonlar: tür ve şehir süzgeçleriyle listenin altına
		setStatus("Türkiye istasyonları yükleniyor…");
		RadioBrowser.allTurkey().main().onCompletion((l, err) -> {
			if ((overlay == null) || (pickerRows == null)) return;
			if ((l == null) || l.isEmpty()) {
				setStatus("Radyo dizinine ulaşılamadı; adla arayabilirsin");
				return;
			}
			allStations = l;
			addRadioFilters(rows.size());
			applyRadioFilter(rows.size(), null, null);
		});
	}

	/** Radyo ekleme listesindeki tüm Türkiye istasyonları (süzgeç için). */
	private List<RadioBrowser.Station> allStations = new ArrayList<>();
	private static final int RADIO_SHOW_MAX = 150;

	/** Tür ve şehir çipleri: kaydırılabilir iki satır, listenin üstünde. */
	private void addRadioFilters(int keep) {
		if ((overlay == null) || (pickerRows == null)) return;
		Context ctx = requireContext();
		LinearLayout box = (LinearLayout) ((ViewGroup) pickerRows.getParent()).getParent();
		int at = box.indexOfChild((View) pickerRows.getParent());
		String[] sel = new String[2]; // [tür, şehir]
		java.util.List<TextView> chips = new ArrayList<>();
		Runnable[] paint = new Runnable[1];
		java.util.function.BiFunction<String, Integer, TextView> chip = (label, slot) -> {
			TextView c = chipBtn(ctx, label, null);
			c.setOnClickListener(v -> {
				String val = label.equals("Tümü") || label.equals("Her şehir") ? null : label;
				sel[slot] = (val != null) && val.equals(sel[slot]) ? null : val;
				paint[0].run();
				applyRadioFilter(keep, sel[0], sel[1]);
			});
			c.setTag(R.id.yolda_chip_slot, slot);
			chips.add(c);
			return c;
		};
		paint[0] = () -> {
			for (TextView c : chips) {
				int slot = (Integer) c.getTag(R.id.yolda_chip_slot);
				String lb = c.getText().toString();
				boolean on = (sel[slot] == null) ? (lb.equals("Tümü") || lb.equals("Her şehir")) : lb.equals(sel[slot]);
				GradientDrawable b = new GradientDrawable();
				b.setCornerRadius(dp(999));
				b.setColor(on ? YoldaGlass.primary(ctx, 0xFFFFF4D6) : 0x33FFFFFF);
				YoldaGlass.paint(c, b);
				c.setTextColor(on ? YoldaGlass.primaryInk(ctx, 0xFF111827) : t.ink);
			}
		};
		LinearLayout g = hrow(ctx);
		g.addView(chip.apply("Tümü", 0), chipLp());
		for (String[] gr : RadioBrowser.GENRES) g.addView(chip.apply(gr[0], 0), chipLp());
		LinearLayout c = hrow(ctx);
		c.addView(chip.apply("Her şehir", 1), chipLp());
		for (String city : RadioBrowser.cities(allStations, 12)) c.addView(chip.apply(city, 1), chipLp());
		for (LinearLayout r : new LinearLayout[]{g, c}) {
			android.widget.HorizontalScrollView hs = new android.widget.HorizontalScrollView(ctx);
			hs.setHorizontalScrollBarEnabled(false);
			hs.addView(r);
			hs.setPadding(0, dp(4), 0, dp(4));
			box.addView(hs, at++, new LinearLayout.LayoutParams(-1, -2));
		}
		paint[0].run();
	}

	/** Süzgece uyan istasyonları göster (Yolda listesindeki ilk {@code keep} satır yerinde kalır). */
	private void applyRadioFilter(int keep, @Nullable String genre, @Nullable String city) {
		if ((overlay == null) || (pickerRows == null)) return;
		while (pickerRows.getChildCount() > keep) pickerRows.removeViewAt(keep);
		String[] gr = null;
		if (genre != null) for (String[] x : RadioBrowser.GENRES) if (x[0].equals(genre)) gr = x;
		List<RadioBrowser.Station> out = new ArrayList<>();
		for (RadioBrowser.Station s : allStations) {
			if ((gr != null) && !RadioBrowser.matchesGenre(s, gr)) continue;
			if ((city != null) && !RadioBrowser.matchesCity(s, city)) continue;
			out.add(s);
		}
		int total = out.size();
		if (total > RADIO_SHOW_MAX) out = out.subList(0, RADIO_SHOW_MAX);
		setStatus((total == 0) ? "Bu süzgeçte istasyon yok"
				: (total > RADIO_SHOW_MAX) ? (total + " istasyon · en çok dinlenen " + RADIO_SHOW_MAX + " gösteriliyor")
				: (total + " istasyon"));
		appendStations(out);
	}

	private void addYoutube() {
		askText("YouTube kanalı ekle", "Kanal ya da konu adı (ör. Habertürk)",
				s -> addEntry(YoldaDeck.YT_CHANNEL, s, s, null));
	}

	private void addWeb() {
		askText("Web sayfası ekle", "Adres (ör. sozcu.com.tr)", s -> {
			if (!s.contains(".") && !s.contains("://")) { // adres değil, ad: Google'da aransın (açılmayan sayfa eklenmesin)
				addEntry(YoldaDeck.URL, s, HomeFragment.searchUrl(s), null);
				return;
			}
			String url = s.contains("://") ? s : ("https://" + s.replace(" ", ""));
			String name = android.net.Uri.parse(url).getHost();
			if (name == null) name = s;
			if (name.startsWith("www.")) name = name.substring(4);
			addEntry(YoldaDeck.URL, name, url, null);
		});
	}

	// ---- seçim ve metin pencereleri (kartın içinde, cam panel) ----

	private record Row(String name, String sub, @Nullable String logo, @DrawableRes int icon, Runnable action,
										 @Nullable MediaLib.PlayableItem item) {
		Row(String name, String sub, @Nullable String logo, @DrawableRes int icon, Runnable action) {
			this(name, sub, logo, icon, action, null);
		}
	}

	@Nullable
	private LinearLayout pickerRows;

	private void showPicker(String title, List<Row> rows,
													@Nullable java.util.function.Function<String, me.aap.utils.async.FutureSupplier<List<RadioBrowser.Station>>> search) {
		Context ctx = requireContext();
		FrameLayout panel = openOverlay(ctx, title, true);
		LinearLayout box = (LinearLayout) panel.getChildAt(0);
		if (search != null) {
			LinearLayout sr = new LinearLayout(ctx);
			sr.setOrientation(LinearLayout.HORIZONTAL);
			sr.setGravity(Gravity.CENTER_VERTICAL);
			EditText q = input(ctx, "İstasyon adı (internette ara)");
			sr.addView(q, new LinearLayout.LayoutParams(0, dp(52), 1f));
			Runnable go = () -> {
				String s = q.getText().toString().trim();
				if (s.isEmpty()) return;
				setStatus("Aranıyor…");
				search.apply(s).main().onCompletion((l, err) -> {
					if (overlay == null) return;
					if (pickerRows != null) pickerRows.removeAllViews();
					if ((l == null) || l.isEmpty()) {
						setStatus((err != null) ? "Radyo dizinine ulaşılamadı" : "Sonuç yok");
						return;
					}
					setStatus("");
					appendStations(l);
				});
			};
			q.setOnEditorActionListener((v, id, ev) -> {
				go.run();
				return true;
			});
			LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(dp(52), dp(52));
			mlp.leftMargin = dp(8);
			me.aap.fermata.ui.view.YoldaSearchMic.skip(q); // yanında kendi mikrofon düğmesi var
			sr.addView(roundButton(ctx, R.drawable.yi_mic, "Sesle söyle", v -> dictate(q, go)), mlp);
			sr.addView(roundButton(ctx, R.drawable.yi_search, "Ara", v -> go.run()), mlp);
			box.addView(sr, new LinearLayout.LayoutParams(-1, -2));
		}
		TextView st = text(ctx, "", 14, false, t.muted);
		st.setTag("status");
		st.setPadding(dp(4), dp(6), 0, dp(2));
		box.addView(st);
		ScrollView sv = new ScrollView(ctx);
		pickerRows = new LinearLayout(ctx);
		pickerRows.setOrientation(LinearLayout.VERTICAL);
		LinearLayout pr = pickerRows;
		pr.setPadding(dp(14), dp(2), dp(14), dp(2));
		pr.setOnHierarchyChangeListener(new ViewGroup.OnHierarchyChangeListener() { // tek cam liste; boşken zeminsiz
			@Override
			public void onChildViewAdded(View parent, View child) {
				pr.setBackground(YoldaStyle.glass(ctx, t, 20));
			}

			@Override
			public void onChildViewRemoved(View parent, View child) {
				if (pr.getChildCount() <= 1) pr.setBackground(null);
			}
		});
		sv.setVerticalScrollBarEnabled(false);
		sv.addView(pickerRows);
		box.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1f));
		for (Row r : rows) pickerRows.addView(row(ctx, r));
	}

	private void setStatus(String s) {
		if (overlay == null) return;
		View v = overlay.findViewWithTag("status");
		if (v instanceof TextView tv) tv.setText(s);
	}

	private void appendStations(List<RadioBrowser.Station> l) {
		if ((pickerRows == null) || (overlay == null)) return;
		Context ctx = requireContext();
		for (RadioBrowser.Station s : l) {
			String sub = s.sub();
			pickerRows.addView(row(ctx, new Row(s.name(), sub, s.logo(), R.drawable.yi_live,
					() -> addEntry(YoldaDeck.RADIO_STREAM, s.name(), s.url(), s.logo()))));
		}
	}

	private View row(Context ctx, Row r) {
		LinearLayout v = new LinearLayout(ctx);
		v.setOrientation(LinearLayout.HORIZONTAL);
		v.setGravity(Gravity.CENTER_VERTICAL);
		v.setPadding(0, dp(8), 0, dp(8));
		v.setMinimumHeight(dp(64));
		v.setClickable(true);
		v.setFocusable(true);
		v.setContentDescription(r.name() + (r.sub().isEmpty() ? "" : (", " + r.sub())));
		v.setOnClickListener(x -> {
			YoldaStyle.haptic(x);
			closeOverlay();
			r.action().run();
		});
		boolean pic = (r.logo() != null) || (r.item() != null);
		int acc = t.accent | 0xFF000000;
		FrameLayout plate = new FrameLayout(ctx);
		GradientDrawable pb = new GradientDrawable();
		pb.setCornerRadius(dp(12));
		pb.setColor(pic ? 0xF2FFFFFF : ((acc & 0x00FFFFFF) | 0x2E000000));
		YoldaGlass.paintSoft(plate, pb);
		ImageView ic = new ImageView(ctx);
		ic.setImageResource(r.icon());
		ic.setImageTintList(ColorStateList.valueOf(pic ? 0x55000000 : acc));
		int ip = dp(9);
		ic.setPadding(ip, ip, ip, ip);
		plate.addView(ic, new FrameLayout.LayoutParams(-1, -1));
		ImageView logo = new ImageView(ctx);
		logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
		logo.setPadding(dp(4), dp(4), dp(4), dp(4));
		plate.addView(logo, new FrameLayout.LayoutParams(-1, -1));
		v.addView(plate, new LinearLayout.LayoutParams(dp(48), dp(48)));
		if (r.logo() != null) loadUrl(logo, ic, r.logo());
		else if (r.item() != null) loadItemIcon(logo, ic, r.item());
		LinearLayout tx = new LinearLayout(ctx);
		tx.setOrientation(LinearLayout.VERTICAL);
		tx.setPadding(dp(14), 0, 0, 0);
		TextView n = text(ctx, r.name(), 17, true, t.ink);
		n.setSingleLine(true);
		n.setEllipsize(TextUtils.TruncateAt.END);
		tx.addView(n);
		if (!r.sub().isEmpty()) {
			TextView s = text(ctx, r.sub(), 13, false, t.muted);
			s.setMaxLines(2);
			s.setEllipsize(TextUtils.TruncateAt.END);
			LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-2, -2);
			sp.topMargin = dp(2);
			tx.addView(s, sp);
		}
		v.addView(tx, new LinearLayout.LayoutParams(0, -2, 1f));
		ImageView chev = me.aap.fermata.ui.view.YoldaKit.chevron(ctx);
		LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(dp(22), dp(22));
		cp.leftMargin = dp(8);
		v.addView(chev, cp);
		LinearLayout wrap = new LinearLayout(ctx);
		wrap.setOrientation(LinearLayout.VERTICAL);
		if ((pickerRows != null) && (pickerRows.getChildCount() > 0)) { // satırlar arasında ince ayırıcı
			View sep = new View(ctx);
			sep.setBackgroundColor(0x14FFFFFF);
			wrap.addView(sep, new LinearLayout.LayoutParams(-1, Math.max(1, dp(1))));
		}
		wrap.addView(v, new LinearLayout.LayoutParams(-1, -2));
		return wrap;
	}

	void askText(String title, String hint, Consumer<String> done) {
		Context ctx = requireContext();
		FrameLayout panel = openOverlay(ctx, title);
		LinearLayout box = (LinearLayout) panel.getChildAt(0);
		EditText q = input(ctx, hint);
		box.addView(q, new LinearLayout.LayoutParams(-1, dp(56)));
		Runnable ok = () -> {
			String s = q.getText().toString().trim();
			if (s.isEmpty()) return;
			closeOverlay();
			done.accept(s);
		};
		q.setOnEditorActionListener((v, id, ev) -> {
			ok.run();
			return true;
		});
		LinearLayout btns = hrow(ctx);
		btns.setGravity(Gravity.END);
		btns.setPadding(0, dp(14), 0, 0);
		TextView mic = chipBtn(ctx, "🎤  Sesle söyle", v -> dictate(q, ok));
		btns.addView(mic, chipLp());
		TextView add = chipBtn(ctx, "Ekle", v -> ok.run());
		GradientDrawable ab = new GradientDrawable();
		ab.setCornerRadius(dp(999));
		ab.setColor(YoldaGlass.primary(ctx, 0xFFFFF4D6));
		YoldaGlass.paint(add, ab);
		add.setTextColor(YoldaGlass.primaryInk(ctx, 0xFF111827));
		btns.addView(add, chipLp());
		box.addView(btns, new LinearLayout.LayoutParams(-1, -2));
		box.addView(new View(ctx), new LinearLayout.LayoutParams(-1, 0, 1f));
		q.requestFocus();
	}

	/** Sesle yazdırma (araçta klavye yerine). */
	private void dictate(EditText q, Runnable then) {
		getActivityDelegate().startSpeechRecognizer(null, true).main().onCompletion((l, err) -> {
			if ((l == null) || l.isEmpty()) return;
			q.setText(l.get(0));
			then.run();
		});
	}

	private EditText input(Context ctx, String hint) {
		EditText e = getActivityDelegate().createEditText(ctx);
		e.setSingleLine();
		e.setHint(hint);
		e.setImeOptions(EditorInfo.IME_ACTION_DONE);
		e.setTextSize(17 * YoldaStyle.textScale(ctx));
		e.setTextColor(t.ink);
		e.setHintTextColor(t.muted);
		e.setPadding(dp(18), 0, dp(18), 0);
		e.setGravity(Gravity.CENTER_VERTICAL);
		e.setBackground(YoldaStyle.searchField(ctx, t));
		return e;
	}

	/** Karartılmış zemin üzerinde ortada cam panel; panelin ilk çocuğu içerik sütunu. */
	private FrameLayout openOverlay(Context ctx, String title) {
		return openOverlay(ctx, title, false);
	}

	/** Yazı kutusu ve listeler kartın sayfasının üstünde açılacaksa o sayfa ({@link CardPageFragment}). */
	@Nullable
	private FrameLayout sheetHost;

	private FrameLayout overlayRoot() {
		return ((sheetHost != null) && sheetHost.isShown()) ? sheetHost : root;
	}

	/** Uygulamadaki ana sayfa (gizli de olsa); henüz açılmadıysa null. */
	@Nullable
	static YoldaDeckFragment of(MainActivityDelegate a) {
		for (androidx.fragment.app.Fragment f : a.getSupportFragmentManager().getFragments())
			if ((f instanceof YoldaDeckFragment d) && d.isAdded() && (d.root != null) && (d.deck != null)) return d;
		return null;
	}

	/** {@code use} içinde açılan yazı kutusu / liste {@code host} sayfasının üstünde görünür. */
	void sheetOn(FrameLayout host, java.util.function.Consumer<YoldaDeckFragment> use) {
		if (overlay != null) closeOverlay();
		sheetHost = host;
		addToFavs = false;
		use.accept(this);
	}

	/** Bu sayfanın üstünde açık pencere (yoksa null). */
	@Nullable
	View sheetView(FrameLayout host) {
		return ((overlay != null) && (overlay.getParent() == host)) ? overlay : null;
	}

	/** @return açık pencere vardı ve kapandıysa true. */
	boolean closeSheet(FrameLayout host) {
		boolean was = sheetView(host) != null;
		if (was) closeOverlay();
		return was;
	}

	void cardChanged(String type) {
		refreshCard(type);
	}

	/** Kartın kendi sayfası. */
	/** Karttaki ✎: sayfa doğrudan düzenleme kipinde açılır (önceden sayfada ✎'e bir daha basmak gerekiyordu). */
	private void edit(String type) {
		CardPageFragment.openEdit(getActivityDelegate(), type);
	}

	private void page(String type) {
		CardPageFragment.open(getActivityDelegate(), type);
	}

	/**
	 * {@code full}: liste ve düzenleyiciler ekranın ortasında küçük pencere değil, bütün sayfa olarak açılır (kullanıcı
	 * isteği 27 Ara); yazı kutusu ortada kalır.
	 */
	private FrameLayout openOverlay(Context ctx, String title, boolean full) {
		closeOverlay();
		FrameLayout root = overlayRoot();
		FrameLayout ov = new FrameLayout(ctx);
		ov.setBackgroundColor(0xB3000000);
		ov.setClickable(true);
		ov.setOnClickListener(v -> closeOverlay());
		ov.setElevation(dp(28));
		FrameLayout panel = new FrameLayout(ctx);
		// tasarım: koyu degrade cam panel, ince açık kenar (bekleme saati paneliyle aynı dil)
		GradientDrawable pbg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
				new int[]{androidx.core.graphics.ColorUtils.blendARGB(t.base | 0xFF000000, t.hero1 | 0xFF000000, 0.35f), t.base | 0xFF000000});
		pbg.setCornerRadius(dp(28));
		pbg.setStroke(Math.max(1, dp(1)), 0x33FFFFFF);
		YoldaGlass.paint(panel, pbg);
		panel.setClickable(true);
		LinearLayout box = new LinearLayout(ctx);
		box.setOrientation(LinearLayout.VERTICAL);
		box.setPadding(dp(20), dp(16), dp(20), dp(16));
		panel.addView(box, new FrameLayout.LayoutParams(-1, -1));
		LinearLayout head = hrow(ctx);
		head.setGravity(Gravity.CENTER_VERTICAL);
		TextView tt = me.aap.fermata.ui.view.YoldaKit.one(ctx, title, 22, true, t.ink);
		head.addView(tt, new LinearLayout.LayoutParams(0, -2, 1f));
		head.addView(me.aap.fermata.ui.view.YoldaKit.round(ctx, R.drawable.yi_close, "Kapat", me.aap.fermata.ui.view.YoldaKit.Kind.GHOST, 48,
				v -> closeOverlay()), overlayHeadLp());
		LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(-1, -2);
		hlp.bottomMargin = dp(8);
		box.addView(head, hlp);
		int w = full ? root.getWidth() : Math.min(root.getWidth() - dp(32), dp(560));
		int h = full ? root.getHeight() : Math.round(root.getHeight() * 0.86f);
		if (full) {
			boolean stage = YoldaStyle.v5Wanted(ctx); // çalışma alanının köşesi yuvarlak; öteki düzende ekran kenarı
			pbg.setCornerRadius(stage ? dp(24) : 0);
			pbg.setStroke(0, 0);
			int side = dp(YoldaStyle.side(ctx));
			box.setPadding(side, dp(stage ? 12 : (YoldaStyle.top(ctx) + 12)), side, dp(stage ? 12 : 20));
		}
		ov.addView(panel, new FrameLayout.LayoutParams((w > 0) ? w : -1, (h > 0) ? h : -1, Gravity.CENTER));
		root.addView(ov, new FrameLayout.LayoutParams(-1, -1));
		ov.setAlpha(0f);
		ov.animate().alpha(1f).setDuration(180).start();
		panel.setScaleX(0.96f);
		panel.setScaleY(0.96f);
		panel.animate().scaleX(1f).scaleY(1f).setDuration(200).start();
		overlay = ov;
		railRefresh();
		return panel;
	}

	private void closeOverlay() {
		View v = overlay;
		overlay = null;
		pickerRows = null;
		if (v != null) v.animate().alpha(0f).setDuration(140).withEndAction(() -> {
			if (v.getParent() instanceof ViewGroup p) p.removeView(v);
		}).start();
		railRefresh();
	}

	// ---- kaldığın yer, favoriler, hava ----

	private void loadExtras(boolean car) {
		MainActivityDelegate a = getActivityDelegate();
		a.getLib().getLastPlayedItem().main().onSuccess(i -> {
			lastItem = i;
			refreshCard(YoldaDeck.RESUME);
		});
		try {
			a.getLib().getFavorites().getChildren().main().onSuccess(l -> {
				favItems.clear();
				for (Object o : l) if (o instanceof MediaLib.PlayableItem pi) favItems.add(pi);
				if (!YoldaFavs.imported(a.getContext())) { // eski yıldızlı kanallar bir kez Yolda favorilerine
					YoldaFavs.importLib(a.getContext(), favItems);
					refreshCard(YoldaDeck.FAVS);
				}
			});
		} catch (Throwable ex) {
			Log.e(ex, "Favoriler okunamadı");
		}
		Runnable wx = () -> YoldaWeather.get(requireContext()).main().onSuccess(w -> {
			weather = w;
			YoldaStyle.invalidateBackdrop(); // hava sahnesi (yağmur / kar / güneş)
			refreshCard(YoldaDeck.WEATHER);
			updateWeatherChip();
		});
		// Telefonda ilk açılışta konum izni sorulur (araçta pencere açılamaz; son bilinen konum ya da İstanbul)
		Context pc = requireContext();
		boolean hasLoc = (pc.checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION)
				== android.content.pm.PackageManager.PERMISSION_GRANTED) || (pc.checkSelfPermission(
				android.Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED);
		// bir kez sorulur (reddedilirse her açılışta yeniden çıkmasın)
		if (!car && !hasLoc && !prefs(pc).getBoolean("loc_asked", false)) {
			prefs(pc).edit().putBoolean("loc_asked", true).apply();
			a.getAppActivity().checkPermissions(android.Manifest.permission.ACCESS_COARSE_LOCATION,
					android.Manifest.permission.ACCESS_FINE_LOCATION).onCompletion((r, err) -> {
				if (isAdded()) wx.run();
			});
		} else {
			wx.run();
		}
	}

	/** Testler / tanı için: Sürüş kartı kaç kez kuruldu ve son yeniden kurmanın nedeni. */
	public int radarBinds;
	private String rebuildReason = "ilk";

	public int radarBinds() {
		return radarBinds;
	}

	private void refreshCard(String type) {
		CardPageFragment.changed(type); // kartın sayfası açıksa o da
		if (phoneBuilt) { // telefon görünümü: yalnız o kartın karosu yerinde yenilenir
			if ((root != null) && isAdded()) root.post(() -> refreshPhoneTile(type));
			return;
		}
		if ((adapter == null) || !isAdded()) return;
		rebuildReason = "kart yenileme: " + type;
		int i = deck.indexOf(type);
		if (i >= 0) adapter.notifyItemChanged(i);
		if (list != null) list.post(this::transform);
	}

	// ---- kanallar ----

	private void loadChannels() {
		MainActivityDelegate a = getActivityDelegate();
		a.getLib().getItem("TV").main().onCompletion((r, err) -> {
			if (!(r instanceof MediaLib.BrowsableItem tvRoot) || !isAdded()) return;
			tvRoot.getPlayableChildren(true).main().onCompletion((l, e2) -> {
				if ((l == null) || !isAdded()) return;
				tvChannels.clear();
				radioChannels.clear();
				for (MediaLib.PlayableItem pi : l) {
					if (RADIO_GROUP.equals(groupOf(pi))) radioChannels.add(pi);
					else tvChannels.add(pi);
				}
				List<String> ord = YoldaChannelOrder.order(requireContext());
				YoldaChannelOrder.sort(tvChannels, ord, MediaLib.PlayableItem::getId);
				YoldaChannelOrder.sort(radioChannels, ord, MediaLib.PlayableItem::getId);
				YoldaStations.set(radioChannels);
				if (adapter != null) {
					for (String k : new String[]{YoldaDeck.TV, YoldaDeck.RADIO}) {
						int i = deck.indexOf(k);
						if (i >= 0) adapter.notifyItemChanged(i);
					}
				}
				if (list != null) list.post(this::transform);
			});
		});
	}

	private static String groupOf(MediaLib.PlayableItem pi) {
		MediaLib.BrowsableItem p = pi.getParent();
		return (p != null) ? p.getName() : "";
	}

	/**
	 * Pano oynatıcısı: hiçbir şey çalmıyor ve hazırda bekleyen yoksa kartta yazan son yayını (ör. "1. TRT 1") açar.
	 * Uygulama yeniden açılınca ▶ hiçbir şey yapmıyor, alana dokununca müzik çalar geliyordu.
	 * @return açtıysa true
	 */
	/** Oynatıcı kartında duran şarkının kaydı (sanatçı, süre); çalan varken, yayında ve videoda null. */
	@Nullable
	private YtMusic.Track restTrack(Context ctx) {
		YoldaPlayHistory.Entry e = restNow;
		return ((e == null) || e.isLive() || e.isVideo()) ? null : MusicFragment.recentOf(ctx, e.id());
	}

	/** Önceki / sonraki: çalan yokken kartta duran şarkının son dinlenenlerdeki komşusu çalar. */
	private void skipShown(MainActivityDelegate a, int dir) {
		YtMusic.Track tr = (a.getCurrentPlayable() == null) ? restTrack(a.getContext()) : null;
		if (tr != null) {
			List<YtMusic.Track> rec = MusicFragment.recent(a.getContext());
			MusicFragment.playTracks(a, rec, Math.floorMod(rec.indexOf(tr) + dir, rec.size()));
			return;
		}
		if ((a.getCurrentPlayable() == null) && nowRadio && (restNow != null)) { // duran radyo: şeritteki komşusu
			MediaLib.PlayableItem at = shownStation(a, null), n = (at == null) ? null : YoldaStations.next(a.getContext(), a.getLib(), at, dir);
			if (n != null) a.getBody().playItem(n);
			return;
		}
		if (dir < 0) a.getMediaSessionCallback().onSkipToPrevious();
		else a.getMediaSessionCallback().onSkipToNext();
	}

	private boolean playShownLast(MainActivityDelegate a) {
		var cb = a.getMediaSessionCallback();
		if (cb.isPlaying() || (a.getCurrentPlayable() != null) || (restNow == null) || !YoldaNowPlaying.isStopped(cb)) return false;
		YoldaLog.add("Pano: son çalınan açıldı (" + restNow.name() + ")");
		if ((lastItem != null) && lastItem.getId().equals(restNow.id())) playItem(a, lastItem);
		else resumeEntry(a, restNow);
		return true;
	}

	void playItem(MainActivityDelegate a, MediaLib.PlayableItem pi) {
		a.getBody().playItem(pi);
		if (!pi.isVideo()) YoldaNowPlaying.show(a);
	}

	/** Geçmişteki bir öğeyi aç: adresiyle (radyo dizini / yedek TV) ya da kütüphane kimliğiyle. */
	private void resumeEntry(MainActivityDelegate a, YoldaPlayHistory.Entry e) {
		HistoryFragment.play(a, e);
	}

	/** "Kaldığın yerden" kartının alt yazısı: son kanal / radyo ve son şarkı. */
	private String resumeText() {
		if (getContext() != null) { // geçmiş varsa: son iki öğe, ilerleme ve ne zaman
			List<YoldaPlayHistory.Entry> h = YoldaPlayHistory.all(requireContext());
			if (!h.isEmpty()) return YoldaPlayHistory.line(h, System.currentTimeMillis());
		}
		StringBuilder b = new StringBuilder();
		if (lastItem != null) b.append(lastItem.getName());
		List<YtMusic.Track> rec = (getContext() != null) ? MusicFragment.recent(requireContext()) : List.of();
		if (!rec.isEmpty()) {
			if (b.length() > 0) b.append(" · ");
			b.append(rec.get(0).title());
		}
		return (b.length() == 0) ? "Dinlediğin son kanal ve şarkı burada" : b.toString();
	}

	/** Önce favoriler, sonra listedeki ilk kanallar (en çok 8). */
	private List<MediaLib.PlayableItem> pickChannels(List<MediaLib.PlayableItem> all) {
		List<MediaLib.PlayableItem> out = new ArrayList<>();
		Context hc = getContext();
		if (hc != null) { // gizlenen kanallar kartta görünmez
			List<MediaLib.PlayableItem> vis = new ArrayList<>();
			for (MediaLib.PlayableItem pi : all) if (!YoldaChannelOrder.isHidden(hc, pi.getName())) vis.add(pi);
			all = vis;
		}
		if ((hc != null) && YoldaChannelOrder.hasOrder(hc)) { // kullanıcının sırası
			for (MediaLib.PlayableItem pi : all) if (out.size() < 8) out.add(pi);
			return out;
		}
		try {
			MediaLib.Favorites favs = getActivityDelegate().getLib().getFavorites();
			for (MediaLib.PlayableItem pi : all) if ((out.size() < 8) && favs.isFavoriteItem(pi)) out.add(pi);
		} catch (Throwable ignore) {
		}
		for (MediaLib.PlayableItem pi : all) {
			if (out.size() >= 8) break;
			if (!out.contains(pi)) out.add(pi);
		}
		return out;
	}

	@Nullable
	/** Altında ad satırı olan kutucuğun boyu: ad satırına yer kalsın (kart yüksekliği aşılmasın). */
	private int labeledTile(int tile) {
		return Math.max(dp(48), tile - dp(Math.round(17 * Math.max(1f, getResources().getConfiguration().fontScale))));
	}

	/**
	 * Kare kutucuk: {@code white} ise beyaz plaka üzerinde logo (kanallar), değilse kapak (şarkılar).
	 * {@code itemId} verilirse logo o öğeden yüklenir. Çocuklar: 0 yer tutucu simge, 1 resim.
	 */
	private View imageTile(Context ctx, @Nullable String url, @Nullable String itemId, int size, boolean white,
												 @Nullable String desc, View.OnClickListener click) {
		FrameLayout f = new FrameLayout(ctx);
		GradientDrawable g = new GradientDrawable();
		g.setCornerRadius(dp(18));
		// logo yüklenene dek koyu cam plaka (logosuz yayında koyu temada beyaz kutu sırıtıyordu); logo gelince beyaz
		g.setColor(0x40FFFFFF);
		f.setBackground(g);
		f.setClipToOutline(true);
		f.setOutlineProvider(new android.view.ViewOutlineProvider() {
			@Override
			public void getOutline(View v, android.graphics.Outline o) {
				o.setRoundRect(0, 0, v.getWidth(), v.getHeight(), dp(18));
			}
		});
		f.setElevation(dp(3));
		f.setClickable(true);
		f.setOnClickListener(click);
		if (desc != null) f.setContentDescription(desc);
		pressEffect(f);
		ImageView ph = new ImageView(ctx);
		ph.setImageResource(white ? R.drawable.yi_tv : R.drawable.yi_music);
		ph.setImageTintList(ColorStateList.valueOf(0xCCFFFFFF));
		int pp = size / 4;
		ph.setPadding(pp, pp, pp, pp);
		f.addView(ph, new FrameLayout.LayoutParams(-1, -1));
		ImageView img = new ImageView(ctx);
		img.setScaleType(white ? ImageView.ScaleType.FIT_CENTER : ImageView.ScaleType.CENTER_CROP);
		int ip = white ? size / 9 : 0;
		img.setPadding(ip, ip, ip, ip);
		f.addView(img, new FrameLayout.LayoutParams(-1, -1));
		if (url != null) loadUrl(img, ph, url);
		else if (itemId != null) {
			getActivityDelegate().getLib().getItem(itemId).main().onSuccess(i -> {
				if (i instanceof MediaLib.PlayableItem pi) loadItemIcon(img, ph, pi);
			});
		}
		return f;
	}

	private void loadItemIcon(ImageView img, @Nullable ImageView ph, MediaLib.PlayableItem pi) {
		pi.getIconUri().main().onSuccess(u -> {
			if (u != null) loadUrl(img, ph, u.toString());
		});
	}

	private void loadUrl(ImageView img, @Nullable ImageView ph, String url) {
		try {
			getActivityDelegate().getLib().getBitmap(url, true, true).main().onSuccess(b -> {
				if (b == null) return;
				img.setImageBitmap(b);
				if (ph != null) ph.setVisibility(View.INVISIBLE);
				// kanal logosu: beyaz plaka üzerinde okunur
				if ((img.getScaleType() == ImageView.ScaleType.FIT_CENTER) && (img.getParent() instanceof View pv)
						&& (pv.getBackground() instanceof GradientDrawable pg)) pg.setColor(0xF2FFFFFF);
			});
		} catch (Throwable ex) {
			Log.e(ex, "Resim yüklenemedi: ", url);
		}
	}

	// ---- küçük yapı taşları ----

	private LinearLayout hrow(Context ctx) {
		LinearLayout r = new LinearLayout(ctx);
		r.setOrientation(LinearLayout.HORIZONTAL);
		r.setGravity(Gravity.CENTER_VERTICAL);
		return r;
	}

	/**
	 * Android Auto sadeleştirme: kart yüzündeki kaydırılan şeritlerde en çok 6 öğe kalır (kalanı kartın "Aç"
	 * sayfasında), çip yazıları tek satır ve kısa. Sürüşte göz kısa bakışta okusun, uzun liste kaydırılmasın.
	 */
	private void carSimplify(View v) {
		if (v instanceof HorizontalScrollView hs) {
			if ((hs.getChildCount() > 0) && (hs.getChildAt(0) instanceof LinearLayout row)) {
				int keep = YoldaDeck.carItems(row.getChildCount());
				while (row.getChildCount() > keep) row.removeViewAt(row.getChildCount() - 1);
				for (int i = 0; i < row.getChildCount(); i++) {
					if (row.getChildAt(i) instanceof TextView tv) {
						CharSequence txt = tv.getText();
						if (txt != null) {
							String sh = YoldaDeck.carLabel(txt.toString());
							if (!sh.contentEquals(txt)) {
								if (tv.getContentDescription() == null) tv.setContentDescription(txt); // tam yazı erişilebilirlikte
								tv.setText(sh);
							}
						}
						tv.setMaxLines(1);
						tv.setEllipsize(android.text.TextUtils.TruncateAt.END);
					}
				}
			}
			return;
		}
		if (v instanceof android.view.ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) carSimplify(g.getChildAt(i));
	}

	private View scroll(Context ctx, View row) {
		// dikey telefonda kart uzun ve dar: yazılı çipler yana kaymak (sağda kesik görünüyordu) yerine alt alta sarılır
		if (flowWanted(ctx) && (row instanceof LinearLayout l) && (l.getOrientation() == LinearLayout.HORIZONTAL)
				&& (l.getChildCount() > 1)) {
			boolean chips = true;
			for (int i = 0; chips && (i < l.getChildCount()); i++) chips = l.getChildAt(i) instanceof TextView;
			if (chips) {
				YoldaFlowRow f = new YoldaFlowRow(ctx, dp(10));
				while (l.getChildCount() > 0) {
					View c = l.getChildAt(0);
					ViewGroup.LayoutParams p = c.getLayoutParams();
					l.removeViewAt(0);
					if (c instanceof TextView tc) { // çip tek satır: dar ekranda yazı çipin içinde ikiye bölünmesin
						tc.setSingleLine(true);
						tc.setEllipsize(TextUtils.TruncateAt.END);
					}
					f.addView(c, new ViewGroup.LayoutParams((p != null) && (p.width > 0) ? p.width : -2,
							(p != null) && (p.height > 0) ? p.height : -2));
				}
				android.widget.ScrollView sv = new android.widget.ScrollView(ctx);
				sv.setVerticalScrollBarEnabled(false);
				sv.setVerticalFadingEdgeEnabled(true);
				sv.setFadingEdgeLength(dp(20));
				sv.addView(f, new ViewGroup.LayoutParams(-1, -2));
				return sv;
			}
		}
		HorizontalScrollView hs = new YoldaChipScroll(ctx);
		hs.setHorizontalScrollBarEnabled(false);
		hs.setHorizontalFadingEdgeEnabled(true);
		hs.setFadingEdgeLength(dp(28));
		hs.addView(row);
		return hs;
	}

	/** Dikey telefon (uzun kart): yazılı çip şeritleri sarılır. */
	private static boolean flowWanted(Context ctx) {
		android.content.res.Configuration c = ctx.getResources().getConfiguration();
		return !YoldaStyle.v5(ctx) && (c.screenHeightDp > c.screenWidthDp) && (c.screenHeightDp >= 560);
	}

	private LinearLayout.LayoutParams tileLp(int tile) {
		LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(tile, tile);
		lp.rightMargin = dp(12);
		return lp;
	}

	private LinearLayout.LayoutParams chipLp() {
		LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, dp((cardH > 0) ? fit().chipH() : 56));
		lp.rightMargin = dp(10);
		return lp;
	}

	/** "1 sa 25 dk" → sayılar büyük, birimler küçük (kart yüzündeki büyük sayı). */
	private static CharSequence spanUnits(String s) {
		android.text.SpannableString sp = new android.text.SpannableString(s);
		java.util.regex.Matcher m = java.util.regex.Pattern.compile("[^0-9,.:₺ ]+").matcher(s);
		while (m.find())
			sp.setSpan(new android.text.style.RelativeSizeSpan(0.42f), m.start(), m.end(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
		return sp;
	}

	/** Alçak kartın değeri kuruluyor: yer çok dar, yan yazılar küçülür, yine sığmazsa gizlenir ("12…", "191 k…" kalmasın). */
	private boolean lowRow;

	private void fitSide(TextView tv) {
		if (lowRow) {
			me.aap.fermata.ui.view.YoldaKit.shrinkable(tv);
			hideIfCut(tv);
		} else me.aap.fermata.ui.view.YoldaKit.hideWhenCut(tv); // hiç yer yoksa yarım "…" yerine görünmez
	}

	/** Kart yüzünde büyük sayı ve yanında iki kısa satır (hava / trafik kartı düzeni); dokununca click. */
	private LinearLayout bigRow(Context ctx, CharSequence big, String l1, String l2, int l2Color,
															@Nullable View.OnClickListener click) {
		LinearLayout box = hrow(ctx);
		if (heroShown) { // değer kartın ortasında: şeritte yer kaplamasın
			box.setVisibility(View.GONE);
			return box;
		}
		TextView b = text(ctx, "", fit().big(), true, 0xFFFFFFFF);
		b.setText(big);
		b.setSingleLine(true); // "1 sa 27 dk" dar kartta bölünüp "dk" alta düşmesin
		b.setEllipsize(TextUtils.TruncateAt.END);
		box.addView(b);
		LinearLayout side = new LinearLayout(ctx);
		side.setOrientation(LinearLayout.VERTICAL);
		side.setPadding(dp(10), 0, dp(16), 0);
		int sz = lowFx ? 17 : 15;
		TextView t1 = text(ctx, l1, sz, true, 0xFFFFFFFF);
		t1.setSingleLine(true); // dar yerde kesilmesin, "…" ile kısalsın
		t1.setEllipsize(TextUtils.TruncateAt.END);
		fitSide(t1);
		side.addView(t1);
		if (!l2.isEmpty()) {
			TextView t2 = text(ctx, l2, sz, true, l2Color);
			t2.setSingleLine(true);
			t2.setEllipsize(TextUtils.TruncateAt.END);
			fitSide(t2);
			side.addView(t2);
		}
		box.addView(side, new LinearLayout.LayoutParams(0, -2, 1f));
		box.setMinimumHeight(dp(48));
		box.setContentDescription(big + ", " + l1 + (l2.isEmpty() ? "" : (", " + l2)));
		if (click != null) {
			box.setOnClickListener(click);
			pressEffect(box);
		}
		return box;
	}

	/** Kartın tek bakışta değeri: büyük yazı, iki kısa satır ve ikinci satırın rengi (telefon karosu ve kart yüzü). */
	private record Glance(CharSequence big, String l1, String l2, int color) {
	}

	private static String cut(String s, int n) {
		return (s.length() > n) ? (s.substring(0, n) + "…") : s;
	}

	/** Kart türüne göre tek bakışta değer; verisi yoksa null (karo eski tek satırı gösterir). */
	@Nullable
	private Glance glance(Context ctx, String type) {
		long now = System.currentTimeMillis();
		int muted = 0xDDFFFFFF;
		try {
			switch (type) {
				case YoldaDeck.TV, YoldaDeck.RADIO -> { // son izlenen / dinlenen kanal
					String kind = YoldaDeck.TV.equals(type) ? "TV" : "Radyo";
					for (YoldaPlayHistory.Entry e : YoldaPlayHistory.all(ctx)) {
						if (!kind.equals(e.kind())) continue;
						return new Glance(e.name(), YoldaDeck.TV.equals(type) ? "Son izlenen" : "Son dinlenen",
								YoldaPlayHistory.ago(e.at(), now), muted);
					}
					return null;
				}
				case YoldaDeck.MUSIC -> { // son çalan şarkı
					List<YtMusic.Track> rec = MusicFragment.recent(ctx);
					if (rec.isEmpty()) return null;
					return new Glance(rec.get(0).title(), "Son çalan", "", muted);
				}
				case YoldaDeck.WEATHER -> {
					if (weather == null) return null;
					String al = YoldaWeather.driveAlert(weather); // sürüş riski varsa önce o (turuncu)
					if (!al.isEmpty()) return new Glance(weather.temp() + "°", weather.place(), "⚠ " + al, 0xFFFB923C);
					String h = YoldaWeather.changeHint(weather);
					return new Glance(weather.temp() + "°", weather.place(), h.isEmpty() ? YoldaWeather.text(weather.code()) : h, 0xFF7DD3FC);
				}
				case YoldaDeck.TRAFFIC -> {
					String hd = trafficDest(ctx, "nav_home"), wd = trafficDest(ctx, "nav_work");
					String d = (hd != null) ? hd : wd;
					YoldaTraffic.Eta e = (d != null) ? trafficEta.get(d) : null;
					if (e == null) return null;
					return new Glance(spanUnits(e.minutes() + " dk"), d.equals(hd) ? "Eve" : "İşe", YoldaTraffic.note(e), YoldaTraffic.noteColor(e));
				}
				case YoldaDeck.PRAYER -> {
					java.util.Calendar cal = java.util.Calendar.getInstance();
					int m = cal.get(java.util.Calendar.HOUR_OF_DAY) * 60 + cal.get(java.util.Calendar.MINUTE);
					YoldaInfo.Prayer nx = YoldaInfo.next(YoldaInfo.prayers(ctx, false), m);
					if ((nx == null) || (nx.minute() < 0)) return null;
					return new Glance(spanUnits(YoldaInfo.left(nx, m)), nx.name() + " " + nx.time(), "kaldı", muted);
				}
				case YoldaDeck.PARK -> {
					double[] pk = YoldaRadar.park(ctx);
					if (pk == null) return null;
					String l2 = "";
					if (!Double.isNaN(YoldaRadar.lat)) {
						double dm = YoldaRadarCore.dist(YoldaRadar.lat, YoldaRadar.lon, pk[0], pk[1]);
						l2 = YoldaDriveCore.distText(dm) + " · yürüyerek " + YoldaCardStats.walkMin(dm) + " dk";
					}
					return new Glance(spanUnits(YoldaCardStats.elapsed(now - (long) pk[2])), "park edeli", l2, muted);
				}
				case YoldaDeck.FX -> {
					List<YoldaInfo.Rate> rs = YoldaInfo.rates(ctx, false);
					if (rs.isEmpty()) return null;
					YoldaInfo.Rate r = rs.get(0);
					double pct = YoldaCardStats.fxChange(prefs(ctx).getString("fx_d_" + r.code(), null), r.sell());
					String t = YoldaCardStats.fxText(pct);
					return new Glance(YoldaInfo.money(r.sell()).replace(" ₺", ""), r.name(), t.isEmpty() ? "" : (t + " dünden"),
							YoldaCardStats.fxColor(pct));
				}
				case YoldaDeck.QUAKE -> {
					List<YoldaQuake.Quake> qs = YoldaQuake.cached();
					if (qs.isEmpty()) return null;
					YoldaQuake.Quake q = qs.get(0);
					return new Glance(YoldaQuake.mag(q), cut(q.region(), 22), Math.round(q.distKm()) + " km · " + YoldaQuake.ago(q.timeMs(), now),
							YoldaQuake.color(q));
				}
				case YoldaDeck.TRIPS -> {
					List<YoldaDriveCore.TripRec> recs = new ArrayList<>();
					for (YoldaRadar.TripItem ti : YoldaRadar.tripItems(ctx)) recs.add(ti.rec());
					YoldaCardStats.Week wk = YoldaCardStats.week(recs, now);
					if (wk.count() == 0) return null;
					return new Glance(spanUnits(String.format(new java.util.Locale("tr"), "%.0f km", wk.meters() / 1000f)),
							"bu hafta · " + wk.count() + " yolculuk", YoldaCardStats.elapsed(wk.ms()), muted);
				}
				case YoldaDeck.FUEL -> {
					YoldaFuel.Prices p = YoldaFuel.cached(ctx);
					if (p == null) return null;
					String ty = YoldaFuel.type(ctx);
					double pr = (double) YoldaFuelLocal.price(ctx, ty, p)[0];
					YoldaFuelLocal.Local loc = YoldaFuelLocal.cached(ctx);
					return new Glance(YoldaFuel.money(pr).replace(" ₺", ""), YoldaFuel.label(ty) + ((loc != null) ? (" · " + loc.province()) : ""),
							"100 km ≈ " + YoldaFuel.money(YoldaFuel.cost(100_000, YoldaFuel.consumption(ctx), pr)), muted);
				}
				case YoldaDeck.CALENDAR -> {
					if (!YoldaCalendar.hasPermission(ctx)) return null;
					List<YoldaCalendar.Event> ev = YoldaCalendar.upcomingCached(ctx);
					if (ev.isEmpty()) return null;
					YoldaCalendar.Event e = ev.get(0);
					boolean soon = !e.allDay() && (e.begin() > now) && (e.begin() - now < 24 * 3_600_000L);
					CharSequence big = soon ? spanUnits(YoldaCardStats.elapsed(e.begin() - now)) : YoldaCalendar.when(e, now);
					return new Glance(big, cut(e.title(), 26), soon ? ("sonra · " + YoldaCalendar.when(e, now))
							: (e.location().isEmpty() ? "" : ("📍 " + cut(e.location(), 24))), soon ? 0xFFFDE68A : muted);
				}
				case YoldaDeck.CARCARE -> {
					String[] best = null;
					int bd = Integer.MAX_VALUE;
					for (String[] it : YoldaCarCare.ITEMS) {
						long due = YoldaCarCare.due(ctx, it[0]);
						if (due < 0) continue;
						int d = YoldaCarCare.daysLeft(due, now);
						if (d < bd) {
							bd = d;
							best = it;
						}
					}
					if (best == null) return null;
					CharSequence big = (bd < 0) ? "!" : (bd <= 1) ? YoldaCarCare.left(bd) : spanUnits(bd + " gün");
					return new Glance(big, best[1], (bd < 0) ? YoldaCarCare.left(bd) : "kaldı",
							(bd < 0) ? 0xFFF87171 : (bd <= 7) ? 0xFFFB923C : muted);
				}
				case YoldaDeck.NOTES -> {
					List<YoldaNotes.Reminder> rs = YoldaNotes.reminders(ctx);
					if (rs.isEmpty()) return null;
					YoldaNotes.Reminder r = rs.get(0);
					String hm = new java.text.SimpleDateFormat("HH:mm", java.util.Locale.ROOT).format(new java.util.Date(r.due()));
					return new Glance(spanUnits(YoldaCardStats.elapsed(r.due() - now + 59_999)), cut(r.text().replace("Hatırlatma: ", ""), 26),
							"⏰ " + hm, 0xFFFDE68A);
				}
				case YoldaDeck.SPORTS -> {
					List<YoldaSports.Match>[] ms = YoldaSports.matches(ctx, false);
					if (!ms[0].isEmpty()) {
						YoldaSports.Match m = ms[0].get(0);
						return new Glance(m.hs() + "–" + m.as(), cut(m.home() + " - " + m.away(), 26), "Son maç · " + YoldaSports.Match.day(m.date()), muted);
					}
					if (!ms[1].isEmpty()) {
						YoldaSports.Match m = ms[1].get(0);
						return new Glance(m.time().isEmpty() ? YoldaSports.Match.day(m.date()) : m.time(), cut(m.home() + " - " + m.away(), 26),
								"Sıradaki · " + YoldaSports.Match.day(m.date()), muted);
					}
					return null;
				}
				case YoldaDeck.PHARMACY -> {
					YoldaPharmacy.Near n = YoldaPharmacy.nearest(ctx);
					if (n == null) return null;
					if (Double.isNaN(YoldaRadar.lat)) return new Glance("Nöbetçi", cut(n.name(), 26), "en yakını · dokun: yol tarifi", muted);
					int m = YoldaFar.meters(YoldaRadar.lat, YoldaRadar.lon, n.lat(), n.lon());
					return new Glance(spanUnits(YoldaPlaceSuggest.distance(m)), cut(n.name(), 26), "en yakın nöbetçi", 0xFFFCA5A5);
				}
				case YoldaDeck.CHARGER -> {
					List<YoldaNearby.Spot> sl = NearbyFragment.lastChargers;
					if (sl.isEmpty()) return null;
					YoldaNearby.Spot s = sl.get(0);
					return new Glance(spanUnits(YoldaPlaceSuggest.distance(s.meters())), cut(s.name(), 24), s.info(), muted);
				}
				default -> {
				}
			}
			return null;
		} catch (Throwable ex) { // tek bakış değeri kartı asla bozmasın
			return null;
		}
	}

	/** Kart kurulurken tek bakış değeri kartın ortasında büyük gösterildi mi (şeritte tekrar edilmez). */
	private boolean heroShown;

	/** Kart yüzü: tek bakış değeri büyük (yoksa null). */
	@Nullable
	private View glanceRow(Context ctx, String type, @Nullable View.OnClickListener click) {
		if (heroShown) return null;
		Glance g = glance(ctx, type);
		return (g == null) ? null : bigRow(ctx, g.big(), g.l1(), g.l2(), g.color(), click);
	}

	/** Çip yazısının sonuna renkli ek (döviz değişimi). */
	private static CharSequence withTail(String head, String tail, int color) {
		if (tail.isEmpty()) return head;
		android.text.SpannableString sp = new android.text.SpannableString(head + "  " + tail);
		sp.setSpan(new android.text.style.ForegroundColorSpan(color), head.length() + 2, sp.length(),
				android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
		return sp;
	}

	private TextView chipBtn(Context ctx, String s, View.OnClickListener click) {
		int ch = (cardH > 0) ? fit().chipH() : 56; // çip boyu büyüdükçe yazı da büyür
		TextView c = text(ctx, s, (ch >= 72) ? (lowFx ? 20 : 18) : (ch >= 64) ? (lowFx ? 18 : 16) : (lowFx ? 17 : 15), true, 0xFFFFFFFF);
		YoldaKit.whole(c).setGravity(Gravity.CENTER);
		c.setPadding(dp((ch >= 72) ? 24 : 18), 0, dp((ch >= 72) ? 24 : 18), 0);
		GradientDrawable g = new GradientDrawable();
		g.setCornerRadius(dp(999));
		g.setColor(0x33FFFFFF);
		g.setStroke(Math.max(1, dp(1)), 0x55FFFFFF);
		YoldaGlass.paint(c, g);
		c.setClickable(true);
		c.setOnClickListener(click);
		pressEffect(c);
		return c;
	}

	private ImageView roundButton(Context ctx, @DrawableRes int icon, String desc, View.OnClickListener click) {
		ImageView b = new ImageView(ctx);
		b.setImageResource(icon);
		b.setImageTintList(ColorStateList.valueOf(0xFFFFFFFF));
		int p = dp(10); // simge düğmenin içinde daha büyük görünsün
		b.setPadding(p, p, p, p);
		b.setMinimumWidth(dp(48));
		b.setMinimumHeight(dp(48));
		b.setBackground(YoldaStyle.glass(ctx, t, 999));
		b.setContentDescription(desc);
		b.setClickable(true);
		b.setFocusable(true);
		b.setOnClickListener(click);
		pressEffect(b);
		return b;
	}

	@SuppressLint("ClickableViewAccessibility")
	/** Basınca hafif küçülme (durum animatörü: dokunma dinleyicisini işgal etmez, animasyon kapalıysa yok). */
	private static void pressEffect(View v) {
		me.aap.fermata.ui.view.YoldaMotion.press(v);
	}

	private static TextView text(Context ctx, String s, float size, boolean bold, int color) {
		TextView v = YoldaKit.whole(new TextView(ctx));
		v.setText(s);
		v.setTextSize(YoldaStyle.type(size) * YoldaStyle.textScale(ctx) * cardTextScale);
		v.setTextColor(color);
		if (bold) v.setTypeface(Typeface.DEFAULT_BOLD);
		return v;
	}

	private int dp(float v) {
		return Math.round(v * me.aap.fermata.ui.view.YoldaKit.density(this));
	}

	private int dp(int v) {
		return Math.round(v * me.aap.fermata.ui.view.YoldaKit.density(this));
	}
}
