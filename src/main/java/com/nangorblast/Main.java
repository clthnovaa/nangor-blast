package com.nangorblast;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.logging.FileHandler;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import com.nangorblast.controller.Command;
import com.nangorblast.controller.InputHandler;
import com.nangorblast.controller.PauseMenuCommand;
import com.nangorblast.core.GameConfig;
import com.nangorblast.core.GameEngine;
import com.nangorblast.entity.block.DestructibleBlock;
import com.nangorblast.entity.block.IndestructibleBlock;
import com.nangorblast.entity.block.ReinforcedBlock;
import com.nangorblast.entity.bomb.Bomb;
import com.nangorblast.entity.enemy.ChaseEnemy;
import com.nangorblast.entity.enemy.Draco;
import com.nangorblast.entity.enemy.Enemy;
import com.nangorblast.entity.enemy.PatrolEnemy;
import com.nangorblast.entity.explosion.Explosion;
import com.nangorblast.entity.player.Player;
import com.nangorblast.entity.powerup.PowerUp;
import com.nangorblast.exception.InvalidMapException;
import com.nangorblast.map.EntityFactory;
import com.nangorblast.map.MapLoader;
import com.nangorblast.map.MapValidator;
import com.nangorblast.map.PatrolRouteBuilder;
import com.nangorblast.map.TileType;
import com.nangorblast.mapmaker.MapMakerController;
import com.nangorblast.mapmaker.MapStorage;
import com.nangorblast.view.GameOverView;
import com.nangorblast.view.GameSnapshot;
import com.nangorblast.view.GuiRenderer;
import com.nangorblast.view.MenuOption;
import com.nangorblast.view.MenuView;
import com.nangorblast.view.PauseOption;
import com.nangorblast.view.Renderer;
import com.nangorblast.view.TerminalRenderer;

/** Entry point Nangor Blast (A1): merakit EntityFactory, MapLoader, GameEngine, dan alur Menu-Game-GameOver. */
public final class Main {
    private static final Logger log = Logger.getLogger(Main.class.getName());
    private static final long PLAYER_LOOP_MS = 50L;
    private static final long BOMB_LOOP_MS = 50L;
    private static final long ENEMY_LOOP_MS = 100L;
    private static final long RENDER_LOOP_MS = 33L; // ~30 fps

    private Main() { }

    public static void main(String[] args) {
        setupLogging();
        boolean guiMode = hasGuiFlag(args);
        try {
            if (guiMode) {
                runGuiMode();
            } else {
                runTerminalMode();
            }
        } catch (Exception e) {
            log.log(Level.SEVERE, "Aplikasi berhenti karena error fatal", e);
            System.err.println("Terjadi kesalahan saat menjalankan game: " + e.getMessage());
        }
    }

    private static boolean hasGuiFlag(String[] args) {
        if (args == null) {
            return false;
        }
        for (String arg : args) {
            if ("--gui".equalsIgnoreCase(arg)) {
                return true;
            }
        }
        return false;
    }

    /** Mode GUI (make run-gui): Menu -> Gameplay -> Game Over loop di window Swing. */
    private static void runGuiMode() throws InterruptedException, ExecutionException {
        InputHandler inputHandler = new InputHandler(null);
        GuiRenderer gui = new GuiRenderer(inputHandler);
        gui.tampilkan(GameConfig.MAP_WIDTH, GameConfig.MAP_HEIGHT);

        boolean running = true;
        while (running) {
            MenuOption choice = gui.pilihMenu();
            switch (choice) {
                case START_GAME -> {
                    gui.mulaiMain();
                    try {
                        GameEngine.GameResult result = playSingleSession(
                                GameConfig.MAP_PATH, gui, inputHandler, false);
                        if (result != null) {
                            gui.tampilkanGameOver(result.state(), result.score());
                        }
                    } catch (InvalidMapException e) {
                        log.log(Level.SEVERE, "Gagal memuat map default", e);
                    }
                }
                case HOW_TO_PLAY -> gui.tampilkanCaraMain();
                case MAP_MAKER, PLAY_CUSTOM_MAP -> {
                    // MapMakerView saat ini berbasis Lanterna Screen
                    gui.tampilkanCaraMain();
                }
                case EXIT -> running = false;
            }
        }
        System.exit(0);
    }

    /** Mode Terminal Lanterna (make run): Menu -> Gameplay -> Game Over loop. */
    private static void runTerminalMode() throws IOException {
        DefaultTerminalFactory terminalFactory = new DefaultTerminalFactory();
        boolean windows = System.getProperty("os.name").toLowerCase().contains("win");
        terminalFactory.setPreferTerminalEmulator(windows);
        try (Screen screen = terminalFactory.createScreen()) {
            screen.startScreen();
            screen.setCursorPosition(null);

            MenuView menuView = new MenuView(screen);
            GameOverView gameOverView = new GameOverView(screen);
            Renderer renderer = new TerminalRenderer(screen);
            MapMakerController mapMaker = new MapMakerController(
                    screen, new MapStorage(), new MapValidator());

            boolean running = true;
            while (running) {
                MenuOption choice = menuView.show();
                switch (choice) {
                    case START_GAME -> {
                        running = launchTerminalSession(
                                GameConfig.MAP_PATH, screen, renderer, gameOverView);
                    }
                    case HOW_TO_PLAY -> menuView.showHowToPlay();
                    case MAP_MAKER -> mapMaker.run();
                    case PLAY_CUSTOM_MAP -> {
                        Optional<Path> customMap = mapMaker.chooseMapToPlay();
                        if (customMap.isPresent()) {
                            running = launchTerminalSession(
                                    customMap.get().toString(), screen, renderer, gameOverView);
                        }
                    }
                    case EXIT -> running = false;
                }
            }
            screen.stopScreen();
        }
    }

    private static boolean launchTerminalSession(
            String mapPath,
            Screen screen,
            Renderer renderer,
            GameOverView gameOverView) throws IOException {
        InputHandler inputHandler = new InputHandler(screen);
        try {
            GameEngine.GameResult result = playSingleSession(
                    mapPath, renderer, inputHandler, true);
            if (result != null) {
                gameOverView.show(result.state(), result.score());
            }
            return true;
        } catch (InvalidMapException e) {
            log.log(Level.SEVERE, "Gagal memuat map: " + mapPath, e);
            return true;
        } catch (InterruptedException | ExecutionException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    /** Merakit pabrik entitas, memuat map, dan menjalankan satu sesi GameEngine hingga WIN/LOSE. */
    private static GameEngine.GameResult playSingleSession(
            String mapPath,
            Renderer renderer,
            InputHandler inputHandler,
            boolean enableTerminalInputTask) throws InvalidMapException, InterruptedException, ExecutionException {

        EntityFactory factory = buildEntityFactory(PatrolRouteBuilder.dariFile(mapPath));
        MapLoader loader = new MapLoader(factory, new MapValidator()::validate);
        GameEngine engine = new GameEngine(loader, mapPath);

        if (enableTerminalInputTask) {
            engine.registerBackgroundTask("user-input", inputHandler);
        }

        // Loop aksi player & pemrosesan input (pausable = false agar input resume tetap terbaca)
        engine.registerLoop("player-action", PLAYER_LOOP_MS, false, (deltaMs, ctx) -> {
            Command cmd;
            while ((cmd = inputHandler.poll()) != null) {
                final Command currentCmd = cmd;
                ctx.write(() -> currentCmd.execute(ctx));
            }
            ctx.write(() -> {
                if (ctx.getState().isRunning()) {
                    ctx.getPlayer().update(deltaMs, ctx);
                }
            });
        });

        // Loop bomb & ledakan (A3)
        engine.registerLoop("bomb-map-loop", BOMB_LOOP_MS, true, (deltaMs, ctx) -> ctx.write(() -> {
            for (Bomb bomb : ctx.getBombs()) {
                if (bomb.isActive()) {
                    bomb.update(deltaMs, ctx);
                }
            }
            ctx.getBombs().removeIf(b -> !b.isActive());

            for (Explosion explosion : ctx.getExplosions()) {
                if (explosion.isActive()) {
                    explosion.update(deltaMs, ctx);
                }
            }
            ctx.getExplosions().removeIf(ex -> !ex.isActive());
        }));

        // Loop musuh & boss Draco (A4 + A5)
        engine.registerLoop("enemy-loop", ENEMY_LOOP_MS, true, (deltaMs, ctx) -> ctx.write(() -> {
            for (Enemy enemy : ctx.getEnemies()) {
                if (enemy.isAlive()) {
                    enemy.update(deltaMs, ctx);
                }
            }
        }));

        // Loop render layar (~30 fps, pausable = false agar layar pause tetap tergambar)
        engine.registerLoop("print-map", RENDER_LOOP_MS, false, (deltaMs, ctx) -> {
            GameSnapshot snapshot = ctx.read(() -> GameSnapshot.from(ctx));
            renderer.render(snapshot);
        });

        CompletableFuture<GameEngine.GameResult> finished = new CompletableFuture<>();
        Runnable keMenuUtama = () -> finished.complete(null);
        PauseOption[] pilihan = PauseOption.values();
        for (int i = 0; i < pilihan.length; i++) {
            char tombol = (char) ('1' + i);
            inputHandler.bind(tombol, new PauseMenuCommand(pilihan[i], engine, keMenuUtama));
        }

        engine.addGameOverListener(result -> {
            inputHandler.stop();
            finished.complete(result);
        });

        engine.start();
        GameEngine.GameResult hasil = finished.get();
        inputHandler.stop();
        engine.stop();
        return hasil;
    }

    /** Mendaftarkan seluruh pembuat entitas dari modul A2, A3, A4, A5. */
    private static EntityFactory buildEntityFactory(PatrolRouteBuilder jalur) {
        return new EntityFactory()
                .playerCreator(Player::new)
                .blockCreator(TileType.INDESTRUCTIBLE, IndestructibleBlock::new)
                .blockCreator(TileType.DESTRUCTIBLE, DestructibleBlock::new)
                .blockCreator(TileType.REINFORCED, ReinforcedBlock::new)
                .addNormalEnemyCreator(posisi -> new PatrolEnemy(posisi, jalur.buat(posisi)))
                .addNormalEnemyCreator(posisi -> new ChaseEnemy(posisi, jalur.buat(posisi)))
                .bossCreator(Draco::new)
                .powerUpCreator(PowerUp::new);
    }

    /**
     * Log ke file {@code logs/game.log} saja (java.util.logging), karena output ke terminal
     * akan merusak tampilan map. Handler console bawaan dilepas.
     */
    private static void setupLogging() {
        Logger root = Logger.getLogger("");
        for (Handler h : root.getHandlers()) {
            root.removeHandler(h);
        }
        try {
            Files.createDirectories(Path.of("logs"));
            FileHandler fh = new FileHandler("logs/game.log", false);
            fh.setFormatter(new SimpleFormatter());
            root.addHandler(fh);
            root.setLevel(Level.INFO);
        } catch (IOException e) {
            System.err.println("Tidak bisa membuat logs/game.log: " + e.getMessage());
        }
    }
}