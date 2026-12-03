package com.nangorblast.view;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.Test;

import com.nangorblast.core.GameContext;
import com.nangorblast.entity.bomb.BombFactory;
import com.nangorblast.entity.bomb.BombType;
import com.nangorblast.entity.enemy.ChaseEnemy;
import com.nangorblast.entity.enemy.Draco;
import com.nangorblast.entity.enemy.Enemy;
import com.nangorblast.entity.enemy.PatrolRoute;
import com.nangorblast.entity.player.Player;
import com.nangorblast.entity.powerup.PowerUp;
import com.nangorblast.entity.powerup.PowerUpType;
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
        ctx.getEnemies().add(new Draco(new Position(1, 1)));
        GameSnapshot s = GameSnapshot.from(ctx);

        assertEquals(Sprite.PLAYER, s.grid()[0][0]);
        assertEquals(Sprite.BOSS, s.grid()[1][1]); // Draco baru muncul belum rentan
        assertEquals(Sprite.ENEMY, s.grid()[0][1]);
        assertEquals(Sprite.EXIT, s.grid()[2][2]);
        assertEquals(Sprite.FLOOR, s.grid()[2][0]);
        assertEquals(3, s.lives());
        assertNull(s.overlay()[1][0]);
    }

    @Test
    void bombDigambarSesuaiJenisDanJenisTerpilihTampil() {
        Grid<Tile> grid = new Grid<>(3, 3);
        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 3; x++) {
                grid.set(new Position(x, y), Tile.floor());
            }
        }
        Player p = new Player(new Position(0, 0));
        GameContext ctx = new GameContext(new GameMap(grid, new Position(2, 2)), p);
        ctx.getBombs().add(BombFactory.createBomb(BombType.PUMPED, new Position(2, 0), p, 1));
        ctx.getBombs().add(BombFactory.createBomb(BombType.REMOTE, new Position(0, 2), p, 1));

        GameSnapshot s = GameSnapshot.from(ctx);

        assertEquals(Sprite.BOMB_PUMPED, s.grid()[0][2]);
        assertEquals(Sprite.BOMB_REMOTE, s.grid()[2][0]);
        assertEquals(BombType.NORMAL, s.selectedBombType());
    }

    @Test
    void powerUpDigambarSesuaiJenis() {
        Grid<Tile> grid = new Grid<>(3, 3);
        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 3; x++) {
                grid.set(new Position(x, y), Tile.floor());
            }
        }
        GameContext ctx = new GameContext(new GameMap(grid, new Position(2, 2)), new Player(new Position(0, 0)));
        ctx.getPowerUps().add(new PowerUp(PowerUpType.REMOTE_DETONATOR, new Position(1, 0)));
        ctx.getPowerUps().add(new PowerUp(PowerUpType.HEART, new Position(2, 0)));

        GameSnapshot s = GameSnapshot.from(ctx);

        assertEquals(Sprite.POWERUP_REMOTE, s.grid()[0][1]);
        assertEquals(Sprite.POWERUP_HEART, s.grid()[0][2]);
    }

    @Test
    void chaseEnemyPakaiGambarSendiri() {
        Grid<Tile> grid = new Grid<>(3, 3);
        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 3; x++) {
                grid.set(new Position(x, y), Tile.floor());
            }
        }
        GameContext ctx = new GameContext(new GameMap(grid, new Position(2, 2)), new Player(new Position(0, 0)));
        Position posisi = new Position(2, 0);
        ctx.getEnemies().add(new ChaseEnemy(posisi, new PatrolRoute(List.of(posisi))));

        GameSnapshot s = GameSnapshot.from(ctx);

        assertEquals(Sprite.ENEMY_CHASE, s.grid()[0][2]);
    }
}