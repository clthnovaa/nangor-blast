package com.nangorblast.entity.block;

import com.nangorblast.core.GameContext;
import com.nangorblast.core.GameEvent;
import com.nangorblast.entity.bomb.BombType;
import com.nangorblast.util.Position;

import java.util.Objects;

// (D) Block yang hancur oleh bomb apapun (F04.2.2)
public class DestructibleBlock extends Block {

    public DestructibleBlock(Position position) {
        super(position);
    }

    @Override
    public void onHitByExplosion(BombType bombType, GameContext ctx) {
        if (!active) {
            return;
        }
        Objects.requireNonNull(ctx, "ctx");
        ctx.getMap().removeBlock(position);
        ctx.getEventBus().publish(new GameEvent.BlockDestroyed(position, this));
    }
}
