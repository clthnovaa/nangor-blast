package com.nangorblast;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.FileHandler;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

/** Entry point Nangor Blast. TODO(A1): buat GameEngine, hubungkan dengan MenuView (A2). */
public final class Main {
    private Main() { }

    public static void main(String[] args) {
        setupLogging();
        // Diisi setelah GameEngine & MapLoader selesai (tahap berikutnya).
    }

    /**
     * Log ke file {@code logs/game.log} saja (java.util.logging), karena output ke terminal
     * akan merusak tampilan map. Handler console bawaan dilepas.
     */
    private static void setupLogging() {
        Logger root = Logger.getLogger("");
        for (Handler h : root.getHandlers()) {
            root.removeHandler(h);
        }
        try {
            Files.createDirectories(Path.of("logs"));
            FileHandler fh = new FileHandler("logs/game.log", false);
            fh.setFormatter(new SimpleFormatter());
            root.addHandler(fh);
            root.setLevel(Level.INFO);
        } catch (IOException e) {
            System.err.println("Tidak bisa membuat logs/game.log: " + e.getMessage());
        }
    }
}