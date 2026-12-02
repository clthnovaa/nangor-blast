package com.nangorblast.entity.enemy;

import com.nangorblast.core.GameContext;
import com.nangorblast.entity.bomb.Bomb;
import com.nangorblast.entity.player.Player;
import com.nangorblast.util.Position;
import java.util.Objects;

/** Adapter: menampilkan {@link GameContext} sebagai {@link EnemyWorld}. */
final class ContextEnemyWorld implements EnemyWorld {

    private final GameContext ctx;

    ContextEnemyWorld(GameContext ctx) {
        this.ctx = Objects.requireNonNull(ctx, "ctx");
    }

    @Override
    public boolean isWalkable(Position position) {
        return ctx.getMap().isWalkable(position);
    }

    @Override
    public boolean hasBombAt(Position position) {
        for (Bomb bomb : ctx.getBombs()) {
            if (bomb.isActive() && bomb.getPosition().equals(position)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public Player getPlayer() {
        return ctx.getPlayer();
    }
}
