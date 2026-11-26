package com.nangorblast.entity.explosion;

import com.nangorblast.core.GameContext;
import com.nangorblast.entity.block.Block;
import com.nangorblast.entity.bomb.Bomb;
import com.nangorblast.map.GameMap;
import com.nangorblast.util.Direction;
import com.nangorblast.util.Position;

import java.util.*;
import java.util.logging.Logger;

/**
 * Menghitung penyebaran ledakan
 * Menghancurkan block sesuai (F03.2)
 * Memicu chain reaction
 */
public class ExplosionCalculator {
    private static final Logger log = Logger.getLogger(ExplosionCalculator.class.getName());
    private static final int MAX_CHAIN_BOMBS = 32;

    private ExplosionCalculator() {}

    public static Explosion computeAndApply(Bomb bomb, GameContext ctx, Set<Bomb> triggeredBombs) {
        Objects.requireNonNull(bomb, "bomb");
        Objects.requireNonNull(ctx, "ctx");
        Objects.requireNonNull(triggeredBombs, "triggeredBombs");

        GameMap map = ctx.getMap();
        Position origin = bomb.getPosition();
        Set<Position> affectedTiles = new HashSet<>();
        affectedTiles.add(origin);

        for (Direction dir : Direction.values()) {
            Position current = origin;
            for (int step = 1; step <= bomb.getBlastRange(); step++) {
                current = current.move(dir);
                if (!map.inBounds(current)) {
                    break;
                }

                Optional<Block> blockOpt = map.getBlockAt(current);
                if (blockOpt.isPresent() && blockOpt.get().blocksExplosion()) {
                    blockOpt.get().onHitByExplosion(bomb.getType(), ctx);
                    break;
                }

                affectedTiles.add(current);
            }
        }

        Explosion explosion = new Explosion(
                origin,
                bomb.getBlastRange(),
                bomb.getOwner(),
                bomb.getType(),
                bomb.getBossDamage(),
                affectedTiles);
        explosion.applyDamage(ctx);

        // Chain reaction (F03.2.6)
        List<Bomb> toChain = new ArrayList<>();
        for (Bomb other : ctx.getBombs()) {
            if (other.isActive()
                    && !other.isExploded()
                    && affectedTiles.contains(other.getPosition())
                    && !triggeredBombs.contains(other)) {
                toChain.add(other);
            }
        }
        for (Bomb chained : toChain) {
            if (triggeredBombs.size() >= MAX_CHAIN_BOMBS) {
                log.warning("Batas chain reaction tercapai (" + MAX_CHAIN_BOMBS + ")");
                break;
            }
            chained.triggerExplosion(ctx, triggeredBombs);
        }

        return explosion;
    }
}
