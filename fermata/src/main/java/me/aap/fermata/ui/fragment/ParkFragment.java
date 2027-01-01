package me.aap.fermata.ui.fragment;

import android.content.Context;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import me.aap.fermata.R;
import me.aap.fermata.ui.view.YoldaKit;
import me.aap.fermata.ui.view.YoldaStyle;

/**
 * Park sayfası (Park kartına dokununca): park yerleri (en yenisi "aracın"), her birinde Git ve Sil; "Buraya park
 * ettim"; tümünü temizle (iki kez dokun); "Park yerimi hatırla" açık / kapalı. Önceden Sürüş ekranındaydı.
 */
public class ParkFragment extends MainActivityFragment {
	private FrameLayout root;
	private YoldaStyle.Theme t;
	private long clearAskedAt;

	@Override
	public int getFragmentId() {
		return R.id.yolda_park_fragment;
	}

	@Override
	public CharSequence getTitle() {
		return "Park";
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

	/** Son parkın adresi (bir kez çözülür; çözülemezse koordinat yerine "Kaydedilen konum"). */
	private static long addrFor;
	private static String addr;

	private void render() {
		if ((root == null) || !isAdded()) return;
		Context ctx = requireContext();
		t = YoldaStyle.current(ctx);
		root.removeAllViews();
		LinearLayout col = YoldaKit.page(root, ctx);
		YoldaPark.settle(ctx); // araçtan inerken konum alınamadıysa şimdi tamamlanır
		List<double[]> pks = YoldaRadar.parks(ctx);
		double[] last = pks.isEmpty() ? null : pks.get(0);
		boolean fix = !Double.isNaN(YoldaRadar.lat);
		double far = ((last != null) && fix) ? YoldaRadarCore.dist(YoldaRadar.lat, YoldaRadar.lon, last[0], last[1]) : Double.NaN;
		String sub = (last == null) ? "Kayıtlı park yeri yok"
				: Double.isNaN(far) ? "Aracın kayıtlı" : (far < 30) ? "Aracının yanındasın" : ("Aracın " + YoldaDriveCore.distText(far) + " uzakta");
		col.addView(YoldaKit.header(ctx, "Park", sub, YoldaKit.pill(ctx, "Buraya park ettim", YoldaKit.Kind.ACCENT, R.drawable.yi_parking, v -> park(ctx))));

		LinearLayout[] cs = YoldaKit.columns(col, 1f, 1f);
		// Aracın burada
		if (last != null) {
			LinearLayout hero = YoldaKit.card(ctx, 16, 24);
			LinearLayout top = YoldaKit.hbox(ctx);
			top.setGravity(Gravity.TOP);
			LinearLayout tl = YoldaKit.vbox(ctx);
			tl.addView(YoldaKit.label(ctx, (last[3] == YoldaPark.APPROX) ? "Aracın bu çevrede" : "Aracın burada", YoldaKit.accent(ctx)));
			long at = (long) last[2];
			if ((addrFor != at) || (addr == null)) {
				addrFor = at;
				addr = null;
				resolve(ctx, last[0], last[1], at);
			}
			TextView where = YoldaKit.text(ctx, (addr != null) ? addr : "Kaydedilen konum", 20, true, t.ink);
			where.setMaxLines(2);
			LinearLayout.LayoutParams wl = new LinearLayout.LayoutParams(-2, -2);
			wl.topMargin = dp(4);
			tl.addView(where, wl);
			SimpleDateFormat hm = new SimpleDateFormat("HH:mm", Locale.ROOT);
			String ago = YoldaCardStats.ago(System.currentTimeMillis() - at);
			LinearLayout.LayoutParams al = new LinearLayout.LayoutParams(-2, -2);
			al.topMargin = dp(4);
			tl.addView(YoldaKit.one(ctx, sameDay(at) ? ("Bugün " + hm.format(new Date(at)) + " · " + ago)
					: (new SimpleDateFormat("d MMM HH:mm", new Locale("tr")).format(new Date(at)) + " · " + ago), 14, false, t.muted), al);
			top.addView(tl, new LinearLayout.LayoutParams(0, -2, 1f));
			if (far >= 30) { // yanındayken "0 m · 1 dk yürüme" yazıyordu (konum yoksa da yazılmaz)
				LinearLayout dr = YoldaKit.vbox(ctx);
				dr.setGravity(Gravity.END);
				dr.addView(YoldaKit.one(ctx, YoldaDriveCore.distText(far), 22, true, t.ink));
				if (far <= YoldaCardStats.WALK_MAX) dr.addView(YoldaKit.one(ctx, YoldaCardStats.walkMin(far) + " dk yürüme", 13, false, t.muted));
				top.addView(dr);
			}
			hero.addView(top);
			if (me.aap.fermata.ui.view.YoldaCarArt.isOn(ctx, me.aap.fermata.ui.view.YoldaCarArt.CARDS)) {
				LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(-1, dp(104));
				cl.topMargin = dp(8);
				hero.addView(new me.aap.fermata.ui.view.YoldaCarView(ctx, me.aap.fermata.ui.view.YoldaCarArt.PROFILE, false, false), cl);
			}
			View walk = YoldaKit.pill(ctx, "Yürüyerek git", YoldaKit.Kind.PRIMARY, R.drawable.yi_nav, v -> YoldaRadar.walkTo(ctx, last[0], last[1]));
			View share = YoldaKit.round(ctx, R.drawable.yi_globe, "Park yerini paylaş", YoldaKit.Kind.GHOST, 52, v -> share(ctx, last));
			View delLast = YoldaKit.round(ctx, R.drawable.yi_close, "Bu park yerini sil", YoldaKit.Kind.GHOST, 52, v -> {
				YoldaRadar.deletePark(ctx, (long) last[2]);
				YoldaStyle.toast(ctx, "Park yeri silindi");
				addr = null;
				render();
			});
			YoldaKit.add(hero, YoldaKit.actions(ctx, walk, share, delLast), 14);
			cs[0].addView(hero);

			// Park süresi hatırlatıcısı
			YoldaNotes.Reminder pr = null;
			for (YoldaNotes.Reminder r : YoldaNotes.reminders(ctx)) if (r.text().equals(YoldaAnswers.PARK_MSG)) pr = r;
			View timer;
			if (pr != null) {
				String due = new SimpleDateFormat("HH:mm", Locale.ROOT).format(new Date(pr.due()));
				timer = YoldaKit.row(ctx, R.drawable.yi_history, YoldaKit.accent(ctx), "Park süresi", due + "'de hatırlatılacak · "
						+ YoldaNotes.left(pr.due(), System.currentTimeMillis()), YoldaKit.one(ctx, "İptal", 15, true, YoldaKit.accent(ctx)), v -> {
					YoldaAnswers.cancelReminder(ctx, YoldaAnswers.PARK_MSG);
					YoldaStyle.toast(ctx, "Park hatırlatması iptal edildi");
					render();
				});
			} else {
				timer = YoldaKit.row(ctx, R.drawable.yi_history, YoldaKit.accent(ctx), "Park süresi hatırlatıcı",
						"Ücretli parkta süre dolmadan haber ver", YoldaKit.one(ctx, timing ? "Vazgeç" : "Kur", 15, true, YoldaKit.accent(ctx)), v -> {
							timing = !timing;
							render();
						});
			}
			YoldaKit.add(cs[0], YoldaKit.list(ctx, timer), 12);
			if (timing && (pr == null)) YoldaKit.add(cs[0], timerChoices(ctx), 8);
		} else {
			long miss = YoldaPark.missedAt(ctx);
			cs[0].addView(YoldaKit.emptyScene(ctx, "park", (miss > 0)
					? ("Araçtan " + new SimpleDateFormat("d MMMM HH:mm", new Locale("tr")).format(new Date(miss)) + "'de indin ama o anda konum alınamadı. Park ettiğin yerdeysen “Buraya park ettim”e dokun.")
					: YoldaRadar.feature(ctx, "park") ? "Aracın yeri henüz kayıtlı değil. Araçtan inince kendiliğinden kaydedilir; şimdi kaydetmek için “Buraya park ettim”e dokun."
					: "Aracın yeri henüz kayıtlı değil. Park edince “Buraya park ettim”e dokun ya da kendiliğinden kaydetmeyi aç.", null));
		}

		// Kendiliğinden kaydet
		boolean on = YoldaRadar.feature(ctx, "park");
		cs[1].addView(YoldaKit.list(ctx, YoldaKit.switchRow(ctx, "Kendiliğinden kaydet",
				"Android Auto ya da arabanın Bluetooth'u kesilince aracın yeri kaydedilir", on, () -> {
					YoldaRadar.setFeature(ctx, "park", !on);
					render();
				})));

		// Gideceğin yerin otoparkları
		String dest = NearbyFragment.destination(ctx);
		if (dest != null) YoldaKit.add(cs[1], YoldaKit.list(ctx, YoldaKit.row(ctx, R.drawable.yi_parking, YoldaKit.accent(ctx),
				"Varınca otopark", dest + " çevresindeki otoparklar", null, v -> {
					NearbyFragment.mode = NearbyFragment.PARK_DEST;
					NearbyFragment.place = null;
					getActivityDelegate().showFragment(R.id.yolda_nearby_fragment);
				})), 12);

		// Önceki parklar
		if (pks.size() > 1) {
			LinearLayout sec = YoldaKit.section(ctx, "Önceki parklar");
			SimpleDateFormat pdf = new SimpleDateFormat("d MMM EEE HH:mm", new Locale("tr"));
			List<View> rows = new ArrayList<>();
			for (int i = 1; i < Math.min(20, pks.size()); i++) {
				double[] pk = pks.get(i);
				String when = pdf.format(new Date((long) pk[2])) + ((pk[3] == YoldaPark.APPROX) ? " · yaklaşık" : (pk[3] != 0) ? " · otomatik" : " · elle");
				String d = fix ? (YoldaDriveCore.distText(YoldaRadarCore.dist(YoldaRadar.lat, YoldaRadar.lon, pk[0], pk[1])) + " uzakta") : "";
				View del = YoldaKit.round(ctx, R.drawable.yi_close, "Bu park yerini sil", YoldaKit.Kind.GHOST, 40, v -> {
					YoldaRadar.deletePark(ctx, (long) pk[2]);
					YoldaStyle.toast(ctx, "Park yeri silindi");
					render();
				});
				rows.add(YoldaKit.row(ctx, 0, 0, when, d, del, v -> YoldaRadar.walkTo(ctx, pk[0], pk[1])));
			}
			YoldaKit.add(sec, YoldaKit.list(ctx, rows), 8);
			boolean sure = System.currentTimeMillis() - clearAskedAt < 4000;
			YoldaKit.add(sec, YoldaKit.pill(ctx, sure ? "Emin misin? Tekrar dokun" : "Tümünü temizle", YoldaKit.Kind.DANGER, 0, v -> {
				if (System.currentTimeMillis() - clearAskedAt < 4000) {
					clearAskedAt = 0;
					YoldaRadar.clearPark(ctx);
					YoldaStyle.toast(ctx, "Park yerleri temizlendi");
				} else {
					clearAskedAt = System.currentTimeMillis();
				}
				render();
			}), 10);
			YoldaKit.add(cs[1], sec, 16);
		}
	}

	private void park(Context ctx) {
		YoldaStyle.toast(ctx, YoldaRadar.savePark(ctx) ? "Park yeri kaydedildi" : "Konum henüz bilinmiyor");
		addr = null;
		render();
	}

	/** "Kur"a dokunuldu: süreler satırın altında (açılır pencere yok). */
	private boolean timing;

	private View timerChoices(Context ctx) {
		String[] names = {"30 dakika", "1 saat", "1,5 saat", "2 saat", "3 saat", "4 saat"};
		int[] mins = {30, 60, 90, 120, 180, 240};
		List<View> l = new ArrayList<>();
		for (int i = 0; i < names.length; i++) {
			String n = names[i];
			int m = mins[i];
			l.add(YoldaKit.pill(ctx, n, YoldaKit.Kind.GHOST, 0, v -> {
				timing = false;
				YoldaAnswers.cancelReminder(ctx, YoldaAnswers.PARK_MSG);
				YoldaAnswers.remind(ctx, m, "Park süren doluyor");
				YoldaStyle.toast(ctx, n + " sonra hatırlatılacak");
				render();
			}));
		}
		return YoldaKit.gridN(ctx, 3, 8, l);
	}

	private static void share(Context ctx, double[] pk) {
		String url = String.format(Locale.ROOT, "https://maps.google.com/?q=%.6f,%.6f", pk[0], pk[1]);
		android.content.Intent i = new android.content.Intent(android.content.Intent.ACTION_SEND).setType("text/plain")
				.putExtra(android.content.Intent.EXTRA_TEXT, "Aracım burada: " + url);
		android.content.Intent ch = android.content.Intent.createChooser(i, "Park yerini paylaş");
		ch.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
		try {
			ctx.startActivity(ch);
		} catch (Exception ex) {
			YoldaStyle.toast(ctx, "Paylaşılamadı");
		}
	}

	private static boolean sameDay(long at) {
		java.util.Calendar a = java.util.Calendar.getInstance(), b = java.util.Calendar.getInstance();
		b.setTimeInMillis(at);
		return (a.get(java.util.Calendar.YEAR) == b.get(java.util.Calendar.YEAR)) && (a.get(java.util.Calendar.DAY_OF_YEAR) == b.get(java.util.Calendar.DAY_OF_YEAR));
	}

	private void resolve(Context ctx, double la, double lo, long at) {
		Context app = ctx.getApplicationContext();
		me.aap.utils.app.App.get().getExecutor().submit(() -> {
			String r = null;
			try {
				if (android.location.Geocoder.isPresent()) {
					android.location.Geocoder g = new android.location.Geocoder(app, new Locale("tr", "TR"));
					@SuppressWarnings("deprecation") List<android.location.Address> l = g.getFromLocation(la, lo, 1);
					if ((l != null) && !l.isEmpty()) {
						android.location.Address ad = l.get(0);
						String st = ad.getThoroughfare(), no = ad.getSubThoroughfare(), sub = ad.getSubLocality();
						if (st != null) r = st + ((no != null) ? (" " + no) : "");
						else if (sub != null) r = sub;
						else if (ad.getSubAdminArea() != null) r = ad.getSubAdminArea();
					}
				}
			} catch (Throwable ignore) {
			}
			String fr = r;
			me.aap.utils.app.App.get().getHandler().post(() -> {
				if ((fr == null) || (addrFor != at)) return;
				addr = fr;
				if (isAdded()) render();
			});
		});
	}

	private int dp(int v) {
		return Math.round(v * me.aap.fermata.ui.view.YoldaKit.density(this));
	}
}
