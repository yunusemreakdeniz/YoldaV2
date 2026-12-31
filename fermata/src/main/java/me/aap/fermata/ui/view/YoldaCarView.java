package me.aap.fermata.ui.view;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.view.View;

import androidx.annotation.NonNull;

/** Kartın içinde duran araba ({@link YoldaCarArt}): yerine sığacak büyüklükte, sağa ya da ortaya yaslı. */
@SuppressLint("ViewConstructor")
public final class YoldaCarView extends View {
	private final int art;
	private final boolean lights, end;

	public YoldaCarView(Context ctx, int art, boolean lights, boolean end) {
		super(ctx);
		this.art = art;
		this.lights = lights;
		this.end = end;
		setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
	}

	@Override
	protected void onDraw(@NonNull Canvas c) {
		float q = YoldaCarArt.ratio(getContext(), art), cw = Math.min(getWidth(), getHeight() / q), cx = end ? (getWidth() - cw / 2) : (getWidth() / 2f);
		float bottom = (getHeight() + cw * q) / 2;
		YoldaCarArt.draw(getContext(), c, art, cx, bottom, cw, 1);
		if (lights) YoldaCarArt.headlights(getContext(), c, art, cx, bottom, cw, .8f);
	}
}
