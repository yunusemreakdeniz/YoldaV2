package me.aap.fermata.ui.view;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.SystemClock;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import me.aap.fermata.R;
import me.aap.fermata.media.yt.YtMusic;
import me.aap.fermata.media.yt.YtOffline;
import me.aap.fermata.ui.fragment.MusicFragment;

/**
 * Şarkı indirme düğmesi: ok (indir), halka (iniyor; dokununca vazgeçer), onay işareti (indi; iki kez dokununca siler).
 */
public final class YoldaDownloadButton extends androidx.appcompat.widget.AppCompatImageView implements YtOffline.Listener {
	private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final int accent;
	@Nullable
	private YtMusic.Track track;
	private int percent = -1;
	private long askedAt;

	public YoldaDownloadButton(Context ctx) {
		super(ctx);
		accent = YoldaStyle.current(ctx).accent | 0xFF000000;
		float d = getResources().getDisplayMetrics().density;
		ring.setStyle(Paint.Style.STROKE);
		ring.setStrokeCap(Paint.Cap.ROUND);
		ring.setStrokeWidth(3 * d);
		int p = Math.round(12 * d);
		setPadding(p, p, p, p);
		setScaleType(ImageView.ScaleType.FIT_CENTER);
		setClickable(true);
		setFocusable(true);
		setOnClickListener(v -> tap());
		refresh();
	}

	/** Yanındaki yuvarlak düğmelerle aynı cam zemin (telefon kumandası). */
	public YoldaDownloadButton ghost() {
		YoldaKit.ghostBg(this);
		return this;
	}

	/** Düğmenin şarkısı; null ise düğme gizlenir. */
	public void bind(@Nullable YtMusic.Track t) {
		if ((t != null) && (track != null) && t.id().equals(track.id())) return;
		track = t;
		askedAt = 0;
		setVisibility((t == null) ? GONE : VISIBLE);
		refresh();
	}

	private void tap() {
		YtMusic.Track t = track;
		if (t == null) return;
		YoldaStyle.haptic(this);
		Context ctx = getContext();
		if (YtOffline.has(t)) {
			if (SystemClock.elapsedRealtime() - askedAt > 4000) {
				askedAt = SystemClock.elapsedRealtime();
				YoldaStyle.toast(ctx, "İndirildi. Silmek için bir kez daha dokunun");
			} else {
				YtOffline.delete(t);
				YoldaStyle.toast(ctx, me.aap.fermata.media.yt.YtPhoneCopy.has(t.id()) ? "Yolda'dan silindi, telefondaki kopyası duruyor" : "İndirilenlerden silindi");
			}
		} else if (YtOffline.progress(t) >= 0) {
			YtOffline.cancel(t);
		} else {
			startDownload(ctx, t);
		}
	}

	/** İndirir; bitince ya da olmazsa kısa bilgi gösterir. */
	public static void startDownload(Context ctx, YtMusic.Track t) {
		Context app = ctx.getApplicationContext();
		YoldaStyle.toast(ctx, "İndiriliyor: " + t.title());
		YtOffline.download(t, (tr, err) -> YoldaStyle.toast(app, (err == null) ? ("İndirildi: " + tr.title()
				+ (me.aap.fermata.media.yt.YtPhoneCopy.has(tr.id()) ? (" · telefonda " + me.aap.fermata.media.yt.YtPhoneCopy.PLACE) : ""))
				: ("İndirilemedi: " + why(err))));
	}

	private static String why(Throwable err) {
		String m = err.getMessage();
		return ((m != null) && m.contains("yer kalmadı")) ? "cihazda yer kalmadı" : MusicFragment.reason(err);
	}

	private void refresh() {
		YtMusic.Track t = track;
		percent = YtOffline.progress(t);
		boolean done = (percent < 0) && YtOffline.has(t);
		setImageResource(done ? R.drawable.yi_check : (percent >= 0) ? R.drawable.yi_close : R.drawable.yi_download);
		setImageTintList(ColorStateList.valueOf(done ? accent : 0xFFFFFFFF));
		setContentDescription(done ? "İndirildi, sil" : (percent >= 0) ? "İniyor, vazgeç" : "Şarkıyı indir");
		invalidate();
	}

	@Override
	public void offlineChanged(@NonNull String id, boolean list) {
		if ((track != null) && id.equals(track.id())) refresh();
	}

	@Override
	protected void onAttachedToWindow() {
		super.onAttachedToWindow();
		YtOffline.addListener(this);
		refresh();
	}

	@Override
	protected void onDetachedFromWindow() {
		YtOffline.removeListener(this);
		super.onDetachedFromWindow();
	}

	@Override
	protected void onDraw(@NonNull Canvas c) {
		super.onDraw(c);
		if (percent < 0) return;
		float r = Math.min(getWidth(), getHeight()) / 2f - ring.getStrokeWidth() * 1.6f;
		float cx = getWidth() / 2f, cy = getHeight() / 2f;
		ring.setColor(0x44FFFFFF);
		c.drawCircle(cx, cy, r, ring);
		ring.setColor(accent);
		c.drawArc(cx - r, cy - r, cx + r, cy + r, -90, Math.max(8, percent * 3.6f), false, ring);
	}
}
