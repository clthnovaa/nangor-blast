package com.nangorblast.view;

import com.nangorblast.core.GameContext;
import com.nangorblast.core.GameEventType;
import com.nangorblast.core.GameState;
import com.nangorblast.entity.bomb.Bomb;
import com.nangorblast.entity.enemy.Enemy;
import com.nangorblast.entity.explosion.Explosion;
import com.nangorblast.entity.player.Player;
import com.nangorblast.entity.powerup.PowerUp;
import com.nangorblast.map.GameMap;
import com.nangorblast.map.TileType;
import com.nangorblast.util.Direction;
import com.nangorblast.util.Position;

public record GameSnapshot(
    Sprite[][] grid,
    int lives,
    int score,
    int remainingSeconds,
    int bombCapacity,
    int activeBombs,
    int blastRange,
    boolean invulnerable,
    GameState state,
    Direction playerDirection) {
        public static GameSnapshot from(GameContext ctx) {
            GameMap map = ctx.getMap();
            Sprite[][] grid = new Sprite[map.getHeight()][map.getWidth()];
            for (int y = 0; y < map.getHeight(); y++) {
                for (int x = 0; x < map.getWidth(); x++) {
                    TileType type = map.getTile(new Position(x, y)).get().getType();
                    grid[y][x] = spriteDariTile(type);
                }
            }
            for (PowerUp powerUp : ctx.getPowerUps()) {
                if (powerUp.isActive()) {
                    // TODO jenis power-up setelah kode Zafran masuk
                    taruh(grid, powerUp.getPosition(), Sprite.POWERUP);
                }
            }
            for (Bomb bomb : ctx.getBombs()) {
                if (bomb.isActive()) {
                    // TODO jenis bomb setelah PR Zaidan masuk
                    taruh(grid, bomb.getPosition(), Sprite.BOMB_NORMAL);
                }
            }
            for (Explosion explosion : ctx.getExplosions()) {
                if (explosion.isActive()) {
                    // TODO semua tile ledakan setelah PR Zaidan masuk
                    taruh(grid, explosion.getPosition(), Sprite.EXPLOSION);
                }
            }
            for (Enemy enemy : ctx.getEnemies()) {
                if (enemy.isAlive()) {
                    boolean boss = enemy.getDeathEventType() == GameEventType.BOSS_KILLED;
                    taruh(grid, enemy.getPosition(), boss ? Sprite.BOSS : Sprite.ENEMY);
                }
            }
            Player player = ctx.getPlayer();
            taruh(grid, player.getPosition(), Sprite.PLAYER);

            return new GameSnapshot(
                grid, 
                player.getLives(),
                ctx.getScore().getScore(),
                ctx.getTimer().getRemainingSeconds(),
                player.getBombCapacity(),
                player.getActiveBombs(),
                player.getBlastRange(),
                player.isInvulnerable(),
                ctx.getState(),
                player.getDirection());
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

        private static void taruh(Sprite[][] grid, Position p, Sprite sprite) {
            if (p.y() >= 0 && p.y() < grid.length && p.x() >= 0 && p.x() < grid[0].length) {
                grid[p.y()][p.x()] = sprite;
            }
        }
    }
