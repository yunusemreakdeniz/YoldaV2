package me.aap.fermata.media.yt;

import static me.aap.utils.async.Completed.completed;
import static me.aap.utils.async.Completed.completedNull;

import android.net.Uri;
import android.support.v4.media.MediaMetadataCompat;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;

import me.aap.fermata.media.engine.MetadataBuilder;
import me.aap.fermata.media.lib.ExtRoot;
import me.aap.fermata.media.lib.MediaLib;
import me.aap.fermata.media.lib.MediaLib.PlayableItem;
import me.aap.fermata.media.lib.PlayableItemBase;
import me.aap.utils.async.FutureSupplier;
import me.aap.utils.resource.Rid;
import me.aap.utils.vfs.generic.GenericFileSystem;

/**
 * Yolda Müzik'te çalan şarkı. Sıradaki / önceki şarkı ihtiyaç anında çözülür, böylece liste kendiliğinden
 * devam eder; akış adresleri birkaç saat geçerli olduğundan önceden hepsi alınmaz.
 */
public class YtMusicItem extends PlayableItemBase {
	private final List<YtMusic.Track> queue;
	private final int index;
	private final YtMusic.Track track;
	private final YtMusic.Stream stream;

	private YtMusicItem(MediaLib lib, List<YtMusic.Track> queue, int index, YtMusic.Stream stream) {
		super("ytm://" + queue.get(index).id(), root(lib),
				GenericFileSystem.getInstance().create(Rid.create(Uri.parse(stream.url()))));
		this.queue = queue;
		this.index = index;
		this.track = queue.get(index);
		this.stream = stream;
	}

	private static ExtRoot root;

	private static synchronized ExtRoot root(MediaLib lib) {
		if (root == null) root = new ExtRoot("ytm_root", lib);
		return root;
	}

	/** Listedeki şarkının akışını bulup çalınabilir öğe yapar. */
	public static FutureSupplier<PlayableItem> create(MediaLib lib, List<YtMusic.Track> list, int index) {
		if ((index < 0) || (index >= list.size())) return completedNull();
		// sıra canlıdır (kumandadan şarkı eklenir, yeri değişir): değiştirilemeyen liste kopyalanır
		List<YtMusic.Track> queue = (list instanceof java.util.ArrayList) ? list : new java.util.ArrayList<>(list);
		return YtMusic.resolve(queue.get(index)).main().map(s -> {
			// sıradaki şarkının akışını biraz sonra önceden bul: şarkı bitince beklemeden geçilir
			me.aap.utils.app.App.get().getHandler().postDelayed(() -> {
				int n = me.aap.fermata.ui.fragment.YoldaLoop.nextIndex(queue, index);
				if ((n < queue.size()) && (n != index)) YtMusic.prefetch(queue.get(n));
			}, 4000);
			return new YtMusicItem(lib, queue, index, s);
		});
	}

	public YtMusic.Track getTrack() {
		return track;
	}

	/**
	 * Çalınan liste. Canlıdır: telefon kumandasındaki "Sıraya ekle", yer değiştirme ve çıkarma bunu değiştirir (önceden
	 * değiştirilemez görünümdü, bu düğmeler doğrudan çalan şarkıda "Sıra değiştirilemedi" diyordu).
	 */
	public List<YtMusic.Track> getQueue() {
		return queue;
	}

	public int getIndex() {
		return index;
	}

	@NonNull
	@Override
	public String getName() {
		return track.title();
	}

	@Nullable
	@Override
	public String getUserAgent() {
		return stream.userAgent();
	}

	@NonNull
	@Override
	protected FutureSupplier<MediaMetadataCompat> loadMeta() {
		return buildMeta(new MetadataBuilder());
	}

	@NonNull
	@Override
	protected FutureSupplier<MediaMetadataCompat> buildMeta(MetadataBuilder meta) {
		meta.putString(MediaMetadataCompat.METADATA_KEY_TITLE, track.title());
		if (track.artist() != null) meta.putString(MediaMetadataCompat.METADATA_KEY_ARTIST, track.artist());
		long d = (stream.durationSec() > 0) ? stream.durationSec() : track.durationSec();
		if (d > 0) meta.putLong(MediaMetadataCompat.METADATA_KEY_DURATION, d * 1000);
		String img = (stream.thumb() != null) ? stream.thumb() : track.thumb();
		if (img != null) meta.setImageUri(img);
		return completed(meta.build());
	}

	@NonNull
	@Override
	protected FutureSupplier<String> buildSubtitle() {
		return completed((track.artist() != null) ? track.artist() : "");
	}

	@NonNull
	@Override
	public FutureSupplier<PlayableItem> getNextPlayable() {
		int n = me.aap.fermata.ui.fragment.YoldaLoop.nextIndex(queue, index); // liste döngüsünde sondan başa döner
		if (n < queue.size()) return createSkipping(getLib(), queue, n, 1);
		// Liste bitti (ör. favoriden tek şarkı): YouTube Music'teki gibi aynı sanatçı / benzer şarkılarla sürer
		return YtMusic.search(related(track)).main().ifFail(err -> null).<PlayableItem>then(l -> {
			List<YtMusic.Track> nq = extend(queue, l);
			me.aap.fermata.ui.fragment.YoldaLoop.extended(nq, queue.size());
			if (nq.size() > index + 1) return createSkipping(getLib(), nq, index + 1, 1);
			// internet yok, liste indirilmiş: başa dönüp çalmayı sürdürür
			return YtOffline.has(queue.get(0)) ? createSkipping(getLib(), queue, 0, 1) : completedNull();
		});
	}

	/** Benzer şarkı araması: sanatçı varsa onun şarkıları, yoksa şarkının adı. */
	public static String related(YtMusic.Track t) {
		String a = t.artist();
		return ((a != null) && !a.isEmpty()) ? a : t.title();
	}

	/** Listeye olmayan şarkıları ekler (yeni liste döner; eskisi değişmez). */
	public static List<YtMusic.Track> extend(List<YtMusic.Track> q, @Nullable List<YtMusic.Track> more) {
		List<YtMusic.Track> nq = new java.util.ArrayList<>(q);
		if (more == null) return nq;
		java.util.Set<String> ids = new java.util.HashSet<>();
		for (YtMusic.Track t : nq) ids.add(t.id());
		for (YtMusic.Track t : more) if (ids.add(t.id())) nq.add(t);
		return nq;
	}

	@NonNull
	@Override
	public FutureSupplier<PlayableItem> getPrevPlayable() {
		return createSkipping(getLib(), queue, index - 1, -1);
	}

	/**
	 * Şarkı açılamazsa (kaldırılmış, bölgede yok vb.) liste durmasın: aynı yönde en çok 3 şarkı denenir.
	 */
	public static FutureSupplier<PlayableItem> createSkipping(MediaLib lib, List<YtMusic.Track> queue, int index, int dir) {
		me.aap.utils.async.Promise<PlayableItem> p = new me.aap.utils.async.Promise<>();
		step(lib, queue, index, dir, 3, p);
		return p;
	}

	private static void step(MediaLib lib, List<YtMusic.Track> q, int idx, int dir, int tries,
													 me.aap.utils.async.Promise<PlayableItem> p) {
		if ((idx < 0) || (idx >= q.size()) || (tries <= 0)) {
			p.complete(null);
			return;
		}
		create(lib, q, idx).onCompletion((it, err) -> {
			if (it != null) {
				p.complete(it);
				return;
			}
			me.aap.fermata.ui.fragment.YoldaLog.add("Müzik: \"" + q.get(idx).title() + "\" açılamadı, "
					+ ((tries > 1) ? "atlanıyor" : "vazgeçildi") + ((err != null) ? (" (" + err.getClass().getSimpleName() + ")") : ""));
			step(lib, q, idx + dir, dir, tries - 1, p);
		});
	}

	@Override
	public boolean isVideo() {
		return false;
	}

	@Override
	public boolean isExternal() {
		return true;
	}

	@Override
	public boolean isSeekable() {
		return true;
	}

	@Override
	public String getOrigId() {
		return getId();
	}
}
