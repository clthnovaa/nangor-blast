package com.nangorblast.core;

/**
 * Status permainan (pattern State, F09.5). Transisi yang sah:
 * MENU→PLAYING, PLAYING→PAUSED/WIN/LOSE, PAUSED→PLAYING/MENU, WIN/LOSE→PLAYING (restart)/MENU.
 */
public enum GameState {
    MENU, PLAYING, PAUSED, WIN, LOSE;

    /** Apakah perpindahan dari state ini ke {@code next} diperbolehkan. */
    public boolean canTransitionTo(GameState next) {
        return switch (this) {
            case MENU -> next == PLAYING;
            case PLAYING -> next == PAUSED || next == WIN || next == LOSE;
            case PAUSED -> next == PLAYING || next == MENU;
            case WIN, LOSE -> next == PLAYING || next == MENU;
        };
    }

    /** Hanya saat PLAYING semua loop boleh memanggil update(). Saat PAUSED semuanya berhenti. */
    public boolean isRunning() { return this == PLAYING; }

    public boolean isGameOver() { return this == WIN || this == LOSE; }
}
