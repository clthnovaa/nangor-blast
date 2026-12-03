package com.nangorblast.map;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.nangorblast.core.GameConfig;
import com.nangorblast.core.GameContext;
import com.nangorblast.core.GameState;
import com.nangorblast.entity.enemy.Enemy;
import com.nangorblast.entity.powerup.PowerUp;
import com.nangorblast.entity.powerup.PowerUpType;
import com.nangorblast.exception.InvalidMapException;
import com.nangorblast.util.Position;

class MapLoaderTest {

    private static Path writeMap(String... rows) throws IOException {
        Path file = Files.createTempFile("map", ".txt");
        file.toFile().deleteOnExit();
        Files.write(file, List.of(rows));
        return file;
    }

    private static MapLoader loader() { return new MapLoader(TestWorld.factory()); }

    @Test
    void loadsGreenGardenExactlyAsInSpec() throws Exception {
        GameContext ctx = loader().load(GameConfig.MAP_PATH);
        GameMap map = ctx.getMap();

        assertEquals(GameConfig.MAP_WIDTH, map.getWidth());
        assertEquals(GameConfig.MAP_HEIGHT, map.getHeight());
        assertEquals(new Position(12, 1), map.getExit());
        assertEquals(new Position(1, 1), ctx.getPlayer().getPosition());
        assertEquals(GameState.MENU, ctx.getState());

        // 5 normal enemy (urutan baca map) lalu Draco
        List<Enemy> enemies = ctx.getEnemies();
        assertEquals(6, enemies.size());
        List<Position> expected = List.of(new Position(9, 3), new Position(11, 5), new Position(2, 6),
                new Position(1, 8), new Position(12, 8), new Position(10, 7));
        for (int i = 0; i < expected.size(); i++) {
            assertEquals(expected.get(i), enemies.get(i).getPosition());
        }
        assertEquals(8, enemies.get(5).getMaxHealth(), "terakhir = boss");

        assertEquals(TileType.REINFORCED, map.getTile(new Position(4, 4)).orElseThrow().getType());
        assertEquals(TileType.REINFORCED, map.getTile(new Position(8, 4)).orElseThrow().getType());
        assertEquals(TileType.DESTRUCTIBLE, map.getTile(new Position(4, 1)).orElseThrow().getType());
        assertEquals(TileType.INDESTRUCTIBLE, map.getTile(new Position(0, 0)).orElseThrow().getType());
        assertTrue(map.isWalkable(new Position(1, 1)), "tile P berupa lantai");
        assertTrue(map.isWalkable(new Position(10, 7)), "tile B berupa lantai");
        assertFalse(map.isWalkable(new Position(4, 4)));
        assertTrue(map.isExit(new Position(12, 1)));
    }

    @Test
    void validatorIsCalledAndItsErrorPropagates() throws Exception {
        Path file = writeMap("#####", "#P.X#", "#####");
        AtomicInteger calls = new AtomicInteger();
        MapLoader ok = new MapLoader(TestWorld.factory(), rows -> calls.incrementAndGet());
        ok.load(file.toString());
        assertEquals(1, calls.get());

        MapLoader strict = new MapLoader(TestWorld.factory(), rows -> {
            throw new InvalidMapException("ukuran salah");
        });
        assertThrows(InvalidMapException.class, () -> strict.load(file.toString()));
    }

    @Test
    void rejectsBrokenFiles() throws Exception {
        assertThrows(InvalidMapException.class, () -> loader().load("tidak/ada/map.txt"));
        Path empty = writeMap();
        assertThrows(InvalidMapException.class, () -> loader().load(empty.toString()));
        Path ragged = writeMap("#####", "#P.X", "#####");
        assertThrows(InvalidMapException.class, () -> loader().load(ragged.toString()));
        Path unknown = writeMap("#####", "#P?X#", "#####");
        assertThrows(InvalidMapException.class, () -> loader().load(unknown.toString()));
    }

    @Test
    void requiresExactlyOnePlayerAndOneExit() throws Exception {
        Path noPlayer = writeMap("#####", "#..X#", "#####");
        Path twoPlayers = writeMap("#####", "#PPX#", "#####");
        Path noExit = writeMap("#####", "#P..#", "#####");
        Path twoExits = writeMap("#####", "#PXX#", "#####");
        for (Path p : List.of(noPlayer, twoPlayers, noExit, twoExits)) {
            assertThrows(InvalidMapException.class, () -> loader().load(p.toString()));
        }
    }

    @Test
    void loadsAllPowerUpSymbols() throws Exception {
        Path file = writeMap("######", "#P+fs#", "#rh.X#", "######");
        MapLoader loader = new MapLoader(TestWorld.factory().powerUpCreator(PowerUp::new));
        List<PowerUp> powerUps = loader.load(file.toString()).getPowerUps();

        assertEquals(5, powerUps.size());
        assertEquals(PowerUpType.BOMB_UP, powerUps.get(0).getType());
        assertEquals(PowerUpType.FIRE_UP, powerUps.get(1).getType());
        assertEquals(PowerUpType.SPEED_UP, powerUps.get(2).getType());
        assertEquals(PowerUpType.REMOTE_DETONATOR, powerUps.get(3).getType());
        assertEquals(PowerUpType.HEART, powerUps.get(4).getType());
        assertEquals(new Position(2, 1), powerUps.get(0).getPosition());
    }


    @Test
    void ignoresTrailingBlankLines() throws Exception {
        Path file = writeMap("#####", "#P.X#", "#####", "", "");
        assertEquals(3, loader().load(file.toString()).getMap().getHeight());
    }
}
