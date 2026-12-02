package com.nangorblast.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import org.junit.jupiter.api.Test;

/** Unit test untuk {@link PathFinder}. '#' = tidak bisa dilewati, '.' = bisa dilewati. */
class PathFinderTest {

    // CATATAN: helper ini mengasumsikan konstruktor Grid(width, height).
    // Kalau konstruktor Grid milik A1 berbeda, cukup ubah satu baris di sini.
    private static Grid<Character> gridOf(String... rows) {
        Grid<Character> grid = new Grid<>(rows[0].length(), rows.length);
        for (int y = 0; y < rows.length; y++) {
            for (int x = 0; x < rows[y].length(); x++) {
                grid.set(new Position(x, y), rows[y].charAt(x));
            }
        }
        return grid;
    }

    private static PathFinder<Character> finderOf(String... rows) {
        return new PathFinder<>(gridOf(rows), c -> c != '#');
    }

    @Test
    void findPath_straightLine_returnsEveryStepWithoutStart() {
        PathFinder<Character> finder = finderOf(".....");

        Optional<List<Position>> path = finder.findPath(new Position(0, 0), new Position(4, 0));

        assertTrue(path.isPresent());
        assertEquals(List.of(new Position(1, 0), new Position(2, 0),
                new Position(3, 0), new Position(4, 0)), path.get());
    }

    @Test
    void findPath_wallInTheWay_goesAroundIt() {
        PathFinder<Character> finder = finderOf(
                "..#..",
                "..#..",
                ".....");

        Optional<List<Position>> path = finder.findPath(new Position(0, 0), new Position(4, 0));

        assertTrue(path.isPresent());
        assertEquals(8, path.get().size());
        assertFalse(path.get().contains(new Position(2, 0)));
        assertFalse(path.get().contains(new Position(2, 1)));
    }

    @Test
    void findPath_everyStepIsAdjacentToThePreviousOne() {
        PathFinder<Character> finder = finderOf(
                "..#..",
                "..#..",
                ".....");
        Position start = new Position(0, 0);

        List<Position> path = finder.findPath(start, new Position(4, 0)).orElseThrow();

        Position previous = start;
        for (Position step : path) {
            assertEquals(1, previous.manhattan(step));
            previous = step;
        }
    }

    @Test
    void findPath_returnsShortestRoute() {
        PathFinder<Character> finder = finderOf(
                "....",
                ".##.",
                "....");

        assertEquals(OptionalInt.of(5), finder.distance(new Position(0, 0), new Position(3, 2)));
    }

    @Test
    void findPath_targetEnclosedByWalls_returnsEmpty() {
        PathFinder<Character> finder = finderOf(
                ".#.",
                "##.");

        assertTrue(finder.findPath(new Position(0, 0), new Position(2, 0)).isEmpty());
        assertFalse(finder.isReachable(new Position(0, 0), new Position(2, 0)));
        assertEquals(OptionalInt.empty(), finder.distance(new Position(0, 0), new Position(2, 0)));
    }

    @Test
    void findPath_sameStartAndGoal_returnsEmptyPathWithDistanceZero() {
        PathFinder<Character> finder = finderOf("...");
        Position p = new Position(1, 0);

        assertEquals(Optional.of(List.of()), finder.findPath(p, p));
        assertTrue(finder.isReachable(p, p));
        assertEquals(OptionalInt.of(0), finder.distance(p, p));
    }

    @Test
    void findPath_targetOutsideGrid_returnsEmpty() {
        PathFinder<Character> finder = finderOf("...");

        assertTrue(finder.findPath(new Position(0, 0), new Position(5, 5)).isEmpty());
        assertTrue(finder.findPath(new Position(0, 0), new Position(-1, 0)).isEmpty());
    }

    @Test
    void findPath_startOutsideGrid_returnsEmpty() {
        PathFinder<Character> finder = finderOf("...");

        assertTrue(finder.findPath(new Position(9, 9), new Position(0, 0)).isEmpty());
    }

    @Test
    void findPath_targetIsBlocked_returnsEmpty() {
        PathFinder<Character> finder = finderOf(".#.");

        assertTrue(finder.findPath(new Position(0, 0), new Position(1, 0)).isEmpty());
    }

    @Test
    void findPath_nullArguments_throwNullPointerException() {
        PathFinder<Character> finder = finderOf("...");

        assertThrows(NullPointerException.class, () -> finder.findPath(null, new Position(0, 0)));
        assertThrows(NullPointerException.class, () -> finder.findPath(new Position(0, 0), null));
    }

    @Test
    void pathFinder_worksWithOtherCellTypes() {
        // Bukti sifat generik: sel bertipe Integer, boleh dilewati jika nilainya < 5.
        int[][] cells = {
                {1, 9, 1},
                {1, 9, 1},
                {1, 1, 1}
        };
        Grid<Integer> grid = new Grid<>(3, 3);
        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 3; x++) {
                grid.set(new Position(x, y), cells[y][x]);
            }
        }
        PathFinder<Integer> finder = new PathFinder<>(grid, value -> value < 5);

        assertEquals(OptionalInt.of(6), finder.distance(new Position(0, 0), new Position(2, 0)));
    }
}
