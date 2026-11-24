package com.nangorblast.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nangorblast.entity.block.Block;
import com.nangorblast.util.Grid;
import com.nangorblast.util.Position;
import org.junit.jupiter.api.Test;

class GameMapTest {

    private static Block block(Position p) {
        return new Block(p) {
            @Override public boolean blocksMovement() { return true; }

            @Override public boolean blocksExplosion() { return true; }
        };
    }

    private static GameMap map() {
        Grid<Tile> g = new Grid<>(3, 1);
        g.set(new Position(0, 0), Tile.floor());
        g.set(new Position(1, 0), new Tile(TileType.DESTRUCTIBLE, block(new Position(1, 0))));
        g.set(new Position(2, 0), Tile.exit());
        return new GameMap(g, new Position(2, 0));
    }

    @Test
    void queries() {
        GameMap m = map();
        assertTrue(m.isWalkable(new Position(0, 0)));
        assertFalse(m.isWalkable(new Position(1, 0)));
        assertTrue(m.blocksExplosion(new Position(1, 0)));
        assertFalse(m.blocksExplosion(new Position(0, 0)));
        assertTrue(m.blocksExplosion(new Position(-1, 0)), "luar map menghalangi ledakan");
        assertFalse(m.isWalkable(new Position(5, 5)));
        assertTrue(m.isExit(new Position(2, 0)));
        assertTrue(m.isWalkable(m.getExit()));
    }

    @Test
    void removeBlockTurnsTileIntoFloor() {
        GameMap m = map();
        Position p = new Position(1, 0);
        Block removed = m.removeBlock(p).orElseThrow();
        assertFalse(removed.isActive());
        assertTrue(m.isWalkable(p));
        assertEquals(TileType.FLOOR, m.getTile(p).orElseThrow().getType());
        assertTrue(m.getBlockAt(p).isEmpty());
        assertTrue(m.removeBlock(p).isEmpty());
    }

    @Test
    void tileRejectsInconsistentBlock() {
        assertThrows(IllegalArgumentException.class, () -> new Tile(TileType.REINFORCED, null));
        assertThrows(IllegalArgumentException.class,
                () -> new Tile(TileType.FLOOR, block(new Position(0, 0))));
    }
}
