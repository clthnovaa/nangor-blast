package com.nangorblast.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

import com.nangorblast.core.GameContext;
import com.nangorblast.core.GameState;
import com.nangorblast.entity.player.Player;
import com.nangorblast.map.GameMap;
import com.nangorblast.map.Tile;
import com.nangorblast.util.Direction;
import com.nangorblast.util.Grid;
import com.nangorblast.util.Position;

class CommandTest {
    private GameContext buatContext() {
        Grid<Tile> grid = new Grid<>(3, 3);
        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 3; x++) {
                grid.set(new Position(x, y), Tile.floor());
            }
        }
        return new GameContext(new GameMap(grid, new Position(2, 2)), new Player(new Position(1, 1)));
    }

    @Test 
    void moveCommandMenggerakkanPlayerSaatPlaying() {
        GameContext ctx = buatContext();
        ctx.transitionTo(GameState.PLAYING);
        new MoveCommand(Direction.LEFT).execute(ctx);
        assertEquals(new Position(0, 1), ctx.getPlayer().getPosition());
    }

    @Test 
    void moveCommandDiabaikanSaatBukanPlaying() {
        GameContext ctx = buatContext();
        new MoveCommand(Direction.LEFT).execute(ctx);
        assertEquals(new Position(1, 1), ctx.getPlayer().getPosition());
    }

    @Test 
    void pauseCommandMenjedaDanMelanjutkan() {
        GameContext ctx = buatContext();
        ctx.transitionTo(GameState.PLAYING);
        Command pause = new PauseCommand();
        pause.execute(ctx);
        assertEquals(GameState.PAUSED, ctx.getState());
        pause.execute(ctx);
        assertEquals(GameState.PLAYING, ctx.getState());
    }
}