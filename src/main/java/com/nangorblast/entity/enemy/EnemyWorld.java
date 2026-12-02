package com.nangorblast.entity.enemy;

import com.nangorblast.entity.player.Player;
import com.nangorblast.util.Position;

/**
 * Pandangan sempit Normal Enemy terhadap dunia game: hanya hal yang benar-benar ia butuhkan.
 *
 * <p>Enemy bergantung pada interface ini, bukan langsung pada {@code GameContext}
 * (Dependency Inversion), sehingga logika enemy bisa diuji dengan dunia buatan sederhana.
 * Implementasi sebenarnya: {@link ContextEnemyWorld}.
 */
public interface EnemyWorld {

    /** @return true jika tile dapat dimasuki (bukan block dan di dalam map), tanpa memperhitungkan bomb */
    boolean isWalkable(Position position);

    /** @return true jika ada bomb aktif di tile tersebut */
    boolean hasBombAt(Position position);

    /** @return player yang sedang bermain */
    Player getPlayer();
}
