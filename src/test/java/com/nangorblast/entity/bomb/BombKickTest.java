package com.nangorblast.entity.bomb;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nangorblast.core.GameContext;
import com.nangorblast.entity.block.DestructibleBlock;
import com.nangorblast.entity.enemy.Enemy;
import com.nangorblast.entity.explosion.Explosion;
import com.nangorblast.entity.player.Player;
import com.nangorblast.map.GameMap;
import com.nangorblast.map.Tile;
import com.nangorblast.map.TileType;
import com.nangorblast.util.Direction;
import com.nangorblast.util.Grid;
import com.nangorblast.util.Position;
import java.util.Set;
import org.junit.jupiter.api.Test;

class BombKickTest {

    private static GameContext context(int width, int height, Position playerPos) {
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
    void kickedBombSlidesUntilBlockedByBlockOrMapBoundary() {
        Grid<Tile> grid = new Grid<>(6, 3);
        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 6; x++) {
                grid.set(new Position(x, y), Tile.floor());
            }
        }
        Position blockPos = new Position(4, 1);
        grid.set(blockPos, new Tile(TileType.DESTRUCTIBLE, new DestructibleBlock(blockPos)));
        GameContext ctx = new GameContext(new GameMap(grid, new Position(5, 2)), new Player(new Position(0, 1)));

        Bomb bomb = new NormalBomb(new Position(1, 1), ctx.getPlayer(), 1);
        ctx.getBombs().add(bomb);

        bomb.kick(Direction.RIGHT);
        assertTrue(bomb.isSliding());

        bomb.update(500, ctx);
        assertEquals(new Position(3, 1), bomb.getPosition());
        assertFalse(bomb.isSliding());
        assertTrue(bomb.isActive());
    }

    @Test
    void kickedBombStopsBeforeAnotherBombAndEnemyAndPlayer() {
        GameContext ctx = context(6, 3, new Position(4, 2));
        Bomb kicked = new NormalBomb(new Position(1, 1), ctx.getPlayer(), 1);
        Bomb blockerBomb = new NormalBomb(new Position(3, 1), ctx.getPlayer(), 1);
        ctx.getBombs().add(kicked);
        ctx.getBombs().add(blockerBomb);

        kicked.kick(Direction.RIGHT);
        kicked.update(300, ctx);
        assertEquals(new Position(2, 1), kicked.getPosition());
        assertFalse(kicked.isSliding());

        Enemy enemy = new Enemy(new Position(2, 2), 1, 100) {
            @Override public void update(long deltaMs, GameContext c) { }
        };
        ctx.getEnemies().add(enemy);
        kicked.kick(Direction.DOWN);
        kicked.update(200, ctx);
        assertEquals(new Position(2, 1), kicked.getPosition());
        assertFalse(kicked.isSliding());

        Bomb kickedToPlayer = new NormalBomb(new Position(2, 2), ctx.getPlayer(), 1);
        ctx.getEnemies().clear();
        ctx.getBombs().add(kickedToPlayer);
        kickedToPlayer.kick(Direction.RIGHT);
        kickedToPlayer.update(300, ctx);
        assertEquals(new Position(3, 2), kickedToPlayer.getPosition());
        assertFalse(kickedToPlayer.isSliding());
    }

    @Test
    void kickedBombKeepsFuseAndExplodesAtNewPosition() {
        GameContext ctx = context(6, 3, new Position(0, 0));
        Bomb bomb = new NormalBomb(new Position(1, 1), ctx.getPlayer(), 1);
        ctx.getBombs().add(bomb);

        bomb.kick(Direction.RIGHT);
        bomb.update(200, ctx);
        assertEquals(new Position(3, 1), bomb.getPosition());
        assertTrue(bomb.isActive());

        bomb.update(2800, ctx);
        assertTrue(bomb.isExploded());
        assertFalse(bomb.isActive());
        assertEquals(new Position(3, 1), ctx.getExplosions().get(0).getPosition());
    }

    @Test
    void kickedRemoteBombSlidesWithoutExploding() {
        GameContext ctx = context(5, 5, new Position(0, 0));
        RemoteBomb remote = new RemoteBomb(new Position(1, 1), ctx.getPlayer(), 1);
        ctx.getBombs().add(remote);

        remote.kick(Direction.DOWN);
        remote.update(250, ctx);

        assertEquals(new Position(1, 3), remote.getPosition());
        assertTrue(remote.isActive());
        assertFalse(remote.isExploded());
    }

    @Test
    void kickedBombDetonatesWhenSlidingIntoActiveExplosion() {
        GameContext ctx = context(5, 3, new Position(0, 0));
        Explosion activeExp = new Explosion(
                new Position(3, 1),
                1,
                ctx.getPlayer(),
                BombType.NORMAL,
                1,
                Set.of(new Position(3, 1)));
        ctx.getExplosions().add(activeExp);

        Bomb bomb = new NormalBomb(new Position(1, 1), ctx.getPlayer(), 1);
        ctx.getBombs().add(bomb);

        bomb.kick(Direction.RIGHT);
        bomb.update(300, ctx);

        assertEquals(new Position(3, 1), bomb.getPosition());
        assertTrue(bomb.isExploded());
        assertFalse(bomb.isSliding());
    }
}