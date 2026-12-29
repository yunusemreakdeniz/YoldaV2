package me.aap.fermata.ui.view;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Bütün çalışma alanını kaplayan sayfaların (arama, tuş takımı) zemini: uygulamanın kendi manzarası, tam yerinde. Alttaki
 * sayfayı (video yüzeyi, duran saat) örter ama ayrı bir levha gibi durmaz; sol sütunun arkasıyla tek resimdir. Önceden bu
 * sayfalar kendi ışıklı zeminini çiziyordu: manzaranın ortasında mavi bir kutu görünüyordu (araç fotoğrafı 28 Ara).
 */
public final class YoldaTwin extends View {
	private static final int FRAME = 33, STILL = 1000;
	private final int[] me = new int[2], at = new int[2];
	@Nullable
	private Drawable plain;

	public YoldaTwin(Context ctx) {
		super(ctx);
		setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
	}

	@Override
	protected void onDraw(@NonNull Canvas c) {
		View h = YoldaStyle.backdropFor(this);
		Drawable b = (h == null) ? null : h.getBackground();
		if ((b == null) || b.getBounds().isEmpty()) {
			if (plain == null) plain = new YoldaStyle.BackdropDrawable(YoldaStyle.current(getContext()));
			plain.setBounds(0, 0, getWidth(), getHeight());
			plain.draw(c);
			postInvalidateDelayed(STILL);
			return;
		}
		getLocationOnScreen(me);
		h.getLocationOnScreen(at);
		c.save();
		c.translate(at[0] - me[0], at[1] - me[1]);
		if (b instanceof YoldaGlow g) g.drawAlways(c);
		else b.draw(c);
		c.restore();
		postInvalidateDelayed(ValueAnimator.areAnimatorsEnabled() ? YoldaMotion.pause(FRAME) : STILL); // dalga ve yağış sütunun arkasındakiyle birlikte aksın
	}
}
