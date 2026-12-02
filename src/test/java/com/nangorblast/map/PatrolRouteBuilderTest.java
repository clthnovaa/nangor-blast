package com.nangorblast.map;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

import com.nangorblast.entity.enemy.PatrolRoute;
import com.nangorblast.util.Position;

class PatrolRouteBuilderTest {

    @Test
    void jalurKeTileTerjauhDalamEmpatLangkah() {
        PatrolRouteBuilder builder = new PatrolRouteBuilder(List.of(
            "########",
            "#E.....#",
            "########"));
        PatrolRoute route = builder.buat(new Position(1, 1));
        assertEquals(List.of(new Position(1, 1), new Position(5, 1)), route.getWaypoints());
    }

    @Test
    void tidakLewatTembokAtauBlock() {
        PatrolRouteBuilder builder = new PatrolRouteBuilder(List.of(
            "#####",
            "#E.D.",
            "#####"));
        PatrolRoute route = builder.buat(new Position(1, 1));
        assertEquals(List.of(new Position(1, 1), new Position(2, 1)), route.getWaypoints());
    }

    @Test
    void terkurungHanyaSatuTitik() {
        PatrolRouteBuilder builder = new PatrolRouteBuilder(List.of(
            "###",
            "#E#",
            "###"));
        PatrolRoute route = builder.buat(new Position(1, 1));
        assertEquals(List.of(new Position(1, 1)), route.getWaypoints());
    }
}