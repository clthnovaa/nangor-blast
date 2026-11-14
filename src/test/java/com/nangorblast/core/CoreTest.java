package com.nangorblast.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nangorblast.entity.enemy.Enemy;
import com.nangorblast.entity.player.Player;
import com.nangorblast.map.GameMap;
import com.nangorblast.map.Tile;
import com.nangorblast.util.Grid;
import com.nangorblast.util.Position;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class CoreTest {

    private static GameContext newContext() {
        Grid<Tile> grid = new Grid<>(3, 3);
        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 3; x++) {
                grid.set(new Position(x, y), Tile.floor());
            }
        }
        return new GameContext(new GameMap(grid, new Position(2, 2)), new Player(new Position(0, 0)));
    }

    private static Enemy enemy(int health, int score, GameEventType death) {
        return new Enemy(new Position(1, 1), health, score) {
            @Override public void update(long deltaMs, GameContext ctx) { }

            @Override public GameEventType getDeathEventType() { return death; }
        };
    }

    @Test
    void stateTransitions() {
        assertTrue(GameState.MENU.canTransitionTo(GameState.PLAYING));
        assertFalse(GameState.MENU.canTransitionTo(GameState.PAUSED));
        assertTrue(GameState.PLAYING.canTransitionTo(GameState.PAUSED));
        assertTrue(GameState.PAUSED.canTransitionTo(GameState.PLAYING));
        assertFalse(GameState.WIN.canTransitionTo(GameState.PAUSED));
        assertTrue(GameState.PLAYING.isRunning());
        assertFalse(GameState.PAUSED.isRunning());
    }

    @Test
    void contextRejectsIllegalTransition() {
        GameContext ctx = newContext();
        assertThrows(IllegalStateException.class, () -> ctx.transitionTo(GameState.PAUSED));
        ctx.transitionTo(GameState.PLAYING);
        ctx.pause();
        assertEquals(GameState.PAUSED, ctx.getState());
        ctx.resume();
        assertEquals(GameState.PLAYING, ctx.getState());
    }

    @Test
    void timerStopsWhenPaused() {
        GameContext ctx = newContext();
        ctx.transitionTo(GameState.PLAYING);
        ctx.tickTimer(2000);
        assertEquals(298, ctx.getTimer().getRemainingSeconds());
        ctx.pause();
        ctx.tickTimer(5000);
        assertEquals(298, ctx.getTimer().getRemainingSeconds());
    }

    @Test
    void timerExpires() {
        GameTimer t = new GameTimer(1500);
        t.tick(1000);
        assertEquals(1, t.getRemainingSeconds());
        assertFalse(t.isExpired());
        t.tick(9999);
        assertTrue(t.isExpired());
        assertEquals(0, t.getRemainingMs());
        t.reset();
        assertFalse(t.isExpired());
    }

    @Test
    void eventBusDeliversByTypeAndSurvivesBadSubscriber() {
        EventBus bus = new EventBus();
        List<String> got = new ArrayList<>();
        bus.subscribe(GameEvent.ExitReached.class, e -> { throw new RuntimeException("boom"); });
        bus.subscribe(GameEvent.ExitReached.class, e -> got.add("exit"));
        bus.subscribe(GameEvent.class, e -> got.add("any:" + e.type()));
        bus.publish(new GameEvent.PlayerDied());
        bus.publish(new GameEvent.ExitReached());
        assertEquals(List.of("any:PLAYER_DIED", "exit", "any:EXIT_REACHED"), got);
    }

    @Test
    void sweepPublishesKillEventsAndScores() {
        GameContext ctx = newContext();
        Enemy normal = enemy(1, GameConfig.SCORE_NORMAL_ENEMY, GameEventType.ENEMY_KILLED);
        Enemy boss = enemy(8, GameConfig.SCORE_DRACO, GameEventType.BOSS_KILLED);
        ctx.getEnemies().add(normal);
        ctx.getEnemies().add(boss);
        assertFalse(ctx.areAllEnemiesDefeated());

        normal.takeDamage(1, null);
        ctx.write(ctx::sweepDeadEnemies);
        assertEquals(100, ctx.getScore().getScore());
        assertEquals(1, ctx.getEnemies().size());

        boss.takeDamage(8, null);
        assertTrue(ctx.areAllEnemiesDefeated());
        ctx.write(ctx::sweepDeadEnemies);
        assertEquals(600, ctx.getScore().getScore());
        assertTrue(ctx.getEnemies().isEmpty());
    }

    @Test
    void winBonusAppliedOnce() {
        ScoreManager sm = new ScoreManager(new EventBus());
        assertEquals(2 * 100 + 120 * 10, ScoreManager.calculateWinBonus(2, 120));
        assertEquals(1400, sm.applyWinBonus(2, 120));
        assertEquals(0, sm.applyWinBonus(2, 120));
        assertEquals(1400, sm.getScore());
    }
}
