package com.nangorblast.view;

import java.util.ArrayList;
import java.util.List;

import com.nangorblast.core.GameContext;
import com.nangorblast.core.GameState;
import com.nangorblast.entity.bomb.Bomb;
import com.nangorblast.entity.bomb.BombType;
import com.nangorblast.entity.enemy.AttackPattern;
import com.nangorblast.entity.enemy.BiteAttack;
import com.nangorblast.entity.enemy.BossEnemy;
import com.nangorblast.entity.enemy.BossState;
import com.nangorblast.entity.enemy.ChaseEnemy;
import com.nangorblast.entity.enemy.Enemy;
import com.nangorblast.entity.enemy.FireBreathAttack;
import com.nangorblast.entity.enemy.WingGustAttack;
import com.nangorblast.entity.explosion.Explosion;
import com.nangorblast.entity.player.Player;
import com.nangorblast.entity.powerup.PowerUp;
import com.nangorblast.entity.powerup.PowerUpType;
import com.nangorblast.map.GameMap;
import com.nangorblast.map.TileType;
import com.nangorblast.util.Direction;
import com.nangorblast.util.Position;

public record GameSnapshot(
    Sprite[][] grid,
    Sprite[][] overlay,
    int lives,
    int score,
    int remainingSeconds,
    int bombCapacity,
    int activeBombs,
    int blastRange,
    boolean invulnerable,
    BombType selectedBombType,
    GameState state,
    Direction playerDirection,
    List<Musuh> musuh) {

    /**
     * Satu musuh di layar. {@code id} tetap sama selama musuh itu hidup, dipakai GUI untuk animasi geser.
     * {@code nyawa}/{@code nyawaMaks} dipakai untuk bar nyawa Draco.
     */
    public record Musuh(int id, int x, int y, Sprite sprite, int nyawa, int nyawaMaks) {
    }

    public static GameSnapshot from(GameContext ctx) {
        GameMap map = ctx.getMap();
        Sprite[][] grid = new Sprite[map.getHeight()][map.getWidth()];
        Sprite[][] overlay = new Sprite[map.getHeight()][map.getWidth()];
        List<Musuh> musuh = new ArrayList<>();
        for (int y = 0; y < map.getHeight(); y++) {
            for (int x = 0; x < map.getWidth(); x++) {
                TileType type = map.getTile(new Position(x, y)).get().getType();
                grid[y][x] = spriteDariTile(type);
            }
        }
        for (PowerUp powerUp : ctx.getPowerUps()) {
            if (powerUp.isActive()) {
                taruh(grid, powerUp.getPosition(), spriteDariPowerUp(powerUp.getType()));
            }
        }
        for (Bomb bomb : ctx.getBombs()) {
            if (bomb.isActive()) {
                taruh(grid, bomb.getPosition(), spriteDariBomb(bomb.getType()));
            }
        }
        for (Explosion explosion : ctx.getExplosions()) {
            if (explosion.isActive()) {
                for (Position p : explosion.getAffectedTiles()) {
                    taruh(grid, p, Sprite.EXPLOSION);
                }
            }
        }
        for (Enemy enemy : ctx.getEnemies()) {
            if (!enemy.isAlive()) {
                continue;
            }
            Sprite sprite;
            if (enemy instanceof BossEnemy boss) {
                sprite = spriteDariBoss(boss);
                Sprite efek = spriteSerangan(boss);
                if (efek != null) {
                    for (Position p : boss.getWarnedTiles()) {
                        taruh(overlay, p, efek);
                    }
                }
            } else if (enemy instanceof ChaseEnemy) {
                sprite = Sprite.ENEMY_CHASE;
            } else {
                sprite = Sprite.ENEMY;
            }
            Position posisi = enemy.getPosition();
            taruh(grid, posisi, sprite);
            musuh.add(new Musuh(System.identityHashCode(enemy), posisi.x(), posisi.y(), sprite,
                    enemy.getHealth(), enemy.getMaxHealth()));
        }
        Player player = ctx.getPlayer();
        taruh(grid, player.getPosition(), Sprite.PLAYER);

        return new GameSnapshot(
                grid,
                overlay,
                player.getLives(),
                ctx.getScore().getScore(),
                ctx.getTimer().getRemainingSeconds(),
                player.getBombCapacity(),
                player.getActiveBombs(),
                player.getBlastRange(),
                player.isInvulnerable(),
                player.getSelectedBombType(),
                ctx.getState(),
                player.getDirection(),
            musuh);
    }

    private static Sprite spriteDariTile(TileType type) {
        return switch (type) {
            case FLOOR -> Sprite.FLOOR;
            case EXIT -> Sprite.EXIT;
            case INDESTRUCTIBLE -> Sprite.INDESTRUCTIBLE;
            case DESTRUCTIBLE -> Sprite.DESTRUCTIBLE;
            case REINFORCED -> Sprite.REINFORCED;
        };
    }

    private static Sprite spriteDariBomb(BombType type) {
        return switch (type) {
            case NORMAL -> Sprite.BOMB_NORMAL;
            case PUMPED -> Sprite.BOMB_PUMPED;
            case REMOTE -> Sprite.BOMB_REMOTE;
        };
    }

    private static Sprite spriteDariPowerUp(PowerUpType type) {
        return switch (type) {
            case BOMB_UP -> Sprite.POWERUP_BOMB_UP;
            case FIRE_UP -> Sprite.POWERUP_FIRE_UP;
            case SPEED_UP -> Sprite.POWERUP_SPEED_UP;
            case REMOTE_DETONATOR -> Sprite.POWERUP_REMOTE;
            case HEART -> Sprite.POWERUP_HEART;
        };
    }

    private static Sprite spriteDariBoss(BossEnemy boss) {
        if (boss.isVulnerable()) {
            return Sprite.BOSS_VULNERABLE;
        }
        if (boss.getCurrentPhase() >= 2) {
            return Sprite.BOSS_PHASE2;
        }
        return Sprite.BOSS;
    }

    private static Sprite spriteSerangan(BossEnemy boss) {
        if (boss.getState() == BossState.WARNING) {
            return Sprite.WARNING;
        }
        if (boss.getState() == BossState.ACTIVE) {
            AttackPattern pola = boss.getCurrentPattern();
            if (pola instanceof FireBreathAttack) {
                return Sprite.ATTACK_FIRE;
            }
            if (pola instanceof BiteAttack) {
                return Sprite.ATTACK_BITE;
            }
            if (pola instanceof WingGustAttack) {
                return Sprite.ATTACK_WIND;
            }
            return Sprite.WARNING;
        }
        return null;
    }

    private static void taruh(Sprite[][] layer, Position p, Sprite sprite) {
        if (p.y() >= 0 && p.y() < layer.length && p.x() >= 0 && p.x() < layer[0].length) {
            layer[p.y()][p.x()] = sprite;
        }
    }
}