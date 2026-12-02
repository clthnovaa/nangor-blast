package com.nangorblast.view;

import java.io.IOException;

import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.screen.Screen;
import com.nangorblast.core.GameState;

public class GameOverView {
    private final Screen screen;

    public GameOverView(Screen screen) {
        this.screen = screen;
    }

    public void show(GameState result, int score) throws IOException {
        screen.clear();
        TextGraphics tg = screen.newTextGraphics();
        if (result == GameState.WIN) {
            tg.setForegroundColor(TextColor.ANSI.GREEN);
            tg.putString(2, 1, "=== KAMI MENANG! ===");
        } else {
            tg.setForegroundColor(TextColor.ANSI.RED);
            tg.putString(2, 1, "=== GAME OVER ===");
        }
        tg.setForegroundColor(TextColor.ANSI.DEFAULT);
        tg.putString(2, 3, "Skor akhir: " + score);
        tg.putString(2, 5, "Tekan tombol apa saja untuk kembali ke menu.");
        screen.refresh();
        while (screen.pollInput() != null) {
            // buang tombol sisa yang ditekan waktu masih main
        }
        screen.readInput();
    }
}