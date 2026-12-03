package com.nangorblast.map;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Logger;

import com.nangorblast.core.GameContext;
import com.nangorblast.entity.enemy.Enemy;
import com.nangorblast.entity.player.Player;
import com.nangorblast.entity.powerup.PowerUp;
import com.nangorblast.entity.powerup.PowerUpType;
import com.nangorblast.exception.InvalidMapException;
import com.nangorblast.util.Grid;
import com.nangorblast.util.Position;

/**
 * Membaca file map teks (legenda F07.2) lalu membangun {@link GameContext} awal: {@link GameMap},
 * Player, Normal Enemy, dan boss, memakai {@link EntityFactory}.
 *
 * <p>Legenda: {@code #} indestructible, {@code D} destructible, {@code R} reinforced,
 * {@code .} lantai, {@code P} player, {@code E} normal enemy, {@code B} boss, {@code X} exit,
 * {@code + f s r h} power-up (Bomb Up, Fire Up, Speed Up, Remote Detonator, Heart).
 * Koordinat 0-indexed: x = kolom, y = baris.
 *
 * <p>Validasi aturan permainan (ukuran 14x10, jumlah P/E/B/X, spawn, jalur BFS; F00.3) milik
 * {@code MapValidator} (A5) dan dipanggil lewat {@link LayoutValidator}. Loader hanya menjaga hal
 * struktural yang diperlukan agar world bisa dibangun (file terbaca, persegi panjang, simbol dikenal,
 * tepat satu P dan satu X).
 */
public class MapLoader {

    /** Pemeriksa layout mentah (baris teks). Implementasi: {@code MapValidator} milik A5. */
    @FunctionalInterface
    public interface LayoutValidator {
        /** @throws InvalidMapException kalau layout melanggar aturan map */
        void validate(List<String> rows) throws InvalidMapException;
    }

    private static final Logger log = Logger.getLogger(MapLoader.class.getName());

    private final EntityFactory factory;
    private final LayoutValidator validator;

    /** Loader tanpa validator aturan permainan (sementara sebelum MapValidator A5 dipasang). */
    public MapLoader(EntityFactory factory) {
        this(factory, rows -> { });
        log.warning("MapValidator belum dipasang: validasi aturan map (F00.3) dilewati.");
    }

    public MapLoader(EntityFactory factory, LayoutValidator validator) {
        this.factory = java.util.Objects.requireNonNull(factory, "factory");
        this.validator = java.util.Objects.requireNonNull(validator, "validator");
    }

    /**
     * Muat map dari {@code path} dan bangun world awal.
     *
     * @throws InvalidMapException kalau file tidak terbaca atau map tidak valid
     */
    public GameContext load(String path) throws InvalidMapException {
        List<String> rows = readRows(path);
        validator.validate(rows);
        GameContext ctx = build(rows);
        log.info("Map dimuat dari " + path + " (" + rows.get(0).length() + "x" + rows.size() + ")");
        return ctx;
    }

    private static List<String> readRows(String path) throws InvalidMapException {
        List<String> raw;
        try {
            raw = Files.readAllLines(Path.of(path), StandardCharsets.UTF_8);
        } catch (IOException | InvalidPathException e) {
            throw new InvalidMapException("Tidak bisa membaca file map: " + path, e);
        }
        List<String> rows = new ArrayList<>();
        for (String line : raw) {
            rows.add(line.stripTrailing());
        }
        while (!rows.isEmpty() && rows.get(rows.size() - 1).isEmpty()) {
            rows.remove(rows.size() - 1);
        }
        if (rows.isEmpty()) {
            throw new InvalidMapException("File map kosong: " + path);
        }
        return rows;
    }

    private GameContext build(List<String> rows) throws InvalidMapException {
        int height = rows.size();
        int width = rows.get(0).length();
        Grid<Tile> grid = new Grid<>(width, height);
        Position playerPos = null;
        Position exitPos = null;
        List<Position> enemyPositions = new ArrayList<>();
        List<Position> bossPositions = new ArrayList<>();
        Map<Position, PowerUpType> powerUpPositions = new LinkedHashMap<>();

        for (int y = 0; y < height; y++) {
            String row = rows.get(y);
            if (row.length() != width) {
                throw new InvalidMapException("Baris " + y + " panjangnya " + row.length()
                        + ", seharusnya " + width + " (map harus persegi panjang)");
            }
            for (int x = 0; x < width; x++) {
                char c = row.charAt(x);
                Position p = new Position(x, y);
                switch (c) {
                    case 'P' -> {
                        if (playerPos != null) {
                            throw new InvalidMapException("Ada lebih dari satu 'P' (kedua di " + p + ")");
                        }
                        playerPos = p;
                        grid.set(p, Tile.floor());
                    }
                    case 'E' -> {
                        enemyPositions.add(p);
                        grid.set(p, Tile.floor());
                    }
                    case 'B' -> {
                        bossPositions.add(p);
                        grid.set(p, Tile.floor());
                    }
                    case '+', 'f', 's', 'r', 'h' -> {
                        powerUpPositions.put(p, PowerUpType.fromSymbol(c).orElseThrow());
                        grid.set(p, Tile.floor());
                    }
                    default -> {
                        Optional<TileType> type = TileType.fromSymbol(c);
                        if (type.isEmpty()) {
                            throw new InvalidMapException(
                                    String.format("Simbol tidak dikenal '%c' di (x=%d, y=%d)", c, x, y));
                        }
                        if (type.get() == TileType.EXIT) {
                            if (exitPos != null) {
                                throw new InvalidMapException("Ada lebih dari satu 'X' (kedua di " + p + ")");
                            }
                            exitPos = p;
                        }
                        grid.set(p, makeTile(type.get(), p));
                    }
                }
            }
        }
        if (playerPos == null) {
            throw new InvalidMapException("Map tidak punya 'P' (posisi awal player)");
        }
        if (exitPos == null) {
            throw new InvalidMapException("Map tidak punya 'X' (pintu keluar)");
        }

        Player player = factory.createPlayer(playerPos);
        GameContext ctx = new GameContext(new GameMap(grid, exitPos), player);
        int index = 0;
        for (Position pos : enemyPositions) {
            Enemy enemy = factory.createNormalEnemy(index++, pos);
            ctx.getEnemies().add(enemy);
        }
        for (Position pos : bossPositions) {
            ctx.getEnemies().add(factory.createBoss(pos));
        }
        for (Map.Entry<Position, PowerUpType> entry : powerUpPositions.entrySet()) {
            PowerUp powerUp = factory.createPowerUp(entry.getValue(), entry.getKey());
            if (powerUp != null) {
                ctx.getPowerUps().add(powerUp);
            } else {
                log.warning("Creator PowerUp belum didaftarkan (menunggu modul A5).");
            }
        }
        return ctx;
    }

    private Tile makeTile(TileType type, Position p) {
        return switch (type) {
            case FLOOR -> Tile.floor();
            case EXIT -> Tile.exit();
            case INDESTRUCTIBLE, DESTRUCTIBLE, REINFORCED -> new Tile(type, factory.createBlock(type, p));
        };
    }
}