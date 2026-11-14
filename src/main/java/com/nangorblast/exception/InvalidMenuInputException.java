package com.nangorblast.exception;

/** Input menu tidak valid. */
public class InvalidMenuInputException extends GameException {
    public InvalidMenuInputException(String message) { super(message); }

    public InvalidMenuInputException(String message, Throwable cause) { super(message, cause); }
}
