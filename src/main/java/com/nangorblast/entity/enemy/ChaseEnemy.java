package com.nangorblast.entity.enemy;

import com.nangorblast.entity.player.Player;
import com.nangorblast.util.Direction;
import com.nangorblast.util.Position;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Normal Enemy yang berpatroli, lalu mengejar player begitu player berada dalam jarak
 * {@value #CHASE_DETECTION_TILES} tile (jarak Manhattan). Saat player menjauh, enemy kembali
 * ke jalur patroli (pola State: {@link ChaseState}).
 *
 * <p>Keputusan arah diambil tiap interval gerak, sehingga perubahan state terjadi pada saat itu.
 */
public class ChaseEnemy extends NormalEnemy {

    // TODO: pindahkan ke GameConfig bila A1 menambahkannya.
    static final int CHASE_DETECTION_TILES = 3;

    private final PatrolRoute route;
    private ChaseState state = ChaseState.PATROL;
    private List<Position> currentPath = List.of();

    /**
     * @param position posisi awal
     * @param route    jalur patroli (juga tujuan kembali setelah mengejar)
     */
    public ChaseEnemy(Position position, PatrolRoute route) {
        super(position);
        this.route = Objects.requireNonNull(route, "route");
    }

    /** @return state saat ini */
    public ChaseState getState() {
        return state;
    }

    /** @return jalur ke player yang dihitung terakhir kali mengejar (tidak bisa diubah) */
    public List<Position> getCurrentPath() {
        return currentPath;
    }

    @Override
    protected Optional<Direction> decideNextMove(EnemyWorld world) {
        boolean inRange = isPlayerInRange(world);
        if (state == ChaseState.PATROL && inRange) {
            switchState(ChaseState.CHASE);
        } else if (state == ChaseState.CHASE && !inRange) {
            return returnToRoute(world);
        }
        return state == ChaseState.CHASE ? chasePlayer(world) : patrolStep(route, world);
    }

    private boolean isPlayerInRange(EnemyWorld world) {
        Player player = world.getPlayer();
        return player.isAlive() && position.manhattan(player.getPosition()) <= CHASE_DETECTION_TILES;
    }

    private void switchState(ChaseState newState) {
        state = newState;
    }

    private Optional<Direction> chasePlayer(EnemyWorld world) {
        Optional<List<Position>> path = findPathTo(world.getPlayer().getPosition(), world);
        if (path.isEmpty()) {
            // Player tidak terjangkau (terhalang block/bomb): lanjut patroli, tetap berstatus CHASE.
            currentPath = List.of();
            return patrolStep(route, world);
        }
        currentPath = path.get();
        return directionToward(currentPath); // jalur kosong = sudah di tile player, diam
    }

    private Optional<Direction> returnToRoute(EnemyWorld world) {
        route.alignTo(position); // titik patroli terdekat menjadi tujuan
        currentPath = List.of();
        switchState(ChaseState.PATROL);
        return patrolStep(route, world);
    }
}
