package com.nangorblast.entity.player;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.nangorblast.core.GameContext;
import com.nangorblast.entity.DamageSource;
import com.nangorblast.entity.DamageType;
import com.nangorblast.entity.enemy.Enemy;
import com.nangorblast.map.GameMap;
import com.nangorblast.map.Tile;
import com.nangorblast.util.Direction;
import com.nangorblast.util.Grid;
import com.nangorblast.util.Position;
import com.nangorblast.entity.bomb.Bomb;
import com.nangorblast.entity.bomb.BombFactory;
import com.nangorblast.entity.bomb.BombType;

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

    private DamageSource serangan(long id) {
        return new DamageSource(DamageType.EXPLOSION, id, null);
    }

    @Test
    void kenaDamageLaluRespawnDanKebal() {
        Player p = new Player(new Position(0, 0));
        GameContext ctx = buatContext(p);
        p.move(Direction.RIGHT, ctx);
        p.takeDamage(1, serangan(1));
        assertEquals(2, p.getLives());
        p.update(50, ctx);
        assertEquals(new Position(0, 0), p.getPosition());
        assertTrue(p.isInvulnerable());
        p.takeDamage(1, serangan(2));
        assertEquals(2, p.getLives());
        p.update(1500, ctx);
        assertFalse(p.isInvulnerable());
    } 

    @Test 
    void tidakKenaDuaKaliDariSeranganSama() {
        Player p = new Player(new Position(0, 0));
        GameContext ctx = buatContext(p);
        p.takeDamage(1, serangan(7));
        p.update(50, ctx);
        p.update(1500, ctx);
        p.takeDamage(1, serangan(7));
        assertEquals(2, p.getLives());
    }
    
    @Test 
    void respwanPindahKalauSpawnDitempatiMusuh() {
        Player p = new Player(new Position(0, 0));
        GameContext ctx = buatContext(p);
        ctx.getEnemies().add(new Enemy(new Position(0,0), 1, 100) {
            @Override 
            public void update(long deltaMs, GameContext c) { }
        });
        p.takeDamage(1, serangan(1));
        p.update(50, ctx);
        assertEquals(1, p.getPosition().manhattan(new Position(0, 0)));
    }

    @Test 
    void speedMaksimal2() {
        Player p = new Player(new Position(0, 0));
        for (int i = 0; i < 3; i++) {
            p.increaseSpeed();
        }
        assertEquals(2.0, p.getSpeed());
    }

    @Test 
    void nyawaMaksimal5() {
        Player p = new Player(new Position(0, 0));
        for (int i = 0; i < 5; i++) {
            p.addLife();
        }
        assertEquals(5, p.getLives());
    }

    @Test 
    void kapasitasBombKembaliSetelahMeledak() {
        Player p = new Player(new Position(0, 0));
        assertTrue(p.canPlaceBomb());
        p.onBombPlaced();
        assertFalse(p.canPlaceBomb());
        p.onBombExploded();
        assertTrue(p.canPlaceBomb());
    }

    @Test 
    void gerakHarusMenungguJedaSesuaiSpeed() {
        Player p = new Player(new Position(0, 0));
        GameContext ctx = buatContext(p);
        p.move(Direction.RIGHT, ctx);
        p.move(Direction.RIGHT, ctx);
        assertEquals(new Position(1, 0), p.getPosition());
        p.update(200, ctx);
        p.move(Direction.RIGHT, ctx);
        assertEquals(new Position(2, 0), p.getPosition());
    }

    @Test
    void menendangBombPlayerTetapDiTempat() {
        Player p = new Player(new Position(0, 0));
        GameContext ctx = buatContext(p);
        Bomb bomb = BombFactory.createBomb(BombType.NORMAL, new Position(1, 0), p, 1);
        ctx.getBombs().add(bomb);
        p.move(Direction.RIGHT, ctx);
        assertEquals(new Position(0, 0), p.getPosition());
        assertTrue(bomb.isSliding());
    }
}
