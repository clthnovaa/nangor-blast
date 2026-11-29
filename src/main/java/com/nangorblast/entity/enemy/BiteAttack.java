package com.nangorblast.entity.enemy;

import com.nangorblast.core.GameContext;
import com.nangorblast.map.GameMap;
import com.nangorblast.util.Direction;
import com.nangorblast.util.Position;
import java.util.HashSet;
import java.util.Set;

/** Pola serangan 1: Gigitan jarak dekat di sekeliling tubuh Draco. */
public class BiteAttack implements AttackPattern {
    private final int damage = 1;

    @Override
    public String getName() { return "Bite Attack"; }

    @Override
    public boolean isUsable(BossEnemy boss, GameContext ctx) {
        return boss.getPosition().manhattan(ctx.getPlayer().getPosition()) <= 4;
    }

    @Override
    public Set<Position> computeTargetTiles(BossEnemy boss, GameContext ctx) {
        Set<Position> targets = new HashSet<>();
        GameMap map = ctx.getMap();
        Position origin = boss.getPosition();

        // Area 3x3 di sekitar Draco (kecuali tile pusat bos)
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                if (dx == 0 && dy == 0) {
                    continue;
                }
                Position p = new Position(origin.x() + dx, origin.y() + dy);
                if (map.isWalkable(p)) {
                    targets.add(p);
                }
            }
        }

        // Fase 2: jangkauan gigitan memanjang 1 petak lagi ke arah player
        if (boss.getCurrentPhase() >= 2) {
            Direction towardPlayer = resolveDirectionToward(origin, ctx.getPlayer().getPosition());
            boss.setDirection(towardPlayer);
            Position lunge = origin.move(towardPlayer).move(towardPlayer);
            if (map.isWalkable(lunge)) {
                targets.add(lunge);
            }
        }
        return targets;
    }

    @Override
    public void execute(BossEnemy boss, Set<Position> targets, GameContext ctx) {
        boss.damagePlayerInTargets(ctx, damage);
    }

    @Override
    public long getDurationMs(int phase) {
        return phase >= 2 ? 700L : 900L;
    }

    @Override
    public boolean makesBossVulnerable() { return true; }

    private Direction resolveDirectionToward(Position from, Position to) {
        int dx = to.x() - from.x();
        int dy = to.y() - from.y();
        if (Math.abs(dx) >= Math.abs(dy)) {
            return dx >= 0 ? Direction.RIGHT : Direction.LEFT;
        }
        return dy >= 0 ? Direction.DOWN : Direction.UP;
    }
}
