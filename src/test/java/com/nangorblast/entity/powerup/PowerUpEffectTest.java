package com.nangorblast.entity.powerup;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

/** Tiap efek hanya boleh memanggil tepat satu method Player yang sesuai. */
class PowerUpEffectTest {

    private static List<String> callsOf(PowerUpEffect effect) {
        SpyPlayer player = new SpyPlayer();
        effect.apply(player);
        return player.calls;
    }

    @Test
    void bombUp_increasesBombCapacityOnly() {
        assertEquals(List.of("increaseBombCapacity"), callsOf(new BombUpEffect()));
    }

    @Test
    void fireUp_increasesBlastRangeOnly() {
        assertEquals(List.of("increaseBlastRange"), callsOf(new FireUpEffect()));
    }

    @Test
    void speedUp_increasesSpeedOnly() {
        assertEquals(List.of("increaseSpeed"), callsOf(new SpeedUpEffect()));
    }

    @Test
    void remoteDetonator_unlocksRemoteOnly() {
        assertEquals(List.of("unlockRemote"), callsOf(new RemoteDetonatorEffect()));
    }

    @Test
    void heart_addsLifeOnly() {
        assertEquals(List.of("addLife"), callsOf(new HeartEffect()));
    }
}
