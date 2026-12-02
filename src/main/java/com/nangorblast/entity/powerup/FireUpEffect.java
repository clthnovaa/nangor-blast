package com.nangorblast.entity.powerup;

import com.nangorblast.entity.player.Player;

/** Fire Up: menambah blast range player sebanyak 1 tile (batas maksimum diatur Player). */
public class FireUpEffect implements PowerUpEffect {

    @Override
    public void apply(Player player) {
        player.increaseBlastRange();
    }
}
