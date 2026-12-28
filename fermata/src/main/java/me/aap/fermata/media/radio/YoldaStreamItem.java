package me.aap.fermata.media.radio;

import static me.aap.utils.async.Completed.completed;
import static me.aap.utils.async.Completed.completedNull;

import android.net.Uri;
import android.support.v4.media.MediaMetadataCompat;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import me.aap.fermata.media.engine.MetadataBuilder;
import me.aap.fermata.media.lib.ExtRoot;
import me.aap.fermata.media.lib.MediaLib;
import me.aap.fermata.media.lib.MediaLib.PlayableItem;
import me.aap.fermata.media.lib.PlayableItemBase;
import me.aap.utils.async.FutureSupplier;
import me.aap.utils.resource.Rid;
import me.aap.utils.vfs.generic.GenericFileSystem;

/**
 * Adresi bilinen canlı ses akışı (internet radyosu): radyo dizininden bulunan ya da kullanıcının eklediği
 * istasyon. Video değildir; "Şimdi çalıyor" ekranında istasyon logosuyla görünür.
 */
public class YoldaStreamItem extends PlayableItemBase {
	private final String name;
	private final String url;
	@Nullable
	private final String logo;
	@Nullable
	private final String tags;
	/** Televizyon yayını mı (yedek adresle açılan kanal). */
	private boolean video;
	/** Sonu olan içerik: telefondaki video ya da podcast bölümü. Yayın değildir; süresi vardır, sarılır. */
	private boolean file;
	/** Dosyanın süresi (ms); bilinmiyorsa 0. */
	private long dur;

	private YoldaStreamItem(MediaLib lib, String url, String name, @Nullable String logo, @Nullable String tags) {
		super("yolda-stream://" + Integer.toHexString(url.hashCode()), root(lib),
				GenericFileSystem.getInstance().create(Rid.create(Uri.parse(url))));
		this.name = name;
		this.url = url;
		this.logo = logo;
		this.tags = tags;
	}

	@Nullable
	public String getTags() {
		return tags;
	}

	private static ExtRoot root;

	private static synchronized ExtRoot root(MediaLib lib) {
		if (root == null) root = new ExtRoot("radio_root", lib);
		return root;
	}

	public static YoldaStreamItem create(MediaLib lib, String url, String name, @Nullable String logo,
																			 @Nullable String tags) {
		return new YoldaStreamItem(lib, url, name, logo, tags);
	}

	/** Televizyon kanalının yedek adresi için video akışı. */
	public static YoldaStreamItem createVideo(MediaLib lib, String url, String name) {
		YoldaStreamItem i = new YoldaStreamItem(lib, url, name, null, "TV");
		i.video = true;
		return i;
	}

	/** Telefondaki video ya da podcast bölümü: ilerlemesi görünür, sarılır, kaldığı yerden sürer. */
	public static YoldaStreamItem createFile(MediaLib lib, String url, String name, boolean video, @Nullable String logo,
																					 @Nullable String tags, long durMs) {
		YoldaStreamItem i = new YoldaStreamItem(lib, url, name, logo, tags);
		i.video = video;
		i.file = true;
		i.dur = Math.max(0, durMs);
		return i;
	}

	/** Adres telefondaki bir dosyanın mı. */
	public static boolean isLocal(@Nullable String url) {
		return (url != null) && (url.startsWith("content://") || url.startsWith("file://"));
	}

	public boolean isFile() {
		return file;
	}

	public boolean isLocalVideo() {
		return file && video && isLocal(url);
	}

	@NonNull
	@Override
	public String getName() {
		return name;
	}

	/** Yayın adresi (favorilere kaydetmek için). */
	public String getStreamUrl() {
		return url;
	}

	@Nullable
	public String getLogo() {
		return logo;
	}

	@NonNull
	@Override
	protected FutureSupplier<MediaMetadataCompat> loadMeta() {
		if (file && (dur <= 0) && isLocal(url)) { // süresi bilinmeden açıldı (geçmişten): dosyanın kendisinden
			android.content.Context ctx = getLib().getContext();
			me.aap.utils.function.CheckedSupplier<Long, Throwable> job = () -> lengthOf(ctx, url);
			return me.aap.utils.app.App.get().execute(job).main().then(d -> {
				dur = d;
				return buildMeta(new MetadataBuilder());
			});
		}
		return buildMeta(new MetadataBuilder());
	}

	private static long lengthOf(android.content.Context ctx, String url) {
		android.media.MediaMetadataRetriever r = new android.media.MediaMetadataRetriever();
		try {
			r.setDataSource(ctx, Uri.parse(url));
			String s = r.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_DURATION);
			return (s == null) ? 0 : Long.parseLong(s);
		} catch (Throwable ex) {
			return 0;
		} finally {
			try {
				r.release();
			} catch (Throwable ignore) {
			}
		}
	}

	@NonNull
	@Override
	protected FutureSupplier<MediaMetadataCompat> buildMeta(MetadataBuilder meta) {
		meta.putString(MediaMetadataCompat.METADATA_KEY_TITLE, name);
		meta.putString(MediaMetadataCompat.METADATA_KEY_ARTIST, (tags != null) ? tags : "Radyo");
		if (logo != null) meta.setImageUri(logo);
		if (dur > 0) meta.putLong(MediaMetadataCompat.METADATA_KEY_DURATION, dur);
		return completed(meta.build());
	}

	@NonNull
	@Override
	protected FutureSupplier<String> buildSubtitle() {
		return completed((tags != null) && !tags.isEmpty() ? tags : "İnternet radyosu");
	}

	@NonNull
	@Override
	public FutureSupplier<PlayableItem> getNextPlayable() {
		return completedNull();
	}

	@NonNull
	@Override
	public FutureSupplier<PlayableItem> getPrevPlayable() {
		return completedNull();
	}

	@Override
	public boolean isVideo() {
		return video;
	}

	@Override
	public boolean isStream() {
		return !file;
	}

	@Override
	public boolean isExternal() {
		return true;
	}

	@Override
	public boolean isSeekable() {
		return file;
	}

	@Override
	public String getOrigId() {
		return getId();
	}
}
