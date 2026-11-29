package com.nangorblast.entity.enemy;

import com.nangorblast.core.GameContext;
import com.nangorblast.entity.bomb.Bomb;
import com.nangorblast.map.GameMap;
import com.nangorblast.util.Direction;
import com.nangorblast.util.Position;
import java.util.HashSet;
import java.util.Set;

/** Pola serangan 4: Draco terbang menyambar area posisi pemain dan mendarat di sana. */
public class SwoopAttack implements AttackPattern {
    private final int damage = 1;
    private Position plannedLanding;

    @Override
    public String getName() { return "Swoop Attack"; }

    @Override
    public boolean isUsable(BossEnemy boss, GameContext ctx) {
        return boss.getPosition().manhattan(ctx.getPlayer().getPosition()) >= 2;
    }

    @Override
    public Set<Position> computeTargetTiles(BossEnemy boss, GameContext ctx) {
        Set<Position> targets = new HashSet<>();
        GameMap map = ctx.getMap();
        Position center = ctx.getPlayer().getPosition();
        plannedLanding = map.isWalkable(center) ? center : null;

        if (map.isWalkable(center)) {
            targets.add(center);
        }
        for (Direction d : Direction.values()) {
            Position adj = center.move(d);
            if (map.isWalkable(adj)) {
                targets.add(adj);
                if (plannedLanding == null) {
                    plannedLanding = adj;
                }
            }
        }

        // Fase 2: area tumbukan meluas jadi kotak 3x3
        if (boss.getCurrentPhase() >= 2) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    Position area = new Position(center.x() + dx, center.y() + dy);
                    if (map.isWalkable(area)) {
                        targets.add(area);
                    }
                }
            }
        }
        return targets;
    }

    @Override
    public void execute(BossEnemy boss, Set<Position> targets, GameContext ctx) {
        if (plannedLanding != null && isSafeLanding(plannedLanding, ctx)) {
            boss.setPosition(plannedLanding);
        }
        boss.damagePlayerInTargets(ctx, damage);
    }

    private boolean isSafeLanding(Position p, GameContext ctx) {
        if (!ctx.getMap().isWalkable(p)) {
            return false;
        }
        for (Bomb b : ctx.getBombs()) {
            if (b.isActive() && b.getPosition().equals(p)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public long getDurationMs(int phase) {
        return phase >= 2 ? 750L : 950L;
    }

    @Override
    public boolean makesBossVulnerable() { return true; }
}
