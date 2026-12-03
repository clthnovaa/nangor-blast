package com.nangorblast.entity.enemy;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.nangorblast.core.GameConfig;
import com.nangorblast.core.GameContext;
import com.nangorblast.core.GameState;
import com.nangorblast.entity.DamageSource;
import com.nangorblast.entity.DamageType;
import com.nangorblast.entity.player.Player;
import com.nangorblast.map.GameMap;
import com.nangorblast.map.Tile;
import com.nangorblast.util.Grid;
import com.nangorblast.util.Position;

class BossEnemyTest {
    private GameContext ctx;
    private Player player;
    private Draco draco;

    @BeforeEach
    void setUp() {
        Grid<Tile> grid = new Grid<>(14, 10);
        for (int x = 0; x < 14; x++) {
            for (int y = 0; y < 10; y++) {
                grid.set(new Position(x, y), Tile.floor());
            }
        }
        GameMap map = new GameMap(grid, new Position(12, 1));
        player = new Player(new Position(2, 2));
        ctx = new GameContext(map, player);
        ctx.transitionTo(GameState.PLAYING);

        draco = new Draco(new Position(10, 7));
        ctx.getEnemies().add(draco);
    }

    @Test
    void testInitialState() {
        assertEquals(GameConfig.DRACO_HEALTH, draco.getHealth());
        assertEquals(1, draco.getCurrentPhase());
        assertEquals(BossState.COOLDOWN, draco.getState());
        assertFalse(draco.isVulnerable()); // baru muncul belum rentan, rentan hanya setelah Fire Breath / Swoop
    }

    @Test
    void testAttackCycleWarningAndActive() {
        // Lewati COOLDOWN -> masuk WARNING
        draco.update(GameConfig.BOSS_COOLDOWN_MS + 100L, ctx);
        assertEquals(BossState.WARNING, draco.getState());
        assertFalse(draco.getWarnedTiles().isEmpty());
        assertFalse(draco.isVulnerable());

        // Lewati WARNING -> masuk ACTIVE
        draco.update(GameConfig.BOSS_WARNING_MS + 100L, ctx);
        assertEquals(BossState.ACTIVE, draco.getState());
    }

    @Test
    void testDamageOnlyWhenVulnerableAndDeduplicated() {
        // Baru muncul: belum rentan, damage diabaikan
        draco.takeDamage(2, new DamageSource(DamageType.EXPLOSION, 0L, null));
        assertEquals(GameConfig.DRACO_HEALTH, draco.getHealth());

        draco.vulnerable = true; // anggap Draco baru selesai Fire Breath / Swoop
        DamageSource bomb1 = new DamageSource(DamageType.EXPLOSION, 1L, null);
        draco.takeDamage(2, bomb1);
        assertEquals(GameConfig.DRACO_HEALTH - 2, draco.getHealth());

        // Ledakan dengan activationId yang sama tidak boleh mengurangi HP dua kali
        draco.takeDamage(2, bomb1);
        assertEquals(GameConfig.DRACO_HEALTH - 2, draco.getHealth());

        // Masuk fase WARNING (tidak vulnerable) -> kebal damage
        draco.update(GameConfig.BOSS_COOLDOWN_MS + 100L, ctx);
        assertFalse(draco.isVulnerable());
        draco.takeDamage(2, new DamageSource(DamageType.EXPLOSION, 2L, null));
        assertEquals(GameConfig.DRACO_HEALTH - 2, draco.getHealth());
    }

    @Test
    void testEnterPhaseTwoAtThreshold() {
        draco.vulnerable = true; // anggap Draco baru selesai Fire Breath / Swoop
        draco.takeDamage(4, new DamageSource(DamageType.EXPLOSION, 10L, null));
        assertEquals(GameConfig.DRACO_PHASE2_HEALTH_THRESHOLD, draco.getHealth());
        assertEquals(2, draco.getCurrentPhase());
    }

    @Test
    void testFourAttackPatterns() {
        // 1. BiteAttack (jarak dekat)
        player.setPosition(new Position(9, 7));
        BiteAttack bite = new BiteAttack();
        assertTrue(bite.isUsable(draco, ctx));
        assertTrue(bite.computeTargetTiles(draco, ctx).contains(new Position(9, 7)));

        // 2. FireBreathAttack
        FireBreathAttack fire = new FireBreathAttack();
        Set<Position> fireTiles = fire.computeTargetTiles(draco, ctx);
        assertFalse(fireTiles.isEmpty());

        // 3. WingGustAttack (tidak membuat bos vulnerable)
        WingGustAttack wing = new WingGustAttack();
        assertFalse(wing.computeTargetTiles(draco, ctx).isEmpty());
        assertFalse(wing.makesBossVulnerable());

        // 4. SwoopAttack (jarak jauh)
        player.setPosition(new Position(2, 2));
        SwoopAttack swoop = new SwoopAttack();
        assertTrue(swoop.isUsable(draco, ctx));
        assertTrue(swoop.computeTargetTiles(draco, ctx).contains(new Position(2, 2)));
    }
}
