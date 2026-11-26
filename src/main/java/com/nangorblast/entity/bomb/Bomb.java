package com.nangorblast.entity.bomb;

import com.nangorblast.core.GameContext;
import com.nangorblast.core.GameEvent;
import com.nangorblast.entity.Entity;
import com.nangorblast.entity.Tickable;
import com.nangorblast.entity.explosion.Explosion;
import com.nangorblast.entity.explosion.ExplosionCalculator;
import com.nangorblast.entity.player.Player;
import com.nangorblast.util.Position;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.logging.Logger;

/**
 * (F02)
 */
public abstract class Bomb extends Entity implements Tickable {
    private static final Logger log = Logger.getLogger(Bomb.class.getName());

    protected final BombType type;
    protected final Player owner;
    protected long fuseRemainingMs;
    protected final int blastRange;
    protected boolean exploded;

    protected Bomb(Position position, BombType type, Player owner, long fuseMs, int blastRange) {
        super(position);
        this.type = Objects.requireNonNull(type, "type");
        this.owner = Objects.requireNonNull(owner, "owner");
        this.fuseRemainingMs = Math.max(0, fuseMs);
        this.blastRange = Math.max(1, blastRange);
    }

    // Memicu ledakan tanpa chain reaction
    public void triggerExplosion(GameContext ctx) {
        triggerExplosion(ctx, new HashSet<>());
    }

    /**
     * Memicu ledakan bomb termasuk chain reaction
     * @param ctx context
     * @param triggeredBombs bombs
     */
    public void triggerExplosion(GameContext ctx, Set<Bomb> triggeredBombs) {
        Objects.requireNonNull(ctx, "ctx");
        Objects.requireNonNull(triggeredBombs, "triggeredBombs");

        if (exploded || !active || !triggeredBombs.add(this)) {
            return;
        }
        exploded = true;
        active = false;

        // TODO: panggil method pengembalian kapasitas

        Explosion explosion = ExplosionCalculator.computeAndApply(this, ctx, triggeredBombs);
        ctx.getExplosions().add(explosion);
        ctx.getEventBus().publish(new GameEvent.BombExploded(position));
        log.info(() -> type + " meledak di " + position + " (range=" + blastRange + ")");
    }

    @Override
    public void update(long deltaMs, GameContext ctx) {
        if (!active || exploded || deltaMs <= 0) {
            return;
        }
        fuseRemainingMs -= deltaMs;
        if (fuseRemainingMs <= 0) {
            triggerExplosion(ctx);
        }
    }

    // Damage ke Boss saat vulnerable
    public abstract int getBossDamage();

    public BombType getType() {
        return type;
    }

    public Player getOwner() {
        return owner;
    }

    public long getFuseRemainingMs() {
        return fuseRemainingMs;
    }

    public int getBlastRange() {
        return blastRange;
    }

    public boolean isExploded() {
        return exploded;
    }
}
