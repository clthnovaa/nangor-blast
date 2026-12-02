package com.nangorblast.entity.powerup;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * Jenis Power-Up (F06.2), lengkap dengan simbol di layout map (legenda F07.2)
 * dan pembuat efeknya.
 */
public enum PowerUpType {
    BOMB_UP('+', BombUpEffect::new),
    FIRE_UP('f', FireUpEffect::new),
    SPEED_UP('s', SpeedUpEffect::new),
    REMOTE_DETONATOR('r', RemoteDetonatorEffect::new),
    HEART('h', HeartEffect::new);

    private final char symbol;
    private final Supplier<PowerUpEffect> effectFactory;

    PowerUpType(char symbol, Supplier<PowerUpEffect> effectFactory) {
        this.symbol = symbol;
        this.effectFactory = effectFactory;
    }

    /** @return simbol jenis ini pada layout map dan tampilan */
    public char getSymbol() {
        return symbol;
    }

    /** @return efek baru yang sesuai dengan jenis ini */
    public PowerUpEffect createEffect() {
        return effectFactory.get();
    }

    /**
     * Mencari jenis Power-Up dari simbol layout (dipakai saat memuat map).
     *
     * @param symbol simbol pada layout
     * @return jenis yang cocok, atau kosong jika simbol bukan Power-Up
     */
    public static Optional<PowerUpType> fromSymbol(char symbol) {
        for (PowerUpType type : values()) {
            if (type.symbol == symbol) {
                return Optional.of(type);
            }
        }
        return Optional.empty();
    }
}
