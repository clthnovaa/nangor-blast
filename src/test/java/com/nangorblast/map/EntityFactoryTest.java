package com.nangorblast.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nangorblast.util.Position;
import org.junit.jupiter.api.Test;

class EntityFactoryTest {
    private static final Position P = new Position(1, 1);

    @Test
    void createsEveryKindOfEntity() {
        EntityFactory f = TestWorld.factory();
        assertEquals(P, f.createPlayer(P).getPosition());
        assertEquals(P, f.createBlock(TileType.REINFORCED, P).getPosition());
        assertEquals(8, f.createBoss(P).getMaxHealth());
    }

    @Test
    void normalEnemiesAlternateBetweenCreators() {
        EntityFactory f = TestWorld.factory();
        assertEquals(1, f.createNormalEnemy(0, P).getMaxHealth());
        assertEquals(2, f.createNormalEnemy(1, P).getMaxHealth());
        assertEquals(1, f.createNormalEnemy(2, P).getMaxHealth());
        assertEquals(2, f.createNormalEnemy(3, P).getMaxHealth());
        assertEquals(1, f.createNormalEnemy(4, P).getMaxHealth());
    }

    @Test
    void missingCreatorFailsClearly() {
        EntityFactory empty = new EntityFactory();
        assertThrows(IllegalStateException.class, () -> empty.createPlayer(P));
        assertThrows(IllegalStateException.class, () -> empty.createBoss(P));
        assertThrows(IllegalStateException.class, () -> empty.createNormalEnemy(0, P));
        assertThrows(IllegalStateException.class, () -> empty.createBlock(TileType.DESTRUCTIBLE, P));
    }

    @Test
    void blockCreatorRejectsNonBlockTile() {
        EntityFactory f = new EntityFactory();
        assertThrows(IllegalArgumentException.class, () -> f.blockCreator(TileType.FLOOR, TestWorld::block));
        assertThrows(IllegalArgumentException.class, () -> f.blockCreator(TileType.EXIT, TestWorld::block));
    }

    @Test
    void creatorReturningNullIsReported() {
        EntityFactory f = new EntityFactory().bossCreator(p -> null).playerCreator(p -> null);
        assertThrows(IllegalStateException.class, () -> f.createBoss(P));
        assertThrows(IllegalStateException.class, () -> f.createPlayer(P));
        assertTrue(true);
    }
}
