package com.nangorblast.entity.bomb;

import com.nangorblast.core.GameConfig;
import com.nangorblast.core.GameContext;
import com.nangorblast.entity.player.Player;
import com.nangorblast.util.Position;

/**
 * Fuse: tidak ada
 * Range: mengikuti blastRange milik player
 * Damage: 1 ketika Draco vulnerable (sama seperti normal bomb)
 * Hanya meledak saat di-detonate atau terkena chain reaction
 * (F02.2.3)
 */
public class RemoteBomb extends Bomb {

    public RemoteBomb(Position position, Player owner, int blastRange) {
        super(position, BombType.REMOTE, owner, 0L, blastRange);
    }

    // Tidak menghitung mundur fuse time
    @Override
    public void update(long deltaMs, GameContext ctx) {
        // Hanya meledak ketika detonate dijalankan atau terkena chain reaction (tetap meluncur jika ditendang)
        updateSlide(deltaMs, ctx);
    }

    public void detonate(GameContext ctx) {
        triggerExplosion(ctx);
    }

    @Override
    public int getBossDamage() {
        return GameConfig.BOSS_DAMAGE_NORMAL_BOMB;
    }
}
