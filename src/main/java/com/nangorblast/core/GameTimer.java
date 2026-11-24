package com.nangorblast.core;

/**
 * Timer hitung mundur permainan (default 300 detik). Dikurangi lewat {@link #tick};
 * pemanggil hanya memanggil saat state PLAYING sehingga otomatis berhenti saat PAUSED.
 * Mutasi dilakukan di dalam {@code ctx.write(...)}; field volatile agar aman dibaca thread render.
 */
public class GameTimer {
    private final long durationMs;
    private volatile long remainingMs;

    public GameTimer() { this(GameConfig.GAME_DURATION_S * 1000L); }

    public GameTimer(long durationMs) {
        if (durationMs <= 0) {
            throw new IllegalArgumentException("durasi harus positif");
        }
        this.durationMs = durationMs;
        this.remainingMs = durationMs;
    }

    /** Kurangi sisa waktu sebesar {@code deltaMs} (tidak turun di bawah 0). */
    public void tick(long deltaMs) {
        if (deltaMs > 0) {
            remainingMs = Math.max(0, remainingMs - deltaMs);
        }
    }

    public long getRemainingMs() { return remainingMs; }

    /** Sisa waktu dalam detik, dibulatkan ke atas (untuk HUD dan bonus skor). */
    public int getRemainingSeconds() { return (int) Math.ceil(remainingMs / 1000.0); }

    public boolean isExpired() { return remainingMs <= 0; }

    public void reset() { remainingMs = durationMs; }
}
