package com.nangorblast.core;

import com.nangorblast.entity.bomb.Bomb;
import com.nangorblast.entity.enemy.Enemy;
import com.nangorblast.entity.explosion.Explosion;
import com.nangorblast.entity.player.Player;
import com.nangorblast.entity.powerup.PowerUp;
import com.nangorblast.map.GameMap;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.function.Supplier;

/**
 * Satu-satunya pemegang state dunia + satu-satunya lock ({@code ReentrantReadWriteLock}).
 *
 * <ul>
 *   <li>Semua perubahan state: {@link #write(Runnable)}.</li>
 *   <li>Semua pembacaan untuk render: {@link #read(Supplier)}.</li>
 *   <li>Jangan memanggil {@code write} di dalam {@code read} (read-lock tidak bisa di-upgrade, deadlock).</li>
 *   <li>Tidak boleh {@code Thread.sleep} di dalam lock.</li>
 * </ul>
 * List yang dikembalikan getter adalah list asli (thread-safe untuk iterasi), tapi
 * modifikasinya tetap harus di dalam {@code write}.
 */
public class GameContext {
    private final GameMap map;
    private final Player player;
    private final List<Enemy> enemies = new CopyOnWriteArrayList<>();
    private final List<Bomb> bombs = new CopyOnWriteArrayList<>();
    private final List<Explosion> explosions = new CopyOnWriteArrayList<>();
    private final List<PowerUp> powerUps = new CopyOnWriteArrayList<>();
    private final EventBus eventBus = new EventBus();
    private final ScoreManager score = new ScoreManager(eventBus);
    private final GameTimer timer = new GameTimer();
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
    private volatile GameState state = GameState.MENU;

    public GameContext(GameMap map, Player player) {
        this.map = Objects.requireNonNull(map, "map");
        this.player = Objects.requireNonNull(player, "player");
    }

    public GameMap getMap() { return map; }

    public Player getPlayer() { return player; }

    public List<Enemy> getEnemies() { return enemies; }

    public List<Bomb> getBombs() { return bombs; }

    public List<Explosion> getExplosions() { return explosions; }

    public List<PowerUp> getPowerUps() { return powerUps; }

    public EventBus getEventBus() { return eventBus; }

    public ScoreManager getScore() { return score; }

    public GameTimer getTimer() { return timer; }

    // ---------- lock ----------

    /** Jalankan {@code action} di bawah read-lock dan kembalikan hasilnya. */
    public <R> R read(Supplier<R> action) {
        Lock l = lock.readLock();
        l.lock();
        try {
            return action.get();
        } finally {
            l.unlock();
        }
    }

    /** Jalankan {@code action} di bawah write-lock. */
    public void write(Runnable action) {
        Lock l = lock.writeLock();
        l.lock();
        try {
            action.run();
        } finally {
            l.unlock();
        }
    }

    // ---------- state ----------

    public GameState getState() { return state; }

    /**
     * Pindah state. Memanggil ini di dalam {@code write} dianjurkan agar konsisten dengan loop lain.
     *
     * @throws IllegalStateException kalau transisi tidak sah ({@link GameState#canTransitionTo})
     */
    public void transitionTo(GameState next) {
        GameState current = state;
        if (!current.canTransitionTo(next)) {
            throw new IllegalStateException("Transisi tidak sah: " + current + " -> " + next);
        }
        state = next;
    }

    public void pause() { write(() -> transitionTo(GameState.PAUSED)); }

    public void resume() { write(() -> transitionTo(GameState.PLAYING)); }

    // ---------- helper dunia ----------

    /** Kurangi timer game. Diabaikan kalau state bukan PLAYING (jadi berhenti saat PAUSED). */
    public void tickTimer(long deltaMs) {
        write(() -> {
            if (state.isRunning()) {
                timer.tick(deltaMs);
            }
        });
    }

    /** True kalau semua musuh (5 normal + boss) sudah mati. */
    public boolean areAllEnemiesDefeated() {
        return read(() -> enemies.stream().noneMatch(Enemy::isAlive));
    }

    /**
     * Buang musuh yang sudah mati dari dunia dan publikasikan event kill (skor dihitung dari event ini).
     * Dipanggil engine tiap tick, di dalam {@code write}.
     */
    public void sweepDeadEnemies() {
        for (Enemy e : enemies) {
            if (!e.isAlive()) {
                enemies.remove(e);
                if (e.getDeathEventType() == GameEventType.BOSS_KILLED) {
                    eventBus.publish(new GameEvent.BossKilled(e));
                } else {
                    eventBus.publish(new GameEvent.EnemyKilled(e));
                }
            }
        }
    }
}
