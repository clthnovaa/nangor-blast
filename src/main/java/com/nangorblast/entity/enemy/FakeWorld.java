package com.nangorblast.entity.enemy;

import com.nangorblast.entity.player.Player;
import com.nangorblast.util.Position;
import java.util.HashSet;
import java.util.Set;

/** Dunia buatan untuk test: '#' tidak bisa dilewati, karakter lain bisa; di luar baris = tidak bisa. */
final class FakeWorld implements EnemyWorld {

    private final String[] rows;
    private final Set<Position> bombs = new HashSet<>();
    private final StubPlayer player;

    FakeWorld(StubPlayer player, String... rows) {
        this.player = player;
        this.rows = rows;
    }

    void placeBomb(Position position) {
        bombs.add(position);
    }

    @Override
    public boolean isWalkable(Position p) {
        return p.y() >= 0 && p.y() < rows.length
                && p.x() >= 0 && p.x() < rows[p.y()].length()
                && rows[p.y()].charAt(p.x()) != '#';
    }

    @Override
    public boolean hasBombAt(Position p) {
        return bombs.contains(p);
    }

    @Override
    public Player getPlayer() {
        return player;
    }
}
