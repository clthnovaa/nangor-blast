package com.nangorblast.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.nangorblast.core.GameContext;
import com.nangorblast.core.GameState;
import com.nangorblast.entity.player.Player;
import com.nangorblast.map.GameMap;
import com.nangorblast.map.Tile;
import com.nangorblast.util.Grid;
import com.nangorblast.util.Position;
import com.nangorblast.view.PauseOption;

class PauseMenuCommandTest {
    private GameContext buatContextPause() {
        Grid<Tile> grid = new Grid<>(3, 3);
        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 3; x++) {
                grid.set(new Position(x, y), Tile.floor());
            }
        }
        GameContext ctx = new GameContext(new GameMap(grid, new Position(2, 2)), new Player(new Position(1, 1)));
        ctx.transitionTo(GameState.PLAYING);
        ctx.transitionTo(GameState.PAUSED);
        return ctx;
    }

    @Test
    void lanjutkanMembuatGameJalanLagi() {
        GameContext ctx = buatContextPause();
        new PauseMenuCommand(PauseOption.RESUME, null, () -> { }).execute(ctx);
        assertEquals(GameState.PLAYING, ctx.getState());
    }

    @Test
    void kembaliKeMenuMengubahStateDanMemanggilAksiMenu() {
        GameContext ctx = buatContextPause();
        boolean[] dipanggil = {false};
        new PauseMenuCommand(PauseOption.MAIN_MENU, null, () -> dipanggil[0] = true).execute(ctx);
        assertEquals(GameState.MENU, ctx.getState());
        assertTrue(dipanggil[0]);
    }

    @Test
    void diabaikanKalauTidakSedangPause() {
        GameContext ctx = buatContextPause();
        ctx.resume();
        boolean[] dipanggil = {false};
        new PauseMenuCommand(PauseOption.MAIN_MENU, null, () -> dipanggil[0] = true).execute(ctx);
        assertEquals(GameState.PLAYING, ctx.getState());
        assertFalse(dipanggil[0]);
    }
}