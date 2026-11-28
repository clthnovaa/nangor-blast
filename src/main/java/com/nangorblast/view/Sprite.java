package com.nangorblast.view;

public enum Sprite {
    FLOOR('.'),
    INDESTRUCTIBLE('#'),
    DESTRUCTIBLE('D'),
    REINFORCED('R'),
    EXIT('X'),
    PLAYER('P'),
    ENEMY('E'),
    BOSS('B'),
    BOMB_NORMAL('o'),
    BOMB_PUMPED('O'),
    BOMB_REMOTE('@'),
    EXPLOSION('*'),
    WARNING('!'),
    POWERUP('+');

    private final char symbol;

    Sprite(char symbol) {
        this.symbol = symbol;
    }

    public char symbol() {
        return symbol;
    }
}
