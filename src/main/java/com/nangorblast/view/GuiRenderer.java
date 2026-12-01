package com.nangorblast.view;

import com.nangorblast.controller.InputHandler;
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
        boolean kedipMati = s.invulnerable() && (System.currentTimeMillis() / 150) % 2 == 0;
        for (int y = 0; y < grid.length; y++) {
            for (int x = 0; x < grid[y].length; x++) {
                int px = x * TILE;
                int py = y * TILE;
                g.drawImage(gambar.get(Sprite.FLOOR), px, py, TILE, TILE, null);
                Sprite sprite = grid[y][x];
                if (sprite == Sprite.FLOOR || (sprite == Sprite.PLAYER && kedipMati)) {
                    continue;
                }
                BufferedImage img = sprite == Sprite.PLAYER ? gambarPlayerSesuaiArah(s) : gambar.get(sprite);
                if (img != null) {
                    g.drawImage(img, px, py, TILE, TILE, null);
                } else {
                    gambarCadangan(g, sprite, px, py);
                }
            }
        }
        gambarOverlay(g, s);
        gambarHud(g, s, grid.length * TILE);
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
            case POWERUP -> "powerup_bomb_up";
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