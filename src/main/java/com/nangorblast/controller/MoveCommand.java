package com.nangorblast.controller;

import com.nangorblast.core.GameContext;
import com.nangorblast.util.Direction;

public class MoveCommand implements Command {
    private final Direction direction;

    public MoveCommand(Direction direction) {
        this.direction = direction;
    }

    @Override 
    public void execute(GameContext ctx) {
        if (!ctx.getState().isRunning()) {
            return;
        }
        ctx.write(() -> ctx.getPlayer().move(direction, ctx));
    }
}