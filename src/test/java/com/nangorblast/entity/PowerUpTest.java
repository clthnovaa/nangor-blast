package com.nangorblast.entity.powerup;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nangorblast.util.Position;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class PowerUpTest {

    private static final Position POSITION = new Position(3, 1);

    @Test
    void newPowerUp_isActiveAndKeepsTypeAndPosition() {
        PowerUp powerUp = new PowerUp(PowerUpType.HEART, POSITION);

        assertTrue(powerUp.isActive());
        assertEquals(PowerUpType.HEART, powerUp.getType());
        assertEquals(POSITION, powerUp.getPosition());
    }

    @Test
    void applyTo_callsThePlayerMethodMatchingEachType() {
        Map<PowerUpType, String> expected = Map.of(
                PowerUpType.BOMB_UP, "increaseBombCapacity",
                PowerUpType.FIRE_UP, "increaseBlastRange",
                PowerUpType.SPEED_UP, "increaseSpeed",
                PowerUpType.REMOTE_DETONATOR, "unlockRemote",
                PowerUpType.HEART, "addLife");

        for (PowerUpType type : PowerUpType.values()) {
            SpyPlayer player = new SpyPlayer();
            new PowerUp(type, POSITION).applyTo(player, null);

            assertEquals(List.of(expected.get(type)), player.calls, "jenis: " + type);
        }
    }

    @Test
    void applyTo_deactivatesThePowerUp() {
        PowerUp powerUp = new PowerUp(PowerUpType.BOMB_UP, POSITION);

        powerUp.applyTo(new SpyPlayer(), null);

        assertFalse(powerUp.isActive());
    }

    @Test
    void applyTo_secondTime_doesNotApplyAgain() {
        PowerUp powerUp = new PowerUp(PowerUpType.FIRE_UP, POSITION);
        SpyPlayer player = new SpyPlayer();

        powerUp.applyTo(player, null);
        powerUp.applyTo(player, null);

        assertEquals(List.of("increaseBlastRange"), player.calls);
    }

    @Test
    void nullArguments_throwNullPointerException() {
        assertThrows(NullPointerException.class, () -> new PowerUp(null, POSITION));
        PowerUp powerUp = new PowerUp(PowerUpType.HEART, POSITION);
        assertThrows(NullPointerException.class, () -> powerUp.applyTo(null, null));
    }
}
