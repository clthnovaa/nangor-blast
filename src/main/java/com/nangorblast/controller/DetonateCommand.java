package com.nangorblast.controller;

import com.nangorblast.core.GameContext;
import com.nangorblast.entity.bomb.Bomb;
import com.nangorblast.entity.bomb.RemoteBomb;
import com.nangorblast.entity.player.Player;

public class DetonateCommand implements Command {

    @Override
    public void execute(GameContext ctx) {
        if (!ctx.getState().isRunning()) {
            return;
        }
        ctx.write(() -> {
            Player player = ctx.getPlayer();
            if (!player.isRemoteUnlocked()) {
                return;
            }
            for (Bomb bomb : ctx.getBombs()) {
                if (bomb instanceof RemoteBomb remote && remote.isActive() && remote.getOwner() == player) {
                    remote.detonate(ctx);
                }
            }
        });
    }
}