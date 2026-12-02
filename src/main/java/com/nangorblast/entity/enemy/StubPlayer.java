package com.nangorblast.entity.enemy;

import com.nangorblast.entity.DamageSource;
import com.nangorblast.entity.player.Player;
import com.nangorblast.util.Position;
import java.util.ArrayList;
import java.util.List;

/**
 * Player pengganti untuk test enemy: posisinya bisa dipindah dan semua damage yang diterimanya dicatat.
 * CATATAN: mengasumsikan Player tidak final, punya konstruktor Player(Position), dan metode
 * isAlive()/takeDamage(int, DamageSource) tidak final. Jika berbeda, ubah di file ini saja.
 */
final class StubPlayer extends Player {

    final List<Integer> damages = new ArrayList<>();
    final List<DamageSource> sources = new ArrayList<>();
    private boolean alive = true;

    StubPlayer(Position position) {
        super(position);
    }

    void moveTo(Position newPosition) {
        this.position = newPosition;
    }

    void setAlive(boolean alive) {
        this.alive = alive;
    }

    @Override
    public boolean isAlive() {
        return alive;
    }

    @Override
    public void takeDamage(int amount, DamageSource source) {
        damages.add(amount);
        sources.add(source);
    }
}
