package com.nangorblast.entity.powerup;

import com.nangorblast.entity.player.Player;

/**
 * Efek sebuah Power-Up terhadap {@link Player} (pola Strategy).
 *
 * <p>Tiap jenis Power-Up punya implementasi sendiri, sehingga {@link PowerUp} cukup
 * memanggil {@link #apply(Player)} tanpa perlu tahu jenis efeknya.
 */
public interface PowerUpEffect {

    /**
     * Menerapkan efek ke player. Batas maksimum (kapasitas bomb, range, kecepatan, nyawa)
     * ditegakkan oleh {@code Player}, bukan oleh efek.
     *
     * @param player player yang mengambil Power-Up
     */
    void apply(Player player);
}
