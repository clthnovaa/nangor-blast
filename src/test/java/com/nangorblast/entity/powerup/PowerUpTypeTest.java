package com.nangorblast.entity.powerup;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;

class PowerUpTypeTest {

    @Test
    void symbols_matchMapLegend() {
        assertEquals('+', PowerUpType.BOMB_UP.getSymbol());
        assertEquals('f', PowerUpType.FIRE_UP.getSymbol());
        assertEquals('s', PowerUpType.SPEED_UP.getSymbol());
        assertEquals('r', PowerUpType.REMOTE_DETONATOR.getSymbol());
        assertEquals('h', PowerUpType.HEART.getSymbol());
    }

    @Test
    void symbols_areUnique() {
        Set<Character> seen = new HashSet<>();
        for (PowerUpType type : PowerUpType.values()) {
            assertTrue(seen.add(type.getSymbol()), "simbol ganda: " + type);
        }
    }

    @Test
    void fromSymbol_roundTripsEveryType() {
        for (PowerUpType type : PowerUpType.values()) {
            assertEquals(Optional.of(type), PowerUpType.fromSymbol(type.getSymbol()));
        }
    }

    @Test
    void fromSymbol_unknownSymbol_returnsEmpty() {
        assertEquals(Optional.empty(), PowerUpType.fromSymbol('#'));
        assertEquals(Optional.empty(), PowerUpType.fromSymbol('P'));
        assertEquals(Optional.empty(), PowerUpType.fromSymbol('R')); // huruf besar bukan Remote Detonator
    }

    @Test
    void createEffect_returnsMatchingEffectClass() {
        assertInstanceOf(BombUpEffect.class, PowerUpType.BOMB_UP.createEffect());
        assertInstanceOf(FireUpEffect.class, PowerUpType.FIRE_UP.createEffect());
        assertInstanceOf(SpeedUpEffect.class, PowerUpType.SPEED_UP.createEffect());
        assertInstanceOf(RemoteDetonatorEffect.class, PowerUpType.REMOTE_DETONATOR.createEffect());
        assertInstanceOf(HeartEffect.class, PowerUpType.HEART.createEffect());
    }

    @Test
    void createEffect_returnsNewInstanceEachCall() {
        assertNotSame(PowerUpType.HEART.createEffect(), PowerUpType.HEART.createEffect());
    }
}
