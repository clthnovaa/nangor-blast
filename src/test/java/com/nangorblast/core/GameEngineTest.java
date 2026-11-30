package com.nangorblast.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nangorblast.core.GameEngine.GameResult;
import com.nangorblast.entity.enemy.Enemy;
import com.nangorblast.entity.player.Player;
import com.nangorblast.exception.InvalidMapException;
import com.nangorblast.map.EntityFactory;
import com.nangorblast.map.MapLoader;
import com.nangorblast.map.TestWorld;
import com.nangorblast.util.Position;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;
import org.junit.jupiter.api.Test;

class GameEngineTest {

    private static Path writeMap(String... rows) throws IOException {
        Path file = Files.createTempFile("engine", ".txt");
        file.toFile().deleteOnExit();
        Files.write(file, List.of(rows));
        return file;
    }

    private static Path emptyMap() throws IOException { return writeMap("#####", "#P.X#", "#####"); }

    private static Path mapWithEnemy() throws IOException { return writeMap("#####", "#PEX#", "#####"); }

    private static GameEngine engine(Path map, EntityFactory factory) {
        return new GameEngine(new MapLoader(factory), map.toString());
    }

    private static boolean waitUntil(BooleanSupplier condition, long timeoutMs) throws InterruptedException {
        long deadline = System.currentTimeMillis() + timeoutMs;
        while (System.currentTimeMillis() < deadline) {
            if (condition.getAsBoolean()) {
                return true;
            }
            Thread.sleep(10);
        }
        return condition.getAsBoolean();
    }

    @Test
    void startRunsNamedLoopsInPlayingState() throws Exception {
        GameEngine e = engine(emptyMap(), TestWorld.factory());
        AtomicReference<String> threadName = new AtomicReference<>();
        AtomicInteger ticks = new AtomicInteger();
        e.registerLoop("enemy-loop", 10, true, (delta, ctx) -> {
            threadName.set(Thread.currentThread().getName());
            ticks.incrementAndGet();
        });
        try {
            e.start();
            assertTrue(waitUntil(() -> ticks.get() >= 3, 3000), "loop harus terus berjalan");
            assertEquals("enemy-loop", threadName.get());
            assertEquals(GameState.PLAYING, e.getContext().getState());
            assertTrue(e.isRunning());
            assertThrows(IllegalStateException.class, e::start);
        } finally {
            e.stop();
        }
        assertFalse(e.isRunning());
    }

    @Test
    void pauseFreezesPausableLoopsOnly() throws Exception {
        GameEngine e = engine(emptyMap(), TestWorld.factory());
        AtomicInteger pausable = new AtomicInteger();
        AtomicInteger alwaysOn = new AtomicInteger();
        e.registerLoop("bomb-map-loop", 10, true, (d, c) -> pausable.incrementAndGet());
        e.registerLoop("player-action", 10, false, (d, c) -> alwaysOn.incrementAndGet());
        try {
            e.start();
            assertTrue(waitUntil(() -> pausable.get() >= 2, 3000));
            e.pause();
            assertEquals(GameState.PAUSED, e.getContext().getState());
            Thread.sleep(150);
            int frozen = pausable.get();
            int always = alwaysOn.get();
            Thread.sleep(250);
            assertEquals(frozen, pausable.get());
            assertTrue(alwaysOn.get() > always, "loop non-pausable tetap jalan saat pause");

            e.resume();
            assertEquals(GameState.PLAYING, e.getContext().getState());
            assertTrue(waitUntil(() -> pausable.get() > frozen, 3000));
        } finally {
            e.stop();
        }
    }

    @Test
    void timerRunsOnlyWhilePlaying() throws Exception {
        GameEngine e = engine(emptyMap(), TestWorld.factory());
        try {
            e.start();
            GameContext ctx = e.getContext();
            assertTrue(waitUntil(() -> ctx.getTimer().getRemainingMs() < 300_000, 4000));
            e.pause();
            Thread.sleep(150);
            long frozen = ctx.getTimer().getRemainingMs();
            Thread.sleep(1300);
            assertEquals(frozen, ctx.getTimer().getRemainingMs());
        } finally {
            e.stop();
        }
    }

    @Test
    void winNeedsAllEnemiesDeadAndPlayerAtExit() throws Exception {
        GameEngine e = engine(mapWithEnemy(), TestWorld.factory());
        AtomicReference<GameResult> result = new AtomicReference<>();
        e.addGameOverListener(result::set);
        try {
            e.start();
            GameContext ctx = e.getContext();
            Enemy enemy = ctx.getEnemies().get(0);

            ctx.write(() -> ctx.getPlayer().setPosition(ctx.getMap().getExit()));
            Thread.sleep(300);
            assertEquals(GameState.PLAYING, ctx.getState(), "masih ada musuh hidup, belum menang");
            assertEquals(null, result.get());

            ctx.write(() -> enemy.takeDamage(1, null));
            assertTrue(waitUntil(() -> result.get() != null, 3000));
            assertEquals(GameState.WIN, result.get().state());
            assertEquals(GameState.WIN, ctx.getState());
            // 100 (musuh) + bonus: 3 nyawa x 100 + sisa detik x 10 (timer baru jalan beberapa detik)
            assertTrue(result.get().score() >= 100 + 300 + 299 * 10, "skor akhir = " + result.get().score());
            assertTrue(waitUntil(() -> !e.isRunning(), 3000), "semua thread berhenti saat game over");
        } finally {
            e.stop();
        }
    }

    @Test
    void loseWhenTimerExpires() throws Exception {
        GameEngine e = engine(emptyMap(), TestWorld.factory());
        AtomicReference<GameResult> result = new AtomicReference<>();
        e.addGameOverListener(result::set);
        try {
            e.start();
            GameContext ctx = e.getContext();
            ctx.write(() -> ctx.getTimer().tick(GameConfig.GAME_DURATION_S * 1000L));
            assertTrue(waitUntil(() -> result.get() != null, 3000));
            assertEquals(GameState.LOSE, result.get().state());
            assertEquals(0, result.get().score(), "tidak ada bonus saat kalah");
        } finally {
            e.stop();
        }
    }

    @Test
    void loseWhenPlayerIsDead() throws Exception {
        EntityFactory factory = TestWorld.factory().playerCreator(p -> new Player(p) {
            @Override public boolean isAlive() { return false; }
        });
        GameEngine e = engine(emptyMap(), factory);
        AtomicReference<GameResult> result = new AtomicReference<>();
        e.addGameOverListener(result::set);
        try {
            e.start();
            assertTrue(waitUntil(() -> result.get() != null, 3000));
            assertEquals(GameState.LOSE, result.get().state());
        } finally {
            e.stop();
        }
    }

    @Test
    void restartBuildsFreshWorld() throws Exception {
        GameEngine e = engine(emptyMap(), TestWorld.factory());
        AtomicInteger contexts = new AtomicInteger();
        e.addContextListener(ctx -> contexts.incrementAndGet());
        try {
            e.start();
            GameContext first = e.getContext();
            first.getScore().addScore(500);
            e.restart();
            assertTrue(waitUntil(() -> e.getContext() != first && e.isRunning(), 4000));
            GameContext second = e.getContext();
            assertEquals(0, second.getScore().getScore());
            assertEquals(GameState.PLAYING, second.getState());
            assertEquals(2, contexts.get());
            assertEquals(new Position(1, 1), second.getPlayer().getPosition());
        } finally {
            e.stop();
        }
    }

    @Test
    void failedLoopDoesNotKillItsThread() throws Exception {
        GameEngine e = engine(emptyMap(), TestWorld.factory());
        AtomicInteger ticks = new AtomicInteger();
        e.registerLoop("enemy-loop", 10, true, (d, c) -> {
            ticks.incrementAndGet();
            throw new IllegalStateException("bug di loop");
        });
        try {
            e.start();
            assertTrue(waitUntil(() -> ticks.get() >= 3, 3000), "loop tetap dipanggil setelah error");
        } finally {
            e.stop();
        }
    }

    @Test
    void invalidMapIsReportedAndEngineStaysStopped() throws Exception {
        GameEngine e = engine(writeMap("#####", "#...#", "#####"), TestWorld.factory());
        assertThrows(InvalidMapException.class, e::start);
        assertFalse(e.isRunning());
        e.pause();
        e.resume();
    }

    @Test
    void registrationRejectsBadArguments() {
        GameEngine e = new GameEngine(new MapLoader(TestWorld.factory()));
        assertThrows(IllegalArgumentException.class, () -> e.registerLoop(" ", 10, true, (d, c) -> { }));
        assertThrows(IllegalArgumentException.class, () -> e.registerLoop("x", 0, true, (d, c) -> { }));
        assertThrows(IllegalArgumentException.class, () -> e.registerBackgroundTask("", () -> { }));
    }
}
