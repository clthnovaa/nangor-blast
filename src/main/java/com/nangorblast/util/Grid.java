package com.nangorblast.util;

/**
 * Grid 2D generik berukuran tetap. Dipakai {@code GameMap} (Grid&lt;Tile&gt;)
 * dan bisa dipakai modul lain (mis. PathFinder).
 *
 * @param <T> tipe isi sel
 */
public class Grid<T> {
    private final int width;
    private final int height;
    private final Object[] cells;

    public Grid(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Ukuran grid harus positif: " + width + "x" + height);
        }
        this.width = width;
        this.height = height;
        this.cells = new Object[width * height];
    }

    public int getWidth() { return width; }

    public int getHeight() { return height; }

    /** True kalau {@code p} berada di dalam grid. */
    public boolean inBounds(Position p) {
        return p.x() >= 0 && p.x() < width && p.y() >= 0 && p.y() < height;
    }

    /** @throws IndexOutOfBoundsException kalau di luar grid (cek dulu dengan {@link #inBounds}). */
    @SuppressWarnings("unchecked")
    public T get(Position p) {
        return (T) cells[index(p)];
    }

    /** @throws IndexOutOfBoundsException kalau di luar grid. */
    public void set(Position p, T value) {
        cells[index(p)] = value;
    }

    private int index(Position p) {
        if (!inBounds(p)) {
            throw new IndexOutOfBoundsException("Di luar grid " + width + "x" + height + ": " + p);
        }
        return p.y() * width + p.x();
    }
}
