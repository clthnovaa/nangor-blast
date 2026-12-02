package com.nangorblast.controller;

import com.nangorblast.core.GameContext;
import com.nangorblast.core.GameEngine;
import com.nangorblast.core.GameState;
import com.nangorblast.view.PauseOption;

public class PauseMenuCommand implements Command {
    private final PauseOption pilihan;
    private final GameEngine engine;
    private final Runnable keMenuUtama;

    public PauseMenuCommand(PauseOption pilihan, GameEngine engine, Runnable keMenuUtama) {
        this.pilihan = pilihan;
        this.engine = engine;
        this.keMenuUtama = keMenuUtama;
    }

    @Override
    public void execute(GameContext ctx) {
        if (ctx.getState() != GameState.PAUSED) {
            return;
        }
        switch (pilihan) {
            case RESUME -> ctx.resume();
            case RESTART -> engine.restart();
            case MAIN_MENU -> {
                ctx.transitionTo(GameState.MENU);
                keMenuUtama.run();
            }
        }
    }
}