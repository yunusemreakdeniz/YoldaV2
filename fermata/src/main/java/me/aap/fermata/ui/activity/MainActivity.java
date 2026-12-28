package me.aap.fermata.ui.activity;

import static android.media.AudioManager.ADJUST_LOWER;
import static android.media.AudioManager.ADJUST_RAISE;
import static android.media.AudioManager.FLAG_SHOW_UI;
import static android.media.AudioManager.STREAM_MUSIC;
import static android.view.InputDevice.SOURCE_CLASS_POINTER;
import static android.view.MotionEvent.ACTION_SCROLL;
import static java.nio.charset.StandardCharsets.UTF_8;
import static java.util.concurrent.TimeUnit.MINUTES;
import static me.aap.fermata.util.Utils.createDownloader;
import static me.aap.utils.async.Completed.completed;
import static me.aap.utils.async.Completed.completedNull;
import static me.aap.utils.async.Completed.completedVoid;
import static me.aap.utils.async.Completed.failed;
import static me.aap.utils.misc.MiscUtils.isPackageInstalled;
import static me.aap.utils.pref.PreferenceStore.Pref.sa;
import static me.aap.utils.ui.UiUtils.showAlert;

import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.MotionEvent;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.core.content.FileProvider;

import com.google.android.play.core.splitcompat.SplitCompat;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import me.aap.fermata.BuildConfig;
import me.aap.fermata.FermataApplication;
import me.aap.fermata.R;
import me.aap.fermata.addon.AddonInfo;
import me.aap.fermata.addon.AddonManager;
import me.aap.fermata.media.service.FermataMediaServiceConnection;
import me.aap.utils.app.App;
import me.aap.utils.async.FutureSupplier;
import me.aap.utils.collection.NaturalOrderComparator;
import me.aap.utils.function.Supplier;
import me.aap.utils.log.Log;
import me.aap.utils.net.http.HttpConnection;
import me.aap.utils.pref.PreferenceStore;
import me.aap.utils.pref.PreferenceStore.Pref;
import me.aap.utils.text.TextUtils;
import me.aap.utils.ui.UiUtils;
import me.aap.utils.ui.activity.AppActivity;
import me.aap.utils.ui.activity.SplitCompatActivityBase;

public class MainActivity extends SplitCompatActivityBase
		implements FermataActivity, AddonManager.Listener {
	private static FermataMediaServiceConnection service;
	private static MainActivity activeInstance;

	@Nullable
	public static MainActivity getActiveInstance() {
		return activeInstance;
	}

	@Override
	protected FutureSupplier<MainActivityDelegate> createDelegate(AppActivity a) {
		FermataMediaServiceConnection s = service;

		if ((s != null) && s.isConnected()) {
			return completed(new MainActivityDelegate(a, service.createBinder()));
		}

		return FermataMediaServiceConnection.connect(a).map(c -> {
			assert service == null;
			service = c;
			return new MainActivityDelegate(a, service.createBinder());
		}).onFailure(err -> showAlert(getContext(), String.valueOf(err)));
	}

	@Override
	protected void attachBaseContext(Context base) {
		super.attachBaseContext(MainActivityDelegate.attachBaseContext(base));
	}

	@Override
	public void finish() {
		FermataMediaServiceConnection s = service;
		service = null;
		if (s != null) s.disconnect();
		super.finish();
	}

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		MainActivityDelegate.setTheme(this,
				isCarActivity() || FermataApplication.get().isMirroringMode());
		AddonManager.get().addBroadcastListener(this);
		getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
			@Override
			public void handleOnBackPressed() {
				getActivityDelegate().onSuccess(MainActivityDelegate::onBackPressed);
			}
		});
		super.onCreate(savedInstanceState);
	}

	/** Yolda: video küçük pencerede (harita uygulaması açıkken) — yalnız görüntü kalsın. */
	@Override
	public void onPictureInPictureModeChanged(boolean inPip, @NonNull android.content.res.Configuration cfg) {
		super.onPictureInPictureModeChanged(inPip, cfg);
		getActivityDelegate().onSuccess(a -> a.yoldaPipChanged(inPip));
	}

	@Override
	protected void onDestroy() {
		AddonManager.get().removeBroadcastListener(this);
		super.onDestroy();
	}

	@Override
	protected void onStart() {
		super.onStart();
		me.aap.fermata.ui.view.YoldaIdleClock.screen(true);
		me.aap.fermata.ui.fragment.YoldaMemWatch.enter();
	}

	@Override
	protected void onResume() {
		super.onResume();
		activeInstance = this;
	}

	@Override
	protected void onPause() {
		super.onPause();
		activeInstance = null;
	}

	/** Yolda: ekrandan çekilince yapılacaklar. onTrimMemory(UI_HIDDEN) müzik / dinleme servisi açıkken gelmediğinden burada. */
	@Override
	protected void onStop() {
		super.onStop();
		me.aap.fermata.ui.view.YoldaIdleClock.screen(false);
		if (isChangingConfigurations()) return;
		me.aap.fermata.ui.fragment.YoldaMemWatch.leave();
		me.aap.fermata.ui.view.YoldaIcon.leave();
	}

	@Override
	public boolean isCarActivity() {
		return false;
	}

	@SuppressWarnings("unchecked")
	@NonNull
	@Override
	public FutureSupplier<MainActivityDelegate> getActivityDelegate() {
		return (FutureSupplier<MainActivityDelegate>) super.getActivityDelegate();
	}

	@Override
	public void onAddonChanged(AddonManager mgr, AddonInfo info, boolean installed) {
		SplitCompat.installActivity(this);
	}

	@Override
	public boolean onGenericMotionEvent(MotionEvent event) {
		if (((event.getSource() & SOURCE_CLASS_POINTER) != 0) && (event.getAction() == ACTION_SCROLL)) {
			AudioManager amgr = (AudioManager) getContext().getSystemService(AUDIO_SERVICE);
			if (amgr == null) return false;
			float v = event.getAxisValue(MotionEvent.AXIS_VSCROLL);
			amgr.adjustStreamVolume(STREAM_MUSIC, (v > 0) ? ADJUST_RAISE : ADJUST_LOWER, FLAG_SHOW_UI);
			return true;
		}

		return super.onGenericMotionEvent(event);
	}

	public FutureSupplier<?> uninstallControl() {
		if (!BuildConfig.AUTO) return completedVoid();

		var pkgName = "me.aap.fermata.auto.control.dear.google.why";
		if (!isPackageInstalled(this, pkgName)) return completedVoid();

		return startActivityForResult(() -> {
			var i = new Intent(Intent.ACTION_UNINSTALL_PACKAGE, Uri.parse("package:" + pkgName));
			i.putExtra(Intent.EXTRA_RETURN_RESULT, true);
			return i;
		});
	}

	public void checkUpdates() {
		checkUpdates(false);
	}

	/**
	 * Yolda sürümlerini denetle (GitHub, yunusemreakdeniz/YoldaV2): daha yeni APK varsa sorulur, onaylanınca
	 * indirilip kurulur. {@code manual}: menüden istendi, güncelse ya da ulaşılamazsa da söylenir.
	 */
	public void checkUpdates(boolean manual) {
		if (!BuildConfig.AUTO) return;

		PreferenceStore ps = FermataApplication.get().getPreferenceStore();
		Pref<Supplier<String[]>> deletePref = sa("DELETE_ON_STARTUP", new String[0]);
		String[] delete = ps.getStringArrayPref(deletePref);

		if (delete.length != 0) {
			App.get().getScheduler().schedule(() -> {
				for (String f : delete) {
					//noinspection ResultOfMethodCallIgnored
					new File(f).delete();
				}

				synchronized (this) {
					List<String> l = new ArrayList<>(Arrays.asList(ps.getStringArrayPref(deletePref)));
					l.removeAll(Arrays.asList(delete));
					if (l.isEmpty()) ps.removePref(deletePref);
					else ps.applyStringArrayPref(deletePref, l.toArray(new String[0]));
				}
			}, 1, MINUTES);
		}

		String reqUrl = me.aap.fermata.ui.fragment.YoldaUpdate.RELEASES; // önceden asıl Fermata'nın sürümlerine bakıyordu
		int current = me.aap.fermata.ui.fragment.YoldaUpdate.buildNumber(BuildConfig.VERSION_NAME);
		// Sürüm numarası bilinmeyen derlemede (yerel / test) açılışta sorma: her sürümü "yeni" sanıp pencere açıyordu
		me.aap.fermata.ui.fragment.YoldaUpdate.clean(this, null);
		if (!manual && !me.aap.fermata.ui.fragment.YoldaUpdate.autoCheck(current)) return;
		HttpConnection.connect(o -> o.url(reqUrl), (resp, err) -> {
			if (err != null) {
				Log.e(err, "Failed to check updates");
				me.aap.fermata.ui.fragment.YoldaUpdate.finished();
				if (manual) App.get().run(() -> me.aap.fermata.ui.view.YoldaStyle.toast(this, "Güncelleme denetlenemedi: internet yok mu?"));
				return failed(err);
			}

			resp.getPayload((p, perr) -> {
				if (perr != null) {
					Log.e(perr, "Failed to read response");
					me.aap.fermata.ui.fragment.YoldaUpdate.finished();
					return completedNull();
				}

				try {
					String[] pick = me.aap.fermata.ui.fragment.YoldaUpdate.pick(TextUtils.toString(p, UTF_8), current);
					me.aap.fermata.ui.fragment.YoldaUpdate.checked(this, (pick == null) ? null : pick[0]);
					if (pick == null) {
						if (manual) App.get().run(() -> me.aap.fermata.ui.view.YoldaStyle.toast(this,
								"Yolda güncel" + ((current > 0) ? (" (v2-" + current + ")") : "")));
						return completedNull();
					}
					Log.i("Yeni Yolda sürümü: ", pick[0]);
					me.aap.fermata.ui.fragment.YoldaUpdate.clean(this, pick[0]);
					// indirilmiş ama kurulmamışsa yeniden indirilmez
					boolean ready = me.aap.fermata.ui.fragment.YoldaUpdate.verify(this, pick[0], Long.parseLong(pick[3]), pick[4]);
					return completed(new String[]{pick[0], pick[1], pick[2], pick[3], pick[4], ready ? "1" : ""});
				} catch (Exception ex) {
					Log.e(ex, "Failed to parse response");
					me.aap.fermata.ui.fragment.YoldaUpdate.finished();
					return failed(ex);
				}
			}).main().onSuccess(res -> {
				if (res == null) return;
				UiUtils.showQuestion(getContext(), getString(R.string.update),
								res[5].isEmpty() ? getString(R.string.update_question, res[0] + " · " + res[2] + " MB")
										: ("Yolda " + res[0] + " indirildi, kurulmaya hazır.\nŞimdi kurulsun mu?"),
								AppCompatResources.getDrawable(getContext(), R.drawable.notification))
						.onSuccess(r -> {
							if (res[5].isEmpty()) update(res);
							else installUpdate(res[0]);
						});
			});

			return completedVoid();
		});
	}

	/** Yeni sürümü indirir, denetler ve kurar. Dosya kurulana dek saklanır: kurulum yarıda kalırsa yeniden inmez. */
	private void update(String[] res) {
		if (!BuildConfig.AUTO) return;
		String tag = res[0], uri = res[1];
		File f = me.aap.fermata.ui.fragment.YoldaUpdate.file(this, tag);
		createDownloader(getContext(), uri).download(uri, f).then(st -> {
			if (me.aap.fermata.ui.fragment.YoldaUpdate.verify(this, tag, Long.parseLong(res[3]), res[4])) {
				App.get().run(() -> installUpdate(tag));
				return completedVoid();
			}
			return failed(new java.io.IOException("Eksik ya da bozuk dosya"));
		}).onFailure(err -> {
			Log.e(err, "Güncelleme indirilemedi: ", uri);
			me.aap.fermata.ui.fragment.YoldaLog.add("Güncelleme indirilemedi: " + err);
			App.get().run(() -> showAlert(this, "Yolda " + tag + " indirilemedi. İnternetini kontrol edip yeniden dene."));
		});
	}

	/** İndirilmiş sürümü kur (internet gerekmez). */
	public void installUpdate(String tag) {
		File f = me.aap.fermata.ui.fragment.YoldaUpdate.file(this, tag);
		Uri u = FileProvider.getUriForFile(getApplicationContext(), getPackageName() + ".FileProvider", f);
		// Yolda: Shizuku açıksa Play Store kaynağıyla kur (Android Auto'da kalır, KingInstaller gerekmez);
		// olmazsa normal kurulum (kaynak Yolda olur, Android Auto gizleyebilir: Kurulum'dan yeniden hazırlanır)
		if (me.aap.fermata.ui.fragment.YoldaInstaller.shizukuGranted()) {
			App.get().getExecutor().submit(() -> {
				String err = me.aap.fermata.ui.fragment.YoldaInstaller.installViaSystem(this, f);
				if (err == null) {
					me.aap.fermata.ui.fragment.YoldaLog.add("Güncelleme: yükleyici Shizuku ile Play Store kaynağıyla açıldı");
					return;
				}
				me.aap.fermata.ui.fragment.YoldaLog.add("Güncelleme Shizuku ile kurulamadı (" + err + "), normal kurulum açılıyor");
				App.get().run(() -> {
					me.aap.fermata.ui.view.YoldaStyle.toast(this, "Shizuku ile kurulamadı: normal kurulum. Sonra Kurulum'da araç modunu yeniden hazırla");
					openInstaller(u);
				});
			});
			return;
		}
		if (me.aap.fermata.ui.fragment.YoldaInstaller.shizukuInstalled(this)) me.aap.fermata.ui.view.YoldaStyle.toast(this,
				"Shizuku çalışmıyor: normal kurulum. Android Auto'da görünmezse Kurulum'da araç modunu yeniden hazırla");
		openInstaller(u);
	}

	private void openInstaller(Uri u) {
		try {
			installApk(u, true);
		} catch (Exception ex) {
			Log.e(ex, "Yükleyici açılamadı");
			showAlert(this, "Yükleyici açılamadı: " + ex.getLocalizedMessage());
		}
	}
}
