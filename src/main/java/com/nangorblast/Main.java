package com.nangorblast;

import java.io.IOException;

import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;

public class Main {
    public static void main(String[] args) throws IOException {
        Screen screen = new DefaultTerminalFactory().createScreen();
        screen.startScreen();

        TextGraphics tg = screen.newTextGraphics();
        tg.putString(2, 1, "Halo Nangor Blast!");
        tg.putString(2, 3, "P");
        tg.putString(4, 3, "o O @");
        screen.refresh();

        screen.readInput();
        screen.stopScreen();
    }
}