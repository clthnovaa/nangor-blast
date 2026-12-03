package com.nangorblast.view;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.logging.Logger;

import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

import com.nangorblast.controller.InputHandler;
import com.nangorblast.core.GameConfig;
import com.nangorblast.core.GameState;
import com.nangorblast.exception.InvalidMenuInputException;

public class GuiRenderer implements Renderer {
    private static final Logger log = Logger.getLogger(GuiRenderer.class.getName());
    private static final int TILE = 48;
    private static final int TINGGI_HUD = 40;
    private final InputHandler input;
    private final Map<Sprite, BufferedImage> gambar = new EnumMap<>(Sprite.class);
    private final Map<String, BufferedImage> gambarPlayer = new HashMap<>();
    private final JPanel panel;
    private volatile GameSnapshot snapshot;
    private volatile String pesan = "";
    private static final long DURASI_GESER_MS = 120;
    private static final long JEDA_GAME_OVER_MS = 500;
    private static final long JEDA_KEDIP_MS = 150;
    private static final int UKURAN_IKON = 24;
    private static final long GESER_MAKS_PLAYER_MS = 400;
    private static final long GESER_MAKS_MUSUH_MS = 700;
    private static final int JEDA_GERAK_MS = 50;
    private static final long DURASI_FADE_MS = 300;
    private static final String TOMBOL_GERAK = "wasd";
    private final Geser geserPlayer = new Geser();
    private final Map<Integer, Geser> geserMusuh = new HashMap<>();
    private final Map<Integer, Long> mulaiLedakan = new HashMap<>();
    private volatile char tombolDitahan = 0;
    private volatile long waktuGantiLayar;

    private static final String[] INFO_MAP_MAKER = {
        "=== MAP MAKER ===",
        "",
        "Map Maker dan Main Map Buatan ada di mode terminal.",
        "",
        "Cara membuka mode terminal:",
        "  make run",
        "  atau: build\\install\\nangor-blast\\bin\\nangor-blast.bat",
        "",
        "Di sana pilih menu 3 untuk membuat map,",
        "lalu menu 4 untuk memainkannya.",
        "Map tersimpan di folder custom_maps/.",
        "",
        "Tekan tombol apa saja untuk kembali ke menu."
    };

    private enum Layar { MENU, CARA_MAIN, MAIN, GAME_OVER }

    private final BlockingQueue<Character> tombolLayar = new LinkedBlockingQueue<>();
    private final BufferedImage latarMenu = muatGambar("menu_background");
    private final BufferedImage logo = muatGambar("logo");
    private final BufferedImage tombol = muatGambar("button");
    private final BufferedImage tombolTerpilih = muatGambar("button_selected");
    private final BufferedImage ikonHati = muatGambar("hud_heart");
    private final BufferedImage ikonTimer = muatGambar("hud_timer");
    private final BufferedImage gambarMenang = muatGambar("gameover_win");
    private final BufferedImage gambarKalah = muatGambar("gameover_lose");
    private volatile Layar layar = Layar.MENU;
    private volatile String pesanMenu = "";
    private volatile String[] teksLayar = MenuView.CARA_MAIN;
    private volatile int nomorTerpilih = -1;
    private volatile GameState hasilAkhir;
    private volatile int skorAkhir;

    public GuiRenderer(InputHandler input) {
        this.input = input;
        for (Sprite sprite : Sprite.values()) {
            BufferedImage img = muatGambar(namaFile(sprite));
            if (img != null) {
                gambar.put(sprite, img);
            }
        }
        for (String arah : new String[] {"up", "left", "right"}) {
            gambarPlayer.put(arah, muatGambar("player_" + arah));
        }
        panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                switch (layar) {
                    case MENU -> gambarMenu(g2);
                    case CARA_MAIN -> gambarCaraMain(g2);
                    case GAME_OVER -> gambarGameOver(g2);
                    case MAIN -> {
                        GameSnapshot s = snapshot;
                        if (s != null) {
                            gambarFrame(g2, s);
                        }
                    }
                }
                gambarFade(g2);
            }
        };
        panel.setBackground(Color.BLACK);
    }

    public void tampilkan(int lebarTile, int tinggiTile) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Nangor Blast");
            panel.setPreferredSize(new Dimension(lebarTile * TILE, tinggiTile * TILE + TINGGI_HUD));
            frame.add(panel);
            frame.addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    if (layar == Layar.MAIN) {
                        char k = Character.toLowerCase(e.getKeyChar());
                        if (TOMBOL_GERAK.indexOf(k) >= 0) {
                            if (k == tombolDitahan) {
                                return; // pengulangan otomatis dari Windows, sudah ditangani timer
                            }
                            tombolDitahan = k;
                        }
                        input.submit(input.commandFor(k));
                    } else {
                        tombolLayar.offer(e.getKeyChar());
                    }
                }

                @Override
                public void keyReleased(KeyEvent e) {
                    if (Character.toLowerCase(e.getKeyChar()) == tombolDitahan) {
                        tombolDitahan = 0;
                    }
                }
            });
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            new Timer(16, e -> panel.repaint()).start();
            new Timer(JEDA_GERAK_MS, e -> kirimGerakDitahan()).start();
        });
    }

    public MenuOption pilihMenu() throws InterruptedException {
        pesanMenu = "";
        nomorTerpilih = -1;
        tombolLayar.clear();
        gantiLayar(Layar.MENU);
        while (true) {
            char c = tombolLayar.take();
            try {
                MenuOption pilihan = MenuView.pilih(c);
                nomorTerpilih = pilihan.ordinal();
                Thread.sleep(JEDA_KEDIP_MS);
                return pilihan;
            } catch (InvalidMenuInputException e) {
                pesanMenu = e.getMessage();
            }
        }
    }

    public void tampilkanCaraMain() throws InterruptedException {
        tampilkanTeks(MenuView.CARA_MAIN);
    }

    public void tampilkanInfoMapMaker() throws InterruptedException {
        tampilkanTeks(INFO_MAP_MAKER);
    }

    private void tampilkanTeks(String[] baris) throws InterruptedException {
        teksLayar = baris;
        tombolLayar.clear();
        gantiLayar(Layar.CARA_MAIN);
        tombolLayar.take();
    }

    public void mulaiMain() {
        while (input.poll() != null) {
            // buang perintah sisa dari permainan sebelumnya
        }
        snapshot = null;
        tombolDitahan = 0;
        gantiLayar(Layar.MAIN);
    }

    public void tampilkanGameOver(GameState hasil, int skor) throws InterruptedException {
        hasilAkhir = hasil;
        skorAkhir = skor;
        gantiLayar(Layar.GAME_OVER);
        Thread.sleep(JEDA_GAME_OVER_MS);
        tombolLayar.clear();
        tombolLayar.take();
    }
    
    private void gantiLayar(Layar baru) {
        if (layar != baru) {
            layar = baru;
            waktuGantiLayar = System.currentTimeMillis();
        }
    }

    /** Dipanggil timer tiap 50 ms: selama tombol gerak ditahan, perintah gerak terus dikirim. */
    private void kirimGerakDitahan() {
        char k = tombolDitahan;
        if (layar == Layar.MAIN && k != 0) {
            input.submit(input.commandFor(k));
        }
    }

    @Override
    public void render(GameSnapshot snapshot) {
        this.snapshot = snapshot;
        panel.repaint();
    }

    @Override
    public void showMessage(String msg) {
        pesan = msg;
    }

    private void gambarFrame(Graphics2D g, GameSnapshot s) {
        Sprite[][] grid = s.grid();
        long sekarang = System.currentTimeMillis();
        boolean kedipMati = s.invulnerable() && (sekarang / 150) % 2 == 0;
        int playerX = -1;
        int playerY = -1;
        Set<Integer> petakLedakan = new HashSet<>();
        for (int y = 0; y < grid.length; y++) {
            for (int x = 0; x < grid[y].length; x++) {
                g.drawImage(gambar.get(Sprite.FLOOR), x * TILE, y * TILE, TILE, TILE, null);
            }
        }
        for (int y = 0; y < grid.length; y++) {
            for (int x = 0; x < grid[y].length; x++) {
                Sprite sprite = grid[y][x];
                if (sprite == Sprite.FLOOR || isMusuh(sprite)) {
                    continue; // musuh digambar terpisah oleh gambarMusuh agar bisa meluncur
                }
                if (sprite == Sprite.PLAYER) {
                    playerX = x;
                    playerY = y;
                    continue;
                }
                if (sprite == Sprite.EXIT) {
                    gambarPortal(g, x * TILE, y * TILE, s.musuh().isEmpty(), sekarang);
                    continue;
                }
                if (sprite == Sprite.EXPLOSION) {
                    int petak = y * grid[y].length + x;
                    petakLedakan.add(petak);
                    gambarLedakan(g, x * TILE, y * TILE, petak, sekarang);
                    continue;
                }
                gambarSprite(g, sprite, x * TILE, y * TILE, sekarang);
            }
        }
        mulaiLedakan.keySet().retainAll(petakLedakan); // lupakan ledakan yang sudah selesai
        gambarMusuh(g, s, sekarang);
        if (playerX >= 0) {
            gambarPlayerHalus(g, s, playerX, playerY, sekarang, kedipMati);
        }
        gambarOverlay(g, s, sekarang);
        gambarHud(g, s, grid.length * TILE, sekarang);
        if (s.state() == GameState.PAUSED) {
            gambarPause(g, grid[0].length * TILE, grid.length * TILE);
        }
    }

    private void gambarSprite(Graphics2D g, Sprite sprite, int px, int py, long sekarang) {
        BufferedImage img = gambar.get(sprite);
        if (img == null) {
            gambarCadangan(g, sprite, px, py);
            return;
        }
        boolean bomb = sprite == Sprite.BOMB_NORMAL || sprite == Sprite.BOMB_PUMPED || sprite == Sprite.BOMB_REMOTE;
        if (isPowerUp(sprite)) {
            gambarBayangan(g, px, py);
            int melayang = (int) (4 * Math.sin(sekarang / 250.0 + px)); // naik-turun pelan
            g.drawImage(img, px, py - 4 + melayang, TILE, TILE, null);
        } else if (bomb) {
            gambarBayangan(g, px, py);
            double skala = 1.0 + 0.08 * Math.sin(sekarang / 90.0);
            int ukuran = (int) (TILE * skala);
            int geser = (TILE - ukuran) / 2;
            g.drawImage(img, px + geser, py + geser, ukuran, ukuran, null);
        } else {
            g.drawImage(img, px, py, TILE, TILE, null);
        }
    }
    
    /** Ledakan muncul membesar, berdenyut, lalu memudar sampai habis. */
    private void gambarLedakan(Graphics2D g, int px, int py, int petak, long sekarang) {
        long mulai = mulaiLedakan.computeIfAbsent(petak, k -> sekarang);
        double t = Math.min(1.0, (sekarang - mulai) / (double) GameConfig.EXPLOSION_DURATION_MS);
        double skala = t < 0.2 ? 0.6 + 2 * t : 1.0 + 0.06 * Math.sin(sekarang / 40.0);
        float terang = (float) (1.0 - 0.6 * t);
        int ukuran = (int) (TILE * skala);
        int geser = (TILE - ukuran) / 2;
        Composite asli = g.getComposite();
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, terang));
        g.drawImage(gambar.get(Sprite.EXPLOSION), px + geser, py + geser, ukuran, ukuran, null);
        g.setComposite(asli);
    }


    /** Musuh meluncur antarpetak (pakai {@link Geser}) dan sedikit mengembang-mengempis seperti bernapas. */
    private void gambarMusuh(Graphics2D g, GameSnapshot s, long sekarang) {
        Set<Integer> masihHidup = new HashSet<>();
        for (GameSnapshot.Musuh m : s.musuh()) {
            masihHidup.add(m.id());
            Geser geser = geserMusuh.computeIfAbsent(m.id(), id -> new Geser());
            double[] pos = geser.posisi(m.x(), m.y(), sekarang, GESER_MAKS_MUSUH_MS);
            gambarBayangan(g, pos[0], pos[1]);
            BufferedImage img = gambar.get(m.sprite());
            if (img == null) {
                gambarCadangan(g, m.sprite(), (int) pos[0], (int) pos[1]);
                continue;
            }
            double napas = 0.05 * Math.sin(sekarang / 200.0 + m.id());
            int lebar = (int) (TILE * (1 + napas));
            int tinggi = (int) (TILE * (1 - napas));
            g.drawImage(img, (int) pos[0] + (TILE - lebar) / 2, (int) pos[1] + TILE - tinggi, lebar, tinggi, null);
            if (m.sprite().name().startsWith("BOSS")) {
                gambarNyawaBoss(g, m, (int) pos[0], (int) pos[1], sekarang);
            }
        }
        geserMusuh.keySet().retainAll(masihHidup); // musuh yang mati tidak perlu diingat lagi
    }


    /** Bar nyawa Draco di atas kepalanya: 1 kotak = 1 nyawa, berubah oranye saat fase 2. */
    private void gambarNyawaBoss(Graphics2D g, GameSnapshot.Musuh m, int px, int py, long sekarang) {
        int lebarKotak = 5;
        int lebarBar = m.nyawaMaks() * (lebarKotak + 1) - 1;
        int x0 = px + (TILE - lebarBar) / 2;
        int y0 = py - 8;
        g.setColor(new Color(0, 0, 0, 170));
        g.fillRect(x0 - 2, y0 - 2, lebarBar + 4, 9);
        boolean fase2 = m.nyawa() <= GameConfig.DRACO_PHASE2_HEALTH_THRESHOLD;
        for (int i = 0; i < m.nyawaMaks(); i++) {
            if (i < m.nyawa()) {
                g.setColor(fase2 ? new Color(255, 140, 40) : new Color(90, 220, 90));
            } else {
                g.setColor(new Color(70, 70, 70));
            }
            g.fillRect(x0 + i * (lebarKotak + 1), y0, lebarKotak, 5);
        }
        if (m.sprite() == Sprite.BOSS_VULNERABLE && (sekarang / 250) % 2 == 0) {
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
            g.setColor(Color.YELLOW);
            int lebarTeks = g.getFontMetrics().stringWidth("VULNERABLE!");
            g.drawString("VULNERABLE!", px + (TILE - lebarTeks) / 2, y0 - 4);
        }
    }

    /** Portal keluar: redup selama masih ada musuh, menyala berdenyut setelah semua musuh kalah. */
    private void gambarPortal(Graphics2D g, int px, int py, boolean terbuka, long sekarang) {
        BufferedImage img = gambar.get(Sprite.EXIT);
        Composite asli = g.getComposite();
        if (terbuka) {
            float cahaya = (float) (0.5 + 0.3 * Math.sin(sekarang / 150.0));
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, cahaya));
            g.setColor(new Color(120, 255, 160));
            g.fillOval(px - 8, py - 8, TILE + 16, TILE + 16);
            g.setComposite(asli);
            g.drawImage(img, px, py, TILE, TILE, null);
        } else {
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45f));
            g.drawImage(img, px, py, TILE, TILE, null);
            g.setComposite(asli);
        }
    }

    private static boolean isMusuh(Sprite sprite) {
        return sprite == Sprite.ENEMY || sprite == Sprite.ENEMY_CHASE || sprite == Sprite.BOSS
                || sprite == Sprite.BOSS_VULNERABLE || sprite == Sprite.BOSS_PHASE2;
    }

    private static boolean isPowerUp(Sprite sprite) {
        return sprite.name().startsWith("POWERUP_");
    }

    private void gambarBayangan(Graphics2D g, double px, double py) {
        g.setColor(new Color(0, 0, 0, 70));
        g.fillOval((int) px + 8, (int) py + TILE - 10, TILE - 16, 8);
    }

    private void gambarPlayerHalus(Graphics2D g, GameSnapshot s, int tileX, int tileY, long sekarang, boolean kedipMati) {
        double[] pos = geserPlayer.posisi(tileX, tileY, sekarang, GESER_MAKS_PLAYER_MS);
        gambarBayangan(g, pos[0], pos[1]);
        if (!kedipMati) {
            g.drawImage(gambarPlayerSesuaiArah(s), (int) pos[0], (int) pos[1], TILE, TILE, null);
        }
    }

    private void gambarOverlay(Graphics2D g, GameSnapshot s, long sekarang) {
        Sprite[][] overlay = s.overlay();
        Composite asli = g.getComposite();
        for (int y = 0; y < overlay.length; y++) {
            for (int x = 0; x < overlay[y].length; x++) {
                Sprite efek = overlay[y][x];
                if (efek == null) {
                    continue;
                }
                // tanda peringatan berkedip pelan; serangan yang sedang terjadi lebih pekat
                boolean peringatan = efek == Sprite.WARNING;
                float pekat = peringatan ? (float) (0.45 + 0.25 * Math.sin(sekarang / 120.0)) : 0.8f;
                g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, pekat));
                BufferedImage img = gambar.get(efek);
                if (img != null) {
                    // serangan berkobar: ukurannya naik-turun cepat
                    double skala = peringatan ? 1.0 : 1.0 + 0.08 * Math.sin(sekarang / 60.0 + x + y);
                    int ukuran = (int) (TILE * skala);
                    int geser = (TILE - ukuran) / 2;
                    g.drawImage(img, x * TILE + geser, y * TILE + geser, ukuran, ukuran, null);
                } else {
                    gambarCadangan(g, efek, x * TILE, y * TILE);
                }
            }
        }
        g.setComposite(asli);
    }

    private BufferedImage gambarPlayerSesuaiArah(GameSnapshot s) {
        BufferedImage img = switch (s.playerDirection()) {
            case UP -> gambarPlayer.get("up");
            case LEFT -> gambarPlayer.get("left");
            case RIGHT -> gambarPlayer.get("right");
            case DOWN -> null;
        };
        return img != null ? img : gambar.get(Sprite.PLAYER);
    }

    private void gambarHud(Graphics2D g, GameSnapshot s, int yAtas, long sekarang) {
        int lebar = s.grid()[0].length * TILE;
        g.setPaint(new GradientPaint(0, yAtas, new Color(70, 48, 28), 0, yAtas + TINGGI_HUD, new Color(36, 24, 14)));
        g.fillRect(0, yAtas, lebar, TINGGI_HUD);
        g.setColor(new Color(120, 180, 70)); // garis rumput di batas map dan HUD
        g.fillRect(0, yAtas, lebar, 2);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
        int yIkon = yAtas + (TINGGI_HUD - UKURAN_IKON) / 2;
        int yTeks = yAtas + 26;
        for (int i = 0; i < s.lives(); i++) {
            g.drawImage(ikonHati, 10 + i * (UKURAN_IKON + 2), yIkon, UKURAN_IKON, UKURAN_IKON, null);
        }
        g.drawImage(ikonTimer, 150, yIkon, UKURAN_IKON, UKURAN_IKON, null);
        boolean waktuHampirHabis = s.remainingSeconds() <= 30 && (sekarang / 300) % 2 == 0;
        g.setColor(waktuHampirHabis ? new Color(255, 90, 80) : Color.WHITE);
        g.drawString(String.valueOf(s.remainingSeconds()), 178, yTeks);
        g.setColor(Color.WHITE);
        g.drawString("Skor " + s.score(), 225, yTeks);
        gambarIkonDanTeks(g, gambar.get(Sprite.BOMB_NORMAL), s.activeBombs() + "/" + s.bombCapacity(), 330, yIkon, yTeks);
        gambarIkonDanTeks(g, gambar.get(Sprite.POWERUP_FIRE_UP), String.valueOf(s.blastRange()), 410, yIkon, yTeks);
        Sprite jenisBomb = GameSnapshot.spriteDariBomb(s.selectedBombType());
        gambarIkonDanTeks(g, gambar.get(jenisBomb), s.selectedBombType().name(), 470, yIkon, yTeks);
        if (s.musuh().isEmpty()) {
            g.setColor(new Color(0, 0, 0, 160));
            g.fillRoundRect(lebar / 2 - 200, yAtas - 32, 400, 26, 12, 12);
            g.setColor(new Color(140, 255, 150));
            tulisTengah(g, "All enemies defeated! Enter the portal to win", lebar, yAtas - 14);
        }
        if (!pesan.isEmpty()) {
            g.setColor(Color.BLACK);
            g.drawString(pesan, 11, yAtas - 9);
            g.setColor(Color.YELLOW);
            g.drawString(pesan, 10, yAtas - 10);
        }
    }

    private void gambarIkonDanTeks(Graphics2D g, BufferedImage ikon, String teks, int x, int yIkon, int yTeks) {
        g.drawImage(ikon, x, yIkon, UKURAN_IKON, UKURAN_IKON, null);
        g.drawString(teks, x + UKURAN_IKON + 4, yTeks);
    }

    private void gambarPause(Graphics2D g, int lebar, int tinggiMap) {
        g.setColor(new Color(0, 0, 0, 160));
        g.fillRect(0, 0, lebar, tinggiMap);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 40));
        g.setColor(Color.BLACK);
        tulisTengah(g, "PAUSE", lebar + 4, tinggiMap / 2 - 78);
        g.setColor(Color.WHITE);
        tulisTengah(g, "PAUSE", lebar, tinggiMap / 2 - 80);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 17));
        PauseOption[] pilihan = PauseOption.values();
        for (int i = 0; i < pilihan.length; i++) {
            int y = tinggiMap / 2 - 50 + i * 62;
            g.drawImage(tombol, (lebar - 280) / 2, y, 280, 56, null);
            g.setColor(new Color(60, 30, 10));
            tulisTengah(g, (i + 1) + ". " + pilihan[i].getLabel(), lebar, y + 34);
        }
        g.setColor(Color.WHITE);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        tulisTengah(g, "Press 1-" + pilihan.length + " or P to resume", lebar, tinggiMap / 2 + 150);
    }

    /** Layar baru muncul dari gelap ke terang selama {@link #DURASI_FADE_MS}. */
    private void gambarFade(Graphics2D g) {
        long umur = System.currentTimeMillis() - waktuGantiLayar;
        if (umur < DURASI_FADE_MS) {
            float gelap = 1f - umur / (float) DURASI_FADE_MS;
            g.setColor(new Color(0f, 0f, 0f, gelap));
            g.fillRect(0, 0, panel.getWidth(), panel.getHeight());
        }
    }

    private void gambarMenu(Graphics2D g) {
        int lebar = panel.getWidth();
        int tinggi = panel.getHeight();
        g.drawImage(latarMenu, 0, 0, lebar, tinggi, null);
        g.drawImage(logo, (lebar - 400) / 2, 20, 400, 97, null);
        MenuOption[] semua = MenuOption.values();
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        for (int i = 0; i < semua.length; i++) {
            int y = 135 + i * 62;
            BufferedImage gambarTombol = (i == nomorTerpilih) ? tombolTerpilih : tombol;
            g.drawImage(gambarTombol, (lebar - 240) / 2, y, 240, 56, null);
            g.setColor(new Color(60, 30, 10));
            tulisTengah(g, (i + 1) + ". " + semua[i].getLabel(), lebar, y + 34);
        }
        g.setColor(new Color(0, 0, 0, 140));
        g.fillRect(0, 448, lebar, tinggi - 448);
        g.setColor(Color.WHITE);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
        tulisTengah(g, "Tekan angka 1-" + semua.length, lebar, 472);
        if (!pesanMenu.isEmpty()) {
            g.setColor(new Color(255, 120, 110));
            tulisTengah(g, pesanMenu, lebar, 500);
        }
    }

    private void gambarCaraMain(Graphics2D g) {
        int lebar = panel.getWidth();
        int tinggi = panel.getHeight();
        g.drawImage(latarMenu, 0, 0, lebar, tinggi, null);
        g.setColor(new Color(0, 0, 0, 170));
        g.fillRect(20, 20, lebar - 40, tinggi - 40);
        g.setColor(Color.WHITE);
        g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        String[] baris = teksLayar;
        for (int i = 0; i < baris.length; i++) {
            g.drawString(baris[i], 40, 50 + i * 21);
        }
    }

    private void gambarGameOver(Graphics2D g) {
        int lebar = panel.getWidth();
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, lebar, panel.getHeight());
        boolean menang = hasilAkhir == GameState.WIN;
        g.drawImage(menang ? gambarMenang : gambarKalah, (lebar - 640) / 2, 0, 640, 400, null);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 30));
        g.setColor(menang ? new Color(120, 230, 90) : new Color(240, 80, 70));
        tulisTengah(g, menang ? "MENANG!" : "GAME OVER", lebar, 440);
        g.setColor(Color.WHITE);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        tulisTengah(g, "Skor akhir: " + skorAkhir, lebar, 472);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        tulisTengah(g, "Tekan tombol apa saja untuk kembali ke menu", lebar, 502);
    }

    private void tulisTengah(Graphics2D g, String teks, int lebar, int y) {
        int x = (lebar - g.getFontMetrics().stringWidth(teks)) / 2;
        g.drawString(teks, x, y);
    }

    private void gambarCadangan(Graphics2D g, Sprite sprite, int px, int py) {
        g.setColor(new Color(200, 0, 0, 120));
        g.fillRect(px, py, TILE, TILE);
        g.setColor(Color.WHITE);
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 28));
        g.drawString(String.valueOf(sprite.symbol()), px + 15, py + 33);
    }

    private static String namaFile(Sprite sprite) {
        return switch (sprite) {
            case FLOOR -> "floor";
            case INDESTRUCTIBLE -> "block_indestructible";
            case DESTRUCTIBLE -> "block_destructible";
            case REINFORCED -> "block_reinforced";
            case EXIT -> "exit";
            case PLAYER -> "player";
            case ENEMY -> "enemy_patrol";
            case ENEMY_CHASE -> "enemy_chase";
            case BOSS -> "draco";
            case BOSS_VULNERABLE -> "draco_vulnerable";
            case BOSS_PHASE2 -> "draco_phase2";
            case BOMB_NORMAL -> "bomb_normal";
            case BOMB_PUMPED -> "bomb_pumped";
            case BOMB_REMOTE -> "bomb_remote";
            case EXPLOSION -> "explosion";
            case WARNING -> "warning";
            case ATTACK_FIRE -> "attack_fire";
            case ATTACK_BITE -> "attack_bite";
            case ATTACK_WIND -> "attack_wind";
            case POWERUP_BOMB_UP -> "powerup_bomb_up";
            case POWERUP_FIRE_UP -> "powerup_fire_up";
            case POWERUP_SPEED_UP -> "powerup_speed_up";
            case POWERUP_REMOTE -> "powerup_remote";
            case POWERUP_HEART -> "powerup_heart";
        };
    }

    private static BufferedImage muatGambar(String nama) {
        URL url = GuiRenderer.class.getResource("/assets/" + nama + ".png");
        if (url == null) {
            log.warning("Gambar tidak ditemukan: " + nama + ".png");
            return null;
        }
        try {
            return ImageIO.read(url);
        } catch (IOException e) {
            log.warning("Gagal membaca " + nama + ".png: " + e.getMessage());
            return null;
        }
    }

    /**
     * Menghitung posisi gambar yang meluncur halus dari petak lama ke petak baru.
     * Dipakai player dan setiap musuh (satu objek Geser per musuh).
     */
    private static final class Geser {
        private double asalPx;
        private double asalPy;
        private int tujuanX = -1;
        private int tujuanY = -1;
        private long mulai;
        private long durasi = DURASI_GESER_MS;

        /**
         * @param durasiMaks kalau jarak antarlangkah lebih lama dari ini, objek dianggap baru mulai jalan
         * @return posisi piksel {x, y} saat ini
         */
        double[] posisi(int tileX, int tileY, long sekarang, long durasiMaks) {
            if (tileX != tujuanX || tileY != tujuanY) {
                boolean tetangga = Math.abs(tileX - tujuanX) + Math.abs(tileY - tujuanY) == 1;
                if (tetangga) {
                    double[] kini = hitung(sekarang);
                    asalPx = kini[0];
                    asalPy = kini[1];
                    // jalan terus: lama geser = jarak waktu antarlangkah, jadi tidak ada jeda diam
                    long jarak = sekarang - mulai;
                    durasi = jarak <= durasiMaks ? Math.max(1, jarak) : DURASI_GESER_MS;
                } else {
                    asalPx = tileX * TILE;
                    asalPy = tileY * TILE;
                }
                tujuanX = tileX;
                tujuanY = tileY;
                mulai = sekarang;
            }
            return hitung(sekarang);
        }

        private double[] hitung(long sekarang) {
            double t = Math.min(1.0, (sekarang - mulai) / (double) durasi);
            return new double[] {asalPx + (tujuanX * TILE - asalPx) * t, asalPy + (tujuanY * TILE - asalPy) * t};
        }
    }
}