package com.nangorblast.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nangorblast.core.GameContext;
import com.nangorblast.core.GameState;
import com.nangorblast.entity.bomb.Bomb;
import com.nangorblast.entity.bomb.BombType;
import com.nangorblast.entity.player.Player;
import com.nangorblast.map.GameMap;
import com.nangorblast.map.Tile;
import com.nangorblast.util.Grid;
import com.nangorblast.util.Position;
import org.junit.jupiter.api.Test;

class BombCommandTest {

    private GameContext buatContext() {
        Grid<Tile> grid = new Grid<>(3, 3);
        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 3; x++) {
                grid.set(new Position(x, y), Tile.floor());
            }
        }
        GameContext ctx = new GameContext(new GameMap(grid, new Position(2, 2)), new Player(new Position(1, 1)));
        ctx.transitionTo(GameState.PLAYING);
        return ctx;
    }

    @Test
    void pasangBombSesuaiKapasitas() {
        GameContext ctx = buatContext();
        new PlaceBombCommand().execute(ctx);
        new PlaceBombCommand().execute(ctx);
        assertEquals(1, ctx.getBombs().size());
        assertEquals(BombType.NORMAL, ctx.getBombs().get(0).getType());
        assertEquals(1, ctx.getPlayer().getActiveBombs());
    }

    @Test
    void gantiJenisBombNormalPumped() {
        GameContext ctx = buatContext();
        Command ganti = new SelectBombTypeCommand();
        ganti.execute(ctx);
        assertEquals(BombType.PUMPED, ctx.getPlayer().getSelectedBombType());
        ganti.execute(ctx);
        assertEquals(BombType.NORMAL, ctx.getPlayer().getSelectedBombType());
    }

    @Test
    void remoteBombBisaDipilihDanDiledakkanSetelahUnlock() {
        GameContext ctx = buatContext();
        ctx.getPlayer().unlockRemote();
        Command ganti = new SelectBombTypeCommand();
        ganti.execute(ctx);
        ganti.execute(ctx);
        assertEquals(BombType.REMOTE, ctx.getPlayer().getSelectedBombType());

        new PlaceBombCommand().execute(ctx);
        Bomb remote = ctx.getBombs().get(0);
        new DetonateCommand().execute(ctx);
        assertTrue(remote.isExploded());
    }
}