package com.nangorblast.entity.enemy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.nangorblast.util.Position;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class PatrolRouteTest {

    private static final Position A = new Position(1, 1);
    private static final Position B = new Position(5, 1);
    private static final Position C = new Position(5, 5);

    @Test
    void current_startsAtFirstWaypoint() {
        assertEquals(A, new PatrolRoute(List.of(A, B, C)).current());
    }

    @Test
    void advance_visitsWaypointsInOrderAndWrapsAround() {
        PatrolRoute route = new PatrolRoute(List.of(A, B, C));

        route.advance();
        assertEquals(B, route.current());
        route.advance();
        assertEquals(C, route.current());
        route.advance();
        assertEquals(A, route.current());
    }

    @Test
    void advance_singleWaypoint_staysThere() {
        PatrolRoute route = new PatrolRoute(List.of(A));

        route.advance();

        assertEquals(A, route.current());
    }

    @Test
    void nearestWaypoint_usesManhattanDistance() {
        PatrolRoute route = new PatrolRoute(List.of(A, B, C));

        assertEquals(B, route.nearestWaypoint(new Position(4, 2)));
        assertEquals(C, route.nearestWaypoint(new Position(6, 6)));
    }

    @Test
    void nearestWaypoint_tie_returnsEarlierWaypoint() {
        PatrolRoute route = new PatrolRoute(List.of(A, B));

        assertEquals(A, route.nearestWaypoint(new Position(3, 1)));
    }

    @Test
    void alignTo_makesNearestWaypointTheCurrentOne() {
        PatrolRoute route = new PatrolRoute(List.of(A, B, C));

        route.alignTo(new Position(5, 4));

        assertEquals(C, route.current());
    }

    @Test
    void constructor_rejectsNullAndEmpty() {
        assertThrows(NullPointerException.class, () -> new PatrolRoute(null));
        assertThrows(IllegalArgumentException.class, () -> new PatrolRoute(List.of()));
    }

    @Test
    void constructor_copiesTheGivenList() {
        List<Position> source = new ArrayList<>(List.of(A, B));
        PatrolRoute route = new PatrolRoute(source);

        source.clear();

        assertEquals(List.of(A, B), route.getWaypoints());
    }
}
