package com.nangorblast.core;

import com.nangorblast.entity.DamageSource;
import com.nangorblast.entity.block.Block;
import com.nangorblast.entity.enemy.Enemy;
import com.nangorblast.entity.powerup.PowerUp;
import com.nangorblast.util.Position;

/**
 * Event yang dipublikasikan lewat {@link EventBus}. Tiap jenis event adalah record sendiri,
 * jadi subscriber cukup: {@code bus.subscribe(GameEvent.EnemyKilled.class, e -> ...)}.
 */
public interface GameEvent {
    GameEventType type();

    record EnemyKilled(Enemy enemy) implements GameEvent {
        @Override public GameEventType type() { return GameEventType.ENEMY_KILLED; }
    }

    record BossKilled(Enemy boss) implements GameEvent {
        @Override public GameEventType type() { return GameEventType.BOSS_KILLED; }
    }

    /** Block hancur; {@code DestructibleBlock} bisa menyimpan power-up untuk di-drop. */
    record BlockDestroyed(Position position, Block block) implements GameEvent {
        @Override public GameEventType type() { return GameEventType.BLOCK_DESTROYED; }
    }

    record PlayerHit(DamageSource source) implements GameEvent {
        @Override public GameEventType type() { return GameEventType.PLAYER_HIT; }
    }

    record PlayerDied() implements GameEvent {
        @Override public GameEventType type() { return GameEventType.PLAYER_DIED; }
    }

    record BombExploded(Position position) implements GameEvent {
        @Override public GameEventType type() { return GameEventType.BOMB_EXPLODED; }
    }

    record PowerUpTaken(PowerUp powerUp) implements GameEvent {
        @Override public GameEventType type() { return GameEventType.POWERUP_TAKEN; }
    }

    record ExitReached() implements GameEvent {
        @Override public GameEventType type() { return GameEventType.EXIT_REACHED; }
    }
}
