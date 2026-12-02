package com.nangorblast.view;

import java.io.IOException;

import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;
import com.nangorblast.exception.InvalidMenuInputException;

public class MenuView {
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
                    throw new InvalidMenuInputException("Gunakan tombol angka.");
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
            throw new InvalidMenuInputException("Input '" + input + "' tidak valid. Pilih angka 1-" + semua.length + ".");
        }
        return semua[nomor - 1];
    }

    public void showHowToPlay() throws IOException {
        screen.clear();
        TextGraphics tg = screen.newTextGraphics();
        String[] baris = {
            "=== HOW TO PLAY +++", 
            "", 
            "Tujuan: kalahkan semua musuh dan boss Draco,",
            "lalu capai pintu keluar (X) sebelum waktu habis.", 
            "", 
            "Kontrol;", 
            "  W / A/ S / D : gerak atas / kiri /bawah / kanan",
            "  B            : pasang bomb",
            "  E            : ganti Normal / Pumped Bomb",
            "  Q            : ledakkan remote Bomb",
            "  P            : pause",
            "",
            "Simbol:",
            "  P player   E musuh   B boss   X exit",
            "  # batu (tidak hancur)   D semak   R peti (hanya Pumped Bomb)",
            "  o Normal Bomb O Pumped Bomb @ Remote Bomb",
            "  * ledakan   ! area serangan Draco",
            "  + Bomb Up   f Fire Up   s Speed Up   r Remote   h Heart",
            "",
            "Tekan tombol apa saja untuk kembali ke menu."
        };
        for (int i = 0; i < baris.length; i++) {
            tg.putString(2, 1 + i, baris[i]);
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
        tg.putString(2, 4 + semua.length, "Pilih menu (1-" + semua.length + "):");
        if (!pesanError.isEmpty()) {
            tg.setForegroundColor(TextColor.ANSI.RED);
            tg.putString(2, 6 + semua.length, pesanError); 
            tg.setForegroundColor(TextColor.ANSI.DEFAULT);               tg.setForegroundColor(TextColor.ANSI.DEFAULT);
        }
        screen.refresh();
    }
}
