package com.nangorblast.mapmaker;

import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;
import com.nangorblast.exception.InvalidMapException;
import com.nangorblast.exception.MapStorageException;
import com.nangorblast.map.MapValidator;
import com.nangorblast.util.Position;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.logging.Logger;

/**
 * Pengendali Map Maker: membaca tombol, mengubah {@link MapEditor}, dan memanggil
 * {@link MapStorage}, {@link MapValidator}, serta {@link MapMakerView}.
 *
 * <p>Berjalan di thread pemanggil (menu utama) selagi loop permainan belum aktif, sehingga
 * tidak memerlukan thread atau lock sendiri. Map divalidasi sebelum disimpan dan sebelum dimainkan.
 *
 * <p>Tombol: panah = gerak kursor; simbol map (# . D R P E B X + f s r h) = tempatkan;
 * Spasi/Backspace/Delete = hapus; V = cek valid; W = simpan; O = buka; N = baru; Q/Esc = keluar.
 */
public class MapMakerController {

    private static final Logger log = Logger.getLogger(MapMakerController.class.getName());

    private final Screen screen;
    private final MapStorage storage;
    private final MapValidator validator;
    private final MapMakerView view;

    private MapEditor editor = MapEditor.blank();
    private Position cursor = new Position(1, 1);
    private String currentName;
    private String message = "";
    private boolean messageIsError;
    private boolean inputEnded;

    public MapMakerController(Screen screen, MapStorage storage, MapValidator validator) {
        this.screen = Objects.requireNonNull(screen, "screen");
        this.storage = Objects.requireNonNull(storage, "storage");
        this.validator = Objects.requireNonNull(validator, "validator");
        this.view = new MapMakerView(screen);
    }

    /** Menjalankan editor sampai pemain keluar (Q/Esc) atau input berakhir. */
    public void run() throws IOException {
        setInfo("Ketik simbol untuk menempatkan. Tekan Q untuk keluar.");
        while (true) {
            view.drawEditor(editor, cursor, currentName, message, messageIsError);
            KeyStroke key = screen.readInput();
            // inputEnded: EOF yang terbaca di dalam dialog juga harus menutup editor.
            if (isEndOfInput(key) || handleKey(key) || inputEnded) {
                return;
            }
        }
    }

    /**
     * Memilih map buatan untuk dimainkan. Map yang dipilih divalidasi dulu; jika tidak valid atau
     * tidak ada, pemain diberi tahu dan hasilnya kosong.
     *
     * @return jalur file map yang valid, atau kosong jika dibatalkan atau tidak bisa dimainkan
     */
    public Optional<Path> chooseMapToPlay() throws IOException {
        List<String> names;
        try {
            names = storage.listNames();
        } catch (MapStorageException e) {
            log.warning(e.getMessage());
            showNotice(e.getMessage());
            return Optional.empty();
        }
        if (names.isEmpty()) {
            showNotice("Belum ada map buatan. Buat dulu lewat menu Map Maker.");
            return Optional.empty();
        }
        Optional<String> chosen = chooseFromList("Main Map Buatan", names);
        if (chosen.isEmpty()) {
            return Optional.empty();
        }
        try {
            validator.validate(storage.load(chosen.get()));
            return Optional.of(storage.pathOf(chosen.get()));
        } catch (MapStorageException | InvalidMapException e) {
            showNotice("Map '" + chosen.get() + "' tidak bisa dimainkan: " + e.getMessage());
            return Optional.empty();
        }
    }

    // ------------------------------------------------------------------ tombol

    /** @return true jika editor harus ditutup */
    private boolean handleKey(KeyStroke key) throws IOException {
        switch (key.getKeyType()) {
            case ArrowUp -> moveCursor(0, -1);
            case ArrowDown -> moveCursor(0, 1);
            case ArrowLeft -> moveCursor(-1, 0);
            case ArrowRight -> moveCursor(1, 0);
            case Backspace, Delete -> erase();
            case Escape -> {
                return confirmQuit();
            }
            case Character -> {
                return handleCharacter(key.getCharacter());
            }
            default -> {
                // tombol lain diabaikan
            }
        }
        return false;
    }

    private boolean handleCharacter(char c) throws IOException {
        if (c == ' ') {
            erase();
            return false;
        }
        if (MapValidator.isValidSymbol(c)) {
            editor.place(cursor, c);
            clearMessage();
            return false;
        }
        switch (Character.toUpperCase(c)) {
            case 'V' -> validateCommand();
            case 'W' -> saveCommand();
            case 'O' -> openCommand();
            case 'N' -> newCommand();
            case 'Q' -> {
                return confirmQuit();
            }
            default -> setError("Tombol '" + c + "' tidak dikenal.");
        }
        return false;
    }

    private void moveCursor(int dx, int dy) {
        int x = Math.max(0, Math.min(MapEditor.WIDTH - 1, cursor.x() + dx));
        int y = Math.max(0, Math.min(MapEditor.HEIGHT - 1, cursor.y() + dy));
        cursor = new Position(x, y);
    }

    private void erase() {
        editor.erase(cursor);
        clearMessage();
    }

    // ------------------------------------------------------------------ perintah

    private void validateCommand() {
        try {
            validator.validate(editor.toLayout());
            setInfo("Map valid dan siap dimainkan.");
        } catch (InvalidMapException e) {
            setError(e.getMessage());
        }
    }

    private void saveCommand() throws IOException {
        try {
            validator.validate(editor.toLayout());
        } catch (InvalidMapException e) {
            setError("Tidak bisa disimpan: " + e.getMessage());
            return;
        }
        Optional<String> name = promptName();
        if (name.isEmpty()) {
            setInfo("Simpan dibatalkan.");
            return;
        }
        String chosen = name.get();
        try {
            boolean overwrite = storage.exists(chosen) && !chosen.equals(currentName);
            if (overwrite && !confirm("Map '" + chosen + "' sudah ada. Timpa?")) {
                setInfo("Simpan dibatalkan.");
                return;
            }
            storage.save(chosen, editor.toLayout());
            currentName = chosen;
            editor.markSaved();
            setInfo("Tersimpan: " + storage.pathOf(chosen));
        } catch (MapStorageException e) {
            log.warning(e.getMessage());
            setError(e.getMessage());
        }
    }

    private void openCommand() throws IOException {
        if (editor.isModified() && !confirm("Ada perubahan yang belum disimpan. Buka map lain?")) {
            return;
        }
        try {
            List<String> names = storage.listNames();
            if (names.isEmpty()) {
                setInfo("Belum ada map tersimpan di " + storage.getDirectory() + ".");
                return;
            }
            Optional<String> chosen = chooseFromList("Buka Map", names);
            if (chosen.isEmpty()) {
                setInfo("Buka dibatalkan.");
                return;
            }
            editor = MapEditor.fromLayout(storage.load(chosen.get()));
            currentName = chosen.get();
            cursor = new Position(1, 1);
            setInfo("Map dibuka: " + chosen.get());
        } catch (MapStorageException | InvalidMapException e) {
            log.warning(e.getMessage());
            setError(e.getMessage());
        }
    }

    private void newCommand() throws IOException {
        if (editor.isModified() && !confirm("Ada perubahan yang belum disimpan. Buat map baru?")) {
            return;
        }
        editor = MapEditor.blank();
        currentName = null;
        cursor = new Position(1, 1);
        setInfo("Map baru dibuat.");
    }

    private boolean confirmQuit() throws IOException {
        return !editor.isModified() || confirm("Ada perubahan yang belum disimpan. Keluar?");
    }

    // ------------------------------------------------------------------ dialog

    private Optional<String> promptName() throws IOException {
        StringBuilder input = new StringBuilder(currentName == null ? "" : currentName);
        String error = "";
        while (true) {
            view.drawPrompt("Simpan Map", input.toString(),
                    "Huruf, angka, _ dan -. Enter = simpan, Esc = batal.", error);
            KeyStroke key = screen.readInput();
            if (isEndOfInput(key) || key.getKeyType() == KeyType.Escape) {
                return Optional.empty();
            }
            switch (key.getKeyType()) {
                case Enter -> {
                    if (MapStorage.isValidName(input.toString())) {
                        return Optional.of(input.toString());
                    }
                    error = "Nama tidak valid (1-" + MapStorage.MAX_NAME_LENGTH
                            + " karakter: huruf, angka, _ atau -).";
                }
                case Backspace -> {
                    if (input.length() > 0) {
                        input.deleteCharAt(input.length() - 1);
                    }
                    error = "";
                }
                case Character -> {
                    if (input.length() < MapStorage.MAX_NAME_LENGTH
                            && MapStorage.isValidName(String.valueOf(key.getCharacter()))) {
                        input.append(key.getCharacter());
                        error = "";
                    }
                }
                default -> {
                    // tombol lain diabaikan
                }
            }
        }
    }

    private boolean confirm(String question) throws IOException {
        while (true) {
            view.drawConfirm(question);
            KeyStroke key = screen.readInput();
            if (isEndOfInput(key) || key.getKeyType() == KeyType.Escape) {
                return false;
            }
            if (key.getKeyType() == KeyType.Character) {
                char c = Character.toUpperCase(key.getCharacter());
                if (c == 'Y') {
                    return true;
                }
                if (c == 'N') {
                    return false;
                }
            }
        }
    }

    private Optional<String> chooseFromList(String title, List<String> items) throws IOException {
        int selected = 0;
        while (true) {
            view.drawList(title, items, selected, "Panah atas/bawah = pilih, Enter = buka, Esc = batal.");
            KeyStroke key = screen.readInput();
            if (isEndOfInput(key) || key.getKeyType() == KeyType.Escape) {
                return Optional.empty();
            }
            switch (key.getKeyType()) {
                case ArrowUp -> selected = Math.max(0, selected - 1);
                case ArrowDown -> selected = Math.min(items.size() - 1, selected + 1);
                case Enter -> {
                    return Optional.of(items.get(selected));
                }
                default -> {
                    // tombol lain diabaikan
                }
            }
        }
    }

    private void showNotice(String text) throws IOException {
        view.drawNotice(text);
        screen.readInput();
    }

    // ------------------------------------------------------------------ pesan dan bantu

    /** @return true jika input sudah berakhir (EOF); status ini diingat agar tidak menunggu input lagi */
    private boolean isEndOfInput(KeyStroke key) {
        if (key == null || key.getKeyType() == KeyType.EOF) {
            inputEnded = true;
        }
        return inputEnded;
    }

    private void setInfo(String text) {
        message = text;
        messageIsError = false;
    }

    private void setError(String text) {
        message = text;
        messageIsError = true;
    }

    private void clearMessage() {
        message = "";
        messageIsError = false;
    }

    // ------------------------------------------------------------------ untuk test

    MapEditor editor() {
        return editor;
    }

    Position cursor() {
        return cursor;
    }

    String currentName() {
        return currentName;
    }

    String message() {
        return message;
    }

    boolean messageIsError() {
        return messageIsError;
    }
}
