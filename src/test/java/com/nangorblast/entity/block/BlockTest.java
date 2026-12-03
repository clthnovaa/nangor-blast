package com.nangorblast.entity.block;

import com.nangorblast.core.GameContext;
import com.nangorblast.core.GameEvent;
import com.nangorblast.entity.bomb.BombType;
import com.nangorblast.entity.player.Player;
import com.nangorblast.map.GameMap;
import com.nangorblast.map.Tile;
import com.nangorblast.map.TileType;
import com.nangorblast.util.Grid;
import com.nangorblast.util.Position;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

public class BlockTest {

    private static GameContext contextWithBlock(TileType type, Block block) {
        Grid<Tile> grid = new Grid<>(3, 3);
        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 3; x++) {
                grid.set(new Position(x, y), Tile.floor());
            }
        }
        grid.set(block.getPosition(), new Tile(type, block));
        return new GameContext(new GameMap(grid, new Position(2, 2)), new Player(new Position(0, 0)));
    }

    @Test
    void indestructibleBlocksNeverBreaks() {
        Position pos = new Position(1, 1);
        IndestructibleBlock block = new IndestructibleBlock(pos);
        GameContext ctx = contextWithBlock(TileType.INDESTRUCTIBLE, block);

        block.onHitByExplosion(BombType.PUMPED, ctx);

        assertTrue(block.isActive());
        assertTrue(block.blocksMovement());
        assertTrue(block.blocksExplosion());
        assertFalse(ctx.getMap().isWalkable(pos));
    }

    @Test
    void destructibleBlockBreaksOnAnyBombAndPublishesEvent() {
        Position pos = new Position(1, 1);
        DestructibleBlock block = new DestructibleBlock(pos);
        GameContext ctx = contextWithBlock(TileType.DESTRUCTIBLE, block);

        List<GameEvent.BlockDestroyed> events = new ArrayList<>();
        ctx.getEventBus().subscribe(GameEvent.BlockDestroyed.class, events::add);

        block.onHitByExplosion(BombType.NORMAL, ctx);

        assertFalse(block.isActive());
        assertFalse(block.blocksMovement());
        assertFalse(block.blocksExplosion());
        assertTrue(ctx.getMap().isWalkable(pos));
        assertEquals(1, events.size());
        assertEquals(pos, events.getFirst().position());
    }

    @Test
    void reinforcedBlockOnlyBreaksOnPumpedBomb() {
        Position pos = new Position(1, 1);
        ReinforcedBlock block = new ReinforcedBlock(pos);
        GameContext ctx = contextWithBlock(TileType.REINFORCED, block);

        block.onHitByExplosion(BombType.NORMAL, ctx);
        assertTrue(block.isActive());
        assertFalse(ctx.getMap().isWalkable(pos));

        block.onHitByExplosion(BombType.REMOTE, ctx);
        assertTrue(block.isActive());
        assertFalse(ctx.getMap().isWalkable(pos));

        block.onHitByExplosion(BombType.PUMPED, ctx);
        assertFalse(block.isActive());
        assertTrue(ctx.getMap().isWalkable(pos));
    }

    @Test
    void destructibleBlockDropsPowerUpWhenRollUnder30Percent() {
        Position pos = new Position(1, 1);

        Random alwaysDrop = new Random() {
            @Override
            public double nextDouble() {
                return 0.15; // di bawah 0.30 -> drop
            }

            @Override
            public int nextInt(int bound) {
                return 0; // pilih PowerUpType pertama (BOMB_UP)
            }
        };

        DestructibleBlock droppingBlock = new DestructibleBlock(pos, alwaysDrop);
        GameContext ctx1 = contextWithBlock(TileType.DESTRUCTIBLE, droppingBlock);
        droppingBlock.onHitByExplosion(BombType.NORMAL, ctx1);
        assertEquals(1, ctx1.getPowerUps().size());
        assertEquals(pos, ctx1.getPowerUps().getFirst().getPosition());

        Random neverDrop = new Random() {
            @Override
            public double nextDouble() {
                return 0.50; // di atas 0.30 -> tidak drop
            }
        };

        DestructibleBlock noDropBlock = new DestructibleBlock(pos, neverDrop);
        GameContext ctx2 = contextWithBlock(TileType.DESTRUCTIBLE, noDropBlock);
        noDropBlock.onHitByExplosion(BombType.NORMAL, ctx2);
        assertTrue(ctx2.getPowerUps().isEmpty());
    }
}
