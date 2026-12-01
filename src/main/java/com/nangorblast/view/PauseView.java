package com.nangorblast.view;

import java.io.IOException;

import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;
import com.nangorblast.exception.InvalidMenuInputException;

public class PauseView {
    private final Screen screen;

    public PauseView(Screen screen) {
        this.screen = screen;
    }

    public PauseOption show() throws IOException {
        String pesanError = "";
        while (true) { 
            gambar(pesanError);
            KeyStroke key = screen.readInput();
            if (key.getKeyType() == KeyType.EOF) {
                return PauseOption.MAIN_MENU;
            }
            try {
                if (key.getKeyType() != KeyType.Character) {
                    throw new InvalidMenuInputException("Gunakan tombol angka.");
                }
                return pilih(key.getCharacter());
            } catch (InvalidMenuInputException e) {
                pesanError = e.getMessage();
            }
        }
    }

    public static PauseOption pilih(char input) throws InvalidMenuInputException {
        PauseOption[] semua = PauseOption.values();
        int nomor = input - '0';
        if (nomor < 1 || nomor > semua.length) {
            throw new InvalidMenuInputException("Input '" + "' tidak valid. Pilih angka 1-" + semua.length + ".");
        }
        return semua[nomor - 1];
    }

    private void gambar(String pesanError) throws IOException {
        screen.clear();
        TextGraphics tg = screen.newTextGraphics();
        tg.putString(2, 1, "=== PAUSE ===");
        PauseOption[] semua = PauseOption.values();
        for (int i = 0; i < semua.length; i++) {
            tg.putString(4, 3 + i, (i + 1) + ". " + semua[i].getLabel());
        }
        tg.putString(2, 4 + semua.length, "Pilih (1-" + semua.length + "):");
        if (!pesanError.isEmpty()) {
            tg.setForegroundColor(TextColor.ANSI.RED);
            tg.putString(2, 6 + semua.length, pesanError);
            tg.setForegroundColor(TextColor.ANSI.DEFAULT);
        }
        screen.refresh();
    }
}