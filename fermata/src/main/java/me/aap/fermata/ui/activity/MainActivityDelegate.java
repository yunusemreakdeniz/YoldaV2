package me.aap.fermata.ui.activity;

import static android.app.PendingIntent.FLAG_IMMUTABLE;
import static android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE;
import static android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT;
import static android.content.pm.PackageManager.PERMISSION_GRANTED;
import static android.provider.Settings.System.SCREEN_BRIGHTNESS;
import static android.util.Base64.URL_SAFE;
import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static android.view.ViewGroup.LayoutParams.MATCH_PARENT;
import static android.view.ViewGroup.LayoutParams.WRAP_CONTENT;
import static android.view.WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD;
import static android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON;
import static android.view.WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED;
import static android.view.WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON;
import static java.nio.charset.StandardCharsets.US_ASCII;
import static me.aap.fermata.BuildConfig.AUTO;
import static me.aap.fermata.action.KeyEventHandler.handleKeyEvent;
import static me.aap.fermata.ui.activity.MainActivityPrefs.BRIGHTNESS;
import static me.aap.fermata.ui.activity.MainActivityPrefs.CHANGE_BRIGHTNESS;
import static me.aap.fermata.ui.activity.MainActivityPrefs.CLOCK_POS;
import static me.aap.fermata.ui.activity.MainActivityPrefs.LOCALE;
import static me.aap.fermata.ui.activity.MainActivityPrefs.VOICE_CONTROL_SUBST;
import static me.aap.fermata.ui.activity.MainActivityPrefs.VOICE_CONTROl_ENABLED;
import static me.aap.fermata.ui.activity.MainActivityPrefs.VOICE_CONTROl_FB;
import static me.aap.utils.async.Completed.completed;
import static me.aap.utils.async.Completed.completedVoid;
import static me.aap.utils.async.Completed.failed;
import static me.aap.utils.function.ResultConsumer.Cancel.isCancellation;
import static me.aap.utils.ui.UiUtils.ID_NULL;
import static me.aap.utils.ui.UiUtils.showAlert;
import static me.aap.utils.ui.UiUtils.toIntPx;
import static me.aap.utils.ui.activity.ActivityListener.FRAGMENT_CONTENT_CHANGED;

import android.Manifest;
import android.Manifest.permission;
import android.app.Activity;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.net.Uri;
import android.os.Build.VERSION;
import android.os.Build.VERSION_CODES;
import android.os.Bundle;
import android.os.OperationCanceledException;
import android.provider.Settings;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.support.v4.media.session.PlaybackStateCompat;
import android.text.TextUtils;
import android.util.Base64;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.widget.EditText;

import androidx.annotation.LayoutRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StyleRes;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.LinearLayoutCompat;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.widget.ContentLoadingProgressBar;
import androidx.fragment.app.Fragment;

import com.google.android.material.textview.MaterialTextView;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;

import me.aap.fermata.FermataApplication;
import me.aap.fermata.R;
import me.aap.fermata.action.Action;
import me.aap.fermata.action.Key;
import me.aap.fermata.addon.AddonManager;
import me.aap.fermata.addon.FermataActivityAddon;
import me.aap.fermata.addon.FermataAddon;
import me.aap.fermata.addon.FermataFragmentAddon;
import me.aap.fermata.addon.MediaLibAddon;
import me.aap.fermata.media.engine.MediaEngineManager;
import me.aap.fermata.media.lib.AtvInterface;
import me.aap.fermata.media.lib.DefaultMediaLib;
import me.aap.fermata.media.lib.ExportedItem;
import me.aap.fermata.media.lib.ExtRoot;
import me.aap.fermata.media.lib.IntentPlayable;
import me.aap.fermata.media.lib.MediaLib;
import me.aap.fermata.media.lib.MediaLib.BrowsableItem;
import me.aap.fermata.media.lib.MediaLib.Item;
import me.aap.fermata.media.lib.MediaLib.PlayableItem;
import me.aap.fermata.media.lib.MediaLib.Playlist;
import me.aap.fermata.media.lib.SearchFolder;
import me.aap.fermata.media.pref.PlaybackControlPrefs;
import me.aap.fermata.media.service.FermataServiceUiBinder;
import me.aap.fermata.media.service.MediaSessionCallback;
import me.aap.fermata.media.service.MediaSessionCallbackAssistant;
import me.aap.fermata.ui.fragment.AudioEffectsFragment;
import me.aap.fermata.ui.fragment.FavoritesFragment;
import me.aap.fermata.ui.fragment.FoldersFragment;
import me.aap.fermata.ui.fragment.MainActivityFragment;
import me.aap.fermata.ui.fragment.MediaLibFragment;
import me.aap.fermata.ui.fragment.NavBarMediator;
import me.aap.fermata.ui.fragment.PlaylistsFragment;
import me.aap.fermata.ui.fragment.SettingsFragment;
import me.aap.fermata.ui.fragment.SubtitlesFragment;
import me.aap.fermata.ui.view.BodyLayout;
import me.aap.fermata.ui.view.ControlPanelView;
import me.aap.fermata.ui.view.VideoView;
import me.aap.utils.app.App;
import me.aap.utils.async.FutureSupplier;
import me.aap.utils.async.Promise;
import me.aap.utils.concurrent.HandlerExecutor;
import me.aap.utils.event.ListenerLeakDetector;
import me.aap.utils.function.Cancellable;
import me.aap.utils.function.Function;
import me.aap.utils.function.IntObjectFunction;
import me.aap.utils.function.Supplier;
import me.aap.utils.log.Log;
import me.aap.utils.misc.MiscUtils;
import me.aap.utils.pref.PreferenceStore;
import me.aap.utils.ui.UiUtils;
import me.aap.utils.ui.activity.ActivityDelegate;
import me.aap.utils.ui.activity.AppActivity;
import me.aap.utils.ui.fragment.ActivityFragment;
import me.aap.utils.ui.menu.OverlayMenu;
import me.aap.utils.ui.view.DialogBuilder;
import me.aap.utils.ui.view.FloatingButton;
import me.aap.utils.ui.view.NavBarView;
import me.aap.utils.ui.view.ToolBarView;

/**
 * @author Andrey Pavlenko
 */
public class MainActivityDelegate extends ActivityDelegate
		implements MediaSessionCallbackAssistant, PreferenceStore.Listener {
	public static final String INTENT_ACTION_OPEN = "open";
	public static final String INTENT_ACTION_PLAY = "play";
	public static final String INTENT_ACTION_UPDATE = "update";
	public static final String INTENT_ACTION_FINISH = "finish";
	private static final String INTENT_SCHEME = "fermata";
	private final HandlerExecutor handler = new HandlerExecutor(App.get().getHandler().getLooper());
	private final NavBarMediator navBarMediator = new NavBarMediator();
	private final FermataServiceUiBinder mediaServiceBinder;
	private ToolBarView toolBar;
	private NavBarView navBar;
	private BodyLayout body;
	private ControlPanelView controlPanel;
	private FloatingButton floatingButton;
	private ContentLoadingProgressBar progressBar;
	private FutureSupplier<?> contentLoading;
	private boolean barsHidden;
	private boolean videoMode;
	private int brightness = 255;
	private SpeechListener speechListener;
	private VoiceCommandHandler voiceCommandHandler;

	public MainActivityDelegate(AppActivity activity, FermataServiceUiBinder binder) {
		super(activity);
		mediaServiceBinder = binder;
	}

	@NonNull
	public static MainActivityDelegate get(Context ctx) {
		return (MainActivityDelegate) ActivityDelegate.get(ctx);
	}

	@NonNull
	@SuppressWarnings("unchecked")
	public static FutureSupplier<MainActivityDelegate> getActivityDelegate(Context ctx) {
		return (FutureSupplier<MainActivityDelegate>) ActivityDelegate.getActivityDelegate(ctx);
	}

	public static Context attachBaseContext(Context ctx) {
		MainActivityPrefs prefs = Prefs.instance;
		return me.aap.fermata.ui.view.YoldaLocale.wrap(ctx, prefs.hasPref(LOCALE) ? prefs.getLocalePref() : null);
	}

	public static Uri toIntentUri(String action, String itemId) {
		String id = Base64.encodeToString(itemId.getBytes(US_ASCII), URL_SAFE);
		return new Uri.Builder().scheme(INTENT_SCHEME).authority(action).path(id).build();
	}

	@Nullable
	public static String intentUriToId(Uri u) {
		if ((u == null) || !INTENT_SCHEME.equals(u.getScheme())) return null;
		String id = u.getPath();
		return (id == null) ? null : new String(Base64.decode(id.substring(1), URL_SAFE), US_ASCII);
	}

	@Nullable
	public static String intentUriToAction(Uri u) {
		return (u != null) && INTENT_SCHEME.equals(u.getScheme()) ? u.getHost() : null;
	}

	/** Etkinlik önceki oturumdan geri yüklendi (açılış bekçisi: son sayfa yerine ana sayfa). */
	private boolean yoldaRestored;
	/**
	 * Bu işlemde daha önce telefon ekranı açıldı mı. Ekran aynı oturumda yeniden kurulunca (gece teması, bellek)
	 * önceden bekçi bunu "önceki oturum" sanıp açık sayfayı (Müzik, Kanallar…) kapatıyor, ana sayfaya atıyordu
	 * (dayanıklılık testi, 14 Ara). Uygulama kapatılıp yeniden başlatılınca (yeni işlem) yine ana sayfa açılır.
	 */
	private static boolean processHadPhoneActivity;

	/** Testler için: geri yüklenen ekran "önceki oturum" sayıldı mı. */
	@androidx.annotation.VisibleForTesting
	public boolean yoldaRestoredForTest() {
		return yoldaRestored;
	}

	@Override
	public void onActivityCreate(@Nullable Bundle state) {
		yoldaRestored = (state != null) && !processHadPhoneActivity;
		freshStart = state == null; // dönme ya da tema değişimi değil, uygulama açıldı
		try {
			if (!isCarActivity()) processHadPhoneActivity = true;
		} catch (Throwable ignore) {
		}
		super.onActivityCreate(state);
		Intent intent = getIntent();
		if ((intent != null) && INTENT_ACTION_FINISH.equals(intent.getAction())) {
			finish();
			return;
		}

		getPrefs().addBroadcastListener(this);
		int navId;
		int fragmentId;

		if (state != null) {
			navId = state.getInt("navId", ID_NULL);
			fragmentId = state.getInt("fragmentId", ID_NULL);
		} else {
			navId = ID_NULL;
			fragmentId = ID_NULL;
		}

		AppActivity a = getAppActivity();
		FermataServiceUiBinder b = getMediaServiceBinder();
		Context ctx = a.getContext();
		b.getMediaSessionCallback().getSession().setSessionActivity(
				PendingIntent.getActivity(ctx, 0, new Intent(ctx, a.getClass()), FLAG_IMMUTABLE));
		b.getMediaSessionCallback().addAssistant(this, isCarActivityNotMirror() ? 0 : 1);
		if (b.getCurrentItem() == null) b.getMediaSessionCallback().onPrepare();
		init();

		for (FermataAddon addon : AddonManager.get().getAddons()) {
			if (addon instanceof FermataActivityAddon)
				((FermataActivityAddon) addon).onActivityCreate(this);
		}

		String[] perms = getRequiredPermissions();
		// açılış bekçisi: sayfa gösterilmediyse / gövde gizli kaldıysa boş ekran + kabuk kalmasın
		App.get().getHandler().postDelayed(() -> yoldaStartupGuard("2,5 sn"), 2500);
		App.get().getHandler().postDelayed(() -> yoldaStartupGuard("6 sn"), 6000);
		a.checkPermissions(perms).onCompletion((result, fail) -> {
			if (fail != null) {
				if (!isCarActivityNotMirror()) Log.e(fail);
			} else {
				Log.d("Requested permissions: ", Arrays.toString(perms),
						". Result: " + Arrays.toString(result));
			}

			// araç her bağlanışta ana ekranla açılır: son sayfa (YouTube / tarayıcı) araçta boş görünüyordu
			if ((fragmentId != ID_NULL) && !isCarActivity()) {
				setActiveNavItemId(navId);
				showFragment(fragmentId);
				return;
			}

			if ((intent != null) && !Intent.ACTION_MAIN.equals(intent.getAction())) {
				handleIntent(intent).onCompletion((r, err) -> {
					if (err != null) Log.e(err, "Failed to handle intent ", intent);
					if ((r == null) || !r) defaultIntent();
				});
			} else {
				defaultIntent();
			}
		});
	}

	@Override
	protected void onActivityNewIntent(Intent intent) {
		super.onActivityNewIntent(intent);
		yoldaLeavePip();
		handleIntent(intent);
	}

	/**
	 * Uygulama küçük penceredeyken (Video + harita) başlatıcıdan / bildirimden yeniden açılınca tam ekrana dön:
	 * küçük pencere odak almadığı için gelen dokunuşlar boşa gidiyor, Android "yanıt vermiyor" diyordu (R3).
	 */
	private void yoldaLeavePip() {
		try {
			android.app.Activity act = (android.app.Activity) getAppActivity();
			if ((android.os.Build.VERSION.SDK_INT >= 26) && act.isInPictureInPictureMode()) {
				android.app.ActivityManager am = act.getSystemService(android.app.ActivityManager.class);
				am.moveTaskToFront(act.getTaskId(), 0);
				me.aap.fermata.ui.fragment.YoldaLog.add("Küçük pencereden tam ekrana dönüldü");
			}
		} catch (Throwable ex) {
			me.aap.fermata.ui.fragment.YoldaLog.add("Küçük pencereden çıkılamadı: " + ex.getClass().getSimpleName());
		}
	}

	private FutureSupplier<Boolean> handleIntent(Intent intent) {
		if (INTENT_ACTION_FINISH.equals(intent.getAction())) {
			finish();
			return completed(true);
		}
		// Yolda bildirimleri: "yolda_open" = trip → yolculuk özeti
		String yo = intent.getStringExtra("yolda_open");
		if ("trip".equals(yo)) {
			intent.removeExtra("yolda_open");
			App.get().getHandler().postDelayed(() -> showFragment(R.id.yolda_trip_fragment), 300);
			return completed(true);
		}

		// Paylaş → Yolda (Mola'dan): YouTube bağlantısı, yayın adresi, sayfa ya da aranacak yazı
		if (me.aap.fermata.ui.fragment.YoldaShare.handle(this, intent)) return completed(true);

		for (FermataAddon a : AddonManager.get().getAddons()) {
			if (a.handleIntent(this, intent)) return completed(true);
		}

		Uri u = intent.getData();

		if (u != null) {
			if (INTENT_SCHEME.equals(u.getScheme())) {
				String action = u.getHost();
				if (action == null) return completed(false);
				String id = u.getPath();
				if (id == null) return completed(false);
				id = new String(Base64.decode(id.substring(1), URL_SAFE), US_ASCII);

				if (INTENT_ACTION_OPEN.equals(action)) {
					goToItem(id).map(MiscUtils::nonNull);
					return completed(true);
				} else if (INTENT_ACTION_PLAY.equals(action)) {
					goToItem(id).map(i -> {
						if (!(i instanceof PlayableItem)) return false;
						getMediaServiceBinder().playItem((PlayableItem) i);
						return true;
					});
					return completed(true);
				}
			} else if (Intent.ACTION_VIEW.equals(intent.getAction())) {
				PlayableItem i = new IntentPlayable(this, u);
				getMediaServiceBinder().stop();
				post(() -> {
					if (!(getActiveFragment() instanceof MediaLibFragment))
						goToCurrent().onSuccess(v -> getMediaServiceBinder().playItem(i));
					else getMediaServiceBinder().playItem(i);
				});
			}
		}

		return completed(false);
	}

	/**
	 * Açılışta boş ekran + kabuk kalmasın (ana ekran düğmesine basınca geliyordu): etkin sayfa yoksa, gizli ya da
	 * görünümü yoksa, gövde gizli kaldıysa ya da çalan video yokken gövde video kipindeyse düzeltilir; günlüğe yazılır.
	 */
	void yoldaStartupGuard(String when) {
		try {
			// araç ekranı (CarActivity) android Activity değil: önceden burada ClassCastException ile bekçi araçta hiç çalışmıyordu
			android.app.Activity act = (getAppActivity() instanceof android.app.Activity aa) ? aa : null;
			if ((act != null) && (act.isFinishing() || act.isDestroyed())) return;
			var f = getActiveFragment();
			String fix = null;
			android.content.Intent li = (act != null) ? act.getIntent() : getIntent();
			boolean launcher = yoldaRestored && ((li == null) || android.content.Intent.ACTION_MAIN.equals(li.getAction()));
			if (isCarActivity() && when.startsWith("2,5")) {
				yoldaCarGuardDone = true;
				// araçta açılışta tema zemini + kabuk kalıyordu, kabuktaki ⌂ ile düzeliyordu: aynısı kendiliğinden.
				// Hangi durumun araya girdiği günlüğe yazılır (Şimdi çalıyor, iç sayfa, gövde kipi, boş ana sayfa).
				BodyLayout cb = getBody();
				String st = "sayfa " + ((f != null) ? f.getClass().getSimpleName() : "yok")
						+ (me.aap.fermata.ui.view.YoldaNowPlaying.isShown(this) ? " · Şimdi çalıyor açık" : "")
						+ (yoldaHomeInner() ? " · iç sayfa açık" : "")
						+ ((cb != null) ? (" · gövde " + cb.getMode() + ((cb.getVisibility() != VISIBLE) ? " gizli" : "")) : "")
						+ (((f instanceof me.aap.fermata.ui.fragment.YoldaDeckFragment dd) && dd.looksEmpty()) ? " · ana sayfa boş" : "");
				me.aap.fermata.ui.fragment.YoldaLog.add("Araç açılışı (" + when + "): " + st + " → ana sayfa");
				// Şimdi çalıyor yalnız dokunuşla / sesle açılır, önceki oturumdan kalmaz: yavaş açılan ekranda denetim
				// geç gelince kullanıcının yeni açtığı oynatıcıyı kapatıyordu. Arkadaki sayfa yine ana sayfaya alınır.
				if (me.aap.fermata.ui.view.YoldaNowPlaying.isShown(this)) {
					if (f instanceof me.aap.fermata.ui.fragment.YoldaDeckFragment dd) dd.closeInner();
					else showFragment(R.id.home_fragment);
				} else yoldaGoHome();
			} else if (launcher && (f != null) && (getActiveFragmentId() != R.id.home_fragment) && when.startsWith("2,5")) {
				// simgeden açılış: her zaman ana sayfa (önceki oturumun boş kalan sayfası + kabuk geliyordu)
				fix = (isCarActivity() ? "araç " : "") + f.getClass().getSimpleName() + " ile açılmıştı";
				showFragment(R.id.home_fragment);
			} else if (f == null) {
				fix = "sayfa yoktu";
				defaultIntent();
			} else if (f.isHidden() || (f.getView() == null) || !f.isAdded()) {
				fix = "sayfa " + (f.isHidden() ? "gizliydi" : "görünümsüzdü");
				showFragment(R.id.home_fragment);
			}
			BodyLayout b = getBody();
			boolean nowPlaying = me.aap.fermata.ui.view.YoldaNowPlaying.isShown(this);
			if ((b != null) && (b.getVisibility() != VISIBLE) && !nowPlaying) { // Şimdi çalıyor kapanmış, gövde gizli kalmış
				b.setVisibility(VISIBLE);
				fix = ((fix == null) ? "" : fix + ", ") + "gövde gizliydi";
			}
			if ((b != null) && b.isVideoMode() && !yoldaUserFull) {
				var cb = getMediaSessionCallback();
				var eng = cb.getEngine();
				var src = (eng != null) ? eng.getSource() : null;
				if ((src == null) || !src.isVideo()) { // çalan video yok ama tam ekran video kipi: boş siyah ekran
					b.setMode(BodyLayout.Mode.FRAME);
					fix = ((fix == null) ? "" : fix + ", ") + "gövde video kipindeydi";
				}
			}
			if ((b != null) && b.isFrameMode()) { // liste kipinde sayfa alanı görünür olmalı
				View sr = b.findViewById(R.id.swiperefresh);
				if ((sr != null) && (sr.getVisibility() != VISIBLE)) {
					sr.setVisibility(VISIBLE);
					fix = ((fix == null) ? "" : fix + ", ") + "sayfa alanı gizliydi";
				}
			}
			// ana sayfa kurulmuş ama içi boş (ölçüsüz / kartsız): yeniden kur
			if ((getActiveFragment() instanceof me.aap.fermata.ui.fragment.YoldaDeckFragment d) && d.looksEmpty()) {
				View dv = d.getView();
				BodyLayout bd = getBody();
				if ((dv != null) && (dv.getHeight() == 0) && (bd != null) && (bd.getHeight() > 0)) {
					// Gövde dolu ama sayfa 0 yükseklikte (ekran ayarları art arda değişince görüldü; yeniden kurmak
					// düzeltmiyordu): zinciri günlüğe yaz, sıfır yükseklikli kapları yeniden ölçtür
					me.aap.fermata.ui.fragment.YoldaLog.add("Ana sayfa 0 yükseklikte: " + heightChain(dv, bd));
					for (View v = dv; v != null; v = (v.getParent() instanceof View pv) ? pv : null) {
						v.forceLayout();
						if (v == bd) break;
					}
					bd.requestLayout();
				}
				d.forceRebuild();
				fix = ((fix == null) ? "" : fix + ", ") + "ana sayfa boştu";
			}
			// düzen (v5 sütunu / kabuk) şimdiki ekrana göre: açılışta kabuk kalmasın
			boolean shellOut = !yoldaShellOut.isEmpty();
			applyYoldaRail();
			if (shellOut != !yoldaShellOut.isEmpty()) fix = ((fix == null) ? "" : fix + ", ") + "düzen yenilendi";
			if (fix != null) me.aap.fermata.ui.fragment.YoldaLog.add("Açılış bekçisi (" + when + "): " + fix + ", düzeltildi");
		} catch (Throwable ex) {
			me.aap.fermata.ui.fragment.YoldaLog.add("Açılış bekçisi: " + ex.getClass().getSimpleName());
		}
	}

	private void defaultIntent() {
		if (getActiveFragment() != null) {
			checkUpdates();
			return;
		}

		String showAddon = getPrefs().getShowAddonOnStartPref();
		if (showAddon != null) {
			FermataAddon addon = AddonManager.get().getAddon(showAddon);

			if (addon instanceof FermataFragmentAddon) {
				showFragment(((FermataFragmentAddon) addon).getFragmentId());
				checkUpdates();
				return;
			}
		}

		// Yolda: telefonda araç modu hazır değilse önce kurulum ekranı; araçta ve hazırsa ana ekran
		// Yolda araç ekranında bir kez açıldıysa Android Auto tarafı tamam demektir
		if (isCarActivityNotMirror()) me.aap.fermata.ui.fragment.YoldaInstaller.markSeenInCar(getContext());
		if (!isCarActivity() && !skipSetupThisRun
				&& (!me.aap.fermata.ui.fragment.YoldaInstaller.isCarReady(getContext())
				|| !me.aap.fermata.ui.fragment.YoldaInstaller.seenInCar(getContext()))) {
			showFragment(R.id.yolda_setup_fragment);
		} else {
			// İlk açılışta alt menüde Ana sayfa etkin görünsün: menü düğmeleri sayfadan sonra
			// kurulduğunda da seçili gelmesi için etkin öğe önceden ayarlanır, kurulunca bir daha işaretlenir.
			if (getActiveNavItemId() == View.NO_ID || getActiveNavItemId() == 0)
				setActiveNavItemId(R.id.home_fragment);
			showFragment(R.id.home_fragment);
			App.get().getHandler().postDelayed(this::selectHomeNavButton, 300);
		}
		checkUpdates();
	}

	/**
	 * Oynatıcı: simgeler beyaz, oynat/duraklat ortada parlayan cam daire içinde; dokunma alanları büyük.
	 */
	private void styleYoldaPlayer() {
		ControlPanelView cp = getControlPanel();
		if (cp == null) return;
		Context ctx = getContext();
		float d = ctx.getResources().getDisplayMetrics().density;
		int[] ids = {R.id.control_prev, R.id.control_rw, R.id.control_play_pause, R.id.control_ff,
				R.id.control_next, R.id.show_hide_bars_icon, R.id.control_menu_button_icon, R.id.control_close_icon};
		for (int id : ids) {
			View v = cp.findViewById(id);
			if (v instanceof android.widget.ImageView iv) {
				iv.setImageTintList(android.content.res.ColorStateList.valueOf(0xFFFFFFFF));
				iv.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
			}
		}
		// Yan düğmeler: simge yüksekliğin ~%55'i, ortada; oynat düğmesi ortada tam daire içinde
		for (int id : new int[]{R.id.control_prev, R.id.control_rw, R.id.control_ff, R.id.control_next,
				R.id.control_play_pause}) {
			View v = cp.findViewById(id);
			if (v == null) continue;
			boolean isPlay = (id == R.id.control_play_pause);
			v.setBackground(null);
			v.addOnLayoutChangeListener((view, l, t, r, b, ol, ot, or, ob) -> {
				int h = b - t;
				if ((h <= 0) || (h == ob - ot)) return; // yalnız yükseklik değişince (ilk açılış, döndürme)
				int pv = Math.round(h * 0.22f); // hepsi aynı: oynat simgesinin çizimi ortalı değil, büyütünce kayıyordu
				view.setPadding(0, pv, 0, pv);
			});
		}
		int ip = Math.round(4 * d);
		View close = cp.findViewById(R.id.control_close_icon);
		if (close != null) close.setPadding(ip, ip, ip, ip);
		for (int id : new int[]{R.id.seek_time, R.id.seek_total}) {
			View v = cp.findViewById(id);
			if (v instanceof android.widget.TextView tv) tv.setTextColor(0xE6FFFFFF);
		}
		cp.useYoldaBar(); // Apple Music / Spotify tarzı tek satır oynatıcı
		int p = Math.round(4 * d);
		int oldV = cp.getPaddingTop() + cp.getPaddingBottom();
		cp.setPadding(Math.round(10 * d), p, Math.round(10 * d), p);
		android.view.ViewGroup.LayoutParams clp = cp.getLayoutParams();
		if ((clp != null) && (clp.height > 0)) {
			clp.height += 2 * p - oldV; // oynat dairesi alttan kesilmesin
			cp.setLayoutParams(clp);
		}
		// Yüzen geri düğmesi: soluk halka yerine cam daire, beyaz ok
		if (floatingButton != null) {
			floatingButton.setBorderWidth(0);
			floatingButton.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0x40FFFFFF));
			floatingButton.setImageTintList(android.content.res.ColorStateList.valueOf(0xFFFFFFFF));
			floatingButton.setAlpha(0.95f);
		}
	}

	/** Görünümün kısa kenarı kadar, ortalanmış daire (geniş düğmede yayvan hap olmasın). */
	private static final class CircleDrawable extends android.graphics.drawable.Drawable {
		private final android.graphics.Paint fill = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
		private final android.graphics.Paint edge = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);

		CircleDrawable(int fillColor, int edgeColor, int edgeWidth) {
			fill.setColor(fillColor);
			edge.setColor(edgeColor);
			edge.setStyle(android.graphics.Paint.Style.STROKE);
			edge.setStrokeWidth(edgeWidth);
		}

		@Override
		public void draw(@NonNull android.graphics.Canvas c) {
			android.graphics.Rect r = getBounds();
			float rad = Math.min(r.width(), r.height()) / 2f - edge.getStrokeWidth() - 2;
			if (rad <= 0) return;
			c.drawCircle(r.exactCenterX(), r.exactCenterY(), rad, fill);
			c.drawCircle(r.exactCenterX(), r.exactCenterY(), rad, edge);
		}

		@Override
		public void setAlpha(int a) {
			fill.setAlpha(a);
		}

		@Override
		public void setColorFilter(@Nullable android.graphics.ColorFilter cf) {
			fill.setColorFilter(cf);
		}

		@Override
		public int getOpacity() {
			return android.graphics.PixelFormat.TRANSLUCENT;
		}
	}

	private void selectHomeNavButton() {
		if (getActiveFragmentId() != R.id.home_fragment) return;
		NavBarView nb = getNavBar();
		if (nb == null) return;
		for (int i = 0; i < nb.getChildCount(); i++) {
			View c = nb.getChildAt(i);
			c.setSelected(c.getId() == R.id.home_fragment);
		}
		setActiveNavItemId(R.id.home_fragment);
	}

	/** Kurulum ekranı "Şimdi değil" ile atlandıysa bu açılışta bir daha gösterme. */
	public static boolean skipSetupThisRun;

	private void checkUpdates() {
		if (!AUTO) return;
		if (getAppActivity() instanceof MainActivity a) a.uninstallControl().thenRun(() -> {
			if (getPrefs().getCheckUpdatesPref()) a.checkUpdates();
		});
	}

	@Override
	protected void setUncaughtExceptionHandler() {
		if (!AUTO || getAppActivity().isCarActivity()) return;
		super.setUncaughtExceptionHandler();
	}

	@Override
	protected void onActivitySaveInstanceState(@NonNull Bundle outState) {
		super.onActivitySaveInstanceState(outState);
		// sistem yeniden kurduğunda da (tema, bellek, yön) açık sayfa korunur; süreç öldükten sonra
		// başlatıcıdan açılış ana sayfaya döner (yoldaStartupGuard)
		outState.putInt("navId", getActiveNavItemId());
		outState.putInt("fragmentId", getActiveFragmentId());
	}

	public void recreate() {
		if (AUTO && isCarActivityNotMirror()) showAlert(getContext(), R.string.please_restart_app);
		else getHandler().post(super::recreate);
	}

	/** Araç ekranı en son ne zaman arka plana geçti (yeniden bağlanınca ana ekran). */
	private long carPausedAt;

	@Override
	public void onActivityResume() {
		super.onActivityResume();
		checkMirroringMode(true);
		if (isCarActivity() && (carPausedAt > 0))
			me.aap.fermata.ui.fragment.YoldaLog.add("Araç ekranı öne geldi (" + ((android.os.SystemClock.elapsedRealtime() - carPausedAt) / 1000) + " sn sonra)");
		if (isCarActivity() && (carPausedAt > 0)
				&& (android.os.SystemClock.elapsedRealtime() - carPausedAt > 15_000)) {
			// araçtan inip yeniden bağlanınca son sayfa (YouTube, tarayıcı) değil ana ekran: o sayfa araçta boş kalıyordu;
			// ana sayfadayken de (tema zemini + kabuk kalıyordu, ⌂ ile düzeliyordu) ⌂'nin yaptığı yapılır
			me.aap.fermata.ui.fragment.YoldaLog.add("Araç yeniden bağlandı: ana ekran açıldı");
			yoldaGoHome();
		}
		long away = isCarActivity() ? ((carPausedAt > 0) ? (android.os.SystemClock.elapsedRealtime() - carPausedAt) : 0)
				: ((phonePausedAt != 0) ? (android.os.SystemClock.elapsedRealtime() - phonePausedAt) : 0);
		phonePausedAt = 0;
		if ((away > 0) && !isVideoMode()) yoldaStep("karşılama", () -> carHello(false, away)); // eski ekran yeniden kullanıldı: kurulum çalışmaz
		carPausedAt = 0;
		me.aap.fermata.ui.view.YoldaStyle.toastHost(this); // servisten gelen bilgi yazısı açık ekrana düşsün
		me.aap.fermata.ui.fragment.YoldaWake.resumed(this); // "Merhaba Yolda" dinlemeye başla (açıksa)
		for (FermataAddon addon : AddonManager.get().getAddons()) {
			if (addon instanceof FermataActivityAddon)
				((FermataActivityAddon) addon).onActivityResume(this);
		}
	}

	@Override
	protected void onActivityPause() {
		super.onActivityPause();
		if (isCarActivity()) {
			carPausedAt = android.os.SystemClock.elapsedRealtime();
			me.aap.fermata.ui.fragment.YoldaLog.add("Araç ekranı arka planda (harita / başka uygulama)" + (isVideoMode() ? " · video açıktı" : ""));
		}
		else phonePausedAt = android.os.SystemClock.elapsedRealtime();
		me.aap.fermata.ui.fragment.YoldaWake.pause(this); // yalnız bu ekran dinliyorsa durur
		if (!isCarActivity() && (speechListener != null)) { // telefonda uygulamadan çıkıldı: sesli asistan da mikrofonu bıraksın
			SpeechListener sl = speechListener;
			speechListener = null;
			sl.destroy();
		}
		for (FermataAddon addon : AddonManager.get().getAddons()) {
			if (addon instanceof FermataActivityAddon)
				((FermataActivityAddon) addon).onActivityPause(this);
		}
	}

	@Override
	public void onActivityDestroy() {
		yoldaDestroyed = true;
		if (themeListener != null) getContext().getApplicationContext().getSharedPreferences(
				me.aap.fermata.ui.view.YoldaStyle.PREFS, Context.MODE_PRIVATE).unregisterOnSharedPreferenceChangeListener(themeListener);
		super.onActivityDestroy();
		me.aap.fermata.ui.fragment.YoldaMemWatch.tidySoon();
		me.aap.fermata.ui.fragment.YoldaWake.forget(this);
		me.aap.fermata.ui.view.YoldaNavStrip.uninstall(this);
		me.aap.fermata.ui.fragment.YoldaRadar.removeListener(parkListener);
		if (MediaSessionCallback.yoldaIdleNav == idleNavFn) MediaSessionCallback.yoldaIdleNav = null;
		if (radarAttached) {
			radarAttached = false;
			me.aap.fermata.ui.fragment.YoldaRadar.detach(getContext());
		}
		if (jankOff != null) {
			jankOff.run();
			jankOff = null;
		}
		themeTickOn = false;
		App.get().getHandler().removeCallbacks(autoThemeTick);
		if (themeListener != null) {
			getContext().getApplicationContext().getSharedPreferences(me.aap.fermata.ui.view.YoldaStyle.PREFS,
					Context.MODE_PRIVATE).unregisterOnSharedPreferenceChangeListener(themeListener);
			themeListener = null;
		}
		if (memCallbacks != null) {
			try {
				App.get().unregisterComponentCallbacks(memCallbacks);
			} catch (Throwable ignore) {
			}
			memCallbacks = null;
		}
		handler.close();
		getMediaServiceBinder().getMediaSessionCallback().removeAssistant(this);
		getPrefs().removeBroadcastListener(this);
		if (speechListener != null) speechListener.destroy();

		for (FermataAddon addon : AddonManager.get().getAddons()) {
			if (addon instanceof FermataActivityAddon)
				((FermataActivityAddon) addon).onActivityDestroy(this);
		}

		if (me.aap.utils.BuildConfig.D) {
			boolean leaks = ListenerLeakDetector.hasLeaks((b, l) -> {
				if (l instanceof ExportedItem.ListenerWrapper)
					l = ((ExportedItem.ListenerWrapper) l).getListener();
				// pencereye hâlâ bağlı görünüm (oynatıcı çubuğu vb.) onDetachedFromWindow'da kendini siler: denetim
				// onDestroy'da, pencere sökülmeden önce çalışıyor; her kapanışta sahte "sızıntı" yazıyordu
				if ((l instanceof android.view.View) && ((android.view.View) l).isAttachedToWindow()) return false;
				if (l instanceof Key.PrefsListener) return false;
				if (l instanceof FermataAddon) return false;
				if (l instanceof AtvInterface) return false;
				if ((l instanceof DefaultMediaLib) && (b instanceof DefaultMediaLib)) return false;
				if ((l instanceof MediaEngineManager) && (b instanceof DefaultMediaLib)) return false;
				return (!(l instanceof AddonManager)) ||
						(b != FermataApplication.get().getPreferenceStore());
			});
			if (leaks) Log.e(new IllegalStateException("Listener leaks detected!"));
		}
	}

	public void onActivityFinish() {
		super.onActivityFinish();
	}

	@NonNull
	@Override
	public FermataActivity getAppActivity() {
		return (FermataActivity) super.getAppActivity();
	}

	/** Video ekranda mı (tam ekran video ya da YouTube sayfası): radar uyarısı videonun üstünde gösterilir. */
	public boolean yoldaVideoOnScreen() {
		if (videoMode) return true;
		int id = getActiveFragmentId();
		return id == R.id.youtube_fragment;
	}

	public boolean isCarActivity() {
		return AUTO && getAppActivity().isCarActivity() || FermataApplication.get().isMirroringMode();
	}

	public boolean isCarActivityNotMirror() {
		return isCarActivity();
	}

	@NonNull
	public MainActivityPrefs getPrefs() {
		return Prefs.instance;
	}

	@NonNull
	public PlaybackControlPrefs getPlaybackControlPrefs() {
		return getMediaServiceBinder().getMediaSessionCallback().getPlaybackControlPrefs();
	}

	public static void setTheme(Context ctx, boolean auto) {
		@StyleRes int theme = switch (Prefs.instance.getThemePref(auto)) {
			case MainActivityPrefs.THEME_LIGHT -> R.style.AppTheme_Light;
			case MainActivityPrefs.THEME_SYSTEM -> {
				if ((ctx.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) ==
						Configuration.UI_MODE_NIGHT_YES)
					yield R.style.AppTheme_Dark;
				else yield R.style.AppTheme_Light;
			}
			case MainActivityPrefs.THEME_BLACK -> R.style.AppTheme_Black;
			case MainActivityPrefs.THEME_STAR_WARS -> R.style.AppTheme_BlackStarWars;
			case MainActivityPrefs.THEME_PURPLE -> R.style.AppTheme_Purple;
			case MainActivityPrefs.THEME_CLASSIC -> R.style.AppTheme_Classic;
			case MainActivityPrefs.THEME_YOLDA -> R.style.AppTheme_YoldaGlass;
			default -> R.style.AppTheme_Dark;
		};
		me.aap.fermata.ui.view.YoldaStyle.glassActive = (theme == R.style.AppTheme_YoldaGlass);
		ctx.setTheme(theme);
		if ((VERSION.SDK_INT >= VERSION_CODES.S) && (ctx instanceof Activity a)) {
			a.getSplashScreen().setSplashScreenTheme((me.aap.fermata.ui.view.YoldaStyle.glassActive && me.aap.fermata.ui.view.YoldaMetal.on(ctx)) ? R.style.AppTheme_YoldaGlass_Metal : theme);
		}
	}

	@Override
	public boolean interceptTouchEvent(MotionEvent e, Function<MotionEvent, Boolean> view) {
		if (AUTO && (e.getAction() == MotionEvent.ACTION_DOWN)) {
			FermataActivity a = getAppActivity();

			if (a.isInputActive()) {
				a.stopInput();
				return true;
			}
		}

		return super.interceptTouchEvent(e, view);
	}

	@Override
	public boolean isFullScreen() {
		if (videoMode || getPrefs().getFullscreenPref(this)) {
			if (isCarActivityNotMirror()) {
				FermataServiceUiBinder b = getMediaServiceBinder();
				return !b.getMediaSessionCallback().getPlaybackControlPrefs().getVideoAaShowStatusPref();
			} else {
				return true;
			}
		} else {
			return false;
		}
	}

	public boolean isGridView() {
		ActivityFragment f = getActiveFragment();

		if ((f instanceof MediaLibFragment) && ((MediaLibFragment) f).isGridSupported()) {
			return getPrefs().getGridViewPref(this);
		} else {
			return false;
		}
	}

	@NonNull
	public FermataServiceUiBinder getMediaServiceBinder() {
		return mediaServiceBinder;
	}

	public MediaSessionCallback getMediaSessionCallback() {
		return getMediaServiceBinder().getMediaSessionCallback();
	}

	@NonNull
	public MediaLib getLib() {
		return getMediaServiceBinder().getLib();
	}

	@Nullable
	public PlayableItem getCurrentPlayable() {
		return getMediaServiceBinder().getCurrentItem();
	}

	public ToolBarView getToolBar() {
		return toolBar;
	}

	@Override
	public float getToolBarSize() {
		return getPrefs().getToolBarSizePref(this);
	}

	public NavBarView getNavBar() {
		return navBar;
	}

	@Override
	public float getNavBarSize() {
		return getPrefs().getNavBarSizePref(this);
	}

	public BodyLayout getBody() {
		return body;
	}

	public NavBarMediator getNavBarMediator() {
		return navBarMediator;
	}


	public ControlPanelView getControlPanel() {
		return controlPanel;
	}

	public FloatingButton getFloatingButton() {
		return floatingButton;
	}

	@Override
	public float getTextIconSize() {
		return getPrefs().getTextIconSizePref(this);
	}

	public boolean isBarsHidden() {
		return barsHidden;
	}

	public void setBarsHidden(boolean barsHidden) {
		App.get().getHandler().post(() -> {
			this.barsHidden = barsHidden;
			int visibility = barsHidden ? GONE : VISIBLE;
			ToolBarView tb = getToolBar();
			if (tb.getMediator() != ToolBarView.Mediator.Invisible.instance) tb.setVisibility(visibility);
			getNavBar().setVisibility(me.aap.fermata.ui.view.YoldaStyle.DECK ? GONE : visibility);
		});
	}

	public void setVideoMode(boolean videoMode, @Nullable VideoView v) {
		if (videoMode == this.videoMode) {
			// Küçük pencere → tam ekran (ikisi de video kipi): geri / ✕ düğmeleri yeniden hesaplanmalı;
			// önceden burada dönülüyordu, tam ekranda geri düğmesi bazen hiç gelmiyordu
			if (videoMode) {
				boolean inl = yoldaInlineVideo && (getBody() != null)
						&& getBody().isBothMode() && (getActiveFragmentId() == R.id.home_fragment);
				showYoldaBack(!inl);
				me.aap.fermata.ui.view.YoldaQualityPill.update(this);
			}
			return;
		}
		ControlPanelView cp = getControlPanel();

		if (videoMode) {
			this.videoMode = true;
			setSystemUiVisibility();
			keepScreenOn(true);
			cp.enableVideoMode(v);
		} else {
			this.videoMode = false;
			setSystemUiVisibility();
			keepScreenOn(false);
			if (cp != null) cp.disableVideoMode();
		}
		// Pano'daki küçük video penceresinde tam ekran düğmeleri (geri, kanallar) Pano'nun üstüne binmesin
		boolean inline = videoMode && yoldaInlineVideo && (getBody() != null)
				&& getBody().isBothMode() && (getActiveFragmentId() == R.id.home_fragment);
		showYoldaBack(videoMode && !inline);
		me.aap.fermata.ui.view.YoldaQualityPill.update(this); // video izlerken sağ üstte kalite düğmesi
		updateBodyTopPadding(); // tam ekran videoda soldaki pay kalkar
		me.aap.fermata.ui.view.YoldaNavStrip.sync(this); // tam ekran videoda yol şeridi yok
		if (!videoMode) yoldaV5Full = false;
		applyYoldaRail();
		if (cp != null) cp.yoldaRefreshVisibility();

		if (!checkMirroringMode(false)) {
			MainActivityPrefs p = getPrefs();

			if (p.getChangeBrightnessPref()) {
				if (videoMode) {
					brightness = getBrightness();
					setBrightness(p.getBrightnessPref());
				} else {
					setBrightness(brightness);
				}
			}
			if (p.getLandscapeVideoPref()) {
				if (videoMode) {
					getAppActivity().setRequestedOrientation(SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
				} else {
					getAppActivity().setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR);
				}
			}
		}

		fireBroadcastEvent(FRAGMENT_CONTENT_CHANGED);
	}

	private boolean checkMirroringMode(boolean clearFlags) {
		if (!AUTO) return false;
		var screenOnFlags =
				FLAG_KEEP_SCREEN_ON | FLAG_TURN_SCREEN_ON | FLAG_DISMISS_KEYGUARD | FLAG_SHOW_WHEN_LOCKED;
		var app = FermataApplication.get();
		if (!app.isMirroringMode()) {
			if (clearFlags) getWindow().clearFlags(screenOnFlags);
			return false;
		}
		setFullScreen(true);
		getWindow().addFlags(screenOnFlags);
		getAppActivity().setRequestedOrientation(
				app.isMirroringLandscape() ? SCREEN_ORIENTATION_SENSOR_LANDSCAPE :
						SCREEN_ORIENTATION_SENSOR_PORTRAIT);
		return true;
	}

	public void keepScreenOn(boolean on) {
		if (on) getWindow().addFlags(FLAG_KEEP_SCREEN_ON);
		else getWindow().clearFlags(FLAG_KEEP_SCREEN_ON);
	}

	public int getBrightness() {
		return Settings.System.getInt(getContext().getContentResolver(), SCREEN_BRIGHTNESS, 255);
	}

	public void setBrightness(int br) {
		try {
			Settings.System.putInt(getContext().getContentResolver(), SCREEN_BRIGHTNESS, br);
		} catch (SecurityException ex) {
			Log.e(ex, "Failed to change brightness");
		}
	}

	public boolean isVideoMode() {
		return videoMode;
	}

	/** Geri sol sütunda / sayfa çubuğunda: yüzen ← düğmesi yazıların üstüne biniyordu. Tam ekran videoda kendi geri düğmemiz var. */
	@Override
	public boolean hidesPlainFloatingButton() {
		return me.aap.fermata.ui.view.YoldaStyle.DECK;
	}

	public void setContentLoading(FutureSupplier<?> contentLoading) {
		if (this.contentLoading != null) {
			this.contentLoading.cancel();
			this.contentLoading = null;
		}

		if (contentLoading.isDone()) {
			yoldaLoading();
			return;
		}

		var cl = this.contentLoading = contentLoading.main();
		cl.onCompletion((r, f) -> {
			if ((f != null) && !isCancellation(f)) Log.d(f);
			if (this.contentLoading == cl) {
				this.contentLoading = null;
				yoldaLoading();
			}
		});
		yoldaLoading();
		// site hiç "bitti" demezse halka sonsuza dek dönmesin
		App.get().getHandler().postDelayed(() -> {
			if (this.contentLoading == cl) {
				this.contentLoading = null;
				yoldaLoading();
			}
		}, 25_000);
	}

	/**
	 * Tepedeki yükleniyor halkası yalnız açılan videonun ve web sayfalarının üstünde görünür. Yolda'nın kendi
	 * sayfalarında (harita, müzik, ana ekran) şarkı açılırken arama kutusunun üstünde dönüyordu (telefon, 27 Ara).
	 */
	public void yoldaLoading() {
		if (progressBar == null) return;
		if ((contentLoading != null) && loadingFits(isVideoMode(), getActiveFragmentId())) progressBar.show();
		else progressBar.hide();
	}

	public boolean loadingFits(boolean video, int page) {
		if (video) return true;
		if (page == R.id.home_fragment) return false;
		try {
			return !getContext().getResources().getResourceEntryName(page).startsWith("yolda_");
		} catch (Exception ex) {
			return false; // sayfa yok
		}
	}

	public void backToNavFragment() {
		int id = getActiveNavItemId();
		showFragment((id == ID_NULL) ? R.id.folders_fragment : id);
	}

	@Override
	protected int getFrameContainerId() {
		return R.id.frame_layout;
	}

	@Nullable
	@Override
	public ActivityFragment showFragment(int id, Object input) {
		// sayfa kurulmadan önce: dar ekranda iç sayfada sayfa çubuğu olacak (arama kutuları kabuk payı bırakmasın)
		android.content.res.Configuration pcfg = getContext().getResources().getConfiguration();
		yoldaPaged = me.aap.fermata.ui.view.YoldaStyle.DECK
				&& !me.aap.fermata.ui.view.YoldaStyle.v5Wanted(getContext())
				&& ((id != R.id.home_fragment) || ((pcfg.screenWidthDp > pcfg.screenHeightDp) && ((pcfg.screenWidthDp >= 560) || isCarActivity()))); // araçta dar ekranda da // dar yatay ana sayfada da sütun
		if (isCarActivity()) {
			try {
				me.aap.fermata.ui.fragment.YoldaLog.add("araç ekranı: " + getContext().getResources().getResourceEntryName(id));
			} catch (Exception ignore) {
			}
		}
		// Yolda: TV'ye girince klasör menüsü yerine kart ekranı (sesli aramada ve "Gelişmiş" düğmesinde atlanır)
		if ((id == R.id.tv_fragment) && !me.aap.fermata.ui.fragment.ChannelsFragment.consumeBypass())
			id = R.id.yolda_channels_fragment;
		BodyLayout b = getBody();
		// Yolda: video oynarken başka ekrana geçince gövde bölünmez (kartlar yarım ekrana düşüp küçülüyordu);
		// ses sürer, videoya üstteki "▶ çalan" düğmesiyle dönülür. Bölünmüş ekran yalnız bilerek açılınca.
		if (b.isVideoMode()) b.setMode(me.aap.fermata.ui.view.YoldaStyle.DECK && !yoldaSplitOn
				? BodyLayout.Mode.FRAME : BodyLayout.Mode.BOTH);
		if (me.aap.fermata.ui.view.YoldaCarKeyboard.isOpen()) me.aap.fermata.ui.view.YoldaCarKeyboard.hide(); // ekran değişti
		int prev = getActiveFragmentId();
		if (!yoldaGoingBack && (prev != 0) && (prev != id)) { // geri düğmesi için ekran geçmişi
			yoldaHistory.push(prev);
			while (yoldaHistory.size() > 20) yoldaHistory.removeLast();
		}
		long t0 = android.os.SystemClock.uptimeMillis();
		ActivityFragment f, from = getActiveFragment();
		try {
			f = super.showFragment(id, input);
		} catch (IllegalArgumentException ex) { // kurulamayan sayfa (eklenti yok vb.): uygulama düşmesin
			if (!yoldaGoingBack && (prev != 0) && (prev != id) && !yoldaHistory.isEmpty()) yoldaHistory.pop();
			yoldaPageError = id + ": " + ex.getMessage();
			me.aap.fermata.ui.fragment.YoldaLog.add("Sayfa açılamadı (" + id + "): " + ex.getMessage());
			me.aap.fermata.ui.view.YoldaStyle.toast(getContext(), "Bu sayfa şu an açılamıyor");
			return null;
		}
		updateBodyTopPadding();
		if (prev != id) { // ekran geçişi süresi (ilk kare çizilene dek): yavaşsa tanı günlüğüne
			int fid = id;
			android.view.Choreographer.getInstance().postFrameCallback(ft -> {
				String nm;
				try {
					nm = getContext().getResources().getResourceEntryName(fid);
				} catch (Exception ex) {
					nm = String.valueOf(fid);
				}
				me.aap.fermata.ui.view.YoldaJank.took("Geçiş " + nm, t0, 0);
			});
		}
		// Yeni ekran yumuşakça gelsin (video oynarken ve aynı ekrana dönüşte yok)
		if ((prev != id) && !b.isVideoMode() && (f != null)) {
			boolean car = isCarActivity();
			if (!me.aap.fermata.ui.fragment.NavFragment.wide(this)) App.get().getHandler().post(() -> me.aap.fermata.ui.view.YoldaMotion.enter(f.getView(), car));
			else if ((prev == R.id.home_fragment) && (from != null) && (from.getView() != null)) me.aap.fermata.ui.view.YoldaMotion.recede(from.getView(), from::isHidden); // tam ekran harita kendi açılışını yapar
		}
		App.get().getHandler().post(() -> me.aap.fermata.ui.view.YoldaQualityPill.update(this)); // YouTube'a girince / çıkınca
		ControlPanelView cpv = getControlPanel();
		if (cpv != null) cpv.yoldaRefreshVisibility();
		return f;
	}

	/**
	 * Parçayı ekrana getirmeden hazırlar (yoksa kurulur ve gizli eklenir). Yolda Müzik, YouTube Music
	 * sayfasını arkada bu yolla açar: ekran YouTube'a geçmez.
	 */
	@Nullable
	public ActivityFragment ensureFragment(int id) {
		var fm = getSupportFragmentManager();
		for (Fragment f : fm.getFragments()) {
			if ((f instanceof ActivityFragment af) && (af.getFragmentId() == id)) return af;
		}
		ActivityFragment f;
		try {
			f = createFragment(id);
		} catch (Exception ex) {
			me.aap.fermata.ui.fragment.YoldaLog.add("Parça kurulamadı: " + ex);
			return null;
		}
		try {
			fm.beginTransaction().add(getFrameContainerId(), f).hide(f).commitNow();
		} catch (IllegalStateException busy) {
			// Başka bir ekran geçişi sürerken (ör. Müzik açılırken şarkı başlatıldı): hemen ardından kurulsun
			fm.beginTransaction().add(getFrameContainerId(), f).hide(f).commitAllowingStateLoss();
			me.aap.fermata.ui.fragment.YoldaLog.add("Parça sıraya alındı (geçiş sürüyordu)");
		}
		return f;
	}

	protected ActivityFragment createFragment(int id) {
		if (id == R.id.home_fragment) { // Yolda V2: yığılmış kart destesi
			return new me.aap.fermata.ui.fragment.YoldaDeckFragment();
		} else if (id == R.id.yolda_channels_fragment) {
			return new me.aap.fermata.ui.fragment.ChannelsFragment();
		} else if (id == R.id.yolda_nav_fragment) {
			return new me.aap.fermata.ui.fragment.NavFragment();
		} else if (id == R.id.yolda_pharmacy_fragment) {
			return new me.aap.fermata.ui.fragment.PharmacyFragment();
		} else if (id == R.id.yolda_radar_fragment) {
			return new me.aap.fermata.ui.fragment.RadarFragment();
		} else if (id == R.id.yolda_weather_fragment) {
			return new me.aap.fermata.ui.fragment.WeatherFragment();
		} else if (id == R.id.yolda_trip_fragment) {
			return new me.aap.fermata.ui.fragment.TripFragment();
		} else if (id == R.id.yolda_contacts_fragment) {
			return new me.aap.fermata.ui.fragment.ContactsFragment();
		} else if (id == R.id.yolda_park_fragment) {
			return new me.aap.fermata.ui.fragment.ParkFragment();
		} else if (id == R.id.yolda_fuel_fragment) {
			return new me.aap.fermata.ui.fragment.FuelFragment();
		} else if (id == R.id.yolda_history_fragment) {
			return new me.aap.fermata.ui.fragment.HistoryFragment();
		} else if (id == R.id.yolda_eq_fragment) {
			return new me.aap.fermata.ui.fragment.EqFragment();
		} else if (id == R.id.yolda_info_fragment) {
			return new me.aap.fermata.ui.fragment.InfoFragment();
		} else if (id == R.id.yolda_card_fragment) {
			return new me.aap.fermata.ui.fragment.CardPageFragment();
		} else if (id == R.id.yolda_theme_fragment) {
			return new me.aap.fermata.ui.fragment.ThemeFragment();
		} else if (id == R.id.yolda_status_fragment) {
			return new me.aap.fermata.ui.fragment.StatusFragment();
		} else if (id == R.id.yolda_nearby_fragment) {
			return new me.aap.fermata.ui.fragment.NearbyFragment();
		} else if (id == R.id.yolda_notes_fragment) {
			return new me.aap.fermata.ui.fragment.NotesFragment();
		} else if (id == R.id.yolda_menu_fragment) {
			return new me.aap.fermata.ui.fragment.YoldaMenuFragment();
		} else if (id == R.id.yolda_setup_fragment) {
			return new me.aap.fermata.ui.fragment.YoldaSetupFragment();
		} else if (id == R.id.yolda_music) {
			return new me.aap.fermata.ui.fragment.MusicFragment();
		} else if (id == R.id.yolda_youtube) {
			return new me.aap.fermata.ui.fragment.YoutubeHomeFragment();
		} else if (id == R.id.folders_fragment) {
			return new FoldersFragment();
		} else if (id == R.id.favorites_fragment) {
			return new FavoritesFragment();
		} else if (id == R.id.playlists_fragment) {
			return new PlaylistsFragment();
		} else if (id == R.id.settings_fragment) {
			return new SettingsFragment();
		} else if (id == R.id.audio_effects_fragment) {
			return new AudioEffectsFragment();
		} else if (id == R.id.subtitles_fragment) {
			return new SubtitlesFragment();
		}
		ActivityFragment f = FermataApplication.get().getAddonManager().createFragment(id);
		return (f != null) ? f : super.createFragment(id);
	}

	@Nullable
	public MediaLibFragment getActiveMediaLibFragment() {
		ActivityFragment f = getActiveFragment();
		return (f instanceof MediaLibFragment) ? (MediaLibFragment) f : null;
	}

	@Nullable
	public MainActivityFragment getActiveMainActivityFragment() {
		ActivityFragment f = getActiveFragment();
		return (f instanceof MainActivityFragment) ? (MainActivityFragment) f : null;
	}

	@Nullable
	public MediaLibFragment getMediaLibFragment(int id) {
		for (Fragment f : getSupportFragmentManager().getFragments()) {
			if (!(f instanceof MediaLibFragment m)) continue;
			if (m.getFragmentId() == id) return m;
		}

		return null;
	}

	public boolean hasCurrent() {
		PlayableItem pi = getMediaServiceBinder().getCurrentItem();
		return (pi != null) || (getLib().getPrefs().getLastPlayedItemPref() != null);
	}

	@Override
	public void onBackPressed() {
		if (me.aap.fermata.ui.fragment.YoldaGame.onBack(this)) return;
		if (me.aap.fermata.ui.fragment.YoldaRemote.onBack(this)) return; // telefon kumandası: arkadaki sayfa kapanmasın
		if (me.aap.fermata.ui.view.YoldaNowPlaying.close(this)) return; // önce "Şimdi çalıyor" kapanır
		BodyLayout b = getBody();
		if (yoldaV5Full && videoMode) { // v5: tam ekrandan alana dön (video sürer)
			setYoldaFull(false);
			return;
		}
		if ((b != null) && (b.isVideoMode() || b.isBothMode())) { // tam ekran / bölünmüş videodan çık: yayın sürer
			yoldaSplitOn = false;
			b.setMode(BodyLayout.Mode.FRAME);
			return;
		}
		if (yoldaLeaveSite()) return;
		super.onBackPressed();
	}

	/**
	 * Şarkı YouTube sayfasında çalarken o sayfa ekrandaysa Müzik sayfasına geçer. Sayfanın kendi "geri"si önceki adrese
	 * gidip şarkıyı kesiyordu.
	 * @return geçildiyse true
	 */
	public boolean yoldaLeaveSite() {
		if (videoMode || (getActiveFragmentId() != R.id.youtube_fragment)
				|| !me.aap.fermata.ui.view.YoldaNowPlaying.isMusic(getMediaSessionCallback())) return false;
		yoldaGoingBack = true; // site geçmişe girmesin: geri yine ona dönmesin
		try {
			showFragment(R.id.yolda_music);
		} finally {
			yoldaGoingBack = false;
		}
		return true;
	}

	/** Çalan ekranından Müzik sayfasına. */
	public void yoldaMusicPage() {
		if (!yoldaLeaveSite() && (getActiveFragmentId() != R.id.yolda_music)) showFragment(R.id.yolda_music);
	}

	/**
	 * Yolda: tam ekran video / YouTube tam ekranındayken menü gizli ve araçta geri tuşu yok; her zaman
	 * görünen geri düğmesi. Basınca tam ekrandan çıkılır, yayın sürer, oynatıcı çubuğu altta kalır
	 * (✕ ile kapatılabilir).
	 */
	@Nullable
	private View yoldaBack;

	private void showYoldaBack(boolean show) {
		View host = findViewById(R.id.main_activity);
		if (!(host instanceof ConstraintLayout cl)) return;
		if (!show) {
			if (yoldaFullBtn != null) yoldaFullBtn.setVisibility(GONE);
			if (yoldaBack != null) yoldaBack.setVisibility(GONE);
			if (yoldaSplit != null) yoldaSplit.setVisibility(GONE);
			if (yoldaPause != null) yoldaPause.setVisibility(GONE);
			if (yoldaClose != null) yoldaClose.setVisibility(GONE);
			return;
		}
		Context ctx = getContext();
		if (yoldaBack == null) {
			AppCompatImageView v = new AppCompatImageView(ctx);
			v.setImageResource(R.drawable.yi_left);
			v.setImageTintList(ColorStateList.valueOf(0xFFFFFFFF));
			int p = toIntPx(ctx, 13);
			v.setPadding(p, p, p, p);
			v.setBackground(me.aap.fermata.ui.view.YoldaStyle.glass(ctx,
					me.aap.fermata.ui.view.YoldaStyle.current(ctx), 999));
			v.setContentDescription("Geri");
			v.setClickable(true);
			v.setFocusable(true);
			v.setElevation(toIntPx(ctx, 25));
			v.setOnClickListener(x -> yoldaBackPressed());
			int s = toIntPx(ctx, isCarActivity() ? 56 : 52);
			ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(s, s);
			lp.startToStart = ConstraintLayout.LayoutParams.PARENT_ID;
			lp.topToTop = ConstraintLayout.LayoutParams.PARENT_ID;
			lp.leftMargin = toIntPx(ctx, 16);
			lp.topMargin = me.aap.fermata.ui.view.YoldaStyle.cutoutTop(ctx) + toIntPx(ctx, 14);
			cl.addView(v, lp);
			yoldaBack = v;
		}
		showSplitButton(cl);
		showCloseButton(cl);
		showFullButton(cl);
		anchorVideoButtons();
		applyVideoUi(false);
	}

	/** Videonun üstündeki düğmeler (geri, kalite, tam ekran, ✕) görünür mü; yalnız ekrana dokununca (kullanıcı isteği 27 Ara). */
	private boolean yoldaVideoUi;
	private int yoldaVideoUiStamp;

	public boolean isYoldaVideoUi() {
		return yoldaVideoUi || ((getBody() != null) && getBody().isBothMode()); // bölünmüş ekranda dokununca video büyür: düğmeler hep durur
	}

	/** Videonun üstündeki düğmeleri göster / gizle (alttaki çubukla birlikte). */
	public void yoldaVideoUi(boolean show) {
		yoldaVideoUiStamp++;
		yoldaVideoUi = show;
		applyVideoUi(true);
	}

	/** Düğmeleri göster, süre dolunca kendiliğinden gizle. */
	public void yoldaVideoUiFor(long ms) {
		yoldaVideoUi(true);
		int st = yoldaVideoUiStamp;
		App.get().getHandler().postDelayed(() -> {
			if (st == yoldaVideoUiStamp) yoldaVideoUi(false);
		}, ms);
	}

	private void applyVideoUi(boolean anim) {
		if (!videoMode || (yoldaBack == null) || (yoldaBack.getVisibility() == GONE) && (yoldaClose != null) && (yoldaClose.getVisibility() == GONE)) {
			me.aap.fermata.ui.view.YoldaQualityPill.update(this);
			return;
		}
		boolean on = isYoldaVideoUi();
		for (View v : new View[]{yoldaBack, yoldaSplit, yoldaClose, yoldaFullBtn}) {
			if ((v == null) || ((v != yoldaBack) && (v.getVisibility() == GONE))) continue;
			videoUi(v, on, anim);
		}
		updatePauseButton(on, anim);
		me.aap.fermata.ui.view.YoldaQualityPill.update(this);
	}

	/** TV'de geri düğmesinin yanında duraklat / sürdür (alttaki çubuk yok). */
	@Nullable
	private AppCompatImageView yoldaPause;

	private void updatePauseButton(boolean on, boolean anim) {
		AppCompatImageView v = yoldaPause;
		if (!me.aap.fermata.ui.view.YoldaChannelRail.tvNow(this)) {
			if (v != null) v.setVisibility(GONE);
			return;
		}
		if (v == null) {
			if (!(findViewById(R.id.main_activity) instanceof ConstraintLayout cl)) return;
			Context ctx = getContext();
			v = yoldaPause = new AppCompatImageView(ctx);
			v.setImageTintList(ColorStateList.valueOf(0xFFFFFFFF));
			int p = toIntPx(ctx, 14);
			v.setPadding(p, p, p, p);
			v.setBackground(me.aap.fermata.ui.view.YoldaStyle.glass(ctx, me.aap.fermata.ui.view.YoldaStyle.current(ctx), 999));
			v.setClickable(true);
			v.setFocusable(true);
			v.setElevation(toIntPx(ctx, 25));
			v.setVisibility(View.INVISIBLE);
			v.setOnClickListener(x -> {
				me.aap.fermata.ui.view.YoldaStyle.haptic(x);
				getControlPanel().keepVideoControls();
				me.aap.fermata.ui.view.YoldaNowPlaying.togglePlay(this);
				for (int ms : new int[]{150, 700, 2000}) x.postDelayed(this::pauseIcon, ms);
			});
			int s = toIntPx(ctx, isCarActivity() ? 56 : 52);
			cl.addView(v, new ConstraintLayout.LayoutParams(s, s));
		}
		if (yoldaBack.getId() == View.NO_ID) yoldaBack.setId(View.generateViewId());
		boolean row = me.aap.fermata.ui.view.YoldaStyle.v5(getContext()); // dar ekranda yanında "Navigasyonla böl" var: altında durur
		int id = yoldaBack.getId(), un = ConstraintLayout.LayoutParams.UNSET, gap = toIntPx(getContext(), 10);
		if ((v.getLayoutParams() instanceof ConstraintLayout.LayoutParams l) && ((l.startToEnd != (row ? id : un)) || (l.startToStart != (row ? un : id)))) {
			l.startToEnd = row ? id : un;
			l.startToStart = row ? un : id;
			l.topToTop = row ? id : un;
			l.topToBottom = row ? un : id;
			l.leftMargin = row ? gap : 0;
			l.topMargin = row ? 0 : gap;
			v.setLayoutParams(l);
		}
		pauseIcon();
		videoUi(v, on, anim);
	}

	private void pauseIcon() {
		AppCompatImageView v = yoldaPause;
		if ((v == null) || (v.getVisibility() == GONE)) return;
		boolean p = getMediaSessionCallback().isPlaying();
		String d = p ? "Duraklat" : "Sürdür";
		if (d.contentEquals(String.valueOf(v.getContentDescription()))) return;
		v.setImageResource(p ? R.drawable.yi_pause : R.drawable.yi_play);
		v.setContentDescription(d);
	}

	/** Görünmezken dokunuş videoya geçer (INVISIBLE), yer ise korunur: ötekiler ona göre hizalı. */
	public static void videoUi(View v, boolean on, boolean anim) {
		v.animate().cancel();
		if (on) {
			if (v.getVisibility() != VISIBLE) {
				v.setAlpha(anim ? 0f : 0.95f);
				v.setVisibility(VISIBLE);
			}
			if (anim) v.animate().alpha(0.95f).setDuration(160).start();
		} else if (!anim || (v.getVisibility() != VISIBLE)) {
			v.setVisibility(View.INVISIBLE);
		} else v.animate().alpha(0f).setDuration(160).withEndAction(() -> v.setVisibility(View.INVISIBLE)).start();
	}

	/** Tam ekran videoda sağ üstte ✕: videoyu doğrudan kapatır (durdurur, video ekranından çıkar). */
	@Nullable
	private AppCompatImageView yoldaClose;

	private void showCloseButton(ConstraintLayout cl) {
		Context ctx = getContext();
		if (yoldaClose == null) {
			AppCompatImageView v = new AppCompatImageView(ctx);
			v.setImageResource(R.drawable.yi_close);
			v.setImageTintList(ColorStateList.valueOf(0xFFFFFFFF));
			int p = toIntPx(ctx, 13);
			v.setPadding(p, p, p, p);
			v.setBackground(me.aap.fermata.ui.view.YoldaStyle.glass(ctx,
					me.aap.fermata.ui.view.YoldaStyle.current(ctx), 999));
			v.setContentDescription("Videoyu kapat");
			v.setClickable(true);
			v.setFocusable(true);
			v.setElevation(toIntPx(ctx, 25));
			v.setOnClickListener(x -> {
				me.aap.fermata.ui.view.YoldaStyle.haptic(x);
				yoldaClosePlayer();
			});
			int s = toIntPx(ctx, isCarActivity() ? 56 : 52);
			ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(s, s);
			lp.endToEnd = ConstraintLayout.LayoutParams.PARENT_ID;
			lp.topToTop = ConstraintLayout.LayoutParams.PARENT_ID;
			lp.rightMargin = toIntPx(ctx, 16);
			lp.topMargin = me.aap.fermata.ui.view.YoldaStyle.cutoutTop(ctx) + toIntPx(ctx, 14);
			cl.addView(v, lp);
			yoldaClose = v;
		}
		if (yoldaClose.getVisibility() == GONE) yoldaClose.setVisibility(View.INVISIBLE); // dokununca görünür (applyVideoUi)
	}

	/**
	 * Ana ekranın altında boşluk kalmasın: TV / video kipinden dönünce ana ekranda gereksiz araç çubuğu (görünmez ama
	 * yer kaplayan) ya da görünmez oynatıcı gövdeyi kısaltıyor, Pano'nun altında boş şerit kalıyordu (araç ekranı).
	 * Ana ekran düzenli olarak çağırır: boşluk ölçülür, sebebi kaldırılır, düzen yeniden kurulur.
	 * @return boşluk bulunup düzeltildiyse true
	 */
	public boolean yoldaFixHomeGap(@Nullable View homeRoot) {
		try {
			if (getActiveFragmentId() != R.id.home_fragment) return false;
			BodyLayout body = getBody();
			if (body == null) return false;
			if (videoMode) {
				// TV'den çıkıldı, ana ekranda video yok ama video kipi açık kalmış: oynatıcı / sistem çubukları video
				// düzeninde kalıp ana ekranın altında boşluk bırakıyordu (araç) — kipi kapat, düzeni yeniden kur
				if (!body.isFrameMode()) return false;
				var eng = getMediaSessionCallback().getEngine(); // YouTube tam ekranı kendi kipini yönetir (Pano'da önizleme)
				if ((eng != null) && eng.getClass().getName().contains("Youtube")) return false;
				me.aap.fermata.ui.fragment.YoldaLog.add("Ana ekran: video kipi açık kalmıştı (TV'den dönüş), kapatıldı");
				setVideoMode(false, null);
				homeGapSeen = 0;
			}
			View main = findViewById(R.id.main_activity);
			if ((main == null) || (body.getHeight() == 0)) return false;
			View content = ((homeRoot != null) && (homeRoot.getHeight() > 0)) ? homeRoot : body;
			int[] loc = new int[2], mloc = new int[2];
			content.getLocationInWindow(loc);
			main.getLocationInWindow(mloc);
			// ana ekran içeriğinin altı ile uygulama alanının altı arasındaki boşluk (sebebi ne olursa olsun)
			// telefonda kökün alt payı gezinme çubuğu / klavye içindir (gerçek); araçta alt çubuk uygulama alanı dışında
			int gap = (mloc[1] + main.getHeight() - (isCarActivity() ? 0 : main.getPaddingBottom()))
					- (loc[1] + content.getHeight());
			int slack = toIntPx(getContext(), 8);
			// çerçeveli çalışma alanında gövdenin alt payı tasarımdır (araçta 12 dp cam çerçeve, dikeyde Merhaba Yolda
			// çubuğunun yeri): boşluk sayılmaz (araçta her açılışta "12 dp boşluk" deyip düzeni boşuna kuruyordu)
			if (body.getLayoutParams() instanceof android.view.ViewGroup.MarginLayoutParams blp) gap -= blp.bottomMargin;
			if (gap <= slack) {
				homeGapSeen = 0;
				return false;
			}
			if (gap == homeGapSeen) return false; // aynı boşluk: günlüğü ve yeniden kurmayı tekrarlama
			homeGapSeen = gap;
			View tb = findViewById(R.id.tool_bar);
			ControlPanelView cp = getControlPanel();
			int bodyGap = (main.getHeight() - main.getPaddingBottom()) - body.getBottom();
			// gövdenin altında gerçek, görünür bir öğe varsa (dikeyde sayfa çubuğu / cam kapsül, payıyla) o yer boşluk değil.
			// Yalnız çubuk yüksekliği sayılıyordu: kapsülün 14 dp alt payıyla 78 dp her dikey açılışta "boşluk" sanılıp
			// düzen boşuna yeniden kuruluyordu (testte koşu başına ~190 kez, araç günlüğünde de)
			StringBuilder below = new StringBuilder();
			int mainBottom = main.getHeight() - (isCarActivity() ? 0 : main.getPaddingBottom());
			int occTop = mainBottom;
			if (main instanceof android.view.ViewGroup mg) {
				for (int i = 0; i < mg.getChildCount(); i++) {
					View ch = mg.getChildAt(i);
					if ((ch == body) || (ch == tb) || (ch.getVisibility() != VISIBLE) || (ch.getHeight() <= 0)) continue; // ana ekranda araç çubuğu olmamalı
					if (ch instanceof me.aap.utils.ui.menu.OverlayMenuView) continue; // açılır menüler yer kaplamaz
					if (ch.getTop() < body.getBottom() - slack) continue;
					int tm = (ch.getLayoutParams() instanceof android.view.ViewGroup.MarginLayoutParams ml) ? ml.topMargin : 0;
					occTop = Math.min(occTop, ch.getTop() - tm);
					String nm;
					try {
						nm = (ch.getId() == View.NO_ID) ? ch.getClass().getSimpleName() : getContext().getResources().getResourceEntryName(ch.getId());
					} catch (Throwable ex) {
						nm = ch.getClass().getSimpleName();
					}
					below.append(below.length() == 0 ? "" : ", ").append(nm).append(' ').append(ch.getHeight()).append("px");
				}
			}
			if ((occTop < mainBottom) && (gap - (mainBottom - occTop) <= slack)) {
				homeGapSeen = gap;
				return false;
			}
			float dn = getContext().getResources().getDisplayMetrics().density;
			String why = "kök alt pay " + Math.round(main.getPaddingBottom() / dn) + " dp, gövde boşluğu "
					+ Math.round(bodyGap / dn) + " dp, gövde alt pay " + Math.round(body.getPaddingBottom() / dn)
					+ " dp, araç çubuğu " + visName(tb) + ", oynatıcı " + visName(cp) + (isCarActivity() ? ", araç" : "")
					+ ((below.length() > 0) ? ", altta: " + below : "");
			if ((tb != null) && (tb.getVisibility() != GONE)) tb.setVisibility(GONE); // ana ekranın araç çubuğu yok
			if ((cp != null) && (cp.getVisibility() == View.INVISIBLE)) cp.setVisibility(GONE); // görünmez ama yer kaplıyor
			// araçta alttaki çubuk uygulama alanının dışında: kökte alt pay kalmışsa (videodan dönüşte) sıfırla
			if (isCarActivity() && (main.getPaddingBottom() > 0))
				main.setPadding(main.getPaddingLeft(), main.getPaddingTop(), main.getPaddingRight(), 0);
			if (body.getPaddingBottom() > 0)
				body.setPadding(body.getPaddingLeft(), body.getPaddingTop(), body.getPaddingRight(), 0);
			me.aap.fermata.ui.fragment.YoldaLog.add("Ana ekran altında " + Math.round(gap / dn) + " dp boşluk vardı ("
					+ why + "), düzen yeniden kuruldu");
			yoldaToolbarMargin();
			if (homeRoot != null) homeRoot.requestLayout();
			body.requestLayout();
			main.requestLayout();
			return true;
		} catch (Throwable ex) {
			return false;
		}
	}

	private int homeGapSeen;

	/** Sayfadan gövdeye kadar kapların sınıfı, boyutu ve yerleşim yüksekliği (boş ekran tanısı). */
	public static String heightChain(View from, @Nullable View stop) {
		StringBuilder b = new StringBuilder();
		for (View v = from; v != null; v = (v.getParent() instanceof View pv) ? pv : null) {
			android.view.ViewGroup.LayoutParams lp = v.getLayoutParams();
			String id = "";
			try {
				if (v.getId() != View.NO_ID) id = "#" + v.getResources().getResourceEntryName(v.getId());
			} catch (Throwable ignore) {
			}
			b.append(v.getClass().getSimpleName()).append(id).append(' ').append(v.getWidth()).append('x').append(v.getHeight())
					.append((v.getVisibility() == VISIBLE) ? "" : (v.getVisibility() == GONE) ? " GONE" : " INVIS")
					.append(" lp=").append((lp == null) ? "?" : (lp.height == -1) ? "M" : (lp.height == -2) ? "W" : String.valueOf(lp.height))
					.append(((lp instanceof android.widget.LinearLayout.LayoutParams ll) && (ll.weight > 0)) ? (" w" + ll.weight) : "")
					.append(v.isLayoutRequested() ? " istek" : "").append(" < ");
			if (v == stop) break;
		}
		return b.toString();
	}

	private static String visName(@Nullable View v) {
		if (v == null) return "yok";
		int vis = v.getVisibility();
		return ((vis == VISIBLE) ? "görünür" : (vis == GONE) ? "kapalı" : "görünmez") + " " + v.getHeight() + "px";
	}

	/** Çalanı tamamen kapat (video / müzik): durdurur, video ekranından ve Şimdi çalıyor'dan çıkar. */
	public void yoldaClosePlayer() {
		me.aap.fermata.ui.fragment.YoldaLog.add("Oynatıcı ✕ ile kapatıldı");
		ControlPanelView cp = getControlPanel();
		if (cp != null) {
			cp.closePlayer();
			return;
		}
		me.aap.fermata.ui.fragment.YoldaMusicPlayer.noteClosed();
		try {
			getMediaSessionCallback().onPause();
			getMediaSessionCallback().onStop();
		} catch (Throwable ignore) {
		}
		BodyLayout b = getBody();
		if ((b != null) && !b.isFrameMode()) b.setMode(BodyLayout.Mode.FRAME);
		me.aap.fermata.ui.view.YoldaNowPlaying.hide(this);
	}

	/** Video + navigasyon: video izlerken ekranı bölüp yanında haritayı açan düğme (geri düğmesinin sağında). */
	@Nullable
	private AppCompatImageView yoldaSplit;

	private void showSplitButton(ConstraintLayout cl) {
		Context ctx = getContext();
		if (yoldaSplit == null) {
			AppCompatImageView v = new AppCompatImageView(ctx);
			v.setImageTintList(ColorStateList.valueOf(0xFFFFFFFF));
			int p = toIntPx(ctx, 13);
			v.setPadding(p, p, p, p);
			v.setBackground(me.aap.fermata.ui.view.YoldaStyle.glass(ctx,
					me.aap.fermata.ui.view.YoldaStyle.current(ctx), 999));
			v.setClickable(true);
			v.setFocusable(true);
			v.setElevation(toIntPx(ctx, 25));
			v.setOnClickListener(x -> toggleSplit());
			int s = toIntPx(ctx, isCarActivity() ? 56 : 52);
			ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(s, s);
			lp.startToEnd = yoldaBack.getId();
			lp.topToTop = yoldaBack.getId();
			lp.leftMargin = toIntPx(ctx, 12);
			if (yoldaBack.getId() == View.NO_ID) yoldaBack.setId(View.generateViewId());
			lp.startToEnd = yoldaBack.getId();
			lp.topToTop = yoldaBack.getId();
			cl.addView(v, lp);
			yoldaSplit = v;
		}
		updateSplitButton();
		if (me.aap.fermata.ui.view.YoldaStyle.v5(getContext())) yoldaSplit.setVisibility(GONE);
		else if (yoldaSplit.getVisibility() == GONE) yoldaSplit.setVisibility(View.INVISIBLE); // v5'te bölünmüş görünüm yok
	}

	private void updateSplitButton() {
		if (yoldaSplit == null) return;
		BodyLayout b = getBody();
		boolean split = (b != null) && b.isBothMode();
		yoldaSplit.setImageResource(split ? R.drawable.yi_tv : R.drawable.yi_nav);
		yoldaSplit.setContentDescription(split ? "Tam ekran video" : "Navigasyonla böl");
	}

	/** Tam ekran video ↔ yarısı video, yarısı harita (son gidilen yere rota, yoksa konumun). */
	private void toggleSplit() {
		BodyLayout b = getBody();
		if (b == null) return;
		if (b.isBothMode()) {
			yoldaSplitOn = false;
			b.enlarge();
			updateSplitButton();
			return;
		}
		Context ctx = getContext();
		java.util.List<String> recent = me.aap.fermata.ui.fragment.NavFragment.recent(ctx);
		// Araçta: Android Auto'nun kendi navigasyonu (araç ekranı haritayı ve çalan medyayı birlikte gösterir);
		// Yolda arka planda çalmaya devam eder. Web haritası yalnız "Yolda içinde" seçildiyse.
		if (isCarActivityNotMirror() && !me.aap.fermata.ui.fragment.NavFragment.inAppMap(ctx)
				&& me.aap.fermata.ui.fragment.NavFragment.carNav(this, null)) {
			return;
		}
		// Telefonda: harita web sayfası değil, harita uygulaması; video küçük pencerede üstünde sürer
		if (!isCarActivity()) {
			pipWithMaps();
			return;
		}
		String url = recent.isEmpty() ? "https://www.google.com/maps"
				: "https://www.google.com/maps/dir/?api=1&travelmode=driving&destination=" + Uri.encode(recent.get(0));
		me.aap.fermata.ui.view.YoldaStyle.webNoToolbar = true;
		yoldaSplitOn = true;
		b.setMode(BodyLayout.Mode.BOTH);
		Object f = showFragment(R.id.web_browser_fragment);
		if (f != null) {
			try {
				f.getClass().getMethod("loadUrl", String.class).invoke(f, url);
			} catch (Exception ex) {
				Log.e(ex, "Harita açılamadı");
			}
		}
		updateSplitButton();
		me.aap.fermata.ui.fragment.YoldaLog.add("Bölünmüş ekran: video + harita");
	}

	private void yoldaBackPressed() {
		if (yoldaV5Full && videoMode) { // v5: tam ekrandan alana dön
			setYoldaFull(false);
			return;
		}
		onBackPressed(); // video → çerçeve; web tam ekranı → normal sayfa
		App.get().getHandler().postDelayed(() -> {
			if (videoMode) setVideoMode(false, null); // hâlâ tam ekransa zorla çık
			setBarsHidden(false);
			showYoldaBack(false);
			var cb = getMediaSessionCallback();
			if (cb.isPlaying() || (getCurrentPlayable() != null)) getControlPanel().setVisibility(VISIBLE);
		}, 150);
	}

	/**
	 * V2: araç çubuğu (tarayıcının adres / arama çubuğu dahil) altta, oynatıcının hemen üstünde.
	 * Gövde ekranın tepesinden başlar; araç çubuğu gizliyken gövde oynatıcıya kadar uzanır.
	 */
	private void toolbarToBottom(FermataActivity a) {
		try {
			View tb = a.findViewById(R.id.tool_bar);
			View bd = a.findViewById(R.id.body_layout);
			View cp = a.findViewById(R.id.control_panel);
			if (!(tb.getLayoutParams() instanceof ConstraintLayout.LayoutParams tl)
					|| !(bd.getLayoutParams() instanceof ConstraintLayout.LayoutParams bl)
					|| !(cp.getLayoutParams() instanceof ConstraintLayout.LayoutParams cl)) return;
			int unset = ConstraintLayout.LayoutParams.UNSET;
			tl.topToTop = unset;
			// gövdeyle zincir YOK: zincir çubuğu gövdenin altına itiyordu (ölçüm: kök 640, çubuk 620-660, 20 ekran dışı)
			tl.topToBottom = unset;
			// doğrudan ekranın altına bağlı; oynatıcı görünürken boşluk onun boyu kadar (yoldaToolbarMargin).
			// Oynatıcıya bağlıyken çubuk ekranın altından ~20 dp taşıyordu (Klasörler, Listeler, Favoriler, TV)
			tl.bottomToTop = unset;
			tl.bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID;
			tl.verticalBias = 1f;
			tl.leftMargin = toIntPx(getContext(), me.aap.fermata.ui.view.YoldaStyle.searchLeftDp(getContext()) + toolbarBarPad()); // solunda sesli düğme / sayfa çubuğu
			tl.bottomMargin = toIntPx(getContext(), me.aap.fermata.ui.view.YoldaStyle.VOICE_BOTTOM_DP);
			// oynatıcı gizliyken de aynı boşluk (önceki zincirde çubuk ekranın altından ~20dp taşıyordu)
			tl.goneBottomMargin = tl.bottomMargin;
			tl.topMargin = 0;
			tb.setLayoutParams(tl);
			bl.topToBottom = unset;
			bl.topToTop = ConstraintLayout.LayoutParams.PARENT_ID;
			bl.bottomToTop = R.id.tool_bar;
			bd.setLayoutParams(bl);
			// oynatıcı yalnız alta bağlı: araç çubuğuyla karşılıklı bağ (döngü) gizliyken çubuğu ekran dışına itiyordu
			cl.topToBottom = unset;
			cp.setLayoutParams(cl);
			cp.addOnLayoutChangeListener((v, l, t, r, b2, ol, ot, or, ob) -> { // oynatıcı açılınca / kapanınca
				if ((b2 - t) != (ob - ot)) v.post(this::yoldaToolbarMargin);
			});
			tb.addOnLayoutChangeListener((v, l, t, r, b2, ol, ot, or, ob) -> v.post(this::yoldaToolbarMargin)); // düğmeler değişince
			View pr = a.findViewById(R.id.content_loading_progress);
			if ((pr != null) && (pr.getLayoutParams() instanceof ConstraintLayout.LayoutParams pl)) {
				pl.topToBottom = unset;
				pl.topToTop = ConstraintLayout.LayoutParams.PARENT_ID;
				pr.setLayoutParams(pl);
			}
			// sağdaki yüzen düğme araç çubuğunun üstünde dursun (filtre / ızgara düğmelerine biniyordu)
			View fab = a.findViewById(R.id.floating_button);
			if ((fab != null) && (fab.getLayoutParams() instanceof ConstraintLayout.LayoutParams fl)) {
				fl.bottomToTop = R.id.tool_bar;
				fl.bottomToBottom = unset;
				fl.bottomMargin = toIntPx(getContext(), 12);
				fab.setLayoutParams(fl);
			}
			View tm = a.findViewById(R.id.tool_menu);
			if ((tm != null) && (tm.getLayoutParams() instanceof ConstraintLayout.LayoutParams ml)) {
				ml.topToBottom = unset;
				ml.bottomToTop = R.id.tool_bar;
				ml.verticalBias = 1f;
				tm.setLayoutParams(ml);
			}
		} catch (Throwable ex) {
			Log.e(ex, "Araç çubuğu alta alınamadı");
		}
	}

	/** Alttaki araç çubuğunun boşluğu: oynatıcı görünürse onun üstünde, değilse yalnız kenar payı. */
	private void yoldaToolbarMargin() {
		View tb = findViewById(R.id.tool_bar);
		ControlPanelView cp = getControlPanel();
		if ((tb == null) || !(tb.getLayoutParams() instanceof ConstraintLayout.LayoutParams tl)
				|| (tl.bottomToBottom != ConstraintLayout.LayoutParams.PARENT_ID)) return;
		// başlık ve düğmeler en az 48dp dokunma alanı (Fermata çubuğu 40dp idi)
		int minH = toIntPx(getContext(), 48);
		if ((tl.height > 0) && (tl.height < minH)) {
			tl.height = minH;
			tb.setLayoutParams(tl);
		}
		View title = tb.findViewById(me.aap.utils.R.id.tool_bar_title);
		if ((title != null) && (title.getMinimumHeight() < minH)) title.setMinimumHeight(minH);
		if (title instanceof android.widget.TextView tt) // kutu 48dp olunca yazı üstte kalıyor, düğmelerle hizasız duruyordu
			tt.setGravity(android.view.Gravity.START | android.view.Gravity.CENTER_VERTICAL);
		// dar telefonda düğmeler arasında "Playlis…", "Favori…" diye kesiliyordu: başlığın eni sabit (kısıt), Android'in
		// kendi otomatik boyutu güvenle küçültür (elle küçültme bu ekranlarda yerleşimi boşa çıkarmıyordu)
		if ((title instanceof android.widget.TextView tt) && (androidx.core.widget.TextViewCompat.getAutoSizeTextType(tt)
				== androidx.core.widget.TextViewCompat.AUTO_SIZE_TEXT_TYPE_NONE)) {
			int max = Math.max(13, Math.round(tt.getTextSize() / tt.getResources().getDisplayMetrics().scaledDensity));
			androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(tt, Math.min(12, max), max, 1,
					android.util.TypedValue.COMPLEX_UNIT_SP);
		}
		int m = toIntPx(getContext(), me.aap.fermata.ui.view.YoldaStyle.VOICE_BOTTOM_DP);
		// Fermata çubuğunun yüksekliği sabit; içindeki 48dp düğmeler ondan uzun olunca altından taşıyor
		// (Klasörler, Listeler, Favoriler, TV'de ~20dp ekran dışı): taşma kadar yukarı
		if (tb instanceof android.view.ViewGroup g) {
			int over = 0;
			for (int i = 0; i < g.getChildCount(); i++) {
				View ch = g.getChildAt(i);
				if (ch.getVisibility() == VISIBLE) over = Math.max(over, ch.getBottom() - g.getHeight());
			}
			m += Math.max(0, over);
		}
		if ((cp != null) && (cp.getVisibility() == VISIBLE) && (cp.getHeight() > 0)
				&& (cp.getLayoutParams() instanceof ConstraintLayout.LayoutParams cl))
			m += cp.getHeight() + cl.bottomMargin;
		if (tl.bottomMargin != m) {
			tl.bottomMargin = m;
			tb.setLayoutParams(tl);
		}
		updateBodyTopPadding();
	}

	private int yoldaTopTop;
	/** Android Auto'nun bildirdiği son kenar payı (günlüğe bir kez yazılsın). */
	private androidx.core.graphics.Insets yoldaCarBars;
	/** Maps yol şeridinin kapladığı üst pay (px; şerit yokken 0): sayfa şeridin altından başlar. */
	private int yoldaNavStripPad;

	public void setYoldaNavStrip(int px) {
		if (yoldaNavStripPad == px) return;
		yoldaNavStripPad = px;
		updateBodyTopPadding();
	}

	/** Gövdenin şerit dışındaki üst payı (Yolda dışı sayfada çentik kadar). */
	public int yoldaBodyBaseTop() {
		return yoldaPage(getActiveFragmentId()) ? 0 : yoldaTopTop;
	}

	/** Kendi üst boşluğunu bırakmayan sayfalar (tarayıcı, YouTube sitesi, klasörler) çentiğin altında kalmasın. */
	private void updateBodyTopPadding() {
		if (!me.aap.fermata.ui.view.YoldaStyle.DECK || (body == null)) return;
		int id = getActiveFragmentId();
		boolean yolda = yoldaPage(id);
		int top = (yolda ? 0 : yoldaTopTop) + yoldaNavStripPad;
		int left = (me.aap.fermata.ui.view.YoldaStyle.sideRail(getContext()) && yolda && (id != R.id.home_fragment)
				&& !videoMode && !yoldaPageBarOn) // sayfa çubuğu varken kabuk payı yok (içerik çubuğun yanında)
				? toIntPx(getContext(), me.aap.fermata.ui.view.YoldaStyle.searchLeftDp(getContext()) - 8) : 0;
		int bottom = toolbarCover();
		if ((body.getPaddingTop() != top) || (body.getPaddingLeft() != left) || (body.getPaddingBottom() != bottom))
			body.setPadding(left, top, body.getPaddingRight(), bottom);
	}

	/** Liste sayfalarında (Ayarlar, Favoriler, Klasörler…) alttaki araç çubuğunun gövdeyi kapladığı pay: başlık satırların üstüne binmesin. */
	private int toolbarCover() {
		var f = getActiveFragment();
		if (videoMode || !((f instanceof me.aap.fermata.ui.fragment.SettingsFragment)
				|| (f instanceof me.aap.fermata.ui.fragment.MediaLibFragment))) return 0;
		View tb = findViewById(R.id.tool_bar);
		if ((tb == null) || (tb.getVisibility() != VISIBLE) || (tb.getHeight() == 0) || !body.isFrameMode()) return 0;
		return Math.max(0, Math.min(body.getHeight() / 2, body.getBottom() - tb.getTop()));
	}

	private static boolean yoldaPage(int id) {
		return (id == R.id.home_fragment) || (id == R.id.yolda_channels_fragment) || (id == R.id.yolda_music)
				|| (id == R.id.yolda_youtube) || (id == R.id.yolda_nav_fragment) || (id == R.id.yolda_menu_fragment)
				|| (id == R.id.yolda_setup_fragment) || (id == R.id.yolda_pharmacy_fragment) || (id == R.id.yolda_radar_fragment)
				|| (id == R.id.yolda_weather_fragment) || (id == R.id.yolda_trip_fragment) || (id == R.id.yolda_contacts_fragment)
				|| (id == R.id.yolda_park_fragment) || (id == R.id.yolda_fuel_fragment)
				|| (id == R.id.yolda_history_fragment) || (id == R.id.yolda_eq_fragment)
				|| (id == R.id.yolda_info_fragment) || (id == R.id.yolda_status_fragment)
				|| (id == R.id.yolda_nearby_fragment) || (id == R.id.yolda_notes_fragment)
				|| (id == R.id.yolda_card_fragment) || (id == R.id.yolda_theme_fragment);
	}

	/** Yolda: işlemi kapanan web sayfasını at, sahibi olan ekranı yeniden kur (uygulama kapanmaz). */
	public void recoverDeadWebView(View dead) {
		Fragment owner = null;
		for (Fragment f : getSupportFragmentManager().getFragments()) {
			View fv = f.getView();
			if (fv == null) continue;
			for (android.view.ViewParent p = dead.getParent(); p != null; p = p.getParent()) {
				if (p == fv) {
					owner = f;
					break;
				}
			}
			if (owner != null) break;
		}
		// Pano'daki küçük ekrana taşınmış YouTube sayfası: sahibi ana sayfa değil YouTube sayfası. Önceden ana sayfa
		// yeniden kuruluyor, YouTube sayfası ölü kalıyor, müzik bir daha çalmıyordu (araç günlüğü 11 Ara).
		try {
			var h = me.aap.fermata.ui.view.YoldaTubeInline.host;
			if ((h != null) && (h.page() == dead)) {
				for (Fragment f : getSupportFragmentManager().getFragments()) {
					if ((f instanceof me.aap.utils.ui.fragment.ActivityFragment af)
							&& (af.getFragmentId() == R.id.youtube_fragment)) {
						owner = f;
						break;
					}
				}
				me.aap.fermata.ui.fragment.YoldaLog.add("Ölen sayfa Pano'daki YouTube görüntüsüydü, YouTube sayfası yeniden kuruluyor");
			}
		} catch (Throwable ignore) {
		}
		try { // bu sayfa üzerinden çalan YouTube varsa durdur
			var eng = getMediaSessionCallback().getEngine();
			if ((eng != null) && eng.getClass().getName().contains("Youtube")) getMediaSessionCallback().onStop();
		} catch (Throwable ignore) {
		}
		if (dead.getParent() instanceof android.view.ViewGroup g) g.removeView(dead);
		if (dead instanceof android.webkit.WebView w) {
			try {
				w.destroy();
			} catch (Throwable ignore) {
			}
		}
		Fragment o = owner;
		if (o != null) me.aap.utils.app.App.get().getHandler().post(() -> recreateFragment(o));
	}

	/**
	 * Yolda: bellek azalınca ekranda olmayan web sayfalarını bırak (YouTube çalmıyorsa). Gizli sayfalar
	 * bellekte kaldıkça Android sayfa işlemini, sonra da uygulamayı kapatıyordu.
	 */
	private void trimHiddenWebPages(int level) {
		int active = getActiveFragmentId();
		boolean ytPlaying = false;
		try {
			var eng = getMediaSessionCallback().getEngine();
			ytPlaying = (eng != null) && eng.getClass().getName().contains("Youtube");
		} catch (Throwable ignore) {
		}
		// Yolda Müzik şarkıyı bu sayfada çalıyor / duraklatmış olabilir: sayfa bırakılırsa müzik kesilir
		ytPlaying |= me.aap.fermata.ui.fragment.YoldaMusicPlayer.playingViaYoutube();
		me.aap.fermata.FermataApplication.get().getBitmapCache().trim();
		if (getSupportFragmentManager().isDestroyed()) return;
		var tr = getSupportFragmentManager().beginTransaction();
		int n = 0;
		for (Fragment f : new ArrayList<>(getSupportFragmentManager().getFragments())) {
			if (!(f instanceof me.aap.utils.ui.fragment.ActivityFragment af) || (af.getFragmentId() == active)) continue;
			View fv = f.getView();
			if ((fv == null) || !hasWebView(fv)) continue;
			if (ytPlaying && f.getClass().getName().contains("Youtube")) continue;
			tr.remove(f);
			n++;
		}
		if (n == 0) return;
		try {
			tr.commitNowAllowingStateLoss();
			me.aap.fermata.ui.fragment.YoldaLog.add("Bellek azaldı (" + level + "): " + n + " gizli web sayfası bırakıldı");
		} catch (Exception ex) {
			Log.e(ex, "Gizli sayfalar bırakılamadı");
		}
	}

	@Nullable
	private android.content.ComponentCallbacks2 memCallbacks;

	private static boolean hasWebView(View v) {
		if (v instanceof android.webkit.WebView) return true;
		if (v instanceof android.view.ViewGroup g) {
			for (int i = 0; i < g.getChildCount(); i++) if (hasWebView(g.getChildAt(i))) return true;
		}
		return false;
	}

	public FutureSupplier<Boolean> goToCurrent() {
		PlayableItem pi = getMediaServiceBinder().getCurrentItem();
		return ((pi == null) || (pi.isExternal())) ?
				getLib().getLastPlayedItem().main().map(this::goToItem) : completed(goToItem(pi));
	}

	public FutureSupplier<Item> goToItem(String id) {
		return getLib().getItem(id).main(getHandler()).map(i -> goToItem(i) ? i : null);
	}

	public boolean goToItem(Item i) {
		if (i == null) return false;
		BrowsableItem root = i.getRoot();

		if (root instanceof MediaLib.Folders) {
			showFragment(R.id.folders_fragment);
		} else if (root instanceof MediaLib.Favorites) {
			showFragment(R.id.favorites_fragment);
		} else if (root instanceof MediaLib.Playlists) {
			showFragment(R.id.playlists_fragment);
		} else if (root instanceof ExtRoot) {
			if ("youtube".equals(root.getId())) {
				if (me.aap.fermata.ui.view.YoldaNowPlaying.isMusic(getMediaSessionCallback())) me.aap.fermata.ui.view.YoldaNowPlaying.show(this);
				else showFragment(R.id.youtube_fragment);
				return true;
			}
		} else {
			MediaLibAddon a = AddonManager.get().getMediaLibAddon(root);
			if (a != null) {
				showFragment(a.getFragmentId());
			} else {
				Log.d("Unsupported item: ", i);
				return false;
			}
		}

		FermataApplication.get().getHandler().post(() -> {
			ActivityFragment f = getActiveFragment();
			if (!(f instanceof MediaLibFragment)) return;
			if (i instanceof PlayableItem) ((MediaLibFragment) f).revealItem(i);
			else if (i instanceof BrowsableItem) ((MediaLibFragment) f).openItem((BrowsableItem) i);
		});

		return true;
	}

	@Override
	protected boolean exitOnBackPressed() {
		return !isCarActivityNotMirror();
	}

	@Override
	public OverlayMenu createMenu(View anchor) {
		return findViewById(R.id.context_menu);
	}

	public OverlayMenu getContextMenu() {
		return findViewById(R.id.context_menu);
	}

	public OverlayMenu getToolBarMenu() {
		return findViewById(R.id.tool_menu);
	}

	public void startVoiceAssistant() {
		// tanı: asistanı ne açtı (Merhaba Yolda, düğme, direksiyon tuşu, yeniden dinleme) — gereksiz açılmanın nedeni
		try {
			StackTraceElement[] st = new Throwable().getStackTrace();
			StackTraceElement c = (st.length > 1) ? st[1] : null;
			me.aap.fermata.ui.fragment.YoldaLog.add("Sesli asistan açıldı: " + ((c == null) ? "?"
					: (c.getClassName().replaceAll(".*\\.", "") + "." + c.getMethodName())));
		} catch (Throwable ignore) {
		}
		me.aap.fermata.ui.fragment.YoldaSpeak.stop(); // okuma sürüyorsa kes: kullanıcı konuşmak istiyor
		me.aap.fermata.ui.fragment.YoldaVoice.dropPending(); // önceki sorunun yanıtı dinlerken araya girmesin
		me.aap.fermata.ui.view.YoldaAnswerCard.hideWaiting(this);
		ActivityFragment f = getActiveFragment();
		if (!(f instanceof MainActivityFragment) || !((MainActivityFragment) f).startVoiceAssistant())
			voiceSearch(getCurrentFocus());
	}

	private void voiceSearch(View focus) {
		startSpeechRecognizer().onSuccess(q -> {
			if ((q == null) || q.isEmpty()) return;
			me.aap.fermata.ui.fragment.YoldaLog.add("Sesli komut: “" + q.get(0) + "”"
					+ ((q.size() > 1) ? (" (diğer tahminler: " + String.join(" | ", q.subList(1, Math.min(q.size(), 5))) + ")") : ""));
			// Önce Yolda komutu ("TRT Haber aç", "müzik", "eve git"); komut değilse odaktaki yazı kutusuna yazılır.
			// Önceden bir arama kutusu odaktaysa komut kutuya yazılıp hiçbir şey olmuyordu.
			if (me.aap.fermata.ui.fragment.YoldaVoice.handle(this, q)) return; // bütün tahminler denenir
			if (focus instanceof EditText) {
				((EditText) focus).setText(q.get(0));
				focus.requestFocus();
			} else if (getAppActivity().isInputActive()) {
				getAppActivity().setTextInput(q.get(0));
			} else {
				VoiceCommandHandler h = voiceCommandHandler;
				if (h == null) h = voiceCommandHandler = new VoiceCommandHandler(this);
				if (!h.handle(q)) me.aap.fermata.ui.fragment.YoldaVoice.notUnderstood(this, q.get(0));
			}
		});
	}

	public FutureSupplier<List<String>> startSpeechRecognizer() {
		return startSpeechRecognizer(null, false);
	}

	public FutureSupplier<List<String>> startSpeechRecognizer(String locale, boolean textInput) {
		me.aap.fermata.ui.fragment.YoldaWake.pause(); // mikrofon sesli asistanda
		FutureSupplier<int[]> check =
				isCarActivityNotMirror() ? completed(new int[]{PERMISSION_GRANTED}) :
						getAppActivity().checkPermissions(Manifest.permission.RECORD_AUDIO);
		return check.then(r -> {
			if (r[0] == PERMISSION_GRANTED) return completedVoid();
			else return failed(new IllegalStateException("Audio recording permission is not granted"));
		}).onFailure(err -> {
			Log.e(err, "Failed to request RECORD_AUDIO permission");
			showAlert(getContext(), R.string.err_no_audio_record_perm);
		}).then(v -> {
			SpeechListener old = speechListener;
			if (old != null) {
				old.replaced = true; // kapanırken "Merhaba Yolda"yı yeniden açmasın: mikrofon yeni dinlemede
				old.destroy();
			}
			me.aap.fermata.ui.fragment.YoldaWake.pause();
			me.aap.fermata.ui.fragment.YoldaWake.assistantBusy = true;
			Promise<List<String>> p = new Promise<>();
			String lang = (locale == null) ? getPrefs().getVoiceControlLang(this) : locale;
			Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
			i.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);
			i.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5); // Merhaba Yolda ilk tahmin tutmazsa diğerlerini dener
			i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, lang);
			i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
			speechListener = new SpeechListener(p, textInput);
			speechListener.start(i);
			return p;
		});
	}

	@NonNull
	@Override
	public FutureSupplier<PlayableItem> getPrevPlayable(Item i) {
		MediaLibFragment f = getActiveMediaLibFragment();
		if (f == null) return MediaSessionCallbackAssistant.super.getPrevPlayable(i);
		BrowsableItem p = f.getAdapter().getParent();
		return (p instanceof SearchFolder) ? ((SearchFolder) p).getPrevPlayable(i) :
				MediaSessionCallbackAssistant.super.getPrevPlayable(i);
	}

	@NonNull
	@Override
	public FutureSupplier<PlayableItem> getNextPlayable(Item i) {
		MediaLibFragment f = getActiveMediaLibFragment();
		if (f == null) return MediaSessionCallbackAssistant.super.getNextPlayable(i);
		BrowsableItem p = f.getAdapter().getParent();
		return (p instanceof SearchFolder) ? ((SearchFolder) p).getNextPlayable(i) :
				MediaSessionCallbackAssistant.super.getNextPlayable(i);
	}

	@Override
	public EditText createEditText(Context ctx) {
		EditText t = getAppActivity().createEditText(ctx);
		me.aap.fermata.ui.view.YoldaSearchMic.attach(this, t); // her yazı kutusunda klavye + sağda mikrofon
		if (isCarActivity() && getPrefs().getVoiceControlEnabledPref()) {
			t.setOnLongClickListener(v -> {
				startSpeechRecognizer().onSuccess(q -> t.setText(q.get(0)));
				return true;
			});
		}
		return t;
	}

	@Override
	public DialogBuilder createDialogBuilder(Context ctx) {
		return DialogBuilder.create(getContextMenu());
	}

	public void addPlaylistMenu(OverlayMenu.Builder builder,
															FutureSupplier<List<PlayableItem>> selection) {
		addPlaylistMenu(builder, () -> selection, () -> "");
	}

	public void addPlaylistMenu(OverlayMenu.Builder builder,
															Supplier<FutureSupplier<List<PlayableItem>>> selection,
															Supplier<? extends CharSequence> initName) {
		builder.addItem(R.id.playlist_add, R.drawable.playlist_add, R.string.playlist_add)
				.setSubmenu(b -> createPlaylistMenu(b, selection, initName));
	}

	private void createPlaylistMenu(OverlayMenu.Builder b,
																	Supplier<FutureSupplier<List<PlayableItem>>> selection,
																	Supplier<? extends CharSequence> initName) {
		getLib().getPlaylists().getUnsortedChildren().main().onSuccess(playlists -> {
			b.addItem(R.id.playlist_create, R.drawable.playlist_add, R.string.playlist_create)
					.setHandler(i -> createPlaylist(selection.get(), initName));

			for (int i = 0; i < playlists.size(); i++) {
				Playlist pl = (Playlist) playlists.get(i);
				String name = pl.getName();
				b.addItem(UiUtils.getArrayItemId(i), R.drawable.playlist, name)
						.setHandler(item -> addToPlaylist(name, selection.get()));
			}
		});
	}

	private boolean createPlaylist(FutureSupplier<List<PlayableItem>> selection,
																 Supplier<? extends CharSequence> initName) {
		UiUtils.queryText(getContext(), R.string.playlist_name, R.drawable.playlist, initName.get())
				.onSuccess(name -> {
					discardSelection();
					if (name == null) return;

					getLib().getPlaylists().addItem(name)
							.onFailure(err -> showAlert(getContext(), err.getMessage())).then(
									pl -> selection.main().then(items -> pl.addItems(items)
											.onFailure(err -> showAlert(getContext(), err.getMessage())).thenRun(() -> {
												MediaLibFragment f = getMediaLibFragment(R.id.playlists_fragment);
												if (f != null) f.getAdapter().reload();
											})));
				});
		return true;
	}

	private boolean addToPlaylist(String name, FutureSupplier<List<PlayableItem>> selection) {
		discardSelection();
		getLib().getPlaylists().getUnsortedChildren().main().onSuccess(playlists -> {
			for (Item i : getLib().getPlaylists().getUnsortedChildren().getOrThrow()) {
				Playlist pl = (Playlist) i;

				if (name.equals(pl.getName())) {
					selection.main().onSuccess(items -> {
						pl.addItems(items);
						MediaLibFragment f = getMediaLibFragment(R.id.playlists_fragment);
						if (f != null) f.getAdapter().reload();
					});
					break;
				}
			}
		});
		return true;
	}

	public void removeFromPlaylist(Playlist pl, List<PlayableItem> selection) {
		discardSelection();
		pl.removeItems(selection).onFailure(err -> showAlert(getContext(), err.getMessage()))
				.thenRun(() -> {
					MediaLibFragment f = getMediaLibFragment(R.id.playlists_fragment);
					if (f != null) f.getAdapter().reload();
				});
	}

	private void discardSelection() {
		ActivityFragment f = getActiveFragment();
		if (f instanceof MainActivityFragment) ((MainActivityFragment) f).discardSelection();
	}

	@Override
	protected int getExitMsg() {
		return R.string.press_back_again;
	}

	@Nullable
	private android.widget.FrameLayout voiceButton;
	@Nullable
	private android.content.SharedPreferences.OnSharedPreferenceChangeListener themeListener;

	@Nullable
	public View getYoldaVoiceButton() {
		if (me.aap.fermata.ui.view.YoldaStyle.v5(getContext()) && (yoldaRail != null)) return yoldaRail.getMicButton(); // v5: sütundaki geniş düğme
		if ((yoldaPageBarOn || yoldaHomeBarOn) && (yoldaPageBar != null)) return yoldaPageBar.getMicButton(); // dar ekran: çubuktaki
		return voiceButton;
	}

	/** Yatay Pano'nun kendi mikrofonu var: yüzen düğme gizli kalsın (ana ekran güncellemeleri yeniden açıyordu). */
	private boolean voiceOrbHidden;

	public void setVoiceOrbHidden(boolean hidden) {
		voiceOrbHidden = hidden;
		if (voiceButton != null) voiceButton.setVisibility(hidden ? View.GONE : View.VISIBLE);
		updateDeckButtons();
	}

	/**
	 * Sesli asistan düğmesi: temanın renkleriyle ışıklı "küre" — ortadan yayılan renk, üstte cam parıltısı,
	 * ince parlak kenar ve dışta yumuşak hale; gölgesi de temanın renginde.
	 */
	/**
	 * Sesli asistan panelini ekranın üstüne yerleştirir. Araçta (sol menülü düzen) menü kararmaz, panel menünün
	 * sağında açılır. Testler de paneli bununla kurar (emülatörde mikrofon yok).
	 */
	public void addVoicePanel(ConstraintLayout cl, me.aap.fermata.ui.view.VoiceGlowView glow) {
		Context ctx = cl.getContext();
		ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(0, 0);
		lp.startToStart = ConstraintLayout.LayoutParams.PARENT_ID;
		lp.endToEnd = ConstraintLayout.LayoutParams.PARENT_ID;
		lp.topToTop = ConstraintLayout.LayoutParams.PARENT_ID;
		lp.bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID;
		glow.setElevation(toIntPx(ctx, 40));
		glow.setLeftInset(voiceInset(cl));
		cl.addView(glow, lp);
	}

	/** Asistan sahnesinin başladığı yer: sol sütunun sağ kenarı ({@code cl} içinde, px); sütun yoksa 0. */
	public int voiceInset(ConstraintLayout cl) {
		try {
			me.aap.fermata.ui.view.YoldaRail rail = yoldaRail;
			if ((rail != null) && rail.isShown() && (rail.getWidth() > 0)) {
				int[] hl = new int[2], rl = new int[2];
				cl.getLocationInWindow(hl);
				rail.getLocationInWindow(rl);
				int right = rl[0] - hl[0] + rail.getWidth();
				if ((right > 0) && (right < cl.getWidth() / 2)) return right;
			}
		} catch (Throwable ex) {
			Log.e(ex, "Sesli asistan: sol menü ölçülemedi");
		}
		return 0;
	}

	private void styleVoiceButton(android.widget.FrameLayout b) {
		Context ctx = b.getContext();
		me.aap.fermata.ui.view.YoldaStyle.Theme t = me.aap.fermata.ui.view.YoldaStyle.current(ctx);
		int size = (b.getLayoutParams() != null) ? b.getLayoutParams().width : toIntPx(ctx, 56);
		int in = toIntPx(ctx, 4);
		android.graphics.drawable.GradientDrawable halo = new android.graphics.drawable.GradientDrawable();
		halo.setShape(android.graphics.drawable.GradientDrawable.OVAL);
		halo.setColor((t.blobs[1] & 0x00FFFFFF) | 0x33000000);
		android.graphics.drawable.GradientDrawable core = new android.graphics.drawable.GradientDrawable();
		core.setShape(android.graphics.drawable.GradientDrawable.OVAL);
		core.setGradientType(android.graphics.drawable.GradientDrawable.RADIAL_GRADIENT);
		core.setGradientCenter(0.32f, 0.28f);
		core.setGradientRadius(size * 0.85f);
		me.aap.fermata.ui.view.YoldaMetal.Tone mt = me.aap.fermata.ui.view.YoldaMetal.on(ctx) ? me.aap.fermata.ui.view.YoldaMetal.tone(ctx) : null;
		if (mt != null) halo.setColor((mt.m() & 0x00FFFFFF) | 0x33000000);
		core.setColors((mt != null) ? new int[]{mt.hi(), mt.m(), mt.lo()} : new int[]{lighten(t.blobs[2]), t.blobs[0], t.blobs[1]});
		android.graphics.drawable.GradientDrawable sheen = new android.graphics.drawable.GradientDrawable(
				android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM, new int[]{0x66FFFFFF, 0x00FFFFFF});
		sheen.setShape(android.graphics.drawable.GradientDrawable.OVAL);
		android.graphics.drawable.GradientDrawable rim = new android.graphics.drawable.GradientDrawable();
		rim.setShape(android.graphics.drawable.GradientDrawable.OVAL);
		rim.setStroke(Math.max(1, toIntPx(ctx, 1)), 0xB3FFFFFF);
		android.graphics.drawable.LayerDrawable ld = new android.graphics.drawable.LayerDrawable(
				new android.graphics.drawable.Drawable[]{halo, core, sheen, rim});
		ld.setLayerInset(1, in, in, in, in);
		ld.setLayerInset(2, in + toIntPx(ctx, 3), in + toIntPx(ctx, 2), in + toIntPx(ctx, 3), size / 2);
		ld.setLayerInset(3, in, in, in, in);
		b.setBackground(ld);
		b.setOutlineProvider(new android.view.ViewOutlineProvider() {
			@Override
			public void getOutline(View v, android.graphics.Outline o) {
				o.setOval(in, in, v.getWidth() - in, v.getHeight() - in);
			}
		});
		if (VERSION.SDK_INT >= 28) {
			b.setOutlineSpotShadowColor(t.blobs[0]);
			b.setOutlineAmbientShadowColor(t.blobs[1]);
		}
		me.aap.fermata.ui.view.YoldaAiGlow.attach(b, 4); // dairenin kenarında temanın renkleriyle dönen ışıltı
	}

	private static int lighten(int c) {
		int r = (c >> 16) & 0xFF, g = (c >> 8) & 0xFF, bl = c & 0xFF;
		r += (255 - r) * 2 / 5;
		g += (255 - g) * 2 / 5;
		bl += (255 - bl) * 2 / 5;
		return 0xFF000000 | (r << 16) | (g << 8) | bl;
	}

	/**
	 * Tema değişti (telefonda ya da araçta): bu ekranın zemini, menüsü, oynatıcısı, sesli düğmesi ve sayfaları
	 * yeni renklerle yeniden kurulur. Önceden yalnız açık sayfa yenileniyor, gerisi eski renkte kalıyordu.
	 */
	/** Son uygulanan tema (otomatik temada dilim değişince yeniden kurmak için). */
	private int appliedTheme = -1;
	private final Runnable autoThemeTick = new Runnable() {
		@Override
		public void run() {
			App.get().getHandler().removeCallbacks(this);
			if (!themeTickOn) return;
			yoldaAutoThemeTick();
			App.get().getHandler().postDelayed(this, 30_000);
		}
	};

	private boolean themeTickOn;

	/** Otomatik tema: araç gece kipini bildirir; gündüz / gece dilimi değiştiyse ekranlar yeni temayla kurulur. */
	public void yoldaAutoThemeTick() {
		Context ctx = getContext();
		if (isCarActivity()) {
			int m = ctx.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
			me.aap.fermata.ui.view.YoldaStyle.setCarNight(m == Configuration.UI_MODE_NIGHT_YES);
		}
		yoldaRefreshThemeIfChanged();
	}

	/** Uygulanan kart renkleri kipi (değişince ekranlar yeniden boyanır). */
	private String appliedCardColors;
	private String appliedGlass;

	/** Ekran kapandı (döndürme, araçtan ayrılma): sıraya girmiş tema yenilemesi eski ekranı kurmaya kalkıp uygulamayı kapatıyordu. */
	private boolean yoldaDestroyed;

	private void yoldaRefreshThemeIfChanged() {
		if (yoldaDestroyed) return;
		int i = me.aap.fermata.ui.view.YoldaStyle.index(getContext());
		String cc = me.aap.fermata.ui.view.YoldaCardColors.mode(getContext());
		boolean ccChanged = (appliedCardColors != null) && !appliedCardColors.equals(cc);
		appliedCardColors = cc;
		String glass = me.aap.fermata.ui.view.YoldaGlass.look(getContext()); // cam görünümü de aynı yoldan yenilenir
		boolean glassChanged = (appliedGlass != null) && !appliedGlass.equals(glass);
		appliedGlass = glass;
		if ((i == appliedTheme) && !ccChanged && !glassChanged) return;
		boolean first = appliedTheme < 0;
		appliedTheme = i;
		if (!first) yoldaRefreshTheme();
	}

	private void yoldaRefreshTheme() {
		Context ctx = getContext();
		appliedTheme = me.aap.fermata.ui.view.YoldaStyle.index(ctx);
		me.aap.fermata.ui.view.YoldaStyle.refreshBackdrop(ctx);
		if (body != null) body.pane(); // iç sayfaların ortak camı yeni görünümde
		if (yoldaStageBg && (yoldaStageView != null)) paintStage(yoldaStageView);
		try {
			if (navBar instanceof me.aap.fermata.ui.view.FermataNavBarView nb) nb.applyYoldaPill();
		} catch (Throwable ignore) {
		}
		if (voiceButton != null) styleVoiceButton(voiceButton);
		if (yoldaPageBar != null) yoldaPageBar.applyTheme(); // sayfa çubuğu ve alttaki Merhaba Yolda da yeni temayla
		if (yoldaRail != null) yoldaRail.applyTheme(); // sütundaki Merhaba Yolda ve kısayollar temanın vurgusunda
		if (yoldaBack != null) {
			yoldaBack.setBackground(me.aap.fermata.ui.view.YoldaStyle.glass(ctx,
					me.aap.fermata.ui.view.YoldaStyle.current(ctx), 999));
		}
		if (dock != null) dock.invalidate(); // kapsül camı yeni temada
		ControlPanelView cp = getControlPanel();
		if (cp != null) cp.rebuildYoldaBar();
		// Sayfalar: gizlileri bırak (açılınca yeni renklerle kurulur), açık olanı yeniden kur.
		// Web sayfaları (YouTube, tarayıcı) bırakılmaz: içerik yeniden yüklenmesin.
		// Pano'daki küçük ekrana taşınmış YouTube sayfası önce yerine dönsün. Yoksa YouTube sayfasının görünümünde
		// web görünümü bulunmuyor, sayfa "web sayfası değil" sanılıp kaldırılıyor; müzik ölü sayfaya ~40 sn yeniden
		// yüklüyordu (araç günlüğü 18 Ara, tema değişimi; emülatör testi muzikTemaDegisinceSurer)
		me.aap.fermata.ui.view.YoldaTubeInline.restore();
		int active = getActiveFragmentId();
		Fragment activeF = null;
		var tr = getSupportFragmentManager().beginTransaction();
		int n = 0;
		for (Fragment f : new ArrayList<>(getSupportFragmentManager().getFragments())) {
			if (!(f instanceof me.aap.utils.ui.fragment.ActivityFragment af)) continue;
			View fv = f.getView();
			if ((fv != null) && hasWebView(fv)) continue;
			if (af.getFragmentId() == R.id.youtube_fragment) continue; // müzik / video sayfası hiçbir durumda kaldırılmaz
			if (af.getFragmentId() == active) {
				activeF = f;
				continue;
			}
			tr.remove(f);
			n++;
		}
		try {
			if (n > 0) tr.commitNowAllowingStateLoss();
		} catch (Exception ex) {
			Log.e(ex, "Tema: sayfalar yenilenemedi");
		}
		if (activeF != null) recreateFragment(activeF);
		if (isCarActivityNotMirror()) { // Android Auto çubukları da yeni temanın renginde
			try {
				Object act = getAppActivity();
				act.getClass().getMethod("yoldaBarColors").invoke(act);
			} catch (Throwable ignore) {
			}
		}
		me.aap.fermata.ui.fragment.YoldaLog.add("Tema: " + me.aap.fermata.ui.view.YoldaStyle.current(ctx).name
				+ " (" + (isCarActivity() ? "araç" : "telefon") + ")");
	}

	// ---- v5: sabit sol sütun + tek çalışma alanı (kabuk yok) ----

	@Nullable
	private me.aap.fermata.ui.view.YoldaRail yoldaRail;
	/** v5: video tam ekranda (sütun gizli); küçültünce alana döner. */
	private boolean yoldaV5Full;
	@Nullable
	private AppCompatImageView yoldaFullBtn;
	private boolean yoldaStageBg;
	@Nullable
	private View yoldaStageView;

	/** Çalışma alanının çerçevesi yok: cam üstüne cam kalabalık yapıyordu (tasarım 24 Ara, bütün görünümler). */
	private static void paintStage(View b) {
		b.setBackground(null);
	}

	@Nullable
	private android.graphics.drawable.Drawable yoldaBodyBg;

	@Nullable
	public me.aap.fermata.ui.view.YoldaRail getYoldaRail() {
		return yoldaRail;
	}

	/** Ana sayfa (sütundaki "Ana sayfa" ve kabuktaki ⌂ ile aynı). */
	public void yoldaGoHome() {
		me.aap.fermata.ui.view.YoldaNowPlaying.hide(this);
		if (getActiveFragment() instanceof me.aap.fermata.ui.fragment.YoldaDeckFragment d) d.closeInner();
		showFragment(R.id.home_fragment);
		App.get().getHandler().postDelayed(() -> {
			if (getActiveFragment() instanceof me.aap.fermata.ui.fragment.YoldaDeckFragment d) d.goHomeCard();
		}, 120);
	}

	@Nullable
	private me.aap.fermata.ui.view.YoldaPageBar yoldaPageBar;
	/** Dar ekranda iç sayfa: sabit sayfa çubuğu görünür, kabuk yok. */
	private boolean yoldaPageBarOn;
	private int yoldaPageBarFid;
	/** Dikey telefon ana sayfası: altta geniş Merhaba Yolda, kabuk yok. */
	private boolean yoldaHomeBarOn;

	/** Yatayda sayfa çubuğu soldaysa araç çubuğu (Fermata klasörleri) onun sağından başlar (dp). */
	private int toolbarBarPad() {
		android.content.res.Configuration c = getContext().getResources().getConfiguration();
		return (yoldaPaged && !me.aap.fermata.ui.view.YoldaStyle.v5(getContext()) && (c.screenWidthDp > c.screenHeightDp))
				? me.aap.fermata.ui.view.YoldaPageBar.SIZE_DP : 0;
	}

	/** Dikey telefon ana sayfası: altta geniş Merhaba Yolda (hız göstergesi onun içinde, yüzen kabuk yok). */
	public boolean isYoldaHomeBar() {
		return yoldaHomeBarOn;
	}

	/** Testler için: sayfa çubuğu kipinden bağımsız (ana sayfa kipinde de). */
	@Nullable
	public me.aap.fermata.ui.view.YoldaPageBar getYoldaPageBarView() {
		return yoldaPageBar;
	}

	/** Testler için: dar ekranın sayfa çubuğu (yoksa / gizliyse null). */
	@Nullable
	public View getYoldaPageBar() {
		return yoldaPageBarOn ? yoldaPageBar : null;
	}

	/** Sayfa çubuğunu yerleştir: yatayda solda sütun, dikeyde üstte şerit. */
	private void placePageBar(boolean on, boolean land) {
		me.aap.fermata.ui.view.YoldaPageBar pb = yoldaPageBar;
		if (pb == null) return;
		// çalan ekranı (tam ekran) açıkken çubuk gizli: üstüne binmesin
		int vis = on ? (me.aap.fermata.ui.view.YoldaNowPlaying.isShown(this) ? View.INVISIBLE : VISIBLE) : GONE;
		if (pb.getVisibility() != vis) pb.setVisibility(vis);
		pb.setActive(vis == VISIBLE);
		if (!on || yoldaHomeBarOn || !(pb.getLayoutParams() instanceof ConstraintLayout.LayoutParams l)) return; // ana sayfa kipi ayrı yerleşir
		Context ctx = getContext();
		int s = toIntPx(ctx, me.aap.fermata.ui.view.YoldaPageBar.SIZE_DP);
		int top = me.aap.fermata.ui.view.YoldaStyle.cutoutTop(ctx);
		int w = land ? s : 0, h = land ? 0 : s;
		if ((l.width != w) || (l.height != h) || (l.topMargin != top) || (l.bottomMargin != 0) || (l.endToEnd != (land ? ConstraintLayout.LayoutParams.UNSET : ConstraintLayout.LayoutParams.PARENT_ID))) {
			l.width = w;
			l.height = h;
			l.startToStart = l.leftToLeft = l.topToTop = ConstraintLayout.LayoutParams.PARENT_ID;
			l.endToEnd = l.rightToRight = land ? ConstraintLayout.LayoutParams.UNSET : ConstraintLayout.LayoutParams.PARENT_ID;
			l.bottomToBottom = land ? ConstraintLayout.LayoutParams.PARENT_ID : ConstraintLayout.LayoutParams.UNSET;
			l.topMargin = top;
			l.bottomMargin = l.leftMargin = l.rightMargin = 0;
			pb.setLayoutParams(l);
		}
		pb.setVertical(land);
	}

	/** v5 video tam ekranda mı. */
	public boolean isYoldaFull() {
		return yoldaV5Full;
	}

	/** Ana sayfada kartın içi açık mı (sütunda Geri / Ana sayfa gösterilir). */
	public boolean yoldaHomeInner() {
		return (getActiveFragment() instanceof me.aap.fermata.ui.fragment.YoldaDeckFragment d) && d.hasInner();
	}

	// Telefon ve araç ekranı aynı işlemde birlikte açık: bunlar ortak (static) iken telefonun ana ekranı kurulunca ya da
	// kapanınca araçtaki video kartının ayarı da değişiyordu.
	/** Kullanıcı video + harita bölünmüş ekranını açtı (tarayıcı ekranındayken korunur). */
	public boolean yoldaSplitOn;
	/** Yatay Pano açık: ana ekranda çalan video tam ekran yerine kartın alanında oynar. */
	public boolean yoldaInlineVideo;
	/** Dar ekranda iç sayfa: sabit sayfa çubuğu var, yüzen kabuk yok. */
	public boolean yoldaPaged;
	/** Kullanıcı videoyu kendisi büyüttü: ana ekranın yenilemesi onu küçük pencereye geri almasın. */
	public boolean yoldaUserFull;

	/** v5: çalışma alanı tam ekran (sütun gizli; tarayıcı vb. için). Soldaki dil ya da Geri ile eski haline döner. */
	private boolean yoldaAreaFull;
	@Nullable
	private AppCompatImageView yoldaAreaTab;

	public boolean isYoldaAreaFull() {
		return yoldaAreaFull;
	}

	public void setYoldaAreaFull(boolean full) {
		if (yoldaAreaFull == full) return;
		yoldaAreaFull = full;
		me.aap.fermata.ui.fragment.YoldaLog.add(full ? "Çalışma alanı tam ekran" : "Çalışma alanı eski haline döndü");
		applyYoldaRail();
		if (yoldaRail != null) yoldaRail.refresh();
	}

	/** Alan tam ekranken solda ince dil: dokununca sütun geri gelir. */
	private void updateAreaTab(boolean show) {
		if (!(findViewById(R.id.main_activity) instanceof ConstraintLayout cl)) return;
		Context ctx = getContext();
		if (show && (yoldaAreaTab == null)) {
			AppCompatImageView v = new AppCompatImageView(ctx);
			v.setImageResource(R.drawable.yi_right);
			v.setImageTintList(ColorStateList.valueOf(0xFFFFFFFF));
			// Görünen hap 24 dp, dokunma alanı 48 dp (kartın boş kenarına taşar). Kamera girintili telefonda pencere ekranın
			// kenarından başlamıyor: düz kesik sol kenar havada duruyordu, artık her yanı yuvarlak
			int gl = toIntPx(ctx, 4), gr = toIntPx(ctx, 20), gv = toIntPx(ctx, 6);
			v.setPadding(gl, gv, gr, gv);
			v.setScaleType(android.widget.ImageView.ScaleType.CENTER_INSIDE);
			android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable();
			g.setCornerRadius(toIntPx(ctx, 12));
			g.setColor(0x33FFFFFF);
			g.setStroke(Math.max(1, toIntPx(ctx, 1)), 0x59FFFFFF);
			v.setBackground(new android.graphics.drawable.InsetDrawable(g, gl, gv, gr, gv));
			v.setContentDescription("Sütunu göster");
			v.setClickable(true);
			v.setFocusable(true);
			v.setElevation(toIntPx(ctx, 26));
			v.setOnClickListener(x -> {
				me.aap.fermata.ui.view.YoldaStyle.haptic(x);
				setYoldaAreaFull(false);
			});
			ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(toIntPx(ctx, 48), toIntPx(ctx, 84));
			lp.startToStart = lp.leftToLeft = lp.topToTop = lp.bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID;
			cl.addView(v, lp);
			yoldaAreaTab = v;
		}
		if (yoldaAreaTab != null) {
			int vis = show ? VISIBLE : GONE;
			if (yoldaAreaTab.getVisibility() != vis) yoldaAreaTab.setVisibility(vis);
		}
	}

	/** v5: videoyu tam ekran yap (sütun gizlenir) ya da alana geri al. */
	public void setYoldaFull(boolean full) {
		if (yoldaV5Full == full) return;
		yoldaV5Full = full;
		me.aap.fermata.ui.fragment.YoldaLog.add(full ? "Video tam ekran" : "Video alana döndü");
		applyYoldaRail();
		updateFullButton();
	}

	private void installYoldaRail(ConstraintLayout host) {
		Context ctx = host.getContext();
		me.aap.fermata.ui.view.YoldaRail r = new me.aap.fermata.ui.view.YoldaRail(this);
		r.setId(View.generateViewId());
		r.setElevation(toIntPx(ctx, 13));
		ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(
				toIntPx(ctx, me.aap.fermata.ui.view.YoldaRail.widthDp(ctx) + 22), 0);
		lp.startToStart = lp.topToTop = lp.bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID;
		host.addView(r, lp);
		yoldaRail = r;
		r.setVisibility(GONE);
		// dar ekranda iç sayfaların sabit çubuğu (yüzen kabuğun yerine)
		me.aap.fermata.ui.view.YoldaPageBar pb = new me.aap.fermata.ui.view.YoldaPageBar(this);
		pb.setElevation(toIntPx(ctx, 13));
		pb.setVisibility(GONE);
		host.addView(pb, new ConstraintLayout.LayoutParams(0, 0));
		yoldaPageBar = pb;
		for (int id : new int[]{R.id.body_layout, R.id.tool_bar, R.id.control_panel}) {
			View v = host.findViewById(id);
			if ((v != null) && (v.getLayoutParams() instanceof ConstraintLayout.LayoutParams vl)) {
				// başlangıç kısıtı soldaki karşılığına da çözülmüş olur: ikisi birlikte değişmeli (yoksa alan sütunun altında kalıyordu)
				vl.startToStart = vl.leftToLeft = ConstraintLayout.LayoutParams.UNSET;
				vl.startToEnd = vl.leftToRight = r.getId();
				// genişlik "match_parent" ise yatay kısıtlar yok sayılır (alan ekranın solundan başlıyordu): kısıtlara göre
				vl.width = ConstraintLayout.LayoutParams.MATCH_CONSTRAINT;
				vl.endToEnd = vl.rightToRight = ConstraintLayout.LayoutParams.PARENT_ID;
				v.setLayoutParams(vl);
			}
		}
		// Kabuk v5'te hiç görünmez: düğmelerin kendi güncellemeleri yeniden açsa da her çizimden önce kapatılır
		host.addOnLayoutChangeListener((v, l, t, rr, b, ol, ot, or, ob) -> {
			if ((rr - l != or - ol) || (b - t != ob - ot)) v.post(this::applyYoldaRail);
		});
		addBroadcastListener((me.aap.utils.ui.activity.ActivityListener) (a, e) -> {
			if (e == me.aap.utils.ui.activity.ActivityListener.FRAGMENT_CHANGED) {
				applyYoldaRail();
				me.aap.fermata.ui.view.YoldaNavStrip.sync(this); // ana ekranda Navigasyon kartı, başka sayfada yol şeridi
				if (yoldaRail != null) yoldaRail.refresh();
			}
		});
		host.post(this::applyYoldaRail);
	}

	/** v5'te düzenden çıkarılan kabuk düğmeleri: yerine dönmeleri için sıra ve yerleşim. */
	private final java.util.List<Object[]> yoldaShellOut = new java.util.ArrayList<>();

	/**
	 * Kabuk v5'te hiç görünmez: düğmeler düzenden çıkarılır (kendi güncellemeleri görünür yapsa da ekranda yoklar;
	 * her karede gizlemek düzen döngüsüne yol açıyordu). v5 kapanınca aynı sırayla geri eklenir.
	 */
	private boolean shellPartial;

	private void hideShell() {
		hideShell(false);
	}

	/** @param micOnly yalnız yüzen sesli düğme ve küre (dikey ana sayfa: altta geniş Merhaba Yolda var) */
	private void hideShell(boolean micOnly) {
		if (!yoldaShellOut.isEmpty() && (shellPartial != micOnly)) showShell(); // kip değişti: önce geri koy
		if (!yoldaShellOut.isEmpty() || !(findViewById(R.id.main_activity) instanceof ConstraintLayout host)) return;
		shellPartial = micOnly;
		java.util.List<View> all = new java.util.ArrayList<>();
		for (View v : micOnly ? new View[]{voiceButton, orb} : new View[]{voiceButton, deckBack, deckPrev, deckPark, dock, orb}) // hız / radar göstergesi kabuk değil: videoda gerekli
			if ((v != null) && (v.getParent() == host)) all.add(v);
		all.sort((x, y) -> Integer.compare(host.indexOfChild(x), host.indexOfChild(y)));
		for (View v : all) yoldaShellOut.add(new Object[]{v, host.indexOfChild(v), v.getLayoutParams()});
		for (int i = all.size() - 1; i >= 0; i--) host.removeView(all.get(i));
	}

	private void showShell() {
		if (yoldaShellOut.isEmpty() || !(findViewById(R.id.main_activity) instanceof ConstraintLayout host)) return;
		for (Object[] o : yoldaShellOut) {
			View v = (View) o[0];
			if (v.getParent() != null) continue;
			host.addView(v, Math.min((int) o[1], host.getChildCount()), (android.view.ViewGroup.LayoutParams) o[2]);
		}
		yoldaShellOut.clear();
	}

	/**
	 * v5'te alttaki oynatıcı çubuğu yok (çalan sütundaki mini oynatıcıda): ekran dışına alınır; videoda denetimler
	 * videonun üstünde kalır. Görünürlüğüne dokunulmaz (kendi mantığı bozulmasın).
	 */
	private void placeControlPanel(boolean v5) {
		ControlPanelView cp = getControlPanel();
		if (cp == null) return;
		boolean away = v5 && !videoMode;
		float ty = away ? 100_000f : 0f;
		if (cp.getTranslationY() != ty) cp.setTranslationY(ty);
	}

	private static String yoldaCarSizeLogged;
	private boolean yoldaCarGuardDone;

	/** Kurulum adımı: hata verirse günlüğe (kaynağıyla) yazılır, kurulumun kalanı sürer. */
	private void yoldaStep(String name, Runnable step) {
		try {
			step.run();
		} catch (Throwable ex) {
			me.aap.fermata.ui.fragment.YoldaLog.add("Kurulum hatası (" + name + (isCarActivity() ? ", araç" : "") + "): " + ex
					+ yoldaWhere(ex));
		}
	}

	/** Hatanın Yolda kodundaki ilk üç satırı (kısa iz). */
	public static String yoldaWhere(Throwable ex) {
		StringBuilder b = new StringBuilder();
		int n = 0;
		for (StackTraceElement e : ex.getStackTrace()) {
			if (!e.getClassName().startsWith("me.aap.")) continue;
			b.append(n == 0 ? " @ " : " ← ").append(e.getClassName().substring(e.getClassName().lastIndexOf('.') + 1))
					.append('.').append(e.getMethodName()).append(':').append(e.getLineNumber());
			if (++n == 3) break;
		}
		return b.toString();
	}

	/** Araç açılışından 3 sn sonra: düzenin durumu günlüğe; açılış düzeltmesi daha önce çalışmadıysa şimdi. */
	private void yoldaCarDiag() {
		// sol sütun kurulmamışsa (kurulum yarıda kaldı) şimdi kur: boş ekran + kabuk kalmasın
		if ((yoldaRail == null) && me.aap.fermata.ui.view.YoldaStyle.glassActive
				&& (findViewById(R.id.main_activity) instanceof ConstraintLayout host)) {
			me.aap.fermata.ui.fragment.YoldaLog.add("Araç tanı: sol sütun kurulmamıştı, şimdi kuruluyor");
			if (voiceButton == null) yoldaStep("sesli düğme (geç)", () -> addVoiceButton(host));
			yoldaStep("sol sütun (geç)", () -> installYoldaRail(host));
			yoldaStep("düzen (geç)", this::applyYoldaRail);
		}
		try {
			Context ctx = getContext();
			Configuration c = ctx.getResources().getConfiguration();
			float d = ctx.getResources().getDisplayMetrics().density;
			View root = getAppActivity().findViewById(R.id.main_activity);
			String real = (root == null) ? "kök yok" : (Math.round(root.getWidth() / d) + "x" + Math.round(root.getHeight() / d) + " dp");
			me.aap.fermata.ui.fragment.YoldaLog.add("Araç tanı: yapılandırma " + c.screenWidthDp + "x" + c.screenHeightDp
					+ " dp, gerçek " + real + ", yoğunluk " + d + " · cam tema " + me.aap.fermata.ui.view.YoldaStyle.glassActive
					+ " · sütun " + ((yoldaRail == null) ? "kurulmadı" : (yoldaRail.getVisibility() == VISIBLE) ? "görünür" : "gizli")
					+ " · v5 " + me.aap.fermata.ui.view.YoldaStyle.v5(getContext()) + " (bu ekran " + yoldaRailVisible + ")"
					+ " · kabuk " + (yoldaShellOut.isEmpty() ? "açık" : "gizli")
					+ " · sayfa " + getActiveFragmentId() + " · bekçi " + (yoldaCarGuardDone ? "çalıştı" : "çalışmadı"));
			if (!yoldaCarGuardDone) yoldaStartupGuard("2,5 sn (araç, geç)");
		} catch (Throwable ex) {
			me.aap.fermata.ui.fragment.YoldaLog.add("Araç tanı: " + ex);
		}
	}

	/**
	 * Bu etkinlikte sabit sol sütun (v5) kullanılıyor mu.
	 */
	private boolean yoldaRailVisible;

	/** Son açılamayan sayfa ve nedeni; testler her testin sonunda boş olmasını bekler. */
	@Nullable
	public static volatile String yoldaPageError;

	public boolean isYoldaRailVisible() {
		return yoldaRailVisible;
	}

	/** v5 düzenini uygula: sütun, çalışma alanının çerçevesi ve tam ekran. Ekran ölçüsü / sayfa / video değişince. */
	public void applyYoldaRail() {
		me.aap.fermata.ui.view.YoldaRail r = yoldaRail;
		BodyLayout b = getBody();
		if ((r == null) || (b == null)) {
			hideShell(false); // sütun kurulmamış olsa da kabuk görünmesin
			return;
		}
		Context ctx = getContext();
		boolean want = me.aap.fermata.ui.view.YoldaStyle.v5Wanted(ctx);
		if (!want) yoldaV5Full = yoldaAreaFull = false;
		if (yoldaAreaFull && (getActiveFragmentId() == R.id.home_fragment) && !yoldaHomeInner()) yoldaAreaFull = false; // ana sayfada sütun hep var
		boolean videoFull = want && videoMode && yoldaV5Full;
		boolean areaFull = want && !videoFull && yoldaAreaFull;
		boolean full = videoFull || areaFull;
		boolean show = want && !full;
		boolean was = yoldaRailVisible; // bu etkinliğin önceki durumu
		yoldaRailVisible = want;
		updateAreaTab(areaFull);
		// dar ekran (v5 yok): iç sayfalarda kabuk yerine sabit sayfa çubuğu
		android.content.res.Configuration cfg = ctx.getResources().getConfiguration();
		boolean land = cfg.screenWidthDp > cfg.screenHeightDp;
		boolean homeId = getActiveFragmentId() == R.id.home_fragment;
		// dar yatay telefon ana sayfası da: solda sütun (hız göstergesi + mikrofon), yüzen kabuk yok
		// araçta da (540 dp'den dar araç ekranı): kabuk yok; çok dar ekranda (<560 dp) sütun üst satırı taşırıyordu
		boolean car = isCarActivity();
		// araçta (440 dp'den dar ekran) ana sayfada da ince sütun: sol kısım hiç yok kalmasın
		// kabuk hiçbir yerde yok: yatay ana sayfada sütun yoksa her genişlikte sayfa çubuğu
		boolean landHome = homeId && land;
		if (car) {
			String key = cfg.screenWidthDp + "x" + cfg.screenHeightDp + "@" + cfg.densityDpi;
			if (!key.equals(yoldaCarSizeLogged)) { // gerçek araç ekranı boyutu (düzen kararını görmek için)
				yoldaCarSizeLogged = key;
				me.aap.fermata.ui.fragment.YoldaLog.add("Araç ekranı: " + cfg.screenWidthDp + "x" + cfg.screenHeightDp
						+ " dp, " + cfg.densityDpi + " dpi · " + (want ? "geniş sütun" : landHome ? "ince sütun" : "sütun yok"));
			}
		}
		boolean pageBar = !want && me.aap.fermata.ui.view.YoldaStyle.DECK && !videoMode && (!homeId || landHome);
		// dikey telefon ana sayfası: yüzen kabuk yerine altta geniş Merhaba Yolda (tasarımdaki telefon düzeni)
		boolean homeBar = !want && me.aap.fermata.ui.view.YoldaStyle.DECK && !videoMode && !land && !isCarActivity()
				&& (getActiveFragmentId() == R.id.home_fragment);
		yoldaHomeBarOn = homeBar;
		yoldaPaged = pageBar;
		int fid = getActiveFragmentId();
		if ((pageBar != yoldaPageBarOn) || (pageBar && (fid != yoldaPageBarFid))) {
			// sayfa değişince de (dar yatay ana sayfada da çubuk var: kip değişmeden iç sayfaya geçiliyor) araç
			// çubuğunun sol payı yeniden hesaplansın; yoksa sayfa düğmeleri mikrofonla çakışıyordu
			yoldaPageBarOn = pageBar;
			yoldaPageBarFid = fid;
			App.get().getHandler().post(this::updateBodyTopPadding);
		}
		// araç çubuğunun sol payı (sayfa çubuğu varsa yanında): yalnız kurulurken hesaplanıyordu, çubuk sonradan
		// gelince sayfa düğmeleri mikrofonla çakışıyordu
		View tbv = findViewById(R.id.tool_bar);
		if ((tbv != null) && (tbv.getLayoutParams() instanceof ConstraintLayout.LayoutParams tbl)) {
			int lm = toIntPx(ctx, me.aap.fermata.ui.view.YoldaStyle.searchLeftDp(getContext()) + toolbarBarPad());
			if (tbl.leftMargin != lm) {
				tbl.leftMargin = lm;
				tbv.setLayoutParams(tbl);
			}
		}
		if (yoldaPageBar != null) {
			yoldaPageBar.setLandHome(pageBar && landHome);
			yoldaPageBar.setHome(homeBar);
		}
		placePageBar(pageBar || homeBar, land && !homeBar);
		if (homeBar && (yoldaPageBar != null) && (yoldaPageBar.getLayoutParams() instanceof ConstraintLayout.LayoutParams hl)) {
			int s = toIntPx(ctx, me.aap.fermata.ui.view.YoldaStyle.VOICE_DP);
			int bm = toIntPx(ctx, me.aap.fermata.ui.view.YoldaStyle.VOICE_BOTTOM_DP);
			if ((hl.height != s) || (hl.topToTop != ConstraintLayout.LayoutParams.UNSET) || (hl.bottomMargin != bm)) {
				hl.width = 0;
				hl.height = s;
				hl.startToStart = hl.leftToLeft = hl.endToEnd = hl.rightToRight = hl.bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID;
				hl.topToTop = ConstraintLayout.LayoutParams.UNSET;
				hl.topMargin = 0;
				hl.bottomMargin = bm;
				hl.leftMargin = hl.rightMargin = toIntPx(ctx, 16);
				yoldaPageBar.setLayoutParams(hl);
			}
		}
		// "Şimdi çalıyor" açılışını bitirip her yeri örttüyse sütun gizli (gövde de o an gizlenir)
		boolean covered = (b.getVisibility() == View.INVISIBLE) && me.aap.fermata.ui.view.YoldaNowPlaying.isShown(this);
		int vis = !show ? GONE : covered ? View.INVISIBLE : VISIBLE;
		if (r.getVisibility() != vis) r.setVisibility(vis);
		if (r.getLayoutParams() instanceof ConstraintLayout.LayoutParams rl) {
			int top = me.aap.fermata.ui.view.YoldaStyle.cutoutTop(ctx) + toIntPx(ctx, isCarActivity() ? 4 : 6); // üst ve alt boşluk 12 dp (kullanıcı isteği 27 Ara)
			if ((r.getPaddingTop() != top) || (r.getPaddingLeft() != toIntPx(ctx, 22)))
				r.setPadding(toIntPx(ctx, 22), top, 0, toIntPx(ctx, me.aap.fermata.ui.view.YoldaRail.STRIP_BOTTOM_DP));
			int w = toIntPx(ctx, me.aap.fermata.ui.view.YoldaRail.widthDp(ctx) + 22);
			if (rl.width != w) {
				rl.width = w;
				r.setLayoutParams(rl);
			}
		}
		if (b.getLayoutParams() instanceof ConstraintLayout.LayoutParams bl) {
			boolean framed = show || areaFull; // alan tam ekranda da çerçeveli (solda dil için pay)
			// sütunlu düzen: ortak boşluklar (sütun → içerik 16, sağ ve alt 24); payın kalanı sayfanın içinde
			int m = framed ? toIntPx(ctx, areaFull ? 10 : me.aap.fermata.ui.view.YoldaStyle.BODY_RIGHT) : 0;
			int left = areaFull ? toIntPx(ctx, 32) : framed ? toIntPx(ctx, me.aap.fermata.ui.view.YoldaStyle.BODY_LEFT) : 0;
			int top = framed ? (me.aap.fermata.ui.view.YoldaStyle.cutoutTop(ctx) + toIntPx(ctx, areaFull ? 10 : isCarActivity() ? 0 : 2)) : 0;
			if (pageBar) { // içerik sayfa çubuğunun yanında (yatay) / altında (dikey)
				int s = toIntPx(ctx, me.aap.fermata.ui.view.YoldaPageBar.SIZE_DP);
				if (land) left = s;
				else top = me.aap.fermata.ui.view.YoldaStyle.cutoutTop(ctx) + s;
			}
			int bottom = framed ? toIntPx(ctx, areaFull ? 10 : me.aap.fermata.ui.view.YoldaStyle.BODY_BOTTOM) : 0;
			// dikey ana sayfa: kartlar alttaki Merhaba Yolda çubuğunun üstünde biter (altına giriyordu)
			if (homeBar) bottom = toIntPx(ctx, me.aap.fermata.ui.view.YoldaStyle.VOICE_DP + me.aap.fermata.ui.view.YoldaStyle.VOICE_BOTTOM_DP + 8);
			if ((bl.leftMargin != left) || (bl.rightMargin != m) || (bl.topMargin != top) || (bl.bottomMargin != bottom)) {
				bl.leftMargin = left;
				bl.rightMargin = m;
				bl.topMargin = top;
				bl.bottomMargin = bottom;
				b.setLayoutParams(bl);
			}
		}
		// çalışma alanı: ince cam çerçeve (tasarımdaki sahne); kapanınca eski zemin
		boolean stage = show || areaFull;
		if (stage && !yoldaStageBg) {
			yoldaBodyBg = b.getBackground();
			yoldaStageView = b;
			paintStage(b);
			yoldaStageBg = true;
		} else if (!stage && yoldaStageBg) {
			b.setBackground(yoldaBodyBg);
			yoldaBodyBg = null;
			yoldaStageBg = false;
		}
		// çalışma alanı: yuvarlak köşeli çerçeve (içerik köşelerden taşmaz)
		boolean wideMap = me.aap.fermata.ui.fragment.NavFragment.wide(this); // harita alandan taşar: kesilmez
		if (stage && !wideMap && !b.getClipToOutline()) {
			float rad = toIntPx(ctx, 24);
			b.setOutlineProvider(new android.view.ViewOutlineProvider() {
				@Override
				public void getOutline(View view, android.graphics.Outline outline) {
					outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), rad);
				}
			});
			b.setClipToOutline(true);
		} else if ((!stage || wideMap) && b.getClipToOutline()) {
			b.setClipToOutline(false);
			b.setOutlineProvider(android.view.ViewOutlineProvider.BACKGROUND);
		}
		// Yüzen kabuk hiçbir yerde yok (kullanıcı isteği): gezinme sol sütunda, sayfa çubuğunda ya da altta Merhaba Yolda'da
		hideShell(false);
		placeControlPanel(want);
		if (want != was) {
			me.aap.fermata.ui.fragment.YoldaLog.add(want ? "v5 düzeni: sabit sütun + çalışma alanı" : "v5 düzeni kapandı (dar / dikey ekran)");
			if (!want) updateDeckButtons(); // kabuk geri gelsin
			for (androidx.fragment.app.Fragment f : getSupportFragmentManager().getFragments())
				if (f instanceof me.aap.fermata.ui.fragment.YoldaDeckFragment d) d.v5Changed();
		}
		anchorVideoButtons();
		updateFullButton();
		me.aap.fermata.ui.view.YoldaNavStrip.sync(this); // sütun gizlenince / gelince şeridin boyu ve yeri
		me.aap.fermata.ui.view.YoldaCallScreen.start(this); // izin sonradan verildiyse de dinlemeye başlasın
	}

	/** v5: video düğmeleri (geri, bölünmüş, kapat, tam ekran) ekranın değil çalışma alanının köşelerinde. */
	private void anchorVideoButtons() {
		boolean stage = me.aap.fermata.ui.view.YoldaStyle.v5(getContext()) && !yoldaV5Full;
		int start = stage ? R.id.body_layout : ConstraintLayout.LayoutParams.PARENT_ID;
		Context ctx = getContext();
		int top = stage ? toIntPx(ctx, 12) : (me.aap.fermata.ui.view.YoldaStyle.cutoutTop(ctx) + toIntPx(ctx, 14));
		int side = stage ? toIntPx(ctx, 12) : toIntPx(ctx, 16);
		if ((yoldaBack != null) && (yoldaBack.getLayoutParams() instanceof ConstraintLayout.LayoutParams l)
				&& ((l.startToStart != start) || (l.topMargin != top))) {
			l.startToStart = start;
			l.topToTop = start;
			l.leftMargin = side;
			l.topMargin = top;
			yoldaBack.setLayoutParams(l);
		}
		if ((yoldaClose != null) && (yoldaClose.getLayoutParams() instanceof ConstraintLayout.LayoutParams l)
				&& ((l.endToEnd != start) || (l.topMargin != top))) {
			l.endToEnd = start;
			l.topToTop = start;
			l.rightMargin = side;
			l.topMargin = top;
			yoldaClose.setLayoutParams(l);
		}
	}

	/** Video sağ üst düğme grubunun en solundaki (kalite düğmesi bunun solunda durur); yoksa null. */
	@Nullable
	public View yoldaVideoTopRight() {
		if ((yoldaFullBtn != null) && (yoldaFullBtn.getVisibility() != GONE)) return yoldaFullBtn;
		if ((yoldaClose != null) && (yoldaClose.getVisibility() != GONE)) return yoldaClose;
		return null;
	}

	/** v5: kapat düğmesinin solunda köşeleri açan tam ekran / köşeleri toplayan küçült simgesi. */
	private void showFullButton(ConstraintLayout cl) {
		if (!me.aap.fermata.ui.view.YoldaStyle.v5(getContext()) || (yoldaClose == null)) {
			if (yoldaFullBtn != null) yoldaFullBtn.setVisibility(GONE);
			return;
		}
		Context ctx = getContext();
		if (yoldaFullBtn == null) {
			AppCompatImageView v = new AppCompatImageView(ctx);
			v.setImageTintList(ColorStateList.valueOf(0xFFFFFFFF));
			int p = toIntPx(ctx, 14);
			v.setPadding(p, p, p, p);
			v.setBackground(me.aap.fermata.ui.view.YoldaStyle.glass(ctx, me.aap.fermata.ui.view.YoldaStyle.current(ctx), 999));
			v.setClickable(true);
			v.setFocusable(true);
			v.setElevation(toIntPx(ctx, 25));
			v.setOnClickListener(x -> {
				me.aap.fermata.ui.view.YoldaStyle.haptic(x);
				getControlPanel().keepVideoControls();
				setYoldaFull(!yoldaV5Full);
			});
			int s = toIntPx(ctx, isCarActivity() ? 56 : 52);
			ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(s, s);
			if (yoldaClose.getId() == View.NO_ID) yoldaClose.setId(View.generateViewId());
			lp.endToStart = yoldaClose.getId();
			lp.topToTop = yoldaClose.getId();
			lp.rightMargin = toIntPx(ctx, 10);
			v.setId(View.generateViewId());
			cl.addView(v, lp);
			yoldaFullBtn = v;
		}
		if (yoldaFullBtn.getVisibility() == GONE) yoldaFullBtn.setVisibility(View.INVISIBLE);
		updateFullButton();
	}

	private void updateFullButton() {
		AppCompatImageView v = yoldaFullBtn;
		if (v == null) return;
		if (!me.aap.fermata.ui.view.YoldaStyle.v5(getContext()) || !videoMode || (yoldaClose == null) || (yoldaClose.getVisibility() == GONE)) {
			if (v.getVisibility() != GONE) {
				v.setVisibility(GONE);
				me.aap.fermata.ui.view.YoldaQualityPill.update(this);
			}
			return;
		}
		if (isYoldaVideoUi()) videoUi(v, true, false); // ✕ ile birlikte görünür / gizlenir
		else if (v.getVisibility() == GONE) v.setVisibility(View.INVISIBLE);
		v.setImageResource(yoldaV5Full ? R.drawable.yi_full_exit : R.drawable.yi_full);
		v.setContentDescription(yoldaV5Full ? "Küçült" : "Tam ekran");
		me.aap.fermata.ui.view.YoldaQualityPill.update(this); // kalite düğmesi bu düğmenin solunda kalsın
	}

	/** Her sayfada sol altta, menünün hemen üstünde sesli asistan düğmesi (video tam ekranda gizlenir). */
	private void addVoiceButton(ConstraintLayout host) {
		Context ctx = host.getContext();
		android.widget.FrameLayout b = new android.widget.FrameLayout(ctx);
		voiceButton = b;
		b.setElevation(toIntPx(ctx, 12));
		b.setClickable(true);
		b.setFocusable(true);
		b.setContentDescription("Sesli komut");
		android.widget.ImageView mic = new android.widget.ImageView(ctx);
		mic.setImageResource(R.drawable.yi_mic);
		mic.setImageTintList(ColorStateList.valueOf(0xFFFFFFFF));
		int is = toIntPx(ctx, 30);
		b.addView(mic, new android.widget.FrameLayout.LayoutParams(is, is, Gravity.CENTER));
		b.setOnClickListener(v -> {
			v.animate().scaleX(0.9f).scaleY(0.9f).setDuration(80)
					.withEndAction(() -> v.animate().scaleX(1f).scaleY(1f).setDuration(140).start()).start();
			startVoiceAssistant();
		});
		boolean rail = (navBar != null) && navBar.isLeft();
		int s = toIntPx(ctx, me.aap.fermata.ui.view.YoldaStyle.DECK ? me.aap.fermata.ui.view.YoldaStyle.VOICE_DP : rail ? 56 : 60);
		ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(s, s);
		if (me.aap.fermata.ui.view.YoldaStyle.DECK) { // V2: şerit yok; içeriğin üstünde sol altta, oynatıcının üstünde
			lp.startToStart = ConstraintLayout.LayoutParams.PARENT_ID;
			lp.bottomToTop = R.id.control_panel;
			lp.leftMargin = toIntPx(ctx, 16);
			lp.bottomMargin = toIntPx(ctx, me.aap.fermata.ui.view.YoldaStyle.VOICE_BOTTOM_DP);
		} else if (rail) { // araç: dikey menünün en altında, ortalı
			lp.startToStart = R.id.nav_bar;
			lp.endToEnd = R.id.nav_bar;
			lp.bottomToBottom = R.id.nav_bar;
			lp.bottomMargin = toIntPx(ctx, 6);
			mic.getLayoutParams().width = mic.getLayoutParams().height = toIntPx(ctx, 24);
		} else { // telefon: alt menü kapsülünün solunda, aynı hizada
			lp.startToStart = ConstraintLayout.LayoutParams.PARENT_ID;
			lp.leftMargin = toIntPx(ctx, 16);
			lp.topToTop = R.id.nav_bar;
			lp.bottomToBottom = R.id.nav_bar;
		}
		b.setId(View.generateViewId());
		host.addView(b, lp);
		styleVoiceButton(b);
		// "Merhaba Yolda" dinlerken sağ üstte yeşil nokta
		View dot = new View(ctx);
		android.graphics.drawable.GradientDrawable dd = new android.graphics.drawable.GradientDrawable();
		dd.setShape(android.graphics.drawable.GradientDrawable.OVAL);
		dd.setColor(0xFF22C55E);
		dd.setStroke(Math.max(1, toIntPx(ctx, 2)), 0xFFFFFFFF);
		dot.setBackground(dd);
		dot.setVisibility(View.GONE);
		int ds = toIntPx(ctx, 14);
		android.widget.FrameLayout.LayoutParams dlp = new android.widget.FrameLayout.LayoutParams(ds, ds,
				Gravity.TOP | Gravity.END);
		dlp.topMargin = dlp.rightMargin = toIntPx(ctx, 4);
		b.addView(dot, dlp);
		Runnable wakeDot = new Runnable() {
			@Override
			public void run() {
				if (!b.isAttachedToWindow()) return;
				boolean on = me.aap.fermata.ui.fragment.YoldaWake.isListening();
				dot.setVisibility(on ? View.VISIBLE : View.GONE);
				b.setContentDescription(on ? "Sesli komut (Merhaba Yolda dinliyor)" : "Sesli komut");
				b.postDelayed(this, 1500);
			}
		};
		b.post(wakeDot);
		// Tema değişince (bu ya da diğer ekrandan) bu ekran da yenilensin. Dinleyici zayıf tutulduğu için alanda saklanır.
		if (themeListener == null) {
			themeListener = (sp, key) -> {
				if (me.aap.fermata.ui.view.YoldaStyle.THEME_KEYS.contains(key))
					App.get().getHandler().post(this::yoldaRefreshThemeIfChanged);
			};
			ctx.getApplicationContext().getSharedPreferences(me.aap.fermata.ui.view.YoldaStyle.PREFS,
					Context.MODE_PRIVATE).registerOnSharedPreferenceChangeListener(themeListener);
			if (isCarActivity()) { // araç açılışı: gece / gündüz kipi ve aracın son teması ilk kurulumdan önce
				int m = ctx.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
				me.aap.fermata.ui.view.YoldaStyle.setCarNight(m == Configuration.UI_MODE_NIGHT_YES);
				me.aap.fermata.ui.view.YoldaStyle.rememberCarTheme(ctx);
			}
			appliedTheme = me.aap.fermata.ui.view.YoldaStyle.index(ctx);
			appliedCardColors = me.aap.fermata.ui.view.YoldaCardColors.mode(ctx);
			appliedGlass = me.aap.fermata.ui.view.YoldaGlass.look(ctx);
			themeTickOn = true;
			App.get().getHandler().postDelayed(autoThemeTick, 5_000);
		}
		if (me.aap.fermata.ui.view.YoldaStyle.DECK) {
			addDeckBackButton(host, b);
			addSpeedRail(host);
			yoldaFloatingBar();
			// Tam ekran videoda ve Şimdi çalıyor açıkken gizli
			me.aap.fermata.ui.view.YoldaKit.onGlobalLayout(host, this::updateDeckButtons);
			return;
		}
		// Video tam ekrandayken alt menü gizlenir; düğme de onunla birlikte gizlensin
		me.aap.fermata.ui.view.YoldaKit.onGlobalLayout(navBar, () ->
				b.setVisibility(navBar.getVisibility() == View.VISIBLE ? View.VISIBLE : View.GONE));
	}

	/** V2: sesli düğmenin üstünde, kartın içindeyken desteye dönüş düğmesi. */
	@Nullable
	private View deckBack;
	@Nullable
	private me.aap.fermata.ui.view.YoldaSpeedRail speedRail;
	private boolean radarAttached;
	/** Yavaş kare ölçerini pencereden söker (pencere yeniden kurulumda korunduğu için şart). */
	@Nullable
	private Runnable jankOff;

	private void placeSpeedRail(boolean video) {
		me.aap.fermata.ui.view.YoldaSpeedRail r = speedRail;
		if ((r == null) || !(r.getLayoutParams() instanceof ConstraintLayout.LayoutParams lp)) return;
		Context ctx = r.getContext();
		if (video) {
			lp.startToStart = ConstraintLayout.LayoutParams.PARENT_ID;
			lp.endToEnd = ConstraintLayout.LayoutParams.UNSET;
			lp.bottomToTop = ConstraintLayout.LayoutParams.UNSET;
			lp.leftMargin = toIntPx(ctx, 20);
			// video düğmelerinin (Geri, Yol, kalite) altında: hız yazısı Geri düğmesinin üstüne biniyordu
			lp.topMargin = me.aap.fermata.ui.view.YoldaStyle.cutoutTop(ctx) + toIntPx(ctx, 74);
			lp.verticalBias = 0f;
		} else {
			View anchor = (deckPark != null) ? deckPark : (deckPrev != null) ? deckPrev : voiceButton;
			lp.startToStart = anchor.getId();
			lp.endToEnd = anchor.getId();
			lp.bottomToTop = anchor.getId();
			lp.bottomMargin = toIntPx(ctx, 4);
			lp.leftMargin = 0;
			lp.topMargin = toIntPx(ctx, 8);
			lp.verticalBias = 1f;
		}
		r.setLayoutParams(lp);
	}

	@Nullable
	private android.widget.TextView speakStop;

	/** Uzun sesli okuma sürerken altta ortada büyük "⏹ Okumayı durdur" düğmesi (araçta da). */
	private void showSpeakStop(ConstraintLayout host, boolean on) {
		if (!on) {
			if (speakStop != null) host.removeView(speakStop);
			speakStop = null;
			return;
		}
		if (speakStop != null) return;
		Context ctx = host.getContext();
		float d = ctx.getResources().getDisplayMetrics().density;
		android.widget.TextView b = new android.widget.TextView(ctx);
		b.setText("⏹  Okumayı durdur");
		b.setTextSize(isCarActivity() ? 18 : 16);
		b.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
		b.setTextColor(me.aap.fermata.ui.view.YoldaGlass.primaryInk(ctx, 0xFF111827));
		b.setGravity(Gravity.CENTER);
		b.setIncludeFontPadding(false);
		b.setPadding(Math.round(24 * d), 0, Math.round(24 * d), 0);
		android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable();
		g.setCornerRadius(999 * d);
		g.setColor(me.aap.fermata.ui.view.YoldaGlass.primary(ctx, 0xFFFFF4D6));
		me.aap.fermata.ui.view.YoldaGlass.paint(b, g);
		b.setElevation(40 * d);
		b.setClickable(true);
		b.setContentDescription("Okumayı durdur");
		b.setOnClickListener(v -> me.aap.fermata.ui.fragment.YoldaSpeak.stop());
		ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(-2, Math.round(56 * d));
		lp.startToStart = lp.endToEnd = lp.bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID;
		lp.bottomMargin = Math.round(96 * d);
		host.addView(b, lp);
		speakStop = b;
	}

	/** Sol kenar: hız sınırı, hız ve öndeki radar (geri / ana sayfa düğmelerinin üstünde). */
	private void addSpeedRail(ConstraintLayout host) {
		Context ctx = host.getContext();
		yoldaStep("radar", () -> me.aap.fermata.ui.fragment.YoldaRadar.attach(ctx));
		radarAttached = true;
		yoldaStep("TV yedek liste", () -> me.aap.fermata.ui.fragment.YoldaChannelAlt.warmUp(ctx)); // haftada bir yenilenir
		yoldaStep("veri sayacı", () -> me.aap.fermata.ui.fragment.YoldaData.start(ctx)); // mobil veri sayacı ve sınır uyarısı
		// Yavaş kare ölçer: takılan / donan ekran tanı günlüğüne (gerçek telefonda akıcılık sorununu bulmak için)
		// araç ekranı (CarActivity) android Activity değil: önceki dönüşüm burada ClassCastException atıp araç ekranının
		// kurulumunu yarıda kesiyordu (sol sütun, kabuk gizleme, açılış bekçisi hiç çalışmıyordu)
		if (getAppActivity() instanceof android.app.Activity jankAct) jankOff = me.aap.fermata.ui.view.YoldaJank.attach(jankAct, () -> {
			int id = getActiveFragmentId();
			if (id == 0) return isCarActivity() ? "araç" : "telefon";
			try {
				return (isCarActivity() ? "araç/" : "") + ctx.getResources().getResourceEntryName(id);
			} catch (Exception ex) {
				return String.valueOf(id);
			}
		});
		yoldaStep("not hatırlatmaları", () -> me.aap.fermata.ui.fragment.YoldaNotes.restoreReminders(ctx));
		yoldaStep("bakım hatırlatması", () -> me.aap.fermata.ui.fragment.YoldaCarCare.remindIfDue(ctx)); // muayene / sigorta / kasko 7 gün kala // kapanmadan önce kurulan hatırlatmalar
		// Uzun sesli okumada (haberler) ekranın altında "Okumayı durdur" düğmesi
		me.aap.fermata.ui.fragment.YoldaSpeak.longListener = on -> showSpeakStop(host, on);
		me.aap.fermata.ui.view.YoldaSpeedRail r = new me.aap.fermata.ui.view.YoldaSpeedRail(ctx);
		r.setOnClickListener(v -> showFragment(R.id.yolda_radar_fragment));
		ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(ConstraintLayout.LayoutParams.WRAP_CONTENT,
				ConstraintLayout.LayoutParams.WRAP_CONTENT);
		View anchor = (deckPark != null) ? deckPark : (deckPrev != null) ? deckPrev : voiceButton;
		lp.startToStart = anchor.getId();
		lp.endToEnd = anchor.getId();
		lp.bottomToTop = anchor.getId();
		lp.bottomMargin = toIntPx(ctx, 4);
		lp.topToTop = ConstraintLayout.LayoutParams.PARENT_ID;
		lp.topMargin = toIntPx(ctx, 8);
		lp.verticalBias = 1f;
		host.addView(r, lp);
		speedRail = r;
		r.onChange = this::updateDock;
	}

	@Nullable
	public View getDeckBackButton() {
		if (yoldaPageBarOn && (yoldaPageBar != null)) return yoldaPageBar.getChildAt(0); // dar ekran iç sayfa: çubuktaki ‹ Geri
		return deckBack;
	}

	/**
	 * Telefonda oynatıcı çubuğu gövdeyi küçültmez: gövde ekranın altına kadar uzanır, çubuk alttaki sesli
	 * düğme ve arama satırının hemen üstünde yüzer (önceden çubuk açılınca arama kutusu yukarı kayıyor,
	 * kartlar ve ızgaralar küçülüyordu). Videoda çubuk en altta.
	 */
	private void yoldaFloatingBar() {
		View body = getBody();
		ControlPanelView cp = getControlPanel();
		if ((body == null) || (cp == null)) return;
		if (!(body.getLayoutParams() instanceof ConstraintLayout.LayoutParams bl)
				|| !(cp.getLayoutParams() instanceof ConstraintLayout.LayoutParams cl)) return;
		bl.bottomToTop = ConstraintLayout.LayoutParams.UNSET;
		bl.bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID;
		body.setLayoutParams(bl);
		cl.topToBottom = ConstraintLayout.LayoutParams.UNSET;
		cl.bottomToTop = ConstraintLayout.LayoutParams.UNSET;
		cl.bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID;
		cp.setLayoutParams(cl);
		cp.setElevation(toIntPx(getContext(), 20));
		yoldaFloatingBarMargin();
	}

	private int floatingBarMargin = -1;

	/** Çubuğun alttan uzaklığı: sesli düğme / arama satırının üstü; videoda en alt. */
	private void yoldaFloatingBarMargin() {
		ControlPanelView cp = getControlPanel();
		if ((cp == null) || !(cp.getLayoutParams() instanceof ConstraintLayout.LayoutParams cl)) return;
		Context ctx = getContext();
		boolean land = cp.yoldaLandscape();
		// Yatayda mikrofon en altta sabit (önceden çubuğa bağlıydı: çubuk açılınca kapsül yukarı itiliyordu)
		if ((voiceButton != null) && (voiceButton.getLayoutParams() instanceof ConstraintLayout.LayoutParams vl)) {
			boolean toParent = land;
			boolean isParent = vl.bottomToBottom == ConstraintLayout.LayoutParams.PARENT_ID;
			if (toParent != isParent) {
				if (toParent) {
					vl.bottomToTop = ConstraintLayout.LayoutParams.UNSET;
					vl.bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID;
				} else {
					vl.bottomToBottom = ConstraintLayout.LayoutParams.UNSET;
					vl.bottomToTop = R.id.control_panel;
				}
				voiceButton.setLayoutParams(vl);
			}
		}
		int m = videoMode ? toIntPx(ctx, 6) : toIntPx(ctx,
				me.aap.fermata.ui.view.YoldaStyle.VOICE_DP + me.aap.fermata.ui.view.YoldaStyle.VOICE_BOTTOM_DP + 10);
		// solda sesli / ana sayfa / geri düğmeleri sütunu: çubuk onun sağından başlar (üstlerine binmez)
		int left = videoMode ? 0 : toIntPx(ctx, me.aap.fermata.ui.view.YoldaStyle.searchLeft(ctx) - 12);
		int maxW = 0, right = toIntPx(ctx, 16);
		// Dikey telefon: altta düğme yoksa çubuk ekranın dibinde ve kartlarla aynı hizada. Önceden kaldırılmış mikrofonun
		// yeri boş bırakılıyordu, çubuk listenin ortasında duruyordu (telefon görüntüsü 27 Ara)
		// (dikeyde v5 hep kapalı, düzen sayfa çubuklu: koşul yalnız v5'e bakınca telefonda hiç çalışmıyordu)
		if ((me.aap.fermata.ui.view.YoldaStyle.v5(getContext()) || yoldaPaged) && !land && !videoMode && (cp.getParent() instanceof View host)) {
			boolean mic = (voiceButton != null) && (voiceButton.getVisibility() == View.VISIBLE) && (voiceButton.getHeight() > 0)
					&& (voiceButton.getTop() > host.getHeight() / 2);
			int input = bottomInputTop(host);
			if (input > 0) m = host.getHeight() - host.getPaddingBottom() - input + toIntPx(ctx, 8);
			else if (!mic && (getActiveFragmentId() != R.id.yolda_nav_fragment)) // navigasyonda altta yer düğmeleri / varış var
				m = Math.max(0, toIntPx(ctx, 12) - cp.getPaddingBottom());
			left = Math.max(0, toIntPx(ctx, 18) - cp.getPaddingLeft());
			right = Math.max(0, toIntPx(ctx, 18) - cp.getPaddingRight());
		}
		roomForBar(!land && !videoMode && (cp.getVisibility() == View.VISIBLE) ? m + cp.getHeight() + toIntPx(ctx, 8) : 0);
		me.aap.fermata.ui.view.YoldaMiniOrb o = orb;
		if (land && !videoMode && (o != null) && (o.getVisibility() == View.VISIBLE) && (o.getHeight() > 0)
				&& (cp.getParent() instanceof View host)) {
			// Yatay: çubuk kapsülün hemen sağında, altta. Altta arama / yazı kutusu olan ekranda kutunun hemen
			// üstünde (üstüne binmesin), yoksa en altta mikrofonun hizasında (havada kalmasın).
			int barH = (cp.getHeight() > 0) ? cp.getHeight()
					: toIntPx(ctx, me.aap.fermata.ui.view.YoldaPlayerBar.heightDp(ctx));
			int inputTop = bottomInputTop(host);
			int hostBottom = host.getHeight() - host.getPaddingBottom();
			if (inputTop > 0) {
				m = hostBottom - inputTop + toIntPx(ctx, 8);
			} else {
				View vb = voiceButton;
				int center = (vb != null) && (vb.getHeight() > 0) ? (vb.getTop() + vb.getHeight() / 2)
						: (hostBottom - toIntPx(ctx, me.aap.fermata.ui.view.YoldaStyle.VOICE_BOTTOM_DP
						+ me.aap.fermata.ui.view.YoldaStyle.VOICE_DP / 2));
				m = Math.max(toIntPx(ctx, 6), hostBottom - (center + barH / 2));
			}
			left = o.getRight() - host.getPaddingLeft() + toIntPx(ctx, 16);
			maxW = toIntPx(ctx, 760);
		}
		if ((m == floatingBarMargin) && (cl.leftMargin == left) && (cl.rightMargin == right) && (cl.matchConstraintMaxWidth == maxW)) return;
		floatingBarMargin = m;
		cl.bottomMargin = m;
		cl.leftMargin = left;
		cl.rightMargin = right;
		cl.matchConstraintMaxWidth = maxW;
		cl.horizontalBias = 0f;
		cp.setLayoutParams(cl);
	}

	/** Çubuğun altında kalmasın diye alt boşluğu büyütülen liste: {kendi boşluğu, verilen boşluk}. */
	private final java.util.WeakHashMap<View, int[]> barRoom = new java.util.WeakHashMap<>();

	/** Dikeyde çubuk sayfanın üstünde yüzer: sayfanın son satırı çubuğun üstüne kadar kaydırılabilsin. 0: gerek yok. */
	private void roomForBar(int px) {
		if ((px == 0) && barRoom.isEmpty()) return;
		if (!me.aap.fermata.ui.view.YoldaStyle.v5(getContext()) && !yoldaPaged) px = 0;
		ActivityFragment f = getActiveFragment();
		View list = ((px > 0) && (f != null)) ? pageList(f.getView()) : null;
		for (java.util.Map.Entry<View, int[]> e : new java.util.ArrayList<>(barRoom.entrySet())) {
			View v = e.getKey();
			if ((v == null) || (v == list)) continue;
			if (v.getPaddingBottom() == e.getValue()[1]) v.setPadding(v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingRight(), e.getValue()[0]);
			barRoom.remove(v);
		}
		if (list == null) return;
		int[] r = barRoom.get(list);
		int own = ((r != null) && (list.getPaddingBottom() == r[1])) ? r[0] : list.getPaddingBottom();
		int want = Math.max(own, px);
		if ((r != null) && (r[0] == own) && (r[1] == want) && (list.getPaddingBottom() == want)) return;
		barRoom.put(list, new int[]{own, want});
		if (list instanceof android.view.ViewGroup g) g.setClipToPadding(false);
		list.setPadding(list.getPaddingLeft(), list.getPaddingTop(), list.getPaddingRight(), want);
	}

	/** Sayfanın ekranın dibine inen ana listesi (yoksa null). */
	@Nullable
	private View pageList(@Nullable View root) {
		View host = findViewById(R.id.main_activity);
		if ((root == null) || (host == null)) return null;
		int[] xy = new int[2];
		host.getLocationInWindow(xy);
		int floor = xy[1] + host.getHeight() - host.getPaddingBottom() - toIntPx(getContext(), 60);
		java.util.ArrayDeque<View> q = new java.util.ArrayDeque<>();
		q.add(root);
		while (!q.isEmpty()) {
			View v = q.poll();
			if ((v.getVisibility() != View.VISIBLE) || (v.getHeight() == 0)) continue;
			if ((v instanceof android.widget.ScrollView) || (v instanceof androidx.core.widget.NestedScrollView)
					|| (v instanceof androidx.recyclerview.widget.RecyclerView) || (v instanceof android.widget.ListView)) {
				v.getLocationInWindow(xy);
				if ((v.getWidth() > host.getWidth() / 2) && (xy[1] + v.getHeight() >= floor)) return v;
				continue;
			}
			if ((v instanceof android.view.ViewGroup g) && !(v instanceof android.webkit.WebView)) for (int i = 0; i < g.getChildCount(); i++) q.add(g.getChildAt(i));
		}
		return null;
	}

	@Nullable
	private me.aap.fermata.ui.view.YoldaDock dock;
	@Nullable
	private me.aap.fermata.ui.view.YoldaMiniOrb orb;

	/** Kapsüldeki küçük oynatıcı: yatayda çubuk kapsüldeyken ve çalan bir şey varken görünür. */
	private void updateOrb() {
		me.aap.fermata.ui.view.YoldaMiniOrb o = orb;
		ControlPanelView cp = getControlPanel();
		if ((o == null) || (cp == null)) return;
		me.aap.fermata.ui.view.YoldaPlayerBar b0 = cp.getYoldaBar();
		if ((b0 != null) && (b0.onUpdate == null)) b0.onUpdate = () -> { // kapak / durum değişince
			updateOrb();
			pauseIcon();
		};
		boolean np = me.aap.fermata.ui.view.YoldaNowPlaying.isShown(this);
		boolean show = !yoldaPip && !videoMode && !np && !voiceOrbHidden && cp.yoldaLandscape() && cp.yoldaHasMedia()
				&& (voiceButton != null) && (voiceButton.getVisibility() == View.VISIBLE); // mikrofona bağlı: o yoksa kenarda yarım kalıyordu
		int vis = show ? View.VISIBLE : View.GONE;
		if (o.getVisibility() != vis) o.setVisibility(vis);
		o.setExpanded(!cp.yoldaDockedNow());
		if (show) {
			me.aap.fermata.ui.view.YoldaPlayerBar bar = cp.getYoldaBar();
			o.set((bar != null) ? bar.coverDrawable() : null, getMediaSessionCallback().isPlaying());
		}
	}

	/**
	 * Açık sayfanın altta duran arama / yazı kutusunun üst kenarı (kök görünümde); yoksa -1. Kutu, çevresindeki
	 * kapsülüyle (en çok 100 dp yüksekliğindeki ebeveyn) birlikte ölçülür.
	 */
	private int bottomInputTop(View host) {
		ActivityFragment f = getActiveFragment();
		View fv = (f != null) ? f.getView() : null;
		if (fv == null) return -1;
		int[] h = new int[2];
		host.getLocationInWindow(h);
		int hostBottom = h[1] + host.getHeight() - host.getPaddingBottom();
		int limit = toIntPx(getContext(), 140);
		int[] best = {-1};
		java.util.ArrayDeque<View> q = new java.util.ArrayDeque<>();
		q.add(fv);
		while (!q.isEmpty()) {
			View v = q.poll();
			if ((v.getVisibility() != View.VISIBLE) || (v.getHeight() == 0)) continue;
			if (v instanceof EditText) {
				View box = v;
				while ((box.getParent() instanceof View pv) && (pv != fv) && (pv.getHeight() <= toIntPx(getContext(), 100))) box = pv;
				int[] xy = new int[2];
				box.getLocationInWindow(xy);
				int bottom = xy[1] + box.getHeight();
				if ((bottom >= hostBottom - limit) && (bottom <= hostBottom + toIntPx(getContext(), 8))) {
					int top = xy[1] - h[1];
					if ((best[0] < 0) || (top < best[0])) best[0] = top;
				}
				continue;
			}
			if (v instanceof android.view.ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) q.add(g.getChildAt(i));
		}
		return best[0];
	}

	/**
	 * Küçük oynatıcıya dokunuş: kapalıysa çubuk yuvarlağın sağında açılır (yuvarlaktan dışarı uzanır gibi);
	 * açıksa çalanın ekranına gider (Şimdi çalıyor / YouTube) ve çubuk yuvarlağın içine geri kayar.
	 * Kapsül yerinden oynamaz; basılı tutunca kapanır.
	 */
	private void toggleDockedPlayer() {
		ControlPanelView cp = getControlPanel();
		if (cp == null) return;
		if (ControlPanelView.yoldaDocked) {
			ControlPanelView.yoldaDocked = false;
			yoldaDockChanged();
			cp.setPivotX(0);
			cp.setPivotY(cp.getHeight() / 2f);
			cp.setScaleX(0.25f);
			cp.setAlpha(0f);
			cp.animate().scaleX(1f).alpha(1f).setDuration(200)
					.setInterpolator(new android.view.animation.DecelerateInterpolator()).start();
		} else {
			cp.setPivotX(0);
			cp.setPivotY(cp.getHeight() / 2f);
			cp.animate().scaleX(0.25f).alpha(0f).setDuration(160)
					.setInterpolator(new android.view.animation.AccelerateInterpolator()).withEndAction(() -> {
						ControlPanelView.yoldaDocked = true;
						yoldaDockChanged();
						cp.setScaleX(1f);
						cp.setAlpha(1f);
					}).start();
			// çalanın ekranına git (uygulama gibi)
			if (!me.aap.fermata.ui.view.YoldaNowPlaying.close(this)) me.aap.fermata.ui.view.YoldaNowPlaying.open(this);
		}
	}

	/** Oynatıcı kapsüle indi / açıldı. */
	public void yoldaDockChanged() {
		ControlPanelView cp = getControlPanel();
		if (cp != null) cp.yoldaRefreshVisibility();
		updateOrb();
		updateDeckButtons();
	}

	/** Testler için. */
	@Nullable
	public me.aap.fermata.ui.view.YoldaMiniOrb getYoldaOrb() {
		return orb;
	}

	/**
	 * Sol alttaki yüzen düğmeler tek bir cam kapsülde: uyarı göstergesi, geri, ana sayfa, sesli komut.
	 * Görünenlerin çevresi sarılır; yalnız sesli komut görünürken (ana sayfa) kapsül çizilmez.
	 */
	private void updateDock() {
		me.aap.fermata.ui.view.YoldaDock dk = dock;
		if (dk == null) return;
		if (yoldaPip) {
			dk.setTarget(null, 0);
			return;
		}
		android.graphics.RectF u = null;
		int n = 0;
		boolean railOn = false;
		for (View v : new View[]{speedRail, orb, deckPark, deckPrev, deckBack, voiceButton}) {
			if ((v == null) || (v.getVisibility() != View.VISIBLE) || (v.getWidth() == 0)) continue;
			// Kapsülün kendi koordinatında: kök görünümün kenar boşluğu (yatayda kamera çentiği) çıkarılır;
			// önceden çentikli telefonda cam düğmelerden çentik kadar sağa kayıyordu
			android.graphics.RectF r = new android.graphics.RectF(v.getLeft() - dk.getLeft(), v.getTop() - dk.getTop(),
					v.getRight() - dk.getLeft(), v.getBottom() - dk.getTop());
			if (u == null) u = r;
			else u.union(r);
			n++;
			if (v == speedRail) railOn = true;
		}
		if ((u == null) || ((n == 1) && !railOn)) {
			dk.setTarget(null, 0);
			return;
		}
		float pad = toIntPx(dk.getContext(), 6);
		float w = u.width() + 2 * pad;
		dk.setTarget(new android.graphics.RectF(u.centerX() - w / 2, u.top - pad, u.centerX() + w / 2, u.bottom + pad),
				railOn ? speedRail.alertColor() : 0);
	}

	/** Testler için: kapsül çiziliyor mu, sınırları ve kenar rengi. */
	@Nullable
	public me.aap.fermata.ui.view.YoldaDock getYoldaDock() {
		return dock;
	}

	private void addDeckBackButton(ConstraintLayout host, View voice) {
		Context ctx = host.getContext();
		me.aap.fermata.ui.view.YoldaDock dk = new me.aap.fermata.ui.view.YoldaDock(ctx);
		dk.setElevation(toIntPx(ctx, 11)); // düğmelerin (12) altında, içeriğin üstünde
		ConstraintLayout.LayoutParams dlp0 = new ConstraintLayout.LayoutParams(0, 0);
		dlp0.startToStart = dlp0.endToEnd = dlp0.topToTop = dlp0.bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID;
		host.addView(dk, dlp0);
		dock = dk;
		// Küçük oynatıcı (yatayda çubuk buraya iner): mikrofonun hemen üstünde, başparmağın uzandığı alt köşe
		me.aap.fermata.ui.view.YoldaMiniOrb ob = new me.aap.fermata.ui.view.YoldaMiniOrb(ctx);
		ob.setId(View.generateViewId());
		ob.setVisibility(View.GONE);
		ob.setOnClickListener(x -> toggleDockedPlayer());
		ob.setOnLongClickListener(x -> {
			ControlPanelView cp = getControlPanel();
			if (cp != null) cp.closePlayer();
			updateOrb();
			return true;
		});
		int os = toIntPx(ctx, 56);
		ConstraintLayout.LayoutParams olp = new ConstraintLayout.LayoutParams(os, os);
		olp.startToStart = voice.getId();
		olp.endToEnd = voice.getId();
		olp.bottomToTop = voice.getId();
		olp.bottomMargin = toIntPx(ctx, 6);
		host.addView(ob, olp);
		orb = ob;
		AppCompatImageView v = new AppCompatImageView(ctx);
		v.setImageResource(R.drawable.yi_home_fill);
		v.setImageTintList(ColorStateList.valueOf(0xFFFFFFFF));
		int p = toIntPx(ctx, 14);
		v.setPadding(p, p, p, p);
		v.setBackground(dockRipple(ctx)); // cam: ortak kapsül
		v.setContentDescription("Ana sayfa");
		v.setClickable(true);
		v.setFocusable(true);
		v.setElevation(toIntPx(ctx, 12));
		v.setOnClickListener(x -> {
			x.animate().scaleX(0.9f).scaleY(0.9f).setDuration(80)
					.withEndAction(() -> x.animate().scaleX(1f).scaleY(1f).setDuration(140).start()).start();
			me.aap.fermata.ui.view.YoldaNowPlaying.hide(this);
			showFragment(R.id.home_fragment); // Ana sayfa: her zaman kartlara
			// ana kart seçildiyse ona kay
			App.get().getHandler().postDelayed(() -> {
				if (getActiveFragment() instanceof me.aap.fermata.ui.fragment.YoldaDeckFragment d) d.goHomeCard();
			}, 120);
		});
		int s = toIntPx(ctx, 52);
		ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(s, s);
		// sesli düğmenin (ve varsa küçük oynatıcının) hemen üstünde, ortalı
		lp.startToStart = voice.getId();
		lp.endToEnd = voice.getId();
		lp.bottomToTop = orb.getId();
		lp.bottomMargin = toIntPx(ctx, 6);
		host.addView(v, lp);
		deckBack = v;
		if (v.getId() == View.NO_ID) v.setId(View.generateViewId());
		// Geri: ana sayfa düğmesinin hemen üstünde (bir önceki ekrana / sayfaya)
		AppCompatImageView bk = new AppCompatImageView(ctx);
		bk.setImageResource(R.drawable.yi_left);
		bk.setImageTintList(ColorStateList.valueOf(0xFFFFFFFF));
		bk.setPadding(p, p, p, p);
		bk.setBackground(dockRipple(ctx));
		bk.setContentDescription("Geri");
		bk.setClickable(true);
		bk.setFocusable(true);
		bk.setElevation(toIntPx(ctx, 12));
		bk.setOnClickListener(x -> {
			x.animate().scaleX(0.9f).scaleY(0.9f).setDuration(80)
					.withEndAction(() -> x.animate().scaleX(1f).scaleY(1f).setDuration(140).start()).start();
			yoldaBack();
		});
		ConstraintLayout.LayoutParams blp = new ConstraintLayout.LayoutParams(s, s);
		blp.startToStart = v.getId();
		blp.endToEnd = v.getId();
		blp.bottomToTop = v.getId();
		blp.bottomMargin = toIntPx(ctx, 2);
		bk.setId(View.generateViewId());
		host.addView(bk, blp);
		deckPrev = bk;
		// 🅿 Aracım: kayıtlı park yeri varsa kapsülün en üstünde; dokun → yol tarifi, basılı tut → sil
		AppCompatImageView pkb = new AppCompatImageView(ctx);
		pkb.setImageResource(R.drawable.yi_parking);
		pkb.setImageTintList(ColorStateList.valueOf(0xFFFFFFFF));
		pkb.setPadding(p, p, p, p);
		pkb.setBackground(dockRipple(ctx));
		pkb.setContentDescription("Aracım");
		pkb.setClickable(true);
		pkb.setFocusable(true);
		pkb.setElevation(toIntPx(ctx, 12));
		pkb.setVisibility(View.GONE);
		pkb.setOnClickListener(x -> {
			x.animate().scaleX(0.9f).scaleY(0.9f).setDuration(80)
					.withEndAction(() -> x.animate().scaleX(1f).scaleY(1f).setDuration(140).start()).start();
			me.aap.fermata.ui.fragment.YoldaRadar.walkToPark(ctx);
		});
		pkb.setOnLongClickListener(x -> {
			double[] pk = me.aap.fermata.ui.fragment.YoldaRadar.park(ctx);
			if (pk != null) {
				me.aap.fermata.ui.fragment.YoldaRadar.deletePark(ctx, (long) pk[2]);
				me.aap.fermata.ui.view.YoldaStyle.toast(ctx, "Park yeri silindi");
			}
			updateDeckButtons();
			return true;
		});
		ConstraintLayout.LayoutParams plp = new ConstraintLayout.LayoutParams(s, s);
		plp.startToStart = bk.getId();
		plp.endToEnd = bk.getId();
		plp.bottomToTop = bk.getId();
		plp.bottomMargin = toIntPx(ctx, 2);
		pkb.setId(View.generateViewId()); // hız / radar göstergesi bunun üstüne bağlanır
		host.addView(pkb, plp);
		deckPark = pkb;
		me.aap.fermata.ui.fragment.YoldaRadar.addListener(parkListener);
		if (isCarActivity() || (MediaSessionCallback.yoldaIdleNav == null))
			MediaSessionCallback.yoldaIdleNav = idleNavFn; // araç ekranı varsa o gezinir
		updateDeckButtons();
	}

	/** Kapsüldeki düğmenin arka planı: yalnız basınca hafif dalga (camı kapsül çizer). */
	private static android.graphics.drawable.Drawable dockRipple(Context ctx) {
		android.graphics.drawable.GradientDrawable mask = new android.graphics.drawable.GradientDrawable();
		mask.setShape(android.graphics.drawable.GradientDrawable.OVAL);
		mask.setColor(0xFFFFFFFF);
		return new android.graphics.drawable.RippleDrawable(ColorStateList.valueOf(0x40FFFFFF), null, mask);
	}

	private final java.util.ArrayDeque<Integer> yoldaHistory = new java.util.ArrayDeque<>();
	private boolean yoldaGoingBack;

	/**
	 * Geri düğmesi: önce açık sayfa kendi içinde geri gider (açık pencere, alt liste); yoksa bir önceki ekran,
	 * geçmiş boşsa ana sayfa.
	 */
	public void yoldaBack() {
		if (me.aap.fermata.ui.view.YoldaNowPlaying.close(this) || yoldaLeaveSite()) return;
		ActivityFragment af = getActiveFragment();
		int cur0 = getActiveFragmentId();
		long now = android.os.SystemClock.elapsedRealtime();
		// aynı sayfada art arda 3. Geri (4 sn içinde): sayfa kendini yönlendiriyor olabilir (web), önceki ekrana çık
		yoldaBackRun = ((cur0 == yoldaBackId) && (now - yoldaBackAt < 4000)) ? (yoldaBackRun + 1) : 1;
		yoldaBackId = cur0;
		yoldaBackAt = now;
		boolean force = (yoldaBackRun >= 3) && (cur0 != R.id.home_fragment) // ana sayfada kart içi kapanır, çıkılmaz
				&& !((af instanceof me.aap.fermata.ui.fragment.NavFragment nf) && nf.nested()) // adımlar → yol → harita: her Geri bir basamak
				&& (cur0 != R.id.yolda_menu_fragment); // Ayarlar'da iç içe bölümler var: art arda Geri bölüm bölüm döner
		try {
			if (!force && (af != null) && af.onBackPressed()) return;
		} catch (Throwable ignore) {
		}
		if (force) me.aap.fermata.ui.fragment.YoldaLog.add("Geri: sayfa geri gidemedi, önceki ekrana dönüldü");
		yoldaBackRun = 0;
		int cur = getActiveFragmentId();
		Integer to = null;
		while (!yoldaHistory.isEmpty()) {
			int id = yoldaHistory.pop();
			if ((id == R.id.youtube_fragment) && me.aap.fermata.ui.view.YoldaNowPlaying.isMusic(getMediaSessionCallback())) continue; // şarkının sitesi
			if (id != cur) {
				to = id;
				break;
			}
		}
		yoldaGoingBack = true;
		try {
			showFragment((to != null) ? to : R.id.home_fragment);
		} finally {
			yoldaGoingBack = false;
		}
	}

	private int yoldaBackId, yoldaBackRun;
	private long yoldaBackAt;

	/** V2: ana sayfa düğmesinin üstünde geri düğmesi. */
	@Nullable
	private View deckPrev;
	/** Kapsüldeki 🅿 (kayıtlı park yeri varken). */
	@Nullable
	private View deckPark;
	private final Runnable parkListener = this::updateDeckButtons;

	/** Küçük pencere (resim içinde resim): yalnız video; düğmeler, çubuk, kanal şeridi gizli. */
	private boolean yoldaPip;

	public boolean isYoldaPip() {
		return yoldaPip;
	}

	public void yoldaPipChanged(boolean pip) {
		yoldaPip = pip;
		me.aap.fermata.ui.fragment.YoldaLog.add("Küçük pencere: " + (pip ? "açıldı" : "kapandı"));
		ControlPanelView cp = getControlPanel();
		if (pip) {
			if (cp != null) cp.setVisibility(GONE);
			if (voiceButton != null) voiceButton.setVisibility(GONE);
			if (deckBack != null) deckBack.setVisibility(GONE);
			if (deckPrev != null) deckPrev.setVisibility(GONE);
			if (speedRail != null) speedRail.setAllowed(false);
			updateDock();
			showYoldaBack(false);
			me.aap.fermata.ui.view.VideoView vv = getBody().getVideoView();
			if (vv != null) me.aap.fermata.ui.view.YoldaChannelRail.of(vv).hide();
		} else {
			setBarsHidden(false);
			if ((cp != null) && (getMediaSessionCallback().isPlaying() || (getCurrentPlayable() != null)))
				cp.setVisibility(VISIBLE);
			if (videoMode) showYoldaBack(true);
			updateDeckButtons();
		}
	}

	/**
	 * Telefonda "videonun yanında harita": video küçük pencereye geçer, harita uygulaması (Google Haritalar /
	 * Waze) açılır; video haritanın üstünde oynamaya devam eder. Küçük pencere desteklenmezse yalnız harita açılır.
	 */
	private long pipMapsAt;

	private void pipWithMaps() {
		// Art arda basış / zaten küçük pencerede: yok say. Hızlı tekrarda pencere küçülüp büyürken odak
		// kayboluyor, uygulama "yanıt vermiyor" görünüyordu (dayanıklılık testi, 47. tohum, 25 Kasım)
		long now = android.os.SystemClock.elapsedRealtime();
		if (yoldaPip || (now - pipMapsAt < 3000)) return;
		pipMapsAt = now;
		Context ctx = getContext();
		java.util.List<String> recent = me.aap.fermata.ui.fragment.NavFragment.recent(ctx);
		boolean waze = ctx.getApplicationContext().getSharedPreferences(me.aap.fermata.ui.view.YoldaStyle.PREFS,
				Context.MODE_PRIVATE).getBoolean("nav_waze", false);
		android.content.pm.PackageManager pm = ctx.getPackageManager();
		Intent want = new Intent(Intent.ACTION_VIEW, recent.isEmpty() ? Uri.parse("geo:0,0?q=")
				: me.aap.fermata.ui.fragment.NavFragment.googleNav(ctx, recent.get(0)))
				.setPackage(waze ? "com.waze" : "com.google.android.apps.maps").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
		Intent any = new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
		// Önce harita uygulaması var mı: yoksa küçük pencereye hiç geçilmez (geçip mağazaya düşünce pencere odak
		// alamıyor, uygulama "yanıt vermiyor" görünüyordu — dayanıklılık testi, 19 Kasım)
		Intent i = (want.resolveActivity(pm) != null) ? want : (any.resolveActivity(pm) != null) ? any : null;
		if (i == null) {
			me.aap.fermata.ui.fragment.YoldaLog.add("Video + harita: harita uygulaması yok");
			me.aap.fermata.ui.view.YoldaStyle.toast(ctx, "Harita uygulaması yok; video tam ekranda kalıyor");
			return;
		}
		boolean pip = false;
		try {
			// Otomatik dayanıklılık testinde (monkey) küçük pencereye geçilmez: küçük pencerede odaklı pencere
			// yokken test dokunuş göndermeyi sürdürüyor, sistem bunu "yanıt vermiyor" sayıyordu
			if ((android.os.Build.VERSION.SDK_INT >= 26) && !android.app.ActivityManager.isUserAMonkey()) {
				android.app.PictureInPictureParams p = new android.app.PictureInPictureParams.Builder()
						.setAspectRatio(new android.util.Rational(16, 9)).build();
				pip = ((android.app.Activity) getAppActivity()).enterPictureInPictureMode(p);
			}
		} catch (Throwable ex) {
			me.aap.fermata.ui.fragment.YoldaLog.add("Küçük pencere açılamadı: " + ex);
		}
		App.get().getHandler().postDelayed(() -> {
			try {
				ctx.getApplicationContext().startActivity(i);
			} catch (Exception ex) {
				me.aap.utils.ui.UiUtils.showAlert(ctx, "Harita uygulaması açılamadı");
			}
		}, pip ? 350 : 0);
		me.aap.fermata.ui.fragment.YoldaLog.add("Video + harita: " + (pip ? "küçük pencere ve " : "") + "harita uygulaması");
	}

	/** Ayar değişince kabuğu yeniden yerleştir (Ayarlar → Sol düğmelerin yeri). */
	public void updateYoldaShell() {
		updateDeckButtons();
	}

	private void updateDeckButtons() {
		me.aap.fermata.ui.view.YoldaQualityPill.update(this); // YouTube ekranı açılınca / kapanınca da
		if (!me.aap.fermata.ui.view.YoldaStyle.DECK) return;
		if (yoldaPip) return;
		applyShellOffset();
		applyShellRow();
		yoldaToolbarMargin();
		yoldaFloatingBarMargin();
		boolean np = me.aap.fermata.ui.view.YoldaNowPlaying.isShown(this);
		if ((navBar != null) && (navBar.getVisibility() != View.GONE)) navBar.setVisibility(View.GONE);
		boolean full = videoMode || barsHidden;
		updateSplitButton();
		me.aap.fermata.ui.view.YoldaGlow glow = me.aap.fermata.ui.view.YoldaGlow.of(findViewById(R.id.main_activity));
		if (glow != null) glow.setPaused(full); // tam ekran görüntünün arkasında dalga çizilmesin
		int vv = (full || np || voiceOrbHidden) ? View.GONE : View.VISIBLE;
		if ((voiceButton != null) && (voiceButton.getVisibility() != vv)) voiceButton.setVisibility(vv);
		int bv = (full || np || (getActiveFragmentId() == R.id.home_fragment)) ? View.GONE : View.VISIBLE;
		int hv = bv;
		if (!full && !np && (getActiveFragment() instanceof me.aap.fermata.ui.fragment.YoldaDeckFragment d)
				&& d.awayFromHomeCard()) hv = View.VISIBLE; // destede ana karttan uzaktayken ⌂ ile dön
		if ((deckBack != null) && (deckBack.getVisibility() != hv)) deckBack.setVisibility(hv);
		if ((deckPrev != null) && (deckPrev.getVisibility() != bv)) deckPrev.setVisibility(bv);
		if (deckPark != null) {
			// yatay Pano'da gizli: park altta "Otopark" düğmesinde, kutu kenarda yarım kalıp karta biniyordu
			// kabukta P yok (kullanıcı isteği): park yeri Park kartında, Pano'da "Otopark", telefonda "Aracım" kutusunda
			int pv = View.GONE;
			if (deckPark.getVisibility() != pv) deckPark.setVisibility(pv);
		}
		if (speedRail != null) {
			// Videoda da (tam ekran, YouTube): yalnız önemli anda, sol üstte (video düğmelerine binmesin)
			if (speedRail.isVideo() != full) placeSpeedRail(full);
			speedRail.setVideo(full);
			// kabuk yok: gösterge yalnız tam ekran videonun üstünde (radar yakın, aşım); başka yerde hız sütunda / üst satırda
			// sol sütun görünürken (araçta video çalışma alanında) hız ve radar zaten sütunda: üstte ikinci
			// gösterge saate ve havaya biniyordu
			boolean railShows = (yoldaRail != null) && yoldaRail.isShown();
			speedRail.setAllowed(full && !railShows);
			speedRail.setPinned(false); // Deste'de sabit hız üst satırda (kabukta kartın üstüne biniyordu)
		}
		updateOrb();
		updateDock();
	}

	/** Ayardaki kabuk uzaklığını uygula: mikrofon (ve üstündeki sütun), arama kutuları ve sayfaların sol boşluğu. */
	private void applyShellOffset() {
		int off = me.aap.fermata.ui.view.YoldaStyle.shellOffset(getContext());
		if ((voiceButton == null) || !(voiceButton.getLayoutParams() instanceof ConstraintLayout.LayoutParams vl)) return;
		int want = toIntPx(getContext(), 16 + off);
		if ((me.aap.fermata.ui.view.YoldaStyle.shellOffsetDp == off) && (vl.leftMargin == want)) return;
		me.aap.fermata.ui.view.YoldaStyle.shellOffsetDp = off;
		vl.leftMargin = want;
		voiceButton.setLayoutParams(vl);
		View tb = findViewById(R.id.tool_bar);
		if ((tb != null) && (tb.getLayoutParams() instanceof ConstraintLayout.LayoutParams tl)) {
			tl.leftMargin = toIntPx(getContext(), me.aap.fermata.ui.view.YoldaStyle.searchLeftDp(getContext()) + toolbarBarPad());
			tb.setLayoutParams(tl);
		}
		updateBodyTopPadding();
	}

	@Nullable
	private Boolean shellRow;

	/**
	 * Kabuk dikey telefonda yatay sıra (mikrofon · geri · ana sayfa · aracım), yatayda / araçta dikey sütun.
	 * Dikey telefonda sütun listelerin sol kenarına (simgelerin üstüne) biniyordu.
	 */
	private void applyShellRow() {
		View vb = voiceButton, home = deckBack, back = deckPrev, park = deckPark;
		if ((vb == null) || (home == null) || (back == null) || (park == null)) return;
		// Yatay sıra alttaki arama kutularıyla (YouTube, Kanallar, Müzik, Navigasyon) çakıştı: şimdilik her yerde sütun
		boolean row = false;
		if (Boolean.valueOf(row).equals(shellRow)) return;
		boolean first = (shellRow == null);
		shellRow = row;
		if (first && !row) return; // kurulumdaki sütun düzeni olduğu gibi kalsın
		Context ctx = getContext();
		View[] chain = {back, home, park}; // soldan sağa: mikrofon, geri, ana sayfa, aracım
		View prev = vb;
		for (View v : chain) {
			if (!(v.getLayoutParams() instanceof ConstraintLayout.LayoutParams lp)) return;
			lp.startToStart = lp.endToEnd = lp.bottomToTop = lp.startToEnd = lp.topToTop = lp.bottomToBottom
					= ConstraintLayout.LayoutParams.UNSET;
			if (row) {
				lp.startToEnd = prev.getId();
				lp.topToTop = vb.getId();
				lp.bottomToBottom = vb.getId();
				lp.leftMargin = toIntPx(ctx, 6);
				lp.bottomMargin = 0;
			} else { // eski sütun: mikrofonun (ya da küçük oynatıcının) üstünde, ortalı
				lp.leftMargin = 0;
				lp.startToStart = vb.getId();
				lp.endToEnd = vb.getId();
				lp.bottomMargin = toIntPx(ctx, (v == home) ? 6 : 2);
				lp.bottomToTop = (v == home) ? ((orb != null) ? orb.getId() : vb.getId()) : (v == back) ? home.getId() : back.getId();
			}
			v.setLayoutParams(lp);
			if (row) prev = v;
		}
		if (!row) return;
		// sırada geri ile ana sayfanın yeri: geri önce (mikrofonun hemen sağında), sonra ana sayfa, sonra aracım
		if (home.getLayoutParams() instanceof ConstraintLayout.LayoutParams hl) {
			hl.startToEnd = back.getId();
			home.setLayoutParams(hl);
		}
	}

	/** Temadan gelen düz renk zemini kaldırır (cam temada arkadaki ışıklı zemin görünsün). */
	private static void clearThemeBg(@Nullable View v) {
		if ((v != null) && (v.getBackground() instanceof android.graphics.drawable.ColorDrawable cd)) {
			int c = cd.getColor();
			if ((c >>> 24) != 0) me.aap.fermata.ui.fragment.YoldaLog.add(String.format(java.util.Locale.ROOT,
					"Zemin: %s temadan opak renk #%08X geliyordu, saydam yapıldı", v.getClass().getSimpleName(), c));
			v.setBackground(null);
		}
	}

	private static boolean yoldaSplashShown;

	/** Test: açılış ekranını yeniden göster (süreç başına bir kez çıkıyor). */
	public void splashForTest() {
		yoldaSplashShown = carIntroShown = false;
		if (getAppActivity().findViewById(R.id.main_activity) instanceof ConstraintLayout host) showYoldaSplash(host);
	}

	/** Yolda açılışı (telefonda ve araçta): Cam Y çizilir, üstünden ışık akar, "Yolda" yazısı ve dalgalar. */
	private void showYoldaSplash(ConstraintLayout host) {
		Context ctx = host.getContext();
		me.aap.fermata.ui.view.YoldaCarArt.warm(ctx);
		if (carHelloOn(ctx)) {
			carHello(freshStart, 0);
			return;
		}
		if (yoldaSplashShown) return;
		yoldaSplashShown = true;
		// Android 12+ telefonda sistem açılışı aynı Y'yi zaten gösterdi: yeniden çizilmez, oradan sürer
		boolean drawIn = isCarActivity() || (VERSION.SDK_INT < VERSION_CODES.S);
		me.aap.fermata.ui.view.YoldaSplash s = new me.aap.fermata.ui.view.YoldaSplash(ctx, drawIn); // logo, zemin ve yazı seçili temanın renginde
		s.setElevation(toIntPx(ctx, 50));
		host.addView(s, whole());
		s.play(() -> host.removeView(s));
	}

	private static ConstraintLayout.LayoutParams whole() {
		ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(0, 0);
		lp.startToStart = lp.endToEnd = lp.topToTop = lp.bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID;
		return lp;
	}

	private static boolean carIntroShown;
	private boolean freshStart = true;
	private long phonePausedAt;
	private static final long PHONE_AWAY = 5 * 60_000L;

	/** Arabam'ın karşılaması açık mı. Pil tasarrufu sistem animasyonlarını durdurur ama karşılamayı durdurmaz; kendi ayarı ve geliştirici ayarı durdurur. */
	private static boolean carHelloOn(Context ctx) {
		return me.aap.fermata.ui.view.YoldaCarArt.isOn(ctx, me.aap.fermata.ui.view.YoldaCarArt.OPEN) && !me.aap.fermata.ui.view.YoldaMotion.reduced()
				&& (android.provider.Settings.Global.getFloat(ctx.getContentResolver(), android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1) != 0);
	}

	/**
	 * Karşılama şimdi çıksın mı. Araçta her bağlantıda bir kez (giderken kopup bağlanınca çıkmaz); telefonda uygulama her
	 * açıldığında ve beş dakikadan uzun aradan sonra dönünce.
	 */
	@androidx.annotation.VisibleForTesting
	public static boolean carHelloDue(boolean car, boolean shown, boolean fresh, long away, int kmh) {
		if (car) return !shown && (fresh || (away > 15_000)) && (kmh < 20);
		return !shown || fresh || (away > PHONE_AWAY);
	}

	private void carHello(boolean fresh, long away) {
		if (!carHelloOn(getContext())) return;
		boolean car = isCarActivity();
		if (!carHelloDue(car, car ? carIntroShown : yoldaSplashShown, fresh, away, me.aap.fermata.ui.fragment.YoldaRadar.speed)) return;
		playCarHello();
	}

	/** Karşılamayı şimdi oynatır (açılışta; Ayarlar'da Arabam açılınca da örnek olarak). */
	public void playCarHello() {
		if (carHelloOn(getContext())) watchCarHello();
	}

	/** Ayarlar'daki "Karşılamayı izle": Açılışta kapalıyken de oynar. */
	public void watchCarHello() {
		if (!(getAppActivity().findViewById(R.id.main_activity) instanceof ConstraintLayout host)) return;
		for (int i = 0; i < host.getChildCount(); i++) if (host.getChildAt(i) instanceof me.aap.fermata.ui.view.YoldaCarIntro) return; // zaten oynuyor
		if (isCarActivity()) carIntroShown = true;
		else yoldaSplashShown = true;
		me.aap.fermata.ui.fragment.YoldaLog.add("Karşılama: " + (isCarActivity() ? "araç" : "telefon"));
		Context ctx = host.getContext();
		me.aap.fermata.ui.view.YoldaCarIntro c = new me.aap.fermata.ui.view.YoldaCarIntro(ctx);
		c.setElevation(toIntPx(ctx, 50));
		host.addView(c, whole());
		c.play(() -> host.removeView(c));
	}

	/** Test: ekrandan bu kadar önce çıkılmış say. */
	@androidx.annotation.VisibleForTesting
	public void awayForTest(long ms) {
		long at = android.os.SystemClock.elapsedRealtime() - ms;
		if (isCarActivity()) carPausedAt = at;
		else phonePausedAt = at;
	}

	/** Araçtan ayrılındı: sonraki bağlantıda araba yeniden karşılar. */
	public static void carLeft() {
		carIntroShown = false;
	}

	private void init() {
		FermataActivity a = getAppActivity();
		// Yolda tanı günlüğü: çökmeleri ve açılışları kaydet (araçta yeniden başlama nedenini bulmak için)
		me.aap.fermata.ui.fragment.YoldaLog.install(getContext());
		me.aap.fermata.ui.fragment.YoldaLog.add("Açılış: " + (isCarActivity() ? "ARAÇ" : "telefon")
				+ " · " + me.aap.fermata.BuildConfig.VERSION_NAME + " · simge " + me.aap.fermata.ui.view.YoldaIcon.state(getContext()));
		// araç tanısı kurulumun başında zamanlanır: kurulum yarıda kalsa da (hata) satır yazılsın
		if (isCarActivity()) App.get().getHandler().postDelayed(this::yoldaCarDiag, 3000);
		a.setContentView(getLayout());
		if (me.aap.fermata.ui.view.YoldaStyle.DECK) toolbarToBottom(a);
		// uygulamaya kaydedilir: yeni Android'de ekrana kaydedilen dinleyici, bellek bekçisinin boşaltma çağrısını almıyor
		App.get().registerComponentCallbacks(memCallbacks = new android.content.ComponentCallbacks2() {
			@Override
			public void onTrimMemory(int level) {
				if (level == android.content.ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN) {
					me.aap.fermata.ui.fragment.YoldaMemWatch.tidySoon();
				}
				if (level >= android.content.ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW) {
					me.aap.fermata.ui.fragment.YoldaLog.add("Bellek azaldı (düzey " + level + ", kullanılan "
							+ ((Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) >> 20) + " MB): gizli sayfalar boşaltılıyor");
					trimHiddenWebPages(level);
				}
			}

			@Override
			public void onConfigurationChanged(@NonNull Configuration c) {
				me.aap.fermata.ui.fragment.YoldaMemWatch.tidySoon(); // döndü: eski yerleşimin görselleri
			}

			@Override
			public void onLowMemory() {
				me.aap.fermata.ui.fragment.YoldaLog.add("Bellek çok azaldı (sistem uyarısı)");
				trimHiddenWebPages(80);
			}
		});
		// Oynatıcının ağ motorunu (Cronet) arka planda hazırla: ilk yayın açılırken ekran donmasın, daha hızlı açılsın
		me.aap.utils.app.App.get().getExecutor().submit(() -> {
			try {
				Class.forName("me.aap.fermata.engine.exoplayer.ExoPlayerEngine");
			} catch (Throwable ignore) {
			}
		});
		toolBar = a.findViewById(R.id.tool_bar);
		progressBar = a.findViewById(R.id.content_loading_progress);
		navBar = a.findViewById(R.id.nav_bar);
		body = a.findViewById(R.id.body_layout);
		controlPanel = a.findViewById(R.id.control_panel);
		floatingButton = a.findViewById(R.id.floating_button);
		floatingButton.setScale(getPrefs().getTextIconSizePref(this));
		controlPanel.bind(getMediaServiceBinder());
		// telefondan araç kumandası: araç ekranı bağlıyken telefonda kendiliğinden açılır
		yoldaStep("telefon kumandası", () -> me.aap.fermata.ui.fragment.YoldaRemote.attach(this));
		// araçtan inilince bekleyen şarkı: araç ekranı yeniden açılınca kaldığı yerden sürer
		yoldaStep("müzik sürdür", () -> me.aap.fermata.ui.fragment.YoldaMusicPlayer.screenReady(this));
		// Yolda Cam: tüm uygulamanın arkasında süzülen pastel ışıklar; çubuklar ve listeler yarı saydam
		if (me.aap.fermata.ui.view.YoldaStyle.glassActive) {
			View root = a.findViewById(R.id.main_activity);
			if (root != null) me.aap.fermata.ui.view.YoldaStyle.applyBackdrop(root);
			// Gövde ve sayfa kapsayıcısı temanın colorBackground'unu alır; cam temada saydam olmalı. Gerçek araçta tema
			// araç bağlamına kurulur ve bu renk koyu çözülebiliyor: sağ alan (Deste / Pano) simsiyah görünüyordu
			// (bekleme saati gövdeyi gizleyince zemin görünüyordu). Kodda açıkça saydam.
			clearThemeBg(body);
			if (body != null) clearThemeBg(body.findViewById(R.id.frame_layout));
			// Ekranlar arasında yumuşak geçiş
			me.aap.utils.ui.activity.ActivityDelegate.fragmentEnterAnim = R.anim.yolda_enter;
			me.aap.utils.ui.activity.ActivityDelegate.fragmentExitAnim = R.anim.yolda_exit;
			// Alt menü: havada duran oval cam kapsül
			if (navBar instanceof me.aap.fermata.ui.view.FermataNavBarView fnb) {
				fnb.applyYoldaPill();
				fnb.post(fnb::applyYoldaPill);
			}
			// Mini oynatıcı: kenarlardan içeride, yuvarlak cam
			if (controlPanel.getLayoutParams() instanceof android.view.ViewGroup.MarginLayoutParams cp) {
				float d = getContext().getResources().getDisplayMetrics().density;
				cp.width = 0;
				cp.leftMargin = cp.rightMargin = Math.round(16 * d);
				cp.bottomMargin = Math.round(10 * d);
				controlPanel.setLayoutParams(cp);
				controlPanel.setBackground(me.aap.fermata.ui.view.YoldaStyle.glass(getContext(),
						me.aap.fermata.ui.view.YoldaStyle.current(getContext()), 28));
				controlPanel.setClipToOutline(true);
			}
			// Menüler ve diyaloglar: koyu cam panel, 56dp satırlar, büyük düğmeler
			me.aap.utils.ui.menu.OverlayMenuView.styler = me.aap.fermata.ui.view.YoldaStyle::styleMenu;
			yoldaStep("oynatıcı biçimi", this::styleYoldaPlayer);
			if (root instanceof ConstraintLayout cl) {
				// her adım ayrı korunur: biri patlarsa (araçta) kalanlar yine kurulsun; sol sütun, kabuk gizleme ve
				// açılış bekçisi hiç çalışmıyordu (boş ekran + kabuk)
				yoldaStep("sesli düğme", () -> addVoiceButton(cl));
				yoldaStep("sol sütun", () -> installYoldaRail(cl));
				// sütunun içinden değil, ayrı adım: sütun kurulamazsa bunlar da kayboluyordu
				yoldaStep("arama ekranı", () -> me.aap.fermata.ui.view.YoldaCallScreen.start(this)); // çalışma alanında arama ekranı
				yoldaStep("yol şeridi", () -> me.aap.fermata.ui.view.YoldaNavStrip.install(this)); // Maps yol tarifi
				yoldaStep("yarım kalan yolculuk", () -> me.aap.fermata.ui.fragment.YoldaGuide.restore(getContext()));
				yoldaStep("bekleme saati", () -> me.aap.fermata.ui.view.YoldaIdleClock.install(this, cl)); // ayardan açılır
				yoldaStep("açılış ekranı", () -> showYoldaSplash(cl));
				yoldaStep("kabuk gizle", () -> hideShell(false)); // yüzen kabuk hiçbir yerde yok
			} else if (isCarActivity()) {
				me.aap.fermata.ui.fragment.YoldaLog.add("Kurulum: kök düzen yok ya da beklenen türde değil (" + root + ")");
			}
		}

		if ((VERSION.SDK_INT < VERSION_CODES.VANILLA_ICE_CREAM) && !a.isCarActivity()) {
			// Android 14 ve öncesi: Yolda tam ekran çalıştığı için klavye açılınca pencere küçülmüyor (tam ekranda
			// adjustResize işlemez); alttaki yazı kutuları klavyenin altında kalıyordu. Klavyenin kapladığı yeri
			// ölç, kökün altına o kadar boşluk bırak (pencere zaten küçüldüyse ölçülen 0 olur, çift boşluk olmaz).
			View rootV = a.findViewById(R.id.main_activity);
			if (rootV != null) {
				int basePad = rootV.getPaddingBottom();
				android.graphics.Rect vis = new android.graphics.Rect();
				int[] loc = new int[2];
				me.aap.fermata.ui.view.YoldaKit.onGlobalLayout(rootV, () -> {
					rootV.getWindowVisibleDisplayFrame(vis);
					rootV.getLocationOnScreen(loc);
					int rootBottom = loc[1] + rootV.getHeight();
					int covered = rootBottom - vis.bottom;
					// gezinme çubuğu kadar küçük farklar klavye değildir
					int pad = (covered > rootV.getRootView().getHeight() / 6) ? covered : basePad;
					if (rootV.getPaddingBottom() != pad)
						rootV.setPadding(rootV.getPaddingLeft(), rootV.getPaddingTop(), rootV.getPaddingRight(), pad);
				});
			}
		}

		if (a.isCarActivity()) {
			// Araç / yansıtma: sol ve sağdaki güvenli alan (aracın kenar çubuğu, yatay telefonda kamera çentiği)
			// kökte boşluk olur; önceden soldaki kabuk (geri, ev, mikrofon) kenardan taşıp yarım görünüyordu
			View rootV = a.findViewById(R.id.main_activity);
			if (rootV != null) ViewCompat.setOnApplyWindowInsetsListener(rootV, (v, insets) -> {
				var bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
				int low = a.yoldaWide() ? bars.bottom : v.getPaddingBottom(); // alt çubuk sayfanın üstünde yüzüyor
				if ((v.getPaddingLeft() != bars.left) || (v.getPaddingRight() != bars.right) || (v.getPaddingBottom() != low))
					v.setPadding(bars.left, v.getPaddingTop(), bars.right, low);
				if (!bars.equals(yoldaCarBars)) {
					yoldaCarBars = bars;
					me.aap.fermata.ui.fragment.YoldaLog.add("Araç ekranı" + (a.yoldaWide() ? " (tam ekran)" : "") + ": kenar payı sol " + bars.left + ", üst " + bars.top
							+ ", sağ " + bars.right + ", alt " + bars.bottom + " px");
				}
				return insets;
			});
		}

		if (VERSION.SDK_INT >= VERSION_CODES.VANILLA_ICE_CREAM && !a.isCarActivity()) {
			// Yolda: dinleyici kök görünümde; üst çubuk gizli (tam ekran sayfalar) olsa da boşluk uygulanır
			ViewCompat.setOnApplyWindowInsetsListener(a.findViewById(R.id.main_activity), (v, insets) -> {
				// Yolda: tam ekranda sistem çubukları gizli olsa da kamera çentiği yerinde durur;
				// geri düğmesi, başlıklar çentiğin altında kalmasın
				var bars = insets.getInsets(
						WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
				);
				me.aap.fermata.ui.view.YoldaStyle.cutoutTopPx =
						insets.getInsets(WindowInsetsCompat.Type.displayCutout()).top;
				// Klavye açıkken alt boşluk klavye kadar: alttaki arama / yazı kutuları klavyenin üstüne çıksın
				// (Android 15'ten beri ekran kenara kadar çiziliyor; önceden yazılan klavyenin altında kalıyordu)
				int imeBottom = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom;
				int bottomPad = Math.max(bars.bottom, imeBottom);
				if (me.aap.fermata.ui.view.YoldaStyle.glassActive && me.aap.fermata.ui.view.YoldaStyle.DECK) {
					// V2: araç çubuğu altta; üst boşluğu Yolda dışı sayfalar (tarayıcı, klasörler) kendisi alır
					v.setPadding(bars.left, 0, bars.right, bottomPad);
					yoldaTopTop = bars.top;
					updateBodyTopPadding();
				} else if (me.aap.fermata.ui.view.YoldaStyle.glassActive) {
					// Üst boşluk tüm ekrana değil yalnız Fermata'nın üst çubuğuna: Yolda sayfaları kendi
					// boşluğunu bırakıyor, iki kez eklenince üstte büyük boşluk kalıyordu.
					v.setPadding(bars.left, 0, bars.right, bottomPad);
					if (toolBar.getLayoutParams() instanceof android.view.ViewGroup.MarginLayoutParams tlp
							&& (tlp.topMargin != bars.top)) {
						tlp.topMargin = bars.top;
						toolBar.setLayoutParams(tlp);
					}
				} else {
					v.setPadding(bars.left, bars.top, bars.right, bottomPad);
				}
				return WindowInsetsCompat.CONSUMED;
			});
		}
	}

	@LayoutRes
	private int getLayout() {
		MainActivityPrefs prefs = getPrefs();
		return switch (prefs.getNavBarPosPref(this)) {
			case NavBarView.POSITION_LEFT -> R.layout.main_activity_left;
			case NavBarView.POSITION_RIGHT -> R.layout.main_activity_right;
			default -> R.layout.main_activity;
		};
	}

	private static String[] getRequiredPermissions() {
		List<String> perms = new ArrayList<>();
		perms.add(permission.READ_EXTERNAL_STORAGE);
		if (VERSION.SDK_INT >= VERSION_CODES.P) {
			perms.add(permission.FOREGROUND_SERVICE);
		}
		if (VERSION.SDK_INT >= VERSION_CODES.Q) {
			perms.add(permission.ACCESS_MEDIA_LOCATION);
			perms.add(permission.USE_FULL_SCREEN_INTENT);
		}
		if (VERSION.SDK_INT >= VERSION_CODES.TIRAMISU) {
			perms.add(permission.USE_FULL_SCREEN_INTENT);
			perms.add(permission.POST_NOTIFICATIONS);
		}
		if (VERSION.SDK_INT >= VERSION_CODES.UPSIDE_DOWN_CAKE) {
			perms.add(permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK);
		}
		return perms.toArray(new String[0]);
	}

	@Override
	public void onPreferenceChanged(PreferenceStore store, List<PreferenceStore.Pref<?>> prefs) {
		if (MainActivityPrefs.hasThemePref(this, prefs)) {
			recreate();
		} else if (MainActivityPrefs.hasNavBarPosPref(this, prefs)) {
			recreate();
		} else if (MainActivityPrefs.hasTextIconSizePref(this, prefs)) {
			if (floatingButton != null) floatingButton.setScale(getPrefs().getTextIconSizePref(this));
		} else if (MainActivityPrefs.hasNavBarSizePref(this, prefs)) {
			if (navBar != null) navBar.setSize(getPrefs().getNavBarSizePref(this));
		} else if (MainActivityPrefs.hasToolBarSizePref(this, prefs)) {
			if (toolBar != null) toolBar.setSize(getPrefs().getToolBarSizePref(this));
		} else if (MainActivityPrefs.hasFullscreenPref(this, prefs)) {
			setSystemUiVisibility();
		} else if (prefs.contains(CHANGE_BRIGHTNESS)) {
			if (getPrefs().getChangeBrightnessPref()) {
				if (!Settings.System.canWrite(getContext())) {
					Intent i = new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS);
					i.setData(Uri.parse("package:" + getContext().getPackageName()));
					startActivity(i);
				}
			}
		} else if (prefs.contains(BRIGHTNESS)) {
			if (isVideoMode()) setBrightness(getPrefs().getBrightnessPref());
		} else if (prefs.contains(VOICE_CONTROl_ENABLED)) {
			if (!getPrefs().getVoiceControlEnabledPref()) {
				getPrefs().applyBooleanPref(VOICE_CONTROl_FB, false);
				return;
			}
			getAppActivity().checkPermissions(permission.RECORD_AUDIO).onCompletion((r, err) -> {
				if ((err == null) && (r[0] == PERMISSION_GRANTED)) return;
				if (err != null) Log.e(err, "Failed to request RECORD_AUDIO permission");
				showAlert(getContext(), R.string.err_no_audio_record_perm);
				getPrefs().applyBooleanPref(VOICE_CONTROl_FB, false);
			});
		} else if (prefs.contains(VOICE_CONTROL_SUBST)) {
			if (voiceCommandHandler != null) voiceCommandHandler.updateWordSubst();
		} else if (prefs.contains(CLOCK_POS)) {
			getBody().getVideoView().setClockPos(getPrefs().getClockPosPref());
		} else if (prefs.contains(LOCALE)) {
			recreate();
		}
	}

	@Override
	public boolean onKeyDown(int code, KeyEvent event, IntObjectFunction<KeyEvent, Boolean> next) {
		if (isCarActivity() && (event.getRepeatCount() == 0)) { // araç tuşları: hangi ekranda ne oldu (yön tuşu karışıklığı)
			ActivityFragment af = getActiveFragment();
			me.aap.fermata.ui.fragment.YoldaLog.add("Araç tuşu " + KeyEvent.keyCodeToString(code).replace("KEYCODE_", "")
					+ " · " + ((af != null) ? af.getClass().getSimpleName() : "-")
					+ (me.aap.fermata.ui.view.YoldaNowPlaying.isShown(this) ? " · şimdi çalıyor" : "")
					+ (isVideoMode() ? " · video" : ""));
		}
		// Araç: döner düğme / yön tuşları kart destesinde (sol / sağ geçer, orta açar)
		// Şimdi çalıyor ya da video açıkken kartlar arkada kayıp kafa karıştırıyordu: tuşlar o ekranın düğmelerinde gezer
		if (isCarActivity() && (getActiveFragment() instanceof me.aap.fermata.ui.fragment.YoldaDeckFragment d)
				&& !d.isEditing() && !me.aap.fermata.ui.view.YoldaNowPlaying.isShown(this) && !isVideoMode()) {
			if ((code == KeyEvent.KEYCODE_DPAD_LEFT) || (code == KeyEvent.KEYCODE_DPAD_RIGHT)) {
				int dir = (code == KeyEvent.KEYCODE_DPAD_RIGHT) ? 1 : -1;
				d.stepCard((event.getRepeatCount() > 0) ? 2 * dir : dir); // basılı tutunca hızlı
				return true;
			}
			if ((code == KeyEvent.KEYCODE_DPAD_CENTER) || (code == KeyEvent.KEYCODE_ENTER)) {
				d.openCenterCard();
				return true;
			}
		}
		return handleKeyEvent(this, event, next);
	}

	// ---- aracın önceki / sonraki tuşlarıyla kartlarda gezinme (hiçbir şey çalmıyorken) ----

	private int navDir;
	private long navAt, navFastUntil;
	private final Runnable navSingle = () -> navApply(navDir, false);
	private final java.util.function.IntPredicate idleNavFn = this::idleNav;

	/**
	 * Önceki / sonraki: tek basış → bir kart; iki kez hızlı (0,4 sn) → sonraki: kartı aç, önceki: ana sayfa;
	 * art arda (basılı tutma) → iki kart birden.
	 */
	private boolean idleNav(int dir) {
		long now = android.os.SystemClock.elapsedRealtime();
		App.get().getHandler().removeCallbacks(navSingle);
		if (now < navFastUntil) { // basılı tutuluyor: hızlı geçiş
			navFastUntil = now + 450;
			navApply(2 * dir, false);
			navAt = now;
			return true;
		}
		if ((navDir == dir) && (now - navAt < 400)) { // iki kez
			navAt = 0;
			navFastUntil = now + 450;
			navApply(dir, true);
			return true;
		}
		navDir = dir;
		navAt = now;
		App.get().getHandler().postDelayed(navSingle, 400);
		return true;
	}

	private void navApply(int dir, boolean dbl) {
		ActivityFragment f = getActiveFragment();
		if (dbl && (dir < 0)) { // iki kez geri: ana sayfa (ana karta)
			showFragment(R.id.home_fragment);
			App.get().getHandler().postDelayed(() -> {
				if (getActiveFragment() instanceof me.aap.fermata.ui.fragment.YoldaDeckFragment d) d.goHomeCard();
			}, 150);
			return;
		}
		if (f instanceof me.aap.fermata.ui.fragment.YoldaDeckFragment d) {
			if (dbl) d.openCenterCard(); // iki kez ileri: ortadaki kartı aç
			else d.stepCard(dir);
			return;
		}
		if (dir < 0) yoldaBack(); // kartın içindeyken önceki: geri
	}

	@Override
	public boolean onKeyUp(int code, KeyEvent event, IntObjectFunction<KeyEvent, Boolean> next) {
		return handleKeyEvent(this, event, next);
	}

	@Override
	public boolean onKeyLongPress(int code, KeyEvent event,
																IntObjectFunction<KeyEvent, Boolean> next) {
		return handleKeyEvent(this, event, next);
	}

	public HandlerExecutor getHandler() {
		return handler;
	}

	public Cancellable post(Runnable task) {
		return getHandler().submit(task);
	}

	public Cancellable postDelayed(Runnable task, long delay) {
		return getHandler().schedule(task, delay);
	}

	public Cancellable interruptPlayback() {
		MediaSessionCallback cb = getMediaSessionCallback();
		if (!cb.isPlaying()) return Cancellable.CANCELED;
		PlaybackStateCompat playbackState = cb.getPlaybackState();
		cb.onPause();
		return () -> {
			PlaybackStateCompat state = cb.getPlaybackState();
			if ((state.getState() == PlaybackStateCompat.STATE_PAUSED) &&
					((state == playbackState) || (state.getPosition() != playbackState.getPosition()))) {
				cb.onPlay();
			}
			return true;
		};
	}

	@Override
	protected FutureSupplier<Void> sendCrashReport(Throwable err) {
		return completedVoid();
	}

	static final class Prefs implements MainActivityPrefs {
		static final Prefs instance = new Prefs();
		private final List<ListenerRef<PreferenceStore.Listener>> listeners = new LinkedList<>();
		private final SharedPreferences prefs = FermataApplication.get().getDefaultSharedPreferences();

		private Prefs() {
			App.get().getHandler().post(this::migratePrefs);
		}

		private void migratePrefs() {
			// Rename old prefs
			var oldTheme = Pref.i("THEME", THEME_DARK);
			var oldScale = Pref.f("MEDIA_ITEM_SCALE", 1f);
			var fbLongPress = Pref.i("FB_LONG_PRESS", 0);
			var fbLongPressAA = Pref.i("FB_LONG_PRESS_AA", 0);
			var showClock = Pref.b("SHOW_CLOCK", false);
			var voiceCtrlM = Pref.b("VOICE_CONTROl_M", false);
			var theme = getIntPref(oldTheme);
			var scale = getFloatPref(oldScale);

			if ((theme != THEME_DARK) || (scale != 1f)) {
				try (PreferenceStore.Edit e = editPreferenceStore()) {
					if (theme != THEME_DARK) {
						e.setIntPref(THEME_MAIN, theme);
						if (AUTO) e.setIntPref(THEME_AA, theme);
						e.removePref(oldTheme);
					}
					if (scale != 1f) {
						e.setFloatPref(TEXT_ICON_SIZE, scale);
						if (AUTO) e.setFloatPref(TEXT_ICON_SIZE_AA, scale);
						e.removePref(oldScale);
					}
				}
			}

			if ((getIntPref(fbLongPress) == 1) || (getIntPref(fbLongPressAA) == 1)) {
				try (PreferenceStore.Edit e = editPreferenceStore()) {
					e.setBooleanPref(VOICE_CONTROl_ENABLED, true);
					e.setBooleanPref(VOICE_CONTROl_FB, true);
				}
			}

			if (getBooleanPref(showClock)) {
				try (PreferenceStore.Edit e = editPreferenceStore()) {
					e.removePref(showClock);
					e.setIntPref(CLOCK_POS, CLOCK_POS_RIGHT);
				}
			}

			if (getBooleanPref(voiceCtrlM)) {
				removePref(voiceCtrlM);
				var kp = Key.getPrefs();
				var o = Action.ACTIVATE_VOICE_CTRL.ordinal();
				kp.applyIntPref(Key.M.getLongActionPref(), o);
				kp.applyIntPref(Key.MENU.getLongActionPref(), o);
			}
		}

		@NonNull
		@Override
		public SharedPreferences getSharedPreferences() {
			return prefs;
		}

		@Override
		public Collection<ListenerRef<Listener>> getBroadcastEventListeners() {
			return listeners;
		}
	}

	/** Testler için: asistan panelinde gösterilen son sonuç. */
	@Nullable
	public static volatile String lastVoiceResult;

	/** Sesli asistan panelinde, bulunduğun ekrana göre dokunulabilir örnek komutlar. */
	private java.util.List<String> voiceSuggestions() {
		int id = getActiveFragmentId();
		if (id == R.id.yolda_music) return java.util.List.of("Tarkan çal", "Sonraki", "Ne çalıyor", "Sesi aç");
		if (id == R.id.yolda_channels_fragment) return java.util.List.of("TRT Haber aç", "Kral FM aç", "Sonraki kanal", "Sesi kıs");
		if (id == R.id.yolda_youtube) return java.util.List.of("YouTube'da haber ara", "Duraklat", "Sonraki");
		if (id == R.id.yolda_radar_fragment) return java.util.List.of("Radar var mı", "Hız sınırı kaç", "Buraya park ettim");
		return java.util.List.of("Eve git", "Hava nasıl", "Annemi ara", "En yakın benzinlik", "Ne yapabilirsin");
	}

	private final class SpeechListener implements RecognitionListener {
		private final Promise<List<String>> promise;
		private final boolean textInput;
		private SpeechRecognizer recognizer;
		private final MaterialTextView text;
		private PlaybackStateCompat playbackState;
		// Yolda: internetsiz (cihaz içi) tanıma, animasyonlu küre, durum yazısı
		private boolean onDevice;
		private boolean fallbackTried;
		private Intent intent;
		private me.aap.fermata.ui.view.VoiceOrbView orb;
		private android.widget.TextView statusText;

		private SpeechListener(Promise<List<String>> promise, boolean textInput) {
			this.promise = promise;
			this.textInput = textInput;
			recognizer = createRecognizer(!getContext().getApplicationContext().getSharedPreferences(
					me.aap.fermata.ui.view.YoldaStyle.PREFS, Context.MODE_PRIVATE).getBoolean("ondevice_tr_bad", false));
			text = new MaterialTextView(getContext());
		}

		/** Android 12+ ve cihazda tanıma varsa internetsiz motor; yoksa normal motor. */
		private SpeechRecognizer createRecognizer(boolean preferOnDevice) {
			Context ctx = getContext();
			SpeechRecognizer r = null;
			onDevice = false;
			if (preferOnDevice && (VERSION.SDK_INT >= VERSION_CODES.S)) {
				try {
					if (SpeechRecognizer.isOnDeviceRecognitionAvailable(ctx)) {
						r = SpeechRecognizer.createOnDeviceSpeechRecognizer(ctx);
						onDevice = true;
					}
				} catch (Exception ex) {
					Log.e(ex, "Cihaz içi tanıma açılamadı");
				}
			}
			if (r == null) r = SpeechRecognizer.createSpeechRecognizer(ctx);
			r.setRecognitionListener(this);
			return r;
		}

		/** Tanımayı kanal adları ve komutlarla yönlendir: "Habertürk", "TGRT", "A Spor" daha doğru anlaşılır. */
		private void addHints(Intent i) {
			i.putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true);
			i.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5);
			// Kısa komutlar: konuşma bitince çabuk sonuçlansın (destekleyen motorlarda)
			i.putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 1100L);
			i.putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 900L);
			if (VERSION.SDK_INT < 33) return;
			// Kanal, kişi ve komut adları: "TRT Haber", "Ahmet" daha doğru duyulsun
			ArrayList<String> hints = me.aap.fermata.ui.fragment.YoldaVoice.hintNames(getContext());
			try {
				java.io.File f = new java.io.File(getContext().getFilesDir(), "yolda.m3u");
				if (f.isFile()) {
					for (String line : new String(java.nio.file.Files.readAllBytes(f.toPath()),
							java.nio.charset.StandardCharsets.UTF_8).split("\n")) {
						if (line.startsWith("#EXTINF") && line.contains(",") && (hints.size() < 180))
							hints.add(line.substring(line.lastIndexOf(',') + 1).trim());
					}
				}
			} catch (Exception ex) {
				Log.e(ex, "Kanal adları okunamadı");
			}
			i.putStringArrayListExtra(RecognizerIntent.EXTRA_BIASING_STRINGS, hints);
		}

		void start(Intent i) {
			addHints(i);
			intent = i;
			var cb = getMediaSessionCallback();
			if (cb.isPlaying()) {
				var eng = cb.getEngine();
				if ((eng != null) && eng.canPause()) {
					cb.onPause();
					playbackState = cb.getPlaybackState();
				} else {
					playbackState = null;
				}
			} else {
				playbackState = null;
			}
			recognizer.startListening(i);
		}

		void destroy() {
			MediaSessionCallback cb = getMediaSessionCallback();
			PlaybackStateCompat state = cb.getPlaybackState();
			if ((playbackState != null) && (state.getState() == PlaybackStateCompat.STATE_PAUSED)) {
				if ((state == playbackState) || (state.getPosition() != playbackState.getPosition())) {
					cb.onPlay();
				}
			}
			playbackState = null;
			releaseRecognizer();
			promise.cancel();
			if (!replaced) me.aap.fermata.ui.fragment.YoldaWake.assistantBusy = false;
			removeGlow();
			if (speechListener == this) speechListener = null;
		}

		// Yolda: pencere yerine uygulamanın üstünde ışık efekti
		private me.aap.fermata.ui.view.VoiceGlowView glow;
		/** Yerine yeni dinleme açıldı: kapanırken mikrofonu "Merhaba Yolda"ya geri verme. */
		boolean replaced;
		private boolean released;

		/** Tanıma motorunu bırak (mikrofon boşalsın); bir sonraki dinleme temiz başlasın. */
		private void releaseRecognizer() {
			if (released) return;
			released = true;
			try {
				recognizer.destroy();
			} catch (Throwable ignore) {
			}
		}

		private boolean showGlow() {
			if (glow != null) return true;
			View host = findViewById(R.id.main_activity);
			if (!(host instanceof ConstraintLayout cl)) return false;
			Context ctx = getContext();
			glow = new me.aap.fermata.ui.view.VoiceGlowView(ctx, me.aap.fermata.ui.view.YoldaStyle.current(ctx), text,
					voiceSuggestions());
			statusText = glow.status;
			statusText.setText(onDevice ? "Dinliyorum · internetsiz" : "Dinliyorum");
			text.setText("Söyle, dinliyorum…");
			glow.onCancel = this::destroy;
			glow.onSuggestion = cmd -> { // örnek komuta dokunmak = onu söylemek
				destroy();
				me.aap.fermata.ui.fragment.YoldaLog.add("Sesli komut (dokunuşla): “" + cmd + "”");
				if (!me.aap.fermata.ui.fragment.YoldaVoice.handle(MainActivityDelegate.this, cmd))
					me.aap.fermata.ui.fragment.YoldaVoice.notUnderstood(MainActivityDelegate.this, cmd);
			};
			glow.setOnClickListener(v -> destroy()); // dokununca vazgeç
			if (me.aap.fermata.ui.fragment.YoldaVoice.followUp) glow.setContext(me.aap.fermata.ui.fragment.YoldaVoice.lastAnswer);
			addVoicePanel(cl, glow);
			return true;
		}

		private void removeGlow() {
			// asistan bitti: "Merhaba Yolda"yı yeniden dinle (yerine yeni dinleme açıldıysa değil)
			if (!replaced) me.aap.fermata.ui.fragment.YoldaWake.resumeSoon();
			if (!replaced) me.aap.fermata.ui.view.YoldaAiGlow.setListening(false); // düğmeler "Merhaba Yolda"ya döner
			me.aap.fermata.ui.view.VoiceGlowView v = glow;
			glow = null;
			if (v == null) return;
			v.leave(() -> {
				if (v.getParent() instanceof android.view.ViewGroup p) p.removeView(v);
			});
		}

		/** Bu dinlemede konuşma başladı mı (yalnız konuşulduysa "tekrar söyler misin" diye yeniden dinlenir). */
		private boolean heardSpeech;

		@Override
		public void onReadyForSpeech(Bundle params) {
			heardSpeech = false;
			if (!textInput) me.aap.fermata.ui.view.YoldaAiGlow.setListening(true); // düğmeler: "Dinliyorum…", ışıltı hızlanır
			if (!textInput && me.aap.fermata.ui.view.YoldaStyle.glassActive && showGlow()) return;
			getContextMenu().show(b -> {
				// Yolda: koyu kart, animasyonlu küre, "Dinliyorum…", canlı yazı ve örnek komutlar
				Context ctx = getContext();
				DisplayMetrics dm = getResources().getDisplayMetrics();
				int min = Math.min(dm.heightPixels, dm.widthPixels);
				int size = Math.max(min / 2, toIntPx(ctx, 260));
				int imgColor = me.aap.fermata.ui.view.YoldaStyle.current(ctx).ink;
				LinearLayoutCompat layout = new LinearLayoutCompat(ctx);
				layout.setOrientation(LinearLayoutCompat.VERTICAL);
				layout.setGravity(Gravity.CENTER_HORIZONTAL);
				int pad = toIntPx(ctx, 18);
				layout.setPadding(pad, pad, pad, pad);
				me.aap.fermata.ui.view.YoldaStyle.Theme yt = me.aap.fermata.ui.view.YoldaStyle.current(ctx);
				android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable(
						android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
						new int[]{(yt.base & 0x00FFFFFF) | 0x99000000, (yt.base & 0x00FFFFFF) | 0xB3000000});
				bg.setCornerRadius(toIntPx(ctx, 36));
				// Liquid Glass: koyu taban (okunurluk) + berrak cam, parlak kenar
				layout.setBackground(new android.graphics.drawable.LayerDrawable(new android.graphics.drawable.Drawable[]{
						bg, me.aap.fermata.ui.view.YoldaStyle.glass(ctx, yt, 36)}));

				orb = new me.aap.fermata.ui.view.VoiceOrbView(ctx);
				me.aap.fermata.ui.view.YoldaMetal.Tone mt = me.aap.fermata.ui.view.YoldaMetal.on(ctx) ? me.aap.fermata.ui.view.YoldaMetal.tone(ctx) : null;
				if (mt != null) orb.setColors(mt.hi(), mt.m(), mt.lo());
				else orb.setColors(yt.blobs[1], yt.blobs[0], yt.blobs[2]);
				int orbSize = Math.min(size - 2 * pad, min / 3);
				layout.addView(orb, new LinearLayoutCompat.LayoutParams(orbSize, orbSize));

				statusText = new android.widget.TextView(ctx);
				statusText.setText(onDevice ? "Dinliyorum…  ·  internetsiz" : "Dinliyorum…");
				statusText.setTextColor(yt.accent);
				statusText.setTextSize(15);
				statusText.setLetterSpacing(0.06f);
				statusText.setGravity(Gravity.CENTER);
				statusText.setPadding(0, toIntPx(ctx, 8), 0, toIntPx(ctx, 4));
				layout.addView(statusText, new LinearLayoutCompat.LayoutParams(MATCH_PARENT, WRAP_CONTENT));

				text.setMaxLines(3);
				text.setGravity(Gravity.CENTER);
				text.setTextSize(22);
				text.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
				text.setEllipsize(TextUtils.TruncateAt.END);
				text.setTextColor(ColorStateList.valueOf(yt.ink));
				text.setLayoutParams(new LinearLayoutCompat.LayoutParams(MATCH_PARENT, WRAP_CONTENT));

				android.widget.TextView hint = new android.widget.TextView(ctx);
				hint.setText("“TRT Haber'i aç”  ·  “YouTube'da Habertürk aç”  ·  “Kral FM'i aç”  ·  “durdur”");
				hint.setTextColor(yt.muted);
				hint.setTextSize(13);
				hint.setGravity(Gravity.CENTER);
				hint.setPadding(0, toIntPx(ctx, 10), 0, 0);

				layout.setLayoutParams(new ConstraintLayout.LayoutParams(size, WRAP_CONTENT));
				b.setView(layout);
				b.setCloseHandlerHandler(m -> destroy());
				layout.addView(text);
				layout.addView(hint, new LinearLayoutCompat.LayoutParams(MATCH_PARENT, WRAP_CONTENT));

				if (textInput) {
					int kbSize = size / 5;
					int margin = toIntPx(getContext(), 1);
					LinearLayoutCompat.LayoutParams lp = new LinearLayoutCompat.LayoutParams(kbSize, kbSize);
					AppCompatImageView kb = new AppCompatImageView(ctx);
					lp.gravity = Gravity.CENTER;
					lp.setMargins(0, margin, 0, margin);
					kb.setLayoutParams(lp);
					kb.setImageResource(R.drawable.keyboard);
					kb.setImageTintList(ColorStateList.valueOf(imgColor));
					layout.setOnClickListener(v -> {
						promise.completeExceptionally(new OperationCanceledException());
						hideActiveMenu();
					});
					layout.addView(kb);
				}
			});
		}

		@Override
		public void onResults(Bundle b) {
			List<String> r = b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
			if ((r != null) && !r.isEmpty()) text.setText(r.get(0));
			releaseRecognizer();
			me.aap.fermata.ui.fragment.YoldaWake.assistantBusy = false;
			promise.complete(r);
			// Komut çalıştı: ne yapıldığı panelde ("✓ TRT Haber açılıyor"), sonra kapanır
			String fb = me.aap.fermata.ui.fragment.YoldaVoice.consumeFeedback();
			if (glow != null) {
				glow.showResult(fb);
				lastVoiceResult = fb;
				postDelayed(this::removeGlow, (fb != null) ? 1600 : 900);
			} else postDelayed(MainActivityDelegate.this::hideActiveMenu, 1000);
		}

		@Override
		public void onPartialResults(Bundle b) {
			List<String> r = b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
			if ((r != null) && !r.isEmpty()) text.setText(r.get(0));
		}

		@Override
		public void onError(int error) {
			// Yolda: cihaz içi motorda Türkçe paketi yoksa indirmesini iste ve bu sefer normal motorla dene
			if (onDevice && !fallbackTried && (intent != null) && (error == SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED
					|| error == SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE || error == SpeechRecognizer.ERROR_CLIENT
					|| error == SpeechRecognizer.ERROR_SERVER_DISCONNECTED)) {
				fallbackTried = true;
				android.content.SharedPreferences yp = getContext().getApplicationContext().getSharedPreferences(
						me.aap.fermata.ui.view.YoldaStyle.PREFS, Context.MODE_PRIVATE);
				// Paket indirmesini yalnız bir kez iste; bundan sonra doğrudan normal (internetli) tanıma
				// (önceden her seferinde "indiriliyor" penceresi çıkıyor, paket hiç gelmiyordu)
				if ((error == SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE) && (VERSION.SDK_INT >= 33)
						&& !yp.getBoolean("ondevice_tr_requested", false)) {
					yp.edit().putBoolean("ondevice_tr_requested", true).apply();
					try {
						recognizer.triggerModelDownload(intent);
					} catch (Exception ex) {
						Log.e(ex, "Türkçe tanıma paketi indirilemedi");
					}
				}
				yp.edit().putBoolean("ondevice_tr_bad", true).apply();
				me.aap.fermata.ui.fragment.YoldaLog.add("Cihaz içi Türkçe tanıma yok (hata " + error + "): normal tanıma kullanılacak");
				recognizer.destroy();
				recognizer = createRecognizer(false);
				if (statusText != null) statusText.setText("Dinliyorum…");
				recognizer.startListening(intent);
				return;
			}
			removeGlow();
			String msg = "Speech recognition failed with error code " + error;
			Log.e(msg);
			me.aap.fermata.ui.fragment.YoldaWake.assistantBusy = false;
			boolean convo = me.aap.fermata.ui.fragment.YoldaVoice.followUp;
			me.aap.fermata.ui.fragment.YoldaVoice.followUp = false; // sohbet dinlemesi sessizlikle bitti
			if (convo && (error == SpeechRecognizer.ERROR_NO_MATCH || error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT) && !heardSpeech)
				me.aap.fermata.ui.fragment.YoldaLog.add("Sohbet: sessiz kalındı, kapandı");
			promise.completeExceptionally(new IOException(msg));
			hideActiveMenu();

			if (error == SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS) {
				showAlert(getContext(), R.string.err_no_audio_record_perm);
			} else if (!textInput && (error == SpeechRecognizer.ERROR_NO_MATCH) && heardSpeech) {
				// konuşuldu ama sözcük çıkarılamadı: yeniden "Merhaba Yolda" demeden tekrar dinle. Hiç konuşulmadıysa
				// (yanlış uyanma, sessizlik) yeniden açılmaz: önceden boşuna iki kez daha açılıyordu
				me.aap.fermata.ui.fragment.YoldaVoice.listenAgain(MainActivityDelegate.this);
			} else if (!textInput && (error == SpeechRecognizer.ERROR_NO_MATCH)) {
				me.aap.fermata.ui.fragment.YoldaLog.add("Sesli asistan: konuşma duyulmadı, kapandı (yeniden dinlenmedi)");
			}
		}

		@Override
		public void onBeginningOfSpeech() {
			heardSpeech = true;
			if (statusText != null) statusText.setText("Seni duyuyorum…");
		}

		@Override
		public void onRmsChanged(float rmsdB) {
			if (orb != null) orb.setLevel((rmsdB + 2f) / 12f);
			if (glow != null) glow.setLevel((rmsdB + 2f) / 12f);
		}

		@Override
		public void onBufferReceived(byte[] buffer) {
		}

		@Override
		public void onEndOfSpeech() {
			if (statusText != null) statusText.setText("Anlıyorum…");
			if (orb != null) orb.setThinking(true);
			if (glow != null) glow.setThinking(true);
		}

		@Override
		public void onEvent(int eventType, Bundle params) {
		}
	}
}
