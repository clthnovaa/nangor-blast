package com.nangorblast.map;

import java.util.Optional;

/** Jenis tile di map, lengkap dengan simbol di file map (legenda F07.2). */
public enum TileType {
    FLOOR('.'), EXIT('X'), INDESTRUCTIBLE('#'), DESTRUCTIBLE('D'), REINFORCED('R');

    private final char symbol;

    TileType(char symbol) { this.symbol = symbol; }

    public char symbol() { return symbol; }

    /** True kalau tile jenis ini berisi Block. */
    public boolean isBlock() {
        return this == INDESTRUCTIBLE || this == DESTRUCTIBLE || this == REINFORCED;
    }

    /** Cari tipe dari simbol. Simbol spawn (P, E, B) bukan tile, ditangani MapLoader. */
    public static Optional<TileType> fromSymbol(char symbol) {
        for (TileType t : values()) {
            if (t.symbol == symbol) {
                return Optional.of(t);
            }
        }
        return Optional.empty();
    }
}
