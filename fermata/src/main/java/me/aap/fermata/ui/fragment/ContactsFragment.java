package me.aap.fermata.ui.fragment;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;

import me.aap.fermata.R;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.view.YoldaKit;
import me.aap.fermata.ui.view.YoldaStyle;

/**
 * Kişiler sayfası (Kişiler kartına dokununca): seçtiğin kişiler büyük satırlarda (dokun → ara), altta
 * "＋ Kişi ekle"; sağ üstte "Düzenle" ile sıra (▲ ▼) ve kaldırma (✕). Sesle: "Annemi ara".
 * Boşluklar 8dp ızgarasında; satırlar 72dp (araçta da rahat dokunulur).
 */
public class ContactsFragment extends MainActivityFragment {
	private FrameLayout root;
	private YoldaStyle.Theme t;
	private boolean editing;

	@Override
	public int getFragmentId() {
		return R.id.yolda_contacts_fragment;
	}

	@Override
	public CharSequence getTitle() {
		return "Kişiler";
	}

	@Override
	public me.aap.utils.ui.view.ToolBarView.Mediator getToolBarMediator() {
		return YoldaFullScreen.instance;
	}

	@Override
	public me.aap.utils.ui.view.FloatingButton.Mediator getFloatingButtonMediator() {
		return YoldaNoFab.instance;
	}

	@Nullable
	@Override
	public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
		root = new FrameLayout(requireContext());
		editing = false;
		render();
		return root;
	}

	@Override
	public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
		ViewGroup.LayoutParams lp = view.getLayoutParams();
		if (lp != null) {
			lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
			lp.height = ViewGroup.LayoutParams.MATCH_PARENT;
			view.setLayoutParams(lp);
		}
	}

	@Override
	public void onHiddenChanged(boolean hidden) {
		super.onHiddenChanged(hidden);
		if (!hidden) {
			editing = false;
			render();
		}
	}

	private void render() {
		if ((root == null) || !isAdded()) return;
		Context ctx = requireContext();
		MainActivityDelegate a = MainActivityDelegate.get(ctx);
		t = YoldaStyle.current(ctx);
		root.removeAllViews();
		LinearLayout col = YoldaKit.page(root, ctx);
		List<YoldaCalls.Contact> l = YoldaCalls.favorites(ctx);
		Runnable pick = () -> YoldaCalls.pick(a, ok -> {
			if (isAdded()) render();
		});
		View edit = l.isEmpty() ? null : YoldaKit.round(ctx, editing ? R.drawable.yi_check : R.drawable.yi_edit,
				editing ? "Düzenlemeyi bitir" : "Düzenle", editing ? YoldaKit.Kind.PRIMARY : YoldaKit.Kind.GHOST, 52, v -> {
					editing = !editing;
					render();
				});
		View addB = YoldaKit.round(ctx, R.drawable.yi_add, "Kişi ekle", YoldaKit.Kind.ACCENT, 52, v -> pick.run());
		// numara tuşla (tasarım 8): kişilerde olmayan numarayı ara
		View dialB = editing ? null : YoldaKit.round(ctx, R.drawable.yi_dialpad, "Tuş takımı", YoldaKit.Kind.GHOST, 52,
				v -> me.aap.fermata.ui.view.YoldaDialPad.open(a));
		col.addView(YoldaKit.header(ctx, "Kişiler", editing ? "Sırala ya da kaldır" : "Dokun → ara · sesle: “annemi ara”",
				dialB, edit, addB));
		if (l.isEmpty()) {
			YoldaKit.add(col, YoldaKit.emptyScene(ctx, "calls", "Henüz kişi yok. Eklediğin kişiler burada ve Kişiler kartında görünür; tek dokunuşla aranır.",
					YoldaKit.pill(ctx, "Kişi ekle", YoldaKit.Kind.PRIMARY, R.drawable.yi_add, v -> pick.run())), 16);
			YoldaKit.add(col, YoldaKit.pill(ctx, "Numara tuşla", YoldaKit.Kind.GHOST, R.drawable.yi_dialpad,
					v -> me.aap.fermata.ui.view.YoldaDialPad.open(a)), 10);
			return;
		}
		if (editing) {
			java.util.List<View> rows = new java.util.ArrayList<>();
			for (int i = 0; i < l.size(); i++) {
				YoldaCalls.Contact c = l.get(i);
				int idx = i;
				LinearLayout r = YoldaKit.hbox(ctx);
				r.setMinimumHeight(YoldaKit.dp(ctx, 64));
				r.addView(avatar(ctx, c, 40));
				LinearLayout tl = YoldaKit.vbox(ctx);
				tl.setPadding(YoldaKit.dp(ctx, 12), 0, YoldaKit.dp(ctx, 8), 0);
				tl.addView(YoldaKit.one(ctx, c.name(), 16, true, t.ink));
				tl.addView(YoldaKit.one(ctx, c.number(), 13, false, t.muted));
				r.addView(tl, new LinearLayout.LayoutParams(0, -2, 1f));
				r.addView(btn(ctx, R.drawable.yi_up, "Yukarı: " + c.name(), (idx > 0), v -> move(ctx, idx, -1)), sq());
				r.addView(btn(ctx, R.drawable.yi_down, "Aşağı: " + c.name(), (idx < l.size() - 1), v -> move(ctx, idx, 1)), sq());
				r.addView(btn(ctx, R.drawable.yi_close, "Kaldır: " + c.name(), true, v -> {
					YoldaCalls.removeFavorite(ctx, c.number());
					YoldaStyle.toast(ctx, "Kaldırıldı: " + c.name());
					render();
				}), sq());
				rows.add(r);
			}
			YoldaKit.add(col, YoldaKit.list(ctx, rows), 16);
			return;
		}
		if (me.aap.fermata.ui.view.YoldaPane.wanted(ctx)) { // ortak camda: yan yana satırlar, bir ekrana üç yerine sekiz kişi
			java.util.List<View> cells = new java.util.ArrayList<>();
			for (YoldaCalls.Contact c : l) {
				LinearLayout r = YoldaKit.hbox(ctx);
				r.setMinimumHeight(YoldaKit.dp(ctx, 68));
				r.setPadding(YoldaKit.dp(ctx, 14), YoldaKit.dp(ctx, 8), YoldaKit.dp(ctx, 12), YoldaKit.dp(ctx, 8));
				r.addView(avatar(ctx, c, 48));
				LinearLayout tl = YoldaKit.vbox(ctx);
				tl.setPadding(YoldaKit.dp(ctx, 12), 0, YoldaKit.dp(ctx, 8), 0);
				TextView n = YoldaKit.one(ctx, c.name(), 17, true, t.ink);
				YoldaKit.shrinkable(n);
				tl.addView(n, new LinearLayout.LayoutParams(-1, -2));
				tl.addView(YoldaKit.one(ctx, c.number(), 13, false, t.muted));
				r.addView(tl, new LinearLayout.LayoutParams(0, -2, 1f));
				r.addView(YoldaKit.round(ctx, R.drawable.yi_call, "Ara: " + c.name(), YoldaKit.Kind.PRIMARY, 48, v -> YoldaCalls.call(a, c)));
				r.setClickable(true);
				r.setFocusable(true);
				r.setContentDescription(c.name() + " ara");
				r.setOnClickListener(v -> YoldaCalls.call(a, c));
				me.aap.fermata.ui.view.YoldaPane.kind(r, me.aap.fermata.ui.view.YoldaPane.CARD);
				cells.add(r);
			}
			YoldaKit.add(col, new YoldaKit.AutoGrid(ctx, 240, 0, cells).fillRow(), 16);
			return;
		}
		java.util.List<View> tiles = new java.util.ArrayList<>();
		for (YoldaCalls.Contact c : l) {
			LinearLayout tile = YoldaKit.card(ctx, 14, 22);
			tile.setGravity(Gravity.CENTER_HORIZONTAL);
			tile.addView(avatar(ctx, c, 56));
			TextView n = YoldaKit.one(ctx, c.name(), 16, true, t.ink);
			n.setGravity(Gravity.CENTER);
			LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(-1, -2);
			np.topMargin = YoldaKit.dp(ctx, 10);
			tile.addView(n, np);
			TextView num = YoldaKit.one(ctx, c.number(), 12, false, t.muted);
			num.setGravity(Gravity.CENTER);
			tile.addView(num, new LinearLayout.LayoutParams(-1, -2));
			TextView call = YoldaKit.pill(ctx, "Ara", YoldaKit.Kind.PRIMARY, R.drawable.yi_call, v -> YoldaCalls.call(a, c));
			LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, YoldaKit.dp(ctx, 48));
			cp.topMargin = YoldaKit.dp(ctx, 12);
			tile.addView(call, cp);
			tile.setClickable(true);
			tile.setContentDescription(c.name() + " ara");
			tile.setOnClickListener(v -> YoldaCalls.call(a, c));
			tiles.add(tile);
		}
		YoldaKit.add(col, new YoldaKit.AutoGrid(ctx, 150, 10, tiles), 16);
	}

	private View avatar(Context ctx, YoldaCalls.Contact c, int sizeDp) {
		TextView av = YoldaKit.text(ctx, c.initials(), sizeDp * 0.36f, true, 0xFFFFFFFF);
		av.setGravity(Gravity.CENTER);
		GradientDrawable ab = new GradientDrawable();
		ab.setShape(GradientDrawable.OVAL);
		ab.setColor(YoldaStyle.avatar(ctx, c.name())); // temanın tonlarında
		me.aap.fermata.ui.view.YoldaGlass.paintSoft(av, ab);
		av.setLayoutParams(new LinearLayout.LayoutParams(YoldaKit.dp(ctx, sizeDp), YoldaKit.dp(ctx, sizeDp)));
		av.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
		return av;
	}

	private void move(Context ctx, int i, int dir) {
		List<YoldaCalls.Contact> l = YoldaCalls.favorites(ctx);
		int j = i + dir;
		if ((j < 0) || (j >= l.size())) return;
		l.add(j, l.remove(i));
		YoldaCalls.setFavorites(ctx, l);
		render();
	}

	private ImageView btn(Context ctx, int icon, String desc, boolean enabled, View.OnClickListener click) {
		ImageView b = new ImageView(ctx);
		b.setImageResource(icon);
		b.setImageTintList(android.content.res.ColorStateList.valueOf(t.ink));
		int p = dp(12);
		b.setPadding(p, p, p, p);
		b.setContentDescription(desc);
		b.setEnabled(enabled);
		b.setAlpha(enabled ? 1f : 0.3f);
		b.setClickable(true);
		b.setOnClickListener(click);
		return b;
	}

	private LinearLayout.LayoutParams sq() {
		return new LinearLayout.LayoutParams(dp(48), dp(48));
	}

	private static TextView text(Context ctx, String s, float size, boolean bold, int color) {
		TextView v = YoldaKit.whole(new TextView(ctx));
		v.setText(s);
		v.setTextSize(size);
		v.setTextColor(color);
		if (bold) v.setTypeface(Typeface.DEFAULT_BOLD);
		return v;
	}

	private int dp(int v) {
		return Math.round(v * me.aap.fermata.ui.view.YoldaKit.density(this));
	}
}
