package com.nangorblast.entity.bomb;

import com.nangorblast.entity.player.Player;
import com.nangorblast.util.Position;

import java.util.Objects;

public final class BombFactory {
    private BombFactory() {}

    /**
     *
     * @param type jenis bomb
     * @param position posisi bomb
     * @param owner pemilik bomb
     * @param playerBlastRange blastRange player
     * @return NormalBomb/PumpedBomb/RemoteBomb
     */
    public static Bomb createBomb(BombType type, Position position, Player owner, int playerBlastRange) {
        Objects.requireNonNull(type, "type");
        return switch (type) {
            case NORMAL -> new NormalBomb(position, owner, playerBlastRange);
            case PUMPED -> new PumpedBomb(position, owner, playerBlastRange);
            case REMOTE -> new RemoteBomb(position, owner, playerBlastRange);
        };
    }
}
