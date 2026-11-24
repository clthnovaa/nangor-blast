package com.nangorblast.exception;

/** Gerakan tidak valid (menabrak block atau keluar map). */
public class InvalidMoveException extends GameException {
    public InvalidMoveException(String message) { super(message); }

    public InvalidMoveException(String message, Throwable cause) { super(message, cause); }
}
