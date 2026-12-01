package com.nangorblast.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

import com.nangorblast.core.GameContext;
import com.nangorblast.core.GameEventType;
import com.nangorblast.entity.enemy.Enemy;
import com.nangorblast.entity.player.Player;
import com.nangorblast.map.GameMap;
import com.nangorblast.map.Tile;
import com.nangorblast.util.Grid;
import com.nangorblast.util.Position;

class GameSnapshotTest {
     @Test
    void snapshotBerisiMapEntitasDanHud() {
        Grid<Tile> grid = new Grid<>(3, 3);
        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 3; x++) {
                grid.set(new Position(x, y), Tile.floor());
            }
        }
        grid.set(new Position(2, 2), Tile.exit());
        GameContext ctx = new GameContext(new GameMap(grid, new Position(2, 2)), new Player(new Position(0, 0)));
        ctx.getEnemies().add(new Enemy(new Position(1, 0), 1, 100) {
            @Override public void update(long deltaMs, GameContext c) { }
        });
        ctx.getEnemies().add(new Enemy(new Position(1, 1), 8, 500) {
            @Override public void update(long deltaMs, GameContext c) { }

            @Override public GameEventType getDeathEventType() { return GameEventType.BOSS_KILLED; }
        });

        GameSnapshot s = GameSnapshot.from(ctx);

        assertEquals(Sprite.PLAYER, s.grid()[0][0]);
        assertEquals(Sprite.ENEMY, s.grid()[0][1]);
        assertEquals(Sprite.BOSS, s.grid()[1][1]);
        assertEquals(Sprite.EXIT, s.grid()[2][2]);
        assertEquals(Sprite.FLOOR, s.grid()[2][0]);
        assertEquals(3, s.lives());
    }
}