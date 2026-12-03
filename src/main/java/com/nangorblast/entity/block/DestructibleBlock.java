package com.nangorblast.entity.block;

import com.nangorblast.core.GameConfig;
import com.nangorblast.core.GameContext;
import com.nangorblast.core.GameEvent;
import com.nangorblast.entity.bomb.BombType;
import com.nangorblast.entity.powerup.PowerUp;
import com.nangorblast.entity.powerup.PowerUpType;
import com.nangorblast.util.Position;

import java.util.Objects;
import java.util.Random;

// (D) Block yang hancur oleh bomb apapun dan berpeluang 30% menjatuhkan power up (F04.2.2, F06.3)
public class DestructibleBlock extends Block {
    private final Random random;

    public DestructibleBlock(Position position) {
        this(position, new Random());
    }

    public DestructibleBlock(Position position, Random random) {
        super(position);
        this.random = Objects.requireNonNull(random, "random");
    }

    @Override
    public void onHitByExplosion(BombType bombType, GameContext ctx) {
        if (!active) {
            return;
        }
        Objects.requireNonNull(ctx, "ctx");
        ctx.getMap().removeBlock(position);

        if (random.nextDouble() < GameConfig.POWERUP_DROP_CHANCE) {
            PowerUpType[] types = PowerUpType.values();
            PowerUpType chosen = types[random.nextInt(types.length)];
            ctx.getPowerUps().add(new PowerUp(chosen, position));
        }

        ctx.getEventBus().publish(new GameEvent.BlockDestroyed(position, this));
    }
}
