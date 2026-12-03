package com.nangorblast.view;

import java.io.IOException;

import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;
import com.nangorblast.exception.InvalidMenuInputException;

public class MenuView {
    static final String[] CARA_MAIN = {
        "=== HOW TO PLAY ===",
        "",
        "Goal: defeat all enemies and the boss Draco,",
        "then reach the exit (X) before time runs out.",
        "",
        "Controls:",
        "  W / A / S / D : move up / left / down / right",
        "  B             : place a bomb",
        "  E             : switch bomb type (Normal / Pumped / Remote)",
        "  Q             : detonate Remote Bomb",
        "  P             : pause, then 1 / 2 / 3 to choose",
        "  walk to bomb  : kick the bomb (Bomb Kick)",
        "",
        "Symbols:",
        "  P player   E enemy   B boss   X exit",
        "  # rock (indestructible)   D bush   R chest (Pumped Bomb only)",
        "  o Normal Bomb   O Pumped Bomb   @ Remote Bomb",
        "  * explosion   ! Draco attack area",
        "  + Bomb Up   f Fire Up   s Speed Up   r Remote   h Heart",
        "",
        "Press any key to return to the menu."
    };

    private final Screen screen;

    public MenuView(Screen screen) {
        this.screen = screen;
    }

    public MenuOption show() throws IOException {
        String pesanError = "";
        while (true) { 
            gambarMenu(pesanError);
            KeyStroke key = screen.readInput();
            if (key.getKeyType() == KeyType.EOF) {
                return MenuOption.EXIT;
            }
            try {
                if (key.getKeyType() != KeyType.Character) {
                    throw new InvalidMenuInputException("Use the number keys.");
                }
                return pilih(key.getCharacter());
            } catch (InvalidMenuInputException e) {
                pesanError = e.getMessage();
            }
        }
    }

    public static MenuOption pilih(char input) throws InvalidMenuInputException {
        MenuOption[] semua = MenuOption.values();
        int nomor = input - '0';
        if (nomor < 1 || nomor > semua.length) {
            throw new InvalidMenuInputException("Input '" + input + "' is invalid. Choose a number 1-" + semua.length + ".");
        }
        return semua[nomor - 1];
    }

    public void showHowToPlay() throws IOException {
        screen.clear();
        TextGraphics tg = screen.newTextGraphics();
        for (int i = 0; i < CARA_MAIN.length; i++) {
            tg.putString(2, 1 + i, CARA_MAIN[i]);
        }
        screen.refresh();
        screen.readInput();
    }

    private void gambarMenu(String pesanError) throws IOException {
        screen.clear();
        TextGraphics tg = screen.newTextGraphics();
        tg.putString(2, 1, "=== NANGOR BLAST ===");
        MenuOption[] semua = MenuOption.values();
        for (int i = 0; i < semua.length; i++) {
            tg.putString(4, 3 + i, (i + 1) + ". " + semua[i].getLabel());
        }
        tg.putString(2, 4 + semua.length, "Choose a menu (1-" + semua.length + "):");
        if (!pesanError.isEmpty()) {
            tg.setForegroundColor(TextColor.ANSI.RED);
            tg.putString(2, 6 + semua.length, pesanError); 
            tg.setForegroundColor(TextColor.ANSI.DEFAULT);
        }
        screen.refresh();
    }
}
