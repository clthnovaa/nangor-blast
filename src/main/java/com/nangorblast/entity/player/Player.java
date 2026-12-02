package com.nangorblast.entity.player;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Queue;
import java.util.Set;

import com.nangorblast.core.GameConfig;
import com.nangorblast.core.GameContext;
import com.nangorblast.entity.DamageSource;
import com.nangorblast.entity.Damageable;
import com.nangorblast.entity.Entity;
import com.nangorblast.entity.Tickable;
import com.nangorblast.entity.bomb.Bomb;
import com.nangorblast.entity.bomb.BombType;
import com.nangorblast.entity.enemy.Enemy;
import com.nangorblast.entity.powerup.PowerUp;
import com.nangorblast.util.Direction;
import com.nangorblast.util.Position;

public class Player extends Entity implements Damageable, Tickable {
    private Direction direction = Direction.DOWN;
    private int lives = GameConfig.PLAYER_START_LIVES;
    private int bombCapacity = GameConfig.PLAYER_START_BOMB_CAPACITY;
    private int activeBombs = 0;
    private int blastRange = GameConfig.PLAYER_START_BLAST_RANGE;
    private double speed = 1.0;
    private boolean invulnerable = false;
    private boolean remoteUnlocked = false;
    private long invulnerableTimerMs = 0;
    private final Set<Long> hitActivationIds = new HashSet<>();
    private final Position spawnPoint;
    private boolean perluRespawn = false;
    private long moveCooldownMs = 0;
    private BombType selectedBombType = BombType.NORMAL;

    public Player(Position start) {
        super(start);
        spawnPoint = start;
    }

    public Direction getDirection() {
        return direction;
    }

    public int getLives() {
        return lives; 
    }

    public int getBombCapacity() {
        return bombCapacity;
    }

    public int getActiveBombs() {
        return activeBombs;
    }

    public int getBlastRange() {
        return blastRange;
    }

    public double getSpeed() {
        return speed;
    }

    public boolean isInvulnerable() {
        return invulnerable;
    }

    public BombType getSelectedBombType() {
        return selectedBombType;
    }

    public boolean isRemoteUnlocked() {
        return remoteUnlocked;
    }

    public void move(Direction dir, GameContext ctx) {
        if (moveCooldownMs > 0) {
            return;
        }

        direction = dir;
        Position tujuan = position.move(dir);

        if (!ctx.getMap().isWalkable(tujuan)) {
            return;
        }
        Bomb bomb = bombDi(tujuan, ctx);
        if (bomb != null) {
            bomb.kick(dir);
            return;
        }
        if (adaMusuhDi(tujuan, ctx)) {
            return;
        }
        position = tujuan;
        moveCooldownMs = (long) (GameConfig.PLAYER_BASE_MOVE_INTERVAL_MS / speed);
        ambilPowerUp(ctx);
    }

    @Override
    public void takeDamage(int amount, DamageSource source) {
        if (invulnerable || perluRespawn || !isAlive()) {
            return;
        }
        if (source != null) {
            if (hitActivationIds.contains(source.activationId())) {
                return;
            }
            hitActivationIds.add(source.activationId());
        }
        lives--;
        if (isAlive()) {
            perluRespawn = true;
        }
    }

    @Override
    public boolean isAlive() {
        return lives > 0; 
    }

    @Override 
    public void update(long deltaMs, GameContext ctx) {
        if (moveCooldownMs > 0) {
            moveCooldownMs = Math.max(0, moveCooldownMs - deltaMs);
        }

        if (invulnerable) {
            invulnerableTimerMs -= deltaMs;
            if (invulnerableTimerMs <= 0) {
                invulnerable = false;
                invulnerableTimerMs = 0;
            }
        }
        if (perluRespawn) {
            respawn(cariTileKosongTerdekat(ctx));
            perluRespawn = false;
        }
    }

    public void respawn(Position spawn) {
        position = spawn;
        invulnerable = true;
        invulnerableTimerMs = GameConfig.INVULNERABLE_MS;
    }

    public void addLife() {
        if (lives < GameConfig.PLAYER_MAX_LIVES) {
            lives++;
        }
    }

    public void increaseBombCapacity() {
        if (bombCapacity < GameConfig.PLAYER_MAX_BOMB_CAPACITY) {
            bombCapacity++;
        }
    }

    public void increaseBlastRange() {
        if (blastRange < GameConfig.PLAYER_MAX_BLAST_RANGE) {
            blastRange++;
        }
    }

    public void increaseSpeed() {
        double tambahan = GameConfig.SPEED_UP_BONUS_PERCENT / 100.0;
        double maksimum = 1.0 + GameConfig.SPEED_UP_MAX_BONUS_PERCENT / 100.0;
        speed = Math.min(maksimum, speed + tambahan);
    }

    public void toggleBombType() {
        selectedBombType = switch (selectedBombType) {
            case NORMAL -> BombType.PUMPED;
            case PUMPED -> remoteUnlocked ? BombType.REMOTE : BombType.NORMAL;
            case REMOTE -> BombType.NORMAL;
        };
    }

    public void unlockRemote() {
        remoteUnlocked = true;
    }

    public boolean canPlaceBomb() {
        return activeBombs < bombCapacity;
    }

    public void onBombPlaced() {
        activeBombs++;
    }

    public void onBombExploded() {
        if (activeBombs > 0) {
            activeBombs--;
        }
    }

    private Position cariTileKosongTerdekat(GameContext ctx) {
        Queue<Position> antrian = new ArrayDeque<>();
        Set<Position> sudahDicek = new HashSet<>();
        antrian.add(spawnPoint);
        sudahDicek.add(spawnPoint);

        while (!antrian.isEmpty()) {
            Position p = antrian.poll();
            if (bombDi(p, ctx) == null && !adaMusuhDi(p, ctx)) {
                return p;
            }
            for (Direction d : Direction.values()) {
                Position tetangga = p.move(d);
                if (ctx.getMap().isWalkable(tetangga) && !sudahDicek.contains(tetangga)) {
                    sudahDicek.add(tetangga);
                    antrian.add(tetangga);
                }
            }
        }
        return spawnPoint;
    }

    private Bomb bombDi(Position p, GameContext ctx) {
        for (Bomb bomb : ctx.getBombs()) {
            if (bomb.isActive() && bomb.getPosition().equals(p)) {
                return bomb;
            } 
        }
        return null;
    }

    private boolean adaMusuhDi(Position p, GameContext ctx) {
        for (Enemy enemy : ctx.getEnemies()) {
            if (enemy.isAlive() && enemy.getPosition().equals(p)) {
                return true;
            }
        }
        return false;
    }

    private void ambilPowerUp(GameContext ctx) {
        for (PowerUp powerUp : ctx.getPowerUps()) {
            if (powerUp.isActive() && powerUp.getPosition().equals(position)) {
                powerUp.applyTo(this, ctx);
            }
        }
    }
}