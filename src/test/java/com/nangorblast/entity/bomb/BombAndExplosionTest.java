package com.nangorblast.entity.bomb;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nangorblast.core.GameConfig;
import com.nangorblast.core.GameContext;
import com.nangorblast.core.GameEvent;
import com.nangorblast.core.GameEventType;
import com.nangorblast.entity.block.DestructibleBlock;
import com.nangorblast.entity.block.IndestructibleBlock;
import com.nangorblast.entity.block.ReinforcedBlock;
import com.nangorblast.entity.enemy.Enemy;
import com.nangorblast.entity.explosion.Explosion;
import com.nangorblast.entity.player.Player;
import com.nangorblast.entity.powerup.PowerUp;
import com.nangorblast.entity.powerup.PowerUpType;
import com.nangorblast.map.GameMap;
import com.nangorblast.map.Tile;
import com.nangorblast.map.TileType;
import com.nangorblast.util.Grid;
import com.nangorblast.util.Position;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class BombAndExplosionTest {

    private static GameContext emptyContext(int width, int height, Position playerPos) {
        Grid<Tile> grid = new Grid<>(width, height);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                grid.set(new Position(x, y), Tile.floor());
            }
        }
        return new GameContext(
                new GameMap(grid, new Position(width - 1, height - 1)),
                new Player(playerPos));
    }

    @Test
    void factoryCreatesCorrectTypesAndCapsPumpedRange() {
        Player player = new Player(new Position(0, 0));

        Bomb normal = BombFactory.createBomb(BombType.NORMAL, new Position(1, 1), player, 2);
        assertInstanceOf(NormalBomb.class, normal);
        assertEquals(GameConfig.NORMAL_FUSE_MS, normal.getFuseRemainingMs());
        assertEquals(2, normal.getBlastRange());
        assertEquals(1, normal.getBossDamage());

        Bomb pumped = BombFactory.createBomb(BombType.PUMPED, new Position(1, 1), player, 6);
        assertInstanceOf(PumpedBomb.class, pumped);
        assertEquals(GameConfig.PUMPED_FUSE_MS, pumped.getFuseRemainingMs());
        assertEquals(GameConfig.PUMPED_RANGE_MAX, pumped.getBlastRange()); // 6 + 2 -> cap 7
        assertEquals(2, pumped.getBossDamage());

        Bomb remote = BombFactory.createBomb(BombType.REMOTE, new Position(1, 1), player, 3);
        assertInstanceOf(RemoteBomb.class, remote);
        assertEquals(3, remote.getBlastRange());
        assertEquals(1, remote.getBossDamage());
    }

    @Test
    void normalBombCountsDownFuseAndExplodes() {
        GameContext ctx = emptyContext(5, 5, new Position(0, 0));
        Bomb bomb = BombFactory.createBomb(BombType.NORMAL, new Position(2, 2), ctx.getPlayer(), 1);
        ctx.getBombs().add(bomb);

        List<GameEvent.BombExploded> events = new ArrayList<>();
        ctx.getEventBus().subscribe(GameEvent.BombExploded.class, events::add);

        bomb.update(2999, ctx);
        assertTrue(bomb.isActive());
        assertFalse(bomb.isExploded());
        assertTrue(ctx.getExplosions().isEmpty());

        bomb.update(1, ctx);
        assertFalse(bomb.isActive());
        assertTrue(bomb.isExploded());
        assertEquals(1, ctx.getExplosions().size());
        assertEquals(1, events.size());
    }

    @Test
    void remoteBombIgnoresFuseAndDetonatesManually() {
        GameContext ctx = emptyContext(5, 5, new Position(0, 0));
        RemoteBomb remote = new RemoteBomb(new Position(2, 2), ctx.getPlayer(), 1);
        ctx.getBombs().add(remote);

        remote.update(10_000, ctx);
        assertTrue(remote.isActive());
        assertFalse(remote.isExploded());

        remote.detonate(ctx);
        assertFalse(remote.isActive());
        assertTrue(remote.isExploded());
        assertEquals(1, ctx.getExplosions().size());
    }

    @Test
    void explosionRespectsBlockStoppingAndReinforcedRules() {
        Grid<Tile> grid = new Grid<>(5, 5);
        for (int y = 0; y < 5; y++) {
            for (int x = 0; x < 5; x++) {
                grid.set(new Position(x, y), Tile.floor());
            }
        }
        Position center = new Position(2, 2);
        Position indestructiblePos = new Position(3, 2);
        Position destructiblePos = new Position(1, 2);
        Position reinforcedPos = new Position(2, 1);

        grid.set(indestructiblePos, new Tile(TileType.INDESTRUCTIBLE, new IndestructibleBlock(indestructiblePos)));
        grid.set(destructiblePos, new Tile(TileType.DESTRUCTIBLE, new DestructibleBlock(destructiblePos)));
        grid.set(reinforcedPos, new Tile(TileType.REINFORCED, new ReinforcedBlock(reinforcedPos)));

        GameContext ctx = new GameContext(new GameMap(grid, new Position(4, 4)), new Player(new Position(0, 0)));

        // Normal bomb range 2 tidak menghancurkan ReinforcedBlock dan berhenti di semua block
        Bomb normal = new NormalBomb(center, ctx.getPlayer(), 2);
        normal.triggerExplosion(ctx);

        Explosion exp1 = ctx.getExplosions().get(0);
        assertTrue(exp1.containsPosition(center));
        assertTrue(exp1.containsPosition(new Position(2, 3)));
        assertTrue(exp1.containsPosition(new Position(2, 4)));
        assertFalse(exp1.containsPosition(indestructiblePos));
        assertFalse(exp1.containsPosition(new Position(4, 2)));
        assertFalse(exp1.containsPosition(destructiblePos));
        assertFalse(exp1.containsPosition(new Position(0, 2)));
        assertTrue(ctx.getMap().isWalkable(destructiblePos));
        assertFalse(ctx.getMap().isWalkable(reinforcedPos));

        // Pumped bomb menghancurkan ReinforcedBlock tapi tetap berhenti di tile tersebut
        Bomb pumped = new PumpedBomb(center, ctx.getPlayer(), 1); // range = 3
        pumped.triggerExplosion(ctx);

        Explosion exp2 = ctx.getExplosions().get(1);
        assertTrue(ctx.getMap().isWalkable(reinforcedPos));
        assertFalse(exp2.containsPosition(reinforcedPos));
        assertFalse(exp2.containsPosition(new Position(2, 0)));
    }

    @Test
    void chainReactionTriggersNearbyBombOnceWithoutLoop() {
        GameContext ctx = emptyContext(5, 5, new Position(0, 0));
        Bomb first = new NormalBomb(new Position(1, 2), ctx.getPlayer(), 1);
        Bomb second = new RemoteBomb(new Position(2, 2), ctx.getPlayer(), 1);
        ctx.getBombs().add(first);
        ctx.getBombs().add(second);

        first.triggerExplosion(ctx);

        assertTrue(first.isExploded());
        assertTrue(second.isExploded());
        assertEquals(2, ctx.getExplosions().size());
    }

    @Test
    void explosionDamagesOncePerActivationAndIgnoresPowerUps() {
        GameContext ctx = emptyContext(5, 5, new Position(2, 3));
        Enemy normalEnemy = new Enemy(new Position(2, 1), 1, GameConfig.SCORE_NORMAL_ENEMY) {
            @Override public void update(long deltaMs, GameContext c) { }
        };
        Enemy boss = new Enemy(new Position(3, 2), GameConfig.DRACO_HEALTH, GameConfig.SCORE_DRACO) {
            @Override public void update(long deltaMs, GameContext c) { }

            @Override public GameEventType getDeathEventType() { return GameEventType.BOSS_KILLED; }
        };
        PowerUp powerUp = new PowerUp(PowerUpType.BOMB_UP, new Position(1, 2));

        ctx.getEnemies().add(normalEnemy);
        ctx.getEnemies().add(boss);
        ctx.getPowerUps().add(powerUp);

        Bomb pumped = new PumpedBomb(new Position(2, 2), ctx.getPlayer(), 1);
        pumped.triggerExplosion(ctx);

        Explosion explosion = ctx.getExplosions().get(0);
        // Simulasikan beberapa tick selama durasi 500 ms
        explosion.update(100, ctx);
        explosion.update(200, ctx);

        assertEquals(GameConfig.PLAYER_START_LIVES - 1, ctx.getPlayer().getLives());
        assertFalse(normalEnemy.isAlive());
        assertEquals(GameConfig.DRACO_HEALTH - GameConfig.BOSS_DAMAGE_PUMPED_BOMB, boss.getHealth());
        assertTrue(powerUp.isActive());
        assertTrue(explosion.isActive());

        explosion.update(200, ctx);
        assertFalse(explosion.isActive());
    }
}