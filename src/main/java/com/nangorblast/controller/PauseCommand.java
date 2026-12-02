package com.nangorblast.controller;

import com.nangorblast.core.GameContext;
import com.nangorblast.core.GameState;

public class PauseCommand implements Command {
    @Override 
    public void execute(GameContext ctx) {
        if (ctx.getState() == GameState.PLAYING) {
            ctx.pause();
        } else if (ctx.getState() == GameState.PAUSED) {
            ctx.resume();
        }
    }
}