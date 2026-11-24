package com.nangorblast.entity;

/**
 * Asal damage. {@code activationId} unik per ledakan/serangan sehingga target
 * tidak kena damage berulang dari aktivasi yang sama (F01.2.2).
 */
public record DamageSource(DamageType type, long activationId, Entity origin) { }
