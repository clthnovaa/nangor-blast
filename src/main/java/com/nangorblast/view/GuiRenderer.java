package com.nangorblast.view;

import com.nangorblast.controller.InputHandler;
import com.nangorblast.core.GameState;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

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
    private int tujuanX = -1;
    private int tujuanY = -1;
    private double asalPx;
    private double asalPy;
    private long mulaiGeser;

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
                GameSnapshot s = snapshot;
                if (s != null) {
                    gambarFrame((Graphics2D) g, s);
                }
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
                    input.submit(input.commandFor(e.getKeyChar()));
                }
            });
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            new Timer(16, e -> panel.repaint()).start();
        });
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

        void gambarFrame(Graphics2D g, GameSnapshot s) {
        Sprite[][] grid = s.grid();
        long sekarang = System.currentTimeMillis();
        boolean kedipMati = s.invulnerable() && (sekarang / 150) % 2 == 0;
        int playerX = -1;
        int playerY = -1;
        for (int y = 0; y < grid.length; y++) {
            for (int x = 0; x < grid[y].length; x++) {
                g.drawImage(gambar.get(Sprite.FLOOR), x * TILE, y * TILE, TILE, TILE, null);
            }
        }
        for (int y = 0; y < grid.length; y++) {
            for (int x = 0; x < grid[y].length; x++) {
                Sprite sprite = grid[y][x];
                if (sprite == Sprite.FLOOR) {
                    continue;
                }
                if (sprite == Sprite.PLAYER) {
                    playerX = x;
                    playerY = y;
                    continue;
                }
                gambarSprite(g, sprite, x * TILE, y * TILE, sekarang);
            }
        }
        if (playerX >= 0) {
            gambarPlayerHalus(g, s, playerX, playerY, sekarang, kedipMati);
        }
        gambarOverlay(g, s);
        gambarHud(g, s, grid.length * TILE);
    }

    private void gambarSprite(Graphics2D g, Sprite sprite, int px, int py, long sekarang) {
        BufferedImage img = gambar.get(sprite);
        if (img == null) {
            gambarCadangan(g, sprite, px, py);
            return;
        }
        boolean adaBayangan = sprite == Sprite.ENEMY || sprite == Sprite.BOSS
                || sprite == Sprite.BOSS_VULNERABLE || sprite == Sprite.BOSS_PHASE2
                || sprite == Sprite.BOMB_NORMAL || sprite == Sprite.BOMB_PUMPED || sprite == Sprite.BOMB_REMOTE;
        if (adaBayangan) {
            gambarBayangan(g, px, py);
        }
        boolean bomb = sprite == Sprite.BOMB_NORMAL || sprite == Sprite.BOMB_PUMPED || sprite == Sprite.BOMB_REMOTE;
        if (bomb) {
            double skala = 1.0 + 0.08 * Math.sin(sekarang / 90.0);
            int ukuran = (int) (TILE * skala);
            int geser = (TILE - ukuran) / 2;
            g.drawImage(img, px + geser, py + geser, ukuran, ukuran, null);
        } else {
            g.drawImage(img, px, py, TILE, TILE, null);
        }
    }

    private void gambarBayangan(Graphics2D g, double px, double py) {
        g.setColor(new Color(0, 0, 0, 70));
        g.fillOval((int) px + 8, (int) py + TILE - 10, TILE - 16, 8);
    }

    private void gambarPlayerHalus(Graphics2D g, GameSnapshot s, int tileX, int tileY, long sekarang, boolean kedipMati) {
        if (tileX != tujuanX || tileY != tujuanY) {
            boolean tetangga = Math.abs(tileX - tujuanX) + Math.abs(tileY - tujuanY) == 1;
            if (tetangga) {
                double t = Math.min(1.0, (sekarang - mulaiGeser) / (double) DURASI_GESER_MS);
                asalPx = asalPx + (tujuanX * TILE - asalPx) * t;
                asalPy = asalPy + (tujuanY * TILE - asalPy) * t;
            } else {
                asalPx = tileX * TILE;
                asalPy = tileY * TILE;
            }
            tujuanX = tileX;
            tujuanY = tileY;
            mulaiGeser = sekarang;
        }
        double t = Math.min(1.0, (sekarang - mulaiGeser) / (double) DURASI_GESER_MS);
        double px = asalPx + (tujuanX * TILE - asalPx) * t;
        double py = asalPy + (tujuanY * TILE - asalPy) * t;
        gambarBayangan(g, px, py);
        if (!kedipMati) {
            g.drawImage(gambarPlayerSesuaiArah(s), (int) px, (int) py, TILE, TILE, null);
        }
    }

    private void gambarOverlay(Graphics2D g, GameSnapshot s) {
        Sprite[][] overlay = s.overlay();
        Composite asli = g.getComposite();
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.6f));
        for (int y = 0; y < overlay.length; y++) {
            for (int x = 0; x < overlay[y].length; x++) {
                Sprite efek = overlay[y][x];
                if (efek == null) {
                    continue;
                }
                BufferedImage img = gambar.get(efek);
                if (img != null) {
                    g.drawImage(img, x * TILE, y * TILE, TILE, TILE, null);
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

    private void gambarHud(Graphics2D g, GameSnapshot s, int yAtas) {
        g.setColor(new Color(30, 30, 30));
        g.fillRect(0, yAtas, s.grid()[0].length * TILE, TINGGI_HUD);
        g.setColor(Color.WHITE);
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
        String teks = "Nyawa: " + s.lives()
                + "   Skor: " + s.score()
                + "   Waktu: " + s.remainingSeconds()
                + "   Bomb: " + s.activeBombs() + "/" + s.bombCapacity()
                + "   Range: " + s.blastRange()
                + "   Jenis: " + s.selectedBombType();
        g.drawString(teks, 10, yAtas + 25);
        if (!pesan.isEmpty()) {
            g.setColor(Color.YELLOW);
            g.drawString(pesan, 10, yAtas - 10);
        }
        if (s.state() == GameState.PAUSED) {
            int lebar = s.grid()[0].length * TILE;
            g.setColor(new Color(0, 0, 0, 150));
            g.fillRect(0, 0, lebar, yAtas);
            g.setColor(Color.WHITE);
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 36));
            tulisTengah(g, "PAUSE", lebar, yAtas / 2 - 50);
            g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 18));
            PauseOption[] pilihan = PauseOption.values();
            for (int i = 0; i < pilihan.length; i++) {
                tulisTengah(g, (i + 1) + ". " + pilihan[i].getLabel(), lebar, yAtas / 2 + i * 30);
            }
        }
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
}