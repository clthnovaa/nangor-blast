package com.nangorblast.entity.powerup;

import com.nangorblast.entity.player.Player;

/** Speed Up: menambah kecepatan player 50% dari kecepatan awal (batas +100% diatur Player). */
public class SpeedUpEffect implements PowerUpEffect {

    @Override
    public void apply(Player player) {
        player.increaseSpeed();
    }
}
