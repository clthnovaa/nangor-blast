package com.nangorblast.util;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.Predicate;

/**
 * Pencari jalur terpendek pada {@link Grid} memakai BFS (Breadth-First Search).
 *
 * <p>Class ini generik: isi tiap sel grid bisa bertipe apa saja (mis. {@code Tile}
 * pada game, atau {@code Character} pada validasi layout map). Apakah sebuah sel
 * boleh dilewati ditentukan oleh {@link Predicate} yang diberikan pemanggil, sehingga
 * {@code PathFinder} tidak perlu tahu aturan game.
 *
 * <p>Gerakan hanya 4 arah (atas, bawah, kiri, kanan), tanpa diagonal.
 *
 * @param <T> tipe isi tiap sel grid
 */
public class PathFinder<T> {

    private final Grid<T> grid;
    private final Predicate<T> passable;

    /**
     * @param grid     grid yang akan ditelusuri
     * @param passable penentu apakah isi sebuah sel boleh dilewati
     */
    public PathFinder(Grid<T> grid, Predicate<T> passable) {
        this.grid = Objects.requireNonNull(grid, "grid");
        this.passable = Objects.requireNonNull(passable, "passable");
    }

    /**
     * Mencari jalur terpendek dari {@code from} ke {@code to}.
     *
     * <p>Aturan hasil:
     * <ul>
     *   <li>Jalur <b>tidak</b> menyertakan titik awal, tetapi menyertakan tujuan.</li>
     *   <li>Jika {@code from} sama dengan {@code to}, hasilnya jalur kosong (bukan {@code empty}).</li>
     *   <li>Jika tidak ada jalur, {@code to} di luar grid, atau {@code to} tidak boleh dilewati,
     *       hasilnya {@link Optional#empty()}.</li>
     *   <li>Titik awal tidak harus lolos {@code passable} (pelaku sudah berdiri di sana),
     *       tetapi harus berada di dalam grid.</li>
     * </ul>
     *
     * @param from titik awal
     * @param to   titik tujuan
     * @return daftar posisi yang dilalui secara berurutan (tidak bisa diubah), atau kosong jika tidak ada jalur
     */
    public Optional<List<Position>> findPath(Position from, Position to) {
        Objects.requireNonNull(from, "from");
        Objects.requireNonNull(to, "to");

        if (!grid.inBounds(from) || !canEnter(to)) {
            return Optional.empty();
        }
        if (from.equals(to)) {
            return Optional.of(List.of());
        }

        // Antrian: posisi yang akan dikunjungi, dari yang paling dekat ke yang paling jauh.
        Deque<Position> queue = new ArrayDeque<>();
        // Catatan "datang dari mana"; sekaligus penanda posisi yang sudah dikunjungi.
        Map<Position, Position> cameFrom = new HashMap<>();

        queue.add(from);
        cameFrom.put(from, from);

        while (!queue.isEmpty()) {
            Position current = queue.poll();
            for (Direction direction : Direction.values()) {
                Position next = current.move(direction);
                if (cameFrom.containsKey(next) || !canEnter(next)) {
                    continue;
                }
                cameFrom.put(next, current);
                if (next.equals(to)) {
                    return Optional.of(buildPath(cameFrom, from, to));
                }
                queue.add(next);
            }
        }
        return Optional.empty();
    }

    /**
     * @return true jika ada jalur dari {@code from} ke {@code to}
     */
    public boolean isReachable(Position from, Position to) {
        return findPath(from, to).isPresent();
    }

    /**
     * @return jumlah langkah terpendek dari {@code from} ke {@code to}, atau kosong jika tidak ada jalur
     */
    public OptionalInt distance(Position from, Position to) {
        return findPath(from, to)
                .map(path -> OptionalInt.of(path.size()))
                .orElseGet(OptionalInt::empty);
    }

    /** Sel boleh dimasuki jika berada di dalam grid dan lolos {@code passable}. */
    private boolean canEnter(Position position) {
        return grid.inBounds(position) && passable.test(grid.get(position));
    }

    /** Menyusun jalur dengan menelusuri catatan {@code cameFrom} mundur dari tujuan ke awal. */
    private List<Position> buildPath(Map<Position, Position> cameFrom, Position from, Position to) {
        List<Position> path = new ArrayList<>();
        for (Position p = to; !p.equals(from); p = cameFrom.get(p)) {
            path.add(p);
        }
        Collections.reverse(path);
        return Collections.unmodifiableList(path);
    }
}
