package com.nangorblast.entity.enemy;

import com.nangorblast.core.GameContext;
import com.nangorblast.util.Position;
import java.util.Set;

/** Kontrak strategi pola serangan BossEnemy (Strategy Pattern). */
public interface AttackPattern {
    String getName();

    boolean isUsable(BossEnemy boss, GameContext ctx);

    Set<Position> computeTargetTiles(BossEnemy boss, GameContext ctx);

    void execute(BossEnemy boss, Set<Position> targets, GameContext ctx);

    long getDurationMs(int phase);

    boolean makesBossVulnerable();
}
