package me.aap.fermata.ui.fragment;

import static android.os.Build.VERSION.SDK_INT;
import static android.os.Build.VERSION_CODES.N;
import static java.nio.charset.StandardCharsets.UTF_8;
import static me.aap.fermata.media.pref.MediaPrefs.MEDIA_ENG_EXO;
import static me.aap.fermata.media.pref.MediaPrefs.MEDIA_ENG_MP;
import static me.aap.fermata.media.pref.MediaPrefs.MEDIA_ENG_VLC;
import static me.aap.fermata.media.pref.MediaPrefs.MEDIA_SCANNER_DEFAULT;
import static me.aap.fermata.media.pref.MediaPrefs.MEDIA_SCANNER_SYSTEM;
import static me.aap.fermata.media.pref.MediaPrefs.MEDIA_SCANNER_VLC;
import static me.aap.fermata.media.pref.MediaPrefs.SUB_LANG;
import static me.aap.fermata.media.pref.MediaPrefs.SUB_SIZE;
import static me.aap.utils.ui.UiUtils.ID_NULL;
import static me.aap.utils.ui.UiUtils.showAlert;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.documentfile.provider.DocumentFile;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

import me.aap.fermata.BuildConfig;
import me.aap.fermata.FermataApplication;
import me.aap.fermata.R;
import me.aap.fermata.addon.AddonInfo;
import me.aap.fermata.addon.AddonManager;
import me.aap.fermata.addon.FermataAddon;
import me.aap.fermata.addon.SubGenAddon;
import me.aap.fermata.media.lib.MediaLib;
import me.aap.fermata.media.pref.MediaLibPrefs;
import me.aap.fermata.media.pref.MediaPrefs;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.activity.MainActivityListener;
import me.aap.fermata.ui.activity.MainActivityPrefs;
import me.aap.fermata.util.Utils;
import me.aap.utils.app.App;
import me.aap.utils.ui.view.ToolBarView;
import me.aap.utils.function.BooleanSupplier;
import me.aap.utils.function.Consumer;
import me.aap.utils.function.IntSupplier;
import me.aap.utils.log.Log;
import me.aap.utils.misc.ChangeableCondition;
import me.aap.utils.pref.PrefCondition;
import me.aap.utils.pref.PrefUtils;
import me.aap.utils.pref.PreferenceSet;
import me.aap.utils.pref.PreferenceStore;
import me.aap.utils.pref.PreferenceStore.Pref;
import me.aap.utils.pref.PreferenceView;
import me.aap.utils.pref.PreferenceViewAdapter;
import me.aap.utils.ui.UiUtils;
import me.aap.utils.ui.fragment.FilePickerFragment;
import me.aap.utils.vfs.local.LocalFileSystem;

/**
 * @author Andrey Pavlenko
 */
public class SettingsFragment extends MainActivityFragment
		implements MainActivityListener, PreferenceStore.Listener {
	private PreferenceViewAdapter adapter;

	@Override
	public int getFragmentId() {
		return R.id.settings_fragment;
	}

	@Override
	public CharSequence getTitle() {
		if (adapter != null) {
			var set = adapter.getPreferenceSet();
			if (set.getParent() != null) {
				var o = set.get();
				return (o.ctitle != null) ? o.ctitle : getResources().getString(o.title);
			}
		}
		return "Uzman ayarları"; // günlük ayarlar Ayarlar sayfasında; burada yalnız ses motoru, video, altyazı ve eklentiler
	}

	@Nullable
	@Override
	public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
													 @Nullable Bundle savedInstanceState) {
		// başlık öbür sayfalar gibi üstte (yalnız burada altta, araç çubuğunda yazıyordu)
		Context ctx = inflater.getContext();
		android.widget.LinearLayout page = new android.widget.LinearLayout(ctx);
		page.setOrientation(android.widget.LinearLayout.VERTICAL);
		float d = ctx.getResources().getDisplayMetrics().density;
		int side = Math.round(me.aap.fermata.ui.view.YoldaStyle.side(ctx) * d);
		head = new android.widget.FrameLayout(ctx);
		head.setPadding(side, Math.round(me.aap.fermata.ui.view.YoldaStyle.top(ctx) * d), side, Math.round(8 * d));
		page.addView(head, new android.widget.LinearLayout.LayoutParams(-1, -2));
		page.addView(inflater.inflate(me.aap.utils.R.layout.pref_list_view, page, false),
				new android.widget.LinearLayout.LayoutParams(-1, 0, 1f));
		headText = null;
		updateHead();
		return page;
	}

	private android.widget.FrameLayout head;
	private String headText;

	/** Sayfa başlığı: açık bölümün adı. */
	private void updateHead() {
		if ((head == null) || !isAdded()) return;
		String s = String.valueOf(getTitle());
		if (s.equals(headText)) return;
		headText = s;
		head.removeAllViews();
		head.addView(me.aap.fermata.ui.view.YoldaKit.header(head.getContext(), s, null), new android.widget.FrameLayout.LayoutParams(-1, -2));
	}

	@Override
	public ToolBarView.Mediator getToolBarMediator() {
		return ToolBarView.Mediator.Invisible.instance; // çubukta yalnız ad vardı
	}

	@Override
	public void onSaveInstanceState(@NonNull Bundle outState) {
		if (adapter != null) outState.putInt("id", adapter.getPreferenceSet().getId());
	}

	@Override
	public void onViewCreated(@NonNull View view, @Nullable Bundle state) {
		super.onViewCreated(view, state);
		MainActivityDelegate.getActivityDelegate(requireContext()).onSuccess(a -> {
			adapter = createAdapter(a);
			a.addBroadcastListener(this);
			a.getPrefs().addBroadcastListener(this);

			RecyclerView listView = view.findViewById(me.aap.utils.R.id.prefs_list_view);
			listView.setHasFixedSize(true);
			int side = Math.round(me.aap.fermata.ui.view.YoldaStyle.side(requireContext()) * getResources().getDisplayMetrics().density);
			listView.setPadding(side, 0, side, side); // satırlar ekran kenarına yapışmasın, başlıkla aynı hizada başlasın
			listView.setClipToPadding(false);
			listView.setLayoutManager(new LinearLayoutManager(getContext()));
			me.aap.fermata.ui.view.YoldaPane.rows(listView);
			listView.setAdapter(adapter);

			if (state != null) {
				PreferenceSet p = adapter.getPreferenceSet().find(state.getInt("id", ID_NULL));
				if (p != null) adapter.setPreferenceSet(p);
			}
			updateHead();
		});
	}

	@Override
	public void onDestroyView() {
		MainActivityDelegate.getActivityDelegate(requireContext()).onSuccess(this::cleanUp);
		super.onDestroyView();
	}

	private void cleanUp(MainActivityDelegate a) {
		a.removeBroadcastListener(this);
		a.getPrefs().removeBroadcastListener(this);
		FermataApplication.get().getAddonManager()
				.removeBroadcastListeners(l -> l instanceof AddonPrefsBuilder);
		if (adapter != null) adapter.onDestroy();
		adapter = null;
	}

	@Override
	public void onActivityEvent(MainActivityDelegate a, long e) {
		if (e == ACTIVITY_DESTROY) cleanUp(a);
	}

	@Override
	public void onPreferenceChanged(PreferenceStore store, List<Pref<?>> prefs) {
		MainActivityDelegate.getActivityDelegate(requireContext()).onSuccess(a -> {
			if (adapter == null) return;
			if (MainActivityPrefs.hasTextIconSizePref(a, prefs)) adapter.setSize(a.getTextIconSize());
		});
	}

	@Override
	public boolean isRootPage() {
		return (adapter == null) || (adapter.getPreferenceSet().getParent() == null);
	}

	@Override
	public boolean onBackPressed() {
		if (adapter == null) return false;
		PreferenceSet p = adapter.getPreferenceSet().getParent();
		if (p == null) return false;
		adapter.setPreferenceSet(p);
		return true;
	}

	public static void addDelayPrefs(PreferenceSet set, PreferenceStore store,
																	 Pref<IntSupplier> pref,
																	 @StringRes int title, ChangeableCondition visibility) {
		set.addIntPref(o -> {
			o.store = store;
			o.pref = pref;
			o.title = title;
			o.seekMin = -5000;
			o.seekMax = 5000;
			o.seekScale = 50;
			o.ems = 3;
			o.visibility = visibility;
		});
	}

	public static void addSubSizePrefs(PreferenceSet set, PreferenceStore store,
																		 ChangeableCondition visibility) {
		if (store instanceof MediaLib.PlayableItem p && !p.isVideo()) return;
		set.addFloatPref(o -> {
			o.store = store;
			o.pref = SUB_SIZE;
			o.title = R.string.subtitles_size;
			o.scale = 0.05f;
			o.seekMin = 10;
			o.seekMax = 40;
			o.visibility = visibility;
		});
	}

	public static void addAudioPrefs(PreferenceSet set, PreferenceStore store, boolean isCar) {
		addDelayPrefs(set, store, MediaLibPrefs.AUDIO_DELAY, R.string.audio_delay, null);

		if (BuildConfig.AUTO) {
			addDelayPrefs(set, store, MediaLibPrefs.AUDIO_DELAY_AA, R.string.audio_delay_aa, null);
		}

		if (!isCar) {
			set.addStringPref(o -> {
				Locale locale = Locale.getDefault();
				o.store = store;
				o.pref = MediaLibPrefs.AUDIO_LANG;
				o.title = R.string.preferred_audio_lang;
				o.stringHint = locale.getLanguage() + ' ' + locale.getISO3Language();
			});
			set.addStringPref(o -> {
				o.store = store;
				o.pref = MediaLibPrefs.AUDIO_KEY;
				o.title = R.string.preferred_audio_key;
				o.stringHint = "studio1 studio2 default";
			});
		}
	}

	public static void addSubtitlePrefs(Context ctx, PreferenceSet set, PreferenceStore store,
																			boolean isCar) {
		set.addBooleanPref(o -> {
			o.store = store;
			o.pref = MediaLibPrefs.SUB_ENABLED;
			o.title = R.string.display_subtitles;
		});

		var enabled = PrefCondition.create(store, MediaLibPrefs.SUB_ENABLED);
		addAutoSubPrefs(ctx, set, store, enabled.copy(), true);
		addDelayPrefs(set, store, MediaLibPrefs.SUB_DELAY, R.string.subtitle_delay, enabled.copy());
		addSubSizePrefs(set, store, enabled.copy());

		if (!isCar) {
			set.addStringPref(o -> {
				o.store = store;
				o.pref = MediaLibPrefs.SUB_LANG;
				o.title = R.string.preferred_sub_lang;
				o.stringHint = SUB_LANG.getDefaultValue().get();
				o.visibility = enabled.copy();
			});
			set.addStringPref(o -> {
				o.store = store;
				o.pref = MediaLibPrefs.SUB_KEY;
				o.title = R.string.preferred_sub_key;
				o.stringHint = "full, forced";
				o.visibility = enabled.copy();
			});
		}
	}

	public static void addAutoSubPrefs(Context ctx, PreferenceSet set, PreferenceStore ps,
																		 ChangeableCondition cond, boolean isGlobalSettings) {
		var subGen = FermataApplication.get().getAddonManager().getAddon(SubGenAddon.class);
		if (subGen == null) return;

		var subGenSet = set.subSet(o -> {
			o.title = R.string.subtitles_auto;
			o.visibility = cond;
			if (!isGlobalSettings) o.icon = R.drawable.subgen;
		});
		subGenSet.addBooleanPref(o -> {
			o.store = ps;
			o.title = R.string.enable;
			o.pref = SubGenAddon.ENABLED;
		});
		subGen.contributeSettings(ctx, ps, subGenSet, PrefCondition.create(ps, SubGenAddon.ENABLED),
				false);
	}

	private PreferenceViewAdapter createAdapter(MainActivityDelegate a) {
		MediaLibPrefs mediaPrefs = a.getMediaServiceBinder().getLib().getPrefs();
		boolean isCar = a.isCarActivityNotMirror();
		PreferenceSet set = new PreferenceSet();
		PreferenceSet sub1;
		PreferenceSet sub2;

		PrefCondition<BooleanSupplier> exoCond =
				PrefCondition.create(mediaPrefs, MediaLibPrefs.EXO_ENABLED);
		PrefCondition<BooleanSupplier> vlcCond =
				PrefCondition.create(mediaPrefs, MediaLibPrefs.VLC_ENABLED);
		Consumer<PreferenceView.ListOpts> initList = o -> {
			if (o.visibility == null) o.visibility = exoCond.or(vlcCond);

			o.values =
					new int[]{R.string.engine_mp_name, R.string.engine_exo_name, R.string.engine_vlc_name};
			o.valuesMap = new int[]{MEDIA_ENG_MP, MEDIA_ENG_EXO, MEDIA_ENG_VLC};
			o.valuesFilter = i -> {
				if (i == 1) return exoCond.get();
				if (i == 2) return vlcCond.get();
				return true;
			};
		};
		sub1 = set.subSet(o -> o.title = R.string.engine_prefs);
		sub1.addBooleanPref(o -> {
			o.store = mediaPrefs;
			o.removeDefault = false;
			o.pref = MediaLibPrefs.EXO_ENABLED;
			o.title = R.string.enable_exoplayer;
		});
		sub1.addBooleanPref(o -> {
			o.store = mediaPrefs;
			o.removeDefault = false;
			o.pref = MediaLibPrefs.VLC_ENABLED;
			o.title = R.string.enable_vlcplayer;
		});
		sub1.addListPref(o -> {
			o.store = mediaPrefs;
			o.removeDefault = false;
			o.pref = MediaLibPrefs.AUDIO_ENGINE;
			o.title = R.string.preferred_audio_engine;
			o.subtitle = R.string.string_format;
			o.formatSubtitle = true;
			o.initList = initList;
		});
		sub1.addListPref(o -> {
			o.store = mediaPrefs;
			o.removeDefault = false;
			o.pref = MediaLibPrefs.VIDEO_ENGINE;
			o.title = R.string.preferred_video_engine;
			o.subtitle = R.string.string_format;
			o.formatSubtitle = true;
			o.initList = initList;
		});
		sub1.addListPref(o -> {
			o.store = mediaPrefs;
			o.removeDefault = false;
			o.pref = MediaLibPrefs.MEDIA_SCANNER;
			o.title = R.string.preferred_media_scanner;
			o.subtitle = R.string.string_format;
			o.formatSubtitle = true;
			o.visibility = vlcCond;
			o.values = new int[]{R.string.preferred_media_scanner_default,
					R.string.preferred_media_scanner_system, R.string.engine_vlc_name};
			o.valuesMap = new int[]{MEDIA_SCANNER_DEFAULT, MEDIA_SCANNER_SYSTEM, MEDIA_SCANNER_VLC};
		});

		sub1 = set.subSet(o -> o.title = R.string.video_settings);
		sub1.addListPref(o -> {
			o.store = mediaPrefs;
			o.pref = MediaLibPrefs.VIDEO_SCALE;
			o.title = R.string.video_scaling;
			o.subtitle = R.string.string_format;
			o.formatSubtitle = true;
			o.values = new int[]{R.string.video_scaling_best, R.string.video_scaling_fill,
					R.string.video_scaling_orig, R.string.video_scaling_4, R.string.video_scaling_16};
		});
		sub1.addListPref(o -> {
			o.store = mediaPrefs;
			o.pref = MediaLibPrefs.HW_ACCEL;
			o.title = R.string.hw_accel;
			o.subtitle = R.string.string_format;
			o.formatSubtitle = true;
			o.values =
					new int[]{R.string.hw_accel_auto, R.string.hw_accel_full, R.string.hw_accel_decoding,
							R.string.hw_accel_disabled};
			o.visibility = vlcCond;
		});
		sub1.addListPref(o -> {
			o.store = a.getPrefs();
			o.pref = MainActivityPrefs.CLOCK_POS;
			o.title = R.string.clock_pos;
			o.subtitle = R.string.string_format;
			o.formatSubtitle = true;
			o.values =
					new int[]{R.string.clock_pos_none, R.string.clock_pos_left, R.string.clock_pos_right,
							R.string.clock_pos_center};
		});
		sub1.addBooleanPref(o -> {
			o.store = a.getPrefs();
			o.pref = MainActivityPrefs.SYS_BARS_ON_VIDEO_TOUCH;
			o.title = R.string.sys_bars_on_video_touch;
		});
		sub1.addBooleanPref(o -> {
			o.store = a.getPrefs();
			o.pref = MainActivityPrefs.LANDSCAPE_VIDEO;
			o.title = R.string.play_video_landscape;
		});
		sub1.addBooleanPref(o -> {
			o.store = a.getPrefs();
			o.pref = MainActivityPrefs.CHANGE_BRIGHTNESS;
			o.title = R.string.change_brightness;
		});
		sub1.addIntPref(o -> {
			o.store = a.getPrefs();
			o.pref = MainActivityPrefs.BRIGHTNESS;
			o.title = R.string.video_brightness;
			o.subtitle = R.string.change_brightness_sub;
			o.seekMin = 0;
			o.seekMax = 255;
			o.visibility = PrefCondition.create(a.getPrefs(), MainActivityPrefs.CHANGE_BRIGHTNESS);
		});

		sub2 = sub1.subSet(o -> {
			o.title = R.string.audio;
			o.visibility = vlcCond;
		});
		addAudioPrefs(sub2, mediaPrefs, isCar);

		sub1.addIntPref(o -> {
			o.store = mediaPrefs;
			o.pref = MediaPrefs.WATCHED_THRESHOLD;
			o.title = R.string.watched_threshold;
			o.subtitle = R.string.watched_threshold_sub;
			o.seekMin = 0;
			o.seekMax = 100;
			o.seekScale = 5;
		});

		sub1 = set.subSet(o -> o.title = R.string.subtitles);
		addSubtitlePrefs(a.getContext(), sub1, mediaPrefs, isCar);

		addAddons(set);

		return new PreferenceViewAdapter(set) {
			@Override
			public void setPreferenceSet(PreferenceSet set) {
				super.setPreferenceSet(set);
				App.get().getHandler().post(SettingsFragment.this::updateHead);
				a.fireBroadcastEvent(FRAGMENT_CONTENT_CHANGED);
			}
		};
	}

	private void addAddons(PreferenceSet set) {
		AddonManager amgr = FermataApplication.get().getAddonManager();
		PreferenceSet sub = set.subSet(o -> o.title = R.string.addons);
		PreferenceStore store = FermataApplication.get().getPreferenceStore();

		for (AddonInfo addon : BuildConfig.ADDONS) {
			if (!addon.hasSettings) continue;
			AddonPrefsBuilder b = new AddonPrefsBuilder(amgr, addon, store);
			PreferenceSet sub1 = sub.subSet(b);
			sub1.configure(b::configure);
		}
	}

	static void exportPrefs(MainActivityDelegate a) {
		SimpleDateFormat fmt = new SimpleDateFormat("ddMMyy", Locale.getDefault());
		String pattern = "Yolda_ayarlar_" + fmt.format(new Date());

		if (Utils.isSafSupported(a)) {
			a.startActivityForResult(() -> new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE))
					.onCompletion((d, err) -> {
						Context ctx = a.getContext();

						if (err != null) {
							UiUtils.showAlert(ctx, ctx.getString(R.string.export_prefs_failed, err));
							return;
						}

						if (d == null) return;
						Uri uri = d.getData();
						if (uri == null) return;

						try {
							DocumentFile dir = DocumentFile.fromTreeUri(ctx, uri);
							if (dir == null) return;

							File prefsDir = PrefUtils.getSharedPrefsFile(ctx, "fermata").getParentFile();
							File[] files = (prefsDir == null) ? null :
									prefsDir.listFiles(n -> !n.getName().equals("image-cache.xml"));

							if ((files == null) || (files.length == 0)) {
								UiUtils.showAlert(ctx, R.string.prefs_not_found);
								return;
							}

							String name = pattern + ".zip";
							for (int i = 1; dir.findFile(name) != null; i++) name = pattern + '_' + i + ".zip";
							DocumentFile f = dir.createFile("application/zip", name);

							if (f == null) {
								UiUtils.showAlert(ctx,
										ctx.getString(R.string.export_prefs_failed, "Failed to create file"));
							} else {
								try (OutputStream os = ctx.getContentResolver().openOutputStream(f.getUri())) {
									exportPrefs(a, os, name);
								}
							}
						} catch (Exception ex) {
							Log.e(ex, "Failed to export preferences");
							UiUtils.showAlert(ctx, ctx.getString(R.string.export_prefs_failed, ex));
						}
					});
		} else {
			if (!(a.showFragment(me.aap.utils.R.id.file_picker) instanceof FilePickerFragment pick))
				return;
			pick.setMode((byte) (FilePickerFragment.FOLDER | FilePickerFragment.WRITABLE));
			pick.setFileSystem(LocalFileSystem.getInstance());
			pick.setFileConsumer(res -> {
				YoldaMenuFragment.open(a, YoldaMenuFragment.ABOUT);
				if (res == null) return;
				File dir = res.getLocalFile();
				if (dir == null) return;
				try {
					String name = pattern + ".zip";
					File f = new File(dir, name);
					for (int i = 1; f.exists(); i++) {
						name = pattern + '_' + i + ".zip";
						f = new File(dir, name);
					}
					try (OutputStream os = new FileOutputStream(f)) {
						exportPrefs(a, os, name);
					}
				} catch (Exception ex) {
					Context ctx = a.getContext();
					Log.e(ex, "Failed to export preferences");
					UiUtils.showAlert(ctx, ctx.getString(R.string.export_prefs_failed, ex));
				}
			});
		}
	}

	private static void exportPrefs(MainActivityDelegate a, OutputStream os, String fileName)
			throws IOException {
		Context ctx = a.getContext();
		File prefsDir = PrefUtils.getSharedPrefsFile(ctx, "fermata").getParentFile();
		File[] files = (prefsDir == null) ? null :
				prefsDir.listFiles(n -> !n.getName().equals("image-cache" + ".xml"));

		if ((files == null) || (files.length == 0)) {
			UiUtils.showAlert(ctx, R.string.prefs_not_found);
			return;
		}

		List<String> names = new ArrayList<>(files.length);

		for (File pf : files) {
			String n = pf.getName();
			if (n.endsWith(".xml")) names.add(n.substring(0, n.length() - 4));
		}

		try (ZipOutputStream zos = (SDK_INT >= N) ? new ZipOutputStream(os, UTF_8) :
				new ZipOutputStream(os)) {
			// Yolda: API anahtarları (Gemini, TomTom) yedek dosyasına yazılmaz, yalnız telefonda kalır
			List<String> plain = new ArrayList<>(names.size());
			for (String n : names) {
				if (!YoldaBackup.needsSanitize(n)) {
					plain.add(n);
					continue;
				}
				File pf = PrefUtils.getSharedPrefsFile(ctx, n);
				if (!pf.isFile()) continue;
				java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream();
				try (InputStream in = new FileInputStream(pf)) {
					byte[] buf = new byte[8192];
					for (int r; (r = in.read(buf)) > 0; ) bo.write(buf, 0, r);
				}
				String xml = bo.toString("UTF-8");
				zos.putNextEntry(new java.util.zip.ZipEntry(n + ".xml"));
				zos.write(YoldaBackup.sanitize(xml).getBytes(UTF_8));
				zos.closeEntry();
			}
			PrefUtils.exportSharedPrefs(ctx, plain, zos);
			UiUtils.showInfo(ctx, ctx.getString(R.string.export_prefs_ok, fileName));
		}
	}

	static void importPrefs(MainActivityDelegate a) {
		if (Utils.isSafSupported(a)) {
			a.startActivityForResult(
							() -> new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("application/zip"))
					.onCompletion((d, err) -> {
						Context ctx = a.getContext();

						if (err != null) {
							UiUtils.showAlert(ctx, ctx.getString(R.string.import_prefs_failed, err));
							return;
						}

						if (d == null) return;
						Uri uri = d.getData();
						if (uri == null) return;

						try {
							DocumentFile f = DocumentFile.fromSingleUri(ctx, uri);
							if (f == null) return;

							try (InputStream is = ctx.getContentResolver().openInputStream(f.getUri())) {
								importPrefs(a, is);
							}
						} catch (Exception ex) {
							Log.e(ex, "Failed to import preferences");
							UiUtils.showAlert(ctx, ctx.getString(R.string.import_prefs_failed, ex));
						}
					});
		} else {
			if (!(a.showFragment(me.aap.utils.R.id.file_picker) instanceof FilePickerFragment pick))
				return;
			pick.setMode(FilePickerFragment.FILE);
			pick.setPattern(Pattern.compile(".+\\.zip"));
			pick.setFileSystem(LocalFileSystem.getInstance());
			pick.setFileConsumer(res -> {
				YoldaMenuFragment.open(a, YoldaMenuFragment.ABOUT);
				if (res == null) return;
				File f = res.getLocalFile();
				if (f == null) return;
				try (InputStream is = new FileInputStream(f)) {
					importPrefs(a, is);
				} catch (Exception ex) {
					Context ctx = a.getContext();
					Log.e(ex, "Failed to import preferences");
					UiUtils.showAlert(ctx, ctx.getString(R.string.import_prefs_failed, ex));
				}
			});
		}
	}

	private static void importPrefs(MainActivityDelegate a, InputStream is) throws IOException {
		Context ctx = a.getContext();

		try (ZipInputStream zis = (SDK_INT >= N) ? new ZipInputStream(is, UTF_8) :
				new ZipInputStream(is)) {
			var keys = YoldaBackup.keepSecrets(ctx); // yedekte anahtar yok: telefondakiler silinmesin
			PrefUtils.importSharedPrefs(ctx, zis);
			YoldaBackup.restoreSecrets(ctx, keys);
		}

		UiUtils.showInfo(ctx, ctx.getString(R.string.import_prefs_ok)).thenRun(() -> {
			App.get().getHandler().postDelayed(() -> System.exit(0), 1000);
			if (ctx instanceof Activity) ((Activity) ctx).finishAffinity();
			else System.exit(0);
		});
	}

	private final class AddonPrefsBuilder
			implements Consumer<PreferenceView.Opts>, AddonManager.Listener {
		private final AddonManager amgr;
		private final AddonInfo info;
		private final PreferenceStore store;
		private PreferenceSet set;

		public AddonPrefsBuilder(AddonManager amgr, AddonInfo info, PreferenceStore store) {
			this.amgr = amgr;
			this.info = info;
			this.store = store;
			amgr.addBroadcastListener(this);
		}

		void configure(PreferenceSet set) {
			this.set = set;

			set.addBooleanPref(o -> {
				o.title = R.string.enable;
				o.pref = info.enabledPref;
				o.store = store;
			});

			FermataAddon a = amgr.getAddon(info.className);

			if (a != null) {
				ChangeableCondition cond = PrefCondition.create(store, info.enabledPref);
				a.contributeSettings(getContext(), store, set, cond);
			}
		}

		@Override
		public void accept(PreferenceView.Opts o) {
			o.title = info.addonName;
			o.icon = info.icon;
		}

		@Override
		public void onAddonChanged(AddonManager mgr, AddonInfo info, boolean installed) {
			if (set != null) set.configure(this::configure);
		}
	}
}
