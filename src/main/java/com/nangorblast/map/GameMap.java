package com.nangorblast.map;

import com.nangorblast.entity.block.Block;
import com.nangorblast.util.Grid;
import com.nangorblast.util.Position;
import java.util.Objects;
import java.util.Optional;

/**
 * Peta permainan: grid {@link Tile} + posisi exit. Query untuk gerak dan ledakan.
 * Mutasi (mis. {@link #removeBlock}) hanya di dalam {@code ctx.write(...)}.
 */
public class GameMap {
    private final Grid<Tile> grid;
    private final Position exit;

    public GameMap(Grid<Tile> grid, Position exit) {
        this.grid = Objects.requireNonNull(grid, "grid");
        this.exit = Objects.requireNonNull(exit, "exit");
    }

    public int getWidth() { return grid.getWidth(); }

    public int getHeight() { return grid.getHeight(); }

    public boolean inBounds(Position p) { return grid.inBounds(p); }

    /** Tile di {@code p}, atau empty kalau di luar map. */
    public Optional<Tile> getTile(Position p) {
        return grid.inBounds(p) ? Optional.of(grid.get(p)) : Optional.empty();
    }

    /** Bisa dilewati entity: di dalam map dan tidak ada block penghalang. */
    public boolean isWalkable(Position p) {
        return grid.inBounds(p) && grid.get(p).isWalkable();
    }

    /** Apakah ledakan berhenti di {@code p}. Di luar map dianggap menghalangi. */
    public boolean blocksExplosion(Position p) {
        return !grid.inBounds(p) || grid.get(p).blocksExplosion();
    }

    public Optional<Block> getBlockAt(Position p) {
        return grid.inBounds(p) ? Optional.ofNullable(grid.get(p).getBlock()) : Optional.empty();
    }

    /**
     * Hancurkan block di {@code p}: tile jadi FLOOR dan block dinonaktifkan.
     *
     * @return block yang dihapus, atau empty kalau tidak ada block
     */
    public Optional<Block> removeBlock(Position p) {
        if (!grid.inBounds(p)) {
            return Optional.empty();
        }
        Block removed = grid.get(p).removeBlock();
        if (removed != null) {
            removed.setActive(false);
        }
        return Optional.ofNullable(removed);
    }

    public Position getExit() { return exit; }

    public boolean isExit(Position p) { return exit.equals(p); }
}
