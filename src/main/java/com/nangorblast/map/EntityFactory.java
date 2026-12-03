package com.nangorblast.map;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;

import com.nangorblast.entity.block.Block;
import com.nangorblast.entity.enemy.Enemy;
import com.nangorblast.entity.player.Player;
import com.nangorblast.entity.powerup.PowerUp;
import com.nangorblast.entity.powerup.PowerUpType;
import com.nangorblast.util.Position;

/**
 * Pabrik entitas awal untuk {@link MapLoader} (pattern Factory).
 *
 * <p>Class milik modul lain (Player A2, Block A3, Enemy A5, Draco A4) didaftarkan lewat
 * <em>creator</em> (fungsi {@code Position -> entitas}), jadi factory tidak perlu tahu
 * constructor mereka (prinsip D: bergantung pada abstraksi, O: jenis baru = daftarkan creator baru).
 * Pendaftaran dilakukan di tempat perakitan (Main), contoh:
 *
 * <pre>{@code
 * EntityFactory factory = new EntityFactory()
 *     .playerCreator(Player::new)
 *     .blockCreator(TileType.INDESTRUCTIBLE, IndestructibleBlock::new)
 *     .blockCreator(TileType.DESTRUCTIBLE, DestructibleBlock::new)
 *     .blockCreator(TileType.REINFORCED, ReinforcedBlock::new)
 *     .addNormalEnemyCreator(PatrolEnemy::new)
 *     .addNormalEnemyCreator(ChaseEnemy::new)
 *     .bossCreator(Draco::new);
 * }</pre>
 */
public class EntityFactory {
    private Function<Position, Player> playerCreator;
    private Function<Position, Enemy> bossCreator;
    private BiFunction<PowerUpType, Position, PowerUp> powerUpCreator;
    private final Map<TileType, Function<Position, Block>> blockCreators = new EnumMap<>(TileType.class);
    private final List<Function<Position, Enemy>> normalEnemyCreators = new ArrayList<>();

    /** Daftarkan pembuat Player. */
    public EntityFactory playerCreator(Function<Position, Player> creator) {
        this.playerCreator = Objects.requireNonNull(creator, "creator");
        return this;
    }

    /** Daftarkan pembuat Block untuk jenis {@code type} (harus tile berblock). */
    public EntityFactory blockCreator(TileType type, Function<Position, Block> creator) {
        Objects.requireNonNull(type, "type");
        if (!type.isBlock()) {
            throw new IllegalArgumentException("TileType " + type + " bukan jenis block");
        }
        blockCreators.put(type, Objects.requireNonNull(creator, "creator"));
        return this;
    }

    /**
     * Tambah pembuat Normal Enemy. Musuh ke-i di map memakai creator ke-(i mod jumlah creator),
     * sehingga dengan 2 creator (Patrol, Chase) dan 5 musuh hasilnya selang-seling.
     */
    public EntityFactory addNormalEnemyCreator(Function<Position, Enemy> creator) {
        normalEnemyCreators.add(Objects.requireNonNull(creator, "creator"));
        return this;
    }

    /** Daftarkan pembuat boss (Draco). */
    public EntityFactory bossCreator(Function<Position, Enemy> creator) {
        this.bossCreator = Objects.requireNonNull(creator, "creator");
        return this;
    }

    /** Daftarkan pembuat PowerUp (simbol + f s r h di map, dari modul A5). */
    public EntityFactory powerUpCreator(BiFunction<PowerUpType, Position, PowerUp> creator) {
        this.powerUpCreator = Objects.requireNonNull(creator, "creator");
        return this;
    }

    /** Buat Player di {@code position}. */
    public Player createPlayer(Position position) {
        return nonNull(require(playerCreator, "Player").apply(position), "Player");
    }

    /** Buat Block jenis {@code type} di {@code position}. */
    public Block createBlock(TileType type, Position position) {
        Function<Position, Block> creator = blockCreators.get(type);
        if (creator == null) {
            throw new IllegalStateException("Creator Block " + type + " belum didaftarkan");
        }
        return nonNull(creator.apply(position), "Block " + type);
    }

    /** Buat Normal Enemy ke-{@code index} (0-based, urutan baca map) di {@code position}. */
    public Enemy createNormalEnemy(int index, Position position) {
        if (normalEnemyCreators.isEmpty()) {
            throw new IllegalStateException("Creator Normal Enemy belum didaftarkan");
        }
        Function<Position, Enemy> creator = normalEnemyCreators.get(index % normalEnemyCreators.size());
        return nonNull(creator.apply(position), "Normal Enemy");
    }

    /** Buat boss di {@code position}. */
    public Enemy createBoss(Position position) {
        return nonNull(require(bossCreator, "Boss").apply(position), "Boss");
    }

    /** Buat PowerUp jenis {@code type} di {@code position}, atau null jika creator belum didaftarkan. */
    public PowerUp createPowerUp(PowerUpType type, Position position) {
        if (powerUpCreator == null) {
            return null;
        }
        return powerUpCreator.apply(type, position);
    }

    private static <T> T require(T creator, String name) {
        if (creator == null) {
            throw new IllegalStateException("Creator " + name + " belum didaftarkan");
        }
        return creator;
    }

    private static <T> T nonNull(T created, String name) {
        if (created == null) {
            throw new IllegalStateException("Creator " + name + " mengembalikan null");
        }
        return created;
    }
}