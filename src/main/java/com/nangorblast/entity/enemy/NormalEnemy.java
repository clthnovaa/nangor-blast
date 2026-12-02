package com.nangorblast.entity.enemy;

import com.nangorblast.core.GameConfig;
import com.nangorblast.core.GameContext;
import com.nangorblast.entity.DamageSource;
import com.nangorblast.entity.DamageType;
import com.nangorblast.entity.player.Player;
import com.nangorblast.util.Direction;
import com.nangorblast.util.Grid;
import com.nangorblast.util.PathFinder;
import com.nangorblast.util.Position;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Normal Enemy (F05.2): satu nyawa, bergerak satu tile tiap interval tertentu, dan melukai
 * player saat berada di tile yang sama. Cara memilih arah ditentukan subclass
 * ({@link PatrolEnemy}, {@link ChaseEnemy}) lewat {@link #decideNextMove(EnemyWorld)}.
 *
 * <p>Kematian ditangani {@code Enemy} (menerima damage) dan {@code GameContext} (menyapu enemy
 * mati, event, dan skor); class ini hanya berhenti bergerak dan menyerang saat tidak hidup.
 *
 * <p>{@link #update(long, GameContext)} dipanggil dari {@code enemy-loop} di dalam
 * {@code ctx.write(...)}; class ini tidak mengambil lock sendiri dan tidak memakai {@code Thread.sleep}.
 */
public abstract class NormalEnemy extends Enemy {

    // TODO: pindahkan angka-angka ini ke GameConfig bila A1 menambahkannya.
    private static final int HEALTH = 1;
    private static final int SCORE = 100;
    /** Satu langkah tiap 500 ms (2 tile per detik); sesuaikan setelah uji main. */
    static final long MOVE_INTERVAL_MS = 500;
    private static final int CONTACT_DAMAGE = 1;

    /**
     * Id aktivasi kontak dibuat negatif dan menurun agar tidak bentrok dengan id ledakan atau
     * serangan boss. Ini usulan; sepakati dengan A2 yang menyimpan {@code hitActivationIds}.
     */
    private static final AtomicLong NEXT_CONTACT_ID = new AtomicLong(-1);

    protected Direction direction = Direction.DOWN;
    protected long moveTimerMs;

    private boolean touchingPlayer;
    private long contactActivationId;

    protected NormalEnemy(Position position) {
        super(position, HEALTH, 1000.0 / MOVE_INTERVAL_MS, SCORE);
    }

    @Override
    public void update(long deltaMs, GameContext ctx) {
        updateWith(deltaMs, new ContextEnemyWorld(ctx));
    }

    /** Inti {@link #update(long, GameContext)}; terpisah agar bisa diuji dengan dunia buatan. */
    void updateWith(long deltaMs, EnemyWorld world) {
        if (!isAlive()) {
            return;
        }
        moveTimerMs += deltaMs;
        if (moveTimerMs >= MOVE_INTERVAL_MS) {
            moveTimerMs -= MOVE_INTERVAL_MS;
            decideNextMove(world).ifPresent(next -> tryMove(next, world));
        }
        attackPlayerOnContact(world);
    }

    /**
     * Memilih arah langkah berikutnya.
     *
     * @return arah yang dituju, atau kosong jika enemy sebaiknya diam
     */
    protected abstract Optional<Direction> decideNextMove(EnemyWorld world);

    /**
     * Bergerak satu tile ke arah {@code d} jika tile tujuan dapat dimasuki dan tidak ada bomb.
     *
     * @return true jika berhasil berpindah
     */
    protected boolean tryMove(Direction d, EnemyWorld world) {
        Position target = position.move(d);
        if (!world.isWalkable(target) || world.hasBombAt(target)) {
            return false;
        }
        position = target;
        direction = d;
        return true;
    }

    /**
     * Melukai player jika berada di tile yang sama. Satu kontak (sejak mulai bersentuhan sampai
     * berpisah) memakai satu activationId, sehingga player tidak kena damage berulang darinya.
     */
    protected void attackPlayerOnContact(EnemyWorld world) {
        Player player = world.getPlayer();
        boolean touching = player.isAlive() && player.getPosition().equals(position);
        if (touching && !touchingPlayer) {
            contactActivationId = NEXT_CONTACT_ID.getAndDecrement();
        }
        touchingPlayer = touching;
        if (touching) {
            player.takeDamage(CONTACT_DAMAGE,
                    new DamageSource(DamageType.ENEMY_CONTACT, contactActivationId, this));
        }
    }

    /**
     * Mencari jalur terpendek dari posisi enemy ke {@code target}. Tile berisi block atau bomb
     * dianggap tidak bisa dilewati, kecuali tile tujuan itu sendiri.
     *
     * @return jalur tanpa titik awal, atau kosong jika tidak ada jalur
     */
    protected Optional<List<Position>> findPathTo(Position target, EnemyWorld world) {
        Grid<Boolean> walkable = new Grid<>(GameConfig.MAP_WIDTH, GameConfig.MAP_HEIGHT);
        for (int y = 0; y < GameConfig.MAP_HEIGHT; y++) {
            for (int x = 0; x < GameConfig.MAP_WIDTH; x++) {
                Position p = new Position(x, y);
                walkable.set(p, world.isWalkable(p) && !world.hasBombAt(p));
            }
        }
        if (walkable.inBounds(target)) {
            walkable.set(target, true);
        }
        return new PathFinder<>(walkable, Boolean::booleanValue).findPath(position, target);
    }

    /** @return arah langkah pertama pada {@code path}, atau kosong jika jalur kosong */
    protected Optional<Direction> directionToward(List<Position> path) {
        if (path.isEmpty()) {
            return Optional.empty();
        }
        Position next = path.get(0);
        for (Direction d : Direction.values()) {
            if (position.move(d).equals(next)) {
                return Optional.of(d);
            }
        }
        return Optional.empty();
    }

    /**
     * Langkah patroli: menuju titik patroli saat ini; jika sudah sampai, lanjut ke titik berikutnya.
     */
    protected Optional<Direction> patrolStep(PatrolRoute route, EnemyWorld world) {
        if (position.equals(route.current())) {
            route.advance();
        }
        return findPathTo(route.current(), world).flatMap(this::directionToward);
    }
}
