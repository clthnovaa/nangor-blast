package com.nangorblast.controller;

import com.nangorblast.core.GameContext;
import com.nangorblast.entity.bomb.Bomb;
import com.nangorblast.entity.bomb.BombFactory;
import com.nangorblast.entity.player.Player;
import com.nangorblast.util.Position;

public class PlaceBombCommand implements Command {

    @Override
    public void execute(GameContext ctx) {
        if (!ctx.getState().isRunning()) {
            return;
        }
        ctx.write(() -> {
            Player player = ctx.getPlayer();
            Position posisi = player.getPosition();
            if (!player.canPlaceBomb()) {
                return;
            }
            for (Bomb bomb : ctx.getBombs()) {
                if (bomb.isActive() && bomb.getPosition().equals(posisi)) {
                    return;
                }
            }
            Bomb baru = BombFactory.createBomb(player.getSelectedBombType(), posisi, player, player.getBlastRange());
            ctx.getBombs().add(baru);
            player.onBombPlaced();
        });
    }
}