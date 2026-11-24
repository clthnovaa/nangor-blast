package com.nangorblast.map;

import com.nangorblast.entity.block.Block;

/** Satu petak map: jenisnya, dan {@link Block} bila ada. */
public class Tile {
    private TileType type;
    private Block block;

    public Tile(TileType type, Block block) {
        if (type.isBlock() != (block != null)) {
            throw new IllegalArgumentException("Tile " + type + " dan block tidak konsisten");
        }
        this.type = type;
        this.block = block;
    }

    public static Tile floor() { return new Tile(TileType.FLOOR, null); }

    public static Tile exit() { return new Tile(TileType.EXIT, null); }

    public TileType getType() { return type; }

    /** Block di tile ini, atau null kalau tidak ada. */
    public Block getBlock() { return block; }

    /** Bisa dilewati kalau tidak ada block yang menghalangi gerakan. */
    public boolean isWalkable() { return block == null || !block.blocksMovement(); }

    public boolean blocksExplosion() { return block != null && block.blocksExplosion(); }

    /** Lepas block dari tile ini (tile jadi FLOOR). Mengembalikan block yang dilepas, atau null. */
    Block removeBlock() {
        Block removed = block;
        block = null;
        type = TileType.FLOOR;
        return removed;
    }
}
