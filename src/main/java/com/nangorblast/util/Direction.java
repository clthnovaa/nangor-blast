package com.nangorblast.util;

/** Empat arah gerak di grid. Sumbu y bertambah ke bawah (baris), x bertambah ke kanan (kolom). */
public enum Direction {
    UP(0, -1), DOWN(0, 1), LEFT(-1, 0), RIGHT(1, 0);

    private final int dx;
    private final int dy;

    Direction(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }

    /** Perubahan kolom untuk satu langkah ke arah ini. */
    public int dx() { return dx; }

    /** Perubahan baris untuk satu langkah ke arah ini. */
    public int dy() { return dy; }

    /** Arah yang berlawanan. */
    public Direction opposite() {
        return switch (this) {
            case UP -> DOWN;
            case DOWN -> UP;
            case LEFT -> RIGHT;
            case RIGHT -> LEFT;
        };
    }
}
