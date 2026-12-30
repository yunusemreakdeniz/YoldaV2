package me.aap.fermata.ui.view;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.view.View;

import androidx.annotation.NonNull;

/** Ayarlar'daki önizleme: araba ışıklı sahnesinde, seçili boya ve plakayla. */
@SuppressLint("ViewConstructor")
public final class YoldaCarPodium extends View {
	private final float lit;

	public YoldaCarPodium(Context ctx, boolean on) {
		super(ctx);
		lit = on ? 1 : .45f;
		setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
	}

	@Override
	protected void onDraw(@NonNull Canvas c) {
		float q = YoldaCarArt.ratio(getContext(), YoldaCarArt.HERO), h = getHeight(), cw = Math.min(getWidth() * .90f, h / (q * (1 + YoldaCarArt.FOOT)));
		float bottom = (h + cw * q * (1 + YoldaCarArt.FOOT)) / 2 - cw * q * YoldaCarArt.FOOT;
		YoldaCarArt.podium(getContext(), c, getWidth() / 2f, bottom, cw, lit, (lit < 1) ? 0 : .8f);
	}
}
