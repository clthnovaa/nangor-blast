package com.nangorblast.entity.enemy;

import com.nangorblast.core.GameContext;
import com.nangorblast.map.GameMap;
import com.nangorblast.util.Direction;
import com.nangorblast.util.Position;
import java.util.HashSet;
import java.util.Set;

/** Pola serangan 3: Kepakan sayap menghasilkan gelombang angin silang 4 arah. */
public class WingGustAttack implements AttackPattern {
    private final int damage = 1;

    @Override
    public String getName() { return "Wing Gust"; }

    @Override
    public boolean isUsable(BossEnemy boss, GameContext ctx) {
        return true;
    }

    @Override
    public Set<Position> computeTargetTiles(BossEnemy boss, GameContext ctx) {
        Set<Position> targets = new HashSet<>();
        GameMap map = ctx.getMap();
        Position origin = boss.getPosition();
        int range = boss.getCurrentPhase() >= 2 ? 5 : 4;

        for (Direction dir : Direction.values()) {
            Position current = origin;
            for (int step = 0; step < range; step++) {
                current = current.move(dir);
                if (map.blocksExplosion(current)) {
                    break;
                }
                targets.add(current);
            }
        }

        // Fase 2: tambah pusaran angin diagonal 2 petak
        if (boss.getCurrentPhase() >= 2) {
            int[][] diagonals = {{-1, -1}, {-2, -2}, {1, -1}, {2, -2}, {-1, 1}, {-2, 2}, {1, 1}, {2, 2}};
            for (int[] d : diagonals) {
                Position diag = new Position(origin.x() + d[0], origin.y() + d[1]);
                if (map.isWalkable(diag)) {
                    targets.add(diag);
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
        return phase >= 2 ? 800L : 1000L;
    }

    @Override
    public boolean makesBossVulnerable() { return false; }
}
