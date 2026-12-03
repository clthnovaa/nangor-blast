package com.nangorblast.mapmaker;

import com.nangorblast.core.GameConfig;
import com.nangorblast.exception.InvalidMapException;
import com.nangorblast.map.MapValidator;
import com.nangorblast.util.Position;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Model Map Maker: grid karakter berukuran {@code GameConfig.MAP_WIDTH} x {@code MAP_HEIGHT}
 * yang diedit pemain. Class ini tidak tahu apa pun tentang tampilan atau file.
 *
 * <p>Simbol yang boleh ditempatkan sama dengan simbol layout map ({@link MapValidator#isValidSymbol}).
 * Simbol yang hanya boleh ada satu (P, B, X) berpindah: menempatkannya lagi menghapus yang lama.
 * Aturan lain (mis. jumlah musuh) dicek {@link MapValidator} saat memvalidasi atau menyimpan.
 */
public class MapEditor {

    public static final int WIDTH = GameConfig.MAP_WIDTH;
    public static final int HEIGHT = GameConfig.MAP_HEIGHT;

    private static final char FLOOR = '.';
    private static final char WALL = '#';
    private static final Set<Character> UNIQUE_SYMBOLS = Set.of('P', 'B', 'X');

    private final char[][] grid = new char[HEIGHT][WIDTH];
    private boolean modified;

    private MapEditor() {
    }

    /** @return map kosong: tembok di tepi, lantai di dalam, belum ada spawn */
    public static MapEditor blank() {
        MapEditor editor = new MapEditor();
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                boolean border = x == 0 || y == 0 || x == WIDTH - 1 || y == HEIGHT - 1;
                editor.grid[y][x] = border ? WALL : FLOOR;
            }
        }
        return editor;
    }

    /**
     * Membuat editor dari layout yang sudah ada (mis. hasil membaca file). Hanya bentuknya yang
     * diperiksa (ukuran dan simbol), sehingga map yang belum lengkap tetap bisa dibuka dan dilanjutkan.
     *
     * @param lines satu String per baris layout
     * @throws InvalidMapException jika ukuran atau simbol tidak sesuai
     */
    public static MapEditor fromLayout(List<String> lines) throws InvalidMapException {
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
        new MapValidator().checkFormat(layout);

        MapEditor editor = new MapEditor();
        for (int y = 0; y < HEIGHT; y++) {
            editor.grid[y] = layout[y].clone();
        }
        return editor;
    }

    /** @return true jika posisi berada di dalam grid */
    public boolean inBounds(Position position) {
        return position.x() >= 0 && position.x() < WIDTH && position.y() >= 0 && position.y() < HEIGHT;
    }

    /** @return simbol pada posisi tersebut */
    public char get(Position position) {
        requireInBounds(position);
        return grid[position.y()][position.x()];
    }

    /**
     * Menempatkan {@code symbol} pada {@code position}. Jika simbol itu hanya boleh satu (P, B, X)
     * dan sudah ada di tempat lain, yang lama diganti lantai.
     *
     * @throws IllegalArgumentException jika posisi di luar grid atau simbol tidak dikenal
     */
    public void place(Position position, char symbol) {
        requireInBounds(position);
        if (!MapValidator.isValidSymbol(symbol)) {
            throw new IllegalArgumentException("Simbol tidak dikenal: '" + symbol + "'");
        }
        if (grid[position.y()][position.x()] == symbol) {
            return;
        }
        if (UNIQUE_SYMBOLS.contains(symbol)) {
            clearAll(symbol);
        }
        grid[position.y()][position.x()] = symbol;
        modified = true;
    }

    /** Mengosongkan petak menjadi lantai. */
    public void erase(Position position) {
        place(position, FLOOR);
    }

    /** @return jumlah petak yang berisi {@code symbol} */
    public int count(char symbol) {
        int total = 0;
        for (char[] row : grid) {
            for (char cell : row) {
                if (cell == symbol) {
                    total++;
                }
            }
        }
        return total;
    }

    /** @return salinan layout, satu String per baris (siap disimpan atau divalidasi) */
    public List<String> toLayout() {
        List<String> lines = new ArrayList<>(HEIGHT);
        for (char[] row : grid) {
            lines.add(new String(row));
        }
        return lines;
    }

    /** @return true jika ada perubahan sejak dibuat, dibuka, atau terakhir disimpan */
    public boolean isModified() {
        return modified;
    }

    /** Menandai bahwa isi saat ini sudah tersimpan. */
    public void markSaved() {
        modified = false;
    }

    private void clearAll(char symbol) {
        for (char[] row : grid) {
            for (int x = 0; x < row.length; x++) {
                if (row[x] == symbol) {
                    row[x] = FLOOR;
                }
            }
        }
    }

    private void requireInBounds(Position position) {
        Objects.requireNonNull(position, "position");
        if (!inBounds(position)) {
            throw new IllegalArgumentException("Posisi di luar map: " + position);
        }
    }
}
