package com.nangorblast.entity.powerup;

import com.nangorblast.entity.player.Player;

/** Remote Detonator: membuka kemampuan player memakai Remote Bomb. */
public class RemoteDetonatorEffect implements PowerUpEffect {

    @Override
    public void apply(Player player) {
        player.unlockRemote();
    }
}
