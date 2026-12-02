package com.nangorblast.core;

/** Semua konstanta gameplay (context.md §8). Jangan hardcode angka gameplay di tempat lain. */
public final class GameConfig {
    private GameConfig() { }

    // Map
    public static final int MAP_WIDTH = 14;
    public static final int MAP_HEIGHT = 10;
    public static final String MAP_PATH = "config/maps/green_garden.txt";

    // Waktu
    public static final int GAME_DURATION_S = 300;

    // Player
    public static final int PLAYER_START_LIVES = 3;
    public static final int PLAYER_MAX_LIVES = 5;
    public static final int PLAYER_START_BOMB_CAPACITY = 1;
    public static final int PLAYER_MAX_BOMB_CAPACITY = 3;
    public static final int PLAYER_START_BLAST_RANGE = 1;
    public static final int PLAYER_MAX_BLAST_RANGE = 5;
    public static final int SPEED_UP_BONUS_PERCENT = 50;
    public static final int SPEED_UP_MAX_BONUS_PERCENT = 100;
    public static final long INVULNERABLE_MS = 1500;
    public static final long PLAYER_BASE_MOVE_INTERVAL_MS = 200;

    // Bomb & explosion
    public static final long NORMAL_FUSE_MS = 3000;
    public static final long PUMPED_FUSE_MS = 4500;
    public static final int PUMPED_RANGE_BONUS = 2;
    public static final int PUMPED_RANGE_MAX = 7;
    public static final long EXPLOSION_DURATION_MS = 500;
    public static final int BOSS_DAMAGE_NORMAL_BOMB = 1;
    public static final int BOSS_DAMAGE_PUMPED_BOMB = 2;

    // Enemy
    public static final int NORMAL_ENEMY_COUNT = 5;
    public static final int NORMAL_ENEMY_HEALTH = 1;
    public static final long NORMAL_ENEMY_MOVE_INTERVAL_MS = 500;
    public static final int NORMAL_ENEMY_CONTACT_DAMAGE = 1;
    public static final int CHASE_DETECTION_TILES = 3;

    // Boss Draco
    public static final int DRACO_HEALTH = 8;
    public static final int DRACO_PHASE2_HEALTH_THRESHOLD = 4;
    public static final long BOSS_WARNING_MS = 1000;
    public static final long BOSS_COOLDOWN_MS = 5000;
    public static final long BOSS_VULNERABLE_MS = 4000;

    // Power-up
    public static final double POWERUP_DROP_CHANCE = 0.30;

    // Skor
    public static final int SCORE_NORMAL_ENEMY = 100;
    public static final int SCORE_DRACO = 500;
    public static final int SCORE_PER_REMAINING_LIFE = 100;
    public static final int SCORE_PER_REMAINING_SECOND = 10;

    // Interval thread (context.md §7)
    public static final long PLAYER_ACTION_TICK_MS = 50;
    public static final long ENEMY_LOOP_TICK_MS = 100;
    public static final long BOMB_MAP_TICK_MS = 50;
    public static final long PRINT_MAP_TICK_MS = 33; // ~30 fps
    public static final long GAME_TIMER_TICK_MS = 1000;
    public static final long GAME_PROCESS_TICK_MS = 50; // cek IS GAME OVER?
}
