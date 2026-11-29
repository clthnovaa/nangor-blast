package com.nangorblast.entity.block;

import com.nangorblast.core.GameContext;
import com.nangorblast.entity.bomb.BombType;

import com.nangorblast.entity.Entity;
import com.nangorblast.entity.Obstacle;
import com.nangorblast.util.Position;

/**
 * PLACEHOLDER dari A1 (agar core/map compile). Milik A3: ganti isinya dengan
 * Block abstract + Indestructible/Destructible/ReinforcedBlock (F04).
 */
public abstract class Block extends Entity implements Obstacle {
    protected Block(Position position) { super(position); }

    @Override
    public boolean blocksMovement() {
        return active;
    }

    @Override
    public boolean blocksExplosion() {
        return active;
    }

    // Reaksi ketika block terkena ledakan
    public void onHitByExplosion(BombType bombType, GameContext ctx) {
        // Default: IndestructibleBlock
    }
}

