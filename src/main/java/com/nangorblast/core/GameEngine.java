package com.nangorblast.core;

import com.nangorblast.entity.player.Player;
import com.nangorblast.exception.InvalidMapException;
import com.nangorblast.map.MapLoader;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Penggerak permainan (F00.2 inisialisasi, F00.4 restart, F09.3 game loop paralel, F09.4 cek WIN/LOSE).
 *
 * <p>Mengikuti flowchart F09.3: tiap kotak adalah <em>satu thread bernama</em> yang dijalankan lewat
 * {@link ScheduledExecutorService}. Engine hanya bergantung pada interface {@link Loop} (prinsip D),
 * jadi modul lain mendaftarkan loop-nya sendiri sebelum {@link #start()}:
 *
 * <table>
 *   <caption>Thread (context.md §7)</caption>
 *   <tr><th>Nama thread</th><th>PIC</th><th>Cara mendaftar</th><th>pausable</th></tr>
 *   <tr><td>user-input</td><td>A2</td><td>{@link #registerBackgroundTask}</td><td>-</td></tr>
 *   <tr><td>player-action (50 ms)</td><td>A2</td><td>{@link #registerLoop}</td><td><b>false</b>, agar perintah resume tetap diproses</td></tr>
 *   <tr><td>enemy-loop (100 ms)</td><td>A5 + A4</td><td>{@link #registerLoop}</td><td>true</td></tr>
 *   <tr><td>bomb-map-loop (50 ms)</td><td>A3</td><td>{@link #registerLoop}</td><td>true</td></tr>
 *   <tr><td>print-map (~30 fps)</td><td>A2</td><td>{@link #registerLoop}</td><td>false, agar layar pause tetap tergambar</td></tr>
 *   <tr><td>game-timer (1 dtk)</td><td>A1</td><td>bawaan engine</td><td>true</td></tr>
 *   <tr><td>game-process (50 ms)</td><td>A1</td><td>bawaan engine: IS GAME OVER?</td><td>true</td></tr>
 * </table>
 *
 * <p>Loop <em>pausable</em> tidak dipanggil saat state bukan PLAYING, sehingga semua timer yang dihitung
 * dari {@code deltaMs} otomatis berhenti saat PAUSED (F09.5). Loop menerima {@link GameContext} lewat
 * parameter, jangan disimpan, karena {@link #restart()} membuat context baru.
 */
public class GameEngine {

    /** Satu tick sebuah thread. {@code deltaMs} = waktu sejak tick sebelumnya milik thread yang sama. */
    @FunctionalInterface
    public interface Loop {
        void tick(long deltaMs, GameContext ctx);
    }

    /** Hasil akhir permainan, dikirim ke game-over listener. {@code state} = WIN atau LOSE. */
    public record GameResult(GameState state, int score) { }

    private record LoopSpec(String name, long periodMs, boolean pausable, Loop loop) { }

    private record TaskSpec(String name, Runnable task) { }

    private static final Logger log = Logger.getLogger(GameEngine.class.getName());
    private static final long SHUTDOWN_WAIT_MS = 2000;

    private final MapLoader mapLoader;
    private final String mapPath;
    private final List<LoopSpec> loops = new CopyOnWriteArrayList<>();
    private final List<TaskSpec> tasks = new CopyOnWriteArrayList<>();
    private final List<Consumer<GameContext>> contextListeners = new CopyOnWriteArrayList<>();
    private final List<Consumer<GameResult>> gameOverListeners = new CopyOnWriteArrayList<>();
    /** Thread pengendali (stop/restart/akhir game) agar tidak pernah menunggu dirinya sendiri. */
    private final ExecutorService control = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "engine-control");
        t.setDaemon(true);
        return t;
    });

    private volatile List<ScheduledExecutorService> executors = List.of();
    private volatile GameContext context;

    public GameEngine(MapLoader mapLoader) {
        this(mapLoader, GameConfig.MAP_PATH);
    }

    public GameEngine(MapLoader mapLoader, String mapPath) {
        this.mapLoader = Objects.requireNonNull(mapLoader, "mapLoader");
        this.mapPath = Objects.requireNonNull(mapPath, "mapPath");
    }

    // ---------- pendaftaran (sebelum start; berlaku mulai start/restart berikutnya) ----------

    /**
     * Daftarkan loop periodik dengan thread bernama.
     *
     * @param pausable true = tidak dipanggil saat state bukan PLAYING
     */
    public void registerLoop(String threadName, long periodMs, boolean pausable, Loop loop) {
        checkName(threadName);
        if (periodMs <= 0) {
            throw new IllegalArgumentException("periodMs harus positif");
        }
        loops.add(new LoopSpec(threadName, periodMs, pausable, Objects.requireNonNull(loop, "loop")));
    }

    /** Daftarkan tugas panjang satu kali jalan (mis. {@code user-input} yang membaca keyboard). */
    public void registerBackgroundTask(String threadName, Runnable task) {
        checkName(threadName);
        tasks.add(new TaskSpec(threadName, Objects.requireNonNull(task, "task")));
    }

    /**
     * Dipanggil setiap world baru dibuat (start dan restart), sebelum thread jalan. Tempat modul lain
     * subscribe ke {@code EventBus} milik context baru. Listener harus cepat dan tidak memblokir.
     */
    public void addContextListener(Consumer<GameContext> listener) {
        contextListeners.add(Objects.requireNonNull(listener, "listener"));
    }

    /**
     * Dipanggil sekali saat game berakhir (WIN/LOSE), setelah semua thread dihentikan.
     * Listener harus cepat dan <b>tidak boleh memblokir</b> (mis. menunggu input); tampilkan
     * layar lewat thread lain, atau restart akan tertahan.
     */
    public void addGameOverListener(Consumer<GameResult> listener) {
        gameOverListeners.add(Objects.requireNonNull(listener, "listener"));
    }

    // ---------- siklus hidup ----------

    /**
     * Muat map, buat world baru, set state PLAYING lalu jalankan semua thread.
     *
     * @throws InvalidMapException kalau map gagal dimuat/divalidasi (F00.3)
     * @throws IllegalStateException kalau engine sudah berjalan
     */
    public synchronized void start() throws InvalidMapException {
        if (isRunning()) {
            throw new IllegalStateException("Engine sudah berjalan");
        }
        initialize();
        startThreads();
    }

    /** Mulai ulang dari awal (F00.4). Berjalan di thread pengendali; aman dipanggil dari thread game mana pun. */
    public void restart() {
        control.execute(() -> {
            stopThreads(true);
            try {
                synchronized (this) {
                    initialize();
                    startThreads();
                }
            } catch (InvalidMapException e) {
                log.log(Level.SEVERE, "Restart gagal: map tidak valid", e);
            }
        });
    }

    /** Pause (F09.5). Diabaikan kalau state bukan PLAYING. */
    public void pause() {
        GameContext ctx = context;
        if (ctx == null) {
            return;
        }
        ctx.write(() -> {
            if (ctx.getState() == GameState.PLAYING) {
                ctx.transitionTo(GameState.PAUSED);
            }
        });
    }

    /** Resume (F09.5). Diabaikan kalau state bukan PAUSED. */
    public void resume() {
        GameContext ctx = context;
        if (ctx == null) {
            return;
        }
        ctx.write(() -> {
            if (ctx.getState() == GameState.PAUSED) {
                ctx.transitionTo(GameState.PLAYING);
            }
        });
    }

    /** Hentikan semua thread dan tunggu selesai. Jangan dipanggil dari thread milik engine sendiri. */
    public void stop() {
        stopThreads(true);
    }

    /** True selama thread-thread game masih berjalan. */
    public boolean isRunning() { return !executors.isEmpty(); }

    /** Context world saat ini, atau null kalau belum pernah di-start. */
    public GameContext getContext() { return context; }

    // ---------- internal ----------

    /** F00.2: muat map, siapkan world baru, state PLAYING. */
    private void initialize() throws InvalidMapException {
        GameContext ctx = mapLoader.load(mapPath);
        for (Consumer<GameContext> listener : contextListeners) {
            try {
                listener.accept(ctx);
            } catch (RuntimeException e) {
                log.log(Level.SEVERE, "Context listener gagal", e);
            }
        }
        ctx.transitionTo(GameState.PLAYING);
        context = ctx;
    }

    private void startThreads() {
        List<ScheduledExecutorService> started = new ArrayList<>();
        for (TaskSpec t : tasks) {
            ScheduledExecutorService ex = newExecutor(t.name());
            ex.execute(() -> {
                try {
                    t.task().run();
                } catch (RuntimeException e) {
                    log.log(Level.SEVERE, "Task " + t.name() + " berhenti karena error", e);
                }
            });
            started.add(ex);
        }
        List<LoopSpec> all = new ArrayList<>(loops);
        all.add(new LoopSpec("game-timer", GameConfig.GAME_TIMER_TICK_MS, true,
                (delta, ctx) -> ctx.tickTimer(delta)));
        all.add(new LoopSpec("game-process", GameConfig.GAME_PROCESS_TICK_MS, true, this::processGame));
        for (LoopSpec spec : all) {
            ScheduledExecutorService ex = newExecutor(spec.name());
            ex.scheduleAtFixedRate(wrap(spec), 0, spec.periodMs(), TimeUnit.MILLISECONDS);
            started.add(ex);
        }
        executors = List.copyOf(started);
    }

    private void stopThreads(boolean await) {
        List<ScheduledExecutorService> toStop = executors;
        executors = List.of();
        for (ScheduledExecutorService ex : toStop) {
            ex.shutdownNow();
        }
        if (!await) {
            return;
        }
        for (ScheduledExecutorService ex : toStop) {
            try {
                if (!ex.awaitTermination(SHUTDOWN_WAIT_MS, TimeUnit.MILLISECONDS)) {
                    log.warning("Ada thread yang belum berhenti setelah " + SHUTDOWN_WAIT_MS + " ms");
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    /** Bungkus loop: hitung delta, lewati kalau pause, dan jangan biarkan exception membunuh thread. */
    private Runnable wrap(LoopSpec spec) {
        long[] last = {System.nanoTime()}; // hanya diakses thread milik loop ini
        return () -> {
            long now = System.nanoTime();
            long delta = (now - last[0]) / 1_000_000L;
            last[0] = now;
            GameContext ctx = context;
            if (ctx == null || (spec.pausable() && !ctx.getState().isRunning())) {
                return;
            }
            try {
                spec.loop().tick(delta, ctx);
            } catch (RuntimeException e) {
                log.log(Level.SEVERE, "Loop " + spec.name() + " error", e);
            }
        };
    }

    /** Thread game-process: buang musuh mati lalu IS GAME OVER? (F09.4). */
    private void processGame(long deltaMs, GameContext ctx) {
        AtomicReference<GameState> outcome = new AtomicReference<>();
        ctx.write(() -> {
            if (!ctx.getState().isRunning()) {
                return;
            }
            ctx.sweepDeadEnemies();
            GameState next = evaluate(ctx);
            if (next != null) {
                ctx.transitionTo(next);
                if (next == GameState.WIN) {
                    Player player = ctx.getPlayer();
                    ctx.getScore().applyWinBonus(player.getLives(), ctx.getTimer().getRemainingSeconds());
                }
                outcome.set(next);
            }
        });
        GameState finished = outcome.get();
        if (finished != null) {
            finish(ctx, finished);
        }
    }

    /**
     * Aturan menang/kalah (dipanggil di dalam write-lock).
     * WIN: semua musuh mati DAN player hidup berdiri di exit. LOSE: player mati (nyawa habis) atau timer habis.
     * Kalau keduanya terpenuhi di tick yang sama, WIN didahulukan.
     */
    private static GameState evaluate(GameContext ctx) {
        Player player = ctx.getPlayer();
        boolean atExit = ctx.getMap().isExit(player.getPosition());
        if (player.isAlive() && atExit && ctx.areAllEnemiesDefeated()) {
            return GameState.WIN;
        }
        if (!player.isAlive() || ctx.getTimer().isExpired()) {
            return GameState.LOSE;
        }
        return null;
    }

    private void finish(GameContext ctx, GameState state) {
        GameResult result = new GameResult(state, ctx.getScore().getScore());
        log.info("Game selesai: " + state + ", skor " + result.score());
        control.execute(() -> {
            stopThreads(true);
            for (Consumer<GameResult> listener : gameOverListeners) {
                try {
                    listener.accept(result);
                } catch (RuntimeException e) {
                    log.log(Level.SEVERE, "Game-over listener gagal", e);
                }
            }
        });
    }

    private static ScheduledExecutorService newExecutor(String name) {
        return Executors.newSingleThreadScheduledExecutor(r -> new Thread(r, name));
    }

    private static void checkName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Nama thread tidak boleh kosong");
        }
    }
}
