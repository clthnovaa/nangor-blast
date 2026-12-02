package com.nangorblast.entity.powerup;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nangorblast.core.GameContext;
import com.nangorblast.entity.player.Player;
import com.nangorblast.map.GameMap;
import com.nangorblast.map.Tile;
import com.nangorblast.util.Grid;
import com.nangorblast.util.Position;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class PowerUpTest {

    private static final Position POSITION = new Position(3, 1);

    private GameContext buatContext() {
        Grid<Tile> grid = new Grid<>(3, 3);
        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 3; x++) {
                grid.set(new Position(x, y), Tile.floor());
            }
        }
        return new GameContext(new GameMap(grid, new Position(2, 2)), new Player(new Position(1, 1)));
    }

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
            new PowerUp(type, POSITION).applyTo(player, buatContext());

            assertEquals(List.of(expected.get(type)), player.calls, "jenis: " + type);
        }
    }

    @Test
    void applyTo_deactivatesThePowerUp() {
        PowerUp powerUp = new PowerUp(PowerUpType.BOMB_UP, POSITION);

        powerUp.applyTo(new SpyPlayer(), buatContext());

        assertFalse(powerUp.isActive());
    }

    @Test
    void applyTo_secondTime_doesNotApplyAgain() {
        PowerUp powerUp = new PowerUp(PowerUpType.FIRE_UP, POSITION);
        SpyPlayer player = new SpyPlayer();

        powerUp.applyTo(player, buatContext());
        powerUp.applyTo(player, buatContext());

        assertEquals(List.of("increaseBlastRange"), player.calls);
    }

    @Test
    void nullArguments_throwNullPointerException() {
        assertThrows(NullPointerException.class, () -> new PowerUp(null, POSITION));
        PowerUp powerUp = new PowerUp(PowerUpType.HEART, POSITION);
        assertThrows(NullPointerException.class, () -> powerUp.applyTo(null, null));
    }
}
