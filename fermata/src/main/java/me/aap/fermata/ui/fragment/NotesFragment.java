package me.aap.fermata.ui.fragment;

import android.content.Context;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import me.aap.fermata.R;
import me.aap.fermata.ui.view.YoldaKit;
import me.aap.fermata.ui.view.YoldaStyle;

/**
 * Notlar sayfası (Notlar kartına dokununca): sıradaki hatırlatmalar (ne zaman, iptal), notlar (dokun: oku, Sil),
 * yazarak ya da sesle not ekle ("Merhaba Yolda, not al: …"), "Notları oku", "Tümünü sil" (iki dokunuş).
 */
public class NotesFragment extends MainActivityFragment {
	private FrameLayout root;
	private YoldaStyle.Theme t;
	private long clearAskedAt;

	@Override
	public int getFragmentId() {
		return R.id.yolda_notes_fragment;
	}

	@Override
	public CharSequence getTitle() {
		return "Notlar";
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
		if (!hidden) render();
	}

	private void render() {
		if ((root == null) || !isAdded()) return;
		Context ctx = requireContext();
		t = YoldaStyle.current(ctx);
		root.removeAllViews();
		LinearLayout col = YoldaKit.page(root, ctx);
		List<YoldaNotes.Note> nl = YoldaNotes.notes(ctx);
		List<YoldaNotes.Reminder> rl = YoldaNotes.reminders(ctx);
		String sub = nl.isEmpty() ? "Henüz not yok" : (nl.size() + " not" + (rl.isEmpty() ? "" : (" · " + rl.size() + " hatırlatma")));
		col.addView(YoldaKit.header(ctx, "Notlar", sub, YoldaKit.round(ctx, R.drawable.yi_mic, "Sesle not al", YoldaKit.Kind.ACCENT, 52,
				v -> getActivityDelegate().startVoiceAssistant())));
		LinearLayout[] cs = YoldaKit.columns(col, 1, 1.1f);

		// Yazarak not ekle
		LinearLayout add = YoldaKit.hbox(ctx);
		EditText in = getActivityDelegate().createEditText(ctx);
		in.setSingleLine();
		in.setHint("Not yaz…");
		in.setTextColor(t.ink);
		in.setHintTextColor(t.muted);
		in.setImeOptions(EditorInfo.IME_ACTION_DONE);
		in.setBackground(YoldaStyle.glass(ctx, t, 16));
		in.setPadding(YoldaKit.dp(ctx, 16), 0, YoldaKit.dp(ctx, 16), 0);
		Runnable save = () -> {
			String s = in.getText().toString().trim();
			if (s.isEmpty()) return;
			YoldaNotes.add(ctx, s);
			YoldaStyle.toast(ctx, "Not kaydedildi");
			render();
		};
		in.setOnEditorActionListener((v, id, ev) -> {
			save.run();
			return true;
		});
		add.addView(in, new LinearLayout.LayoutParams(0, YoldaKit.dp(ctx, 52), 1f));
		LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(-2, YoldaKit.dp(ctx, 52));
		bl.leftMargin = YoldaKit.dp(ctx, 8);
		add.addView(YoldaKit.pill(ctx, "Ekle", YoldaKit.Kind.PRIMARY, R.drawable.yi_add, v -> save.run()), bl);
		YoldaKit.add(cs[0], add, 0);
		YoldaKit.add(cs[0], YoldaKit.note(ctx, R.drawable.yi_mic, YoldaKit.accent(ctx),
				"Sesle: “not al: lastikleri kontrol et”, “notlarımı oku”, “10 dakika sonra su içmeyi hatırlat”"), 10);

		// Hatırlatmalar
		long now = System.currentTimeMillis();
		if (!rl.isEmpty()) {
			YoldaKit.add(cs[0], YoldaKit.label(ctx, "Hatırlatmalar"), 18);
			SimpleDateFormat hf = new SimpleDateFormat("HH:mm", new Locale("tr"));
			java.util.List<View> rows = new java.util.ArrayList<>();
			for (YoldaNotes.Reminder r : rl) {
				rows.add(YoldaKit.row(ctx, R.drawable.yi_history, YoldaKit.WARN, r.text(),
						hf.format(new Date(r.due())) + " · " + YoldaNotes.left(r.due(), now),
						YoldaKit.round(ctx, R.drawable.yi_close, "Hatırlatmayı iptal et", YoldaKit.Kind.GHOST, 44, v -> {
							YoldaNotes.removeReminder(ctx, r.due(), r.text());
							YoldaStyle.toast(ctx, "Hatırlatma silindi (bu oturumda yine de çalabilir)");
							render();
						}), v -> YoldaSpeak.sayAlways(ctx, r.text())));
			}
			YoldaKit.add(cs[0], YoldaKit.list(ctx, rows), 8);
		}

		// Notlar
		YoldaKit.add(cs[1], YoldaKit.label(ctx, nl.isEmpty() ? "Notlar" : ("Notlar · " + nl.size())), 0);
		if (nl.isEmpty()) {
			YoldaKit.add(cs[1], YoldaKit.empty(ctx, me.aap.fermata.R.drawable.yi_edit, "Henüz not yok. Yaz ya da “Merhaba Yolda, not al” de.", null), 8);
			return;
		}
		SimpleDateFormat df = new SimpleDateFormat("d MMM HH:mm", new Locale("tr"));
		java.util.List<View> rows = new java.util.ArrayList<>();
		for (YoldaNotes.Note n : nl) {
			LinearLayout r = YoldaKit.row(ctx, 0, 0, n.text(), df.format(new Date(n.at())) + " · dokun: sesli oku",
					YoldaKit.round(ctx, R.drawable.yi_close, "Notu sil", YoldaKit.Kind.GHOST, 44, v -> {
						YoldaNotes.remove(ctx, n.at());
						render();
					}), v -> YoldaSpeak.sayAlways(ctx, n.text()));
			rows.add(r);
		}
		YoldaKit.add(cs[1], YoldaKit.list(ctx, rows), 8);
		boolean sure = System.currentTimeMillis() - clearAskedAt < 4000;
		YoldaKit.add(cs[1], YoldaKit.actions(ctx,
				YoldaKit.pill(ctx, "Notları oku", YoldaKit.Kind.GHOST, R.drawable.yi_volume, v -> {
					if (YoldaSpeak.isSpeaking()) YoldaSpeak.stop();
					else YoldaSpeak.sayAlways(ctx, YoldaNotes.spoken(nl, 10));
				}),
				YoldaKit.pill(ctx, sure ? "Emin misin?" : "Tümünü sil", YoldaKit.Kind.DANGER, 0, v -> {
					if (System.currentTimeMillis() - clearAskedAt < 4000) {
						clearAskedAt = 0;
						YoldaNotes.clear(ctx);
					} else {
						clearAskedAt = System.currentTimeMillis();
					}
					render();
				})), 14);
	}

	private static TextView text(Context ctx, String s, float size, boolean bold, int color) {
		TextView v = new TextView(ctx);
		v.setText(s);
		v.setTextSize(YoldaStyle.type(size) * YoldaStyle.textScale(ctx));
		v.setTextColor(color);
		if (bold) v.setTypeface(Typeface.DEFAULT_BOLD);
		return v;
	}

	private int dp(int v) {
		return Math.round(v * me.aap.fermata.ui.view.YoldaKit.density(this));
	}
}
