package com.nangorblast.map;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.nangorblast.core.GameConfig;
import com.nangorblast.exception.InvalidMapException;
import com.nangorblast.util.Grid;
import com.nangorblast.util.PathFinder;
import com.nangorblast.util.Position;

/**
 * Memvalidasi layout map sebelum dimainkan atau disimpan (F00.3).
 *
 * <p>Layout berupa grid karakter dengan simbol legenda F07.2. Pemeriksaan dilakukan
 * berurutan dan berhenti pada kesalahan pertama:
 * <ol>
 *   <li>ukuran sesuai {@code GameConfig.MAP_WIDTH} x {@code MAP_HEIGHT};</li>
 *   <li>semua simbol dikenal;</li>
 *   <li>jumlah spawn: 1 P, 5 E, 1 B, 1 X, dan minimal satu Remote Detonator ({@code r});</li>
 *   <li>pemain dapat mencapai boss, pintu keluar, dan minimal satu {@code r}
 *       (block {@code D} dan {@code R} dianggap bisa dihancurkan).</li>
 * </ol>
 *
 * <p>Nomor baris dan kolom pada pesan kesalahan dimulai dari 1 agar mudah dibaca pemain
 * (dipakai juga oleh Map Maker).
 */
public class MapValidator {

    private static final char INDESTRUCTIBLE = '#';
    private static final char PLAYER_SPAWN = 'P';
    private static final char ENEMY_SPAWN = 'E';
    private static final char BOSS_SPAWN = 'B';
    private static final char EXIT = 'X';
    private static final char REMOTE_DETONATOR = 'r';

    // Semua simbol sah: tile (# D R .), spawn (P E B X), dan power-up (+ f s r h) pada legenda F07.2. */
    private static final Set<Character> VALID_SYMBOLS =
            Set.of('#', 'D', 'R', '.', 'P', 'E', 'B', 'X', '+', 'f', 's', 'r', 'h');

    /**
     * Versi praktis untuk layout yang dibaca per baris dari file.
     *
     * @param lines satu String per baris layout
     * @throws InvalidMapException jika layout tidak memenuhi aturan
     */
    public void validate(List<String> lines) throws InvalidMapException {
        if (lines == null) {
            throw new InvalidMapException("Layout map tidak boleh kosong.");
        }
        char[][] layout = new char[lines.size()][];
        for (int y = 0; y < lines.size(); y++) {
            String line = lines.get(y);
            if (line == null) {
                throw new InvalidMapException("Baris " + (y + 1) + " pada layout map kosong.");
            }
            layout[y] = line.toCharArray();
        }
        validate(layout);
    }

    /**
     * @param layout layout map; {@code layout[y][x]} adalah simbol pada kolom x, baris y
     * @throws InvalidMapException jika layout tidak memenuhi aturan
     */

    public void validate(char[][] layout) throws InvalidMapException {
        checkDimensions(layout);
        checkSymbols(layout);
        checkSpawnCounts(layout);
        checkSolvable(layout); // harus setelah checkSpawnCounts: mengandalkan P, B, X tepat satu
    }

    /** @return true jika {@code symbol} boleh dipakai di layout map */
    public static boolean isValidSymbol(char symbol) {
        return VALID_SYMBOLS.contains(symbol);
    }

    /** Cek bentuk saja (ukuran dan simbol), tanpa aturan jumlah spawn dan jalur. Dipakai Map Maker. */
    public void checkFormat(char[][] layout) throws InvalidMapException {
        checkDimensions(layout);
        checkSymbols(layout);
    }

    private void checkDimensions(char[][] layout) throws InvalidMapException {
        if (layout == null || layout.length == 0) {
            throw new InvalidMapException("Layout map tidak boleh kosong.");
        }
        if (layout.length != GameConfig.MAP_HEIGHT) {
            throw new InvalidMapException(String.format(
                    "Tinggi map harus %d baris, tetapi ditemukan %d baris.",
                    GameConfig.MAP_HEIGHT, layout.length));
        }
        for (int y = 0; y < layout.length; y++) {
            if (layout[y] == null || layout[y].length != GameConfig.MAP_WIDTH) {
                int found = layout[y] == null ? 0 : layout[y].length;
                throw new InvalidMapException(String.format(
                        "Baris %d harus memiliki %d kolom, tetapi ditemukan %d kolom.",
                        y + 1, GameConfig.MAP_WIDTH, found));
            }
        }
    }

    private void checkSymbols(char[][] layout) throws InvalidMapException {
        for (int y = 0; y < layout.length; y++) {
            for (int x = 0; x < layout[y].length; x++) {
                if (!VALID_SYMBOLS.contains(layout[y][x])) {
                    throw new InvalidMapException(String.format(
                            "Simbol '%c' tidak dikenal pada baris %d, kolom %d.",
                            layout[y][x], y + 1, x + 1));
                }
            }
        }
    }

    private void checkSpawnCounts(char[][] layout) throws InvalidMapException {
        requireExactly(layout, PLAYER_SPAWN, 1, "pemain (P)");
        requireExactly(layout, ENEMY_SPAWN, GameConfig.NORMAL_ENEMY_COUNT, "Normal Enemy (E)");
        requireExactly(layout, BOSS_SPAWN, 1, "boss (B)");
        requireExactly(layout, EXIT, 1, "pintu keluar (X)");
        if (findSymbol(layout, REMOTE_DETONATOR).isEmpty()) {
            throw new InvalidMapException("Map harus memiliki minimal satu Remote Detonator (r).");
        }
    }

    private void requireExactly(char[][] layout, char symbol, int expected, String name)
            throws InvalidMapException {
        int found = findSymbol(layout, symbol).size();
        if (found != expected) {
            throw new InvalidMapException(String.format(
                    "Map harus memiliki tepat %d %s, tetapi ditemukan %d.", expected, name, found));
        }
    }

    private void checkSolvable(char[][] layout) throws InvalidMapException {
        Grid<Character> grid = new Grid<>(GameConfig.MAP_WIDTH, GameConfig.MAP_HEIGHT);
        for (int y = 0; y < layout.length; y++) {
            for (int x = 0; x < layout[y].length; x++) {
                grid.set(new Position(x, y), layout[y][x]);
            }
        }
        // Semua sel selain tembok permanen dianggap bisa dilalui; D dan R bisa dihancurkan pemain.
        PathFinder<Character> finder = new PathFinder<>(grid, symbol -> symbol != INDESTRUCTIBLE);

        Position player = findSymbol(layout, PLAYER_SPAWN).get(0);
        Position boss = findSymbol(layout, BOSS_SPAWN).get(0);
        Position exit = findSymbol(layout, EXIT).get(0);

        if (!finder.isReachable(player, boss)) {
            throw new InvalidMapException("Boss (B) tidak dapat dicapai dari posisi pemain (P).");
        }
        if (!finder.isReachable(player, exit)) {
            throw new InvalidMapException("Pintu keluar (X) tidak dapat dicapai dari posisi pemain (P).");
        }
        boolean remoteReachable = findSymbol(layout, REMOTE_DETONATOR).stream()
                .anyMatch(remote -> finder.isReachable(player, remote));
        if (!remoteReachable) {
            throw new InvalidMapException(
                    "Tidak ada Remote Detonator (r) yang dapat dicapai dari posisi pemain (P).");
        }
    }

    /** @return semua posisi {@code symbol} pada layout, berurutan dari baris atas ke bawah */
    
    private List<Position> findSymbol(char[][] layout, char symbol) {
        List<Position> positions = new ArrayList<>();
        for (int y = 0; y < layout.length; y++) {
            for (int x = 0; x < layout[y].length; x++) {
                if (layout[y][x] == symbol) {
                    positions.add(new Position(x, y));
                }
            }
        }
        return positions;
    }
}
