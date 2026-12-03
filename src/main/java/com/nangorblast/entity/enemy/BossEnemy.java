package com.nangorblast.entity.enemy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;

import com.nangorblast.core.GameConfig;
import com.nangorblast.core.GameContext;
import com.nangorblast.core.GameEventType;
import com.nangorblast.entity.DamageSource;
import com.nangorblast.entity.DamageType;
import com.nangorblast.entity.bomb.Bomb;
import com.nangorblast.entity.player.Player;
import com.nangorblast.map.GameMap;
import com.nangorblast.util.Direction;
import com.nangorblast.util.Position;

/** Induk semua Boss. Mengatur siklus COOLDOWN -> WARNING -> ACTIVE dan transisi fase HP. */
public abstract class BossEnemy extends Enemy {
    private static final AtomicLong ATTACK_ID_GENERATOR = new AtomicLong(100_000L);
    private static final long CONTACT_COOLDOWN_MS = 1000L;

    protected final int maxHealth;
    protected int currentPhase;
    protected Direction direction;
    protected BossState state;
    protected long stateTimerMs;
    protected long attackCooldown;
    protected boolean vulnerable;
    protected AttackPattern currentPattern;
    protected AttackPattern lastPattern;
    protected final List<AttackPattern> availablePatterns;
    protected final Set<Position> warnedTiles;

    private double speed;
    private long moveTimerMs;
    private long vulnerableTimerMs;
    private long contactTimerMs;
    private long currentAttackActivationId;
    private final Set<Long> hitActivationIds;
    private final Random random;

    protected BossEnemy(Position position, int maxHealth, double speed, int scoreValue) {
        super(position, maxHealth, scoreValue);
        this.maxHealth = maxHealth;
        this.speed = speed;
        this.currentPhase = 1;
        this.direction = Direction.LEFT;
        this.state = BossState.COOLDOWN;
        this.attackCooldown = GameConfig.BOSS_COOLDOWN_MS;
        this.stateTimerMs = GameConfig.BOSS_COOLDOWN_MS;
        this.vulnerable = false; // rentan hanya setelah Fire Breath / Swoop
        this.vulnerableTimerMs = 0;
        this.availablePatterns = new ArrayList<>();
        this.warnedTiles = new HashSet<>();
        this.hitActivationIds = new HashSet<>();
        this.random = new Random();
    }

    @Override
    public void update(long deltaMs, GameContext ctx) {
        if (!isAlive() || deltaMs <= 0 || !ctx.getState().isRunning()) {
            return;
        }

        if (contactTimerMs > 0) {
            contactTimerMs = Math.max(0, contactTimerMs - deltaMs);
        }
        applyContactDamage(ctx);

        if (vulnerable && vulnerableTimerMs > 0) {
            vulnerableTimerMs -= deltaMs;
            if (vulnerableTimerMs <= 0) {
                vulnerable = false;
            }
        }

        switch (state) {
            case COOLDOWN -> updateCooldown(deltaMs, ctx);
            case WARNING -> updateWarning(deltaMs, ctx);
            case ACTIVE -> updateActive(deltaMs, ctx);
        }
    }

    private void updateCooldown(long deltaMs, GameContext ctx) {
        updateMovement(deltaMs, ctx);
        stateTimerMs -= deltaMs;
        if (stateTimerMs <= 0) {
            AttackPattern next = selectNextPattern(ctx);
            if (next != null) {
                Set<Position> targets = next.computeTargetTiles(this, ctx);
                if (!targets.isEmpty()) {
                    currentPattern = next;
                    lastPattern = next;
                    warnedTiles.clear();
                    warnedTiles.addAll(targets);
                    state = BossState.WARNING;
                    stateTimerMs = GameConfig.BOSS_WARNING_MS;
                    vulnerable = false;
                    return;
                }
            }
            stateTimerMs = 1000L;
        }
    }

    private void updateWarning(long deltaMs, GameContext ctx) {
        stateTimerMs -= deltaMs;
        if (stateTimerMs <= 0) {
            state = BossState.ACTIVE;
            stateTimerMs = currentPattern.getDurationMs(currentPhase);
            currentAttackActivationId = ATTACK_ID_GENERATOR.incrementAndGet();
            currentPattern.execute(this, Collections.unmodifiableSet(warnedTiles), ctx);
            damagePlayerInTargets(ctx, 1);
        }
    }

    private void updateActive(long deltaMs, GameContext ctx) {
        // Jika player masuk ke zona serangan selama durasi ACTIVE masih berlangsung
        damagePlayerInTargets(ctx, 1);

        stateTimerMs -= deltaMs;
        if (stateTimerMs <= 0) {
            boolean shouldBeVulnerable = currentPattern != null && currentPattern.makesBossVulnerable();
            warnedTiles.clear();
            currentPattern = null;
            state = BossState.COOLDOWN;
            stateTimerMs = attackCooldown;
            if (shouldBeVulnerable) {
                vulnerable = true;
                vulnerableTimerMs = GameConfig.BOSS_VULNERABLE_MS;
            }
        }
    }

    private void updateMovement(long deltaMs, GameContext ctx) {
        if (speed <= 0) {
            return;
        }
        long stepIntervalMs = Math.max(200L, (long) (1000.0 / speed));
        moveTimerMs += deltaMs;
        if (moveTimerMs < stepIntervalMs) {
            return;
        }
        moveTimerMs = 0;

        Player player = ctx.getPlayer();
        GameMap map = ctx.getMap();
        Position target = player.getPosition();

        Direction bestDir = null;
        int bestDist = position.manhattan(target);

        for (Direction d : Direction.values()) {
            Position next = position.move(d);
            if (canMoveTo(next, map, ctx)) {
                int dist = next.manhattan(target);
                // Jaga jarak minimal 1 tile agar tidak langsung menumpuk di posisi player
                if (dist >= 1 && dist < bestDist) {
                    bestDist = dist;
                    bestDir = d;
                }
            }
        }

        if (bestDir != null) {
            this.direction = bestDir;
            setPosition(position.move(bestDir));
        }
    }

    private boolean canMoveTo(Position p, GameMap map, GameContext ctx) {
        if (!map.isWalkable(p)) {
            return false;
        }
        for (Bomb b : ctx.getBombs()) {
            if (b.isActive() && b.getPosition().equals(p)) {
                return false;
            }
        }
        for (Enemy e : ctx.getEnemies()) {
            if (e != this && e.isAlive() && e.getPosition().equals(p)) {
                return false;
            }
        }
        return true;
    }

    /** Memberikan damage ke player jika berada di tile serangan aktif (1x per aktivasi). */
    public void damagePlayerInTargets(GameContext ctx, int damage) {
        Player player = ctx.getPlayer();
        if (player.isAlive() && warnedTiles.contains(player.getPosition())) {
            DamageSource src = new DamageSource(DamageType.BOSS_ATTACK, currentAttackActivationId, this);
            player.takeDamage(damage, src);
        }
    }

    @Override
    public void takeDamage(int amount, DamageSource source) {
        if (!isAlive() || amount <= 0 || !vulnerable) {
            return;
        }
        if (source != null && !hitActivationIds.add(source.activationId())) {
            return;
        }
        super.takeDamage(amount, source);
        updatePhase();
    }

    protected AttackPattern selectNextPattern(GameContext ctx) {
        List<AttackPattern> usable = new ArrayList<>();
        for (AttackPattern pattern : availablePatterns) {
            if (pattern.isUsable(this, ctx)) {
                usable.add(pattern);
            }
        }
        if (usable.isEmpty()) {
            return null;
        }
        if (usable.size() > 1 && lastPattern != null) {
            List<AttackPattern> nonRepeated = new ArrayList<>(usable);
            nonRepeated.remove(lastPattern);
            if (!nonRepeated.isEmpty()) {
                return nonRepeated.get(random.nextInt(nonRepeated.size()));
            }
        }
        return usable.get(random.nextInt(usable.size()));
    }

    protected void updatePhase() {
        if (isAlive() && currentPhase == 1 && getHealth() <= GameConfig.DRACO_PHASE2_HEALTH_THRESHOLD) {
            enterPhaseTwo();
        }
    }

    protected void enterPhaseTwo() {
        currentPhase = 2;
        attackCooldown = Math.max(2000L, (long) (GameConfig.BOSS_COOLDOWN_MS * 0.7));
    }

    protected void applyContactDamage(GameContext ctx) {
        if (contactTimerMs > 0) {
            return;
        }
        Player player = ctx.getPlayer();
        if (player.isAlive() && player.getPosition().equals(position)) {
            long contactId = ATTACK_ID_GENERATOR.incrementAndGet();
            player.takeDamage(1, new DamageSource(DamageType.ENEMY_CONTACT, contactId, this));
            contactTimerMs = CONTACT_COOLDOWN_MS;
        }
    }

    @Override
    public GameEventType getDeathEventType() {
        return GameEventType.BOSS_KILLED;
    }

    public boolean isVulnerable() { return vulnerable; }

    public int getCurrentPhase() { return currentPhase; }

    public Set<Position> getWarnedTiles() { return Collections.unmodifiableSet(warnedTiles); }

    public BossState getState() { return state; }

    public Direction getDirection() { return direction; }

    public void setDirection(Direction direction) {
        this.direction = Objects.requireNonNull(direction, "direction");
    }

    public AttackPattern getCurrentPattern() { return currentPattern; }

    public double getSpeed() { return speed; }

    protected void setSpeed(double speed) { this.speed = speed; }
}
