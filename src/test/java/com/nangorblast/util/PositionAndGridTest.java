package com.nangorblast.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PositionAndGridTest {

    @Test
    void moveAndManhattan() {
        Position p = new Position(2, 3);
        assertEquals(new Position(3, 3), p.move(Direction.RIGHT));
        assertEquals(new Position(2, 2), p.move(Direction.UP));
        assertEquals(5, p.manhattan(new Position(5, 5)));
    }

    @Test
    void oppositeDirection() {
        for (Direction d : Direction.values()) {
            assertEquals(d, d.opposite().opposite());
            assertEquals(0, d.dx() + d.opposite().dx());
            assertEquals(0, d.dy() + d.opposite().dy());
        }
    }

    @Test
    void gridBoundsGetSet() {
        Grid<String> g = new Grid<>(14, 10);
        assertTrue(g.inBounds(new Position(13, 9)));
        assertFalse(g.inBounds(new Position(14, 0)));
        assertFalse(g.inBounds(new Position(0, -1)));
        g.set(new Position(4, 4), "R");
        assertEquals("R", g.get(new Position(4, 4)));
        assertThrows(IndexOutOfBoundsException.class, () -> g.get(new Position(-1, 0)));
    }
}
