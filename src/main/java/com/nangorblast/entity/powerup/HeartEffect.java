package com.nangorblast.entity.powerup;

import com.nangorblast.entity.player.Player;

/** Heart: menambah nyawa player sebanyak 1 (batas maksimum diatur Player). */
public class HeartEffect implements PowerUpEffect {

    @Override
    public void apply(Player player) {
        player.addLife();
    }
}
