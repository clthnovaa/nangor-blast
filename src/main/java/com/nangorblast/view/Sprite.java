package com.nangorblast.view;

public enum Sprite {
    FLOOR('.'),
    INDESTRUCTIBLE('#'),
    DESTRUCTIBLE('D'),
    REINFORCED('R'),
    EXIT('X'),
    PLAYER('P'),
    ENEMY('E'),
    ENEMY_CHASE('E'),
    BOSS('B'),
    BOSS_VULNERABLE('B'),
    BOSS_PHASE2('B'),
    BOMB_NORMAL('o'),
    BOMB_PUMPED('O'),
    BOMB_REMOTE('@'),
    EXPLOSION('*'),
    WARNING('!'),
    ATTACK_FIRE('*'),
    ATTACK_BITE('*'),
    ATTACK_WIND('*'),
    POWERUP_BOMB_UP('+'),
    POWERUP_FIRE_UP('f'),
    POWERUP_SPEED_UP('s'),
    POWERUP_REMOTE('r'),
    POWERUP_HEART('h');

    private final char symbol;

    Sprite(char symbol) {
        this.symbol = symbol;
    }

    public char symbol() {
        return symbol;
    }
}
