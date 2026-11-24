package com.nangorblast.exception;

/** Map tidak valid (format, ukuran, spawn, atau jalur). */
public class InvalidMapException extends GameException {
    public InvalidMapException(String message) { super(message); }

    public InvalidMapException(String message, Throwable cause) { super(message, cause); }
}
