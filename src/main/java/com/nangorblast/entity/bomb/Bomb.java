package com.nangorblast.entity.bomb;

import com.nangorblast.core.GameContext;
import com.nangorblast.core.GameEvent;
import com.nangorblast.entity.Entity;
import com.nangorblast.entity.Tickable;
import com.nangorblast.entity.enemy.Enemy;
import com.nangorblast.entity.explosion.Explosion;
import com.nangorblast.entity.explosion.ExplosionCalculator;
import com.nangorblast.entity.player.Player;
import com.nangorblast.util.Direction;
import com.nangorblast.util.Position;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.logging.Logger;

/**
 * (F02, B02)
 */
public abstract class Bomb extends Entity implements Tickable {
    private static final Logger log = Logger.getLogger(Bomb.class.getName());
    protected static final long SLIDE_INTERVAL_MS = 100L;

    protected final BombType type;
    protected final Player owner;
    protected long fuseRemainingMs;
    protected final int blastRange;
    protected boolean exploded;
    protected Direction slidingDirection;
    protected long slideTimerMs;

    protected Bomb(Position position, BombType type, Player owner, long fuseMs, int blastRange) {
        super(position);
        this.type = Objects.requireNonNull(type, "type");
        this.owner = Objects.requireNonNull(owner, "owner");
        this.fuseRemainingMs = Math.max(0, fuseMs);
        this.blastRange = Math.max(1, blastRange);
    }

    // Menendang bomb agar meluncur sampai menabrak penghalang
    public void kick(Direction dir) {
        if (!active || exploded || dir == null) {
            return;
        }
        this.slidingDirection = dir;
        this.slideTimerMs = SLIDE_INTERVAL_MS;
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
        slidingDirection = null;
        slideTimerMs = 0L;

        // TODO: owner.onBombExploded setelah A2 merge ke main

        Explosion explosion = ExplosionCalculator.computeAndApply(this, ctx, triggeredBombs);
        ctx.getExplosions().add(explosion);
        ctx.getEventBus().publish(new GameEvent.BombExploded(position));
        log.info(() -> type + " meledak di " + position + " (range=" + blastRange + ")");
    }

    private boolean canSlideInto(Position target, GameContext ctx) {
        if (!ctx.getMap().isWalkable(target)) {
            return false;
        }
        Player player = ctx.getPlayer();
        if (player.isAlive() && player.getPosition().equals(target)) {
            return false;
        }
        for (Bomb other : ctx.getBombs()) {
            if (other != this && other.isActive() && other.getPosition().equals(target)) {
                return false;
            }
        }
        for (Enemy enemy : ctx.getEnemies()) {
            if (enemy.isAlive() && enemy.getPosition().equals(target)) {
                return false;
            }
        }
        return true;
    }

    private boolean stepSlide(GameContext ctx) {
        Position next = position.move(slidingDirection);
        if (!canSlideInto(next, ctx)) {
            return false;
        }
        position = next;

        for (Explosion exp : ctx.getExplosions()) {
            if (exp.isActive() && exp.containsPosition(position)) {
                triggerExplosion(ctx);
                return false;
            }
        }
        return true;
    }

    protected void updateSlide(long deltaMs, GameContext ctx) {
        if (slidingDirection == null || !active || exploded || deltaMs <= 0) {
            return;
        }
        slideTimerMs -= deltaMs;
        while (slideTimerMs <= 0 && slidingDirection != null && active && !exploded) {
            slideTimerMs += SLIDE_INTERVAL_MS;
            if (!stepSlide(ctx)) {
                slidingDirection = null;
                slideTimerMs = 0L;
                break;
            }
        }
    }

    @Override
    public void update(long deltaMs, GameContext ctx) {
        if (!active || exploded || deltaMs <= 0) {
            return;
        }
        fuseRemainingMs -= deltaMs;
        if (fuseRemainingMs <= 0) {
            triggerExplosion(ctx);
            return;
        }
        updateSlide(deltaMs, ctx);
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

    public boolean isSliding() {
        return slidingDirection != null;
    }

    public Direction getSlidingDirection() {
        return slidingDirection;
    }
}
