package com.nangorblast.controller;

import com.nangorblast.core.GameContext;

public interface Command {
    void execute(GameContext ctx);
}