package com.nangorblast.entity.bomb;

import com.nangorblast.core.GameConfig;
import com.nangorblast.entity.player.Player;
import com.nangorblast.util.Position;

/**
 * Fuse: 3s
 * Range: mengikuti blastRange milik player
 * Damage: 1 ketika Draco vulnerable
 * (F02.2.1)
 */
public class NormalBomb extends Bomb {

    public NormalBomb(Position position, Player owner, int blastRange) {
        super(position, BombType.NORMAL, owner, GameConfig.NORMAL_FUSE_MS, blastRange);
    }

    @Override
    public int getBossDamage() {
        return GameConfig.BOSS_DAMAGE_NORMAL_BOMB;
    }
}
