package com.nangorblast.entity.enemy;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.nangorblast.core.GameConfig;
import com.nangorblast.util.Position;

class ChaseEnemyTest {

    private static final long STEP = GameConfig.NORMAL_ENEMY_MOVE_INTERVAL_MS;
    private static final Position FAR_AWAY = new Position(9, 9);
    private static final String[] CORRIDOR = {"#######", "#.....#", "#######"};

    private final StubPlayer player = new StubPlayer(FAR_AWAY);

    private ChaseEnemy chaserAt(Position start, Position... waypoints) {
        return new ChaseEnemy(start, new PatrolRoute(List.of(waypoints)));
    }

    @Test
    void newChaser_startsInPatrolState() {
        assertEquals(ChaseState.PATROL, chaserAt(new Position(1, 1), new Position(1, 1)).getState());
    }

    @Test
    void playerOutsideDetectionRange_isIgnored() {
        FakeWorld world = new FakeWorld(player, CORRIDOR);
        ChaseEnemy enemy = chaserAt(new Position(1, 1), new Position(1, 1));
        player.moveTo(new Position(5, 1)); // jarak 4 > 3

        enemy.updateWith(STEP, world);

        assertEquals(ChaseState.PATROL, enemy.getState());
        assertEquals(new Position(1, 1), enemy.getPosition());
    }

    @Test
    void playerAtDetectionRange_startsChase() {
        FakeWorld world = new FakeWorld(player, CORRIDOR);
        ChaseEnemy enemy = chaserAt(new Position(1, 1), new Position(1, 1));
        player.moveTo(new Position(4, 1)); // jarak tepat 3

        enemy.updateWith(STEP, world);

        assertEquals(ChaseState.CHASE, enemy.getState());
        assertEquals(new Position(2, 1), enemy.getPosition());
    }

    @Test
    void playerLeavingRange_returnsEnemyToPatrolRoute() {
        FakeWorld world = new FakeWorld(player, CORRIDOR);
        ChaseEnemy enemy = chaserAt(new Position(1, 1), new Position(1, 1));
        player.moveTo(new Position(4, 1));
        enemy.updateWith(STEP, world); // mulai mengejar, enemy di (2,1)

        player.moveTo(FAR_AWAY);
        enemy.updateWith(STEP, world);

        assertEquals(ChaseState.PATROL, enemy.getState());
        assertEquals(new Position(1, 1), enemy.getPosition()); // menuju titik patroli
        assertTrue(enemy.getCurrentPath().isEmpty());
    }

    @Test
    void chase_goesAroundWallsAlongShortestPath() {
        FakeWorld world = new FakeWorld(player,
                "#####",
                "#.#.#",
                "#...#",
                "#####");
        ChaseEnemy enemy = chaserAt(new Position(1, 1), new Position(1, 1));
        player.moveTo(new Position(3, 1)); // jarak 2, tetapi tembok di antaranya

        enemy.updateWith(STEP, world);

        assertEquals(new Position(1, 2), enemy.getPosition()); // memutar lewat bawah
        assertEquals(List.of(new Position(1, 2), new Position(2, 2),
                new Position(3, 2), new Position(3, 1)), enemy.getCurrentPath());
    }

    @Test
    void unreachablePlayer_enemyFallsBackToPatrolWhileStayingInChaseState() {
        FakeWorld world = new FakeWorld(player, "#######", "#...#.#", "#######");
        ChaseEnemy enemy = chaserAt(new Position(3, 1), new Position(1, 1));
        player.moveTo(new Position(5, 1)); // jarak 2, tetapi terpisah tembok

        enemy.updateWith(STEP, world);

        assertEquals(ChaseState.CHASE, enemy.getState());
        assertEquals(new Position(2, 1), enemy.getPosition()); // berjalan ke titik patroli
        assertTrue(enemy.getCurrentPath().isEmpty());
    }

    @Test
    void deadPlayer_isNotChased() {
        FakeWorld world = new FakeWorld(player, CORRIDOR);
        ChaseEnemy enemy = chaserAt(new Position(1, 1), new Position(1, 1));
        player.moveTo(new Position(3, 1));
        player.setAlive(false);

        enemy.updateWith(STEP, world);

        assertEquals(ChaseState.PATROL, enemy.getState());
    }

    @Test
    void chaser_reachingPlayerTile_staysAndHurtsPlayer() {
        FakeWorld world = new FakeWorld(player, CORRIDOR);
        ChaseEnemy enemy = chaserAt(new Position(1, 1), new Position(1, 1));
        player.moveTo(new Position(2, 1));

        enemy.updateWith(STEP, world); // melangkah ke tile player
        enemy.updateWith(STEP, world); // sudah di tile player: diam

        assertEquals(new Position(2, 1), enemy.getPosition());
        assertEquals(2, player.damages.size()); // dilaporkan tiap tick dengan activationId yang sama
        assertEquals(player.sources.get(0).activationId(), player.sources.get(1).activationId());
    }
}
