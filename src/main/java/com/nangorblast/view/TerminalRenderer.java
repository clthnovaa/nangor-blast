package com.nangorblast.view;

import java.io.IOException;
import java.util.logging.Logger;

import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.screen.Screen;
import com.nangorblast.core.GameState;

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
        Sprite[][] overlay = snapshot.overlay();
        for (int y = 0; y < grid.length; y++) {
            for (int x = 0; x < grid[y].length; x++) {
                Sprite isi = grid[y][x];
                Sprite efek = overlay[y][x];
                if (efek != null) {
                    tg.setBackgroundColor(TextColor.ANSI.RED);
                    char simbol = isi == Sprite.FLOOR ? efek.symbol() : isi.symbol();
                    tg.setCharacter(x * 2, y, simbol);
                    tg.setBackgroundColor(TextColor.ANSI.DEFAULT);
                } else {
                    tg.setCharacter(x * 2, y, isi.symbol());
                }
            }
        }
    }

        /** Nyawa Draco, atau kabar portal terbuka kalau semua musuh sudah kalah. */
    private static String infoTujuan(GameSnapshot snapshot) {
        if (snapshot.musuh().isEmpty()) {
            return "   Portal X is open!";
        }
        for (GameSnapshot.Musuh m : snapshot.musuh()) {
            if (m.sprite().name().startsWith("BOSS")) {
                return "   Draco: " + m.nyawa() + "/" + m.nyawaMaks();
            }
        }
        return "   Draco: defeated";
    }

    private void drawHud(TextGraphics tg, GameSnapshot snapshot) {
        int y = snapshot.grid().length + 1;
        tg.putString(0, y, "Lives: " + snapshot.lives()
                + "   Score: " + snapshot.score()
                + "   Time: " + snapshot.remainingSeconds() + " s"
                + infoTujuan(snapshot));
        tg.putString(0, y + 1, "Bomb: " + snapshot.activeBombs() + "/" + snapshot.bombCapacity()
                + "   Range: " + snapshot.blastRange()
                + "   Type: " + snapshot.selectedBombType());
        if (snapshot.invulnerable()) {
            tg.putString(0, y + 2, "(invincible)");
        }
        if (!pesan.isEmpty()) {
            tg.putString(0, y + 3, pesan);
        }
        if (snapshot.state() == GameState.PAUSED) {
            tg.putString(0, y + 4, "== PAUSE ==");
            PauseOption[] pilihan = PauseOption.values();
            for (int i = 0; i < pilihan.length; i++) {
                tg.putString(2, y + 5 + i, (i + 1) + ". " + pilihan[i].getLabel());
            }
        }
    }
}
