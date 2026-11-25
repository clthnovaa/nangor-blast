package com.nangorblast.entity.player;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

import com.nangorblast.core.GameContext;
import com.nangorblast.map.GameMap;
import com.nangorblast.map.Tile;
import com.nangorblast.util.Direction;
import com.nangorblast.util.Grid;
import com.nangorblast.util.Position;

class PlayerTest {
    private GameContext buatContext(Player player) {
        Grid<Tile> grid = new Grid<>(3, 3);
        for(int y = 0; y < 3; y++) {
            for(int x = 0; x < 3; x++) {
                grid.set(new Position(x, y), Tile.floor());
            }
        }
        return new GameContext(new GameMap(grid, new Position(2, 2)), player);
    }

    @Test
    void bergerakKeTileKosong() {
        Player p = new Player(new Position(1, 1));
        GameContext ctx = buatContext(p);
        p.move(Direction.LEFT, ctx);
        assertEquals(new Position(0, 1), p.getPosition());
        assertEquals(Direction.LEFT, p.getDirection());
    }

    @Test
    void tidakBisaKeluarMap() {
        Player p = new Player(new Position(0, 1));
        GameContext ctx = buatContext(p);
        p.move(Direction.LEFT, ctx);
        assertEquals(new Position(0, 1), p.getPosition());
    }
}
