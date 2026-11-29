package com.nangorblast.entity.explosion;

import com.nangorblast.core.GameConfig;
import com.nangorblast.core.GameContext;
import com.nangorblast.core.GameEventType;
import com.nangorblast.entity.DamageSource;
import com.nangorblast.entity.DamageType;
import com.nangorblast.entity.Entity;
import com.nangorblast.entity.Tickable;
import com.nangorblast.entity.bomb.BombType;
import com.nangorblast.entity.enemy.Enemy;
import com.nangorblast.entity.player.Player;
import com.nangorblast.util.Position;

import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;

/**
 * (F03)
 */
public class Explosion extends Entity implements Tickable {
    private static final AtomicLong NEXT_ACTIVATION_ID = new AtomicLong(1);

    private final int blastRange;
    private long remainingDurationMs;
    private final Player owner;
    private final BombType sourceBombType;
    private final int bossDamage;
    private final Set<Position> affectedTiles;
    private final DamageSource damageSource;
    private final Set<Entity> damagedEntities = new HashSet<>();

    public Explosion(
            Position origin,
            int blastRange,
            Player owner,
            BombType sourceBombType,
            int bossDamage,
            Set<Position> affectedTiles) {
        super(origin);
        this.blastRange = Math.max(1, blastRange);
        this.remainingDurationMs = GameConfig.EXPLOSION_DURATION_MS;
        this.owner = Objects.requireNonNull(owner, "owner");
        this.sourceBombType = Objects.requireNonNull(sourceBombType, "sourceBombType");
        this.bossDamage = bossDamage;
        this.affectedTiles = Collections.unmodifiableSet(new HashSet<>(affectedTiles));
        this.damageSource = new DamageSource(DamageType.EXPLOSION, NEXT_ACTIVATION_ID.getAndIncrement(), this);
    }

    // Max 1 damage per entity selama ledakan berlangsung
    public void applyDamage(GameContext ctx) {
        if (!active || ctx == null) {
            return;
        }
        Player player = ctx.getPlayer();
        if (player.isAlive()
                && affectedTiles.contains(player.getPosition())
                && damagedEntities.add(player)) {
            player.takeDamage(1, damageSource);
        }

        for (Enemy enemy : ctx.getEnemies()) {
            if (enemy.isAlive()
                    && affectedTiles.contains(enemy.getPosition())
                    && damagedEntities.add(enemy)) {
                int dmg = enemy.getDeathEventType() == GameEventType.BOSS_KILLED
                        ? bossDamage
                        : 1;
                enemy.takeDamage(dmg, damageSource);
            }
        }
    }

    @Override
    public void update(long deltaMs, GameContext ctx) {
        if (!active || deltaMs <= 0) {
            return;
        }
        applyDamage(ctx);
        remainingDurationMs -= deltaMs;
        if (remainingDurationMs <= 0) {
            remainingDurationMs = 0;
            active = false;
        }
    }

    public boolean containsPosition(Position pos) {
        return affectedTiles.contains(pos);
    }

    public Set<Position> getAffectedTiles() {
        return affectedTiles;
    }

    public int getBlastRange() {
        return blastRange;
    }

    public long getRemainingDurationMs() {
        return remainingDurationMs;
    }

    public Player getOwner() {
        return owner;
    }

    public BombType getSourceBombType() {
        return sourceBombType;
    }

    public DamageSource getDamageSource() {
        return damageSource;
    }
}
