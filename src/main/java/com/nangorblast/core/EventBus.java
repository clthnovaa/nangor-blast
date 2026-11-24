package com.nangorblast.core;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Event bus sederhana (pattern Observer). Generik: subscriber mendaftar per tipe event.
 * Subscribe ke {@code GameEvent.class} untuk menerima semua event.
 *
 * <p>Aturan: callback berjalan di thread yang memanggil {@link #publish}; jangan ambil lock lain
 * di dalam callback. Exception di satu subscriber tidak menghentikan subscriber lain.
 */
public class EventBus {
    private static final Logger log = Logger.getLogger(EventBus.class.getName());

    private record Subscription<E extends GameEvent>(Class<E> type, Consumer<E> handler) {
        void deliver(GameEvent event) {
            if (type.isInstance(event)) {
                handler.accept(type.cast(event));
            }
        }
    }

    private final List<Subscription<?>> subscriptions = new CopyOnWriteArrayList<>();

    /** Daftarkan {@code handler} untuk event bertipe {@code type} (termasuk turunannya). */
    public <E extends GameEvent> void subscribe(Class<E> type, Consumer<E> handler) {
        subscriptions.add(new Subscription<>(type, handler));
    }

    /** Kirim event ke semua subscriber yang cocok. */
    public <E extends GameEvent> void publish(E event) {
        for (Subscription<?> s : subscriptions) {
            try {
                s.deliver(event);
            } catch (RuntimeException ex) {
                log.log(Level.SEVERE, "Subscriber gagal memproses event " + event, ex);
            }
        }
    }

    /** Hapus semua subscriber (dipakai saat restart). */
    public void clear() { subscriptions.clear(); }
}