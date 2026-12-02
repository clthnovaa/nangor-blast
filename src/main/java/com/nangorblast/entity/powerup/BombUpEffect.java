package com.nangorblast.entity.powerup;

import com.nangorblast.entity.player.Player;

/** Bomb Up: menambah kapasitas bomb player sebanyak 1 (batas maksimum diatur Player). */
public class BombUpEffect implements PowerUpEffect {

    @Override
    public void apply(Player player) {
        player.increaseBombCapacity();
    }
}
