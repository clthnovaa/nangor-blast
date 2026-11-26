package com.nangorblast.entity.bomb;

import com.nangorblast.core.GameConfig;
import com.nangorblast.entity.player.Player;
import com.nangorblast.util.Position;

/**
 * Fuse: 4.5s
 * Range: 2 lebih jauh dari normal bomb (max 7)
 * Damage: 2 ketika Draco vulnerable
 * Menghancurkan Reinforced Block
 * (F02.2.2)
 */
public class PumpedBomb extends Bomb {

    public PumpedBomb(Position position, Player owner, int playerBlastRange) {
        super(
                position,
                BombType.PUMPED,
                owner,
                GameConfig.PUMPED_FUSE_MS,
                Math.min(playerBlastRange + GameConfig.PUMPED_RANGE_BONUS, GameConfig.PUMPED_RANGE_MAX));
    }

    @Override
    public int getBossDamage() {
        return GameConfig.BOSS_DAMAGE_PUMPED_BOMB;
    }
}
