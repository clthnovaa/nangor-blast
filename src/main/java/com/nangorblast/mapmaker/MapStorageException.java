package com.nangorblast.exception;

/** Gagal menyimpan, memuat, atau mendaftar file map buatan pemain. */
public class MapStorageException extends GameException {
    public MapStorageException(String message) { super(message); }

    public MapStorageException(String message, Throwable cause) { super(message, cause); }
}
