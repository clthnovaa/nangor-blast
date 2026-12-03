package com.nangorblast.mapmaker;

import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.screen.Screen;
import com.nangorblast.map.MapValidator;
import com.nangorblast.util.Position;
import java.io.IOException;
import java.util.List;

/**
 * Tampilan Map Maker di terminal (Lanterna). Hanya menggambar; membaca tombol dan menentukan
 * apa yang terjadi adalah tugas {@link MapMakerController}. Gayanya mengikuti {@code TerminalRenderer}
 * dan {@code MenuView} (sel map digambar tiap 2 kolom).
 */
public class MapMakerView {

    private static final int GRID_X = 2;
    private static final int GRID_Y = 3;
    private static final int PANEL_X = GRID_X + MapEditor.WIDTH * 2 + 3;
    private static final int HELP_Y = GRID_Y + MapEditor.HEIGHT + 1;
    private static final int MAX_VISIBLE_ITEMS = 15;

    private final Screen screen;

    public MapMakerView(Screen screen) {
        this.screen = screen;
    }

    /** Menggambar editor: grid dengan kursor, jumlah simbol, bantuan tombol, dan pesan. */
    public void drawEditor(MapEditor editor, Position cursor, String mapName,
                           String message, boolean messageIsError) throws IOException {
        screen.clear();
        TextGraphics tg = screen.newTextGraphics();
        tg.putString(2, 0, "=== MAP MAKER ===");
        String label = (mapName == null ? "(belum disimpan)" : mapName) + (editor.isModified() ? " *" : "");
        tg.putString(2, 1, "Map: " + label);

        drawGrid(tg, editor, cursor);
        drawCounts(tg, editor, cursor);
        drawHelp(tg);
        if (!message.isEmpty()) {
            tg.setForegroundColor(messageIsError ? TextColor.ANSI.RED : TextColor.ANSI.GREEN);
            tg.putString(2, HELP_Y + 6, message);
            tg.setForegroundColor(TextColor.ANSI.DEFAULT);
        }
        screen.setCursorPosition(null);
        screen.refresh();
    }

    /** Menggambar kotak isian teks (mis. nama map). */
    public void drawPrompt(String title, String input, String hint, String error) throws IOException {
        screen.clear();
        TextGraphics tg = screen.newTextGraphics();
        tg.putString(2, 1, "=== " + title + " ===");
        tg.putString(2, 3, "Nama: " + input + "_");
        tg.putString(2, 5, hint);
        if (!error.isEmpty()) {
            tg.setForegroundColor(TextColor.ANSI.RED);
            tg.putString(2, 7, error);
            tg.setForegroundColor(TextColor.ANSI.DEFAULT);
        }
        screen.setCursorPosition(null);
        screen.refresh();
    }

    /** Menggambar pertanyaan ya/tidak. */
    public void drawConfirm(String question) throws IOException {
        screen.clear();
        TextGraphics tg = screen.newTextGraphics();
        tg.putString(2, 1, question);
        tg.putString(2, 3, "Tekan Y untuk ya, N untuk tidak.");
        screen.setCursorPosition(null);
        screen.refresh();
    }

    /** Menggambar daftar pilihan dengan penanda pada item terpilih. */
    public void drawList(String title, List<String> items, int selected, String hint) throws IOException {
        screen.clear();
        TextGraphics tg = screen.newTextGraphics();
        tg.putString(2, 1, "=== " + title + " ===");
        int first = Math.max(0, Math.min(selected - MAX_VISIBLE_ITEMS / 2, items.size() - MAX_VISIBLE_ITEMS));
        int last = Math.min(items.size(), first + MAX_VISIBLE_ITEMS);
        for (int i = first; i < last; i++) {
            tg.putString(2, 3 + (i - first), (i == selected ? "> " : "  ") + items.get(i));
        }
        tg.putString(2, 4 + (last - first), hint);
        screen.setCursorPosition(null);
        screen.refresh();
    }

    /** Menggambar pemberitahuan yang ditutup dengan tombol apa saja. */
    public void drawNotice(String text) throws IOException {
        screen.clear();
        TextGraphics tg = screen.newTextGraphics();
        tg.setForegroundColor(TextColor.ANSI.RED);
        tg.putString(2, 1, text);
        tg.setForegroundColor(TextColor.ANSI.DEFAULT);
        tg.putString(2, 3, "Tekan tombol apa saja untuk kembali.");
        screen.setCursorPosition(null);
        screen.refresh();
    }

    private void drawGrid(TextGraphics tg, MapEditor editor, Position cursor) {
        for (int y = 0; y < MapEditor.HEIGHT; y++) {
            for (int x = 0; x < MapEditor.WIDTH; x++) {
                Position position = new Position(x, y);
                char symbol = editor.get(position);
                if (position.equals(cursor)) {
                    tg.setBackgroundColor(TextColor.ANSI.WHITE);
                    tg.setForegroundColor(TextColor.ANSI.BLACK);
                } else {
                    tg.setForegroundColor(colorOf(symbol));
                }
                tg.setCharacter(GRID_X + x * 2, GRID_Y + y, symbol);
                tg.setBackgroundColor(TextColor.ANSI.DEFAULT);
                tg.setForegroundColor(TextColor.ANSI.DEFAULT);
            }
        }
    }

    private void drawCounts(TextGraphics tg, MapEditor editor, Position cursor) {
        tg.putString(PANEL_X, GRID_Y, "Kursor: kolom " + (cursor.x() + 1) + ", baris " + (cursor.y() + 1));
        drawCount(tg, 2, "P player", editor.count('P'), 1, true);
        drawCount(tg, 3, "E musuh ", editor.count('E'), MapValidator.NORMAL_ENEMY_COUNT, true);
        drawCount(tg, 4, "B boss  ", editor.count('B'), 1, true);
        drawCount(tg, 5, "X exit  ", editor.count('X'), 1, true);
        drawCount(tg, 6, "r remote", editor.count('r'), 1, false);
    }

    private void drawCount(TextGraphics tg, int row, String label, int found, int required, boolean exact) {
        boolean ok = exact ? found == required : found >= required;
        tg.setForegroundColor(ok ? TextColor.ANSI.GREEN : TextColor.ANSI.YELLOW);
        tg.putString(PANEL_X, GRID_Y + row, label + ": " + found + (exact ? "/" : " (min ") + required
                + (exact ? "" : ")"));
        tg.setForegroundColor(TextColor.ANSI.DEFAULT);
    }

    private void drawHelp(TextGraphics tg) {
        String[] lines = {
            "Panah: gerak kursor     Spasi / Backspace: hapus",
            "Ketik simbol untuk menempatkan:",
            "  # tembok  . lantai  D semak  R peti  P player  E musuh  B boss  X exit",
            "  + Bomb Up  f Fire Up  s Speed Up  r Remote  h Heart",
            "V cek valid   W simpan   O buka   N baru   Q keluar"
        };
        for (int i = 0; i < lines.length; i++) {
            tg.putString(2, HELP_Y + i, lines[i]);
        }
    }

    private static TextColor colorOf(char symbol) {
        return switch (symbol) {
            case '#' -> TextColor.ANSI.WHITE;
            case 'D' -> TextColor.ANSI.YELLOW;
            case 'R' -> TextColor.ANSI.MAGENTA;
            case 'P' -> TextColor.ANSI.GREEN;
            case 'E', 'B' -> TextColor.ANSI.RED;
            case 'X' -> TextColor.ANSI.CYAN;
            case '+', 'f', 's', 'r', 'h' -> TextColor.ANSI.BLUE;
            default -> TextColor.ANSI.DEFAULT;
        };
    }
}
