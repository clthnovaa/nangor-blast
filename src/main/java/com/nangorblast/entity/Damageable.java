package com.nangorblast.entity;

/** Objek yang bisa menerima damage. */
public interface Damageable {
    void takeDamage(int amount, DamageSource source);

    boolean isAlive();
}
