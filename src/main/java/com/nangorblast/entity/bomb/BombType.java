package com.nangorblast.entity.bomb;

// Jenis bomb yang dapat digunakan (F02.2)
public enum BombType {
    NORMAL('o'),
    PUMPED('O'),
    REMOTE('@');

    private final char symbol;

    BombType(char symbol) {
        this.symbol = symbol;
    }

    // Simbol default
    public char symbol() {
        return symbol;
    }
}

