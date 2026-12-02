package com.nangorblast.entity.enemy;

import com.nangorblast.util.Direction;
import com.nangorblast.util.Position;
import java.util.Objects;
import java.util.Optional;

/** Normal Enemy yang hanya berpatroli mengikuti {@link PatrolRoute}, tidak mengejar player. */
public class PatrolEnemy extends NormalEnemy {

    private final PatrolRoute route;

    /**
     * @param position posisi awal
     * @param route    jalur patroli
     */
    public PatrolEnemy(Position position, PatrolRoute route) {
        super(position);
        this.route = Objects.requireNonNull(route, "route");
    }

    @Override
    protected Optional<Direction> decideNextMove(EnemyWorld world) {
        return patrolStep(route, world);
    }
}
