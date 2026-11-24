package com.nangorblast.exception;

/** Bomb tidak bisa dipasang (tile tidak valid, sudah ada bomb, kapasitas habis). */
public class BombPlacementException extends GameException {
    public BombPlacementException(String message) { super(message); }

    public BombPlacementException(String message, Throwable cause) { super(message, cause); }
}
