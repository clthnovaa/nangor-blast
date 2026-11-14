package com.nangorblast.entity;

import com.nangorblast.core.GameContext;

/** Objek yang diperbarui tiap tick oleh loop-nya. Timer internal dihitung dari {@code deltaMs}. */
public interface Tickable {
    void update(long deltaMs, GameContext ctx);
}
