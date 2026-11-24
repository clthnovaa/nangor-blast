package com.nangorblast;

import java.io.IOException;

import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;

public class Main {
    public static void main(String[] args) throws IOException {
        Screen screen = new DefaultTerminalFactory().createScreen();
        screen.startScreen();
        TextGraphics tg = screen.newTextGraphics();
        
        int x = 5;
        int y = 3;
        boolean jalan = true;

        while (jalan) {
            screen.clear();
            tg.putString(0, 0, "WASD = gerak, Esc = keluar");
            tg.putString(x, y, "P");
            screen.refresh();

            KeyStroke key = screen.readInput();
            int kolom = screen.getTerminalSize().getColumns();
            int baris = screen.getTerminalSize().getRows();
            if (key.getKeyType() == KeyType.Character) {
                char c = Character.toLowerCase(key.getCharacter());
                switch (c) {
                    case 'w' -> {
                        if (y > 1) {
                            y--;
                        }
                    }
                    case 's' -> {
                        if (y < baris - 1) {
                            y++;
                        }
                    }
                    case 'a' -> {
                        if (x > 0) {
                            x--;
                        }
                    }
                    case 'd' -> {
                        if (x < kolom - 1) {
                            x++;
                        }
                    }    
                }
            } else if (key.getKeyType() == KeyType.Escape || key.getKeyType() == KeyType.EOF) {
                jalan = false;
            }
        }
        screen.stopScreen();
    }
}