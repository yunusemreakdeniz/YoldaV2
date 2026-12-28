package me.aap.fermata.ui.fragment;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import me.aap.utils.async.FutureSupplier;

/**
 * Bir sayfanın internetten beklediği işler. Sayfa kapanınca {@link #close} hepsini bırakır: sıradaki istek iptal olur, süren
 * istek kapanan ekranı bellekte tutmaz. Öneri aramaları ikişer ikişer sırayla gittiğinden yavaş ağda her yeniden kurulan
 * ekran öncekini bir dakikaya yakın yaşatıyordu (28 Ara: 9 eski ekran, 90 MB). Yalnız ana iş parçacığında kullanılır.
 */
final class YoldaWaits {
	/** Tek bekleme; ağ işi yalnız bunu tutar, bu da kapanınca kimseyi tutmaz. */
	private static final class Wait<T> {
		final Set<Wait<?>> all;
		final FutureSupplier<T> what;
		@Nullable
		BiConsumer<T, Throwable> done;

		Wait(Set<Wait<?>> all, FutureSupplier<T> what, BiConsumer<T, Throwable> done) {
			this.all = all;
			this.what = what;
			this.done = done;
		}

		void end(@Nullable T r, @Nullable Throwable err) {
			BiConsumer<T, Throwable> d = done;
			done = null;
			all.remove(this);
			if (d != null) d.accept(r, err);
		}
	}

	private final Set<Wait<?>> open = new HashSet<>();

	<T> void on(FutureSupplier<T> what, BiConsumer<T, Throwable> done) {
		Wait<T> w = new Wait<>(open, what, done);
		open.add(w);
		what.main().onCompletion((r, err) -> w.end(r, err));
	}

	/** Hepsi bitince (olmayanlar boş liste) ana iş parçacığında haber verir. */
	<T> void gather(List<FutureSupplier<List<T>>> asks, Consumer<List<List<T>>> done) {
		List<List<T>> out = new ArrayList<>();
		for (int i = 0; i < asks.size(); i++) out.add(new ArrayList<>());
		int[] left = {asks.size()};
		for (int i = 0; i < asks.size(); i++) {
			int k = i;
			on(asks.get(i), (l, err) -> {
				if (l != null) out.set(k, l);
				if (--left[0] == 0) done.accept(out);
			});
		}
	}

	void close() {
		List<Wait<?>> l = new ArrayList<>(open);
		open.clear();
		for (Wait<?> w : l) w.done = null; // önce hepsi susar, sonra iptal
		for (Wait<?> w : l) w.what.cancel();
	}
}
