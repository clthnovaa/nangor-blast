package com.nangorblast.entity;

/** Objek yang menghalangi gerakan dan/atau ledakan. */
public interface Obstacle {
    boolean blocksMovement();

    boolean blocksExplosion();
}
