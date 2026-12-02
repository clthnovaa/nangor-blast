package com.nangorblast.entity.powerup;

import com.nangorblast.entity.player.Player;
import com.nangorblast.util.Position;
import java.util.ArrayList;
import java.util.List;

/**
 * Player pengganti untuk test: hanya mencatat method efek yang dipanggil.
 * CATATAN: mengasumsikan Player tidak final dan punya konstruktor Player(Position).
 * Jika berbeda, cukup ubah baris super(...) di bawah.
 */
class SpyPlayer extends Player {

    final List<String> calls = new ArrayList<>();

    SpyPlayer() {
        super(new Position(1, 1));
    }

    @Override
    public void increaseBombCapacity() {
        calls.add("increaseBombCapacity");
    }

    @Override
    public void increaseBlastRange() {
        calls.add("increaseBlastRange");
    }

    @Override
    public void increaseSpeed() {
        calls.add("increaseSpeed");
    }

    @Override
    public void unlockRemote() {
        calls.add("unlockRemote");
    }

    @Override
    public void addLife() {
        calls.add("addLife");
    }
}
