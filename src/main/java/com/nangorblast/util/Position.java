package com.nangorblast.util;

/** Koordinat 0-indexed di grid: x = kolom (0..13), y = baris (0..9). Immutable. */
public record Position(int x, int y) {

    /** Posisi satu langkah ke arah {@code d}. */
    public Position move(Direction d) {
        return new Position(x + d.dx(), y + d.dy());
    }

    /** Jarak Manhattan ke posisi lain. */
    public int manhattan(Position o) {
        return Math.abs(x - o.x) + Math.abs(y - o.y);
    }
}
