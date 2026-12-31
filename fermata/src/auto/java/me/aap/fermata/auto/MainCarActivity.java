package me.aap.fermata.auto;

import static android.view.KeyEvent.KEYCODE_BACK;
import static android.view.KeyEvent.KEYCODE_DPAD_CENTER;
import static android.view.KeyEvent.KEYCODE_DPAD_DOWN;
import static android.view.KeyEvent.KEYCODE_DPAD_DOWN_LEFT;
import static android.view.KeyEvent.KEYCODE_DPAD_DOWN_RIGHT;
import static android.view.KeyEvent.KEYCODE_DPAD_LEFT;
import static android.view.KeyEvent.KEYCODE_DPAD_RIGHT;
import static android.view.KeyEvent.KEYCODE_DPAD_UP;
import static android.view.KeyEvent.KEYCODE_DPAD_UP_LEFT;
import static android.view.KeyEvent.KEYCODE_DPAD_UP_RIGHT;
import static me.aap.utils.async.Completed.completed;
import static me.aap.utils.async.Completed.failed;
import static me.aap.utils.ui.UiUtils.showAlert;

import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Bundle;
import android.os.OperationCanceledException;
import android.os.SystemClock;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.webkit.WebView;
import android.widget.EditText;
import android.widget.TextView.OnEditorActionListener;

import androidx.annotation.NonNull;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.apps.auto.sdk.CarActivity;
import com.google.android.apps.auto.sdk.CarUiController;

import me.aap.fermata.R;
import me.aap.fermata.media.service.FermataMediaServiceConnection;
import me.aap.fermata.ui.activity.FermataActivity;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.view.MediaItemListView;
import me.aap.fermata.ui.view.VideoView;
import me.aap.utils.async.FutureSupplier;
import me.aap.utils.function.Cancellable;
import me.aap.utils.function.Supplier;
import me.aap.utils.log.Log;
import me.aap.utils.ui.activity.ActivityDelegate;
import me.aap.utils.ui.fragment.ActivityFragment;
import me.aap.utils.ui.menu.OverlayMenu;

/**
 * @author Andrey Pavlenko
 */
public class MainCarActivity extends CarActivity implements FermataActivity {
	static FermataMediaServiceConnection service;
	@SuppressWarnings("unchecked")
	@NonNull
	private FutureSupplier<MainActivityDelegate> delegate =
			(FutureSupplier<MainActivityDelegate>) NO_DELEGATE;
	private CarEditText editText;
	private TextWatcher textWatcher;

	@NonNull
	@Override
	public FutureSupplier<MainActivityDelegate> getActivityDelegate() {
		return delegate;
	}

	@Override
	protected void attachBaseContext(Context base) {
		Context c = MainActivityDelegate.attachBaseContext(base);
		// Yolda: araç ekranının kendi kaynakları (yapılandırması) olsun. Telefonla ortak kalınca telefon dikeyken araç da
		// kendini dikey sanıyordu: sol sütun yok, kabuk var, açılışta ana sayfa boş; gerçek ölçü de yazılamıyordu.
		try {
			c = c.createConfigurationContext(new Configuration(c.getResources().getConfiguration()));
		} catch (Throwable ex) {
			me.aap.fermata.ui.fragment.YoldaLog.add("Araç ekranı: ayrı yapılandırma kurulamadı: " + ex);
		}
		super.attachBaseContext(c);
	}

	@Override
	public void onCreate(Bundle savedInstanceState) {
		MainActivityDelegate.setTheme(this, true);
		super.onCreate(savedInstanceState);
		me.aap.fermata.ui.fragment.YoldaCarOpen.onShown();
		initCarActivity(this);
		FermataMediaServiceConnection s = service;

		if ((s != null) && s.isConnected()) {
			onCreate(savedInstanceState, s);
		} else {
			delegate = FermataMediaServiceConnection.connect(this).main()
					.onFailure(err -> showAlert(getContext(), String.valueOf(err))).map(c -> {
						service = c;
						return onCreate(savedInstanceState, c);
					});
		}
	}

	static void initCarActivity(CarActivity a) {
		a.setIgnoreConfigChanges(0xFFFFFFFF);
		CarUiController ctrl = a.getCarUiController();
		ctrl.getStatusBarController().hideAppHeader();
		ctrl.getMenuController().hideMenuButton();
		applyBarColors(a);
	}

	/**
	 * Yolda: Android Auto'nun durum ve uygulama çubukları Yolda'nın koyu temasına uysun (gece stili sürekli,
	 * çubuk rengi temanın zemini). Aracın kendi ana menüsü Android Auto'ya aittir, ona dokunulamaz.
	 */
	static void applyBarColors(CarActivity a) {
		try {
			com.google.android.apps.auto.sdk.StatusBarController sb = a.getCarUiController().getStatusBarController();
			sb.setDayNightStyle(com.google.android.apps.auto.sdk.DayNightStyle.FORCE_NIGHT);
			sb.setAppBarBackgroundColor(me.aap.fermata.ui.view.YoldaStyle.current(
					me.aap.fermata.FermataApplication.get()).base);
		} catch (Throwable ex) {
			me.aap.fermata.ui.fragment.YoldaLog.add("Android Auto çubuk rengi ayarlanamadı: " + ex);
		}
	}

	private YoldaMirrorPanel mirror;

	@Override
	public boolean yoldaShowMirror() {
		if (mirror != null) return true;
		View root = findViewById(R.id.main_activity);
		if (!(root instanceof android.view.ViewGroup g)) {
			me.aap.fermata.ui.fragment.YoldaLog.add("Telefon ekranı: kök görünüm yok");
			return false;
		}
		try {
			mirror = new YoldaMirrorPanel(getContext(), () -> mirror = null);
			mirror.setElevation(1000f);
			g.addView(mirror, new androidx.constraintlayout.widget.ConstraintLayout.LayoutParams(
					android.view.ViewGroup.LayoutParams.MATCH_PARENT, android.view.ViewGroup.LayoutParams.MATCH_PARENT));
			mirror.requestFocus();
			return true;
		} catch (Throwable ex) {
			Log.e(ex, "Telefon ekranı açılamadı");
			me.aap.fermata.ui.fragment.YoldaLog.add("Telefon ekranı açılamadı: " + ex);
			if (mirror != null) mirror.close();
			mirror = null;
			return false;
		}
	}

	@Override
	public boolean yoldaMirrorShown() {
		return mirror != null;
	}

	@Override
	public boolean yoldaCloseMirror() {
		if (mirror == null) return false;
		mirror.close();
		return true;
	}

	/** Tema değişince (MainActivityDelegate yansımayla çağırır). */
	public void yoldaBarColors() {
		applyBarColors(this);
	}

	private MainActivityDelegate onCreate(Bundle state, FermataMediaServiceConnection s) {
		MainActivityDelegate d = new MainActivityDelegate(this, s.createBinder());
		front = this;
		ActivityDelegate.setContextToDelegate(ctx -> d);
		delegate = completed(d);
		try {
			d.onActivityCreate(state);
			watchRealSize(d);
		} catch (RuntimeException | Error ex) {
			// Araç açılışındaki hata bağlantı geleceğinin içinde sessizce yutuluyordu (sol sütun, kabuk, ana sayfa
			// kurulmadan kalıyordu, günlükte iz yoktu): kaynağıyla günlüğe yaz
			me.aap.fermata.ui.fragment.YoldaLog.add("Araç açılış hatası: " + ex + MainActivityDelegate.yoldaWhere(ex));
			throw ex;
		}
		return d;
	}

	/**
	 * Yolda: araç etkinliği yapılandırma değişikliklerini yok sayıyor; bildirilen ekran ölçüsü (screenWidthDp /
	 * HeightDp, yön) gerçek araç ekranıyla uyuşmayabiliyor. Öyleyse düzen kararları (sol sütun, kabuk, kartlar) yanlış
	 * ekrana göre veriliyordu: sol sütun hiç çıkmıyor, kabuk kalıyor, açılışta ana sayfa boş görünüyordu. Kök
	 * görünüm ölçülünce gerçek dp boyutu yapılandırmaya yazılır, düzen ve ana sayfa yeniden kurulur; günlüğe yazılır.
	 */
	private void watchRealSize(MainActivityDelegate d) {
		View root = findViewById(R.id.main_activity);
		if (root == null) {
			me.aap.fermata.ui.fragment.YoldaLog.add("Araç ekranı: kök görünüm yok, ölçü denetlenemedi");
			return;
		}
		root.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
			if (((r - l) == (or - ol)) && ((b - t) == (ob - ot)) && (v.getPaddingBottom() == lowPad)) return;
			lowPad = v.getPaddingBottom();
			root.post(() -> fixConfig(d, r - l, b - t - lowPad));
		});
		lowPad = root.getPaddingBottom();
		if (root.getWidth() > 0) root.post(() -> fixConfig(d, root.getWidth(), root.getHeight() - lowPad));
	}

	/** Android Auto'nun sayfanın üstünde duran alt çubuğuna bırakılan yer (yalnız tam ekran girişinde). */
	private int lowPad;
	private boolean toastShown;

	@SuppressWarnings("deprecation")
	private void fixConfig(MainActivityDelegate d, int wPx, int hPx) {
		try {
			if ((wPx <= 0) || (hPx <= 0) || (delegate.peek() != d)) return;
			android.content.res.Resources res = getResources();
			android.util.DisplayMetrics dm = res.getDisplayMetrics();
			Configuration cfg = res.getConfiguration();
			int w = Math.round(wPx / dm.density), h = Math.round(hPx / dm.density);
			boolean land = w > h;
			boolean same = (Math.abs(cfg.screenWidthDp - w) <= 8) && (Math.abs(cfg.screenHeightDp - h) <= 8)
					&& ((cfg.orientation == Configuration.ORIENTATION_LANDSCAPE) == land);
			String msg = "Araç ekranı: gerçek " + w + "x" + h + " dp, bildirilen " + cfg.screenWidthDp + "x"
					+ cfg.screenHeightDp + " dp (" + ((cfg.orientation == Configuration.ORIENTATION_LANDSCAPE) ? "yatay" : "dikey")
					+ "), " + dm.densityDpi + " dpi";
			if (same) {
				me.aap.fermata.ui.fragment.YoldaLog.add(msg + " · uyumlu");
				if (!toastShown) {
					toastShown = true;
					me.aap.fermata.ui.view.YoldaStyle.toast(getContext(), msg + " · uyumlu");
				}
				return;
			}
			if (res == me.aap.fermata.FermataApplication.get().getResources()) {
				// telefonla ortak kaynak: değiştirilirse telefon ekranı bozulur
				me.aap.fermata.ui.fragment.YoldaLog.add(msg + " · uyumsuz ama kaynak ortak, düzeltilmedi");
				me.aap.fermata.ui.view.YoldaStyle.toast(getContext(), msg + " · ortak, düzeltilmedi");
				return;
			}
			Configuration c = new Configuration(cfg);
			c.screenWidthDp = w;
			c.screenHeightDp = h;
			c.smallestScreenWidthDp = Math.min(w, h);
			c.orientation = land ? Configuration.ORIENTATION_LANDSCAPE : Configuration.ORIENTATION_PORTRAIT;
			res.updateConfiguration(c, dm);
			me.aap.fermata.ui.fragment.YoldaLog.add(msg + " · düzeltildi, düzen yeniden kuruldu");
			if (!toastShown) {
				toastShown = true;
				me.aap.fermata.ui.view.YoldaStyle.toast(getContext(), msg + " · düzeltildi");
			}
			d.applyYoldaRail();
			if (d.getActiveFragment() instanceof me.aap.fermata.ui.fragment.YoldaDeckFragment deck) deck.forceRebuild();
			d.yoldaGoHome();
		} catch (Throwable ex) {
			me.aap.fermata.ui.fragment.YoldaLog.add("Araç ekranı ölçüsü düzeltilemedi: " + ex);
		}
	}

	@Override
	public void onResume() {
		super.onResume();
		MainActivityDelegate d = delegate.peek();
		if ((d != null) && (front != this)) { // iki girişten öteki öndeydi
			front = this;
			ActivityDelegate.setContextToDelegate(ctx -> d);
		}
		getActivityDelegate().onSuccess(MainActivityDelegate::onActivityResume);
	}

	/** Yolda ve Yolda Tam Ekran aynı anda açık kalabilir: öndeki. */
	@SuppressWarnings("StaticFieldLeak")
	private static MainCarActivity front;

	@Override
	@SuppressWarnings("unchecked")
	public void onDestroy() {
		if (mirror != null) mirror.close();
		super.onDestroy();
		getActivityDelegate().onSuccess(MainActivityDelegate::onActivityDestroy)
				.thenRun(() -> {
					if ((front != null) && (front != this)) return;
					front = null;
					ActivityDelegate.setContextToDelegate(null);
				});
		delegate = (FutureSupplier<MainActivityDelegate>) NO_DELEGATE;
	}

	@Override
	public void onConfigurationChanged(Configuration configuration) {
		Log.i("Configuration changed: ", configuration);
		super.onConfigurationChanged(configuration);
	}

	@Override
	@SuppressWarnings("unchecked")
	public View findViewById(int i) {
		return super.findViewById(i);
	}

	@NonNull
	@Override
	public FragmentManager getSupportFragmentManager() {
		return super.getSupportFragmentManager();
	}

	@Override
	public View getCurrentFocus() {
		return null;
	}

	public boolean isCarActivity() {
		return true;
	}

	@Override
	public void setRequestedOrientation(int requestedOrientation) {
	}

	public void recreate() {
	}

	public void finish() {
		getActivityDelegate().onSuccess(MainActivityDelegate::onActivityFinish);
	}

	@Override
	public FutureSupplier<Intent> startActivityForResult(Supplier<Intent> intent) {
		return failed(new UnsupportedOperationException());
	}

	public FutureSupplier<int[]> checkPermissions(String... perms) {
		return failed(new UnsupportedOperationException());
	}

	@Override
	public Window getWindow() {
		return c();
	}

	@Override
	public EditText startInput(TextWatcher w) {
		if (editText == null) editText = new CarEditText(this);
		if (textWatcher != null) editText.removeTextChangedListener(textWatcher);
		editText.addTextChangedListener(w);
		textWatcher = w;
		// Yolda: web sayfasındaki yazı alanında doğrudan aracın klavyesi açılır (önceden yalnız sesle yazma açılıyor,
		// klavye ancak ses iptal edilince geliyordu). Sesle yazma klavyenin mikrofonuyla ve "Hey Yolda" ile sürer.
		getActivityDelegate().onSuccess(a -> a().startInput(editText));
		return editText;
	}

	public void stopInput() {
		if (editText != null) {
			if (textWatcher != null) editText.removeTextChangedListener(textWatcher);
			editText.setOnEditorActionListener(null);
		}

		a().stopInput();
	}

	public boolean isInputActive() {
		return a().isInputActive();
	}

	public EditText createEditText(Context ctx) {
		CarEditText et = new CarEditText(ctx);
		et.setOnClickListener(v -> {
			if (!a().isInputActive()) a().startInput(et);
		});
		return et;
	}

	@Override
	public boolean setTextInput(String text) {
		if ((editText == null) || !isInputActive()) return false;
		editText.setText(text);
		stopInput();
		return true;
	}

	@Override
	public boolean onKeyUp(int keyCode, KeyEvent keyEvent) {
		Log.i(keyEvent);
		if ((mirror != null) && (keyCode == KEYCODE_BACK)) { // telefon ekranı açıkken geri telefona
			MirrorActivity.onBackButtonClick();
			return true;
		}
		MainActivityDelegate d = delegate.peek();
		if (d == null) return super.onKeyUp(keyCode, keyEvent);

		if (d.getPrefs().useDpadCursor(d)) {
			switch (keyCode) {
				case KEYCODE_DPAD_UP, KEYCODE_DPAD_DOWN, KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_LEFT,
						KEYCODE_DPAD_UP_RIGHT, KEYCODE_DPAD_DOWN_LEFT, KEYCODE_DPAD_DOWN_RIGHT -> {
					Cursor c = (Cursor) findViewById(R.id.cursor);
					if (c != null) c.delayedHide();
					return true;
				}
				case KEYCODE_BACK -> {
					Cursor c = (Cursor) findViewById(R.id.cursor);
					if ((c != null) && c.ignoreBack) {
						c.ignoreBack = false;
						return true;
					}
				}
				case KEYCODE_DPAD_CENTER -> {
					Cursor c = (Cursor) findViewById(R.id.cursor);
					if ((c != null) && c.isFocused()) return c.click();
				}
			}
		}

		return d.onKeyUp(keyCode, keyEvent, super::onKeyDown);
	}

	@Override
	public boolean onKeyDown(int keyCode, KeyEvent keyEvent) {
		Log.i(keyEvent);
		if ((mirror != null) && (keyCode == KEYCODE_BACK)) return true; // onKeyUp'da telefona gider
		MainActivityDelegate d = delegate.peek();
		if (d == null) return super.onKeyDown(keyCode, keyEvent);
		if (!d.getPrefs().useDpadCursor(d)) return d.onKeyDown(keyCode, keyEvent, super::onKeyDown);

		float x = 0;
		float y = 0;
		View screen = null;
		Cursor cursor = null;

		switch (keyCode) {
			case KEYCODE_DPAD_UP -> {
				OverlayMenu m = d.getActiveMenu();
				if (m instanceof View v) {
					View f = v.focusSearch(View.FOCUS_UP);
					if (f != null) {
						f.requestFocus();
						return true;
					}
				}
				y = -1;
			}
			case KEYCODE_DPAD_DOWN -> {
				OverlayMenu m = d.getActiveMenu();
				if (m instanceof View v) {
					View f = v.focusSearch(View.FOCUS_DOWN);
					if (f != null) {
						f.requestFocus();
						return true;
					}
				}
				y = 1;
			}
			case KEYCODE_DPAD_LEFT -> x = -1;
			case KEYCODE_DPAD_RIGHT -> x = 1;
			case KEYCODE_DPAD_UP_LEFT -> {
				y = -1;
				x = -1;
			}
			case KEYCODE_DPAD_UP_RIGHT -> {
				y = -1;
				x = 1;
			}
			case KEYCODE_DPAD_DOWN_LEFT -> {
				y = 1;
				x = -1;
			}
			case KEYCODE_DPAD_DOWN_RIGHT -> {
				y = 1;
				x = 1;
			}
			case KEYCODE_BACK -> {
				screen = findViewById(R.id.main_activity);
				cursor = screen.findViewById(R.id.cursor);
				if ((cursor == null) || cursor.isFocused())
					return d.onKeyDown(keyCode, keyEvent, super::onKeyDown);
				cursor.ignoreBack = true;
			}
			case KEYCODE_DPAD_CENTER -> {
				screen = findViewById(R.id.main_activity);
				cursor = screen.findViewById(R.id.cursor);
				if (cursor == null) return d.onKeyDown(keyCode, keyEvent, super::onKeyDown);
			}
			default -> {return d.onKeyDown(keyCode, keyEvent, super::onKeyDown);}
		}

		if (screen == null) {
			screen = findViewById(R.id.main_activity);
			cursor = screen.findViewById(R.id.cursor);
		}

		int w = screen.getWidth();
		int h = screen.getHeight();

		if (cursor == null) {
			cursor = new Cursor(d, (int) (Math.min(w, h) * 0.05f));
			((ViewGroup) screen).addView(cursor);
			cursor.show(w / 2f, h / 2f);
		} else if (!cursor.isVisible()) {
			cursor.show(cursor.getX(), cursor.getY());
		} else {
			int cursorSize = (int) (Math.min(w, h) * 0.05f);
			cursor.move(w, h, x, y, cursorSize / 3f, keyCode);
		}

		return true;
	}

	@Override
	public boolean onKeyLongPress(int keyCode, KeyEvent keyEvent) {
		MainActivityDelegate d = delegate.peek();
		return (d != null) ? d.onKeyLongPress(keyCode, keyEvent, super::onKeyLongPress) :
				super.onKeyLongPress(keyCode, keyEvent);
	}

	private static final class Cursor extends AppCompatImageView
			implements View.OnClickListener, View.OnLongClickListener {
		private final MainActivityDelegate activity;
		private Cancellable move = Cancellable.CANCELED;
		private Cancellable hide = Cancellable.CANCELED;
		private Cancellable resetAccel = Cancellable.CANCELED;
		boolean ignoreBack;
		int accel = 1;

		Cursor(MainActivityDelegate d, int size) {
			super(d.getContext());
			activity = d;
			setId(R.id.cursor);
			setColorFilter(Color.WHITE, PorterDuff.Mode.SRC_IN);
			setLayoutParams(new ConstraintLayout.LayoutParams(size, size));
			setImageDrawable(AppCompatResources.getDrawable(d.getContext(), R.drawable.cursor));
			setOnClickListener(this);
			setOnLongClickListener(this);

			Drawable transparent = new ColorDrawable(Color.TRANSPARENT);
			StateListDrawable bg = new StateListDrawable();
			bg.addState(new int[]{android.R.attr.state_focused}, transparent);
			bg.addState(new int[]{}, transparent);
			setBackground(bg);
		}

		boolean isVisible() {
			return getVisibility() == VISIBLE;
		}

		@Override
		public void onClick(View v) {
			click();
		}

		boolean click() {
			delayedHide();
			float x = getX();
			float y = getY();
			OverlayMenu m = activity.getActiveMenu();
			if ((m instanceof ViewGroup v) && click(v, x - v.getX(), y - v.getY())) return true;
			click(screen(), x, y);
			return true;
		}

		private boolean click(ViewGroup parent, float cursorX, float cursorY) {
			for (int i = 0, n = parent.getChildCount(); i < n; i++) {
				View v = parent.getChildAt(i);
				if (v.getVisibility() != VISIBLE) continue;
				float x = cursorX - v.getX();
				if ((x > 0) && (x < v.getWidth())) {
					float y = cursorY - v.getY();
					if ((y >= 0) && (y < v.getHeight())) {
						if (v instanceof WebView) {
							touch(v, x, y, true);
							return true;
						}
						if (v instanceof VideoView) {
							touch(v, x, y, false);
							return true;
						}
						if (v.isClickable()) {
							v.performClick();
							v.requestFocus();
							activity.post(this::requestFocus);
							return true;
						}

						if ((v instanceof ViewGroup vg) && click(vg, x, y)) return true;
						touch(v, x, y, false);
						return true;
					}
				}
			}
			return false;
		}

		private void touch(View v, float x, float y, boolean clearFocus) {
			long time = SystemClock.uptimeMillis();
			MotionEvent down = MotionEvent.obtain(time, time, MotionEvent.ACTION_DOWN, x, y, 0);
			if (clearFocus) {
				clearFocus();
				setVisibility(GONE);
			}
			v.dispatchTouchEvent(down);
			down.recycle();
			activity.postDelayed(() -> {
				MotionEvent up = MotionEvent.obtain(time, time + 100, MotionEvent.ACTION_UP, x, y, 0);
				v.dispatchTouchEvent(up);
				up.recycle();
				if (!clearFocus) activity.post(this::requestFocus);
			}, 100);
		}

		@Override
		public boolean onLongClick(View v) {
			delayedHide();
			longClick(screen(), getX(), getY());
			return true;
		}

		private void longClick(ViewGroup parent, float cursorX, float cursorY) {
			for (int i = 0, n = parent.getChildCount(); i < n; i++) {
				View v = parent.getChildAt(i);
				if (v.getVisibility() != VISIBLE) continue;
				float x = cursorX - v.getX();
				if ((x > 0) && (x < v.getWidth())) {
					float y = cursorY - v.getY();
					if ((y >= 0) && (y < v.getHeight())) {
						if (v.isLongClickable()) {
							v.performLongClick();
							activity.post(this::requestFocus);
							return;
						}
						if (v instanceof ViewGroup vg) longClick(vg, x, y);
						return;
					}
				}
			}
		}

		void delayedHide() {
			move.cancel();
			move = Cancellable.CANCELED;
			hide.cancel();
			hide = activity.postDelayed(() -> {
				hide = Cancellable.CANCELED;
				clearFocus();
				setVisibility(GONE);
				MediaItemListView.focusActive(activity.getContext(), null);
			}, 5000);
		}

		void show(float cursorX, float cursorY) {
			setVisibility(VISIBLE);
			animate().x(cursorX).y(cursorY).setDuration(0).start();
		}

		void move(int w, int h, float dx, float dy, float step, int keyCode) {
			move.cancel();
			move = activity.postDelayed(() -> move(w, h, dx, dy, step, keyCode), 50);

			float cursorX = getX() + (step * dx * accel);
			float cursorY = getY() + (step * dy * accel);
			cursorX = Math.max(0, Math.min(w - step, cursorX));
			cursorY = Math.max(0, Math.min(h - step, cursorY));

			if (resetAccel.cancel()) accel += 1;
			resetAccel = activity.postDelayed(() -> {
				resetAccel = Cancellable.CANCELED;
				accel = 1;
			}, 200);

			if ((keyCode == KEYCODE_DPAD_UP) && (getY() == 0)) {
				scroll(true);
			} else if ((keyCode == KEYCODE_DPAD_DOWN) && (getY() >= screen().getHeight() - getHeight())) {
				scroll(false);
			}

			if (!focusFb(screen(), cursorX, cursorY)) requestFocus();
			animate().x(cursorX).y(cursorY).setDuration(0).start();
		}

		private boolean focusFb(ViewGroup screen, float cursorX, float cursorY) {
			View fb = screen.findViewById(R.id.floating_button);
			float fbX = fb.getX();
			float fbY = fb.getY();
			if ((cursorX >= fbX) && (cursorX < fbX + fb.getWidth()) && (cursorY >= fbY) &&
					(cursorY < fbY + fb.getHeight())) {
				fb.requestFocus();
				return true;
			}
			return false;
		}

		private void scroll(boolean up) {
			ActivityFragment f = activity.getActiveFragment();
			if (f == null) return;
			View root = f.getView();
			if (root instanceof ViewGroup vg) scroll(up, vg);
		}

		private boolean scroll(boolean up, View v) {
			if (v instanceof RecyclerView rv) {
				LinearLayoutManager lm = (LinearLayoutManager) rv.getLayoutManager();
				if (lm == null) return false;
				int pos = lm.findFirstVisibleItemPosition();
				if (up) {
					if (pos > 0) lm.scrollToPositionWithOffset(pos - 1, 0);
				} else {
					if (pos < lm.getItemCount() - 1) lm.scrollToPositionWithOffset(pos + 1, 0);
				}
				return true;
			} else if (v instanceof WebView wv) {
				if (up) wv.pageUp(false);
				else wv.pageDown(false);
				return true;
			} else if (v instanceof ViewGroup vg) {
				for (int i = 0, n = vg.getChildCount(); i < n; i++) {
					if (scroll(up, vg.getChildAt(i))) return true;
				}
			}
			return false;
		}

		private ViewGroup screen() {
			return (ViewGroup) getParent();
		}
	}
}
