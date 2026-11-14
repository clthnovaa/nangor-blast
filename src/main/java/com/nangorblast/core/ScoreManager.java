package com.nangorblast.core;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Menghitung skor (F08). Hanya mengurus skor (SRP): mendengarkan event kill lewat
 * {@link EventBus}; bonus sisa nyawa & waktu hanya diberikan saat WIN.
 */
public final class ScoreManager {
    private final AtomicInteger score = new AtomicInteger();
    private final AtomicBoolean winBonusApplied = new AtomicBoolean();

    public ScoreManager(EventBus bus) {
        bus.subscribe(GameEvent.EnemyKilled.class, e -> addScore(e.enemy().getScoreValue()));
        bus.subscribe(GameEvent.BossKilled.class, e -> addScore(e.boss().getScoreValue()));
    }

    public void addScore(int points) { score.addAndGet(points); }

    public int getScore() { return score.get(); }

    /** Bonus kemenangan: sisa nyawa × 100 + sisa detik × 10. */
    public static int calculateWinBonus(int remainingLives, int remainingSeconds) {
        return Math.max(0, remainingLives) * GameConfig.SCORE_PER_REMAINING_LIFE
                + Math.max(0, remainingSeconds) * GameConfig.SCORE_PER_REMAINING_SECOND;
    }

    /**
     * Tambahkan bonus kemenangan sekali saja.
     *
     * @return bonus yang ditambahkan (0 kalau sudah pernah diberikan)
     */
    public int applyWinBonus(int remainingLives, int remainingSeconds) {
        if (!winBonusApplied.compareAndSet(false, true)) {
            return 0;
        }
        int bonus = calculateWinBonus(remainingLives, remainingSeconds);
        addScore(bonus);
        return bonus;
    }
}
