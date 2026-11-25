package com.nangorblast.entity.player;

import java.util.HashSet;
import java.util.Set;

import com.nangorblast.core.GameConfig;
import com.nangorblast.core.GameContext;
import com.nangorblast.entity.DamageSource;
import com.nangorblast.entity.Damageable;
import com.nangorblast.entity.Entity;
import com.nangorblast.entity.bomb.Bomb;
import com.nangorblast.entity.enemy.Enemy;
import com.nangorblast.util.Direction;
import com.nangorblast.util.Position;

public class Player extends Entity implements Damageable {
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

    public Player(Position start) {
        super(start);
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

    public boolean isRemoteUnlocked() {
        return remoteUnlocked;
    }

    public void move(Direction dir, GameContext ctx) {
        direction = dir;
        Position tujuan = position.move(dir);

        if(!ctx.getMap().isWalkable(tujuan)) {
            return;
        }
        for(Bomb bomb : ctx.getBombs()) {
            if(bomb.isActive() && bomb.getPosition().equals(tujuan)) {
                return;
            }
        }
        for(Enemy enemy : ctx.getEnemies()) {
            if(enemy.isAlive() && enemy.getPosition().equals(tujuan)) {
                return;
            }
        }
        position = tujuan;
    }

    @Override
    public void takeDamage(int amount, DamageSource source) {
        lives = Math.max(0, lives - 1); 
    }

    @Override
    public boolean isAlive() {
        return lives > 0; 
    }

}
