package com.nangorblast.entity.enemy;

import com.nangorblast.core.GameContext;
import com.nangorblast.map.GameMap;
import com.nangorblast.util.Direction;
import com.nangorblast.util.Position;
import java.util.HashSet;
import java.util.Set;

/** Pola serangan 2: Semburan api lurus ke arah pemain (tertahan oleh block). */
public class FireBreathAttack implements AttackPattern {
    private final int damage = 1;

    @Override
    public String getName() { return "Fire Breath"; }

    @Override
    public boolean isUsable(BossEnemy boss, GameContext ctx) {
        return true;
    }

    @Override
    public Set<Position> computeTargetTiles(BossEnemy boss, GameContext ctx) {
        Set<Position> targets = new HashSet<>();
        GameMap map = ctx.getMap();
        Position origin = boss.getPosition();
        Direction dir = resolveDirectionToward(origin, ctx.getPlayer().getPosition());
        boss.setDirection(dir);

        int range = boss.getCurrentPhase() >= 2 ? 7 : 5;
        Position current = origin;
        for (int i = 0; i < range; i++) {
            current = current.move(dir);
            if (map.blocksExplosion(current)) {
                break;
            }
            targets.add(current);

            // Fase 2: semburan melebar ke sisi kiri-kanan jalur api
            if (boss.getCurrentPhase() >= 2 && i >= 1) {
                Direction left = perpendicularLeft(dir);
                Direction right = left.opposite();
                Position side1 = current.move(left);
                Position side2 = current.move(right);
                if (map.isWalkable(side1)) {
                    targets.add(side1);
                }
                if (map.isWalkable(side2)) {
                    targets.add(side2);
                }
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
        return phase >= 2 ? 1000L : 1200L;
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

    private Direction perpendicularLeft(Direction d) {
        return switch (d) {
            case UP -> Direction.LEFT;
            case DOWN -> Direction.RIGHT;
            case LEFT -> Direction.DOWN;
            case RIGHT -> Direction.UP;
        };
    }
}
