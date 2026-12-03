package com.nangorblast.mapmaker;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import com.nangorblast.exception.MapStorageException;

/**
 * Menyimpan, memuat, dan mendaftar map buatan pemain di folder {@code custom_maps/}.
 * Format file sama dengan {@code config/maps/green_garden.txt}: satu baris per baris map,
 * akhir baris LF, UTF-8, diakhiri satu baris baru.
 *
 * <p>Nama map hanya boleh berisi huruf, angka, {@code _} dan {@code -} (1 sampai
 * {@value #MAX_NAME_LENGTH} karakter), sehingga tidak mungkin keluar dari folder penyimpanan.
 * Class ini tidak memvalidasi isi map; itu tugas {@code MapValidator}.
 */
public class MapStorage {

    public static final String DEFAULT_DIRECTORY = "custom_maps";
    public static final int MAX_NAME_LENGTH = 30;

    private static final String EXTENSION = ".txt";
    private static final Pattern NAME_PATTERN = Pattern.compile("[A-Za-z0-9_-]{1," + MAX_NAME_LENGTH + "}");

    private final Path directory;

    /** Memakai folder bawaan {@value #DEFAULT_DIRECTORY}. */
    public MapStorage() {
        this(Path.of(DEFAULT_DIRECTORY));
    }

    /** @param directory folder penyimpanan (dibuat otomatis saat menyimpan) */
    public MapStorage(Path directory) {
        this.directory = Objects.requireNonNull(directory, "directory");
    }

    /** @return true jika {@code name} adalah nama map yang sah */
    public static boolean isValidName(String name) {
        return name != null && NAME_PATTERN.matcher(name).matches();
    }

    /** @return folder penyimpanan */
    public Path getDirectory() {
        return directory;
    }

    /**
     * @return jalur file untuk {@code name}
     * @throws MapStorageException jika nama tidak sah
     */
    public Path pathOf(String name) throws MapStorageException {
        requireValidName(name);
        return directory.resolve(name + EXTENSION);
    }

    /** @return true jika map dengan nama itu sudah tersimpan */
    public boolean exists(String name) throws MapStorageException {
        return Files.isRegularFile(pathOf(name));
    }

    /**
     * Menyimpan layout; menimpa file lama bila ada. Folder dibuat jika belum ada.
     *
     * @throws MapStorageException jika nama tidak sah atau penulisan gagal
     */
    public void save(String name, List<String> layout) throws MapStorageException {
        Path path = pathOf(name);
        Objects.requireNonNull(layout, "layout");
        try {
            Files.createDirectories(directory);
            Files.writeString(path, String.join("\n", layout) + "\n", StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new MapStorageException("Gagal menyimpan map '" + name + "': " + e.getMessage(), e);
        }
    }

    /**
     * @return baris-baris layout yang tersimpan
     * @throws MapStorageException jika nama tidak sah, file tidak ada, atau gagal dibaca
     */
    public List<String> load(String name) throws MapStorageException {
        Path path = pathOf(name);
        try {
            return Files.readAllLines(path, StandardCharsets.UTF_8);
        } catch (NoSuchFileException e) {
            throw new MapStorageException("Map '" + name + "' tidak ditemukan.", e);
        } catch (IOException e) {
            throw new MapStorageException("Gagal membaca map '" + name + "': " + e.getMessage(), e);
        }
    }

    /**
     * @return nama semua map tersimpan (tanpa ekstensi), urut abjad; kosong jika folder belum ada.
     *         File dengan nama yang tidak sah diabaikan.
     * @throws MapStorageException jika folder gagal dibaca
     */
    public List<String> listNames() throws MapStorageException {
        if (!Files.isDirectory(directory)) {
            return List.of();
        }
        try (Stream<Path> files = Files.list(directory)) {
            return files.filter(Files::isRegularFile)
                    .map(path -> path.getFileName().toString())
                    .filter(file -> file.endsWith(EXTENSION))
                    .map(file -> file.substring(0, file.length() - EXTENSION.length()))
                    .filter(MapStorage::isValidName)
                    .sorted(String.CASE_INSENSITIVE_ORDER)
                    .toList();
        } catch (IOException e) {
            throw new MapStorageException("Gagal membaca folder " + directory + ": " + e.getMessage(), e);
        }
    }

    private static void requireValidName(String name) throws MapStorageException {
        if (!isValidName(name)) {
            throw new MapStorageException("Nama map tidak valid (1-" + MAX_NAME_LENGTH
                    + " karakter: huruf, angka, _ atau -).");
        }
    }
}