package com.nangorblast.entity.player;

import com.nangorblast.core.GameConfig;
import com.nangorblast.entity.DamageSource;
import com.nangorblast.entity.Damageable;
import com.nangorblast.entity.Entity;
import com.nangorblast.util.Position;

/**
 * PLACEHOLDER dari A1 supaya modul core bisa compile. Milik A2:
 * ganti seluruh isi class ini dengan implementasi Player (F01).
 */
public class Player extends Entity implements Damageable {
    private int lives = GameConfig.PLAYER_START_LIVES;

    public Player(Position start) { super(start); }

    @Override
    public void takeDamage(int amount, DamageSource source) { lives = Math.max(0, lives - 1); }

    @Override
    public boolean isAlive() { return lives > 0; }

    public int getLives() { return lives; }
}
