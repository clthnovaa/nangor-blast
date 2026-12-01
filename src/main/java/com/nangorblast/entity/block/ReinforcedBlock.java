package com.nangorblast.entity.block;

import com.nangorblast.core.GameContext;
import com.nangorblast.core.GameEvent;
import com.nangorblast.entity.bomb.BombType;
import com.nangorblast.util.Position;

import java.util.Objects;

// (R) Block yang hanya hancur oleh Pumped Bomb (F04.2.3)
public class ReinforcedBlock extends Block {

    public ReinforcedBlock(Position position) {
        super(position);
    }

    @Override
    public void onHitByExplosion(BombType bombType, GameContext ctx) {
        if (!active || bombType != BombType.PUMPED) {
            return;
        }
        Objects.requireNonNull(ctx, "ctx");
        ctx.getMap().removeBlock(position);
        ctx.getEventBus().publish(new GameEvent.BlockDestroyed(position, this));
    }
}
