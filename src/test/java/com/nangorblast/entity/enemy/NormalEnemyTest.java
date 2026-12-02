package com.nangorblast.entity.enemy;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.nangorblast.core.GameConfig;
import com.nangorblast.entity.DamageSource;
import com.nangorblast.entity.DamageType;
import com.nangorblast.util.Position;

/** Perilaku umum Normal Enemy, diuji lewat PatrolEnemy pada koridor satu baris. */
class NormalEnemyTest {

    private static final long STEP = GameConfig.NORMAL_ENEMY_MOVE_INTERVAL_MS;
    private static final Position FAR_AWAY = new Position(9, 9);
    private static final String[] CORRIDOR = {"#######", "#.....#", "#######"};

    private final StubPlayer player = new StubPlayer(FAR_AWAY);
    private final FakeWorld world = new FakeWorld(player, CORRIDOR);

    private PatrolEnemy enemyPatrolling(Position start, Position... waypoints) {
        return new PatrolEnemy(start, new PatrolRoute(List.of(waypoints)));
    }

    // ---------- status dasar ----------

    @Test
    void newEnemy_hasOneHealthAndHundredPoints() {
        PatrolEnemy enemy = enemyPatrolling(new Position(1, 1), new Position(1, 1));

        assertTrue(enemy.isAlive());
        assertEquals(100, enemy.getScoreValue());

        enemy.takeDamage(1, new DamageSource(DamageType.ENEMY_CONTACT, 99L, null));

        assertFalse(enemy.isAlive());
    }

    // ---------- gerak ----------

    @Test
    void enemy_movesOnlyWhenIntervalHasElapsed() {
        PatrolEnemy enemy = enemyPatrolling(new Position(1, 1), new Position(1, 1), new Position(5, 1));

        enemy.updateWith(STEP - 1, world);
        assertEquals(new Position(1, 1), enemy.getPosition());

        enemy.updateWith(1, world);
        assertEquals(new Position(2, 1), enemy.getPosition());
    }

    @Test
    void patrol_walksBackAndForthBetweenWaypoints() {
        PatrolEnemy enemy = enemyPatrolling(new Position(1, 1), new Position(1, 1), new Position(5, 1));

        int[] expectedX = {2, 3, 4, 5, 4, 3, 2, 1, 2};
        for (int x : expectedX) {
            enemy.updateWith(STEP, world);
            assertEquals(new Position(x, 1), enemy.getPosition());
        }
    }

    @Test
    void bomb_blocksTheEnemy() {
        PatrolEnemy enemy = enemyPatrolling(new Position(1, 1), new Position(1, 1), new Position(5, 1));
        world.placeBomb(new Position(2, 1));

        enemy.updateWith(STEP, world);

        assertEquals(new Position(1, 1), enemy.getPosition());
    }

    @Test
    void singleWaypointRoute_enemyStaysPut() {
        PatrolEnemy enemy = enemyPatrolling(new Position(3, 1), new Position(3, 1));

        enemy.updateWith(STEP * 3, world);

        assertEquals(new Position(3, 1), enemy.getPosition());
    }

    // ---------- kontak dengan player ----------

    @Test
    void contact_damagesPlayerByOneWithEnemyContactType() {
        PatrolEnemy enemy = enemyPatrolling(new Position(2, 1), new Position(2, 1));
        player.moveTo(new Position(2, 1));

        enemy.updateWith(100, world);

        assertEquals(List.of(1), player.damages);
        assertEquals(DamageType.ENEMY_CONTACT, player.sources.get(0).type());
        assertEquals(enemy, player.sources.get(0).origin());
    }

    @Test
    void sameContact_keepsTheSameActivationId() {
        PatrolEnemy enemy = enemyPatrolling(new Position(2, 1), new Position(2, 1));
        player.moveTo(new Position(2, 1));

        enemy.updateWith(100, world);
        enemy.updateWith(100, world);

        assertEquals(player.sources.get(0).activationId(), player.sources.get(1).activationId());
    }

    @Test
    void newContactAfterSeparation_usesNewActivationId() {
        PatrolEnemy enemy = enemyPatrolling(new Position(2, 1), new Position(2, 1));

        player.moveTo(new Position(2, 1));
        enemy.updateWith(100, world);
        player.moveTo(FAR_AWAY);
        enemy.updateWith(100, world);
        player.moveTo(new Position(2, 1));
        enemy.updateWith(100, world);

        assertEquals(2, player.sources.size());
        assertNotEquals(player.sources.get(0).activationId(), player.sources.get(1).activationId());
    }

    @Test
    void deadPlayer_isNotAttacked() {
        PatrolEnemy enemy = enemyPatrolling(new Position(2, 1), new Position(2, 1));
        player.moveTo(new Position(2, 1));
        player.setAlive(false);

        enemy.updateWith(100, world);

        assertTrue(player.damages.isEmpty());
    }

    // ---------- enemy mati ----------

    @Test
    void deadEnemy_neitherMovesNorAttacks() {
        PatrolEnemy enemy = enemyPatrolling(new Position(1, 1), new Position(1, 1), new Position(5, 1));
        enemy.takeDamage(1, new DamageSource(DamageType.ENEMY_CONTACT, 99L, null));
        player.moveTo(new Position(1, 1));

        enemy.updateWith(STEP, world);

        assertEquals(new Position(1, 1), enemy.getPosition());
        assertTrue(player.damages.isEmpty());
    }
}
