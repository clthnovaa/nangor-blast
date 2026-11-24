package com.nangorblast.entity.enemy;

import com.nangorblast.core.GameEventType;
import com.nangorblast.entity.DamageSource;
import com.nangorblast.entity.Damageable;
import com.nangorblast.entity.Entity;
import com.nangorblast.entity.Tickable;
import com.nangorblast.util.Position;

/**
 * Induk semua musuh. Diturunkan oleh {@code NormalEnemy} (A5) dan {@code BossEnemy} (A4).
 * Subclass wajib mengimplementasikan {@link #update}.
 */
public abstract class Enemy extends Entity implements Tickable, Damageable {
    private final int maxHealth;
    private final int scoreValue;
    private int health;

    protected Enemy(Position position, int maxHealth, int scoreValue) {
        super(position);
        if (maxHealth <= 0) {
            throw new IllegalArgumentException("maxHealth harus positif");
        }
        this.maxHealth = maxHealth;
        this.health = maxHealth;
        this.scoreValue = scoreValue;
    }

    /** Kurangi health. Subclass boleh override (mis. boss hanya kena saat rentan). */
    @Override
    public void takeDamage(int amount, DamageSource source) {
        if (!isAlive() || amount <= 0) {
            return;
        }
        health = Math.max(0, health - amount);
        if (health == 0) {
            active = false;
        }
    }

    @Override
    public boolean isAlive() { return health > 0; }

    public int getHealth() { return health; }

    public int getMaxHealth() { return maxHealth; }

    /** Poin yang didapat player saat musuh ini mati. */
    public int getScoreValue() { return scoreValue; }

    /** Event saat musuh mati. {@code BossEnemy} (A4) meng-override jadi BOSS_KILLED. */
    public GameEventType getDeathEventType() { return GameEventType.ENEMY_KILLED; }
}
