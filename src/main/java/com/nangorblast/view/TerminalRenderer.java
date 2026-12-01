package com.nangorblast.view;

import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.screen.Screen;
import java.io.IOException;
import java.util.logging.Logger;

public class TerminalRenderer implements  Renderer {
    private static final Logger log = Logger.getLogger(TerminalRenderer.class.getName());

    private final Screen screen;
    private String pesan = "";

    public TerminalRenderer(Screen screen) {
        this.screen = screen;
    }

    @Override 
    public void render(GameSnapshot snapshot) {
        try {
            screen.clear();
            TextGraphics tg = screen.newTextGraphics();
            drawMap(tg, snapshot);
            drawHud(tg, snapshot);
            screen.refresh();
        } catch (IOException e) {
            log.warning("Gagal menggambar layar; " + e.getMessage());
        }
    }

    @Override 
    public void showMessage(String msg) {
        pesan = msg;
    }

    private void drawMap(TextGraphics tg, GameSnapshot snapshot) {
        Sprite[][] grid = snapshot.grid();
        for (int y = 0; y < grid.length; y++) {
            for (int x = 0; x < grid[y].length; x++) {
                tg.setCharacter(x * 2, y, grid[y][x].symbol());
            }
        }
    }

    private void drawHud(TextGraphics tg, GameSnapshot snapshot) {
        int y = snapshot.grid().length + 1;
        tg.putString(0, y, "Nyawa: " + snapshot.lives()
                + "   Skor: " + snapshot.score()
                + "   Waktu: " + snapshot.remainingSeconds() + " dtk");
        tg.putString(0, y + 1, "Bomb: " + snapshot.activeBombs() + "/" + snapshot.bombCapacity()
                + "   Range: " + snapshot.blastRange());
        if (snapshot.invulnerable()) {
            tg.putString(0, y + 2, "(kebal)");
        }
        if (!pesan.isEmpty()) {
            tg.putString(0, y + 4, pesan);
        }
    }
}
