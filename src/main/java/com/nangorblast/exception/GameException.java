package com.nangorblast.exception;

/** Induk semua exception game (checked). Modul lain boleh menambah turunan baru. */
public class GameException extends Exception {
    public GameException(String message) { super(message); }

    public GameException(String message, Throwable cause) { super(message, cause); }
}
