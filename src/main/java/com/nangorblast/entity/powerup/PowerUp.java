package com.nangorblast.entity.powerup;

import com.nangorblast.core.GameContext;
import com.nangorblast.entity.Entity;
import com.nangorblast.entity.player.Player;
import com.nangorblast.util.Position;
import com.nangorblast.core.GameEvent;
import java.util.Objects;

/**
 * Power-Up yang terletak di map dan dapat diambil player (F06).
 * <p>Posisi dan status {@code active} diwarisi dari {@link Entity}. Setelah diambil, Power-Up menjadi tidak aktif; penghapusan dari map dan penggambarannya menjadi tanggung jawab pemilik daftar Power-Up (GameContext) dan renderer.
 */
public class PowerUp extends Entity {

    private final PowerUpType type;
    private final PowerUpEffect effect;

    /**
     * @param type     jenis Power-Up
     * @param position posisi Power-Up di map
     */
    public PowerUp(PowerUpType type, Position position) {
        super(position);
        this.type = Objects.requireNonNull(type, "type");
        this.effect = type.createEffect();
    }

    /** @return jenis Power-Up ini */
    public PowerUpType getType() {
        return type;
    }

    /**
     * Menerapkan efek ke player lalu menonaktifkan Power-Up. Dipanggil saat player
     * memasuki tile Power-Up (F06.3 poin 1). Jika sudah tidak aktif, tidak melakukan apa-apa,
     * sehingga satu Power-Up tidak dapat diambil dua kali.
     *
     * <p>Tetap dikonsumsi walaupun nilai player sudah maksimum; Player yang membatasinya.
     *
     * @param player player yang mengambil
     * @param ctx    konteks permainan (disiapkan untuk event POWERUP_TAKEN, belum dipakai)
     */
    public void applyTo(Player player, GameContext ctx) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(ctx, "ctx");
        if (!isActive()) {
            return;
        }
        effect.apply(player);
        active = false;
        ctx.getEventBus().publish(new GameEvent.PowerUpTaken(this));
    }
}
