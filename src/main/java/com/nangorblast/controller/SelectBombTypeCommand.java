package com.nangorblast.controller;

import com.nangorblast.core.GameContext;

public class SelectBombTypeCommand implements Command {

    @Override
    public void execute(GameContext ctx) {
        if (!ctx.getState().isRunning()) {
            return;
        }
        ctx.write(() -> ctx.getPlayer().toggleBombType());
    }
}