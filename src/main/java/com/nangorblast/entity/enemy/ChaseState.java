package com.nangorblast.entity.enemy;

/** Keadaan {@link ChaseEnemy} (pola State). */
public enum ChaseState {
    /** Berpatroli mengikuti jalur. */
    PATROL,
    /** Mengejar player. */
    CHASE
}
