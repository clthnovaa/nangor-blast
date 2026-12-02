package com.nangorblast.map;

import com.nangorblast.core.GameContext;
import com.nangorblast.entity.block.Block;
import com.nangorblast.entity.enemy.Enemy;
import com.nangorblast.entity.player.Player;
import com.nangorblast.util.Position;

/**
 * Bahan test: entitas palsu agar test core/map tidak bergantung pada class modul lain.
 * Kalau constructor Player A2 berubah, sesuaikan di sini saja.
 */
public final class TestWorld {
    private TestWorld() { }

    /** Block palsu yang menghalangi gerak dan ledakan. */
    public static Block block(Position p) {
        return new Block(p) {
            @Override public boolean blocksMovement() { return true; }

            @Override public boolean blocksExplosion() { return true; }
        };
    }

    /** Enemy palsu; {@code health} dipakai untuk membedakan creator mana yang membuatnya. */
    public static Enemy enemy(Position p, int health, int score) {
        return new Enemy(p, health, score) {
            @Override public void update(long deltaMs, GameContext ctx) { }
        };
    }

    /** Factory lengkap: musuh ke-0 health 1, ke-1 health 2, selang-seling; boss health 8. */
    public static EntityFactory factory() {
        return new EntityFactory()
                .playerCreator(Player::new)
                .blockCreator(TileType.INDESTRUCTIBLE, TestWorld::block)
                .blockCreator(TileType.DESTRUCTIBLE, TestWorld::block)
                .blockCreator(TileType.REINFORCED, TestWorld::block)
                .addNormalEnemyCreator(p -> enemy(p, 1, 100))
                .addNormalEnemyCreator(p -> enemy(p, 2, 100))
                .bossCreator(p -> enemy(p, 8, 500));
    }
}
